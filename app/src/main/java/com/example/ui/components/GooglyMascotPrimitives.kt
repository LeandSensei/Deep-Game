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
import com.example.ui.theme.BrandSkyBlue
import com.example.ui.theme.ComicInk
import com.example.ui.theme.PicoAmber
import com.example.ui.theme.PicoCobalt
import com.example.ui.theme.PicoCrimsonSplash
import com.example.ui.theme.PicoGold
import com.example.ui.theme.PicoLime
import com.example.ui.theme.PicoMagenta
import com.example.ui.theme.PicoViolet
import com.example.ui.theme.PureWhite
import kotlin.math.PI
import kotlin.math.cos
import kotlin.math.sin

internal val MascotInk = ComicInk
internal val MascotTearCyan = BrandSkyBlue

internal data class GooglyEyeState(
    val lookX: Float = 0f,
    val lookY: Float = 0f,
    val isBlinking: Boolean = false,
    val tensionLevel: Float = 0f,
    val animPhase: Float = 0f
)

internal enum class MascotMouthStyle {
    BUCK_TOOTH_GRIN,
    OPEN_GASP,
    WORRIED_WOBBLE,
    SLY_SMIRK,
    SILLY_TONGUE,
    SOFT_SMILE
}

internal fun DrawScope.drawGooglyEyes(
    w: Float,
    h: Float,
    stroke: Float,
    mood: MascotMood,
    eyeState: GooglyEyeState,
    leftX: Float = 0.39f,
    rightX: Float = 0.61f,
    eyeY: Float = 0.45f,
    eyeRadiusRatio: Float = 0.125f,
    leftScale: Float = 1.0f,
    rightScale: Float = 1.0f,
    winkRight: Boolean = false,
    squintRight: Boolean = false,
    heavyLids: Boolean = false,
    angryBrows: Boolean = false
) {
    val lx = w * leftX
    val rx = w * rightX
    val cy = h * eyeY
    val tensionBoost = if (mood == MascotMood.ALERT) 1.14f else 1f + eyeState.tensionLevel * 0.14f
    val rL = w * eyeRadiusRatio * leftScale * tensionBoost
    val rR = w * eyeRadiusRatio * rightScale * tensionBoost
    val eyeStroke = Stroke(width = stroke * 0.62f, cap = StrokeCap.Round, join = StrokeJoin.Round)

    if (eyeState.isBlinking && mood != MascotMood.COVERING_EYES && mood != MascotMood.ALERT) {
        drawLine(MascotInk, Offset(lx - rL * 0.85f, cy), Offset(lx + rL * 0.85f, cy), strokeWidth = stroke * 0.68f, cap = StrokeCap.Round)
        drawLine(MascotInk, Offset(rx - rR * 0.85f, cy), Offset(rx + rR * 0.85f, cy), strokeWidth = stroke * 0.68f, cap = StrokeCap.Round)
        return
    }

    // Eyebrows
    val browLift = when (mood) {
        MascotMood.ALERT -> -w * 0.025f
        MascotMood.CELEBRATING -> -w * 0.02f
        MascotMood.SAD -> w * 0.01f
        else -> 0f
    }
    val browStroke = Stroke(width = stroke * 0.72f, cap = StrokeCap.Round)
    val leftBrowSlope = when {
        angryBrows -> 0.03f
        mood == MascotMood.SAD || mood == MascotMood.ALERT -> -0.028f
        else -> -0.012f
    }
    val rightBrowSlope = when {
        angryBrows -> -0.03f
        mood == MascotMood.SAD || mood == MascotMood.ALERT -> 0.028f
        else -> 0.012f
    }
    drawLine(
        MascotInk,
        Offset(lx - rL * 0.85f, cy - rL * 1.15f + browLift - w * leftBrowSlope),
        Offset(lx + rL * 0.75f, cy - rL * 1.25f + browLift + w * leftBrowSlope),
        strokeWidth = browStroke.width,
        cap = StrokeCap.Round
    )
    drawLine(
        MascotInk,
        Offset(rx - rR * 0.75f, cy - rR * 1.25f + browLift + w * rightBrowSlope),
        Offset(rx + rR * 0.85f, cy - rR * 1.15f + browLift - w * rightBrowSlope),
        strokeWidth = browStroke.width,
        cap = StrokeCap.Round
    )

    // Left eye
    drawGooglyEyeball(
        cx = lx,
        cy = cy,
        radius = rL,
        pupilOffsetX = eyeState.lookX * rL * 0.34f,
        pupilOffsetY = eyeState.lookY * rL * 0.28f,
        stroke = stroke,
        heavyLid = heavyLids || mood == MascotMood.WARM,
        tinyPupil = mood == MascotMood.ALERT || eyeState.tensionLevel > 0.6f
    )

    // Right eye (supports wink "<", half-squint, or googly)
    when {
        winkRight && mood != MascotMood.ALERT && mood != MascotMood.SAD -> {
            val winkPath = Path().apply {
                moveTo(rx + rR * 0.82f, cy - rR * 0.65f)
                lineTo(rx - rR * 0.78f, cy)
                lineTo(rx + rR * 0.82f, cy + rR * 0.65f)
            }
            drawPath(winkPath, MascotInk, style = Stroke(width = stroke * 0.74f, cap = StrokeCap.Round, join = StrokeJoin.Round))
        }
        squintRight && mood != MascotMood.ALERT -> {
            drawOval(PureWhite, Offset(rx - rR * 0.92f, cy - rR * 0.48f), Size(rR * 1.84f, rR * 0.96f))
            drawOval(MascotInk, Offset(rx - rR * 0.92f, cy - rR * 0.48f), Size(rR * 1.84f, rR * 0.96f), style = eyeStroke)
            drawCircle(MascotInk, rR * 0.28f, Offset(rx - rR * 0.08f, cy))
        }
        else -> {
            drawGooglyEyeball(
                cx = rx,
                cy = cy,
                radius = rR,
                pupilOffsetX = -eyeState.lookX * rR * 0.24f,
                pupilOffsetY = eyeState.lookY * rR * 0.28f,
                stroke = stroke,
                heavyLid = heavyLids || mood == MascotMood.WARM,
                tinyPupil = mood == MascotMood.ALERT || eyeState.tensionLevel > 0.6f
            )
        }
    }

    if (mood == MascotMood.COVERING_EYES) {
        drawCoveringHandsOverEyes(w, h, stroke, lx, rx, cy, rL)
    }
}

