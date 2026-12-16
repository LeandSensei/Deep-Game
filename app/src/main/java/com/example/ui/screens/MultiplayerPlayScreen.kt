package com.example.ui.screens

import androidx.activity.compose.BackHandler
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.WindowInsets
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.safeDrawing
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.layout.windowInsetsPadding
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.DisposableEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalView
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.runtime.LaunchedEffect
import com.example.audio.AudioMood
import com.example.audio.PartyAudioEffect
import com.example.audio.defaultAudioMood
import com.example.multiplayer.RoomConnectionStatus
import com.example.multiplayer.UnifiedMultiplayerSnapshot
import com.example.multiplayer.displayTitle
import com.example.ui.components.ActiveGameThemeState
import com.example.ui.components.AnimatedGradientBackdrop
import com.example.ui.components.AutoFitPillLabel
import com.example.ui.components.ChunkyPillButton
import com.example.ui.components.DoubleOutlinedStickerText
import com.example.ui.components.FullBleedTopBar
import com.example.ui.components.InGameLoserSettingsSheet
import com.example.ui.components.InGameTutorialDialog
import com.example.ui.components.LocalActiveGameTheme
import com.example.ui.components.LocalLoserConsequences
import com.example.ui.components.LoserConsequenceRouletteSheet
import com.example.ui.components.PicoboomQuitSheet
import com.example.ui.components.StickerIconButton
import com.example.ui.components.StickerIconKind
import com.example.ui.components.supportsLoserConsequences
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
import com.example.ui.theme.RubikFontFamily
import com.example.viewmodel.MainGameMode

