package com.example.ui.screens

import android.graphics.Bitmap
import android.net.Uri
import androidx.activity.compose.BackHandler
import androidx.camera.view.PreviewView
import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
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
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.safeDrawing
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.layout.windowInsetsPadding
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.lazy.itemsIndexed
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.Cameraswitch
import androidx.compose.material.icons.rounded.QuestionMark
import androidx.compose.material.icons.rounded.Settings
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.minimumInteractiveComponentSize
import androidx.compose.runtime.Composable
import androidx.compose.runtime.DisposableEffect
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.geometry.CornerRadius
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Rect
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.BlendMode
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.CompositingStrategy
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.StrokeJoin
import androidx.compose.ui.graphics.asImageBitmap
import androidx.compose.ui.graphics.drawscope.DrawScope
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.hapticfeedback.HapticFeedbackType
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.LocalHapticFeedback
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
import com.example.referee.CameraPoseFaceRefereeSurface
import com.example.referee.CameraRefereeMode
import com.example.referee.CameraVisionVerdict
import com.example.referee.ModeRefereeBadge
import com.example.data.PlayerGroupWithPlayers
import com.example.ui.components.AnimatedGradientBackdrop
import com.example.ui.components.CameraPartyPreviewSurface
import com.example.ui.components.ComicSunburstBackground
import com.example.ui.components.DeepGameMascot
import com.example.ui.components.DoubleOutlinedStickerText
import com.example.ui.components.FullBleedTopBar
import com.example.ui.components.GlassIconButton
import com.example.ui.components.InGameLoserSettingsSheet
import com.example.ui.components.InGameTutorialDialog
import com.example.ui.components.LocalLoserConsequences
import com.example.ui.components.LoserConsequenceRouletteSheet
import com.example.ui.components.MascotKind
import com.example.ui.components.MascotMood
import com.example.ui.components.PicoboomBackButton
import com.example.ui.components.PicoboomDisplayText
import com.example.ui.components.PicoboomLookAwayDrawer
import com.example.ui.components.PicoboomQuitSheet
import com.example.ui.components.PicoboomSolidPillButton
import com.example.ui.components.PlayerAvatar
import com.example.ui.components.PreGameLoserConsequenceCard
import com.example.ui.components.StickerIconButton
import com.example.ui.components.StickerIconKind
import com.example.ui.components.captureBitmapFromPreview
import com.example.ui.components.rememberCameraPartySoundPlayer
import com.example.ui.theme.JetInk
import com.example.ui.theme.PicoCobalt
import com.example.ui.theme.PicoElectricGreen
import com.example.ui.theme.PicoGold
import com.example.ui.theme.PicoMagenta
import com.example.ui.theme.PicoViolet
import com.example.ui.theme.PicoboomTheme
import com.example.ui.theme.PureBlack
import com.example.ui.theme.PureWhite
import com.example.ui.theme.RichInk
import com.example.ui.theme.UiSansFontFamily
import com.example.viewmodel.HoleInWallPhase
import com.example.viewmodel.HoleInWallSessionState
import com.example.viewmodel.MainGameMode
import com.example.viewmodel.WallCutoutKind
import kotlinx.coroutines.delay
import kotlinx.coroutines.launch