private fun DrawScope.drawGooglyEyeball(
    cx: Float,
    cy: Float,
    radius: Float,
    pupilOffsetX: Float,
    pupilOffsetY: Float,
    stroke: Float,
    heavyLid: Boolean,
    tinyPupil: Boolean
) {
    drawCircle(PureWhite, radius = radius, center = Offset(cx, cy))
    drawCircle(MascotInk, radius = radius, center = Offset(cx, cy), style = Stroke(width = stroke * 0.62f))
    val pupilR = radius * (if (tinyPupil) 0.24f else 0.36f)
    val px = cx + pupilOffsetX
    val py = cy + pupilOffsetY
    drawCircle(MascotInk, radius = pupilR, center = Offset(px, py))
    drawCircle(PureWhite, radius = pupilR * 0.32f, center = Offset(px + pupilR * 0.28f, py - pupilR * 0.30f))
    if (heavyLid) {
        drawArc(
            color = Color(0xFFFFD8A8).copy(alpha = 0.72f),
            startAngle = 180f,
            sweepAngle = 180f,
            useCenter = true,
            topLeft = Offset(cx - radius * 0.96f, cy - radius * 0.96f),
            size = Size(radius * 1.92f, radius * 1.55f)
        )
        drawLine(MascotInk, Offset(cx - radius * 0.92f, cy - radius * 0.16f), Offset(cx + radius * 0.92f, cy - radius * 0.16f), strokeWidth = stroke * 0.48f, cap = StrokeCap.Round)
    }
}

