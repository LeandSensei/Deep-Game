package com.example.ui.screens

import android.net.Uri
import androidx.compose.animation.animateColorAsState
import androidx.compose.animation.core.tween
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.WindowInsets
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.safeDrawing
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.layout.windowInsetsPadding
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.minimumInteractiveComponentSize
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.hapticfeedback.HapticFeedbackType
import androidx.compose.ui.platform.LocalHapticFeedback
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.semantics.heading
import androidx.compose.ui.semantics.selected
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.audio.HeaderMuteButton
import com.example.audio.LocalPartyAudio
import com.example.audio.SfxKind
import com.example.data.JustOneDeckFull
import com.example.data.PlayerGroupWithPlayers
import com.example.ui.components.ComicSunburstBackground
import com.example.ui.components.DeepGameMascot
import com.example.ui.components.MascotMood
import com.example.ui.components.PicoboomBackButton
import com.example.ui.components.PicoboomDisplayText
import com.example.ui.components.PicoboomSelectionRow
import com.example.ui.components.PicoboomSolidPillButton
import com.example.ui.components.PlayerAvatar
import com.example.ui.components.StickerIcon
import com.example.ui.components.StickerIconKind
import com.example.ui.theme.JetInk
import com.example.ui.theme.NunitoFontFamily
import com.example.ui.theme.PicoCobalt
import com.example.ui.theme.PicoElectricGreen
import com.example.ui.theme.PicoGold
import com.example.ui.theme.PicoGoldLip
import com.example.ui.theme.PicoboomTheme
import com.example.ui.theme.PureWhite
import com.example.ui.theme.RubikFontFamily
import com.example.ui.theme.SlateBorder
import com.example.ui.theme.picoboomSuccessTextOnStage
import com.example.viewmodel.JustOneInputMode
import com.example.viewmodel.MainGameMode

