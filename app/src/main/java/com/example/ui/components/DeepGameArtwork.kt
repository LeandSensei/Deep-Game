package com.example.ui.components

import androidx.compose.animation.animateColorAsState
import androidx.compose.animation.core.FastOutSlowInEasing
import androidx.compose.animation.core.RepeatMode
import androidx.compose.animation.core.Spring
import androidx.compose.animation.core.animateFloat
import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.animation.core.infiniteRepeatable
import androidx.compose.animation.core.rememberInfiniteTransition
import androidx.compose.animation.core.spring
import androidx.compose.animation.core.tween
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.interaction.MutableInteractionSource
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.offset
import androidx.compose.foundation.layout.size
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.rotate
import androidx.compose.ui.draw.scale
import androidx.compose.ui.geometry.CornerRadius
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.StrokeJoin
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.graphics.drawscope.rotate
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.hapticfeedback.HapticFeedbackType
import androidx.compose.ui.platform.LocalHapticFeedback
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.audio.LocalPartyAudio
import com.example.audio.SfxKind
import com.example.data.LocalReducedMotion
import com.example.ui.theme.BrandSunnyYellow
import com.example.ui.theme.ComicInk
import com.example.ui.theme.CrispWhite
import com.example.ui.theme.PicoAmber
import com.example.ui.theme.PicoBlue
import com.example.ui.theme.PicoDisplayFontFamily
import com.example.ui.theme.PicoGold
import com.example.ui.theme.PicoboomTheme
import com.example.ui.theme.SproutLeaf
import com.example.ui.theme.SproutLeafLight
import com.example.ui.theme.WarmCream
import kotlinx.coroutines.delay
import kotlin.math.PI
import kotlin.math.cos
import kotlin.math.sin

enum class MascotKind {
    SPARK_HOST,
    BLAZE_STAR,
    WAVEY_DIAL,
    CARD_PIP,
    BOLT_DARE,
    MYSTERY_CLUE,
    MONIKER_MASK,
    DOODLE_BRUSH,
    CIPHER_BOT,
    COUNCIL_OWL,
    HEIST_FOX,
    CLOVER_BUDDY,
    DEEP_LANTERN,
    SPROUT_POET,
    WHISPER_COIN,
    MIME_CLAPPER,
    JESTER_CROWN,
    SPOTLIGHT_BUD,
    AGENT_SHADES,
    MYSTERY_MASK,
    COLOR_CAM,
    WALL_DANCER,
    BANANA_BOMB
}

enum class MascotMood {
    NEUTRAL,
    ALERT,
    CELEBRATING,
    SAD,
    WARM,
    COVERING_EYES
}

/**
 * Unified Picoboom Googly-Eyed Object Mascot:
 * Carries each game's exact expressive character across Home, Lobby, Variations,
 * Setup, Privacy Drawers, Active Gameplay, Timers, Reveals, and Results screens.
 */
