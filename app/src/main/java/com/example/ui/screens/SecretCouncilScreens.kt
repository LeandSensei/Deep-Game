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
import androidx.compose.ui.platform.LocalView
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.audio.AudioMood
import com.example.audio.HeaderMuteButton
import com.example.referee.ModeRefereeBadge
import com.example.audio.LocalPartyAudio
import com.example.audio.PartyAudioEffect
import com.example.audio.SfxKind
import com.example.data.PartyPackDeckFull
import com.example.data.PlayerGroupWithPlayers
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
import com.example.viewmodel.CouncilPolicy
import com.example.viewmodel.CouncilRole
import com.example.viewmodel.ExecutivePower
import com.example.viewmodel.MainGameMode
import com.example.viewmodel.SecretCouncilPhase
import com.example.viewmodel.SecretCouncilRules
import com.example.viewmodel.SecretCouncilSessionState

@Composable
fun SecretCouncilSetupScreen(
    groups: List<PlayerGroupWithPlayers>,
    selectedGroupId: String?,
    packs: List<PartyPackDeckFull>,
    selectedPackId: String?,
    preferredBracketHint: String? = null,
    hapticsEnabled: Boolean,
    onBack: () -> Unit,
    onSelectGroup: (String) -> Unit,
    onAddPlayer: (groupId: String, name: String, photoUri: Uri?) -> Unit,
    onSelectPack: (String) -> Unit,
    onOpenDeckManager: () -> Unit,
    onStartGame: () -> Unit
) {
    val activeGroup = groups.find { it.group.id == selectedGroupId } ?: groups.firstOrNull()
    val activePack = packs.find { it.deck.id == selectedPackId } ?: packs.firstOrNull()
    val playerCount = activeGroup?.players?.size ?: 0
    val canStart = playerCount in 5..10
    var showAddPlayerDialog by remember { mutableStateOf(false) }

    val themeColors = PicoboomTheme.colors

    ComicSunburstBackground(primaryRed = themeColors.stageBg, mode = MainGameMode.SECRET_COUNCIL) {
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
                    testTag = "council_setup_back"
                )
                DoubleOutlinedStickerText(
                    text = "SECRET COUNCIL",
                    fontSize = 22.sp,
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
                        testTag = "council_add_player"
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
                        DeepGameMascot(kind = MascotKind.COUNCIL_OWL, size = 66.dp, mood = MascotMood.WARM)
                    }
                }
                item {
                    LazyRow(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                        items(groups, key = { it.group.id }) { gw ->
                            val selected = gw.group.id == activeGroup?.group?.id
                            Surface(
                                onClick = { onSelectGroup(gw.group.id) },
                                shape = RoundedCornerShape(50),
                                color = if (selected) PicoViolet else themeColors.panelBg,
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
                    val (bCount, sCount) = SecretCouncilRules.roleDistributionFor(playerCount.coerceIn(5, 10))
                    ArcadePanelCard(
                        containerColor = if (canStart) PicoViolet else PicoMagenta,
                        cornerRadius = 20.dp,
                        lipHeight = 4.dp,
                        modifier = Modifier.fillMaxWidth()
                    ) {
                        Column(modifier = Modifier.padding(16.dp)) {
                            Text(
                                text = if (canStart) "$playerCount Players Ready (5–10 supported)" else "Need 5–10 Players (Currently $playerCount)",
                                fontFamily = RubikFontFamily,
                                fontWeight = FontWeight.Black,
                                fontSize = 16.sp,
                                color = PureWhite
                            )
                            Spacer(Modifier.height(4.dp))
                            val blindNote = when {
                                playerCount >= 7 -> " • Blind Mastermind Active"
                                preferredBracketHint == "council_7_10_players" -> " • Add 7+ players for Blind Mastermind"
                                else -> " • Mastermind Sees Ally (5–6)"
                            }
                            Text(
                                text = if (canStart) "$bCount Builders • $sCount Saboteurs • 1 Mastermind$blindNote" else "Tap + to add players to this group.",
                                fontFamily = NunitoFontFamily,
                                fontWeight = FontWeight.Bold,
                                fontSize = 13.sp,
                                color = PureWhite.copy(alpha = 0.88f)
                            )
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
                            "COUNCIL THEME PACK",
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
                                                "${pack.totalCount} labels & policies",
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
                text = if (canStart) "DEAL SECRET ROLES" else "NEED 5–10 PLAYERS",
                onClick = onStartGame,
                enabled = canStart,
                containerColor = PicoLime,
                contentColor = JetInk,
                stickerIcon = StickerIconKind.PLAY_TRIANGLE,
                height = 62.dp,
                fontSize = 19.sp,
                hapticsEnabled = hapticsEnabled,
                modifier = Modifier.fillMaxWidth(),
                testTag = "council_start_button"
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
fun SecretCouncilPlayScreen(
    session: SecretCouncilSessionState,
    hapticsEnabled: Boolean,
    onToggleRolePeek: (Boolean) -> Unit,
    onAdvanceRolePeek: () -> Unit,
    onNominateCoChair: (String) -> Unit,
    onSubmitVote: (Boolean) -> Unit,
    onProceedFromVoteResult: () -> Unit,
    onOpenChairDiscard: () -> Unit,
    onChairDiscard: (Int) -> Unit,
    onOpenCoChairEnact: () -> Unit,
    onCoChairEnact: (Int) -> Unit,
    onProposeVeto: () -> Unit,
    onResolveVeto: (Boolean) -> Unit,
    onProceedFromEnacted: () -> Unit,
    onApplyExecutivePower: (String) -> Unit,
    onFinishExecutivePower: () -> Unit,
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
    var showConsequenceRoulette by remember { mutableStateOf(false) }
    var hasSpunGameOver by remember { mutableStateOf(false) }

    LaunchedEffect(session.phase, loserConsequences.enabled) {
        if (session.phase != SecretCouncilPhase.GAME_OVER) {
            hasSpunGameOver = false
        } else if (loserConsequences.enabled && !hasSpunGameOver) {
            hasSpunGameOver = true
            showConsequenceRoulette = true
        }
    }
    BackHandler { showExitDialog = true }

    val isFullBleedSecretScreen = session.phase == SecretCouncilPhase.ROLE_REVEAL_PASS ||
        session.phase == SecretCouncilPhase.COLLECT_VOTES ||
        session.phase == SecretCouncilPhase.CHAIR_DISCARD_PASS ||
        session.phase == SecretCouncilPhase.CO_CHAIR_ENACT_PASS ||
        (session.phase == SecretCouncilPhase.CO_CHAIR_ENACT_PICK && session.vetoProposedByCoChair)

    val audio = LocalPartyAudio.current
    val councilTension = (session.saboteurPoliciesEnacted / 5f).coerceIn(0f, 1f)

    PartyAudioEffect(
        mood = when (session.phase) {
            SecretCouncilPhase.GAME_OVER -> AudioMood.VICTORY_FANFARE
            SecretCouncilPhase.EXECUTIVE_POWER -> AudioMood.TENSION_FAST
            else -> AudioMood.MYSTERY_SUSPENSE
        },
        tensionLevel = councilTension
    )

    LaunchedEffect(session.phase, session.lastVotePassed) {
        when (session.phase) {
            SecretCouncilPhase.CHAIR_DISCARD_PICK,
            SecretCouncilPhase.CO_CHAIR_ENACT_PICK -> audio.playSfx(SfxKind.CARD_FLIP)
            SecretCouncilPhase.VOTE_RESULT -> audio.playSfx(if (session.lastVotePassed) SfxKind.SCORE_UP else SfxKind.BUZZER_BOOM)
            SecretCouncilPhase.POLICY_ENACTED,
            SecretCouncilPhase.EXECUTIVE_POWER -> audio.playSfx(SfxKind.TWIST_REVEAL)
            SecretCouncilPhase.GAME_OVER -> audio.playSfx(SfxKind.WIN_FANFARE)
            else -> Unit
        }
    }

    val themeColors = PicoboomTheme.colors
    val topBg = when (session.phase) {
        SecretCouncilPhase.ROLE_REVEAL_PASS -> {
            val cp = session.players.getOrNull(session.rolePeekIndex)
            if (!session.rolePeekRevealed || cp == null) {
                PicoViolet.copy(alpha = 0.38f)
            } else {
                when (cp.role) {
                    CouncilRole.BUILDER -> PicoCobalt.copy(alpha = 0.38f)
                    CouncilRole.SABOTEUR -> PicoMagenta.copy(alpha = 0.38f)
                    CouncilRole.MASTERMIND -> PicoGold.copy(alpha = 0.35f)
                }
            }
        }
        SecretCouncilPhase.COLLECT_VOTES -> PicoTeal.copy(alpha = 0.32f)
        SecretCouncilPhase.CHAIR_DISCARD_PASS -> PicoCobalt.copy(alpha = 0.35f)
        SecretCouncilPhase.CO_CHAIR_ENACT_PASS -> PicoGold.copy(alpha = 0.35f)
        SecretCouncilPhase.CO_CHAIR_ENACT_PICK -> if (session.vetoProposedByCoChair) PicoMagenta.copy(alpha = 0.38f) else PicoViolet.copy(alpha = 0.35f)
        SecretCouncilPhase.POLICY_ENACTED -> if (session.lastEnactedPolicy == CouncilPolicy.BUILDER) PicoCobalt.copy(alpha = 0.38f) else PicoMagenta.copy(alpha = 0.38f)
        SecretCouncilPhase.GAME_OVER -> if (session.winningSide == "BUILDERS") PicoCobalt.copy(alpha = 0.38f) else PicoMagenta.copy(alpha = 0.38f)
        else -> PicoViolet.copy(alpha = 0.35f)
    }

    AnimatedGradientBackdrop(
        topColor = topBg,
        bottomColor = themeColors.stageBg,
        mode = MainGameMode.SECRET_COUNCIL,
        tensionLevel = councilTension,
        celebrating = session.phase == SecretCouncilPhase.GAME_OVER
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
                exitTestTag = "council_exit_button",
                buttonContainerColor = PicoMagenta,
                centerContent = {
                    Surface(
                        shape = RoundedCornerShape(50),
                        color = themeColors.panelBg,
                        border = BorderStroke(2.5.dp, themeColors.borderInk)
                    ) {
                        Text(
                            "DECK: ${session.drawPile.size} • TRACKER: ${session.electionTracker}/3",
                            fontFamily = RubikFontFamily,
                            fontWeight = FontWeight.Black,
                            fontSize = 12.sp,
                            color = themeColors.primaryText,
                            modifier = Modifier.padding(horizontal = 12.dp, vertical = 6.dp)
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
                        testTag = "council_settings_button"
                    )
                    Spacer(Modifier.width(8.dp))
                    StickerIconButton(
                        iconKind = StickerIconKind.HELP_QUESTION,
                        contentDescription = "How to Play",
                        onClick = { showTutorial = true },
                        containerColor = PicoGold,
                        hapticsEnabled = hapticsEnabled,
                        testTag = "council_help_button"
                    )
                }
            )

            Spacer(Modifier.height(6.dp))
            ModeRefereeBadge(mode = MainGameMode.SECRET_COUNCIL, modifier = Modifier.align(Alignment.CenterHorizontally))

            if (!isFullBleedSecretScreen) {
                Spacer(Modifier.height(10.dp))
                CouncilTracksHeader(session = session)
            }

            Spacer(Modifier.height(10.dp))

            Box(modifier = Modifier.weight(1f).fillMaxWidth()) {
                when (session.phase) {
                    SecretCouncilPhase.ROLE_REVEAL_PASS -> {
                        val cp = session.players.getOrNull(session.rolePeekIndex)
                        if (cp != null) {
                            if (!session.rolePeekRevealed) {
                                PrivacyPassContent(
                                    mascot = MascotKind.COUNCIL_OWL,
                                    title = "SECRET ROLE PEEK",
                                    player = cp.player,
                                    subtitle = "Pass the phone privately to ${cp.player.name}.",
                                    buttonText = "PEEK MY ROLE",
                                    hapticsEnabled = hapticsEnabled,
                                    onProceed = { onToggleRolePeek(true) }
                                )
                            } else {
                                val roleLabel = when (cp.role) {
                                    CouncilRole.BUILDER -> session.themeLabels.builderTitle
                                    CouncilRole.SABOTEUR -> session.themeLabels.saboteurTitle
                                    CouncilRole.MASTERMIND -> session.themeLabels.mastermindTitle
                                }
                                val roleAccent = when (cp.role) {
                                    CouncilRole.BUILDER -> PicoCobalt
                                    CouncilRole.SABOTEUR -> PicoMagenta
                                    CouncilRole.MASTERMIND -> PicoGold
                                }
                                val teammatesText = when (cp.role) {
                                    CouncilRole.BUILDER -> "Work together to enact 5 ${session.themeLabels.builderTitle} policies."
                                    CouncilRole.SABOTEUR -> {
                                        val allies = session.players.filter { it.player.id != cp.player.id && it.role != CouncilRole.BUILDER }
                                        allies.joinToString("\n") {
                                            val tag = if (it.role == CouncilRole.MASTERMIND) session.themeLabels.mastermindTitle else session.themeLabels.saboteurTitle
                                            "• ${it.player.name} ($tag)"
                                        }
                                    }
                                    CouncilRole.MASTERMIND -> {
                                        if (session.players.size <= 6) {
                                            val sab = session.players.firstOrNull { it.role == CouncilRole.SABOTEUR }
                                            "Your ${session.themeLabels.saboteurTitle} ally: ${sab?.player?.name.orEmpty()}"
                                        } else {
                                            "With 7–10 players, your ${session.themeLabels.saboteurTitle} allies know who you are!"
                                        }
                                    }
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
                                        DeepGameMascot(kind = MascotKind.COUNCIL_OWL, size = 94.dp, mood = MascotMood.ALERT)
                                        Spacer(Modifier.height(14.dp))
                                        Text(
                                            cp.player.name,
                                            fontFamily = NunitoFontFamily,
                                            fontWeight = FontWeight.Bold,
                                            fontSize = 16.sp,
                                            color = themeColors.secondaryText
                                        )
                                        Spacer(Modifier.height(6.dp))
                                        DoubleOutlinedStickerText(
                                            text = roleLabel.uppercase(),
                                            fontSize = 32.sp,
                                            fillColor = roleAccent
                                        )
                                        Spacer(Modifier.height(14.dp))
                                        ArcadePanelCard(
                                            containerColor = themeColors.panelBg,
                                            cornerRadius = 18.dp,
                                            lipHeight = 4.dp,
                                            modifier = Modifier.fillMaxWidth()
                                        ) {
                                            Text(
                                                teammatesText,
                                                fontFamily = NunitoFontFamily,
                                                fontWeight = FontWeight.Bold,
                                                fontSize = 15.sp,
                                                color = themeColors.primaryText,
                                                textAlign = TextAlign.Center,
                                                modifier = Modifier
                                                    .fillMaxWidth()
                                                    .padding(14.dp)
                                            )
                                        }
                                    }
                                    ChunkyPillButton(
                                        text = if (session.rolePeekIndex + 1 < session.players.size) "HIDE & NEXT" else "START COUNCIL",
                                        onClick = onAdvanceRolePeek,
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
                    }

                    SecretCouncilPhase.NOMINATE_CO_CHAIR -> {
                        val chair = session.currentChair
                        val eligible = SecretCouncilRules.eligibleCoChairs(session)
                        Column(
                            modifier = Modifier
                                .fillMaxSize()
                                .verticalScroll(rememberScrollState()),
                            verticalArrangement = Arrangement.spacedBy(10.dp)
                        ) {
                            ArcadePanelCard(
                                containerColor = PicoViolet,
                                cornerRadius = 18.dp,
                                lipHeight = 4.dp,
                                modifier = Modifier.fillMaxWidth()
                            ) {
                                Row(
                                    modifier = Modifier.padding(14.dp),
                                    verticalAlignment = Alignment.CenterVertically,
                                    horizontalArrangement = Arrangement.spacedBy(12.dp)
                                ) {
                                    DeepGameMascot(kind = MascotKind.COUNCIL_OWL, size = 48.dp, mood = MascotMood.WARM)
                                    if (chair != null) {
                                        PlayerAvatar(name = chair.player.name, photoDataUrl = chair.player.photoDataUrl, size = 40.dp)
                                    }
                                    Column(modifier = Modifier.weight(1f)) {
                                        Text(
                                            "${session.themeLabels.chairTitle.uppercase()}: ${chair?.player?.name.orEmpty()}",
                                            fontFamily = RubikFontFamily,
                                            fontWeight = FontWeight.Black,
                                            fontSize = 17.sp,
                                            color = PureWhite
                                        )
                                        Text(
                                            "Tap an eligible member to nominate as ${session.themeLabels.coChairTitle}",
                                            fontFamily = NunitoFontFamily,
                                            fontWeight = FontWeight.Bold,
                                            fontSize = 12.sp,
                                            color = PureWhite.copy(alpha = 0.85f)
                                        )
                                    }
                                }
                            }

                            eligible.forEach { candidate ->
                                ArcadePanelCard(
                                    onClick = { onNominateCoChair(candidate.player.id) },
                                    containerColor = themeColors.panelBg,
                                    cornerRadius = 18.dp,
                                    lipHeight = 4.dp,
                                    hapticsEnabled = hapticsEnabled,
                                    modifier = Modifier.fillMaxWidth()
                                ) {
                                    Row(
                                        modifier = Modifier
                                            .fillMaxWidth()
                                            .padding(horizontal = 16.dp, vertical = 12.dp),
                                        verticalAlignment = Alignment.CenterVertically,
                                        horizontalArrangement = Arrangement.SpaceBetween
                                    ) {
                                        Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(10.dp)) {
                                            PlayerAvatar(name = candidate.player.name, photoDataUrl = candidate.player.photoDataUrl, size = 38.dp)
                                            Text(candidate.player.name, fontFamily = RubikFontFamily, fontWeight = FontWeight.Black, fontSize = 16.sp, color = themeColors.primaryText)
                                        }
                                        Text("NOMINATE ➔", fontFamily = RubikFontFamily, fontWeight = FontWeight.Black, fontSize = 13.sp, color = if (themeColors.isDark) PicoTeal else PicoCobalt)
                                    }
                                }
                            }
                        }
                    }

                    SecretCouncilPhase.COLLECT_VOTES -> {
                        val voter = session.currentVoter
                        val chair = session.currentChair
                        val coChair = session.nominatedCoChair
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
                                DeepGameMascot(kind = MascotKind.COUNCIL_OWL, size = 84.dp, mood = MascotMood.NEUTRAL)
                                Spacer(Modifier.height(10.dp))
                                Surface(
                                    shape = RoundedCornerShape(50),
                                    color = PicoGold,
                                    border = BorderStroke(2.5.dp, themeColors.borderInk)
                                ) {
                                    Text(
                                        "${chair?.player?.name.orEmpty()} + ${coChair?.player?.name.orEmpty()}",
                                        fontFamily = RubikFontFamily,
                                        fontWeight = FontWeight.Black,
                                        fontSize = 15.sp,
                                        color = JetInk,
                                        textAlign = TextAlign.Center,
                                        modifier = Modifier.padding(horizontal = 16.dp, vertical = 7.dp)
                                    )
                                }
                                Spacer(Modifier.height(16.dp))
                                if (voter != null) {
                                    PlayerAvatar(name = voter.player.name, photoDataUrl = voter.player.photoDataUrl, size = 72.dp)
                                    Spacer(Modifier.height(10.dp))
                                    DoubleOutlinedStickerText(
                                        text = voter.player.name.uppercase(),
                                        fontSize = 28.sp,
                                        fillColor = PicoViolet
                                    )
                                }
                                Spacer(Modifier.height(8.dp))
                                Text(
                                    "Vote secretly on this Council ticket:",
                                    fontFamily = NunitoFontFamily,
                                    fontWeight = FontWeight.Bold,
                                    fontSize = 15.sp,
                                    color = themeColors.primaryText
                                )
                            }
                            Row(horizontalArrangement = Arrangement.spacedBy(12.dp), modifier = Modifier.fillMaxWidth()) {
                                ChunkyPillButton(
                                    text = "YES",
                                    onClick = { onSubmitVote(true) },
                                    containerColor = PicoLime,
                                    contentColor = JetInk,
                                    height = 62.dp,
                                    fontSize = 20.sp,
                                    hapticsEnabled = hapticsEnabled,
                                    modifier = Modifier.weight(1f),
                                    testTag = "council_vote_yes"
                                )
                                ChunkyPillButton(
                                    text = "NO",
                                    onClick = { onSubmitVote(false) },
                                    containerColor = PicoMagenta,
                                    contentColor = PureWhite,
                                    height = 62.dp,
                                    fontSize = 20.sp,
                                    hapticsEnabled = hapticsEnabled,
                                    modifier = Modifier.weight(1f),
                                    testTag = "council_vote_no"
                                )
                            }
                        }
                    }

                    SecretCouncilPhase.VOTE_RESULT -> {
                        val yesCount = session.votesByPlayerId.values.count { it }
                        val noCount = session.votesByPlayerId.size - yesCount
                        val headerBg = if (session.lastVotePassed) PicoLime else PicoMagenta
                        Column(
                            modifier = Modifier
                                .fillMaxSize()
                                .verticalScroll(rememberScrollState()),
                            verticalArrangement = Arrangement.spacedBy(10.dp),
                            horizontalAlignment = Alignment.CenterHorizontally
                        ) {
                            ArcadePanelCard(
                                containerColor = headerBg,
                                cornerRadius = 22.dp,
                                lipHeight = 5.dp,
                                modifier = Modifier.fillMaxWidth()
                            ) {
                                Column(
                                    modifier = Modifier
                                        .fillMaxWidth()
                                        .padding(16.dp),
                                    horizontalAlignment = Alignment.CenterHorizontally
                                ) {
                                    DoubleOutlinedStickerText(
                                        text = if (session.lastVotePassed) "VOTE PASSED!" else "VOTE FAILED",
                                        fontSize = 26.sp,
                                        fillColor = PicoGold
                                    )
                                    Text("$yesCount YES  •  $noCount NO", fontFamily = RubikFontFamily, fontWeight = FontWeight.Black, fontSize = 16.sp, color = picoboomForegroundOn(headerBg, themeColors.isDark))
                                }
                            }

                            session.activePlayers.forEach { cp ->
                                val v = session.votesByPlayerId[cp.player.id] == true
                                ArcadePanelCard(
                                    containerColor = themeColors.panelBg,
                                    cornerRadius = 14.dp,
                                    lipHeight = 3.dp,
                                    modifier = Modifier.fillMaxWidth()
                                ) {
                                    Row(
                                        modifier = Modifier
                                            .fillMaxWidth()
                                            .padding(horizontal = 14.dp, vertical = 10.dp),
                                        horizontalArrangement = Arrangement.SpaceBetween,
                                        verticalAlignment = Alignment.CenterVertically
                                    ) {
                                        Text(cp.player.name, fontFamily = RubikFontFamily, fontWeight = FontWeight.Black, fontSize = 15.sp, color = themeColors.primaryText)
                                        Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                                            StickerIcon(
                                                kind = if (v) StickerIconKind.CHECK_YES else StickerIconKind.CLOSE_CROSS,
                                                size = 18.dp
                                            )
                                            Text(
                                                if (v) "YES" else "NO",
                                                fontFamily = RubikFontFamily,
                                                fontWeight = FontWeight.Black,
                                                fontSize = 15.sp,
                                                color = if (v) (if (themeColors.isDark) PicoLime else PicoCobalt) else (if (themeColors.isDark) PicoGold else PicoMagenta)
                                            )
                                        }
                                    }
                                }
                            }

                            Spacer(Modifier.height(6.dp))
                            ChunkyPillButton(
                                text = "CONTINUE",
                                onClick = onProceedFromVoteResult,
                                containerColor = PicoLime,
                                contentColor = JetInk,
                                height = 60.dp,
                                fontSize = 18.sp,
                                hapticsEnabled = hapticsEnabled,
                                modifier = Modifier.fillMaxWidth()
                            )
                        }
                    }

                    SecretCouncilPhase.CHAIR_DISCARD_PASS -> {
                        val chair = session.currentChair
                        PrivacyPassContent(
                            mascot = MascotKind.COUNCIL_OWL,
                            title = "${session.themeLabels.chairTitle.uppercase()} DRAW",
                            player = chair?.player,
                            subtitle = "Pass privately to ${chair?.player?.name.orEmpty()} to draw 3 policies & discard 1.",
                            buttonText = "DRAW 3 CARDS",
                            hapticsEnabled = hapticsEnabled,
                            onProceed = onOpenChairDiscard
                        )
                    }

                    SecretCouncilPhase.CHAIR_DISCARD_PICK -> {
                        Column(
                            modifier = Modifier.fillMaxSize(),
                            verticalArrangement = Arrangement.Center,
                            horizontalAlignment = Alignment.CenterHorizontally
                        ) {
                            DeepGameMascot(kind = MascotKind.COUNCIL_OWL, size = 56.dp, mood = MascotMood.ALERT)
                            Spacer(Modifier.height(8.dp))
                            DoubleOutlinedStickerText(
                                text = "TAP 1 POLICY TO DISCARD",
                                fontSize = 20.sp,
                                fillColor = PicoGold
                            )
                            Text("The other 2 go to ${session.nominatedCoChair?.player?.name.orEmpty()}", fontFamily = NunitoFontFamily, fontWeight = FontWeight.Bold, fontSize = 13.sp, color = themeColors.primaryText)
                            Spacer(Modifier.height(18.dp))
                            Row(horizontalArrangement = Arrangement.spacedBy(10.dp), modifier = Modifier.fillMaxWidth()) {
                                session.hand3.forEachIndexed { idx, policy ->
                                    PolicyCardTile(
                                        policy = policy,
                                        builderLabel = session.themeLabels.builderTitle,
                                        saboteurLabel = session.themeLabels.saboteurTitle,
                                        onClick = { onChairDiscard(idx) },
                                        modifier = Modifier.weight(1f)
                                    )
                                }
                            }
                        }
                    }

                    SecretCouncilPhase.CO_CHAIR_ENACT_PASS -> {
                        val coChair = session.nominatedCoChair
                        PrivacyPassContent(
                            mascot = MascotKind.COUNCIL_OWL,
                            title = "${session.themeLabels.coChairTitle.uppercase()} ENACT",
                            player = coChair?.player,
                            subtitle = "Pass privately to ${coChair?.player?.name.orEmpty()} to enact 1 of 2 policies.",
                            buttonText = "VIEW POLICIES",
                            hapticsEnabled = hapticsEnabled,
                            onProceed = onOpenCoChairEnact
                        )
                    }

                    SecretCouncilPhase.CO_CHAIR_ENACT_PICK -> {
                        if (session.vetoProposedByCoChair) {
                            PrivacyPassContent(
                                mascot = MascotKind.COUNCIL_OWL,
                                title = "VETO REQUESTED!",
                                player = session.currentChair?.player,
                                subtitle = "${session.nominatedCoChair?.player?.name.orEmpty()} asks to VETO both cards! Does ${session.currentChair?.player?.name.orEmpty()} agree?",
                                buttonText = "APPROVE VETO",
                                hapticsEnabled = hapticsEnabled,
                                onProceed = { onResolveVeto(true) },
                                secondaryButtonText = "DENY VETO",
                                onSecondaryClick = { onResolveVeto(false) }
                            )
                        } else {
                            Column(
                                modifier = Modifier.fillMaxSize(),
                                verticalArrangement = Arrangement.Center,
                                horizontalAlignment = Alignment.CenterHorizontally
                            ) {
                                DeepGameMascot(kind = MascotKind.COUNCIL_OWL, size = 56.dp, mood = MascotMood.ALERT)
                                Spacer(Modifier.height(8.dp))
                                DoubleOutlinedStickerText(
                                    text = "TAP 1 POLICY TO ENACT",
                                    fontSize = 20.sp,
                                    fillColor = PicoGold
                                )
                                Spacer(Modifier.height(18.dp))
                                Row(horizontalArrangement = Arrangement.spacedBy(14.dp), modifier = Modifier.fillMaxWidth()) {
                                    session.hand2.forEachIndexed { idx, policy ->
                                        PolicyCardTile(
                                            policy = policy,
                                            builderLabel = session.themeLabels.builderTitle,
                                            saboteurLabel = session.themeLabels.saboteurTitle,
                                            onClick = { onCoChairEnact(idx) },
                                            modifier = Modifier.weight(1f)
                                        )
                                    }
                                }
                                if (session.vetoUnlocked) {
                                    Spacer(Modifier.height(20.dp))
                                    ChunkyPillButton(
                                        text = "PROPOSE VETO",
                                        onClick = onProposeVeto,
                                        containerColor = PicoGold,
                                        contentColor = JetInk,
                                        height = 54.dp,
                                        fontSize = 16.sp,
                                        hapticsEnabled = hapticsEnabled,
                                        modifier = Modifier.fillMaxWidth(0.7f)
                                    )
                                }
                            }
                        }
                    }

                    SecretCouncilPhase.POLICY_ENACTED -> {
                        val isBuilder = session.lastEnactedPolicy == CouncilPolicy.BUILDER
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
                                DeepGameMascot(
                                    kind = MascotKind.COUNCIL_OWL,
                                    size = 94.dp,
                                    mood = if (isBuilder) MascotMood.CELEBRATING else MascotMood.ALERT
                                )
                                Spacer(Modifier.height(14.dp))
                                DoubleOutlinedStickerText(
                                    text = if (isBuilder) "${session.themeLabels.builderTitle.uppercase()} POLICY!" else "${session.themeLabels.saboteurTitle.uppercase()} POLICY!",
                                    fontSize = 28.sp,
                                    fillColor = if (isBuilder) PicoCobalt else PicoMagenta
                                )
                                Spacer(Modifier.height(14.dp))
                                ArcadePanelCard(
                                    containerColor = themeColors.panelBg,
                                    cornerRadius = 18.dp,
                                    lipHeight = 4.dp,
                                    modifier = Modifier.fillMaxWidth()
                                ) {
                                    Text(
                                        "\"${session.lastEnactedHeadline}\"",
                                        fontFamily = RubikFontFamily,
                                        fontWeight = FontWeight.Black,
                                        fontSize = 18.sp,
                                        color = themeColors.primaryText,
                                        textAlign = TextAlign.Center,
                                        modifier = Modifier
                                            .fillMaxWidth()
                                            .padding(horizontal = 16.dp, vertical = 14.dp)
                                    )
                                }
                            }
                            ChunkyPillButton(
                                text = if (session.activePower != ExecutivePower.NONE) "USE POWER" else "NEXT CHAIR",
                                onClick = onProceedFromEnacted,
                                containerColor = PicoLime,
                                contentColor = JetInk,
                                height = 62.dp,
                                fontSize = 18.sp,
                                hapticsEnabled = hapticsEnabled,
                                modifier = Modifier.fillMaxWidth()
                            )
                        }
                    }

                    SecretCouncilPhase.EXECUTIVE_POWER -> {
                        val chair = session.currentChair
                        Column(
                            modifier = Modifier
                                .fillMaxSize()
                                .verticalScroll(rememberScrollState()),
                            verticalArrangement = Arrangement.spacedBy(10.dp),
                            horizontalAlignment = Alignment.CenterHorizontally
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
                                    horizontalArrangement = Arrangement.spacedBy(10.dp)
                                ) {
                                    DeepGameMascot(kind = MascotKind.COUNCIL_OWL, size = 48.dp, mood = MascotMood.ALERT)
                                    Column(
                                        modifier = Modifier.weight(1f),
                                        horizontalAlignment = Alignment.CenterHorizontally
                                    ) {
                                        Text(
                                            "${chair?.player?.name.orEmpty()} — EXECUTIVE POWER",
                                            fontFamily = RubikFontFamily,
                                            fontWeight = FontWeight.Black,
                                            fontSize = 15.sp,
                                            color = JetInk,
                                            textAlign = TextAlign.Center
                                        )
                                        val desc = when (session.activePower) {
                                            ExecutivePower.POLICY_PEEK -> "Top 3 Policy Cards in Deck (Chair Eyes Only)"
                                            ExecutivePower.INVESTIGATE_LOYALTY -> "Inspect 1 Member's Loyalty Card"
                                            ExecutivePower.SPECIAL_ELECTION -> "Pick the Next Chair Manually"
                                            ExecutivePower.REMOVE_FROM_COUNCIL -> "Remove 1 Member from the Council"
                                            ExecutivePower.NONE -> ""
                                        }
                                        Text(desc, fontFamily = NunitoFontFamily, fontWeight = FontWeight.Bold, fontSize = 13.sp, color = JetInk.copy(alpha = 0.85f), textAlign = TextAlign.Center)
                                    }
                                }
                            }

                            if (session.activePower == ExecutivePower.POLICY_PEEK) {
                                Row(horizontalArrangement = Arrangement.spacedBy(8.dp), modifier = Modifier.fillMaxWidth()) {
                                    session.drawPile.take(3).forEach { pol ->
                                        PolicyCardTile(
                                            policy = pol,
                                            builderLabel = session.themeLabels.builderTitle,
                                            saboteurLabel = session.themeLabels.saboteurTitle,
                                            onClick = {},
                                            modifier = Modifier.weight(1f)
                                        )
                                    }
                                }
                                ChunkyPillButton(
                                    text = "DONE PEEKING",
                                    onClick = onFinishExecutivePower,
                                    containerColor = PicoLime,
                                    contentColor = JetInk,
                                    height = 58.dp,
                                    fontSize = 17.sp,
                                    hapticsEnabled = hapticsEnabled,
                                    modifier = Modifier.fillMaxWidth()
                                )
                            } else if (session.powerResultText.isNotBlank()) {
                                ArcadePanelCard(
                                    containerColor = themeColors.panelBg,
                                    cornerRadius = 18.dp,
                                    lipHeight = 4.dp,
                                    modifier = Modifier.fillMaxWidth()
                                ) {
                                    Text(
                                        session.powerResultText,
                                        fontFamily = RubikFontFamily,
                                        fontWeight = FontWeight.Black,
                                        fontSize = 20.sp,
                                        color = themeColors.primaryText,
                                        textAlign = TextAlign.Center,
                                        modifier = Modifier
                                            .fillMaxWidth()
                                            .padding(20.dp)
                                    )
                                }
                                ChunkyPillButton(
                                    text = "CONTINUE",
                                    onClick = onFinishExecutivePower,
                                    containerColor = PicoLime,
                                    contentColor = JetInk,
                                    height = 58.dp,
                                    fontSize = 17.sp,
                                    hapticsEnabled = hapticsEnabled,
                                    modifier = Modifier.fillMaxWidth()
                                )
                            } else {
                                val targets = session.activePlayers.filter {
                                    it.player.id != chair?.player?.id &&
                                        (session.activePower != ExecutivePower.INVESTIGATE_LOYALTY || !it.investigated)
                                }
                                targets.forEach { target ->
                                    ArcadePanelCard(
                                        onClick = { onApplyExecutivePower(target.player.id) },
                                        containerColor = themeColors.panelBg,
                                        cornerRadius = 16.dp,
                                        lipHeight = 4.dp,
                                        hapticsEnabled = hapticsEnabled,
                                        modifier = Modifier.fillMaxWidth()
                                    ) {
                                        Row(
                                            modifier = Modifier
                                                .fillMaxWidth()
                                                .padding(horizontal = 16.dp, vertical = 12.dp),
                                            verticalAlignment = Alignment.CenterVertically,
                                            horizontalArrangement = Arrangement.SpaceBetween
                                        ) {
                                            Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(10.dp)) {
                                                PlayerAvatar(name = target.player.name, photoDataUrl = target.player.photoDataUrl, size = 34.dp)
                                                Text(target.player.name, fontFamily = RubikFontFamily, fontWeight = FontWeight.Black, fontSize = 16.sp, color = themeColors.primaryText)
                                            }
                                            Text("SELECT", fontFamily = RubikFontFamily, fontWeight = FontWeight.Black, fontSize = 13.sp, color = if (themeColors.isDark) PicoTeal else PicoCobalt)
                                        }
                                    }
                                }
                            }
                        }
                    }

                    SecretCouncilPhase.GAME_OVER -> {
                        Column(
                            modifier = Modifier
                                .fillMaxSize()
                                .verticalScroll(rememberScrollState()),
                            verticalArrangement = Arrangement.spacedBy(10.dp),
                            horizontalAlignment = Alignment.CenterHorizontally
                        ) {
                            DeepGameMascot(
                                kind = MascotKind.COUNCIL_OWL,
                                size = 76.dp,
                                mood = MascotMood.CELEBRATING
                            )
                            val title = if (session.winningSide == "BUILDERS") {
                                "${session.themeLabels.builderTitle.uppercase()}S WIN!"
                            } else {
                                "${session.themeLabels.saboteurTitle.uppercase()}S WIN!"
                            }
                            DoubleOutlinedStickerText(
                                text = title,
                                fontSize = 28.sp,
                                fillColor = if (session.winningSide == "BUILDERS") PicoCobalt else PicoMagenta
                            )
                            Text(session.winReason, fontFamily = NunitoFontFamily, fontWeight = FontWeight.Bold, fontSize = 15.sp, color = themeColors.primaryText, textAlign = TextAlign.Center)

                            session.players.forEach { cp ->
                                val roleName = when (cp.role) {
                                    CouncilRole.BUILDER -> session.themeLabels.builderTitle
                                    CouncilRole.SABOTEUR -> session.themeLabels.saboteurTitle
                                    CouncilRole.MASTERMIND -> session.themeLabels.mastermindTitle
                                }
                                ArcadePanelCard(
                                    containerColor = if (cp.role == CouncilRole.BUILDER) PicoCobalt else PicoMagenta,
                                    cornerRadius = 14.dp,
                                    lipHeight = 3.dp,
                                    modifier = Modifier.fillMaxWidth()
                                ) {
                                    Row(
                                        modifier = Modifier
                                            .fillMaxWidth()
                                            .padding(horizontal = 14.dp, vertical = 10.dp),
                                        horizontalArrangement = Arrangement.SpaceBetween,
                                        verticalAlignment = Alignment.CenterVertically
                                    ) {
                                        Text(cp.player.name, fontFamily = RubikFontFamily, fontWeight = FontWeight.Black, fontSize = 15.sp, color = PureWhite)
                                        Text(
                                            roleName.uppercase(),
                                            fontFamily = RubikFontFamily,
                                            fontWeight = FontWeight.Black,
                                            fontSize = 14.sp,
                                            color = PureWhite
                                        )
                                    }
                                }
                            }

                            Spacer(Modifier.height(6.dp))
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

    if (showSettingsSheet) {
        InGameLoserSettingsSheet(
            mode = MainGameMode.SECRET_COUNCIL,
            hapticsEnabled = hapticsEnabled,
            onDismiss = { showSettingsSheet = false }
        )
    }
    if (showConsequenceRoulette) {
        val loserLabel = if (session.winningSide == "BUILDERS") "SABOTEURS & MASTERMIND" else "BUILDERS"
        LoserConsequenceRouletteSheet(
            loserLabel = loserLabel,
            mascot = MascotKind.COUNCIL_OWL,
            doneButtonText = "DONE",
            hapticsEnabled = hapticsEnabled,
            onDone = { showConsequenceRoulette = false }
        )
    }
    if (showTutorial) {
        InGameTutorialDialog(mode = MainGameMode.SECRET_COUNCIL, hapticsEnabled = hapticsEnabled) { showTutorial = false }
    }
    if (showExitDialog) {
        PicoboomQuitSheet(
            title = "QUIT GAME?",
            subtitle = "The active Secret Council session will be discarded.",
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
private fun CouncilTracksHeader(session: SecretCouncilSessionState) {
    val themeColors = PicoboomTheme.colors
    ArcadePanelCard(
        containerColor = themeColors.panelBg,
        cornerRadius = 18.dp,
        lipHeight = 4.dp,
        modifier = Modifier.fillMaxWidth()
    ) {
        Column(modifier = Modifier.padding(12.dp), verticalArrangement = Arrangement.spacedBy(8.dp)) {
            Row(modifier = Modifier.fillMaxWidth(), verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.SpaceBetween) {
                Text(session.themeLabels.builderTitle.uppercase(), fontFamily = RubikFontFamily, fontWeight = FontWeight.Black, fontSize = 11.sp, color = if (themeColors.isDark) PicoTeal else PicoCobalt)
                Row(horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                    (1..5).forEach { slot ->
                        val filled = slot <= session.builderPoliciesEnacted
                        Surface(
                            shape = RoundedCornerShape(8.dp),
                            color = if (filled) PicoCobalt else themeColors.panelBg,
                            border = BorderStroke(2.dp, themeColors.borderInk),
                            modifier = Modifier.size(30.dp, 22.dp)
                        ) {
                            Box(contentAlignment = Alignment.Center) {
                                Text(
                                    if (filled) "★" else "$slot",
                                    fontFamily = RubikFontFamily,
                                    fontWeight = FontWeight.Black,
                                    fontSize = 11.sp,
                                    color = if (filled) PureWhite else themeColors.primaryText
                                )
                            }
                        }
                    }
                }
            }
            Row(modifier = Modifier.fillMaxWidth(), verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.SpaceBetween) {
                Text(session.themeLabels.saboteurTitle.uppercase(), fontFamily = RubikFontFamily, fontWeight = FontWeight.Black, fontSize = 11.sp, color = if (themeColors.isDark) PicoGold else PicoMagenta)
                Row(horizontalArrangement = Arrangement.spacedBy(5.dp)) {
                    (1..6).forEach { slot ->
                        val filled = slot <= session.saboteurPoliciesEnacted
                        Surface(
                            shape = RoundedCornerShape(8.dp),
                            color = if (filled) PicoMagenta else themeColors.panelBg,
                            border = BorderStroke(2.dp, themeColors.borderInk),
                            modifier = Modifier.size(26.dp, 22.dp)
                        ) {
                            Box(contentAlignment = Alignment.Center) {
                                Text(
                                    if (filled) "!" else if (slot >= 3) "⚡" else "$slot",
                                    fontFamily = RubikFontFamily,
                                    fontWeight = FontWeight.Black,
                                    fontSize = 11.sp,
                                    color = if (filled) PureWhite else themeColors.primaryText
                                )
                            }
                        }
                    }
                }
            }
            Text(
                text = "Win: 5 ${session.themeLabels.builderTitle}s or 6 ${session.themeLabels.saboteurTitle}s  •  ⚡ = Power",
                fontFamily = NunitoFontFamily,
                fontWeight = FontWeight.Bold,
                fontSize = 11.sp,
                color = themeColors.secondaryText
            )
        }
    }
}

@Composable
private fun PolicyCardTile(
    policy: CouncilPolicy,
    builderLabel: String,
    saboteurLabel: String,
    onClick: () -> Unit,
    modifier: Modifier = Modifier
) {
    val isBuilder = policy == CouncilPolicy.BUILDER
    ArcadePanelCard(
        onClick = onClick,
        containerColor = if (isBuilder) PicoCobalt else PicoMagenta,
        cornerRadius = 20.dp,
        lipHeight = 5.dp,
        modifier = modifier
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .height(148.dp)
                .padding(10.dp),
            verticalArrangement = Arrangement.Center,
            horizontalAlignment = Alignment.CenterHorizontally
        ) {
            Text(if (isBuilder) "🏛️" else "⚡", fontSize = 30.sp)
            Spacer(Modifier.height(8.dp))
            Text(
                text = (if (isBuilder) builderLabel else saboteurLabel).uppercase(),
                fontFamily = RubikFontFamily,
                fontWeight = FontWeight.Black,
                fontSize = 13.sp,
                color = PureWhite,
                textAlign = TextAlign.Center
            )
        }
    }
}
