package com.example.data

import com.squareup.moshi.Moshi
import com.squareup.moshi.kotlin.reflect.KotlinJsonAdapterFactory
import java.io.ByteArrayInputStream
import java.io.ByteArrayOutputStream
import java.util.UUID
import java.util.zip.GZIPInputStream
import java.util.zip.GZIPOutputStream
import kotlin.io.encoding.Base64
import kotlin.io.encoding.ExperimentalEncodingApi

data class RestoredBackup(
    val bundle: SeedBundle,
    val hapticsEnabled: Boolean,
    val reducedMotionEnabled: Boolean,
    val loserConsequencesEnabled: Boolean,
    val darkModeEnabled: Boolean,
    val soundEnabled: Boolean,
    val musicEnabled: Boolean
)

object DeckCodec {
    const val DECK_CODE_PREFIX = "BETWEENUS1:"
    const val JUST_ONE_CODE_PREFIX = "JUSTONE1:"
    const val MONIKERS_CODE_PREFIX = "MONIKERS1:"
    const val DEEP_PACK_CODE_PREFIX = "DEEPPACK1:"

    private val moshi: Moshi = Moshi.Builder()
        .addLast(KotlinJsonAdapterFactory())
        .build()

    private val deckAdapter = moshi.adapter(ExportDeckJson::class.java)
    private val justOneDeckAdapter = moshi.adapter(ExportJustOneDeckJson::class.java)
    private val monikersDeckAdapter = moshi.adapter(ExportMonikersDeckJson::class.java)
    private val partyPackDeckAdapter = moshi.adapter(ExportPartyPackDeckJson::class.java)
    private val backupAdapter = moshi.adapter(FullBackupJson::class.java).indent("  ")

    fun encodeDeckCode(deckFull: DeckFull): String {
        val catNamesById = deckFull.categories.associate { it.id to it.name }
        val payload = ExportDeckJson(
            name = deckFull.deck.name,
            emoji = deckFull.deck.emoji,
            categories = deckFull.categories.map { it.name },
            cards = deckFull.cards.map { card ->
                ExportCardJson(
                    type = card.type.name,
                    categoryName = catNamesById[card.categoryId] ?: "General",
                    text = card.text,
                    secondaryText = card.secondaryText,
                    isFavorite = card.isFavorite
                )
            }
        )
        return "$DECK_CODE_PREFIX${compressAndEncode(deckAdapter.toJson(payload))}"
    }

    fun decodeDeckCode(rawCode: String): Result<Triple<DeckEntity, List<CategoryEntity>, List<CardEntity>>> = runCatching {
        val trimmed = rawCode.trim()
        require(trimmed.startsWith(DECK_CODE_PREFIX)) {
            "Code must start with $DECK_CODE_PREFIX"
        }
        val json = decodeAndDecompress(trimmed.removePrefix(DECK_CODE_PREFIX).trim())
        val parsed = deckAdapter.fromJson(json) ?: error("Invalid deck payload")
        require(parsed.name.isNotBlank()) { "Deck name is empty" }

        val deckId = UUID.randomUUID().toString()
        val now = System.currentTimeMillis()
        val deck = DeckEntity(
            id = deckId,
            name = parsed.name.trim(),
            emoji = parsed.emoji.ifBlank { "🃏" },
            createdAt = now
        )

        val categoryNameToId = linkedMapOf<String, String>()
        val categories = mutableListOf<CategoryEntity>()

        fun ensureCategory(rawName: String): String {
            val cleanName = rawName.trim().ifEmpty { "General" }
            return categoryNameToId.getOrPut(cleanName) {
                val cid = UUID.randomUUID().toString()
                categories.add(CategoryEntity(cid, deckId, cleanName, now + categories.size))
                cid
            }
        }

        parsed.categories.forEach { ensureCategory(it) }

        val cards = parsed.cards.mapIndexedNotNull { index, item ->
            val prompt = item.text.trim()
            if (prompt.isEmpty()) return@mapIndexedNotNull null
            val type = runCatching { CardType.valueOf(item.type.uppercase()) }.getOrDefault(CardType.TRUTH)
            val catId = ensureCategory(item.categoryName)
            CardEntity(
                id = UUID.randomUUID().toString(),
                deckId = deckId,
                categoryId = catId,
                type = type,
                text = prompt,
                secondaryText = item.secondaryText.trim(),
                isFavorite = item.isFavorite,
                createdAt = now + index
            )
        }
        if (categories.isEmpty()) {
            ensureCategory("General")
        }
        Triple(deck, categories, cards)
    }

