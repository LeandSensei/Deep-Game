package com.example.ui.components

import androidx.compose.animation.core.Spring
import androidx.compose.animation.core.animateDpAsState
import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.animation.core.spring
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.interaction.MutableInteractionSource
import androidx.compose.foundation.interaction.collectIsPressedAsState
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.material3.minimumInteractiveComponentSize
import androidx.compose.material3.ripple
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.scale
import androidx.compose.ui.geometry.CornerRadius
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Rect
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.StrokeJoin
import androidx.compose.ui.graphics.drawscope.DrawScope
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.hapticfeedback.HapticFeedbackType
import androidx.compose.ui.platform.LocalHapticFeedback
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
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
import com.example.ui.theme.SlateBorder
import com.example.ui.theme.WarmCreamBg
import com.example.ui.theme.picoboomOutlineFor
import kotlin.math.PI
import kotlin.math.cos
import kotlin.math.sin

enum class StickerIconKind {
    BACK_ARROW,
    FORWARD_ARROW,
    SETTINGS_GEAR,
    HELP_QUESTION,
    CLOSE_CROSS,
    EDIT_PENCIL,
    DUPLICATE_CARDS,
    SHARE_SEND,
    TRASH_DELETE,
    PHONE_SINGLE,
    WIFI_HOTSPOT,
    GLOBE_ONLINE,
    CROWN_KING,
    TIMER_CLOCK,
    CHECK_YES,
    ADD_PLUS,
    PLAY_TRIANGLE,
    PLAYERS_GROUP,
    DECK_CARDS,
    QR_SCAN,
    SEARCH_GLASS,
    STAR_FAVORITE,
    STAR_OUTLINE,
    REFRESH_SPIN,
    BRUSH_PAINT,
    EYE_PEEK,
    EYE_HIDE,
    CAMERA_SNAP,
    PASTE_CLIPBOARD,
    COPY_CLIPBOARD,
    FOLDER_NEW,
    IMPORT_LIST,
    UPLOAD_BACKUP,
    DOWNLOAD_RESTORE,
    UNDO_ARROW,
    ROTATE_SPIN,
    SHUFFLE_SPARK,
    RESET_SPARK,
    FLAME_POPULAR,
    SPEAKER_SOUND,
    SPEAKER_MUTED,
    VIBRATE_PULSE,
    MOTION_SPARK,
    SHIELD_SAFE,
    BOMB_PARTY,
    DETECTIVE_HAT,
    CHAT_BUBBLE,
    TROPHY_CUP
}

