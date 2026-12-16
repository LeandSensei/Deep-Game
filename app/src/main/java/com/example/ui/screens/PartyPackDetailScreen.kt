package com.example.ui.screens

import android.widget.Toast
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.horizontalScroll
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
import androidx.compose.foundation.layout.heightIn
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
import com.example.data.PartyPackCategoryEntity
import com.example.data.PartyPackDeckFull
import com.example.data.PartyPackItemEntity
import com.example.data.PartyPackMode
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
import com.example.ui.theme.PicoTangerine
import com.example.ui.theme.PicoTeal
import com.example.ui.theme.PicoViolet
import com.example.ui.theme.PicoboomTheme
import com.example.ui.theme.PureWhite
import com.example.ui.theme.RubikFontFamily
import com.example.ui.theme.SlateBorder
import com.example.ui.theme.picoboomForegroundOn
import com.example.ui.theme.picoboomOutlineFor

@OptIn(ExperimentalLayoutApi::class)
@Composable
fun PartyPackDetailScreen(
    deckFull: PartyPackDeckFull?,
    categories: List<PartyPackCategoryEntity>,
    items: List<PartyPackItemEntity>,
    hapticsEnabled: Boolean,
    onBack: () -> Unit,
    onCreateCategory: (String) -> Unit,
    onRenameCategory: (PartyPackCategoryEntity, String) -> Unit,
    onDeleteCategory: (String) -> Unit,
    onAddItem: (categoryId: String, primary: String, secondary: String, itemKind: String) -> Unit,
    onUpdateItem: (PartyPackItemEntity) -> Unit,
    onToggleFavorite: (PartyPackItemEntity) -> Unit,
    onDeleteItem: (String) -> Unit,
    onBulkImport: (categoryId: String, raw: String, itemKind: String) -> Int,
    onEncodeCode: (PartyPackDeckFull) -> String
) {
    val context = LocalContext.current
    val mode = deckFull?.deck?.mode ?: PartyPackMode.TELESTRATIONS
    var searchQuery by remember { mutableStateOf("") }
    var selectedCategoryId by remember { mutableStateOf<String?>(null) }
    var starredOnly by remember { mutableStateOf(false) }

    var showAddItemDialog by remember { mutableStateOf(false) }
    var editingItem by remember { mutableStateOf<PartyPackItemEntity?>(null) }
    var deletingItem by remember { mutableStateOf<PartyPackItemEntity?>(null) }
    var showBulkImportDialog by remember { mutableStateOf(false) }
    var showAddCategoryDialog by remember { mutableStateOf(false) }
    var editingCategory by remember { mutableStateOf<PartyPackCategoryEntity?>(null) }

    val catNameMap = remember(categories) { categories.associate { it.id to it.name } }
    val filteredItems = remember(items, searchQuery, selectedCategoryId, starredOnly) {
        items.filter { item ->
            val matchCat = selectedCategoryId == null || item.categoryId == selectedCategoryId
            val matchStar = !starredOnly || item.isFavorite
            val q = searchQuery.trim()
            val matchSearch = q.isEmpty() ||
                item.primaryText.contains(q, ignoreCase = true) ||
                item.secondaryText.contains(q, ignoreCase = true)
            matchCat && matchStar && matchSearch
        }
    }

    val accentColor = when (mode) {
        PartyPackMode.TELESTRATIONS -> PicoTeal
        PartyPackMode.DECRYPTO -> PicoViolet
        PartyPackMode.SECRET_COUNCIL -> PicoTangerine
        PartyPackMode.MYSTERY_HEIST -> PicoCobalt
        PartyPackMode.SO_CLOVER -> PicoLime
        PartyPackMode.DEEP_TALKS -> PicoMagenta
        PartyPackMode.HUGOT -> PicoMagenta
        PartyPackMode.PARANOIA -> PicoViolet
        PartyPackMode.CHARADES -> PicoGold
        PartyPackMode.COMEDY_GOD -> PicoGold
        PartyPackMode.MOST_LIKELY_TO -> PicoTeal
        PartyPackMode.CODENAMES -> PicoCobalt
        PartyPackMode.INSIDER -> PicoViolet
    }
    val themeColors = PicoboomTheme.colors
    val accentFg = picoboomForegroundOn(accentColor, themeColors.isDark)
    val linkColor = if (themeColors.isDark) PicoTeal else PicoCobalt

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
                    hapticsEnabled = hapticsEnabled
                )
                Column(modifier = Modifier.weight(1f).padding(horizontal = 10.dp)) {
                    Text(
                        "${deckFull?.deck?.emoji.orEmpty()} ${deckFull?.deck?.name ?: "Pack"}",
                        fontFamily = RubikFontFamily,
                        fontWeight = FontWeight.Black,
                        fontSize = 20.sp,
                        color = themeColors.primaryText,
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis
                    )
                    Text(
                        "${mode.label} • ${items.size} items",
                        fontFamily = NunitoFontFamily,
                        fontWeight = FontWeight.Bold,
                        fontSize = 12.sp,
                        color = themeColors.secondaryText
                    )
                }
                Row(horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                    StickerIconButton(
                        iconKind = StickerIconKind.FOLDER_NEW,
                        contentDescription = "New Category",
                        onClick = { showAddCategoryDialog = true },
                        containerColor = PicoTeal,
                        hapticsEnabled = hapticsEnabled
                    )
                    StickerIconButton(
                        iconKind = StickerIconKind.IMPORT_LIST,
                        contentDescription = "Bulk Import",
                        onClick = { showBulkImportDialog = true },
                        containerColor = PicoViolet,
                        hapticsEnabled = hapticsEnabled
                    )
                    StickerIconButton(
                        iconKind = StickerIconKind.SHARE_SEND,
                        contentDescription = "Copy Share Code",
                        onClick = {
                            deckFull?.let {
                                copyTextToClipboard(context, onEncodeCode(it))
                                Toast.makeText(context, "DEEPPACK1 code copied!", Toast.LENGTH_SHORT).show()
                            }
                        },
                        containerColor = PicoLime,
                        hapticsEnabled = hapticsEnabled
                    )
                }
            }

            Spacer(Modifier.height(10.dp))

            OutlinedTextField(
                value = searchQuery,
                onValueChange = { searchQuery = it },
                leadingIcon = { StickerIcon(kind = StickerIconKind.SEARCH_GLASS, size = 22.dp) },
                label = { Text("Search ${mode.label} items") },
                singleLine = true,
                shape = RoundedCornerShape(18.dp),
                colors = arcadeFieldColors(),
                modifier = Modifier.fillMaxWidth()
            )

            Spacer(Modifier.height(8.dp))

            Row(
                modifier = Modifier.fillMaxWidth().horizontalScroll(rememberScrollState()),
                horizontalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                FilterChip(
                    selected = selectedCategoryId == null && !starredOnly,
                    onClick = { selectedCategoryId = null; starredOnly = false },
                    label = { Text("All (${items.size})", fontFamily = NunitoFontFamily, fontWeight = FontWeight.Bold) },
                    border = FilterChipDefaults.filterChipBorder(enabled = true, selected = selectedCategoryId == null && !starredOnly, borderColor = SlateBorder, selectedBorderColor = picoboomOutlineFor(accentColor), borderWidth = 2.dp, selectedBorderWidth = 2.5.dp),
                    colors = FilterChipDefaults.filterChipColors(
                        selectedContainerColor = accentColor,
                        selectedLabelColor = accentFg,
                        containerColor = themeColors.panelBg,
                        labelColor = themeColors.primaryText
                    )
                )
                FilterChip(
                    selected = starredOnly,
                    onClick = { starredOnly = !starredOnly },
                    label = { Text("Starred", fontFamily = NunitoFontFamily, fontWeight = FontWeight.Bold) },
                    border = FilterChipDefaults.filterChipBorder(enabled = true, selected = starredOnly, borderColor = SlateBorder, selectedBorderColor = PicoGoldLip, borderWidth = 2.dp, selectedBorderWidth = 2.5.dp),
                    colors = FilterChipDefaults.filterChipColors(
                        selectedContainerColor = PicoGold,
                        selectedLabelColor = PicoGoldText,
                        containerColor = themeColors.panelBg,
                        labelColor = themeColors.primaryText
                    )
                )
                categories.forEach { cat ->
                    val sel = selectedCategoryId == cat.id
                    FilterChip(
                        selected = sel,
                        onClick = { selectedCategoryId = if (sel) null else cat.id },
                        label = { Text(cat.name, fontFamily = NunitoFontFamily, fontWeight = FontWeight.Bold) },
                        border = FilterChipDefaults.filterChipBorder(enabled = true, selected = sel, borderColor = SlateBorder, selectedBorderColor = picoboomOutlineFor(accentColor), borderWidth = 2.dp, selectedBorderWidth = 2.5.dp),
                        colors = FilterChipDefaults.filterChipColors(
                            selectedContainerColor = accentColor,
                            selectedLabelColor = accentFg,
                            containerColor = themeColors.panelBg,
                            labelColor = themeColors.primaryText
                        )
                    )
                }
            }

            Spacer(Modifier.height(8.dp))

            if (filteredItems.isEmpty()) {
                val hasFilter = searchQuery.isNotBlank() || selectedCategoryId != null || starredOnly
                Box(
                    modifier = Modifier.weight(1f).fillMaxWidth(),
                    contentAlignment = Alignment.Center
                ) {
                    Column(
                        horizontalAlignment = Alignment.CenterHorizontally,
                        verticalArrangement = Arrangement.spacedBy(8.dp)
                    ) {
                        Text(
                            text = if (hasFilter) "No items match current filters" else "No ${mode.label} items yet",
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
                    modifier = Modifier.weight(1f).fillMaxWidth(),
                    verticalArrangement = Arrangement.spacedBy(10.dp)
                ) {
                    items(filteredItems, key = { it.id }) { item ->
                        ArcadePanelCard(
                            containerColor = themeColors.panelBg,
                            cornerRadius = 18.dp,
                            lipHeight = 4.dp,
                            modifier = Modifier.fillMaxWidth()
                        ) {
                            Row(
                                modifier = Modifier.padding(horizontal = 14.dp, vertical = 10.dp),
                                verticalAlignment = Alignment.CenterVertically
                            ) {
                                Column(modifier = Modifier.weight(1f)) {
                                    Text(item.primaryText, fontFamily = RubikFontFamily, fontWeight = FontWeight.Black, fontSize = 15.sp, color = themeColors.primaryText)
                                    val subParts = buildList {
                                        catNameMap[item.categoryId]?.let { add(it) }
                                        if (item.itemKind != "DEFAULT") add(item.itemKind)
                                        if (item.secondaryText.isNotBlank()) add(item.secondaryText)
                                    }
                                    if (subParts.isNotEmpty()) {
                                        Text(
                                            subParts.joinToString(" • "),
                                            fontFamily = NunitoFontFamily,
                                            fontWeight = FontWeight.Bold,
                                            fontSize = 12.sp,
                                            color = themeColors.secondaryText,
                                            maxLines = 1,
                                            overflow = TextOverflow.Ellipsis
                                        )
                                    }
                                }
                                IconButton(onClick = { onToggleFavorite(item) }) {
                                    StickerIcon(
                                        kind = if (item.isFavorite) StickerIconKind.STAR_FAVORITE else StickerIconKind.STAR_OUTLINE,
                                        size = 24.dp,
                                        contentDescription = "Favorite"
                                    )
                                }
                                IconButton(onClick = { editingItem = item }) {
                                    StickerIcon(kind = StickerIconKind.EDIT_PENCIL, size = 22.dp, contentDescription = "Edit")
                                }
                                IconButton(onClick = { deletingItem = item }) {
                                    StickerIcon(kind = StickerIconKind.TRASH_DELETE, size = 22.dp, contentDescription = "Delete")
                                }
                            }
                        }
                    }
                }
            }

            Spacer(Modifier.height(10.dp))
            ChunkyPillButton(
                text = "ADD ${mode.label.uppercase()} ITEM",
                onClick = { showAddItemDialog = true },
                containerColor = PicoLime,
                lipColor = JetInk,
                contentColor = JetInk,
                stickerIcon = StickerIconKind.ADD_PLUS,
                height = 58.dp,
                fontSize = 16.sp,
                hapticsEnabled = hapticsEnabled,
                modifier = Modifier.fillMaxWidth()
            )
        }
    }

    if (showAddItemDialog || editingItem != null) {
        val current = editingItem
        val allowedKinds = when (mode) {
            PartyPackMode.SECRET_COUNCIL -> listOf("BUILDER_POLICY", "SABOTEUR_POLICY", "BUILDER_LABEL", "SABOTEUR_LABEL", "MASTERMIND_LABEL", "CHAIR_LABEL", "CO_CHAIR_LABEL")
            PartyPackMode.MYSTERY_HEIST -> listOf("CLUE", "METHOD", "TILE")
            PartyPackMode.DEEP_TALKS -> listOf("LEVEL_1", "LEVEL_2", "LEVEL_3", "WILDCARD")
            PartyPackMode.HUGOT -> listOf("PROMPT", "WORD")
            PartyPackMode.MOST_LIKELY_TO -> listOf("QUESTION", "CONSEQUENCE")
            PartyPackMode.INSIDER -> listOf("WORD", "BLACK_WORD", "OFF_LIMITS")
            else -> listOf("DEFAULT")
        }
        var primary by remember(current) { mutableStateOf(current?.primaryText.orEmpty()) }
        var secondary by remember(current) { mutableStateOf(current?.secondaryText.orEmpty()) }
        var kind by remember(current) { mutableStateOf(current?.itemKind ?: allowedKinds.first()) }
        var catId by remember(current, categories) {
            mutableStateOf(current?.categoryId ?: selectedCategoryId ?: categories.firstOrNull()?.id.orEmpty())
        }

        PicoboomActionModal(
            title = if (current == null) "ADD ITEM" else "EDIT ITEM",
            subtitle = "Customize this party pack entry.",
            headerColor = accentColor,
            iconKind = StickerIconKind.EDIT_PENCIL,
            primaryLabel = "Save Item",
            primaryEnabled = primary.isNotBlank() && catId.isNotBlank(),
            primaryButtonColor = PicoElectricGreen,
            primaryButtonContentColor = JetInk,
            onPrimaryClick = {
                if (current == null) {
                    onAddItem(catId, primary, secondary, kind)
                } else {
                    onUpdateItem(current.copy(categoryId = catId, itemKind = kind, primaryText = primary.trim(), secondaryText = secondary.trim()))
                }
                showAddItemDialog = false
                editingItem = null
            },
            dismissLabel = "Cancel",
            onDismiss = { showAddItemDialog = false; editingItem = null },
            bodyContent = {
                PicoboomInputFieldRow(
                    value = primary,
                    onValueChange = { primary = it },
                    placeholder = when (mode) {
                        PartyPackMode.CODENAMES -> "Grid word (single word)"
                        PartyPackMode.HUGOT -> "Prompt or word card"
                        PartyPackMode.INSIDER -> "Secret word or off-limits rule"
                        else -> "Main text / title"
                    }
                )
                PicoboomInputFieldRow(
                    value = secondary,
                    onValueChange = { secondary = it },
                    placeholder = if (mode == PartyPackMode.MYSTERY_HEIST) "Tile options (opt1|opt2|...)" else "Optional note / detail"
                )
                if (allowedKinds.size > 1) {
                    FlowRow(horizontalArrangement = Arrangement.spacedBy(6.dp), verticalArrangement = Arrangement.spacedBy(6.dp)) {
                        allowedKinds.forEach { k ->
                            val bg = if (kind == k) accentColor else themeColors.surfaceInput
                            Surface(
                                onClick = { kind = k },
                                shape = RoundedCornerShape(12.dp),
                                color = bg,
                                border = BorderStroke(if (kind == k) 2.dp else 1.dp, if (kind == k) themeColors.primaryText else themeColors.subtleBorder),
                                modifier = Modifier.heightIn(min = 44.dp)
                            ) {
                                Box(contentAlignment = Alignment.Center, modifier = Modifier.padding(horizontal = 10.dp, vertical = 8.dp)) {
                                    Text(k, fontFamily = RubikFontFamily, fontWeight = FontWeight.Bold, fontSize = 11.sp, color = if (kind == k) picoboomForegroundOn(bg, themeColors.isDark) else themeColors.primaryText)
                                }
                            }
                        }
                    }
                }
                if (categories.isNotEmpty()) {
                    FlowRow(horizontalArrangement = Arrangement.spacedBy(6.dp), verticalArrangement = Arrangement.spacedBy(6.dp)) {
                        categories.forEach { c ->
                            val bg = if (catId == c.id) PicoCobalt else themeColors.surfaceInput
                            Surface(
                                onClick = { catId = c.id },
                                shape = RoundedCornerShape(12.dp),
                                color = bg,
                                border = BorderStroke(if (catId == c.id) 2.dp else 1.dp, if (catId == c.id) themeColors.primaryText else themeColors.subtleBorder),
                                modifier = Modifier.heightIn(min = 44.dp)
                            ) {
                                Box(contentAlignment = Alignment.Center, modifier = Modifier.padding(horizontal = 10.dp, vertical = 8.dp)) {
                                    Text(c.name, fontFamily = RubikFontFamily, fontWeight = FontWeight.Bold, fontSize = 11.sp, color = if (catId == c.id) PureWhite else themeColors.primaryText)
                                }
                            }
                        }
                    }
                }
            }
        )
    }

    if (showBulkImportDialog) {
        var raw by remember { mutableStateOf("") }
        val bulkKinds = when (mode) {
            PartyPackMode.DEEP_TALKS -> listOf("LEVEL_1", "LEVEL_2", "LEVEL_3", "WILDCARD")
            PartyPackMode.SECRET_COUNCIL -> listOf("BUILDER_POLICY", "SABOTEUR_POLICY")
            PartyPackMode.MYSTERY_HEIST -> listOf("CLUE", "METHOD")
            PartyPackMode.HUGOT -> listOf("PROMPT", "WORD")
            PartyPackMode.MOST_LIKELY_TO -> listOf("QUESTION", "CONSEQUENCE")
            PartyPackMode.INSIDER -> listOf("WORD", "BLACK_WORD", "OFF_LIMITS")
            else -> listOf("DEFAULT")
        }
        var bulkKind by remember { mutableStateOf(bulkKinds.first()) }
        val targetCatId = selectedCategoryId ?: categories.firstOrNull()?.id.orEmpty()
        PicoboomActionModal(
            title = "BULK IMPORT",
            subtitle = "Enter one item per line (use | for optional details).",
            headerColor = PicoCobalt,
            iconKind = StickerIconKind.IMPORT_LIST,
            primaryLabel = "Import Items",
            primaryEnabled = raw.isNotBlank() && targetCatId.isNotBlank(),
            primaryButtonColor = PicoElectricGreen,
            primaryButtonContentColor = JetInk,
            onPrimaryClick = {
                val added = onBulkImport(targetCatId, raw, bulkKind)
                Toast.makeText(context, "Added $added items", Toast.LENGTH_SHORT).show()
                showBulkImportDialog = false
            },
            dismissLabel = "Cancel",
            onDismiss = { showBulkImportDialog = false },
            bodyContent = {
                PicoboomInputFieldRow(
                    value = raw,
                    onValueChange = { raw = it },
                    placeholder = "One item per line...",
                    singleLine = false
                )
                if (bulkKinds.size > 1) {
                    FlowRow(horizontalArrangement = Arrangement.spacedBy(6.dp), verticalArrangement = Arrangement.spacedBy(6.dp)) {
                        bulkKinds.forEach { k ->
                            val bg = if (bulkKind == k) accentColor else themeColors.surfaceInput
                            Surface(
                                onClick = { bulkKind = k },
                                shape = RoundedCornerShape(12.dp),
                                color = bg,
                                border = BorderStroke(if (bulkKind == k) 2.dp else 1.dp, if (bulkKind == k) themeColors.primaryText else themeColors.subtleBorder),
                                modifier = Modifier.heightIn(min = 44.dp)
                            ) {
                                Box(contentAlignment = Alignment.Center, modifier = Modifier.padding(horizontal = 10.dp, vertical = 8.dp)) {
                                    Text(k, fontFamily = RubikFontFamily, fontWeight = FontWeight.Bold, fontSize = 11.sp, color = if (bulkKind == k) picoboomForegroundOn(bg, themeColors.isDark) else themeColors.primaryText)
                                }
                            }
                        }
                    }
                }
            }
        )
    }

    if (showAddCategoryDialog) {
        var name by remember { mutableStateOf("") }
        PicoboomActionModal(
            title = "NEW CATEGORY",
            subtitle = "Group cards inside this pack.",
            headerColor = PicoGold,
            iconKind = StickerIconKind.DECK_CARDS,
            primaryLabel = "Create Category",
            primaryEnabled = name.isNotBlank(),
            primaryButtonColor = PicoElectricGreen,
            primaryButtonContentColor = JetInk,
            onPrimaryClick = { onCreateCategory(name); showAddCategoryDialog = false },
            dismissLabel = "Cancel",
            onDismiss = { showAddCategoryDialog = false },
            bodyContent = {
                PicoboomInputFieldRow(
                    value = name,
                    onValueChange = { name = it },
                    placeholder = "Category name"
                )
            }
        )
    }

    editingCategory?.let { cat ->
        var newName by remember { mutableStateOf(cat.name) }
        PicoboomActionModal(
            title = "EDIT CATEGORY",
            subtitle = "Rename or remove this category.",
            headerColor = PicoCobalt,
            iconKind = StickerIconKind.EDIT_PENCIL,
            primaryLabel = "Save Name",
            primaryEnabled = newName.isNotBlank(),
            primaryButtonColor = PicoElectricGreen,
            primaryButtonContentColor = JetInk,
            onPrimaryClick = { onRenameCategory(cat, newName); editingCategory = null },
            dismissLabel = "Delete Category",
            onDismiss = { onDeleteCategory(cat.id); editingCategory = null },
            bodyContent = {
                PicoboomInputFieldRow(
                    value = newName,
                    onValueChange = { newName = it },
                    placeholder = "Category name"
                )
            }
        )
    }

    deletingItem?.let { item ->
        PicoboomActionModal(
            title = "DELETE ITEM?",
            subtitle = item.primaryText.take(120),
            headerColor = PicoMagenta,
            iconKind = StickerIconKind.TRASH_DELETE,
            primaryLabel = "Delete Item",
            primaryButtonColor = PicoMagenta,
            primaryButtonContentColor = PureWhite,
            onPrimaryClick = {
                onDeleteItem(item.id)
                deletingItem = null
            },
            dismissLabel = "Cancel",
            onDismiss = { deletingItem = null }
        )
    }
}
