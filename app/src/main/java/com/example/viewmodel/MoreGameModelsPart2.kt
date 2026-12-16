package com.example.viewmodel

import com.example.data.PartyPackDeckFull
import com.example.data.PlayerEntity
import kotlin.random.Random

// =====================================================================
// MODE 15: MOST LIKELY TO (Hybrid: 1-Phone Shield OR Multi-Phone Vote)
// =====================================================================

enum class MostLikelyPhase {
    SHIELD_PASS,
    SECRET_VOTE,
    TALLY_REVEAL,
    CONSEQUENCE_CARD,
    GAME_OVER
}

data class MostLikelyToSessionState(
    val groupName: String = "",
    val players: List<PlayerEntity> = emptyList(),
    val questionPool: List<String> = emptyList(),
    val consequencePool: List<String> = emptyList(),
    val questionCursor: Int = 0,
    val consequenceCursor: Int = 0,
    val roundNumber: Int = 1,
    val roundLimit: Int = 8,
    val consequencesEnabled: Boolean = true,
    val votesByVoterId: Map<String, String> = emptyMap(),
    val voterCursor: Int = 0,
    val runoffCandidates: List<PlayerEntity> = emptyList(),
    val spotlightCountsByPlayerId: Map<String, Int> = emptyMap(),
    val activeConsequenceText: String = "",
    val phase: MostLikelyPhase = MostLikelyPhase.SHIELD_PASS
) {
    val currentQuestion: String
        get() = questionPool.getOrNull(questionCursor % questionPool.size.coerceAtLeast(1))
            ?: "Most likely to pack three extra outfits for a two-day trip"

    val currentSingleVoter: PlayerEntity?
        get() = players.getOrNull(voterCursor)

    val candidatePool: List<PlayerEntity>
        get() = runoffCandidates.ifEmpty { players }

    val tallies: Map<String, Int>
        get() = votesByVoterId.values.groupingBy { it }.eachCount()

    val topVoteCount: Int
        get() = tallies.values.maxOrNull() ?: 0

    val topPlayerIds: List<String>
        get() = if (topVoteCount <= 0) emptyList() else tallies.filterValues { it == topVoteCount }.keys.toList()

    val isTie: Boolean
        get() = topPlayerIds.size > 1
}

object MostLikelyToRules {
    private val fallbackQuestions = listOf(
        "Most likely to cry happy tears at a puppy video",
        "Most likely to build an entire spreadsheet before a casual picnic",
        "Most likely to make friends with everyone in line at a coffee shop",
        "Most likely to leave 47 browser tabs open for three months"
    )
    private val fallbackConsequences = listOf(
        "Do a joyful 5-second weather-anchor forecast for tomorrow!",
        "Give the table an enthusiastic 1-sentence movie trailer voiceover.",
        "Share your proudest tiny win from this week with dramatic applause."
    )

    fun createSession(
        groupName: String,
        players: List<PlayerEntity>,
        roundLimit: Int = 8,
        consequencesEnabled: Boolean = true,
        singlePhoneMode: Boolean = true,
        pack: PartyPackDeckFull? = null,
        random: Random = Random.Default
    ): MostLikelyToSessionState {
        val qs = pack?.items?.filter { it.itemKind != "CONSEQUENCE" }?.map { it.primaryText }
            .orEmpty().ifEmpty { fallbackQuestions }.shuffled(random)
        val cs = pack?.items?.filter { it.itemKind == "CONSEQUENCE" }?.map { it.primaryText }
            .orEmpty().ifEmpty { fallbackConsequences }.shuffled(random)

        return MostLikelyToSessionState(
            groupName = groupName,
            players = players,
            questionPool = qs,
            consequencePool = cs,
            roundLimit = roundLimit.coerceIn(3, 20),
            consequencesEnabled = consequencesEnabled,
            spotlightCountsByPlayerId = players.associate { it.id to 0 },
            phase = if (singlePhoneMode) MostLikelyPhase.SHIELD_PASS else MostLikelyPhase.SECRET_VOTE
        )
    }

