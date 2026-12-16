package com.example.ui.screens

import android.net.Uri
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.PickVisualMediaRequest
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.WindowInsets
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.safeDrawing
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.statusBarsPadding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.layout.windowInsetsPadding
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.Close
import androidx.compose.material3.Icon
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.minimumInteractiveComponentSize
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.clipToBounds
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.hapticfeedback.HapticFeedbackType
import androidx.compose.ui.platform.LocalHapticFeedback
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.R
import com.example.data.DeckFull
import com.example.data.PlayerEntity
import com.example.data.PlayerGroupWithPlayers
import com.example.audio.HeaderMuteButton
import com.example.ui.components.ComicSunburstBackground
import com.example.ui.components.DeepGameMascot
import com.example.ui.components.DragAndDropTeamAssigner
import com.example.ui.components.LocalActiveGameTheme
import com.example.ui.components.MascotKind
import com.example.ui.components.MascotMood
import com.example.ui.components.PicoboomActionModal
import com.example.ui.components.PicoboomBackButton
import com.example.ui.components.PicoboomInputFieldRow
import com.example.ui.components.PicoboomSelectionRow
import com.example.ui.components.PicoboomSolidPillButton
import com.example.ui.components.PicoboomStickyBottomActionBar
import com.example.ui.components.PlayerAvatar
import com.example.ui.components.StickerIcon
import com.example.ui.components.StickerIconKind
import com.example.ui.theme.JetInk
import com.example.ui.theme.NunitoFontFamily
import com.example.ui.theme.PicoCobalt
import com.example.ui.theme.PicoCrimsonSplash
import com.example.ui.theme.PicoElectricGreen
import com.example.ui.theme.PicoGold
import com.example.ui.theme.PicoLimeLip
import com.example.ui.theme.PicoMagenta
import com.example.ui.theme.PicoTeal
import com.example.ui.theme.PicoViolet
import com.example.ui.theme.PicoboomTheme
import com.example.ui.theme.PureWhite
import com.example.ui.theme.RubikFontFamily
import com.example.ui.theme.SlateBorder

/**
 * Player Setup screen styled directly after Picoboom's "Who's playing?" form (Screenshot 114534):
 * Clean stage, left back arrow, centered bold "Who's playing?" heading, saved-group filter pills,
 * sleek rounded player rows with circular X buttons, helper hint, and sticky bottom bar
 * with wide Start! pill + circular electric-green (+) FAB.
 */
