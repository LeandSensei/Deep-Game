package com.example.ui.screens

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.border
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
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.safeDrawing
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.layout.windowInsetsPadding
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.Check
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.material3.minimumInteractiveComponentSize
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.hapticfeedback.HapticFeedbackType
import androidx.compose.ui.platform.LocalHapticFeedback
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.semantics.selected
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.data.DeckCodec
import com.example.data.SpectrumPairEntity
import com.example.ui.components.ComicSunburstBackground
import com.example.ui.components.PicoboomActionModal
import com.example.ui.components.PicoboomBackButton
import com.example.ui.components.PicoboomDisplayText
import com.example.ui.components.PicoboomInputFieldRow
import com.example.ui.components.PicoboomSolidPillButton
import com.example.ui.components.StickerIcon
import com.example.ui.components.StickerIconKind
import com.example.ui.theme.JetInk
import com.example.ui.theme.NunitoFontFamily
import com.example.ui.theme.PicoCobalt
import com.example.ui.theme.PicoElectricGreen
import com.example.ui.theme.PicoGold
import com.example.ui.theme.PicoMagenta
import com.example.ui.theme.PicoTeal
import com.example.ui.theme.PicoboomTheme
import com.example.ui.theme.PureWhite
import com.example.ui.theme.RubikFontFamily
import com.example.ui.theme.picoboomSuccessTextOnStage

