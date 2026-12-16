package com.example.ui.screens

import android.content.ClipData
import android.content.ClipboardManager
import android.content.Context
import android.widget.Toast
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ExperimentalLayoutApi
import androidx.compose.foundation.layout.FlowRow
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.itemsIndexed
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.rounded.KeyboardArrowRight
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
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
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.data.DeckCodec
import com.example.data.DeckEntity
import com.example.data.DeckFull
import com.example.data.JustOneDeckEntity
import com.example.data.JustOneDeckFull
import com.example.data.MonikersDeckEntity
import com.example.data.MonikersDeckFull
import com.example.data.PartyPackDeckEntity
import com.example.data.PartyPackDeckFull
import com.example.data.PartyPackMode
import com.example.ui.components.DECK_BAND_CYCLE
import com.example.ui.components.DeepGameMascot
import com.example.ui.components.MascotKind
import com.example.ui.components.ComicSunburstBackground
import com.example.ui.components.PicoboomActionModal
import com.example.ui.components.PicoboomHubHeader
import com.example.ui.components.PicoboomInputFieldRow
import com.example.ui.components.PicoboomSolidPillButton
import com.example.ui.components.StickerIcon
import com.example.ui.components.StickerIconKind
import com.example.ui.theme.JetInk
import com.example.ui.theme.NunitoFontFamily
import com.example.ui.theme.PicoCobalt
import com.example.ui.theme.PicoCrimsonSplash
import com.example.ui.theme.PicoElectricGreen
import com.example.ui.theme.PicoGold
import com.example.ui.theme.PicoLime
import com.example.ui.theme.PicoMagenta
import com.example.ui.theme.PicoTangerine
import com.example.ui.theme.PicoTeal
import com.example.multiplayer.shortPickerLabel
import com.example.ui.theme.PicoViolet
import com.example.ui.theme.PicoboomTheme
import com.example.ui.theme.PureWhite
import com.example.ui.theme.RubikFontFamily
import com.example.viewmodel.MainGameMode

private val DECK_EMOJIS = listOf("🎉", "🔥", "💕", "😂", "💡", "✨", "🏠", "🌈", "🍕", "🎭", "🎨", "🔐", "🏛️", "🔍", "🍀", "🏮", "☕", "⭐")

private fun MainGameMode.partyPackModeOrNull(): PartyPackMode? = when (this) {
    MainGameMode.TELESTRATIONS -> PartyPackMode.TELESTRATIONS
    MainGameMode.DECRYPTO -> PartyPackMode.DECRYPTO
    MainGameMode.SECRET_COUNCIL -> PartyPackMode.SECRET_COUNCIL
    MainGameMode.MYSTERY_HEIST -> PartyPackMode.MYSTERY_HEIST
    MainGameMode.SO_CLOVER -> PartyPackMode.SO_CLOVER
    MainGameMode.DEEP_TALKS -> PartyPackMode.DEEP_TALKS
    MainGameMode.HUGOT -> PartyPackMode.HUGOT
    MainGameMode.PARANOIA -> PartyPackMode.PARANOIA
    MainGameMode.CHARADES -> PartyPackMode.CHARADES
    MainGameMode.COMEDY_GOD -> PartyPackMode.COMEDY_GOD
    MainGameMode.MOST_LIKELY_TO -> PartyPackMode.MOST_LIKELY_TO
    MainGameMode.CODENAMES -> PartyPackMode.CODENAMES
    MainGameMode.INSIDER -> PartyPackMode.INSIDER
    else -> null
}

private fun MainGameMode.deckAccentColor(): Color = when (this) {
    MainGameMode.TRUTH_OR_DARE,
    MainGameMode.DEEP_TALKS,
    MainGameMode.HUGOT -> PicoMagenta
    MainGameMode.JUST_ONE,
    MainGameMode.SO_CLOVER -> PicoLime
    MainGameMode.MONIKERS,
    MainGameMode.DECRYPTO,
    MainGameMode.PARANOIA,
    MainGameMode.INSIDER -> PicoViolet
    MainGameMode.TELESTRATIONS,
    MainGameMode.MOST_LIKELY_TO -> PicoTeal
    MainGameMode.SECRET_COUNCIL -> PicoTangerine
    MainGameMode.MYSTERY_HEIST,
    MainGameMode.CODENAMES -> PicoCobalt
    MainGameMode.CHARADES,
    MainGameMode.COMEDY_GOD -> PicoGold
    else -> PicoMagenta
}