    fun castVote(
        state: MostLikelyToSessionState,
        voterId: String,
        targetPlayerId: String,
        singlePhoneMode: Boolean
    ): MostLikelyToSessionState {
        val validIds = state.candidatePool.map { it.id }.toSet()
        if (targetPlayerId !in validIds) return state
        val updated = state.votesByVoterId + (voterId to targetPlayerId)
        return if (singlePhoneMode) {
            val nextIdx = state.voterCursor + 1
            if (nextIdx >= state.players.size) {
                finalizeTally(state.copy(votesByVoterId = updated))
            } else {
                state.copy(
                    votesByVoterId = updated,
                    voterCursor = nextIdx,
                    phase = MostLikelyPhase.SHIELD_PASS
                )
            }
        } else {
            val allIn = state.players.all { it.id in updated }
            if (allIn) finalizeTally(state.copy(votesByVoterId = updated))
            else state.copy(votesByVoterId = updated)
        }
    }

    fun finalizeTally(state: MostLikelyToSessionState): MostLikelyToSessionState {
        val counts = state.votesByVoterId.values.groupingBy { it }.eachCount()
        val maxV = counts.values.maxOrNull() ?: 0
        val winners = if (maxV > 0) counts.filterValues { it == maxV }.keys.toList() else emptyList()
        val updatedSpotlights = state.spotlightCountsByPlayerId.toMutableMap()
        if (winners.size == 1) {
            val w = winners.first()
            updatedSpotlights[w] = (updatedSpotlights[w] ?: 0) + 1
        }
        return state.copy(
            spotlightCountsByPlayerId = updatedSpotlights,
            phase = MostLikelyPhase.TALLY_REVEAL
        )
    }

    fun startRunoff(state: MostLikelyToSessionState, singlePhoneMode: Boolean): MostLikelyToSessionState {
        val tiedSet = state.topPlayerIds.toSet()
        val candidates = state.players.filter { it.id in tiedSet }.ifEmpty { state.players }
        return state.copy(
            runoffCandidates = candidates,
            votesByVoterId = emptyMap(),
            voterCursor = 0,
            phase = if (singlePhoneMode) MostLikelyPhase.SHIELD_PASS else MostLikelyPhase.SECRET_VOTE
        )
    }

    fun showConsequence(state: MostLikelyToSessionState): MostLikelyToSessionState {
        val pool = state.consequencePool.ifEmpty { fallbackConsequences }
        val text = pool[state.consequenceCursor % pool.size]
        val winners = state.topPlayerIds
        val updatedSpotlights = if (winners.size > 1) {
            state.spotlightCountsByPlayerId.toMutableMap().apply {
                winners.forEach { id -> this[id] = (this[id] ?: 0) + 1 }
            }
        } else state.spotlightCountsByPlayerId
        return state.copy(
            spotlightCountsByPlayerId = updatedSpotlights,
            activeConsequenceText = text,
            consequenceCursor = state.consequenceCursor + 1,
            phase = MostLikelyPhase.CONSEQUENCE_CARD
        )
    }

    fun nextRound(state: MostLikelyToSessionState, singlePhoneMode: Boolean): MostLikelyToSessionState {
        if (state.roundNumber >= state.roundLimit) {
            return state.copy(phase = MostLikelyPhase.GAME_OVER)
        }
        return state.copy(
            roundNumber = state.roundNumber + 1,
            questionCursor = (state.questionCursor + 1) % state.questionPool.size.coerceAtLeast(1),
            votesByVoterId = emptyMap(),
            voterCursor = 0,
            runoffCandidates = emptyList(),
            activeConsequenceText = "",
            phase = if (singlePhoneMode) MostLikelyPhase.SHIELD_PASS else MostLikelyPhase.SECRET_VOTE
        )
    }
}

// =====================================================================
// MODE 16: CODENAMES (Multi-Phone Required — 5x5 Grid + Lockout Hazard)
// =====================================================================

enum class CodenamesTeam(val label: String) {
    RED("Red Team"),
    BLUE("Blue Team")
}

enum class CodenamesTileType(val label: String) {
    RED("RED"),
    BLUE("BLUE"),
    NEUTRAL("NEUTRAL"),
    LOCKOUT("LOCKOUT") // 100% JW-friendly Alarm / Lockout tile
}

data class CodenamesTile(
    val index: Int,
    val word: String,
    val type: CodenamesTileType,
    val revealed: Boolean = false
)

