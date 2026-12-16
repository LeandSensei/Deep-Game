package com.example.ui.screens

import androidx.activity.compose.BackHandler
import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.core.Animatable
import androidx.compose.animation.core.FastOutSlowInEasing
import androidx.compose.animation.core.Spring
import androidx.compose.animation.core.spring
import androidx.compose.animation.core.tween
import androidx.compose.animation.expandVertically
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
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
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.FilterChip
import androidx.compose.material3.FilterChipDefaults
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
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.platform.LocalDensity
import androidx.compose.ui.platform.LocalView
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.audio.AudioMood
import com.example.audio.LocalPartyAudio
import com.example.audio.PartyAudioEffect
import com.example.audio.SfxKind
import com.example.data.CardType
import com.example.data.DeckFull
import com.example.data.LocalReducedMotion
import com.example.referee.ModeRefereeBadge
import com.example.referee.MotionGesture
import com.example.referee.rememberMotionTiltReferee
import com.example.ui.components.AnimatedGradientBackdrop
import com.example.ui.components.ArcadePanelCard
import com.example.ui.components.ChunkyPillButton
import com.example.ui.components.DeepGameMascot
import com.example.ui.components.DoubleOutlinedStickerText
import com.example.ui.components.FullBleedTopBar
import com.example.ui.components.PicoboomLookAwayDrawerOverlay
import com.example.ui.components.PicoboomQuitSheet
import com.example.ui.components.InGameTutorialDialog
import com.example.ui.components.MascotKind
import com.example.ui.components.MascotMood
import com.example.ui.components.PlayerAvatar
import com.example.ui.components.StickerIcon
import com.example.ui.components.StickerIconButton
import com.example.ui.components.StickerIconKind
import com.example.ui.theme.JetInk
import com.example.ui.theme.NunitoFontFamily
import com.example.ui.theme.PicoCobalt
import com.example.ui.theme.PicoGold
import com.example.ui.theme.PicoGoldLip
import com.example.ui.theme.PicoGoldText
import com.example.ui.theme.PicoLime
import com.example.ui.theme.PicoLimeLip
import com.example.ui.theme.PicoLimeText
import com.example.ui.theme.PicoMagenta
import com.example.ui.theme.PicoMagentaLip
import com.example.ui.theme.PicoTeal
import com.example.ui.theme.PicoViolet
import com.example.ui.theme.PicoboomTheme
import com.example.ui.theme.PureWhite
import com.example.ui.theme.RichInk
import com.example.ui.theme.RubikFontFamily
import com.example.ui.theme.SlateBorder
import com.example.ui.theme.picoboomForegroundOn
import com.example.ui.theme.picoboomOutlineFor
import com.example.viewmodel.MainGameMode
import com.example.viewmodel.TodPhase
import com.example.viewmodel.TodSessionState

