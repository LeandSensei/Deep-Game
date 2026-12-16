package com.example.ui.screens

import android.content.Context
import android.hardware.Sensor
import android.hardware.SensorEvent
import android.hardware.SensorEventListener
import android.hardware.SensorManager
import android.net.Uri
import androidx.activity.compose.BackHandler
import androidx.compose.animation.core.FastOutSlowInEasing
import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.animation.core.tween
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ExperimentalLayoutApi
import androidx.compose.foundation.layout.FlowRow
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.WindowInsets
import androidx.compose.foundation.layout.fillMaxHeight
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
import androidx.compose.material3.LinearProgressIndicator
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.DisposableEffect
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableLongStateOf
import androidx.compose.runtime.mutableStateListOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.platform.LocalContext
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
import com.example.referee.ModeRefereeBadge
import com.example.referee.MotionGesture
import com.example.referee.VoiceRefereeMicBar
import com.example.referee.rememberMotionTiltReferee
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
import com.example.ui.components.PicoboomLookAwayDrawer
import com.example.ui.components.InGameTutorialDialog
import com.example.ui.components.LocalLoserConsequences
import com.example.ui.components.LoserConsequenceRouletteSheet
import com.example.ui.components.MascotKind
import com.example.ui.components.MascotMood
import com.example.ui.components.PlayerAvatar
import com.example.ui.components.StickerIconButton
import com.example.ui.components.StickerIconKind
import com.example.ui.theme.JetInk
import com.example.ui.theme.NunitoFontFamily
import com.example.ui.theme.PicoCobalt
import com.example.ui.theme.PicoGold
import com.example.ui.theme.PicoGoldText
import com.example.ui.theme.PicoLime
import com.example.ui.theme.PicoLimeText
import com.example.ui.theme.PicoMagenta
import com.example.ui.theme.PicoTangerine
import com.example.ui.theme.PicoViolet
import com.example.ui.theme.PicoboomTheme
import com.example.ui.theme.PureWhite
import com.example.ui.theme.RubikFontFamily
import com.example.viewmodel.CharadesPhase
import com.example.viewmodel.CharadesSessionState
import com.example.viewmodel.MainGameMode
import com.example.viewmodel.ParanoiaPhase
import com.example.viewmodel.ParanoiaSessionState

// =====================================================================
// MODE 12: PARANOIA
// =====================================================================

@Composable
fun ParanoiaSetupScreen(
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
    onStartGame: (roundLimit: Int) -> Unit
) {
    val themeColors = PicoboomTheme.colors
    val activeGroup = groups.find { it.group.id == selectedGroupId } ?: groups.firstOrNull()
    val activePack = packs.find { it.deck.id == selectedPackId } ?: packs.firstOrNull()
    val canStart = (activeGroup?.players?.size ?: 0) >= 2
    var roundLimit by remember { mutableIntStateOf(10) }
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
            Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween, verticalAlignment = Alignment.CenterVertically) {
                StickerIconButton(
                    iconKind = StickerIconKind.BACK_ARROW,
                    contentDescription = "Back",
                    onClick = onBack,
                    containerColor = PicoGold,
                    hapticsEnabled = hapticsEnabled,
                    testTag = "paranoia_setup_back"
                )
                DoubleOutlinedStickerText(text = "PARANOIA", fontSize = 26.sp, fillColor = PicoViolet)
                Row(horizontalArrangement = Arrangement.spacedBy(8.dp), verticalAlignment = Alignment.CenterVertically) {
                    HeaderMuteButton(sizeDp = 42)
                    StickerIconButton(
                        iconKind = StickerIconKind.ADD_PLUS,
                        contentDescription = "Add Player",
                        onClick = { showAddPlayerDialog = true },
                        containerColor = PicoLime,
                        hapticsEnabled = hapticsEnabled,
                        testTag = "paranoia_add_player"
                    )
                }
            }

            Spacer(Modifier.height(10.dp))

            LazyColumn(modifier = Modifier.weight(1f).fillMaxWidth(), verticalArrangement = Arrangement.spacedBy(14.dp)) {
                item {
                    Box(modifier = Modifier.fillMaxWidth(), contentAlignment = Alignment.Center) {
                        DeepGameMascot(kind = MascotKind.WHISPER_COIN, mood = MascotMood.NEUTRAL, size = 76.dp)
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
                    Text("ROUND LIMIT", fontFamily = RubikFontFamily, fontWeight = FontWeight.Black, fontSize = 13.sp, color = themeColors.primaryText)
                    Spacer(Modifier.height(6.dp))
                    Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                        listOf(5 to "5", 10 to "10", 15 to "15", 0 to "Endless").forEach { (limit, label) ->
                            val selected = roundLimit == limit
                            Surface(
                                onClick = { roundLimit = limit },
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
                    Text("PLAYERS (${activeGroup?.players?.size ?: 0})", fontFamily = RubikFontFamily, fontWeight = FontWeight.Black, fontSize = 13.sp, color = themeColors.primaryText)
                    Spacer(Modifier.height(8.dp))
                    LazyRow(horizontalArrangement = Arrangement.spacedBy(10.dp)) {
                        items(activeGroup?.players.orEmpty(), key = { it.id }) { p ->
                            Column(horizontalAlignment = Alignment.CenterHorizontally) {
                                PlayerAvatar(p.name, p.photoDataUrl, size = 48.dp)
                                Spacer(Modifier.height(4.dp))
                                Text(p.name, fontFamily = NunitoFontFamily, fontWeight = FontWeight.Bold, fontSize = 12.sp, color = themeColors.primaryText, maxLines = 1, overflow = TextOverflow.Ellipsis)
                            }
                        }
                    }
                }
            }

            Spacer(Modifier.height(12.dp))
            ChunkyPillButton(
                text = if (canStart) "START PARANOIA" else "NEED 2+ PLAYERS",
                onClick = { onStartGame(roundLimit) },
                enabled = canStart,
                containerColor = PicoLime,
                lipColor = themeColors.borderInk,
                contentColor = JetInk,
                stickerIcon = StickerIconKind.PLAY_TRIANGLE,
                height = 62.dp,
                fontSize = 19.sp,
                hapticsEnabled = hapticsEnabled,
                modifier = Modifier.fillMaxWidth(),
                testTag = "paranoia_start_button"
            )
        }
    }

    if (showAddPlayerDialog && activeGroup != null) {
        QuickAddPlayerDialog(activeGroup.group.name, { showAddPlayerDialog = false }) { name, uri ->
            onAddPlayer(activeGroup.group.id, name, uri)
            showAddPlayerDialog = false
        }
    }
}

