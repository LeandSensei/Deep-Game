package com.example.ui.screens

import android.net.Uri
import androidx.activity.compose.BackHandler
import androidx.compose.animation.AnimatedContent
import androidx.compose.animation.animateColorAsState
import androidx.compose.animation.core.tween
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.togetherWith
import androidx.compose.foundation.BorderStroke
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
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.layout.windowInsetsPadding
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.lazy.itemsIndexed
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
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
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalView
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.audio.AudioMood
import com.example.audio.HeaderMuteButton
import com.example.audio.LocalPartyAudio
import com.example.audio.PartyAudioEffect
import com.example.audio.SfxKind
import com.example.data.PartyPackDeckFull
import com.example.data.PlayerGroupWithPlayers
import com.example.referee.ModeRefereeBadge
import com.example.ui.components.AnimatedGradientBackdrop
import com.example.ui.components.ArcadeCornerNavTab
import com.example.ui.components.ArcadePanelCard
import com.example.ui.components.ArcadeRockerSwitch
import com.example.ui.components.ChunkyPillButton
import com.example.ui.components.ComicSunburstBackground
import com.example.ui.components.DECK_BAND_CYCLE
import com.example.ui.components.DeepGameMascot
import com.example.ui.components.DoubleOutlinedStickerText
import com.example.ui.components.PicoboomQuitSheet
import com.example.ui.components.FullBleedTopBar
import com.example.ui.components.InGameLoserSettingsSheet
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
import com.example.ui.theme.PicoLime
import com.example.ui.theme.PicoMagenta
import com.example.ui.theme.PicoTeal
import com.example.ui.theme.PicoViolet
import com.example.ui.theme.PicoboomTheme
import com.example.ui.theme.PureWhite
import com.example.ui.theme.RubikFontFamily
import com.example.ui.theme.picoboomForegroundOn
import com.example.ui.theme.picoboomSubtitleOn
import com.example.viewmodel.DeepTalksLevel
import com.example.viewmodel.DeepTalksPlayMode
import com.example.viewmodel.DeepTalksSessionState
import com.example.viewmodel.MainGameMode

