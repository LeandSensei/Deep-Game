package com.example.viewmodel

import com.example.data.PartyPackDeckFull
import com.example.data.PlayerEntity
import kotlin.random.Random

// =====================================================================
// MODE 11: HUGOT (Hybrid: 1-Phone Pass & Peek OR Multi-Phone Sync)
// =====================================================================

enum class HugotPhase {
    MASTER_REVEAL_PROMPT,
    PLAYER_PICK_SHIELD,
    PLAYER_PICK_WORD,
    REVEAL_AND_DELIVER,
    ROUND_WINNER,
    GAME_OVER
}

data class HugotSessionState(
    val groupName: String = "",
    val players: List<PlayerEntity> = emptyList(),
    val masterIndex: Int = 0,
    val roundNumber: Int = 1,
    val targetScore: Int = 5,
    val promptPool: List<String> = emptyList(),
    val promptCursor: Int = 0,
    val wordPool: List<String> = emptyList(),
    val wordCursor: Int = 0,
    val handsByPlayerId: Map<String, List<String>> = emptyMap(),
    val swappedThisRoundIds: Set<String> = emptySet(),
    val chosenWordByPlayerId: Map<String, String> = emptyMap(),
    val scoresByPlayerId: Map<String, Int> = emptyMap(),
    val pickerOrder: List<PlayerEntity> = emptyList(),
    val pickerCursor: Int = 0,
    val lastRoundWinnerId: String? = null,
    val phase: HugotPhase = HugotPhase.MASTER_REVEAL_PROMPT
) {
    val currentMaster: PlayerEntity?
        get() = players.getOrNull(masterIndex % players.size.coerceAtLeast(1))

    val currentPrompt: String
        get() = promptPool.getOrNull(promptCursor % promptPool.size.coerceAtLeast(1))
            ?: "When your coffee kicks in right before bedtime..."

    val currentSinglePhonePicker: PlayerEntity?
        get() = pickerOrder.getOrNull(pickerCursor)

    val overallWinner: PlayerEntity?
        get() = players.maxByOrNull { scoresByPlayerId[it.id] ?: 0 }
}

object HugotRules {
    private val fallbackPrompts = listOf(
        "Kapag Monday morning traffic sa EDSA at na-miss mo yung jeep...",
        "Checking the weather app only after getting soaked...",
        "Tuwing payday pero pagtingin mo sa wallet, bills agad...",
        "When you rehearse a joke in your head and nobody hears it..."
    )
    private val fallbackWords = listOf(
        "Kape", "Traffic", "Wi-Fi", "Payong", "Resibo", "Alon", "Bituin",
        "Jeepney", "Pandesal", "Alarm", "Sapatos", "Unan", "Sabaw",
        "Umbrella", "Battery", "Backpack", "Pancake", "Headphones", "Compass", "Popcorn"
    )

    fun createSession(
        groupName: String,
        players: List<PlayerEntity>,
        targetScore: Int = 5,
        pack: PartyPackDeckFull? = null,
        singlePhoneMode: Boolean = true,
        random: Random = Random.Default
    ): HugotSessionState {
        val prompts = pack?.items?.filter { it.itemKind == "PROMPT" }?.map { it.primaryText }
            .orEmpty().ifEmpty { fallbackPrompts }.shuffled(random)
        val words = pack?.items?.filter { it.itemKind == "WORD" }?.map { it.primaryText }
            .orEmpty().ifEmpty { fallbackWords }.shuffled(random)

        val master = players.firstOrNull()
        val nonMasters = players.filter { it.id != master?.id }
        var cursor = 0
        val hands = mutableMapOf<String, List<String>>()
        nonMasters.forEach { p ->
            val hand = (0 until 5).map {
                val w = words[cursor % words.size]
                cursor++
                w
            }
            hands[p.id] = hand
        }
        return HugotSessionState(
            groupName = groupName,
            players = players,
            masterIndex = 0,
            roundNumber = 1,
            targetScore = targetScore.coerceIn(3, 12),
            promptPool = prompts,
            promptCursor = 0,
            wordPool = words,
            wordCursor = cursor,
            handsByPlayerId = hands,
            scoresByPlayerId = players.associate { it.id to 0 },
            pickerOrder = nonMasters,
            pickerCursor = 0,
            phase = if (singlePhoneMode) HugotPhase.MASTER_REVEAL_PROMPT else HugotPhase.PLAYER_PICK_WORD
        )
    }