@Composable
fun ParanoiaPlayScreen(
    state: ParanoiaSessionState,
    hapticsEnabled: Boolean,
    onRevealQuestion: () -> Unit,
    onProceedToCoin: () -> Unit,
    onFlipCoin: () -> Unit,
    onNextTurn: () -> Unit,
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
    var showConsequenceRoulette by remember { mutableStateOf(false) }
    var lastRouletteKey by remember { mutableStateOf("") }

    LaunchedEffect(state.phase, state.roundNumber, state.lastCoinHeads, loserConsequences.enabled) {
        val key = "paranoia_${state.roundNumber}_${state.headsCount}"
        if (loserConsequences.enabled &&
            state.phase == ParanoiaPhase.COIN_RESULT &&
            state.lastCoinHeads == true &&
            lastRouletteKey != key
        ) {
            lastRouletteKey = key
            showConsequenceRoulette = true
        }
    }
    BackHandler { showExitDialog = true }

    val coinRotation by animateFloatAsState(
        targetValue = if (state.phase == ParanoiaPhase.COIN_RESULT) 1080f else 0f,
        animationSpec = tween(durationMillis = 650, easing = FastOutSlowInEasing),
        label = "coinFlipSpin"
    )

    val mascotMood = when {
        state.phase == ParanoiaPhase.COIN_RESULT && state.lastCoinHeads == true -> MascotMood.CELEBRATING
        state.phase == ParanoiaPhase.COIN_RESULT && state.lastCoinHeads == false -> MascotMood.WARM
        state.phase == ParanoiaPhase.SECRET_PROMPT -> MascotMood.ALERT
        else -> MascotMood.NEUTRAL
    }
    val audio = LocalPartyAudio.current
    val paranoiaTension = if (state.phase == ParanoiaPhase.COIN_FLIP) 0.55f else 0f

    PartyAudioEffect(
        mood = when (state.phase) {
            ParanoiaPhase.GAME_OVER -> AudioMood.VICTORY_FANFARE
            ParanoiaPhase.COIN_FLIP -> AudioMood.TENSION_FAST
            else -> AudioMood.MYSTERY_SUSPENSE
        },
        tensionLevel = paranoiaTension
    )

    LaunchedEffect(state.phase, state.lastCoinHeads) {
        when (state.phase) {
            ParanoiaPhase.SECRET_PROMPT -> audio.playSfx(SfxKind.CARD_FLIP)
            ParanoiaPhase.COIN_RESULT -> audio.playSfx(if (state.lastCoinHeads == true) SfxKind.TWIST_REVEAL else SfxKind.SCORE_UP)
            ParanoiaPhase.GAME_OVER -> audio.playSfx(SfxKind.WIN_FANFARE)
            else -> Unit
        }
    }

    AnimatedGradientBackdrop(
        topColor = PicoViolet.copy(alpha = if (themeColors.isDark) 0.38f else 0.72f),
        bottomColor = themeColors.stageBg,
        tensionLevel = paranoiaTension,
        celebrating = state.phase == ParanoiaPhase.GAME_OVER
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
                exitTestTag = "paranoia_exit_button",
                buttonContainerColor = PicoMagenta,
                centerContent = {
                    val cap = if (state.roundLimit > 0) " / ${state.roundLimit}" else ""
                    Surface(
                        shape = RoundedCornerShape(50),
                        color = themeColors.panelBg,
                        border = BorderStroke(2.5.dp, themeColors.borderInk)
                    ) {
                        Text(
                            text = "TURN ${state.roundNumber}$cap",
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
                        iconKind = StickerIconKind.SETTINGS_GEAR,
                        contentDescription = "Game Settings",
                        onClick = { showSettingsSheet = true },
                        containerColor = PicoCobalt,
                        hapticsEnabled = hapticsEnabled,
                        testTag = "paranoia_settings_button"
                    )
                    Spacer(Modifier.width(8.dp))
                    StickerIconButton(
                        iconKind = StickerIconKind.HELP_QUESTION,
                        contentDescription = "How to Play",
                        onClick = { showTutorial = true },
                        containerColor = PicoGold,
                        hapticsEnabled = hapticsEnabled,
                        testTag = "paranoia_help_button"
                    )
                }
            )

            Column(
                modifier = Modifier.weight(1f).fillMaxWidth().verticalScroll(rememberScrollState()),
                horizontalAlignment = Alignment.CenterHorizontally,
                verticalArrangement = Arrangement.Center
            ) {
                if (state.phase != ParanoiaPhase.PRIVACY_SHIELD) {
                    DeepGameMascot(kind = MascotKind.WHISPER_COIN, mood = mascotMood, size = 82.dp, animate = true)
                    Spacer(Modifier.height(14.dp))
                }

                when (state.phase) {
                    ParanoiaPhase.PRIVACY_SHIELD -> {
                        PicoboomLookAwayDrawer(
                            mascot = MascotKind.WHISPER_COIN,
                            headline = "PASS PHONE!",
                            badgeText = "",
                            playerName = state.questioner?.name ?: "PLAYER A",
                            playerPhoto = state.questioner?.photoDataUrl.orEmpty(),
                            subtitle = "Only ${state.questioner?.name ?: "you"} peeks",
                            primaryButtonText = "PEEK",
                            onPrimaryClick = onRevealQuestion,
                            accentColor = PicoViolet,
                            primaryButtonColor = PicoLime,
                            primaryStickerIcon = StickerIconKind.EYE_PEEK,
                            hapticsEnabled = hapticsEnabled,
                            testTag = "paranoia_peek_button"
                        )
                    }

                    ParanoiaPhase.SECRET_PROMPT -> {
                        Surface(
                            shape = RoundedCornerShape(50),
                            color = PicoGold,
                            border = BorderStroke(2.5.dp, themeColors.borderInk)
                        ) {
                            Text(
                                text = "WHISPER TO ${state.listener?.name?.uppercase() ?: "NEXT"}",
                                fontFamily = RubikFontFamily,
                                fontWeight = FontWeight.Black,
                                fontSize = 12.sp,
                                color = JetInk,
                                textAlign = TextAlign.Center,
                                modifier = Modifier.padding(horizontal = 14.dp, vertical = 6.dp)
                            )
                        }
                        Spacer(Modifier.height(12.dp))
                        ArcadePanelCard(
                            containerColor = themeColors.panelBg,
                            cornerRadius = 26.dp,
                            lipHeight = 5.dp,
                            modifier = Modifier.fillMaxWidth()
                        ) {
                            Text(
                                text = state.currentQuestion,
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
                            onClick = onProceedToCoin,
                            containerColor = PicoLime,
                            lipColor = themeColors.borderInk,
                            contentColor = JetInk,
                            height = 60.dp,
                            fontSize = 18.sp,
                            hapticsEnabled = hapticsEnabled,
                            modifier = Modifier.fillMaxWidth(),
                            testTag = "paranoia_got_it_button"
                        )
                    }

                    ParanoiaPhase.COIN_FLIP -> {
                        rememberMotionTiltReferee(
                            enabled = true,
                            detectTilt = false,
                            detectShake = true,
                            hapticsEnabled = hapticsEnabled,
                            onGesture = { gesture ->
                                if (gesture == MotionGesture.SHAKE_ACTION) {
                                    onFlipCoin()
                                }
                            }
                        )
                        ModeRefereeBadge(mode = MainGameMode.PARANOIA)
                        Spacer(Modifier.height(10.dp))
                        Text("${state.listener?.name?.uppercase() ?: "PLAYER B"} FLIPS", fontFamily = RubikFontFamily, fontWeight = FontWeight.Black, fontSize = 16.sp, color = themeColors.primaryText)
                        Spacer(Modifier.height(18.dp))
                        Surface(
                            onClick = onFlipCoin,
                            shape = CircleShape,
                            color = PicoGold,
                            border = BorderStroke(5.dp, themeColors.borderInk),
                            modifier = Modifier.size(150.dp)
                        ) {
                            Box(contentAlignment = Alignment.Center) {
                                Text("FLIP\nCOIN", fontFamily = RubikFontFamily, fontWeight = FontWeight.Black, fontSize = 24.sp, color = JetInk, textAlign = TextAlign.Center)
                            }
                        }
                        Spacer(Modifier.height(14.dp))
                        Text("Tap or SHAKE phone • HEADS = Reveal • TAILS = Secret", fontFamily = NunitoFontFamily, fontWeight = FontWeight.ExtraBold, fontSize = 14.sp, color = themeColors.secondaryText, textAlign = TextAlign.Center)
                    }

                    ParanoiaPhase.COIN_RESULT -> {
                        val heads = state.lastCoinHeads == true
                        Surface(
                            shape = CircleShape,
                            color = if (heads) PicoGold else PicoCobalt,
                            border = BorderStroke(5.dp, themeColors.borderInk),
                            modifier = Modifier.size(126.dp).graphicsLayer { rotationY = coinRotation }
                        ) {
                            Box(contentAlignment = Alignment.Center) {
                                Text(if (heads) "HEADS!" else "TAILS!", fontFamily = RubikFontFamily, fontWeight = FontWeight.Black, fontSize = 22.sp, color = if (heads) JetInk else PureWhite)
                            }
                        }
                        Spacer(Modifier.height(16.dp))
                        if (heads) {
                            Text("REVEALED!", fontFamily = RubikFontFamily, fontWeight = FontWeight.Black, fontSize = 15.sp, color = themeColors.primaryText)
                            Spacer(Modifier.height(8.dp))
                            ArcadePanelCard(
                                containerColor = themeColors.panelBg,
                                cornerRadius = 22.dp,
                                lipHeight = 5.dp,
                                modifier = Modifier.fillMaxWidth()
                            ) {
                                Text(state.currentQuestion, fontFamily = RubikFontFamily, fontWeight = FontWeight.Black, fontSize = 20.sp, color = themeColors.primaryText, textAlign = TextAlign.Center, modifier = Modifier.fillMaxWidth().padding(20.dp))
                            }
                        } else {
                            DoubleOutlinedStickerText(text = "KEPT SECRET!", fontSize = 28.sp, fillColor = PicoMagenta)
                        }
                        Spacer(Modifier.height(22.dp))
                        ChunkyPillButton(
                            text = "NEXT",
                            onClick = onNextTurn,
                            containerColor = PicoLime,
                            lipColor = themeColors.borderInk,
                            contentColor = JetInk,
                            stickerIcon = StickerIconKind.PLAY_TRIANGLE,
                            height = 60.dp,
                            fontSize = 19.sp,
                            hapticsEnabled = hapticsEnabled,
                            modifier = Modifier.fillMaxWidth(),
                            testTag = "paranoia_next_turn"
                        )
                    }

                    ParanoiaPhase.GAME_OVER -> {
                        DoubleOutlinedStickerText(text = "CIRCLE COMPLETE!", fontSize = 30.sp, fillColor = PicoGold)
                        Spacer(Modifier.height(14.dp))
                        ArcadePanelCard(
                            containerColor = themeColors.panelBg,
                            cornerRadius = 22.dp,
                            lipHeight = 5.dp,
                            modifier = Modifier.fillMaxWidth()
                        ) {
                            Column(modifier = Modifier.fillMaxWidth().padding(20.dp), horizontalAlignment = Alignment.CenterHorizontally, verticalArrangement = Arrangement.spacedBy(8.dp)) {
                                Text("HEADS REVEALED: ${state.headsCount}", fontFamily = RubikFontFamily, fontWeight = FontWeight.Black, fontSize = 18.sp, color = themeColors.primaryText)
                                Text("TAILS KEPT SECRET: ${state.tailsCount}", fontFamily = RubikFontFamily, fontWeight = FontWeight.Black, fontSize = 18.sp, color = themeColors.primaryText)
                            }
                        }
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
                            testTag = "paranoia_done_button"
                        )
                    }
                }
            }
        }
    }

    if (showSettingsSheet) {
        InGameLoserSettingsSheet(
            mode = MainGameMode.PARANOIA,
            hapticsEnabled = hapticsEnabled,
            onDismiss = { showSettingsSheet = false }
        )
    }
    if (showConsequenceRoulette) {
        LoserConsequenceRouletteSheet(
            loserLabel = state.questioner?.name ?: "EXPOSED PLAYER",
            mascot = MascotKind.WHISPER_COIN,
            doneButtonText = "DONE",
            hapticsEnabled = hapticsEnabled,
            onDone = { showConsequenceRoulette = false }
        )
    }
    if (showTutorial) InGameTutorialDialog(MainGameMode.PARANOIA, hapticsEnabled) { showTutorial = false }
    if (showExitDialog) ConfirmExitGameDialog({ showExitDialog = false }) { showExitDialog = false; onExitToMenu() }
}

