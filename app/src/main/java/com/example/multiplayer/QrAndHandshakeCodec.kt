package com.example.multiplayer

import android.graphics.Bitmap
import android.graphics.Color as AndroidColor
import android.util.Base64
import androidx.compose.ui.graphics.ImageBitmap
import androidx.compose.ui.graphics.asImageBitmap
import com.google.zxing.BarcodeFormat
import com.google.zxing.EncodeHintType
import com.google.zxing.qrcode.QRCodeWriter
import com.squareup.moshi.JsonClass
import com.squareup.moshi.Moshi
import com.squareup.moshi.kotlin.reflect.KotlinJsonAdapterFactory
import java.io.ByteArrayInputStream
import java.io.ByteArrayOutputStream
import java.util.zip.GZIPInputStream
import java.util.zip.GZIPOutputStream
import kotlin.random.Random

@JsonClass(generateAdapter = true)
data class IceCandidateJson(
    val sdpMid: String,
    val sdpMLineIndex: Int,
    val sdp: String
)

@JsonClass(generateAdapter = true)
data class HotspotHandshakePayload(
    val v: Int = 1,
    val kind: String, // "OFFER" or "ANSWER"
    val slotId: String,
    val roomCode: String,
    val mode: String,
    val senderName: String,
    val senderId: String,
    val sdp: String,
    val ice: List<IceCandidateJson> = emptyList()
)

object QrAndHandshakeCodec {
    const val OFFER_PREFIX = "DGHO1:"
    const val ANSWER_PREFIX = "DGHA1:"
    const val ROOM_QR_PREFIX = "DGROOM1:"

    private val moshi: Moshi = Moshi.Builder()
        .addLast(KotlinJsonAdapterFactory())
        .build()

    private val handshakeAdapter = moshi.adapter(HotspotHandshakePayload::class.java)

    private const val CODE_ALPHABET = "ABCDEFGHJKLMNPQRSTUVWXYZ23456789"

    fun generateFourLetterRoomCode(random: Random = Random.Default): String {
        return buildString(4) {
            repeat(4) {
                append(CODE_ALPHABET[random.nextInt(CODE_ALPHABET.length)])
            }
        }
    }

    fun normalizeRoomCode(raw: String): String {
        val cleaned = raw.trim()
            .uppercase()
            .removePrefix(ROOM_QR_PREFIX)
            .filter { it in 'A'..'Z' || it in '0'..'9' }
        return cleaned.take(4)
    }

    fun encodeOnlineRoomQr(roomCode: String): String =
        "$ROOM_QR_PREFIX${normalizeRoomCode(roomCode)}"

    fun encodeHandshake(payload: HotspotHandshakePayload): String {
        val json = handshakeAdapter.toJson(payload)
        val compressed = gzip(json.toByteArray(Charsets.UTF_8))
        val b64 = Base64.encodeToString(compressed, Base64.URL_SAFE or Base64.NO_PADDING or Base64.NO_WRAP)
        val prefix = if (payload.kind == "OFFER") OFFER_PREFIX else ANSWER_PREFIX
        return "$prefix$b64"
    }

    fun decodeHandshake(rawInput: String): Result<HotspotHandshakePayload> = runCatching {
        val trimmed = rawInput.trim()
        val expectedKind: String
        val body: String
        when {
            trimmed.startsWith(OFFER_PREFIX) -> {
                expectedKind = "OFFER"
                body = trimmed.removePrefix(OFFER_PREFIX)
            }
            trimmed.startsWith(ANSWER_PREFIX) -> {
                expectedKind = "ANSWER"
                body = trimmed.removePrefix(ANSWER_PREFIX)
            }
            else -> throw IllegalArgumentException("Unrecognized Deep Game hotspot handshake code")
        }
        val compressed = Base64.decode(body, Base64.URL_SAFE or Base64.NO_PADDING or Base64.NO_WRAP)
        val json = gunzip(compressed).toString(Charsets.UTF_8)
        val decoded = handshakeAdapter.fromJson(json)
            ?: throw IllegalArgumentException("Corrupted handshake data")
        require(decoded.kind == expectedKind) { "Mismatched handshake kind" }
        decoded
    }

    fun generateQrBitmap(content: String, sizePx: Int = 520): ImageBitmap? = runCatching {
        if (content.isBlank()) return null
        val hints = mapOf(
            EncodeHintType.MARGIN to 1,
            EncodeHintType.CHARACTER_SET to "UTF-8"
        )
        val matrix = QRCodeWriter().encode(content, BarcodeFormat.QR_CODE, sizePx, sizePx, hints)
        val width = matrix.width
        val height = matrix.height
        val pixels = IntArray(width * height)
        for (y in 0 until height) {
            val offset = y * width
            for (x in 0 until width) {
                pixels[offset + x] = if (matrix.get(x, y)) AndroidColor.BLACK else AndroidColor.WHITE
            }
        }
        val bitmap = Bitmap.createBitmap(width, height, Bitmap.Config.ARGB_8888)
        bitmap.setPixels(pixels, 0, width, 0, 0, width, height)
        bitmap.asImageBitmap()
    }.getOrNull()

    private fun gzip(data: ByteArray): ByteArray {
        val bos = ByteArrayOutputStream()
        GZIPOutputStream(bos).use { it.write(data) }
        return bos.toByteArray()
    }

    private fun gunzip(data: ByteArray): ByteArray {
        GZIPInputStream(ByteArrayInputStream(data)).use { gis ->
            return gis.readBytes()
        }
    }
}