    fun encodeJustOneDeckCode(deckFull: JustOneDeckFull): String {
        val payload = ExportJustOneDeckJson(
            name = deckFull.deck.name,
            emoji = deckFull.deck.emoji,
            cards = deckFull.cards.map { c ->
                ExportJustOneCardJson(
                    word1 = c.word1,
                    word2 = c.word2,
                    word3 = c.word3,
                    word4 = c.word4,
                    word5 = c.word5,
                    isFavorite = c.isFavorite
                )
            }
        )
        return "$JUST_ONE_CODE_PREFIX${compressAndEncode(justOneDeckAdapter.toJson(payload))}"
    }

    fun decodeJustOneDeckCode(rawCode: String): Result<Pair<JustOneDeckEntity, List<JustOneCardEntity>>> = runCatching {
        val trimmed = rawCode.trim()
        require(trimmed.startsWith(JUST_ONE_CODE_PREFIX)) {
            "Code must start with $JUST_ONE_CODE_PREFIX"
        }
        val json = decodeAndDecompress(trimmed.removePrefix(JUST_ONE_CODE_PREFIX).trim())
        val parsed = justOneDeckAdapter.fromJson(json) ?: error("Invalid Just One deck payload")
        require(parsed.name.isNotBlank()) { "Deck name is empty" }

        val deckId = UUID.randomUUID().toString()
        val now = System.currentTimeMillis()
        val deck = JustOneDeckEntity(
            id = deckId,
            name = parsed.name.trim(),
            emoji = parsed.emoji.ifBlank { "💡" },
            createdAt = now
        )
        val cards = parsed.cards.mapIndexedNotNull { idx, c ->
            val words = listOf(c.word1, c.word2, c.word3, c.word4, c.word5).map { it.trim() }
            if (words.any { it.isEmpty() }) null
            else JustOneCardEntity(
                id = UUID.randomUUID().toString(),
                deckId = deckId,
                word1 = words[0],
                word2 = words[1],
                word3 = words[2],
                word4 = words[3],
                word5 = words[4],
                isFavorite = c.isFavorite,
                createdAt = now + idx
            )
        }
        deck to cards
    }

    fun encodeMonikersDeckCode(deckFull: MonikersDeckFull): String {
        val catNamesById = deckFull.categories.associate { it.id to it.name }
        val payload = ExportMonikersDeckJson(
            name = deckFull.deck.name,
            emoji = deckFull.deck.emoji,
            categories = deckFull.categories.map { it.name },
            cards = deckFull.cards.map { c ->
                ExportMonikersCardJson(
                    categoryName = catNamesById[c.categoryId] ?: "General",
                    name = c.name,
                    hint = c.hint,
                    isFavorite = c.isFavorite
                )
            }
        )
        return "$MONIKERS_CODE_PREFIX${compressAndEncode(monikersDeckAdapter.toJson(payload))}"
    }

    fun decodeMonikersDeckCode(rawCode: String): Result<Triple<MonikersDeckEntity, List<MonikersCategoryEntity>, List<MonikersCardEntity>>> = runCatching {
        val trimmed = rawCode.trim()
        require(trimmed.startsWith(MONIKERS_CODE_PREFIX)) {
            "Code must start with $MONIKERS_CODE_PREFIX"
        }
        val json = decodeAndDecompress(trimmed.removePrefix(MONIKERS_CODE_PREFIX).trim())
        val parsed = monikersDeckAdapter.fromJson(json) ?: error("Invalid Monikers deck payload")
        require(parsed.name.isNotBlank()) { "Deck name is empty" }

        val deckId = UUID.randomUUID().toString()
        val now = System.currentTimeMillis()
        val deck = MonikersDeckEntity(
            id = deckId,
            name = parsed.name.trim(),
            emoji = parsed.emoji.ifBlank { "🎭" },
            createdAt = now
        )
        val catMap = linkedMapOf<String, String>()
        val categories = mutableListOf<MonikersCategoryEntity>()

        fun ensureCategory(rawName: String): String {
            val cleanName = rawName.trim().ifEmpty { "General" }
            return catMap.getOrPut(cleanName) {
                val cid = UUID.randomUUID().toString()
                categories.add(MonikersCategoryEntity(cid, deckId, cleanName, now + categories.size))
                cid
            }
        }

        parsed.categories.forEach { ensureCategory(it) }

        val cards = parsed.cards.mapIndexedNotNull { index, item ->
            val cleanName = item.name.trim()
            if (cleanName.isEmpty()) null
            else MonikersCardEntity(
                id = UUID.randomUUID().toString(),
                deckId = deckId,
                categoryId = ensureCategory(item.categoryName),
                name = cleanName,
                hint = item.hint.trim(),
                isFavorite = item.isFavorite,
                createdAt = now + index
            )
        }
        if (categories.isEmpty()) ensureCategory("General")
        Triple(deck, categories, cards)
    }

