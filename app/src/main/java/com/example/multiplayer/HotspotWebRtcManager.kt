package com.example.multiplayer

import android.content.Context
import android.util.Log
import com.example.viewmodel.MainGameMode
import kotlinx.coroutines.CompletableDeferred
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.Job
import kotlinx.coroutines.SupervisorJob
import kotlinx.coroutines.channels.BufferOverflow
import kotlinx.coroutines.delay
import kotlinx.coroutines.flow.MutableSharedFlow
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.SharedFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asSharedFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.launch
import kotlinx.coroutines.withTimeoutOrNull
import org.json.JSONArray
import org.json.JSONObject
import org.webrtc.DataChannel
import org.webrtc.IceCandidate
import org.webrtc.MediaConstraints
import org.webrtc.MediaStream
import org.webrtc.PeerConnection
import org.webrtc.PeerConnectionFactory
import org.webrtc.RtpReceiver
import org.webrtc.SdpObserver
import org.webrtc.SessionDescription
import java.nio.ByteBuffer
import java.util.UUID
import java.util.concurrent.ConcurrentHashMap

data class HotspotStateFrame(
    val stateSeq: Long,
    val status: String,
    val mode: MainGameMode,
    val roomCode: String,
    val hostName: String,
    val roster: List<RemotePlayerInfo>,
    val publicData: Map<String, Any?>,
    val privateData: Map<String, Any?>
)

class HotspotWebRtcManager(context: Context) {
    private val appContext = context.applicationContext
    private val scope = CoroutineScope(SupervisorJob() + Dispatchers.IO)

    @Volatile
    private var factory: PeerConnectionFactory? = null

    private data class HostPeerSlot(
        val slotId: String,
        val peerConnection: PeerConnection,
        var dataChannel: DataChannel? = null,
        var remotePlayer: RemotePlayerInfo? = null,
        val gatheredCandidates: MutableList<IceCandidateJson> = mutableListOf(),
        var gatheringComplete: CompletableDeferred<Unit> = CompletableDeferred()
    )

    private val hostSlots = ConcurrentHashMap<String, HostPeerSlot>()
    private var guestPeerConnection: PeerConnection? = null
    private var guestDataChannel: DataChannel? = null
    private val guestCandidates = mutableListOf<IceCandidateJson>()
    private var guestGatheringDone = CompletableDeferred<Unit>()
    private var guestConnectedHostName: String = "Host"
    private var guestRoomCode: String = ""
    private var guestMode: MainGameMode = MainGameMode.JUST_ONE

    private val incomingChunks = ConcurrentHashMap<String, Array<String?>>()

    private val _connectedPeers = MutableStateFlow<List<RemotePlayerInfo>>(emptyList())
    val connectedPeers: StateFlow<List<RemotePlayerInfo>> = _connectedPeers.asStateFlow()

    private val _incomingActions = MutableSharedFlow<PlayerActionEnvelope>(
        replay = 0,
        extraBufferCapacity = 64,
        onBufferOverflow = BufferOverflow.DROP_OLDEST
    )
    val incomingActions: SharedFlow<PlayerActionEnvelope> = _incomingActions.asSharedFlow()

    private val _clientStateFrames = MutableStateFlow<HotspotStateFrame?>(null)
    val clientStateFrames: StateFlow<HotspotStateFrame?> = _clientStateFrames.asStateFlow()

    private val _clientConnected = MutableStateFlow(false)
    val clientConnected: StateFlow<Boolean> = _clientConnected.asStateFlow()

    private var lastHostBroadcastArgs: HostBroadcastCache? = null

    private data class HostBroadcastCache(
        val stateSeq: Long,
        val status: String,
        val mode: MainGameMode,
        val roomCode: String,
        val hostName: String,
        val roster: List<RemotePlayerInfo>,
        val publicData: Map<String, Any?>,
        val privateByUid: Map<String, Map<String, Any?>>
    )

    private fun ensureFactory(): PeerConnectionFactory {
        factory?.let { return it }
        synchronized(this) {
            factory?.let { return it }
            PeerConnectionFactory.initialize(
                PeerConnectionFactory.InitializationOptions.builder(appContext)
                    .setEnableInternalTracer(false)
                    .createInitializationOptions()
            )
            val created = PeerConnectionFactory.builder().createPeerConnectionFactory()
            factory = created
            return created
        }
    }

