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
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextDecoration
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.audio.LocalPartyAudio
import com.example.audio.SfxKind
import com.example.multiplayer.UnifiedMultiplayerSnapshot
import com.example.ui.components.ArcadePanelCard
import com.example.ui.components.ChunkyPillButton
import com.example.ui.components.DeepGameMascot
import com.example.ui.components.DoubleOutlinedStickerText
import com.example.ui.components.MascotKind
import com.example.ui.components.MascotMood
import com.example.ui.components.PicoboomActionModal
import com.example.ui.components.StickerIcon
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
import com.example.ui.theme.picoboomSubtitleOn

// =========================================================================
// 1. JUST ONE (MULTI-PHONE)
// =========================================================================

@Composable
fun MultiPhoneJustOneView(
    snapshot: UnifiedMultiplayerSnapshot,
    hapticsEnabled: Boolean,
    onAction: (String, Map<String, Any?>) -> Unit
) {
    val pub = snapshot.publicData
    val priv = snapshot.privateData
    val phase = pub.str("phase", "HIDE_AND_DRAW")
    val roundNumber = pub.longVal("roundNumber", 1)
    val score = pub.longVal("score", 0)
    val guesserName = pub.str("guesserName", "Guesser")
    val isGuesser = priv.bool("isGuesser", false)
    val secretWord = priv.str("secretWord")
    val cardWords = pub.strList("cardWords")
    val alreadySubmitted = priv.bool("alreadySubmitted", false)
    val myClueText = priv.str("myClueText")
    val clueGiverCount = pub.strList("clueGiverIds").size
    val submittedCount = pub.strList("submittedIds").size

    val themeColors = PicoboomTheme.colors
    val audio = LocalPartyAudio.current
    var clueInput by remember(roundNumber, snapshot.stateSeq) { mutableStateOf(myClueText) }
    var guessInput by remember(roundNumber) { mutableStateOf("") }
    var lastJoPhase by remember { mutableStateOf(phase) }
    LaunchedEffect(phase) {
        if (phase != lastJoPhase) {
            lastJoPhase = phase
            when (phase) {
                "WORD_REVEAL", "GUESSER_INPUT" -> audio.playSfx(SfxKind.CARD_FLIP)
                "REVIEW_CLUES" -> audio.playSfx(SfxKind.TWIST_REVEAL)
                "ROUND_RESULT" -> audio.playSfx(
                    if (pub.bool("lastGuessCorrect")) SfxKind.SCORE_UP else SfxKind.BUZZER_BOOM
                )
            }
        }
    }

    Column(
        modifier = Modifier.fillMaxSize(),
        horizontalAlignment = Alignment.CenterHorizontally,
        verticalArrangement = Arrangement.SpaceBetween
    ) {
        Surface(
            shape = RoundedCornerShape(50),
            color = themeColors.panelBg,
            border = BorderStroke(2.5.dp, themeColors.borderInk)
        ) {
            Text(
                text = "ROUND $roundNumber  •  SCORE $score  •  GUESSER: $guesserName",
                fontFamily = RubikFontFamily,
                fontWeight = FontWeight.Black,
                fontSize = 12.sp,
                color = themeColors.primaryText,
                textAlign = TextAlign.Center,
                modifier = Modifier.padding(horizontal = 14.dp, vertical = 6.dp)
            )
        }

        DeepGameMascot(
            kind = MascotKind.MYSTERY_CLUE,
            mood = when {
                phase == "ROUND_RESULT" -> if (pub.bool("lastGuessCorrect")) MascotMood.CELEBRATING else MascotMood.SAD
                phase == "REVIEW_CLUES" || phase == "GUESSER_INPUT" -> MascotMood.ALERT
                else -> MascotMood.WARM
            },
            size = 62.dp,
            animate = true
        )

        Column(
            modifier = Modifier
                .weight(1f)
                .fillMaxWidth()
                .verticalScroll(rememberScrollState()),
            horizontalAlignment = Alignment.CenterHorizontally,
            verticalArrangement = Arrangement.Center
        ) {
            when (phase) {
                "HIDE_AND_DRAW" -> {
                    if (isGuesser) {
                        DoubleOutlinedStickerText(text = "PICK A NUMBER", fontSize = 30.sp, fillColor = PicoGold)
                        Spacer(Modifier.height(8.dp))
                        Text(
                            text = "Everyone else will see your secret word (1–5)",
                            fontFamily = NunitoFontFamily,
                            fontWeight = FontWeight.Bold,
                            color = themeColors.primaryText,
                            textAlign = TextAlign.Center
                        )
                        Spacer(Modifier.height(18.dp))
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.spacedBy(8.dp)
                        ) {
                            (1..5).forEach { num ->
                                ChunkyPillButton(
                                    text = "$num",
                                    onClick = { onAction("JO_PICK_NUMBER", mapOf("number" to num)) },
                                    containerColor = PicoGold,
                                    lipColor = JetInk,
                                    contentColor = JetInk,
                                    height = 64.dp,
                                    fontSize = 24.sp,
                                    hapticsEnabled = hapticsEnabled,
                                    modifier = Modifier.weight(1f),
                                    testTag = "mp_jo_pick_$num"
                                )
                            }
                        }
                    } else {
                        WaitingCard(
                            title = "$guesserName is picking 1–5",
                            subtitle = "Get ready to inspect the secret word"
                        )
                        if (cardWords.isNotEmpty()) {
                            Spacer(Modifier.height(12.dp))
                            Text(
                                text = "This card stays hidden from $guesserName",
                                fontFamily = NunitoFontFamily,
                                fontWeight = FontWeight.Bold,
                                fontSize = 12.sp,
                                color = themeColors.secondaryText
                            )
                        }
                    }
                }

                "WORD_REVEAL" -> {
                    if (isGuesser) {
                        WaitingCard(
                            title = "CLUE GIVERS PEEKING",
                            subtitle = "Don't look at anyone's screen!"
                        )
                    } else {
                        SecretBannerCard(label = "SECRET WORD", value = secretWord.ifBlank { "Loading..." })
                        Spacer(Modifier.height(16.dp))
                        ChunkyPillButton(
                            text = "WRITE CLUES",
                            onClick = { onAction("JO_PROCEED_WORD", emptyMap()) },
                            containerColor = PicoLime,
                            lipColor = JetInk,
                            hapticsEnabled = hapticsEnabled,
                            modifier = Modifier.fillMaxWidth(),
                            testTag = "mp_jo_proceed_word"
                        )
                    }
                }

                "CLUE_ENTRY" -> {
                    if (isGuesser) {
                        WaitingCard(
                            title = "CLUES INCOMING ($submittedCount / $clueGiverCount)",
                            subtitle = "Wait while your team writes 1-word clues"
                        )
                    } else {
                        SecretBannerCard(label = "SECRET WORD", value = secretWord)
                        Spacer(Modifier.height(14.dp))
                        if (alreadySubmitted) {
                            WaitingCard(
                                title = "CLUE SENT: $myClueText",
                                subtitle = "$submittedCount / $clueGiverCount clues submitted"
                            )
                        } else {
                            OutlinedTextField(
                                value = clueInput,
                                onValueChange = { clueInput = it.take(28) },
                                label = { Text("Enter 1-Word Clue") },
                                supportingText = if (clueInput.trim().contains(' ')) {
                                    {
                                        Text(
                                            "Tip: Just One clues are normally 1 word!",
                                            color = if (themeColors.isDark) PicoGold else PicoMagenta
                                        )
                                    }
                                } else null,
                                singleLine = true,
                                colors = mpFieldColors(),
                                modifier = Modifier.fillMaxWidth()
                            )
                            Spacer(Modifier.height(12.dp))
                            ChunkyPillButton(
                                text = "SUBMIT CLUE",
                                onClick = { onAction("JO_SUBMIT_CLUE", mapOf("clue" to clueInput)) },
                                enabled = clueInput.trim().isNotEmpty(),
                                containerColor = PicoLime,
                                lipColor = JetInk,
                                hapticsEnabled = hapticsEnabled,
                                modifier = Modifier.fillMaxWidth(),
                                testTag = "mp_jo_submit_clue"
                            )
                        }
                        if (snapshot.isHost && submittedCount > 0) {
                            Spacer(Modifier.height(10.dp))
                            TextButton(onClick = { onAction("JO_FORCE_REVIEW", emptyMap()) }) {
                                Text(
                                    "Continue with $submittedCount Clues",
                                    fontFamily = RubikFontFamily,
                                    fontWeight = FontWeight.Black,
                                    color = if (themeColors.isDark) PicoTeal else PicoCobalt
                                )
                            }
                        }
                    }
                }

                "REVIEW_CLUES" -> {
                    if (isGuesser) {
                        WaitingCard(
                            title = "REMOVING DUPLICATE CLUES",
                            subtitle = "Team is checking clues before sending to you"
                        )
                    } else {
                        val clues = priv.mapList("reviewClues").ifEmpty { pub.mapList("clues") }
                        Text(
                            text = "TAP DUPLICATES TO CANCEL",
                            fontFamily = RubikFontFamily,
                            fontWeight = FontWeight.Black,
                            fontSize = 18.sp,
                            color = themeColors.primaryText
                        )
                        Spacer(Modifier.height(10.dp))
                        clues.forEach { c ->
                            val pid = c.str("playerId")
                            val canceled = c.bool("isCanceled")
                            val cardBg = if (canceled) PicoMagenta else themeColors.panelBg
                            ArcadePanelCard(
                                onClick = { onAction("JO_TOGGLE_CANCEL", mapOf("playerId" to pid)) },
                                containerColor = cardBg,
                                cornerRadius = 16.dp,
                                lipHeight = 4.dp,
                                hapticsEnabled = hapticsEnabled,
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .padding(vertical = 4.dp)
                            ) {
                                Row(
                                    modifier = Modifier.fillMaxWidth().padding(14.dp),
                                    horizontalArrangement = Arrangement.SpaceBetween,
                                    verticalAlignment = Alignment.CenterVertically
                                ) {
                                    Text(
                                        text = "${c.str("playerName")}: ${c.str("clueText")}",
                                        fontFamily = RubikFontFamily,
                                        fontWeight = FontWeight.Black,
                                        fontSize = 17.sp,
                                        color = picoboomForegroundOn(cardBg, themeColors.isDark),
                                        textDecoration = if (canceled) TextDecoration.LineThrough else TextDecoration.None
                                    )
                                    StickerIcon(
                                        kind = if (canceled) StickerIconKind.CLOSE_CROSS else StickerIconKind.CHECK_YES,
                                        size = 22.dp,
                                        contentDescription = if (canceled) "Canceled" else "Valid"
                                    )
                                }
                            }
                        }
                        Spacer(Modifier.height(14.dp))
                        ChunkyPillButton(
                            text = "SHOW TO GUESSER",
                            onClick = { onAction("JO_SEND_TO_GUESSER", emptyMap()) },
                            containerColor = PicoLime,
                            lipColor = JetInk,
                            hapticsEnabled = hapticsEnabled,
                            modifier = Modifier.fillMaxWidth(),
                            testTag = "mp_jo_send_guesser"
                        )
                    }
                }

                "GUESSER_INPUT" -> {
                    val validClues = pub.mapList("clues")
                    Text(
                        text = if (isGuesser) "YOUR CLUES" else "CLUES SHOWN TO $guesserName",
                        fontFamily = RubikFontFamily,
                        fontWeight = FontWeight.Black,
                        fontSize = 18.sp,
                        color = themeColors.primaryText
                    )
                    Spacer(Modifier.height(10.dp))
                    if (validClues.isEmpty()) {
                        WaitingCard(title = "ALL CLUES CANCELED!", subtitle = "Guesser has to take a wild shot!")
                    } else {
                        validClues.forEach { c ->
                            ArcadePanelCard(
                                containerColor = themeColors.panelBg,
                                cornerRadius = 16.dp,
                                lipHeight = 4.dp,
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .padding(vertical = 4.dp)
                            ) {
                                Text(
                                    text = "${c.str("clueText").uppercase()}  (${c.str("playerName")})",
                                    fontFamily = RubikFontFamily,
                                    fontWeight = FontWeight.Black,
                                    fontSize = 18.sp,
                                    color = themeColors.primaryText,
                                    textAlign = TextAlign.Center,
                                    modifier = Modifier.fillMaxWidth().padding(14.dp)
                                )
                            }
                        }
                    }
                    Spacer(Modifier.height(14.dp))
                    if (isGuesser || snapshot.isHost) {
                        OutlinedTextField(
                            value = guessInput,
                            onValueChange = { guessInput = it.take(32) },
                            label = { Text(if (isGuesser) "Type Your Guess" else "Guesser's Spoken Guess") },
                            singleLine = true,
                            colors = mpFieldColors(),
                            modifier = Modifier.fillMaxWidth()
                        )
                        Spacer(Modifier.height(10.dp))
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.spacedBy(10.dp)
                        ) {
                            ChunkyPillButton(
                                text = "WRONG",
                                onClick = {
                                    onAction("JO_RESOLVE_GUESS", mapOf("guess" to guessInput, "correct" to false))
                                },
                                containerColor = PicoMagenta,
                                lipColor = JetInk,
                                hapticsEnabled = hapticsEnabled,
                                modifier = Modifier.weight(1f)
                            )
                            ChunkyPillButton(
                                text = "CORRECT!",
                                onClick = {
                                    onAction("JO_RESOLVE_GUESS", mapOf("guess" to guessInput, "correct" to true))
                                },
                                containerColor = PicoLime,
                                lipColor = JetInk,
                                hapticsEnabled = hapticsEnabled,
                                modifier = Modifier.weight(1f)
                            )
                        }
                    }
                }

                "ROUND_RESULT" -> {
                    val correct = pub.bool("lastGuessCorrect")
                    val word = pub.str("revealedWord")
                    DoubleOutlinedStickerText(
                        text = if (correct) "NICE! +1 POINT" else "TRICKY WORD!",
                        fontSize = 30.sp,
                        fillColor = if (correct) PicoLime else PicoMagenta
                    )
                    Spacer(Modifier.height(10.dp))
                    SecretBannerCard(label = "THE WORD WAS", value = word)
                    Spacer(Modifier.height(18.dp))
                    ChunkyPillButton(
                        text = "NEXT ROUND",
                        onClick = { onAction("JO_NEXT_ROUND", emptyMap()) },
                        containerColor = PicoGold,
                        lipColor = JetInk,
                        contentColor = JetInk,
                        hapticsEnabled = hapticsEnabled,
                        modifier = Modifier.fillMaxWidth()
                    )
                }
            }
        }
    }
}