@Composable
fun StickerIcon(
    kind: StickerIconKind,
    modifier: Modifier = Modifier,
    size: Dp = 26.dp,
    primaryColor: Color? = null,
    stickerHalo: Boolean = false,
    contentDescription: String? = null
) {
    val semModifier = if (contentDescription != null) {
        modifier.semantics { this.contentDescription = contentDescription }
    } else modifier

    val contentCanvas: @Composable (Modifier) -> Unit = { canvasMod ->
        Canvas(modifier = canvasMod) {
            val w = this.size.width
            val h = this.size.height
            val stroke = Stroke(width = w * 0.105f, cap = StrokeCap.Round, join = StrokeJoin.Round)
            val thinStroke = Stroke(width = w * 0.08f, cap = StrokeCap.Round, join = StrokeJoin.Round)

            when (kind) {
                StickerIconKind.BACK_ARROW -> drawComicArrow(w, h, left = true, fill = primaryColor ?: PicoGold, stroke = stroke)
                StickerIconKind.FORWARD_ARROW -> drawComicArrow(w, h, left = false, fill = primaryColor ?: PicoGold, stroke = stroke)
                StickerIconKind.SETTINGS_GEAR -> drawComicGear(w, h, fill = primaryColor ?: PicoCobalt, stroke = stroke)
                StickerIconKind.HELP_QUESTION -> drawComicQuestion(w, h, fill = primaryColor ?: PicoGold, stroke = stroke)
                StickerIconKind.CLOSE_CROSS -> drawComicCross(w, h, fill = primaryColor ?: PicoMagenta, stroke = stroke)
                StickerIconKind.EDIT_PENCIL -> drawComicPencil(w, h, fill = primaryColor ?: PicoGold, stroke = stroke)
                StickerIconKind.DUPLICATE_CARDS -> drawComicDuplicate(w, h, fill = primaryColor ?: PicoViolet, stroke = stroke)
                StickerIconKind.SHARE_SEND -> drawComicShare(w, h, fill = primaryColor ?: PicoLime, stroke = stroke)
                StickerIconKind.TRASH_DELETE -> drawComicTrash(w, h, fill = primaryColor ?: PicoMagenta, stroke = stroke)
                StickerIconKind.PHONE_SINGLE -> drawComicPhone(w, h, fill = primaryColor ?: PicoViolet, stroke = stroke)
                StickerIconKind.WIFI_HOTSPOT -> drawComicWifi(w, h, fill = primaryColor ?: PicoTangerine, stroke = stroke)
                StickerIconKind.GLOBE_ONLINE -> drawComicGlobe(w, h, fill = primaryColor ?: PicoCobalt, stroke = stroke)
                StickerIconKind.CROWN_KING -> drawComicCrown(w, h, fill = primaryColor ?: PicoGold, stroke = stroke)
                StickerIconKind.TIMER_CLOCK -> drawComicTimer(w, h, fill = primaryColor ?: PicoGold, stroke = stroke)
                StickerIconKind.CHECK_YES -> drawComicCheck(w, h, fill = primaryColor ?: PicoLime, stroke = stroke)
                StickerIconKind.ADD_PLUS -> drawComicPlus(w, h, fill = primaryColor ?: PicoLime, stroke = stroke)
                StickerIconKind.PLAY_TRIANGLE -> drawComicPlay(w, h, fill = primaryColor ?: PureWhite, stroke = stroke)
                StickerIconKind.PLAYERS_GROUP -> drawComicPlayers(w, h, fill = primaryColor ?: PicoViolet, stroke = stroke)
                StickerIconKind.DECK_CARDS -> drawComicDeck(w, h, fill = primaryColor ?: PicoMagenta, stroke = stroke)
                StickerIconKind.QR_SCAN -> drawComicQr(w, h, fill = primaryColor ?: PicoTeal, stroke = stroke)
                StickerIconKind.SEARCH_GLASS -> drawComicSearch(w, h, fill = primaryColor ?: PicoTeal, stroke = stroke)
                StickerIconKind.STAR_FAVORITE -> drawComicStar(w, h, filled = true, fill = primaryColor ?: PicoGold, stroke = stroke)
                StickerIconKind.STAR_OUTLINE -> drawComicStar(w, h, filled = false, fill = primaryColor ?: PureWhite, stroke = stroke)
                StickerIconKind.REFRESH_SPIN -> drawComicRefresh(w, h, fill = primaryColor ?: PicoCobalt, stroke = stroke)
                StickerIconKind.BRUSH_PAINT -> drawComicBrush(w, h, fill = primaryColor ?: PicoMagenta, stroke = stroke)
                StickerIconKind.EYE_PEEK -> drawComicEye(w, h, hidden = false, fill = primaryColor ?: PicoViolet, stroke = stroke)
                StickerIconKind.EYE_HIDE -> drawComicEye(w, h, hidden = true, fill = primaryColor ?: PicoViolet, stroke = stroke)
                StickerIconKind.CAMERA_SNAP -> drawComicCamera(w, h, fill = primaryColor ?: PicoCobalt, stroke = stroke)
                StickerIconKind.PASTE_CLIPBOARD -> drawComicClipboard(w, h, fill = primaryColor ?: PicoViolet, stroke = stroke)
                StickerIconKind.COPY_CLIPBOARD -> drawComicDuplicate(w, h, fill = primaryColor ?: PicoTeal, stroke = stroke)
                StickerIconKind.FOLDER_NEW -> drawComicFolder(w, h, fill = primaryColor ?: PicoGold, stroke = stroke)
                StickerIconKind.IMPORT_LIST -> drawComicImportList(w, h, fill = primaryColor ?: PicoTeal, stroke = stroke)
                StickerIconKind.UPLOAD_BACKUP -> drawComicTransfer(w, h, up = true, fill = primaryColor ?: PicoCobalt, stroke = stroke)
                StickerIconKind.DOWNLOAD_RESTORE -> drawComicTransfer(w, h, up = false, fill = primaryColor ?: PicoLime, stroke = stroke)
                StickerIconKind.UNDO_ARROW -> drawComicRefresh(w, h, fill = primaryColor ?: PicoGold, stroke = thinStroke)
                StickerIconKind.ROTATE_SPIN -> drawComicRefresh(w, h, fill = primaryColor ?: PicoLime, stroke = stroke)
                StickerIconKind.SHUFFLE_SPARK -> drawComicStar(w, h, filled = true, fill = primaryColor ?: PicoGold, stroke = stroke)
                StickerIconKind.RESET_SPARK -> drawComicRefresh(w, h, fill = primaryColor ?: PicoMagenta, stroke = stroke)
                StickerIconKind.FLAME_POPULAR -> drawComicFlame(w, h, fill = primaryColor ?: PicoTangerine, stroke = stroke)
                StickerIconKind.SPEAKER_SOUND -> drawComicSpeaker(w, h, fill = primaryColor ?: PicoCobalt, stroke = stroke)
                StickerIconKind.SPEAKER_MUTED -> drawComicSpeakerMuted(w, h, fill = primaryColor ?: PicoMagenta, stroke = stroke)
                StickerIconKind.VIBRATE_PULSE -> drawComicVibrate(w, h, fill = primaryColor ?: PicoMagenta, stroke = stroke)
                StickerIconKind.MOTION_SPARK -> drawComicMotion(w, h, fill = primaryColor ?: PicoTeal, stroke = stroke)
                StickerIconKind.SHIELD_SAFE -> drawComicShield(w, h, fill = primaryColor ?: PicoLime, stroke = stroke)
                StickerIconKind.BOMB_PARTY -> drawComicBomb(w, h, fill = primaryColor ?: PicoViolet, stroke = stroke)
                StickerIconKind.DETECTIVE_HAT -> drawComicDetective(w, h, fill = primaryColor ?: PicoTangerine, stroke = stroke)
                StickerIconKind.CHAT_BUBBLE -> drawComicChatBubble(w, h, fill = primaryColor ?: PicoGold, stroke = stroke)
                StickerIconKind.TROPHY_CUP -> drawComicTrophy(w, h, fill = primaryColor ?: PicoGold, stroke = stroke)
            }
        }
    }

    if (stickerHalo) {
        Box(
            modifier = semModifier
                .size(size)
                .clip(CircleShape)
                .background(PureWhite)
                .border(2.dp, SlateBorder, CircleShape)
                .padding((size.value * 0.14f).dp),
            contentAlignment = Alignment.Center
        ) {
            contentCanvas(Modifier.fillMaxSize())
        }
    } else {
        contentCanvas(semModifier.size(size))
    }
}

@Composable
fun StickerIconButton(
    iconKind: StickerIconKind,
    contentDescription: String,
    onClick: () -> Unit,
    modifier: Modifier = Modifier,
    containerColor: Color = WarmCreamBg,
    iconColor: Color? = null,
    size: Dp = 48.dp,
    hapticsEnabled: Boolean = true,
    testTag: String = ""
) {
    val themeColors = PicoboomTheme.colors
    val audio = com.example.audio.LocalPartyAudio.current
    val resolvedContainer = if (containerColor == WarmCreamBg) themeColors.panelBg else containerColor
    val harmonizedOutline = picoboomOutlineFor(resolvedContainer)
    val interactionSource = remember { MutableInteractionSource() }
    val isPressed by interactionSource.collectIsPressedAsState()
    val haptic = LocalHapticFeedback.current

    val topOffset by animateDpAsState(
        targetValue = if (isPressed) 2.dp else 0.dp,
        animationSpec = spring(stiffness = Spring.StiffnessHigh),
        label = "stickerBtnOffset"
    )
    val lipDp by animateDpAsState(
        targetValue = if (isPressed) 2.dp else 4.dp,
        animationSpec = spring(stiffness = Spring.StiffnessHigh),
        label = "stickerBtnLip"
    )
    val scale by animateFloatAsState(
        targetValue = if (isPressed) 0.94f else 1f,
        animationSpec = spring(dampingRatio = Spring.DampingRatioMediumBouncy),
        label = "stickerBtnScale"
    )

    Box(
        modifier = modifier
            .minimumInteractiveComponentSize()
            .size(width = size.coerceAtLeast(48.dp), height = (size + 4.dp).coerceAtLeast(48.dp))
            .then(if (testTag.isNotEmpty()) Modifier.testTag(testTag) else Modifier)
            .clip(CircleShape)
            .clickable(
                interactionSource = interactionSource,
                indication = ripple(color = PureWhite.copy(alpha = 0.25f)),
                role = Role.Button,
                onClick = {
                    if (hapticsEnabled) haptic.performHapticFeedback(HapticFeedbackType.TextHandleMove)
                    audio.playSfx(com.example.audio.SfxKind.UI_TAP)
                    onClick()
                }
            ),
        contentAlignment = Alignment.Center
    ) {
        Box(
            modifier = Modifier
                .scale(scale)
                .width(size)
                .height(size + 4.dp)
                .padding(top = topOffset)
                .clip(CircleShape)
                .background(harmonizedOutline, CircleShape)
                .padding(bottom = lipDp)
        ) {
            val sheenBrush = remember {
                Brush.verticalGradient(
                    0.0f to PureWhite.copy(alpha = 0.35f),
                    0.45f to Color.Transparent
                )
            }
            Box(
                modifier = Modifier
                    .fillMaxSize()
                    .clip(CircleShape)
                    .background(resolvedContainer, CircleShape)
                    .background(sheenBrush, CircleShape)
                    .border(3.dp, harmonizedOutline, CircleShape),
                contentAlignment = Alignment.Center
            ) {
                StickerIcon(
                    kind = iconKind,
                    size = (size.value * 0.56f).dp,
                    primaryColor = iconColor,
                    contentDescription = contentDescription
                )
            }
        }
    }
}

