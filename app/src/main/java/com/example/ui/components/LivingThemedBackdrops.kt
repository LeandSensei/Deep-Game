package com.example.ui.components

import androidx.compose.animation.core.LinearEasing
import androidx.compose.animation.core.RepeatMode
import androidx.compose.animation.core.animateFloat
import androidx.compose.animation.core.infiniteRepeatable
import androidx.compose.animation.core.rememberInfiniteTransition
import androidx.compose.animation.core.tween
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.runtime.Composable
import androidx.compose.runtime.compositionLocalOf
import androidx.compose.runtime.getValue
import androidx.compose.runtime.remember
import androidx.compose.ui.Modifier
import androidx.compose.ui.geometry.CornerRadius
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.StrokeJoin
import androidx.compose.ui.graphics.drawscope.DrawScope
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.graphics.drawscope.rotate
import androidx.compose.ui.unit.dp
import com.example.data.LocalReducedMotion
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
import com.example.viewmodel.MainGameMode
import kotlin.math.PI
import kotlin.math.cos
import kotlin.math.sin

data class ActiveGameThemeState(
    val mode: MainGameMode? = null,
    val variantId: String? = null,
    val tensionLevel: Float = 0f,
    val celebrating: Boolean = false
)

val LocalActiveGameTheme = compositionLocalOf { ActiveGameThemeState() }

@Composable
fun LivingThemedBackdropLayer(
    mode: MainGameMode?,
    variantId: String? = null,
    tensionLevel: Float = 0f,
    celebrating: Boolean = false,
    subtleShell: Boolean = false,
    modifier: Modifier = Modifier
) {
    val reducedMotion = LocalReducedMotion.current
    val phase = if (reducedMotion) {
        0.18f
    } else {
        val durationMs = (16000f / (1f + tensionLevel.coerceIn(0f, 1f) * 1.1f)).toInt().coerceAtLeast(6500)
        val transition = rememberInfiniteTransition(label = "livingWorld")
        val animPhase by transition.animateFloat(
            initialValue = 0f,
            targetValue = 1f,
            animationSpec = infiniteRepeatable(
                animation = tween(durationMillis = durationMs, easing = LinearEasing),
                repeatMode = RepeatMode.Restart
            ),
            label = "livingWorldPhase"
        )
        animPhase
    }

    val scratchPath = remember { Path() }
    Canvas(modifier = modifier.fillMaxSize()) {
        drawLivingThemedWorld(
            mode = mode,
            variantId = variantId,
            phase = phase,
            tensionLevel = tensionLevel.coerceIn(0f, 1f),
            celebrating = celebrating,
            subtleShell = subtleShell,
            scratchPath = scratchPath
        )
    }
}

