package com.example.ui.components

import androidx.compose.ui.geometry.CornerRadius
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.StrokeJoin
import androidx.compose.ui.graphics.drawscope.DrawScope
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.graphics.drawscope.rotate
import com.example.ui.theme.PicoCobalt
import com.example.ui.theme.PicoCrimsonSplash
import com.example.ui.theme.PicoElectricGreen
import com.example.ui.theme.PicoGold
import com.example.ui.theme.PicoLime
import com.example.ui.theme.PicoMagenta
import com.example.ui.theme.PicoTangerine
import com.example.ui.theme.PicoTeal
import com.example.ui.theme.PicoViolet
import com.example.ui.theme.PureWhite
import kotlin.math.PI
import kotlin.math.cos
import kotlin.math.sin

// Modes 1–10 authentic Googly-Eyed Object Mascots

/** Mode 1: Truth or Dare — Winged Cupid with bow & heart-tipped arrow */
internal fun DrawScope.drawCupidMascot(w: Float, h: Float, stroke: Float, mood: MascotMood, eyeState: GooglyEyeState) {
    // Left & right feathered wings behind body
    listOf(-1f to 0.24f, 1f to 0.74f).forEach { (dir, wx) ->
        val wing = Path().apply {
            moveTo(w * 0.46f, h * 0.45f)
            quadraticTo(w * (wx - dir * 0.14f), h * 0.22f, w * (wx - dir * 0.10f), h * 0.40f)
            quadraticTo(w * (wx - dir * 0.16f), h * 0.46f, w * (wx - dir * 0.05f), h * 0.52f)
            quadraticTo(w * (wx - dir * 0.08f), h * 0.58f, w * 0.46f, h * 0.56f)
            close()
        }
        drawPath(wing, Color(0xFFFFD8E8))
        drawPath(wing, MascotInk, style = Stroke(stroke * 0.55f, join = StrokeJoin.Round))
    }

    // Golden-orange tunic body
    val body = Path().apply {
        moveTo(w * 0.34f, h * 0.34f)
        quadraticTo(w * 0.48f, h * 0.22f, w * 0.62f, h * 0.34f)
        lineTo(w * 0.66f, h * 0.76f)
        quadraticTo(w * 0.56f, h * 0.86f, w * 0.46f, h * 0.78f)
        quadraticTo(w * 0.34f, h * 0.85f, w * 0.26f, h * 0.74f)
        close()
    }
    drawPath(body, PicoGold)
    drawPath(body, MascotInk, style = Stroke(stroke * 0.78f, join = StrokeJoin.Round))

    // Wooden bow arc + bowstring
    val bowPath = Path().apply {
        moveTo(w * 0.56f, h * 0.12f)
        cubicTo(w * 0.84f, h * 0.28f, w * 0.82f, h * 0.72f, w * 0.54f, h * 0.88f)
    }
    drawPath(bowPath, MascotInk, style = Stroke(stroke * 1.1f, cap = StrokeCap.Round))
    drawPath(bowPath, Color(0xFFE59838), style = Stroke(stroke * 0.6f, cap = StrokeCap.Round))
    drawLine(MascotInk, Offset(w * 0.56f, h * 0.12f), Offset(w * 0.28f, h * 0.62f), strokeWidth = stroke * 0.35f)
    drawLine(MascotInk, Offset(w * 0.28f, h * 0.62f), Offset(w * 0.54f, h * 0.88f), strokeWidth = stroke * 0.35f)

    // Googly eyes & grin
    drawGooglyEyes(w, h, stroke, mood, eyeState, leftX = 0.40f, rightX = 0.56f, eyeY = 0.34f, eyeRadiusRatio = 0.095f)
    drawComicMouth(w, h, stroke, mood, centerX = 0.48f, mouthY = 0.49f, widthRatio = 0.18f)

    // Pink heart-tipped arrow across front
    drawLine(MascotInk, Offset(w * 0.26f, h * 0.64f), Offset(w * 0.82f, h * 0.48f), strokeWidth = stroke * 0.75f, cap = StrokeCap.Round)
    drawLine(PicoMagenta, Offset(w * 0.26f, h * 0.64f), Offset(w * 0.82f, h * 0.48f), strokeWidth = stroke * 0.42f, cap = StrokeCap.Round)
    val tip = Offset(w * 0.86f, h * 0.46f)
    val heartTip = Path().apply {
        val r = w * 0.08f
        moveTo(tip.x + r, tip.y - r * 0.2f)
        cubicTo(tip.x + r * 0.2f, tip.y - r * 1.1f, tip.x - r * 0.8f, tip.y - r * 0.4f, tip.x - r * 0.2f, tip.y + r * 0.45f)
        cubicTo(tip.x + r * 0.2f, tip.y + r * 0.9f, tip.x + r * 1.1f, tip.y + r * 0.3f, tip.x + r, tip.y - r * 0.2f)
        close()
    }
    drawPath(heartTip, PicoMagenta)
    drawPath(heartTip, MascotInk, style = Stroke(stroke * 0.5f, join = StrokeJoin.Round))

    // Holding hands
    drawArmWithGlove(Offset(w * 0.34f, h * 0.54f), Offset(w * 0.22f, h * 0.62f), Offset(w * 0.29f, h * 0.62f), PicoGold, PicoGold, stroke, w * 0.06f)
    drawArmWithGlove(Offset(w * 0.62f, h * 0.54f), Offset(w * 0.70f, h * 0.54f), Offset(w * 0.72f, h * 0.51f), PicoGold, PicoGold, stroke, w * 0.06f)
}

