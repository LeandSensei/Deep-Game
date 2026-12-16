package com.example.ui.screens

import android.net.Uri
import androidx.activity.compose.BackHandler
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.gestures.detectDragGestures
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.WindowInsets
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.safeDrawing
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.layout.windowInsetsPadding
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.DisposableEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableFloatStateOf
import androidx.compose.runtime.mutableStateListOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.StrokeJoin
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.input.pointer.pointerInput
import androidx.compose.ui.layout.onSizeChanged
import androidx.compose.ui.platform.LocalView
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.IntSize
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.audio.AudioMood
import com.example.audio.HeaderMuteButton
import com.example.audio.LocalPartyAudio
import com.example.audio.PartyAudioEffect
import com.example.audio.SfxKind
import com.example.data.PartyPackDeckFull
import com.example.data.PlayerGroupWithPlayers
import com.example.referee.DrawingIntegrityReferee
import com.example.referee.DrawingRefereeHudBar
import com.example.referee.ModeRefereeBadge
import com.example.ui.components.PicoboomActionModal
import com.example.ui.components.PicoboomQuitSheet
import com.example.ui.components.AnimatedGradientBackdrop
import com.example.ui.components.ArcadeCornerNavTab
import com.example.ui.components.ArcadePanelCard
import com.example.ui.components.ChunkyPillButton
import com.example.ui.components.ComicSunburstBackground
import com.example.ui.components.DECK_BAND_CYCLE
import com.example.ui.components.DeepGameMascot
import com.example.ui.components.DoubleOutlinedStickerText
import com.example.ui.components.FullBleedTopBar
import androidx.compose.runtime.LaunchedEffect
import com.example.ui.components.InGameLoserSettingsSheet
import com.example.ui.components.InGameTutorialDialog
import com.example.ui.components.LocalLoserConsequences
import com.example.ui.components.LoserConsequenceRouletteSheet
import com.example.ui.components.MascotKind
import com.example.ui.components.MascotMood
import com.example.ui.components.PlayerAvatar
import com.example.ui.components.StickerIcon
import com.example.ui.components.StickerIconButton
import com.example.ui.components.StickerIconKind
import com.example.ui.components.arcadeFieldColors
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
import com.example.viewmodel.DrawStroke
import com.example.viewmodel.MainGameMode
import com.example.viewmodel.TelestrationPhase
import com.example.viewmodel.TelestrationStepType
import com.example.viewmodel.TelestrationsSessionState

