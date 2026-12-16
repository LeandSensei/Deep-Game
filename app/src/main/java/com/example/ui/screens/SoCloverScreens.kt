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
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.layout.windowInsetsPadding
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.DisposableEffect
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalView
import androidx.compose.ui.platform.testTag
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
import com.example.referee.ClueRefereeAlertBanner
import com.example.referee.ModeRefereeBadge
import com.example.referee.WordClueReferee
import com.example.ui.components.AnimatedGradientBackdrop
import com.example.ui.components.ArcadeCornerNavTab
import com.example.ui.components.ArcadePanelCard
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
import com.example.ui.components.arcadeFieldColors
import com.example.ui.theme.JetInk
import com.example.ui.theme.NunitoFontFamily
import com.example.ui.theme.PicoCobalt
import com.example.ui.theme.PicoGold
import com.example.ui.theme.PicoLime
import com.example.ui.theme.PicoMagenta
import com.example.ui.theme.PicoTeal
import com.example.ui.theme.PicoViolet
import com.example.ui.theme.PicoboomTheme
import com.example.ui.theme.PureWhite
import com.example.ui.theme.RubikFontFamily
import com.example.ui.theme.picoboomForegroundOn
import com.example.ui.theme.picoboomSubtitleOn
import com.example.viewmodel.CloverCard
import com.example.viewmodel.MainGameMode
import com.example.viewmodel.SoCloverPhase
import com.example.viewmodel.SoCloverSessionState

