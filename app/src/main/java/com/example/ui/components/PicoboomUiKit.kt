package com.example.ui.components

import androidx.compose.animation.animateColorAsState
import androidx.compose.animation.core.Spring
import androidx.compose.animation.core.animateDpAsState
import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.animation.core.spring
import androidx.compose.animation.core.tween
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.interaction.MutableInteractionSource
import androidx.compose.foundation.interaction.collectIsPressedAsState
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.BoxScope
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ColumnScope
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.imePadding
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.offset
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.statusBarsPadding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.BasicTextField
import androidx.compose.foundation.text.KeyboardActions
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.rounded.ArrowBack
import androidx.compose.material.icons.automirrored.rounded.KeyboardArrowRight
import androidx.compose.material.icons.rounded.Add
import androidx.compose.material.icons.rounded.Check
import androidx.compose.material.icons.rounded.Close
import androidx.compose.material.icons.rounded.Remove
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.material3.minimumInteractiveComponentSize
import androidx.compose.material3.ripple
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.scale
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.SolidColor
import androidx.compose.ui.graphics.StrokeJoin
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.hapticfeedback.HapticFeedbackType
import androidx.compose.ui.platform.LocalDensity
import androidx.compose.ui.platform.LocalHapticFeedback
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.semantics.clearAndSetSemantics
import androidx.compose.ui.semantics.heading
import androidx.compose.ui.semantics.selected
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.semantics.stateDescription
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.font.FontFamily
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.TextUnit
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.compose.ui.window.Dialog
import androidx.compose.ui.window.DialogProperties
import com.example.ui.theme.DarkElevatedPanel
import com.example.ui.theme.DarkPillMuted
import com.example.ui.theme.DarkQuitPillBg
import com.example.ui.theme.JetInk
import com.example.ui.theme.PicoCobalt
import com.example.ui.theme.PicoCrimsonSplash
import com.example.ui.theme.PicoDisplayFontFamily
import com.example.ui.theme.PicoElectricGreen
import com.example.ui.theme.PicoGold
import com.example.ui.theme.PicoboomTheme
import com.example.ui.theme.PureBlack
import com.example.ui.theme.PureWhite
import com.example.ui.theme.RichInk
import com.example.ui.theme.UiSansFontFamily
import com.example.ui.theme.picoboomForegroundOn

/**
 * Heavy blocky Bungee display lettering (used strictly for Picoboom-style brand marks,
 * modal impact headers like "QUIT GAME?" / "USE YOUR CAMERA?", and big digital timers "00:29").
 */
@Composable
fun PicoboomDisplayText(
    text: String,
    modifier: Modifier = Modifier,
    fontSize: TextUnit = 30.sp,
    fillColor: Color = PicoboomTheme.colors.primaryText,
    outlineColor: Color = JetInk,
    strokeDp: Dp = 0.dp,
    shadowOffsetDp: Dp = 0.dp,
    textAlign: TextAlign = TextAlign.Center,
    maxLines: Int = 2,
    fontFamily: FontFamily = PicoDisplayFontFamily,
    letterSpacing: TextUnit = (-0.4).sp
) {
    val density = LocalDensity.current
    if (strokeDp <= 0.dp) {
        Text(
            text = text,
            fontFamily = fontFamily,
            fontWeight = FontWeight.Normal,
            fontSize = fontSize,
            lineHeight = (fontSize.value * 1.06f).sp,
            letterSpacing = letterSpacing,
            color = fillColor,
            textAlign = textAlign,
            maxLines = maxLines,
            overflow = TextOverflow.Ellipsis,
            modifier = modifier
        )
    } else {
        val strokePx = with(density) { strokeDp.toPx() }
        Box(modifier = modifier, contentAlignment = Alignment.Center) {
            if (shadowOffsetDp > 0.dp) {
                Text(
                    text = text,
                    fontFamily = fontFamily,
                    fontWeight = FontWeight.Normal,
                    fontSize = fontSize,
                    lineHeight = (fontSize.value * 1.06f).sp,
                    letterSpacing = letterSpacing,
                    color = outlineColor,
                    textAlign = textAlign,
                    maxLines = maxLines,
                    style = TextStyle(drawStyle = Stroke(width = strokePx, join = StrokeJoin.Round)),
                    modifier = Modifier
                        .offset(y = shadowOffsetDp)
                        .clearAndSetSemantics {}
                )
            }
            Text(
                text = text,
                fontFamily = fontFamily,
                fontWeight = FontWeight.Normal,
                fontSize = fontSize,
                lineHeight = (fontSize.value * 1.06f).sp,
                letterSpacing = letterSpacing,
                color = outlineColor,
                textAlign = textAlign,
                maxLines = maxLines,
                style = TextStyle(drawStyle = Stroke(width = strokePx, join = StrokeJoin.Round)),
                modifier = Modifier.clearAndSetSemantics {}
            )
            Text(
                text = text,
                fontFamily = fontFamily,
                fontWeight = FontWeight.Normal,
                fontSize = fontSize,
                lineHeight = (fontSize.value * 1.06f).sp,
                letterSpacing = letterSpacing,
                color = fillColor,
                textAlign = textAlign,
                maxLines = maxLines
            )
        }
    }
}

/**
 * Responsive single-line label that fluidly scales down to prevent ellipsis truncation
 * on any pill, chip, tab, or button across all screen widths.
 */