@Composable
fun DeckManagerScreen(
    scopedMode: MainGameMode,
    decks: List<DeckFull>,
    justOneDecks: List<JustOneDeckFull>,
    monikersDecks: List<MonikersDeckFull>,
    partyPackDecks: List<PartyPackDeckFull>,
    hapticsEnabled: Boolean,
    onBack: () -> Unit,
    onOpenDeckDetail: (String) -> Unit,
    onCreateDeck: (name: String, emoji: String) -> Unit,
    onRenameDeck: (deck: DeckEntity, newName: String, newEmoji: String) -> Unit,
    onDuplicateDeck: (DeckFull) -> Unit,
    onDeleteDeck: (String) -> Unit,
    onEncodeDeckCode: (DeckFull) -> String,
    onImportDeckCode: (String, (Result<DeckEntity>) -> Unit) -> Unit,
    onOpenJustOneDeckDetail: (String) -> Unit,
    onCreateJustOneDeck: (name: String, emoji: String) -> Unit,
    onRenameJustOneDeck: (deck: JustOneDeckEntity, newName: String, newEmoji: String) -> Unit,
    onDuplicateJustOneDeck: (JustOneDeckFull) -> Unit,
    onDeleteJustOneDeck: (String) -> Unit,
    onEncodeJustOneDeckCode: (JustOneDeckFull) -> String,
    onImportJustOneDeckCode: (String, (Result<JustOneDeckEntity>) -> Unit) -> Unit,
    onOpenMonikersDeckDetail: (String) -> Unit,
    onCreateMonikersDeck: (name: String, emoji: String) -> Unit,
    onRenameMonikersDeck: (deck: MonikersDeckEntity, newName: String, newEmoji: String) -> Unit,
    onDuplicateMonikersDeck: (MonikersDeckFull) -> Unit,
    onDeleteMonikersDeck: (String) -> Unit,
    onEncodeMonikersDeckCode: (MonikersDeckFull) -> String,
    onImportMonikersDeckCode: (String, (Result<MonikersDeckEntity>) -> Unit) -> Unit,
    onOpenPartyPackDetail: (String) -> Unit,
    onCreatePartyPack: (mode: PartyPackMode, name: String, emoji: String) -> Unit,
    onRenamePartyPack: (deck: PartyPackDeckEntity, newName: String, newEmoji: String) -> Unit,
    onDuplicatePartyPack: (PartyPackDeckFull) -> Unit,
    onDeletePartyPack: (String) -> Unit,
    onEncodePartyPackCode: (PartyPackDeckFull) -> String,
    onImportPartyPackCode: (String, (Result<PartyPackDeckEntity>) -> Unit) -> Unit
) {
    val context = LocalContext.current
    val activePackMode = scopedMode.partyPackModeOrNull()

    var showCreateDialog by remember { mutableStateOf(false) }
    var editingTodDeck by remember { mutableStateOf<DeckEntity?>(null) }
    var deletingTodDeck by remember { mutableStateOf<DeckEntity?>(null) }
    var editingJoDeck by remember { mutableStateOf<JustOneDeckEntity?>(null) }
    var deletingJoDeck by remember { mutableStateOf<JustOneDeckEntity?>(null) }
    var editingMonikersDeck by remember { mutableStateOf<MonikersDeckEntity?>(null) }
    var deletingMonikersDeck by remember { mutableStateOf<MonikersDeckEntity?>(null) }
    var editingPartyPack by remember { mutableStateOf<PartyPackDeckEntity?>(null) }
    var deletingPartyPack by remember { mutableStateOf<PartyPackDeckEntity?>(null) }
    var exportingCode by remember { mutableStateOf<Pair<String, String>?>(null) }
    var showImportCodeDialog by remember { mutableStateOf(false) }

    val themeColors = PicoboomTheme.colors

    ComicSunburstBackground(primaryRed = PicoGold) {
        Column(
            modifier = Modifier
                .fillMaxSize()
                .widthIn(max = 640.dp)
                .align(Alignment.Center)
                .navigationBarsPadding()
        ) {
            PicoboomHubHeader(
                title = "DECKS",
                accentColor = scopedMode.deckAccentColor(),
                onBack = onBack,
                actionLabel = "Import",
                onActionClick = { showImportCodeDialog = true },
                actionTestTag = "deck_import_code_button",
                stats = emptyList(),
                hapticsEnabled = hapticsEnabled,
                bannerArt = {
                    Column(horizontalAlignment = Alignment.CenterHorizontally) {
                        DeepGameMascot(
                            kind = mascotForMode(scopedMode),
                            size = 58.dp,
                            animate = false
                        )
                        Spacer(modifier = Modifier.height(6.dp))
                        Surface(
                            shape = RoundedCornerShape(50),
                            color = PureWhite.copy(alpha = 0.20f),
                            border = BorderStroke(1.dp, PureWhite.copy(alpha = 0.35f))
                        ) {
                            Text(
                                text = scopedMode.shortPickerLabel().uppercase(),
                                fontFamily = RubikFontFamily,
                                fontWeight = FontWeight.Black,
                                fontSize = 12.sp,
                                color = PureWhite,
                                modifier = Modifier.padding(horizontal = 12.dp, vertical = 4.dp)
                            )
                        }
                    }
                }
            )

            val scopedListEmpty = when (scopedMode) {
                MainGameMode.TRUTH_OR_DARE -> decks.isEmpty()
                MainGameMode.JUST_ONE -> justOneDecks.isEmpty()
                MainGameMode.MONIKERS -> monikersDecks.isEmpty()
                else -> partyPackDecks.none { it.deck.mode == activePackMode }
            }

            if (scopedListEmpty) {
                Box(
                    modifier = Modifier
                        .weight(1f)
                        .fillMaxWidth()
                        .padding(horizontal = 24.dp),
                    contentAlignment = Alignment.Center
                ) {
                    Surface(
                        shape = RoundedCornerShape(24.dp),
                        color = themeColors.surfaceCard,
                        border = BorderStroke(1.dp, themeColors.subtleBorder)
                    ) {
                        Text(
                            text = "No decks yet",
                            fontFamily = RubikFontFamily,
                            fontWeight = FontWeight.Bold,
                            fontSize = 15.sp,
                            color = themeColors.secondaryText,
                            modifier = Modifier.padding(22.dp)
                        )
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
                    when (scopedMode) {
                        MainGameMode.TRUTH_OR_DARE -> {
                            itemsIndexed(decks, key = { _, d -> d.deck.id }) { idx, deckFull ->
                                PicoboomDeckManageCard(
                                    title = deckFull.deck.name,
                                    subtitle = "${deckFull.truthCount} Truth • ${deckFull.dareCount} Dare • ${deckFull.categories.size} Groups",
                                    emoji = deckFull.deck.emoji,
                                    accentColor = DECK_BAND_CYCLE[idx % DECK_BAND_CYCLE.size],
                                    onOpen = { onOpenDeckDetail(deckFull.deck.id) },
                                    onEdit = { editingTodDeck = deckFull.deck },
                                    onDuplicate = { onDuplicateDeck(deckFull) },
                                    onShareCode = { exportingCode = deckFull.deck.name to onEncodeDeckCode(deckFull) },
                                    onDelete = { deletingTodDeck = deckFull.deck }
                                )
                            }
                        }
                        MainGameMode.JUST_ONE -> {
                            itemsIndexed(justOneDecks, key = { _, d -> d.deck.id }) { idx, joFull ->
                                PicoboomDeckManageCard(
                                    title = joFull.deck.name,
                                    subtitle = "${joFull.totalCount} cards • ${joFull.totalCount * 5} words",
                                    emoji = joFull.deck.emoji,
                                    accentColor = DECK_BAND_CYCLE[idx % DECK_BAND_CYCLE.size],
                                    onOpen = { onOpenJustOneDeckDetail(joFull.deck.id) },
                                    onEdit = { editingJoDeck = joFull.deck },
                                    onDuplicate = { onDuplicateJustOneDeck(joFull) },
                                    onShareCode = { exportingCode = joFull.deck.name to onEncodeJustOneDeckCode(joFull) },
                                    onDelete = { deletingJoDeck = joFull.deck }
                                )
                            }
                        }
                        MainGameMode.MONIKERS -> {
                            itemsIndexed(monikersDecks, key = { _, d -> d.deck.id }) { idx, monFull ->
                                PicoboomDeckManageCard(
                                    title = monFull.deck.name,
                                    subtitle = "${monFull.totalCount} cards • ${monFull.categories.size} categories",
                                    emoji = monFull.deck.emoji,
                                    accentColor = DECK_BAND_CYCLE[idx % DECK_BAND_CYCLE.size],
                                    onOpen = { onOpenMonikersDeckDetail(monFull.deck.id) },
                                    onEdit = { editingMonikersDeck = monFull.deck },
                                    onDuplicate = { onDuplicateMonikersDeck(monFull) },
                                    onShareCode = { exportingCode = monFull.deck.name to onEncodeMonikersDeckCode(monFull) },
                                    onDelete = { deletingMonikersDeck = monFull.deck }
                                )
                            }
                        }
                        else -> {
                            val packsForMode = partyPackDecks.filter { it.deck.mode == activePackMode }
                            itemsIndexed(packsForMode, key = { _, p -> p.deck.id }) { idx, packFull ->
                                PicoboomDeckManageCard(
                                    title = packFull.deck.name,
                                    subtitle = "${packFull.totalCount} items • ${packFull.categories.size} categories",
                                    emoji = packFull.deck.emoji,
                                    accentColor = DECK_BAND_CYCLE[idx % DECK_BAND_CYCLE.size],
                                    onOpen = { onOpenPartyPackDetail(packFull.deck.id) },
                                    onEdit = { editingPartyPack = packFull.deck },
                                    onDuplicate = { onDuplicatePartyPack(packFull) },
                                    onShareCode = { exportingCode = packFull.deck.name to onEncodePartyPackCode(packFull) },
                                    onDelete = { deletingPartyPack = packFull.deck }
                                )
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
                    text = "New Deck",
                    onClick = { showCreateDialog = true },
                    containerColor = PicoElectricGreen,
                    contentColor = PureWhite,
                    height = 58.dp,
                    fontSize = 18.sp,
                    hapticsEnabled = hapticsEnabled,
                    modifier = Modifier.fillMaxWidth(),
                    testTag = "new_deck_button"
                )
            }
        }
    }

    if (showCreateDialog) {
        DeckEditorDialog(
            title = "New ${scopedMode.shortPickerLabel()} Deck",
            initialName = "",
            initialEmoji = when (scopedMode) {
                MainGameMode.TRUTH_OR_DARE -> "🎉"
                MainGameMode.JUST_ONE -> "💡"
                MainGameMode.MONIKERS -> "🎭"
                else -> activePackMode?.defaultEmoji ?: "✨"
            },
            onDismiss = { showCreateDialog = false },
            onConfirm = { name, emoji ->
                when (scopedMode) {
                    MainGameMode.TRUTH_OR_DARE -> onCreateDeck(name, emoji)
                    MainGameMode.JUST_ONE -> onCreateJustOneDeck(name, emoji)
                    MainGameMode.MONIKERS -> onCreateMonikersDeck(name, emoji)
                    else -> activePackMode?.let { onCreatePartyPack(it, name, emoji) }
                }
                showCreateDialog = false
            }
        )
    }

    editingTodDeck?.let { deck ->
        DeckEditorDialog(
            title = "Edit Deck",
            initialName = deck.name,
            initialEmoji = deck.emoji,
            onDismiss = { editingTodDeck = null },
            onConfirm = { name, emoji ->
                onRenameDeck(deck, name, emoji)
                editingTodDeck = null
            }
        )
    }

    editingJoDeck?.let { deck ->
        DeckEditorDialog(
            title = "Edit Just One Deck",
            initialName = deck.name,
            initialEmoji = deck.emoji,
            onDismiss = { editingJoDeck = null },
            onConfirm = { name, emoji ->
                onRenameJustOneDeck(deck, name, emoji)
                editingJoDeck = null
            }
        )
    }

    editingMonikersDeck?.let { deck ->
        DeckEditorDialog(
            title = "Edit Monikers Deck",
            initialName = deck.name,
            initialEmoji = deck.emoji,
            onDismiss = { editingMonikersDeck = null },
            onConfirm = { name, emoji ->
                onRenameMonikersDeck(deck, name, emoji)
                editingMonikersDeck = null
            }
        )
    }

    editingPartyPack?.let { deck ->
        DeckEditorDialog(
            title = "Edit ${deck.mode.label} Pack",
            initialName = deck.name,
            initialEmoji = deck.emoji,
            onDismiss = { editingPartyPack = null },
            onConfirm = { name, emoji ->
                onRenamePartyPack(deck, name, emoji)
                editingPartyPack = null
            }
        )
    }

    deletingTodDeck?.let { deck ->
        ConfirmDeleteDeckDialog(
            deckName = deck.name,
            onDismiss = { deletingTodDeck = null },
            onConfirm = {
                onDeleteDeck(deck.id)
                deletingTodDeck = null
            }
        )
    }

    deletingJoDeck?.let { deck ->
        ConfirmDeleteDeckDialog(
            deckName = deck.name,
            onDismiss = { deletingJoDeck = null },
            onConfirm = {
                onDeleteJustOneDeck(deck.id)
                deletingJoDeck = null
            }
        )
    }

    deletingMonikersDeck?.let { deck ->
        ConfirmDeleteDeckDialog(
            deckName = deck.name,
            onDismiss = { deletingMonikersDeck = null },
            onConfirm = {
                onDeleteMonikersDeck(deck.id)
                deletingMonikersDeck = null
            }
        )
    }

    deletingPartyPack?.let { deck ->
        ConfirmDeleteDeckDialog(
            deckName = deck.name,
            onDismiss = { deletingPartyPack = null },
            onConfirm = {
                onDeletePartyPack(deck.id)
                deletingPartyPack = null
            }
        )
    }

    exportingCode?.let { (name, code) ->
        PicoboomActionModal(
            title = "SHARE DECK",
            subtitle = "Send this code for '$name' to a friend.",
            headerColor = PicoCobalt,
            iconKind = StickerIconKind.SHARE_SEND,
            primaryLabel = "Copy code",
            onPrimaryClick = {
                copyTextToClipboard(context, code)
                Toast.makeText(context, "Deck code copied!", Toast.LENGTH_SHORT).show()
                exportingCode = null
            },
            dismissLabel = "Close",
            onDismiss = { exportingCode = null },
            hapticsEnabled = hapticsEnabled
        ) {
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
    }

    if (showImportCodeDialog) {
        var codeInput by rememberSaveable { mutableStateOf("") }
        var errorMsg by remember { mutableStateOf<String?>(null) }

        PicoboomActionModal(
            title = "IMPORT DECK CODE",
            subtitle = "Paste a ${scopedMode.shortPickerLabel()} deck code.",
            headerColor = PicoTeal,
            iconKind = StickerIconKind.IMPORT_LIST,
            primaryLabel = "Import",
            primaryEnabled = codeInput.isNotBlank(),
            onPrimaryClick = {
                val trimmed = codeInput.trim()
                when (scopedMode) {
                    MainGameMode.JUST_ONE -> {
                        if (!trimmed.startsWith(DeckCodec.JUST_ONE_CODE_PREFIX)) {
                            errorMsg = "Use a Just One deck code."
                        } else {
                            onImportJustOneDeckCode(trimmed) { res ->
                                res.onSuccess { showImportCodeDialog = false }
                                    .onFailure { err -> errorMsg = err.message ?: "Invalid code" }
                            }
                        }
                    }
                    MainGameMode.MONIKERS -> {
                        if (!trimmed.startsWith(DeckCodec.MONIKERS_CODE_PREFIX)) {
                            errorMsg = "Use a Monikers deck code."
                        } else {
                            onImportMonikersDeckCode(trimmed) { res ->
                                res.onSuccess { showImportCodeDialog = false }
                                    .onFailure { err -> errorMsg = err.message ?: "Invalid code" }
                            }
                        }
                    }
                    MainGameMode.TRUTH_OR_DARE -> {
                        if (trimmed.startsWith(DeckCodec.JUST_ONE_CODE_PREFIX) ||
                            trimmed.startsWith(DeckCodec.MONIKERS_CODE_PREFIX) ||
                            trimmed.startsWith(DeckCodec.DEEP_PACK_CODE_PREFIX)
                        ) {
                            errorMsg = "Use a Truth or Dare deck code."
                        } else {
                            onImportDeckCode(trimmed) { res ->
                                res.onSuccess { showImportCodeDialog = false }
                                    .onFailure { err -> errorMsg = err.message ?: "Invalid code" }
                            }
                        }
                    }
                    else -> {
                        if (!trimmed.startsWith(DeckCodec.DEEP_PACK_CODE_PREFIX)) {
                            errorMsg = "Use a ${scopedMode.shortPickerLabel()} pack code."
                        } else {
                            onImportPartyPackCode(trimmed) { res ->
                                res.onSuccess { pack ->
                                    if (pack.mode != activePackMode) {
                                        onDeletePartyPack(pack.id)
                                        errorMsg = "Code belongs to ${pack.mode.label}."
                                    } else {
                                        showImportCodeDialog = false
                                    }
                                }.onFailure { err -> errorMsg = err.message ?: "Invalid code" }
                            }
                        }
                    }
                }
            },
            dismissLabel = "Cancel",
            onDismiss = { showImportCodeDialog = false },
            hapticsEnabled = hapticsEnabled
        ) {
            PicoboomInputFieldRow(
                value = codeInput,
                onValueChange = {
                    codeInput = it
                    errorMsg = null
                },
                placeholder = "Paste shared code here...",
                singleLine = false,
                onClearOrRemove = if (codeInput.isNotEmpty()) ({ codeInput = "" }) else null
            )
            TextButton(
                onClick = {
                    val clip = readClipboardText(context)
                    if (clip.isNotBlank()) {
                        codeInput = clip
                        errorMsg = null
                    }
                }
            ) {
                StickerIcon(kind = StickerIconKind.PASTE_CLIPBOARD, size = 18.dp)
                Spacer(Modifier.width(6.dp))
                Text(
                    text = "Paste from clipboard",
                    fontFamily = RubikFontFamily,
                    fontWeight = FontWeight.Bold,
                    color = if (themeColors.isDark) PicoTeal else PicoCobalt
                )
            }
            if (errorMsg != null) {
                Text(
                    text = errorMsg ?: "",
                    color = PicoCrimsonSplash,
                    fontFamily = NunitoFontFamily,
                    fontWeight = FontWeight.Bold,
                    fontSize = 13.sp
                )
            }
        }
    }
}

@Composable
private fun PicoboomDeckManageCard(
    title: String,
    subtitle: String,
    emoji: String,
    accentColor: Color,
    onOpen: () -> Unit,
    onEdit: () -> Unit,
    onDuplicate: () -> Unit,
    onShareCode: () -> Unit,
    onDelete: () -> Unit
) {
    val themeColors = PicoboomTheme.colors
    Surface(
        shape = RoundedCornerShape(22.dp),
        color = themeColors.surfaceCard,
        border = BorderStroke(1.dp, themeColors.subtleBorder),
        modifier = Modifier
            .fillMaxWidth()
            .clip(RoundedCornerShape(22.dp))
            .clickable(onClick = onOpen)
    ) {
        Column(modifier = Modifier.padding(14.dp)) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                verticalAlignment = Alignment.CenterVertically
            ) {
                Box(
                    modifier = Modifier
                        .size(48.dp)
                        .clip(RoundedCornerShape(16.dp))
                        .background(accentColor.copy(alpha = if (themeColors.isDark) 0.28f else 0.20f)),
                    contentAlignment = Alignment.Center
                ) {
                    Text(text = emoji, fontSize = 24.sp)
                }
                Spacer(modifier = Modifier.width(12.dp))
                Column(modifier = Modifier.weight(1f)) {
                    Text(
                        text = title,
                        fontFamily = RubikFontFamily,
                        fontWeight = FontWeight.Bold,
                        fontSize = 17.sp,
                        letterSpacing = (-0.25).sp,
                        color = themeColors.primaryText,
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis
                    )
                    Text(
                        text = subtitle,
                        fontFamily = NunitoFontFamily,
                        fontWeight = FontWeight.Normal,
                        fontSize = 13.sp,
                        color = themeColors.mutedCaption,
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis
                    )
                }
                Icon(
                    imageVector = Icons.AutoMirrored.Rounded.KeyboardArrowRight,
                    contentDescription = "Open deck",
                    tint = themeColors.mutedCaption
                )
            }

            Spacer(modifier = Modifier.height(8.dp))

            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.End,
                verticalAlignment = Alignment.CenterVertically
            ) {
                IconButton(onClick = onEdit) {
                    StickerIcon(kind = StickerIconKind.EDIT_PENCIL, size = 24.dp, stickerHalo = true, contentDescription = "Edit")
                }
                IconButton(onClick = onDuplicate) {
                    StickerIcon(kind = StickerIconKind.DUPLICATE_CARDS, size = 24.dp, stickerHalo = true, contentDescription = "Duplicate")
                }
                IconButton(onClick = onShareCode) {
                    StickerIcon(kind = StickerIconKind.SHARE_SEND, size = 24.dp, stickerHalo = true, contentDescription = "Share Code")
                }
                IconButton(onClick = onDelete) {
                    StickerIcon(kind = StickerIconKind.TRASH_DELETE, size = 24.dp, stickerHalo = true, contentDescription = "Delete")
                }
            }
        }
    }
}

@Composable
private fun ConfirmDeleteDeckDialog(
    deckName: String,
    onDismiss: () -> Unit,
    onConfirm: () -> Unit
) {
    PicoboomActionModal(
        title = "DELETE DECK?",
        subtitle = "Removes '$deckName' and all cards inside.",
        headerColor = PicoCrimsonSplash,
        iconKind = StickerIconKind.TRASH_DELETE,
        primaryLabel = "Delete deck",
        primaryButtonColor = PicoCrimsonSplash,
        primaryButtonContentColor = PureWhite,
        onPrimaryClick = onConfirm,
        dismissLabel = "Cancel",
        onDismiss = onDismiss
    )
}

@OptIn(ExperimentalLayoutApi::class)
@Composable
private fun DeckEditorDialog(
    title: String,
    initialName: String,
    initialEmoji: String,
    onDismiss: () -> Unit,
    onConfirm: (String, String) -> Unit
) {
    val themeColors = PicoboomTheme.colors
    var name by remember { mutableStateOf(initialName) }
    var emoji by remember { mutableStateOf(initialEmoji) }

    PicoboomActionModal(
        title = title.uppercase(),
        headerColor = PicoMagenta,
        iconKind = StickerIconKind.DECK_CARDS,
        primaryLabel = "Save deck",
        primaryEnabled = name.isNotBlank(),
        onPrimaryClick = { if (name.isNotBlank()) onConfirm(name, emoji) },
        dismissLabel = "Cancel",
        onDismiss = onDismiss
    ) {
        PicoboomInputFieldRow(
            value = name,
            onValueChange = { name = it },
            placeholder = "Deck name",
            onClearOrRemove = if (name.isNotEmpty()) ({ name = "" }) else null
        )
        Text(
            text = "Pick icon",
            fontFamily = NunitoFontFamily,
            fontWeight = FontWeight.Normal,
            fontSize = 13.sp,
            color = themeColors.mutedCaption
        )
        FlowRow(
            horizontalArrangement = Arrangement.spacedBy(8.dp),
            verticalArrangement = Arrangement.spacedBy(8.dp)
        ) {
            DECK_EMOJIS.forEach { item ->
                val selected = item == emoji
                Surface(
                    shape = CircleShape,
                    color = if (selected) PicoGold else themeColors.surfaceInput,
                    border = BorderStroke(
                        if (selected) 2.5.dp else 1.dp,
                        if (selected) JetInk else themeColors.subtleBorder
                    ),
                    modifier = Modifier
                        .size(44.dp)
                        .clip(CircleShape)
                        .clickable { emoji = item }
                ) {
                    Box(contentAlignment = Alignment.Center) {
                        Text(text = item, fontSize = 20.sp)
                    }
                }
            }
        }
    }
}

fun copyTextToClipboard(context: Context, text: String) {
    val cm = context.getSystemService(Context.CLIPBOARD_SERVICE) as ClipboardManager
    cm.setPrimaryClip(ClipData.newPlainText("Deck Code", text))
}

fun readClipboardText(context: Context): String {
    val cm = context.getSystemService(Context.CLIPBOARD_SERVICE) as ClipboardManager
    return cm.primaryClip?.getItemAt(0)?.coerceToText(context)?.toString().orEmpty()
}