/** Mode 2: Wavelength — Concentric Rainbow Dial Gauge */
internal fun DrawScope.drawDialGaugeMascot(w: Float, h: Float, stroke: Float, mood: MascotMood, eyeState: GooglyEyeState) {
    val cx = w * 0.50f
    val cy = h * 0.54f
    val outerR = w * 0.35f

    drawArmWithGlove(Offset(w * 0.20f, h * 0.60f), Offset(w * 0.11f, h * 0.52f), Offset(w * 0.12f, h * 0.40f), Color(0xFFB6C2D9), PureWhite, stroke, w * 0.068f)
    drawArmWithGlove(Offset(w * 0.80f, h * 0.60f), Offset(w * 0.89f, h * 0.52f), Offset(w * 0.88f, h * 0.40f), Color(0xFFB6C2D9), PureWhite, stroke, w * 0.068f)

    // Outer silver rim
    drawCircle(Color(0xFFDCE3F0), outerR + w * 0.04f, Offset(cx, cy))
    drawCircle(MascotInk, outerR + w * 0.04f, Offset(cx, cy), style = Stroke(stroke * 0.75f))

    // Concentric rainbow bands (red, orange, yellow, green, blue, purple)
    val rings = listOf(PicoCrimsonSplash, PicoTangerine, PicoGold, PicoLime, PicoCobalt, PicoViolet)
    rings.forEachIndexed { idx, col ->
        val r = outerR * (1f - idx * 0.14f)
        drawCircle(col, r, Offset(cx, cy))
    }
    drawCircle(MascotInk, outerR, Offset(cx, cy), style = Stroke(stroke * 0.5f))

    // White tick marks around upper arc
    for (deg in 200..340 step 20) {
        val a = deg * (PI / 180.0)
        val p1 = Offset(cx + (outerR * 0.82f * cos(a)).toFloat(), cy + (outerR * 0.82f * sin(a)).toFloat())
        val p2 = Offset(cx + (outerR * 0.96f * cos(a)).toFloat(), cy + (outerR * 0.96f * sin(a)).toFloat())
        drawLine(PureWhite, p1, p2, strokeWidth = stroke * 0.36f, cap = StrokeCap.Round)
    }

    // Swinging dial needle at top
    val needleAngle = (-35f + (if (mood == MascotMood.ALERT) sin(eyeState.animPhase * 12f) * 30f else eyeState.lookX * 22f))
    rotate(needleAngle, pivot = Offset(cx, cy)) {
        drawLine(MascotInk, Offset(cx, cy), Offset(cx, cy - outerR * 0.90f), strokeWidth = stroke * 0.75f, cap = StrokeCap.Round)
        drawLine(PureWhite, Offset(cx, cy), Offset(cx, cy - outerR * 0.86f), strokeWidth = stroke * 0.36f, cap = StrokeCap.Round)
    }

    drawGooglyEyes(w, h, stroke, mood, eyeState, leftX = 0.40f, rightX = 0.60f, eyeY = 0.46f, eyeRadiusRatio = 0.115f)
    drawComicMouth(w, h, stroke, mood, centerX = 0.50f, mouthY = 0.66f, widthRatio = 0.22f)
}