// =========================================================================
// 2. SECRET COUNCIL (MULTI-PHONE)
// =========================================================================

@Composable
fun MultiPhoneSecretCouncilView(
    snapshot: UnifiedMultiplayerSnapshot,
    hapticsEnabled: Boolean,
    onAction: (String, Map<String, Any?>) -> Unit
) {
    val pub = snapshot.publicData
    val priv = snapshot.privateData
    val phase = pub.str("phase", "PASS_ROLE_REVEAL")
    val builderEnacted = pub.longVal("builderEnacted")
    val saboteurEnacted = pub.longVal("saboteurEnacted")
    val tracker = pub.longVal("electionTracker")
    val chairId = pub.str("chairId")
    val chairName = pub.str("chairName")
    val coChairId = pub.str("nominatedCoChairId")
    val coChairName = pub.str("nominatedCoChairName")
    val myRole = priv.str("role", "BUILDER")
    val allies = priv.strList("allies")
    val isActive = priv.bool("isActive", true)

    val themeColors = PicoboomTheme.colors
    val audio = LocalPartyAudio.current
    var peekRole by remember { mutableStateOf(false) }
    var lastScPhase by remember { mutableStateOf(phase) }
    LaunchedEffect(phase) {
        if (phase != lastScPhase) {
            lastScPhase = phase
            when (phase) {
                "VOTE_RESULT", "EXECUTIVE_POWER" -> audio.playSfx(SfxKind.TWIST_REVEAL)
                "POLICY_ENACTED" -> audio.playSfx(
                    if (pub.str("lastEnactedPolicy") == "BUILDER") SfxKind.SCORE_UP else SfxKind.BUZZER_BOOM
                )
                "GAME_OVER" -> audio.playSfx(SfxKind.WIN_FANFARE)
                "COLLECT_VOTES", "CHAIR_DISCARD_PICK", "CO_CHAIR_ENACT_PICK" -> audio.playSfx(SfxKind.CARD_FLIP)
            }
        }
    }

    Column(
        modifier = Modifier.fillMaxSize(),
        horizontalAlignment = Alignment.CenterHorizontally
    ) {
        DeepGameMascot(
            kind = MascotKind.COUNCIL_OWL,
            mood = when (phase) {
                "GAME_OVER" -> MascotMood.CELEBRATING
                "VOTE_RESULT", "EXECUTIVE_POWER" -> MascotMood.ALERT
                else -> MascotMood.WARM
            },
            tensionLevel = (saboteurEnacted / 5f).coerceIn(0f, 1f),
            size = 56.dp,
            animate = true
        )
        Spacer(Modifier.height(6.dp))
        ArcadePanelCard(
            containerColor = themeColors.panelBg,
            cornerRadius = 18.dp,
            lipHeight = 4.dp,
            modifier = Modifier.fillMaxWidth()
        ) {
            Row(
                modifier = Modifier.fillMaxWidth().padding(12.dp),
                horizontalArrangement = Arrangement.SpaceEvenly
            ) {
                ScoreChip("${pub.str("builderTitle", "Builder")}: $builderEnacted/5", PicoCobalt)
                ScoreChip("${pub.str("saboteurTitle", "Saboteur")}: $saboteurEnacted/6", PicoMagenta)
                ScoreChip("Chaos: $tracker/3", PicoGold)
            }
        }

        Spacer(Modifier.height(8.dp))

        val roleBannerBg = if (peekRole) when (myRole) {
            "BUILDER" -> PicoCobalt
            "MASTERMIND" -> PicoViolet
            else -> PicoMagenta
        } else themeColors.panelBg
        val roleBannerFg = picoboomForegroundOn(roleBannerBg, themeColors.isDark)
        ArcadePanelCard(
            onClick = {
                audio.playSfx(SfxKind.CARD_FLIP)
                peekRole = !peekRole
            },
            containerColor = roleBannerBg,
            cornerRadius = 16.dp,
            lipHeight = 4.dp,
            hapticsEnabled = hapticsEnabled,
            modifier = Modifier.fillMaxWidth()
        ) {
            Row(
                modifier = Modifier.fillMaxWidth().padding(horizontal = 14.dp, vertical = 10.dp),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Column(modifier = Modifier.weight(1f)) {
                    Text(
                        text = if (peekRole) "YOUR SECRET: $myRole" else "TAP TO PEEK YOUR SECRET ROLE",
                        fontFamily = RubikFontFamily,
                        fontWeight = FontWeight.Black,
                        fontSize = 14.sp,
                        color = roleBannerFg
                    )
                    if (peekRole && allies.isNotEmpty()) {
                        Text(
                            text = allies.joinToString(" • "),
                            fontFamily = NunitoFontFamily,
                            fontWeight = FontWeight.Bold,
                            fontSize = 12.sp,
                            color = picoboomSubtitleOn(roleBannerBg, themeColors.isDark)
                        )
                    }
                }
                StickerIcon(
                    kind = if (peekRole) StickerIconKind.EYE_HIDE else StickerIconKind.EYE_PEEK,
                    size = 22.dp,
                    contentDescription = "Toggle role"
                )
            }
        }

        Spacer(Modifier.height(10.dp))

        LazyColumn(
            modifier = Modifier.weight(1f).fillMaxWidth(),
            verticalArrangement = Arrangement.spacedBy(10.dp)
        ) {
            when (phase) {
                "PASS_ROLE_REVEAL" -> {
                    val acked = priv.bool("roleAcked")
                    val ackCount = pub.strList("roleAckIds").size
                    val totalPlayers = pub.mapList("players").size
                    item {
                        SecretBannerCard(label = "YOUR SECRET ROLE", value = myRole)
                        if (allies.isNotEmpty()) {
                            Spacer(Modifier.height(8.dp))
                            Text(
                                text = allies.joinToString("\n"),
                                fontFamily = NunitoFontFamily,
                                fontWeight = FontWeight.Bold,
                                color = themeColors.primaryText,
                                textAlign = TextAlign.Center,
                                modifier = Modifier.fillMaxWidth()
                            )
                        }
                        Spacer(Modifier.height(14.dp))
                        if (!acked) {
                            ChunkyPillButton(
                                text = "I KNOW MY ROLE",
                                onClick = { onAction("SC_ACK_ROLE", emptyMap()) },
                                containerColor = PicoLime,
                                lipColor = JetInk,
                                hapticsEnabled = hapticsEnabled,
                                modifier = Modifier.fillMaxWidth()
                            )
                        } else {
                            WaitingCard("READY ($ackCount / $totalPlayers)", "Waiting for other council members")
                        }
                        if (snapshot.isHost) {
                            Spacer(Modifier.height(8.dp))
                            TextButton(
                                onClick = { onAction("SC_FORCE_COUNCIL_START", emptyMap()) },
                                modifier = Modifier.fillMaxWidth()
                            ) {
                                Text(
                                    "Start Council Now",
                                    fontFamily = RubikFontFamily,
                                    fontWeight = FontWeight.Black,
                                    color = if (themeColors.isDark) PicoTeal else PicoCobalt
                                )
                            }
                        }
                    }
                }

                "NOMINATE_CO_CHAIR" -> {
                    val eligible = pub.strList("eligibleCoChairIds").toSet()
                    val isChair = snapshot.myPlayerId == chairId
                    item {
                        Text(
                            text = if (isChair) "YOU ARE CHAIR — NOMINATE CO-CHAIR" else "$chairName IS NOMINATING A CO-CHAIR",
                            fontFamily = RubikFontFamily,
                            fontWeight = FontWeight.Black,
                            fontSize = 18.sp,
                            color = themeColors.primaryText
                        )
                    }
                    if (isChair || snapshot.isHost) {
                        val candidates = pub.mapList("players").filter { it.str("uid") in eligible }
                        items(candidates, key = { it.str("uid") }) { cand ->
                            ChunkyPillButton(
                                text = cand.str("name"),
                                onClick = { onAction("SC_NOMINATE", mapOf("targetId" to cand.str("uid"))) },
                                containerColor = PicoGold,
                                lipColor = JetInk,
                                contentColor = JetInk,
                                hapticsEnabled = hapticsEnabled,
                                modifier = Modifier.fillMaxWidth()
                            )
                        }
                    }
                }

                "COLLECT_VOTES" -> {
                    val myVote = priv.str("myVote")
                    val votedCount = pub.strList("votedIds").size
                    val activeCount = pub.mapList("players").count { it.bool("isActive", true) }
                    item {
                        WaitingCard(
                            title = "$chairName + $coChairName",
                            subtitle = "Vote on this Council Ticket ($votedCount / $activeCount voted)"
                        )
                        Spacer(Modifier.height(14.dp))
                        if (!isActive) {
                            WaitingCard("EXCLUDED", "You cannot vote this turn.")
                        } else if (myVote.isNotBlank()) {
                            WaitingCard("YOU VOTED: $myVote", "Waiting for remaining votes...")
                        } else {
                            Row(horizontalArrangement = Arrangement.spacedBy(10.dp), modifier = Modifier.fillMaxWidth()) {
                                ChunkyPillButton(
                                    text = "NO!",
                                    onClick = { onAction("SC_VOTE", mapOf("approve" to false)) },
                                    containerColor = PicoMagenta,
                                    lipColor = JetInk,
                                    hapticsEnabled = hapticsEnabled,
                                    modifier = Modifier.weight(1f)
                                )
                                ChunkyPillButton(
                                    text = "JA / YES!",
                                    onClick = { onAction("SC_VOTE", mapOf("approve" to true)) },
                                    containerColor = PicoLime,
                                    lipColor = JetInk,
                                    hapticsEnabled = hapticsEnabled,
                                    modifier = Modifier.weight(1f)
                                )
                            }
                        }
                    }
                }

                "VOTE_RESULT" -> {
                    val passed = pub.bool("lastVotePassed")
                    item {
                        DoubleOutlinedStickerText(
                            text = if (passed) "COUNCIL APPROVED!" else "COUNCIL REJECTED!",
                            fontSize = 26.sp,
                            fillColor = if (passed) PicoLime else PicoMagenta
                        )
                        Spacer(Modifier.height(10.dp))
                        val votes = pub.mapList("votesRevealed")
                        val names = pub.mapList("players").associate { it.str("uid") to it.str("name") }
                        ArcadePanelCard(
                            containerColor = themeColors.panelBg,
                            cornerRadius = 18.dp,
                            lipHeight = 4.dp,
                            modifier = Modifier.fillMaxWidth()
                        ) {
                            Column(modifier = Modifier.fillMaxWidth().padding(14.dp), verticalArrangement = Arrangement.spacedBy(6.dp)) {
                                votes.forEach { v ->
                                    val approve = v.bool("approve")
                                    Row(
                                        verticalAlignment = Alignment.CenterVertically,
                                        horizontalArrangement = Arrangement.spacedBy(8.dp)
                                    ) {
                                        StickerIcon(
                                            kind = if (approve) StickerIconKind.CHECK_YES else StickerIconKind.CLOSE_CROSS,
                                            size = 18.dp
                                        )
                                        Text(
                                            text = "${names[v.str("uid")] ?: "Player"}: ${if (approve) "YES" else "NO"}",
                                            fontFamily = RubikFontFamily,
                                            fontWeight = FontWeight.Black,
                                            color = if (approve) {
                                                if (themeColors.isDark) PicoLime else PicoCobalt
                                            } else {
                                                if (themeColors.isDark) PicoGold else PicoMagenta
                                            }
                                        )
                                    }
                                }
                            }
                        }
                        Spacer(Modifier.height(14.dp))
                        ChunkyPillButton(
                            text = "CONTINUE",
                            onClick = { onAction("SC_PROCEED_VOTE_RESULT", emptyMap()) },
                            containerColor = PicoGold,
                            lipColor = JetInk,
                            contentColor = JetInk,
                            hapticsEnabled = hapticsEnabled,
                            modifier = Modifier.fillMaxWidth()
                        )
                    }
                }

                "CHAIR_DISCARD_PASS", "CHAIR_DISCARD_PICK" -> {
                    val hand3 = priv.strList("hand3")
                    item {
                        if (snapshot.myPlayerId == chairId && hand3.isNotEmpty()) {
                            Text(
                                text = "TAP 1 POLICY TO DISCARD (PASS 2)",
                                fontFamily = RubikFontFamily,
                                fontWeight = FontWeight.Black,
                                fontSize = 18.sp,
                                color = themeColors.primaryText
                            )
                            Spacer(Modifier.height(10.dp))
                            hand3.forEachIndexed { idx, pol ->
                                val isBuilder = pol == "BUILDER"
                                ChunkyPillButton(
                                    text = "DISCARD ${if (isBuilder) "BUILDER" else "SABOTEUR"}",
                                    onClick = { onAction("SC_CHAIR_DISCARD", mapOf("index" to idx)) },
                                    containerColor = if (isBuilder) PicoCobalt else PicoMagenta,
                                    lipColor = JetInk,
                                    contentColor = PureWhite,
                                    hapticsEnabled = hapticsEnabled,
                                    modifier = Modifier
                                        .fillMaxWidth()
                                        .padding(vertical = 4.dp)
                                )
                            }
                        } else {
                            WaitingCard("$chairName IS CHOOSING...", "Chair is discarding 1 of 3 drawn policies")
                        }
                    }
                }

                "CO_CHAIR_ENACT_PASS", "CO_CHAIR_ENACT_PICK" -> {
                    val hand2 = priv.strList("hand2")
                    val vetoUnlocked = pub.bool("vetoUnlocked")
                    val vetoProposed = pub.bool("vetoProposed")
                    item {
                        if (vetoProposed) {
                            if (snapshot.myPlayerId == chairId) {
                                Text("CO-CHAIR PROPOSED VETO!", fontFamily = RubikFontFamily, fontWeight = FontWeight.Black, color = themeColors.primaryText, fontSize = 18.sp)
                                Spacer(Modifier.height(10.dp))
                                Row(horizontalArrangement = Arrangement.spacedBy(10.dp), modifier = Modifier.fillMaxWidth()) {
                                    ChunkyPillButton(
                                        text = "DENY",
                                        onClick = { onAction("SC_RESOLVE_VETO", mapOf("approved" to false)) },
                                        containerColor = PicoMagenta,
                                        lipColor = JetInk,
                                        hapticsEnabled = hapticsEnabled,
                                        modifier = Modifier.weight(1f)
                                    )
                                    ChunkyPillButton(
                                        text = "VETO ALL",
                                        onClick = { onAction("SC_RESOLVE_VETO", mapOf("approved" to true)) },
                                        containerColor = PicoLime,
                                        lipColor = JetInk,
                                        hapticsEnabled = hapticsEnabled,
                                        modifier = Modifier.weight(1f)
                                    )
                                }
                            } else {
                                WaitingCard("VETO PROPOSED", "Waiting for $chairName to accept or reject veto")
                            }
                        } else if (snapshot.myPlayerId == coChairId && hand2.isNotEmpty()) {
                            Text("TAP 1 POLICY TO ENACT", fontFamily = RubikFontFamily, fontWeight = FontWeight.Black, fontSize = 18.sp, color = themeColors.primaryText)
                            Spacer(Modifier.height(10.dp))
                            hand2.forEachIndexed { idx, pol ->
                                val isBuilder = pol == "BUILDER"
                                ChunkyPillButton(
                                    text = "ENACT ${if (isBuilder) "BUILDER" else "SABOTEUR"}",
                                    onClick = { onAction("SC_CO_CHAIR_ENACT", mapOf("index" to idx)) },
                                    containerColor = if (isBuilder) PicoCobalt else PicoMagenta,
                                    lipColor = JetInk,
                                    contentColor = PureWhite,
                                    hapticsEnabled = hapticsEnabled,
                                    modifier = Modifier
                                        .fillMaxWidth()
                                        .padding(vertical = 4.dp)
                                )
                            }
                            if (vetoUnlocked) {
                                Spacer(Modifier.height(8.dp))
                                ChunkyPillButton(
                                    text = "PROPOSE VETO",
                                    onClick = { onAction("SC_PROPOSE_VETO", emptyMap()) },
                                    containerColor = PicoGold,
                                    lipColor = JetInk,
                                    contentColor = JetInk,
                                    hapticsEnabled = hapticsEnabled,
                                    modifier = Modifier.fillMaxWidth()
                                )
                            }
                        } else {
                            WaitingCard("$coChairName IS ENACTING...", "Co-Chair is picking 1 policy")
                        }
                    }
                }

                "POLICY_ENACTED" -> {
                    item {
                        SecretBannerCard(
                            label = "POLICY ENACTED: ${pub.str("lastEnactedPolicy")}",
                            value = pub.str("lastEnactedHeadline")
                        )
                        Spacer(Modifier.height(14.dp))
                        ChunkyPillButton(
                            text = "NEXT",
                            onClick = { onAction("SC_PROCEED_ENACTED", emptyMap()) },
                            containerColor = PicoGold,
                            lipColor = JetInk,
                            contentColor = JetInk,
                            hapticsEnabled = hapticsEnabled,
                            modifier = Modifier.fillMaxWidth()
                        )
                    }
                }

                "EXECUTIVE_POWER" -> {
                    val power = pub.str("activePower")
                    val resText = pub.str("powerResultText")
                    val peek3 = priv.strList("peekTop3")
                    item {
                        WaitingCard("CHAIR POWER: $power", resText.ifBlank { "$chairName uses executive power" })
                        if (peek3.isNotEmpty()) {
                            Spacer(Modifier.height(8.dp))
                            SecretBannerCard(label = "TOP 3 POLICIES", value = peek3.joinToString(" • "))
                        }
                        Spacer(Modifier.height(10.dp))
                        if (resText.isBlank() && snapshot.myPlayerId == chairId && power != "POLICY_PEEK") {
                            val targets = pub.mapList("players").filter { it.bool("isActive", true) && it.str("uid") != chairId }
                            targets.forEach { t ->
                                ChunkyPillButton(
                                    text = "TARGET: ${t.str("name")}",
                                    onClick = { onAction("SC_EXEC_POWER_TARGET", mapOf("targetId" to t.str("uid"))) },
                                    containerColor = PicoMagenta,
                                    lipColor = JetInk,
                                    hapticsEnabled = hapticsEnabled,
                                    modifier = Modifier
                                        .fillMaxWidth()
                                        .padding(vertical = 3.dp)
                                )
                            }
                        } else {
                            ChunkyPillButton(
                                text = "END POWER",
                                onClick = { onAction("SC_FINISH_POWER", emptyMap()) },
                                containerColor = PicoGold,
                                lipColor = JetInk,
                                contentColor = JetInk,
                                hapticsEnabled = hapticsEnabled,
                                modifier = Modifier.fillMaxWidth()
                            )
                        }
                    }
                }

                "GAME_OVER" -> {
                    item {
                        SecretBannerCard(label = "${pub.str("winningSide")} WIN!", value = pub.str("winReason"))
                        Spacer(Modifier.height(10.dp))
                        pub.mapList("players").forEach { pl ->
                            ArcadePanelCard(
                                containerColor = themeColors.panelBg,
                                cornerRadius = 14.dp,
                                lipHeight = 3.dp,
                                modifier = Modifier.fillMaxWidth().padding(vertical = 3.dp)
                            ) {
                                Text(
                                    text = "${pl.str("name")} — ${pl.str("role")}",
                                    fontFamily = RubikFontFamily,
                                    fontWeight = FontWeight.Black,
                                    color = themeColors.primaryText,
                                    modifier = Modifier.padding(horizontal = 14.dp, vertical = 10.dp)
                                )
                            }
                        }
                    }
                }
            }
        }
    }
}

