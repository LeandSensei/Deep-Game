package com.example

import com.example.data.DeckCodec
import com.example.data.PartyPackCategoryEntity
import com.example.data.PartyPackDeckEntity
import com.example.data.PartyPackDeckFull
import com.example.data.PartyPackItemEntity
import com.example.data.PartyPackMode
import com.example.data.PlayerEntity
import com.example.data.StarterDecks
import com.example.multiplayer.MultiPhoneProjectionEngine
import com.example.multiplayer.PlayRoutingTier
import com.example.multiplayer.playTier
import com.example.viewmodel.CharadesPhase
import com.example.viewmodel.CharadesRules
import com.example.viewmodel.CodenamesPhase
import com.example.viewmodel.CodenamesRules
import com.example.viewmodel.CodenamesTeam
import com.example.viewmodel.CodenamesTileType
import com.example.viewmodel.ComedyGodPhase
import com.example.viewmodel.ComedyGodRules
import com.example.viewmodel.HugotPhase
import com.example.viewmodel.HugotRules
import com.example.viewmodel.InsiderPhase
import com.example.viewmodel.InsiderRole
import com.example.viewmodel.InsiderRules
import com.example.viewmodel.InsiderVariation
import com.example.viewmodel.MainGameMode
import com.example.viewmodel.MostLikelyPhase
import com.example.viewmodel.MostLikelyToRules
import com.example.viewmodel.ParanoiaPhase
import com.example.viewmodel.ParanoiaRules
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertNotEquals
import org.junit.Assert.assertTrue
import org.junit.Test
import kotlin.random.Random

class ExtendedModesLogicTest {

    private fun samplePlayers(count: Int): List<PlayerEntity> =
        (1..count).map { PlayerEntity("p$it", "g1", "Player $it") }

    @Test
    fun allSeventeenModesHaveStarterPacksAndCleanRoutingTiers() {
        val bundle = StarterDecks.createSeedBundle()
        PartyPackMode.entries.forEach { mode ->
            assertTrue("Missing starter pack for $mode", bundle.partyPackDecks.any { it.mode == mode })
        }

        // Verify 3-tier routing rules
        assertEquals(PlayRoutingTier.MULTI_ONLY, MainGameMode.COMEDY_GOD.playTier())
        assertEquals(PlayRoutingTier.MULTI_ONLY, MainGameMode.CODENAMES.playTier())

        assertEquals(PlayRoutingTier.HYBRID, MainGameMode.HUGOT.playTier())
        assertEquals(PlayRoutingTier.HYBRID, MainGameMode.MOST_LIKELY_TO.playTier())
        assertEquals(PlayRoutingTier.HYBRID, MainGameMode.INSIDER.playTier())

        assertEquals(PlayRoutingTier.CIRCLE_SINGLE_PHONE, MainGameMode.PARANOIA.playTier())
        assertEquals(PlayRoutingTier.CIRCLE_SINGLE_PHONE, MainGameMode.CHARADES.playTier())
    }

    @Test
    fun hugotSupportsFiveCardHandSingleSwapAndWinTarget() {
        val players = samplePlayers(4)
        var state = HugotRules.createSession("Friends", players, targetScore = 3, singlePhoneMode = true, random = Random(11))
        assertEquals(HugotPhase.MASTER_REVEAL_PROMPT, state.phase)
        val firstPicker = state.pickerOrder.first()
        val initialHand = state.handsByPlayerId[firstPicker.id].orEmpty()
        assertEquals(5, initialHand.size)

        // Swap allowed once per round per player
        state = HugotRules.swapCardInHand(state, firstPicker.id, 0)
        assertTrue(firstPicker.id in state.swappedThisRoundIds)
        val afterFirstSwap = state.handsByPlayerId[firstPicker.id].orEmpty()
        assertEquals(5, afterFirstSwap.size)
        val secondSwap = HugotRules.swapCardInHand(state, firstPicker.id, 1)
        assertEquals(afterFirstSwap, secondSwap.handsByPlayerId[firstPicker.id])

        // Pick all words -> REVEAL_AND_DELIVER -> award winner until GAME_OVER (targetScore=3)
        state.pickerOrder.forEach { poet ->
            val card = state.handsByPlayerId[poet.id]!!.first()
            state = HugotRules.pickWord(state, poet.id, card, singlePhoneMode = true)
        }
        assertEquals(HugotPhase.REVEAL_AND_DELIVER, state.phase)

        val targetWinner = state.pickerOrder.first().id
        state = HugotRules.awardWinner(state, targetWinner)
        assertEquals(HugotPhase.ROUND_WINNER, state.phase)
        state = HugotRules.nextRound(state, singlePhoneMode = true).copy(phase = HugotPhase.REVEAL_AND_DELIVER)
        state = HugotRules.awardWinner(state, targetWinner)
        assertEquals(HugotPhase.ROUND_WINNER, state.phase)
        state = HugotRules.nextRound(state, singlePhoneMode = true).copy(phase = HugotPhase.REVEAL_AND_DELIVER)
        state = HugotRules.awardWinner(state, targetWinner)
        assertEquals(HugotPhase.GAME_OVER, state.phase)
        assertEquals(targetWinner, state.overallWinner?.id)
    }

