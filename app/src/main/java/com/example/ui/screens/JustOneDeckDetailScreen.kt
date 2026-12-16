package com.example.ui.screens

import android.widget.Toast
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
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
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.IconButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.data.JustOneCardEntity
import com.example.data.JustOneDeckFull
import com.example.ui.components.ArcadePanelCard
import com.example.ui.components.ChunkyPillButton
import com.example.ui.components.ComicSunburstBackground
import com.example.ui.components.DoubleOutlinedStickerText
import com.example.ui.components.PicoboomActionModal
import com.example.ui.components.PicoboomInputFieldRow
import com.example.ui.components.StickerIcon
import com.example.ui.components.StickerIconButton
import com.example.ui.components.StickerIconKind
import com.example.ui.components.arcadeFieldColors
import com.example.ui.theme.JetInk
import com.example.ui.theme.NunitoFontFamily
import com.example.ui.theme.PicoCobalt
import com.example.ui.theme.PicoElectricGreen
import com.example.ui.theme.PicoGold
import com.example.ui.theme.PicoLime
import com.example.ui.theme.PicoMagenta
import com.example.ui.theme.PicoboomTheme
import com.example.ui.theme.PureWhite
import com.example.ui.theme.RubikFontFamily
import com.example.ui.theme.SlateBorder
import com.example.ui.theme.picoboomOutlineFor

