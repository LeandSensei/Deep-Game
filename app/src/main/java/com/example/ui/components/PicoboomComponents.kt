package com.example.ui.components

import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.animateColorAsState
import androidx.compose.animation.core.Spring
import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.animation.core.spring
import androidx.compose.animation.core.tween
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.slideInVertically
import androidx.compose.animation.slideOutVertically
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.Image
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
import androidx.compose.foundation.layout.RowScope
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.WindowInsets
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.offset
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.safeDrawing
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.layout.windowInsetsPadding
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.rounded.ArrowBack
import androidx.compose.material.icons.automirrored.rounded.ArrowForward
import androidx.compose.material.icons.automirrored.rounded.PlaylistAdd
import androidx.compose.material.icons.automirrored.rounded.RotateRight
import androidx.compose.material.icons.rounded.Add
import androidx.compose.material.icons.rounded.AddAPhoto
import androidx.compose.material.icons.rounded.Brush
import androidx.compose.material.icons.rounded.CameraAlt
import androidx.compose.material.icons.rounded.Check
import androidx.compose.material.icons.rounded.Close
import androidx.compose.material.icons.rounded.ContentCopy
import androidx.compose.material.icons.rounded.ContentPaste
import androidx.compose.material.icons.rounded.CreateNewFolder
import androidx.compose.material.icons.rounded.DeleteOutline
import androidx.compose.material.icons.rounded.DeleteSweep
import androidx.compose.material.icons.rounded.Download
import androidx.compose.material.icons.rounded.Edit
import androidx.compose.material.icons.rounded.Groups
import androidx.compose.material.icons.rounded.PlayArrow
import androidx.compose.material.icons.rounded.QrCode2
import androidx.compose.material.icons.rounded.QrCodeScanner
import androidx.compose.material.icons.rounded.QuestionMark
import androidx.compose.material.icons.rounded.Refresh
import androidx.compose.material.icons.rounded.RestartAlt
import androidx.compose.material.icons.rounded.Search
import androidx.compose.material.icons.rounded.Settings
import androidx.compose.material.icons.rounded.Share
import androidx.compose.material.icons.rounded.Star
import androidx.compose.material.icons.rounded.StarBorder
import androidx.compose.material.icons.rounded.Style
import androidx.compose.material.icons.rounded.Upload
import androidx.compose.material.icons.rounded.Visibility
import androidx.compose.material.icons.rounded.VisibilityOff
import androidx.compose.material3.Icon
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.minimumInteractiveComponentSize
import androidx.compose.material3.ripple
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.scale
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.StrokeJoin
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.hapticfeedback.HapticFeedbackType
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.LocalDensity
import androidx.compose.ui.platform.LocalHapticFeedback
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.semantics.clearAndSetSemantics
import androidx.compose.ui.semantics.selected
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.TextUnit
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.audio.HeaderMuteButton
import com.example.audio.LocalPartyAudio
import com.example.audio.SfxKind
import com.example.data.ImageUtils
import com.example.viewmodel.MainGameMode
import com.example.ui.theme.ComicInk
import com.example.ui.theme.CrispWhite
import com.example.ui.theme.DarkElevatedPanel
import com.example.ui.theme.DarkInk
import com.example.ui.theme.JetInk
import com.example.ui.theme.PicoCobalt
import com.example.ui.theme.PicoElectricGreen
import com.example.ui.theme.PicoGold
import com.example.ui.theme.PicoHeadlineFontFamily
import com.example.ui.theme.PicoLime
import com.example.ui.theme.PicoMagenta
import com.example.ui.theme.PicoTangerine
import com.example.ui.theme.PicoTeal
import com.example.ui.theme.PicoViolet
import com.example.ui.theme.PicoboomTheme
import com.example.ui.theme.PureBlack
import com.example.ui.theme.PureWhite
import com.example.ui.theme.PureWhiteContour
import com.example.ui.theme.RubikFontFamily
import com.example.ui.theme.UiSansFontFamily
import com.example.ui.theme.WarmCreamBg
import com.example.ui.theme.picoboomForegroundOn
import com.example.ui.theme.picoboomOutlineFor
import com.example.ui.theme.picoboomSubtitleOn
import kotlin.math.PI
import kotlin.math.abs
import kotlin.math.cos
import kotlin.math.sin