    suspend fun createHostInviteOffer(
        roomCode: String,
        hostName: String,
        hostId: String,
        mode: MainGameMode
    ): Result<Pair<String, String>> = runCatching {
        val pcFactory = ensureFactory()
        val slotId = UUID.randomUUID().toString().take(8)
        val candidates = mutableListOf<IceCandidateJson>()
        val gatheringDone = CompletableDeferred<Unit>()
        lateinit var slot: HostPeerSlot

        val rtcConfig = PeerConnection.RTCConfiguration(emptyList()).apply {
            sdpSemantics = PeerConnection.SdpSemantics.UNIFIED_PLAN
            iceTransportsType = PeerConnection.IceTransportsType.ALL
        }

        val pc = pcFactory.createPeerConnection(rtcConfig, object : PeerConnection.Observer {
            override fun onSignalingChange(newState: PeerConnection.SignalingState?) {}
            override fun onIceConnectionChange(newState: PeerConnection.IceConnectionState?) {
                if (newState == PeerConnection.IceConnectionState.DISCONNECTED ||
                    newState == PeerConnection.IceConnectionState.FAILED ||
                    newState == PeerConnection.IceConnectionState.CLOSED
                ) {
                    refreshHostRoster()
                }
            }

            override fun onIceConnectionReceivingChange(receiving: Boolean) {}
            override fun onIceGatheringChange(newState: PeerConnection.IceGatheringState?) {
                if (newState == PeerConnection.IceGatheringState.COMPLETE && !gatheringDone.isCompleted) {
                    gatheringDone.complete(Unit)
                }
            }

            override fun onIceCandidate(candidate: IceCandidate?) {
                if (candidate != null && isUsableLocalCandidate(candidate.sdp)) {
                    synchronized(candidates) {
                        if (candidates.size < 6) {
                            candidates.add(
                                IceCandidateJson(
                                    sdpMid = candidate.sdpMid.orEmpty(),
                                    sdpMLineIndex = candidate.sdpMLineIndex,
                                    sdp = candidate.sdp
                                )
                            )
                        }
                    }
                }
            }

            override fun onIceCandidatesRemoved(removed: Array<out IceCandidate>?) {}
            override fun onAddStream(stream: MediaStream?) {}
            override fun onRemoveStream(stream: MediaStream?) {}
            override fun onDataChannel(dc: DataChannel?) {
                dc?.let { attachHostDataChannel(slot, it) }
            }

            override fun onRenegotiationNeeded() {}
            override fun onAddTrack(receiver: RtpReceiver?, streams: Array<out MediaStream>?) {}
        }) ?: throw IllegalStateException("Unable to initialize local WebRTC peer connection")

        val dcInit = DataChannel.Init().apply {
            ordered = true
        }
        val dc = pc.createDataChannel("deepgame", dcInit)
        slot = HostPeerSlot(
            slotId = slotId,
            peerConnection = pc,
            dataChannel = dc,
            gatheredCandidates = candidates,
            gatheringComplete = gatheringDone
        )
        hostSlots[slotId] = slot
        dc?.let { attachHostDataChannel(slot, it) }

        val offerSdp = pc.createOfferSuspend()
        pc.setLocalDescriptionSuspend(offerSdp)

        // Wait briefly for host local ICE candidates (mobile hotspot subnet)
        withTimeoutOrNull(1800L) {
            gatheringDone.await()
        }
        if (candidates.isEmpty()) delay(350L)

        val payload = HotspotHandshakePayload(
            kind = "OFFER",
            slotId = slotId,
            roomCode = roomCode,
            mode = mode.name,
            senderName = hostName.ifBlank { "Host" },
            senderId = hostId,
            sdp = pc.localDescription?.description ?: offerSdp.description,
            ice = synchronized(candidates) { candidates.toList() }
        )
        val encoded = QrAndHandshakeCodec.encodeHandshake(payload)
        slotId to encoded
    }

    suspend fun acceptGuestAnswer(rawAnswerCode: String): Result<RemotePlayerInfo> = runCatching {
        val answer = QrAndHandshakeCodec.decodeHandshake(rawAnswerCode).getOrThrow()
        require(answer.kind == "ANSWER") { "Expected Guest Answer QR/code" }
        val slot = hostSlots[answer.slotId]
            ?: throw IllegalStateException("No open invite matches slot ${answer.slotId}. Create a fresh Host Invite QR.")

        val guestPlayer = RemotePlayerInfo(
            uid = answer.senderId.ifBlank { "guest_${answer.slotId}" },
            name = answer.senderName.ifBlank { "Player" },
            avatarSeed = kotlin.math.abs(answer.senderId.hashCode()),
            ready = true,
            isHost = false
        )
        slot.remotePlayer = guestPlayer

        val remoteSdp = SessionDescription(SessionDescription.Type.ANSWER, answer.sdp)
        slot.peerConnection.setRemoteDescriptionSuspend(remoteSdp)
        answer.ice.forEach { c ->
            slot.peerConnection.addIceCandidate(IceCandidate(c.sdpMid, c.sdpMLineIndex, c.sdp))
        }
        refreshHostRoster()
        // Re-push latest host state in case channel opens immediately after handshake
        scope.launch {
            delay(450L)
            resendLastBroadcastToSlot(slot)
        }
        guestPlayer
    }

