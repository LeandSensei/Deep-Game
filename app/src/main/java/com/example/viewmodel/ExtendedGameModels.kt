package com.example.viewmodel

import com.example.data.PartyPackDeckFull
import com.example.data.PartyPackItemEntity
import com.example.data.PlayerEntity
import kotlin.random.Random

// =====================================================================
// MODE 5: TELESTRATIONS (Visual Pass-and-Play Telephone)
// =====================================================================

data class DrawStroke(
    val colorArgb: Long,
    val strokeWidth: Float,
    val points: List<Pair<Float, Float>>
)

enum class TelestrationStepType {
    DRAW,
    GUESS
}

data class TelestrationStep(
    val stepIndex: Int,
    val type: TelestrationStepType,
    val authorPlayer: PlayerEntity,
    val inputLabel: String,
    val strokes: List<DrawStroke> = emptyList(),
    val guessText: String = ""
)

data class TelestrationChain(
    val owner: PlayerEntity,
    val secretPrompt: String,
    val steps: List<TelestrationStep> = emptyList()
)

enum class TelestrationPhase {
    PASS_DEVICE,
    PROMPT_REVEAL,
    DRAWING,
    GUESSING,
    REVEAL_CHAINS,
    FINISHED
}

data class TelestrationsSessionState(
    val groupName: String = "",
    val players: List<PlayerEntity> = emptyList(),
    val singleChainMode: Boolean = false,
    val chains: List<TelestrationChain> = emptyList(),
    val currentRoundIndex: Int = 0, // 0 .. stepsPerChain - 1
    val currentChainCursor: Int = 0, // which chain is being worked on right now
    val stepsPerChain: Int = 0,
    val phase: TelestrationPhase = TelestrationPhase.PASS_DEVICE,
    val revealChainIndex: Int = 0,
    val revealStepLimit: Int = 0
) {
    val activeChain: TelestrationChain? get() = chains.getOrNull(currentChainCursor)
    val activeActor: PlayerEntity?
        get() {
            if (players.isEmpty() || activeChain == null) return null
            return if (singleChainMode) {
                players[currentRoundIndex % players.size]
            } else {
                val n = players.size
                val ownerIdx = players.indexOfFirst { it.id == activeChain!!.owner.id }.coerceAtLeast(0)
                players[(ownerIdx + currentRoundIndex) % n]
            }
        }
    val activeStepType: TelestrationStepType
        get() = if (currentRoundIndex % 2 == 0) TelestrationStepType.DRAW else TelestrationStepType.GUESS
    val previousStepForActive: TelestrationStep?
        get() = activeChain?.steps?.lastOrNull()
    val revealChain: TelestrationChain? get() = chains.getOrNull(revealChainIndex)
}

object TelestrationsRules {
    fun createSession(
        groupName: String,
        players: List<PlayerEntity>,
        prompts: List<String>,
        singleChainMode: Boolean,
        random: Random = Random.Default
    ): TelestrationsSessionState {
        if (players.size < 2) return TelestrationsSessionState(groupName = groupName, players = players)
        val shuffledPrompts = prompts.ifEmpty {
            listOf(
                "A cat riding a skateboard",
                "Astronaut eating floating spaghetti",
                "Penguin slipping on a banana peel",
                "Pizza slice surfing on a wave"
            )
        }.shuffled(random)

        val chains = if (singleChainMode) {
            listOf(
                TelestrationChain(
                    owner = players.first(),
                    secretPrompt = shuffledPrompts.first()
                )
            )
        } else {
            players.mapIndexed { idx, p ->
                TelestrationChain(
                    owner = p,
                    secretPrompt = shuffledPrompts[idx % shuffledPrompts.size]
                )
            }
        }

        val stepsTotal = if (singleChainMode) players.size else players.size
        return TelestrationsSessionState(
            groupName = groupName,
            players = players,
            singleChainMode = singleChainMode,
            chains = chains,
            currentRoundIndex = 0,
            currentChainCursor = 0,
            stepsPerChain = stepsTotal,
            phase = TelestrationPhase.PASS_DEVICE,
            revealChainIndex = 0,
            revealStepLimit = 1
        )
    }

    fun submitDrawing(
        session: TelestrationsSessionState,
        strokes: List<DrawStroke>
    ): TelestrationsSessionState {
        val actor = session.activeActor ?: return session
        val chain = session.activeChain ?: return session
        val promptLabel = chain.steps.lastOrNull()?.guessText ?: chain.secretPrompt
        val updatedStep = TelestrationStep(
            stepIndex = session.currentRoundIndex,
            type = TelestrationStepType.DRAW,
            authorPlayer = actor,
            inputLabel = promptLabel,
            strokes = strokes
        )
        return advanceAfterStep(session, chain.copy(steps = chain.steps + updatedStep))
    }

    fun submitGuess(
        session: TelestrationsSessionState,
        guess: String
    ): TelestrationsSessionState {
        val actor = session.activeActor ?: return session
        val chain = session.activeChain ?: return session
        val clean = guess.trim().ifBlank { "?" }
        val updatedStep = TelestrationStep(
            stepIndex = session.currentRoundIndex,
            type = TelestrationStepType.GUESS,
            authorPlayer = actor,
            inputLabel = "Guess",
            guessText = clean
        )
        return advanceAfterStep(session, chain.copy(steps = chain.steps + updatedStep))
    }

    private fun advanceAfterStep(
        session: TelestrationsSessionState,
        updatedChain: TelestrationChain
    ): TelestrationsSessionState {
        val updatedChains = session.chains.toMutableList().apply {
            this[session.currentChainCursor] = updatedChain
        }
        val nextCursor = session.currentChainCursor + 1
        return if (nextCursor < updatedChains.size) {
            session.copy(
                chains = updatedChains,
                currentChainCursor = nextCursor,
                phase = TelestrationPhase.PASS_DEVICE
            )
        } else {
            val nextRound = session.currentRoundIndex + 1
            if (nextRound < session.stepsPerChain) {
                session.copy(
                    chains = updatedChains,
                    currentChainCursor = 0,
                    currentRoundIndex = nextRound,
                    phase = TelestrationPhase.PASS_DEVICE
                )
            } else {
                session.copy(
                    chains = updatedChains,
                    phase = TelestrationPhase.REVEAL_CHAINS,
                    revealChainIndex = 0,
                    revealStepLimit = 0
                )
            }
        }
    }

    fun advanceReveal(session: TelestrationsSessionState): TelestrationsSessionState {
        val chain = session.revealChain ?: return session.copy(phase = TelestrationPhase.FINISHED)
        return if (session.revealStepLimit < chain.steps.size) {
            session.copy(revealStepLimit = session.revealStepLimit + 1)
        } else if (session.revealChainIndex + 1 < session.chains.size) {
            session.copy(
                revealChainIndex = session.revealChainIndex + 1,
                revealStepLimit = 0
            )
        } else {
            session.copy(phase = TelestrationPhase.FINISHED)
        }
    }
}

// =====================================================================
// MODE 6: DECRYPTO (Team Cipher Deduction)
// =====================================================================

enum class DecryptoTeam(val label: String) {
    WHITE("Team White"),
    BLACK("Team Black")
}

data class DecryptoClueLogEntry(
    val roundNumber: Int,
    val clueText: String
)

data class DecryptoTeamState(
    val team: DecryptoTeam,
    val players: List<PlayerEntity>,
    val keywords: List<String>, // size 4 -> index 0..3 represent 1..4
    val interceptionTokens: Int = 0,
    val miscommunicationTokens: Int = 0,
    val encryptorIndex: Int = 0,
    val clueColumns: List<List<DecryptoClueLogEntry>> = List(4) { emptyList() }
) {
    val currentEncryptor: PlayerEntity? get() = players.getOrNull(encryptorIndex)
}

enum class DecryptoPhase {
    TEAM_PRIVACY_PEEK,
    ENCRYPTOR_PRIVACY,
    ENCRYPTOR_WRITE_CLUES,
    OPPONENT_INTERCEPT_PRIVACY,
    OPPONENT_INTERCEPT_GUESS,
    TEAM_DECRYPT_PRIVACY,
    TEAM_DECRYPT_GUESS,
    ROUND_REVEAL,
    GAME_OVER
}

