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
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateListOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalView
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.audio.AudioMood
import com.example.audio.HeaderMuteButton
import com.example.audio.LocalPartyAudio
import com.example.audio.PartyAudioEffect
import com.example.audio.SfxKind
import com.example.data.PartyPackDeckFull
import com.example.data.PlayerEntity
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
import com.example.ui.components.DragAndDropTeamAssigner
import com.example.ui.components.FullBleedTopBar
import androidx.compose.runtime.LaunchedEffect
import com.example.ui.components.InGameLoserSettingsSheet
import com.example.ui.components.InGameTutorialDialog
import com.example.ui.components.LocalLoserConsequences
import com.example.ui.components.LoserConsequenceRouletteSheet
import com.example.ui.components.MascotKind
import com.example.ui.components.MascotMood
import com.example.ui.components.PicoboomActionModal
import com.example.ui.components.PicoboomLookAwayDrawer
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
import com.example.viewmodel.DecryptoPhase
import com.example.viewmodel.DecryptoSessionState
import com.example.viewmodel.DecryptoTeam
import com.example.viewmodel.DecryptoTeamState
import com.example.viewmodel.MainGameMode

@Composable
fun DecryptoSetupScreen(
    groups: List<PlayerGroupWithPlayers>,
    selectedGroupId: String?,
    packs: List<PartyPackDeckFull>,
    selectedPackId: String?,
    hapticsEnabled: Boolean,
    onBack: () -> Unit,
    onSelectGroup: (String) -> Unit,
    onAddPlayer: (groupId: String, name: String, photoUri: Uri?) -> Unit,
    onSelectPack: (String) -> Unit,
    onOpenDeckManager: () -> Unit,
    onStartGame: (whitePlayers: List<PlayerEntity>, blackPlayers: List<PlayerEntity>) -> Unit
) {
    val activeGroup = groups.find { it.group.id == selectedGroupId } ?: groups.firstOrNull()
    val activePack = packs.find { it.deck.id == selectedPackId } ?: packs.firstOrNull()
    val players = activeGroup?.players.orEmpty()

    var teamMap by remember(activeGroup?.group?.id, players.size) {
        mutableStateOf(
            players.mapIndexed { idx, p ->
                p.id to if (idx % 2 == 0) DecryptoTeam.WHITE else DecryptoTeam.BLACK
            }.toMap()
        )
    }
    var showAddPlayerDialog by remember { mutableStateOf(false) }

    val whitePlayers = players.filter { teamMap[it.id] != DecryptoTeam.BLACK }
    val blackPlayers = players.filter { teamMap[it.id] == DecryptoTeam.BLACK }
    val canStart = whitePlayers.size >= 2 && blackPlayers.size >= 2

    val themeColors = PicoboomTheme.colors

    ComicSunburstBackground(primaryRed = themeColors.stageBg, mode = MainGameMode.DECRYPTO) {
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
                    testTag = "decrypto_setup_back"
                )
                DoubleOutlinedStickerText(
                    text = "DECRYPTO",
                    fontSize = 26.sp,
                    fillColor = PicoViolet
                )
                Row(horizontalArrangement = Arrangement.spacedBy(8.dp), verticalAlignment = Alignment.CenterVertically) {
                    HeaderMuteButton(sizeDp = 42)
                    StickerIconButton(
                        iconKind = StickerIconKind.ADD_PLUS,
                        contentDescription = "Add Player",
                        onClick = { showAddPlayerDialog = true },
                        containerColor = PicoLime,
                        hapticsEnabled = hapticsEnabled,
                        testTag = "decrypto_add_player"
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
                        DeepGameMascot(kind = MascotKind.CIPHER_BOT, size = 66.dp, mood = MascotMood.WARM)
                    }
                }
                item {
                    LazyRow(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                        items(groups, key = { it.group.id }) { gw ->
                            val selected = gw.group.id == activeGroup?.group?.id
                            Surface(
                                onClick = { onSelectGroup(gw.group.id) },
                                shape = RoundedCornerShape(50),
                                color = if (selected) PicoCobalt else themeColors.panelBg,
                                border = BorderStroke(3.dp, themeColors.borderInk),
                                modifier = Modifier.heightIn(min = 48.dp)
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
                    DragAndDropTeamAssigner(
                        players = players,
                        isTeamB = { player -> teamMap[player.id] == DecryptoTeam.BLACK },
                        onAssignToTeamB = { playerId, toBlack ->
                            teamMap = teamMap + (playerId to if (toBlack) DecryptoTeam.BLACK else DecryptoTeam.WHITE)
                        },
                        teamALabel = "TEAM WHITE",
                        teamBLabel = "TEAM BLACK",
                        teamAColor = PicoCobalt,
                        teamBColor = PicoViolet,
                        hapticsEnabled = hapticsEnabled
                    )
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
                                            Text(pack.deck.name, fontFamily = RubikFontFamily, fontWeight = FontWeight.Black, fontSize = 16.sp, color = fgColor)
                                            Text(
                                                "${pack.totalCount} keywords",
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
                text = if (canStart) "START DECRYPTO" else "NEED 2 PER TEAM",
                onClick = { onStartGame(whitePlayers, blackPlayers) },
                enabled = canStart,
                containerColor = PicoLime,
                contentColor = JetInk,
                stickerIcon = StickerIconKind.PLAY_TRIANGLE,
                height = 62.dp,
                fontSize = 19.sp,
                hapticsEnabled = hapticsEnabled,
                modifier = Modifier.fillMaxWidth(),
                testTag = "decrypto_start_button"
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
fun DecryptoPlayScreen(
    session: DecryptoSessionState,
    hapticsEnabled: Boolean,
    onStartFirstEncryptor: () -> Unit,
    onOpenEncryptorWrite: () -> Unit,
    onSubmitClues: (List<String>) -> Unit,
    onOpenInterceptGuess: () -> Unit,
    onSubmitInterceptGuess: (List<Int>) -> Unit,
    onOpenDecryptGuess: () -> Unit,
    onSubmitDecryptGuess: (List<Int>) -> Unit,
    onAdvanceNextTurn: () -> Unit,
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
    var consequenceShown by remember(session.roundNumber) { mutableStateOf(false) }
    var peekTeam by remember { mutableStateOf<DecryptoTeam?>(null) }
    var showLogModal by remember { mutableStateOf(false) }
    val loserConsequences = LocalLoserConsequences.current
    BackHandler { showExitDialog = true }

    LaunchedEffect(session.phase, loserConsequences.enabled) {
        if (session.phase == DecryptoPhase.GAME_OVER && loserConsequences.enabled && !consequenceShown) {
            consequenceShown = true
            showConsequenceRoulette = true
        }
    }

    val isPrivacyPass = session.phase == DecryptoPhase.ENCRYPTOR_PRIVACY ||
        session.phase == DecryptoPhase.OPPONENT_INTERCEPT_PRIVACY ||
        session.phase == DecryptoPhase.TEAM_DECRYPT_PRIVACY

    val audio = LocalPartyAudio.current
    val decryptoTension = (
        (session.whiteTeam.interceptionTokens +
            session.blackTeam.interceptionTokens +
            session.whiteTeam.miscommunicationTokens +
            session.blackTeam.miscommunicationTokens) / 4f
        ).coerceIn(0f, 1f)

    PartyAudioEffect(
        mood = if (session.phase == DecryptoPhase.GAME_OVER) AudioMood.VICTORY_FANFARE else AudioMood.MYSTERY_SUSPENSE,
        tensionLevel = decryptoTension
    )

    LaunchedEffect(session.phase) {
        when (session.phase) {
            DecryptoPhase.ENCRYPTOR_WRITE_CLUES,
            DecryptoPhase.OPPONENT_INTERCEPT_GUESS,
            DecryptoPhase.TEAM_DECRYPT_GUESS -> audio.playSfx(SfxKind.CARD_FLIP)
            DecryptoPhase.ROUND_REVEAL -> audio.playSfx(SfxKind.TWIST_REVEAL)
            DecryptoPhase.GAME_OVER -> audio.playSfx(SfxKind.WIN_FANFARE)
            else -> Unit
        }
    }

    LaunchedEffect(peekTeam) {
        if (peekTeam != null) audio.playSfx(SfxKind.CARD_FLIP)
    }

    val themeColors = PicoboomTheme.colors
    val topBg = when {
        session.phase == DecryptoPhase.ENCRYPTOR_PRIVACY -> PicoGold.copy(alpha = 0.35f)
        session.phase == DecryptoPhase.OPPONENT_INTERCEPT_PRIVACY -> PicoMagenta.copy(alpha = 0.38f)
        session.phase == DecryptoPhase.TEAM_DECRYPT_PRIVACY -> PicoCobalt.copy(alpha = 0.38f)
        session.phase == DecryptoPhase.GAME_OVER -> PicoLime.copy(alpha = 0.28f)
        session.activeTurnTeam == DecryptoTeam.WHITE -> PicoCobalt.copy(alpha = 0.38f)
        else -> PicoViolet.copy(alpha = 0.38f)
    }

    AnimatedGradientBackdrop(
        topColor = topBg,
        bottomColor = themeColors.stageBg,
        mode = MainGameMode.DECRYPTO,
        tensionLevel = decryptoTension,
        celebrating = session.phase == DecryptoPhase.GAME_OVER
    ) {
        Column(
            modifier = Modifier
                .fillMaxSize()
                .windowInsetsPadding(WindowInsets.safeDrawing)
                .padding(start = 18.dp, end = 18.dp, top = 20.dp, bottom = 26.dp)
                .widthIn(max = 600.dp)
                .align(Alignment.Center)
        ) {
            FullBleedTopBar(
                onExit = { showExitDialog = true },
                exitDescription = "Exit Game",
                exitTestTag = "decrypto_exit_button",
                buttonContainerColor = PicoMagenta,
                centerContent = {
                    Surface(
                        shape = RoundedCornerShape(50),
                        color = themeColors.panelBg,
                        border = BorderStroke(2.5.dp, themeColors.borderInk)
                    ) {
                        Text(
                            "ROUND ${session.roundNumber} • ${session.activeTurnTeam.label.uppercase()}",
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
                        iconKind = StickerIconKind.HELP_QUESTION,
                        contentDescription = "How to Play",
                        onClick = { showTutorial = true },
                        containerColor = PicoGold,
                        hapticsEnabled = hapticsEnabled,
                        testTag = "decrypto_help_button"
                    )
                    StickerIconButton(
                        iconKind = StickerIconKind.SETTINGS_GEAR,
                        contentDescription = "Game Settings",
                        onClick = { showInGameSettings = true },
                        containerColor = PicoCobalt,
                        hapticsEnabled = hapticsEnabled,
                        testTag = "decrypto_settings_button"
                    )
                }
            )

            if (!isPrivacyPass) {
                Spacer(Modifier.height(10.dp))
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    TeamTokenBar(session.whiteTeam, Modifier.weight(1f))
                    TeamTokenBar(session.blackTeam, Modifier.weight(1f))
                }
            }

            Spacer(Modifier.height(10.dp))

            Box(modifier = Modifier.weight(1f).fillMaxWidth()) {
                when (session.phase) {
                    DecryptoPhase.TEAM_PRIVACY_PEEK -> {
                        Column(
                            modifier = Modifier
                                .fillMaxSize()
                                .verticalScroll(rememberScrollState()),
                            verticalArrangement = Arrangement.Center,
                            horizontalAlignment = Alignment.CenterHorizontally
                        ) {
                            DeepGameMascot(kind = MascotKind.CIPHER_BOT, size = 76.dp, mood = MascotMood.ALERT)
                            Spacer(Modifier.height(12.dp))
                            DoubleOutlinedStickerText(
                                text = "TEAM SCREENS",
                                fontSize = 28.sp,
                                fillColor = PicoViolet
                            )
                            Spacer(Modifier.height(6.dp))
                            Text(
                                "Each team peeks privately at their 4 Secret Keywords.",
                                fontFamily = NunitoFontFamily,
                                fontWeight = FontWeight.Bold,
                                fontSize = 14.sp,
                                color = themeColors.primaryText,
                                textAlign = TextAlign.Center
                            )
                            Spacer(Modifier.height(18.dp))
                            ChunkyPillButton(
                                text = "PEEK TEAM WHITE WORDS",
                                onClick = { peekTeam = DecryptoTeam.WHITE },
                                containerColor = themeColors.panelBg,
                                contentColor = themeColors.primaryText,
                                stickerIcon = StickerIconKind.EYE_PEEK,
                                height = 56.dp,
                                fontSize = 15.sp,
                                hapticsEnabled = hapticsEnabled,
                                modifier = Modifier.fillMaxWidth()
                            )
                            Spacer(Modifier.height(10.dp))
                            ChunkyPillButton(
                                text = "PEEK TEAM BLACK WORDS",
                                onClick = { peekTeam = DecryptoTeam.BLACK },
                                containerColor = PicoViolet,
                                contentColor = PureWhite,
                                stickerIcon = StickerIconKind.EYE_PEEK,
                                height = 56.dp,
                                fontSize = 15.sp,
                                hapticsEnabled = hapticsEnabled,
                                modifier = Modifier.fillMaxWidth()
                            )
                            Spacer(Modifier.height(22.dp))
                            ChunkyPillButton(
                                text = "BEGIN ROUND 1",
                                onClick = onStartFirstEncryptor,
                                containerColor = PicoLime,
                                contentColor = JetInk,
                                stickerIcon = StickerIconKind.PLAY_TRIANGLE,
                                height = 60.dp,
                                fontSize = 18.sp,
                                hapticsEnabled = hapticsEnabled,
                                modifier = Modifier.fillMaxWidth(),
                                testTag = "decrypto_begin_round_1"
                            )
                        }
                    }

                    DecryptoPhase.ENCRYPTOR_PRIVACY -> {
                        val enc = session.activeTeamState.currentEncryptor
                        PrivacyPassContent(
                            mascot = MascotKind.CIPHER_BOT,
                            title = "ENCRYPTOR TURN",
                            player = enc,
                            subtitle = "${session.activeTurnTeam.label} — hide screen from everyone!",
                            buttonText = "REVEAL CODE",
                            hapticsEnabled = hapticsEnabled,
                            onProceed = onOpenEncryptorWrite
                        )
                    }

                    DecryptoPhase.ENCRYPTOR_WRITE_CLUES -> {
                        val activeTeam = session.activeTeamState
                        var c1 by remember(session.roundNumber, session.activeTurnTeam) { mutableStateOf("") }
                        var c2 by remember(session.roundNumber, session.activeTurnTeam) { mutableStateOf("") }
                        var c3 by remember(session.roundNumber, session.activeTurnTeam) { mutableStateOf("") }

                        Column(
                            modifier = Modifier
                                .fillMaxSize()
                                .verticalScroll(rememberScrollState()),
                            verticalArrangement = Arrangement.spacedBy(10.dp)
                        ) {
                            ArcadePanelCard(
                                containerColor = PicoGold,
                                cornerRadius = 20.dp,
                                lipHeight = 4.dp,
                                modifier = Modifier.fillMaxWidth()
                            ) {
                                Row(
                                    modifier = Modifier
                                        .fillMaxWidth()
                                        .padding(14.dp),
                                    verticalAlignment = Alignment.CenterVertically,
                                    horizontalArrangement = Arrangement.spacedBy(12.dp)
                                ) {
                                    DeepGameMascot(kind = MascotKind.CIPHER_BOT, size = 50.dp, mood = MascotMood.WARM)
                                    Column(
                                        modifier = Modifier.weight(1f),
                                        horizontalAlignment = Alignment.CenterHorizontally
                                    ) {
                                        Text("SECRET CODE", fontFamily = RubikFontFamily, fontWeight = FontWeight.Black, fontSize = 12.sp, color = JetInk)
                                        Text(
                                            session.currentCode.joinToString("  -  "),
                                            fontFamily = RubikFontFamily,
                                            fontWeight = FontWeight.Black,
                                            fontSize = 30.sp,
                                            color = JetInk
                                        )
                                    }
                                }
                            }

                            ModeRefereeBadge(mode = MainGameMode.DECRYPTO)
                            KeywordsStrip(keywords = activeTeam.keywords, highlightedDigits = session.currentCode)

                            val clueInputs = listOf(c1, c2, c3)
                            val verdicts = remember(c1, c2, c3, activeTeam.keywords, session.currentCode) {
                                clueInputs.mapIndexed { idx, clue ->
                                    if (clue.isBlank()) null
                                    else {
                                        val digit = session.currentCode[idx]
                                        val secret = activeTeam.keywords.getOrElse(digit - 1) { "" }
                                        val others = clueInputs.filterIndexed { i, _ -> i != idx }.filter { it.isNotBlank() }
                                        WordClueReferee.validateClue(clue, secret, others)
                                    }
                                }
                            }
                            val allCluesAllowed = verdicts.all { it?.allowed != false }

                            listOf(
                                Triple(0, c1) { s: String -> c1 = s },
                                Triple(1, c2) { s: String -> c2 = s },
                                Triple(2, c3) { s: String -> c3 = s }
                            ).forEach { (idx, value, setter) ->
                                val digit = session.currentCode[idx]
                                val word = activeTeam.keywords.getOrElse(digit - 1) { "" }
                                val v = verdicts.getOrNull(idx)
                                OutlinedTextField(
                                    value = value,
                                    onValueChange = setter,
                                    label = { Text("Clue ${idx + 1} for #$digit ($word)") },
                                    singleLine = true,
                                    isError = v?.allowed == false,
                                    shape = RoundedCornerShape(16.dp),
                                    colors = arcadeFieldColors(focusedBorderColor = PicoViolet),
                                    modifier = Modifier.fillMaxWidth()
                                )
                                ClueRefereeAlertBanner(verdict = v)
                            }

                            ArcadeCornerNavTab(
                                text = "VIEW CLUE LOG",
                                iconKind = StickerIconKind.DECK_CARDS,
                                containerColor = PicoCobalt,
                                onClick = { showLogModal = true },
                                hapticsEnabled = hapticsEnabled,
                                modifier = Modifier.align(Alignment.End)
                            )

                            ChunkyPillButton(
                                text = "LOCK IN 3 CLUES",
                                onClick = { onSubmitClues(listOf(c1, c2, c3)) },
                                enabled = c1.isNotBlank() && c2.isNotBlank() && c3.isNotBlank() && allCluesAllowed,
                                containerColor = PicoLime,
                                contentColor = JetInk,
                                stickerIcon = StickerIconKind.CHECK_YES,
                                height = 58.dp,
                                fontSize = 18.sp,
                                hapticsEnabled = hapticsEnabled,
                                modifier = Modifier.fillMaxWidth(),
                                testTag = "decrypto_submit_clues"
                            )
                        }
                    }

                    DecryptoPhase.OPPONENT_INTERCEPT_PRIVACY -> {
                        val opp = session.opposingTeamState
                        PrivacyPassContent(
                            mascot = MascotKind.CIPHER_BOT,
                            title = "INTERCEPT CHANCE!",
                            player = opp.players.firstOrNull(),
                            subtitle = "Pass to ${opp.team.label} to crack ${session.activeTurnTeam.label}'s code!",
                            buttonText = "INTERCEPT CODE",
                            hapticsEnabled = hapticsEnabled,
                            onProceed = onOpenInterceptGuess
                        )
                    }

                    DecryptoPhase.OPPONENT_INTERCEPT_GUESS -> {
                        CodePickerPanel(
                            heading = "${session.opposingTeamState.team.label}: INTERCEPT",
                            clues = session.currentClues,
                            keywords = null,
                            clueColumns = session.activeTeamState.clueColumns,
                            onShowTeamWords = null,
                            onSubmitCode = onSubmitInterceptGuess,
                            buttonLabel = "SUBMIT INTERCEPT",
                            hapticsEnabled = hapticsEnabled
                        )
                    }

                    DecryptoPhase.TEAM_DECRYPT_PRIVACY -> {
                        PrivacyPassContent(
                            mascot = MascotKind.CIPHER_BOT,
                            title = "DECRYPT TIME!",
                            player = session.activeTeamState.players.firstOrNull {
                                it.id != session.activeTeamState.currentEncryptor?.id
                            } ?: session.activeTeamState.players.firstOrNull(),
                            subtitle = "Pass to ${session.activeTurnTeam.label} teammates (keep rivals away!).",
                            buttonText = "DECRYPT CODE",
                            hapticsEnabled = hapticsEnabled,
                            onProceed = onOpenDecryptGuess
                        )
                    }

                    DecryptoPhase.TEAM_DECRYPT_GUESS -> {
                        CodePickerPanel(
                            heading = "${session.activeTurnTeam.label}: DECRYPT",
                            clues = session.currentClues,
                            keywords = session.activeTeamState.keywords,
                            clueColumns = session.activeTeamState.clueColumns,
                            onShowTeamWords = { peekTeam = session.activeTurnTeam },
                            onSubmitCode = onSubmitDecryptGuess,
                            buttonLabel = "CONFIRM DECRYPT",
                            hapticsEnabled = hapticsEnabled
                        )
                    }

                    DecryptoPhase.ROUND_REVEAL,
                    DecryptoPhase.GAME_OVER -> {
                        Column(
                            modifier = Modifier
                                .fillMaxSize()
                                .verticalScroll(rememberScrollState()),
                            verticalArrangement = Arrangement.spacedBy(12.dp),
                            horizontalAlignment = Alignment.CenterHorizontally
                        ) {
                            DeepGameMascot(
                                kind = MascotKind.CIPHER_BOT,
                                size = 72.dp,
                                mood = if (session.phase == DecryptoPhase.GAME_OVER || session.didDecryptSucceed) {
                                    MascotMood.CELEBRATING
                                } else {
                                    MascotMood.SAD
                                }
                            )
                            ArcadePanelCard(
                                containerColor = PicoGold,
                                cornerRadius = 22.dp,
                                lipHeight = 5.dp,
                                modifier = Modifier.fillMaxWidth()
                            ) {
                                Column(
                                    modifier = Modifier
                                        .fillMaxWidth()
                                        .padding(18.dp),
                                    horizontalAlignment = Alignment.CenterHorizontally
                                ) {
                                    if (session.phase == DecryptoPhase.GAME_OVER && session.winningTeam != null) {
                                        DoubleOutlinedStickerText(
                                            text = "${session.winningTeam.label.uppercase()} WINS!",
                                            fontSize = 26.sp,
                                            fillColor = PicoLime
                                        )
                                        Spacer(Modifier.height(6.dp))
                                        Text(session.winReason, fontFamily = NunitoFontFamily, fontWeight = FontWeight.Bold, fontSize = 14.sp, color = JetInk, textAlign = TextAlign.Center)
                                    } else {
                                        Text("TRUE CODE", fontFamily = NunitoFontFamily, fontWeight = FontWeight.Bold, fontSize = 12.sp, color = JetInk.copy(alpha = 0.78f))
                                        Text(
                                            session.currentCode.joinToString(" - "),
                                            fontFamily = RubikFontFamily,
                                            fontWeight = FontWeight.Black,
                                            fontSize = 30.sp,
                                            color = JetInk
                                        )
                                        Spacer(Modifier.height(8.dp))
                                        Text(
                                            if (session.didDecryptSucceed) "Team decrypted accurately!" else "MISCOMMUNICATION! (+1 Miss token)",
                                            fontFamily = RubikFontFamily,
                                            fontWeight = FontWeight.Black,
                                            fontSize = 15.sp,
                                            color = JetInk
                                        )
                                        session.didInterceptSucceed?.let { hit ->
                                            Spacer(Modifier.height(4.dp))
                                            Text(
                                                if (hit) "INTERCEPTED by ${session.opposingTeamState.team.label}! (+1)" else "Rival intercept missed.",
                                                fontFamily = RubikFontFamily,
                                                fontWeight = FontWeight.Bold,
                                                fontSize = 14.sp,
                                                color = JetInk
                                            )
                                        }
                                    }
                                }
                            }

                            SharedClueColumnsCard(
                                title = "${session.activeTurnTeam.label} Clue Log (1–4)",
                                columns = session.activeTeamState.clueColumns
                            )

                            if (session.phase == DecryptoPhase.GAME_OVER) {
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
                                ChunkyPillButton(
                                    text = "NEXT TURN",
                                    onClick = onAdvanceNextTurn,
                                    containerColor = PicoLime,
                                    contentColor = JetInk,
                                    height = 60.dp,
                                    fontSize = 18.sp,
                                    hapticsEnabled = hapticsEnabled,
                                    modifier = Modifier.fillMaxWidth(),
                                    testTag = "decrypto_next_turn"
                                )
                            }
                        }
                    }
                }
            }
        }
    }

    peekTeam?.let { team ->
        val state = if (team == DecryptoTeam.WHITE) session.whiteTeam else session.blackTeam
        val cardBg = if (team == DecryptoTeam.WHITE) PicoCobalt else PicoViolet
        PicoboomActionModal(
            title = "${team.label} KEYWORDS",
            subtitle = "Keep these 4 secret keywords hidden from the rival team.",
            headerColor = cardBg,
            iconKind = StickerIconKind.EYE_PEEK,
            primaryLabel = "Hide Keywords",
            onPrimaryClick = { peekTeam = null },
            dismissLabel = null,
            onDismiss = { peekTeam = null },
            hapticsEnabled = hapticsEnabled,
            bodyContent = {
                state.keywords.forEachIndexed { idx, w ->
                    Surface(
                        shape = RoundedCornerShape(14.dp),
                        color = cardBg,
                        modifier = Modifier.fillMaxWidth()
                    ) {
                        Text(
                            "${idx + 1}.  ${w.uppercase()}",
                            fontFamily = RubikFontFamily,
                            fontWeight = FontWeight.Black,
                            fontSize = 16.sp,
                            color = PureWhite,
                            modifier = Modifier.padding(12.dp)
                        )
                    }
                }
            }
        )
    }

    if (showLogModal) {
        PicoboomActionModal(
            title = "CLUE LOG",
            subtitle = "History of clues given for ${session.activeTurnTeam.label}.",
            headerColor = PicoCobalt,
            iconKind = StickerIconKind.DECK_CARDS,
            primaryLabel = "Close",
            onPrimaryClick = { showLogModal = false },
            dismissLabel = null,
            onDismiss = { showLogModal = false },
            hapticsEnabled = hapticsEnabled,
            bodyContent = {
                SharedClueColumnsCard(
                    title = session.activeTurnTeam.label,
                    columns = session.activeTeamState.clueColumns
                )
            }
        )
    }

    if (showInGameSettings) {
        InGameLoserSettingsSheet(
            mode = MainGameMode.DECRYPTO,
            hapticsEnabled = hapticsEnabled,
            onDismiss = { showInGameSettings = false }
        )
    }
    if (showConsequenceRoulette) {
        val loserTeam = if (session.winningTeam == DecryptoTeam.WHITE) "BLACK TEAM" else "WHITE TEAM"
        LoserConsequenceRouletteSheet(
            loserLabel = loserTeam,
            mascot = MascotKind.CIPHER_BOT,
            doneButtonText = "DONE",
            hapticsEnabled = hapticsEnabled,
            onDone = { showConsequenceRoulette = false }
        )
    }

    if (showTutorial) {
        InGameTutorialDialog(mode = MainGameMode.DECRYPTO, hapticsEnabled = hapticsEnabled) { showTutorial = false }
    }
    if (showExitDialog) {
        PicoboomQuitSheet(
            title = "QUIT GAME?",
            subtitle = "Current Decrypto team match progress will be cleared.",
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
private fun TeamTokenBar(teamState: DecryptoTeamState, modifier: Modifier = Modifier) {
    val themeColors = PicoboomTheme.colors
    val isWhite = teamState.team == DecryptoTeam.WHITE
    val barBg = if (isWhite) themeColors.panelBg else PicoViolet
    val titleFg = if (isWhite) themeColors.primaryText else PureWhite
    val intFg = if (isWhite) (if (themeColors.isDark) PicoTeal else PicoCobalt) else PicoGold
    val missFg = if (isWhite) (if (themeColors.isDark) PicoGold else PicoMagenta) else PureWhite
    ArcadePanelCard(
        containerColor = barBg,
        cornerRadius = 16.dp,
        lipHeight = 4.dp,
        modifier = modifier
    ) {
        Column(modifier = Modifier.padding(horizontal = 12.dp, vertical = 8.dp)) {
            Text(
                teamState.team.label.uppercase(),
                fontFamily = RubikFontFamily,
                fontWeight = FontWeight.Black,
                fontSize = 12.sp,
                color = titleFg
            )
            Row(horizontalArrangement = Arrangement.spacedBy(10.dp), verticalAlignment = Alignment.CenterVertically) {
                Text(
                    "Int ${teamState.interceptionTokens}/2",
                    fontFamily = RubikFontFamily,
                    fontWeight = FontWeight.Black,
                    fontSize = 12.sp,
                    color = intFg
                )
                Text(
                    "Miss ${teamState.miscommunicationTokens}/2",
                    fontFamily = RubikFontFamily,
                    fontWeight = FontWeight.Black,
                    fontSize = 12.sp,
                    color = missFg
                )
            }
        }
    }
}

@Composable
private fun KeywordsStrip(keywords: List<String>, highlightedDigits: List<Int> = emptyList()) {
    val themeColors = PicoboomTheme.colors
    Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(6.dp)) {
        keywords.forEachIndexed { idx, w ->
            val digit = idx + 1
            val highlighted = digit in highlightedDigits
            Surface(
                shape = RoundedCornerShape(14.dp),
                color = if (highlighted) PicoGold else themeColors.panelBg,
                border = BorderStroke(2.5.dp, themeColors.borderInk),
                modifier = Modifier.weight(1f)
            ) {
                Column(
                    modifier = Modifier.padding(vertical = 8.dp, horizontal = 4.dp),
                    horizontalAlignment = Alignment.CenterHorizontally
                ) {
                    Text(
                        "#$digit",
                        fontFamily = RubikFontFamily,
                        fontWeight = FontWeight.Black,
                        fontSize = 11.sp,
                        color = if (highlighted) JetInk else if (themeColors.isDark) PicoTeal else PicoCobalt
                    )
                    Text(
                        w,
                        fontFamily = RubikFontFamily,
                        fontWeight = FontWeight.Black,
                        fontSize = 12.sp,
                        color = if (highlighted) JetInk else themeColors.primaryText,
                        maxLines = 1
                    )
                }
            }
        }
    }
}

@Composable
private fun CodePickerPanel(
    heading: String,
    clues: List<String>,
    keywords: List<String>?,
    clueColumns: List<List<com.example.viewmodel.DecryptoClueLogEntry>>,
    onShowTeamWords: (() -> Unit)?,
    onSubmitCode: (List<Int>) -> Unit,
    buttonLabel: String,
    hapticsEnabled: Boolean
) {
    val themeColors = PicoboomTheme.colors
    val selectedDigits = remember(heading, clues) { mutableStateListOf<Int>() }

    Column(
        modifier = Modifier
            .fillMaxSize()
            .verticalScroll(rememberScrollState()),
        verticalArrangement = Arrangement.spacedBy(10.dp)
    ) {
        DoubleOutlinedStickerText(
            text = heading,
            fontSize = 20.sp,
            fillColor = PicoViolet
        )
        if (keywords != null) {
            KeywordsStrip(keywords = keywords)
        }

        Text(
            text = if (selectedDigits.isEmpty()) "Tap digits 1–4 below in order" else "Tap a slot or digit to undo",
            fontFamily = NunitoFontFamily,
            fontWeight = FontWeight.Bold,
            fontSize = 12.sp,
            color = themeColors.secondaryText
        )

        clues.forEachIndexed { idx, clue ->
            val assigned = selectedDigits.getOrNull(idx)
            ArcadePanelCard(
                containerColor = PicoCobalt,
                cornerRadius = 16.dp,
                lipHeight = 4.dp,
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
                        Text("CLUE ${idx + 1}", fontFamily = NunitoFontFamily, fontWeight = FontWeight.Bold, fontSize = 11.sp, color = PureWhite.copy(alpha = 0.85f))
                        Text("\"$clue\"", fontFamily = RubikFontFamily, fontWeight = FontWeight.Black, fontSize = 18.sp, color = PureWhite)
                    }
                    Surface(
                        onClick = { if (assigned != null) selectedDigits.remove(assigned) },
                        enabled = assigned != null,
                        shape = RoundedCornerShape(12.dp),
                        color = if (assigned != null) PicoGold else themeColors.panelBg,
                        border = BorderStroke(2.5.dp, themeColors.borderInk),
                        modifier = Modifier.size(48.dp)
                    ) {
                        Box(contentAlignment = Alignment.Center) {
                            Text(
                                assigned?.toString() ?: "?",
                                fontFamily = RubikFontFamily,
                                fontWeight = FontWeight.Black,
                                fontSize = 20.sp,
                                color = if (assigned != null) JetInk else themeColors.secondaryText
                            )
                        }
                    }
                }
            }
        }

        Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(8.dp)) {
            (1..4).forEach { digit ->
                val alreadyPicked = digit in selectedDigits
                val digitFg = if (alreadyPicked) JetInk else themeColors.primaryText
                ArcadePanelCard(
                    onClick = {
                        if (alreadyPicked) {
                            selectedDigits.remove(digit)
                        } else if (selectedDigits.size < 3) {
                            selectedDigits.add(digit)
                        }
                    },
                    containerColor = if (alreadyPicked) PicoGold else themeColors.panelBg,
                    cornerRadius = 16.dp,
                    lipHeight = 4.dp,
                    hapticsEnabled = hapticsEnabled,
                    modifier = Modifier.weight(1f)
                ) {
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .height(52.dp),
                        horizontalArrangement = Arrangement.Center,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Text("$digit", fontFamily = RubikFontFamily, fontWeight = FontWeight.Black, fontSize = 22.sp, color = digitFg)
                        if (alreadyPicked) {
                            Spacer(Modifier.width(4.dp))
                            StickerIcon(kind = StickerIconKind.CHECK_YES, contentDescription = "Selected", size = 18.dp)
                        }
                    }
                }
            }
        }

        SharedClueColumnsCard(title = "Known Clue Columns (1–4)", columns = clueColumns)

        if (onShowTeamWords != null) {
            ArcadeCornerNavTab(
                text = "PEEK TEAM WORDS",
                iconKind = StickerIconKind.EYE_PEEK,
                containerColor = PicoGold,
                onClick = onShowTeamWords,
                hapticsEnabled = hapticsEnabled
            )
        }

        ChunkyPillButton(
            text = buttonLabel,
            onClick = { onSubmitCode(selectedDigits.toList()) },
            enabled = selectedDigits.size == 3,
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

@Composable
private fun SharedClueColumnsCard(
    title: String,
    columns: List<List<com.example.viewmodel.DecryptoClueLogEntry>>
) {
    val themeColors = PicoboomTheme.colors
    ArcadePanelCard(
        containerColor = themeColors.panelBg,
        cornerRadius = 18.dp,
        lipHeight = 4.dp,
        modifier = Modifier.fillMaxWidth()
    ) {
        Column(modifier = Modifier.padding(12.dp)) {
            Text(title, fontFamily = RubikFontFamily, fontWeight = FontWeight.Black, fontSize = 12.sp, color = if (themeColors.isDark) PicoTeal else PicoCobalt)
            Spacer(Modifier.height(6.dp))
            Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                (0..3).forEach { col ->
                    Column(modifier = Modifier.weight(1f)) {
                        Text("#${col + 1}", fontFamily = RubikFontFamily, fontWeight = FontWeight.Black, fontSize = 12.sp, color = themeColors.primaryText)
                        val entries = columns.getOrElse(col) { emptyList() }
                        if (entries.isEmpty()) {
                            Text("—", fontFamily = NunitoFontFamily, fontSize = 12.sp, color = themeColors.secondaryText)
                        } else {
                            entries.forEach { e ->
                                Text("R${e.roundNumber}: ${e.clueText}", fontFamily = NunitoFontFamily, fontWeight = FontWeight.Bold, fontSize = 11.sp, color = themeColors.primaryText)
                            }
                        }
                    }
                }
            }
        }
    }
}

@Composable
internal fun PrivacyPassContent(
    mascot: MascotKind,
    title: String,
    player: PlayerEntity?,
    subtitle: String,
    buttonText: String,
    hapticsEnabled: Boolean,
    onProceed: () -> Unit,
    mascotMood: MascotMood = MascotMood.COVERING_EYES,
    secondaryButtonText: String? = null,
    onSecondaryClick: (() -> Unit)? = null
) {
    val headline = if (title.contains("PASS", ignoreCase = true) || player != null) {
        "PASS PHONE!"
    } else {
        "LOOK AWAY!"
    }
    val shortLine = when {
        player != null -> "Only ${player.name} peeks"
        subtitle.length <= 28 -> subtitle
        else -> "Keep screen hidden"
    }
    val shortCta = when {
        buttonText.length <= 14 -> buttonText
        buttonText.contains("REVEAL", ignoreCase = true) -> "REVEAL"
        buttonText.contains("DRAW", ignoreCase = true) -> "DRAW"
        buttonText.contains("GUESS", ignoreCase = true) -> "GUESS"
        else -> "PEEK"
    }
    Box(
        modifier = Modifier.fillMaxSize(),
        contentAlignment = Alignment.BottomCenter
    ) {
        PicoboomLookAwayDrawer(
            mascot = mascot,
            headline = headline,
            badgeText = "",
            playerName = player?.name,
            playerPhoto = player?.photoDataUrl.orEmpty(),
            subtitle = shortLine,
            primaryButtonText = shortCta,
            onPrimaryClick = onProceed,
            accentColor = PicoViolet,
            primaryButtonColor = PicoLime,
            primaryStickerIcon = StickerIconKind.EYE_PEEK,
            secondaryButtonText = secondaryButtonText,
            onSecondaryClick = onSecondaryClick,
            hapticsEnabled = hapticsEnabled,
            testTag = "privacy_pass_proceed"
        )
    }
}