enum class CodenamesPhase {
    TEAM_SETUP,
    GIVE_CLUE,
    OPERATIVE_GUESS,
    GAME_OVER
}

data class CodenamesSessionState(
    val groupName: String = "",
    val players: List<PlayerEntity> = emptyList(),
    val startingTeam: CodenamesTeam = CodenamesTeam.RED,
    val activeTeam: CodenamesTeam = CodenamesTeam.RED,
    val redSpymasterId: String? = null,
    val blueSpymasterId: String? = null,
    val redOperativeIds: Set<String> = emptySet(),
    val blueOperativeIds: Set<String> = emptySet(),
    val tiles: List<CodenamesTile> = emptyList(),
    val currentClueWord: String = "",
    val currentClueNumber: Int = 1,
    val guessesRemaining: Int = 0,
    val winnerTeam: CodenamesTeam? = null,
    val endedByLockout: Boolean = false,
    val statusLog: String = "",
    val phase: CodenamesPhase = CodenamesPhase.TEAM_SETUP
) {
    val redRemaining: Int
        get() = tiles.count { it.type == CodenamesTileType.RED && !it.revealed }

    val blueRemaining: Int
        get() = tiles.count { it.type == CodenamesTileType.BLUE && !it.revealed }

    fun isSpymaster(playerId: String): Boolean =
        playerId == redSpymasterId || playerId == blueSpymasterId

    fun teamOf(playerId: String): CodenamesTeam? = when {
        playerId == redSpymasterId || playerId in redOperativeIds -> CodenamesTeam.RED
        playerId == blueSpymasterId || playerId in blueOperativeIds -> CodenamesTeam.BLUE
        else -> null
    }
}

object CodenamesRules {
    private val fallbackWords = listOf(
        "Anchor", "Apple", "Bakery", "Balloon", "Bridge", "Button", "Camera",
        "Canyon", "Castle", "Clock", "Cloud", "Compass", "Coral", "Crown",
        "Diamond", "Dolphin", "Echo", "Feather", "Forest", "Garden", "Harbor",
        "Island", "Lantern", "Lighthouse", "Rainbow", "Rocket", "Sunrise", "Umbrella"
    )

    fun createSession(
        groupName: String,
        players: List<PlayerEntity>,
        pack: PartyPackDeckFull? = null,
        random: Random = Random.Default
    ): CodenamesSessionState {
        val startingTeam = if (random.nextBoolean()) CodenamesTeam.RED else CodenamesTeam.BLUE
        val secondTeam = if (startingTeam == CodenamesTeam.RED) CodenamesTeam.BLUE else CodenamesTeam.RED
        val words = (pack?.items?.map { it.primaryText }.orEmpty() + fallbackWords)
            .distinct()
            .shuffled(random)
            .take(25)

        val typeList = buildList {
            repeat(9) { add(if (startingTeam == CodenamesTeam.RED) CodenamesTileType.RED else CodenamesTileType.BLUE) }
            repeat(8) { add(if (secondTeam == CodenamesTeam.RED) CodenamesTileType.RED else CodenamesTileType.BLUE) }
            repeat(7) { add(CodenamesTileType.NEUTRAL) }
            add(CodenamesTileType.LOCKOUT)
        }.shuffled(random)

        val tiles = words.indices.map { i ->
            CodenamesTile(index = i, word = words[i], type = typeList[i], revealed = false)
        }

        val redGroup = players.filterIndexed { i, _ -> i % 2 == 0 }
        val blueGroup = players.filterIndexed { i, _ -> i % 2 != 0 }.ifEmpty { listOfNotNull(players.lastOrNull()) }
        val redSpy = redGroup.firstOrNull()?.id
        val blueSpy = blueGroup.firstOrNull { it.id != redSpy }?.id ?: blueGroup.firstOrNull()?.id
        val redOps = redGroup.filter { it.id != redSpy }.map { it.id }.toSet()
        val blueOps = blueGroup.filter { it.id != blueSpy }.map { it.id }.toSet()

        return CodenamesSessionState(
            groupName = groupName,
            players = players,
            startingTeam = startingTeam,
            activeTeam = startingTeam,
            redSpymasterId = redSpy,
            blueSpymasterId = blueSpy,
            redOperativeIds = redOps,
            blueOperativeIds = blueOps,
            tiles = tiles,
            statusLog = "${startingTeam.label} goes first (9 words)!",
            phase = CodenamesPhase.TEAM_SETUP
        )
    }

