package com.example.multiplayer

import android.content.Context
import android.net.wifi.WifiManager
import android.util.Log
import com.example.viewmodel.MainGameMode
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
import kotlinx.coroutines.isActive
import kotlinx.coroutines.launch
import kotlinx.coroutines.withContext
import org.json.JSONArray
import org.json.JSONObject
import java.io.BufferedReader
import java.io.BufferedWriter
import java.io.InputStreamReader
import java.io.OutputStreamWriter
import java.net.Inet4Address
import java.net.InetAddress
import java.net.InetSocketAddress
import java.net.NetworkInterface
import java.net.ServerSocket
import java.net.Socket
import java.util.Collections
import java.util.concurrent.ConcurrentHashMap
import kotlin.math.abs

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

data class LanHostInfo(
    val hostIp: String,
    val port: Int,
    val roomCode: String,
    val qrPayload: String
)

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

class LanHostServer {
    private val scope = CoroutineScope(SupervisorJob() + Dispatchers.IO)

    private data class ClientConn(
        val uid: String,
        val player: RemotePlayerInfo,
        val socket: Socket,
        val writer: BufferedWriter
    ) {
        val writeLock = Any()
        fun sendLine(line: String): Boolean = synchronized(writeLock) {
            runCatching {
                writer.write(line)
                writer.newLine()
                writer.flush()
                true
            }.getOrDefault(false)
        }
    }

    private var serverSocket: ServerSocket? = null
    private var acceptJob: Job? = null
    private var expectedRoomCode: String = ""
    private var hostUid: String = ""
    private var hostName: String = "Host"
    private var activeMode: MainGameMode = MainGameMode.JUST_ONE

    private val clients = ConcurrentHashMap<String, ClientConn>()

    @Volatile
    private var lastBroadcastCache: HostBroadcastCache? = null

    private val _connectedPeers = MutableStateFlow<List<RemotePlayerInfo>>(emptyList())
    val connectedPeers: StateFlow<List<RemotePlayerInfo>> = _connectedPeers.asStateFlow()

    private val _incomingActions = MutableSharedFlow<PlayerActionEnvelope>(
        replay = 0,
        extraBufferCapacity = 64,
        onBufferOverflow = BufferOverflow.DROP_OLDEST
    )
    val incomingActions: SharedFlow<PlayerActionEnvelope> = _incomingActions.asSharedFlow()

    suspend fun start(
        roomCode: String,
        hostName: String,
        hostId: String,
        mode: MainGameMode
    ): Result<LanHostInfo> = withContext(Dispatchers.IO) {
        runCatching {
            stop()
            expectedRoomCode = QrAndHandshakeCodec.normalizeRoomCode(roomCode)
            this@LanHostServer.hostUid = hostId
            this@LanHostServer.hostName = hostName.ifBlank { "Host" }
            this@LanHostServer.activeMode = mode

            val socket = bindServerSocket()
            serverSocket = socket
            val boundPort = socket.localPort
            val localIp = detectLocalIpv4Address()
            val qr = QrAndHandshakeCodec.encodeLanInviteQr(localIp, boundPort, expectedRoomCode)

            acceptJob = scope.launch {
                while (isActive && !socket.isClosed) {
                    val client = runCatching { socket.accept() }.getOrNull() ?: break
                    launch { handleClientSocket(client) }
                }
            }

            LanHostInfo(
                hostIp = localIp,
                port = boundPort,
                roomCode = expectedRoomCode,
                qrPayload = qr
            )
        }
    }

    private fun bindServerSocket(): ServerSocket {
        for (port in 8989..8999) {
            val attempt = runCatching {
                ServerSocket().apply {
                    reuseAddress = true
                    bind(InetSocketAddress(port))
                }
            }.getOrNull()
            if (attempt != null) return attempt
        }
        return ServerSocket().apply {
            reuseAddress = true
            bind(InetSocketAddress(0))
        }
    }

