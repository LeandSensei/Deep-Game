package com.example.ui.screens

import androidx.activity.compose.BackHandler
import androidx.compose.animation.core.Animatable
import androidx.compose.animation.core.Spring
import androidx.compose.animation.core.spring
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ColumnScope
import androidx.compose.foundation.layout.ExperimentalLayoutApi
import androidx.compose.foundation.layout.FlowRow
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.WindowInsets
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.safeDrawing
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.layout.windowInsetsPadding
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.KeyboardActions
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.OutlinedTextField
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
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.platform.LocalDensity
import androidx.compose.ui.platform.LocalView
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.ImeAction
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextDecoration
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.audio.AudioMood
import com.example.audio.LocalPartyAudio
import com.example.audio.PartyAudioEffect
import com.example.audio.SfxKind
import com.example.data.LocalReducedMotion
import com.example.referee.ClueRefereeAlertBanner
import com.example.referee.ModeRefereeBadge
import com.example.referee.WordClueReferee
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
import com.example.ui.components.PicoboomQuitSheet
import com.example.ui.components.MascotKind
import com.example.ui.components.MascotMood
import com.example.ui.components.PlayerAvatar
import com.example.ui.components.StickerIcon
import com.example.ui.components.StickerIconButton
import com.example.ui.components.StickerIconKind
import com.example.ui.components.arcadeFieldColors
import com.example.ui.theme.JetInk
import com.example.ui.theme.NunitoFontFamily
import com.example.ui.theme.PicoCobalt
import com.example.ui.theme.PicoGold
import com.example.ui.theme.PicoGoldLip
import com.example.ui.theme.PicoGoldText
import com.example.ui.theme.PicoLime
import com.example.ui.theme.PicoMagenta
import com.example.ui.theme.PicoTeal
import com.example.ui.theme.PicoboomTheme
import com.example.ui.theme.PureWhite
import com.example.ui.theme.RubikFontFamily
import com.example.ui.theme.SlateBorder
import com.example.ui.theme.picoboomForegroundOn
import com.example.ui.theme.picoboomOutlineFor
import com.example.ui.theme.picoboomSubtitleOn
import com.example.viewmodel.JustOneInputMode
import com.example.viewmodel.JustOnePhase
import com.example.viewmodel.JustOneSessionState
import com.example.viewmodel.MainGameMode

