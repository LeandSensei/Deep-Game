package com.example.multiplayer

import android.graphics.Bitmap
import android.graphics.Color as AndroidColor
import androidx.compose.ui.graphics.ImageBitmap
import androidx.compose.ui.graphics.asImageBitmap
import com.google.zxing.BarcodeFormat
import com.google.zxing.EncodeHintType
import com.google.zxing.qrcode.QRCodeWriter
import kotlin.random.Random

data class LanInviteQrPayload(
    val hostIp: String,
    val port: Int,
    val roomCode: String
)

object QrAndHandshakeCodec {
    const val LAN_URI_SCHEME = "deepgame://"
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
            .filter { it in 'A'..'Z' || it in '0'..'9' }
        return cleaned.take(4)
    }

    fun encodeLanInviteQr(hostIp: String, port: Int, roomCode: String): String =
        "$LAN_URI_SCHEME${hostIp.trim()}:$port/${normalizeRoomCode(roomCode)}"

    fun decodeLanInviteQr(rawInput: String): Result<LanInviteQrPayload> = runCatching {
        val trimmed = rawInput.trim()
        require(trimmed.startsWith(LAN_URI_SCHEME, ignoreCase = true)) {
            "Scan the Host's Deep Game LAN QR code (deepgame://ip:port/CODE)"
        }
        val body = trimmed.substring(LAN_URI_SCHEME.length)
        val slashIdx = body.indexOf('/')
        require(slashIdx > 0) { "Invalid Deep Game QR format" }

        val hostPortPart = body.substring(0, slashIdx)
        val codePart = normalizeRoomCode(body.substring(slashIdx + 1))
        require(codePart.length == 4) { "Invalid 4-letter Room Code in QR" }

        val colonIdx = hostPortPart.lastIndexOf(':')
        val ip = if (colonIdx > 0) hostPortPart.substring(0, colonIdx).trim() else hostPortPart.trim()
        val port = if (colonIdx > 0) hostPortPart.substring(colonIdx + 1).toIntOrNull() ?: 8989 else 8989
        require(ip.isNotBlank()) { "Missing Host IP in QR" }

        LanInviteQrPayload(hostIp = ip, port = port, roomCode = codePart)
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
}
