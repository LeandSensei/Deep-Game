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
import androidx.compose.runtime.LaunchedEffect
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
import com.example.ui.components.ArcadeRockerSwitch
import com.example.ui.components.ChunkyPillButton
import com.example.ui.components.ComicSunburstBackground
import com.example.ui.components.DeepGameMascot
import com.example.ui.components.DoubleOutlinedStickerText
import com.example.ui.components.FullBleedTopBar
import com.example.ui.components.InGameLoserSettingsSheet
import com.example.ui.components.InGameTutorialDialog
import com.example.ui.components.MascotKind
import com.example.ui.components.MascotMood
import com.example.ui.components.PicoboomLookAwayDrawer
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
import com.example.viewmodel.MainGameMode
import com.example.viewmodel.MostLikelyPhase
import com.example.viewmodel.MostLikelyToSessionState

@Composable
fun MostLikelySetupScreen(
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
    onStartGame: (roundLimit: Int, consequencesEnabled: Boolean) -> Unit
) {
    val themeColors = PicoboomTheme.colors
    val activeGroup = groups.find { it.group.id == selectedGroupId } ?: groups.firstOrNull()
    val activePack = packs.find { it.deck.id == selectedPackId } ?: packs.firstOrNull()
    val canStart = (activeGroup?.players?.size ?: 0) >= 2
    var roundLimit by remember { mutableIntStateOf(8) }
    var consequencesEnabled by remember { mutableStateOf(true) }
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
                    testTag = "most_likely_setup_back"
                )
                DoubleOutlinedStickerText(
                    text = "MOST LIKELY TO",
                    fontSize = 21.sp,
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
                        testTag = "most_likely_add_player"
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
                        DeepGameMascot(kind = MascotKind.SPOTLIGHT_BUD, mood = MascotMood.WARM, size = 76.dp)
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
                                color = if (selected) PicoViolet else themeColors.panelBg,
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
                        Text("QUESTION PACK", fontFamily = RubikFontFamily, fontWeight = FontWeight.Black, fontSize = 13.sp, color = themeColors.primaryText)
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
                                containerColor = if (selected) PicoViolet else themeColors.panelBg,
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
                    Text("ROUNDS", fontFamily = RubikFontFamily, fontWeight = FontWeight.Black, fontSize = 13.sp, color = themeColors.primaryText)
                    Spacer(Modifier.height(6.dp))
                    Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                        listOf(5, 8, 12).forEach { r ->
                            val selected = roundLimit == r
                            Surface(
                                onClick = { roundLimit = r },
                                shape = RoundedCornerShape(50),
                                color = if (selected) PicoGold else themeColors.panelBg,
                                border = BorderStroke(3.dp, themeColors.borderInk),
                                modifier = Modifier.weight(1f).height(48.dp)
                            ) {
                                Box(contentAlignment = Alignment.Center) {
                                    Text("$r ROUNDS", fontFamily = RubikFontFamily, fontWeight = FontWeight.Black, color = if (selected) JetInk else themeColors.primaryText)
                                }
                            }
                        }
                    }
                }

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
                                Text("Spotlight Mini-Dares", fontFamily = RubikFontFamily, fontWeight = FontWeight.Black, fontSize = 15.sp, color = PureWhite)
                                Text("Winner can draw a wholesome mini-challenge", fontFamily = NunitoFontFamily, fontWeight = FontWeight.Bold, fontSize = 12.sp, color = PureWhite.copy(alpha = 0.85f))
                            }
                            ArcadeRockerSwitch(
                                checked = consequencesEnabled,
                                onCheckedChange = { consequencesEnabled = it },
                                hapticsEnabled = hapticsEnabled
                            )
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
                text = if (canStart) "START VOTING" else "NEED 2+ PLAYERS",
                onClick = { onStartGame(roundLimit, consequencesEnabled) },
                enabled = canStart,
                containerColor = PicoLime,
                lipColor = themeColors.borderInk,
                contentColor = JetInk,
                stickerIcon = StickerIconKind.PLAY_TRIANGLE,
                height = 62.dp,
                fontSize = 19.sp,
                hapticsEnabled = hapticsEnabled,
                modifier = Modifier.fillMaxWidth(),
                testTag = "most_likely_start_button"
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
fun MostLikelyPlayScreen(
    state: MostLikelyToSessionState,
    hapticsEnabled: Boolean,
    onOpenVoterCard: () -> Unit,
    onCastVote: (voterId: String, targetId: String) -> Unit,
    onStartRunoff: () -> Unit,
    onShowConsequence: () -> Unit,
    onNextRound: () -> Unit,
    onExitToMenu: () -> Unit
) {
    val view = LocalView.current
    DisposableEffect(view) {
        view.keepScreenOn = true
        onDispose { view.keepScreenOn = false }
    }

    val themeColors = PicoboomTheme.colors
    var showExitDialog by remember { mutableStateOf(false) }
    var showTutorial by remember { mutableStateOf(false) }
    var showSettingsSheet by remember { mutableStateOf(false) }
    BackHandler { showExitDialog = true }

    val mascotMood = when (state.phase) {
        MostLikelyPhase.TALLY_REVEAL, MostLikelyPhase.GAME_OVER -> MascotMood.CELEBRATING
        MostLikelyPhase.SHIELD_PASS -> MascotMood.ALERT
        else -> MascotMood.WARM
    }
    val audio = LocalPartyAudio.current

    PartyAudioEffect(
        mood = when (state.phase) {
            MostLikelyPhase.GAME_OVER -> AudioMood.VICTORY_FANFARE
            MostLikelyPhase.TALLY_REVEAL -> AudioMood.TENSION_FAST
            else -> AudioMood.ARCADE_ENERGETIC
        },
        tensionLevel = if (state.phase == MostLikelyPhase.TALLY_REVEAL) 0.45f else 0f
    )

    LaunchedEffect(state.phase, state.roundNumber) {
        when (state.phase) {
            MostLikelyPhase.TALLY_REVEAL -> audio.playSfx(SfxKind.TWIST_REVEAL)
            MostLikelyPhase.CONSEQUENCE_CARD -> audio.playSfx(SfxKind.CARD_FLIP)
            MostLikelyPhase.GAME_OVER -> audio.playSfx(SfxKind.WIN_FANFARE)
            else -> Unit
        }
    }

    AnimatedGradientBackdrop(
        topColor = PicoViolet.copy(alpha = if (themeColors.isDark) 0.38f else 0.72f),
        bottomColor = themeColors.stageBg,
        celebrating = state.phase == MostLikelyPhase.GAME_OVER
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
                exitTestTag = "most_likely_exit",
                buttonContainerColor = PicoMagenta,
                centerContent = {
                    val runoffTag = if (state.runoffCandidates.isNotEmpty()) " • RUNOFF" else ""
                    Surface(
                        shape = RoundedCornerShape(50),
                        color = themeColors.panelBg,
                        border = BorderStroke(2.5.dp, themeColors.borderInk)
                    ) {
                        Text(
                            text = "ROUND ${state.roundNumber} / ${state.roundLimit}$runoffTag",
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
                        testTag = "most_likely_help"
                    )
                    StickerIconButton(
                        iconKind = StickerIconKind.SETTINGS_GEAR,
                        contentDescription = "Game Settings",
                        onClick = { showSettingsSheet = true },
                        containerColor = PicoCobalt,
                        hapticsEnabled = hapticsEnabled,
                        testTag = "most_likely_settings"
                    )
                }
            )
            Spacer(Modifier.height(6.dp))
            ModeRefereeBadge(mode = MainGameMode.MOST_LIKELY_TO, modifier = Modifier.align(Alignment.CenterHorizontally))

            Spacer(Modifier.height(10.dp))

            Column(
                modifier = Modifier
                    .weight(1f)
                    .fillMaxWidth()
                    .verticalScroll(rememberScrollState()),
                horizontalAlignment = Alignment.CenterHorizontally,
                verticalArrangement = Arrangement.Center
            ) {
                DeepGameMascot(kind = MascotKind.SPOTLIGHT_BUD, mood = mascotMood, size = 76.dp, animate = true)
                Spacer(Modifier.height(12.dp))

                ArcadePanelCard(
                    containerColor = themeColors.panelBg,
                    cornerRadius = 24.dp,
                    lipHeight = 5.dp,
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Text(
                        text = state.currentQuestion,
                        fontFamily = RubikFontFamily,
                        fontWeight = FontWeight.Black,
                        fontSize = 21.sp,
                        lineHeight = 28.sp,
                        color = themeColors.primaryText,
                        textAlign = TextAlign.Center,
                        modifier = Modifier.fillMaxWidth().padding(20.dp)
                    )
                }

                Spacer(Modifier.height(16.dp))

                when (state.phase) {
                    MostLikelyPhase.SHIELD_PASS -> {
                        val voter = state.currentSingleVoter
                        PicoboomLookAwayDrawer(
                            mascot = MascotKind.SPOTLIGHT_BUD,
                            headline = "PASS PHONE!",
                            badgeText = "",
                            playerName = voter?.name ?: "PLAYER",
                            playerPhoto = voter?.photoDataUrl.orEmpty(),
                            subtitle = "Only ${voter?.name ?: "Player"} votes",
                            primaryButtonText = "VOTE",
                            onPrimaryClick = onOpenVoterCard,
                            accentColor = PicoMagenta,
                            primaryButtonColor = PicoLime,
                            primaryStickerIcon = StickerIconKind.EYE_PEEK,
                            hapticsEnabled = hapticsEnabled,
                            testTag = "most_likely_open_vote"
                        )
                    }

                    MostLikelyPhase.SECRET_VOTE -> {
                        val voter = state.currentSingleVoter
                        Text(
                            text = "${voter?.name.orEmpty()}, WHO FITS BEST?",
                            fontFamily = RubikFontFamily,
                            fontWeight = FontWeight.Black,
                            fontSize = 15.sp,
                            color = themeColors.primaryText
                        )
                        Spacer(Modifier.height(10.dp))
                        state.candidatePool.forEach { cand ->
                            ArcadePanelCard(
                                onClick = { if (voter != null) onCastVote(voter.id, cand.id) },
                                containerColor = PicoCobalt,
                                cornerRadius = 18.dp,
                                lipHeight = 4.dp,
                                hapticsEnabled = hapticsEnabled,
                                modifier = Modifier.fillMaxWidth().padding(vertical = 4.dp).heightIn(min = 54.dp)
                            ) {
                                Row(
                                    modifier = Modifier.fillMaxWidth().padding(horizontal = 16.dp, vertical = 12.dp),
                                    verticalAlignment = Alignment.CenterVertically,
                                    horizontalArrangement = Arrangement.spacedBy(12.dp)
                                ) {
                                    PlayerAvatar(name = cand.name, photoDataUrl = cand.photoDataUrl, size = 36.dp)
                                    Text(cand.name, fontFamily = RubikFontFamily, fontWeight = FontWeight.Black, fontSize = 17.sp, color = PureWhite)
                                }
                            }
                        }
                    }

                    MostLikelyPhase.TALLY_REVEAL -> {
                        val totalVotes = state.votesByVoterId.size
                        val topNames = state.topPlayerIds.mapNotNull { id -> state.players.find { it.id == id }?.name }
                        val headline = if (state.isTie) {
                            "TIE! ${state.topVoteCount}/$totalVotes EACH"
                        } else {
                            "${state.topVoteCount} OUT OF $totalVotes VOTES WENT TO ${topNames.firstOrNull()?.uppercase().orEmpty()}!"
                        }
                        DoubleOutlinedStickerText(text = headline, fontSize = 23.sp, fillColor = PicoGold)
                        Spacer(Modifier.height(14.dp))

                        state.candidatePool.sortedByDescending { state.tallies[it.id] ?: 0 }.forEach { cand ->
                            val votes = state.tallies[cand.id] ?: 0
                            val isTop = cand.id in state.topPlayerIds
                            ArcadePanelCard(
                                containerColor = if (isTop) PicoGold else themeColors.panelBg,
                                cornerRadius = 16.dp,
                                lipHeight = 4.dp,
                                modifier = Modifier.fillMaxWidth().padding(vertical = 4.dp)
                            ) {
                                Row(
                                    modifier = Modifier.fillMaxWidth().padding(horizontal = 16.dp, vertical = 12.dp),
                                    horizontalArrangement = Arrangement.SpaceBetween,
                                    verticalAlignment = Alignment.CenterVertically
                                ) {
                                    Text(
                                        text = if (isTop) "★ ${cand.name}" else cand.name,
                                        fontFamily = RubikFontFamily,
                                        fontWeight = FontWeight.Black,
                                        fontSize = 16.sp,
                                        color = if (isTop) JetInk else themeColors.primaryText
                                    )
                                    Text(
                                        text = "$votes vote${if (votes == 1) "" else "s"}",
                                        fontFamily = RubikFontFamily,
                                        fontWeight = FontWeight.Black,
                                        fontSize = 15.sp,
                                        color = if (isTop) JetInk else themeColors.primaryText
                                    )
                                }
                            }
                        }

                        Spacer(Modifier.height(16.dp))
                        if (state.isTie) {
                            ChunkyPillButton(
                                text = "QUICK RUNOFF",
                                onClick = onStartRunoff,
                                containerColor = PicoMagenta,
                                lipColor = themeColors.borderInk,
                                contentColor = PureWhite,
                                stickerIcon = StickerIconKind.REFRESH_SPIN,
                                height = 56.dp,
                                fontSize = 17.sp,
                                hapticsEnabled = hapticsEnabled,
                                modifier = Modifier.fillMaxWidth(),
                                testTag = "most_likely_runoff"
                            )
                            Spacer(Modifier.height(10.dp))
                            ChunkyPillButton(
                                text = if (state.consequencesEnabled) "SHARE SPOTLIGHT MINI-DARE" else "SHARE SPOTLIGHT & NEXT",
                                onClick = if (state.consequencesEnabled) onShowConsequence else onNextRound,
                                containerColor = PicoLime,
                                lipColor = themeColors.borderInk,
                                contentColor = JetInk,
                                height = 56.dp,
                                fontSize = 16.sp,
                                hapticsEnabled = hapticsEnabled,
                                modifier = Modifier.fillMaxWidth(),
                                testTag = "most_likely_share_tie"
                            )
                        } else {
                            if (state.consequencesEnabled) {
                                ChunkyPillButton(
                                    text = "SPOTLIGHT MINI-DARE",
                                    onClick = onShowConsequence,
                                    containerColor = PicoGold,
                                    lipColor = themeColors.borderInk,
                                    contentColor = JetInk,
                                    stickerIcon = StickerIconKind.STAR_FAVORITE,
                                    height = 56.dp,
                                    fontSize = 17.sp,
                                    hapticsEnabled = hapticsEnabled,
                                    modifier = Modifier.fillMaxWidth(),
                                    testTag = "most_likely_consequence"
                                )
                                Spacer(Modifier.height(10.dp))
                            }
                            ChunkyPillButton(
                                text = if (state.roundNumber >= state.roundLimit) "RESULTS" else "NEXT",
                                onClick = onNextRound,
                                containerColor = PicoLime,
                                lipColor = themeColors.borderInk,
                                contentColor = JetInk,
                                stickerIcon = StickerIconKind.PLAY_TRIANGLE,
                                height = 58.dp,
                                fontSize = 19.sp,
                                hapticsEnabled = hapticsEnabled,
                                modifier = Modifier.fillMaxWidth(),
                                testTag = "most_likely_next_round"
                            )
                        }
                    }

                    MostLikelyPhase.CONSEQUENCE_CARD -> {
                        val spotlightNames = state.topPlayerIds.mapNotNull { id -> state.players.find { it.id == id }?.name }.joinToString(" & ")
                        Surface(
                            shape = RoundedCornerShape(50),
                            color = PicoGold,
                            border = BorderStroke(2.5.dp, themeColors.borderInk)
                        ) {
                            Text(
                                text = "SPOTLIGHT MINI-DARE • $spotlightNames",
                                fontFamily = RubikFontFamily,
                                fontWeight = FontWeight.Black,
                                fontSize = 13.sp,
                                color = JetInk,
                                modifier = Modifier.padding(horizontal = 14.dp, vertical = 6.dp)
                            )
                        }
                        Spacer(Modifier.height(10.dp))
                        ArcadePanelCard(
                            containerColor = PicoMagenta,
                            cornerRadius = 22.dp,
                            lipHeight = 5.dp,
                            modifier = Modifier.fillMaxWidth()
                        ) {
                            Text(
                                text = state.activeConsequenceText,
                                fontFamily = RubikFontFamily,
                                fontWeight = FontWeight.Black,
                                fontSize = 20.sp,
                                lineHeight = 27.sp,
                                color = PureWhite,
                                textAlign = TextAlign.Center,
                                modifier = Modifier.fillMaxWidth().padding(22.dp)
                            )
                        }
                        Spacer(Modifier.height(18.dp))
                        ChunkyPillButton(
                            text = if (state.roundNumber >= state.roundLimit) "FINAL RESULTS" else "NEXT QUESTION",
                            onClick = onNextRound,
                            containerColor = PicoLime,
                            lipColor = themeColors.borderInk,
                            contentColor = JetInk,
                            stickerIcon = StickerIconKind.PLAY_TRIANGLE,
                            height = 58.dp,
                            fontSize = 17.sp,
                            hapticsEnabled = hapticsEnabled,
                            modifier = Modifier.fillMaxWidth(),
                            testTag = "most_likely_after_dare"
                        )
                    }

                    MostLikelyPhase.GAME_OVER -> {
                        DoubleOutlinedStickerText(text = "SPOTLIGHT AWARDS", fontSize = 28.sp, fillColor = PicoGold)
                        Spacer(Modifier.height(12.dp))
                        state.players.sortedByDescending { state.spotlightCountsByPlayerId[it.id] ?: 0 }.forEachIndexed { idx, p ->
                            val cnt = state.spotlightCountsByPlayerId[p.id] ?: 0
                            ArcadePanelCard(
                                containerColor = if (idx == 0) PicoGold else themeColors.panelBg,
                                cornerRadius = 14.dp,
                                lipHeight = 4.dp,
                                modifier = Modifier.fillMaxWidth().padding(vertical = 4.dp)
                            ) {
                                Row(modifier = Modifier.fillMaxWidth().padding(horizontal = 16.dp, vertical = 12.dp), horizontalArrangement = Arrangement.SpaceBetween) {
                                    Text(p.name, fontFamily = RubikFontFamily, fontWeight = FontWeight.Black, fontSize = 16.sp, color = if (idx == 0) JetInk else themeColors.primaryText)
                                    Text("$cnt Spotlight${if (cnt == 1) "" else "s"}", fontFamily = RubikFontFamily, fontWeight = FontWeight.Black, fontSize = 16.sp, color = if (idx == 0) JetInk else themeColors.primaryText)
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
                            testTag = "most_likely_done"
                        )
                    }
                }
            }
        }
    }

    if (showSettingsSheet) {
        InGameLoserSettingsSheet(
            mode = MainGameMode.MOST_LIKELY_TO,
            hapticsEnabled = hapticsEnabled,
            onDismiss = { showSettingsSheet = false }
        )
    }
    if (showTutorial) InGameTutorialDialog(MainGameMode.MOST_LIKELY_TO, hapticsEnabled) { showTutorial = false }
    if (showExitDialog) {
        ConfirmExitGameDialog(
            onStay = { showExitDialog = false },
            onExit = { showExitDialog = false; onExitToMenu() }
        )
    }
}