fun DrawScope.drawLivingThemedWorld(
    mode: MainGameMode?,
    variantId: String? = null,
    phase: Float = 0f,
    tensionLevel: Float = 0f,
    celebrating: Boolean = false,
    subtleShell: Boolean = false,
    scratchPath: Path = Path()
) {
    val w = size.width
    val h = size.height
    if (w <= 0f || h <= 0f) return

    val alphaScale = if (subtleShell) 0.14f else 1f
    val twoPi = (2.0 * PI).toFloat()
    val angleRad = phase * twoPi
    val isDarkVariant = variantId?.contains("black", ignoreCase = true) == true ||
        variantId?.contains("chaos", ignoreCase = true) == true

    when (mode) {
        MainGameMode.TRUTH_OR_DARE -> {
            drawSunburstWedges(
                center = Offset(w * 0.5f, h * 0.42f),
                rayCount = 16,
                rotationDeg = phase * 360f * 0.25f,
                color = PureWhite.copy(alpha = (0.11f + tensionLevel * 0.06f) * alphaScale),
                scratchPath = scratchPath
            )
            drawFloatingHearts(w, h, phase, color = Color(0xFFFFD6BA).copy(alpha = 0.24f * alphaScale), scratchPath = scratchPath)
            drawTwinklingStars(w, h, phase, color = PureWhite.copy(alpha = 0.34f * alphaScale), count = 7, scratchPath = scratchPath)
        }

        MainGameMode.WAVELENGTH -> {
            drawSunburstWedges(
                center = Offset(w * 0.5f, h * 0.48f),
                rayCount = 18,
                rotationDeg = phase * 360f * 0.30f,
                color = Color(0xFF6BB2FF).copy(alpha = (0.18f + tensionLevel * 0.07f) * alphaScale),
                scratchPath = scratchPath
            )
            drawPulseRings(
                center = Offset(w * 0.5f, h * 0.42f),
                phase = phase,
                color = PureWhite.copy(alpha = 0.16f * alphaScale)
            )
        }

        MainGameMode.JUST_ONE -> {
            drawSunburstWedges(
                center = Offset(w * 0.5f, h * 0.36f),
                rayCount = 12,
                rotationDeg = phase * 360f * 0.15f,
                color = PicoLime.copy(alpha = 0.14f * alphaScale),
                scratchPath = scratchPath
            )
            drawDriftingCheckmarks(w, h, phase, color = Color(0xFFA7FF4B).copy(alpha = 0.30f * alphaScale), scratchPath = scratchPath)
        }

        MainGameMode.MONIKERS -> {
            drawSunburstWedges(
                center = Offset(w * 0.5f, h * 0.44f),
                rayCount = 14,
                rotationDeg = -phase * 360f * 0.20f,
                color = Color(0xFFB388FF).copy(alpha = 0.16f * alphaScale),
                scratchPath = scratchPath
            )
            drawStageConfettiShapes(w, h, phase, alphaScale = alphaScale, scratchPath = scratchPath)
        }

        MainGameMode.TELESTRATIONS -> {
            drawSunburstWedges(
                center = Offset(w * 0.5f, h * 0.40f),
                rayCount = 14,
                rotationDeg = phase * 360f * 0.18f,
                color = PureWhite.copy(alpha = 0.08f * alphaScale),
                scratchPath = scratchPath
            )
            drawFloatingDoodleSquiggles(w, h, phase, color = PureWhite.copy(alpha = 0.26f * alphaScale), scratchPath = scratchPath)
        }

        MainGameMode.DECRYPTO -> {
            drawBinaryCipherGrid(
                w = w,
                h = h,
                phase = phase,
                tensionLevel = tensionLevel,
                color = Color(0xFF96FFF5).copy(alpha = (0.26f + tensionLevel * 0.12f) * alphaScale),
                scratchPath = scratchPath
            )
        }

        MainGameMode.SECRET_COUNCIL -> {
            drawSunburstWedges(
                center = Offset(w * 0.5f, h * 0.44f),
                rayCount = 20,
                rotationDeg = phase * 360f * 0.22f,
                color = Color(0xFFFF4D6D).copy(alpha = (0.16f + tensionLevel * 0.08f) * alphaScale),
                scratchPath = scratchPath
            )
            drawTwinklingStars(w, h, phase, color = PicoGold.copy(alpha = 0.30f * alphaScale), count = 6, scratchPath = scratchPath)
        }

        MainGameMode.MYSTERY_HEIST -> {
            drawFloatingDiamonds(
                w = w,
                h = h,
                phase = phase,
                color = Color(0xFFFFF5B8).copy(alpha = (0.24f + tensionLevel * 0.08f) * alphaScale),
                scratchPath = scratchPath
            )
        }

        MainGameMode.SO_CLOVER -> {
            drawSunburstWedges(
                center = Offset(w * 0.5f, h * 0.46f),
                rayCount = 16,
                rotationDeg = phase * 360f * 0.20f,
                color = PicoLime.copy(alpha = 0.16f * alphaScale),
                scratchPath = scratchPath
            )
            drawFloatingClovers(w, h, phase, color = Color(0xFF9EFF9E).copy(alpha = 0.24f * alphaScale))
        }

        MainGameMode.DEEP_TALKS -> {
            drawTwinklingStars(w, h, phase, color = PicoGold.copy(alpha = 0.45f * alphaScale), count = 14, scratchPath = scratchPath)
            drawPulseRings(
                center = Offset(w * 0.5f, h * 0.28f),
                phase = phase,
                color = PicoViolet.copy(alpha = 0.22f * alphaScale)
            )
        }

        MainGameMode.HUGOT -> {
            drawSunburstWedges(
                center = Offset(w * 0.5f, h * 0.45f),
                rayCount = 16,
                rotationDeg = phase * 360f * 0.18f,
                color = Color(0xFFFF6B8B).copy(alpha = 0.16f * alphaScale),
                scratchPath = scratchPath
            )
            drawFloatingHearts(w, h, phase, color = Color(0xFFFFB3C6).copy(alpha = 0.22f * alphaScale), cracked = true, scratchPath = scratchPath)
            drawFallingTeardrops(w, h, phase, color = Color(0xFF7BE8FF).copy(alpha = 0.28f * alphaScale), scratchPath = scratchPath)
        }

        MainGameMode.PARANOIA -> {
            drawSunburstWedges(
                center = Offset(w * 0.5f, h * 0.40f),
                rayCount = 14,
                rotationDeg = phase * 360f * 0.20f,
                color = PureWhite.copy(alpha = 0.10f * alphaScale),
                scratchPath = scratchPath
            )
            drawFloatingQuestionMarks(w, h, phase, color = Color(0xFF6B3F00).copy(alpha = 0.16f * alphaScale), scratchPath = scratchPath)
        }

        MainGameMode.CHARADES -> {
            drawSunburstWedges(
                center = Offset(w * 0.5f, h * 0.42f),
                rayCount = 18,
                rotationDeg = phase * 360f * (0.28f + tensionLevel * 0.3f),
                color = PureWhite.copy(alpha = (0.14f + tensionLevel * 0.08f) * alphaScale),
                scratchPath = scratchPath
            )
            drawTwinklingStars(w, h, phase, color = PicoGold.copy(alpha = 0.35f * alphaScale), count = 8, scratchPath = scratchPath)
        }

        MainGameMode.COMEDY_GOD -> {
            drawStageSpotlights(w, h, phase, alphaScale = alphaScale, scratchPath = scratchPath)
            drawTwinklingStars(w, h, phase, color = PureWhite.copy(alpha = 0.32f * alphaScale), count = 10, scratchPath = scratchPath)
        }

        MainGameMode.MOST_LIKELY_TO -> {
            drawSunburstWedges(
                center = Offset(w * 0.5f, h * 0.48f),
                rayCount = 14,
                rotationDeg = phase * 360f * 0.20f,
                color = PureWhite.copy(alpha = 0.10f * alphaScale),
                scratchPath = scratchPath
            )
            drawDriftingUpArrows(w, h, phase, color = Color(0xFFA8FFF3).copy(alpha = 0.26f * alphaScale), scratchPath = scratchPath)
        }

        MainGameMode.CODENAMES -> {
            drawTacticalSpyGrid(
                w = w,
                h = h,
                phase = phase,
                color = Color(0xFFFFB4B4).copy(alpha = (0.18f + tensionLevel * 0.08f) * alphaScale)
            )
        }

        MainGameMode.INSIDER -> {
            val rayTint = if (isDarkVariant) Color(0xFFE0B3FF) else Color(0xFFC59BFF)
            drawSunburstWedges(
                center = Offset(w * 0.5f, h * 0.45f),
                rayCount = 18,
                rotationDeg = phase * 360f * (0.26f + tensionLevel * 0.35f),
                color = rayTint.copy(alpha = (0.18f + tensionLevel * 0.08f) * alphaScale),
                scratchPath = scratchPath
            )
            drawFloatingDiamonds(w, h, phase * 1.2f, color = PicoGold.copy(alpha = 0.16f * alphaScale), scratchPath = scratchPath)
        }

        MainGameMode.COLOR_HUNT -> {
            drawRainbowSunburstWedges(
                center = Offset(w * 0.5f, h * 0.45f),
                rotationDeg = phase * 360f * (0.25f + tensionLevel * 0.25f),
                alpha = (0.28f + tensionLevel * 0.12f) * alphaScale,
                scratchPath = scratchPath
            )
            drawTwinklingStars(w, h, phase, color = PureWhite.copy(alpha = 0.45f * alphaScale), count = 10, scratchPath = scratchPath)
        }

        MainGameMode.HOLE_IN_THE_WALL -> {
            drawNeonBrickPerspectiveGrid(
                w = w,
                h = h,
                phase = phase,
                tensionLevel = tensionLevel,
                color = Color(0xFF9CF2FF).copy(alpha = (0.24f + tensionLevel * 0.12f) * alphaScale)
            )
        }

        MainGameMode.TIK_TIK_BANANA -> {
            drawSunburstWedges(
                center = Offset(w * 0.5f, h * 0.45f),
                rayCount = 20,
                rotationDeg = phase * 360f * (0.34f + tensionLevel * 0.55f),
                color = Color(0xFFFFEB3B).copy(alpha = (0.22f + tensionLevel * 0.14f) * alphaScale),
                scratchPath = scratchPath
            )
            if (tensionLevel > 0.35f && !subtleShell) {
                drawPulseRings(
                    center = Offset(w * 0.5f, h * 0.44f),
                    phase = (phase * 2.4f) % 1f,
                    color = PicoMagenta.copy(alpha = (tensionLevel - 0.3f) * 0.30f)
                )
            }
        }

        null -> {
            drawSunburstWedges(
                center = Offset(w * 0.5f, h * 0.36f),
                rayCount = 16,
                rotationDeg = phase * 360f * 0.18f,
                color = PureWhite.copy(alpha = 0.09f * alphaScale),
                scratchPath = scratchPath
            )
            drawTwinklingStars(w, h, phase, color = PicoGold.copy(alpha = 0.28f * alphaScale), count = 8, scratchPath = scratchPath)
        }
    }

    if (tensionLevel > 0.45f && !subtleShell) {
        val pulse = (0.5f + 0.5f * sin(angleRad * 4f)) * ((tensionLevel - 0.45f) / 0.55f)
        drawRect(
            brush = Brush.radialGradient(
                colors = listOf(Color.Transparent, PicoCrimsonSplash.copy(alpha = pulse * 0.28f)),
                center = Offset(w * 0.5f, h * 0.5f),
                radius = maxOf(w, h) * 0.72f
            ),
            size = Size(w, h)
        )
    }

    if (celebrating && !subtleShell) {
        drawStageConfettiShapes(w, h, (phase * 1.8f) % 1f, alphaScale = 1.55f, scratchPath = scratchPath)
        drawTwinklingStars(w, h, (phase * 1.5f) % 1f, color = PicoGold.copy(alpha = 0.65f), count = 14, scratchPath = scratchPath)
    }
}

