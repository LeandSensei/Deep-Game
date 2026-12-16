package com.example.multiplayer

import com.example.viewmodel.CodenamesPhase
import com.example.viewmodel.CodenamesSessionState
import com.example.viewmodel.ComedyGodPhase
import com.example.viewmodel.ComedyGodSessionState
import com.example.viewmodel.CouncilPolicy
import com.example.viewmodel.CouncilRole
import com.example.viewmodel.DecryptoPhase
import com.example.viewmodel.DecryptoSessionState
import com.example.viewmodel.DecryptoTeam
import com.example.viewmodel.DeepTalksSessionState
import com.example.viewmodel.DrawStroke
import com.example.viewmodel.HeistRole
import com.example.viewmodel.HugotPhase
import com.example.viewmodel.HugotSessionState
import com.example.viewmodel.InsiderPhase
import com.example.viewmodel.InsiderRole
import com.example.viewmodel.InsiderSessionState
import com.example.viewmodel.JustOnePhase
import com.example.viewmodel.JustOneSessionState
import com.example.viewmodel.MainGameMode
import com.example.viewmodel.MonikersPhase
import com.example.viewmodel.MonikersSessionState
import com.example.viewmodel.MostLikelyPhase
import com.example.viewmodel.MostLikelyToSessionState
import com.example.viewmodel.MysteryHeistPhase
import com.example.viewmodel.MysteryHeistSessionState
import com.example.viewmodel.SecretCouncilPhase
import com.example.viewmodel.SecretCouncilSessionState
import com.example.viewmodel.SoCloverPhase
import com.example.viewmodel.SoCloverSessionState
import com.example.viewmodel.TelestrationPhase
import com.example.viewmodel.TelestrationStepType
import com.example.viewmodel.TelestrationsSessionState
import com.example.viewmodel.TodPhase
import com.example.viewmodel.TodSessionState
import com.example.viewmodel.WavePhase
import com.example.viewmodel.WavelengthSessionState
import kotlin.math.roundToInt

data class MultiPhoneProjectionBundle(
    val publicState: Map<String, Any>,
    val privateByUid: Map<String, Map<String, Any>>
)

/**
 * Pure projection engine that splits authoritative Host game state into:
 * 1) a shared public board Map (zero secret roles, secret words, or hidden clues)
 * 2) per-player private Maps strictly scoped to each player's UID.
 */
object MultiPhoneProjectionEngine {

    fun projectJustOne(
        session: JustOneSessionState,
        allUids: List<String>
    ): MultiPhoneProjectionBundle {
        val guesserId = session.currentGuesser?.id.orEmpty()
        val isReviewOrLater = session.phase in listOf(
            JustOnePhase.REVIEW_CLUES,
            JustOnePhase.GUESSER_INPUT,
            JustOnePhase.ROUND_RESULT
        )
        val canShowCluesToAll = session.phase in listOf(
            JustOnePhase.GUESSER_INPUT,
            JustOnePhase.ROUND_RESULT
        )
        val publicClues = when {
            canShowCluesToAll -> session.clues.filter { !it.isCanceled }.map { c ->
                mapOf(
                    "playerId" to c.playerId,
                    "playerName" to c.playerName,
                    "clueText" to c.clueText,
                    "isCanceled" to false
                )
            }
            session.phase == JustOnePhase.REVIEW_CLUES -> session.clues.map { c ->
                mapOf(
                    "playerId" to c.playerId,
                    "playerName" to c.playerName,
                    "clueText" to c.clueText,
                    "isCanceled" to c.isCanceled
                )
            }
            else -> emptyList()
        }

        val publicMap = linkedMapOf<String, Any>(
            "phase" to session.phase.name,
            "roundNumber" to session.roundNumber.toLong(),
            "score" to session.score.toLong(),
            "roundsPlayed" to session.roundsPlayed.toLong(),
            "guesserId" to guesserId,
            "guesserName" to (session.currentGuesser?.name ?: "Guesser"),
            "clueGiverIds" to session.clueGivers.map { it.id },
            "submittedIds" to session.clues.map { it.playerId },
            "cardWords" to (session.currentCard?.words ?: emptyList()),
            "selectedNumber" to (session.selectedWordNumber?.toLong() ?: 0L),
            "clues" to publicClues,
            "guesserGuess" to session.guesserGuess,
            "lastGuessCorrect" to (session.lastGuessCorrect ?: false),
            "revealedWord" to if (session.phase == JustOnePhase.ROUND_RESULT) session.revealedWord else "",
            "players" to session.players.map { mapOf("uid" to it.id, "name" to it.name) }
        )

        val privates = allUids.associateWith { uid ->
            val isGuesser = uid == guesserId
            val myClue = session.clues.find { it.playerId == uid }?.clueText.orEmpty()
            val showSecretToClueGiver = !isGuesser && session.phase != JustOnePhase.HIDE_AND_DRAW
            linkedMapOf<String, Any>(
                "isGuesser" to isGuesser,
                "secretWord" to if (showSecretToClueGiver) session.revealedWord else "",
                "myClueText" to myClue,
                "alreadySubmitted" to (myClue.isNotBlank() || session.clues.any { it.playerId == uid }),
                "reviewClues" to if (!isGuesser && session.phase == JustOnePhase.REVIEW_CLUES) {
                    session.clues.map { c ->
                        mapOf(
                            "playerId" to c.playerId,
                            "playerName" to c.playerName,
                            "clueText" to c.clueText,
                            "isCanceled" to c.isCanceled
                        )
                    }
                } else emptyList()
            )
        }
        return MultiPhoneProjectionBundle(publicMap, privates)
    }

