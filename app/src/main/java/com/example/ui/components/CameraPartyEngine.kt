package com.example.ui.components

import android.Manifest
import android.content.pm.PackageManager
import android.graphics.Bitmap
import android.media.AudioManager
import android.media.ToneGenerator
import android.os.Build
import android.util.Log
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.contract.ActivityResultContracts
import androidx.camera.core.CameraSelector
import androidx.camera.view.CameraController
import androidx.camera.view.LifecycleCameraController
import androidx.camera.view.PreviewView
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.DisposableEffect
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.toArgb
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.compose.ui.viewinterop.AndroidView
import androidx.core.content.ContextCompat
import androidx.lifecycle.compose.LocalLifecycleOwner
import com.example.ui.theme.JetInk
import com.example.ui.theme.PicoCobalt
import com.example.ui.theme.PicoElectricGreen
import com.example.ui.theme.PicoGold
import com.example.ui.theme.PicoMagenta
import com.example.ui.theme.PureBlack
import com.example.ui.theme.PureWhite
import com.example.ui.theme.UiSansFontFamily
import kotlin.math.abs
import kotlin.math.max
import kotlin.math.min
import kotlin.math.roundToInt
import kotlin.math.sqrt

// =========================================================================
// 1. TARGET COLOR CATALOG & REAL RGB / HSL PERCEPTUAL SCORING ENGINE
// =========================================================================

data class TargetColorSpec(
    val name: String,
    val color: Color,
    val hint: String
)

data class ColorMatchResult(
    val capturedColor: Color,
    val targetHex: String,
    val capturedHex: String,
    val accuracyPercent: Int,
    val verdictLabel: String
)

object ColorAccuracyEngine {

    val TARGET_COLORS: List<TargetColorSpec> = listOf(
        TargetColorSpec("Crimson Red", Color(0xFFE51937), "Shoes, soda cans, apples, stop signs"),
        TargetColorSpec("Electric Cyan", Color(0xFF00D2E6), "Water bottles, neon pens, phone cases"),
        TargetColorSpec("Neon Lime", Color(0xFF4CD92B), "Highlighter caps, tennis balls, leaves"),
        TargetColorSpec("Sunset Orange", Color(0xFFFF6A1A), "Citrus fruit, snack bags, hoodies"),
        TargetColorSpec("Royal Purple", Color(0xFF8327E8), "Grape packaging, tote bags, cushions"),
        TargetColorSpec("Canary Yellow", Color(0xFFFFD814), "Bananas, sticky notes, yellow mugs"),
        TargetColorSpec("Hot Magenta", Color(0xFFFF1E7A), "Lip gloss, coasters, notebooks"),
        TargetColorSpec("Cobalt Blue", Color(0xFF1D66FF), "Denim jackets, caps, book spines"),
        TargetColorSpec("Mint Teal", Color(0xFF18C9A8), "Toothpaste tubes, ceramics, lanyards"),
        TargetColorSpec("Emerald Green", Color(0xFF0D9E52), "Houseplants, cards, olive bottles"),
        TargetColorSpec("Coral Pink", Color(0xFFFF6E87), "Blankets, stickers, sneakers"),
        TargetColorSpec("Amber Gold", Color(0xFFFFAA00), "Wooden furniture, honey, brass keys")
    )

    fun scoreBitmapCenterReticle(
        bitmap: Bitmap,
        targetColor: Color,
        reticleFraction: Float = 0.22f
    ): ColorMatchResult {
        val w = bitmap.width.coerceAtLeast(1)
        val h = bitmap.height.coerceAtLeast(1)
        val boxW = (w * reticleFraction).roundToInt().coerceIn(1, w)
        val boxH = (h * reticleFraction).roundToInt().coerceIn(1, h)
        val startX = ((w - boxW) / 2).coerceIn(0, w - 1)
        val startY = ((h - boxH) / 2).coerceIn(0, h - 1)
        val endX = (startX + boxW).coerceAtMost(w)
        val endY = (startY + boxH).coerceAtMost(h)

        val stepX = max(1, boxW / 24)
        val stepY = max(1, boxH / 24)

        var sumR = 0L
        var sumG = 0L
        var sumB = 0L
        var count = 0L

        var y = startY
        while (y < endY) {
            var x = startX
            while (x < endX) {
                val pixel = bitmap.getPixel(x, y)
                sumR += android.graphics.Color.red(pixel)
                sumG += android.graphics.Color.green(pixel)
                sumB += android.graphics.Color.blue(pixel)
                count++
                x += stepX
            }
            y += stepY
        }

        val safeCount = count.coerceAtLeast(1L)
        val avgR = (sumR / safeCount).toInt().coerceIn(0, 255)
        val avgG = (sumG / safeCount).toInt().coerceIn(0, 255)
        val avgB = (sumB / safeCount).toInt().coerceIn(0, 255)
        val capturedColor = Color(red = avgR / 255f, green = avgG / 255f, blue = avgB / 255f, alpha = 1f)
        return scoreSwatchColor(capturedColor, targetColor)
    }