private fun DrawScope.drawSunburstWedges(
    center: Offset,
    rayCount: Int,
    rotationDeg: Float,
    color: Color,
    scratchPath: Path
) {
    val maxR = maxOf(size.width, size.height) * 1.45f
    val step = 360f / rayCount
    for (i in 0 until rayCount) {
        if (i % 2 == 0) {
            val startDeg = i * step + rotationDeg
            val half = step * 0.26f
            val a1 = (startDeg - half) * (PI / 180.0)
            val a2 = (startDeg + half) * (PI / 180.0)
            scratchPath.reset()
            scratchPath.moveTo(center.x, center.y)
            scratchPath.lineTo(center.x + (maxR * cos(a1)).toFloat(), center.y + (maxR * sin(a1)).toFloat())
            scratchPath.lineTo(center.x + (maxR * cos(a2)).toFloat(), center.y + (maxR * sin(a2)).toFloat())
            scratchPath.close()
            drawPath(scratchPath, color)
        }
    }
}

private fun DrawScope.drawRainbowSunburstWedges(
    center: Offset,
    rotationDeg: Float,
    alpha: Float,
    scratchPath: Path
) {
    val palette = listOf(
        PicoCrimsonSplash, PicoTangerine, PicoGold, PicoElectricGreen,
        PicoTeal, PicoCobalt, PicoViolet, PicoMagenta
    )
    val maxR = maxOf(size.width, size.height) * 1.45f
    val count = 16
    val step = 360f / count
    for (i in 0 until count) {
        val startDeg = i * step + rotationDeg
        val a1 = (startDeg - step * 0.5f) * (PI / 180.0)
        val a2 = (startDeg + step * 0.5f) * (PI / 180.0)
        scratchPath.reset()
        scratchPath.moveTo(center.x, center.y)
        scratchPath.lineTo(center.x + (maxR * cos(a1)).toFloat(), center.y + (maxR * sin(a1)).toFloat())
        scratchPath.lineTo(center.x + (maxR * cos(a2)).toFloat(), center.y + (maxR * sin(a2)).toFloat())
        scratchPath.close()
        drawPath(scratchPath, palette[i % palette.size].copy(alpha = alpha))
    }
}

