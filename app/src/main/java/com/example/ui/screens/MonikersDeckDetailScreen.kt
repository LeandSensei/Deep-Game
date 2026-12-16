package com.example.ui.screens

import android.widget.Toast
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.horizontalScroll
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.WindowInsets
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.safeDrawing
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.layout.windowInsetsPadding
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.FilterChip
import androidx.compose.material3.FilterChipDefaults
import androidx.compose.material3.IconButton
import androidx.compose.material3.OutlinedTextField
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
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.data.DeckCodec
import com.example.data.MonikersCardEntity
import com.example.data.MonikersCategoryEntity
import com.example.data.MonikersDeckFull
import com.example.ui.components.ArcadePanelCard
import com.example.ui.components.ChunkyPillButton
import com.example.ui.components.ComicSunburstBackground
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
import com.example.ui.theme.PicoGoldLip
import com.example.ui.theme.PicoGoldText
import com.example.ui.theme.PicoLime
import com.example.ui.theme.PicoMagenta
import com.example.ui.theme.PicoTeal
import com.example.ui.theme.PicoViolet
import com.example.ui.theme.PicoVioletLip
import com.example.ui.theme.PicoboomTheme
import com.example.ui.theme.PureWhite
import com.example.ui.theme.RubikFontFamily
import com.example.ui.theme.SlateBorder