    fun projectSecretCouncil(
        session: SecretCouncilSessionState,
        allUids: List<String>,
        roleAckUids: Set<String>
    ): MultiPhoneProjectionBundle {
        val publicMap = linkedMapOf<String, Any>(
            "phase" to session.phase.name,
            "chairId" to (session.currentChair?.player?.id.orEmpty()),
            "chairName" to (session.currentChair?.player?.name.orEmpty()),
            "nominatedCoChairId" to session.nominatedCoChairId.orEmpty(),
            "nominatedCoChairName" to (session.nominatedCoChair?.player?.name.orEmpty()),
            "builderEnacted" to session.builderPoliciesEnacted.toLong(),
            "saboteurEnacted" to session.saboteurPoliciesEnacted.toLong(),
            "electionTracker" to session.electionTracker.toLong(),
            "activePower" to session.activePower.name,
            "powerResultText" to session.powerResultText,
            "lastEnactedPolicy" to (session.lastEnactedPolicy?.name ?: ""),
            "lastEnactedHeadline" to session.lastEnactedHeadline,
            "lastVotePassed" to session.lastVotePassed,
            "votedIds" to session.votesByPlayerId.keys.toList(),
            "votesRevealed" to if (session.phase in listOf(
                    SecretCouncilPhase.VOTE_RESULT,
                    SecretCouncilPhase.CHAIR_DISCARD_PASS,
                    SecretCouncilPhase.CHAIR_DISCARD_PICK,
                    SecretCouncilPhase.CO_CHAIR_ENACT_PASS,
                    SecretCouncilPhase.CO_CHAIR_ENACT_PICK
                )
            ) {
                session.votesByPlayerId.map { (k, v) -> mapOf("uid" to k, "approve" to v) }
            } else emptyList(),
            "roleAckIds" to roleAckUids.toList(),
            "vetoProposed" to session.vetoProposedByCoChair,
            "vetoUnlocked" to session.vetoUnlocked,
            "winningSide" to session.winningSide,
            "winReason" to session.winReason,
            "builderTitle" to session.themeLabels.builderTitle,
            "saboteurTitle" to session.themeLabels.saboteurTitle,
            "mastermindTitle" to session.themeLabels.mastermindTitle,
            "chairTitle" to session.themeLabels.chairTitle,
            "coChairTitle" to session.themeLabels.coChairTitle,
            "eligibleCoChairIds" to com.example.viewmodel.SecretCouncilRules.eligibleCoChairs(session).map { it.player.id },
            "players" to session.players.map { cp ->
                val exposeRole = session.phase == SecretCouncilPhase.GAME_OVER
                mapOf(
                    "uid" to cp.player.id,
                    "name" to cp.player.name,
                    "isActive" to cp.isActiveInCouncil,
                    "role" to if (exposeRole) cp.role.name else ""
                )
            }
        )

        val chairId = session.currentChair?.player?.id.orEmpty()
        val coChairId = session.nominatedCoChairId.orEmpty()
        val saboteurs = session.players.filter { it.role == CouncilRole.SABOTEUR }.map { it.player.name }
        val mastermindName = session.players.firstOrNull { it.role == CouncilRole.MASTERMIND }?.player?.name.orEmpty()
        val smallGame = session.players.size <= 6

        val privates = allUids.associateWith { uid ->
            val cp = session.players.find { it.player.id == uid }
            val role = cp?.role ?: CouncilRole.BUILDER
            val allies = when (role) {
                CouncilRole.SABOTEUR -> buildList {
                    if (mastermindName.isNotBlank()) add("Mastermind: $mastermindName")
                    val otherSabs = saboteurs.filter { it != cp?.player?.name }
                    if (otherSabs.isNotEmpty()) add("Saboteurs: ${otherSabs.joinToString()}")
                }
                CouncilRole.MASTERMIND -> if (smallGame && saboteurs.isNotEmpty()) {
                    listOf("Ally Saboteur: ${saboteurs.joinToString()}")
                } else emptyList()
                CouncilRole.BUILDER -> emptyList()
            }
            val hand3ForChair = if (uid == chairId &&
                session.phase in listOf(SecretCouncilPhase.CHAIR_DISCARD_PASS, SecretCouncilPhase.CHAIR_DISCARD_PICK)
            ) {
                session.hand3.map { it.name }
            } else emptyList()
            val hand2ForCoChair = if (uid == coChairId &&
                session.phase in listOf(SecretCouncilPhase.CO_CHAIR_ENACT_PASS, SecretCouncilPhase.CO_CHAIR_ENACT_PICK)
            ) {
                session.hand2.map { it.name }
            } else emptyList()
            val peek3 = if (uid == chairId &&
                session.phase == SecretCouncilPhase.EXECUTIVE_POWER &&
                session.activePower == com.example.viewmodel.ExecutivePower.POLICY_PEEK
            ) {
                session.drawPile.take(3).map { it.name }
            } else emptyList()

            linkedMapOf<String, Any>(
                "role" to role.name,
                "isActive" to (cp?.isActiveInCouncil ?: false),
                "allies" to allies,
                "roleAcked" to (uid in roleAckUids),
                "myVote" to (session.votesByPlayerId[uid]?.let { if (it) "YES" else "NO" } ?: ""),
                "hand3" to hand3ForChair,
                "hand2" to hand2ForCoChair,
                "peekTop3" to peek3
            )
        }
        return MultiPhoneProjectionBundle(publicMap, privates)
    }