@Composable
fun JustOneSetupScreen(
    groups: List<PlayerGroupWithPlayers>,
    selectedGroupId: String?,
    selectedStartingPlayerId: String?,
    justOneDecks: List<JustOneDeckFull>,
    selectedJustOneDeckIds: Set<String>,
    inputMode: JustOneInputMode,
    hapticsEnabled: Boolean,
    onBack: () -> Unit,
    onSelectGroup: (String) -> Unit,
    onSelectStartingPlayer: (String) -> Unit,
    onAddPlayer: (groupId: String, name: String, photoUri: Uri?) -> Unit,
    onSetInputMode: (JustOneInputMode) -> Unit,
    onToggleJustOneDeck: (String) -> Unit,
    onOpenDeckManager: () -> Unit,
    onStartGame: () -> Unit
) {
    val themeColors = PicoboomTheme.colors
    val haptic = LocalHapticFeedback.current
    val audio = LocalPartyAudio.current
    val activeGroup = groups.find { it.group.id == selectedGroupId } ?: groups.firstOrNull()
    val selectedCardCount = justOneDecks
        .filter { it.deck.id in selectedJustOneDeckIds }
        .sumOf { it.totalCount }
    val canStart = (activeGroup?.players?.size ?: 0) >= 2 && selectedCardCount > 0
    var showAddPlayerModal by remember { mutableStateOf(false) }

    ComicSunburstBackground(primaryRed = PicoGold, mode = MainGameMode.JUST_ONE) {
        Column(
            modifier = Modifier
                .fillMaxSize()
                .windowInsetsPadding(WindowInsets.safeDrawing)
                .widthIn(max = 580.dp)
                .align(Alignment.Center)
        ) {
            // Minimal Picoboom Header
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 16.dp, vertical = 10.dp),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                PicoboomBackButton(
                    onClick = onBack,
                    hapticsEnabled = hapticsEnabled,
                    testTag = "jo_setup_back"
                )
                PicoboomDisplayText(
                    text = "JUST ONE",
                    fontSize = 24.sp,
                    fillColor = themeColors.primaryText
                )
                Row(
                    horizontalArrangement = Arrangement.spacedBy(8.dp),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Surface(
                        shape = RoundedCornerShape(50),
                        color = themeColors.pillMutedBg,
                        border = BorderStroke(1.dp, themeColors.subtleBorder),
                        modifier = Modifier
                            .minimumInteractiveComponentSize()
                            .heightIn(min = 48.dp)
                            .clip(RoundedCornerShape(50))
                            .testTag("jo_setup_decks")
                            .clickable(role = Role.Button) {
                                if (hapticsEnabled) haptic.performHapticFeedback(HapticFeedbackType.TextHandleMove)
                                onOpenDeckManager()
                            }
                    ) {
                        Row(
                            modifier = Modifier.padding(horizontal = 14.dp),
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(6.dp)
                        ) {
                            StickerIcon(kind = StickerIconKind.DECK_CARDS, size = 18.dp)
                            Text(
                                text = "Decks",
                                fontFamily = RubikFontFamily,
                                fontWeight = FontWeight.Bold,
                                fontSize = 13.sp,
                                color = themeColors.primaryText
                            )
                        }
                    }
                    HeaderMuteButton(sizeDp = 42)
                }
            }

            LazyColumn(
                modifier = Modifier
                    .weight(1f)
                    .fillMaxWidth(),
                contentPadding = PaddingValues(horizontal = 20.dp, vertical = 8.dp),
                verticalArrangement = Arrangement.spacedBy(14.dp)
            ) {
                item {
                    Box(
                        modifier = Modifier.fillMaxWidth(),
                        contentAlignment = Alignment.Center
                    ) {
                        DeepGameMascot(
                            kind = mascotForMode(MainGameMode.JUST_ONE),
                            mood = MascotMood.WARM,
                            size = 58.dp,
                            animate = true
                        )
                    }
                }

                // Clue Entry Mode
                item {
                    Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                        Text(
                            text = "Clue entry mode",
                            fontFamily = NunitoFontFamily,
                            fontWeight = FontWeight.ExtraBold,
                            fontSize = 13.sp,
                            color = themeColors.mutedCaption
                        )
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.spacedBy(10.dp)
                        ) {
                            InputModeOptionCard(
                                title = "Phone Clues",
                                subtitle = "Enter on this phone",
                                iconKind = StickerIconKind.PHONE_SINGLE,
                                selected = inputMode == JustOneInputMode.PHONE_CLUES,
                                onClick = {
                                    audio.playSfx(SfxKind.VARIATION_SWIPE)
                                    onSetInputMode(JustOneInputMode.PHONE_CLUES)
                                },
                                hapticsEnabled = hapticsEnabled,
                                modifier = Modifier.weight(1f),
                                testTag = "jo_mode_phone"
                            )
                            InputModeOptionCard(
                                title = "Paper / Own",
                                subtitle = "Write off-screen",
                                iconKind = StickerIconKind.EDIT_PENCIL,
                                selected = inputMode == JustOneInputMode.PAPER_OR_DEVICE,
                                onClick = {
                                    audio.playSfx(SfxKind.VARIATION_SWIPE)
                                    onSetInputMode(JustOneInputMode.PAPER_OR_DEVICE)
                                },
                                hapticsEnabled = hapticsEnabled,
                                modifier = Modifier.weight(1f),
                                testTag = "jo_mode_paper"
                            )
                        }
                    }
                }

                // Player Group & Starting Guesser
                item {
                    Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.SpaceBetween,
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Text(
                                text = "Tap first guesser",
                                fontFamily = NunitoFontFamily,
                                fontWeight = FontWeight.ExtraBold,
                                fontSize = 13.sp,
                                color = themeColors.mutedCaption
                            )
                            if (activeGroup != null) {
                                Box(
                                    modifier = Modifier
                                        .minimumInteractiveComponentSize()
                                        .clip(RoundedCornerShape(50))
                                        .clickable(role = Role.Button) {
                                            if (hapticsEnabled) haptic.performHapticFeedback(HapticFeedbackType.TextHandleMove)
                                            showAddPlayerModal = true
                                        },
                                    contentAlignment = Alignment.Center
                                ) {
                                    Surface(
                                        shape = RoundedCornerShape(50),
                                        color = PicoElectricGreen,
                                        modifier = Modifier.heightIn(min = 36.dp)
                                    ) {
                                        Row(
                                            modifier = Modifier.padding(horizontal = 14.dp, vertical = 8.dp),
                                            verticalAlignment = Alignment.CenterVertically,
                                            horizontalArrangement = Arrangement.spacedBy(4.dp)
                                        ) {
                                            Text(
                                                text = "+ Player",
                                                fontFamily = RubikFontFamily,
                                                fontWeight = FontWeight.Black,
                                                fontSize = 12.sp,
                                                color = JetInk
                                            )
                                        }
                                    }
                                }
                            }
                        }

                        if (groups.isNotEmpty()) {
                            LazyRow(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                                items(groups, key = { it.group.id }) { gw ->
                                    val selected = gw.group.id == activeGroup?.group?.id
                                    Surface(
                                        onClick = {
                                            if (hapticsEnabled) haptic.performHapticFeedback(HapticFeedbackType.TextHandleMove)
                                            onSelectGroup(gw.group.id)
                                        },
                                        shape = RoundedCornerShape(50),
                                        color = if (selected) themeColors.highContrastCtaBg else themeColors.surfaceCard,
                                        border = BorderStroke(
                                            width = if (selected) 2.dp else 1.dp,
                                            color = if (selected) themeColors.highContrastCtaBg else themeColors.subtleBorder
                                        ),
                                        modifier = Modifier
                                            .heightIn(min = 48.dp)
                                            .semantics { this.selected = selected }
                                    ) {
                                        Box(
                                            contentAlignment = Alignment.Center,
                                            modifier = Modifier.padding(horizontal = 16.dp)
                                        ) {
                                            Text(
                                                text = "${gw.group.name} (${gw.players.size})",
                                                fontFamily = RubikFontFamily,
                                                fontWeight = FontWeight.Bold,
                                                fontSize = 13.sp,
                                                color = if (selected) themeColors.highContrastCtaFg else themeColors.primaryText
                                            )
                                        }
                                    }
                                }
                            }
                        }

                        if (activeGroup != null) {
                            LazyRow(horizontalArrangement = Arrangement.spacedBy(10.dp)) {
                                items(activeGroup.players, key = { it.id }) { player ->
                                    val isGuesser = player.id == selectedStartingPlayerId ||
                                        (selectedStartingPlayerId == null && activeGroup.players.firstOrNull()?.id == player.id)
                                    Surface(
                                        onClick = {
                                            if (hapticsEnabled) haptic.performHapticFeedback(HapticFeedbackType.TextHandleMove)
                                            onSelectStartingPlayer(player.id)
                                        },
                                        shape = RoundedCornerShape(20.dp),
                                        color = if (isGuesser) PicoGold else themeColors.surfaceCard,
                                        border = BorderStroke(
                                            width = if (isGuesser) 2.dp else 1.dp,
                                            color = if (isGuesser) themeColors.primaryText else themeColors.subtleBorder
                                        ),
                                        modifier = Modifier.height(64.dp)
                                    ) {
                                        Row(
                                            modifier = Modifier.padding(horizontal = 14.dp, vertical = 10.dp),
                                            verticalAlignment = Alignment.CenterVertically
                                        ) {
                                            PlayerAvatar(
                                                name = player.name,
                                                photoDataUrl = player.photoDataUrl,
                                                size = 38.dp
                                            )
                                            Spacer(Modifier.width(10.dp))
                                            Column {
                                                Text(
                                                    text = player.name,
                                                    fontFamily = RubikFontFamily,
                                                    fontWeight = FontWeight.Bold,
                                                    fontSize = 14.sp,
                                                    color = if (isGuesser) JetInk else themeColors.primaryText,
                                                    maxLines = 1,
                                                    overflow = TextOverflow.Ellipsis
                                                )
                                                Text(
                                                    text = if (isGuesser) "First Guesser" else "Clue-Giver",
                                                    fontFamily = NunitoFontFamily,
                                                    fontWeight = FontWeight.Bold,
                                                    fontSize = 11.sp,
                                                    color = if (isGuesser) JetInk.copy(alpha = 0.78f) else themeColors.mutedCaption
                                                )
                                            }
                                        }
                                    }
                                }
                            }
                        }
                    }
                }

                // Decks Header
                item {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Text(
                            text = "Pick card decks",
                            fontFamily = NunitoFontFamily,
                            fontWeight = FontWeight.ExtraBold,
                            fontSize = 13.sp,
                            color = themeColors.mutedCaption
                        )
                        Text(
                            text = "$selectedCardCount cards selected",
                            fontFamily = NunitoFontFamily,
                            fontWeight = FontWeight.Bold,
                            fontSize = 12.sp,
                            color = if (selectedCardCount > 0) picoboomSuccessTextOnStage(themeColors.isDark) else themeColors.mutedCaption
                        )
                    }
                }

                items(justOneDecks, key = { it.deck.id }) { deckFull ->
                    val isSelected = deckFull.deck.id in selectedJustOneDeckIds
                    PicoboomSelectionRow(
                        title = deckFull.deck.name,
                        subtitle = "${deckFull.totalCount} cards • ${deckFull.totalCount * 5} words",
                        selected = isSelected,
                        onClick = { onToggleJustOneDeck(deckFull.deck.id) },
                        leadingContent = {
                            Box(
                                modifier = Modifier
                                    .size(44.dp)
                                    .clip(RoundedCornerShape(14.dp))
                                    .background(if (isSelected) PicoCobalt else themeColors.pillMutedBg)
                                    .border(1.5.dp, if (isSelected) PureWhite else themeColors.subtleBorder, RoundedCornerShape(14.dp)),
                                contentAlignment = Alignment.Center
                            ) {
                                Text(text = deckFull.deck.emoji, fontSize = 22.sp)
                            }
                        },
                        hapticsEnabled = hapticsEnabled,
                        testTag = "jo_deck_pick_${deckFull.deck.id}"
                    )
                }

                item { Spacer(modifier = Modifier.height(6.dp)) }
            }

            // Sticky Bottom CTA
            Box(
                modifier = Modifier
                    .fillMaxWidth()
                    .navigationBarsPadding()
                    .padding(horizontal = 20.dp, vertical = 14.dp)
            ) {
                PicoboomSolidPillButton(
                    text = when {
                        (activeGroup?.players?.size ?: 0) < 2 -> "Need 2 Players"
                        selectedCardCount == 0 -> "Pick a Deck"
                        else -> "Start!"
                    },
                    onClick = onStartGame,
                    enabled = canStart,
                    containerColor = PicoElectricGreen,
                    contentColor = JetInk,
                    leadingIcon = StickerIconKind.PLAY_TRIANGLE,
                    height = 58.dp,
                    fontSize = 18.sp,
                    hapticsEnabled = hapticsEnabled,
                    modifier = Modifier.fillMaxWidth(),
                    testTag = "jo_start_game_button"
                )
            }
        }
    }

    if (showAddPlayerModal && activeGroup != null) {
        AddPlayerModal(
            onDismiss = { showAddPlayerModal = false },
            onAdd = { pName, uri ->
                onAddPlayer(activeGroup.group.id, pName, uri)
                showAddPlayerModal = false
            }
        )
    }
}

