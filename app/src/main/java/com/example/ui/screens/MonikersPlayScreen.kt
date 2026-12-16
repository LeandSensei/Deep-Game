package com.example.ui.screens

import androidx.activity.compose.BackHandler
import androidx.compose.animation.animateColorAsState
import androidx.compose.animation.core.tween
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.clickable
import androidx.compose.foundation.horizontalScroll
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
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Checkbox
import androidx.compose.material3.CheckboxDefaults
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
import androidx.compose.ui.hapticfeedback.HapticFeedbackType
import androidx.compose.ui.platform.LocalHapticFeedback
import androidx.compose.ui.platform.LocalView
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.audio.AudioMood
import com.example.audio.LocalPartyAudio
import com.example.audio.PartyAudioEffect
import com.example.audio.SfxKind
import com.example.referee.ModeRefereeBadge
import com.example.referee.MotionGesture
import com.example.referee.VoiceRefereeMicBar
import com.example.referee.rememberMotionTiltReferee
import com.example.referee.rememberOfflineVoiceReferee
import com.example.data.MonikersDeckFull
import com.example.ui.components.AnimatedGradientBackdrop
import com.example.ui.components.ArcadePanelCard
import com.example.ui.components.ChunkyPillButton
import com.example.ui.components.DeepGameMascot
import com.example.ui.components.DoubleOutlinedStickerText
import com.example.ui.components.InGameTutorialDialog
import com.example.ui.components.LocalLoserConsequences
import com.example.ui.components.LoserConsequenceRouletteSheet
import com.example.ui.components.MascotKind
import com.example.ui.components.MascotMood
import com.example.ui.components.PicoboomQuitSheet
import com.example.ui.components.PlayerAvatar
import com.example.ui.components.PreGameLoserConsequenceCard
import com.example.ui.components.StickerIcon
import com.example.ui.components.StickerIconButton
import com.example.ui.components.StickerIconKind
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
import com.example.viewmodel.MainGameMode
import com.example.viewmodel.MonikersLastAction
import com.example.viewmodel.MonikersPhase
import com.example.viewmodel.MonikersPlayStyle
import com.example.viewmodel.MonikersRound
import com.example.viewmodel.MonikersRules
import com.example.viewmodel.MonikersSessionState
import com.example.viewmodel.MonikersTeam

private val IN_GAME_TIMER_CHOICES = listOf(30, 45, 60, 90, 120)

