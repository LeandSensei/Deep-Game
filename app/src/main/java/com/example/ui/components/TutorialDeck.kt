package com.example.ui.components

import androidx.compose.animation.animateColorAsState
import androidx.compose.animation.core.FastOutSlowInEasing
import androidx.compose.animation.core.RepeatMode
import androidx.compose.animation.core.animateDpAsState
import androidx.compose.animation.core.animateFloat
import androidx.compose.animation.core.infiniteRepeatable
import androidx.compose.animation.core.rememberInfiniteTransition
import androidx.compose.animation.core.spring
import androidx.compose.animation.core.tween
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.WindowInsets
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.safeDrawing
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.layout.windowInsetsPadding
import androidx.compose.foundation.pager.HorizontalPager
import androidx.compose.foundation.pager.rememberPagerState
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.foundation.clickable
import androidx.compose.foundation.interaction.MutableInteractionSource
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.scale
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextDecoration
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.compose.ui.window.Dialog
import androidx.compose.ui.window.DialogProperties
import com.example.ui.theme.DarkElevatedPanel
import com.example.ui.theme.PicoElectricGreen
import com.example.ui.theme.PicoHeadlineFontFamily
import com.example.ui.theme.PureBlack
import com.example.ui.theme.UiSansFontFamily
import com.example.data.LocalReducedMotion
import com.example.ui.theme.BrandCoralPink
import com.example.ui.theme.BrandPeriwinkle
import com.example.ui.theme.BrandSkyBlue
import com.example.ui.theme.BrandSoftPink
import com.example.ui.theme.BrandSproutGreen
import com.example.ui.theme.BrandSunnyYellow
import com.example.ui.theme.ComicInk
import com.example.ui.theme.CrispWhite
import com.example.ui.theme.DarkCardBg
import com.example.ui.theme.DarkInk
import com.example.ui.theme.JetInk
import com.example.ui.theme.LightInkLip
import com.example.ui.theme.NunitoFontFamily
import com.example.ui.theme.PicoAmber
import com.example.ui.theme.PicoBlue
import com.example.ui.theme.PicoCobalt
import com.example.ui.theme.PicoGold
import com.example.ui.theme.PicoGreen
import com.example.ui.theme.PicoGoldLip
import com.example.ui.theme.PicoLime
import com.example.ui.theme.PicoLimeText
import com.example.ui.theme.PicoMagenta
import com.example.ui.theme.PicoOrange
import com.example.ui.theme.PicoPink
import com.example.ui.theme.PicoPurple
import com.example.ui.theme.PicoRed
import com.example.ui.theme.PicoTangerine
import com.example.ui.theme.PicoTeal
import com.example.ui.theme.PicoViolet
import com.example.ui.theme.PicoboomTheme
import com.example.ui.theme.PitchBlack
import com.example.ui.theme.PureWhite
import com.example.ui.theme.RichInk
import com.example.ui.theme.RockerTrackDark
import com.example.ui.theme.RubikFontFamily
import com.example.ui.theme.SlateBorder
import com.example.ui.theme.WarmCream
import com.example.ui.theme.WarmCreamBg
import com.example.ui.theme.WarmCreamLip
import com.example.ui.theme.picoboomForegroundOn
import com.example.ui.theme.picoboomOutlineFor
import com.example.ui.theme.picoboomSubtitleOn
import com.example.viewmodel.MainGameMode
import kotlinx.coroutines.launch
import kotlin.math.PI
import kotlin.math.cos
import kotlin.math.sin

private enum class TutorialVisualKind {
    TOD_PLAYERS,
    TOD_FLIP_CARD,
    TOD_STREAK,
    TOD_CONSEQUENCE,
    WAVE_SHUTTER,
    WAVE_CLUE,
    WAVE_NEEDLE,
    WAVE_SCORE,
    JO_GUESSER,
    JO_FIVE_WORDS,
    JO_CLUES_MODE,
    JO_STRIKE_DUPES,
    MO_TEAMS,
    MO_ROUND_1,
    MO_ROUND_2,
    MO_ROUND_3,
    TE_DRAW,
    TE_GUESS,
    TE_CHAIN,
    DE_CODE,
    DE_CLUES,
    DE_INTERCEPT,
    SC_ROLES,
    SC_VOTE,
    SC_ENACT,
    MH_NIGHT,
    MH_TILES,
    MH_ACCUSE,
    CL_WRITE,
    CL_ROTATE,
    CL_SCORE,
    DT_LEVELS,
    DT_PASS,
    DT_WILDCARD,
    DT_COMFORT,
    HG_PROMPT,
    HG_WORD_HAND,
    HG_MASTER_PICK,
    PA_WHISPER,
    PA_COIN_FLIP,
    PA_RESULT,
    CH_TILT_OR_TAP,
    CH_TIMER,
    CG_PROMPTS,
    CG_DERANGE,
    CG_VOTE,
    ML_PROMPT,
    ML_TALLY,
    ML_CONSEQUENCE,
    CN_TEAMS,
    CN_SPYMASTER,
    CN_LOCKOUT,
    IN_ROLES,
    IN_QUIZ,
    IN_DEDUCTION,
    IN_BLACK_MODE,
    CH_TARGET,
    CH_RETICLE,
    CH_COMPARE,
    HW_CUTOUT,
    HW_FLASH,
    HW_VOTE,
    TB_FUSE,
    TB_PASS,
    TB_BOOM
}

private data class TutorialCardSpec(
    val stepTitle: String,
    val oneLineHint: String,
    val cardColor: Color,
    val mascot: MascotKind,
    val mood: MascotMood,
    val visual: TutorialVisualKind
)