@Composable
private fun InputModeOptionCard(
    title: String,
    subtitle: String,
    iconKind: StickerIconKind,
    selected: Boolean,
    onClick: () -> Unit,
    hapticsEnabled: Boolean,
    modifier: Modifier = Modifier,
    testTag: String = ""
) {
    val themeColors = PicoboomTheme.colors
    val haptic = LocalHapticFeedback.current
    val borderColor by animateColorAsState(
        targetValue = if (selected) themeColors.primaryText else themeColors.subtleBorder,
        animationSpec = tween(180),
        label = "joInputBorder"
    )
    val cardBg = if (selected) {
        if (themeColors.isDark) themeColors.surfaceInput else Color(0xFFFFF8D6)
    } else {
        themeColors.surfaceCard
    }
    Surface(
        shape = RoundedCornerShape(20.dp),
        color = cardBg,
        border = BorderStroke(if (selected) 2.5.dp else 1.dp, borderColor),
        modifier = modifier
            .minimumInteractiveComponentSize()
            .clip(RoundedCornerShape(20.dp))
            .then(if (testTag.isNotEmpty()) Modifier.testTag(testTag) else Modifier)
            .semantics(mergeDescendants = true) { this.selected = selected }
            .clickable(role = Role.RadioButton) {
                if (hapticsEnabled) haptic.performHapticFeedback(HapticFeedbackType.TextHandleMove)
                onClick()
            }
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 12.dp, vertical = 14.dp),
            horizontalAlignment = Alignment.CenterHorizontally,
            verticalArrangement = Arrangement.Center
        ) {
            StickerIcon(
                kind = iconKind,
                contentDescription = null,
                size = 34.dp,
                stickerHalo = true
            )
            Spacer(Modifier.height(8.dp))
            Text(
                text = title,
                fontFamily = RubikFontFamily,
                fontWeight = FontWeight.Bold,
                fontSize = 14.sp,
                color = themeColors.primaryText,
                maxLines = 2,
                overflow = TextOverflow.Ellipsis
            )
            Text(
                text = subtitle,
                fontFamily = NunitoFontFamily,
                fontWeight = FontWeight.Bold,
                fontSize = 12.sp,
                color = themeColors.mutedCaption,
                maxLines = 2,
                overflow = TextOverflow.Ellipsis
            )
        }
    }
}