@Composable
fun AutoFitPillLabel(
    text: String,
    color: Color,
    maxFontSize: TextUnit,
    modifier: Modifier = Modifier,
    minFontSize: TextUnit = 10.sp,
    fontFamily: FontFamily = UiSansFontFamily,
    fontWeight: FontWeight = FontWeight.Bold,
    textAlign: TextAlign = TextAlign.Center,
    style: TextStyle = TextStyle.Default
) {
    var fittedSize by remember(text, maxFontSize) { mutableStateOf(maxFontSize) }
    Text(
        text = text,
        fontFamily = fontFamily,
        fontWeight = fontWeight,
        fontSize = fittedSize,
        letterSpacing = (-0.2).sp,
        color = color,
        textAlign = textAlign,
        maxLines = 1,
        softWrap = false,
        overflow = TextOverflow.Clip,
        style = style,
        onTextLayout = { result ->
            if (result.didOverflowWidth && fittedSize.value > minFontSize.value) {
                fittedSize = (fittedSize.value * 0.90f).coerceAtLeast(minFontSize.value).sp
            }
        },
        modifier = modifier
    )
}

/**
 * Authentic flat, modern Picoboom pill button:
 * Pure White (#FFFFFF), Electric Green (#00D647), Dark Charcoal (#242428), or clean Outlined pill.
 * Zero bulky 3dp borders, zero cartoon 3D bottom lips, zero white glossy top strips.
 */
@Composable
fun PicoboomSolidPillButton(
    text: String,
    onClick: () -> Unit,
    modifier: Modifier = Modifier,
    containerColor: Color = PicoboomTheme.colors.highContrastCtaBg,
    contentColor: Color = PicoboomTheme.colors.highContrastCtaFg,
    borderColor: Color? = null,
    leadingIcon: StickerIconKind? = null,
    enabled: Boolean = true,
    height: Dp = 56.dp,
    fontSize: TextUnit = 17.sp,
    fontWeight: FontWeight = FontWeight.Bold,
    hapticsEnabled: Boolean = true,
    testTag: String = ""
) {
    val themeColors = PicoboomTheme.colors
    val audio = com.example.audio.LocalPartyAudio.current
    val haptic = LocalHapticFeedback.current
    val interactionSource = remember { MutableInteractionSource() }
    val isPressed by interactionSource.collectIsPressedAsState()
    val scale by animateFloatAsState(
        targetValue = if (isPressed && enabled) 0.97f else 1f,
        animationSpec = spring(dampingRatio = Spring.DampingRatioMediumBouncy),
        label = "solidPillScale"
    )
    val actualBg = if (enabled) containerColor else themeColors.pillMutedBg
    val actualFg = if (enabled) {
        if (containerColor == Color.Transparent) contentColor
        else picoboomForegroundOn(actualBg, themeColors.isDark)
    } else {
        themeColors.mutedCaption.copy(alpha = 0.72f)
    }
    val shape = RoundedCornerShape(50)

    Box(
        modifier = modifier
            .minimumInteractiveComponentSize()
            .then(if (testTag.isNotEmpty()) Modifier.testTag(testTag) else Modifier)
            .scale(scale)
            .heightIn(min = height)
            .clip(shape)
            .background(actualBg, shape)
            .then(
                if (borderColor != null && enabled) {
                    Modifier.border(1.5.dp, borderColor, shape)
                } else Modifier
            )
            .clickable(
                interactionSource = interactionSource,
                indication = ripple(color = actualFg.copy(alpha = 0.16f)),
                enabled = enabled,
                role = Role.Button,
                onClick = {
                    if (hapticsEnabled) haptic.performHapticFeedback(HapticFeedbackType.TextHandleMove)
                    audio.playSfx(com.example.audio.SfxKind.UI_TAP)
                    onClick()
                }
            )
            .padding(horizontal = 18.dp),
        contentAlignment = Alignment.Center
    ) {
        Row(
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.Center
        ) {
            if (leadingIcon != null) {
                StickerIcon(
                    kind = leadingIcon,
                    size = 18.dp,
                    primaryColor = if (leadingIcon == StickerIconKind.PLAY_TRIANGLE ||
                        leadingIcon == StickerIconKind.HELP_QUESTION
                    ) actualFg else null
                )
                Spacer(modifier = Modifier.width(7.dp))
            }
            AutoFitPillLabel(
                text = text,
                color = actualFg,
                maxFontSize = fontSize,
                minFontSize = 11.sp,
                fontFamily = UiSansFontFamily,
                fontWeight = fontWeight
            )
        }
    }
}

/**
 * Clean bare Picoboom back arrow (48dp touch target, zero white circle box).
 */
@Composable
fun PicoboomBackButton(
    onClick: () -> Unit,
    modifier: Modifier = Modifier,
    tint: Color = PicoboomTheme.colors.primaryText,
    contentDescription: String = "Back",
    hapticsEnabled: Boolean = true,
    testTag: String = "back_button"
) {
    val haptic = LocalHapticFeedback.current
    val audio = com.example.audio.LocalPartyAudio.current
    Box(
        modifier = modifier
            .minimumInteractiveComponentSize()
            .size(48.dp)
            .clip(CircleShape)
            .then(if (testTag.isNotEmpty()) Modifier.testTag(testTag) else Modifier)
            .clickable(
                role = Role.Button,
                onClick = {
                    if (hapticsEnabled) haptic.performHapticFeedback(HapticFeedbackType.TextHandleMove)
                    audio.playSfx(com.example.audio.SfxKind.UI_TAP)
                    onClick()
                }
            ),
        contentAlignment = Alignment.Center
    ) {
        Icon(
            imageVector = Icons.AutoMirrored.Rounded.ArrowBack,
            contentDescription = contentDescription,
            tint = tint,
            modifier = Modifier.size(28.dp)
        )
    }
}

