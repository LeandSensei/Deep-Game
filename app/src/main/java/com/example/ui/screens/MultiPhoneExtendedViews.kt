package com.example.ui.screens

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ExperimentalLayoutApi
import androidx.compose.foundation.layout.FlowRow
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.audio.LocalPartyAudio
import com.example.audio.SfxKind
import com.example.multiplayer.UnifiedMultiplayerSnapshot
import com.example.referee.ClueRefereeAlertBanner
import com.example.referee.ModeRefereeBadge
import com.example.referee.WordClueReferee
import com.example.viewmodel.MainGameMode
import com.example.ui.components.ArcadePanelCard
import com.example.ui.components.ChunkyPillButton
import com.example.ui.components.DeepGameMascot
import com.example.ui.components.DoubleOutlinedStickerText
import com.example.ui.components.MascotKind
import com.example.ui.components.MascotMood
import com.example.ui.components.StickerIconKind
import com.example.ui.theme.JetInk
import com.example.ui.theme.NunitoFontFamily
import com.example.ui.theme.PicoCobalt
import com.example.ui.theme.PicoGold
import com.example.ui.theme.PicoLime
import com.example.ui.theme.PicoMagenta
import com.example.ui.theme.PicoTeal
import com.example.ui.theme.PicoViolet
import com.example.ui.theme.PicoboomTheme
import com.example.ui.theme.PureWhite
import com.example.ui.theme.RubikFontFamily
import com.example.ui.theme.picoboomForegroundOn

// =========================================================================
// 11. HUGOT (MULTI-PHONE)
// =========================================================================

