package com.example.ui.components

import androidx.compose.animation.core.Spring
import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.animation.core.spring
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.interaction.MutableInteractionSource
import androidx.compose.foundation.interaction.collectIsPressedAsState
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.BoxScope
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.offset
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.ContentCopy
import androidx.compose.material.icons.rounded.DeleteOutline
import androidx.compose.material.icons.rounded.Edit
import androidx.compose.material.icons.rounded.Share
import androidx.compose.material3.Icon
import androidx.compose.material3.OutlinedTextFieldDefaults
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.minimumInteractiveComponentSize
import androidx.compose.material3.ripple
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.scale
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.Shape
import androidx.compose.ui.graphics.StrokeJoin
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.hapticfeedback.HapticFeedbackType
import androidx.compose.ui.platform.LocalDensity
import androidx.compose.ui.platform.LocalHapticFeedback
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.semantics.clearAndSetSemantics
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.semantics.heading
import androidx.compose.ui.semantics.selected
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.font.FontFamily
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.TextUnit
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.ui.theme.ComicInk
import com.example.ui.theme.CrispWhite
import com.example.ui.theme.JetInk
import com.example.ui.theme.PicoCobalt
import com.example.ui.theme.PicoDisplayFontFamily
import com.example.ui.theme.PicoElectricGreen
import com.example.ui.theme.PicoGold
import com.example.ui.theme.PicoLime
import com.example.ui.theme.PicoMagenta
import com.example.ui.theme.PicoNeonYellow
import com.example.ui.theme.PicoTangerine
import com.example.ui.theme.PicoHeadlineFontFamily
import com.example.ui.theme.PicoTeal
import com.example.ui.theme.PicoViolet
import com.example.ui.theme.PicoboomTheme
import com.example.ui.theme.PureBlack
import com.example.ui.theme.PureWhite
import com.example.ui.theme.PureWhiteContour
import com.example.ui.theme.RichInk
import com.example.ui.theme.RubikFontFamily
import com.example.ui.theme.UiSansFontFamily
import com.example.ui.theme.WarmCreamBg
import com.example.ui.theme.picoboomForegroundOn
import com.example.ui.theme.picoboomSubtitleOn

/**
 * Signature Picoboom double-outlined sticker lettering:
 * Outer solid #FFFFFF sticker contour + inner #000000 ink stroke + subtle drop shadow.
 * Used for DEEP GAME wordmark, Hero & Lobby titles, and Card display headers.
 */
@Composable
fun DoubleOutlinedStickerText(
    text: String,
    modifier: Modifier = Modifier,
    fontSize: TextUnit = 32.sp,
    lineHeight: TextUnit = (fontSize.value * 1.02f).sp,
    fillColor: Color = PureWhiteContour,
    innerOutlineColor: Color = ComicInk,
    outerContourColor: Color = PureWhiteContour,
    outerStrokeDp: Dp = 10.dp,
    innerStrokeDp: Dp = 5.5.dp,
    shadowOffsetDp: Dp = 4.dp,
    maxLines: Int = 2,
    textAlign: TextAlign = TextAlign.Center,
    fontFamily: FontFamily = PicoHeadlineFontFamily
) {
    val density = LocalDensity.current
    val outerPx = with(density) { outerStrokeDp.toPx() }
    val innerPx = with(density) { innerStrokeDp.toPx() }
    val tracking = if (fontFamily == PicoHeadlineFontFamily) (-0.6).sp else (-0.3).sp

    Box(modifier = modifier, contentAlignment = Alignment.Center) {
        if (shadowOffsetDp > 0.dp) {
            Text(
                text = text,
                fontFamily = fontFamily,
                fontWeight = FontWeight.Normal,
                fontSize = fontSize,
                lineHeight = lineHeight,
                letterSpacing = tracking,
                color = innerOutlineColor,
                textAlign = textAlign,
                maxLines = maxLines,
                style = TextStyle(drawStyle = Stroke(width = innerPx, join = StrokeJoin.Round)),
                modifier = Modifier
                    .offset(y = shadowOffsetDp)
                    .clearAndSetSemantics {}
            )
        }
        if (outerStrokeDp > innerStrokeDp) {
            Text(
                text = text,
                fontFamily = fontFamily,
                fontWeight = FontWeight.Normal,
                fontSize = fontSize,
                lineHeight = lineHeight,
                letterSpacing = tracking,
                color = outerContourColor,
                textAlign = textAlign,
                maxLines = maxLines,
                style = TextStyle(drawStyle = Stroke(width = outerPx, join = StrokeJoin.Round)),
                modifier = Modifier.clearAndSetSemantics {}
            )
        }
        Text(
            text = text,
            fontFamily = fontFamily,
            fontWeight = FontWeight.Normal,
            fontSize = fontSize,
            lineHeight = lineHeight,
            letterSpacing = tracking,
            color = innerOutlineColor,
            textAlign = textAlign,
            maxLines = maxLines,
            style = TextStyle(drawStyle = Stroke(width = innerPx, join = StrokeJoin.Round)),
            modifier = Modifier.clearAndSetSemantics {}
        )
        Text(
            text = text,
            fontFamily = fontFamily,
            fontWeight = FontWeight.Normal,
            fontSize = fontSize,
            lineHeight = lineHeight,
            letterSpacing = tracking,
            color = fillColor,
            textAlign = textAlign,
            maxLines = maxLines
        )
    }
}