/**
 * Authentic Picoboom Split Action Modal ("USE YOUR CAMERA?" style):
 * Top ~36% vibrant chromatic banner (#FF004C default) + clean centered comic icon;
 * Bottom sleek #141416 dark / #FFFFFF light card with blocky uppercase title,
 * plain muted-grey body, wide Pure White primary pill CTA, and subtle text dismiss button.
 */
@Composable
fun PicoboomActionModal(
    title: String,
    onDismiss: () -> Unit,
    primaryLabel: String,
    onPrimaryClick: () -> Unit,
    modifier: Modifier = Modifier,
    subtitle: String? = null,
    headerColor: Color = PicoCrimsonSplash,
    iconKind: StickerIconKind = StickerIconKind.STAR_FAVORITE,
    primaryEnabled: Boolean = true,
    primaryButtonColor: Color? = null,
    primaryButtonContentColor: Color? = null,
    dismissLabel: String? = "Not now",
    hapticsEnabled: Boolean = true,
    primaryTestTag: String = "modal_primary_button",
    dismissTestTag: String = "modal_dismiss_button",
    bodyContent: (@Composable ColumnScope.() -> Unit)? = null
) {
    val themeColors = PicoboomTheme.colors
    val resolvedPrimaryBg = primaryButtonColor ?: themeColors.highContrastCtaBg
    val resolvedPrimaryFg = primaryButtonContentColor ?: themeColors.highContrastCtaFg

    Dialog(
        onDismissRequest = onDismiss,
        properties = DialogProperties(usePlatformDefaultWidth = false)
    ) {
        Box(
            modifier = Modifier
                .fillMaxSize()
                .background(PureBlack.copy(alpha = 0.74f))
                .clickable(
                    interactionSource = remember { MutableInteractionSource() },
                    indication = null,
                    onClick = onDismiss
                )
                .padding(horizontal = 24.dp, vertical = 20.dp),
            contentAlignment = Alignment.Center
        ) {
            Surface(
                shape = RoundedCornerShape(28.dp),
                color = themeColors.surfaceCard,
                border = BorderStroke(1.dp, themeColors.subtleBorder),
                shadowElevation = 20.dp,
                modifier = modifier
                    .fillMaxWidth()
                    .widthIn(max = 400.dp)
                    .clickable(
                        interactionSource = remember { MutableInteractionSource() },
                        indication = null,
                        onClick = {}
                    )
            ) {
                Column(
                    modifier = Modifier
                        .fillMaxWidth()
                        .verticalScroll(rememberScrollState()),
                    horizontalAlignment = Alignment.CenterHorizontally
                ) {
                    // Top Vibrant Chromatic Banner
                    Box(
                        modifier = Modifier
                            .fillMaxWidth()
                            .height(126.dp)
                            .background(headerColor),
                        contentAlignment = Alignment.Center
                    ) {
                        StickerIcon(
                            kind = iconKind,
                            size = 56.dp,
                            stickerHalo = true
                        )
                    }

                    // Bottom Sleek Action Body
                    Column(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(start = 24.dp, end = 24.dp, top = 26.dp, bottom = 24.dp),
                        horizontalAlignment = Alignment.CenterHorizontally
                    ) {
                        PicoboomDisplayText(
                            text = title.uppercase(),
                            fontSize = 24.sp,
                            fillColor = themeColors.primaryText,
                            textAlign = TextAlign.Center
                        )
                        if (!subtitle.isNullOrBlank()) {
                            Spacer(modifier = Modifier.height(10.dp))
                            Text(
                                text = subtitle,
                                fontFamily = UiSansFontFamily,
                                fontWeight = FontWeight.Normal,
                                fontSize = 14.sp,
                                lineHeight = 20.sp,
                                color = themeColors.secondaryText,
                                textAlign = TextAlign.Center
                            )
                        }
                        if (bodyContent != null) {
                            Spacer(modifier = Modifier.height(18.dp))
                            Column(
                                modifier = Modifier.fillMaxWidth(),
                                verticalArrangement = Arrangement.spacedBy(10.dp),
                                content = bodyContent
                            )
                        }
                        Spacer(modifier = Modifier.height(24.dp))
                        PicoboomSolidPillButton(
                            text = primaryLabel,
                            onClick = onPrimaryClick,
                            containerColor = resolvedPrimaryBg,
                            contentColor = resolvedPrimaryFg,
                            enabled = primaryEnabled,
                            height = 54.dp,
                            hapticsEnabled = hapticsEnabled,
                            modifier = Modifier.fillMaxWidth(),
                            testTag = primaryTestTag
                        )
                        if (!dismissLabel.isNullOrBlank()) {
                            Spacer(modifier = Modifier.height(6.dp))
                            TextButton(
                                onClick = onDismiss,
                                modifier = Modifier
                                    .minimumInteractiveComponentSize()
                                    .testTag(dismissTestTag)
                            ) {
                                Text(
                                    text = dismissLabel,
                                    fontFamily = UiSansFontFamily,
                                    fontWeight = FontWeight.Normal,
                                    fontSize = 14.sp,
                                    color = themeColors.mutedCaption
                                )
                            }
                        }
                    }
                }
            }
        }
    }
}

/**
 * Exact Picoboom "QUIT GAME?" minimalist rounded-top bottom confirmation sheet:
 * Pitch-black (#000000) / crisp white sheet with generous negative space, no drag handle or subtitle clutter,
 * blocky uppercase "QUIT GAME?" title, plush charcoal "Quit" pill, and Pure White "Keep Playing" pill.
 */