@Composable
fun HoleInWallSetupScreen(
    groups: List<PlayerGroupWithPlayers>,
    selectedGroupId: String?,
    initialIncludeDuoPoses: Boolean,
    hapticsEnabled: Boolean,
    onBack: () -> Unit,
    onSelectGroup: (String) -> Unit,
    onAddPlayer: (groupId: String, name: String, photoUri: Uri?) -> Unit,
    onStartGame: (roundsPerPlayer: Int, countdownSeconds: Int, includeDuoPoses: Boolean) -> Unit
) {
    val themeColors = PicoboomTheme.colors
    val activeGroup = groups.find { it.group.id == selectedGroupId } ?: groups.firstOrNull()
    val canStart = (activeGroup?.players?.size ?: 0) >= 2
    var roundsPerPlayer by remember { mutableIntStateOf(2) }
    var countdownSeconds by remember { mutableIntStateOf(5) }
    var includeDuoPoses by remember(initialIncludeDuoPoses) { mutableStateOf(initialIncludeDuoPoses) }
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
                PicoboomBackButton(
                    onClick = onBack,
                    hapticsEnabled = hapticsEnabled,
                    testTag = "hole_wall_setup_back"
                )
                DoubleOutlinedStickerText(
                    text = "HOLE IN WALL",
                    fontSize = 22.sp,
                    fillColor = PicoCobalt
                )
                Row(
                    horizontalArrangement = Arrangement.spacedBy(8.dp),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    HeaderMuteButton(sizeDp = 42)
                    StickerIconButton(
                        iconKind = StickerIconKind.ADD_PLUS,
                        contentDescription = "Add Player",
                        onClick = { showAddPlayerDialog = true },
                        containerColor = PicoElectricGreen,
                        hapticsEnabled = hapticsEnabled,
                        testTag = "hole_wall_add_player"
                    )
                }
            }

            Spacer(Modifier.height(10.dp))

            LazyColumn(
                modifier = Modifier
                    .weight(1f)
                    .fillMaxWidth(),
                verticalArrangement = Arrangement.spacedBy(14.dp)
            ) {
                item {
                    Box(
                        modifier = Modifier.fillMaxWidth(),
                        contentAlignment = Alignment.Center
                    ) {
                        DeepGameMascot(
                            kind = MascotKind.WALL_DANCER,
                            mood = MascotMood.NEUTRAL,
                            size = 76.dp
                        )
                    }
                }
                item {
                    Text(
                        text = "PLAYER CIRCLE",
                        fontFamily = UiSansFontFamily,
                        fontWeight = FontWeight.ExtraBold,
                        fontSize = 13.sp,
                        color = themeColors.secondaryText
                    )
                    Spacer(Modifier.height(8.dp))
                    LazyRow(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                        items(groups, key = { it.group.id }) { gw ->
                            val selected = gw.group.id == activeGroup?.group?.id
                            Surface(
                                onClick = { onSelectGroup(gw.group.id) },
                                shape = RoundedCornerShape(50),
                                color = if (selected) PicoCobalt else themeColors.surfaceCard,
                                border = BorderStroke(1.5.dp, if (selected) PicoCobalt else themeColors.subtleBorder),
                                modifier = Modifier
                                    .minimumInteractiveComponentSize()
                                    .height(48.dp)
                            ) {
                                Box(
                                    contentAlignment = Alignment.Center,
                                    modifier = Modifier.padding(horizontal = 18.dp)
                                ) {
                                    Text(
                                        text = "${gw.group.name} (${gw.players.size})",
                                        fontFamily = UiSansFontFamily,
                                        fontWeight = FontWeight.Bold,
                                        color = if (selected) PureWhite else themeColors.primaryText
                                    )
                                }
                            }
                        }
                    }
                }

                item {
                    Text(
                        text = "POSE COUNTDOWN",
                        fontFamily = UiSansFontFamily,
                        fontWeight = FontWeight.ExtraBold,
                        fontSize = 13.sp,
                        color = themeColors.secondaryText
                    )
                    Spacer(Modifier.height(8.dp))
                    Row(horizontalArrangement = Arrangement.spacedBy(10.dp)) {
                        listOf(5 to "5s SNAP!", 7 to "7s Classic").forEach { (secs, label) ->
                            val selected = countdownSeconds == secs
                            Surface(
                                onClick = { countdownSeconds = secs },
                                shape = RoundedCornerShape(50),
                                color = if (selected) PicoGold else themeColors.surfaceCard,
                                border = BorderStroke(1.5.dp, if (selected) PicoGold else themeColors.subtleBorder),
                                modifier = Modifier
                                    .weight(1f)
                                    .minimumInteractiveComponentSize()
                                    .height(48.dp)
                            ) {
                                Box(contentAlignment = Alignment.Center) {
                                    Text(
                                        text = label,
                                        fontFamily = UiSansFontFamily,
                                        fontWeight = FontWeight.Bold,
                                        fontSize = 14.sp,
                                        color = if (selected) RichInk else themeColors.primaryText
                                    )
                                }
                            }
                        }
                    }
                }

                item {
                    Text(
                        text = "WALL SILHOUETTES",
                        fontFamily = UiSansFontFamily,
                        fontWeight = FontWeight.ExtraBold,
                        fontSize = 13.sp,
                        color = themeColors.secondaryText
                    )
                    Spacer(Modifier.height(8.dp))
                    Row(horizontalArrangement = Arrangement.spacedBy(10.dp)) {
                        listOf(true to "Solo + Duo Poses", false to "Solo Poses Only").forEach { (duo, label) ->
                            val selected = includeDuoPoses == duo
                            Surface(
                                onClick = { includeDuoPoses = duo },
                                shape = RoundedCornerShape(50),
                                color = if (selected) PicoViolet else themeColors.surfaceCard,
                                border = BorderStroke(1.5.dp, if (selected) PicoViolet else themeColors.subtleBorder),
                                modifier = Modifier
                                    .weight(1f)
                                    .minimumInteractiveComponentSize()
                                    .height(48.dp)
                            ) {
                                Box(contentAlignment = Alignment.Center) {
                                    Text(
                                        text = label,
                                        fontFamily = UiSansFontFamily,
                                        fontWeight = FontWeight.Bold,
                                        fontSize = 13.sp,
                                        color = if (selected) PureWhite else themeColors.primaryText
                                    )
                                }
                            }
                        }
                    }
                }

                item {
                    Text(
                        text = "ROUNDS PER PLAYER",
                        fontFamily = UiSansFontFamily,
                        fontWeight = FontWeight.ExtraBold,
                        fontSize = 13.sp,
                        color = themeColors.secondaryText
                    )
                    Spacer(Modifier.height(8.dp))
                    Row(horizontalArrangement = Arrangement.spacedBy(10.dp)) {
                        listOf(1 to "1 Round", 2 to "2 Rounds", 3 to "3 Rounds").forEach { (r, label) ->
                            val selected = roundsPerPlayer == r
                            Surface(
                                onClick = { roundsPerPlayer = r },
                                shape = RoundedCornerShape(50),
                                color = if (selected) PicoCobalt else themeColors.surfaceCard,
                                border = BorderStroke(1.5.dp, if (selected) PicoCobalt else themeColors.subtleBorder),
                                modifier = Modifier
                                    .weight(1f)
                                    .minimumInteractiveComponentSize()
                                    .height(48.dp)
                            ) {
                                Box(contentAlignment = Alignment.Center) {
                                    Text(
                                        text = label,
                                        fontFamily = UiSansFontFamily,
                                        fontWeight = FontWeight.Bold,
                                        fontSize = 13.sp,
                                        color = if (selected) PureWhite else themeColors.primaryText
                                    )
                                }
                            }
                        }
                    }
                }

                item {
                    PreGameLoserConsequenceCard(hapticsEnabled = hapticsEnabled)
                }

                item {
                    Text(
                        text = "PLAYERS (${activeGroup?.players?.size ?: 0})",
                        fontFamily = UiSansFontFamily,
                        fontWeight = FontWeight.ExtraBold,
                        fontSize = 13.sp,
                        color = themeColors.secondaryText
                    )
                    Spacer(Modifier.height(8.dp))
                    LazyRow(horizontalArrangement = Arrangement.spacedBy(12.dp)) {
                        items(activeGroup?.players.orEmpty(), key = { it.id }) { p ->
                            Column(horizontalAlignment = Alignment.CenterHorizontally) {
                                PlayerAvatar(p.name, p.photoDataUrl, size = 50.dp)
                                Spacer(Modifier.height(4.dp))
                                Text(
                                    text = p.name,
                                    fontFamily = UiSansFontFamily,
                                    fontWeight = FontWeight.Bold,
                                    fontSize = 12.sp,
                                    color = themeColors.primaryText,
                                    maxLines = 1,
                                    overflow = TextOverflow.Ellipsis
                                )
                            }
                        }
                    }
                }
            }

            Spacer(Modifier.height(12.dp))
            PicoboomSolidPillButton(
                text = if (canStart) "Start Hole in Wall" else "Need 2+ Players",
                onClick = { onStartGame(roundsPerPlayer, countdownSeconds, includeDuoPoses) },
                enabled = canStart,
                containerColor = PicoElectricGreen,
                contentColor = PureWhite,
                leadingIcon = StickerIconKind.CAMERA_SNAP,
                height = 58.dp,
                fontSize = 18.sp,
                hapticsEnabled = hapticsEnabled,
                modifier = Modifier
                    .fillMaxWidth()
                    .navigationBarsPadding(),
                testTag = "hole_wall_start_button"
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
fun HoleInWallPlayScreen(
    state: HoleInWallSessionState,
    soundEnabled: Boolean,
    hapticsEnabled: Boolean,
    onBeginCountdown: () -> Unit,
    onToggleCamera: () -> Unit,
    onEnableFallback: () -> Unit,
    onFreezeFrame: (Bitmap?) -> Unit,
    onCastVote: (passed: Boolean) -> Unit,
    onNextTurn: () -> Unit,
    onPlayAgain: () -> Unit,
    onExitToMenu: () -> Unit
) {
    val view = LocalView.current
    DisposableEffect(view) {
        view.keepScreenOn = true
        onDispose { view.keepScreenOn = false }
    }

    val haptic = LocalHapticFeedback.current
    val soundPlayer = rememberCameraPartySoundPlayer(enabled = soundEnabled)
    val loserConsequences = LocalLoserConsequences.current
    val scope = rememberCoroutineScope()

    var showExitSheet by remember { mutableStateOf(false) }
    var showTutorial by remember { mutableStateOf(false) }
    var showSettingsSheet by remember { mutableStateOf(false) }
    var showConsequenceRoulette by remember { mutableStateOf(false) }
    var rouletteTargetName by remember { mutableStateOf("") }
    var rouletteShownForSession by remember { mutableStateOf(false) }
    var showFlashOverlay by remember { mutableStateOf(false) }
    var previewViewRef by remember { mutableStateOf<PreviewView?>(null) }

    var countdown by remember(state.currentTurnIndex, state.phase) {
        mutableIntStateOf(state.countdownSeconds)
    }

    fun triggerWallFreezeSnap() {
        if (state.phase != HoleInWallPhase.POSING_COUNTDOWN) return
        scope.launch {
            showFlashOverlay = true
            soundPlayer.playShutterSnap()
            if (hapticsEnabled) {
                haptic.performHapticFeedback(HapticFeedbackType.LongPress)
            }
            val bitmap = if (!state.fallbackMode) {
                captureBitmapFromPreview(previewViewRef, maxDimension = 720)
            } else null
            delay(120L)
            showFlashOverlay = false
            onFreezeFrame(bitmap)
        }
    }

    LaunchedEffect(state.phase, state.currentTurnIndex) {
        if (state.phase == HoleInWallPhase.POSING_COUNTDOWN) {
            countdown = state.countdownSeconds
            while (countdown > 0) {
                soundPlayer.playCountdownBeep(finalBeep = false)
                if (hapticsEnabled) {
                    haptic.performHapticFeedback(HapticFeedbackType.TextHandleMove)
                }
                delay(1000L)
                countdown--
            }
            soundPlayer.playCountdownBeep(finalBeep = true)
            triggerWallFreezeSnap()
        }
    }

    val rankedPlayers = remember(state.players, state.passedByPlayerId, state.crashedByPlayerId) {
        state.players.sortedWith(
            compareByDescending<com.example.data.PlayerEntity> { state.passedByPlayerId[it.id] ?: 0 }
                .thenBy { state.crashedByPlayerId[it.id] ?: 0 }
        )
    }
    val overallLoser = rankedPlayers.lastOrNull()
    val audio = LocalPartyAudio.current
    val poseTension = if (state.phase == HoleInWallPhase.POSING_COUNTDOWN && state.countdownSeconds > 0) {
        ((state.countdownSeconds - countdown).toFloat() / state.countdownSeconds.toFloat()).coerceIn(0f, 1f)
    } else 0f

    PartyAudioEffect(
        mood = when (state.phase) {
            HoleInWallPhase.POSING_COUNTDOWN -> AudioMood.TENSION_FAST
            HoleInWallPhase.SCOREBOARD -> AudioMood.VICTORY_FANFARE
            else -> AudioMood.ARCADE_ENERGETIC
        },
        tensionLevel = poseTension
    )

    var scoreboardCelebrated by remember { mutableStateOf(false) }
    LaunchedEffect(state.phase, loserConsequences.enabled) {
        if (state.phase == HoleInWallPhase.SCOREBOARD) {
            if (!scoreboardCelebrated) {
                scoreboardCelebrated = true
                soundPlayer.playVictoryChime()
            }
            if (loserConsequences.enabled &&
                !rouletteShownForSession &&
                state.players.size >= 2 &&
                overallLoser != null
            ) {
                rouletteShownForSession = true
                rouletteTargetName = overallLoser.name
                showConsequenceRoulette = true
            }
        }
    }

    BackHandler { showExitSheet = true }

    Box(modifier = Modifier.fillMaxSize()) {
        when (state.phase) {
            HoleInWallPhase.READY_SHIELD -> {
                val player = state.currentPlayer
                AnimatedGradientBackdrop(
                    topColor = state.currentPose.wallColor,
                    bottomColor = state.currentPose.wallColor
                ) {
                    Column(
                        modifier = Modifier
                            .fillMaxSize()
                            .windowInsetsPadding(WindowInsets.safeDrawing),
                        horizontalAlignment = Alignment.CenterHorizontally
                    ) {
                        Box(
                            modifier = Modifier
                                .fillMaxWidth()
                                .widthIn(max = 580.dp)
                                .padding(horizontal = 16.dp, vertical = 10.dp)
                        ) {
                            FullBleedTopBar(
                                onExit = { showExitSheet = true },
                                centerContent = {
                                    Surface(
                                        shape = RoundedCornerShape(50),
                                        color = PureBlack.copy(alpha = 0.28f)
                                    ) {
                                        Text(
                                            text = "Round ${state.currentRoundNumber} • Wall ${state.currentTurnIndex + 1}/${state.totalTurns}",
                                            fontFamily = UiSansFontFamily,
                                            fontWeight = FontWeight.Bold,
                                            fontSize = 13.sp,
                                            color = PureWhite,
                                            modifier = Modifier.padding(horizontal = 14.dp, vertical = 7.dp)
                                        )
                                    }
                                },
                                rightActions = {
                                    GlassIconButton(
                                        icon = Icons.Rounded.QuestionMark,
                                        contentDescription = "How to play",
                                        onClick = { showTutorial = true },
                                        testTag = "hole_wall_help"
                                    )
                                    GlassIconButton(
                                        icon = Icons.Rounded.Settings,
                                        contentDescription = "Settings",
                                        onClick = { showSettingsSheet = true },
                                        testTag = "hole_wall_settings"
                                    )
                                }
                            )
                        }

                        Column(
                            modifier = Modifier
                                .weight(1f)
                                .padding(horizontal = 24.dp),
                            horizontalAlignment = Alignment.CenterHorizontally,
                            verticalArrangement = Arrangement.Center
                        ) {
                            DeepGameMascot(
                                kind = MascotKind.WALL_DANCER,
                                mood = MascotMood.NEUTRAL,
                                size = 96.dp
                            )
                            Spacer(Modifier.height(14.dp))
                            Surface(
                                shape = RoundedCornerShape(50),
                                color = PureBlack.copy(alpha = 0.30f)
                            ) {
                                Text(
                                    text = "INCOMING WALL: ${state.currentPose.title.uppercase()}",
                                    fontFamily = UiSansFontFamily,
                                    fontWeight = FontWeight.ExtraBold,
                                    fontSize = 14.sp,
                                    color = PureWhite,
                                    modifier = Modifier.padding(horizontal = 18.dp, vertical = 8.dp)
                                )
                            }
                        }

                        PicoboomLookAwayDrawer(
                            mascot = MascotKind.WALL_DANCER,
                            headline = "WALL INCOMING!",
                            subtitle = "${player?.name ?: "Next Player"} — fit inside ${state.currentPose.title}",
                            playerName = player?.name,
                            playerPhoto = player?.photoDataUrl.orEmpty(),
                            primaryButtonText = "STRIKE A POSE (${state.countdownSeconds}s)",
                            primaryButtonColor = PicoElectricGreen,
                            primaryStickerIcon = StickerIconKind.CAMERA_SNAP,
                            onPrimaryClick = onBeginCountdown,
                            hapticsEnabled = hapticsEnabled,
                            testTag = "hole_wall_ready_btn"
                        )
                    }
                }
            }

            HoleInWallPhase.POSING_COUNTDOWN,
            HoleInWallPhase.FREEZE_VOTE -> {
                val isCounting = state.phase == HoleInWallPhase.POSING_COUNTDOWN
                Column(
                    modifier = Modifier
                        .fillMaxSize()
                        .background(PureBlack)
                        .windowInsetsPadding(WindowInsets.safeDrawing)
                        .padding(horizontal = 16.dp, vertical = 10.dp),
                    horizontalAlignment = Alignment.CenterHorizontally
                ) {
                    FullBleedTopBar(
                        onExit = { showExitSheet = true },
                        centerContent = {
                            Surface(
                                shape = RoundedCornerShape(50),
                                color = if (isCounting) PicoMagenta else state.currentPose.wallColor
                            ) {
                                Text(
                                    text = if (isCounting) {
                                        "${state.currentPose.title} • ${if (countdown > 0) "$countdown..." else "SNAP!"}"
                                    } else {
                                        "GROUP VOTE: DID ${state.currentPlayer?.name?.uppercase() ?: "THEY"} FIT?"
                                    },
                                    fontFamily = UiSansFontFamily,
                                    fontWeight = FontWeight.ExtraBold,
                                    fontSize = 13.sp,
                                    color = PureWhite,
                                    maxLines = 1,
                                    overflow = TextOverflow.Ellipsis,
                                    modifier = Modifier.padding(horizontal = 14.dp, vertical = 7.dp)
                                )
                            }
                        },
                        rightActions = {
                            if (isCounting && !state.fallbackMode) {
                                GlassIconButton(
                                    icon = Icons.Rounded.Cameraswitch,
                                    contentDescription = "Switch camera",
                                    onClick = onToggleCamera,
                                    testTag = "hole_wall_flip_camera"
                                )
                            }
                            GlassIconButton(
                                icon = Icons.Rounded.Settings,
                                contentDescription = "Settings",
                                onClick = { showSettingsSheet = true },
                                testTag = "hole_wall_settings"
                            )
                        }
                    )

                    // Pose Instruction Strip
                    Text(
                        text = state.currentPose.instruction,
                        fontFamily = UiSansFontFamily,
                        fontWeight = FontWeight.Bold,
                        fontSize = 14.sp,
                        color = PureWhite.copy(alpha = 0.88f),
                        textAlign = TextAlign.Center,
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(horizontal = 12.dp, vertical = 6.dp)
                    )

                    // Camera / Frozen Snapshot Stage WITH Transparent Wall Silhouette Cutout Overlay
                    var poseVerdict by remember { mutableStateOf(CameraVisionVerdict()) }
                    Box(
                        modifier = Modifier
                            .weight(1f)
                            .fillMaxWidth()
                            .widthIn(max = 540.dp)
                            .clip(RoundedCornerShape(28.dp))
                            .background(Color(0xFF101014)),
                        contentAlignment = Alignment.Center
                    ) {
                        if (isCounting) {
                            if (!state.fallbackMode) {
                                CameraPoseFaceRefereeSurface(
                                    mode = CameraRefereeMode.POSE_SILHOUETTE,
                                    active = true,
                                    useFrontCamera = state.useFrontCamera,
                                    poseTitle = state.currentPose.title,
                                    onVerdict = { poseVerdict = it },
                                    onSwitchToNoCamera = onEnableFallback,
                                    accentColor = state.currentPose.wallColor,
                                    hapticsEnabled = hapticsEnabled,
                                    onPreviewViewReady = { pv -> previewViewRef = pv },
                                    modifier = Modifier.fillMaxSize()
                                )
                            } else {
                                FallbackPoseStage(
                                    poseTitle = state.currentPose.title,
                                    playerName = state.currentPlayer?.name ?: "Player",
                                    frozen = false
                                )
                            }
                        } else {
                            val frozen = state.frozenBitmap
                            if (frozen != null) {
                                Image(
                                    bitmap = frozen.asImageBitmap(),
                                    contentDescription = "Freeze frame inside wall cutout",
                                    contentScale = ContentScale.Crop,
                                    modifier = Modifier.fillMaxSize()
                                )
                            } else {
                                FallbackPoseStage(
                                    poseTitle = state.currentPose.title,
                                    playerName = state.currentPlayer?.name ?: "Player",
                                    frozen = true
                                )
                            }
                        }

                        // Bright Colored Wall Overlay with Transparent Cutout Silhouette
                        if (!state.fallbackMode || !isCounting) {
                            WallCutoutOverlayCanvas(
                                wallColor = state.currentPose.wallColor,
                                cutoutKind = state.currentPose.kind,
                                modifier = Modifier.fillMaxSize()
                            )
                        }

                        // Live reactive WALL_DANCER Mascot companion in top-right corner
                        DeepGameMascot(
                            kind = MascotKind.WALL_DANCER,
                            mood = when {
                                isCounting || state.lastVotePassed == false -> MascotMood.ALERT
                                state.lastVotePassed == true -> MascotMood.CELEBRATING
                                else -> MascotMood.NEUTRAL
                            },
                            tensionLevel = poseTension,
                            size = 68.dp,
                            modifier = Modifier
                                .align(Alignment.TopEnd)
                                .padding(top = 12.dp, end = 12.dp)
                        )

                        // Giant Countdown Badge during countdown
                        if (isCounting) {
                            PicoboomDisplayText(
                                text = if (countdown > 0) "$countdown" else "SNAP!",
                                fontSize = if (countdown > 0) 76.sp else 52.sp,
                                fillColor = PicoGold,
                                outlineColor = JetInk,
                                strokeDp = 12.dp,
                                shadowOffsetDp = 4.dp,
                                modifier = Modifier
                                    .align(Alignment.TopCenter)
                                    .padding(top = 18.dp)
                            )
                            if (!state.fallbackMode && poseVerdict.poseDetected) {
                                Surface(
                                    shape = RoundedCornerShape(999.dp),
                                    color = if (poseVerdict.poseAlignmentPercent >= 75) PicoElectricGreen else PicoCobalt,
                                    border = BorderStroke(2.5.dp, PureWhite),
                                    modifier = Modifier
                                        .align(Alignment.BottomCenter)
                                        .padding(bottom = 14.dp)
                                ) {
                                    Text(
                                        text = "ML KIT POSE: ${poseVerdict.poseAlignmentPercent}% • ${poseVerdict.statusLabel}",
                                        fontFamily = UiSansFontFamily,
                                        fontWeight = FontWeight.ExtraBold,
                                        fontSize = 12.sp,
                                        color = PureWhite,
                                        modifier = Modifier.padding(horizontal = 14.dp, vertical = 6.dp)
                                    )
                                }
                            }
                        } else if (state.lastVotePassed != null) {
                            val passed = state.lastVotePassed == true
                            Surface(
                                shape = RoundedCornerShape(50),
                                color = if (passed) PicoElectricGreen else PicoMagenta,
                                border = BorderStroke(3.dp, PureWhite),
                                modifier = Modifier
                                    .align(Alignment.BottomCenter)
                                    .padding(bottom = 18.dp)
                            ) {
                                Text(
                                    text = if (passed) "✓ PASSED! +1 PT" else "✕ CRASHED!",
                                    fontFamily = UiSansFontFamily,
                                    fontWeight = FontWeight.ExtraBold,
                                    fontSize = 18.sp,
                                    color = PureWhite,
                                    modifier = Modifier.padding(horizontal = 24.dp, vertical = 10.dp)
                                )
                            }
                        }
                    }

                    Spacer(Modifier.height(12.dp))

                    // Bottom Action Bar
                    Box(
                        modifier = Modifier
                            .fillMaxWidth()
                            .widthIn(max = 540.dp)
                            .navigationBarsPadding()
                    ) {
                        if (isCounting) {
                            PicoboomSolidPillButton(
                                text = "SNAP NOW!",
                                onClick = { triggerWallFreezeSnap() },
                                containerColor = PicoGold,
                                contentColor = RichInk,
                                leadingIcon = StickerIconKind.CAMERA_SNAP,
                                height = 58.dp,
                                fontSize = 18.sp,
                                hapticsEnabled = hapticsEnabled,
                                modifier = Modifier.fillMaxWidth(),
                                testTag = "hole_wall_snap_now_btn"
                            )
                        } else if (state.lastVotePassed == null) {
                            Row(
                                modifier = Modifier.fillMaxWidth(),
                                horizontalArrangement = Arrangement.spacedBy(12.dp)
                            ) {
                                PicoboomSolidPillButton(
                                    text = "CRASHED!",
                                    onClick = {
                                        audio.playSfx(SfxKind.BUZZER_BOOM)
                                        onCastVote(false)
                                        if (loserConsequences.enabled) {
                                            rouletteTargetName = state.currentPlayer?.name ?: "Player"
                                            showConsequenceRoulette = true
                                        }
                                    },
                                    containerColor = PicoMagenta,
                                    contentColor = PureWhite,
                                    leadingIcon = StickerIconKind.CLOSE_CROSS,
                                    height = 60.dp,
                                    fontSize = 17.sp,
                                    hapticsEnabled = hapticsEnabled,
                                    modifier = Modifier.weight(1f),
                                    testTag = "hole_wall_vote_crashed"
                                )
                                PicoboomSolidPillButton(
                                    text = "PASSED!",
                                    onClick = {
                                        soundPlayer.playVictoryChime()
                                        onCastVote(true)
                                    },
                                    containerColor = PicoElectricGreen,
                                    contentColor = PureWhite,
                                    leadingIcon = StickerIconKind.CHECK_YES,
                                    height = 60.dp,
                                    fontSize = 17.sp,
                                    hapticsEnabled = hapticsEnabled,
                                    modifier = Modifier.weight(1f),
                                    testTag = "hole_wall_vote_passed"
                                )
                            }
                        } else {
                            val isFinal = state.currentTurnIndex + 1 >= state.totalTurns
                            PicoboomSolidPillButton(
                                text = if (isFinal) "Final Standings" else "Next Player",
                                onClick = onNextTurn,
                                containerColor = PicoElectricGreen,
                                contentColor = PureWhite,
                                leadingIcon = StickerIconKind.FORWARD_ARROW,
                                height = 58.dp,
                                fontSize = 18.sp,
                                hapticsEnabled = hapticsEnabled,
                                modifier = Modifier.fillMaxWidth(),
                                testTag = "hole_wall_next_turn_btn"
                            )
                        }
                    }
                }
            }

            HoleInWallPhase.SCOREBOARD -> {
                AnimatedGradientBackdrop(
                    topColor = PicoCobalt,
                    bottomColor = PicoViolet,
                    celebrating = true
                ) {
                    Column(
                        modifier = Modifier
                            .fillMaxSize()
                            .windowInsetsPadding(WindowInsets.safeDrawing),
                        horizontalAlignment = Alignment.CenterHorizontally
                    ) {
                        Box(
                            modifier = Modifier
                                .fillMaxWidth()
                                .widthIn(max = 580.dp)
                                .padding(horizontal = 16.dp, vertical = 10.dp)
                        ) {
                            FullBleedTopBar(
                                onExit = { showExitSheet = true },
                                centerContent = {
                                    Surface(
                                        shape = RoundedCornerShape(50),
                                        color = PureBlack.copy(alpha = 0.28f)
                                    ) {
                                        Text(
                                            text = "Hole in the Wall Standings",
                                            fontFamily = UiSansFontFamily,
                                            fontWeight = FontWeight.Bold,
                                            fontSize = 13.sp,
                                            color = PureWhite,
                                            modifier = Modifier.padding(horizontal = 14.dp, vertical = 7.dp)
                                        )
                                    }
                                }
                            )
                        }

                        LazyColumn(
                            modifier = Modifier
                                .weight(1f)
                                .fillMaxWidth()
                                .widthIn(max = 560.dp),
                            contentPadding = PaddingValues(horizontal = 20.dp, vertical = 10.dp),
                            verticalArrangement = Arrangement.spacedBy(10.dp),
                            horizontalAlignment = Alignment.CenterHorizontally
                        ) {
                            item {
                                DeepGameMascot(
                                    kind = MascotKind.WALL_DANCER,
                                    mood = MascotMood.CELEBRATING,
                                    size = 92.dp
                                )
                                Spacer(Modifier.height(6.dp))
                                val winner = rankedPlayers.firstOrNull()
                                PicoboomDisplayText(
                                    text = "${winner?.name?.uppercase() ?: "CHAMPS"} RULED!",
                                    fontSize = 28.sp,
                                    fillColor = PicoGold,
                                    outlineColor = JetInk,
                                    strokeDp = 7.dp
                                )
                                Spacer(Modifier.height(10.dp))
                            }

                            itemsIndexed(rankedPlayers, key = { _, p -> p.id }) { idx, player ->
                                val passed = state.passedByPlayerId[player.id] ?: 0
                                val crashed = state.crashedByPlayerId[player.id] ?: 0
                                Surface(
                                    shape = RoundedCornerShape(20.dp),
                                    color = if (idx == 0) PicoGold else Color(0xFF141418),
                                    border = BorderStroke(1.5.dp, PureWhite.copy(alpha = 0.16f)),
                                    modifier = Modifier.fillMaxWidth()
                                ) {
                                    Row(
                                        modifier = Modifier.padding(horizontal = 16.dp, vertical = 12.dp),
                                        verticalAlignment = Alignment.CenterVertically,
                                        horizontalArrangement = Arrangement.spacedBy(12.dp)
                                    ) {
                                        Text(
                                            text = "#${idx + 1}",
                                            fontFamily = UiSansFontFamily,
                                            fontWeight = FontWeight.ExtraBold,
                                            fontSize = 18.sp,
                                            color = if (idx == 0) RichInk else PureWhite
                                        )
                                        PlayerAvatar(player.name, player.photoDataUrl, size = 44.dp)
                                        Column(modifier = Modifier.weight(1f)) {
                                            Text(
                                                text = player.name,
                                                fontFamily = UiSansFontFamily,
                                                fontWeight = FontWeight.Bold,
                                                fontSize = 16.sp,
                                                color = if (idx == 0) RichInk else PureWhite
                                            )
                                            Text(
                                                text = "$passed Passed • $crashed Crashed",
                                                fontFamily = UiSansFontFamily,
                                                fontWeight = FontWeight.Medium,
                                                fontSize = 12.sp,
                                                color = if (idx == 0) RichInk.copy(alpha = 0.78f) else PureWhite.copy(alpha = 0.72f)
                                            )
                                        }
                                        Text(
                                            text = "$passed pts",
                                            fontFamily = UiSansFontFamily,
                                            fontWeight = FontWeight.ExtraBold,
                                            fontSize = 18.sp,
                                            color = if (idx == 0) RichInk else PicoElectricGreen
                                        )
                                    }
                                }
                            }
                        }

                        Column(
                            modifier = Modifier
                                .fillMaxWidth()
                                .widthIn(max = 560.dp)
                                .navigationBarsPadding()
                                .padding(horizontal = 20.dp, vertical = 14.dp),
                            verticalArrangement = Arrangement.spacedBy(10.dp)
                        ) {
                            if (loserConsequences.enabled && overallLoser != null && rankedPlayers.size >= 2) {
                                PicoboomSolidPillButton(
                                    text = "Spin Consequence (${overallLoser.name})",
                                    onClick = {
                                        rouletteTargetName = overallLoser.name
                                        showConsequenceRoulette = true
                                    },
                                    containerColor = PicoMagenta,
                                    contentColor = PureWhite,
                                    leadingIcon = StickerIconKind.REFRESH_SPIN,
                                    height = 52.dp,
                                    fontSize = 15.sp,
                                    hapticsEnabled = hapticsEnabled,
                                    modifier = Modifier.fillMaxWidth(),
                                    testTag = "hole_wall_consequence_btn"
                                )
                            }
                            Row(
                                modifier = Modifier.fillMaxWidth(),
                                horizontalArrangement = Arrangement.spacedBy(10.dp)
                            ) {
                                PicoboomSolidPillButton(
                                    text = "Play Again",
                                    onClick = onPlayAgain,
                                    containerColor = PicoElectricGreen,
                                    contentColor = PureWhite,
                                    leadingIcon = StickerIconKind.REFRESH_SPIN,
                                    height = 56.dp,
                                    fontSize = 16.sp,
                                    hapticsEnabled = hapticsEnabled,
                                    modifier = Modifier.weight(1f),
                                    testTag = "hole_wall_play_again_btn"
                                )
                                PicoboomSolidPillButton(
                                    text = "Games",
                                    onClick = onExitToMenu,
                                    containerColor = PureWhite,
                                    contentColor = RichInk,
                                    height = 56.dp,
                                    fontSize = 16.sp,
                                    hapticsEnabled = hapticsEnabled,
                                    modifier = Modifier.weight(0.75f),
                                    testTag = "hole_wall_exit_games_btn"
                                )
                            }
                        }
                    }
                }
            }
        }

        // Camera Flash Overlay on SNAP!
        AnimatedVisibility(
            visible = showFlashOverlay,
            enter = fadeIn(),
            exit = fadeOut()
        ) {
            Box(
                modifier = Modifier
                    .fillMaxSize()
                    .background(PureWhite.copy(alpha = 0.90f))
            )
        }
    }

    if (showExitSheet) {
        PicoboomQuitSheet(
            onKeepPlaying = { showExitSheet = false },
            onQuit = {
                showExitSheet = false
                onExitToMenu()
            },
            hapticsEnabled = hapticsEnabled
        )
    }

    if (showTutorial) {
        InGameTutorialDialog(
            mode = MainGameMode.HOLE_IN_THE_WALL,
            hapticsEnabled = hapticsEnabled,
            onDismiss = { showTutorial = false }
        )
    }

    if (showSettingsSheet) {
        InGameLoserSettingsSheet(
            mode = MainGameMode.HOLE_IN_THE_WALL,
            hapticsEnabled = hapticsEnabled,
            onDismiss = { showSettingsSheet = false }
        )
    }

    if (showConsequenceRoulette && rouletteTargetName.isNotBlank()) {
        LoserConsequenceRouletteSheet(
            loserLabel = rouletteTargetName,
            mascot = MascotKind.WALL_DANCER,
            hapticsEnabled = hapticsEnabled,
            onDone = { showConsequenceRoulette = false }
        )
    }
}

@Composable
private fun FallbackPoseStage(
    poseTitle: String,
    playerName: String,
    frozen: Boolean
) {
    Column(
        modifier = Modifier
            .fillMaxSize()
            .background(Color(0xFF17171D))
            .padding(24.dp),
        horizontalAlignment = Alignment.CenterHorizontally,
        verticalArrangement = Arrangement.Center
    ) {
        DeepGameMascot(
            kind = MascotKind.WALL_DANCER,
            mood = if (frozen) MascotMood.CELEBRATING else MascotMood.ALERT,
            size = 112.dp
        )
        Spacer(Modifier.height(14.dp))
        Text(
            text = if (frozen) "$playerName'S FREEZE POSE!" else "$playerName: ACT OUT",
            fontFamily = UiSansFontFamily,
            fontWeight = FontWeight.ExtraBold,
            fontSize = 14.sp,
            color = PicoGold
        )
        Spacer(Modifier.height(4.dp))
        Text(
            text = poseTitle.uppercase(),
            fontFamily = UiSansFontFamily,
            fontWeight = FontWeight.ExtraBold,
            fontSize = 22.sp,
            color = PureWhite,
            textAlign = TextAlign.Center
        )
    }
}

/**
 * Draws a bright saturated wall panel with a genuine BlendMode.Clear transparent silhouette
 * hole carved out in the middle so the live front camera feed shines straight through.
 */
@Composable
fun WallCutoutOverlayCanvas(
    wallColor: Color,
    cutoutKind: WallCutoutKind,
    modifier: Modifier = Modifier
) {
    val cutoutPath = remember { Path() }
    Canvas(
        modifier = modifier.graphicsLayer(compositingStrategy = CompositingStrategy.Offscreen)
    ) {
        val w = size.width
        val h = size.height

        // Bright wall surface framing the cutout
        drawRect(
            color = wallColor.copy(alpha = 0.78f),
            topLeft = Offset.Zero,
            size = Size(w, h)
        )

        // Subtle wall brick seams for game-show texture
        val brickColor = PureWhite.copy(alpha = 0.14f)
        for (row in 1..6) {
            val y = h * (row / 7f)
            drawLine(brickColor, Offset(0f, y), Offset(w, y), strokeWidth = 2.5f)
        }

        // Carve out silhouette using BlendMode.Clear
        drawSilhouetteCutout(cutoutKind, Color.Transparent, BlendMode.Clear, extraWidth = 0f, scratchPath = cutoutPath)

        // Crisp black outer rim + white inner rim framing the cutout hole
        drawSilhouetteCutoutOutline(cutoutKind, JetInk, strokeWidth = 10f, scratchPath = cutoutPath)
        drawSilhouetteCutoutOutline(cutoutKind, PureWhite, strokeWidth = 4.5f, scratchPath = cutoutPath)
    }
}

private fun DrawScope.drawSilhouetteCutout(
    kind: WallCutoutKind,
    color: Color,
    blendMode: BlendMode,
    extraWidth: Float,
    scratchPath: Path
) {
    val w = size.width
    val h = size.height
    val cx = w * 0.50f
    val limbStroke = (minOf(w, h) * 0.18f) + extraWidth

    when (kind) {
        WallCutoutKind.STARFISH_JUMP -> {
            // Head
            drawCircle(color, radius = minOf(w, h) * 0.11f, center = Offset(cx, h * 0.25f), blendMode = blendMode)
            // Torso + X limbs
            scratchPath.reset()
            scratchPath.moveTo(cx, h * 0.34f); scratchPath.lineTo(cx, h * 0.62f)
            scratchPath.moveTo(cx, h * 0.42f); scratchPath.lineTo(w * 0.18f, h * 0.24f)
            scratchPath.moveTo(cx, h * 0.42f); scratchPath.lineTo(w * 0.82f, h * 0.24f)
            scratchPath.moveTo(cx, h * 0.60f); scratchPath.lineTo(w * 0.24f, h * 0.88f)
            scratchPath.moveTo(cx, h * 0.60f); scratchPath.lineTo(w * 0.76f, h * 0.88f)
            drawPath(scratchPath, color, style = Stroke(width = limbStroke, cap = StrokeCap.Round, join = StrokeJoin.Round), blendMode = blendMode)
        }
        WallCutoutKind.CROUCH_DUCK -> {
            // Low wide duck tunnel in the lower half of the wall
            drawRoundRect(
                color = color,
                topLeft = Offset(w * 0.22f, h * 0.48f),
                size = Size(w * 0.56f, h * 0.42f),
                cornerRadius = CornerRadius(w * 0.18f, w * 0.18f),
                blendMode = blendMode
            )
            drawCircle(color, radius = minOf(w, h) * 0.12f, center = Offset(cx, h * 0.46f), blendMode = blendMode)
        }
        WallCutoutKind.ONE_LEG_FLAMINGO -> {
            drawCircle(color, radius = minOf(w, h) * 0.11f, center = Offset(cx, h * 0.24f), blendMode = blendMode)
            scratchPath.reset()
            scratchPath.moveTo(cx, h * 0.34f); scratchPath.lineTo(cx, h * 0.62f)
            // Arms arched
            scratchPath.moveTo(cx, h * 0.42f); scratchPath.lineTo(w * 0.24f, h * 0.52f); scratchPath.lineTo(cx - w * 0.04f, h * 0.58f)
            scratchPath.moveTo(cx, h * 0.42f); scratchPath.lineTo(w * 0.76f, h * 0.52f); scratchPath.lineTo(cx + w * 0.04f, h * 0.58f)
            // Standing leg + bent flamingo leg
            scratchPath.moveTo(cx, h * 0.60f); scratchPath.lineTo(cx, h * 0.90f)
            scratchPath.moveTo(cx, h * 0.60f); scratchPath.lineTo(w * 0.72f, h * 0.68f); scratchPath.lineTo(cx + w * 0.06f, h * 0.74f)
            drawPath(scratchPath, color, style = Stroke(width = limbStroke * 0.92f, cap = StrokeCap.Round, join = StrokeJoin.Round), blendMode = blendMode)
        }
        WallCutoutKind.DUO_HEART -> {
            // Giant double-person heart cutout window
            scratchPath.reset()
            scratchPath.moveTo(cx, h * 0.84f)
            scratchPath.cubicTo(w * 0.12f, h * 0.64f, w * 0.10f, h * 0.24f, cx, h * 0.36f)
            scratchPath.cubicTo(w * 0.90f, h * 0.24f, w * 0.88f, h * 0.64f, cx, h * 0.84f)
            scratchPath.close()
            drawPath(scratchPath, color = color, blendMode = blendMode)
        }
        WallCutoutKind.MATRIX_LEAN -> {
            drawCircle(color, radius = minOf(w, h) * 0.11f, center = Offset(w * 0.68f, h * 0.27f), blendMode = blendMode)
            scratchPath.reset()
            scratchPath.moveTo(w * 0.64f, h * 0.36f); scratchPath.lineTo(w * 0.42f, h * 0.62f)
            scratchPath.moveTo(w * 0.56f, h * 0.44f); scratchPath.lineTo(w * 0.26f, h * 0.34f)
            scratchPath.moveTo(w * 0.56f, h * 0.44f); scratchPath.lineTo(w * 0.82f, h * 0.52f)
            scratchPath.moveTo(w * 0.42f, h * 0.62f); scratchPath.lineTo(w * 0.28f, h * 0.89f)
            scratchPath.moveTo(w * 0.42f, h * 0.62f); scratchPath.lineTo(w * 0.58f, h * 0.89f)
            drawPath(scratchPath, color, style = Stroke(width = limbStroke * 0.94f, cap = StrokeCap.Round, join = StrokeJoin.Round), blendMode = blendMode)
        }
        WallCutoutKind.VICTORY_V -> {
            drawCircle(color, radius = minOf(w, h) * 0.11f, center = Offset(cx, h * 0.30f), blendMode = blendMode)
            scratchPath.reset()
            scratchPath.moveTo(cx, h * 0.40f); scratchPath.lineTo(cx, h * 0.72f)
            // Raised Victory V arms
            scratchPath.moveTo(w * 0.22f, h * 0.18f); scratchPath.lineTo(cx, h * 0.46f); scratchPath.lineTo(w * 0.78f, h * 0.18f)
            // Wide stance
            scratchPath.moveTo(w * 0.32f, h * 0.90f); scratchPath.lineTo(cx, h * 0.70f); scratchPath.lineTo(w * 0.68f, h * 0.90f)
            drawPath(scratchPath, color, style = Stroke(width = limbStroke * 0.96f, cap = StrokeCap.Round, join = StrokeJoin.Round), blendMode = blendMode)
        }
    }
}

private fun DrawScope.drawSilhouetteCutoutOutline(
    kind: WallCutoutKind,
    outlineColor: Color,
    strokeWidth: Float,
    scratchPath: Path
) {
    val w = size.width
    val h = size.height
    val cx = w * 0.50f
    if (kind == WallCutoutKind.DUO_HEART) {
        scratchPath.reset()
        scratchPath.moveTo(cx, h * 0.84f)
        scratchPath.cubicTo(w * 0.12f, h * 0.64f, w * 0.10f, h * 0.24f, cx, h * 0.36f)
        scratchPath.cubicTo(w * 0.90f, h * 0.24f, w * 0.88f, h * 0.64f, cx, h * 0.84f)
        scratchPath.close()
        drawPath(scratchPath, color = outlineColor, style = Stroke(width = strokeWidth, join = StrokeJoin.Round))
    } else if (kind == WallCutoutKind.CROUCH_DUCK) {
        drawRoundRect(
            color = outlineColor,
            topLeft = Offset(w * 0.22f, h * 0.48f),
            size = Size(w * 0.56f, h * 0.42f),
            cornerRadius = CornerRadius(w * 0.18f, w * 0.18f),
            style = Stroke(width = strokeWidth)
        )
    } else {
        drawRect(
            color = outlineColor.copy(alpha = 0.45f),
            topLeft = Offset(w * 0.08f, h * 0.08f),
            size = Size(w * 0.84f, h * 0.84f),
            style = Stroke(width = strokeWidth * 0.5f)
        )
    }
}
