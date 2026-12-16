package com.example.data

import androidx.room.Entity
import androidx.room.ForeignKey
import androidx.room.Ignore
import androidx.room.Index
import androidx.room.PrimaryKey
import com.squareup.moshi.JsonClass

enum class CardType(val label: String) {
    TRUTH("Truth"),
    DARE("Dare")
}

@Entity(tableName = "player_groups")
data class PlayerGroupEntity(
    @PrimaryKey val id: String,
    val name: String,
    val createdAt: Long = System.currentTimeMillis()
)

@Entity(
    tableName = "players",
    foreignKeys = [
        ForeignKey(
            entity = PlayerGroupEntity::class,
            parentColumns = ["id"],
            childColumns = ["groupId"],
            onDelete = ForeignKey.CASCADE
        )
    ],
    indices = [Index("groupId")]
)
data class PlayerEntity(
    @PrimaryKey val id: String,
    val groupId: String,
    val name: String,
    val photoDataUrl: String = "",
    val createdAt: Long = System.currentTimeMillis()
)

data class PlayerGroupWithPlayers(
    val group: PlayerGroupEntity,
    val players: List<PlayerEntity>
)

@Entity(tableName = "decks")
data class DeckEntity(
    @PrimaryKey val id: String,
    val name: String,
    val emoji: String,
    val createdAt: Long = System.currentTimeMillis()
)

@Entity(
    tableName = "categories",
    foreignKeys = [
        ForeignKey(
            entity = DeckEntity::class,
            parentColumns = ["id"],
            childColumns = ["deckId"],
            onDelete = ForeignKey.CASCADE
        )
    ],
    indices = [Index("deckId")]
)
data class CategoryEntity(
    @PrimaryKey val id: String,
    val deckId: String,
    val name: String,
    val createdAt: Long = System.currentTimeMillis()
)

@Entity(
    tableName = "cards",
    foreignKeys = [
        ForeignKey(
            entity = DeckEntity::class,
            parentColumns = ["id"],
            childColumns = ["deckId"],
            onDelete = ForeignKey.CASCADE
        )
    ],
    indices = [Index("deckId"), Index("categoryId")]
)
data class CardEntity(
    @PrimaryKey val id: String,
    val deckId: String,
    val categoryId: String,
    val type: CardType,
    val text: String,
    val secondaryText: String = "",
    val isFavorite: Boolean = false,
    val createdAt: Long = System.currentTimeMillis()
)

@Entity(tableName = "spectrum_pairs")
data class SpectrumPairEntity(
    @PrimaryKey val id: String,
    val leftExtreme: String,
    val rightExtreme: String,
    val isFavorite: Boolean = false,
    val isSelected: Boolean = true,
    val createdAt: Long = System.currentTimeMillis()
)

data class DeckFull(
    val deck: DeckEntity,
    val categories: List<CategoryEntity>,
    val cards: List<CardEntity>
) {
    val truthCount: Int get() = cards.count { it.type == CardType.TRUTH }
    val dareCount: Int get() = cards.count { it.type == CardType.DARE }
    val totalCount: Int get() = cards.size
}

@Entity(tableName = "just_one_decks")
data class JustOneDeckEntity(
    @PrimaryKey val id: String,
    val name: String,
    val emoji: String,
    val createdAt: Long = System.currentTimeMillis()
)

@Entity(
    tableName = "just_one_cards",
    foreignKeys = [
        ForeignKey(
            entity = JustOneDeckEntity::class,
            parentColumns = ["id"],
            childColumns = ["deckId"],
            onDelete = ForeignKey.CASCADE
        )
    ],
    indices = [Index("deckId")]
)
data class JustOneCardEntity(
    @PrimaryKey val id: String,
    val deckId: String,
    val word1: String,
    val word2: String,
    val word3: String,
    val word4: String,
    val word5: String,
    val isFavorite: Boolean = false,
    val createdAt: Long = System.currentTimeMillis()
) {
    @get:Ignore
    val words: List<String>
        get() = listOf(word1, word2, word3, word4, word5)

    fun wordAt(oneBasedNumber: Int): String = when (oneBasedNumber) {
        1 -> word1
        2 -> word2
        3 -> word3
        4 -> word4
        5 -> word5
        else -> word1
    }
}