private fun DrawScope.drawPulseRings(center: Offset, phase: Float, color: Color) {
    val maxR = maxOf(size.width, size.height) * 0.65f
    for (i in 0..2) {
        val t = (phase + i / 3f) % 1f
        val radius = maxR * (0.14f + t * 0.86f)
        val a = (1f - t) * color.alpha
        drawCircle(
            color = color.copy(alpha = a),
            radius = radius,
            center = center,
            style = Stroke(width = 4.dp.toPx())
        )
    }
}

private fun DrawScope.drawFloatingHearts(
    w: Float,
    h: Float,
    phase: Float,
    color: Color,
    cracked: Boolean = false,
    scratchPath: Path
) {
    val stroke = Stroke(width = 2.5.dp.toPx(), cap = StrokeCap.Round, join = StrokeJoin.Round)
    val count = 7
    for (i in 0 until count) {
        val t = (phase + i * 0.143f) % 1f
        val x = w * (0.10f + ((i * 37) % 80) / 100f) + sin(t * 2f * PI.toFloat() + i) * w * 0.04f
        val y = h * (1.08f - t * 1.18f)
        val r = (18f + (i % 3) * 8f).dp.toPx()
        scratchPath.reset()
        scratchPath.moveTo(x, y + r * 0.65f)
        scratchPath.cubicTo(x - r, y + r * 0.1f, x - r * 0.9f, y - r * 0.7f, x, y - r * 0.25f)
        scratchPath.cubicTo(x + r * 0.9f, y - r * 0.7f, x + r, y + r * 0.1f, x, y + r * 0.65f)
        scratchPath.close()
        rotate(degrees = sin(t * 6.28f + i) * 14f, pivot = Offset(x, y)) {
            drawPath(scratchPath, color)
            if (cracked) {
                scratchPath.reset()
                scratchPath.moveTo(x, y - r * 0.25f)
                scratchPath.lineTo(x - r * 0.18f, y + r * 0.05f)
                scratchPath.lineTo(x + r * 0.14f, y + r * 0.25f)
                scratchPath.lineTo(x - r * 0.04f, y + r * 0.56f)
                drawPath(scratchPath, PureWhite.copy(alpha = color.alpha * 1.2f), style = stroke)
            }
        }
    }
}