/** Mode 3: Just One — Yellow Pencil with pink eraser & wood tip */
internal fun DrawScope.drawPencilMascot(w: Float, h: Float, stroke: Float, mood: MascotMood, eyeState: GooglyEyeState) {
    drawArmWithGlove(Offset(w * 0.32f, h * 0.56f), Offset(w * 0.18f, h * 0.62f), Offset(w * 0.24f, h * 0.72f), PicoGold, PureWhite, stroke, w * 0.062f)
    drawArmWithGlove(Offset(w * 0.68f, h * 0.56f), Offset(w * 0.82f, h * 0.62f), Offset(w * 0.76f, h * 0.72f), PicoGold, PureWhite, stroke, w * 0.062f)

    rotate(degrees = 10f, pivot = Offset(w * 0.50f, h * 0.50f)) {
        val left = w * 0.31f
        val bodyW = w * 0.38f
        // Pink eraser top
        drawRoundRect(Color(0xFFFF7AA2), Offset(left, h * 0.08f), Size(bodyW, h * 0.15f), CornerRadius(w * 0.12f))
        drawRoundRect(MascotInk, Offset(left, h * 0.08f), Size(bodyW, h * 0.15f), CornerRadius(w * 0.12f), style = Stroke(stroke * 0.72f))
        // Silver ferrule band
        drawRect(Color(0xFFD0D6E2), Offset(left, h * 0.19f), Size(bodyW, h * 0.08f))
        drawRect(MascotInk, Offset(left, h * 0.19f), Size(bodyW, h * 0.08f), style = Stroke(stroke * 0.65f))
        // Yellow wooden body
        drawRect(PicoGold, Offset(left, h * 0.27f), Size(bodyW, h * 0.44f))
        drawLine(Color(0xFFE09F00), Offset(left + bodyW * 0.33f, h * 0.27f), Offset(left + bodyW * 0.33f, h * 0.71f), strokeWidth = stroke * 0.35f)
        drawLine(Color(0xFFE09F00), Offset(left + bodyW * 0.67f, h * 0.27f), Offset(left + bodyW * 0.67f, h * 0.71f), strokeWidth = stroke * 0.35f)
        drawRect(MascotInk, Offset(left, h * 0.27f), Size(bodyW, h * 0.44f), style = Stroke(stroke * 0.75f))
        // Sharpened wood cone & graphite tip
        val cone = Path().apply {
            moveTo(left, h * 0.71f)
            lineTo(left + bodyW, h * 0.71f)
            lineTo(w * 0.50f, h * 0.92f)
            close()
        }
        drawPath(cone, Color(0xFFF3C68F))
        drawPath(cone, MascotInk, style = Stroke(stroke * 0.75f, join = StrokeJoin.Round))
        val lead = Path().apply {
            moveTo(w * 0.44f, h * 0.84f)
            lineTo(w * 0.56f, h * 0.84f)
            lineTo(w * 0.50f, h * 0.92f)
            close()
        }
        drawPath(lead, MascotInk)
    }

    drawGooglyEyes(w, h, stroke, mood, eyeState, leftX = 0.41f, rightX = 0.59f, eyeY = 0.42f, eyeRadiusRatio = 0.105f)
    drawComicMouth(w, h, stroke, mood, centerX = 0.49f, mouthY = 0.57f, widthRatio = 0.19f)
}

