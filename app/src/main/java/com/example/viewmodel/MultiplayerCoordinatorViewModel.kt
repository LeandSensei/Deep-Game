package com.example.viewmodel

import android.app.Application
import androidx.lifecycle.AndroidViewModel
import androidx.lifecycle.viewModelScope
import com.example.data.CardEntity
import com.example.data.CardType
import com.example.data.JustOneCardEntity
import com.example.data.MonikersCardEntity
import com.example.data.PartyPackDeckFull
import com.example.data.PartyPackMode
import com.example.data.PartyRepository
import com.example.data.PlayerEntity
import com.example.data.SpectrumPairEntity
import com.example.multiplayer.FirestoreRoomRepository
import com.example.multiplayer.HotspotWebRtcManager
import com.example.multiplayer.MultiPhoneProjectionBundle
import com.example.multiplayer.MultiPhoneProjectionEngine
import com.example.multiplayer.PlayStyle
import com.example.multiplayer.PlayerActionEnvelope
import com.example.multiplayer.QrAndHandshakeCodec
import com.example.multiplayer.RemotePlayerInfo
import com.example.multiplayer.RoomConnectionStatus
import com.example.multiplayer.UnifiedMultiplayerSnapshot
import com.example.multiplayer.authStateFlow
import com.google.firebase.Firebase
import com.google.firebase.auth.FirebaseUser
import com.google.firebase.auth.auth
import kotlinx.coroutines.CancellationException
import kotlinx.coroutines.Job
import kotlinx.coroutines.NonCancellable
import kotlinx.coroutines.delay
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.catch
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch
import kotlinx.coroutines.sync.Mutex
import kotlinx.coroutines.sync.withLock
import kotlinx.coroutines.withContext
import java.util.UUID
import kotlin.math.abs
import kotlin.random.Random

class MultiplayerCoordinatorViewModel(application: Application) : AndroidViewModel(application) {
    private val appContext = application.applicationContext
    private val localRepo = PartyRepository.getInstance(application)
    private val firestoreRepo = FirestoreRoomRepository(application)
    private val hotspotManager = HotspotWebRtcManager(application)

    private val localDeviceUid = "dev_${UUID.randomUUID().toString().take(8)}"
    private val hostPublishMutex = Mutex()
    private val processedActionIds = HashSet<String>()

    private val _snapshot = MutableStateFlow(
        UnifiedMultiplayerSnapshot(
            myPlayerId = localDeviceUid,
            myDisplayName = "Player"
        )
    )
    val snapshot: StateFlow<UnifiedMultiplayerSnapshot> = _snapshot.asStateFlow()

    private val _authUser = MutableStateFlow(Firebase.auth.currentUser)
    val authUser: StateFlow<FirebaseUser?> = _authUser.asStateFlow()

    private val _statusBanner = MutableStateFlow<String?>(null)
    val statusBanner: StateFlow<String?> = _statusBanner.asStateFlow()

    private val _pendingVariantId = MutableStateFlow<String?>(null)
    val pendingVariantId: StateFlow<String?> = _pendingVariantId.asStateFlow()

    fun setActiveVariant(variantId: String?) {
        _pendingVariantId.value = variantId
    }

    // Authoritative Host Game States (only non-null when Host starts a Multi-Phone match)
    private var hostJustOne: JustOneSessionState? = null
    private var hostCouncil: SecretCouncilSessionState? = null
    private var hostCouncilRoleAcks = mutableSetOf<String>()
    private var hostHeist: MysteryHeistSessionState? = null
    private var hostHeistNightAcks = mutableSetOf<String>()
    private var hostDecrypto: DecryptoSessionState? = null
    private var hostTelestrations: TelestrationsSessionState? = null
    private var hostTelestrationsSubmitted = mutableSetOf<String>()
    private var hostSoClover: SoCloverSessionState? = null
    private var hostTod: TodSessionState? = null
    private var hostWave: WavelengthSessionState? = null
    private var hostMonikers: MonikersSessionState? = null
    private var hostDeepTalks: DeepTalksSessionState? = null
    private var hostHugot: HugotSessionState? = null
    private var hostComedyGod: ComedyGodSessionState? = null
    private var hostMostLikely: MostLikelyToSessionState? = null
    private var hostCodenames: CodenamesSessionState? = null
    private var hostInsider: InsiderSessionState? = null

    private var stateSequence: Long = 1L
    private val createdPrivateViewUids = mutableSetOf<String>()
    private var firestoreListenersJob: Job? = null
    private var hotspotPeersJob: Job? = null
    private var hotspotActionsJob: Job? = null
    private var hotspotClientJob: Job? = null
    private var monikersTimerJob: Job? = null
    private var comedyGodTimerJob: Job? = null
    private var insiderMpTimerJob: Job? = null
    private var authListenerJob: Job? = null

    init {
        authListenerJob = viewModelScope.launch {
            Firebase.auth.authStateFlow().collect { user ->
                _authUser.value = user
                val snap = _snapshot.value
                if (snap.playStyle == PlayStyle.ONLINE_ROOM && user == null && snap.status != RoomConnectionStatus.IDLE) {
                    teardownSessionInternal()
                }
            }
        }
    }

    override fun onCleared() {
        authListenerJob?.cancel()
        monikersTimerJob?.cancel()
        comedyGodTimerJob?.cancel()
        insiderMpTimerJob?.cancel()
        firestoreListenersJob?.cancel()
        hotspotPeersJob?.cancel()
        hotspotActionsJob?.cancel()
        hotspotClientJob?.cancel()
        hotspotManager.closeAll()
        super.onCleared()
    }

    fun clearStatusBanner() {
        _statusBanner.value = null
    }

    fun updateDisplayName(name: String) {
        val clean = name.take(24)
        _snapshot.update { s ->
            val updatedRoster = if (s.isHost && s.roster.isNotEmpty()) {
                s.roster.map { if (it.isHost) it.copy(name = clean.ifBlank { "Host" }) else it }
            } else s.roster
            s.copy(myDisplayName = clean, roster = updatedRoster)
        }
    }

    // =========================================================================
    // HOTSPOT P2P HOST & JOIN FLOW (OFFLINE, ZERO INTERNET, ZERO AUTH)
    // =========================================================================

    fun startHotspotHostLobby(mode: MainGameMode, hostName: String) {
        teardownSessionInternal()
        val cleanHost = hostName.trim().ifBlank { "Host" }
        val code = QrAndHandshakeCodec.generateFourLetterRoomCode()
        val hostPlayer = RemotePlayerInfo(
            uid = localDeviceUid,
            name = cleanHost,
            avatarSeed = abs(localDeviceUid.hashCode()),
            ready = true,
            isHost = true
        )
        _snapshot.value = UnifiedMultiplayerSnapshot(
            playStyle = PlayStyle.LOCAL_HOTSPOT,
            isHost = true,
            roomCode = code,
            hostUid = localDeviceUid,
            myPlayerId = localDeviceUid,
            myDisplayName = cleanHost,
            mode = mode,
            status = RoomConnectionStatus.LOBBY,
            roster = listOf(hostPlayer),
            stateSeq = 1L
        )
        attachHostHotspotCollectors()
        generateFreshHotspotInvite()
    }

    fun generateFreshHotspotInvite() {
        val snap = _snapshot.value
        if (snap.playStyle != PlayStyle.LOCAL_HOTSPOT || !snap.isHost) return
        _snapshot.update { it.copy(isCreatingHandshake = true, activeOfferCode = null) }
        viewModelScope.launch {
            val res = hotspotManager.createHostInviteOffer(
                roomCode = snap.roomCode,
                hostName = snap.myDisplayName.ifBlank { "Host" },
                hostId = snap.myPlayerId,
                mode = snap.mode
            )
            res.onSuccess { (slotId, encodedOffer) ->
                _snapshot.update {
                    it.copy(
                        isCreatingHandshake = false,
                        activeOfferCode = encodedOffer,
                        activeOfferSlotId = slotId
                    )
                }
            }.onFailure { err ->
                _snapshot.update { it.copy(isCreatingHandshake = false) }
                _statusBanner.value = err.message ?: "Failed creating Hotspot Invite QR"
            }
        }
    }

    fun acceptGuestAnswerOnHost(rawAnswerCode: String) {
        viewModelScope.launch {
            val res = hotspotManager.acceptGuestAnswer(rawAnswerCode)
            res.onSuccess { guest ->
                _statusBanner.value = "${guest.name} joined! Generating next invite..."
                generateFreshHotspotInvite()
            }.onFailure { err ->
                _statusBanner.value = err.message ?: "Invalid Guest Answer code"
            }
        }
    }

    fun startHotspotGuestJoin(mode: MainGameMode, guestName: String) {
        teardownSessionInternal()
        val cleanName = guestName.trim().ifBlank { "Player" }
        _snapshot.value = UnifiedMultiplayerSnapshot(
            playStyle = PlayStyle.LOCAL_HOTSPOT,
            isHost = false,
            roomCode = "",
            myPlayerId = localDeviceUid,
            myDisplayName = cleanName,
            mode = mode,
            status = RoomConnectionStatus.CONNECTING
        )
    }