@Composable
fun MultiPhoneHugotView(
    snapshot: UnifiedMultiplayerSnapshot,
    hapticsEnabled: Boolean,
    onAction: (String, Map<String, Any?>) -> Unit
) {
    val pub = snapshot.publicData
    val priv = snapshot.privateData
    val phase = pub.str("phase", "PLAYER_PICK_WORD")
    val roundNumber = pub.longVal("roundNumber", 1)
    val targetScore = pub.longVal("targetScore", 5)
    val masterName = pub.str("masterName", "Master")
    val prompt = pub.str("currentPrompt", "")
    val pickedCount = pub.longVal("pickedCount", 0)
    val expectedCount = pub.longVal("expectedCount", 1)
    val pickedWords = pub.mapList("pickedWords")
    val scores = pub.mapList("scores")
    val lastRoundWinnerName = pub.str("lastRoundWinnerName", "")
    val overallWinnerName = pub.str("overallWinnerName", "")

    val isMaster = priv.bool("isMaster", false)
    val hand = priv.strList("hand")
    val chosenWord = priv.str("chosenWord", "")
    val hasSwapped = priv.bool("hasSwapped", false)
    val themeColors = PicoboomTheme.colors
    val audio = LocalPartyAudio.current
    var swapMode by remember(roundNumber) { mutableStateOf(false) }
    var lastHgPhase by remember { mutableStateOf(phase) }
    LaunchedEffect(phase) {
        if (phase != lastHgPhase) {
            lastHgPhase = phase
            when (phase) {
                "REVEAL_AND_DELIVER" -> audio.playSfx(SfxKind.CARD_FLIP)
                "ROUND_WINNER" -> audio.playSfx(SfxKind.SCORE_UP)
                "GAME_OVER" -> audio.playSfx(SfxKind.WIN_FANFARE)
            }
        }
    }

    Column(
        modifier = Modifier.fillMaxSize().verticalScroll(rememberScrollState()),
        horizontalAlignment = Alignment.CenterHorizontally,
        verticalArrangement = Arrangement.Center
    ) {
        DeepGameMascot(
            kind = MascotKind.SPROUT_POET,
            mood = if (phase == "ROUND_WINNER" || phase == "GAME_OVER") MascotMood.CELEBRATING else MascotMood.WARM,
            size = 72.dp,
            animate = true
        )
        Spacer(Modifier.height(10.dp))
        Surface(
            shape = RoundedCornerShape(50),
            color = PicoGold,
            border = BorderStroke(2.5.dp, themeColors.borderInk)
        ) {
            Text(
                "ROUND $roundNumber • FIRST TO $targetScore • MASTER: $masterName",
                fontFamily = RubikFontFamily,
                fontWeight = FontWeight.Black,
                fontSize = 12.sp,
                color = JetInk,
                textAlign = TextAlign.Center,
                modifier = Modifier.padding(horizontal = 12.dp, vertical = 6.dp)
            )
        }
        Spacer(Modifier.height(10.dp))

        ArcadePanelCard(
            containerColor = themeColors.panelBg,
            cornerRadius = 22.dp,
            lipHeight = 5.dp,
            modifier = Modifier.fillMaxWidth()
        ) {
            Text(prompt, fontFamily = RubikFontFamily, fontWeight = FontWeight.Black, fontSize = 20.sp, color = themeColors.primaryText, textAlign = TextAlign.Center, modifier = Modifier.fillMaxWidth().padding(18.dp))
        }
        Spacer(Modifier.height(14.dp))

        when (phase) {
            "MASTER_REVEAL_PROMPT", "PLAYER_PICK_SHIELD", "PLAYER_PICK_WORD" -> {
                if (isMaster) {
                    Text("Waiting for Poets ($pickedCount / $expectedCount locked in)...", fontFamily = NunitoFontFamily, fontWeight = FontWeight.Bold, color = themeColors.primaryText)
                    Spacer(Modifier.height(14.dp))
                    if (snapshot.isHost || isMaster) {
                        ChunkyPillButton(
                            text = "REVEAL CHOSEN WORDS",
                            onClick = { onAction("HG_FORCE_DELIVER", emptyMap()) },
                            containerColor = PicoGold,
                            lipColor = JetInk,
                            contentColor = JetInk,
                            height = 56.dp,
                            fontSize = 16.sp,
                            hapticsEnabled = hapticsEnabled,
                            modifier = Modifier.fillMaxWidth()
                        )
                    }
                } else if (chosenWord.isNotBlank()) {
                    Text(
                        "LOCKED IN: \"$chosenWord\"",
                        fontFamily = RubikFontFamily,
                        fontWeight = FontWeight.Black,
                        fontSize = 18.sp,
                        color = if (themeColors.isDark) PicoLime else PicoCobalt
                    )
                    Spacer(Modifier.height(6.dp))
                    Text("Waiting for other poets ($pickedCount / $expectedCount)...", fontFamily = NunitoFontFamily, fontWeight = FontWeight.Bold, color = themeColors.primaryText)
                } else {
                    Text(if (swapMode) "TAP ANY CARD TO SWAP (1x)" else "PICK 1 WORD FROM YOUR HAND", fontFamily = RubikFontFamily, fontWeight = FontWeight.Black, fontSize = 14.sp, color = themeColors.primaryText)
                    Spacer(Modifier.height(8.dp))
                    hand.forEachIndexed { idx, word ->
                        val cardBg = if (swapMode) PicoGold else themeColors.panelBg
                        ArcadePanelCard(
                            onClick = {
                                if (swapMode) {
                                    onAction("HG_SWAP_CARD", mapOf("index" to idx))
                                    swapMode = false
                                } else {
                                    onAction("HG_PICK_WORD", mapOf("word" to word))
                                }
                            },
                            containerColor = cardBg,
                            cornerRadius = 16.dp,
                            lipHeight = 4.dp,
                            hapticsEnabled = hapticsEnabled,
                            modifier = Modifier.fillMaxWidth().padding(vertical = 4.dp).heightIn(min = 50.dp)
                        ) {
                            Box(contentAlignment = Alignment.Center, modifier = Modifier.fillMaxWidth().padding(12.dp)) {
                                Text(
                                    if (swapMode) "SWAP \"$word\"" else word,
                                    fontFamily = RubikFontFamily,
                                    fontWeight = FontWeight.Black,
                                    fontSize = 17.sp,
                                    color = picoboomForegroundOn(cardBg, themeColors.isDark)
                                )
                            }
                        }
                    }
                    if (!hasSwapped) {
                        Spacer(Modifier.height(8.dp))
                        ChunkyPillButton(
                            text = if (swapMode) "CANCEL SWAP" else "SWAP CARD (1x)",
                            onClick = { swapMode = !swapMode },
                            containerColor = PicoViolet,
                            lipColor = JetInk,
                            contentColor = PureWhite,
                            stickerIcon = StickerIconKind.REFRESH_SPIN,
                            height = 48.dp,
                            fontSize = 14.sp,
                            hapticsEnabled = hapticsEnabled,
                            modifier = Modifier.fillMaxWidth()
                        )
                    }
                }
            }

            "REVEAL_AND_DELIVER" -> {
                Text(if (isMaster) "TAP THE BEST HUGOT (+1 PT):" else "LISTEN TO EACH HUGOT LINE!", fontFamily = RubikFontFamily, fontWeight = FontWeight.Black, fontSize = 14.sp, color = themeColors.primaryText)
                Spacer(Modifier.height(8.dp))
                pickedWords.forEach { item ->
                    val pid = item.str("id")
                    val pName = item.str("name")
                    val word = item.str("word")
                    ArcadePanelCard(
                        onClick = if (isMaster || snapshot.isHost) { { onAction("HG_AWARD_WINNER", mapOf("winnerId" to pid)) } } else null,
                        containerColor = PicoTeal,
                        cornerRadius = 16.dp,
                        lipHeight = 4.dp,
                        hapticsEnabled = hapticsEnabled,
                        modifier = Modifier.fillMaxWidth().padding(vertical = 4.dp)
                    ) {
                        Row(modifier = Modifier.fillMaxWidth().padding(horizontal = 16.dp, vertical = 14.dp), horizontalArrangement = Arrangement.SpaceBetween, verticalAlignment = Alignment.CenterVertically) {
                            Text(pName, fontFamily = RubikFontFamily, fontWeight = FontWeight.Black, color = JetInk)
                            Surface(shape = RoundedCornerShape(50), color = PicoGold, border = BorderStroke(2.dp, themeColors.borderInk)) {
                                Text("\"$word\"", fontFamily = RubikFontFamily, fontWeight = FontWeight.Black, color = JetInk, modifier = Modifier.padding(horizontal = 10.dp, vertical = 4.dp))
                            }
                        }
                    }
                }
            }

            "ROUND_WINNER" -> {
                DoubleOutlinedStickerText(text = "+1 TO ${lastRoundWinnerName.uppercase()}!", fontSize = 26.sp, fillColor = PicoGold)
                Spacer(Modifier.height(10.dp))
                scores.forEachIndexed { idx, sItem ->
                    val rowBg = if (idx == 0) PicoGold else themeColors.panelBg
                    val rowFg = picoboomForegroundOn(rowBg, themeColors.isDark)
                    ArcadePanelCard(
                        containerColor = rowBg,
                        cornerRadius = 14.dp,
                        lipHeight = 4.dp,
                        modifier = Modifier.fillMaxWidth().padding(vertical = 3.dp)
                    ) {
                        Row(modifier = Modifier.fillMaxWidth().padding(horizontal = 14.dp, vertical = 10.dp), horizontalArrangement = Arrangement.SpaceBetween) {
                            Text(sItem.str("name"), fontFamily = RubikFontFamily, fontWeight = FontWeight.Black, color = rowFg)
                            Text("${sItem.longVal("score")} / $targetScore", fontFamily = RubikFontFamily, fontWeight = FontWeight.Black, color = rowFg)
                        }
                    }
                }
                if (snapshot.isHost || isMaster) {
                    Spacer(Modifier.height(16.dp))
                    ChunkyPillButton(
                        text = "NEXT ROUND",
                        onClick = { onAction("HG_NEXT_ROUND", emptyMap()) },
                        containerColor = PicoLime,
                        lipColor = JetInk,
                        contentColor = JetInk,
                        stickerIcon = StickerIconKind.PLAY_TRIANGLE,
                        height = 58.dp,
                        fontSize = 17.sp,
                        hapticsEnabled = hapticsEnabled,
                        modifier = Modifier.fillMaxWidth()
                    )
                }
            }

            "GAME_OVER" -> {
                DoubleOutlinedStickerText(text = "${overallWinnerName.uppercase()} WINS!", fontSize = 30.sp, fillColor = PicoGold)
                Spacer(Modifier.height(12.dp))
                scores.forEachIndexed { idx, sItem ->
                    val rowBg = if (idx == 0) PicoGold else themeColors.panelBg
                    val rowFg = picoboomForegroundOn(rowBg, themeColors.isDark)
                    ArcadePanelCard(
                        containerColor = rowBg,
                        cornerRadius = 14.dp,
                        lipHeight = 4.dp,
                        modifier = Modifier.fillMaxWidth().padding(vertical = 3.dp)
                    ) {
                        Row(modifier = Modifier.fillMaxWidth().padding(horizontal = 14.dp, vertical = 10.dp), horizontalArrangement = Arrangement.SpaceBetween) {
                            Text(sItem.str("name"), fontFamily = RubikFontFamily, fontWeight = FontWeight.Black, color = rowFg)
                            Text("${sItem.longVal("score")} pts", fontFamily = RubikFontFamily, fontWeight = FontWeight.Black, color = rowFg)
                        }
                    }
                }
            }
        }
    }
}