    fun encodePartyPackCode(packFull: PartyPackDeckFull): String {
        val catNamesById = packFull.categories.associate { it.id to it.name }
        val payload = ExportPartyPackDeckJson(
            mode = packFull.deck.mode.name,
            name = packFull.deck.name,
            emoji = packFull.deck.emoji,
            categories = packFull.categories.map { it.name },
            items = packFull.items.map { item ->
                ExportPartyPackItemJson(
                    categoryName = catNamesById[item.categoryId] ?: "General",
                    itemKind = item.itemKind,
                    primaryText = item.primaryText,
                    secondaryText = item.secondaryText,
                    isFavorite = item.isFavorite
                )
            }
        )
        return "$DEEP_PACK_CODE_PREFIX${compressAndEncode(partyPackDeckAdapter.toJson(payload))}"
    }

    fun decodePartyPackCode(rawCode: String): Result<Triple<PartyPackDeckEntity, List<PartyPackCategoryEntity>, List<PartyPackItemEntity>>> = runCatching {
        val trimmed = rawCode.trim()
        require(trimmed.startsWith(DEEP_PACK_CODE_PREFIX)) {
            "Code must start with $DEEP_PACK_CODE_PREFIX"
        }
        val json = decodeAndDecompress(trimmed.removePrefix(DEEP_PACK_CODE_PREFIX).trim())
        val parsed = partyPackDeckAdapter.fromJson(json) ?: error("Invalid pack payload")
        require(parsed.name.isNotBlank()) { "Deck name is empty" }
        val mode = runCatching { PartyPackMode.valueOf(parsed.mode.uppercase()) }
            .getOrDefault(PartyPackMode.TELESTRATIONS)

        val deckId = UUID.randomUUID().toString()
        val now = System.currentTimeMillis()
        val deck = PartyPackDeckEntity(deckId, mode, parsed.name.trim(), parsed.emoji.ifBlank { mode.defaultEmoji }, now)
        val catIdByName = linkedMapOf<String, String>()
        val categories = mutableListOf<PartyPackCategoryEntity>()

        fun ensureCategory(name: String): String {
            val cleanName = name.trim().ifEmpty { "General" }
            return catIdByName.getOrPut(cleanName) {
                val cid = UUID.randomUUID().toString()
                categories.add(PartyPackCategoryEntity(cid, deckId, cleanName, now + categories.size))
                cid
            }
        }

        parsed.categories.forEach { ensureCategory(it) }

        val items = parsed.items.mapIndexedNotNull { index, item ->
            val cleanPrimary = item.primaryText.trim()
            if (cleanPrimary.isEmpty()) null
            else PartyPackItemEntity(
                id = UUID.randomUUID().toString(),
                deckId = deckId,
                categoryId = ensureCategory(item.categoryName),
                itemKind = item.itemKind.ifBlank { "DEFAULT" },
                primaryText = cleanPrimary,
                secondaryText = item.secondaryText.trim(),
                isFavorite = item.isFavorite,
                createdAt = now + index
            )
        }
        if (categories.isEmpty()) ensureCategory("General")
        Triple(deck, categories, items)
    }

