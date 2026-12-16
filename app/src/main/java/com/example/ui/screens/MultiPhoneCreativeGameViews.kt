package com.example.ui.screens

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.gestures.detectDragGestures
import androidx.compose.foundation.gestures.detectTapGestures
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ExperimentalLayoutApi
import androidx.compose.foundation.layout.FlowRow
import androidx.compose.foundation.layout.IntrinsicSize
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.aspectRatio
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import com.example.ui.components.PicoboomActionModal
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateListOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.StrokeJoin
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.input.pointer.pointerInput
import androidx.compose.ui.layout.onSizeChanged
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.IntSize
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.audio.LocalPartyAudio
import com.example.audio.SfxKind
import com.example.multiplayer.MultiPhoneProjectionEngine
import com.example.multiplayer.UnifiedMultiplayerSnapshot
import com.example.ui.components.ArcadePanelCard
import com.example.ui.components.ChunkyPillButton
import com.example.ui.components.DeepGameMascot
import com.example.ui.components.DoubleOutlinedStickerText
import com.example.ui.components.MascotKind
import com.example.ui.components.MascotMood
import com.example.ui.components.StickerIcon
import com.example.ui.components.StickerIconButton
import com.example.ui.components.StickerIconKind
import com.example.ui.theme.JetInk
import com.example.ui.theme.NunitoFontFamily
import com.example.ui.theme.PicoCobalt
import com.example.ui.theme.PicoGold
import com.example.ui.theme.PicoLime
import com.example.ui.theme.PicoMagenta
import com.example.ui.theme.PicoMagentaLip
import com.example.ui.theme.PicoTeal
import com.example.ui.theme.PicoViolet
import com.example.ui.theme.PicoVioletLip
import com.example.ui.theme.PicoboomTheme
import com.example.ui.theme.PureWhite
import com.example.ui.theme.RubikFontFamily
import com.example.ui.theme.picoboomForegroundOn
import com.example.ui.theme.picoboomSubtitleOn
import com.example.viewmodel.DrawStroke
import kotlin.math.PI
import kotlin.math.atan2
import kotlin.math.cos
import kotlin.math.roundToInt
import kotlin.math.sin

// =========================================================================
// 4. DECRYPTO (MULTI-PHONE)
// =========================================================================

@Composable
fun MultiPhoneDecryptoView(
    snapshot: UnifiedMultiplayerSnapshot,
    hapticsEnabled: Boolean,
    onAction: (String, Map<String, Any?>) -> Unit
) {
    val pub = snapshot.publicData
    val priv = snapshot.privateData
    val phase = pub.str("phase", "ENCRYPTOR_WRITE_CLUES")
    val roundNumber = pub.longVal("roundNumber", 1)
    val activeTeam = pub.str("activeTurnTeam", "WHITE")
    val myTeam = priv.str("myTeam", "WHITE")
    val myKeywords = priv.strList("myKeywords")
    val isEncryptor = priv.bool("isEncryptor", false)
    val secretCode = priv.longList("secretCode")
    val currentClues = pub.strList("currentClues")

    var c1 by remember(roundNumber, activeTeam) { mutableStateOf("") }
    var c2 by remember(roundNumber, activeTeam) { mutableStateOf("") }
    var c3 by remember(roundNumber, activeTeam) { mutableStateOf("") }
    val digits = remember(roundNumber, activeTeam, phase) { mutableStateListOf<Int>() }
    val themeColors = PicoboomTheme.colors
    val audio = LocalPartyAudio.current
    var lastDcPhase by remember { mutableStateOf(phase) }
    LaunchedEffect(phase) {
        if (phase != lastDcPhase) {
            lastDcPhase = phase
            when (phase) {
                "OPPONENT_INTERCEPT_GUESS", "TEAM_DECRYPT_GUESS" -> audio.playSfx(SfxKind.CARD_FLIP)
                "ROUND_REVEAL" -> audio.playSfx(SfxKind.TWIST_REVEAL)
                "GAME_OVER" -> audio.playSfx(SfxKind.WIN_FANFARE)
            }
        }
    }

    LazyColumn(
        modifier = Modifier.fillMaxSize(),
        verticalArrangement = Arrangement.spacedBy(10.dp),
        horizontalAlignment = Alignment.CenterHorizontally
    ) {
        item {
            DeepGameMascot(
                kind = MascotKind.CIPHER_BOT,
                mood = when (phase) {
                    "GAME_OVER" -> MascotMood.CELEBRATING
                    "ROUND_REVEAL", "OPPONENT_INTERCEPT_GUESS" -> MascotMood.ALERT
                    else -> MascotMood.WARM
                },
                size = 56.dp,
                animate = true
            )
        }
        item {
            ArcadePanelCard(
                containerColor = themeColors.panelBg,
                cornerRadius = 18.dp,
                lipHeight = 4.dp,
                modifier = Modifier.fillMaxWidth()
            ) {
                Row(modifier = Modifier.fillMaxWidth().padding(12.dp), horizontalArrangement = Arrangement.SpaceEvenly) {
                    ScoreChip("WHITE Int:${pub.longVal("whiteIntercept")} Mis:${pub.longVal("whiteMiscomm")}", PicoCobalt)
                    ScoreChip("BLACK Int:${pub.longVal("blackIntercept")} Mis:${pub.longVal("blackMiscomm")}", PicoMagenta)
                }
            }
        }

        if (myKeywords.size == 4) {
            item {
                ArcadePanelCard(
                    containerColor = themeColors.panelBg,
                    cornerRadius = 18.dp,
                    lipHeight = 4.dp,
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Column(modifier = Modifier.fillMaxWidth().padding(12.dp)) {
                        Text(
                            text = "YOUR TEAM ($myTeam) KEYWORDS",
                            fontFamily = RubikFontFamily,
                            fontWeight = FontWeight.Black,
                            fontSize = 12.sp,
                            color = themeColors.primaryText
                        )
                        Spacer(Modifier.height(6.dp))
                        Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                            myKeywords.forEachIndexed { idx, kw ->
                                Surface(
                                    shape = RoundedCornerShape(12.dp),
                                    color = PicoTeal,
                                    border = BorderStroke(2.dp, themeColors.borderInk),
                                    modifier = Modifier.weight(1f)
                                ) {
                                    Column(
                                        modifier = Modifier.padding(vertical = 8.dp, horizontal = 4.dp),
                                        horizontalAlignment = Alignment.CenterHorizontally
                                    ) {
                                        Text("${idx + 1}", fontFamily = RubikFontFamily, fontWeight = FontWeight.Black, fontSize = 12.sp, color = JetInk)
                                        Text(kw, fontFamily = NunitoFontFamily, fontWeight = FontWeight.Bold, fontSize = 12.sp, color = JetInk, textAlign = TextAlign.Center)
                                    }
                                }
                            }
                        }
                    }
                }
            }
        }

        when (phase) {
            "TEAM_PRIVACY_PEEK", "ENCRYPTOR_PRIVACY", "ENCRYPTOR_WRITE_CLUES" -> {
                item {
                    if (isEncryptor && secretCode.size == 3) {
                        SecretBannerCard("SECRET CODE TO ENCRYPT", secretCode.joinToString(" - "))
                        Spacer(Modifier.height(10.dp))
                        OutlinedTextField(value = c1, onValueChange = { c1 = it.take(24) }, label = { Text("Clue for #${secretCode[0]}") }, singleLine = true, colors = mpFieldColors(), modifier = Modifier.fillMaxWidth())
                        Spacer(Modifier.height(6.dp))
                        OutlinedTextField(value = c2, onValueChange = { c2 = it.take(24) }, label = { Text("Clue for #${secretCode[1]}") }, singleLine = true, colors = mpFieldColors(), modifier = Modifier.fillMaxWidth())
                        Spacer(Modifier.height(6.dp))
                        OutlinedTextField(value = c3, onValueChange = { c3 = it.take(24) }, label = { Text("Clue for #${secretCode[2]}") }, singleLine = true, colors = mpFieldColors(), modifier = Modifier.fillMaxWidth())
                        Spacer(Modifier.height(10.dp))
                        ChunkyPillButton(
                            text = "SEND 3 CLUES",
                            onClick = { onAction("DC_SUBMIT_CLUES", mapOf("clue1" to c1, "clue2" to c2, "clue3" to c3)) },
                            enabled = c1.isNotBlank() && c2.isNotBlank() && c3.isNotBlank(),
                            containerColor = PicoLime,
                            lipColor = themeColors.borderInk,
                            contentColor = JetInk,
                            hapticsEnabled = hapticsEnabled,
                            modifier = Modifier.fillMaxWidth()
                        )
                    } else {
                        WaitingCard("$activeTeam ENCRYPTOR IS WRITING...", "Round $roundNumber • Stand by for clues")
                    }
                }
            }

            "OPPONENT_INTERCEPT_PRIVACY", "OPPONENT_INTERCEPT_GUESS" -> {
                val isOpposing = myTeam != activeTeam
                item {
                    SecretBannerCard("CLUES FOR $activeTeam", currentClues.joinToString("  •  "))
                    Spacer(Modifier.height(10.dp))
                    if (isOpposing || snapshot.isHost) {
                        DigitPickerSection(
                            prompt = "INTERCEPT OPPONENT CODE (3 UNIQUE DIGITS)",
                            digits = digits,
                            submitText = "SUBMIT INTERCEPT",
                            hapticsEnabled = hapticsEnabled,
                            onSubmit = { onAction("DC_SUBMIT_INTERCEPT", mapOf("digits" to digits.toList())) }
                        )
                    } else {
                        WaitingCard("OPPONENTS INTERCEPTING...", "Hold tight while the other team guesses")
                    }
                }
            }

            "TEAM_DECRYPT_PRIVACY", "TEAM_DECRYPT_GUESS" -> {
                val isMyTeamsTurn = myTeam == activeTeam && !isEncryptor
                item {
                    SecretBannerCard("DECRYPT YOUR CODE", currentClues.joinToString("  •  "))
                    Spacer(Modifier.height(10.dp))
                    if (isMyTeamsTurn || snapshot.isHost) {
                        DigitPickerSection(
                            prompt = "SELECT 3 DIGITS FOR YOUR TEAM CODE",
                            digits = digits,
                            submitText = "LOCK DECRYPT",
                            hapticsEnabled = hapticsEnabled,
                            onSubmit = { onAction("DC_SUBMIT_DECRYPT", mapOf("digits" to digits.toList())) }
                        )
                    } else {
                        WaitingCard("$activeTeam IS DECRYPTING...", "Team is locking in their 3-digit guess")
                    }
                }
            }

            "ROUND_REVEAL", "GAME_OVER" -> {
                val isOver = phase == "GAME_OVER"
                item {
                    SecretBannerCard(
                        label = if (isOver) "${pub.str("winningTeam")} WINS!" else "TRUE CODE",
                        value = pub.longList("revealedCode").joinToString(" - ")
                    )
                    if (isOver) {
                        Spacer(Modifier.height(6.dp))
                        Text(pub.str("winReason"), fontFamily = NunitoFontFamily, fontWeight = FontWeight.Bold, color = themeColors.primaryText)
                    } else {
                        Spacer(Modifier.height(10.dp))
                        ChunkyPillButton(
                            text = "NEXT TURN",
                            onClick = { onAction("DC_NEXT_TURN", emptyMap()) },
                            containerColor = PicoGold,
                            lipColor = themeColors.borderInk,
                            contentColor = JetInk,
                            hapticsEnabled = hapticsEnabled,
                            modifier = Modifier.fillMaxWidth()
                        )
                    }
                }
            }
        }
    }
}