@Composable
fun SoCloverSetupScreen(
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
    onStartGame: () -> Unit
) {
    val activeGroup = groups.find { it.group.id == selectedGroupId } ?: groups.firstOrNull()
    val activePack = packs.find { it.deck.id == selectedPackId } ?: packs.firstOrNull()
    val canStart = (activeGroup?.players?.size ?: 0) >= 2
    var showAddPlayerDialog by remember { mutableStateOf(false) }

    val themeColors = PicoboomTheme.colors

    ComicSunburstBackground(primaryRed = themeColors.stageBg, mode = MainGameMode.SO_CLOVER) {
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
                    testTag = "clover_setup_back"
                )
                DoubleOutlinedStickerText(
                    text = "SO CLOVER!",
                    fontSize = 26.sp,
                    fillColor = PicoLime
                )
                Row(horizontalArrangement = Arrangement.spacedBy(8.dp), verticalAlignment = Alignment.CenterVertically) {
                    HeaderMuteButton(sizeDp = 42)
                    StickerIconButton(
                        iconKind = StickerIconKind.ADD_PLUS,
                        contentDescription = "Add Player",
                        onClick = { showAddPlayerDialog = true },
                        containerColor = PicoLime,
                        hapticsEnabled = hapticsEnabled,
                        testTag = "clover_add_player"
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
                        DeepGameMascot(kind = MascotKind.CLOVER_BUDDY, size = 66.dp, mood = MascotMood.WARM)
                    }
                }
                item {
                    LazyRow(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                        items(groups, key = { it.group.id }) { gw ->
                            val selected = gw.group.id == activeGroup?.group?.id
                            Surface(
                                onClick = { onSelectGroup(gw.group.id) },
                                shape = RoundedCornerShape(50),
                                color = if (selected) PicoLime else themeColors.panelBg,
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
                        "TAP FIRST CLUE WRITER",
                        fontFamily = RubikFontFamily,
                        fontWeight = FontWeight.Black,
                        fontSize = 13.sp,
                        color = themeColors.primaryText
                    )
                    Spacer(Modifier.height(6.dp))
                    LazyRow(horizontalArrangement = Arrangement.spacedBy(10.dp)) {
                        items(activeGroup?.players.orEmpty(), key = { it.id }) { player ->
                            val selected = player.id == (selectedStartingPlayerId ?: activeGroup?.players?.firstOrNull()?.id)
                            ArcadePanelCard(
                                onClick = { onSelectStartingPlayer(player.id) },
                                containerColor = if (selected) PicoGold else themeColors.panelBg,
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
                                    Text(
                                        player.name,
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
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Text(
                            "KEYWORD PACK",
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
                                            Text(
                                                pack.deck.name,
                                                fontFamily = RubikFontFamily,
                                                fontWeight = FontWeight.Black,
                                                fontSize = 16.sp,
                                                color = fgColor
                                            )
                                            Text(
                                                "${pack.totalCount} clover words",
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
                text = if (canStart) "DEAL CLOVER BOARD" else "NEED 2+ PLAYERS",
                onClick = onStartGame,
                enabled = canStart,
                containerColor = PicoLime,
                contentColor = JetInk,
                stickerIcon = StickerIconKind.PLAY_TRIANGLE,
                height = 62.dp,
                fontSize = 19.sp,
                hapticsEnabled = hapticsEnabled,
                modifier = Modifier.fillMaxWidth(),
                testTag = "clover_start_button"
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
fun SoCloverPlayScreen(
    session: SoCloverSessionState,
    hapticsEnabled: Boolean,
    onOpenEnterClues: () -> Unit,
    onSubmitClues: (List<String>) -> Unit,
    onSelectTrayCard: (String?) -> Unit,
    onPlaceAtSlot: (Int) -> Unit,
    onRotateSlot: (Int) -> Unit,
    onCheckSolution: () -> Unit,
    onNextRound: () -> Unit,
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
    var showConsequenceRoulette by remember { mutableStateOf(false) }
    var lastRouletteKey by remember { mutableStateOf("") }

    LaunchedEffect(session.phase, session.roundNumber, session.lastRoundPoints, loserConsequences.enabled) {
        val key = "clover_${session.roundNumber}"
        if (loserConsequences.enabled &&
            session.phase == SoCloverPhase.ROUND_RESULT &&
            session.lastRoundPoints < 4 &&
            lastRouletteKey != key
        ) {
            lastRouletteKey = key
            showConsequenceRoulette = true
        }
    }
    BackHandler { showExitDialog = true }

    val audio = LocalPartyAudio.current
    val cloverTension = if (session.phase == SoCloverPhase.ATTEMPT_TWO) 0.55f else 0f

    PartyAudioEffect(
        mood = when (session.phase) {
            SoCloverPhase.ROUND_RESULT -> if (session.lastRoundPoints >= 4) AudioMood.VICTORY_FANFARE else AudioMood.COZY_CHILL
            SoCloverPhase.ATTEMPT_TWO -> AudioMood.TENSION_FAST
            else -> AudioMood.COZY_CHILL
        },
        tensionLevel = cloverTension
    )

    LaunchedEffect(session.phase, session.lastRoundPoints) {
        when (session.phase) {
            SoCloverPhase.ENTER_CLUES,
            SoCloverPhase.TEAM_SOLVE -> audio.playSfx(SfxKind.CARD_FLIP)
            SoCloverPhase.ATTEMPT_TWO -> audio.playSfx(SfxKind.TWIST_REVEAL)
            SoCloverPhase.ROUND_RESULT -> audio.playSfx(
                when {
                    session.lastRoundPoints >= 4 -> SfxKind.WIN_FANFARE
                    session.lastRoundPoints > 0 -> SfxKind.SCORE_UP
                    else -> SfxKind.BUZZER_BOOM
                }
            )
            else -> Unit
        }
    }

    val themeColors = PicoboomTheme.colors
    val topBg = when (session.phase) {
        SoCloverPhase.CLUE_WRITER_PASS -> PicoLime.copy(alpha = 0.28f)
        SoCloverPhase.ROUND_RESULT -> if (session.lastRoundPoints >= 4) PicoLime.copy(alpha = 0.30f) else PicoMagenta.copy(alpha = 0.34f)
        SoCloverPhase.ATTEMPT_TWO -> PicoTeal.copy(alpha = 0.35f)
        else -> PicoLime.copy(alpha = 0.25f)
    }

    AnimatedGradientBackdrop(
        topColor = topBg,
        bottomColor = themeColors.stageBg,
        mode = MainGameMode.SO_CLOVER,
        tensionLevel = cloverTension,
        celebrating = session.phase == SoCloverPhase.ROUND_RESULT && session.lastRoundPoints >= 4
    ) {
        Column(
            modifier = Modifier
                .fillMaxSize()
                .windowInsetsPadding(WindowInsets.safeDrawing)
                .padding(start = 16.dp, end = 16.dp, top = 20.dp, bottom = 26.dp)
                .widthIn(max = 620.dp)
                .align(Alignment.Center)
        ) {
            FullBleedTopBar(
                onExit = { showExitDialog = true },
                exitDescription = "Exit Game",
                exitTestTag = "clover_exit_button",
                buttonContainerColor = PicoMagenta,
                centerContent = {
                    Surface(
                        shape = RoundedCornerShape(50),
                        color = themeColors.panelBg,
                        border = BorderStroke(2.5.dp, themeColors.borderInk)
                    ) {
                        Text(
                            "ROUND ${session.roundNumber} • SCORE: ${session.totalScore}",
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
                        testTag = "clover_settings_button"
                    )
                    Spacer(Modifier.width(8.dp))
                    StickerIconButton(
                        iconKind = StickerIconKind.HELP_QUESTION,
                        contentDescription = "How to Play",
                        onClick = { showTutorial = true },
                        containerColor = PicoGold,
                        hapticsEnabled = hapticsEnabled,
                        testTag = "clover_help_button"
                    )
                }
            )

            Spacer(Modifier.height(10.dp))

            Box(modifier = Modifier.weight(1f).fillMaxWidth()) {
                when (session.phase) {
                    SoCloverPhase.CLUE_WRITER_PASS -> {
                        PrivacyPassContent(
                            mascot = MascotKind.CLOVER_BUDDY,
                            title = "CLUE WRITER",
                            player = session.activeWriter,
                            subtitle = "Hide from teammates and write 1 clue for each outer pair!",
                            buttonText = "VIEW CLOVER",
                            hapticsEnabled = hapticsEnabled,
                            onProceed = onOpenEnterClues
                        )
                    }

                    SoCloverPhase.ENTER_CLUES -> {
                        var topClue by remember(session.roundNumber) { mutableStateOf("") }
                        var rightClue by remember(session.roundNumber) { mutableStateOf("") }
                        var bottomClue by remember(session.roundNumber) { mutableStateOf("") }
                        var leftClue by remember(session.roundNumber) { mutableStateOf("") }

                        Column(
                            modifier = Modifier
                                .fillMaxSize()
                                .verticalScroll(rememberScrollState()),
                            verticalArrangement = Arrangement.spacedBy(10.dp)
                        ) {
                            Row(
                                verticalAlignment = Alignment.CenterVertically,
                                horizontalArrangement = Arrangement.spacedBy(10.dp),
                                modifier = Modifier.fillMaxWidth()
                            ) {
                                DeepGameMascot(kind = MascotKind.CLOVER_BUDDY, size = 48.dp, mood = MascotMood.WARM)
                                DoubleOutlinedStickerText(
                                    text = "YOUR 2×2 CLOVER BOARD",
                                    fontSize = 19.sp,
                                    fillColor = PicoLime,
                                    modifier = Modifier.weight(1f)
                                )
                            }
                            ModeRefereeBadge(mode = MainGameMode.SO_CLOVER)
                            CloverGridPreview(
                                cards = session.targetCards,
                                rotations = session.targetRotations
                            )

                            val pairs = listOf(
                                Triple("TOP PAIR", session.edgeWordPairForClueSide(0), topClue) to { s: String -> topClue = s },
                                Triple("RIGHT PAIR", session.edgeWordPairForClueSide(1), rightClue) to { s: String -> rightClue = s },
                                Triple("BOTTOM PAIR", session.edgeWordPairForClueSide(2), bottomClue) to { s: String -> bottomClue = s },
                                Triple("LEFT PAIR", session.edgeWordPairForClueSide(3), leftClue) to { s: String -> leftClue = s }
                            )
                            val allEdgeClues = listOf(topClue, rightClue, bottomClue, leftClue)
                            val cloverVerdicts = pairs.mapIndexed { idx, (info, _) ->
                                val (_, pairWords, value) = info
                                if (value.isBlank()) null
                                else {
                                    val others = allEdgeClues.filterIndexed { i, _ -> i != idx }.filter { it.isNotBlank() }
                                    WordClueReferee.validateClue(
                                        clue = value,
                                        secretWord = "${pairWords.first} ${pairWords.second}",
                                        existingClues = others
                                    )
                                }
                            }
                            val allCloverValid = cloverVerdicts.all { it?.allowed != false }

                            pairs.forEachIndexed { idx, (info, setter) ->
                                val (sideName, pairWords, value) = info
                                val v = cloverVerdicts.getOrNull(idx)
                                OutlinedTextField(
                                    value = value,
                                    onValueChange = setter,
                                    label = { Text("$sideName: ${pairWords.first} + ${pairWords.second}") },
                                    singleLine = true,
                                    isError = v?.allowed == false,
                                    shape = RoundedCornerShape(16.dp),
                                    colors = arcadeFieldColors(focusedBorderColor = PicoLime),
                                    modifier = Modifier.fillMaxWidth()
                                )
                                ClueRefereeAlertBanner(verdict = v)
                            }

                            ChunkyPillButton(
                                text = "PASS TO TEAM (SILENT MODE)",
                                onClick = { onSubmitClues(listOf(topClue, rightClue, bottomClue, leftClue)) },
                                enabled = topClue.isNotBlank() && rightClue.isNotBlank() && bottomClue.isNotBlank() && leftClue.isNotBlank() && allCloverValid,
                                containerColor = PicoGold,
                                contentColor = JetInk,
                                stickerIcon = StickerIconKind.CHECK_YES,
                                height = 58.dp,
                                fontSize = 15.sp,
                                hapticsEnabled = hapticsEnabled,
                                modifier = Modifier.fillMaxWidth(),
                                testTag = "clover_submit_clues"
                            )
                        }
                    }

                    SoCloverPhase.TEAM_SOLVE,
                    SoCloverPhase.ATTEMPT_TWO -> {
                        val allPlaced = session.placedSlotCardIds.all { it != null }
                        val placedIdsSet = session.placedSlotCardIds.filterNotNull().toSet()
                        val unplacedCards = session.trayCards.filter { it.id !in placedIdsSet }
                        val pillBg = if (session.phase == SoCloverPhase.ATTEMPT_TWO) PicoViolet else PicoGold

                        Column(
                            modifier = Modifier
                                .fillMaxSize()
                                .verticalScroll(rememberScrollState()),
                            verticalArrangement = Arrangement.spacedBy(10.dp),
                            horizontalAlignment = Alignment.CenterHorizontally
                        ) {
                            Row(
                                verticalAlignment = Alignment.CenterVertically,
                                horizontalArrangement = Arrangement.spacedBy(8.dp),
                                modifier = Modifier.fillMaxWidth()
                            ) {
                                DeepGameMascot(
                                    kind = MascotKind.CLOVER_BUDDY,
                                    size = 44.dp,
                                    mood = if (session.phase == SoCloverPhase.ATTEMPT_TWO) MascotMood.ALERT else MascotMood.WARM
                                )
                                Surface(
                                    shape = RoundedCornerShape(50),
                                    color = pillBg,
                                    border = BorderStroke(2.5.dp, themeColors.borderInk),
                                    modifier = Modifier.weight(1f)
                                ) {
                                    Text(
                                        text = if (session.phase == SoCloverPhase.ATTEMPT_TWO) {
                                            "ATTEMPT 2! (${session.activeWriter?.name} stays silent)"
                                        } else {
                                            "SOLVE TOGETHER! (${session.activeWriter?.name} stays silent)"
                                        },
                                        fontFamily = RubikFontFamily,
                                        fontWeight = FontWeight.Black,
                                        fontSize = 13.sp,
                                        color = picoboomForegroundOn(pillBg, themeColors.isDark),
                                        textAlign = TextAlign.Center,
                                        modifier = Modifier.padding(horizontal = 12.dp, vertical = 6.dp)
                                    )
                                }
                            }

                            ClueTagBanner(label = "TOP", clue = session.clues[0])
                            Row(
                                modifier = Modifier.fillMaxWidth(),
                                verticalAlignment = Alignment.CenterVertically,
                                horizontalArrangement = Arrangement.spacedBy(6.dp)
                            ) {
                                SideClueTag(label = "L", clue = session.clues[3], modifier = Modifier.width(62.dp))
                                Column(
                                    modifier = Modifier.weight(1f),
                                    verticalArrangement = Arrangement.spacedBy(8.dp)
                                ) {
                                    Row(horizontalArrangement = Arrangement.spacedBy(8.dp), modifier = Modifier.fillMaxWidth()) {
                                        SolveCloverSlot(
                                            slotIndex = 0,
                                            card = session.placedSlotCardIds[0]?.let { id -> session.trayCards.find { it.id == id } },
                                            rotation = session.placedSlotRotations[0],
                                            isLockedGreen = 0 in session.lockedCorrectSlots,
                                            onTapSlot = { onPlaceAtSlot(0) },
                                            onRotate = { onRotateSlot(0) },
                                            modifier = Modifier.weight(1f)
                                        )
                                        SolveCloverSlot(
                                            slotIndex = 1,
                                            card = session.placedSlotCardIds[1]?.let { id -> session.trayCards.find { it.id == id } },
                                            rotation = session.placedSlotRotations[1],
                                            isLockedGreen = 1 in session.lockedCorrectSlots,
                                            onTapSlot = { onPlaceAtSlot(1) },
                                            onRotate = { onRotateSlot(1) },
                                            modifier = Modifier.weight(1f)
                                        )
                                    }
                                    Row(horizontalArrangement = Arrangement.spacedBy(8.dp), modifier = Modifier.fillMaxWidth()) {
                                        SolveCloverSlot(
                                            slotIndex = 2,
                                            card = session.placedSlotCardIds[2]?.let { id -> session.trayCards.find { it.id == id } },
                                            rotation = session.placedSlotRotations[2],
                                            isLockedGreen = 2 in session.lockedCorrectSlots,
                                            onTapSlot = { onPlaceAtSlot(2) },
                                            onRotate = { onRotateSlot(2) },
                                            modifier = Modifier.weight(1f)
                                        )
                                        SolveCloverSlot(
                                            slotIndex = 3,
                                            card = session.placedSlotCardIds[3]?.let { id -> session.trayCards.find { it.id == id } },
                                            rotation = session.placedSlotRotations[3],
                                            isLockedGreen = 3 in session.lockedCorrectSlots,
                                            onTapSlot = { onPlaceAtSlot(3) },
                                            onRotate = { onRotateSlot(3) },
                                            modifier = Modifier.weight(1f)
                                        )
                                    }
                                }
                                SideClueTag(label = "R", clue = session.clues[1], modifier = Modifier.width(62.dp))
                            }
                            ClueTagBanner(label = "BOTTOM", clue = session.clues[2])

                            Text(
                                "Tap a Tray Card, then tap an Empty Slot (1 Decoy Leftover)",
                                fontFamily = NunitoFontFamily,
                                fontWeight = FontWeight.Bold,
                                fontSize = 12.sp,
                                color = themeColors.secondaryText
                            )
                            FlowRow(
                                horizontalArrangement = Arrangement.spacedBy(8.dp),
                                verticalArrangement = Arrangement.spacedBy(8.dp)
                            ) {
                                unplacedCards.forEach { card ->
                                    val selected = card.id == session.selectedTrayCardId
                                    CloverMiniTile(
                                        card = card,
                                        rotation = card.rotationSteps,
                                        selected = selected,
                                        onClick = { onSelectTrayCard(if (selected) null else card.id) }
                                    )
                                }
                            }

                            ChunkyPillButton(
                                text = if (allPlaced) "CHECK CLOVER" else "PLACE 4 CARDS",
                                onClick = onCheckSolution,
                                enabled = allPlaced,
                                containerColor = PicoLime,
                                contentColor = JetInk,
                                stickerIcon = StickerIconKind.CHECK_YES,
                                height = 60.dp,
                                fontSize = 17.sp,
                                hapticsEnabled = hapticsEnabled,
                                modifier = Modifier.fillMaxWidth(),
                                testTag = "clover_check_button"
                            )
                        }
                    }

                    SoCloverPhase.ROUND_RESULT -> {
                        Column(
                            modifier = Modifier
                                .fillMaxSize()
                                .verticalScroll(rememberScrollState()),
                            verticalArrangement = Arrangement.spacedBy(12.dp),
                            horizontalAlignment = Alignment.CenterHorizontally
                        ) {
                            DeepGameMascot(
                                kind = MascotKind.CLOVER_BUDDY,
                                size = 80.dp,
                                mood = if (session.lastRoundPoints >= 4) MascotMood.CELEBRATING else MascotMood.SAD
                            )
                            DoubleOutlinedStickerText(
                                text = if (session.lastRoundPoints == 0) "SO CLOSE! 0 PTS" else "+${session.lastRoundPoints} POINTS!",
                                fontSize = 30.sp,
                                fillColor = if (session.lastRoundPoints >= 4) PicoLime else PicoMagenta
                            )
                            if (session.lastRoundPoints == 0) {
                                Text(
                                    "See how the edges connected — ready for the next clover!",
                                    fontFamily = NunitoFontFamily,
                                    fontWeight = FontWeight.Bold,
                                    fontSize = 13.sp,
                                    color = themeColors.primaryText,
                                    textAlign = TextAlign.Center
                                )
                            }
                            Text(
                                "TRUE CLOVER SOLUTION:",
                                fontFamily = RubikFontFamily,
                                fontWeight = FontWeight.Black,
                                fontSize = 14.sp,
                                color = themeColors.primaryText
                            )
                            CloverGridPreview(
                                cards = session.targetCards,
                                rotations = session.targetRotations
                            )
                            Spacer(Modifier.height(6.dp))
                            Row(horizontalArrangement = Arrangement.spacedBy(10.dp), modifier = Modifier.fillMaxWidth()) {
                                ChunkyPillButton(
                                    text = "NEXT WRITER",
                                    onClick = onNextRound,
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

    if (showSettingsSheet) {
        InGameLoserSettingsSheet(
            mode = MainGameMode.SO_CLOVER,
            hapticsEnabled = hapticsEnabled,
            onDismiss = { showSettingsSheet = false }
        )
    }
    if (showConsequenceRoulette) {
        LoserConsequenceRouletteSheet(
            loserLabel = session.activeWriter?.name ?: "THE TEAM",
            mascot = MascotKind.CLOVER_BUDDY,
            doneButtonText = "DONE",
            hapticsEnabled = hapticsEnabled,
            onDone = { showConsequenceRoulette = false }
        )
    }
    if (showTutorial) {
        InGameTutorialDialog(mode = MainGameMode.SO_CLOVER, hapticsEnabled = hapticsEnabled) { showTutorial = false }
    }
    if (showExitDialog) {
        PicoboomQuitSheet(
            title = "QUIT GAME?",
            subtitle = "Your current So Clover round will end.",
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
private fun CloverGridPreview(cards: List<CloverCard>, rotations: List<Int>) {
    Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
        Row(horizontalArrangement = Arrangement.spacedBy(8.dp), modifier = Modifier.fillMaxWidth()) {
            cards.getOrNull(0)?.let {
                CloverSquareCardFace(it, rotations.getOrElse(0) { 0 }, Modifier.weight(1f))
            }
            cards.getOrNull(1)?.let {
                CloverSquareCardFace(it, rotations.getOrElse(1) { 0 }, Modifier.weight(1f))
            }
        }
        Row(horizontalArrangement = Arrangement.spacedBy(8.dp), modifier = Modifier.fillMaxWidth()) {
            cards.getOrNull(2)?.let {
                CloverSquareCardFace(it, rotations.getOrElse(2) { 0 }, Modifier.weight(1f))
            }
            cards.getOrNull(3)?.let {
                CloverSquareCardFace(it, rotations.getOrElse(3) { 0 }, Modifier.weight(1f))
            }
        }
    }
}

@Composable
private fun CloverSquareCardFace(
    card: CloverCard,
    rotationSteps: Int,
    modifier: Modifier = Modifier,
    containerColor: Color = PicoboomTheme.colors.panelBg
) {
    val themeColors = PicoboomTheme.colors
    val fgColor = picoboomForegroundOn(containerColor, themeColors.isDark)
    val rotated = card.copy(rotationSteps = rotationSteps)
    ArcadePanelCard(
        containerColor = containerColor,
        cornerRadius = 16.dp,
        lipHeight = 4.dp,
        modifier = modifier
    ) {
        Box(modifier = Modifier.fillMaxWidth().height(92.dp).padding(8.dp)) {
            Text(rotated.wordAtEdge(0), fontFamily = RubikFontFamily, fontWeight = FontWeight.Black, fontSize = 11.sp, color = fgColor, modifier = Modifier.align(Alignment.TopCenter), maxLines = 1, overflow = TextOverflow.Ellipsis)
            Text(rotated.wordAtEdge(2), fontFamily = RubikFontFamily, fontWeight = FontWeight.Black, fontSize = 11.sp, color = fgColor, modifier = Modifier.align(Alignment.BottomCenter), maxLines = 1, overflow = TextOverflow.Ellipsis)
            Text(rotated.wordAtEdge(3), fontFamily = RubikFontFamily, fontWeight = FontWeight.Black, fontSize = 11.sp, color = if (themeColors.isDark) PicoTeal else PicoCobalt, modifier = Modifier.align(Alignment.CenterStart), maxLines = 1, overflow = TextOverflow.Ellipsis)
            Text(rotated.wordAtEdge(1), fontFamily = RubikFontFamily, fontWeight = FontWeight.Black, fontSize = 11.sp, color = if (themeColors.isDark) PicoGold else PicoMagenta, modifier = Modifier.align(Alignment.CenterEnd), maxLines = 1, overflow = TextOverflow.Ellipsis)
        }
    }
}

@Composable
private fun SolveCloverSlot(
    slotIndex: Int,
    card: CloverCard?,
    rotation: Int,
    isLockedGreen: Boolean,
    onTapSlot: () -> Unit,
    onRotate: () -> Unit,
    modifier: Modifier = Modifier
) {
    val themeColors = PicoboomTheme.colors
    val slotBg = when {
        isLockedGreen -> PicoLime
        card != null -> themeColors.panelBg
        else -> if (themeColors.isDark) themeColors.panelBg else PicoTeal.copy(alpha = 0.25f)
    }
    val slotFg = when {
        isLockedGreen -> JetInk
        card != null -> themeColors.primaryText
        else -> themeColors.primaryText
    }
    ArcadePanelCard(
        onClick = onTapSlot,
        containerColor = slotBg,
        cornerRadius = 16.dp,
        lipHeight = 4.dp,
        modifier = modifier
    ) {
        Box(modifier = Modifier.fillMaxWidth().height(106.dp).padding(6.dp)) {
            if (card == null) {
                Box(modifier = Modifier.fillMaxSize(), contentAlignment = Alignment.Center) {
                    Text(
                        "SLOT ${slotIndex + 1}",
                        fontFamily = RubikFontFamily,
                        fontWeight = FontWeight.Black,
                        fontSize = 12.sp,
                        color = slotFg
                    )
                }
            } else {
                val rotated = card.copy(rotationSteps = rotation)
                Text(rotated.wordAtEdge(0), fontFamily = RubikFontFamily, fontWeight = FontWeight.Black, fontSize = 11.sp, color = slotFg, modifier = Modifier.align(Alignment.TopCenter), maxLines = 1, overflow = TextOverflow.Ellipsis)
                Text(rotated.wordAtEdge(2), fontFamily = RubikFontFamily, fontWeight = FontWeight.Black, fontSize = 11.sp, color = slotFg, modifier = Modifier.align(Alignment.BottomCenter), maxLines = 1, overflow = TextOverflow.Ellipsis)
                Text(rotated.wordAtEdge(3), fontFamily = RubikFontFamily, fontWeight = FontWeight.Black, fontSize = 11.sp, color = slotFg, modifier = Modifier.align(Alignment.CenterStart), maxLines = 1, overflow = TextOverflow.Ellipsis)
                Text(rotated.wordAtEdge(1), fontFamily = RubikFontFamily, fontWeight = FontWeight.Black, fontSize = 11.sp, color = slotFg, modifier = Modifier.align(Alignment.CenterEnd), maxLines = 1, overflow = TextOverflow.Ellipsis)
                if (!isLockedGreen) {
                    StickerIconButton(
                        iconKind = StickerIconKind.ROTATE_SPIN,
                        contentDescription = "Rotate 90°",
                        onClick = onRotate,
                        containerColor = PicoGold,
                        size = 48.dp,
                        modifier = Modifier.align(Alignment.Center)
                    )
                }
            }
        }
    }
}

@Composable
private fun CloverMiniTile(
    card: CloverCard,
    rotation: Int,
    selected: Boolean,
    onClick: () -> Unit
) {
    val themeColors = PicoboomTheme.colors
    val r = card.copy(rotationSteps = rotation)
    val fg = if (selected) JetInk else themeColors.primaryText
    val mid = if (selected) JetInk else if (themeColors.isDark) PicoTeal else PicoCobalt
    ArcadePanelCard(
        onClick = onClick,
        containerColor = if (selected) PicoGold else themeColors.panelBg,
        cornerRadius = 14.dp,
        lipHeight = 4.dp,
        modifier = Modifier.width(128.dp)
    ) {
        Column(modifier = Modifier.padding(8.dp), horizontalAlignment = Alignment.CenterHorizontally) {
            Text(r.wordAtEdge(0), fontFamily = RubikFontFamily, fontWeight = FontWeight.Black, fontSize = 11.sp, color = fg, maxLines = 1)
            Text("${r.wordAtEdge(3)} • ${r.wordAtEdge(1)}", fontFamily = NunitoFontFamily, fontWeight = FontWeight.Bold, fontSize = 11.sp, color = mid, maxLines = 1, overflow = TextOverflow.Ellipsis)
            Text(r.wordAtEdge(2), fontFamily = RubikFontFamily, fontWeight = FontWeight.Black, fontSize = 11.sp, color = fg, maxLines = 1)
        }
    }
}

@Composable
private fun ClueTagBanner(label: String, clue: String) {
    val themeColors = PicoboomTheme.colors
    Surface(
        shape = RoundedCornerShape(14.dp),
        color = PicoGold,
        border = BorderStroke(2.5.dp, themeColors.borderInk),
        modifier = Modifier.fillMaxWidth(0.78f)
    ) {
        Text(
            "$label: ${clue.uppercase()}",
            fontFamily = RubikFontFamily,
            fontWeight = FontWeight.Black,
            fontSize = 13.sp,
            color = JetInk,
            textAlign = TextAlign.Center,
            modifier = Modifier.padding(horizontal = 12.dp, vertical = 7.dp)
        )
    }
}

@Composable
private fun SideClueTag(label: String, clue: String, modifier: Modifier = Modifier) {
    val themeColors = PicoboomTheme.colors
    Surface(
        shape = RoundedCornerShape(14.dp),
        color = PicoViolet,
        border = BorderStroke(2.5.dp, themeColors.borderInk),
        modifier = modifier
    ) {
        Column(modifier = Modifier.padding(6.dp), horizontalAlignment = Alignment.CenterHorizontally) {
            Text(label, fontFamily = RubikFontFamily, fontWeight = FontWeight.Black, fontSize = 11.sp, color = PureWhite.copy(alpha = 0.92f))
            Text(clue.uppercase(), fontFamily = RubikFontFamily, fontWeight = FontWeight.Black, fontSize = 11.sp, color = PureWhite, maxLines = 2, textAlign = TextAlign.Center)
        }
    }
}