@Composable
fun PicoboomQuitSheet(
    onKeepPlaying: () -> Unit,
    onQuit: () -> Unit,
    title: String = "QUIT GAME?",
    @Suppress("UNUSED_PARAMETER") subtitle: String? = null,
    quitLabel: String = "Quit",
    keepPlayingLabel: String = "Keep Playing",
    hapticsEnabled: Boolean = true
) {
    val themeColors = PicoboomTheme.colors
    val sheetBg = if (themeColors.isDark) PureBlack else PureWhite
    val quitBg = if (themeColors.isDark) DarkQuitPillBg else themeColors.pillMutedBg

    Dialog(
        onDismissRequest = onKeepPlaying,
        properties = DialogProperties(
            usePlatformDefaultWidth = false,
            decorFitsSystemWindows = false
        )
    ) {
        Box(
            modifier = Modifier
                .fillMaxSize()
                .background(PureBlack.copy(alpha = 0.68f))
                .clickable(
                    interactionSource = remember { MutableInteractionSource() },
                    indication = null,
                    onClick = onKeepPlaying
                ),
            contentAlignment = Alignment.BottomCenter
        ) {
            Surface(
                shape = RoundedCornerShape(topStart = 38.dp, topEnd = 38.dp),
                color = sheetBg,
                border = if (themeColors.isDark) null else BorderStroke(1.dp, themeColors.subtleBorder),
                modifier = Modifier
                    .fillMaxWidth()
                    .widthIn(max = 560.dp)
                    .clickable(
                        interactionSource = remember { MutableInteractionSource() },
                        indication = null,
                        onClick = {}
                    )
            ) {
                Column(
                    modifier = Modifier
                        .fillMaxWidth()
                        .navigationBarsPadding()
                        .padding(start = 28.dp, end = 28.dp, top = 52.dp, bottom = 38.dp),
                    horizontalAlignment = Alignment.CenterHorizontally
                ) {
                    PicoboomDisplayText(
                        text = title.uppercase(),
                        fontSize = 34.sp,
                        fillColor = themeColors.primaryText,
                        textAlign = TextAlign.Center,
                        letterSpacing = (-0.2).sp
                    )
                    Spacer(modifier = Modifier.height(52.dp))
                    PicoboomSolidPillButton(
                        text = quitLabel,
                        onClick = onQuit,
                        containerColor = quitBg,
                        contentColor = themeColors.primaryText,
                        height = 66.dp,
                        fontSize = 19.sp,
                        fontWeight = FontWeight.SemiBold,
                        hapticsEnabled = hapticsEnabled,
                        modifier = Modifier.fillMaxWidth(),
                        testTag = "quit_sheet_confirm_button"
                    )
                    Spacer(modifier = Modifier.height(16.dp))
                    PicoboomSolidPillButton(
                        text = keepPlayingLabel,
                        onClick = onKeepPlaying,
                        containerColor = themeColors.highContrastCtaBg,
                        contentColor = themeColors.highContrastCtaFg,
                        height = 66.dp,
                        fontSize = 19.sp,
                        fontWeight = FontWeight.SemiBold,
                        hapticsEnabled = hapticsEnabled,
                        modifier = Modifier.fillMaxWidth(),
                        testTag = "quit_sheet_keep_playing_button"
                    )
                }
            }
        }
    }
}

/**
 * Sleek Picoboom parameter stepper capsule: [StickerIcon] Label    (−) 0:30 (+)
 */
@Composable
fun PicoboomParameterStepper(
    label: String,
    valueText: String,
    onDecrement: () -> Unit,
    onIncrement: () -> Unit,
    modifier: Modifier = Modifier,
    subtitle: String? = null,
    iconKind: StickerIconKind = StickerIconKind.TIMER_CLOCK,
    canDecrement: Boolean = true,
    canIncrement: Boolean = true,
    hapticsEnabled: Boolean = true,
    testTagPrefix: String = "param_stepper"
) {
    val themeColors = PicoboomTheme.colors
    val haptic = LocalHapticFeedback.current

    Surface(
        shape = RoundedCornerShape(20.dp),
        color = themeColors.surfaceCard,
        border = BorderStroke(1.dp, themeColors.subtleBorder),
        modifier = modifier.fillMaxWidth()
    ) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 16.dp, vertical = 14.dp),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.SpaceBetween
        ) {
            Row(
                verticalAlignment = Alignment.CenterVertically,
                modifier = Modifier.weight(1f)
            ) {
                StickerIcon(
                    kind = iconKind,
                    size = 32.dp,
                    stickerHalo = false
                )
                Spacer(modifier = Modifier.width(12.dp))
                Column {
                    Text(
                        text = label,
                        fontFamily = UiSansFontFamily,
                        fontWeight = FontWeight.Bold,
                        fontSize = 15.sp,
                        letterSpacing = (-0.15).sp,
                        color = themeColors.primaryText,
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis
                    )
                    if (!subtitle.isNullOrBlank()) {
                        Text(
                            text = subtitle,
                            fontFamily = UiSansFontFamily,
                            fontWeight = FontWeight.Normal,
                            fontSize = 12.sp,
                            color = themeColors.mutedCaption,
                            maxLines = 1,
                            overflow = TextOverflow.Ellipsis
                        )
                    }
                }
            }

            Row(
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                StepperCircleButton(
                    isIncrement = false,
                    enabled = canDecrement,
                    parameterLabel = label,
                    onClick = {
                        if (hapticsEnabled) haptic.performHapticFeedback(HapticFeedbackType.TextHandleMove)
                        onDecrement()
                    },
                    testTag = "${testTagPrefix}_dec"
                )
                Text(
                    text = valueText,
                    fontFamily = UiSansFontFamily,
                    fontWeight = FontWeight.ExtraBold,
                    fontSize = 16.sp,
                    color = themeColors.primaryText,
                    textAlign = TextAlign.Center,
                    modifier = Modifier.widthIn(min = 48.dp)
                )
                StepperCircleButton(
                    isIncrement = true,
                    enabled = canIncrement,
                    parameterLabel = label,
                    onClick = {
                        if (hapticsEnabled) haptic.performHapticFeedback(HapticFeedbackType.TextHandleMove)
                        onIncrement()
                    },
                    testTag = "${testTagPrefix}_inc"
                )
            }
        }
    }
}