    suspend fun acceptHostOfferAndCreateAnswer(
        rawOfferCode: String,
        guestName: String,
        guestId: String
    ): Result<Pair<HotspotHandshakePayload, String>> = runCatching {
        closeGuestOnly()
        val offer = QrAndHandshakeCodec.decodeHandshake(rawOfferCode).getOrThrow()
        require(offer.kind == "OFFER") { "Expected Host Invite QR/code" }

        guestConnectedHostName = offer.senderName
        guestRoomCode = offer.roomCode
        guestMode = enumValues<MainGameMode>().firstOrNull { it.name == offer.mode } ?: MainGameMode.JUST_ONE

        val pcFactory = ensureFactory()
        val candidates = mutableListOf<IceCandidateJson>()
        val gatheringDone = CompletableDeferred<Unit>()
        guestCandidates.clear()
        guestGatheringDone = gatheringDone

        val rtcConfig = PeerConnection.RTCConfiguration(emptyList()).apply {
            sdpSemantics = PeerConnection.SdpSemantics.UNIFIED_PLAN
            iceTransportsType = PeerConnection.IceTransportsType.ALL
        }

        val pc = pcFactory.createPeerConnection(rtcConfig, object : PeerConnection.Observer {
            override fun onSignalingChange(newState: PeerConnection.SignalingState?) {}
            override fun onIceConnectionChange(newState: PeerConnection.IceConnectionState?) {
                val connected = newState == PeerConnection.IceConnectionState.CONNECTED ||
                    newState == PeerConnection.IceConnectionState.COMPLETED
                if (!connected && (newState == PeerConnection.IceConnectionState.DISCONNECTED ||
                        newState == PeerConnection.IceConnectionState.FAILED ||
                        newState == PeerConnection.IceConnectionState.CLOSED)
                ) {
                    _clientConnected.value = false
                }
            }

            override fun onIceConnectionReceivingChange(receiving: Boolean) {}
            override fun onIceGatheringChange(newState: PeerConnection.IceGatheringState?) {
                if (newState == PeerConnection.IceGatheringState.COMPLETE && !gatheringDone.isCompleted) {
                    gatheringDone.complete(Unit)
                }
            }

            override fun onIceCandidate(candidate: IceCandidate?) {
                if (candidate != null && isUsableLocalCandidate(candidate.sdp)) {
                    synchronized(candidates) {
                        if (candidates.size < 6) {
                            candidates.add(
                                IceCandidateJson(
                                    sdpMid = candidate.sdpMid.orEmpty(),
                                    sdpMLineIndex = candidate.sdpMLineIndex,
                                    sdp = candidate.sdp
                                )
                            )
                        }
                    }
                }
            }

            override fun onIceCandidatesRemoved(removed: Array<out IceCandidate>?) {}
            override fun onAddStream(stream: MediaStream?) {}
            override fun onRemoveStream(stream: MediaStream?) {}
            override fun onDataChannel(dc: DataChannel?) {
                dc?.let { attachGuestDataChannel(it) }
            }

            override fun onRenegotiationNeeded() {}
            override fun onAddTrack(receiver: RtpReceiver?, streams: Array<out MediaStream>?) {}
        }) ?: throw IllegalStateException("Unable to initialize WebRTC peer connection")

        guestPeerConnection = pc
        val remoteSdp = SessionDescription(SessionDescription.Type.OFFER, offer.sdp)
        pc.setRemoteDescriptionSuspend(remoteSdp)
        offer.ice.forEach { c ->
            pc.addIceCandidate(IceCandidate(c.sdpMid, c.sdpMLineIndex, c.sdp))
        }

        val answerSdp = pc.createAnswerSuspend()
        pc.setLocalDescriptionSuspend(answerSdp)

        withTimeoutOrNull(1800L) {
            gatheringDone.await()
        }
        if (candidates.isEmpty()) delay(350L)

        val answerPayload = HotspotHandshakePayload(
            kind = "ANSWER",
            slotId = offer.slotId,
            roomCode = offer.roomCode,
            mode = offer.mode,
            senderName = guestName.trim().ifBlank { "Player" },
            senderId = guestId,
            sdp = pc.localDescription?.description ?: answerSdp.description,
            ice = synchronized(candidates) { candidates.toList() }
        )
        offer to QrAndHandshakeCodec.encodeHandshake(answerPayload)
    }