internal fun ImageVector.toStickerKindOrNull(): StickerIconKind? = when (this) {
    Icons.AutoMirrored.Rounded.ArrowBack -> StickerIconKind.BACK_ARROW
    Icons.AutoMirrored.Rounded.ArrowForward -> StickerIconKind.FORWARD_ARROW
    Icons.Rounded.Settings -> StickerIconKind.SETTINGS_GEAR
    Icons.Rounded.QuestionMark -> StickerIconKind.HELP_QUESTION
    Icons.Rounded.Close -> StickerIconKind.CLOSE_CROSS
    Icons.Rounded.Edit -> StickerIconKind.EDIT_PENCIL
    Icons.Rounded.ContentCopy -> StickerIconKind.DUPLICATE_CARDS
    Icons.Rounded.Share -> StickerIconKind.SHARE_SEND
    Icons.Rounded.DeleteOutline, Icons.Rounded.DeleteSweep -> StickerIconKind.TRASH_DELETE
    Icons.Rounded.Check -> StickerIconKind.CHECK_YES
    Icons.Rounded.Add -> StickerIconKind.ADD_PLUS
    Icons.Rounded.PlayArrow -> StickerIconKind.PLAY_TRIANGLE
    Icons.Rounded.Groups -> StickerIconKind.PLAYERS_GROUP
    Icons.Rounded.Style -> StickerIconKind.DECK_CARDS
    Icons.Rounded.QrCode2, Icons.Rounded.QrCodeScanner -> StickerIconKind.QR_SCAN
    Icons.Rounded.Search -> StickerIconKind.SEARCH_GLASS
    Icons.Rounded.Star -> StickerIconKind.STAR_FAVORITE
    Icons.Rounded.StarBorder -> StickerIconKind.STAR_OUTLINE
    Icons.Rounded.Refresh -> StickerIconKind.REFRESH_SPIN
    Icons.Rounded.Brush -> StickerIconKind.BRUSH_PAINT
    Icons.Rounded.Visibility -> StickerIconKind.EYE_PEEK
    Icons.Rounded.VisibilityOff -> StickerIconKind.EYE_HIDE
    Icons.Rounded.CameraAlt, Icons.Rounded.AddAPhoto -> StickerIconKind.CAMERA_SNAP
    Icons.Rounded.ContentPaste -> StickerIconKind.PASTE_CLIPBOARD
    Icons.Rounded.CreateNewFolder -> StickerIconKind.FOLDER_NEW
    Icons.AutoMirrored.Rounded.PlaylistAdd -> StickerIconKind.IMPORT_LIST
    Icons.Rounded.Upload -> StickerIconKind.UPLOAD_BACKUP
    Icons.Rounded.Download -> StickerIconKind.DOWNLOAD_RESTORE
    Icons.Rounded.RestartAlt -> StickerIconKind.RESET_SPARK
    Icons.AutoMirrored.Rounded.RotateRight -> StickerIconKind.ROTATE_SPIN
    else -> null
}

private fun vibrantCompanionColor(top: Color): Color = when (top) {
    PicoMagenta -> Color(0xFFE6005C)
    PicoCobalt -> Color(0xFF005EEB)
    PicoTeal -> Color(0xFF00A896)
    PicoGold -> Color(0xFFFFA800)
    PicoLime -> Color(0xFF00B83D)
    PicoViolet -> Color(0xFF7B00E6)
    PicoTangerine -> Color(0xFFFF3D00)
    else -> top
}

private fun sanitizeVibrantBackdropColor(color: Color, fallback: Color = PicoGold): Color {
    if (color == WarmCreamBg || color == PureWhite || color == PureBlack || color == JetInk) return fallback
    return if (color.alpha < 0.95f) color.copy(alpha = 1f) else color
}

/**
 * Full-bleed vibrant gameplay stage backdrop (matching Picoboom's solid vibrant amber,
 * cobalt blue, electric green, and magenta gameplay screens with subtle radial energy).
 */
@Composable
fun AnimatedGradientBackdrop(
    topColor: Color = PicoGold,
    bottomColor: Color = PicoboomTheme.colors.stageBg,
    modifier: Modifier = Modifier,
    mode: MainGameMode? = null,
    variantId: String? = null,
    tensionLevel: Float? = null,
    celebrating: Boolean? = null,
    content: @Composable BoxScope.() -> Unit
) {
    val activeTheme = LocalActiveGameTheme.current
    val resolvedMode = mode ?: activeTheme.mode
    val resolvedVariant = variantId ?: activeTheme.variantId
    val resolvedTension = tensionLevel ?: activeTheme.tensionLevel
    val resolvedCelebrating = celebrating ?: activeTheme.celebrating
    val stageBg = PicoboomTheme.colors.stageBg
    val resolvedTop = sanitizeVibrantBackdropColor(topColor, fallback = PicoGold)
    val resolvedBottom = when {
        bottomColor == stageBg && resolvedTop != stageBg -> vibrantCompanionColor(resolvedTop)
        bottomColor == WarmCreamBg || bottomColor == PureWhite || bottomColor == PureBlack || bottomColor == JetInk ->
            vibrantCompanionColor(resolvedTop)
        else -> sanitizeVibrantBackdropColor(bottomColor, fallback = vibrantCompanionColor(resolvedTop))
    }
    val animTop by animateColorAsState(
        targetValue = resolvedTop,
        animationSpec = tween(durationMillis = 300),
        label = "bgTopColor"
    )
    val animBottom by animateColorAsState(
        targetValue = resolvedBottom,
        animationSpec = tween(durationMillis = 300),
        label = "bgBottomColor"
    )
    val bgBrush = remember(animTop, animBottom) {
        Brush.verticalGradient(listOf(animTop, animBottom))
    }
    Box(
        modifier = modifier
            .fillMaxSize()
            .background(bgBrush)
    ) {
        LivingThemedBackdropLayer(
            mode = resolvedMode,
            variantId = resolvedVariant,
            tensionLevel = resolvedTension,
            celebrating = resolvedCelebrating,
            subtleShell = false
        )
        content()
    }
}

