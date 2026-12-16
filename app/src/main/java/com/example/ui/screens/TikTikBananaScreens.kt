package com.example.ui.screens

import android.graphics.Bitmap
import android.net.Uri
import androidx.activity.compose.BackHandler
import androidx.camera.view.PreviewView
import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.core.FastOutSlowInEasing
import androidx.compose.animation.core.RepeatMode
import androidx.compose.animation.core.animateFloat
import androidx.compose.animation.core.infiniteRepeatable
import androidx.compose.animation.core.rememberInfiniteTransition
import androidx.compose.animation.core.tween
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.border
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
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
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
import androidx.compose.runtime.mutableFloatStateOf
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.scale
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.asImageBitmap
import androidx.compose.ui.hapticfeedback.HapticFeedbackType
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.LocalHapticFeedback
import androidx.compose.ui.platform.LocalView
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.audio.AudioMood
import com.example.audio.HeaderMuteButton
import com.example.audio.PartyAudioEffect
import com.example.referee.ModeRefereeBadge
import com.example.referee.MotionGesture
import com.example.referee.rememberMotionTiltReferee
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
import com.example.ui.theme.PicoCrimsonSplash
import com.example.ui.theme.PicoElectricGreen
import com.example.ui.theme.PicoGold
import com.example.ui.theme.PicoMagenta
import com.example.ui.theme.PicoTangerine
import com.example.ui.theme.PicoboomTheme
import com.example.ui.theme.PureBlack
import com.example.ui.theme.PureWhite
import com.example.ui.theme.RichInk
import com.example.ui.theme.UiSansFontFamily
import com.example.viewmodel.MainGameMode
import com.example.viewmodel.TikTikBananaPhase
import com.example.viewmodel.TikTikBananaSessionState
import kotlinx.coroutines.delay