@Composable
private fun DigitPickerSection(
    prompt: String,
    digits: MutableList<Int>,
    submitText: String,
    hapticsEnabled: Boolean,
    onSubmit: () -> Unit
) {
    val themeColors = PicoboomTheme.colors
    Text(prompt, fontFamily = RubikFontFamily, fontWeight = FontWeight.Black, fontSize = 14.sp, color = themeColors.primaryText)
    Spacer(Modifier.height(6.dp))
    Text(
        text = if (digits.isEmpty()) "Tap 3 digits (1–4)" else digits.joinToString(" - "),
        fontFamily = RubikFontFamily,
        fontWeight = FontWeight.Black,
        fontSize = 24.sp,
        color = themeColors.primaryText
    )
    Spacer(Modifier.height(8.dp))
    Row(horizontalArrangement = Arrangement.spacedBy(8.dp), modifier = Modifier.fillMaxWidth()) {
        (1..4).forEach { d ->
            val picked = d in digits
            ChunkyPillButton(
                text = "$d",
                onClick = {
                    if (picked) digits.remove(d)
                    else if (digits.size < 3) digits.add(d)
                },
                containerColor = if (picked) PicoGold else themeColors.panelBg,
                lipColor = themeColors.borderInk,
                contentColor = if (picked) JetInk else themeColors.primaryText,
                height = 54.dp,
                fontSize = 20.sp,
                hapticsEnabled = hapticsEnabled,
                modifier = Modifier.weight(1f)
            )
        }
    }
    Spacer(Modifier.height(10.dp))
    ChunkyPillButton(
        text = submitText,
        onClick = onSubmit,
        enabled = digits.size == 3,
        containerColor = PicoLime,
        lipColor = themeColors.borderInk,
        contentColor = JetInk,
        hapticsEnabled = hapticsEnabled,
        modifier = Modifier.fillMaxWidth()
    )
}

// =========================================================================
// 5. TELESTRATIONS (MULTI-PHONE)
// =========================================================================

