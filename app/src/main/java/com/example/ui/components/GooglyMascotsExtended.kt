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
import kotlin.math.sin

// Modes 11–20 authentic Googly-Eyed Object Mascots

/** Mode 11: Hugot — Cracked Red Heart with band-aids & gushing cyan tears */
internal fun DrawScope.drawCrackedHeartMascot(w: Float, h: Float, stroke: Float, mood: MascotMood, eyeState: GooglyEyeState) {
    // Heart silhouette
    val heart = Path().apply {
        moveTo(w * 0.50f, h * 0.88f)
        cubicTo(w * 0.14f, h * 0.66f, w * 0.10f, h * 0.28f, w * 0.30f, h * 0.20f)
        cubicTo(w * 0.42f, h * 0.15f, w * 0.49f, h * 0.26f, w * 0.50f, h * 0.32f)
        cubicTo(w * 0.51f, h * 0.26f, w * 0.58f, h * 0.15f, w * 0.70f, h * 0.20f)
        cubicTo(w * 0.90f, h * 0.28f, w * 0.86f, h * 0.66f, w * 0.50f, h * 0.88f)
        close()
    }
    drawPath(heart, PicoCrimsonSplash)
    drawPath(heart, MascotInk, style = Stroke(stroke * 0.85f, join = StrokeJoin.Round))
    drawGlossHighlight(Offset(w * 0.28f, h * 0.31f), w * 0.08f, w * 0.035f, angleDeg = -36f)

    // Jagged central crack
    val crack = Path().apply {
        moveTo(w * 0.50f, h * 0.32f)
        lineTo(w * 0.45f, h * 0.44f)
        lineTo(w * 0.53f, h * 0.54f)
        lineTo(w * 0.48f, h * 0.68f)
        lineTo(w * 0.51f, h * 0.86f)
    }
    drawPath(crack, MascotInk, style = Stroke(stroke * 0.75f, cap = StrokeCap.Round, join = StrokeJoin.Round))

    // Band-aid across the crack
    rotate(-28f, Offset(w * 0.51f, h * 0.55f)) {
        drawRoundRect(Color(0xFFF3C697), Offset(w * 0.44f, h * 0.525f), Size(w * 0.14f, h * 0.055f), CornerRadius(w * 0.02f))
        drawRoundRect(MascotInk, Offset(w * 0.44f, h * 0.525f), Size(w * 0.14f, h * 0.055f), CornerRadius(w * 0.02f), style = Stroke(stroke * 0.35f))
    }

    // Gushing cyan tears unless celebrating
    if (mood != MascotMood.CELEBRATING) {
        listOf(0.35f, 0.65f).forEach { tx ->
            val stream = Path().apply {
                moveTo(w * (tx - 0.05f), h * 0.53f)
                quadraticTo(w * (tx - 0.09f), h * 0.76f, w * (tx - 0.03f), h * 0.90f)
                lineTo(w * (tx + 0.04f), h * 0.88f)
                quadraticTo(w * (tx + 0.07f), h * 0.72f, w * (tx + 0.04f), h * 0.53f)
                close()
            }
            drawPath(stream, Color(0xFF7BE8FF))
            drawPath(stream, MascotInk, style = Stroke(stroke * 0.42f, join = StrokeJoin.Round))
        }
    }

    drawArmWithGlove(Offset(w * 0.22f, h * 0.66f), Offset(w * 0.16f, h * 0.74f), Offset(w * 0.26f, h * 0.74f), PicoCrimsonSplash, PicoCrimsonSplash, stroke, w * 0.055f)
    drawArmWithGlove(Offset(w * 0.78f, h * 0.66f), Offset(w * 0.84f, h * 0.74f), Offset(w * 0.74f, h * 0.74f), PicoCrimsonSplash, PicoCrimsonSplash, stroke, w * 0.055f)

    drawGooglyEyes(w, h, stroke, mood, eyeState, leftX = 0.36f, rightX = 0.64f, eyeY = 0.44f, eyeRadiusRatio = 0.105f)
    drawComicMouth(w, h, stroke, if (mood == MascotMood.CELEBRATING) MascotMood.CELEBRATING else MascotMood.SAD, centerX = 0.50f, mouthY = 0.65f, widthRatio = 0.22f)
}