    fun assignRole(
        state: CodenamesSessionState,
        playerId: String,
        team: CodenamesTeam,
        asSpymaster: Boolean
    ): CodenamesSessionState {
        var rSpy = if (state.redSpymasterId == playerId) null else state.redSpymasterId
        var bSpy = if (state.blueSpymasterId == playerId) null else state.blueSpymasterId
        val rOps = (state.redOperativeIds - playerId).toMutableSet()
        val bOps = (state.blueOperativeIds - playerId).toMutableSet()

        if (asSpymaster) {
            if (team == CodenamesTeam.RED) {
                rSpy?.let { rOps.add(it) }
                rSpy = playerId
            } else {
                bSpy?.let { bOps.add(it) }
                bSpy = playerId
            }
        } else {
            if (team == CodenamesTeam.RED) rOps.add(playerId) else bOps.add(playerId)
        }
        return state.copy(
            redSpymasterId = rSpy,
            blueSpymasterId = bSpy,
            redOperativeIds = rOps,
            blueOperativeIds = bOps
        )
    }

    fun submitClue(
        state: CodenamesSessionState,
        clueWord: String,
        clueNumber: Int
    ): CodenamesSessionState {
        val clean = clueWord.trim().split(Regex("\\s+")).firstOrNull().orEmpty()
        if (clean.isBlank()) return state
        val num = clueNumber.coerceIn(0, 9)
        val allowedGuesses = if (num == 0) 25 else num + 1
        return state.copy(
            currentClueWord = clean.uppercase(),
            currentClueNumber = num,
            guessesRemaining = allowedGuesses,
            statusLog = "${state.activeTeam.label} Clue: \"${clean.uppercase()}\" ($num)",
            phase = CodenamesPhase.OPERATIVE_GUESS
        )
    }

    fun revealTile(state: CodenamesSessionState, tileIndex: Int): CodenamesSessionState {
        if (state.phase != CodenamesPhase.OPERATIVE_GUESS) return state
        val tile = state.tiles.getOrNull(tileIndex) ?: return state
        if (tile.revealed) return state

        val updatedTiles = state.tiles.map { if (it.index == tileIndex) it.copy(revealed = true) else it }
        val activeType = if (state.activeTeam == CodenamesTeam.RED) CodenamesTileType.RED else CodenamesTileType.BLUE
        val otherTeam = if (state.activeTeam == CodenamesTeam.RED) CodenamesTeam.BLUE else CodenamesTeam.RED

        if (tile.type == CodenamesTileType.LOCKOUT) {
            return state.copy(
                tiles = updatedTiles,
                winnerTeam = otherTeam,
                endedByLockout = true,
                statusLog = "LOCKOUT ALARM on ${tile.word}! ${otherTeam.label} wins!",
                phase = CodenamesPhase.GAME_OVER
            )
        }

        val redLeft = updatedTiles.count { it.type == CodenamesTileType.RED && !it.revealed }
        val blueLeft = updatedTiles.count { it.type == CodenamesTileType.BLUE && !it.revealed }
        if (redLeft == 0) {
            return state.copy(
                tiles = updatedTiles,
                winnerTeam = CodenamesTeam.RED,
                statusLog = "Red Team uncovered all words!",
                phase = CodenamesPhase.GAME_OVER
            )
        }
        if (blueLeft == 0) {
            return state.copy(
                tiles = updatedTiles,
                winnerTeam = CodenamesTeam.BLUE,
                statusLog = "Blue Team uncovered all words!",
                phase = CodenamesPhase.GAME_OVER
            )
        }

        return if (tile.type == activeType) {
            val nextGuesses = (state.guessesRemaining - 1).coerceAtLeast(0)
            if (nextGuesses <= 0) {
                state.copy(
                    tiles = updatedTiles,
                    activeTeam = otherTeam,
                    guessesRemaining = 0,
                    statusLog = "${tile.word} matched! Max guesses reached — ${otherTeam.label}'s turn.",
                    phase = CodenamesPhase.GIVE_CLUE
                )
            } else {
                state.copy(
                    tiles = updatedTiles,
                    guessesRemaining = nextGuesses,
                    statusLog = "${tile.word} matched! ($nextGuesses guesses left)"
                )
            }
        } else {
            state.copy(
                tiles = updatedTiles,
                activeTeam = otherTeam,
                guessesRemaining = 0,
                statusLog = "${tile.word} (${tile.type.label}) ended the turn — ${otherTeam.label}'s turn!",
                phase = CodenamesPhase.GIVE_CLUE
            )
        }
    }