@Composable
fun MultiPhoneTelestrationsView(
    snapshot: UnifiedMultiplayerSnapshot,
    hapticsEnabled: Boolean,
    onAction: (String, Map<String, Any?>) -> Unit
) {
    val pub = snapshot.publicData
    val priv = snapshot.privateData
    val phase = pub.str("phase", "DRAWING")
    val roundIdx = pub.longVal("currentRoundIndex")
    val submittedCount = pub.strList("submittedIds").size
    val totalExpected = pub.longVal("totalExpected", 1)
    val alreadySubmitted = priv.bool("alreadySubmitted", false)
    val stepType = priv.str("stepType", "DRAW")
    val promptText = priv.str("promptText")
    val themeColors = PicoboomTheme.colors
    val audio = LocalPartyAudio.current
    var lastTlPhase by remember { mutableStateOf(phase) }
    LaunchedEffect(phase) {
        if (phase != lastTlPhase) {
            lastTlPhase = phase
            when (phase) {
                "REVEAL_CHAINS" -> audio.playSfx(SfxKind.TWIST_REVEAL)
                "FINISHED" -> audio.playSfx(SfxKind.WIN_FANFARE)
                "DRAWING", "GUESSING" -> audio.playSfx(SfxKind.CARD_FLIP)
            }
        }
    }

    if (phase == "REVEAL_CHAINS" || phase == "FINISHED") {
        val chains = pub.mapList("revealChains")
        val chainIdx = pub.longVal("revealChainIndex").toInt().coerceIn(0, (chains.size - 1).coerceAtLeast(0))
        val stepLimit = pub.longVal("revealStepLimit").toInt()
        val chain = chains.getOrNull(chainIdx)
        val steps = chain?.mapList("steps").orEmpty()

        Column(modifier = Modifier.fillMaxSize(), horizontalAlignment = Alignment.CenterHorizontally) {
            DeepGameMascot(
                kind = MascotKind.DOODLE_BRUSH,
                mood = if (phase == "FINISHED") MascotMood.CELEBRATING else MascotMood.WARM,
                size = 54.dp,
                animate = true
            )
            Spacer(Modifier.height(4.dp))
            Text(
                text = "SKETCHBOOK: ${chain?.str("ownerName") ?: "Book"} (${chain?.str("secretPrompt").orEmpty()})",
                fontFamily = RubikFontFamily,
                fontWeight = FontWeight.Black,
                fontSize = 17.sp,
                color = themeColors.primaryText
            )
            Spacer(Modifier.height(8.dp))
            LazyColumn(
                modifier = Modifier.weight(1f).fillMaxWidth(),
                verticalArrangement = Arrangement.spacedBy(10.dp)
            ) {
                items(steps.take(stepLimit + 1).size, key = { idx -> idx }) { idx ->
                    val st = steps[idx]
                    ArcadePanelCard(
                        containerColor = themeColors.panelBg,
                        cornerRadius = 18.dp,
                        lipHeight = 4.dp,
                        modifier = Modifier.fillMaxWidth()
                    ) {
                        Column(modifier = Modifier.fillMaxWidth().padding(12.dp)) {
                            Text(
                                text = "${st.str("authorName")} (${st.str("type")})",
                                fontFamily = RubikFontFamily,
                                fontWeight = FontWeight.Black,
                                fontSize = 13.sp,
                                color = themeColors.primaryText
                            )
                            Spacer(Modifier.height(6.dp))
                            if (st.str("type") == "DRAW") {
                                val decoded = MultiPhoneProjectionEngine.decodeStrokes(st["strokes"])
                                DrawingStrokesViewer(
                                    strokes = decoded,
                                    modifier = Modifier
                                        .fillMaxWidth()
                                        .aspectRatio(1.25f)
                                        .background(PureWhite, RoundedCornerShape(12.dp))
                                        .border(2.dp, themeColors.borderInk, RoundedCornerShape(12.dp))
                                )
                            } else {
                                Text(
                                    text = "\"${st.str("guessText")}\"",
                                    fontFamily = RubikFontFamily,
                                    fontWeight = FontWeight.Black,
                                    fontSize = 22.sp,
                                    color = if (themeColors.isDark) PicoTeal else PicoCobalt
                                )
                            }
                        }
                    }
                }
            }
            Spacer(Modifier.height(10.dp))
            if (phase != "FINISHED") {
                ChunkyPillButton(
                    text = "REVEAL NEXT STEP",
                    onClick = { onAction("TL_ADVANCE_REVEAL", emptyMap()) },
                    containerColor = PicoGold,
                    lipColor = themeColors.borderInk,
                    contentColor = JetInk,
                    hapticsEnabled = hapticsEnabled,
                    modifier = Modifier.fillMaxWidth()
                )
            }
        }
        return
    }

    if (alreadySubmitted) {
        Column(
            modifier = Modifier.fillMaxSize(),
            horizontalAlignment = Alignment.CenterHorizontally,
            verticalArrangement = Arrangement.Center
        ) {
            DeepGameMascot(kind = MascotKind.DOODLE_BRUSH, mood = MascotMood.WARM, size = 68.dp, animate = true)
            Spacer(Modifier.height(10.dp))
            WaitingCard(
                title = "SENT! ($submittedCount / $totalExpected DONE)",
                subtitle = "Waiting for everyone else to finish round ${roundIdx + 1}"
            )
        }
        return
    }

    if (stepType == "DRAW") {
        val completedStrokes = remember(roundIdx, promptText) { mutableStateListOf<DrawStroke>() }
        val currentPoints = remember { mutableStateListOf<Pair<Float, Float>>() }
        var canvasSize by remember { mutableStateOf(IntSize(1, 1)) }
        var selectedColor by remember { mutableStateOf(0xFF0A0A0CL) }
        var showClearConfirm by remember { mutableStateOf(false) }

        Column(modifier = Modifier.fillMaxSize()) {
            SecretBannerCard(label = "DRAW THIS SECRET", value = promptText)
            Spacer(Modifier.height(8.dp))
            Surface(
                shape = RoundedCornerShape(22.dp),
                color = PureWhite,
                border = BorderStroke(3.dp, themeColors.borderInk),
                modifier = Modifier
                    .weight(1f)
                    .fillMaxWidth()
            ) {
                val strokePath = remember { Path() }
                Canvas(
                    modifier = Modifier
                        .fillMaxSize()
                        .onSizeChanged { canvasSize = it }
                        .pointerInput(selectedColor) {
                            detectDragGestures(
                                onDragStart = { offset ->
                                    val w = canvasSize.width.coerceAtLeast(1).toFloat()
                                    val h = canvasSize.height.coerceAtLeast(1).toFloat()
                                    currentPoints.clear()
                                    currentPoints.add((offset.x / w).coerceIn(0f, 1f) to (offset.y / h).coerceIn(0f, 1f))
                                },
                                onDrag = { change, _ ->
                                    change.consume()
                                    val w = canvasSize.width.coerceAtLeast(1).toFloat()
                                    val h = canvasSize.height.coerceAtLeast(1).toFloat()
                                    currentPoints.add((change.position.x / w).coerceIn(0f, 1f) to (change.position.y / h).coerceIn(0f, 1f))
                                },
                                onDragEnd = {
                                    if (currentPoints.isNotEmpty()) {
                                        completedStrokes.add(DrawStroke(selectedColor, 11f, currentPoints.toList()))
                                        currentPoints.clear()
                                    }
                                }
                            )
                        }
                ) {
                    val all = completedStrokes.toList() + if (currentPoints.isNotEmpty()) {
                        listOf(DrawStroke(selectedColor, 11f, currentPoints.toList()))
                    } else emptyList()
                    all.forEach { st ->
                        if (st.points.size == 1) {
                            drawCircle(Color(st.colorArgb), st.strokeWidth * 0.5f, Offset(st.points[0].first * size.width, st.points[0].second * size.height))
                        } else if (st.points.size > 1) {
                            strokePath.reset()
                            strokePath.moveTo(st.points[0].first * size.width, st.points[0].second * size.height)
                            for (i in 1 until st.points.size) {
                                strokePath.lineTo(st.points[i].first * size.width, st.points[i].second * size.height)
                            }
                            drawPath(strokePath, Color(st.colorArgb), style = Stroke(st.strokeWidth, cap = StrokeCap.Round, join = StrokeJoin.Round))
                        }
                    }
                }
            }
            Spacer(Modifier.height(8.dp))
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Row(horizontalArrangement = Arrangement.spacedBy(4.dp), verticalAlignment = Alignment.CenterVertically) {
                    listOf(0xFF0A0A0CL to JetInk, 0xFF0066FFL to PicoCobalt, 0xFFFF0055L to PicoMagenta, 0xFF39E600L to PicoLime).forEach { (argb, col) ->
                        val active = argb == selectedColor
                        Surface(
                            onClick = { selectedColor = argb },
                            shape = CircleShape,
                            color = Color.Transparent,
                            modifier = Modifier.size(48.dp)
                        ) {
                            Box(contentAlignment = Alignment.Center) {
                                Surface(
                                    shape = CircleShape,
                                    color = col,
                                    border = BorderStroke(if (active) 3.5.dp else 2.dp, if (active) PicoGold else themeColors.borderInk),
                                    modifier = Modifier.size(36.dp)
                                ) {
                                    if (active) {
                                        Box(contentAlignment = Alignment.Center) {
                                            StickerIcon(
                                                kind = StickerIconKind.CHECK_YES,
                                                size = 18.dp,
                                                contentDescription = "Selected color"
                                            )
                                        }
                                    }
                                }
                            }
                        }
                    }
                }
                Row(horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                    StickerIconButton(
                        iconKind = StickerIconKind.UNDO_ARROW,
                        contentDescription = "Undo",
                        onClick = { if (completedStrokes.isNotEmpty()) completedStrokes.removeAt(completedStrokes.lastIndex) },
                        containerColor = themeColors.panelBg,
                        size = 48.dp,
                        hapticsEnabled = hapticsEnabled
                    )
                    StickerIconButton(
                        iconKind = StickerIconKind.TRASH_DELETE,
                        contentDescription = "Clear",
                        onClick = { if (completedStrokes.isNotEmpty()) showClearConfirm = true },
                        containerColor = PicoMagenta,
                        size = 48.dp,
                        hapticsEnabled = hapticsEnabled
                    )
                }
            }
            Spacer(Modifier.height(6.dp))
            ChunkyPillButton(
                text = "SUBMIT DRAWING",
                onClick = {
                    val encoded = MultiPhoneProjectionEngine.encodeStrokes(completedStrokes.toList())
                    onAction("TL_SUBMIT_DRAWING", mapOf("strokes" to encoded))
                },
                containerColor = PicoLime,
                lipColor = themeColors.borderInk,
                contentColor = JetInk,
                hapticsEnabled = hapticsEnabled,
                modifier = Modifier.fillMaxWidth()
            )
        }
        if (showClearConfirm) {
            PicoboomActionModal(
                title = "CLEAR DRAWING?",
                subtitle = "Erase all strokes from the canvas?",
                headerColor = PicoMagenta,
                iconKind = StickerIconKind.TRASH_DELETE,
                primaryLabel = "Clear Canvas",
                primaryButtonColor = PicoMagenta,
                primaryButtonContentColor = PureWhite,
                onPrimaryClick = {
                    completedStrokes.clear()
                    showClearConfirm = false
                },
                dismissLabel = "Keep Drawing",
                onDismiss = { showClearConfirm = false },
                hapticsEnabled = hapticsEnabled
            )
        }
    } else {
        val incoming = remember(roundIdx, snapshot.stateSeq) {
            MultiPhoneProjectionEngine.decodeStrokes(priv["incomingStrokes"])
        }
        var guessText by remember(roundIdx) { mutableStateOf("") }
        Column(modifier = Modifier.fillMaxSize()) {
            Text("GUESS WHAT THIS DRAWING IS!", fontFamily = RubikFontFamily, fontWeight = FontWeight.Black, fontSize = 18.sp, color = themeColors.primaryText)
            Spacer(Modifier.height(8.dp))
            Surface(shape = RoundedCornerShape(22.dp), color = PureWhite, border = BorderStroke(3.dp, themeColors.borderInk), modifier = Modifier.weight(1f).fillMaxWidth()) {
                DrawingStrokesViewer(strokes = incoming, modifier = Modifier.fillMaxSize())
            }
            Spacer(Modifier.height(10.dp))
            OutlinedTextField(
                value = guessText,
                onValueChange = { guessText = it.take(40) },
                label = { Text("Your Guess") },
                singleLine = true,
                colors = mpFieldColors(),
                modifier = Modifier.fillMaxWidth()
            )
            Spacer(Modifier.height(8.dp))
            ChunkyPillButton(
                text = "SUBMIT GUESS",
                onClick = { onAction("TL_SUBMIT_GUESS", mapOf("guess" to guessText)) },
                enabled = guessText.isNotBlank(),
                containerColor = PicoLime,
                lipColor = themeColors.borderInk,
                contentColor = JetInk,
                hapticsEnabled = hapticsEnabled,
                modifier = Modifier.fillMaxWidth()
            )
        }
    }
}

