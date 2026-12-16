package com.example.ui.theme

import androidx.compose.material3.Typography
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.font.Font
import androidx.compose.ui.text.font.FontFamily
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.sp
import com.example.R

/**
 * Authentic Picoboom 3-Tier Typography System:
 *
 * 1. UiSansFontFamily (Montserrat + Cal Sans):
 *    - Normal (400) / Medium (500): Crisp, airy Regular Montserrat for body copy,
 *      subtitles, captions, section micro-headers ("Preferences"), and hints.
 *    - SemiBold (600) / Bold (700) / ExtraBold (800): True geometric SemiBold/Bold Cal Sans
 *      for pill buttons ("Play", "Start!", "Got it!", "Quit", "Keep Playing"), subheadings
 *      ("Party games classics"), settings row labels ("Flashing Lights"), and badges.
 */
val UiSansFontFamily = FontFamily(
    Font(resId = R.font.montserrat, weight = FontWeight.Normal),
    Font(resId = R.font.montserrat, weight = FontWeight.Medium),
    Font(resId = R.font.cal_sans, weight = FontWeight.SemiBold),
    Font(resId = R.font.cal_sans, weight = FontWeight.Bold),
    Font(resId = R.font.cal_sans, weight = FontWeight.ExtraBold)
)

/**
 * 2. PicoHeadlineFontFamily (Archivo Black):
 *    Ultra-wide, chunky native Black (900) geometric sans matching Picoboom's
 *    game card titles ("TRUTH or DARE", "IMPOSTER CLASSIC", "COLOR HUNT"),
 *    lobby hero titles, variant card titles ("CLASSIC", "FAST"), big screen headings
 *    ("Public rooms", "Who's playing?"), and big active gameplay prompt headlines.
 */
val PicoHeadlineFontFamily = FontFamily(
    Font(resId = R.font.archivo_black, weight = FontWeight.Normal)
)

/**
 * 3. PicoDisplayFontFamily (Bungee):
 *    Chamfered blocky arcade display lettering reserved strictly for:
 *    - DEEP GAME brand wordmark (Splash, Hub top-left, active gameplay watermark)
 *    - Modal & bottom-sheet impact headers ("QUIT GAME?", "USE YOUR CAMERA?", "CONSEQUENCE!")
 *    - Giant digital countdown timers ("00:29", "3", "2", "1")
 */
val PicoDisplayFontFamily = FontFamily(
    Font(resId = R.font.bungee, weight = FontWeight.Normal)
)

/**
 * Unified bridges so every existing screen across all 17 game modes inherits the
 * exact same Montserrat geometric family with proper Regular vs. Bold weight contrast.
 */
val RubikFontFamily = UiSansFontFamily
val NunitoFontFamily = UiSansFontFamily
val PicoChunkyFontFamily = PicoHeadlineFontFamily

/**
 * Material 3 Typography scale calibrated to Picoboom's exact hierarchy:
 * - Display Large/Medium: Bungee (brand mark, modal impact, timers)
 * - Display Small / Headline Large: Archivo Black (page titles, variant titles, hero prompts)
 * - Headline Medium / Title Large/Medium/Small: Montserrat Bold (subheadings, settings rows, cards)
 * - Body Large/Medium/Small: Montserrat Regular (clean readable body text & captions)
 * - Label Large: Montserrat Bold (pill buttons & CTAs)
 */
val AppTypography = Typography(
    displayLarge = TextStyle(
        fontFamily = PicoDisplayFontFamily,
        fontWeight = FontWeight.Normal,
        fontSize = 44.sp,
        lineHeight = 46.sp,
        letterSpacing = (-0.4).sp
    ),
    displayMedium = TextStyle(
        fontFamily = PicoDisplayFontFamily,
        fontWeight = FontWeight.Normal,
        fontSize = 32.sp,
        lineHeight = 35.sp,
        letterSpacing = (-0.3).sp
    ),
    displaySmall = TextStyle(
        fontFamily = PicoHeadlineFontFamily,
        fontWeight = FontWeight.Normal,
        fontSize = 30.sp,
        lineHeight = 33.sp,
        letterSpacing = (-0.6).sp
    ),
    headlineLarge = TextStyle(
        fontFamily = PicoHeadlineFontFamily,
        fontWeight = FontWeight.Normal,
        fontSize = 28.sp,
        lineHeight = 32.sp,
        letterSpacing = (-0.5).sp
    ),
    headlineMedium = TextStyle(
        fontFamily = UiSansFontFamily,
        fontWeight = FontWeight.Bold,
        fontSize = 22.sp,
        lineHeight = 28.sp,
        letterSpacing = (-0.3).sp
    ),
    headlineSmall = TextStyle(
        fontFamily = UiSansFontFamily,
        fontWeight = FontWeight.Bold,
        fontSize = 19.sp,
        lineHeight = 25.sp,
        letterSpacing = (-0.25).sp
    ),
    titleLarge = TextStyle(
        fontFamily = UiSansFontFamily,
        fontWeight = FontWeight.Bold,
        fontSize = 19.sp,
        lineHeight = 25.sp,
        letterSpacing = (-0.25).sp
    ),
    titleMedium = TextStyle(
        fontFamily = UiSansFontFamily,
        fontWeight = FontWeight.Bold,
        fontSize = 16.sp,
        lineHeight = 22.sp,
        letterSpacing = (-0.15).sp
    ),
    titleSmall = TextStyle(
        fontFamily = UiSansFontFamily,
        fontWeight = FontWeight.Bold,
        fontSize = 14.sp,
        lineHeight = 19.sp,
        letterSpacing = (-0.1).sp
    ),
    bodyLarge = TextStyle(
        fontFamily = UiSansFontFamily,
        fontWeight = FontWeight.Normal,
        fontSize = 16.sp,
        lineHeight = 22.sp,
        letterSpacing = 0.sp
    ),
    bodyMedium = TextStyle(
        fontFamily = UiSansFontFamily,
        fontWeight = FontWeight.Normal,
        fontSize = 14.sp,
        lineHeight = 20.sp,
        letterSpacing = 0.sp
    ),
    bodySmall = TextStyle(
        fontFamily = UiSansFontFamily,
        fontWeight = FontWeight.Normal,
        fontSize = 13.sp,
        lineHeight = 18.sp,
        letterSpacing = 0.sp
    ),
    labelLarge = TextStyle(
        fontFamily = UiSansFontFamily,
        fontWeight = FontWeight.Bold,
        fontSize = 17.sp,
        lineHeight = 21.sp,
        letterSpacing = (-0.2).sp
    ),
    labelMedium = TextStyle(
        fontFamily = UiSansFontFamily,
        fontWeight = FontWeight.Normal,
        fontSize = 13.sp,
        lineHeight = 17.sp,
        letterSpacing = 0.sp
    ),
    labelSmall = TextStyle(
        fontFamily = UiSansFontFamily,
        fontWeight = FontWeight.Bold,
        fontSize = 11.sp,
        lineHeight = 14.sp,
        letterSpacing = 0.1.sp
    )
)