private fun DrawScope.drawComicArrow(w: Float, h: Float, left: Boolean, fill: Color, stroke: Stroke) {
    val p = Path().apply {
        if (left) {
            moveTo(w * 0.14f, h * 0.5f)
            lineTo(w * 0.48f, h * 0.18f)
            lineTo(w * 0.48f, h * 0.36f)
            lineTo(w * 0.86f, h * 0.36f)
            lineTo(w * 0.86f, h * 0.64f)
            lineTo(w * 0.48f, h * 0.64f)
            lineTo(w * 0.48f, h * 0.82f)
        } else {
            moveTo(w * 0.86f, h * 0.5f)
            lineTo(w * 0.52f, h * 0.18f)
            lineTo(w * 0.52f, h * 0.36f)
            lineTo(w * 0.14f, h * 0.36f)
            lineTo(w * 0.14f, h * 0.64f)
            lineTo(w * 0.52f, h * 0.64f)
            lineTo(w * 0.52f, h * 0.82f)
        }
        close()
    }
    drawPath(p, fill)
    drawPath(p, JetInk, style = stroke)
}

private fun DrawScope.drawComicGear(w: Float, h: Float, fill: Color, stroke: Stroke) {
    val cx = w * 0.5f
    val cy = h * 0.5f
    val p = Path()
    val teeth = 8
    val outerR = w * 0.42f
    val innerR = w * 0.30f
    for (i in 0 until teeth * 2) {
        val r = if (i % 2 == 0) outerR else innerR
        val a1 = (i * 360f / (teeth * 2) - 9f) * PI / 180.0
        val a2 = (i * 360f / (teeth * 2) + 9f) * PI / 180.0
        val x1 = cx + (r * cos(a1)).toFloat()
        val y1 = cy + (r * sin(a1)).toFloat()
        val x2 = cx + (r * cos(a2)).toFloat()
        val y2 = cy + (r * sin(a2)).toFloat()
        if (i == 0) p.moveTo(x1, y1) else p.lineTo(x1, y1)
        p.lineTo(x2, y2)
    }
    p.close()
    drawPath(p, fill)
    drawPath(p, JetInk, style = stroke)
    drawCircle(PureWhite, radius = w * 0.14f, center = Offset(cx, cy))
    drawCircle(JetInk, radius = w * 0.14f, center = Offset(cx, cy), style = stroke)
}

private fun DrawScope.drawComicQuestion(w: Float, h: Float, fill: Color, stroke: Stroke) {
    drawCircle(fill, radius = w * 0.42f, center = Offset(w * 0.5f, h * 0.5f))
    drawCircle(JetInk, radius = w * 0.42f, center = Offset(w * 0.5f, h * 0.5f), style = stroke)
    val q = Path().apply {
        moveTo(w * 0.38f, h * 0.36f)
        cubicTo(w * 0.38f, h * 0.22f, w * 0.64f, h * 0.22f, w * 0.64f, h * 0.38f)
        cubicTo(w * 0.64f, h * 0.48f, w * 0.50f, h * 0.50f, w * 0.50f, h * 0.59f)
    }
    drawPath(q, JetInk, style = Stroke(width = w * 0.12f, cap = StrokeCap.Round))
    drawCircle(JetInk, radius = w * 0.065f, center = Offset(w * 0.50f, h * 0.74f))
}

private fun DrawScope.drawComicCross(w: Float, h: Float, fill: Color, stroke: Stroke) {
    drawCircle(fill, radius = w * 0.42f, center = Offset(w * 0.5f, h * 0.5f))
    drawCircle(JetInk, radius = w * 0.42f, center = Offset(w * 0.5f, h * 0.5f), style = stroke)
    drawLine(PureWhite, Offset(w * 0.34f, h * 0.34f), Offset(w * 0.66f, h * 0.66f), strokeWidth = w * 0.14f, cap = StrokeCap.Round)
    drawLine(PureWhite, Offset(w * 0.66f, h * 0.34f), Offset(w * 0.34f, h * 0.66f), strokeWidth = w * 0.14f, cap = StrokeCap.Round)
    drawLine(JetInk, Offset(w * 0.34f, h * 0.34f), Offset(w * 0.66f, h * 0.66f), strokeWidth = w * 0.065f, cap = StrokeCap.Round)
    drawLine(JetInk, Offset(w * 0.66f, h * 0.34f), Offset(w * 0.34f, h * 0.66f), strokeWidth = w * 0.065f, cap = StrokeCap.Round)
}

private fun DrawScope.drawComicPencil(w: Float, h: Float, fill: Color, stroke: Stroke) {
    val body = Path().apply {
        moveTo(w * 0.20f, h * 0.80f)
        lineTo(w * 0.25f, h * 0.56f)
        lineTo(w * 0.66f, h * 0.15f)
        lineTo(w * 0.85f, h * 0.34f)
        lineTo(w * 0.44f, h * 0.75f)
        close()
    }
    drawPath(body, fill)
    drawPath(body, JetInk, style = stroke)
    val eraser = Path().apply {
        moveTo(w * 0.58f, h * 0.23f)
        lineTo(w * 0.66f, h * 0.15f)
        lineTo(w * 0.85f, h * 0.34f)
        lineTo(w * 0.77f, h * 0.42f)
        close()
    }
    drawPath(eraser, PicoMagenta)
    drawPath(eraser, JetInk, style = stroke)
}