// =========================================================================
// 6. SO CLOVER! (MULTI-PHONE)
// =========================================================================

@OptIn(ExperimentalLayoutApi::class)
@Composable
fun MultiPhoneSoCloverView(
    snapshot: UnifiedMultiplayerSnapshot,
    hapticsEnabled: Boolean,
    onAction: (String, Map<String, Any?>) -> Unit
) {
    val pub = snapshot.publicData
    val priv = snapshot.privateData
    val phase = pub.str("phase", "ENTER_CLUES")
    val roundNumber = pub.longVal("roundNumber", 1)
    val score = pub.longVal("totalScore", 0)
    val writerName = pub.str("writerName", "Writer")
    val isWriter = priv.bool("isWriter", false)
    val cardsById = pub.mapList("cards").associateBy { it.str("id") }

    var c0 by remember(roundNumber) { mutableStateOf("") }
    var c1 by remember(roundNumber) { mutableStateOf("") }
    var c2 by remember(roundNumber) { mutableStateOf("") }
    var c3 by remember(roundNumber) { mutableStateOf("") }
    var selectedTrayId by remember(roundNumber) { mutableStateOf<String?>(null) }
    val themeColors = PicoboomTheme.colors
    val audio = LocalPartyAudio.current
    var lastClPhase by remember { mutableStateOf(phase) }
    LaunchedEffect(phase) {
        if (phase != lastClPhase) {
            lastClPhase = phase
            when (phase) {
                "TEAM_SOLVE" -> audio.playSfx(SfxKind.CARD_FLIP)
                "ATTEMPT_TWO" -> audio.playSfx(SfxKind.TWIST_REVEAL)
                "ROUND_RESULT" -> audio.playSfx(
                    if (pub.longVal("lastRoundPoints") > 0L) SfxKind.SCORE_UP else SfxKind.BUZZER_BOOM
                )
            }
        }
    }

    LazyColumn(
        modifier = Modifier.fillMaxSize(),
        verticalArrangement = Arrangement.spacedBy(10.dp),
        horizontalAlignment = Alignment.CenterHorizontally
    ) {
        item {
            DeepGameMascot(
                kind = MascotKind.CLOVER_BUDDY,
                mood = when (phase) {
                    "ROUND_RESULT" -> if (pub.longVal("lastRoundPoints") > 0L) MascotMood.CELEBRATING else MascotMood.SAD
                    "ATTEMPT_TWO" -> MascotMood.ALERT
                    else -> MascotMood.WARM
                },
                size = 56.dp,
                animate = true
            )
        }
        item {
            Surface(
                shape = RoundedCornerShape(50),
                color = themeColors.panelBg,
                border = BorderStroke(2.5.dp, themeColors.borderInk)
            ) {
                Text(
                    text = "ROUND $roundNumber  •  TOTAL $score PTS  •  WRITER: $writerName",
                    fontFamily = RubikFontFamily,
                    fontWeight = FontWeight.Black,
                    fontSize = 12.sp,
                    color = themeColors.primaryText,
                    modifier = Modifier.padding(horizontal = 14.dp, vertical = 6.dp)
                )
            }
        }

        when (phase) {
            "CLUE_WRITER_PASS", "ENTER_CLUES" -> {
                item {
                    if (isWriter) {
                        val slots = priv.mapList("secretSlots")
                        Text("YOUR 4 CLOVER CARDS (WRITE EDGE CLUES)", fontFamily = RubikFontFamily, fontWeight = FontWeight.Black, fontSize = 15.sp, color = themeColors.primaryText)
                        Spacer(Modifier.height(6.dp))
                        slots.chunked(2).forEach { pair ->
                            Row(horizontalArrangement = Arrangement.spacedBy(8.dp), modifier = Modifier.fillMaxWidth().padding(bottom = 6.dp)) {
                                pair.forEach { slot ->
                                    val card = cardsById[slot.str("cardId")]
                                    val rot = slot.longVal("rotation").toInt()
                                    if (card != null) {
                                        CloverTileMini(card = card, rotation = rot, hapticsEnabled = hapticsEnabled, onRotate = null, onClick = {}, modifier = Modifier.weight(1f))
                                    }
                                }
                            }
                        }
                        OutlinedTextField(value = c0, onValueChange = { c0 = it.take(20) }, label = { Text("Top Clue") }, singleLine = true, colors = mpFieldColors(), modifier = Modifier.fillMaxWidth())
                        OutlinedTextField(value = c1, onValueChange = { c1 = it.take(20) }, label = { Text("Right Clue") }, singleLine = true, colors = mpFieldColors(), modifier = Modifier.fillMaxWidth())
                        OutlinedTextField(value = c2, onValueChange = { c2 = it.take(20) }, label = { Text("Bottom Clue") }, singleLine = true, colors = mpFieldColors(), modifier = Modifier.fillMaxWidth())
                        OutlinedTextField(value = c3, onValueChange = { c3 = it.take(20) }, label = { Text("Left Clue") }, singleLine = true, colors = mpFieldColors(), modifier = Modifier.fillMaxWidth())
                        Spacer(Modifier.height(10.dp))
                        ChunkyPillButton(
                            text = "POST CLUES TO TEAM",
                            onClick = { onAction("CL_SUBMIT_CLUES", mapOf("c0" to c0, "c1" to c1, "c2" to c2, "c3" to c3)) },
                            enabled = listOf(c0, c1, c2, c3).all { it.isNotBlank() },
                            containerColor = PicoLime,
                            lipColor = themeColors.borderInk,
                            contentColor = JetInk,
                            hapticsEnabled = hapticsEnabled,
                            modifier = Modifier.fillMaxWidth()
                        )
                    } else {
                        WaitingCard("$writerName IS WRITING CLUES", "Soon everyone works together to place the 4 cards!")
                    }
                }
            }

            "TEAM_SOLVE", "ATTEMPT_TWO" -> {
                val clues = pub.strList("clues")
                val slots = pub.mapList("slotAssignments")
                val trayIds = pub.strList("trayCardIds")
                item {
                    ArcadePanelCard(
                        containerColor = PicoGold,
                        cornerRadius = 16.dp,
                        lipHeight = 4.dp,
                        modifier = Modifier.fillMaxWidth()
                    ) {
                        Text(
                            text = "CLUES: T:${clues.getOrNull(0)} • R:${clues.getOrNull(1)} • B:${clues.getOrNull(2)} • L:${clues.getOrNull(3)}",
                            fontFamily = RubikFontFamily,
                            fontWeight = FontWeight.Black,
                            fontSize = 14.sp,
                            color = JetInk,
                            modifier = Modifier.fillMaxWidth().padding(12.dp)
                        )
                    }
                }
                item {
                    Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                        listOf(0 to 1, 3 to 2).forEach { (leftSlot, rightSlot) ->
                            Row(horizontalArrangement = Arrangement.spacedBy(8.dp), modifier = Modifier.fillMaxWidth()) {
                                listOf(leftSlot, rightSlot).forEach { sIdx ->
                                    val s = slots.getOrNull(sIdx)
                                    val cid = s?.str("cardId").orEmpty()
                                    val card = cardsById[cid]
                                    val rot = s?.longVal("rotation")?.toInt() ?: 0
                                    if (card != null) {
                                        CloverTileMini(
                                            card = card,
                                            rotation = rot,
                                            hapticsEnabled = hapticsEnabled,
                                            onRotate = { onAction("CL_ROTATE_SLOT", mapOf("slotIndex" to sIdx)) },
                                            onClick = {
                                                selectedTrayId?.let { tid ->
                                                    onAction("CL_PLACE_CARD", mapOf("slotIndex" to sIdx, "cardId" to tid))
                                                    selectedTrayId = null
                                                }
                                            },
                                            modifier = Modifier.weight(1f)
                                        )
                                    } else {
                                        Surface(
                                            onClick = {
                                                selectedTrayId?.let { tid ->
                                                    onAction("CL_PLACE_CARD", mapOf("slotIndex" to sIdx, "cardId" to tid))
                                                    selectedTrayId = null
                                                }
                                            },
                                            shape = RoundedCornerShape(16.dp),
                                            color = themeColors.panelBg,
                                            border = BorderStroke(3.dp, if (selectedTrayId != null) PicoLime else themeColors.borderInk),
                                            modifier = Modifier.weight(1f).height(110.dp)
                                        ) {
                                            Box(contentAlignment = Alignment.Center) {
                                                Text("SLOT ${sIdx + 1}", fontFamily = RubikFontFamily, fontWeight = FontWeight.Black, color = themeColors.secondaryText)
                                            }
                                        }
                                    }
                                }
                            }
                        }
                    }
                }
                item {
                    Text("TRAY CARDS (TAP CARD THEN SLOT)", fontFamily = RubikFontFamily, fontWeight = FontWeight.Black, fontSize = 13.sp, color = themeColors.primaryText)
                    FlowRow(horizontalArrangement = Arrangement.spacedBy(8.dp), verticalArrangement = Arrangement.spacedBy(8.dp)) {
                        trayIds.forEach { tid ->
                            val card = cardsById[tid] ?: return@forEach
                            val picked = selectedTrayId == tid
                            val trayBg = if (picked) PicoGold else themeColors.panelBg
                            val trayFg = picoboomForegroundOn(trayBg, themeColors.isDark)
                            val traySub = picoboomSubtitleOn(trayBg, themeColors.isDark)
                            Surface(
                                onClick = { selectedTrayId = if (picked) null else tid },
                                shape = RoundedCornerShape(14.dp),
                                color = trayBg,
                                border = BorderStroke(if (picked) 3.dp else 2.5.dp, themeColors.borderInk),
                                modifier = Modifier.padding(2.dp)
                            ) {
                                Column(modifier = Modifier.padding(10.dp)) {
                                    Text("${card.str("top")} / ${card.str("right")}", fontFamily = RubikFontFamily, fontWeight = FontWeight.Black, fontSize = 12.sp, color = trayFg)
                                    Text("${card.str("bottom")} / ${card.str("left")}", fontFamily = NunitoFontFamily, fontWeight = FontWeight.Bold, fontSize = 11.sp, color = traySub)
                                }
                            }
                        }
                    }
                }
                if (slots.count { !it.str("cardId").isBlank() } == 4) {
                    item {
                        ChunkyPillButton(
                            text = "CHECK BOARD!",
                            onClick = { onAction("CL_CHECK_SOLUTION", emptyMap()) },
                            containerColor = PicoGold,
                            lipColor = themeColors.borderInk,
                            contentColor = JetInk,
                            hapticsEnabled = hapticsEnabled,
                            modifier = Modifier.fillMaxWidth()
                        )
                    }
                }
            }

            "ROUND_RESULT" -> {
                item {
                    SecretBannerCard(
                        label = "${pub.longVal("correctCount")}/4 CORRECT",
                        value = "+${pub.longVal("lastRoundPoints")} POINTS"
                    )
                    Spacer(Modifier.height(12.dp))
                    ChunkyPillButton(
                        text = "NEXT ROUND",
                        onClick = { onAction("CL_NEXT_ROUND", emptyMap()) },
                        containerColor = PicoLime,
                        lipColor = themeColors.borderInk,
                        contentColor = JetInk,
                        hapticsEnabled = hapticsEnabled,
                        modifier = Modifier.fillMaxWidth()
                    )
                }
            }
        }
    }
}