@Composable
fun MonikersDeckDetailScreen(
    deckFull: MonikersDeckFull?,
    categories: List<MonikersCategoryEntity>,
    cards: List<MonikersCardEntity>,
    hapticsEnabled: Boolean,
    onBack: () -> Unit,
    onCreateCategory: (name: String) -> Unit,
    onRenameCategory: (MonikersCategoryEntity, String) -> Unit,
    onDeleteCategory: (String) -> Unit,
    onAddCard: (categoryId: String, name: String, hint: String) -> Unit,
    onUpdateCard: (MonikersCardEntity) -> Unit,
    onToggleFavorite: (MonikersCardEntity) -> Unit,
    onDeleteCard: (String) -> Unit,
    onBulkImport: (categoryId: String, raw: String) -> Int,
    onEncodeDeckCode: (MonikersDeckFull) -> String
) {
    val context = LocalContext.current
    var searchQuery by remember { mutableStateOf("") }
    var selectedCategoryId by remember { mutableStateOf<String?>(null) }
    var starredOnly by remember { mutableStateOf(false) }

    var showAddCardDialog by remember { mutableStateOf(false) }
    var editingCard by remember { mutableStateOf<MonikersCardEntity?>(null) }
    var deletingCard by remember { mutableStateOf<MonikersCardEntity?>(null) }
    var showBulkImportDialog by remember { mutableStateOf(false) }
    var showAddCategoryDialog by remember { mutableStateOf(false) }
    var editingCategory by remember { mutableStateOf<MonikersCategoryEntity?>(null) }

    val categoryNameMap = remember(categories) { categories.associate { it.id to it.name } }

    val filteredCards = remember(cards, searchQuery, selectedCategoryId, starredOnly) {
        cards.filter { card ->
            val matchesCat = selectedCategoryId == null || card.categoryId == selectedCategoryId
            val matchesStar = !starredOnly || card.isFavorite
            val q = searchQuery.trim()
            val matchesSearch = q.isEmpty() ||
                card.name.contains(q, ignoreCase = true) ||
                card.hint.contains(q, ignoreCase = true)
            matchesCat && matchesStar && matchesSearch
        }
    }

    val themeColors = PicoboomTheme.colors
    val linkColor = if (themeColors.isDark) PicoTeal else PicoCobalt
    val dangerTextColor = if (themeColors.isDark) PicoGold else PicoMagenta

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
                    testTag = "monikers_detail_back"
                )
                Text(
                    text = "${deckFull?.deck?.emoji ?: "🎭"} ${deckFull?.deck?.name ?: "Monikers"}",
                    fontFamily = RubikFontFamily,
                    fontWeight = FontWeight.Black,
                    fontSize = 20.sp,
                    color = themeColors.primaryText,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis,
                    modifier = Modifier
                        .weight(1f)
                        .padding(horizontal = 10.dp)
                )
                Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                    StickerIconButton(
                        iconKind = StickerIconKind.FOLDER_NEW,
                        contentDescription = "New Category",
                        onClick = { showAddCategoryDialog = true },
                        containerColor = PicoViolet,
                        hapticsEnabled = hapticsEnabled,
                        testTag = "monikers_new_category_button"
                    )
                    StickerIconButton(
                        iconKind = StickerIconKind.SHARE_SEND,
                        contentDescription = "Copy Monikers Deck Code",
                        onClick = {
                            deckFull?.let {
                                copyTextToClipboard(context, onEncodeDeckCode(it))
                                Toast.makeText(context, "Monikers deck code copied!", Toast.LENGTH_SHORT).show()
                            }
                        },
                        containerColor = PicoLime,
                        hapticsEnabled = hapticsEnabled,
                        testTag = "monikers_detail_share_code"
                    )
                }
            }

            Spacer(modifier = Modifier.height(10.dp))

            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .horizontalScroll(rememberScrollState()),
                horizontalArrangement = Arrangement.spacedBy(8.dp),
                verticalAlignment = Alignment.CenterVertically
            ) {
                FilterChip(
                    selected = selectedCategoryId == null && !starredOnly,
                    onClick = {
                        selectedCategoryId = null
                        starredOnly = false
                    },
                    label = { Text("All (${cards.size})", fontFamily = NunitoFontFamily, fontWeight = FontWeight.Bold, fontSize = 13.sp) },
                    border = FilterChipDefaults.filterChipBorder(enabled = true, selected = selectedCategoryId == null && !starredOnly, borderColor = SlateBorder, selectedBorderColor = PicoVioletLip, borderWidth = 2.dp, selectedBorderWidth = 2.5.dp),
                    colors = FilterChipDefaults.filterChipColors(
                        selectedContainerColor = PicoViolet,
                        selectedLabelColor = PureWhite,
                        containerColor = themeColors.panelBg,
                        labelColor = themeColors.primaryText
                    )
                )
                FilterChip(
                    selected = starredOnly,
                    onClick = { starredOnly = !starredOnly },
                    label = { Text("★ Starred", fontFamily = NunitoFontFamily, fontWeight = FontWeight.Bold, fontSize = 13.sp) },
                    border = FilterChipDefaults.filterChipBorder(enabled = true, selected = starredOnly, borderColor = SlateBorder, selectedBorderColor = PicoGoldLip, borderWidth = 2.dp, selectedBorderWidth = 2.5.dp),
                    colors = FilterChipDefaults.filterChipColors(
                        selectedContainerColor = PicoGold,
                        selectedLabelColor = PicoGoldText,
                        containerColor = themeColors.panelBg,
                        labelColor = themeColors.primaryText
                    )
                )
                categories.forEach { cat ->
                    val active = selectedCategoryId == cat.id
                    FilterChip(
                        selected = active,
                        onClick = {
                            if (active) editingCategory = cat else selectedCategoryId = cat.id
                        },
                        label = { Text(cat.name, fontFamily = NunitoFontFamily, fontWeight = FontWeight.Bold, fontSize = 13.sp) },
                        trailingIcon = if (active) {
                            { StickerIcon(kind = StickerIconKind.EDIT_PENCIL, size = 16.dp, contentDescription = "Edit category") }
                        } else null,
                        border = FilterChipDefaults.filterChipBorder(enabled = true, selected = active, borderColor = SlateBorder, selectedBorderColor = PicoVioletLip, borderWidth = 2.dp, selectedBorderWidth = 2.5.dp),
                        colors = FilterChipDefaults.filterChipColors(
                            selectedContainerColor = PicoViolet,
                            selectedLabelColor = PureWhite,
                            containerColor = themeColors.panelBg,
                            labelColor = themeColors.primaryText
                        )
                    )
                }
            }

            Spacer(modifier = Modifier.height(8.dp))

            OutlinedTextField(
                value = searchQuery,
                onValueChange = { searchQuery = it },
                placeholder = { Text("Search names or hints...", color = themeColors.secondaryText) },
                leadingIcon = { StickerIcon(kind = StickerIconKind.SEARCH_GLASS, size = 22.dp) },
                singleLine = true,
                shape = RoundedCornerShape(18.dp),
                colors = arcadeFieldColors(),
                modifier = Modifier.fillMaxWidth()
            )

            Spacer(modifier = Modifier.height(8.dp))

            if (filteredCards.isEmpty()) {
                val hasFilter = searchQuery.isNotBlank() || selectedCategoryId != null || starredOnly
                Box(
                    modifier = Modifier
                        .weight(1f)
                        .fillMaxWidth(),
                    contentAlignment = Alignment.Center
                ) {
                    Column(
                        horizontalAlignment = Alignment.CenterHorizontally,
                        verticalArrangement = Arrangement.spacedBy(8.dp)
                    ) {
                        Text(
                            text = if (hasFilter) "No Monikers cards match filters" else "No Monikers cards yet",
                            fontFamily = RubikFontFamily,
                            fontWeight = FontWeight.Black,
                            fontSize = 17.sp,
                            color = themeColors.secondaryText
                        )
                        if (hasFilter) {
                            TextButton(
                                onClick = {
                                    searchQuery = ""
                                    selectedCategoryId = null
                                    starredOnly = false
                                },
                                colors = ButtonDefaults.textButtonColors(contentColor = linkColor)
                            ) {
                                Text("CLEAR FILTERS", fontFamily = RubikFontFamily, fontWeight = FontWeight.Black)
                            }
                        }
                    }
                }
            } else {
                LazyColumn(
                    modifier = Modifier
                        .weight(1f)
                        .fillMaxWidth(),
                    verticalArrangement = Arrangement.spacedBy(10.dp)
                ) {
                    items(filteredCards, key = { it.id }) { card ->
                        MonikersCardItemRow(
                            card = card,
                            categoryName = categoryNameMap[card.categoryId] ?: "General",
                            onToggleFavorite = { onToggleFavorite(card) },
                            onEdit = { editingCard = card },
                            onDelete = { deletingCard = card }
                        )
                    }
                }
            }

            Spacer(modifier = Modifier.height(10.dp))

            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(12.dp)
            ) {
                ChunkyPillButton(
                    text = "IMPORT",
                    onClick = { showBulkImportDialog = true },
                    containerColor = PicoCobalt,
                    lipColor = JetInk,
                    contentColor = PureWhite,
                    stickerIcon = StickerIconKind.IMPORT_LIST,
                    height = 56.dp,
                    fontSize = 16.sp,
                    hapticsEnabled = hapticsEnabled,
                    modifier = Modifier.weight(1f),
                    testTag = "monikers_bulk_import_button"
                )
                ChunkyPillButton(
                    text = "ADD CARD",
                    onClick = { showAddCardDialog = true },
                    containerColor = PicoLime,
                    lipColor = JetInk,
                    contentColor = JetInk,
                    stickerIcon = StickerIconKind.ADD_PLUS,
                    height = 56.dp,
                    fontSize = 16.sp,
                    hapticsEnabled = hapticsEnabled,
                    modifier = Modifier.weight(1f),
                    testTag = "monikers_add_card_button"
                )
            }
        }
    }

    if (showAddCategoryDialog) {
        var catName by remember { mutableStateOf("") }
        PicoboomActionModal(
            title = "NEW CATEGORY",
            subtitle = "Create a category inside this Monikers deck.",
            headerColor = PicoGold,
            iconKind = StickerIconKind.DECK_CARDS,
            primaryLabel = "Create",
            primaryEnabled = catName.isNotBlank(),
            primaryButtonColor = PicoElectricGreen,
            primaryButtonContentColor = JetInk,
            onPrimaryClick = {
                if (catName.isNotBlank()) {
                    onCreateCategory(catName)
                    showAddCategoryDialog = false
                }
            },
            dismissLabel = "Cancel",
            onDismiss = { showAddCategoryDialog = false },
            bodyContent = {
                PicoboomInputFieldRow(
                    value = catName,
                    onValueChange = { catName = it },
                    placeholder = "e.g. Pop Culture, History"
                )
            }
        )
    }

    editingCategory?.let { cat ->
        var newName by remember { mutableStateOf(cat.name) }
        PicoboomActionModal(
            title = "EDIT CATEGORY",
            subtitle = "Rename this Monikers category.",
            headerColor = PicoCobalt,
            iconKind = StickerIconKind.EDIT_PENCIL,
            primaryLabel = "Save",
            primaryEnabled = newName.isNotBlank(),
            primaryButtonColor = PicoElectricGreen,
            primaryButtonContentColor = JetInk,
            onPrimaryClick = {
                onRenameCategory(cat, newName)
                editingCategory = null
            },
            dismissLabel = "Cancel",
            onDismiss = { editingCategory = null },
            bodyContent = {
                PicoboomInputFieldRow(
                    value = newName,
                    onValueChange = { newName = it },
                    placeholder = "Category name"
                )
                if (categories.size > 1) {
                    TextButton(
                        onClick = {
                            if (selectedCategoryId == cat.id) selectedCategoryId = null
                            onDeleteCategory(cat.id)
                            editingCategory = null
                        },
                        colors = ButtonDefaults.textButtonColors(contentColor = dangerTextColor)
                    ) { Text("Delete Category", fontFamily = RubikFontFamily, fontWeight = FontWeight.Black) }
                }
            }
        )
    }

    if (showAddCardDialog && categories.isNotEmpty()) {
        val defaultCat = selectedCategoryId ?: categories.first().id
        MonikersCardEditorDialog(
            title = "ADD MONIKERS CARD",
            categories = categories,
            initialCategoryId = defaultCat,
            initialName = "",
            initialHint = "",
            onDismiss = { showAddCardDialog = false },
            onSave = { catId, name, hint ->
                onAddCard(catId, name, hint)
                showAddCardDialog = false
            }
        )
    }

    editingCard?.let { card ->
        MonikersCardEditorDialog(
            title = "EDIT MONIKERS CARD",
            categories = categories,
            initialCategoryId = card.categoryId,
            initialName = card.name,
            initialHint = card.hint,
            onDismiss = { editingCard = null },
            onSave = { catId, name, hint ->
                onUpdateCard(card.copy(categoryId = catId, name = name.trim(), hint = hint.trim()))
                editingCard = null
            }
        )
    }

    if (showBulkImportDialog && deckFull != null && categories.isNotEmpty()) {
        val defaultCat = selectedCategoryId ?: categories.first().id
        MonikersBulkImportDialog(
            deckId = deckFull.deck.id,
            categories = categories,
            initialCategoryId = defaultCat,
            onDismiss = { showBulkImportDialog = false },
            onImport = { catId, raw ->
                val count = onBulkImport(catId, raw)
                if (count > 0) showBulkImportDialog = false
            }
        )
    }

    deletingCard?.let { card ->
        PicoboomActionModal(
            title = "DELETE CARD?",
            subtitle = card.name,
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
private fun MonikersCardItemRow(
    card: MonikersCardEntity,
    categoryName: String,
    onToggleFavorite: () -> Unit,
    onEdit: () -> Unit,
    onDelete: () -> Unit
) {
    val themeColors = PicoboomTheme.colors
    ArcadePanelCard(
        containerColor = themeColors.panelBg,
        cornerRadius = 20.dp,
        lipHeight = 4.dp,
        modifier = Modifier.fillMaxWidth()
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 16.dp, vertical = 10.dp)
        ) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Surface(
                    shape = RoundedCornerShape(50),
                    color = PicoGold,
                    border = BorderStroke(2.dp, PicoGoldLip)
                ) {
                    Text(
                        text = categoryName.uppercase(),
                        fontFamily = RubikFontFamily,
                        fontWeight = FontWeight.Black,
                        fontSize = 11.sp,
                        color = PicoGoldText,
                        modifier = Modifier.padding(horizontal = 10.dp, vertical = 4.dp)
                    )
                }
                Row {
                    IconButton(onClick = onToggleFavorite) {
                        StickerIcon(
                            kind = if (card.isFavorite) StickerIconKind.STAR_FAVORITE else StickerIconKind.STAR_OUTLINE,
                            size = 24.dp,
                            contentDescription = "Favorite"
                        )
                    }
                    IconButton(onClick = onEdit) {
                        StickerIcon(kind = StickerIconKind.EDIT_PENCIL, size = 22.dp, contentDescription = "Edit Card")
                    }
                    IconButton(onClick = onDelete) {
                        StickerIcon(kind = StickerIconKind.TRASH_DELETE, size = 22.dp, contentDescription = "Delete Card")
                    }
                }
            }
            Text(text = card.name, fontFamily = RubikFontFamily, fontWeight = FontWeight.Black, fontSize = 17.sp, color = themeColors.primaryText)
            if (card.hint.isNotBlank()) {
                Spacer(modifier = Modifier.height(4.dp))
                Text(
                    text = card.hint,
                    fontFamily = NunitoFontFamily,
                    fontWeight = FontWeight.Bold,
                    fontSize = 13.sp,
                    color = themeColors.secondaryText,
                    maxLines = 2,
                    overflow = TextOverflow.Ellipsis
                )
            }
        }
    }
}

