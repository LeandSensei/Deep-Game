package com.example.data

import androidx.room.Dao
import androidx.room.Insert
import androidx.room.OnConflictStrategy
import androidx.room.Query
import androidx.room.RoomDatabase
import androidx.room.Transaction
import androidx.room.TypeConverter
import androidx.room.TypeConverters
import androidx.room.Update
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.combine

class Converters {
    @TypeConverter
    fun fromCardType(type: CardType): String = type.name

    @TypeConverter
    fun toCardType(value: String): CardType =
        runCatching { CardType.valueOf(value) }.getOrDefault(CardType.TRUTH)

    @TypeConverter
    fun fromPartyPackMode(mode: PartyPackMode): String = mode.name

    @TypeConverter
    fun toPartyPackMode(value: String): PartyPackMode =
        runCatching { PartyPackMode.valueOf(value) }.getOrDefault(PartyPackMode.TELESTRATIONS)
}

@Dao
interface PartyGameDao {
    // Player Groups & Players
    @Query("SELECT * FROM player_groups ORDER BY createdAt ASC")
    fun observePlayerGroups(): Flow<List<PlayerGroupEntity>>

    @Query("SELECT * FROM players ORDER BY createdAt ASC")
    fun observeAllPlayers(): Flow<List<PlayerEntity>>

    @Query("SELECT COUNT(*) FROM player_groups")
    suspend fun getPlayerGroupCount(): Int

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertPlayerGroup(group: PlayerGroupEntity)

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertPlayerGroups(groups: List<PlayerGroupEntity>)

    @Update
    suspend fun updatePlayerGroup(group: PlayerGroupEntity)

    @Query("DELETE FROM player_groups WHERE id = :groupId")
    suspend fun deletePlayerGroupById(groupId: String)

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertPlayer(player: PlayerEntity)

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertPlayers(players: List<PlayerEntity>)

    @Update
    suspend fun updatePlayer(player: PlayerEntity)

    @Query("DELETE FROM players WHERE id = :playerId")
    suspend fun deletePlayerById(playerId: String)

    // Decks, Categories & Cards (Truth or Dare)
    @Query("SELECT * FROM decks ORDER BY createdAt ASC")
    fun observeDecks(): Flow<List<DeckEntity>>

    @Query("SELECT * FROM categories ORDER BY createdAt ASC")
    fun observeAllCategories(): Flow<List<CategoryEntity>>

    @Query("SELECT * FROM cards ORDER BY createdAt ASC")
    fun observeAllCards(): Flow<List<CardEntity>>

    @Query("SELECT * FROM categories WHERE deckId = :deckId ORDER BY createdAt ASC")
    fun observeCategoriesForDeck(deckId: String): Flow<List<CategoryEntity>>

    @Query("SELECT * FROM cards WHERE deckId = :deckId ORDER BY isFavorite DESC, createdAt ASC")
    fun observeCardsForDeck(deckId: String): Flow<List<CardEntity>>

    @Query("SELECT COUNT(*) FROM decks")
    suspend fun getDeckCount(): Int

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertDeck(deck: DeckEntity)

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertDecks(decks: List<DeckEntity>)

    @Update
    suspend fun updateDeck(deck: DeckEntity)

    @Query("DELETE FROM decks WHERE id = :deckId")
    suspend fun deleteDeckById(deckId: String)

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertCategory(category: CategoryEntity)

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertCategories(categories: List<CategoryEntity>)

    @Update
    suspend fun updateCategory(category: CategoryEntity)

    @Query("DELETE FROM categories WHERE id = :categoryId")
    suspend fun deleteCategoryById(categoryId: String)

    @Query("DELETE FROM cards WHERE categoryId = :categoryId")
    suspend fun deleteCardsByCategoryId(categoryId: String)

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertCard(card: CardEntity)

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertCards(cards: List<CardEntity>)

    @Update
    suspend fun updateCard(card: CardEntity)