    fun broadcastHostState(
        stateSeq: Long,
        status: String,
        mode: MainGameMode,
        roomCode: String,
        hostName: String,
        roster: List<RemotePlayerInfo>,
        publicData: Map<String, Any?>,
        privateViewsByUid: Map<String, Map<String, Any?>>
    ) {
        lastHostBroadcastArgs = HostBroadcastCache(
            stateSeq = stateSeq,
            status = status,
            mode = mode,
            roomCode = roomCode,
            hostName = hostName,
            roster = roster,
            publicData = publicData,
            privateByUid = privateViewsByUid
        )
        hostSlots.values.forEach { slot ->
            sendCacheToSlot(slot, lastHostBroadcastArgs!!)
        }
    }

    private fun resendLastBroadcastToSlot(slot: HostPeerSlot) {
        val cache = lastHostBroadcastArgs ?: return
        sendCacheToSlot(slot, cache)
    }

    private fun sendCacheToSlot(slot: HostPeerSlot, cache: HostBroadcastCache) {
        val dc = slot.dataChannel ?: return
        if (dc.state() != DataChannel.State.OPEN) return
        val targetUid = slot.remotePlayer?.uid.orEmpty()
        val privateSlice = cache.privateByUid[targetUid].orEmpty()
        val json = JSONObject().apply {
            put("type", "STATE")
            put("seq", cache.stateSeq)
            put("status", cache.status)
            put("mode", cache.mode.name)
            put("roomCode", cache.roomCode)
            put("hostName", cache.hostName)
            put("roster", JSONArray(cache.roster.map { p ->
                JSONObject().apply {
                    put("uid", p.uid)
                    put("name", p.name)
                    put("avatarSeed", p.avatarSeed)
                    put("ready", p.ready)
                    put("isHost", p.isHost)
                }
            }))
            put("publicData", toJsonValue(cache.publicData))
            put("privateData", toJsonValue(privateSlice))
        }.toString()
        sendChunkedText(dc, json)
    }

    fun sendClientAction(envelope: PlayerActionEnvelope): Boolean {
        val dc = guestDataChannel ?: return false
        if (dc.state() != DataChannel.State.OPEN) return false
        val json = JSONObject().apply {
            put("type", "ACTION")
            put("senderUid", envelope.senderUid)
            put("senderName", envelope.senderName)
            put("actionType", envelope.actionType)
            put("payload", toJsonValue(envelope.payload))
        }.toString()
        return sendChunkedText(dc, json)
    }

    fun removePeer(uid: String) {
        val toRemove = hostSlots.values.filter { it.remotePlayer?.uid == uid }
        toRemove.forEach { slot ->
            hostSlots.remove(slot.slotId)
            runCatching { slot.dataChannel?.close() }
            runCatching { slot.peerConnection.close() }
        }
        refreshHostRoster()
    }

    fun closeAll() {
        hostSlots.values.forEach { slot ->
            runCatching { slot.dataChannel?.close() }
            runCatching { slot.peerConnection.close() }
        }
        hostSlots.clear()
        _connectedPeers.value = emptyList()
        closeGuestOnly()
        lastHostBroadcastArgs = null
    }

    private fun closeGuestOnly() {
        runCatching { guestDataChannel?.close() }
        runCatching { guestPeerConnection?.close() }
        guestDataChannel = null
        guestPeerConnection = null
        _clientConnected.value = false
        _clientStateFrames.value = null
    }

    private fun attachHostDataChannel(slot: HostPeerSlot, dc: DataChannel) {
        slot.dataChannel = dc
        dc.registerObserver(object : DataChannel.Observer {
            override fun onBufferedAmountChange(previousAmount: Long) {}
            override fun onStateChange() {
                if (dc.state() == DataChannel.State.OPEN) {
                    refreshHostRoster()
                    resendLastBroadcastToSlot(slot)
                } else if (dc.state() == DataChannel.State.CLOSED) {
                    refreshHostRoster()
                }
            }

            override fun onMessage(buffer: DataChannel.Buffer?) {
                val msg = readBufferText(buffer) ?: return
                handleReassembledMessage(msg) { fullText ->
                    parseIncomingAction(fullText)?.let { action ->
                        _incomingActions.tryEmit(action)
                    }
                }
            }
        })
    }