@Composable
private fun StepperCircleButton(
    isIncrement: Boolean,
    enabled: Boolean,
    parameterLabel: String,
    onClick: () -> Unit,
    testTag: String
) {
    val themeColors = PicoboomTheme.colors
    Box(
        modifier = Modifier
            .size(48.dp)
            .clip(CircleShape)
            .testTag(testTag)
            .clickable(enabled = enabled, role = Role.Button, onClick = onClick),
        contentAlignment = Alignment.Center
    ) {
        Box(
            modifier = Modifier
                .size(36.dp)
                .clip(CircleShape)
                .background(
                    if (enabled) themeColors.pillMutedBg else themeColors.pillMutedBg.copy(alpha = 0.45f)
                ),
            contentAlignment = Alignment.Center
        ) {
            Icon(
                imageVector = if (isIncrement) Icons.Rounded.Add else Icons.Rounded.Remove,
                contentDescription = if (isIncrement) "Increase $parameterLabel" else "Decrease $parameterLabel",
                tint = if (enabled) themeColors.primaryText else themeColors.mutedCaption.copy(alpha = 0.5f),
                modifier = Modifier.size(18.dp)
            )
        }
    }
}

/**
 * Sleek Picoboom Selection List Row:
 * Flat dark/light card; selected state gets crisp 2dp white/ink border + filled check circle.
 */
@Composable
fun PicoboomSelectionRow(
    title: String,
    selected: Boolean,
    onClick: () -> Unit,
    modifier: Modifier = Modifier,
    subtitle: String? = null,
    badgeText: String? = null,
    leadingContent: (@Composable () -> Unit)? = null,
    trailingExtra: (@Composable () -> Unit)? = null,
    hapticsEnabled: Boolean = true,
    testTag: String = ""
) {
    val themeColors = PicoboomTheme.colors
    val haptic = LocalHapticFeedback.current
    val borderStroke = if (selected) {
        BorderStroke(2.dp, themeColors.primaryText)
    } else {
        BorderStroke(1.dp, themeColors.subtleBorder)
    }

    Surface(
        shape = RoundedCornerShape(20.dp),
        color = themeColors.surfaceCard,
        border = borderStroke,
        modifier = modifier
            .fillMaxWidth()
            .minimumInteractiveComponentSize()
            .then(if (testTag.isNotEmpty()) Modifier.testTag(testTag) else Modifier)
            .clip(RoundedCornerShape(20.dp))
            .semantics(mergeDescendants = true) { this.selected = selected }
            .clickable(role = Role.Checkbox) {
                if (hapticsEnabled) haptic.performHapticFeedback(HapticFeedbackType.TextHandleMove)
                onClick()
            }
    ) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 16.dp, vertical = 14.dp),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.SpaceBetween
        ) {
            Row(
                verticalAlignment = Alignment.CenterVertically,
                modifier = Modifier.weight(1f)
            ) {
                if (leadingContent != null) {
                    leadingContent()
                    Spacer(modifier = Modifier.width(14.dp))
                }
                Column(modifier = Modifier.weight(1f)) {
                    Row(
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(8.dp)
                    ) {
                        Text(
                            text = title,
                            fontFamily = UiSansFontFamily,
                            fontWeight = FontWeight.Bold,
                            fontSize = 16.sp,
                            letterSpacing = (-0.15).sp,
                            color = themeColors.primaryText,
                            maxLines = 1,
                            overflow = TextOverflow.Ellipsis
                        )
                        if (!badgeText.isNullOrBlank()) {
                            Surface(
                                shape = RoundedCornerShape(50),
                                color = if (selected) PicoElectricGreen else themeColors.pillMutedBg
                            ) {
                                Text(
                                    text = badgeText,
                                    fontFamily = UiSansFontFamily,
                                    fontWeight = FontWeight.Bold,
                                    fontSize = 11.sp,
                                    color = if (selected) RichInk else themeColors.secondaryText,
                                    modifier = Modifier.padding(horizontal = 8.dp, vertical = 2.dp)
                                )
                            }
                        }
                    }
                    if (!subtitle.isNullOrBlank()) {
                        Spacer(modifier = Modifier.height(2.dp))
                        Text(
                            text = subtitle,
                            fontFamily = UiSansFontFamily,
                            fontWeight = FontWeight.Normal,
                            fontSize = 13.sp,
                            color = themeColors.mutedCaption,
                            maxLines = 1,
                            overflow = TextOverflow.Ellipsis
                        )
                    }
                }
            }

            if (trailingExtra != null) {
                Spacer(modifier = Modifier.width(8.dp))
                trailingExtra()
            }

            Spacer(modifier = Modifier.width(12.dp))
            Box(
                modifier = Modifier
                    .size(26.dp)
                    .clip(CircleShape)
                    .background(if (selected) themeColors.highContrastCtaBg else Color.Transparent)
                    .border(
                        width = 1.8.dp,
                        color = if (selected) themeColors.highContrastCtaBg else themeColors.mutedCaption.copy(alpha = 0.6f),
                        shape = CircleShape
                    ),
                contentAlignment = Alignment.Center
            ) {
                if (selected) {
                    Icon(
                        imageVector = Icons.Rounded.Check,
                        contentDescription = null,
                        tint = themeColors.highContrastCtaFg,
                        modifier = Modifier.size(16.dp)
                    )
                }
            }
        }
    }
}

