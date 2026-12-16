package com.example.referee

import com.example.viewmodel.MainGameMode
import kotlin.math.abs
import kotlin.math.min

/**
 * Offline referee capabilities mapped deterministically across all 20 game modes.
 */
enum class RefereeCapability {
    WORD_CLUE,
    DRAWING,
    MOTION_TILT,
    OFFLINE_VOICE,
    CAMERA_POSE_FACE
}

data class ModeRefereeProfile(
    val mode: MainGameMode,
    val capabilities: Set<RefereeCapability>,
    val summaryLabel: String
)

data class ClueVerdict(
    val allowed: Boolean,
    val reason: String? = null,
    val matchedWith: String? = null,
    val isWarning: Boolean = false
)

/**
 * 100% offline deterministic Word, Clue & Trivia Referee:
 * - Normalization & lightweight English/Taglish stemming (plurals, suffixes, prefixes)
 * - Phonetic Soundex-style key matching
 * - Levenshtein edit distance (<= 2)
 * - Substring root word checks
 */
object WordClueReferee {

    private val suffixes = listOf(
        "ations", "ation", "ments", "ment", "ness", "ings", "ing",
        "ied", "ies", "ers", "est", "ed", "es", "ly", "er", "s"
    )

    private val prefixes = listOf("un", "re", "dis", "pre", "mis", "non")

    fun normalize(raw: String): String =
        raw.trim().lowercase().replace(Regex("[^a-z0-9\\s]"), "").replace(Regex("\\s+"), " ")

    fun stemToken(token: String): String {
        var t = normalize(token).replace(" ", "")
        if (t.length <= 3) return t
        for (p in prefixes) {
            if (t.length - p.length >= 4 && t.startsWith(p)) {
                t = t.removePrefix(p)
                break
            }
        }
        for (s in suffixes) {
            if (t.length - s.length >= 3 && t.endsWith(s)) {
                t = t.removeSuffix(s)
                break
            }
        }
        return t
    }

    /**
     * Compact phonetic signature (Soundex-inspired) to catch homophones & near-homophones offline.
     */
    fun phoneticKey(raw: String): String {
        val clean = normalize(raw).replace(" ", "")
        if (clean.isEmpty()) return ""
        val first = clean.first()
        val mapped = clean.drop(1).mapNotNull { ch ->
            when (ch) {
                'b', 'f', 'p', 'v' -> '1'
                'c', 'g', 'j', 'k', 'q', 's', 'x', 'z' -> '2'
                'd', 't' -> '3'
                'l' -> '4'
                'm', 'n' -> '5'
                'r' -> '6'
                else -> null
            }
        }
        val deduped = buildString {
            append(first)
            var prev = '\u0000'
            for (c in mapped) {
                if (c != prev) {
                    append(c)
                    prev = c
                }
            }
        }
        return deduped.take(5)
    }

    fun levenshtein(a: String, b: String): Int {
        if (a == b) return 0
        if (a.isEmpty()) return b.length
        if (b.isEmpty()) return a.length
        if (abs(a.length - b.length) > 3) return abs(a.length - b.length)

        var prev = IntArray(b.length + 1) { it }
        var curr = IntArray(b.length + 1)
        for (i in 1..a.length) {
            curr[0] = i
            for (j in 1..b.length) {
                val cost = if (a[i - 1] == b[j - 1]) 0 else 1
                curr[j] = min(min(curr[j - 1] + 1, prev[j] + 1), prev[j - 1] + cost)
            }
            val tmp = prev
            prev = curr
            curr = tmp
        }
        return prev[b.length]
    }