@Composable
fun MultiplayerPlayScreen(
    snapshot: UnifiedMultiplayerSnapshot,
    hapticsEnabled: Boolean,
    onAction: (actionType: String, payload: Map<String, Any?>) -> Unit,
    onExitRoom: () -> Unit
) {
    val view = LocalView.current
    DisposableEffect(view) {
        view.keepScreenOn = true
        onDispose { view.keepScreenOn = false }
    }

    var showExitDialog by remember { mutableStateOf(false) }
    var showTutorial by remember { mutableStateOf(false) }
    var showInGameSettings by remember { mutableStateOf(false) }
    var activeRouletteLoser by remember { mutableStateOf<String?>(null) }
    var lastRouletteKey by remember { mutableStateOf("") }
    val loserConsequences = LocalLoserConsequences.current
    val supportsConsequences = snapshot.mode.supportsLoserConsequences()

    // Automatic Loser Consequence Roulette trigger for all eligible multi-phone competitive modes
    val pub = snapshot.publicData
    val phase = pub.str("phase", "")
    val roundNum = pub.longVal("roundNumber", 1)
    val detectedLoss: Pair<String, String>? = remember(snapshot.mode, phase, roundNum, pub) {
        if (!supportsConsequences) return@remember null
        when (snapshot.mode) {
            MainGameMode.WAVELENGTH -> {
                if (phase == "REVEAL_SCORE" && pub.longVal("lastPoints", 1) == 0L) {
                    val p = pub.str("psychicName", "Psychic")
                    "WV_${roundNum}" to "$p & Team"
                } else null
            }
            MainGameMode.JUST_ONE -> {
                if (phase == "ROUND_RESULT" && !pub.bool("lastGuessCorrect", true)) {
                    val g = pub.str("guesserName", "Guesser")
                    "JO_${roundNum}" to g
                } else null
            }
            MainGameMode.MONIKERS -> {
                if (phase == "FINAL_SUMMARY") {
                    val t1 = pub.longVal("team1Score", 0)
                    val t2 = pub.longVal("team2Score", 0)
                    val loser = when {
                        t1 < t2 -> "TEAM 1"
                        t2 < t1 -> "TEAM 2"
                        else -> "BOTH TEAMS"
                    }
                    "MO_END_${t1}_${t2}" to loser
                } else null
            }
            MainGameMode.DECRYPTO -> {
                if (phase == "GAME_OVER") {
                    val w = pub.str("winnerTeam", "")
                    val loser = if (w.equals("WHITE", ignoreCase = true)) "BLACK TEAM" else "WHITE TEAM"
                    "DE_END_${roundNum}_$w" to loser
                } else null
            }
            MainGameMode.SECRET_COUNCIL -> {
                if (phase == "GAME_OVER") {
                    val w = pub.str("winnerFaction", "")
                    val loser = if (w.contains("BUILDER", ignoreCase = true)) "SABOTEURS & MASTERMIND" else "BUILDERS"
                    "SC_END_$w" to loser
                } else null
            }
            MainGameMode.MYSTERY_HEIST -> {
                if (phase == "GAME_OVER") {
                    val w = pub.str("winner", "")
                    val loser = if (w.contains("THIEF", ignoreCase = true)) "INVESTIGATORS" else "THE THIEF"
                    "MH_END_$w" to loser
                } else null
            }
            MainGameMode.SO_CLOVER -> {
                if (phase == "ROUND_SCORE" && pub.longVal("lastPoints", 6) < 4L) {
                    val active = pub.str("activePlayerName", "The Team")
                    "CL_${roundNum}" to active
                } else null
            }
            MainGameMode.TELESTRATIONS -> {
                if (phase == "SUMMARY") {
                    "TE_END_${roundNum}" to "THE DRIFTED CHAIN"
                } else null
            }
            MainGameMode.HUGOT -> {
                if (phase == "GAME_OVER") {
                    val scores = pub.mapList("scoreboard")
                    val lowest = scores.minByOrNull { it.longVal("score", 0) }?.str("name", "")?.ifBlank { "Challengers" } ?: "Challengers"
                    "HG_END_${roundNum}_$lowest" to lowest
                } else null
            }
            MainGameMode.COMEDY_GOD -> {
                if (phase == "GAME_OVER") {
                    val scores = pub.mapList("scoreboard")
                    val lowest = scores.minByOrNull { it.longVal("score", 0) }?.str("name", "")?.ifBlank { "Lowest Scorer" } ?: "Lowest Scorer"
                    "CG_END_${roundNum}_$lowest" to lowest
                } else null
            }
            MainGameMode.CODENAMES -> {
                if (phase == "GAME_OVER") {
                    val w = pub.str("winnerTeam", "")
                    val loser = if (w.equals("RED", ignoreCase = true)) "BLUE TEAM" else "RED TEAM"
                    "CN_END_$w" to loser
                } else null
            }
            MainGameMode.INSIDER -> {
                if (phase == "RESULT") {
                    val w = pub.str("winnerLabel", "")
                    val loser = when {
                        w.contains("INSIDER", ignoreCase = true) -> "COMMONS & MASTER"
                        w.contains("COMMON", ignoreCase = true) -> "THE INSIDER"
                        else -> "EVERYONE"
                    }
                    "IN_END_$w" to loser
                } else null
            }
            else -> null
        }
    }

    LaunchedEffect(detectedLoss, loserConsequences.enabled) {
        if (loserConsequences.enabled && detectedLoss != null && detectedLoss.first != lastRouletteKey) {
            lastRouletteKey = detectedLoss.first
            activeRouletteLoser = detectedLoss.second
        }
    }

    BackHandler { showExitDialog = true }

    val themeColors = PicoboomTheme.colors
    val topColor = when (snapshot.mode) {
        MainGameMode.JUST_ONE -> PicoTeal
        MainGameMode.SECRET_COUNCIL -> PicoViolet
        MainGameMode.MYSTERY_HEIST -> PicoMagenta
        MainGameMode.DECRYPTO -> PicoCobalt
        MainGameMode.TELESTRATIONS -> PicoGold
        MainGameMode.SO_CLOVER -> PicoLime
        MainGameMode.TRUTH_OR_DARE -> PicoMagenta
        MainGameMode.WAVELENGTH -> PicoLime
        MainGameMode.MONIKERS -> PicoTangerine
        MainGameMode.DEEP_TALKS -> PicoTeal
        MainGameMode.HUGOT -> PicoMagenta
        MainGameMode.PARANOIA -> PicoViolet
        MainGameMode.CHARADES -> PicoGold
        MainGameMode.COMEDY_GOD -> PicoViolet
        MainGameMode.MOST_LIKELY_TO -> PicoCobalt
        MainGameMode.CODENAMES -> PicoMagenta
        MainGameMode.INSIDER -> PicoTeal
        MainGameMode.COLOR_HUNT -> PicoTeal
        MainGameMode.HOLE_IN_THE_WALL -> PicoCobalt
        MainGameMode.TIK_TIK_BANANA -> PicoGold
    }

    val explicitlyLost = (pub["won"] as? Boolean == false) ||
        (pub["teamWon"] as? Boolean == false) ||
        (pub["success"] as? Boolean == false) ||
        (pub["passed"] as? Boolean == false)

    val mpCelebrating = !explicitlyLost && (
        phase in setOf(
            "GAME_OVER", "FINAL_SUMMARY", "SUMMARY", "RESULT", "ROUND_RESULT",
            "ROUND_RESULTS", "ROUND_SCORE", "ROUND_WINNER", "TALLY_REVEAL", "FINISHED"
        ) || (phase == "REVEAL_SCORE" && pub.longVal("lastPoints", 1) > 0L)
    )

    val secRemaining = pub.longVal("secondsRemaining", -1L).takeIf { it >= 0L }
        ?: pub.longVal("quizSecondsRemaining", -1L).takeIf { it >= 0L }
        ?: -1L

    val mpTension = when {
        mpCelebrating -> 0f
        secRemaining in 0L..25L -> ((25L - secRemaining).toFloat() / 25f).coerceIn(0f, 1f)
        phase in setOf(
            "VOTE_RESULT", "FINAL_WITNESS_STEAL", "TIE_BREAK_CHOICE",
            "REVEAL_AND_DELIVER", "SECRET_VOTE", "DEDUCTION_VOTE_1", "DEDUCTION_VOTE_2"
        ) -> 0.55f
        else -> 0f
    }

    val mpMood = when {
        mpCelebrating -> AudioMood.VICTORY_FANFARE
        mpTension >= 0.6f -> AudioMood.TENSION_FAST
        else -> snapshot.mode.defaultAudioMood()
    }

    PartyAudioEffect(mood = mpMood, tensionLevel = mpTension)

    CompositionLocalProvider(
        LocalActiveGameTheme provides ActiveGameThemeState(
            mode = snapshot.mode,
            tensionLevel = mpTension,
            celebrating = mpCelebrating
        )
    ) {
        AnimatedGradientBackdrop(
            topColor = topColor,
            bottomColor = themeColors.stageBg,
            mode = snapshot.mode,
            tensionLevel = mpTension,
            celebrating = mpCelebrating
        ) {
            Column(
                modifier = Modifier
                    .fillMaxSize()
                    .windowInsetsPadding(WindowInsets.safeDrawing)
                    .padding(start = 20.dp, end = 20.dp, top = 20.dp, bottom = 26.dp)
                    .widthIn(max = 600.dp)
                    .align(Alignment.Center)
            ) {
            FullBleedTopBar(
                onExit = { showExitDialog = true },
                exitDescription = "Exit Room",
                exitTestTag = "mp_exit_button",
                buttonContainerColor = PicoMagenta,
                centerContent = {
                    val codeTag = if (snapshot.roomCode.isNotBlank()) " • ${snapshot.roomCode}" else ""
                    Surface(
                        shape = RoundedCornerShape(50),
                        color = themeColors.panelBg,
                        border = BorderStroke(2.5.dp, themeColors.borderInk)
                    ) {
                        AutoFitPillLabel(
                            text = "${snapshot.mode.displayTitle()}$codeTag",
                            color = themeColors.primaryText,
                            maxFontSize = 14.sp,
                            minFontSize = 10.sp,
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
                        testTag = "mp_help_button"
                    )
                    if (supportsConsequences) {
                        StickerIconButton(
                            iconKind = StickerIconKind.SETTINGS_GEAR,
                            contentDescription = "Game Settings",
                            onClick = { showInGameSettings = true },
                            containerColor = PicoCobalt,
                            hapticsEnabled = hapticsEnabled,
                            testTag = "mp_settings_button"
                        )
                    }
                }
            )

            Spacer(Modifier.height(12.dp))

            if (snapshot.status == RoomConnectionStatus.ENDED) {
                Column(
                    modifier = Modifier.weight(1f).fillMaxWidth(),
                    horizontalAlignment = Alignment.CenterHorizontally,
                    verticalArrangement = Arrangement.Center
                ) {
                    DoubleOutlinedStickerText(
                        text = "ROOM ENDED",
                        fontSize = 30.sp,
                        fillColor = PicoMagenta
                    )
                    Spacer(Modifier.height(8.dp))
                    Text(
                        text = "The host closed this multiplayer room.",
                        fontFamily = NunitoFontFamily,
                        fontWeight = FontWeight.Bold,
                        color = themeColors.primaryText
                    )
                    Spacer(Modifier.height(24.dp))
                    ChunkyPillButton(
                        text = "BACK TO MENU",
                        onClick = onExitRoom,
                        containerColor = PicoGold,
                        lipColor = JetInk,
                        contentColor = JetInk,
                        hapticsEnabled = hapticsEnabled,
                        modifier = Modifier.fillMaxWidth()
                    )
                }
            } else {
                Box(modifier = Modifier.weight(1f).fillMaxWidth()) {
                    when (snapshot.mode) {
                        MainGameMode.JUST_ONE -> MultiPhoneJustOneView(snapshot, hapticsEnabled, onAction)
                        MainGameMode.SECRET_COUNCIL -> MultiPhoneSecretCouncilView(snapshot, hapticsEnabled, onAction)
                        MainGameMode.MYSTERY_HEIST -> MultiPhoneMysteryHeistView(snapshot, hapticsEnabled, onAction)
                        MainGameMode.DECRYPTO -> MultiPhoneDecryptoView(snapshot, hapticsEnabled, onAction)
                        MainGameMode.TELESTRATIONS -> MultiPhoneTelestrationsView(snapshot, hapticsEnabled, onAction)
                        MainGameMode.SO_CLOVER -> MultiPhoneSoCloverView(snapshot, hapticsEnabled, onAction)
                        MainGameMode.TRUTH_OR_DARE -> MultiPhoneTodView(snapshot, hapticsEnabled, onAction)
                        MainGameMode.WAVELENGTH -> MultiPhoneWavelengthView(snapshot, hapticsEnabled, onAction)
                        MainGameMode.MONIKERS -> MultiPhoneMonikersView(snapshot, hapticsEnabled, onAction)
                        MainGameMode.DEEP_TALKS -> MultiPhoneDeepTalksView(snapshot, hapticsEnabled, onAction)
                        MainGameMode.HUGOT -> MultiPhoneHugotView(snapshot, hapticsEnabled, onAction)
                        MainGameMode.COMEDY_GOD -> MultiPhoneComedyGodView(snapshot, hapticsEnabled, onAction)
                        MainGameMode.MOST_LIKELY_TO -> MultiPhoneMostLikelyView(snapshot, hapticsEnabled, onAction)
                        MainGameMode.CODENAMES -> MultiPhoneCodenamesView(snapshot, hapticsEnabled, onAction)
                        MainGameMode.INSIDER -> MultiPhoneInsiderView(snapshot, hapticsEnabled, onAction)
                        MainGameMode.PARANOIA,
                        MainGameMode.CHARADES,
                        MainGameMode.COLOR_HUNT,
                        MainGameMode.HOLE_IN_THE_WALL,
                        MainGameMode.TIK_TIK_BANANA -> Unit
                    }
                }
            }
        }
    }
    }

    if (showInGameSettings) {
        InGameLoserSettingsSheet(
            mode = snapshot.mode,
            hapticsEnabled = hapticsEnabled,
            onDismiss = { showInGameSettings = false }
        )
    }

    activeRouletteLoser?.let { loserName ->
        LoserConsequenceRouletteSheet(
            loserLabel = loserName,
            mascot = mascotForMode(snapshot.mode),
            doneButtonText = "DONE",
            hapticsEnabled = hapticsEnabled,
            onDone = { activeRouletteLoser = null }
        )
    }

    if (showTutorial) {
        InGameTutorialDialog(mode = snapshot.mode, hapticsEnabled = hapticsEnabled) {
            showTutorial = false
        }
    }

    if (showExitDialog) {
        PicoboomQuitSheet(
            title = if (snapshot.isHost) "END GAME?" else "QUIT GAME?",
            subtitle = if (snapshot.isHost) {
                "This closes the room for all connected players."
            } else {
                "You will leave room ${snapshot.roomCode}."
            },
            quitLabel = if (snapshot.isHost) "End Room" else "Leave",
            keepPlayingLabel = "Keep Playing",
            onKeepPlaying = { showExitDialog = false },
            onQuit = {
                showExitDialog = false
                onExitRoom()
            },
            hapticsEnabled = hapticsEnabled
        )
    }
}

// =========================================================================
// SAFE MAP PROJECTION READERS
// =========================================================================

internal fun Map<String, Any?>.str(key: String, default: String = ""): String =
    (this[key] as? String) ?: default

internal fun Map<String, Any?>.bool(key: String, default: Boolean = false): Boolean =
    (this[key] as? Boolean) ?: default

internal fun Map<String, Any?>.longVal(key: String, default: Long = 0L): Long =
    (this[key] as? Number)?.toLong() ?: default

internal fun Map<String, Any?>.doubleVal(key: String, default: Double = 0.0): Double =
    (this[key] as? Number)?.toDouble() ?: default

internal fun Map<String, Any?>.strList(key: String): List<String> =
    (this[key] as? List<*>)?.mapNotNull { it as? String }.orEmpty()

internal fun Map<String, Any?>.longList(key: String): List<Long> =
    (this[key] as? List<*>)?.mapNotNull { (it as? Number)?.toLong() }.orEmpty()

@Suppress("UNCHECKED_CAST")
internal fun Map<String, Any?>.mapList(key: String): List<Map<String, Any?>> =
    (this[key] as? List<*>)?.mapNotNull { it as? Map<String, Any?> }.orEmpty()