/**
 * Stacked 2-tone outlined game title (White top line + Accent/Yellow bottom line) matching
 * Picoboom's hero & card headers ("COLOR / HUNT", "TRUTH or / DARE", "IMPOSTER / CLASSIC").
 */
@Composable
fun StackedModeStickerTitle(
    title: String,
    accentColor: Color,
    modifier: Modifier = Modifier,
    showOuterWhiteHalo: Boolean = true
) {
    val upper = title.trim().uppercase()
    val words = upper.split(" ").filter { it.isNotBlank() }
    val (topLine, bottomLine) = when {
        words.size <= 1 -> null to upper
        words.size == 2 -> words[0] to words[1]
        else -> words.dropLast(1).joinToString(" ") to words.last()
    }
    val bottomFill = if (accentColor == PureBlack || accentColor == JetInk) PicoNeonYellow else accentColor

    Column(
        modifier = modifier
            .padding(top = 6.dp, bottom = 4.dp)
            .clearAndSetSemantics {
                contentDescription = title
                heading()
            },
        horizontalAlignment = Alignment.CenterHorizontally,
        verticalArrangement = Arrangement.spacedBy((-2).dp)
    ) {
        if (topLine != null) {
            val topFontSize = if (topLine.length >= 10) 24.sp else 30.sp
            DoubleOutlinedStickerText(
                text = topLine,
                fontSize = topFontSize,
                lineHeight = topFontSize * 1.15f,
                fillColor = CrispWhite,
                outerStrokeDp = if (showOuterWhiteHalo) 10.dp else 0.dp,
                innerStrokeDp = 6.dp,
                shadowOffsetDp = 3.dp,
                maxLines = 1,
                fontFamily = PicoHeadlineFontFamily
            )
        }
        val bottomFontSize = when {
            bottomLine.length >= 12 -> 30.sp
            bottomLine.length >= 9 -> 36.sp
            else -> 44.sp
        }
        DoubleOutlinedStickerText(
            text = bottomLine,
            fontSize = bottomFontSize,
            lineHeight = bottomFontSize * 1.15f,
            fillColor = bottomFill,
            outerStrokeDp = if (showOuterWhiteHalo) 12.dp else 0.dp,
            innerStrokeDp = 7.dp,
            shadowOffsetDp = 4.dp,
            maxLines = 1,
            fontFamily = PicoHeadlineFontFamily
        )
    }
}

/**
 * Crisp #000000-outlined heavy display text for card titles and badges.
 */