    fun projectMysteryHeist(
        session: MysteryHeistSessionState,
        allUids: List<String>,
        nightAckUids: Set<String>
    ): MultiPhoneProjectionBundle {
        val detId = session.detective?.player?.id.orEmpty()
        val revealSecrets = session.phase == MysteryHeistPhase.GAME_OVER ||
            session.phase == MysteryHeistPhase.FINAL_WITNESS_STEAL

        val publicMap = linkedMapOf<String, Any>(
            "phase" to session.phase.name,
            "roundNumber" to session.roundNumber.toLong(),
            "detectiveId" to detId,
            "detectiveName" to (session.detective?.player?.name.orEmpty()),
            "nightAckIds" to nightAckUids.toList(),
            "thiefPicked" to (session.secretClueCard.isNotBlank() && session.secretMethodCard.isNotBlank()),
            "winningSide" to session.winningSide,
            "winReason" to session.winReason,
            "accusedByName" to session.accusedByPlayerName,
            "secretClueCard" to if (revealSecrets) session.secretClueCard else "",
            "secretMethodCard" to if (revealSecrets) session.secretMethodCard else "",
            "spareTilesAvailable" to session.spareTilePool.isNotEmpty(),
            "activeTiles" to session.activeTiles.map { tile ->
                mapOf(
                    "id" to tile.id,
                    "title" to tile.title,
                    "options" to tile.options,
                    "chosenOptionIndex" to (tile.chosenOptionIndex?.toLong() ?: -1L)
                )
            },
            "players" to session.players.map { hp ->
                mapOf(
                    "uid" to hp.player.id,
                    "name" to hp.player.name,
                    "hasBadge" to hp.hasBadge,
                    "isDetective" to (hp.role == HeistRole.LEAD_DETECTIVE),
                    "clueCards" to hp.clueCards,
                    "methodCards" to hp.methodCards,
                    "revealedRole" to if (session.phase == MysteryHeistPhase.GAME_OVER) hp.role.title else ""
                )
            }
        )

        val thief = session.thief
        val accomplice = session.accomplice
        val witness = session.witness
        val privates = allUids.associateWith { uid ->
            val hp = session.players.find { it.player.id == uid }
            val role = hp?.role ?: HeistRole.INVESTIGATOR
            val canSeeSolution = role in listOf(
                HeistRole.MASTER_THIEF,
                HeistRole.ACCOMPLICE,
                HeistRole.LEAD_DETECTIVE
            )
            linkedMapOf<String, Any>(
                "role" to role.name,
                "roleTitle" to role.title,
                "clueCards" to (hp?.clueCards ?: emptyList()),
                "methodCards" to (hp?.methodCards ?: emptyList()),
                "hasBadge" to (hp?.hasBadge ?: false),
                "nightAcked" to (uid in nightAckUids),
                "secretClueCard" to if (canSeeSolution) session.secretClueCard else "",
                "secretMethodCard" to if (canSeeSolution) session.secretMethodCard else "",
                "thiefName" to if (canSeeSolution) (thief?.player?.name.orEmpty()) else "",
                "accompliceName" to if (role == HeistRole.MASTER_THIEF || role == HeistRole.LEAD_DETECTIVE) {
                    accomplice?.player?.name.orEmpty()
                } else "",
                "witnessName" to if (role == HeistRole.LEAD_DETECTIVE) (witness?.player?.name.orEmpty()) else ""
            )
        }
        return MultiPhoneProjectionBundle(publicMap, privates)
    }

