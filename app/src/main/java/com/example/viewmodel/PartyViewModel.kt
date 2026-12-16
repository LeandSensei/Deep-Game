package com.example.viewmodel

import android.app.Application
import android.net.Uri
import androidx.lifecycle.AndroidViewModel
import androidx.lifecycle.viewModelScope
import com.example.data.CardEntity
import com.example.data.CardType
import com.example.data.CategoryEntity
import com.example.data.DeckCodec
import com.example.data.DeckEntity
import com.example.data.DeckFull
import com.example.data.GameSettings
import com.example.data.ImageUtils
import com.example.data.JustOneCardEntity
import com.example.data.JustOneDeckEntity
import com.example.data.JustOneDeckFull
import com.example.data.MonikersCardEntity
import com.example.data.MonikersCategoryEntity
import com.example.data.MonikersDeckEntity
import com.example.data.MonikersDeckFull
import com.example.data.PartyRepository
import com.example.data.PlayerEntity
import com.example.data.PlayerGroupEntity
import com.example.data.PlayerGroupWithPlayers
import com.example.data.SpectrumPairEntity
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.Job
import kotlinx.coroutines.delay
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch
import kotlinx.coroutines.withContext
import kotlin.math.abs
import kotlin.random.Random

enum class MainGameMode {
    TRUTH_OR_DARE,
    WAVELENGTH,
    JUST_ONE,
    MONIKERS,
    TELESTRATIONS,
    DECRYPTO,
    SECRET_COUNCIL,
    MYSTERY_HEIST,
    SO_CLOVER,
    DEEP_TALKS,
    HUGOT,
    PARANOIA,
    CHARADES,
    COMEDY_GOD,
    MOST_LIKELY_TO,
    CODENAMES,
    INSIDER,
    COLOR_HUNT,
    HOLE_IN_THE_WALL,
    TIK_TIK_BANANA
}

enum class TodPhase {
    CHOICE,
    REVEAL,
    CONSEQUENCE
}

data class TodSessionState(
    val groupName: String = "",
    val players: List<PlayerEntity> = emptyList(),
    val currentPlayerIndex: Int = 0,
    val consecutiveDaresByPlayer: Map<String, Int> = emptyMap(),
    val timesAskedLiveByPlayer: Map<String, Int> = emptyMap(),
    val phase: TodPhase = TodPhase.CHOICE,
    val truthPool: List<CardEntity> = emptyList(),
    val darePool: List<CardEntity> = emptyList(),
    val truthIndex: Int = 0,
    val dareIndex: Int = 0,
    val turnNumber: Int = 1,
    val activeCardType: CardType = CardType.TRUTH,
    val activeCategoryName: String = "",
    val activePrompt: String = "",
    val activeFollowUp: String = "",
    val followUpRevealed: Boolean = false,
    val flipTrigger: Int = 0,
    val consequenceSpinning: Boolean = false,
    val spinningDisplayPlayer: PlayerEntity? = null,
    val consequenceQuestioner: PlayerEntity? = null
) {
    val currentPlayer: PlayerEntity? get() = players.getOrNull(currentPlayerIndex)
    val currentConsecutiveDares: Int
        get() = currentPlayer?.let { consecutiveDaresByPlayer[it.id] ?: 0 } ?: 0
}

enum class WavePhase {
    PSYCHIC_PEEK,
    GROUP_GUESS,
    REVEAL_SCORE
}

data class WavelengthSessionState(
    val groupName: String = "",
    val players: List<PlayerEntity> = emptyList(),
    val psychicIndex: Int = 0,
    val pairs: List<SpectrumPairEntity> = emptyList(),
    val currentIndex: Int = 0,
    val roundNumber: Int = 1,
    val totalScore: Int = 0,
    val phase: WavePhase = WavePhase.PSYCHIC_PEEK,
    val targetPeekOpen: Boolean = false,
    val hasSpunTarget: Boolean = false,
    val targetAngle: Float = 90f,
    val guessAngle: Float = 90f,
    val lastPoints: Int = 0,
    val isCoop: Boolean = false
) {
    val currentPair: SpectrumPairEntity? get() = pairs.getOrNull(currentIndex)
    val currentPsychic: PlayerEntity? get() = players.getOrNull(psychicIndex)
}

enum class JustOneInputMode(val label: String) {
    PHONE_CLUES("Phone Clues"),
    PAPER_OR_DEVICE("Paper / Own Device")
}

enum class JustOnePhase {
    HIDE_AND_DRAW,
    WORD_REVEAL,
    CLUE_ENTRY,
    REVIEW_CLUES,
    GUESSER_INPUT,
    ROUND_RESULT
}

data class JustOneClue(
    val playerId: String,
    val playerName: String,
    val photoDataUrl: String,
    val clueText: String,
    val isCanceled: Boolean = false
)

data class JustOneSessionState(
    val groupName: String = "",
    val players: List<PlayerEntity> = emptyList(),
    val guesserIndex: Int = 0,
    val inputMode: JustOneInputMode = JustOneInputMode.PHONE_CLUES,
    val cardPool: List<JustOneCardEntity> = emptyList(),
    val cardIndex: Int = 0,
    val selectedWordNumber: Int? = null,
    val revealedWord: String = "",
    val phase: JustOnePhase = JustOnePhase.HIDE_AND_DRAW,
    val clueGivers: List<PlayerEntity> = emptyList(),
    val currentClueGiverIndex: Int = 0,
    val clues: List<JustOneClue> = emptyList(),
    val guesserGuess: String = "",
    val secretWordPeekedInGuess: Boolean = false,
    val lastGuessCorrect: Boolean? = null,
    val score: Int = 0,
    val roundsPlayed: Int = 0,
    val roundNumber: Int = 1,
    val flipTrigger: Int = 0
) {
    val currentGuesser: PlayerEntity? get() = players.getOrNull(guesserIndex)
    val currentCard: JustOneCardEntity? get() = cardPool.getOrNull(cardIndex)
    val currentClueGiver: PlayerEntity? get() = clueGivers.getOrNull(currentClueGiverIndex)
    val validClues: List<JustOneClue> get() = clues.filter { !it.isCanceled && it.clueText.isNotBlank() }
}

object JustOneRules {
    fun normalizeWord(raw: String): String =
        raw.trim().lowercase().replace(Regex("\\s+"), " ")

    fun isExactMatch(guess: String, secretWord: String): Boolean {
        val g = normalizeWord(guess)
        val s = normalizeWord(secretWord)
        return g.isNotEmpty() && g == s
    }

    fun sanitizeSingleClue(raw: String): String {
        val trimmed = raw.trim()
        if (trimmed.isEmpty()) return ""
        return trimmed.split(Regex("\\s+")).firstOrNull().orEmpty()
    }
}

enum class MonikersPlayStyle(val label: String) {
    TEAMS("Team A vs B"),
    COOP("Co-op / All")
}

enum class MonikersTeam(val label: String) {
    TEAM_A("Team A"),
    TEAM_B("Team B")
}

enum class MonikersRound(val number: Int, val title: String, val rule: String) {
    ROUND_1(1, "SAY ANYTHING", "Use words, sounds, or gestures — don't say the name!"),
    ROUND_2(2, "ONE WORD", "Only ONE spoken word clue — no extra words or gestures!"),
    ROUND_3(3, "CHARADES", "Act it out silently — zero spoken words or sounds!")
}

enum class MonikersPhase {
    READY_TURN,
    ACTIVE_TURN,
    TIMES_UP_LOCK,
    ROUND_COMPLETE,
    GAME_OVER
}

enum class MonikersLastAction {
    NONE,
    GOT_IT,
    PASSED
}

data class MonikersUndoSnapshot(
    val roundPile: List<MonikersCardEntity>,
    val teamAScore: Int,
    val teamBScore: Int,
    val coopScore: Int,
    val roundCardsScored: Int
)