// =========================================================================
// 3. MYSTERY HEIST (MULTI-PHONE)
// =========================================================================

@OptIn(ExperimentalLayoutApi::class)
@Composable
fun MultiPhoneMysteryHeistView(
    snapshot: UnifiedMultiplayerSnapshot,
    hapticsEnabled: Boolean,
    onAction: (String, Map<String, Any?>) -> Unit
) {
    val pub = snapshot.publicData
    val priv = snapshot.privateData
    val phase = pub.str("phase", "NIGHT_ROLE_REVEAL")
    val roundNumber = pub.longVal("roundNumber", 1)
    val detectiveId = pub.str("detectiveId")
    val detectiveName = pub.str("detectiveName")
    val myRole = priv.str("role")
    val myRoleTitle = priv.str("roleTitle", "Investigator")
    val myClues = priv.strList("clueCards")
    val myMethods = priv.strList("methodCards")
    val secretClue = priv.str("secretClueCard")
    val secretMethod = priv.str("secretMethodCard")
    val thiefPicked = pub.bool("thiefPicked")
    val nightAcked = priv.bool("nightAcked")

    val themeColors = PicoboomTheme.colors
    val audio = LocalPartyAudio.current
    var peekSecret by remember { mutableStateOf(false) }
    var chosenClue by remember(roundNumber) { mutableStateOf(myClues.firstOrNull().orEmpty()) }
    var chosenMethod by remember(roundNumber) { mutableStateOf(myMethods.firstOrNull().orEmpty()) }
    var showAccuseDialog by remember { mutableStateOf(false) }
    var lastMhPhase by remember { mutableStateOf(phase) }
    LaunchedEffect(phase) {
        if (phase != lastMhPhase) {
            lastMhPhase = phase
            when (phase) {
                "DETECTIVE_SET_TILES", "INVESTIGATION_DISCUSSION" -> audio.playSfx(SfxKind.CARD_FLIP)
                "FINAL_WITNESS_STEAL" -> audio.playSfx(SfxKind.TWIST_REVEAL)
                "ROUND_RESULT" -> audio.playSfx(SfxKind.BUZZER_BOOM)
                "GAME_OVER" -> audio.playSfx(SfxKind.WIN_FANFARE)
            }
        }
    }

    val peekBannerBg = if (peekSecret) PicoGold else themeColors.panelBg
    Column(
        modifier = Modifier.fillMaxSize(),
        horizontalAlignment = Alignment.CenterHorizontally
    ) {
        DeepGameMascot(
            kind = MascotKind.HEIST_FOX,
            mood = when (phase) {
                "GAME_OVER" -> MascotMood.CELEBRATING
                "FINAL_WITNESS_STEAL" -> MascotMood.ALERT
                else -> MascotMood.WARM
            },
            size = 56.dp,
            animate = true
        )
        Spacer(Modifier.height(6.dp))
        ArcadePanelCard(
            onClick = {
                audio.playSfx(SfxKind.CARD_FLIP)
                peekSecret = !peekSecret
            },
            containerColor = peekBannerBg,
            cornerRadius = 16.dp,
            lipHeight = 4.dp,
            hapticsEnabled = hapticsEnabled,
            modifier = Modifier.fillMaxWidth()
        ) {
            Row(
                modifier = Modifier.fillMaxWidth().padding(horizontal = 14.dp, vertical = 10.dp),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Column(modifier = Modifier.weight(1f)) {
                    Text(
                        text = if (peekSecret) "ROLE: $myRoleTitle" else "TAP TO PEEK SECRET ROLE • R$roundNumber",
                        fontFamily = RubikFontFamily,
                        fontWeight = FontWeight.Black,
                        fontSize = 14.sp,
                        color = picoboomForegroundOn(peekBannerBg, themeColors.isDark)
                    )
                    if (peekSecret && secretClue.isNotBlank()) {
                        Text(
                            text = "Solution: $secretClue + $secretMethod (${priv.str("thiefName")})",
                            fontFamily = NunitoFontFamily,
                            fontWeight = FontWeight.Bold,
                            fontSize = 12.sp,
                            color = picoboomSubtitleOn(peekBannerBg, themeColors.isDark)
                        )
                    }
                }
                StickerIcon(
                    kind = if (peekSecret) StickerIconKind.EYE_HIDE else StickerIconKind.EYE_PEEK,
                    size = 22.dp,
                    contentDescription = "Toggle role"
                )
            }
        }

        Spacer(Modifier.height(10.dp))

        LazyColumn(
            modifier = Modifier.weight(1f).fillMaxWidth(),
            verticalArrangement = Arrangement.spacedBy(10.dp)
        ) {
            when (phase) {
                "NIGHT_ROLE_REVEAL" -> {
                    item {
                        SecretBannerCard(label = "YOUR NIGHT ROLE", value = myRoleTitle)
                        Spacer(Modifier.height(10.dp))
                        if (myRole == "MASTER_THIEF" && !thiefPicked) {
                            Text("PICK SECRET CLUE:", fontFamily = RubikFontFamily, fontWeight = FontWeight.Black, color = themeColors.primaryText)
                            FlowRow(horizontalArrangement = Arrangement.spacedBy(6.dp), verticalArrangement = Arrangement.spacedBy(6.dp)) {
                                myClues.forEach { c ->
                                    SelectableChip(c, c == chosenClue) { chosenClue = c }
                                }
                            }
                            Spacer(Modifier.height(8.dp))
                            Text("PICK SECRET METHOD:", fontFamily = RubikFontFamily, fontWeight = FontWeight.Black, color = themeColors.primaryText)
                            FlowRow(horizontalArrangement = Arrangement.spacedBy(6.dp), verticalArrangement = Arrangement.spacedBy(6.dp)) {
                                myMethods.forEach { m ->
                                    SelectableChip(m, m == chosenMethod) { chosenMethod = m }
                                }
                            }
                            Spacer(Modifier.height(12.dp))
                            ChunkyPillButton(
                                text = "LOCK HEIST SOLUTION",
                                onClick = {
                                    onAction("MH_THIEF_PICK", mapOf("clue" to chosenClue, "method" to chosenMethod))
                                },
                                enabled = chosenClue.isNotBlank() && chosenMethod.isNotBlank(),
                                containerColor = PicoMagenta,
                                lipColor = JetInk,
                                hapticsEnabled = hapticsEnabled,
                                modifier = Modifier.fillMaxWidth()
                            )
                        } else if (!nightAcked) {
                            ChunkyPillButton(
                                text = "READY FOR INVESTIGATION",
                                onClick = { onAction("MH_NIGHT_ACK", emptyMap()) },
                                containerColor = PicoLime,
                                lipColor = JetInk,
                                hapticsEnabled = hapticsEnabled,
                                modifier = Modifier.fillMaxWidth()
                            )
                        } else {
                            val acks = pub.strList("nightAckIds").size
                            val total = pub.mapList("players").size
                            WaitingCard("READY ($acks / $total)", "Waiting for Thief & players...")
                        }
                        if (snapshot.isHost && thiefPicked) {
                            TextButton(onClick = { onAction("MH_FORCE_TILES", emptyMap()) }, modifier = Modifier.fillMaxWidth()) {
                                Text(
                                    "Continue to Forensics Tiles",
                                    color = if (themeColors.isDark) PicoTeal else PicoCobalt,
                                    fontFamily = RubikFontFamily,
                                    fontWeight = FontWeight.Black
                                )
                            }
                        }
                    }
                }

                "DETECTIVE_SET_TILES" -> {
                    val isDetective = snapshot.myPlayerId == detectiveId
                    item {
                        Text(
                            text = if (isDetective) "SET FORENSICS CLUE MARKERS (SILENTLY)" else "$detectiveName IS SETTING CLUE TILES...",
                            fontFamily = RubikFontFamily,
                            fontWeight = FontWeight.Black,
                            fontSize = 16.sp,
                            color = themeColors.primaryText
                        )
                    }
                    items(pub.mapList("activeTiles"), key = { it.str("id") }) { tile ->
                        ForensicsTileCard(
                            tile = tile,
                            interactive = isDetective || snapshot.isHost,
                            onSelectOption = { optIdx ->
                                onAction("MH_SET_TILE", mapOf("tileId" to tile.str("id"), "optionIndex" to optIdx))
                            }
                        )
                    }
                    if (isDetective || snapshot.isHost) {
                        item {
                            ChunkyPillButton(
                                text = "OPEN DISCUSSION",
                                onClick = { onAction("MH_FINISH_TILES", emptyMap()) },
                                containerColor = PicoLime,
                                lipColor = JetInk,
                                hapticsEnabled = hapticsEnabled,
                                modifier = Modifier.fillMaxWidth()
                            )
                        }
                    }
                }

                "INVESTIGATION_DISCUSSION" -> {
                    item {
                        Text("FORENSICS BOARD", fontFamily = RubikFontFamily, fontWeight = FontWeight.Black, fontSize = 16.sp, color = themeColors.primaryText)
                    }
                    items(pub.mapList("activeTiles"), key = { it.str("id") }) { tile ->
                        ForensicsTileCard(tile = tile, interactive = false, onSelectOption = {})
                    }
                    item {
                        Spacer(Modifier.height(6.dp))
                        Text("SUSPECT TABLE", fontFamily = RubikFontFamily, fontWeight = FontWeight.Black, fontSize = 16.sp, color = themeColors.primaryText)
                    }
                    items(pub.mapList("players").filter { !it.bool("isDetective") }, key = { it.str("uid") }) { hp ->
                        ArcadePanelCard(
                            containerColor = themeColors.panelBg,
                            cornerRadius = 16.dp,
                            lipHeight = 4.dp,
                            modifier = Modifier.fillMaxWidth()
                        ) {
                            Column(modifier = Modifier.fillMaxWidth().padding(12.dp)) {
                                Text(
                                    text = "${hp.str("name")} ${if (hp.bool("hasBadge")) "• BADGE" else "• USED BADGE"}",
                                    fontFamily = RubikFontFamily,
                                    fontWeight = FontWeight.Black,
                                    fontSize = 15.sp,
                                    color = themeColors.primaryText
                                )
                                Text(
                                    text = "Clues: ${hp.strList("clueCards").joinToString()}",
                                    fontFamily = NunitoFontFamily,
                                    fontWeight = FontWeight.Bold,
                                    fontSize = 12.sp,
                                    color = themeColors.secondaryText
                                )
                                Text(
                                    text = "Methods: ${hp.strList("methodCards").joinToString()}",
                                    fontFamily = NunitoFontFamily,
                                    fontWeight = FontWeight.Bold,
                                    fontSize = 12.sp,
                                    color = themeColors.primaryText.copy(alpha = 0.85f)
                                )
                            }
                        }
                    }
                    item {
                        if (priv.bool("hasBadge") && snapshot.myPlayerId != detectiveId) {
                            ChunkyPillButton(
                                text = "MAKE ACCUSATION (BADGE)",
                                onClick = { showAccuseDialog = true },
                                containerColor = PicoGold,
                                lipColor = JetInk,
                                contentColor = JetInk,
                                hapticsEnabled = hapticsEnabled,
                                modifier = Modifier.fillMaxWidth()
                            )
                        }
                        if (snapshot.myPlayerId == detectiveId || snapshot.isHost) {
                            Spacer(Modifier.height(8.dp))
                            ChunkyPillButton(
                                text = "NEXT ROUND",
                                onClick = { onAction("MH_NEXT_ROUND", emptyMap()) },
                                containerColor = PicoCobalt,
                                lipColor = JetInk,
                                hapticsEnabled = hapticsEnabled,
                                modifier = Modifier.fillMaxWidth()
                            )
                        }
                    }
                }

                "FINAL_WITNESS_STEAL" -> {
                    item {
                        SecretBannerCard(
                            label = "CLUE SOLVED! WITNESS STEAL!",
                            value = if (myRole == "MASTER_THIEF") "Guess who the Witness is to steal the win!" else "Thief gets one final guess at the Witness..."
                        )
                    }
                    if (myRole == "MASTER_THIEF" || snapshot.isHost) {
                        items(pub.mapList("players").filter { !it.bool("isDetective") }, key = { it.str("uid") }) { pl ->
                            ChunkyPillButton(
                                text = "WITNESS: ${pl.str("name")}",
                                onClick = { onAction("MH_WITNESS_STEAL", mapOf("guessedId" to pl.str("uid"))) },
                                containerColor = PicoMagenta,
                                lipColor = JetInk,
                                hapticsEnabled = hapticsEnabled,
                                modifier = Modifier.fillMaxWidth()
                            )
                        }
                    }
                }

                "ROUND_RESULT" -> {
                    item {
                        WaitingCard("ROUND $roundNumber COMPLETE", pub.str("winReason").ifBlank { "No team solved yet." })
                        Spacer(Modifier.height(10.dp))
                        ChunkyPillButton(
                            text = "START ROUND ${roundNumber + 1}",
                            onClick = { onAction("MH_NEXT_ROUND", emptyMap()) },
                            containerColor = PicoGold,
                            lipColor = JetInk,
                            contentColor = JetInk,
                            hapticsEnabled = hapticsEnabled,
                            modifier = Modifier.fillMaxWidth()
                        )
                    }
                }

                "GAME_OVER" -> {
                    item {
                        SecretBannerCard(label = "${pub.str("winningSide")} WIN!", value = pub.str("winReason"))
                        Spacer(Modifier.height(8.dp))
                        Text(
                            text = "Solution: ${pub.str("secretClueCard")} + ${pub.str("secretMethodCard")}",
                            fontFamily = RubikFontFamily,
                            fontWeight = FontWeight.Black,
                            color = themeColors.primaryText
                        )
                        Spacer(Modifier.height(8.dp))
                        pub.mapList("players").forEach { pl ->
                            ArcadePanelCard(
                                containerColor = themeColors.panelBg,
                                cornerRadius = 14.dp,
                                lipHeight = 3.dp,
                                modifier = Modifier.fillMaxWidth().padding(vertical = 3.dp)
                            ) {
                                Text(
                                    text = "${pl.str("name")} — ${pl.str("revealedRole")}",
                                    fontFamily = NunitoFontFamily,
                                    fontWeight = FontWeight.Bold,
                                    color = themeColors.primaryText,
                                    modifier = Modifier.padding(horizontal = 14.dp, vertical = 10.dp)
                                )
                            }
                        }
                    }
                }
            }
        }
    }

    if (showAccuseDialog) {
        val suspects = pub.mapList("players").filter { !it.bool("isDetective") }
        var suspectIdx by remember { mutableStateOf(0) }
        val activeSuspect = suspects.getOrNull(suspectIdx)
        val suspectClues = activeSuspect?.strList("clueCards").orEmpty()
        val suspectMethods = activeSuspect?.strList("methodCards").orEmpty()
        var pickedClue by remember(suspectIdx) { mutableStateOf(suspectClues.firstOrNull().orEmpty()) }
        var pickedMethod by remember(suspectIdx) { mutableStateOf(suspectMethods.firstOrNull().orEmpty()) }

        PicoboomActionModal(
            title = "OFFICIAL ACCUSATION",
            subtitle = "Pick the suspect, clue card, and method card.",
            headerColor = PicoMagenta,
            iconKind = StickerIconKind.DETECTIVE_HAT,
            primaryLabel = "Accuse!",
            primaryButtonColor = PicoMagenta,
            primaryButtonContentColor = PureWhite,
            onPrimaryClick = {
                showAccuseDialog = false
                if (activeSuspect != null) {
                    onAction(
                        "MH_ACCUSE",
                        mapOf("suspectId" to activeSuspect.str("uid"), "clue" to pickedClue, "method" to pickedMethod)
                    )
                }
            },
            dismissLabel = "Cancel",
            onDismiss = { showAccuseDialog = false },
            hapticsEnabled = hapticsEnabled,
            bodyContent = {
                Row(horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                    suspects.forEachIndexed { idx, s ->
                        SelectableChip(s.str("name"), idx == suspectIdx) { suspectIdx = idx }
                    }
                }
                Text("Clue:", fontFamily = RubikFontFamily, fontWeight = FontWeight.Black, color = themeColors.primaryText, fontSize = 12.sp)
                FlowRow(horizontalArrangement = Arrangement.spacedBy(4.dp)) {
                    suspectClues.forEach { c -> SelectableChip(c, c == pickedClue) { pickedClue = c } }
                }
                Text("Method:", fontFamily = RubikFontFamily, fontWeight = FontWeight.Black, color = themeColors.primaryText, fontSize = 12.sp)
                FlowRow(horizontalArrangement = Arrangement.spacedBy(4.dp)) {
                    suspectMethods.forEach { m -> SelectableChip(m, m == pickedMethod) { pickedMethod = m } }
                }
            }
        )
    }
}

