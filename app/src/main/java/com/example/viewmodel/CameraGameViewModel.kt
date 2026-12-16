package com.example.viewmodel

import android.app.Application
import android.graphics.Bitmap
import androidx.compose.ui.graphics.Color
import androidx.lifecycle.AndroidViewModel
import com.example.data.PlayerEntity
import com.example.ui.components.ColorAccuracyEngine
import com.example.ui.components.ColorMatchResult
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.update
import kotlin.random.Random

class CameraGameViewModel(application: Application) : AndroidViewModel(application) {

    private val _colorHuntSession = MutableStateFlow(ColorHuntSessionState())
    val colorHuntSession: StateFlow<ColorHuntSessionState> = _colorHuntSession.asStateFlow()

    private val _holeInWallSession = MutableStateFlow(HoleInWallSessionState())
    val holeInWallSession: StateFlow<HoleInWallSessionState> = _holeInWallSession.asStateFlow()

    private val _tikTikBananaSession = MutableStateFlow(TikTikBananaSessionState())
    val tikTikBananaSession: StateFlow<TikTikBananaSessionState> = _tikTikBananaSession.asStateFlow()

    // =========================================================================
    // 1. COLOR HUNT ACTIONS
    // =========================================================================

    fun startColorHunt(
        groupName: String,
        players: List<PlayerEntity>,
        roundsPerPlayer: Int,
        turnSeconds: Int,
        startFrontCamera: Boolean = false
    ) {
        val shuffledColors = ColorAccuracyEngine.TARGET_COLORS.shuffled()
        _colorHuntSession.value = ColorHuntSessionState(
            groupName = groupName,
            players = players,
            roundsPerPlayer = roundsPerPlayer.coerceIn(1, 5),
            turnSeconds = turnSeconds.coerceIn(10, 45),
            currentTurnIndex = 0,
            phase = ColorHuntPhase.READY_SHIELD,
            targetColor = shuffledColors.first(),
            colorQueue = shuffledColors,
            useFrontCamera = startFrontCamera,
            fallbackMode = false,
            latestRecord = null,
            records = emptyList(),
            totalAccuracyByPlayerId = players.associate { it.id to 0 },
            bestAccuracyByPlayerId = players.associate { it.id to 0 }
        )
    }

    fun colorHuntBeginTurn() {
        _colorHuntSession.update { state ->
            state.copy(phase = ColorHuntPhase.HUNTING, latestRecord = null)
        }
    }

    fun colorHuntToggleCamera() {
        _colorHuntSession.update { it.copy(useFrontCamera = !it.useFrontCamera) }
    }

    fun colorHuntEnableFallback() {
        _colorHuntSession.update { it.copy(fallbackMode = true) }
    }

    fun colorHuntSubmitSnap(snapshot: Bitmap?, manualColor: Color? = null) {
        _colorHuntSession.update { state ->
            val player = state.currentPlayer ?: return@update state
            val matchResult: ColorMatchResult = when {
                snapshot != null -> ColorAccuracyEngine.scoreBitmapCenterReticle(snapshot, state.targetColor.color)
                manualColor != null -> ColorAccuracyEngine.scoreSwatchColor(manualColor, state.targetColor.color)
                else -> ColorMatchResult(
                    capturedColor = Color(0xFF44444E),
                    targetHex = ColorAccuracyEngine.colorToHex(state.targetColor.color),
                    capturedHex = "#44444E",
                    accuracyPercent = 0,
                    verdictLabel = "MISSED SNAP!"
                )
            }
            val record = ColorHuntTurnRecord(
                turnNumber = state.currentTurnIndex + 1,
                player = player,
                target = state.targetColor,
                matchResult = matchResult,
                snapshot = snapshot,
                usedFallback = snapshot == null
            )
            val prevTotal = state.totalAccuracyByPlayerId[player.id] ?: 0
            val prevBest = state.bestAccuracyByPlayerId[player.id] ?: 0
            state.copy(
                phase = ColorHuntPhase.RESULT,
                latestRecord = record,
                records = state.records + record,
                totalAccuracyByPlayerId = state.totalAccuracyByPlayerId + (player.id to (prevTotal + matchResult.accuracyPercent)),
                bestAccuracyByPlayerId = state.bestAccuracyByPlayerId + (player.id to maxOf(prevBest, matchResult.accuracyPercent))
            )
        }
    }