    @Test
    fun paranoiaRevealsOrKeepsSecretBasedOnCoinAndRespectsRounds() {
        val players = samplePlayers(3)
        var state = ParanoiaRules.createSession("Circle", players, roundLimit = 2, random = Random(7))
        assertEquals(ParanoiaPhase.PRIVACY_SHIELD, state.phase)

        state = ParanoiaRules.flipCoin(state.copy(phase = ParanoiaPhase.COIN_FLIP), random = Random(1))
        assertEquals(ParanoiaPhase.COIN_RESULT, state.phase)
        assertTrue(state.lastCoinHeads != null)

        state = ParanoiaRules.nextTurn(state)
        assertEquals(2, state.roundNumber)
        state = ParanoiaRules.nextTurn(state)
        assertEquals(ParanoiaPhase.GAME_OVER, state.phase)
    }

    @Test
    fun paranoiaHighStakesRevealOddsYieldsRoughlySeventyFivePercentHeads() {
        val players = samplePlayers(3)
        var state = ParanoiaRules.createSession(
            groupName = "High Stakes",
            players = players,
            roundLimit = 10,
            revealProbability = 0.75f,
            random = Random(42)
        )
        assertEquals(0.75f, state.revealProbability, 0.0001f)

        val rng = Random(99)
        var heads = 0
        repeat(200) {
            state = ParanoiaRules.flipCoin(state.copy(phase = ParanoiaPhase.COIN_FLIP), random = rng)
            if (state.lastCoinHeads == true) heads++
        }
        assertTrue("Expected ~75% heads with revealProbability=0.75f, got $heads/200", heads in 125..175)
    }

    @Test
    fun charadesEnforcesPassLimitAndCategoryFiltering() {
        val deck = PartyPackDeckEntity("ch_test", PartyPackMode.CHARADES, "Test", "🎭")
        val cats = listOf(
            PartyPackCategoryEntity("cat_anim", "ch_test", "Animals"),
            PartyPackCategoryEntity("cat_mov", "ch_test", "Movies & Shows")
        )
        val items = listOf(
            PartyPackItemEntity("i1", "ch_test", "cat_anim", itemKind = "WORD", primaryText = "Penguin"),
            PartyPackItemEntity("i2", "ch_test", "cat_anim", itemKind = "WORD", primaryText = "Flamingo"),
            PartyPackItemEntity("i3", "ch_test", "cat_mov", itemKind = "WORD", primaryText = "Matrix")
        )
        val full = PartyPackDeckFull(deck, cats, items)

        var state = CharadesRules.createSession(
            groupName = "Family",
            players = samplePlayers(2),
            selectedCategories = listOf("Animals"),
            timerSeconds = 60,
            passLimit = 1,
            tiltControlsEnabled = true,
            maxRounds = 1,
            pack = full,
            random = Random(3)
        )
        assertTrue(state.tiltControlsEnabled)
        assertEquals(setOf("Penguin", "Flamingo"), state.wordDeck.toSet())

        // Pass 1 works, pass 2 blocked by passLimit = 1
        state = CharadesRules.passWord(state)
        assertEquals(1, state.passesUsedThisTurn)
        val blocked = CharadesRules.passWord(state)
        assertEquals(1, blocked.passesUsedThisTurn)

        state = CharadesRules.markGotIt(state)
        assertEquals(1, state.turnGotCount)
        assertEquals(CharadesPhase.GAME_OVER, CharadesRules.advanceTurn(CharadesRules.advanceTurn(state)).phase)
    }

