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
import androidx.compose.ui.semantics.selected
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.audio.HeaderMuteButton
import com.example.audio.LocalPartyAudio
import com.example.audio.SfxKind
import com.example.data.MonikersCardEntity
import com.example.data.MonikersDeckFull
import com.example.data.PlayerGroupWithPlayers
import com.example.ui.components.PicoboomActionModal
import com.example.ui.components.ComicSunburstBackground
import com.example.ui.components.DeepGameMascot
import com.example.ui.components.DragAndDropTeamAssigner
import com.example.ui.components.MascotMood
import com.example.ui.components.PicoboomBackButton
import com.example.ui.components.PicoboomDisplayText
import com.example.ui.components.PicoboomParameterStepper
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
import com.example.ui.theme.PicoMagenta
import com.example.ui.theme.PicoboomTheme
import com.example.ui.theme.PureWhite
import com.example.ui.theme.RubikFontFamily
import com.example.ui.theme.SlateBorder
import com.example.ui.theme.picoboomOutlineFor
import com.example.ui.theme.picoboomSuccessTextOnStage
import com.example.viewmodel.MainGameMode
import com.example.viewmodel.MonikersPlayStyle
import com.example.viewmodel.MonikersTeam

private val TIMER_OPTIONS = listOf(30, 45, 60, 90, 120)
private val DECK_SIZE_OPTIONS = listOf(20, 25, 30, 0)

