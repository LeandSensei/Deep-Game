package com.example.ui.screens

import android.net.Uri
import androidx.activity.compose.BackHandler
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.WindowInsets
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.safeDrawing
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.layout.windowInsetsPadding
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.DisposableEffect
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalView
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.audio.AudioMood
import com.example.audio.HeaderMuteButton
import com.example.audio.LocalPartyAudio
import com.example.audio.PartyAudioEffect
import com.example.audio.SfxKind
import com.example.data.PartyPackDeckFull
import com.example.data.PlayerGroupWithPlayers
import com.example.referee.ModeRefereeBadge
import com.example.ui.components.AnimatedGradientBackdrop
import com.example.ui.components.ArcadeCornerNavTab
import com.example.ui.components.ArcadePanelCard
import com.example.ui.components.ChunkyPillButton
import com.example.ui.components.ComicSunburstBackground
import com.example.ui.components.DeepGameMascot
import com.example.ui.components.DoubleOutlinedStickerText
import com.example.ui.components.FullBleedTopBar
import com.example.ui.components.InGameLoserSettingsSheet
import com.example.ui.components.InGameTutorialDialog
import com.example.ui.components.LocalLoserConsequences
import com.example.ui.components.LoserConsequenceRouletteSheet
import com.example.ui.components.MascotKind
import com.example.ui.components.MascotMood
import com.example.ui.components.PicoboomActionModal
import com.example.ui.components.PicoboomInputFieldRow
import com.example.ui.components.PicoboomLookAwayDrawer
import com.example.ui.components.PicoboomQuitSheet
import com.example.ui.components.PlayerAvatar
import com.example.ui.components.StickerIconButton
import com.example.ui.components.StickerIconKind
import com.example.ui.theme.JetInk
import com.example.ui.theme.NunitoFontFamily
import com.example.ui.theme.PicoElectricGreen
import com.example.ui.theme.PicoCobalt
import com.example.ui.theme.PicoGold
import com.example.ui.theme.PicoLime
import com.example.ui.theme.PicoMagenta
import com.example.ui.theme.PicoViolet
import com.example.ui.theme.PicoboomTheme
import com.example.ui.theme.PureWhite
import com.example.ui.theme.RubikFontFamily
import com.example.viewmodel.HugotPhase
import com.example.viewmodel.HugotSessionState
import com.example.viewmodel.MainGameMode