    fun colorHuntNextTurn() {
        _colorHuntSession.update { state ->
            val nextIdx = state.currentTurnIndex + 1
            if (nextIdx >= state.totalTurns) {
                state.copy(phase = ColorHuntPhase.LEADERBOARD)
            } else {
                val queue = if (nextIdx < state.colorQueue.size) {
                    state.colorQueue
                } else {
                    state.colorQueue + ColorAccuracyEngine.TARGET_COLORS.shuffled()
                }
                state.copy(
                    currentTurnIndex = nextIdx,
                    phase = ColorHuntPhase.READY_SHIELD,
                    targetColor = queue[nextIdx % queue.size],
                    colorQueue = queue,
                    latestRecord = null
                )
            }
        }
    }

    // =========================================================================
    // 2. HOLE IN THE WALL ACTIONS
    // =========================================================================

    fun startHoleInWall(
        groupName: String,
        players: List<PlayerEntity>,
        roundsPerPlayer: Int,
        countdownSeconds: Int,
        includeDuoPoses: Boolean
    ) {
        val pool = if (includeDuoPoses) {
            HOLE_IN_WALL_POSES.shuffled()
        } else {
            HOLE_IN_WALL_POSES.filter { !it.isDuo }.shuffled()
        }
        _holeInWallSession.value = HoleInWallSessionState(
            groupName = groupName,
            players = players,
            roundsPerPlayer = roundsPerPlayer.coerceIn(1, 5),
            countdownSeconds = countdownSeconds.coerceIn(3, 10),
            includeDuoPoses = includeDuoPoses,
            currentTurnIndex = 0,
            phase = HoleInWallPhase.READY_SHIELD,
            currentPose = pool.first(),
            poseQueue = pool,
            useFrontCamera = true,
            fallbackMode = false,
            frozenBitmap = null,
            lastVotePassed = null,
            passedByPlayerId = players.associate { it.id to 0 },
            crashedByPlayerId = players.associate { it.id to 0 }
        )
    }

    fun holeInWallBeginCountdown() {
        _holeInWallSession.update {
            it.copy(phase = HoleInWallPhase.POSING_COUNTDOWN, frozenBitmap = null, lastVotePassed = null)
        }
    }

    fun holeInWallToggleCamera() {
        _holeInWallSession.update { it.copy(useFrontCamera = !it.useFrontCamera) }
    }

    fun holeInWallEnableFallback() {
        _holeInWallSession.update { it.copy(fallbackMode = true) }
    }

    fun holeInWallFreezeFrame(frozenBitmap: Bitmap?) {
        _holeInWallSession.update {
            it.copy(phase = HoleInWallPhase.FREEZE_VOTE, frozenBitmap = frozenBitmap)
        }
    }

    fun holeInWallCastVote(passed: Boolean) {
        _holeInWallSession.update { state ->
            val player = state.currentPlayer ?: return@update state
            val updatedPassed = if (passed) {
                state.passedByPlayerId + (player.id to ((state.passedByPlayerId[player.id] ?: 0) + 1))
            } else state.passedByPlayerId
            val updatedCrashed = if (!passed) {
                state.crashedByPlayerId + (player.id to ((state.crashedByPlayerId[player.id] ?: 0) + 1))
            } else state.crashedByPlayerId
            state.copy(
                lastVotePassed = passed,
                passedByPlayerId = updatedPassed,
                crashedByPlayerId = updatedCrashed
            )
        }
    }

    fun holeInWallNextTurn() {
        _holeInWallSession.update { state ->
            val nextIdx = state.currentTurnIndex + 1
            if (nextIdx >= state.totalTurns) {
                state.copy(phase = HoleInWallPhase.SCOREBOARD, frozenBitmap = null)
            } else {
                val basePool = if (state.includeDuoPoses) HOLE_IN_WALL_POSES else HOLE_IN_WALL_POSES.filter { !it.isDuo }
                val queue = if (nextIdx < state.poseQueue.size) state.poseQueue else state.poseQueue + basePool.shuffled()
                state.copy(
                    currentTurnIndex = nextIdx,
                    phase = HoleInWallPhase.READY_SHIELD,
                    currentPose = queue[nextIdx % queue.size],
                    poseQueue = queue,
                    frozenBitmap = null,
                    lastVotePassed = null
                )
            }
        }
    }

    // =========================================================================
    // 3. TIK TIK BANANA ACTIONS
    // =========================================================================