    fun scoreSwatchColor(sampledColor: Color, targetColor: Color): ColorMatchResult {
        val (h1, s1, l1) = rgbToHsl(targetColor.red, targetColor.green, targetColor.blue)
        val (h2, s2, l2) = rgbToHsl(sampledColor.red, sampledColor.green, sampledColor.blue)

        // Redmean-weighted perceptual RGB distance normalized to 0..1
        val rMean = (targetColor.red + sampledColor.red) * 0.5f
        val dR = targetColor.red - sampledColor.red
        val dG = targetColor.green - sampledColor.green
        val dB = targetColor.blue - sampledColor.blue
        val weightedRgbDist = sqrt(
            (2f + rMean) * dR * dR +
                4f * dG * dG +
                (3f - rMean) * dB * dB
        ) / 3.0f // max possible sqrt(9) = 3.0

        // Circular hue distance (0..180 mapped to 0..1)
        val rawHueDiff = abs(h1 - h2)
        val circularHue = min(rawHueDiff, 360f - rawHueDiff) / 180f
        // Down-weight hue error slightly when saturation is very low (near neutral lighting)
        val satFactor = ((s1 + s2) * 0.5f).coerceIn(0.25f, 1f)
        val hueDist = circularHue * satFactor
        val satDist = abs(s1 - s2)
        val lightDist = abs(l1 - l2)

        val hslDist = (hueDist * 0.58f) + (satDist * 0.22f) + (lightDist * 0.20f)
        val combinedDist = ((weightedRgbDist * 0.50f) + (hslDist * 0.50f)).coerceIn(0f, 1f)

        // Smooth perceptual curve so spot-on lighting still reaches 90–100%
        val accuracy = ((1f - combinedDist * 1.12f).coerceIn(0f, 1f) * 100f)
            .roundToInt()
            .coerceIn(0, 100)

        val verdict = when {
            accuracy >= 90 -> "BULLSEYE!"
            accuracy >= 75 -> "SPOT ON!"
            accuracy >= 55 -> "CLOSE HUE!"
            accuracy >= 35 -> "WARMING UP"
            else -> "WAY OFF!"
        }

        return ColorMatchResult(
            capturedColor = sampledColor,
            targetHex = colorToHex(targetColor),
            capturedHex = colorToHex(sampledColor),
            accuracyPercent = accuracy,
            verdictLabel = verdict
        )
    }

    fun rgbToHsl(r: Float, g: Float, b: Float): Triple<Float, Float, Float> {
        val maxC = max(r, max(g, b))
        val minC = min(r, min(g, b))
        val delta = maxC - minC
        val l = (maxC + minC) * 0.5f
        val s = if (delta < 0.0001f) {
            0f
        } else {
            delta / (1f - abs(2f * l - 1f)).coerceAtLeast(0.0001f)
        }
        val h = when {
            delta < 0.0001f -> 0f
            maxC == r -> 60f * (((g - b) / delta) % 6f)
            maxC == g -> 60f * (((b - r) / delta) + 2f)
            else -> 60f * (((r - g) / delta) + 4f)
        }.let { if (it < 0f) it + 360f else it }
        return Triple(h, s.coerceIn(0f, 1f), l.coerceIn(0f, 1f))
    }

    fun colorToHex(color: Color): String {
        val argb = color.toArgb()
        return String.format("#%06X", 0xFFFFFF and argb)
    }
}

