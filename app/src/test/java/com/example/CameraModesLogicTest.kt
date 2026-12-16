package com.example

import androidx.compose.ui.graphics.Color
import com.example.data.PlayerEntity
import com.example.ui.components.ColorAccuracyEngine
import com.example.ui.components.ModeVariantRegistry
import com.example.viewmodel.ColorHuntSessionState
import com.example.viewmodel.HOLE_IN_WALL_POSES
import com.example.viewmodel.HoleInWallSessionState
import com.example.viewmodel.MainGameMode
import com.example.viewmodel.TIK_TIK_BANANA_PROMPTS
import com.example.viewmodel.TikTikBananaSessionState
import org.junit.Assert.assertEquals
import org.junit.Assert.assertTrue
import org.junit.Test

class CameraModesLogicTest {

    @Test
    fun modeRegistryContainsAllTwentyModes() {
        val modes = ModeVariantRegistry.ALL_ITEMS.map { it.mode }.toSet()
        assertEquals(20, MainGameMode.entries.size)
        assertEquals(MainGameMode.entries.toSet(), modes)
    }

    @Test
    fun colorAccuracyEngineScoresExactHighAndOppositeLow() {
        val crimson = ColorAccuracyEngine.TARGET_COLORS.first().color
        val exact = ColorAccuracyEngine.scoreSwatchColor(crimson, crimson)
        assertEquals(100, exact.accuracyPercent)
        assertEquals("BULLSEYE!", exact.verdictLabel)

        val close = ColorAccuracyEngine.scoreSwatchColor(Color(0xFFD6223F), crimson)
        assertTrue("Expected >= 80% for close red, got ${close.accuracyPercent}", close.accuracyPercent >= 80)

        val oppositeCyan = Color(0xFF00E5D4)
        val mismatch = ColorAccuracyEngine.scoreSwatchColor(oppositeCyan, crimson)
        assertTrue("Expected < 45% for cyan vs crimson, got ${mismatch.accuracyPercent}", mismatch.accuracyPercent < 45)
    }

    @Test
    fun cameraSessionStatesWrapPlayersAndContainAuthenticPosesAndPrompts() {
        val players = listOf(
            PlayerEntity("p1", "g1", "Alex"),
            PlayerEntity("p2", "g1", "Bea")
        )
        val colorHunt = ColorHuntSessionState(players = players, roundsPerPlayer = 2, currentTurnIndex = 3)
        assertEquals(4, colorHunt.totalTurns)
        assertEquals("Bea", colorHunt.currentPlayer?.name)
        assertEquals(2, colorHunt.currentRoundNumber)

        val wall = HoleInWallSessionState(players = players, roundsPerPlayer = 1)
        assertEquals(6, HOLE_IN_WALL_POSES.size)
        assertEquals("Alex", wall.currentPlayer?.name)

        val banana = TikTikBananaSessionState(players = players, currentHolderIndex = 1)
        assertEquals("Bea", banana.currentHolder?.name)
        assertTrue(TIK_TIK_BANANA_PROMPTS.size >= 15)
        assertTrue(banana.hiddenFuseMillis in 15_000L..45_000L)
    }
}
