package com.example.viewmodel

import android.graphics.Bitmap
import androidx.compose.ui.graphics.Color
import com.example.data.PlayerEntity
import com.example.ui.components.ColorAccuracyEngine
import com.example.ui.components.ColorMatchResult
import com.example.ui.components.TargetColorSpec
import com.example.ui.theme.PicoCobalt
import com.example.ui.theme.PicoGold
import com.example.ui.theme.PicoLime
import com.example.ui.theme.PicoMagenta
import com.example.ui.theme.PicoTangerine
import com.example.ui.theme.PicoTeal
import com.example.ui.theme.PicoViolet

// =========================================================================
// 1. COLOR HUNT MODELS
// =========================================================================

enum class ColorHuntPhase {
    READY_SHIELD,
    HUNTING,
    RESULT,
    LEADERBOARD
}

data class ColorHuntTurnRecord(
    val turnNumber: Int,
    val player: PlayerEntity,
    val target: TargetColorSpec,
    val matchResult: ColorMatchResult,
    val snapshot: Bitmap?,
    val usedFallback: Boolean
)

data class ColorHuntSessionState(
    val groupName: String = "",
    val players: List<PlayerEntity> = emptyList(),
    val roundsPerPlayer: Int = 2,
    val turnSeconds: Int = 20,
    val currentTurnIndex: Int = 0,
    val phase: ColorHuntPhase = ColorHuntPhase.READY_SHIELD,
    val targetColor: TargetColorSpec = ColorAccuracyEngine.TARGET_COLORS.first(),
    val colorQueue: List<TargetColorSpec> = emptyList(),
    val useFrontCamera: Boolean = false,
    val fallbackMode: Boolean = false,
    val latestRecord: ColorHuntTurnRecord? = null,
    val records: List<ColorHuntTurnRecord> = emptyList(),
    val totalAccuracyByPlayerId: Map<String, Int> = emptyMap(),
    val bestAccuracyByPlayerId: Map<String, Int> = emptyMap()
) {
    val totalTurns: Int get() = (players.size * roundsPerPlayer).coerceAtLeast(players.size)
    val currentPlayer: PlayerEntity?
        get() = if (players.isEmpty()) null else players[currentTurnIndex % players.size]
    val currentRoundNumber: Int
        get() = if (players.isEmpty()) 1 else (currentTurnIndex / players.size) + 1
}

// =========================================================================
// 2. HOLE IN THE WALL MODELS
// =========================================================================

enum class WallCutoutKind {
    STARFISH_JUMP,
    CROUCH_DUCK,
    ONE_LEG_FLAMINGO,
    DUO_HEART,
    MATRIX_LEAN,
    VICTORY_V
}

data class WallPoseSpec(
    val kind: WallCutoutKind,
    val title: String,
    val instruction: String,
    val wallColor: Color,
    val isDuo: Boolean = false
)

enum class HoleInWallPhase {
    READY_SHIELD,
    POSING_COUNTDOWN,
    FREEZE_VOTE,
    SCOREBOARD
}

data class HoleInWallSessionState(
    val groupName: String = "",
    val players: List<PlayerEntity> = emptyList(),
    val roundsPerPlayer: Int = 2,
    val countdownSeconds: Int = 5,
    val includeDuoPoses: Boolean = true,
    val currentTurnIndex: Int = 0,
    val phase: HoleInWallPhase = HoleInWallPhase.READY_SHIELD,
    val currentPose: WallPoseSpec = HOLE_IN_WALL_POSES.first(),
    val poseQueue: List<WallPoseSpec> = HOLE_IN_WALL_POSES,
    val useFrontCamera: Boolean = true,
    val fallbackMode: Boolean = false,
    val frozenBitmap: Bitmap? = null,
    val lastVotePassed: Boolean? = null,
    val passedByPlayerId: Map<String, Int> = emptyMap(),
    val crashedByPlayerId: Map<String, Int> = emptyMap()
) {
    val totalTurns: Int get() = (players.size * roundsPerPlayer).coerceAtLeast(players.size)
    val currentPlayer: PlayerEntity?
        get() = if (players.isEmpty()) null else players[currentTurnIndex % players.size]
    val currentRoundNumber: Int
        get() = if (players.isEmpty()) 1 else (currentTurnIndex / players.size) + 1
}

val HOLE_IN_WALL_POSES: List<WallPoseSpec> = listOf(
    WallPoseSpec(
        kind = WallCutoutKind.STARFISH_JUMP,
        title = "Starfish Jump",
        instruction = "Throw both arms wide up in the air and spread wide!",
        wallColor = PicoCobalt
    ),
    WallPoseSpec(
        kind = WallCutoutKind.CROUCH_DUCK,
        title = "Crouch Duck",
        instruction = "Drop super low and tuck under the wall beam!",
        wallColor = PicoMagenta
    ),
    WallPoseSpec(
        kind = WallCutoutKind.ONE_LEG_FLAMINGO,
        title = "One-Leg Flamingo",
        instruction = "Balance high on one leg with wings tucked on your hips!",
        wallColor = PicoTeal
    ),
    WallPoseSpec(
        kind = WallCutoutKind.DUO_HEART,
        title = "Duo Heart",
        instruction = "Grab a buddy (or form a giant heart with both arms overhead)!",
        wallColor = PicoViolet,
        isDuo = true
    ),
    WallPoseSpec(
        kind = WallCutoutKind.MATRIX_LEAN,
        title = "Matrix Lean",
        instruction = "Freeze in a dramatic sideways limbo lean before SNAP!",
        wallColor = PicoTangerine
    ),
    WallPoseSpec(
        kind = WallCutoutKind.VICTORY_V,
        title = "Victory V",
        instruction = "Strike an epic double-arm V-sign pose right in the cutout!",
        wallColor = PicoLime
    )
)