// =========================================================================
// 2. IN-MEMORY CAMERAX PREVIEW & BITMAP CAPTURE SURFACE (ZERO NETWORK / DISK)
// =========================================================================

fun captureBitmapFromPreview(previewView: PreviewView?, maxDimension: Int = 720): Bitmap? {
    val raw = previewView?.bitmap ?: return null
    val w = raw.width
    val h = raw.height
    if (w <= 0 || h <= 0) return null
    val longest = max(w, h)
    if (longest <= maxDimension) return raw
    val ratio = maxDimension.toFloat() / longest.toFloat()
    val targetW = (w * ratio).roundToInt().coerceAtLeast(1)
    val targetH = (h * ratio).roundToInt().coerceAtLeast(1)
    return Bitmap.createScaledBitmap(raw, targetW, targetH, true)
}

@Composable
fun CameraPartyPreviewSurface(
    useFrontCamera: Boolean,
    active: Boolean,
    onPreviewViewReady: (PreviewView) -> Unit,
    onUseFallbackMode: () -> Unit,
    modifier: Modifier = Modifier,
    accentColor: Color = PicoCobalt,
    permissionHeadline: String = "TURN ON CAMERA?",
    permissionSubtitle: String = "Camera frames stay 100% on your phone in memory and are never uploaded.",
    hapticsEnabled: Boolean = true
) {
    val context = LocalContext.current
    val lifecycleOwner = LocalLifecycleOwner.current

    val hasCameraHardware = remember(context) {
        val pm = context.packageManager
        pm.hasSystemFeature(PackageManager.FEATURE_CAMERA_ANY) ||
            pm.hasSystemFeature(PackageManager.FEATURE_CAMERA_FRONT)
    }

    var hasCameraPermission by remember {
        mutableStateOf(
            ContextCompat.checkSelfPermission(context, Manifest.permission.CAMERA) ==
                PackageManager.PERMISSION_GRANTED
        )
    }
    var permissionDeniedOnce by remember { mutableStateOf(false) }
    var cameraInitFailed by remember { mutableStateOf(!hasCameraHardware) }

    val permissionLauncher = rememberLauncherForActivityResult(
        contract = ActivityResultContracts.RequestPermission()
    ) { granted ->
        hasCameraPermission = granted
        if (!granted) {
            permissionDeniedOnce = true
        }
    }

    LaunchedEffect(active, hasCameraPermission, hasCameraHardware) {
        if (active && hasCameraHardware && !hasCameraPermission && !permissionDeniedOnce) {
            permissionLauncher.launch(Manifest.permission.CAMERA)
        }
    }

    if (cameraInitFailed) {
        CameraUnavailableInlineBanner(
            title = "NO CAMERA DETECTED",
            subtitle = "This device does not expose an active camera lens. Use card mode instead!",
            accentColor = accentColor,
            primaryLabel = "Play Card Mode",
            onPrimaryClick = onUseFallbackMode,
            hapticsEnabled = hapticsEnabled,
            modifier = modifier
        )
        return
    }

    if (!hasCameraPermission) {
        CameraUnavailableInlineBanner(
            title = permissionHeadline,
            subtitle = if (permissionDeniedOnce) {
                "Camera permission is off. Allow camera access or switch to interactive card mode."
            } else {
                permissionSubtitle
            },
            accentColor = accentColor,
            primaryLabel = "Allow Camera",
            onPrimaryClick = { permissionLauncher.launch(Manifest.permission.CAMERA) },
            secondaryLabel = "Play Without Camera",
            onSecondaryClick = onUseFallbackMode,
            hapticsEnabled = hapticsEnabled,
            modifier = modifier
        )
        return
    }

    val cameraController = remember(context) {
        LifecycleCameraController(context).apply {
            setEnabledUseCases(CameraController.IMAGE_CAPTURE)
        }
    }

    LaunchedEffect(cameraController, useFrontCamera, active) {
        if (!active) return@LaunchedEffect
        val preferred = if (useFrontCamera) {
            CameraSelector.DEFAULT_FRONT_CAMERA
        } else {
            CameraSelector.DEFAULT_BACK_CAMERA
        }
        val alternate = if (useFrontCamera) {
            CameraSelector.DEFAULT_BACK_CAMERA
        } else {
            CameraSelector.DEFAULT_FRONT_CAMERA
        }
        runCatching {
            cameraController.initializationFuture.addListener(
                {
                    runCatching {
                        when {
                            cameraController.hasCamera(preferred) -> cameraController.cameraSelector = preferred
                            cameraController.hasCamera(alternate) -> cameraController.cameraSelector = alternate
                            else -> cameraInitFailed = true
                        }
                    }.onFailure {
                        Log.w("CameraPartyEngine", "Lens check failed", it)
                    }
                },
                ContextCompat.getMainExecutor(context)
            )
        }.onFailure {
            Log.w("CameraPartyEngine", "Failed selecting camera", it)
            cameraInitFailed = true
        }
    }

    DisposableEffect(lifecycleOwner, cameraController, active) {
        if (active) {
            runCatching {
                cameraController.bindToLifecycle(lifecycleOwner)
            }.onFailure {
                Log.w("CameraPartyEngine", "Camera bind failed", it)
                cameraInitFailed = true
            }
        }
        onDispose {
            runCatching { cameraController.unbind() }
        }
    }

    Box(modifier = modifier.background(PureBlack)) {
        AndroidView(
            factory = { ctx ->
                PreviewView(ctx).apply {
                    implementationMode = PreviewView.ImplementationMode.COMPATIBLE
                    scaleType = PreviewView.ScaleType.FILL_CENTER
                    controller = cameraController
                    onPreviewViewReady(this)
                }
            },
            update = { view ->
                if (view.controller !== cameraController) {
                    view.controller = cameraController
                }
                onPreviewViewReady(view)
            },
            modifier = Modifier
                .fillMaxSize()
                .testTag("camera_party_preview_view")
        )
    }
}