    fun encodeFullBackup(
        groups: List<PlayerGroupWithPlayers>,
        decks: List<DeckFull>,
        spectrumPairs: List<SpectrumPairEntity>,
        hapticsEnabled: Boolean,
        justOneDecks: List<JustOneDeckFull> = emptyList(),
        monikersDecks: List<MonikersDeckFull> = emptyList(),
        partyPackDecks: List<PartyPackDeckFull> = emptyList(),
        reducedMotionEnabled: Boolean = false,
        loserConsequencesEnabled: Boolean = false,
        darkModeEnabled: Boolean = true,
        soundEnabled: Boolean = true,
        musicEnabled: Boolean = true
    ): String {
        val payload = FullBackupJson(
            version = 5,
            hapticsEnabled = hapticsEnabled,
            reducedMotionEnabled = reducedMotionEnabled,
            loserConsequencesEnabled = loserConsequencesEnabled,
            darkModeEnabled = darkModeEnabled,
            soundEnabled = soundEnabled,
            musicEnabled = musicEnabled,
            playerGroups = groups.map { gw ->
                ExportPlayerGroupJson(
                    name = gw.group.name,
                    players = gw.players.map { p ->
                        ExportPlayerJson(name = p.name, photoDataUrl = p.photoDataUrl)
                    }
                )
            },
            decks = decks.map { df ->
                val catMap = df.categories.associate { it.id to it.name }
                ExportDeckJson(
                    name = df.deck.name,
                    emoji = df.deck.emoji,
                    categories = df.categories.map { it.name },
                    cards = df.cards.map { c ->
                        ExportCardJson(
                            type = c.type.name,
                            categoryName = catMap[c.categoryId] ?: "General",
                            text = c.text,
                            secondaryText = c.secondaryText,
                            isFavorite = c.isFavorite
                        )
                    }
                )
            },
            spectrumPairs = spectrumPairs.map { sp ->
                ExportSpectrumJson(
                    leftExtreme = sp.leftExtreme,
                    rightExtreme = sp.rightExtreme,
                    isFavorite = sp.isFavorite,
                    isSelected = sp.isSelected
                )
            },
            justOneDecks = justOneDecks.map { jdf ->
                ExportJustOneDeckJson(
                    name = jdf.deck.name,
                    emoji = jdf.deck.emoji,
                    cards = jdf.cards.map { c ->
                        ExportJustOneCardJson(
                            word1 = c.word1,
                            word2 = c.word2,
                            word3 = c.word3,
                            word4 = c.word4,
                            word5 = c.word5,
                            isFavorite = c.isFavorite
                        )
                    }
                )
            },
            monikersDecks = monikersDecks.map { mdf ->
                val catMap = mdf.categories.associate { it.id to it.name }
                ExportMonikersDeckJson(
                    name = mdf.deck.name,
                    emoji = mdf.deck.emoji,
                    categories = mdf.categories.map { it.name },
                    cards = mdf.cards.map { c ->
                        ExportMonikersCardJson(
                            categoryName = catMap[c.categoryId] ?: "General",
                            name = c.name,
                            hint = c.hint,
                            isFavorite = c.isFavorite
                        )
                    }
                )
            },
            partyPackDecks = partyPackDecks.map { pdf ->
                val catMap = pdf.categories.associate { it.id to it.name }
                ExportPartyPackDeckJson(
                    mode = pdf.deck.mode.name,
                    name = pdf.deck.name,
                    emoji = pdf.deck.emoji,
                    categories = pdf.categories.map { it.name },
                    items = pdf.items.map { item ->
                        ExportPartyPackItemJson(
                            categoryName = catMap[item.categoryId] ?: "General",
                            itemKind = item.itemKind,
                            primaryText = item.primaryText,
                            secondaryText = item.secondaryText,
                            isFavorite = item.isFavorite
                        )
                    }
                )
            }
        )
        return backupAdapter.toJson(payload)
    }