@Composable
fun StickerLabelText(
    text: String,
    modifier: Modifier = Modifier,
    fontSize: TextUnit = 19.sp,
    fillColor: Color = CrispWhite,
    outlineColor: Color = ComicInk,
    strokeDp: Dp = 3.2.dp,
    maxLines: Int = 1,
    textAlign: TextAlign = TextAlign.Center
) {
    val strokePx = with(LocalDensity.current) { strokeDp.toPx() }
    Box(modifier = modifier, contentAlignment = Alignment.Center) {
        Text(
            text = text,
            fontFamily = PicoHeadlineFontFamily,
            fontWeight = FontWeight.Normal,
            fontSize = fontSize,
            letterSpacing = (-0.4).sp,
            color = outlineColor,
            textAlign = textAlign,
            maxLines = maxLines,
            overflow = TextOverflow.Ellipsis,
            style = TextStyle(drawStyle = Stroke(width = strokePx, join = StrokeJoin.Round)),
            modifier = Modifier
                .offset(y = 1.5.dp)
                .clearAndSetSemantics {}
        )
        Text(
            text = text,
            fontFamily = PicoHeadlineFontFamily,
            fontWeight = FontWeight.Normal,
            fontSize = fontSize,
            letterSpacing = (-0.4).sp,
            color = outlineColor,
            textAlign = textAlign,
            maxLines = maxLines,
            overflow = TextOverflow.Ellipsis,
            style = TextStyle(drawStyle = Stroke(width = strokePx, join = StrokeJoin.Round)),
            modifier = Modifier.clearAndSetSemantics {}
        )
        Text(
            text = text,
            fontFamily = PicoHeadlineFontFamily,
            fontWeight = FontWeight.Normal,
            fontSize = fontSize,
            letterSpacing = (-0.4).sp,
            color = fillColor,
            textAlign = textAlign,
            maxLines = maxLines,
            overflow = TextOverflow.Ellipsis
        )
    }
}

/**
 * Clean flat Picoboom panel card:
 * Uses sleek #141416 (dark) / #FFFFFF (light) surface with 1dp hairline border
 * (zero bulky 3dp cartoon outline, zero 5dp 3D bottom lip, zero white gloss overlay).
 */
@Composable
fun ArcadePanelCard(
    modifier: Modifier = Modifier,
    containerColor: Color = PicoboomTheme.colors.panelBg,
    cornerRadius: Dp = 20.dp,
    lipHeight: Dp = 0.dp,
    fillHeight: Boolean = false,
    onClick: (() -> Unit)? = null,
    hapticsEnabled: Boolean = true,
    testTag: String = "",
    content: @Composable BoxScope.() -> Unit
) {
    val themeColors = PicoboomTheme.colors
    val resolvedContainer = if (containerColor == WarmCreamBg) themeColors.panelBg else containerColor
    val interactionSource = remember { MutableInteractionSource() }
    val isPressed by interactionSource.collectIsPressedAsState()
    val haptic = LocalHapticFeedback.current

    val pressScale by animateFloatAsState(
        targetValue = if (onClick != null && isPressed) 0.98f else 1f,
        animationSpec = spring(stiffness = Spring.StiffnessMedium),
        label = "panelScale"
    )
    val shape: Shape = RoundedCornerShape(cornerRadius)
    val borderColor = if (resolvedContainer == themeColors.panelBg ||
        resolvedContainer == themeColors.surfaceCard ||
        resolvedContainer == themeColors.surfaceInput
    ) {
        themeColors.subtleBorder
    } else {
        PureWhite.copy(alpha = 0.16f)
    }

    Box(
        modifier = modifier
            .then(if (testTag.isNotEmpty()) Modifier.testTag(testTag) else Modifier)
            .scale(pressScale)
            .then(if (fillHeight) Modifier.fillMaxSize() else Modifier.fillMaxWidth())
            .clip(shape)
            .background(resolvedContainer, shape)
            .border(1.dp, borderColor, shape)
            .then(
                if (onClick != null) {
                    Modifier.clickable(
                        interactionSource = interactionSource,
                        indication = ripple(color = themeColors.primaryText.copy(alpha = 0.12f)),
                        onClick = {
                            if (hapticsEnabled) haptic.performHapticFeedback(HapticFeedbackType.TextHandleMove)
                            onClick()
                        }
                    )
                } else Modifier
            ),
        contentAlignment = if (fillHeight) Alignment.Center else Alignment.TopStart,
        content = content
    )
}

/**
 * Clean flat Picoboom dual-state ON | OFF segmented toggle.
 */