@Composable
fun TruthOrDarePlayScreen(
    session: TodSessionState,
    allDecks: List<DeckFull>,
    selectedDeckIds: Set<String>,
    excludedCategoryIds: Set<String>,
    hapticsEnabled: Boolean,
    onPickTruth: () -> Unit,
    onPickDare: () -> Unit,
    onToggleFollowUp: () -> Unit,
    onNextTurn: () -> Unit,
    onToggleDeckMidGame: (String) -> Unit,
    onToggleCategoryMidGame: (String) -> Unit,
    onOpenDeckStudio: () -> Unit,
    onExitGame: () -> Unit
) {
    val view = LocalView.current
    DisposableEffect(view) {
        view.keepScreenOn = true
        onDispose { view.keepScreenOn = false }
    }

    var showExitDialog by remember { mutableStateOf(false) }
    var showInGameSettings by remember { mutableStateOf(false) }
    var showTutorial by remember { mutableStateOf(false) }
    var acknowledgedTurn by remember { mutableStateOf(session.turnNumber) }
    val showPassDrawer = session.phase == TodPhase.CHOICE &&
        session.players.size >= 2 &&
        session.turnNumber > 1 &&
        acknowledgedTurn != session.turnNumber

    BackHandler {
        showExitDialog = true
    }

    val themeColors = PicoboomTheme.colors
    val topBg = when (session.phase) {
        TodPhase.CHOICE -> PicoMagenta
        TodPhase.REVEAL -> if (session.activeCardType == CardType.TRUTH) PicoCobalt else PicoMagenta
        TodPhase.CONSEQUENCE -> PicoGold
    }
    val bottomBg = when (session.phase) {
        TodPhase.CHOICE -> PicoGold
        TodPhase.REVEAL -> if (session.activeCardType == CardType.TRUTH) PicoTeal else PicoViolet
        TodPhase.CONSEQUENCE -> PicoMagenta
    }

    val headerTitle = when (session.phase) {
        TodPhase.CHOICE -> "YOUR TURN!"
        TodPhase.REVEAL -> if (session.activeCardType == CardType.TRUTH) "TRUTH!" else "DARE!"
        TodPhase.CONSEQUENCE -> "CONSEQUENCE!"
    }
    val headerFill = when (session.phase) {
        TodPhase.CHOICE -> PicoGold
        TodPhase.REVEAL -> if (session.activeCardType == CardType.TRUTH) PicoGold else PicoGold
        TodPhase.CONSEQUENCE -> PicoMagenta
    }

    val currentPlayer = session.currentPlayer
    val topForeground = picoboomForegroundOn(topBg)
    val audio = LocalPartyAudio.current
    val todTension = when {
        session.phase == TodPhase.CONSEQUENCE && session.consequenceSpinning -> 0.85f
        session.phase == TodPhase.CONSEQUENCE -> 0.65f
        session.currentConsecutiveDares >= 1 -> 0.40f
        else -> 0f
    }

    PartyAudioEffect(
        mood = if (session.phase == TodPhase.CONSEQUENCE) AudioMood.TENSION_FAST else AudioMood.ARCADE_ENERGETIC,
        tensionLevel = todTension
    )

    LaunchedEffect(session.phase, session.flipTrigger) {
        if (session.phase == TodPhase.REVEAL) {
            audio.playSfx(SfxKind.CARD_FLIP)
        }
    }

    LaunchedEffect(session.phase, session.spinningDisplayPlayer, session.consequenceSpinning) {
        if (session.phase == TodPhase.CONSEQUENCE) {
            if (session.consequenceSpinning) {
                audio.playSfx(SfxKind.TIMER_TICK)
            } else {
                audio.playSfx(SfxKind.TWIST_REVEAL)
            }
        }
    }

    AnimatedGradientBackdrop(
        topColor = topBg,
        bottomColor = bottomBg,
        tensionLevel = todTension
    ) {
        Column(
            modifier = Modifier
                .fillMaxSize()
                .windowInsetsPadding(WindowInsets.safeDrawing)
                .padding(start = 20.dp, end = 20.dp, top = 20.dp, bottom = 26.dp)
                .widthIn(max = 580.dp)
                .align(Alignment.Center),
            horizontalAlignment = Alignment.CenterHorizontally
        ) {
            FullBleedTopBar(
                onExit = { showExitDialog = true },
                exitTestTag = "tod_exit_button",
                buttonContainerColor = themeColors.panelBg,
                centerContent = {
                    Surface(
                        shape = RoundedCornerShape(50),
                        color = themeColors.panelBg,
                        border = BorderStroke(2.5.dp, picoboomOutlineFor(topBg, SlateBorder))
                    ) {
                        Text(
                            text = "${session.groupName} • Turn ${session.turnNumber}",
                            fontFamily = RubikFontFamily,
                            fontWeight = FontWeight.Black,
                            fontSize = 13.sp,
                            color = themeColors.primaryText,
                            maxLines = 1,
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
                        testTag = "tod_help_button"
                    )
                    StickerIconButton(
                        iconKind = StickerIconKind.SETTINGS_GEAR,
                        contentDescription = "Decks & Categories",
                        onClick = { showInGameSettings = true },
                        containerColor = PicoCobalt,
                        hapticsEnabled = hapticsEnabled,
                        testTag = "tod_ingame_settings_button"
                    )
                }
            )

            Spacer(modifier = Modifier.height(6.dp))

            DoubleOutlinedStickerText(
                text = headerTitle,
                fontSize = if (session.phase == TodPhase.CONSEQUENCE) 30.sp else 36.sp,
                fillColor = headerFill
            )

            if (currentPlayer != null && session.phase != TodPhase.CONSEQUENCE) {
                rememberMotionTiltReferee(
                    enabled = session.phase == TodPhase.CHOICE,
                    detectTilt = false,
                    detectShake = true,
                    hapticsEnabled = hapticsEnabled,
                    onGesture = { gesture ->
                        if (gesture == MotionGesture.SHAKE_ACTION) {
                            if (kotlin.random.Random.nextBoolean()) onPickTruth() else onPickDare()
                        }
                    }
                )
                Spacer(modifier = Modifier.height(6.dp))
                ModeRefereeBadge(mode = MainGameMode.TRUTH_OR_DARE)
                Spacer(modifier = Modifier.height(8.dp))
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.Center
                ) {
                    PlayerAvatar(
                        name = currentPlayer.name,
                        photoDataUrl = currentPlayer.photoDataUrl,
                        size = 44.dp
                    )
                    Spacer(modifier = Modifier.width(10.dp))
                    Column {
                        Text(
                            text = "${currentPlayer.name}'s Turn",
                            fontFamily = RubikFontFamily,
                            fontWeight = FontWeight.Black,
                            fontSize = 18.sp,
                            color = topForeground
                        )
                        if (session.currentConsecutiveDares >= 1 && session.phase == TodPhase.CHOICE) {
                            Surface(
                                shape = RoundedCornerShape(50),
                                color = PicoGold,
                                border = BorderStroke(2.dp, PicoGoldLip)
                            ) {
                                Text(
                                    text = "1 Dare streak — next = Consequence",
                                    fontFamily = NunitoFontFamily,
                                    fontWeight = FontWeight.ExtraBold,
                                    fontSize = 11.sp,
                                    color = PicoGoldText,
                                    modifier = Modifier.padding(horizontal = 8.dp, vertical = 2.dp)
                                )
                            }
                        }
                    }
                }
            }

            Spacer(modifier = Modifier.height(12.dp))

            Box(
                modifier = Modifier
                    .weight(1f)
                    .fillMaxWidth(),
                contentAlignment = Alignment.Center
            ) {
                when (session.phase) {
                    TodPhase.CHOICE -> TodChoiceContent(
                        session = session,
                        hapticsEnabled = hapticsEnabled,
                        onPickTruth = onPickTruth,
                        onPickDare = onPickDare
                    )

                    TodPhase.REVEAL -> TodRevealContent(
                        session = session,
                        hapticsEnabled = hapticsEnabled,
                        onToggleFollowUp = onToggleFollowUp,
                        onDone = onNextTurn
                    )

                    TodPhase.CONSEQUENCE -> ConsequenceContent(
                        session = session,
                        hapticsEnabled = hapticsEnabled,
                        onDone = onNextTurn
                    )
                }
            }
        }

        PicoboomLookAwayDrawerOverlay(
            visible = showPassDrawer,
            mascot = MascotKind.BLAZE_STAR,
            headline = "PASS PHONE!",
            badgeText = "",
            playerName = currentPlayer?.name ?: "NEXT PLAYER",
            playerPhoto = currentPlayer?.photoDataUrl.orEmpty(),
            subtitle = "Pass to ${currentPlayer?.name ?: "next player"}",
            primaryButtonText = "READY",
            onPrimaryClick = { acknowledgedTurn = session.turnNumber },
            accentColor = PicoMagenta,
            primaryButtonColor = PicoLime,
            primaryStickerIcon = StickerIconKind.PLAY_TRIANGLE,
            hapticsEnabled = hapticsEnabled,
            testTag = "tod_pass_ready_button"
        )
    }

    if (showTutorial) {
        InGameTutorialDialog(
            mode = MainGameMode.TRUTH_OR_DARE,
            hapticsEnabled = hapticsEnabled,
            onDismiss = { showTutorial = false }
        )
    }

    if (showInGameSettings) {
        InGameDecksCategoriesDialog(
            allDecks = allDecks,
            selectedDeckIds = selectedDeckIds,
            excludedCategoryIds = excludedCategoryIds,
            onToggleDeck = onToggleDeckMidGame,
            onToggleCategory = onToggleCategoryMidGame,
            onOpenDeckStudio = {
                showInGameSettings = false
                onOpenDeckStudio()
            },
            onDismiss = { showInGameSettings = false }
        )
    }

    if (showExitDialog) {
        PicoboomQuitSheet(
            title = "QUIT GAME?",
            subtitle = "Exit Truth or Dare back to game modes?",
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
private fun TodChoiceContent(
    session: TodSessionState,
    hapticsEnabled: Boolean,
    onPickTruth: () -> Unit,
    onPickDare: () -> Unit
) {
    val themeColors = PicoboomTheme.colors
    val dareWillTriggerConsequence = session.currentConsecutiveDares >= 1

    Column(
        modifier = Modifier
            .fillMaxSize()
            .verticalScroll(rememberScrollState()),
        horizontalAlignment = Alignment.CenterHorizontally,
        verticalArrangement = Arrangement.Center
    ) {
        DeepGameMascot(
            kind = MascotKind.BLAZE_STAR,
            mood = if (dareWillTriggerConsequence) MascotMood.ALERT else MascotMood.CELEBRATING,
            size = 96.dp
        )
        Spacer(modifier = Modifier.height(14.dp))
        DoubleOutlinedStickerText(
            text = if (dareWillTriggerConsequence) "CONSEQUENCE NEXT!" else "PICK ONE",
            fontSize = 24.sp,
            fillColor = PureWhite,
            outerStrokeDp = 8.dp,
            innerStrokeDp = 4.5.dp,
            shadowOffsetDp = 3.dp
        )

        Spacer(modifier = Modifier.height(22.dp))

        ChunkyPillButton(
            text = "TRUTH",
            onClick = onPickTruth,
            enabled = session.truthPool.isNotEmpty(),
            containerColor = PicoCobalt,
            contentColor = PureWhite,
            height = 82.dp,
            fontSize = 28.sp,
            hapticsEnabled = hapticsEnabled,
            modifier = Modifier.fillMaxWidth(),
            testTag = "tod_truth_button"
        )

        Spacer(modifier = Modifier.height(18.dp))

        ChunkyPillButton(
            text = if (dareWillTriggerConsequence) "CONSEQUENCE!" else "DARE",
            onClick = onPickDare,
            enabled = dareWillTriggerConsequence || session.darePool.isNotEmpty(),
            containerColor = if (dareWillTriggerConsequence) PicoViolet else PicoGold,
            contentColor = if (dareWillTriggerConsequence) PureWhite else PicoGoldText,
            height = 82.dp,
            fontSize = if (dareWillTriggerConsequence) 23.sp else 28.sp,
            hapticsEnabled = hapticsEnabled,
            modifier = Modifier.fillMaxWidth(),
            testTag = "tod_dare_button"
        )
    }
}

@Composable
private fun TodRevealContent(
    session: TodSessionState,
    hapticsEnabled: Boolean,
    onToggleFollowUp: () -> Unit,
    onDone: () -> Unit
) {
    val themeColors = PicoboomTheme.colors
    val density = LocalDensity.current.density
    val reducedMotion = LocalReducedMotion.current
    val rotationYAnim = remember { Animatable(90f) }

    LaunchedEffect(session.flipTrigger) {
        if (reducedMotion) {
            rotationYAnim.snapTo(0f)
        } else {
            rotationYAnim.snapTo(90f)
            rotationYAnim.animateTo(
                targetValue = 0f,
                animationSpec = spring(
                    dampingRatio = Spring.DampingRatioLowBouncy,
                    stiffness = Spring.StiffnessMediumLow
                )
            )
        }
    }

    Column(
        modifier = Modifier
            .fillMaxSize()
            .graphicsLayer {
                rotationY = rotationYAnim.value
                cameraDistance = 12f * density
            },
        horizontalAlignment = Alignment.CenterHorizontally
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
                kind = MascotKind.BLAZE_STAR,
                mood = if (session.activeCardType == CardType.DARE) MascotMood.ALERT else MascotMood.CELEBRATING,
                size = 86.dp
            )

            Spacer(modifier = Modifier.height(14.dp))

            ArcadePanelCard(
                containerColor = themeColors.panelBg,
                cornerRadius = 26.dp,
                lipHeight = 6.dp,
                modifier = Modifier.fillMaxWidth()
            ) {
                Column(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(22.dp),
                    horizontalAlignment = Alignment.CenterHorizontally,
                    verticalArrangement = Arrangement.spacedBy(10.dp)
                ) {
                    if (session.activeCategoryName.isNotBlank()) {
                        val badgeBg = if (session.activeCardType == CardType.TRUTH) PicoTeal else PicoMagenta
                        Surface(
                            shape = RoundedCornerShape(50),
                            color = badgeBg,
                            border = BorderStroke(2.dp, picoboomOutlineFor(badgeBg))
                        ) {
                            Text(
                                text = "${session.activeCardType.label.uppercase()} • ${session.activeCategoryName.uppercase()}",
                                fontFamily = RubikFontFamily,
                                fontWeight = FontWeight.Black,
                                fontSize = 12.sp,
                                color = picoboomForegroundOn(badgeBg, themeColors.isDark),
                                modifier = Modifier.padding(horizontal = 12.dp, vertical = 5.dp)
                            )
                        }
                    }

                    Text(
                        text = session.activePrompt,
                        fontFamily = RubikFontFamily,
                        fontWeight = FontWeight.Black,
                        fontSize = if (session.activePrompt.length > 90) 22.sp else 27.sp,
                        lineHeight = if (session.activePrompt.length > 90) 29.sp else 35.sp,
                        color = themeColors.primaryText,
                        textAlign = TextAlign.Center
                    )
                }
            }

            if (session.activeFollowUp.isNotBlank()) {
                Spacer(modifier = Modifier.height(16.dp))
                Surface(
                    onClick = onToggleFollowUp,
                    shape = RoundedCornerShape(50),
                    color = PicoGold,
                    border = BorderStroke(3.dp, PicoGoldLip),
                    modifier = Modifier.height(48.dp)
                ) {
                    Row(
                        modifier = Modifier.padding(horizontal = 18.dp),
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        StickerIcon(
                            kind = StickerIconKind.SEARCH_GLASS,
                            contentDescription = "Follow-up",
                            size = 18.dp
                        )
                        Spacer(modifier = Modifier.width(8.dp))
                        Text(
                            text = if (session.followUpRevealed) "HIDE FOLLOW-UP" else "FOLLOW-UP",
                            fontFamily = RubikFontFamily,
                            fontWeight = FontWeight.Black,
                            fontSize = 14.sp,
                            color = PicoGoldText
                        )
                    }
                }

                AnimatedVisibility(
                    visible = session.followUpRevealed,
                    enter = expandVertically(tween(240, easing = FastOutSlowInEasing)) + fadeIn(),
                    exit = fadeOut()
                ) {
                    ArcadePanelCard(
                        containerColor = PicoViolet,
                        cornerRadius = 20.dp,
                        lipHeight = 4.dp,
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(top = 12.dp)
                    ) {
                        Text(
                            text = session.activeFollowUp,
                            fontFamily = NunitoFontFamily,
                            fontWeight = FontWeight.Bold,
                            fontSize = 17.sp,
                            lineHeight = 23.sp,
                            color = PureWhite,
                            textAlign = TextAlign.Center,
                            modifier = Modifier.padding(16.dp)
                        )
                    }
                }
            }
        }

        Spacer(modifier = Modifier.height(12.dp))

        ChunkyPillButton(
            text = "NEXT",
            onClick = onDone,
            containerColor = PicoLime,
            contentColor = JetInk,
            stickerIcon = StickerIconKind.FORWARD_ARROW,
            height = 62.dp,
            fontSize = 20.sp,
            hapticsEnabled = hapticsEnabled,
            modifier = Modifier.fillMaxWidth(),
            testTag = "tod_done_next_turn_button"
        )
    }
}

@Composable
private fun ConsequenceContent(
    session: TodSessionState,
    hapticsEnabled: Boolean,
    onDone: () -> Unit
) {
    val themeColors = PicoboomTheme.colors
    val targetPlayer = session.currentPlayer
    val displayPlayer = if (session.consequenceSpinning) {
        session.spinningDisplayPlayer
    } else {
        session.consequenceQuestioner ?: session.spinningDisplayPlayer
    }

    Column(
        modifier = Modifier.fillMaxSize(),
        horizontalAlignment = Alignment.CenterHorizontally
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
                kind = MascotKind.BLAZE_STAR,
                mood = MascotMood.ALERT,
                size = 88.dp
            )
            Spacer(modifier = Modifier.height(10.dp))
            Surface(
                shape = RoundedCornerShape(50),
                color = PicoMagenta,
                border = BorderStroke(2.5.dp, PicoMagentaLip)
            ) {
                Text(
                    text = "2 DARES IN A ROW",
                    fontFamily = RubikFontFamily,
                    fontWeight = FontWeight.Black,
                    fontSize = 13.sp,
                    color = PureWhite,
                    modifier = Modifier.padding(horizontal = 14.dp, vertical = 6.dp)
                )
            }

            Spacer(modifier = Modifier.height(22.dp))

            if (displayPlayer != null && targetPlayer != null) {
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.Center
                ) {
                    PlayerAvatar(
                        name = displayPlayer.name,
                        photoDataUrl = displayPlayer.photoDataUrl,
                        size = 80.dp
                    )
                    Spacer(modifier = Modifier.width(16.dp))
                    StickerIcon(kind = StickerIconKind.FORWARD_ARROW, size = 34.dp)
                    Spacer(modifier = Modifier.width(16.dp))
                    PlayerAvatar(
                        name = targetPlayer.name,
                        photoDataUrl = targetPlayer.photoDataUrl,
                        size = 80.dp
                    )
                }

                Spacer(modifier = Modifier.height(22.dp))

                ArcadePanelCard(
                    containerColor = themeColors.panelBg,
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Column(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(20.dp),
                        horizontalAlignment = Alignment.CenterHorizontally
                    ) {
                        if (session.consequenceSpinning) {
                            Text(
                                text = "Picking ${displayPlayer.name}...",
                                fontFamily = RubikFontFamily,
                                fontWeight = FontWeight.Black,
                                fontSize = 26.sp,
                                color = themeColors.primaryText,
                                textAlign = TextAlign.Center
                            )
                        } else {
                            Text(
                                text = "${displayPlayer.name} asks ${targetPlayer.name} live!",
                                fontFamily = RubikFontFamily,
                                fontWeight = FontWeight.Black,
                                fontSize = 25.sp,
                                lineHeight = 32.sp,
                                color = themeColors.primaryText,
                                textAlign = TextAlign.Center
                            )
                        }
                    }
                }
            }
        }

        Spacer(modifier = Modifier.height(12.dp))

        ChunkyPillButton(
            text = "NEXT",
            onClick = onDone,
            enabled = !session.consequenceSpinning,
            containerColor = PicoLime,
            contentColor = JetInk,
            stickerIcon = StickerIconKind.FORWARD_ARROW,
            height = 62.dp,
            fontSize = 20.sp,
            hapticsEnabled = hapticsEnabled,
            modifier = Modifier.fillMaxWidth(),
            testTag = "consequence_done_button"
        )
    }
}