@Composable
fun SpectrumManagerScreen(
    pairs: List<SpectrumPairEntity>,
    hapticsEnabled: Boolean,
    onBack: () -> Unit,
    onAddPair: (left: String, right: String) -> Unit,
    onUpdatePair: (SpectrumPairEntity) -> Unit,
    onToggleSelected: (SpectrumPairEntity) -> Unit,
    onToggleFavorite: (SpectrumPairEntity) -> Unit,
    onSetAllSelected: (Boolean) -> Unit,
    onDeletePair: (String) -> Unit,
    onBulkImport: (String) -> Int
) {
    var searchQuery by remember { mutableStateOf("") }
    var showAddDialog by remember { mutableStateOf(false) }
    var editingPair by remember { mutableStateOf<SpectrumPairEntity?>(null) }
    var deletingPair by remember { mutableStateOf<SpectrumPairEntity?>(null) }
    var showBulkDialog by remember { mutableStateOf(false) }

    val filtered = remember(pairs, searchQuery) {
        val q = searchQuery.trim()
        if (q.isEmpty()) pairs
        else pairs.filter {
            it.leftExtreme.contains(q, ignoreCase = true) ||
                it.rightExtreme.contains(q, ignoreCase = true)
        }
    }

    val activeCount = pairs.count { it.isSelected }
    val themeColors = PicoboomTheme.colors
    val haptic = LocalHapticFeedback.current
    val linkColor = if (themeColors.isDark) PicoTeal else PicoCobalt

    ComicSunburstBackground(primaryRed = PicoGold) {
        Column(
            modifier = Modifier
                .fillMaxSize()
                .windowInsetsPadding(WindowInsets.safeDrawing)
                .widthIn(max = 620.dp)
                .align(Alignment.Center)
        ) {
            // Minimal Picoboom Header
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
                    testTag = "spectrum_manager_back"
                )
                PicoboomDisplayText(
                    text = "SPECTRUMS",
                    fontSize = 24.sp,
                    fillColor = themeColors.primaryText
                )
                Surface(
                    onClick = {
                        if (hapticsEnabled) haptic.performHapticFeedback(HapticFeedbackType.TextHandleMove)
                        onSetAllSelected(activeCount < pairs.size)
                    },
                    shape = RoundedCornerShape(50),
                    color = themeColors.pillMutedBg,
                    border = BorderStroke(1.dp, themeColors.subtleBorder),
                    modifier = Modifier
                        .minimumInteractiveComponentSize()
                        .heightIn(min = 48.dp)
                ) {
                    Box(
                        contentAlignment = Alignment.Center,
                        modifier = Modifier.padding(horizontal = 14.dp)
                    ) {
                        Text(
                            text = if (activeCount < pairs.size) "All On" else "Clear",
                            fontFamily = RubikFontFamily,
                            fontWeight = FontWeight.Bold,
                            fontSize = 13.sp,
                            color = themeColors.primaryText
                        )
                    }
                }
            }

            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 20.dp),
                verticalArrangement = Arrangement.spacedBy(10.dp)
            ) {
                Text(
                    text = "$activeCount of ${pairs.size} spectrum pairs active",
                    fontFamily = NunitoFontFamily,
                    fontWeight = FontWeight.Bold,
                    fontSize = 13.sp,
                    color = themeColors.mutedCaption,
                    modifier = Modifier.align(Alignment.CenterHorizontally)
                )

                PicoboomInputFieldRow(
                    value = searchQuery,
                    onValueChange = { searchQuery = it },
                    placeholder = "Search spectrum pairs...",
                    leading = {
                        StickerIcon(kind = StickerIconKind.SEARCH_GLASS, size = 22.dp)
                    },
                    onClearOrRemove = if (searchQuery.isNotEmpty()) { { searchQuery = "" } } else null
                )
            }

            Spacer(modifier = Modifier.height(10.dp))

            if (filtered.isEmpty()) {
                Box(modifier = Modifier.weight(1f).fillMaxWidth(), contentAlignment = Alignment.Center) {
                    Column(
                        horizontalAlignment = Alignment.CenterHorizontally,
                        verticalArrangement = Arrangement.spacedBy(8.dp)
                    ) {
                        Text(
                            text = if (searchQuery.isNotBlank()) "No pairs match \"$searchQuery\"" else "No spectrum pairs yet",
                            fontFamily = RubikFontFamily,
                            fontWeight = FontWeight.Bold,
                            fontSize = 16.sp,
                            color = themeColors.mutedCaption
                        )
                        if (searchQuery.isNotBlank()) {
                            TextButton(
                                onClick = { searchQuery = "" },
                                colors = ButtonDefaults.textButtonColors(contentColor = linkColor)
                            ) {
                                Text("Clear Search", fontFamily = RubikFontFamily, fontWeight = FontWeight.Bold)
                            }
                        }
                    }
                }
            } else {
                LazyColumn(
                    modifier = Modifier
                        .weight(1f)
                        .fillMaxWidth(),
                    contentPadding = PaddingValues(horizontal = 20.dp, vertical = 4.dp),
                    verticalArrangement = Arrangement.spacedBy(10.dp)
                ) {
                    items(filtered, key = { it.id }) { pair ->
                        val rowBg = if (pair.isSelected) {
                            if (themeColors.isDark) themeColors.surfaceInput else Color(0xFFFFF8D6)
                        } else {
                            themeColors.surfaceCard
                        }
                        Surface(
                            shape = RoundedCornerShape(20.dp),
                            color = rowBg,
                            border = BorderStroke(
                                width = if (pair.isSelected) 2.dp else 1.dp,
                                color = if (pair.isSelected) themeColors.primaryText else themeColors.subtleBorder
                            ),
                            modifier = Modifier
                                .fillMaxWidth()
                                .minimumInteractiveComponentSize()
                                .clip(RoundedCornerShape(20.dp))
                                .semantics { this.selected = pair.isSelected }
                                .clickable(role = Role.Checkbox) {
                                    if (hapticsEnabled) haptic.performHapticFeedback(HapticFeedbackType.TextHandleMove)
                                    onToggleSelected(pair)
                                }
                        ) {
                            Row(
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .padding(horizontal = 14.dp, vertical = 10.dp),
                                verticalAlignment = Alignment.CenterVertically
                            ) {
                                Box(
                                    modifier = Modifier
                                        .size(26.dp)
                                        .clip(CircleShape)
                                        .background(if (pair.isSelected) themeColors.primaryText else Color.Transparent)
                                        .border(
                                            width = 2.dp,
                                            color = if (pair.isSelected) themeColors.primaryText else themeColors.subtleBorder,
                                            shape = CircleShape
                                        ),
                                    contentAlignment = Alignment.Center
                                ) {
                                    if (pair.isSelected) {
                                        Icon(
                                            imageVector = Icons.Rounded.Check,
                                            contentDescription = null,
                                            tint = if (themeColors.isDark) JetInk else PureWhite,
                                            modifier = Modifier.size(16.dp)
                                        )
                                    }
                                }
                                Spacer(modifier = Modifier.width(12.dp))
                                Text(
                                    text = "${pair.leftExtreme}  ◄─►  ${pair.rightExtreme}",
                                    fontFamily = RubikFontFamily,
                                    fontWeight = FontWeight.Bold,
                                    fontSize = 14.sp,
                                    color = themeColors.primaryText,
                                    maxLines = 2,
                                    overflow = TextOverflow.Ellipsis,
                                    modifier = Modifier.weight(1f)
                                )
                                IconButton(onClick = { onToggleFavorite(pair) }) {
                                    StickerIcon(
                                        kind = if (pair.isFavorite) StickerIconKind.STAR_FAVORITE else StickerIconKind.STAR_OUTLINE,
                                        size = 22.dp,
                                        contentDescription = "Favorite"
                                    )
                                }
                                IconButton(onClick = { editingPair = pair }) {
                                    StickerIcon(kind = StickerIconKind.EDIT_PENCIL, size = 20.dp, contentDescription = "Edit Pair")
                                }
                                IconButton(onClick = { deletingPair = pair }) {
                                    StickerIcon(kind = StickerIconKind.TRASH_DELETE, size = 20.dp, contentDescription = "Delete Pair")
                                }
                            }
                        }
                    }
                }
            }

            // Sticky Bottom Bar
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .navigationBarsPadding()
                    .padding(horizontal = 20.dp, vertical = 14.dp),
                horizontalArrangement = Arrangement.spacedBy(12.dp)
            ) {
                PicoboomSolidPillButton(
                    text = "Import",
                    onClick = { showBulkDialog = true },
                    containerColor = themeColors.pillMutedBg,
                    contentColor = themeColors.primaryText,
                    leadingIcon = StickerIconKind.IMPORT_LIST,
                    height = 56.dp,
                    fontSize = 15.sp,
                    hapticsEnabled = hapticsEnabled,
                    modifier = Modifier.weight(1f),
                    testTag = "spectrum_bulk_import_button"
                )
                PicoboomSolidPillButton(
                    text = "Add Pair",
                    onClick = { showAddDialog = true },
                    containerColor = PicoElectricGreen,
                    contentColor = JetInk,
                    leadingIcon = StickerIconKind.ADD_PLUS,
                    height = 56.dp,
                    fontSize = 15.sp,
                    hapticsEnabled = hapticsEnabled,
                    modifier = Modifier.weight(1f),
                    testTag = "spectrum_add_pair_button"
                )
            }
        }
    }

    if (showAddDialog) {
        SpectrumPairEditorDialog(
            title = "ADD SPECTRUM PAIR",
            initialLeft = "",
            initialRight = "",
            hapticsEnabled = hapticsEnabled,
            onDismiss = { showAddDialog = false },
            onSave = { l, r ->
                onAddPair(l, r)
                showAddDialog = false
            }
        )
    }

    editingPair?.let { pair ->
        SpectrumPairEditorDialog(
            title = "EDIT SPECTRUM PAIR",
            initialLeft = pair.leftExtreme,
            initialRight = pair.rightExtreme,
            hapticsEnabled = hapticsEnabled,
            onDismiss = { editingPair = null },
            onSave = { l, r ->
                onUpdatePair(pair.copy(leftExtreme = l.trim(), rightExtreme = r.trim()))
                editingPair = null
            }
        )
    }

    if (showBulkDialog) {
        var raw by remember { mutableStateOf("") }
        val count = remember(raw) { DeckCodec.parseBulkSpectrumPairs(raw).size }

        PicoboomActionModal(
            title = "BULK IMPORT PAIRS",
            subtitle = "Enter 1 pair per line: Left | Right",
            headerColor = PicoCobalt,
            iconKind = StickerIconKind.IMPORT_LIST,
            primaryLabel = "Import ($count)",
            primaryEnabled = count > 0,
            primaryButtonColor = PicoElectricGreen,
            primaryButtonContentColor = JetInk,
            onPrimaryClick = {
                if (onBulkImport(raw) > 0) showBulkDialog = false
            },
            dismissLabel = "Cancel",
            onDismiss = { showBulkDialog = false },
            hapticsEnabled = hapticsEnabled,
            bodyContent = {
                PicoboomInputFieldRow(
                    value = raw,
                    onValueChange = { raw = it },
                    placeholder = "Red Flag | Green Flag\nKuripot | Galante",
                    singleLine = false
                )
                Text(
                    text = "Ready: $count pairs",
                    fontFamily = NunitoFontFamily,
                    fontWeight = FontWeight.Bold,
                    fontSize = 13.sp,
                    color = if (count > 0) picoboomSuccessTextOnStage(themeColors.isDark) else themeColors.mutedCaption
                )
            }
        )
    }

    deletingPair?.let { pair ->
        PicoboomActionModal(
            title = "DELETE PAIR?",
            subtitle = "${pair.leftExtreme} ◄─► ${pair.rightExtreme}",
            headerColor = PicoMagenta,
            iconKind = StickerIconKind.TRASH_DELETE,
            primaryLabel = "Delete",
            primaryButtonColor = PicoMagenta,
            primaryButtonContentColor = PureWhite,
            onPrimaryClick = {
                onDeletePair(pair.id)
                deletingPair = null
            },
            dismissLabel = "Cancel",
            onDismiss = { deletingPair = null },
            hapticsEnabled = hapticsEnabled
        )
    }
}