@Composable
fun ArcadeRockerSwitch(
    checked: Boolean,
    onCheckedChange: (Boolean) -> Unit,
    modifier: Modifier = Modifier,
    onLabel: String = "ON",
    offLabel: String = "OFF",
    hapticsEnabled: Boolean = true,
    testTag: String = ""
) {
    val themeColors = PicoboomTheme.colors
    val haptic = LocalHapticFeedback.current
    val shape = RoundedCornerShape(50)

    Row(
        modifier = modifier
            .minimumInteractiveComponentSize()
            .then(if (testTag.isNotEmpty()) Modifier.testTag(testTag) else Modifier)
            .clip(shape)
            .background(themeColors.surfaceInput, shape)
            .border(1.dp, themeColors.subtleBorder, shape)
            .padding(4.dp),
        horizontalArrangement = Arrangement.spacedBy(4.dp),
        verticalAlignment = Alignment.CenterVertically
    ) {
        listOf(true to onLabel, false to offLabel).forEach { (isYes, label) ->
            val active = checked == isYes
            val activeBg = if (isYes) PicoElectricGreen else themeColors.highContrastCtaBg
            val activeText = if (isYes) RichInk else themeColors.highContrastCtaFg
            Box(
                modifier = Modifier
                    .minimumInteractiveComponentSize()
                    .heightIn(min = 42.dp)
                    .clip(RoundedCornerShape(50))
                    .background(if (active) activeBg else Color.Transparent)
                    .semantics { this.selected = active }
                    .clickable(role = Role.RadioButton) {
                        if (hapticsEnabled) haptic.performHapticFeedback(HapticFeedbackType.TextHandleMove)
                        onCheckedChange(isYes)
                    }
                    .padding(horizontal = 14.dp),
                contentAlignment = Alignment.Center
            ) {
                Text(
                    text = label,
                    fontFamily = UiSansFontFamily,
                    fontWeight = FontWeight.Bold,
                    fontSize = 13.sp,
                    color = if (active) activeText else themeColors.mutedCaption
                )
            }
        }
    }
}

/**
 * Sleek Picoboom number stepper: ◀  60s  ▶
 */
@Composable
fun ArcadeNumberStepper(
    valueText: String,
    onDecrement: () -> Unit,
    onIncrement: () -> Unit,
    modifier: Modifier = Modifier,
    canDecrement: Boolean = true,
    canIncrement: Boolean = true,
    badgeColor: Color = PicoboomTheme.colors.panelBg,
    buttonColor: Color = PicoboomTheme.colors.pillMutedBg,
    hapticsEnabled: Boolean = true,
    testTagPrefix: String = "stepper"
) {
    val haptic = LocalHapticFeedback.current
    val themeColors = PicoboomTheme.colors
    val resolvedBadgeBg = if (badgeColor == WarmCreamBg) themeColors.surfaceInput else badgeColor
    val badgeInk = picoboomForegroundOn(resolvedBadgeBg, themeColors.isDark)

    Row(
        modifier = modifier,
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.spacedBy(10.dp)
    ) {
        TriangleStepButton(
            pointLeft = true,
            enabled = canDecrement,
            fillColor = themeColors.pillMutedBg,
            arrowColor = themeColors.primaryText,
            onClick = {
                if (hapticsEnabled) haptic.performHapticFeedback(HapticFeedbackType.TextHandleMove)
                onDecrement()
            },
            testTag = "${testTagPrefix}_dec"
        )
        Surface(
            shape = RoundedCornerShape(14.dp),
            color = resolvedBadgeBg,
            border = BorderStroke(1.dp, themeColors.subtleBorder),
            modifier = Modifier.height(44.dp)
        ) {
            Box(
                contentAlignment = Alignment.Center,
                modifier = Modifier.padding(horizontal = 18.dp)
            ) {
                Text(
                    text = valueText,
                    fontFamily = UiSansFontFamily,
                    fontWeight = FontWeight.ExtraBold,
                    fontSize = 17.sp,
                    color = badgeInk
                )
            }
        }
        TriangleStepButton(
            pointLeft = false,
            enabled = canIncrement,
            fillColor = themeColors.pillMutedBg,
            arrowColor = themeColors.primaryText,
            onClick = {
                if (hapticsEnabled) haptic.performHapticFeedback(HapticFeedbackType.TextHandleMove)
                onIncrement()
            },
            testTag = "${testTagPrefix}_inc"
        )
    }
}

