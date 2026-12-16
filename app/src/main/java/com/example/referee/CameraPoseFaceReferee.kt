package com.example.referee

import android.Manifest
import android.content.pm.PackageManager
import android.util.Log
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.contract.ActivityResultContracts
import androidx.annotation.OptIn
import androidx.camera.core.CameraSelector
import androidx.camera.core.ExperimentalGetImage
import androidx.camera.core.ImageAnalysis
import androidx.camera.core.Preview
import androidx.camera.lifecycle.ProcessCameraProvider
import androidx.camera.view.PreviewView
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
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
import androidx.compose.runtime.mutableFloatStateOf
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberUpdatedState
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.compose.ui.viewinterop.AndroidView
import androidx.core.content.ContextCompat
import androidx.lifecycle.compose.LocalLifecycleOwner
import com.example.ui.components.PicoboomDisplayText
import com.example.ui.components.PicoboomSolidPillButton
import com.example.ui.theme.JetInk
import com.example.ui.theme.PicoCobalt
import com.example.ui.theme.PicoElectricGreen
import com.example.ui.theme.PicoGold
import com.example.ui.theme.PureBlack
import com.example.ui.theme.PureWhite
import com.example.ui.theme.UiSansFontFamily
import com.google.mlkit.vision.common.InputImage
import com.google.mlkit.vision.face.FaceDetection
import com.google.mlkit.vision.face.FaceDetectorOptions
import com.google.mlkit.vision.pose.Pose
import com.google.mlkit.vision.pose.PoseDetection
import com.google.mlkit.vision.pose.PoseLandmark
import com.google.mlkit.vision.pose.defaults.PoseDetectorOptions
import java.util.concurrent.Executors
import kotlin.math.abs
import kotlin.math.hypot
import kotlin.math.roundToInt

enum class CameraRefereeMode {
    POSE_SILHOUETTE,
    FREEZE_MOTION,
    EXPRESSION_SMILE_WINK
}

enum class PoseTargetArchetype {
    ARMS_UP,
    T_POSE,
    LEAN_SIDE,
    SQUAT_LOW,
    STAR_SPREAD
}

data class CameraVisionVerdict(
    val poseAlignmentPercent: Int = 0,
    val poseDetected: Boolean = false,
    val isFrozen: Boolean = true,
    val motionScore: Float = 0f,
    val faceDetected: Boolean = false,
    val smilePercent: Int = 0,
    val isSmiling: Boolean = false,
    val isWinking: Boolean = false,
    val statusLabel: String = "Ready"
)

/**
 * 100% offline ML Kit Pose & Face Referee analyzer.
 */
object PoseFaceScorer {

    fun inferArchetype(poseTitle: String): PoseTargetArchetype {
        val lower = poseTitle.lowercase()
        return when {
            "t-pose" in lower || "plane" in lower || "cross" in lower || "spread" in lower -> PoseTargetArchetype.T_POSE
            "squat" in lower || "crouch" in lower || "crab" in lower || "duck" in lower -> PoseTargetArchetype.SQUAT_LOW
            "lean" in lower || "tilt" in lower || "matrix" in lower || "tree" in lower -> PoseTargetArchetype.LEAN_SIDE
            "star" in lower || "jump" in lower || "disco" in lower -> PoseTargetArchetype.STAR_SPREAD
            else -> PoseTargetArchetype.ARMS_UP
        }
    }