/**
 * Grouped Picoboom Settings Card:
 * Sleek flat #141416 (dark) / #FFFFFF (light) container with 1dp hairline border and
 * clean sentence-case muted grey section title ("Preferences", "Data & Backup").
 */
@Composable
fun PicoboomSettingsCard(
    sectionTitle: String,
    modifier: Modifier = Modifier,
    content: @Composable ColumnScope.() -> Unit
) {
    val themeColors = PicoboomTheme.colors
    Surface(
        shape = RoundedCornerShape(22.dp),
        color = themeColors.surfaceCard,
        border = BorderStroke(1.dp, themeColors.subtleBorder),
        modifier = modifier.fillMaxWidth()
    ) {
        Column(modifier = Modifier.fillMaxWidth()) {
            Text(
                text = sectionTitle,
                fontFamily = UiSansFontFamily,
                fontWeight = FontWeight.Normal,
                fontSize = 13.sp,
                color = themeColors.mutedCaption,
                modifier = Modifier
                    .padding(start = 20.dp, end = 20.dp, top = 16.dp, bottom = 6.dp)
                    .semantics { heading() }
            )
            content()
            Spacer(modifier = Modifier.height(6.dp))
        }
    }
}

@Composable
fun PicoboomSettingsDivider() {
    HorizontalDivider(
        color = PicoboomTheme.colors.divider,
        thickness = 1.dp,
        modifier = Modifier.padding(horizontal = 20.dp)
    )
}

@Composable
fun PicoboomSettingsRow(
    title: String,
    iconKind: StickerIconKind,
    modifier: Modifier = Modifier,
    subtitle: String? = null,
    iconTint: Color? = null,
    onClick: (() -> Unit)? = null,
    trailing: @Composable () -> Unit = {
        Icon(
            imageVector = Icons.AutoMirrored.Rounded.KeyboardArrowRight,
            contentDescription = null,
            tint = PicoboomTheme.colors.mutedCaption,
            modifier = Modifier.size(22.dp)
        )
    },
    hapticsEnabled: Boolean = true,
    testTag: String = ""
) {
    val themeColors = PicoboomTheme.colors
    val haptic = LocalHapticFeedback.current
    Row(
        modifier = modifier
            .fillMaxWidth()
            .minimumInteractiveComponentSize()
            .then(if (testTag.isNotEmpty()) Modifier.testTag(testTag) else Modifier)
            .then(
                if (onClick != null) {
                    Modifier.clickable {
                        if (hapticsEnabled) haptic.performHapticFeedback(HapticFeedbackType.TextHandleMove)
                        onClick()
                    }
                } else Modifier
            )
            .padding(horizontal = 20.dp, vertical = 14.dp),
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.SpaceBetween
    ) {
        Row(
            verticalAlignment = Alignment.CenterVertically,
            modifier = Modifier.weight(1f)
        ) {
            StickerIcon(
                kind = iconKind,
                size = 34.dp,
                primaryColor = iconTint,
                stickerHalo = false
            )
            Spacer(modifier = Modifier.width(14.dp))
            Column(modifier = Modifier.weight(1f)) {
                Text(
                    text = title,
                    fontFamily = UiSansFontFamily,
                    fontWeight = FontWeight.Bold,
                    fontSize = 16.sp,
                    letterSpacing = (-0.15).sp,
                    color = themeColors.primaryText,
                    maxLines = 2,
                    overflow = TextOverflow.Ellipsis
                )
                if (!subtitle.isNullOrBlank()) {
                    Spacer(modifier = Modifier.height(2.dp))
                    Text(
                        text = subtitle,
                        fontFamily = UiSansFontFamily,
                        fontWeight = FontWeight.Normal,
                        fontSize = 13.sp,
                        lineHeight = 18.sp,
                        color = themeColors.mutedCaption,
                        maxLines = 2,
                        overflow = TextOverflow.Ellipsis
                    )
                }
            }
        }
        Spacer(modifier = Modifier.width(12.dp))
        trailing()
    }
}

/**
 * Sleek borderless Picoboom pill toggle switch (#00D647 ON / #323238 OFF with clean white thumb).
 */
@Composable
fun PicoboomToggleSwitch(
    checked: Boolean,
    onCheckedChange: (Boolean) -> Unit,
    modifier: Modifier = Modifier,
    hapticsEnabled: Boolean = true,
    testTag: String = ""
) {
    val haptic = LocalHapticFeedback.current
    val themeColors = PicoboomTheme.colors
    val offTrack = if (themeColors.isDark) Color(0xFF34343B) else Color(0xFFD2D2DC)
    val trackColor by animateColorAsState(
        targetValue = if (checked) PicoElectricGreen else offTrack,
        animationSpec = tween(180),
        label = "picoSwitchTrack"
    )
    val thumbOffset by animateDpAsState(
        targetValue = if (checked) 20.dp else 0.dp,
        animationSpec = spring(dampingRatio = Spring.DampingRatioMediumBouncy),
        label = "picoSwitchThumb"
    )

    Box(
        modifier = modifier
            .minimumInteractiveComponentSize()
            .then(if (testTag.isNotEmpty()) Modifier.testTag(testTag) else Modifier)
            .semantics { stateDescription = if (checked) "On" else "Off" }
            .clickable(
                interactionSource = remember { MutableInteractionSource() },
                indication = null,
                role = Role.Switch,
                onClick = {
                    if (hapticsEnabled) haptic.performHapticFeedback(HapticFeedbackType.TextHandleMove)
                    onCheckedChange(!checked)
                }
            ),
        contentAlignment = Alignment.Center
    ) {
        Box(
            modifier = Modifier
                .width(52.dp)
                .height(32.dp)
                .clip(RoundedCornerShape(50))
                .background(trackColor)
                .padding(3.dp),
            contentAlignment = Alignment.CenterStart
        ) {
            Box(
                modifier = Modifier
                    .offset(x = thumbOffset)
                    .size(26.dp)
                    .clip(CircleShape)
                    .background(PureWhite)
            )
        }
    }
}

