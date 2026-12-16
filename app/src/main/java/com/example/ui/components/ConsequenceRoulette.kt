package com.example.ui.components

import androidx.compose.animation.core.Spring
import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.animation.core.spring
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.interaction.MutableInteractionSource
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.compositionLocalOf
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.scale
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.hapticfeedback.HapticFeedbackType
import androidx.compose.ui.platform.LocalHapticFeedback
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.compose.ui.window.Dialog
import androidx.compose.ui.window.DialogProperties
import com.example.ui.theme.DarkElevatedPanel
import com.example.ui.theme.JetInk
import com.example.ui.theme.NunitoFontFamily
import com.example.ui.theme.PicoCobalt
import com.example.ui.theme.PicoElectricGreen
import com.example.ui.theme.PicoGold
import com.example.ui.theme.PicoMagenta
import com.example.ui.theme.PicoTangerine
import com.example.ui.theme.PicoTeal
import com.example.ui.theme.PicoViolet
import com.example.ui.theme.PicoboomTheme
import com.example.ui.theme.PureBlack
import com.example.ui.theme.PureWhite
import com.example.ui.theme.UiSansFontFamily
import com.example.ui.theme.picoboomForegroundOn
import com.example.audio.LocalPartyAudio
import com.example.audio.SfxKind
import com.example.multiplayer.contentButtonLabel
import com.example.multiplayer.supportsContentCustomization
import com.example.viewmodel.MainGameMode
import kotlinx.coroutines.delay
import kotlin.random.Random

/**
 * Global reactive handle for navigating to a specific game mode's Decks or Pairs editor.
 */
val LocalOpenModeContent = compositionLocalOf<(MainGameMode) -> Unit> { {} }

/**
 * Global reactive handle for the optional Loser Consequences toggle (persisted in DataStore).
 */

data class LoserConsequencesControl(
    val enabled: Boolean = false,
    val onToggle: (Boolean) -> Unit = {}
)

val LocalLoserConsequences = compositionLocalOf { LoserConsequencesControl() }

/**
 * Every competitive/challenge mode supports optional Loser Consequences EXCEPT
 * Truth or Dare, Deep Talks, and Most Likely To.
 */
fun MainGameMode.supportsLoserConsequences(): Boolean = when (this) {
    MainGameMode.TRUTH_OR_DARE,
    MainGameMode.DEEP_TALKS,
    MainGameMode.MOST_LIKELY_TO -> false
    else -> true
}

val PARTY_LOSER_CONSEQUENCES: List<String> = listOf(
    "Speak in a dramatic movie trailer voice until the next round ends!",
    "Do your best 10-second slow-motion victory dance right now!",
    "Give a 15-second Oscar speech thanking your shoes for carrying you here.",
    "Let the winning side pick a funny nickname for you for the next 2 rounds!",
    "Hold a superhero power pose until the next turn starts!",
    "Sing the chorus of any famous song like an opera singer for 10 seconds!",
    "Compliment everyone in the room using over-the-top royal British accents!",
    "Balance on one foot while reciting the alphabet backwards from Z to P!",
    "Act like a hyped sports commentator narrating the start of the next round!",
    "Do 8 dramatic air-guitar riffs like you are headlining a stadium!",
    "Talk only in questions for the next 60 seconds!",
    "Strike 3 hilarious magazine cover poses while the group counts to 3!",
    "Tell the table your funniest embarrassing autocorrect or typo story!",
    "Robot-walk across the room and back with sound effects!",
    "Narrate everything you touch in third person until the next round begins!",
    "Do your best impression of a game-show host introducing the winners!",
    "Snap and clap a 10-second beatbox solo for the whole table!",
    "Whisper every single sentence dramatically for the next 2 minutes!",
    "Give the winner a dramatic slow-motion high five with sound effects!",
    "Pretend you are a weather forecaster predicting today's party chaos!",
    "Make up a 2-line rap hyping up the winning player or team!",
    "Do 5 theatrical jazz hands every time someone says your name next round!",
    "Walk like a runway model for 5 steps and strike a dramatic freeze pose!",
    "Read the next prompt or scoreboard in a dramatic soap-opera tone!",
    "Invent a brand-new secret handshake with the player to your left!",
    "Hold an imaginary trophy and thank your 'loyal fans' in a silly accent!",
    "Do 10 enthusiastic jumping jacks or seated arm-pumps to reset your luck!",
    "Let the table vote on a funny facial expression you must hold for 8 seconds!"
)

