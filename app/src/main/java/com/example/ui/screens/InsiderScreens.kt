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
import androidx.compose.ui.graphics.Color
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
import com.example.referee.VoiceRefereeMicBar
import com.example.referee.rememberOfflineVoiceReferee
import com.example.ui.components.AnimatedGradientBackdrop
import com.example.ui.components.ArcadeCornerNavTab
import com.example.ui.components.ArcadePanelCard
import com.example.ui.components.ArcadeRockerSwitch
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
import com.example.ui.components.PicoboomLookAwayDrawer
import com.example.ui.components.PicoboomSelectionRow
import com.example.ui.components.PlayerAvatar
import com.example.ui.components.StickerIconButton
import com.example.ui.components.StickerIconKind
import com.example.ui.theme.JetInk
import com.example.ui.theme.NunitoFontFamily
import com.example.ui.theme.PicoCobalt
import com.example.ui.theme.PicoGold
import com.example.ui.theme.PicoLime
import com.example.ui.theme.PicoMagenta
import com.example.ui.theme.PicoViolet
import com.example.ui.theme.PicoboomTheme
import com.example.ui.theme.PureWhite
import com.example.ui.theme.RubikFontFamily
import com.example.ui.theme.picoboomForegroundOn
import com.example.viewmodel.InsiderPhase
import com.example.viewmodel.InsiderRole
import com.example.viewmodel.InsiderSessionState
import com.example.viewmodel.InsiderVariation
import com.example.viewmodel.MainGameMode