@Composable
private fun CloverTileMini(
    card: Map<String, Any?>,
    rotation: Int,
    hapticsEnabled: Boolean,
    onRotate: (() -> Unit)?,
    onClick: () -> Unit,
    modifier: Modifier = Modifier
) {
    val words = listOf(card.str("top"), card.str("right"), card.str("bottom"), card.str("left"))
    fun at(idx: Int) = words[((idx - rotation) % 4 + 4) % 4]
    val themeColors = PicoboomTheme.colors

    Surface(
        onClick = onClick,
        shape = RoundedCornerShape(16.dp),
        color = themeColors.panelBg,
        border = BorderStroke(3.dp, themeColors.borderInk),
        modifier = modifier.height(114.dp)
    ) {
        Box(modifier = Modifier.fillMaxSize().padding(8.dp)) {
            Text(at(0), fontFamily = RubikFontFamily, fontWeight = FontWeight.Black, fontSize = 11.sp, color = themeColors.primaryText, modifier = Modifier.align(Alignment.TopCenter))
            Text(at(1), fontFamily = RubikFontFamily, fontWeight = FontWeight.Black, fontSize = 11.sp, color = themeColors.primaryText, modifier = Modifier.align(Alignment.CenterEnd))
            Text(at(2), fontFamily = RubikFontFamily, fontWeight = FontWeight.Black, fontSize = 11.sp, color = themeColors.primaryText, modifier = Modifier.align(Alignment.BottomCenter))
            Text(at(3), fontFamily = RubikFontFamily, fontWeight = FontWeight.Black, fontSize = 11.sp, color = themeColors.primaryText, modifier = Modifier.align(Alignment.CenterStart))
            if (onRotate != null) {
                StickerIconButton(
                    iconKind = StickerIconKind.ROTATE_SPIN,
                    contentDescription = "Rotate card",
                    onClick = onRotate,
                    containerColor = PicoLime,
                    size = 48.dp,
                    hapticsEnabled = hapticsEnabled,
                    modifier = Modifier.align(Alignment.Center)
                )
            }
        }
    }
}

// =========================================================================
// 7–10. SYNCED MULTI-PHONE VIEWS FOR TRUTH OR DARE, WAVELENGTH, MONIKERS, DEEP TALKS
// =========================================================================