private fun DrawScope.drawComicDuplicate(w: Float, h: Float, fill: Color, stroke: Stroke) {
    drawRoundRect(PicoTeal, Offset(w * 0.30f, h * 0.14f), Size(w * 0.54f, h * 0.62f), CornerRadius(w * 0.10f))
    drawRoundRect(JetInk, Offset(w * 0.30f, h * 0.14f), Size(w * 0.54f, h * 0.62f), CornerRadius(w * 0.10f), style = stroke)
    drawRoundRect(fill, Offset(w * 0.16f, h * 0.26f), Size(w * 0.54f, h * 0.62f), CornerRadius(w * 0.10f))
    drawRoundRect(JetInk, Offset(w * 0.16f, h * 0.26f), Size(w * 0.54f, h * 0.62f), CornerRadius(w * 0.10f), style = stroke)
}

private fun DrawScope.drawComicShare(w: Float, h: Float, fill: Color, stroke: Stroke) {
    val p = Path().apply {
        moveTo(w * 0.14f, h * 0.52f)
        lineTo(w * 0.86f, h * 0.16f)
        lineTo(w * 0.64f, h * 0.84f)
        lineTo(w * 0.48f, h * 0.58f)
        close()
    }
    drawPath(p, fill)
    drawPath(p, JetInk, style = stroke)
}

private fun DrawScope.drawComicTrash(w: Float, h: Float, fill: Color, stroke: Stroke) {
    drawRoundRect(fill, Offset(w * 0.25f, h * 0.32f), Size(w * 0.50f, h * 0.54f), CornerRadius(w * 0.10f))
    drawRoundRect(JetInk, Offset(w * 0.25f, h * 0.32f), Size(w * 0.50f, h * 0.54f), CornerRadius(w * 0.10f), style = stroke)
    drawRoundRect(PicoGold, Offset(w * 0.18f, h * 0.20f), Size(w * 0.64f, h * 0.14f), CornerRadius(w * 0.06f))
    drawRoundRect(JetInk, Offset(w * 0.18f, h * 0.20f), Size(w * 0.64f, h * 0.14f), CornerRadius(w * 0.06f), style = stroke)
    drawLine(PureWhite, Offset(w * 0.42f, h * 0.46f), Offset(w * 0.42f, h * 0.74f), strokeWidth = w * 0.07f, cap = StrokeCap.Round)
    drawLine(PureWhite, Offset(w * 0.58f, h * 0.46f), Offset(w * 0.58f, h * 0.74f), strokeWidth = w * 0.07f, cap = StrokeCap.Round)
}

private fun DrawScope.drawComicPhone(w: Float, h: Float, fill: Color, stroke: Stroke) {
    drawRoundRect(fill, Offset(w * 0.26f, h * 0.10f), Size(w * 0.48f, h * 0.80f), CornerRadius(w * 0.12f))
    drawRoundRect(JetInk, Offset(w * 0.26f, h * 0.10f), Size(w * 0.48f, h * 0.80f), CornerRadius(w * 0.12f), style = stroke)
    drawRoundRect(PureWhite, Offset(w * 0.33f, h * 0.21f), Size(w * 0.34f, h * 0.52f), CornerRadius(w * 0.05f))
    drawRoundRect(JetInk, Offset(w * 0.33f, h * 0.21f), Size(w * 0.34f, h * 0.52f), CornerRadius(w * 0.05f), style = Stroke(w * 0.06f))
    drawCircle(JetInk, radius = w * 0.045f, center = Offset(w * 0.5f, h * 0.81f))
}

private fun DrawScope.drawComicWifi(w: Float, h: Float, fill: Color, stroke: Stroke) {
    drawCircle(PicoMagenta, radius = w * 0.10f, center = Offset(w * 0.50f, h * 0.77f))
    drawCircle(JetInk, radius = w * 0.10f, center = Offset(w * 0.50f, h * 0.77f), style = Stroke(w * 0.07f))
    listOf(w * 0.26f to -135f, w * 0.40f to -135f).forEach { (r, start) ->
        val arcRect = Rect(w * 0.50f - r, h * 0.77f - r, w * 0.50f + r, h * 0.77f + r)
        drawArc(fill, start, 90f, false, arcRect.topLeft, arcRect.size, style = Stroke(w * 0.13f, cap = StrokeCap.Round))
        drawArc(JetInk, start, 90f, false, arcRect.topLeft, arcRect.size, style = Stroke(w * 0.06f, cap = StrokeCap.Round))
    }
}

private fun DrawScope.drawComicGlobe(w: Float, h: Float, fill: Color, stroke: Stroke) {
    drawCircle(fill, radius = w * 0.40f, center = Offset(w * 0.5f, h * 0.5f))
    drawOval(PicoLime, Offset(w * 0.33f, h * 0.12f), Size(w * 0.34f, h * 0.76f))
    drawCircle(JetInk, radius = w * 0.40f, center = Offset(w * 0.5f, h * 0.5f), style = stroke)
    drawOval(JetInk, Offset(w * 0.33f, h * 0.12f), Size(w * 0.34f, h * 0.76f), style = Stroke(w * 0.07f))
    drawLine(JetInk, Offset(w * 0.12f, h * 0.5f), Offset(w * 0.88f, h * 0.5f), strokeWidth = w * 0.07f)
}

private fun DrawScope.drawComicCrown(w: Float, h: Float, fill: Color, stroke: Stroke) {
    val p = Path().apply {
        moveTo(w * 0.14f, h * 0.76f)
        lineTo(w * 0.12f, h * 0.28f)
        lineTo(w * 0.34f, h * 0.52f)
        lineTo(w * 0.50f, h * 0.20f)
        lineTo(w * 0.66f, h * 0.52f)
        lineTo(w * 0.88f, h * 0.28f)
        lineTo(w * 0.86f, h * 0.76f)
        close()
    }
    drawPath(p, fill)
    drawPath(p, JetInk, style = stroke)
    drawCircle(PicoMagenta, radius = w * 0.07f, center = Offset(w * 0.50f, h * 0.62f))
    drawCircle(JetInk, radius = w * 0.07f, center = Offset(w * 0.50f, h * 0.62f), style = Stroke(w * 0.05f))
}