/** Mode 12: Paranoia — Glossy Purple Question Mark with smug grin & thinking hand */
internal fun DrawScope.drawQuestionMarkMascot(w: Float, h: Float, stroke: Float, mood: MascotMood, eyeState: GooglyEyeState) {
    // Question hook silhouette
    val hook = Path().apply {
        moveTo(w * 0.38f, h * 0.64f)
        lineTo(w * 0.38f, h * 0.56f)
        cubicTo(w * 0.38f, h * 0.48f, w * 0.55f, h * 0.48f, w * 0.55f, h * 0.36f)
        cubicTo(w * 0.55f, h * 0.26f, w * 0.39f, h * 0.26f, w * 0.38f, h * 0.36f)
        lineTo(w * 0.22f, h * 0.36f)
        cubicTo(w * 0.23f, h * 0.12f, w * 0.76f, h * 0.10f, w * 0.77f, h * 0.36f)
        cubicTo(w * 0.78f, h * 0.54f, w * 0.58f, h * 0.54f, w * 0.58f, h * 0.64f)
        close()
    }
    drawPath(hook, PicoViolet)
    drawPath(hook, MascotInk, style = Stroke(stroke * 0.85f, join = StrokeJoin.Round))

    // Dot base
    drawCircle(PicoViolet, w * 0.11f, Offset(w * 0.48f, h * 0.82f))
    drawCircle(MascotInk, w * 0.11f, Offset(w * 0.48f, h * 0.82f), style = Stroke(stroke * 0.78f))
    drawGlossHighlight(Offset(w * 0.34f, h * 0.20f), w * 0.07f, w * 0.025f, -20f)

    // Arm on chin / wave
    drawArmWithGlove(Offset(w * 0.28f, h * 0.44f), Offset(w * 0.16f, h * 0.56f), Offset(w * 0.32f, h * 0.62f), PicoViolet, PureWhite, stroke, w * 0.06f)

    drawGooglyEyes(w, h, stroke, mood, eyeState, leftX = 0.42f, rightX = 0.62f, eyeY = 0.35f, eyeRadiusRatio = 0.095f)
    drawComicMouth(w, h, stroke, mood, centerX = 0.52f, mouthY = 0.50f, widthRatio = 0.18f)
    drawSweatDrops(w, h, stroke, intensity = if (mood == MascotMood.ALERT) 1.2f else 0.7f)
}