@Composable
fun HugotSetupScreen(
    groups: List<PlayerGroupWithPlayers>,
    selectedGroupId: String?,
    packs: List<PartyPackDeckFull>,
    selectedPackId: String?,
    hapticsEnabled: Boolean,
    onBack: () -> Unit,
    onSelectGroup: (String) -> Unit,
    onSelectPack: (String) -> Unit,
    onAddPlayer: (groupId: String, name: String, photoUri: Uri?) -> Unit,
    onOpenDeckManager: () -> Unit,
    onStartGame: (targetScore: Int) -> Unit
) {
    val activeGroup = groups.find { it.group.id == selectedGroupId } ?: groups.firstOrNull()
    val activePack = packs.find { it.deck.id == selectedPackId } ?: packs.firstOrNull()
    val canStart = (activeGroup?.players?.size ?: 0) >= 2
    var targetScore by remember { mutableIntStateOf(5) }
    var showAddPlayerDialog by remember { mutableStateOf(false) }

    BackHandler(onBack = onBack)

    val themeColors = PicoboomTheme.colors

    ComicSunburstBackground(primaryRed = themeColors.stageBg, mode = MainGameMode.HUGOT) {
        Column(
            modifier = Modifier
                .fillMaxSize()
                .windowInsetsPadding(WindowInsets.safeDrawing)
                .padding(horizontal = 20.dp, vertical = 14.dp)
                .widthIn(max = 580.dp)
                .align(Alignment.Center)
        ) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                StickerIconButton(
                    iconKind = StickerIconKind.BACK_ARROW,
                    contentDescription = "Back",
                    onClick = onBack,
                    containerColor = PicoGold,
                    hapticsEnabled = hapticsEnabled,
                    testTag = "hugot_setup_back"
                )
                DoubleOutlinedStickerText(
                    text = "HUGOT",
                    fontSize = 26.sp,
                    fillColor = PicoMagenta
                )
                Row(horizontalArrangement = Arrangement.spacedBy(8.dp), verticalAlignment = Alignment.CenterVertically) {
                    HeaderMuteButton(sizeDp = 42)
                    StickerIconButton(
                        iconKind = StickerIconKind.ADD_PLUS,
                        contentDescription = "Add Player",
                        onClick = { showAddPlayerDialog = true },
                        containerColor = PicoLime,
                        hapticsEnabled = hapticsEnabled,
                        testTag = "hugot_add_player"
                    )
                }
            }

            Spacer(Modifier.height(10.dp))

            LazyColumn(
                modifier = Modifier.weight(1f).fillMaxWidth(),
                verticalArrangement = Arrangement.spacedBy(14.dp)
            ) {
                item {
                    Box(modifier = Modifier.fillMaxWidth(), contentAlignment = Alignment.Center) {
                        DeepGameMascot(kind = MascotKind.SPROUT_POET, size = 66.dp, mood = MascotMood.WARM)
                    }
                }
                item {
                    Text("PLAYER CIRCLE", fontFamily = RubikFontFamily, fontWeight = FontWeight.Black, fontSize = 13.sp, color = themeColors.primaryText)
                    Spacer(Modifier.height(6.dp))
                    LazyRow(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                        items(groups, key = { it.group.id }) { gw ->
                            val selected = gw.group.id == activeGroup?.group?.id
                            Surface(
                                onClick = { onSelectGroup(gw.group.id) },
                                shape = RoundedCornerShape(50),
                                color = if (selected) PicoMagenta else themeColors.panelBg,
                                border = BorderStroke(3.dp, themeColors.borderInk),
                                modifier = Modifier.height(48.dp)
                            ) {
                                Box(contentAlignment = Alignment.Center, modifier = Modifier.padding(horizontal = 16.dp)) {
                                    Text("${gw.group.name} (${gw.players.size})", fontFamily = RubikFontFamily, fontWeight = FontWeight.Black, color = if (selected) PureWhite else themeColors.primaryText)
                                }
                            }
                        }
                    }
                }

                item {
                    Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween, verticalAlignment = Alignment.CenterVertically) {
                        Text("HUGOT PACK", fontFamily = RubikFontFamily, fontWeight = FontWeight.Black, fontSize = 13.sp, color = themeColors.primaryText)
                        ArcadeCornerNavTab(
                            text = "EDIT",
                            iconKind = StickerIconKind.EDIT_PENCIL,
                            containerColor = PicoGold,
                            onClick = onOpenDeckManager,
                            hapticsEnabled = hapticsEnabled
                        )
                    }
                    Spacer(Modifier.height(6.dp))
                    LazyRow(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                        items(packs, key = { it.deck.id }) { p ->
                            val selected = p.deck.id == activePack?.deck?.id
                            ArcadePanelCard(
                                onClick = { onSelectPack(p.deck.id) },
                                containerColor = if (selected) PicoMagenta else themeColors.panelBg,
                                cornerRadius = 18.dp,
                                lipHeight = 4.dp,
                                hapticsEnabled = hapticsEnabled
                            ) {
                                Box(contentAlignment = Alignment.Center, modifier = Modifier.padding(horizontal = 16.dp, vertical = 12.dp)) {
                                    Text("${p.deck.emoji} ${p.deck.name} (${p.totalCount})", fontFamily = RubikFontFamily, fontWeight = FontWeight.Black, color = if (selected) PureWhite else themeColors.primaryText)
                                }
                            }
                        }
                    }
                }

                item {
                    Text("POINTS TO WIN", fontFamily = RubikFontFamily, fontWeight = FontWeight.Black, fontSize = 13.sp, color = themeColors.primaryText)
                    Spacer(Modifier.height(6.dp))
                    Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                        listOf(3, 5, 7, 10).forEach { pts ->
                            val selected = targetScore == pts
                            Surface(
                                onClick = { targetScore = pts },
                                shape = RoundedCornerShape(50),
                                color = if (selected) PicoGold else themeColors.panelBg,
                                border = BorderStroke(3.dp, themeColors.borderInk),
                                modifier = Modifier.weight(1f).height(48.dp)
                            ) {
                                Box(contentAlignment = Alignment.Center) {
                                    Text("$pts PTS", fontFamily = RubikFontFamily, fontWeight = FontWeight.Black, color = if (selected) JetInk else themeColors.primaryText)
                                }
                            }
                        }
                    }
                }

                item {
                    Text("PLAYERS (${activeGroup?.players?.size ?: 0})", fontFamily = RubikFontFamily, fontWeight = FontWeight.Black, fontSize = 13.sp, color = themeColors.primaryText)
                    Spacer(Modifier.height(8.dp))
                    LazyRow(horizontalArrangement = Arrangement.spacedBy(10.dp)) {
                        items(activeGroup?.players.orEmpty(), key = { it.id }) { p ->
                            Column(horizontalAlignment = Alignment.CenterHorizontally) {
                                PlayerAvatar(name = p.name, photoDataUrl = p.photoDataUrl, size = 48.dp)
                                Spacer(Modifier.height(4.dp))
                                Text(p.name, fontFamily = NunitoFontFamily, fontWeight = FontWeight.Bold, fontSize = 12.sp, color = themeColors.primaryText, maxLines = 1, overflow = TextOverflow.Ellipsis)
                            }
                        }
                    }
                }
            }

            Spacer(Modifier.height(12.dp))
            ChunkyPillButton(
                text = if (canStart) "START HUGOT" else "NEED 2+ PLAYERS",
                onClick = { onStartGame(targetScore) },
                enabled = canStart,
                containerColor = PicoMagenta,
                lipColor = themeColors.borderInk,
                contentColor = PureWhite,
                stickerIcon = StickerIconKind.PLAY_TRIANGLE,
                height = 62.dp,
                fontSize = 19.sp,
                hapticsEnabled = hapticsEnabled,
                modifier = Modifier.fillMaxWidth(),
                testTag = "hugot_start_button"
            )
        }
    }

    if (showAddPlayerDialog && activeGroup != null) {
        QuickAddPlayerDialog(
            groupName = activeGroup.group.name,
            onDismiss = { showAddPlayerDialog = false },
            onAdd = { name, uri ->
                onAddPlayer(activeGroup.group.id, name, uri)
                showAddPlayerDialog = false
            }
        )
    }
}