    fun scorePoseAlignment(pose: Pose, archetype: PoseTargetArchetype): Pair<Int, String> {
        val nose = pose.getPoseLandmark(PoseLandmark.NOSE)
        val lShoulder = pose.getPoseLandmark(PoseLandmark.LEFT_SHOULDER)
        val rShoulder = pose.getPoseLandmark(PoseLandmark.RIGHT_SHOULDER)
        val lWrist = pose.getPoseLandmark(PoseLandmark.LEFT_WRIST)
        val rWrist = pose.getPoseLandmark(PoseLandmark.RIGHT_WRIST)
        val lHip = pose.getPoseLandmark(PoseLandmark.LEFT_HIP)
        val rHip = pose.getPoseLandmark(PoseLandmark.RIGHT_HIP)

        if (lShoulder == null || rShoulder == null) {
            return 0 to "Step back so shoulders fit in frame"
        }

        val shoulderWidth = abs(lShoulder.position.x - rShoulder.position.x).coerceAtLeast(24f)
        val midShoulderY = (lShoulder.position.y + rShoulder.position.y) * 0.5f

        val score = when (archetype) {
            PoseTargetArchetype.ARMS_UP -> {
                val lUp = lWrist != null && lWrist.position.y < lShoulder.position.y
                val rUp = rWrist != null && rWrist.position.y < rShoulder.position.y
                when {
                    lUp && rUp -> 94
                    lUp || rUp -> 68
                    else -> 32
                }
            }
            PoseTargetArchetype.T_POSE -> {
                val lWide = lWrist != null && abs(lWrist.position.x - lShoulder.position.x) > shoulderWidth * 0.65f &&
                    abs(lWrist.position.y - lShoulder.position.y) < shoulderWidth * 0.7f
                val rWide = rWrist != null && abs(rWrist.position.x - rShoulder.position.x) > shoulderWidth * 0.65f &&
                    abs(rWrist.position.y - rShoulder.position.y) < shoulderWidth * 0.7f
                when {
                    lWide && rWide -> 95
                    lWide || rWide -> 70
                    else -> 35
                }
            }
            PoseTargetArchetype.LEAN_SIDE -> {
                val midHipX = if (lHip != null && rHip != null) (lHip.position.x + rHip.position.x) * 0.5f else (lShoulder.position.x + rShoulder.position.x) * 0.5f
                val midShoulderX = (lShoulder.position.x + rShoulder.position.x) * 0.5f
                val leanRatio = abs(midShoulderX - midHipX) / shoulderWidth
                (40 + (leanRatio * 120f).roundToInt()).coerceIn(35, 98)
            }
            PoseTargetArchetype.SQUAT_LOW -> {
                val hipY = if (lHip != null && rHip != null) (lHip.position.y + rHip.position.y) * 0.5f else midShoulderY + shoulderWidth
                val torsoH = abs(hipY - midShoulderY)
                if (torsoH < shoulderWidth * 1.15f) 90 else 58
            }
            PoseTargetArchetype.STAR_SPREAD -> {
                val armsSpread = lWrist != null && rWrist != null &&
                    abs(lWrist.position.x - rWrist.position.x) > shoulderWidth * 1.8f
                val handsHigh = lWrist != null && rWrist != null &&
                    lWrist.position.y < (nose?.position?.y ?: midShoulderY)
                when {
                    armsSpread && handsHigh -> 96
                    armsSpread || handsHigh -> 74
                    else -> 38
                }
            }
        }

        val label = when {
            score >= 85 -> "SILHOUETTE LOCKED!"
            score >= 65 -> "CLOSE — HOLD IT!"
            else -> "MATCH THE CUTOUT!"
        }
        return score to label
    }

    fun extractKeyPoints(pose: Pose): List<Pair<Float, Float>> {
        val types = listOf(
            PoseLandmark.NOSE,
            PoseLandmark.LEFT_SHOULDER,
            PoseLandmark.RIGHT_SHOULDER,
            PoseLandmark.LEFT_WRIST,
            PoseLandmark.RIGHT_WRIST,
            PoseLandmark.LEFT_HIP,
            PoseLandmark.RIGHT_HIP
        )
        return types.mapNotNull { t ->
            pose.getPoseLandmark(t)?.let { it.position.x to it.position.y }
        }
    }
}

/**
 * Reusable CameraX + ML Kit Pose & Face Referee composable.
 * Runs 100% offline in-memory with an instant non-camera fallback toggle.
 */