private fun DrawScope.drawComicTimer(w: Float, h: Float, fill: Color, stroke: Stroke) {
    drawRect(PicoTangerine, Offset(w * 0.40f, h * 0.10f), Size(w * 0.20f, h * 0.12f))
    drawRect(JetInk, Offset(w * 0.40f, h * 0.10f), Size(w * 0.20f, h * 0.12f), style = Stroke(w * 0.07f))
    drawCircle(fill, radius = w * 0.35f, center = Offset(w * 0.5f, h * 0.56f))
    drawCircle(PureWhite, radius = w * 0.23f, center = Offset(w * 0.5f, h * 0.56f))
    drawCircle(JetInk, radius = w * 0.35f, center = Offset(w * 0.5f, h * 0.56f), style = stroke)
    drawLine(JetInk, Offset(w * 0.5f, h * 0.56f), Offset(w * 0.5f, h * 0.38f), strokeWidth = w * 0.08f, cap = StrokeCap.Round)
    drawLine(JetInk, Offset(w * 0.5f, h * 0.56f), Offset(w * 0.64f, h * 0.56f), strokeWidth = w * 0.08f, cap = StrokeCap.Round)
}

private fun DrawScope.drawComicCheck(w: Float, h: Float, fill: Color, stroke: Stroke) {
    drawCircle(fill, radius = w * 0.42f, center = Offset(w * 0.5f, h * 0.5f))
    drawCircle(JetInk, radius = w * 0.42f, center = Offset(w * 0.5f, h * 0.5f), style = stroke)
    val c = Path().apply {
        moveTo(w * 0.28f, h * 0.52f)
        lineTo(w * 0.44f, h * 0.68f)
        lineTo(w * 0.72f, h * 0.34f)
    }
    drawPath(c, PureWhite, style = Stroke(w * 0.15f, cap = StrokeCap.Round, join = StrokeJoin.Round))
    drawPath(c, JetInk, style = Stroke(w * 0.06f, cap = StrokeCap.Round, join = StrokeJoin.Round))
}

private fun DrawScope.drawComicPlus(w: Float, h: Float, fill: Color, stroke: Stroke) {
    val p = Path().apply {
        moveTo(w * 0.38f, h * 0.14f); lineTo(w * 0.62f, h * 0.14f); lineTo(w * 0.62f, h * 0.38f)
        lineTo(w * 0.86f, h * 0.38f); lineTo(w * 0.86f, h * 0.62f); lineTo(w * 0.62f, h * 0.62f)
        lineTo(w * 0.62f, h * 0.86f); lineTo(w * 0.38f, h * 0.86f); lineTo(w * 0.38f, h * 0.62f)
        lineTo(w * 0.14f, h * 0.62f); lineTo(w * 0.14f, h * 0.38f); lineTo(w * 0.38f, h * 0.38f)
        close()
    }
    drawPath(p, fill)
    drawPath(p, JetInk, style = stroke)
}

private fun DrawScope.drawComicPlay(w: Float, h: Float, fill: Color, stroke: Stroke) {
    val p = Path().apply {
        moveTo(w * 0.24f, h * 0.16f)
        lineTo(w * 0.84f, h * 0.50f)
        lineTo(w * 0.24f, h * 0.84f)
        close()
    }
    drawPath(p, fill)
    drawPath(p, JetInk, style = stroke)
}

private fun DrawScope.drawComicPlayers(w: Float, h: Float, fill: Color, stroke: Stroke) {
    drawCircle(PicoTeal, radius = w * 0.16f, center = Offset(w * 0.68f, h * 0.34f))
    drawCircle(JetInk, radius = w * 0.16f, center = Offset(w * 0.68f, h * 0.34f), style = stroke)
    drawRoundRect(PicoTeal, Offset(w * 0.50f, h * 0.54f), Size(w * 0.38f, h * 0.30f), CornerRadius(w * 0.15f))
    drawRoundRect(JetInk, Offset(w * 0.50f, h * 0.54f), Size(w * 0.38f, h * 0.30f), CornerRadius(w * 0.15f), style = stroke)

    drawCircle(fill, radius = w * 0.18f, center = Offset(w * 0.36f, h * 0.32f))
    drawCircle(JetInk, radius = w * 0.18f, center = Offset(w * 0.36f, h * 0.32f), style = stroke)
    drawRoundRect(fill, Offset(w * 0.14f, h * 0.52f), Size(w * 0.44f, h * 0.34f), CornerRadius(w * 0.18f))
    drawRoundRect(JetInk, Offset(w * 0.14f, h * 0.52f), Size(w * 0.44f, h * 0.34f), CornerRadius(w * 0.18f), style = stroke)
}

private fun DrawScope.drawComicDeck(w: Float, h: Float, fill: Color, stroke: Stroke) {
    drawRoundRect(PicoGold, Offset(w * 0.30f, h * 0.12f), Size(w * 0.52f, h * 0.66f), CornerRadius(w * 0.10f))
    drawRoundRect(JetInk, Offset(w * 0.30f, h * 0.12f), Size(w * 0.52f, h * 0.66f), CornerRadius(w * 0.10f), style = stroke)
    drawRoundRect(fill, Offset(w * 0.18f, h * 0.22f), Size(w * 0.52f, h * 0.66f), CornerRadius(w * 0.10f))
    drawRoundRect(JetInk, Offset(w * 0.18f, h * 0.22f), Size(w * 0.52f, h * 0.66f), CornerRadius(w * 0.10f), style = stroke)
    drawCircle(PureWhite, radius = w * 0.11f, center = Offset(w * 0.44f, h * 0.55f))
    drawCircle(JetInk, radius = w * 0.11f, center = Offset(w * 0.44f, h * 0.55f), style = Stroke(w * 0.06f))
}

private fun DrawScope.drawComicQr(w: Float, h: Float, fill: Color, stroke: Stroke) {
    drawRoundRect(fill, Offset(w * 0.14f, h * 0.14f), Size(w * 0.72f, h * 0.72f), CornerRadius(w * 0.12f))
    drawRoundRect(JetInk, Offset(w * 0.14f, h * 0.14f), Size(w * 0.72f, h * 0.72f), CornerRadius(w * 0.12f), style = stroke)
    drawRect(JetInk, Offset(w * 0.24f, h * 0.24f), Size(w * 0.20f, h * 0.20f))
    drawRect(JetInk, Offset(w * 0.56f, h * 0.24f), Size(w * 0.20f, h * 0.20f))
    drawRect(JetInk, Offset(w * 0.24f, h * 0.56f), Size(w * 0.20f, h * 0.20f))
    drawRect(PicoGold, Offset(w * 0.56f, h * 0.56f), Size(w * 0.18f, h * 0.18f))
}

