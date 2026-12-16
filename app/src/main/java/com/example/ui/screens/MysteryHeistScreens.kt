package com.example.ui.screens

import android.net.Uri
import androidx.activity.compose.BackHandler
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ExperimentalLayoutApi
import androidx.compose.foundation.layout.FlowRow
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
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.DisposableEffect
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalView
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.audio.AudioMood
import com.example.referee.ModeRefereeBadge
import com.example.audio.HeaderMuteButton
import com.example.audio.LocalPartyAudio
import com.example.audio.PartyAudioEffect
import com.example.audio.SfxKind
import com.example.data.PartyPackDeckFull
import com.example.data.PlayerGroupWithPlayers
import com.example.ui.components.AnimatedGradientBackdrop
import com.example.ui.components.ArcadeCornerNavTab
import com.example.ui.components.ArcadePanelCard
import com.example.ui.components.ArcadeRockerSwitch
import com.example.ui.components.ChunkyPillButton
import com.example.ui.components.ComicSunburstBackground
import com.example.ui.components.DECK_BAND_CYCLE
import com.example.ui.components.DeepGameMascot
import com.example.ui.components.DoubleOutlinedStickerText
import com.example.ui.components.FullBleedTopBar
import com.example.ui.components.InGameLoserSettingsSheet
import com.example.ui.components.InGameTutorialDialog
import com.example.ui.components.LocalLoserConsequences
import com.example.ui.components.LoserConsequenceRouletteSheet
import com.example.ui.components.MascotKind
import com.example.ui.components.MascotMood
import com.example.ui.components.PicoboomQuitSheet
import com.example.ui.components.PlayerAvatar
import com.example.ui.components.StickerIcon
import com.example.ui.components.StickerIconButton
import com.example.ui.components.StickerIconKind
import com.example.ui.theme.JetInk
import com.example.ui.theme.NunitoFontFamily
import com.example.ui.theme.PicoCobalt
import com.example.ui.theme.PicoGold
import com.example.ui.theme.PicoLime
import com.example.ui.theme.PicoMagenta
import com.example.ui.theme.PicoTangerine
import com.example.ui.theme.PicoTeal
import com.example.ui.theme.PicoViolet
import com.example.ui.theme.PicoboomTheme
import com.example.ui.theme.PureWhite
import com.example.ui.theme.RubikFontFamily
import com.example.ui.theme.picoboomForegroundOn
import com.example.ui.theme.picoboomSubtitleOn
import com.example.viewmodel.HeistPlayerState
import com.example.viewmodel.HeistRole
import com.example.viewmodel.MainGameMode
import com.example.viewmodel.MysteryHeistPhase
import com.example.viewmodel.MysteryHeistSessionState

@Composable
fun MysteryHeistSetupScreen(
    groups: List<PlayerGroupWithPlayers>,
    selectedGroupId: String?,
    selectedStartingPlayerId: String?,
    packs: List<PartyPackDeckFull>,
    selectedPackId: String?,
    initialIncludeExtras: Boolean = true,
    hapticsEnabled: Boolean,
    onBack: () -> Unit,
    onSelectGroup: (String) -> Unit,
    onSelectDetective: (String) -> Unit,
    onAddPlayer: (groupId: String, name: String, photoUri: Uri?) -> Unit,
    onSelectPack: (String) -> Unit,
    onOpenDeckManager: () -> Unit,
    onStartGame: (includeAccomplice: Boolean, includeWitness: Boolean) -> Unit
) {
    val activeGroup = groups.find { it.group.id == selectedGroupId } ?: groups.firstOrNull()
    val activePack = packs.find { it.deck.id == selectedPackId } ?: packs.firstOrNull()
    val players = activeGroup?.players.orEmpty()
    val canStart = players.size >= 4
    var includeAccomplice by remember(initialIncludeExtras) { mutableStateOf(initialIncludeExtras) }
    var includeWitness by remember(initialIncludeExtras) { mutableStateOf(initialIncludeExtras) }
    var showAddPlayerDialog by remember { mutableStateOf(false) }

    val themeColors = PicoboomTheme.colors

    ComicSunburstBackground(primaryRed = themeColors.stageBg, mode = MainGameMode.MYSTERY_HEIST) {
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
                    testTag = "heist_setup_back"
                )
                DoubleOutlinedStickerText(
                    text = "MYSTERY HEIST",
                    fontSize = 22.sp,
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
                        testTag = "heist_add_player"
                    )
                }
            }

            Spacer(Modifier.height(10.dp))

            LazyColumn(
                modifier = Modifier
                    .weight(1f)
                    .fillMaxWidth(),
                verticalArrangement = Arrangement.spacedBy(12.dp)
            ) {
                item {
                    Box(modifier = Modifier.fillMaxWidth(), contentAlignment = Alignment.Center) {
                        DeepGameMascot(kind = MascotKind.HEIST_FOX, size = 66.dp, mood = MascotMood.WARM)
                    }
                }
                item {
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
                                    Text(
                                        "${gw.group.name} (${gw.players.size})",
                                        fontFamily = RubikFontFamily,
                                        fontWeight = FontWeight.Black,
                                        fontSize = 14.sp,
                                        color = if (selected) PureWhite else themeColors.primaryText
                                    )
                                }
                            }
                        }
                    }
                }

                item {
                    Text(
                        "TAP LEAD DETECTIVE (CLUE-GIVER)",
                        fontFamily = RubikFontFamily,
                        fontWeight = FontWeight.Black,
                        fontSize = 13.sp,
                        color = themeColors.primaryText
                    )
                    Spacer(Modifier.height(6.dp))
                    LazyRow(horizontalArrangement = Arrangement.spacedBy(10.dp)) {
                        items(players, key = { it.id }) { player ->
                            val selected = player.id == (selectedStartingPlayerId ?: players.firstOrNull()?.id)
                            ArcadePanelCard(
                                onClick = { onSelectDetective(player.id) },
                                containerColor = if (selected) PicoTeal else themeColors.panelBg,
                                cornerRadius = 18.dp,
                                lipHeight = 4.dp,
                                hapticsEnabled = hapticsEnabled
                            ) {
                                Row(
                                    modifier = Modifier.padding(horizontal = 12.dp, vertical = 10.dp),
                                    verticalAlignment = Alignment.CenterVertically,
                                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                                ) {
                                    PlayerAvatar(name = player.name, photoDataUrl = player.photoDataUrl, size = 34.dp)
                                    Text(player.name, fontFamily = RubikFontFamily, fontWeight = FontWeight.Black, fontSize = 14.sp, color = if (selected) JetInk else themeColors.primaryText)
                                }
                            }
                        }
                    }
                }

                if (players.size >= 6) {
                    item {
                        ArcadePanelCard(
                            containerColor = PicoViolet,
                            cornerRadius = 18.dp,
                            lipHeight = 4.dp,
                            modifier = Modifier.fillMaxWidth()
                        ) {
                            Column(modifier = Modifier.padding(14.dp), verticalArrangement = Arrangement.spacedBy(10.dp)) {
                                Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween, verticalAlignment = Alignment.CenterVertically) {
                                    Column(modifier = Modifier.weight(1f)) {
                                        Text("Accomplice (6+ players)", fontFamily = RubikFontFamily, fontWeight = FontWeight.Black, fontSize = 14.sp, color = PureWhite)
                                        Text("Helps Master Thief blend in", fontFamily = NunitoFontFamily, fontWeight = FontWeight.Bold, fontSize = 12.sp, color = PureWhite.copy(alpha = 0.85f))
                                    }
                                    ArcadeRockerSwitch(
                                        checked = includeAccomplice,
                                        onCheckedChange = { includeAccomplice = it },
                                        hapticsEnabled = hapticsEnabled
                                    )
                                }
                                Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween, verticalAlignment = Alignment.CenterVertically) {
                                    Column(modifier = Modifier.weight(1f)) {
                                        Text("Eyewitness (6+ players)", fontFamily = RubikFontFamily, fontWeight = FontWeight.Black, fontSize = 14.sp, color = PureWhite)
                                        Text("Sees suspects, stays hidden", fontFamily = NunitoFontFamily, fontWeight = FontWeight.Bold, fontSize = 12.sp, color = PureWhite.copy(alpha = 0.85f))
                                    }
                                    ArcadeRockerSwitch(
                                        checked = includeWitness,
                                        onCheckedChange = { includeWitness = it },
                                        hapticsEnabled = hapticsEnabled
                                    )
                                }
                            }
                        }
                    }
                }

                item {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Text(
                            "HEIST PACK",
                            fontFamily = RubikFontFamily,
                            fontWeight = FontWeight.Black,
                            fontSize = 13.sp,
                            color = themeColors.primaryText
                        )
                        ArcadeCornerNavTab(
                            text = "EDIT PACKS",
                            iconKind = StickerIconKind.EDIT_PENCIL,
                            containerColor = PicoGold,
                            onClick = onOpenDeckManager,
                            hapticsEnabled = hapticsEnabled
                        )
                    }
                    Spacer(Modifier.height(8.dp))
                    Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
                        packs.forEachIndexed { idx, pack ->
                            val selected = pack.deck.id == activePack?.deck?.id
                            val bandColor = DECK_BAND_CYCLE[idx % DECK_BAND_CYCLE.size]
                            val fgColor = if (selected) picoboomForegroundOn(bandColor, themeColors.isDark) else themeColors.primaryText
                            val subColor = if (selected) picoboomSubtitleOn(bandColor, themeColors.isDark) else themeColors.secondaryText
                            ArcadePanelCard(
                                onClick = { onSelectPack(pack.deck.id) },
                                containerColor = if (selected) bandColor else themeColors.panelBg,
                                cornerRadius = 20.dp,
                                lipHeight = 4.dp,
                                hapticsEnabled = hapticsEnabled,
                                modifier = Modifier.fillMaxWidth()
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
                                        horizontalArrangement = Arrangement.spacedBy(10.dp),
                                        modifier = Modifier.weight(1f)
                                    ) {
                                        Text(pack.deck.emoji, fontSize = 24.sp)
                                        Column {
                                            Text(pack.deck.name, fontFamily = RubikFontFamily, fontWeight = FontWeight.Black, fontSize = 16.sp, color = fgColor)
                                            Text(
                                                "${pack.totalCount} clues, tools & tiles",
                                                fontFamily = NunitoFontFamily,
                                                fontWeight = FontWeight.Bold,
                                                fontSize = 12.sp,
                                                color = subColor
                                            )
                                        }
                                    }
                                    if (selected) {
                                        StickerIcon(
                                            kind = StickerIconKind.CHECK_YES,
                                            contentDescription = "Selected",
                                            size = 24.dp
                                        )
                                    }
                                }
                            }
                        }
                    }
                }
            }

            Spacer(Modifier.height(10.dp))
            ChunkyPillButton(
                text = if (canStart) "OPEN NIGHT PHASE" else "NEED 4+ PLAYERS",
                onClick = { onStartGame(includeAccomplice, includeWitness) },
                enabled = canStart,
                containerColor = PicoLime,
                contentColor = JetInk,
                stickerIcon = StickerIconKind.PLAY_TRIANGLE,
                height = 62.dp,
                fontSize = 19.sp,
                hapticsEnabled = hapticsEnabled,
                modifier = Modifier.fillMaxWidth(),
                testTag = "heist_start_button"
            )
        }
    }

    if (showAddPlayerDialog && activeGroup != null) {
        AddPlayerModal(
            onDismiss = { showAddPlayerDialog = false },
            onAdd = { name, uri ->
                onAddPlayer(activeGroup.group.id, name, uri)
                showAddPlayerDialog = false
            }
        )
    }
}