/**
 * Exact Picoboom "Who's playing?" inline text input row:
 * Flat #1E1E22 dark / #ECECF2 light capsule (zero 3D lip, zero heavy border) with subtle circle ✕ clear button.
 */
@Composable
fun PicoboomInputFieldRow(
    value: String,
    onValueChange: (String) -> Unit,
    placeholder: String,
    modifier: Modifier = Modifier,
    leading: (@Composable () -> Unit)? = null,
    onClearOrRemove: (() -> Unit)? = null,
    keyboardOptions: KeyboardOptions = KeyboardOptions.Default,
    keyboardActions: KeyboardActions = KeyboardActions.Default,
    singleLine: Boolean = true,
    testTag: String = ""
) {
    val themeColors = PicoboomTheme.colors
    val clearCircleBg = if (themeColors.isDark) Color(0xFF4A4A52) else Color(0xFFCBCBD6)
    val clearIconTint = if (themeColors.isDark) PureWhite else RichInk

    Surface(
        shape = RoundedCornerShape(18.dp),
        color = themeColors.surfaceInput,
        modifier = modifier.fillMaxWidth()
    ) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(
                    start = 18.dp,
                    end = if (onClearOrRemove != null) 8.dp else 18.dp,
                    top = if (onClearOrRemove != null) 6.dp else 16.dp,
                    bottom = if (onClearOrRemove != null) 6.dp else 16.dp
                ),
            verticalAlignment = Alignment.CenterVertically
        ) {
            if (leading != null) {
                leading()
                Spacer(modifier = Modifier.width(12.dp))
            }
            Box(modifier = Modifier.weight(1f)) {
                if (value.isEmpty()) {
                    Text(
                        text = placeholder,
                        fontFamily = UiSansFontFamily,
                        fontWeight = FontWeight.Normal,
                        fontSize = 16.sp,
                        color = themeColors.mutedCaption
                    )
                }
                BasicTextField(
                    value = value,
                    onValueChange = onValueChange,
                    singleLine = singleLine,
                    textStyle = TextStyle(
                        fontFamily = UiSansFontFamily,
                        fontWeight = FontWeight.Bold,
                        fontSize = 16.sp,
                        color = themeColors.primaryText
                    ),
                    cursorBrush = SolidColor(PicoCobalt),
                    keyboardOptions = keyboardOptions,
                    keyboardActions = keyboardActions,
                    modifier = Modifier
                        .fillMaxWidth()
                        .then(if (testTag.isNotEmpty()) Modifier.testTag(testTag) else Modifier)
                )
            }
            if (onClearOrRemove != null) {
                Spacer(modifier = Modifier.width(4.dp))
                Box(
                    modifier = Modifier
                        .size(48.dp)
                        .clip(CircleShape)
                        .clickable(role = Role.Button, onClick = onClearOrRemove),
                    contentAlignment = Alignment.Center
                ) {
                    Box(
                        modifier = Modifier
                            .size(28.dp)
                            .clip(CircleShape)
                            .background(clearCircleBg),
                        contentAlignment = Alignment.Center
                    ) {
                        Icon(
                            imageVector = Icons.Rounded.Close,
                            contentDescription = "Clear",
                            tint = clearIconTint,
                            modifier = Modifier.size(16.dp)
                        )
                    }
                }
            }
        }
    }
}

/**
 * Exact Picoboom Sticky Bottom Action Bar ("Who's playing?" style):
 * Wide flat pill CTA (Pure White enabled / #242428 disabled) + flat 58dp circular Electric Green #00D647 (+) FAB.
 */
@Composable
fun PicoboomStickyBottomActionBar(
    primaryLabel: String,
    onPrimaryClick: () -> Unit,
    primaryEnabled: Boolean,
    modifier: Modifier = Modifier,
    onAddClick: (() -> Unit)? = null,
    addContentDescription: String = "Add",
    primaryColor: Color? = null,
    primaryContentColor: Color? = null,
    hapticsEnabled: Boolean = true,
    primaryTestTag: String = "sticky_primary_button",
    addTestTag: String = "sticky_add_fab"
) {
    val themeColors = PicoboomTheme.colors
    val haptic = LocalHapticFeedback.current
    Row(
        modifier = modifier
            .fillMaxWidth()
            .background(themeColors.stageBg.copy(alpha = 0.96f))
            .imePadding()
            .navigationBarsPadding()
            .padding(start = 20.dp, end = 20.dp, top = 12.dp, bottom = 22.dp),
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.spacedBy(14.dp)
    ) {
        PicoboomSolidPillButton(
            text = primaryLabel,
            onClick = onPrimaryClick,
            enabled = primaryEnabled,
            containerColor = primaryColor ?: themeColors.highContrastCtaBg,
            contentColor = primaryContentColor ?: themeColors.highContrastCtaFg,
            height = 58.dp,
            fontSize = 18.sp,
            hapticsEnabled = hapticsEnabled,
            modifier = Modifier.weight(1f),
            testTag = primaryTestTag
        )
        if (onAddClick != null) {
            Box(
                modifier = Modifier
                    .minimumInteractiveComponentSize()
                    .size(58.dp)
                    .clip(CircleShape)
                    .background(PicoElectricGreen, CircleShape)
                    .testTag(addTestTag)
                    .clickable(
                        role = Role.Button,
                        onClick = {
                            if (hapticsEnabled) haptic.performHapticFeedback(HapticFeedbackType.TextHandleMove)
                            onAddClick()
                        }
                    ),
                contentAlignment = Alignment.Center
            ) {
                Icon(
                    imageVector = Icons.Rounded.Add,
                    contentDescription = addContentDescription,
                    tint = RichInk,
                    modifier = Modifier.size(30.dp)
                )
            }
        }
    }
}