@Composable
fun MonikersPlayScreen(
    session: MonikersSessionState,
    allDecks: List<MonikersDeckFull>,
    selectedDeckIds: Set<String>,
    excludedCategoryIds: Set<String>,
    hapticsEnabled: Boolean,
    onStartTurn: () -> Unit,
    onGotIt: () -> Unit,
    onPass: () -> Unit,
    onUndo: () -> Unit = {},
    onToggleHint: () -> Unit,
    onProceedFromTimesUp: () -> Unit,
    onStartNextRound: () -> Unit,
    onPlayAgain: () -> Unit,
    onSetTimerSeconds: (Int) -> Unit,
    onToggleDeckMidGame: (String) -> Unit,
    onToggleCategoryMidGame: (String) -> Unit,
    onApplyNewDeckMidGame: () -> Unit,
    onOpenDeckStudio: () -> Unit,
    onExitGame: () -> Unit
) {
    val view = LocalView.current
    val haptic = LocalHapticFeedback.current
    DisposableEffect(view) {
        view.keepScreenOn = true
        onDispose { view.keepScreenOn = false }
    }

    LaunchedEffect(session.phase) {
        if (session.phase == MonikersPhase.TIMES_UP_LOCK && hapticsEnabled) {
            haptic.performHapticFeedback(HapticFeedbackType.LongPress)
        }
    }

    val loserConsequences = LocalLoserConsequences.current
    var showTutorialDialog by remember { mutableStateOf(false) }
    var showSettingsDialog by remember { mutableStateOf(false) }
    var showExitConfirm by remember { mutableStateOf(false) }
    var showConsequenceRoulette by remember { mutableStateOf(false) }
    var hasSpunGameOver by remember { mutableStateOf(false) }

    LaunchedEffect(session.phase, loserConsequences.enabled) {
        if (session.phase != MonikersPhase.GAME_OVER) {
            hasSpunGameOver = false
        } else if (loserConsequences.enabled && !hasSpunGameOver) {
            hasSpunGameOver = true
            showConsequenceRoulette = true
        }
    }

    BackHandler { showExitConfirm = true }

    val themeColors = PicoboomTheme.colors
    val targetTopBg = when (session.phase) {
        MonikersPhase.TIMES_UP_LOCK -> PicoMagenta
        MonikersPhase.ROUND_COMPLETE,
        MonikersPhase.GAME_OVER -> PicoLime
        MonikersPhase.READY_TURN,
        MonikersPhase.ACTIVE_TURN -> when (session.round) {
            MonikersRound.ROUND_1 -> PicoTangerine
            MonikersRound.ROUND_2 -> PicoGold
            MonikersRound.ROUND_3 -> PicoTeal
        }
    }
    val topBg by animateColorAsState(
        targetValue = targetTopBg,
        animationSpec = tween(durationMillis = 360),
        label = "monikersBgColor"
    )

    val mascotMood = when {
        session.phase == MonikersPhase.TIMES_UP_LOCK -> MascotMood.ALERT
        session.phase == MonikersPhase.ROUND_COMPLETE || session.phase == MonikersPhase.GAME_OVER -> MascotMood.CELEBRATING
        session.phase == MonikersPhase.ACTIVE_TURN && session.secondsRemaining <= 10 -> MascotMood.ALERT
        session.lastAction == MonikersLastAction.GOT_IT -> MascotMood.CELEBRATING
        else -> MascotMood.NEUTRAL
    }
    val audio = LocalPartyAudio.current
    val monikersTension = when {
        session.phase == MonikersPhase.TIMES_UP_LOCK -> 0.85f
        session.phase == MonikersPhase.ACTIVE_TURN && session.secondsRemaining <= 12 ->
            ((12 - session.secondsRemaining) / 12f).coerceIn(0f, 1f)
        else -> 0f
    }
    val celebratingRound = session.phase == MonikersPhase.ROUND_COMPLETE || session.phase == MonikersPhase.GAME_OVER

    PartyAudioEffect(
        mood = when {
            celebratingRound -> AudioMood.VICTORY_FANFARE
            session.phase == MonikersPhase.TIMES_UP_LOCK -> AudioMood.TENSION_FAST
            session.phase == MonikersPhase.ACTIVE_TURN && session.secondsRemaining <= 10 -> AudioMood.TENSION_FAST
            else -> AudioMood.ARCADE_ENERGETIC
        },
        tensionLevel = monikersTension
    )

    LaunchedEffect(session.phase) {
        when (session.phase) {
            MonikersPhase.TIMES_UP_LOCK -> audio.playSfx(SfxKind.BUZZER_BOOM)
            MonikersPhase.ROUND_COMPLETE, MonikersPhase.GAME_OVER -> audio.playSfx(SfxKind.WIN_FANFARE)
            else -> Unit
        }
    }

    LaunchedEffect(session.phase, session.secondsRemaining) {
        if (session.phase == MonikersPhase.ACTIVE_TURN && session.secondsRemaining in 1..10) {
            audio.playSfx(if (session.secondsRemaining <= 5) SfxKind.TIMER_URGENT else SfxKind.TIMER_TICK)
        }
    }

    AnimatedGradientBackdrop(
        topColor = topBg,
        bottomColor = themeColors.stageBg,
        tensionLevel = monikersTension,
        celebrating = celebratingRound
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
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                StickerIconButton(
                    iconKind = StickerIconKind.BACK_ARROW,
                    contentDescription = "Exit Game",
                    onClick = { showExitConfirm = true },
                    containerColor = themeColors.panelBg,
                    hapticsEnabled = hapticsEnabled,
                    testTag = "monikers_exit_button"
                )

                Surface(
                    shape = RoundedCornerShape(50),
                    color = themeColors.panelBg,
                    border = BorderStroke(2.5.dp, themeColors.borderInk)
                ) {
                    Text(
                        text = "ROUND ${session.round.number}/3 • ${session.round.title}",
                        fontFamily = RubikFontFamily,
                        fontWeight = FontWeight.Black,
                        fontSize = 12.sp,
                        color = themeColors.primaryText,
                        modifier = Modifier.padding(horizontal = 14.dp, vertical = 8.dp)
                    )
                }

                Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                    StickerIconButton(
                        iconKind = StickerIconKind.HELP_QUESTION,
                        contentDescription = "How to Play",
                        onClick = { showTutorialDialog = true },
                        containerColor = PicoGold,
                        hapticsEnabled = hapticsEnabled,
                        testTag = "monikers_help_button"
                    )
                    StickerIconButton(
                        iconKind = StickerIconKind.SETTINGS_GEAR,
                        contentDescription = "Deck & Timer Settings",
                        onClick = { showSettingsDialog = true },
                        containerColor = PicoViolet,
                        hapticsEnabled = hapticsEnabled,
                        testTag = "monikers_settings_button"
                    )
                }
            }

            Spacer(modifier = Modifier.height(10.dp))

            MonikersScoreboardStrip(session = session)

            Spacer(modifier = Modifier.height(10.dp))

            Box(
                modifier = Modifier
                    .weight(1f)
                    .fillMaxWidth(),
                contentAlignment = Alignment.Center
            ) {
                when (session.phase) {
                    MonikersPhase.READY_TURN -> {
                        val holder = session.currentClueGiver
                        Column(
                            modifier = Modifier
                                .fillMaxWidth()
                                .verticalScroll(rememberScrollState()),
                            horizontalAlignment = Alignment.CenterHorizontally,
                            verticalArrangement = Arrangement.spacedBy(14.dp)
                        ) {
                            DeepGameMascot(
                                kind = MascotKind.MONIKER_MASK,
                                mood = mascotMood,
                                size = 80.dp
                            )

                            if (holder != null) {
                                PlayerAvatar(
                                    name = holder.name,
                                    photoDataUrl = holder.photoDataUrl,
                                    size = 64.dp
                                )
                            }

                            DoubleOutlinedStickerText(
                                text = session.activeHolderLabel.uppercase(),
                                fontSize = 26.sp,
                                fillColor = PicoGold
                            )

                            ArcadePanelCard(
                                containerColor = themeColors.panelBg,
                                cornerRadius = 24.dp,
                                lipHeight = 5.dp,
                                modifier = Modifier.fillMaxWidth()
                            ) {
                                Column(
                                    modifier = Modifier
                                        .fillMaxWidth()
                                        .padding(18.dp),
                                    horizontalAlignment = Alignment.CenterHorizontally,
                                    verticalArrangement = Arrangement.spacedBy(6.dp)
                                ) {
                                    Text(
                                        text = "ROUND ${session.round.number}: ${session.round.title}",
                                        fontFamily = RubikFontFamily,
                                        fontWeight = FontWeight.Black,
                                        fontSize = 15.sp,
                                        color = themeColors.primaryText
                                    )
                                    Text(
                                        text = session.round.rule,
                                        fontFamily = NunitoFontFamily,
                                        fontWeight = FontWeight.Bold,
                                        fontSize = 15.sp,
                                        color = themeColors.secondaryText,
                                        textAlign = TextAlign.Center
                                    )
                                    Text(
                                        text = "${session.roundPile.size} cards left in pile",
                                        fontFamily = RubikFontFamily,
                                        fontWeight = FontWeight.Black,
                                        fontSize = 13.sp,
                                        color = themeColors.primaryText
                                    )
                                }
                            }
                        }
                    }

                    MonikersPhase.ACTIVE_TURN -> {
                        val currentCard = session.currentCard
                        val isLowTime = session.secondsRemaining <= 10
                        val timerBg = if (isLowTime) PicoMagenta else themeColors.panelBg
                        val voiceController = rememberOfflineVoiceReferee(
                            active = session.phase == MonikersPhase.ACTIVE_TURN,
                            forbiddenWords = listOfNotNull(currentCard?.name),
                            hapticsEnabled = hapticsEnabled,
                            onForbiddenSpoken = { _, _ ->
                                audio.playSfx(SfxKind.BUZZER_BOOM)
                                onPass()
                            }
                        )
                        rememberMotionTiltReferee(
                            enabled = session.phase == MonikersPhase.ACTIVE_TURN,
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
                        Column(
                            modifier = Modifier.fillMaxSize(),
                            horizontalAlignment = Alignment.CenterHorizontally,
                            verticalArrangement = Arrangement.SpaceBetween
                        ) {
                            Column(horizontalAlignment = Alignment.CenterHorizontally) {
                                ModeRefereeBadge(mode = MainGameMode.MONIKERS)
                                Spacer(modifier = Modifier.height(6.dp))
                                Surface(
                                    shape = RoundedCornerShape(50),
                                    color = timerBg,
                                    border = BorderStroke(3.dp, themeColors.borderInk)
                                ) {
                                    Row(
                                        modifier = Modifier.padding(horizontal = 22.dp, vertical = 6.dp),
                                        verticalAlignment = Alignment.CenterVertically,
                                        horizontalArrangement = Arrangement.spacedBy(8.dp)
                                    ) {
                                        StickerIcon(kind = StickerIconKind.TIMER_CLOCK, size = 24.dp)
                                        Text(
                                            text = formatMonikersTime(session.secondsRemaining),
                                            fontFamily = RubikFontFamily,
                                            fontWeight = FontWeight.Black,
                                            fontSize = 34.sp,
                                            color = picoboomForegroundOn(timerBg, themeColors.isDark)
                                        )
                                    }
                                }
                                Spacer(modifier = Modifier.height(6.dp))
                                Text(
                                    text = "${session.activeHolderLabel} • ${session.roundPile.size} left",
                                    fontFamily = NunitoFontFamily,
                                    fontWeight = FontWeight.Bold,
                                    fontSize = 13.sp,
                                    color = picoboomForegroundOn(topBg, themeColors.isDark)
                                )
                            }

                            ArcadePanelCard(
                                containerColor = themeColors.panelBg,
                                cornerRadius = 28.dp,
                                lipHeight = 6.dp,
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .weight(1f)
                                    .padding(vertical = 12.dp),
                                testTag = "monikers_active_card"
                            ) {
                                Column(
                                    modifier = Modifier
                                        .fillMaxSize()
                                        .padding(22.dp),
                                    horizontalAlignment = Alignment.CenterHorizontally,
                                    verticalArrangement = Arrangement.Center
                                ) {
                                    DeepGameMascot(
                                        kind = MascotKind.MONIKER_MASK,
                                        mood = mascotMood,
                                        tensionLevel = monikersTension,
                                        size = 56.dp
                                    )

                                    Spacer(modifier = Modifier.height(14.dp))

                                    Text(
                                        text = currentCard?.name.orEmpty(),
                                        fontFamily = RubikFontFamily,
                                        fontWeight = FontWeight.Black,
                                        fontSize = 32.sp,
                                        lineHeight = 36.sp,
                                        color = themeColors.primaryText,
                                        textAlign = TextAlign.Center
                                    )

                                    if (!currentCard?.hint.isNullOrBlank()) {
                                        Spacer(modifier = Modifier.height(14.dp))
                                        if (session.showHint) {
                                            Text(
                                                text = currentCard.hint.orEmpty(),
                                                fontFamily = NunitoFontFamily,
                                                fontWeight = FontWeight.Bold,
                                                fontSize = 15.sp,
                                                color = themeColors.secondaryText,
                                                textAlign = TextAlign.Center,
                                                maxLines = 3,
                                                overflow = TextOverflow.Ellipsis
                                            )
                                        }
                                        Spacer(modifier = Modifier.height(8.dp))
                                        Surface(
                                            onClick = onToggleHint,
                                            shape = RoundedCornerShape(50),
                                            color = PicoGold,
                                            border = BorderStroke(2.5.dp, themeColors.borderInk),
                                            modifier = Modifier.height(48.dp)
                                        ) {
                                            Row(
                                                modifier = Modifier.padding(horizontal = 16.dp),
                                                verticalAlignment = Alignment.CenterVertically
                                            ) {
                                                StickerIcon(
                                                    kind = if (session.showHint) StickerIconKind.EYE_HIDE else StickerIconKind.EYE_PEEK,
                                                    contentDescription = "Toggle hint",
                                                    size = 18.dp
                                                )
                                                Spacer(Modifier.width(6.dp))
                                                Text(
                                                    text = if (session.showHint) "HIDE HINT" else "SHOW HINT",
                                                    fontFamily = RubikFontFamily,
                                                    fontWeight = FontWeight.Black,
                                                    fontSize = 12.sp,
                                                    color = JetInk
                                                )
                                            }
                                        }
                                    }
                                }
                            }
                            VoiceRefereeMicBar(
                                controller = voiceController,
                                onManualBuzz = {
                                    audio.playSfx(SfxKind.BUZZER_BOOM)
                                    onPass()
                                },
                                hapticsEnabled = hapticsEnabled
                            )
                        }
                    }

                    MonikersPhase.TIMES_UP_LOCK -> {
                        Column(
                            modifier = Modifier
                                .fillMaxWidth()
                                .verticalScroll(rememberScrollState()),
                            horizontalAlignment = Alignment.CenterHorizontally,
                            verticalArrangement = Arrangement.spacedBy(14.dp)
                        ) {
                            DeepGameMascot(
                                kind = MascotKind.MONIKER_MASK,
                                mood = MascotMood.ALERT,
                                size = 86.dp
                            )

                            DoubleOutlinedStickerText(
                                text = "TIME'S UP!",
                                fontSize = 36.sp,
                                fillColor = PicoMagenta
                            )

                            ArcadePanelCard(
                                containerColor = themeColors.panelBg,
                                modifier = Modifier.fillMaxWidth()
                            ) {
                                Column(
                                    modifier = Modifier
                                        .fillMaxWidth()
                                        .padding(18.dp),
                                    horizontalAlignment = Alignment.CenterHorizontally,
                                    verticalArrangement = Arrangement.spacedBy(6.dp)
                                ) {
                                    Text(
                                        text = "Pass the phone to ${session.activeHolderLabel}",
                                        fontFamily = RubikFontFamily,
                                        fontWeight = FontWeight.Black,
                                        fontSize = 19.sp,
                                        color = themeColors.primaryText,
                                        textAlign = TextAlign.Center
                                    )
                                    Text(
                                        text = "Card hidden & sent to bottom of pile (${session.roundPile.size} left).",
                                        fontFamily = NunitoFontFamily,
                                        fontWeight = FontWeight.Bold,
                                        fontSize = 14.sp,
                                        color = themeColors.secondaryText,
                                        textAlign = TextAlign.Center
                                    )
                                }
                            }
                        }
                    }

                    MonikersPhase.ROUND_COMPLETE -> {
                        val nextRound = MonikersRules.nextRound(session.round)
                        Column(
                            modifier = Modifier
                                .fillMaxWidth()
                                .verticalScroll(rememberScrollState()),
                            horizontalAlignment = Alignment.CenterHorizontally,
                            verticalArrangement = Arrangement.spacedBy(14.dp)
                        ) {
                            DeepGameMascot(
                                kind = MascotKind.MONIKER_MASK,
                                mood = MascotMood.CELEBRATING,
                                size = 88.dp
                            )

                            DoubleOutlinedStickerText(
                                text = "ROUND ${session.round.number} CLEAR!",
                                fontSize = 30.sp,
                                fillColor = PicoGold
                            )

                            if (nextRound != null) {
                                ArcadePanelCard(
                                    containerColor = themeColors.panelBg,
                                    cornerRadius = 24.dp,
                                    lipHeight = 5.dp,
                                    modifier = Modifier.fillMaxWidth()
                                ) {
                                    Column(
                                        modifier = Modifier
                                            .fillMaxWidth()
                                            .padding(18.dp),
                                        horizontalAlignment = Alignment.CenterHorizontally,
                                        verticalArrangement = Arrangement.spacedBy(6.dp)
                                    ) {
                                        Text(
                                            text = "UP NEXT • ROUND ${nextRound.number}: ${nextRound.title}",
                                            fontFamily = RubikFontFamily,
                                            fontWeight = FontWeight.Black,
                                            fontSize = 15.sp,
                                            color = themeColors.primaryText,
                                            textAlign = TextAlign.Center
                                        )
                                        Text(
                                            text = nextRound.rule,
                                            fontFamily = NunitoFontFamily,
                                            fontWeight = FontWeight.Bold,
                                            fontSize = 14.sp,
                                            color = themeColors.secondaryText,
                                            textAlign = TextAlign.Center
                                        )
                                        Text(
                                            text = "All ${session.curatedCards.size} cards reshuffled!",
                                            fontFamily = RubikFontFamily,
                                            fontWeight = FontWeight.Black,
                                            fontSize = 13.sp,
                                            color = if (themeColors.isDark) PicoLime else PicoCobalt
                                        )
                                    }
                                }
                            }
                        }
                    }

                    MonikersPhase.GAME_OVER -> {
                        val headline = when (session.playStyle) {
                            MonikersPlayStyle.TEAMS -> when {
                                session.teamAScore > session.teamBScore -> "TEAM A WINS!"
                                session.teamBScore > session.teamAScore -> "TEAM B WINS!"
                                else -> "TIE GAME!"
                            }
                            MonikersPlayStyle.COOP -> "FINAL SCORE: ${session.coopScore}"
                        }
                        Column(
                            modifier = Modifier
                                .fillMaxWidth()
                                .verticalScroll(rememberScrollState()),
                            horizontalAlignment = Alignment.CenterHorizontally,
                            verticalArrangement = Arrangement.spacedBy(14.dp)
                        ) {
                            DeepGameMascot(
                                kind = MascotKind.MONIKER_MASK,
                                mood = MascotMood.CELEBRATING,
                                size = 94.dp
                            )

                            DoubleOutlinedStickerText(
                                text = headline,
                                fontSize = 34.sp,
                                fillColor = PicoGold
                            )

                            ArcadePanelCard(
                                containerColor = themeColors.panelBg,
                                cornerRadius = 24.dp,
                                lipHeight = 5.dp,
                                modifier = Modifier.fillMaxWidth()
                            ) {
                                Column(
                                    modifier = Modifier
                                        .fillMaxWidth()
                                        .padding(18.dp),
                                    horizontalAlignment = Alignment.CenterHorizontally,
                                    verticalArrangement = Arrangement.spacedBy(8.dp)
                                ) {
                                    Text(
                                        text = "ALL 3 ROUNDS COMPLETE",
                                        fontFamily = RubikFontFamily,
                                        fontWeight = FontWeight.Black,
                                        fontSize = 14.sp,
                                        color = themeColors.secondaryText
                                    )
                                    if (session.playStyle == MonikersPlayStyle.TEAMS) {
                                        Text(
                                            text = "Team A: ${session.teamAScore} pts • Team B: ${session.teamBScore} pts",
                                            fontFamily = RubikFontFamily,
                                            fontWeight = FontWeight.Black,
                                            fontSize = 18.sp,
                                            color = themeColors.primaryText
                                        )
                                    } else {
                                        Text(
                                            text = "Total Group Points: ${session.coopScore} across ${session.curatedCards.size} cards",
                                            fontFamily = RubikFontFamily,
                                            fontWeight = FontWeight.Black,
                                            fontSize = 17.sp,
                                            color = themeColors.primaryText,
                                            textAlign = TextAlign.Center
                                        )
                                    }
                                }
                            }
                        }
                    }
                }
            }

            Spacer(modifier = Modifier.height(10.dp))

            when (session.phase) {
                MonikersPhase.READY_TURN -> {
                    ChunkyPillButton(
                        text = "START ${session.timerSeconds}s TURN",
                        onClick = onStartTurn,
                        containerColor = PicoLime,
                        contentColor = JetInk,
                        stickerIcon = StickerIconKind.PLAY_TRIANGLE,
                        height = 64.dp,
                        fontSize = 20.sp,
                        hapticsEnabled = hapticsEnabled,
                        modifier = Modifier.fillMaxWidth(),
                        testTag = "monikers_start_turn_button"
                    )
                }

                MonikersPhase.ACTIVE_TURN -> {
                    Column(
                        modifier = Modifier.fillMaxWidth(),
                        verticalArrangement = Arrangement.spacedBy(8.dp),
                        horizontalAlignment = Alignment.CenterHorizontally
                    ) {
                        if (session.undoSnapshot != null) {
                            Surface(
                                onClick = onUndo,
                                shape = RoundedCornerShape(50),
                                color = themeColors.panelBg,
                                border = BorderStroke(2.5.dp, themeColors.borderInk),
                                modifier = Modifier
                                    .heightIn(min = 48.dp)
                                    .testTag("monikers_undo_button")
                            ) {
                                Row(
                                    modifier = Modifier.padding(horizontal = 18.dp, vertical = 10.dp),
                                    verticalAlignment = Alignment.CenterVertically,
                                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                                ) {
                                    StickerIcon(
                                        kind = StickerIconKind.UNDO_ARROW,
                                        contentDescription = "Undo last card",
                                        size = 18.dp
                                    )
                                    Text(
                                        text = "UNDO LAST CARD",
                                        fontFamily = RubikFontFamily,
                                        fontWeight = FontWeight.Black,
                                        fontSize = 13.sp,
                                        color = themeColors.primaryText
                                    )
                                }
                            }
                        }
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.spacedBy(12.dp)
                        ) {
                            ChunkyPillButton(
                                text = "PASS",
                                onClick = {
                                    audio.playSfx(SfxKind.CARD_FLIP)
                                    onPass()
                                },
                                containerColor = PicoMagenta,
                                contentColor = PureWhite,
                                stickerIcon = StickerIconKind.FORWARD_ARROW,
                                height = 64.dp,
                                fontSize = 19.sp,
                                hapticsEnabled = hapticsEnabled,
                                modifier = Modifier.weight(1f),
                                testTag = "monikers_pass_button"
                            )
                            ChunkyPillButton(
                                text = "GOT IT +1",
                                onClick = {
                                    audio.playSfx(SfxKind.SCORE_UP)
                                    onGotIt()
                                },
                                containerColor = PicoLime,
                                contentColor = JetInk,
                                stickerIcon = StickerIconKind.CHECK_YES,
                                height = 64.dp,
                                fontSize = 19.sp,
                                hapticsEnabled = hapticsEnabled,
                                modifier = Modifier.weight(1.3f),
                                testTag = "monikers_got_it_button"
                            )
                        }
                    }
                }

                MonikersPhase.TIMES_UP_LOCK -> {
                    ChunkyPillButton(
                        text = "PASS TO NEXT PLAYER",
                        onClick = onProceedFromTimesUp,
                        containerColor = PicoLime,
                        contentColor = JetInk,
                        stickerIcon = StickerIconKind.FORWARD_ARROW,
                        height = 64.dp,
                        fontSize = 18.sp,
                        hapticsEnabled = hapticsEnabled,
                        modifier = Modifier.fillMaxWidth(),
                        testTag = "monikers_unlock_next_button"
                    )
                }

                MonikersPhase.ROUND_COMPLETE -> {
                    val nextRound = MonikersRules.nextRound(session.round)
                    ChunkyPillButton(
                        text = "START ROUND ${nextRound?.number ?: 2}",
                        onClick = onStartNextRound,
                        containerColor = PicoGold,
                        contentColor = JetInk,
                        stickerIcon = StickerIconKind.PLAY_TRIANGLE,
                        height = 64.dp,
                        fontSize = 20.sp,
                        hapticsEnabled = hapticsEnabled,
                        modifier = Modifier.fillMaxWidth(),
                        testTag = "monikers_next_round_button"
                    )
                }

                MonikersPhase.GAME_OVER -> {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.spacedBy(12.dp)
                    ) {
                        ChunkyPillButton(
                            text = "MODES",
                            onClick = onExitGame,
                            containerColor = PicoCobalt,
                            contentColor = PureWhite,
                            height = 60.dp,
                            fontSize = 17.sp,
                            hapticsEnabled = hapticsEnabled,
                            modifier = Modifier.weight(1f),
                            testTag = "monikers_gameover_exit"
                        )
                        ChunkyPillButton(
                            text = "PLAY AGAIN",
                            onClick = onPlayAgain,
                            containerColor = PicoGold,
                            contentColor = JetInk,
                            stickerIcon = StickerIconKind.REFRESH_SPIN,
                            height = 60.dp,
                            fontSize = 17.sp,
                            hapticsEnabled = hapticsEnabled,
                            modifier = Modifier.weight(1.4f),
                            testTag = "monikers_play_again_button"
                        )
                    }
                }
            }
        }
    }

    if (showConsequenceRoulette) {
        val loserLabel = when (session.playStyle) {
            MonikersPlayStyle.TEAMS -> when {
                session.teamAScore < session.teamBScore -> "TEAM A"
                session.teamBScore < session.teamAScore -> "TEAM B"
                else -> "BOTH TEAMS"
            }
            MonikersPlayStyle.COOP -> "THE TEAM"
        }
        LoserConsequenceRouletteSheet(
            loserLabel = loserLabel,
            mascot = MascotKind.MONIKER_MASK,
            doneButtonText = "DONE",
            hapticsEnabled = hapticsEnabled,
            onDone = { showConsequenceRoulette = false }
        )
    }

    if (showTutorialDialog) {
        InGameTutorialDialog(
            mode = MainGameMode.MONIKERS,
            hapticsEnabled = hapticsEnabled,
            onDismiss = { showTutorialDialog = false }
        )
    }

    if (showSettingsDialog) {
        MonikersInGameSettingsDialog(
            timerSeconds = session.timerSeconds,
            allDecks = allDecks,
            selectedDeckIds = selectedDeckIds,
            excludedCategoryIds = excludedCategoryIds,
            hapticsEnabled = hapticsEnabled,
            onSetTimerSeconds = onSetTimerSeconds,
            onToggleDeck = onToggleDeckMidGame,
            onToggleCategory = onToggleCategoryMidGame,
            onApplyNewDeck = {
                onApplyNewDeckMidGame()
                showSettingsDialog = false
            },
            onOpenDeckStudio = {
                showSettingsDialog = false
                onOpenDeckStudio()
            },
            onDismiss = { showSettingsDialog = false }
        )
    }

    if (showExitConfirm) {
        PicoboomQuitSheet(
            title = "QUIT GAME?",
            subtitle = "Return from Monikers to mode select?",
            quitLabel = "Quit",
            keepPlayingLabel = "Keep Playing",
            onKeepPlaying = { showExitConfirm = false },
            onQuit = {
                showExitConfirm = false
                onExitGame()
            },
            hapticsEnabled = hapticsEnabled
        )
    }
}