private fun DrawScope.drawComicSearch(w: Float, h: Float, fill: Color, stroke: Stroke) {
    drawLine(PicoGold, Offset(w * 0.58f, h * 0.58f), Offset(w * 0.84f, h * 0.84f), strokeWidth = w * 0.16f, cap = StrokeCap.Round)
    drawLine(JetInk, Offset(w * 0.58f, h * 0.58f), Offset(w * 0.84f, h * 0.84f), strokeWidth = w * 0.08f, cap = StrokeCap.Round)
    drawCircle(fill, radius = w * 0.28f, center = Offset(w * 0.42f, h * 0.42f))
    drawCircle(JetInk, radius = w * 0.28f, center = Offset(w * 0.42f, h * 0.42f), style = stroke)
}

private fun DrawScope.drawComicStar(w: Float, h: Float, filled: Boolean, fill: Color, stroke: Stroke) {
    val cx = w * 0.5f
    val cy = h * 0.52f
    val outer = w * 0.44f
    val inner = w * 0.20f
    val p = Path()
    for (i in 0 until 10) {
        val r = if (i % 2 == 0) outer else inner
        val a = (i * 36f - 90f) * PI / 180.0
        val x = cx + (r * cos(a)).toFloat()
        val y = cy + (r * sin(a)).toFloat()
        if (i == 0) p.moveTo(x, y) else p.lineTo(x, y)
    }
    p.close()
    drawPath(p, if (filled) fill else PureWhite)
    drawPath(p, JetInk, style = stroke)
}

private fun DrawScope.drawComicRefresh(w: Float, h: Float, fill: Color, stroke: Stroke) {
    val rect = Rect(w * 0.18f, h * 0.18f, w * 0.82f, h * 0.82f)
    drawArc(fill, -40f, 270f, false, rect.topLeft, rect.size, style = Stroke(w * 0.16f, cap = StrokeCap.Round))
    drawArc(JetInk, -40f, 270f, false, rect.topLeft, rect.size, style = Stroke(w * 0.07f, cap = StrokeCap.Round))
    val tip = Path().apply {
        moveTo(w * 0.84f, h * 0.22f)
        lineTo(w * 0.86f, h * 0.48f)
        lineTo(w * 0.60f, h * 0.42f)
        close()
    }
    drawPath(tip, fill)
    drawPath(tip, JetInk, style = Stroke(w * 0.07f, join = StrokeJoin.Round))
}

private fun DrawScope.drawComicBrush(w: Float, h: Float, fill: Color, stroke: Stroke) {
    val handle = Path().apply {
        moveTo(w * 0.36f, h * 0.64f)
        lineTo(w * 0.80f, h * 0.16f)
        lineTo(w * 0.88f, h * 0.24f)
        lineTo(w * 0.44f, h * 0.72f)
        close()
    }
    drawPath(handle, PicoGold)
    drawPath(handle, JetInk, style = stroke)
    drawCircle(fill, radius = w * 0.17f, center = Offset(w * 0.30f, h * 0.72f))
    drawCircle(JetInk, radius = w * 0.17f, center = Offset(w * 0.30f, h * 0.72f), style = stroke)
}

private fun DrawScope.drawComicEye(w: Float, h: Float, hidden: Boolean, fill: Color, stroke: Stroke) {
    val eye = Path().apply {
        moveTo(w * 0.10f, h * 0.50f)
        quadraticTo(w * 0.50f, h * 0.14f, w * 0.90f, h * 0.50f)
        quadraticTo(w * 0.50f, h * 0.86f, w * 0.10f, h * 0.50f)
        close()
    }
    drawPath(eye, fill)
    drawPath(eye, JetInk, style = stroke)
    drawCircle(PureWhite, radius = w * 0.16f, center = Offset(w * 0.5f, h * 0.5f))
    drawCircle(JetInk, radius = w * 0.10f, center = Offset(w * 0.5f, h * 0.5f))
    if (hidden) {
        drawLine(PicoMagenta, Offset(w * 0.16f, h * 0.80f), Offset(w * 0.84f, h * 0.20f), strokeWidth = w * 0.14f, cap = StrokeCap.Round)
        drawLine(JetInk, Offset(w * 0.16f, h * 0.80f), Offset(w * 0.84f, h * 0.20f), strokeWidth = w * 0.06f, cap = StrokeCap.Round)
    }
}

private fun DrawScope.drawComicCamera(w: Float, h: Float, fill: Color, stroke: Stroke) {
    drawRoundRect(PicoGold, Offset(w * 0.34f, h * 0.16f), Size(w * 0.32f, h * 0.14f), CornerRadius(w * 0.06f))
    drawRoundRect(JetInk, Offset(w * 0.34f, h * 0.16f), Size(w * 0.32f, h * 0.14f), CornerRadius(w * 0.06f), style = stroke)
    drawRoundRect(fill, Offset(w * 0.12f, h * 0.26f), Size(w * 0.76f, h * 0.56f), CornerRadius(w * 0.14f))
    drawRoundRect(JetInk, Offset(w * 0.12f, h * 0.26f), Size(w * 0.76f, h * 0.56f), CornerRadius(w * 0.14f), style = stroke)
    drawCircle(PureWhite, radius = w * 0.17f, center = Offset(w * 0.50f, h * 0.54f))
    drawCircle(JetInk, radius = w * 0.17f, center = Offset(w * 0.50f, h * 0.54f), style = stroke)
}

private fun DrawScope.drawComicClipboard(w: Float, h: Float, fill: Color, stroke: Stroke) {
    drawRoundRect(fill, Offset(w * 0.20f, h * 0.20f), Size(w * 0.60f, h * 0.68f), CornerRadius(w * 0.10f))
    drawRoundRect(JetInk, Offset(w * 0.20f, h * 0.20f), Size(w * 0.60f, h * 0.68f), CornerRadius(w * 0.10f), style = stroke)
    drawRoundRect(PicoGold, Offset(w * 0.34f, h * 0.10f), Size(w * 0.32f, h * 0.16f), CornerRadius(w * 0.06f))
    drawRoundRect(JetInk, Offset(w * 0.34f, h * 0.10f), Size(w * 0.32f, h * 0.16f), CornerRadius(w * 0.06f), style = stroke)
}

private fun DrawScope.drawComicFolder(w: Float, h: Float, fill: Color, stroke: Stroke) {
    val p = Path().apply {
        moveTo(w * 0.14f, h * 0.22f)
        lineTo(w * 0.44f, h * 0.22f)
        lineTo(w * 0.52f, h * 0.34f)
        lineTo(w * 0.86f, h * 0.34f)
        lineTo(w * 0.86f, h * 0.80f)
        lineTo(w * 0.14f, h * 0.80f)
        close()
    }
    drawPath(p, fill)
    drawPath(p, JetInk, style = stroke)
}