@Composable
fun TodGroupSetupScreen(
    groups: List<PlayerGroupWithPlayers>,
    selectedGroupId: String?,
    selectedStartingPlayerId: String?,
    roleBadgeText: String = "GOES FIRST",
    confirmButtonText: String = stringResource(id = R.string.btn_confirm),
    enableTeamAssigner: Boolean = false,
    hapticsEnabled: Boolean,
    onBack: () -> Unit,
    onSelectGroup: (String) -> Unit,
    onSelectStartingPlayer: (String) -> Unit,
    onCreateGroup: (name: String) -> Unit,
    onAddPlayer: (groupId: String, name: String, photoUri: Uri?) -> Unit,
    onDeletePlayer: (playerId: String) -> Unit,
    onConfirm: () -> Unit
) {
    val themeColors = PicoboomTheme.colors
    val haptic = LocalHapticFeedback.current
    val activeGroup = groups.find { it.group.id == selectedGroupId } ?: groups.firstOrNull()
    var showCreateGroupDialog by remember { mutableStateOf(false) }
    var showAddPlayerDialog by remember { mutableStateOf(false) }
    var deletingPlayer by remember { mutableStateOf<PlayerEntity?>(null) }
    var teamBPlayerIds by remember(activeGroup?.group?.id, activeGroup?.players?.size) {
        val list = activeGroup?.players.orEmpty()
        mutableStateOf(list.mapIndexedNotNull { idx, p -> if (idx % 2 == 1) p.id else null }.toSet())
    }

    val canConfirm = activeGroup != null && activeGroup.players.size >= 2
    val activeMode = LocalActiveGameTheme.current.mode
    val setupMascot = activeMode?.let { mascotForMode(it) } ?: MascotKind.BLAZE_STAR

    ComicSunburstBackground(primaryRed = PicoGold, mode = activeMode) {
        Column(
            modifier = Modifier
                .fillMaxSize()
                .statusBarsPadding()
                .widthIn(max = 580.dp)
                .align(Alignment.Center)
        ) {
            // Top bar: Back arrow + top-right "+ Group" pill & mute toggle
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 16.dp, vertical = 10.dp),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                PicoboomBackButton(
                    onClick = onBack,
                    hapticsEnabled = hapticsEnabled,
                    testTag = "tod_group_back"
                )
                Row(
                    horizontalArrangement = Arrangement.spacedBy(8.dp),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Surface(
                        shape = RoundedCornerShape(50),
                        color = themeColors.surfaceCard,
                        border = BorderStroke(1.dp, themeColors.subtleBorder),
                        modifier = Modifier
                            .minimumInteractiveComponentSize()
                            .clip(RoundedCornerShape(50))
                            .testTag("tod_new_group_button")
                            .clickable { showCreateGroupDialog = true }
                    ) {
                        Text(
                            text = "+ Group",
                            fontFamily = RubikFontFamily,
                            fontWeight = FontWeight.Bold,
                            fontSize = 13.sp,
                            color = themeColors.primaryText,
                            modifier = Modifier.padding(horizontal = 14.dp, vertical = 9.dp)
                        )
                    }
                    HeaderMuteButton(sizeDp = 42)
                }
            }

            if (activeGroup == null) {
                Box(
                    modifier = Modifier
                        .weight(1f)
                        .fillMaxWidth()
                        .padding(horizontal = 24.dp),
                    contentAlignment = Alignment.Center
                ) {
                    Column(
                        horizontalAlignment = Alignment.CenterHorizontally,
                        verticalArrangement = Arrangement.spacedBy(12.dp)
                    ) {
                        DeepGameMascot(
                            kind = setupMascot,
                            mood = MascotMood.WARM,
                            size = 56.dp,
                            animate = true
                        )
                        Text(
                            text = "Who's playing?",
                            fontFamily = RubikFontFamily,
                            fontWeight = FontWeight.Black,
                            fontSize = 30.sp,
                            color = themeColors.primaryText,
                            textAlign = TextAlign.Center
                        )
                        PicoboomSolidPillButton(
                            text = "Create first group",
                            onClick = { showCreateGroupDialog = true },
                            containerColor = PicoElectricGreen,
                            contentColor = PureWhite,
                            height = 56.dp,
                            hapticsEnabled = hapticsEnabled
                        )
                    }
                }
            } else {
                LazyColumn(
                    modifier = Modifier
                        .weight(1f)
                        .fillMaxWidth()
                        .clipToBounds(),
                    contentPadding = PaddingValues(start = 20.dp, end = 20.dp, top = 4.dp, bottom = 24.dp),
                    verticalArrangement = Arrangement.spacedBy(10.dp)
                ) {
                    item(key = "setup_header") {
                        Column(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalAlignment = Alignment.CenterHorizontally
                        ) {
                            DeepGameMascot(
                                kind = setupMascot,
                                mood = MascotMood.WARM,
                                size = 56.dp,
                                animate = true
                            )
                            Text(
                                text = "Who's playing?",
                                fontFamily = RubikFontFamily,
                                fontWeight = FontWeight.Black,
                                fontSize = 30.sp,
                                color = themeColors.primaryText,
                                textAlign = TextAlign.Center,
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .padding(horizontal = 4.dp, vertical = 6.dp)
                            )
                            if (groups.isNotEmpty()) {
                                LazyRow(
                                    contentPadding = PaddingValues(vertical = 6.dp),
                                    horizontalArrangement = Arrangement.spacedBy(8.dp),
                                    modifier = Modifier.fillMaxWidth()
                                ) {
                                    items(groups, key = { it.group.id }) { gw ->
                                        val selected = gw.group.id == activeGroup.group.id
                                        Surface(
                                            shape = RoundedCornerShape(50),
                                            color = if (selected) themeColors.highContrastCtaBg else themeColors.surfaceCard,
                                            border = BorderStroke(
                                                1.dp,
                                                if (selected) themeColors.highContrastCtaBg else themeColors.subtleBorder
                                            ),
                                            modifier = Modifier
                                                .height(40.dp)
                                                .clip(RoundedCornerShape(50))
                                                .clickable {
                                                    if (hapticsEnabled) haptic.performHapticFeedback(HapticFeedbackType.TextHandleMove)
                                                    onSelectGroup(gw.group.id)
                                                }
                                        ) {
                                            Box(
                                                contentAlignment = Alignment.Center,
                                                modifier = Modifier.padding(horizontal = 16.dp)
                                            ) {
                                                Text(
                                                    text = "${gw.group.name} (${gw.players.size})",
                                                    fontFamily = RubikFontFamily,
                                                    fontWeight = FontWeight.Bold,
                                                    fontSize = 13.sp,
                                                    color = if (selected) themeColors.highContrastCtaFg else themeColors.primaryText
                                                )
                                            }
                                        }
                                    }
                                }
                            }
                        }
                    }
                    if (enableTeamAssigner && activeGroup.players.size >= 2) {
                        item(key = "team_assigner_board") {
                            DragAndDropTeamAssigner(
                                players = activeGroup.players,
                                isTeamB = { p -> p.id in teamBPlayerIds },
                                onAssignToTeamB = { playerId, toTeamB ->
                                    teamBPlayerIds = if (toTeamB) {
                                        teamBPlayerIds + playerId
                                    } else {
                                        teamBPlayerIds - playerId
                                    }
                                },
                                teamALabel = "TEAM A",
                                teamBLabel = "TEAM B",
                                teamAColor = PicoMagenta,
                                teamBColor = PicoCobalt,
                                hapticsEnabled = hapticsEnabled
                            )
                        }
                    }
                    items(activeGroup.players, key = { it.id }) { player ->
                        val isStarter = player.id == selectedStartingPlayerId ||
                            (selectedStartingPlayerId == null && activeGroup.players.firstOrNull()?.id == player.id)

                        Surface(
                            shape = RoundedCornerShape(20.dp),
                            color = themeColors.surfaceInput,
                            border = BorderStroke(
                                width = if (isStarter) 2.dp else 1.dp,
                                color = if (isStarter) themeColors.primaryText else themeColors.subtleBorder
                            ),
                            modifier = Modifier
                                .fillMaxWidth()
                                .minimumInteractiveComponentSize()
                                .clip(RoundedCornerShape(20.dp))
                                .clickable {
                                    if (hapticsEnabled) haptic.performHapticFeedback(HapticFeedbackType.TextHandleMove)
                                    onSelectStartingPlayer(player.id)
                                }
                        ) {
                            Row(
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .padding(horizontal = 16.dp, vertical = 12.dp),
                                verticalAlignment = Alignment.CenterVertically,
                                horizontalArrangement = Arrangement.SpaceBetween
                            ) {
                                Row(
                                    verticalAlignment = Alignment.CenterVertically,
                                    modifier = Modifier.weight(1f)
                                ) {
                                    PlayerAvatar(
                                        name = player.name,
                                        photoDataUrl = player.photoDataUrl,
                                        size = 40.dp
                                    )
                                    Spacer(modifier = Modifier.width(12.dp))
                                    Column(modifier = Modifier.weight(1f)) {
                                        Text(
                                            text = player.name,
                                            fontFamily = RubikFontFamily,
                                            fontWeight = FontWeight.Bold,
                                            fontSize = 17.sp,
                                            color = themeColors.primaryText,
                                            maxLines = 1,
                                            overflow = TextOverflow.Ellipsis
                                        )
                                        if (isStarter) {
                                            Text(
                                                text = roleBadgeText,
                                                fontFamily = RubikFontFamily,
                                                fontWeight = FontWeight.Black,
                                                fontSize = 11.sp,
                                                color = if (themeColors.isDark) PicoGold else PicoCobalt
                                            )
                                        }
                                    }
                                }

                                Box(
                                    modifier = Modifier
                                        .size(48.dp)
                                        .clip(CircleShape)
                                        .clickable(role = Role.Button) { deletingPlayer = player },
                                    contentAlignment = Alignment.Center
                                ) {
                                    Box(
                                        modifier = Modifier
                                            .size(32.dp)
                                            .clip(CircleShape)
                                            .background(if (themeColors.isDark) Color(0xFF42424C) else Color(0xFFD2D2DE)),
                                        contentAlignment = Alignment.Center
                                    ) {
                                        Icon(
                                            imageVector = Icons.Rounded.Close,
                                            contentDescription = "Remove ${player.name}",
                                            tint = if (themeColors.isDark) PureWhite else JetInk,
                                            modifier = Modifier.size(16.dp)
                                        )
                                    }
                                }
                            }
                        }
                    }

                    item {
                        Text(
                            text = if (activeGroup.players.size < 2) {
                                "Requires at least 2 players"
                            } else {
                                "Tap any player to pick who goes first"
                            },
                            fontFamily = NunitoFontFamily,
                            fontWeight = FontWeight.Bold,
                            fontSize = 13.sp,
                            color = themeColors.mutedCaption,
                            textAlign = TextAlign.Center,
                            modifier = Modifier
                                .fillMaxWidth()
                                .padding(top = 8.dp, bottom = 12.dp)
                        )
                    }
                }
            }

            // Sticky Picoboom Footer: Wide Start! pill + Electric Green (+) FAB
            PicoboomStickyBottomActionBar(
                primaryLabel = if (canConfirm) confirmButtonText else "Start!",
                onPrimaryClick = onConfirm,
                primaryEnabled = canConfirm,
                onAddClick = if (activeGroup != null) ({ showAddPlayerDialog = true }) else null,
                addContentDescription = "Add player",
                hapticsEnabled = hapticsEnabled,
                primaryTestTag = "tod_group_confirm_button",
                addTestTag = "tod_add_player_fab"
            )
        }
    }

    if (showCreateGroupDialog) {
        var groupName by remember { mutableStateOf("") }
        PicoboomActionModal(
            title = "NEW PLAYER GROUP",
            headerColor = PicoViolet,
            iconKind = StickerIconKind.PLAYERS_GROUP,
            primaryLabel = "Create group",
            primaryEnabled = groupName.isNotBlank(),
            onPrimaryClick = {
                if (groupName.isNotBlank()) {
                    onCreateGroup(groupName)
                    showCreateGroupDialog = false
                }
            },
            dismissLabel = "Cancel",
            onDismiss = { showCreateGroupDialog = false },
            hapticsEnabled = hapticsEnabled
        ) {
            PicoboomInputFieldRow(
                value = groupName,
                onValueChange = { groupName = it },
                placeholder = "Group name (e.g. Barkada, Family)",
                onClearOrRemove = if (groupName.isNotEmpty()) ({ groupName = "" }) else null
            )
        }
    }

    if (showAddPlayerDialog && activeGroup != null) {
        AddPlayerModal(
            onDismiss = { showAddPlayerDialog = false },
            onAdd = { pName, photoUri ->
                onAddPlayer(activeGroup.group.id, pName, photoUri)
                showAddPlayerDialog = false
            }
        )
    }

    deletingPlayer?.let { player ->
        PicoboomActionModal(
            title = "REMOVE ${player.name.uppercase()}?",
            subtitle = "Removes them from this player group.",
            headerColor = PicoCrimsonSplash,
            iconKind = StickerIconKind.TRASH_DELETE,
            primaryLabel = "Remove",
            primaryButtonColor = PicoCrimsonSplash,
            primaryButtonContentColor = PureWhite,
            onPrimaryClick = {
                onDeletePlayer(player.id)
                deletingPlayer = null
            },
            dismissLabel = "Cancel",
            onDismiss = { deletingPlayer = null },
            hapticsEnabled = hapticsEnabled
        )
    }
}