@Composable
private fun SpectrumPairEditorDialog(
    title: String,
    initialLeft: String,
    initialRight: String,
    hapticsEnabled: Boolean,
    onDismiss: () -> Unit,
    onSave: (String, String) -> Unit
) {
    var left by remember { mutableStateOf(initialLeft) }
    var right by remember { mutableStateOf(initialRight) }
    val valid = left.isNotBlank() && right.isNotBlank()

    PicoboomActionModal(
        title = title,
        subtitle = "Set the two opposing ends of the dial.",
        headerColor = PicoTeal,
        iconKind = StickerIconKind.EDIT_PENCIL,
        primaryLabel = "Save Pair",
        primaryEnabled = valid,
        primaryButtonColor = PicoElectricGreen,
        primaryButtonContentColor = JetInk,
        onPrimaryClick = { if (valid) onSave(left, right) },
        dismissLabel = "Cancel",
        onDismiss = onDismiss,
        hapticsEnabled = hapticsEnabled,
        bodyContent = {
            PicoboomInputFieldRow(
                value = left,
                onValueChange = { left = it },
                placeholder = "Left extreme (0°)",
                onClearOrRemove = if (left.isNotEmpty()) { { left = "" } } else null
            )
            PicoboomInputFieldRow(
                value = right,
                onValueChange = { right = it },
                placeholder = "Right extreme (180°)",
                onClearOrRemove = if (right.isNotEmpty()) { { right = "" } } else null
            )
        }
    )
}