@Composable
private fun TriangleStepButton(
    pointLeft: Boolean,
    enabled: Boolean,
    fillColor: Color,
    arrowColor: Color,
    onClick: () -> Unit,
    testTag: String
) {
    val interactionSource = remember { MutableInteractionSource() }
    val isPressed by interactionSource.collectIsPressedAsState()
    val scale by animateFloatAsState(
        targetValue = if (isPressed && enabled) 0.92f else 1f,
        animationSpec = spring(dampingRatio = Spring.DampingRatioMediumBouncy),
        label = "triScale"
    )

    Box(
        modifier = Modifier
            .size(48.dp)
            .clip(CircleShape)
            .then(if (testTag.isNotEmpty()) Modifier.testTag(testTag) else Modifier)
            .semantics {
                contentDescription = if (pointLeft) "Decrease" else "Increase"
            }
            .clickable(
                interactionSource = interactionSource,
                indication = ripple(color = arrowColor.copy(alpha = 0.16f)),
                enabled = enabled,
                role = Role.Button,
                onClick = onClick
            ),
        contentAlignment = Alignment.Center
    ) {
        Box(
            modifier = Modifier
                .size(44.dp)
                .scale(scale)
                .clip(CircleShape)
                .background(if (enabled) fillColor else fillColor.copy(alpha = 0.45f), CircleShape),
            contentAlignment = Alignment.Center
        ) {
            val arrowPath = remember { Path() }
            Canvas(modifier = Modifier.size(16.dp)) {
                arrowPath.reset()
                if (pointLeft) {
                    arrowPath.moveTo(size.width * 0.20f, size.height * 0.50f)
                    arrowPath.lineTo(size.width * 0.78f, size.height * 0.16f)
                    arrowPath.lineTo(size.width * 0.78f, size.height * 0.84f)
                } else {
                    arrowPath.moveTo(size.width * 0.80f, size.height * 0.50f)
                    arrowPath.lineTo(size.width * 0.22f, size.height * 0.16f)
                    arrowPath.lineTo(size.width * 0.22f, size.height * 0.84f)
                }
                arrowPath.close()
                drawPath(arrowPath, if (enabled) arrowColor else arrowColor.copy(alpha = 0.35f))
            }
        }
    }
}

/**
 * Clean flat Picoboom corner navigation pill.
 */
@Composable
fun ArcadeCornerNavTab(
    text: String,
    iconKind: StickerIconKind,
    containerColor: Color = PicoboomTheme.colors.surfaceCard,
    onClick: () -> Unit,
    modifier: Modifier = Modifier,
    hapticsEnabled: Boolean = true,
    testTag: String = ""
) {
    val haptic = LocalHapticFeedback.current
    val themeColors = PicoboomTheme.colors
    val resolvedBg = if (containerColor == WarmCreamBg) themeColors.surfaceCard else containerColor
    val fgColor = picoboomForegroundOn(resolvedBg, themeColors.isDark)
    val shape = RoundedCornerShape(50)

    Row(
        modifier = modifier
            .minimumInteractiveComponentSize()
            .then(if (testTag.isNotEmpty()) Modifier.testTag(testTag) else Modifier)
            .clip(shape)
            .background(resolvedBg, shape)
            .border(1.dp, themeColors.subtleBorder, shape)
            .clickable {
                if (hapticsEnabled) haptic.performHapticFeedback(HapticFeedbackType.TextHandleMove)
                onClick()
            }
            .padding(horizontal = 14.dp, vertical = 10.dp),
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.spacedBy(8.dp)
    ) {
        StickerIcon(kind = iconKind, size = 18.dp)
        AutoFitPillLabel(
            text = text,
            color = fgColor,
            maxFontSize = 13.sp,
            minFontSize = 11.sp
        )
    }
}

val DECK_BAND_CYCLE = listOf(
    PicoMagenta,
    PicoTangerine,
    PicoGold,
    PicoLime,
    PicoTeal,
    PicoCobalt,
    PicoViolet
)

/**
 * Sleek Picoboom deck card with vibrant accent icon tile, crisp plain bold title,
 * and clean dark/light action pills (Rename, Duplicate, Share, Delete).
 */