    fun swapCardInHand(state: HugotSessionState, playerId: String, cardIndex: Int): HugotSessionState {
        if (playerId in state.swappedThisRoundIds) return state
        val hand = state.handsByPlayerId[playerId] ?: return state
        if (cardIndex !in hand.indices || state.wordPool.isEmpty()) return state
        val newWord = state.wordPool[state.wordCursor % state.wordPool.size]
        val updatedHand = hand.toMutableList().apply { this[cardIndex] = newWord }
        return state.copy(
            handsByPlayerId = state.handsByPlayerId + (playerId to updatedHand),
            wordCursor = state.wordCursor + 1,
            swappedThisRoundIds = state.swappedThisRoundIds + playerId
        )
    }

    fun pickWord(
        state: HugotSessionState,
        playerId: String,
        word: String,
        singlePhoneMode: Boolean
    ): HugotSessionState {
        val currentHand = state.handsByPlayerId[playerId].orEmpty()
        if (word !in currentHand) return state
        val nextWord = if (state.wordPool.isNotEmpty()) state.wordPool[state.wordCursor % state.wordPool.size] else word
        val refreshedHand = currentHand.toMutableList().apply {
            val idx = indexOf(word)
            if (idx >= 0) this[idx] = nextWord
        }
        val updatedChosen = state.chosenWordByPlayerId + (playerId to word)
        val updatedHands = state.handsByPlayerId + (playerId to refreshedHand)
        val nextWordCursor = state.wordCursor + 1

        return if (singlePhoneMode) {
            val nextPicker = state.pickerCursor + 1
            if (nextPicker >= state.pickerOrder.size) {
                state.copy(
                    handsByPlayerId = updatedHands,
                    wordCursor = nextWordCursor,
                    chosenWordByPlayerId = updatedChosen,
                    phase = HugotPhase.REVEAL_AND_DELIVER
                )
            } else {
                state.copy(
                    handsByPlayerId = updatedHands,
                    wordCursor = nextWordCursor,
                    chosenWordByPlayerId = updatedChosen,
                    pickerCursor = nextPicker,
                    phase = HugotPhase.PLAYER_PICK_SHIELD
                )
            }
        } else {
            val allPicked = state.pickerOrder.all { it.id in updatedChosen }
            state.copy(
                handsByPlayerId = updatedHands,
                wordCursor = nextWordCursor,
                chosenWordByPlayerId = updatedChosen,
                phase = if (allPicked) HugotPhase.REVEAL_AND_DELIVER else state.phase
            )
        }
    }

    fun awardWinner(state: HugotSessionState, winnerId: String): HugotSessionState {
        val updatedScores = state.scoresByPlayerId.toMutableMap()
        val newScore = (updatedScores[winnerId] ?: 0) + 1
        updatedScores[winnerId] = newScore
        val reachedTarget = newScore >= state.targetScore
        return state.copy(
            scoresByPlayerId = updatedScores,
            lastRoundWinnerId = winnerId,
            phase = if (reachedTarget) HugotPhase.GAME_OVER else HugotPhase.ROUND_WINNER
        )
    }

    fun nextRound(state: HugotSessionState, singlePhoneMode: Boolean): HugotSessionState {
        val nextMasterIdx = (state.masterIndex + 1) % state.players.size.coerceAtLeast(1)
        val nextMaster = state.players.getOrNull(nextMasterIdx)
        val nonMasters = state.players.filter { it.id != nextMaster?.id }
        var cursor = state.wordCursor
        val updatedHands = state.handsByPlayerId.toMutableMap()
        nonMasters.forEach { p ->
            if (!updatedHands.containsKey(p.id) && state.wordPool.isNotEmpty()) {
                updatedHands[p.id] = (0 until 5).map {
                    val w = state.wordPool[cursor % state.wordPool.size]
                    cursor++
                    w
                }
            }
        }
        return state.copy(
            masterIndex = nextMasterIdx,
            roundNumber = state.roundNumber + 1,
            promptCursor = (state.promptCursor + 1) % state.promptPool.size.coerceAtLeast(1),
            wordCursor = cursor,
            handsByPlayerId = updatedHands,
            swappedThisRoundIds = emptySet(),
            chosenWordByPlayerId = emptyMap(),
            pickerOrder = nonMasters,
            pickerCursor = 0,
            lastRoundWinnerId = null,
            phase = if (singlePhoneMode) HugotPhase.MASTER_REVEAL_PROMPT else HugotPhase.PLAYER_PICK_WORD
        )
    }
}