@Composable
private fun CameraUnavailableInlineBanner(
    title: String,
    subtitle: String,
    accentColor: Color,
    primaryLabel: String,
    onPrimaryClick: () -> Unit,
    hapticsEnabled: Boolean,
    modifier: Modifier = Modifier,
    secondaryLabel: String? = null,
    onSecondaryClick: (() -> Unit)? = null
) {
    Box(
        modifier = modifier
            .background(PureBlack)
            .padding(20.dp),
        contentAlignment = Alignment.Center
    ) {
        Surface(
            shape = RoundedCornerShape(26.dp),
            color = Color(0xFF141418),
            border = BorderStroke(1.5.dp, PureWhite.copy(alpha = 0.16f)),
            modifier = Modifier.fillMaxWidth()
        ) {
            Column(
                modifier = Modifier.padding(horizontal = 20.dp, vertical = 22.dp),
                horizontalAlignment = Alignment.CenterHorizontally
            ) {
                StickerIcon(
                    kind = StickerIconKind.CAMERA_SNAP,
                    size = 46.dp,
                    primaryColor = accentColor
                )
                Spacer(modifier = Modifier.height(12.dp))
                PicoboomDisplayText(
                    text = title,
                    fontSize = 22.sp,
                    fillColor = PureWhite,
                    outlineColor = JetInk,
                    strokeDp = 4.dp,
                    textAlign = TextAlign.Center
                )
                Spacer(modifier = Modifier.height(8.dp))
                Text(
                    text = subtitle,
                    fontFamily = UiSansFontFamily,
                    fontWeight = FontWeight.Medium,
                    fontSize = 14.sp,
                    lineHeight = 20.sp,
                    color = PureWhite.copy(alpha = 0.82f),
                    textAlign = TextAlign.Center
                )
                Spacer(modifier = Modifier.height(18.dp))
                PicoboomSolidPillButton(
                    text = primaryLabel,
                    onClick = onPrimaryClick,
                    containerColor = PicoElectricGreen,
                    contentColor = PureWhite,
                    height = 50.dp,
                    fontSize = 15.sp,
                    hapticsEnabled = hapticsEnabled,
                    modifier = Modifier.fillMaxWidth(),
                    testTag = "camera_permission_primary_btn"
                )
                if (!secondaryLabel.isNullOrBlank() && onSecondaryClick != null) {
                    Spacer(modifier = Modifier.height(10.dp))
                    PicoboomSolidPillButton(
                        text = secondaryLabel,
                        onClick = onSecondaryClick,
                        containerColor = Color(0xFF26262C),
                        contentColor = PureWhite,
                        height = 48.dp,
                        fontSize = 14.sp,
                        hapticsEnabled = hapticsEnabled,
                        modifier = Modifier.fillMaxWidth(),
                        testTag = "camera_fallback_btn"
                    )
                }
            }
        }
    }
}

