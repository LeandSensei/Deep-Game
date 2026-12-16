package com.example

import com.example.data.CardType
import com.example.data.DeckCodec
import com.example.data.DeckFull
import com.example.data.JustOneCardEntity
import com.example.data.JustOneDeckFull
import com.example.data.MonikersCardEntity
import com.example.data.MonikersDeckFull
import com.example.data.PartyPackDeckFull
import com.example.data.PartyPackMode
import com.example.data.PlayerEntity
import com.example.data.PlayerGroupWithPlayers
import com.example.data.StarterDecks
import com.example.multiplayer.MultiPhoneProjectionEngine
import com.example.multiplayer.QrAndHandshakeCodec
import com.example.viewmodel.CouncilPolicy
import com.example.viewmodel.CouncilRole
import com.example.viewmodel.DecryptoPhase
import com.example.viewmodel.DecryptoRules
import com.example.viewmodel.DecryptoTeam
import com.example.viewmodel.DeepTalksLevel
import com.example.viewmodel.DeepTalksPlayMode
import com.example.viewmodel.DeepTalksRules
import com.example.viewmodel.DrawStroke
import com.example.viewmodel.JustOneRules
import com.example.viewmodel.MonikersRound
import com.example.viewmodel.MonikersRules
import com.example.viewmodel.MysteryHeistPhase
import com.example.viewmodel.MysteryHeistRules
import com.example.viewmodel.SecretCouncilPhase
import com.example.viewmodel.SecretCouncilRules
import com.example.viewmodel.SoCloverPhase
import com.example.viewmodel.SoCloverRules
import com.example.viewmodel.TelestrationPhase
import com.example.viewmodel.TelestrationsRules
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertNull
import org.junit.Assert.assertTrue
import org.junit.Test

class PartyGameLogicTest {
    private fun samplePlayers(count: Int): List<PlayerEntity> =
        (1..count).map { PlayerEntity("p$it", "g1", "Player $it") }

    @Test
    fun starterBundleContainsAllTenModesDecksAndPlayers() {
        val seed = StarterDecks.createSeedBundle()
        assertTrue(seed.groups.isNotEmpty())
        assertTrue(seed.players.size >= 4)
        assertTrue(seed.decks.size >= 2)
        assertTrue(seed.categories.size >= 5)
        assertTrue(seed.cards.count { it.type == CardType.TRUTH } >= 15)
        assertTrue(seed.cards.count { it.type == CardType.DARE } >= 15)
        assertTrue(seed.spectrumPairs.size >= 25)
        assertTrue(seed.justOneDecks.size >= 2)
        assertTrue(seed.justOneCards.size >= 20)
        assertTrue(seed.justOneCards.all { c -> c.words.size == 5 && c.words.all { it.isNotBlank() } })
        assertTrue(seed.monikersDecks.size >= 2)
        assertTrue(seed.monikersCategories.size >= 4)
        assertTrue(seed.monikersCards.size >= 30)
        assertTrue(seed.monikersCards.all { it.name.isNotBlank() })

        // Modes 5-10 PartyPacks
        PartyPackMode.entries.forEach { mode ->
            assertTrue("Missing starter pack for $mode", seed.partyPackDecks.any { it.mode == mode })
        }
        assertTrue(seed.partyPackItems.size >= 150)
    }

    @Test
    fun bulkImportParsesCardsSpectrumPairsJustOneAndMonikersCards() {
        val cards = DeckCodec.parseBulkCards(
            "What is your secret? | Tell the story!\nJust a prompt",
            deckId = "d1",
            categoryId = "c1",
            type = CardType.TRUTH
        )
        assertEquals(2, cards.size)
        assertEquals("What is your secret?", cards[0].text)
        assertEquals("Tell the story!", cards[0].secondaryText)
        assertEquals("", cards[1].secondaryText)

        val pairs = DeckCodec.parseBulkSpectrumPairs(
            "Kuripot | Galante\nInvalidLine\nCold | Hot"
        )
        assertEquals(2, pairs.size)
        assertEquals("Kuripot", pairs[0].leftExtreme)
        assertEquals("Galante", pairs[0].rightExtreme)

        val joCards = DeckCodec.parseBulkJustOneCards(
            "Pizza | Sushi | Tacos | Ramen | Burger\nInvalid | Only | Three\nSun, Moon, Star, Cloud, Rain",
            deckId = "jo1"
        )
        assertEquals(2, joCards.size)
        assertEquals("Pizza", joCards[0].wordAt(1))
        assertEquals("Burger", joCards[0].wordAt(5))
        assertEquals("Star", joCards[1].wordAt(3))

        val monCards = DeckCodec.parseBulkMonikersCards(
            "Jollibee | Red bee mascot\nMoonwalk\n  \nDarth Vader | Heavy breathing villain",
            deckId = "m1",
            categoryId = "mc1"
        )
        assertEquals(3, monCards.size)
        assertEquals("Jollibee", monCards[0].name)
        assertEquals("Red bee mascot", monCards[0].hint)
        assertEquals("Moonwalk", monCards[1].name)
        assertEquals("", monCards[1].hint)
    }

