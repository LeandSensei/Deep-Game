package com.example.multiplayer

import android.content.Context
import com.example.R
import com.example.viewmodel.MainGameMode
import com.google.firebase.Firebase
import com.google.firebase.auth.FirebaseAuth
import com.google.firebase.auth.auth
import com.google.firebase.firestore.DocumentSnapshot
import com.google.firebase.firestore.FieldValue
import com.google.firebase.firestore.FirebaseFirestore
import com.google.firebase.firestore.FirebaseFirestoreException
import com.google.firebase.firestore.snapshots
import kotlinx.coroutines.CancellationException
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.catch
import kotlinx.coroutines.flow.flow
import kotlinx.coroutines.flow.emitAll
import kotlinx.coroutines.flow.map
import kotlinx.coroutines.tasks.await

data class RoomSnapshotData(
    val roomCode: String,
    val hostUid: String,
    val hostName: String,
    val mode: MainGameMode,
    val status: String,
    val memberUids: List<String>,
    val roster: List<RemotePlayerInfo>,
    val stateSeq: Long,
    val publicState: Map<String, Any?>
)

class FirestoreRoomRepository(
    private val db: FirebaseFirestore,
    private val auth: FirebaseAuth = Firebase.auth
) {
    constructor(context: Context) : this(
        FirebaseFirestore.getInstance(
            context.applicationContext.getString(R.string.firestore_database_id)
        )
    )

    private fun requireUserId(): String =
        auth.currentUser?.uid ?: throw IllegalStateException("Google Sign-In required for Online Room")

    suspend fun createRoom(
        hostName: String,
        mode: MainGameMode,
        avatarSeed: Int = 0
    ): Result<String> {
        val uid = try {
            requireUserId()
        } catch (e: Exception) {
            return Result.failure(e)
        }
        val cleanName = hostName.trim().take(32).ifBlank { "Host" }
        var attempts = 0
        while (attempts < 5) {
            attempts++
            val code = QrAndHandshakeCodec.generateFourLetterRoomCode()
            val docRef = db.collection("rooms").document(code)
            try {
                val existing = docRef.get().await()
                if (existing.exists()) continue

                val hostRosterEntry = mapOf(
                    "uid" to uid,
                    "name" to cleanName,
                    "avatarSeed" to avatarSeed.toLong(),
                    "ready" to true,
                    "isHost" to true
                )
                val roomPayload = mapOf(
                    "roomCode" to code,
                    "hostUid" to uid,
                    "hostName" to cleanName,
                    "mode" to mode.name,
                    "status" to "LOBBY",
                    "memberUids" to listOf(uid),
                    "roster" to listOf(hostRosterEntry),
                    "stateSeq" to 1L,
                    "publicState" to mapOf("phase" to "LOBBY"),
                    "createdAt" to FieldValue.serverTimestamp(),
                    "updatedAt" to FieldValue.serverTimestamp()
                )
                val playerPayload = mapOf(
                    "uid" to uid,
                    "roomId" to code,
                    "hostUid" to uid,
                    "displayName" to cleanName,
                    "avatarSeed" to avatarSeed.toLong(),
                    "ready" to true,
                    "connected" to true,
                    "createdAt" to FieldValue.serverTimestamp(),
                    "updatedAt" to FieldValue.serverTimestamp()
                )
                val batch = db.batch()
                batch.set(docRef, roomPayload)
                batch.set(docRef.collection("players").document(uid), playerPayload)
                batch.commit().await()
                return Result.success(code)
            } catch (e: CancellationException) {
                throw e
            } catch (e: Exception) {
                handleFirestoreError(e, OperationType.CREATE, "rooms/$code")
                if (attempts >= 5) return Result.failure(e)
            }
        }
        return Result.failure(IllegalStateException("Could not allocate a 4-letter room code"))
    }

    suspend fun joinRoom(
        rawCode: String,
        displayName: String,
        avatarSeed: Int = 1
    ): Result<String> {
        val code = QrAndHandshakeCodec.normalizeRoomCode(rawCode)
        if (code.length != 4) {
            return Result.failure(IllegalArgumentException("Enter a 4-letter room code"))
        }
        val uid = try {
            requireUserId()
        } catch (e: Exception) {
            return Result.failure(e)
        }
        val cleanName = displayName.trim().take(32).ifBlank { "Player" }
        val roomRef = db.collection("rooms").document(code)

        return try {
            val snap = roomRef.get().await()
            if (!snap.exists()) {
                return Result.failure(IllegalStateException("Room $code not found"))
            }
            val status = snap.getString("status") ?: "ENDED"
            if (status != "LOBBY") {
                return Result.failure(IllegalStateException("Room $code has already started or ended"))
            }
            val hostUid = snap.getString("hostUid").orEmpty()
            if (hostUid.isBlank()) {
                return Result.failure(IllegalStateException("Room $code is invalid"))
            }

            roomRef.update(
                mapOf(
                    "memberUids" to FieldValue.arrayUnion(uid),
                    "updatedAt" to FieldValue.serverTimestamp()
                )
            ).await()

            val playerRef = roomRef.collection("players").document(uid)
            val existingPlayer = playerRef.get().await()
            if (existingPlayer.exists()) {
                playerRef.update(
                    mapOf(
                        "displayName" to cleanName,
                        "avatarSeed" to avatarSeed.toLong(),
                        "ready" to true,
                        "connected" to true,
                        "updatedAt" to FieldValue.serverTimestamp()
                    )
                ).await()
            } else {
                playerRef.set(
                    mapOf(
                        "uid" to uid,
                        "roomId" to code,
                        "hostUid" to hostUid,
                        "displayName" to cleanName,
                        "avatarSeed" to avatarSeed.toLong(),
                        "ready" to true,
                        "connected" to true,
                        "createdAt" to FieldValue.serverTimestamp(),
                        "updatedAt" to FieldValue.serverTimestamp()
                    )
                ).await()
            }
            Result.success(code)
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            handleFirestoreError(e, OperationType.WRITE, "rooms/$code/players/$uid")
            Result.failure(e)
        }
    }

    fun observeRoom(roomCode: String): Flow<RoomSnapshotData?> = flow {
        val code = QrAndHandshakeCodec.normalizeRoomCode(roomCode)
        val uid = auth.currentUser?.uid
        if (code.length != 4 || uid.isNullOrBlank()) {
            emit(null)
            return@flow
        }
        val path = "rooms/$code"
        emitAll(
            db.collection("rooms").document(code)
                .snapshots()
                .map { snap -> parseRoomSnapshot(snap) }
                .catch { error ->
                    val fsError = generateSequence(error) { it.cause }
                        .filterIsInstance<FirebaseFirestoreException>()
                        .firstOrNull()
                    if (fsError == null && error is CancellationException) throw error
                    val toLog = fsError ?: (error as? Exception)
                    if (toLog != null && auth.currentUser?.uid == uid) {
                        handleFirestoreError(toLog, OperationType.GET, path)
                    }
                    throw error
                }
        )
    }

    fun observeHostPlayers(roomCode: String, hostUid: String): Flow<List<RemotePlayerInfo>> = flow {
        val code = QrAndHandshakeCodec.normalizeRoomCode(roomCode)
        val uid = auth.currentUser?.uid
        if (code.length != 4 || uid.isNullOrBlank() || uid != hostUid) {
            emit(emptyList())
            return@flow
        }
        val path = "rooms/$code/players"
        emitAll(
            db.collection("rooms").document(code)
                .collection("players")
                .whereEqualTo("hostUid", hostUid)
                .snapshots()
                .map { qs ->
                    qs.documents.mapNotNull { doc ->
                        val pUid = doc.getString("uid") ?: return@mapNotNull null
                        val connected = doc.getBoolean("connected") ?: true
                        if (!connected) return@mapNotNull null
                        RemotePlayerInfo(
                            uid = pUid,
                            name = doc.getString("displayName") ?: "Player",
                            avatarSeed = (doc.getLong("avatarSeed") ?: 0L).toInt(),
                            ready = doc.getBoolean("ready") ?: true,
                            isHost = pUid == hostUid
                        )
                    }.sortedByDescending { it.isHost }
                }
                .catch { error ->
                    val fsError = generateSequence(error) { it.cause }
                        .filterIsInstance<FirebaseFirestoreException>()
                        .firstOrNull()
                    if (fsError == null && error is CancellationException) throw error
                    val toLog = fsError ?: (error as? Exception)
                    if (toLog != null && auth.currentUser?.uid == uid) {
                        handleFirestoreError(toLog, OperationType.LIST, path)
                    }
                    throw error
                }
        )
    }

    fun observePrivateView(roomCode: String, targetUid: String): Flow<Map<String, Any?>> = flow {
        val code = QrAndHandshakeCodec.normalizeRoomCode(roomCode)
        val uid = auth.currentUser?.uid
        if (code.length != 4 || uid.isNullOrBlank() || uid != targetUid) {
            emit(emptyMap())
            return@flow
        }
        val path = "rooms/$code/privateViews/$targetUid"
        emitAll(
            db.collection("rooms").document(code)
                .collection("privateViews")
                .document(targetUid)
                .snapshots()
                .map { snap ->
                    @Suppress("UNCHECKED_CAST")
                    (snap.get("privateData") as? Map<String, Any?>).orEmpty()
                }
                .catch { error ->
                    val fsError = generateSequence(error) { it.cause }
                        .filterIsInstance<FirebaseFirestoreException>()
                        .firstOrNull()
                    if (fsError == null && error is CancellationException) throw error
                    val toLog = fsError ?: (error as? Exception)
                    if (toLog != null && auth.currentUser?.uid == uid) {
                        handleFirestoreError(toLog, OperationType.GET, path)
                    }
                    throw error
                }
        )
    }

    fun observePendingActions(
        roomCode: String,
        hostUid: String
    ): Flow<List<Pair<String, PlayerActionEnvelope>>> = flow {
        val code = QrAndHandshakeCodec.normalizeRoomCode(roomCode)
        val uid = auth.currentUser?.uid
        if (code.length != 4 || uid.isNullOrBlank() || uid != hostUid) {
            emit(emptyList())
            return@flow
        }
        val path = "rooms/$code/actions"
        emitAll(
            db.collection("rooms").document(code)
                .collection("actions")
                .whereEqualTo("hostUid", hostUid)
                .whereEqualTo("processed", false)
                .snapshots()
                .map { qs ->
                    qs.documents
                        .sortedBy { it.getTimestamp("createdAt")?.toDate()?.time ?: 0L }
                        .mapNotNull { doc ->
                            val senderUid = doc.getString("senderUid") ?: return@mapNotNull null
                            val actionType = doc.getString("actionType") ?: return@mapNotNull null
                            @Suppress("UNCHECKED_CAST")
                            val payload = (doc.get("payload") as? Map<String, Any?>).orEmpty()
                            val senderName = payload["senderName"] as? String ?: "Player"
                            doc.id to PlayerActionEnvelope(
                                senderUid = senderUid,
                                senderName = senderName,
                                actionType = actionType,
                                payload = payload
                            )
                        }
                }
                .catch { error ->
                    val fsError = generateSequence(error) { it.cause }
                        .filterIsInstance<FirebaseFirestoreException>()
                        .firstOrNull()
                    if (fsError == null && error is CancellationException) throw error
                    val toLog = fsError ?: (error as? Exception)
                    if (toLog != null && auth.currentUser?.uid == uid) {
                        handleFirestoreError(toLog, OperationType.LIST, path)
                    }
                    throw error
                }
        )
    }

    suspend fun publishHostState(
        roomCode: String,
        mode: MainGameMode,
        status: String,
        roster: List<RemotePlayerInfo>,
        memberUids: List<String>,
        stateSeq: Long,
        publicState: Map<String, Any>,
        privateViewsByUid: Map<String, Map<String, Any>>,
        createdPrivateViewUids: MutableSet<String> = mutableSetOf()
    ): Result<Unit> {
        val code = QrAndHandshakeCodec.normalizeRoomCode(roomCode)
        val uid = try {
            requireUserId()
        } catch (e: Exception) {
            return Result.failure(e)
        }
        val roomRef = db.collection("rooms").document(code)
        return try {
            val existingRoom = roomRef.get().await()
            if (!existingRoom.exists() || existingRoom.getString("status") == "ENDED") {
                return Result.success(Unit)
            }
            val rosterMaps = roster.take(12).map { p ->
                mapOf(
                    "uid" to p.uid,
                    "name" to p.name.take(32),
                    "avatarSeed" to p.avatarSeed.toLong(),
                    "ready" to p.ready,
                    "isHost" to p.isHost
                )
            }
            val boundedMembers = memberUids.distinct().take(12).ifEmpty { listOf(uid) }
            val batch = db.batch()
            batch.update(
                roomRef,
                mapOf(
                    "mode" to mode.name,
                    "status" to status,
                    "roster" to rosterMaps,
                    "memberUids" to boundedMembers,
                    "stateSeq" to stateSeq,
                    "publicState" to sanitizeFirestoreMap(publicState),
                    "updatedAt" to FieldValue.serverTimestamp()
                )
            )
            val newlyCreated = mutableListOf<String>()
            for ((targetUid, privMap) in privateViewsByUid) {
                if (targetUid.isBlank()) continue
                val pvRef = roomRef.collection("privateViews").document(targetUid)
                val cleanData = sanitizeFirestoreMap(privMap)
                val existsInDb = if (targetUid in createdPrivateViewUids) {
                    true
                } else {
                    pvRef.get().await().exists().also { if (it) createdPrivateViewUids.add(targetUid) }
                }
                if (existsInDb) {
                    batch.update(
                        pvRef,
                        mapOf(
                            "mode" to mode.name,
                            "stateSeq" to stateSeq,
                            "privateData" to cleanData,
                            "updatedAt" to FieldValue.serverTimestamp()
                        )
                    )
                } else {
                    newlyCreated.add(targetUid)
                    batch.set(
                        pvRef,
                        mapOf(
                            "targetUid" to targetUid,
                            "roomId" to code,
                            "hostUid" to uid,
                            "mode" to mode.name,
                            "stateSeq" to stateSeq,
                            "privateData" to cleanData,
                            "createdAt" to FieldValue.serverTimestamp(),
                            "updatedAt" to FieldValue.serverTimestamp()
                        )
                    )
                }
            }
            batch.commit().await()
            createdPrivateViewUids.addAll(newlyCreated)
            Result.success(Unit)
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            handleFirestoreError(e, OperationType.UPDATE, "rooms/$code")
            Result.failure(e)
        }
    }

    suspend fun publishPrivateViewSmart(
        roomCode: String,
        targetUid: String,
        mode: MainGameMode,
        stateSeq: Long,
        privateData: Map<String, Any>,
        alreadyCreatedUids: MutableSet<String>
    ): Result<Unit> {
        val code = QrAndHandshakeCodec.normalizeRoomCode(roomCode)
        val uid = try {
            requireUserId()
        } catch (e: Exception) {
            return Result.failure(e)
        }
        val pvRef = db.collection("rooms").document(code)
            .collection("privateViews").document(targetUid)
        return try {
            val cleanData = sanitizeFirestoreMap(privateData)
            if (targetUid in alreadyCreatedUids) {
                pvRef.update(
                    mapOf(
                        "mode" to mode.name,
                        "stateSeq" to stateSeq,
                        "privateData" to cleanData,
                        "updatedAt" to FieldValue.serverTimestamp()
                    )
                ).await()
            } else {
                val snap = pvRef.get().await()
                if (snap.exists()) {
                    pvRef.update(
                        mapOf(
                            "mode" to mode.name,
                            "stateSeq" to stateSeq,
                            "privateData" to cleanData,
                            "updatedAt" to FieldValue.serverTimestamp()
                        )
                    ).await()
                } else {
                    pvRef.set(
                        mapOf(
                            "targetUid" to targetUid,
                            "roomId" to code,
                            "hostUid" to uid,
                            "mode" to mode.name,
                            "stateSeq" to stateSeq,
                            "privateData" to cleanData,
                            "createdAt" to FieldValue.serverTimestamp(),
                            "updatedAt" to FieldValue.serverTimestamp()
                        )
                    ).await()
                }
                alreadyCreatedUids.add(targetUid)
            }
            Result.success(Unit)
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            handleFirestoreError(e, OperationType.WRITE, "rooms/$code/privateViews/$targetUid")
            Result.failure(e)
        }
    }

    suspend fun sendClientAction(
        roomCode: String,
        hostUid: String,
        actionType: String,
        payload: Map<String, Any?>
    ): Result<Unit> {
        val code = QrAndHandshakeCodec.normalizeRoomCode(roomCode)
        val uid = try {
            requireUserId()
        } catch (e: Exception) {
            return Result.failure(e)
        }
        val actRef = db.collection("rooms").document(code).collection("actions").document()
        return try {
            actRef.set(
                mapOf(
                    "senderUid" to uid,
                    "roomId" to code,
                    "hostUid" to hostUid,
                    "actionType" to actionType.take(40),
                    "payload" to sanitizeFirestoreMap(payload),
                    "processed" to false,
                    "createdAt" to FieldValue.serverTimestamp(),
                    "updatedAt" to FieldValue.serverTimestamp()
                )
            ).await()
            Result.success(Unit)
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            handleFirestoreError(e, OperationType.CREATE, "rooms/$code/actions/${actRef.id}")
            Result.failure(e)
        }
    }

    suspend fun markActionsProcessed(roomCode: String, actionIds: List<String>): Result<Unit> {
        if (actionIds.isEmpty()) return Result.success(Unit)
        val code = QrAndHandshakeCodec.normalizeRoomCode(roomCode)
        return try {
            requireUserId()
            val batch = db.batch()
            val actionsCol = db.collection("rooms").document(code).collection("actions")
            actionIds.forEach { id ->
                batch.update(
                    actionsCol.document(id),
                    mapOf(
                        "processed" to true,
                        "updatedAt" to FieldValue.serverTimestamp()
                    )
                )
            }
            batch.commit().await()
            Result.success(Unit)
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            handleFirestoreError(e, OperationType.UPDATE, "rooms/$code/actions")
            Result.failure(e)
        }
    }

    suspend fun disconnectPlayer(roomCode: String, targetUid: String): Result<Unit> {
        val code = QrAndHandshakeCodec.normalizeRoomCode(roomCode)
        if (code.length != 4 || targetUid.isBlank()) return Result.success(Unit)
        val path = "rooms/$code/players/$targetUid"
        return try {
            requireUserId()
            db.collection("rooms").document(code)
                .collection("players").document(targetUid)
                .update(
                    mapOf(
                        "connected" to false,
                        "updatedAt" to FieldValue.serverTimestamp()
                    )
                ).await()
            Result.success(Unit)
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            handleFirestoreError(e, OperationType.UPDATE, path)
            Result.failure(e)
        }
    }

    suspend fun endRoom(roomCode: String): Result<Unit> {
        val code = QrAndHandshakeCodec.normalizeRoomCode(roomCode)
        if (code.length != 4) return Result.success(Unit)
        val uid = auth.currentUser?.uid ?: return Result.success(Unit)
        val roomRef = db.collection("rooms").document(code)
        return try {
            val snap = roomRef.get().await()
            if (snap.exists() && snap.getString("hostUid") == uid && snap.getString("status") != "ENDED") {
                roomRef.update(
                    mapOf(
                        "status" to "ENDED",
                        "updatedAt" to FieldValue.serverTimestamp()
                    )
                ).await()
            }
            Result.success(Unit)
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            handleFirestoreError(e, OperationType.UPDATE, "rooms/$code")
            Result.failure(e)
        }
    }

    private fun parseRoomSnapshot(snap: DocumentSnapshot): RoomSnapshotData? {
        if (!snap.exists()) return null
        val data = snap.data ?: return null
        val roomCode = data["roomCode"] as? String ?: snap.id
        val hostUid = data["hostUid"] as? String ?: ""
        val hostName = data["hostName"] as? String ?: "Host"
        val modeRaw = data["mode"] as? String ?: MainGameMode.JUST_ONE.name
        val mode = enumValues<MainGameMode>().firstOrNull { it.name == modeRaw } ?: MainGameMode.JUST_ONE
        val status = data["status"] as? String ?: "LOBBY"
        val memberUids = (data["memberUids"] as? List<*>)?.mapNotNull { it as? String }.orEmpty()
        val roster = (data["roster"] as? List<*>)?.mapNotNull { item ->
            val m = item as? Map<*, *> ?: return@mapNotNull null
            val rUid = m["uid"] as? String ?: return@mapNotNull null
            RemotePlayerInfo(
                uid = rUid,
                name = m["name"] as? String ?: "Player",
                avatarSeed = (m["avatarSeed"] as? Number)?.toInt() ?: 0,
                ready = m["ready"] as? Boolean ?: true,
                isHost = m["isHost"] as? Boolean ?: (rUid == hostUid)
            )
        }.orEmpty()
        val stateSeq = (data["stateSeq"] as? Number)?.toLong() ?: 0L
        @Suppress("UNCHECKED_CAST")
        val publicState = (data["publicState"] as? Map<String, Any?>).orEmpty()

        return RoomSnapshotData(
            roomCode = roomCode,
            hostUid = hostUid,
            hostName = hostName,
            mode = mode,
            status = status,
            memberUids = memberUids,
            roster = roster,
            stateSeq = stateSeq,
            publicState = publicState
        )
    }

    private fun sanitizeFirestoreMap(input: Map<String, Any?>): Map<String, Any> {
        val result = linkedMapOf<String, Any>()
        input.forEach { (k, v) ->
            val clean = sanitizeValue(v)
            if (clean != null) result[k] = clean
        }
        return result
    }

    private fun sanitizeValue(v: Any?): Any? = when (v) {
        null -> null
        is Boolean, is String, is Long, is Double -> v
        is Int -> v.toLong()
        is Float -> v.toDouble()
        is Map<*, *> -> {
            val nested = linkedMapOf<String, Any>()
            v.forEach { (nk, nv) ->
                val keyStr = nk?.toString()
                val cleanVal = sanitizeValue(nv)
                if (!keyStr.isNullOrBlank() && cleanVal != null) {
                    nested[keyStr] = cleanVal
                }
            }
            nested
        }
        is List<*> -> v.mapNotNull { sanitizeValue(it) }
        else -> v.toString()
    }
}