/**
 * Clean Picoboom app-shell backdrop:
 * Uses the signature OLED Pitch-Black (#000000) in Dark Mode and crisp #F5F5F8 in Light Mode
 * for all non-gameplay screens (Settings, Players, Decks, Rooms, Pre-Game Setup Forms),
 * while layering a subtle living themed motif when inside a specific game mode's shell.
 */
@Composable
fun ComicSunburstBackground(
    modifier: Modifier = Modifier,
    primaryRed: Color = PicoboomTheme.colors.stageBg,
    secondaryRed: Color = Color.Transparent,
    mode: MainGameMode? = null,
    variantId: String? = null,
    subtleWorld: Boolean = true,
    content: @Composable BoxScope.() -> Unit
) {
    val themeColors = PicoboomTheme.colors
    val activeTheme = LocalActiveGameTheme.current
    val resolvedMode = mode ?: activeTheme.mode
    val resolvedVariant = variantId ?: activeTheme.variantId
    Box(
        modifier = modifier
            .fillMaxSize()
            .background(themeColors.stageBg)
    ) {
        if (subtleWorld && resolvedMode != null) {
            LivingThemedBackdropLayer(
                mode = resolvedMode,
                variantId = resolvedVariant,
                tensionLevel = 0f,
                celebrating = false,
                subtleShell = true
            )
        }
        content()
    }
}

/**
 * Heavy Rubik/Archivo Black display lettering with double sticker contour (#FFFFFF outer + #000000 ink).
 */
@Composable
fun ComicOutlinedText(
    text: String,
    modifier: Modifier = Modifier,
    fontSize: TextUnit = 38.sp,
    lineHeight: TextUnit = (fontSize.value * 1.04f).sp,
    fillColor: Color = CrispWhite,
    outlineColor: Color = ComicInk,
    strokeWidthDp: Dp = 6.dp,
    shadowOffsetDp: Dp = 4.dp,
    textAlign: TextAlign = TextAlign.Center
) {
    val density = LocalDensity.current
    val innerPx = with(density) { strokeWidthDp.toPx() }
    val outerPx = with(density) { (strokeWidthDp + 4.dp).toPx() }
    Box(modifier = modifier, contentAlignment = Alignment.Center) {
        Text(
            text = text,
            fontFamily = PicoHeadlineFontFamily,
            fontWeight = FontWeight.Normal,
            fontSize = fontSize,
            lineHeight = lineHeight,
            letterSpacing = (-0.5).sp,
            color = outlineColor,
            textAlign = textAlign,
            style = TextStyle(drawStyle = Stroke(width = innerPx, join = StrokeJoin.Round)),
            modifier = Modifier
                .offset(x = 0.dp, y = shadowOffsetDp)
                .clearAndSetSemantics {}
        )
        Text(
            text = text,
            fontFamily = PicoHeadlineFontFamily,
            fontWeight = FontWeight.Normal,
            fontSize = fontSize,
            lineHeight = lineHeight,
            letterSpacing = (-0.5).sp,
            color = PureWhiteContour,
            textAlign = textAlign,
            style = TextStyle(drawStyle = Stroke(width = outerPx, join = StrokeJoin.Round)),
            modifier = Modifier.clearAndSetSemantics {}
        )
        Text(
            text = text,
            fontFamily = PicoHeadlineFontFamily,
            fontWeight = FontWeight.Normal,
            fontSize = fontSize,
            lineHeight = lineHeight,
            letterSpacing = (-0.5).sp,
            color = outlineColor,
            textAlign = textAlign,
            style = TextStyle(drawStyle = Stroke(width = innerPx, join = StrokeJoin.Round)),
            modifier = Modifier.clearAndSetSemantics {}
        )
        Text(
            text = text,
            fontFamily = PicoHeadlineFontFamily,
            fontWeight = FontWeight.Normal,
            fontSize = fontSize,
            lineHeight = lineHeight,
            letterSpacing = (-0.5).sp,
            color = fillColor,
            textAlign = textAlign
        )
    }
}

/**
 * Clean minimalist gameplay top bar matching Picoboom's uncluttered active game header.
 */
