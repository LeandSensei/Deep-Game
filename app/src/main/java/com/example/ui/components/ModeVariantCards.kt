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
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.BoxWithConstraints
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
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
import androidx.compose.foundation.pager.HorizontalPager
import androidx.compose.foundation.pager.rememberPagerState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.GenericShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.Text
import androidx.compose.material3.ripple
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.util.lerp
import kotlinx.coroutines.launch
import kotlin.math.absoluteValue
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
import androidx.compose.ui.hapticfeedback.HapticFeedbackType
import androidx.compose.ui.platform.LocalHapticFeedback
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.semantics.selected
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.compose.ui.graphics.Shadow
import androidx.compose.ui.text.TextStyle
import com.example.ui.theme.ComicInk
import com.example.ui.theme.JetInk
import com.example.ui.theme.NunitoFontFamily
import com.example.ui.theme.PicoCobalt
import com.example.ui.theme.PicoCrimsonSplash
import com.example.ui.theme.PicoElectricGreen
import com.example.ui.theme.PicoGold
import com.example.ui.theme.PicoHeadlineFontFamily
import com.example.ui.theme.PicoLime
import com.example.ui.theme.PicoMagenta
import com.example.ui.theme.PicoTangerine
import com.example.ui.theme.PicoTeal
import com.example.ui.theme.PicoViolet
import com.example.ui.theme.PicoboomTheme
import com.example.ui.theme.PureWhite
import com.example.ui.theme.RubikFontFamily
import com.example.ui.theme.UiSansFontFamily
import com.example.ui.theme.picoboomForegroundOn
import com.example.ui.theme.picoboomOutlineFor
import com.example.ui.theme.picoboomTextShadowOn
import kotlin.math.PI
import kotlin.math.cos
import kotlin.math.sin

private val VariantCardMinWidth = 248.dp
private val VariantCardMaxWidth = 340.dp
private val VariantCardHeight = 188.dp

private val VariantTrapezoidShape = GenericShape { size, _ ->
    val w = size.width
    val h = size.height
    val skew = w * 0.055f
    val r = h * 0.15f
    moveTo(r, skew * 0.45f)
    lineTo(w - r, 0f)
    quadraticTo(w, 0f, w, r)
    lineTo(w - skew * 0.35f, h - r)
    quadraticTo(w - skew * 0.35f, h, w - skew * 0.35f - r, h)
    lineTo(r + skew * 0.4f, h - skew * 0.25f)
    quadraticTo(0f, h - skew * 0.25f, 0f, h - skew * 0.25f - r)
    lineTo(0f, r + skew * 0.45f)
    quadraticTo(0f, skew * 0.45f, r, skew * 0.45f)
    close()
}

private fun isBrightVariantColor(color: Color): Boolean =
    color == PicoGold || color == PicoLime || color == PicoTeal || color == PicoElectricGreen

/**
 * Coverflow horizontal deck of Picoboom trapezoid variant cards:
 * - Centered active card dynamically scales up (1.06x), side cards scale down (0.88x) as you swipe
 * - Tapping the centered active card immediately launches that variant
 * - Tapping an off-center side card smoothly scrolls it into center focus.
 */
@Composable
fun VariantStickerCardDeck(
    modeKey: Any,
    variants: List<ModeVariantSpec>,
    selectedIndex: Int,
    onSelectVariant: (Int) -> Unit,
    onLaunchVariant: (ModeVariantSpec) -> Unit = {},
    hapticsEnabled: Boolean,
    modifier: Modifier = Modifier
) {
    val safeInitial = selectedIndex.coerceIn(0, (variants.size - 1).coerceAtLeast(0))
    val pagerState = rememberPagerState(
        initialPage = safeInitial,
        pageCount = { variants.size }
    )
    val scope = rememberCoroutineScope()

    val audio = com.example.audio.LocalPartyAudio.current

    LaunchedEffect(modeKey) {
        if (variants.isNotEmpty()) {
            pagerState.scrollToPage(0)
            onSelectVariant(0)
        }
    }
    LaunchedEffect(pagerState.currentPage, modeKey) {
        if (pagerState.currentPage in variants.indices && pagerState.currentPage != selectedIndex) {
            audio.playSfx(com.example.audio.SfxKind.VARIATION_SWIPE)
            onSelectVariant(pagerState.currentPage)
        }
    }

    BoxWithConstraints(
        modifier = modifier.fillMaxWidth(),
        contentAlignment = Alignment.Center
    ) {
        val cardWidth = (maxWidth * 0.78f).coerceIn(VariantCardMinWidth, VariantCardMaxWidth)
        val horizontalCenterPad = ((maxWidth - cardWidth) / 2).coerceAtLeast(24.dp)

        HorizontalPager(
            state = pagerState,
            contentPadding = PaddingValues(
                start = horizontalCenterPad,
                end = horizontalCenterPad,
                top = 22.dp,
                bottom = 16.dp
            ),
            pageSpacing = 14.dp,
            beyondViewportPageCount = 2,
            verticalAlignment = Alignment.CenterVertically,
            modifier = Modifier
                .fillMaxWidth()
                .testTag("variant_sticker_deck")
        ) { idx ->
            val variant = variants[idx]
            val pageOffset = ((pagerState.currentPage - idx) + pagerState.currentPageOffsetFraction)
                .absoluteValue
                .coerceIn(0f, 1f)
            val coverflowScale = lerp(1.08f, 0.86f, pageOffset)
            val coverflowAlpha = lerp(1.0f, 0.84f, pageOffset)
            val isCentered = idx == pagerState.currentPage

            Box(
                modifier = Modifier
                    .fillMaxWidth()
                    .graphicsLayer {
                        scaleX = coverflowScale
                        scaleY = coverflowScale
                        alpha = coverflowAlpha
                    },
                contentAlignment = Alignment.Center
            ) {
                VariantStickerCard(
                    variant = variant,
                    selected = isCentered,
                    cardWidth = cardWidth,
                    onClick = {
                        if (isCentered) {
                            audio.playSfx(com.example.audio.SfxKind.UI_TAP)
                            onLaunchVariant(variant)
                        } else {
                            audio.playSfx(com.example.audio.SfxKind.VARIATION_SWIPE)
                            onSelectVariant(idx)
                            scope.launch { pagerState.animateScrollToPage(idx) }
                        }
                    },
                    hapticsEnabled = hapticsEnabled
                )
            }
        }
    }
}