@Composable
fun DeepTalksSetupScreen(
    groups: List<PlayerGroupWithPlayers>,
    selectedGroupId: String?,
    selectedStartingPlayerId: String?,
    packs: List<PartyPackDeckFull>,
    selectedPackIds: Set<String>,
    initialPlayMode: DeepTalksPlayMode = DeepTalksPlayMode.STEP_UP,
    hapticsEnabled: Boolean,
    onBack: () -> Unit,
    onSelectGroup: (String) -> Unit,
    onSelectStartingPlayer: (String) -> Unit,
    onAddPlayer: (groupId: String, name: String, photoUri: Uri?) -> Unit,
    onTogglePack: (String) -> Unit,
    onOpenDeckManager: () -> Unit,
    onStartGame: (playMode: DeepTalksPlayMode, startLevel: DeepTalksLevel, includeWildcards: Boolean) -> Unit
) {
    val activeGroup = groups.find { it.group.id == selectedGroupId } ?: groups.firstOrNull()
    val effectiveSelectedIds = remember(packs, selectedPackIds) {
        val valid = selectedPackIds.filter { id -> packs.any { it.deck.id == id } }.toSet()
        valid.ifEmpty { packs.map { it.deck.id }.toSet() }
    }
    val canStart = activeGroup != null && activeGroup.players.isNotEmpty()
    var playMode by remember(initialPlayMode) { mutableStateOf(initialPlayMode) }
    var startLevel by remember { mutableStateOf(DeepTalksLevel.LEVEL_1) }
    var includeWildcards by remember { mutableStateOf(true) }
    var showAddPlayerDialog by remember { mutableStateOf(false) }

    BackHandler(onBack = onBack)

    val themeColors = PicoboomTheme.colors
    val audio = LocalPartyAudio.current

    ComicSunburstBackground(
        primaryRed = themeColors.stageBg,
        mode = MainGameMode.DEEP_TALKS,
        variantId = playMode.name.lowercase()
    ) {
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
                StickerIconButton(
                    iconKind = StickerIconKind.BACK_ARROW,
                    contentDescription = "Back",
                    onClick = onBack,
                    containerColor = PicoGold,
                    hapticsEnabled = hapticsEnabled,
                    testTag = "deep_talks_setup_back"
                )
                DoubleOutlinedStickerText(
                    text = "DEEP TALKS",
                    fontSize = 25.sp,
                    fillColor = PicoLime
                )
                Row(horizontalArrangement = Arrangement.spacedBy(8.dp), verticalAlignment = Alignment.CenterVertically) {
                    HeaderMuteButton(sizeDp = 42)
                    StickerIconButton(
                        iconKind = StickerIconKind.ADD_PLUS,
                        contentDescription = "Add Player",
                        onClick = { showAddPlayerDialog = true },
                        containerColor = PicoLime,
                        hapticsEnabled = hapticsEnabled,
                        testTag = "deep_talks_add_player"
                    )
                }
            }

            Spacer(Modifier.height(10.dp))

            LazyColumn(
                modifier = Modifier.weight(1f).fillMaxWidth(),
                verticalArrangement = Arrangement.spacedBy(12.dp)
            ) {
                item {
                    Box(modifier = Modifier.fillMaxWidth(), contentAlignment = Alignment.Center) {
                        DeepGameMascot(
                            kind = MascotKind.DEEP_LANTERN,
                            size = 66.dp,
                            mood = MascotMood.WARM,
                            variantId = playMode.name.lowercase()
                        )
                    }
                }
                item {
                    LazyRow(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                        items(groups, key = { it.group.id }) { gw ->
                            val selected = gw.group.id == activeGroup?.group?.id
                            Surface(
                                onClick = { onSelectGroup(gw.group.id) },
                                shape = RoundedCornerShape(50),
                                color = if (selected) PicoLime else themeColors.panelBg,
                                border = BorderStroke(3.dp, themeColors.borderInk),
                                modifier = Modifier.height(48.dp)
                            ) {
                                Box(
                                    contentAlignment = Alignment.Center,
                                    modifier = Modifier.padding(horizontal = 16.dp)
                                ) {
                                    Text(
                                        "${gw.group.name} (${gw.players.size})",
                                        fontFamily = RubikFontFamily,
                                        fontWeight = FontWeight.Black,
                                        fontSize = 14.sp,
                                        color = if (selected) JetInk else themeColors.primaryText
                                    )
                                }
                            }
                        }
                    }
                }

                item {
                    Text(
                        "TAP FIRST SPEAKER",
                        fontFamily = RubikFontFamily,
                        fontWeight = FontWeight.Black,
                        fontSize = 13.sp,
                        color = themeColors.primaryText
                    )
                    Spacer(Modifier.height(6.dp))
                    LazyRow(horizontalArrangement = Arrangement.spacedBy(10.dp)) {
                        items(activeGroup?.players.orEmpty(), key = { it.id }) { player ->
                            val selected = player.id == (selectedStartingPlayerId ?: activeGroup?.players?.firstOrNull()?.id)
                            ArcadePanelCard(
                                onClick = { onSelectStartingPlayer(player.id) },
                                containerColor = if (selected) PicoTeal else themeColors.panelBg,
                                cornerRadius = 18.dp,
                                lipHeight = 4.dp,
                                hapticsEnabled = hapticsEnabled
                            ) {
                                Row(
                                    modifier = Modifier.padding(horizontal = 12.dp, vertical = 10.dp),
                                    verticalAlignment = Alignment.CenterVertically,
                                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                                ) {
                                    PlayerAvatar(
                                        name = player.name,
                                        photoDataUrl = player.photoDataUrl,
                                        size = 34.dp
                                    )
                                    Text(
                                        player.name,
                                        fontFamily = RubikFontFamily,
                                        fontWeight = FontWeight.Black,
                                        fontSize = 14.sp,
                                        color = if (selected) JetInk else themeColors.primaryText
                                    )
                                }
                            }
                        }
                    }
                }

                item {
                    Text(
                        "CONVERSATION FLOW",
                        fontFamily = RubikFontFamily,
                        fontWeight = FontWeight.Black,
                        fontSize = 13.sp,
                        color = themeColors.primaryText
                    )
                    Spacer(Modifier.height(6.dp))
                    Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                        DeepTalksPlayMode.entries.forEach { mode ->
                            val selected = mode == playMode
                            ArcadePanelCard(
                                onClick = {
                                    if (playMode != mode) {
                                        audio.playSfx(SfxKind.VARIATION_SWIPE)
                                        playMode = mode
                                    }
                                },
                                containerColor = if (selected) PicoLime else themeColors.panelBg,
                                cornerRadius = 18.dp,
                                lipHeight = 4.dp,
                                hapticsEnabled = hapticsEnabled,
                                modifier = Modifier.fillMaxWidth(),
                                testTag = "deep_talks_flow_${mode.name.lowercase()}"
                            ) {
                                Row(
                                    modifier = Modifier.fillMaxWidth().padding(horizontal = 16.dp, vertical = 12.dp),
                                    verticalAlignment = Alignment.CenterVertically,
                                    horizontalArrangement = Arrangement.SpaceBetween
                                ) {
                                    Column(modifier = Modifier.weight(1f)) {
                                        Text(
                                            mode.label,
                                            fontFamily = RubikFontFamily,
                                            fontWeight = FontWeight.Black,
                                            fontSize = 15.sp,
                                            color = if (selected) JetInk else themeColors.primaryText
                                        )
                                        Text(
                                            mode.shortHint,
                                            fontFamily = NunitoFontFamily,
                                            fontWeight = FontWeight.Bold,
                                            fontSize = 12.sp,
                                            color = if (selected) JetInk.copy(alpha = 0.8f) else themeColors.secondaryText,
                                            maxLines = 1,
                                            overflow = TextOverflow.Ellipsis
                                        )
                                    }
                                    if (selected) {
                                        StickerIcon(
                                            kind = StickerIconKind.CHECK_YES,
                                            size = 24.dp,
                                            contentDescription = "Selected"
                                        )
                                    }
                                }
                            }
                        }
                    }
                }

                if (playMode != DeepTalksPlayMode.SHUFFLE_ALL) {
                    item {
                        Text(
                            if (playMode == DeepTalksPlayMode.STEP_UP) "STARTING LEVEL" else "CHOOSE LEVEL",
                            fontFamily = RubikFontFamily,
                            fontWeight = FontWeight.Black,
                            fontSize = 13.sp,
                            color = themeColors.primaryText
                        )
                        Spacer(Modifier.height(6.dp))
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.spacedBy(8.dp)
                        ) {
                            DeepTalksLevel.entries.forEach { level ->
                                val selected = level == startLevel
                                val levelColor = levelAccentColor(level)
                                val fg = if (selected) picoboomForegroundOn(levelColor, themeColors.isDark) else themeColors.primaryText
                                val sub = if (selected) picoboomSubtitleOn(levelColor, themeColors.isDark) else themeColors.secondaryText
                                ArcadePanelCard(
                                    onClick = {
                                        if (startLevel != level) {
                                            audio.playSfx(SfxKind.VARIATION_SWIPE)
                                            startLevel = level
                                        }
                                    },
                                    containerColor = if (selected) levelColor else themeColors.panelBg,
                                    cornerRadius = 16.dp,
                                    lipHeight = 4.dp,
                                    hapticsEnabled = hapticsEnabled,
                                    modifier = Modifier.weight(1f),
                                    testTag = "deep_talks_level_${level.number}"
                                ) {
                                    Column(
                                        modifier = Modifier.fillMaxWidth().padding(horizontal = 8.dp, vertical = 12.dp),
                                        horizontalAlignment = Alignment.CenterHorizontally
                                    ) {
                                        Text(
                                            "LVL ${level.number}",
                                            fontFamily = RubikFontFamily,
                                            fontWeight = FontWeight.Black,
                                            fontSize = 12.sp,
                                            color = fg
                                        )
                                        Text(
                                            level.title,
                                            fontFamily = NunitoFontFamily,
                                            fontWeight = FontWeight.Bold,
                                            fontSize = 11.sp,
                                            color = sub,
                                            maxLines = 1,
                                            overflow = TextOverflow.Ellipsis
                                        )
                                    }
                                }
                            }
                        }
                    }
                }

                item {
                    ArcadePanelCard(
                        containerColor = PicoViolet,
                        cornerRadius = 18.dp,
                        lipHeight = 4.dp,
                        modifier = Modifier.fillMaxWidth()
                    ) {
                        Row(
                            modifier = Modifier.fillMaxWidth().padding(horizontal = 16.dp, vertical = 12.dp),
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.SpaceBetween
                        ) {
                            Column(modifier = Modifier.weight(1f).padding(end = 10.dp)) {
                                Text(
                                    "Include Wildcards",
                                    fontFamily = RubikFontFamily,
                                    fontWeight = FontWeight.Black,
                                    fontSize = 15.sp,
                                    color = PureWhite
                                )
                                Text(
                                    "Group appreciation & simultaneous rounds",
                                    fontFamily = NunitoFontFamily,
                                    fontWeight = FontWeight.Bold,
                                    fontSize = 12.sp,
                                    color = PureWhite.copy(alpha = 0.85f),
                                    maxLines = 1,
                                    overflow = TextOverflow.Ellipsis
                                )
                            }
                            ArcadeRockerSwitch(
                                checked = includeWildcards,
                                onCheckedChange = { includeWildcards = it },
                                hapticsEnabled = hapticsEnabled
                            )
                        }
                    }
                }

                item {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Text(
                            "PROMPT PACKS",
                            fontFamily = RubikFontFamily,
                            fontWeight = FontWeight.Black,
                            fontSize = 13.sp,
                            color = themeColors.primaryText
                        )
                        ArcadeCornerNavTab(
                            text = "EDIT",
                            iconKind = StickerIconKind.EDIT_PENCIL,
                            containerColor = PicoGold,
                            onClick = onOpenDeckManager,
                            hapticsEnabled = hapticsEnabled
                        )
                    }
                    Spacer(Modifier.height(6.dp))
                    Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                        packs.forEachIndexed { idx, pack ->
                            val selected = pack.deck.id in effectiveSelectedIds
                            val bandColor = DECK_BAND_CYCLE[idx % DECK_BAND_CYCLE.size]
                            val fgColor = if (selected) picoboomForegroundOn(bandColor, themeColors.isDark) else themeColors.primaryText
                            val subColor = if (selected) picoboomSubtitleOn(bandColor, themeColors.isDark) else themeColors.secondaryText
                            ArcadePanelCard(
                                onClick = { onTogglePack(pack.deck.id) },
                                containerColor = if (selected) bandColor else themeColors.panelBg,
                                cornerRadius = 18.dp,
                                lipHeight = 4.dp,
                                hapticsEnabled = hapticsEnabled,
                                modifier = Modifier.fillMaxWidth()
                            ) {
                                Row(
                                    modifier = Modifier.fillMaxWidth().padding(horizontal = 16.dp, vertical = 14.dp),
                                    verticalAlignment = Alignment.CenterVertically,
                                    horizontalArrangement = Arrangement.SpaceBetween
                                ) {
                                    Row(
                                        verticalAlignment = Alignment.CenterVertically,
                                        horizontalArrangement = Arrangement.spacedBy(10.dp),
                                        modifier = Modifier.weight(1f)
                                    ) {
                                        Text(pack.deck.emoji, fontSize = 22.sp)
                                        Column {
                                            Text(
                                                pack.deck.name,
                                                fontFamily = RubikFontFamily,
                                                fontWeight = FontWeight.Black,
                                                fontSize = 16.sp,
                                                color = fgColor
                                            )
                                            Text(
                                                "${pack.totalCount} prompts",
                                                fontFamily = NunitoFontFamily,
                                                fontWeight = FontWeight.Bold,
                                                fontSize = 12.sp,
                                                color = subColor
                                            )
                                        }
                                    }
                                    if (selected) {
                                        StickerIcon(
                                            kind = StickerIconKind.CHECK_YES,
                                            size = 24.dp,
                                            contentDescription = "Selected"
                                        )
                                    }
                                }
                            }
                        }
                    }
                }
            }

            Spacer(Modifier.height(10.dp))
            ChunkyPillButton(
                text = if (canStart) "START" else "ADD A PLAYER",
                onClick = { onStartGame(playMode, startLevel, includeWildcards) },
                enabled = canStart,
                containerColor = PicoLime,
                lipColor = themeColors.borderInk,
                contentColor = JetInk,
                stickerIcon = StickerIconKind.PLAY_TRIANGLE,
                height = 62.dp,
                fontSize = 20.sp,
                hapticsEnabled = hapticsEnabled,
                modifier = Modifier.fillMaxWidth(),
                testTag = "deep_talks_start_button"
            )
        }
    }

    if (showAddPlayerDialog && activeGroup != null) {
        AddPlayerModal(
            onDismiss = { showAddPlayerDialog = false },
            onAdd = { name, uri ->
                onAddPlayer(activeGroup.group.id, name, uri)
                showAddPlayerDialog = false
            }
        )
    }
}