@Composable
fun ArcadeDeckBand(
    title: String,
    subtitle: String,
    bandColor: Color,
    leftStickerKind: StickerIconKind = StickerIconKind.DECK_CARDS,
    badgeEmoji: String? = null,
    onOpen: () -> Unit,
    onEdit: () -> Unit,
    onDuplicate: () -> Unit,
    onShareCode: () -> Unit,
    onDelete: () -> Unit,
    hapticsEnabled: Boolean = true,
    modifier: Modifier = Modifier
) {
    val haptic = LocalHapticFeedback.current
    val themeColors = PicoboomTheme.colors

    Surface(
        shape = RoundedCornerShape(22.dp),
        color = themeColors.surfaceCard,
        border = BorderStroke(1.dp, themeColors.subtleBorder),
        modifier = modifier
            .fillMaxWidth()
            .padding(horizontal = 16.dp, vertical = 6.dp)
            .clip(RoundedCornerShape(22.dp))
            .clickable {
                if (hapticsEnabled) haptic.performHapticFeedback(HapticFeedbackType.TextHandleMove)
                onOpen()
            }
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 16.dp, vertical = 14.dp)
        ) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                verticalAlignment = Alignment.CenterVertically
            ) {
                Box(
                    modifier = Modifier
                        .size(48.dp)
                        .clip(RoundedCornerShape(14.dp))
                        .background(bandColor),
                    contentAlignment = Alignment.Center
                ) {
                    if (!badgeEmoji.isNullOrBlank()) {
                        Text(text = badgeEmoji, fontSize = 22.sp)
                    } else {
                        StickerIcon(kind = leftStickerKind, size = 28.dp)
                    }
                }

                Spacer(modifier = Modifier.width(14.dp))

                Column(modifier = Modifier.weight(1f)) {
                    Text(
                        text = title,
                        fontFamily = UiSansFontFamily,
                        fontWeight = FontWeight.Bold,
                        fontSize = 17.sp,
                        color = themeColors.primaryText,
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis
                    )
                    Spacer(modifier = Modifier.height(2.dp))
                    Text(
                        text = subtitle,
                        fontFamily = UiSansFontFamily,
                        fontWeight = FontWeight.Medium,
                        fontSize = 13.sp,
                        color = themeColors.mutedCaption,
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis
                    )
                }
            }

            Spacer(modifier = Modifier.height(12.dp))

            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(8.dp, Alignment.End),
                verticalAlignment = Alignment.CenterVertically
            ) {
                DeckMiniActionChip(
                    icon = Icons.Rounded.Edit,
                    contentDescription = "Rename",
                    tint = themeColors.primaryText,
                    containerColor = themeColors.pillMutedBg,
                    onClick = {
                        if (hapticsEnabled) haptic.performHapticFeedback(HapticFeedbackType.TextHandleMove)
                        onEdit()
                    }
                )
                DeckMiniActionChip(
                    icon = Icons.Rounded.ContentCopy,
                    contentDescription = "Duplicate",
                    tint = themeColors.primaryText,
                    containerColor = themeColors.pillMutedBg,
                    onClick = {
                        if (hapticsEnabled) haptic.performHapticFeedback(HapticFeedbackType.TextHandleMove)
                        onDuplicate()
                    }
                )
                DeckMiniActionChip(
                    icon = Icons.Rounded.Share,
                    contentDescription = "Share Code",
                    tint = themeColors.primaryText,
                    containerColor = themeColors.pillMutedBg,
                    onClick = {
                        if (hapticsEnabled) haptic.performHapticFeedback(HapticFeedbackType.TextHandleMove)
                        onShareCode()
                    }
                )
                DeckMiniActionChip(
                    icon = Icons.Rounded.DeleteOutline,
                    contentDescription = "Delete",
                    tint = PicoMagenta,
                    containerColor = PicoMagenta.copy(alpha = 0.14f),
                    onClick = {
                        if (hapticsEnabled) haptic.performHapticFeedback(HapticFeedbackType.TextHandleMove)
                        onDelete()
                    }
                )
            }
        }
    }
}

@Composable
private fun DeckMiniActionChip(
    icon: androidx.compose.ui.graphics.vector.ImageVector,
    contentDescription: String,
    tint: Color,
    containerColor: Color,
    onClick: () -> Unit
) {
    Box(
        modifier = Modifier
            .size(48.dp)
            .clip(CircleShape)
            .clickable(role = Role.Button, onClick = onClick),
        contentAlignment = Alignment.Center
    ) {
        Box(
            modifier = Modifier
                .size(40.dp)
                .clip(CircleShape)
                .background(containerColor, CircleShape),
            contentAlignment = Alignment.Center
        ) {
            Icon(
                imageVector = icon,
                contentDescription = contentDescription,
                tint = tint,
                modifier = Modifier.size(19.dp)
            )
        }
    }
}