@Composable
private fun MonikersCardEditorDialog(
    title: String,
    categories: List<MonikersCategoryEntity>,
    initialCategoryId: String,
    initialName: String,
    initialHint: String,
    onDismiss: () -> Unit,
    onSave: (String, String, String) -> Unit
) {
    var selectedCatId by remember { mutableStateOf(initialCategoryId) }
    var name by remember { mutableStateOf(initialName) }
    var hint by remember { mutableStateOf(initialHint) }

    PicoboomActionModal(
        title = title,
        subtitle = "Add a memorable name and optional clue description.",
        headerColor = PicoMagenta,
        iconKind = StickerIconKind.EDIT_PENCIL,
        primaryLabel = "Save Card",
        primaryEnabled = name.isNotBlank(),
        primaryButtonColor = PicoElectricGreen,
        primaryButtonContentColor = JetInk,
        onPrimaryClick = { if (name.isNotBlank()) onSave(selectedCatId, name, hint) },
        dismissLabel = "Cancel",
        onDismiss = onDismiss,
        bodyContent = {
            if (categories.isNotEmpty()) {
                Row(
                    modifier = Modifier.fillMaxWidth().horizontalScroll(rememberScrollState()),
                    horizontalArrangement = Arrangement.spacedBy(6.dp)
                ) {
                    categories.forEach { cat ->
                        FilterChip(
                            selected = selectedCatId == cat.id,
                            onClick = { selectedCatId = cat.id },
                            label = { Text(cat.name, fontFamily = NunitoFontFamily, fontWeight = FontWeight.Bold, fontSize = 12.sp) }
                        )
                    }
                }
            }
            PicoboomInputFieldRow(
                value = name,
                onValueChange = { name = it },
                placeholder = "Card name (e.g. Jollibee)"
            )
            PicoboomInputFieldRow(
                value = hint,
                onValueChange = { hint = it },
                placeholder = "Optional hint / description",
                singleLine = false
            )
        }
    )
}

