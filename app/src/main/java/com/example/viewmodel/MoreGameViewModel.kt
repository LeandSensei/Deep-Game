package com.example.viewmodel

import android.app.Application
import androidx.lifecycle.AndroidViewModel
import androidx.lifecycle.viewModelScope
import com.example.data.PartyPackDeckFull
import com.example.data.PartyPackMode
import com.example.data.PartyRepository
import com.example.data.PlayerEntity
import com.example.data.PlayerGroupWithPlayers
import kotlinx.coroutines.Job
import kotlinx.coroutines.delay
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch

class MoreGameViewModel(application: Application) : AndroidViewModel(application) {
    private val repository = PartyRepository.getInstance(application)

    val partyPackDecksFull: StateFlow<List<PartyPackDeckFull>> = repository.partyPackDecksFull
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), emptyList())

    val playerGroups: StateFlow<List<PlayerGroupWithPlayers>> = repository.playerGroups
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), emptyList())

    private val _selectedDeckIdByMode = MutableStateFlow<Map<PartyPackMode, String?>>(emptyMap())
    val selectedDeckIdByMode: StateFlow<Map<PartyPackMode, String?>> = _selectedDeckIdByMode.asStateFlow()

    private val _hugotSession = MutableStateFlow(HugotSessionState())
    val hugotSession: StateFlow<HugotSessionState> = _hugotSession.asStateFlow()

    private val _paranoiaSession = MutableStateFlow(ParanoiaSessionState())
    val paranoiaSession: StateFlow<ParanoiaSessionState> = _paranoiaSession.asStateFlow()

    private val _paranoiaRevealProbability = MutableStateFlow(0.5f)
    val paranoiaRevealProbability: StateFlow<Float> = _paranoiaRevealProbability.asStateFlow()

    private val _charadesSession = MutableStateFlow(CharadesSessionState())
    val charadesSession: StateFlow<CharadesSessionState> = _charadesSession.asStateFlow()

    private val _mostLikelySession = MutableStateFlow(MostLikelyToSessionState())
    val mostLikelySession: StateFlow<MostLikelyToSessionState> = _mostLikelySession.asStateFlow()

    private val _insiderSession = MutableStateFlow(InsiderSessionState())
    val insiderSession: StateFlow<InsiderSessionState> = _insiderSession.asStateFlow()

    private var charadesTimerJob: Job? = null
    private var insiderTimerJob: Job? = null

    override fun onCleared() {
        charadesTimerJob?.cancel()
        insiderTimerJob?.cancel()
        super.onCleared()
    }

    fun selectPackForMode(mode: PartyPackMode, deckId: String) {
        _selectedDeckIdByMode.update { it + (mode to deckId) }
    }

    fun activePackForMode(mode: PartyPackMode): PartyPackDeckFull? {
        val all = partyPackDecksFull.value.filter { it.deck.mode == mode }
        val chosen = _selectedDeckIdByMode.value[mode]
        return all.find { it.deck.id == chosen } ?: all.firstOrNull()
    }

    // ---- MODE 11: HUGOT ----

    fun startHugot(
        groupName: String,
        players: List<PlayerEntity>,
        targetScore: Int
    ) {
        _hugotSession.value = HugotRules.createSession(
            groupName = groupName,
            players = players,
            targetScore = targetScore,
            pack = activePackForMode(PartyPackMode.HUGOT),
            singlePhoneMode = true
        )
    }

    fun hugotOpenFirstPlayerShield() {
        _hugotSession.update { it.copy(phase = HugotPhase.PLAYER_PICK_SHIELD) }
    }

    fun hugotRevealPickerHand() {
        _hugotSession.update { it.copy(phase = HugotPhase.PLAYER_PICK_WORD) }
    }

    fun hugotSwapCard(playerId: String, cardIndex: Int) {
        _hugotSession.update { HugotRules.swapCardInHand(it, playerId, cardIndex) }
    }

    fun hugotPickWord(playerId: String, word: String) {
        _hugotSession.update { HugotRules.pickWord(it, playerId, word, singlePhoneMode = true) }
    }

    fun hugotAwardWinner(winnerId: String) {
        _hugotSession.update { HugotRules.awardWinner(it, winnerId) }
    }

    fun hugotNextRound() {
        _hugotSession.update { HugotRules.nextRound(it, singlePhoneMode = true) }
    }

    // ---- MODE 12: PARANOIA ----

    fun setParanoiaRevealProbability(probability: Float) {
        _paranoiaRevealProbability.value = probability.coerceIn(0.1f, 0.95f)
    }

    fun startParanoia(
        groupName: String,
        players: List<PlayerEntity>,
        roundLimit: Int,
        revealProbability: Float = _paranoiaRevealProbability.value
    ) {
        _paranoiaSession.value = ParanoiaRules.createSession(
            groupName = groupName,
            players = players,
            roundLimit = roundLimit,
            pack = activePackForMode(PartyPackMode.PARANOIA),
            revealProbability = revealProbability
        )
    }

    fun paranoiaRevealQuestion() {
        _paranoiaSession.update { it.copy(phase = ParanoiaPhase.SECRET_PROMPT) }
    }

    fun paranoiaProceedToCoin() {
        _paranoiaSession.update { it.copy(phase = ParanoiaPhase.COIN_FLIP) }
    }

    fun paranoiaFlipCoin() {
        _paranoiaSession.update { ParanoiaRules.flipCoin(it) }
    }

    fun paranoiaNextTurn() {
        _paranoiaSession.update { ParanoiaRules.nextTurn(it) }
    }

    // ---- MODE 13: CHARADES ----

    fun startCharades(
        groupName: String,
        players: List<PlayerEntity>,
        selectedCategories: List<String>,
        timerSeconds: Int,
        passLimit: Int,
        tiltControlsEnabled: Boolean,
        maxRounds: Int
    ) {
        charadesTimerJob?.cancel()
        _charadesSession.value = CharadesRules.createSession(
            groupName = groupName,
            players = players,
            selectedCategories = selectedCategories,
            timerSeconds = timerSeconds,
            passLimit = passLimit,
            tiltControlsEnabled = tiltControlsEnabled,
            maxRounds = maxRounds,
            pack = activePackForMode(PartyPackMode.CHARADES)
        )
    }

    fun charadesBeginTurn() {
        _charadesSession.update {
            it.copy(
                secondsRemaining = it.timerSeconds,
                passesUsedThisTurn = 0,
                turnGotCount = 0,
                turnGotWords = emptyList(),
                turnPassedWords = emptyList(),
                phase = CharadesPhase.ACTIVE_TURN
            )
        }
        charadesTimerJob?.cancel()
        charadesTimerJob = viewModelScope.launch {
            while (true) {
                delay(1000L)
                val cur = _charadesSession.value
                if (cur.phase != CharadesPhase.ACTIVE_TURN) break
                val next = cur.secondsRemaining - 1
                if (next <= 0) {
                    _charadesSession.update { it.copy(secondsRemaining = 0, phase = CharadesPhase.TURN_SUMMARY) }
                    break
                } else {
                    _charadesSession.update { it.copy(secondsRemaining = next) }
                }
            }
        }
    }

    fun charadesGotIt() {
        _charadesSession.update { CharadesRules.markGotIt(it) }
    }

    fun charadesPass() {
        _charadesSession.update { CharadesRules.passWord(it) }
    }

    fun charadesFinishTurnEarly() {
        charadesTimerJob?.cancel()
        _charadesSession.update { it.copy(phase = CharadesPhase.TURN_SUMMARY) }
    }

    fun charadesNextTurn() {
        _charadesSession.update { CharadesRules.advanceTurn(it) }
    }

    // ---- MODE 15: MOST LIKELY TO ----

    fun startMostLikelyTo(
        groupName: String,
        players: List<PlayerEntity>,
        roundLimit: Int,
        consequencesEnabled: Boolean
    ) {
        _mostLikelySession.value = MostLikelyToRules.createSession(
            groupName = groupName,
            players = players,
            roundLimit = roundLimit,
            consequencesEnabled = consequencesEnabled,
            singlePhoneMode = true,
            pack = activePackForMode(PartyPackMode.MOST_LIKELY_TO)
        )
    }

    fun mostLikelyOpenVoterCard() {
        _mostLikelySession.update { it.copy(phase = MostLikelyPhase.SECRET_VOTE) }
    }

    fun mostLikelyCastVote(voterId: String, targetId: String) {
        _mostLikelySession.update { MostLikelyToRules.castVote(it, voterId, targetId, singlePhoneMode = true) }
    }

    fun mostLikelyStartRunoff() {
        _mostLikelySession.update { MostLikelyToRules.startRunoff(it, singlePhoneMode = true) }
    }

    fun mostLikelyShowConsequence() {
        _mostLikelySession.update { MostLikelyToRules.showConsequence(it) }
    }

    fun mostLikelyNextRound() {
        _mostLikelySession.update { MostLikelyToRules.nextRound(it, singlePhoneMode = true) }
    }

    // ---- MODE 17: INSIDER ----

    fun startInsider(
        groupName: String,
        players: List<PlayerEntity>,
        variation: InsiderVariation,
        quizSecondsTotal: Int,
        teamBattleRequested: Boolean
    ) {
        insiderTimerJob?.cancel()
        _insiderSession.value = InsiderRules.createSession(
            groupName = groupName,
            players = players,
            variation = variation,
            quizSecondsTotal = quizSecondsTotal,
            teamBattleRequested = teamBattleRequested,
            singlePhoneMode = true,
            pack = activePackForMode(PartyPackMode.INSIDER)
        )
    }

    fun insiderRevealRoleCard() {
        _insiderSession.update { it.copy(phase = InsiderPhase.ROLE_PEEK_CARD) }
    }

    fun insiderNextRolePeek() {
        val cur = _insiderSession.value
        val next = cur.peekCursor + 1
        if (next >= cur.players.size) {
            _insiderSession.update { it.copy(phase = InsiderPhase.QUIZ_ACTIVE) }
            startInsiderTimer()
        } else {
            _insiderSession.update { it.copy(peekCursor = next, phase = InsiderPhase.ROLE_PEEK_SHIELD) }
        }
    }

    fun insiderIncrementCounter(kind: String) {
        _insiderSession.update { s ->
            when (kind) {
                "YES" -> s.copy(yesCount = s.yesCount + 1)
                "NO" -> s.copy(noCount = s.noCount + 1)
                else -> s.copy(dontKnowCount = s.dontKnowCount + 1)
            }
        }
    }

    fun insiderMarkWordGuessed(guesserId: String) {
        _insiderSession.update { InsiderRules.markWordGuessed(it, guesserId, singlePhoneMode = true) }
    }

    fun insiderOpenVote1Card() {
        _insiderSession.update { it.copy(phase = InsiderPhase.DEDUCTION_VOTE_1) }
    }

    fun insiderSubmitVote1(voterId: String, isGuesserInsider: Boolean) {
        val updated = InsiderRules.submitVote1(_insiderSession.value, voterId, isGuesserInsider, singlePhoneMode = true)
        _insiderSession.value = updated
        if (updated.phase == InsiderPhase.ROUND_RESULT) insiderTimerJob?.cancel()
    }

    fun insiderOpenVote2Card() {
        _insiderSession.update { it.copy(phase = InsiderPhase.DEDUCTION_VOTE_2) }
    }

    fun insiderSubmitVote2(voterId: String, suspectId: String) {
        val updated = InsiderRules.submitVote2(_insiderSession.value, voterId, suspectId, singlePhoneMode = true)
        _insiderSession.value = updated
        if (updated.phase == InsiderPhase.ROUND_RESULT) insiderTimerJob?.cancel()
    }

    fun insiderResolveTieBreak(suspectId: String) {
        insiderTimerJob?.cancel()
        _insiderSession.update { InsiderRules.resolveTieBreak(it, suspectId) }
    }

    private fun startInsiderTimer() {
        insiderTimerJob?.cancel()
        insiderTimerJob = viewModelScope.launch {
            while (true) {
                delay(1000L)
                val cur = _insiderSession.value
                when (cur.phase) {
                    InsiderPhase.QUIZ_ACTIVE -> {
                        val next = cur.quizSecondsRemaining - 1
                        if (next <= 0) {
                            _insiderSession.value = InsiderRules.markTimedOut(cur)
                            break
                        } else {
                            _insiderSession.value = cur.copy(quizSecondsRemaining = next)
                        }
                    }
                    InsiderPhase.DEDUCTION_VOTE_1_SHIELD,
                    InsiderPhase.DEDUCTION_VOTE_1,
                    InsiderPhase.DEDUCTION_VOTE_2_SHIELD,
                    InsiderPhase.DEDUCTION_VOTE_2 -> {
                        if (cur.deductionSecondsRemaining > 0) {
                            _insiderSession.value = cur.copy(deductionSecondsRemaining = cur.deductionSecondsRemaining - 1)
                        }
                    }
                    InsiderPhase.ROUND_RESULT -> break
                    else -> Unit
                }
            }
        }
    }
}