private fun cardsForMode(mode: MainGameMode): List<TutorialCardSpec> = when (mode) {
    MainGameMode.TRUTH_OR_DARE -> listOf(
        TutorialCardSpec(
            stepTitle = "PICK PLAYERS",
            oneLineHint = "Select a saved group and tap who goes first.",
            cardColor = PicoOrange,
            mascot = MascotKind.BLAZE_STAR,
            mood = MascotMood.CELEBRATING,
            visual = TutorialVisualKind.TOD_PLAYERS
        ),
        TutorialCardSpec(
            stepTitle = "TRUTH OR DARE",
            oneLineHint = "Pass the phone and draw a card each turn.",
            cardColor = PicoBlue,
            mascot = MascotKind.BLAZE_STAR,
            mood = MascotMood.NEUTRAL,
            visual = TutorialVisualKind.TOD_FLIP_CARD
        ),
        TutorialCardSpec(
            stepTitle = "2-DARE STREAK",
            oneLineHint = "Two Dares in a row unlocks Consequence.",
            cardColor = PicoRed,
            mascot = MascotKind.BLAZE_STAR,
            mood = MascotMood.ALERT,
            visual = TutorialVisualKind.TOD_STREAK
        ),
        TutorialCardSpec(
            stepTitle = "LIVE CONSEQUENCE",
            oneLineHint = "Wheel picks a friend to ask anything live!",
            cardColor = PicoOrange,
            mascot = MascotKind.BLAZE_STAR,
            mood = MascotMood.CELEBRATING,
            visual = TutorialVisualKind.TOD_CONSEQUENCE
        )
    )
    MainGameMode.WAVELENGTH -> listOf(
        TutorialCardSpec(
            stepTitle = "PSYCHIC PEEKS",
            oneLineHint = "Only the Psychic peeks under the dial shutter.",
            cardColor = PicoGreen,
            mascot = MascotKind.WAVEY_DIAL,
            mood = MascotMood.ALERT,
            visual = TutorialVisualKind.WAVE_SHUTTER
        ),
        TutorialCardSpec(
            stepTitle = "SPEAK 1 CLUE",
            oneLineHint = "Hide the target, then give one verbal clue.",
            cardColor = PicoBlue,
            mascot = MascotKind.WAVEY_DIAL,
            mood = MascotMood.NEUTRAL,
            visual = TutorialVisualKind.WAVE_CLUE
        ),
        TutorialCardSpec(
            stepTitle = "DRAG THE NEEDLE",
            oneLineHint = "Everyone debates and slides the 180° needle.",
            cardColor = PicoTeal,
            mascot = MascotKind.WAVEY_DIAL,
            mood = MascotMood.NEUTRAL,
            visual = TutorialVisualKind.WAVE_NEEDLE
        ),
        TutorialCardSpec(
            stepTitle = "REVEAL & SCORE",
            oneLineHint = "Open the shutter to score up to 4 points.",
            cardColor = PicoGreen,
            mascot = MascotKind.WAVEY_DIAL,
            mood = MascotMood.CELEBRATING,
            visual = TutorialVisualKind.WAVE_SCORE
        )
    )
    MainGameMode.JUST_ONE -> listOf(
        TutorialCardSpec(
            stepTitle = "TAP THE GUESSER",
            oneLineHint = "Pick who guesses — others give 1-word clues.",
            cardColor = PicoBlue,
            mascot = MascotKind.MYSTERY_CLUE,
            mood = MascotMood.NEUTRAL,
            visual = TutorialVisualKind.JO_GUESSER
        ),
        TutorialCardSpec(
            stepTitle = "PICK 1 TO 5",
            oneLineHint = "Hide from the Guesser and pick a secret word.",
            cardColor = PicoOrange,
            mascot = MascotKind.MYSTERY_CLUE,
            mood = MascotMood.ALERT,
            visual = TutorialVisualKind.JO_FIVE_WORDS
        ),
        TutorialCardSpec(
            stepTitle = "PHONE OR PAPER",
            oneLineHint = "Enter clues on phone or write on paper.",
            cardColor = PicoGreen,
            mascot = MascotKind.MYSTERY_CLUE,
            mood = MascotMood.CELEBRATING,
            visual = TutorialVisualKind.JO_CLUES_MODE
        ),
        TutorialCardSpec(
            stepTitle = "CROSS OUT DUPES",
            oneLineHint = "Tap identical clues to cancel before guessing!",
            cardColor = PicoRed,
            mascot = MascotKind.MYSTERY_CLUE,
            mood = MascotMood.ALERT,
            visual = TutorialVisualKind.JO_STRIKE_DUPES
        )
    )
    MainGameMode.MONIKERS -> listOf(
        TutorialCardSpec(
            stepTitle = "TEAMS & CURATED DECK",
            oneLineHint = "Pick Teams or Co-op, timer, and 20–30 shared cards.",
            cardColor = PicoPink,
            mascot = MascotKind.MONIKER_MASK,
            mood = MascotMood.NEUTRAL,
            visual = TutorialVisualKind.MO_TEAMS
        ),
        TutorialCardSpec(
            stepTitle = "ROUND 1: SAY ANYTHING",
            oneLineHint = "Use any words or clues — just don't say the card name!",
            cardColor = PicoBlue,
            mascot = MascotKind.MONIKER_MASK,
            mood = MascotMood.CELEBRATING,
            visual = TutorialVisualKind.MO_ROUND_1
        ),
        TutorialCardSpec(
            stepTitle = "ROUND 2: ONE WORD",
            oneLineHint = "Same cards reshuffled — speak ONLY ONE single word!",
            cardColor = PicoOrange,
            mascot = MascotKind.MONIKER_MASK,
            mood = MascotMood.ALERT,
            visual = TutorialVisualKind.MO_ROUND_2
        ),
        TutorialCardSpec(
            stepTitle = "ROUND 3: CHARADES",
            oneLineHint = "Act it out silently — zero words or sounds allowed!",
            cardColor = PicoGreen,
            mascot = MascotKind.MONIKER_MASK,
            mood = MascotMood.CELEBRATING,
            visual = TutorialVisualKind.MO_ROUND_3
        )
    )
    MainGameMode.TELESTRATIONS -> listOf(
        TutorialCardSpec(
            stepTitle = "DRAW THE PROMPT",
            oneLineHint = "Peek at your prompt and sketch it fast with your finger.",
            cardColor = PicoOrange,
            mascot = MascotKind.DOODLE_BRUSH,
            mood = MascotMood.NEUTRAL,
            visual = TutorialVisualKind.TE_DRAW
        ),
        TutorialCardSpec(
            stepTitle = "PASS & GUESS",
            oneLineHint = "Next player sees only the drawing and types a guess.",
            cardColor = PicoBlue,
            mascot = MascotKind.DOODLE_BRUSH,
            mood = MascotMood.ALERT,
            visual = TutorialVisualKind.TE_GUESS
        ),
        TutorialCardSpec(
            stepTitle = "ALTERNATE TURNS",
            oneLineHint = "Keep alternating Draw → Guess around the whole circle.",
            cardColor = PicoTeal,
            mascot = MascotKind.DOODLE_BRUSH,
            mood = MascotMood.CELEBRATING,
            visual = TutorialVisualKind.TE_DRAW
        ),
        TutorialCardSpec(
            stepTitle = "HILARIOUS REVEAL",
            oneLineHint = "Flip through every sketchbook chain together!",
            cardColor = PicoPink,
            mascot = MascotKind.DOODLE_BRUSH,
            mood = MascotMood.CELEBRATING,
            visual = TutorialVisualKind.TE_CHAIN
        )
    )
    MainGameMode.DECRYPTO -> listOf(
        TutorialCardSpec(
            stepTitle = "4 SECRET WORDS",
            oneLineHint = "Each team guards 4 numbered keywords behind privacy screens.",
            cardColor = PicoTeal,
            mascot = MascotKind.CIPHER_BOT,
            mood = MascotMood.NEUTRAL,
            visual = TutorialVisualKind.DE_CODE
        ),
        TutorialCardSpec(
            stepTitle = "CLUE THE 3-DIGIT CODE",
            oneLineHint = "Encryptor gives 3 clues matching a secret 3-number order.",
            cardColor = PicoOrange,
            mascot = MascotKind.CIPHER_BOT,
            mood = MascotMood.ALERT,
            visual = TutorialVisualKind.DE_CLUES
        ),
        TutorialCardSpec(
            stepTitle = "INTERCEPT OR DECRYPT",
            oneLineHint = "Too obvious = rivals intercept. Too vague = miscommunication!",
            cardColor = PicoRed,
            mascot = MascotKind.CIPHER_BOT,
            mood = MascotMood.ALERT,
            visual = TutorialVisualKind.DE_INTERCEPT
        ),
        TutorialCardSpec(
            stepTitle = "2 TOKENS TO WIN",
            oneLineHint = "Win with 2 Interceptions — or avoid 2 Miscommunications!",
            cardColor = PicoGreen,
            mascot = MascotKind.CIPHER_BOT,
            mood = MascotMood.CELEBRATING,
            visual = TutorialVisualKind.DE_INTERCEPT
        )
    )
    MainGameMode.SECRET_COUNCIL -> listOf(
        TutorialCardSpec(
            stepTitle = "SECRET ROLES",
            oneLineHint = "Pass to peek: Builders vs. Saboteurs & 1 Mastermind.",
            cardColor = PicoPurple,
            mascot = MascotKind.COUNCIL_OWL,
            mood = MascotMood.NEUTRAL,
            visual = TutorialVisualKind.SC_ROLES
        ),
        TutorialCardSpec(
            stepTitle = "NOMINATE & VOTE",
            oneLineHint = "Chair picks a Co-Chair; everyone votes YES or NO.",
            cardColor = PicoBlue,
            mascot = MascotKind.COUNCIL_OWL,
            mood = MascotMood.ALERT,
            visual = TutorialVisualKind.SC_VOTE
        ),
        TutorialCardSpec(
            stepTitle = "PASS SECRET POLICIES",
            oneLineHint = "Chair discards 1 of 3; Co-Chair enacts 1 of 2 in private.",
            cardColor = PicoOrange,
            mascot = MascotKind.COUNCIL_OWL,
            mood = MascotMood.NEUTRAL,
            visual = TutorialVisualKind.SC_ENACT
        ),
        TutorialCardSpec(
            stepTitle = "COUNCIL SHOWDOWN",
            oneLineHint = "5 Builder policies win — or 6 Saboteur / Mastermind wins!",
            cardColor = PicoGreen,
            mascot = MascotKind.COUNCIL_OWL,
            mood = MascotMood.CELEBRATING,
            visual = TutorialVisualKind.SC_ENACT
        )
    )
    MainGameMode.MYSTERY_HEIST -> listOf(
        TutorialCardSpec(
            stepTitle = "NIGHT PHASE",
            oneLineHint = "Thief secretly picks 1 Clue + 1 Method from their own hand.",
            cardColor = PicoRed,
            mascot = MascotKind.HEIST_FOX,
            mood = MascotMood.ALERT,
            visual = TutorialVisualKind.MH_NIGHT
        ),
        TutorialCardSpec(
            stepTitle = "CONDITION TILES",
            oneLineHint = "Lead Detective marks 6 scene tiles without speaking a word.",
            cardColor = PicoTeal,
            mascot = MascotKind.HEIST_FOX,
            mood = MascotMood.NEUTRAL,
            visual = TutorialVisualKind.MH_TILES
        ),
        TutorialCardSpec(
            stepTitle = "COMPARE ALL HANDS",
            oneLineHint = "Inspect every suspect's 4 Clues & 4 Tools laid open on the table.",
            cardColor = PicoBlue,
            mascot = MascotKind.HEIST_FOX,
            mood = MascotMood.NEUTRAL,
            visual = TutorialVisualKind.MH_TILES
        ),
        TutorialCardSpec(
            stepTitle = "SPEND YOUR BADGE",
            oneLineHint = "Name the Suspect + Clue + Method inside 3 rounds to win!",
            cardColor = PicoGreen,
            mascot = MascotKind.HEIST_FOX,
            mood = MascotMood.CELEBRATING,
            visual = TutorialVisualKind.MH_ACCUSE
        )
    )
    MainGameMode.SO_CLOVER -> listOf(
        TutorialCardSpec(
            stepTitle = "WRITE 4 PAIR CLUES",
            oneLineHint = "Write 1 clue word for each outer word pair on your 2×2 Clover.",
            cardColor = PicoGreen,
            mascot = MascotKind.CLOVER_BUDDY,
            mood = MascotMood.NEUTRAL,
            visual = TutorialVisualKind.CL_WRITE
        ),
        TutorialCardSpec(
            stepTitle = "1 DECOY ADDED",
            oneLineHint = "Cards scramble with random turns + 1 extra decoy card!",
            cardColor = PicoTeal,
            mascot = MascotKind.CLOVER_BUDDY,
            mood = MascotMood.ALERT,
            visual = TutorialVisualKind.CL_ROTATE
        ),
        TutorialCardSpec(
            stepTitle = "PLACE & ROTATE 90°",
            oneLineHint = "Teammates tap to place cards and spin edges to match clues.",
            cardColor = PicoBlue,
            mascot = MascotKind.CLOVER_BUDDY,
            mood = MascotMood.CELEBRATING,
            visual = TutorialVisualKind.CL_ROTATE
        ),
        TutorialCardSpec(
            stepTitle = "2 ATTEMPTS TO SCORE",
            oneLineHint = "All 4 right = 6 pts, or fix missed slots on Attempt 2!",
            cardColor = PicoPink,
            mascot = MascotKind.CLOVER_BUDDY,
            mood = MascotMood.CELEBRATING,
            visual = TutorialVisualKind.CL_SCORE
        )
    )
    MainGameMode.DEEP_TALKS -> listOf(
        TutorialCardSpec(
            stepTitle = "3 WARM LEVELS",
            oneLineHint = "Start at Warm Up, Real Talk, Comfort, or Shuffle All.",
            cardColor = PicoTeal,
            mascot = MascotKind.DEEP_LANTERN,
            mood = MascotMood.WARM,
            visual = TutorialVisualKind.DT_LEVELS
        ),
        TutorialCardSpec(
            stepTitle = "STEP UP ANYTIME",
            oneLineHint = "Tap LEVEL UP whenever the table is ready to go deeper.",
            cardColor = PicoBlue,
            mascot = MascotKind.DEEP_LANTERN,
            mood = MascotMood.NEUTRAL,
            visual = TutorialVisualKind.DT_COMFORT
        ),
        TutorialCardSpec(
            stepTitle = "GROUP WILDCARDS",
            oneLineHint = "Wildcards invite everyone to share appreciation together.",
            cardColor = PicoOrange,
            mascot = MascotKind.DEEP_LANTERN,
            mood = MascotMood.CELEBRATING,
            visual = TutorialVisualKind.DT_WILDCARD
        ),
        TutorialCardSpec(
            stepTitle = "PASS WITH ZERO PRESSURE",
            oneLineHint = "Any speaker can tap PASS anytime — comfort always comes first.",
            cardColor = PicoPurple,
            mascot = MascotKind.DEEP_LANTERN,
            mood = MascotMood.WARM,
            visual = TutorialVisualKind.DT_PASS
        )
    )
    MainGameMode.HUGOT -> listOf(
        TutorialCardSpec(
            stepTitle = "HUGOT MASTER REVEALS",
            oneLineHint = "One rotating Master flips a funny situation or prompt card.",
            cardColor = PicoPink,
            mascot = MascotKind.SPROUT_POET,
            mood = MascotMood.NEUTRAL,
            visual = TutorialVisualKind.HG_PROMPT
        ),
        TutorialCardSpec(
            stepTitle = "PEEK YOUR 5 WORDS",
            oneLineHint = "Hold 5 private word cards — swap 1 card per round if needed.",
            cardColor = PicoOrange,
            mascot = MascotKind.SPROUT_POET,
            mood = MascotMood.ALERT,
            visual = TutorialVisualKind.HG_WORD_HAND
        ),
        TutorialCardSpec(
            stepTitle = "DELIVER YOUR LINE",
            oneLineHint = "Lock in 1 word and drop your most dramatic or witty hugot aloud!",
            cardColor = PicoBlue,
            mascot = MascotKind.SPROUT_POET,
            mood = MascotMood.WARM,
            visual = TutorialVisualKind.HG_PROMPT
        ),
        TutorialCardSpec(
            stepTitle = "CROWN THE WINNER",
            oneLineHint = "Master awards +1 pt to the best line — first to 5 pts wins!",
            cardColor = PicoGreen,
            mascot = MascotKind.SPROUT_POET,
            mood = MascotMood.CELEBRATING,
            visual = TutorialVisualKind.HG_MASTER_PICK
        )
    )
    MainGameMode.PARANOIA -> listOf(
        TutorialCardSpec(
            stepTitle = "SECRET QUESTION",
            oneLineHint = "Peek behind the privacy shield at a 'Who in this circle...' prompt.",
            cardColor = PicoAmber,
            mascot = MascotKind.WHISPER_COIN,
            mood = MascotMood.ALERT,
            visual = TutorialVisualKind.PA_WHISPER
        ),
        TutorialCardSpec(
            stepTitle = "WHISPER ONE NAME",
            oneLineHint = "Tap GOT IT and whisper your honest pick quietly to the next player.",
            cardColor = PicoOrange,
            mascot = MascotKind.WHISPER_COIN,
            mood = MascotMood.NEUTRAL,
            visual = TutorialVisualKind.PA_WHISPER
        ),
        TutorialCardSpec(
            stepTitle = "FLIP THE COIN",
            oneLineHint = "That friend flips the coin to see if the question goes public!",
            cardColor = PicoBlue,
            mascot = MascotKind.WHISPER_COIN,
            mood = MascotMood.ALERT,
            visual = TutorialVisualKind.PA_COIN_FLIP
        ),
        TutorialCardSpec(
            stepTitle = "HEADS OR TAILS?",
            oneLineHint = "HEADS reveals the question aloud — TAILS keeps it secret forever!",
            cardColor = PicoPurple,
            mascot = MascotKind.WHISPER_COIN,
            mood = MascotMood.CELEBRATING,
            visual = TutorialVisualKind.PA_RESULT
        )
    )
    MainGameMode.CHARADES -> listOf(
        TutorialCardSpec(
            stepTitle = "PICK DECK & TIMER",
            oneLineHint = "Choose categories like Pinoy Classics or Animals plus turn length.",
            cardColor = PicoOrange,
            mascot = MascotKind.MIME_CLAPPER,
            mood = MascotMood.NEUTRAL,
            visual = TutorialVisualKind.CH_TIMER
        ),
        TutorialCardSpec(
            stepTitle = "HOLD & ACT IT OUT",
            oneLineHint = "Hold the giant card facing the circle — everyone shouts guesses!",
            cardColor = PicoBlue,
            mascot = MascotKind.MIME_CLAPPER,
            mood = MascotMood.CELEBRATING,
            visual = TutorialVisualKind.CH_TILT_OR_TAP
        ),
        TutorialCardSpec(
            stepTitle = "LEFT PASS, RIGHT GOT IT",
            oneLineHint = "Tap left half to Pass or right half for Got It — or toggle Tilt!",
            cardColor = PicoGreen,
            mascot = MascotKind.MIME_CLAPPER,
            mood = MascotMood.ALERT,
            visual = TutorialVisualKind.CH_TILT_OR_TAP
        ),
        TutorialCardSpec(
            stepTitle = "BEAT THE CLOCK",
            oneLineHint = "Rack up as many points as you can before the top bar hits zero!",
            cardColor = PicoPink,
            mascot = MascotKind.MIME_CLAPPER,
            mood = MascotMood.CELEBRATING,
            visual = TutorialVisualKind.CH_TIMER
        )
    )
    MainGameMode.COMEDY_GOD -> listOf(
        TutorialCardSpec(
            stepTitle = "WRITE STARTER PROMPTS",
            oneLineHint = "Multi-phone! Every player adds 1–2 prompts or taps INSPIRE ME.",
            cardColor = PicoPurple,
            mascot = MascotKind.JESTER_CROWN,
            mood = MascotMood.NEUTRAL,
            visual = TutorialVisualKind.CG_PROMPTS
        ),
        TutorialCardSpec(
            stepTitle = "TYPE YOUR PUNCHLINE",
            oneLineHint = "Reader reads the prompt aloud; everyone submits a secret joke fast.",
            cardColor = PicoOrange,
            mascot = MascotKind.JESTER_CROWN,
            mood = MascotMood.ALERT,
            visual = TutorialVisualKind.CG_PROMPTS
        ),
        TutorialCardSpec(
            stepTitle = "SWAP & READ ALOUD",
            oneLineHint = "Every player receives someone else's answer — never your own!",
            cardColor = PicoTeal,
            mascot = MascotKind.JESTER_CROWN,
            mood = MascotMood.NEUTRAL,
            visual = TutorialVisualKind.CG_DERANGE
        ),
        TutorialCardSpec(
            stepTitle = "VOTE THE FUNNIEST",
            oneLineHint = "Vote in secret (own answer locked) — +1/vote & +2 top bonus!",
            cardColor = PicoGreen,
            mascot = MascotKind.JESTER_CROWN,
            mood = MascotMood.CELEBRATING,
            visual = TutorialVisualKind.CG_VOTE
        )
    )
    MainGameMode.MOST_LIKELY_TO -> listOf(
        TutorialCardSpec(
            stepTitle = "READ THE PROMPT",
            oneLineHint = "A wholesome 'Who is most likely to...' card lights up for all.",
            cardColor = PicoBlue,
            mascot = MascotKind.SPOTLIGHT_BUD,
            mood = MascotMood.NEUTRAL,
            visual = TutorialVisualKind.ML_PROMPT
        ),
        TutorialCardSpec(
            stepTitle = "SECRET CIRCLE VOTE",
            oneLineHint = "Vote simultaneously across phones or pass with a 1-phone shield.",
            cardColor = PicoTeal,
            mascot = MascotKind.SPOTLIGHT_BUD,
            mood = MascotMood.ALERT,
            visual = TutorialVisualKind.ML_TALLY
        ),
        TutorialCardSpec(
            stepTitle = "SPOTLIGHT THE WINNER",
            oneLineHint = "See the exact vote tally — ties trigger a quick runoff or tie share!",
            cardColor = PicoAmber,
            mascot = MascotKind.SPOTLIGHT_BUD,
            mood = MascotMood.CELEBRATING,
            visual = TutorialVisualKind.ML_TALLY
        ),
        TutorialCardSpec(
            stepTitle = "OPTIONAL MINI-DARE",
            oneLineHint = "Winner enjoys a lighthearted clean spotlight dare or cheers!",
            cardColor = PicoPink,
            mascot = MascotKind.SPOTLIGHT_BUD,
            mood = MascotMood.WARM,
            visual = TutorialVisualKind.ML_CONSEQUENCE
        )
    )
    MainGameMode.CODENAMES -> listOf(
        TutorialCardSpec(
            stepTitle = "RED VS BLUE TEAMS",
            oneLineHint = "Multi-phone! Pick 1 Red Spymaster & 1 Blue Spymaster; rest operate.",
            cardColor = PicoRed,
            mascot = MascotKind.AGENT_SHADES,
            mood = MascotMood.NEUTRAL,
            visual = TutorialVisualKind.CN_TEAMS
        ),
        TutorialCardSpec(
            stepTitle = "1 WORD + NUMBER N",
            oneLineHint = "Spymasters see the 5×5 color key and give 1 clue + target count.",
            cardColor = PicoBlue,
            mascot = MascotKind.AGENT_SHADES,
            mood = MascotMood.ALERT,
            visual = TutorialVisualKind.CN_SPYMASTER
        ),
        TutorialCardSpec(
            stepTitle = "TAP TEAM WORDS",
            oneLineHint = "Operatives uncover up to N+1 tiles — rival or neutral ends the turn.",
            cardColor = PicoGreen,
            mascot = MascotKind.AGENT_SHADES,
            mood = MascotMood.CELEBRATING,
            visual = TutorialVisualKind.CN_SPYMASTER
        ),
        TutorialCardSpec(
            stepTitle = "AVOID LOCKOUT ALARM",
            oneLineHint = "Hitting the 1 black LOCKOUT tile ends the match right away!",
            cardColor = PicoPurple,
            mascot = MascotKind.AGENT_SHADES,
            mood = MascotMood.ALERT,
            visual = TutorialVisualKind.CN_LOCKOUT
        )
    )
    MainGameMode.INSIDER -> listOf(
        TutorialCardSpec(
            stepTitle = "PEEK YOUR ROLE",
            oneLineHint = "1 Master, 1 hidden Insider who knows the secret word, & Commons.",
            cardColor = PicoRed,
            mascot = MascotKind.MYSTERY_MASK,
            mood = MascotMood.ALERT,
            visual = TutorialVisualKind.IN_ROLES
        ),
        TutorialCardSpec(
            stepTitle = "ASK YES / NO QUESTIONS",
            oneLineHint = "Beat the quiz clock! Master taps Yes, No, or Don't Know counters.",
            cardColor = PicoBlue,
            mascot = MascotKind.MYSTERY_MASK,
            mood = MascotMood.NEUTRAL,
            visual = TutorialVisualKind.IN_QUIZ
        ),
        TutorialCardSpec(
            stepTitle = "FIND THE INSIDER",
            oneLineHint = "If guessed in time, vote YES/NO on Guesser — or vote out a suspect!",
            cardColor = PicoOrange,
            mascot = MascotKind.MYSTERY_MASK,
            mood = MascotMood.CELEBRATING,
            visual = TutorialVisualKind.IN_DEDUCTION
        ),
        TutorialCardSpec(
            stepTitle = "TRY INSIDER BLACK",
            oneLineHint = "Unlock trickier themes, Follower role (6+), & Off-Limits rule bans!",
            cardColor = PicoPurple,
            mascot = MascotKind.MYSTERY_MASK,
            mood = MascotMood.WARM,
            visual = TutorialVisualKind.IN_BLACK_MODE
        )
    )
    MainGameMode.COLOR_HUNT -> listOf(
        TutorialCardSpec(
            stepTitle = "SPOT THE TARGET COLOR",
            oneLineHint = "A vivid color swatch drops — race to find a matching real object!",
            cardColor = PicoTeal,
            mascot = MascotKind.COLOR_CAM,
            mood = MascotMood.NEUTRAL,
            visual = TutorialVisualKind.CH_TARGET
        ),
        TutorialCardSpec(
            stepTitle = "AIM INSIDE RETICLE",
            oneLineHint = "Flip front or rear cam and line up the hue inside the center box.",
            cardColor = PicoBlue,
            mascot = MascotKind.COLOR_CAM,
            mood = MascotMood.ALERT,
            visual = TutorialVisualKind.CH_RETICLE
        ),
        TutorialCardSpec(
            stepTitle = "SNAP & SCORE 0–100%",
            oneLineHint = "Tap SNAP MATCH to score exact RGB/HSL accuracy against the target!",
            cardColor = PicoGold,
            mascot = MascotKind.COLOR_CAM,
            mood = MascotMood.CELEBRATING,
            visual = TutorialVisualKind.CH_COMPARE
        )
    )
    MainGameMode.HOLE_IN_THE_WALL -> listOf(
        TutorialCardSpec(
            stepTitle = "CHECK THE CUTOUT",
            oneLineHint = "A colored wall slams in with a wild silhouette — strike that pose!",
            cardColor = PicoBlue,
            mascot = MascotKind.WALL_DANCER,
            mood = MascotMood.NEUTRAL,
            visual = TutorialVisualKind.HW_CUTOUT
        ),
        TutorialCardSpec(
            stepTitle = "BEAT THE SNAP CLOCK",
            oneLineHint = "Hold your pose before 5... 4... 3... 2... 1... SNAP freezes the frame!",
            cardColor = PicoOrange,
            mascot = MascotKind.WALL_DANCER,
            mood = MascotMood.ALERT,
            visual = TutorialVisualKind.HW_FLASH
        ),
        TutorialCardSpec(
            stepTitle = "GROUP VOTES PASS/CRASH",
            oneLineHint = "Did you fit inside the cutout? Group votes PASSED! or CRASHED!",
            cardColor = PicoPurple,
            mascot = MascotKind.WALL_DANCER,
            mood = MascotMood.CELEBRATING,
            visual = TutorialVisualKind.HW_VOTE
        )
    )
    MainGameMode.TIK_TIK_BANANA -> listOf(
        TutorialCardSpec(
            stepTitle = "HIDDEN 15–45s FUSE",
            oneLineHint = "The banana bomb ticks faster and faster — nobody knows when it blows!",
            cardColor = PicoGold,
            mascot = MascotKind.BANANA_BOMB,
            mood = MascotMood.ALERT,
            visual = TutorialVisualKind.TB_FUSE
        ),
        TutorialCardSpec(
            stepTitle = "ANSWER & PASS FAST",
            oneLineHint = "Shout your prompt or pull off the stunt, then slam PASS to the next player.",
            cardColor = PicoGreen,
            mascot = MascotKind.BANANA_BOMB,
            mood = MascotMood.NEUTRAL,
            visual = TutorialVisualKind.TB_PASS
        ),
        TutorialCardSpec(
            stepTitle = "BOOM! AUTO REACTION CAM",
            oneLineHint = "When the fuse hits zero, front cam auto-snaps the loser's shocked face!",
            cardColor = PicoRed,
            mascot = MascotKind.BANANA_BOMB,
            mood = MascotMood.CELEBRATING,
            visual = TutorialVisualKind.TB_BOOM
        )
    )
}