data class DecryptoSessionState(
    val groupName: String = "",
    val roundNumber: Int = 1,
    val activeTurnTeam: DecryptoTeam = DecryptoTeam.WHITE,
    val whiteTeam: DecryptoTeamState = DecryptoTeamState(DecryptoTeam.WHITE, emptyList(), listOf("A", "B", "C", "D")),
    val blackTeam: DecryptoTeamState = DecryptoTeamState(DecryptoTeam.BLACK, emptyList(), listOf("W", "X", "Y", "Z")),
    val currentCode: List<Int> = listOf(1, 2, 3), // 3 numbers in 1..4
    val currentClues: List<String> = listOf("", "", ""),
    val interceptGuess: List<Int> = listOf(1, 2, 3),
    val decryptGuess: List<Int> = listOf(1, 2, 3),
    val didInterceptSucceed: Boolean? = null,
    val didDecryptSucceed: Boolean = true,
    val winningTeam: DecryptoTeam? = null,
    val winReason: String = "",
    val phase: DecryptoPhase = DecryptoPhase.TEAM_PRIVACY_PEEK
) {
    val activeTeamState: DecryptoTeamState get() = if (activeTurnTeam == DecryptoTeam.WHITE) whiteTeam else blackTeam
    val opposingTeamState: DecryptoTeamState get() = if (activeTurnTeam == DecryptoTeam.WHITE) blackTeam else whiteTeam
}

object DecryptoRules {
    fun generateSecretCode(random: Random = Random.Default): List<Int> =
        listOf(1, 2, 3, 4).shuffled(random).take(3)

    fun createSession(
        groupName: String,
        whitePlayers: List<PlayerEntity>,
        blackPlayers: List<PlayerEntity>,
        keywordPool: List<String>,
        random: Random = Random.Default
    ): DecryptoSessionState {
        val fallback = listOf(
            "Compass", "Backpack", "Telescope", "Keyboard",
            "Lighthouse", "Volcano", "Glacier", "Island"
        )
        val pool = (keywordPool + fallback).distinct().shuffled(random)
        val whiteWords = pool.take(4)
        val blackWords = pool.drop(4).take(4).ifEmpty { fallback.drop(4).take(4) }

        return DecryptoSessionState(
            groupName = groupName,
            roundNumber = 1,
            activeTurnTeam = DecryptoTeam.WHITE,
            whiteTeam = DecryptoTeamState(DecryptoTeam.WHITE, whitePlayers, whiteWords),
            blackTeam = DecryptoTeamState(DecryptoTeam.BLACK, blackPlayers, blackWords),
            currentCode = generateSecretCode(random),
            phase = DecryptoPhase.TEAM_PRIVACY_PEEK
        )
    }

    fun submitClues(
        session: DecryptoSessionState,
        clues: List<String>
    ): DecryptoSessionState {
        val normalized = clues.take(3).mapIndexed { idx, s -> s.trim().ifBlank { "Clue ${idx + 1}" } }
        val nextPhase = if (session.roundNumber >= 2) {
            DecryptoPhase.OPPONENT_INTERCEPT_PRIVACY
        } else {
            DecryptoPhase.TEAM_DECRYPT_PRIVACY
        }
        return session.copy(
            currentClues = normalized,
            didInterceptSucceed = null,
            phase = nextPhase
        )
    }

    fun submitInterceptGuess(
        session: DecryptoSessionState,
        guess: List<Int>
    ): DecryptoSessionState = session.copy(
        interceptGuess = guess,
        phase = DecryptoPhase.TEAM_DECRYPT_PRIVACY
    )

    fun submitDecryptAndResolve(
        session: DecryptoSessionState,
        decryptGuess: List<Int>
    ): DecryptoSessionState {
        val intercepted = session.roundNumber >= 2 && session.interceptGuess == session.currentCode
        val decrypted = decryptGuess == session.currentCode

        var white = session.whiteTeam
        var black = session.blackTeam

        // Append revealed clues to active team's 1..4 columns
        val activeBefore = if (session.activeTurnTeam == DecryptoTeam.WHITE) white else black
        val updatedCols = activeBefore.clueColumns.mapIndexed { colIdx, list ->
            val digit = colIdx + 1
            val posInCode = session.currentCode.indexOf(digit)
            if (posInCode >= 0) {
                list + DecryptoClueLogEntry(session.roundNumber, session.currentClues[posInCode])
            } else {
                list
            }
        }
        val activeUpdated = activeBefore.copy(
            clueColumns = updatedCols,
            miscommunicationTokens = if (!decrypted) activeBefore.miscommunicationTokens + 1 else activeBefore.miscommunicationTokens
        )

        if (session.activeTurnTeam == DecryptoTeam.WHITE) {
            white = activeUpdated
            if (intercepted) black = black.copy(interceptionTokens = black.interceptionTokens + 1)
        } else {
            black = activeUpdated
            if (intercepted) white = white.copy(interceptionTokens = white.interceptionTokens + 1)
        }

        // Check end-game token rules
        val winnerPair: Pair<DecryptoTeam, String>? = when {
            white.interceptionTokens >= 2 -> DecryptoTeam.WHITE to "Team White collected 2 Interception tokens!"
            black.interceptionTokens >= 2 -> DecryptoTeam.BLACK to "Team Black collected 2 Interception tokens!"
            white.miscommunicationTokens >= 2 -> DecryptoTeam.BLACK to "Team White hit 2 Miscommunication tokens!"
            black.miscommunicationTokens >= 2 -> DecryptoTeam.WHITE to "Team Black hit 2 Miscommunication tokens!"
            else -> null
        }

        return session.copy(
            whiteTeam = white,
            blackTeam = black,
            decryptGuess = decryptGuess,
            didInterceptSucceed = if (session.roundNumber >= 2) intercepted else null,
            didDecryptSucceed = decrypted,
            winningTeam = winnerPair?.first,
            winReason = winnerPair?.second.orEmpty(),
            phase = if (winnerPair != null) DecryptoPhase.GAME_OVER else DecryptoPhase.ROUND_REVEAL
        )
    }

    fun advanceNextTurn(
        session: DecryptoSessionState,
        random: Random = Random.Default
    ): DecryptoSessionState {
        val nextTeam = if (session.activeTurnTeam == DecryptoTeam.WHITE) DecryptoTeam.BLACK else DecryptoTeam.WHITE
        val nextRound = if (session.activeTurnTeam == DecryptoTeam.BLACK) session.roundNumber + 1 else session.roundNumber

        val white = if (session.activeTurnTeam == DecryptoTeam.WHITE && session.whiteTeam.players.isNotEmpty()) {
            session.whiteTeam.copy(encryptorIndex = (session.whiteTeam.encryptorIndex + 1) % session.whiteTeam.players.size)
        } else session.whiteTeam

        val black = if (session.activeTurnTeam == DecryptoTeam.BLACK && session.blackTeam.players.isNotEmpty()) {
            session.blackTeam.copy(encryptorIndex = (session.blackTeam.encryptorIndex + 1) % session.blackTeam.players.size)
        } else session.blackTeam

        return session.copy(
            roundNumber = nextRound,
            activeTurnTeam = nextTeam,
            whiteTeam = white,
            blackTeam = black,
            currentCode = generateSecretCode(random),
            currentClues = listOf("", "", ""),
            didInterceptSucceed = null,
            phase = DecryptoPhase.ENCRYPTOR_PRIVACY
        )
    }
}

// =====================================================================
// MODE 7: SECRET COUNCIL (100% Clean Non-Violent Hidden Deduction)
// =====================================================================

enum class CouncilRole {
    BUILDER,
    SABOTEUR,
    MASTERMIND
}

enum class CouncilPolicy {
    BUILDER,
    SABOTEUR
}

enum class ExecutivePower {
    NONE,
    INVESTIGATE_LOYALTY,
    SPECIAL_ELECTION,
    POLICY_PEEK,
    REMOVE_FROM_COUNCIL
}

data class CouncilThemeLabels(
    val builderTitle: String = "Builder",
    val saboteurTitle: String = "Saboteur",
    val mastermindTitle: String = "Mastermind",
    val chairTitle: String = "Chair",
    val coChairTitle: String = "Co-Chair",
    val builderPolicies: List<String> = listOf("Solar Grid Grant", "Free City Transit", "Public Library Wing", "Clean Harbor Park", "Community Bakery", "Evening Streetlights"),
    val saboteurPolicies: List<String> = listOf("Secret Toll Hike", "Hidden Fee Bylaw", "Closed-Door Vote", "Quiet Budget Cut", "Private Tower Deal", "Delayed Repair Order")
)

data class CouncilPlayer(
    val player: PlayerEntity,
    val role: CouncilRole,
    val isActiveInCouncil: Boolean = true,
    val investigated: Boolean = false
)

enum class SecretCouncilPhase {
    ROLE_REVEAL_PASS,
    NOMINATE_CO_CHAIR,
    COLLECT_VOTES,
    VOTE_RESULT,
    CHAIR_DISCARD_PASS,
    CHAIR_DISCARD_PICK,
    CO_CHAIR_ENACT_PASS,
    CO_CHAIR_ENACT_PICK,
    POLICY_ENACTED,
    EXECUTIVE_POWER,
    GAME_OVER
}