private val ROULETTE_CARD_COLORS = listOf(
    PicoMagenta,
    PicoTangerine,
    PicoGold,
    PicoTeal,
    PicoCobalt,
    PicoViolet
)

/**
 * Vibrant Picoboom-styled Consequence Roulette bottom sheet that spins through
 * random party mini-dares and lands on one specifically naming the losing player or team.
 */
@Composable
fun LoserConsequenceRouletteSheet(
    loserLabel: String,
    mascot: MascotKind = MascotKind.BLAZE_STAR,
    doneButtonText: String = "DONE",
    hapticsEnabled: Boolean = true,
    onDone: () -> Unit
) {
    val haptic = LocalHapticFeedback.current
    val audio = LocalPartyAudio.current
    var spinTrigger by remember { mutableIntStateOf(1) }
    var isSpinning by remember { mutableStateOf(true) }
    var activeIndex by remember { mutableIntStateOf(Random.nextInt(PARTY_LOSER_CONSEQUENCES.size)) }
    var colorIndex by remember { mutableIntStateOf(0) }

    LaunchedEffect(spinTrigger) {
        isSpinning = true
        val steps = 16
        val finalIndex = Random.nextInt(PARTY_LOSER_CONSEQUENCES.size)
        for (i in 0 until steps) {
            activeIndex = if (i == steps - 1) finalIndex else Random.nextInt(PARTY_LOSER_CONSEQUENCES.size)
            colorIndex = i % ROULETTE_CARD_COLORS.size
            audio.playSfx(SfxKind.TIMER_TICK)
            if (hapticsEnabled) {
                haptic.performHapticFeedback(HapticFeedbackType.TextHandleMove)
            }
            val delayMs = (42L + (i * i * 3L)).coerceAtMost(210L)
            delay(delayMs)
        }
        isSpinning = false
        audio.playSfx(SfxKind.TWIST_REVEAL)
        if (hapticsEnabled) {
            haptic.performHapticFeedback(HapticFeedbackType.LongPress)
        }
    }

    val cardScale by animateFloatAsState(
        targetValue = if (isSpinning) 0.96f else 1f,
        animationSpec = spring(dampingRatio = Spring.DampingRatioMediumBouncy),
        label = "rouletteCardScale"
    )
    val themeColors = PicoboomTheme.colors
    val cardColor = ROULETTE_CARD_COLORS[colorIndex % ROULETTE_CARD_COLORS.size]
    val cardFg = picoboomForegroundOn(cardColor)
    val cleanLoser = loserLabel.trim().ifBlank { "LOSING SIDE" }.uppercase()

    Dialog(
        onDismissRequest = { if (!isSpinning) onDone() },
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
                    onClick = { if (!isSpinning) onDone() }
                ),
            contentAlignment = Alignment.BottomCenter
        ) {
            Surface(
                shape = RoundedCornerShape(topStart = 32.dp, topEnd = 32.dp),
                color = if (themeColors.isDark) DarkElevatedPanel else PureWhite,
                border = BorderStroke(1.dp, themeColors.subtleBorder),
                shadowElevation = 16.dp,
                modifier = Modifier
                    .fillMaxWidth()
                    .widthIn(max = 580.dp)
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
                        .padding(start = 24.dp, end = 24.dp, top = 24.dp, bottom = 28.dp),
                    horizontalAlignment = Alignment.CenterHorizontally
                ) {
                    // Subtle drag handle pill
                    Box(
                        modifier = Modifier
                            .width(42.dp)
                            .height(4.dp)
                            .clip(RoundedCornerShape(50))
                            .background(themeColors.subtleBorder)
                    )

                    Spacer(modifier = Modifier.height(16.dp))

                    DeepGameMascot(
                        kind = mascot,
                        mood = if (isSpinning) MascotMood.ALERT else MascotMood.CELEBRATING,
                        size = 84.dp,
                        animate = true
                    )

                    Spacer(modifier = Modifier.height(12.dp))

                    PicoboomDisplayText(
                        text = if (isSpinning) "SPINNING..." else "CONSEQUENCE!",
                        fontSize = 28.sp,
                        fillColor = themeColors.primaryText,
                        outlineColor = Color.Transparent,
                        strokeDp = 0.dp,
                        shadowOffsetDp = 0.dp,
                        textAlign = TextAlign.Center
                    )

                    Spacer(modifier = Modifier.height(12.dp))

                    // Named Loser Target Badge
                    Surface(
                        shape = RoundedCornerShape(50),
                        color = PicoMagenta
                    ) {
                        AutoFitPillLabel(
                            text = "FOR $cleanLoser",
                            color = PureWhite,
                            maxFontSize = 13.sp,
                            minFontSize = 10.sp,
                            modifier = Modifier.padding(horizontal = 18.dp, vertical = 7.dp)
                        )
                    }

                    Spacer(modifier = Modifier.height(18.dp))

                    // Sleek vibrant spinning consequence card
                    Box(
                        modifier = Modifier
                            .fillMaxWidth()
                            .scale(cardScale)
                            .clip(RoundedCornerShape(22.dp))
                            .background(cardColor, RoundedCornerShape(22.dp))
                            .border(1.dp, PureWhite.copy(alpha = 0.16f), RoundedCornerShape(22.dp))
                            .padding(horizontal = 20.dp, vertical = 22.dp),
                        contentAlignment = Alignment.Center
                    ) {
                        Text(
                            text = PARTY_LOSER_CONSEQUENCES[activeIndex],
                            fontFamily = UiSansFontFamily,
                            fontWeight = FontWeight.Bold,
                            fontSize = 19.sp,
                            lineHeight = 25.sp,
                            letterSpacing = (-0.2).sp,
                            color = cardFg,
                            textAlign = TextAlign.Center
                        )
                    }

                    Spacer(modifier = Modifier.height(22.dp))

                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.spacedBy(12.dp),
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        PicoboomSolidPillButton(
                            text = "Re-spin",
                            onClick = { spinTrigger++ },
                            enabled = !isSpinning,
                            containerColor = themeColors.pillMutedBg,
                            contentColor = themeColors.primaryText,
                            leadingIcon = StickerIconKind.REFRESH_SPIN,
                            height = 56.dp,
                            fontSize = 15.sp,
                            hapticsEnabled = hapticsEnabled,
                            modifier = Modifier.weight(0.42f),
                            testTag = "consequence_respin_button"
                        )
                        PicoboomSolidPillButton(
                            text = doneButtonText,
                            onClick = onDone,
                            enabled = !isSpinning,
                            containerColor = PicoElectricGreen,
                            contentColor = PureWhite,
                            leadingIcon = StickerIconKind.CHECK_YES,
                            height = 56.dp,
                            fontSize = 16.sp,
                            hapticsEnabled = hapticsEnabled,
                            modifier = Modifier.weight(0.58f),
                            testTag = "consequence_done_button"
                        )
                    }
                }
            }
        }
    }
}