// =========================================================================
// 14. COMEDY GOD (MULTI-PHONE)
// =========================================================================

@OptIn(ExperimentalLayoutApi::class)
@Composable
fun MultiPhoneComedyGodView(
    snapshot: UnifiedMultiplayerSnapshot,
    hapticsEnabled: Boolean,
    onAction: (String, Map<String, Any?>) -> Unit
) {
    val pub = snapshot.publicData
    val priv = snapshot.privateData
    val phase = pub.str("phase", "SUBMIT_PROMPTS")
    val roundNumber = pub.longVal("roundNumber", 1)
    val roundsCount = pub.longVal("roundsCount", 5)
    val currentPrompt = pub.str("currentPrompt", "")
    val readerName = pub.str("readerName", "Reader")
    val secondsRemaining = pub.longVal("secondsRemaining", 60)
    val submittedPromptCount = pub.longVal("submittedPromptCount", 0)
    val answeredCount = pub.longVal("answeredCount", 0)
    val votedCount = pub.longVal("votedCount", 0)
    val totalPlayers = pub.longVal("totalPlayers", 2)
    val entries = pub.mapList("entries")
    val scores = pub.mapList("scores")
    val winnerName = pub.str("winnerName", "")
    val starterInspiration = pub.strList("starterInspiration")

    val hasSubmittedPrompts = priv.bool("hasSubmittedPrompts", false)
    val hasAnswered = priv.bool("hasAnswered", false)
    val hasVoted = priv.bool("hasVoted", false)
    val assignedAnswerText = priv.str("assignedAnswerText", "")

    val themeColors = PicoboomTheme.colors
    val audio = LocalPartyAudio.current
    var promptInput1 by remember { mutableStateOf("") }
    var promptInput2 by remember { mutableStateOf("") }
    var answerInput by remember(roundNumber) { mutableStateOf("") }
    var lastCgPhase by remember { mutableStateOf(phase) }
    LaunchedEffect(phase) {
        if (phase != lastCgPhase) {
            lastCgPhase = phase
            when (phase) {
                "READ_SWAPPED", "SECRET_VOTE" -> audio.playSfx(SfxKind.CARD_FLIP)
                "ROUND_RESULTS" -> audio.playSfx(SfxKind.TWIST_REVEAL)
                "GAME_OVER" -> audio.playSfx(SfxKind.WIN_FANFARE)
            }
        }
    }
    LaunchedEffect(phase, secondsRemaining) {
        if (phase == "WRITE_ANSWERS" && secondsRemaining in 1L..15L) {
            audio.playSfx(if (secondsRemaining <= 5L) SfxKind.TIMER_URGENT else SfxKind.TIMER_TICK)
        }
    }

    Column(
        modifier = Modifier.fillMaxSize().verticalScroll(rememberScrollState()),
        horizontalAlignment = Alignment.CenterHorizontally,
        verticalArrangement = Arrangement.Center
    ) {
        DeepGameMascot(
            kind = MascotKind.JESTER_CROWN,
            mood = when {
                phase == "ROUND_RESULTS" || phase == "GAME_OVER" -> MascotMood.CELEBRATING
                phase == "WRITE_ANSWERS" && secondsRemaining <= 15L -> MascotMood.ALERT
                else -> MascotMood.WARM
            },
            tensionLevel = if (phase == "WRITE_ANSWERS" && secondsRemaining in 0L..20L) ((20L - secondsRemaining) / 20f) else 0f,
            size = 72.dp,
            animate = true
        )
        Spacer(Modifier.height(10.dp))

        when (phase) {
            "SUBMIT_PROMPTS" -> {
                DoubleOutlinedStickerText(text = "WRITE 1-2 PROMPTS", fontSize = 24.sp, fillColor = PicoGold)
                Spacer(Modifier.height(6.dp))
                Text("Prompts ready: $submittedPromptCount / $totalPlayers players", fontFamily = NunitoFontFamily, fontWeight = FontWeight.Bold, color = themeColors.primaryText)
                Spacer(Modifier.height(10.dp))

                if (!hasSubmittedPrompts) {
                    OutlinedTextField(
                        value = promptInput1,
                        onValueChange = { promptInput1 = it.take(120) },
                        label = { Text("Prompt #1 (blank ___ optional)") },
                        colors = mpFieldColors(),
                        modifier = Modifier.fillMaxWidth()
                    )
                    Spacer(Modifier.height(8.dp))
                    OutlinedTextField(
                        value = promptInput2,
                        onValueChange = { promptInput2 = it.take(120) },
                        label = { Text("Prompt #2 (optional)") },
                        colors = mpFieldColors(),
                        modifier = Modifier.fillMaxWidth()
                    )
                    if (starterInspiration.isNotEmpty()) {
                        Spacer(Modifier.height(10.dp))
                        Text("INSPIRE ME (TAP TO USE):", fontFamily = RubikFontFamily, fontWeight = FontWeight.Black, fontSize = 11.sp, color = themeColors.primaryText)
                        Spacer(Modifier.height(4.dp))
                        FlowRow(horizontalArrangement = Arrangement.spacedBy(6.dp), verticalArrangement = Arrangement.spacedBy(6.dp)) {
                            starterInspiration.take(4).forEach { idea ->
                                Surface(
                                    onClick = {
                                        if (promptInput1.isBlank()) promptInput1 = idea else promptInput2 = idea
                                    },
                                    shape = RoundedCornerShape(14.dp),
                                    color = PicoGold,
                                    border = BorderStroke(2.dp, themeColors.borderInk)
                                ) {
                                    Text(idea, fontFamily = NunitoFontFamily, fontWeight = FontWeight.Bold, fontSize = 11.sp, color = JetInk, modifier = Modifier.padding(horizontal = 10.dp, vertical = 6.dp))
                                }
                            }
                        }
                    }
                    Spacer(Modifier.height(14.dp))
                    ChunkyPillButton(
                        text = "SUBMIT MY PROMPTS",
                        onClick = { onAction("CG_SUBMIT_PROMPTS", mapOf("p1" to promptInput1, "p2" to promptInput2)) },
                        containerColor = PicoGold,
                        lipColor = JetInk,
                        contentColor = JetInk,
                        height = 56.dp,
                        fontSize = 16.sp,
                        hapticsEnabled = hapticsEnabled,
                        modifier = Modifier.fillMaxWidth()
                    )
                } else {
                    Text("Prompts submitted! Waiting for Host...", fontFamily = RubikFontFamily, fontWeight = FontWeight.Black, color = if (themeColors.isDark) PicoLime else PicoCobalt)
                }

                if (snapshot.isHost) {
                    Spacer(Modifier.height(12.dp))
                    ChunkyPillButton(
                        text = "START MATCH ($submittedPromptCount READY)",
                        onClick = { onAction("CG_START_MATCH", emptyMap()) },
                        containerColor = PicoLime,
                        lipColor = JetInk,
                        contentColor = JetInk,
                        stickerIcon = StickerIconKind.PLAY_TRIANGLE,
                        height = 58.dp,
                        fontSize = 17.sp,
                        hapticsEnabled = hapticsEnabled,
                        modifier = Modifier.fillMaxWidth()
                    )
                }
            }

            "WRITE_ANSWERS" -> {
                ModeRefereeBadge(mode = MainGameMode.COMEDY_GOD)
                Spacer(Modifier.height(6.dp))
                Surface(shape = RoundedCornerShape(50), color = PicoGold, border = BorderStroke(2.5.dp, themeColors.borderInk)) {
                    Text("ROUND $roundNumber / $roundsCount • ${secondsRemaining}s", fontFamily = RubikFontFamily, fontWeight = FontWeight.Black, fontSize = 14.sp, color = JetInk, modifier = Modifier.padding(horizontal = 14.dp, vertical = 6.dp))
                }
                Spacer(Modifier.height(8.dp))
                ArcadePanelCard(containerColor = themeColors.panelBg, cornerRadius = 22.dp, lipHeight = 5.dp, modifier = Modifier.fillMaxWidth()) {
                    Text(currentPrompt, fontFamily = RubikFontFamily, fontWeight = FontWeight.Black, fontSize = 20.sp, color = themeColors.primaryText, textAlign = TextAlign.Center, modifier = Modifier.fillMaxWidth().padding(18.dp))
                }
                Spacer(Modifier.height(12.dp))
                if (!hasAnswered) {
                    val punchlineVerdict = remember(answerInput, currentPrompt) {
                        if (answerInput.isBlank()) null
                        else WordClueReferee.validateClue(answerInput, currentPrompt)
                    }
                    OutlinedTextField(
                        value = answerInput,
                        onValueChange = { answerInput = it.take(100) },
                        label = { Text("Your hilarious punchline") },
                        colors = mpFieldColors(),
                        modifier = Modifier.fillMaxWidth()
                    )
                    if (punchlineVerdict != null && !punchlineVerdict.allowed) {
                        Spacer(Modifier.height(6.dp))
                        ClueRefereeAlertBanner(verdict = punchlineVerdict)
                    }
                    Spacer(Modifier.height(12.dp))
                    ChunkyPillButton(
                        text = "LOCK ANSWER",
                        onClick = { onAction("CG_SUBMIT_ANSWER", mapOf("answer" to answerInput)) },
                        enabled = answerInput.isNotBlank(),
                        containerColor = PicoLime,
                        lipColor = JetInk,
                        contentColor = JetInk,
                        height = 56.dp,
                        fontSize = 17.sp,
                        hapticsEnabled = hapticsEnabled,
                        modifier = Modifier.fillMaxWidth()
                    )
                } else {
                    Text(
                        "Answer locked! Waiting for friends ($answeredCount / $totalPlayers)...",
                        fontFamily = NunitoFontFamily,
                        fontWeight = FontWeight.Bold,
                        color = if (themeColors.isDark) PicoLime else PicoCobalt
                    )
                }
            }

            "READ_SWAPPED" -> {
                Text("READ ALOUD (NOT YOUR OWN!)", fontFamily = RubikFontFamily, fontWeight = FontWeight.Black, fontSize = 13.sp, color = themeColors.primaryText)
                Spacer(Modifier.height(6.dp))
                Text("Host / Reader cues: $readerName", fontFamily = NunitoFontFamily, fontWeight = FontWeight.Bold, color = themeColors.secondaryText, fontSize = 13.sp)
                Spacer(Modifier.height(10.dp))
                ArcadePanelCard(containerColor = themeColors.panelBg, cornerRadius = 22.dp, lipHeight = 5.dp, modifier = Modifier.fillMaxWidth()) {
                    Column(horizontalAlignment = Alignment.CenterHorizontally, modifier = Modifier.fillMaxWidth().padding(20.dp)) {
                        Text(currentPrompt, fontFamily = NunitoFontFamily, fontWeight = FontWeight.Bold, fontSize = 13.sp, color = themeColors.secondaryText, textAlign = TextAlign.Center)
                        Spacer(Modifier.height(8.dp))
                        Text("\"${assignedAnswerText.ifBlank { "(stumped!)" }}\"", fontFamily = RubikFontFamily, fontWeight = FontWeight.Black, fontSize = 22.sp, color = themeColors.primaryText, textAlign = TextAlign.Center)
                    }
                }
                if (snapshot.isHost) {
                    Spacer(Modifier.height(16.dp))
                    ChunkyPillButton(
                        text = "OPEN SECRET VOTE",
                        onClick = { onAction("CG_PROCEED_TO_VOTE", emptyMap()) },
                        containerColor = PicoGold,
                        lipColor = JetInk,
                        contentColor = JetInk,
                        height = 58.dp,
                        fontSize = 17.sp,
                        hapticsEnabled = hapticsEnabled,
                        modifier = Modifier.fillMaxWidth()
                    )
                }
            }

            "SECRET_VOTE" -> {
                Text("VOTE FOR FUNNIEST ($votedCount / $totalPlayers)", fontFamily = RubikFontFamily, fontWeight = FontWeight.Black, fontSize = 14.sp, color = themeColors.primaryText)
                Spacer(Modifier.height(8.dp))
                entries.forEach { e ->
                    val authorId = e.str("authorId")
                    val text = e.str("answerText")
                    val isSelf = authorId == snapshot.myPlayerId
                    val cardBg = if (isSelf) PicoMagenta else themeColors.panelBg
                    val cardFg = picoboomForegroundOn(cardBg, themeColors.isDark)
                    ArcadePanelCard(
                        onClick = if (!hasVoted && !isSelf) { { onAction("CG_CAST_VOTE", mapOf("authorId" to authorId)) } } else null,
                        containerColor = cardBg,
                        cornerRadius = 16.dp,
                        lipHeight = 4.dp,
                        hapticsEnabled = hapticsEnabled,
                        modifier = Modifier.fillMaxWidth().padding(vertical = 4.dp)
                    ) {
                        Row(modifier = Modifier.fillMaxWidth().padding(14.dp), horizontalArrangement = Arrangement.SpaceBetween, verticalAlignment = Alignment.CenterVertically) {
                            Text(text, fontFamily = RubikFontFamily, fontWeight = FontWeight.Black, color = cardFg, modifier = Modifier.weight(1f))
                            if (isSelf) {
                                Text("Your Answer", fontFamily = NunitoFontFamily, fontWeight = FontWeight.Bold, fontSize = 12.sp, color = cardFg.copy(alpha = 0.85f))
                            }
                        }
                    }
                }
                if (snapshot.isHost) {
                    Spacer(Modifier.height(10.dp))
                    ChunkyPillButton(
                        text = "REVEAL VOTES NOW",
                        onClick = { onAction("CG_FORCE_RESOLVE_VOTES", emptyMap()) },
                        containerColor = PicoGold,
                        lipColor = JetInk,
                        contentColor = JetInk,
                        height = 52.dp,
                        fontSize = 15.sp,
                        hapticsEnabled = hapticsEnabled,
                        modifier = Modifier.fillMaxWidth()
                    )
                }
            }

            "ROUND_RESULTS" -> {
                DoubleOutlinedStickerText(text = "ROUND $roundNumber CREDITS", fontSize = 24.sp, fillColor = PicoGold)
                Spacer(Modifier.height(8.dp))
                entries.forEach { e ->
                    val isTop = e.bool("isTop")
                    val rowBg = if (isTop) PicoGold else themeColors.panelBg
                    val rowFg = picoboomForegroundOn(rowBg, themeColors.isDark)
                    ArcadePanelCard(
                        containerColor = rowBg,
                        cornerRadius = 16.dp,
                        lipHeight = 4.dp,
                        modifier = Modifier.fillMaxWidth().padding(vertical = 3.dp)
                    ) {
                        Column(modifier = Modifier.fillMaxWidth().padding(12.dp)) {
                            Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween) {
                                Text(e.str("authorName"), fontFamily = RubikFontFamily, fontWeight = FontWeight.Black, color = rowFg)
                                Text("${e.longVal("votes")} votes", fontFamily = RubikFontFamily, fontWeight = FontWeight.Black, color = rowFg)
                            }
                            Text(e.str("answerText"), fontFamily = NunitoFontFamily, fontWeight = FontWeight.Bold, color = rowFg)
                        }
                    }
                }
                if (snapshot.isHost) {
                    Spacer(Modifier.height(14.dp))
                    ChunkyPillButton(
                        text = if (roundNumber >= roundsCount) "FINAL STANDINGS" else "NEXT ROUND",
                        onClick = { onAction("CG_NEXT_ROUND", emptyMap()) },
                        containerColor = PicoLime,
                        lipColor = JetInk,
                        contentColor = JetInk,
                        stickerIcon = StickerIconKind.PLAY_TRIANGLE,
                        height = 56.dp,
                        fontSize = 17.sp,
                        hapticsEnabled = hapticsEnabled,
                        modifier = Modifier.fillMaxWidth()
                    )
                }
            }

            "GAME_OVER" -> {
                DoubleOutlinedStickerText(text = "${winnerName.uppercase()} IS COMEDY GOD!", fontSize = 25.sp, fillColor = PicoGold)
                Spacer(Modifier.height(12.dp))
                scores.forEachIndexed { idx, sItem ->
                    val rowBg = if (idx == 0) PicoGold else themeColors.panelBg
                    val rowFg = picoboomForegroundOn(rowBg, themeColors.isDark)
                    ArcadePanelCard(
                        containerColor = rowBg,
                        cornerRadius = 14.dp,
                        lipHeight = 4.dp,
                        modifier = Modifier.fillMaxWidth().padding(vertical = 3.dp)
                    ) {
                        Row(modifier = Modifier.fillMaxWidth().padding(horizontal = 14.dp, vertical = 10.dp), horizontalArrangement = Arrangement.SpaceBetween) {
                            Text(sItem.str("name"), fontFamily = RubikFontFamily, fontWeight = FontWeight.Black, color = rowFg)
                            Text("${sItem.longVal("score")} pts", fontFamily = RubikFontFamily, fontWeight = FontWeight.Black, color = rowFg)
                        }
                    }
                }
            }
        }
    }
}