@Composable
fun AddPlayerModal(
    initialName: String = "",
    title: String = "Add Player",
    onDismiss: () -> Unit,
    onAdd: (name: String, photoUri: Uri?) -> Unit
) {
    val themeColors = PicoboomTheme.colors
    var name by remember { mutableStateOf(initialName) }
    var pickedUri by remember { mutableStateOf<Uri?>(null) }

    val photoPicker = rememberLauncherForActivityResult(
        contract = ActivityResultContracts.PickVisualMedia()
    ) { uri: Uri? ->
        if (uri != null) pickedUri = uri
    }

    PicoboomActionModal(
        title = title.uppercase(),
        headerColor = PicoTeal,
        iconKind = StickerIconKind.PLAYERS_GROUP,
        primaryLabel = "Add player",
        primaryEnabled = name.isNotBlank(),
        onPrimaryClick = { if (name.isNotBlank()) onAdd(name, pickedUri) },
        dismissLabel = "Cancel",
        onDismiss = onDismiss
    ) {
        Column(
            modifier = Modifier.fillMaxWidth(),
            horizontalAlignment = Alignment.CenterHorizontally,
            verticalArrangement = Arrangement.spacedBy(12.dp)
        ) {
            Surface(
                onClick = { photoPicker.launch(PickVisualMediaRequest(ActivityResultContracts.PickVisualMedia.ImageOnly)) },
                shape = CircleShape,
                color = if (pickedUri != null) PicoElectricGreen else themeColors.surfaceInput,
                border = BorderStroke(2.5.dp, if (pickedUri != null) PicoLimeLip else SlateBorder),
                modifier = Modifier.size(72.dp)
            ) {
                Box(contentAlignment = Alignment.Center) {
                    StickerIcon(
                        kind = if (pickedUri != null) StickerIconKind.CHECK_YES else StickerIconKind.CAMERA_SNAP,
                        contentDescription = "Pick optional photo",
                        size = 32.dp
                    )
                }
            }
            Text(
                text = if (pickedUri != null) "Photo selected" else "Tap to add photo (optional)",
                fontFamily = NunitoFontFamily,
                fontWeight = FontWeight.Bold,
                fontSize = 13.sp,
                color = if (pickedUri != null) com.example.ui.theme.picoboomSuccessTextOnStage(themeColors.isDark) else themeColors.mutedCaption
            )
            PicoboomInputFieldRow(
                value = name,
                onValueChange = { name = it },
                placeholder = "Player name",
                onClearOrRemove = if (name.isNotEmpty()) ({ name = "" }) else null
            )
        }
    }
}