private fun DrawScope.drawCoveringHandsOverEyes(
    w: Float,
    h: Float,
    stroke: Float,
    lx: Float,
    rx: Float,
    cy: Float,
    rUnit: Float
) {
    val handW = rUnit * 1.95f
    val handH = rUnit * 2.10f
    val handY = cy - handH * 0.45f
    val leftHandX = lx - handW * 0.46f
    val rightHandX = rx - handW * 0.54f
    listOf(leftHandX to -12f, rightHandX to 12f).forEach { (hx, deg) ->
        rotate(deg, pivot = Offset(hx + handW * 0.5f, handY + handH * 0.5f)) {
            drawRoundRect(PureWhite, Offset(hx, handY), Size(handW, handH), CornerRadius(handW * 0.44f))
            drawRoundRect(MascotInk, Offset(hx, handY), Size(handW, handH), CornerRadius(handW * 0.44f), style = Stroke(width = stroke * 0.65f, join = StrokeJoin.Round))
            drawLine(MascotInk, Offset(hx + handW * 0.34f, handY + handH * 0.16f), Offset(hx + handW * 0.34f, handY + handH * 0.55f), strokeWidth = stroke * 0.35f, cap = StrokeCap.Round)
            drawLine(MascotInk, Offset(hx + handW * 0.66f, handY + handH * 0.16f), Offset(hx + handW * 0.66f, handY + handH * 0.55f), strokeWidth = stroke * 0.35f, cap = StrokeCap.Round)
        }
    }
}