    @Test
    fun comedyGodStrictDerangementAndSelfVotePreventionAcrossSizesAndSeeds() {
        for (size in 2..10) {
            val ids = (1..size).map { "u$it" }
            repeat(50) { seed ->
                val assigned = ComedyGodRules.generateDerangement(ids, Random(size * 1000 + seed))
                assertEquals(ids.toSet(), assigned.keys)
                assertEquals(ids.toSet(), assigned.values.toSet())
                ids.forEach { reader ->
                    assertNotEquals("Reader $reader received own answer!", reader, assigned[reader])
                }
            }
        }

        // Self-vote blocked; sole top gets +1/vote + 2 bonus = 4 pts for 2 votes
        val players = samplePlayers(3)
        var state = ComedyGodRules.createSession("Laughs", players, roundsCount = 1, random = Random(9))
        state = ComedyGodRules.submitPlayerPrompts(state, "p1", listOf("Best excuse for being late: ___"))
        state = ComedyGodRules.buildShuffledMatch(state, Random(9))
        assertEquals(ComedyGodPhase.WRITE_ANSWERS, state.phase)

        players.forEach { p ->
            state = ComedyGodRules.submitAnswer(state, p.id, "Answer from ${p.id}", Random(9))
        }
        assertEquals(ComedyGodPhase.READ_SWAPPED, state.phase)
        players.forEach { p ->
            assertNotEquals(p.id, state.assignedAuthorByReaderId[p.id])
        }

        // Attempt self-vote by p1 -> ignored
        val afterSelfVote = ComedyGodRules.castVote(state.copy(phase = ComedyGodPhase.SECRET_VOTE), "p1", "p1")
        assertFalse("p1" in afterSelfVote.votesByVoterId)

        var voted = state.copy(phase = ComedyGodPhase.SECRET_VOTE)
        voted = ComedyGodRules.castVote(voted, "p1", "p2")
        voted = ComedyGodRules.castVote(voted, "p3", "p2")
        voted = ComedyGodRules.castVote(voted, "p2", "p3")
        assertEquals(ComedyGodPhase.ROUND_RESULTS, voted.phase)
        assertEquals(4, voted.scoresByPlayerId["p2"]) // 2 votes + 2 sole-top bonus
        assertEquals(1, voted.scoresByPlayerId["p3"]) // 1 vote
    }

    @Test
    fun comedyGodQuickPromptsSkipsCustomSubmissionAndPopulatesRoundPrompts() {
        val players = samplePlayers(4)
        val state = ComedyGodRules.createSession(
            groupName = "Quick Party",
            players = players,
            roundsCount = 5,
            skipCustomPrompts = true,
            random = Random(17)
        )
        assertEquals(ComedyGodPhase.WRITE_ANSWERS, state.phase)
        assertEquals(5, state.roundPrompts.size)
        assertTrue(state.roundPrompts.all { it.isNotBlank() })
        assertTrue(state.currentPrompt.isNotBlank())
    }

    @Test
    fun mostLikelyToTalliesRunoffAndSharedSpotlight() {
        val players = samplePlayers(4)
        var state = MostLikelyToRules.createSession("Friends", players, roundLimit = 2, singlePhoneMode = false, random = Random(5))
        state = MostLikelyToRules.castVote(state, "p1", "p2", singlePhoneMode = false)
        state = MostLikelyToRules.castVote(state, "p2", "p2", singlePhoneMode = false)
        state = MostLikelyToRules.castVote(state, "p3", "p3", singlePhoneMode = false)
        state = MostLikelyToRules.castVote(state, "p4", "p3", singlePhoneMode = false)

        assertEquals(MostLikelyPhase.TALLY_REVEAL, state.phase)
        assertTrue(state.isTie)
        assertEquals(setOf("p2", "p3"), state.topPlayerIds.toSet())

        state = MostLikelyToRules.startRunoff(state, singlePhoneMode = false)
        assertEquals(listOf("p2", "p3"), state.candidatePool.map { it.id })
        players.forEach { voter ->
            state = MostLikelyToRules.castVote(state, voter.id, "p2", singlePhoneMode = false)
        }
        assertFalse(state.isTie)
        assertEquals(1, state.spotlightCountsByPlayerId["p2"])
    }