data class SecretCouncilSessionState(
    val groupName: String = "",
    val themeLabels: CouncilThemeLabels = CouncilThemeLabels(),
    val players: List<CouncilPlayer> = emptyList(),
    val rolePeekIndex: Int = 0,
    val rolePeekRevealed: Boolean = false,
    val chairIndex: Int = 0,
    val specialReturnChairIndex: Int? = null,
    val nominatedCoChairId: String? = null,
    val lastChairId: String? = null,
    val lastCoChairId: String? = null,
    val voteCursorIndex: Int = 0,
    val votesByPlayerId: Map<String, Boolean> = emptyMap(),
    val lastVotePassed: Boolean = false,
    val electionTracker: Int = 0, // 0..3 (at 3 -> Chaos top policy)
    val builderPoliciesEnacted: Int = 0, // max 5 -> Builders win
    val saboteurPoliciesEnacted: Int = 0, // max 6 -> Saboteurs win
    val drawPile: List<CouncilPolicy> = emptyList(),
    val discardPile: List<CouncilPolicy> = emptyList(),
    val hand3: List<CouncilPolicy> = emptyList(),
    val hand2: List<CouncilPolicy> = emptyList(),
    val vetoProposedByCoChair: Boolean = false,
    val vetoApprovedByChair: Boolean = false,
    val lastEnactedPolicy: CouncilPolicy? = null,
    val lastEnactedHeadline: String = "",
    val activePower: ExecutivePower = ExecutivePower.NONE,
    val powerResultText: String = "",
    val winningSide: String = "", // "BUILDERS" or "SABOTEURS"
    val winReason: String = "",
    val phase: SecretCouncilPhase = SecretCouncilPhase.ROLE_REVEAL_PASS
) {
    val activePlayers: List<CouncilPlayer> get() = players.filter { it.isActiveInCouncil }
    val currentChair: CouncilPlayer? get() = players.getOrNull(chairIndex)?.takeIf { it.isActiveInCouncil } ?: activePlayers.firstOrNull()
    val nominatedCoChair: CouncilPlayer? get() = players.find { it.player.id == nominatedCoChairId }
    val currentVoter: CouncilPlayer? get() = activePlayers.getOrNull(voteCursorIndex)
    val vetoUnlocked: Boolean get() = saboteurPoliciesEnacted >= 5
}

object SecretCouncilRules {
    fun buildThemeLabels(deck: PartyPackDeckFull?): CouncilThemeLabels {
        if (deck == null) return CouncilThemeLabels()
        fun firstKind(kind: String, fallback: String) =
            deck.items.firstOrNull { it.itemKind == kind }?.primaryText?.takeIf { it.isNotBlank() } ?: fallback

        val bPolicies = deck.items.filter { it.itemKind == "BUILDER_POLICY" }.map { it.primaryText }.ifEmpty {
            CouncilThemeLabels().builderPolicies
        }
        val sPolicies = deck.items.filter { it.itemKind == "SABOTEUR_POLICY" }.map { it.primaryText }.ifEmpty {
            CouncilThemeLabels().saboteurPolicies
        }
        return CouncilThemeLabels(
            builderTitle = firstKind("BUILDER_LABEL", "Builder"),
            saboteurTitle = firstKind("SABOTEUR_LABEL", "Saboteur"),
            mastermindTitle = firstKind("MASTERMIND_LABEL", "Mastermind"),
            chairTitle = firstKind("CHAIR_LABEL", "Chair"),
            coChairTitle = firstKind("CO_CHAIR_LABEL", "Co-Chair"),
            builderPolicies = bPolicies,
            saboteurPolicies = sPolicies
        )
    }

    fun roleDistributionFor(playerCount: Int): Pair<Int, Int> = when (playerCount) {
        5 -> 3 to 1 // 3 Builders, 1 Saboteur, 1 Mastermind
        6 -> 4 to 1
        7 -> 4 to 2
        8 -> 5 to 2
        9 -> 5 to 3
        else -> 6 to 3
    }

    fun buildShuffledDeck(random: Random = Random.Default): List<CouncilPolicy> =
        (List(6) { CouncilPolicy.BUILDER } + List(11) { CouncilPolicy.SABOTEUR }).shuffled(random)

    fun createSession(
        groupName: String,
        players: List<PlayerEntity>,
        deck: PartyPackDeckFull?,
        random: Random = Random.Default
    ): SecretCouncilSessionState {
        val count = players.size.coerceIn(5, 10)
        val trimmed = players.take(count)
        val (builders, saboteurs) = roleDistributionFor(trimmed.size)
        val roles = (List(builders) { CouncilRole.BUILDER } +
            List(saboteurs) { CouncilRole.SABOTEUR } +
            listOf(CouncilRole.MASTERMIND)).shuffled(random)

        val councilPlayers = trimmed.mapIndexed { i, p ->
            CouncilPlayer(player = p, role = roles[i])
        }
        return SecretCouncilSessionState(
            groupName = groupName,
            themeLabels = buildThemeLabels(deck),
            players = councilPlayers,
            drawPile = buildShuffledDeck(random),
            phase = SecretCouncilPhase.ROLE_REVEAL_PASS
        )
    }

    fun eligibleCoChairs(session: SecretCouncilSessionState): List<CouncilPlayer> {
        val chairId = session.currentChair?.player?.id
        val active = session.activePlayers
        val restrictLastChair = active.size > 5
        return active.filter { cp ->
            val id = cp.player.id
            id != chairId &&
                id != session.lastCoChairId &&
                (!restrictLastChair || id != session.lastChairId)
        }
    }

    fun submitVote(session: SecretCouncilSessionState, approve: Boolean): SecretCouncilSessionState {
        val voter = session.currentVoter ?: return session
        val updatedVotes = session.votesByPlayerId + (voter.player.id to approve)
        val nextIdx = session.voteCursorIndex + 1
        if (nextIdx < session.activePlayers.size) {
            return session.copy(
                votesByPlayerId = updatedVotes,
                voteCursorIndex = nextIdx
            )
        }
        val yesVotes = updatedVotes.values.count { it }
        val passed = yesVotes > session.activePlayers.size / 2
        return session.copy(
            votesByPlayerId = updatedVotes,
            lastVotePassed = passed,
            phase = SecretCouncilPhase.VOTE_RESULT
        )
    }

    fun resolveVoteResult(
        session: SecretCouncilSessionState,
        random: Random = Random.Default
    ): SecretCouncilSessionState {
        if (session.lastVotePassed) {
            val coChair = session.nominatedCoChair
            // Saboteur instant win: Mastermind elected Co-Chair after 3+ Saboteur policies enacted
            if (session.saboteurPoliciesEnacted >= 3 && coChair?.role == CouncilRole.MASTERMIND) {
                return session.copy(
                    winningSide = "SABOTEURS",
                    winReason = "${coChair.player.name} (${session.themeLabels.mastermindTitle}) became ${session.themeLabels.coChairTitle} after 3+ ${session.themeLabels.saboteurTitle} policies!",
                    phase = SecretCouncilPhase.GAME_OVER
                )
            }
            val (hand3, remainingDraw, remainingDiscard) = drawThree(session.drawPile, session.discardPile, random)
            return session.copy(
                electionTracker = 0,
                drawPile = remainingDraw,
                discardPile = remainingDiscard,
                hand3 = hand3,
                vetoProposedByCoChair = false,
                vetoApprovedByChair = false,
                phase = SecretCouncilPhase.CHAIR_DISCARD_PASS
            )
        }

        val nextTracker = session.electionTracker + 1
        if (nextTracker < 3) {
            return advanceChair(session.copy(electionTracker = nextTracker))
        }

        // Chaos top policy!
        val (topList, restDraw, restDiscard) = drawOne(session.drawPile, session.discardPile, random)
        val enacted = topList.first()
        return enactPolicy(
            session = session.copy(
                electionTracker = 0,
                drawPile = restDraw,
                discardPile = restDiscard,
                lastChairId = null,
                lastCoChairId = null
            ),
            policy = enacted,
            skipPower = true
        )
    }

    fun chairDiscard(session: SecretCouncilSessionState, discardIdx: Int): SecretCouncilSessionState {
        val chosen = session.hand3.getOrNull(discardIdx) ?: return session
        val remaining2 = session.hand3.filterIndexed { i, _ -> i != discardIdx }
        return session.copy(
            hand3 = emptyList(),
            hand2 = remaining2,
            discardPile = session.discardPile + chosen,
            phase = SecretCouncilPhase.CO_CHAIR_ENACT_PASS
        )
    }

    fun coChairEnact(session: SecretCouncilSessionState, keepIdx: Int): SecretCouncilSessionState {
        val enacted = session.hand2.getOrNull(keepIdx) ?: return session
        val discarded = session.hand2.filterIndexed { i, _ -> i != keepIdx }
        return enactPolicy(
            session = session.copy(
                hand2 = emptyList(),
                discardPile = session.discardPile + discarded,
                lastChairId = session.currentChair?.player?.id,
                lastCoChairId = session.nominatedCoChairId
            ),
            policy = enacted,
            skipPower = false
        )
    }