@Composable
fun DeepGameMascot(
    kind: MascotKind,
    modifier: Modifier = Modifier,
    size: Dp = 54.dp,
    animate: Boolean = true,
    mood: MascotMood = MascotMood.NEUTRAL,
    variantId: String? = null,
    tensionLevel: Float? = null,
    interactive: Boolean = true
) {
    val activeTheme = LocalActiveGameTheme.current
    val resolvedVariant = variantId ?: activeTheme.variantId
    val resolvedTension = (tensionLevel ?: activeTheme.tensionLevel).coerceIn(0f, 1f)
    val shouldAnimate = animate && !LocalReducedMotion.current
    val audio = LocalPartyAudio.current
    val haptic = LocalHapticFeedback.current

    var bounceTrigger by remember { mutableIntStateOf(0) }
    var isTapJumping by remember { mutableStateOf(false) }
    var isBlinking by remember { mutableStateOf(false) }

    LaunchedEffect(bounceTrigger) {
        if (bounceTrigger > 0) {
            isTapJumping = true
            delay(260)
            isTapJumping = false
        }
    }

    LaunchedEffect(shouldAnimate, mood) {
        if (!shouldAnimate || mood == MascotMood.ALERT || mood == MascotMood.COVERING_EYES) {
            isBlinking = false
            return@LaunchedEffect
        }
        while (true) {
            delay(2800L + (kind.ordinal * 230L) % 1400L)
            isBlinking = true
            delay(135L)
            isBlinking = false
        }
    }

    val tapScaleX by animateFloatAsState(
        targetValue = if (isTapJumping) 1.18f else 1f,
        animationSpec = spring(dampingRatio = Spring.DampingRatioMediumBouncy, stiffness = Spring.StiffnessMedium),
        label = "mascotTapX"
    )
    val tapScaleY by animateFloatAsState(
        targetValue = if (isTapJumping) 0.86f else 1f,
        animationSpec = spring(dampingRatio = Spring.DampingRatioMediumBouncy, stiffness = Spring.StiffnessMedium),
        label = "mascotTapY"
    )
    val tapLiftY by animateFloatAsState(
        targetValue = if (isTapJumping) -10f else 0f,
        animationSpec = spring(dampingRatio = Spring.DampingRatioMediumBouncy, stiffness = Spring.StiffnessMedium),
        label = "mascotTapLift"
    )

    val transition = rememberInfiniteTransition(label = "mascotMotion")
    val bobAmplitude = when {
        mood == MascotMood.CELEBRATING -> 4.6f
        mood == MascotMood.ALERT || resolvedTension > 0.5f -> 3.2f + resolvedTension * 1.4f
        mood == MascotMood.WARM -> 2.8f
        mood == MascotMood.SAD -> 1.2f
        else -> 2.8f
    }
    val bobDuration = when {
        mood == MascotMood.CELEBRATING -> 640
        mood == MascotMood.ALERT || resolvedTension > 0.5f -> (820 - (resolvedTension * 340f).toInt()).coerceAtLeast(380)
        mood == MascotMood.WARM -> 1450
        mood == MascotMood.SAD -> 1650
        else -> 1120
    }
    val bobOffset by transition.animateFloat(
        initialValue = -bobAmplitude,
        targetValue = bobAmplitude,
        animationSpec = infiniteRepeatable(
            animation = tween(durationMillis = bobDuration, easing = FastOutSlowInEasing),
            repeatMode = RepeatMode.Reverse
        ),
        label = "mascotBob"
    )
    val tiltRange = when {
        mood == MascotMood.CELEBRATING -> 6.5f
        mood == MascotMood.ALERT || resolvedTension > 0.55f -> 4.5f + resolvedTension * 3f
        else -> 3.5f
    }
    val tiltDeg by transition.animateFloat(
        initialValue = -tiltRange,
        targetValue = tiltRange,
        animationSpec = infiniteRepeatable(
            animation = tween(durationMillis = (1400 - (resolvedTension * 550f).toInt()).coerceAtLeast(520), easing = FastOutSlowInEasing),
            repeatMode = RepeatMode.Reverse
        ),
        label = "mascotTilt"
    )
    val breathScale by transition.animateFloat(
        initialValue = 0.965f,
        targetValue = if (mood == MascotMood.CELEBRATING) 1.07f else 1.035f,
        animationSpec = infiniteRepeatable(
            animation = tween(durationMillis = 1220, easing = FastOutSlowInEasing),
            repeatMode = RepeatMode.Reverse
        ),
        label = "mascotBreath"
    )
    val eyePhase by transition.animateFloat(
        initialValue = 0f,
        targetValue = (2.0 * PI).toFloat(),
        animationSpec = infiniteRepeatable(
            animation = tween(durationMillis = 3600, easing = FastOutSlowInEasing),
            repeatMode = RepeatMode.Restart
        ),
        label = "mascotEyes"
    )

    val actualOffset = if (shouldAnimate) bobOffset else 0f
    val actualTilt = if (shouldAnimate) tiltDeg else 0f
    val actualScale = if (shouldAnimate) breathScale else 1f
    val lookX = if (shouldAnimate) cos(eyePhase) * (0.45f + resolvedTension * 0.4f) else 0f
    val lookY = if (shouldAnimate) sin(eyePhase * 2f) * 0.35f else 0f

    val interactionModifier = if (interactive) {
        Modifier
            .semantics { contentDescription = "Interactive game mascot" }
            .clickable(
                interactionSource = remember { MutableInteractionSource() },
                indication = null,
                role = Role.Button,
                onClick = {
                    bounceTrigger++
                    haptic.performHapticFeedback(HapticFeedbackType.TextHandleMove)
                    audio.playSfx(SfxKind.MASCOT_BOUNCE)
                }
            )
    } else {
        Modifier
    }

    val eyeState = GooglyEyeState(
        lookX = lookX,
        lookY = lookY,
        isBlinking = isBlinking,
        tensionLevel = resolvedTension,
        animPhase = if (shouldAnimate) eyePhase else 0f
    )

    Canvas(
        modifier = modifier
            .size(size)
            .then(interactionModifier)
            .offset(y = (actualOffset + tapLiftY).dp)
            .graphicsLayer {
                scaleX = actualScale * tapScaleX
                scaleY = actualScale * tapScaleY
                rotationZ = actualTilt
            }
    ) {
        val w = this.size.width
        val h = this.size.height
        val stroke = w * 0.075f

        when (kind) {
            MascotKind.SPARK_HOST -> drawSparkHostStar(w, h, stroke, mood, eyeState)
            MascotKind.BLAZE_STAR,
            MascotKind.CARD_PIP,
            MascotKind.BOLT_DARE -> drawCupidMascot(w, h, stroke, mood, eyeState)
            MascotKind.WAVEY_DIAL -> drawDialGaugeMascot(w, h, stroke, mood, eyeState)
            MascotKind.MYSTERY_CLUE -> drawPencilMascot(w, h, stroke, mood, eyeState)
            MascotKind.MONIKER_MASK -> drawTheaterMaskMascot(w, h, stroke, mood, eyeState)
            MascotKind.DOODLE_BRUSH -> drawCrayonMascot(w, h, stroke, mood, eyeState)
            MascotKind.CIPHER_BOT -> drawWalkieTalkieMascot(w, h, stroke, mood, eyeState)
            MascotKind.COUNCIL_OWL -> drawScrollMascot(w, h, stroke, mood, eyeState)
            MascotKind.HEIST_FOX -> drawMagnifyingGlassMascot(w, h, stroke, mood, eyeState)
            MascotKind.CLOVER_BUDDY -> drawCloverMascot(w, h, stroke, mood, eyeState)
            MascotKind.DEEP_LANTERN -> drawLanternMascot(w, h, stroke, mood, eyeState)
            MascotKind.SPROUT_POET -> drawCrackedHeartMascot(w, h, stroke, mood, eyeState)
            MascotKind.WHISPER_COIN -> drawQuestionMarkMascot(w, h, stroke, mood, eyeState)
            MascotKind.MIME_CLAPPER -> drawClapperboardMascot(w, h, stroke, mood, eyeState)
            MascotKind.JESTER_CROWN -> drawMicKingMascot(w, h, stroke, mood, eyeState)
            MascotKind.SPOTLIGHT_BUD -> drawTrophyMascot(w, h, stroke, mood, eyeState)
            MascotKind.AGENT_SHADES -> drawSpyFolderMascot(w, h, stroke, mood, eyeState)
            MascotKind.MYSTERY_MASK -> drawHourglassMascot(w, h, stroke, mood, eyeState)
            MascotKind.COLOR_CAM -> drawPolaroidCameraMascot(w, h, stroke, mood, eyeState)
            MascotKind.WALL_DANCER -> drawBlueBrickWallMascot(w, h, stroke, mood, eyeState)
            MascotKind.BANANA_BOMB -> drawBananaMascot(w, h, stroke, mood, eyeState)
        }

        drawVariantAccessory(w, h, stroke, resolvedVariant)

        if (mood == MascotMood.CELEBRATING) {
            draw4PointSparkle(w * 0.14f, h * 0.16f, w * 0.065f, PicoAmber, stroke)
            draw4PointSparkle(w * 0.87f, h * 0.18f, w * 0.075f, SproutLeafLight, stroke)
        } else if (mood == MascotMood.ALERT || resolvedTension > 0.65f) {
            drawSweatDrops(w, h, stroke, intensity = 1.15f)
        }
    }
}