    @Test
    fun codenamesDistributionLockoutAndOperativePrivacyProjection() {
        val players = samplePlayers(4)
        val state = CodenamesRules.createSession("Agents", players, random = Random(42))
        assertEquals(25, state.tiles.size)
        val startingCount = state.tiles.count {
            (state.startingTeam == CodenamesTeam.RED && it.type == CodenamesTileType.RED) ||
                (state.startingTeam == CodenamesTeam.BLUE && it.type == CodenamesTileType.BLUE)
        }
        assertEquals(9, startingCount)
        assertEquals(7, state.tiles.count { it.type == CodenamesTileType.NEUTRAL })
        assertEquals(1, state.tiles.count { it.type == CodenamesTileType.LOCKOUT })

        // Operatives never receive unrevealed tile types or secretKeyTypes
        val bundle = MultiPhoneProjectionEngine.projectCodenames(state, players.map { it.id })
        @Suppress("UNCHECKED_CAST")
        val publicTiles = bundle.publicState["tiles"] as List<Map<String, Any?>>
        assertTrue(publicTiles.all { it["type"] == "HIDDEN" })

        val redSpyId = state.redSpymasterId!!
        val opId = state.redOperativeIds.firstOrNull() ?: state.blueOperativeIds.first()
        assertEquals(25, (bundle.privateByUid[redSpyId]?.get("secretKeyTypes") as List<*>).size)
        assertTrue((bundle.privateByUid[opId]?.get("secretKeyTypes") as List<*>).isEmpty())

        // Revealing LOCKOUT ends match with opposite team as winner
        val clueGiven = CodenamesRules.submitClue(state.copy(phase = CodenamesPhase.GIVE_CLUE), "Ocean", 2)
        assertEquals(3, clueGiven.guessesRemaining) // N + 1
        val lockoutIdx = clueGiven.tiles.indexOfFirst { it.type == CodenamesTileType.LOCKOUT }
        val afterLockout = CodenamesRules.revealTile(clueGiven, lockoutIdx)
        assertEquals(CodenamesPhase.GAME_OVER, afterLockout.phase)
        assertTrue(afterLockout.endedByLockout)
        val expectedWinner = if (clueGiven.activeTeam == CodenamesTeam.RED) CodenamesTeam.BLUE else CodenamesTeam.RED
        assertEquals(expectedWinner, afterLockout.winnerTeam)
    }

    @Test
    fun insiderClassicBlackFollowerAndPrivacyProjection() {
        val players = samplePlayers(8)
        var state = InsiderRules.createSession(
            groupName = "Eight",
            players = players,
            variation = InsiderVariation.BLACK,
            quizSecondsTotal = 300,
            teamBattleRequested = true,
            singlePhoneMode = false,
            random = Random(12)
        )
        assertTrue(state.followerId != null)
        assertTrue(state.teamBattleEnabled)
        assertTrue(state.offLimitsRule.isNotBlank())

        // Secret word visible ONLY to Master & Insider; Follower sees Insider name only
        val bundle = MultiPhoneProjectionEngine.projectInsider(state, players.map { it.id })
        assertEquals(state.secretWord, bundle.privateByUid[state.masterId]?.get("secretWord"))
        assertEquals(state.secretWord, bundle.privateByUid[state.insiderId]?.get("secretWord"))
        val commons = players.first { state.rolesByPlayerId[it.id] == InsiderRole.COMMONS }
        assertEquals("", bundle.privateByUid[commons.id]?.get("secretWord"))
        assertEquals(
            players.first { it.id == state.insiderId }.name,
            bundle.privateByUid[state.followerId!!]?.get("insiderName")
        )

        // Guessed by Commons -> Vote 1 NO majority -> Vote 2 Tie -> Guesser tie-break catches Insider
        state = InsiderRules.markWordGuessed(state, commons.id, singlePhoneMode = false)
        assertEquals(InsiderPhase.DEDUCTION_VOTE_1, state.phase)
        state.nonMasterVoters.forEach { v ->
            state = InsiderRules.submitVote1(state, v.id, isGuesserInsider = false, singlePhoneMode = false)
        }
        assertEquals(InsiderPhase.DEDUCTION_VOTE_2, state.phase)

        val suspects = state.nonMasterVoters
        state.nonMasterVoters.forEachIndexed { idx, v ->
            val target = if (idx % 2 == 0) state.insiderId else commons.id
            state = InsiderRules.submitVote2(state, v.id, target, singlePhoneMode = false)
        }
        if (state.phase == InsiderPhase.TIE_BREAK_CHOICE) {
            state = InsiderRules.resolveTieBreak(state, state.insiderId)
        }
        assertEquals(InsiderPhase.ROUND_RESULT, state.phase)
        assertEquals(true, state.commonsWon)
    }

    @Test
    fun deckCodecShareCodesRoundTripNewPartyPackModes() {
        val pack = PartyPackDeckFull(
            deck = PartyPackDeckEntity("pk1", PartyPackMode.CODENAMES, "JW Agents", "🕵️"),
            categories = listOf(PartyPackCategoryEntity("c1", "pk1", "Agents")),
            items = listOf(
                PartyPackItemEntity("it1", "pk1", "c1", itemKind = "WORD", primaryText = "Anchor"),
                PartyPackItemEntity("it2", "pk1", "c1", itemKind = "WORD", primaryText = "Harbor")
            )
        )
        val encoded = DeckCodec.encodePartyPackCode(pack)
        assertTrue(encoded.startsWith("DEEPPACK1:"))
        val (decodedDeck, _, decodedItems) = DeckCodec.decodePartyPackCode(encoded).getOrThrow()
        assertEquals(PartyPackMode.CODENAMES, decodedDeck.mode)
        assertEquals(2, decodedItems.size)
        assertEquals("Anchor", decodedItems[0].primaryText)
    }
}
