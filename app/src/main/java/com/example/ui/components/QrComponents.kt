package com.example.ui.components

import android.Manifest
import android.content.pm.PackageManager
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.contract.ActivityResultContracts
import androidx.camera.mlkit.vision.MlKitAnalyzer
import androidx.camera.view.CameraController
import androidx.camera.view.LifecycleCameraController
import androidx.camera.view.PreviewView
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.aspectRatio
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.DisposableEffect
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.FilterQuality
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.compose.ui.viewinterop.AndroidView
import androidx.compose.ui.window.Dialog
import androidx.compose.ui.window.DialogProperties
import androidx.core.content.ContextCompat
import androidx.lifecycle.compose.LocalLifecycleOwner
import com.example.multiplayer.QrAndHandshakeCodec
import com.example.ui.theme.JetInk
import com.example.ui.theme.NunitoFontFamily
import com.example.ui.theme.PicoCobalt
import com.example.ui.theme.PicoCobaltDark
import com.example.ui.theme.PicoCobaltLip
import com.example.ui.theme.PicoGold
import com.example.ui.theme.PicoLime
import com.example.ui.theme.PicoMagenta
import com.example.ui.theme.PicoboomTheme
import com.example.ui.theme.PureWhite
import com.example.ui.theme.RubikFontFamily
import com.example.ui.theme.SlateBorder
import com.google.mlkit.vision.barcode.BarcodeScannerOptions
import com.google.mlkit.vision.barcode.BarcodeScanning
import com.google.mlkit.vision.barcode.common.Barcode

@Composable
fun QrCodeCard(
    content: String,
    caption: String,
    modifier: Modifier = Modifier,
    qrSize: Dp = 216.dp
) {
    val qrBitmap = remember(content) {
        QrAndHandshakeCodec.generateQrBitmap(content, sizePx = 560)
    }
    val themeColors = PicoboomTheme.colors

    ArcadePanelCard(
        containerColor = themeColors.panelBg,
        cornerRadius = 24.dp,
        lipHeight = 5.dp,
        modifier = modifier
    ) {
        Column(
            modifier = Modifier.padding(16.dp),
            horizontalAlignment = Alignment.CenterHorizontally
        ) {
            Box(
                modifier = Modifier
                    .size(qrSize)
                    .clip(RoundedCornerShape(14.dp))
                    .background(PureWhite)
                    .border(2.5.dp, SlateBorder, RoundedCornerShape(14.dp)),
                contentAlignment = Alignment.Center
            ) {
                if (qrBitmap != null) {
                    Image(
                        bitmap = qrBitmap,
                        contentDescription = caption,
                        filterQuality = FilterQuality.None,
                        contentScale = ContentScale.Fit,
                        modifier = Modifier
                            .fillMaxSize()
                            .padding(8.dp)
                    )
                } else {
                    CircularProgressIndicator(color = JetInk)
                }
            }
            Spacer(modifier = Modifier.height(10.dp))
            Text(
                text = caption,
                fontFamily = NunitoFontFamily,
                fontWeight = FontWeight.Bold,
                fontSize = 13.sp,
                color = themeColors.primaryText,
                textAlign = TextAlign.Center
            )
        }
    }
}

