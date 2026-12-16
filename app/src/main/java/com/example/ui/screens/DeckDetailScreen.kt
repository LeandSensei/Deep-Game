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
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.data.CardEntity
import com.example.data.CardType
import com.example.data.CategoryEntity
import com.example.data.DeckCodec
import com.example.data.DeckFull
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
import com.example.ui.theme.PicoCobaltLip
import com.example.ui.theme.PicoCrimsonSplash
import com.example.ui.theme.PicoElectricGreen
import com.example.ui.theme.PicoGold
import com.example.ui.theme.PicoLime
import com.example.ui.theme.PicoLimeLip
import com.example.ui.theme.PicoLimeText
import com.example.ui.theme.PicoMagenta
import com.example.ui.theme.PicoTeal
import com.example.ui.theme.PicoboomTheme
import com.example.ui.theme.PureWhite
import com.example.ui.theme.RubikFontFamily
import com.example.ui.theme.SlateBorder
import com.example.ui.theme.picoboomForegroundOn
import com.example.ui.theme.picoboomOutlineFor

private enum class TodTypeFilter(val label: String) {
    ALL("All"),
    TRUTH("Truth"),
    DARE("Dare"),
    STARRED("★ Starred")
}

@Composable
fun DeckDetailScreen(
    deckFull: DeckFull?,
    categories: List<CategoryEntity>,
    cards: List<CardEntity>,
    hapticsEnabled: Boolean,
    onBack: () -> Unit,
    onCreateCategory: (name: String) -> Unit,
    onRenameCategory: (CategoryEntity, String) -> Unit,
    onDeleteCategory: (String) -> Unit,
    onAddCard: (categoryId: String, type: CardType, text: String, secondaryText: String) -> Unit,
    onUpdateCard: (CardEntity) -> Unit,
    onToggleFavorite: (CardEntity) -> Unit,
    onDeleteCard: (String) -> Unit,
    onBulkImport: (categoryId: String, type: CardType, raw: String) -> Int,
    onEncodeDeckCode: (DeckFull) -> String
) {
    val context = LocalContext.current
    var searchQuery by rememberSaveable { mutableStateOf("") }
    var selectedCategoryId by rememberSaveable { mutableStateOf<String?>(null) }
    var typeFilter by rememberSaveable { mutableStateOf(TodTypeFilter.ALL) }

    var showAddCardDialog by remember { mutableStateOf(false) }
    var editingCard by remember { mutableStateOf<CardEntity?>(null) }
    var deletingCard by remember { mutableStateOf<CardEntity?>(null) }
    var showBulkImportDialog by remember { mutableStateOf(false) }
    var showAddCategoryDialog by remember { mutableStateOf(false) }
    var editingCategory by remember { mutableStateOf<CategoryEntity?>(null) }
    var deletingCategory by remember { mutableStateOf<CategoryEntity?>(null) }

    val categoryNameMap = remember(categories) { categories.associate { it.id to it.name } }

    val filteredCards = remember(cards, searchQuery, selectedCategoryId, typeFilter) {
        cards.filter { card ->
            val matchesCat = selectedCategoryId == null || card.categoryId == selectedCategoryId
            val matchesType = when (typeFilter) {
                TodTypeFilter.ALL -> true
                TodTypeFilter.TRUTH -> card.type == CardType.TRUTH
                TodTypeFilter.DARE -> card.type == CardType.DARE
                TodTypeFilter.STARRED -> card.isFavorite
            }
            val q = searchQuery.trim()
            val matchesSearch = q.isEmpty() ||
                card.text.contains(q, ignoreCase = true) ||
                card.secondaryText.contains(q, ignoreCase = true)
            matchesCat && matchesType && matchesSearch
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
                    testTag = "deck_detail_back"
                )
                Text(
                    text = "${deckFull?.deck?.emoji ?: "🃏"} ${deckFull?.deck?.name ?: "Deck"}",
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
                        containerColor = PicoTeal,
                        hapticsEnabled = hapticsEnabled,
                        testTag = "deck_new_category_button"
                    )
                    StickerIconButton(
                        iconKind = StickerIconKind.SHARE_SEND,
                        contentDescription = "Copy Deck Code",
                        onClick = {
                            deckFull?.let {
                                copyTextToClipboard(context, onEncodeDeckCode(it))
                                Toast.makeText(context, "Deck code copied!", Toast.LENGTH_SHORT).show()
                            }
                        },
                        containerColor = PicoLime,
                        hapticsEnabled = hapticsEnabled,
                        testTag = "deck_detail_share_code"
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
                    selected = selectedCategoryId == null,
                    onClick = { selectedCategoryId = null },
                    label = {
                        Text("All Groups", fontFamily = NunitoFontFamily, fontWeight = FontWeight.Bold, fontSize = 13.sp)
                    },
                    border = FilterChipDefaults.filterChipBorder(enabled = true, selected = selectedCategoryId == null, borderColor = SlateBorder, selectedBorderColor = PicoLimeLip, borderWidth = 2.dp, selectedBorderWidth = 2.5.dp),
                    colors = FilterChipDefaults.filterChipColors(
                        selectedContainerColor = PicoLime,
                        selectedLabelColor = PicoLimeText,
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
                        label = {
                            Text(cat.name, fontFamily = NunitoFontFamily, fontWeight = FontWeight.Bold, fontSize = 13.sp)
                        },
                        trailingIcon = if (active) {
                            { StickerIcon(kind = StickerIconKind.EDIT_PENCIL, size = 16.dp, contentDescription = "Edit group") }
                        } else null,
                        border = FilterChipDefaults.filterChipBorder(enabled = true, selected = active, borderColor = SlateBorder, selectedBorderColor = PicoLimeLip, borderWidth = 2.dp, selectedBorderWidth = 2.5.dp),
                        colors = FilterChipDefaults.filterChipColors(
                            selectedContainerColor = PicoLime,
                            selectedLabelColor = PicoLimeText,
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
                placeholder = { Text("Search cards...", color = themeColors.secondaryText) },
                leadingIcon = { StickerIcon(kind = StickerIconKind.SEARCH_GLASS, size = 22.dp) },
                singleLine = true,
                shape = RoundedCornerShape(18.dp),
                colors = arcadeFieldColors(),
                modifier = Modifier.fillMaxWidth()
            )

            Spacer(modifier = Modifier.height(6.dp))

            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .horizontalScroll(rememberScrollState()),
                horizontalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                TodTypeFilter.entries.forEach { f ->
                    val selected = typeFilter == f
                    FilterChip(
                        selected = selected,
                        onClick = { typeFilter = f },
                        label = { Text(f.label, fontFamily = NunitoFontFamily, fontWeight = FontWeight.Bold, fontSize = 12.sp) },
                        border = FilterChipDefaults.filterChipBorder(enabled = true, selected = selected, borderColor = SlateBorder, selectedBorderColor = PicoCobaltLip, borderWidth = 2.dp, selectedBorderWidth = 2.5.dp),
                        colors = FilterChipDefaults.filterChipColors(
                            selectedContainerColor = PicoCobalt,
                            selectedLabelColor = PureWhite,
                            containerColor = themeColors.panelBg,
                            labelColor = themeColors.primaryText
                        )
                    )
                }
            }

            Spacer(modifier = Modifier.height(6.dp))

            if (filteredCards.isEmpty()) {
                val hasFilter = searchQuery.isNotBlank() || selectedCategoryId != null || typeFilter != TodTypeFilter.ALL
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
                            text = if (hasFilter) "No cards match current filters" else "No cards here yet",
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
                                    typeFilter = TodTypeFilter.ALL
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
                        CardItemRow(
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
                    testTag = "deck_bulk_import_button"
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
                    testTag = "deck_add_card_button"
                )
            }
        }
    }

    if (showAddCategoryDialog) {
        var catName by remember { mutableStateOf("") }
        PicoboomActionModal(
            title = "NEW SUB-CATEGORY",
            subtitle = "Organize cards into custom mood groups.",
            headerColor = PicoTeal,
            iconKind = StickerIconKind.FOLDER_NEW,
            primaryLabel = "Create Group",
            primaryEnabled = catName.isNotBlank(),
            primaryButtonColor = PicoElectricGreen,
            primaryButtonContentColor = PureWhite,
            dismissLabel = "Cancel",
            hapticsEnabled = hapticsEnabled,
            onDismiss = { showAddCategoryDialog = false },
            onPrimaryClick = {
                if (catName.isNotBlank()) {
                    onCreateCategory(catName)
                    showAddCategoryDialog = false
                }
            }
        ) {
            PicoboomInputFieldRow(
                value = catName,
                onValueChange = { catName = it },
                placeholder = "Name (e.g. Love, Kilig, Funny)",
                onClearOrRemove = if (catName.isNotEmpty()) { { catName = "" } } else null
            )
        }
    }

    editingCategory?.let { cat ->
        var newName by remember { mutableStateOf(cat.name) }
        PicoboomActionModal(
            title = "EDIT SUB-CATEGORY",
            subtitle = "Rename or remove this card group.",
            headerColor = PicoCobalt,
            iconKind = StickerIconKind.EDIT_PENCIL,
            primaryLabel = "Save Changes",
            primaryEnabled = newName.isNotBlank(),
            primaryButtonColor = PicoElectricGreen,
            primaryButtonContentColor = PureWhite,
            dismissLabel = "Cancel",
            hapticsEnabled = hapticsEnabled,
            onDismiss = { editingCategory = null },
            onPrimaryClick = {
                onRenameCategory(cat, newName)
                editingCategory = null
            }
        ) {
            PicoboomInputFieldRow(
                value = newName,
                onValueChange = { newName = it },
                placeholder = "Sub-Category Name",
                onClearOrRemove = if (newName.isNotEmpty()) { { newName = "" } } else null
            )
            if (categories.size > 1) {
                TextButton(
                    onClick = {
                        deletingCategory = cat
                        editingCategory = null
                    },
                    colors = ButtonDefaults.textButtonColors(contentColor = dangerTextColor),
                    modifier = Modifier.align(Alignment.CenterHorizontally)
                ) {
                    Text(
                        "Delete Sub-Category",
                        fontFamily = RubikFontFamily,
                        fontWeight = FontWeight.Black
                    )
                }
            }
        }
    }

    deletingCategory?.let { catToDelete ->
        val cardCountInCat = cards.count { it.categoryId == catToDelete.id }
        PicoboomActionModal(
            title = "DELETE SUB-CATEGORY?",
            subtitle = "This will permanently delete \"${catToDelete.name}\" and $cardCountInCat card(s) inside it.",
            headerColor = PicoCrimsonSplash,
            iconKind = StickerIconKind.CLOSE_CROSS,
            primaryLabel = "Delete",
            onPrimaryClick = {
                if (selectedCategoryId == catToDelete.id) selectedCategoryId = null
                onDeleteCategory(catToDelete.id)
                deletingCategory = null
            },
            dismissLabel = "Cancel",
            onDismiss = { deletingCategory = null }
        )
    }

    if (showAddCardDialog && categories.isNotEmpty()) {
        val defaultCat = selectedCategoryId ?: categories.first().id
        CardEditorDialog(
            title = "Add Card",
            categories = categories,
            initialCategoryId = defaultCat,
            initialType = CardType.TRUTH,
            initialText = "",
            initialSecondary = "",
            onDismiss = { showAddCardDialog = false },
            onSave = { catId, type, primary, secondary ->
                onAddCard(catId, type, primary, secondary)
                showAddCardDialog = false
            }
        )
    }

    editingCard?.let { card ->
        CardEditorDialog(
            title = "Edit Card",
            categories = categories,
            initialCategoryId = card.categoryId,
            initialType = card.type,
            initialText = card.text,
            initialSecondary = card.secondaryText,
            onDismiss = { editingCard = null },
            onSave = { catId, type, primary, secondary ->
                onUpdateCard(card.copy(categoryId = catId, type = type, text = primary.trim(), secondaryText = secondary.trim()))
                editingCard = null
            }
        )
    }

    if (showBulkImportDialog && deckFull != null && categories.isNotEmpty()) {
        val defaultCat = selectedCategoryId ?: categories.first().id
        BulkImportCardsDialog(
            deckId = deckFull.deck.id,
            categories = categories,
            initialCategoryId = defaultCat,
            onDismiss = { showBulkImportDialog = false },
            onImport = { catId, type, raw ->
                val count = onBulkImport(catId, type, raw)
                if (count > 0) showBulkImportDialog = false
            }
        )
    }

    deletingCard?.let { card ->
        PicoboomActionModal(
            title = "DELETE CARD?",
            subtitle = card.text,
            headerColor = PicoCrimsonSplash,
            iconKind = StickerIconKind.TRASH_DELETE,
            primaryLabel = "Delete Card",
            primaryButtonColor = PicoCrimsonSplash,
            primaryButtonContentColor = PureWhite,
            dismissLabel = "Cancel",
            hapticsEnabled = hapticsEnabled,
            onDismiss = { deletingCard = null },
            onPrimaryClick = {
                onDeleteCard(card.id)
                deletingCard = null
            }
        )
    }
}

