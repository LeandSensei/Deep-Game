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
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.statusBarsPadding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.itemsIndexed
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.IconButton
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.data.PlayerEntity
import com.example.data.PlayerGroupEntity
import com.example.data.PlayerGroupWithPlayers
import com.example.ui.components.DECK_BAND_CYCLE
import com.example.ui.components.DeepGameMascot
import com.example.ui.components.MascotKind
import com.example.ui.components.MascotMood
import com.example.ui.components.ComicSunburstBackground
import com.example.ui.components.PicoboomActionModal
import com.example.ui.components.PicoboomHubHeader
import com.example.ui.components.PicoboomInputFieldRow
import com.example.ui.components.PicoboomSolidPillButton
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
import com.example.ui.theme.PicoTeal
import com.example.ui.theme.PicoViolet
import com.example.ui.theme.PicoboomTheme
import com.example.ui.theme.PureWhite
import com.example.ui.theme.RubikFontFamily
import com.example.ui.theme.SlateBorder

@Composable
fun PlayerGroupsManagerScreen(
    groups: List<PlayerGroupWithPlayers>,
    hapticsEnabled: Boolean,
    onBack: () -> Unit,
    onCreateGroup: (String) -> Unit,
    onRenameGroup: (PlayerGroupEntity, String) -> Unit,
    onDeleteGroup: (String) -> Unit,
    onAddPlayer: (groupId: String, name: String, photoUri: Uri?) -> Unit,
    onUpdatePlayer: (PlayerEntity, String, Uri?, Boolean) -> Unit,
    onDeletePlayer: (String) -> Unit
) {
    var showCreateGroupDialog by remember { mutableStateOf(false) }
    var renamingGroup by remember { mutableStateOf<PlayerGroupEntity?>(null) }
    var deletingGroup by remember { mutableStateOf<PlayerGroupWithPlayers?>(null) }
    var addingToGroupId by remember { mutableStateOf<String?>(null) }
    var editingPlayer by remember { mutableStateOf<PlayerEntity?>(null) }
    var deletingPlayer by remember { mutableStateOf<PlayerEntity?>(null) }

    val themeColors = PicoboomTheme.colors
    val totalPlayers = remember(groups) { groups.sumOf { it.players.size } }

    ComicSunburstBackground(primaryRed = PicoGold) {
        Column(
            modifier = Modifier
                .fillMaxSize()
                .widthIn(max = 620.dp)
                .align(Alignment.Center)
                .navigationBarsPadding()
        ) {
            PicoboomHubHeader(
                title = "PLAYERS",
                accentColor = PicoViolet,
                onBack = onBack,
                actionLabel = "+ Group",
                onActionClick = { showCreateGroupDialog = true },
                actionTestTag = "players_header_new_group",
                stats = listOf(
                    StickerIconKind.FOLDER_NEW to "${groups.size} GROUPS",
                    StickerIconKind.PLAYERS_GROUP to "$totalPlayers PLAYERS"
                ),
                hapticsEnabled = hapticsEnabled,
                bannerArt = {
                    DeepGameMascot(
                        kind = MascotKind.SPOTLIGHT_BUD,
                        mood = MascotMood.CELEBRATING,
                        size = 64.dp,
                        animate = false
                    )
                }
            )

            LazyColumn(
                modifier = Modifier
                    .weight(1f)
                    .fillMaxWidth(),
                contentPadding = PaddingValues(horizontal = 20.dp, vertical = 10.dp),
                verticalArrangement = Arrangement.spacedBy(14.dp)
            ) {
                itemsIndexed(groups, key = { _, gw -> gw.group.id }) { idx, gw ->
                    val accent = DECK_BAND_CYCLE[idx % DECK_BAND_CYCLE.size]
                    Surface(
                        shape = RoundedCornerShape(24.dp),
                        color = themeColors.surfaceCard,
                        border = BorderStroke(1.dp, themeColors.subtleBorder),
                        modifier = Modifier.fillMaxWidth()
                    ) {
                        Column(
                            modifier = Modifier.padding(16.dp),
                            verticalArrangement = Arrangement.spacedBy(10.dp)
                        ) {
                            Row(
                                modifier = Modifier.fillMaxWidth(),
                                horizontalArrangement = Arrangement.SpaceBetween,
                                verticalAlignment = Alignment.CenterVertically
                            ) {
                                Row(
                                    verticalAlignment = Alignment.CenterVertically,
                                    modifier = Modifier.weight(1f)
                                ) {
                                    Box(
                                        modifier = Modifier
                                            .size(12.dp)
                                            .clip(CircleShape)
                                            .background(accent)
                                    )
                                    Spacer(modifier = Modifier.width(10.dp))
                                    Column {
                                        Text(
                                            text = gw.group.name,
                                            fontFamily = RubikFontFamily,
                                            fontWeight = FontWeight.Bold,
                                            fontSize = 17.sp,
                                            letterSpacing = (-0.15).sp,
                                            color = themeColors.primaryText
                                        )
                                        Text(
                                            text = "${gw.players.size} players",
                                            fontFamily = NunitoFontFamily,
                                            fontWeight = FontWeight.Normal,
                                            fontSize = 13.sp,
                                            color = themeColors.mutedCaption
                                        )
                                    }
                                }
                                Row(verticalAlignment = Alignment.CenterVertically) {
                                    IconButton(onClick = { addingToGroupId = gw.group.id }) {
                                        StickerIcon(
                                            kind = StickerIconKind.ADD_PLUS,
                                            size = 28.dp,
                                            stickerHalo = true,
                                            contentDescription = "Add Player"
                                        )
                                    }
                                    IconButton(onClick = { renamingGroup = gw.group }) {
                                        StickerIcon(
                                            kind = StickerIconKind.EDIT_PENCIL,
                                            size = 26.dp,
                                            stickerHalo = true,
                                            contentDescription = "Rename Group"
                                        )
                                    }
                                    IconButton(onClick = { deletingGroup = gw }) {
                                        StickerIcon(
                                            kind = StickerIconKind.TRASH_DELETE,
                                            size = 26.dp,
                                            stickerHalo = true,
                                            contentDescription = "Delete Group"
                                        )
                                    }
                                }
                            }

                            if (gw.players.isEmpty()) {
                                Surface(
                                    shape = RoundedCornerShape(16.dp),
                                    color = themeColors.surfaceInput,
                                    modifier = Modifier
                                        .fillMaxWidth()
                                        .clip(RoundedCornerShape(16.dp))
                                        .clickable { addingToGroupId = gw.group.id }
                                ) {
                                    Text(
                                        text = "Tap + to add your first player",
                                        fontFamily = NunitoFontFamily,
                                        fontWeight = FontWeight.Normal,
                                        fontSize = 14.sp,
                                        color = themeColors.mutedCaption,
                                        modifier = Modifier.padding(horizontal = 14.dp, vertical = 12.dp)
                                    )
                                }
                            } else {
                                gw.players.forEach { player ->
                                    Surface(
                                        shape = RoundedCornerShape(18.dp),
                                        color = themeColors.surfaceInput,
                                        border = BorderStroke(1.dp, themeColors.divider),
                                        modifier = Modifier.fillMaxWidth()
                                    ) {
                                        Row(
                                            modifier = Modifier
                                                .fillMaxWidth()
                                                .padding(start = 12.dp, end = 6.dp, top = 6.dp, bottom = 6.dp),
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
                                                    size = 38.dp
                                                )
                                                Spacer(modifier = Modifier.width(12.dp))
                                                Text(
                                                    text = player.name,
                                                    fontFamily = RubikFontFamily,
                                                    fontWeight = FontWeight.Bold,
                                                    fontSize = 16.sp,
                                                    color = themeColors.primaryText
                                                )
                                            }
                                            Row {
                                                IconButton(onClick = { editingPlayer = player }) {
                                                    StickerIcon(
                                                        kind = StickerIconKind.EDIT_PENCIL,
                                                        size = 22.dp,
                                                        contentDescription = "Edit Player"
                                                    )
                                                }
                                                IconButton(onClick = { deletingPlayer = player }) {
                                                    StickerIcon(
                                                        kind = StickerIconKind.TRASH_DELETE,
                                                        size = 22.dp,
                                                        contentDescription = "Delete Player"
                                                    )
                                                }
                                            }
                                        }
                                    }
                                }
                            }
                        }
                    }
                }
            }

            Box(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(start = 20.dp, end = 20.dp, top = 14.dp, bottom = 26.dp)
            ) {
                PicoboomSolidPillButton(
                    text = "New group",
                    onClick = { showCreateGroupDialog = true },
                    containerColor = PicoElectricGreen,
                    contentColor = PureWhite,
                    height = 58.dp,
                    fontSize = 18.sp,
                    hapticsEnabled = hapticsEnabled,
                    modifier = Modifier.fillMaxWidth(),
                    testTag = "players_new_group_button"
                )
            }
        }
    }

    if (showCreateGroupDialog) {
        var name by remember { mutableStateOf("") }
        PicoboomActionModal(
            title = "NEW GROUP",
            subtitle = "Create a reusable squad for quick game setup.",
            headerColor = PicoViolet,
            iconKind = StickerIconKind.PLAYERS_GROUP,
            primaryLabel = "Create group",
            primaryEnabled = name.isNotBlank(),
            onPrimaryClick = {
                if (name.isNotBlank()) {
                    onCreateGroup(name)
                    showCreateGroupDialog = false
                }
            },
            dismissLabel = "Cancel",
            onDismiss = { showCreateGroupDialog = false },
            hapticsEnabled = hapticsEnabled
        ) {
            PicoboomInputFieldRow(
                value = name,
                onValueChange = { name = it },
                placeholder = "Group name (e.g. Barkada)",
                onClearOrRemove = if (name.isNotEmpty()) ({ name = "" }) else null
            )
        }
    }

    renamingGroup?.let { group ->
        var name by remember { mutableStateOf(group.name) }
        PicoboomActionModal(
            title = "RENAME GROUP",
            headerColor = PicoCobalt,
            iconKind = StickerIconKind.EDIT_PENCIL,
            primaryLabel = "Save name",
            primaryEnabled = name.isNotBlank(),
            onPrimaryClick = {
                onRenameGroup(group, name)
                renamingGroup = null
            },
            dismissLabel = "Cancel",
            onDismiss = { renamingGroup = null },
            hapticsEnabled = hapticsEnabled
        ) {
            PicoboomInputFieldRow(
                value = name,
                onValueChange = { name = it },
                placeholder = "Group name",
                onClearOrRemove = if (name.isNotEmpty()) ({ name = "" }) else null
            )
        }
    }

    addingToGroupId?.let { gid ->
        AddPlayerModal(
            onDismiss = { addingToGroupId = null },
            onAdd = { pName, photoUri ->
                onAddPlayer(gid, pName, photoUri)
                addingToGroupId = null
            }
        )
    }

    editingPlayer?.let { player ->
        var name by remember { mutableStateOf(player.name) }
        var pickedUri by remember { mutableStateOf<Uri?>(null) }
        var clearPhoto by remember { mutableStateOf(false) }

        val picker = rememberLauncherForActivityResult(
            contract = ActivityResultContracts.PickVisualMedia()
        ) { uri: Uri? ->
            if (uri != null) {
                pickedUri = uri
                clearPhoto = false
            }
        }

        PicoboomActionModal(
            title = "EDIT PLAYER",
            headerColor = PicoTeal,
            iconKind = StickerIconKind.CAMERA_SNAP,
            primaryLabel = "Save changes",
            primaryEnabled = name.isNotBlank(),
            onPrimaryClick = {
                if (name.isNotBlank()) {
                    onUpdatePlayer(player, name, pickedUri, clearPhoto)
                    editingPlayer = null
                }
            },
            dismissLabel = "Cancel",
            onDismiss = { editingPlayer = null },
            hapticsEnabled = hapticsEnabled
        ) {
            Column(
                modifier = Modifier.fillMaxWidth(),
                horizontalAlignment = Alignment.CenterHorizontally,
                verticalArrangement = Arrangement.spacedBy(10.dp)
            ) {
                Surface(
                    onClick = { picker.launch(PickVisualMediaRequest(ActivityResultContracts.PickVisualMedia.ImageOnly)) },
                    shape = CircleShape,
                    color = if (pickedUri != null) PicoElectricGreen else themeColors.surfaceInput,
                    border = BorderStroke(2.5.dp, if (pickedUri != null) PicoLimeLip else SlateBorder),
                    modifier = Modifier.size(72.dp)
                ) {
                    Box(contentAlignment = Alignment.Center) {
                        StickerIcon(
                            kind = if (pickedUri != null) StickerIconKind.CHECK_YES else StickerIconKind.CAMERA_SNAP,
                            size = 30.dp,
                            contentDescription = "Change Photo"
                        )
                    }
                }
                if (player.photoDataUrl.isNotBlank() && !clearPhoto && pickedUri == null) {
                    TextButton(onClick = { clearPhoto = true }) {
                        Text(
                            text = "Remove Photo",
                            fontFamily = NunitoFontFamily,
                            fontWeight = FontWeight.Bold,
                            fontSize = 13.sp,
                            color = themeColors.mutedCaption
                        )
                    }
                }
                PicoboomInputFieldRow(
                    value = name,
                    onValueChange = { name = it },
                    placeholder = "Player name",
                    onClearOrRemove = if (name.isNotEmpty()) ({ name = "" }) else null
                )
            }
        }
    }

    deletingGroup?.let { gw ->
        PicoboomActionModal(
            title = "DELETE GROUP?",
            subtitle = "Removes '${gw.group.name}' and its ${gw.players.size} players.",
            headerColor = PicoCrimsonSplash,
            iconKind = StickerIconKind.TRASH_DELETE,
            primaryLabel = "Delete group",
            primaryButtonColor = PicoCrimsonSplash,
            primaryButtonContentColor = PureWhite,
            onPrimaryClick = {
                onDeleteGroup(gw.group.id)
                deletingGroup = null
            },
            dismissLabel = "Cancel",
            onDismiss = { deletingGroup = null },
            hapticsEnabled = hapticsEnabled
        )
    }

    deletingPlayer?.let { player ->
        PicoboomActionModal(
            title = "REMOVE ${player.name.uppercase()}?",
            subtitle = "Removes this player from their group.",
            headerColor = PicoCrimsonSplash,
            iconKind = StickerIconKind.TRASH_DELETE,
            primaryLabel = "Remove player",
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