data class MonikersSessionState(
    val groupName: String = "",
    val playStyle: MonikersPlayStyle = MonikersPlayStyle.TEAMS,
    val teamAPlayers: List<PlayerEntity> = emptyList(),
    val teamBPlayers: List<PlayerEntity> = emptyList(),
    val allPlayers: List<PlayerEntity> = emptyList(),
    val activeTeam: MonikersTeam = MonikersTeam.TEAM_A,
    val teamAClueIndex: Int = 0,
    val teamBClueIndex: Int = 0,
    val coopPlayerIndex: Int = 0,
    val teamAScore: Int = 0,
    val teamBScore: Int = 0,
    val coopScore: Int = 0,
    val round: MonikersRound = MonikersRound.ROUND_1,
    val phase: MonikersPhase = MonikersPhase.READY_TURN,
    val curatedCards: List<MonikersCardEntity> = emptyList(),
    val roundPile: List<MonikersCardEntity> = emptyList(),
    val timerSeconds: Int = 60,
    val secondsRemaining: Int = 60,
    val showHint: Boolean = true,
    val lastAction: MonikersLastAction = MonikersLastAction.NONE,
    val roundCardsScored: Int = 0,
    val undoSnapshot: MonikersUndoSnapshot? = null
) {
    val currentCard: MonikersCardEntity? get() = roundPile.firstOrNull()

    val currentClueGiver: PlayerEntity?
        get() = when (playStyle) {
            MonikersPlayStyle.TEAMS -> if (activeTeam == MonikersTeam.TEAM_A) {
                teamAPlayers.getOrNull(teamAClueIndex % teamAPlayers.size.coerceAtLeast(1))
            } else {
                teamBPlayers.getOrNull(teamBClueIndex % teamBPlayers.size.coerceAtLeast(1))
            }
            MonikersPlayStyle.COOP -> allPlayers.getOrNull(coopPlayerIndex % allPlayers.size.coerceAtLeast(1))
        }

    val activeHolderLabel: String
        get() = when (playStyle) {
            MonikersPlayStyle.TEAMS -> {
                val playerPart = currentClueGiver?.name?.let { " ($it)" }.orEmpty()
                "${activeTeam.label}$playerPart"
            }
            MonikersPlayStyle.COOP -> currentClueGiver?.name ?: "Next Player"
        }
}

object MonikersRules {
    fun passCardToBottom(pile: List<MonikersCardEntity>): List<MonikersCardEntity> {
        if (pile.size <= 1) return pile
        return pile.drop(1) + pile.first()
    }

    fun markCardGotIt(pile: List<MonikersCardEntity>): List<MonikersCardEntity> {
        if (pile.isEmpty()) return emptyList()
        return pile.drop(1)
    }

    fun nextRound(current: MonikersRound): MonikersRound? = when (current) {
        MonikersRound.ROUND_1 -> MonikersRound.ROUND_2
        MonikersRound.ROUND_2 -> MonikersRound.ROUND_3
        MonikersRound.ROUND_3 -> null
    }

    fun drawCuratedDeck(pool: List<MonikersCardEntity>, targetSize: Int): List<MonikersCardEntity> {
        val shuffled = pool.shuffled()
        return if (targetSize <= 0 || shuffled.size <= targetSize) shuffled else shuffled.take(targetSize)
    }
}

class PartyViewModel(application: Application) : AndroidViewModel(application) {
    private val repository = PartyRepository.getInstance(application)

