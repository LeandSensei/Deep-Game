package com.example.referee

import androidx.compose.animation.animateColorAsState
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.Block
import androidx.compose.material.icons.rounded.CameraAlt
import androidx.compose.material.icons.rounded.CheckCircle
import androidx.compose.material.icons.rounded.Draw
import androidx.compose.material.icons.rounded.Gavel
import androidx.compose.material.icons.rounded.Mic
import androidx.compose.material.icons.rounded.MicOff
import androidx.compose.material.icons.rounded.ScreenRotation
import androidx.compose.material.icons.rounded.Warning
import androidx.compose.material3.Icon
import androidx.compose.material3.LinearProgressIndicator
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.hapticfeedback.HapticFeedbackType
import androidx.compose.ui.platform.LocalHapticFeedback
import androidx.compose.ui.semantics.LiveRegionMode
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.semantics.liveRegion
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.ui.theme.JetInk
import com.example.ui.theme.PicoCobalt
import com.example.ui.theme.PicoCrimsonSplash
import com.example.ui.theme.PicoElectricGreen
import com.example.ui.theme.PicoGold
import com.example.ui.theme.PicoMagenta
import com.example.ui.theme.PureBlack
import com.example.ui.theme.PureWhite
import com.example.ui.theme.RichInk
import com.example.ui.theme.UiSansFontFamily
import com.example.viewmodel.MainGameMode

/**
 * Compact Picoboom pill showing which 100% offline referee is active for any of the 20 modes.
 */
@Composable
fun ModeRefereeBadge(
    mode: MainGameMode,
    modifier: Modifier = Modifier
) {
    val profile = WordClueReferee.profileFor(mode)
    val icon: ImageVector = when {
        RefereeCapability.CAMERA_POSE_FACE in profile.capabilities -> Icons.Rounded.CameraAlt
        RefereeCapability.DRAWING in profile.capabilities -> Icons.Rounded.Draw
        RefereeCapability.OFFLINE_VOICE in profile.capabilities -> Icons.Rounded.Mic
        RefereeCapability.MOTION_TILT in profile.capabilities -> Icons.Rounded.ScreenRotation
        else -> Icons.Rounded.Gavel
    }
    Surface(
        shape = RoundedCornerShape(999.dp),
        color = PureWhite,
        border = BorderStroke(2.dp, JetInk),
        shadowElevation = 2.dp,
        modifier = modifier.semantics {
            contentDescription = "Offline Referee: ${profile.summaryLabel}"
        }
    ) {
        Row(
            modifier = Modifier.padding(horizontal = 12.dp, vertical = 6.dp),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(6.dp)
        ) {
            Icon(
                imageVector = icon,
                contentDescription = null,
                tint = PicoCobalt,
                modifier = Modifier.size(16.dp)
            )
            Text(
                text = "OFFLINE REF • ${profile.summaryLabel.uppercase()}",
                fontFamily = UiSansFontFamily,
                fontWeight = FontWeight.ExtraBold,
                fontSize = 11.sp,
                color = RichInk,
                maxLines = 1,
                overflow = TextOverflow.Ellipsis
            )
        }
    }
}

/**
 * Color + Icon + Text alert banner for WordClueReferee verdicts (never color alone).
 */
@Composable
fun ClueRefereeAlertBanner(
    verdict: ClueVerdict?,
    modifier: Modifier = Modifier
) {
    if (verdict == null || (verdict.allowed && !verdict.isWarning && verdict.reason == null)) return

    val bgColor = when {
        !verdict.allowed -> PicoCrimsonSplash
        verdict.isWarning -> PicoGold
        else -> PicoElectricGreen
    }
    val fgColor = if (verdict.isWarning && verdict.allowed) PureBlack else PureWhite
    val icon = when {
        !verdict.allowed -> Icons.Rounded.Block
        verdict.isWarning -> Icons.Rounded.Warning
        else -> Icons.Rounded.CheckCircle
    }
    val statusPrefix = when {
        !verdict.allowed -> "BLOCKED"
        verdict.isWarning -> "WARNING"
        else -> "VALID"
    }

    Surface(
        shape = RoundedCornerShape(16.dp),
        color = bgColor,
        border = BorderStroke(2.5.dp, JetInk),
        modifier = modifier
            .fillMaxWidth()
            .semantics {
                liveRegion = LiveRegionMode.Polite
                contentDescription = "$statusPrefix: ${verdict.reason.orEmpty()}"
            }
    ) {
        Row(
            modifier = Modifier.padding(horizontal = 14.dp, vertical = 10.dp),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(10.dp)
        ) {
            Icon(
                imageVector = icon,
                contentDescription = statusPrefix,
                tint = fgColor,
                modifier = Modifier.size(20.dp)
            )
            Text(
                text = verdict.reason ?: statusPrefix,
                fontFamily = UiSansFontFamily,
                fontWeight = FontWeight.Bold,
                fontSize = 13.sp,
                color = fgColor
            )
        }
    }
}

/**
 * Drawing Integrity Referee HUD bar with ink meter + letter/blank warning.
 */