    fun acceptHostOfferAsGuest(rawOfferCode: String, guestName: String) {
        val cleanName = guestName.trim().ifBlank { "Player" }
        _snapshot.update { it.copy(isCreatingHandshake = true, myDisplayName = cleanName) }
        viewModelScope.launch {
            val res = hotspotManager.acceptHostOfferAndCreateAnswer(
                rawOfferCode = rawOfferCode,
                guestName = cleanName,
                guestId = localDeviceUid
            )
            res.onSuccess { (offer, answerCode) ->
                val mode = enumValues<MainGameMode>().firstOrNull { it.name == offer.mode }
                    ?: _snapshot.value.mode
                _snapshot.update {
                    it.copy(
                        isCreatingHandshake = false,
                        roomCode = offer.roomCode,
                        hostUid = offer.senderId,
                        mode = mode,
                        activeAnswerCode = answerCode,
                        status = RoomConnectionStatus.LOBBY
                    )
                }
                attachGuestHotspotCollector()
            }.onFailure { err ->
                _snapshot.update { it.copy(isCreatingHandshake = false) }
                _statusBanner.value = err.message ?: "Could not read Host Invite QR"
            }
        }
    }

    private fun attachHostHotspotCollectors() {
        hotspotPeersJob?.cancel()
        hotspotPeersJob = viewModelScope.launch {
            hotspotManager.connectedPeers.collect { peers ->
                val snap = _snapshot.value
                val hostPlayer = RemotePlayerInfo(
                    uid = snap.myPlayerId,
                    name = snap.myDisplayName.ifBlank { "Host" },
                    avatarSeed = abs(snap.myPlayerId.hashCode()),
                    ready = true,
                    isHost = true
                )
                val fullRoster = listOf(hostPlayer) + peers
                _snapshot.update { it.copy(roster = fullRoster) }
                if (snap.status == RoomConnectionStatus.LOBBY) {
                    hotspotManager.broadcastHostState(
                        stateSeq = ++stateSequence,
                        status = "LOBBY",
                        mode = snap.mode,
                        roomCode = snap.roomCode,
                        hostName = snap.myDisplayName.ifBlank { "Host" },
                        roster = fullRoster,
                        publicData = emptyMap(),
                        privateViewsByUid = emptyMap()
                    )
                }
            }
        }
        hotspotActionsJob?.cancel()
        hotspotActionsJob = viewModelScope.launch {
            hotspotManager.incomingActions.collect { action ->
                handleHostAction(action)
            }
        }
    }

    private fun attachGuestHotspotCollector() {
        hotspotClientJob?.cancel()
        hotspotClientJob = viewModelScope.launch {
            hotspotManager.clientStateFrames.collect { frame ->
                if (frame != null) {
                    val roomStatus = when (frame.status) {
                        "PLAYING" -> RoomConnectionStatus.PLAYING
                        "ENDED" -> RoomConnectionStatus.ENDED
                        else -> RoomConnectionStatus.LOBBY
                    }
                    _snapshot.update {
                        it.copy(
                            status = roomStatus,
                            mode = frame.mode,
                            roomCode = frame.roomCode,
                            roster = frame.roster,
                            publicData = frame.publicData,
                            privateData = frame.privateData,
                            stateSeq = frame.stateSeq,
                            activeAnswerCode = if (roomStatus == RoomConnectionStatus.PLAYING) null else it.activeAnswerCode
                        )
                    }
                }
            }
        }
    }

    // =========================================================================
    // ONLINE ROOM HOST & JOIN FLOW (FIREBASE FIRESTORE + GOOGLE SIGN-IN)
    // =========================================================================

    fun createOnlineRoom(mode: MainGameMode, hostName: String) {
        val user = Firebase.auth.currentUser
        if (user == null) {
            _statusBanner.value = "Sign in with Google first to host an Online Room"
            return
        }
        teardownSessionInternal()
        val cleanName = hostName.trim().ifBlank { user.displayName ?: "Host" }.take(24)
        _snapshot.value = UnifiedMultiplayerSnapshot(
            playStyle = PlayStyle.ONLINE_ROOM,
            isHost = true,
            hostUid = user.uid,
            myPlayerId = user.uid,
            myDisplayName = cleanName,
            mode = mode,
            status = RoomConnectionStatus.CONNECTING
        )
        viewModelScope.launch {
            val res = firestoreRepo.createRoom(
                hostName = cleanName,
                mode = mode,
                avatarSeed = abs(user.uid.hashCode())
            )
            res.onSuccess { code ->
                _snapshot.update {
                    it.copy(
                        roomCode = code,
                        status = RoomConnectionStatus.LOBBY,
                        roster = listOf(
                            RemotePlayerInfo(
                                uid = user.uid,
                                name = cleanName,
                                avatarSeed = abs(user.uid.hashCode()),
                                ready = true,
                                isHost = true
                            )
                        )
                    )
                }
                startOnlineHostListeners(code, user.uid)
            }.onFailure { err ->
                _snapshot.update {
                    it.copy(
                        status = RoomConnectionStatus.ERROR,
                        errorMessage = err.localizedMessage ?: "Failed to create room"
                    )
                }
                _statusBanner.value = err.localizedMessage ?: "Failed to create room"
            }
        }
    }

    fun prepareOnlineGuestJoin(mode: MainGameMode, guestName: String) {
        val user = Firebase.auth.currentUser
        teardownSessionInternal()
        val cleanName = guestName.trim().ifBlank { user?.displayName ?: "Player" }.take(24)
        _snapshot.value = UnifiedMultiplayerSnapshot(
            playStyle = PlayStyle.ONLINE_ROOM,
            isHost = false,
            roomCode = "",
            myPlayerId = user?.uid ?: localDeviceUid,
            myDisplayName = cleanName,
            mode = mode,
            status = RoomConnectionStatus.IDLE
        )
    }

    fun updateGuestPendingMode(mode: MainGameMode) {
        _snapshot.update { it.copy(mode = mode) }
    }

    fun joinOnlineRoom(rawCode: String, displayName: String) {
        val user = Firebase.auth.currentUser
        if (user == null) {
            _statusBanner.value = "Sign in with Google first to join an Online Room"
            return
        }
        val currentMode = _snapshot.value.mode
        val cleanName = displayName.trim().ifBlank { user.displayName ?: "Player" }.take(24)
        teardownSessionInternal()
        _snapshot.value = UnifiedMultiplayerSnapshot(
            playStyle = PlayStyle.ONLINE_ROOM,
            isHost = false,
            myPlayerId = user.uid,
            myDisplayName = cleanName,
            mode = currentMode,
            status = RoomConnectionStatus.CONNECTING
        )
        viewModelScope.launch {
            val res = firestoreRepo.joinRoom(
                rawCode = rawCode,
                displayName = cleanName,
                avatarSeed = abs(user.uid.hashCode())
            )
            res.onSuccess { code ->
                _snapshot.update { it.copy(roomCode = code, status = RoomConnectionStatus.LOBBY) }
                startOnlineGuestListeners(code, user.uid)
            }.onFailure { err ->
                _snapshot.update {
                    it.copy(
                        status = RoomConnectionStatus.ERROR,
                        errorMessage = err.localizedMessage ?: "Could not join room"
                    )
                }
                _statusBanner.value = err.localizedMessage ?: "Could not join room"
            }
        }
    }

    private fun startOnlineHostListeners(roomCode: String, hostUid: String) {
        firestoreListenersJob?.cancel()
        firestoreListenersJob = viewModelScope.launch {
            launch {
                firestoreRepo.observeHostPlayers(roomCode, hostUid)
                    .catch { err ->
                        _statusBanner.value = err.localizedMessage ?: "Lobby sync error"
                    }
                    .collect { joinedPlayers ->
                        val snap = _snapshot.value
                        val hostPlayer = RemotePlayerInfo(
                            uid = hostUid,
                            name = snap.myDisplayName.ifBlank { "Host" },
                            avatarSeed = abs(hostUid.hashCode()),
                            ready = true,
                            isHost = true
                        )
                        val combined = (listOf(hostPlayer) + joinedPlayers.filter { it.uid != hostUid })
                            .distinctBy { it.uid }
                        _snapshot.update { it.copy(roster = combined) }
                        if (snap.status == RoomConnectionStatus.LOBBY) {
                            hostPublishMutex.withLock {
                                firestoreRepo.publishHostState(
                                    roomCode = roomCode,
                                    mode = snap.mode,
                                    status = "LOBBY",
                                    roster = combined,
                                    memberUids = combined.map { it.uid },
                                    stateSeq = ++stateSequence,
                                    publicState = mapOf("phase" to "LOBBY"),
                                    privateViewsByUid = emptyMap(),
                                    createdPrivateViewUids = createdPrivateViewUids
                                )
                            }
                        }
                    }
            }
            launch {
                firestoreRepo.observePendingActions(roomCode, hostUid)
                    .catch { err ->
                        _statusBanner.value = err.localizedMessage ?: "Action listener error"
                    }
                    .collect { pending ->
                        val fresh = pending.filter { (id, _) -> processedActionIds.add(id) }
                        if (fresh.isNotEmpty()) {
                            val ids = fresh.map { it.first }
                            fresh.forEach { (_, envelope) -> handleHostAction(envelope) }
                            val ackResult = firestoreRepo.markActionsProcessed(roomCode, ids)
                            if (ackResult.isFailure) {
                                processedActionIds.removeAll(ids.toSet())
                            }
                        }
                    }
            }
        }
    }