/** Mode 13: Charades — Black & White Clapperboard with striped hinged arm */
internal fun DrawScope.drawClapperboardMascot(w: Float, h: Float, stroke: Float, mood: MascotMood, eyeState: GooglyEyeState) {
    drawArmWithGlove(Offset(w * 0.24f, h * 0.62f), Offset(w * 0.12f, h * 0.56f), Offset(w * 0.12f, h * 0.44f), MascotInk, PureWhite, stroke, w * 0.065f)
    drawArmWithGlove(Offset(w * 0.76f, h * 0.62f), Offset(w * 0.88f, h * 0.56f), Offset(w * 0.88f, h * 0.44f), MascotInk, PureWhite, stroke, w * 0.065f)

    // Hinged striped clapper arm on top
    val clapAngle = if (mood == MascotMood.CELEBRATING || mood == MascotMood.ALERT) -18f + sin(eyeState.animPhase * 10f) * 8f else -14f
    rotate(clapAngle, pivot = Offset(w * 0.22f, h * 0.32f)) {
        drawRoundRect(PureWhite, Offset(w * 0.20f, h * 0.20f), Size(w * 0.58f, h * 0.11f), CornerRadius(w * 0.03f))
        for (i in 0..2) {
            drawRect(MascotInk, Offset(w * (0.28f + i * 0.17f), h * 0.20f), Size(w * 0.08f, h * 0.11f))
        }
        drawRoundRect(MascotInk, Offset(w * 0.20f, h * 0.20f), Size(w * 0.58f, h * 0.11f), CornerRadius(w * 0.03f), style = Stroke(stroke * 0.68f))
    }

    // Main slate body
    drawRoundRect(Color(0xFF222530), Offset(w * 0.21f, h * 0.33f), Size(w * 0.58f, h * 0.54f), CornerRadius(w * 0.09f))
    drawRoundRect(MascotInk, Offset(w * 0.21f, h * 0.33f), Size(w * 0.58f, h * 0.54f), CornerRadius(w * 0.09f), style = Stroke(stroke * 0.75f))
    // Lower striped bar
    drawRect(PureWhite, Offset(w * 0.21f, h * 0.33f), Size(w * 0.58f, h * 0.09f))
    for (i in 0..2) {
        drawRect(MascotInk, Offset(w * (0.28f + i * 0.17f), h * 0.33f), Size(w * 0.08f, h * 0.09f))
    }
    drawRect(MascotInk, Offset(w * 0.21f, h * 0.33f), Size(w * 0.58f, h * 0.09f), style = Stroke(stroke * 0.55f))
    // White chalk lines near bottom
    drawLine(PureWhite.copy(alpha = 0.65f), Offset(w * 0.30f, h * 0.80f), Offset(w * 0.70f, h * 0.80f), strokeWidth = stroke * 0.35f, cap = StrokeCap.Round)

    drawGooglyEyes(w, h, stroke, mood, eyeState, leftX = 0.40f, rightX = 0.60f, eyeY = 0.53f, eyeRadiusRatio = 0.105f)
    drawComicMouth(w, h, stroke, mood, centerX = 0.50f, mouthY = 0.70f, widthRatio = 0.20f)
    drawSweatDrops(w, h, stroke, intensity = if (mood == MascotMood.ALERT) 1.1f else 0.55f)
}

/** Mode 14: Comedy God — Vintage Silver Microphone wearing a Gemmed Gold Crown */
internal fun DrawScope.drawMicKingMascot(w: Float, h: Float, stroke: Float, mood: MascotMood, eyeState: GooglyEyeState) {
    // Stand stem & pivot
    drawRect(Color(0xFFB5C0D4), Offset(w * 0.46f, h * 0.80f), Size(w * 0.08f, h * 0.14f))
    drawRect(MascotInk, Offset(w * 0.46f, h * 0.80f), Size(w * 0.08f, h * 0.14f), style = Stroke(stroke * 0.6f))

    // Left arm on hip, right arm pointing
    drawArmWithGlove(Offset(w * 0.30f, h * 0.62f), Offset(w * 0.14f, h * 0.70f), Offset(w * 0.22f, h * 0.80f), MascotInk, PureWhite, stroke, w * 0.068f)
    drawArmWithGlove(Offset(w * 0.70f, h * 0.62f), Offset(w * 0.82f, h * 0.70f), Offset(w * 0.88f, h * 0.54f), MascotInk, PureWhite, stroke, w * 0.068f)

    // Silver capsule body
    drawRoundRect(Color(0xFFB8C1CE), Offset(w * 0.29f, h * 0.28f), Size(w * 0.42f, h * 0.54f), CornerRadius(w * 0.20f))
    drawRoundRect(MascotInk, Offset(w * 0.29f, h * 0.28f), Size(w * 0.42f, h * 0.54f), CornerRadius(w * 0.20f), style = Stroke(stroke * 0.82f))

    // Grille slits top & bottom
    for (i in -1..1) {
        val sx = w * (0.50f + i * 0.075f)
        drawLine(MascotInk, Offset(sx, h * 0.30f), Offset(sx, h * 0.36f), strokeWidth = stroke * 0.42f, cap = StrokeCap.Round)
        drawLine(MascotInk, Offset(sx, h * 0.73f), Offset(sx, h * 0.79f), strokeWidth = stroke * 0.42f, cap = StrokeCap.Round)
    }

    // Gold crown perched at tilt
    rotate(10f, pivot = Offset(w * 0.54f, h * 0.22f)) {
        val crown = Path().apply {
            moveTo(w * 0.35f, h * 0.28f)
            lineTo(w * 0.31f, h * 0.13f)
            lineTo(w * 0.43f, h * 0.20f)
            lineTo(w * 0.51f, h * 0.08f)
            lineTo(w * 0.59f, h * 0.20f)
            lineTo(w * 0.71f, h * 0.13f)
            lineTo(w * 0.67f, h * 0.28f)
            close()
        }
        drawPath(crown, PicoGold)
        drawPath(crown, MascotInk, style = Stroke(stroke * 0.7f, join = StrokeJoin.Round))
        drawCircle(PicoGold, w * 0.03f, Offset(w * 0.51f, h * 0.08f))
    }

    drawGooglyEyes(w, h, stroke, mood, eyeState, leftX = 0.40f, rightX = 0.58f, eyeY = 0.48f, eyeRadiusRatio = 0.105f)
    drawComicMouth(w, h, stroke, mood, centerX = 0.50f, mouthY = 0.64f, widthRatio = 0.22f)
}