    fun projectDecrypto(
        session: DecryptoSessionState,
        allUids: List<String>
    ): MultiPhoneProjectionBundle {
        val publicMap = linkedMapOf<String, Any>(
            "phase" to session.phase.name,
            "roundNumber" to session.roundNumber.toLong(),
            "activeTurnTeam" to session.activeTurnTeam.name,
            "whiteEncryptorId" to (session.whiteTeam.currentEncryptor?.id.orEmpty()),
            "whiteEncryptorName" to (session.whiteTeam.currentEncryptor?.name.orEmpty()),
            "blackEncryptorId" to (session.blackTeam.currentEncryptor?.id.orEmpty()),
            "blackEncryptorName" to (session.blackTeam.currentEncryptor?.name.orEmpty()),
            "whiteIntercept" to session.whiteTeam.interceptionTokens.toLong(),
            "whiteMiscomm" to session.whiteTeam.miscommunicationTokens.toLong(),
            "blackIntercept" to session.blackTeam.interceptionTokens.toLong(),
            "blackMiscomm" to session.blackTeam.miscommunicationTokens.toLong(),
            "whitePlayerIds" to session.whiteTeam.players.map { it.id },
            "blackPlayerIds" to session.blackTeam.players.map { it.id },
            "whiteClueCols" to session.whiteTeam.clueColumns.map { col ->
                col.map { mapOf("round" to it.roundNumber.toLong(), "text" to it.clueText) }
            },
            "blackClueCols" to session.blackTeam.clueColumns.map { col ->
                col.map { mapOf("round" to it.roundNumber.toLong(), "text" to it.clueText) }
            },
            "currentClues" to session.currentClues,
            "interceptGuess" to session.interceptGuess.map { it.toLong() },
            "decryptGuess" to session.decryptGuess.map { it.toLong() },
            "didInterceptSucceed" to (session.didInterceptSucceed ?: false),
            "hasInterceptResult" to (session.didInterceptSucceed != null),
            "didDecryptSucceed" to session.didDecryptSucceed,
            "revealedCode" to if (session.phase in listOf(DecryptoPhase.ROUND_REVEAL, DecryptoPhase.GAME_OVER)) {
                session.currentCode.map { it.toLong() }
            } else emptyList(),
            "winningTeam" to (session.winningTeam?.name ?: ""),
            "winReason" to session.winReason
        )

        val activeEncryptorId = session.activeTeamState.currentEncryptor?.id.orEmpty()
        val privates = allUids.associateWith { uid ->
            val onWhite = session.whiteTeam.players.any { it.id == uid }
            val onBlack = session.blackTeam.players.any { it.id == uid }
            val myTeam = when {
                onWhite -> DecryptoTeam.WHITE.name
                onBlack -> DecryptoTeam.BLACK.name
                else -> DecryptoTeam.WHITE.name
            }
            val keywords = if (myTeam == DecryptoTeam.WHITE.name) {
                session.whiteTeam.keywords
            } else {
                session.blackTeam.keywords
            }
            val isEncryptor = uid == activeEncryptorId
            linkedMapOf<String, Any>(
                "myTeam" to myTeam,
                "myKeywords" to keywords,
                "isEncryptor" to isEncryptor,
                "secretCode" to if (isEncryptor && session.phase in listOf(
                        DecryptoPhase.TEAM_PRIVACY_PEEK,
                        DecryptoPhase.ENCRYPTOR_PRIVACY,
                        DecryptoPhase.ENCRYPTOR_WRITE_CLUES
                    )
                ) {
                    session.currentCode.map { it.toLong() }
                } else emptyList()
            )
        }
        return MultiPhoneProjectionBundle(publicMap, privates)
    }

    fun projectTelestrations(
        session: TelestrationsSessionState,
        allUids: List<String>,
        submittedThisRound: Set<String>
    ): MultiPhoneProjectionBundle {
        val isReveal = session.phase in listOf(TelestrationPhase.REVEAL_CHAINS, TelestrationPhase.FINISHED)
        val roundIdx = session.currentRoundIndex
        val stepType = if (roundIdx % 2 == 0) TelestrationStepType.DRAW else TelestrationStepType.GUESS

        val revealChains = if (isReveal) {
            session.chains.map { chain ->
                mapOf(
                    "ownerName" to chain.owner.name,
                    "secretPrompt" to chain.secretPrompt,
                    "steps" to chain.steps.map { st ->
                        mapOf(
                            "stepIndex" to st.stepIndex.toLong(),
                            "type" to st.type.name,
                            "authorName" to st.authorPlayer.name,
                            "inputLabel" to st.inputLabel,
                            "guessText" to st.guessText,
                            "strokes" to encodeStrokes(st.strokes)
                        )
                    }
                )
            }
        } else emptyList()

        val publicMap = linkedMapOf<String, Any>(
            "phase" to session.phase.name,
            "currentRoundIndex" to roundIdx.toLong(),
            "stepsPerChain" to session.stepsPerChain.toLong(),
            "stepType" to stepType.name,
            "submittedIds" to submittedThisRound.toList(),
            "totalExpected" to session.players.size.toLong(),
            "revealChainIndex" to session.revealChainIndex.toLong(),
            "revealStepLimit" to session.revealStepLimit.toLong(),
            "revealChains" to revealChains,
            "players" to session.players.map { mapOf("uid" to it.id, "name" to it.name) }
        )

        val privates = allUids.associateWith { uid ->
            val n = session.players.size.coerceAtLeast(1)
            val playerIdx = session.players.indexOfFirst { it.id == uid }
            val chain = if (session.singleChainMode) {
                session.chains.firstOrNull()
            } else if (playerIdx >= 0 && session.chains.size == n) {
                // In simultaneous multi-phone mode, chain for playerIdx at round r is chain[(playerIdx - r + n) % n]
                val chainIdx = ((playerIdx - roundIdx) % n + n) % n
                session.chains.getOrNull(chainIdx)
            } else null

            val lastStep = chain?.steps?.lastOrNull()
            val promptText = if (stepType == TelestrationStepType.DRAW) {
                lastStep?.guessText?.takeIf { it.isNotBlank() } ?: chain?.secretPrompt.orEmpty()
            } else ""
            val incomingStrokes = if (stepType == TelestrationStepType.GUESS) {
                encodeStrokes(lastStep?.strokes.orEmpty())
            } else emptyList()

            linkedMapOf<String, Any>(
                "stepType" to stepType.name,
                "promptText" to promptText,
                "incomingStrokes" to incomingStrokes,
                "alreadySubmitted" to (uid in submittedThisRound)
            )
        }
        return MultiPhoneProjectionBundle(publicMap, privates)
    }

