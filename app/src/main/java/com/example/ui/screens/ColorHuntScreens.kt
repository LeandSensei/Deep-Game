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
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.WindowInsets
import androidx.compose.foundation.layout.aspectRatio
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.safeDrawing
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.layout.windowInsetsPadding
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.lazy.itemsIndexed
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.Cameraswitch
import androidx.compose.material.icons.rounded.QuestionMark
import androidx.compose.material.icons.rounded.Settings
import androidx.compose.material3.Icon
import androidx.compose.material3.Slider
import androidx.compose.material3.SliderDefaults
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.minimumInteractiveComponentSize
import androidx.compose.runtime.Composable
import androidx.compose.runtime.DisposableEffect
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableFloatStateOf
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.asImageBitmap
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.hapticfeedback.HapticFeedbackType
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.LocalHapticFeedback
import androidx.compose.ui.platform.LocalView
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.semantics.Role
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
import com.example.data.PlayerGroupWithPlayers
import com.example.referee.ModeRefereeBadge
import com.example.ui.components.AnimatedGradientBackdrop
import com.example.ui.components.CameraPartyPreviewSurface
import com.example.ui.components.ColorAccuracyEngine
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
import com.example.ui.theme.PicoTangerine
import com.example.ui.theme.PicoTeal
import com.example.ui.theme.PicoboomTheme
import com.example.ui.theme.PureBlack
import com.example.ui.theme.PureWhite
import com.example.ui.theme.RichInk
import com.example.ui.theme.UiSansFontFamily
import com.example.ui.theme.picoboomForegroundOn
import com.example.viewmodel.ColorHuntPhase
import com.example.viewmodel.ColorHuntSessionState
import com.example.viewmodel.MainGameMode
import kotlinx.coroutines.delay
import kotlinx.coroutines.launch