@Composable
fun VariantStickerCard(
    variant: ModeVariantSpec,
    selected: Boolean,
    onClick: () -> Unit,
    hapticsEnabled: Boolean,
    modifier: Modifier = Modifier,
    cardWidth: androidx.compose.ui.unit.Dp = VariantCardMinWidth
) {
    val themeColors = PicoboomTheme.colors
    val interactionSource = remember { MutableInteractionSource() }
    val isPressed by interactionSource.collectIsPressedAsState()
    val haptic = LocalHapticFeedback.current
    val pressScale by animateFloatAsState(
        targetValue = if (isPressed) 0.97f else 1f,
        animationSpec = spring(dampingRatio = Spring.DampingRatioMediumBouncy),
        label = "variantPressScale"
    )

    val cardShape = RoundedCornerShape(22.dp)
    val deeperColor = picoboomOutlineFor(variant.cardColor)
    val textInk = picoboomForegroundOn(variant.cardColor)
    val gradientBlend = if (textInk == PureWhite) 0.52f else 0.22f
    val bottomCardColor = Color(
        red = (variant.cardColor.red * (1f - gradientBlend) + deeperColor.red * gradientBlend).coerceIn(0f, 1f),
        green = (variant.cardColor.green * (1f - gradientBlend) + deeperColor.green * gradientBlend).coerceIn(0f, 1f),
        blue = (variant.cardColor.blue * (1f - gradientBlend) + deeperColor.blue * gradientBlend).coerceIn(0f, 1f),
        alpha = 1f
    )
    val lipDp by animateDpAsState(
        targetValue = if (isPressed) 2.dp else 6.dp,
        animationSpec = spring(stiffness = Spring.StiffnessHigh),
        label = "variantLipDp"
    )
    val topOffsetDp by animateDpAsState(
        targetValue = if (isPressed) 4.dp else 0.dp,
        animationSpec = spring(stiffness = Spring.StiffnessHigh),
        label = "variantTopOffsetDp"
    )
    val cardBrush = remember(variant.cardColor, bottomCardColor) {
        Brush.verticalGradient(
            0.0f to variant.cardColor,
            0.45f to bottomCardColor,
            1.0f to bottomCardColor
        )
    }
    val sheenPath = remember { Path() }

    Box(
        modifier = modifier
            .graphicsLayer {
                scaleX = pressScale
                scaleY = pressScale
            }
            .width(cardWidth)
            .heightIn(min = VariantCardHeight)
            .padding(top = topOffsetDp)
            .background(ComicInk, cardShape)
            .padding(bottom = lipDp)
            .testTag("variant_card_${variant.id}")
    ) {
        Box(
            modifier = Modifier
                .fillMaxWidth()
                .heightIn(min = VariantCardHeight - 6.dp)
                .clip(cardShape)
                .background(cardBrush, cardShape)
                .border(if (selected) 3.dp else 2.5.dp, ComicInk, cardShape)
                .semantics(mergeDescendants = true) {
                    this.selected = selected
                }
                .clickable(
                    interactionSource = interactionSource,
                    indication = ripple(color = textInk.copy(alpha = 0.22f)),
                    role = Role.Button,
                    onClickLabel = if (selected) "Play ${variant.title}" else "Select ${variant.title}",
                    onClick = {
                        if (hapticsEnabled) haptic.performHapticFeedback(HapticFeedbackType.TextHandleMove)
                        onClick()
                    }
                )
        ) {
            // Crisp top-edge highlight + sweeping diagonal comic sheen inside card
            Canvas(modifier = Modifier.matchParentSize()) {
                val w = size.width
                val h = size.height
                drawRect(
                    color = PureWhite.copy(alpha = 0.22f),
                    topLeft = Offset.Zero,
                    size = Size(w, 4.dp.toPx())
                )
                sheenPath.reset()
                sheenPath.moveTo(w * 0.56f, 0f)
                sheenPath.quadraticTo(w * 0.40f, h * 0.55f, w * 0.78f, h)
                sheenPath.lineTo(w, h)
                sheenPath.lineTo(w, 0f)
                sheenPath.close()
                drawPath(sheenPath, PureWhite.copy(alpha = 0.12f))
            }

            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 18.dp, vertical = 14.dp),
                verticalArrangement = Arrangement.SpaceBetween
            ) {
                // Dedicated non-overlapping top header row for the die-cut comic sticker
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.Top
                ) {
                    Box(
                        modifier = Modifier
                            .size(58.dp)
                            .clip(CircleShape)
                            .background(PureWhite.copy(alpha = 0.22f)),
                        contentAlignment = Alignment.Center
                    ) {
                        ComicVariantPropArt(
                            propKind = variant.propKind,
                            modifier = Modifier.size(54.dp)
                        )
                    }

                    if (selected) {
                        Box(
                            modifier = Modifier
                                .clip(RoundedCornerShape(50))
                                .background(ComicInk)
                                .border(1.5.dp, PureWhite.copy(alpha = 0.85f), RoundedCornerShape(50))
                                .padding(horizontal = 10.dp, vertical = 4.dp)
                        ) {
                            Text(
                                text = "TAP TO PLAY",
                                fontFamily = UiSansFontFamily,
                                fontWeight = FontWeight.ExtraBold,
                                fontSize = 10.sp,
                                letterSpacing = 0.5.sp,
                                color = PureWhite
                            )
                        }
                    }
                }

                Spacer(modifier = Modifier.height(10.dp))

                Column(modifier = Modifier.fillMaxWidth()) {
                    Text(
                        text = variant.title.uppercase(),
                        fontFamily = PicoHeadlineFontFamily,
                        fontWeight = FontWeight.Normal,
                        fontSize = 22.sp,
                        lineHeight = 25.sp,
                        letterSpacing = (-0.4).sp,
                        color = textInk,
                        maxLines = 2,
                        overflow = TextOverflow.Ellipsis
                    )
                    Spacer(modifier = Modifier.height(4.dp))
                    Text(
                        text = variant.subtitle,
                        fontFamily = UiSansFontFamily,
                        fontWeight = FontWeight.SemiBold,
                        fontSize = 13.5.sp,
                        lineHeight = 18.sp,
                        color = textInk.copy(alpha = 0.92f),
                        maxLines = 2,
                        overflow = TextOverflow.Ellipsis
                    )
                }
            }
        }
    }
}

/**
 * Draws a borderless die-cut comic sticker prop:
 * First pass renders a thick pure-white (#FFFFFF) outer die-cut sticker contour hugging the prop's exact shape,
 * second pass renders crisp #0A0A0C ink outlines + glossy vibrant comic fills.
 * Every single VariantPropKind (all 33 values) has its own unique custom vector illustration.
 */