    fun projectSoClover(
        session: SoCloverSessionState,
        allUids: List<String>
    ): MultiPhoneProjectionBundle {
        val writerId = session.activeWriter?.id.orEmpty()
        val placedSet = session.placedSlotCardIds.filterNotNull().toSet()
        val trayCardIds = session.trayCards.filter { it.id !in placedSet }.map { it.id }
        val publicMap = linkedMapOf<String, Any>(
            "phase" to session.phase.name,
            "roundNumber" to session.roundNumber.toLong(),
            "totalScore" to session.totalScore.toLong(),
            "writerId" to writerId,
            "writerName" to (session.activeWriter?.name ?: "Writer"),
            "clues" to if (session.phase != SoCloverPhase.CLUE_WRITER_PASS && session.phase != SoCloverPhase.ENTER_CLUES) {
                session.clues
            } else listOf("", "", "", ""),
            "attemptNumber" to if (session.phase == SoCloverPhase.ATTEMPT_TWO) 2L else 1L,
            "lastRoundPoints" to session.lastRoundPoints.toLong(),
            "correctCount" to session.lockedCorrectSlots.size.toLong(),
            "trayCardIds" to trayCardIds,
            "slotAssignments" to session.placedSlotCardIds.mapIndexed { idx, cid ->
                mapOf(
                    "cardId" to (cid ?: ""),
                    "rotation" to session.placedSlotRotations.getOrElse(idx) { 0 }.toLong()
                )
            },
            "cards" to session.trayCards.map { card ->
                mapOf(
                    "id" to card.id,
                    "top" to card.words.getOrElse(0) { "" },
                    "right" to card.words.getOrElse(1) { "" },
                    "bottom" to card.words.getOrElse(2) { "" },
                    "left" to card.words.getOrElse(3) { "" }
                )
            }
        )

        val privates = allUids.associateWith { uid ->
            val isWriter = uid == writerId
            linkedMapOf<String, Any>(
                "isWriter" to isWriter,
                "secretSlots" to if (isWriter) {
                    session.targetCards.map { card ->
                        mapOf("cardId" to card.id, "rotation" to card.rotationSteps.toLong())
                    }
                } else emptyList<Map<String, Any>>()
            )
        }
        return MultiPhoneProjectionBundle(publicMap, privates)
    }

    fun projectTruthOrDare(
        session: TodSessionState,
        allUids: List<String>
    ): MultiPhoneProjectionBundle {
        val activeId = session.currentPlayer?.id.orEmpty()
        val publicMap = linkedMapOf<String, Any>(
            "phase" to session.phase.name,
            "turnNumber" to session.turnNumber.toLong(),
            "activePlayerId" to activeId,
            "activePlayerName" to (session.currentPlayer?.name.orEmpty()),
            "activeCardType" to session.activeCardType.name,
            "activeCategoryName" to session.activeCategoryName,
            "activePrompt" to session.activePrompt,
            "activeFollowUp" to session.activeFollowUp,
            "followUpRevealed" to session.followUpRevealed,
            "consequenceSpinning" to session.consequenceSpinning,
            "consequenceQuestionerName" to (session.consequenceQuestioner?.name ?: session.spinningDisplayPlayer?.name ?: "")
        )
        val privates = allUids.associateWith { uid ->
            mapOf("isMyTurn" to (uid == activeId))
        }
        return MultiPhoneProjectionBundle(publicMap, privates)
    }

    fun projectWavelength(
        session: WavelengthSessionState,
        allUids: List<String>
    ): MultiPhoneProjectionBundle {
        val psychicId = session.currentPsychic?.id.orEmpty()
        val publicMap = linkedMapOf<String, Any>(
            "phase" to session.phase.name,
            "roundNumber" to session.roundNumber.toLong(),
            "totalScore" to session.totalScore.toLong(),
            "psychicId" to psychicId,
            "psychicName" to (session.currentPsychic?.name.orEmpty()),
            "leftExtreme" to (session.currentPair?.leftExtreme ?: "Cold"),
            "rightExtreme" to (session.currentPair?.rightExtreme ?: "Hot"),
            "guessAngle" to session.guessAngle.toDouble(),
            "lastPoints" to session.lastPoints.toLong(),
            "targetAngle" to if (session.phase == WavePhase.REVEAL_SCORE) session.targetAngle.toDouble() else -1.0
        )
        val privates = allUids.associateWith { uid ->
            val isPsychic = uid == psychicId
            mapOf(
                "isPsychic" to isPsychic,
                "hasSpunTarget" to session.hasSpunTarget,
                "targetPeekOpen" to session.targetPeekOpen,
                "targetAngle" to if (isPsychic && session.targetPeekOpen) session.targetAngle.toDouble() else -1.0
            )
        }
        return MultiPhoneProjectionBundle(publicMap, privates)
    }