// =========================================================================
// 3. ESCALATING SOUND EFFECTS ENGINE (SAFE TONE GENERATOR WRAPPER)
// =========================================================================

class CameraPartySoundPlayer(private val enabled: Boolean) {
    private val toneGenerator: ToneGenerator? = if (enabled && com.example.audio.PartyAudioEngine.sharedInstance == null) {
        runCatching { ToneGenerator(AudioManager.STREAM_MUSIC, 85) }.getOrNull()
    } else {
        null
    }

    fun playTick(urgent: Boolean = false) {
        if (!enabled) return
        val engine = com.example.audio.PartyAudioEngine.sharedInstance
        if (engine != null) {
            engine.playSfx(
                if (urgent) com.example.audio.SfxKind.TIMER_URGENT else com.example.audio.SfxKind.TIMER_TICK
            )
            return
        }
        runCatching {
            toneGenerator?.startTone(
                if (urgent) ToneGenerator.TONE_PROP_BEEP2 else ToneGenerator.TONE_PROP_BEEP,
                if (urgent) 90 else 65
            )
        }
    }

    fun playCountdownBeep(finalBeep: Boolean = false) {
        if (!enabled) return
        val engine = com.example.audio.PartyAudioEngine.sharedInstance
        if (engine != null) {
            engine.playSfx(
                if (finalBeep) com.example.audio.SfxKind.TWIST_REVEAL else com.example.audio.SfxKind.TIMER_URGENT
            )
            return
        }
        runCatching {
            toneGenerator?.startTone(
                if (finalBeep) ToneGenerator.TONE_PROP_ACK else ToneGenerator.TONE_DTMF_5,
                if (finalBeep) 220 else 110
            )
        }
    }

    fun playShutterSnap() {
        if (!enabled) return
        val engine = com.example.audio.PartyAudioEngine.sharedInstance
        if (engine != null) {
            engine.playSfx(com.example.audio.SfxKind.CARD_FLIP)
            return
        }
        runCatching {
            toneGenerator?.startTone(ToneGenerator.TONE_PROP_ACK, 150)
        }
    }

    fun playPassBlip() {
        if (!enabled) return
        val engine = com.example.audio.PartyAudioEngine.sharedInstance
        if (engine != null) {
            engine.playSfx(com.example.audio.SfxKind.SCORE_UP)
            return
        }
        runCatching {
            toneGenerator?.startTone(ToneGenerator.TONE_PROP_PROMPT, 85)
        }
    }

    fun playBoomExplosion() {
        if (!enabled) return
        val engine = com.example.audio.PartyAudioEngine.sharedInstance
        if (engine != null) {
            engine.playSfx(com.example.audio.SfxKind.BUZZER_BOOM)
            return
        }
        runCatching {
            toneGenerator?.startTone(ToneGenerator.TONE_CDMA_EMERGENCY_RINGBACK, 480)
        }
    }

    fun playVictoryChime() {
        if (!enabled) return
        val engine = com.example.audio.PartyAudioEngine.sharedInstance
        if (engine != null) {
            engine.playSfx(com.example.audio.SfxKind.WIN_FANFARE)
            return
        }
        runCatching {
            toneGenerator?.startTone(ToneGenerator.TONE_SUP_CONFIRM, 260)
        }
    }

    fun release() {
        runCatching { toneGenerator?.release() }
    }
}

@Composable
fun rememberCameraPartySoundPlayer(enabled: Boolean = true): CameraPartySoundPlayer {
    val player = remember(enabled) { CameraPartySoundPlayer(enabled) }
    DisposableEffect(player) {
        onDispose { player.release() }
    }
    return player
}