// =====================================================================
// MODE 12: PARANOIA (1-Phone Whisper & Coin-Flip Circle Game)
// =====================================================================

enum class ParanoiaPhase {
    PRIVACY_SHIELD,
    SECRET_PROMPT,
    COIN_FLIP,
    COIN_RESULT,
    GAME_OVER
}

data class ParanoiaSessionState(
    val groupName: String = "",
    val players: List<PlayerEntity> = emptyList(),
    val questionerIndex: Int = 0,
    val questionPool: List<String> = emptyList(),
    val questionCursor: Int = 0,
    val roundNumber: Int = 1,
    val roundLimit: Int = 10, // 0 = endless
    val headsCount: Int = 0,
    val tailsCount: Int = 0,
    val lastCoinHeads: Boolean? = null,
    val revealProbability: Float = 0.5f,
    val phase: ParanoiaPhase = ParanoiaPhase.PRIVACY_SHIELD
) {
    val questioner: PlayerEntity?
        get() = players.getOrNull(questionerIndex % players.size.coerceAtLeast(1))

    val listener: PlayerEntity?
        get() = if (players.size < 2) questioner
        else players.getOrNull((questionerIndex + 1) % players.size)

    val currentQuestion: String
        get() = questionPool.getOrNull(questionCursor % questionPool.size.coerceAtLeast(1))
            ?: "Who in this circle makes the best comfort food?"
}

object ParanoiaRules {
    private val fallbackQuestions = listOf(
        "Who in this circle would survive longest on a desert island with only a spoon?",
        "Who here makes the best comfort food when friends visit?",
        "Who in this circle gives the most thoughtful birthday gifts?",
        "Sino dito ang laging nagsasabi ng 'On the way na!' kahit naliligo pa lang?"
    )

    fun createSession(
        groupName: String,
        players: List<PlayerEntity>,
        roundLimit: Int = 10,
        pack: PartyPackDeckFull? = null,
        revealProbability: Float = 0.5f,
        random: Random = Random.Default
    ): ParanoiaSessionState {
        val pool = pack?.items?.map { it.primaryText }.orEmpty().ifEmpty { fallbackQuestions }.shuffled(random)
        return ParanoiaSessionState(
            groupName = groupName,
            players = players,
            questionerIndex = 0,
            questionPool = pool,
            questionCursor = 0,
            roundNumber = 1,
            roundLimit = roundLimit,
            revealProbability = revealProbability.coerceIn(0.1f, 0.95f),
            phase = ParanoiaPhase.PRIVACY_SHIELD
        )
    }

    fun flipCoin(state: ParanoiaSessionState, random: Random = Random.Default): ParanoiaSessionState {
        val heads = if (state.revealProbability == 0.5f) {
            random.nextBoolean()
        } else {
            random.nextFloat() < state.revealProbability
        }
        return state.copy(
            lastCoinHeads = heads,
            headsCount = if (heads) state.headsCount + 1 else state.headsCount,
            tailsCount = if (!heads) state.tailsCount + 1 else state.tailsCount,
            phase = ParanoiaPhase.COIN_RESULT
        )
    }

    fun nextTurn(state: ParanoiaSessionState): ParanoiaSessionState {
        if (state.roundLimit > 0 && state.roundNumber >= state.roundLimit) {
            return state.copy(phase = ParanoiaPhase.GAME_OVER)
        }
        val nextIdx = (state.questionerIndex + 1) % state.players.size.coerceAtLeast(1)
        return state.copy(
            questionerIndex = nextIdx,
            questionCursor = (state.questionCursor + 1) % state.questionPool.size.coerceAtLeast(1),
            roundNumber = state.roundNumber + 1,
            lastCoinHeads = null,
            phase = ParanoiaPhase.PRIVACY_SHIELD
        )
    }
}

// =====================================================================
// MODE 13: CHARADES (1-Phone High-Contrast Full-Bleed Act & Guess)
// =====================================================================

enum class CharadesPhase {
    READY_TURN,
    ACTIVE_TURN,
    TURN_SUMMARY,
    GAME_OVER
}

