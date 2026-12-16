package com.example.ui.components

import androidx.compose.ui.graphics.Color
import com.example.ui.theme.PicoCobalt
import com.example.ui.theme.PicoGold
import com.example.ui.theme.PicoLime
import com.example.ui.theme.PicoMagenta
import com.example.ui.theme.PicoTangerine
import com.example.ui.theme.PicoTeal
import com.example.ui.theme.PicoViolet
import com.example.viewmodel.MainGameMode

enum class VariantPropKind {
    CARDS_FAN,
    CUSTOM_DECK_BOX,
    DIAL_GAUGE,
    TROPHY_STAR,
    PHONE_FILTER,
    PAPER_CARD,
    MASK_STACK,
    STOPWATCH_BOLT,
    SKETCHBOOK_BRUSH,
    WIFI_SYNC_PHONES,
    CIPHER_RADIO,
    LOCK_SCREEN,
    COUNCIL_SCROLL,
    CROWD_HOODS,
    MAGNIFIER_BADGE,
    DIAMOND_HEIST,
    CLOVER_TILE,
    LANTERN_STACK,
    DIAL_LEVELS,
    HEART_CUP,
    MIC_RIBBON,
    GLOBE_DECK,
    GOLD_COIN,
    BOLT_STAKES,
    TAP_ARROWS,
    TILT_HEADSET,
    JESTER_BELL,
    LIGHTNING_DECK,
    SHIELD_BALLOT,
    SPY_GRID,
    WORD_BANK_TRAY,
    EYE_DOMINO,
    SHADOW_FLAME,
    COLOR_RETICLE,
    COLOR_PALETTE_CROWN,
    WALL_SILHOUETTE,
    STOPWATCH_POSE,
    BANANA_FUSE_BOMB,
    CHAOS_STUNT_CARD
}

data class ModeVariantSpec(
    val id: String,
    val title: String,
    val subtitle: String,
    val cardColor: Color,
    val propKind: VariantPropKind,
    val requiresPairing: Boolean = false
)

data class ModeSelectorItem(
    val mode: MainGameMode,
    val title: String,
    val subtitle: String,
    val heroAccentColor: Color,
    val titleAccentColor: Color,
    val mascot: MascotKind,
    val testTag: String,
    val variants: List<ModeVariantSpec>
)