@Composable
fun FullBleedTopBar(
    onExit: () -> Unit,
    modifier: Modifier = Modifier,
    exitIcon: ImageVector = Icons.Rounded.Close,
    exitDescription: String = "Exit",
    exitTestTag: String = "gameplay_exit_button",
    buttonContainerColor: Color = Color.Black.copy(alpha = 0.22f),
    buttonIconTint: Color = PureWhite,
    showAudioToggle: Boolean = true,
    centerContent: @Composable BoxScope.() -> Unit = {},
    rightActions: @Composable RowScope.() -> Unit = {}
) {
    val haptic = LocalHapticFeedback.current
    val audio = LocalPartyAudio.current
    val useDarkGlass = buttonContainerColor == PicoboomTheme.colors.panelBg ||
        buttonContainerColor == WarmCreamBg ||
        buttonContainerColor.alpha < 0.5f
    val circleBg = if (useDarkGlass) PureBlack.copy(alpha = 0.24f) else buttonContainerColor
    val iconTint = if (useDarkGlass) PureWhite else picoboomForegroundOn(circleBg)

    Row(
        modifier = modifier
            .fillMaxWidth()
            .padding(vertical = 6.dp),
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.SpaceBetween
    ) {
        Box(
            modifier = Modifier
                .size(48.dp)
                .clip(CircleShape)
                .testTag(exitTestTag)
                .clickable(role = Role.Button) {
                    haptic.performHapticFeedback(HapticFeedbackType.TextHandleMove)
                    audio.playSfx(SfxKind.UI_TAP)
                    onExit()
                },
            contentAlignment = Alignment.Center
        ) {
            Box(
                modifier = Modifier
                    .size(44.dp)
                    .clip(CircleShape)
                    .background(circleBg, CircleShape),
                contentAlignment = Alignment.Center
            ) {
                Icon(
                    imageVector = exitIcon,
                    contentDescription = exitDescription,
                    tint = iconTint,
                    modifier = Modifier.size(24.dp)
                )
            }
        }
        Box(
            modifier = Modifier
                .weight(1f)
                .padding(horizontal = 8.dp),
            contentAlignment = Alignment.Center,
            content = centerContent
        )
        Row(
            horizontalArrangement = Arrangement.spacedBy(6.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            rightActions()
            if (showAudioToggle) {
                HeaderMuteButton(
                    containerColor = circleBg,
                    sizeDp = 42
                )
            }
        }
    }
}

/**
 * Sleek Picoboom sliding privacy drawer:
 * Dark #121215 (or crisp Light) top-rounded sheet with 1dp hairline border,
 * expressive mascot covering eyes, blocky display headline, short clean subtitle,
 * and flat Electric Green (#00D647) action pill.
 */
@Composable
fun PicoboomLookAwayDrawer(
    mascot: MascotKind,
    headline: String = "LOOK AWAY!",
    subtitle: String,
    primaryButtonText: String,
    onPrimaryClick: () -> Unit,
    modifier: Modifier = Modifier,
    accentColor: Color = PicoViolet,
    playerName: String? = null,
    playerPhoto: String = "",
    badgeText: String? = null,
    primaryButtonColor: Color = PicoElectricGreen,
    primaryStickerIcon: StickerIconKind? = StickerIconKind.EYE_PEEK,
    secondaryButtonText: String? = null,
    onSecondaryClick: (() -> Unit)? = null,
    hapticsEnabled: Boolean = true,
    testTag: String = "look_away_primary_button",
    extraContent: @Composable (ColumnScope.() -> Unit)? = null
) {
    val themeColors = PicoboomTheme.colors
    val sheetBg = if (themeColors.isDark) DarkElevatedPanel else PureWhite
    var appeared by remember { mutableStateOf(false) }
    LaunchedEffect(Unit) { appeared = true }

    val drawerShape = RoundedCornerShape(topStart = 32.dp, topEnd = 32.dp)

    val shortLine = remember(playerName, subtitle, headline) {
        when {
            !playerName.isNullOrBlank() && headline.contains("LOOK", ignoreCase = true) ->
                "Only $playerName peeks"
            !playerName.isNullOrBlank() ->
                "Pass to $playerName"
            else -> subtitle.split(".", "!", "—").firstOrNull()?.trim().orEmpty().ifBlank { subtitle }
        }
    }

    AnimatedVisibility(
        visible = appeared,
        enter = slideInVertically(
            initialOffsetY = { it / 2 },
            animationSpec = spring(
                dampingRatio = Spring.DampingRatioMediumBouncy,
                stiffness = Spring.StiffnessMediumLow
            )
        ) + fadeIn(tween(180)),
        exit = slideOutVertically(targetOffsetY = { it }) + fadeOut(tween(140)),
        modifier = modifier.fillMaxWidth()
    ) {
        Surface(
            shape = drawerShape,
            color = sheetBg,
            border = BorderStroke(1.dp, themeColors.subtleBorder),
            shadowElevation = 18.dp,
            modifier = Modifier
                .fillMaxWidth()
                .widthIn(max = 600.dp)
        ) {
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .navigationBarsPadding()
                    .padding(start = 24.dp, end = 24.dp, top = 24.dp, bottom = 28.dp),
                horizontalAlignment = Alignment.CenterHorizontally
            ) {
                Box(
                    modifier = Modifier
                        .width(42.dp)
                        .height(4.dp)
                        .clip(RoundedCornerShape(50))
                        .background(themeColors.subtleBorder)
                )

                Spacer(modifier = Modifier.height(18.dp))

                DeepGameMascot(
                    kind = mascot,
                    mood = MascotMood.COVERING_EYES,
                    size = 106.dp,
                    animate = true
                )

                Spacer(modifier = Modifier.height(16.dp))

                PicoboomDisplayText(
                    text = headline.uppercase(),
                    fontSize = 32.sp,
                    fillColor = themeColors.primaryText,
                    textAlign = TextAlign.Center
                )

                Spacer(modifier = Modifier.height(8.dp))

                Text(
                    text = shortLine,
                    fontFamily = UiSansFontFamily,
                    fontWeight = FontWeight.Normal,
                    fontSize = 15.sp,
                    lineHeight = 21.sp,
                    color = themeColors.secondaryText,
                    textAlign = TextAlign.Center,
                    maxLines = 2,
                    overflow = TextOverflow.Ellipsis
                )

                if (extraContent != null) {
                    Spacer(modifier = Modifier.height(14.dp))
                    extraContent()
                }

                Spacer(modifier = Modifier.height(22.dp))

                if (!secondaryButtonText.isNullOrBlank() && onSecondaryClick != null) {
                    PicoboomSolidPillButton(
                        text = secondaryButtonText,
                        onClick = onSecondaryClick,
                        containerColor = themeColors.pillMutedBg,
                        contentColor = themeColors.primaryText,
                        height = 54.dp,
                        fontSize = 16.sp,
                        hapticsEnabled = hapticsEnabled,
                        modifier = Modifier.fillMaxWidth(),
                        testTag = "${testTag}_secondary"
                    )
                    Spacer(modifier = Modifier.height(10.dp))
                }

                val resolvedPrimaryColor = if (primaryButtonColor == WarmCreamBg) PicoElectricGreen else primaryButtonColor
                PicoboomSolidPillButton(
                    text = primaryButtonText,
                    onClick = onPrimaryClick,
                    containerColor = resolvedPrimaryColor,
                    contentColor = picoboomForegroundOn(resolvedPrimaryColor, themeColors.isDark),
                    leadingIcon = primaryStickerIcon,
                    height = 58.dp,
                    fontSize = 18.sp,
                    hapticsEnabled = hapticsEnabled,
                    modifier = Modifier.fillMaxWidth(),
                    testTag = testTag
                )
            }
        }
    }
}