@Composable
fun ModeHeroArtwork(
    mascot: MascotKind,
    accentColor: Color,
    modifier: Modifier = Modifier,
    variantId: String? = null
) {
    val stageBg = PicoboomTheme.colors.stageBg
    val animAccent by animateColorAsState(
        targetValue = accentColor,
        animationSpec = tween(durationMillis = 360),
        label = "heroAccent"
    )
    Box(
        modifier = modifier.fillMaxWidth().background(animAccent),
        contentAlignment = Alignment.Center
    ) {
        LivingThemedBackdropLayer(
            mode = LocalActiveGameTheme.current.mode,
            variantId = variantId ?: LocalActiveGameTheme.current.variantId,
            tensionLevel = 0f,
            celebrating = false,
            subtleShell = false
        )

        DeepGameMascot(
            kind = mascot,
            size = 116.dp,
            animate = true,
            mood = MascotMood.NEUTRAL,
            variantId = variantId,
            modifier = Modifier.offset(y = (-4).dp)
        )

        val bottomFadeBrush = remember(stageBg) {
            Brush.verticalGradient(colors = listOf(Color.Transparent, stageBg))
        }
        Box(
            modifier = Modifier
                .fillMaxWidth()
                .height(48.dp)
                .align(Alignment.BottomCenter)
                .background(bottomFadeBrush)
        )
    }
}

/**
 * Original "DEEP GAME" splash lockup: fanned comic cards + googly-eyed Star Host emblem
 * above heavy double-outlined uppercase wordmark.
 */