// =========================================================================
// 15. MOST LIKELY TO (MULTI-PHONE)
// =========================================================================

@Composable
fun MultiPhoneMostLikelyView(
    snapshot: UnifiedMultiplayerSnapshot,
    hapticsEnabled: Boolean,
    onAction: (String, Map<String, Any?>) -> Unit
) {
    val pub = snapshot.publicData
    val priv = snapshot.privateData
    val phase = pub.str("phase", "SECRET_VOTE")
    val roundNumber = pub.longVal("roundNumber", 1)
    val roundLimit = pub.longVal("roundLimit", 8)
    val question = pub.str("currentQuestion", "")
    val candidates = pub.mapList("candidates")
    val votedCount = pub.longVal("votedCount", 0)
    val totalVoters = pub.longVal("totalVoters", 1)
    val topVoteCount = pub.longVal("topVoteCount", 0)
    val isTie = pub.bool("isTie", false)
    val topNames = pub.strList("topNames")
    val consequencesEnabled = pub.bool("consequencesEnabled", true)
    val activeConsequence = pub.str("activeConsequenceText", "")
    val spotlights = pub.mapList("spotlights")

    val hasVoted = priv.bool("hasVoted", false)
    val themeColors = PicoboomTheme.colors
    val audio = LocalPartyAudio.current
    var lastMlPhase by remember { mutableStateOf(phase) }
    LaunchedEffect(phase) {
        if (phase != lastMlPhase) {
            lastMlPhase = phase
            when (phase) {
                "TALLY_REVEAL" -> audio.playSfx(SfxKind.TWIST_REVEAL)
                "CONSEQUENCE_CARD" -> audio.playSfx(SfxKind.BUZZER_BOOM)
                "GAME_OVER" -> audio.playSfx(SfxKind.WIN_FANFARE)
                "SECRET_VOTE" -> audio.playSfx(SfxKind.CARD_FLIP)
            }
        }
    }

    Column(
        modifier = Modifier.fillMaxSize().verticalScroll(rememberScrollState()),
        horizontalAlignment = Alignment.CenterHorizontally,
        verticalArrangement = Arrangement.Center
    ) {
        DeepGameMascot(
            kind = MascotKind.SPOTLIGHT_BUD,
            mood = if (phase == "TALLY_REVEAL" || phase == "GAME_OVER") MascotMood.CELEBRATING else MascotMood.WARM,
            size = 72.dp,
            animate = true
        )
        Spacer(Modifier.height(8.dp))
        Surface(shape = RoundedCornerShape(50), color = PicoGold, border = BorderStroke(2.5.dp, themeColors.borderInk)) {
            Text("ROUND $roundNumber / $roundLimit", fontFamily = RubikFontFamily, fontWeight = FontWeight.Black, fontSize = 12.sp, color = JetInk, modifier = Modifier.padding(horizontal = 12.dp, vertical = 5.dp))
        }
        Spacer(Modifier.height(8.dp))

        ArcadePanelCard(containerColor = themeColors.panelBg, cornerRadius = 22.dp, lipHeight = 5.dp, modifier = Modifier.fillMaxWidth()) {
            Text(question, fontFamily = RubikFontFamily, fontWeight = FontWeight.Black, fontSize = 20.sp, color = themeColors.primaryText, textAlign = TextAlign.Center, modifier = Modifier.fillMaxWidth().padding(18.dp))
        }
        Spacer(Modifier.height(14.dp))

        when (phase) {
            "SHIELD_PASS", "SECRET_VOTE" -> {
                Text("TAP WHO FITS BEST ($votedCount / $totalVoters VOTED)", fontFamily = RubikFontFamily, fontWeight = FontWeight.Black, fontSize = 13.sp, color = themeColors.primaryText)
                Spacer(Modifier.height(8.dp))
                candidates.forEach { c ->
                    val cid = c.str("id")
                    val cname = c.str("name")
                    ArcadePanelCard(
                        onClick = if (!hasVoted) { { onAction("ML_CAST_VOTE", mapOf("targetId" to cid)) } } else null,
                        containerColor = PicoTeal,
                        cornerRadius = 16.dp,
                        lipHeight = 4.dp,
                        hapticsEnabled = hapticsEnabled,
                        modifier = Modifier.fillMaxWidth().padding(vertical = 4.dp).heightIn(min = 50.dp)
                    ) {
                        Box(contentAlignment = Alignment.CenterStart, modifier = Modifier.fillMaxWidth().padding(horizontal = 16.dp, vertical = 12.dp)) {
                            Text(cname, fontFamily = RubikFontFamily, fontWeight = FontWeight.Black, color = JetInk)
                        }
                    }
                }
                if (hasVoted) {
                    Spacer(Modifier.height(8.dp))
                    Text("Vote locked! Waiting for group...", fontFamily = NunitoFontFamily, fontWeight = FontWeight.Bold, color = if (themeColors.isDark) PicoLime else PicoCobalt)
                }
                if (snapshot.isHost) {
                    Spacer(Modifier.height(10.dp))
                    ChunkyPillButton(
                        text = "REVEAL TALLY NOW",
                        onClick = { onAction("ML_FORCE_TALLY", emptyMap()) },
                        containerColor = PicoGold,
                        lipColor = JetInk,
                        contentColor = JetInk,
                        height = 52.dp,
                        fontSize = 15.sp,
                        hapticsEnabled = hapticsEnabled,
                        modifier = Modifier.fillMaxWidth()
                    )
                }
            }

            "TALLY_REVEAL" -> {
                val headline = if (isTie) "TIE! ($topVoteCount/$totalVoters EACH)" else "$topVoteCount OUT OF $totalVoters VOTES WENT TO ${topNames.firstOrNull()?.uppercase().orEmpty()}!"
                DoubleOutlinedStickerText(text = headline, fontSize = 21.sp, fillColor = PicoGold)
                Spacer(Modifier.height(10.dp))
                candidates.forEach { c ->
                    ArcadePanelCard(
                        containerColor = themeColors.panelBg,
                        cornerRadius = 14.dp,
                        lipHeight = 4.dp,
                        modifier = Modifier.fillMaxWidth().padding(vertical = 3.dp)
                    ) {
                        Row(modifier = Modifier.fillMaxWidth().padding(horizontal = 14.dp, vertical = 10.dp), horizontalArrangement = Arrangement.SpaceBetween) {
                            Text(c.str("name"), fontFamily = RubikFontFamily, fontWeight = FontWeight.Black, color = themeColors.primaryText)
                            Text("${c.longVal("votes")} votes", fontFamily = RubikFontFamily, fontWeight = FontWeight.Black, color = themeColors.primaryText)
                        }
                    }
                }
                if (snapshot.isHost) {
                    Spacer(Modifier.height(14.dp))
                    if (isTie) {
                        ChunkyPillButton(
                            text = "QUICK RUNOFF",
                            onClick = { onAction("ML_RUNOFF", emptyMap()) },
                            containerColor = PicoMagenta,
                            lipColor = JetInk,
                            contentColor = PureWhite,
                            stickerIcon = StickerIconKind.REFRESH_SPIN,
                            height = 54.dp,
                            fontSize = 16.sp,
                            hapticsEnabled = hapticsEnabled,
                            modifier = Modifier.fillMaxWidth()
                        )
                        Spacer(Modifier.height(8.dp))
                    }
                    if (consequencesEnabled) {
                        ChunkyPillButton(
                            text = "SPOTLIGHT MINI-DARE",
                            onClick = { onAction("ML_SHOW_CONSEQUENCE", emptyMap()) },
                            containerColor = PicoGold,
                            lipColor = JetInk,
                            contentColor = JetInk,
                            stickerIcon = StickerIconKind.STAR_FAVORITE,
                            height = 54.dp,
                            fontSize = 16.sp,
                            hapticsEnabled = hapticsEnabled,
                            modifier = Modifier.fillMaxWidth()
                        )
                        Spacer(Modifier.height(8.dp))
                    }
                    ChunkyPillButton(
                        text = if (roundNumber >= roundLimit) "FINAL AWARDS" else "NEXT QUESTION",
                        onClick = { onAction("ML_NEXT_ROUND", emptyMap()) },
                        containerColor = PicoLime,
                        lipColor = JetInk,
                        contentColor = JetInk,
                        stickerIcon = StickerIconKind.PLAY_TRIANGLE,
                        height = 56.dp,
                        fontSize = 17.sp,
                        hapticsEnabled = hapticsEnabled,
                        modifier = Modifier.fillMaxWidth()
                    )
                }
            }

            "CONSEQUENCE_CARD" -> {
                ArcadePanelCard(containerColor = PicoMagenta, cornerRadius = 20.dp, lipHeight = 5.dp, modifier = Modifier.fillMaxWidth()) {
                    Text(activeConsequence, fontFamily = RubikFontFamily, fontWeight = FontWeight.Black, fontSize = 19.sp, color = PureWhite, textAlign = TextAlign.Center, modifier = Modifier.fillMaxWidth().padding(18.dp))
                }
                if (snapshot.isHost) {
                    Spacer(Modifier.height(14.dp))
                    ChunkyPillButton(
                        text = "NEXT QUESTION",
                        onClick = { onAction("ML_NEXT_ROUND", emptyMap()) },
                        containerColor = PicoLime,
                        lipColor = JetInk,
                        contentColor = JetInk,
                        height = 56.dp,
                        fontSize = 17.sp,
                        hapticsEnabled = hapticsEnabled,
                        modifier = Modifier.fillMaxWidth()
                    )
                }
            }

            "GAME_OVER" -> {
                DoubleOutlinedStickerText(text = "SPOTLIGHT AWARDS", fontSize = 26.sp, fillColor = PicoGold)
                Spacer(Modifier.height(10.dp))
                spotlights.forEachIndexed { idx, sItem ->
                    val rowBg = if (idx == 0) PicoGold else themeColors.panelBg
                    val rowFg = picoboomForegroundOn(rowBg, themeColors.isDark)
                    ArcadePanelCard(
                        containerColor = rowBg,
                        cornerRadius = 14.dp,
                        lipHeight = 4.dp,
                        modifier = Modifier.fillMaxWidth().padding(vertical = 3.dp)
                    ) {
                        Row(modifier = Modifier.fillMaxWidth().padding(horizontal = 14.dp, vertical = 10.dp), horizontalArrangement = Arrangement.SpaceBetween) {
                            Text(sItem.str("name"), fontFamily = RubikFontFamily, fontWeight = FontWeight.Black, color = rowFg)
                            Text("${sItem.longVal("count")} Spotlights", fontFamily = RubikFontFamily, fontWeight = FontWeight.Black, color = rowFg)
                        }
                    }
                }
            }
        }
    }
}