    @Query("DELETE FROM cards WHERE id = :cardId")
    suspend fun deleteCardById(cardId: String)

    // Wavelength Spectrum Pairs
    @Query("SELECT * FROM spectrum_pairs ORDER BY isFavorite DESC, createdAt ASC")
    fun observeSpectrumPairs(): Flow<List<SpectrumPairEntity>>

    @Query("SELECT COUNT(*) FROM spectrum_pairs")
    suspend fun getSpectrumPairCount(): Int

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertSpectrumPair(pair: SpectrumPairEntity)

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertSpectrumPairs(pairs: List<SpectrumPairEntity>)

    @Update
    suspend fun updateSpectrumPair(pair: SpectrumPairEntity)

    @Query("DELETE FROM spectrum_pairs WHERE id = :pairId")
    suspend fun deleteSpectrumPairById(pairId: String)

    @Query("UPDATE spectrum_pairs SET isSelected = :selected")
    suspend fun setAllSpectrumPairsSelected(selected: Boolean)

    // Just One Decks & 5-Word Cards
    @Query("SELECT * FROM just_one_decks ORDER BY createdAt ASC")
    fun observeJustOneDecks(): Flow<List<JustOneDeckEntity>>

    @Query("SELECT * FROM just_one_cards ORDER BY isFavorite DESC, createdAt ASC")
    fun observeAllJustOneCards(): Flow<List<JustOneCardEntity>>

    @Query("SELECT * FROM just_one_cards WHERE deckId = :deckId ORDER BY isFavorite DESC, createdAt ASC")
    fun observeJustOneCardsForDeck(deckId: String): Flow<List<JustOneCardEntity>>

    @Query("SELECT COUNT(*) FROM just_one_decks")
    suspend fun getJustOneDeckCount(): Int

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertJustOneDeck(deck: JustOneDeckEntity)

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertJustOneDecks(decks: List<JustOneDeckEntity>)

    @Update
    suspend fun updateJustOneDeck(deck: JustOneDeckEntity)

    @Query("DELETE FROM just_one_decks WHERE id = :deckId")
    suspend fun deleteJustOneDeckById(deckId: String)

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertJustOneCard(card: JustOneCardEntity)

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertJustOneCards(cards: List<JustOneCardEntity>)

    @Update
    suspend fun updateJustOneCard(card: JustOneCardEntity)

    @Query("DELETE FROM just_one_cards WHERE id = :cardId")
    suspend fun deleteJustOneCardById(cardId: String)

    // Monikers Decks, Categories & Cards
    @Query("SELECT * FROM monikers_decks ORDER BY createdAt ASC")
    fun observeMonikersDecks(): Flow<List<MonikersDeckEntity>>

    @Query("SELECT * FROM monikers_categories ORDER BY createdAt ASC")
    fun observeAllMonikersCategories(): Flow<List<MonikersCategoryEntity>>

    @Query("SELECT * FROM monikers_cards ORDER BY isFavorite DESC, createdAt ASC")
    fun observeAllMonikersCards(): Flow<List<MonikersCardEntity>>

    @Query("SELECT * FROM monikers_categories WHERE deckId = :deckId ORDER BY createdAt ASC")
    fun observeMonikersCategoriesForDeck(deckId: String): Flow<List<MonikersCategoryEntity>>

    @Query("SELECT * FROM monikers_cards WHERE deckId = :deckId ORDER BY isFavorite DESC, createdAt ASC")
    fun observeMonikersCardsForDeck(deckId: String): Flow<List<MonikersCardEntity>>

    @Query("SELECT COUNT(*) FROM monikers_decks")
    suspend fun getMonikersDeckCount(): Int

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertMonikersDeck(deck: MonikersDeckEntity)

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertMonikersDecks(decks: List<MonikersDeckEntity>)

    @Update
    suspend fun updateMonikersDeck(deck: MonikersDeckEntity)

