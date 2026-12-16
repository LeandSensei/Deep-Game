package com.example.ui.screens

import androidx.activity.compose.BackHandler
import androidx.compose.animation.core.Animatable
import androidx.compose.animation.core.FastOutSlowInEasing
import androidx.compose.animation.core.Spring
import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.animation.core.exponentialDecay
import androidx.compose.animation.core.spring
import androidx.compose.animation.core.tween
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.gestures.awaitEachGesture
import androidx.compose.foundation.gestures.awaitFirstDown
import androidx.compose.foundation.gestures.detectDragGestures
import androidx.compose.foundation.gestures.detectTapGestures
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.IntrinsicSize
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.WindowInsets
import androidx.compose.foundation.layout.aspectRatio
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.safeDrawing
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.layout.windowInsetsPadding
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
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
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.drawscope.DrawScope
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.hapticfeedback.HapticFeedbackType
import androidx.compose.ui.input.pointer.pointerInput
import androidx.compose.ui.platform.LocalHapticFeedback
import androidx.compose.ui.platform.LocalView
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.TextMeasurer
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.drawText
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.rememberTextMeasurer
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.audio.AudioMood
import com.example.audio.LocalPartyAudio
import com.example.audio.PartyAudioEffect
import com.example.audio.SfxKind
import com.example.referee.ModeRefereeBadge
import com.example.ui.components.AnimatedGradientBackdrop
import com.example.ui.components.ArcadePanelCard
import com.example.ui.components.ChunkyPillButton
import com.example.ui.components.DeepGameMascot
import com.example.ui.components.DoubleOutlinedStickerText
import com.example.ui.components.FullBleedTopBar
import com.example.ui.components.InGameLoserSettingsSheet
import com.example.ui.components.InGameTutorialDialog
import com.example.ui.components.LocalLoserConsequences
import com.example.ui.components.LoserConsequenceRouletteSheet
import com.example.ui.components.MascotKind
import com.example.ui.components.MascotMood
import com.example.ui.components.PicoboomLookAwayDrawerOverlay
import com.example.ui.components.PicoboomQuitSheet
import com.example.ui.components.StickerIconButton
import com.example.ui.components.StickerIconKind
import com.example.ui.theme.JetInk
import com.example.ui.theme.NunitoFontFamily
import com.example.ui.theme.PicoCobalt
import com.example.ui.theme.PicoCobaltLip
import com.example.ui.theme.PicoGold
import com.example.ui.theme.PicoGoldLip
import com.example.ui.theme.PicoGoldText
import com.example.ui.theme.PicoLime
import com.example.ui.theme.PicoMagenta
import com.example.ui.theme.PicoMagentaLip
import com.example.ui.theme.PicoViolet
import com.example.ui.theme.PicoVioletLip
import com.example.ui.theme.PicoboomTheme
import com.example.ui.theme.PureWhite
import com.example.ui.theme.RubikFontFamily
import com.example.ui.theme.picoboomForegroundOn
import com.example.ui.theme.picoboomSubtitleOn
import com.example.viewmodel.MainGameMode
import com.example.viewmodel.WavePhase
import com.example.viewmodel.WavelengthSessionState
import kotlinx.coroutines.launch
import kotlin.math.PI
import kotlin.math.abs
import kotlin.math.atan2
import kotlin.math.cos
import kotlin.math.roundToInt
import kotlin.math.sin
import kotlin.random.Random

private val WedgeCyan = PicoCobalt
private val WedgeCoral = PicoMagenta
private val WedgeGold = PicoGold