    private fun handleClientSocket(socket: Socket) {
        var registeredUid: String? = null
        try {
            socket.tcpNoDelay = true
            val reader = BufferedReader(InputStreamReader(socket.getInputStream(), Charsets.UTF_8))
            val writer = BufferedWriter(OutputStreamWriter(socket.getOutputStream(), Charsets.UTF_8))

            while (true) {
                val line = reader.readLine() ?: break
                when {
                    line.startsWith("JOIN:") -> {
                        val parts = line.removePrefix("JOIN:").split(":", limit = 4)
                        val rawName = parts.getOrNull(0)?.trim().orEmpty().ifBlank { "Player" }.take(24)
                        val rawCode = QrAndHandshakeCodec.normalizeRoomCode(parts.getOrNull(1).orEmpty())
                        val rawUid = parts.getOrNull(2)?.trim().orEmpty()
                            .ifBlank { "guest_${socket.inetAddress.hostAddress}_${socket.port}" }

                        if (rawCode != expectedRoomCode) {
                            writer.write("ERR:INVALID_ROOM_CODE")
                            writer.newLine()
                            writer.flush()
                            break
                        }

                        registeredUid?.let { oldUid ->
                            if (oldUid != rawUid) clients.remove(oldUid)
                        }
                        registeredUid = rawUid
                        val player = RemotePlayerInfo(
                            uid = rawUid,
                            name = rawName,
                            avatarSeed = abs(rawUid.hashCode()),
                            ready = true,
                            isHost = false
                        )
                        val conn = ClientConn(rawUid, player, socket, writer)
                        clients[rawUid] = conn
                        publishPeersList()
                        sendCachedSnapshotTo(conn)
                    }

                    line == "SYNC" -> {
                        val uid = registeredUid ?: continue
                        val conn = clients[uid] ?: continue
                        sendCachedSnapshotTo(conn)
                    }

                    line.startsWith("ACTION:") -> {
                        val jsonStr = line.removePrefix("ACTION:")
                        runCatching {
                            val obj = JSONObject(jsonStr)
                            val env = PlayerActionEnvelope(
                                senderUid = obj.optString("senderUid", registeredUid.orEmpty()),
                                senderName = obj.optString("senderName", "Player"),
                                actionType = obj.optString("actionType", ""),
                                payload = jsonObjectToMap(obj.optJSONObject("payload") ?: JSONObject())
                            )
                            if (env.actionType.isNotBlank()) {
                                _incomingActions.tryEmit(env)
                            }
                        }
                    }
                }
            }
        } catch (e: Exception) {
            Log.w("LanHostServer", "Client socket closed: ${e.message}")
        } finally {
            registeredUid?.let { uid ->
                clients.remove(uid)
                publishPeersList()
            }
            runCatching { socket.close() }
        }
    }

    private fun publishPeersList() {
        _connectedPeers.value = clients.values.map { it.player }
    }

    private fun sendCachedSnapshotTo(conn: ClientConn) {
        val cache = lastBroadcastCache ?: HostBroadcastCache(
            stateSeq = 1L,
            status = "LOBBY",
            mode = activeMode,
            roomCode = expectedRoomCode,
            hostName = hostName,
            roster = listOf(
                RemotePlayerInfo(
                    uid = hostUid,
                    name = hostName,
                    avatarSeed = abs(hostUid.hashCode()),
                    ready = true,
                    isHost = true
                )
            ) + clients.values.map { it.player },
            publicData = mapOf("phase" to "LOBBY"),
            privateByUid = emptyMap()
        )
        val frameJson = encodeStateFrameJson(
            stateSeq = cache.stateSeq,
            status = cache.status,
            mode = cache.mode,
            roomCode = cache.roomCode,
            hostName = cache.hostName,
            roster = cache.roster,
            publicData = cache.publicData,
            privateData = cache.privateByUid[conn.uid].orEmpty()
        )
        scope.launch { conn.sendLine(frameJson) }
    }

    fun broadcastState(
        stateSeq: Long,
        status: String,
        mode: MainGameMode,
        roomCode: String,
        hostName: String,
        roster: List<RemotePlayerInfo>,
        publicData: Map<String, Any?>,
        privateByUid: Map<String, Map<String, Any?>>
    ) {
        activeMode = mode
        lastBroadcastCache = HostBroadcastCache(
            stateSeq = stateSeq,
            status = status,
            mode = mode,
            roomCode = roomCode,
            hostName = hostName,
            roster = roster,
            publicData = publicData,
            privateByUid = privateByUid
        )
        scope.launch {
            clients.values.toList().forEach { conn ->
                val frameJson = encodeStateFrameJson(
                    stateSeq = stateSeq,
                    status = status,
                    mode = mode,
                    roomCode = roomCode,
                    hostName = hostName,
                    roster = roster,
                    publicData = publicData,
                    privateData = privateByUid[conn.uid].orEmpty()
                )
                if (!conn.sendLine(frameJson)) {
                    clients.remove(conn.uid)
                    runCatching { conn.socket.close() }
                    publishPeersList()
                }
            }
        }
    }

    fun removePeer(uid: String) {
        val removed = clients.remove(uid)
        runCatching { removed?.socket?.close() }
        publishPeersList()
    }

    fun stop() {
        acceptJob?.cancel()
        acceptJob = null
        clients.values.forEach { runCatching { it.socket.close() } }
        clients.clear()
        _connectedPeers.value = emptyList()
        lastBroadcastCache = null
        runCatching { serverSocket?.close() }
        serverSocket = null
    }

