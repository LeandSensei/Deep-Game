package com.example.ui.components

import androidx.compose.animation.animateColorAsState
import androidx.compose.animation.core.FastOutSlowInEasing
import androidx.compose.animation.core.RepeatMode
import androidx.compose.animation.core.animateFloat
import androidx.compose.animation.core.infiniteRepeatable
import androidx.compose.animation.core.rememberInfiniteTransition
import androidx.compose.animation.core.tween
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.offset
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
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
import com.example.ui.theme.JetInk
import com.example.ui.theme.PicoCobalt
import com.example.ui.theme.PicoGold
import com.example.ui.theme.PicoLime
import com.example.ui.theme.PicoMagenta
import com.example.ui.theme.PicoTangerine
import com.example.ui.theme.PicoTeal
import com.example.ui.theme.PicoViolet
import com.example.ui.theme.PicoboomTheme
import com.example.ui.theme.PureWhite
import com.example.viewmodel.MainGameMode
import kotlin.math.PI
import kotlin.math.cos
import kotlin.math.sin

/**
 * Full-width top illustrated hero scene for each of the 17 game modes:
 * vibrant sunburst rays + comic props + animated expressive mascot,
 * fading smoothly at the bottom into the OLED #000000 / clean Light canvas.
 */
@Composable
fun ComicModeHeroBanner(
    mode: MainGameMode,
    mascot: MascotKind,
    accentColor: Color,
    modifier: Modifier = Modifier,
    fadeIntoStage: Boolean = true,
    variantId: String? = null
) {
    val themeColors = PicoboomTheme.colors
    val activeTheme = LocalActiveGameTheme.current
    val resolvedVariant = variantId ?: activeTheme.variantId
    val animAccent by animateColorAsState(
        targetValue = accentColor,
        animationSpec = tween(durationMillis = 300),
        label = "comicHeroAccent"
    )
    val shouldAnimate = !LocalReducedMotion.current
    val transition = rememberInfiniteTransition(label = "comicHeroMotion")
    val drift by transition.animateFloat(
        initialValue = -5f,
        targetValue = 5f,
        animationSpec = infiniteRepeatable(
            animation = tween(durationMillis = 2400, easing = FastOutSlowInEasing),
            repeatMode = RepeatMode.Reverse
        ),
        label = "comicHeroDrift"
    )

    Box(
        modifier = modifier
            .fillMaxSize()
            .background(animAccent),
        contentAlignment = Alignment.Center
    ) {
        LivingThemedBackdropLayer(
            mode = mode,
            variantId = resolvedVariant,
            tensionLevel = 0f,
            celebrating = false,
            subtleShell = false
        )

        Canvas(modifier = Modifier.fillMaxSize()) {
            val w = size.width
            val h = size.height

            // Comic speed lines flanking the center action
            val lineStrokeWidth = w * 0.008f
            val speedColor = PureWhite.copy(alpha = 0.26f)
            listOf(0.16f to 0.30f, 0.20f to 0.62f, 0.84f to 0.28f, 0.80f to 0.64f).forEachIndexed { idx, (px, py) ->
                val sign = if (idx < 2) -1f else 1f
                val start = Offset(w * px, h * py)
                val end = Offset(w * px + sign * w * 0.12f, h * py - h * 0.06f)
                drawLine(speedColor, start, end, strokeWidth = lineStrokeWidth, cap = StrokeCap.Round)
            }

            // Crisp white comic smoke puffs flanking the center action
            drawComicSmokePuff(Offset(w * 0.14f, h * 0.62f), minOf(w, h) * 0.14f, PureWhite)
            drawComicSmokePuff(Offset(w * 0.86f, h * 0.58f), minOf(w, h) * 0.15f, PureWhite)

            // Mode-specific giant comic signature prop behind/around the character
            drawGiantHeroProp(mode = mode, w = w, h = h, drift = if (shouldAnimate) drift else 0f)
        }

        // Large expressive interactive googly-eyed object character
        DeepGameMascot(
            kind = mascot,
            size = 128.dp,
            animate = true,
            mood = MascotMood.CELEBRATING,
            variantId = resolvedVariant,
            modifier = Modifier.offset(x = (-14).dp, y = (-2).dp)
        )

        // Smooth bottom gradient fade seamlessly melting the hero into #000000 / Light canvas
        if (fadeIntoStage) {
            Box(
                modifier = Modifier
                    .fillMaxSize()
                    .background(
                        Brush.verticalGradient(
                            0.0f to Color.Transparent,
                            0.52f to Color.Transparent,
                            0.84f to themeColors.stageBg.copy(alpha = 0.78f),
                            1.0f to themeColors.stageBg
                        )
                    )
            )
        }
    }
}