@OptIn(ExperimentalLayoutApi::class)
@Composable
private fun InGameDecksCategoriesDialog(
    allDecks: List<DeckFull>,
    selectedDeckIds: Set<String>,
    excludedCategoryIds: Set<String>,
    onToggleDeck: (String) -> Unit,
    onToggleCategory: (String) -> Unit,
    onOpenDeckStudio: () -> Unit,
    onDismiss: () -> Unit
) {
    val themeColors = PicoboomTheme.colors
    AlertDialog(
        onDismissRequest = onDismiss,
        containerColor = themeColors.panelBg,
        titleContentColor = themeColors.primaryText,
        textContentColor = themeColors.secondaryText,
        title = {
            Text(
                text = "Decks & Categories",
                fontFamily = RubikFontFamily,
                fontWeight = FontWeight.Black,
                fontSize = 22.sp
            )
        },
        text = {
            Column(
                modifier = Modifier.verticalScroll(rememberScrollState()),
                verticalArrangement = Arrangement.spacedBy(12.dp)
            ) {
                allDecks.forEach { df ->
                    val deckSelected = df.deck.id in selectedDeckIds
                    val cardBg = if (deckSelected) PicoTeal else themeColors.panelBg
                    ArcadePanelCard(
                        containerColor = cardBg,
                        cornerRadius = 18.dp,
                        lipHeight = 3.dp,
                        modifier = Modifier.fillMaxWidth()
                    ) {
                        Column(modifier = Modifier.padding(12.dp)) {
                            Row(
                                verticalAlignment = Alignment.CenterVertically,
                                horizontalArrangement = Arrangement.SpaceBetween,
                                modifier = Modifier.fillMaxWidth()
                            ) {
                                Text(
                                    text = "${df.deck.emoji} ${df.deck.name}",
                                    fontFamily = RubikFontFamily,
                                    fontWeight = FontWeight.Black,
                                    fontSize = 15.sp,
                                    color = picoboomForegroundOn(cardBg, themeColors.isDark),
                                    modifier = Modifier.weight(1f)
                                )
                                FilterChip(
                                    selected = deckSelected,
                                    onClick = { onToggleDeck(df.deck.id) },
                                    modifier = Modifier.heightIn(min = 48.dp),
                                    border = FilterChipDefaults.filterChipBorder(
                                        enabled = true,
                                        selected = deckSelected,
                                        borderColor = SlateBorder,
                                        selectedBorderColor = PicoLimeLip
                                    ),
                                    label = {
                                        Text(
                                            if (deckSelected) "Active" else "Off",
                                            fontFamily = RubikFontFamily,
                                            fontWeight = FontWeight.Black
                                        )
                                    },
                                    colors = FilterChipDefaults.filterChipColors(
                                        selectedContainerColor = PicoLime,
                                        selectedLabelColor = PicoLimeText,
                                        containerColor = themeColors.panelBg,
                                        labelColor = themeColors.secondaryText
                                    )
                                )
                            }

                            if (deckSelected && df.categories.isNotEmpty()) {
                                Spacer(modifier = Modifier.height(6.dp))
                                FlowRow(
                                    horizontalArrangement = Arrangement.spacedBy(6.dp),
                                    verticalArrangement = Arrangement.spacedBy(4.dp)
                                ) {
                                    df.categories.forEach { cat ->
                                        val catActive = cat.id !in excludedCategoryIds
                                        FilterChip(
                                            selected = catActive,
                                            onClick = { onToggleCategory(cat.id) },
                                            modifier = Modifier.heightIn(min = 48.dp),
                                            border = FilterChipDefaults.filterChipBorder(
                                                enabled = true,
                                                selected = catActive,
                                                borderColor = SlateBorder,
                                                selectedBorderColor = PicoGoldLip
                                            ),
                                            label = {
                                                Text(
                                                    cat.name,
                                                    fontFamily = NunitoFontFamily,
                                                    fontWeight = FontWeight.Bold,
                                                    fontSize = 12.sp
                                                )
                                            },
                                            colors = FilterChipDefaults.filterChipColors(
                                                selectedContainerColor = PicoGold,
                                                selectedLabelColor = PicoGoldText,
                                                containerColor = themeColors.panelBg,
                                                labelColor = themeColors.secondaryText
                                            )
                                        )
                                    }
                                }
                            }
                        }
                    }
                }

                TextButton(
                    onClick = onOpenDeckStudio,
                    colors = ButtonDefaults.textButtonColors(
                        contentColor = if (themeColors.isDark) PicoTeal else PicoCobalt
                    )
                ) {
                    StickerIcon(kind = StickerIconKind.DECK_CARDS, size = 18.dp)
                    Spacer(Modifier.width(6.dp))
                    Text("Decks", fontFamily = RubikFontFamily, fontWeight = FontWeight.Black)
                }
            }
        },
        confirmButton = {
            TextButton(
                onClick = onDismiss,
                colors = ButtonDefaults.textButtonColors(
                    contentColor = if (themeColors.isDark) PicoTeal else PicoCobalt
                )
            ) {
                Text("DONE", fontFamily = RubikFontFamily, fontWeight = FontWeight.Black)
            }
        }
    )
}