internal fun DrawScope.drawComicMouth(
    w: Float,
    h: Float,
    stroke: Float,
    mood: MascotMood,
    centerX: Float = 0.50f,
    mouthY: Float = 0.66f,
    widthRatio: Float = 0.24f,
    style: MascotMouthStyle = MascotMouthStyle.BUCK_TOOTH_GRIN
) {
    val cx = w * centerX
    val cy = h * mouthY
    val mw = w * widthRatio
    val mh = h * 0.135f

    when {
        mood == MascotMood.SAD -> {
            val frown = Path().apply {
                moveTo(cx - mw * 0.52f, cy + mh * 0.45f)
                quadraticTo(cx, cy - mh * 0.35f, cx + mw * 0.52f, cy + mh * 0.45f)
                quadraticTo(cx, cy + mh * 0.10f, cx - mw * 0.52f, cy + mh * 0.45f)
                close()
            }
            drawPath(frown, MascotInk)
            drawRect(PureWhite, Offset(cx - mw * 0.20f, cy + mh * 0.05f), Size(mw * 0.14f, mh * 0.24f))
            drawRect(PureWhite, Offset(cx + mw * 0.06f, cy + mh * 0.05f), Size(mw * 0.14f, mh * 0.24f))
        }

        mood == MascotMood.ALERT || style == MascotMouthStyle.OPEN_GASP -> {
            val gasp = Path().apply {
                moveTo(cx - mw * 0.50f, cy - mh * 0.22f)
                quadraticTo(cx, cy - mh * 0.65f, cx + mw * 0.50f, cy - mh * 0.22f)
                cubicTo(cx + mw * 0.58f, cy + mh * 0.55f, cx - mw * 0.58f, cy + mh * 0.55f, cx - mw * 0.50f, cy - mh * 0.22f)
                close()
            }
            drawPath(gasp, MascotInk)
            drawOval(PicoCrimsonSplash, Offset(cx - mw * 0.26f, cy + mh * 0.10f), Size(mw * 0.52f, mh * 0.32f))
            drawRoundRect(PureWhite, Offset(cx - mw * 0.20f, cy - mh * 0.44f), Size(mw * 0.15f, mh * 0.24f), CornerRadius(3f))
            drawRoundRect(PureWhite, Offset(cx + mw * 0.05f, cy - mh * 0.44f), Size(mw * 0.15f, mh * 0.24f), CornerRadius(3f))
        }

        style == MascotMouthStyle.WORRIED_WOBBLE -> {
            val wave = Path().apply {
                moveTo(cx - mw * 0.55f, cy + mh * 0.25f)
                cubicTo(cx - mw * 0.20f, cy - mh * 0.35f, cx + mw * 0.20f, cy - mh * 0.35f, cx + mw * 0.55f, cy + mh * 0.25f)
                cubicTo(cx + mw * 0.30f, cy + mh * 0.45f, cx - mw * 0.30f, cy + mh * 0.45f, cx - mw * 0.55f, cy + mh * 0.25f)
                close()
            }
            drawPath(wave, MascotInk)
            drawOval(PicoCrimsonSplash, Offset(cx - mw * 0.20f, cy + mh * 0.05f), Size(mw * 0.40f, mh * 0.26f))
            drawRoundRect(PureWhite, Offset(cx - mw * 0.18f, cy - mh * 0.22f), Size(mw * 0.14f, mh * 0.22f), CornerRadius(2f))
            drawRoundRect(PureWhite, Offset(cx + mw * 0.04f, cy - mh * 0.22f), Size(mw * 0.14f, mh * 0.22f), CornerRadius(2f))
        }

        style == MascotMouthStyle.SILLY_TONGUE -> {
            val mouth = Path().apply {
                moveTo(cx - mw * 0.52f, cy - mh * 0.20f)
                quadraticTo(cx, cy + mh * 0.72f, cx + mw * 0.52f, cy - mh * 0.20f)
                close()
            }
            drawPath(mouth, MascotInk)
            drawOval(Color(0xFFFF6B8B), Offset(cx - mw * 0.22f, cy + mh * 0.08f), Size(mw * 0.46f, mh * 0.55f))
            drawOval(MascotInk, Offset(cx - mw * 0.22f, cy + mh * 0.08f), Size(mw * 0.46f, mh * 0.55f), style = Stroke(stroke * 0.4f))
        }

        style == MascotMouthStyle.SOFT_SMILE && mood != MascotMood.CELEBRATING -> {
            val smile = Path().apply {
                moveTo(cx - mw * 0.42f, cy)
                quadraticTo(cx, cy + mh * 0.46f, cx + mw * 0.42f, cy)
            }
            drawPath(smile, MascotInk, style = Stroke(width = stroke * 0.68f, cap = StrokeCap.Round))
        }

        else -> {
            // Buck-tooth joyful comic grin (signature Picoboom!)
            val grin = Path().apply {
                moveTo(cx - mw * 0.55f, cy - mh * 0.22f)
                quadraticTo(cx, cy - mh * 0.06f, cx + mw * 0.55f, cy - mh * 0.22f)
                cubicTo(cx + mw * 0.46f, cy + mh * 0.68f, cx - mw * 0.46f, cy + mh * 0.68f, cx - mw * 0.55f, cy - mh * 0.22f)
                close()
            }
            drawPath(grin, MascotInk)
            drawOval(PicoCrimsonSplash, Offset(cx - mw * 0.24f, cy + mh * 0.18f), Size(mw * 0.48f, mh * 0.30f))
            drawRoundRect(PureWhite, Offset(cx - mw * 0.22f, cy - mh * 0.18f), Size(mw * 0.17f, mh * 0.24f), CornerRadius(3f))
            drawRoundRect(PureWhite, Offset(cx + mw * 0.05f, cy - mh * 0.18f), Size(mw * 0.17f, mh * 0.24f), CornerRadius(3f))
        }
    }
}