    @Test
    fun justOneRulesNormalizeAndValidateClues() {
        assertEquals("Ocean", JustOneRules.sanitizeSingleClue("  Ocean wave  "))
        assertEquals("", JustOneRules.sanitizeSingleClue("   "))
        assertTrue(JustOneRules.isExactMatch("  HALO-HALO ", "Halo-Halo"))
        assertFalse(JustOneRules.isExactMatch("Pizza", "Sushi"))

        val card = JustOneCardEntity("1", "d1", "A", "B", "C", "D", "E")
        assertEquals("A", card.wordAt(1))
        assertEquals("C", card.wordAt(3))
        assertEquals("E", card.wordAt(5))
    }

    @Test
    fun monikersRulesPassGotItRoundsAndDeckCodeRoundTrip() {
        val c1 = MonikersCardEntity("1", "md1", "mc1", "Beyonce", "Queen B")
        val c2 = MonikersCardEntity("2", "md1", "mc1", "Tetris", "Falling blocks")
        val c3 = MonikersCardEntity("3", "md1", "mc1", "SpongeBob", "Pineapple house")
        val pile = listOf(c1, c2, c3)

        val passed = MonikersRules.passCardToBottom(pile)
        assertEquals(listOf(c2, c3, c1), passed)

        val scored = MonikersRules.markCardGotIt(passed)
        assertEquals(listOf(c3, c1), scored)

        assertEquals(MonikersRound.ROUND_2, MonikersRules.nextRound(MonikersRound.ROUND_1))
        assertEquals(MonikersRound.ROUND_3, MonikersRules.nextRound(MonikersRound.ROUND_2))
        assertNull(MonikersRules.nextRound(MonikersRound.ROUND_3))

        val curated = MonikersRules.drawCuratedDeck(pile, targetSize = 2)
        assertEquals(2, curated.size)

        val seed = StarterDecks.createSeedBundle()
        val firstDeck = seed.monikersDecks.first()
        val full = MonikersDeckFull(
            deck = firstDeck,
            categories = seed.monikersCategories.filter { it.deckId == firstDeck.id },
            cards = seed.monikersCards.filter { it.deckId == firstDeck.id }
        )
        val code = DeckCodec.encodeMonikersDeckCode(full)
        assertTrue(code.startsWith(DeckCodec.MONIKERS_CODE_PREFIX))
        val decoded = DeckCodec.decodeMonikersDeckCode(code).getOrThrow()
        assertEquals(firstDeck.name, decoded.first.name)
        assertEquals(full.cards.size, decoded.third.size)
    }

    @Test
    fun telestrationsAlternatesDrawAndGuessIntoReveal() {
        val players = samplePlayers(2)
        var s = TelestrationsRules.createSession("Friends", players, listOf("Pizza", "Cat"), singleChainMode = true)
        s = TelestrationsRules.submitDrawing(s, listOf(DrawStroke(0xFF000000L, 10f, listOf(0.1f to 0.1f, 0.8f to 0.8f))))
        s = TelestrationsRules.submitGuess(s, "A Slice")
        assertEquals(TelestrationPhase.REVEAL_CHAINS, s.phase)
        assertEquals(2, s.revealChain?.steps?.size)
        s = TelestrationsRules.advanceReveal(s)
        assertEquals(1, s.revealStepLimit)
    }