    fun startTikTikBanana(
        groupName: String,
        players: List<PlayerEntity>,
        roundCount: Int,
        chaoticStuntsOnly: Boolean
    ) {
        val prompt = nextBananaPrompt(chaoticStuntsOnly)
        _tikTikBananaSession.value = TikTikBananaSessionState(
            groupName = groupName,
            players = players,
            roundCount = roundCount.coerceIn(1, 10),
            chaoticStuntsOnly = chaoticStuntsOnly,
            currentRound = 1,
            currentHolderIndex = 0,
            phase = TikTikBananaPhase.READY_DRAWER,
            currentPrompt = prompt,
            hiddenFuseMillis = randomBananaFuseMillis(),
            passesThisRound = 0,
            useFrontCamera = true,
            fallbackMode = false,
            boomSnapshot = null,
            boomHolder = null,
            boomCountByPlayerId = players.associate { it.id to 0 },
            survivedPassesByPlayerId = players.associate { it.id to 0 },
            roundRecords = emptyList()
        )
    }

    fun tikTikBananaStartFuse() {
        _tikTikBananaSession.update { state ->
            state.copy(
                phase = TikTikBananaPhase.TICKING,
                hiddenFuseMillis = randomBananaFuseMillis(),
                currentPrompt = nextBananaPrompt(state.chaoticStuntsOnly),
                passesThisRound = 0,
                boomSnapshot = null,
                boomHolder = null
            )
        }
    }

    fun tikTikBananaToggleCamera() {
        _tikTikBananaSession.update { it.copy(useFrontCamera = !it.useFrontCamera) }
    }

    fun tikTikBananaEnableFallback() {
        _tikTikBananaSession.update { it.copy(fallbackMode = true) }
    }

    fun tikTikBananaPassPhone() {
        _tikTikBananaSession.update { state ->
            if (state.phase != TikTikBananaPhase.TICKING || state.players.isEmpty()) return@update state
            val passer = state.currentHolder
            val nextIdx = (state.currentHolderIndex + 1) % state.players.size
            val updatedPasses = if (passer != null) {
                state.survivedPassesByPlayerId + (passer.id to ((state.survivedPassesByPlayerId[passer.id] ?: 0) + 1))
            } else state.survivedPassesByPlayerId
            state.copy(
                currentHolderIndex = nextIdx,
                currentPrompt = nextBananaPrompt(state.chaoticStuntsOnly, exclude = state.currentPrompt.text),
                passesThisRound = state.passesThisRound + 1,
                survivedPassesByPlayerId = updatedPasses
            )
        }
    }

    fun tikTikBananaTriggerBoom(snapshot: Bitmap?) {
        _tikTikBananaSession.update { state ->
            if (state.phase != TikTikBananaPhase.TICKING) return@update state
            val loser = state.currentHolder ?: return@update state
            val boomCount = (state.boomCountByPlayerId[loser.id] ?: 0) + 1
            val record = TikTikBananaRoundRecord(
                roundNumber = state.currentRound,
                explodedPlayer = loser,
                promptText = state.currentPrompt.text,
                fuseSeconds = (state.hiddenFuseMillis / 1000L).toInt().coerceIn(15, 45),
                passCount = state.passesThisRound,
                reactionPhoto = snapshot
            )
            state.copy(
                phase = TikTikBananaPhase.BOOM_REVEAL,
                boomSnapshot = snapshot,
                boomHolder = loser,
                boomCountByPlayerId = state.boomCountByPlayerId + (loser.id to boomCount),
                roundRecords = state.roundRecords + record
            )
        }
    }

    fun tikTikBananaNextRound() {
        _tikTikBananaSession.update { state ->
            if (state.currentRound >= state.roundCount) {
                state.copy(phase = TikTikBananaPhase.SCOREBOARD)
            } else {
                val nextHolder = if (state.players.isEmpty()) 0 else (state.currentHolderIndex + 1) % state.players.size
                state.copy(
                    currentRound = state.currentRound + 1,
                    currentHolderIndex = nextHolder,
                    phase = TikTikBananaPhase.READY_DRAWER,
                    boomSnapshot = null,
                    boomHolder = null,
                    passesThisRound = 0,
                    hiddenFuseMillis = randomBananaFuseMillis(),
                    currentPrompt = nextBananaPrompt(state.chaoticStuntsOnly)
                )
            }
        }
    }

    private fun randomBananaFuseMillis(): Long = Random.nextLong(15_000L, 45_001L)

    private fun nextBananaPrompt(chaoticStuntsOnly: Boolean, exclude: String? = null): BananaPromptSpec {
        val pool = if (chaoticStuntsOnly) {
            TIK_TIK_BANANA_PROMPTS.filter { it.kind == BananaPromptKind.CHAOS_STUNT }
        } else {
            TIK_TIK_BANANA_PROMPTS
        }
        val filtered = pool.filter { it.text != exclude }.ifEmpty { pool }
        return filtered.random()
    }
}
