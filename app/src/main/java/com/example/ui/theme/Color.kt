package com.example.ui.theme

import androidx.compose.ui.graphics.Color

// =========================================================================
// AUTHENTIC PICOBOOM DUAL-TIER COLOR SYSTEM
// Tier 1: Sleek OLED Dark (#000000) / Clean Light (#F5F5F8) App Shell
// Tier 2: Hyper-Saturated Vibrant Party Hues for Cards, Heroes & Gameplay
// =========================================================================

// 7 Vibrant Picoboom Chromatic Hues + Deep Shading Variants
val PicoGold = Color(0xFFFFD000)          // #FFD000 Vivid Sunburst Yellow (Hero accents, Imposter Online)
val PicoGoldDark = Color(0xFFD9A600)      // #D9A600 Deep Amber Gold

val PicoMagenta = Color(0xFFFF004C)       // #FF004C Hot Crimson-Pink (Splash, Split Modals, Imposter)
val PicoMagentaDark = Color(0xFFC4003A)   // #C4003A Deep Crimson

val PicoLime = Color(0xFF00D647)          // #00D647 Electric Picoboom Green (Got it!, Save, Create room, FAB)
val PicoLimeDark = Color(0xFF00A636)      // #00A636 Deep Emerald Green

val PicoCobalt = Color(0xFF007BFF)        // #007BFF Electric Cobalt Blue (Countdown, Truth, Teams)
val PicoCobaltDark = Color(0xFF0056B8)    // #0056B8 Deep Cobalt Blue

val PicoViolet = Color(0xFF9D00FF)        // #9D00FF Vivid Electric Violet (Pass the Bomb, Creative)
val PicoVioletDark = Color(0xFF6B00B8)    // #6B00B8 Deep Violet

val PicoTangerine = Color(0xFFFF5500)     // #FF5500 Blazing Orange (Truth or Dare, Warm Energy)
val PicoTangerineDark = Color(0xFFCC4200) // #CC4200 Deep Tangerine

val PicoTeal = Color(0xFF00C9A7)          // #00C9A7 Electric Mint-Teal (Wavelength, Deduction)
val PicoTealDark = Color(0xFF00967C)      // #00967C Deep Mint-Teal

// Signature Picoboom Interactive Accents (FAB / Toggle / Splash / Split Modal)
val PicoElectricGreen = Color(0xFF00D647) // #00D647 Primary green CTA, ON toggle, circular + FAB
val PicoElectricGreenDark = Color(0xFF00A636)
val PicoCrimsonSplash = Color(0xFFFF004C) // #FF004C Splash screen & split modal top banner
val PicoNeonYellow = Color(0xFFFFE600)    // #FFE600 Two-tone hero title bottom accent

// =========================================================================
// DEEP SHADED OUTLINES & HIGH-CONTRAST INK TOKENS
// =========================================================================
val PicoLimeLip = Color(0xFF007A28)       // Deep emerald accent
val PicoMagentaLip = Color(0xFF99002E)    // Deep crimson accent
val PicoGoldLip = Color(0xFFB37B00)       // Deep warm-amber accent
val PicoCobaltLip = Color(0xFF003D82)     // Deep sapphire accent
val PicoVioletLip = Color(0xFF52008A)     // Deep indigo-plum accent
val PicoTangerineLip = Color(0xFF9E3400)  // Deep rust accent
val PicoTealLip = Color(0xFF006B58)       // Deep jade accent
val SlateBorder = Color(0xFF2A2A2E)       // Sleek hairline border
val RichInk = Color(0xFF0E0E12)           // Crisp near-black ink for white pills & light mode

val PicoLimeText = RichInk                  // High-contrast near-black ink on #00D647 electric green (>= 9.8:1)
val PicoGoldText = Color(0xFF2B1C00)      // Crisp dark espresso ink on #FFD000 gold
val PicoTealText = Color(0xFF002B24)      // Deep jade ink on #00C9A7 teal

// Ink, Pure OLED Dark & Clean Light Neutrals
val JetInk = Color(0xFF000000)            // #000000 Comic outlines, visors, sticker title strokes
val PureBlack = Color(0xFF000000)         // #000000 Picoboom OLED Dark Shell Canvas
val PureWhite = Color(0xFFFFFFFF)         // #FFFFFF Primary CTA pills, titles & light cards

val DarkElevatedPanel = Color(0xFF121215) // Bottom sheets (Quit, Tutorial, Consequence, Look Away)
val DarkCardSurface = Color(0xFF141416)   // Settings cards, room cards, group cards
val DarkInputSurface = Color(0xFF1E1E22)  // Player name input fields
val DarkSubtleBorder = Color(0xFF2A2A2E)  // 1dp hairline border on dark surfaces
val DarkDividerLine = Color(0xFF232328)   // Internal divider inside dark cards
val DarkPillMuted = Color(0xFF242428)     // Charcoal secondary pill ("How to play", "Quit", disabled)
val DarkQuitPillBg = Color(0xFF2A2A2D)    // Minimalist Picoboom Quit sheet charcoal pill on #000000
val DarkFilterPillBg = Color(0xFF1C1C20)  // Inactive category filter pill
val DarkSubtitleText = Color(0xFFB4B4BE)  // Clean muted grey body text on dark
val DarkMutedCaption = Color(0xFF9696A2)  // Section headers ("Preferences"), placeholders, disabled text (>= 5.2:1)