/** Mode 4: Monikers — White Theater Mask with ribbons & winking eye */
internal fun DrawScope.drawTheaterMaskMascot(w: Float, h: Float, stroke: Float, mood: MascotMood, eyeState: GooglyEyeState) {
    // Yellow & coral ribbons behind mask
    val leftRibbon = Path().apply {
        moveTo(w * 0.20f, h * 0.48f)
        quadraticTo(w * 0.04f, h * 0.56f, w * 0.12f, h * 0.88f)
        lineTo(w * 0.22f, h * 0.78f)
        quadraticTo(w * 0.18f, h * 0.62f, w * 0.26f, h * 0.58f)
        close()
    }
    val rightRibbon = Path().apply {
        moveTo(w * 0.80f, h * 0.44f)
        quadraticTo(w * 0.96f, h * 0.54f, w * 0.88f, h * 0.84f)
        lineTo(w * 0.78f, h * 0.76f)
        quadraticTo(w * 0.82f, h * 0.58f, w * 0.74f, h * 0.54f)
        close()
    }
    drawPath(leftRibbon, PicoGold)
    drawPath(leftRibbon, MascotInk, style = Stroke(stroke * 0.62f, join = StrokeJoin.Round))
    drawPath(rightRibbon, PicoCrimsonSplash)
    drawPath(rightRibbon, MascotInk, style = Stroke(stroke * 0.62f, join = StrokeJoin.Round))

    rotate(degrees = -5f, pivot = Offset(w * 0.50f, h * 0.50f)) {
        val mask = Path().apply {
            moveTo(w * 0.16f, h * 0.22f)
            quadraticTo(w * 0.50f, h * 0.26f, w * 0.84f, h * 0.16f)
            cubicTo(w * 0.86f, h * 0.62f, w * 0.72f, h * 0.88f, w * 0.50f, h * 0.90f)
            cubicTo(w * 0.26f, h * 0.88f, w * 0.14f, h * 0.60f, w * 0.16f, h * 0.22f)
            close()
        }
        drawPath(mask, PureWhite)
        drawPath(mask, MascotInk, style = Stroke(stroke * 0.88f, join = StrokeJoin.Round))
    }

    drawOval(Color(0xFFFF8AA1).copy(alpha = 0.68f), Offset(w * 0.24f, h * 0.55f), Size(w * 0.11f, h * 0.06f))
    drawOval(Color(0xFFFF8AA1).copy(alpha = 0.68f), Offset(w * 0.65f, h * 0.53f), Size(w * 0.11f, h * 0.06f))

    drawGooglyEyes(w, h, stroke, mood, eyeState, leftX = 0.37f, rightX = 0.63f, eyeY = 0.43f, eyeRadiusRatio = 0.118f, winkRight = true)
    drawComicMouth(w, h, stroke, mood, centerX = 0.50f, mouthY = 0.64f, widthRatio = 0.28f)
}

/** Mode 5: Telestrations — Red Crayon with zig-zag bands & silly tongue */
internal fun DrawScope.drawCrayonMascot(w: Float, h: Float, stroke: Float, mood: MascotMood, eyeState: GooglyEyeState) {
    drawArmWithGlove(Offset(w * 0.32f, h * 0.58f), Offset(w * 0.14f, h * 0.52f), Offset(w * 0.14f, h * 0.40f), PicoCrimsonSplash, PicoCrimsonSplash, stroke, w * 0.055f)
    drawArmWithGlove(Offset(w * 0.68f, h * 0.58f), Offset(w * 0.86f, h * 0.52f), Offset(w * 0.86f, h * 0.40f), PicoCrimsonSplash, PicoCrimsonSplash, stroke, w * 0.055f)

    val tip = Path().apply {
        moveTo(w * 0.43f, h * 0.10f)
        lineTo(w * 0.57f, h * 0.10f)
        lineTo(w * 0.66f, h * 0.28f)
        lineTo(w * 0.34f, h * 0.28f)
        close()
    }
    drawPath(tip, PicoGold)
    drawPath(tip, MascotInk, style = Stroke(stroke * 0.72f, join = StrokeJoin.Round))

    drawRoundRect(PicoCrimsonSplash, Offset(w * 0.32f, h * 0.27f), Size(w * 0.36f, h * 0.63f), CornerRadius(w * 0.06f))
    drawRect(Color(0xFFFF8A3D), Offset(w * 0.32f, h * 0.31f), Size(w * 0.36f, h * 0.06f))
    drawRect(Color(0xFFFF8A3D), Offset(w * 0.32f, h * 0.76f), Size(w * 0.36f, h * 0.06f))
    drawLine(MascotInk, Offset(w * 0.32f, h * 0.33f), Offset(w * 0.68f, h * 0.33f), strokeWidth = stroke * 0.52f)
    drawLine(MascotInk, Offset(w * 0.32f, h * 0.78f), Offset(w * 0.68f, h * 0.78f), strokeWidth = stroke * 0.52f)
    drawRoundRect(MascotInk, Offset(w * 0.32f, h * 0.27f), Size(w * 0.36f, h * 0.63f), CornerRadius(w * 0.06f), style = Stroke(stroke * 0.78f))

    drawGooglyEyes(w, h, stroke, mood, eyeState, leftX = 0.41f, rightX = 0.59f, eyeY = 0.48f, eyeRadiusRatio = 0.105f)
    drawComicMouth(w, h, stroke, mood, centerX = 0.50f, mouthY = 0.64f, widthRatio = 0.20f, style = MascotMouthStyle.SILLY_TONGUE)
}

