package com.example.data

import android.content.Context
import androidx.room.Room
import androidx.room.migration.Migration
import androidx.sqlite.db.SupportSQLiteDatabase
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.first
import java.util.UUID

class PartyRepository(
    private val dao: PartyGameDao,
    private val settingsStore: SettingsStore
) {
    val playerGroups: Flow<List<PlayerGroupWithPlayers>> = observePlayerGroupsWithPlayers(dao)
    val decksFull: Flow<List<DeckFull>> = observeDecksFull(dao)
    val justOneDecksFull: Flow<List<JustOneDeckFull>> = observeJustOneDecksFull(dao)
    val monikersDecksFull: Flow<List<MonikersDeckFull>> = observeMonikersDecksFull(dao)
    val partyPackDecksFull: Flow<List<PartyPackDeckFull>> = observePartyPackDecksFull(dao)
    val spectrumPairs: Flow<List<SpectrumPairEntity>> = dao.observeSpectrumPairs()
    val settings: Flow<GameSettings> = settingsStore.settingsFlow

    fun observeCategoriesForDeck(deckId: String): Flow<List<CategoryEntity>> =
        dao.observeCategoriesForDeck(deckId)

    fun observeCardsForDeck(deckId: String): Flow<List<CardEntity>> =
        dao.observeCardsForDeck(deckId)

    fun observeJustOneCardsForDeck(deckId: String): Flow<List<JustOneCardEntity>> =
        dao.observeJustOneCardsForDeck(deckId)

    fun observeMonikersCategoriesForDeck(deckId: String): Flow<List<MonikersCategoryEntity>> =
        dao.observeMonikersCategoriesForDeck(deckId)

    fun observeMonikersCardsForDeck(deckId: String): Flow<List<MonikersCardEntity>> =
        dao.observeMonikersCardsForDeck(deckId)

    fun observePartyPackCategoriesForDeck(deckId: String): Flow<List<PartyPackCategoryEntity>> =
        dao.observePartyPackCategoriesForDeck(deckId)

    fun observePartyPackItemsForDeck(deckId: String): Flow<List<PartyPackItemEntity>> =
        dao.observePartyPackItemsForDeck(deckId)

    suspend fun ensureSeeded() {
        val noDecks = dao.getDeckCount() == 0
        val noGroups = dao.getPlayerGroupCount() == 0
        val noPairs = dao.getSpectrumPairCount() == 0
        val noJustOneDecks = dao.getJustOneDeckCount() == 0
        val noMonikersDecks = dao.getMonikersDeckCount() == 0
        val noPartyPacks = dao.getPartyPackDeckCount() == 0
        val existingPackIds = if (noPartyPacks) emptySet() else dao.getPartyPackDeckIds().toSet()
        val missingPackModes = if (noPartyPacks) {
            emptyList()
        } else {
            PartyPackMode.entries.filter { dao.getPartyPackDeckCountByMode(it) == 0 }
        }
        val seedForCheck = StarterDecks.createSeedBundle()
        val missingPackIds = if (noPartyPacks) {
            emptySet()
        } else {
            seedForCheck.partyPackDecks.map { it.id }.toSet() - existingPackIds
        }

        if (noDecks || noGroups || noPairs || noJustOneDecks || noMonikersDecks || noPartyPacks || missingPackModes.isNotEmpty() || missingPackIds.isNotEmpty()) {
            val seed = seedForCheck
            if (noGroups) {
                dao.insertPlayerGroups(seed.groups)
                dao.insertPlayers(seed.players)
            }
            if (noDecks) {
                dao.insertDecks(seed.decks)
                dao.insertCategories(seed.categories)
                dao.insertCards(seed.cards)
            }
            if (noPairs) {
                dao.insertSpectrumPairs(seed.spectrumPairs)
            }
            if (noJustOneDecks) {
                dao.insertJustOneDecks(seed.justOneDecks)
                dao.insertJustOneCards(seed.justOneCards)
            }
            if (noMonikersDecks) {
                dao.insertMonikersDecks(seed.monikersDecks)
                dao.insertMonikersCategories(seed.monikersCategories)
                dao.insertMonikersCards(seed.monikersCards)
            }
            if (noPartyPacks) {
                dao.insertPartyPackDecks(seed.partyPackDecks)
                dao.insertPartyPackCategories(seed.partyPackCategories)
                dao.insertPartyPackItems(seed.partyPackItems)
            } else if (missingPackModes.isNotEmpty() || missingPackIds.isNotEmpty()) {
                val missingSet = missingPackModes.toSet()
                val newDecks = seed.partyPackDecks.filter { it.mode in missingSet || it.id in missingPackIds }
                val newDeckIds = newDecks.map { it.id }.toSet()
                val newCats = seed.partyPackCategories.filter { it.deckId in newDeckIds }
                val newItems = seed.partyPackItems.filter { it.deckId in newDeckIds }
                if (newDecks.isNotEmpty()) {
                    dao.insertPartyPackDecks(newDecks)
                    dao.insertPartyPackCategories(newCats)
                    dao.insertPartyPackItems(newItems)
                }
            }
        }
    }

    // ---- Player Groups & Players ----

    suspend fun createPlayerGroup(name: String, initialPlayers: List<Pair<String, String>> = emptyList()): String {
        val groupId = UUID.randomUUID().toString()
        val now = System.currentTimeMillis()
        dao.insertPlayerGroup(
            PlayerGroupEntity(
                id = groupId,
                name = name.trim().ifEmpty { "New Group" },
                createdAt = now
            )
        )
        val entities = initialPlayers.mapIndexedNotNull { idx, (pName, photo) ->
            if (pName.isBlank()) null
            else PlayerEntity(UUID.randomUUID().toString(), groupId, pName.trim(), photo, now + idx)
        }
        if (entities.isNotEmpty()) dao.insertPlayers(entities)
        return groupId
    }

    suspend fun renamePlayerGroup(group: PlayerGroupEntity, newName: String) {
        dao.updatePlayerGroup(group.copy(name = newName.trim().ifEmpty { group.name }))
    }

    suspend fun deletePlayerGroup(groupId: String) {
        dao.deletePlayerGroupById(groupId)
    }

    suspend fun addPlayer(groupId: String, name: String, photoDataUrl: String) {
        if (name.isBlank()) return
        dao.insertPlayer(
            PlayerEntity(
                id = UUID.randomUUID().toString(),
                groupId = groupId,
                name = name.trim(),
                photoDataUrl = photoDataUrl
            )
        )
    }

    suspend fun updatePlayer(player: PlayerEntity) {
        dao.updatePlayer(player)
    }

    suspend fun deletePlayer(playerId: String) {
        dao.deletePlayerById(playerId)
    }

    // ---- Truth or Dare Decks, Sub-Categories & Cards ----

    suspend fun createDeck(name: String, emoji: String): String {
        val deckId = UUID.randomUUID().toString()
        val now = System.currentTimeMillis()
        val deck = DeckEntity(deckId, name.trim().ifEmpty { "New Deck" }, emoji.ifBlank { "🃏" }, now)
        val defaultCat = CategoryEntity(UUID.randomUUID().toString(), deckId, "General", now)
        dao.insertDeckBundle(deck, listOf(defaultCat), emptyList())
        return deckId
    }

    suspend fun renameDeck(deck: DeckEntity, newName: String, newEmoji: String) {
        dao.updateDeck(deck.copy(name = newName.trim().ifEmpty { deck.name }, emoji = newEmoji.ifBlank { deck.emoji }))
    }

    suspend fun duplicateDeck(deckFull: DeckFull): String {
        val newDeckId = UUID.randomUUID().toString()
        val now = System.currentTimeMillis()
        val newDeck = DeckEntity(newDeckId, "${deckFull.deck.name} Copy", deckFull.deck.emoji, now)
        val catIdMap = mutableMapOf<String, String>()
        val newCats = deckFull.categories.mapIndexed { idx, cat ->
            val newCatId = UUID.randomUUID().toString()
            catIdMap[cat.id] = newCatId
            cat.copy(id = newCatId, deckId = newDeckId, createdAt = now + idx)
        }
        val fallbackCatId = newCats.firstOrNull()?.id ?: UUID.randomUUID().toString()
        val finalCats = if (newCats.isEmpty()) {
            listOf(CategoryEntity(fallbackCatId, newDeckId, "General", now))
        } else newCats

        val newCards = deckFull.cards.mapIndexed { idx, card ->
            card.copy(
                id = UUID.randomUUID().toString(),
                deckId = newDeckId,
                categoryId = catIdMap[card.categoryId] ?: fallbackCatId,
                createdAt = now + idx
            )
        }
        dao.insertDeckBundle(newDeck, finalCats, newCards)
        return newDeckId
    }

    suspend fun deleteDeck(deckId: String) {
        dao.deleteDeckById(deckId)
    }

    suspend fun createCategory(deckId: String, name: String): String {
        val cid = UUID.randomUUID().toString()
        dao.insertCategory(CategoryEntity(cid, deckId, name.trim().ifEmpty { "Category" }))
        return cid
    }

    suspend fun renameCategory(category: CategoryEntity, newName: String) {
        dao.updateCategory(category.copy(name = newName.trim().ifEmpty { category.name }))
    }

    suspend fun deleteCategory(categoryId: String) {
        dao.deleteCategoryWithCards(categoryId)
    }

    suspend fun addCard(deckId: String, categoryId: String, type: CardType, text: String, secondaryText: String) {
        if (text.isBlank()) return
        dao.insertCard(
            CardEntity(
                id = UUID.randomUUID().toString(),
                deckId = deckId,
                categoryId = categoryId,
                type = type,
                text = text.trim(),
                secondaryText = secondaryText.trim()
            )
        )
    }

    suspend fun addCards(cards: List<CardEntity>) {
        if (cards.isNotEmpty()) dao.insertCards(cards)
    }

    suspend fun updateCard(card: CardEntity) = dao.updateCard(card)

    suspend fun toggleCardFavorite(card: CardEntity) = dao.updateCard(card.copy(isFavorite = !card.isFavorite))

    suspend fun deleteCard(cardId: String) = dao.deleteCardById(cardId)

    // ---- Just One Decks & 5-Word Cards ----

    suspend fun createJustOneDeck(name: String, emoji: String): String {
        val deckId = UUID.randomUUID().toString()
        val deck = JustOneDeckEntity(
            id = deckId,
            name = name.trim().ifEmpty { "New Just One Deck" },
            emoji = emoji.ifBlank { "💡" },
            createdAt = System.currentTimeMillis()
        )
        dao.insertJustOneDeck(deck)
        return deckId
    }

    suspend fun renameJustOneDeck(deck: JustOneDeckEntity, newName: String, newEmoji: String) {
        dao.updateJustOneDeck(
            deck.copy(
                name = newName.trim().ifEmpty { deck.name },
                emoji = newEmoji.ifBlank { deck.emoji }
            )
        )
    }

    suspend fun duplicateJustOneDeck(deckFull: JustOneDeckFull): String {
        val newDeckId = UUID.randomUUID().toString()
        val now = System.currentTimeMillis()
        val newDeck = JustOneDeckEntity(newDeckId, "${deckFull.deck.name} Copy", deckFull.deck.emoji, now)
        val newCards = deckFull.cards.mapIndexed { idx, card ->
            card.copy(id = UUID.randomUUID().toString(), deckId = newDeckId, createdAt = now + idx)
        }
        dao.insertJustOneDeckBundle(newDeck, newCards)
        return newDeckId
    }

    suspend fun deleteJustOneDeck(deckId: String) {
        dao.deleteJustOneDeckById(deckId)
    }

    suspend fun addJustOneCard(deckId: String, words: List<String>) {
        val cleaned = words.map { it.trim() }
        if (cleaned.size < 5 || cleaned.take(5).any { it.isEmpty() }) return
        dao.insertJustOneCard(
            JustOneCardEntity(
                id = UUID.randomUUID().toString(),
                deckId = deckId,
                word1 = cleaned[0],
                word2 = cleaned[1],
                word3 = cleaned[2],
                word4 = cleaned[3],
                word5 = cleaned[4]
            )
        )
    }

    suspend fun addJustOneCards(cards: List<JustOneCardEntity>) {
        if (cards.isNotEmpty()) dao.insertJustOneCards(cards)
    }

    suspend fun updateJustOneCard(card: JustOneCardEntity) = dao.updateJustOneCard(card)

    suspend fun toggleJustOneCardFavorite(card: JustOneCardEntity) =
        dao.updateJustOneCard(card.copy(isFavorite = !card.isFavorite))

    suspend fun deleteJustOneCard(cardId: String) = dao.deleteJustOneCardById(cardId)

    // ---- Monikers Decks, Categories & Cards ----

    suspend fun createMonikersDeck(name: String, emoji: String): String {
        val deckId = UUID.randomUUID().toString()
        val now = System.currentTimeMillis()
        val deck = MonikersDeckEntity(deckId, name.trim().ifEmpty { "New Monikers Deck" }, emoji.ifBlank { "🎭" }, now)
        val defaultCat = MonikersCategoryEntity(UUID.randomUUID().toString(), deckId, "General", now)
        dao.insertMonikersDeckBundle(deck, listOf(defaultCat), emptyList())
        return deckId
    }

    suspend fun renameMonikersDeck(deck: MonikersDeckEntity, newName: String, newEmoji: String) {
        dao.updateMonikersDeck(
            deck.copy(
                name = newName.trim().ifEmpty { deck.name },
                emoji = newEmoji.ifBlank { deck.emoji }
            )
        )
    }

    suspend fun duplicateMonikersDeck(deckFull: MonikersDeckFull): String {
        val newDeckId = UUID.randomUUID().toString()
        val now = System.currentTimeMillis()
        val newDeck = MonikersDeckEntity(newDeckId, "${deckFull.deck.name} Copy", deckFull.deck.emoji, now)
        val catIdMap = mutableMapOf<String, String>()
        val newCats = deckFull.categories.mapIndexed { idx, cat ->
            val newCatId = UUID.randomUUID().toString()
            catIdMap[cat.id] = newCatId
            cat.copy(id = newCatId, deckId = newDeckId, createdAt = now + idx)
        }
        val fallbackCatId = newCats.firstOrNull()?.id ?: UUID.randomUUID().toString()
        val finalCats = if (newCats.isEmpty()) {
            listOf(MonikersCategoryEntity(fallbackCatId, newDeckId, "General", now))
        } else newCats

        val newCards = deckFull.cards.mapIndexed { idx, card ->
            card.copy(
                id = UUID.randomUUID().toString(),
                deckId = newDeckId,
                categoryId = catIdMap[card.categoryId] ?: fallbackCatId,
                createdAt = now + idx
            )
        }
        dao.insertMonikersDeckBundle(newDeck, finalCats, newCards)
        return newDeckId
    }

    suspend fun deleteMonikersDeck(deckId: String) {
        dao.deleteMonikersDeckById(deckId)
    }

    suspend fun createMonikersCategory(deckId: String, name: String): String {
        val cid = UUID.randomUUID().toString()
        dao.insertMonikersCategory(MonikersCategoryEntity(cid, deckId, name.trim().ifEmpty { "Category" }))
        return cid
    }

    suspend fun renameMonikersCategory(category: MonikersCategoryEntity, newName: String) {
        dao.updateMonikersCategory(category.copy(name = newName.trim().ifEmpty { category.name }))
    }

    suspend fun deleteMonikersCategory(categoryId: String) {
        dao.deleteMonikersCategoryWithCards(categoryId)
    }

    suspend fun addMonikersCard(deckId: String, categoryId: String, name: String, hint: String) {
        if (name.isBlank()) return
        dao.insertMonikersCard(
            MonikersCardEntity(
                id = UUID.randomUUID().toString(),
                deckId = deckId,
                categoryId = categoryId,
                name = name.trim(),
                hint = hint.trim()
            )
        )
    }

    suspend fun addMonikersCards(cards: List<MonikersCardEntity>) {
        if (cards.isNotEmpty()) dao.insertMonikersCards(cards)
    }

    suspend fun updateMonikersCard(card: MonikersCardEntity) = dao.updateMonikersCard(card)

    suspend fun toggleMonikersCardFavorite(card: MonikersCardEntity) =
        dao.updateMonikersCard(card.copy(isFavorite = !card.isFavorite))

    suspend fun deleteMonikersCard(cardId: String) = dao.deleteMonikersCardById(cardId)

    // ---- Extended Party Packs (Modes 5-9) ----

    suspend fun createPartyPackDeck(mode: PartyPackMode, name: String, emoji: String): String {
        val deckId = UUID.randomUUID().toString()
        val now = System.currentTimeMillis()
        val deck = PartyPackDeckEntity(
            id = deckId,
            mode = mode,
            name = name.trim().ifEmpty { "New ${mode.label} Deck" },
            emoji = emoji.ifBlank { mode.defaultEmoji },
            createdAt = now
        )
        val defaultCat = PartyPackCategoryEntity(UUID.randomUUID().toString(), deckId, "General", now)
        dao.insertPartyPackDeckBundle(deck, listOf(defaultCat), emptyList())
        return deckId
    }

    suspend fun renamePartyPackDeck(deck: PartyPackDeckEntity, newName: String, newEmoji: String) {
        dao.updatePartyPackDeck(
            deck.copy(
                name = newName.trim().ifEmpty { deck.name },
                emoji = newEmoji.ifBlank { deck.emoji }
            )
        )
    }

    suspend fun duplicatePartyPackDeck(packFull: PartyPackDeckFull): String {
        val newDeckId = UUID.randomUUID().toString()
        val now = System.currentTimeMillis()
        val newDeck = packFull.deck.copy(
            id = newDeckId,
            name = "${packFull.deck.name} Copy",
            createdAt = now
        )
        val catIdMap = mutableMapOf<String, String>()
        val newCats = packFull.categories.mapIndexed { idx, cat ->
            val newCatId = UUID.randomUUID().toString()
            catIdMap[cat.id] = newCatId
            cat.copy(id = newCatId, deckId = newDeckId, createdAt = now + idx)
        }
        val fallbackCatId = newCats.firstOrNull()?.id ?: UUID.randomUUID().toString()
        val finalCats = if (newCats.isEmpty()) {
            listOf(PartyPackCategoryEntity(fallbackCatId, newDeckId, "General", now))
        } else newCats

        val newItems = packFull.items.mapIndexed { idx, item ->
            item.copy(
                id = UUID.randomUUID().toString(),
                deckId = newDeckId,
                categoryId = catIdMap[item.categoryId] ?: fallbackCatId,
                createdAt = now + idx
            )
        }
        dao.insertPartyPackDeckBundle(newDeck, finalCats, newItems)
        return newDeckId
    }

    suspend fun deletePartyPackDeck(deckId: String) {
        dao.deletePartyPackDeckById(deckId)
    }

    suspend fun createPartyPackCategory(deckId: String, name: String): String {
        val cid = UUID.randomUUID().toString()
        dao.insertPartyPackCategory(PartyPackCategoryEntity(cid, deckId, name.trim().ifEmpty { "Category" }))
        return cid
    }

    suspend fun renamePartyPackCategory(category: PartyPackCategoryEntity, newName: String) {
        dao.updatePartyPackCategory(category.copy(name = newName.trim().ifEmpty { category.name }))
    }

    suspend fun deletePartyPackCategory(categoryId: String) {
        dao.deletePartyPackCategoryWithItems(categoryId)
    }

    suspend fun addPartyPackItem(
        deckId: String,
        categoryId: String,
        itemKind: String,
        primaryText: String,
        secondaryText: String
    ) {
        if (primaryText.isBlank()) return
        dao.insertPartyPackItem(
            PartyPackItemEntity(
                id = UUID.randomUUID().toString(),
                deckId = deckId,
                categoryId = categoryId,
                itemKind = itemKind.ifBlank { "DEFAULT" },
                primaryText = primaryText.trim(),
                secondaryText = secondaryText.trim()
            )
        )
    }

    suspend fun addPartyPackItems(items: List<PartyPackItemEntity>) {
        if (items.isNotEmpty()) dao.insertPartyPackItems(items)
    }

    suspend fun updatePartyPackItem(item: PartyPackItemEntity) = dao.updatePartyPackItem(item)

    suspend fun togglePartyPackItemFavorite(item: PartyPackItemEntity) =
        dao.updatePartyPackItem(item.copy(isFavorite = !item.isFavorite))

    suspend fun deletePartyPackItem(itemId: String) = dao.deletePartyPackItemById(itemId)

    // ---- Wavelength Spectrum Pairs ----

    suspend fun addSpectrumPair(left: String, right: String) {
        if (left.isBlank() || right.isBlank()) return
        dao.insertSpectrumPair(
            SpectrumPairEntity(
                id = UUID.randomUUID().toString(),
                leftExtreme = left.trim(),
                rightExtreme = right.trim(),
                isSelected = true
            )
        )
    }

    suspend fun addSpectrumPairs(pairs: List<SpectrumPairEntity>) {
        if (pairs.isNotEmpty()) dao.insertSpectrumPairs(pairs)
    }

    suspend fun updateSpectrumPair(pair: SpectrumPairEntity) = dao.updateSpectrumPair(pair)

    suspend fun toggleSpectrumSelected(pair: SpectrumPairEntity) =
        dao.updateSpectrumPair(pair.copy(isSelected = !pair.isSelected))

    suspend fun toggleSpectrumFavorite(pair: SpectrumPairEntity) =
        dao.updateSpectrumPair(pair.copy(isFavorite = !pair.isFavorite))

    suspend fun setAllSpectrumSelected(selected: Boolean) =
        dao.setAllSpectrumPairsSelected(selected)

    suspend fun deleteSpectrumPair(pairId: String) = dao.deleteSpectrumPairById(pairId)

    // ---- Import / Export / Settings ----

    suspend fun importDeckCode(rawCode: String): Result<DeckEntity> {
        return DeckCodec.decodeDeckCode(rawCode).mapCatching { (deck, cats, cards) ->
            dao.insertDeckBundle(deck, cats, cards)
            deck
        }
    }

    suspend fun importJustOneDeckCode(rawCode: String): Result<JustOneDeckEntity> {
        return DeckCodec.decodeJustOneDeckCode(rawCode).mapCatching { (deck, cards) ->
            dao.insertJustOneDeckBundle(deck, cards)
            deck
        }
    }

    suspend fun importMonikersDeckCode(rawCode: String): Result<MonikersDeckEntity> {
        return DeckCodec.decodeMonikersDeckCode(rawCode).mapCatching { (deck, cats, cards) ->
            dao.insertMonikersDeckBundle(deck, cats, cards)
            deck
        }
    }

    suspend fun importPartyPackCode(rawCode: String): Result<PartyPackDeckEntity> {
        return DeckCodec.decodePartyPackCode(rawCode).mapCatching { (deck, cats, items) ->
            dao.insertPartyPackDeckBundle(deck, cats, items)
            deck
        }
    }

    suspend fun exportFullBackupJson(): String {
        val g = playerGroups.first()
        val d = decksFull.first()
        val s = spectrumPairs.first()
        val jo = justOneDecksFull.first()
        val mo = monikersDecksFull.first()
        val pp = partyPackDecksFull.first()
        val set = settingsStore.settingsFlow.first()
        return DeckCodec.encodeFullBackup(
            groups = g,
            decks = d,
            spectrumPairs = s,
            hapticsEnabled = set.hapticsEnabled,
            justOneDecks = jo,
            monikersDecks = mo,
            partyPackDecks = pp,
            reducedMotionEnabled = set.reducedMotionEnabled,
            loserConsequencesEnabled = set.loserConsequencesEnabled,
            darkModeEnabled = set.darkModeEnabled,
            soundEnabled = set.soundEnabled,
            musicEnabled = set.musicEnabled
        )
    }

    suspend fun restoreFullBackupJson(json: String): Result<Int> {
        return DeckCodec.decodeFullBackup(json).mapCatching { restored ->
            val bundle = restored.bundle
            dao.replaceAllData(
                groups = bundle.groups,
                players = bundle.players,
                decks = bundle.decks,
                categories = bundle.categories,
                cards = bundle.cards,
                spectrumPairs = bundle.spectrumPairs,
                justOneDecks = bundle.justOneDecks,
                justOneCards = bundle.justOneCards,
                monikersDecks = bundle.monikersDecks,
                monikersCategories = bundle.monikersCategories,
                monikersCards = bundle.monikersCards,
                partyPackDecks = bundle.partyPackDecks,
                partyPackCategories = bundle.partyPackCategories,
                partyPackItems = bundle.partyPackItems
            )
            settingsStore.setHapticsEnabled(restored.hapticsEnabled)
            settingsStore.setReducedMotionEnabled(restored.reducedMotionEnabled)
            settingsStore.setLoserConsequencesEnabled(restored.loserConsequencesEnabled)
            settingsStore.setDarkModeEnabled(restored.darkModeEnabled)
            settingsStore.setSoundEnabled(restored.soundEnabled)
            settingsStore.setMusicEnabled(restored.musicEnabled)
            bundle.decks.size + bundle.justOneDecks.size + bundle.monikersDecks.size + bundle.partyPackDecks.size
        }
    }

    suspend fun resetStarterContent() {
        val seed = StarterDecks.createSeedBundle()
        dao.insertPlayerGroups(seed.groups)
        dao.insertPlayers(seed.players)
        dao.insertDecks(seed.decks)
        dao.insertCategories(seed.categories)
        dao.insertCards(seed.cards)
        dao.insertSpectrumPairs(seed.spectrumPairs)
        dao.insertJustOneDecks(seed.justOneDecks)
        dao.insertJustOneCards(seed.justOneCards)
        dao.insertMonikersDecks(seed.monikersDecks)
        dao.insertMonikersCategories(seed.monikersCategories)
        dao.insertMonikersCards(seed.monikersCards)
        dao.insertPartyPackDecks(seed.partyPackDecks)
        dao.insertPartyPackCategories(seed.partyPackCategories)
        dao.insertPartyPackItems(seed.partyPackItems)
    }

    suspend fun setHapticsEnabled(enabled: Boolean) = settingsStore.setHapticsEnabled(enabled)

    suspend fun setReducedMotionEnabled(enabled: Boolean) = settingsStore.setReducedMotionEnabled(enabled)

    suspend fun setLoserConsequencesEnabled(enabled: Boolean) = settingsStore.setLoserConsequencesEnabled(enabled)

    suspend fun setDarkModeEnabled(enabled: Boolean) = settingsStore.setDarkModeEnabled(enabled)

    suspend fun setSoundEnabled(enabled: Boolean) = settingsStore.setSoundEnabled(enabled)

    suspend fun setMusicEnabled(enabled: Boolean) = settingsStore.setMusicEnabled(enabled)

    companion object {
        @Volatile
        private var INSTANCE: PartyRepository? = null

        private val MIGRATION_1_2 = object : Migration(1, 2) {
            override fun migrate(db: SupportSQLiteDatabase) {
                db.execSQL(
                    """
                    CREATE TABLE IF NOT EXISTS `just_one_decks` (
                        `id` TEXT NOT NULL,
                        `name` TEXT NOT NULL,
                        `emoji` TEXT NOT NULL,
                        `createdAt` INTEGER NOT NULL,
                        PRIMARY KEY(`id`)
                    )
                    """.trimIndent()
                )
                db.execSQL(
                    """
                    CREATE TABLE IF NOT EXISTS `just_one_cards` (
                        `id` TEXT NOT NULL,
                        `deckId` TEXT NOT NULL,
                        `word1` TEXT NOT NULL,
                        `word2` TEXT NOT NULL,
                        `word3` TEXT NOT NULL,
                        `word4` TEXT NOT NULL,
                        `word5` TEXT NOT NULL,
                        `isFavorite` INTEGER NOT NULL,
                        `createdAt` INTEGER NOT NULL,
                        PRIMARY KEY(`id`),
                        FOREIGN KEY(`deckId`) REFERENCES `just_one_decks`(`id`) ON UPDATE NO ACTION ON DELETE CASCADE
                    )
                    """.trimIndent()
                )
                db.execSQL(
                    "CREATE INDEX IF NOT EXISTS `index_just_one_cards_deckId` ON `just_one_cards` (`deckId`)"
                )
            }
        }

        private val MIGRATION_2_3 = object : Migration(2, 3) {
            override fun migrate(db: SupportSQLiteDatabase) {
                db.execSQL(
                    """
                    CREATE TABLE IF NOT EXISTS `monikers_decks` (
                        `id` TEXT NOT NULL,
                        `name` TEXT NOT NULL,
                        `emoji` TEXT NOT NULL,
                        `createdAt` INTEGER NOT NULL,
                        PRIMARY KEY(`id`)
                    )
                    """.trimIndent()
                )
                db.execSQL(
                    """
                    CREATE TABLE IF NOT EXISTS `monikers_categories` (
                        `id` TEXT NOT NULL,
                        `deckId` TEXT NOT NULL,
                        `name` TEXT NOT NULL,
                        `createdAt` INTEGER NOT NULL,
                        PRIMARY KEY(`id`),
                        FOREIGN KEY(`deckId`) REFERENCES `monikers_decks`(`id`) ON UPDATE NO ACTION ON DELETE CASCADE
                    )
                    """.trimIndent()
                )
                db.execSQL(
                    "CREATE INDEX IF NOT EXISTS `index_monikers_categories_deckId` ON `monikers_categories` (`deckId`)"
                )
                db.execSQL(
                    """
                    CREATE TABLE IF NOT EXISTS `monikers_cards` (
                        `id` TEXT NOT NULL,
                        `deckId` TEXT NOT NULL,
                        `categoryId` TEXT NOT NULL,
                        `name` TEXT NOT NULL,
                        `hint` TEXT NOT NULL,
                        `isFavorite` INTEGER NOT NULL,
                        `createdAt` INTEGER NOT NULL,
                        PRIMARY KEY(`id`),
                        FOREIGN KEY(`deckId`) REFERENCES `monikers_decks`(`id`) ON UPDATE NO ACTION ON DELETE CASCADE
                    )
                    """.trimIndent()
                )
                db.execSQL(
                    "CREATE INDEX IF NOT EXISTS `index_monikers_cards_deckId` ON `monikers_cards` (`deckId`)"
                )
                db.execSQL(
                    "CREATE INDEX IF NOT EXISTS `index_monikers_cards_categoryId` ON `monikers_cards` (`categoryId`)"
                )
            }
        }

        private val MIGRATION_3_4 = object : Migration(3, 4) {
            override fun migrate(db: SupportSQLiteDatabase) {
                db.execSQL(
                    """
                    CREATE TABLE IF NOT EXISTS `party_pack_decks` (
                        `id` TEXT NOT NULL,
                        `mode` TEXT NOT NULL,
                        `name` TEXT NOT NULL,
                        `emoji` TEXT NOT NULL,
                        `createdAt` INTEGER NOT NULL,
                        PRIMARY KEY(`id`)
                    )
                    """.trimIndent()
                )
                db.execSQL(
                    """
                    CREATE TABLE IF NOT EXISTS `party_pack_categories` (
                        `id` TEXT NOT NULL,
                        `deckId` TEXT NOT NULL,
                        `name` TEXT NOT NULL,
                        `createdAt` INTEGER NOT NULL,
                        PRIMARY KEY(`id`),
                        FOREIGN KEY(`deckId`) REFERENCES `party_pack_decks`(`id`) ON UPDATE NO ACTION ON DELETE CASCADE
                    )
                    """.trimIndent()
                )
                db.execSQL(
                    "CREATE INDEX IF NOT EXISTS `index_party_pack_categories_deckId` ON `party_pack_categories` (`deckId`)"
                )
                db.execSQL(
                    """
                    CREATE TABLE IF NOT EXISTS `party_pack_items` (
                        `id` TEXT NOT NULL,
                        `deckId` TEXT NOT NULL,
                        `categoryId` TEXT NOT NULL,
                        `itemKind` TEXT NOT NULL,
                        `primaryText` TEXT NOT NULL,
                        `secondaryText` TEXT NOT NULL,
                        `isFavorite` INTEGER NOT NULL,
                        `createdAt` INTEGER NOT NULL,
                        PRIMARY KEY(`id`),
                        FOREIGN KEY(`deckId`) REFERENCES `party_pack_decks`(`id`) ON UPDATE NO ACTION ON DELETE CASCADE
                    )
                    """.trimIndent()
                )
                db.execSQL(
                    "CREATE INDEX IF NOT EXISTS `index_party_pack_items_deckId` ON `party_pack_items` (`deckId`)"
                )
                db.execSQL(
                    "CREATE INDEX IF NOT EXISTS `index_party_pack_items_categoryId` ON `party_pack_items` (`categoryId`)"
                )
            }
        }

        fun getInstance(context: Context): PartyRepository {
            return INSTANCE ?: synchronized(this) {
                INSTANCE ?: buildRepository(context.applicationContext).also { INSTANCE = it }
            }
        }

        private fun buildRepository(appContext: Context): PartyRepository {
            val db = Room.databaseBuilder(
                appContext,
                PartyGameDatabase::class.java,
                "deep_game_party.db"
            )
                .addMigrations(MIGRATION_1_2, MIGRATION_2_3, MIGRATION_3_4)
                .build()
            return PartyRepository(db.partyGameDao(), SettingsStore(appContext))
        }
    }
}