@Composable
private fun ComicVariantPropArt(
    propKind: VariantPropKind,
    modifier: Modifier = Modifier
) {
    Canvas(modifier = modifier) {
        val w = size.width
        val h = size.height
        val haloStroke = Stroke(width = w * 0.21f, cap = StrokeCap.Round, join = StrokeJoin.Round)
        val inkStroke = Stroke(width = w * 0.085f, cap = StrokeCap.Round, join = StrokeJoin.Round)

        // Pass 1: Thick white outer die-cut sticker contour following the exact prop silhouette
        drawPropShape(propKind, w, h, haloPass = true, haloStroke = haloStroke, inkStroke = inkStroke)
        // Pass 2: Vibrant comic fills + crisp #0A0A0C black ink outlines
        drawPropShape(propKind, w, h, haloPass = false, haloStroke = haloStroke, inkStroke = inkStroke)
    }
}

private fun DrawScope.stickerRoundRect(
    fill: Color,
    topLeft: Offset,
    size: Size,
    corner: CornerRadius,
    haloPass: Boolean,
    haloStroke: Stroke,
    inkStroke: Stroke
) {
    if (haloPass) {
        drawRoundRect(PureWhite, topLeft, size, corner)
        drawRoundRect(PureWhite, topLeft, size, corner, style = haloStroke)
    } else {
        drawRoundRect(fill, topLeft, size, corner)
        drawRoundRect(JetInk, topLeft, size, corner, style = inkStroke)
    }
}

private fun DrawScope.stickerCircle(
    fill: Color,
    radius: Float,
    center: Offset,
    haloPass: Boolean,
    haloStroke: Stroke,
    inkStroke: Stroke
) {
    if (haloPass) {
        drawCircle(PureWhite, radius, center)
        drawCircle(PureWhite, radius, center, style = haloStroke)
    } else {
        drawCircle(fill, radius, center)
        drawCircle(JetInk, radius, center, style = inkStroke)
    }
}

private fun DrawScope.stickerPath(
    path: Path,
    fill: Color,
    haloPass: Boolean,
    haloStroke: Stroke,
    inkStroke: Stroke
) {
    if (haloPass) {
        drawPath(path, PureWhite)
        drawPath(path, PureWhite, style = haloStroke)
    } else {
        drawPath(path, fill)
        drawPath(path, JetInk, style = inkStroke)
    }
}