    private fun startOnlineGuestListeners(roomCode: String, guestUid: String) {
        firestoreListenersJob?.cancel()
        firestoreListenersJob = viewModelScope.launch {
            launch {
                firestoreRepo.observeRoom(roomCode)
                    .catch { err ->
                        _statusBanner.value = err.localizedMessage ?: "Room sync error"
                    }
                    .collect { room ->
                        if (room != null) {
                            val roomStatus = when (room.status) {
                                "PLAYING" -> RoomConnectionStatus.PLAYING
                                "ENDED" -> RoomConnectionStatus.ENDED
                                else -> RoomConnectionStatus.LOBBY
                            }
                            _snapshot.update { current ->
                                if (roomStatus != RoomConnectionStatus.ENDED && room.stateSeq < current.stateSeq) {
                                    current
                                } else {
                                    current.copy(
                                        hostUid = room.hostUid,
                                        mode = room.mode,
                                        status = roomStatus,
                                        roster = room.roster,
                                        publicData = room.publicState,
                                        stateSeq = room.stateSeq
                                    )
                                }
                            }
                        }
                    }
            }
            launch {
                firestoreRepo.observePrivateView(roomCode, guestUid)
                    .catch { err ->
                        if (err is CancellationException) throw err
                        val fsErr = err as? com.google.firebase.firestore.FirebaseFirestoreException
                        if (fsErr?.code != com.google.firebase.firestore.FirebaseFirestoreException.Code.PERMISSION_DENIED) {
                            _statusBanner.value = err.localizedMessage ?: "Private view sync error"
                        }
                    }
                    .collect { priv ->
                        if (priv.isNotEmpty()) {
                            _snapshot.update { it.copy(privateData = priv) }
                        }
                    }
            }
        }
    }

    fun removePlayerFromLobby(uid: String) {
        val snap = _snapshot.value
        if (!snap.isHost || uid == snap.myPlayerId) return
        if (snap.playStyle == PlayStyle.LOCAL_HOTSPOT) {
            hotspotManager.removePeer(uid)
        } else {
            _snapshot.update { s -> s.copy(roster = s.roster.filter { it.uid != uid }) }
            if (snap.playStyle == PlayStyle.ONLINE_ROOM && snap.roomCode.length == 4) {
                viewModelScope.launch {
                    firestoreRepo.disconnectPlayer(snap.roomCode, uid)
                }
            }
        }
    }

    fun leaveOrEndRoom() {
        val snap = _snapshot.value
        val wasOnlineHost = snap.playStyle == PlayStyle.ONLINE_ROOM && snap.isHost && snap.roomCode.length == 4
        val wasOnlineGuest = snap.playStyle == PlayStyle.ONLINE_ROOM && !snap.isHost &&
            snap.roomCode.length == 4 && snap.myPlayerId.isNotBlank()
        val codeToEnd = snap.roomCode
        val guestUid = snap.myPlayerId
        viewModelScope.launch {
            withContext(NonCancellable) {
                firestoreListenersJob?.cancel()
                firestoreListenersJob = null
                if (wasOnlineHost) {
                    firestoreRepo.endRoom(codeToEnd)
                } else if (wasOnlineGuest) {
                    firestoreRepo.disconnectPlayer(codeToEnd, guestUid)
                }
                teardownSessionInternal()
            }
        }
    }

    private fun teardownSessionInternal() {
        monikersTimerJob?.cancel()
        monikersTimerJob = null
        comedyGodTimerJob?.cancel()
        comedyGodTimerJob = null
        insiderMpTimerJob?.cancel()
        insiderMpTimerJob = null
        firestoreListenersJob?.cancel()
        firestoreListenersJob = null
        hotspotPeersJob?.cancel()
        hotspotPeersJob = null
        processedActionIds.clear()
        hotspotActionsJob?.cancel()
        hotspotActionsJob = null
        hotspotClientJob?.cancel()
        hotspotClientJob = null
        hotspotManager.closeAll()
        createdPrivateViewUids.clear()
        hostJustOne = null
        hostCouncil = null
        hostCouncilRoleAcks.clear()
        hostHeist = null
        hostHeistNightAcks.clear()
        hostDecrypto = null
        hostTelestrations = null
        hostTelestrationsSubmitted.clear()
        hostSoClover = null
        hostTod = null
        hostWave = null
        hostMonikers = null
        hostDeepTalks = null
        hostHugot = null
        hostComedyGod = null
        hostMostLikely = null
        hostCodenames = null
        hostInsider = null
        _snapshot.update {
            UnifiedMultiplayerSnapshot(
                playStyle = PlayStyle.SINGLE_PHONE,
                isHost = true,
                myPlayerId = Firebase.auth.currentUser?.uid ?: localDeviceUid,
                myDisplayName = it.myDisplayName
            )
        }
    }

    // =========================================================================
    // HOST GAME START + UNIFIED STATE BROADCAST
    // =========================================================================