    fun areWordsTooSimilar(aRaw: String, bRaw: String): Boolean {
        val a = normalize(aRaw)
        val b = normalize(bRaw)
        if (a.isBlank() || b.isBlank()) return false
        if (a == b) return true

        val stemA = stemToken(a)
        val stemB = stemToken(b)
        if (stemA == stemB && stemA.length >= 2) return true

        if (stemA.length >= 4 && stemB.length >= 4 && (stemA.contains(stemB) || stemB.contains(stemA))) {
            return true
        }
        if (a.length >= 4 && b.length >= 4 && levenshtein(a, b) <= 2) {
            return true
        }
        if (stemA.length >= 4 && stemB.length >= 4 && levenshtein(stemA, stemB) <= 1) {
            return true
        }
        if (a.length >= 4 && b.length >= 4 && phoneticKey(a) == phoneticKey(b) && levenshtein(a, b) <= 2) {
            return true
        }
        return false
    }

    /**
     * Validates a single-word or short clue against a secret/target word and existing clues.
     */
    fun validateClue(
        clue: String,
        secretWord: String,
        existingClues: List<String> = emptyList(),
        requireSingleWord: Boolean = false
    ): ClueVerdict {
        val clean = normalize(clue)
        if (clean.isBlank()) {
            return ClueVerdict(allowed = false, reason = "Enter a clue first.")
        }
        if (requireSingleWord && clean.contains(" ")) {
            return ClueVerdict(allowed = false, reason = "Use a single word clue (no spaces).")
        }
        if (secretWord.isNotBlank() && areWordsTooSimilar(clean, secretWord)) {
            return ClueVerdict(
                allowed = false,
                reason = "Blocked: too close to secret word \"$secretWord\".",
                matchedWith = secretWord
            )
        }
        val secretTokens = normalize(secretWord).split(" ").filter { it.length >= 3 }
        val clueTokens = clean.split(" ").filter { it.length >= 3 }
        for (ct in clueTokens) {
            for (st in secretTokens) {
                if (areWordsTooSimilar(ct, st)) {
                    return ClueVerdict(
                        allowed = false,
                        reason = "Blocked: shares root \"$st\" with secret word.",
                        matchedWith = secretWord
                    )
                }
            }
        }
        for (other in existingClues) {
            if (areWordsTooSimilar(clean, other)) {
                return ClueVerdict(
                    allowed = true,
                    isWarning = true,
                    reason = "Duplicate clue detected (matches \"$other\") — will auto-cancel!",
                    matchedWith = other
                )
            }
        }
        return ClueVerdict(allowed = true)
    }

    /**
     * Validates a spoken/typed transcript against a list of forbidden root words.
     * Returns the matched forbidden word if violated, or null if clean.
     */
    fun findForbiddenHit(transcript: String, forbiddenWords: List<String>): String? {
        val tokens = normalize(transcript).split(" ").filter { it.isNotBlank() }
        if (tokens.isEmpty()) return null
        for (forbidden in forbiddenWords) {
            val fClean = normalize(forbidden)
            if (fClean.isBlank()) continue
            if (normalize(transcript).contains(fClean)) return forbidden
            for (tok in tokens) {
                if (areWordsTooSimilar(tok, fClean)) return forbidden
            }
        }
        return null
    }