object ModeVariantRegistry {
    val ALL_ITEMS: List<ModeSelectorItem> = listOf(
        // Mode 1 (Truth or Dare): #FF0055 + #FFD200
        ModeSelectorItem(
            mode = MainGameMode.TRUTH_OR_DARE,
            title = "Truth or Dare",
            subtitle = "Truths, dares & twists",
            heroAccentColor = PicoMagenta,
            titleAccentColor = PicoGold,
            mascot = MascotKind.BLAZE_STAR,
            testTag = "mode_tod_card",
            variants = listOf(
                ModeVariantSpec(
                    id = "tod_classic_circle",
                    title = "CLASSIC CIRCLE",
                    subtitle = "Turns & Dares",
                    cardColor = PicoMagenta,
                    propKind = VariantPropKind.CARDS_FAN
                ),
                ModeVariantSpec(
                    id = "tod_custom_deck",
                    title = "CUSTOM DECK",
                    subtitle = "Your Prompts",
                    cardColor = PicoGold,
                    propKind = VariantPropKind.CUSTOM_DECK_BOX
                )
            )
        ),
        // Mode 2 (Wavelength): #0066FF + #FFD200
        ModeSelectorItem(
            mode = MainGameMode.WAVELENGTH,
            title = "Wavelength",
            subtitle = "Read minds on a dial",
            heroAccentColor = PicoCobalt,
            titleAccentColor = PicoGold,
            mascot = MascotKind.WAVEY_DIAL,
            testTag = "mode_wavelength_card",
            variants = listOf(
                ModeVariantSpec(
                    id = "wave_team_dial",
                    title = "TEAM DIAL",
                    subtitle = "Classic Wheel",
                    cardColor = PicoCobalt,
                    propKind = VariantPropKind.DIAL_GAUGE
                ),
                ModeVariantSpec(
                    id = "wave_quick_coop",
                    title = "QUICK CO-OP",
                    subtitle = "High Score",
                    cardColor = PicoGold,
                    propKind = VariantPropKind.TROPHY_STAR
                )
            )
        ),
        // Mode 3 (Just One): #39E600 + #FFD200
        ModeSelectorItem(
            mode = MainGameMode.JUST_ONE,
            title = "Just One",
            subtitle = "Unique one-word clues",
            heroAccentColor = PicoLime,
            titleAccentColor = PicoGold,
            mascot = MascotKind.MYSTERY_CLUE,
            testTag = "mode_just_one_card",
            variants = listOf(
                ModeVariantSpec(
                    id = "just_one_phone_clues",
                    title = "PHONE CLUES",
                    subtitle = "Type & Filter",
                    cardColor = PicoLime,
                    propKind = VariantPropKind.PHONE_FILTER
                ),
                ModeVariantSpec(
                    id = "just_one_paper_table",
                    title = "PAPER / TABLE",
                    subtitle = "Word Card Only",
                    cardColor = PicoGold,
                    propKind = VariantPropKind.PAPER_CARD
                )
            )
        ),
        // Mode 4 (Monikers): #8C1AFF + #FFD200
        ModeSelectorItem(
            mode = MainGameMode.MONIKERS,
            title = "Monikers",
            subtitle = "3 rounds, 1 wild deck",
            heroAccentColor = PicoViolet,
            titleAccentColor = PicoGold,
            mascot = MascotKind.MONIKER_MASK,
            testTag = "mode_monikers_card",
            variants = listOf(
                ModeVariantSpec(
                    id = "monikers_full_deck",
                    title = "FULL DECK",
                    subtitle = "3 Rounds",
                    cardColor = PicoViolet,
                    propKind = VariantPropKind.MASK_STACK
                ),
                ModeVariantSpec(
                    id = "monikers_quick_party",
                    title = "QUICK PARTY",
                    subtitle = "20-Card Sprint",
                    cardColor = PicoGold,
                    propKind = VariantPropKind.STOPWATCH_BOLT
                )
            )
        ),
        // Mode 5 (Telestrations): #00D4AA + #FF0055
        ModeSelectorItem(
            mode = MainGameMode.TELESTRATIONS,
            title = "Telestrations",
            subtitle = "Draw, pass & guess",
            heroAccentColor = PicoTeal,
            titleAccentColor = PicoMagenta,
            mascot = MascotKind.DOODLE_BRUSH,
            testTag = "mode_telestrations_card",
            variants = listOf(
                ModeVariantSpec(
                    id = "telestrations_draw_guess",
                    title = "DRAW & GUESS",
                    subtitle = "Pass Chain",
                    cardColor = PicoTeal,
                    propKind = VariantPropKind.SKETCHBOOK_BRUSH
                ),
                ModeVariantSpec(
                    id = "telestrations_multi_phone",
                    title = "MULTI-PHONE",
                    subtitle = "Live Sync",
                    cardColor = PicoMagenta,
                    propKind = VariantPropKind.WIFI_SYNC_PHONES,
                    requiresPairing = true
                )
            )
        ),
        // Mode 6 (DeCrypto): #8C1AFF + #00D4AA
        ModeSelectorItem(
            mode = MainGameMode.DECRYPTO,
            title = "DeCrypto",
            subtitle = "Crack rival secret codes",
            heroAccentColor = PicoViolet,
            titleAccentColor = PicoTeal,
            mascot = MascotKind.CIPHER_BOT,
            testTag = "mode_decrypto_card",
            variants = listOf(
                ModeVariantSpec(
                    id = "decrypto_two_team_code",
                    title = "2-TEAM CODE",
                    subtitle = "Classic 4-Word",
                    cardColor = PicoViolet,
                    propKind = VariantPropKind.CIPHER_RADIO
                ),
                ModeVariantSpec(
                    id = "decrypto_multi_phone",
                    title = "MULTI-PHONE",
                    subtitle = "Private Screens",
                    cardColor = PicoTeal,
                    propKind = VariantPropKind.LOCK_SCREEN,
                    requiresPairing = true
                )
            )
        ),
        // Mode 7 (Secret Council): #FF5500 + #FFD200
        ModeSelectorItem(
            mode = MainGameMode.SECRET_COUNCIL,
            title = "Secret Council",
            subtitle = "Hidden roles & votes",
            heroAccentColor = PicoTangerine,
            titleAccentColor = PicoGold,
            mascot = MascotKind.COUNCIL_OWL,
            testTag = "mode_council_card",
            variants = listOf(
                ModeVariantSpec(
                    id = "council_5_6_players",
                    title = "5–6 PLAYERS",
                    subtitle = "Allies Known",
                    cardColor = PicoTangerine,
                    propKind = VariantPropKind.COUNCIL_SCROLL
                ),
                ModeVariantSpec(
                    id = "council_7_10_players",
                    title = "7–10 PLAYERS",
                    subtitle = "Blind Mastermind",
                    cardColor = PicoGold,
                    propKind = VariantPropKind.CROWD_HOODS
                )
            )
        ),
        // Mode 8 (Mystery Heist): #0066FF + #00D4AA
        ModeSelectorItem(
            mode = MainGameMode.MYSTERY_HEIST,
            title = "Mystery Heist",
            subtitle = "Catch the hidden thief",
            heroAccentColor = PicoCobalt,
            titleAccentColor = PicoTeal,
            mascot = MascotKind.HEIST_FOX,
            testTag = "mode_heist_card",
            variants = listOf(
                ModeVariantSpec(
                    id = "heist_standard",
                    title = "STANDARD",
                    subtitle = "Detective & Thief",
                    cardColor = PicoCobalt,
                    propKind = VariantPropKind.MAGNIFIER_BADGE
                ),
                ModeVariantSpec(
                    id = "heist_full_cast",
                    title = "FULL CAST",
                    subtitle = "+ Accomplice & Witness",
                    cardColor = PicoTeal,
                    propKind = VariantPropKind.DIAMOND_HEIST
                )
            )
        ),
        // Mode 9 (So Clover!): #39E600 + #00D4AA
        ModeSelectorItem(
            mode = MainGameMode.SO_CLOVER,
            title = "So Clover!",
            subtitle = "Link words on clovers",
            heroAccentColor = PicoLime,
            titleAccentColor = PicoTeal,
            mascot = MascotKind.CLOVER_BUDDY,
            testTag = "mode_clover_card",
            variants = listOf(
                ModeVariantSpec(
                    id = "clover_coop",
                    title = "CO-OP CLOVER",
                    subtitle = "Classic 2-Try",
                    cardColor = PicoLime,
                    propKind = VariantPropKind.CLOVER_TILE
                ),
                ModeVariantSpec(
                    id = "clover_multi_phone",
                    title = "MULTI-PHONE",
                    subtitle = "Live Clues",
                    cardColor = PicoTeal,
                    propKind = VariantPropKind.WIFI_SYNC_PHONES,
                    requiresPairing = true
                )
            )
        ),
        // Mode 10 (Deep Talks): #FF0055 + #FF5500
        ModeSelectorItem(
            mode = MainGameMode.DEEP_TALKS,
            title = "Deep Talks",
            subtitle = "Real heart-to-heart talks",
            heroAccentColor = PicoMagenta,
            titleAccentColor = PicoTangerine,
            mascot = MascotKind.DEEP_LANTERN,
            testTag = "mode_deep_talks_card",
            variants = listOf(
                ModeVariantSpec(
                    id = "deep_all_levels",
                    title = "ALL LEVELS",
                    subtitle = "Full Mix",
                    cardColor = PicoMagenta,
                    propKind = VariantPropKind.LANTERN_STACK
                ),
                ModeVariantSpec(
                    id = "deep_level_1_3",
                    title = "LEVEL 1–3",
                    subtitle = "Pick Depth",
                    cardColor = PicoTangerine,
                    propKind = VariantPropKind.DIAL_LEVELS
                ),
                ModeVariantSpec(
                    id = "deep_taglish",
                    title = "TAGLISH",
                    subtitle = "Pinoy Mix",
                    cardColor = PicoGold,
                    propKind = VariantPropKind.HEART_CUP
                )
            )
        ),
        // Mode 11 (Hugot): #FF0055 + #8C1AFF
        ModeSelectorItem(
            mode = MainGameMode.HUGOT,
            title = "Hugot",
            subtitle = "Drop your best hugot",
            heroAccentColor = PicoMagenta,
            titleAccentColor = PicoViolet,
            mascot = MascotKind.SPROUT_POET,
            testTag = "mode_hugot_card",
            variants = listOf(
                ModeVariantSpec(
                    id = "hugot_taglish_deck",
                    title = "TAGLISH DECK",
                    subtitle = "Pinoy Hugot",
                    cardColor = PicoMagenta,
                    propKind = VariantPropKind.MIC_RIBBON
                ),
                ModeVariantSpec(
                    id = "hugot_english_deck",
                    title = "ENGLISH DECK",
                    subtitle = "International",
                    cardColor = PicoViolet,
                    propKind = VariantPropKind.GLOBE_DECK
                ),
                ModeVariantSpec(
                    id = "hugot_multi_phone",
                    title = "MULTI-PHONE",
                    subtitle = "Live Hand",
                    cardColor = PicoTangerine,
                    propKind = VariantPropKind.WIFI_SYNC_PHONES,
                    requiresPairing = true
                )
            )
        ),
        // Mode 12 (Paranoia): #8C1AFF + #FFD200
        ModeSelectorItem(
            mode = MainGameMode.PARANOIA,
            title = "Paranoia",
            subtitle = "Whisper & flip the coin",
            heroAccentColor = PicoViolet,
            titleAccentColor = PicoGold,
            mascot = MascotKind.WHISPER_COIN,
            testTag = "mode_paranoia_card",
            variants = listOf(
                ModeVariantSpec(
                    id = "paranoia_50_50",
                    title = "50/50 COIN",
                    subtitle = "Classic Flip",
                    cardColor = PicoViolet,
                    propKind = VariantPropKind.GOLD_COIN
                ),
                ModeVariantSpec(
                    id = "paranoia_high_stakes",
                    title = "HIGH STAKES",
                    subtitle = "75% Reveal",
                    cardColor = PicoGold,
                    propKind = VariantPropKind.BOLT_STAKES
                )
            )
        ),
        // Mode 13 (Charades): #FFD200 + #FF5500
        ModeSelectorItem(
            mode = MainGameMode.CHARADES,
            title = "Charades",
            subtitle = "Act fast before time's up",
            heroAccentColor = PicoGold,
            titleAccentColor = PicoTangerine,
            mascot = MascotKind.MIME_CLAPPER,
            testTag = "mode_charades_card",
            variants = listOf(
                ModeVariantSpec(
                    id = "charades_tap_zones",
                    title = "TAP ZONES",
                    subtitle = "Pass / Got It",
                    cardColor = PicoGold,
                    propKind = VariantPropKind.TAP_ARROWS
                ),
                ModeVariantSpec(
                    id = "charades_tilt_mode",
                    title = "TILT MODE",
                    subtitle = "Forehead Tilt",
                    cardColor = PicoTangerine,
                    propKind = VariantPropKind.TILT_HEADSET
                )
            )
        ),
        // Mode 14 (Comedy God): #FFD200 + #FF0055
        ModeSelectorItem(
            mode = MainGameMode.COMEDY_GOD,
            title = "Comedy God",
            subtitle = "Write & vote punchlines",
            heroAccentColor = PicoGold,
            titleAccentColor = PicoMagenta,
            mascot = MascotKind.JESTER_CROWN,
            testTag = "mode_comedy_god_card",
            variants = listOf(
                ModeVariantSpec(
                    id = "comedy_custom_twist",
                    title = "CUSTOM TWIST",
                    subtitle = "Write Prompts",
                    cardColor = PicoGold,
                    propKind = VariantPropKind.JESTER_BELL,
                    requiresPairing = true
                ),
                ModeVariantSpec(
                    id = "comedy_quick_prompts",
                    title = "QUICK PROMPTS",
                    subtitle = "Starter Deck",
                    cardColor = PicoMagenta,
                    propKind = VariantPropKind.LIGHTNING_DECK,
                    requiresPairing = true
                )
            )
        ),
        // Mode 15 (Most Likely To): #00D4AA + #0066FF
        ModeSelectorItem(
            mode = MainGameMode.MOST_LIKELY_TO,
            title = "Most Likely To",
            subtitle = "Secret group spotlight vote",
            heroAccentColor = PicoTeal,
            titleAccentColor = PicoCobalt,
            mascot = MascotKind.SPOTLIGHT_BUD,
            testTag = "mode_most_likely_card",
            variants = listOf(
                ModeVariantSpec(
                    id = "most_likely_shield",
                    title = "1-PHONE SHIELD",
                    subtitle = "Secret Vote",
                    cardColor = PicoTeal,
                    propKind = VariantPropKind.SHIELD_BALLOT
                ),
                ModeVariantSpec(
                    id = "most_likely_multi_phone",
                    title = "MULTI-PHONE",
                    subtitle = "Live Vote",
                    cardColor = PicoCobalt,
                    propKind = VariantPropKind.WIFI_SYNC_PHONES,
                    requiresPairing = true
                )
            )
        ),
        // Mode 16 (Codenames): #0066FF + #FF0055
        ModeSelectorItem(
            mode = MainGameMode.CODENAMES,
            title = "Codenames",
            subtitle = "Spymasters link grid words",
            heroAccentColor = PicoCobalt,
            titleAccentColor = PicoMagenta,
            mascot = MascotKind.AGENT_SHADES,
            testTag = "mode_codenames_card",
            variants = listOf(
                ModeVariantSpec(
                    id = "codenames_multi_phone",
                    title = "MULTI-PHONE",
                    subtitle = "Spymaster Grid",
                    cardColor = PicoCobalt,
                    propKind = VariantPropKind.SPY_GRID,
                    requiresPairing = true
                ),
                ModeVariantSpec(
                    id = "codenames_custom_bank",
                    title = "CUSTOM BANK",
                    subtitle = "Your 25 Words",
                    cardColor = PicoMagenta,
                    propKind = VariantPropKind.WORD_BANK_TRAY,
                    requiresPairing = false
                )
            )
        ),
        // Mode 17 (Insider): #8C1AFF + #FF0055
        ModeSelectorItem(
            mode = MainGameMode.INSIDER,
            title = "Insider",
            subtitle = "Unmask who knew the word",
            heroAccentColor = PicoViolet,
            titleAccentColor = PicoMagenta,
            mascot = MascotKind.MYSTERY_MASK,
            testTag = "mode_insider_card",
            variants = listOf(
                ModeVariantSpec(
                    id = "insider_classic",
                    title = "CLASSIC INSIDER",
                    subtitle = "1 Hidden Insider",
                    cardColor = PicoViolet,
                    propKind = VariantPropKind.EYE_DOMINO
                ),
                ModeVariantSpec(
                    id = "insider_black",
                    title = "INSIDER BLACK",
                    subtitle = "Extra Roles",
                    cardColor = PicoMagenta,
                    propKind = VariantPropKind.SHADOW_FLAME
                )
            )
        ),
        // Mode 18 (Color Hunt): #00D4AA + #FF0055
        ModeSelectorItem(
            mode = MainGameMode.COLOR_HUNT,
            title = "Color Hunt",
            subtitle = "Snap real colors & score accuracy",
            heroAccentColor = PicoTeal,
            titleAccentColor = PicoGold,
            mascot = MascotKind.COLOR_CAM,
            testTag = "mode_color_hunt_card",
            variants = listOf(
                ModeVariantSpec(
                    id = "color_hunt_solo_sprint",
                    title = "QUICK HUE RACE",
                    subtitle = "Solo & Circle Turns",
                    cardColor = PicoTeal,
                    propKind = VariantPropKind.COLOR_RETICLE
                ),
                ModeVariantSpec(
                    id = "color_hunt_team_clash",
                    title = "RAINBOW BLITZ",
                    subtitle = "15s Speed Rounds",
                    cardColor = PicoMagenta,
                    propKind = VariantPropKind.COLOR_PALETTE_CROWN
                )
            )
        ),
        // Mode 19 (Hole in the Wall): #0066FF + #FFD200
        ModeSelectorItem(
            mode = MainGameMode.HOLE_IN_THE_WALL,
            title = "Hole in the Wall",
            subtitle = "Strike the cutout pose before SNAP",
            heroAccentColor = PicoCobalt,
            titleAccentColor = PicoGold,
            mascot = MascotKind.WALL_DANCER,
            testTag = "mode_hole_wall_card",
            variants = listOf(
                ModeVariantSpec(
                    id = "hole_wall_pose_classic",
                    title = "POSE CHALLENGE",
                    subtitle = "Freeze & Vote",
                    cardColor = PicoCobalt,
                    propKind = VariantPropKind.WALL_SILHOUETTE
                ),
                ModeVariantSpec(
                    id = "hole_wall_speed_wall",
                    title = "5-SEC CRUNCH",
                    subtitle = "Rapid Countdown",
                    cardColor = PicoViolet,
                    propKind = VariantPropKind.STOPWATCH_POSE
                )
            )
        ),
        // Mode 20 (Tik Tik Banana): #FFD200 + #FF5500
        ModeSelectorItem(
            mode = MainGameMode.TIK_TIK_BANANA,
            title = "Tik Tik Banana",
            subtitle = "Pass the ticking bomb before BOOM",
            heroAccentColor = PicoGold,
            titleAccentColor = PicoTangerine,
            mascot = MascotKind.BANANA_BOMB,
            testTag = "mode_tik_tik_banana_card",
            variants = listOf(
                ModeVariantSpec(
                    id = "banana_hot_potato",
                    title = "HOT POTATO",
                    subtitle = "15–45s Hidden Fuse",
                    cardColor = PicoGold,
                    propKind = VariantPropKind.BANANA_FUSE_BOMB
                ),
                ModeVariantSpec(
                    id = "banana_chaos_prompts",
                    title = "CHAOS STUNTS",
                    subtitle = "Wild Action Prompts",
                    cardColor = PicoTangerine,
                    propKind = VariantPropKind.CHAOS_STUNT_CARD
                )
            )
        )
    )
}