@Composable
fun MultiPhoneTodView(
    snapshot: UnifiedMultiplayerSnapshot,
    hapticsEnabled: Boolean,
    onAction: (String, Map<String, Any?>) -> Unit
) {
    val pub = snapshot.publicData
    val priv = snapshot.privateData
    val phase = pub.str("phase", "CHOICE")
    val activeName = pub.str("activePlayerName", "Player")
    val isMyTurn = priv.bool("isMyTurn", false)
    val themeColors = PicoboomTheme.colors
    val audio = LocalPartyAudio.current
    var lastTodPhase by remember { mutableStateOf(phase) }
    LaunchedEffect(phase) {
        if (phase != lastTodPhase) {
            lastTodPhase = phase
            when (phase) {
                "CONSEQUENCE" -> audio.playSfx(SfxKind.BUZZER_BOOM)
                "CHOICE" -> audio.playSfx(SfxKind.UI_TAP)
                else -> audio.playSfx(SfxKind.CARD_FLIP)
            }
        }
    }

    Column(
        modifier = Modifier.fillMaxSize(),
        horizontalAlignment = Alignment.CenterHorizontally,
        verticalArrangement = Arrangement.Center
    ) {
        DeepGameMascot(
            kind = MascotKind.BLAZE_STAR,
            mood = when (phase) {
                "CONSEQUENCE" -> MascotMood.ALERT
                "CHOICE" -> MascotMood.WARM
                else -> MascotMood.CELEBRATING
            },
            size = 72.dp,
            animate = true
        )
        Spacer(Modifier.height(10.dp))
        when (phase) {
            "CHOICE" -> {
                DoubleOutlinedStickerText(text = activeName.uppercase(), fontSize = 32.sp, fillColor = PicoGold)
                Spacer(Modifier.height(16.dp))
                if (isMyTurn || snapshot.isHost) {
                    Row(horizontalArrangement = Arrangement.spacedBy(10.dp), modifier = Modifier.fillMaxWidth()) {
                        ChunkyPillButton(
                            text = "TRUTH",
                            onClick = { onAction("TOD_PICK_TRUTH", emptyMap()) },
                            containerColor = PicoCobalt,
                            lipColor = themeColors.borderInk,
                            contentColor = PureWhite,
                            hapticsEnabled = hapticsEnabled,
                            modifier = Modifier.weight(1f)
                        )
                        ChunkyPillButton(
                            text = "DARE",
                            onClick = { onAction("TOD_PICK_DARE", emptyMap()) },
                            containerColor = PicoMagenta,
                            lipColor = themeColors.borderInk,
                            contentColor = PureWhite,
                            hapticsEnabled = hapticsEnabled,
                            modifier = Modifier.weight(1f)
                        )
                    }
                } else {
                    WaitingCard("WAITING FOR $activeName", "Picking Truth or Dare...")
                }
            }

            "CONSEQUENCE" -> {
                val questioner = pub.str("consequenceQuestionerName", "Group")
                SecretBannerCard("CONSEQUENCE! ($activeName)", "$questioner creates a custom Truth or Dare!")
                Spacer(Modifier.height(14.dp))
                ChunkyPillButton(
                    text = "NEXT TURN",
                    onClick = { onAction("TOD_NEXT_TURN", emptyMap()) },
                    containerColor = PicoLime,
                    lipColor = themeColors.borderInk,
                    contentColor = JetInk,
                    hapticsEnabled = hapticsEnabled,
                    modifier = Modifier.fillMaxWidth()
                )
            }

            else -> {
                SecretBannerCard(pub.str("activeCardType"), pub.str("activePrompt"))
                if (pub.bool("followUpRevealed") && pub.str("activeFollowUp").isNotBlank()) {
                    Spacer(Modifier.height(10.dp))
                    WaitingCard("FOLLOW-UP", pub.str("activeFollowUp"))
                }
                Spacer(Modifier.height(14.dp))
                if (pub.str("activeFollowUp").isNotBlank() && !pub.bool("followUpRevealed")) {
                    ChunkyPillButton(
                        text = "REVEAL FOLLOW-UP",
                        onClick = { onAction("TOD_TOGGLE_FOLLOWUP", emptyMap()) },
                        containerColor = PicoGold,
                        lipColor = themeColors.borderInk,
                        contentColor = JetInk,
                        hapticsEnabled = hapticsEnabled,
                        modifier = Modifier.fillMaxWidth()
                    )
                    Spacer(Modifier.height(8.dp))
                }
                ChunkyPillButton(
                    text = "NEXT TURN",
                    onClick = { onAction("TOD_NEXT_TURN", emptyMap()) },
                    containerColor = PicoLime,
                    lipColor = themeColors.borderInk,
                    contentColor = JetInk,
                    hapticsEnabled = hapticsEnabled,
                    modifier = Modifier.fillMaxWidth()
                )
            }
        }
    }
}

@Composable
fun MultiPhoneWavelengthView(
    snapshot: UnifiedMultiplayerSnapshot,
    hapticsEnabled: Boolean,
    onAction: (String, Map<String, Any?>) -> Unit
) {
    val pub = snapshot.publicData
    val priv = snapshot.privateData
    val phase = pub.str("phase", "PSYCHIC_PEEK")
    val roundNum = pub.longVal("roundNumber", 1).toInt()
    val psychicName = pub.str("psychicName", "Psychic")
    val isPsychic = priv.bool("isPsychic", false)
    val hasSpun = priv.bool("hasSpunTarget", false)
    val targetPeekOpen = priv.bool("targetPeekOpen", false)
    val left = pub.str("leftExtreme", "Cold")
    val right = pub.str("rightExtreme", "Hot")
    val guessAngle = pub.doubleVal("guessAngle", 90.0).toFloat()
    val targetAngle = when {
        phase == "REVEAL_SCORE" -> pub.doubleVal("targetAngle", 90.0).toFloat()
        isPsychic && targetPeekOpen -> priv.doubleVal("targetAngle", 90.0).toFloat()
        else -> 90f
    }
    val shutterClosed = when (phase) {
        "PSYCHIC_PEEK" -> !(isPsychic && targetPeekOpen)
        "GROUP_GUESS" -> true
        else -> false
    }
    var wheelSpinning by remember(roundNum) { mutableStateOf(false) }
    val themeColors = PicoboomTheme.colors
    val audio = LocalPartyAudio.current
    var lastWvPhase by remember { mutableStateOf(phase) }
    LaunchedEffect(phase) {
        if (phase != lastWvPhase) {
            lastWvPhase = phase
            when (phase) {
                "GROUP_GUESS" -> audio.playSfx(SfxKind.CARD_FLIP)
                "REVEAL_SCORE" -> {
                    val pts = pub.longVal("lastPoints")
                    audio.playSfx(if (pts > 0L) SfxKind.SCORE_UP else SfxKind.BUZZER_BOOM)
                }
            }
        }
    }

    Column(
        modifier = Modifier.fillMaxSize(),
        horizontalAlignment = Alignment.CenterHorizontally,
        verticalArrangement = Arrangement.SpaceBetween
    ) {
        Row(
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(8.dp)
        ) {
            DeepGameMascot(
                kind = MascotKind.WAVEY_DIAL,
                mood = when (phase) {
                    "REVEAL_SCORE" -> if (pub.longVal("lastPoints") > 0L) MascotMood.CELEBRATING else MascotMood.SAD
                    "GROUP_GUESS" -> MascotMood.ALERT
                    else -> MascotMood.WARM
                },
                size = 52.dp,
                animate = true
            )
            Surface(
                shape = RoundedCornerShape(50),
                color = themeColors.panelBg,
                border = BorderStroke(2.5.dp, themeColors.borderInk)
            ) {
                Text(
                    text = "R$roundNum • ${pub.longVal("totalScore")} PTS • $psychicName",
                    fontFamily = RubikFontFamily,
                    fontWeight = FontWeight.Black,
                    fontSize = 12.sp,
                    color = themeColors.primaryText,
                    modifier = Modifier.padding(horizontal = 14.dp, vertical = 6.dp)
                )
            }
        }

        if (phase == "PSYCHIC_PEEK" && isPsychic && !targetPeekOpen) {
            WavelengthSpinWheel360(
                roundKey = roundNum,
                targetAngle = ((targetAngle % 180f) + 180f) % 180f,
                hasSpun = hasSpun,
                shutterClosed = true,
                hapticsEnabled = hapticsEnabled,
                onSpinningChange = { wheelSpinning = it },
                onTargetAngleChange = { deg ->
                    onAction("WV_SET_TARGET", mapOf("angle" to deg.toDouble()))
                },
                modifier = Modifier
                    .fillMaxWidth(0.86f)
                    .widthIn(max = 320.dp)
            )
        } else {
            SyncedWaveDial(
                targetAngle = ((targetAngle % 180f) + 180f) % 180f,
                guessAngle = guessAngle,
                shutterClosed = shutterClosed,
                showNeedle = phase != "PSYCHIC_PEEK",
                interactive = phase == "GROUP_GUESS" && (!isPsychic || snapshot.isHost),
                onAngleChange = { deg -> onAction("WV_UPDATE_ANGLE", mapOf("angle" to deg.toDouble())) },
                modifier = Modifier.fillMaxWidth()
            )
        }

        // Equal-height Red-Left / Blue-Right spectrum cards
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .height(IntrinsicSize.Max),
            horizontalArrangement = Arrangement.spacedBy(12.dp)
        ) {
            ArcadePanelCard(
                containerColor = PicoMagenta,
                cornerRadius = 16.dp,
                lipHeight = 4.dp,
                fillHeight = true,
                modifier = Modifier
                    .weight(1f)
                    .fillMaxHeight()
                    .heightIn(min = 68.dp)
            ) {
                Text(
                    text = left,
                    fontFamily = RubikFontFamily,
                    fontWeight = FontWeight.Black,
                    color = PureWhite,
                    textAlign = TextAlign.Center,
                    modifier = Modifier.fillMaxWidth().padding(12.dp)
                )
            }
            ArcadePanelCard(
                containerColor = PicoCobalt,
                cornerRadius = 16.dp,
                lipHeight = 4.dp,
                fillHeight = true,
                modifier = Modifier
                    .weight(1f)
                    .fillMaxHeight()
                    .heightIn(min = 68.dp)
            ) {
                Text(
                    text = right,
                    fontFamily = RubikFontFamily,
                    fontWeight = FontWeight.Black,
                    color = PureWhite,
                    textAlign = TextAlign.Center,
                    modifier = Modifier.fillMaxWidth().padding(12.dp)
                )
            }
        }

        when (phase) {
            "PSYCHIC_PEEK" -> {
                if (isPsychic) {
                    if (!targetPeekOpen) {
                        val ready = hasSpun && !wheelSpinning
                        ChunkyPillButton(
                            text = if (ready) "PEEK TARGET" else "SPIN WHEEL",
                            onClick = { onAction("WV_OPEN_SHUTTER", emptyMap()) },
                            enabled = ready,
                            containerColor = if (ready) PicoLime else PicoGold,
                            lipColor = themeColors.borderInk,
                            contentColor = JetInk,
                            hapticsEnabled = hapticsEnabled,
                            modifier = Modifier.fillMaxWidth()
                        )
                    } else {
                        ChunkyPillButton(
                            text = "HIDE & PASS",
                            onClick = { onAction("WV_START_GUESS", emptyMap()) },
                            containerColor = PicoLime,
                            lipColor = themeColors.borderInk,
                            contentColor = JetInk,
                            hapticsEnabled = hapticsEnabled,
                            modifier = Modifier.fillMaxWidth()
                        )
                    }
                } else {
                    WaitingCard("$psychicName IS SPINNING", "Get ready to guess!")
                }
            }

            "GROUP_GUESS" -> {
                ChunkyPillButton(
                    text = "LOCK GUESS",
                    onClick = { onAction("WV_REVEAL", emptyMap()) },
                    containerColor = PicoLime,
                    lipColor = themeColors.borderInk,
                    contentColor = JetInk,
                    hapticsEnabled = hapticsEnabled,
                    modifier = Modifier.fillMaxWidth()
                )
            }

            else -> {
                val pts = pub.longVal("lastPoints")
                DoubleOutlinedStickerText(
                    text = if (pts == 0L) "0 PTS" else "+$pts PTS!",
                    fontSize = 24.sp,
                    fillColor = PicoGold
                )
                ChunkyPillButton(
                    text = "NEXT",
                    onClick = { onAction("WV_NEXT_ROUND", emptyMap()) },
                    containerColor = PicoLime,
                    lipColor = themeColors.borderInk,
                    contentColor = JetInk,
                    hapticsEnabled = hapticsEnabled,
                    modifier = Modifier.fillMaxWidth()
                )
            }
        }
    }
}

