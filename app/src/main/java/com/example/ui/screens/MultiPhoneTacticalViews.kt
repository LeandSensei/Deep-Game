package com.example.ui.screens

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.aspectRatio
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
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.audio.LocalPartyAudio
import com.example.audio.SfxKind
import com.example.multiplayer.UnifiedMultiplayerSnapshot
import com.example.referee.ClueRefereeAlertBanner
import com.example.referee.ClueVerdict
import com.example.referee.ModeRefereeBadge
import com.example.referee.WordClueReferee
import com.example.viewmodel.MainGameMode
import com.example.ui.components.ArcadePanelCard
import com.example.ui.components.ChunkyPillButton
import com.example.ui.components.DeepGameMascot
import com.example.ui.components.DoubleOutlinedStickerText
import com.example.ui.components.MascotKind
import com.example.ui.components.MascotMood
import com.example.ui.components.PicoboomActionModal
import com.example.ui.components.PicoboomSelectionRow
import com.example.ui.components.StickerIconKind
import com.example.ui.components.arcadeFieldColors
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

// =========================================================================
// 16. CODENAMES (MULTI-PHONE — 5x5 GRID + LOCKOUT HAZARD)
// =========================================================================

@Composable
fun MultiPhoneCodenamesView(
    snapshot: UnifiedMultiplayerSnapshot,
    hapticsEnabled: Boolean,
    onAction: (String, Map<String, Any?>) -> Unit
) {
    val pub = snapshot.publicData
    val priv = snapshot.privateData
    val phase = pub.str("phase", "TEAM_SETUP")
    val activeTeam = pub.str("activeTeam", "RED")
    val redRemaining = pub.longVal("redRemaining", 9)
    val blueRemaining = pub.longVal("blueRemaining", 8)
    val clueWord = pub.str("currentClueWord", "")
    val clueNum = pub.longVal("currentClueNumber", 1)
    val guessesLeft = pub.longVal("guessesRemaining", 0)
    val winnerTeam = pub.str("winnerTeam", "")
    val endedByLockout = pub.bool("endedByLockout", false)
    val statusLog = pub.str("statusLog", "")
    val redSpyId = pub.str("redSpymasterId", "")
    val blueSpyId = pub.str("blueSpymasterId", "")
    val players = pub.mapList("players")
    val tiles = pub.mapList("tiles")

    val myTeam = priv.str("myTeam", "RED")
    val isSpymaster = priv.bool("isSpymaster", false)
    val secretKeyTypes = priv.strList("secretKeyTypes")

    var clueInput by remember(phase, activeTeam) { mutableStateOf("") }
    var clueCount by remember(phase, activeTeam) { mutableIntStateOf(2) }
    val themeColors = PicoboomTheme.colors
    val audio = LocalPartyAudio.current
    val revealedCount = tiles.count { it.bool("revealed") }
    var lastCnPhase by remember { mutableStateOf(phase) }
    var lastRevealed by remember { mutableIntStateOf(revealedCount) }
    LaunchedEffect(phase) {
        if (phase != lastCnPhase) {
            lastCnPhase = phase
            when (phase) {
                "OPERATIVE_GUESS" -> audio.playSfx(SfxKind.CARD_FLIP)
                "GAME_OVER" -> audio.playSfx(if (endedByLockout) SfxKind.BUZZER_BOOM else SfxKind.WIN_FANFARE)
            }
        }
    }
    LaunchedEffect(revealedCount) {
        if (revealedCount > lastRevealed && phase != "GAME_OVER") {
            audio.playSfx(SfxKind.CARD_FLIP)
        }
        lastRevealed = revealedCount
    }

    Column(
        modifier = Modifier.fillMaxSize().verticalScroll(rememberScrollState()),
        horizontalAlignment = Alignment.CenterHorizontally
    ) {
        if (phase == "TEAM_SETUP") {
            DeepGameMascot(kind = MascotKind.AGENT_SHADES, mood = MascotMood.WARM, size = 68.dp, animate = true)
            Spacer(Modifier.height(8.dp))
            DoubleOutlinedStickerText(text = "PICK TEAMS & SPYMASTERS", fontSize = 22.sp, fillColor = PicoGold)
            Spacer(Modifier.height(10.dp))

            Row(horizontalArrangement = Arrangement.spacedBy(8.dp), modifier = Modifier.fillMaxWidth()) {
                RoleJoinButton("★ RED SPY", PicoMagenta, PureWhite, Modifier.weight(1f)) {
                    onAction("CN_ASSIGN_ROLE", mapOf("team" to "RED", "asSpymaster" to true))
                }
                RoleJoinButton("RED AGENT", PicoTangerine, PureWhite, Modifier.weight(1f)) {
                    onAction("CN_ASSIGN_ROLE", mapOf("team" to "RED", "asSpymaster" to false))
                }
            }
            Spacer(Modifier.height(6.dp))
            Row(horizontalArrangement = Arrangement.spacedBy(8.dp), modifier = Modifier.fillMaxWidth()) {
                RoleJoinButton("◆ BLUE SPY", PicoCobalt, PureWhite, Modifier.weight(1f)) {
                    onAction("CN_ASSIGN_ROLE", mapOf("team" to "BLUE", "asSpymaster" to true))
                }
                RoleJoinButton("BLUE AGENT", PicoTeal, JetInk, Modifier.weight(1f)) {
                    onAction("CN_ASSIGN_ROLE", mapOf("team" to "BLUE", "asSpymaster" to false))
                }
            }
            Spacer(Modifier.height(12.dp))
            players.forEach { p ->
                val t = p.str("team")
                val spy = p.bool("isSpymaster")
                ArcadePanelCard(
                    containerColor = themeColors.panelBg,
                    cornerRadius = 14.dp,
                    lipHeight = 4.dp,
                    modifier = Modifier.fillMaxWidth().padding(vertical = 3.dp)
                ) {
                    Row(modifier = Modifier.fillMaxWidth().padding(horizontal = 14.dp, vertical = 10.dp), horizontalArrangement = Arrangement.SpaceBetween) {
                        Text(p.str("name"), fontFamily = RubikFontFamily, fontWeight = FontWeight.Black, color = themeColors.primaryText)
                        Text(
                            text = "${if (t == "BLUE") "◆ BLUE" else "★ RED"} • ${if (spy) "SPYMASTER" else "OPERATIVE"}",
                            fontFamily = RubikFontFamily,
                            fontWeight = FontWeight.Black,
                            fontSize = 13.sp,
                            color = if (t == "BLUE") (if (themeColors.isDark) PicoTeal else PicoCobalt) else (if (themeColors.isDark) PicoGold else PicoMagenta)
                        )
                    }
                }
            }
            Spacer(Modifier.height(14.dp))
            val bothSpiesReady = redSpyId.isNotBlank() && blueSpyId.isNotBlank()
            if (snapshot.isHost) {
                ChunkyPillButton(
                    text = if (bothSpiesReady) "START 5x5 BOARD" else "NEED RED & BLUE SPYMASTER",
                    onClick = { onAction("CN_START_BOARD", emptyMap()) },
                    enabled = bothSpiesReady,
                    containerColor = PicoLime,
                    lipColor = themeColors.borderInk,
                    contentColor = JetInk,
                    stickerIcon = StickerIconKind.PLAY_TRIANGLE,
                    height = 58.dp,
                    fontSize = 17.sp,
                    hapticsEnabled = hapticsEnabled,
                    modifier = Modifier.fillMaxWidth()
                )
            }
        } else {
            // Live Score + Role Banner + Reactive Agent Mascot (never color-only: ★ RED vs ◆ BLUE)
            Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween, verticalAlignment = Alignment.CenterVertically) {
                Surface(shape = RoundedCornerShape(50), color = PicoMagenta, border = BorderStroke(2.5.dp, themeColors.borderInk)) {
                    Text("★ RED: $redRemaining", fontFamily = RubikFontFamily, fontWeight = FontWeight.Black, fontSize = 13.sp, color = PureWhite, modifier = Modifier.padding(horizontal = 12.dp, vertical = 6.dp))
                }
                DeepGameMascot(
                    kind = MascotKind.AGENT_SHADES,
                    mood = when {
                        phase == "GAME_OVER" && endedByLockout -> MascotMood.SAD
                        phase == "GAME_OVER" -> MascotMood.CELEBRATING
                        phase == "OPERATIVE_GUESS" && guessesLeft <= 1L -> MascotMood.ALERT
                        else -> MascotMood.WARM
                    },
                    size = 46.dp,
                    animate = true
                )
                Surface(shape = RoundedCornerShape(50), color = PicoCobalt, border = BorderStroke(2.5.dp, themeColors.borderInk)) {
                    Text("◆ BLUE: $blueRemaining", fontFamily = RubikFontFamily, fontWeight = FontWeight.Black, fontSize = 13.sp, color = PureWhite, modifier = Modifier.padding(horizontal = 12.dp, vertical = 6.dp))
                }
            }
            Spacer(Modifier.height(4.dp))
            Surface(shape = RoundedCornerShape(50), color = PicoGold, border = BorderStroke(2.dp, themeColors.borderInk)) {
                Text(if (isSpymaster) "SPYMASTER KEY" else "OPERATIVE", fontFamily = RubikFontFamily, fontWeight = FontWeight.Black, fontSize = 11.sp, color = JetInk, modifier = Modifier.padding(horizontal = 10.dp, vertical = 5.dp))
            }
            Spacer(Modifier.height(6.dp))
            if (statusLog.isNotBlank()) {
                Text(statusLog, fontFamily = NunitoFontFamily, fontWeight = FontWeight.Bold, fontSize = 13.sp, color = themeColors.primaryText, textAlign = TextAlign.Center)
                Spacer(Modifier.height(6.dp))
            }

            if (phase == "GAME_OVER") {
                ArcadePanelCard(
                    containerColor = if (endedByLockout) PicoGold else if (winnerTeam == "BLUE") PicoCobalt else PicoMagenta,
                    cornerRadius = 18.dp,
                    lipHeight = 4.dp,
                    modifier = Modifier.fillMaxWidth().padding(bottom = 8.dp)
                ) {
                    Text(
                        text = if (endedByLockout) "🚨 LOCKOUT TRIGGERED! $winnerTeam TEAM WINS!" else "$winnerTeam TEAM WINS!",
                        fontFamily = RubikFontFamily,
                        fontWeight = FontWeight.Black,
                        fontSize = 18.sp,
                        color = if (endedByLockout) JetInk else PureWhite,
                        textAlign = TextAlign.Center,
                        modifier = Modifier.fillMaxWidth().padding(14.dp)
                    )
                }
            }

            // 5x5 Word Grid
            val canTapTile = phase == "OPERATIVE_GUESS" && !isSpymaster && myTeam == activeTeam
            Column(verticalArrangement = Arrangement.spacedBy(5.dp), modifier = Modifier.fillMaxWidth()) {
                for (row in 0 until 5) {
                    Row(horizontalArrangement = Arrangement.spacedBy(5.dp), modifier = Modifier.fillMaxWidth()) {
                        for (col in 0 until 5) {
                            val idx = row * 5 + col
                            val t = tiles.getOrNull(idx)
                            val word = t?.str("word").orEmpty()
                            val revealed = t?.bool("revealed") == true
                            val publicType = t?.str("type", "HIDDEN") ?: "HIDDEN"
                            val displayType = if (revealed || phase == "GAME_OVER") publicType else secretKeyTypes.getOrNull(idx) ?: "HIDDEN"

                            val (bg, fg, tag) = when {
                                revealed && publicType == "RED" -> Triple(PicoMagenta, PureWhite, "★")
                                revealed && publicType == "BLUE" -> Triple(PicoCobalt, PureWhite, "◆")
                                revealed && publicType == "NEUTRAL" -> Triple(JetInk, PureWhite, "—")
                                revealed && publicType == "LOCKOUT" -> Triple(PicoGold, JetInk, "🚨")
                                isSpymaster && displayType == "RED" -> Triple(themeColors.panelBg, themeColors.primaryText, "★ RED")
                                isSpymaster && displayType == "BLUE" -> Triple(themeColors.panelBg, themeColors.primaryText, "◆ BLUE")
                                isSpymaster && displayType == "NEUTRAL" -> Triple(themeColors.panelBg, themeColors.primaryText, "—")
                                isSpymaster && displayType == "LOCKOUT" -> Triple(PicoGold, JetInk, "🚨 LOCK")
                                else -> Triple(themeColors.panelBg, themeColors.primaryText, "")
                            }

                            val borderColor = when {
                                isSpymaster && !revealed && displayType == "RED" -> PicoMagenta
                                isSpymaster && !revealed && displayType == "BLUE" -> PicoCobalt
                                else -> themeColors.borderInk
                            }

                            Surface(
                                onClick = { if (canTapTile && !revealed) onAction("CN_REVEAL_TILE", mapOf("index" to idx)) },
                                enabled = canTapTile && !revealed,
                                shape = RoundedCornerShape(10.dp),
                                color = bg,
                                border = BorderStroke(if (isSpymaster && !revealed && (displayType == "RED" || displayType == "BLUE")) 2.5.dp else 2.dp, borderColor),
                                modifier = Modifier.weight(1f).aspectRatio(1.18f)
                            ) {
                                Column(
                                    horizontalAlignment = Alignment.CenterHorizontally,
                                    verticalArrangement = Arrangement.Center,
                                    modifier = Modifier.padding(3.dp)
                                ) {
                                    Text(
                                        text = word,
                                        fontFamily = RubikFontFamily,
                                        fontWeight = FontWeight.Black,
                                        fontSize = 11.sp,
                                        color = fg,
                                        maxLines = 2,
                                        overflow = TextOverflow.Ellipsis,
                                        textAlign = TextAlign.Center
                                    )
                                    if (tag.isNotBlank()) {
                                        Text(tag, fontFamily = RubikFontFamily, fontWeight = FontWeight.Black, fontSize = 10.sp, color = fg)
                                    }
                                }
                            }
                        }
                    }
                }
            }

            Spacer(Modifier.height(10.dp))

            if (phase == "GIVE_CLUE") {
                val isActiveSpy = isSpymaster && myTeam == activeTeam
                if (isActiveSpy) {
                    val boardWords = remember(tiles) {
                        tiles.filter { it.bool("revealed") != true }.map { it.str("word") }.filter { it.isNotBlank() }
                    }
                    val spymasterVerdict = remember(clueInput, boardWords) {
                        if (clueInput.isBlank()) null
                        else {
                            val hit = WordClueReferee.findForbiddenHit(clueInput, boardWords)
                            if (hit != null) {
                                ClueVerdict(
                                    allowed = false,
                                    reason = "Blocked: clue matches or shares root with board word \"$hit\".",
                                    matchedWith = hit
                                )
                            } else {
                                ClueVerdict(allowed = true)
                            }
                        }
                    }
                    ModeRefereeBadge(mode = MainGameMode.CODENAMES)
                    Spacer(Modifier.height(6.dp))
                    Row(horizontalArrangement = Arrangement.spacedBy(8.dp), verticalAlignment = Alignment.CenterVertically, modifier = Modifier.fillMaxWidth()) {
                        OutlinedTextField(
                            value = clueInput,
                            onValueChange = { clueInput = it.replace(" ", "").take(20) },
                            label = { Text("1-Word Clue") },
                            singleLine = true,
                            isError = spymasterVerdict?.allowed == false,
                            colors = arcadeFieldColors(),
                            modifier = Modifier.weight(1f)
                        )
                        Surface(
                            onClick = { clueCount = if (clueCount >= 5) 1 else clueCount + 1 },
                            shape = RoundedCornerShape(14.dp),
                            color = PicoGold,
                            border = BorderStroke(3.dp, themeColors.borderInk),
                            modifier = Modifier.heightIn(min = 52.dp)
                        ) {
                            Box(contentAlignment = Alignment.Center, modifier = Modifier.padding(horizontal = 16.dp)) {
                                Text("$clueCount", fontFamily = RubikFontFamily, fontWeight = FontWeight.Black, fontSize = 20.sp, color = JetInk)
                            }
                        }
                    }
                    if (spymasterVerdict?.allowed == false) {
                        Spacer(Modifier.height(6.dp))
                        ClueRefereeAlertBanner(verdict = spymasterVerdict)
                    }
                    Spacer(Modifier.height(8.dp))
                    ChunkyPillButton(
                        text = "SEND CLUE TO TEAM",
                        onClick = { onAction("CN_SUBMIT_CLUE", mapOf("clueWord" to clueInput, "clueNumber" to clueCount)) },
                        enabled = clueInput.isNotBlank() && spymasterVerdict?.allowed != false,
                        containerColor = PicoLime,
                        lipColor = themeColors.borderInk,
                        contentColor = JetInk,
                        height = 54.dp,
                        fontSize = 16.sp,
                        hapticsEnabled = hapticsEnabled,
                        modifier = Modifier.fillMaxWidth()
                    )
                } else {
                    Text("Waiting for $activeTeam Spymaster's clue...", fontFamily = RubikFontFamily, fontWeight = FontWeight.Black, color = themeColors.primaryText)
                }
            } else if (phase == "OPERATIVE_GUESS") {
                Surface(shape = RoundedCornerShape(50), color = PicoGold, border = BorderStroke(2.5.dp, themeColors.borderInk)) {
                    Text("CLUE: \"$clueWord\" ($clueNum) • GUESSES LEFT: $guessesLeft", fontFamily = RubikFontFamily, fontWeight = FontWeight.Black, fontSize = 13.sp, color = JetInk, modifier = Modifier.padding(horizontal = 14.dp, vertical = 6.dp))
                }
                if (canTapTile || snapshot.isHost) {
                    Spacer(Modifier.height(8.dp))
                    ChunkyPillButton(
                        text = "END GUESSING TURN",
                        onClick = { onAction("CN_END_TURN", emptyMap()) },
                        containerColor = PicoMagenta,
                        lipColor = themeColors.borderInk,
                        contentColor = PureWhite,
                        stickerIcon = StickerIconKind.FORWARD_ARROW,
                        height = 50.dp,
                        fontSize = 15.sp,
                        hapticsEnabled = hapticsEnabled,
                        modifier = Modifier.fillMaxWidth()
                    )
                }
            }
        }
    }
}