    val playerGroups: StateFlow<List<PlayerGroupWithPlayers>> = repository.playerGroups
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), emptyList())

    val decksFull: StateFlow<List<DeckFull>> = repository.decksFull
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), emptyList())

    val justOneDecksFull: StateFlow<List<JustOneDeckFull>> = repository.justOneDecksFull
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), emptyList())

    val monikersDecksFull: StateFlow<List<MonikersDeckFull>> = repository.monikersDecksFull
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), emptyList())

    val spectrumPairs: StateFlow<List<SpectrumPairEntity>> = repository.spectrumPairs
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), emptyList())

    val settings: StateFlow<GameSettings> = repository.settings
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), GameSettings())

    private val _selectedMode = MutableStateFlow(MainGameMode.TRUTH_OR_DARE)
    val selectedMode: StateFlow<MainGameMode> = _selectedMode.asStateFlow()

    private val _selectedModeVariantId = MutableStateFlow<String?>(null)
    val selectedModeVariantId: StateFlow<String?> = _selectedModeVariantId.asStateFlow()

    private val _waveCoopMode = MutableStateFlow(false)
    val waveCoopMode: StateFlow<Boolean> = _waveCoopMode.asStateFlow()

    private val _selectedGroupId = MutableStateFlow<String?>(null)
    val selectedGroupId: StateFlow<String?> = _selectedGroupId.asStateFlow()

    private val _selectedStartingPlayerId = MutableStateFlow<String?>(null)
    val selectedStartingPlayerId: StateFlow<String?> = _selectedStartingPlayerId.asStateFlow()

    private val _selectedDeckIds = MutableStateFlow<Set<String>>(emptySet())
    val selectedDeckIds: StateFlow<Set<String>> = _selectedDeckIds.asStateFlow()

    private val _selectedJustOneDeckIds = MutableStateFlow<Set<String>>(emptySet())
    val selectedJustOneDeckIds: StateFlow<Set<String>> = _selectedJustOneDeckIds.asStateFlow()

    private val _selectedMonikersDeckIds = MutableStateFlow<Set<String>>(emptySet())
    val selectedMonikersDeckIds: StateFlow<Set<String>> = _selectedMonikersDeckIds.asStateFlow()

    private val _excludedMonikersCategoryIds = MutableStateFlow<Set<String>>(emptySet())
    val excludedMonikersCategoryIds: StateFlow<Set<String>> = _excludedMonikersCategoryIds.asStateFlow()

    private val _monikersPlayStyle = MutableStateFlow(MonikersPlayStyle.TEAMS)
    val monikersPlayStyle: StateFlow<MonikersPlayStyle> = _monikersPlayStyle.asStateFlow()

    private val _monikersTeamAssignments = MutableStateFlow<Map<String, MonikersTeam>>(emptyMap())
    val monikersTeamAssignments: StateFlow<Map<String, MonikersTeam>> = _monikersTeamAssignments.asStateFlow()

    private val _monikersTimerSeconds = MutableStateFlow(60)
    val monikersTimerSeconds: StateFlow<Int> = _monikersTimerSeconds.asStateFlow()

    private val _monikersTargetDeckSize = MutableStateFlow(24)
    val monikersTargetDeckSize: StateFlow<Int> = _monikersTargetDeckSize.asStateFlow()

    private val _monikersCuratedPreview = MutableStateFlow<List<MonikersCardEntity>>(emptyList())
    val monikersCuratedPreview: StateFlow<List<MonikersCardEntity>> = _monikersCuratedPreview.asStateFlow()

    private val _justOneInputMode = MutableStateFlow(JustOneInputMode.PHONE_CLUES)
    val justOneInputMode: StateFlow<JustOneInputMode> = _justOneInputMode.asStateFlow()

    private val _excludedCategoryIds = MutableStateFlow<Set<String>>(emptySet())
    val excludedCategoryIds: StateFlow<Set<String>> = _excludedCategoryIds.asStateFlow()

    private val _todSession = MutableStateFlow(TodSessionState())
    val todSession: StateFlow<TodSessionState> = _todSession.asStateFlow()

    private val _waveSession = MutableStateFlow(WavelengthSessionState())
    val waveSession: StateFlow<WavelengthSessionState> = _waveSession.asStateFlow()

    private val _justOneSession = MutableStateFlow(JustOneSessionState())
    val justOneSession: StateFlow<JustOneSessionState> = _justOneSession.asStateFlow()

    private val _monikersSession = MutableStateFlow(MonikersSessionState())
    val monikersSession: StateFlow<MonikersSessionState> = _monikersSession.asStateFlow()

    private val _statusMessage = MutableStateFlow<String?>(null)
    val statusMessage: StateFlow<String?> = _statusMessage.asStateFlow()

    private var consequenceSpinJob: Job? = null
    private var monikersTimerJob: Job? = null

    init {
        viewModelScope.launch {
            repository.ensureSeeded()
        }
    }

    override fun onCleared() {
        consequenceSpinJob?.cancel()
        monikersTimerJob?.cancel()
        super.onCleared()
    }

    fun clearStatusMessage() {
        _statusMessage.value = null
    }

    fun selectMode(mode: MainGameMode, variantId: String? = null) {
        _selectedMode.value = mode
        _selectedModeVariantId.value = variantId
    }

    fun setWavelengthCoopMode(isCoop: Boolean) {
        _waveCoopMode.value = isCoop
    }

    fun ensureDefaultSelections() {
        val groups = playerGroups.value
        val activeGroup = groups.find { it.group.id == _selectedGroupId.value }
            ?: groups.firstOrNull { it.players.size >= 2 }
            ?: groups.firstOrNull()

        if (activeGroup != null) {
            _selectedGroupId.value = activeGroup.group.id
            val validPlayer = activeGroup.players.any { it.id == _selectedStartingPlayerId.value }
            if (!validPlayer) {
                _selectedStartingPlayerId.value = activeGroup.players.firstOrNull()?.id
            }
            syncMonikersTeamAssignments(activeGroup.players)
        } else {
            _selectedGroupId.value = null
            _selectedStartingPlayerId.value = null
        }

        val decks = decksFull.value
        val validSelected = _selectedDeckIds.value.filter { id -> decks.any { it.deck.id == id } }.toSet()
        _selectedDeckIds.value = validSelected.ifEmpty {
            decks.firstOrNull()?.deck?.id?.let { setOf(it) } ?: emptySet()
        }

        val joDecks = justOneDecksFull.value
        val validJoSelected = _selectedJustOneDeckIds.value.filter { id -> joDecks.any { it.deck.id == id } }.toSet()
        _selectedJustOneDeckIds.value = validJoSelected.ifEmpty {
            joDecks.firstOrNull()?.deck?.id?.let { setOf(it) } ?: emptySet()
        }

        val monDecks = monikersDecksFull.value
        val validMonSelected = _selectedMonikersDeckIds.value.filter { id -> monDecks.any { it.deck.id == id } }.toSet()
        _selectedMonikersDeckIds.value = validMonSelected.ifEmpty {
            monDecks.map { it.deck.id }.toSet()
        }
        if (_monikersCuratedPreview.value.isEmpty()) {
            refreshMonikersCuratedPreview()
        }
    }

    fun selectPlayerGroup(groupId: String) {
        _selectedGroupId.value = groupId
        val group = playerGroups.value.find { it.group.id == groupId }
        _selectedStartingPlayerId.value = group?.players?.firstOrNull()?.id
        if (group != null) {
            syncMonikersTeamAssignments(group.players)
        }
    }

    private fun syncMonikersTeamAssignments(players: List<PlayerEntity>) {
        val current = _monikersTeamAssignments.value
        val updated = linkedMapOf<String, MonikersTeam>()
        players.forEachIndexed { idx, p ->
            updated[p.id] = current[p.id] ?: if (idx % 2 == 0) MonikersTeam.TEAM_A else MonikersTeam.TEAM_B
        }
        _monikersTeamAssignments.value = updated
    }

    fun selectStartingPlayer(playerId: String) {
        _selectedStartingPlayerId.value = playerId
    }

    fun toggleDeckSelection(deckId: String) {
        _selectedDeckIds.update { current ->
            if (deckId in current) current - deckId else current + deckId
        }
    }

    fun toggleJustOneDeckSelection(deckId: String) {
        _selectedJustOneDeckIds.update { current ->
            if (deckId in current) current - deckId else current + deckId
        }
    }

    fun setJustOneInputMode(mode: JustOneInputMode) {
        _justOneInputMode.value = mode
    }

    fun toggleCategoryActive(categoryId: String) {
        _excludedCategoryIds.update { current ->
            if (categoryId in current) current - categoryId else current + categoryId
        }
        refreshTodPoolsMidGame()
    }

    fun toggleDeckSelectionMidGame(deckId: String) {
        toggleDeckSelection(deckId)
        refreshTodPoolsMidGame()
    }

    private fun buildFilteredPools(): Pair<List<CardEntity>, List<CardEntity>> {
        val selectedDecks = decksFull.value.filter { it.deck.id in _selectedDeckIds.value }
        val excluded = _excludedCategoryIds.value
        val activeCards = selectedDecks
            .flatMap { it.cards }
            .filter { it.categoryId !in excluded }
        val truths = activeCards.filter { it.type == CardType.TRUTH }.shuffled()
        val dares = activeCards.filter { it.type == CardType.DARE }.shuffled()
        return truths to dares
    }

    private fun refreshTodPoolsMidGame() {
        val (truths, dares) = buildFilteredPools()
        _todSession.update { s ->
            s.copy(
                truthPool = truths,
                darePool = dares,
                truthIndex = 0,
                dareIndex = 0
            )
        }
    }

    // ---- TRUTH OR DARE GAMEPLAY ----

    fun startTruthOrDareGame(startingPlayerId: String? = _selectedStartingPlayerId.value) {
        consequenceSpinJob?.cancel()
        val group = playerGroups.value.find { it.group.id == _selectedGroupId.value } ?: return
        val (truths, dares) = buildFilteredPools()
        val startIdx = group.players.indexOfFirst { it.id == startingPlayerId }.takeIf { it >= 0 } ?: 0

        _todSession.value = TodSessionState(
            groupName = group.group.name,
            players = group.players,
            currentPlayerIndex = startIdx,
            consecutiveDaresByPlayer = group.players.associate { it.id to 0 },
            timesAskedLiveByPlayer = group.players.associate { it.id to 0 },
            phase = TodPhase.CHOICE,
            truthPool = truths,
            darePool = dares,
            truthIndex = 0,
            dareIndex = 0,
            turnNumber = 1
        )
    }

    fun pickTruth() {
        val session = _todSession.value
        val player = session.currentPlayer ?: return
        if (session.truthPool.isEmpty()) {
            _statusMessage.value = "No Truth cards in selected decks/categories!"
            return
        }

        val index = session.truthIndex % session.truthPool.size
        val card = session.truthPool[index]
        val nextPool = if (index == session.truthPool.lastIndex && session.truthPool.size > 1) {
            session.truthPool.shuffled()
        } else session.truthPool
        val nextIdx = if (index == session.truthPool.lastIndex) 0 else session.truthIndex + 1

        val updatedStreaks = session.consecutiveDaresByPlayer.toMutableMap().apply {
            this[player.id] = 0
        }

        _todSession.value = session.copy(
            phase = TodPhase.REVEAL,
            consecutiveDaresByPlayer = updatedStreaks,
            truthPool = nextPool,
            truthIndex = nextIdx,
            activeCardType = CardType.TRUTH,
            activeCategoryName = findCategoryName(card.categoryId),
            activePrompt = card.text,
            activeFollowUp = card.secondaryText,
            followUpRevealed = false,
            flipTrigger = session.flipTrigger + 1
        )
    }

    fun pickDare() {
        val session = _todSession.value
        val player = session.currentPlayer ?: return
        val currentStreak = session.consecutiveDaresByPlayer[player.id] ?: 0

        if (currentStreak >= 1) {
            triggerConsequenceRandomizer(session, player)
            return
        }

        if (session.darePool.isEmpty()) {
            _statusMessage.value = "No Dare cards in selected decks/categories!"
            return
        }

        val index = session.dareIndex % session.darePool.size
        val card = session.darePool[index]
        val nextPool = if (index == session.darePool.lastIndex && session.darePool.size > 1) {
            session.darePool.shuffled()
        } else session.darePool
        val nextIdx = if (index == session.darePool.lastIndex) 0 else session.dareIndex + 1

        val updatedStreaks = session.consecutiveDaresByPlayer.toMutableMap().apply {
            this[player.id] = currentStreak + 1
        }

        _todSession.value = session.copy(
            phase = TodPhase.REVEAL,
            consecutiveDaresByPlayer = updatedStreaks,
            darePool = nextPool,
            dareIndex = nextIdx,
            activeCardType = CardType.DARE,
            activeCategoryName = findCategoryName(card.categoryId),
            activePrompt = card.text,
            activeFollowUp = card.secondaryText,
            followUpRevealed = false,
            flipTrigger = session.flipTrigger + 1
        )
    }

    private fun triggerConsequenceRandomizer(session: TodSessionState, currentPlayer: PlayerEntity) {
        val others = session.players.filter { it.id != currentPlayer.id }
        if (others.isEmpty()) return

        val minAsked = others.minOf { session.timesAskedLiveByPlayer[it.id] ?: 0 }
        val balancedPool = others.filter { (session.timesAskedLiveByPlayer[it.id] ?: 0) == minAsked }
        val chosen = balancedPool.random()

        val updatedAsked = session.timesAskedLiveByPlayer.toMutableMap().apply {
            this[chosen.id] = (this[chosen.id] ?: 0) + 1
        }

        consequenceSpinJob?.cancel()
        _todSession.value = session.copy(
            phase = TodPhase.CONSEQUENCE,
            consequenceSpinning = true,
            spinningDisplayPlayer = others.first(),
            consequenceQuestioner = chosen,
            timesAskedLiveByPlayer = updatedAsked
        )

        consequenceSpinJob = viewModelScope.launch {
            val steps = 11
            var lastId = ""
            for (step in 0 until steps) {
                val nextDisplay = if (others.size > 1) {
                    others.filter { it.id != lastId }.random()
                } else {
                    others.first()
                }
                lastId = nextDisplay.id
                _todSession.update { it.copy(spinningDisplayPlayer = nextDisplay) }
                delay(75L + step * 16L)
            }
            _todSession.update {
                it.copy(
                    consequenceSpinning = false,
                    spinningDisplayPlayer = chosen,
                    consequenceQuestioner = chosen
                )
            }
        }
    }

    fun toggleFollowUp() {
        _todSession.update { it.copy(followUpRevealed = !it.followUpRevealed) }
    }

    fun nextTurnAfterCardOrConsequence() {
        consequenceSpinJob?.cancel()
        val session = _todSession.value
        val current = session.currentPlayer
        val nextStreaks = if (session.phase == TodPhase.CONSEQUENCE && current != null) {
            session.consecutiveDaresByPlayer.toMutableMap().apply { this[current.id] = 0 }
        } else {
            session.consecutiveDaresByPlayer
        }

        val nextIdx = if (session.players.isNotEmpty()) {
            (session.currentPlayerIndex + 1) % session.players.size
        } else 0

        _todSession.value = session.copy(
            phase = TodPhase.CHOICE,
            currentPlayerIndex = nextIdx,
            consecutiveDaresByPlayer = nextStreaks,
            turnNumber = session.turnNumber + 1,
            consequenceSpinning = false,
            consequenceQuestioner = null
        )
    }

    private fun findCategoryName(categoryId: String): String {
        return decksFull.value
            .flatMap { it.categories }
            .find { it.id == categoryId }
            ?.name ?: ""
    }

    // ---- WAVELENGTH (180° DIAL TOY) ----

    fun startWavelengthGame(startingPsychicId: String? = _selectedStartingPlayerId.value) {
        val group = playerGroups.value.find { it.group.id == _selectedGroupId.value }
        val players = group?.players.orEmpty()
        val psychicIdx = players.indexOfFirst { it.id == startingPsychicId }.takeIf { it >= 0 } ?: 0

        val all = spectrumPairs.value
        val active = all.filter { it.isSelected }.ifEmpty { all }.shuffled()
        _waveSession.value = WavelengthSessionState(
            groupName = group?.group?.name.orEmpty(),
            players = players,
            psychicIndex = psychicIdx,
            pairs = active,
            currentIndex = 0,
            roundNumber = 1,
            totalScore = 0,
            phase = WavePhase.PSYCHIC_PEEK,
            targetPeekOpen = false,
            hasSpunTarget = false,
            targetAngle = 90f,
            guessAngle = 90f,
            lastPoints = 0,
            isCoop = _waveCoopMode.value
        )
    }

    fun selectWavelengthPsychic(playerId: String) {
        _waveSession.update { s ->
            val idx = s.players.indexOfFirst { it.id == playerId }
            if (idx >= 0 && s.phase == WavePhase.PSYCHIC_PEEK && !s.targetPeekOpen) {
                s.copy(psychicIndex = idx)
            } else s
        }
    }

    fun setWavelengthTargetAngle(angleDeg: Float) {
        val session = _waveSession.value
        if (session.phase == WavePhase.PSYCHIC_PEEK && !session.targetPeekOpen) {
            val wrapped180 = ((angleDeg % 180f) + 180f) % 180f
            _waveSession.value = session.copy(
                targetAngle = wrapped180,
                hasSpunTarget = true
            )
        }
    }

    fun togglePsychicPeek() {
        val session = _waveSession.value
        if (!session.targetPeekOpen) {
            _waveSession.value = session.copy(targetPeekOpen = true)
        } else {
            _waveSession.value = session.copy(
                targetPeekOpen = false,
                phase = WavePhase.GROUP_GUESS,
                guessAngle = 90f
            )
        }
    }

    fun updateGuessAngle(angleDeg: Float) {
        val session = _waveSession.value
        if (session.phase == WavePhase.GROUP_GUESS) {
            _waveSession.value = session.copy(guessAngle = angleDeg.coerceIn(0f, 180f))
        }
    }

    fun revealWavelengthTarget() {
        val session = _waveSession.value
        if (session.phase != WavePhase.GROUP_GUESS) return
        val diff = abs(session.guessAngle - session.targetAngle)
        val pts = when {
            diff <= 5.5f -> 4
            diff <= 13.5f -> 3
            diff <= 22.5f -> 2
            else -> 0
        }
        _waveSession.value = session.copy(
            phase = WavePhase.REVEAL_SCORE,
            lastPoints = pts,
            totalScore = session.totalScore + pts
        )
    }

    fun nextWavelengthRound() {
        val session = _waveSession.value
        val latestActive = spectrumPairs.value.filter { it.isSelected }.ifEmpty { spectrumPairs.value }
        val pool = if (session.pairs.isNotEmpty()) session.pairs else latestActive
        if (pool.isEmpty()) return

        val nextIdx = (session.currentIndex + 1) % pool.size
        val nextPool = if (nextIdx == 0 && pool.size > 1) pool.shuffled() else pool
        val nextPsychicIdx = if (session.players.isNotEmpty()) {
            (session.psychicIndex + 1) % session.players.size
        } else 0

        _waveSession.value = session.copy(
            pairs = nextPool,
            currentIndex = nextIdx,
            psychicIndex = nextPsychicIdx,
            roundNumber = session.roundNumber + 1,
            phase = WavePhase.PSYCHIC_PEEK,
            targetPeekOpen = false,
            hasSpunTarget = false,
            targetAngle = 90f,
            guessAngle = 90f,
            lastPoints = 0
        )
    }

    // ---- JUST ONE GAMEPLAY ----

    fun startJustOneGame(startingGuesserId: String? = _selectedStartingPlayerId.value) {
        val group = playerGroups.value.find { it.group.id == _selectedGroupId.value } ?: return
        val players = group.players
        if (players.size < 2) {
            _statusMessage.value = "Pick a group with at least 2 players!"
            return
        }

        val selectedDecks = justOneDecksFull.value.filter { it.deck.id in _selectedJustOneDeckIds.value }
        val cardPool = selectedDecks
            .flatMap { it.cards }
            .ifEmpty { justOneDecksFull.value.flatMap { it.cards } }
            .shuffled()

        if (cardPool.isEmpty()) {
            _statusMessage.value = "Add at least one Just One card first!"
            return
        }

        val guesserIdx = players.indexOfFirst { it.id == startingGuesserId }.takeIf { it >= 0 } ?: 0
        val guesser = players[guesserIdx]
        val clueGivers = players.filter { it.id != guesser.id }

        _justOneSession.value = JustOneSessionState(
            groupName = group.group.name,
            players = players,
            guesserIndex = guesserIdx,
            inputMode = _justOneInputMode.value,
            cardPool = cardPool,
            cardIndex = 0,
            selectedWordNumber = null,
            revealedWord = "",
            phase = JustOnePhase.HIDE_AND_DRAW,
            clueGivers = clueGivers,
            currentClueGiverIndex = 0,
            clues = emptyList(),
            guesserGuess = "",
            secretWordPeekedInGuess = false,
            lastGuessCorrect = null,
            score = 0,
            roundsPlayed = 0,
            roundNumber = 1,
            flipTrigger = 1
        )
    }

    fun selectJustOneGuesserInRound(playerId: String) {
        _justOneSession.update { s ->
            if (s.phase != JustOnePhase.HIDE_AND_DRAW) return@update s
            val idx = s.players.indexOfFirst { it.id == playerId }
            if (idx < 0) return@update s
            val guesser = s.players[idx]
            s.copy(
                guesserIndex = idx,
                clueGivers = s.players.filter { it.id != guesser.id }
            )
        }
    }

    fun pickJustOneWordNumber(number: Int) {
        val session = _justOneSession.value
        val card = session.currentCard ?: return
        val clamped = number.coerceIn(1, 5)
        val word = card.wordAt(clamped)
        _justOneSession.value = session.copy(
            selectedWordNumber = clamped,
            revealedWord = word,
            phase = JustOnePhase.WORD_REVEAL,
            flipTrigger = session.flipTrigger + 1
        )
    }

    fun proceedFromJustOneWordReveal() {
        val session = _justOneSession.value
        if (session.phase != JustOnePhase.WORD_REVEAL) return
        if (session.inputMode == JustOneInputMode.PHONE_CLUES) {
            _justOneSession.value = session.copy(
                phase = JustOnePhase.CLUE_ENTRY,
                currentClueGiverIndex = 0,
                clues = emptyList()
            )
        } else {
            _justOneSession.value = session.copy(
                phase = JustOnePhase.GUESSER_INPUT,
                guesserGuess = "",
                secretWordPeekedInGuess = false
            )
        }
    }

    fun submitJustOnePhoneClue(rawClue: String) {
        val session = _justOneSession.value
        if (session.phase != JustOnePhase.CLUE_ENTRY) return
        val giver = session.currentClueGiver ?: return
        val clueText = JustOneRules.sanitizeSingleClue(rawClue)
        if (clueText.isEmpty()) {
            _statusMessage.value = "Enter a 1-word clue!"
            return
        }

        val updatedClues = session.clues + JustOneClue(
            playerId = giver.id,
            playerName = giver.name,
            photoDataUrl = giver.photoDataUrl,
            clueText = clueText,
            isCanceled = false
        )

        val nextIdx = session.currentClueGiverIndex + 1
        val nextPhase = if (nextIdx >= session.clueGivers.size) {
            JustOnePhase.REVIEW_CLUES
        } else {
            JustOnePhase.CLUE_ENTRY
        }

        _justOneSession.value = session.copy(
            clues = updatedClues,
            currentClueGiverIndex = nextIdx,
            phase = nextPhase
        )
    }

    fun toggleCancelJustOneClue(playerId: String) {
        _justOneSession.update { s ->
            if (s.phase != JustOnePhase.REVIEW_CLUES) return@update s
            s.copy(
                clues = s.clues.map { c ->
                    if (c.playerId == playerId) c.copy(isCanceled = !c.isCanceled) else c
                }
            )
        }
    }

    fun finishJustOneClueReview() {
        _justOneSession.update { s ->
            if (s.phase != JustOnePhase.REVIEW_CLUES) return@update s
            s.copy(
                phase = JustOnePhase.GUESSER_INPUT,
                guesserGuess = "",
                secretWordPeekedInGuess = false
            )
        }
    }

    fun toggleJustOneSecretWordPeek() {
        _justOneSession.update { it.copy(secretWordPeekedInGuess = !it.secretWordPeekedInGuess) }
    }

    fun resolveJustOneGuess(guessText: String, isCorrect: Boolean) {
        val session = _justOneSession.value
        if (session.phase != JustOnePhase.GUESSER_INPUT) return
        val earned = if (isCorrect) 1 else 0
        _justOneSession.value = session.copy(
            guesserGuess = guessText.trim(),
            lastGuessCorrect = isCorrect,
            score = session.score + earned,
            roundsPlayed = session.roundsPlayed + 1,
            phase = JustOnePhase.ROUND_RESULT
        )
    }

    fun nextJustOneRound(nextGuesserId: String? = null) {
        val session = _justOneSession.value
        if (session.cardPool.isEmpty() || session.players.isEmpty()) return

        val nextCardIdx = (session.cardIndex + 1) % session.cardPool.size
        val nextPool = if (nextCardIdx == 0 && session.cardPool.size > 1) {
            session.cardPool.shuffled()
        } else session.cardPool

        val nextGuesserIdx = if (nextGuesserId != null) {
            session.players.indexOfFirst { it.id == nextGuesserId }.takeIf { it >= 0 }
                ?: ((session.guesserIndex + 1) % session.players.size)
        } else {
            (session.guesserIndex + 1) % session.players.size
        }

        val guesser = session.players[nextGuesserIdx]
        val clueGivers = session.players.filter { it.id != guesser.id }

        _justOneSession.value = session.copy(
            guesserIndex = nextGuesserIdx,
            clueGivers = clueGivers,
            cardPool = nextPool,
            cardIndex = nextCardIdx,
            selectedWordNumber = null,
            revealedWord = "",
            phase = JustOnePhase.HIDE_AND_DRAW,
            currentClueGiverIndex = 0,
            clues = emptyList(),
            guesserGuess = "",
            secretWordPeekedInGuess = false,
            lastGuessCorrect = null,
            roundNumber = session.roundNumber + 1,
            flipTrigger = session.flipTrigger + 1
        )
    }

    // ---- MONIKERS SETUP, CURATION & GAMEPLAY ----

    fun setMonikersPlayStyle(style: MonikersPlayStyle) {
        _monikersPlayStyle.value = style
    }

    fun togglePlayerMonikersTeam(playerId: String) {
        _monikersTeamAssignments.update { current ->
            val currTeam = current[playerId] ?: MonikersTeam.TEAM_A
            val nextTeam = if (currTeam == MonikersTeam.TEAM_A) MonikersTeam.TEAM_B else MonikersTeam.TEAM_A
            current.toMutableMap().apply { this[playerId] = nextTeam }
        }
    }

    fun setMonikersTimerSeconds(seconds: Int) {
        val clamped = seconds.coerceIn(15, 180)
        _monikersTimerSeconds.value = clamped
        _monikersSession.update { s ->
            if (s.phase == MonikersPhase.READY_TURN) {
                s.copy(timerSeconds = clamped, secondsRemaining = clamped)
            } else {
                s.copy(timerSeconds = clamped)
            }
        }
    }

    fun setMonikersTargetDeckSize(size: Int) {
        _monikersTargetDeckSize.value = size
        refreshMonikersCuratedPreview()
    }

    fun toggleMonikersDeckSelection(deckId: String) {
        _selectedMonikersDeckIds.update { current ->
            if (deckId in current) current - deckId else current + deckId
        }
        refreshMonikersCuratedPreview()
    }

    fun toggleMonikersCategoryActive(categoryId: String) {
        _excludedMonikersCategoryIds.update { current ->
            if (categoryId in current) current - categoryId else current + categoryId
        }
    }

    fun toggleMonikersDeckSelectionMidGame(deckId: String) {
        _selectedMonikersDeckIds.update { current ->
            if (deckId in current) current - deckId else current + deckId
        }
    }

    private fun buildAvailableMonikersPool(): List<MonikersCardEntity> {
        val selectedDecks = monikersDecksFull.value.filter { it.deck.id in _selectedMonikersDeckIds.value }
        val excluded = _excludedMonikersCategoryIds.value
        return selectedDecks
            .flatMap { it.cards }
            .filter { it.categoryId !in excluded }
    }

    fun refreshMonikersCuratedPreview() {
        val pool = buildAvailableMonikersPool()
        _monikersCuratedPreview.value = MonikersRules.drawCuratedDeck(pool, _monikersTargetDeckSize.value)
    }

    fun swapOutCuratedMonikersCard(cardId: String) {
        val current = _monikersCuratedPreview.value
        val remainingIds = current.map { it.id }.toSet()
        val replacementPool = buildAvailableMonikersPool().filter { it.id !in remainingIds }
        val replacement = replacementPool.randomOrNull()
        _monikersCuratedPreview.value = if (replacement != null) {
            current.map { if (it.id == cardId) replacement else it }
        } else {
            current.filterNot { it.id == cardId }
        }
    }

    fun startMonikersGame() {
        monikersTimerJob?.cancel()
        val group = playerGroups.value.find { it.group.id == _selectedGroupId.value } ?: return
        val players = group.players
        if (players.size < 2) {
            _statusMessage.value = "Pick a group with at least 2 players!"
            return
        }

        val curated = _monikersCuratedPreview.value
            .ifEmpty { MonikersRules.drawCuratedDeck(buildAvailableMonikersPool(), _monikersTargetDeckSize.value) }
        if (curated.isEmpty()) {
            _statusMessage.value = "Pick at least one Monikers deck with cards!"
            return
        }

        val style = _monikersPlayStyle.value
        val assignments = _monikersTeamAssignments.value
        var teamA = players.filter { assignments[it.id] == MonikersTeam.TEAM_A }
        var teamB = players.filter { assignments[it.id] == MonikersTeam.TEAM_B }
        if (style == MonikersPlayStyle.TEAMS && (teamA.isEmpty() || teamB.isEmpty())) {
            teamA = players.filterIndexed { idx, _ -> idx % 2 == 0 }
            teamB = players.filterIndexed { idx, _ -> idx % 2 == 1 }
        }
        val startPlayerIdx = players.indexOfFirst { it.id == _selectedStartingPlayerId.value }
            .takeIf { it >= 0 } ?: 0
        val timerSec = _monikersTimerSeconds.value

        _monikersSession.value = MonikersSessionState(
            groupName = group.group.name,
            playStyle = style,
            teamAPlayers = teamA,
            teamBPlayers = teamB,
            allPlayers = players,
            activeTeam = MonikersTeam.TEAM_A,
            teamAClueIndex = 0,
            teamBClueIndex = 0,
            coopPlayerIndex = startPlayerIdx,
            teamAScore = 0,
            teamBScore = 0,
            coopScore = 0,
            round = MonikersRound.ROUND_1,
            phase = MonikersPhase.READY_TURN,
            curatedCards = curated,
            roundPile = curated.shuffled(),
            timerSeconds = timerSec,
            secondsRemaining = timerSec,
            showHint = true,
            lastAction = MonikersLastAction.NONE,
            roundCardsScored = 0
        )
    }

    fun applyMonikersSettingsMidGame() {
        val pool = buildAvailableMonikersPool()
        val newCurated = MonikersRules.drawCuratedDeck(pool, _monikersTargetDeckSize.value)
        if (newCurated.isEmpty()) {
            _statusMessage.value = "Select at least one deck/category with cards!"
            return
        }
        _monikersCuratedPreview.value = newCurated
        _monikersSession.update { s ->
            if (s.phase == MonikersPhase.ACTIVE_TURN) {
                s.copy(curatedCards = newCurated)
            } else {
                s.copy(
                    curatedCards = newCurated,
                    roundPile = newCurated.shuffled(),
                    roundCardsScored = 0,
                    undoSnapshot = null
                )
            }
        }
        _statusMessage.value = "Updated Monikers deck (${newCurated.size} cards)"
    }

    fun startMonikersTurn() {
        val session = _monikersSession.value
        if (session.phase != MonikersPhase.READY_TURN || session.roundPile.isEmpty()) return
        monikersTimerJob?.cancel()

        _monikersSession.value = session.copy(
            phase = MonikersPhase.ACTIVE_TURN,
            secondsRemaining = session.timerSeconds,
            lastAction = MonikersLastAction.NONE,
            undoSnapshot = null
        )

        monikersTimerJob = viewModelScope.launch {
            while (true) {
                delay(1000L)
                val curr = _monikersSession.value
                if (curr.phase != MonikersPhase.ACTIVE_TURN) break
                val nextSec = curr.secondsRemaining - 1
                if (nextSec <= 0) {
                    val rotatedPile = MonikersRules.passCardToBottom(curr.roundPile)
                    _monikersSession.value = advanceTurnHolder(
                        curr.copy(
                            roundPile = rotatedPile,
                            secondsRemaining = 0,
                            phase = MonikersPhase.TIMES_UP_LOCK,
                            lastAction = MonikersLastAction.NONE,
                            undoSnapshot = null
                        )
                    )
                    break
                } else {
                    _monikersSession.update { it.copy(secondsRemaining = nextSec) }
                }
            }
        }
    }

    fun markMonikersGotIt() {
        val curr = _monikersSession.value
        if (curr.phase != MonikersPhase.ACTIVE_TURN || curr.roundPile.isEmpty()) return

        val remaining = MonikersRules.markCardGotIt(curr.roundPile)
        val nextTeamA = if (curr.playStyle == MonikersPlayStyle.TEAMS && curr.activeTeam == MonikersTeam.TEAM_A) curr.teamAScore + 1 else curr.teamAScore
        val nextTeamB = if (curr.playStyle == MonikersPlayStyle.TEAMS && curr.activeTeam == MonikersTeam.TEAM_B) curr.teamBScore + 1 else curr.teamBScore
        val nextCoop = if (curr.playStyle == MonikersPlayStyle.COOP) curr.coopScore + 1 else curr.coopScore

        if (remaining.isEmpty()) {
            monikersTimerJob?.cancel()
            val finishedPhase = if (MonikersRules.nextRound(curr.round) == null) {
                MonikersPhase.GAME_OVER
            } else {
                MonikersPhase.ROUND_COMPLETE
            }
            _monikersSession.value = curr.copy(
                roundPile = emptyList(),
                teamAScore = nextTeamA,
                teamBScore = nextTeamB,
                coopScore = nextCoop,
                roundCardsScored = curr.roundCardsScored + 1,
                lastAction = MonikersLastAction.GOT_IT,
                phase = finishedPhase,
                undoSnapshot = null
            )
        } else {
            val undo = MonikersUndoSnapshot(
                roundPile = curr.roundPile,
                teamAScore = curr.teamAScore,
                teamBScore = curr.teamBScore,
                coopScore = curr.coopScore,
                roundCardsScored = curr.roundCardsScored
            )
            _monikersSession.value = curr.copy(
                roundPile = remaining,
                teamAScore = nextTeamA,
                teamBScore = nextTeamB,
                coopScore = nextCoop,
                roundCardsScored = curr.roundCardsScored + 1,
                lastAction = MonikersLastAction.GOT_IT,
                undoSnapshot = undo
            )
        }
    }

    fun passMonikersCard() {
        val curr = _monikersSession.value
        if (curr.phase != MonikersPhase.ACTIVE_TURN || curr.roundPile.isEmpty()) return
        val nextPile = MonikersRules.passCardToBottom(curr.roundPile)
        val undo = MonikersUndoSnapshot(
            roundPile = curr.roundPile,
            teamAScore = curr.teamAScore,
            teamBScore = curr.teamBScore,
            coopScore = curr.coopScore,
            roundCardsScored = curr.roundCardsScored
        )
        _monikersSession.value = curr.copy(
            roundPile = nextPile,
            lastAction = MonikersLastAction.PASSED,
            undoSnapshot = undo
        )
    }

    fun undoLastMonikersAction() {
        val curr = _monikersSession.value
        val snap = curr.undoSnapshot ?: return
        if (curr.phase != MonikersPhase.ACTIVE_TURN) return
        _monikersSession.value = curr.copy(
            roundPile = snap.roundPile,
            teamAScore = snap.teamAScore,
            teamBScore = snap.teamBScore,
            coopScore = snap.coopScore,
            roundCardsScored = snap.roundCardsScored,
            lastAction = MonikersLastAction.NONE,
            undoSnapshot = null
        )
    }

    fun toggleMonikersHintVisible() {
        _monikersSession.update { it.copy(showHint = !it.showHint) }
    }

    fun proceedFromTimesUpLock() {
        _monikersSession.update { s ->
            if (s.phase != MonikersPhase.TIMES_UP_LOCK) return@update s
            s.copy(
                phase = MonikersPhase.READY_TURN,
                secondsRemaining = s.timerSeconds,
                lastAction = MonikersLastAction.NONE,
                undoSnapshot = null
            )
        }
    }

    fun startNextMonikersRound() {
        monikersTimerJob?.cancel()
        val curr = _monikersSession.value
        val nextRound = MonikersRules.nextRound(curr.round) ?: return
        val rotated = advanceTurnHolder(curr)
        _monikersSession.value = rotated.copy(
            round = nextRound,
            phase = MonikersPhase.READY_TURN,
            roundPile = curr.curatedCards.shuffled(),
            secondsRemaining = curr.timerSeconds,
            lastAction = MonikersLastAction.NONE,
            roundCardsScored = 0,
            undoSnapshot = null
        )
    }

    fun exitMonikersGame() {
        monikersTimerJob?.cancel()
    }

    private fun advanceTurnHolder(session: MonikersSessionState): MonikersSessionState {
        return when (session.playStyle) {
            MonikersPlayStyle.TEAMS -> {
                if (session.activeTeam == MonikersTeam.TEAM_A) {
                    session.copy(
                        activeTeam = MonikersTeam.TEAM_B,
                        teamAClueIndex = session.teamAClueIndex + 1
                    )
                } else {
                    session.copy(
                        activeTeam = MonikersTeam.TEAM_A,
                        teamBClueIndex = session.teamBClueIndex + 1
                    )
                }
            }
            MonikersPlayStyle.COOP -> {
                val nextIdx = if (session.allPlayers.isNotEmpty()) {
                    (session.coopPlayerIndex + 1) % session.allPlayers.size
                } else 0
                session.copy(coopPlayerIndex = nextIdx)
            }
        }
    }

    // ---- PLAYER GROUPS & PHOTO COMPRESSION ----

    fun createPlayerGroup(name: String, onCreated: (String) -> Unit = {}) {
        viewModelScope.launch {
            val id = repository.createPlayerGroup(name)
            _selectedGroupId.value = id
            _selectedStartingPlayerId.value = null
            _statusMessage.value = "Group created!"
            onCreated(id)
        }
    }

    fun renamePlayerGroup(group: PlayerGroupEntity, newName: String) {
        viewModelScope.launch { repository.renamePlayerGroup(group, newName) }
    }

    fun deletePlayerGroup(groupId: String) {
        viewModelScope.launch {
            repository.deletePlayerGroup(groupId)
            if (_selectedGroupId.value == groupId) {
                _selectedGroupId.value = null
                _selectedStartingPlayerId.value = null
            }
            _statusMessage.value = "Group deleted"
        }
    }

    fun addPlayerWithUri(groupId: String, name: String, photoUri: Uri?) {
        if (name.isBlank()) return
        viewModelScope.launch {
            val dataUrl = if (photoUri != null) {
                withContext(Dispatchers.IO) {
                    ImageUtils.compressUriToDataUrl(getApplication(), photoUri)
                }.orEmpty()
            } else ""
            repository.addPlayer(groupId, name, dataUrl)
        }
    }

    fun updatePlayerWithUri(player: PlayerEntity, newName: String, newPhotoUri: Uri?, clearPhoto: Boolean) {
        viewModelScope.launch {
            val photoUrl = when {
                clearPhoto -> ""
                newPhotoUri != null -> withContext(Dispatchers.IO) {
                    ImageUtils.compressUriToDataUrl(getApplication(), newPhotoUri)
                } ?: player.photoDataUrl
                else -> player.photoDataUrl
            }
            repository.updatePlayer(
                player.copy(
                    name = newName.trim().ifEmpty { player.name },
                    photoDataUrl = photoUrl
                )
            )
        }
    }

    fun deletePlayer(playerId: String) {
        viewModelScope.launch { repository.deletePlayer(playerId) }
    }

    // ---- TRUTH OR DARE DECKS, SUB-CATEGORIES & CARDS ----

    fun observeCategoriesForDeck(deckId: String): Flow<List<CategoryEntity>> =
        repository.observeCategoriesForDeck(deckId)

    fun observeCardsForDeck(deckId: String): Flow<List<CardEntity>> =
        repository.observeCardsForDeck(deckId)

    fun createDeck(name: String, emoji: String) {
        viewModelScope.launch {
            repository.createDeck(name, emoji)
            _statusMessage.value = "Deck created!"
        }
    }

    fun renameDeck(deck: DeckEntity, newName: String, newEmoji: String) {
        viewModelScope.launch { repository.renameDeck(deck, newName, newEmoji) }
    }

    fun duplicateDeck(deckFull: DeckFull) {
        viewModelScope.launch {
            repository.duplicateDeck(deckFull)
            _statusMessage.value = "Deck duplicated!"
        }
    }

    fun deleteDeck(deckId: String) {
        viewModelScope.launch {
            repository.deleteDeck(deckId)
            _selectedDeckIds.update { it - deckId }
            _statusMessage.value = "Deck deleted"
        }
    }

    fun createCategory(deckId: String, name: String) {
        viewModelScope.launch { repository.createCategory(deckId, name) }
    }

    fun renameCategory(category: CategoryEntity, newName: String) {
        viewModelScope.launch { repository.renameCategory(category, newName) }
    }

    fun deleteCategory(categoryId: String) {
        viewModelScope.launch { repository.deleteCategory(categoryId) }
    }

    fun addCard(deckId: String, categoryId: String, type: CardType, text: String, secondaryText: String) {
        viewModelScope.launch { repository.addCard(deckId, categoryId, type, text, secondaryText) }
    }

    fun updateCard(card: CardEntity) {
        viewModelScope.launch { repository.updateCard(card) }
    }

    fun toggleCardFavorite(card: CardEntity) {
        viewModelScope.launch { repository.toggleCardFavorite(card) }
    }

    fun deleteCard(cardId: String) {
        viewModelScope.launch { repository.deleteCard(cardId) }
    }

    fun bulkImportCards(deckId: String, categoryId: String, type: CardType, rawLines: String): Int {
        val parsed = DeckCodec.parseBulkCards(rawLines, deckId, categoryId, type)
        if (parsed.isNotEmpty()) {
            viewModelScope.launch {
                repository.addCards(parsed)
                _statusMessage.value = "Imported ${parsed.size} cards!"
            }
        }
        return parsed.size
    }

    fun encodeDeckCode(deckFull: DeckFull): String = DeckCodec.encodeDeckCode(deckFull)

    fun importDeckCode(rawCode: String, onResult: (Result<DeckEntity>) -> Unit) {
        viewModelScope.launch {
            val res = repository.importDeckCode(rawCode)
            res.onSuccess { _statusMessage.value = "Imported '${it.name}'!" }
            onResult(res)
        }
    }

    // ---- JUST ONE DECKS & 5-WORD CARDS ----

    fun observeJustOneCardsForDeck(deckId: String): Flow<List<JustOneCardEntity>> =
        repository.observeJustOneCardsForDeck(deckId)

    fun createJustOneDeck(name: String, emoji: String) {
        viewModelScope.launch {
            repository.createJustOneDeck(name, emoji)
            _statusMessage.value = "Just One deck created!"
        }
    }

    fun renameJustOneDeck(deck: JustOneDeckEntity, newName: String, newEmoji: String) {
        viewModelScope.launch { repository.renameJustOneDeck(deck, newName, newEmoji) }
    }

    fun duplicateJustOneDeck(deckFull: JustOneDeckFull) {
        viewModelScope.launch {
            repository.duplicateJustOneDeck(deckFull)
            _statusMessage.value = "Just One deck duplicated!"
        }
    }

    fun deleteJustOneDeck(deckId: String) {
        viewModelScope.launch {
            repository.deleteJustOneDeck(deckId)
            _selectedJustOneDeckIds.update { it - deckId }
            _statusMessage.value = "Deck deleted"
        }
    }

    fun addJustOneCard(deckId: String, words: List<String>) {
        viewModelScope.launch { repository.addJustOneCard(deckId, words) }
    }

    fun updateJustOneCard(card: JustOneCardEntity) {
        viewModelScope.launch { repository.updateJustOneCard(card) }
    }

    fun toggleJustOneCardFavorite(card: JustOneCardEntity) {
        viewModelScope.launch { repository.toggleJustOneCardFavorite(card) }
    }

    fun deleteJustOneCard(cardId: String) {
        viewModelScope.launch { repository.deleteJustOneCard(cardId) }
    }

    fun bulkImportJustOneCards(deckId: String, rawLines: String): Int {
        val parsed = DeckCodec.parseBulkJustOneCards(rawLines, deckId)
        if (parsed.isNotEmpty()) {
            viewModelScope.launch {
                repository.addJustOneCards(parsed)
                _statusMessage.value = "Imported ${parsed.size} 5-word cards!"
            }
        }
        return parsed.size
    }

    fun encodeJustOneDeckCode(deckFull: JustOneDeckFull): String =
        DeckCodec.encodeJustOneDeckCode(deckFull)

    fun importJustOneDeckCode(rawCode: String, onResult: (Result<JustOneDeckEntity>) -> Unit) {
        viewModelScope.launch {
            val res = repository.importJustOneDeckCode(rawCode)
            res.onSuccess { _statusMessage.value = "Imported '${it.name}'!" }
            onResult(res)
        }
    }

    // ---- MONIKERS DECKS, CATEGORIES & CARDS ----

    fun observeMonikersCategoriesForDeck(deckId: String): Flow<List<MonikersCategoryEntity>> =
        repository.observeMonikersCategoriesForDeck(deckId)

    fun observeMonikersCardsForDeck(deckId: String): Flow<List<MonikersCardEntity>> =
        repository.observeMonikersCardsForDeck(deckId)

    fun createMonikersDeck(name: String, emoji: String) {
        viewModelScope.launch {
            repository.createMonikersDeck(name, emoji)
            _statusMessage.value = "Monikers deck created!"
        }
    }

    fun renameMonikersDeck(deck: MonikersDeckEntity, newName: String, newEmoji: String) {
        viewModelScope.launch { repository.renameMonikersDeck(deck, newName, newEmoji) }
    }

    fun duplicateMonikersDeck(deckFull: MonikersDeckFull) {
        viewModelScope.launch {
            repository.duplicateMonikersDeck(deckFull)
            _statusMessage.value = "Monikers deck duplicated!"
        }
    }

    fun deleteMonikersDeck(deckId: String) {
        viewModelScope.launch {
            repository.deleteMonikersDeck(deckId)
            _selectedMonikersDeckIds.update { it - deckId }
            _statusMessage.value = "Deck deleted"
        }
    }

    fun createMonikersCategory(deckId: String, name: String) {
        viewModelScope.launch { repository.createMonikersCategory(deckId, name) }
    }

    fun renameMonikersCategory(category: MonikersCategoryEntity, newName: String) {
        viewModelScope.launch { repository.renameMonikersCategory(category, newName) }
    }

    fun deleteMonikersCategory(categoryId: String) {
        viewModelScope.launch { repository.deleteMonikersCategory(categoryId) }
    }

    fun addMonikersCard(deckId: String, categoryId: String, name: String, hint: String) {
        viewModelScope.launch { repository.addMonikersCard(deckId, categoryId, name, hint) }
    }

    fun updateMonikersCard(card: MonikersCardEntity) {
        viewModelScope.launch { repository.updateMonikersCard(card) }
    }

    fun toggleMonikersCardFavorite(card: MonikersCardEntity) {
        viewModelScope.launch { repository.toggleMonikersCardFavorite(card) }
    }

    fun deleteMonikersCard(cardId: String) {
        viewModelScope.launch { repository.deleteMonikersCard(cardId) }
    }

    fun bulkImportMonikersCards(deckId: String, categoryId: String, rawLines: String): Int {
        val parsed = DeckCodec.parseBulkMonikersCards(rawLines, deckId, categoryId)
        if (parsed.isNotEmpty()) {
            viewModelScope.launch {
                repository.addMonikersCards(parsed)
                _statusMessage.value = "Imported ${parsed.size} Monikers cards!"
            }
        }
        return parsed.size
    }

    fun encodeMonikersDeckCode(deckFull: MonikersDeckFull): String =
        DeckCodec.encodeMonikersDeckCode(deckFull)

    fun importMonikersDeckCode(rawCode: String, onResult: (Result<MonikersDeckEntity>) -> Unit) {
        viewModelScope.launch {
            val res = repository.importMonikersDeckCode(rawCode)
            res.onSuccess { _statusMessage.value = "Imported '${it.name}'!" }
            onResult(res)
        }
    }

    // ---- SPECTRUM PAIRS ----

    fun addSpectrumPair(left: String, right: String) {
        viewModelScope.launch { repository.addSpectrumPair(left, right) }
    }

    fun updateSpectrumPair(pair: SpectrumPairEntity) {
        viewModelScope.launch { repository.updateSpectrumPair(pair) }
    }

    fun toggleSpectrumSelected(pair: SpectrumPairEntity) {
        viewModelScope.launch { repository.toggleSpectrumSelected(pair) }
    }

    fun toggleSpectrumFavorite(pair: SpectrumPairEntity) {
        viewModelScope.launch { repository.toggleSpectrumFavorite(pair) }
    }

    fun setAllSpectrumSelected(selected: Boolean) {
        viewModelScope.launch { repository.setAllSpectrumSelected(selected) }
    }

    fun deleteSpectrumPair(pairId: String) {
        viewModelScope.launch { repository.deleteSpectrumPair(pairId) }
    }

    fun bulkImportSpectrumPairs(rawLines: String): Int {
        val parsed = DeckCodec.parseBulkSpectrumPairs(rawLines)
        if (parsed.isNotEmpty()) {
            viewModelScope.launch {
                repository.addSpectrumPairs(parsed)
                _statusMessage.value = "Imported ${parsed.size} spectrum pairs!"
            }
        }
        return parsed.size
    }

    // ---- SETTINGS & BACKUP ----

    fun setHapticsEnabled(enabled: Boolean) {
        viewModelScope.launch { repository.setHapticsEnabled(enabled) }
    }

    fun setReducedMotionEnabled(enabled: Boolean) {
        viewModelScope.launch { repository.setReducedMotionEnabled(enabled) }
    }

    fun setLoserConsequencesEnabled(enabled: Boolean) {
        viewModelScope.launch { repository.setLoserConsequencesEnabled(enabled) }
    }

    fun setDarkModeEnabled(enabled: Boolean) {
        viewModelScope.launch { repository.setDarkModeEnabled(enabled) }
    }

    fun setSoundEnabled(enabled: Boolean) {
        viewModelScope.launch { repository.setSoundEnabled(enabled) }
    }

    fun setMusicEnabled(enabled: Boolean) {
        viewModelScope.launch { repository.setMusicEnabled(enabled) }
    }

    suspend fun getFullBackupJson(): String = repository.exportFullBackupJson()

    fun restoreFullBackupJson(json: String) {
        viewModelScope.launch {
            val res = repository.restoreFullBackupJson(json)
            res.onSuccess { count ->
                _statusMessage.value = "Restored $count decks & all saved data!"
            }.onFailure { err ->
                _statusMessage.value = "Restore failed: ${err.message ?: "Invalid file"}"
            }
        }
    }

    fun resetStarterContent() {
        viewModelScope.launch {
            repository.resetStarterContent()
            _statusMessage.value = "Starter packs restored!"
        }
    }
}