/** Mode 15: Most Likely To — Panicked Gold Trophy Cup with ornate S-handles */
internal fun DrawScope.drawTrophyMascot(w: Float, h: Float, stroke: Float, mood: MascotMood, eyeState: GooglyEyeState) {
    // Ornate S-handles left & right
    drawCircle(MascotInk, w * 0.13f, Offset(w * 0.22f, h * 0.42f), style = Stroke(stroke * 1.15f))
    drawCircle(PicoGold, w * 0.13f, Offset(w * 0.22f, h * 0.42f), style = Stroke(stroke * 0.55f))
    drawCircle(MascotInk, w * 0.13f, Offset(w * 0.78f, h * 0.42f), style = Stroke(stroke * 1.15f))
    drawCircle(PicoGold, w * 0.13f, Offset(w * 0.78f, h * 0.42f), style = Stroke(stroke * 0.55f))

    // Cup stem & base
    drawRect(PicoTangerine, Offset(w * 0.44f, h * 0.68f), Size(w * 0.12f, h * 0.13f))
    drawRect(MascotInk, Offset(w * 0.44f, h * 0.68f), Size(w * 0.12f, h * 0.13f), style = Stroke(stroke * 0.65f))
    drawRoundRect(PicoGold, Offset(w * 0.30f, h * 0.79f), Size(w * 0.40f, h * 0.11f), CornerRadius(w * 0.04f))
    drawRoundRect(MascotInk, Offset(w * 0.30f, h * 0.79f), Size(w * 0.40f, h * 0.11f), CornerRadius(w * 0.04f), style = Stroke(stroke * 0.72f))

    // Main chalice bowl
    val cup = Path().apply {
        moveTo(w * 0.24f, h * 0.22f)
        lineTo(w * 0.76f, h * 0.22f)
        cubicTo(w * 0.76f, h * 0.62f, w * 0.62f, h * 0.72f, w * 0.50f, h * 0.72f)
        cubicTo(w * 0.38f, h * 0.72f, w * 0.24f, h * 0.62f, w * 0.24f, h * 0.22f)
        close()
    }
    drawPath(cup, PicoGold)
    drawPath(cup, MascotInk, style = Stroke(stroke * 0.82f, join = StrokeJoin.Round))
    drawRoundRect(Color(0xFFFFE57F), Offset(w * 0.22f, h * 0.18f), Size(w * 0.56f, h * 0.08f), CornerRadius(w * 0.04f))
    drawRoundRect(MascotInk, Offset(w * 0.22f, h * 0.18f), Size(w * 0.56f, h * 0.08f), CornerRadius(w * 0.04f), style = Stroke(stroke * 0.68f))

    drawGooglyEyes(w, h, stroke, mood, eyeState, leftX = 0.40f, rightX = 0.60f, eyeY = 0.40f, eyeRadiusRatio = 0.105f)
    drawComicMouth(w, h, stroke, mood, centerX = 0.50f, mouthY = 0.56f, widthRatio = 0.22f, style = MascotMouthStyle.OPEN_GASP)
    drawSweatDrops(w, h, stroke, intensity = if (mood == MascotMood.ALERT) 1.25f else 0.85f)
}