@OptIn(ExperimentalLayoutApi::class)
@Composable
private fun ForensicsTileCard(
    tile: Map<String, Any?>,
    interactive: Boolean,
    onSelectOption: (Int) -> Unit
) {
    val themeColors = PicoboomTheme.colors
    val chosenIdx = tile.longVal("chosenOptionIndex", -1L).toInt()
    val options = tile.strList("options")
    ArcadePanelCard(
        containerColor = PicoTeal,
        cornerRadius = 16.dp,
        lipHeight = 4.dp,
        modifier = Modifier.fillMaxWidth()
    ) {
        Column(modifier = Modifier.fillMaxWidth().padding(12.dp)) {
            Text(tile.str("title"), fontFamily = RubikFontFamily, fontWeight = FontWeight.Black, fontSize = 14.sp, color = JetInk)
            Spacer(Modifier.height(6.dp))
            FlowRow(horizontalArrangement = Arrangement.spacedBy(6.dp), verticalArrangement = Arrangement.spacedBy(6.dp)) {
                options.forEachIndexed { idx, opt ->
                    val selected = idx == chosenIdx
                    val optBg = if (selected) PicoGold else themeColors.panelBg
                    Surface(
                        onClick = { if (interactive) onSelectOption(idx) },
                        enabled = interactive,
                        shape = RoundedCornerShape(50),
                        color = optBg,
                        border = BorderStroke(if (selected) 3.dp else 2.dp, themeColors.borderInk),
                        modifier = Modifier.heightIn(min = 48.dp)
                    ) {
                        Box(contentAlignment = Alignment.Center, modifier = Modifier.padding(horizontal = 12.dp, vertical = 8.dp)) {
                            Text(
                                text = opt,
                                fontFamily = NunitoFontFamily,
                                fontWeight = FontWeight.Bold,
                                fontSize = 12.sp,
                                color = picoboomForegroundOn(optBg, themeColors.isDark)
                            )
                        }
                    }
                }
            }
        }
    }
}