@Composable
fun TikTikBananaSetupScreen(
    groups: List<PlayerGroupWithPlayers>,
    selectedGroupId: String?,
    initialChaosStuntsOnly: Boolean,
    hapticsEnabled: Boolean,
    onBack: () -> Unit,
    onSelectGroup: (String) -> Unit,
    onAddPlayer: (groupId: String, name: String, photoUri: Uri?) -> Unit,
    onStartGame: (roundCount: Int, chaoticStuntsOnly: Boolean) -> Unit
) {
    val themeColors = PicoboomTheme.colors
    val activeGroup = groups.find { it.group.id == selectedGroupId } ?: groups.firstOrNull()
    val canStart = (activeGroup?.players?.size ?: 0) >= 2
    var roundCount by remember { mutableIntStateOf(5) }
    var chaoticStuntsOnly by remember(initialChaosStuntsOnly) { mutableStateOf(initialChaosStuntsOnly) }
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
                    testTag = "banana_setup_back"
                )
                DoubleOutlinedStickerText(
                    text = "TIK TIK BANANA",
                    fontSize = 22.sp,
                    fillColor = PicoGold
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
                        testTag = "banana_add_player"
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
                            kind = MascotKind.BANANA_BOMB,
                            mood = MascotMood.ALERT,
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
                                color = if (selected) PicoGold else themeColors.surfaceCard,
                                border = BorderStroke(1.5.dp, if (selected) PicoGold else themeColors.subtleBorder),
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
                        text = "PROMPT DECK",
                        fontFamily = UiSansFontFamily,
                        fontWeight = FontWeight.ExtraBold,
                        fontSize = 13.sp,
                        color = themeColors.secondaryText
                    )
                    Spacer(Modifier.height(8.dp))
                    Row(horizontalArrangement = Arrangement.spacedBy(10.dp)) {
                        listOf(false to "Fast Words + Stunts", true to "Chaos Stunts Only").forEach { (chaosOnly, label) ->
                            val selected = chaoticStuntsOnly == chaosOnly
                            Surface(
                                onClick = { chaoticStuntsOnly = chaosOnly },
                                shape = RoundedCornerShape(50),
                                color = if (selected) PicoTangerine else themeColors.surfaceCard,
                                border = BorderStroke(1.5.dp, if (selected) PicoTangerine else themeColors.subtleBorder),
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
                        text = "BANANA ROUNDS (15–45s HIDDEN FUSE)",
                        fontFamily = UiSansFontFamily,
                        fontWeight = FontWeight.ExtraBold,
                        fontSize = 13.sp,
                        color = themeColors.secondaryText
                    )
                    Spacer(Modifier.height(8.dp))
                    Row(horizontalArrangement = Arrangement.spacedBy(10.dp)) {
                        listOf(3 to "3 Rounds", 5 to "5 Rounds", 7 to "7 Rounds").forEach { (rounds, label) ->
                            val selected = roundCount == rounds
                            Surface(
                                onClick = { roundCount = rounds },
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
                text = if (canStart) "Start Tik Tik Banana" else "Need 2+ Players",
                onClick = { onStartGame(roundCount, chaoticStuntsOnly) },
                enabled = canStart,
                containerColor = PicoElectricGreen,
                contentColor = PureWhite,
                leadingIcon = StickerIconKind.BOMB_PARTY,
                height = 58.dp,
                fontSize = 18.sp,
                hapticsEnabled = hapticsEnabled,
                modifier = Modifier
                    .fillMaxWidth()
                    .navigationBarsPadding(),
                testTag = "banana_start_button"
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
fun TikTikBananaPlayScreen(
    state: TikTikBananaSessionState,
    soundEnabled: Boolean,
    hapticsEnabled: Boolean,
    onStartFuse: () -> Unit,
    onToggleCamera: () -> Unit,
    onEnableFallback: () -> Unit,
    onPassPhone: () -> Unit,
    onTriggerBoom: (Bitmap?) -> Unit,
    onNextRound: () -> Unit,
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

    var showExitSheet by remember { mutableStateOf(false) }
    var showTutorial by remember { mutableStateOf(false) }
    var showSettingsSheet by remember { mutableStateOf(false) }
    var showConsequenceRoulette by remember { mutableStateOf(false) }
    var rouletteTargetName by remember { mutableStateOf("") }
    var showBoomFlash by remember { mutableStateOf(false) }
    var previewViewRef by remember { mutableStateOf<PreviewView?>(null) }

    // Hidden timer escalation loop — time remaining is NEVER displayed during TICKING
    var heartbeatPulse by remember { mutableStateOf(false) }
    var fuseProgress by remember(state.phase, state.currentRound) { mutableFloatStateOf(0f) }

    PartyAudioEffect(
        mood = when (state.phase) {
            TikTikBananaPhase.TICKING -> AudioMood.TENSION_FAST
            TikTikBananaPhase.SCOREBOARD -> AudioMood.VICTORY_FANFARE
            else -> AudioMood.ARCADE_ENERGETIC
        },
        tensionLevel = if (state.phase == TikTikBananaPhase.TICKING) fuseProgress else 0f
    )

    LaunchedEffect(state.phase, state.currentRound, state.hiddenFuseMillis) {
        if (state.phase == TikTikBananaPhase.TICKING) {
            val totalMs = state.hiddenFuseMillis.coerceIn(15_000L, 45_000L)
            var elapsedMs = 0L
            while (elapsedMs < totalMs) {
                val progress = (elapsedMs.toFloat() / totalMs.toFloat()).coerceIn(0f, 1f)
                fuseProgress = progress
                val stepDelay = when {
                    progress < 0.45f -> 680L
                    progress < 0.72f -> 430L
                    progress < 0.88f -> 260L
                    else -> 165L
                }
                heartbeatPulse = !heartbeatPulse
                soundPlayer.playTick(urgent = progress >= 0.65f)
                if (hapticsEnabled) {
                    haptic.performHapticFeedback(
                        if (progress >= 0.75f) HapticFeedbackType.LongPress
                        else HapticFeedbackType.TextHandleMove
                    )
                }
                val sleepMs = minOf(stepDelay, totalMs - elapsedMs)
                delay(sleepMs)
                elapsedMs += sleepMs
            }

            // Exact split-second BOOM! Auto-snap loser reaction freeze-frame
            showBoomFlash = true
            soundPlayer.playBoomExplosion()
            if (hapticsEnabled) {
                haptic.performHapticFeedback(HapticFeedbackType.LongPress)
            }
            val reactionSnapshot = if (!state.fallbackMode) {
                captureBitmapFromPreview(previewViewRef, maxDimension = 720)
            } else null
            onTriggerBoom(reactionSnapshot)
            delay(220L)
            showBoomFlash = false
        }
    }

    LaunchedEffect(state.phase) {
        if (state.phase == TikTikBananaPhase.SCOREBOARD) {
            soundPlayer.playVictoryChime()
        }
    }

    // Trigger Loser Consequence sheet automatically on BOOM! if enabled
    LaunchedEffect(state.phase, state.currentRound, loserConsequences.enabled) {
        if (state.phase == TikTikBananaPhase.BOOM_REVEAL &&
            loserConsequences.enabled &&
            state.boomHolder != null
        ) {
            delay(450L)
            rouletteTargetName = state.boomHolder.name
            showConsequenceRoulette = true
        }
    }

    val rankedPlayers = remember(state.players, state.boomCountByPlayerId, state.survivedPassesByPlayerId) {
        state.players.sortedWith(
            compareBy<com.example.data.PlayerEntity> { state.boomCountByPlayerId[it.id] ?: 0 }
                .thenByDescending { state.survivedPassesByPlayerId[it.id] ?: 0 }
        )
    }
    val overallLoser = rankedPlayers.lastOrNull()

    BackHandler { showExitSheet = true }

    val pulseTransition = rememberInfiniteTransition(label = "bananaPulse")
    val bananaScale by pulseTransition.animateFloat(
        initialValue = 0.94f,
        targetValue = 1.07f,
        animationSpec = infiniteRepeatable(
            animation = tween(durationMillis = if (heartbeatPulse) 240 else 360, easing = FastOutSlowInEasing),
            repeatMode = RepeatMode.Reverse
        ),
        label = "bananaScale"
    )

    Box(modifier = Modifier.fillMaxSize()) {
        when (state.phase) {
            TikTikBananaPhase.READY_DRAWER -> {
                AnimatedGradientBackdrop(topColor = PicoGold, bottomColor = PicoTangerine) {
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
                                            text = "Round ${state.currentRound} of ${state.roundCount}",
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
                                        testTag = "banana_help"
                                    )
                                    GlassIconButton(
                                        icon = Icons.Rounded.Settings,
                                        contentDescription = "Settings",
                                        onClick = { showSettingsSheet = true },
                                        testTag = "banana_settings"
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
                                kind = MascotKind.BANANA_BOMB,
                                mood = MascotMood.NEUTRAL,
                                size = 96.dp
                            )
                            Spacer(Modifier.height(14.dp))
                            Surface(
                                shape = RoundedCornerShape(50),
                                color = PureBlack.copy(alpha = 0.28f)
                            ) {
                                Text(
                                    text = "HIDDEN FUSE: 15–45 SECONDS",
                                    fontFamily = UiSansFontFamily,
                                    fontWeight = FontWeight.ExtraBold,
                                    fontSize = 14.sp,
                                    color = PureWhite,
                                    modifier = Modifier.padding(horizontal = 18.dp, vertical = 8.dp)
                                )
                            }
                        }

                        val holder = state.currentHolder
                        PicoboomLookAwayDrawer(
                            mascot = MascotKind.BANANA_BOMB,
                            headline = "TIK TIK BANANA!",
                            subtitle = "${holder?.name ?: "Player 1"} starts! Complete the prompt & tap PASS fast!",
                            playerName = holder?.name,
                            playerPhoto = holder?.photoDataUrl.orEmpty(),
                            primaryButtonText = "LIGHT THE FUSE!",
                            primaryButtonColor = PicoElectricGreen,
                            primaryStickerIcon = StickerIconKind.BOMB_PARTY,
                            onPrimaryClick = onStartFuse,
                            hapticsEnabled = hapticsEnabled,
                            testTag = "banana_light_fuse_btn"
                        )
                    }
                }
            }

            TikTikBananaPhase.TICKING -> {
                val holder = state.currentHolder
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
                                color = if (heartbeatPulse) PicoCrimsonSplash else PicoTangerine
                            ) {
                                Text(
                                    text = "ROUND ${state.currentRound}/${state.roundCount} • FUSE LIT!",
                                    fontFamily = UiSansFontFamily,
                                    fontWeight = FontWeight.ExtraBold,
                                    fontSize = 13.sp,
                                    color = PureWhite,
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
                                    testTag = "banana_flip_camera"
                                )
                            }
                            GlassIconButton(
                                icon = Icons.Rounded.Settings,
                                contentDescription = "Settings",
                                onClick = { showSettingsSheet = true },
                                testTag = "banana_settings"
                            )
                        }
                    )

                    // Primed Front Camera + Animated Banana Bomb Stage
                    Box(
                        modifier = Modifier
                            .weight(1f)
                            .fillMaxWidth()
                            .widthIn(max = 540.dp)
                            .clip(RoundedCornerShape(28.dp))
                            .border(
                                width = 3.dp,
                                color = if (heartbeatPulse) PicoCrimsonSplash else PicoGold,
                                shape = RoundedCornerShape(28.dp)
                            )
                            .background(Color(0xFF141418)),
                        contentAlignment = Alignment.Center
                    ) {
                        if (!state.fallbackMode) {
                            CameraPartyPreviewSurface(
                                useFrontCamera = state.useFrontCamera,
                                active = true,
                                onPreviewViewReady = { pv -> previewViewRef = pv },
                                onUseFallbackMode = onEnableFallback,
                                accentColor = PicoGold,
                                permissionHeadline = "PRIME REACTION CAM?",
                                permissionSubtitle = "Keep the front camera ready to auto-snap whoever is holding the banana when it explodes!",
                                hapticsEnabled = hapticsEnabled,
                                modifier = Modifier.fillMaxSize()
                            )
                        } else {
                            Column(
                                modifier = Modifier.fillMaxSize(),
                                horizontalAlignment = Alignment.CenterHorizontally,
                                verticalArrangement = Arrangement.Center
                            ) {
                                Text(
                                    text = "HOT POTATO CARD MODE",
                                    fontFamily = UiSansFontFamily,
                                    fontWeight = FontWeight.ExtraBold,
                                    fontSize = 13.sp,
                                    color = PicoGold
                                )
                            }
                        }

                        // Current Holder Pill at Top
                        if (holder != null) {
                            Surface(
                                shape = RoundedCornerShape(50),
                                color = PureBlack.copy(alpha = 0.72f),
                                border = BorderStroke(1.5.dp, PicoGold),
                                modifier = Modifier
                                    .align(Alignment.TopCenter)
                                    .padding(top = 12.dp)
                            ) {
                                Row(
                                    modifier = Modifier.padding(horizontal = 14.dp, vertical = 6.dp),
                                    verticalAlignment = Alignment.CenterVertically,
                                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                                ) {
                                    PlayerAvatar(holder.name, holder.photoDataUrl, size = 28.dp)
                                    Text(
                                        text = "HOLDING: ${holder.name.uppercase()}",
                                        fontFamily = UiSansFontFamily,
                                        fontWeight = FontWeight.ExtraBold,
                                        fontSize = 14.sp,
                                        color = PicoGold
                                    )
                                }
                            }
                        }

                        // Ticking Cartoon Banana Bomb Mascot Badge
                        DeepGameMascot(
                            kind = MascotKind.BANANA_BOMB,
                            mood = MascotMood.ALERT,
                            tensionLevel = fuseProgress,
                            size = 86.dp,
                            modifier = Modifier
                                .align(Alignment.TopEnd)
                                .padding(top = 56.dp, end = 12.dp)
                                .scale(bananaScale)
                        )

                        // Rapid-Fire Prompt Card anchored cleanly at Bottom of Camera Frame
                        Surface(
                            shape = RoundedCornerShape(22.dp),
                            color = Color(0xEA121216),
                            border = BorderStroke(2.dp, PicoGold),
                            modifier = Modifier
                                .align(Alignment.BottomCenter)
                                .fillMaxWidth()
                                .padding(14.dp)
                        ) {
                            Column(
                                modifier = Modifier.padding(horizontal = 18.dp, vertical = 14.dp),
                                horizontalAlignment = Alignment.CenterHorizontally
                            ) {
                                Surface(
                                    shape = RoundedCornerShape(50),
                                    color = PicoTangerine
                                ) {
                                    Text(
                                        text = state.currentPrompt.badge,
                                        fontFamily = UiSansFontFamily,
                                        fontWeight = FontWeight.ExtraBold,
                                        fontSize = 11.sp,
                                        color = RichInk,
                                        modifier = Modifier.padding(horizontal = 12.dp, vertical = 3.dp)
                                    )
                                }
                                Spacer(Modifier.height(8.dp))
                                Text(
                                    text = state.currentPrompt.text,
                                    fontFamily = UiSansFontFamily,
                                    fontWeight = FontWeight.ExtraBold,
                                    fontSize = 20.sp,
                                    lineHeight = 25.sp,
                                    color = PureWhite,
                                    textAlign = TextAlign.Center
                                )
                            }
                        }
                    }

                    Spacer(Modifier.height(12.dp))

                    rememberMotionTiltReferee(
                        enabled = state.phase == TikTikBananaPhase.TICKING,
                        detectTilt = false,
                        detectShake = true,
                        hapticsEnabled = hapticsEnabled,
                        onGesture = { gesture ->
                            if (gesture == MotionGesture.SHAKE_ACTION) {
                                soundPlayer.playPassBlip()
                                onPassPhone()
                            }
                        }
                    )

                    ModeRefereeBadge(mode = MainGameMode.TIK_TIK_BANANA)
                    Spacer(Modifier.height(8.dp))

                    PicoboomSolidPillButton(
                        text = "PASS!  (${state.passesThisRound} passes)",
                        onClick = {
                            soundPlayer.playPassBlip()
                            onPassPhone()
                        },
                        containerColor = PicoElectricGreen,
                        contentColor = PureWhite,
                        leadingIcon = StickerIconKind.FORWARD_ARROW,
                        height = 64.dp,
                        fontSize = 20.sp,
                        hapticsEnabled = hapticsEnabled,
                        modifier = Modifier
                            .fillMaxWidth()
                            .widthIn(max = 540.dp)
                            .navigationBarsPadding(),
                        testTag = "banana_pass_button"
                    )
                }
            }

            TikTikBananaPhase.BOOM_REVEAL -> {
                val loser = state.boomHolder
                val fuseSecs = (state.hiddenFuseMillis / 1000L).toInt().coerceIn(15, 45)
                AnimatedGradientBackdrop(topColor = PicoCrimsonSplash, bottomColor = PicoTangerine) {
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
                                            text = "BOOM! • Round ${state.currentRound}/${state.roundCount}",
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
                                        icon = Icons.Rounded.Settings,
                                        contentDescription = "Settings",
                                        onClick = { showSettingsSheet = true },
                                        testTag = "banana_settings"
                                    )
                                }
                            )
                        }

                        Column(
                            modifier = Modifier
                                .weight(1f)
                                .fillMaxWidth()
                                .widthIn(max = 540.dp)
                                .verticalScroll(rememberScrollState())
                                .padding(horizontal = 20.dp),
                            horizontalAlignment = Alignment.CenterHorizontally,
                            verticalArrangement = Arrangement.Center
                        ) {
                            PicoboomDisplayText(
                                text = "KABOOM!",
                                fontSize = 44.sp,
                                fillColor = PicoGold,
                                outlineColor = JetInk,
                                strokeDp = 10.dp,
                                shadowOffsetDp = 4.dp
                            )
                            Spacer(Modifier.height(6.dp))
                            Text(
                                text = "${loser?.name?.uppercase() ?: "SOMEONE"} GOT CAUGHT!",
                                fontFamily = UiSansFontFamily,
                                fontWeight = FontWeight.ExtraBold,
                                fontSize = 19.sp,
                                color = PureWhite,
                                textAlign = TextAlign.Center
                            )
                            Spacer(Modifier.height(4.dp))
                            Text(
                                text = "Hidden fuse blew at ${fuseSecs}s after ${state.passesThisRound} passes!",
                                fontFamily = UiSansFontFamily,
                                fontWeight = FontWeight.Bold,
                                fontSize = 13.sp,
                                color = PureWhite.copy(alpha = 0.88f)
                            )
                            Spacer(Modifier.height(14.dp))

                            // Automatic Loser Reaction Freeze-Frame Photo
                            Surface(
                                shape = RoundedCornerShape(26.dp),
                                color = Color(0xFF141418),
                                border = BorderStroke(3.dp, PureWhite),
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .height(270.dp)
                            ) {
                                val photo = state.boomSnapshot
                                if (photo != null) {
                                    Box(modifier = Modifier.fillMaxSize()) {
                                        Image(
                                            bitmap = photo.asImageBitmap(),
                                            contentDescription = "${loser?.name ?: "Player"} reaction photo",
                                            contentScale = ContentScale.Crop,
                                            modifier = Modifier.fillMaxSize()
                                        )
                                        Surface(
                                            shape = RoundedCornerShape(50),
                                            color = PicoCrimsonSplash,
                                            border = BorderStroke(2.dp, PureWhite),
                                            modifier = Modifier
                                                .align(Alignment.BottomCenter)
                                                .padding(bottom = 12.dp)
                                        ) {
                                            Text(
                                                text = "💥 CAUGHT ON CAM!",
                                                fontFamily = UiSansFontFamily,
                                                fontWeight = FontWeight.ExtraBold,
                                                fontSize = 13.sp,
                                                color = PureWhite,
                                                modifier = Modifier.padding(horizontal = 16.dp, vertical = 6.dp)
                                            )
                                        }
                                    }
                                } else {
                                    Column(
                                        modifier = Modifier
                                            .fillMaxSize()
                                            .padding(20.dp),
                                        horizontalAlignment = Alignment.CenterHorizontally,
                                        verticalArrangement = Arrangement.Center
                                    ) {
                                        DeepGameMascot(
                                            kind = MascotKind.BANANA_BOMB,
                                            mood = MascotMood.ALERT,
                                            size = 108.dp
                                        )
                                        Spacer(Modifier.height(10.dp))
                                        if (loser != null) {
                                            PlayerAvatar(loser.name, loser.photoDataUrl, size = 56.dp)
                                            Spacer(Modifier.height(8.dp))
                                        }
                                        Text(
                                            text = "EXPLODED IN ${loser?.name?.uppercase() ?: "YOUR"}'S HANDS!",
                                            fontFamily = UiSansFontFamily,
                                            fontWeight = FontWeight.ExtraBold,
                                            fontSize = 16.sp,
                                            color = PicoGold,
                                            textAlign = TextAlign.Center
                                        )
                                    }
                                }
                            }
                        }

                        Column(
                            modifier = Modifier
                                .fillMaxWidth()
                                .widthIn(max = 540.dp)
                                .navigationBarsPadding()
                                .padding(horizontal = 20.dp, vertical = 14.dp),
                            verticalArrangement = Arrangement.spacedBy(10.dp)
                        ) {
                            if (loserConsequences.enabled && loser != null) {
                                PicoboomSolidPillButton(
                                    text = "Spin Consequence (${loser.name})",
                                    onClick = {
                                        rouletteTargetName = loser.name
                                        showConsequenceRoulette = true
                                    },
                                    containerColor = PicoGold,
                                    contentColor = RichInk,
                                    leadingIcon = StickerIconKind.REFRESH_SPIN,
                                    height = 52.dp,
                                    fontSize = 15.sp,
                                    hapticsEnabled = hapticsEnabled,
                                    modifier = Modifier.fillMaxWidth(),
                                    testTag = "banana_spin_consequence_btn"
                                )
                            }
                            val isFinalRound = state.currentRound >= state.roundCount
                            PicoboomSolidPillButton(
                                text = if (isFinalRound) "Final Standings" else "Next Banana Round",
                                onClick = onNextRound,
                                containerColor = PicoElectricGreen,
                                contentColor = PureWhite,
                                leadingIcon = StickerIconKind.FORWARD_ARROW,
                                height = 58.dp,
                                fontSize = 18.sp,
                                hapticsEnabled = hapticsEnabled,
                                modifier = Modifier.fillMaxWidth(),
                                testTag = "banana_next_round_btn"
                            )
                        }
                    }
                }
            }

            TikTikBananaPhase.SCOREBOARD -> {
                AnimatedGradientBackdrop(
                    topColor = PicoGold,
                    bottomColor = PicoTangerine,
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
                                            text = "Tik Tik Banana Standings",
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
                                    kind = MascotKind.BANANA_BOMB,
                                    mood = MascotMood.CELEBRATING,
                                    size = 92.dp
                                )
                                Spacer(Modifier.height(6.dp))
                                val survivor = rankedPlayers.firstOrNull()
                                PicoboomDisplayText(
                                    text = "${survivor?.name?.uppercase() ?: "CHAMPS"} SURVIVED!",
                                    fontSize = 28.sp,
                                    fillColor = PureWhite,
                                    outlineColor = JetInk,
                                    strokeDp = 7.dp
                                )
                                Spacer(Modifier.height(10.dp))
                            }

                            itemsIndexed(rankedPlayers, key = { _, p -> p.id }) { idx, player ->
                                val booms = state.boomCountByPlayerId[player.id] ?: 0
                                val passes = state.survivedPassesByPlayerId[player.id] ?: 0
                                Surface(
                                    shape = RoundedCornerShape(20.dp),
                                    color = if (idx == 0) PureWhite else Color(0xFF141418),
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
                                                text = "$passes clean passes",
                                                fontFamily = UiSansFontFamily,
                                                fontWeight = FontWeight.Medium,
                                                fontSize = 12.sp,
                                                color = if (idx == 0) RichInk.copy(alpha = 0.78f) else PureWhite.copy(alpha = 0.72f)
                                            )
                                        }
                                        Text(
                                            text = "$booms BOOM",
                                            fontFamily = UiSansFontFamily,
                                            fontWeight = FontWeight.ExtraBold,
                                            fontSize = 16.sp,
                                            color = if (booms == 0) PicoElectricGreen else PicoCrimsonSplash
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
                                    text = "Spin Finale Consequence (${overallLoser.name})",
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
                                    testTag = "banana_finale_consequence_btn"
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
                                    testTag = "banana_play_again_btn"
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
                                    testTag = "banana_exit_games_btn"
                                )
                            }
                        }
                    }
                }
            }
        }

        // BOOM Flash Overlay
        AnimatedVisibility(
            visible = showBoomFlash,
            enter = fadeIn(),
            exit = fadeOut()
        ) {
            Box(
                modifier = Modifier
                    .fillMaxSize()
                    .background(PicoCrimsonSplash.copy(alpha = 0.92f)),
                contentAlignment = Alignment.Center
            ) {
                PicoboomDisplayText(
                    text = "BOOM!",
                    fontSize = 68.sp,
                    fillColor = PicoGold,
                    outlineColor = JetInk,
                    strokeDp = 12.dp
                )
            }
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
            mode = MainGameMode.TIK_TIK_BANANA,
            hapticsEnabled = hapticsEnabled,
            onDismiss = { showTutorial = false }
        )
    }

    if (showSettingsSheet) {
        InGameLoserSettingsSheet(
            mode = MainGameMode.TIK_TIK_BANANA,
            hapticsEnabled = hapticsEnabled,
            onDismiss = { showSettingsSheet = false }
        )
    }

    if (showConsequenceRoulette && rouletteTargetName.isNotBlank()) {
        LoserConsequenceRouletteSheet(
            loserLabel = rouletteTargetName,
            mascot = MascotKind.BANANA_BOMB,
            hapticsEnabled = hapticsEnabled,
            onDone = { showConsequenceRoulette = false }
        )
    }
}