@Composable
private fun CardItemRow(
    card: CardEntity,
    categoryName: String,
    onToggleFavorite: () -> Unit,
    onEdit: () -> Unit,
    onDelete: () -> Unit
) {
    val themeColors = PicoboomTheme.colors
    val badgeBg = if (card.type == CardType.TRUTH) PicoCobalt else PicoMagenta

    ArcadePanelCard(
        containerColor = themeColors.panelBg,
        cornerRadius = 20.dp,
        lipHeight = 4.dp,
        modifier = Modifier.fillMaxWidth()
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 16.dp, vertical = 12.dp)
        ) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Surface(
                    shape = RoundedCornerShape(50),
                    color = badgeBg,
                    border = BorderStroke(2.dp, picoboomOutlineFor(badgeBg))
                ) {
                    Text(
                        text = "${card.type.label.uppercase()} • $categoryName",
                        fontFamily = RubikFontFamily,
                        fontWeight = FontWeight.Black,
                        fontSize = 11.sp,
                        color = PureWhite,
                        modifier = Modifier.padding(horizontal = 10.dp, vertical = 4.dp)
                    )
                }
                Row(horizontalArrangement = Arrangement.spacedBy(2.dp)) {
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
            Spacer(modifier = Modifier.height(4.dp))
            Text(text = card.text, fontFamily = RubikFontFamily, fontWeight = FontWeight.Black, fontSize = 16.sp, color = themeColors.primaryText)
            if (card.secondaryText.isNotBlank()) {
                Spacer(modifier = Modifier.height(4.dp))
                Text(
                    text = "Follow-up: ${card.secondaryText}",
                    fontFamily = NunitoFontFamily,
                    fontWeight = FontWeight.Bold,
                    fontSize = 13.sp,
                    color = themeColors.secondaryText,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis
                )
            }
        }
    }
}