    fun projectMonikers(
        session: MonikersSessionState,
        allUids: List<String>
    ): MultiPhoneProjectionBundle {
        val clueGiverId = session.currentClueGiver?.id.orEmpty()
        val publicMap = linkedMapOf<String, Any>(
            "phase" to session.phase.name,
            "roundTitle" to session.round.title,
            "roundRule" to session.round.rule,
            "activeHolderLabel" to session.activeHolderLabel,
            "clueGiverId" to clueGiverId,
            "secondsRemaining" to session.secondsRemaining.toLong(),
            "teamAScore" to session.teamAScore.toLong(),
            "teamBScore" to session.teamBScore.toLong(),
            "coopScore" to session.coopScore.toLong(),
            "cardsRemaining" to session.roundPile.size.toLong()
        )
        val privates = allUids.associateWith { uid ->
            val isClueGiver = uid == clueGiverId
            val card = session.currentCard
            mapOf(
                "isClueGiver" to isClueGiver,
                "cardName" to if (isClueGiver && session.phase == MonikersPhase.ACTIVE_TURN) (card?.name ?: "") else "",
                "cardHint" to if (isClueGiver && session.phase == MonikersPhase.ACTIVE_TURN && session.showHint) (card?.hint ?: "") else ""
            )
        }
        return MultiPhoneProjectionBundle(publicMap, privates)
    }

    fun projectDeepTalks(
        session: DeepTalksSessionState,
        allUids: List<String>
    ): MultiPhoneProjectionBundle {
        val speakerId = session.currentSpeaker?.id.orEmpty()
        val publicMap = linkedMapOf<String, Any>(
            "levelTitle" to session.activeLevel.title,
            "speakerId" to speakerId,
            "speakerName" to (session.currentSpeaker?.name.orEmpty()),
            "prompt" to (session.currentCard?.primaryText ?: ""),
            "followUp" to (session.currentCard?.secondaryText ?: ""),
            "followUpRevealed" to session.followUpRevealed,
            "cardsAnswered" to session.totalCardsPlayed.toLong()
        )
        val privates = allUids.associateWith { uid ->
            mapOf("isMyTurn" to (uid == speakerId))
        }
        return MultiPhoneProjectionBundle(publicMap, privates)
    }

    fun encodeStrokes(strokes: List<DrawStroke>): List<Map<String, Any>> {
        return strokes.take(40).map { s ->
            val sampled = if (s.points.size > 60) {
                val step = (s.points.size / 60).coerceAtLeast(1)
                s.points.filterIndexed { idx, _ -> idx % step == 0 || idx == s.points.lastIndex }
            } else s.points
            val flatPts = ArrayList<Double>(sampled.size * 2)
            sampled.forEach { (x, y) ->
                flatPts.add((x * 1000f).roundToInt() / 1000.0)
                flatPts.add((y * 1000f).roundToInt() / 1000.0)
            }
            mapOf(
                "c" to s.colorArgb,
                "w" to s.strokeWidth.toDouble(),
                "p" to flatPts
            )
        }
    }

    fun decodeStrokes(raw: Any?): List<DrawStroke> {
        val list = raw as? List<*> ?: return emptyList()
        return list.mapNotNull { item ->
            val m = item as? Map<*, *> ?: return@mapNotNull null
            val c = (m["c"] as? Number)?.toLong() ?: 0xFF18181BL
            val w = (m["w"] as? Number)?.toFloat() ?: 10f
            val flat = (m["p"] as? List<*>)?.mapNotNull { (it as? Number)?.toFloat() }.orEmpty()
            val pts = ArrayList<Pair<Float, Float>>(flat.size / 2)
            var idx = 0
            while (idx + 1 < flat.size) {
                pts.add(flat[idx] to flat[idx + 1])
                idx += 2
            }
            DrawStroke(colorArgb = c, strokeWidth = w, points = pts)
        }
    }

    // =========================================================================
    // 11. HUGOT
    // =========================================================================

    fun projectHugot(
        state: HugotSessionState,
        allUids: List<String>
    ): MultiPhoneProjectionBundle {
        val showChosen = state.phase in listOf(
            HugotPhase.REVEAL_AND_DELIVER,
            HugotPhase.ROUND_WINNER,
            HugotPhase.GAME_OVER
        )
        val master = state.currentMaster
        val scoresList = state.players.map { p ->
            mapOf(
                "id" to p.id,
                "name" to p.name,
                "score" to (state.scoresByPlayerId[p.id] ?: 0)
            )
        }
        val picksList = if (showChosen) {
            state.pickerOrder.map { p ->
                mapOf(
                    "id" to p.id,
                    "name" to p.name,
                    "word" to (state.chosenWordByPlayerId[p.id] ?: "")
                )
            }
        } else emptyList()

        val publicMap = mapOf(
            "phase" to state.phase.name,
            "roundNumber" to state.roundNumber,
            "targetScore" to state.targetScore,
            "masterId" to (master?.id ?: ""),
            "masterName" to (master?.name ?: ""),
            "currentPrompt" to state.currentPrompt,
            "pickedCount" to state.chosenWordByPlayerId.size,
            "expectedCount" to state.pickerOrder.size,
            "pickedWords" to picksList,
            "scores" to scoresList,
            "lastRoundWinnerId" to (state.lastRoundWinnerId ?: ""),
            "lastRoundWinnerName" to (state.players.find { it.id == state.lastRoundWinnerId }?.name ?: ""),
            "overallWinnerName" to (state.overallWinner?.name ?: "")
        )

        val privates = allUids.associateWith { uid ->
            mapOf(
                "isMaster" to (uid == master?.id),
                "hand" to (state.handsByPlayerId[uid] ?: emptyList<String>()),
                "chosenWord" to (state.chosenWordByPlayerId[uid] ?: ""),
                "hasSwapped" to (uid in state.swappedThisRoundIds)
            )
        }
        return MultiPhoneProjectionBundle(publicMap, privates)
    }