@Composable
private fun MonikersScoreboardStrip(session: MonikersSessionState) {
    val themeColors = PicoboomTheme.colors
    when (session.playStyle) {
        MonikersPlayStyle.TEAMS -> {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(10.dp)
            ) {
                val teamAActive = session.activeTeam == MonikersTeam.TEAM_A
                val teamBActive = session.activeTeam == MonikersTeam.TEAM_B
                val teamABg = if (teamAActive) PicoMagenta else themeColors.panelBg
                val teamBBg = if (teamBActive) PicoCobalt else themeColors.panelBg
                val teamAFg = picoboomForegroundOn(teamABg, themeColors.isDark)
                val teamBFg = picoboomForegroundOn(teamBBg, themeColors.isDark)
                ArcadePanelCard(
                    containerColor = teamABg,
                    cornerRadius = 18.dp,
                    lipHeight = 4.dp,
                    modifier = Modifier.weight(1f)
                ) {
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(horizontal = 14.dp, vertical = 10.dp),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Text("TEAM A", fontFamily = RubikFontFamily, fontWeight = FontWeight.Black, fontSize = 13.sp, color = teamAFg)
                        Text("${session.teamAScore}", fontFamily = RubikFontFamily, fontWeight = FontWeight.Black, fontSize = 20.sp, color = teamAFg)
                    }
                }
                ArcadePanelCard(
                    containerColor = teamBBg,
                    cornerRadius = 18.dp,
                    lipHeight = 4.dp,
                    modifier = Modifier.weight(1f)
                ) {
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(horizontal = 14.dp, vertical = 10.dp),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Text("TEAM B", fontFamily = RubikFontFamily, fontWeight = FontWeight.Black, fontSize = 13.sp, color = teamBFg)
                        Text("${session.teamBScore}", fontFamily = RubikFontFamily, fontWeight = FontWeight.Black, fontSize = 20.sp, color = teamBFg)
                    }
                }
            }
        }

        MonikersPlayStyle.COOP -> {
            ArcadePanelCard(
                containerColor = themeColors.panelBg,
                cornerRadius = 18.dp,
                lipHeight = 4.dp,
                modifier = Modifier.fillMaxWidth()
            ) {
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(horizontal = 18.dp, vertical = 10.dp),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Text("CO-OP SCORE", fontFamily = RubikFontFamily, fontWeight = FontWeight.Black, fontSize = 14.sp, color = themeColors.primaryText)
                    Text(
                        text = "${session.coopScore} PTS",
                        fontFamily = RubikFontFamily,
                        fontWeight = FontWeight.Black,
                        fontSize = 18.sp,
                        color = if (themeColors.isDark) PicoLime else PicoCobalt
                    )
                }
            }
        }
    }
}