internal fun DrawScope.drawArmWithGlove(
    shoulder: Offset,
    elbow: Offset,
    handCenter: Offset,
    armColor: Color,
    gloveColor: Color = PureWhite,
    stroke: Float,
    handRadius: Float
) {
    val armPath = Path().apply {
        moveTo(shoulder.x, shoulder.y)
        quadraticTo(elbow.x, elbow.y, handCenter.x, handCenter.y)
    }
    drawPath(armPath, MascotInk, style = Stroke(width = stroke * 1.45f, cap = StrokeCap.Round))
    drawPath(armPath, armColor, style = Stroke(width = stroke * 0.85f, cap = StrokeCap.Round))
    drawCircle(gloveColor, handRadius, handCenter)
    drawCircle(MascotInk, handRadius, handCenter, style = Stroke(width = stroke * 0.55f))
}

internal fun DrawScope.drawSweatDrops(w: Float, h: Float, stroke: Float, intensity: Float = 1f) {
    if (intensity <= 0f) return
    val drops = listOf(Offset(w * 0.15f, h * 0.30f) to -24f, Offset(w * 0.86f, h * 0.28f) to 24f)
    drops.forEach { (pt, angle) ->
        val r = w * 0.042f * (0.75f + intensity * 0.35f)
        rotate(angle, pt) {
            val drop = Path().apply {
                moveTo(pt.x, pt.y - r)
                cubicTo(pt.x + r * 0.8f, pt.y + r * 0.2f, pt.x + r * 0.6f, pt.y + r, pt.x, pt.y + r)
                cubicTo(pt.x - r * 0.6f, pt.y + r, pt.x - r * 0.8f, pt.y + r * 0.2f, pt.x, pt.y - r)
                close()
            }
            drawPath(drop, MascotTearCyan)
            drawPath(drop, MascotInk, style = Stroke(width = stroke * 0.4f))
        }
    }
}

internal fun DrawScope.drawVariantAccessory(
    w: Float,
    h: Float,
    stroke: Float,
    variantId: String?
) {
    if (variantId.isNullOrBlank()) return
    val lower = variantId.lowercase()
    when {
        lower.contains("multi_phone") -> {
            // Wi-Fi / multi-phone wave badge at top-right
            val cx = w * 0.84f
            val cy = h * 0.16f
            drawCircle(PicoCobalt, w * 0.095f, Offset(cx, cy))
            drawCircle(MascotInk, w * 0.095f, Offset(cx, cy), style = Stroke(stroke * 0.45f))
            drawArc(PureWhite, 215f, 110f, false, Offset(cx - w * 0.055f, cy - w * 0.045f), Size(w * 0.11f, w * 0.11f), style = Stroke(stroke * 0.38f, cap = StrokeCap.Round))
            drawCircle(PureWhite, w * 0.02f, Offset(cx, cy + w * 0.025f))
        }
        lower.contains("quick") || lower.contains("speed") || lower.contains("sprint") || lower.contains("tilt") -> {
            // Electric speed bolt badge
            val cx = w * 0.84f
            val cy = h * 0.17f
            drawCircle(PicoGold, w * 0.09f, Offset(cx, cy))
            drawCircle(MascotInk, w * 0.09f, Offset(cx, cy), style = Stroke(stroke * 0.45f))
            val bolt = Path().apply {
                moveTo(cx + w * 0.015f, cy - w * 0.05f)
                lineTo(cx - w * 0.025f, cy)
                lineTo(cx + w * 0.01f, cy)
                lineTo(cx - w * 0.015f, cy + w * 0.05f)
            }
            drawPath(bolt, MascotInk, style = Stroke(stroke * 0.42f, cap = StrokeCap.Round, join = StrokeJoin.Round))
        }
        lower.contains("black") || lower.contains("chaos") || lower.contains("high_stakes") -> {
            // Dramatic flame / dark-aura halo badge
            val cx = w * 0.84f
            val cy = h * 0.17f
            drawCircle(PicoMagenta, w * 0.095f, Offset(cx, cy))
            drawCircle(MascotInk, w * 0.095f, Offset(cx, cy), style = Stroke(stroke * 0.45f))
            val star = Path().apply {
                val r = w * 0.055f
                moveTo(cx, cy - r); quadraticTo(cx, cy, cx + r, cy); quadraticTo(cx, cy, cx, cy + r); quadraticTo(cx, cy, cx - r, cy); close()
            }
            drawPath(star, PicoGold)
        }
        lower.contains("custom") -> {
            // Custom deck sparkle badge
            val cx = w * 0.84f
            val cy = h * 0.17f
            drawCircle(PicoViolet, w * 0.09f, Offset(cx, cy))
            drawCircle(MascotInk, w * 0.09f, Offset(cx, cy), style = Stroke(stroke * 0.45f))
            drawCircle(PicoGold, w * 0.042f, Offset(cx, cy))
        }
    }
}