    // =========================================================================
    // 14. COMEDY GOD
    // =========================================================================

    fun projectComedyGod(
        state: ComedyGodSessionState,
        allUids: List<String>
    ): MultiPhoneProjectionBundle {
        val showAuthors = state.phase in listOf(ComedyGodPhase.ROUND_RESULTS, ComedyGodPhase.GAME_OVER)
        val showAnswersForVote = state.phase in listOf(
            ComedyGodPhase.SECRET_VOTE,
            ComedyGodPhase.ROUND_RESULTS,
            ComedyGodPhase.GAME_OVER
        )

        val voteCounts = state.votesByVoterId.values.groupingBy { it }.eachCount()
        val entries = if (showAnswersForVote) {
            state.players.map { p ->
                mapOf(
                    "authorId" to p.id,
                    "authorName" to (if (showAuthors) p.name else ""),
                    "answerText" to (state.answersByAuthorId[p.id] ?: "(stumped!)"),
                    "votes" to (if (showAuthors) (voteCounts[p.id] ?: 0) else 0),
                    "isTop" to (showAuthors && p.id in state.lastRoundTopIds)
                )
            }
        } else emptyList()

        val scores = state.players.sortedByDescending { state.scoresByPlayerId[it.id] ?: 0 }.map { p ->
            mapOf(
                "id" to p.id,
                "name" to p.name,
                "score" to (state.scoresByPlayerId[p.id] ?: 0)
            )
        }

        val publicMap = mapOf(
            "phase" to state.phase.name,
            "roundNumber" to state.roundNumber,
            "roundsCount" to state.roundsCount,
            "readerId" to (state.reader?.id ?: ""),
            "readerName" to (state.reader?.name ?: ""),
            "currentPrompt" to state.currentPrompt,
            "secondsRemaining" to state.secondsRemaining,
            "submittedPromptCount" to state.submittedPromptsByPlayerId.size,
            "answeredCount" to state.answersByAuthorId.size,
            "votedCount" to state.votesByVoterId.size,
            "totalPlayers" to state.players.size,
            "entries" to entries,
            "scores" to scores,
            "winnerName" to (state.winner?.name ?: ""),
            "starterInspiration" to state.starterPrompts.take(8)
        )

        val privates = allUids.associateWith { uid ->
            val assignedAuthorId = state.assignedAuthorByReaderId[uid] ?: ""
            mapOf(
                "hasSubmittedPrompts" to (uid in state.submittedPromptsByPlayerId),
                "hasAnswered" to (uid in state.answersByAuthorId),
                "hasVoted" to (uid in state.votesByVoterId),
                "assignedAnswerText" to (state.answersByAuthorId[assignedAuthorId] ?: ""),
                "myVoteTargetId" to (state.votesByVoterId[uid] ?: "")
            )
        }
        return MultiPhoneProjectionBundle(publicMap, privates)
    }

    // =========================================================================
    // 15. MOST LIKELY TO
    // =========================================================================

    fun projectMostLikelyTo(
        state: MostLikelyToSessionState,
        allUids: List<String>
    ): MultiPhoneProjectionBundle {
        val showResults = state.phase in listOf(
            MostLikelyPhase.TALLY_REVEAL,
            MostLikelyPhase.CONSEQUENCE_CARD,
            MostLikelyPhase.GAME_OVER
        )
        val counts = state.tallies
        val candidates = state.candidatePool.map { p ->
            mapOf(
                "id" to p.id,
                "name" to p.name,
                "votes" to (if (showResults) (counts[p.id] ?: 0) else 0)
            )
        }
        val topNames = state.topPlayerIds.mapNotNull { id -> state.players.find { it.id == id }?.name }
        val spotlights = state.players.sortedByDescending { state.spotlightCountsByPlayerId[it.id] ?: 0 }.map { p ->
            mapOf(
                "id" to p.id,
                "name" to p.name,
                "count" to (state.spotlightCountsByPlayerId[p.id] ?: 0)
            )
        }

        val publicMap = mapOf(
            "phase" to state.phase.name,
            "roundNumber" to state.roundNumber,
            "roundLimit" to state.roundLimit,
            "currentQuestion" to state.currentQuestion,
            "isRunoff" to state.runoffCandidates.isNotEmpty(),
            "candidates" to candidates,
            "votedCount" to state.votesByVoterId.size,
            "totalVoters" to state.players.size,
            "topVoteCount" to state.topVoteCount,
            "isTie" to state.isTie,
            "topNames" to topNames,
            "consequencesEnabled" to state.consequencesEnabled,
            "activeConsequenceText" to state.activeConsequenceText,
            "spotlights" to spotlights
        )

        val privates = allUids.associateWith { uid ->
            mapOf(
                "hasVoted" to (uid in state.votesByVoterId),
                "myVoteTargetId" to (state.votesByVoterId[uid] ?: "")
            )
        }
        return MultiPhoneProjectionBundle(publicMap, privates)
    }