@Composable
fun HugotPlayScreen(
    state: HugotSessionState,
    hapticsEnabled: Boolean,
    onOpenPickerShield: () -> Unit,
    onRevealHand: () -> Unit,
    onSwapCard: (playerId: String, index: Int) -> Unit,
    onPickWord: (playerId: String, word: String) -> Unit,
    onAwardWinner: (winnerId: String) -> Unit,
    onNextRound: () -> Unit,
    onExitToMenu: () -> Unit
) {
    val view = LocalView.current
    DisposableEffect(view) {
        view.keepScreenOn = true
        onDispose { view.keepScreenOn = false }
    }

    val loserConsequences = LocalLoserConsequences.current
    var showExitDialog by remember { mutableStateOf(false) }
    var showTutorial by remember { mutableStateOf(false) }
    var showSettingsSheet by remember { mutableStateOf(false) }
    var showConsequenceRoulette by remember { mutableStateOf(false) }
    var hasSpunGameOver by remember { mutableStateOf(false) }
    var swapMode by remember(state.pickerCursor, state.roundNumber) { mutableStateOf(false) }

    LaunchedEffect(state.phase, loserConsequences.enabled) {
        if (state.phase != HugotPhase.GAME_OVER) {
            hasSpunGameOver = false
        } else if (loserConsequences.enabled && !hasSpunGameOver) {
            hasSpunGameOver = true
            showConsequenceRoulette = true
        }
    }
    BackHandler { showExitDialog = true }

    val mascotMood = when (state.phase) {
        HugotPhase.ROUND_WINNER, HugotPhase.GAME_OVER -> MascotMood.CELEBRATING
        HugotPhase.PLAYER_PICK_SHIELD -> MascotMood.ALERT
        else -> MascotMood.WARM
    }

    val audio = LocalPartyAudio.current
    PartyAudioEffect(
        mood = if (state.phase == HugotPhase.GAME_OVER) AudioMood.VICTORY_FANFARE else AudioMood.COZY_CHILL
    )

    LaunchedEffect(state.phase, state.roundNumber) {
        when (state.phase) {
            HugotPhase.PLAYER_PICK_WORD,
            HugotPhase.REVEAL_AND_DELIVER -> audio.playSfx(SfxKind.CARD_FLIP)
            HugotPhase.ROUND_WINNER -> audio.playSfx(SfxKind.SCORE_UP)
            HugotPhase.GAME_OVER -> audio.playSfx(SfxKind.WIN_FANFARE)
            else -> Unit
        }
    }

    val themeColors = PicoboomTheme.colors

    AnimatedGradientBackdrop(
        topColor = PicoMagenta.copy(alpha = if (themeColors.isDark) 0.38f else 0.72f),
        bottomColor = themeColors.stageBg,
        mode = MainGameMode.HUGOT,
        celebrating = state.phase == HugotPhase.ROUND_WINNER || state.phase == HugotPhase.GAME_OVER
    ) {
        Column(
            modifier = Modifier
                .fillMaxSize()
                .windowInsetsPadding(WindowInsets.safeDrawing)
                .padding(start = 20.dp, end = 20.dp, top = 20.dp, bottom = 26.dp)
                .widthIn(max = 580.dp)
                .align(Alignment.Center)
        ) {
            FullBleedTopBar(
                onExit = { showExitDialog = true },
                exitDescription = "Exit Game",
                exitTestTag = "hugot_exit_button",
                buttonContainerColor = themeColors.panelBg,
                centerContent = {
                    Surface(
                        shape = RoundedCornerShape(50),
                        color = themeColors.panelBg,
                        border = BorderStroke(2.5.dp, themeColors.borderInk)
                    ) {
                        Text(
                            text = "ROUND ${state.roundNumber} • FIRST TO ${state.targetScore}",
                            fontFamily = RubikFontFamily,
                            fontWeight = FontWeight.Black,
                            fontSize = 13.sp,
                            color = themeColors.primaryText,
                            modifier = Modifier.padding(horizontal = 14.dp, vertical = 6.dp)
                        )
                    }
                },
                rightActions = {
                    StickerIconButton(
                        iconKind = StickerIconKind.SETTINGS_GEAR,
                        contentDescription = "Game Settings",
                        onClick = { showSettingsSheet = true },
                        containerColor = PicoCobalt,
                        hapticsEnabled = hapticsEnabled,
                        testTag = "hugot_settings_button"
                    )
                    Spacer(Modifier.width(8.dp))
                    StickerIconButton(
                        iconKind = StickerIconKind.HELP_QUESTION,
                        contentDescription = "How to Play",
                        onClick = { showTutorial = true },
                        containerColor = PicoGold,
                        hapticsEnabled = hapticsEnabled,
                        testTag = "hugot_help_button"
                    )
                }
            )
            Spacer(Modifier.height(6.dp))
            ModeRefereeBadge(mode = MainGameMode.HUGOT, modifier = Modifier.align(Alignment.CenterHorizontally))

            Spacer(Modifier.height(10.dp))

            Column(
                modifier = Modifier
                    .weight(1f)
                    .fillMaxWidth()
                    .verticalScroll(rememberScrollState()),
                horizontalAlignment = Alignment.CenterHorizontally,
                verticalArrangement = Arrangement.Center
            ) {
                DeepGameMascot(kind = MascotKind.SPROUT_POET, mood = mascotMood, size = 76.dp, animate = true)
                Spacer(Modifier.height(14.dp))

                when (state.phase) {
                    HugotPhase.MASTER_REVEAL_PROMPT -> {
                        Surface(
                            shape = RoundedCornerShape(50),
                            color = PicoGold,
                            border = BorderStroke(2.5.dp, themeColors.borderInk)
                        ) {
                            Text(
                                text = "HUGOT MASTER: ${state.currentMaster?.name?.uppercase().orEmpty()}",
                                fontFamily = RubikFontFamily,
                                fontWeight = FontWeight.Black,
                                fontSize = 13.sp,
                                color = JetInk,
                                modifier = Modifier.padding(horizontal = 14.dp, vertical = 6.dp)
                            )
                        }
                        Spacer(Modifier.height(10.dp))
                        ArcadePanelCard(
                            containerColor = themeColors.panelBg,
                            cornerRadius = 26.dp,
                            lipHeight = 5.dp,
                            modifier = Modifier.fillMaxWidth()
                        ) {
                            Text(
                                text = state.currentPrompt,
                                fontFamily = RubikFontFamily,
                                fontWeight = FontWeight.Black,
                                fontSize = 23.sp,
                                lineHeight = 30.sp,
                                color = themeColors.primaryText,
                                textAlign = TextAlign.Center,
                                modifier = Modifier.fillMaxWidth().padding(24.dp)
                            )
                        }
                        Spacer(Modifier.height(22.dp))
                        ChunkyPillButton(
                            text = "PASS PHONE",
                            onClick = onOpenPickerShield,
                            containerColor = PicoLime,
                            lipColor = themeColors.borderInk,
                            contentColor = JetInk,
                            stickerIcon = StickerIconKind.PLAY_TRIANGLE,
                            height = 60.dp,
                            fontSize = 19.sp,
                            hapticsEnabled = hapticsEnabled,
                            modifier = Modifier.fillMaxWidth(),
                            testTag = "hugot_open_shield"
                        )
                    }

                    HugotPhase.PLAYER_PICK_SHIELD -> {
                        val picker = state.currentSinglePhonePicker
                        PicoboomLookAwayDrawer(
                            mascot = MascotKind.SPROUT_POET,
                            headline = "PASS PHONE!",
                            badgeText = "",
                            playerName = picker?.name ?: "PLAYER",
                            playerPhoto = picker?.photoDataUrl.orEmpty(),
                            subtitle = "Only ${picker?.name ?: "you"} peeks",
                            primaryButtonText = "PEEK",
                            onPrimaryClick = onRevealHand,
                            accentColor = PicoCobalt,
                            primaryButtonColor = PicoLime,
                            primaryStickerIcon = StickerIconKind.EYE_PEEK,
                            hapticsEnabled = hapticsEnabled,
                            testTag = "hugot_reveal_hand"
                        )
                    }

                    HugotPhase.PLAYER_PICK_WORD -> {
                        val picker = state.currentSinglePhonePicker
                        val pid = picker?.id.orEmpty()
                        val hand = state.handsByPlayerId[pid].orEmpty()
                        val hasSwapped = pid in state.swappedThisRoundIds

                        ArcadePanelCard(
                            containerColor = PicoGold,
                            cornerRadius = 18.dp,
                            lipHeight = 4.dp,
                            modifier = Modifier.fillMaxWidth()
                        ) {
                            Text(
                                text = state.currentPrompt,
                                fontFamily = NunitoFontFamily,
                                fontWeight = FontWeight.Bold,
                                fontSize = 15.sp,
                                color = JetInk,
                                textAlign = TextAlign.Center,
                                modifier = Modifier.fillMaxWidth().padding(14.dp)
                            )
                        }
                        Spacer(Modifier.height(12.dp))
                        Text(
                            text = if (swapMode) "TAP CARD TO SWAP" else "${picker?.name.orEmpty()}: PICK 1 WORD",
                            fontFamily = RubikFontFamily,
                            fontWeight = FontWeight.Black,
                            fontSize = 15.sp,
                            color = themeColors.primaryText
                        )
                        Spacer(Modifier.height(10.dp))
                        hand.forEachIndexed { idx, word ->
                            ArcadePanelCard(
                                onClick = {
                                    if (swapMode) {
                                        onSwapCard(pid, idx)
                                        swapMode = false
                                    } else {
                                        onPickWord(pid, word)
                                    }
                                },
                                containerColor = if (swapMode) PicoGold else themeColors.panelBg,
                                cornerRadius = 18.dp,
                                lipHeight = 4.dp,
                                hapticsEnabled = hapticsEnabled,
                                modifier = Modifier.fillMaxWidth().padding(vertical = 4.dp).heightIn(min = 52.dp)
                            ) {
                                Box(contentAlignment = Alignment.Center, modifier = Modifier.fillMaxWidth().padding(horizontal = 18.dp, vertical = 14.dp)) {
                                    Text(
                                        text = if (swapMode) "SWAP \"$word\"" else word,
                                        fontFamily = RubikFontFamily,
                                        fontWeight = FontWeight.Black,
                                        fontSize = 18.sp,
                                        color = if (swapMode) JetInk else themeColors.primaryText
                                    )
                                }
                            }
                        }
                        if (!hasSwapped) {
                            Spacer(Modifier.height(10.dp))
                            ChunkyPillButton(
                                text = if (swapMode) "CANCEL" else "SWAP CARD",
                                onClick = { swapMode = !swapMode },
                                containerColor = PicoViolet,
                                lipColor = themeColors.borderInk,
                                contentColor = PureWhite,
                                stickerIcon = StickerIconKind.REFRESH_SPIN,
                                height = 52.dp,
                                fontSize = 15.sp,
                                hapticsEnabled = hapticsEnabled,
                                modifier = Modifier.fillMaxWidth(),
                                testTag = "hugot_swap_toggle"
                            )
                        }
                    }

                    HugotPhase.REVEAL_AND_DELIVER -> {
                        Text(
                            text = "DROP YOUR HUGOT ALOUD!",
                            fontFamily = RubikFontFamily,
                            fontWeight = FontWeight.Black,
                            fontSize = 15.sp,
                            color = themeColors.primaryText
                        )
                        Spacer(Modifier.height(8.dp))
                        ArcadePanelCard(
                            containerColor = themeColors.panelBg,
                            cornerRadius = 20.dp,
                            lipHeight = 4.dp,
                            modifier = Modifier.fillMaxWidth()
                        ) {
                            Text(
                                text = state.currentPrompt,
                                fontFamily = RubikFontFamily,
                                fontWeight = FontWeight.Black,
                                fontSize = 19.sp,
                                color = themeColors.primaryText,
                                textAlign = TextAlign.Center,
                                modifier = Modifier.fillMaxWidth().padding(16.dp)
                            )
                        }
                        Spacer(Modifier.height(12.dp))
                        Text(
                            text = "${state.currentMaster?.name.orEmpty()} taps the winner (+1 pt):",
                            fontFamily = NunitoFontFamily,
                            fontWeight = FontWeight.Bold,
                            fontSize = 14.sp,
                            color = themeColors.primaryText
                        )
                        Spacer(Modifier.height(8.dp))
                        state.pickerOrder.forEach { poet ->
                            val word = state.chosenWordByPlayerId[poet.id].orEmpty()
                            ArcadePanelCard(
                                onClick = { onAwardWinner(poet.id) },
                                containerColor = PicoCobalt,
                                cornerRadius = 18.dp,
                                lipHeight = 4.dp,
                                hapticsEnabled = hapticsEnabled,
                                modifier = Modifier.fillMaxWidth().padding(vertical = 4.dp).heightIn(min = 54.dp)
                            ) {
                                Row(
                                    modifier = Modifier.fillMaxWidth().padding(horizontal = 16.dp, vertical = 14.dp),
                                    horizontalArrangement = Arrangement.SpaceBetween,
                                    verticalAlignment = Alignment.CenterVertically
                                ) {
                                    Text(poet.name, fontFamily = RubikFontFamily, fontWeight = FontWeight.Black, fontSize = 16.sp, color = PureWhite)
                                    Surface(
                                        shape = RoundedCornerShape(50),
                                        color = PicoGold,
                                        border = BorderStroke(2.dp, themeColors.borderInk)
                                    ) {
                                        Text("\"$word\"", fontFamily = RubikFontFamily, fontWeight = FontWeight.Black, fontSize = 15.sp, color = JetInk, modifier = Modifier.padding(horizontal = 10.dp, vertical = 4.dp))
                                    }
                                }
                            }
                        }
                    }

                    HugotPhase.ROUND_WINNER -> {
                        val winnerName = state.players.find { it.id == state.lastRoundWinnerId }?.name ?: "Winner"
                        DoubleOutlinedStickerText(text = "+1 TO ${winnerName.uppercase()}!", fontSize = 30.sp, fillColor = PicoGold)
                        Spacer(Modifier.height(14.dp))
                        HugotScoreboardList(state)
                        Spacer(Modifier.height(20.dp))
                        ChunkyPillButton(
                            text = "NEXT ROUND",
                            onClick = onNextRound,
                            containerColor = PicoLime,
                            lipColor = themeColors.borderInk,
                            contentColor = JetInk,
                            stickerIcon = StickerIconKind.PLAY_TRIANGLE,
                            height = 60.dp,
                            fontSize = 18.sp,
                            hapticsEnabled = hapticsEnabled,
                            modifier = Modifier.fillMaxWidth(),
                            testTag = "hugot_next_round"
                        )
                    }

                    HugotPhase.GAME_OVER -> {
                        DoubleOutlinedStickerText(
                            text = "${state.overallWinner?.name?.uppercase() ?: "CHAMPION"} WINS!",
                            fontSize = 32.sp,
                            fillColor = PicoGold
                        )
                        Spacer(Modifier.height(8.dp))
                        Text("Official Hugot Master of the Table!", fontFamily = NunitoFontFamily, fontWeight = FontWeight.Bold, fontSize = 16.sp, color = themeColors.primaryText)
                        Spacer(Modifier.height(16.dp))
                        HugotScoreboardList(state)
                        Spacer(Modifier.height(20.dp))
                        ChunkyPillButton(
                            text = "DONE",
                            onClick = onExitToMenu,
                            containerColor = PicoGold,
                            lipColor = themeColors.borderInk,
                            contentColor = JetInk,
                            height = 60.dp,
                            fontSize = 18.sp,
                            hapticsEnabled = hapticsEnabled,
                            modifier = Modifier.fillMaxWidth(),
                            testTag = "hugot_game_over_done"
                        )
                    }
                }
            }
        }
    }

    if (showSettingsSheet) {
        InGameLoserSettingsSheet(
            mode = MainGameMode.HUGOT,
            hapticsEnabled = hapticsEnabled,
            onDismiss = { showSettingsSheet = false }
        )
    }
    if (showConsequenceRoulette) {
        val loserName = state.players.minByOrNull { state.scoresByPlayerId[it.id] ?: 0 }?.name ?: "CHALLENGERS"
        LoserConsequenceRouletteSheet(
            loserLabel = loserName,
            mascot = MascotKind.SPROUT_POET,
            doneButtonText = "DONE",
            hapticsEnabled = hapticsEnabled,
            onDone = { showConsequenceRoulette = false }
        )
    }
    if (showTutorial) InGameTutorialDialog(MainGameMode.HUGOT, hapticsEnabled) { showTutorial = false }
    if (showExitDialog) {
        ConfirmExitGameDialog(
            onStay = { showExitDialog = false },
            onExit = { showExitDialog = false; onExitToMenu() }
        )
    }
}