data class CharadesSessionState(
    val groupName: String = "",
    val players: List<PlayerEntity> = emptyList(),
    val actorIndex: Int = 0,
    val selectedCategories: List<String> = emptyList(),
    val timerSeconds: Int = 60,
    val secondsRemaining: Int = 60,
    val passLimit: Int = 0, // 0 = unlimited
    val passesUsedThisTurn: Int = 0,
    val tiltControlsEnabled: Boolean = false,
    val wordDeck: List<String> = emptyList(),
    val scoresByPlayerId: Map<String, Int> = emptyMap(),
    val turnGotCount: Int = 0,
    val turnGotWords: List<String> = emptyList(),
    val turnPassedWords: List<String> = emptyList(),
    val roundNumber: Int = 1,
    val maxRounds: Int = 2,
    val phase: CharadesPhase = CharadesPhase.READY_TURN
) {
    val activeActor: PlayerEntity?
        get() = players.getOrNull(actorIndex % players.size.coerceAtLeast(1))

    val currentWord: String
        get() = wordDeck.firstOrNull() ?: "Penguin"

    val canPass: Boolean
        get() = wordDeck.size > 1 && (passLimit == 0 || passesUsedThisTurn < passLimit)
}

object CharadesRules {
    private val fallbackWords = listOf(
        "Penguin", "Finding Nemo", "Brushing your teeth", "Patintero", "Eiffel Tower",
        "Flamingo", "Folding a bedsheet", "Taho Vendor", "Solar Eclipse", "Kangaroo"
    )

    fun createSession(
        groupName: String,
        players: List<PlayerEntity>,
        selectedCategories: List<String>,
        timerSeconds: Int,
        passLimit: Int,
        tiltControlsEnabled: Boolean,
        maxRounds: Int = 2,
        pack: PartyPackDeckFull? = null,
        random: Random = Random.Default
    ): CharadesSessionState {
        val allowedCatIds = if (selectedCategories.isEmpty() || pack == null) {
            emptySet()
        } else {
            pack.categories.filter { it.name in selectedCategories }.map { it.id }.toSet()
        }
        val words = pack?.items
            ?.filter { allowedCatIds.isEmpty() || it.categoryId in allowedCatIds }
            ?.map { it.primaryText }
            .orEmpty()
            .ifEmpty { fallbackWords }
            .shuffled(random)

        return CharadesSessionState(
            groupName = groupName,
            players = players,
            actorIndex = 0,
            selectedCategories = selectedCategories,
            timerSeconds = timerSeconds.coerceIn(30, 120),
            secondsRemaining = timerSeconds.coerceIn(30, 120),
            passLimit = passLimit,
            tiltControlsEnabled = tiltControlsEnabled,
            wordDeck = words,
            scoresByPlayerId = players.associate { it.id to 0 },
            roundNumber = 1,
            maxRounds = maxRounds.coerceAtLeast(1),
            phase = CharadesPhase.READY_TURN
        )
    }

    fun markGotIt(state: CharadesSessionState): CharadesSessionState {
        val current = state.wordDeck.firstOrNull() ?: return state
        val remaining = state.wordDeck.drop(1).ifEmpty { listOf(current) }
        val actorId = state.activeActor?.id
        val updatedScores = if (actorId != null) {
            state.scoresByPlayerId + (actorId to (state.scoresByPlayerId[actorId] ?: 0) + 1)
        } else state.scoresByPlayerId
        return state.copy(
            wordDeck = remaining,
            scoresByPlayerId = updatedScores,
            turnGotCount = state.turnGotCount + 1,
            turnGotWords = state.turnGotWords + current
        )
    }

    fun passWord(state: CharadesSessionState): CharadesSessionState {
        if (!state.canPass) return state
        val current = state.wordDeck.first()
        val rotated = state.wordDeck.drop(1) + current
        return state.copy(
            wordDeck = rotated,
            passesUsedThisTurn = state.passesUsedThisTurn + 1,
            turnPassedWords = state.turnPassedWords + current
        )
    }

    fun advanceTurn(state: CharadesSessionState): CharadesSessionState {
        val nextActor = state.actorIndex + 1
        return if (nextActor >= state.players.size) {
            if (state.roundNumber >= state.maxRounds) {
                state.copy(phase = CharadesPhase.GAME_OVER)
            } else {
                state.copy(
                    actorIndex = 0,
                    roundNumber = state.roundNumber + 1,
                    secondsRemaining = state.timerSeconds,
                    passesUsedThisTurn = 0,
                    turnGotCount = 0,
                    turnGotWords = emptyList(),
                    turnPassedWords = emptyList(),
                    phase = CharadesPhase.READY_TURN
                )
            }
        } else {
            state.copy(
                actorIndex = nextActor,
                secondsRemaining = state.timerSeconds,
                passesUsedThisTurn = 0,
                turnGotCount = 0,
                turnGotWords = emptyList(),
                turnPassedWords = emptyList(),
                phase = CharadesPhase.READY_TURN
            )
        }
    }
}