    fun startMultiPhoneGame(
        selectedDeckIds: Set<String> = emptySet(),
        selectedPackId: String? = null,
        variantId: String? = null
    ) {
        val snap = _snapshot.value
        if (!snap.isHost) return
        val roster = snap.roster
        if (roster.isEmpty()) return
        val effectiveVariant = variantId ?: _pendingVariantId.value

        val entities = roster.map { p ->
            PlayerEntity(id = p.uid, groupId = snap.roomCode, name = p.name)
        }

        viewModelScope.launch {
            when (snap.mode) {
                MainGameMode.JUST_ONE -> {
                    val decks = localRepo.justOneDecksFull.first()
                    val cards = decks.filter { selectedDeckIds.isEmpty() || it.deck.id in selectedDeckIds }
                        .flatMap { it.cards }
                        .ifEmpty { decks.flatMap { it.cards } }
                        .ifEmpty {
                            listOf(
                                JustOneCardEntity("j1", "d", "Rainbow", "Volcano", "Guitar", "Compass", "Pirate"),
                                JustOneCardEntity("j2", "d", "Espresso", "Telescope", "Pancake", "Mermaid", "Lantern")
                            )
                        }
                        .shuffled()
                    val guesser = entities.first()
                    hostJustOne = JustOneSessionState(
                        groupName = "Room ${snap.roomCode}",
                        players = entities,
                        guesserIndex = 0,
                        inputMode = JustOneInputMode.PHONE_CLUES,
                        cardPool = cards,
                        cardIndex = 0,
                        phase = JustOnePhase.HIDE_AND_DRAW,
                        clueGivers = entities.filter { it.id != guesser.id },
                        roundNumber = 1
                    )
                }

                MainGameMode.SECRET_COUNCIL -> {
                    val packs = localRepo.partyPackDecksFull.first()
                        .filter { it.deck.mode == PartyPackMode.SECRET_COUNCIL }
                    val pack = packs.find { it.deck.id == selectedPackId } ?: packs.firstOrNull()
                    hostCouncilRoleAcks.clear()
                    hostCouncil = SecretCouncilRules.createSession("Room ${snap.roomCode}", entities, pack)
                }

                MainGameMode.MYSTERY_HEIST -> {
                    val packs = localRepo.partyPackDecksFull.first()
                        .filter { it.deck.mode == PartyPackMode.MYSTERY_HEIST }
                    val pack = packs.find { it.deck.id == selectedPackId } ?: packs.firstOrNull()
                    val fullCast = (effectiveVariant == "heist_full_cast" || effectiveVariant == null) && entities.size >= 6
                    hostHeistNightAcks.clear()
                    hostHeist = MysteryHeistRules.createSession(
                        groupName = "Room ${snap.roomCode}",
                        players = entities,
                        detectivePlayerId = entities.first().id,
                        includeAccomplice = fullCast,
                        includeWitness = fullCast,
                        deck = pack
                    )
                }

                MainGameMode.DECRYPTO -> {
                    val packs = localRepo.partyPackDecksFull.first()
                        .filter { it.deck.mode == PartyPackMode.DECRYPTO }
                    val pack = packs.find { it.deck.id == selectedPackId } ?: packs.firstOrNull()
                    val white = entities.filterIndexed { i, _ -> i % 2 == 0 }
                    val black = entities.filterIndexed { i, _ -> i % 2 != 0 }.ifEmpty { listOf(entities.last()) }
                    hostDecrypto = DecryptoRules.createSession(
                        groupName = "Room ${snap.roomCode}",
                        whitePlayers = white,
                        blackPlayers = black,
                        keywordPool = pack?.items?.map { it.primaryText }.orEmpty()
                    ).copy(phase = DecryptoPhase.ENCRYPTOR_WRITE_CLUES)
                }

                MainGameMode.TELESTRATIONS -> {
                    val packs = localRepo.partyPackDecksFull.first()
                        .filter { it.deck.mode == PartyPackMode.TELESTRATIONS }
                    val pack = packs.find { it.deck.id == selectedPackId } ?: packs.firstOrNull()
                    hostTelestrationsSubmitted.clear()
                    hostTelestrations = TelestrationsRules.createSession(
                        groupName = "Room ${snap.roomCode}",
                        players = entities,
                        prompts = pack?.items?.map { it.primaryText }.orEmpty(),
                        singleChainMode = false
                    ).copy(phase = TelestrationPhase.DRAWING)
                }

                MainGameMode.SO_CLOVER -> {
                    val packs = localRepo.partyPackDecksFull.first()
                        .filter { it.deck.mode == PartyPackMode.SO_CLOVER }
                    val pack = packs.find { it.deck.id == selectedPackId } ?: packs.firstOrNull()
                    hostSoClover = SoCloverRules.createRound(
                        groupName = "Room ${snap.roomCode}",
                        players = entities,
                        writerIndex = 0,
                        roundNumber = 1,
                        totalScore = 0,
                        wordPool = pack?.items?.map { it.primaryText }.orEmpty()
                    ).copy(phase = SoCloverPhase.ENTER_CLUES)
                }

                MainGameMode.TRUTH_OR_DARE -> {
                    val decks = localRepo.decksFull.first()
                    val allCards = decks.filter { selectedDeckIds.isEmpty() || it.deck.id in selectedDeckIds }
                        .flatMap { it.cards }.ifEmpty { decks.flatMap { it.cards } }
                    hostTod = TodSessionState(
                        groupName = "Room ${snap.roomCode}",
                        players = entities,
                        currentPlayerIndex = 0,
                        consecutiveDaresByPlayer = entities.associate { it.id to 0 },
                        timesAskedLiveByPlayer = entities.associate { it.id to 0 },
                        truthPool = allCards.filter { it.type == CardType.TRUTH }.shuffled(),
                        darePool = allCards.filter { it.type == CardType.DARE }.shuffled(),
                        phase = TodPhase.CHOICE
                    )
                }

                MainGameMode.WAVELENGTH -> {
                    val pairs = localRepo.spectrumPairs.first()
                    val active = pairs.filter { it.isSelected }.ifEmpty { pairs }.shuffled()
                    hostWave = WavelengthSessionState(
                        groupName = "Room ${snap.roomCode}",
                        players = entities,
                        psychicIndex = 0,
                        pairs = active,
                        hasSpunTarget = false,
                        targetAngle = 90f,
                        phase = WavePhase.PSYCHIC_PEEK,
                        isCoop = effectiveVariant == "wave_quick_coop"
                    )
                }

                MainGameMode.MONIKERS -> {
                    val decks = localRepo.monikersDecksFull.first()
                    val targetSize = if (effectiveVariant == "monikers_quick_party") 20 else 24
                    val cards = decks.flatMap { it.cards }.shuffled().take(targetSize)
                    val teamA = entities.filterIndexed { i, _ -> i % 2 == 0 }
                    val teamB = entities.filterIndexed { i, _ -> i % 2 != 0 }.ifEmpty { listOf(entities.last()) }
                    hostMonikers = MonikersSessionState(
                        groupName = "Room ${snap.roomCode}",
                        playStyle = MonikersPlayStyle.TEAMS,
                        teamAPlayers = teamA,
                        teamBPlayers = teamB,
                        allPlayers = entities,
                        curatedCards = cards,
                        roundPile = cards,
                        phase = MonikersPhase.READY_TURN
                    )
                }

                MainGameMode.DEEP_TALKS -> {
                    val allPacks = localRepo.partyPackDecksFull.first()
                        .filter { it.deck.mode == PartyPackMode.DEEP_TALKS }
                    val filteredPacks = when (effectiveVariant) {
                        "deep_taglish" -> allPacks.filter { it.deck.id == "starter_pack_deep_talks_3" }.ifEmpty { allPacks }
                        else -> allPacks
                    }
                    val items = filteredPacks.flatMap { it.items }
                    val cats = filteredPacks.flatMap { it.categories }.associate { it.id to it.name }
                    val playMode = if (effectiveVariant == "deep_level_1_3") DeepTalksPlayMode.SINGLE_LEVEL else DeepTalksPlayMode.STEP_UP
                    hostDeepTalks = DeepTalksRules.createSession(
                        groupName = "Room ${snap.roomCode}",
                        players = entities,
                        startingPlayerId = entities.first().id,
                        playMode = playMode,
                        startLevel = DeepTalksLevel.LEVEL_1,
                        includeWildcards = true,
                        items = items,
                        categoryNamesById = cats
                    )
                }

                MainGameMode.HUGOT -> {
                    val packs = localRepo.partyPackDecksFull.first()
                        .filter { it.deck.mode == PartyPackMode.HUGOT }
                    val pack = when {
                        selectedPackId != null -> packs.find { it.deck.id == selectedPackId }
                        effectiveVariant == "hugot_english_deck" -> packs.find { it.deck.id == "starter_pack_hugot_2" }
                        effectiveVariant == "hugot_taglish_deck" -> packs.find { it.deck.id == "starter_pack_hugot_1" }
                        else -> packs.firstOrNull()
                    } ?: packs.firstOrNull()
                    hostHugot = HugotRules.createSession(
                        groupName = "Room ${snap.roomCode}",
                        players = entities,
                        targetScore = 5,
                        pack = pack,
                        singlePhoneMode = false
                    )
                }

                MainGameMode.COMEDY_GOD -> {
                    val packs = localRepo.partyPackDecksFull.first()
                        .filter { it.deck.mode == PartyPackMode.COMEDY_GOD }
                    val pack = packs.find { it.deck.id == selectedPackId } ?: packs.firstOrNull()
                    val quickMode = effectiveVariant == "comedy_quick_prompts"
                    val created = ComedyGodRules.createSession(
                        groupName = "Room ${snap.roomCode}",
                        players = entities,
                        roundsCount = 5,
                        answerSecondsLimit = 60,
                        pack = pack,
                        skipCustomPrompts = quickMode
                    )
                    hostComedyGod = created
                    if (created.phase == ComedyGodPhase.WRITE_ANSWERS) {
                        startHostComedyGodTimer()
                    }
                }

                MainGameMode.MOST_LIKELY_TO -> {
                    val packs = localRepo.partyPackDecksFull.first()
                        .filter { it.deck.mode == PartyPackMode.MOST_LIKELY_TO }
                    val pack = packs.find { it.deck.id == selectedPackId } ?: packs.firstOrNull()
                    hostMostLikely = MostLikelyToRules.createSession(
                        groupName = "Room ${snap.roomCode}",
                        players = entities,
                        roundLimit = 8,
                        consequencesEnabled = true,
                        singlePhoneMode = false,
                        pack = pack
                    )
                }

                MainGameMode.CODENAMES -> {
                    val packs = localRepo.partyPackDecksFull.first()
                        .filter { it.deck.mode == PartyPackMode.CODENAMES }
                    val pack = packs.find { it.deck.id == selectedPackId } ?: packs.firstOrNull()
                    hostCodenames = CodenamesRules.createSession(
                        groupName = "Room ${snap.roomCode}",
                        players = entities,
                        pack = pack
                    )
                }

                MainGameMode.INSIDER -> {
                    val packs = localRepo.partyPackDecksFull.first()
                        .filter { it.deck.mode == PartyPackMode.INSIDER }
                    val pack = packs.find { it.deck.id == selectedPackId } ?: packs.firstOrNull()
                    val variation = if (effectiveVariant == "insider_black") {
                        InsiderVariation.BLACK
                    } else {
                        InsiderVariation.CLASSIC
                    }
                    hostInsider = InsiderRules.createSession(
                        groupName = "Room ${snap.roomCode}",
                        players = entities,
                        variation = variation,
                        quizSecondsTotal = 300,
                        teamBattleRequested = false,
                        singlePhoneMode = false,
                        pack = pack
                    )
                }

                MainGameMode.PARANOIA,
                MainGameMode.CHARADES,
                MainGameMode.COLOR_HUNT,
                MainGameMode.HOLE_IN_THE_WALL,
                MainGameMode.TIK_TIK_BANANA -> Unit
            }

            _snapshot.update { it.copy(status = RoomConnectionStatus.PLAYING) }
            publishCurrentHostProjection("PLAYING")
        }
    }

    fun dispatchAction(actionType: String, payload: Map<String, Any?> = emptyMap()) {
        val snap = _snapshot.value
        val envelope = PlayerActionEnvelope(
            senderUid = snap.myPlayerId,
            senderName = snap.myDisplayName.ifBlank { "Player" },
            actionType = actionType,
            payload = payload + ("senderName" to snap.myDisplayName.ifBlank { "Player" })
        )
        if (snap.isHost) {
            handleHostAction(envelope)
        } else {
            when (snap.playStyle) {
                PlayStyle.LOCAL_HOTSPOT -> {
                    hotspotManager.sendClientAction(envelope)
                }
                PlayStyle.ONLINE_ROOM -> {
                    if (snap.roomCode.length == 4 && snap.hostUid.isNotBlank()) {
                        viewModelScope.launch {
                            firestoreRepo.sendClientAction(
                                roomCode = snap.roomCode,
                                hostUid = snap.hostUid,
                                actionType = actionType,
                                payload = envelope.payload
                            )
                        }
                    }
                }
                PlayStyle.SINGLE_PHONE -> Unit
            }
        }
    }