@Composable
private fun MonikersBulkImportDialog(
    deckId: String,
    categories: List<MonikersCategoryEntity>,
    initialCategoryId: String,
    onDismiss: () -> Unit,
    onImport: (String, String) -> Unit
) {
    val themeColors = PicoboomTheme.colors
    var selectedCatId by remember { mutableStateOf(initialCategoryId) }
    var rawText by remember { mutableStateOf("") }

    val previewCount = remember(rawText, selectedCatId, deckId) {
        DeckCodec.parseBulkMonikersCards(rawText, deckId, selectedCatId).size
    }

    PicoboomActionModal(
        title = "BULK IMPORT MONIKERS",
        subtitle = "1 per line: Name | Optional Hint",
        headerColor = PicoCobalt,
        iconKind = StickerIconKind.IMPORT_LIST,
        primaryLabel = "Import ($previewCount)",
        primaryEnabled = previewCount > 0,
        primaryButtonColor = PicoElectricGreen,
        primaryButtonContentColor = JetInk,
        onPrimaryClick = { onImport(selectedCatId, rawText) },
        dismissLabel = "Cancel",
        onDismiss = onDismiss,
        bodyContent = {
            Row(
                modifier = Modifier.fillMaxWidth().horizontalScroll(rememberScrollState()),
                horizontalArrangement = Arrangement.spacedBy(6.dp)
            ) {
                categories.forEach { cat ->
                    FilterChip(
                        selected = selectedCatId == cat.id,
                        onClick = { selectedCatId = cat.id },
                        label = { Text(cat.name, fontFamily = NunitoFontFamily, fontWeight = FontWeight.Bold, fontSize = 12.sp) }
                    )
                }
            }
            PicoboomInputFieldRow(
                value = rawText,
                onValueChange = { rawText = it },
                placeholder = "Beyonce | Queen of pop\nMoonwalk | Backward dance slide",
                singleLine = false
            )
            Text(
                text = "Ready: $previewCount cards",
                fontFamily = NunitoFontFamily,
                fontWeight = FontWeight.Bold,
                fontSize = 13.sp,
                color = if (previewCount > 0) com.example.ui.theme.picoboomSuccessTextOnStage(themeColors.isDark) else themeColors.mutedCaption
            )
        }
    )
}