@Composable
fun TelestrationsSetupScreen(
    groups: List<PlayerGroupWithPlayers>,
    selectedGroupId: String?,
    selectedStartingPlayerId: String?,
    packs: List<PartyPackDeckFull>,
    selectedPackId: String?,
    hapticsEnabled: Boolean,
    onBack: () -> Unit,
    onSelectGroup: (String) -> Unit,
    onSelectStartingPlayer: (String) -> Unit,
    onAddPlayer: (groupId: String, name: String, photoUri: Uri?) -> Unit,
    onSelectPack: (String) -> Unit,
    onOpenDeckManager: () -> Unit,
    onStartGame: (singleChainMode: Boolean) -> Unit
) {
    val activeGroup = groups.find { it.group.id == selectedGroupId } ?: groups.firstOrNull()
    val activePack = packs.find { it.deck.id == selectedPackId } ?: packs.firstOrNull()
    var singleChainMode by remember { mutableStateOf(false) }
    var showAddPlayerDialog by remember { mutableStateOf(false) }

    val canStart = (activeGroup?.players?.size ?: 0) >= 2
    val themeColors = PicoboomTheme.colors
    val audio = LocalPartyAudio.current

    ComicSunburstBackground(
        primaryRed = themeColors.stageBg,
        mode = MainGameMode.TELESTRATIONS,
        variantId = if (singleChainMode) "quick_chain" else "classic"
    ) {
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
                    testTag = "telestrations_setup_back"
                )
                DoubleOutlinedStickerText(
                    text = "TELESTRATIONS",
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
                        testTag = "telestrations_add_player"
                    )
                }
            }

            Spacer(modifier = Modifier.height(10.dp))

            LazyColumn(
                modifier = Modifier
                    .weight(1f)
                    .fillMaxWidth(),
                verticalArrangement = Arrangement.spacedBy(12.dp)
            ) {
                item {
                    Box(modifier = Modifier.fillMaxWidth(), contentAlignment = Alignment.Center) {
                        DeepGameMascot(
                            kind = MascotKind.DOODLE_BRUSH,
                            size = 68.dp,
                            mood = MascotMood.WARM,
                            variantId = if (singleChainMode) "quick_chain" else "classic"
                        )
                    }
                }
                item {
                    LazyRow(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                        items(groups, key = { it.group.id }) { gw ->
                            val selected = gw.group.id == activeGroup?.group?.id
                            Surface(
                                onClick = { onSelectGroup(gw.group.id) },
                                shape = RoundedCornerShape(50),
                                color = if (selected) PicoGold else themeColors.panelBg,
                                border = BorderStroke(3.dp, themeColors.borderInk),
                                modifier = Modifier.height(48.dp)
                            ) {
                                Box(contentAlignment = Alignment.Center, modifier = Modifier.padding(horizontal = 16.dp)) {
                                    Text(
                                        "${gw.group.name} (${gw.players.size})",
                                        fontFamily = RubikFontFamily,
                                        fontWeight = FontWeight.Black,
                                        fontSize = 14.sp,
                                        color = if (selected) JetInk else themeColors.primaryText
                                    )
                                }
                            }
                        }
                    }
                }

                item {
                    Text(
                        "CHAIN STYLE",
                        fontFamily = RubikFontFamily,
                        fontWeight = FontWeight.Black,
                        fontSize = 13.sp,
                        color = themeColors.primaryText
                    )
                    Spacer(Modifier.height(6.dp))
                    Row(horizontalArrangement = Arrangement.spacedBy(10.dp), modifier = Modifier.fillMaxWidth()) {
                        val allChainsBg = if (!singleChainMode) PicoGold else themeColors.panelBg
                        val allChainsFg = picoboomForegroundOn(allChainsBg, themeColors.isDark)
                        val allChainsSub = picoboomSubtitleOn(allChainsBg, themeColors.isDark)
                        ArcadePanelCard(
                            onClick = {
                                if (singleChainMode) {
                                    audio.playSfx(SfxKind.VARIATION_SWIPE)
                                    singleChainMode = false
                                }
                            },
                            containerColor = allChainsBg,
                            cornerRadius = 18.dp,
                            lipHeight = 4.dp,
                            hapticsEnabled = hapticsEnabled,
                            modifier = Modifier.weight(1f)
                        ) {
                            Column(
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .padding(horizontal = 10.dp, vertical = 12.dp),
                                verticalArrangement = Arrangement.Center,
                                horizontalAlignment = Alignment.CenterHorizontally
                            ) {
                                Text("ALL CHAINS", fontFamily = RubikFontFamily, fontWeight = FontWeight.Black, fontSize = 14.sp, color = allChainsFg)
                                Text("1 book per player", fontFamily = NunitoFontFamily, fontWeight = FontWeight.Bold, fontSize = 11.sp, color = allChainsSub)
                            }
                        }
                        val quickBg = if (singleChainMode) PicoLime else themeColors.panelBg
                        val quickFg = picoboomForegroundOn(quickBg, themeColors.isDark)
                        val quickSub = picoboomSubtitleOn(quickBg, themeColors.isDark)
                        ArcadePanelCard(
                            onClick = {
                                if (!singleChainMode) {
                                    audio.playSfx(SfxKind.VARIATION_SWIPE)
                                    singleChainMode = true
                                }
                            },
                            containerColor = quickBg,
                            cornerRadius = 18.dp,
                            lipHeight = 4.dp,
                            hapticsEnabled = hapticsEnabled,
                            modifier = Modifier.weight(1f)
                        ) {
                            Column(
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .padding(horizontal = 10.dp, vertical = 12.dp),
                                verticalArrangement = Arrangement.Center,
                                horizontalAlignment = Alignment.CenterHorizontally
                            ) {
                                Text("1 QUICK CHAIN", fontFamily = RubikFontFamily, fontWeight = FontWeight.Black, fontSize = 14.sp, color = quickFg)
                                Text("Fast group relay", fontFamily = NunitoFontFamily, fontWeight = FontWeight.Bold, fontSize = 11.sp, color = quickSub)
                            }
                        }
                    }
                }

                item {
                    Text(
                        "TAP WHO DRAWS FIRST",
                        fontFamily = RubikFontFamily,
                        fontWeight = FontWeight.Black,
                        fontSize = 13.sp,
                        color = themeColors.primaryText
                    )
                    Spacer(Modifier.height(6.dp))
                    LazyRow(horizontalArrangement = Arrangement.spacedBy(10.dp)) {
                        items(activeGroup?.players.orEmpty(), key = { it.id }) { player ->
                            val isStarter = player.id == (selectedStartingPlayerId ?: activeGroup?.players?.firstOrNull()?.id)
                            ArcadePanelCard(
                                onClick = { onSelectStartingPlayer(player.id) },
                                containerColor = if (isStarter) PicoTeal else themeColors.panelBg,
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
                                    Text(player.name, fontFamily = RubikFontFamily, fontWeight = FontWeight.Black, fontSize = 14.sp, color = if (isStarter) JetInk else themeColors.primaryText)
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
                            "PROMPT PACK",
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
                            val isSelected = pack.deck.id == activePack?.deck?.id
                            val bandColor = DECK_BAND_CYCLE[idx % DECK_BAND_CYCLE.size]
                            val cardBg = if (isSelected) bandColor else themeColors.panelBg
                            val cardFg = picoboomForegroundOn(cardBg, themeColors.isDark)
                            val cardSub = picoboomSubtitleOn(cardBg, themeColors.isDark)
                            ArcadePanelCard(
                                onClick = { onSelectPack(pack.deck.id) },
                                containerColor = cardBg,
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
                                            Text(pack.deck.name, fontFamily = RubikFontFamily, fontWeight = FontWeight.Black, fontSize = 16.sp, color = cardFg)
                                            Text(
                                                "${pack.totalCount} prompts",
                                                fontFamily = NunitoFontFamily,
                                                fontWeight = FontWeight.Bold,
                                                fontSize = 12.sp,
                                                color = cardSub
                                            )
                                        }
                                    }
                                    if (isSelected) {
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

            Spacer(modifier = Modifier.height(10.dp))
            ChunkyPillButton(
                text = if (canStart) "START SKETCHING" else "NEED 2+ PLAYERS",
                onClick = { onStartGame(singleChainMode) },
                enabled = canStart,
                containerColor = PicoLime,
                contentColor = JetInk,
                stickerIcon = StickerIconKind.PLAY_TRIANGLE,
                height = 62.dp,
                fontSize = 19.sp,
                hapticsEnabled = hapticsEnabled,
                modifier = Modifier.fillMaxWidth(),
                testTag = "telestrations_start_button"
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

@Composable
fun TelestrationsPlayScreen(
    session: TelestrationsSessionState,
    hapticsEnabled: Boolean,
    onOpenInput: () -> Unit,
    onSubmitDrawing: (List<DrawStroke>) -> Unit,
    onSubmitGuess: (String) -> Unit,
    onAdvanceReveal: () -> Unit,
    onPlayAgain: () -> Unit,
    onExitGame: () -> Unit
) {
    val view = LocalView.current
    DisposableEffect(view) {
        view.keepScreenOn = true
        onDispose { view.keepScreenOn = false }
    }

    var showTutorial by remember { mutableStateOf(false) }
    var showExitDialog by remember { mutableStateOf(false) }
    var showInGameSettings by remember { mutableStateOf(false) }
    var showConsequenceRoulette by remember { mutableStateOf(false) }
    var consequenceShown by remember(session.chains.size) { mutableStateOf(false) }
    val loserConsequences = LocalLoserConsequences.current
    BackHandler { showExitDialog = true }

    LaunchedEffect(session.phase, loserConsequences.enabled) {
        if (session.phase == TelestrationPhase.FINISHED && loserConsequences.enabled && !consequenceShown) {
            consequenceShown = true
            showConsequenceRoulette = true
        }
    }

    val audio = LocalPartyAudio.current
    PartyAudioEffect(
        mood = when (session.phase) {
            TelestrationPhase.REVEAL_CHAINS, TelestrationPhase.FINISHED -> AudioMood.VICTORY_FANFARE
            else -> AudioMood.ARCADE_ENERGETIC
        }
    )

    LaunchedEffect(session.phase) {
        when (session.phase) {
            TelestrationPhase.DRAWING, TelestrationPhase.GUESSING -> audio.playSfx(SfxKind.CARD_FLIP)
            TelestrationPhase.REVEAL_CHAINS -> audio.playSfx(SfxKind.TWIST_REVEAL)
            TelestrationPhase.FINISHED -> audio.playSfx(SfxKind.WIN_FANFARE)
            else -> Unit
        }
    }

    LaunchedEffect(session.revealChainIndex, session.revealStepLimit) {
        if (session.phase == TelestrationPhase.REVEAL_CHAINS && session.revealStepLimit > 1) {
            audio.playSfx(SfxKind.TWIST_REVEAL)
        }
    }

    val themeColors = PicoboomTheme.colors
    val isDrawPass = session.activeStepType == TelestrationStepType.DRAW
    val topColor = when (session.phase) {
        TelestrationPhase.DRAWING -> PicoGold.copy(alpha = 0.30f)
        TelestrationPhase.GUESSING -> PicoTeal.copy(alpha = 0.32f)
        TelestrationPhase.REVEAL_CHAINS, TelestrationPhase.FINISHED -> PicoMagenta.copy(alpha = 0.28f)
        TelestrationPhase.PASS_DEVICE, TelestrationPhase.PROMPT_REVEAL ->
            if (isDrawPass) PicoGold.copy(alpha = 0.30f) else PicoTeal.copy(alpha = 0.32f)
    }

    AnimatedGradientBackdrop(
        topColor = topColor,
        bottomColor = themeColors.stageBg,
        mode = MainGameMode.TELESTRATIONS,
        celebrating = session.phase == TelestrationPhase.REVEAL_CHAINS || session.phase == TelestrationPhase.FINISHED
    ) {
        Column(
            modifier = Modifier
                .fillMaxSize()
                .windowInsetsPadding(WindowInsets.safeDrawing)
                .padding(start = 18.dp, end = 18.dp, top = 20.dp, bottom = 26.dp)
                .widthIn(max = 600.dp)
                .align(Alignment.Center),
            horizontalAlignment = Alignment.CenterHorizontally
        ) {
            FullBleedTopBar(
                onExit = { showExitDialog = true },
                exitDescription = "Exit Game",
                exitTestTag = "telestrations_exit_button",
                buttonContainerColor = PicoMagenta,
                centerContent = {
                    Surface(
                        shape = RoundedCornerShape(50),
                        color = themeColors.panelBg,
                        border = BorderStroke(2.5.dp, themeColors.borderInk)
                    ) {
                        Text(
                            text = if (session.phase == TelestrationPhase.REVEAL_CHAINS || session.phase == TelestrationPhase.FINISHED) {
                                "BOOK ${session.revealChainIndex + 1} / ${session.chains.size}"
                            } else {
                                "STEP ${session.currentRoundIndex + 1} / ${session.stepsPerChain}"
                            },
                            fontFamily = RubikFontFamily,
                            fontWeight = FontWeight.Black,
                            fontSize = 14.sp,
                            color = themeColors.primaryText,
                            modifier = Modifier.padding(horizontal = 14.dp, vertical = 6.dp)
                        )
                    }
                },
                rightActions = {
                    StickerIconButton(
                        iconKind = StickerIconKind.HELP_QUESTION,
                        contentDescription = "How to Play",
                        onClick = { showTutorial = true },
                        containerColor = PicoGold,
                        hapticsEnabled = hapticsEnabled,
                        testTag = "telestrations_help_button"
                    )
                    StickerIconButton(
                        iconKind = StickerIconKind.SETTINGS_GEAR,
                        contentDescription = "Game Settings",
                        onClick = { showInGameSettings = true },
                        containerColor = PicoCobalt,
                        hapticsEnabled = hapticsEnabled,
                        testTag = "telestrations_settings_button"
                    )
                }
            )

            Spacer(modifier = Modifier.height(10.dp))

            when (session.phase) {
                TelestrationPhase.PASS_DEVICE,
                TelestrationPhase.PROMPT_REVEAL -> {
                    val actor = session.activeActor
                    Column(
                        modifier = Modifier
                            .weight(1f)
                            .fillMaxWidth()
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
                            DeepGameMascot(kind = MascotKind.DOODLE_BRUSH, size = 94.dp, mood = MascotMood.ALERT)
                            Spacer(Modifier.height(14.dp))
                            Text(
                                "PASS THE PHONE TO",
                                fontFamily = NunitoFontFamily,
                                fontWeight = FontWeight.Bold,
                                fontSize = 14.sp,
                                color = themeColors.secondaryText
                            )
                            Spacer(Modifier.height(8.dp))
                            if (actor != null) {
                                PlayerAvatar(name = actor.name, photoDataUrl = actor.photoDataUrl, size = 78.dp)
                                Spacer(Modifier.height(10.dp))
                                DoubleOutlinedStickerText(
                                    text = actor.name.uppercase(),
                                    fontSize = 32.sp,
                                    fillColor = PicoGold
                                )
                            }
                            Spacer(Modifier.height(10.dp))
                            Text(
                                text = if (isDrawPass) "Only you look — time to draw!" else "Look closely and guess the sketch!",
                                fontFamily = NunitoFontFamily,
                                fontWeight = FontWeight.Bold,
                                fontSize = 16.sp,
                                color = themeColors.primaryText,
                                textAlign = TextAlign.Center
                            )
                        }
                        ChunkyPillButton(
                            text = if (isDrawPass) "PEEK & DRAW" else "VIEW SKETCH",
                            onClick = onOpenInput,
                            containerColor = PicoLime,
                            contentColor = JetInk,
                            stickerIcon = StickerIconKind.EYE_PEEK,
                            height = 62.dp,
                            fontSize = 19.sp,
                            hapticsEnabled = hapticsEnabled,
                            modifier = Modifier.fillMaxWidth(),
                            testTag = "telestrations_ready_button"
                        )
                    }
                }

                TelestrationPhase.DRAWING -> {
                    val promptText = session.previousStepForActive?.guessText
                        ?: session.activeChain?.secretPrompt.orEmpty()
                    TelestrationsCanvasStep(
                        promptText = promptText,
                        hapticsEnabled = hapticsEnabled,
                        onSubmit = onSubmitDrawing,
                        modifier = Modifier
                            .weight(1f)
                            .fillMaxWidth()
                    )
                }

                TelestrationPhase.GUESSING -> {
                    val prevDrawing = session.previousStepForActive
                    var guessText by remember(session.currentRoundIndex, session.currentChainCursor) {
                        mutableStateOf("")
                    }
                    Column(
                        modifier = Modifier
                            .weight(1f)
                            .fillMaxWidth(),
                        verticalArrangement = Arrangement.SpaceBetween,
                        horizontalAlignment = Alignment.CenterHorizontally
                    ) {
                        Row(
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(10.dp)
                        ) {
                            DeepGameMascot(kind = MascotKind.DOODLE_BRUSH, size = 48.dp, mood = MascotMood.WARM)
                            DoubleOutlinedStickerText(
                                text = "WHAT IS THIS?",
                                fontSize = 24.sp,
                                fillColor = PicoCobalt
                            )
                        }
                        Surface(
                            shape = RoundedCornerShape(24.dp),
                            color = PureWhite,
                            border = BorderStroke(4.dp, themeColors.borderInk),
                            modifier = Modifier
                                .fillMaxWidth()
                                .weight(1f)
                                .padding(vertical = 10.dp)
                        ) {
                            DrawingStrokesViewer(
                                strokes = prevDrawing?.strokes.orEmpty(),
                                modifier = Modifier
                                    .fillMaxSize()
                                    .padding(8.dp)
                            )
                        }
                        OutlinedTextField(
                            value = guessText,
                            onValueChange = { guessText = it },
                            label = { Text("Your Guess") },
                            singleLine = true,
                            shape = RoundedCornerShape(16.dp),
                            colors = arcadeFieldColors(focusedBorderColor = PicoCobalt),
                            modifier = Modifier
                                .fillMaxWidth()
                                .testTag("telestrations_guess_input")
                        )
                        Spacer(Modifier.height(10.dp))
                        ChunkyPillButton(
                            text = "SUBMIT GUESS",
                            onClick = { onSubmitGuess(guessText) },
                            enabled = guessText.isNotBlank(),
                            containerColor = PicoLime,
                            contentColor = JetInk,
                            stickerIcon = StickerIconKind.CHECK_YES,
                            height = 60.dp,
                            fontSize = 18.sp,
                            hapticsEnabled = hapticsEnabled,
                            modifier = Modifier.fillMaxWidth(),
                            testTag = "telestrations_submit_guess"
                        )
                    }
                }

                TelestrationPhase.REVEAL_CHAINS,
                TelestrationPhase.FINISHED -> {
                    val chain = session.revealChain
                    val visibleSteps = chain?.steps?.take(session.revealStepLimit).orEmpty()
                    Column(
                        modifier = Modifier
                            .weight(1f)
                            .fillMaxWidth(),
                        horizontalAlignment = Alignment.CenterHorizontally
                    ) {
                        DeepGameMascot(
                            kind = MascotKind.DOODLE_BRUSH,
                            size = 56.dp,
                            mood = MascotMood.CELEBRATING
                        )
                        Spacer(Modifier.height(6.dp))
                        if (chain != null) {
                            ArcadePanelCard(
                                containerColor = PicoGold,
                                cornerRadius = 20.dp,
                                lipHeight = 4.dp,
                                modifier = Modifier.fillMaxWidth()
                            ) {
                                Column(
                                    modifier = Modifier
                                        .fillMaxWidth()
                                        .padding(14.dp),
                                    horizontalAlignment = Alignment.CenterHorizontally
                                ) {
                                    Text(
                                        "${chain.owner.name}'s Book • Secret Prompt:",
                                        fontFamily = NunitoFontFamily,
                                        fontWeight = FontWeight.Bold,
                                        fontSize = 12.sp,
                                        color = JetInk.copy(alpha = 0.78f)
                                    )
                                    Text(
                                        chain.secretPrompt,
                                        fontFamily = RubikFontFamily,
                                        fontWeight = FontWeight.Black,
                                        fontSize = 20.sp,
                                        color = JetInk,
                                        textAlign = TextAlign.Center
                                    )
                                }
                            }
                            Spacer(Modifier.height(10.dp))
                        }

                        LazyColumn(
                            modifier = Modifier
                                .weight(1f)
                                .fillMaxWidth(),
                            verticalArrangement = Arrangement.spacedBy(10.dp)
                        ) {
                            items(visibleSteps, key = { "${session.revealChainIndex}_${it.stepIndex}" }) { step ->
                                val stepBg = if (step.type == TelestrationStepType.DRAW) themeColors.panelBg else PicoTeal
                                val stepFg = if (step.type == TelestrationStepType.DRAW) themeColors.primaryText else JetInk
                                ArcadePanelCard(
                                    containerColor = stepBg,
                                    cornerRadius = 20.dp,
                                    lipHeight = 4.dp,
                                    modifier = Modifier.fillMaxWidth()
                                ) {
                                    Column(modifier = Modifier.padding(14.dp)) {
                                        Row(
                                            verticalAlignment = Alignment.CenterVertically,
                                            horizontalArrangement = Arrangement.spacedBy(8.dp)
                                        ) {
                                            PlayerAvatar(name = step.authorPlayer.name, photoDataUrl = step.authorPlayer.photoDataUrl, size = 28.dp)
                                            Text(
                                                text = "${step.authorPlayer.name} ${if (step.type == TelestrationStepType.DRAW) "drew:" else "guessed:"}",
                                                fontFamily = RubikFontFamily,
                                                fontWeight = FontWeight.Black,
                                                fontSize = 14.sp,
                                                color = stepFg
                                            )
                                        }
                                        Spacer(Modifier.height(8.dp))
                                        if (step.type == TelestrationStepType.DRAW) {
                                            Box(
                                                modifier = Modifier
                                                    .fillMaxWidth()
                                                    .height(180.dp)
                                                    .clip(RoundedCornerShape(14.dp))
                                                    .background(PureWhite)
                                                    .border(2.5.dp, themeColors.borderInk, RoundedCornerShape(14.dp))
                                            ) {
                                                DrawingStrokesViewer(strokes = step.strokes, modifier = Modifier.fillMaxSize())
                                            }
                                        } else {
                                            Text(
                                                text = "\"${step.guessText}\"",
                                                fontFamily = RubikFontFamily,
                                                fontWeight = FontWeight.Black,
                                                fontSize = 22.sp,
                                                color = stepFg
                                            )
                                        }
                                    }
                                }
                            }
                        }

                        Spacer(Modifier.height(10.dp))
                        if (session.phase == TelestrationPhase.FINISHED) {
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
                        } else {
                            val moreInChain = chain != null && session.revealStepLimit < chain.steps.size
                            ChunkyPillButton(
                                text = if (moreInChain) "REVEAL STEP" else "NEXT BOOK",
                                onClick = onAdvanceReveal,
                                containerColor = PicoGold,
                                contentColor = JetInk,
                                height = 60.dp,
                                fontSize = 18.sp,
                                hapticsEnabled = hapticsEnabled,
                                modifier = Modifier.fillMaxWidth(),
                                testTag = "telestrations_reveal_next"
                            )
                        }
                    }
                }
            }
        }
    }

    if (showInGameSettings) {
        InGameLoserSettingsSheet(
            mode = MainGameMode.TELESTRATIONS,
            hapticsEnabled = hapticsEnabled,
            onDismiss = { showInGameSettings = false }
        )
    }
    if (showConsequenceRoulette) {
        val lastPlayerName = session.players.lastOrNull()?.name ?: "THE DRIFTED CHAIN"
        LoserConsequenceRouletteSheet(
            loserLabel = lastPlayerName,
            mascot = MascotKind.DOODLE_BRUSH,
            doneButtonText = "DONE",
            hapticsEnabled = hapticsEnabled,
            onDone = { showConsequenceRoulette = false }
        )
    }
    if (showTutorial) {
        InGameTutorialDialog(mode = MainGameMode.TELESTRATIONS, hapticsEnabled = hapticsEnabled) {
            showTutorial = false
        }
    }
    if (showExitDialog) {
        PicoboomQuitSheet(
            title = "QUIT GAME?",
            subtitle = "Current Telestrations sketchbooks will be closed.",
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

@Composable
private fun TelestrationsCanvasStep(
    promptText: String,
    hapticsEnabled: Boolean,
    onSubmit: (List<DrawStroke>) -> Unit,
    modifier: Modifier = Modifier
) {
    val themeColors = PicoboomTheme.colors
    val paletteColors = listOf(
        0xFF0A0A0CL to JetInk,
        0xFF0066FFL to PicoCobalt,
        0xFFFF0055L to PicoMagenta,
        0xFF39E600L to PicoLime,
        0xFFFF5500L to PicoTangerine,
        0xFF8C1AFFL to PicoViolet
    )
    var selectedColorArgb by remember { mutableStateOf(0xFF0A0A0CL) }
    var strokeWidthPx by remember { mutableFloatStateOf(12f) }
    val completedStrokes = remember(promptText) { mutableStateListOf<DrawStroke>() }
    val currentPoints = remember { mutableStateListOf<Pair<Float, Float>>() }
    var canvasSize by remember { mutableStateOf(IntSize(1, 1)) }
    var promptHidden by remember { mutableStateOf(false) }
    var showClearConfirm by remember { mutableStateOf(false) }

    Column(
        modifier = modifier,
        horizontalAlignment = Alignment.CenterHorizontally
    ) {
        ArcadePanelCard(
            onClick = { promptHidden = !promptHidden },
            containerColor = PicoGold,
            cornerRadius = 18.dp,
            lipHeight = 4.dp,
            hapticsEnabled = hapticsEnabled,
            modifier = Modifier.fillMaxWidth()
        ) {
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 14.dp, vertical = 10.dp),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(10.dp)
            ) {
                DeepGameMascot(kind = MascotKind.DOODLE_BRUSH, size = 42.dp, mood = MascotMood.WARM)
                Column(
                    modifier = Modifier.weight(1f),
                    horizontalAlignment = Alignment.CenterHorizontally
                ) {
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(5.dp)
                ) {
                    StickerIcon(
                        kind = if (promptHidden) StickerIconKind.EYE_PEEK else StickerIconKind.EYE_HIDE,
                        size = 16.dp
                    )
                    Text(
                        text = if (promptHidden) "PROMPT HIDDEN • TAP TO SHOW" else "DRAW THIS • TAP TO HIDE",
                        fontFamily = NunitoFontFamily,
                        fontWeight = FontWeight.Bold,
                        fontSize = 11.sp,
                        color = JetInk.copy(alpha = 0.8f)
                    )
                }
                Text(
                    text = if (promptHidden) "• • • TAP TO REVEAL • • •" else promptText,
                    fontFamily = RubikFontFamily,
                    fontWeight = FontWeight.Black,
                    fontSize = 18.sp,
                    color = JetInk,
                    textAlign = TextAlign.Center,
                    maxLines = 2
                )
                }
            }
        }

        Spacer(Modifier.height(10.dp))

        Surface(
            shape = RoundedCornerShape(24.dp),
            color = PureWhite,
            border = BorderStroke(4.dp, themeColors.borderInk),
            modifier = Modifier
                .fillMaxWidth()
                .weight(1f)
        ) {
            val strokePath = remember { Path() }
            Canvas(
                modifier = Modifier
                    .fillMaxSize()
                    .onSizeChanged { canvasSize = it }
                    .pointerInput(selectedColorArgb, strokeWidthPx) {
                        detectDragGestures(
                            onDragStart = { offset ->
                                val w = canvasSize.width.coerceAtLeast(1).toFloat()
                                val h = canvasSize.height.coerceAtLeast(1).toFloat()
                                currentPoints.clear()
                                currentPoints.add((offset.x / w).coerceIn(0f, 1f) to (offset.y / h).coerceIn(0f, 1f))
                            },
                            onDrag = { change, _ ->
                                change.consume()
                                val w = canvasSize.width.coerceAtLeast(1).toFloat()
                                val h = canvasSize.height.coerceAtLeast(1).toFloat()
                                currentPoints.add((change.position.x / w).coerceIn(0f, 1f) to (change.position.y / h).coerceIn(0f, 1f))
                            },
                            onDragEnd = {
                                if (currentPoints.isNotEmpty()) {
                                    completedStrokes.add(
                                        DrawStroke(
                                            colorArgb = selectedColorArgb,
                                            strokeWidth = strokeWidthPx,
                                            points = currentPoints.toList()
                                        )
                                    )
                                    currentPoints.clear()
                                }
                            },
                            onDragCancel = {
                                currentPoints.clear()
                            }
                        )
                    }
            ) {
                completedStrokes.forEach { stroke ->
                    drawNormalizedStroke(stroke, strokePath)
                }
                if (currentPoints.isNotEmpty()) {
                    drawNormalizedStroke(DrawStroke(selectedColorArgb, strokeWidthPx, currentPoints.toList()), strokePath)
                }
            }
        }

        Spacer(Modifier.height(10.dp))

        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically
        ) {
            Row(horizontalArrangement = Arrangement.spacedBy(0.dp), verticalAlignment = Alignment.CenterVertically) {
                paletteColors.forEach { (argb, color) ->
                    val active = argb == selectedColorArgb
                    Box(
                        contentAlignment = Alignment.Center,
                        modifier = Modifier
                            .size(44.dp)
                            .clip(CircleShape)
                            .clickable { selectedColorArgb = argb }
                    ) {
                        Surface(
                            shape = CircleShape,
                            color = color,
                            border = BorderStroke(if (active) 3.5.dp else 2.dp, if (active) PicoGold else themeColors.borderInk),
                            modifier = Modifier.size(32.dp)
                        ) {
                            if (active) {
                                Box(contentAlignment = Alignment.Center) {
                                    StickerIcon(
                                        kind = StickerIconKind.CHECK_YES,
                                        contentDescription = "Selected color",
                                        size = 18.dp
                                    )
                                }
                            }
                        }
                    }
                }
            }
            Row(horizontalArrangement = Arrangement.spacedBy(4.dp), verticalAlignment = Alignment.CenterVertically) {
                StickerIconButton(
                    iconKind = StickerIconKind.BRUSH_PAINT,
                    contentDescription = "Brush Size",
                    onClick = {
                        strokeWidthPx = when {
                            strokeWidthPx < 10f -> 14f
                            strokeWidthPx < 20f -> 24f
                            else -> 7f
                        }
                    },
                    containerColor = PicoTeal,
                    size = 48.dp,
                    hapticsEnabled = hapticsEnabled
                )
                StickerIconButton(
                    iconKind = StickerIconKind.UNDO_ARROW,
                    contentDescription = "Undo",
                    onClick = { if (completedStrokes.isNotEmpty()) completedStrokes.removeAt(completedStrokes.lastIndex) },
                    containerColor = if (completedStrokes.isNotEmpty()) PicoGold else themeColors.panelBg,
                    size = 48.dp,
                    hapticsEnabled = hapticsEnabled
                )
                StickerIconButton(
                    iconKind = StickerIconKind.TRASH_DELETE,
                    contentDescription = "Clear",
                    onClick = { if (completedStrokes.isNotEmpty()) showClearConfirm = true },
                    containerColor = if (completedStrokes.isNotEmpty()) PicoMagenta else themeColors.panelBg,
                    size = 48.dp,
                    hapticsEnabled = hapticsEnabled
                )
            }
        }

        Spacer(Modifier.height(8.dp))

        val drawingVerdict = remember(completedStrokes.size) {
            DrawingIntegrityReferee.evaluate(completedStrokes.toList())
        }
        DrawingRefereeHudBar(verdict = drawingVerdict)

        Spacer(Modifier.height(10.dp))

        ChunkyPillButton(
            text = "DONE DRAWING",
            onClick = { onSubmit(completedStrokes.toList()) },
            enabled = !drawingVerdict.isBlocked,
            containerColor = PicoLime,
            contentColor = JetInk,
            stickerIcon = StickerIconKind.CHECK_YES,
            height = 56.dp,
            fontSize = 18.sp,
            hapticsEnabled = hapticsEnabled,
            modifier = Modifier.fillMaxWidth(),
            testTag = "telestrations_submit_drawing"
        )
    }

    if (showClearConfirm) {
        PicoboomActionModal(
            title = "CLEAR DRAWING?",
            subtitle = "All strokes on this canvas will be erased.",
            headerColor = PicoMagenta,
            iconKind = StickerIconKind.TRASH_DELETE,
            primaryLabel = "Clear Canvas",
            primaryButtonColor = PicoMagenta,
            primaryButtonContentColor = PureWhite,
            onPrimaryClick = {
                completedStrokes.clear()
                showClearConfirm = false
            },
            dismissLabel = "Keep Drawing",
            onDismiss = { showClearConfirm = false },
            hapticsEnabled = hapticsEnabled
        )
    }
}

@Composable
fun DrawingStrokesViewer(
    strokes: List<DrawStroke>,
    modifier: Modifier = Modifier
) {
    val strokePath = remember { Path() }
    Canvas(modifier = modifier) {
        strokes.forEach { stroke ->
            drawNormalizedStroke(stroke, strokePath)
        }
    }
}

private fun androidx.compose.ui.graphics.drawscope.DrawScope.drawNormalizedStroke(
    stroke: DrawStroke,
    scratchPath: Path
) {
    if (stroke.points.isEmpty()) return
    val color = Color(stroke.colorArgb)
    if (stroke.points.size == 1) {
        val pt = stroke.points.first()
        drawCircle(
            color = color,
            radius = stroke.strokeWidth * 0.5f,
            center = Offset(pt.first * size.width, pt.second * size.height)
        )
        return
    }
    scratchPath.reset()
    val first = stroke.points.first()
    scratchPath.moveTo(first.first * size.width, first.second * size.height)
    for (i in 1 until stroke.points.size) {
        val pt = stroke.points[i]
        scratchPath.lineTo(pt.first * size.width, pt.second * size.height)
    }
    drawPath(
        path = scratchPath,
        color = color,
        style = Stroke(width = stroke.strokeWidth, cap = StrokeCap.Round, join = StrokeJoin.Round)
    )
}