    private fun attachGuestDataChannel(dc: DataChannel) {
        guestDataChannel = dc
        dc.registerObserver(object : DataChannel.Observer {
            override fun onBufferedAmountChange(previousAmount: Long) {}
            override fun onStateChange() {
                _clientConnected.value = dc.state() == DataChannel.State.OPEN
            }

            override fun onMessage(buffer: DataChannel.Buffer?) {
                val msg = readBufferText(buffer) ?: return
                handleReassembledMessage(msg) { fullText ->
                    parseIncomingStateFrame(fullText)?.let { frame ->
                        _clientStateFrames.value = frame
                    }
                }
            }
        })
    }

    private fun refreshHostRoster() {
        val list = hostSlots.values.mapNotNull { slot ->
            val p = slot.remotePlayer ?: return@mapNotNull null
            p.copy(ready = slot.dataChannel?.state() == DataChannel.State.OPEN)
        }
        _connectedPeers.value = list
    }

    private fun sendChunkedText(dc: DataChannel, text: String): Boolean {
        val maxChunk = 12_000
        if (text.length <= maxChunk) {
            val bytes = text.toByteArray(Charsets.UTF_8)
            return dc.send(DataChannel.Buffer(ByteBuffer.wrap(bytes), false))
        }
        val msgId = UUID.randomUUID().toString().take(6)
        val total = (text.length + maxChunk - 1) / maxChunk
        var allOk = true
        for (i in 0 until total) {
            val start = i * maxChunk
            val end = minOf(start + maxChunk, text.length)
            val frame = "CH|$msgId|$i|$total|${text.substring(start, end)}"
            val ok = dc.send(DataChannel.Buffer(ByteBuffer.wrap(frame.toByteArray(Charsets.UTF_8)), false))
            if (!ok) allOk = false
        }
        return allOk
    }

    private fun handleReassembledMessage(raw: String, onComplete: (String) -> Unit) {
        if (!raw.startsWith("CH|")) {
            onComplete(raw)
            return
        }
        val parts = raw.split("|", limit = 5)
        if (parts.size < 5) return
        val msgId = parts[1]
        val index = parts[2].toIntOrNull() ?: return
        val total = parts[3].toIntOrNull() ?: return
        val chunk = parts[4]
        if (total <= 0 || index !in 0 until total) return
        val bucket = incomingChunks.getOrPut(msgId) { arrayOfNulls(total) }
        if (bucket.size != total) return
        bucket[index] = chunk
        if (bucket.all { it != null }) {
            incomingChunks.remove(msgId)
            onComplete(bucket.joinToString(""))
        }
    }

    private fun readBufferText(buffer: DataChannel.Buffer?): String? {
        buffer ?: return null
        val data = buffer.data
        val bytes = ByteArray(data.remaining())
        data.get(bytes)
        return String(bytes, Charsets.UTF_8)
    }

    private fun parseIncomingAction(jsonText: String): PlayerActionEnvelope? = runCatching {
        val obj = JSONObject(jsonText)
        if (obj.optString("type") != "ACTION") return null
        val payloadObj = obj.optJSONObject("payload") ?: JSONObject()
        PlayerActionEnvelope(
            senderUid = obj.optString("senderUid"),
            senderName = obj.optString("senderName", "Player"),
            actionType = obj.optString("actionType"),
            payload = fromJsonObject(payloadObj)
        )
    }.getOrNull()

    private fun parseIncomingStateFrame(jsonText: String): HotspotStateFrame? = runCatching {
        val obj = JSONObject(jsonText)
        if (obj.optString("type") != "STATE") return null
        val modeRaw = obj.optString("mode", MainGameMode.JUST_ONE.name)
        val mode = enumValues<MainGameMode>().firstOrNull { it.name == modeRaw } ?: MainGameMode.JUST_ONE
        val rosterArr = obj.optJSONArray("roster") ?: JSONArray()
        val roster = (0 until rosterArr.length()).mapNotNull { i ->
            val r = rosterArr.optJSONObject(i) ?: return@mapNotNull null
            RemotePlayerInfo(
                uid = r.optString("uid"),
                name = r.optString("name", "Player"),
                avatarSeed = r.optInt("avatarSeed", 0),
                ready = r.optBoolean("ready", true),
                isHost = r.optBoolean("isHost", false)
            )
        }
        HotspotStateFrame(
            stateSeq = obj.optLong("seq", 0L),
            status = obj.optString("status", "LOBBY"),
            mode = mode,
            roomCode = obj.optString("roomCode", guestRoomCode),
            hostName = obj.optString("hostName", guestConnectedHostName),
            roster = roster,
            publicData = fromJsonObject(obj.optJSONObject("publicData") ?: JSONObject()),
            privateData = fromJsonObject(obj.optJSONObject("privateData") ?: JSONObject())
        )
    }.getOrNull()