    fun endTurn(state: CodenamesSessionState): CodenamesSessionState {
        if (state.phase != CodenamesPhase.OPERATIVE_GUESS) return state
        val nextTeam = if (state.activeTeam == CodenamesTeam.RED) CodenamesTeam.BLUE else CodenamesTeam.RED
        return state.copy(
            activeTeam = nextTeam,
            guessesRemaining = 0,
            statusLog = "${nextTeam.label}'s turn to give a clue.",
            phase = CodenamesPhase.GIVE_CLUE
        )
    }
}

// =====================================================================
// MODE 17: INSIDER (Classic + Insider Black, Hybrid 1-Phone / Multi-Phone)
// =====================================================================

enum class InsiderVariation(val label: String) {
    CLASSIC("Classic"),
    BLACK("Insider Black")
}

enum class InsiderRole(val label: String) {
    MASTER("Master"),
    INSIDER("Insider"),
    FOLLOWER("Follower"),
    COMMONS("Commons")
}

enum class InsiderPhase {
    ROLE_PEEK_SHIELD,
    ROLE_PEEK_CARD,
    QUIZ_ACTIVE,
    DEDUCTION_VOTE_1_SHIELD,
    DEDUCTION_VOTE_1,
    DEDUCTION_VOTE_2_SHIELD,
    DEDUCTION_VOTE_2,
    TIE_BREAK_CHOICE,
    ROUND_RESULT
}

data class InsiderSessionState(
    val groupName: String = "",
    val players: List<PlayerEntity> = emptyList(),
    val variation: InsiderVariation = InsiderVariation.CLASSIC,
    val teamBattleEnabled: Boolean = false,
    val teamAlphaIds: Set<String> = emptySet(),
    val teamBetaIds: Set<String> = emptySet(),
    val rolesByPlayerId: Map<String, InsiderRole> = emptyMap(),
    val masterId: String = "",
    val insiderId: String = "",
    val followerId: String? = null,
    val secretWord: String = "",
    val offLimitsRule: String = "",
    val quizSecondsTotal: Int = 300,
    val quizSecondsRemaining: Int = 300,
    val remainingSecondsAtGuess: Int = 0,
    val deductionSecondsRemaining: Int = 0,
    val yesCount: Int = 0,
    val noCount: Int = 0,
    val dontKnowCount: Int = 0,
    val guesserId: String? = null,
    val vote1YesByVoterId: Map<String, Boolean> = emptyMap(),
    val vote2SuspectByVoterId: Map<String, String> = emptyMap(),
    val tiedSuspectIds: List<String> = emptyList(),
    val accusedPlayerId: String? = null,
    val commonsWon: Boolean? = null,
    val outcomeSummary: String = "",
    val peekCursor: Int = 0,
    val peekedUids: Set<String> = emptySet(),
    val voteCursor: Int = 0,
    val phase: InsiderPhase = InsiderPhase.ROLE_PEEK_SHIELD
) {
    val activePeekPlayer: PlayerEntity?
        get() = players.getOrNull(peekCursor)

    val nonMasterVoters: List<PlayerEntity>
        get() = players.filter { it.id != masterId }.ifEmpty { players }

    val activeVoter: PlayerEntity?
        get() = nonMasterVoters.getOrNull(voteCursor)
}

object InsiderRules {
    private val classicFallbackWords = listOf(
        "Bicycle", "Strawberry", "Backpack", "Umbrella", "Toothbrush", "Telescope", "Pancake"
    )
    private val blackFallbackWords = listOf(
        "Deja Vu", "Traffic Jam", "Nostalgia", "Wi-Fi Signal", "Midnight Snack", "Golden Hour"
    )
    private val fallbackOffLimits = listOf(
        "No asking about colors!",
        "No asking about size, weight, or dimensions!",
        "No asking 'Is it alive?'"
    )