@Composable
fun SwipeableTutorialDeck(
    mode: MainGameMode,
    hapticsEnabled: Boolean,
    finishButtonText: String,
    skipButtonText: String = "SKIP",
    onBack: (() -> Unit)? = null,
    onFinishOrSkip: () -> Unit,
    modifier: Modifier = Modifier
) {
    val cards = cardsForMode(mode)
    val pagerState = rememberPagerState(pageCount = { cards.size })
    val scope = rememberCoroutineScope()
    val isLastPage = pagerState.currentPage == cards.lastIndex

    val themeColors = PicoboomTheme.colors
    val activeBgColor by animateColorAsState(
        targetValue = cards[pagerState.currentPage].cardColor,
        animationSpec = tween(durationMillis = 320),
        label = "tutorialBgColor"
    )
    val hintFg = picoboomSubtitleOn(cards[pagerState.currentPage].cardColor, themeColors.isDark)

    Box(
        modifier = modifier
            .fillMaxSize()
            .background(activeBgColor)
    ) {
        Column(
            modifier = Modifier
                .fillMaxSize()
                .windowInsetsPadding(WindowInsets.safeDrawing)
                .padding(start = 20.dp, end = 20.dp, top = 20.dp, bottom = 26.dp)
                .widthIn(max = 580.dp)
                .align(Alignment.Center),
            horizontalAlignment = Alignment.CenterHorizontally,
            verticalArrangement = Arrangement.SpaceBetween
        ) {
            // Top Header Bar
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                if (onBack != null) {
                    StickerIconButton(
                        iconKind = StickerIconKind.BACK_ARROW,
                        contentDescription = "Back",
                        onClick = onBack,
                        containerColor = PicoGold,
                        hapticsEnabled = hapticsEnabled,
                        testTag = "tutorial_back_button"
                    )
                } else {
                    Spacer(modifier = Modifier.size(48.dp))
                }

                Column(horizontalAlignment = Alignment.CenterHorizontally) {
                    DoubleOutlinedStickerText(
                        text = "HOW TO PLAY",
                        fontSize = 23.sp,
                        fillColor = PicoGold
                    )
                    Spacer(modifier = Modifier.height(2.dp))
                    Text(
                        text = "Step ${pagerState.currentPage + 1} of ${cards.size}",
                        fontFamily = NunitoFontFamily,
                        fontWeight = FontWeight.Bold,
                        fontSize = 14.sp,
                        color = picoboomForegroundOn(cards[pagerState.currentPage].cardColor, themeColors.isDark)
                    )
                }

                val activeOutline = picoboomOutlineFor(cards[pagerState.currentPage].cardColor, SlateBorder)
                Surface(
                    onClick = onFinishOrSkip,
                    shape = RoundedCornerShape(50),
                    color = themeColors.panelBg,
                    border = BorderStroke(2.5.dp, activeOutline),
                    modifier = Modifier
                        .height(48.dp)
                        .testTag("tutorial_skip_button")
                ) {
                    Box(
                        modifier = Modifier.padding(horizontal = 14.dp),
                        contentAlignment = Alignment.Center
                    ) {
                        AutoFitPillLabel(
                            text = skipButtonText,
                            color = themeColors.primaryText,
                            maxFontSize = 13.sp,
                            minFontSize = 10.sp
                        )
                    }
                }
            }

            HorizontalPager(
                state = pagerState,
                pageSpacing = 20.dp,
                modifier = Modifier
                    .weight(1f)
                    .fillMaxWidth()
                    .testTag("tutorial_pager")
            ) { pageIdx ->
                val spec = cards[pageIdx]
                Column(
                    modifier = Modifier
                        .fillMaxSize()
                        .verticalScroll(rememberScrollState())
                        .padding(vertical = 12.dp),
                    horizontalAlignment = Alignment.CenterHorizontally,
                    verticalArrangement = Arrangement.Center
                ) {
                    DeepGameMascot(
                        kind = spec.mascot,
                        mood = spec.mood,
                        size = 82.dp
                    )

                    Spacer(modifier = Modifier.height(18.dp))

                    TutorialStepMiniAnimation(
                        visual = spec.visual,
                        modifier = Modifier
                            .fillMaxWidth()
                            .height(172.dp)
                    )

                    Spacer(modifier = Modifier.height(18.dp))

                    DoubleOutlinedStickerText(
                        text = spec.stepTitle,
                        fontSize = 27.sp,
                        fillColor = PureWhite
                    )

                    Spacer(modifier = Modifier.height(10.dp))

                    Text(
                        text = spec.oneLineHint,
                        fontFamily = NunitoFontFamily,
                        fontWeight = FontWeight.Bold,
                        fontSize = 16.sp,
                        lineHeight = 22.sp,
                        color = hintFg,
                        textAlign = TextAlign.Center,
                        maxLines = 2,
                        modifier = Modifier.padding(horizontal = 12.dp)
                    )
                }
            }

            // Step Dot Indicators + Arrow Navigation Row
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                StickerIconButton(
                    iconKind = StickerIconKind.BACK_ARROW,
                    contentDescription = "Previous step",
                    onClick = {
                        if (pagerState.currentPage > 0) {
                            scope.launch { pagerState.animateScrollToPage(pagerState.currentPage - 1) }
                        }
                    },
                    containerColor = if (pagerState.currentPage > 0) themeColors.panelBg else themeColors.panelBg.copy(alpha = 0.5f),
                    hapticsEnabled = hapticsEnabled,
                    testTag = "tutorial_prev_arrow"
                )

                Row(
                    horizontalArrangement = Arrangement.spacedBy(8.dp),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    repeat(cards.size) { index ->
                        val selected = pagerState.currentPage == index
                        val dotWidth by animateDpAsState(
                            targetValue = if (selected) 28.dp else 10.dp,
                            animationSpec = spring(),
                            label = "dotWidth"
                        )
                        val dotOutline = picoboomOutlineFor(cards[pagerState.currentPage].cardColor, SlateBorder)
                        Box(
                            modifier = Modifier
                                .height(10.dp)
                                .width(dotWidth)
                                .clip(CircleShape)
                                .background(
                                    if (selected) dotOutline else PureWhite
                                )
                                .border(1.5.dp, dotOutline, CircleShape)
                        )
                    }
                }

                StickerIconButton(
                    iconKind = StickerIconKind.FORWARD_ARROW,
                    contentDescription = "Next step",
                    onClick = {
                        if (!isLastPage) {
                            scope.launch { pagerState.animateScrollToPage(pagerState.currentPage + 1) }
                        } else {
                            onFinishOrSkip()
                        }
                    },
                    containerColor = PicoGold,
                    hapticsEnabled = hapticsEnabled,
                    testTag = "tutorial_next_arrow"
                )
            }

            Spacer(modifier = Modifier.height(14.dp))

            PicoboomSolidPillButton(
                text = if (isLastPage) finishButtonText else "Next",
                onClick = {
                    if (isLastPage) {
                        onFinishOrSkip()
                    } else {
                        scope.launch { pagerState.animateScrollToPage(pagerState.currentPage + 1) }
                    }
                },
                containerColor = PicoElectricGreen,
                contentColor = PureWhite,
                height = 58.dp,
                fontSize = 18.sp,
                hapticsEnabled = hapticsEnabled,
                modifier = Modifier.fillMaxWidth(),
                testTag = "tutorial_primary_button"
            )
        }
    }
}