/** Mode 6: Decrypto — Purple Walkie-Talkie with antenna, keypad & sweat */
internal fun DrawScope.drawWalkieTalkieMascot(w: Float, h: Float, stroke: Float, mood: MascotMood, eyeState: GooglyEyeState) {
    drawArmWithGlove(Offset(w * 0.27f, h * 0.64f), Offset(w * 0.12f, h * 0.72f), Offset(w * 0.14f, h * 0.80f), PicoViolet, PicoViolet, stroke, w * 0.055f)
    drawArmWithGlove(Offset(w * 0.73f, h * 0.60f), Offset(w * 0.86f, h * 0.58f), Offset(w * 0.88f, h * 0.52f), PicoViolet, PicoViolet, stroke, w * 0.055f)

    // Antenna + top knobs
    val antenna = Path().apply {
        moveTo(w * 0.31f, h * 0.28f)
        lineTo(w * 0.26f, h * 0.10f)
        lineTo(w * 0.34f, h * 0.10f)
        lineTo(w * 0.38f, h * 0.28f)
        close()
    }
    drawPath(antenna, Color(0xFF7B4DFF))
    drawPath(antenna, MascotInk, style = Stroke(stroke * 0.65f, join = StrokeJoin.Round))
    drawRoundRect(Color(0xFF7B4DFF), Offset(w * 0.56f, h * 0.18f), Size(w * 0.14f, h * 0.10f), CornerRadius(w * 0.04f))
    drawRoundRect(MascotInk, Offset(w * 0.56f, h * 0.18f), Size(w * 0.14f, h * 0.10f), CornerRadius(w * 0.04f), style = Stroke(stroke * 0.6f))

    // Purple chassis
    drawRoundRect(PicoViolet, Offset(w * 0.25f, h * 0.26f), Size(w * 0.50f, h * 0.64f), CornerRadius(w * 0.13f))
    drawRoundRect(MascotInk, Offset(w * 0.25f, h * 0.26f), Size(w * 0.50f, h * 0.64f), CornerRadius(w * 0.13f), style = Stroke(stroke * 0.82f))
    // Side PTT button
    drawRoundRect(Color(0xFF6B53A8), Offset(w * 0.20f, h * 0.38f), Size(w * 0.07f, h * 0.16f), CornerRadius(w * 0.03f))
    drawRoundRect(MascotInk, Offset(w * 0.20f, h * 0.38f), Size(w * 0.07f, h * 0.16f), CornerRadius(w * 0.03f), style = Stroke(stroke * 0.55f))

    // Keypad buttons at bottom
    for (r in 0..1) {
        for (c in 0..2) {
            drawRoundRect(
                Color(0xFF9E8AD4),
                Offset(w * (0.34f + c * 0.115f), h * (0.70f + r * 0.075f)),
                Size(w * 0.088f, h * 0.052f),
                CornerRadius(w * 0.018f)
            )
            drawRoundRect(
                MascotInk,
                Offset(w * (0.34f + c * 0.115f), h * (0.70f + r * 0.075f)),
                Size(w * 0.088f, h * 0.052f),
                CornerRadius(w * 0.018f),
                style = Stroke(stroke * 0.36f)
            )
        }
    }

    drawGooglyEyes(w, h, stroke, mood, eyeState, leftX = 0.40f, rightX = 0.60f, eyeY = 0.42f, eyeRadiusRatio = 0.102f)
    drawComicMouth(w, h, stroke, mood, centerX = 0.50f, mouthY = 0.58f, widthRatio = 0.20f, style = MascotMouthStyle.WORRIED_WOBBLE)
    drawSweatDrops(w, h, stroke, intensity = if (mood == MascotMood.ALERT) 1.2f else 0.75f)
}