@OptIn(ExperimentalLayoutApi::class)
@Composable
fun MysteryHeistPlayScreen(
    session: MysteryHeistSessionState,
    hapticsEnabled: Boolean,
    onOpenNightView: () -> Unit,
    onSubmitThiefPick: (clue: String, method: String) -> Unit,
    onAdvanceNight: () -> Unit,
    onSetTileMarker: (tileId: String, optionIndex: Int) -> Unit,
    onFinishDetectiveTiles: () -> Unit,
    onReplaceTile: (tileId: String, optionIdx: Int) -> Unit,
    onSubmitAccusation: (accuserId: String, suspectId: String, clueGuess: String, methodGuess: String) -> Unit,
    onResolveWitnessGuess: (guessedId: String) -> Unit,
    onAdvanceRound: () -> Unit,
    onPlayAgain: () -> Unit,
    onExitGame: () -> Unit
) {
    val view = LocalView.current
    DisposableEffect(view) {
        view.keepScreenOn = true
        onDispose { view.keepScreenOn = false }
    }

    val loserConsequences = LocalLoserConsequences.current
    var showTutorial by remember { mutableStateOf(false) }
    var showSettingsSheet by remember { mutableStateOf(false) }
    var showExitDialog by remember { mutableStateOf(false) }
    var showAccuseModal by remember { mutableStateOf(false) }
    var showConsequenceRoulette by remember { mutableStateOf(false) }
    var hasSpunGameOver by remember { mutableStateOf(false) }

    LaunchedEffect(session.phase, loserConsequences.enabled) {
        if (session.phase != MysteryHeistPhase.GAME_OVER) {
            hasSpunGameOver = false
        } else if (loserConsequences.enabled && !hasSpunGameOver) {
            hasSpunGameOver = true
            showConsequenceRoulette = true
        }
    }
    BackHandler { showExitDialog = true }

    val audio = LocalPartyAudio.current
    val heistTension = ((session.roundNumber - 1) / 2f).coerceIn(0f, 1f)

    PartyAudioEffect(
        mood = when (session.phase) {
            MysteryHeistPhase.GAME_OVER -> if (session.winningSide == "DETECTIVES") AudioMood.VICTORY_FANFARE else AudioMood.MYSTERY_SUSPENSE
            MysteryHeistPhase.FINAL_WITNESS_STEAL -> AudioMood.TENSION_FAST
            else -> AudioMood.MYSTERY_SUSPENSE
        },
        tensionLevel = heistTension
    )

    LaunchedEffect(session.phase, session.winningSide) {
        when (session.phase) {
            MysteryHeistPhase.NIGHT_DETECTIVE_VIEW,
            MysteryHeistPhase.NIGHT_THIEF_PICK,
            MysteryHeistPhase.DETECTIVE_SET_TILES,
            MysteryHeistPhase.DETECTIVE_REPLACE_TILE -> audio.playSfx(SfxKind.CARD_FLIP)
            MysteryHeistPhase.INVESTIGATION_DISCUSSION,
            MysteryHeistPhase.FINAL_WITNESS_STEAL -> audio.playSfx(SfxKind.TWIST_REVEAL)
            MysteryHeistPhase.GAME_OVER -> audio.playSfx(if (session.winningSide == "DETECTIVES") SfxKind.WIN_FANFARE else SfxKind.BUZZER_BOOM)
            else -> Unit
        }
    }

    val themeColors = PicoboomTheme.colors
    val topBg = when (session.phase) {
        MysteryHeistPhase.NIGHT_ROLE_PASS -> PicoGold.copy(alpha = 0.35f)
        MysteryHeistPhase.NIGHT_DETECTIVE_VIEW -> PicoCobalt.copy(alpha = 0.38f)
        MysteryHeistPhase.GAME_OVER -> if (session.winningSide == "DETECTIVES") PicoLime.copy(alpha = 0.28f) else PicoMagenta.copy(alpha = 0.38f)
        else -> PicoViolet.copy(alpha = 0.35f)
    }

    AnimatedGradientBackdrop(
        topColor = topBg,
        bottomColor = themeColors.stageBg,
        mode = MainGameMode.MYSTERY_HEIST,
        tensionLevel = heistTension,
        celebrating = session.phase == MysteryHeistPhase.GAME_OVER && session.winningSide == "DETECTIVES"
    ) {
        Column(
            modifier = Modifier
                .fillMaxSize()
                .windowInsetsPadding(WindowInsets.safeDrawing)
                .padding(start = 18.dp, end = 18.dp, top = 20.dp, bottom = 26.dp)
                .widthIn(max = 620.dp)
                .align(Alignment.Center)
        ) {
            FullBleedTopBar(
                onExit = { showExitDialog = true },
                exitDescription = "Exit Game",
                exitTestTag = "heist_exit_button",
                buttonContainerColor = PicoMagenta,
                centerContent = {
                    Surface(
                        shape = RoundedCornerShape(50),
                        color = themeColors.panelBg,
                        border = BorderStroke(2.5.dp, themeColors.borderInk)
                    ) {
                        Text(
                            "ROUND ${session.roundNumber}/3 • 🏅 ${session.badgesRemaining}",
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
                        testTag = "heist_settings_button"
                    )
                    Spacer(Modifier.width(8.dp))
                    StickerIconButton(
                        iconKind = StickerIconKind.HELP_QUESTION,
                        contentDescription = "How to Play",
                        onClick = { showTutorial = true },
                        containerColor = PicoGold,
                        hapticsEnabled = hapticsEnabled,
                        testTag = "heist_help_button"
                    )
                }
            )

            Spacer(Modifier.height(6.dp))
            ModeRefereeBadge(mode = MainGameMode.MYSTERY_HEIST, modifier = Modifier.align(Alignment.CenterHorizontally))

            Spacer(Modifier.height(10.dp))

            Box(modifier = Modifier.weight(1f).fillMaxWidth()) {
                when (session.phase) {
                    MysteryHeistPhase.NIGHT_ROLE_PASS -> {
                        val p = session.currentNightPlayer
                        PrivacyPassContent(
                            mascot = MascotKind.HEIST_FOX,
                            title = "NIGHT PHASE",
                            player = p?.player,
                            subtitle = "Pass privately to ${p?.player?.name.orEmpty()} to view their role.",
                            buttonText = "PEEK ROLE",
                            hapticsEnabled = hapticsEnabled,
                            onProceed = onOpenNightView
                        )
                    }

                    MysteryHeistPhase.NIGHT_DETECTIVE_VIEW -> {
                        val p = session.currentNightPlayer
                        if (p != null) {
                            val witnessSuspects = remember(
                                session.thief?.player?.id,
                                session.accomplice?.player?.id,
                                session.roundNumber
                            ) {
                                listOfNotNull(session.thief?.player?.name, session.accomplice?.player?.name).shuffled()
                            }
                            Column(
                                modifier = Modifier
                                    .fillMaxSize()
                                    .padding(horizontal = 6.dp, vertical = 6.dp),
                                horizontalAlignment = Alignment.CenterHorizontally,
                                verticalArrangement = Arrangement.SpaceBetween
                            ) {
                                Column(
                                    modifier = Modifier
                                        .weight(1f)
                                        .fillMaxWidth()
                                        .verticalScroll(rememberScrollState()),
                                    horizontalAlignment = Alignment.CenterHorizontally,
                                    verticalArrangement = Arrangement.Center
                                ) {
                                    DeepGameMascot(kind = MascotKind.HEIST_FOX, size = 94.dp, mood = MascotMood.ALERT)
                                    Spacer(Modifier.height(14.dp))
                                    Text(
                                        p.player.name,
                                        fontFamily = NunitoFontFamily,
                                        fontWeight = FontWeight.Bold,
                                        fontSize = 15.sp,
                                        color = themeColors.secondaryText
                                    )
                                    Spacer(Modifier.height(4.dp))
                                    DoubleOutlinedStickerText(
                                        text = p.role.title.uppercase(),
                                        fontSize = 28.sp,
                                        fillColor = PicoGold
                                    )
                                    Spacer(Modifier.height(14.dp))
                                    ArcadePanelCard(
                                        containerColor = themeColors.panelBg,
                                        cornerRadius = 18.dp,
                                        lipHeight = 4.dp,
                                        modifier = Modifier.fillMaxWidth()
                                    ) {
                                        Column(
                                            modifier = Modifier
                                                .fillMaxWidth()
                                                .padding(horizontal = 16.dp, vertical = 14.dp),
                                            horizontalAlignment = Alignment.CenterHorizontally,
                                            verticalArrangement = Arrangement.spacedBy(10.dp)
                                        ) {
                                            when (p.role) {
                                                HeistRole.LEAD_DETECTIVE -> {
                                                    Text("MASTER THIEF", fontFamily = NunitoFontFamily, fontWeight = FontWeight.Bold, fontSize = 11.sp, color = themeColors.secondaryText)
                                                    Text(session.thief?.player?.name.orEmpty(), fontFamily = RubikFontFamily, fontWeight = FontWeight.Black, fontSize = 20.sp, color = if (themeColors.isDark) PicoGold else PicoMagenta)
                                                    session.accomplice?.let { acc ->
                                                        Text("ACCOMPLICE • ${acc.player.name}", fontFamily = RubikFontFamily, fontWeight = FontWeight.Black, fontSize = 13.sp, color = if (themeColors.isDark) PicoGold else PicoTangerine)
                                                    }
                                                    Row(horizontalArrangement = Arrangement.spacedBy(8.dp), modifier = Modifier.fillMaxWidth()) {
                                                        Surface(
                                                            shape = RoundedCornerShape(12.dp),
                                                            color = PicoCobalt,
                                                            border = BorderStroke(2.dp, themeColors.borderInk),
                                                            modifier = Modifier.weight(1f)
                                                        ) {
                                                            Column(modifier = Modifier.padding(10.dp), horizontalAlignment = Alignment.CenterHorizontally) {
                                                                Text("STOLEN CLUE", fontFamily = RubikFontFamily, fontWeight = FontWeight.Black, fontSize = 11.sp, color = PureWhite)
                                                                Text(session.secretClueCard, fontFamily = RubikFontFamily, fontWeight = FontWeight.Black, fontSize = 14.sp, color = PureWhite, textAlign = TextAlign.Center)
                                                            }
                                                        }
                                                        Surface(
                                                            shape = RoundedCornerShape(12.dp),
                                                            color = PicoGold,
                                                            border = BorderStroke(2.dp, themeColors.borderInk),
                                                            modifier = Modifier.weight(1f)
                                                        ) {
                                                            Column(modifier = Modifier.padding(10.dp), horizontalAlignment = Alignment.CenterHorizontally) {
                                                                Text("TOOL USED", fontFamily = RubikFontFamily, fontWeight = FontWeight.Black, fontSize = 11.sp, color = JetInk)
                                                                Text(session.secretMethodCard, fontFamily = RubikFontFamily, fontWeight = FontWeight.Black, fontSize = 14.sp, color = JetInk, textAlign = TextAlign.Center)
                                                            }
                                                        }
                                                    }
                                                }
                                                HeistRole.ACCOMPLICE -> {
                                                    Text("PROTECT THE MASTER THIEF", fontFamily = NunitoFontFamily, fontWeight = FontWeight.Bold, fontSize = 11.sp, color = themeColors.secondaryText)
                                                    Text(session.thief?.player?.name.orEmpty(), fontFamily = RubikFontFamily, fontWeight = FontWeight.Black, fontSize = 20.sp, color = if (themeColors.isDark) PicoGold else PicoMagenta)
                                                    Text("${session.secretClueCard} + ${session.secretMethodCard}", fontFamily = RubikFontFamily, fontWeight = FontWeight.Black, fontSize = 14.sp, color = if (themeColors.isDark) PicoTeal else PicoCobalt, textAlign = TextAlign.Center)
                                                }
                                                HeistRole.WITNESS -> {
                                                    Text("SUSPICIOUS PAIR SPOTTED", fontFamily = NunitoFontFamily, fontWeight = FontWeight.Bold, fontSize = 11.sp, color = themeColors.secondaryText)
                                                    Text(witnessSuspects.joinToString(" & "), fontFamily = RubikFontFamily, fontWeight = FontWeight.Black, fontSize = 19.sp, color = if (themeColors.isDark) PicoTeal else PicoCobalt, textAlign = TextAlign.Center)
                                                    Text("One is the Master Thief. Stay hidden so they can't guess you later!", fontFamily = NunitoFontFamily, fontWeight = FontWeight.Bold, fontSize = 13.sp, color = themeColors.primaryText, textAlign = TextAlign.Center)
                                                }
                                                HeistRole.INVESTIGATOR -> {
                                                    Text("Inspect the Lead Detective's Condition Tiles and spot the Master Thief!", fontFamily = NunitoFontFamily, fontWeight = FontWeight.Bold, fontSize = 15.sp, color = themeColors.primaryText, textAlign = TextAlign.Center)
                                                }
                                                HeistRole.MASTER_THIEF -> Unit
                                            }
                                        }
                                    }
                                }
                                ChunkyPillButton(
                                    text = if (p.role == HeistRole.LEAD_DETECTIVE) "MARK TILES" else "HIDE & PASS",
                                    onClick = onAdvanceNight,
                                    containerColor = PicoLime,
                                    contentColor = JetInk,
                                    height = 62.dp,
                                    fontSize = 18.sp,
                                    hapticsEnabled = hapticsEnabled,
                                    modifier = Modifier.fillMaxWidth()
                                )
                            }
                        }
                    }

                    MysteryHeistPhase.NIGHT_THIEF_PICK -> {
                        val thief = session.currentNightPlayer
                        var chosenClue by remember { mutableStateOf(thief?.clueCards?.firstOrNull().orEmpty()) }
                        var chosenMethod by remember { mutableStateOf(thief?.methodCards?.firstOrNull().orEmpty()) }

                        Column(
                            modifier = Modifier
                                .fillMaxSize()
                                .verticalScroll(rememberScrollState()),
                            verticalArrangement = Arrangement.spacedBy(10.dp)
                        ) {
                            DoubleOutlinedStickerText(
                                text = "YOU ARE THE MASTER THIEF",
                                fontSize = 20.sp,
                                fillColor = PicoMagenta
                            )
                            session.accomplice?.let {
                                Text("Accomplice: ${it.player.name}", fontFamily = NunitoFontFamily, fontWeight = FontWeight.Bold, fontSize = 13.sp, color = themeColors.primaryText)
                            }
                            Text("Pick 1 Clue + 1 Method from YOUR cards:", fontFamily = NunitoFontFamily, fontWeight = FontWeight.Bold, fontSize = 14.sp, color = themeColors.primaryText)

                            Text("CLUES", fontFamily = RubikFontFamily, fontWeight = FontWeight.Black, fontSize = 12.sp, color = if (themeColors.isDark) PicoTeal else PicoCobalt)
                            FlowRow(horizontalArrangement = Arrangement.spacedBy(8.dp), verticalArrangement = Arrangement.spacedBy(8.dp)) {
                                thief?.clueCards.orEmpty().forEach { card ->
                                    val selected = card == chosenClue
                                    Surface(
                                        onClick = { chosenClue = card },
                                        shape = RoundedCornerShape(14.dp),
                                        color = if (selected) PicoCobalt else themeColors.panelBg,
                                        border = BorderStroke(2.5.dp, themeColors.borderInk),
                                        modifier = Modifier.heightIn(min = 48.dp)
                                    ) {
                                        Row(
                                            modifier = Modifier.padding(horizontal = 14.dp, vertical = 10.dp),
                                            verticalAlignment = Alignment.CenterVertically,
                                            horizontalArrangement = Arrangement.spacedBy(6.dp)
                                        ) {
                                            if (selected) StickerIcon(kind = StickerIconKind.CHECK_YES, size = 16.dp)
                                            Text(card, fontFamily = RubikFontFamily, fontWeight = FontWeight.Black, fontSize = 14.sp, color = if (selected) PureWhite else themeColors.primaryText)
                                        }
                                    }
                                }
                            }

                            Text("METHODS / TOOLS", fontFamily = RubikFontFamily, fontWeight = FontWeight.Black, fontSize = 12.sp, color = if (themeColors.isDark) PicoGold else PicoMagenta)
                            FlowRow(horizontalArrangement = Arrangement.spacedBy(8.dp), verticalArrangement = Arrangement.spacedBy(8.dp)) {
                                thief?.methodCards.orEmpty().forEach { card ->
                                    val selected = card == chosenMethod
                                    Surface(
                                        onClick = { chosenMethod = card },
                                        shape = RoundedCornerShape(14.dp),
                                        color = if (selected) PicoGold else themeColors.panelBg,
                                        border = BorderStroke(2.5.dp, themeColors.borderInk),
                                        modifier = Modifier.heightIn(min = 48.dp)
                                    ) {
                                        Row(
                                            modifier = Modifier.padding(horizontal = 14.dp, vertical = 10.dp),
                                            verticalAlignment = Alignment.CenterVertically,
                                            horizontalArrangement = Arrangement.spacedBy(6.dp)
                                        ) {
                                            if (selected) StickerIcon(kind = StickerIconKind.CHECK_YES, size = 16.dp)
                                            Text(card, fontFamily = RubikFontFamily, fontWeight = FontWeight.Black, fontSize = 14.sp, color = if (selected) JetInk else themeColors.primaryText)
                                        }
                                    }
                                }
                            }

                            Spacer(Modifier.height(8.dp))
                            ChunkyPillButton(
                                text = "LOCK HEIST SOLUTION",
                                onClick = { onSubmitThiefPick(chosenClue, chosenMethod) },
                                enabled = chosenClue.isNotBlank() && chosenMethod.isNotBlank(),
                                containerColor = PicoLime,
                                contentColor = JetInk,
                                stickerIcon = StickerIconKind.CHECK_YES,
                                height = 58.dp,
                                fontSize = 17.sp,
                                hapticsEnabled = hapticsEnabled,
                                modifier = Modifier.fillMaxWidth()
                            )
                        }
                    }

                    MysteryHeistPhase.DETECTIVE_SET_TILES -> {
                        val allMarked = session.activeTiles.all { it.chosenOptionIndex != null }
                        Column(modifier = Modifier.fillMaxSize()) {
                            Text(
                                "SILENT DETECTIVE: MARK ALL 6 TILES",
                                fontFamily = RubikFontFamily,
                                fontWeight = FontWeight.Black,
                                fontSize = 15.sp,
                                color = themeColors.primaryText
                            )
                            Text(
                                "Solution: ${session.secretClueCard} + ${session.secretMethodCard}",
                                fontFamily = NunitoFontFamily,
                                fontWeight = FontWeight.Bold,
                                fontSize = 13.sp,
                                color = if (themeColors.isDark) PicoTeal else PicoCobalt
                            )
                            Spacer(Modifier.height(8.dp))
                            LazyColumn(
                                modifier = Modifier
                                    .weight(1f)
                                    .fillMaxWidth(),
                                verticalArrangement = Arrangement.spacedBy(8.dp)
                            ) {
                                items(session.activeTiles, key = { it.id }) { tile ->
                                    ArcadePanelCard(
                                        containerColor = themeColors.panelBg,
                                        cornerRadius = 16.dp,
                                        lipHeight = 4.dp,
                                        modifier = Modifier.fillMaxWidth()
                                    ) {
                                        Column(modifier = Modifier.padding(12.dp)) {
                                            Text(tile.title.uppercase(), fontFamily = RubikFontFamily, fontWeight = FontWeight.Black, fontSize = 13.sp, color = if (themeColors.isDark) PicoTeal else PicoCobalt)
                                            Spacer(Modifier.height(6.dp))
                                            FlowRow(horizontalArrangement = Arrangement.spacedBy(6.dp), verticalArrangement = Arrangement.spacedBy(6.dp)) {
                                                tile.options.forEachIndexed { idx, opt ->
                                                    val picked = tile.chosenOptionIndex == idx
                                                    Surface(
                                                        onClick = { onSetTileMarker(tile.id, idx) },
                                                        shape = RoundedCornerShape(10.dp),
                                                        color = if (picked) PicoCobalt else themeColors.panelBg,
                                                        border = BorderStroke(2.dp, themeColors.borderInk),
                                                        modifier = Modifier.heightIn(min = 48.dp)
                                                    ) {
                                                        Row(
                                                            modifier = Modifier.padding(horizontal = 12.dp, vertical = 10.dp),
                                                            verticalAlignment = Alignment.CenterVertically,
                                                            horizontalArrangement = Arrangement.spacedBy(5.dp)
                                                        ) {
                                                            if (picked) StickerIcon(kind = StickerIconKind.CHECK_YES, size = 14.dp)
                                                            Text(opt, fontFamily = RubikFontFamily, fontWeight = FontWeight.Black, fontSize = 12.sp, color = if (picked) PureWhite else themeColors.primaryText)
                                                        }
                                                    }
                                                }
                                            }
                                        }
                                    }
                                }
                            }
                            Spacer(Modifier.height(8.dp))
                            ChunkyPillButton(
                                text = if (allMarked) "REVEAL TILES TO TABLE" else "MARK ALL 6 TILES",
                                onClick = onFinishDetectiveTiles,
                                enabled = allMarked,
                                containerColor = PicoLime,
                                contentColor = JetInk,
                                height = 56.dp,
                                fontSize = 17.sp,
                                hapticsEnabled = hapticsEnabled,
                                modifier = Modifier.fillMaxWidth()
                            )
                        }
                    }

                    MysteryHeistPhase.DETECTIVE_REPLACE_TILE -> {
                        val spare = session.spareTilePool.firstOrNull()
                        var selectedTileId by remember { mutableStateOf(session.activeTiles.lastOrNull()?.id.orEmpty()) }
                        var chosenOpt by remember { mutableStateOf(0) }

                        Column(
                            modifier = Modifier
                                .fillMaxSize()
                                .verticalScroll(rememberScrollState()),
                            verticalArrangement = Arrangement.spacedBy(10.dp)
                        ) {
                            Text("ROUND ${session.roundNumber}: REPLACE 1 SCENE TILE", fontFamily = RubikFontFamily, fontWeight = FontWeight.Black, fontSize = 17.sp, color = themeColors.primaryText)
                            Text("Lead Detective swaps 1 older tile with:", fontFamily = NunitoFontFamily, fontWeight = FontWeight.Bold, fontSize = 13.sp, color = themeColors.secondaryText)
                            if (spare != null) {
                                ArcadePanelCard(
                                    containerColor = themeColors.panelBg,
                                    cornerRadius = 16.dp,
                                    lipHeight = 4.dp,
                                    modifier = Modifier.fillMaxWidth()
                                ) {
                                    Column(modifier = Modifier.padding(12.dp)) {
                                        Text("NEW TILE: ${spare.title.uppercase()}", fontFamily = RubikFontFamily, fontWeight = FontWeight.Black, fontSize = 14.sp, color = if (themeColors.isDark) PicoTeal else PicoCobalt)
                                        Spacer(Modifier.height(6.dp))
                                        FlowRow(horizontalArrangement = Arrangement.spacedBy(6.dp), verticalArrangement = Arrangement.spacedBy(6.dp)) {
                                            spare.options.forEachIndexed { idx, opt ->
                                                val picked = chosenOpt == idx
                                                Surface(
                                                    onClick = { chosenOpt = idx },
                                                    shape = RoundedCornerShape(10.dp),
                                                    color = if (picked) PicoCobalt else themeColors.panelBg,
                                                    border = BorderStroke(2.dp, themeColors.borderInk),
                                                    modifier = Modifier.heightIn(min = 48.dp)
                                                ) {
                                                    Row(
                                                        modifier = Modifier.padding(horizontal = 12.dp, vertical = 10.dp),
                                                        verticalAlignment = Alignment.CenterVertically,
                                                        horizontalArrangement = Arrangement.spacedBy(5.dp)
                                                    ) {
                                                        if (picked) StickerIcon(kind = StickerIconKind.CHECK_YES, size = 14.dp)
                                                        Text(opt, fontFamily = RubikFontFamily, fontWeight = FontWeight.Black, fontSize = 12.sp, color = if (picked) PureWhite else themeColors.primaryText)
                                                    }
                                                }
                                            }
                                        }
                                    }
                                }
                            }
                            Text("TAP TILE TO REPLACE:", fontFamily = RubikFontFamily, fontWeight = FontWeight.Black, fontSize = 13.sp, color = themeColors.primaryText)
                            session.activeTiles.drop(2).forEach { tile ->
                                val picked = tile.id == selectedTileId
                                ArcadePanelCard(
                                    onClick = { selectedTileId = tile.id },
                                    containerColor = if (picked) PicoGold else themeColors.panelBg,
                                    cornerRadius = 14.dp,
                                    lipHeight = 3.dp,
                                    hapticsEnabled = hapticsEnabled,
                                    modifier = Modifier.fillMaxWidth()
                                ) {
                                    Text(
                                        "${tile.title}: ${tile.chosenOptionIndex?.let { tile.options.getOrNull(it) }.orEmpty()}",
                                        fontFamily = RubikFontFamily,
                                        fontWeight = FontWeight.Black,
                                        fontSize = 14.sp,
                                        color = if (picked) JetInk else themeColors.primaryText,
                                        modifier = Modifier.padding(12.dp)
                                    )
                                }
                            }
                            ChunkyPillButton(
                                text = "SWAP TILE & DISCUSS",
                                onClick = { onReplaceTile(selectedTileId, chosenOpt) },
                                containerColor = PicoLime,
                                contentColor = JetInk,
                                height = 56.dp,
                                fontSize = 17.sp,
                                hapticsEnabled = hapticsEnabled,
                                modifier = Modifier.fillMaxWidth()
                            )
                        }
                    }

                    MysteryHeistPhase.INVESTIGATION_DISCUSSION -> {
                        Column(modifier = Modifier.fillMaxSize()) {
                            LazyColumn(
                                modifier = Modifier
                                    .weight(1f)
                                    .fillMaxWidth(),
                                verticalArrangement = Arrangement.spacedBy(10.dp)
                            ) {
                                item {
                                    Row(
                                        verticalAlignment = Alignment.CenterVertically,
                                        horizontalArrangement = Arrangement.spacedBy(10.dp)
                                    ) {
                                        DeepGameMascot(
                                            kind = MascotKind.HEIST_FOX,
                                            size = 44.dp,
                                            mood = if (session.roundNumber >= 3) MascotMood.ALERT else MascotMood.WARM
                                        )
                                        Text(
                                            "DETECTIVE CLUES ON BOARD",
                                            fontFamily = RubikFontFamily,
                                            fontWeight = FontWeight.Black,
                                            fontSize = 13.sp,
                                            color = if (themeColors.isDark) PicoTeal else PicoCobalt
                                        )
                                    }
                                    Spacer(Modifier.height(6.dp))
                                    FlowRow(horizontalArrangement = Arrangement.spacedBy(6.dp), verticalArrangement = Arrangement.spacedBy(6.dp)) {
                                        session.activeTiles.forEach { tile ->
                                            val chosen = tile.chosenOptionIndex?.let { tile.options.getOrNull(it) } ?: "?"
                                            Surface(
                                                shape = RoundedCornerShape(12.dp),
                                                color = PicoCobalt,
                                                border = BorderStroke(2.dp, themeColors.borderInk)
                                            ) {
                                                Column(modifier = Modifier.padding(horizontal = 10.dp, vertical = 7.dp)) {
                                                    Text(tile.title, fontFamily = NunitoFontFamily, fontWeight = FontWeight.Bold, fontSize = 11.sp, color = PureWhite)
                                                    Text(chosen, fontFamily = RubikFontFamily, fontWeight = FontWeight.Black, fontSize = 13.sp, color = PureWhite)
                                                }
                                            }
                                        }
                                    }
                                }

                                item {
                                    Text("SUSPECTS & OPEN CARDS", fontFamily = RubikFontFamily, fontWeight = FontWeight.Black, fontSize = 13.sp, color = themeColors.primaryText)
                                }

                                items(session.suspects, key = { it.player.id }) { sp ->
                                    ArcadePanelCard(
                                        containerColor = themeColors.panelBg,
                                        cornerRadius = 16.dp,
                                        lipHeight = 4.dp,
                                        modifier = Modifier.fillMaxWidth()
                                    ) {
                                        Column(modifier = Modifier.padding(12.dp), verticalArrangement = Arrangement.spacedBy(6.dp)) {
                                            Row(
                                                modifier = Modifier.fillMaxWidth(),
                                                horizontalArrangement = Arrangement.SpaceBetween,
                                                verticalAlignment = Alignment.CenterVertically
                                            ) {
                                                Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                                                    PlayerAvatar(name = sp.player.name, photoDataUrl = sp.player.photoDataUrl, size = 30.dp)
                                                    Text(sp.player.name, fontFamily = RubikFontFamily, fontWeight = FontWeight.Black, fontSize = 15.sp, color = themeColors.primaryText)
                                                }
                                                Text(
                                                    if (sp.hasBadge) "🏅 Badge" else "Spent",
                                                    fontFamily = RubikFontFamily,
                                                    fontWeight = FontWeight.Black,
                                                    fontSize = 12.sp,
                                                    color = if (sp.hasBadge) (if (themeColors.isDark) PicoGold else PicoTangerine) else themeColors.secondaryText
                                                )
                                            }
                                            FlowRow(horizontalArrangement = Arrangement.spacedBy(6.dp), verticalArrangement = Arrangement.spacedBy(6.dp)) {
                                                sp.clueCards.forEach { clueCard ->
                                                    Surface(
                                                        shape = RoundedCornerShape(8.dp),
                                                        color = PicoCobalt,
                                                        border = BorderStroke(1.5.dp, themeColors.borderInk)
                                                    ) {
                                                        Text(clueCard, fontFamily = NunitoFontFamily, fontWeight = FontWeight.Bold, fontSize = 12.sp, color = PureWhite, modifier = Modifier.padding(horizontal = 8.dp, vertical = 4.dp))
                                                    }
                                                }
                                                sp.methodCards.forEach { methodCard ->
                                                    Surface(
                                                        shape = RoundedCornerShape(8.dp),
                                                        color = PicoGold,
                                                        border = BorderStroke(1.5.dp, themeColors.borderInk)
                                                    ) {
                                                        Text(methodCard, fontFamily = NunitoFontFamily, fontWeight = FontWeight.Bold, fontSize = 12.sp, color = JetInk, modifier = Modifier.padding(horizontal = 8.dp, vertical = 4.dp))
                                                    }
                                                }
                                            }
                                        }
                                    }
                                }
                            }

                            Spacer(Modifier.height(8.dp))
                            Row(horizontalArrangement = Arrangement.spacedBy(8.dp), modifier = Modifier.fillMaxWidth()) {
                                ChunkyPillButton(
                                    text = "ACCUSE!",
                                    onClick = { showAccuseModal = true },
                                    containerColor = PicoMagenta,
                                    contentColor = PureWhite,
                                    height = 56.dp,
                                    fontSize = 15.sp,
                                    hapticsEnabled = hapticsEnabled,
                                    modifier = Modifier.weight(1f),
                                    testTag = "heist_accuse_button"
                                )
                                ChunkyPillButton(
                                    text = if (session.roundNumber < 3) "NEXT ROUND" else "END CASE",
                                    onClick = onAdvanceRound,
                                    containerColor = PicoLime,
                                    contentColor = JetInk,
                                    height = 56.dp,
                                    fontSize = 15.sp,
                                    hapticsEnabled = hapticsEnabled,
                                    modifier = Modifier.weight(1f)
                                )
                            }
                        }
                    }

                    MysteryHeistPhase.FINAL_WITNESS_STEAL -> {
                        val candidates = session.suspects.filter { it.role != HeistRole.MASTER_THIEF && it.role != HeistRole.ACCOMPLICE }
                        Column(
                            modifier = Modifier
                                .fillMaxSize()
                                .verticalScroll(rememberScrollState()),
                            verticalArrangement = Arrangement.spacedBy(10.dp),
                            horizontalAlignment = Alignment.CenterHorizontally
                        ) {
                            DeepGameMascot(kind = MascotKind.HEIST_FOX, size = 62.dp, mood = MascotMood.ALERT)
                            DoubleOutlinedStickerText(
                                text = "HEIST SOLVED!",
                                fontSize = 26.sp,
                                fillColor = PicoLime
                            )
                            Text(
                                "${session.thief?.player?.name.orEmpty()} gets 1 final guess to spot the Eyewitness and steal the win!",
                                fontFamily = NunitoFontFamily,
                                fontWeight = FontWeight.Bold,
                                fontSize = 14.sp,
                                color = themeColors.primaryText,
                                textAlign = TextAlign.Center
                            )
                            candidates.forEach { cand ->
                                ArcadePanelCard(
                                    onClick = { onResolveWitnessGuess(cand.player.id) },
                                    containerColor = themeColors.panelBg,
                                    cornerRadius = 16.dp,
                                    lipHeight = 4.dp,
                                    hapticsEnabled = hapticsEnabled,
                                    modifier = Modifier.fillMaxWidth()
                                ) {
                                    Text(cand.player.name, fontFamily = RubikFontFamily, fontWeight = FontWeight.Black, fontSize = 16.sp, color = themeColors.primaryText, modifier = Modifier.padding(16.dp))
                                }
                            }
                        }
                    }

                    MysteryHeistPhase.GAME_OVER -> {
                        val detectivesWon = session.winningSide == "DETECTIVES"
                        Column(
                            modifier = Modifier
                                .fillMaxSize()
                                .verticalScroll(rememberScrollState()),
                            verticalArrangement = Arrangement.spacedBy(10.dp),
                            horizontalAlignment = Alignment.CenterHorizontally
                        ) {
                            DeepGameMascot(
                                kind = MascotKind.HEIST_FOX,
                                size = 76.dp,
                                mood = if (detectivesWon) MascotMood.CELEBRATING else MascotMood.SAD
                            )
                            val title = if (detectivesWon) "CASE SOLVED!" else "THIEF ESCAPED!"
                            DoubleOutlinedStickerText(
                                text = title,
                                fontSize = 28.sp,
                                fillColor = if (detectivesWon) PicoLime else PicoMagenta
                            )
                            Text(session.winReason, fontFamily = NunitoFontFamily, fontWeight = FontWeight.Bold, fontSize = 14.sp, color = themeColors.primaryText, textAlign = TextAlign.Center)
                            ArcadePanelCard(
                                containerColor = PicoGold,
                                cornerRadius = 18.dp,
                                lipHeight = 4.dp,
                                modifier = Modifier.fillMaxWidth()
                            ) {
                                Column(
                                    modifier = Modifier
                                        .fillMaxWidth()
                                        .padding(14.dp),
                                    horizontalAlignment = Alignment.CenterHorizontally
                                ) {
                                    Text("SOLUTION", fontFamily = RubikFontFamily, fontWeight = FontWeight.Black, fontSize = 12.sp, color = JetInk.copy(alpha = 0.75f))
                                    Text(
                                        "${session.thief?.player?.name.orEmpty()} • ${session.secretClueCard} + ${session.secretMethodCard}",
                                        fontFamily = RubikFontFamily,
                                        fontWeight = FontWeight.Black,
                                        fontSize = 16.sp,
                                        color = JetInk,
                                        textAlign = TextAlign.Center
                                    )
                                }
                            }
                            session.players.forEach { sp ->
                                ArcadePanelCard(
                                    containerColor = themeColors.panelBg,
                                    cornerRadius = 14.dp,
                                    lipHeight = 3.dp,
                                    modifier = Modifier.fillMaxWidth()
                                ) {
                                    Row(
                                        modifier = Modifier
                                            .fillMaxWidth()
                                            .padding(12.dp),
                                        horizontalArrangement = Arrangement.SpaceBetween
                                    ) {
                                        Text(sp.player.name, fontFamily = RubikFontFamily, fontWeight = FontWeight.Black, fontSize = 14.sp, color = themeColors.primaryText)
                                        Text(sp.role.title, fontFamily = RubikFontFamily, fontWeight = FontWeight.Black, fontSize = 14.sp, color = if (themeColors.isDark) PicoTeal else PicoCobalt)
                                    }
                                }
                            }
                            Row(horizontalArrangement = Arrangement.spacedBy(10.dp), modifier = Modifier.fillMaxWidth()) {
                                ChunkyPillButton(
                                    text = "PLAY AGAIN",
                                    onClick = onPlayAgain,
                                    containerColor = PicoLime,
                                    contentColor = JetInk,
                                    height = 58.dp,
                                    fontSize = 16.sp,
                                    hapticsEnabled = hapticsEnabled,
                                    modifier = Modifier.weight(1f)
                                )
                                ChunkyPillButton(
                                    text = "EXIT",
                                    onClick = onExitGame,
                                    containerColor = themeColors.panelBg,
                                    contentColor = themeColors.primaryText,
                                    height = 58.dp,
                                    fontSize = 16.sp,
                                    hapticsEnabled = hapticsEnabled,
                                    modifier = Modifier.weight(1f)
                                )
                            }
                        }
                    }
                }
            }
        }
    }

    if (showAccuseModal) {
        AccuseHeistDialog(
            suspects = session.suspects,
            onDismiss = { showAccuseModal = false },
            onSubmit = { accuserId, suspectId, clue, method ->
                showAccuseModal = false
                onSubmitAccusation(accuserId, suspectId, clue, method)
            }
        )
    }

    if (showSettingsSheet) {
        InGameLoserSettingsSheet(
            mode = MainGameMode.MYSTERY_HEIST,
            hapticsEnabled = hapticsEnabled,
            onDismiss = { showSettingsSheet = false }
        )
    }
    if (showConsequenceRoulette) {
        val loserLabel = if (session.winningSide == "DETECTIVES") "THE THIEF" else "INVESTIGATORS"
        LoserConsequenceRouletteSheet(
            loserLabel = loserLabel,
            mascot = MascotKind.HEIST_FOX,
            doneButtonText = "DONE",
            hapticsEnabled = hapticsEnabled,
            onDone = { showConsequenceRoulette = false }
        )
    }
    if (showTutorial) {
        InGameTutorialDialog(mode = MainGameMode.MYSTERY_HEIST, hapticsEnabled = hapticsEnabled) { showTutorial = false }
    }
    if (showExitDialog) {
        PicoboomQuitSheet(
            title = "QUIT GAME?",
            subtitle = "The active Mystery Heist investigation will be closed.",
            quitLabel = "Quit",
            keepPlayingLabel = "Keep Playing",
            onKeepPlaying = { showExitDialog = false },
            onQuit = {
                showExitDialog = false
                onExitGame()
            },
            hapticsEnabled = hapticsEnabled
        )
    }
}