    fun proposeVeto(session: SecretCouncilSessionState): SecretCouncilSessionState {
        return session.copy(vetoProposedByCoChair = true)
    }

    fun resolveVeto(session: SecretCouncilSessionState, approved: Boolean): SecretCouncilSessionState {
        if (!approved) {
            return session.copy(vetoProposedByCoChair = false)
        }
        val discarded = session.hand2
        val nextTracker = session.electionTracker + 1
        val base = session.copy(
            hand2 = emptyList(),
            discardPile = session.discardPile + discarded,
            vetoProposedByCoChair = false,
            vetoApprovedByChair = true,
            lastChairId = session.currentChair?.player?.id,
            lastCoChairId = session.nominatedCoChairId
        )
        if (nextTracker >= 3) {
            val (topList, restDraw, restDiscard) = drawOne(base.drawPile, base.discardPile)
            return enactPolicy(
                base.copy(electionTracker = 0, drawPile = restDraw, discardPile = restDiscard),
                topList.first(),
                skipPower = true
            )
        }
        return advanceChair(base.copy(electionTracker = nextTracker))
    }

    private fun enactPolicy(
        session: SecretCouncilSessionState,
        policy: CouncilPolicy,
        skipPower: Boolean
    ): SecretCouncilSessionState {
        val builderCount = if (policy == CouncilPolicy.BUILDER) session.builderPoliciesEnacted + 1 else session.builderPoliciesEnacted
        val saboteurCount = if (policy == CouncilPolicy.SABOTEUR) session.saboteurPoliciesEnacted + 1 else session.saboteurPoliciesEnacted
        val headline = if (policy == CouncilPolicy.BUILDER) {
            session.themeLabels.builderPolicies[(builderCount - 1) % session.themeLabels.builderPolicies.size]
        } else {
            session.themeLabels.saboteurPolicies[(saboteurCount - 1) % session.themeLabels.saboteurPolicies.size]
        }

        if (builderCount >= 5) {
            return session.copy(
                builderPoliciesEnacted = builderCount,
                lastEnactedPolicy = policy,
                lastEnactedHeadline = headline,
                winningSide = "BUILDERS",
                winReason = "5 ${session.themeLabels.builderTitle} policies enacted!",
                phase = SecretCouncilPhase.GAME_OVER
            )
        }
        if (saboteurCount >= 6) {
            return session.copy(
                saboteurPoliciesEnacted = saboteurCount,
                lastEnactedPolicy = policy,
                lastEnactedHeadline = headline,
                winningSide = "SABOTEURS",
                winReason = "6 ${session.themeLabels.saboteurTitle} policies enacted!",
                phase = SecretCouncilPhase.GAME_OVER
            )
        }

        val power = if (!skipPower && policy == CouncilPolicy.SABOTEUR) {
            powerForTrack(session.players.size, saboteurCount)
        } else {
            ExecutivePower.NONE
        }

        return session.copy(
            builderPoliciesEnacted = builderCount,
            saboteurPoliciesEnacted = saboteurCount,
            lastEnactedPolicy = policy,
            lastEnactedHeadline = headline,
            activePower = power,
            powerResultText = "",
            phase = SecretCouncilPhase.POLICY_ENACTED
        )
    }

    fun powerForTrack(playerCount: Int, saboteurEnactedCount: Int): ExecutivePower = when (playerCount) {
        in 5..6 -> when (saboteurEnactedCount) {
            3 -> ExecutivePower.POLICY_PEEK
            4, 5 -> ExecutivePower.REMOVE_FROM_COUNCIL
            else -> ExecutivePower.NONE
        }
        in 7..8 -> when (saboteurEnactedCount) {
            2 -> ExecutivePower.INVESTIGATE_LOYALTY
            3 -> ExecutivePower.SPECIAL_ELECTION
            4, 5 -> ExecutivePower.REMOVE_FROM_COUNCIL
            else -> ExecutivePower.NONE
        }
        else -> when (saboteurEnactedCount) {
            1, 2 -> ExecutivePower.INVESTIGATE_LOYALTY
            3 -> ExecutivePower.SPECIAL_ELECTION
            4, 5 -> ExecutivePower.REMOVE_FROM_COUNCIL
            else -> ExecutivePower.NONE
        }
    }

    fun applyExecutivePowerTarget(
        session: SecretCouncilSessionState,
        targetPlayerId: String
    ): SecretCouncilSessionState {
        return when (session.activePower) {
            ExecutivePower.INVESTIGATE_LOYALTY -> {
                val target = session.players.find { it.player.id == targetPlayerId } ?: return session
                val loyalty = if (target.role == CouncilRole.BUILDER) {
                    session.themeLabels.builderTitle
                } else {
                    session.themeLabels.saboteurTitle
                }
                session.copy(
                    players = session.players.map {
                        if (it.player.id == targetPlayerId) it.copy(investigated = true) else it
                    },
                    powerResultText = "${target.player.name}'s membership card: $loyalty"
                )
            }
            ExecutivePower.SPECIAL_ELECTION -> {
                val targetIdx = session.players.indexOfFirst { it.player.id == targetPlayerId && it.isActiveInCouncil }
                if (targetIdx < 0) return session
                val normalNext = nextActiveChairIndex(session.players, session.chairIndex)
                session.copy(
                    chairIndex = targetIdx,
                    specialReturnChairIndex = normalNext,
                    nominatedCoChairId = null,
                    votesByPlayerId = emptyMap(),
                    voteCursorIndex = 0,
                    activePower = ExecutivePower.NONE,
                    phase = SecretCouncilPhase.NOMINATE_CO_CHAIR
                )
            }
            ExecutivePower.REMOVE_FROM_COUNCIL -> {
                val target = session.players.find { it.player.id == targetPlayerId } ?: return session
                val updatedPlayers = session.players.map {
                    if (it.player.id == targetPlayerId) it.copy(isActiveInCouncil = false) else it
                }
                if (target.role == CouncilRole.MASTERMIND) {
                    return session.copy(
                        players = updatedPlayers,
                        winningSide = "BUILDERS",
                        winReason = "${target.player.name} (${session.themeLabels.mastermindTitle}) was removed from the Council!",
                        phase = SecretCouncilPhase.GAME_OVER
                    )
                }
                advanceChair(
                    session.copy(
                        players = updatedPlayers,
                        activePower = ExecutivePower.NONE,
                        powerResultText = "${target.player.name} stepped down from the Council."
                    )
                )
            }
            else -> advanceChair(session.copy(activePower = ExecutivePower.NONE))
        }
    }

    fun advanceChair(session: SecretCouncilSessionState): SecretCouncilSessionState {
        val nextChairIdx = session.specialReturnChairIndex?.takeIf {
            session.players.getOrNull(it)?.isActiveInCouncil == true
        } ?: nextActiveChairIndex(session.players, session.chairIndex)
        return session.copy(
            chairIndex = nextChairIdx,
            specialReturnChairIndex = null,
            nominatedCoChairId = null,
            votesByPlayerId = emptyMap(),
            voteCursorIndex = 0,
            activePower = ExecutivePower.NONE,
            powerResultText = "",
            phase = SecretCouncilPhase.NOMINATE_CO_CHAIR
        )
    }

    private fun nextActiveChairIndex(players: List<CouncilPlayer>, currentIdx: Int): Int {
        if (players.isEmpty()) return 0
        for (offset in 1..players.size) {
            val candidate = (currentIdx + offset) % players.size
            if (players[candidate].isActiveInCouncil) return candidate
        }
        return 0
    }

    private fun drawThree(
        drawPile: List<CouncilPolicy>,
        discardPile: List<CouncilPolicy>,
        random: Random = Random.Default
    ): Triple<List<CouncilPolicy>, List<CouncilPolicy>, List<CouncilPolicy>> {
        var draw = drawPile
        var discard = discardPile
        if (draw.size < 3) {
            draw = (draw + discard).shuffled(random)
            discard = emptyList()
        }
        if (draw.size < 3) {
            draw = (draw + buildShuffledDeck(random))
        }
        return Triple(draw.take(3), draw.drop(3), discard)
    }

    private fun drawOne(
        drawPile: List<CouncilPolicy>,
        discardPile: List<CouncilPolicy>,
        random: Random = Random.Default
    ): Triple<List<CouncilPolicy>, List<CouncilPolicy>, List<CouncilPolicy>> {
        var draw = drawPile
        var discard = discardPile
        if (draw.isEmpty()) {
            draw = discard.shuffled(random)
            discard = emptyList()
        }
        if (draw.isEmpty()) draw = buildShuffledDeck(random)
        return Triple(draw.take(1), draw.drop(1), discard)
    }
}