// =====================================================================
// MODE 14: COMEDY GOD (Multi-Phone Required — Prompt, Write, Swap, Vote)
// =====================================================================

enum class ComedyGodPhase {
    SUBMIT_PROMPTS,
    WRITE_ANSWERS,
    READ_SWAPPED,
    SECRET_VOTE,
    ROUND_RESULTS,
    GAME_OVER
}

data class ComedyGodSessionState(
    val groupName: String = "",
    val players: List<PlayerEntity> = emptyList(),
    val roundsCount: Int = 5,
    val roundNumber: Int = 1,
    val readerIndex: Int = 0,
    val answerSecondsLimit: Int = 60,
    val secondsRemaining: Int = 60,
    val submittedPromptsByPlayerId: Map<String, List<String>> = emptyMap(),
    val starterPrompts: List<String> = emptyList(),
    val roundPrompts: List<String> = emptyList(),
    val answersByAuthorId: Map<String, String> = emptyMap(),
    val assignedAuthorByReaderId: Map<String, String> = emptyMap(),
    val votesByVoterId: Map<String, String> = emptyMap(), // voterId -> authorId
    val scoresByPlayerId: Map<String, Int> = emptyMap(),
    val lastRoundTopIds: Set<String> = emptySet(),
    val phase: ComedyGodPhase = ComedyGodPhase.SUBMIT_PROMPTS
) {
    val reader: PlayerEntity?
        get() = players.getOrNull(readerIndex % players.size.coerceAtLeast(1))

    val currentPrompt: String
        get() = roundPrompts.getOrNull((roundNumber - 1).coerceAtLeast(0))
            ?: starterPrompts.firstOrNull()
            ?: "The worst thing to hear right after stepping into an elevator is..."

    val winner: PlayerEntity?
        get() = players.maxByOrNull { scoresByPlayerId[it.id] ?: 0 }
}

object ComedyGodRules {
    private val defaultStarterPrompts = listOf(
        "The worst thing to hear right after stepping into an elevator is...",
        "What your fridge whispers to you at 2:00 AM:",
        "Pinaka-malupit na palusot kapag late ka na naman sa meetup:",
        "If pets could leave honest 1-star reviews about their owners:",
        "Bagong flavor ng milk tea na walang bibili:"
    )

    fun createSession(
        groupName: String,
        players: List<PlayerEntity>,
        roundsCount: Int = 5,
        answerSecondsLimit: Int = 60,
        pack: PartyPackDeckFull? = null,
        skipCustomPrompts: Boolean = false,
        random: Random = Random.Default
    ): ComedyGodSessionState {
        val starter = pack?.items?.map { it.primaryText }.orEmpty().ifEmpty { defaultStarterPrompts }.shuffled(random)
        val base = ComedyGodSessionState(
            groupName = groupName,
            players = players,
            roundsCount = roundsCount.coerceIn(3, 10),
            roundNumber = 1,
            readerIndex = 0,
            answerSecondsLimit = answerSecondsLimit.coerceIn(30, 90),
            secondsRemaining = answerSecondsLimit.coerceIn(30, 90),
            starterPrompts = starter,
            scoresByPlayerId = players.associate { it.id to 0 },
            phase = ComedyGodPhase.SUBMIT_PROMPTS
        )
        return if (skipCustomPrompts) buildShuffledMatch(base, random) else base
    }

    fun submitPlayerPrompts(
        state: ComedyGodSessionState,
        playerId: String,
        prompts: List<String>
    ): ComedyGodSessionState {
        val cleaned = prompts.map { it.trim() }.filter { it.isNotBlank() }.take(2)
        if (cleaned.isEmpty()) return state
        return state.copy(
            submittedPromptsByPlayerId = state.submittedPromptsByPlayerId + (playerId to cleaned)
        )
    }

    fun buildShuffledMatch(state: ComedyGodSessionState, random: Random = Random.Default): ComedyGodSessionState {
        val playerPrompts = state.submittedPromptsByPlayerId.values.flatten().shuffled(random)
        val combined = (playerPrompts + state.starterPrompts.shuffled(random)).distinct()
        val deck = if (combined.isEmpty()) defaultStarterPrompts else combined
        val padded = List(state.roundsCount) { i -> deck[i % deck.size] }.shuffled(random)
        return state.copy(
            roundPrompts = padded,
            roundNumber = 1,
            readerIndex = 0,
            answersByAuthorId = emptyMap(),
            assignedAuthorByReaderId = emptyMap(),
            votesByVoterId = emptyMap(),
            secondsRemaining = state.answerSecondsLimit,
            phase = ComedyGodPhase.WRITE_ANSWERS
        )
    }