    private fun handleHostAction(action: PlayerActionEnvelope) {
        val snap = _snapshot.value
        if (!snap.isHost) return
        val senderId = action.senderUid
        val p = action.payload

        when (snap.mode) {
            MainGameMode.JUST_ONE -> {
                val s = hostJustOne ?: return
                hostJustOne = when (action.actionType) {
                    "JO_PICK_NUMBER" -> {
                        val num = ((p["number"] as? Number)?.toInt() ?: 1).coerceIn(1, 5)
                        val word = s.currentCard?.wordAt(num) ?: s.revealedWord
                        s.copy(selectedWordNumber = num, revealedWord = word, phase = JustOnePhase.WORD_REVEAL)
                    }
                    "JO_PROCEED_WORD" -> s.copy(phase = JustOnePhase.CLUE_ENTRY)
                    "JO_SUBMIT_CLUE" -> {
                        val clean = JustOneRules.sanitizeSingleClue(p["clue"] as? String ?: "")
                        if (clean.isBlank()) s else {
                            val senderPlayer = s.players.find { it.id == senderId }
                            val updated = s.clues.filter { it.playerId != senderId } + JustOneClue(
                                playerId = senderId,
                                playerName = senderPlayer?.name ?: action.senderName,
                                photoDataUrl = "",
                                clueText = clean
                            )
                            val allSubmitted = s.clueGivers.all { cg -> updated.any { it.playerId == cg.id } }
                            s.copy(
                                clues = updated,
                                phase = if (allSubmitted) JustOnePhase.REVIEW_CLUES else JustOnePhase.CLUE_ENTRY
                            )
                        }
                    }
                    "JO_FORCE_REVIEW" -> s.copy(phase = JustOnePhase.REVIEW_CLUES)
                    "JO_TOGGLE_CANCEL" -> {
                        val targetId = p["playerId"] as? String ?: ""
                        s.copy(clues = s.clues.map { if (it.playerId == targetId) it.copy(isCanceled = !it.isCanceled) else it })
                    }
                    "JO_SEND_TO_GUESSER" -> s.copy(phase = JustOnePhase.GUESSER_INPUT)
                    "JO_RESOLVE_GUESS" -> {
                        val guess = (p["guess"] as? String ?: "").trim()
                        val correct = (p["correct"] as? Boolean) ?: JustOneRules.isExactMatch(guess, s.revealedWord)
                        s.copy(
                            guesserGuess = guess,
                            lastGuessCorrect = correct,
                            score = if (correct) s.score + 1 else s.score,
                            roundsPlayed = s.roundsPlayed + 1,
                            phase = JustOnePhase.ROUND_RESULT
                        )
                    }
                    "JO_NEXT_ROUND" -> {
                        val nextGuesserIdx = (s.guesserIndex + 1) % s.players.size.coerceAtLeast(1)
                        val nextCardIdx = (s.cardIndex + 1) % s.cardPool.size.coerceAtLeast(1)
                        val guesser = s.players[nextGuesserIdx]
                        s.copy(
                            guesserIndex = nextGuesserIdx,
                            cardIndex = nextCardIdx,
                            selectedWordNumber = null,
                            revealedWord = "",
                            clueGivers = s.players.filter { it.id != guesser.id },
                            clues = emptyList(),
                            guesserGuess = "",
                            lastGuessCorrect = null,
                            roundNumber = s.roundNumber + 1,
                            phase = JustOnePhase.HIDE_AND_DRAW
                        )
                    }
                    else -> s
                }
            }

            MainGameMode.SECRET_COUNCIL -> {
                val s = hostCouncil ?: return
                hostCouncil = when (action.actionType) {
                    "SC_ACK_ROLE" -> {
                        hostCouncilRoleAcks.add(senderId)
                        if (hostCouncilRoleAcks.size >= s.players.size) {
                            s.copy(phase = SecretCouncilPhase.NOMINATE_CO_CHAIR)
                        } else s
                    }
                    "SC_FORCE_COUNCIL_START" -> s.copy(phase = SecretCouncilPhase.NOMINATE_CO_CHAIR)
                    "SC_NOMINATE" -> {
                        val targetId = p["targetId"] as? String ?: ""
                        if (senderId == s.currentChair?.player?.id || senderId == snap.myPlayerId) {
                            s.copy(
                                nominatedCoChairId = targetId,
                                votesByPlayerId = emptyMap(),
                                phase = SecretCouncilPhase.COLLECT_VOTES
                            )
                        } else s
                    }
                    "SC_VOTE" -> {
                        val approve = p["approve"] as? Boolean ?: true
                        val updatedVotes = s.votesByPlayerId + (senderId to approve)
                        val allVoted = s.activePlayers.all { it.player.id in updatedVotes }
                        if (allVoted) {
                            val yesCount = updatedVotes.values.count { it }
                            val passed = yesCount > s.activePlayers.size / 2
                            s.copy(
                                votesByPlayerId = updatedVotes,
                                lastVotePassed = passed,
                                phase = SecretCouncilPhase.VOTE_RESULT
                            )
                        } else {
                            s.copy(votesByPlayerId = updatedVotes)
                        }
                    }
                    "SC_PROCEED_VOTE_RESULT" -> {
                        val next = SecretCouncilRules.resolveVoteResult(s)
                        if (next.phase == SecretCouncilPhase.CHAIR_DISCARD_PASS) {
                            next.copy(phase = SecretCouncilPhase.CHAIR_DISCARD_PICK)
                        } else next
                    }
                    "SC_CHAIR_DISCARD" -> {
                        val idx = (p["index"] as? Number)?.toInt() ?: 0
                        val next = SecretCouncilRules.chairDiscard(s, idx)
                        if (next.phase == SecretCouncilPhase.CO_CHAIR_ENACT_PASS) {
                            next.copy(phase = SecretCouncilPhase.CO_CHAIR_ENACT_PICK)
                        } else next
                    }
                    "SC_CO_CHAIR_ENACT" -> {
                        val idx = (p["index"] as? Number)?.toInt() ?: 0
                        SecretCouncilRules.coChairEnact(s, idx)
                    }
                    "SC_PROPOSE_VETO" -> SecretCouncilRules.proposeVeto(s)
                    "SC_RESOLVE_VETO" -> {
                        val approved = p["approved"] as? Boolean ?: false
                        SecretCouncilRules.resolveVeto(s, approved)
                    }
                    "SC_PROCEED_ENACTED" -> {
                        if (s.activePower != ExecutivePower.NONE) {
                            s.copy(phase = SecretCouncilPhase.EXECUTIVE_POWER)
                        } else {
                            SecretCouncilRules.advanceChair(s)
                        }
                    }
                    "SC_EXEC_POWER_TARGET" -> {
                        val targetId = p["targetId"] as? String ?: ""
                        SecretCouncilRules.applyExecutivePowerTarget(s, targetId)
                    }
                    "SC_FINISH_POWER" -> SecretCouncilRules.advanceChair(s)
                    else -> s
                }
            }

            MainGameMode.MYSTERY_HEIST -> {
                val s = hostHeist ?: return
                hostHeist = when (action.actionType) {
                    "MH_THIEF_PICK" -> {
                        val clue = p["clue"] as? String ?: ""
                        val method = p["method"] as? String ?: ""
                        if (clue.isNotBlank() && method.isNotBlank()) {
                            hostHeistNightAcks.add(senderId)
                            val updated = s.copy(secretClueCard = clue, secretMethodCard = method)
                            if (hostHeistNightAcks.size >= updated.players.size) {
                                updated.copy(phase = MysteryHeistPhase.DETECTIVE_SET_TILES)
                            } else updated
                        } else s
                    }
                    "MH_NIGHT_ACK" -> {
                        hostHeistNightAcks.add(senderId)
                        if (hostHeistNightAcks.size >= s.players.size && s.secretClueCard.isNotBlank()) {
                            s.copy(phase = MysteryHeistPhase.DETECTIVE_SET_TILES)
                        } else s
                    }
                    "MH_FORCE_TILES" -> {
                        if (s.secretClueCard.isNotBlank()) {
                            s.copy(phase = MysteryHeistPhase.DETECTIVE_SET_TILES)
                        } else s
                    }
                    "MH_SET_TILE" -> {
                        val tid = p["tileId"] as? String ?: ""
                        val opt = (p["optionIndex"] as? Number)?.toInt() ?: 0
                        MysteryHeistRules.setTileMarker(s, tid, opt)
                    }
                    "MH_FINISH_TILES" -> s.copy(phase = MysteryHeistPhase.INVESTIGATION_DISCUSSION)
                    "MH_REPLACE_TILE" -> {
                        val tid = p["tileId"] as? String ?: ""
                        val opt = (p["optionIndex"] as? Number)?.toInt() ?: 0
                        MysteryHeistRules.replaceTileWithSpare(s, tid, opt)
                    }
                    "MH_ACCUSE" -> {
                        val suspectId = p["suspectId"] as? String ?: ""
                        val clue = p["clue"] as? String ?: ""
                        val method = p["method"] as? String ?: ""
                        MysteryHeistRules.submitAccusation(s, senderId, suspectId, clue, method)
                    }
                    "MH_WITNESS_STEAL" -> {
                        val guessedId = p["guessedId"] as? String ?: ""
                        MysteryHeistRules.resolveWitnessGuess(s, guessedId)
                    }
                    "MH_NEXT_ROUND" -> MysteryHeistRules.advanceToNextRound(s)
                    else -> s
                }
            }

            MainGameMode.DECRYPTO -> {
                val s = hostDecrypto ?: return
                hostDecrypto = when (action.actionType) {
                    "DC_SUBMIT_CLUES" -> {
                        val clues = listOf(
                            p["clue1"] as? String ?: "",
                            p["clue2"] as? String ?: "",
                            p["clue3"] as? String ?: ""
                        )
                        val next = DecryptoRules.submitClues(s, clues)
                        when (next.phase) {
                            DecryptoPhase.OPPONENT_INTERCEPT_PRIVACY -> next.copy(phase = DecryptoPhase.OPPONENT_INTERCEPT_GUESS)
                            DecryptoPhase.TEAM_DECRYPT_PRIVACY -> next.copy(phase = DecryptoPhase.TEAM_DECRYPT_GUESS)
                            else -> next
                        }
                    }
                    "DC_SUBMIT_INTERCEPT" -> {
                        val guess = (p["digits"] as? List<*>)?.mapNotNull { (it as? Number)?.toInt() } ?: listOf(1, 2, 3)
                        DecryptoRules.submitInterceptGuess(s, guess).copy(phase = DecryptoPhase.TEAM_DECRYPT_GUESS)
                    }
                    "DC_SUBMIT_DECRYPT" -> {
                        val guess = (p["digits"] as? List<*>)?.mapNotNull { (it as? Number)?.toInt() } ?: listOf(1, 2, 3)
                        DecryptoRules.submitDecryptAndResolve(s, guess)
                    }
                    "DC_NEXT_TURN" -> DecryptoRules.advanceNextTurn(s).copy(phase = DecryptoPhase.ENCRYPTOR_WRITE_CLUES)
                    else -> s
                }
            }

            MainGameMode.TELESTRATIONS -> {
                val s = hostTelestrations ?: return
                hostTelestrations = when (action.actionType) {
                    "TL_SUBMIT_DRAWING", "TL_SUBMIT_GUESS" -> {
                        val n = s.players.size.coerceAtLeast(1)
                        val playerIdx = s.players.indexOfFirst { it.id == senderId }
                        if (playerIdx < 0) s else {
                            val roundIdx = s.currentRoundIndex
                            val chainIdx = if (s.singleChainMode) 0 else ((playerIdx - roundIdx) % n + n) % n
                            val chain = s.chains.getOrNull(chainIdx) ?: return
                            val author = s.players[playerIdx]
                            val newStep = if (action.actionType == "TL_SUBMIT_DRAWING") {
                                val strokes = MultiPhoneProjectionEngine.decodeStrokes(p["strokes"])
                                val promptLabel = chain.steps.lastOrNull()?.guessText ?: chain.secretPrompt
                                TelestrationStep(roundIdx, TelestrationStepType.DRAW, author, promptLabel, strokes = strokes)
                            } else {
                                val cleanGuess = (p["guess"] as? String ?: "").trim().ifBlank { "?" }
                                TelestrationStep(roundIdx, TelestrationStepType.GUESS, author, "Guess", guessText = cleanGuess)
                            }
                            val updatedChains = s.chains.toMutableList().apply {
                                val filtered = chain.steps.filter { it.stepIndex != roundIdx }
                                this[chainIdx] = chain.copy(steps = filtered + newStep)
                            }
                            hostTelestrationsSubmitted.add(senderId)
                            if (hostTelestrationsSubmitted.size >= s.players.size) {
                                hostTelestrationsSubmitted.clear()
                                val nextRound = roundIdx + 1
                                if (nextRound < s.stepsPerChain) {
                                    val nextPhase = if (nextRound % 2 == 0) TelestrationPhase.DRAWING else TelestrationPhase.GUESSING
                                    s.copy(
                                        chains = updatedChains,
                                        currentRoundIndex = nextRound,
                                        phase = nextPhase
                                    )
                                } else {
                                    s.copy(
                                        chains = updatedChains,
                                        phase = TelestrationPhase.REVEAL_CHAINS,
                                        revealChainIndex = 0,
                                        revealStepLimit = 0
                                    )
                                }
                            } else {
                                s.copy(chains = updatedChains)
                            }
                        }
                    }
                    "TL_ADVANCE_REVEAL" -> TelestrationsRules.advanceReveal(s)
                    else -> s
                }
            }

            MainGameMode.SO_CLOVER -> {
                val s = hostSoClover ?: return
                hostSoClover = when (action.actionType) {
                    "CL_SUBMIT_CLUES" -> {
                        val clues = listOf(
                            p["c0"] as? String ?: "",
                            p["c1"] as? String ?: "",
                            p["c2"] as? String ?: "",
                            p["c3"] as? String ?: ""
                        )
                        SoCloverRules.submitClues(s, clues)
                    }
                    "CL_PLACE_CARD" -> {
                        val slotIdx = (p["slotIndex"] as? Number)?.toInt() ?: 0
                        val cardId = p["cardId"] as? String
                        if (cardId.isNullOrBlank()) s
                        else {
                            val selected = s.copy(selectedTrayCardId = cardId)
                            SoCloverRules.placeSelectedCardAtSlot(selected, slotIdx)
                        }
                    }
                    "CL_ROTATE_SLOT" -> {
                        val slotIdx = (p["slotIndex"] as? Number)?.toInt() ?: 0
                        SoCloverRules.rotateSlotCard(s, slotIdx)
                    }
                    "CL_CHECK_SOLUTION" -> SoCloverRules.checkSolution(s)
                    "CL_NEXT_ROUND" -> {
                        SoCloverRules.createRound(
                            groupName = s.groupName,
                            players = s.players,
                            writerIndex = s.activeWriterIndex + 1,
                            roundNumber = s.roundNumber + 1,
                            totalScore = s.totalScore,
                            wordPool = emptyList()
                        ).copy(phase = SoCloverPhase.ENTER_CLUES)
                    }
                    else -> s
                }
            }

            MainGameMode.TRUTH_OR_DARE -> {
                val s = hostTod ?: return
                hostTod = when (action.actionType) {
                    "TOD_PICK_TRUTH" -> {
                        val player = s.currentPlayer ?: return
                        if (s.truthPool.isEmpty()) s else {
                            val idx = s.truthIndex % s.truthPool.size
                            val card = s.truthPool[idx]
                            val streaks = s.consecutiveDaresByPlayer + (player.id to 0)
                            s.copy(
                                phase = TodPhase.REVEAL,
                                consecutiveDaresByPlayer = streaks,
                                truthIndex = (s.truthIndex + 1) % s.truthPool.size,
                                activeCardType = CardType.TRUTH,
                                activePrompt = card.text,
                                activeFollowUp = card.secondaryText,
                                followUpRevealed = false
                            )
                        }
                    }
                    "TOD_PICK_DARE" -> {
                        val player = s.currentPlayer ?: return
                        val streak = s.consecutiveDaresByPlayer[player.id] ?: 0
                        if (streak >= 1) {
                            val others = s.players.filter { it.id != player.id }
                            val chosen = others.randomOrNull()
                            s.copy(
                                phase = TodPhase.CONSEQUENCE,
                                consequenceSpinning = false,
                                consequenceQuestioner = chosen,
                                spinningDisplayPlayer = chosen,
                                consecutiveDaresByPlayer = s.consecutiveDaresByPlayer + (player.id to 0)
                            )
                        } else if (s.darePool.isEmpty()) s else {
                            val idx = s.dareIndex % s.darePool.size
                            val card = s.darePool[idx]
                            s.copy(
                                phase = TodPhase.REVEAL,
                                consecutiveDaresByPlayer = s.consecutiveDaresByPlayer + (player.id to streak + 1),
                                dareIndex = (s.dareIndex + 1) % s.darePool.size,
                                activeCardType = CardType.DARE,
                                activePrompt = card.text,
                                activeFollowUp = card.secondaryText,
                                followUpRevealed = false
                            )
                        }
                    }
                    "TOD_TOGGLE_FOLLOWUP" -> s.copy(followUpRevealed = !s.followUpRevealed)
                    "TOD_NEXT_TURN" -> {
                        val nextIdx = (s.currentPlayerIndex + 1) % s.players.size.coerceAtLeast(1)
                        s.copy(
                            phase = TodPhase.CHOICE,
                            currentPlayerIndex = nextIdx,
                            turnNumber = s.turnNumber + 1,
                            consequenceQuestioner = null
                        )
                    }
                    else -> s
                }
            }

            MainGameMode.WAVELENGTH -> {
                val s = hostWave ?: return
                hostWave = when (action.actionType) {
                    "WV_SET_TARGET" -> {
                        if (s.phase == WavePhase.PSYCHIC_PEEK && !s.targetPeekOpen) {
                            val angle = ((p["angle"] as? Number)?.toFloat() ?: 90f).coerceIn(0f, 180f)
                            s.copy(targetAngle = angle, hasSpunTarget = true)
                        } else s
                    }
                    "WV_OPEN_SHUTTER" -> {
                        if (s.phase == WavePhase.PSYCHIC_PEEK && s.hasSpunTarget) {
                            s.copy(targetPeekOpen = true)
                        } else s
                    }
                    "WV_START_GUESS" -> s.copy(
                        targetPeekOpen = false,
                        phase = WavePhase.GROUP_GUESS,
                        guessAngle = 90f
                    )
                    "WV_UPDATE_ANGLE" -> {
                        val angle = ((p["angle"] as? Number)?.toFloat() ?: 90f).coerceIn(0f, 180f)
                        s.copy(guessAngle = angle)
                    }
                    "WV_REVEAL" -> {
                        val diff = abs(s.guessAngle - s.targetAngle)
                        val pts = when {
                            diff <= 5.5f -> 4
                            diff <= 13.5f -> 3
                            diff <= 22.5f -> 2
                            else -> 0
                        }
                        s.copy(phase = WavePhase.REVEAL_SCORE, lastPoints = pts, totalScore = s.totalScore + pts)
                    }
                    "WV_NEXT_ROUND" -> {
                        val nextIdx = (s.currentIndex + 1) % s.pairs.size.coerceAtLeast(1)
                        val nextPool = if (nextIdx == 0 && s.pairs.size > 1) s.pairs.shuffled() else s.pairs
                        val nextPsychic = (s.psychicIndex + 1) % s.players.size.coerceAtLeast(1)
                        s.copy(
                            pairs = nextPool,
                            currentIndex = nextIdx,
                            psychicIndex = nextPsychic,
                            roundNumber = s.roundNumber + 1,
                            phase = WavePhase.PSYCHIC_PEEK,
                            targetPeekOpen = false,
                            hasSpunTarget = false,
                            targetAngle = 90f,
                            guessAngle = 90f,
                            lastPoints = 0
                        )
                    }
                    else -> s
                }
            }

            MainGameMode.MONIKERS -> {
                val s = hostMonikers ?: return
                hostMonikers = when (action.actionType) {
                    "MK_START_TURN" -> {
                        startHostMonikersTimer()
                        s.copy(phase = MonikersPhase.ACTIVE_TURN, secondsRemaining = s.timerSeconds)
                    }
                    "MK_GOT_IT" -> {
                        val remaining = MonikersRules.markCardGotIt(s.roundPile)
                        val isA = s.activeTeam == MonikersTeam.TEAM_A
                        val updated = s.copy(
                            roundPile = remaining,
                            teamAScore = if (isA) s.teamAScore + 1 else s.teamAScore,
                            teamBScore = if (!isA) s.teamBScore + 1 else s.teamBScore
                        )
                        if (remaining.isEmpty()) {
                            monikersTimerJob?.cancel()
                            val nextR = MonikersRules.nextRound(updated.round)
                            updated.copy(
                                phase = if (nextR == null) MonikersPhase.GAME_OVER else MonikersPhase.ROUND_COMPLETE
                            )
                        } else updated
                    }
                    "MK_PASS" -> s.copy(roundPile = MonikersRules.passCardToBottom(s.roundPile))
                    "MK_NEXT_TEAM" -> {
                        val nextTeam = if (s.activeTeam == MonikersTeam.TEAM_A) MonikersTeam.TEAM_B else MonikersTeam.TEAM_A
                        s.copy(
                            activeTeam = nextTeam,
                            teamAClueIndex = if (s.activeTeam == MonikersTeam.TEAM_A) s.teamAClueIndex + 1 else s.teamAClueIndex,
                            teamBClueIndex = if (s.activeTeam == MonikersTeam.TEAM_B) s.teamBClueIndex + 1 else s.teamBClueIndex,
                            phase = MonikersPhase.READY_TURN,
                            secondsRemaining = s.timerSeconds
                        )
                    }
                    "MK_NEXT_ROUND" -> {
                        val nextRound = MonikersRules.nextRound(s.round)
                        if (nextRound == null) s.copy(phase = MonikersPhase.GAME_OVER)
                        else s.copy(
                            round = nextRound,
                            roundPile = s.curatedCards.shuffled(),
                            phase = MonikersPhase.READY_TURN,
                            secondsRemaining = s.timerSeconds
                        )
                    }
                    else -> s
                }
            }

            MainGameMode.DEEP_TALKS -> {
                val s = hostDeepTalks ?: return
                hostDeepTalks = when (action.actionType) {
                    "DT_NEXT_CARD" -> DeepTalksRules.drawNextCard(s, skipped = (p["skipped"] as? Boolean) ?: false)
                    "DT_LEVEL_UP" -> DeepTalksRules.levelUp(s)
                    "DT_TOGGLE_FOLLOWUP" -> s.copy(followUpRevealed = !s.followUpRevealed)
                    else -> s
                }
            }

            MainGameMode.HUGOT -> {
                val s = hostHugot ?: return
                hostHugot = when (action.actionType) {
                    "HG_SWAP_CARD" -> {
                        val idx = (p["index"] as? Number)?.toInt() ?: 0
                        HugotRules.swapCardInHand(s, senderId, idx)
                    }
                    "HG_PICK_WORD" -> {
                        val word = p["word"] as? String ?: ""
                        HugotRules.pickWord(s, senderId, word, singlePhoneMode = false)
                    }
                    "HG_FORCE_DELIVER" -> s.copy(phase = HugotPhase.REVEAL_AND_DELIVER)
                    "HG_AWARD_WINNER" -> {
                        val winnerId = p["winnerId"] as? String ?: ""
                        HugotRules.awardWinner(s, winnerId)
                    }
                    "HG_NEXT_ROUND" -> HugotRules.nextRound(s, singlePhoneMode = false)
                    else -> s
                }
            }

            MainGameMode.COMEDY_GOD -> {
                val s = hostComedyGod ?: return
                hostComedyGod = when (action.actionType) {
                    "CG_SUBMIT_PROMPTS" -> {
                        val prompts = listOf(p["p1"] as? String ?: "", p["p2"] as? String ?: "")
                        ComedyGodRules.submitPlayerPrompts(s, senderId, prompts)
                    }
                    "CG_START_MATCH" -> {
                        val built = ComedyGodRules.buildShuffledMatch(s)
                        startHostComedyGodTimer()
                        built
                    }
                    "CG_SUBMIT_ANSWER" -> {
                        val ans = p["answer"] as? String ?: ""
                        val next = ComedyGodRules.submitAnswer(s, senderId, ans)
                        if (next.phase == ComedyGodPhase.READ_SWAPPED) comedyGodTimerJob?.cancel()
                        next
                    }
                    "CG_PROCEED_TO_VOTE" -> s.copy(phase = ComedyGodPhase.SECRET_VOTE)
                    "CG_CAST_VOTE" -> {
                        val authorId = p["authorId"] as? String ?: ""
                        ComedyGodRules.castVote(s, senderId, authorId)
                    }
                    "CG_FORCE_RESOLVE_VOTES" -> ComedyGodRules.resolveVotes(s)
                    "CG_NEXT_ROUND" -> {
                        val next = ComedyGodRules.nextRound(s)
                        if (next.phase == ComedyGodPhase.WRITE_ANSWERS) startHostComedyGodTimer()
                        next
                    }
                    else -> s
                }
            }

            MainGameMode.MOST_LIKELY_TO -> {
                val s = hostMostLikely ?: return
                hostMostLikely = when (action.actionType) {
                    "ML_CAST_VOTE" -> {
                        val targetId = p["targetId"] as? String ?: ""
                        MostLikelyToRules.castVote(s, senderId, targetId, singlePhoneMode = false)
                    }
                    "ML_FORCE_TALLY" -> MostLikelyToRules.finalizeTally(s)
                    "ML_RUNOFF" -> MostLikelyToRules.startRunoff(s, singlePhoneMode = false)
                    "ML_SHOW_CONSEQUENCE" -> MostLikelyToRules.showConsequence(s)
                    "ML_NEXT_ROUND" -> MostLikelyToRules.nextRound(s, singlePhoneMode = false)
                    else -> s
                }
            }

            MainGameMode.CODENAMES -> {
                val s = hostCodenames ?: return
                hostCodenames = when (action.actionType) {
                    "CN_ASSIGN_ROLE" -> {
                        val targetId = (p["playerId"] as? String).orEmpty().ifBlank { senderId }
                        val teamName = p["team"] as? String ?: "RED"
                        val asSpy = p["asSpymaster"] as? Boolean ?: false
                        val team = if (teamName == "BLUE") CodenamesTeam.BLUE else CodenamesTeam.RED
                        CodenamesRules.assignRole(s, targetId, team, asSpy)
                    }
                    "CN_START_BOARD" -> {
                        if (s.redSpymasterId != null && s.blueSpymasterId != null) {
                            s.copy(phase = CodenamesPhase.GIVE_CLUE)
                        } else s
                    }
                    "CN_SUBMIT_CLUE" -> {
                        val word = p["clueWord"] as? String ?: ""
                        val num = (p["clueNumber"] as? Number)?.toInt() ?: 1
                        CodenamesRules.submitClue(s, word, num)
                    }
                    "CN_REVEAL_TILE" -> {
                        val idx = (p["index"] as? Number)?.toInt() ?: -1
                        CodenamesRules.revealTile(s, idx)
                    }
                    "CN_END_TURN" -> CodenamesRules.endTurn(s)
                    else -> s
                }
            }

            MainGameMode.INSIDER -> {
                val s = hostInsider ?: return
                hostInsider = when (action.actionType) {
                    "IN_START_QUIZ" -> {
                        startHostInsiderTimer()
                        s.copy(phase = InsiderPhase.QUIZ_ACTIVE)
                    }
                    "IN_COUNTER" -> {
                        val kind = p["kind"] as? String ?: "YES"
                        when (kind) {
                            "YES" -> s.copy(yesCount = s.yesCount + 1)
                            "NO" -> s.copy(noCount = s.noCount + 1)
                            else -> s.copy(dontKnowCount = s.dontKnowCount + 1)
                        }
                    }
                    "IN_WORD_GUESSED" -> {
                        val guesserId = p["guesserId"] as? String ?: s.players.firstOrNull()?.id.orEmpty()
                        InsiderRules.markWordGuessed(s, guesserId, singlePhoneMode = false)
                    }
                    "IN_VOTE_1" -> {
                        val isInsider = p["isGuesserInsider"] as? Boolean ?: false
                        val next = InsiderRules.submitVote1(s, senderId, isInsider, singlePhoneMode = false)
                        if (next.phase == InsiderPhase.ROUND_RESULT) insiderMpTimerJob?.cancel()
                        next
                    }
                    "IN_VOTE_2" -> {
                        val suspectId = p["suspectId"] as? String ?: ""
                        val next = InsiderRules.submitVote2(s, senderId, suspectId, singlePhoneMode = false)
                        if (next.phase == InsiderPhase.ROUND_RESULT) insiderMpTimerJob?.cancel()
                        next
                    }
                    "IN_TIE_BREAK" -> {
                        val suspectId = p["suspectId"] as? String ?: ""
                        insiderMpTimerJob?.cancel()
                        InsiderRules.resolveTieBreak(s, suspectId)
                    }
                    else -> s
                }
            }

            MainGameMode.PARANOIA,
            MainGameMode.CHARADES,
            MainGameMode.COLOR_HUNT,
            MainGameMode.HOLE_IN_THE_WALL,
            MainGameMode.TIK_TIK_BANANA -> Unit
        }

        publishCurrentHostProjection("PLAYING")
    }