    fun createSession(
        groupName: String,
        players: List<PlayerEntity>,
        variation: InsiderVariation = InsiderVariation.CLASSIC,
        quizSecondsTotal: Int = 300,
        teamBattleRequested: Boolean = false,
        singlePhoneMode: Boolean = true,
        pack: PartyPackDeckFull? = null,
        random: Random = Random.Default
    ): InsiderSessionState {
        val shuffledPlayers = players.shuffled(random)
        val master = shuffledPlayers.first()
        val nonMasters = shuffledPlayers.drop(1).ifEmpty { listOf(master) }
        val insider = nonMasters.first()
        val follower = if (variation == InsiderVariation.BLACK && players.size >= 6 && nonMasters.size >= 2) {
            nonMasters[1]
        } else null

        val roles = mutableMapOf<String, InsiderRole>()
        players.forEach { p ->
            roles[p.id] = when (p.id) {
                master.id -> InsiderRole.MASTER
                insider.id -> InsiderRole.INSIDER
                follower?.id -> InsiderRole.FOLLOWER
                else -> InsiderRole.COMMONS
            }
        }

        val wordKind = if (variation == InsiderVariation.BLACK) "BLACK_WORD" else "WORD"
        val words = pack?.items?.filter { it.itemKind == wordKind || (variation == InsiderVariation.CLASSIC && it.itemKind == "DEFAULT") }
            ?.map { it.primaryText }.orEmpty()
            .ifEmpty { if (variation == InsiderVariation.BLACK) blackFallbackWords else classicFallbackWords }
        val chosenWord = words.random(random)

        val offLimits = if (variation == InsiderVariation.BLACK) {
            pack?.items?.filter { it.itemKind == "OFF_LIMITS" }?.map { it.primaryText }.orEmpty()
                .ifEmpty { fallbackOffLimits }.random(random)
        } else ""

        val teamBattle = variation == InsiderVariation.BLACK && teamBattleRequested && players.size >= 8
        val alpha = mutableSetOf<String>()
        val beta = mutableSetOf<String>()
        if (teamBattle) {
            nonMasters.forEachIndexed { idx, p ->
                if (idx % 2 == 0) alpha.add(p.id) else beta.add(p.id)
            }
        }

        return InsiderSessionState(
            groupName = groupName,
            players = players,
            variation = variation,
            teamBattleEnabled = teamBattle,
            teamAlphaIds = alpha,
            teamBetaIds = beta,
            rolesByPlayerId = roles,
            masterId = master.id,
            insiderId = insider.id,
            followerId = follower?.id,
            secretWord = chosenWord,
            offLimitsRule = offLimits,
            quizSecondsTotal = quizSecondsTotal.coerceIn(120, 420),
            quizSecondsRemaining = quizSecondsTotal.coerceIn(120, 420),
            phase = if (singlePhoneMode) InsiderPhase.ROLE_PEEK_SHIELD else InsiderPhase.ROLE_PEEK_CARD
        )
    }

    fun markWordGuessed(
        state: InsiderSessionState,
        guesserId: String,
        singlePhoneMode: Boolean
    ): InsiderSessionState {
        val elapsed = (state.quizSecondsTotal - state.quizSecondsRemaining).coerceAtLeast(30)
        val deductionSecs = state.quizSecondsRemaining.coerceAtLeast(30)
        return state.copy(
            guesserId = guesserId,
            remainingSecondsAtGuess = elapsed,
            deductionSecondsRemaining = deductionSecs,
            vote1YesByVoterId = emptyMap(),
            vote2SuspectByVoterId = emptyMap(),
            voteCursor = 0,
            phase = if (singlePhoneMode) InsiderPhase.DEDUCTION_VOTE_1_SHIELD else InsiderPhase.DEDUCTION_VOTE_1
        )
    }

    fun markTimedOut(state: InsiderSessionState): InsiderSessionState = state.copy(
        quizSecondsRemaining = 0,
        commonsWon = false,
        outcomeSummary = "Time ran out! Everyone loses this round.",
        phase = InsiderPhase.ROUND_RESULT
    )