@Composable
private fun RoleJoinButton(
    label: String,
    color: Color,
    textColor: Color,
    modifier: Modifier = Modifier,
    onClick: () -> Unit
) {
    Surface(
        onClick = onClick,
        shape = RoundedCornerShape(14.dp),
        color = color,
        border = BorderStroke(3.dp, PicoboomTheme.colors.borderInk),
        modifier = modifier.heightIn(min = 48.dp)
    ) {
        Box(contentAlignment = Alignment.Center, modifier = Modifier.padding(horizontal = 10.dp, vertical = 10.dp)) {
            Text(label, fontFamily = RubikFontFamily, fontWeight = FontWeight.Black, fontSize = 13.sp, color = textColor)
        }
    }
}

// =========================================================================
// 17. INSIDER (MULTI-PHONE)
// =========================================================================

@Composable
fun MultiPhoneInsiderView(
    snapshot: UnifiedMultiplayerSnapshot,
    hapticsEnabled: Boolean,
    onAction: (String, Map<String, Any?>) -> Unit
) {
    val pub = snapshot.publicData
    val priv = snapshot.privateData
    val phase = pub.str("phase", "ROLE_PEEK_CARD")
    val variation = pub.str("variation", "CLASSIC")
    val masterId = pub.str("masterId", "")
    val masterName = pub.str("masterName", "Master")
    val quizSec = pub.longVal("quizSecondsRemaining", 300).toInt()
    val dedSec = pub.longVal("deductionSecondsRemaining", 60).toInt()
    val yesCount = pub.longVal("yesCount", 0)
    val noCount = pub.longVal("noCount", 0)
    val dkCount = pub.longVal("dontKnowCount", 0)
    val offLimitsRule = pub.str("offLimitsRule", "")
    val guesserId = pub.str("guesserId", "")
    val guesserName = pub.str("guesserName", "")
    val vote1Count = pub.longVal("vote1Count", 0)
    val vote2Count = pub.longVal("vote2Count", 0)
    val totalVoters = pub.longVal("totalVoters", 1)
    val tiedSuspectIds = pub.strList("tiedSuspectIds")
    val commonsWon = pub.bool("commonsWon", false)
    val outcomeSummary = pub.str("outcomeSummary", "")
    val revealedWord = pub.str("secretWord", "")
    val players = pub.mapList("players")

    val myRole = priv.str("myRole", "COMMONS")
    val myRoleLabel = priv.str("myRoleLabel", "Commons")
    val mySecretWord = priv.str("secretWord", "")
    val myInsiderName = priv.str("insiderName", "")
    val hasVoted1 = priv.bool("hasVoted1", false)
    val hasVoted2 = priv.bool("hasVoted2", false)
    val isMaster = snapshot.myPlayerId == masterId

    var showGuesserPicker by remember { mutableStateOf(false) }
    val themeColors = PicoboomTheme.colors
    val audio = LocalPartyAudio.current
    var lastInPhase by remember { mutableStateOf(phase) }
    LaunchedEffect(phase) {
        if (phase != lastInPhase) {
            lastInPhase = phase
            when (phase) {
                "QUIZ_ACTIVE" -> audio.playSfx(SfxKind.CARD_FLIP)
                "DEDUCTION_VOTE_1", "DEDUCTION_VOTE_2", "TIE_BREAK_CHOICE" -> audio.playSfx(SfxKind.TWIST_REVEAL)
                "ROUND_RESULT" -> audio.playSfx(if (commonsWon) SfxKind.WIN_FANFARE else SfxKind.BUZZER_BOOM)
            }
        }
    }
    LaunchedEffect(phase, quizSec) {
        if (phase == "QUIZ_ACTIVE" && quizSec in 1..15) {
            audio.playSfx(if (quizSec <= 5) SfxKind.TIMER_URGENT else SfxKind.TIMER_TICK)
        }
    }
    LaunchedEffect(phase, dedSec) {
        if ((phase == "DEDUCTION_VOTE_1" || phase == "DEDUCTION_VOTE_2") && dedSec in 1..10) {
            audio.playSfx(if (dedSec <= 5) SfxKind.TIMER_URGENT else SfxKind.TIMER_TICK)
        }
    }

    Column(
        modifier = Modifier.fillMaxSize().verticalScroll(rememberScrollState()),
        horizontalAlignment = Alignment.CenterHorizontally,
        verticalArrangement = Arrangement.Center
    ) {
        DeepGameMascot(
            kind = MascotKind.MYSTERY_MASK,
            mood = when {
                phase == "ROUND_RESULT" -> if (commonsWon) MascotMood.CELEBRATING else MascotMood.SAD
                phase == "TIE_BREAK_CHOICE" || (phase == "QUIZ_ACTIVE" && quizSec <= 20) -> MascotMood.ALERT
                else -> MascotMood.WARM
            },
            tensionLevel = if (phase == "QUIZ_ACTIVE" && quizSec in 0..25) ((25 - quizSec) / 25f) else 0f,
            size = 68.dp,
            animate = true
        )
        Spacer(Modifier.height(8.dp))

        if (phase != "ROUND_RESULT") {
            ArcadePanelCard(
                containerColor = PicoGold,
                cornerRadius = 18.dp,
                lipHeight = 4.dp,
                modifier = Modifier.fillMaxWidth()
            ) {
                Column(horizontalAlignment = Alignment.CenterHorizontally, modifier = Modifier.fillMaxWidth().padding(12.dp)) {
                    Text("YOUR ROLE: ${myRoleLabel.uppercase()}", fontFamily = RubikFontFamily, fontWeight = FontWeight.Black, fontSize = 14.sp, color = JetInk)
                    if (mySecretWord.isNotBlank()) {
                        Text("Secret Word: $mySecretWord", fontFamily = RubikFontFamily, fontWeight = FontWeight.Black, fontSize = 18.sp, color = JetInk)
                    } else if (myRole == "FOLLOWER" && myInsiderName.isNotBlank()) {
                        Text("Insider to help: $myInsiderName", fontFamily = NunitoFontFamily, fontWeight = FontWeight.Bold, fontSize = 13.sp, color = JetInk)
                    } else {
                        Text("Ask Yes/No questions to find the word & spot the Insider!", fontFamily = NunitoFontFamily, fontWeight = FontWeight.Bold, fontSize = 12.sp, color = JetInk.copy(alpha = 0.85f), textAlign = TextAlign.Center)
                    }
                }
            }
            Spacer(Modifier.height(10.dp))
        }

        when (phase) {
            "ROLE_PEEK_SHIELD", "ROLE_PEEK_CARD" -> {
                Text("Check your private role above! Master: $masterName", fontFamily = NunitoFontFamily, fontWeight = FontWeight.Bold, color = themeColors.primaryText, textAlign = TextAlign.Center)
                if (snapshot.isHost || isMaster) {
                    Spacer(Modifier.height(16.dp))
                    ChunkyPillButton(
                        text = "START QUIZ TIMER",
                        onClick = { onAction("IN_START_QUIZ", emptyMap()) },
                        containerColor = PicoLime,
                        lipColor = themeColors.borderInk,
                        contentColor = JetInk,
                        stickerIcon = StickerIconKind.PLAY_TRIANGLE,
                        height = 58.dp,
                        fontSize = 18.sp,
                        hapticsEnabled = hapticsEnabled,
                        modifier = Modifier.fillMaxWidth()
                    )
                }
            }

            "QUIZ_ACTIVE" -> {
                DoubleOutlinedStickerText(text = "%d:%02d".format(quizSec / 60, quizSec % 60), fontSize = 44.sp, fillColor = PicoGold)
                if (variation == "BLACK" && offLimitsRule.isNotBlank()) {
                    Spacer(Modifier.height(8.dp))
                    ArcadePanelCard(containerColor = PicoGold, cornerRadius = 14.dp, lipHeight = 4.dp, modifier = Modifier.fillMaxWidth()) {
                        Text("BLACK RULE: $offLimitsRule", fontFamily = RubikFontFamily, fontWeight = FontWeight.Black, fontSize = 13.sp, color = JetInk, textAlign = TextAlign.Center, modifier = Modifier.fillMaxWidth().padding(10.dp))
                    }
                }
                Spacer(Modifier.height(10.dp))
                Row(horizontalArrangement = Arrangement.spacedBy(8.dp), modifier = Modifier.fillMaxWidth()) {
                    MpCounterChip("YES", yesCount, PicoLime, isMaster || snapshot.isHost, hapticsEnabled, Modifier.weight(1f)) { onAction("IN_COUNTER", mapOf("kind" to "YES")) }
                    MpCounterChip("NO", noCount, PicoMagenta, isMaster || snapshot.isHost, hapticsEnabled, Modifier.weight(1f)) { onAction("IN_COUNTER", mapOf("kind" to "NO")) }
                    MpCounterChip("?", dkCount, PicoViolet, isMaster || snapshot.isHost, hapticsEnabled, Modifier.weight(1f)) { onAction("IN_COUNTER", mapOf("kind" to "DK")) }
                }
                if (isMaster || snapshot.isHost) {
                    Spacer(Modifier.height(14.dp))
                    ChunkyPillButton(
                        text = "WORD GUESSED!",
                        onClick = { showGuesserPicker = true },
                        containerColor = PicoGold,
                        lipColor = themeColors.borderInk,
                        contentColor = JetInk,
                        stickerIcon = StickerIconKind.CHECK_YES,
                        height = 58.dp,
                        fontSize = 18.sp,
                        hapticsEnabled = hapticsEnabled,
                        modifier = Modifier.fillMaxWidth()
                    )
                }
            }

            "DEDUCTION_VOTE_1_SHIELD", "DEDUCTION_VOTE_1" -> {
                Text("VOTE 1 • %d:%02d • ($vote1Count / $totalVoters)".format(dedSec / 60, dedSec % 60), fontFamily = RubikFontFamily, fontWeight = FontWeight.Black, fontSize = 14.sp, color = themeColors.primaryText)
                Spacer(Modifier.height(8.dp))
                Text("Is Guesser $guesserName the secret Insider?", fontFamily = RubikFontFamily, fontWeight = FontWeight.Black, fontSize = 18.sp, color = themeColors.primaryText, textAlign = TextAlign.Center)
                Spacer(Modifier.height(12.dp))
                if (isMaster) {
                    Text("Master stays neutral during voting.", fontFamily = NunitoFontFamily, fontWeight = FontWeight.Bold, color = themeColors.secondaryText)
                } else if (hasVoted1) {
                    Text("Vote 1 locked! Waiting for group...", fontFamily = NunitoFontFamily, fontWeight = FontWeight.Bold, color = if (themeColors.isDark) PicoLime else PicoCobalt)
                } else {
                    ChunkyPillButton(
                        text = "YES — ACCUSE $guesserName",
                        onClick = { onAction("IN_VOTE_1", mapOf("isGuesserInsider" to true)) },
                        containerColor = PicoMagenta,
                        lipColor = themeColors.borderInk,
                        contentColor = PureWhite,
                        height = 54.dp,
                        fontSize = 16.sp,
                        hapticsEnabled = hapticsEnabled,
                        modifier = Modifier.fillMaxWidth()
                    )
                    Spacer(Modifier.height(8.dp))
                    ChunkyPillButton(
                        text = "NO — VOTE ON ALL SUSPECTS",
                        onClick = { onAction("IN_VOTE_1", mapOf("isGuesserInsider" to false)) },
                        containerColor = PicoLime,
                        lipColor = themeColors.borderInk,
                        contentColor = JetInk,
                        height = 54.dp,
                        fontSize = 16.sp,
                        hapticsEnabled = hapticsEnabled,
                        modifier = Modifier.fillMaxWidth()
                    )
                }
            }

            "DEDUCTION_VOTE_2_SHIELD", "DEDUCTION_VOTE_2" -> {
                Text("VOTE 2 • PICK SUSPECT ($vote2Count / $totalVoters)", fontFamily = RubikFontFamily, fontWeight = FontWeight.Black, fontSize = 14.sp, color = themeColors.primaryText)
                Spacer(Modifier.height(8.dp))
                if (isMaster) {
                    Text("Master stays neutral during voting.", fontFamily = NunitoFontFamily, fontWeight = FontWeight.Bold, color = themeColors.secondaryText)
                } else if (hasVoted2) {
                    Text("Vote 2 locked! Waiting for remaining players...", fontFamily = NunitoFontFamily, fontWeight = FontWeight.Bold, color = if (themeColors.isDark) PicoLime else PicoCobalt)
                } else {
                    players.filter { it.str("id") != masterId }.forEach { cand ->
                        val cid = cand.str("id")
                        ArcadePanelCard(
                            onClick = { onAction("IN_VOTE_2", mapOf("suspectId" to cid)) },
                            containerColor = themeColors.panelBg,
                            cornerRadius = 16.dp,
                            lipHeight = 4.dp,
                            hapticsEnabled = hapticsEnabled,
                            modifier = Modifier.fillMaxWidth().padding(vertical = 4.dp).heightIn(min = 50.dp)
                        ) {
                            Box(contentAlignment = Alignment.CenterStart, modifier = Modifier.fillMaxWidth().padding(horizontal = 16.dp, vertical = 12.dp)) {
                                Text(cand.str("name"), fontFamily = RubikFontFamily, fontWeight = FontWeight.Black, color = themeColors.primaryText)
                            }
                        }
                    }
                }
            }

            "TIE_BREAK_CHOICE" -> {
                DoubleOutlinedStickerText(text = "TIE VOTE!", fontSize = 26.sp, fillColor = PicoGold)
                Text("Guesser $guesserName chooses who to accuse:", fontFamily = NunitoFontFamily, fontWeight = FontWeight.Bold, color = themeColors.primaryText)
                Spacer(Modifier.height(10.dp))
                val canBreak = snapshot.myPlayerId == guesserId || snapshot.isHost
                players.filter { it.str("id") in tiedSuspectIds }.forEach { cand ->
                    val cid = cand.str("id")
                    ChunkyPillButton(
                        text = "ACCUSE ${cand.str("name").uppercase()}",
                        onClick = { onAction("IN_TIE_BREAK", mapOf("suspectId" to cid)) },
                        enabled = canBreak,
                        containerColor = PicoGold,
                        lipColor = themeColors.borderInk,
                        contentColor = JetInk,
                        height = 54.dp,
                        fontSize = 16.sp,
                        hapticsEnabled = hapticsEnabled,
                        modifier = Modifier.fillMaxWidth().padding(vertical = 4.dp)
                    )
                }
            }

            "ROUND_RESULT" -> {
                DoubleOutlinedStickerText(
                    text = if (commonsWon) "COMMONS WIN!" else "INSIDER WINS!",
                    fontSize = 28.sp,
                    fillColor = if (commonsWon) PicoLime else PicoMagenta
                )
                Spacer(Modifier.height(6.dp))
                Text(
                    outcomeSummary,
                    fontFamily = NunitoFontFamily,
                    fontWeight = FontWeight.Bold,
                    color = if (commonsWon) (if (themeColors.isDark) PicoLime else PicoCobalt) else (if (themeColors.isDark) PicoGold else PicoMagenta),
                    textAlign = TextAlign.Center
                )
                Spacer(Modifier.height(10.dp))
                ArcadePanelCard(containerColor = themeColors.panelBg, cornerRadius = 18.dp, lipHeight = 4.dp, modifier = Modifier.fillMaxWidth()) {
                    Column(modifier = Modifier.fillMaxWidth().padding(14.dp), verticalArrangement = Arrangement.spacedBy(6.dp)) {
                        Text("Secret Word: $revealedWord", fontFamily = RubikFontFamily, fontWeight = FontWeight.Black, fontSize = 17.sp, color = themeColors.primaryText)
                        players.forEach { p ->
                            Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween) {
                                Text(p.str("name"), fontFamily = NunitoFontFamily, fontWeight = FontWeight.Bold, color = themeColors.primaryText)
                                Text(
                                    p.str("role").uppercase(),
                                    fontFamily = RubikFontFamily,
                                    fontWeight = FontWeight.Black,
                                    color = if (p.str("role").equals("Insider", ignoreCase = true)) (if (themeColors.isDark) PicoGold else PicoMagenta) else themeColors.secondaryText
                                )
                            }
                        }
                    }
                }
            }
        }
    }

    if (showGuesserPicker) {
        PicoboomActionModal(
            title = "WHO GUESSED IT?",
            subtitle = "Select the player who guessed the secret word.",
            headerColor = PicoCobalt,
            iconKind = StickerIconKind.DETECTIVE_HAT,
            primaryLabel = "Cancel",
            onPrimaryClick = { showGuesserPicker = false },
            dismissLabel = null,
            onDismiss = { showGuesserPicker = false },
            hapticsEnabled = hapticsEnabled,
            bodyContent = {
                players.filter { it.str("id") != masterId }.forEach { p ->
                    PicoboomSelectionRow(
                        title = p.str("name"),
                        selected = false,
                        onClick = {
                            showGuesserPicker = false
                            onAction("IN_WORD_GUESSED", mapOf("guesserId" to p.str("id")))
                        },
                        hapticsEnabled = hapticsEnabled
                    )
                }
            }
        )
    }
}

@Composable
private fun MpCounterChip(
    label: String,
    count: Long,
    color: Color,
    enabled: Boolean,
    hapticsEnabled: Boolean,
    modifier: Modifier = Modifier,
    onClick: () -> Unit
) {
    val fg = picoboomForegroundOn(color, PicoboomTheme.colors.isDark)
    ArcadePanelCard(
        onClick = if (enabled) onClick else null,
        containerColor = color,
        cornerRadius = 16.dp,
        lipHeight = 4.dp,
        hapticsEnabled = hapticsEnabled,
        modifier = modifier.heightIn(min = 60.dp)
    ) {
        Column(horizontalAlignment = Alignment.CenterHorizontally, verticalArrangement = Arrangement.Center, modifier = Modifier.fillMaxWidth().padding(6.dp)) {
            Text(label, fontFamily = RubikFontFamily, fontWeight = FontWeight.Black, fontSize = 13.sp, color = fg)
            Text("$count", fontFamily = RubikFontFamily, fontWeight = FontWeight.Black, fontSize = 18.sp, color = fg)
        }
    }
}