    fun decodeFullBackup(jsonString: String): Result<RestoredBackup> = runCatching {
        val parsed = backupAdapter.fromJson(jsonString) ?: error("Could not read backup JSON")
        val now = System.currentTimeMillis()

        val groups = mutableListOf<PlayerGroupEntity>()
        val players = mutableListOf<PlayerEntity>()
        parsed.playerGroups.forEachIndexed { gIdx, g ->
            val gid = UUID.randomUUID().toString()
            groups.add(PlayerGroupEntity(gid, g.name.ifBlank { "Group ${gIdx + 1}" }, now + gIdx))
            g.players.forEachIndexed { pIdx, p ->
                if (p.name.isNotBlank()) {
                    players.add(PlayerEntity(UUID.randomUUID().toString(), gid, p.name.trim(), p.photoDataUrl, now + pIdx))
                }
            }
        }

        val decks = mutableListOf<DeckEntity>()
        val categories = mutableListOf<CategoryEntity>()
        val cards = mutableListOf<CardEntity>()

        parsed.decks.forEachIndexed { dIdx, d ->
            val deckId = UUID.randomUUID().toString()
            decks.add(DeckEntity(deckId, d.name.ifBlank { "Deck ${dIdx + 1}" }, d.emoji.ifBlank { "🃏" }, now + dIdx * 1000L))

            val catMap = linkedMapOf<String, String>()
            fun ensureCat(name: String): String {
                val clean = name.trim().ifEmpty { "General" }
                return catMap.getOrPut(clean) {
                    val cid = UUID.randomUUID().toString()
                    categories.add(CategoryEntity(cid, deckId, clean, now + categories.size))
                    cid
                }
            }
            d.categories.forEach { ensureCat(it) }

            d.cards.forEachIndexed { cIdx, c ->
                val text = c.text.trim()
                if (text.isNotEmpty()) {
                    val type = runCatching { CardType.valueOf(c.type.uppercase()) }.getOrDefault(CardType.TRUTH)
                    cards.add(
                        CardEntity(
                            id = UUID.randomUUID().toString(),
                            deckId = deckId,
                            categoryId = ensureCat(c.categoryName),
                            type = type,
                            text = text,
                            secondaryText = c.secondaryText.trim(),
                            isFavorite = c.isFavorite,
                            createdAt = now + dIdx * 1000L + cIdx
                        )
                    )
                }
            }
            if (catMap.isEmpty()) ensureCat("General")
        }

        val pairs = parsed.spectrumPairs.mapIndexedNotNull { idx, sp ->
            val l = sp.leftExtreme.trim()
            val r = sp.rightExtreme.trim()
            if (l.isEmpty() || r.isEmpty()) null
            else SpectrumPairEntity(
                id = UUID.randomUUID().toString(),
                leftExtreme = l,
                rightExtreme = r,
                isFavorite = sp.isFavorite,
                isSelected = sp.isSelected,
                createdAt = now + idx
            )
        }

        val justOneDecks = mutableListOf<JustOneDeckEntity>()
        val justOneCards = mutableListOf<JustOneCardEntity>()
        parsed.justOneDecks.forEachIndexed { dIdx, jd ->
            val deckId = UUID.randomUUID().toString()
            justOneDecks.add(
                JustOneDeckEntity(
                    id = deckId,
                    name = jd.name.ifBlank { "Just One ${dIdx + 1}" },
                    emoji = jd.emoji.ifBlank { "💡" },
                    createdAt = now + dIdx * 1000L
                )
            )
            jd.cards.forEachIndexed { cIdx, jc ->
                val words = listOf(jc.word1, jc.word2, jc.word3, jc.word4, jc.word5).map { it.trim() }
                if (words.none { it.isEmpty() }) {
                    justOneCards.add(
                        JustOneCardEntity(
                            id = UUID.randomUUID().toString(),
                            deckId = deckId,
                            word1 = words[0],
                            word2 = words[1],
                            word3 = words[2],
                            word4 = words[3],
                            word5 = words[4],
                            isFavorite = jc.isFavorite,
                            createdAt = now + dIdx * 1000L + cIdx
                        )
                    )
                }
            }
        }

        val monikersDecks = mutableListOf<MonikersDeckEntity>()
        val monikersCategories = mutableListOf<MonikersCategoryEntity>()
        val monikersCards = mutableListOf<MonikersCardEntity>()
        parsed.monikersDecks.forEachIndexed { dIdx, md ->
            val deckId = UUID.randomUUID().toString()
            monikersDecks.add(
                MonikersDeckEntity(
                    id = deckId,
                    name = md.name.ifBlank { "Monikers ${dIdx + 1}" },
                    emoji = md.emoji.ifBlank { "🎭" },
                    createdAt = now + dIdx * 1000L
                )
            )
            val catMap = linkedMapOf<String, String>()
            fun ensureMonCat(name: String): String {
                val clean = name.trim().ifEmpty { "General" }
                return catMap.getOrPut(clean) {
                    val cid = UUID.randomUUID().toString()
                    monikersCategories.add(MonikersCategoryEntity(cid, deckId, clean, now + monikersCategories.size))
                    cid
                }
            }
            md.categories.forEach { ensureMonCat(it) }
            md.cards.forEachIndexed { cIdx, mc ->
                val cleanName = mc.name.trim()
                if (cleanName.isNotEmpty()) {
                    monikersCards.add(
                        MonikersCardEntity(
                            id = UUID.randomUUID().toString(),
                            deckId = deckId,
                            categoryId = ensureMonCat(mc.categoryName),
                            name = cleanName,
                            hint = mc.hint.trim(),
                            isFavorite = mc.isFavorite,
                            createdAt = now + dIdx * 1000L + cIdx
                        )
                    )
                }
            }
            if (catMap.isEmpty()) ensureMonCat("General")
        }

        val partyPackDecks = mutableListOf<PartyPackDeckEntity>()
        val partyPackCategories = mutableListOf<PartyPackCategoryEntity>()
        val partyPackItems = mutableListOf<PartyPackItemEntity>()
        parsed.partyPackDecks.forEachIndexed { dIdx, pd ->
            val mode = runCatching { PartyPackMode.valueOf(pd.mode.uppercase()) }
                .getOrDefault(PartyPackMode.TELESTRATIONS)
            val deckId = UUID.randomUUID().toString()
            partyPackDecks.add(
                PartyPackDeckEntity(
                    id = deckId,
                    mode = mode,
                    name = pd.name.ifBlank { "${mode.label} ${dIdx + 1}" },
                    emoji = pd.emoji.ifBlank { mode.defaultEmoji },
                    createdAt = now + dIdx * 1000L
                )
            )
            val catMap = linkedMapOf<String, String>()
            fun ensurePackCat(name: String): String {
                val clean = name.trim().ifEmpty { "General" }
                return catMap.getOrPut(clean) {
                    val cid = UUID.randomUUID().toString()
                    partyPackCategories.add(PartyPackCategoryEntity(cid, deckId, clean, now + partyPackCategories.size))
                    cid
                }
            }
            pd.categories.forEach { ensurePackCat(it) }
            pd.items.forEachIndexed { iIdx, pi ->
                val cleanPrimary = pi.primaryText.trim()
                if (cleanPrimary.isNotEmpty()) {
                    partyPackItems.add(
                        PartyPackItemEntity(
                            id = UUID.randomUUID().toString(),
                            deckId = deckId,
                            categoryId = ensurePackCat(pi.categoryName),
                            itemKind = pi.itemKind.ifBlank { "DEFAULT" },
                            primaryText = cleanPrimary,
                            secondaryText = pi.secondaryText.trim(),
                            isFavorite = pi.isFavorite,
                            createdAt = now + dIdx * 1000L + iIdx
                        )
                    )
                }
            }
            if (catMap.isEmpty()) ensurePackCat("General")
        }

        RestoredBackup(
            bundle = SeedBundle(
                groups = groups,
                players = players,
                decks = decks,
                categories = categories,
                cards = cards,
                spectrumPairs = pairs,
                justOneDecks = justOneDecks,
                justOneCards = justOneCards,
                monikersDecks = monikersDecks,
                monikersCategories = monikersCategories,
                monikersCards = monikersCards,
                partyPackDecks = partyPackDecks,
                partyPackCategories = partyPackCategories,
                partyPackItems = partyPackItems
            ),
            hapticsEnabled = parsed.hapticsEnabled,
            reducedMotionEnabled = parsed.reducedMotionEnabled,
            loserConsequencesEnabled = parsed.loserConsequencesEnabled,
            darkModeEnabled = parsed.darkModeEnabled,
            soundEnabled = parsed.soundEnabled,
            musicEnabled = parsed.musicEnabled
        )
    }