/** Mode 7: Secret Council — Crowned Parchment Scroll with red wax seal */
internal fun DrawScope.drawScrollMascot(w: Float, h: Float, stroke: Float, mood: MascotMood, eyeState: GooglyEyeState) {
    // Parchment body
    val scrollBody = Path().apply {
        moveTo(w * 0.26f, h * 0.34f)
        lineTo(w * 0.74f, h * 0.34f)
        lineTo(w * 0.72f, h * 0.80f)
        lineTo(w * 0.28f, h * 0.80f)
        close()
    }
    drawPath(scrollBody, Color(0xFFF6DFB0))
    drawPath(scrollBody, MascotInk, style = Stroke(stroke * 0.78f, join = StrokeJoin.Round))

    // Top & bottom curled scroll rolls
    drawRoundRect(Color(0xFFECC987), Offset(w * 0.21f, h * 0.28f), Size(w * 0.58f, h * 0.11f), CornerRadius(w * 0.055f))
    drawRoundRect(MascotInk, Offset(w * 0.21f, h * 0.28f), Size(w * 0.58f, h * 0.11f), CornerRadius(w * 0.055f), style = Stroke(stroke * 0.72f))
    drawRoundRect(Color(0xFFECC987), Offset(w * 0.22f, h * 0.76f), Size(w * 0.56f, h * 0.11f), CornerRadius(w * 0.055f))
    drawRoundRect(MascotInk, Offset(w * 0.22f, h * 0.76f), Size(w * 0.56f, h * 0.11f), CornerRadius(w * 0.055f), style = Stroke(stroke * 0.72f))

    // Red wax seal & ribbons
    val ribbonLeft = Path().apply {
        moveTo(w * 0.37f, h * 0.82f); lineTo(w * 0.34f, h * 0.93f); lineTo(w * 0.40f, h * 0.89f); close()
    }
    val ribbonRight = Path().apply {
        moveTo(w * 0.43f, h * 0.82f); lineTo(w * 0.46f, h * 0.93f); lineTo(w * 0.40f, h * 0.89f); close()
    }
    drawPath(ribbonLeft, PicoCrimsonSplash)
    drawPath(ribbonRight, PicoCrimsonSplash)
    drawCircle(PicoCrimsonSplash, w * 0.062f, Offset(w * 0.40f, h * 0.81f))
    drawCircle(MascotInk, w * 0.062f, Offset(w * 0.40f, h * 0.81f), style = Stroke(stroke * 0.52f))

    // Royal gemmed gold crown perched on top
    val crown = Path().apply {
        moveTo(w * 0.34f, h * 0.28f)
        lineTo(w * 0.30f, h * 0.13f)
        lineTo(w * 0.42f, h * 0.20f)
        lineTo(w * 0.50f, h * 0.09f)
        lineTo(w * 0.58f, h * 0.20f)
        lineTo(w * 0.70f, h * 0.13f)
        lineTo(w * 0.66f, h * 0.28f)
        close()
    }
    drawPath(crown, PicoGold)
    drawPath(crown, MascotInk, style = Stroke(stroke * 0.72f, join = StrokeJoin.Round))
    drawCircle(PicoCrimsonSplash, w * 0.025f, Offset(w * 0.50f, h * 0.21f))
    drawCircle(PicoLime, w * 0.018f, Offset(w * 0.39f, h * 0.23f))
    drawCircle(PicoLime, w * 0.018f, Offset(w * 0.61f, h * 0.23f))

    // Clasped scheming hands
    drawArmWithGlove(Offset(w * 0.29f, h * 0.64f), Offset(w * 0.38f, h * 0.72f), Offset(w * 0.46f, h * 0.69f), Color(0xFFF6DFB0), Color(0xFFF6DFB0), stroke, w * 0.052f)
    drawArmWithGlove(Offset(w * 0.71f, h * 0.64f), Offset(w * 0.62f, h * 0.72f), Offset(w * 0.54f, h * 0.69f), Color(0xFFF6DFB0), Color(0xFFF6DFB0), stroke, w * 0.052f)

    drawGooglyEyes(w, h, stroke, mood, eyeState, leftX = 0.40f, rightX = 0.60f, eyeY = 0.46f, eyeRadiusRatio = 0.105f, angryBrows = true)
    drawComicMouth(w, h, stroke, mood, centerX = 0.50f, mouthY = 0.60f, widthRatio = 0.22f)
}