private fun DrawScope.drawFallingTeardrops(w: Float, h: Float, phase: Float, color: Color, scratchPath: Path) {
    for (i in 0 until 6) {
        val t = (phase * 1.3f + i * 0.17f) % 1f
        val x = w * (0.14f + (i * 0.15f))
        val y = h * (-0.08f + t * 1.16f)
        val r = 10.dp.toPx()
        scratchPath.reset()
        scratchPath.moveTo(x, y - r)
        scratchPath.cubicTo(x + r * 0.85f, y + r * 0.1f, x + r * 0.7f, y + r, x, y + r)
        scratchPath.cubicTo(x - r * 0.7f, y + r, x - r * 0.85f, y + r * 0.1f, x, y - r)
        scratchPath.close()
        drawPath(scratchPath, color)
    }
}

private fun DrawScope.drawTwinklingStars(w: Float, h: Float, phase: Float, color: Color, count: Int, scratchPath: Path) {
    for (i in 0 until count) {
        val fx = ((i * 73 + 19) % 88 + 6) / 100f
        val fy = ((i * 53 + 11) % 86 + 7) / 100f
        val pulse = 0.5f + 0.5f * sin((phase * 2f * PI.toFloat() * 2f) + i * 1.1f)
        val r = (8f + (i % 3) * 5f).dp.toPx() * (0.65f + pulse * 0.5f)
        val cx = w * fx
        val cy = h * fy
        scratchPath.reset()
        scratchPath.moveTo(cx, cy - r)
        scratchPath.quadraticTo(cx, cy, cx + r, cy)
        scratchPath.quadraticTo(cx, cy, cx, cy + r)
        scratchPath.quadraticTo(cx, cy, cx - r, cy)
        scratchPath.quadraticTo(cx, cy, cx, cy - r)
        scratchPath.close()
        drawPath(scratchPath, color.copy(alpha = color.alpha * (0.45f + pulse * 0.55f)))
    }
}