private fun DrawScope.drawComicImportList(w: Float, h: Float, fill: Color, stroke: Stroke) {
    drawRoundRect(fill, Offset(w * 0.14f, h * 0.16f), Size(w * 0.72f, h * 0.68f), CornerRadius(w * 0.12f))
    drawRoundRect(JetInk, Offset(w * 0.14f, h * 0.16f), Size(w * 0.72f, h * 0.68f), CornerRadius(w * 0.12f), style = stroke)
    drawLine(JetInk, Offset(w * 0.28f, h * 0.36f), Offset(w * 0.72f, h * 0.36f), strokeWidth = w * 0.08f, cap = StrokeCap.Round)
    drawLine(JetInk, Offset(w * 0.28f, h * 0.52f), Offset(w * 0.72f, h * 0.52f), strokeWidth = w * 0.08f, cap = StrokeCap.Round)
    drawLine(JetInk, Offset(w * 0.28f, h * 0.68f), Offset(w * 0.56f, h * 0.68f), strokeWidth = w * 0.08f, cap = StrokeCap.Round)
}

private fun DrawScope.drawComicTransfer(w: Float, h: Float, up: Boolean, fill: Color, stroke: Stroke) {
    drawRoundRect(PureWhite, Offset(w * 0.18f, h * 0.66f), Size(w * 0.64f, h * 0.18f), CornerRadius(w * 0.06f))
    drawRoundRect(JetInk, Offset(w * 0.18f, h * 0.66f), Size(w * 0.64f, h * 0.18f), CornerRadius(w * 0.06f), style = stroke)
    val arrow = Path().apply {
        if (up) {
            moveTo(w * 0.50f, h * 0.12f); lineTo(w * 0.74f, h * 0.38f); lineTo(w * 0.60f, h * 0.38f)
            lineTo(w * 0.60f, h * 0.62f); lineTo(w * 0.40f, h * 0.62f); lineTo(w * 0.40f, h * 0.38f)
            lineTo(w * 0.26f, h * 0.38f)
        } else {
            moveTo(w * 0.50f, h * 0.62f); lineTo(w * 0.74f, h * 0.36f); lineTo(w * 0.60f, h * 0.36f)
            lineTo(w * 0.60f, h * 0.12f); lineTo(w * 0.40f, h * 0.12f); lineTo(w * 0.40f, h * 0.36f)
            lineTo(w * 0.26f, h * 0.36f)
        }
        close()
    }
    drawPath(arrow, fill)
    drawPath(arrow, JetInk, style = stroke)
}

private fun DrawScope.drawComicFlame(w: Float, h: Float, fill: Color, stroke: Stroke) {
    val outer = Path().apply {
        moveTo(w * 0.50f, h * 0.10f)
        cubicTo(w * 0.80f, h * 0.34f, w * 0.86f, h * 0.64f, w * 0.72f, h * 0.82f)
        cubicTo(w * 0.62f, h * 0.92f, w * 0.38f, h * 0.92f, w * 0.28f, h * 0.82f)
        cubicTo(w * 0.14f, h * 0.64f, w * 0.22f, h * 0.38f, w * 0.50f, h * 0.10f)
        close()
    }
    drawPath(outer, fill)
    drawPath(outer, JetInk, style = stroke)
    val inner = Path().apply {
        moveTo(w * 0.50f, h * 0.44f)
        cubicTo(w * 0.65f, h * 0.58f, w * 0.64f, h * 0.80f, w * 0.50f, h * 0.82f)
        cubicTo(w * 0.36f, h * 0.80f, w * 0.35f, h * 0.58f, w * 0.50f, h * 0.44f)
        close()
    }
    drawPath(inner, PicoGold)
}

private fun DrawScope.drawComicSpeaker(w: Float, h: Float, fill: Color, stroke: Stroke) {
    val cone = Path().apply {
        moveTo(w * 0.16f, h * 0.38f)
        lineTo(w * 0.36f, h * 0.38f)
        lineTo(w * 0.60f, h * 0.18f)
        lineTo(w * 0.60f, h * 0.82f)
        lineTo(w * 0.36f, h * 0.62f)
        lineTo(w * 0.16f, h * 0.62f)
        close()
    }
    drawPath(cone, fill)
    drawPath(cone, JetInk, style = stroke)
    drawArc(PicoGold, -45f, 90f, false, Offset(w * 0.56f, h * 0.28f), Size(w * 0.28f, h * 0.44f), style = Stroke(w * 0.11f, cap = StrokeCap.Round))
    drawArc(JetInk, -45f, 90f, false, Offset(w * 0.56f, h * 0.28f), Size(w * 0.28f, h * 0.44f), style = Stroke(w * 0.05f, cap = StrokeCap.Round))
}

private fun DrawScope.drawComicSpeakerMuted(w: Float, h: Float, fill: Color, stroke: Stroke) {
    val cone = Path().apply {
        moveTo(w * 0.14f, h * 0.38f)
        lineTo(w * 0.34f, h * 0.38f)
        lineTo(w * 0.56f, h * 0.18f)
        lineTo(w * 0.56f, h * 0.82f)
        lineTo(w * 0.34f, h * 0.62f)
        lineTo(w * 0.14f, h * 0.62f)
        close()
    }
    drawPath(cone, fill)
    drawPath(cone, JetInk, style = stroke)
    drawLine(PicoGold, Offset(w * 0.66f, h * 0.34f), Offset(w * 0.88f, h * 0.66f), strokeWidth = w * 0.13f, cap = StrokeCap.Round)
    drawLine(PicoGold, Offset(w * 0.88f, h * 0.34f), Offset(w * 0.66f, h * 0.66f), strokeWidth = w * 0.13f, cap = StrokeCap.Round)
    drawLine(JetInk, Offset(w * 0.66f, h * 0.34f), Offset(w * 0.88f, h * 0.66f), strokeWidth = w * 0.06f, cap = StrokeCap.Round)
    drawLine(JetInk, Offset(w * 0.88f, h * 0.34f), Offset(w * 0.66f, h * 0.66f), strokeWidth = w * 0.06f, cap = StrokeCap.Round)
}