    /**
     * Strict derangement: guarantees assigned[uid] != uid for every uid when ids.size >= 2.
     */
    fun generateDerangement(ids: List<String>, random: Random = Random.Default): Map<String, String> {
        if (ids.size < 2) return ids.associateWith { it }
        // Sattolo's algorithm guarantees a single cyclic permutation with zero fixed points!
        val arr = ids.toMutableList()
        for (i in arr.size - 1 downTo 1) {
            val j = random.nextInt(i) // 0 .. i - 1 strictly < i
            val tmp = arr[i]
            arr[i] = arr[j]
            arr[j] = tmp
        }
        return ids.indices.associate { idx -> ids[idx] to arr[idx] }
    }

    fun submitAnswer(
        state: ComedyGodSessionState,
        authorId: String,
        answerText: String,
        random: Random = Random.Default
    ): ComedyGodSessionState {
        val clean = answerText.trim().ifBlank { "(stumped!)" }
        val updated = state.answersByAuthorId + (authorId to clean)
        val allIn = state.players.all { it.id in updated }
        return if (allIn) {
            finalizeAnswersPhase(state.copy(answersByAuthorId = updated), random)
        } else {
            state.copy(answersByAuthorId = updated)
        }
    }

    fun finalizeAnswersPhase(state: ComedyGodSessionState, random: Random = Random.Default): ComedyGodSessionState {
        val filled = state.players.associate { p ->
            p.id to (state.answersByAuthorId[p.id]?.ifBlank { "(out of time!)" } ?: "(out of time!)")
        }
        val deranged = generateDerangement(state.players.map { it.id }, random)
        return state.copy(
            answersByAuthorId = filled,
            assignedAuthorByReaderId = deranged,
            votesByVoterId = emptyMap(),
            phase = ComedyGodPhase.READ_SWAPPED
        )
    }

    fun castVote(state: ComedyGodSessionState, voterId: String, authorId: String): ComedyGodSessionState {
        if (voterId == authorId) return state // strictly forbid self-voting
        if (authorId !in state.answersByAuthorId) return state
        val updatedVotes = state.votesByVoterId + (voterId to authorId)
        val allVoted = state.players.all { it.id in updatedVotes }
        return if (allVoted) {
            resolveVotes(state.copy(votesByVoterId = updatedVotes))
        } else {
            state.copy(votesByVoterId = updatedVotes)
        }
    }

    fun resolveVotes(state: ComedyGodSessionState): ComedyGodSessionState {
        val counts = mutableMapOf<String, Int>()
        state.players.forEach { counts[it.id] = 0 }
        state.votesByVoterId.values.forEach { target ->
            counts[target] = (counts[target] ?: 0) + 1
        }
        val maxVotes = counts.values.maxOrNull() ?: 0
        val topIds = if (maxVotes > 0) counts.filterValues { it == maxVotes }.keys else emptySet()
        val bonus = if (topIds.size == 1) 2 else if (topIds.size > 1) 1 else 0

        val updatedScores = state.scoresByPlayerId.toMutableMap()
        state.players.forEach { p ->
            val earned = (counts[p.id] ?: 0) + (if (p.id in topIds) bonus else 0)
            updatedScores[p.id] = (updatedScores[p.id] ?: 0) + earned
        }
        return state.copy(
            scoresByPlayerId = updatedScores,
            lastRoundTopIds = topIds,
            phase = ComedyGodPhase.ROUND_RESULTS
        )
    }

    fun nextRound(state: ComedyGodSessionState): ComedyGodSessionState {
        if (state.roundNumber >= state.roundsCount) {
            return state.copy(phase = ComedyGodPhase.GAME_OVER)
        }
        return state.copy(
            roundNumber = state.roundNumber + 1,
            readerIndex = (state.readerIndex + 1) % state.players.size.coerceAtLeast(1),
            answersByAuthorId = emptyMap(),
            assignedAuthorByReaderId = emptyMap(),
            votesByVoterId = emptyMap(),
            lastRoundTopIds = emptySet(),
            secondsRemaining = state.answerSecondsLimit,
            phase = ComedyGodPhase.WRITE_ANSWERS
        )
    }
}