/** Mode 16: Codenames — Manila "TOP SECRET" File Folder with fedora & 3D spy glasses */
internal fun DrawScope.drawSpyFolderMascot(w: Float, h: Float, stroke: Float, mood: MascotMood, eyeState: GooglyEyeState) {
    // Manila folder tab & body
    val folder = Path().apply {
        moveTo(w * 0.20f, h * 0.26f)
        lineTo(w * 0.46f, h * 0.26f)
        lineTo(w * 0.52f, h * 0.33f)
        lineTo(w * 0.80f, h * 0.33f)
        lineTo(w * 0.80f, h * 0.86f)
        lineTo(w * 0.20f, h * 0.86f)
        close()
    }
    drawPath(folder, Color(0xFFF3CA80))
    drawPath(folder, MascotInk, style = Stroke(stroke * 0.80f, join = StrokeJoin.Round))

    // Red "SECRET" stamp strip
    rotate(-8f, Offset(w * 0.34f, h * 0.36f)) {
        drawRoundRect(PicoCrimsonSplash, Offset(w * 0.24f, h * 0.33f), Size(w * 0.20f, h * 0.06f), CornerRadius(w * 0.015f))
    }

    // Black fedora atop folder
    val hat = Path().apply {
        moveTo(w * 0.36f, h * 0.28f)
        lineTo(w * 0.42f, h * 0.10f)
        quadraticTo(w * 0.54f, h * 0.13f, w * 0.66f, h * 0.10f)
        lineTo(w * 0.72f, h * 0.28f)
        close()
    }
    drawPath(hat, Color(0xFF282B36))
    drawPath(hat, MascotInk, style = Stroke(stroke * 0.65f, join = StrokeJoin.Round))
    drawOval(Color(0xFF282B36), Offset(w * 0.27f, h * 0.24f), Size(w * 0.54f, h * 0.08f))
    drawOval(MascotInk, Offset(w * 0.27f, h * 0.24f), Size(w * 0.54f, h * 0.08f), style = Stroke(stroke * 0.6f))

    drawGooglyEyes(w, h, stroke, mood, eyeState, leftX = 0.40f, rightX = 0.60f, eyeY = 0.49f, eyeRadiusRatio = 0.098f)
    // Red/Blue 3D Spy Glasses rim
    drawRoundRect(PicoCrimsonSplash.copy(alpha = 0.35f), Offset(w * 0.30f, h * 0.41f), Size(w * 0.18f, h * 0.15f), CornerRadius(w * 0.04f))
    drawRoundRect(PicoCobalt.copy(alpha = 0.35f), Offset(w * 0.52f, h * 0.41f), Size(w * 0.18f, h * 0.15f), CornerRadius(w * 0.04f))
    drawRoundRect(PureWhite, Offset(w * 0.30f, h * 0.41f), Size(w * 0.18f, h * 0.15f), CornerRadius(w * 0.04f), style = Stroke(stroke * 0.48f))
    drawRoundRect(PureWhite, Offset(w * 0.52f, h * 0.41f), Size(w * 0.18f, h * 0.15f), CornerRadius(w * 0.04f), style = Stroke(stroke * 0.48f))
    drawLine(PureWhite, Offset(w * 0.48f, h * 0.48f), Offset(w * 0.52f, h * 0.48f), strokeWidth = stroke * 0.48f)

    drawComicMouth(w, h, stroke, mood, centerX = 0.50f, mouthY = 0.68f, widthRatio = 0.20f)
    // Small magnifying glass in right hand
    drawArmWithGlove(Offset(w * 0.78f, h * 0.68f), Offset(w * 0.88f, h * 0.72f), Offset(w * 0.84f, h * 0.60f), Color(0xFFF3CA80), PureWhite, stroke, w * 0.052f)
    drawCircle(Color(0xFF9BE7FF), w * 0.065f, Offset(w * 0.86f, h * 0.52f))
    drawCircle(MascotInk, w * 0.065f, Offset(w * 0.86f, h * 0.52f), style = Stroke(stroke * 0.45f))
}