/**
 * Signature Picoboom rounded-top bottom-sheet tutorial modal over dimmed backdrop:
 * Sleek OLED dark (or crisp light) sheet, swipeable vibrant illustration card,
 * plain geometric bold title + subtitle, pill-dash indicator, and flat Electric Green CTA.
 */
@Composable
fun InGameTutorialDialog(
    mode: MainGameMode,
    hapticsEnabled: Boolean,
    onDismiss: () -> Unit
) {
    val cards = cardsForMode(mode)
    val pagerState = rememberPagerState(pageCount = { cards.size })
    val scope = rememberCoroutineScope()
    val isLastPage = pagerState.currentPage == cards.lastIndex
    val themeColors = PicoboomTheme.colors

    Dialog(
        onDismissRequest = onDismiss,
        properties = DialogProperties(
            usePlatformDefaultWidth = false,
            decorFitsSystemWindows = false
        )
    ) {
        Box(
            modifier = Modifier
                .fillMaxSize()
                .background(PureBlack.copy(alpha = 0.66f))
                .clickable(
                    interactionSource = remember { MutableInteractionSource() },
                    indication = null,
                    onClick = onDismiss
                ),
            contentAlignment = Alignment.BottomCenter
        ) {
            Surface(
                shape = RoundedCornerShape(topStart = 32.dp, topEnd = 32.dp),
                color = if (themeColors.isDark) DarkElevatedPanel else PureWhite,
                border = BorderStroke(1.dp, themeColors.subtleBorder),
                modifier = Modifier
                    .fillMaxWidth()
                    .widthIn(max = 560.dp)
                    .clickable(
                        interactionSource = remember { MutableInteractionSource() },
                        indication = null,
                        onClick = {}
                    )
            ) {
                Column(
                    modifier = Modifier
                        .fillMaxWidth()
                        .navigationBarsPadding()
                        .padding(start = 24.dp, end = 24.dp, top = 24.dp, bottom = 28.dp),
                    horizontalAlignment = Alignment.CenterHorizontally
                ) {
                    // Subtle modern drag handle
                    Box(
                        modifier = Modifier
                            .width(42.dp)
                            .height(4.dp)
                            .clip(RoundedCornerShape(50))
                            .background(themeColors.subtleBorder)
                    )

                    Spacer(modifier = Modifier.height(18.dp))

                    PicoboomDisplayText(
                        text = "HOW TO PLAY",
                        fontSize = 24.sp,
                        fillColor = themeColors.primaryText,
                        outlineColor = Color.Transparent,
                        strokeDp = 0.dp,
                        shadowOffsetDp = 0.dp,
                        textAlign = TextAlign.Center
                    )

                    Spacer(modifier = Modifier.height(4.dp))

                    Text(
                        text = "Step ${pagerState.currentPage + 1} of ${cards.size}",
                        fontFamily = UiSansFontFamily,
                        fontWeight = FontWeight.Normal,
                        fontSize = 13.sp,
                        color = themeColors.mutedCaption
                    )

                    Spacer(modifier = Modifier.height(12.dp))

                    HorizontalPager(
                        state = pagerState,
                        modifier = Modifier
                            .fillMaxWidth()
                            .heightIn(min = 248.dp, max = 340.dp)
                            .testTag("tutorial_sheet_pager")
                    ) { pageIdx ->
                        val spec = cards[pageIdx]
                        Column(
                            modifier = Modifier
                                .fillMaxWidth()
                                .verticalScroll(rememberScrollState())
                                .padding(horizontal = 4.dp),
                            horizontalAlignment = Alignment.CenterHorizontally,
                            verticalArrangement = Arrangement.Center
                        ) {
                            Box(
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .height(152.dp)
                                    .clip(RoundedCornerShape(22.dp))
                                    .background(spec.cardColor)
                                    .border(1.dp, PureWhite.copy(alpha = 0.16f), RoundedCornerShape(22.dp))
                                    .padding(10.dp),
                                contentAlignment = Alignment.Center
                            ) {
                                TutorialStepMiniAnimation(
                                    visual = spec.visual,
                                    modifier = Modifier.fillMaxSize()
                                )
                            }

                            Spacer(modifier = Modifier.height(18.dp))

                            Text(
                                text = spec.stepTitle,
                                fontFamily = PicoHeadlineFontFamily,
                                fontWeight = FontWeight.Normal,
                                fontSize = 20.sp,
                                letterSpacing = (-0.4).sp,
                                color = themeColors.primaryText,
                                textAlign = TextAlign.Center,
                                maxLines = 1
                            )

                            Spacer(modifier = Modifier.height(6.dp))

                            Text(
                                text = spec.oneLineHint,
                                fontFamily = UiSansFontFamily,
                                fontWeight = FontWeight.Normal,
                                fontSize = 15.sp,
                                lineHeight = 21.sp,
                                color = themeColors.secondaryText,
                                textAlign = TextAlign.Center,
                                maxLines = 2
                            )
                        }
                    }

                    Spacer(modifier = Modifier.height(10.dp))

                    // Authentic Picoboom pill-dash progress indicator
                    Row(
                        horizontalArrangement = Arrangement.spacedBy(7.dp),
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        repeat(cards.size) { idx ->
                            val selected = pagerState.currentPage == idx
                            val widthDp by animateDpAsState(
                                targetValue = if (selected) 24.dp else 7.dp,
                                animationSpec = spring(),
                                label = "sheetDotWidth"
                            )
                            Box(
                                modifier = Modifier
                                    .height(7.dp)
                                    .width(widthDp)
                                    .clip(CircleShape)
                                    .background(
                                        if (selected) themeColors.primaryText else themeColors.subtleBorder
                                    )
                            )
                        }
                    }

                    Spacer(modifier = Modifier.height(22.dp))

                    PicoboomSolidPillButton(
                        text = if (isLastPage) "Got it!" else "Next",
                        onClick = {
                            if (isLastPage) {
                                onDismiss()
                            } else {
                                scope.launch { pagerState.animateScrollToPage(pagerState.currentPage + 1) }
                            }
                        },
                        containerColor = PicoElectricGreen,
                        contentColor = PureWhite,
                        height = 56.dp,
                        fontSize = 17.sp,
                        hapticsEnabled = hapticsEnabled,
                        modifier = Modifier.fillMaxWidth(),
                        testTag = "tutorial_primary_button"
                    )
                }
            }
        }
    }
}