    // =========================================================================
    // 16. CODENAMES (Zero Spymaster Key Leak to Operatives!)
    // =========================================================================

    fun projectCodenames(
        state: CodenamesSessionState,
        allUids: List<String>
    ): MultiPhoneProjectionBundle {
        val gameOver = state.phase == CodenamesPhase.GAME_OVER
        val publicTiles = state.tiles.map { t ->
            mapOf(
                "index" to t.index,
                "word" to t.word,
                "revealed" to t.revealed,
                "type" to if (t.revealed || gameOver) t.type.name else "HIDDEN"
            )
        }
        val roster = state.players.map { p ->
            mapOf(
                "id" to p.id,
                "name" to p.name,
                "team" to (state.teamOf(p.id)?.name ?: "RED"),
                "isSpymaster" to state.isSpymaster(p.id)
            )
        }

        val publicMap = mapOf(
            "phase" to state.phase.name,
            "activeTeam" to state.activeTeam.name,
            "startingTeam" to state.startingTeam.name,
            "redRemaining" to state.redRemaining,
            "blueRemaining" to state.blueRemaining,
            "currentClueWord" to state.currentClueWord,
            "currentClueNumber" to state.currentClueNumber,
            "guessesRemaining" to state.guessesRemaining,
            "winnerTeam" to (state.winnerTeam?.name ?: ""),
            "endedByLockout" to state.endedByLockout,
            "statusLog" to state.statusLog,
            "redSpymasterId" to (state.redSpymasterId ?: ""),
            "blueSpymasterId" to (state.blueSpymasterId ?: ""),
            "players" to roster,
            "tiles" to publicTiles
        )

        val secretKey = state.tiles.map { it.type.name }
        val privates = allUids.associateWith { uid ->
            val isSpy = state.isSpymaster(uid)
            mapOf(
                "myTeam" to (state.teamOf(uid)?.name ?: "RED"),
                "isSpymaster" to isSpy,
                "secretKeyTypes" to if (isSpy || gameOver) secretKey else emptyList<String>()
            )
        }
        return MultiPhoneProjectionBundle(publicMap, privates)
    }

    // =========================================================================
    // 17. INSIDER (Classic + Insider Black, Strict Role & Word Privacy!)
    // =========================================================================

    fun projectInsider(
        state: InsiderSessionState,
        allUids: List<String>
    ): MultiPhoneProjectionBundle {
        val roundDone = state.phase == InsiderPhase.ROUND_RESULT
        val masterName = state.players.find { it.id == state.masterId }?.name ?: ""
        val guesserName = state.players.find { it.id == state.guesserId }?.name ?: ""
        val accusedName = state.players.find { it.id == state.accusedPlayerId }?.name ?: ""
        val insiderName = state.players.find { it.id == state.insiderId }?.name ?: ""

        val playersList = state.players.map { p ->
            mapOf(
                "id" to p.id,
                "name" to p.name,
                "role" to (if (roundDone) (state.rolesByPlayerId[p.id]?.label ?: "Commons") else ""),
                "team" to when {
                    !state.teamBattleEnabled -> ""
                    p.id in state.teamAlphaIds -> "ALPHA"
                    p.id in state.teamBetaIds -> "BETA"
                    else -> "MASTER"
                }
            )
        }

        val publicMap = mapOf(
            "phase" to state.phase.name,
            "variation" to state.variation.name,
            "masterId" to state.masterId,
            "masterName" to masterName,
            "quizSecondsRemaining" to state.quizSecondsRemaining,
            "deductionSecondsRemaining" to state.deductionSecondsRemaining,
            "yesCount" to state.yesCount,
            "noCount" to state.noCount,
            "dontKnowCount" to state.dontKnowCount,
            "offLimitsRule" to state.offLimitsRule,
            "teamBattleEnabled" to state.teamBattleEnabled,
            "guesserId" to (state.guesserId ?: ""),
            "guesserName" to guesserName,
            "vote1Count" to state.vote1YesByVoterId.size,
            "vote2Count" to state.vote2SuspectByVoterId.size,
            "totalVoters" to state.nonMasterVoters.size,
            "tiedSuspectIds" to state.tiedSuspectIds,
            "accusedName" to accusedName,
            "commonsWon" to (state.commonsWon ?: false),
            "outcomeSummary" to state.outcomeSummary,
            "secretWord" to if (roundDone) state.secretWord else "",
            "insiderName" to if (roundDone) insiderName else "",
            "players" to playersList
        )

        val privates = allUids.associateWith { uid ->
            val role = state.rolesByPlayerId[uid] ?: InsiderRole.COMMONS
            val knowsWord = role == InsiderRole.MASTER || role == InsiderRole.INSIDER || roundDone
            val knowsInsider = role == InsiderRole.FOLLOWER || role == InsiderRole.INSIDER || roundDone
            mapOf(
                "myRole" to role.name,
                "myRoleLabel" to role.label,
                "secretWord" to if (knowsWord) state.secretWord else "",
                "insiderName" to if (knowsInsider) insiderName else "",
                "hasVoted1" to (uid in state.vote1YesByVoterId),
                "hasVoted2" to (uid in state.vote2SuspectByVoterId)
            )
        }
        return MultiPhoneProjectionBundle(publicMap, privates)
    }
}