@Composable
fun DrawingRefereeHudBar(
    verdict: DrawingVerdict,
    maxStrokes: Int = 60,
    modifier: Modifier = Modifier
) {
    val barColor by animateColorAsState(
        targetValue = when {
            verdict.isBlocked -> PicoCrimsonSplash
            verdict.warningMessage != null -> PicoGold
            else -> PicoElectricGreen
        },
        label = "ink_bar_color"
    )
    Surface(
        shape = RoundedCornerShape(16.dp),
        color = PureWhite,
        border = BorderStroke(2.5.dp, JetInk),
        modifier = modifier
            .fillMaxWidth()
            .semantics {
                contentDescription = "Drawing referee: ${verdict.strokeCount} of $maxStrokes strokes used. ${verdict.warningMessage.orEmpty()}"
            }
    ) {
        Column(modifier = Modifier.padding(horizontal = 12.dp, vertical = 8.dp)) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(6.dp)
                ) {
                    Icon(
                        imageVector = if (verdict.warningMessage != null) Icons.Rounded.Warning else Icons.Rounded.Draw,
                        contentDescription = null,
                        tint = if (verdict.isBlocked) PicoCrimsonSplash else RichInk,
                        modifier = Modifier.size(16.dp)
                    )
                    Text(
                        text = "INK BUDGET",
                        fontFamily = UiSansFontFamily,
                        fontWeight = FontWeight.ExtraBold,
                        fontSize = 11.sp,
                        color = RichInk
                    )
                }
                Text(
                    text = "${verdict.strokeCount}/$maxStrokes STROKES",
                    fontFamily = UiSansFontFamily,
                    fontWeight = FontWeight.Bold,
                    fontSize = 11.sp,
                    color = RichInk.copy(alpha = 0.78f)
                )
            }
            Spacer(modifier = Modifier.height(6.dp))
            LinearProgressIndicator(
                progress = { verdict.inkUsedRatio.coerceIn(0f, 1f) },
                color = barColor,
                trackColor = JetInk.copy(alpha = 0.12f),
                modifier = Modifier
                    .fillMaxWidth()
                    .height(8.dp)
                    .clip(RoundedCornerShape(999.dp))
            )
            if (!verdict.warningMessage.isNullOrBlank()) {
                Spacer(modifier = Modifier.height(6.dp))
                Text(
                    text = verdict.warningMessage,
                    fontFamily = UiSansFontFamily,
                    fontWeight = FontWeight.Bold,
                    fontSize = 12.sp,
                    color = if (verdict.isBlocked) PicoCrimsonSplash else Color(0xFFB45309)
                )
            }
        }
    }
}

/**
 * Offline Voice Referee Mic Bar with live RMS waveform + tap-to-buzz fallback (>= 48.dp targets).
 */
@Composable
fun VoiceRefereeMicBar(
    controller: VoiceRefereeController,
    onManualBuzz: () -> Unit,
    hapticsEnabled: Boolean = true,
    modifier: Modifier = Modifier
) {
    val haptic = LocalHapticFeedback.current
    val st = controller.state
    val hasHit = st.lastForbiddenHit != null

    Surface(
        shape = RoundedCornerShape(18.dp),
        color = if (hasHit) PicoCrimsonSplash else PureWhite,
        border = BorderStroke(2.5.dp, JetInk),
        modifier = modifier.fillMaxWidth()
    ) {
        Row(
            modifier = Modifier.padding(horizontal = 12.dp, vertical = 8.dp),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(10.dp)
        ) {
            Surface(
                onClick = {
                    if (hapticsEnabled) haptic.performHapticFeedback(HapticFeedbackType.TextHandleMove)
                    if (st.isListening) controller.stopListening() else controller.startListening()
                },
                shape = CircleShape,
                color = if (st.isListening) PicoElectricGreen else PicoCobalt,
                border = BorderStroke(2.dp, JetInk),
                modifier = Modifier
                    .size(48.dp)
                    .semantics {
                        contentDescription = if (st.isListening) {
                            "Stop offline voice referee microphone"
                        } else {
                            "Start offline voice referee microphone"
                        }
                    }
            ) {
                Box(contentAlignment = Alignment.Center) {
                    Icon(
                        imageVector = if (st.isListening) Icons.Rounded.Mic else Icons.Rounded.MicOff,
                        contentDescription = null,
                        tint = PureWhite,
                        modifier = Modifier.size(22.dp)
                    )
                }
            }

            Column(modifier = Modifier.weight(1f)) {
                Text(
                    text = when {
                        hasHit -> "FORBIDDEN WORD: \"${st.lastForbiddenHit}\""
                        st.isListening -> "OFFLINE MIC REFEREE LIVE"
                        st.permissionDenied -> "MIC OFF — TAP BUZZ FALLBACK"
                        !st.recognitionAvailable -> "VOICE UNSUPPORTED — USE BUZZ"
                        else -> "TAP MIC FOR VOICE REFEREE"
                    },
                    fontFamily = UiSansFontFamily,
                    fontWeight = FontWeight.ExtraBold,
                    fontSize = 12.sp,
                    color = if (hasHit) PureWhite else RichInk,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis
                )
                Spacer(modifier = Modifier.height(4.dp))
                LinearProgressIndicator(
                    progress = { if (st.isListening) st.rmsNormalized else 0f },
                    color = if (hasHit) PicoGold else PicoElectricGreen,
                    trackColor = (if (hasHit) PureWhite else JetInk).copy(alpha = 0.15f),
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(6.dp)
                        .clip(RoundedCornerShape(999.dp))
                )
            }

            Surface(
                onClick = {
                    if (hapticsEnabled) haptic.performHapticFeedback(HapticFeedbackType.LongPress)
                    controller.clearHit()
                    onManualBuzz()
                },
                shape = RoundedCornerShape(14.dp),
                color = PicoMagenta,
                border = BorderStroke(2.dp, JetInk),
                modifier = Modifier
                    .heightIn(min = 48.dp)
                    .semantics { contentDescription = "Manual Buzz Button" }
            ) {
                Box(
                    modifier = Modifier.padding(horizontal = 12.dp, vertical = 10.dp),
                    contentAlignment = Alignment.Center
                ) {
                    Text(
                        text = "BUZZ!",
                        fontFamily = UiSansFontFamily,
                        fontWeight = FontWeight.Black,
                        fontSize = 12.sp,
                        color = PureWhite
                    )
                }
            }
        }
    }
}