/**
 * Sleek Picoboom player / team tile (>= 48dp touch target).
 */
@Composable
fun ArcadePlayerTile(
    name: String,
    photoDataUrl: String = "",
    subtitle: String? = null,
    selected: Boolean = false,
    accentColor: Color = PicoElectricGreen,
    badgeText: String? = null,
    onClick: () -> Unit,
    trailingAction: (@Composable () -> Unit)? = null,
    hapticsEnabled: Boolean = true,
    modifier: Modifier = Modifier,
    testTag: String = ""
) {
    val themeColors = PicoboomTheme.colors
    val tileBg = if (selected) accentColor else themeColors.surfaceCard
    val nameFg = picoboomForegroundOn(tileBg, themeColors.isDark)
    val subFg = picoboomSubtitleOn(tileBg, themeColors.isDark)

    Surface(
        shape = RoundedCornerShape(18.dp),
        color = tileBg,
        border = BorderStroke(
            width = if (selected) 2.dp else 1.dp,
            color = if (selected) PureWhite.copy(alpha = 0.35f) else themeColors.subtleBorder
        ),
        modifier = modifier
            .fillMaxWidth()
            .minimumInteractiveComponentSize()
            .then(if (testTag.isNotEmpty()) Modifier.testTag(testTag) else Modifier)
            .clip(RoundedCornerShape(18.dp))
            .semantics(mergeDescendants = true) { this.selected = selected }
            .clickable(role = Role.Button) { onClick() }
    ) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 14.dp, vertical = 12.dp),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.SpaceBetween
        ) {
            Row(
                verticalAlignment = Alignment.CenterVertically,
                modifier = Modifier.weight(1f)
            ) {
                PlayerAvatar(name = name, photoDataUrl = photoDataUrl, size = 42.dp)
                Spacer(modifier = Modifier.width(12.dp))
                Column(modifier = Modifier.weight(1f)) {
                    Text(
                        text = name,
                        fontFamily = UiSansFontFamily,
                        fontWeight = FontWeight.Bold,
                        fontSize = 16.sp,
                        color = nameFg,
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis
                    )
                    if (!subtitle.isNullOrBlank()) {
                        Text(
                            text = subtitle,
                            fontFamily = UiSansFontFamily,
                            fontWeight = FontWeight.Medium,
                            fontSize = 12.sp,
                            color = subFg,
                            maxLines = 1,
                            overflow = TextOverflow.Ellipsis
                        )
                    }
                }
            }
            if (!badgeText.isNullOrBlank()) {
                Surface(
                    shape = RoundedCornerShape(50),
                    color = if (selected) PureBlack.copy(alpha = 0.72f) else themeColors.pillMutedBg
                ) {
                    AutoFitPillLabel(
                        text = badgeText,
                        color = if (selected) PureWhite else themeColors.primaryText,
                        maxFontSize = 11.sp,
                        minFontSize = 11.sp,
                        modifier = Modifier.padding(horizontal = 10.dp, vertical = 5.dp)
                    )
                }
            }
            if (trailingAction != null) {
                Spacer(modifier = Modifier.width(6.dp))
                trailingAction()
            }
        }
    }
}

@Composable
fun arcadeFieldColors(focusedBorderColor: Color = PicoCobalt) = OutlinedTextFieldDefaults.colors(
    focusedTextColor = PicoboomTheme.colors.primaryText,
    unfocusedTextColor = PicoboomTheme.colors.primaryText,
    focusedContainerColor = PicoboomTheme.colors.surfaceInput,
    unfocusedContainerColor = PicoboomTheme.colors.surfaceInput,
    focusedBorderColor = focusedBorderColor,
    unfocusedBorderColor = PicoboomTheme.colors.subtleBorder,
    focusedLabelColor = PicoboomTheme.colors.primaryText,
    unfocusedLabelColor = PicoboomTheme.colors.mutedCaption,
    cursorColor = focusedBorderColor
)