@Composable
fun DeepTalksPlayScreen(
    session: DeepTalksSessionState,
    hapticsEnabled: Boolean,
    onNextCard: (skipped: Boolean) -> Unit,
    onLevelUp: () -> Unit,
    onToggleFollowUp: () -> Unit,
    onExitGame: () -> Unit
) {
    val view = LocalView.current
    DisposableEffect(view) {
        view.keepScreenOn = true
        onDispose { view.keepScreenOn = false }
    }

    var showTutorial by remember { mutableStateOf(false) }
    var showSettingsSheet by remember { mutableStateOf(false) }
    var showExitDialog by remember { mutableStateOf(false) }
    BackHandler { showExitDialog = true }

    val card = session.currentCard
    val isWildcard = card?.isWildcard == true
    val displayLevel = card?.level ?: session.activeLevel

    val audio = LocalPartyAudio.current
    PartyAudioEffect(
        mood = AudioMood.COZY_CHILL,
        tensionLevel = if (isWildcard) 0.35f else 0f
    )

    LaunchedEffect(session.flipTrigger, isWildcard) {
        if (session.flipTrigger > 0) {
            audio.playSfx(if (isWildcard) SfxKind.TWIST_REVEAL else SfxKind.CARD_FLIP)
        }
    }

    LaunchedEffect(session.followUpRevealed) {
        if (session.followUpRevealed) {
            audio.playSfx(SfxKind.UI_TAP)
        }
    }

    val themeColors = PicoboomTheme.colors
    val targetBg = when {
        isWildcard -> PicoGold
        else -> levelAccentColor(displayLevel)
    }
    val animBg by animateColorAsState(
        targetValue = targetBg,
        animationSpec = tween(durationMillis = 360),
        label = "deepTalksBg"
    )

    val topLabel = when {
        isWildcard -> "WILDCARD • EVERYONE"
        session.playMode == DeepTalksPlayMode.SHUFFLE_ALL -> "LEVEL ${displayLevel.number} • SHUFFLE"
        else -> "LEVEL ${displayLevel.number} • ${displayLevel.title.uppercase()}"
    }

    AnimatedGradientBackdrop(
        topColor = animBg.copy(alpha = if (themeColors.isDark) 0.45f else 0.75f),
        bottomColor = themeColors.stageBg,
        mode = MainGameMode.DEEP_TALKS,
        variantId = session.playMode.name.lowercase(),
        celebrating = isWildcard
    ) {
        Column(
            modifier = Modifier
                .fillMaxSize()
                .windowInsetsPadding(WindowInsets.safeDrawing)
                .padding(start = 20.dp, end = 20.dp, top = 20.dp, bottom = 26.dp)
                .widthIn(max = 580.dp)
                .align(Alignment.Center),
            horizontalAlignment = Alignment.CenterHorizontally,
            verticalArrangement = Arrangement.SpaceBetween
        ) {
            FullBleedTopBar(
                onExit = { showExitDialog = true },
                exitDescription = "Exit Deep Talks",
                exitTestTag = "deep_talks_exit_button",
                buttonContainerColor = PicoMagenta,
                centerContent = {
                    Surface(
                        shape = RoundedCornerShape(50),
                        color = themeColors.panelBg,
                        border = BorderStroke(2.5.dp, themeColors.borderInk)
                    ) {
                        Text(
                            text = topLabel,
                            fontFamily = RubikFontFamily,
                            fontWeight = FontWeight.Black,
                            fontSize = 13.sp,
                            color = themeColors.primaryText,
                            maxLines = 1,
                            overflow = TextOverflow.Ellipsis,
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
                        testTag = "deep_talks_help_button"
                    )
                    StickerIconButton(
                        iconKind = StickerIconKind.SETTINGS_GEAR,
                        contentDescription = "Game Settings",
                        onClick = { showSettingsSheet = true },
                        containerColor = PicoCobalt,
                        hapticsEnabled = hapticsEnabled,
                        testTag = "deep_talks_settings_button"
                    )
                }
            )
            ModeRefereeBadge(mode = MainGameMode.DEEP_TALKS)

            Column(
                modifier = Modifier
                    .weight(1f)
                    .fillMaxWidth()
                    .verticalScroll(rememberScrollState())
                    .padding(vertical = 12.dp),
                horizontalAlignment = Alignment.CenterHorizontally,
                verticalArrangement = Arrangement.Center
            ) {
                DeepGameMascot(
                    kind = MascotKind.DEEP_LANTERN,
                    mood = if (isWildcard) MascotMood.CELEBRATING else MascotMood.WARM,
                    variantId = session.playMode.name.lowercase(),
                    size = 84.dp,
                    animate = true
                )

                Spacer(Modifier.height(14.dp))

                if (isWildcard) {
                    Surface(
                        shape = RoundedCornerShape(50),
                        color = themeColors.panelBg,
                        border = BorderStroke(3.dp, themeColors.borderInk)
                    ) {
                        Text(
                            text = "GROUP MOMENT",
                            fontFamily = RubikFontFamily,
                            fontWeight = FontWeight.Black,
                            fontSize = 14.sp,
                            color = themeColors.primaryText,
                            modifier = Modifier.padding(horizontal = 18.dp, vertical = 8.dp)
                        )
                    }
                } else {
                    session.currentSpeaker?.let { speaker ->
                        Surface(
                            shape = RoundedCornerShape(50),
                            color = themeColors.panelBg,
                            border = BorderStroke(3.dp, themeColors.borderInk)
                        ) {
                            Row(
                                modifier = Modifier.padding(horizontal = 14.dp, vertical = 7.dp),
                                verticalAlignment = Alignment.CenterVertically,
                                horizontalArrangement = Arrangement.spacedBy(8.dp)
                            ) {
                                PlayerAvatar(
                                    name = speaker.name,
                                    photoDataUrl = speaker.photoDataUrl,
                                    size = 30.dp
                                )
                                Text(
                                    text = speaker.name.uppercase(),
                                    fontFamily = RubikFontFamily,
                                    fontWeight = FontWeight.Black,
                                    fontSize = 14.sp,
                                    color = themeColors.primaryText
                                )
                            }
                        }
                    }
                }

                Spacer(Modifier.height(18.dp))

                AnimatedContent(
                    targetState = session.flipTrigger,
                    transitionSpec = { fadeIn(tween(220)) togetherWith fadeOut(tween(150)) },
                    label = "deepTalksPromptTransition"
                ) { _ ->
                    Column(
                        horizontalAlignment = Alignment.CenterHorizontally,
                        modifier = Modifier.fillMaxWidth()
                    ) {
                        ArcadePanelCard(
                            containerColor = themeColors.panelBg,
                            cornerRadius = 26.dp,
                            lipHeight = 5.dp,
                            modifier = Modifier.fillMaxWidth()
                        ) {
                            Text(
                                text = card?.primaryText.orEmpty(),
                                fontFamily = RubikFontFamily,
                                fontWeight = FontWeight.Black,
                                fontSize = 25.sp,
                                lineHeight = 32.sp,
                                color = themeColors.primaryText,
                                textAlign = TextAlign.Center,
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .padding(24.dp)
                                    .testTag("deep_talks_prompt_text")
                            )
                        }

                        val secondary = card?.secondaryText.orEmpty()
                        if (secondary.isNotBlank()) {
                            Spacer(Modifier.height(14.dp))
                            ArcadePanelCard(
                                onClick = onToggleFollowUp,
                                containerColor = if (session.followUpRevealed) PicoTeal else PicoGold,
                                cornerRadius = 18.dp,
                                lipHeight = 4.dp,
                                hapticsEnabled = hapticsEnabled,
                                modifier = Modifier.fillMaxWidth().heightIn(min = 48.dp)
                            ) {
                                Row(
                                    modifier = Modifier.fillMaxWidth().padding(horizontal = 18.dp, vertical = 12.dp),
                                    verticalAlignment = Alignment.CenterVertically,
                                    horizontalArrangement = Arrangement.spacedBy(10.dp, Alignment.CenterHorizontally)
                                ) {
                                    StickerIcon(
                                        kind = if (session.followUpRevealed) StickerIconKind.EYE_HIDE else StickerIconKind.EYE_PEEK,
                                        size = 20.dp
                                    )
                                    Text(
                                        text = if (session.followUpRevealed) secondary else "TAP FOR FOLLOW-UP",
                                        fontFamily = if (session.followUpRevealed) NunitoFontFamily else RubikFontFamily,
                                        fontWeight = FontWeight.Black,
                                        fontSize = if (session.followUpRevealed) 15.sp else 13.sp,
                                        color = JetInk,
                                        textAlign = TextAlign.Center
                                    )
                                }
                            }
                        }
                    }
                }
            }

            Column(
                modifier = Modifier.fillMaxWidth(),
                verticalArrangement = Arrangement.spacedBy(10.dp),
                horizontalAlignment = Alignment.CenterHorizontally
            ) {
                val nextLevel = session.activeLevel.nextOrNull()
                if (session.canLevelUp && nextLevel != null) {
                    ChunkyPillButton(
                        text = "LEVEL UP ➔ ${nextLevel.title.uppercase()}",
                        onClick = onLevelUp,
                        containerColor = PicoGold,
                        lipColor = themeColors.borderInk,
                        contentColor = JetInk,
                        stickerIcon = StickerIconKind.FORWARD_ARROW,
                        height = 54.dp,
                        fontSize = 15.sp,
                        hapticsEnabled = hapticsEnabled,
                        modifier = Modifier.fillMaxWidth(),
                        testTag = "deep_talks_level_up_button"
                    )
                }

                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(12.dp)
                ) {
                    ChunkyPillButton(
                        text = "PASS",
                        onClick = { onNextCard(true) },
                        containerColor = PicoMagenta,
                        lipColor = themeColors.borderInk,
                        contentColor = PureWhite,
                        height = 62.dp,
                        fontSize = 18.sp,
                        hapticsEnabled = hapticsEnabled,
                        modifier = Modifier.weight(0.9f),
                        testTag = "deep_talks_pass_button"
                    )
                    ChunkyPillButton(
                        text = "NEXT",
                        onClick = { onNextCard(false) },
                        containerColor = PicoLime,
                        lipColor = themeColors.borderInk,
                        contentColor = JetInk,
                        stickerIcon = StickerIconKind.FORWARD_ARROW,
                        height = 62.dp,
                        fontSize = 20.sp,
                        hapticsEnabled = hapticsEnabled,
                        modifier = Modifier.weight(1.3f),
                        testTag = "deep_talks_next_button"
                    )
                }
            }
        }
    }

    if (showSettingsSheet) {
        InGameLoserSettingsSheet(
            mode = MainGameMode.DEEP_TALKS,
            hapticsEnabled = hapticsEnabled,
            onDismiss = { showSettingsSheet = false }
        )
    }

    if (showTutorial) {
        InGameTutorialDialog(
            mode = MainGameMode.DEEP_TALKS,
            hapticsEnabled = hapticsEnabled,
            onDismiss = { showTutorial = false }
        )
    }

    if (showExitDialog) {
        PicoboomQuitSheet(
            title = "QUIT GAME?",
            subtitle = "Exit Deep Talks back to game modes?",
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

private fun levelAccentColor(level: DeepTalksLevel): Color = when (level) {
    DeepTalksLevel.LEVEL_1 -> PicoLime
    DeepTalksLevel.LEVEL_2 -> PicoCobalt
    DeepTalksLevel.LEVEL_3 -> PicoViolet
}