    private fun startHostMonikersTimer() {
        monikersTimerJob?.cancel()
        monikersTimerJob = viewModelScope.launch {
            while (true) {
                delay(1000L)
                val cur = hostMonikers ?: break
                if (cur.phase != MonikersPhase.ACTIVE_TURN) break
                val nextSec = cur.secondsRemaining - 1
                hostMonikers = if (nextSec <= 0) {
                    cur.copy(secondsRemaining = 0, phase = MonikersPhase.TIMES_UP_LOCK)
                } else {
                    cur.copy(secondsRemaining = nextSec)
                }
                publishCurrentHostProjection("PLAYING")
                if (nextSec <= 0) break
            }
        }
    }

    private fun startHostComedyGodTimer() {
        comedyGodTimerJob?.cancel()
        comedyGodTimerJob = viewModelScope.launch {
            while (true) {
                delay(1000L)
                val cur = hostComedyGod ?: break
                if (cur.phase != ComedyGodPhase.WRITE_ANSWERS) break
                val nextSec = cur.secondsRemaining - 1
                hostComedyGod = if (nextSec <= 0) {
                    ComedyGodRules.finalizeAnswersPhase(cur.copy(secondsRemaining = 0))
                } else {
                    cur.copy(secondsRemaining = nextSec)
                }
                publishCurrentHostProjection("PLAYING")
                if (nextSec <= 0) break
            }
        }
    }