@Composable
private fun CardEditorDialog(
    title: String,
    categories: List<CategoryEntity>,
    initialCategoryId: String,
    initialType: CardType,
    initialText: String,
    initialSecondary: String,
    onDismiss: () -> Unit,
    onSave: (String, CardType, String, String) -> Unit
) {
    val themeColors = PicoboomTheme.colors
    var selectedCatId by remember { mutableStateOf(initialCategoryId) }
    var selectedType by remember { mutableStateOf(initialType) }
    var text by remember { mutableStateOf(initialText) }
    var secondary by remember { mutableStateOf(initialSecondary) }

    PicoboomActionModal(
        title = title.uppercase(),
        headerColor = if (selectedType == CardType.TRUTH) PicoCobalt else PicoMagenta,
        iconKind = StickerIconKind.DECK_CARDS,
        primaryLabel = "Save Card",
        primaryEnabled = text.isNotBlank(),
        primaryButtonColor = PicoElectricGreen,
        primaryButtonContentColor = PureWhite,
        dismissLabel = "Cancel",
        onDismiss = onDismiss,
        onPrimaryClick = { if (text.isNotBlank()) onSave(selectedCatId, selectedType, text, secondary) }
    ) {
        Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(8.dp)) {
            CardType.entries.forEach { t ->
                val active = t == selectedType
                val pillColor = if (t == CardType.TRUTH) PicoCobalt else PicoMagenta
                val bg = if (active) pillColor else themeColors.surfaceInput
                Surface(
                    onClick = { selectedType = t },
                    shape = RoundedCornerShape(50),
                    color = bg,
                    border = BorderStroke(if (active) 2.5.dp else 1.5.dp, if (active) picoboomOutlineFor(pillColor) else themeColors.subtleBorder),
                    modifier = Modifier.weight(1f).height(48.dp)
                ) {
                    Box(contentAlignment = Alignment.Center) {
                        Text(
                            t.label,
                            fontFamily = RubikFontFamily,
                            fontWeight = FontWeight.Black,
                            fontSize = 14.sp,
                            color = if (active) picoboomForegroundOn(bg, themeColors.isDark) else themeColors.primaryText
                        )
                    }
                }
            }
        }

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
            value = text,
            onValueChange = { text = it },
            placeholder = "Card prompt...",
            singleLine = false,
            onClearOrRemove = if (text.isNotEmpty()) { { text = "" } } else null
        )

        PicoboomInputFieldRow(
            value = secondary,
            onValueChange = { secondary = it },
            placeholder = "Follow-up (optional)...",
            singleLine = false,
            onClearOrRemove = if (secondary.isNotEmpty()) { { secondary = "" } } else null
        )
    }
}