// =====================================================================
// MODE 8: MYSTERY HEIST (Clean Non-Violent Detective Heist)
// =====================================================================

enum class HeistRole(val title: String) {
    LEAD_DETECTIVE("Lead Detective"),
    MASTER_THIEF("Master Thief"),
    ACCOMPLICE("Accomplice"),
    WITNESS("Eyewitness"),
    INVESTIGATOR("Investigator")
}

data class HeistPlayerState(
    val player: PlayerEntity,
    val role: HeistRole,
    val clueCards: List<String> = emptyList(),   // 4 cards
    val methodCards: List<String> = emptyList(), // 4 cards
    val hasBadge: Boolean = true
)

data class HeistConditionTile(
    val id: String,
    val title: String,
    val options: List<String>, // 6 options
    val chosenOptionIndex: Int? = null
)

enum class MysteryHeistPhase {
    NIGHT_ROLE_PASS,
    NIGHT_DETECTIVE_VIEW,
    NIGHT_THIEF_PICK,
    DETECTIVE_SET_TILES,
    INVESTIGATION_DISCUSSION,
    DETECTIVE_REPLACE_TILE,
    FINAL_WITNESS_STEAL,
    GAME_OVER
}

data class MysteryHeistSessionState(
    val groupName: String = "",
    val roundNumber: Int = 1, // 1..3
    val players: List<HeistPlayerState> = emptyList(),
    val nightCursorIndex: Int = 0,
    val secretClueCard: String = "",
    val secretMethodCard: String = "",
    val activeTiles: List<HeistConditionTile> = emptyList(), // 6 visible condition tiles
    val spareTilePool: List<HeistConditionTile> = emptyList(),
    val winningSide: String = "", // "DETECTIVES" or "THIEF"
    val winReason: String = "",
    val accusedByPlayerName: String = "",
    val phase: MysteryHeistPhase = MysteryHeistPhase.NIGHT_ROLE_PASS
) {
    val detective: HeistPlayerState? get() = players.find { it.role == HeistRole.LEAD_DETECTIVE }
    val thief: HeistPlayerState? get() = players.find { it.role == HeistRole.MASTER_THIEF }
    val accomplice: HeistPlayerState? get() = players.find { it.role == HeistRole.ACCOMPLICE }
    val witness: HeistPlayerState? get() = players.find { it.role == HeistRole.WITNESS }
    val suspects: List<HeistPlayerState> get() = players.filter { it.role != HeistRole.LEAD_DETECTIVE }
    val currentNightPlayer: HeistPlayerState? get() = players.getOrNull(nightCursorIndex)
    val badgesRemaining: Int get() = suspects.count { it.hasBadge }
}

object MysteryHeistRules {
    fun createSession(
        groupName: String,
        players: List<PlayerEntity>,
        detectivePlayerId: String?,
        includeAccomplice: Boolean,
        includeWitness: Boolean,
        deck: PartyPackDeckFull?,
        random: Random = Random.Default
    ): MysteryHeistSessionState {
        if (players.size < 4) return MysteryHeistSessionState(groupName = groupName)
        val detIdx = players.indexOfFirst { it.id == detectivePlayerId }.let { if (it >= 0) it else 0 }
        val detectiveEntity = players[detIdx]
        val otherPlayers = players.filterIndexed { i, _ -> i != detIdx }.shuffled(random)

        val enableAccomplice = includeAccomplice && players.size >= 6
        val enableWitness = includeWitness && players.size >= 6

        val items = deck?.items.orEmpty()
        val cluePool = items.filter { it.itemKind == "CLUE" }.map { it.primaryText }.ifEmpty {
            listOf(
                "Velvet Glove", "Golden Keycard", "Espresso Cup", "Blue Scarf",
                "Museum Map", "Pocket Watch", "Paint Brush", "Yellow Umbrella",
                "Library Stamp", "Silver Coin", "Red Ticket", "Headphones",
                "Sketchbook", "Green Apple", "Compass", "Wool Hat",
                "Postcard", "Brass Whistle", "Chess Pawn", "Keychain"
            )
        }.shuffled(random)

        val methodPool = items.filter { it.itemKind == "METHOD" }.map { it.primaryText }.ifEmpty {
            listOf(
                "Grappling Rope", "Suction Cup", "Master Key", "Smoke Capsule",
                "Vent Crawl", "Decoy Alarm", "Disguise Kit", "Magnet Trick",
                "Secret Passage", "Ladder Swap", "Camera Loop", "Laser Mirror",
                "Night Vision", "Lockpick Set", "Laundry Cart", "Rooftop Zip"
            )
        }.shuffled(random)

        val tileItems = items.filter { it.itemKind == "TILE" }
        val builtTiles = if (tileItems.isNotEmpty()) {
            tileItems.map { item ->
                HeistConditionTile(
                    id = item.id,
                    title = item.primaryText,
                    options = item.secondaryText.split("|").map { it.trim() }.filter { it.isNotBlank() }.take(6)
                )
            }
        } else {
            listOf(
                HeistConditionTile("t1", "Location", listOf("Main Gallery", "Roof Skylight", "Basement Vault", "Gift Shop", "Sculpture Hall", "Ticket Booth")),
                HeistConditionTile("t2", "Motive", listOf("Fame", "Collectible", "Curiosity", "Challenge", "Rivalry", "Cover-Up")),
                HeistConditionTile("t3", "Time of Heist", listOf("Dawn", "Morning Tour", "Noon Rush", "Afternoon", "Closing Hour", "Midnight")),
                HeistConditionTile("t4", "Evidence Material", listOf("Paper", "Fabric", "Metal", "Ceramic", "Wood", "Glass")),
                HeistConditionTile("t5", "Escape Route", listOf("Elevator", "Stairwell", "Delivery Dock", "Skylight", "Service Vent", "Garden Gate")),
                HeistConditionTile("t6", "Color Noticed", listOf("Red", "Blue", "Gold", "Green", "Black", "White")),
                HeistConditionTile("t7", "Trace Left", listOf("Dusty Print", "Smudge", "Thread", "Scratch", "Wrapper", "Drip"))
            )
        }

        val locationTile = builtTiles.find { it.title.equals("Location", ignoreCase = true) } ?: builtTiles.first()
        val motiveTile = builtTiles.find { it.title.equals("Motive", ignoreCase = true) } ?: builtTiles.getOrElse(1) { builtTiles.first() }
        val otherTiles = builtTiles.filter { it.id != locationTile.id && it.id != motiveTile.id }.shuffled(random)
        val initialTiles = listOf(locationTile, motiveTile) + otherTiles.take(4)
        val spareTiles = otherTiles.drop(4)

        val assignedRoles = MutableList(otherPlayers.size) { HeistRole.INVESTIGATOR }
        assignedRoles[0] = HeistRole.MASTER_THIEF
        var cursor = 1
        if (enableAccomplice && cursor < assignedRoles.size) {
            assignedRoles[cursor++] = HeistRole.ACCOMPLICE
        }
        if (enableWitness && cursor < assignedRoles.size) {
            assignedRoles[cursor++] = HeistRole.WITNESS
        }

        val suspectStates = otherPlayers.mapIndexed { i, p ->
            val startIdx = (i * 4)
            val pClues = List(4) { k -> cluePool[(startIdx + k) % cluePool.size] }
            val pMethods = List(4) { k -> methodPool[(startIdx + k) % methodPool.size] }
            HeistPlayerState(
                player = p,
                role = assignedRoles[i],
                clueCards = pClues,
                methodCards = pMethods,
                hasBadge = true
            )
        }

        val detectiveState = HeistPlayerState(
            player = detectiveEntity,
            role = HeistRole.LEAD_DETECTIVE,
            hasBadge = false
        )

        // Put Master Thief first and Lead Detective last so Thief picks secret Clue+Method before Detective inspects everything
        val orderedNight = suspectStates.sortedBy { if (it.role == HeistRole.MASTER_THIEF) 0 else 1 } + detectiveState

        return MysteryHeistSessionState(
            groupName = groupName,
            roundNumber = 1,
            players = orderedNight,
            nightCursorIndex = 0,
            activeTiles = initialTiles,
            spareTilePool = spareTiles,
            phase = MysteryHeistPhase.NIGHT_ROLE_PASS
        )
    }

    fun selectThiefSolution(
        session: MysteryHeistSessionState,
        clue: String,
        method: String
    ): MysteryHeistSessionState {
        val next = session.copy(
            secretClueCard = clue,
            secretMethodCard = method
        )
        return advanceNightCursor(next)
    }

    fun advanceNightCursor(session: MysteryHeistSessionState): MysteryHeistSessionState {
        val nextIdx = session.nightCursorIndex + 1
        return if (nextIdx < session.players.size) {
            session.copy(
                nightCursorIndex = nextIdx,
                phase = MysteryHeistPhase.NIGHT_ROLE_PASS
            )
        } else {
            session.copy(phase = MysteryHeistPhase.DETECTIVE_SET_TILES)
        }
    }