private fun DrawScope.drawDriftingCheckmarks(w: Float, h: Float, phase: Float, color: Color, scratchPath: Path) {
    val stroke = Stroke(width = 5.dp.toPx(), cap = StrokeCap.Round, join = StrokeJoin.Round)
    for (i in 0 until 8) {
        val t = (phase + i * 0.125f) % 1f
        val x = w * (0.1f + (i % 4) * 0.25f) + t * w * 0.06f
        val y = h * (0.95f - t * 1.05f + (i / 4) * 0.15f)
        val s = 16.dp.toPx()
        scratchPath.reset()
        scratchPath.moveTo(x - s * 0.5f, y)
        scratchPath.lineTo(x - s * 0.1f, y + s * 0.45f)
        scratchPath.lineTo(x + s * 0.65f, y - s * 0.45f)
        rotate(degrees = -16f, pivot = Offset(x, y)) {
            drawPath(scratchPath, color, style = stroke)
        }
    }
}

private fun DrawScope.drawStageConfettiShapes(w: Float, h: Float, phase: Float, alphaScale: Float, scratchPath: Path) {
    val palette = listOf(PicoGold, PicoLime, PicoCobalt, PicoMagenta, PicoTeal, PureWhite)
    for (i in 0 until 14) {
        val t = (phase + i * 0.071f) % 1f
        val x = w * (((i * 41 + 9) % 90 + 5) / 100f) + sin(t * 6.28f + i) * 14.dp.toPx()
        val y = h * (-0.06f + t * 1.12f)
        val c = palette[i % palette.size].copy(alpha = (0.34f * alphaScale).coerceIn(0f, 0.85f))
        val sz = (9f + (i % 3) * 4f).dp.toPx()
        rotate(degrees = t * 360f + i * 28f, pivot = Offset(x, y)) {
            when (i % 3) {
                0 -> drawRect(c, Offset(x - sz * 0.5f, y - sz * 0.25f), Size(sz, sz * 0.5f))
                1 -> drawCircle(c, sz * 0.35f, Offset(x, y))
                else -> {
                    scratchPath.reset()
                    scratchPath.moveTo(x, y - sz * 0.55f)
                    scratchPath.lineTo(x + sz * 0.5f, y + sz * 0.4f)
                    scratchPath.lineTo(x - sz * 0.5f, y + sz * 0.4f)
                    scratchPath.close()
                    drawPath(scratchPath, c)
                }
            }
        }
    }
}

private fun DrawScope.drawFloatingDoodleSquiggles(w: Float, h: Float, phase: Float, color: Color, scratchPath: Path) {
    val stroke = Stroke(width = 4.5.dp.toPx(), cap = StrokeCap.Round, join = StrokeJoin.Round)
    for (i in 0 until 6) {
        val t = (phase + i * 0.167f) % 1f
        val x = w * (0.14f + (i % 3) * 0.34f)
        val y = h * (0.12f + (i / 3) * 0.45f + sin(t * 6.28f + i) * 0.05f)
        val s = 26.dp.toPx()
        scratchPath.reset()
        scratchPath.moveTo(x - s, y)
        scratchPath.quadraticTo(x - s * 0.5f, y - s * 0.6f, x, y)
        scratchPath.quadraticTo(x + s * 0.5f, y + s * 0.6f, x + s, y)
        rotate(degrees = i * 33f + sin(t * 6.28f) * 12f, pivot = Offset(x, y)) {
            drawPath(scratchPath, color, style = stroke)
        }
    }
}