@Composable
private fun SyncedWaveDial(
    targetAngle: Float,
    guessAngle: Float,
    shutterClosed: Boolean,
    showNeedle: Boolean,
    interactive: Boolean,
    onAngleChange: (Float) -> Unit,
    modifier: Modifier = Modifier
) {
    Canvas(
        modifier = modifier
            .aspectRatio(1.75f)
            .pointerInput(interactive) {
                if (!interactive) return@pointerInput
                detectTapGestures { offset ->
                    val dx = offset.x - size.width / 2f
                    val dy = (size.height - 14.dp.toPx()) - offset.y
                    val angle = if (dy < 0f) (if (dx < 0f) 0f else 180f) else (180f - Math.toDegrees(atan2(dy.toDouble(), dx.toDouble())).toFloat()).coerceIn(0f, 180f)
                    onAngleChange(angle)
                }
            }
            .pointerInput(interactive) {
                if (!interactive) return@pointerInput
                detectDragGestures { change, _ ->
                    change.consume()
                    val dx = change.position.x - size.width / 2f
                    val dy = (size.height - 14.dp.toPx()) - change.position.y
                    val angle = if (dy < 0f) (if (dx < 0f) 0f else 180f) else (180f - Math.toDegrees(atan2(dy.toDouble(), dx.toDouble())).toFloat()).coerceIn(0f, 180f)
                    onAngleChange(angle)
                }
            }
    ) {
        val bottomPad = 14.dp.toPx()
        val pivot = Offset(size.width / 2f, size.height - bottomPad)
        val radius = minOf(size.width / 2f - 10.dp.toPx(), size.height - bottomPad - 10.dp.toPx())
        val arcTopLeft = Offset(pivot.x - radius, pivot.y - radius)
        val arcSize = Size(radius * 2f, radius * 2f)

        drawArc(PureWhite, 180f, 180f, true, arcTopLeft, arcSize)
        if (!shutterClosed) {
            val outerStart = (targetAngle - 22.5f).coerceIn(0f, 180f)
            val outerEnd = (targetAngle + 22.5f).coerceIn(0f, 180f)
            if (outerEnd > outerStart) {
                drawArc(PicoCobalt, 180f + outerStart, outerEnd - outerStart, true, arcTopLeft, arcSize)
            }
            val midStart = (targetAngle - 13.5f).coerceIn(0f, 180f)
            val midEnd = (targetAngle + 13.5f).coerceIn(0f, 180f)
            if (midEnd > midStart) {
                drawArc(PicoMagenta, 180f + midStart, midEnd - midStart, true, arcTopLeft, arcSize)
            }
            val bullStart = (targetAngle - 5.5f).coerceIn(0f, 180f)
            val bullEnd = (targetAngle + 5.5f).coerceIn(0f, 180f)
            if (bullEnd > bullStart) {
                drawArc(PicoGold, 180f + bullStart, bullEnd - bullStart, true, arcTopLeft, arcSize)
            }
        } else {
            val midBandR = radius * 0.70f
            drawArc(
                color = PicoCobalt.copy(alpha = 0.16f),
                startAngle = 180f,
                sweepAngle = 180f,
                useCenter = false,
                topLeft = Offset(pivot.x - midBandR, pivot.y - midBandR),
                size = Size(midBandR * 2f, midBandR * 2f),
                style = Stroke(width = 7.dp.toPx())
            )
        }
        drawArc(PicoVioletLip, 180f, 180f, true, arcTopLeft, arcSize, style = Stroke(width = 4.dp.toPx(), join = StrokeJoin.Round))
        if (showNeedle) {
            val rad = (180f + guessAngle) * (PI / 180.0)
            val tip = Offset(pivot.x + (radius * 0.92f * cos(rad)).toFloat(), pivot.y + (radius * 0.92f * sin(rad)).toFloat())
            drawLine(PicoMagentaLip, pivot, tip, strokeWidth = 10.dp.toPx(), cap = StrokeCap.Round)
            drawLine(PicoMagenta, pivot, tip, strokeWidth = 6.dp.toPx(), cap = StrokeCap.Round)
        }
        drawCircle(PureWhite, 15.dp.toPx(), pivot)
        drawCircle(PicoVioletLip, 11.dp.toPx(), pivot)
    }
}