data class JustOneDeckFull(
    val deck: JustOneDeckEntity,
    val cards: List<JustOneCardEntity>
) {
    val totalCount: Int get() = cards.size
}

// Monikers Entities (Custom Decks, Categories & Name/Hint Cards)
@Entity(tableName = "monikers_decks")
data class MonikersDeckEntity(
    @PrimaryKey val id: String,
    val name: String,
    val emoji: String,
    val createdAt: Long = System.currentTimeMillis()
)

@Entity(
    tableName = "monikers_categories",
    foreignKeys = [
        ForeignKey(
            entity = MonikersDeckEntity::class,
            parentColumns = ["id"],
            childColumns = ["deckId"],
            onDelete = ForeignKey.CASCADE
        )
    ],
    indices = [Index("deckId")]
)
data class MonikersCategoryEntity(
    @PrimaryKey val id: String,
    val deckId: String,
    val name: String,
    val createdAt: Long = System.currentTimeMillis()
)

@Entity(
    tableName = "monikers_cards",
    foreignKeys = [
        ForeignKey(
            entity = MonikersDeckEntity::class,
            parentColumns = ["id"],
            childColumns = ["deckId"],
            onDelete = ForeignKey.CASCADE
        )
    ],
    indices = [Index("deckId"), Index("categoryId")]
)
data class MonikersCardEntity(
    @PrimaryKey val id: String,
    val deckId: String,
    val categoryId: String,
    val name: String,
    val hint: String = "",
    val isFavorite: Boolean = false,
    val createdAt: Long = System.currentTimeMillis()
)

data class MonikersDeckFull(
    val deck: MonikersDeckEntity,
    val categories: List<MonikersCategoryEntity>,
    val cards: List<MonikersCardEntity>
) {
    val totalCount: Int get() = cards.size
}

// Unified Custom Packs for Modes 5-17
enum class PartyPackMode(val label: String, val defaultEmoji: String) {
    TELESTRATIONS("Telestrations", "🎨"),
    DECRYPTO("Decrypto", "🔐"),
    SECRET_COUNCIL("Secret Council", "🏛️"),
    MYSTERY_HEIST("Mystery Heist", "🔍"),
    SO_CLOVER("So Clover!", "🍀"),
    DEEP_TALKS("Deep Talks", "🏮"),
    HUGOT("Hugot", "🎤"),
    PARANOIA("Paranoia", "🪙"),
    CHARADES("Charades", "🎬"),
    COMEDY_GOD("Comedy God", "👑"),
    MOST_LIKELY_TO("Most Likely To", "👉"),
    CODENAMES("Codenames", "🕵️"),
    INSIDER("Insider", "🎭")
}

@Entity(tableName = "party_pack_decks")
data class PartyPackDeckEntity(
    @PrimaryKey val id: String,
    val mode: PartyPackMode,
    val name: String,
    val emoji: String,
    val createdAt: Long = System.currentTimeMillis()
)

@Entity(
    tableName = "party_pack_categories",
    foreignKeys = [
        ForeignKey(
            entity = PartyPackDeckEntity::class,
            parentColumns = ["id"],
            childColumns = ["deckId"],
            onDelete = ForeignKey.CASCADE
        )
    ],
    indices = [Index("deckId")]
)
data class PartyPackCategoryEntity(
    @PrimaryKey val id: String,
    val deckId: String,
    val name: String,
    val createdAt: Long = System.currentTimeMillis()
)