    fun setTileMarker(
        session: MysteryHeistSessionState,
        tileId: String,
        optionIndex: Int
    ): MysteryHeistSessionState {
        return session.copy(
            activeTiles = session.activeTiles.map {
                if (it.id == tileId) it.copy(chosenOptionIndex = optionIndex) else it
            }
        )
    }

    fun replaceTileWithSpare(
        session: MysteryHeistSessionState,
        tileIdToReplace: String,
        chosenOptionIndex: Int
    ): MysteryHeistSessionState {
        val spare = session.spareTilePool.firstOrNull() ?: return session.copy(phase = MysteryHeistPhase.INVESTIGATION_DISCUSSION)
        val markedSpare = spare.copy(chosenOptionIndex = chosenOptionIndex)
        val updatedTiles = session.activeTiles.map {
            if (it.id == tileIdToReplace) markedSpare else it
        }
        return session.copy(
            activeTiles = updatedTiles,
            spareTilePool = session.spareTilePool.drop(1),
            phase = MysteryHeistPhase.INVESTIGATION_DISCUSSION
        )
    }

    fun submitAccusation(
        session: MysteryHeistSessionState,
        accuserPlayerId: String,
        accusedSuspectId: String,
        clueGuess: String,
        methodGuess: String
    ): MysteryHeistSessionState {
        val accuser = session.players.find { it.player.id == accuserPlayerId } ?: return session
        if (!accuser.hasBadge) return session

        val updatedPlayers = session.players.map {
            if (it.player.id == accuserPlayerId) it.copy(hasBadge = false) else it
        }
        val thief = session.thief
        val solved = thief?.player?.id == accusedSuspectId &&
            clueGuess == session.secretClueCard &&
            methodGuess == session.secretMethodCard

        if (solved) {
            return if (session.witness != null) {
                session.copy(
                    players = updatedPlayers,
                    accusedByPlayerName = accuser.player.name,
                    phase = MysteryHeistPhase.FINAL_WITNESS_STEAL
                )
            } else {
                session.copy(
                    players = updatedPlayers,
                    winningSide = "DETECTIVES",
                    winReason = "${accuser.player.name} cracked the heist! (${thief.player.name}: $clueGuess + $methodGuess)",
                    phase = MysteryHeistPhase.GAME_OVER
                )
            }
        }

        val badgesLeft = updatedPlayers.count { it.role != HeistRole.LEAD_DETECTIVE && it.hasBadge }
        return if (badgesLeft == 0) {
            session.copy(
                players = updatedPlayers,
                winningSide = "THIEF",
                winReason = "All investigator badges were spent! ${thief?.player?.name ?: "The Thief"} escaped with ${session.secretClueCard} & ${session.secretMethodCard}.",
                phase = MysteryHeistPhase.GAME_OVER
            )
        } else {
            session.copy(players = updatedPlayers)
        }
    }

    fun resolveWitnessGuess(
        session: MysteryHeistSessionState,
        guessedPlayerId: String
    ): MysteryHeistSessionState {
        val witness = session.witness
        val caughtWitness = witness?.player?.id == guessedPlayerId
        return if (caughtWitness) {
            session.copy(
                winningSide = "THIEF",
                winReason = "The heist was solved, but Master Thief spotted Eyewitness ${witness.player.name} to steal victory!",
                phase = MysteryHeistPhase.GAME_OVER
            )
        } else {
            session.copy(
                winningSide = "DETECTIVES",
                winReason = "Case closed! ${session.accusedByPlayerName} solved the heist and the Eyewitness stayed hidden!",
                phase = MysteryHeistPhase.GAME_OVER
            )
        }
    }

    fun advanceToNextRound(session: MysteryHeistSessionState): MysteryHeistSessionState {
        if (session.roundNumber >= 3) {
            val thief = session.thief
            return session.copy(
                winningSide = "THIEF",
                winReason = "3 rounds ended without solving the heist! ${thief?.player?.name ?: "The Thief"} got away!",
                phase = MysteryHeistPhase.GAME_OVER
            )
        }
        return session.copy(
            roundNumber = session.roundNumber + 1,
            phase = if (session.spareTilePool.isNotEmpty()) {
                MysteryHeistPhase.DETECTIVE_REPLACE_TILE
            } else {
                MysteryHeistPhase.INVESTIGATION_DISCUSSION
            }
        )
    }
}

// =====================================================================
// MODE 9: SO CLOVER! (2x2 Word Association Board)
// =====================================================================

data class CloverCard(
    val id: String,
    val words: List<String>, // [0=Top, 1=Right, 2=Bottom, 3=Left] in default rotation 0
    val rotationSteps: Int = 0 // 0..3 clockwise 90° steps
) {
    // Word currently sitting at edgeIndex (0=Top, 1=Right, 2=Bottom, 3=Left) after rotationSteps
    fun wordAtEdge(edgeIndex: Int): String {
        val norm = ((edgeIndex - rotationSteps) % 4 + 4) % 4
        return words.getOrElse(norm) { "" }
    }
}

enum class SoCloverPhase {
    CLUE_WRITER_PASS,
    ENTER_CLUES,
    TEAM_SOLVE,
    ATTEMPT_TWO,
    ROUND_RESULT
}

data class SoCloverSessionState(
    val groupName: String = "",
    val players: List<PlayerEntity> = emptyList(),
    val activeWriterIndex: Int = 0,
    val roundNumber: Int = 1,
    val totalScore: Int = 0,
    val targetCards: List<CloverCard> = emptyList(), // 4 solution cards [TL=0, TR=1, BL=2, BR=3]
    val targetRotations: List<Int> = listOf(0, 0, 0, 0),
    val trayCards: List<CloverCard> = emptyList(), // 5 cards (4 solution + 1 decoy) with randomized display rotations
    val clues: List<String> = listOf("", "", "", ""), // [0=Top, 1=Right, 2=Bottom, 3=Left]
    val placedSlotCardIds: List<String?> = listOf(null, null, null, null), // [TL=0, TR=1, BL=2, BR=3]
    val placedSlotRotations: List<Int> = listOf(0, 0, 0, 0),
    val lockedCorrectSlots: Set<Int> = emptySet(),
    val selectedTrayCardId: String? = null,
    val lastRoundPoints: Int = 0,
    val phase: SoCloverPhase = SoCloverPhase.CLUE_WRITER_PASS
) {
    val activeWriter: PlayerEntity? get() = players.getOrNull(activeWriterIndex)

    fun edgeWordPairForClueSide(side: Int): Pair<String, String> {
        val c0 = targetCards.getOrNull(0)
        val c1 = targetCards.getOrNull(1)
        val c2 = targetCards.getOrNull(2)
        val c3 = targetCards.getOrNull(3)
        return when (side) {
            0 -> (c0?.wordAtEdge(0) ?: "") to (c1?.wordAtEdge(0) ?: "") // TOP: TL.top & TR.top
            1 -> (c1?.wordAtEdge(1) ?: "") to (c3?.wordAtEdge(1) ?: "") // RIGHT: TR.right & BR.right
            2 -> (c2?.wordAtEdge(2) ?: "") to (c3?.wordAtEdge(2) ?: "") // BOTTOM: BL.bottom & BR.bottom
            else -> (c0?.wordAtEdge(3) ?: "") to (c2?.wordAtEdge(3) ?: "") // LEFT: TL.left & BL.left
        }
    }
}

object SoCloverRules {
    fun createRound(
        groupName: String,
        players: List<PlayerEntity>,
        writerIndex: Int,
        roundNumber: Int,
        totalScore: Int,
        wordPool: List<String>,
        random: Random = Random.Default
    ): SoCloverSessionState {
        val fallback = listOf(
            "Ocean", "Crown", "Spark", "Apple", "Shadow", "Bridge", "Rocket", "Honey",
            "Clock", "Tiger", "Snow", "Mirror", "Island", "Music", "Silver", "Forest",
            "Camera", "Flame", "Paper", "Anchor", "Cloud", "Diamond", "Garden", "Storm"
        )
        val expandedPool = (wordPool + fallback).distinct().shuffled(random)
        val fiveCards = List(5) { cardIdx ->
            val words = List(4) { wIdx -> expandedPool[(cardIdx * 4 + wIdx) % expandedPool.size] }
            val startRot = random.nextInt(4)
            CloverCard(
                id = "clover_c_${roundNumber}_$cardIdx",
                words = words,
                rotationSteps = startRot
            )
        }
        val targetCards = fiveCards.take(4)
        val targetRotations = targetCards.map { it.rotationSteps }

        // Scramble order and randomize display rotations for solve phase
        val trayCards = fiveCards.shuffled(random).map { card ->
            card.copy(rotationSteps = random.nextInt(4))
        }

        return SoCloverSessionState(
            groupName = groupName,
            players = players,
            activeWriterIndex = if (players.isEmpty()) 0 else writerIndex % players.size,
            roundNumber = roundNumber,
            totalScore = totalScore,
            targetCards = targetCards,
            targetRotations = targetRotations,
            trayCards = trayCards,
            phase = SoCloverPhase.CLUE_WRITER_PASS
        )
    }