@OptIn(ExperimentalLayoutApi::class)
@Composable
fun JustOneDeckDetailScreen(
    deckFull: JustOneDeckFull?,
    cards: List<JustOneCardEntity>,
    hapticsEnabled: Boolean,
    onBack: () -> Unit,
    onAddCard: (List<String>) -> Unit,
    onUpdateCard: (JustOneCardEntity) -> Unit,
    onToggleFavorite: (JustOneCardEntity) -> Unit,
    onDeleteCard: (String) -> Unit,
    onBulkImport: (String) -> Int,
    onEncodeCode: (JustOneDeckFull) -> String
) {
    val context = LocalContext.current
    var showAddDialog by remember { mutableStateOf(false) }
    var editingCard by remember { mutableStateOf<JustOneCardEntity?>(null) }
    var deletingCard by remember { mutableStateOf<JustOneCardEntity?>(null) }
    var showBulkDialog by remember { mutableStateOf(false) }
    var shareCode by remember { mutableStateOf<String?>(null) }

    val themeColors = PicoboomTheme.colors

    ComicSunburstBackground(primaryRed = themeColors.stageBg) {
        Column(
            modifier = Modifier
                .fillMaxSize()
                .windowInsetsPadding(WindowInsets.safeDrawing)
                .padding(horizontal = 20.dp, vertical = 14.dp)
                .widthIn(max = 620.dp)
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
                    testTag = "jo_detail_back"
                )
                DoubleOutlinedStickerText(
                    text = "${deckFull?.deck?.emoji ?: "💡"} ${deckFull?.deck?.name ?: "Just One"}",
                    fontSize = 21.sp,
                    fillColor = PicoLime,
                    maxLines = 1,
                    modifier = Modifier.weight(1f).padding(horizontal = 8.dp)
                )
                StickerIconButton(
                    iconKind = StickerIconKind.SHARE_SEND,
                    contentDescription = "Share Code",
                    onClick = {
                        if (deckFull != null) shareCode = onEncodeCode(deckFull)
                    },
                    containerColor = PicoLime,
                    hapticsEnabled = hapticsEnabled,
                    testTag = "jo_detail_share"
                )
            }

            Spacer(modifier = Modifier.height(10.dp))

            Text(
                text = "${cards.size} cards • 5 words per card",
                fontFamily = NunitoFontFamily,
                fontWeight = FontWeight.Bold,
                fontSize = 14.sp,
                color = themeColors.secondaryText
            )

            Spacer(modifier = Modifier.height(10.dp))

            if (cards.isEmpty()) {
                Box(
                    modifier = Modifier
                        .weight(1f)
                        .fillMaxWidth(),
                    contentAlignment = Alignment.Center
                ) {
                    Text(
                        text = "No 5-word cards yet",
                        fontFamily = RubikFontFamily,
                        fontWeight = FontWeight.Black,
                        fontSize = 17.sp,
                        color = themeColors.secondaryText
                    )
                }
            } else {
                LazyColumn(
                    modifier = Modifier
                        .weight(1f)
                        .fillMaxWidth(),
                    verticalArrangement = Arrangement.spacedBy(10.dp)
                ) {
                    items(cards, key = { it.id }) { card ->
                        ArcadePanelCard(
                            containerColor = themeColors.panelBg,
                            cornerRadius = 20.dp,
                            lipHeight = 4.dp,
                            modifier = Modifier.fillMaxWidth()
                        ) {
                            Column(modifier = Modifier.padding(14.dp)) {
                                FlowRow(
                                    horizontalArrangement = Arrangement.spacedBy(6.dp),
                                    verticalArrangement = Arrangement.spacedBy(6.dp)
                                ) {
                                    card.words.forEachIndexed { idx, w ->
                                        Surface(
                                            shape = RoundedCornerShape(12.dp),
                                            color = themeColors.stageBg,
                                            border = BorderStroke(2.dp, picoboomOutlineFor(themeColors.stageBg, SlateBorder))
                                        ) {
                                            Text(
                                                text = "${idx + 1}. $w",
                                                fontFamily = RubikFontFamily,
                                                fontWeight = FontWeight.Black,
                                                fontSize = 13.sp,
                                                color = themeColors.primaryText,
                                                modifier = Modifier.padding(horizontal = 10.dp, vertical = 6.dp)
                                            )
                                        }
                                    }
                                }
                                Row(
                                    modifier = Modifier.fillMaxWidth(),
                                    horizontalArrangement = Arrangement.End
                                ) {
                                    IconButton(onClick = { onToggleFavorite(card) }) {
                                        StickerIcon(
                                            kind = if (card.isFavorite) StickerIconKind.STAR_FAVORITE else StickerIconKind.STAR_OUTLINE,
                                            size = 24.dp,
                                            contentDescription = "Favorite"
                                        )
                                    }
                                    IconButton(onClick = { editingCard = card }) {
                                        StickerIcon(kind = StickerIconKind.EDIT_PENCIL, size = 22.dp, contentDescription = "Edit")
                                    }
                                    IconButton(onClick = { deletingCard = card }) {
                                        StickerIcon(kind = StickerIconKind.TRASH_DELETE, size = 22.dp, contentDescription = "Delete")
                                    }
                                }
                            }
                        }
                    }
                }
            }

            Spacer(modifier = Modifier.height(10.dp))

            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(10.dp)
            ) {
                ChunkyPillButton(
                    text = "BULK ADD",
                    onClick = { showBulkDialog = true },
                    containerColor = PicoCobalt,
                    lipColor = JetInk,
                    contentColor = PureWhite,
                    stickerIcon = StickerIconKind.IMPORT_LIST,
                    height = 56.dp,
                    fontSize = 16.sp,
                    hapticsEnabled = hapticsEnabled,
                    modifier = Modifier.weight(1f),
                    testTag = "jo_bulk_add_button"
                )
                ChunkyPillButton(
                    text = "ADD CARD",
                    onClick = { showAddDialog = true },
                    containerColor = PicoLime,
                    lipColor = JetInk,
                    contentColor = JetInk,
                    stickerIcon = StickerIconKind.ADD_PLUS,
                    height = 56.dp,
                    fontSize = 16.sp,
                    hapticsEnabled = hapticsEnabled,
                    modifier = Modifier.weight(1f),
                    testTag = "jo_add_card_button"
                )
            }
        }
    }

    if (showAddDialog) {
        JustOneCardEditorDialog(
            title = "New 5-Word Card",
            initialWords = listOf("", "", "", "", ""),
            onDismiss = { showAddDialog = false },
            onSave = { words ->
                onAddCard(words)
                showAddDialog = false
            }
        )
    }

    editingCard?.let { card ->
        JustOneCardEditorDialog(
            title = "Edit 5-Word Card",
            initialWords = card.words,
            onDismiss = { editingCard = null },
            onSave = { words ->
                onUpdateCard(
                    card.copy(
                        word1 = words[0],
                        word2 = words[1],
                        word3 = words[2],
                        word4 = words[3],
                        word5 = words[4]
                    )
                )
                editingCard = null
            }
        )
    }

    if (showBulkDialog) {
        var rawLines by remember { mutableStateOf("") }
        PicoboomActionModal(
            title = "BULK IMPORT CARDS",
            subtitle = "One card per line: w1 | w2 | w3 | w4 | w5",
            headerColor = PicoCobalt,
            iconKind = StickerIconKind.IMPORT_LIST,
            primaryLabel = "Import Cards",
            primaryEnabled = rawLines.isNotBlank(),
            primaryButtonColor = PicoElectricGreen,
            primaryButtonContentColor = JetInk,
            onPrimaryClick = {
                val added = onBulkImport(rawLines)
                if (added > 0) showBulkDialog = false
                else Toast.makeText(context, "Each line needs 5 words separated by |", Toast.LENGTH_SHORT).show()
            },
            dismissLabel = "Cancel",
            onDismiss = { showBulkDialog = false },
            bodyContent = {
                PicoboomInputFieldRow(
                    value = rawLines,
                    onValueChange = { rawLines = it },
                    placeholder = "Apple | River | Guitar | Orbit | Crown",
                    singleLine = false
                )
            }
        )
    }

    shareCode?.let { code ->
        PicoboomActionModal(
            title = "SHARE DECK CODE",
            subtitle = "Friends can paste this JUSTONE1 code in Deck Manager.",
            headerColor = PicoCobalt,
            iconKind = StickerIconKind.SHARE_SEND,
            primaryLabel = "Copy Share Code",
            primaryButtonColor = PicoElectricGreen,
            primaryButtonContentColor = JetInk,
            onPrimaryClick = {
                copyTextToClipboard(context, code)
                Toast.makeText(context, "JUSTONE1 code copied!", Toast.LENGTH_SHORT).show()
                shareCode = null
            },
            dismissLabel = "Close",
            onDismiss = { shareCode = null },
            bodyContent = {
                Surface(
                    shape = RoundedCornerShape(16.dp),
                    color = themeColors.surfaceInput,
                    border = BorderStroke(1.dp, themeColors.subtleBorder),
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Text(
                        text = code,
                        fontFamily = NunitoFontFamily,
                        fontWeight = FontWeight.Bold,
                        fontSize = 12.sp,
                        color = themeColors.primaryText,
                        maxLines = 5,
                        overflow = TextOverflow.Ellipsis,
                        modifier = Modifier.padding(14.dp)
                    )
                }
            }
        )
    }

    deletingCard?.let { card ->
        PicoboomActionModal(
            title = "DELETE CARD?",
            subtitle = card.words.joinToString(" • "),
            headerColor = PicoMagenta,
            iconKind = StickerIconKind.TRASH_DELETE,
            primaryLabel = "Delete Card",
            primaryButtonColor = PicoMagenta,
            primaryButtonContentColor = PureWhite,
            onPrimaryClick = {
                onDeleteCard(card.id)
                deletingCard = null
            },
            dismissLabel = "Cancel",
            onDismiss = { deletingCard = null }
        )
    }
}