/**
 * Full-screen overlay scrim + bottom-anchored sliding PicoboomLookAwayDrawer for active game screens.
 */
@Composable
fun PicoboomLookAwayDrawerOverlay(
    visible: Boolean,
    mascot: MascotKind,
    headline: String = "LOOK AWAY!",
    subtitle: String,
    primaryButtonText: String,
    onPrimaryClick: () -> Unit,
    accentColor: Color = PicoViolet,
    playerName: String? = null,
    playerPhoto: String = "",
    badgeText: String? = null,
    primaryButtonColor: Color = PicoElectricGreen,
    primaryStickerIcon: StickerIconKind? = StickerIconKind.EYE_PEEK,
    hapticsEnabled: Boolean = true,
    testTag: String = "look_away_overlay_button",
    extraContent: @Composable (ColumnScope.() -> Unit)? = null
) {
    AnimatedVisibility(
        visible = visible,
        enter = fadeIn(tween(180)),
        exit = fadeOut(tween(150))
    ) {
        Box(
            modifier = Modifier
                .fillMaxSize()
                .background(PureBlack.copy(alpha = 0.66f))
                .clickable(
                    interactionSource = remember { MutableInteractionSource() },
                    indication = null,
                    onClick = {}
                ),
            contentAlignment = Alignment.BottomCenter
        ) {
            PicoboomLookAwayDrawer(
                mascot = mascot,
                headline = headline,
                subtitle = subtitle,
                primaryButtonText = primaryButtonText,
                onPrimaryClick = onPrimaryClick,
                accentColor = accentColor,
                playerName = playerName,
                playerPhoto = playerPhoto,
                badgeText = badgeText,
                primaryButtonColor = primaryButtonColor,
                primaryStickerIcon = primaryStickerIcon,
                hapticsEnabled = hapticsEnabled,
                testTag = testTag,
                extraContent = extraContent
            )
        }
    }
}