// =====================================================================
// MODE 13: CHARADES (Full-Bleed Tap Left=PASS / Right=GOT IT + Tilt)
// =====================================================================

@OptIn(ExperimentalLayoutApi::class)
@Composable
fun CharadesSetupScreen(
    groups: List<PlayerGroupWithPlayers>,
    selectedGroupId: String?,
    packs: List<PartyPackDeckFull>,
    selectedPackId: String?,
    initialTiltControls: Boolean = false,
    hapticsEnabled: Boolean,
    onBack: () -> Unit,
    onSelectGroup: (String) -> Unit,
    onSelectPack: (String) -> Unit,
    onAddPlayer: (groupId: String, name: String, photoUri: Uri?) -> Unit,
    onOpenDeckManager: () -> Unit,
    onStartGame: (selectedCategories: List<String>, timerSeconds: Int, passLimit: Int, tiltControls: Boolean, rounds: Int) -> Unit
) {
    val themeColors = PicoboomTheme.colors
    val activeGroup = groups.find { it.group.id == selectedGroupId } ?: groups.firstOrNull()
    val activePack = packs.find { it.deck.id == selectedPackId } ?: packs.firstOrNull()
    val availableCats = remember(activePack) {
        activePack?.categories?.map { it.name }.orEmpty()
            .ifEmpty { listOf("Animals", "Movies & Shows", "Everyday Actions", "Pinoy Classics", "Wholesome Trivia") }
    }
    val chosenCats = remember(activePack?.deck?.id) { mutableStateListOf<String>().apply { addAll(availableCats) } }
    var timerSeconds by remember { mutableIntStateOf(60) }
    var passLimit by remember { mutableIntStateOf(0) }
    var tiltControls by remember(initialTiltControls) { mutableStateOf(initialTiltControls) }
    var maxRounds by remember { mutableIntStateOf(2) }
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
            Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween, verticalAlignment = Alignment.CenterVertically) {
                StickerIconButton(
                    iconKind = StickerIconKind.BACK_ARROW,
                    contentDescription = "Back",
                    onClick = onBack,
                    containerColor = PicoGold,
                    hapticsEnabled = hapticsEnabled,
                    testTag = "charades_setup_back"
                )
                DoubleOutlinedStickerText(text = "CHARADES", fontSize = 26.sp, fillColor = PicoGold)
                Row(horizontalArrangement = Arrangement.spacedBy(8.dp), verticalAlignment = Alignment.CenterVertically) {
                    HeaderMuteButton(sizeDp = 42)
                    StickerIconButton(
                        iconKind = StickerIconKind.ADD_PLUS,
                        contentDescription = "Add Player",
                        onClick = { showAddPlayerDialog = true },
                        containerColor = PicoLime,
                        hapticsEnabled = hapticsEnabled,
                        testTag = "charades_add_player"
                    )
                }
            }

            Spacer(Modifier.height(10.dp))

            LazyColumn(modifier = Modifier.weight(1f).fillMaxWidth(), verticalArrangement = Arrangement.spacedBy(14.dp)) {
                item {
                    Box(modifier = Modifier.fillMaxWidth(), contentAlignment = Alignment.Center) {
                        DeepGameMascot(kind = MascotKind.MIME_CLAPPER, mood = MascotMood.NEUTRAL, size = 76.dp)
                    }
                }
                item {
                    Text("PLAYER GROUP", fontFamily = RubikFontFamily, fontWeight = FontWeight.Black, fontSize = 13.sp, color = themeColors.primaryText)
                    Spacer(Modifier.height(6.dp))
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
                                    Text("${gw.group.name} (${gw.players.size})", fontFamily = RubikFontFamily, fontWeight = FontWeight.Black, color = if (selected) JetInk else themeColors.primaryText)
                                }
                            }
                        }
                    }
                }
                item {
                    Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween, verticalAlignment = Alignment.CenterVertically) {
                        Text("CATEGORIES", fontFamily = RubikFontFamily, fontWeight = FontWeight.Black, fontSize = 13.sp, color = themeColors.primaryText)
                        ArcadeCornerNavTab(
                            text = "EDIT",
                            iconKind = StickerIconKind.EDIT_PENCIL,
                            containerColor = PicoGold,
                            onClick = onOpenDeckManager,
                            hapticsEnabled = hapticsEnabled
                        )
                    }
                    Spacer(Modifier.height(6.dp))
                    FlowRow(horizontalArrangement = Arrangement.spacedBy(8.dp), verticalArrangement = Arrangement.spacedBy(8.dp)) {
                        availableCats.forEach { cat ->
                            val selected = cat in chosenCats
                            Surface(
                                onClick = {
                                    if (selected && chosenCats.size > 1) chosenCats.remove(cat)
                                    else if (!selected) chosenCats.add(cat)
                                },
                                shape = RoundedCornerShape(50),
                                color = if (selected) PicoTangerine else themeColors.panelBg,
                                border = BorderStroke(3.dp, themeColors.borderInk),
                                modifier = Modifier.height(48.dp)
                            ) {
                                Box(contentAlignment = Alignment.Center, modifier = Modifier.padding(horizontal = 14.dp)) {
                                    Text(cat, fontFamily = RubikFontFamily, fontWeight = FontWeight.Black, fontSize = 13.sp, color = if (selected) PureWhite else themeColors.primaryText)
                                }
                            }
                        }
                    }
                }
                item {
                    Text("TURN TIMER", fontFamily = RubikFontFamily, fontWeight = FontWeight.Black, fontSize = 13.sp, color = themeColors.primaryText)
                    Spacer(Modifier.height(6.dp))
                    Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                        listOf(30, 60, 90, 120).forEach { sec ->
                            val selected = timerSeconds == sec
                            Surface(
                                onClick = { timerSeconds = sec },
                                shape = RoundedCornerShape(50),
                                color = if (selected) PicoGold else themeColors.panelBg,
                                border = BorderStroke(3.dp, themeColors.borderInk),
                                modifier = Modifier.weight(1f).height(48.dp)
                            ) {
                                Box(contentAlignment = Alignment.Center) {
                                    Text("${sec}s", fontFamily = RubikFontFamily, fontWeight = FontWeight.Black, color = if (selected) JetInk else themeColors.primaryText)
                                }
                            }
                        }
                    }
                }
                item {
                    Text("PASSES PER TURN", fontFamily = RubikFontFamily, fontWeight = FontWeight.Black, fontSize = 13.sp, color = themeColors.primaryText)
                    Spacer(Modifier.height(6.dp))
                    Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                        listOf(0 to "Unlimited", 2 to "Max 2", 3 to "Max 3").forEach { (limit, label) ->
                            val selected = passLimit == limit
                            Surface(
                                onClick = { passLimit = limit },
                                shape = RoundedCornerShape(50),
                                color = if (selected) PicoCobalt else themeColors.panelBg,
                                border = BorderStroke(3.dp, themeColors.borderInk),
                                modifier = Modifier.weight(1f).height(48.dp)
                            ) {
                                Box(contentAlignment = Alignment.Center) {
                                    Text(label, fontFamily = RubikFontFamily, fontWeight = FontWeight.Black, fontSize = 13.sp, color = if (selected) PureWhite else themeColors.primaryText)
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
                                Text("Tilt Controls (Forehead Mode)", fontFamily = RubikFontFamily, fontWeight = FontWeight.Black, fontSize = 15.sp, color = PureWhite)
                                Text("Tilt down for GOT IT, up for PASS (tap halves always work!)", fontFamily = NunitoFontFamily, fontWeight = FontWeight.Bold, fontSize = 12.sp, color = PureWhite.copy(alpha = 0.85f))
                            }
                            ArcadeRockerSwitch(
                                checked = tiltControls,
                                onCheckedChange = { tiltControls = it },
                                hapticsEnabled = hapticsEnabled
                            )
                        }
                    }
                }
            }

            Spacer(Modifier.height(12.dp))
            ChunkyPillButton(
                text = "START CHARADES",
                onClick = { onStartGame(chosenCats.toList(), timerSeconds, passLimit, tiltControls, maxRounds) },
                enabled = activeGroup != null && activeGroup.players.isNotEmpty(),
                containerColor = PicoLime,
                lipColor = themeColors.borderInk,
                contentColor = JetInk,
                stickerIcon = StickerIconKind.PLAY_TRIANGLE,
                height = 62.dp,
                fontSize = 19.sp,
                hapticsEnabled = hapticsEnabled,
                modifier = Modifier.fillMaxWidth(),
                testTag = "charades_start_button"
            )
        }
    }

    if (showAddPlayerDialog && activeGroup != null) {
        QuickAddPlayerDialog(activeGroup.group.name, { showAddPlayerDialog = false }) { name, uri ->
            onAddPlayer(activeGroup.group.id, name, uri)
            showAddPlayerDialog = false
        }
    }
}