/** Mode 8: Mystery Heist — Magnifying Glass Detective tipping black fedora */
internal fun DrawScope.drawMagnifyingGlassMascot(w: Float, h: Float, stroke: Float, mood: MascotMood, eyeState: GooglyEyeState) {
    // Wooden handle at bottom-left
    rotate(degrees = 20f, pivot = Offset(w * 0.44f, h * 0.72f)) {
        drawRoundRect(Color(0xFF7A4424), Offset(w * 0.36f, h * 0.72f), Size(w * 0.11f, h * 0.22f), CornerRadius(w * 0.04f))
        drawRoundRect(MascotInk, Offset(w * 0.36f, h * 0.72f), Size(w * 0.11f, h * 0.22f), CornerRadius(w * 0.04f), style = Stroke(stroke * 0.68f))
    }

    drawArmWithGlove(Offset(w * 0.24f, h * 0.54f), Offset(w * 0.10f, h * 0.44f), Offset(w * 0.18f, h * 0.32f), Color(0xFFB5C0D4), PureWhite, stroke, w * 0.068f)
    drawArmWithGlove(Offset(w * 0.76f, h * 0.56f), Offset(w * 0.88f, h * 0.66f), Offset(w * 0.80f, h * 0.74f), Color(0xFFB5C0D4), PureWhite, stroke, w * 0.068f)

    // Silver rim + blue-tinted lens
    val lensCenter = Offset(w * 0.51f, h * 0.51f)
    drawCircle(Color(0xFFB8C4D8), w * 0.29f, lensCenter)
    drawCircle(MascotInk, w * 0.29f, lensCenter, style = Stroke(stroke * 0.78f))
    drawCircle(Color(0xFFD5EDFF), w * 0.23f, lensCenter)
    drawCircle(MascotInk, w * 0.23f, lensCenter, style = Stroke(stroke * 0.52f))

    // Detective black fedora with red band
    rotate(degrees = -10f, pivot = Offset(w * 0.50f, h * 0.26f)) {
        val crown = Path().apply {
            moveTo(w * 0.28f, h * 0.30f)
            lineTo(w * 0.36f, h * 0.10f)
            quadraticTo(w * 0.50f, h * 0.14f, w * 0.64f, h * 0.10f)
            lineTo(w * 0.72f, h * 0.30f)
            close()
        }
        drawPath(crown, Color(0xFF282B36))
        drawPath(crown, MascotInk, style = Stroke(stroke * 0.68f, join = StrokeJoin.Round))
        drawRect(PicoCrimsonSplash, Offset(w * 0.30f, h * 0.23f), Size(w * 0.40f, h * 0.055f))
        drawOval(Color(0xFF282B36), Offset(w * 0.18f, h * 0.26f), Size(w * 0.64f, h * 0.09f))
        drawOval(MascotInk, Offset(w * 0.18f, h * 0.26f), Size(w * 0.64f, h * 0.09f), style = Stroke(stroke * 0.65f))
    }

    drawGooglyEyes(w, h, stroke, mood, eyeState, leftX = 0.42f, rightX = 0.60f, eyeY = 0.47f, eyeRadiusRatio = 0.095f, squintRight = true)
    drawComicMouth(w, h, stroke, mood, centerX = 0.51f, mouthY = 0.62f, widthRatio = 0.20f)
}