/** Mode 17: Insider — Gold-Capped Glass Hourglass with flowing golden sand */
internal fun DrawScope.drawHourglassMascot(w: Float, h: Float, stroke: Float, mood: MascotMood, eyeState: GooglyEyeState) {
    // Glass hourglass silhouette
    val glass = Path().apply {
        moveTo(w * 0.26f, h * 0.18f)
        lineTo(w * 0.74f, h * 0.18f)
        cubicTo(w * 0.74f, h * 0.42f, w * 0.56f, h * 0.46f, w * 0.56f, h * 0.52f)
        cubicTo(w * 0.56f, h * 0.58f, w * 0.74f, h * 0.62f, w * 0.74f, h * 0.84f)
        lineTo(w * 0.26f, h * 0.84f)
        cubicTo(w * 0.26f, h * 0.62f, w * 0.44f, h * 0.58f, w * 0.44f, h * 0.52f)
        cubicTo(w * 0.44f, h * 0.46f, w * 0.26f, h * 0.42f, w * 0.26f, h * 0.18f)
        close()
    }
    drawPath(glass, Color(0xFFB5E3FA))
    drawPath(glass, MascotInk, style = Stroke(stroke * 0.80f, join = StrokeJoin.Round))

    // Golden sand mound in bottom & stream
    val sand = Path().apply {
        moveTo(w * 0.30f, h * 0.82f)
        quadraticTo(w * 0.50f, h * 0.68f, w * 0.70f, h * 0.82f)
        close()
    }
    drawPath(sand, PicoGold)
    drawLine(PicoGold, Offset(w * 0.50f, h * 0.52f), Offset(w * 0.50f, h * 0.76f), strokeWidth = stroke * 0.45f)

    // Gold top & bottom caps
    drawRoundRect(PicoGold, Offset(w * 0.22f, h * 0.12f), Size(w * 0.56f, h * 0.085f), CornerRadius(w * 0.04f))
    drawRoundRect(MascotInk, Offset(w * 0.22f, h * 0.12f), Size(w * 0.56f, h * 0.085f), CornerRadius(w * 0.04f), style = Stroke(stroke * 0.68f))
    drawRoundRect(PicoGold, Offset(w * 0.22f, h * 0.82f), Size(w * 0.56f, h * 0.085f), CornerRadius(w * 0.04f))
    drawRoundRect(MascotInk, Offset(w * 0.22f, h * 0.82f), Size(w * 0.56f, h * 0.085f), CornerRadius(w * 0.04f), style = Stroke(stroke * 0.68f))

    drawGooglyEyes(w, h, stroke, mood, eyeState, leftX = 0.40f, rightX = 0.60f, eyeY = 0.33f, eyeRadiusRatio = 0.095f)
    drawComicMouth(w, h, stroke, mood, centerX = 0.50f, mouthY = 0.47f, widthRatio = 0.20f, style = MascotMouthStyle.WORRIED_WOBBLE)
    drawSweatDrops(w, h, stroke, intensity = if (mood == MascotMood.ALERT) 1.3f else 0.9f)
}