    fun submitVote1(
        state: InsiderSessionState,
        voterId: String,
        isGuesserInsider: Boolean,
        singlePhoneMode: Boolean
    ): InsiderSessionState {
        val updated = state.vote1YesByVoterId + (voterId to isGuesserInsider)
        return if (singlePhoneMode) {
            val nextIdx = state.voteCursor + 1
            if (nextIdx >= state.nonMasterVoters.size) {
                resolveVote1(state.copy(vote1YesByVoterId = updated), singlePhoneMode = true)
            } else {
                state.copy(vote1YesByVoterId = updated, voteCursor = nextIdx, phase = InsiderPhase.DEDUCTION_VOTE_1_SHIELD)
            }
        } else {
            if (state.nonMasterVoters.all { it.id in updated }) {
                resolveVote1(state.copy(vote1YesByVoterId = updated), singlePhoneMode = false)
            } else {
                state.copy(vote1YesByVoterId = updated)
            }
        }
    }

    fun resolveVote1(state: InsiderSessionState, singlePhoneMode: Boolean): InsiderSessionState {
        val yesVotes = state.vote1YesByVoterId.values.count { it }
        val noVotes = state.vote1YesByVoterId.size - yesVotes
        return if (yesVotes > noVotes) {
            val accused = state.guesserId
            val caught = accused == state.insiderId
            state.copy(
                accusedPlayerId = accused,
                commonsWon = caught,
                outcomeSummary = if (caught) {
                    "Majority accused the Guesser — and caught the Insider!"
                } else {
                    "Majority accused the Guesser, who wasn't the Insider. Insider wins!"
                },
                phase = InsiderPhase.ROUND_RESULT
            )
        } else {
            state.copy(
                voteCursor = 0,
                phase = if (singlePhoneMode) InsiderPhase.DEDUCTION_VOTE_2_SHIELD else InsiderPhase.DEDUCTION_VOTE_2
            )
        }
    }

    fun submitVote2(
        state: InsiderSessionState,
        voterId: String,
        suspectId: String,
        singlePhoneMode: Boolean
    ): InsiderSessionState {
        val updated = state.vote2SuspectByVoterId + (voterId to suspectId)
        return if (singlePhoneMode) {
            val nextIdx = state.voteCursor + 1
            if (nextIdx >= state.nonMasterVoters.size) {
                resolveVote2(state.copy(vote2SuspectByVoterId = updated))
            } else {
                state.copy(vote2SuspectByVoterId = updated, voteCursor = nextIdx, phase = InsiderPhase.DEDUCTION_VOTE_2_SHIELD)
            }
        } else {
            if (state.nonMasterVoters.all { it.id in updated }) {
                resolveVote2(state.copy(vote2SuspectByVoterId = updated))
            } else {
                state.copy(vote2SuspectByVoterId = updated)
            }
        }
    }

    fun resolveVote2(state: InsiderSessionState): InsiderSessionState {
        val counts = state.vote2SuspectByVoterId.values.groupingBy { it }.eachCount()
        val maxVotes = counts.values.maxOrNull() ?: 0
        val topIds = counts.filterValues { it == maxVotes }.keys.toList()
        if (topIds.size > 1) {
            return state.copy(
                tiedSuspectIds = topIds,
                phase = InsiderPhase.TIE_BREAK_CHOICE
            )
        }
        val accused = topIds.firstOrNull()
        val caught = accused == state.insiderId
        return state.copy(
            accusedPlayerId = accused,
            commonsWon = caught,
            outcomeSummary = if (caught) {
                "Group unmasked the Insider! Commons & Master win!"
            } else {
                "Wrong suspect accused! The Insider slipped away!"
            },
            phase = InsiderPhase.ROUND_RESULT
        )
    }

    fun resolveTieBreak(state: InsiderSessionState, chosenSuspectId: String): InsiderSessionState {
        val caught = chosenSuspectId == state.insiderId
        return state.copy(
            accusedPlayerId = chosenSuspectId,
            commonsWon = caught,
            outcomeSummary = if (caught) {
                "Guesser broke the tie and caught the Insider!"
            } else {
                "Tie-break accused the wrong player — Insider wins!"
            },
            phase = InsiderPhase.ROUND_RESULT
        )
    }
}