    @Query("DELETE FROM monikers_decks WHERE id = :deckId")
    suspend fun deleteMonikersDeckById(deckId: String)

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertMonikersCategory(category: MonikersCategoryEntity)

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertMonikersCategories(categories: List<MonikersCategoryEntity>)

    @Update
    suspend fun updateMonikersCategory(category: MonikersCategoryEntity)

    @Query("DELETE FROM monikers_categories WHERE id = :categoryId")
    suspend fun deleteMonikersCategoryById(categoryId: String)

    @Query("DELETE FROM monikers_cards WHERE categoryId = :categoryId")
    suspend fun deleteMonikersCardsByCategoryId(categoryId: String)

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertMonikersCard(card: MonikersCardEntity)

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertMonikersCards(cards: List<MonikersCardEntity>)

    @Update
    suspend fun updateMonikersCard(card: MonikersCardEntity)

    @Query("DELETE FROM monikers_cards WHERE id = :cardId")
    suspend fun deleteMonikersCardById(cardId: String)

    // Extended Party Packs (Modes 5-9)
    @Query("SELECT * FROM party_pack_decks ORDER BY createdAt ASC")
    fun observePartyPackDecks(): Flow<List<PartyPackDeckEntity>>

    @Query("SELECT * FROM party_pack_categories ORDER BY createdAt ASC")
    fun observeAllPartyPackCategories(): Flow<List<PartyPackCategoryEntity>>

    @Query("SELECT * FROM party_pack_items ORDER BY isFavorite DESC, createdAt ASC")
    fun observeAllPartyPackItems(): Flow<List<PartyPackItemEntity>>

    @Query("SELECT * FROM party_pack_categories WHERE deckId = :deckId ORDER BY createdAt ASC")
    fun observePartyPackCategoriesForDeck(deckId: String): Flow<List<PartyPackCategoryEntity>>

    @Query("SELECT * FROM party_pack_items WHERE deckId = :deckId ORDER BY isFavorite DESC, createdAt ASC")
    fun observePartyPackItemsForDeck(deckId: String): Flow<List<PartyPackItemEntity>>

    @Query("SELECT COUNT(*) FROM party_pack_decks")
    suspend fun getPartyPackDeckCount(): Int

    @Query("SELECT COUNT(*) FROM party_pack_decks WHERE mode = :mode")
    suspend fun getPartyPackDeckCountByMode(mode: PartyPackMode): Int

    @Query("SELECT id FROM party_pack_decks")
    suspend fun getPartyPackDeckIds(): List<String>

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertPartyPackDeck(deck: PartyPackDeckEntity)

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertPartyPackDecks(decks: List<PartyPackDeckEntity>)

    @Update
    suspend fun updatePartyPackDeck(deck: PartyPackDeckEntity)

    @Query("DELETE FROM party_pack_decks WHERE id = :deckId")
    suspend fun deletePartyPackDeckById(deckId: String)

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertPartyPackCategory(category: PartyPackCategoryEntity)

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertPartyPackCategories(categories: List<PartyPackCategoryEntity>)

    @Update
    suspend fun updatePartyPackCategory(category: PartyPackCategoryEntity)

    @Query("DELETE FROM party_pack_categories WHERE id = :categoryId")
    suspend fun deletePartyPackCategoryById(categoryId: String)

    @Query("DELETE FROM party_pack_items WHERE categoryId = :categoryId")
    suspend fun deletePartyPackItemsByCategoryId(categoryId: String)

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertPartyPackItem(item: PartyPackItemEntity)

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertPartyPackItems(items: List<PartyPackItemEntity>)

    @Update
    suspend fun updatePartyPackItem(item: PartyPackItemEntity)

    @Query("DELETE FROM party_pack_items WHERE id = :itemId")
    suspend fun deletePartyPackItemById(itemId: String)

    // Clear / Restore Transactions
    @Query("DELETE FROM player_groups")
    suspend fun deleteAllPlayerGroups()