/** Mode 18: Color Hunt — Beige Retro Polaroid Camera ejecting rainbow photo */
internal fun DrawScope.drawPolaroidCameraMascot(w: Float, h: Float, stroke: Float, mood: MascotMood, eyeState: GooglyEyeState) {
    drawArmWithGlove(Offset(w * 0.22f, h * 0.56f), Offset(w * 0.12f, h * 0.50f), Offset(w * 0.12f, h * 0.38f), Color(0xFFFFF0D4), Color(0xFFFFF0D4), stroke, w * 0.055f)
    drawArmWithGlove(Offset(w * 0.78f, h * 0.56f), Offset(w * 0.88f, h * 0.50f), Offset(w * 0.88f, h * 0.38f), Color(0xFFFFF0D4), Color(0xFFFFF0D4), stroke, w * 0.055f)

    // Top flash unit
    drawRoundRect(Color(0xFF2B2E3A), Offset(w * 0.36f, h * 0.14f), Size(w * 0.28f, h * 0.14f), CornerRadius(w * 0.04f))
    drawRoundRect(Color(0xFFEAECEF), Offset(w * 0.40f, h * 0.17f), Size(w * 0.20f, h * 0.08f), CornerRadius(w * 0.02f))
    drawRoundRect(MascotInk, Offset(w * 0.36f, h * 0.14f), Size(w * 0.28f, h * 0.14f), CornerRadius(w * 0.04f), style = Stroke(stroke * 0.65f))

    // Cream camera body + bottom dark film base
    drawRoundRect(Color(0xFFFFF0D4), Offset(w * 0.20f, h * 0.26f), Size(w * 0.60f, h * 0.44f), CornerRadius(w * 0.08f))
    drawRoundRect(MascotInk, Offset(w * 0.20f, h * 0.26f), Size(w * 0.60f, h * 0.44f), CornerRadius(w * 0.08f), style = Stroke(stroke * 0.78f))
    drawRoundRect(Color(0xFF282B36), Offset(w * 0.20f, h * 0.64f), Size(w * 0.60f, h * 0.14f), CornerRadius(w * 0.06f))
    drawRoundRect(MascotInk, Offset(w * 0.20f, h * 0.64f), Size(w * 0.60f, h * 0.14f), CornerRadius(w * 0.06f), style = Stroke(stroke * 0.72f))

    // Rainbow center stripe + red shutter button
    listOf(PicoCrimsonSplash, PicoTangerine, PicoGold, PicoLime, PicoCobalt).forEachIndexed { idx, c ->
        drawRect(c, Offset(w * (0.43f + idx * 0.028f), h * 0.26f), Size(w * 0.028f, h * 0.38f))
    }
    drawCircle(PicoCrimsonSplash, w * 0.042f, Offset(w * 0.29f, h * 0.53f))
    drawCircle(MascotInk, w * 0.042f, Offset(w * 0.29f, h * 0.53f), style = Stroke(stroke * 0.45f))

    // Ejecting rainbow Polaroid print
    val print = Path().apply {
        moveTo(w * 0.30f, h * 0.74f)
        lineTo(w * 0.66f, h * 0.74f)
        lineTo(w * 0.58f, h * 0.92f)
        lineTo(w * 0.22f, h * 0.92f)
        close()
    }
    drawPath(print, PureWhite)
    drawPath(print, MascotInk, style = Stroke(stroke * 0.65f, join = StrokeJoin.Round))
    drawRect(PicoGold, Offset(w * 0.32f, h * 0.76f), Size(w * 0.24f, h * 0.09f))

    drawGooglyEyes(w, h, stroke, mood, eyeState, leftX = 0.39f, rightX = 0.61f, eyeY = 0.41f, eyeRadiusRatio = 0.102f)
    drawComicMouth(w, h, stroke, mood, centerX = 0.50f, mouthY = 0.56f, widthRatio = 0.20f)
}