@OptIn(ExperimentalLayoutApi::class)
@Composable
private fun AccuseHeistDialog(
    suspects: List<HeistPlayerState>,
    onDismiss: () -> Unit,
    onSubmit: (accuserId: String, suspectId: String, clue: String, method: String) -> Unit
) {
    val themeColors = PicoboomTheme.colors
    val badgeHolders = suspects.filter { it.hasBadge }
    var accuserId by remember { mutableStateOf(badgeHolders.firstOrNull()?.player?.id.orEmpty()) }
    var targetSuspectId by remember { mutableStateOf(suspects.firstOrNull()?.player?.id.orEmpty()) }
    val targetState = suspects.find { it.player.id == targetSuspectId } ?: suspects.firstOrNull()
    var pickedClue by remember(targetSuspectId) { mutableStateOf(targetState?.clueCards?.firstOrNull().orEmpty()) }
    var pickedMethod by remember(targetSuspectId) { mutableStateOf(targetState?.methodCards?.firstOrNull().orEmpty()) }

    AlertDialog(
        onDismissRequest = onDismiss,
        containerColor = themeColors.panelBg,
        titleContentColor = themeColors.primaryText,
        title = { Text("Spend Investigator Badge", fontFamily = RubikFontFamily, fontWeight = FontWeight.Black) },
        text = {
            Column(modifier = Modifier.verticalScroll(rememberScrollState()), verticalArrangement = Arrangement.spacedBy(8.dp)) {
                Text("Who is accusing?", fontFamily = RubikFontFamily, fontWeight = FontWeight.Black, fontSize = 12.sp, color = themeColors.primaryText)
                FlowRow(horizontalArrangement = Arrangement.spacedBy(6.dp), verticalArrangement = Arrangement.spacedBy(6.dp)) {
                    badgeHolders.forEach { sp ->
                        val picked = sp.player.id == accuserId
                        Surface(
                            onClick = { accuserId = sp.player.id },
                            shape = RoundedCornerShape(10.dp),
                            color = if (picked) PicoLime else themeColors.panelBg,
                            border = BorderStroke(2.dp, themeColors.borderInk),
                            modifier = Modifier.heightIn(min = 48.dp)
                        ) {
                            Row(
                                modifier = Modifier.padding(horizontal = 10.dp, vertical = 8.dp),
                                verticalAlignment = Alignment.CenterVertically,
                                horizontalArrangement = Arrangement.spacedBy(4.dp)
                            ) {
                                if (picked) StickerIcon(kind = StickerIconKind.CHECK_YES, size = 14.dp)
                                Text(sp.player.name, fontFamily = RubikFontFamily, fontWeight = FontWeight.Black, fontSize = 12.sp, color = if (picked) JetInk else themeColors.primaryText)
                            }
                        }
                    }
                }
                Text("Suspect:", fontFamily = RubikFontFamily, fontWeight = FontWeight.Black, fontSize = 12.sp, color = themeColors.primaryText)
                FlowRow(horizontalArrangement = Arrangement.spacedBy(6.dp), verticalArrangement = Arrangement.spacedBy(6.dp)) {
                    suspects.forEach { sp ->
                        val picked = sp.player.id == targetSuspectId
                        Surface(
                            onClick = { targetSuspectId = sp.player.id },
                            shape = RoundedCornerShape(10.dp),
                            color = if (picked) PicoMagenta else themeColors.panelBg,
                            border = BorderStroke(2.dp, themeColors.borderInk),
                            modifier = Modifier.heightIn(min = 48.dp)
                        ) {
                            Row(
                                modifier = Modifier.padding(horizontal = 10.dp, vertical = 8.dp),
                                verticalAlignment = Alignment.CenterVertically,
                                horizontalArrangement = Arrangement.spacedBy(4.dp)
                            ) {
                                if (picked) StickerIcon(kind = StickerIconKind.CHECK_YES, size = 14.dp)
                                Text(sp.player.name, fontFamily = RubikFontFamily, fontWeight = FontWeight.Black, fontSize = 12.sp, color = if (picked) PureWhite else themeColors.primaryText)
                            }
                        }
                    }
                }
                Text("Suspect's Clue:", fontFamily = RubikFontFamily, fontWeight = FontWeight.Black, fontSize = 12.sp, color = if (themeColors.isDark) PicoTeal else PicoCobalt)
                FlowRow(horizontalArrangement = Arrangement.spacedBy(6.dp), verticalArrangement = Arrangement.spacedBy(6.dp)) {
                    targetState?.clueCards.orEmpty().forEach { c ->
                        val picked = c == pickedClue
                        Surface(
                            onClick = { pickedClue = c },
                            shape = RoundedCornerShape(10.dp),
                            color = if (picked) PicoCobalt else themeColors.panelBg,
                            border = BorderStroke(2.dp, themeColors.borderInk),
                            modifier = Modifier.heightIn(min = 48.dp)
                        ) {
                            Row(
                                modifier = Modifier.padding(horizontal = 10.dp, vertical = 8.dp),
                                verticalAlignment = Alignment.CenterVertically,
                                horizontalArrangement = Arrangement.spacedBy(4.dp)
                            ) {
                                if (picked) StickerIcon(kind = StickerIconKind.CHECK_YES, size = 14.dp)
                                Text(c, fontFamily = RubikFontFamily, fontWeight = FontWeight.Black, fontSize = 12.sp, color = if (picked) PureWhite else themeColors.primaryText)
                            }
                        }
                    }
                }
                Text("Suspect's Tool:", fontFamily = RubikFontFamily, fontWeight = FontWeight.Black, fontSize = 12.sp, color = if (themeColors.isDark) PicoGold else PicoTangerine)
                FlowRow(horizontalArrangement = Arrangement.spacedBy(6.dp), verticalArrangement = Arrangement.spacedBy(6.dp)) {
                    targetState?.methodCards.orEmpty().forEach { m ->
                        val picked = m == pickedMethod
                        Surface(
                            onClick = { pickedMethod = m },
                            shape = RoundedCornerShape(10.dp),
                            color = if (picked) PicoGold else themeColors.panelBg,
                            border = BorderStroke(2.dp, themeColors.borderInk),
                            modifier = Modifier.heightIn(min = 48.dp)
                        ) {
                            Row(
                                modifier = Modifier.padding(horizontal = 10.dp, vertical = 8.dp),
                                verticalAlignment = Alignment.CenterVertically,
                                horizontalArrangement = Arrangement.spacedBy(4.dp)
                            ) {
                                if (picked) StickerIcon(kind = StickerIconKind.CHECK_YES, size = 14.dp)
                                Text(m, fontFamily = RubikFontFamily, fontWeight = FontWeight.Black, fontSize = 12.sp, color = if (picked) JetInk else themeColors.primaryText)
                            }
                        }
                    }
                }
            }
        },
        confirmButton = {
            TextButton(
                enabled = accuserId.isNotBlank() && targetSuspectId.isNotBlank() && pickedClue.isNotBlank() && pickedMethod.isNotBlank(),
                onClick = { onSubmit(accuserId, targetSuspectId, pickedClue, pickedMethod) },
                colors = ButtonDefaults.textButtonColors(contentColor = if (themeColors.isDark) PicoGold else PicoMagenta)
            ) {
                Text("ACCUSE", fontFamily = RubikFontFamily, fontWeight = FontWeight.Black)
            }
        },
        dismissButton = {
            TextButton(
                onClick = onDismiss,
                colors = ButtonDefaults.textButtonColors(contentColor = themeColors.primaryText)
            ) { Text("Cancel", fontFamily = RubikFontFamily, fontWeight = FontWeight.Bold) }
        }
    )
}