@Composable
fun MultiPhoneMonikersView(
    snapshot: UnifiedMultiplayerSnapshot,
    hapticsEnabled: Boolean,
    onAction: (String, Map<String, Any?>) -> Unit
) {
    val pub = snapshot.publicData
    val priv = snapshot.privateData
    val phase = pub.str("phase", "READY_TURN")
    val isClueGiver = priv.bool("isClueGiver", false)
    val sec = pub.longVal("secondsRemaining", 60)
    val themeColors = PicoboomTheme.colors
    val audio = LocalPartyAudio.current
    var lastMkPhase by remember { mutableStateOf(phase) }
    LaunchedEffect(phase) {
        if (phase != lastMkPhase) {
            lastMkPhase = phase
            when (phase) {
                "ACTIVE_TURN" -> audio.playSfx(SfxKind.CARD_FLIP)
                "TIMES_UP_LOCK" -> audio.playSfx(SfxKind.BUZZER_BOOM)
                "ROUND_COMPLETE", "FINAL_SUMMARY", "GAME_OVER" -> audio.playSfx(SfxKind.WIN_FANFARE)
            }
        }
    }
    LaunchedEffect(phase, sec) {
        if (phase == "ACTIVE_TURN" && sec in 1L..15L) {
            audio.playSfx(if (sec <= 5L) SfxKind.TIMER_URGENT else SfxKind.TIMER_TICK)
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
                text = "${pub.str("roundTitle")} • A:${pub.longVal("teamAScore")} vs B:${pub.longVal("teamBScore")} • ${sec}s",
                fontFamily = RubikFontFamily,
                fontWeight = FontWeight.Black,
                fontSize = 13.sp,
                color = themeColors.primaryText,
                modifier = Modifier.padding(horizontal = 14.dp, vertical = 6.dp)
            )
        }

        DeepGameMascot(
            kind = MascotKind.MONIKER_MASK,
            mood = when {
                phase == "ROUND_COMPLETE" || phase == "FINAL_SUMMARY" || phase == "GAME_OVER" -> MascotMood.CELEBRATING
                phase == "TIMES_UP_LOCK" -> MascotMood.SAD
                phase == "ACTIVE_TURN" && sec <= 15L -> MascotMood.ALERT
                else -> MascotMood.WARM
            },
            tensionLevel = if (phase == "ACTIVE_TURN" && sec in 0L..20L) ((20L - sec) / 20f) else 0f,
            size = 64.dp,
            animate = true
        )

        when (phase) {
            "READY_TURN" -> {
                WaitingCard(pub.str("activeHolderLabel"), pub.str("roundRule"))
                if (isClueGiver || snapshot.isHost) {
                    ChunkyPillButton(
                        text = "START TURN",
                        onClick = { onAction("MK_START_TURN", emptyMap()) },
                        containerColor = PicoLime,
                        lipColor = themeColors.borderInk,
                        contentColor = JetInk,
                        hapticsEnabled = hapticsEnabled,
                        modifier = Modifier.fillMaxWidth()
                    )
                }
            }

            "ACTIVE_TURN" -> {
                if (isClueGiver) {
                    SecretBannerCard("ACT / DESCRIBE THIS CARD", priv.str("cardName"))
                    if (priv.str("cardHint").isNotBlank()) {
                        Text(priv.str("cardHint"), fontFamily = NunitoFontFamily, fontWeight = FontWeight.Bold, color = themeColors.primaryText)
                    }
                    Row(horizontalArrangement = Arrangement.spacedBy(10.dp), modifier = Modifier.fillMaxWidth()) {
                        ChunkyPillButton(
                            text = "PASS",
                            onClick = { onAction("MK_PASS", emptyMap()) },
                            containerColor = PicoMagenta,
                            lipColor = themeColors.borderInk,
                            contentColor = PureWhite,
                            hapticsEnabled = hapticsEnabled,
                            modifier = Modifier.weight(1f)
                        )
                        ChunkyPillButton(
                            text = "GOT IT!",
                            onClick = { onAction("MK_GOT_IT", emptyMap()) },
                            containerColor = PicoLime,
                            lipColor = themeColors.borderInk,
                            contentColor = JetInk,
                            hapticsEnabled = hapticsEnabled,
                            modifier = Modifier.weight(1f)
                        )
                    }
                } else {
                    WaitingCard("${pub.str("activeHolderLabel")} IS CLUE-GIVING!", "${sec}s left • ${pub.longVal("cardsRemaining")} cards left")
                    Spacer(Modifier.height(12.dp))
                }
            }

            "TIMES_UP_LOCK" -> {
                WaitingCard("TIME'S UP!", "Ready for the other team")
                ChunkyPillButton(
                    text = "NEXT TEAM",
                    onClick = { onAction("MK_NEXT_TEAM", emptyMap()) },
                    containerColor = PicoGold,
                    lipColor = themeColors.borderInk,
                    contentColor = JetInk,
                    hapticsEnabled = hapticsEnabled,
                    modifier = Modifier.fillMaxWidth()
                )
            }

            "ROUND_COMPLETE" -> {
                WaitingCard("ROUND COMPLETE!", "All cards cleared!")
                ChunkyPillButton(
                    text = "NEXT ROUND",
                    onClick = { onAction("MK_NEXT_ROUND", emptyMap()) },
                    containerColor = PicoGold,
                    lipColor = themeColors.borderInk,
                    contentColor = JetInk,
                    hapticsEnabled = hapticsEnabled,
                    modifier = Modifier.fillMaxWidth()
                )
            }

            else -> {
                SecretBannerCard("GAME OVER", "Team A: ${pub.longVal("teamAScore")} • Team B: ${pub.longVal("teamBScore")}")
            }
        }
    }
}

@Composable
fun MultiPhoneDeepTalksView(
    snapshot: UnifiedMultiplayerSnapshot,
    hapticsEnabled: Boolean,
    onAction: (String, Map<String, Any?>) -> Unit
) {
    val pub = snapshot.publicData
    val followUp = pub.str("followUp")
    val followUpRevealed = pub.bool("followUpRevealed")
    val cardsAnswered = pub.longVal("cardsAnswered")
    val themeColors = PicoboomTheme.colors
    val audio = LocalPartyAudio.current
    var lastCardCount by remember { mutableStateOf(cardsAnswered) }
    LaunchedEffect(cardsAnswered) {
        if (cardsAnswered != lastCardCount) {
            lastCardCount = cardsAnswered
            audio.playSfx(SfxKind.CARD_FLIP)
        }
    }
    LaunchedEffect(followUpRevealed) {
        if (followUpRevealed) {
            audio.playSfx(SfxKind.TWIST_REVEAL)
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
                text = "${pub.str("levelTitle")} • SPEAKER: ${pub.str("speakerName")} • #${cardsAnswered + 1}",
                fontFamily = RubikFontFamily,
                fontWeight = FontWeight.Black,
                fontSize = 12.sp,
                color = themeColors.primaryText,
                modifier = Modifier.padding(horizontal = 14.dp, vertical = 6.dp)
            )
        }

        Column(
            modifier = Modifier.weight(1f),
            verticalArrangement = Arrangement.Center,
            horizontalAlignment = Alignment.CenterHorizontally
        ) {
            DeepGameMascot(
                kind = MascotKind.DEEP_LANTERN,
                mood = if (followUpRevealed) MascotMood.CELEBRATING else MascotMood.WARM,
                size = 66.dp,
                animate = true
            )
            Spacer(Modifier.height(10.dp))
            SecretBannerCard("DEEP TALK PROMPT", pub.str("prompt"))
            if (followUpRevealed && followUp.isNotBlank()) {
                Spacer(Modifier.height(10.dp))
                WaitingCard("FOLLOW-UP", followUp)
            }
        }

        Column(verticalArrangement = Arrangement.spacedBy(8.dp), modifier = Modifier.fillMaxWidth()) {
            if (followUp.isNotBlank() && !followUpRevealed) {
                ChunkyPillButton(
                    text = "REVEAL FOLLOW-UP",
                    onClick = { onAction("DT_TOGGLE_FOLLOWUP", emptyMap()) },
                    containerColor = PicoViolet,
                    lipColor = themeColors.borderInk,
                    contentColor = PureWhite,
                    hapticsEnabled = hapticsEnabled,
                    modifier = Modifier.fillMaxWidth()
                )
            }
            Row(horizontalArrangement = Arrangement.spacedBy(10.dp), modifier = Modifier.fillMaxWidth()) {
                ChunkyPillButton(
                    text = "GO DEEPER",
                    onClick = { onAction("DT_LEVEL_UP", emptyMap()) },
                    containerColor = PicoGold,
                    lipColor = themeColors.borderInk,
                    contentColor = JetInk,
                    hapticsEnabled = hapticsEnabled,
                    modifier = Modifier.weight(1f)
                )
                ChunkyPillButton(
                    text = "NEXT PROMPT",
                    onClick = { onAction("DT_NEXT_CARD", mapOf("skipped" to false)) },
                    containerColor = PicoLime,
                    lipColor = themeColors.borderInk,
                    contentColor = JetInk,
                    hapticsEnabled = hapticsEnabled,
                    modifier = Modifier.weight(1f)
                )
            }
        }
    }
}