/**
 * Brand-styled pass-the-phone / privacy prompt view with sliding Picoboom look-away mascot drawer.
 */
@Composable
fun FullBleedPrivacyPassView(
    backgroundColor: Color,
    topBarTitle: String,
    mascot: MascotKind,
    title: String,
    subtitle: String,
    primaryButtonText: String,
    onPrimaryClick: () -> Unit,
    onExit: () -> Unit,
    modifier: Modifier = Modifier,
    mascotMood: MascotMood = MascotMood.COVERING_EYES,
    playerName: String? = null,
    playerPhoto: String = "",
    onHelp: (() -> Unit)? = null,
    secondaryButtonText: String? = null,
    onSecondaryClick: (() -> Unit)? = null,
    primaryButtonColor: Color = PicoElectricGreen,
    primaryButtonLipColor: Color = JetInk,
    primaryButtonTextColor: Color = PureWhite,
    textColor: Color = PicoboomTheme.colors.primaryText,
    hapticsEnabled: Boolean = true,
    testTag: String = "privacy_pass_action"
) {
    val themeColors = PicoboomTheme.colors
    val stageBackdrop = if (backgroundColor == WarmCreamBg) PicoCobalt else backgroundColor

    AnimatedGradientBackdrop(topColor = stageBackdrop, bottomColor = stageBackdrop) {
        Column(
            modifier = modifier
                .fillMaxSize()
                .windowInsetsPadding(WindowInsets.safeDrawing),
            horizontalAlignment = Alignment.CenterHorizontally,
            verticalArrangement = Arrangement.SpaceBetween
        ) {
            Box(
                modifier = Modifier
                    .fillMaxWidth()
                    .widthIn(max = 580.dp)
                    .padding(horizontal = 20.dp, vertical = 14.dp)
            ) {
                FullBleedTopBar(
                    onExit = onExit,
                    centerContent = {
                        Surface(
                            shape = RoundedCornerShape(50),
                            color = PureBlack.copy(alpha = 0.24f)
                        ) {
                            Text(
                                text = topBarTitle,
                                fontFamily = UiSansFontFamily,
                                fontWeight = FontWeight.Bold,
                                fontSize = 14.sp,
                                color = PureWhite,
                                maxLines = 1,
                                overflow = TextOverflow.Ellipsis,
                                modifier = Modifier.padding(horizontal = 16.dp, vertical = 7.dp)
                            )
                        }
                    },
                    rightActions = {
                        if (onHelp != null) {
                            Box(
                                modifier = Modifier
                                    .size(48.dp)
                                    .clip(CircleShape)
                                    .clickable(role = Role.Button) { onHelp() },
                                contentAlignment = Alignment.Center
                            ) {
                                Box(
                                    modifier = Modifier
                                        .size(44.dp)
                                        .clip(CircleShape)
                                        .background(PureBlack.copy(alpha = 0.24f), CircleShape),
                                    contentAlignment = Alignment.Center
                                ) {
                                    Icon(
                                        imageVector = Icons.Rounded.QuestionMark,
                                        contentDescription = "How to Play",
                                        tint = PureWhite,
                                        modifier = Modifier.size(22.dp)
                                    )
                                }
                            }
                        } else {
                            Spacer(modifier = Modifier.size(44.dp))
                        }
                    }
                )
            }

            Spacer(modifier = Modifier.weight(1f))

            PicoboomLookAwayDrawer(
                mascot = mascot,
                headline = title,
                subtitle = subtitle,
                primaryButtonText = primaryButtonText,
                onPrimaryClick = onPrimaryClick,
                accentColor = stageBackdrop,
                playerName = playerName,
                playerPhoto = playerPhoto,
                primaryButtonColor = primaryButtonColor,
                secondaryButtonText = secondaryButtonText,
                onSecondaryClick = onSecondaryClick,
                hapticsEnabled = hapticsEnabled,
                testTag = testTag
            )
        }
    }
}

/**
 * Clean vibrant row card used inside deck/pack lists.
 */