/**
 * Clean Picoboom In-Game / Pre-Game Settings sliding sheet for any eligible competitive mode,
 * exposing the optional Loser Consequences toggle plus optional extra action (e.g., Spectrum Pairs / Full Settings).
 */
@Composable
fun InGameLoserSettingsSheet(
    mode: MainGameMode,
    hapticsEnabled: Boolean,
    includeContentButton: Boolean = true,
    extraActionLabel: String? = null,
    extraActionIcon: StickerIconKind = StickerIconKind.SETTINGS_GEAR,
    onExtraAction: (() -> Unit)? = null,
    onDismiss: () -> Unit
) {
    val consequences = LocalLoserConsequences.current
    val openModeContent = LocalOpenModeContent.current
    val supports = mode.supportsLoserConsequences()
    val showContentAction = includeContentButton && mode.supportsContentCustomization()
    val themeColors = PicoboomTheme.colors

    Dialog(
        onDismissRequest = onDismiss,
        properties = DialogProperties(
            usePlatformDefaultWidth = false,
            decorFitsSystemWindows = false
        )
    ) {
        Box(
            modifier = Modifier
                .fillMaxSize()
                .background(PureBlack.copy(alpha = 0.66f))
                .clickable(
                    interactionSource = remember { MutableInteractionSource() },
                    indication = null,
                    onClick = onDismiss
                ),
            contentAlignment = Alignment.BottomCenter
        ) {
            Surface(
                shape = RoundedCornerShape(topStart = 32.dp, topEnd = 32.dp),
                color = if (themeColors.isDark) DarkElevatedPanel else PureWhite,
                border = BorderStroke(1.dp, themeColors.subtleBorder),
                shadowElevation = 14.dp,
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

                    Spacer(modifier = Modifier.height(16.dp))

                    PicoboomDisplayText(
                        text = "GAME SETTINGS",
                        fontSize = 24.sp,
                        fillColor = themeColors.primaryText,
                        outlineColor = Color.Transparent,
                        strokeDp = 0.dp,
                        shadowOffsetDp = 0.dp,
                        textAlign = TextAlign.Center
                    )

                    Spacer(modifier = Modifier.height(18.dp))

                    if (supports) {
                        PicoboomSettingsCard(sectionTitle = "Party rules") {
                            PicoboomSettingsRow(
                                title = "Loser Consequences",
                                subtitle = "Spin a fun party dare when a player or team loses",
                                iconKind = StickerIconKind.REFRESH_SPIN,
                                iconTint = PicoMagenta,
                                hapticsEnabled = hapticsEnabled,
                                onClick = { consequences.onToggle(!consequences.enabled) },
                                trailing = {
                                    PicoboomToggleSwitch(
                                        checked = consequences.enabled,
                                        onCheckedChange = consequences.onToggle,
                                        hapticsEnabled = hapticsEnabled,
                                        testTag = "ingame_loser_consequences_toggle"
                                    )
                                }
                            )
                        }
                        Spacer(modifier = Modifier.height(16.dp))
                    }

                    if (showContentAction) {
                        PicoboomSolidPillButton(
                            text = mode.contentButtonLabel(),
                            onClick = {
                                onDismiss()
                                openModeContent(mode)
                            },
                            containerColor = themeColors.pillMutedBg,
                            contentColor = themeColors.primaryText,
                            leadingIcon = StickerIconKind.DECK_CARDS,
                            height = 54.dp,
                            fontSize = 15.sp,
                            hapticsEnabled = hapticsEnabled,
                            modifier = Modifier.fillMaxWidth(),
                            testTag = "ingame_settings_decks_button"
                        )
                        Spacer(modifier = Modifier.height(12.dp))
                    }

                    if (!extraActionLabel.isNullOrBlank() && onExtraAction != null) {
                        PicoboomSolidPillButton(
                            text = extraActionLabel,
                            onClick = {
                                onDismiss()
                                onExtraAction()
                            },
                            containerColor = themeColors.pillMutedBg,
                            contentColor = themeColors.primaryText,
                            leadingIcon = extraActionIcon,
                            height = 54.dp,
                            fontSize = 15.sp,
                            hapticsEnabled = hapticsEnabled,
                            modifier = Modifier.fillMaxWidth(),
                            testTag = "ingame_settings_extra_action"
                        )
                        Spacer(modifier = Modifier.height(12.dp))
                    }

                    PicoboomSolidPillButton(
                        text = "Done",
                        onClick = onDismiss,
                        containerColor = themeColors.highContrastCtaBg,
                        contentColor = themeColors.highContrastCtaFg,
                        height = 56.dp,
                        fontSize = 17.sp,
                        hapticsEnabled = hapticsEnabled,
                        modifier = Modifier.fillMaxWidth(),
                        testTag = "ingame_settings_done_button"
                    )
                }
            }
        }
    }
}