    @Test
    fun decryptoInterceptionAndMiscommunicationTokenRules() {
        val players = samplePlayers(4)
        var s = DecryptoRules.createSession("Crew", players.take(2), players.drop(2), listOf("A", "B", "C", "D", "E", "F", "G", "H"))
        val code1 = s.currentCode
        s = DecryptoRules.submitClues(s, listOf("c1", "c2", "c3"))
        assertEquals(DecryptoPhase.TEAM_DECRYPT_PRIVACY, s.phase) // Round 1 skips Intercept
        s = DecryptoRules.submitDecryptAndResolve(s, code1)
        assertEquals(DecryptoPhase.ROUND_REVEAL, s.phase)
        assertEquals(0, s.whiteTeam.miscommunicationTokens)

        // Advance into Round 2 where opposing team can intercept
        s = DecryptoRules.advanceNextTurn(s) // Round 1 Black
        s = DecryptoRules.submitClues(s, listOf("x1", "x2", "x3"))
        s = DecryptoRules.submitDecryptAndResolve(s, s.currentCode)
        s = DecryptoRules.advanceNextTurn(s) // Round 2 White
        assertEquals(2, s.roundNumber)
        s = DecryptoRules.submitClues(s, listOf("w1", "w2", "w3"))
        assertEquals(DecryptoPhase.OPPONENT_INTERCEPT_PRIVACY, s.phase)
        s = DecryptoRules.submitInterceptGuess(s, s.currentCode) // Black guesses exact code
        s = DecryptoRules.submitDecryptAndResolve(s, s.currentCode)
        assertEquals(1, s.blackTeam.interceptionTokens)
    }

    @Test
    fun secretCouncilTermLimitsChaosAndRoleDistribution() {
        val players = samplePlayers(6)
        val s = SecretCouncilRules.createSession("Council", players, null)
        assertEquals(4, s.players.count { it.role == CouncilRole.BUILDER })
        assertEquals(1, s.players.count { it.role == CouncilRole.SABOTEUR })
        assertEquals(1, s.players.count { it.role == CouncilRole.MASTERMIND })
        assertEquals(17, s.drawPile.size)
        assertEquals(6, s.drawPile.count { it == CouncilPolicy.BUILDER })
        assertEquals(11, s.drawPile.count { it == CouncilPolicy.SABOTEUR })

        // Term limits exclude Chair, lastCoChair, and lastChair when > 5 alive
        val restricted = s.copy(
            chairIndex = 0,
            lastChairId = players[1].id,
            lastCoChairId = players[2].id
        )
        val eligibleIds = SecretCouncilRules.eligibleCoChairs(restricted).map { it.player.id }.toSet()
        assertFalse(players[0].id in eligibleIds)
        assertFalse(players[1].id in eligibleIds)
        assertFalse(players[2].id in eligibleIds)
        assertTrue(players[3].id in eligibleIds)
    }

    @Test
    fun mysteryHeistNightPickBadgeAccusationAndWitnessSteal() {
        val players = samplePlayers(6)
        var s = MysteryHeistRules.createSession("Heist", players, detectivePlayerId = "p1", includeAccomplice = true, includeWitness = true, deck = null)
        val thief = s.thief!!
        val chosenClue = thief.clueCards.first()
        val chosenMethod = thief.methodCards.first()
        s = MysteryHeistRules.selectThiefSolution(s, chosenClue, chosenMethod)
        assertEquals(chosenClue, s.secretClueCard)
        assertEquals(chosenMethod, s.secretMethodCard)

        val investigator = s.suspects.first { it.player.id != thief.player.id }
        s = MysteryHeistRules.submitAccusation(s, investigator.player.id, thief.player.id, chosenClue, chosenMethod)
        assertEquals(MysteryHeistPhase.FINAL_WITNESS_STEAL, s.phase)

        val witness = s.witness!!
        s = MysteryHeistRules.resolveWitnessGuess(s, witness.player.id)
        assertEquals(MysteryHeistPhase.GAME_OVER, s.phase)
        assertEquals("THIEF", s.winningSide)
    }

    @Test
    fun soCloverFirstAttemptScoreAndRotationLogic() {
        val players = samplePlayers(3)
        var s = SoCloverRules.createRound("Clover", players, writerIndex = 0, roundNumber = 1, totalScore = 0, wordPool = emptyList())
        assertEquals(4, s.targetCards.size)
        assertEquals(5, s.trayCards.size)
        s = SoCloverRules.submitClues(s, listOf("Blue", "Fast", "Green", "Warm"))
        assertEquals(SoCloverPhase.TEAM_SOLVE, s.phase)

        // Place all 4 solution cards at their exact slots and rotations -> +6 points
        var solving = s.copy(
            placedSlotCardIds = s.targetCards.map { it.id },
            placedSlotRotations = s.targetCards.map { it.rotationSteps }
        )
        solving = SoCloverRules.checkSolution(solving)
        assertEquals(SoCloverPhase.ROUND_RESULT, solving.phase)
        assertEquals(6, solving.lastRoundPoints)
        assertEquals(6, solving.totalScore)
    }