@Composable
private fun MonikersInGameSettingsDialog(
    timerSeconds: Int,
    allDecks: List<MonikersDeckFull>,
    selectedDeckIds: Set<String>,
    excludedCategoryIds: Set<String>,
    hapticsEnabled: Boolean,
    onSetTimerSeconds: (Int) -> Unit,
    onToggleDeck: (String) -> Unit,
    onToggleCategory: (String) -> Unit,
    onApplyNewDeck: () -> Unit,
    onOpenDeckStudio: () -> Unit,
    onDismiss: () -> Unit
) {
    val themeColors = PicoboomTheme.colors
    AlertDialog(
        onDismissRequest = onDismiss,
        containerColor = themeColors.panelBg,
        titleContentColor = themeColors.primaryText,
        textContentColor = themeColors.secondaryText,
        title = { Text("Monikers Settings", fontFamily = RubikFontFamily, fontWeight = FontWeight.Black, fontSize = 21.sp) },
        text = {
            Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
                PreGameLoserConsequenceCard(hapticsEnabled = hapticsEnabled)
                Text("Turn Timer", fontFamily = RubikFontFamily, fontWeight = FontWeight.Black, fontSize = 14.sp, color = themeColors.primaryText)
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .horizontalScroll(rememberScrollState()),
                    horizontalArrangement = Arrangement.spacedBy(6.dp)
                ) {
                    IN_GAME_TIMER_CHOICES.forEach { sec ->
                        val active = timerSeconds == sec
                        val pillBg = if (active) PicoGold else themeColors.panelBg
                        Surface(
                            onClick = { onSetTimerSeconds(sec) },
                            shape = RoundedCornerShape(50),
                            color = pillBg,
                            border = BorderStroke(2.5.dp, themeColors.borderInk),
                            modifier = Modifier.heightIn(min = 48.dp)
                        ) {
                            Box(contentAlignment = Alignment.Center, modifier = Modifier.padding(horizontal = 14.dp, vertical = 10.dp)) {
                                Text(
                                    text = "${sec}s",
                                    fontFamily = RubikFontFamily,
                                    fontWeight = FontWeight.Black,
                                    fontSize = 13.sp,
                                    color = picoboomForegroundOn(pillBg, themeColors.isDark)
                                )
                            }
                        }
                    }
                }

                Text("Decks & Categories", fontFamily = RubikFontFamily, fontWeight = FontWeight.Black, fontSize = 14.sp, color = themeColors.primaryText)

                LazyColumn(
                    modifier = Modifier
                        .fillMaxWidth()
                        .heightIn(max = 260.dp),
                    verticalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    items(allDecks, key = { it.deck.id }) { deckFull ->
                        val isDeckActive = deckFull.deck.id in selectedDeckIds
                        val deckBg = if (isDeckActive) PicoTeal else themeColors.panelBg
                        val deckFg = picoboomForegroundOn(deckBg, themeColors.isDark)
                        ArcadePanelCard(
                            containerColor = deckBg,
                            cornerRadius = 16.dp,
                            lipHeight = 3.dp,
                            modifier = Modifier.fillMaxWidth()
                        ) {
                            Column(modifier = Modifier.padding(10.dp)) {
                                Row(
                                    verticalAlignment = Alignment.CenterVertically,
                                    modifier = Modifier
                                        .fillMaxWidth()
                                        .clickable { onToggleDeck(deckFull.deck.id) }
                                ) {
                                    Checkbox(
                                        checked = isDeckActive,
                                        onCheckedChange = { onToggleDeck(deckFull.deck.id) },
                                        colors = CheckboxDefaults.colors(
                                            checkedColor = PicoLime,
                                            uncheckedColor = deckFg,
                                            checkmarkColor = JetInk
                                        )
                                    )
                                    Text("${deckFull.deck.emoji} ${deckFull.deck.name}", fontFamily = RubikFontFamily, fontWeight = FontWeight.Black, fontSize = 15.sp, color = deckFg)
                                }
                                if (isDeckActive && deckFull.categories.isNotEmpty()) {
                                    Column(modifier = Modifier.padding(start = 26.dp)) {
                                        deckFull.categories.forEach { cat ->
                                            val catActive = cat.id !in excludedCategoryIds
                                            Row(
                                                verticalAlignment = Alignment.CenterVertically,
                                                modifier = Modifier
                                                    .fillMaxWidth()
                                                    .clickable { onToggleCategory(cat.id) }
                                            ) {
                                                Checkbox(
                                                    checked = catActive,
                                                    onCheckedChange = { onToggleCategory(cat.id) },
                                                    colors = CheckboxDefaults.colors(
                                                        checkedColor = PicoCobalt,
                                                        uncheckedColor = deckFg,
                                                        checkmarkColor = PureWhite
                                                    )
                                                )
                                                Text(cat.name, fontFamily = NunitoFontFamily, fontWeight = FontWeight.Bold, fontSize = 13.sp, color = deckFg)
                                            }
                                        }
                                    }
                                }
                            }
                        }
                    }
                }

                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween
                ) {
                    TextButton(
                        onClick = onOpenDeckStudio,
                        colors = ButtonDefaults.textButtonColors(
                            contentColor = if (themeColors.isDark) PicoTeal else PicoCobalt
                        )
                    ) {
                        Text("Deck Studio", fontFamily = RubikFontFamily, fontWeight = FontWeight.Black)
                    }
                    TextButton(
                        onClick = onApplyNewDeck,
                        colors = ButtonDefaults.textButtonColors(
                            contentColor = if (themeColors.isDark) PicoLime else PicoCobalt
                        )
                    ) {
                        Text("Apply New Deck", fontFamily = RubikFontFamily, fontWeight = FontWeight.Black)
                    }
                }
            }
        },
        confirmButton = {
            TextButton(onClick = onDismiss, colors = ButtonDefaults.textButtonColors(contentColor = themeColors.primaryText)) {
                Text("CLOSE", fontFamily = RubikFontFamily, fontWeight = FontWeight.Black)
            }
        }
    )
}

private fun formatMonikersTime(totalSeconds: Int): String {
    val safe = totalSeconds.coerceAtLeast(0)
    val mins = safe / 60
    val secs = safe % 60
    return "$mins:${secs.toString().padStart(2, '0')}"
}