@Composable
fun MonikersSetupScreen(
    groups: List<PlayerGroupWithPlayers>,
    selectedGroupId: String?,
    selectedStartingPlayerId: String?,
    playStyle: MonikersPlayStyle,
    teamAssignments: Map<String, MonikersTeam>,
    timerSeconds: Int,
    targetDeckSize: Int,
    monikersDecks: List<MonikersDeckFull>,
    selectedMonikersDeckIds: Set<String>,
    curatedPreview: List<MonikersCardEntity>,
    hapticsEnabled: Boolean,
    onBack: () -> Unit,
    onSelectGroup: (String) -> Unit,
    onSelectStartingPlayer: (String) -> Unit,
    onAddPlayer: (groupId: String, name: String, photoUri: Uri?) -> Unit,
    onSetPlayStyle: (MonikersPlayStyle) -> Unit,
    onTogglePlayerTeam: (String) -> Unit,
    onSetTimerSeconds: (Int) -> Unit,
    onSetTargetDeckSize: (Int) -> Unit,
    onToggleMonikersDeck: (String) -> Unit,
    onRefreshCurated: () -> Unit,
    onSwapCuratedCard: (String) -> Unit,
    onOpenDeckManager: () -> Unit,
    onStartGame: () -> Unit
) {
    val activeGroup = groups.find { it.group.id == selectedGroupId } ?: groups.firstOrNull()
    val players = activeGroup?.players.orEmpty()
    val totalSelectedCards = monikersDecks
        .filter { it.deck.id in selectedMonikersDeckIds }
        .sumOf { it.totalCount }
    val teamACount = players.count { (teamAssignments[it.id] ?: MonikersTeam.TEAM_A) == MonikersTeam.TEAM_A }
    val teamBCount = players.size - teamACount
    val canStart = players.size >= 2 && totalSelectedCards > 0

    var showAddPlayerModal by remember { mutableStateOf(false) }
    var showCurateDialog by remember { mutableStateOf(false) }
    val themeColors = PicoboomTheme.colors
    val haptic = LocalHapticFeedback.current
    val audio = LocalPartyAudio.current

    val timerIdx = TIMER_OPTIONS.indexOf(timerSeconds).takeIf { it >= 0 } ?: 2
    val sizeIdx = DECK_SIZE_OPTIONS.indexOf(targetDeckSize).takeIf { it >= 0 } ?: 1
    val formattedTimer = if (timerSeconds >= 60) {
        val m = timerSeconds / 60
        val s = timerSeconds % 60
        "$m:${s.toString().padStart(2, '0')}"
    } else {
        "0:$timerSeconds"
    }

    ComicSunburstBackground(primaryRed = PicoGold, mode = MainGameMode.MONIKERS) {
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
                    testTag = "monikers_setup_back"
                )
                PicoboomDisplayText(
                    text = "MONIKERS",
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
                            .testTag("monikers_setup_decks")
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
                            kind = mascotForMode(MainGameMode.MONIKERS),
                            mood = MascotMood.WARM,
                            size = 58.dp,
                            animate = true
                        )
                    }
                }

                // Play Style
                item {
                    Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                        Text(
                            text = "Play style",
                            fontFamily = NunitoFontFamily,
                            fontWeight = FontWeight.ExtraBold,
                            fontSize = 13.sp,
                            color = themeColors.mutedCaption
                        )
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.spacedBy(10.dp)
                        ) {
                            MonikersStyleCard(
                                title = "Teams (A vs B)",
                                subtitle = "2 rival squads",
                                iconKind = StickerIconKind.PLAYERS_GROUP,
                                selected = playStyle == MonikersPlayStyle.TEAMS,
                                accentColor = PicoMagenta,
                                onClick = {
                                    audio.playSfx(SfxKind.VARIATION_SWIPE)
                                    onSetPlayStyle(MonikersPlayStyle.TEAMS)
                                },
                                hapticsEnabled = hapticsEnabled,
                                modifier = Modifier.weight(1f),
                                testTag = "monikers_style_teams"
                            )
                            MonikersStyleCard(
                                title = "Co-op / All",
                                subtitle = "One shared score",
                                iconKind = StickerIconKind.STAR_FAVORITE,
                                selected = playStyle == MonikersPlayStyle.COOP,
                                accentColor = PicoCobalt,
                                onClick = {
                                    audio.playSfx(SfxKind.VARIATION_SWIPE)
                                    onSetPlayStyle(MonikersPlayStyle.COOP)
                                },
                                hapticsEnabled = hapticsEnabled,
                                modifier = Modifier.weight(1f),
                                testTag = "monikers_style_coop"
                            )
                        }
                    }
                }

                // Players & Team split
                item {
                    Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.SpaceBetween,
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Text(
                                text = if (playStyle == MonikersPlayStyle.TEAMS) {
                                    "Tap players to split teams ($teamACount vs $teamBCount)"
                                } else {
                                    "Tap who goes first"
                                },
                                fontFamily = NunitoFontFamily,
                                fontWeight = FontWeight.ExtraBold,
                                fontSize = 13.sp,
                                color = themeColors.mutedCaption,
                                modifier = Modifier.weight(1f)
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
                                        Box(
                                            contentAlignment = Alignment.Center,
                                            modifier = Modifier.padding(horizontal = 14.dp, vertical = 8.dp)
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
                            if (playStyle == MonikersPlayStyle.TEAMS) {
                                DragAndDropTeamAssigner(
                                    players = activeGroup.players,
                                    isTeamB = { player ->
                                        (teamAssignments[player.id] ?: MonikersTeam.TEAM_A) == MonikersTeam.TEAM_B
                                    },
                                    onAssignToTeamB = { playerId, toTeamB ->
                                        val currentIsB = (teamAssignments[playerId] ?: MonikersTeam.TEAM_A) == MonikersTeam.TEAM_B
                                        if (currentIsB != toTeamB) {
                                            onTogglePlayerTeam(playerId)
                                        }
                                    },
                                    teamALabel = "TEAM A",
                                    teamBLabel = "TEAM B",
                                    teamAColor = PicoMagenta,
                                    teamBColor = PicoCobalt,
                                    hapticsEnabled = hapticsEnabled
                                )
                            } else {
                                LazyRow(horizontalArrangement = Arrangement.spacedBy(10.dp)) {
                                    items(activeGroup.players, key = { it.id }) { player ->
                                        val isStarter = player.id == selectedStartingPlayerId ||
                                            (selectedStartingPlayerId == null && activeGroup.players.firstOrNull()?.id == player.id)

                                        val chipBg = if (isStarter) PicoGold else themeColors.surfaceCard
                                        val chipFg = if (isStarter) JetInk else themeColors.primaryText
                                        val chipSub = if (isStarter) JetInk.copy(alpha = 0.78f) else themeColors.mutedCaption

                                        Surface(
                                            onClick = {
                                                if (hapticsEnabled) haptic.performHapticFeedback(HapticFeedbackType.TextHandleMove)
                                                onSelectStartingPlayer(player.id)
                                            },
                                            shape = RoundedCornerShape(20.dp),
                                            color = chipBg,
                                            border = BorderStroke(
                                                width = if (isStarter) 2.dp else 1.dp,
                                                color = if (isStarter) themeColors.primaryText else themeColors.subtleBorder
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
                                                        color = chipFg,
                                                        maxLines = 1,
                                                        overflow = TextOverflow.Ellipsis
                                                    )
                                                    Text(
                                                        text = if (isStarter) "Starter" else "Tap to start",
                                                        fontFamily = NunitoFontFamily,
                                                        fontWeight = FontWeight.Bold,
                                                        fontSize = 11.sp,
                                                        color = chipSub
                                                    )
                                                }
                                            }
                                        }
                                    }
                                }
                            }
                        }
                    }
                }

                // Picoboom Parameter Stepper Capsules
                item {
                    Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
                        Text(
                            text = "Round settings",
                            fontFamily = NunitoFontFamily,
                            fontWeight = FontWeight.ExtraBold,
                            fontSize = 13.sp,
                            color = themeColors.mutedCaption
                        )
                        PicoboomParameterStepper(
                            label = "Turn timer",
                            subtitle = "Seconds per clue giver",
                            valueText = formattedTimer,
                            iconKind = StickerIconKind.TIMER_CLOCK,
                            canDecrement = timerIdx > 0,
                            canIncrement = timerIdx < TIMER_OPTIONS.lastIndex,
                            onDecrement = {
                                if (timerIdx > 0) onSetTimerSeconds(TIMER_OPTIONS[timerIdx - 1])
                            },
                            onIncrement = {
                                if (timerIdx < TIMER_OPTIONS.lastIndex) onSetTimerSeconds(TIMER_OPTIONS[timerIdx + 1])
                            },
                            hapticsEnabled = hapticsEnabled,
                            testTagPrefix = "monikers_timer"
                        )
                        PicoboomParameterStepper(
                            label = "Deck size",
                            subtitle = "Cards in the match",
                            valueText = if (targetDeckSize == 0) "All" else "$targetDeckSize",
                            iconKind = StickerIconKind.DECK_CARDS,
                            canDecrement = sizeIdx > 0,
                            canIncrement = sizeIdx < DECK_SIZE_OPTIONS.lastIndex,
                            onDecrement = {
                                if (sizeIdx > 0) onSetTargetDeckSize(DECK_SIZE_OPTIONS[sizeIdx - 1])
                            },
                            onIncrement = {
                                if (sizeIdx < DECK_SIZE_OPTIONS.lastIndex) onSetTargetDeckSize(DECK_SIZE_OPTIONS[sizeIdx + 1])
                            },
                            hapticsEnabled = hapticsEnabled,
                            testTagPrefix = "monikers_decksize"
                        )

                        // Sleek Curate Deck action row
                        Surface(
                            shape = RoundedCornerShape(20.dp),
                            color = themeColors.surfaceCard,
                            border = BorderStroke(1.dp, themeColors.subtleBorder),
                            modifier = Modifier
                                .fillMaxWidth()
                                .clip(RoundedCornerShape(20.dp))
                                .testTag("monikers_curate_button")
                                .clickable(role = Role.Button) {
                                    if (hapticsEnabled) haptic.performHapticFeedback(HapticFeedbackType.TextHandleMove)
                                    if (curatedPreview.isEmpty()) onRefreshCurated()
                                    showCurateDialog = true
                                }
                        ) {
                            Row(
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .padding(horizontal = 16.dp, vertical = 12.dp),
                                verticalAlignment = Alignment.CenterVertically,
                                horizontalArrangement = Arrangement.SpaceBetween
                            ) {
                                Row(
                                    verticalAlignment = Alignment.CenterVertically,
                                    horizontalArrangement = Arrangement.spacedBy(12.dp)
                                ) {
                                    StickerIcon(
                                        kind = StickerIconKind.REFRESH_SPIN,
                                        size = 34.dp,
                                        stickerHalo = true
                                    )
                                    Column {
                                        Text(
                                            text = "Curate cards",
                                            fontFamily = RubikFontFamily,
                                            fontWeight = FontWeight.Bold,
                                            fontSize = 15.sp,
                                            color = themeColors.primaryText
                                        )
                                        Text(
                                            text = "Preview & swap unfamiliar names (${curatedPreview.size})",
                                            fontFamily = NunitoFontFamily,
                                            fontWeight = FontWeight.Bold,
                                            fontSize = 12.sp,
                                            color = themeColors.mutedCaption
                                        )
                                    }
                                }
                                Surface(
                                    shape = RoundedCornerShape(50),
                                    color = PicoGold
                                ) {
                                    Text(
                                        text = "Review",
                                        fontFamily = RubikFontFamily,
                                        fontWeight = FontWeight.Black,
                                        fontSize = 12.sp,
                                        color = JetInk,
                                        modifier = Modifier.padding(horizontal = 12.dp, vertical = 6.dp)
                                    )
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
                            text = "Pick Monikers decks",
                            fontFamily = NunitoFontFamily,
                            fontWeight = FontWeight.ExtraBold,
                            fontSize = 13.sp,
                            color = themeColors.mutedCaption
                        )
                        Text(
                            text = "$totalSelectedCards cards available",
                            fontFamily = NunitoFontFamily,
                            fontWeight = FontWeight.Bold,
                            fontSize = 12.sp,
                            color = if (totalSelectedCards > 0) picoboomSuccessTextOnStage(themeColors.isDark) else themeColors.mutedCaption
                        )
                    }
                }

                items(monikersDecks, key = { it.deck.id }) { deckFull ->
                    val isSelected = deckFull.deck.id in selectedMonikersDeckIds
                    PicoboomSelectionRow(
                        title = deckFull.deck.name,
                        subtitle = "${deckFull.totalCount} cards • ${deckFull.categories.size} categories",
                        selected = isSelected,
                        onClick = { onToggleMonikersDeck(deckFull.deck.id) },
                        leadingContent = {
                            Box(
                                modifier = Modifier
                                    .size(44.dp)
                                    .clip(RoundedCornerShape(14.dp))
                                    .background(if (isSelected) PicoMagenta else themeColors.pillMutedBg)
                                    .border(1.5.dp, if (isSelected) PureWhite else themeColors.subtleBorder, RoundedCornerShape(14.dp)),
                                contentAlignment = Alignment.Center
                            ) {
                                Text(text = deckFull.deck.emoji, fontSize = 22.sp)
                            }
                        },
                        hapticsEnabled = hapticsEnabled,
                        testTag = "monikers_deck_pick_${deckFull.deck.id}"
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
                        players.size < 2 -> "Need 2 Players"
                        totalSelectedCards == 0 -> "Pick a Deck"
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
                    testTag = "monikers_start_game_button"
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

    if (showCurateDialog) {
        PicoboomActionModal(
            title = "CURATED DECK (${curatedPreview.size})",
            subtitle = "Swap any unfamiliar name before the match begins.",
            headerColor = PicoMagenta,
            iconKind = StickerIconKind.REFRESH_SPIN,
            primaryLabel = "Done",
            onPrimaryClick = { showCurateDialog = false },
            dismissLabel = "Reshuffle All",
            onDismiss = onRefreshCurated,
            hapticsEnabled = hapticsEnabled,
            bodyContent = {
                LazyColumn(
                    modifier = Modifier
                        .fillMaxWidth()
                        .heightIn(max = 260.dp),
                    verticalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    items(curatedPreview, key = { it.id }) { card ->
                        Surface(
                            shape = RoundedCornerShape(16.dp),
                            color = themeColors.surfaceInput,
                            border = BorderStroke(1.dp, themeColors.subtleBorder),
                            modifier = Modifier.fillMaxWidth()
                        ) {
                            Row(
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .padding(horizontal = 14.dp, vertical = 10.dp),
                                verticalAlignment = Alignment.CenterVertically,
                                horizontalArrangement = Arrangement.SpaceBetween
                            ) {
                                Column(modifier = Modifier.weight(1f)) {
                                    Text(
                                        text = card.name,
                                        fontFamily = RubikFontFamily,
                                        fontWeight = FontWeight.Bold,
                                        fontSize = 14.sp,
                                        color = themeColors.primaryText,
                                        maxLines = 1,
                                        overflow = TextOverflow.Ellipsis
                                    )
                                    if (card.hint.isNotBlank()) {
                                        Text(
                                            text = card.hint,
                                            fontFamily = NunitoFontFamily,
                                            fontWeight = FontWeight.Bold,
                                            fontSize = 12.sp,
                                            color = themeColors.mutedCaption,
                                            maxLines = 1,
                                            overflow = TextOverflow.Ellipsis
                                        )
                                    }
                                }
                                Spacer(modifier = Modifier.width(8.dp))
                                Box(
                                    modifier = Modifier
                                        .size(48.dp)
                                        .clip(CircleShape)
                                        .clickable(role = Role.Button) {
                                            if (hapticsEnabled) haptic.performHapticFeedback(HapticFeedbackType.TextHandleMove)
                                            onSwapCuratedCard(card.id)
                                        },
                                    contentAlignment = Alignment.Center
                                ) {
                                    Box(
                                        modifier = Modifier
                                            .size(38.dp)
                                            .clip(CircleShape)
                                            .background(PicoMagenta),
                                        contentAlignment = Alignment.Center
                                    ) {
                                        StickerIcon(
                                            kind = StickerIconKind.REFRESH_SPIN,
                                            contentDescription = "Swap ${card.name}",
                                            size = 20.dp
                                        )
                                    }
                                }
                            }
                        }
                    }
                }
            }
        )
    }
}

@Composable
private fun MonikersStyleCard(
    title: String,
    subtitle: String,
    iconKind: StickerIconKind,
    selected: Boolean,
    accentColor: Color,
    onClick: () -> Unit,
    hapticsEnabled: Boolean,
    modifier: Modifier = Modifier,
    testTag: String = ""
) {
    val themeColors = PicoboomTheme.colors
    val haptic = LocalHapticFeedback.current
    val borderColor by animateColorAsState(
        targetValue = if (selected) accentColor else themeColors.subtleBorder,
        animationSpec = tween(180),
        label = "monikersStyleBorder"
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