/**
 * Compact optional Loser Consequences toggle card for pre-game setup screens.
 */
@Composable
fun PreGameLoserConsequenceCard(
    hapticsEnabled: Boolean,
    modifier: Modifier = Modifier
) {
    val consequences = LocalLoserConsequences.current
    val themeColors = PicoboomTheme.colors
    ArcadePanelCard(
        containerColor = themeColors.surfaceCard,
        cornerRadius = 18.dp,
        lipHeight = 0.dp,
        onClick = { consequences.onToggle(!consequences.enabled) },
        hapticsEnabled = hapticsEnabled,
        modifier = modifier.fillMaxWidth(),
        testTag = "pregame_loser_consequences_card"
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
                horizontalArrangement = Arrangement.spacedBy(12.dp),
                modifier = Modifier.weight(1f)
            ) {
                StickerIcon(kind = StickerIconKind.REFRESH_SPIN, size = 24.dp)
                Column(modifier = Modifier.weight(1f)) {
                    Text(
                        text = "Loser Consequences",
                        fontFamily = UiSansFontFamily,
                        fontWeight = FontWeight.Bold,
                        fontSize = 15.sp,
                        color = themeColors.primaryText
                    )
                    Text(
                        text = "Spin a fun dare when someone loses",
                        fontFamily = UiSansFontFamily,
                        fontWeight = FontWeight.Normal,
                        fontSize = 12.sp,
                        color = themeColors.secondaryText
                    )
                }
            }
            Spacer(modifier = Modifier.width(10.dp))
            PicoboomToggleSwitch(
                checked = consequences.enabled,
                onCheckedChange = consequences.onToggle,
                hapticsEnabled = hapticsEnabled,
                testTag = "pregame_loser_consequences_toggle"
            )
        }
    }
}