@Composable
private fun JustOneCardEditorDialog(
    title: String,
    initialWords: List<String>,
    onDismiss: () -> Unit,
    onSave: (List<String>) -> Unit
) {
    var w1 by remember { mutableStateOf(initialWords.getOrElse(0) { "" }) }
    var w2 by remember { mutableStateOf(initialWords.getOrElse(1) { "" }) }
    var w3 by remember { mutableStateOf(initialWords.getOrElse(2) { "" }) }
    var w4 by remember { mutableStateOf(initialWords.getOrElse(3) { "" }) }
    var w5 by remember { mutableStateOf(initialWords.getOrElse(4) { "" }) }
    val allFilled = listOf(w1, w2, w3, w4, w5).all { it.isNotBlank() }

    PicoboomActionModal(
        title = title.uppercase(),
        subtitle = "Enter all 5 secret words for this card.",
        headerColor = PicoCobalt,
        iconKind = StickerIconKind.EDIT_PENCIL,
        primaryLabel = "Save Card",
        primaryEnabled = allFilled,
        primaryButtonColor = PicoElectricGreen,
        primaryButtonContentColor = JetInk,
        onPrimaryClick = { if (allFilled) onSave(listOf(w1, w2, w3, w4, w5)) },
        dismissLabel = "Cancel",
        onDismiss = onDismiss,
        bodyContent = {
            listOf(
                "Word 1" to Pair(w1) { v: String -> w1 = v },
                "Word 2" to Pair(w2) { v: String -> w2 = v },
                "Word 3" to Pair(w3) { v: String -> w3 = v },
                "Word 4" to Pair(w4) { v: String -> w4 = v },
                "Word 5" to Pair(w5) { v: String -> w5 = v }
            ).forEach { (label, pair) ->
                PicoboomInputFieldRow(
                    value = pair.first,
                    onValueChange = pair.second,
                    placeholder = label
                )
            }
        }
    )
}