    private fun isUsableLocalCandidate(sdp: String): Boolean {
        // Keep local host candidates; skip mDNS .local obfuscation if standard IPv4 host exists
        if (sdp.contains("typ srflx") || sdp.contains("typ relay")) return false
        return sdp.contains("typ host")
    }

    private fun toJsonValue(value: Any?): Any = when (value) {
        null -> JSONObject.NULL
        is Map<*, *> -> JSONObject().apply {
            value.forEach { (k, v) ->
                if (k != null && v != null) put(k.toString(), toJsonValue(v))
            }
        }
        is List<*> -> JSONArray().apply {
            value.forEach { put(toJsonValue(it)) }
        }
        is Boolean, is Int, is Long, is Double, is Float, is String -> value
        else -> value.toString()
    }

    private fun fromJsonObject(obj: JSONObject): Map<String, Any?> {
        val map = linkedMapOf<String, Any?>()
        val keys = obj.keys()
        while (keys.hasNext()) {
            val k = keys.next()
            map[k] = fromJsonValue(obj.opt(k))
        }
        return map
    }

    private fun fromJsonValue(value: Any?): Any? = when (value) {
        null, JSONObject.NULL -> null
        is JSONObject -> fromJsonObject(value)
        is JSONArray -> (0 until value.length()).map { idx -> fromJsonValue(value.opt(idx)) }
        else -> value
    }

    private suspend fun PeerConnection.createOfferSuspend(): SessionDescription {
        val deferred = CompletableDeferred<SessionDescription>()
        createOffer(object : SdpObserverAdapter() {
            override fun onCreateSuccess(sdp: SessionDescription?) {
                if (sdp != null) deferred.complete(sdp)
                else deferred.completeExceptionally(IllegalStateException("Null offer SDP"))
            }

            override fun onCreateFailure(error: String?) {
                deferred.completeExceptionally(IllegalStateException(error ?: "Offer creation failed"))
            }
        }, MediaConstraints())
        return deferred.await()
    }

    private suspend fun PeerConnection.createAnswerSuspend(): SessionDescription {
        val deferred = CompletableDeferred<SessionDescription>()
        createAnswer(object : SdpObserverAdapter() {
            override fun onCreateSuccess(sdp: SessionDescription?) {
                if (sdp != null) deferred.complete(sdp)
                else deferred.completeExceptionally(IllegalStateException("Null answer SDP"))
            }

            override fun onCreateFailure(error: String?) {
                deferred.completeExceptionally(IllegalStateException(error ?: "Answer creation failed"))
            }
        }, MediaConstraints())
        return deferred.await()
    }

    private suspend fun PeerConnection.setLocalDescriptionSuspend(sdp: SessionDescription) {
        val deferred = CompletableDeferred<Unit>()
        setLocalDescription(object : SdpObserverAdapter() {
            override fun onSetSuccess() {
                deferred.complete(Unit)
            }

            override fun onSetFailure(error: String?) {
                deferred.completeExceptionally(IllegalStateException(error ?: "Failed setting local SDP"))
            }
        }, sdp)
        deferred.await()
    }

    private suspend fun PeerConnection.setRemoteDescriptionSuspend(sdp: SessionDescription) {
        val deferred = CompletableDeferred<Unit>()
        setRemoteDescription(object : SdpObserverAdapter() {
            override fun onSetSuccess() {
                deferred.complete(Unit)
            }

            override fun onSetFailure(error: String?) {
                deferred.completeExceptionally(IllegalStateException(error ?: "Failed setting remote SDP"))
            }
        }, sdp)
        deferred.await()
    }

    private open class SdpObserverAdapter : SdpObserver {
        override fun onCreateSuccess(sdp: SessionDescription?) {}
        override fun onSetSuccess() {}
        override fun onCreateFailure(error: String?) {}
        override fun onSetFailure(error: String?) {}
    }
}