/**
 * Authentic Picoboom Hub Header ("MEMORIES" style):
 * Top vibrant chromatic header fading smoothly into OLED #000000 (or clean Light) canvas,
 * bare white back arrow, flat Pure White top-right pill CTA, bold stacked title, and sleek stat chips.
 */
@Composable
fun PicoboomHubHeader(
    title: String,
    accentColor: Color,
    onBack: () -> Unit,
    modifier: Modifier = Modifier,
    actionLabel: String? = null,
    onActionClick: (() -> Unit)? = null,
    actionTestTag: String = "hub_header_action",
    stats: List<Pair<StickerIconKind, String>> = emptyList(),
    hapticsEnabled: Boolean = true,
    bannerArt: (@Composable BoxScope.() -> Unit)? = null
) {
    val themeColors = PicoboomTheme.colors
    val headerBrush = remember(accentColor, themeColors.stageBg) {
        Brush.verticalGradient(
            0.0f to accentColor,
            0.68f to accentColor.copy(alpha = 0.86f),
            1.0f to themeColors.stageBg
        )
    }
    Column(
        modifier = modifier.fillMaxWidth(),
        horizontalAlignment = Alignment.CenterHorizontally
    ) {
        Box(
            modifier = Modifier
                .fillMaxWidth()
                .background(headerBrush)
        ) {
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .statusBarsPadding()
                    .padding(top = 14.dp, bottom = 20.dp),
                horizontalAlignment = Alignment.CenterHorizontally
            ) {
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(horizontal = 16.dp),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.SpaceBetween
                ) {
                    PicoboomBackButton(
                        onClick = onBack,
                        tint = PureWhite,
                        hapticsEnabled = hapticsEnabled
                    )
                    if (!actionLabel.isNullOrBlank() && onActionClick != null) {
                        Surface(
                            shape = RoundedCornerShape(50),
                            color = PureWhite,
                            modifier = Modifier
                                .minimumInteractiveComponentSize()
                                .testTag(actionTestTag)
                                .clip(RoundedCornerShape(50))
                                .clickable { onActionClick() }
                        ) {
                            AutoFitPillLabel(
                                text = actionLabel,
                                color = PureBlack,
                                maxFontSize = 14.sp,
                                minFontSize = 11.sp,
                                modifier = Modifier.padding(horizontal = 18.dp, vertical = 10.dp)
                            )
                        }
                    }
                }

                if (bannerArt != null) {
                    Spacer(modifier = Modifier.height(10.dp))
                    Box(contentAlignment = Alignment.Center) {
                        bannerArt.invoke(this)
                    }
                    Spacer(modifier = Modifier.height(10.dp))
                } else {
                    Spacer(modifier = Modifier.height(12.dp))
                }

                DoubleOutlinedStickerText(
                    text = title.uppercase(),
                    fontSize = 32.sp,
                    fillColor = PureWhite,
                    outerStrokeDp = 9.dp,
                    innerStrokeDp = 5.dp,
                    shadowOffsetDp = 3.dp
                )
            }
        }

        if (stats.isNotEmpty()) {
            Spacer(modifier = Modifier.height(12.dp))
            Row(
                horizontalArrangement = Arrangement.spacedBy(10.dp),
                verticalAlignment = Alignment.CenterVertically,
                modifier = Modifier.padding(horizontal = 20.dp)
            ) {
                stats.forEach { (icon, text) ->
                    Surface(
                        shape = RoundedCornerShape(50),
                        color = themeColors.surfaceCard,
                        border = BorderStroke(1.dp, themeColors.subtleBorder)
                    ) {
                        Row(
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(6.dp),
                            modifier = Modifier.padding(horizontal = 14.dp, vertical = 7.dp)
                        ) {
                            StickerIcon(kind = icon, size = 18.dp, stickerHalo = false)
                            AutoFitPillLabel(
                                text = text,
                                color = themeColors.primaryText,
                                maxFontSize = 13.sp,
                                minFontSize = 11.sp
                            )
                        }
                    }
                }
            }
            Spacer(modifier = Modifier.height(14.dp))
        } else {
            Spacer(modifier = Modifier.height(12.dp))
        }
    }
}

/**
 * Heavy blocky outlined digital timer matching Picoboom's in-game countdown ("00:29").
 */
@Composable
fun PicoboomTimerReadout(
    formattedTime: String,
    modifier: Modifier = Modifier,
    fontSize: TextUnit = 42.sp,
    fillColor: Color = PureWhite,
    urgent: Boolean = false
) {
    PicoboomDisplayText(
        text = formattedTime,
        fontSize = fontSize,
        fillColor = if (urgent) PicoGold else fillColor,
        outlineColor = JetInk,
        strokeDp = 8.dp,
        shadowOffsetDp = 4.dp,
        modifier = modifier
    )
}
