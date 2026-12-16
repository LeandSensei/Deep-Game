package com.example.ui.theme

import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.darkColorScheme
import androidx.compose.material3.lightColorScheme
import androidx.compose.runtime.Composable
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.runtime.Immutable
import androidx.compose.runtime.staticCompositionLocalOf
import androidx.compose.ui.graphics.Color

@Immutable
data class PicoboomColors(
    val isDark: Boolean,
    val stageBg: Color,
    val panelBg: Color,
    val panelTopHighlight: Color,
    val primaryText: Color,
    val secondaryText: Color,
    val mutedCaption: Color,
    val borderInk: Color,
    val surfaceCard: Color,
    val surfaceInput: Color,
    val subtleBorder: Color,
    val divider: Color,
    val pillMutedBg: Color,
    val highContrastCtaBg: Color,
    val highContrastCtaFg: Color,
    val electricGreen: Color,
    val crimsonSplash: Color
)

/**
 * Authentic Picoboom Signature OLED Dark Theme:
 * Pitch-black #000000 shell canvas, #141416 flat cards with 1dp #2A2A2E hairlines,
 * pure-white primary CTA pills, and electric-green #00D647 positive action pills.
 */
private val DarkPicoboomColors = PicoboomColors(
    isDark = true,
    stageBg = PureBlack,
    panelBg = DarkCardSurface,
    panelTopHighlight = PureWhite.copy(alpha = 0.06f),
    primaryText = PureWhite,
    secondaryText = DarkSubtitleText,
    mutedCaption = DarkMutedCaption,
    borderInk = DarkSubtleBorder,
    surfaceCard = DarkCardSurface,
    surfaceInput = DarkInputSurface,
    subtleBorder = DarkSubtleBorder,
    divider = DarkDividerLine,
    pillMutedBg = DarkPillMuted,
    highContrastCtaBg = PureWhite,
    highContrastCtaFg = PureBlack,
    electricGreen = PicoElectricGreen,
    crimsonSplash = PicoCrimsonSplash
)

/**
 * Unified Clean Light Theme with crisp contrast and matching flat Picoboom minimalism.
 */
private val LightPicoboomColors = PicoboomColors(
    isDark = false,
    stageBg = LightStageCanvas,
    panelBg = LightCardSurface,
    panelTopHighlight = PureWhite.copy(alpha = 0.45f),
    primaryText = RichInk,
    secondaryText = LightSubtitleText,
    mutedCaption = LightMutedCaption,
    borderInk = LightSubtleBorder,
    surfaceCard = LightCardSurface,
    surfaceInput = LightInputSurface,
    subtleBorder = LightSubtleBorder,
    divider = LightDividerLine,
    pillMutedBg = LightPillMuted,
    highContrastCtaBg = RichInk,
    highContrastCtaFg = PureWhite,
    electricGreen = PicoElectricGreen,
    crimsonSplash = PicoCrimsonSplash
)

val LocalPicoboomColors = staticCompositionLocalOf { DarkPicoboomColors }

object PicoboomTheme {
    val colors: PicoboomColors
        @Composable
        get() = LocalPicoboomColors.current
}

private val DarkPicoboomMaterialScheme = darkColorScheme(
    primary = PureWhite,
    onPrimary = PureBlack,
    primaryContainer = DarkCardSurface,
    onPrimaryContainer = PureWhite,
    secondary = PicoElectricGreen,
    onSecondary = RichInk,
    secondaryContainer = DarkPillMuted,
    onSecondaryContainer = PureWhite,
    tertiary = PicoCrimsonSplash,
    onTertiary = PureWhite,
    tertiaryContainer = DarkInputSurface,
    onTertiaryContainer = PureWhite,
    background = PureBlack,
    onBackground = PureWhite,
    surface = DarkCardSurface,
    onSurface = PureWhite,
    surfaceVariant = DarkInputSurface,
    onSurfaceVariant = DarkSubtitleText,
    outline = DarkSubtleBorder,
    error = PicoMagenta,
    onError = PureWhite
)

private val LightPicoboomMaterialScheme = lightColorScheme(
    primary = RichInk,
    onPrimary = PureWhite,
    primaryContainer = LightCardSurface,
    onPrimaryContainer = RichInk,
    secondary = PicoElectricGreen,
    onSecondary = RichInk,
    secondaryContainer = LightPillMuted,
    onSecondaryContainer = RichInk,
    tertiary = PicoCrimsonSplash,
    onTertiary = PureWhite,
    tertiaryContainer = LightInputSurface,
    onTertiaryContainer = RichInk,
    background = LightStageCanvas,
    onBackground = RichInk,
    surface = LightCardSurface,
    onSurface = RichInk,
    surfaceVariant = LightInputSurface,
    onSurfaceVariant = LightSubtitleText,
    outline = LightSubtleBorder,
    error = PicoMagenta,
    onError = PureWhite
)

@Composable
fun TruthOrDareTheme(
    darkTheme: Boolean = true,
    content: @Composable () -> Unit
) {
    val picoColors = if (darkTheme) DarkPicoboomColors else LightPicoboomColors
    val materialScheme = if (darkTheme) DarkPicoboomMaterialScheme else LightPicoboomMaterialScheme

    CompositionLocalProvider(LocalPicoboomColors provides picoColors) {
        MaterialTheme(
            colorScheme = materialScheme,
            typography = AppTypography,
            content = content
        )
    }
}
