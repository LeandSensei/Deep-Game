package com.example.ui.screens

import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import com.example.ui.components.SwipeableTutorialDeck
import com.example.viewmodel.MainGameMode

@Composable
fun HowToPlayScreen(
    mode: MainGameMode,
    hapticsEnabled: Boolean,
    onBack: () -> Unit,
    onNext: () -> Unit
) {
    SwipeableTutorialDeck(
        mode = mode,
        hapticsEnabled = hapticsEnabled,
        finishButtonText = "CONTINUE",
        skipButtonText = "SKIP",
        onBack = onBack,
        onFinishOrSkip = onNext,
        modifier = Modifier.fillMaxSize()
    )
}