    /**
     * Maps every single one of the 20 MainGameModes to its offline referee profile.
     */
    fun profileFor(mode: MainGameMode): ModeRefereeProfile = when (mode) {
        MainGameMode.TRUTH_OR_DARE -> ModeRefereeProfile(
            mode, setOf(RefereeCapability.CAMERA_POSE_FACE, RefereeCapability.MOTION_TILT),
            "Dare Pose/Smile + Shake Referee"
        )
        MainGameMode.WAVELENGTH -> ModeRefereeProfile(
            mode, setOf(RefereeCapability.WORD_CLUE),
            "Spectrum Clue Integrity Referee"
        )
        MainGameMode.JUST_ONE -> ModeRefereeProfile(
            mode, setOf(RefereeCapability.WORD_CLUE),
            "Duplicate & Root-Word Clue Referee"
        )
        MainGameMode.MONIKERS -> ModeRefereeProfile(
            mode, setOf(RefereeCapability.OFFLINE_VOICE, RefereeCapability.MOTION_TILT, RefereeCapability.WORD_CLUE),
            "Offline Voice + Tilt Gesture Referee"
        )
        MainGameMode.TELESTRATIONS -> ModeRefereeProfile(
            mode, setOf(RefereeCapability.DRAWING, RefereeCapability.WORD_CLUE),
            "Drawing Integrity + Guess Referee"
        )
        MainGameMode.DECRYPTO -> ModeRefereeProfile(
            mode, setOf(RefereeCapability.WORD_CLUE),
            "Cipher Clue Root-Word Referee"
        )
        MainGameMode.SECRET_COUNCIL -> ModeRefereeProfile(
            mode, setOf(RefereeCapability.WORD_CLUE),
            "Vote & Role Integrity Referee"
        )
        MainGameMode.MYSTERY_HEIST -> ModeRefereeProfile(
            mode, setOf(RefereeCapability.WORD_CLUE),
            "Forensic Clue & Deduction Referee"
        )
        MainGameMode.SO_CLOVER -> ModeRefereeProfile(
            mode, setOf(RefereeCapability.WORD_CLUE),
            "Clover Link Root-Word Referee"
        )
        MainGameMode.DEEP_TALKS -> ModeRefereeProfile(
            mode, setOf(RefereeCapability.OFFLINE_VOICE, RefereeCapability.WORD_CLUE),
            "Prompt & Mic Turn Referee"
        )
        MainGameMode.HUGOT -> ModeRefereeProfile(
            mode, setOf(RefereeCapability.WORD_CLUE, RefereeCapability.OFFLINE_VOICE),
            "Line Match & Delivery Referee"
        )
        MainGameMode.PARANOIA -> ModeRefereeProfile(
            mode, setOf(RefereeCapability.MOTION_TILT, RefereeCapability.WORD_CLUE),
            "Shake-to-Flip Coin Referee"
        )
        MainGameMode.CHARADES -> ModeRefereeProfile(
            mode, setOf(RefereeCapability.MOTION_TILT, RefereeCapability.OFFLINE_VOICE, RefereeCapability.CAMERA_POSE_FACE),
            "Tilt Nod/Pass + Silent Voice Referee"
        )
        MainGameMode.COMEDY_GOD -> ModeRefereeProfile(
            mode, setOf(RefereeCapability.WORD_CLUE, RefereeCapability.CAMERA_POSE_FACE),
            "Joke Originality + Laugh Detector"
        )
        MainGameMode.MOST_LIKELY_TO -> ModeRefereeProfile(
            mode, setOf(RefereeCapability.WORD_CLUE, RefereeCapability.CAMERA_POSE_FACE),
            "Vote & Dare Challenge Referee"
        )
        MainGameMode.CODENAMES -> ModeRefereeProfile(
            mode, setOf(RefereeCapability.WORD_CLUE),
            "Spymaster Root-Word & Board Referee"
        )
        MainGameMode.INSIDER -> ModeRefereeProfile(
            mode, setOf(RefereeCapability.WORD_CLUE, RefereeCapability.OFFLINE_VOICE),
            "20-Questions & Secret Word Referee"
        )
        MainGameMode.COLOR_HUNT -> ModeRefereeProfile(
            mode, setOf(RefereeCapability.CAMERA_POSE_FACE, RefereeCapability.MOTION_TILT),
            "Camera Hue / Motion Referee"
        )
        MainGameMode.HOLE_IN_THE_WALL -> ModeRefereeProfile(
            mode, setOf(RefereeCapability.CAMERA_POSE_FACE),
            "ML Kit Pose Silhouette Referee"
        )
        MainGameMode.TIK_TIK_BANANA -> ModeRefereeProfile(
            mode, setOf(RefereeCapability.MOTION_TILT, RefereeCapability.OFFLINE_VOICE),
            "Shake-to-Pass Fuse + Voice Referee"
        )
    }
}