internal fun DrawScope.drawGlossHighlight(center: Offset, rx: Float, ry: Float, angleDeg: Float = -32f) {
    rotate(angleDeg, center) {
        drawOval(PureWhite.copy(alpha = 0.45f), Offset(center.x - rx, center.y - ry), Size(rx * 2f, ry * 2f))
    }
}

internal fun DrawScope.draw4PointSparkle(cx: Float, cy: Float, outerR: Float, color: Color, stroke: Float) {
    val p = Path().apply {
        moveTo(cx, cy - outerR)
        quadraticTo(cx, cy, cx + outerR, cy)
        quadraticTo(cx, cy, cx, cy + outerR)
        quadraticTo(cx, cy, cx - outerR, cy)
        quadraticTo(cx, cy, cx, cy - outerR)
        close()
    }
    drawPath(p, color)
    drawPath(p, MascotInk, style = Stroke(width = stroke * 0.35f, join = StrokeJoin.Round))
}

internal fun DrawScope.drawSparkHostStar(w: Float, h: Float, stroke: Float, mood: MascotMood, eyeState: GooglyEyeState) {
    val cx = w * 0.50f
    val cy = h * 0.52f
    val star = Path()
    val pts = 8
    for (i in 0 until pts) {
        val r = if (i % 2 == 0) w * 0.40f else w * 0.22f
        val a = (i * 360f / pts - 90f) * (PI / 180.0)
        val pt = Offset(cx + (r * cos(a)).toFloat(), cy + (r * sin(a)).toFloat())
        if (i == 0) star.moveTo(pt.x, pt.y) else star.lineTo(pt.x, pt.y)
    }
    star.close()
    drawArmWithGlove(Offset(w * 0.25f, h * 0.60f), Offset(w * 0.12f, h * 0.50f), Offset(w * 0.14f, h * 0.38f), PicoGold, PureWhite, stroke, w * 0.075f)
    drawArmWithGlove(Offset(w * 0.75f, h * 0.60f), Offset(w * 0.88f, h * 0.50f), Offset(w * 0.86f, h * 0.38f), PicoGold, PureWhite, stroke, w * 0.075f)
    drawPath(star, PicoGold)
    drawPath(star, MascotInk, style = Stroke(width = stroke, join = StrokeJoin.Round))
    drawCircle(PicoMagenta.copy(alpha = 0.55f), w * 0.055f, Offset(w * 0.33f, h * 0.59f))
    drawCircle(PicoMagenta.copy(alpha = 0.55f), w * 0.055f, Offset(w * 0.67f, h * 0.59f))
    drawGooglyEyes(w, h, stroke, mood, eyeState, leftX = 0.40f, rightX = 0.60f, eyeY = 0.48f, eyeRadiusRatio = 0.105f, winkRight = mood == MascotMood.CELEBRATING)
    drawComicMouth(w, h, stroke, mood, centerX = 0.50f, mouthY = 0.63f, widthRatio = 0.20f)
    draw4PointSparkle(w * 0.82f, h * 0.16f, w * 0.07f, PicoLime, stroke)
    draw4PointSparkle(w * 0.18f, h * 0.20f, w * 0.05f, PicoAmber, stroke)
}