val LightStageCanvas = Color(0xFFF5F5F8)  // Crisp off-white canvas in Light Mode
val LightCardSurface = Color(0xFFFFFFFF)  // Pure white cards in Light Mode
val LightInputSurface = Color(0xFFECECF2) // Clean soft-grey input well in Light Mode
val LightSubtleBorder = Color(0xFFDFDFE8) // 1dp hairline border in Light Mode
val LightDividerLine = Color(0xFFE8E8F0)  // Internal divider in Light Mode
val LightPillMuted = Color(0xFFE6E6EE)    // Secondary pill in Light Mode
val LightSubtitleText = Color(0xFF4E4E5C) // Secondary text in Light Mode
val LightMutedCaption = Color(0xFF5E5E6E) // Muted caption in Light Mode (>= 5.9:1 on #F5F5F8)

// =========================================================================
// SEMANTIC BRAND TOKEN MAPPINGS (BACKWARD-COMPATIBLE ACROSS ALL 17 MODES)
// =========================================================================

val WarmCreamBg = Color(0xFF141416)
val BrandSunnyYellow = PicoGold
val BrandSunnyYellowDark = PicoGoldDark
val BrandCoralPink = PicoMagenta
val BrandCoralPinkDark = PicoMagentaDark
val BrandSproutGreen = PicoLime
val BrandSproutGreenDark = PicoLimeDark
val BrandPeriwinkle = PicoCobalt
val BrandPeriwinkleDark = PicoCobaltDark
val BrandLavender = PicoViolet
val BrandLavenderDark = PicoVioletDark
val BrandSoftPink = PicoTangerine
val BrandSoftPinkDark = PicoTangerineDark
val BrandSkyBlue = PicoTeal
val BrandSkyBlueDark = PicoTealDark

// Comic Sticker Ink, Contours & Rocker Track
val ComicInk = JetInk
val PureWhiteContour = PureWhite
val RockerTrackDark = DarkPillMuted
val MutedInk = LightSubtitleText

// Semantic Gameplay & Board Tokens
val CrispWhite = PureWhite
val SoftWhite = PureWhite
val DarkInk = RichInk
val PitchBlack = PureBlack
val DarkCardBg = DarkCardSurface
val DarkCardLip = DarkSubtleBorder
val MutedText = DarkSubtitleText

// Picoboom Hue Aliases
val PicoRed = PicoMagenta
val PicoRedDark = PicoMagentaDark

val PicoOrange = PicoTangerine
val PicoOrangeDark = PicoTangerineDark

val PicoAmber = PicoGold
val PicoAmberDark = PicoGoldDark

val PicoGreen = PicoLime
val PicoGreenDark = PicoLimeDark

val PicoBlue = PicoCobalt
val PicoBlueDark = PicoCobaltDark

val PicoTealDarkInk = PicoTealText

val PicoPink = PicoMagenta
val PicoPinkDark = PicoMagentaDark

val PicoPurple = PicoViolet
val PicoPurpleDark = PicoVioletDark

val PicoCyan = PicoTeal
val PicoCyanDark = PicoTealDark

// Strong Saturated Ink/Board Variants
val DeepTruthBlue = PicoCobalt
val DeepDareRed = PicoMagenta
val DeepEmerald = PicoLime
val DeepViolet = PicoViolet

// Illustration & Foreground Aliases
val SproutLeaf = PicoLime
val SproutLeafLight = PicoTeal
val WarmCream = PureWhite
val WarmCreamLip = SlateBorder
val GlassWhite = Color(0x33FFFFFF)
val GlassWhiteStrong = Color(0x4DFFFFFF)
val GlassBorder = DarkSubtleBorder
val LightInkLip = SlateBorder
val DangerRed = PicoMagenta
val GoldStar = PicoGold

// High-Contrast Foreground Accents
val SkyBlueText = PicoCobalt
val CoralRedText = PicoMagenta
val MintGreenText = PicoElectricGreen
val SoftPinkText = PicoMagenta
val SkyCyanText = PicoTeal

// Semantic Screen Gradient Aliases
val IndigoTop = PureBlack
val VioletBottom = PureBlack
val IndigoSurface = PicoCobalt
val IndigoSurfaceBorder = PicoCobaltLip

val TruthTop = PicoCobalt
val TruthBottom = PicoCobaltDark
val TruthDarkLip = PicoCobaltLip

val DareTop = PicoMagenta
val DareBottom = PicoMagentaDark
val DareDarkLip = PicoMagentaLip

val FateTop = PicoGold
val FateBottom = PicoTangerine
val FateDarkLip = PicoGoldLip

val WaveTop = PicoCobalt
val WaveBottom = PicoTeal
val WaveDarkLip = PicoCobaltLip