@Composable
fun FullBleedColorBand(
    title: String,
    subtitle: String? = null,
    bandColor: Color,
    mascot: MascotKind? = null,
    icon: ImageVector? = null,
    onClick: () -> Unit,
    hapticsEnabled: Boolean = true,
    testTag: String = "",
    modifier: Modifier = Modifier
) {
    val themeColors = PicoboomTheme.colors
    val audio = LocalPartyAudio.current
    val fgColor = picoboomForegroundOn(bandColor, themeColors.isDark)
    val subtitleColor = picoboomSubtitleOn(bandColor, themeColors.isDark)
    val interactionSource = remember { MutableInteractionSource() }
    val isPressed by interactionSource.collectIsPressedAsState()
    val haptic = LocalHapticFeedback.current

    val scale by animateFloatAsState(
        targetValue = if (isPressed) 0.98f else 1f,
        animationSpec = spring(stiffness = Spring.StiffnessMedium),
        label = "bandScale"
    )

    Surface(
        shape = RoundedCornerShape(22.dp),
        color = bandColor,
        modifier = modifier
            .fillMaxWidth()
            .padding(horizontal = 16.dp, vertical = 6.dp)
            .then(if (testTag.isNotEmpty()) Modifier.testTag(testTag) else Modifier)
            .scale(scale)
            .clip(RoundedCornerShape(22.dp))
            .clickable(
                interactionSource = interactionSource,
                indication = ripple(color = PureWhite.copy(alpha = 0.2f)),
                onClick = {
                    if (hapticsEnabled) haptic.performHapticFeedback(HapticFeedbackType.TextHandleMove)
                    audio.playSfx(SfxKind.UI_TAP)
                    onClick()
                }
            )
    ) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 18.dp, vertical = 16.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            if (mascot != null) {
                DeepGameMascot(kind = mascot, size = 50.dp, interactive = false)
                Spacer(modifier = Modifier.width(14.dp))
            } else if (icon != null) {
                StickerIcon(
                    kind = icon.toStickerKindOrNull() ?: StickerIconKind.DECK_CARDS,
                    size = 34.dp
                )
                Spacer(modifier = Modifier.width(14.dp))
            }
            Column(modifier = Modifier.weight(1f)) {
                Text(
                    text = title,
                    fontFamily = UiSansFontFamily,
                    fontWeight = FontWeight.ExtraBold,
                    fontSize = 18.sp,
                    color = fgColor,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis
                )
                if (!subtitle.isNullOrBlank()) {
                    Spacer(modifier = Modifier.height(2.dp))
                    Text(
                        text = subtitle,
                        fontFamily = UiSansFontFamily,
                        fontWeight = FontWeight.Medium,
                        fontSize = 13.sp,
                        color = subtitleColor,
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis
                    )
                }
            }
        }
    }
}

/**
 * Modern flat Picoboom pill button used across all 17 gameplay & setup screens:
 * Zero bulky 3dp borders, zero 5dp 3D bottom lips, zero white gloss gradient.
 * Crisp flat solid fill with smooth spring press animation and guaranteed WCAG contrast.
 */