    @Query("DELETE FROM decks")
    suspend fun deleteAllDecks()

    @Query("DELETE FROM spectrum_pairs")
    suspend fun deleteAllSpectrumPairs()

    @Query("DELETE FROM just_one_decks")
    suspend fun deleteAllJustOneDecks()

    @Query("DELETE FROM monikers_decks")
    suspend fun deleteAllMonikersDecks()

    @Query("DELETE FROM party_pack_decks")
    suspend fun deleteAllPartyPackDecks()

    @Transaction
    suspend fun insertDeckBundle(
        deck: DeckEntity,
        categories: List<CategoryEntity>,
        cards: List<CardEntity>
    ) {
        insertDeck(deck)
        insertCategories(categories)
        insertCards(cards)
    }

    @Transaction
    suspend fun insertJustOneDeckBundle(
        deck: JustOneDeckEntity,
        cards: List<JustOneCardEntity>
    ) {
        insertJustOneDeck(deck)
        insertJustOneCards(cards)
    }

    @Transaction
    suspend fun insertMonikersDeckBundle(
        deck: MonikersDeckEntity,
        categories: List<MonikersCategoryEntity>,
        cards: List<MonikersCardEntity>
    ) {
        insertMonikersDeck(deck)
        insertMonikersCategories(categories)
        insertMonikersCards(cards)
    }

    @Transaction
    suspend fun insertPartyPackDeckBundle(
        deck: PartyPackDeckEntity,
        categories: List<PartyPackCategoryEntity>,
        items: List<PartyPackItemEntity>
    ) {
        insertPartyPackDeck(deck)
        insertPartyPackCategories(categories)
        insertPartyPackItems(items)
    }

    @Transaction
    suspend fun deleteCategoryWithCards(categoryId: String) {
        deleteCardsByCategoryId(categoryId)
        deleteCategoryById(categoryId)
    }

    @Transaction
    suspend fun deleteMonikersCategoryWithCards(categoryId: String) {
        deleteMonikersCardsByCategoryId(categoryId)
        deleteMonikersCategoryById(categoryId)
    }

    @Transaction
    suspend fun deletePartyPackCategoryWithItems(categoryId: String) {
        deletePartyPackItemsByCategoryId(categoryId)
        deletePartyPackCategoryById(categoryId)
    }

    @Transaction
    suspend fun replaceAllData(
        groups: List<PlayerGroupEntity>,
        players: List<PlayerEntity>,
        decks: List<DeckEntity>,
        categories: List<CategoryEntity>,
        cards: List<CardEntity>,
        spectrumPairs: List<SpectrumPairEntity>,
        justOneDecks: List<JustOneDeckEntity> = emptyList(),
        justOneCards: List<JustOneCardEntity> = emptyList(),
        monikersDecks: List<MonikersDeckEntity> = emptyList(),
        monikersCategories: List<MonikersCategoryEntity> = emptyList(),
        monikersCards: List<MonikersCardEntity> = emptyList(),
        partyPackDecks: List<PartyPackDeckEntity> = emptyList(),
        partyPackCategories: List<PartyPackCategoryEntity> = emptyList(),
        partyPackItems: List<PartyPackItemEntity> = emptyList()
    ) {
        deleteAllPlayerGroups()
        deleteAllDecks()
        deleteAllSpectrumPairs()
        deleteAllJustOneDecks()
        deleteAllMonikersDecks()
        deleteAllPartyPackDecks()
        insertPlayerGroups(groups)
        insertPlayers(players)
        insertDecks(decks)
        insertCategories(categories)
        insertCards(cards)
        insertSpectrumPairs(spectrumPairs)
        if (justOneDecks.isNotEmpty()) insertJustOneDecks(justOneDecks)
        if (justOneCards.isNotEmpty()) insertJustOneCards(justOneCards)
        if (monikersDecks.isNotEmpty()) insertMonikersDecks(monikersDecks)
        if (monikersCategories.isNotEmpty()) insertMonikersCategories(monikersCategories)
        if (monikersCards.isNotEmpty()) insertMonikersCards(monikersCards)
        if (partyPackDecks.isNotEmpty()) insertPartyPackDecks(partyPackDecks)
        if (partyPackCategories.isNotEmpty()) insertPartyPackCategories(partyPackCategories)
        if (partyPackItems.isNotEmpty()) insertPartyPackItems(partyPackItems)
    }
}