@OptIn(ExperimentalGetImage::class)
@Composable
fun CameraPoseFaceRefereeSurface(
    mode: CameraRefereeMode,
    active: Boolean,
    useFrontCamera: Boolean = true,
    poseTitle: String = "",
    onVerdict: (CameraVisionVerdict) -> Unit,
    onSwitchToNoCamera: () -> Unit,
    modifier: Modifier = Modifier,
    accentColor: Color = PicoCobalt,
    hapticsEnabled: Boolean = true,
    onPreviewViewReady: ((PreviewView) -> Unit)? = null
) {
    val context = LocalContext.current
    val lifecycleOwner = LocalLifecycleOwner.current
    val latestOnVerdict by rememberUpdatedState(onVerdict)
    val archetype = remember(poseTitle) { PoseFaceScorer.inferArchetype(poseTitle) }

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

    val permissionLauncher = rememberLauncherForActivityResult(
        contract = ActivityResultContracts.RequestPermission()
    ) { granted ->
        hasCameraPermission = granted
        if (!granted) permissionDeniedOnce = true
    }

    LaunchedEffect(active, hasCameraHardware, hasCameraPermission) {
        if (active && hasCameraHardware && !hasCameraPermission && !permissionDeniedOnce) {
            permissionLauncher.launch(Manifest.permission.CAMERA)
        }
    }

    if (!hasCameraHardware || !hasCameraPermission) {
        Box(
            modifier = modifier
                .background(PureBlack)
                .padding(16.dp),
            contentAlignment = Alignment.Center
        ) {
            Surface(
                shape = RoundedCornerShape(22.dp),
                color = Color(0xFF141418),
                border = BorderStroke(2.dp, PureWhite.copy(alpha = 0.2f)),
                modifier = Modifier.fillMaxWidth()
            ) {
                Column(
                    modifier = Modifier.padding(18.dp),
                    horizontalAlignment = Alignment.CenterHorizontally
                ) {
                    PicoboomDisplayText(
                        text = if (!hasCameraHardware) "NO CAMERA FOUND" else "CAMERA REFEREE OFF",
                        fontSize = 18.sp,
                        fillColor = PureWhite,
                        outlineColor = JetInk,
                        strokeDp = 3.dp,
                        textAlign = TextAlign.Center
                    )
                    Spacer(modifier = Modifier.height(6.dp))
                    Text(
                        text = "Runs 100% offline on-device. Allow camera or switch to tap-only mode anytime.",
                        fontFamily = UiSansFontFamily,
                        fontWeight = FontWeight.Medium,
                        fontSize = 13.sp,
                        color = PureWhite.copy(alpha = 0.8f),
                        textAlign = TextAlign.Center
                    )
                    Spacer(modifier = Modifier.height(14.dp))
                    if (hasCameraHardware) {
                        PicoboomSolidPillButton(
                            text = "Allow Camera Referee",
                            onClick = { permissionLauncher.launch(Manifest.permission.CAMERA) },
                            containerColor = PicoElectricGreen,
                            contentColor = PureWhite,
                            height = 48.dp,
                            fontSize = 14.sp,
                            hapticsEnabled = hapticsEnabled,
                            modifier = Modifier.fillMaxWidth()
                        )
                        Spacer(modifier = Modifier.height(8.dp))
                    }
                    PicoboomSolidPillButton(
                        text = "Use Non-Camera Mode",
                        onClick = onSwitchToNoCamera,
                        containerColor = accentColor,
                        contentColor = PureWhite,
                        height = 48.dp,
                        fontSize = 14.sp,
                        hapticsEnabled = hapticsEnabled,
                        modifier = Modifier.fillMaxWidth()
                    )
                }
            }
        }
        return
    }

    val previewView = remember(context) {
        PreviewView(context).apply {
            implementationMode = PreviewView.ImplementationMode.COMPATIBLE
            scaleType = PreviewView.ScaleType.FILL_CENTER
        }
    }
    LaunchedEffect(previewView) {
        onPreviewViewReady?.invoke(previewView)
    }
    val executor = remember { Executors.newSingleThreadExecutor() }
    val poseDetector = remember {
        PoseDetection.getClient(
            PoseDetectorOptions.Builder()
                .setDetectorMode(PoseDetectorOptions.STREAM_MODE)
                .build()
        )
    }
    val faceDetector = remember {
        FaceDetection.getClient(
            FaceDetectorOptions.Builder()
                .setPerformanceMode(FaceDetectorOptions.PERFORMANCE_MODE_FAST)
                .setClassificationMode(FaceDetectorOptions.CLASSIFICATION_MODE_ALL)
                .build()
        )
    }

    var previousPoints by remember { mutableStateOf<List<Pair<Float, Float>>>(emptyList()) }
    var lastScore by remember { mutableIntStateOf(0) }
    var lastMotion by remember { mutableFloatStateOf(0f) }

    DisposableEffect(lifecycleOwner, active, useFrontCamera, mode, archetype) {
        if (!active) return@DisposableEffect onDispose { }

        val cameraProviderFuture = ProcessCameraProvider.getInstance(context)
        val listener = Runnable {
            runCatching {
                val provider = cameraProviderFuture.get()
                val preview = Preview.Builder().build().also {
                    it.surfaceProvider = previewView.surfaceProvider
                }
                val selector = if (useFrontCamera && provider.hasCamera(CameraSelector.DEFAULT_FRONT_CAMERA)) {
                    CameraSelector.DEFAULT_FRONT_CAMERA
                } else {
                    CameraSelector.DEFAULT_BACK_CAMERA
                }

                val analysis = ImageAnalysis.Builder()
                    .setBackpressureStrategy(ImageAnalysis.STRATEGY_KEEP_ONLY_LATEST)
                    .build()

                analysis.setAnalyzer(executor) { imageProxy ->
                    val mediaImage = imageProxy.image
                    if (mediaImage == null) {
                        imageProxy.close()
                        return@setAnalyzer
                    }
                    val inputImage = InputImage.fromMediaImage(
                        mediaImage,
                        imageProxy.imageInfo.rotationDegrees
                    )
                    when (mode) {
                        CameraRefereeMode.POSE_SILHOUETTE,
                        CameraRefereeMode.FREEZE_MOTION -> {
                            poseDetector.process(inputImage)
                                .addOnSuccessListener { pose ->
                                    val pts = PoseFaceScorer.extractKeyPoints(pose)
                                    val detected = pts.size >= 3
                                    if (mode == CameraRefereeMode.POSE_SILHOUETTE) {
                                        val (score, label) = PoseFaceScorer.scorePoseAlignment(pose, archetype)
                                        lastScore = score
                                        latestOnVerdict(
                                            CameraVisionVerdict(
                                                poseAlignmentPercent = score,
                                                poseDetected = detected,
                                                statusLabel = label
                                            )
                                        )
                                    } else {
                                        var delta = 0f
                                        if (pts.size == previousPoints.size && pts.isNotEmpty()) {
                                            for (i in pts.indices) {
                                                delta += hypot(
                                                    pts[i].first - previousPoints[i].first,
                                                    pts[i].second - previousPoints[i].second
                                                )
                                            }
                                            delta /= pts.size
                                        }
                                        previousPoints = pts
                                        lastMotion = delta
                                        val frozen = delta < 14f
                                        latestOnVerdict(
                                            CameraVisionVerdict(
                                                poseDetected = detected,
                                                isFrozen = frozen,
                                                motionScore = delta,
                                                statusLabel = if (frozen) "FROZEN!" else "MOVEMENT DETECTED!"
                                            )
                                        )
                                    }
                                }
                                .addOnCompleteListener { imageProxy.close() }
                        }
                        CameraRefereeMode.EXPRESSION_SMILE_WINK -> {
                            faceDetector.process(inputImage)
                                .addOnSuccessListener { faces ->
                                    val face = faces.firstOrNull()
                                    if (face == null) {
                                        latestOnVerdict(
                                            CameraVisionVerdict(
                                                faceDetected = false,
                                                statusLabel = "Center face in frame"
                                            )
                                        )
                                    } else {
                                        val smileProb = face.smilingProbability ?: 0f
                                        val leftEye = face.leftEyeOpenProbability ?: 1f
                                        val rightEye = face.rightEyeOpenProbability ?: 1f
                                        val smilePct = (smileProb * 100f).roundToInt().coerceIn(0, 100)
                                        val smiling = smileProb >= 0.55f
                                        val winking = (leftEye < 0.3f && rightEye > 0.65f) ||
                                            (rightEye < 0.3f && leftEye > 0.65f)
                                        latestOnVerdict(
                                            CameraVisionVerdict(
                                                faceDetected = true,
                                                smilePercent = smilePct,
                                                isSmiling = smiling,
                                                isWinking = winking,
                                                statusLabel = when {
                                                    smiling -> "SMILE DETECTED ($smilePct%)!"
                                                    winking -> "WINK DETECTED!"
                                                    else -> "POKER FACE ($smilePct%)"
                                                }
                                            )
                                        )
                                    }
                                }
                                .addOnCompleteListener { imageProxy.close() }
                        }
                    }
                }

                provider.unbindAll()
                provider.bindToLifecycle(lifecycleOwner, selector, preview, analysis)
            }.onFailure {
                Log.w("CameraPoseFaceReferee", "CameraX bind failed", it)
            }
        }
        cameraProviderFuture.addListener(listener, ContextCompat.getMainExecutor(context))

        onDispose {
            runCatching { cameraProviderFuture.get().unbindAll() }
        }
    }

    DisposableEffect(Unit) {
        onDispose {
            runCatching { poseDetector.close() }
            runCatching { faceDetector.close() }
            runCatching { executor.shutdown() }
        }
    }

    Box(
        modifier = modifier
            .background(PureBlack)
            .semantics { contentDescription = "Offline ML Kit camera referee preview" }
    ) {
        AndroidView(
            factory = { previewView },
            modifier = Modifier.fillMaxSize()
        )
    }
}