/** Mode 19: Hole in the Wall — Blue Brick Wall with shocked gasp & raised hands */
internal fun DrawScope.drawBlueBrickWallMascot(w: Float, h: Float, stroke: Float, mood: MascotMood, eyeState: GooglyEyeState) {
    drawArmWithGlove(Offset(w * 0.22f, h * 0.64f), Offset(w * 0.11f, h * 0.58f), Offset(w * 0.13f, h * 0.44f), PicoCobalt, PicoCobalt, stroke, w * 0.062f)
    drawArmWithGlove(Offset(w * 0.78f, h * 0.64f), Offset(w * 0.89f, h * 0.58f), Offset(w * 0.87f, h * 0.44f), PicoCobalt, PicoCobalt, stroke, w * 0.062f)

    // Blue wall block
    drawRoundRect(Color(0xFF1AA7EC), Offset(w * 0.22f, h * 0.18f), Size(w * 0.56f, h * 0.68f), CornerRadius(w * 0.06f))
    // Horizontal & staggered vertical mortar lines
    for (r in 1..4) {
        val y = h * (0.18f + r * 0.136f)
        drawLine(Color(0xFF0E6EA3), Offset(w * 0.22f, y), Offset(w * 0.78f, y), strokeWidth = stroke * 0.42f)
        val xMid = if (r % 2 == 0) w * 0.50f else w * 0.37f
        drawLine(Color(0xFF0E6EA3), Offset(xMid, y - h * 0.136f), Offset(xMid, y), strokeWidth = stroke * 0.42f)
        if (r % 2 != 0) {
            drawLine(Color(0xFF0E6EA3), Offset(w * 0.64f, y - h * 0.136f), Offset(w * 0.64f, y), strokeWidth = stroke * 0.42f)
        }
    }
    drawRoundRect(MascotInk, Offset(w * 0.22f, h * 0.18f), Size(w * 0.56f, h * 0.68f), CornerRadius(w * 0.06f), style = Stroke(stroke * 0.82f))

    drawGooglyEyes(w, h, stroke, mood, eyeState, leftX = 0.40f, rightX = 0.60f, eyeY = 0.44f, eyeRadiusRatio = 0.105f)
    drawComicMouth(w, h, stroke, mood, centerX = 0.50f, mouthY = 0.65f, widthRatio = 0.24f, style = MascotMouthStyle.OPEN_GASP)
}

/** Mode 20: TikTik Banana — Curved Yellow Banana (+ lit fuse spark during tension/ALERT) */
internal fun DrawScope.drawBananaMascot(w: Float, h: Float, stroke: Float, mood: MascotMood, eyeState: GooglyEyeState) {
    // Curved comic banana body
    val banana = Path().apply {
        moveTo(w * 0.52f, h * 0.09f)
        lineTo(w * 0.64f, h * 0.12f)
        cubicTo(w * 0.80f, h * 0.42f, w * 0.72f, h * 0.78f, w * 0.26f, h * 0.90f)
        cubicTo(w * 0.14f, h * 0.88f, w * 0.14f, h * 0.76f, w * 0.22f, h * 0.72f)
        cubicTo(w * 0.48f, h * 0.62f, w * 0.50f, h * 0.34f, w * 0.46f, h * 0.15f)
        close()
    }
    drawPath(banana, PicoGold)
    drawPath(banana, MascotInk, style = Stroke(stroke * 0.85f, join = StrokeJoin.Round))
    drawGlossHighlight(Offset(w * 0.64f, h * 0.48f), w * 0.03f, w * 0.14f, angleDeg = 12f)

    // Stem tip (sparks like a bomb fuse when ALERT or high tension!)
    if (mood == MascotMood.ALERT || eyeState.tensionLevel > 0.35f) {
        val sparkCenter = Offset(w * 0.60f, h * 0.10f)
        val pulse = 0.85f + 0.3f * sin(eyeState.animPhase * 18f)
        drawCircle(PicoTangerine, w * 0.085f * pulse, sparkCenter)
        draw4PointSparkle(sparkCenter.x, sparkCenter.y, w * 0.11f * pulse, PicoGold, stroke)
    }

    drawGooglyEyes(w, h, stroke, mood, eyeState, leftX = 0.47f, rightX = 0.68f, eyeY = 0.44f, eyeRadiusRatio = 0.102f)
    drawComicMouth(w, h, stroke, mood, centerX = 0.56f, mouthY = 0.61f, widthRatio = 0.19f, style = MascotMouthStyle.OPEN_GASP)
}