private fun DrawScope.drawComicVibrate(w: Float, h: Float, fill: Color, stroke: Stroke) {
    drawRoundRect(fill, Offset(w * 0.30f, h * 0.16f), Size(w * 0.40f, h * 0.68f), CornerRadius(w * 0.10f))
    drawRoundRect(JetInk, Offset(w * 0.30f, h * 0.16f), Size(w * 0.40f, h * 0.68f), CornerRadius(w * 0.10f), style = stroke)
    drawRoundRect(PureWhite, Offset(w * 0.37f, h * 0.26f), Size(w * 0.26f, h * 0.40f), CornerRadius(w * 0.05f))
    drawLine(PicoGold, Offset(w * 0.16f, h * 0.32f), Offset(w * 0.16f, h * 0.68f), strokeWidth = w * 0.10f, cap = StrokeCap.Round)
    drawLine(PicoGold, Offset(w * 0.84f, h * 0.32f), Offset(w * 0.84f, h * 0.68f), strokeWidth = w * 0.10f, cap = StrokeCap.Round)
}

private fun DrawScope.drawComicMotion(w: Float, h: Float, fill: Color, stroke: Stroke) {
    drawCircle(fill, radius = w * 0.24f, center = Offset(w * 0.64f, h * 0.50f))
    drawCircle(JetInk, radius = w * 0.24f, center = Offset(w * 0.64f, h * 0.50f), style = stroke)
    drawLine(PicoGold, Offset(w * 0.14f, h * 0.32f), Offset(w * 0.36f, h * 0.32f), strokeWidth = w * 0.10f, cap = StrokeCap.Round)
    drawLine(PicoMagenta, Offset(w * 0.10f, h * 0.50f), Offset(w * 0.32f, h * 0.50f), strokeWidth = w * 0.10f, cap = StrokeCap.Round)
    drawLine(PicoGold, Offset(w * 0.16f, h * 0.68f), Offset(w * 0.36f, h * 0.68f), strokeWidth = w * 0.10f, cap = StrokeCap.Round)
}

private fun DrawScope.drawComicShield(w: Float, h: Float, fill: Color, stroke: Stroke) {
    val p = Path().apply {
        moveTo(w * 0.50f, h * 0.12f)
        lineTo(w * 0.84f, h * 0.26f)
        cubicTo(w * 0.84f, h * 0.60f, w * 0.68f, h * 0.78f, w * 0.50f, h * 0.88f)
        cubicTo(w * 0.32f, h * 0.78f, w * 0.16f, h * 0.60f, w * 0.16f, h * 0.26f)
        close()
    }
    drawPath(p, fill)
    drawPath(p, JetInk, style = stroke)
    val check = Path().apply {
        moveTo(w * 0.34f, h * 0.50f)
        lineTo(w * 0.46f, h * 0.63f)
        lineTo(w * 0.68f, h * 0.38f)
    }
    drawPath(check, PureWhite, style = Stroke(w * 0.11f, cap = StrokeCap.Round, join = StrokeJoin.Round))
}

private fun DrawScope.drawComicBomb(w: Float, h: Float, fill: Color, stroke: Stroke) {
    drawCircle(fill, radius = w * 0.34f, center = Offset(w * 0.46f, h * 0.58f))
    drawCircle(JetInk, radius = w * 0.34f, center = Offset(w * 0.46f, h * 0.58f), style = stroke)
    drawCircle(PureWhite, radius = w * 0.08f, center = Offset(w * 0.34f, h * 0.46f))
    drawLine(JetInk, Offset(w * 0.62f, h * 0.30f), Offset(w * 0.78f, h * 0.18f), strokeWidth = w * 0.09f, cap = StrokeCap.Round)
    drawCircle(PicoGold, radius = w * 0.12f, center = Offset(w * 0.80f, h * 0.18f))
    drawCircle(PicoMagenta, radius = w * 0.06f, center = Offset(w * 0.80f, h * 0.18f))
}

private fun DrawScope.drawComicDetective(w: Float, h: Float, fill: Color, stroke: Stroke) {
    val crown = Path().apply {
        moveTo(w * 0.22f, h * 0.60f)
        lineTo(w * 0.30f, h * 0.24f)
        lineTo(w * 0.50f, h * 0.32f)
        lineTo(w * 0.70f, h * 0.24f)
        lineTo(w * 0.78f, h * 0.60f)
        close()
    }
    drawPath(crown, fill)
    drawPath(crown, JetInk, style = stroke)
    drawOval(PicoGold, Offset(w * 0.10f, h * 0.54f), Size(w * 0.80f, h * 0.24f))
    drawOval(JetInk, Offset(w * 0.10f, h * 0.54f), Size(w * 0.80f, h * 0.24f), style = stroke)
}

private fun DrawScope.drawComicChatBubble(w: Float, h: Float, fill: Color, stroke: Stroke) {
    drawRoundRect(fill, Offset(w * 0.14f, h * 0.16f), Size(w * 0.72f, h * 0.56f), CornerRadius(w * 0.18f))
    drawRoundRect(JetInk, Offset(w * 0.14f, h * 0.16f), Size(w * 0.72f, h * 0.56f), CornerRadius(w * 0.18f), style = stroke)
    val tail = Path().apply {
        moveTo(w * 0.28f, h * 0.70f)
        lineTo(w * 0.22f, h * 0.86f)
        lineTo(w * 0.44f, h * 0.70f)
        close()
    }
    drawPath(tail, fill)
    drawPath(tail, JetInk, style = stroke)
    drawCircle(JetInk, w * 0.055f, Offset(w * 0.36f, h * 0.44f))
    drawCircle(JetInk, w * 0.055f, Offset(w * 0.50f, h * 0.44f))
    drawCircle(JetInk, w * 0.055f, Offset(w * 0.64f, h * 0.44f))
}

private fun DrawScope.drawComicTrophy(w: Float, h: Float, fill: Color, stroke: Stroke) {
    val cup = Path().apply {
        moveTo(w * 0.22f, h * 0.18f)
        lineTo(w * 0.78f, h * 0.18f)
        cubicTo(w * 0.76f, h * 0.54f, w * 0.64f, h * 0.62f, w * 0.50f, h * 0.62f)
        cubicTo(w * 0.36f, h * 0.62f, w * 0.24f, h * 0.54f, w * 0.22f, h * 0.18f)
        close()
    }
    drawPath(cup, fill)
    drawPath(cup, JetInk, style = stroke)
    drawLine(JetInk, Offset(w * 0.50f, h * 0.62f), Offset(w * 0.50f, h * 0.80f), strokeWidth = w * 0.12f, cap = StrokeCap.Round)
    drawRoundRect(PicoTangerine, Offset(w * 0.28f, h * 0.76f), Size(w * 0.44f, h * 0.12f), CornerRadius(w * 0.05f))
    drawRoundRect(JetInk, Offset(w * 0.28f, h * 0.76f), Size(w * 0.44f, h * 0.12f), CornerRadius(w * 0.05f), style = stroke)
}