@Composable
fun DeepGameLogoLockup(
    modifier: Modifier = Modifier,
    animate: Boolean = true
) {
    val shouldAnimate = animate && !LocalReducedMotion.current
    val transition = rememberInfiniteTransition(label = "logoLockup")
    val pulse by transition.animateFloat(
        initialValue = 1f,
        targetValue = 1.045f,
        animationSpec = infiniteRepeatable(
            animation = tween(durationMillis = 1350, easing = FastOutSlowInEasing),
            repeatMode = RepeatMode.Reverse
        ),
        label = "logoPulse"
    )

    Column(
        modifier = modifier.scale(if (shouldAnimate) pulse else 1f),
        horizontalAlignment = Alignment.CenterHorizontally
    ) {
        Box(
            modifier = Modifier.size(116.dp),
            contentAlignment = Alignment.Center
        ) {
            Canvas(modifier = Modifier.fillMaxSize()) {
                val w = size.width
                val h = size.height
                val stroke = w * 0.055f

                rotate(degrees = 8f, pivot = Offset(w * 0.54f, h * 0.56f)) {
                    drawRoundRect(
                        color = ComicInk,
                        topLeft = Offset(w * 0.24f, h * 0.20f),
                        size = Size(w * 0.56f, h * 0.66f),
                        cornerRadius = CornerRadius(w * 0.14f, w * 0.14f)
                    )
                }

                rotate(degrees = -14f, pivot = Offset(w * 0.45f, h * 0.52f)) {
                    drawRoundRect(
                        color = PicoBlue,
                        topLeft = Offset(w * 0.18f, h * 0.16f),
                        size = Size(w * 0.52f, h * 0.62f),
                        cornerRadius = CornerRadius(w * 0.13f, w * 0.13f)
                    )
                    drawRoundRect(
                        color = ComicInk,
                        topLeft = Offset(w * 0.18f, h * 0.16f),
                        size = Size(w * 0.52f, h * 0.62f),
                        cornerRadius = CornerRadius(w * 0.13f, w * 0.13f),
                        style = Stroke(width = stroke, join = StrokeJoin.Round)
                    )
                }

                rotate(degrees = 9f, pivot = Offset(w * 0.56f, h * 0.52f)) {
                    drawRoundRect(
                        color = PicoAmber,
                        topLeft = Offset(w * 0.27f, h * 0.15f),
                        size = Size(w * 0.54f, h * 0.64f),
                        cornerRadius = CornerRadius(w * 0.14f, w * 0.14f)
                    )
                    drawRoundRect(
                        color = ComicInk,
                        topLeft = Offset(w * 0.27f, h * 0.15f),
                        size = Size(w * 0.54f, h * 0.64f),
                        cornerRadius = CornerRadius(w * 0.14f, w * 0.14f),
                        style = Stroke(width = stroke, join = StrokeJoin.Round)
                    )
                }

                drawCircle(color = SproutLeaf, radius = w * 0.08f, center = Offset(w * 0.82f, h * 0.18f))
                drawCircle(color = ComicInk, radius = w * 0.08f, center = Offset(w * 0.82f, h * 0.18f), style = Stroke(width = stroke * 0.75f))
            }

            DeepGameMascot(
                kind = MascotKind.SPARK_HOST,
                size = 76.dp,
                animate = shouldAnimate,
                mood = MascotMood.CELEBRATING,
                modifier = Modifier.offset(x = 2.dp, y = (-2).dp)
            )
        }

        Spacer(modifier = Modifier.height(6.dp))

        Box(modifier = Modifier.rotate(-2.5f)) {
            Column(horizontalAlignment = Alignment.CenterHorizontally) {
                DoubleOutlinedStickerText(
                    text = "DEEP",
                    fontSize = 56.sp,
                    lineHeight = 52.sp,
                    fillColor = CrispWhite,
                    outerStrokeDp = 12.dp,
                    innerStrokeDp = 6.5.dp,
                    shadowOffsetDp = 5.dp,
                    maxLines = 1,
                    fontFamily = PicoDisplayFontFamily
                )
                DoubleOutlinedStickerText(
                    text = "GAME",
                    fontSize = 58.sp,
                    lineHeight = 54.sp,
                    fillColor = BrandSunnyYellow,
                    outerStrokeDp = 12.dp,
                    innerStrokeDp = 6.5.dp,
                    shadowOffsetDp = 5.dp,
                    maxLines = 1,
                    fontFamily = PicoDisplayFontFamily,
                    modifier = Modifier.offset(y = (-8).dp)
                )
            }
        }
    }
}