@Composable
private fun BulkImportCardsDialog(
    deckId: String,
    categories: List<CategoryEntity>,
    initialCategoryId: String,
    onDismiss: () -> Unit,
    onImport: (String, CardType, String) -> Unit
) {
    val themeColors = PicoboomTheme.colors
    var selectedCatId by remember { mutableStateOf(initialCategoryId) }
    var selectedType by remember { mutableStateOf(CardType.TRUTH) }
    var rawText by remember { mutableStateOf("") }

    val previewCount = remember(rawText, selectedType, selectedCatId, deckId) {
        DeckCodec.parseBulkCards(rawText, deckId, selectedCatId, selectedType).size
    }

    PicoboomActionModal(
        title = "BULK IMPORT CARDS",
        subtitle = "1 per line (optional | follow-up)",
        headerColor = PicoCobalt,
        iconKind = StickerIconKind.IMPORT_LIST,
        primaryLabel = "Import ($previewCount)",
        primaryEnabled = previewCount > 0,
        primaryButtonColor = PicoElectricGreen,
        primaryButtonContentColor = PureWhite,
        dismissLabel = "Cancel",
        onDismiss = onDismiss,
        onPrimaryClick = { onImport(selectedCatId, selectedType, rawText) }
    ) {
        Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(8.dp)) {
            CardType.entries.forEach { t ->
                val active = t == selectedType
                val pillColor = if (t == CardType.TRUTH) PicoCobalt else PicoMagenta
                val bg = if (active) pillColor else themeColors.surfaceInput
                Surface(
                    onClick = { selectedType = t },
                    shape = RoundedCornerShape(50),
                    color = bg,
                    border = BorderStroke(if (active) 2.5.dp else 1.5.dp, if (active) picoboomOutlineFor(pillColor) else themeColors.subtleBorder),
                    modifier = Modifier.weight(1f).height(48.dp)
                ) {
                    Box(contentAlignment = Alignment.Center) {
                        Text(
                            t.label,
                            fontFamily = RubikFontFamily,
                            fontWeight = FontWeight.Black,
                            fontSize = 13.sp,
                            color = if (active) picoboomForegroundOn(bg, themeColors.isDark) else themeColors.primaryText
                        )
                    }
                }
            }
        }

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

        OutlinedTextField(
            value = rawText,
            onValueChange = { rawText = it },
            placeholder = { Text("Worst travel story? | Go back?", color = themeColors.secondaryText) },
            minLines = 5,
            maxLines = 8,
            colors = arcadeFieldColors(),
            modifier = Modifier.fillMaxWidth()
        )

        Text(
            "Ready: $previewCount cards",
            fontFamily = NunitoFontFamily,
            fontWeight = FontWeight.Bold,
            fontSize = 14.sp,
            color = themeColors.primaryText
        )
    }
}