    fun submitClues(session: SoCloverSessionState, clues: List<String>): SoCloverSessionState {
        val labels = listOf("Top", "Right", "Bottom", "Left")
        val cleaned = List(4) { i -> clues.getOrNull(i)?.trim()?.ifBlank { labels[i] } ?: labels[i] }
        return session.copy(
            clues = cleaned,
            placedSlotCardIds = listOf(null, null, null, null),
            placedSlotRotations = listOf(0, 0, 0, 0),
            lockedCorrectSlots = emptySet(),
            selectedTrayCardId = null,
            phase = SoCloverPhase.TEAM_SOLVE
        )
    }

    fun placeSelectedCardAtSlot(session: SoCloverSessionState, slotIdx: Int): SoCloverSessionState {
        if (slotIdx in session.lockedCorrectSlots) return session
        val cardId = session.selectedTrayCardId
        if (cardId == null) {
            // Tapping an occupied unlocked slot returns its card to the tray
            val existingId = session.placedSlotCardIds[slotIdx] ?: return session
            val updatedIds = session.placedSlotCardIds.toMutableList().apply { this[slotIdx] = null }
            return session.copy(placedSlotCardIds = updatedIds, selectedTrayCardId = existingId)
        }
        val card = session.trayCards.find { it.id == cardId } ?: return session
        val updatedIds = session.placedSlotCardIds.toMutableList()
        val updatedRots = session.placedSlotRotations.toMutableList()
        // Remove card from any previous unlocked slot
        for (i in 0..3) {
            if (i !in session.lockedCorrectSlots && updatedIds[i] == cardId) {
                updatedIds[i] = null
            }
        }
        updatedIds[slotIdx] = cardId
        updatedRots[slotIdx] = card.rotationSteps
        return session.copy(
            placedSlotCardIds = updatedIds,
            placedSlotRotations = updatedRots,
            selectedTrayCardId = null
        )
    }

    fun rotateSlotCard(session: SoCloverSessionState, slotIdx: Int): SoCloverSessionState {
        if (slotIdx in session.lockedCorrectSlots) return session
        if (session.placedSlotCardIds[slotIdx] == null) return session
        val updatedRots = session.placedSlotRotations.toMutableList()
        updatedRots[slotIdx] = (updatedRots[slotIdx] + 1) % 4
        return session.copy(placedSlotRotations = updatedRots)
    }

    fun checkSolution(session: SoCloverSessionState): SoCloverSessionState {
        val correctSlots = (0..3).filter { idx ->
            val target = session.targetCards.getOrNull(idx)
            val placedId = session.placedSlotCardIds.getOrNull(idx)
            val placedRot = session.placedSlotRotations.getOrNull(idx)
            target != null && placedId == target.id && placedRot == target.rotationSteps
        }.toSet()

        return if (session.phase == SoCloverPhase.TEAM_SOLVE) {
            if (correctSlots.size == 4) {
                session.copy(
                    lockedCorrectSlots = correctSlots,
                    lastRoundPoints = 6,
                    totalScore = session.totalScore + 6,
                    phase = SoCloverPhase.ROUND_RESULT
                )
            } else {
                // Keep green locked cards, clear incorrect unlocked slots back to tray
                val keptIds = session.placedSlotCardIds.mapIndexed { i, id ->
                    if (i in correctSlots) id else null
                }
                session.copy(
                    placedSlotCardIds = keptIds,
                    lockedCorrectSlots = correctSlots,
                    selectedTrayCardId = null,
                    phase = SoCloverPhase.ATTEMPT_TWO
                )
            }
        } else {
            val pts = correctSlots.size
            session.copy(
                lockedCorrectSlots = correctSlots,
                lastRoundPoints = pts,
                totalScore = session.totalScore + pts,
                phase = SoCloverPhase.ROUND_RESULT
            )
        }
    }
}

// =====================================================================
// MODE 10: DEEP TALKS (Progressive Conversation, Comfort & Connection)
// =====================================================================

enum class DeepTalksLevel(
    val number: Int,
    val title: String,
    val subtitle: String,
    val itemKind: String
) {
    LEVEL_1(1, "Warm Up", "Light & fun icebreakers", "LEVEL_1"),
    LEVEL_2(2, "Real Talk", "Stories, values & dreams", "LEVEL_2"),
    LEVEL_3(3, "Comfort & Gratitude", "Uplifting appreciation", "LEVEL_3");

    fun nextOrNull(): DeepTalksLevel? = when (this) {
        LEVEL_1 -> LEVEL_2
        LEVEL_2 -> LEVEL_3
        LEVEL_3 -> null
    }
}

enum class DeepTalksPlayMode(val label: String, val shortHint: String) {
    STEP_UP("Step Up (1→3)", "Start light & tap LEVEL UP anytime"),
    SINGLE_LEVEL("Single Level", "Stay in your chosen depth"),
    SHUFFLE_ALL("Shuffle All", "Mix all levels & wildcards")
}

data class DeepTalksCardItem(
    val id: String,
    val primaryText: String,
    val secondaryText: String = "",
    val level: DeepTalksLevel? = DeepTalksLevel.LEVEL_1,
    val isWildcard: Boolean = false,
    val categoryName: String = ""
)

data class DeepTalksSessionState(
    val groupName: String = "",
    val players: List<PlayerEntity> = emptyList(),
    val currentSpeakerIndex: Int = 0,
    val playMode: DeepTalksPlayMode = DeepTalksPlayMode.STEP_UP,
    val activeLevel: DeepTalksLevel = DeepTalksLevel.LEVEL_1,
    val includeWildcards: Boolean = true,
    val level1Pool: List<DeepTalksCardItem> = emptyList(),
    val level2Pool: List<DeepTalksCardItem> = emptyList(),
    val level3Pool: List<DeepTalksCardItem> = emptyList(),
    val wildcardPool: List<DeepTalksCardItem> = emptyList(),
    val allShufflePool: List<DeepTalksCardItem> = emptyList(),
    val level1Index: Int = 0,
    val level2Index: Int = 0,
    val level3Index: Int = 0,
    val wildcardIndex: Int = 0,
    val allShuffleIndex: Int = 0,
    val cardsDrawnInCurrentLevel: Int = 0,
    val totalCardsPlayed: Int = 0,
    val totalCardsSkipped: Int = 0,
    val turnNumber: Int = 1,
    val currentCard: DeepTalksCardItem? = null,
    val followUpRevealed: Boolean = false,
    val flipTrigger: Int = 0
) {
    val currentSpeaker: PlayerEntity? get() = players.getOrNull(currentSpeakerIndex)
    val canLevelUp: Boolean get() = playMode == DeepTalksPlayMode.STEP_UP && activeLevel != DeepTalksLevel.LEVEL_3
}

object DeepTalksRules {
    private fun fallbackCards(): List<DeepTalksCardItem> = listOf(
        DeepTalksCardItem("fb_l1_1", "What small everyday detail instantly puts you in a better mood?", level = DeepTalksLevel.LEVEL_1, categoryName = "Warm Up"),
        DeepTalksCardItem("fb_l1_2", "What comfort food feels like a warm hug after a long week?", level = DeepTalksLevel.LEVEL_1, categoryName = "Warm Up"),
        DeepTalksCardItem("fb_l2_1", "What season of life taught you the most about patience?", level = DeepTalksLevel.LEVEL_2, categoryName = "Real Talk"),
        DeepTalksCardItem("fb_l2_2", "What makes a friendship feel safe, honest, and effortless to you?", level = DeepTalksLevel.LEVEL_2, categoryName = "Real Talk"),
        DeepTalksCardItem("fb_l3_1", "Tell the person to your right one specific quality you deeply appreciate about them.", level = DeepTalksLevel.LEVEL_3, categoryName = "Comfort & Gratitude"),
        DeepTalksCardItem("fb_l3_2", "What is one blessing in your life today that you once hoped and waited for?", level = DeepTalksLevel.LEVEL_3, categoryName = "Comfort & Gratitude"),
        DeepTalksCardItem("fb_wc_1", "TWO-WORD CHECK-IN: Everyone shares just two words describing how their heart feels tonight.", secondaryText = "Wildcard • Everyone Answers", level = null, isWildcard = true, categoryName = "Wildcards")
    )