// =========================================================================
// OUTLINE & CONTRAST LOCK HELPERS (>= 4.5:1)
// =========================================================================

fun isDarkSaturatedPicoboom(color: Color): Boolean =
    color == PicoMagenta || color == PicoMagentaDark ||
        color == PicoCrimsonSplash ||
        color == PicoCobalt || color == PicoCobaltDark ||
        color == PicoViolet || color == PicoVioletDark ||
        color == PicoTangerine || color == PicoTangerineDark ||
        color == PicoLime || color == PicoLimeDark ||
        color == PicoElectricGreen || color == PicoElectricGreenDark ||
        color == PureBlack || color == JetInk ||
        color == SlateBorder || color == RichInk ||
        color == DarkElevatedPanel || color == DarkCardSurface ||
        color == DarkInputSurface || color == DarkPillMuted ||
        color == DarkFilterPillBg

fun isBrightPicoboom(color: Color): Boolean =
    color == PicoGold || color == PicoGoldDark ||
        color == PicoNeonYellow ||
        color == PicoTeal || color == PicoTealDark ||
        color == PureWhite || color == LightStageCanvas ||
        color == LightCardSurface || color == LightInputSurface ||
        color == LightPillMuted || color == Color(0xFFFFF8D6)

fun picoboomOutlineFor(fill: Color, whiteFallback: Color = DarkSubtleBorder): Color = when (fill) {
    PicoLime, PicoLimeDark, PicoElectricGreen, PicoElectricGreenDark -> PicoLimeLip
    PicoMagenta, PicoMagentaDark, PicoCrimsonSplash -> PicoMagentaLip
    PicoGold, PicoGoldDark, PicoNeonYellow -> PicoGoldLip
    PicoCobalt, PicoCobaltDark -> PicoCobaltLip
    PicoViolet, PicoVioletDark -> PicoVioletLip
    PicoTangerine, PicoTangerineDark -> PicoTangerineLip
    PicoTeal, PicoTealDark -> PicoTealLip
    DarkCardSurface, DarkElevatedPanel, DarkInputSurface, DarkPillMuted, DarkFilterPillBg, PureBlack -> DarkSubtleBorder
    PureWhite, LightStageCanvas, LightCardSurface, LightInputSurface, LightPillMuted -> whiteFallback
    Color(0xFFFFF8D6) -> PicoGoldLip
    else -> {
        val lum = 0.299f * fill.red + 0.587f * fill.green + 0.114f * fill.blue
        if (lum > 0.88f && (maxOf(fill.red, fill.green, fill.blue) - minOf(fill.red, fill.green, fill.blue)) < 0.12f) {
            whiteFallback
        } else {
            Color(
                red = (fill.red * 0.55f).coerceIn(0f, 1f),
                green = (fill.green * 0.55f).coerceIn(0f, 1f),
                blue = (fill.blue * 0.55f).coerceIn(0f, 1f),
                alpha = 1f
            )
        }
    }
}

fun picoboomTextShadowOn(fill: Color): Color = picoboomOutlineFor(fill, SlateBorder)

fun picoboomForegroundOn(background: Color, isDarkTheme: Boolean = true): Color = when {
    background == PicoLime || background == PicoLimeDark ||
        background == PicoElectricGreen || background == PicoElectricGreenDark ||
        background == PicoTangerine -> RichInk
    isDarkSaturatedPicoboom(background) -> PureWhite
    background == PicoGold || background == PicoGoldDark || background == PicoNeonYellow -> PicoGoldText
    background == PicoTeal || background == PicoTealDark -> PicoTealText
    isBrightPicoboom(background) -> RichInk
    else -> {
        val lum = 0.299f * background.red + 0.587f * background.green + 0.114f * background.blue
        if (lum < 0.52f) PureWhite else RichInk
    }
}

fun picoboomSubtitleOn(background: Color, isDarkTheme: Boolean = true): Color = when {
    background == PureBlack || background == DarkElevatedPanel || background == DarkCardSurface || background == JetInk -> DarkSubtitleText
    background == PureWhite || background == LightCardSurface || background == LightStageCanvas -> LightSubtitleText
    background == PicoLime || background == PicoLimeDark ||
        background == PicoElectricGreen || background == PicoElectricGreenDark ||
        background == PicoTangerine -> RichInk.copy(alpha = 0.86f)
    isDarkSaturatedPicoboom(background) -> PureWhite.copy(alpha = 0.94f)
    background == PicoGold || background == PicoGoldDark || background == PicoNeonYellow -> PicoGoldText.copy(alpha = 0.86f)
    background == PicoTeal || background == PicoTealDark -> PicoTealText.copy(alpha = 0.86f)
    isBrightPicoboom(background) -> LightSubtitleText
    else -> picoboomForegroundOn(background, isDarkTheme).copy(alpha = 0.88f)
}

fun picoboomSuccessTextOnStage(isDarkTheme: Boolean): Color =
    if (isDarkTheme) PicoElectricGreen else PicoLimeLip