private fun DrawScope.drawComicSmokePuff(center: Offset, radius: Float, fill: Color) {
    val puffs = listOf(
        Offset(center.x - radius * 0.55f, center.y + radius * 0.15f) to radius * 0.52f,
        Offset(center.x + radius * 0.55f, center.y + radius * 0.15f) to radius * 0.48f,
        Offset(center.x, center.y - radius * 0.10f) to radius * 0.68f
    )
    puffs.forEach { (c, r) ->
        drawCircle(JetInk, radius = r + 3.dp.toPx(), center = c)
    }
    puffs.forEach { (c, r) ->
        drawCircle(fill, radius = r, center = c)
    }
}

private fun DrawScope.drawGiantHeroProp(mode: MainGameMode, w: Float, h: Float, drift: Float) {
    val stroke = Stroke(width = minOf(w, h) * 0.022f, cap = StrokeCap.Round, join = StrokeJoin.Round)
    val propCenter = Offset(w * 0.67f, h * 0.47f + drift * 0.5f)
    val unit = minOf(w, h) * 0.29f

    when (mode) {
        MainGameMode.TRUTH_OR_DARE -> {
            rotate(-16f, propCenter) {
                drawRoundRect(PicoCobalt, Offset(propCenter.x - unit * 0.55f, propCenter.y - unit * 0.7f), Size(unit * 0.9f, unit * 1.25f), CornerRadius(unit * 0.18f))
                drawRoundRect(JetInk, Offset(propCenter.x - unit * 0.55f, propCenter.y - unit * 0.7f), Size(unit * 0.9f, unit * 1.25f), CornerRadius(unit * 0.18f), style = stroke)
            }
            rotate(12f, propCenter) {
                drawRoundRect(PicoGold, Offset(propCenter.x - unit * 0.3f, propCenter.y - unit * 0.62f), Size(unit * 0.9f, unit * 1.25f), CornerRadius(unit * 0.18f))
                drawRoundRect(JetInk, Offset(propCenter.x - unit * 0.3f, propCenter.y - unit * 0.62f), Size(unit * 0.9f, unit * 1.25f), CornerRadius(unit * 0.18f), style = stroke)
                val bolt = Path().apply {
                    moveTo(propCenter.x + unit * 0.18f, propCenter.y - unit * 0.3f)
                    lineTo(propCenter.x + unit * 0.02f, propCenter.y + unit * 0.02f)
                    lineTo(propCenter.x + unit * 0.22f, propCenter.y + unit * 0.02f)
                    lineTo(propCenter.x + unit * 0.06f, propCenter.y + unit * 0.36f)
                }
                drawPath(bolt, PicoMagenta, style = Stroke(width = unit * 0.14f, cap = StrokeCap.Round, join = StrokeJoin.Round))
                drawPath(bolt, JetInk, style = Stroke(width = unit * 0.06f, cap = StrokeCap.Round, join = StrokeJoin.Round))
            }
        }
        MainGameMode.WAVELENGTH -> {
            val tl = Offset(propCenter.x - unit * 0.95f, propCenter.y - unit * 0.35f)
            val sz = Size(unit * 1.9f, unit * 1.9f)
            drawArc(PureWhite, 180f, 180f, true, tl, sz)
            drawArc(PicoTeal, 200f, 140f, true, tl, sz)
            drawArc(PicoMagenta, 230f, 80f, true, tl, sz)
            drawArc(PicoGold, 255f, 30f, true, tl, sz)
            drawArc(JetInk, 180f, 180f, true, tl, sz, style = stroke)
            drawLine(JetInk, Offset(propCenter.x, propCenter.y + unit * 0.6f), Offset(propCenter.x + unit * 0.38f, propCenter.y - unit * 0.25f), strokeWidth = stroke.width * 1.2f, cap = StrokeCap.Round)
        }
        MainGameMode.JUST_ONE, MainGameMode.CODENAMES -> {
            drawRoundRect(PureWhite, Offset(propCenter.x - unit * 0.7f, propCenter.y - unit * 0.68f), Size(unit * 1.4f, unit * 1.3f), CornerRadius(unit * 0.2f))
            drawRoundRect(JetInk, Offset(propCenter.x - unit * 0.7f, propCenter.y - unit * 0.68f), Size(unit * 1.4f, unit * 1.3f), CornerRadius(unit * 0.2f), style = stroke)
            val slotColors = if (mode == MainGameMode.CODENAMES) {
                listOf(PicoCobalt, PicoMagenta, PicoGold)
            } else {
                listOf(PicoLime, PicoGold, PicoTeal)
            }
            slotColors.forEachIndexed { idx, col ->
                val y = propCenter.y - unit * 0.42f + idx * unit * 0.34f
                drawRoundRect(col, Offset(propCenter.x - unit * 0.48f, y), Size(unit * 0.96f, unit * 0.22f), CornerRadius(unit * 0.08f))
                drawRoundRect(JetInk, Offset(propCenter.x - unit * 0.48f, y), Size(unit * 0.96f, unit * 0.22f), CornerRadius(unit * 0.08f), style = Stroke(stroke.width * 0.6f))
            }
        }
        MainGameMode.TELESTRATIONS -> {
            drawRoundRect(PureWhite, Offset(propCenter.x - unit * 0.68f, propCenter.y - unit * 0.64f), Size(unit * 1.36f, unit * 1.22f), CornerRadius(unit * 0.18f))
            drawRoundRect(JetInk, Offset(propCenter.x - unit * 0.68f, propCenter.y - unit * 0.64f), Size(unit * 1.36f, unit * 1.22f), CornerRadius(unit * 0.18f), style = stroke)
            val squiggle = Path().apply {
                moveTo(propCenter.x - unit * 0.4f, propCenter.y + unit * 0.2f)
                cubicTo(propCenter.x - unit * 0.1f, propCenter.y - unit * 0.4f, propCenter.x + unit * 0.2f, propCenter.y + unit * 0.35f, propCenter.x + unit * 0.42f, propCenter.y - unit * 0.2f)
            }
            drawPath(squiggle, PicoMagenta, style = Stroke(stroke.width * 1.4f, cap = StrokeCap.Round))
        }
        MainGameMode.PARANOIA -> {
            drawCircle(PicoGold, unit * 0.72f, propCenter)
            drawCircle(PureWhite, unit * 0.52f, propCenter)
            drawCircle(JetInk, unit * 0.72f, propCenter, style = stroke)
            drawCircle(JetInk, unit * 0.52f, propCenter, style = Stroke(stroke.width * 0.6f))
            drawArc(PureWhite.copy(alpha = 0.75f), 205f, 65f, false, Offset(propCenter.x - unit * 0.60f, propCenter.y - unit * 0.60f), Size(unit * 1.2f, unit * 1.2f), style = Stroke(stroke.width * 0.7f, cap = StrokeCap.Round))
        }
        MainGameMode.SO_CLOVER -> {
            listOf(
                Offset(-unit * 0.38f, -unit * 0.38f),
                Offset(unit * 0.38f, -unit * 0.38f),
                Offset(-unit * 0.38f, unit * 0.38f),
                Offset(unit * 0.38f, unit * 0.38f)
            ).forEach { off ->
                drawCircle(PicoLime, unit * 0.42f, propCenter + off)
                drawCircle(JetInk, unit * 0.42f, propCenter + off, style = stroke)
            }
            drawCircle(PicoTeal, unit * 0.36f, propCenter)
            drawCircle(JetInk, unit * 0.36f, propCenter, style = stroke)
        }
        MainGameMode.COLOR_HUNT -> {
            val colors = listOf(PicoMagenta, PicoGold, PicoLime, PicoCobalt)
            colors.forEachIndexed { idx, col ->
                val sweep = 90f
                drawArc(
                    color = col,
                    startAngle = idx * sweep,
                    sweepAngle = sweep,
                    useCenter = true,
                    topLeft = Offset(propCenter.x - unit * 0.72f, propCenter.y - unit * 0.72f),
                    size = Size(unit * 1.44f, unit * 1.44f)
                )
            }
            drawCircle(JetInk, unit * 0.72f, propCenter, style = stroke)
            drawCircle(PureWhite, unit * 0.30f, propCenter)
            drawCircle(JetInk, unit * 0.30f, propCenter, style = Stroke(stroke.width * 0.7f))
        }
        MainGameMode.HOLE_IN_THE_WALL -> {
            drawRoundRect(PicoMagenta, Offset(propCenter.x - unit * 0.74f, propCenter.y - unit * 0.70f), Size(unit * 1.48f, unit * 1.40f), CornerRadius(unit * 0.18f))
            drawRoundRect(JetInk, Offset(propCenter.x - unit * 0.74f, propCenter.y - unit * 0.70f), Size(unit * 1.48f, unit * 1.40f), CornerRadius(unit * 0.18f), style = stroke)
            drawCircle(PureWhite, unit * 0.16f, Offset(propCenter.x, propCenter.y - unit * 0.34f))
            drawRoundRect(PureWhite, Offset(propCenter.x - unit * 0.22f, propCenter.y - unit * 0.14f), Size(unit * 0.44f, unit * 0.56f), CornerRadius(unit * 0.16f))
            drawLine(PureWhite, Offset(propCenter.x - unit * 0.48f, propCenter.y - unit * 0.26f), Offset(propCenter.x + unit * 0.48f, propCenter.y - unit * 0.26f), strokeWidth = stroke.width * 1.5f, cap = StrokeCap.Round)
        }
        MainGameMode.TIK_TIK_BANANA -> {
            drawCircle(PicoTangerine, unit * 0.72f, propCenter)
            drawCircle(JetInk, unit * 0.72f, propCenter, style = stroke)
            val fuse = Path().apply {
                moveTo(propCenter.x, propCenter.y - unit * 0.70f)
                quadraticTo(propCenter.x + unit * 0.28f, propCenter.y - unit * 0.98f, propCenter.x + unit * 0.54f, propCenter.y - unit * 0.80f)
            }
            drawPath(fuse, JetInk, style = Stroke(stroke.width * 0.95f, cap = StrokeCap.Round))
            drawCircle(PicoGold, unit * 0.20f, Offset(propCenter.x + unit * 0.56f, propCenter.y - unit * 0.78f))
            drawCircle(PureWhite, unit * 0.40f, propCenter)
            drawCircle(JetInk, unit * 0.40f, propCenter, style = Stroke(stroke.width * 0.65f))
        }
        else -> {
            val badgeFill = when (mode) {
                MainGameMode.DEEP_TALKS -> PicoTangerine
                MainGameMode.HUGOT -> PicoViolet
                MainGameMode.MOST_LIKELY_TO -> PicoCobalt
                MainGameMode.INSIDER -> PicoMagenta
                else -> PicoGold
            }
            val star = Path()
            val spikes = 10
            for (i in 0 until spikes * 2) {
                val r = if (i % 2 == 0) unit * 0.92f else unit * 0.54f
                val a = (i * 360f / (spikes * 2) - 90f) * PI / 180.0
                val pt = Offset(propCenter.x + (r * cos(a)).toFloat(), propCenter.y + (r * sin(a)).toFloat())
                if (i == 0) star.moveTo(pt.x, pt.y) else star.lineTo(pt.x, pt.y)
            }
            star.close()
            drawPath(star, badgeFill)
            drawPath(star, JetInk, style = stroke)
        }
    }
}