@Composable
fun WavelengthPlayScreen(
    session: WavelengthSessionState,
    hapticsEnabled: Boolean,
    onSelectPsychic: (String) -> Unit,
    onTogglePsychicPeek: () -> Unit,
    onSetTargetAngle: (Float) -> Unit,
    onUpdateGuessAngle: (Float) -> Unit,
    onRevealScore: () -> Unit,
    onNextRound: () -> Unit,
    onOpenSpectrumManager: () -> Unit,
    onExitGame: () -> Unit
) {
    val view = LocalView.current
    DisposableEffect(view) {
        view.keepScreenOn = true
        onDispose { view.keepScreenOn = false }
    }

    var showExitDialog by remember { mutableStateOf(false) }
    var showTutorial by remember { mutableStateOf(false) }
    var showInGameSettings by remember { mutableStateOf(false) }
    var wheelSpinning by remember(session.roundNumber) { mutableStateOf(false) }
    var showLookAwayBeforeOpen by remember(session.roundNumber) { mutableStateOf(false) }
    var showConsequenceRoulette by remember(session.roundNumber) { mutableStateOf(false) }
    var consequenceShownForRound by remember(session.roundNumber) { mutableStateOf(false) }
    val loserConsequences = LocalLoserConsequences.current

    LaunchedEffect(session.phase, session.targetPeekOpen) {
        if (session.phase != WavePhase.PSYCHIC_PEEK || session.targetPeekOpen) {
            showLookAwayBeforeOpen = false
        }
    }

    LaunchedEffect(session.phase, session.lastPoints, loserConsequences.enabled) {
        if (session.phase == WavePhase.REVEAL_SCORE &&
            session.lastPoints == 0 &&
            loserConsequences.enabled &&
            !consequenceShownForRound
        ) {
            consequenceShownForRound = true
            showConsequenceRoulette = true
        }
    }

    BackHandler {
        showExitDialog = true
    }

    val themeColors = PicoboomTheme.colors
    val pair = session.currentPair
    val leftExtreme = pair?.leftExtreme ?: "Cold"
    val rightExtreme = pair?.rightExtreme ?: "Hot"
    val psychic = session.currentPsychic
    val psychicName = psychic?.name ?: "Psychic"

    // Step 1: Blind 360° Spin (Shutter completely CLOSED so nobody sees or aims the target)
    val isBlindSpinPhase = session.phase == WavePhase.PSYCHIC_PEEK && !session.targetPeekOpen
    // Step 2: Psychic Peek (Shutter OPENS to reveal where the blind spin landed)
    val isPsychicPeekOpen = session.phase == WavePhase.PSYCHIC_PEEK && session.targetPeekOpen
    val shutterClosed = when (session.phase) {
        WavePhase.PSYCHIC_PEEK -> !session.targetPeekOpen
        WavePhase.GROUP_GUESS -> true
        WavePhase.REVEAL_SCORE -> false
    }
    val audio = LocalPartyAudio.current
    val celebratingWin = session.phase == WavePhase.REVEAL_SCORE && session.lastPoints >= 3
    val waveTension = if (wheelSpinning) 0.65f else 0f

    PartyAudioEffect(
        mood = when {
            celebratingWin -> AudioMood.VICTORY_FANFARE
            wheelSpinning -> AudioMood.TENSION_FAST
            else -> AudioMood.ARCADE_ENERGETIC
        },
        tensionLevel = waveTension
    )

    LaunchedEffect(session.phase, session.lastPoints) {
        if (session.phase == WavePhase.REVEAL_SCORE) {
            when {
                session.lastPoints >= 3 -> audio.playSfx(SfxKind.WIN_FANFARE)
                session.lastPoints > 0 -> audio.playSfx(SfxKind.SCORE_UP)
                else -> audio.playSfx(SfxKind.BUZZER_BOOM)
            }
        }
    }

    LaunchedEffect(isPsychicPeekOpen) {
        if (isPsychicPeekOpen) {
            audio.playSfx(SfxKind.TWIST_REVEAL)
        }
    }

    AnimatedGradientBackdrop(
        topColor = PicoViolet,
        bottomColor = PicoCobalt,
        tensionLevel = waveTension,
        celebrating = celebratingWin
    ) {
        Column(
            modifier = Modifier
                .fillMaxSize()
                .windowInsetsPadding(WindowInsets.safeDrawing)
                .padding(start = 20.dp, end = 20.dp, top = 20.dp, bottom = 26.dp)
                .widthIn(max = 600.dp)
                .align(Alignment.Center),
            horizontalAlignment = Alignment.CenterHorizontally
        ) {
            FullBleedTopBar(
                onExit = { showExitDialog = true },
                exitTestTag = "wave_exit_button",
                buttonContainerColor = themeColors.panelBg,
                centerContent = {
                    Surface(
                        shape = RoundedCornerShape(50),
                        color = themeColors.panelBg,
                        border = BorderStroke(2.5.dp, PicoVioletLip)
                    ) {
                        Text(
                            text = "R${session.roundNumber} • ${session.totalScore} PTS",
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
                        testTag = "wave_help_button"
                    )
                    StickerIconButton(
                        iconKind = StickerIconKind.SETTINGS_GEAR,
                        contentDescription = "Game Settings",
                        onClick = { showInGameSettings = true },
                        containerColor = PicoCobalt,
                        hapticsEnabled = hapticsEnabled,
                        testTag = "wave_pairs_button"
                    )
                }
            )

            Spacer(modifier = Modifier.height(6.dp))
            ModeRefereeBadge(mode = MainGameMode.WAVELENGTH)
            Spacer(modifier = Modifier.height(8.dp))

            val headerTitle = when {
                isBlindSpinPhase && wheelSpinning -> "SPINNING..."
                isBlindSpinPhase && session.hasSpunTarget -> "READY TO PEEK"
                isBlindSpinPhase -> "BLIND SPIN"
                isPsychicPeekOpen -> "${psychicName.uppercase()} PEEKS"
                session.phase == WavePhase.GROUP_GUESS -> "DRAG NEEDLE"
                else -> when (session.lastPoints) {
                    4 -> "+4 BULLSEYE!"
                    3 -> "+3 CLOSE!"
                    2 -> "+2 NEAR!"
                    else -> "0 PTS"
                }
            }
            val headerFill = when {
                session.phase == WavePhase.REVEAL_SCORE && session.lastPoints > 0 -> PicoGold
                isBlindSpinPhase || isPsychicPeekOpen -> PicoLime
                else -> PureWhite
            }

            Row(
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(10.dp)
            ) {
                DeepGameMascot(
                    kind = MascotKind.WAVEY_DIAL,
                    mood = when {
                        wheelSpinning -> MascotMood.ALERT
                        celebratingWin -> MascotMood.CELEBRATING
                        session.phase == WavePhase.REVEAL_SCORE && session.lastPoints == 0 -> MascotMood.SAD
                        else -> MascotMood.NEUTRAL
                    },
                    tensionLevel = waveTension,
                    size = 56.dp
                )
                DoubleOutlinedStickerText(
                    text = headerTitle,
                    fontSize = 28.sp,
                    fillColor = headerFill
                )
            }

            Spacer(modifier = Modifier.height(16.dp))

            // Main spacious play board
            Column(
                modifier = Modifier
                    .weight(1f)
                    .fillMaxWidth()
                    .verticalScroll(rememberScrollState()),
                horizontalAlignment = Alignment.CenterHorizontally,
                verticalArrangement = Arrangement.Center
            ) {
                if (isBlindSpinPhase) {
                    WavelengthSpinWheel360(
                        roundKey = session.roundNumber,
                        targetAngle = session.targetAngle,
                        hasSpun = session.hasSpunTarget,
                        shutterClosed = true,
                        hapticsEnabled = hapticsEnabled,
                        onSpinningChange = { wheelSpinning = it },
                        onTargetAngleChange = onSetTargetAngle,
                        modifier = Modifier
                            .fillMaxWidth(0.90f)
                            .widthIn(max = 350.dp)
                            .testTag("wave_spin_wheel_360")
                    )
                } else {
                    SemiCircleWavelengthDial(
                        targetAngle = session.targetAngle,
                        guessAngle = session.guessAngle,
                        shutterClosed = shutterClosed,
                        showNeedle = session.phase == WavePhase.GROUP_GUESS || session.phase == WavePhase.REVEAL_SCORE,
                        interactive = session.phase == WavePhase.GROUP_GUESS,
                        hapticsEnabled = hapticsEnabled,
                        onGuessAngleChange = onUpdateGuessAngle,
                        modifier = Modifier
                            .fillMaxWidth()
                            .testTag("wave_guess_dial_180")
                    )
                }

                Spacer(modifier = Modifier.height(16.dp))

                // Equal-height paired grid: Crimson Red LEFT (#FF0055) + Cobalt Blue RIGHT (#0066FF)
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(IntrinsicSize.Max),
                    horizontalArrangement = Arrangement.spacedBy(12.dp)
                ) {
                    ExtremeCornerCard(
                        sideLabel = "LEFT",
                        text = leftExtreme,
                        accent = PicoMagenta,
                        modifier = Modifier
                            .weight(1f)
                            .fillMaxHeight()
                    )
                    ExtremeCornerCard(
                        sideLabel = "RIGHT",
                        text = rightExtreme,
                        accent = PicoCobalt,
                        modifier = Modifier
                            .weight(1f)
                            .fillMaxHeight()
                    )
                }
            }

            Spacer(modifier = Modifier.height(16.dp))

            when {
                isBlindSpinPhase -> {
                    val readyToOpen = session.hasSpunTarget && !wheelSpinning
                    ChunkyPillButton(
                        text = when {
                            wheelSpinning -> "SPINNING..."
                            readyToOpen -> "PEEK TARGET"
                            else -> "SPIN WHEEL"
                        },
                        onClick = { showLookAwayBeforeOpen = true },
                        enabled = readyToOpen,
                        containerColor = if (readyToOpen) PicoLime else PicoGold,
                        contentColor = JetInk,
                        stickerIcon = if (readyToOpen) StickerIconKind.EYE_PEEK else StickerIconKind.REFRESH_SPIN,
                        height = 62.dp,
                        fontSize = 20.sp,
                        hapticsEnabled = hapticsEnabled,
                        modifier = Modifier.fillMaxWidth(),
                        testTag = "wave_open_shutter_button"
                    )
                }
                isPsychicPeekOpen -> {
                    ChunkyPillButton(
                        text = "HIDE & PASS",
                        onClick = onTogglePsychicPeek,
                        containerColor = PicoLime,
                        contentColor = JetInk,
                        stickerIcon = StickerIconKind.CHECK_YES,
                        height = 62.dp,
                        fontSize = 20.sp,
                        hapticsEnabled = hapticsEnabled,
                        modifier = Modifier.fillMaxWidth(),
                        testTag = "wave_close_pass_button"
                    )
                }
                session.phase == WavePhase.GROUP_GUESS -> {
                    ChunkyPillButton(
                        text = "LOCK GUESS",
                        onClick = onRevealScore,
                        containerColor = PicoLime,
                        contentColor = JetInk,
                        stickerIcon = StickerIconKind.CHECK_YES,
                        height = 62.dp,
                        fontSize = 21.sp,
                        hapticsEnabled = hapticsEnabled,
                        modifier = Modifier.fillMaxWidth(),
                        testTag = "wave_reveal_button"
                    )
                }
                else -> {
                    ChunkyPillButton(
                        text = "NEXT",
                        onClick = onNextRound,
                        containerColor = PicoLime,
                        contentColor = JetInk,
                        stickerIcon = StickerIconKind.FORWARD_ARROW,
                        height = 62.dp,
                        fontSize = 21.sp,
                        hapticsEnabled = hapticsEnabled,
                        modifier = Modifier.fillMaxWidth(),
                        testTag = "wave_next_button"
                    )
                }
            }
        }

        // Strict 4-element Picoboom sliding mascot drawer right before Psychic opens the shutter
        PicoboomLookAwayDrawerOverlay(
            visible = isBlindSpinPhase && showLookAwayBeforeOpen,
            mascot = MascotKind.WAVEY_DIAL,
            headline = "LOOK AWAY!",
            badgeText = "",
            playerName = psychicName,
            playerPhoto = psychic?.photoDataUrl.orEmpty(),
            subtitle = "Only $psychicName peeks",
            primaryButtonText = "PEEK TARGET",
            onPrimaryClick = {
                showLookAwayBeforeOpen = false
                onTogglePsychicPeek()
            },
            accentColor = PicoViolet,
            primaryButtonColor = PicoLime,
            primaryStickerIcon = StickerIconKind.EYE_PEEK,
            hapticsEnabled = hapticsEnabled,
            testTag = "wave_drawer_peek_button"
        )
    }

    if (showInGameSettings) {
        InGameLoserSettingsSheet(
            mode = MainGameMode.WAVELENGTH,
            hapticsEnabled = hapticsEnabled,
            onDismiss = { showInGameSettings = false }
        )
    }

    if (showConsequenceRoulette) {
        LoserConsequenceRouletteSheet(
            loserLabel = "$psychicName & Team",
            mascot = MascotKind.WAVEY_DIAL,
            doneButtonText = "NEXT ROUND",
            hapticsEnabled = hapticsEnabled,
            onDone = {
                showConsequenceRoulette = false
                onNextRound()
            }
        )
    }

    if (showTutorial) {
        InGameTutorialDialog(
            mode = MainGameMode.WAVELENGTH,
            hapticsEnabled = hapticsEnabled,
            onDismiss = { showTutorial = false }
        )
    }

    if (showExitDialog) {
        PicoboomQuitSheet(
            title = "QUIT GAME?",
            subtitle = "Score (${session.totalScore} pts) will reset.",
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

/**
 * Physical 360° touch-scrollable rotary wheel with smooth inertial momentum.
 * When shutterClosed = true (Blind Spin), the upper 180° viewing window stays completely covered
 * so the target position is genuinely randomized blind across 0°..180° including extreme edges.
 */
@Composable
fun WavelengthSpinWheel360(
    roundKey: Int,
    targetAngle: Float,
    hasSpun: Boolean,
    shutterClosed: Boolean = true,
    hapticsEnabled: Boolean,
    onSpinningChange: (Boolean) -> Unit = {},
    onTargetAngleChange: (Float) -> Unit,
    modifier: Modifier = Modifier
) {
    val textMeasurer = rememberTextMeasurer()
    val haptic = LocalHapticFeedback.current
    val scope = rememberCoroutineScope()

    val wheelAnim = remember(roundKey) { Animatable(targetAngle) }
    var lastHapticStep by remember(roundKey) { mutableIntStateOf((targetAngle / 10f).roundToInt()) }
    var isSpinning by remember(roundKey) { mutableStateOf(false) }

    fun setSpinning(active: Boolean) {
        if (isSpinning != active) {
            isSpinning = active
            onSpinningChange(active)
        }
    }

    fun mapWheelToTarget(rotDeg: Float): Float {
        // True continuous 360° rotating circle: dragging clockwise past 180° continues smoothly
        // through the hidden bottom half (180°..360°) and wraps seamlessly back onto 0° without reversing.
        val angle360 = ((rotDeg % 360f) + 360f) % 360f
        return ((angle360 % 180f) + 180f) % 180f
    }

    fun emitRotation(rotDeg: Float) {
        val step = (rotDeg / 10f).roundToInt()
        if (hapticsEnabled && step != lastHapticStep) {
            lastHapticStep = step
            haptic.performHapticFeedback(HapticFeedbackType.TextHandleMove)
        }
        onTargetAngleChange(mapWheelToTarget(rotDeg))
    }

    LaunchedEffect(roundKey) {
        wheelAnim.snapTo(targetAngle)
        setSpinning(false)
    }

    val liveTarget = if (hasSpun || isSpinning) mapWheelToTarget(wheelAnim.value) else targetAngle

    Box(
        modifier = modifier.aspectRatio(1.04f),
        contentAlignment = Alignment.Center
    ) {
        Canvas(
            modifier = Modifier
                .fillMaxSize()
                .pointerInput(roundKey, hapticsEnabled) {
                    awaitEachGesture {
                        val down = awaitFirstDown(requireUnconsumed = false)
                        val cx = size.width / 2f
                        val cy = size.height / 2f
                        var prevAngle = Math.toDegrees(
                            atan2((down.position.y - cy).toDouble(), (down.position.x - cx).toDouble())
                        ).toFloat()
                        var prevTimeNs = System.nanoTime()
                        var angularVelocity = 0f
                        var totalMovedDeg = 0f

                        scope.launch { wheelAnim.stop() }
                        setSpinning(true)

                        while (true) {
                            val event = awaitPointerEvent()
                            val change = event.changes.firstOrNull { it.id == down.id } ?: break
                            if (!change.pressed) break

                            val currAngle = Math.toDegrees(
                                atan2((change.position.y - cy).toDouble(), (change.position.x - cx).toDouble())
                            ).toFloat()
                            var delta = currAngle - prevAngle
                            if (delta > 180f) delta -= 360f
                            if (delta < -180f) delta += 360f

                            val nowNs = System.nanoTime()
                            val dtSec = ((nowNs - prevTimeNs) / 1_000_000_000f).coerceAtLeast(0.004f)
                            val instVel = delta / dtSec
                            angularVelocity = angularVelocity * 0.55f + instVel * 0.45f
                            totalMovedDeg += abs(delta)

                            prevAngle = currAngle
                            prevTimeNs = nowNs
                            change.consume()

                            val nextVal = wheelAnim.value + delta
                            scope.launch { wheelAnim.snapTo(nextVal) }
                            emitRotation(nextVal)
                        }

                        // Launch smooth inertial momentum spin (or lively impulse on tap)
                        val launchVel = when {
                            abs(angularVelocity) > 45f -> angularVelocity.coerceIn(-2600f, 2600f)
                            totalMovedDeg < 12f -> {
                                val dir = if (Random.nextBoolean()) 1f else -1f
                                dir * (1200f + Random.nextFloat() * 1000f)
                            }
                            else -> 0f
                        }

                        if (abs(launchVel) > 1f) {
                            scope.launch {
                                try {
                                    wheelAnim.animateDecay(
                                        initialVelocity = launchVel,
                                        animationSpec = exponentialDecay(frictionMultiplier = 1.35f)
                                    ) {
                                        emitRotation(value)
                                    }
                                    emitRotation(wheelAnim.value)
                                } finally {
                                    setSpinning(false)
                                }
                            }
                        } else {
                            emitRotation(wheelAnim.value)
                            setSpinning(false)
                        }
                    }
                }
        ) {
            val center = Offset(size.width / 2f, size.height / 2f)
            val outerR = minOf(size.width, size.height) / 2f - 6.dp.toPx()
            val innerWindowR = outerR * 0.80f
            val rotDeg = wheelAnim.value

            // 1. Deep Indigo-Plum 3D outer rim shadow
            drawCircle(
                color = PicoVioletLip,
                radius = outerR + 3.dp.toPx(),
                center = Offset(center.x, center.y + 4.dp.toPx())
            )

            // 2. Full 360° knurled physical spin ring (Cobalt base + 24 rotating tactile grip ridges)
            drawCircle(
                color = PicoCobalt,
                radius = outerR,
                center = center
            )
            drawCircle(
                color = PicoCobaltLip,
                radius = outerR,
                center = center,
                style = Stroke(width = 3.5.dp.toPx())
            )

            for (i in 0 until 24) {
                val deg = rotDeg + i * 15f
                val rad = deg * (PI / 180.0)
                val rStart = innerWindowR + 3.dp.toPx()
                val rEnd = outerR - 5.dp.toPx()
                val isMajor = i % 3 == 0
                drawLine(
                    color = if (isMajor) PicoGold else PureWhite.copy(alpha = 0.78f),
                    start = Offset(center.x + (rStart * cos(rad)).toFloat(), center.y + (rStart * sin(rad)).toFloat()),
                    end = Offset(center.x + (rEnd * cos(rad)).toFloat(), center.y + (rEnd * sin(rad)).toFloat()),
                    strokeWidth = if (isMajor) 4.dp.toPx() else 2.2.dp.toPx(),
                    cap = StrokeCap.Round
                )
            }

            // 3. Lower 180° wheel housing (vibrant Violet with subtle rotating spoke bars)
            val windowTopLeft = Offset(center.x - innerWindowR, center.y - innerWindowR)
            val windowSize = Size(innerWindowR * 2f, innerWindowR * 2f)
            drawArc(
                color = PicoViolet,
                startAngle = 0f,
                sweepAngle = 180f,
                useCenter = true,
                topLeft = windowTopLeft,
                size = windowSize
            )
            for (i in 0 until 6) {
                val spokeDeg = (((rotDeg + i * 60f) % 360f) + 360f) % 360f
                if (spokeDeg in 8f..172f) {
                    val rad = spokeDeg * (PI / 180.0)
                    drawLine(
                        color = PureWhite.copy(alpha = 0.24f),
                        start = center,
                        end = Offset(
                            center.x + (innerWindowR * 0.92f * cos(rad)).toFloat(),
                            center.y + (innerWindowR * 0.92f * sin(rad)).toFloat()
                        ),
                        strokeWidth = 5.dp.toPx(),
                        cap = StrokeCap.Round
                    )
                }
            }

            // 4. Upper 180° window: COMPLETELY COVERED SHUTTER during Blind Spin (or wedges if open)
            drawArc(
                color = PureWhite,
                startAngle = 180f,
                sweepAngle = 180f,
                useCenter = true,
                topLeft = windowTopLeft,
                size = windowSize
            )

            if (!shutterClosed) {
                drawTargetWedges(
                    targetAngle = liveTarget,
                    pivot = center,
                    radius = innerWindowR,
                    arcTopLeft = windowTopLeft,
                    arcSize = windowSize,
                    textMeasurer = textMeasurer
                )
            } else {
                // Closed Shutter visual: crisp Pure White dome with subtle lavender/cobalt compass arcs + "HIDDEN" emblem
                val midBandR = innerWindowR * 0.72f
                drawArc(
                    color = PicoViolet.copy(alpha = 0.16f),
                    startAngle = 180f,
                    sweepAngle = 180f,
                    useCenter = false,
                    topLeft = Offset(center.x - midBandR, center.y - midBandR),
                    size = Size(midBandR * 2f, midBandR * 2f),
                    style = Stroke(width = 8.dp.toPx())
                )
                val innerArcR = innerWindowR * 0.44f
                drawArc(
                    color = PicoCobalt.copy(alpha = 0.24f),
                    startAngle = 180f,
                    sweepAngle = 180f,
                    useCenter = false,
                    topLeft = Offset(center.x - innerArcR, center.y - innerArcR),
                    size = Size(innerArcR * 2f, innerArcR * 2f),
                    style = Stroke(width = 3.dp.toPx())
                )
                val shutterLabel = if (hasSpun) "SHUTTER CLOSED" else "HIDDEN TARGET"
                val measuredShutter = textMeasurer.measure(
                    text = shutterLabel,
                    style = TextStyle(
                        fontFamily = RubikFontFamily,
                        fontWeight = FontWeight.Black,
                        fontSize = 13.sp,
                        color = PicoVioletLip
                    )
                )
                drawText(
                    textLayoutResult = measuredShutter,
                    topLeft = Offset(
                        center.x - measuredShutter.size.width / 2f,
                        center.y - innerWindowR * 0.46f - measuredShutter.size.height / 2f
                    )
                )
            }

            // Degree tick marks along upper 180° arc
            for (deg in 0..180 step 15) {
                val rad = (180f + deg) * (PI / 180.0)
                val inner = if (deg % 45 == 0) innerWindowR * 0.85f else innerWindowR * 0.92f
                drawLine(
                    color = if (deg % 45 == 0) PicoVioletLip else PicoCobaltLip.copy(alpha = 0.65f),
                    start = Offset(center.x + (inner * cos(rad)).toFloat(), center.y + (inner * sin(rad)).toFloat()),
                    end = Offset(center.x + (innerWindowR * cos(rad)).toFloat(), center.y + (innerWindowR * sin(rad)).toFloat()),
                    strokeWidth = if (deg % 45 == 0) 2.8.dp.toPx() else 1.5.dp.toPx(),
                    cap = StrokeCap.Round
                )
            }

            // Crisp window bezel & horizon divider
            drawCircle(
                color = PicoVioletLip,
                radius = innerWindowR,
                center = center,
                style = Stroke(width = 3.5.dp.toPx())
            )
            drawLine(
                color = PicoVioletLip,
                start = Offset(center.x - innerWindowR, center.y),
                end = Offset(center.x + innerWindowR, center.y),
                strokeWidth = 4.dp.toPx(),
                cap = StrokeCap.Round
            )

            // 5. Lower-half tactile label ("SPIN 360°" / "SPIN AGAIN")
            val badgeText = when {
                isSpinning -> "SPINNING..."
                hasSpun -> "SPIN AGAIN"
                else -> "SPIN 360°"
            }
            val measuredBadge = textMeasurer.measure(
                text = badgeText,
                style = TextStyle(
                    fontFamily = RubikFontFamily,
                    fontWeight = FontWeight.Black,
                    fontSize = 15.sp,
                    color = PicoGold
                )
            )
            drawText(
                textLayoutResult = measuredBadge,
                topLeft = Offset(
                    center.x - measuredBadge.size.width / 2f,
                    center.y + innerWindowR * 0.44f - measuredBadge.size.height / 2f
                )
            )

            // 6. Center spinning hub knob with directional indicator dot
            drawCircle(color = PureWhite, radius = 22.dp.toPx(), center = center)
            drawCircle(color = PicoGold, radius = 17.dp.toPx(), center = center)
            drawCircle(
                color = PicoGoldLip,
                radius = 17.dp.toPx(),
                center = center,
                style = Stroke(width = 3.dp.toPx())
            )
            val dotRad = rotDeg * (PI / 180.0)
            drawCircle(
                color = PicoVioletLip,
                radius = 4.dp.toPx(),
                center = Offset(
                    center.x + (9.dp.toPx() * cos(dotRad)).toFloat(),
                    center.y + (9.dp.toPx() * sin(dotRad)).toFloat()
                )
            )
        }
    }
}

private fun DrawScope.drawTargetWedges(
    targetAngle: Float,
    pivot: Offset,
    radius: Float,
    arcTopLeft: Offset,
    arcSize: Size,
    textMeasurer: TextMeasurer
) {
    val outerStart = (targetAngle - 22.5f).coerceIn(0f, 180f)
    val outerEnd = (targetAngle + 22.5f).coerceIn(0f, 180f)
    if (outerEnd > outerStart) {
        drawArc(
            color = WedgeCyan,
            startAngle = 180f + outerStart,
            sweepAngle = outerEnd - outerStart,
            useCenter = true,
            topLeft = arcTopLeft,
            size = arcSize
        )
    }

    val midStart = (targetAngle - 13.5f).coerceIn(0f, 180f)
    val midEnd = (targetAngle + 13.5f).coerceIn(0f, 180f)
    if (midEnd > midStart) {
        drawArc(
            color = WedgeCoral,
            startAngle = 180f + midStart,
            sweepAngle = midEnd - midStart,
            useCenter = true,
            topLeft = arcTopLeft,
            size = arcSize
        )
    }

    val bullStart = (targetAngle - 5.5f).coerceIn(0f, 180f)
    val bullEnd = (targetAngle + 5.5f).coerceIn(0f, 180f)
    if (bullEnd > bullStart) {
        drawArc(
            color = WedgeGold,
            startAngle = 180f + bullStart,
            sweepAngle = bullEnd - bullStart,
            useCenter = true,
            topLeft = arcTopLeft,
            size = arcSize
        )
    }

    // Place score labels at the clipped midpoint of each visible wedge so extreme 0° and 180° edges still display clearly
    val labelR = radius * 0.68f
    val labelBands = listOf(
        Triple(bullStart, bullEnd, "4"),
        Triple(midStart, bullStart, "3"),
        Triple(bullEnd, midEnd, "3"),
        Triple(outerStart, midStart, "2"),
        Triple(midEnd, outerEnd, "2")
    )
    labelBands.forEach { (start, end, txt) ->
        val visibleSweep = end - start
        if (visibleSweep >= 4.2f) {
            val midDeg = ((start + end) / 2f).coerceIn(3.5f, 176.5f)
            val rad = (180f + midDeg) * (PI / 180.0)
            val lx = pivot.x + (labelR * cos(rad)).toFloat()
            val ly = pivot.y + (labelR * sin(rad)).toFloat()
            val labelColor = if (txt == "4") PicoGoldText else PureWhite
            val measured = textMeasurer.measure(
                text = txt,
                style = TextStyle(
                    fontFamily = RubikFontFamily,
                    fontWeight = FontWeight.Black,
                    fontSize = 14.sp,
                    color = labelColor
                )
            )
            drawText(
                textLayoutResult = measured,
                topLeft = Offset(lx - measured.size.width / 2f, ly - measured.size.height / 2f)
            )
        }
    }
}

@Composable
private fun SemiCircleWavelengthDial(
    targetAngle: Float,
    guessAngle: Float,
    shutterClosed: Boolean,
    showNeedle: Boolean,
    interactive: Boolean,
    hapticsEnabled: Boolean,
    onGuessAngleChange: (Float) -> Unit,
    modifier: Modifier = Modifier
) {
    val textMeasurer = rememberTextMeasurer()
    val haptic = LocalHapticFeedback.current
    var isDragging by remember { mutableStateOf(false) }
    var lastHapticBucket by remember { mutableIntStateOf(-1) }

    val shutterSweep by animateFloatAsState(
        targetValue = if (shutterClosed) 180f else 0f,
        animationSpec = tween(durationMillis = 480, easing = FastOutSlowInEasing),
        label = "shutterSweep"
    )
    val smoothNeedleAngle by animateFloatAsState(
        targetValue = guessAngle,
        animationSpec = spring(stiffness = Spring.StiffnessMedium),
        label = "needleAngle"
    )
    val activeNeedleAngle = if (isDragging) guessAngle else smoothNeedleAngle

    fun emitAngleWithTick(angle: Float) {
        val bucket = (angle / 6f).roundToInt()
        if (hapticsEnabled && bucket != lastHapticBucket) {
            lastHapticBucket = bucket
            haptic.performHapticFeedback(HapticFeedbackType.TextHandleMove)
        }
        onGuessAngleChange(angle)
    }

    val needlePath = remember { Path() }
    Box(
        modifier = modifier.aspectRatio(1.70f),
        contentAlignment = Alignment.BottomCenter
    ) {
        Canvas(
            modifier = Modifier
                .fillMaxSize()
                .pointerInput(interactive, hapticsEnabled) {
                    if (!interactive) return@pointerInput
                    detectTapGestures { offset ->
                        val pivotX = size.width / 2f
                        val pivotY = size.height - 14.dp.toPx()
                        emitAngleWithTick(computeAngleFromTouch(offset, pivotX, pivotY))
                    }
                }
                .pointerInput(interactive, hapticsEnabled) {
                    if (!interactive) return@pointerInput
                    detectDragGestures(
                        onDragStart = { startOffset ->
                            isDragging = true
                            val pivotX = size.width / 2f
                            val pivotY = size.height - 14.dp.toPx()
                            emitAngleWithTick(computeAngleFromTouch(startOffset, pivotX, pivotY))
                        },
                        onDragEnd = { isDragging = false },
                        onDragCancel = { isDragging = false },
                        onDrag = { change, _ ->
                            change.consume()
                            val pivotX = size.width / 2f
                            val pivotY = size.height - 14.dp.toPx()
                            emitAngleWithTick(computeAngleFromTouch(change.position, pivotX, pivotY))
                        }
                    )
                }
        ) {
            val bottomPad = 14.dp.toPx()
            val topPad = 10.dp.toPx()
            val sidePad = 8.dp.toPx()
            val pivot = Offset(size.width / 2f, size.height - bottomPad)
            val radius = minOf(size.width / 2f - sidePad, size.height - bottomPad - topPad)
            val arcTopLeft = Offset(pivot.x - radius, pivot.y - radius)
            val arcSize = Size(radius * 2f, radius * 2f)

            // Deep Indigo-Plum outer 3D bezel
            drawArc(
                color = PicoVioletLip,
                startAngle = 180f,
                sweepAngle = 180f,
                useCenter = true,
                topLeft = Offset(arcTopLeft.x - 4.dp.toPx(), arcTopLeft.y - 3.dp.toPx()),
                size = Size(arcSize.width + 8.dp.toPx(), arcSize.height + 10.dp.toPx())
            )

            // Crisp Pure White 180° dial face
            drawArc(
                color = PureWhite,
                startAngle = 180f,
                sweepAngle = 180f,
                useCenter = true,
                topLeft = arcTopLeft,
                size = arcSize
            )

            drawTargetWedges(
                targetAngle = targetAngle,
                pivot = pivot,
                radius = radius,
                arcTopLeft = arcTopLeft,
                arcSize = arcSize,
                textMeasurer = textMeasurer
            )

            if (shutterSweep > 0.5f) {
                val startOffset = 180f + (180f - shutterSweep) / 2f
                drawArc(
                    color = PureWhite,
                    startAngle = startOffset,
                    sweepAngle = shutterSweep,
                    useCenter = true,
                    topLeft = arcTopLeft,
                    size = arcSize
                )
                val midBandR = radius * 0.72f
                drawArc(
                    color = PicoViolet.copy(alpha = 0.14f),
                    startAngle = startOffset,
                    sweepAngle = shutterSweep,
                    useCenter = false,
                    topLeft = Offset(pivot.x - midBandR, pivot.y - midBandR),
                    size = Size(midBandR * 2f, midBandR * 2f),
                    style = Stroke(width = 7.dp.toPx())
                )
                val innerR = radius * 0.44f
                drawArc(
                    color = PicoCobalt.copy(alpha = 0.22f),
                    startAngle = startOffset,
                    sweepAngle = shutterSweep,
                    useCenter = false,
                    topLeft = Offset(pivot.x - innerR, pivot.y - innerR),
                    size = Size(innerR * 2f, innerR * 2f),
                    style = Stroke(width = 2.5.dp.toPx())
                )
            }

            // Degree tick marks around 180° arc
            for (deg in 0..180 step 10) {
                val rad = (180f + deg) * (PI / 180.0)
                val inner = if (deg % 30 == 0) radius * 0.85f else radius * 0.92f
                drawLine(
                    color = if (deg % 30 == 0) PicoVioletLip else PicoCobaltLip.copy(alpha = 0.72f),
                    start = Offset(pivot.x + (inner * cos(rad)).toFloat(), pivot.y + (inner * sin(rad)).toFloat()),
                    end = Offset(pivot.x + (radius * cos(rad)).toFloat(), pivot.y + (radius * sin(rad)).toFloat()),
                    strokeWidth = if (deg % 30 == 0) 2.8.dp.toPx() else 1.6.dp.toPx(),
                    cap = StrokeCap.Round
                )
            }

            drawArc(
                color = PicoVioletLip,
                startAngle = 180f,
                sweepAngle = 180f,
                useCenter = false,
                topLeft = arcTopLeft,
                size = arcSize,
                style = Stroke(width = 3.5.dp.toPx())
            )
            drawLine(
                color = PicoVioletLip,
                start = Offset(pivot.x - radius, pivot.y),
                end = Offset(pivot.x + radius, pivot.y),
                strokeWidth = 4.dp.toPx(),
                cap = StrokeCap.Round
            )

            if (showNeedle) {
                val needleRad = (180f + activeNeedleAngle) * (PI / 180.0)
                val tipDist = radius * 0.95f
                val perpRad = needleRad + PI / 2.0
                val baseHalf = 7.5.dp.toPx()

                val tip = Offset(
                    pivot.x + (tipDist * cos(needleRad)).toFloat(),
                    pivot.y + (tipDist * sin(needleRad)).toFloat()
                )
                val baseL = Offset(
                    pivot.x + (baseHalf * cos(perpRad)).toFloat(),
                    pivot.y + (baseHalf * sin(perpRad)).toFloat()
                )
                val baseR = Offset(
                    pivot.x - (baseHalf * cos(perpRad)).toFloat(),
                    pivot.y - (baseHalf * sin(perpRad)).toFloat()
                )

                needlePath.reset()
                needlePath.moveTo(tip.x, tip.y)
                needlePath.lineTo(baseL.x, baseL.y)
                needlePath.lineTo(baseR.x, baseR.y)
                needlePath.close()
                drawPath(needlePath, color = PicoMagentaLip, style = Stroke(width = 5.5.dp.toPx()))
                drawPath(needlePath, color = PicoMagenta)

                val knobDist = radius * 0.78f
                val knobCenter = Offset(
                    pivot.x + (knobDist * cos(needleRad)).toFloat(),
                    pivot.y + (knobDist * sin(needleRad)).toFloat()
                )
                val knobOuter = if (isDragging) 16.dp.toPx() else 13.5.dp.toPx()
                val knobInner = if (isDragging) 11.5.dp.toPx() else 9.5.dp.toPx()
                drawCircle(color = PicoMagentaLip, radius = knobOuter, center = knobCenter)
                drawCircle(color = PicoMagenta, radius = knobInner, center = knobCenter)
                drawCircle(color = PureWhite.copy(alpha = 0.85f), radius = 3.5.dp.toPx(), center = knobCenter)
            }

            drawCircle(color = PureWhite, radius = 18.dp.toPx(), center = pivot)
            drawCircle(color = PicoVioletLip, radius = 14.dp.toPx(), center = pivot)
        }
    }
}

private fun computeAngleFromTouch(touch: Offset, pivotX: Float, pivotY: Float): Float {
    val dx = touch.x - pivotX
    val dy = pivotY - touch.y
    return if (dy < 0f) {
        if (dx < 0f) 0f else 180f
    } else {
        val deg = Math.toDegrees(atan2(dy.toDouble(), dx.toDouble())).toFloat()
        (180f - deg).coerceIn(0f, 180f)
    }
}

@Composable
private fun ExtremeCornerCard(
    sideLabel: String,
    text: String,
    accent: Color,
    modifier: Modifier = Modifier
) {
    val fg = picoboomForegroundOn(accent)
    val subFg = picoboomSubtitleOn(accent)
    ArcadePanelCard(
        containerColor = accent,
        cornerRadius = 18.dp,
        lipHeight = 4.dp,
        fillHeight = true,
        modifier = modifier.heightIn(min = 78.dp)
    ) {
        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(horizontal = 12.dp, vertical = 12.dp),
            horizontalAlignment = Alignment.CenterHorizontally,
            verticalArrangement = Arrangement.Center
        ) {
            Text(
                text = sideLabel,
                fontFamily = NunitoFontFamily,
                fontWeight = FontWeight.ExtraBold,
                fontSize = 11.sp,
                color = subFg
            )
            Spacer(modifier = Modifier.height(3.dp))
            Text(
                text = text,
                fontFamily = RubikFontFamily,
                fontWeight = FontWeight.Black,
                fontSize = if (text.length > 14) 14.sp else 16.sp,
                lineHeight = 19.sp,
                color = fg,
                textAlign = TextAlign.Center,
                maxLines = 2
            )
        }
    }
}