@androidx.room.Database(
    entities = [
        PlayerGroupEntity::class,
        PlayerEntity::class,
        DeckEntity::class,
        CategoryEntity::class,
        CardEntity::class,
        SpectrumPairEntity::class,
        JustOneDeckEntity::class,
        JustOneCardEntity::class,
        MonikersDeckEntity::class,
        MonikersCategoryEntity::class,
        MonikersCardEntity::class,
        PartyPackDeckEntity::class,
        PartyPackCategoryEntity::class,
        PartyPackItemEntity::class
    ],
    version = 4,
    exportSchema = false
)
@TypeConverters(Converters::class)
abstract class PartyGameDatabase : RoomDatabase() {
    abstract fun partyGameDao(): PartyGameDao
}

fun observePlayerGroupsWithPlayers(dao: PartyGameDao): Flow<List<PlayerGroupWithPlayers>> {
    return combine(dao.observePlayerGroups(), dao.observeAllPlayers()) { groups, players ->
        val byGroup = players.groupBy { it.groupId }
        groups.map { g -> PlayerGroupWithPlayers(g, byGroup[g.id].orEmpty()) }
    }
}

fun observeDecksFull(dao: PartyGameDao): Flow<List<DeckFull>> {
    return combine(
        dao.observeDecks(),
        dao.observeAllCategories(),
        dao.observeAllCards()
    ) { decks, categories, cards ->
        val catsByDeck = categories.groupBy { it.deckId }
        val cardsByDeck = cards.groupBy { it.deckId }
        decks.map { deck ->
            DeckFull(
                deck = deck,
                categories = catsByDeck[deck.id].orEmpty(),
                cards = cardsByDeck[deck.id].orEmpty()
            )
        }
    }
}

fun observeJustOneDecksFull(dao: PartyGameDao): Flow<List<JustOneDeckFull>> {
    return combine(
        dao.observeJustOneDecks(),
        dao.observeAllJustOneCards()
    ) { decks, cards ->
        val cardsByDeck = cards.groupBy { it.deckId }
        decks.map { deck ->
            JustOneDeckFull(
                deck = deck,
                cards = cardsByDeck[deck.id].orEmpty()
            )
        }
    }
}

fun observeMonikersDecksFull(dao: PartyGameDao): Flow<List<MonikersDeckFull>> {
    return combine(
        dao.observeMonikersDecks(),
        dao.observeAllMonikersCategories(),
        dao.observeAllMonikersCards()
    ) { decks, categories, cards ->
        val catsByDeck = categories.groupBy { it.deckId }
        val cardsByDeck = cards.groupBy { it.deckId }
        decks.map { deck ->
            MonikersDeckFull(
                deck = deck,
                categories = catsByDeck[deck.id].orEmpty(),
                cards = cardsByDeck[deck.id].orEmpty()
            )
        }
    }
}

fun observePartyPackDecksFull(dao: PartyGameDao): Flow<List<PartyPackDeckFull>> {
    return combine(
        dao.observePartyPackDecks(),
        dao.observeAllPartyPackCategories(),
        dao.observeAllPartyPackItems()
    ) { decks, categories, items ->
        val catsByDeck = categories.groupBy { it.deckId }
        val itemsByDeck = items.groupBy { it.deckId }
        decks.map { deck ->
            PartyPackDeckFull(
                deck = deck,
                categories = catsByDeck[deck.id].orEmpty(),
                items = itemsByDeck[deck.id].orEmpty()
            )
        }
    }
}