private fun DrawScope.drawBinaryCipherGrid(
    w: Float,
    h: Float,
    phase: Float,
    tensionLevel: Float,
    color: Color,
    scratchPath: Path
) {
    val cols = 6
    val rows = 8
    val stroke = Stroke(width = 2.2.dp.toPx(), cap = StrokeCap.Round, join = StrokeJoin.Round)
    for (c in 0 until cols) {
        val x = w * ((c + 0.5f) / cols)
        for (r in 0 until rows) {
            val scroll = ((r / rows.toFloat()) + phase * (0.6f + tensionLevel * 0.7f) + c * 0.13f) % 1f
            val y = scroll * h
            val kind = (c * 3 + r * 5) % 4
            val s = 7.dp.toPx()
            val cellAlpha = color.alpha * (0.35f + 0.65f * sin(((c + r) * 0.7f) + phase * 6.28f).let { (it + 1f) * 0.5f })
            val cellColor = color.copy(alpha = cellAlpha)
            when (kind) {
                0 -> drawCircle(cellColor, radius = s * 0.7f, center = Offset(x, y), style = stroke)
                1 -> drawLine(cellColor, Offset(x, y - s * 0.8f), Offset(x, y + s * 0.8f), strokeWidth = stroke.width, cap = StrokeCap.Round)
                2 -> {
                    scratchPath.reset()
                    scratchPath.moveTo(x - s * 0.5f, y - s * 0.6f)
                    scratchPath.lineTo(x + s * 0.5f, y)
                    scratchPath.lineTo(x - s * 0.5f, y + s * 0.6f)
                    drawPath(scratchPath, cellColor, style = stroke)
                }
                else -> {
                    drawLine(cellColor, Offset(x - s * 0.5f, y - s * 0.25f), Offset(x + s * 0.5f, y - s * 0.25f), strokeWidth = stroke.width)
                    drawLine(cellColor, Offset(x - s * 0.5f, y + s * 0.25f), Offset(x + s * 0.5f, y + s * 0.25f), strokeWidth = stroke.width)
                }
            }
        }
    }
}

private fun DrawScope.drawFloatingDiamonds(w: Float, h: Float, phase: Float, color: Color, scratchPath: Path) {
    val stroke = Stroke(width = 2.5.dp.toPx(), join = StrokeJoin.Round)
    for (i in 0 until 8) {
        val t = (phase + i * 0.125f) % 1f
        val x = w * (0.12f + (i % 4) * 0.25f) + cos(t * 6.28f + i) * 10.dp.toPx()
        val y = h * (0.12f + (i / 4) * 0.48f + sin(t * 6.28f + i) * 0.05f)
        val r = 18.dp.toPx()
        scratchPath.reset()
        scratchPath.moveTo(x - r * 0.6f, y - r * 0.45f)
        scratchPath.lineTo(x + r * 0.6f, y - r * 0.45f)
        scratchPath.lineTo(x + r, y)
        scratchPath.lineTo(x, y + r * 0.85f)
        scratchPath.lineTo(x - r, y)
        scratchPath.close()
        drawPath(scratchPath, color, style = stroke)
        drawLine(color, Offset(x - r, y), Offset(x + r, y), strokeWidth = 1.6.dp.toPx())
    }
}

private fun DrawScope.drawFloatingClovers(w: Float, h: Float, phase: Float, color: Color) {
    for (i in 0 until 6) {
        val t = (phase + i * 0.167f) % 1f
        val cx = w * (0.15f + (i % 3) * 0.35f)
        val cy = h * (0.18f + (i / 3) * 0.54f + sin(t * 6.28f + i) * 0.04f)
        val r = 11.dp.toPx()
        rotate(degrees = sin(t * 6.28f + i) * 20f, pivot = Offset(cx, cy)) {
            drawCircle(color, r, Offset(cx - r * 0.65f, cy - r * 0.65f))
            drawCircle(color, r, Offset(cx + r * 0.65f, cy - r * 0.65f))
            drawCircle(color, r, Offset(cx - r * 0.65f, cy + r * 0.65f))
            drawCircle(color, r, Offset(cx + r * 0.65f, cy + r * 0.65f))
        }
    }
}