@Composable
private fun HugotScoreboardList(state: HugotSessionState) {
    val themeColors = PicoboomTheme.colors
    Column(verticalArrangement = Arrangement.spacedBy(8.dp), modifier = Modifier.fillMaxWidth()) {
        state.players.sortedByDescending { state.scoresByPlayerId[it.id] ?: 0 }.forEachIndexed { idx, p ->
            val fg = if (idx == 0) JetInk else themeColors.primaryText
            ArcadePanelCard(
                containerColor = if (idx == 0) PicoGold else themeColors.panelBg,
                cornerRadius = 16.dp,
                lipHeight = 4.dp,
                modifier = Modifier.fillMaxWidth()
            ) {
                Row(
                    modifier = Modifier.fillMaxWidth().padding(horizontal = 16.dp, vertical = 12.dp),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Text(p.name, fontFamily = RubikFontFamily, fontWeight = FontWeight.Black, fontSize = 16.sp, color = fg)
                    Text("${state.scoresByPlayerId[p.id] ?: 0} / ${state.targetScore}", fontFamily = RubikFontFamily, fontWeight = FontWeight.Black, fontSize = 16.sp, color = fg)
                }
            }
        }
    }
}

@Composable
internal fun QuickAddPlayerDialog(
    groupName: String,
    onDismiss: () -> Unit,
    onAdd: (name: String, photoUri: Uri?) -> Unit
) {
    var name by remember { mutableStateOf("") }
    PicoboomActionModal(
        title = "ADD TO $groupName",
        subtitle = "Add a new player to this group.",
        headerColor = PicoElectricGreen,
        iconKind = StickerIconKind.PLAYERS_GROUP,
        primaryLabel = "Add Player",
        primaryEnabled = name.isNotBlank(),
        primaryButtonColor = PicoElectricGreen,
        primaryButtonContentColor = JetInk,
        onPrimaryClick = { onAdd(name.trim(), null) },
        dismissLabel = "Cancel",
        onDismiss = onDismiss,
        bodyContent = {
            PicoboomInputFieldRow(
                value = name,
                onValueChange = { name = it.take(24) },
                placeholder = "Player name",
                onClearOrRemove = if (name.isNotEmpty()) { { name = "" } } else null
            )
        }
    )
}

@Composable
internal fun ConfirmExitGameDialog(
    onStay: () -> Unit,
    onExit: () -> Unit
) {
    PicoboomQuitSheet(
        title = "QUIT GAME?",
        subtitle = "Current round progress will end.",
        quitLabel = "Quit",
        keepPlayingLabel = "Keep Playing",
        onKeepPlaying = onStay,
        onQuit = onExit
    )
}