// =========================================================================
// 3. TIK TIK BANANA MODELS
// =========================================================================

enum class BananaPromptKind {
    RAPID_FIRE,
    CHAOS_STUNT
}

data class BananaPromptSpec(
    val text: String,
    val badge: String,
    val kind: BananaPromptKind
)

enum class TikTikBananaPhase {
    READY_DRAWER,
    TICKING,
    BOOM_REVEAL,
    SCOREBOARD
}

data class TikTikBananaRoundRecord(
    val roundNumber: Int,
    val explodedPlayer: PlayerEntity,
    val promptText: String,
    val fuseSeconds: Int,
    val passCount: Int,
    val reactionPhoto: Bitmap?
)

data class TikTikBananaSessionState(
    val groupName: String = "",
    val players: List<PlayerEntity> = emptyList(),
    val roundCount: Int = 5,
    val chaoticStuntsOnly: Boolean = false,
    val currentRound: Int = 1,
    val currentHolderIndex: Int = 0,
    val phase: TikTikBananaPhase = TikTikBananaPhase.READY_DRAWER,
    val currentPrompt: BananaPromptSpec = TIK_TIK_BANANA_PROMPTS.first(),
    val hiddenFuseMillis: Long = 22_000L,
    val passesThisRound: Int = 0,
    val useFrontCamera: Boolean = true,
    val fallbackMode: Boolean = false,
    val boomSnapshot: Bitmap? = null,
    val boomHolder: PlayerEntity? = null,
    val boomCountByPlayerId: Map<String, Int> = emptyMap(),
    val survivedPassesByPlayerId: Map<String, Int> = emptyMap(),
    val roundRecords: List<TikTikBananaRoundRecord> = emptyList()
) {
    val currentHolder: PlayerEntity?
        get() = if (players.isEmpty()) null else players[currentHolderIndex % players.size]
}

val TIK_TIK_BANANA_PROMPTS: List<BananaPromptSpec> = listOf(
    BananaPromptSpec("Name a yellow fruit!", "FAST WORD", BananaPromptKind.RAPID_FIRE),
    BananaPromptSpec("Name a pizza topping!", "FAST WORD", BananaPromptKind.RAPID_FIRE),
    BananaPromptSpec("Name a country in Asia!", "FAST WORD", BananaPromptKind.RAPID_FIRE),
    BananaPromptSpec("Say a fast tongue twister out loud!", "SAY IT FAST", BananaPromptKind.RAPID_FIRE),
    BananaPromptSpec("Name something in a fridge right now!", "FAST WORD", BananaPromptKind.RAPID_FIRE),
    BananaPromptSpec("Name a superhero or cartoon mascot!", "FAST WORD", BananaPromptKind.RAPID_FIRE),
    BananaPromptSpec("Name a song you know every chorus word to!", "FAST WORD", BananaPromptKind.RAPID_FIRE),
    BananaPromptSpec("Name something you bring to the beach!", "FAST WORD", BananaPromptKind.RAPID_FIRE),
    BananaPromptSpec("Name an animal that swims!", "FAST WORD", BananaPromptKind.RAPID_FIRE),
    BananaPromptSpec("Name a flavor of ice cream!", "FAST WORD", BananaPromptKind.RAPID_FIRE),
    BananaPromptSpec("Name a video game character!", "FAST WORD", BananaPromptKind.RAPID_FIRE),
    BananaPromptSpec("Name something loud at a party!", "FAST WORD", BananaPromptKind.RAPID_FIRE),
    BananaPromptSpec("Make your wildest monkey face at the lens!", "CHAOS STUNT", BananaPromptKind.CHAOS_STUNT),
    BananaPromptSpec("Shout 'BANANA POWER!' in an opera voice!", "CHAOS STUNT", BananaPromptKind.CHAOS_STUNT),
    BananaPromptSpec("Do 3 rapid fist-pumps and pass it quick!", "CHAOS STUNT", BananaPromptKind.CHAOS_STUNT),
    BananaPromptSpec("Give the camera your most shocked soap-opera gasp!", "CHAOS STUNT", BananaPromptKind.CHAOS_STUNT),
    BananaPromptSpec("Wink with both eyes alternated before tapping PASS!", "CHAOS STUNT", BananaPromptKind.CHAOS_STUNT),
    BananaPromptSpec("Strike a superhero jawline pose at the front camera!", "CHAOS STUNT", BananaPromptKind.CHAOS_STUNT),
    BananaPromptSpec("Spin in a quick 360-degree turn and tap PASS!", "CHAOS STUNT", BananaPromptKind.CHAOS_STUNT),
    BananaPromptSpec("Hype up the next player in 2 seconds!", "CHAOS STUNT", BananaPromptKind.CHAOS_STUNT),
    BananaPromptSpec("Do your funniest evil villain laugh out loud!", "CHAOS STUNT", BananaPromptKind.CHAOS_STUNT),
    BananaPromptSpec("Hold a banana-phone to your ear and say 'HELLO?!'", "CHAOS STUNT", BananaPromptKind.CHAOS_STUNT)
)