    companion object {
        fun detectLocalIpv4Address(): String {
            val candidates = mutableListOf<Pair<Int, String>>()
            runCatching {
                val interfaces = Collections.list(NetworkInterface.getNetworkInterfaces())
                for (nif in interfaces) {
                    if (!nif.isUp || nif.isLoopback) continue
                    val name = nif.name.lowercase()
                    if (name.startsWith("rmnet") || name.startsWith("ccmni") ||
                        name.startsWith("pdp") || name.startsWith("tun") || name.startsWith("dummy")
                    ) continue

                    for (addr in Collections.list(nif.inetAddresses)) {
                        if (addr is Inet4Address && !addr.isLoopbackAddress && !addr.isLinkLocalAddress) {
                            val ip = addr.hostAddress ?: continue
                            val priority = when {
                                ip.startsWith("192.168.43.") -> 0 // Standard Android Hotspot AP
                                ip.startsWith("192.168.") -> 1
                                ip.startsWith("172.") -> 2
                                ip.startsWith("10.") -> 3
                                else -> 4
                            }
                            candidates.add(priority to ip)
                        }
                    }
                }
            }
            return candidates.minByOrNull { it.first }?.second ?: "192.168.43.1"
        }
    }
}

class LanGuestClient(context: Context) {
    private val appContext = context.applicationContext
    private val scope = CoroutineScope(SupervisorJob() + Dispatchers.IO)

    @Volatile
    private var shouldStayConnected = false

    @Volatile
    private var activeSocket: Socket? = null

    @Volatile
    private var activeWriter: BufferedWriter? = null
    private val writeLock = Any()

    private var connectionJob: Job? = null

    private val _clientStateFrames = MutableStateFlow<HotspotStateFrame?>(null)
    val clientStateFrames: StateFlow<HotspotStateFrame?> = _clientStateFrames.asStateFlow()

    private val _clientConnected = MutableStateFlow(false)
    val clientConnected: StateFlow<Boolean> = _clientConnected.asStateFlow()

    private val _connectionError = MutableStateFlow<String?>(null)
    val connectionError: StateFlow<String?> = _connectionError.asStateFlow()

    @Suppress("DEPRECATION")
    fun suggestGatewayIp(): String {
        return runCatching {
            val wm = appContext.getSystemService(Context.WIFI_SERVICE) as? WifiManager
            val gw = wm?.dhcpInfo?.gateway ?: 0
            if (gw != 0) {
                "${gw and 0xff}.${(gw shr 8) and 0xff}.${(gw shr 16) and 0xff}.${(gw shr 24) and 0xff}"
            } else {
                "192.168.43.1"
            }
        }.getOrDefault("192.168.43.1")
    }

    fun connect(
        hostIp: String,
        port: Int,
        roomCode: String,
        guestName: String,
        guestId: String
    ) {
        disconnect()
        val cleanIp = hostIp.trim()
        val cleanCode = QrAndHandshakeCodec.normalizeRoomCode(roomCode)
        val cleanName = guestName.trim().ifBlank { "Player" }.take(24)
        if (cleanIp.isBlank() || cleanCode.length != 4) {
            _connectionError.value = "Enter Host IP and 4-letter Room Code"
            return
        }

        shouldStayConnected = true
        _connectionError.value = null

        connectionJob = scope.launch {
            var isReconnect = false
            while (isActive && shouldStayConnected) {
                var socket: Socket? = null
                try {
                    socket = Socket().apply {
                        tcpNoDelay = true
                        connect(InetSocketAddress(InetAddress.getByName(cleanIp), port), 5000)
                    }
                    activeSocket = socket
                    val writer = BufferedWriter(OutputStreamWriter(socket.getOutputStream(), Charsets.UTF_8))
                    activeWriter = writer
                    val reader = BufferedReader(InputStreamReader(socket.getInputStream(), Charsets.UTF_8))

                    synchronized(writeLock) {
                        writer.write("JOIN:$cleanName:$cleanCode:$guestId")
                        writer.newLine()
                        if (isReconnect) {
                            writer.write("SYNC")
                            writer.newLine()
                        }
                        writer.flush()
                    }
                    _clientConnected.value = true
                    _connectionError.value = null
                    isReconnect = true

                    while (isActive && shouldStayConnected) {
                        val line = reader.readLine() ?: break
                        if (line.startsWith("ERR:")) {
                            _connectionError.value = when (line.removePrefix("ERR:")) {
                                "INVALID_ROOM_CODE" -> "Room code $cleanCode does not match Host"
                                else -> line.removePrefix("ERR:")
                            }
                            shouldStayConnected = false
                            break
                        }
                        val frame = decodeStateFrameJson(line)
                        if (frame != null) {
                            _clientStateFrames.value = frame
                        }
                    }
                } catch (e: Exception) {
                    if (shouldStayConnected) {
                        _connectionError.value = "Reconnecting to $cleanIp:$port..."
                    }
                } finally {
                    _clientConnected.value = false
                    activeWriter = null
                    runCatching { socket?.close() }
                    activeSocket = null
                }
                if (shouldStayConnected) {
                    delay(1200)
                }
            }
        }
    }

