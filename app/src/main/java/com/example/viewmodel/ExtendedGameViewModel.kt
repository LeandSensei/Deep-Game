package com.example.viewmodel

import android.app.Application
import androidx.lifecycle.AndroidViewModel
import androidx.lifecycle.viewModelScope
import com.example.data.DeckCodec
import com.example.data.PartyPackCategoryEntity
import com.example.data.PartyPackDeckEntity
import com.example.data.PartyPackDeckFull
import com.example.data.PartyPackItemEntity
import com.example.data.PartyPackMode
import com.example.data.PartyRepository
import com.example.data.PlayerEntity
import com.example.data.PlayerGroupWithPlayers
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch

class ExtendedGameViewModel(application: Application) : AndroidViewModel(application) {
    private val repository = PartyRepository.getInstance(application)

    val partyPackDecksFull: StateFlow<List<PartyPackDeckFull>> = repository.partyPackDecksFull
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), emptyList())

    val playerGroups: StateFlow<List<PlayerGroupWithPlayers>> = repository.playerGroups
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), emptyList())

    private val _selectedDeckIdByMode = MutableStateFlow<Map<PartyPackMode, String?>>(emptyMap())
    val selectedDeckIdByMode: StateFlow<Map<PartyPackMode, String?>> = _selectedDeckIdByMode.asStateFlow()

    // Mode 5: Telestrations
    private val _telestrationsSession = MutableStateFlow(TelestrationsSessionState())
    val telestrationsSession: StateFlow<TelestrationsSessionState> = _telestrationsSession.asStateFlow()

    // Mode 6: Decrypto
    private val _decryptoSession = MutableStateFlow(DecryptoSessionState())
    val decryptoSession: StateFlow<DecryptoSessionState> = _decryptoSession.asStateFlow()

    // Mode 7: Secret Council
    private val _councilSession = MutableStateFlow(SecretCouncilSessionState())
    val councilSession: StateFlow<SecretCouncilSessionState> = _councilSession.asStateFlow()

    // Mode 8: Mystery Heist
    private val _heistSession = MutableStateFlow(MysteryHeistSessionState())
    val heistSession: StateFlow<MysteryHeistSessionState> = _heistSession.asStateFlow()

    // Mode 9: So Clover!
    private val _cloverSession = MutableStateFlow(SoCloverSessionState())
    val cloverSession: StateFlow<SoCloverSessionState> = _cloverSession.asStateFlow()

    // Mode 10: Deep Talks
    private val _selectedDeepTalksPackIds = MutableStateFlow<Set<String>>(emptySet())
    val selectedDeepTalksPackIds: StateFlow<Set<String>> = _selectedDeepTalksPackIds.asStateFlow()

    private val _deepTalksSession = MutableStateFlow(DeepTalksSessionState())
    val deepTalksSession: StateFlow<DeepTalksSessionState> = _deepTalksSession.asStateFlow()

    private val _statusMessage = MutableStateFlow<String?>(null)
    val statusMessage: StateFlow<String?> = _statusMessage.asStateFlow()

    fun clearStatusMessage() {
        _statusMessage.value = null
    }

    fun selectPackForMode(mode: PartyPackMode, deckId: String) {
        _selectedDeckIdByMode.update { it + (mode to deckId) }
    }

    fun activePackForMode(mode: PartyPackMode): PartyPackDeckFull? {
        val all = partyPackDecksFull.value.filter { it.deck.mode == mode }
        val chosenId = _selectedDeckIdByMode.value[mode]
        return all.find { it.deck.id == chosenId } ?: all.firstOrNull()
    }

    fun observePartyPackCategories(deckId: String): Flow<List<PartyPackCategoryEntity>> =
        repository.observePartyPackCategoriesForDeck(deckId)

    fun observePartyPackItems(deckId: String): Flow<List<PartyPackItemEntity>> =
        repository.observePartyPackItemsForDeck(deckId)

    // =====================================================================
    // PARTY PACK DECKS CRUD & SHARE CODES
    // =====================================================================

    fun createPartyPackDeck(mode: PartyPackMode, name: String, emoji: String) {
        if (name.isBlank()) return
        viewModelScope.launch {
            repository.createPartyPackDeck(mode, name, emoji)
            _statusMessage.value = "Created ${mode.label} pack"
        }
    }

    fun renamePartyPackDeck(deck: PartyPackDeckEntity, newName: String, newEmoji: String) {
        if (newName.isBlank()) return
        viewModelScope.launch {
            repository.renamePartyPackDeck(deck, newName.trim(), newEmoji)
        }
    }

    fun duplicatePartyPackDeck(deckFull: PartyPackDeckFull) {
        viewModelScope.launch {
            repository.duplicatePartyPackDeck(deckFull)
            _statusMessage.value = "Pack duplicated"
        }
    }

    fun deletePartyPackDeck(deckId: String) {
        viewModelScope.launch {
            repository.deletePartyPackDeck(deckId)
        }
    }

    fun createPartyPackCategory(deckId: String, name: String) {
        if (name.isBlank()) return
        viewModelScope.launch {
            repository.createPartyPackCategory(deckId, name)
        }
    }

    fun renamePartyPackCategory(category: PartyPackCategoryEntity, newName: String) {
        if (newName.isBlank()) return
        viewModelScope.launch {
            repository.renamePartyPackCategory(category, newName.trim())
        }
    }

    fun deletePartyPackCategory(categoryId: String) {
        viewModelScope.launch {
            repository.deletePartyPackCategory(categoryId)
        }
    }

    fun addPartyPackItem(
        deckId: String,
        categoryId: String,
        primaryText: String,
        secondaryText: String = "",
        itemKind: String = "DEFAULT"
    ) {
        if (primaryText.isBlank()) return
        viewModelScope.launch {
            repository.addPartyPackItem(deckId, categoryId, itemKind, primaryText, secondaryText)
        }
    }

    fun updatePartyPackItem(item: PartyPackItemEntity) {
        viewModelScope.launch {
            repository.updatePartyPackItem(item)
        }
    }

    fun togglePartyPackItemFavorite(item: PartyPackItemEntity) {
        viewModelScope.launch {
            repository.togglePartyPackItemFavorite(item)
        }
    }

    fun deletePartyPackItem(itemId: String) {
        viewModelScope.launch {
            repository.deletePartyPackItem(itemId)
        }
    }

    fun bulkImportPartyPackItems(
        deckId: String,
        categoryId: String,
        rawText: String,
        itemKind: String = "DEFAULT"
    ): Int {
        val parsed = DeckCodec.parseBulkPartyPackItems(rawText, deckId, categoryId, itemKind)
        if (parsed.isEmpty()) return 0
        viewModelScope.launch {
            repository.addPartyPackItems(parsed)
            _statusMessage.value = "Added ${parsed.size} items"
        }
        return parsed.size
    }

    fun encodePartyPackCode(deckFull: PartyPackDeckFull): String =
        DeckCodec.encodePartyPackCode(deckFull)

    fun importPartyPackCode(code: String, onDone: (Result<PartyPackDeckEntity>) -> Unit) {
        viewModelScope.launch {
            val res = repository.importPartyPackCode(code)
            onDone(res)
        }
    }

    // =====================================================================
    // MODE 5: TELESTRATIONS
    // =====================================================================

    fun startTelestrations(
        groupName: String,
        players: List<PlayerEntity>,
        startingPlayerId: String?,
        singleChainMode: Boolean
    ) {
        val ordered = orderPlayersStartingAt(players, startingPlayerId)
        val prompts = activePackForMode(PartyPackMode.TELESTRATIONS)
            ?.items?.map { it.primaryText }.orEmpty()
        _telestrationsSession.value = TelestrationsRules.createSession(
            groupName = groupName,
            players = ordered,
            prompts = prompts,
            singleChainMode = singleChainMode
        )
    }

    fun openTelestrationsActiveInput() {
        _telestrationsSession.update { s ->
            val phase = if (s.activeStepType == TelestrationStepType.DRAW) {
                TelestrationPhase.DRAWING
            } else {
                TelestrationPhase.GUESSING
            }
            s.copy(phase = phase)
        }
    }

    fun submitTelestrationsDrawing(strokes: List<DrawStroke>) {
        _telestrationsSession.update { TelestrationsRules.submitDrawing(it, strokes) }
    }

    fun submitTelestrationsGuess(guess: String) {
        _telestrationsSession.update { TelestrationsRules.submitGuess(it, guess) }
    }

    fun advanceTelestrationsReveal() {
        _telestrationsSession.update { TelestrationsRules.advanceReveal(it) }
    }

    // =====================================================================
    // MODE 6: DECRYPTO
    // =====================================================================

    fun startDecrypto(
        groupName: String,
        whitePlayers: List<PlayerEntity>,
        blackPlayers: List<PlayerEntity>
    ) {
        val words = activePackForMode(PartyPackMode.DECRYPTO)
            ?.items?.map { it.primaryText }.orEmpty()
        _decryptoSession.value = DecryptoRules.createSession(
            groupName = groupName,
            whitePlayers = whitePlayers,
            blackPlayers = blackPlayers,
            keywordPool = words
        )
    }

    fun openDecryptoTeamPrivacyScreen() {
        _decryptoSession.update { it.copy(phase = DecryptoPhase.TEAM_PRIVACY_PEEK) }
    }

    fun startDecryptoEncryptorPrivacy() {
        _decryptoSession.update { it.copy(phase = DecryptoPhase.ENCRYPTOR_PRIVACY) }
    }

    fun openDecryptoEncryptorWrite() {
        _decryptoSession.update { it.copy(phase = DecryptoPhase.ENCRYPTOR_WRITE_CLUES) }
    }

    fun submitDecryptoClues(clues: List<String>) {
        _decryptoSession.update { DecryptoRules.submitClues(it, clues) }
    }

    fun openDecryptoInterceptGuess() {
        _decryptoSession.update { it.copy(phase = DecryptoPhase.OPPONENT_INTERCEPT_GUESS) }
    }

    fun submitDecryptoInterceptGuess(guess: List<Int>) {
        _decryptoSession.update { DecryptoRules.submitInterceptGuess(it, guess) }
    }

    fun openDecryptoDecryptGuess() {
        _decryptoSession.update { it.copy(phase = DecryptoPhase.TEAM_DECRYPT_GUESS) }
    }

    fun submitDecryptoDecryptGuess(guess: List<Int>) {
        _decryptoSession.update { DecryptoRules.submitDecryptAndResolve(it, guess) }
    }

    fun advanceDecryptoNextTurn() {
        _decryptoSession.update { DecryptoRules.advanceNextTurn(it) }
    }

    // =====================================================================
    // MODE 7: SECRET COUNCIL
    // =====================================================================

    fun startSecretCouncil(groupName: String, players: List<PlayerEntity>) {
        val deck = activePackForMode(PartyPackMode.SECRET_COUNCIL)
        _councilSession.value = SecretCouncilRules.createSession(groupName, players, deck)
    }

    fun toggleCouncilRolePeek(reveal: Boolean) {
        _councilSession.update { it.copy(rolePeekRevealed = reveal) }
    }

    fun advanceCouncilRolePeek() {
        _councilSession.update { s ->
            val next = s.rolePeekIndex + 1
            if (next < s.players.size) {
                s.copy(rolePeekIndex = next, rolePeekRevealed = false)
            } else {
                s.copy(rolePeekRevealed = false, phase = SecretCouncilPhase.NOMINATE_CO_CHAIR)
            }
        }
    }

    fun nominateCouncilCoChair(playerId: String) {
        _councilSession.update {
            it.copy(
                nominatedCoChairId = playerId,
                voteCursorIndex = 0,
                votesByPlayerId = emptyMap(),
                phase = SecretCouncilPhase.COLLECT_VOTES
            )
        }
    }

    fun submitCouncilVote(approve: Boolean) {
        _councilSession.update { SecretCouncilRules.submitVote(it, approve) }
    }

    fun proceedFromCouncilVoteResult() {
        _councilSession.update { SecretCouncilRules.resolveVoteResult(it) }
    }

    fun openCouncilChairDiscard() {
        _councilSession.update { it.copy(phase = SecretCouncilPhase.CHAIR_DISCARD_PICK) }
    }

    fun chairDiscardPolicy(index: Int) {
        _councilSession.update { SecretCouncilRules.chairDiscard(it, index) }
    }

    fun openCouncilCoChairEnact() {
        _councilSession.update { it.copy(phase = SecretCouncilPhase.CO_CHAIR_ENACT_PICK) }
    }

    fun coChairEnactPolicy(index: Int) {
        _councilSession.update { SecretCouncilRules.coChairEnact(it, index) }
    }

    fun proposeCouncilVeto() {
        _councilSession.update { SecretCouncilRules.proposeVeto(it) }
    }

    fun resolveCouncilVeto(approved: Boolean) {
        _councilSession.update { SecretCouncilRules.resolveVeto(it, approved) }
    }

    fun proceedFromPolicyEnacted() {
        _councilSession.update { s ->
            if (s.activePower != ExecutivePower.NONE) {
                s.copy(phase = SecretCouncilPhase.EXECUTIVE_POWER)
            } else {
                SecretCouncilRules.advanceChair(s)
            }
        }
    }

    fun applyCouncilExecutivePower(targetId: String) {
        _councilSession.update { SecretCouncilRules.applyExecutivePowerTarget(it, targetId) }
    }

    fun finishCouncilExecutivePower() {
        _councilSession.update { SecretCouncilRules.advanceChair(it) }
    }

    // =====================================================================
    // MODE 8: MYSTERY HEIST
    // =====================================================================

    fun startMysteryHeist(
        groupName: String,
        players: List<PlayerEntity>,
        detectiveId: String?,
        includeAccomplice: Boolean,
        includeWitness: Boolean
    ) {
        val deck = activePackForMode(PartyPackMode.MYSTERY_HEIST)
        _heistSession.value = MysteryHeistRules.createSession(
            groupName = groupName,
            players = players,
            detectivePlayerId = detectiveId,
            includeAccomplice = includeAccomplice,
            includeWitness = includeWitness,
            deck = deck
        )
    }

    fun openHeistNightRoleView() {
        _heistSession.update { s ->
            val p = s.currentNightPlayer ?: return@update s
            val phase = if (p.role == HeistRole.MASTER_THIEF) {
                MysteryHeistPhase.NIGHT_THIEF_PICK
            } else {
                MysteryHeistPhase.NIGHT_DETECTIVE_VIEW
            }
            s.copy(phase = phase)
        }
    }

    fun submitHeistThiefSolution(clue: String, method: String) {
        _heistSession.update { MysteryHeistRules.selectThiefSolution(it, clue, method) }
    }

    fun advanceHeistNightCursor() {
        _heistSession.update { MysteryHeistRules.advanceNightCursor(it) }
    }

    fun setHeistTileMarker(tileId: String, optionIndex: Int) {
        _heistSession.update { MysteryHeistRules.setTileMarker(it, tileId, optionIndex) }
    }

    fun finishDetectiveTiles() {
        _heistSession.update { it.copy(phase = MysteryHeistPhase.INVESTIGATION_DISCUSSION) }
    }

    fun replaceHeistTile(tileIdToReplace: String, chosenOptionIndex: Int) {
        _heistSession.update { MysteryHeistRules.replaceTileWithSpare(it, tileIdToReplace, chosenOptionIndex) }
    }

    fun submitHeistAccusation(
        accuserId: String,
        suspectId: String,
        clueGuess: String,
        methodGuess: String
    ) {
        _heistSession.update {
            MysteryHeistRules.submitAccusation(it, accuserId, suspectId, clueGuess, methodGuess)
        }
    }

    fun resolveHeistWitnessSteal(guessedPlayerId: String) {
        _heistSession.update { MysteryHeistRules.resolveWitnessGuess(it, guessedPlayerId) }
    }

    fun advanceHeistRound() {
        _heistSession.update { MysteryHeistRules.advanceToNextRound(it) }
    }

    // =====================================================================
    // MODE 9: SO CLOVER!
    // =====================================================================

    fun startSoClover(groupName: String, players: List<PlayerEntity>, startingPlayerId: String?) {
        val ordered = orderPlayersStartingAt(players, startingPlayerId)
        val words = activePackForMode(PartyPackMode.SO_CLOVER)
            ?.items?.map { it.primaryText }.orEmpty()
        _cloverSession.value = SoCloverRules.createRound(
            groupName = groupName,
            players = ordered,
            writerIndex = 0,
            roundNumber = 1,
            totalScore = 0,
            wordPool = words
        )
    }

    fun openSoCloverEnterClues() {
        _cloverSession.update { it.copy(phase = SoCloverPhase.ENTER_CLUES) }
    }

    fun submitSoCloverClues(clues: List<String>) {
        _cloverSession.update { SoCloverRules.submitClues(it, clues) }
    }

    fun selectSoCloverTrayCard(cardId: String?) {
        _cloverSession.update { it.copy(selectedTrayCardId = cardId) }
    }

    fun placeSoCloverCardAtSlot(slotIdx: Int) {
        _cloverSession.update { SoCloverRules.placeSelectedCardAtSlot(it, slotIdx) }
    }

    fun rotateSoCloverSlot(slotIdx: Int) {
        _cloverSession.update { SoCloverRules.rotateSlotCard(it, slotIdx) }
    }

    fun checkSoCloverSolution() {
        _cloverSession.update { SoCloverRules.checkSolution(it) }
    }

    fun nextSoCloverRound() {
        val words = activePackForMode(PartyPackMode.SO_CLOVER)
            ?.items?.map { it.primaryText }.orEmpty()
        _cloverSession.update { s ->
            SoCloverRules.createRound(
                groupName = s.groupName,
                players = s.players,
                writerIndex = s.activeWriterIndex + 1,
                roundNumber = s.roundNumber + 1,
                totalScore = s.totalScore,
                wordPool = words
            )
        }
    }

    // =====================================================================
    // MODE 10: DEEP TALKS
    // =====================================================================

    fun selectOnlyDeepTalksPack(deckId: String) {
        _selectedDeepTalksPackIds.value = setOf(deckId)
    }

    fun selectAllDeepTalksPacks() {
        _selectedDeepTalksPackIds.value = emptySet()
    }

    fun toggleDeepTalksPackSelection(deckId: String) {
        val allIds = partyPackDecksFull.value
            .filter { it.deck.mode == PartyPackMode.DEEP_TALKS }
            .map { it.deck.id }
            .toSet()
        _selectedDeepTalksPackIds.update { current ->
            val effective = current.ifEmpty { allIds }
            if (deckId in effective) {
                val reduced = effective - deckId
                reduced.ifEmpty { effective }
            } else {
                effective + deckId
            }
        }
    }

    fun startDeepTalks(
        groupName: String,
        players: List<PlayerEntity>,
        startingPlayerId: String?,
        playMode: DeepTalksPlayMode,
        startLevel: DeepTalksLevel,
        includeWildcards: Boolean
    ) {
        val allPacks = partyPackDecksFull.value.filter { it.deck.mode == PartyPackMode.DEEP_TALKS }
        val chosenIds = _selectedDeepTalksPackIds.value
        val activePacks = allPacks.filter { it.deck.id in chosenIds }.ifEmpty { allPacks }
        val items = activePacks.flatMap { it.items }
        val categoryNames = activePacks.flatMap { it.categories }.associate { it.id to it.name }

        _deepTalksSession.value = DeepTalksRules.createSession(
            groupName = groupName,
            players = players,
            startingPlayerId = startingPlayerId,
            playMode = playMode,
            startLevel = startLevel,
            includeWildcards = includeWildcards,
            items = items,
            categoryNamesById = categoryNames
        )
    }

    fun drawNextDeepTalksCard(skipped: Boolean) {
        _deepTalksSession.update { DeepTalksRules.drawNextCard(it, skipped = skipped) }
    }

    fun levelUpDeepTalks() {
        _deepTalksSession.update { DeepTalksRules.levelUp(it) }
    }

    fun selectDeepTalksLevel(level: DeepTalksLevel) {
        _deepTalksSession.update { DeepTalksRules.selectLevel(it, level) }
    }

    fun toggleDeepTalksFollowUp() {
        _deepTalksSession.update { it.copy(followUpRevealed = !it.followUpRevealed) }
    }

    private fun orderPlayersStartingAt(
        players: List<PlayerEntity>,
        startingPlayerId: String?
    ): List<PlayerEntity> {
        val startIdx = players.indexOfFirst { it.id == startingPlayerId }.let { if (it >= 0) it else 0 }
        return if (players.isEmpty()) emptyList() else players.drop(startIdx) + players.take(startIdx)
    }
}