// =========================================================================
// SHARED MULTI-PHONE UI HELPERS
// =========================================================================

@Composable
internal fun WaitingCard(title: String, subtitle: String) {
    val themeColors = PicoboomTheme.colors
    ArcadePanelCard(
        containerColor = themeColors.panelBg,
        cornerRadius = 22.dp,
        lipHeight = 5.dp,
        modifier = Modifier.fillMaxWidth()
    ) {
        Column(
            modifier = Modifier.fillMaxWidth().padding(22.dp),
            horizontalAlignment = Alignment.CenterHorizontally
        ) {
            Text(
                text = title,
                fontFamily = RubikFontFamily,
                fontWeight = FontWeight.Black,
                fontSize = 20.sp,
                color = themeColors.primaryText,
                textAlign = TextAlign.Center
            )
            if (subtitle.isNotBlank()) {
                Spacer(Modifier.height(6.dp))
                Text(
                    text = subtitle,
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

@Composable
internal fun SecretBannerCard(label: String, value: String) {
    ArcadePanelCard(
        containerColor = PicoGold,
        cornerRadius = 22.dp,
        lipHeight = 5.dp,
        modifier = Modifier.fillMaxWidth()
    ) {
        Column(
            modifier = Modifier.fillMaxWidth().padding(18.dp),
            horizontalAlignment = Alignment.CenterHorizontally
        ) {
            Text(label, fontFamily = NunitoFontFamily, fontWeight = FontWeight.Bold, fontSize = 12.sp, color = JetInk.copy(alpha = 0.8f))
            Spacer(Modifier.height(4.dp))
            Text(value, fontFamily = RubikFontFamily, fontWeight = FontWeight.Black, fontSize = 24.sp, color = JetInk, textAlign = TextAlign.Center)
        }
    }
}

@Composable
internal fun ScoreChip(label: String, color: Color) {
    val themeColors = PicoboomTheme.colors
    Surface(
        shape = RoundedCornerShape(50),
        color = color,
        border = BorderStroke(2.dp, themeColors.borderInk)
    ) {
        Text(
            text = label,
            fontFamily = RubikFontFamily,
            fontWeight = FontWeight.Black,
            fontSize = 12.sp,
            color = picoboomForegroundOn(color, themeColors.isDark),
            modifier = Modifier.padding(horizontal = 10.dp, vertical = 5.dp)
        )
    }
}

@Composable
internal fun SelectableChip(text: String, selected: Boolean, onClick: () -> Unit) {
    val themeColors = PicoboomTheme.colors
    val chipBg = if (selected) PicoGold else themeColors.panelBg
    Surface(
        onClick = onClick,
        shape = RoundedCornerShape(50),
        color = chipBg,
        border = BorderStroke(if (selected) 3.dp else 2.dp, themeColors.borderInk),
        modifier = Modifier.heightIn(min = 48.dp)
    ) {
        Box(contentAlignment = Alignment.Center, modifier = Modifier.padding(horizontal = 14.dp, vertical = 8.dp)) {
            Text(
                text = text,
                fontFamily = RubikFontFamily,
                fontWeight = FontWeight.Black,
                fontSize = 13.sp,
                color = picoboomForegroundOn(chipBg, themeColors.isDark)
            )
        }
    }
}

@Composable
internal fun mpFieldColors() = arcadeFieldColors()