@Composable
fun InsiderSetupScreen(
    groups: List<PlayerGroupWithPlayers>,
    selectedGroupId: String?,
    packs: List<PartyPackDeckFull>,
    selectedPackId: String?,
    initialVariation: InsiderVariation = InsiderVariation.CLASSIC,
    hapticsEnabled: Boolean,
    onBack: () -> Unit,
    onSelectGroup: (String) -> Unit,
    onSelectPack: (String) -> Unit,
    onAddPlayer: (groupId: String, name: String, photoUri: Uri?) -> Unit,
    onOpenDeckManager: () -> Unit,
    onStartGame: (variation: InsiderVariation, quizSecondsTotal: Int, teamBattleRequested: Boolean) -> Unit
) {
    val themeColors = PicoboomTheme.colors
    val activeGroup = groups.find { it.group.id == selectedGroupId } ?: groups.firstOrNull()
    val activePack = packs.find { it.deck.id == selectedPackId } ?: packs.firstOrNull()
    val playerCount = activeGroup?.players?.size ?: 0
    val canStart = playerCount >= 3

    var variation by remember(initialVariation) { mutableStateOf(initialVariation) }
    var quizSeconds by remember { mutableIntStateOf(300) }
    var teamBattle by remember { mutableStateOf(false) }
    var showAddPlayerDialog by remember { mutableStateOf(false) }

    BackHandler(onBack = onBack)

    ComicSunburstBackground(primaryRed = themeColors.stageBg) {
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
                    testTag = "insider_setup_back"
                )
                DoubleOutlinedStickerText(
                    text = "INSIDER",
                    fontSize = 26.sp,
                    fillColor = PicoCobalt
                )
                Row(horizontalArrangement = Arrangement.spacedBy(8.dp), verticalAlignment = Alignment.CenterVertically) {
                    HeaderMuteButton(sizeDp = 42)
                    StickerIconButton(
                        iconKind = StickerIconKind.ADD_PLUS,
                        contentDescription = "Add Player",
                        onClick = { showAddPlayerDialog = true },
                        containerColor = PicoLime,
                        hapticsEnabled = hapticsEnabled,
                        testTag = "insider_add_player"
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
                        DeepGameMascot(kind = MascotKind.MYSTERY_MASK, mood = MascotMood.NEUTRAL, size = 76.dp)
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
                                color = if (selected) PicoCobalt else themeColors.panelBg,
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
                    Text("EDITION", fontFamily = RubikFontFamily, fontWeight = FontWeight.Black, fontSize = 13.sp, color = themeColors.primaryText)
                    Spacer(Modifier.height(6.dp))
                    Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                        InsiderVariation.entries.forEach { v ->
                            val selected = variation == v
                            ArcadePanelCard(
                                onClick = { variation = v },
                                containerColor = if (selected) PicoCobalt else themeColors.panelBg,
                                cornerRadius = 18.dp,
                                lipHeight = 4.dp,
                                hapticsEnabled = hapticsEnabled,
                                modifier = Modifier.weight(1f).heightIn(min = 56.dp)
                            ) {
                                Column(
                                    horizontalAlignment = Alignment.CenterHorizontally,
                                    verticalArrangement = Arrangement.Center,
                                    modifier = Modifier.fillMaxWidth().padding(12.dp)
                                ) {
                                    Text(v.label, fontFamily = RubikFontFamily, fontWeight = FontWeight.Black, color = if (selected) PureWhite else themeColors.primaryText)
                                    Text(
                                        text = if (v == InsiderVariation.CLASSIC) "Core 20-Q Deduction" else "Follower 6+ • Off-Limits",
                                        fontFamily = NunitoFontFamily,
                                        fontWeight = FontWeight.Bold,
                                        fontSize = 11.sp,
                                        color = if (selected) PureWhite.copy(alpha = 0.85f) else themeColors.secondaryText,
                                        textAlign = TextAlign.Center
                                    )
                                }
                            }
                        }
                    }
                }

                if (variation == InsiderVariation.BLACK) {
                    item {
                        ArcadePanelCard(
                            containerColor = PicoViolet,
                            cornerRadius = 18.dp,
                            lipHeight = 4.dp,
                            modifier = Modifier.fillMaxWidth()
                        ) {
                            Row(
                                modifier = Modifier.fillMaxWidth().padding(horizontal = 16.dp, vertical = 12.dp),
                                horizontalArrangement = Arrangement.SpaceBetween,
                                verticalAlignment = Alignment.CenterVertically
                            ) {
                                Column(modifier = Modifier.weight(1f).padding(end = 10.dp)) {
                                    Text("Team Battle (8+ Players)", fontFamily = RubikFontFamily, fontWeight = FontWeight.Black, fontSize = 15.sp, color = PureWhite)
                                    Text(
                                        text = if (playerCount >= 8) "Splits Commons into Alpha & Beta teams" else "Needs 8+ players (currently $playerCount)",
                                        fontFamily = NunitoFontFamily,
                                        fontWeight = FontWeight.Bold,
                                        fontSize = 12.sp,
                                        color = PureWhite.copy(alpha = 0.85f)
                                    )
                                }
                                ArcadeRockerSwitch(
                                    checked = teamBattle && playerCount >= 8,
                                    onCheckedChange = { if (playerCount >= 8) teamBattle = it },
                                    hapticsEnabled = hapticsEnabled
                                )
                            }
                        }
                    }
                }

                item {
                    Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween, verticalAlignment = Alignment.CenterVertically) {
                        Text("WORD PACK", fontFamily = RubikFontFamily, fontWeight = FontWeight.Black, fontSize = 13.sp, color = themeColors.primaryText)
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
                                containerColor = if (selected) PicoCobalt else themeColors.panelBg,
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
                    Text("QUIZ TIMER", fontFamily = RubikFontFamily, fontWeight = FontWeight.Black, fontSize = 13.sp, color = themeColors.primaryText)
                    Spacer(Modifier.height(6.dp))
                    Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                        listOf(180 to "3 MIN", 240 to "4 MIN", 300 to "5 MIN", 360 to "6 MIN").forEach { (sec, label) ->
                            val selected = quizSeconds == sec
                            Surface(
                                onClick = { quizSeconds = sec },
                                shape = RoundedCornerShape(50),
                                color = if (selected) PicoGold else themeColors.panelBg,
                                border = BorderStroke(3.dp, themeColors.borderInk),
                                modifier = Modifier.weight(1f).height(48.dp)
                            ) {
                                Box(contentAlignment = Alignment.Center) {
                                    Text(label, fontFamily = RubikFontFamily, fontWeight = FontWeight.Black, fontSize = 13.sp, color = if (selected) JetInk else themeColors.primaryText)
                                }
                            }
                        }
                    }
                }

                item {
                    Text("PLAYERS ($playerCount)", fontFamily = RubikFontFamily, fontWeight = FontWeight.Black, fontSize = 13.sp, color = themeColors.primaryText)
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
                text = if (canStart) "DEAL SECRET ROLES" else "NEED 3+ PLAYERS",
                onClick = { onStartGame(variation, quizSeconds, teamBattle && playerCount >= 8) },
                enabled = canStart,
                containerColor = PicoLime,
                lipColor = themeColors.borderInk,
                contentColor = JetInk,
                stickerIcon = StickerIconKind.PLAY_TRIANGLE,
                height = 62.dp,
                fontSize = 19.sp,
                hapticsEnabled = hapticsEnabled,
                modifier = Modifier.fillMaxWidth(),
                testTag = "insider_start_button"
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
fun InsiderPlayScreen(
    state: InsiderSessionState,
    hapticsEnabled: Boolean,
    onRevealRoleCard: () -> Unit,
    onNextRolePeek: () -> Unit,
    onIncrementCounter: (kind: String) -> Unit,
    onMarkWordGuessed: (guesserId: String) -> Unit,
    onOpenVote1Card: () -> Unit,
    onSubmitVote1: (voterId: String, isGuesserInsider: Boolean) -> Unit,
    onOpenVote2Card: () -> Unit,
    onSubmitVote2: (voterId: String, suspectId: String) -> Unit,
    onResolveTieBreak: (suspectId: String) -> Unit,
    onExitToMenu: () -> Unit
) {
    val view = LocalView.current
    DisposableEffect(view) {
        view.keepScreenOn = true
        onDispose { view.keepScreenOn = false }
    }

    val themeColors = PicoboomTheme.colors
    val loserConsequences = LocalLoserConsequences.current
    var showExitDialog by remember { mutableStateOf(false) }
    var showTutorial by remember { mutableStateOf(false) }
    var showSettingsSheet by remember { mutableStateOf(false) }
    var showGuesserPicker by remember { mutableStateOf(false) }
    var showConsequenceRoulette by remember { mutableStateOf(false) }
    var hasSpunResult by remember { mutableStateOf(false) }

    LaunchedEffect(state.phase, loserConsequences.enabled) {
        if (state.phase != InsiderPhase.ROUND_RESULT) {
            hasSpunResult = false
        } else if (loserConsequences.enabled && !hasSpunResult) {
            hasSpunResult = true
            showConsequenceRoulette = true
        }
    }
    BackHandler { showExitDialog = true }

    val mascotMood = when (state.phase) {
        InsiderPhase.ROUND_RESULT -> if (state.commonsWon == true) MascotMood.CELEBRATING else MascotMood.SAD
        InsiderPhase.QUIZ_ACTIVE -> if (state.quizSecondsRemaining <= 30) MascotMood.ALERT else MascotMood.NEUTRAL
        InsiderPhase.ROLE_PEEK_SHIELD, InsiderPhase.DEDUCTION_VOTE_1_SHIELD, InsiderPhase.DEDUCTION_VOTE_2_SHIELD, InsiderPhase.TIE_BREAK_CHOICE -> MascotMood.ALERT
        else -> MascotMood.WARM
    }
    val audio = LocalPartyAudio.current
    val insiderTension = when (state.phase) {
        InsiderPhase.QUIZ_ACTIVE -> if (state.quizSecondsRemaining <= 45) ((45 - state.quizSecondsRemaining) / 45f).coerceIn(0f, 1f) else 0.15f
        InsiderPhase.TIE_BREAK_CHOICE -> 0.70f
        else -> 0f
    }

    PartyAudioEffect(
        mood = when (state.phase) {
            InsiderPhase.QUIZ_ACTIVE -> if (state.quizSecondsRemaining <= 20) AudioMood.TENSION_FAST else AudioMood.MYSTERY_SUSPENSE
            InsiderPhase.ROUND_RESULT -> if (state.commonsWon == true) AudioMood.VICTORY_FANFARE else AudioMood.MYSTERY_SUSPENSE
            else -> AudioMood.MYSTERY_SUSPENSE
        },
        tensionLevel = insiderTension
    )

    LaunchedEffect(state.phase, state.commonsWon) {
        when (state.phase) {
            InsiderPhase.ROLE_PEEK_CARD -> audio.playSfx(SfxKind.CARD_FLIP)
            InsiderPhase.ROUND_RESULT -> audio.playSfx(if (state.commonsWon == true) SfxKind.WIN_FANFARE else SfxKind.BUZZER_BOOM)
            else -> Unit
        }
    }

    LaunchedEffect(state.phase, state.quizSecondsRemaining) {
        if (state.phase == InsiderPhase.QUIZ_ACTIVE && state.quizSecondsRemaining in 1..15) {
            audio.playSfx(if (state.quizSecondsRemaining <= 5) SfxKind.TIMER_URGENT else SfxKind.TIMER_TICK)
        }
    }

    AnimatedGradientBackdrop(
        topColor = PicoCobalt.copy(alpha = if (themeColors.isDark) 0.38f else 0.72f),
        bottomColor = themeColors.stageBg,
        tensionLevel = insiderTension,
        celebrating = state.phase == InsiderPhase.ROUND_RESULT && state.commonsWon == true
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
                exitTestTag = "insider_exit_button",
                buttonContainerColor = PicoMagenta,
                centerContent = {
                    Surface(
                        shape = RoundedCornerShape(50),
                        color = themeColors.panelBg,
                        border = BorderStroke(2.5.dp, themeColors.borderInk)
                    ) {
                        Text(
                            text = state.variation.label.uppercase(),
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
                        testTag = "insider_settings_button"
                    )
                    Spacer(Modifier.width(8.dp))
                    StickerIconButton(
                        iconKind = StickerIconKind.HELP_QUESTION,
                        contentDescription = "How to Play",
                        onClick = { showTutorial = true },
                        containerColor = PicoGold,
                        hapticsEnabled = hapticsEnabled,
                        testTag = "insider_help_button"
                    )
                }
            )

            Spacer(Modifier.height(10.dp))

            Column(
                modifier = Modifier
                    .weight(1f)
                    .fillMaxWidth()
                    .verticalScroll(rememberScrollState()),
                horizontalAlignment = Alignment.CenterHorizontally,
                verticalArrangement = Arrangement.Center
            ) {
                val isShieldPhase = state.phase == InsiderPhase.ROLE_PEEK_SHIELD ||
                    state.phase == InsiderPhase.DEDUCTION_VOTE_1_SHIELD ||
                    state.phase == InsiderPhase.DEDUCTION_VOTE_2_SHIELD
                if (!isShieldPhase) {
                    DeepGameMascot(
                        kind = MascotKind.MYSTERY_MASK,
                        mood = mascotMood,
                        tensionLevel = insiderTension,
                        size = 72.dp,
                        animate = true
                    )
                    Spacer(Modifier.height(12.dp))
                }

                when (state.phase) {
                    InsiderPhase.ROLE_PEEK_SHIELD -> {
                        val player = state.activePeekPlayer
                        PicoboomLookAwayDrawer(
                            mascot = MascotKind.MYSTERY_MASK,
                            headline = "LOOK AWAY!",
                            badgeText = "",
                            playerName = player?.name ?: "PLAYER",
                            playerPhoto = player?.photoDataUrl.orEmpty(),
                            subtitle = "Only ${player?.name ?: "you"} peeks",
                            primaryButtonText = "PEEK",
                            onPrimaryClick = onRevealRoleCard,
                            accentColor = PicoViolet,
                            primaryButtonColor = PicoLime,
                            primaryStickerIcon = StickerIconKind.EYE_PEEK,
                            hapticsEnabled = hapticsEnabled,
                            testTag = "insider_reveal_role"
                        )
                    }

                    InsiderPhase.ROLE_PEEK_CARD -> {
                        val player = state.activePeekPlayer
                        val role = player?.let { state.rolesByPlayerId[it.id] } ?: InsiderRole.COMMONS
                        val knowsWord = role == InsiderRole.MASTER || role == InsiderRole.INSIDER
                        val insiderName = state.players.find { it.id == state.insiderId }?.name.orEmpty()

                        val (roleBadgeColor, roleDesc) = when (role) {
                            InsiderRole.MASTER -> PicoGold to "Answer Yes, No, or ?"
                            InsiderRole.INSIDER -> PicoMagenta to "Guide them secretly"
                            InsiderRole.FOLLOWER -> PicoViolet to "Help Insider ($insiderName)"
                            InsiderRole.COMMONS -> PicoLime to "Guess word & find Insider"
                        }

                        ArcadePanelCard(
                            containerColor = themeColors.panelBg,
                            cornerRadius = 24.dp,
                            lipHeight = 5.dp,
                            modifier = Modifier.fillMaxWidth()
                        ) {
                            Column(horizontalAlignment = Alignment.CenterHorizontally, modifier = Modifier.fillMaxWidth().padding(22.dp)) {
                                Surface(
                                    shape = RoundedCornerShape(50),
                                    color = roleBadgeColor,
                                    border = BorderStroke(3.dp, themeColors.borderInk)
                                ) {
                                    Text(
                                        text = role.label.uppercase(),
                                        fontFamily = RubikFontFamily,
                                        fontWeight = FontWeight.Black,
                                        fontSize = 15.sp,
                                        color = picoboomForegroundOn(roleBadgeColor, themeColors.isDark),
                                        modifier = Modifier.padding(horizontal = 18.dp, vertical = 6.dp)
                                    )
                                }
                                if (state.teamBattleEnabled && player != null) {
                                    Spacer(Modifier.height(6.dp))
                                    val teamLabel = when (player.id) {
                                        in state.teamAlphaIds -> "TEAM ALPHA"
                                        in state.teamBetaIds -> "TEAM BETA"
                                        else -> "QUIZ MASTER"
                                    }
                                    Text(teamLabel, fontFamily = RubikFontFamily, fontWeight = FontWeight.Black, fontSize = 13.sp, color = themeColors.primaryText)
                                }
                                Spacer(Modifier.height(12.dp))
                                Text(roleDesc, fontFamily = NunitoFontFamily, fontWeight = FontWeight.Bold, fontSize = 15.sp, color = themeColors.primaryText, textAlign = TextAlign.Center)
                                if (knowsWord) {
                                    Spacer(Modifier.height(16.dp))
                                    Surface(
                                        shape = RoundedCornerShape(18.dp),
                                        color = PicoGold,
                                        border = BorderStroke(3.dp, themeColors.borderInk),
                                        modifier = Modifier.fillMaxWidth()
                                    ) {
                                        Column(horizontalAlignment = Alignment.CenterHorizontally, modifier = Modifier.padding(16.dp)) {
                                            Text("SECRET WORD", fontFamily = RubikFontFamily, fontWeight = FontWeight.Black, fontSize = 11.sp, color = JetInk.copy(alpha = 0.78f))
                                            Spacer(Modifier.height(4.dp))
                                            Text(state.secretWord, fontFamily = RubikFontFamily, fontWeight = FontWeight.Black, fontSize = 26.sp, color = JetInk, textAlign = TextAlign.Center)
                                        }
                                    }
                                }
                            }
                        }
                        Spacer(Modifier.height(20.dp))
                        val isLast = state.peekCursor + 1 >= state.players.size
                        ChunkyPillButton(
                            text = if (isLast) "START TIMER" else "HIDE & PASS",
                            onClick = onNextRolePeek,
                            containerColor = PicoLime,
                            lipColor = themeColors.borderInk,
                            contentColor = JetInk,
                            height = 60.dp,
                            fontSize = 18.sp,
                            hapticsEnabled = hapticsEnabled,
                            modifier = Modifier.fillMaxWidth(),
                            testTag = "insider_next_peek"
                        )
                    }

                    InsiderPhase.QUIZ_ACTIVE -> {
                        val masterName = state.players.find { it.id == state.masterId }?.name ?: "Master"
                        val insiderVoice = rememberOfflineVoiceReferee(
                            active = true,
                            forbiddenWords = listOf(state.secretWord),
                            hapticsEnabled = hapticsEnabled,
                            onForbiddenSpoken = { _, _ ->
                                showGuesserPicker = true
                            }
                        )
                        ModeRefereeBadge(mode = MainGameMode.INSIDER)
                        Spacer(Modifier.height(6.dp))
                        DoubleOutlinedStickerText(text = formatClock(state.quizSecondsRemaining), fontSize = 48.sp, fillColor = PicoGold)
                        Text("Master: $masterName", fontFamily = NunitoFontFamily, fontWeight = FontWeight.ExtraBold, fontSize = 15.sp, color = themeColors.primaryText)

                        if (state.offLimitsRule.isNotBlank()) {
                            Spacer(Modifier.height(10.dp))
                            ArcadePanelCard(
                                containerColor = PicoGold,
                                cornerRadius = 16.dp,
                                lipHeight = 4.dp,
                                modifier = Modifier.fillMaxWidth()
                            ) {
                                Text(
                                    text = "BLACK RULE: ${state.offLimitsRule}",
                                    fontFamily = RubikFontFamily,
                                    fontWeight = FontWeight.Black,
                                    fontSize = 14.sp,
                                    color = JetInk,
                                    textAlign = TextAlign.Center,
                                    modifier = Modifier.fillMaxWidth().padding(12.dp)
                                )
                            }
                        }

                        Spacer(Modifier.height(14.dp))
                        Row(horizontalArrangement = Arrangement.spacedBy(8.dp), modifier = Modifier.fillMaxWidth()) {
                            CounterButton("YES", state.yesCount, PicoLime, hapticsEnabled, Modifier.weight(1f)) { onIncrementCounter("YES") }
                            CounterButton("NO", state.noCount, PicoMagenta, hapticsEnabled, Modifier.weight(1f)) { onIncrementCounter("NO") }
                            CounterButton("?", state.dontKnowCount, PicoViolet, hapticsEnabled, Modifier.weight(1f)) { onIncrementCounter("DK") }
                        }

                        Spacer(Modifier.height(14.dp))
                        VoiceRefereeMicBar(
                            controller = insiderVoice,
                            onManualBuzz = { showGuesserPicker = true },
                            hapticsEnabled = hapticsEnabled
                        )

                        Spacer(Modifier.height(14.dp))
                        ChunkyPillButton(
                            text = "WORD GUESSED!",
                            onClick = { showGuesserPicker = true },
                            containerColor = PicoGold,
                            lipColor = themeColors.borderInk,
                            contentColor = JetInk,
                            stickerIcon = StickerIconKind.CHECK_YES,
                            height = 62.dp,
                            fontSize = 19.sp,
                            hapticsEnabled = hapticsEnabled,
                            modifier = Modifier.fillMaxWidth(),
                            testTag = "insider_word_guessed"
                        )
                    }

                    InsiderPhase.DEDUCTION_VOTE_1_SHIELD -> {
                        val voter = state.activeVoter
                        PicoboomLookAwayDrawer(
                            mascot = MascotKind.MYSTERY_MASK,
                            headline = "PASS PHONE!",
                            badgeText = "",
                            playerName = voter?.name ?: "VOTER",
                            playerPhoto = voter?.photoDataUrl.orEmpty(),
                            subtitle = "Only ${voter?.name ?: "you"} votes",
                            primaryButtonText = "VOTE",
                            onPrimaryClick = onOpenVote1Card,
                            accentColor = PicoViolet,
                            primaryButtonColor = PicoLime,
                            primaryStickerIcon = StickerIconKind.EYE_PEEK,
                            hapticsEnabled = hapticsEnabled,
                            testTag = "insider_open_vote1"
                        )
                    }

                    InsiderPhase.DEDUCTION_VOTE_1 -> {
                        val voter = state.activeVoter
                        val guesserName = state.players.find { it.id == state.guesserId }?.name ?: "Guesser"
                        Text("${voter?.name.orEmpty()}, IS $guesserName THE INSIDER?", fontFamily = RubikFontFamily, fontWeight = FontWeight.Black, fontSize = 18.sp, color = themeColors.primaryText, textAlign = TextAlign.Center)
                        Spacer(Modifier.height(16.dp))
                        ChunkyPillButton(
                            text = "YES — ACCUSE $guesserName",
                            onClick = { if (voter != null) onSubmitVote1(voter.id, true) },
                            containerColor = PicoMagenta,
                            lipColor = themeColors.borderInk,
                            contentColor = PureWhite,
                            height = 58.dp,
                            fontSize = 16.sp,
                            hapticsEnabled = hapticsEnabled,
                            modifier = Modifier.fillMaxWidth(),
                            testTag = "insider_vote1_yes"
                        )
                        Spacer(Modifier.height(10.dp))
                        ChunkyPillButton(
                            text = "NO — CHECK OTHERS",
                            onClick = { if (voter != null) onSubmitVote1(voter.id, false) },
                            containerColor = PicoLime,
                            lipColor = themeColors.borderInk,
                            contentColor = JetInk,
                            height = 58.dp,
                            fontSize = 16.sp,
                            hapticsEnabled = hapticsEnabled,
                            modifier = Modifier.fillMaxWidth(),
                            testTag = "insider_vote1_no"
                        )
                    }

                    InsiderPhase.DEDUCTION_VOTE_2_SHIELD -> {
                        val voter = state.activeVoter
                        PicoboomLookAwayDrawer(
                            mascot = MascotKind.MYSTERY_MASK,
                            headline = "PASS PHONE!",
                            badgeText = "",
                            playerName = voter?.name ?: "VOTER",
                            playerPhoto = voter?.photoDataUrl.orEmpty(),
                            subtitle = "Only ${voter?.name ?: "you"} votes",
                            primaryButtonText = "VOTE",
                            onPrimaryClick = onOpenVote2Card,
                            accentColor = PicoViolet,
                            primaryButtonColor = PicoLime,
                            primaryStickerIcon = StickerIconKind.EYE_PEEK,
                            hapticsEnabled = hapticsEnabled,
                            testTag = "insider_open_vote2"
                        )
                    }

                    InsiderPhase.DEDUCTION_VOTE_2 -> {
                        val voter = state.activeVoter
                        Text("${voter?.name.orEmpty()}, WHO IS THE INSIDER?", fontFamily = RubikFontFamily, fontWeight = FontWeight.Black, fontSize = 17.sp, color = themeColors.primaryText)
                        Spacer(Modifier.height(10.dp))
                        state.nonMasterVoters.forEach { cand ->
                            ArcadePanelCard(
                                onClick = { if (voter != null) onSubmitVote2(voter.id, cand.id) },
                                containerColor = themeColors.panelBg,
                                cornerRadius = 18.dp,
                                lipHeight = 4.dp,
                                hapticsEnabled = hapticsEnabled,
                                modifier = Modifier.fillMaxWidth().padding(vertical = 4.dp).heightIn(min = 52.dp)
                            ) {
                                Row(modifier = Modifier.fillMaxWidth().padding(horizontal = 16.dp, vertical = 12.dp), verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(12.dp)) {
                                    PlayerAvatar(name = cand.name, photoDataUrl = cand.photoDataUrl, size = 34.dp)
                                    Text(cand.name, fontFamily = RubikFontFamily, fontWeight = FontWeight.Black, fontSize = 16.sp, color = themeColors.primaryText)
                                }
                            }
                        }
                    }

                    InsiderPhase.TIE_BREAK_CHOICE -> {
                        val guesserName = state.players.find { it.id == state.guesserId }?.name ?: "Guesser"
                        DoubleOutlinedStickerText(text = "TIE VOTE!", fontSize = 28.sp, fillColor = PicoGold)
                        Spacer(Modifier.height(6.dp))
                        Text("$guesserName breaks the tie — choose the suspect:", fontFamily = NunitoFontFamily, fontWeight = FontWeight.Bold, color = themeColors.primaryText)
                        Spacer(Modifier.height(12.dp))
                        state.players.filter { it.id in state.tiedSuspectIds }.forEach { cand ->
                            ChunkyPillButton(
                                text = "ACCUSE ${cand.name.uppercase()}",
                                onClick = { onResolveTieBreak(cand.id) },
                                containerColor = PicoGold,
                                lipColor = themeColors.borderInk,
                                contentColor = JetInk,
                                height = 56.dp,
                                fontSize = 16.sp,
                                hapticsEnabled = hapticsEnabled,
                                modifier = Modifier.fillMaxWidth().padding(vertical = 4.dp)
                            )
                        }
                    }

                    InsiderPhase.ROUND_RESULT -> {
                        val won = state.commonsWon == true
                        DoubleOutlinedStickerText(
                            text = if (won) "COMMONS WIN!" else "INSIDER WINS!",
                            fontSize = 30.sp,
                            fillColor = if (won) PicoLime else PicoMagenta
                        )
                        Spacer(Modifier.height(8.dp))
                        Text(
                            text = state.outcomeSummary,
                            fontFamily = NunitoFontFamily,
                            fontWeight = FontWeight.Bold,
                            fontSize = 15.sp,
                            color = if (won) (if (themeColors.isDark) PicoLime else PicoCobalt) else (if (themeColors.isDark) PicoGold else PicoMagenta),
                            textAlign = TextAlign.Center
                        )
                        Spacer(Modifier.height(12.dp))
                        ArcadePanelCard(
                            containerColor = themeColors.panelBg,
                            cornerRadius = 20.dp,
                            lipHeight = 5.dp,
                            modifier = Modifier.fillMaxWidth()
                        ) {
                            Column(modifier = Modifier.fillMaxWidth().padding(16.dp), verticalArrangement = Arrangement.spacedBy(6.dp)) {
                                Text("Secret Word: ${state.secretWord}", fontFamily = RubikFontFamily, fontWeight = FontWeight.Black, fontSize = 17.sp, color = themeColors.primaryText)
                                state.players.forEach { p ->
                                    val r = state.rolesByPlayerId[p.id] ?: InsiderRole.COMMONS
                                    Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween) {
                                        Text(p.name, fontFamily = NunitoFontFamily, fontWeight = FontWeight.Bold, color = themeColors.primaryText)
                                        Text(
                                            text = r.label.uppercase(),
                                            fontFamily = RubikFontFamily,
                                            fontWeight = FontWeight.Black,
                                            color = if (r == InsiderRole.INSIDER) {
                                                if (themeColors.isDark) PicoGold else PicoMagenta
                                            } else {
                                                themeColors.secondaryText
                                            }
                                        )
                                    }
                                }
                            }
                        }
                        Spacer(Modifier.height(18.dp))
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
                            testTag = "insider_done"
                        )
                    }
                }
            }
        }
    }

    if (showGuesserPicker) {
        PicoboomActionModal(
            title = "WHO GUESSED IT?",
            subtitle = "Pick the player who cracked the secret word.",
            headerColor = PicoCobalt,
            iconKind = StickerIconKind.DETECTIVE_HAT,
            primaryLabel = "Cancel",
            onPrimaryClick = { showGuesserPicker = false },
            dismissLabel = null,
            onDismiss = { showGuesserPicker = false },
            hapticsEnabled = hapticsEnabled,
            bodyContent = {
                state.nonMasterVoters.forEach { p ->
                    PicoboomSelectionRow(
                        title = p.name,
                        selected = false,
                        onClick = {
                            showGuesserPicker = false
                            onMarkWordGuessed(p.id)
                        },
                        leadingContent = {
                            PlayerAvatar(name = p.name, photoDataUrl = p.photoDataUrl, size = 34.dp)
                        },
                        hapticsEnabled = hapticsEnabled
                    )
                }
            }
        )
    }

    if (showSettingsSheet) {
        InGameLoserSettingsSheet(
            mode = MainGameMode.INSIDER,
            hapticsEnabled = hapticsEnabled,
            onDismiss = { showSettingsSheet = false }
        )
    }
    if (showConsequenceRoulette) {
        val loserLabel = if (state.commonsWon == true) "THE INSIDER" else "COMMONS & MASTER"
        LoserConsequenceRouletteSheet(
            loserLabel = loserLabel,
            mascot = MascotKind.MYSTERY_MASK,
            doneButtonText = "DONE",
            hapticsEnabled = hapticsEnabled,
            onDone = { showConsequenceRoulette = false }
        )
    }
    if (showTutorial) InGameTutorialDialog(MainGameMode.INSIDER, hapticsEnabled) { showTutorial = false }
    if (showExitDialog) {
        ConfirmExitGameDialog(
            onStay = { showExitDialog = false },
            onExit = { showExitDialog = false; onExitToMenu() }
        )
    }
}

@Composable
private fun CounterButton(
    label: String,
    count: Int,
    color: Color,
    hapticsEnabled: Boolean,
    modifier: Modifier = Modifier,
    onClick: () -> Unit
) {
    val fg = picoboomForegroundOn(color, PicoboomTheme.colors.isDark)
    ArcadePanelCard(
        onClick = onClick,
        containerColor = color,
        cornerRadius = 18.dp,
        lipHeight = 4.dp,
        hapticsEnabled = hapticsEnabled,
        modifier = modifier.heightIn(min = 68.dp)
    ) {
        Column(
            horizontalAlignment = Alignment.CenterHorizontally,
            verticalArrangement = Arrangement.Center,
            modifier = Modifier.fillMaxWidth().padding(8.dp)
        ) {
            Text(label, fontFamily = RubikFontFamily, fontWeight = FontWeight.Black, fontSize = 15.sp, color = fg)
            Text("$count", fontFamily = RubikFontFamily, fontWeight = FontWeight.Black, fontSize = 20.sp, color = fg)
        }
    }
}

private fun formatClock(seconds: Int): String {
    val s = seconds.coerceAtLeast(0)
    val m = s / 60
    val rem = s % 60
    return "%d:%02d".format(m, rem)
}