@Composable
fun QrScannerDialog(
    title: String,
    subtitle: String,
    hapticsEnabled: Boolean = true,
    onScanned: (String) -> Unit,
    onDismiss: () -> Unit
) {
    val context = LocalContext.current
    val lifecycleOwner = LocalLifecycleOwner.current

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

    LaunchedEffect(Unit) {
        if (!hasCameraPermission) {
            permissionLauncher.launch(Manifest.permission.CAMERA)
        }
    }

    val themeColors = PicoboomTheme.colors

    if (!hasCameraPermission) {
        PicoboomActionModal(
            title = "USE YOUR CAMERA?",
            subtitle = if (permissionDeniedOnce) {
                "Camera access was denied. You can turn it on or enter the handshake code manually instead."
            } else {
                "Deep Game uses your camera to scan a friend's QR code for instant local hotspot pairing."
            },
            headerColor = themeColors.crimsonSplash,
            iconKind = StickerIconKind.CAMERA_SNAP,
            primaryLabel = "Turn on camera",
            onPrimaryClick = { permissionLauncher.launch(Manifest.permission.CAMERA) },
            dismissLabel = "Enter code instead",
            onDismiss = onDismiss,
            hapticsEnabled = hapticsEnabled,
            primaryTestTag = "qr_allow_camera_button",
            dismissTestTag = "qr_use_code_instead"
        )
        return
    }

    Dialog(
        onDismissRequest = onDismiss,
        properties = DialogProperties(usePlatformDefaultWidth = false)
    ) {
        Surface(
            shape = RoundedCornerShape(30.dp),
            color = themeColors.surfaceCard,
            border = BorderStroke(1.dp, themeColors.subtleBorder),
            modifier = Modifier
                .fillMaxWidth(0.92f)
                .padding(vertical = 20.dp)
        ) {
            Column(
                modifier = Modifier.padding(22.dp),
                horizontalAlignment = Alignment.CenterHorizontally
            ) {
                Box(modifier = Modifier.fillMaxWidth()) {
                    Column(
                        modifier = Modifier
                            .align(Alignment.Center)
                            .padding(horizontal = 52.dp),
                        horizontalAlignment = Alignment.CenterHorizontally
                    ) {
                        PicoboomDisplayText(
                            text = title.uppercase(),
                            fontSize = 20.sp,
                            fillColor = themeColors.primaryText,
                            textAlign = TextAlign.Center
                        )
                        Spacer(modifier = Modifier.height(4.dp))
                        Text(
                            text = subtitle,
                            fontFamily = NunitoFontFamily,
                            fontWeight = FontWeight.Bold,
                            fontSize = 13.sp,
                            color = themeColors.secondaryText,
                            textAlign = TextAlign.Center
                        )
                    }
                    StickerIconButton(
                        iconKind = StickerIconKind.CLOSE_CROSS,
                        contentDescription = "Close scanner",
                        onClick = onDismiss,
                        containerColor = PicoMagenta,
                        hapticsEnabled = hapticsEnabled,
                        modifier = Modifier.align(Alignment.TopEnd),
                        testTag = "qr_scanner_close"
                    )
                }

                Spacer(modifier = Modifier.height(16.dp))

                var alreadyScanned by remember { mutableStateOf(false) }
                val scanner = remember {
                    BarcodeScanning.getClient(
                        BarcodeScannerOptions.Builder()
                            .setBarcodeFormats(Barcode.FORMAT_QR_CODE)
                            .build()
                    )
                }
                val cameraController = remember(context) {
                    LifecycleCameraController(context).apply {
                        setEnabledUseCases(CameraController.IMAGE_ANALYSIS)
                    }
                }

                DisposableEffect(lifecycleOwner, cameraController, scanner) {
                    val executor = ContextCompat.getMainExecutor(context)
                    cameraController.setImageAnalysisAnalyzer(
                        executor,
                        MlKitAnalyzer(
                            listOf(scanner),
                            CameraController.COORDINATE_SYSTEM_VIEW_REFERENCED,
                            executor
                        ) { result ->
                            if (alreadyScanned) return@MlKitAnalyzer
                            val barcodes = result?.getValue(scanner).orEmpty()
                            val match = barcodes.firstNotNullOfOrNull { bc ->
                                bc.rawValue?.trim()?.takeIf { it.isNotBlank() }
                            }
                            if (match != null) {
                                alreadyScanned = true
                                onScanned(match)
                            }
                        }
                    )
                    cameraController.bindToLifecycle(lifecycleOwner)
                    onDispose {
                        cameraController.clearImageAnalysisAnalyzer()
                        cameraController.unbind()
                        scanner.close()
                    }
                }

                Box(
                    modifier = Modifier
                        .fillMaxWidth()
                        .aspectRatio(1f)
                        .clip(RoundedCornerShape(24.dp))
                        .border(2.5.dp, PicoCobaltLip, RoundedCornerShape(24.dp))
                        .background(PicoCobaltLip),
                    contentAlignment = Alignment.Center
                ) {
                    AndroidView(
                        factory = { ctx ->
                            PreviewView(ctx).apply {
                                controller = cameraController
                                implementationMode = PreviewView.ImplementationMode.COMPATIBLE
                            }
                        },
                        modifier = Modifier.fillMaxSize()
                    )
                    Surface(
                        shape = RoundedCornerShape(20.dp),
                        color = Color.Transparent,
                        border = BorderStroke(3.dp, PicoGold),
                        modifier = Modifier.fillMaxSize(0.68f)
                    ) {}
                }

                Spacer(modifier = Modifier.height(14.dp))

                TextButton(
                    onClick = onDismiss,
                    modifier = Modifier.testTag("qr_use_code_instead")
                ) {
                    Text(
                        text = "Enter or Paste Code Instead",
                        fontFamily = RubikFontFamily,
                        fontWeight = FontWeight.Bold,
                        color = if (themeColors.isDark) PicoGold else PicoCobaltDark
                    )
                }
            }
        }
    }
}