@Entity(
    tableName = "party_pack_items",
    foreignKeys = [
        ForeignKey(
            entity = PartyPackDeckEntity::class,
            parentColumns = ["id"],
            childColumns = ["deckId"],
            onDelete = ForeignKey.CASCADE
        )
    ],
    indices = [Index("deckId"), Index("categoryId")]
)
data class PartyPackItemEntity(
    @PrimaryKey val id: String,
    val deckId: String,
    val categoryId: String,
    val itemKind: String = "DEFAULT",
    val primaryText: String,
    val secondaryText: String = "",
    val isFavorite: Boolean = false,
    val createdAt: Long = System.currentTimeMillis()
)

data class PartyPackDeckFull(
    val deck: PartyPackDeckEntity,
    val categories: List<PartyPackCategoryEntity>,
    val items: List<PartyPackItemEntity>
) {
    val totalCount: Int get() = items.size
}

// Moshi JSON Models for Share Codes & Full Backup
@JsonClass(generateAdapter = true)
data class ExportCardJson(
    val type: String,
    val categoryName: String = "General",
    val text: String,
    val secondaryText: String = "",
    val isFavorite: Boolean = false
)

@JsonClass(generateAdapter = true)
data class ExportDeckJson(
    val name: String,
    val emoji: String,
    val categories: List<String> = emptyList(),
    val cards: List<ExportCardJson>
)

@JsonClass(generateAdapter = true)
data class ExportJustOneCardJson(
    val word1: String,
    val word2: String,
    val word3: String,
    val word4: String,
    val word5: String,
    val isFavorite: Boolean = false
)

@JsonClass(generateAdapter = true)
data class ExportJustOneDeckJson(
    val name: String,
    val emoji: String,
    val cards: List<ExportJustOneCardJson> = emptyList()
)

@JsonClass(generateAdapter = true)
data class ExportMonikersCardJson(
    val categoryName: String = "General",
    val name: String,
    val hint: String = "",
    val isFavorite: Boolean = false
)

@JsonClass(generateAdapter = true)
data class ExportMonikersDeckJson(
    val name: String,
    val emoji: String,
    val categories: List<String> = emptyList(),
    val cards: List<ExportMonikersCardJson> = emptyList()
)

@JsonClass(generateAdapter = true)
data class ExportPlayerJson(
    val name: String,
    val photoDataUrl: String = ""
)

@JsonClass(generateAdapter = true)
data class ExportPlayerGroupJson(
    val name: String,
    val players: List<ExportPlayerJson>
)

@JsonClass(generateAdapter = true)
data class ExportSpectrumJson(
    val leftExtreme: String,
    val rightExtreme: String,
    val isFavorite: Boolean = false,
    val isSelected: Boolean = true
)

@JsonClass(generateAdapter = true)
data class ExportPartyPackItemJson(
    val categoryName: String = "General",
    val itemKind: String = "DEFAULT",
    val primaryText: String,
    val secondaryText: String = "",
    val isFavorite: Boolean = false
)

@JsonClass(generateAdapter = true)
data class ExportPartyPackDeckJson(
    val mode: String,
    val name: String,
    val emoji: String,
    val categories: List<String> = emptyList(),
    val items: List<ExportPartyPackItemJson> = emptyList()
)

@JsonClass(generateAdapter = true)
data class FullBackupJson(
    val version: Int = 5,
    val hapticsEnabled: Boolean = true,
    val reducedMotionEnabled: Boolean = false,
    val loserConsequencesEnabled: Boolean = false,
    val darkModeEnabled: Boolean = true,
    val soundEnabled: Boolean = true,
    val musicEnabled: Boolean = true,
    val playerGroups: List<ExportPlayerGroupJson> = emptyList(),
    val decks: List<ExportDeckJson> = emptyList(),
    val spectrumPairs: List<ExportSpectrumJson> = emptyList(),
    val justOneDecks: List<ExportJustOneDeckJson> = emptyList(),
    val monikersDecks: List<ExportMonikersDeckJson> = emptyList(),
    val partyPackDecks: List<ExportPartyPackDeckJson> = emptyList()
)