@Composable
fun ColorHuntSetupScreen(
    groups: List<PlayerGroupWithPlayers>,
    selectedGroupId: String?,
    initialBlitzTimer: Boolean,
    hapticsEnabled: Boolean,
    onBack: () -> Unit,
    onSelectGroup: (String) -> Unit,
    onAddPlayer: (groupId: String, name: String, photoUri: Uri?) -> Unit,
    onStartGame: (roundsPerPlayer: Int, turnSeconds: Int) -> Unit
) {
    val themeColors = PicoboomTheme.colors
    val activeGroup = groups.find { it.group.id == selectedGroupId } ?: groups.firstOrNull()
    val canStart = (activeGroup?.players?.size ?: 0) >= 2
    var roundsPerPlayer by remember { mutableIntStateOf(2) }
    var turnSeconds by remember(initialBlitzTimer) {
        mutableIntStateOf(if (initialBlitzTimer) 15 else 25)
    }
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
                    testTag = "color_hunt_setup_back"
                )
                DoubleOutlinedStickerText(
                    text = "COLOR HUNT",
                    fontSize = 24.sp,
                    fillColor = PicoTeal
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
                        testTag = "color_hunt_add_player"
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
                            kind = MascotKind.COLOR_CAM,
                            mood = MascotMood.CELEBRATING,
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
                                color = if (selected) PicoTeal else themeColors.surfaceCard,
                                border = BorderStroke(1.5.dp, if (selected) PicoTeal else themeColors.subtleBorder),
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
                                        color = if (selected) RichInk else themeColors.primaryText
                                    )
                                }
                            }
                        }
                    }
                }

                item {
                    Text(
                        text = "HUNT TIMER",
                        fontFamily = UiSansFontFamily,
                        fontWeight = FontWeight.ExtraBold,
                        fontSize = 13.sp,
                        color = themeColors.secondaryText
                    )
                    Spacer(Modifier.height(8.dp))
                    Row(horizontalArrangement = Arrangement.spacedBy(10.dp)) {
                        listOf(15 to "15s Blitz", 25 to "25s Standard", 35 to "35s Chill").forEach { (secs, label) ->
                            val selected = turnSeconds == secs
                            Surface(
                                onClick = { turnSeconds = secs },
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
                                        fontSize = 13.sp,
                                        color = if (selected) RichInk else themeColors.primaryText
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
                        listOf(1 to "1 Round", 2 to "2 Rounds", 3 to "3 Rounds").forEach { (rounds, label) ->
                            val selected = roundsPerPlayer == rounds
                            Surface(
                                onClick = { roundsPerPlayer = rounds },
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
                text = if (canStart) "Start Color Hunt" else "Need 2+ Players",
                onClick = { onStartGame(roundsPerPlayer, turnSeconds) },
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
                testTag = "color_hunt_start_button"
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
fun ColorHuntPlayScreen(
    state: ColorHuntSessionState,
    soundEnabled: Boolean,
    hapticsEnabled: Boolean,
    onBeginTurn: () -> Unit,
    onToggleCamera: () -> Unit,
    onEnableFallback: () -> Unit,
    onSubmitSnap: (snapshot: Bitmap?, manualColor: Color?) -> Unit,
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
    var rouletteShownForSession by remember { mutableStateOf(false) }
    var showFlashOverlay by remember { mutableStateOf(false) }
    var previewViewRef by remember { mutableStateOf<PreviewView?>(null) }

    // Fallback manual hue/saturation sliders when camera unavailable
    var fallbackHue by remember(state.currentTurnIndex) { mutableFloatStateOf(180f) }
    var fallbackSat by remember(state.currentTurnIndex) { mutableFloatStateOf(0.85f) }
    var fallbackLight by remember(state.currentTurnIndex) { mutableFloatStateOf(0.50f) }
    val fallbackPreviewColor = remember(fallbackHue, fallbackSat, fallbackLight) {
        Color.hsl(fallbackHue, fallbackSat, fallbackLight)
    }

    var secondsLeft by remember(state.currentTurnIndex, state.phase) {
        mutableIntStateOf(state.turnSeconds)
    }

    fun triggerSnapCapture() {
        if (state.phase != ColorHuntPhase.HUNTING) return
        scope.launch {
            showFlashOverlay = true
            soundPlayer.playShutterSnap()
            if (hapticsEnabled) {
                haptic.performHapticFeedback(HapticFeedbackType.LongPress)
            }
            val bitmap = if (!state.fallbackMode) {
                captureBitmapFromPreview(previewViewRef, maxDimension = 640)
            } else null
            delay(110L)
            showFlashOverlay = false
            onSubmitSnap(bitmap, if (bitmap == null) fallbackPreviewColor else null)
        }
    }

    LaunchedEffect(state.phase, state.currentTurnIndex) {
        if (state.phase == ColorHuntPhase.HUNTING) {
            secondsLeft = state.turnSeconds
            while (secondsLeft > 0) {
                delay(1000L)
                secondsLeft--
                if (secondsLeft in 1..5) {
                    soundPlayer.playTick(urgent = secondsLeft <= 3)
                    if (hapticsEnabled) {
                        haptic.performHapticFeedback(HapticFeedbackType.TextHandleMove)
                    }
                }
            }
            triggerSnapCapture()
        }
    }

    val rankedPlayers = remember(state.players, state.totalAccuracyByPlayerId) {
        state.players.sortedByDescending { state.totalAccuracyByPlayerId[it.id] ?: 0 }
    }
    val loserPlayer = rankedPlayers.lastOrNull()
    val audio = LocalPartyAudio.current
    val huntTension = if (state.phase == ColorHuntPhase.HUNTING && state.turnSeconds > 0) {
        ((state.turnSeconds - secondsLeft).toFloat() / state.turnSeconds.toFloat()).coerceIn(0f, 1f)
    } else 0f

    PartyAudioEffect(
        mood = when (state.phase) {
            ColorHuntPhase.HUNTING -> if (secondsLeft <= 5) AudioMood.TENSION_FAST else AudioMood.ARCADE_ENERGETIC
            ColorHuntPhase.LEADERBOARD -> AudioMood.VICTORY_FANFARE
            else -> AudioMood.ARCADE_ENERGETIC
        },
        tensionLevel = huntTension
    )

    var leaderboardCelebrated by remember { mutableStateOf(false) }
    LaunchedEffect(state.phase, loserConsequences.enabled) {
        if (state.phase == ColorHuntPhase.LEADERBOARD) {
            if (!leaderboardCelebrated) {
                leaderboardCelebrated = true
                soundPlayer.playVictoryChime()
            }
            if (loserConsequences.enabled &&
                !rouletteShownForSession &&
                state.players.size >= 2 &&
                loserPlayer != null
            ) {
                rouletteShownForSession = true
                showConsequenceRoulette = true
            }
        }
    }

    LaunchedEffect(state.phase, state.latestRecord) {
        if (state.phase == ColorHuntPhase.RESULT) {
            val pct = state.latestRecord?.matchResult?.accuracyPercent ?: 0
            audio.playSfx(if (pct >= 70) SfxKind.SCORE_UP else SfxKind.TWIST_REVEAL)
        }
    }

    BackHandler { showExitSheet = true }

    val stageColor = when (state.phase) {
        ColorHuntPhase.READY_SHIELD -> state.targetColor.color
        ColorHuntPhase.HUNTING -> PureBlack
        ColorHuntPhase.RESULT -> PicoCobalt
        ColorHuntPhase.LEADERBOARD -> PicoTeal
    }

    Box(modifier = Modifier.fillMaxSize()) {
        if (state.phase == ColorHuntPhase.HUNTING) {
            // Live Camera Hunt Stage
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
                            color = if (secondsLeft <= 5) PicoMagenta else Color(0xFF1F1F24)
                        ) {
                            Text(
                                text = "${state.currentPlayer?.name ?: "Player"}  •  0:${secondsLeft.toString().padStart(2, '0')}",
                                fontFamily = UiSansFontFamily,
                                fontWeight = FontWeight.ExtraBold,
                                fontSize = 14.sp,
                                color = PureWhite,
                                maxLines = 1,
                                overflow = TextOverflow.Ellipsis,
                                modifier = Modifier.padding(horizontal = 14.dp, vertical = 7.dp)
                            )
                        }
                    },
                    rightActions = {
                        if (!state.fallbackMode) {
                            GlassIconButton(
                                icon = Icons.Rounded.Cameraswitch,
                                contentDescription = "Switch camera",
                                onClick = onToggleCamera,
                                testTag = "color_hunt_flip_camera"
                            )
                        }
                        GlassIconButton(
                            icon = Icons.Rounded.Settings,
                            contentDescription = "Settings",
                            onClick = { showSettingsSheet = true },
                            testTag = "color_hunt_settings"
                        )
                    }
                )
                Spacer(Modifier.height(4.dp))
                ModeRefereeBadge(mode = MainGameMode.COLOR_HUNT)

                // Bold Target Color Swatch Header
                Surface(
                    shape = RoundedCornerShape(22.dp),
                    color = Color(0xFF151519),
                    border = BorderStroke(1.5.dp, state.targetColor.color.copy(alpha = 0.85f)),
                    modifier = Modifier
                        .fillMaxWidth()
                        .widthIn(max = 540.dp)
                ) {
                    Row(
                        modifier = Modifier.padding(horizontal = 14.dp, vertical = 10.dp),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(12.dp)
                    ) {
                        Box(
                            modifier = Modifier
                                .size(48.dp)
                                .clip(RoundedCornerShape(14.dp))
                                .background(state.targetColor.color)
                                .border(2.dp, PureWhite, RoundedCornerShape(14.dp))
                        )
                        Column(modifier = Modifier.weight(1f)) {
                            Text(
                                text = "FIND: ${state.targetColor.name.uppercase()}",
                                fontFamily = UiSansFontFamily,
                                fontWeight = FontWeight.ExtraBold,
                                fontSize = 16.sp,
                                color = PureWhite,
                                maxLines = 1,
                                overflow = TextOverflow.Ellipsis
                            )
                            Text(
                                text = state.targetColor.hint,
                                fontFamily = UiSansFontFamily,
                                fontWeight = FontWeight.Medium,
                                fontSize = 12.sp,
                                color = PureWhite.copy(alpha = 0.72f),
                                maxLines = 1,
                                overflow = TextOverflow.Ellipsis
                            )
                        }
                        DeepGameMascot(
                            kind = MascotKind.COLOR_CAM,
                            mood = if (secondsLeft <= 5) MascotMood.ALERT else MascotMood.NEUTRAL,
                            tensionLevel = huntTension,
                            size = 50.dp
                        )
                    }
                }

                Spacer(Modifier.height(10.dp))

                // Live Viewfinder with Center Reticle (or Fallback Swatch Tuner)
                Box(
                    modifier = Modifier
                        .weight(1f)
                        .fillMaxWidth()
                        .widthIn(max = 540.dp)
                        .clip(RoundedCornerShape(26.dp))
                        .border(2.dp, PureWhite.copy(alpha = 0.16f), RoundedCornerShape(26.dp))
                        .background(Color(0xFF101014)),
                    contentAlignment = Alignment.Center
                ) {
                    if (!state.fallbackMode) {
                        CameraPartyPreviewSurface(
                            useFrontCamera = state.useFrontCamera,
                            active = true,
                            onPreviewViewReady = { pv -> previewViewRef = pv },
                            onUseFallbackMode = onEnableFallback,
                            accentColor = state.targetColor.color,
                            permissionHeadline = "AIM & MATCH COLORS!",
                            permissionSubtitle = "Point your camera at an object matching ${state.targetColor.name}. All pixels stay local on-device.",
                            hapticsEnabled = hapticsEnabled,
                            modifier = Modifier.fillMaxSize()
                        )
                        // Center pixel-sampling reticle overlay
                        Canvas(modifier = Modifier.fillMaxSize()) {
                            val boxSize = minOf(size.width, size.height) * 0.24f
                            val left = (size.width - boxSize) / 2f
                            val top = (size.height - boxSize) / 2f
                            drawRect(
                                color = JetInk.copy(alpha = 0.75f),
                                topLeft = Offset(left, top),
                                size = Size(boxSize, boxSize),
                                style = Stroke(width = 7f)
                            )
                            drawRect(
                                color = PureWhite,
                                topLeft = Offset(left, top),
                                size = Size(boxSize, boxSize),
                                style = Stroke(width = 3.5f)
                            )
                            drawCircle(
                                color = state.targetColor.color,
                                radius = 7f,
                                center = Offset(size.width / 2f, size.height / 2f)
                            )
                        }
                        Surface(
                            shape = RoundedCornerShape(50),
                            color = PureBlack.copy(alpha = 0.68f),
                            modifier = Modifier
                                .align(Alignment.BottomCenter)
                                .padding(bottom = 12.dp)
                        ) {
                            Text(
                                text = "Aim center reticle inside object",
                                fontFamily = UiSansFontFamily,
                                fontWeight = FontWeight.Bold,
                                fontSize = 12.sp,
                                color = PureWhite,
                                modifier = Modifier.padding(horizontal = 14.dp, vertical = 6.dp)
                            )
                        }
                    } else {
                        // Clean Interactive Fallback Mode
                        Column(
                            modifier = Modifier
                                .fillMaxSize()
                                .verticalScroll(rememberScrollState())
                                .padding(20.dp),
                            horizontalAlignment = Alignment.CenterHorizontally,
                            verticalArrangement = Arrangement.Center
                        ) {
                            Text(
                                text = "CARD TUNER FALLBACK",
                                fontFamily = UiSansFontFamily,
                                fontWeight = FontWeight.ExtraBold,
                                fontSize = 13.sp,
                                color = PicoGold
                            )
                            Spacer(Modifier.height(10.dp))
                            Box(
                                modifier = Modifier
                                    .size(92.dp)
                                    .clip(RoundedCornerShape(22.dp))
                                    .background(fallbackPreviewColor)
                                    .border(3.dp, PureWhite, RoundedCornerShape(22.dp))
                            )
                            Spacer(Modifier.height(12.dp))
                            Text(
                                text = "Hue (${fallbackHue.toInt()}°)",
                                fontFamily = UiSansFontFamily,
                                fontWeight = FontWeight.Bold,
                                fontSize = 13.sp,
                                color = PureWhite
                            )
                            Slider(
                                value = fallbackHue,
                                onValueChange = { fallbackHue = it },
                                valueRange = 0f..360f,
                                colors = SliderDefaults.colors(
                                    thumbColor = PureWhite,
                                    activeTrackColor = state.targetColor.color
                                )
                            )
                            Text(
                                text = "Saturation (${(fallbackSat * 100).toInt()}%)",
                                fontFamily = UiSansFontFamily,
                                fontWeight = FontWeight.Bold,
                                fontSize = 13.sp,
                                color = PureWhite
                            )
                            Slider(
                                value = fallbackSat,
                                onValueChange = { fallbackSat = it },
                                valueRange = 0.15f..1f,
                                colors = SliderDefaults.colors(
                                    thumbColor = PureWhite,
                                    activeTrackColor = PicoElectricGreen
                                )
                            )
                            Text(
                                text = "Lightness (${(fallbackLight * 100).toInt()}%)",
                                fontFamily = UiSansFontFamily,
                                fontWeight = FontWeight.Bold,
                                fontSize = 13.sp,
                                color = PureWhite
                            )
                            Slider(
                                value = fallbackLight,
                                onValueChange = { fallbackLight = it },
                                valueRange = 0.15f..0.85f,
                                colors = SliderDefaults.colors(
                                    thumbColor = PureWhite,
                                    activeTrackColor = PicoGold
                                )
                            )
                        }
                    }
                }

                Spacer(Modifier.height(12.dp))

                PicoboomSolidPillButton(
                    text = "SNAP MATCH",
                    onClick = { triggerSnapCapture() },
                    containerColor = PicoElectricGreen,
                    contentColor = PureWhite,
                    leadingIcon = StickerIconKind.CAMERA_SNAP,
                    height = 60.dp,
                    fontSize = 18.sp,
                    hapticsEnabled = hapticsEnabled,
                    modifier = Modifier
                        .fillMaxWidth()
                        .widthIn(max = 540.dp)
                        .navigationBarsPadding(),
                    testTag = "color_hunt_snap_button"
                )
            }
        } else {
            AnimatedGradientBackdrop(
                topColor = stageColor,
                bottomColor = stageColor,
                tensionLevel = if (state.phase == ColorHuntPhase.READY_SHIELD) 0.15f else 0f,
                celebrating = state.phase == ColorHuntPhase.LEADERBOARD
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
                                        text = when (state.phase) {
                                            ColorHuntPhase.READY_SHIELD -> "Round ${state.currentRoundNumber} • Turn ${state.currentTurnIndex + 1}/${state.totalTurns}"
                                            ColorHuntPhase.HUNTING -> "Color Hunt"
                                            ColorHuntPhase.RESULT -> "${state.latestRecord?.player?.name ?: "Player"} Result"
                                            ColorHuntPhase.LEADERBOARD -> "Color Hunt Winners"
                                        },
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
                                    testTag = "color_hunt_help"
                                )
                                GlassIconButton(
                                    icon = Icons.Rounded.Settings,
                                    contentDescription = "Settings",
                                    onClick = { showSettingsSheet = true },
                                    testTag = "color_hunt_settings"
                                )
                            }
                        )
                    }

                    when (state.phase) {
                        ColorHuntPhase.READY_SHIELD -> {
                            val player = state.currentPlayer
                            Column(
                                modifier = Modifier
                                    .weight(1f)
                                    .fillMaxWidth()
                                    .padding(horizontal = 24.dp),
                                horizontalAlignment = Alignment.CenterHorizontally,
                                verticalArrangement = Arrangement.Center
                            ) {
                                DeepGameMascot(
                                    kind = MascotKind.COLOR_CAM,
                                    mood = MascotMood.NEUTRAL,
                                    size = 96.dp
                                )
                                Spacer(Modifier.height(14.dp))
                                Surface(
                                    shape = RoundedCornerShape(24.dp),
                                    color = PureBlack.copy(alpha = 0.30f),
                                    border = BorderStroke(2.dp, PureWhite.copy(alpha = 0.4f))
                                ) {
                                    Row(
                                        modifier = Modifier.padding(horizontal = 20.dp, vertical = 14.dp),
                                        verticalAlignment = Alignment.CenterVertically,
                                        horizontalArrangement = Arrangement.spacedBy(14.dp)
                                    ) {
                                        Box(
                                            modifier = Modifier
                                                .size(44.dp)
                                                .clip(CircleShape)
                                                .background(state.targetColor.color)
                                                .border(2.5.dp, PureWhite, CircleShape)
                                        )
                                        Column {
                                            Text(
                                                text = "TARGET COLOR",
                                                fontFamily = UiSansFontFamily,
                                                fontWeight = FontWeight.Bold,
                                                fontSize = 11.sp,
                                                color = PureWhite.copy(alpha = 0.8f)
                                            )
                                            Text(
                                                text = state.targetColor.name.uppercase(),
                                                fontFamily = UiSansFontFamily,
                                                fontWeight = FontWeight.ExtraBold,
                                                fontSize = 18.sp,
                                                color = PureWhite
                                            )
                                        }
                                    }
                                }
                            }

                            PicoboomLookAwayDrawer(
                                mascot = MascotKind.COLOR_CAM,
                                headline = "READY TO HUNT?",
                                subtitle = "Pass the phone to ${player?.name ?: "Next Player"}!",
                                playerName = player?.name,
                                playerPhoto = player?.photoDataUrl.orEmpty(),
                                primaryButtonText = "START ${state.turnSeconds}s HUNT",
                                primaryButtonColor = PicoElectricGreen,
                                primaryStickerIcon = StickerIconKind.CAMERA_SNAP,
                                onPrimaryClick = onBeginTurn,
                                hapticsEnabled = hapticsEnabled,
                                testTag = "color_hunt_ready_start_btn"
                            )
                        }

                        ColorHuntPhase.RESULT -> {
                            val rec = state.latestRecord
                            val match = rec?.matchResult
                            Column(
                                modifier = Modifier
                                    .weight(1f)
                                    .fillMaxWidth()
                                    .widthIn(max = 540.dp)
                                    .verticalScroll(rememberScrollState())
                                    .padding(horizontal = 20.dp, vertical = 8.dp),
                                horizontalAlignment = Alignment.CenterHorizontally,
                                verticalArrangement = Arrangement.Center
                            ) {
                                DeepGameMascot(
                                    kind = MascotKind.COLOR_CAM,
                                    mood = if ((match?.accuracyPercent ?: 0) >= 70) MascotMood.CELEBRATING else MascotMood.WARM,
                                    size = 86.dp
                                )
                                Spacer(Modifier.height(6.dp))
                                PicoboomDisplayText(
                                    text = "${match?.accuracyPercent ?: 0}% MATCH",
                                    fontSize = 40.sp,
                                    fillColor = PicoGold,
                                    outlineColor = JetInk,
                                    strokeDp = 8.dp,
                                    shadowOffsetDp = 3.dp
                                )
                                Spacer(Modifier.height(4.dp))
                                Text(
                                    text = match?.verdictLabel ?: "DONE!",
                                    fontFamily = UiSansFontFamily,
                                    fontWeight = FontWeight.ExtraBold,
                                    fontSize = 18.sp,
                                    color = PureWhite
                                )
                                Spacer(Modifier.height(16.dp))

                                // Side-by-side Target vs Your Snap comparison card
                                Surface(
                                    shape = RoundedCornerShape(26.dp),
                                    color = Color(0xFF141418),
                                    border = BorderStroke(1.5.dp, PureWhite.copy(alpha = 0.16f)),
                                    modifier = Modifier.fillMaxWidth()
                                ) {
                                    Column(
                                        modifier = Modifier.padding(18.dp),
                                        horizontalAlignment = Alignment.CenterHorizontally
                                    ) {
                                        Row(
                                            modifier = Modifier.fillMaxWidth(),
                                            horizontalArrangement = Arrangement.spacedBy(14.dp)
                                        ) {
                                            ColorComparisonTile(
                                                label = "TARGET",
                                                subLabel = rec?.target?.name ?: "Target",
                                                hex = match?.targetHex ?: "#FFFFFF",
                                                swatchColor = rec?.target?.color ?: PicoTeal,
                                                modifier = Modifier.weight(1f)
                                            )
                                            ColorComparisonTile(
                                                label = "YOUR SNAP",
                                                subLabel = if (rec?.usedFallback == true) "Color Tuner" else "Reticle Sample",
                                                hex = match?.capturedHex ?: "#000000",
                                                swatchColor = match?.capturedColor ?: Color.Gray,
                                                modifier = Modifier.weight(1f)
                                            )
                                        }

                                        if (rec?.snapshot != null) {
                                            Spacer(Modifier.height(14.dp))
                                            Image(
                                                bitmap = rec.snapshot.asImageBitmap(),
                                                contentDescription = "${rec.player.name} color hunt snapshot",
                                                contentScale = ContentScale.Crop,
                                                modifier = Modifier
                                                    .fillMaxWidth()
                                                    .height(132.dp)
                                                    .clip(RoundedCornerShape(18.dp))
                                                    .border(2.dp, PureWhite.copy(alpha = 0.25f), RoundedCornerShape(18.dp))
                                            )
                                        }
                                    }
                                }
                            }

                            Box(
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .widthIn(max = 540.dp)
                                    .navigationBarsPadding()
                                    .padding(horizontal = 20.dp, vertical = 14.dp)
                            ) {
                                val isFinal = state.currentTurnIndex + 1 >= state.totalTurns
                                PicoboomSolidPillButton(
                                    text = if (isFinal) "See Standings" else "Next Player",
                                    onClick = onNextTurn,
                                    containerColor = PicoElectricGreen,
                                    contentColor = PureWhite,
                                    leadingIcon = StickerIconKind.FORWARD_ARROW,
                                    height = 58.dp,
                                    fontSize = 18.sp,
                                    hapticsEnabled = hapticsEnabled,
                                    modifier = Modifier.fillMaxWidth(),
                                    testTag = "color_hunt_next_turn_btn"
                                )
                            }
                        }

                        ColorHuntPhase.LEADERBOARD -> {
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
                                        kind = MascotKind.COLOR_CAM,
                                        mood = MascotMood.CELEBRATING,
                                        size = 92.dp
                                    )
                                    Spacer(Modifier.height(6.dp))
                                    val winner = rankedPlayers.firstOrNull()
                                    PicoboomDisplayText(
                                        text = "${winner?.name?.uppercase() ?: "WINNER"} WINS!",
                                        fontSize = 30.sp,
                                        fillColor = PicoGold,
                                        outlineColor = JetInk,
                                        strokeDp = 7.dp
                                    )
                                    Spacer(Modifier.height(10.dp))
                                }

                                itemsIndexed(rankedPlayers, key = { _, p -> p.id }) { idx, player ->
                                    val totalScore = state.totalAccuracyByPlayerId[player.id] ?: 0
                                    val bestScore = state.bestAccuracyByPlayerId[player.id] ?: 0
                                    val isLoser = idx == rankedPlayers.lastIndex && rankedPlayers.size >= 2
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
                                                    text = "Best snap: $bestScore%" + if (isLoser && loserConsequences.enabled) " • Consequence target" else "",
                                                    fontFamily = UiSansFontFamily,
                                                    fontWeight = FontWeight.Medium,
                                                    fontSize = 12.sp,
                                                    color = if (idx == 0) RichInk.copy(alpha = 0.78f) else PureWhite.copy(alpha = 0.72f)
                                                )
                                            }
                                            Text(
                                                text = "$totalScore pts",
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
                                if (loserConsequences.enabled && loserPlayer != null && rankedPlayers.size >= 2) {
                                    PicoboomSolidPillButton(
                                        text = "Spin Consequence (${loserPlayer.name})",
                                        onClick = { showConsequenceRoulette = true },
                                        containerColor = PicoMagenta,
                                        contentColor = PureWhite,
                                        leadingIcon = StickerIconKind.REFRESH_SPIN,
                                        height = 52.dp,
                                        fontSize = 15.sp,
                                        hapticsEnabled = hapticsEnabled,
                                        modifier = Modifier.fillMaxWidth(),
                                        testTag = "color_hunt_spin_consequence_btn"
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
                                        testTag = "color_hunt_play_again_btn"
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
                                        testTag = "color_hunt_exit_games_btn"
                                    )
                                }
                            }
                        }

                        ColorHuntPhase.HUNTING -> Unit
                    }
                }
            }
        }

        // Camera Shutter Flash
        AnimatedVisibility(
            visible = showFlashOverlay,
            enter = fadeIn(),
            exit = fadeOut()
        ) {
            Box(
                modifier = Modifier
                    .fillMaxSize()
                    .background(PureWhite.copy(alpha = 0.88f))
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
            mode = MainGameMode.COLOR_HUNT,
            hapticsEnabled = hapticsEnabled,
            onDismiss = { showTutorial = false }
        )
    }

    if (showSettingsSheet) {
        InGameLoserSettingsSheet(
            mode = MainGameMode.COLOR_HUNT,
            hapticsEnabled = hapticsEnabled,
            onDismiss = { showSettingsSheet = false }
        )
    }

    if (showConsequenceRoulette && loserPlayer != null) {
        LoserConsequenceRouletteSheet(
            loserLabel = loserPlayer.name,
            mascot = MascotKind.COLOR_CAM,
            hapticsEnabled = hapticsEnabled,
            onDone = { showConsequenceRoulette = false }
        )
    }
}