/** Mode 9: So Clover! — Cheerful Four-Leaf Green Clover with curved stem */
internal fun DrawScope.drawCloverMascot(w: Float, h: Float, stroke: Float, mood: MascotMood, eyeState: GooglyEyeState) {
    // Stem
    val stem = Path().apply {
        moveTo(w * 0.50f, h * 0.70f)
        quadraticTo(w * 0.53f, h * 0.84f, w * 0.58f, h * 0.94f)
    }
    drawPath(stem, MascotInk, style = Stroke(stroke * 1.1f, cap = StrokeCap.Round))
    drawPath(stem, PicoElectricGreen, style = Stroke(stroke * 0.55f, cap = StrokeCap.Round))

    drawArmWithGlove(Offset(w * 0.22f, h * 0.54f), Offset(w * 0.12f, h * 0.48f), Offset(w * 0.10f, h * 0.38f), PicoLime, PicoLime, stroke, w * 0.055f)
    drawArmWithGlove(Offset(w * 0.78f, h * 0.54f), Offset(w * 0.88f, h * 0.48f), Offset(w * 0.90f, h * 0.38f), PicoLime, PicoLime, stroke, w * 0.055f)

    // Four lush clover leaves
    val offsets = listOf(
        Offset(w * 0.34f, h * 0.33f),
        Offset(w * 0.66f, h * 0.33f),
        Offset(w * 0.34f, h * 0.63f),
        Offset(w * 0.66f, h * 0.63f)
    )
    val leafR = w * 0.21f
    offsets.forEach { c ->
        drawCircle(MascotInk, leafR + stroke * 0.52f, c)
    }
    offsets.forEach { c ->
        drawCircle(PicoElectricGreen, leafR, c)
    }
    drawCircle(PicoElectricGreen, w * 0.20f, Offset(w * 0.50f, h * 0.48f))
    drawGlossHighlight(Offset(w * 0.30f, h * 0.23f), w * 0.06f, w * 0.03f)
    drawGlossHighlight(Offset(w * 0.68f, h * 0.23f), w * 0.06f, w * 0.03f)

    drawGooglyEyes(w, h, stroke, mood, eyeState, leftX = 0.39f, rightX = 0.61f, eyeY = 0.46f, eyeRadiusRatio = 0.11f)
    drawComicMouth(w, h, stroke, mood, centerX = 0.50f, mouthY = 0.63f, widthRatio = 0.22f)
}

/** Mode 10: Deep Talks — Hanging Golden Glass Lantern with warm heavy-lidded eyes */
internal fun DrawScope.drawLanternMascot(w: Float, h: Float, stroke: Float, mood: MascotMood, eyeState: GooglyEyeState) {
    // Braided hanging rope & top hook
    drawLine(Color(0xFFC88C54), Offset(w * 0.50f, h * 0.04f), Offset(w * 0.50f, h * 0.18f), strokeWidth = stroke * 0.9f, cap = StrokeCap.Round)
    drawCircle(MascotInk, w * 0.065f, Offset(w * 0.50f, h * 0.20f), style = Stroke(stroke * 0.62f))

    // Purple top cap & base
    val cap = Path().apply {
        moveTo(w * 0.26f, h * 0.36f)
        quadraticTo(w * 0.50f, h * 0.16f, w * 0.74f, h * 0.36f)
        close()
    }
    drawPath(cap, PicoViolet)
    drawPath(cap, MascotInk, style = Stroke(stroke * 0.78f, join = StrokeJoin.Round))

    // Glowing golden lantern glass body
    drawCircle(PicoGold.copy(alpha = 0.24f), w * 0.36f, Offset(w * 0.50f, h * 0.56f))
    drawRoundRect(Color(0xFFFFD54F), Offset(w * 0.27f, h * 0.35f), Size(w * 0.46f, h * 0.42f), CornerRadius(w * 0.10f))
    drawRoundRect(MascotInk, Offset(w * 0.27f, h * 0.35f), Size(w * 0.46f, h * 0.42f), CornerRadius(w * 0.10f), style = Stroke(stroke * 0.78f))

    // Lantern vertical frame bars & bottom base
    drawRoundRect(PicoViolet, Offset(w * 0.23f, h * 0.74f), Size(w * 0.54f, h * 0.10f), CornerRadius(w * 0.05f))
    drawRoundRect(MascotInk, Offset(w * 0.23f, h * 0.74f), Size(w * 0.54f, h * 0.10f), CornerRadius(w * 0.05f), style = Stroke(stroke * 0.72f))

    drawCircle(Color(0xFFFF7A9A).copy(alpha = 0.6f), w * 0.05f, Offset(w * 0.34f, h * 0.62f))
    drawCircle(Color(0xFFFF7A9A).copy(alpha = 0.6f), w * 0.05f, Offset(w * 0.66f, h * 0.62f))

    drawGooglyEyes(w, h, stroke, mood, eyeState, leftX = 0.41f, rightX = 0.59f, eyeY = 0.51f, eyeRadiusRatio = 0.095f, heavyLids = true)
    drawComicMouth(w, h, stroke, mood, centerX = 0.50f, mouthY = 0.65f, widthRatio = 0.17f, style = MascotMouthStyle.SOFT_SMILE)
    draw4PointSparkle(w * 0.84f, h * 0.26f, w * 0.06f, PicoGold, stroke)
}