    @Test
    fun deepTalksStepUpWildcardAndPassLogic() {
        val seed = StarterDecks.createSeedBundle()
        val dtDecks = seed.partyPackDecks.filter { it.mode == PartyPackMode.DEEP_TALKS }.map { it.id }.toSet()
        val dtItems = seed.partyPackItems.filter { it.deckId in dtDecks }
        val dtCats = seed.partyPackCategories.filter { it.deckId in dtDecks }.associate { it.id to it.name }
        val players = samplePlayers(3)

        var s = DeepTalksRules.createSession(
            groupName = "Friends",
            players = players,
            startingPlayerId = "p2",
            playMode = DeepTalksPlayMode.STEP_UP,
            startLevel = DeepTalksLevel.LEVEL_1,
            includeWildcards = true,
            items = dtItems,
            categoryNamesById = dtCats
        )
        assertEquals("p2", s.currentSpeaker?.id)
        assertEquals(DeepTalksLevel.LEVEL_1, s.activeLevel)
        assertEquals(DeepTalksLevel.LEVEL_1, s.currentCard?.level)

        // Pass rotates speaker and records skip cleanly
        s = DeepTalksRules.drawNextCard(s, skipped = true)
        assertEquals("p3", s.currentSpeaker?.id)
        assertEquals(1, s.totalCardsSkipped)

        // Advance through turns to trigger a Wildcard on 4th draw in level
        s = DeepTalksRules.drawNextCard(s, skipped = false)
        s = DeepTalksRules.drawNextCard(s, skipped = false)
        s = DeepTalksRules.drawNextCard(s, skipped = false)
        assertTrue(s.currentCard?.isWildcard == true)

        // Level up to Real Talk (Level 2) and Comfort & Gratitude (Level 3)
        s = DeepTalksRules.levelUp(s)
        assertEquals(DeepTalksLevel.LEVEL_2, s.activeLevel)
        assertEquals(DeepTalksLevel.LEVEL_2, s.currentCard?.level)

        s = DeepTalksRules.levelUp(s)
        assertEquals(DeepTalksLevel.LEVEL_3, s.activeLevel)
        assertEquals(DeepTalksLevel.LEVEL_3, s.currentCard?.level)
        assertFalse(s.canLevelUp)
    }

    @Test
    fun deepPackCodeAndFullBackupJsonV5RoundTripPreservesAllNineModes() {
        val seed = StarterDecks.createSeedBundle()
        val groups = seed.groups.map { g ->
            PlayerGroupWithPlayers(g, seed.players.filter { it.groupId == g.id })
        }
        val decks = seed.decks.map { d ->
            DeckFull(
                deck = d,
                categories = seed.categories.filter { it.deckId == d.id },
                cards = seed.cards.filter { it.deckId == d.id }
            )
        }
        val joDecks = seed.justOneDecks.map { jd ->
            JustOneDeckFull(
                deck = jd,
                cards = seed.justOneCards.filter { it.deckId == jd.id }
            )
        }
        val monDecks = seed.monikersDecks.map { md ->
            MonikersDeckFull(
                deck = md,
                categories = seed.monikersCategories.filter { it.deckId == md.id },
                cards = seed.monikersCards.filter { it.deckId == md.id }
            )
        }
        val partyPacks = seed.partyPackDecks.map { pp ->
            PartyPackDeckFull(
                deck = pp,
                categories = seed.partyPackCategories.filter { it.deckId == pp.id },
                items = seed.partyPackItems.filter { it.deckId == pp.id }
            )
        }

        // DEEPPACK1 code round-trip
        val samplePack = partyPacks.first()
        val code = DeckCodec.encodePartyPackCode(samplePack)
        assertTrue(code.startsWith(DeckCodec.DEEP_PACK_CODE_PREFIX))
        val decodedPack = DeckCodec.decodePartyPackCode(code).getOrThrow()
        assertEquals(samplePack.deck.name, decodedPack.first.name)
        assertEquals(samplePack.items.size, decodedPack.third.size)

        // Full backup v5 round-trip
        val json = DeckCodec.encodeFullBackup(
            groups = groups,
            decks = decks,
            spectrumPairs = seed.spectrumPairs,
            hapticsEnabled = false,
            justOneDecks = joDecks,
            monikersDecks = monDecks,
            partyPackDecks = partyPacks,
            reducedMotionEnabled = true
        )
        val restored = DeckCodec.decodeFullBackup(json).getOrThrow()
        assertEquals(groups.size, restored.bundle.groups.size)
        assertEquals(seed.players.size, restored.bundle.players.size)
        assertEquals(seed.decks.size, restored.bundle.decks.size)
        assertEquals(seed.spectrumPairs.size, restored.bundle.spectrumPairs.size)
        assertEquals(seed.justOneDecks.size, restored.bundle.justOneDecks.size)
        assertEquals(seed.monikersDecks.size, restored.bundle.monikersDecks.size)
        assertEquals(seed.partyPackDecks.size, restored.bundle.partyPackDecks.size)
        assertEquals(seed.partyPackItems.size, restored.bundle.partyPackItems.size)
        assertEquals(false, restored.hapticsEnabled)
        assertEquals(true, restored.reducedMotionEnabled)
    }