@Composable
private fun ColorComparisonTile(
    label: String,
    subLabel: String,
    hex: String,
    swatchColor: Color,
    modifier: Modifier = Modifier
) {
    Column(
        modifier = modifier
            .clip(RoundedCornerShape(18.dp))
            .background(Color(0xFF1E1E24))
            .padding(12.dp),
        horizontalAlignment = Alignment.CenterHorizontally
    ) {
        Text(
            text = label,
            fontFamily = UiSansFontFamily,
            fontWeight = FontWeight.ExtraBold,
            fontSize = 11.sp,
            color = PureWhite.copy(alpha = 0.72f)
        )
        Spacer(Modifier.height(8.dp))
        Box(
            modifier = Modifier
                .fillMaxWidth()
                .height(64.dp)
                .clip(RoundedCornerShape(14.dp))
                .background(swatchColor)
                .border(2.dp, PureWhite.copy(alpha = 0.75f), RoundedCornerShape(14.dp))
        )
        Spacer(Modifier.height(8.dp))
        Text(
            text = subLabel,
            fontFamily = UiSansFontFamily,
            fontWeight = FontWeight.Bold,
            fontSize = 13.sp,
            color = PureWhite,
            maxLines = 1,
            overflow = TextOverflow.Ellipsis
        )
        Text(
            text = hex,
            fontFamily = UiSansFontFamily,
            fontWeight = FontWeight.SemiBold,
            fontSize = 11.sp,
            color = PicoGold
        )
    }
}