@Composable
fun JustOnePlayScreen(
    session: JustOneSessionState,
    hapticsEnabled: Boolean,
    onSelectGuesser: (String) -> Unit,
    onPickNumber: (Int) -> Unit,
    onProceedFromWordReveal: () -> Unit,
    onSubmitPhoneClue: (String) -> Unit,
    onToggleCancelClue: (String) -> Unit,
    onFinishClueReview: () -> Unit,
    onToggleSecretPeek: () -> Unit,
    onResolveGuess: (String, Boolean) -> Unit,
    onNextRound: (String?) -> Unit,
    onExitGame: () -> Unit
) {
    val view = LocalView.current
    DisposableEffect(view) {
        view.keepScreenOn = true
        onDispose { view.keepScreenOn = false }
    }

    val loserConsequences = LocalLoserConsequences.current
    var showExitDialog by remember { mutableStateOf(false) }
    var showTutorial by remember { mutableStateOf(false) }
    var showSettingsSheet by remember { mutableStateOf(false) }
    var showConsequenceRoulette by remember { mutableStateOf(false) }
    var lastRouletteKey by remember { mutableStateOf("") }

    LaunchedEffect(session.phase, session.roundNumber, session.lastGuessCorrect, loserConsequences.enabled) {
        val key = "jo_${session.roundNumber}_${session.roundsPlayed}"
        if (loserConsequences.enabled &&
            session.phase == JustOnePhase.ROUND_RESULT &&
            session.lastGuessCorrect == false &&
            lastRouletteKey != key
        ) {
            lastRouletteKey = key
            showConsequenceRoulette = true
        }
    }

    BackHandler {
        showExitDialog = true
    }

    val themeColors = PicoboomTheme.colors
    val topBg = when (session.phase) {
        JustOnePhase.HIDE_AND_DRAW -> themeColors.stageBg
        JustOnePhase.WORD_REVEAL -> PicoTeal
        JustOnePhase.CLUE_ENTRY -> PicoGold
        JustOnePhase.REVIEW_CLUES -> PicoCobalt
        JustOnePhase.GUESSER_INPUT -> PicoLime
        JustOnePhase.ROUND_RESULT -> if (session.lastGuessCorrect == true) PicoLime else PicoMagenta
    }

    val guesser = session.currentGuesser
    val topFg = picoboomForegroundOn(topBg, themeColors.isDark)
    val audio = LocalPartyAudio.current
    val celebratingWin = session.phase == JustOnePhase.ROUND_RESULT && session.lastGuessCorrect == true

    PartyAudioEffect(
        mood = if (celebratingWin) AudioMood.VICTORY_FANFARE else AudioMood.ARCADE_ENERGETIC
    )

    LaunchedEffect(session.phase, session.lastGuessCorrect) {
        when (session.phase) {
            JustOnePhase.WORD_REVEAL -> audio.playSfx(SfxKind.TWIST_REVEAL)
            JustOnePhase.GUESSER_INPUT -> audio.playSfx(SfxKind.CARD_FLIP)
            JustOnePhase.ROUND_RESULT -> {
                audio.playSfx(if (session.lastGuessCorrect == true) SfxKind.WIN_FANFARE else SfxKind.BUZZER_BOOM)
            }
            else -> Unit
        }
    }

    AnimatedGradientBackdrop(
        topColor = topBg,
        bottomColor = themeColors.stageBg,
        celebrating = celebratingWin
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
                exitTestTag = "jo_exit_button",
                buttonContainerColor = themeColors.panelBg,
                centerContent = {
                    Surface(
                        shape = RoundedCornerShape(50),
                        color = themeColors.panelBg,
                        border = BorderStroke(2.5.dp, picoboomOutlineFor(topBg, SlateBorder))
                    ) {
                        Text(
                            text = "ROUND ${session.roundNumber} • SCORE ${session.score}/${session.roundsPlayed}",
                            fontFamily = RubikFontFamily,
                            fontWeight = FontWeight.Black,
                            fontSize = 12.sp,
                            color = themeColors.primaryText,
                            maxLines = 1,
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
                        testTag = "jo_settings_button"
                    )
                    Spacer(Modifier.width(8.dp))
                    StickerIconButton(
                        iconKind = StickerIconKind.HELP_QUESTION,
                        contentDescription = "How to Play",
                        onClick = { showTutorial = true },
                        containerColor = PicoGold,
                        hapticsEnabled = hapticsEnabled,
                        testTag = "jo_help_button"
                    )
                }
            )

            Spacer(modifier = Modifier.height(6.dp))

            DoubleOutlinedStickerText(
                text = "JUST ONE",
                fontSize = 32.sp,
                fillColor = PicoCobalt
            )

            if (guesser != null) {
                Spacer(modifier = Modifier.height(8.dp))
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.Center
                ) {
                    PlayerAvatar(
                        name = guesser.name,
                        photoDataUrl = guesser.photoDataUrl,
                        size = 38.dp
                    )
                    Spacer(Modifier.width(10.dp))
                    Text(
                        text = "Guesser: ${guesser.name}",
                        fontFamily = RubikFontFamily,
                        fontWeight = FontWeight.Black,
                        fontSize = 17.sp,
                        color = topFg
                    )
                }
            }

            Spacer(modifier = Modifier.height(10.dp))

            val density = LocalDensity.current.density
            val reducedMotion = LocalReducedMotion.current
            val flipAnim = remember { Animatable(0f) }

            LaunchedEffect(session.flipTrigger) {
                if (reducedMotion || session.flipTrigger <= 1) {
                    flipAnim.snapTo(0f)
                } else {
                    flipAnim.snapTo(90f)
                    flipAnim.animateTo(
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
                    .weight(1f)
                    .fillMaxWidth()
                    .graphicsLayer {
                        rotationY = flipAnim.value
                        cameraDistance = 12f * density
                    },
                horizontalAlignment = Alignment.CenterHorizontally
            ) {
                when (session.phase) {
                    JustOnePhase.HIDE_AND_DRAW -> HideAndDrawContent(
                        session = session,
                        hapticsEnabled = hapticsEnabled,
                        onSelectGuesser = onSelectGuesser,
                        onPickNumber = onPickNumber
                    )

                    JustOnePhase.WORD_REVEAL -> WordRevealContent(
                        session = session,
                        hapticsEnabled = hapticsEnabled,
                        onProceed = onProceedFromWordReveal
                    )

                    JustOnePhase.CLUE_ENTRY -> PhoneClueEntryContent(
                        session = session,
                        hapticsEnabled = hapticsEnabled,
                        onSubmitClue = onSubmitPhoneClue
                    )

                    JustOnePhase.REVIEW_CLUES -> ReviewCluesContent(
                        session = session,
                        hapticsEnabled = hapticsEnabled,
                        onToggleCancel = onToggleCancelClue,
                        onFinishReview = onFinishClueReview
                    )

                    JustOnePhase.GUESSER_INPUT -> GuesserInputContent(
                        session = session,
                        hapticsEnabled = hapticsEnabled,
                        onToggleSecretPeek = onToggleSecretPeek,
                        onResolveGuess = onResolveGuess
                    )

                    JustOnePhase.ROUND_RESULT -> RoundResultContent(
                        session = session,
                        hapticsEnabled = hapticsEnabled,
                        onNextRound = onNextRound
                    )
                }
            }
        }
    }

    if (showSettingsSheet) {
        InGameLoserSettingsSheet(
            mode = MainGameMode.JUST_ONE,
            hapticsEnabled = hapticsEnabled,
            onDismiss = { showSettingsSheet = false }
        )
    }

    if (showConsequenceRoulette) {
        LoserConsequenceRouletteSheet(
            loserLabel = session.currentGuesser?.name ?: "GUESSER",
            mascot = MascotKind.MYSTERY_CLUE,
            doneButtonText = "DONE",
            hapticsEnabled = hapticsEnabled,
            onDone = { showConsequenceRoulette = false }
        )
    }

    if (showTutorial) {
        InGameTutorialDialog(
            mode = MainGameMode.JUST_ONE,
            hapticsEnabled = hapticsEnabled,
            onDismiss = { showTutorial = false }
        )
    }

    if (showExitDialog) {
        PicoboomQuitSheet(
            title = "QUIT GAME?",
            subtitle = "Your score (${session.score}/${session.roundsPlayed}) will reset.",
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
private fun ColumnScope.HideAndDrawContent(
    session: JustOneSessionState,
    hapticsEnabled: Boolean,
    onSelectGuesser: (String) -> Unit,
    onPickNumber: (Int) -> Unit
) {
    val themeColors = PicoboomTheme.colors
    Column(
        modifier = Modifier
            .weight(1f)
            .fillMaxWidth()
            .verticalScroll(rememberScrollState()),
        horizontalAlignment = Alignment.CenterHorizontally,
        verticalArrangement = Arrangement.Center
    ) {
        DeepGameMascot(kind = MascotKind.MYSTERY_CLUE, size = 84.dp)
        Spacer(Modifier.height(12.dp))

        Text(
            text = "HIDE FROM ${session.currentGuesser?.name?.uppercase() ?: "GUESSER"}!",
            fontFamily = RubikFontFamily,
            fontWeight = FontWeight.Black,
            fontSize = 23.sp,
            color = themeColors.primaryText,
            textAlign = TextAlign.Center
        )
        Spacer(Modifier.height(4.dp))
        Text(
            text = "Tap a number 1–5",
            fontFamily = NunitoFontFamily,
            fontWeight = FontWeight.ExtraBold,
            fontSize = 15.sp,
            color = themeColors.secondaryText,
            textAlign = TextAlign.Center
        )

        if (session.players.size >= 2) {
            Spacer(Modifier.height(14.dp))
            LazyRow(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                items(session.players, key = { it.id }) { player ->
                    val isSelected = player.id == session.currentGuesser?.id
                    val chipBg = if (isSelected) PicoGold else themeColors.panelBg
                    Surface(
                        onClick = { onSelectGuesser(player.id) },
                        shape = RoundedCornerShape(50),
                        color = chipBg,
                        border = BorderStroke(2.5.dp, if (isSelected) PicoGoldLip else SlateBorder),
                        modifier = Modifier.height(48.dp)
                    ) {
                        Row(
                            modifier = Modifier.padding(horizontal = 14.dp),
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            PlayerAvatar(name = player.name, photoDataUrl = player.photoDataUrl, size = 28.dp)
                            Spacer(Modifier.width(8.dp))
                            Text(
                                text = player.name,
                                fontFamily = RubikFontFamily,
                                fontWeight = FontWeight.Black,
                                fontSize = 14.sp,
                                color = picoboomForegroundOn(chipBg, themeColors.isDark)
                            )
                        }
                    }
                }
            }
        }

        Spacer(Modifier.height(24.dp))

        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.spacedBy(8.dp)
        ) {
            val numberColors = listOf(
                PicoCobalt,
                PicoMagenta,
                PicoGold,
                PicoLime,
                PicoTeal
            )
            (1..5).forEach { number ->
                ArcadePanelCard(
                    onClick = { onPickNumber(number) },
                    containerColor = numberColors[number - 1],
                    cornerRadius = 18.dp,
                    lipHeight = 5.dp,
                    hapticsEnabled = hapticsEnabled,
                    modifier = Modifier
                        .weight(1f)
                        .height(86.dp),
                    testTag = "jo_number_$number"
                ) {
                    Box(
                        modifier = Modifier.fillMaxSize(),
                        contentAlignment = Alignment.Center
                    ) {
                        DoubleOutlinedStickerText(
                            text = "$number",
                            fontSize = 28.sp,
                            fillColor = PureWhite,
                            outerStrokeDp = 7.dp,
                            innerStrokeDp = 4.dp,
                            shadowOffsetDp = 2.dp
                        )
                    }
                }
            }
        }
    }
}

@Composable
private fun ColumnScope.WordRevealContent(
    session: JustOneSessionState,
    hapticsEnabled: Boolean,
    onProceed: () -> Unit
) {
    val themeColors = PicoboomTheme.colors
    Column(
        modifier = Modifier
            .weight(1f)
            .fillMaxWidth()
            .verticalScroll(rememberScrollState()),
        horizontalAlignment = Alignment.CenterHorizontally,
        verticalArrangement = Arrangement.Center
    ) {
        DeepGameMascot(
            kind = MascotKind.MYSTERY_CLUE,
            mood = MascotMood.ALERT,
            size = 76.dp
        )
        Spacer(Modifier.height(10.dp))
        Surface(
            shape = RoundedCornerShape(50),
            color = themeColors.panelBg,
            border = BorderStroke(2.5.dp, picoboomOutlineFor(PicoTeal, SlateBorder))
        ) {
            Text(
                text = "WORD #${session.selectedWordNumber ?: 1} • CLUE-GIVERS ONLY",
                fontFamily = RubikFontFamily,
                fontWeight = FontWeight.Black,
                fontSize = 13.sp,
                color = themeColors.primaryText,
                modifier = Modifier.padding(horizontal = 14.dp, vertical = 6.dp)
            )
        }

        Spacer(Modifier.height(18.dp))

        ArcadePanelCard(
            containerColor = themeColors.panelBg,
            cornerRadius = 24.dp,
            lipHeight = 6.dp,
            modifier = Modifier.fillMaxWidth()
        ) {
            Box(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(vertical = 28.dp, horizontal = 16.dp),
                contentAlignment = Alignment.Center
            ) {
                DoubleOutlinedStickerText(
                    text = session.revealedWord.uppercase(),
                    fontSize = if (session.revealedWord.length > 11) 26.sp else 34.sp,
                    fillColor = PicoGold
                )
            }
        }

        Spacer(Modifier.height(16.dp))

        Text(
            text = if (session.inputMode == JustOneInputMode.PHONE_CLUES) {
                "Each friend enters 1 word on this phone"
            } else {
                "Write your 1-word clues on paper or devices"
            },
            fontFamily = NunitoFontFamily,
            fontWeight = FontWeight.Bold,
            fontSize = 15.sp,
            color = themeColors.secondaryText,
            textAlign = TextAlign.Center
        )
    }

    Spacer(Modifier.height(12.dp))

    ChunkyPillButton(
        text = if (session.inputMode == JustOneInputMode.PHONE_CLUES) "ENTER CLUES" else "DONE",
        onClick = onProceed,
        containerColor = PicoLime,
        contentColor = JetInk,
        stickerIcon = if (session.inputMode == JustOneInputMode.PHONE_CLUES) StickerIconKind.FORWARD_ARROW else StickerIconKind.CHECK_YES,
        height = 62.dp,
        fontSize = 19.sp,
        hapticsEnabled = hapticsEnabled,
        modifier = Modifier.fillMaxWidth(),
        testTag = "jo_word_reveal_proceed"
    )
}

@Composable
private fun ColumnScope.PhoneClueEntryContent(
    session: JustOneSessionState,
    hapticsEnabled: Boolean,
    onSubmitClue: (String) -> Unit
) {
    val themeColors = PicoboomTheme.colors
    val giver = session.currentClueGiver
    var clueInput by remember(giver?.id, session.roundNumber) { mutableStateOf("") }

    Column(
        modifier = Modifier
            .weight(1f)
            .fillMaxWidth()
            .verticalScroll(rememberScrollState()),
        horizontalAlignment = Alignment.CenterHorizontally,
        verticalArrangement = Arrangement.Center
    ) {
        Text(
            text = "CLUE ${session.currentClueGiverIndex + 1} OF ${session.clueGivers.size}",
            fontFamily = RubikFontFamily,
            fontWeight = FontWeight.Black,
            fontSize = 14.sp,
            color = picoboomForegroundOn(PicoGold, themeColors.isDark)
        )
        Spacer(Modifier.height(10.dp))

        if (giver != null) {
            PlayerAvatar(name = giver.name, photoDataUrl = giver.photoDataUrl, size = 68.dp)
            Spacer(Modifier.height(10.dp))
            Text(
                text = "${giver.name}'s Clue",
                fontFamily = RubikFontFamily,
                fontWeight = FontWeight.Black,
                fontSize = 25.sp,
                color = themeColors.primaryText,
                textAlign = TextAlign.Center
            )
        }

        Spacer(Modifier.height(8.dp))
        Surface(
            shape = RoundedCornerShape(50),
            color = themeColors.panelBg,
            border = BorderStroke(2.5.dp, PicoGoldLip)
        ) {
            Text(
                text = "Secret word: ${session.revealedWord.uppercase()}",
                fontFamily = RubikFontFamily,
                fontWeight = FontWeight.Black,
                fontSize = 14.sp,
                color = themeColors.primaryText,
                modifier = Modifier.padding(horizontal = 16.dp, vertical = 8.dp)
            )
        }

        Spacer(Modifier.height(18.dp))

        val existingClues = remember(session.clues, giver?.id) {
            session.clues.filter { it.playerId != giver?.id }.map { it.clueText }
        }
        val clueVerdict = remember(clueInput, session.revealedWord, existingClues) {
            if (clueInput.isBlank()) null
            else WordClueReferee.validateClue(
                clue = clueInput,
                secretWord = session.revealedWord,
                existingClues = existingClues,
                requireSingleWord = true
            )
        }

        ModeRefereeBadge(mode = MainGameMode.JUST_ONE)
        Spacer(Modifier.height(10.dp))

        OutlinedTextField(
            value = clueInput,
            onValueChange = { next ->
                clueInput = next.takeWhile { it != '\n' }
            },
            label = { Text("Enter 1-word clue") },
            singleLine = true,
            isError = clueVerdict?.allowed == false,
            keyboardOptions = KeyboardOptions(imeAction = ImeAction.Done),
            keyboardActions = KeyboardActions(
                onDone = {
                    if (clueInput.isNotBlank() && clueVerdict?.allowed != false) {
                        onSubmitClue(clueInput)
                    }
                }
            ),
            colors = arcadeFieldColors(),
            modifier = Modifier
                .fillMaxWidth()
                .testTag("jo_clue_input")
        )

        if (clueVerdict != null) {
            Spacer(Modifier.height(8.dp))
            ClueRefereeAlertBanner(verdict = clueVerdict)
        }

        val trimmedClue = clueInput.trim()
        if (trimmedClue.contains(' ')) {
            Spacer(Modifier.height(8.dp))
            Text(
                text = "1-word limit — only \"${trimmedClue.substringBefore(' ')}\" will be kept",
                fontFamily = NunitoFontFamily,
                fontWeight = FontWeight.Bold,
                fontSize = 13.sp,
                color = themeColors.secondaryText,
                textAlign = TextAlign.Center
            )
        }
    }

    Spacer(Modifier.height(12.dp))

    val canLock = clueInput.trim().isNotEmpty() &&
        WordClueReferee.validateClue(
            clue = clueInput,
            secretWord = session.revealedWord,
            existingClues = session.clues.filter { it.playerId != giver?.id }.map { it.clueText },
            requireSingleWord = true
        ).allowed

    ChunkyPillButton(
        text = "LOCK CLUE",
        onClick = { onSubmitClue(clueInput) },
        enabled = canLock,
        containerColor = PicoLime,
        contentColor = JetInk,
        stickerIcon = StickerIconKind.CHECK_YES,
        height = 62.dp,
        fontSize = 19.sp,
        hapticsEnabled = hapticsEnabled,
        modifier = Modifier.fillMaxWidth(),
        testTag = "jo_lock_clue_button"
    )
}

@OptIn(ExperimentalLayoutApi::class)
@Composable
private fun ColumnScope.ReviewCluesContent(
    session: JustOneSessionState,
    hapticsEnabled: Boolean,
    onToggleCancel: (String) -> Unit,
    onFinishReview: () -> Unit
) {
    val themeColors = PicoboomTheme.colors
    Column(
        modifier = Modifier
            .weight(1f)
            .fillMaxWidth()
            .verticalScroll(rememberScrollState()),
        horizontalAlignment = Alignment.CenterHorizontally,
        verticalArrangement = Arrangement.Center
    ) {
        Text(
            text = "TAP TO CANCEL IDENTICAL CLUES",
            fontFamily = RubikFontFamily,
            fontWeight = FontWeight.Black,
            fontSize = 19.sp,
            color = PureWhite,
            textAlign = TextAlign.Center
        )
        Spacer(Modifier.height(4.dp))
        Text(
            text = "Keep ${session.currentGuesser?.name ?: "Guesser"} looking away until done",
            fontFamily = NunitoFontFamily,
            fontWeight = FontWeight.Bold,
            fontSize = 14.sp,
            color = PureWhite,
            textAlign = TextAlign.Center
        )
        Spacer(Modifier.height(10.dp))
        val validCount = session.clues.count { !it.isCanceled }
        val canceledCount = session.clues.size - validCount
        Surface(
            shape = RoundedCornerShape(50),
            color = themeColors.panelBg,
            border = BorderStroke(2.5.dp, picoboomOutlineFor(PicoCobalt, SlateBorder))
        ) {
            Text(
                text = "Word: ${session.revealedWord.uppercase()} • $validCount valid, $canceledCount canceled",
                fontFamily = RubikFontFamily,
                fontWeight = FontWeight.Black,
                fontSize = 12.sp,
                color = themeColors.primaryText,
                modifier = Modifier.padding(horizontal = 14.dp, vertical = 6.dp)
            )
        }

        Spacer(Modifier.height(16.dp))

        FlowRow(
            horizontalArrangement = Arrangement.spacedBy(10.dp),
            verticalArrangement = Arrangement.spacedBy(10.dp),
            modifier = Modifier.fillMaxWidth()
        ) {
            session.clues.forEach { clue ->
                val cardBg = if (clue.isCanceled) PicoMagenta else themeColors.panelBg
                ArcadePanelCard(
                    onClick = { onToggleCancel(clue.playerId) },
                    containerColor = cardBg,
                    cornerRadius = 18.dp,
                    lipHeight = 4.dp,
                    hapticsEnabled = hapticsEnabled,
                    testTag = "jo_review_clue_${clue.playerId}"
                ) {
                    Column(
                        modifier = Modifier.padding(horizontal = 16.dp, vertical = 12.dp),
                        horizontalAlignment = Alignment.CenterHorizontally
                    ) {
                        Row(
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(6.dp)
                        ) {
                            StickerIcon(
                                kind = if (clue.isCanceled) StickerIconKind.CLOSE_CROSS else StickerIconKind.CHECK_YES,
                                contentDescription = if (clue.isCanceled) "Canceled" else "Valid",
                                size = 18.dp
                            )
                            Text(
                                text = clue.clueText,
                                fontFamily = RubikFontFamily,
                                fontWeight = FontWeight.Black,
                                fontSize = 20.sp,
                                color = picoboomForegroundOn(cardBg, themeColors.isDark),
                                textDecoration = if (clue.isCanceled) TextDecoration.LineThrough else TextDecoration.None
                            )
                        }
                        Spacer(Modifier.height(2.dp))
                        Text(
                            text = if (clue.isCanceled) "${clue.playerName} • CANCELED" else clue.playerName,
                            fontFamily = NunitoFontFamily,
                            fontWeight = FontWeight.Bold,
                            fontSize = 11.sp,
                            color = picoboomSubtitleOn(cardBg, themeColors.isDark)
                        )
                    }
                }
            }
        }
    }

    Spacer(Modifier.height(12.dp))

    ChunkyPillButton(
        text = "SHOW ${session.currentGuesser?.name?.uppercase() ?: "GUESSER"}",
        onClick = onFinishReview,
        containerColor = PicoLime,
        contentColor = JetInk,
        stickerIcon = StickerIconKind.FORWARD_ARROW,
        height = 62.dp,
        fontSize = 18.sp,
        hapticsEnabled = hapticsEnabled,
        modifier = Modifier.fillMaxWidth(),
        testTag = "jo_finish_review_button"
    )
}

@OptIn(ExperimentalLayoutApi::class)
@Composable
private fun ColumnScope.GuesserInputContent(
    session: JustOneSessionState,
    hapticsEnabled: Boolean,
    onToggleSecretPeek: () -> Unit,
    onResolveGuess: (String, Boolean) -> Unit
) {
    val themeColors = PicoboomTheme.colors
    var guessText by remember(session.roundNumber) { mutableStateOf("") }

    Column(
        modifier = Modifier
            .weight(1f)
            .fillMaxWidth()
            .verticalScroll(rememberScrollState()),
        horizontalAlignment = Alignment.CenterHorizontally,
        verticalArrangement = Arrangement.Center
    ) {
        Text(
            text = "${session.currentGuesser?.name?.uppercase() ?: "GUESSER"}'S GUESS",
            fontFamily = RubikFontFamily,
            fontWeight = FontWeight.Black,
            fontSize = 23.sp,
            color = picoboomForegroundOn(PicoLime, themeColors.isDark),
            textAlign = TextAlign.Center
        )

        Spacer(Modifier.height(12.dp))

        if (session.inputMode == JustOneInputMode.PHONE_CLUES) {
            val validClues = session.validClues
            if (validClues.isEmpty()) {
                ArcadePanelCard(
                    containerColor = themeColors.panelBg,
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Text(
                        text = "All clues canceled! Take a blind guess.",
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
            } else {
                FlowRow(
                    horizontalArrangement = Arrangement.spacedBy(8.dp),
                    verticalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    validClues.forEach { clue ->
                        Surface(
                            shape = RoundedCornerShape(16.dp),
                            color = themeColors.panelBg,
                            border = BorderStroke(2.5.dp, SlateBorder)
                        ) {
                            Text(
                                text = clue.clueText,
                                fontFamily = RubikFontFamily,
                                fontWeight = FontWeight.Black,
                                fontSize = 18.sp,
                                color = themeColors.primaryText,
                                modifier = Modifier.padding(horizontal = 16.dp, vertical = 10.dp)
                            )
                        }
                    }
                }
            }
        } else {
            Text(
                text = "Read your friends' valid clues aloud",
                fontFamily = NunitoFontFamily,
                fontWeight = FontWeight.Bold,
                fontSize = 15.sp,
                color = themeColors.secondaryText,
                textAlign = TextAlign.Center
            )
        }

        Spacer(Modifier.height(16.dp))

        OutlinedTextField(
            value = guessText,
            onValueChange = { guessText = it },
            label = { Text("Type final guess") },
            singleLine = true,
            colors = arcadeFieldColors(),
            modifier = Modifier
                .fillMaxWidth()
                .testTag("jo_guesser_input")
        )

        Spacer(Modifier.height(12.dp))

        Surface(
            onClick = onToggleSecretPeek,
            shape = RoundedCornerShape(50),
            color = PicoGold,
            border = BorderStroke(2.5.dp, PicoGoldLip),
            modifier = Modifier.height(48.dp)
        ) {
            Row(
                modifier = Modifier.padding(horizontal = 16.dp),
                verticalAlignment = Alignment.CenterVertically
            ) {
                StickerIcon(
                    kind = if (session.secretWordPeekedInGuess) StickerIconKind.EYE_HIDE else StickerIconKind.EYE_PEEK,
                    contentDescription = "Reveal Secret Word",
                    size = 18.dp
                )
                Spacer(Modifier.width(6.dp))
                Text(
                    text = if (session.secretWordPeekedInGuess) session.revealedWord.uppercase() else "REVEAL SECRET WORD",
                    fontFamily = RubikFontFamily,
                    fontWeight = FontWeight.Black,
                    fontSize = 13.sp,
                    color = PicoGoldText
                )
            }
        }
    }

    Spacer(Modifier.height(10.dp))

    Row(
        modifier = Modifier.fillMaxWidth(),
        horizontalArrangement = Arrangement.spacedBy(10.dp)
    ) {
        ChunkyPillButton(
            text = "WRONG",
            onClick = { onResolveGuess(guessText, false) },
            containerColor = PicoMagenta,
            contentColor = PureWhite,
            stickerIcon = StickerIconKind.CLOSE_CROSS,
            height = 60.dp,
            fontSize = 17.sp,
            hapticsEnabled = hapticsEnabled,
            modifier = Modifier.weight(1f),
            testTag = "jo_wrong_button"
        )
        ChunkyPillButton(
            text = "CORRECT +1",
            onClick = { onResolveGuess(guessText.ifBlank { session.revealedWord }, true) },
            containerColor = PicoLime,
            contentColor = JetInk,
            stickerIcon = StickerIconKind.CHECK_YES,
            height = 60.dp,
            fontSize = 17.sp,
            hapticsEnabled = hapticsEnabled,
            modifier = Modifier.weight(1f),
            testTag = "jo_correct_button"
        )
    }
}

@Composable
private fun ColumnScope.RoundResultContent(
    session: JustOneSessionState,
    hapticsEnabled: Boolean,
    onNextRound: (String?) -> Unit
) {
    val themeColors = PicoboomTheme.colors
    val isCorrect = session.lastGuessCorrect == true
    val defaultNextIdx = if (session.players.isNotEmpty()) (session.guesserIndex + 1) % session.players.size else 0
    var selectedNextGuesserId by remember(session.roundNumber) {
        mutableStateOf(session.players.getOrNull(defaultNextIdx)?.id)
    }

    Column(
        modifier = Modifier
            .weight(1f)
            .fillMaxWidth()
            .verticalScroll(rememberScrollState()),
        horizontalAlignment = Alignment.CenterHorizontally,
        verticalArrangement = Arrangement.Center
    ) {
        DeepGameMascot(
            kind = MascotKind.MYSTERY_CLUE,
            mood = if (isCorrect) MascotMood.CELEBRATING else MascotMood.SAD,
            size = 86.dp
        )
        Spacer(Modifier.height(10.dp))
        DoubleOutlinedStickerText(
            text = if (isCorrect) "+1 POINT!" else "TRICKY WORD!",
            fontSize = 30.sp,
            fillColor = if (isCorrect) PicoGold else PicoMagenta
        )
        if (!isCorrect) {
            Text(
                text = "0 pts • Ready for the next round",
                fontFamily = NunitoFontFamily,
                fontWeight = FontWeight.Bold,
                fontSize = 14.sp,
                color = PureWhite
            )
        }

        Spacer(Modifier.height(16.dp))

        ArcadePanelCard(
            containerColor = themeColors.panelBg,
            cornerRadius = 22.dp,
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
                    text = "SECRET WORD",
                    fontFamily = NunitoFontFamily,
                    fontWeight = FontWeight.Bold,
                    fontSize = 12.sp,
                    color = themeColors.secondaryText
                )
                DoubleOutlinedStickerText(
                    text = session.revealedWord.uppercase(),
                    fontSize = 26.sp,
                    fillColor = PicoGold
                )
                if (session.guesserGuess.isNotBlank()) {
                    Text(
                        text = "Guessed: \"${session.guesserGuess}\"",
                        fontFamily = NunitoFontFamily,
                        fontWeight = FontWeight.Bold,
                        fontSize = 14.sp,
                        color = themeColors.primaryText,
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis
                    )
                }
            }
        }

        if (session.players.size >= 2) {
            Spacer(Modifier.height(16.dp))
            Text(
                text = "Tap Next Guesser:",
                fontFamily = NunitoFontFamily,
                fontWeight = FontWeight.Bold,
                fontSize = 14.sp,
                color = themeColors.secondaryText
            )
            Spacer(Modifier.height(8.dp))
            LazyRow(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                items(session.players, key = { it.id }) { player ->
                    val picked = player.id == selectedNextGuesserId
                    val chipBg = if (picked) PicoGold else themeColors.panelBg
                    Surface(
                        onClick = { selectedNextGuesserId = player.id },
                        shape = RoundedCornerShape(50),
                        color = chipBg,
                        border = BorderStroke(2.5.dp, if (picked) PicoGoldLip else SlateBorder),
                        modifier = Modifier.height(48.dp)
                    ) {
                        Row(
                            modifier = Modifier.padding(horizontal = 14.dp),
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            PlayerAvatar(name = player.name, photoDataUrl = player.photoDataUrl, size = 28.dp)
                            Spacer(Modifier.width(8.dp))
                            Text(
                                text = player.name,
                                fontFamily = RubikFontFamily,
                                fontWeight = FontWeight.Black,
                                fontSize = 14.sp,
                                color = picoboomForegroundOn(chipBg, themeColors.isDark)
                            )
                        }
                    }
                }
            }
        }
    }

    Spacer(Modifier.height(10.dp))

    ChunkyPillButton(
        text = "NEXT ROUND",
        onClick = { onNextRound(selectedNextGuesserId) },
        containerColor = PicoLime,
        contentColor = JetInk,
        stickerIcon = StickerIconKind.FORWARD_ARROW,
        height = 62.dp,
        fontSize = 19.sp,
        hapticsEnabled = hapticsEnabled,
        modifier = Modifier.fillMaxWidth(),
        testTag = "jo_next_round_button"
    )
}