    fun parseBulkCards(
        rawText: String,
        deckId: String,
        categoryId: String,
        type: CardType
    ): List<CardEntity> {
        val now = System.currentTimeMillis()
        return rawText.lineSequence()
            .map { it.trim() }
            .filter { it.isNotEmpty() }
            .mapIndexedNotNull { index, line ->
                val parts = line.split("|", limit = 2).map { it.trim() }
                val prompt = parts.getOrNull(0).orEmpty()
                val followUp = parts.getOrNull(1).orEmpty()
                if (prompt.isEmpty()) null
                else CardEntity(
                    id = UUID.randomUUID().toString(),
                    deckId = deckId,
                    categoryId = categoryId,
                    type = type,
                    text = prompt,
                    secondaryText = followUp,
                    createdAt = now + index
                )
            }.toList()
    }

    fun parseBulkSpectrumPairs(rawText: String): List<SpectrumPairEntity> {
        val now = System.currentTimeMillis()
        return rawText.lineSequence()
            .map { it.trim() }
            .filter { it.isNotEmpty() }
            .mapIndexedNotNull { index, line ->
                val parts = line.split("|", limit = 2).map { it.trim() }
                val left = parts.getOrNull(0).orEmpty()
                val right = parts.getOrNull(1).orEmpty()
                if (left.isEmpty() || right.isEmpty()) null
                else SpectrumPairEntity(
                    id = UUID.randomUUID().toString(),
                    leftExtreme = left,
                    rightExtreme = right,
                    isSelected = true,
                    createdAt = now + index
                )
            }.toList()
    }