@Composable
fun CharadesPlayScreen(
    state: CharadesSessionState,
    hapticsEnabled: Boolean,
    onBeginTurn: () -> Unit,
    onGotIt: () -> Unit,
    onPass: () -> Unit,
    onFinishTurnEarly: () -> Unit,
    onNextTurn: () -> Unit,
    onExitToMenu: () -> Unit
) {
    val view = LocalView.current
    DisposableEffect(view) {
        view.keepScreenOn = true
        onDispose { view.keepScreenOn = false }
    }

    rememberMotionTiltReferee(
        enabled = state.tiltControlsEnabled && state.phase == CharadesPhase.ACTIVE_TURN,
        detectTilt = true,
        detectShake = false,
        hapticsEnabled = hapticsEnabled,
        onGesture = { gesture ->
            when (gesture) {
                MotionGesture.TILT_FORWARD_CORRECT -> onGotIt()
                MotionGesture.TILT_BACK_PASS -> onPass()
                MotionGesture.SHAKE_ACTION -> Unit
            }
        }
    )

    val charadesVoiceController = rememberOfflineVoiceReferee(
        active = state.phase == CharadesPhase.ACTIVE_TURN,
        forbiddenWords = listOf(state.currentWord),
        hapticsEnabled = hapticsEnabled,
        onForbiddenSpoken = { _, _ ->
            onPass()
        }
    )

    val themeColors = PicoboomTheme.colors
    val loserConsequences = LocalLoserConsequences.current
    var showExitDialog by remember { mutableStateOf(false) }
    var showTutorial by remember { mutableStateOf(false) }
    var showSettingsSheet by remember { mutableStateOf(false) }
    var showConsequenceRoulette by remember { mutableStateOf(false) }
    var consequenceLoserLabel by remember { mutableStateOf("ACTOR") }
    var lastRouletteKey by remember { mutableStateOf("") }

    LaunchedEffect(state.phase, state.roundNumber, state.turnGotCount, state.activeActor?.id, loserConsequences.enabled) {
        if (!loserConsequences.enabled) return@LaunchedEffect
        val key = "charades_${state.phase}_${state.roundNumber}_${state.activeActor?.id}"
        if (lastRouletteKey == key) return@LaunchedEffect
        when {
            state.phase == CharadesPhase.TURN_SUMMARY && state.turnGotCount == 0 -> {
                lastRouletteKey = key
                consequenceLoserLabel = state.activeActor?.name ?: "ACTOR"
                showConsequenceRoulette = true
            }
            state.phase == CharadesPhase.GAME_OVER -> {
                lastRouletteKey = key
                consequenceLoserLabel = state.players.minByOrNull { state.scoresByPlayerId[it.id] ?: 0 }?.name ?: "CHALLENGERS"
                showConsequenceRoulette = true
            }
        }
    }
    BackHandler { showExitDialog = true }

    val audio = LocalPartyAudio.current
    val charadesTension = if (state.phase == CharadesPhase.ACTIVE_TURN && state.secondsRemaining <= 12) {
        ((12 - state.secondsRemaining) / 12f).coerceIn(0f, 1f)
    } else 0f

    PartyAudioEffect(
        mood = when (state.phase) {
            CharadesPhase.ACTIVE_TURN -> if (state.secondsRemaining <= 10) AudioMood.TENSION_FAST else AudioMood.ARCADE_ENERGETIC
            CharadesPhase.GAME_OVER -> AudioMood.VICTORY_FANFARE
            else -> AudioMood.ARCADE_ENERGETIC
        },
        tensionLevel = charadesTension
    )

    LaunchedEffect(state.phase, state.secondsRemaining) {
        if (state.phase == CharadesPhase.ACTIVE_TURN && state.secondsRemaining in 1..10) {
            audio.playSfx(if (state.secondsRemaining <= 5) SfxKind.TIMER_URGENT else SfxKind.TIMER_TICK)
        }
    }

    LaunchedEffect(state.phase) {
        when (state.phase) {
            CharadesPhase.TURN_SUMMARY -> audio.playSfx(if (state.turnGotCount > 0) SfxKind.SCORE_UP else SfxKind.BUZZER_BOOM)
            CharadesPhase.GAME_OVER -> audio.playSfx(SfxKind.WIN_FANFARE)
            else -> Unit
        }
    }

    if (state.phase == CharadesPhase.ACTIVE_TURN) {
        val progress = (state.secondsRemaining.toFloat() / state.timerSeconds.coerceAtLeast(1)).coerceIn(0f, 1f)
        Box(
            modifier = Modifier
                .fillMaxSize()
                .background(themeColors.stageBg)
        ) {
            Row(modifier = Modifier.fillMaxSize()) {
                Box(
                    modifier = Modifier
                        .weight(1f)
                        .fillMaxHeight()
                        .background(PicoGold.copy(alpha = if (state.canPass) 1f else 0.45f))
                        .clickable(enabled = state.canPass) {
                            audio.playSfx(SfxKind.CARD_FLIP)
                            onPass()
                        }
                        .testTag("charades_pass_zone"),
                    contentAlignment = Alignment.BottomStart
                ) {
                    Text(
                        text = if (state.canPass) "⬅ TAP PASS" else "NO PASSES LEFT",
                        fontFamily = RubikFontFamily,
                        fontWeight = FontWeight.Black,
                        fontSize = 18.sp,
                        color = PicoGoldText,
                        modifier = Modifier.windowInsetsPadding(WindowInsets.safeDrawing).padding(22.dp)
                    )
                }
                Box(
                    modifier = Modifier
                        .width(4.dp)
                        .fillMaxHeight()
                        .background(PureWhite.copy(alpha = 0.85f))
                )
                Box(
                    modifier = Modifier
                        .weight(1f)
                        .fillMaxHeight()
                        .background(PicoLime)
                        .clickable {
                            audio.playSfx(SfxKind.SCORE_UP)
                            onGotIt()
                        }
                        .testTag("charades_got_it_zone"),
                    contentAlignment = Alignment.BottomEnd
                ) {
                    Text(
                        text = "GOT IT ➡",
                        fontFamily = RubikFontFamily,
                        fontWeight = FontWeight.Black,
                        fontSize = 18.sp,
                        color = PicoLimeText,
                        modifier = Modifier.windowInsetsPadding(WindowInsets.safeDrawing).padding(22.dp)
                    )
                }
            }

            Column(
                modifier = Modifier
                    .fillMaxSize()
                    .windowInsetsPadding(WindowInsets.safeDrawing)
                    .verticalScroll(rememberScrollState())
                    .padding(horizontal = 20.dp, vertical = 14.dp),
                horizontalAlignment = Alignment.CenterHorizontally,
                verticalArrangement = Arrangement.SpaceBetween
            ) {
                Column(modifier = Modifier.fillMaxWidth(), horizontalAlignment = Alignment.CenterHorizontally) {
                    Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween, verticalAlignment = Alignment.CenterVertically) {
                        StickerIconButton(
                            iconKind = StickerIconKind.CLOSE_CROSS,
                            contentDescription = "Exit",
                            onClick = { showExitDialog = true },
                            containerColor = themeColors.panelBg,
                            hapticsEnabled = hapticsEnabled
                        )
                        Surface(
                            shape = RoundedCornerShape(50),
                            color = themeColors.panelBg,
                            border = BorderStroke(3.dp, themeColors.borderInk)
                        ) {
                            Text(
                                text = "⏱ ${state.secondsRemaining}s  •  +${state.turnGotCount}",
                                fontFamily = RubikFontFamily,
                                fontWeight = FontWeight.Black,
                                fontSize = 18.sp,
                                color = themeColors.primaryText,
                                modifier = Modifier.padding(horizontal = 18.dp, vertical = 8.dp)
                            )
                        }
                        Surface(
                            onClick = onFinishTurnEarly,
                            shape = RoundedCornerShape(50),
                            color = PicoMagenta,
                            border = BorderStroke(3.dp, themeColors.borderInk),
                            modifier = Modifier.height(48.dp)
                        ) {
                            Box(contentAlignment = Alignment.Center, modifier = Modifier.padding(horizontal = 14.dp)) {
                                Text("END", fontFamily = RubikFontFamily, fontWeight = FontWeight.Black, fontSize = 13.sp, color = PureWhite)
                            }
                        }
                    }
                    Spacer(Modifier.height(10.dp))
                    LinearProgressIndicator(
                        progress = { progress },
                        color = PicoMagenta,
                        trackColor = themeColors.panelBg,
                        modifier = Modifier
                            .fillMaxWidth()
                            .height(12.dp)
                            .clip(RoundedCornerShape(50))
                    )
                }

                Surface(
                    shape = RoundedCornerShape(30.dp),
                    color = themeColors.panelBg,
                    border = BorderStroke(5.dp, themeColors.borderInk),
                    modifier = Modifier.fillMaxWidth().padding(horizontal = 8.dp)
                ) {
                    Text(
                        text = state.currentWord.uppercase(),
                        fontFamily = RubikFontFamily,
                        fontWeight = FontWeight.Black,
                        fontSize = 36.sp,
                        lineHeight = 42.sp,
                        color = themeColors.primaryText,
                        textAlign = TextAlign.Center,
                        modifier = Modifier.padding(horizontal = 24.dp, vertical = 42.dp)
                    )
                }

                DeepGameMascot(
                    kind = MascotKind.MIME_CLAPPER,
                    mood = if (state.secondsRemaining <= 10) MascotMood.ALERT else MascotMood.NEUTRAL,
                    tensionLevel = charadesTension,
                    size = 64.dp
                )

                VoiceRefereeMicBar(
                    controller = charadesVoiceController,
                    onManualBuzz = {
                        audio.playSfx(SfxKind.BUZZER_BOOM)
                        onPass()
                    },
                    hapticsEnabled = hapticsEnabled
                )
            }
        }
    } else {
        AnimatedGradientBackdrop(
            topColor = PicoGold.copy(alpha = if (themeColors.isDark) 0.32f else 0.72f),
            bottomColor = themeColors.stageBg,
            celebrating = state.phase == CharadesPhase.GAME_OVER || (state.phase == CharadesPhase.TURN_SUMMARY && state.turnGotCount > 0)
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
                    buttonContainerColor = PicoMagenta,
                    centerContent = {
                        Surface(
                            shape = RoundedCornerShape(50),
                            color = themeColors.panelBg,
                            border = BorderStroke(2.5.dp, themeColors.borderInk)
                        ) {
                            Text(
                                text = "ROUND ${state.roundNumber} OF ${state.maxRounds}",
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
                            iconKind = StickerIconKind.SETTINGS_GEAR,
                            contentDescription = "Game Settings",
                            onClick = { showSettingsSheet = true },
                            containerColor = PicoCobalt,
                            hapticsEnabled = hapticsEnabled,
                            testTag = "charades_settings_button"
                        )
                        Spacer(Modifier.width(8.dp))
                        StickerIconButton(
                            iconKind = StickerIconKind.HELP_QUESTION,
                            contentDescription = "How to Play",
                            onClick = { showTutorial = true },
                            containerColor = PicoGold,
                            hapticsEnabled = hapticsEnabled
                        )
                    }
                )

                Column(
                    modifier = Modifier.weight(1f).fillMaxWidth().verticalScroll(rememberScrollState()),
                    horizontalAlignment = Alignment.CenterHorizontally,
                    verticalArrangement = Arrangement.Center
                ) {
                    DeepGameMascot(
                        kind = MascotKind.MIME_CLAPPER,
                        mood = if (state.phase == CharadesPhase.TURN_SUMMARY && state.turnGotCount > 0) MascotMood.CELEBRATING else MascotMood.NEUTRAL,
                        size = 82.dp,
                        animate = true
                    )
                    Spacer(Modifier.height(14.dp))

                    when (state.phase) {
                        CharadesPhase.READY_TURN -> {
                            Text("NEXT ACTOR", fontFamily = RubikFontFamily, fontWeight = FontWeight.Black, fontSize = 14.sp, color = themeColors.primaryText)
                            Spacer(Modifier.height(6.dp))
                            DoubleOutlinedStickerText(text = state.activeActor?.name?.uppercase() ?: "ACTOR", fontSize = 34.sp, fillColor = PicoTangerine)
                            Spacer(Modifier.height(10.dp))
                            Text("Tap Left half = PASS  •  Tap Right half = GOT IT", fontFamily = NunitoFontFamily, fontWeight = FontWeight.Bold, fontSize = 14.sp, color = themeColors.secondaryText, textAlign = TextAlign.Center)
                            Spacer(Modifier.height(22.dp))
                            ChunkyPillButton(
                                text = "START ${state.timerSeconds}s TURN",
                                onClick = onBeginTurn,
                                containerColor = PicoLime,
                                lipColor = themeColors.borderInk,
                                contentColor = JetInk,
                                stickerIcon = StickerIconKind.PLAY_TRIANGLE,
                                height = 64.dp,
                                fontSize = 20.sp,
                                hapticsEnabled = hapticsEnabled,
                                modifier = Modifier.fillMaxWidth(),
                                testTag = "charades_begin_turn"
                            )
                        }

                        CharadesPhase.TURN_SUMMARY -> {
                            DoubleOutlinedStickerText(text = "+${state.turnGotCount} POINTS!", fontSize = 34.sp, fillColor = PicoLime)
                            Spacer(Modifier.height(12.dp))
                            if (state.turnGotWords.isNotEmpty()) {
                                ArcadePanelCard(
                                    containerColor = themeColors.panelBg,
                                    cornerRadius = 18.dp,
                                    lipHeight = 4.dp,
                                    modifier = Modifier.fillMaxWidth()
                                ) {
                                    Text(
                                        text = "Guessed: " + state.turnGotWords.joinToString(", "),
                                        fontFamily = NunitoFontFamily,
                                        fontWeight = FontWeight.Bold,
                                        fontSize = 14.sp,
                                        color = themeColors.primaryText,
                                        modifier = Modifier.fillMaxWidth().padding(16.dp)
                                    )
                                }
                            }
                            Spacer(Modifier.height(20.dp))
                            ChunkyPillButton(
                                text = "NEXT PLAYER",
                                onClick = onNextTurn,
                                containerColor = PicoLime,
                                lipColor = themeColors.borderInk,
                                contentColor = JetInk,
                                stickerIcon = StickerIconKind.PLAY_TRIANGLE,
                                height = 60.dp,
                                fontSize = 18.sp,
                                hapticsEnabled = hapticsEnabled,
                                modifier = Modifier.fillMaxWidth(),
                                testTag = "charades_next_turn"
                            )
                        }

                        CharadesPhase.GAME_OVER -> {
                            val champ = state.players.maxByOrNull { state.scoresByPlayerId[it.id] ?: 0 }
                            DoubleOutlinedStickerText(text = "${champ?.name?.uppercase() ?: "TEAM"} WINS!", fontSize = 32.sp, fillColor = PicoGold)
                            Spacer(Modifier.height(14.dp))
                            state.players.sortedByDescending { state.scoresByPlayerId[it.id] ?: 0 }.forEachIndexed { idx, p ->
                                ArcadePanelCard(
                                    containerColor = if (idx == 0) PicoGold else themeColors.panelBg,
                                    cornerRadius = 14.dp,
                                    lipHeight = 4.dp,
                                    modifier = Modifier.fillMaxWidth().padding(vertical = 4.dp)
                                ) {
                                    Row(modifier = Modifier.fillMaxWidth().padding(horizontal = 16.dp, vertical = 12.dp), horizontalArrangement = Arrangement.SpaceBetween) {
                                        Text(p.name, fontFamily = RubikFontFamily, fontWeight = FontWeight.Black, color = if (idx == 0) JetInk else themeColors.primaryText)
                                        Text("${state.scoresByPlayerId[p.id] ?: 0} pts", fontFamily = RubikFontFamily, fontWeight = FontWeight.Black, color = if (idx == 0) JetInk else themeColors.primaryText)
                                    }
                                }
                            }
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
                                modifier = Modifier.fillMaxWidth()
                            )
                        }

                        CharadesPhase.ACTIVE_TURN -> Unit
                    }
                }
            }
        }
    }

    if (showSettingsSheet) {
        InGameLoserSettingsSheet(
            mode = MainGameMode.CHARADES,
            hapticsEnabled = hapticsEnabled,
            onDismiss = { showSettingsSheet = false }
        )
    }
    if (showConsequenceRoulette) {
        LoserConsequenceRouletteSheet(
            loserLabel = consequenceLoserLabel,
            mascot = MascotKind.MIME_CLAPPER,
            doneButtonText = "DONE",
            hapticsEnabled = hapticsEnabled,
            onDone = { showConsequenceRoulette = false }
        )
    }
    if (showTutorial) InGameTutorialDialog(MainGameMode.CHARADES, hapticsEnabled) { showTutorial = false }
    if (showExitDialog) ConfirmExitGameDialog({ showExitDialog = false }) { showExitDialog = false; onExitToMenu() }
}