@Composable
private fun TutorialStepMiniAnimation(
    visual: TutorialVisualKind,
    modifier: Modifier = Modifier
) {
    val reducedMotion = LocalReducedMotion.current
    val transition = rememberInfiniteTransition(label = "tutAnim")
    val phase by transition.animateFloat(
        initialValue = 0f,
        targetValue = 1f,
        animationSpec = infiniteRepeatable(
            animation = tween(durationMillis = 2200, easing = FastOutSlowInEasing),
            repeatMode = RepeatMode.Reverse
        ),
        label = "tutPhase"
    )
    val t = if (reducedMotion) 0.65f else phase

    val themeColors = PicoboomTheme.colors
    val panelText = themeColors.primaryText

    ArcadePanelCard(
        containerColor = themeColors.panelBg,
        cornerRadius = 24.dp,
        lipHeight = 5.dp,
        modifier = modifier
    ) {
        Box(
            modifier = Modifier
                .fillMaxSize()
                .padding(16.dp),
            contentAlignment = Alignment.Center
        ) {
            when (visual) {
                TutorialVisualKind.TOD_PLAYERS,
                TutorialVisualKind.JO_GUESSER -> {
                    val activeIdx = if (t < 0.33f) 0 else if (t < 0.66f) 1 else 2
                    val names = listOf("Alex", "Bea", "Carlo")
                    val badge = if (visual == TutorialVisualKind.JO_GUESSER) "GUESSER" else "FIRST"
                    Row(horizontalArrangement = Arrangement.spacedBy(14.dp), verticalAlignment = Alignment.CenterVertically) {
                        names.forEachIndexed { idx, name ->
                            val isActive = idx == activeIdx
                            val circleBg = if (isActive) PicoGold else PicoCobalt
                            Column(
                                horizontalAlignment = Alignment.CenterHorizontally,
                                modifier = Modifier.scale(if (isActive) 1.12f else 0.92f)
                            ) {
                                Surface(
                                    shape = CircleShape,
                                    color = circleBg,
                                    border = BorderStroke(2.dp, JetInk),
                                    modifier = Modifier.size(50.dp)
                                ) {
                                    Box(contentAlignment = Alignment.Center) {
                                    Text(
                                        text = name.take(1),
                                        fontFamily = RubikFontFamily,
                                        fontWeight = FontWeight.Black,
                                        fontSize = 21.sp,
                                        color = picoboomForegroundOn(circleBg)
                                    )
                                }
                            }
                            Spacer(Modifier.height(6.dp))
                            Text(
                                text = if (isActive) badge else name,
                                fontFamily = RubikFontFamily,
                                fontWeight = FontWeight.Black,
                                fontSize = 11.sp,
                                color = panelText
                            )
                        }
                    }
                }
            }

            TutorialVisualKind.TOD_FLIP_CARD -> {
                val scaleX = if (t < 0.5f) 1f - t * 0.4f else 0.8f + (t - 0.5f) * 0.4f
                Row(horizontalArrangement = Arrangement.spacedBy(14.dp), verticalAlignment = Alignment.CenterVertically) {
                    Surface(
                        shape = RoundedCornerShape(16.dp),
                        color = PicoCobalt,
                        border = BorderStroke(2.5.dp, JetInk),
                        modifier = Modifier
                            .size(width = 104.dp, height = 72.dp)
                            .scale(scaleX = scaleX, scaleY = 1f)
                    ) {
                        Box(contentAlignment = Alignment.Center) {
                            Text("TRUTH", fontFamily = RubikFontFamily, fontWeight = FontWeight.Black, fontSize = 17.sp, color = PureWhite)
                        }
                    }
                    Surface(
                        shape = RoundedCornerShape(16.dp),
                        color = PicoMagenta,
                        border = BorderStroke(2.5.dp, JetInk),
                        modifier = Modifier
                            .size(width = 104.dp, height = 72.dp)
                            .scale(scaleX = 1.8f - scaleX, scaleY = 1f)
                    ) {
                        Box(contentAlignment = Alignment.Center) {
                            Text("DARE", fontFamily = RubikFontFamily, fontWeight = FontWeight.Black, fontSize = 17.sp, color = PureWhite)
                        }
                    }
                }
            }

            TutorialVisualKind.TOD_STREAK -> {
                Column(horizontalAlignment = Alignment.CenterHorizontally, verticalArrangement = Arrangement.spacedBy(10.dp)) {
                    Row(horizontalArrangement = Arrangement.spacedBy(12.dp)) {
                        Surface(shape = RoundedCornerShape(14.dp), color = PicoGold, border = BorderStroke(2.dp, JetInk), modifier = Modifier.size(72.dp, 46.dp)) {
                            Box(contentAlignment = Alignment.Center) {
                                Text("DARE 1", fontFamily = RubikFontFamily, fontWeight = FontWeight.Black, fontSize = 13.sp, color = JetInk)
                            }
                        }
                        Surface(
                            shape = RoundedCornerShape(14.dp),
                            color = if (t > 0.45f) PicoGold else PicoTeal,
                            border = BorderStroke(2.dp, JetInk),
                            modifier = Modifier
                                .size(72.dp, 46.dp)
                                .scale(if (t > 0.45f) 1.08f else 1f)
                        ) {
                            Box(contentAlignment = Alignment.Center) {
                                Text("DARE 2", fontFamily = RubikFontFamily, fontWeight = FontWeight.Black, fontSize = 13.sp, color = JetInk)
                            }
                        }
                    }
                    Text(
                        text = if (t > 0.45f) "CONSEQUENCE UNLOCKED!" else "2 Dares = Live Question",
                        fontFamily = RubikFontFamily,
                        fontWeight = FontWeight.Black,
                        fontSize = 14.sp,
                        color = panelText
                    )
                }
            }

            TutorialVisualKind.TOD_CONSEQUENCE -> {
                val picked = if (t < 0.5f) "Bea" else "Dana"
                Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(16.dp)) {
                    Surface(shape = CircleShape, color = PicoGold, border = BorderStroke(2.5.dp, JetInk), modifier = Modifier.size(58.dp)) {
                        Box(contentAlignment = Alignment.Center) {
                            Text(picked.take(1), fontFamily = RubikFontFamily, fontWeight = FontWeight.Black, fontSize = 24.sp, color = JetInk)
                        }
                    }
                    Text("➔", fontFamily = RubikFontFamily, fontWeight = FontWeight.Black, fontSize = 30.sp, color = panelText)
                    Surface(shape = CircleShape, color = PicoMagenta, border = BorderStroke(2.5.dp, JetInk), modifier = Modifier.size(58.dp)) {
                        Box(contentAlignment = Alignment.Center) {
                            Text("?", fontFamily = RubikFontFamily, fontWeight = FontWeight.Black, fontSize = 24.sp, color = PureWhite)
                        }
                    }
                }
            }

            TutorialVisualKind.WAVE_SHUTTER,
            TutorialVisualKind.WAVE_NEEDLE,
            TutorialVisualKind.WAVE_SCORE -> {
                Canvas(modifier = Modifier.fillMaxSize()) {
                    val pivot = Offset(size.width / 2f, size.height * 0.90f)
                    val r = minOf(size.width * 0.42f, size.height * 0.80f)
                    val arcTopLeft = Offset(pivot.x - r, pivot.y - r)
                    val arcSize = Size(r * 2f, r * 2f)

                    drawArc(color = PicoCobalt, startAngle = 180f, sweepAngle = 180f, useCenter = true, topLeft = arcTopLeft, size = arcSize)
                    drawArc(color = PicoTeal, startAngle = 240f, sweepAngle = 50f, useCenter = true, topLeft = arcTopLeft, size = arcSize)
                    drawArc(color = PicoGold, startAngle = 250f, sweepAngle = 30f, useCenter = true, topLeft = arcTopLeft, size = arcSize)
                    drawArc(color = PicoMagenta, startAngle = 260f, sweepAngle = 10f, useCenter = true, topLeft = arcTopLeft, size = arcSize)

                    if (visual == TutorialVisualKind.WAVE_SHUTTER) {
                        val shutterSweep = (1f - t) * 180f
                        drawArc(color = JetInk, startAngle = 180f + (180f - shutterSweep) / 2f, sweepAngle = shutterSweep, useCenter = true, topLeft = arcTopLeft, size = arcSize)
                    }

                    if (visual == TutorialVisualKind.WAVE_NEEDLE || visual == TutorialVisualKind.WAVE_SCORE) {
                        val angle = if (visual == TutorialVisualKind.WAVE_NEEDLE) 35f + t * 110f else 85f
                        val rad = (180f + angle) * (PI / 180.0)
                        val tip = Offset(pivot.x + (r * 0.92f * cos(rad)).toFloat(), pivot.y + (r * 0.92f * sin(rad)).toFloat())
                        drawLine(color = PicoMagenta, start = pivot, end = tip, strokeWidth = 6.dp.toPx(), cap = StrokeCap.Round)
                        drawCircle(color = JetInk, radius = 8.dp.toPx(), center = pivot)
                    }
                }
            }

            TutorialVisualKind.WAVE_CLUE -> {
                Surface(
                    shape = RoundedCornerShape(50),
                    color = PicoGold,
                    border = BorderStroke(2.5.dp, JetInk),
                    modifier = Modifier.scale(0.95f + t * 0.1f)
                ) {
                    Text(
                        text = "\"ICED COFFEE\"",
                        fontFamily = RubikFontFamily,
                        fontWeight = FontWeight.Black,
                        fontSize = 21.sp,
                        color = JetInk,
                        modifier = Modifier.padding(horizontal = 26.dp, vertical = 14.dp)
                    )
                }
            }

            TutorialVisualKind.JO_FIVE_WORDS -> {
                val chosen = 3
                Row(horizontalArrangement = Arrangement.spacedBy(8.dp), verticalAlignment = Alignment.CenterVertically) {
                    (1..5).forEach { n ->
                        val picked = n == chosen && t > 0.35f
                        Surface(
                            shape = RoundedCornerShape(12.dp),
                            color = if (picked) PicoGold else PicoTeal,
                            border = BorderStroke(2.dp, JetInk),
                            modifier = Modifier
                                .size(width = if (picked) 82.dp else 42.dp, height = 56.dp)
                        ) {
                            Box(contentAlignment = Alignment.Center) {
                                Text(
                                    text = if (picked) "SUSHI" else "$n",
                                    fontFamily = RubikFontFamily,
                                    fontWeight = FontWeight.Black,
                                    fontSize = if (picked) 15.sp else 18.sp,
                                    color = JetInk
                                )
                            }
                        }
                    }
                }
            }

            TutorialVisualKind.JO_CLUES_MODE -> {
                Row(horizontalArrangement = Arrangement.spacedBy(14.dp)) {
                    Surface(shape = RoundedCornerShape(14.dp), color = PicoCobalt, border = BorderStroke(2.dp, JetInk), modifier = Modifier.scale(if (t < 0.5f) 1.06f else 0.95f)) {
                        Text("PHONE", fontFamily = RubikFontFamily, fontWeight = FontWeight.Black, fontSize = 16.sp, color = PureWhite, modifier = Modifier.padding(horizontal = 18.dp, vertical = 14.dp))
                    }
                    Surface(shape = RoundedCornerShape(14.dp), color = PicoGold, border = BorderStroke(2.dp, JetInk), modifier = Modifier.scale(if (t >= 0.5f) 1.06f else 0.95f)) {
                        Text("PAPER", fontFamily = RubikFontFamily, fontWeight = FontWeight.Black, fontSize = 16.sp, color = JetInk, modifier = Modifier.padding(horizontal = 18.dp, vertical = 14.dp))
                    }
                }
            }

            TutorialVisualKind.JO_STRIKE_DUPES -> {
                val struck = t > 0.4f
                val bg = if (struck) PicoMagenta else PicoCobalt
                val fg = picoboomForegroundOn(bg).copy(alpha = if (struck) 0.7f else 1f)
                Row(horizontalArrangement = Arrangement.spacedBy(8.dp), verticalAlignment = Alignment.CenterVertically) {
                    Surface(shape = RoundedCornerShape(12.dp), color = bg, border = BorderStroke(2.dp, JetInk)) {
                        Text(
                            text = "FISH",
                            fontFamily = RubikFontFamily,
                            fontWeight = FontWeight.Black,
                            fontSize = 15.sp,
                            color = fg,
                            textDecoration = if (struck) TextDecoration.LineThrough else TextDecoration.None,
                            modifier = Modifier.padding(horizontal = 14.dp, vertical = 12.dp)
                        )
                    }
                    Surface(shape = RoundedCornerShape(12.dp), color = bg, border = BorderStroke(2.dp, JetInk)) {
                        Text(
                            text = "FISH",
                            fontFamily = RubikFontFamily,
                            fontWeight = FontWeight.Black,
                            fontSize = 15.sp,
                            color = fg,
                            textDecoration = if (struck) TextDecoration.LineThrough else TextDecoration.None,
                            modifier = Modifier.padding(horizontal = 14.dp, vertical = 12.dp)
                        )
                    }
                    Surface(shape = RoundedCornerShape(12.dp), color = PicoLime, border = BorderStroke(2.dp, JetInk)) {
                        Text(
                            text = "JAPAN",
                            fontFamily = RubikFontFamily,
                            fontWeight = FontWeight.Black,
                            fontSize = 15.sp,
                            color = JetInk,
                            modifier = Modifier.padding(horizontal = 14.dp, vertical = 12.dp)
                        )
                    }
                }
            }

            TutorialVisualKind.MO_TEAMS -> {
                Row(horizontalArrangement = Arrangement.spacedBy(12.dp), verticalAlignment = Alignment.CenterVertically) {
                    Surface(
                        shape = RoundedCornerShape(16.dp),
                        color = PicoMagenta,
                        border = BorderStroke(2.dp, JetInk),
                        modifier = Modifier.scale(if (t < 0.5f) 1.07f else 0.96f)
                    ) {
                        Text("TEAM A", fontFamily = RubikFontFamily, fontWeight = FontWeight.Black, fontSize = 16.sp, color = PureWhite, modifier = Modifier.padding(horizontal = 18.dp, vertical = 14.dp))
                    }
                    Text("VS", fontFamily = RubikFontFamily, fontWeight = FontWeight.Black, fontSize = 18.sp, color = panelText)
                    Surface(
                        shape = RoundedCornerShape(16.dp),
                        color = PicoCobalt,
                        border = BorderStroke(2.dp, JetInk),
                        modifier = Modifier.scale(if (t >= 0.5f) 1.07f else 0.96f)
                    ) {
                        Text("TEAM B", fontFamily = RubikFontFamily, fontWeight = FontWeight.Black, fontSize = 16.sp, color = PureWhite, modifier = Modifier.padding(horizontal = 18.dp, vertical = 14.dp))
                    }
                }
            }

            TutorialVisualKind.MO_ROUND_1 -> {
                Column(horizontalAlignment = Alignment.CenterHorizontally, verticalArrangement = Arrangement.spacedBy(10.dp)) {
                    Surface(shape = RoundedCornerShape(16.dp), color = PicoTeal, border = BorderStroke(2.dp, JetInk), modifier = Modifier.scale(0.96f + t * 0.06f)) {
                        Text(
                            text = "\"Tiny green guy with giant ears!\"",
                            fontFamily = RubikFontFamily,
                            fontWeight = FontWeight.Black,
                            fontSize = 15.sp,
                            color = JetInk,
                            modifier = Modifier.padding(horizontal = 18.dp, vertical = 12.dp)
                        )
                    }
                    Text(
                        text = "GOT IT +1  •  SKIP TO BOTTOM",
                        fontFamily = RubikFontFamily,
                        fontWeight = FontWeight.Black,
                        fontSize = 12.sp,
                        color = panelText
                    )
                }
            }

            TutorialVisualKind.MO_ROUND_2 -> {
                Column(horizontalAlignment = Alignment.CenterHorizontally, verticalArrangement = Arrangement.spacedBy(10.dp)) {
                    Surface(shape = RoundedCornerShape(50), color = PicoGold, border = BorderStroke(2.dp, JetInk), modifier = Modifier.scale(0.94f + t * 0.1f)) {
                        Text(
                            text = "\"GROGU\"",
                            fontFamily = RubikFontFamily,
                            fontWeight = FontWeight.Black,
                            fontSize = 24.sp,
                            color = JetInk,
                            modifier = Modifier.padding(horizontal = 26.dp, vertical = 12.dp)
                        )
                    }
                    Text(
                        text = "EXACTLY 1 WORD ONLY",
                        fontFamily = RubikFontFamily,
                        fontWeight = FontWeight.Black,
                        fontSize = 12.sp,
                        color = panelText
                    )
                }
            }

            TutorialVisualKind.MO_ROUND_3 -> {
                Column(horizontalAlignment = Alignment.CenterHorizontally, verticalArrangement = Arrangement.spacedBy(10.dp)) {
                    Surface(shape = RoundedCornerShape(18.dp), color = PicoMagenta, border = BorderStroke(2.dp, JetInk), modifier = Modifier.scale(0.95f + t * 0.08f)) {
                        Text(
                            text = "🤫  🎭  NO TALKING!",
                            fontFamily = RubikFontFamily,
                            fontWeight = FontWeight.Black,
                            fontSize = 20.sp,
                            color = PureWhite,
                            modifier = Modifier.padding(horizontal = 22.dp, vertical = 14.dp)
                        )
                    }
                    Text(
                        text = "ACT IT OUT SILENTLY",
                        fontFamily = RubikFontFamily,
                        fontWeight = FontWeight.Black,
                        fontSize = 12.sp,
                        color = panelText
                    )
                }
            }

            TutorialVisualKind.TE_DRAW -> {
                Surface(shape = RoundedCornerShape(18.dp), color = PureWhite, border = BorderStroke(2.dp, JetInk), modifier = Modifier.size(210.dp, 82.dp)) {
                    Canvas(modifier = Modifier.fillMaxSize().padding(14.dp)) {
                        val endX = size.width * (0.25f + t * 0.72f)
                        drawLine(
                            color = PicoMagenta,
                            start = Offset(10f, size.height * 0.75f),
                            end = Offset(endX * 0.45f, size.height * 0.22f),
                            strokeWidth = 10f,
                            cap = StrokeCap.Round
                        )
                        drawLine(
                            color = PicoCobalt,
                            start = Offset(endX * 0.45f, size.height * 0.22f),
                            end = Offset(endX, size.height * 0.65f),
                            strokeWidth = 10f,
                            cap = StrokeCap.Round
                        )
                    }
                }
            }

            TutorialVisualKind.TE_GUESS -> {
                Surface(shape = RoundedCornerShape(18.dp), color = PicoGold, border = BorderStroke(2.dp, JetInk), modifier = Modifier.scale(0.95f + t * 0.08f)) {
                    Text(
                        text = "\"SURFING PIZZA?\"",
                        fontFamily = RubikFontFamily,
                        fontWeight = FontWeight.Black,
                        fontSize = 20.sp,
                        color = JetInk,
                        modifier = Modifier.padding(horizontal = 22.dp, vertical = 14.dp)
                    )
                }
            }

            TutorialVisualKind.TE_CHAIN -> {
                Row(horizontalArrangement = Arrangement.spacedBy(8.dp), verticalAlignment = Alignment.CenterVertically) {
                    listOf("PROMPT", "🎨", "GUESS", "😂").forEachIndexed { idx, tag ->
                        Surface(
                            shape = RoundedCornerShape(12.dp),
                            color = if (idx % 2 == 0) PicoTeal else PicoGold,
                            border = BorderStroke(2.dp, JetInk),
                            modifier = Modifier.scale(if ((t * 4).toInt() % 4 == idx) 1.12f else 0.94f)
                        ) {
                            Text(
                                text = tag,
                                fontFamily = RubikFontFamily,
                                fontWeight = FontWeight.Black,
                                fontSize = 13.sp,
                                color = JetInk,
                                modifier = Modifier.padding(horizontal = 10.dp, vertical = 10.dp)
                            )
                        }
                    }
                }
            }

            TutorialVisualKind.DE_CODE -> {
                Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                    listOf("1 APPLE", "2 OCEAN", "3 CLOCK", "4 JAZZ").forEach { txt ->
                        Surface(shape = RoundedCornerShape(12.dp), color = PicoTeal, border = BorderStroke(2.dp, JetInk)) {
                            Text(txt, fontFamily = RubikFontFamily, fontWeight = FontWeight.Black, fontSize = 11.sp, color = JetInk, modifier = Modifier.padding(horizontal = 8.dp, vertical = 10.dp))
                        }
                    }
                }
            }

            TutorialVisualKind.DE_CLUES -> {
                Row(horizontalArrangement = Arrangement.spacedBy(10.dp), verticalAlignment = Alignment.CenterVertically) {
                    Surface(shape = RoundedCornerShape(14.dp), color = PicoGold, border = BorderStroke(2.dp, JetInk), modifier = Modifier.scale(0.95f + t * 0.07f)) {
                        Text("4 - 1 - 3", fontFamily = RubikFontFamily, fontWeight = FontWeight.Black, fontSize = 20.sp, color = JetInk, modifier = Modifier.padding(horizontal = 16.dp, vertical = 12.dp))
                    }
                    Text("➔ 3 CLUES", fontFamily = RubikFontFamily, fontWeight = FontWeight.Black, fontSize = 15.sp, color = panelText)
                }
            }

            TutorialVisualKind.DE_INTERCEPT -> {
                Row(horizontalArrangement = Arrangement.spacedBy(12.dp)) {
                    Surface(shape = RoundedCornerShape(14.dp), color = PicoLime, border = BorderStroke(2.dp, JetInk), modifier = Modifier.scale(if (t < 0.5f) 1.07f else 0.95f)) {
                        Text("2x INTERCEPT = WIN", fontFamily = RubikFontFamily, fontWeight = FontWeight.Black, fontSize = 12.sp, color = JetInk, modifier = Modifier.padding(horizontal = 12.dp, vertical = 12.dp))
                    }
                    Surface(shape = RoundedCornerShape(14.dp), color = PicoMagenta, border = BorderStroke(2.dp, JetInk), modifier = Modifier.scale(if (t >= 0.5f) 1.07f else 0.95f)) {
                        Text("2x MISS = LOSE", fontFamily = RubikFontFamily, fontWeight = FontWeight.Black, fontSize = 12.sp, color = PureWhite, modifier = Modifier.padding(horizontal = 12.dp, vertical = 12.dp))
                    }
                }
            }

            TutorialVisualKind.SC_ROLES -> {
                Row(horizontalArrangement = Arrangement.spacedBy(10.dp)) {
                    Surface(shape = RoundedCornerShape(14.dp), color = PicoCobalt, border = BorderStroke(2.dp, JetInk)) {
                        Text("BUILDERS", fontFamily = RubikFontFamily, fontWeight = FontWeight.Black, fontSize = 13.sp, color = PureWhite, modifier = Modifier.padding(horizontal = 14.dp, vertical = 12.dp))
                    }
                    Surface(shape = RoundedCornerShape(14.dp), color = PicoMagenta, border = BorderStroke(2.dp, JetInk)) {
                        Text("SABOTEURS", fontFamily = RubikFontFamily, fontWeight = FontWeight.Black, fontSize = 13.sp, color = PureWhite, modifier = Modifier.padding(horizontal = 14.dp, vertical = 12.dp))
                    }
                }
            }

            TutorialVisualKind.SC_VOTE -> {
                Row(horizontalArrangement = Arrangement.spacedBy(14.dp)) {
                    Surface(shape = RoundedCornerShape(50), color = PicoLime, border = BorderStroke(2.dp, JetInk), modifier = Modifier.scale(if (t < 0.5f) 1.09f else 0.95f)) {
                        Text("YES", fontFamily = RubikFontFamily, fontWeight = FontWeight.Black, fontSize = 18.sp, color = JetInk, modifier = Modifier.padding(horizontal = 22.dp, vertical = 10.dp))
                    }
                    Surface(shape = RoundedCornerShape(50), color = PicoMagenta, border = BorderStroke(2.dp, JetInk), modifier = Modifier.scale(if (t >= 0.5f) 1.09f else 0.95f)) {
                        Text("NO", fontFamily = RubikFontFamily, fontWeight = FontWeight.Black, fontSize = 18.sp, color = PureWhite, modifier = Modifier.padding(horizontal = 22.dp, vertical = 10.dp))
                    }
                }
            }

            TutorialVisualKind.SC_ENACT -> {
                Row(horizontalArrangement = Arrangement.spacedBy(10.dp), verticalAlignment = Alignment.CenterVertically) {
                    Surface(shape = RoundedCornerShape(12.dp), color = PicoTeal, border = BorderStroke(2.dp, JetInk)) {
                        Text("3 CARDS", fontFamily = RubikFontFamily, fontWeight = FontWeight.Black, fontSize = 13.sp, color = JetInk, modifier = Modifier.padding(12.dp))
                    }
                    Text("➔", fontFamily = RubikFontFamily, fontWeight = FontWeight.Black, fontSize = 20.sp, color = panelText)
                    Surface(shape = RoundedCornerShape(12.dp), color = PicoCobalt, border = BorderStroke(2.dp, JetInk)) {
                        Text("2 CARDS", fontFamily = RubikFontFamily, fontWeight = FontWeight.Black, fontSize = 13.sp, color = PureWhite, modifier = Modifier.padding(12.dp))
                    }
                    Text("➔", fontFamily = RubikFontFamily, fontWeight = FontWeight.Black, fontSize = 20.sp, color = panelText)
                    Surface(shape = RoundedCornerShape(12.dp), color = PicoLime, border = BorderStroke(2.dp, JetInk)) {
                        Text("1 LAW", fontFamily = RubikFontFamily, fontWeight = FontWeight.Black, fontSize = 13.sp, color = JetInk, modifier = Modifier.padding(12.dp))
                    }
                }
            }

            TutorialVisualKind.MH_NIGHT -> {
                Row(horizontalArrangement = Arrangement.spacedBy(10.dp), verticalAlignment = Alignment.CenterVertically) {
                    Surface(shape = RoundedCornerShape(14.dp), color = PicoGold, border = BorderStroke(2.dp, JetInk)) {
                        Text("🔑 CLUE", fontFamily = RubikFontFamily, fontWeight = FontWeight.Black, fontSize = 14.sp, color = JetInk, modifier = Modifier.padding(horizontal = 14.dp, vertical = 12.dp))
                    }
                    Text("+", fontFamily = RubikFontFamily, fontWeight = FontWeight.Black, fontSize = 22.sp, color = panelText)
                    Surface(shape = RoundedCornerShape(14.dp), color = PicoTeal, border = BorderStroke(2.dp, JetInk)) {
                        Text("🪢 TOOL", fontFamily = RubikFontFamily, fontWeight = FontWeight.Black, fontSize = 14.sp, color = JetInk, modifier = Modifier.padding(horizontal = 14.dp, vertical = 12.dp))
                    }
                }
            }

            TutorialVisualKind.MH_TILES -> {
                Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                    listOf("GALLERY", "MIDNIGHT", "METAL").forEachIndexed { i, w ->
                        Surface(shape = RoundedCornerShape(12.dp), color = if ((t * 3).toInt() % 3 == i) PicoGold else PicoTeal, border = BorderStroke(2.dp, JetInk)) {
                            Text(w, fontFamily = RubikFontFamily, fontWeight = FontWeight.Black, fontSize = 12.sp, color = JetInk, modifier = Modifier.padding(horizontal = 10.dp, vertical = 10.dp))
                        }
                    }
                }
            }

            TutorialVisualKind.MH_ACCUSE -> {
                Surface(shape = RoundedCornerShape(50), color = PicoGold, border = BorderStroke(2.dp, JetInk), modifier = Modifier.scale(0.95f + t * 0.08f)) {
                    Text("🏅 SOLVE THE HEIST!", fontFamily = RubikFontFamily, fontWeight = FontWeight.Black, fontSize = 17.sp, color = JetInk, modifier = Modifier.padding(horizontal = 22.dp, vertical = 12.dp))
                }
            }

            TutorialVisualKind.CL_WRITE -> {
                Column(horizontalAlignment = Alignment.CenterHorizontally, verticalArrangement = Arrangement.spacedBy(6.dp)) {
                    Text("OCEAN + ISLAND", fontFamily = RubikFontFamily, fontWeight = FontWeight.Black, fontSize = 12.sp, color = panelText)
                    Surface(shape = RoundedCornerShape(50), color = PicoGold, border = BorderStroke(2.dp, JetInk)) {
                        Text("\"TROPICAL\"", fontFamily = RubikFontFamily, fontWeight = FontWeight.Black, fontSize = 19.sp, color = JetInk, modifier = Modifier.padding(horizontal = 22.dp, vertical = 10.dp))
                    }
                }
            }

            TutorialVisualKind.CL_ROTATE -> {
                Surface(
                    shape = RoundedCornerShape(16.dp),
                    color = PicoLime,
                    border = BorderStroke(2.dp, JetInk),
                    modifier = Modifier.size(84.dp).scale(0.94f + t * 0.08f)
                ) {
                    Box(contentAlignment = Alignment.Center) {
                        Text("↻ 90°", fontFamily = RubikFontFamily, fontWeight = FontWeight.Black, fontSize = 20.sp, color = JetInk)
                    }
                }
            }

            TutorialVisualKind.CL_SCORE -> {
                Row(horizontalArrangement = Arrangement.spacedBy(12.dp)) {
                    Surface(shape = RoundedCornerShape(14.dp), color = PicoLime, border = BorderStroke(2.dp, JetInk)) {
                        Text("TRY 1: +6 PTS", fontFamily = RubikFontFamily, fontWeight = FontWeight.Black, fontSize = 14.sp, color = JetInk, modifier = Modifier.padding(horizontal = 14.dp, vertical = 12.dp))
                    }
                    Surface(shape = RoundedCornerShape(14.dp), color = PicoGold, border = BorderStroke(2.dp, JetInk)) {
                        Text("TRY 2: +1 EACH", fontFamily = RubikFontFamily, fontWeight = FontWeight.Black, fontSize = 14.sp, color = JetInk, modifier = Modifier.padding(horizontal = 14.dp, vertical = 12.dp))
                    }
                }
            }

            TutorialVisualKind.DT_LEVELS -> {
                Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                    listOf("L1 WARM UP", "L2 REAL TALK", "L3 COMFORT").forEachIndexed { idx, label ->
                        val highlighted = (t * 3).toInt() % 3 == idx
                        Surface(
                            shape = RoundedCornerShape(12.dp),
                            color = if (highlighted) PicoGold else PicoTeal,
                            border = BorderStroke(2.dp, JetInk),
                            modifier = Modifier.scale(if (highlighted) 1.07f else 0.95f)
                        ) {
                            Text(
                                label,
                                fontFamily = RubikFontFamily,
                                fontWeight = FontWeight.Black,
                                fontSize = 11.sp,
                                color = JetInk,
                                modifier = Modifier.padding(horizontal = 10.dp, vertical = 10.dp)
                            )
                        }
                    }
                }
            }

            TutorialVisualKind.DT_COMFORT -> {
                Surface(shape = RoundedCornerShape(50), color = PicoCobalt, border = BorderStroke(2.dp, JetInk), modifier = Modifier.scale(0.96f + t * 0.08f)) {
                    Text("LEVEL UP  ⬆", fontFamily = RubikFontFamily, fontWeight = FontWeight.Black, fontSize = 17.sp, color = PureWhite, modifier = Modifier.padding(horizontal = 24.dp, vertical = 12.dp))
                }
            }

            TutorialVisualKind.DT_WILDCARD -> {
                Surface(shape = RoundedCornerShape(18.dp), color = PicoGold, border = BorderStroke(2.dp, JetInk), modifier = Modifier.scale(0.95f + t * 0.08f)) {
                    Text("🏮  WILDCARD • EVERYONE", fontFamily = RubikFontFamily, fontWeight = FontWeight.Black, fontSize = 16.sp, color = JetInk, modifier = Modifier.padding(horizontal = 20.dp, vertical = 12.dp))
                }
            }

            TutorialVisualKind.DT_PASS -> {
                Row(horizontalArrangement = Arrangement.spacedBy(12.dp)) {
                    Surface(shape = RoundedCornerShape(50), color = PicoMagenta, border = BorderStroke(2.dp, JetInk)) {
                        Text("PASS", fontFamily = RubikFontFamily, fontWeight = FontWeight.Black, fontSize = 16.sp, color = PureWhite, modifier = Modifier.padding(horizontal = 22.dp, vertical = 12.dp))
                    }
                    Surface(shape = RoundedCornerShape(50), color = PicoLime, border = BorderStroke(2.dp, JetInk), modifier = Modifier.scale(0.96f + t * 0.06f)) {
                        Text("NEXT", fontFamily = RubikFontFamily, fontWeight = FontWeight.Black, fontSize = 16.sp, color = JetInk, modifier = Modifier.padding(horizontal = 24.dp, vertical = 12.dp))
                    }
                }
            }

            TutorialVisualKind.HG_PROMPT -> {
                Surface(shape = RoundedCornerShape(16.dp), color = PicoTangerine, border = BorderStroke(2.dp, JetInk), modifier = Modifier.scale(0.96f + t * 0.06f)) {
                    Text(
                        text = "\"Sunday traffic hits like...\"",
                        fontFamily = RubikFontFamily,
                        fontWeight = FontWeight.Black,
                        fontSize = 16.sp,
                        color = JetInk,
                        modifier = Modifier.padding(horizontal = 18.dp, vertical = 14.dp)
                    )
                }
            }

            TutorialVisualKind.HG_WORD_HAND -> {
                Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                    listOf("KAPE", "WIFI", "ALON").forEachIndexed { i, w ->
                        val active = (t * 3).toInt() % 3 == i
                        Surface(
                            shape = RoundedCornerShape(12.dp),
                            color = if (active) PicoGold else PicoTeal,
                            border = BorderStroke(2.dp, JetInk),
                            modifier = Modifier.scale(if (active) 1.09f else 0.94f)
                        ) {
                            Text(w, fontFamily = RubikFontFamily, fontWeight = FontWeight.Black, fontSize = 13.sp, color = JetInk, modifier = Modifier.padding(horizontal = 12.dp, vertical = 12.dp))
                        }
                    }
                }
            }

            TutorialVisualKind.HG_MASTER_PICK -> {
                Surface(shape = RoundedCornerShape(50), color = PicoGold, border = BorderStroke(2.dp, JetInk), modifier = Modifier.scale(0.95f + t * 0.08f)) {
                    Text("🏆 +1 PT TO BEA!", fontFamily = RubikFontFamily, fontWeight = FontWeight.Black, fontSize = 17.sp, color = JetInk, modifier = Modifier.padding(horizontal = 22.dp, vertical = 12.dp))
                }
            }

            TutorialVisualKind.PA_WHISPER -> {
                Row(horizontalArrangement = Arrangement.spacedBy(12.dp), verticalAlignment = Alignment.CenterVertically) {
                    Surface(shape = RoundedCornerShape(14.dp), color = PicoTeal, border = BorderStroke(2.dp, JetInk)) {
                        Text("WHO IN THIS CIRCLE...", fontFamily = RubikFontFamily, fontWeight = FontWeight.Black, fontSize = 12.sp, color = JetInk, modifier = Modifier.padding(horizontal = 12.dp, vertical = 12.dp))
                    }
                    Text("🤫➔", fontFamily = RubikFontFamily, fontSize = 20.sp, color = panelText)
                }
            }

            TutorialVisualKind.PA_COIN_FLIP -> {
                Surface(
                    shape = CircleShape,
                    color = if (t < 0.5f) PicoGold else PicoTeal,
                    border = BorderStroke(2.5.dp, JetInk),
                    modifier = Modifier.size(82.dp).scale(0.92f + t * 0.14f)
                ) {
                    Box(contentAlignment = Alignment.Center) {
                        Text(if (t < 0.5f) "HEADS" else "TAILS", fontFamily = RubikFontFamily, fontWeight = FontWeight.Black, fontSize = 14.sp, color = JetInk)
                    }
                }
            }

            TutorialVisualKind.PA_RESULT -> {
                Row(horizontalArrangement = Arrangement.spacedBy(10.dp)) {
                    Surface(shape = RoundedCornerShape(14.dp), color = PicoLime, border = BorderStroke(2.dp, JetInk)) {
                        Text("HEADS = REVEAL!", fontFamily = RubikFontFamily, fontWeight = FontWeight.Black, fontSize = 12.sp, color = JetInk, modifier = Modifier.padding(horizontal = 12.dp, vertical = 12.dp))
                    }
                    Surface(shape = RoundedCornerShape(14.dp), color = PicoGold, border = BorderStroke(2.dp, JetInk)) {
                        Text("TAILS = SECRET", fontFamily = RubikFontFamily, fontWeight = FontWeight.Black, fontSize = 12.sp, color = JetInk, modifier = Modifier.padding(horizontal = 12.dp, vertical = 12.dp))
                    }
                }
            }

            TutorialVisualKind.CH_TILT_OR_TAP -> {
                Row(horizontalArrangement = Arrangement.spacedBy(12.dp)) {
                    Surface(shape = RoundedCornerShape(14.dp), color = PicoMagenta, border = BorderStroke(2.dp, JetInk), modifier = Modifier.scale(if (t < 0.5f) 1.07f else 0.95f)) {
                        Text("⬅ PASS", fontFamily = RubikFontFamily, fontWeight = FontWeight.Black, fontSize = 15.sp, color = PureWhite, modifier = Modifier.padding(horizontal = 18.dp, vertical = 14.dp))
                    }
                    Surface(shape = RoundedCornerShape(14.dp), color = PicoLime, border = BorderStroke(2.dp, JetInk), modifier = Modifier.scale(if (t >= 0.5f) 1.07f else 0.95f)) {
                        Text("GOT IT ➡", fontFamily = RubikFontFamily, fontWeight = FontWeight.Black, fontSize = 15.sp, color = JetInk, modifier = Modifier.padding(horizontal = 18.dp, vertical = 14.dp))
                    }
                }
            }

            TutorialVisualKind.CH_TIMER -> {
                val secs = (60 - (t * 42).toInt()).coerceAtLeast(10)
                Surface(shape = RoundedCornerShape(50), color = PicoGold, border = BorderStroke(2.dp, JetInk)) {
                    Text("⏱  0:${secs.toString().padStart(2, '0')}", fontFamily = RubikFontFamily, fontWeight = FontWeight.Black, fontSize = 22.sp, color = JetInk, modifier = Modifier.padding(horizontal = 24.dp, vertical = 12.dp))
                }
            }

            TutorialVisualKind.CG_PROMPTS -> {
                Surface(shape = RoundedCornerShape(16.dp), color = PicoTangerine, border = BorderStroke(2.dp, JetInk), modifier = Modifier.scale(0.96f + t * 0.06f)) {
                    Text("✏️  \"Worst karaoke excuse?\"", fontFamily = RubikFontFamily, fontWeight = FontWeight.Black, fontSize = 15.sp, color = JetInk, modifier = Modifier.padding(horizontal = 18.dp, vertical = 14.dp))
                }
            }

            TutorialVisualKind.CG_DERANGE -> {
                Row(horizontalArrangement = Arrangement.spacedBy(10.dp), verticalAlignment = Alignment.CenterVertically) {
                    Surface(shape = RoundedCornerShape(12.dp), color = PicoGold, border = BorderStroke(2.dp, JetInk)) {
                        Text("ALEX", fontFamily = RubikFontFamily, fontWeight = FontWeight.Black, fontSize = 13.sp, color = JetInk, modifier = Modifier.padding(horizontal = 12.dp, vertical = 10.dp))
                    }
                    Text("⇄", fontFamily = RubikFontFamily, fontWeight = FontWeight.Black, fontSize = 22.sp, color = panelText)
                    Surface(shape = RoundedCornerShape(12.dp), color = PicoCobalt, border = BorderStroke(2.dp, JetInk)) {
                        Text("BEA'S JOKE", fontFamily = RubikFontFamily, fontWeight = FontWeight.Black, fontSize = 13.sp, color = PureWhite, modifier = Modifier.padding(horizontal = 12.dp, vertical = 10.dp))
                    }
                }
            }

            TutorialVisualKind.CG_VOTE -> {
                Surface(shape = RoundedCornerShape(50), color = PicoGold, border = BorderStroke(2.dp, JetInk), modifier = Modifier.scale(0.95f + t * 0.08f)) {
                    Text("👑 +1/VOTE  •  +2 TOP", fontFamily = RubikFontFamily, fontWeight = FontWeight.Black, fontSize = 16.sp, color = JetInk, modifier = Modifier.padding(horizontal = 20.dp, vertical = 12.dp))
                }
            }

            TutorialVisualKind.ML_PROMPT -> {
                Surface(shape = RoundedCornerShape(16.dp), color = PicoTeal, border = BorderStroke(2.dp, JetInk), modifier = Modifier.scale(0.96f + t * 0.06f)) {
                    Text("\"Most likely to lose their keys?\"", fontFamily = RubikFontFamily, fontWeight = FontWeight.Black, fontSize = 15.sp, color = JetInk, modifier = Modifier.padding(horizontal = 18.dp, vertical = 14.dp))
                }
            }

            TutorialVisualKind.ML_TALLY -> {
                Surface(shape = RoundedCornerShape(50), color = PicoGold, border = BorderStroke(2.dp, JetInk), modifier = Modifier.scale(0.95f + t * 0.07f)) {
                    Text("4 OUT OF 6 VOTES ➔ CARLO!", fontFamily = RubikFontFamily, fontWeight = FontWeight.Black, fontSize = 15.sp, color = JetInk, modifier = Modifier.padding(horizontal = 18.dp, vertical = 12.dp))
                }
            }

            TutorialVisualKind.ML_CONSEQUENCE -> {
                Surface(shape = RoundedCornerShape(14.dp), color = PicoMagenta, border = BorderStroke(2.dp, JetInk)) {
                    Text("🎤 SPOTLIGHT MINI-DARE", fontFamily = RubikFontFamily, fontWeight = FontWeight.Black, fontSize = 15.sp, color = PureWhite, modifier = Modifier.padding(horizontal = 18.dp, vertical = 12.dp))
                }
            }

            TutorialVisualKind.CN_TEAMS -> {
                Row(horizontalArrangement = Arrangement.spacedBy(10.dp)) {
                    Surface(shape = RoundedCornerShape(14.dp), color = PicoMagenta, border = BorderStroke(2.dp, JetInk)) {
                        Text("RED SPYMASTER", fontFamily = RubikFontFamily, fontWeight = FontWeight.Black, fontSize = 12.sp, color = PureWhite, modifier = Modifier.padding(horizontal = 12.dp, vertical = 12.dp))
                    }
                    Surface(shape = RoundedCornerShape(14.dp), color = PicoCobalt, border = BorderStroke(2.dp, JetInk)) {
                        Text("BLUE SPYMASTER", fontFamily = RubikFontFamily, fontWeight = FontWeight.Black, fontSize = 12.sp, color = PureWhite, modifier = Modifier.padding(horizontal = 12.dp, vertical = 12.dp))
                    }
                }
            }

            TutorialVisualKind.CN_SPYMASTER -> {
                Surface(shape = RoundedCornerShape(50), color = PicoGold, border = BorderStroke(2.dp, JetInk), modifier = Modifier.scale(0.95f + t * 0.07f)) {
                    Text("CLUE: \"OCEAN\"  3", fontFamily = RubikFontFamily, fontWeight = FontWeight.Black, fontSize = 18.sp, color = JetInk, modifier = Modifier.padding(horizontal = 22.dp, vertical = 12.dp))
                }
            }

            TutorialVisualKind.CN_LOCKOUT -> {
                Surface(shape = RoundedCornerShape(14.dp), color = PicoMagenta, border = BorderStroke(2.5.dp, picoboomOutlineFor(PicoMagenta)), modifier = Modifier.scale(0.95f + t * 0.08f)) {
                    Text("🚨 LOCKOUT = INSTANT LOSS", fontFamily = RubikFontFamily, fontWeight = FontWeight.Black, fontSize = 14.sp, color = PureWhite, modifier = Modifier.padding(horizontal = 18.dp, vertical = 12.dp))
                }
            }

            TutorialVisualKind.IN_ROLES -> {
                Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                    listOf("MASTER", "INSIDER", "COMMONS").forEachIndexed { idx, label ->
                        val active = (t * 3).toInt() % 3 == idx
                        Surface(shape = RoundedCornerShape(12.dp), color = if (active) PicoGold else PicoTeal, border = BorderStroke(2.dp, JetInk)) {
                            Text(label, fontFamily = RubikFontFamily, fontWeight = FontWeight.Black, fontSize = 12.sp, color = JetInk, modifier = Modifier.padding(horizontal = 10.dp, vertical = 10.dp))
                        }
                    }
                }
            }

            TutorialVisualKind.IN_QUIZ -> {
                Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                    Surface(shape = RoundedCornerShape(50), color = PicoLime, border = BorderStroke(2.dp, JetInk)) {
                        Text("YES", fontFamily = RubikFontFamily, fontWeight = FontWeight.Black, fontSize = 14.sp, color = JetInk, modifier = Modifier.padding(horizontal = 16.dp, vertical = 10.dp))
                    }
                    Surface(shape = RoundedCornerShape(50), color = PicoMagenta, border = BorderStroke(2.dp, JetInk)) {
                        Text("NO", fontFamily = RubikFontFamily, fontWeight = FontWeight.Black, fontSize = 14.sp, color = PureWhite, modifier = Modifier.padding(horizontal = 16.dp, vertical = 10.dp))
                    }
                    Surface(shape = RoundedCornerShape(50), color = PicoTeal, border = BorderStroke(2.dp, JetInk)) {
                        Text("?", fontFamily = RubikFontFamily, fontWeight = FontWeight.Black, fontSize = 14.sp, color = JetInk, modifier = Modifier.padding(horizontal = 16.dp, vertical = 10.dp))
                    }
                }
            }

            TutorialVisualKind.IN_DEDUCTION -> {
                Surface(shape = RoundedCornerShape(50), color = PicoGold, border = BorderStroke(2.dp, JetInk), modifier = Modifier.scale(0.95f + t * 0.07f)) {
                    Text("VOTE: IS GUESSER INSIDER?", fontFamily = RubikFontFamily, fontWeight = FontWeight.Black, fontSize = 14.sp, color = JetInk, modifier = Modifier.padding(horizontal = 18.dp, vertical = 12.dp))
                }
            }

            TutorialVisualKind.IN_BLACK_MODE -> {
                Surface(shape = RoundedCornerShape(14.dp), color = PicoViolet, border = BorderStroke(2.5.dp, picoboomOutlineFor(PicoViolet)), modifier = Modifier.scale(0.95f + t * 0.07f)) {
                    Text("🖤 INSIDER BLACK + FOLLOWER", fontFamily = RubikFontFamily, fontWeight = FontWeight.Black, fontSize = 14.sp, color = PureWhite, modifier = Modifier.padding(horizontal = 16.dp, vertical = 12.dp))
                }
            }

            TutorialVisualKind.CH_TARGET -> {
                Row(horizontalArrangement = Arrangement.spacedBy(10.dp), verticalAlignment = Alignment.CenterVertically) {
                    listOf(PicoMagenta, PicoTeal, PicoGold).forEachIndexed { idx, col ->
                        val active = (t * 3).toInt() % 3 == idx
                        Box(
                            modifier = Modifier
                                .size(if (active) 54.dp else 44.dp)
                                .clip(RoundedCornerShape(14.dp))
                                .background(col)
                                .border(2.5.dp, JetInk, RoundedCornerShape(14.dp))
                        )
                    }
                }
            }

            TutorialVisualKind.CH_RETICLE -> {
                Surface(
                    shape = RoundedCornerShape(14.dp),
                    color = Color.Transparent,
                    border = BorderStroke(3.dp, PureWhite),
                    modifier = Modifier.size(84.dp).scale(0.92f + t * 0.12f)
                ) {
                    Box(contentAlignment = Alignment.Center) {
                        Text("🎯 SNAP", fontFamily = RubikFontFamily, fontWeight = FontWeight.Black, fontSize = 13.sp, color = panelText)
                    }
                }
            }

            TutorialVisualKind.CH_COMPARE -> {
                Surface(shape = RoundedCornerShape(50), color = PicoGold, border = BorderStroke(2.dp, JetInk), modifier = Modifier.scale(0.95f + t * 0.08f)) {
                    Text("94% MATCH! BULLSEYE!", fontFamily = RubikFontFamily, fontWeight = FontWeight.Black, fontSize = 15.sp, color = JetInk, modifier = Modifier.padding(horizontal = 20.dp, vertical = 12.dp))
                }
            }

            TutorialVisualKind.HW_CUTOUT -> {
                Surface(shape = RoundedCornerShape(16.dp), color = PicoCobalt, border = BorderStroke(2.dp, JetInk), modifier = Modifier.scale(0.94f + t * 0.08f)) {
                    Text("⭐ STARFISH POSE", fontFamily = RubikFontFamily, fontWeight = FontWeight.Black, fontSize = 16.sp, color = PureWhite, modifier = Modifier.padding(horizontal = 20.dp, vertical = 14.dp))
                }
            }

            TutorialVisualKind.HW_FLASH -> {
                val sec = (5 - (t * 5).toInt()).coerceIn(1, 5)
                Surface(shape = RoundedCornerShape(50), color = PicoGold, border = BorderStroke(2.dp, JetInk)) {
                    Text("📸  $sec... SNAP!", fontFamily = RubikFontFamily, fontWeight = FontWeight.Black, fontSize = 20.sp, color = JetInk, modifier = Modifier.padding(horizontal = 24.dp, vertical = 12.dp))
                }
            }

            TutorialVisualKind.HW_VOTE -> {
                Row(horizontalArrangement = Arrangement.spacedBy(10.dp)) {
                    Surface(shape = RoundedCornerShape(50), color = PicoMagenta, border = BorderStroke(2.dp, JetInk)) {
                        Text("CRASHED!", fontFamily = RubikFontFamily, fontWeight = FontWeight.Black, fontSize = 13.sp, color = PureWhite, modifier = Modifier.padding(horizontal = 14.dp, vertical = 10.dp))
                    }
                    Surface(shape = RoundedCornerShape(50), color = PicoLime, border = BorderStroke(2.dp, JetInk), modifier = Modifier.scale(0.95f + t * 0.08f)) {
                        Text("PASSED!", fontFamily = RubikFontFamily, fontWeight = FontWeight.Black, fontSize = 13.sp, color = JetInk, modifier = Modifier.padding(horizontal = 16.dp, vertical = 10.dp))
                    }
                }
            }

            TutorialVisualKind.TB_FUSE -> {
                Surface(shape = RoundedCornerShape(50), color = PicoGold, border = BorderStroke(2.dp, JetInk), modifier = Modifier.scale(0.92f + t * 0.14f)) {
                    Text("🍌 TICK... TICK... ?", fontFamily = RubikFontFamily, fontWeight = FontWeight.Black, fontSize = 16.sp, color = JetInk, modifier = Modifier.padding(horizontal = 20.dp, vertical = 12.dp))
                }
            }

            TutorialVisualKind.TB_PASS -> {
                Surface(shape = RoundedCornerShape(50), color = PicoLime, border = BorderStroke(2.dp, JetInk), modifier = Modifier.scale(0.96f + t * 0.08f)) {
                    Text("PASS FAST  ➔", fontFamily = RubikFontFamily, fontWeight = FontWeight.Black, fontSize = 18.sp, color = JetInk, modifier = Modifier.padding(horizontal = 26.dp, vertical = 12.dp))
                }
            }

            TutorialVisualKind.TB_BOOM -> {
                Surface(shape = RoundedCornerShape(16.dp), color = PicoMagenta, border = BorderStroke(2.dp, JetInk), modifier = Modifier.scale(0.94f + t * 0.10f)) {
                    Text("💥 BOOM! AUTO SNAP!", fontFamily = RubikFontFamily, fontWeight = FontWeight.Black, fontSize = 16.sp, color = PureWhite, modifier = Modifier.padding(horizontal = 20.dp, vertical = 12.dp))
                }
            }
        }
    }
}
}