    fun mapItemsToCards(
        items: List<com.example.data.PartyPackItemEntity>,
        categoryNamesById: Map<String, String>
    ): List<DeepTalksCardItem> {
        return items.mapNotNull { item ->
            val prompt = item.primaryText.trim()
            if (prompt.isEmpty()) return@mapNotNull null
            val kindUpper = item.itemKind.trim().uppercase()
            val isWild = kindUpper == "WILDCARD"
            val level = when (kindUpper) {
                "LEVEL_2" -> DeepTalksLevel.LEVEL_2
                "LEVEL_3" -> DeepTalksLevel.LEVEL_3
                "WILDCARD" -> null
                else -> DeepTalksLevel.LEVEL_1
            }
            DeepTalksCardItem(
                id = item.id,
                primaryText = prompt,
                secondaryText = item.secondaryText.trim(),
                level = level,
                isWildcard = isWild,
                categoryName = categoryNamesById[item.categoryId] ?: (level?.title ?: "Wildcard")
            )
        }
    }

    fun createSession(
        groupName: String,
        players: List<PlayerEntity>,
        startingPlayerId: String?,
        playMode: DeepTalksPlayMode,
        startLevel: DeepTalksLevel,
        includeWildcards: Boolean,
        items: List<com.example.data.PartyPackItemEntity>,
        categoryNamesById: Map<String, String>,
        random: Random = Random.Default
    ): DeepTalksSessionState {
        val mapped = mapItemsToCards(items, categoryNamesById).ifEmpty { fallbackCards() }
        val fallbacks = fallbackCards()

        val l1 = mapped.filter { !it.isWildcard && it.level == DeepTalksLevel.LEVEL_1 }
            .ifEmpty { fallbacks.filter { it.level == DeepTalksLevel.LEVEL_1 } }
            .shuffled(random)
        val l2 = mapped.filter { !it.isWildcard && it.level == DeepTalksLevel.LEVEL_2 }
            .ifEmpty { fallbacks.filter { it.level == DeepTalksLevel.LEVEL_2 } }
            .shuffled(random)
        val l3 = mapped.filter { !it.isWildcard && it.level == DeepTalksLevel.LEVEL_3 }
            .ifEmpty { fallbacks.filter { it.level == DeepTalksLevel.LEVEL_3 } }
            .shuffled(random)
        val wild = mapped.filter { it.isWildcard }
            .ifEmpty { fallbacks.filter { it.isWildcard } }
            .shuffled(random)

        val allMixed = (mapped.filter { includeWildcards || !it.isWildcard }.ifEmpty { mapped }).shuffled(random)
        val startIdx = players.indexOfFirst { it.id == startingPlayerId }.takeIf { it >= 0 } ?: 0

        val base = DeepTalksSessionState(
            groupName = groupName,
            players = players,
            currentSpeakerIndex = startIdx,
            playMode = playMode,
            activeLevel = startLevel,
            includeWildcards = includeWildcards,
            level1Pool = l1,
            level2Pool = l2,
            level3Pool = l3,
            wildcardPool = wild,
            allShufflePool = allMixed,
            turnNumber = 1
        )
        return dealCardFromCurrentSetup(base, random)
    }

    fun drawNextCard(
        session: DeepTalksSessionState,
        skipped: Boolean,
        random: Random = Random.Default
    ): DeepTalksSessionState {
        val nextSpeaker = if (session.players.isNotEmpty()) {
            (session.currentSpeakerIndex + 1) % session.players.size
        } else 0
        val updatedCounts = session.copy(
            currentSpeakerIndex = nextSpeaker,
            totalCardsPlayed = if (skipped) session.totalCardsPlayed else session.totalCardsPlayed + 1,
            totalCardsSkipped = if (skipped) session.totalCardsSkipped + 1 else session.totalCardsSkipped,
            turnNumber = session.turnNumber + 1,
            followUpRevealed = false,
            flipTrigger = session.flipTrigger + 1
        )
        return dealCardFromCurrentSetup(updatedCounts, random)
    }

    fun levelUp(
        session: DeepTalksSessionState,
        random: Random = Random.Default
    ): DeepTalksSessionState {
        val nextLevel = session.activeLevel.nextOrNull() ?: return session
        val nextSpeaker = if (session.players.isNotEmpty()) {
            (session.currentSpeakerIndex + 1) % session.players.size
        } else 0
        val leveled = session.copy(
            activeLevel = nextLevel,
            currentSpeakerIndex = nextSpeaker,
            cardsDrawnInCurrentLevel = 0,
            totalCardsPlayed = session.totalCardsPlayed + 1,
            turnNumber = session.turnNumber + 1,
            followUpRevealed = false,
            flipTrigger = session.flipTrigger + 1
        )
        return dealCardFromCurrentSetup(leveled, random)
    }

    fun selectLevel(
        session: DeepTalksSessionState,
        level: DeepTalksLevel,
        random: Random = Random.Default
    ): DeepTalksSessionState {
        val updated = session.copy(
            activeLevel = level,
            cardsDrawnInCurrentLevel = 0,
            followUpRevealed = false,
            flipTrigger = session.flipTrigger + 1
        )
        return dealCardFromCurrentSetup(updated, random)
    }

    private fun dealCardFromCurrentSetup(
        session: DeepTalksSessionState,
        random: Random
    ): DeepTalksSessionState {
        if (session.playMode == DeepTalksPlayMode.SHUFFLE_ALL && session.allShufflePool.isNotEmpty()) {
            val idx = session.allShuffleIndex % session.allShufflePool.size
            val card = session.allShufflePool[idx]
            val wrap = idx == session.allShufflePool.lastIndex && session.allShufflePool.size > 1
            val nextPool = if (wrap) session.allShufflePool.shuffled(random) else session.allShufflePool
            val nextIdx = if (idx == session.allShufflePool.lastIndex) 0 else session.allShuffleIndex + 1
            return session.copy(
                currentCard = card,
                allShufflePool = nextPool,
                allShuffleIndex = nextIdx
            )
        }

        val shouldDealWildcard = session.includeWildcards &&
            session.wildcardPool.isNotEmpty() &&
            session.cardsDrawnInCurrentLevel > 0 &&
            session.cardsDrawnInCurrentLevel % 4 == 0 &&
            session.currentCard?.isWildcard != true

        if (shouldDealWildcard) {
            val idx = session.wildcardIndex % session.wildcardPool.size
            val card = session.wildcardPool[idx]
            val wrap = idx == session.wildcardPool.lastIndex && session.wildcardPool.size > 1
            val nextPool = if (wrap) session.wildcardPool.shuffled(random) else session.wildcardPool
            val nextIdx = if (idx == session.wildcardPool.lastIndex) 0 else session.wildcardIndex + 1
            return session.copy(
                currentCard = card,
                wildcardPool = nextPool,
                wildcardIndex = nextIdx,
                cardsDrawnInCurrentLevel = session.cardsDrawnInCurrentLevel + 1
            )
        }

        return when (session.activeLevel) {
            DeepTalksLevel.LEVEL_1 -> {
                val pool = session.level1Pool
                if (pool.isEmpty()) return session
                val idx = session.level1Index % pool.size
                val card = pool[idx]
                val nextPool = if (idx == pool.lastIndex && pool.size > 1) pool.shuffled(random) else pool
                val nextIdx = if (idx == pool.lastIndex) 0 else session.level1Index + 1
                session.copy(
                    currentCard = card,
                    level1Pool = nextPool,
                    level1Index = nextIdx,
                    cardsDrawnInCurrentLevel = session.cardsDrawnInCurrentLevel + 1
                )
            }
            DeepTalksLevel.LEVEL_2 -> {
                val pool = session.level2Pool
                if (pool.isEmpty()) return session
                val idx = session.level2Index % pool.size
                val card = pool[idx]
                val nextPool = if (idx == pool.lastIndex && pool.size > 1) pool.shuffled(random) else pool
                val nextIdx = if (idx == pool.lastIndex) 0 else session.level2Index + 1
                session.copy(
                    currentCard = card,
                    level2Pool = nextPool,
                    level2Index = nextIdx,
                    cardsDrawnInCurrentLevel = session.cardsDrawnInCurrentLevel + 1
                )
            }
            DeepTalksLevel.LEVEL_3 -> {
                val pool = session.level3Pool
                if (pool.isEmpty()) return session
                val idx = session.level3Index % pool.size
                val card = pool[idx]
                val nextPool = if (idx == pool.lastIndex && pool.size > 1) pool.shuffled(random) else pool
                val nextIdx = if (idx == pool.lastIndex) 0 else session.level3Index + 1
                session.copy(
                    currentCard = card,
                    level3Pool = nextPool,
                    level3Index = nextIdx,
                    cardsDrawnInCurrentLevel = session.cardsDrawnInCurrentLevel + 1
                )
            }
        }
    }
}