    fun requestSync() {
        scope.launch {
            val writer = activeWriter ?: return@launch
            synchronized(writeLock) {
                runCatching {
                    writer.write("SYNC")
                    writer.newLine()
                    writer.flush()
                }
            }
        }
    }

    fun sendAction(envelope: PlayerActionEnvelope) {
        scope.launch {
            val writer = activeWriter ?: return@launch
            val obj = JSONObject().apply {
                put("senderUid", envelope.senderUid)
                put("senderName", envelope.senderName)
                put("actionType", envelope.actionType)
                put("payload", mapToJsonValue(envelope.payload))
            }
            synchronized(writeLock) {
                runCatching {
                    writer.write("ACTION:${obj}")
                    writer.newLine()
                    writer.flush()
                }
            }
        }
    }

    fun disconnect() {
        shouldStayConnected = false
        connectionJob?.cancel()
        connectionJob = null
        _clientConnected.value = false
        _clientStateFrames.value = null
        _connectionError.value = null
        activeWriter = null
        runCatching { activeSocket?.close() }
        activeSocket = null
    }
}

private fun encodeStateFrameJson(
    stateSeq: Long,
    status: String,
    mode: MainGameMode,
    roomCode: String,
    hostName: String,
    roster: List<RemotePlayerInfo>,
    publicData: Map<String, Any?>,
    privateData: Map<String, Any?>
): String {
    val root = JSONObject().apply {
        put("stateSeq", stateSeq)
        put("status", status)
        put("mode", mode.name)
        put("roomCode", roomCode)
        put("hostName", hostName)
        put(
            "roster",
            JSONArray().apply {
                roster.forEach { p ->
                    put(
                        JSONObject().apply {
                            put("uid", p.uid)
                            put("name", p.name)
                            put("avatarSeed", p.avatarSeed)
                            put("ready", p.ready)
                            put("isHost", p.isHost)
                        }
                    )
                }
            }
        )
        put("publicData", mapToJsonValue(publicData))
        put("privateData", mapToJsonValue(privateData))
    }
    return root.toString()
}

private fun decodeStateFrameJson(jsonStr: String): HotspotStateFrame? = runCatching {
    val obj = JSONObject(jsonStr)
    val modeName = obj.optString("mode", MainGameMode.JUST_ONE.name)
    val mode = MainGameMode.entries.firstOrNull { it.name == modeName } ?: MainGameMode.JUST_ONE
    val rosterArr = obj.optJSONArray("roster") ?: JSONArray()
    val roster = buildList {
        for (i in 0 until rosterArr.length()) {
            val item = rosterArr.optJSONObject(i) ?: continue
            add(
                RemotePlayerInfo(
                    uid = item.optString("uid"),
                    name = item.optString("name", "Player"),
                    avatarSeed = item.optInt("avatarSeed", 0),
                    ready = item.optBoolean("ready", true),
                    isHost = item.optBoolean("isHost", false)
                )
            )
        }
    }
    HotspotStateFrame(
        stateSeq = obj.optLong("stateSeq", 1L),
        status = obj.optString("status", "LOBBY"),
        mode = mode,
        roomCode = obj.optString("roomCode"),
        hostName = obj.optString("hostName", "Host"),
        roster = roster,
        publicData = jsonObjectToMap(obj.optJSONObject("publicData") ?: JSONObject()),
        privateData = jsonObjectToMap(obj.optJSONObject("privateData") ?: JSONObject())
    )
}.getOrNull()

private fun mapToJsonValue(value: Any?): Any = when (value) {
    null -> JSONObject.NULL
    is Map<*, *> -> JSONObject().apply {
        value.forEach { (k, v) ->
            if (k != null) put(k.toString(), mapToJsonValue(v))
        }
    }
    is Iterable<*> -> JSONArray().apply {
        value.forEach { put(mapToJsonValue(it)) }
    }
    is Boolean, is Number, is String -> value
    else -> value.toString()
}

private fun jsonObjectToMap(obj: JSONObject): Map<String, Any?> {
    val out = LinkedHashMap<String, Any?>()
    val keys = obj.keys()
    while (keys.hasNext()) {
        val k = keys.next()
        out[k] = jsonValueToKotlin(obj.opt(k))
    }
    return out
}

private fun jsonValueToKotlin(value: Any?): Any? = when (value) {
    null, JSONObject.NULL -> null
    is JSONObject -> jsonObjectToMap(value)
    is JSONArray -> buildList {
        for (i in 0 until value.length()) {
            add(jsonValueToKotlin(value.opt(i)))
        }
    }
    is Number -> when (value) {
        is Int -> value.toLong()
        is Long -> value
        else -> value.toDouble()
    }
    else -> value
}