    fun parseBulkJustOneCards(rawText: String, deckId: String): List<JustOneCardEntity> {
        val now = System.currentTimeMillis()
        return rawText.lineSequence()
            .map { it.trim() }
            .filter { it.isNotEmpty() }
            .mapIndexedNotNull { index, line ->
                val delimiter = if (line.contains("|")) "|" else ","
                val parts = line.split(delimiter).map { it.trim() }.filter { it.isNotEmpty() }
                if (parts.size < 5) null
                else JustOneCardEntity(
                    id = UUID.randomUUID().toString(),
                    deckId = deckId,
                    word1 = parts[0],
                    word2 = parts[1],
                    word3 = parts[2],
                    word4 = parts[3],
                    word5 = parts[4],
                    isFavorite = false,
                    createdAt = now + index
                )
            }.toList()
    }

    fun parseBulkMonikersCards(
        rawText: String,
        deckId: String,
        categoryId: String
    ): List<MonikersCardEntity> {
        val now = System.currentTimeMillis()
        return rawText.lineSequence()
            .map { it.trim() }
            .filter { it.isNotEmpty() }
            .mapIndexedNotNull { index, line ->
                val parts = line.split("|", limit = 2).map { it.trim() }
                val name = parts.getOrNull(0).orEmpty()
                val hint = parts.getOrNull(1).orEmpty()
                if (name.isEmpty()) null
                else MonikersCardEntity(
                    id = UUID.randomUUID().toString(),
                    deckId = deckId,
                    categoryId = categoryId,
                    name = name,
                    hint = hint,
                    isFavorite = false,
                    createdAt = now + index
                )
            }.toList()
    }

    fun parseBulkPartyPackItems(
        rawText: String,
        deckId: String,
        categoryId: String,
        itemKind: String = "DEFAULT"
    ): List<PartyPackItemEntity> {
        val now = System.currentTimeMillis()
        return rawText.lineSequence()
            .map { it.trim() }
            .filter { it.isNotEmpty() }
            .mapIndexedNotNull { index, line ->
                val parts = line.split("|", limit = 2).map { it.trim() }
                val primary = parts.getOrNull(0).orEmpty()
                val secondary = parts.getOrNull(1).orEmpty()
                if (primary.isEmpty()) null
                else PartyPackItemEntity(
                    id = UUID.randomUUID().toString(),
                    deckId = deckId,
                    categoryId = categoryId,
                    itemKind = itemKind,
                    primaryText = primary,
                    secondaryText = secondary,
                    isFavorite = false,
                    createdAt = now + index
                )
            }.toList()
    }

    @OptIn(ExperimentalEncodingApi::class)
    private fun compressAndEncode(json: String): String {
        val bos = ByteArrayOutputStream()
        GZIPOutputStream(bos).use { gzip ->
            gzip.write(json.toByteArray(Charsets.UTF_8))
        }
        return Base64.UrlSafe
            .withPadding(Base64.PaddingOption.ABSENT)
            .encode(bos.toByteArray())
    }

    @OptIn(ExperimentalEncodingApi::class)
    private fun decodeAndDecompress(base64Part: String): String {
        val compressed = Base64.UrlSafe
            .withPadding(Base64.PaddingOption.ABSENT_OPTIONAL)
            .decode(base64Part)
        return GZIPInputStream(ByteArrayInputStream(compressed)).bufferedReader(Charsets.UTF_8).use {
            it.readText()
        }
    }
}