    @Test
    fun qrRoomCodeNormalizationAndMultiPhoneSecretProjectionIsolation() {
        // 1. 4-letter room code generation and QR prefix normalization
        val generated = QrAndHandshakeCodec.generateFourLetterRoomCode()
        assertEquals(4, generated.length)
        assertTrue(generated.all { it in 'A'..'Z' || it in '0'..'9' })
        assertEquals("K7MP", QrAndHandshakeCodec.normalizeRoomCode("  dgroom1:k7-mp  "))
        assertEquals("DGROOM1:K7MP", QrAndHandshakeCodec.encodeOnlineRoomQr("k7mp"))

        // 2. Just One projection isolates secretWord from guesser
        val players = samplePlayers(3)
        val joSession = com.example.viewmodel.JustOneSessionState(
            groupName = "Room K7MP",
            players = players,
            guesserIndex = 0,
            cardPool = listOf(JustOneCardEntity("j1", "d1", "Rainbow", "Volcano", "Guitar", "Compass", "Pirate")),
            selectedWordNumber = 2,
            revealedWord = "Volcano",
            phase = com.example.viewmodel.JustOnePhase.CLUE_ENTRY,
            clueGivers = players.drop(1)
        )
        val joBundle = MultiPhoneProjectionEngine.projectJustOne(joSession, players.map { it.id })
        assertEquals("", joBundle.publicState["revealedWord"])
        assertEquals(true, joBundle.privateByUid["p1"]?.get("isGuesser"))
        assertEquals("", joBundle.privateByUid["p1"]?.get("secretWord"))
        assertEquals(false, joBundle.privateByUid["p2"]?.get("isGuesser"))
        assertEquals("Volcano", joBundle.privateByUid["p2"]?.get("secretWord"))

        // 3. Secret Council hides secret roles from public state during active voting
        val council = SecretCouncilRules.createSession("Room K7MP", samplePlayers(5), null)
        val scBundle = MultiPhoneProjectionEngine.projectSecretCouncil(
            session = council.copy(phase = SecretCouncilPhase.COLLECT_VOTES),
            allUids = council.players.map { it.player.id },
            roleAckUids = council.players.map { it.player.id }.toSet()
        )
        @Suppress("UNCHECKED_CAST")
        val publicPlayers = scBundle.publicState["players"] as List<Map<String, Any?>>
        assertTrue(publicPlayers.all { (it["role"] as? String).isNullOrEmpty() })

        // 4. Mystery Heist leaks secret solution only to Thief/Accomplice/Detective, not Investigators
        var heist = MysteryHeistRules.createSession("Room K7MP", samplePlayers(5), detectivePlayerId = "p1", includeAccomplice = false, includeWitness = false, deck = null)
        val thief = heist.thief!!
        heist = MysteryHeistRules.selectThiefSolution(heist, thief.clueCards.first(), thief.methodCards.first())
        val mhBundle = MultiPhoneProjectionEngine.projectMysteryHeist(heist, heist.players.map { it.player.id }, emptySet())
        val investigator = heist.players.first { it.role == com.example.viewmodel.HeistRole.INVESTIGATOR }
        assertEquals("", mhBundle.privateByUid[investigator.player.id]?.get("secretClueCard"))
        assertEquals(thief.clueCards.first(), mhBundle.privateByUid[thief.player.id]?.get("secretClueCard"))

        // 5. Telestrations normalized stroke codec round-trip
        val strokes = listOf(DrawStroke(0xFF1D4ED8L, 12f, listOf(0.1f to 0.25f, 0.75f to 0.8f)))
        val encoded = MultiPhoneProjectionEngine.encodeStrokes(strokes)
        val decoded = MultiPhoneProjectionEngine.decodeStrokes(encoded)
        assertEquals(1, decoded.size)
        assertEquals(0xFF1D4ED8L, decoded[0].colorArgb)
        assertEquals(2, decoded[0].points.size)
    }
}