@Composable
fun ChunkyPillButton(
    text: String,
    onClick: () -> Unit,
    modifier: Modifier = Modifier,
    containerColor: Color = PicoElectricGreen,
    lipColor: Color = JetInk,
    contentColor: Color = PureWhite,
    icon: ImageVector? = null,
    stickerIcon: StickerIconKind? = null,
    emoji: String? = null,
    mascot: MascotKind? = null,
    mascotMood: MascotMood = MascotMood.NEUTRAL,
    animateMascot: Boolean = false,
    enabled: Boolean = true,
    height: Dp = 56.dp,
    fontSize: TextUnit = 18.sp,
    hapticsEnabled: Boolean = true,
    testTag: String = ""
) {
    val themeColors = PicoboomTheme.colors
    val audio = LocalPartyAudio.current
    val interactionSource = remember { MutableInteractionSource() }
    val isPressed by interactionSource.collectIsPressedAsState()
    val haptic = LocalHapticFeedback.current

    val scale by animateFloatAsState(
        targetValue = if (isPressed && enabled) 0.97f else 1f,
        animationSpec = spring(
            dampingRatio = Spring.DampingRatioMediumBouncy,
            stiffness = Spring.StiffnessMedium
        ),
        label = "btnScale"
    )

    val resolvedBg = if (enabled) containerColor else themeColors.pillMutedBg
    val lockedFgColor = if (enabled) {
        picoboomForegroundOn(resolvedBg, themeColors.isDark)
    } else {
        themeColors.mutedCaption.copy(alpha = 0.7f)
    }
    val shape = RoundedCornerShape(50)

    Box(
        modifier = modifier
            .minimumInteractiveComponentSize()
            .then(if (testTag.isNotEmpty()) Modifier.testTag(testTag) else Modifier)
            .scale(scale)
            .heightIn(min = height)
            .clip(shape)
            .background(resolvedBg, shape)
            .clickable(
                interactionSource = interactionSource,
                indication = ripple(color = lockedFgColor.copy(alpha = 0.16f)),
                enabled = enabled,
                onClick = {
                    if (hapticsEnabled) haptic.performHapticFeedback(HapticFeedbackType.TextHandleMove)
                    audio.playSfx(SfxKind.UI_TAP)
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
            val resolvedSticker = stickerIcon ?: icon?.toStickerKindOrNull()
            if (mascot != null) {
                DeepGameMascot(
                    kind = mascot,
                    mood = mascotMood,
                    size = (height.value * 0.46f).dp,
                    animate = animateMascot,
                    interactive = false
                )
                Spacer(modifier = Modifier.width(8.dp))
            } else if (!emoji.isNullOrEmpty()) {
                Text(
                    text = emoji,
                    fontSize = fontSize,
                    modifier = Modifier.padding(end = 6.dp)
                )
            } else if (resolvedSticker != null) {
                StickerIcon(
                    kind = resolvedSticker,
                    size = 20.dp,
                    primaryColor = if (resolvedSticker == StickerIconKind.PLAY_TRIANGLE) lockedFgColor else null
                )
                Spacer(modifier = Modifier.width(7.dp))
            }

            AutoFitPillLabel(
                text = text,
                color = lockedFgColor,
                maxFontSize = fontSize,
                minFontSize = 11.sp,
                fontFamily = UiSansFontFamily,
                fontWeight = FontWeight.Bold
            )
        }
    }
}

/**
 * Clean flat Picoboom Card (highlights with crisp border when selected, else mode-aware panel).
 */
@Composable
fun ChunkyTactileCard(
    onClick: () -> Unit,
    modifier: Modifier = Modifier,
    containerColor: Color = PicoboomTheme.colors.panelBg,
    lipColor: Color = JetInk,
    selected: Boolean = false,
    hapticsEnabled: Boolean = true,
    testTag: String = "",
    content: @Composable BoxScope.() -> Unit
) {
    val themeColors = PicoboomTheme.colors
    val resolvedContainer = when {
        selected && (containerColor == WarmCreamBg || containerColor == themeColors.panelBg) -> PicoElectricGreen
        containerColor == WarmCreamBg -> themeColors.panelBg
        else -> containerColor
    }
    ArcadePanelCard(
        containerColor = resolvedContainer,
        cornerRadius = 20.dp,
        lipHeight = 0.dp,
        onClick = onClick,
        hapticsEnabled = hapticsEnabled,
        modifier = modifier
            .fillMaxWidth()
            .semantics(mergeDescendants = true) { this.selected = selected },
        testTag = testTag,
        content = content
    )
}

@Composable
fun GlassIconButton(
    icon: ImageVector,
    contentDescription: String,
    onClick: () -> Unit,
    modifier: Modifier = Modifier,
    containerColor: Color = Color.Black.copy(alpha = 0.24f),
    iconTint: Color = PureWhite,
    testTag: String = ""
) {
    val haptic = LocalHapticFeedback.current
    val useGlass = containerColor.alpha < 0.85f || containerColor == WarmCreamBg || containerColor == PicoboomTheme.colors.panelBg
    val resolvedBg = if (useGlass) PureBlack.copy(alpha = 0.24f) else containerColor
    val resolvedTint = if (useGlass) PureWhite else picoboomForegroundOn(resolvedBg)

    Box(
        modifier = modifier
            .size(48.dp)
            .clip(CircleShape)
            .then(if (testTag.isNotEmpty()) Modifier.testTag(testTag) else Modifier)
            .clickable(role = Role.Button) {
                haptic.performHapticFeedback(HapticFeedbackType.TextHandleMove)
                onClick()
            },
        contentAlignment = Alignment.Center
    ) {
        Box(
            modifier = Modifier
                .size(44.dp)
                .clip(CircleShape)
                .background(resolvedBg, CircleShape),
            contentAlignment = Alignment.Center
        ) {
            Icon(
                imageVector = icon,
                contentDescription = contentDescription,
                tint = resolvedTint,
                modifier = Modifier.size(22.dp)
            )
        }
    }
}

private val AVATAR_COLORS = listOf(
    PicoMagenta,
    PicoGold,
    PicoLime,
    PicoCobalt,
    PicoViolet,
    PicoTangerine,
    PicoTeal
)

@Composable
fun PlayerAvatar(
    name: String,
    photoDataUrl: String,
    size: Dp = 48.dp,
    modifier: Modifier = Modifier
) {
    val bitmap = remember(photoDataUrl) {
        ImageUtils.decodeDataUrlToImageBitmap(photoDataUrl)
    }
    val fallbackColor = remember(name) {
        AVATAR_COLORS[abs(name.hashCode()) % AVATAR_COLORS.size]
    }
    val initial = name.trim().firstOrNull()?.uppercase() ?: "?"

    Box(
        modifier = modifier
            .size(size)
            .clip(CircleShape)
            .background(fallbackColor)
            .border(1.5.dp, PureWhite.copy(alpha = 0.24f), CircleShape),
        contentAlignment = Alignment.Center
    ) {
        if (bitmap != null) {
            Image(
                bitmap = bitmap,
                contentDescription = "$name avatar",
                contentScale = ContentScale.Crop,
                modifier = Modifier.fillMaxSize()
            )
        } else {
            Text(
                text = initial,
                fontFamily = UiSansFontFamily,
                fontWeight = FontWeight.ExtraBold,
                fontSize = (size.value * 0.44f).sp,
                color = picoboomForegroundOn(fallbackColor)
            )
        }
    }
}