    private fun startHostInsiderTimer() {
        insiderMpTimerJob?.cancel()
        insiderMpTimerJob = viewModelScope.launch {
            while (true) {
                delay(1000L)
                val cur = hostInsider ?: break
                when (cur.phase) {
                    InsiderPhase.QUIZ_ACTIVE -> {
                        val next = cur.quizSecondsRemaining - 1
                        hostInsider = if (next <= 0) InsiderRules.markTimedOut(cur) else cur.copy(quizSecondsRemaining = next)
                        publishCurrentHostProjection("PLAYING")
                        if (next <= 0) break
                    }
                    InsiderPhase.DEDUCTION_VOTE_1,
                    InsiderPhase.DEDUCTION_VOTE_2 -> {
                        if (cur.deductionSecondsRemaining > 0) {
                            hostInsider = cur.copy(deductionSecondsRemaining = cur.deductionSecondsRemaining - 1)
                            publishCurrentHostProjection("PLAYING")
                        }
                    }
                    InsiderPhase.ROUND_RESULT -> break
                    else -> Unit
                }
            }
        }
    }

    private fun publishCurrentHostProjection(status: String) {
        val snap = _snapshot.value
        val uids = snap.roster.map { it.uid }.ifEmpty { listOf(snap.myPlayerId) }
        val bundle: MultiPhoneProjectionBundle = when (snap.mode) {
            MainGameMode.JUST_ONE -> hostJustOne?.let {
                MultiPhoneProjectionEngine.projectJustOne(it, uids)
            }
            MainGameMode.SECRET_COUNCIL -> hostCouncil?.let {
                MultiPhoneProjectionEngine.projectSecretCouncil(it, uids, hostCouncilRoleAcks)
            }
            MainGameMode.MYSTERY_HEIST -> hostHeist?.let {
                MultiPhoneProjectionEngine.projectMysteryHeist(it, uids, hostHeistNightAcks)
            }
            MainGameMode.DECRYPTO -> hostDecrypto?.let {
                MultiPhoneProjectionEngine.projectDecrypto(it, uids)
            }
            MainGameMode.TELESTRATIONS -> hostTelestrations?.let {
                MultiPhoneProjectionEngine.projectTelestrations(it, uids, hostTelestrationsSubmitted)
            }
            MainGameMode.SO_CLOVER -> hostSoClover?.let {
                MultiPhoneProjectionEngine.projectSoClover(it, uids)
            }
            MainGameMode.TRUTH_OR_DARE -> hostTod?.let {
                MultiPhoneProjectionEngine.projectTruthOrDare(it, uids)
            }
            MainGameMode.WAVELENGTH -> hostWave?.let {
                MultiPhoneProjectionEngine.projectWavelength(it, uids)
            }
            MainGameMode.MONIKERS -> hostMonikers?.let {
                MultiPhoneProjectionEngine.projectMonikers(it, uids)
            }
            MainGameMode.DEEP_TALKS -> hostDeepTalks?.let {
                MultiPhoneProjectionEngine.projectDeepTalks(it, uids)
            }
            MainGameMode.HUGOT -> hostHugot?.let {
                MultiPhoneProjectionEngine.projectHugot(it, uids)
            }
            MainGameMode.COMEDY_GOD -> hostComedyGod?.let {
                MultiPhoneProjectionEngine.projectComedyGod(it, uids)
            }
            MainGameMode.MOST_LIKELY_TO -> hostMostLikely?.let {
                MultiPhoneProjectionEngine.projectMostLikelyTo(it, uids)
            }
            MainGameMode.CODENAMES -> hostCodenames?.let {
                MultiPhoneProjectionEngine.projectCodenames(it, uids)
            }
            MainGameMode.INSIDER -> hostInsider?.let {
                MultiPhoneProjectionEngine.projectInsider(it, uids)
            }
            MainGameMode.PARANOIA,
            MainGameMode.CHARADES,
            MainGameMode.COLOR_HUNT,
            MainGameMode.HOLE_IN_THE_WALL,
            MainGameMode.TIK_TIK_BANANA -> null
        } ?: MultiPhoneProjectionBundle(emptyMap(), emptyMap())

        val nextSeq = ++stateSequence
        val myPrivate = bundle.privateByUid[snap.myPlayerId].orEmpty()
        _snapshot.update {
            it.copy(
                stateSeq = nextSeq,
                publicData = bundle.publicState,
                privateData = myPrivate
            )
        }

        when (snap.playStyle) {
            PlayStyle.LOCAL_HOTSPOT -> {
                hotspotManager.broadcastHostState(
                    stateSeq = nextSeq,
                    status = status,
                    mode = snap.mode,
                    roomCode = snap.roomCode,
                    hostName = snap.myDisplayName.ifBlank { "Host" },
                    roster = snap.roster,
                    publicData = bundle.publicState,
                    privateViewsByUid = bundle.privateByUid
                )
            }
            PlayStyle.ONLINE_ROOM -> {
                viewModelScope.launch {
                    hostPublishMutex.withLock {
                        firestoreRepo.publishHostState(
                            roomCode = snap.roomCode,
                            mode = snap.mode,
                            status = status,
                            roster = snap.roster,
                            memberUids = snap.roster.map { it.uid },
                            stateSeq = nextSeq,
                            publicState = bundle.publicState,
                            privateViewsByUid = bundle.privateByUid,
                            createdPrivateViewUids = createdPrivateViewUids
                        )
                    }
                }
            }
            PlayStyle.SINGLE_PHONE -> Unit
        }
    }
}