private fun DrawScope.drawPropShape(
    propKind: VariantPropKind,
    w: Float,
    h: Float,
    haloPass: Boolean,
    haloStroke: Stroke,
    inkStroke: Stroke
) {
    when (propKind) {
        VariantPropKind.CARDS_FAN -> {
            // Fanned Truth & Dare playing cards
            rotate(-16f, Offset(w * 0.42f, h * 0.56f)) {
                stickerRoundRect(PicoCobalt, Offset(w * 0.16f, h * 0.20f), Size(w * 0.44f, h * 0.60f), CornerRadius(w * 0.10f), haloPass, haloStroke, inkStroke)
            }
            rotate(12f, Offset(w * 0.58f, h * 0.54f)) {
                stickerRoundRect(PicoGold, Offset(w * 0.36f, h * 0.16f), Size(w * 0.46f, h * 0.62f), CornerRadius(w * 0.10f), haloPass, haloStroke, inkStroke)
                if (!haloPass) {
                    drawCircle(PicoMagenta, w * 0.085f, Offset(w * 0.59f, h * 0.47f))
                }
            }
        }

        VariantPropKind.CUSTOM_DECK_BOX -> {
            // Open custom deck box with bright pencil sticking out
            rotate(18f, Offset(w * 0.66f, h * 0.28f)) {
                stickerRoundRect(PicoGold, Offset(w * 0.58f, h * 0.10f), Size(w * 0.14f, h * 0.42f), CornerRadius(w * 0.04f), haloPass, haloStroke, inkStroke)
            }
            stickerRoundRect(PicoMagenta, Offset(w * 0.18f, h * 0.34f), Size(w * 0.60f, h * 0.48f), CornerRadius(w * 0.12f), haloPass, haloStroke, inkStroke)
            if (!haloPass) {
                drawRoundRect(PureWhite, Offset(w * 0.28f, h * 0.46f), Size(w * 0.40f, h * 0.14f), CornerRadius(w * 0.05f))
                drawCircle(PicoLime, w * 0.06f, Offset(w * 0.36f, h * 0.68f))
                drawCircle(PicoGold, w * 0.06f, Offset(w * 0.58f, h * 0.68f))
            }
        }

        VariantPropKind.DIAL_GAUGE -> {
            // Classic 180-degree Wavelength speedometer dial
            val tl = Offset(w * 0.10f, h * 0.26f)
            val sz = Size(w * 0.80f, h * 0.80f)
            if (haloPass) {
                drawArc(PureWhite, 180f, 180f, true, tl, sz)
                drawArc(PureWhite, 180f, 180f, true, tl, sz, style = haloStroke)
            } else {
                drawArc(PureWhite, 180f, 180f, true, tl, sz)
                drawArc(PicoTeal, 202f, 136f, true, tl, sz)
                drawArc(PicoMagenta, 232f, 76f, true, tl, sz)
                drawArc(PicoGold, 255f, 30f, true, tl, sz)
                drawArc(JetInk, 180f, 180f, true, tl, sz, style = inkStroke)
                drawLine(JetInk, Offset(w * 0.50f, h * 0.66f), Offset(w * 0.69f, h * 0.34f), strokeWidth = w * 0.085f, cap = StrokeCap.Round)
                drawCircle(PicoCrimsonSplash, w * 0.08f, Offset(w * 0.50f, h * 0.66f))
            }
        }

        VariantPropKind.TROPHY_STAR -> {
            // Golden championship trophy cup
            val cup = Path().apply {
                moveTo(w * 0.24f, h * 0.18f)
                lineTo(w * 0.76f, h * 0.18f)
                quadraticTo(w * 0.74f, h * 0.56f, w * 0.50f, h * 0.62f)
                quadraticTo(w * 0.26f, h * 0.56f, w * 0.24f, h * 0.18f)
                close()
            }
            stickerPath(cup, PicoGold, haloPass, haloStroke, inkStroke)
            stickerRoundRect(PicoTangerine, Offset(w * 0.34f, h * 0.66f), Size(w * 0.32f, h * 0.16f), CornerRadius(w * 0.06f), haloPass, haloStroke, inkStroke)
            if (!haloPass) {
                drawStarShape(Offset(w * 0.50f, h * 0.38f), w * 0.14f, PureWhite, inkStroke)
            }
        }

        VariantPropKind.PHONE_FILTER -> {
            // Smartphone with vibrant green check filter badge
            stickerRoundRect(PicoCobalt, Offset(w * 0.24f, h * 0.14f), Size(w * 0.44f, h * 0.72f), CornerRadius(w * 0.11f), haloPass, haloStroke, inkStroke)
            stickerCircle(PicoElectricGreen, w * 0.17f, Offset(w * 0.68f, h * 0.66f), haloPass, haloStroke, inkStroke)
            if (!haloPass) {
                drawRoundRect(PureWhite, Offset(w * 0.31f, h * 0.24f), Size(w * 0.30f, h * 0.46f), CornerRadius(w * 0.05f))
                val chk = Path().apply {
                    moveTo(w * 0.60f, h * 0.66f); lineTo(w * 0.66f, h * 0.72f); lineTo(w * 0.77f, h * 0.59f)
                }
                drawPath(chk, PureWhite, style = Stroke(w * 0.07f, cap = StrokeCap.Round, join = StrokeJoin.Round))
            }
        }

        VariantPropKind.PAPER_CARD -> {
            // Crisp tabletop clue notepad with magenta pen
            stickerRoundRect(PureWhite, Offset(w * 0.16f, h * 0.20f), Size(w * 0.58f, h * 0.62f), CornerRadius(w * 0.10f), haloPass, haloStroke, inkStroke)
            rotate(32f, Offset(w * 0.70f, h * 0.56f)) {
                stickerRoundRect(PicoMagenta, Offset(w * 0.62f, h * 0.26f), Size(w * 0.15f, h * 0.54f), CornerRadius(w * 0.06f), haloPass, haloStroke, inkStroke)
            }
            if (!haloPass) {
                drawLine(PicoCobalt, Offset(w * 0.25f, h * 0.36f), Offset(w * 0.56f, h * 0.36f), strokeWidth = w * 0.06f, cap = StrokeCap.Round)
                drawLine(PicoTeal, Offset(w * 0.25f, h * 0.50f), Offset(w * 0.52f, h * 0.50f), strokeWidth = w * 0.06f, cap = StrokeCap.Round)
                drawLine(PicoGold, Offset(w * 0.25f, h * 0.64f), Offset(w * 0.46f, h * 0.64f), strokeWidth = w * 0.06f, cap = StrokeCap.Round)
            }
        }

        VariantPropKind.MASK_STACK -> {
            // Twin theater drama masks
            rotate(-12f, Offset(w * 0.38f, h * 0.48f)) {
                stickerRoundRect(PicoViolet, Offset(w * 0.14f, h * 0.20f), Size(w * 0.46f, h * 0.54f), CornerRadius(w * 0.18f), haloPass, haloStroke, inkStroke)
            }
            rotate(10f, Offset(w * 0.62f, h * 0.54f)) {
                stickerRoundRect(PureWhite, Offset(w * 0.36f, h * 0.24f), Size(w * 0.48f, h * 0.54f), CornerRadius(w * 0.18f), haloPass, haloStroke, inkStroke)
                if (!haloPass) {
                    drawRoundRect(JetInk, Offset(w * 0.44f, h * 0.38f), Size(w * 0.32f, h * 0.15f), CornerRadius(w * 0.07f))
                    drawCircle(PureWhite, w * 0.04f, Offset(w * 0.52f, h * 0.455f))
                    drawCircle(PureWhite, w * 0.04f, Offset(w * 0.68f, h * 0.455f))
                }
            }
        }

        VariantPropKind.STOPWATCH_BOLT -> {
            // Racing stopwatch with lightning sprint hand
            stickerRoundRect(PicoMagenta, Offset(w * 0.40f, h * 0.10f), Size(w * 0.20f, h * 0.14f), CornerRadius(w * 0.05f), haloPass, haloStroke, inkStroke)
            stickerCircle(PicoGold, w * 0.33f, Offset(w * 0.50f, h * 0.55f), haloPass, haloStroke, inkStroke)
            if (!haloPass) {
                drawCircle(PureWhite, w * 0.24f, Offset(w * 0.50f, h * 0.55f))
                val bolt = Path().apply {
                    moveTo(w * 0.54f, h * 0.36f); lineTo(w * 0.41f, h * 0.56f)
                    lineTo(w * 0.54f, h * 0.56f); lineTo(w * 0.44f, h * 0.74f)
                }
                drawPath(bolt, PicoMagenta, style = Stroke(w * 0.085f, cap = StrokeCap.Round, join = StrokeJoin.Round))
            }
        }

        VariantPropKind.SKETCHBOOK_BRUSH -> {
            // Artist sketchbook + paintbrush swoosh
            stickerRoundRect(PureWhite, Offset(w * 0.14f, h * 0.24f), Size(w * 0.62f, h * 0.56f), CornerRadius(w * 0.12f), haloPass, haloStroke, inkStroke)
            rotate(-38f, Offset(w * 0.64f, h * 0.42f)) {
                stickerRoundRect(PicoTangerine, Offset(w * 0.56f, h * 0.12f), Size(w * 0.16f, h * 0.54f), CornerRadius(w * 0.07f), haloPass, haloStroke, inkStroke)
            }
            if (!haloPass) {
                val strokeWave = Path().apply {
                    moveTo(w * 0.24f, h * 0.62f)
                    quadraticTo(w * 0.40f, h * 0.38f, w * 0.58f, h * 0.62f)
                }
                drawPath(strokeWave, PicoMagenta, style = Stroke(w * 0.09f, cap = StrokeCap.Round))
            }
        }

        VariantPropKind.WIFI_SYNC_PHONES -> {
            // Twin synced phones with glowing Wi-Fi pulse
            rotate(-10f, Offset(w * 0.34f, h * 0.56f)) {
                stickerRoundRect(PicoCobalt, Offset(w * 0.16f, h * 0.26f), Size(w * 0.36f, h * 0.58f), CornerRadius(w * 0.09f), haloPass, haloStroke, inkStroke)
            }
            rotate(10f, Offset(w * 0.66f, h * 0.56f)) {
                stickerRoundRect(PicoTeal, Offset(w * 0.48f, h * 0.26f), Size(w * 0.36f, h * 0.58f), CornerRadius(w * 0.09f), haloPass, haloStroke, inkStroke)
            }
            stickerCircle(PicoElectricGreen, w * 0.14f, Offset(w * 0.50f, h * 0.24f), haloPass, haloStroke, inkStroke)
            if (!haloPass) {
                drawArc(PureWhite, 215f, 110f, false, Offset(w * 0.39f, h * 0.16f), Size(w * 0.22f, h * 0.22f), style = Stroke(w * 0.055f, cap = StrokeCap.Round))
            }
        }

        VariantPropKind.CIPHER_RADIO -> {
            // Retro spy walkie-talkie with glowing antenna
            stickerRoundRect(PicoGold, Offset(w * 0.26f, h * 0.10f), Size(w * 0.12f, h * 0.24f), CornerRadius(w * 0.05f), haloPass, haloStroke, inkStroke)
            stickerRoundRect(PicoTeal, Offset(w * 0.20f, h * 0.26f), Size(w * 0.60f, h * 0.60f), CornerRadius(w * 0.14f), haloPass, haloStroke, inkStroke)
            if (!haloPass) {
                drawRoundRect(JetInk, Offset(w * 0.29f, h * 0.36f), Size(w * 0.42f, h * 0.20f), CornerRadius(w * 0.06f))
                drawCircle(PicoLime, w * 0.055f, Offset(w * 0.38f, h * 0.46f))
                drawCircle(PicoGold, w * 0.055f, Offset(w * 0.50f, h * 0.46f))
                drawCircle(PicoMagenta, w * 0.055f, Offset(w * 0.62f, h * 0.46f))
            }
        }

        VariantPropKind.LOCK_SCREEN -> {
            // Private-screen padlock sticker
            if (haloPass) {
                drawArc(PureWhite, 180f, 180f, false, Offset(w * 0.30f, h * 0.14f), Size(w * 0.40f, h * 0.40f), style = Stroke(w * 0.26f, cap = StrokeCap.Round))
            } else {
                drawArc(JetInk, 180f, 180f, false, Offset(w * 0.30f, h * 0.14f), Size(w * 0.40f, h * 0.40f), style = Stroke(w * 0.14f, cap = StrokeCap.Round))
                drawArc(PicoGold, 180f, 180f, false, Offset(w * 0.30f, h * 0.14f), Size(w * 0.40f, h * 0.40f), style = Stroke(w * 0.07f, cap = StrokeCap.Round))
            }
            stickerRoundRect(PicoViolet, Offset(w * 0.20f, h * 0.38f), Size(w * 0.60f, h * 0.46f), CornerRadius(w * 0.13f), haloPass, haloStroke, inkStroke)
            if (!haloPass) {
                drawCircle(PicoGold, w * 0.085f, Offset(w * 0.50f, h * 0.58f))
                drawRoundRect(PicoGold, Offset(w * 0.465f, h * 0.62f), Size(w * 0.07f, h * 0.14f), CornerRadius(w * 0.03f))
            }
        }

        VariantPropKind.COUNCIL_SCROLL -> {
            // Wax-sealed royal council decree scroll
            stickerRoundRect(PureWhite, Offset(w * 0.18f, h * 0.20f), Size(w * 0.64f, h * 0.58f), CornerRadius(w * 0.10f), haloPass, haloStroke, inkStroke)
            stickerCircle(PicoCrimsonSplash, w * 0.16f, Offset(w * 0.66f, h * 0.68f), haloPass, haloStroke, inkStroke)
            if (!haloPass) {
                drawLine(PicoTangerine, Offset(w * 0.28f, h * 0.36f), Offset(w * 0.68f, h * 0.36f), strokeWidth = w * 0.065f, cap = StrokeCap.Round)
                drawLine(JetInk, Offset(w * 0.28f, h * 0.50f), Offset(w * 0.58f, h * 0.50f), strokeWidth = w * 0.055f, cap = StrokeCap.Round)
                drawStarShape(Offset(w * 0.66f, h * 0.68f), w * 0.09f, PicoGold, inkStroke)
            }
        }

        VariantPropKind.CROWD_HOODS -> {
            // Secret council trio of hooded cloaks
            val leftHood = Path().apply {
                moveTo(w * 0.12f, h * 0.78f); quadraticTo(w * 0.28f, h * 0.24f, w * 0.44f, h * 0.78f); close()
            }
            val rightHood = Path().apply {
                moveTo(w * 0.56f, h * 0.78f); quadraticTo(w * 0.72f, h * 0.24f, w * 0.88f, h * 0.78f); close()
            }
            val midHood = Path().apply {
                moveTo(w * 0.28f, h * 0.84f); quadraticTo(w * 0.50f, h * 0.14f, w * 0.72f, h * 0.84f); close()
            }
            stickerPath(leftHood, PicoViolet, haloPass, haloStroke, inkStroke)
            stickerPath(rightHood, PicoCobalt, haloPass, haloStroke, inkStroke)
            stickerPath(midHood, PicoTangerine, haloPass, haloStroke, inkStroke)
            if (!haloPass) {
                drawRoundRect(JetInk, Offset(w * 0.39f, h * 0.46f), Size(w * 0.22f, h * 0.11f), CornerRadius(w * 0.05f))
                drawCircle(PureWhite, w * 0.03f, Offset(w * 0.46f, h * 0.515f))
                drawCircle(PureWhite, w * 0.03f, Offset(w * 0.54f, h * 0.515f))
            }
        }

        VariantPropKind.MAGNIFIER_BADGE -> {
            // Detective magnifying glass
            if (haloPass) {
                drawLine(PureWhite, Offset(w * 0.56f, h * 0.56f), Offset(w * 0.82f, h * 0.82f), strokeWidth = w * 0.28f, cap = StrokeCap.Round)
            } else {
                drawLine(JetInk, Offset(w * 0.56f, h * 0.56f), Offset(w * 0.82f, h * 0.82f), strokeWidth = w * 0.19f, cap = StrokeCap.Round)
                drawLine(PicoGold, Offset(w * 0.56f, h * 0.56f), Offset(w * 0.82f, h * 0.82f), strokeWidth = w * 0.10f, cap = StrokeCap.Round)
            }
            stickerCircle(PicoTeal, w * 0.26f, Offset(w * 0.42f, h * 0.42f), haloPass, haloStroke, inkStroke)
            if (!haloPass) {
                drawArc(PureWhite, 200f, 75f, false, Offset(w * 0.24f, h * 0.24f), Size(w * 0.36f, h * 0.36f), style = Stroke(w * 0.06f, cap = StrokeCap.Round))
            }
        }

        VariantPropKind.DIAMOND_HEIST -> {
            // Sparkling faceted heist diamond
            val gem = Path().apply {
                moveTo(w * 0.28f, h * 0.22f)
                lineTo(w * 0.72f, h * 0.22f)
                lineTo(w * 0.86f, h * 0.44f)
                lineTo(w * 0.50f, h * 0.84f)
                lineTo(w * 0.14f, h * 0.44f)
                close()
            }
            stickerPath(gem, PicoTeal, haloPass, haloStroke, inkStroke)
            if (!haloPass) {
                drawLine(PureWhite.copy(alpha = 0.85f), Offset(w * 0.18f, h * 0.44f), Offset(w * 0.82f, h * 0.44f), strokeWidth = w * 0.055f)
                drawLine(PureWhite.copy(alpha = 0.75f), Offset(w * 0.36f, h * 0.24f), Offset(w * 0.50f, h * 0.80f), strokeWidth = w * 0.045f)
                drawLine(PureWhite.copy(alpha = 0.75f), Offset(w * 0.64f, h * 0.24f), Offset(w * 0.50f, h * 0.80f), strokeWidth = w * 0.045f)
            }
        }

        VariantPropKind.CLOVER_TILE -> {
            // Iconic 4-leaf lucky clover
            val leaves = listOf(
                Offset(w * 0.35f, h * 0.35f), Offset(w * 0.65f, h * 0.35f),
                Offset(w * 0.35f, h * 0.65f), Offset(w * 0.65f, h * 0.65f)
            )
            leaves.forEach { c -> stickerCircle(PicoLime, w * 0.20f, c, haloPass, haloStroke, inkStroke) }
            if (!haloPass) {
                drawCircle(PicoTeal, w * 0.12f, Offset(w * 0.50f, h * 0.50f))
                drawCircle(JetInk, w * 0.12f, Offset(w * 0.50f, h * 0.50f), style = Stroke(w * 0.05f))
            }
        }

        VariantPropKind.LANTERN_STACK -> {
            // Warm glowing paper lantern
            stickerRoundRect(PicoMagenta, Offset(w * 0.32f, h * 0.14f), Size(w * 0.36f, h * 0.12f), CornerRadius(w * 0.05f), haloPass, haloStroke, inkStroke)
            stickerRoundRect(PicoGold, Offset(w * 0.20f, h * 0.24f), Size(w * 0.60f, h * 0.52f), CornerRadius(w * 0.24f), haloPass, haloStroke, inkStroke)
            stickerRoundRect(PicoMagenta, Offset(w * 0.30f, h * 0.74f), Size(w * 0.40f, h * 0.12f), CornerRadius(w * 0.05f), haloPass, haloStroke, inkStroke)
            if (!haloPass) {
                drawCircle(PureWhite.copy(alpha = 0.85f), w * 0.12f, Offset(w * 0.50f, h * 0.50f))
            }
        }

        VariantPropKind.DIAL_LEVELS -> {
            // 3 ascending depth bars (Levels 1-3)
            stickerRoundRect(PicoGold, Offset(w * 0.14f, h * 0.54f), Size(w * 0.20f, h * 0.30f), CornerRadius(w * 0.07f), haloPass, haloStroke, inkStroke)
            stickerRoundRect(PicoTangerine, Offset(w * 0.40f, h * 0.36f), Size(w * 0.20f, h * 0.48f), CornerRadius(w * 0.07f), haloPass, haloStroke, inkStroke)
            stickerRoundRect(PicoMagenta, Offset(w * 0.66f, h * 0.18f), Size(w * 0.20f, h * 0.66f), CornerRadius(w * 0.07f), haloPass, haloStroke, inkStroke)
        }

        VariantPropKind.HEART_CUP -> {
            // Cozy heart mug for Taglish heart-to-heart talks
            stickerCircle(PicoTangerine, w * 0.13f, Offset(w * 0.76f, h * 0.52f), haloPass, haloStroke, inkStroke)
            stickerRoundRect(PureWhite, Offset(w * 0.16f, h * 0.26f), Size(w * 0.58f, h * 0.54f), CornerRadius(w * 0.16f), haloPass, haloStroke, inkStroke)
            if (!haloPass) {
                val heart = Path().apply {
                    moveTo(w * 0.45f, h * 0.65f)
                    cubicTo(w * 0.26f, h * 0.52f, w * 0.30f, h * 0.36f, w * 0.45f, h * 0.46f)
                    cubicTo(w * 0.60f, h * 0.36f, w * 0.64f, h * 0.52f, w * 0.45f, h * 0.65f)
                    close()
                }
                drawPath(heart, PicoCrimsonSplash)
            }
        }

        VariantPropKind.MIC_RIBBON -> {
            // Stage comedy/hugot microphone
            stickerRoundRect(PicoViolet, Offset(w * 0.40f, h * 0.54f), Size(w * 0.20f, h * 0.32f), CornerRadius(w * 0.08f), haloPass, haloStroke, inkStroke)
            stickerCircle(PicoMagenta, w * 0.24f, Offset(w * 0.50f, h * 0.36f), haloPass, haloStroke, inkStroke)
            if (!haloPass) {
                drawLine(PicoGold, Offset(w * 0.28f, h * 0.36f), Offset(w * 0.72f, h * 0.36f), strokeWidth = w * 0.075f, cap = StrokeCap.Round)
                drawCircle(PureWhite.copy(alpha = 0.7f), w * 0.05f, Offset(w * 0.42f, h * 0.26f))
            }
        }

        VariantPropKind.GLOBE_DECK -> {
            // International globe icon
            stickerCircle(PicoCobalt, w * 0.34f, Offset(w * 0.50f, h * 0.50f), haloPass, haloStroke, inkStroke)
            if (!haloPass) {
                drawCircle(PicoLime, w * 0.13f, Offset(w * 0.38f, h * 0.42f))
                drawCircle(PicoLime, w * 0.11f, Offset(w * 0.61f, h * 0.58f))
                drawOval(JetInk, Offset(w * 0.34f, h * 0.17f), Size(w * 0.32f, h * 0.66f), style = Stroke(w * 0.045f))
                drawLine(JetInk, Offset(w * 0.18f, h * 0.50f), Offset(w * 0.82f, h * 0.50f), strokeWidth = w * 0.045f)
            }
        }

        VariantPropKind.GOLD_COIN -> {
            // Glossy spinning gold flip coin
            stickerCircle(PicoGold, w * 0.35f, Offset(w * 0.50f, h * 0.50f), haloPass, haloStroke, inkStroke)
            if (!haloPass) {
                drawCircle(PicoTangerine, w * 0.25f, Offset(w * 0.50f, h * 0.50f), style = Stroke(w * 0.05f))
                drawStarShape(Offset(w * 0.50f, h * 0.50f), w * 0.17f, PureWhite, inkStroke)
            }
        }

        VariantPropKind.BOLT_STAKES -> {
            // High-stakes jagged electric lightning bolt
            val bolt = Path().apply {
                moveTo(w * 0.58f, h * 0.12f)
                lineTo(w * 0.24f, h * 0.54f)
                lineTo(w * 0.48f, h * 0.54f)
                lineTo(w * 0.38f, h * 0.88f)
                lineTo(w * 0.76f, h * 0.44f)
                lineTo(w * 0.52f, h * 0.44f)
                close()
            }
            stickerPath(bolt, PicoGold, haloPass, haloStroke, inkStroke)
        }

        VariantPropKind.TAP_ARROWS -> {
            // Left-Pass (crimson) & Right-Got-It (green) split arrows
            val leftArr = Path().apply {
                moveTo(w * 0.12f, h * 0.50f); lineTo(w * 0.44f, h * 0.24f)
                lineTo(w * 0.44f, h * 0.76f); close()
            }
            val rightArr = Path().apply {
                moveTo(w * 0.88f, h * 0.50f); lineTo(w * 0.56f, h * 0.24f)
                lineTo(w * 0.56f, h * 0.76f); close()
            }
            stickerPath(leftArr, PicoCrimsonSplash, haloPass, haloStroke, inkStroke)
            stickerPath(rightArr, PicoElectricGreen, haloPass, haloStroke, inkStroke)
        }

        VariantPropKind.TILT_HEADSET -> {
            // Tilted forehead charades phone with motion arcs
            rotate(-18f, Offset(w * 0.50f, h * 0.52f)) {
                stickerRoundRect(PicoCobalt, Offset(w * 0.16f, h * 0.28f), Size(w * 0.68f, h * 0.44f), CornerRadius(w * 0.12f), haloPass, haloStroke, inkStroke)
                if (!haloPass) {
                    drawRoundRect(PureWhite, Offset(w * 0.24f, h * 0.36f), Size(w * 0.52f, h * 0.28f), CornerRadius(w * 0.06f))
                    drawCircle(PicoGold, w * 0.06f, Offset(w * 0.50f, h * 0.50f))
                }
            }
        }

        VariantPropKind.JESTER_BELL -> {
            // Comedy God 3-prong jester crown with gold bells
            val hat = Path().apply {
                moveTo(w * 0.18f, h * 0.74f)
                lineTo(w * 0.16f, h * 0.34f)
                lineTo(w * 0.38f, h * 0.50f)
                lineTo(w * 0.50f, h * 0.20f)
                lineTo(w * 0.62f, h * 0.50f)
                lineTo(w * 0.84f, h * 0.34f)
                lineTo(w * 0.82f, h * 0.74f)
                close()
            }
            stickerPath(hat, PicoMagenta, haloPass, haloStroke, inkStroke)
            stickerCircle(PicoGold, w * 0.09f, Offset(w * 0.16f, h * 0.30f), haloPass, haloStroke, inkStroke)
            stickerCircle(PicoGold, w * 0.09f, Offset(w * 0.50f, h * 0.18f), haloPass, haloStroke, inkStroke)
            stickerCircle(PicoGold, w * 0.09f, Offset(w * 0.84f, h * 0.30f), haloPass, haloStroke, inkStroke)
        }

        VariantPropKind.LIGHTNING_DECK -> {
            // Quick-prompt spark card stack
            stickerRoundRect(PicoViolet, Offset(w * 0.20f, h * 0.18f), Size(w * 0.56f, h * 0.64f), CornerRadius(w * 0.12f), haloPass, haloStroke, inkStroke)
            if (!haloPass) {
                val bolt = Path().apply {
                    moveTo(w * 0.54f, h * 0.28f); lineTo(w * 0.38f, h * 0.52f)
                    lineTo(w * 0.52f, h * 0.52f); lineTo(w * 0.42f, h * 0.74f)
                }
                drawPath(bolt, PicoGold, style = Stroke(w * 0.09f, cap = StrokeCap.Round, join = StrokeJoin.Round))
            }
        }

        VariantPropKind.SHIELD_BALLOT -> {
            // Secret-vote privacy shield badge
            val shield = Path().apply {
                moveTo(w * 0.50f, h * 0.14f)
                lineTo(w * 0.82f, h * 0.28f)
                lineTo(w * 0.78f, h * 0.58f)
                quadraticTo(w * 0.70f, h * 0.78f, w * 0.50f, h * 0.88f)
                quadraticTo(w * 0.30f, h * 0.78f, w * 0.22f, h * 0.58f)
                lineTo(w * 0.18f, h * 0.28f)
                close()
            }
            stickerPath(shield, PicoTeal, haloPass, haloStroke, inkStroke)
            if (!haloPass) {
                val chk = Path().apply {
                    moveTo(w * 0.36f, h * 0.52f); lineTo(w * 0.47f, h * 0.63f); lineTo(w * 0.66f, h * 0.40f)
                }
                drawPath(chk, PureWhite, style = Stroke(w * 0.09f, cap = StrokeCap.Round, join = StrokeJoin.Round))
            }
        }

        VariantPropKind.SPY_GRID -> {
            // Codenames red-vs-blue tactical spy board
            stickerRoundRect(JetInk, Offset(w * 0.16f, h * 0.18f), Size(w * 0.68f, h * 0.64f), CornerRadius(w * 0.13f), haloPass, haloStroke, inkStroke)
            if (!haloPass) {
                drawRoundRect(PicoCrimsonSplash, Offset(w * 0.24f, h * 0.27f), Size(w * 0.23f, h * 0.20f), CornerRadius(w * 0.04f))
                drawRoundRect(PicoCobalt, Offset(w * 0.53f, h * 0.27f), Size(w * 0.23f, h * 0.20f), CornerRadius(w * 0.04f))
                drawRoundRect(PicoCobalt, Offset(w * 0.24f, h * 0.53f), Size(w * 0.23f, h * 0.20f), CornerRadius(w * 0.04f))
                drawRoundRect(PicoGold, Offset(w * 0.53f, h * 0.53f), Size(w * 0.23f, h * 0.20f), CornerRadius(w * 0.04f))
            }
        }

        VariantPropKind.WORD_BANK_TRAY -> {
            // Custom word-bank letter tiles
            rotate(-8f, Offset(w * 0.36f, h * 0.50f)) {
                stickerRoundRect(PicoGold, Offset(w * 0.16f, h * 0.26f), Size(w * 0.42f, h * 0.48f), CornerRadius(w * 0.10f), haloPass, haloStroke, inkStroke)
            }
            rotate(10f, Offset(w * 0.64f, h * 0.52f)) {
                stickerRoundRect(PureWhite, Offset(w * 0.42f, h * 0.28f), Size(w * 0.42f, h * 0.48f), CornerRadius(w * 0.10f), haloPass, haloStroke, inkStroke)
                if (!haloPass) {
                    drawLine(PicoMagenta, Offset(w * 0.52f, h * 0.44f), Offset(w * 0.74f, h * 0.44f), strokeWidth = w * 0.07f, cap = StrokeCap.Round)
                    drawLine(PicoCobalt, Offset(w * 0.52f, h * 0.58f), Offset(w * 0.70f, h * 0.58f), strokeWidth = w * 0.07f, cap = StrokeCap.Round)
                }
            }
        }

        VariantPropKind.EYE_DOMINO -> {
            // Insider black visor domino mask with crisp white eyes
            stickerRoundRect(JetInk, Offset(w * 0.12f, h * 0.30f), Size(w * 0.76f, h * 0.40f), CornerRadius(w * 0.20f), haloPass, haloStroke, inkStroke)
            if (!haloPass) {
                drawCircle(PureWhite, w * 0.095f, Offset(w * 0.35f, h * 0.50f))
                val wink = Path().apply {
                    moveTo(w * 0.72f, h * 0.42f); lineTo(w * 0.58f, h * 0.50f); lineTo(w * 0.72f, h * 0.58f)
                }
                drawPath(wink, PureWhite, style = Stroke(w * 0.075f, cap = StrokeCap.Round, join = StrokeJoin.Round))
            }
        }

        VariantPropKind.SHADOW_FLAME -> {
            // Insider Black crimson-violet shadow flame
            val flame = Path().apply {
                moveTo(w * 0.50f, h * 0.12f)
                cubicTo(w * 0.80f, h * 0.36f, w * 0.84f, h * 0.76f, w * 0.50f, h * 0.86f)
                cubicTo(w * 0.16f, h * 0.76f, w * 0.20f, h * 0.38f, w * 0.50f, h * 0.12f)
                close()
            }
            stickerPath(flame, PicoCrimsonSplash, haloPass, haloStroke, inkStroke)
            if (!haloPass) {
                val inner = Path().apply {
                    moveTo(w * 0.50f, h * 0.42f)
                    cubicTo(w * 0.65f, h * 0.56f, w * 0.64f, h * 0.76f, w * 0.50f, h * 0.80f)
                    cubicTo(w * 0.36f, h * 0.76f, w * 0.35f, h * 0.56f, w * 0.50f, h * 0.42f)
                    close()
                }
                drawPath(inner, PicoGold)
            }
        }

        VariantPropKind.COLOR_RETICLE -> {
            stickerCircle(PicoGold, w * 0.33f, Offset(w * 0.50f, h * 0.50f), haloPass, haloStroke, inkStroke)
            if (!haloPass) {
                drawCircle(PicoMagenta, w * 0.22f, Offset(w * 0.50f, h * 0.50f))
                drawCircle(PicoTeal, w * 0.13f, Offset(w * 0.50f, h * 0.50f))
                drawLine(PureWhite, Offset(w * 0.14f, h * 0.50f), Offset(w * 0.30f, h * 0.50f), strokeWidth = w * 0.06f, cap = StrokeCap.Round)
                drawLine(PureWhite, Offset(w * 0.70f, h * 0.50f), Offset(w * 0.86f, h * 0.50f), strokeWidth = w * 0.06f, cap = StrokeCap.Round)
            }
        }

        VariantPropKind.COLOR_PALETTE_CROWN -> {
            stickerRoundRect(PureWhite, Offset(w * 0.14f, h * 0.22f), Size(w * 0.72f, h * 0.56f), CornerRadius(w * 0.18f), haloPass, haloStroke, inkStroke)
            if (!haloPass) {
                drawCircle(PicoMagenta, w * 0.10f, Offset(w * 0.32f, h * 0.42f))
                drawCircle(PicoGold, w * 0.10f, Offset(w * 0.52f, h * 0.38f))
                drawCircle(PicoLime, w * 0.10f, Offset(w * 0.68f, h * 0.50f))
                drawCircle(PicoCobalt, w * 0.10f, Offset(w * 0.42f, h * 0.62f))
            }
        }

        VariantPropKind.WALL_SILHOUETTE -> {
            stickerRoundRect(PicoMagenta, Offset(w * 0.16f, h * 0.16f), Size(w * 0.68f, h * 0.68f), CornerRadius(w * 0.14f), haloPass, haloStroke, inkStroke)
            if (!haloPass) {
                drawCircle(PureWhite, w * 0.10f, Offset(w * 0.50f, h * 0.34f))
                drawRoundRect(PureWhite, Offset(w * 0.39f, h * 0.46f), Size(w * 0.22f, h * 0.30f), CornerRadius(w * 0.08f))
                drawLine(PureWhite, Offset(w * 0.26f, h * 0.42f), Offset(w * 0.74f, h * 0.42f), strokeWidth = w * 0.09f, cap = StrokeCap.Round)
            }
        }

        VariantPropKind.STOPWATCH_POSE -> {
            stickerRoundRect(PicoCobalt, Offset(w * 0.40f, h * 0.10f), Size(w * 0.20f, h * 0.14f), CornerRadius(w * 0.05f), haloPass, haloStroke, inkStroke)
            stickerCircle(PicoGold, w * 0.33f, Offset(w * 0.50f, h * 0.55f), haloPass, haloStroke, inkStroke)
            if (!haloPass) {
                drawCircle(PureWhite, w * 0.22f, Offset(w * 0.50f, h * 0.55f))
                drawCircle(PicoMagenta, w * 0.07f, Offset(w * 0.50f, h * 0.45f))
                drawLine(JetInk, Offset(w * 0.50f, h * 0.55f), Offset(w * 0.64f, h * 0.46f), strokeWidth = w * 0.07f, cap = StrokeCap.Round)
            }
        }

        VariantPropKind.BANANA_FUSE_BOMB -> {
            stickerCircle(PicoTangerine, w * 0.32f, Offset(w * 0.46f, h * 0.56f), haloPass, haloStroke, inkStroke)
            if (!haloPass) {
                drawCircle(PicoGold, w * 0.22f, Offset(w * 0.46f, h * 0.56f))
                drawLine(JetInk, Offset(w * 0.54f, h * 0.28f), Offset(w * 0.76f, h * 0.16f), strokeWidth = w * 0.08f, cap = StrokeCap.Round)
                drawStarShape(Offset(w * 0.78f, h * 0.16f), w * 0.15f, PicoGold, inkStroke)
            }
        }

        VariantPropKind.CHAOS_STUNT_CARD -> {
            rotate(-10f, Offset(w * 0.46f, h * 0.52f)) {
                stickerRoundRect(PicoMagenta, Offset(w * 0.18f, h * 0.20f), Size(w * 0.58f, h * 0.62f), CornerRadius(w * 0.12f), haloPass, haloStroke, inkStroke)
                if (!haloPass) {
                    drawStarShape(Offset(w * 0.47f, h * 0.51f), w * 0.20f, PicoGold, inkStroke)
                }
            }
        }
    }
}

private fun DrawScope.drawStarShape(center: Offset, outerR: Float, fill: Color, stroke: Stroke) {
    val p = Path()
    val innerR = outerR * 0.45f
    for (i in 0 until 10) {
        val r = if (i % 2 == 0) outerR else innerR
        val a = (i * 36f - 90f) * PI / 180.0
        val pt = Offset(center.x + (r * cos(a)).toFloat(), center.y + (r * sin(a)).toFloat())
        if (i == 0) p.moveTo(pt.x, pt.y) else p.lineTo(pt.x, pt.y)
    }
    p.close()
    drawPath(p, fill)
    drawPath(p, JetInk, style = Stroke(width = stroke.width * 0.65f, join = StrokeJoin.Round))
}