private fun DrawScope.drawFloatingQuestionMarks(w: Float, h: Float, phase: Float, color: Color, scratchPath: Path) {
    val stroke = Stroke(width = 5.dp.toPx(), cap = StrokeCap.Round, join = StrokeJoin.Round)
    for (i in 0 until 7) {
        val t = (phase + i * 0.143f) % 1f
        val x = w * (0.12f + ((i * 29) % 76) / 100f)
        val y = h * (0.15f + (i / 2) * 0.22f + sin(t * 6.28f + i) * 0.04f)
        val s = 14.dp.toPx()
        rotate(degrees = sin(t * 6.28f + i) * 18f, pivot = Offset(x, y)) {
            scratchPath.reset()
            scratchPath.moveTo(x - s * 0.55f, y - s * 0.45f)
            scratchPath.cubicTo(x - s * 0.55f, y - s * 1.15f, x + s * 0.7f, y - s * 1.1f, x + s * 0.65f, y - s * 0.35f)
            scratchPath.cubicTo(x + s * 0.6f, y + s * 0.1f, x, y + s * 0.1f, x, y + s * 0.48f)
            drawPath(scratchPath, color, style = stroke)
            drawCircle(color, s * 0.18f, Offset(x, y + s * 0.85f))
        }
    }
}

private fun DrawScope.drawStageSpotlights(w: Float, h: Float, phase: Float, alphaScale: Float, scratchPath: Path) {
    val sway = sin(phase * 2f * PI.toFloat()) * w * 0.18f
    scratchPath.reset()
    scratchPath.moveTo(w * 0.12f, 0f)
    scratchPath.lineTo(w * 0.55f + sway, h)
    scratchPath.lineTo(w * 0.15f + sway, h)
    scratchPath.close()
    drawPath(scratchPath, PureWhite.copy(alpha = 0.11f * alphaScale))

    scratchPath.reset()
    scratchPath.moveTo(w * 0.88f, 0f)
    scratchPath.lineTo(w * 0.85f - sway, h)
    scratchPath.lineTo(w * 0.45f - sway, h)
    scratchPath.close()
    drawPath(scratchPath, Color(0xFF90CAF9).copy(alpha = 0.11f * alphaScale))
}

private fun DrawScope.drawDriftingUpArrows(w: Float, h: Float, phase: Float, color: Color, scratchPath: Path) {
    val stroke = Stroke(width = 4.dp.toPx(), cap = StrokeCap.Round, join = StrokeJoin.Round)
    for (i in 0 until 7) {
        val t = (phase + i * 0.143f) % 1f
        val x = w * (0.12f + (i * 0.13f))
        val y = h * (1.05f - t * 1.15f)
        val s = 15.dp.toPx()
        scratchPath.reset()
        scratchPath.moveTo(x - s * 0.6f, y + s * 0.5f)
        scratchPath.lineTo(x + s * 0.5f, y - s * 0.6f)
        scratchPath.lineTo(x + s * 0.05f, y - s * 0.6f)
        scratchPath.moveTo(x + s * 0.5f, y - s * 0.6f)
        scratchPath.lineTo(x + s * 0.5f, y - s * 0.1f)
        drawPath(scratchPath, color, style = stroke)
    }
}

private fun DrawScope.drawTacticalSpyGrid(w: Float, h: Float, phase: Float, color: Color) {
    val step = 52.dp.toPx()
    val stroke = 1.5.dp.toPx()
    val drift = (phase * step) % step
    var x = -step + drift
    while (x < w + step) {
        drawLine(color, Offset(x, 0f), Offset(x, h), strokeWidth = stroke)
        x += step
    }
    var y = -step + drift
    while (y < h + step) {
        drawLine(color, Offset(0f, y), Offset(w, y), strokeWidth = stroke)
        y += step
    }
    drawCircle(color.copy(alpha = color.alpha * 1.4f), radius = w * 0.32f, center = Offset(w * 0.5f, h * 0.44f), style = Stroke(2.dp.toPx()))
}

private fun DrawScope.drawNeonBrickPerspectiveGrid(
    w: Float,
    h: Float,
    phase: Float,
    tensionLevel: Float,
    color: Color
) {
    val rows = 9
    val rowH = h / rows
    val driftY = (phase * (1f + tensionLevel) * rowH) % rowH
    val stroke = 1.8.dp.toPx()
    for (r in -1..rows) {
        val y = r * rowH + driftY
        drawLine(color, Offset(0f, y), Offset(w, y), strokeWidth = stroke)
        val colStep = w / 5f
        val rowOffset = if (r % 2 == 0) 0f else colStep * 0.5f
        var x = rowOffset
        while (x < w) {
            drawLine(color, Offset(x, y), Offset(x, y + rowH), strokeWidth = stroke)
            x += colStep
        }
    }
}