/**
 * Truth or Dare Deck Picker styled after Picoboom's crisp Selection List (Screenshot 114851):
 * Rounded 20dp rows with 2dp high-contrast border + solid checkmark circle when selected.
 */
@Composable
fun TodDeckSetupScreen(
    decks: List<DeckFull>,
    selectedDeckIds: Set<String>,
    hapticsEnabled: Boolean,
    onBack: () -> Unit,
    onOpenDeckManager: () -> Unit,
    onToggleDeck: (String) -> Unit,
    onStartGame: () -> Unit
) {
    val themeColors = PicoboomTheme.colors
    val selectedCardCount = decks.filter { it.deck.id in selectedDeckIds }.sumOf { it.totalCount }
    val activeMode = LocalActiveGameTheme.current.mode
    val setupMascot = activeMode?.let { mascotForMode(it) } ?: MascotKind.BLAZE_STAR

    ComicSunburstBackground(primaryRed = PicoGold, mode = activeMode) {
        Column(
            modifier = Modifier
                .fillMaxSize()
                .windowInsetsPadding(WindowInsets.safeDrawing)
                .widthIn(max = 580.dp)
                .align(Alignment.Center)
        ) {
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 16.dp, vertical = 10.dp),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                PicoboomBackButton(
                    onClick = onBack,
                    hapticsEnabled = hapticsEnabled,
                    testTag = "tod_deck_back"
                )
                Text(
                    text = "Pick decks",
                    fontFamily = RubikFontFamily,
                    fontWeight = FontWeight.Black,
                    fontSize = 22.sp,
                    color = themeColors.primaryText
                )
                Row(
                    horizontalArrangement = Arrangement.spacedBy(8.dp),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Surface(
                        shape = RoundedCornerShape(50),
                        color = themeColors.surfaceCard,
                        border = BorderStroke(1.dp, themeColors.subtleBorder),
                        modifier = Modifier
                            .minimumInteractiveComponentSize()
                            .clip(RoundedCornerShape(50))
                            .testTag("tod_deck_manage")
                            .clickable { onOpenDeckManager() }
                    ) {
                        Text(
                            text = "Manage",
                            fontFamily = RubikFontFamily,
                            fontWeight = FontWeight.Bold,
                            fontSize = 13.sp,
                            color = themeColors.primaryText,
                            modifier = Modifier.padding(horizontal = 14.dp, vertical = 9.dp)
                        )
                    }
                    HeaderMuteButton(sizeDp = 42)
                }
            }

            Box(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(bottom = 4.dp),
                contentAlignment = Alignment.Center
            ) {
                DeepGameMascot(
                    kind = setupMascot,
                    mood = MascotMood.WARM,
                    size = 54.dp,
                    animate = true
                )
            }

            Text(
                text = "Tap 1 or more decks to combine",
                fontFamily = NunitoFontFamily,
                fontWeight = FontWeight.Bold,
                fontSize = 14.sp,
                color = themeColors.mutedCaption,
                textAlign = TextAlign.Center,
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(bottom = 12.dp)
            )

            LazyColumn(
                modifier = Modifier
                    .weight(1f)
                    .fillMaxWidth(),
                contentPadding = PaddingValues(horizontal = 20.dp, vertical = 4.dp),
                verticalArrangement = Arrangement.spacedBy(10.dp)
            ) {
                items(decks, key = { it.deck.id }) { deckFull ->
                    val isSelected = deckFull.deck.id in selectedDeckIds
                    PicoboomSelectionRow(
                        title = deckFull.deck.name,
                        subtitle = "${deckFull.truthCount} Truth • ${deckFull.dareCount} Dare",
                        selected = isSelected,
                        onClick = { onToggleDeck(deckFull.deck.id) },
                        hapticsEnabled = hapticsEnabled,
                        testTag = "tod_deck_pick_${deckFull.deck.id}",
                        leadingContent = {
                            Box(
                                modifier = Modifier
                                    .size(44.dp)
                                    .clip(RoundedCornerShape(14.dp))
                                    .background(themeColors.surfaceInput),
                                contentAlignment = Alignment.Center
                            ) {
                                Text(text = deckFull.deck.emoji, fontSize = 24.sp)
                            }
                        }
                    )
                }
            }

            Box(
                modifier = Modifier
                    .fillMaxWidth()
                    .navigationBarsPadding()
                    .padding(horizontal = 20.dp, vertical = 14.dp)
            ) {
                PicoboomSolidPillButton(
                    text = if (selectedCardCount > 0) "Start game ($selectedCardCount cards)" else "Select a deck",
                    onClick = onStartGame,
                    enabled = selectedCardCount > 0,
                    containerColor = PicoElectricGreen,
                    contentColor = PureWhite,
                    height = 60.dp,
                    fontSize = 18.sp,
                    hapticsEnabled = hapticsEnabled,
                    modifier = Modifier.fillMaxWidth(),
                    testTag = "tod_start_game_button"
                )
            }
        }
    }
}
