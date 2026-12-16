package com.example.ui.screens

import androidx.activity.compose.BackHandler
import androidx.annotation.DrawableRes
import androidx.compose.animation.core.Animatable
import androidx.compose.animation.core.FastOutSlowInEasing
import androidx.compose.animation.core.Spring
import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.animation.core.spring
import androidx.compose.animation.core.tween
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.interaction.MutableInteractionSource
import androidx.compose.foundation.interaction.collectIsDraggedAsState
import androidx.compose.foundation.interaction.collectIsPressedAsState
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.BoxWithConstraints
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.aspectRatio
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.offset
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.statusBarsPadding
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.pager.HorizontalPager
import androidx.compose.foundation.pager.rememberPagerState
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.rounded.ArrowBack
import androidx.compose.material.icons.automirrored.rounded.HelpOutline
import androidx.compose.material.icons.rounded.PersonAdd
import androidx.compose.material.icons.rounded.Settings
import androidx.compose.material3.Icon
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.minimumInteractiveComponentSize
import androidx.compose.material3.ripple
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableLongStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.scale
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.hapticfeedback.HapticFeedbackType
import androidx.compose.ui.input.pointer.PointerEventType
import androidx.compose.ui.input.pointer.pointerInput
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.LocalHapticFeedback
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.semantics.clearAndSetSemantics
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.semantics.heading
import androidx.compose.ui.semantics.progressBarRangeInfo
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.semantics.ProgressBarRangeInfo
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.R
import com.example.data.LocalReducedMotion
import com.example.multiplayer.PlayRoutingTier
import com.example.multiplayer.contentButtonLabel
import com.example.multiplayer.playTier
import com.example.multiplayer.supportsContentCustomization
import androidx.compose.runtime.CompositionLocalProvider
import com.example.audio.HeaderMuteButton
import com.example.audio.LocalPartyAudio
import com.example.audio.PartyAudioEffect
import com.example.audio.SfxKind
import com.example.audio.defaultAudioMood
import com.example.ui.components.ActiveGameThemeState
import com.example.ui.components.AutoFitPillLabel
import com.example.ui.components.ComicModeHeroBanner
import com.example.ui.components.DoubleOutlinedStickerText
import com.example.ui.components.InGameLoserSettingsSheet
import com.example.ui.components.InGameTutorialDialog
import com.example.ui.components.LocalActiveGameTheme
import com.example.ui.components.ModeSelectorItem
import com.example.ui.components.ModeVariantRegistry
import com.example.ui.components.PicoboomSolidPillButton
import com.example.ui.components.StackedModeStickerTitle
import com.example.ui.components.StickerIcon
import com.example.ui.components.StickerIconKind
import com.example.ui.components.VariantStickerCardDeck
import com.example.ui.components.supportsLoserConsequences
import com.example.ui.theme.JetInk
import com.example.ui.theme.PicoCobalt
import com.example.ui.theme.PicoCrimsonSplash
import com.example.ui.theme.PicoDisplayFontFamily
import com.example.ui.theme.PicoElectricGreen
import com.example.ui.theme.PicoGold
import com.example.ui.theme.PicoLime
import com.example.ui.theme.PicoMagenta
import com.example.ui.theme.PicoNeonYellow
import com.example.ui.theme.PicoTangerine
import com.example.ui.theme.PicoTeal
import com.example.ui.theme.PicoViolet
import com.example.ui.theme.PicoboomTheme
import com.example.ui.theme.PureBlack
import com.example.ui.theme.PureWhite
import com.example.ui.theme.RichInk
import com.example.ui.theme.UiSansFontFamily
import com.example.viewmodel.MainGameMode
import kotlinx.coroutines.delay

private enum class HubCategory(
    val id: String,
    val label: String,
    val icon: StickerIconKind?
) {
    ALL("all", "All games", null),
    CAMERA("camera", "Camera party", StickerIconKind.CAMERA_SNAP),
    CLASSICS("classics", "Party classics", StickerIconKind.STAR_FAVORITE),
    DEDUCTION("deduction", "Social deduction", StickerIconKind.SEARCH_GLASS),
    WORD("word", "Word & mind", StickerIconKind.DECK_CARDS),
    CREATIVE("creative", "Creative & deep", StickerIconKind.BRUSH_PAINT)
}

private fun MainGameMode.hubCategory(): HubCategory = when (this) {
    MainGameMode.COLOR_HUNT,
    MainGameMode.HOLE_IN_THE_WALL,
    MainGameMode.TIK_TIK_BANANA -> HubCategory.CAMERA

    MainGameMode.TRUTH_OR_DARE,
    MainGameMode.WAVELENGTH,
    MainGameMode.MOST_LIKELY_TO,
    MainGameMode.PARANOIA,
    MainGameMode.CHARADES -> HubCategory.CLASSICS

    MainGameMode.SECRET_COUNCIL,
    MainGameMode.MYSTERY_HEIST,
    MainGameMode.INSIDER,
    MainGameMode.CODENAMES -> HubCategory.DEDUCTION

    MainGameMode.JUST_ONE,
    MainGameMode.MONIKERS,
    MainGameMode.DECRYPTO,
    MainGameMode.SO_CLOVER -> HubCategory.WORD

    MainGameMode.TELESTRATIONS,
    MainGameMode.DEEP_TALKS,
    MainGameMode.HUGOT,
    MainGameMode.COMEDY_GOD -> HubCategory.CREATIVE
}

private fun MainGameMode.cardColor(): Color = when (this) {
    MainGameMode.TRUTH_OR_DARE -> PicoTangerine
    MainGameMode.WAVELENGTH -> PicoCobalt
    MainGameMode.JUST_ONE -> PicoLime
    MainGameMode.MONIKERS -> PicoViolet
    MainGameMode.TELESTRATIONS -> PicoMagenta
    MainGameMode.DECRYPTO -> PicoTeal
    MainGameMode.SECRET_COUNCIL -> PicoCrimsonSplash
    MainGameMode.MYSTERY_HEIST -> PicoGold
    MainGameMode.SO_CLOVER -> PicoElectricGreen
    MainGameMode.DEEP_TALKS -> PicoViolet
    MainGameMode.HUGOT -> PicoMagenta
    MainGameMode.PARANOIA -> PicoGold
    MainGameMode.CHARADES -> PicoTangerine
    MainGameMode.COMEDY_GOD -> PicoCobalt
    MainGameMode.MOST_LIKELY_TO -> PicoTeal
    MainGameMode.CODENAMES -> PicoCrimsonSplash
    MainGameMode.INSIDER -> PicoViolet
    MainGameMode.COLOR_HUNT -> PicoTeal
    MainGameMode.HOLE_IN_THE_WALL -> PicoCobalt
    MainGameMode.TIK_TIK_BANANA -> PicoGold
}

@DrawableRes
private fun MainGameMode.cardDrawableRes(): Int = when (this) {
    MainGameMode.TRUTH_OR_DARE -> R.drawable.card_truth_or_dare
    MainGameMode.WAVELENGTH -> R.drawable.card_wavelength
    MainGameMode.JUST_ONE -> R.drawable.card_just_one
    MainGameMode.MONIKERS -> R.drawable.card_monikers
    MainGameMode.TELESTRATIONS -> R.drawable.card_telestrations
    MainGameMode.DECRYPTO -> R.drawable.card_decrypto
    MainGameMode.SECRET_COUNCIL -> R.drawable.card_secret_council
    MainGameMode.MYSTERY_HEIST -> R.drawable.card_mystery_heist
    MainGameMode.SO_CLOVER -> R.drawable.card_so_clover
    MainGameMode.DEEP_TALKS -> R.drawable.card_deep_talks
    MainGameMode.HUGOT -> R.drawable.card_hugot
    MainGameMode.PARANOIA -> R.drawable.card_paranoia
    MainGameMode.CHARADES -> R.drawable.card_charades
    MainGameMode.COMEDY_GOD -> R.drawable.card_comedy_god
    MainGameMode.MOST_LIKELY_TO -> R.drawable.card_most_likely_to
    MainGameMode.CODENAMES -> R.drawable.card_codenames
    MainGameMode.INSIDER -> R.drawable.card_insider
    MainGameMode.COLOR_HUNT -> R.drawable.card_color_hunt
    MainGameMode.HOLE_IN_THE_WALL -> R.drawable.card_hole_in_the_wall
    MainGameMode.TIK_TIK_BANANA -> R.drawable.card_tik_tik_banana
}

private enum class CardBadgeKind(val label: String) {
    POPULAR("Popular"),
    MULTI("Multi"),
    DEEP("Deep"),
    CAMERA("Camera")
}

private fun MainGameMode.cardBadge(): CardBadgeKind? = when (this) {
    MainGameMode.COLOR_HUNT,
    MainGameMode.HOLE_IN_THE_WALL,
    MainGameMode.TIK_TIK_BANANA -> CardBadgeKind.CAMERA
    MainGameMode.TRUTH_OR_DARE,
    MainGameMode.WAVELENGTH,
    MainGameMode.CODENAMES,
    MainGameMode.INSIDER,
    MainGameMode.MOST_LIKELY_TO -> CardBadgeKind.POPULAR
    MainGameMode.SECRET_COUNCIL,
    MainGameMode.MYSTERY_HEIST,
    MainGameMode.TELESTRATIONS -> CardBadgeKind.MULTI
    MainGameMode.DEEP_TALKS -> CardBadgeKind.DEEP
    else -> null
}

/**
 * Screen 0 — Custom Illustrated Splash / Loading Screen:
 * Full-bleed sunburst mascot artwork with smooth comic loading progress bar
 * that transitions cleanly into the Home Hub.
 */
@Composable
fun SplashScreen(
    hapticsEnabled: Boolean,
    onPlayClick: () -> Unit,
    onJoinRoomClick: () -> Unit = {},
    onOpenDecks: () -> Unit = {},
    onOpenPlayers: () -> Unit = {},
    onOpenSettings: () -> Unit = {}
) {
    val reducedMotion = LocalReducedMotion.current
    val audio = LocalPartyAudio.current
    var advanced by remember { mutableStateOf(false) }
    val advanceNow = {
        if (!advanced) {
            advanced = true
            audio.unlockFromUserInteraction()
            audio.playSfx(SfxKind.MASCOT_BOUNCE)
            onPlayClick()
        }
    }
    val progressAnim = remember { Animatable(0f) }

    LaunchedEffect(reducedMotion) {
        progressAnim.animateTo(
            targetValue = 1f,
            animationSpec = tween(
                durationMillis = if (reducedMotion) 550 else 1450,
                easing = FastOutSlowInEasing
            )
        )
        delay(120L)
        advanceNow()
    }

    BoxWithConstraints(
        modifier = Modifier
            .fillMaxSize()
            .background(PicoTangerine)
            .semantics(mergeDescendants = true) {
                contentDescription = "Deep Game loading. Tap to continue"
            }
            .clickable(
                interactionSource = remember { MutableInteractionSource() },
                indication = null,
                role = Role.Button,
                onClick = advanceNow
            )
            .testTag("splash_launch_screen")
    ) {
        val screenHeight = maxHeight
        Image(
            painter = painterResource(id = R.drawable.splash_loading_art),
            contentDescription = null,
            contentScale = ContentScale.Crop,
            alignment = Alignment.Center,
            modifier = Modifier.fillMaxSize()
        )

        Column(
            horizontalAlignment = Alignment.CenterHorizontally,
            verticalArrangement = Arrangement.spacedBy(8.dp),
            modifier = Modifier
                .align(Alignment.BottomCenter)
                .navigationBarsPadding()
                .padding(horizontal = 42.dp)
                .padding(bottom = (screenHeight * 0.23f).coerceIn(136.dp, 220.dp))
                .widthIn(max = 264.dp)
        ) {
            Surface(
                shape = RoundedCornerShape(50),
                color = JetInk.copy(alpha = 0.72f),
                border = BorderStroke(2.5.dp, JetInk),
                shadowElevation = 6.dp,
                modifier = Modifier
                    .fillMaxWidth()
                    .height(16.dp)
                    .testTag("splash_loading_progress")
                    .semantics {
                        progressBarRangeInfo = ProgressBarRangeInfo(
                            current = progressAnim.value,
                            range = 0f..1f
                        )
                    }
            ) {
                Box(
                    modifier = Modifier
                        .fillMaxSize()
                        .padding(2.5.dp)
                        .clip(RoundedCornerShape(50))
                ) {
                    val loadingBrush = remember {
                        Brush.horizontalGradient(
                            listOf(PureWhite, PicoNeonYellow)
                        )
                    }
                    Box(
                        modifier = Modifier
                            .fillMaxHeight()
                            .fillMaxWidth(progressAnim.value.coerceIn(0.06f, 1f))
                            .clip(RoundedCornerShape(50))
                            .background(loadingBrush)
                    )
                }
            }

            DoubleOutlinedStickerText(
                text = "LOADING",
                fontSize = 13.sp,
                fillColor = PureWhite,
                innerOutlineColor = JetInk,
                outerContourColor = JetInk,
                outerStrokeDp = 3.dp,
                innerStrokeDp = 2.dp,
                shadowOffsetDp = 1.dp,
                maxLines = 1,
                fontFamily = PicoDisplayFontFamily
            )
        }
    }
}

/**
 * Screen 1 — Authentic Picoboom Home Hub + Pre-Game Mode Lobby for all 20 modes.
 */
@Composable
fun ModeSelectScreen(
    hapticsEnabled: Boolean,
    onBack: () -> Unit,
    onOpenSettings: () -> Unit,
    onSelectMode: (MainGameMode, String) -> Unit,
    playerCount: Int = 2,
    onOpenPlayers: () -> Unit = {},
    onOpenDecks: (MainGameMode) -> Unit = {},
    onJoinRoomClick: () -> Unit = {}
) {
    val items = ModeVariantRegistry.ALL_ITEMS
    var lobbyModeIndex by rememberSaveable { mutableIntStateOf(-1) }

    if (lobbyModeIndex >= 0) {
        BackHandler { lobbyModeIndex = -1 }
        ModeLobbyView(
            items = items,
            initialModeIndex = lobbyModeIndex.coerceIn(0, items.lastIndex),
            playerCount = playerCount,
            hapticsEnabled = hapticsEnabled,
            onBackToCatalog = { lobbyModeIndex = -1 },
            onOpenPlayers = onOpenPlayers,
            onOpenDecks = onOpenDecks,
            onOpenSettings = onOpenSettings,
            onSelectMode = onSelectMode
        )
    } else {
        ModeCatalogHubView(
            items = items,
            playerCount = playerCount,
            hapticsEnabled = hapticsEnabled,
            onBack = onBack,
            onOpenPlayers = onOpenPlayers,
            onJoinRoomClick = onJoinRoomClick,
            onOpenSettings = onOpenSettings,
            onOpenLobby = { idx -> lobbyModeIndex = idx }
        )
    }
}

/**
 * Authentic Picoboom Home Hub:
 * - Pure OLED #000000 canvas (or crisp #F5F5F8 Light canvas)
 * - Auto-rotating full-bleed Hero Spotlight across all 20 modes (pauses on touch)
 *   with small double-outlined "DEEP GAME" wordmark top-left, bare white Players & Settings icons top-right,
 *   huge 2-tone outlined title, and side-by-side "Play" + "Join Room" pills
 * - Grouped 2-column vibrant borderless portrait game cards with 2-tone outlined titles, mascots, & crisp white badges
 */
@Composable
private fun ModeCatalogHubView(
    items: List<ModeSelectorItem>,
    playerCount: Int,
    hapticsEnabled: Boolean,
    onBack: () -> Unit,
    onOpenPlayers: () -> Unit,
    onJoinRoomClick: () -> Unit,
    onOpenSettings: () -> Unit,
    onOpenLobby: (Int) -> Unit
) {
    val themeColors = PicoboomTheme.colors
    val reducedMotion = LocalReducedMotion.current
    val initialHeroIndex = remember(items) {
        items.indexOfFirst { it.mode == MainGameMode.WAVELENGTH }.takeIf { it >= 0 } ?: 0
    }
    val heroPagerState = rememberPagerState(
        initialPage = initialHeroIndex,
        pageCount = { items.size }
    )
    val isHeroDragged by heroPagerState.interactionSource.collectIsDraggedAsState()
    var isHeroTouched by remember { mutableStateOf(false) }
    var heroPauseUntilMs by remember { mutableLongStateOf(0L) }

    LaunchedEffect(reducedMotion) {
        while (true) {
            delay(3800L)
            if (!reducedMotion &&
                !isHeroTouched &&
                !isHeroDragged &&
                !heroPagerState.isScrollInProgress &&
                System.currentTimeMillis() >= heroPauseUntilMs &&
                items.size > 1
            ) {
                val nextPage = (heroPagerState.currentPage + 1) % items.size
                heroPagerState.animateScrollToPage(nextPage)
            }
        }
    }

    val activeHeroIndex = heroPagerState.currentPage.coerceIn(0, items.lastIndex)
    val featuredItem = items[activeHeroIndex]

    val sections = remember(items) {
        listOf(
            Triple(HubCategory.CLASSICS, "Party classics", items.withIndex().filter { it.value.mode.hubCategory() == HubCategory.CLASSICS }),
            Triple(HubCategory.CAMERA, "Camera party", items.withIndex().filter { it.value.mode.hubCategory() == HubCategory.CAMERA }),
            Triple(HubCategory.DEDUCTION, "Social deduction", items.withIndex().filter { it.value.mode.hubCategory() == HubCategory.DEDUCTION }),
            Triple(HubCategory.WORD, "Word & mind", items.withIndex().filter { it.value.mode.hubCategory() == HubCategory.WORD }),
            Triple(HubCategory.CREATIVE, "Creative & deep", items.withIndex().filter { it.value.mode.hubCategory() == HubCategory.CREATIVE })
        )
    }

    LazyColumn(
        modifier = Modifier
            .fillMaxSize()
            .background(themeColors.stageBg),
        contentPadding = PaddingValues(bottom = 36.dp)
    ) {
        // 1. Top Header Bar + Dynamic Auto-Rotating Artwork Hero Spotlight + Side-by-Side Play & Join Room
        item(key = "picoboom_hero_banner") {
            Column(modifier = Modifier.fillMaxWidth()) {
                // Clean top header above the hero artwork so embedded artwork titles never collide with DEEP GAME
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .background(themeColors.stageBg)
                        .statusBarsPadding()
                        .padding(horizontal = 18.dp, vertical = 10.dp),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    DoubleOutlinedStickerText(
                        text = "DEEP GAME",
                        fontSize = 20.sp,
                        fillColor = PureWhite,
                        innerOutlineColor = JetInk,
                        outerContourColor = if (themeColors.isDark) PureWhite else JetInk,
                        outerStrokeDp = 7.dp,
                        innerStrokeDp = 4.dp,
                        shadowOffsetDp = 2.dp,
                        maxLines = 1,
                        fontFamily = PicoDisplayFontFamily
                    )

                    Row(
                        horizontalArrangement = Arrangement.spacedBy(4.dp),
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        PicoboomBareIconAction(
                            onClick = onOpenPlayers,
                            hapticsEnabled = hapticsEnabled,
                            testTag = "hub_add_players_button",
                            accessibilityLabel = if (playerCount > 0) "Players, $playerCount selected" else "Players"
                        ) {
                            Box(contentAlignment = Alignment.Center) {
                                Icon(
                                    imageVector = Icons.Rounded.PersonAdd,
                                    contentDescription = null,
                                    tint = themeColors.primaryText,
                                    modifier = Modifier.size(26.dp)
                                )
                                if (playerCount > 0) {
                                    Box(
                                        modifier = Modifier
                                            .align(Alignment.TopEnd)
                                            .offset(x = 5.dp, y = (-3).dp)
                                            .clip(CircleShape)
                                            .background(PicoElectricGreen)
                                            .padding(horizontal = 5.dp, vertical = 1.dp)
                                            .clearAndSetSemantics {}
                                    ) {
                                        Text(
                                            text = "$playerCount",
                                            fontFamily = UiSansFontFamily,
                                            fontWeight = FontWeight.ExtraBold,
                                            fontSize = 11.sp,
                                            color = RichInk
                                        )
                                    }
                                }
                            }
                        }

                        HeaderMuteButton(
                            sizeDp = 38
                        )

                        PicoboomBareIconAction(
                            onClick = onOpenSettings,
                            hapticsEnabled = hapticsEnabled,
                            testTag = "hub_settings_button"
                        ) {
                            Icon(
                                imageVector = Icons.Rounded.Settings,
                                contentDescription = "Settings",
                                tint = themeColors.primaryText,
                                modifier = Modifier.size(27.dp)
                            )
                        }
                    }
                }

                BoxWithConstraints(
                    modifier = Modifier
                        .fillMaxWidth()
                        .pointerInput(Unit) {
                            awaitPointerEventScope {
                                while (true) {
                                    val event = awaitPointerEvent()
                                    when (event.type) {
                                        PointerEventType.Press,
                                        PointerEventType.Move -> {
                                            isHeroTouched = true
                                        }
                                        PointerEventType.Release,
                                        PointerEventType.Exit -> {
                                            isHeroTouched = false
                                            heroPauseUntilMs = System.currentTimeMillis() + 5000L
                                        }
                                        else -> Unit
                                    }
                                }
                            }
                        }
                ) {
                    val heroHeight = (maxWidth * 1.04f).coerceIn(396.dp, 500.dp)
                    Box(
                        modifier = Modifier
                            .fillMaxWidth()
                            .height(heroHeight)
                    ) {
                        HorizontalPager(
                            state = heroPagerState,
                            modifier = Modifier.fillMaxSize()
                        ) { page ->
                            val pageItem = items[page]
                            Box(modifier = Modifier.fillMaxSize()) {
                                Image(
                                    painter = painterResource(id = pageItem.mode.cardDrawableRes()),
                                    contentDescription = pageItem.title,
                                    contentScale = ContentScale.Crop,
                                    alignment = Alignment.TopCenter,
                                    modifier = Modifier.fillMaxSize()
                                )
                                // Smooth top & bottom transition fades into stageBg
                                val heroFadeBrush = remember(themeColors.stageBg) {
                                    Brush.verticalGradient(
                                        0.00f to themeColors.stageBg.copy(alpha = 0.65f),
                                        0.07f to Color.Transparent,
                                        0.62f to Color.Transparent,
                                        0.88f to themeColors.stageBg.copy(alpha = 0.86f),
                                        1.00f to themeColors.stageBg
                                    )
                                }
                                Box(
                                    modifier = Modifier
                                        .fillMaxSize()
                                        .background(heroFadeBrush)
                                )
                            }
                        }

                        // Bottom-anchored Side-by-Side "Play" & "Join Room" pills (no duplicate overlaid title)
                        Row(
                            modifier = Modifier
                                .align(Alignment.BottomCenter)
                                .fillMaxWidth()
                                .padding(horizontal = 22.dp, vertical = 14.dp)
                                .widthIn(max = 360.dp),
                            horizontalArrangement = Arrangement.spacedBy(10.dp),
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            PicoboomSolidPillButton(
                                text = "Play",
                                onClick = { onOpenLobby(activeHeroIndex) },
                                containerColor = PureWhite,
                                contentColor = PureBlack,
                                height = 50.dp,
                                fontSize = 16.sp,
                                hapticsEnabled = hapticsEnabled,
                                modifier = Modifier
                                    .weight(1f)
                                    .semantics {
                                        contentDescription = "Play ${featuredItem.title}"
                                    },
                                testTag = "hero_featured_play_button"
                            )
                            PicoboomSolidPillButton(
                                text = "Join Room",
                                onClick = onJoinRoomClick,
                                containerColor = themeColors.pillMutedBg,
                                contentColor = themeColors.primaryText,
                                borderColor = PureWhite.copy(alpha = 0.24f),
                                leadingIcon = StickerIconKind.WIFI_HOTSPOT,
                                height = 50.dp,
                                fontSize = 15.sp,
                                hapticsEnabled = hapticsEnabled,
                                modifier = Modifier.weight(1f),
                                testTag = "hub_join_room_button"
                            )
                        }
                    }
                }
            }
        }

        // 2. Grouped 2-Column Vibrant Portrait Game Cards (all 20 modes)
        sections.forEach { (category, sectionTitle, indexedItems) ->
            item(key = "section_header_${category.id}") {
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(start = 20.dp, end = 20.dp, top = 20.dp, bottom = 12.dp),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(10.dp)
                ) {
                    StickerIcon(
                        kind = category.icon ?: StickerIconKind.STAR_FAVORITE,
                        size = 24.dp,
                        stickerHalo = false
                    )
                    Text(
                        text = sectionTitle,
                        fontFamily = UiSansFontFamily,
                        fontWeight = FontWeight.Bold,
                        fontSize = 19.sp,
                        letterSpacing = (-0.25).sp,
                        color = themeColors.primaryText,
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis,
                        modifier = Modifier.semantics { heading() }
                    )
                }
            }

            val rows = indexedItems.chunked(2)
            items(
                items = rows,
                key = { row -> "row_${category.id}_${row.first().value.mode.name}" }
            ) { rowPair ->
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(horizontal = 16.dp, vertical = 6.dp),
                    horizontalArrangement = Arrangement.spacedBy(12.dp)
                ) {
                    rowPair.forEach { (globalIdx, item) ->
                        PicoboomPortraitGameCard(
                            item = item,
                            onClick = { onOpenLobby(globalIdx) },
                            hapticsEnabled = hapticsEnabled,
                            modifier = Modifier.weight(1f)
                        )
                    }
                    if (rowPair.size == 1) {
                        Spacer(modifier = Modifier.weight(1f))
                    }
                }
            }
        }

        item(key = "hub_bottom_nav_pad") {
            Spacer(modifier = Modifier.navigationBarsPadding())
        }
    }
}

/**
 * Authentic Picoboom 2-Column Portrait Game Card using our custom full-bleed poster artworks:
 * - Edge-to-edge 22dp rounded poster image (title & mascot are already illustrated inside the artwork)
 * - No duplicate overlaid titles, Canvas circles, or vector mascots
 * - Crisp Pure White floating pill badge ("Popular" / "Multi" / "Camera" / "Deep") at bottom-right
 */
@Composable
private fun PicoboomPortraitGameCard(
    item: ModeSelectorItem,
    onClick: () -> Unit,
    hapticsEnabled: Boolean,
    modifier: Modifier = Modifier
) {
    val haptic = LocalHapticFeedback.current
    val interactionSource = remember { MutableInteractionSource() }
    val isPressed by interactionSource.collectIsPressedAsState()
    val scale by animateFloatAsState(
        targetValue = if (isPressed) 0.96f else 1f,
        animationSpec = spring(dampingRatio = Spring.DampingRatioMediumBouncy),
        label = "portraitCardScale"
    )

    val badge = item.mode.cardBadge()
    val shape = RoundedCornerShape(22.dp)

    Box(
        modifier = modifier
            .aspectRatio(0.68f)
            .scale(scale)
            .clip(shape)
            .background(item.mode.cardColor(), shape)
            .testTag("mode_card_${item.mode.name.lowercase()}")
            .semantics(mergeDescendants = true) {
                contentDescription = if (badge != null) "${item.title}, ${badge.label}" else item.title
            }
            .clickable(
                interactionSource = interactionSource,
                indication = ripple(color = PureWhite.copy(alpha = 0.24f)),
                role = Role.Button,
                onClick = {
                    if (hapticsEnabled) haptic.performHapticFeedback(HapticFeedbackType.TextHandleMove)
                    onClick()
                }
            )
    ) {
        Image(
            painter = painterResource(id = item.mode.cardDrawableRes()),
            contentDescription = null,
            contentScale = ContentScale.Crop,
            alignment = Alignment.Center,
            modifier = Modifier.fillMaxSize()
        )

        // Crisp Pure White floating pill badge with left monochrome icon at bottom-right
        if (badge != null) {
            Surface(
                shape = RoundedCornerShape(50),
                color = PureWhite,
                border = BorderStroke(1.dp, JetInk.copy(alpha = 0.14f)),
                shadowElevation = 4.dp,
                modifier = Modifier
                    .align(Alignment.BottomEnd)
                    .padding(9.dp)
            ) {
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(4.dp),
                    modifier = Modifier.padding(horizontal = 10.dp, vertical = 5.dp)
                ) {
                    CardBadgeGlyph(
                        kind = badge,
                        color = JetInk,
                        cutoutColor = PureWhite,
                        modifier = Modifier.size(13.dp)
                    )
                    Text(
                        text = badge.label,
                        fontFamily = UiSansFontFamily,
                        fontWeight = FontWeight.Bold,
                        fontSize = 12.sp,
                        letterSpacing = (-0.2).sp,
                        color = JetInk,
                        maxLines = 1,
                        softWrap = false
                    )
                }
            }
        }
    }
}

@Composable
private fun CardBadgeGlyph(
    kind: CardBadgeKind,
    color: Color,
    cutoutColor: Color,
    modifier: Modifier = Modifier
) {
    val badgePath = remember { Path() }
    Canvas(modifier = modifier) {
        val w = size.width
        val h = size.height
        when (kind) {
            CardBadgeKind.POPULAR -> {
                // Solid rounded flame matching Picoboom's "Popular" chip icon
                badgePath.reset()
                badgePath.moveTo(w * 0.56f, h * 0.05f)
                badgePath.cubicTo(w * 0.62f, h * 0.24f, w * 0.88f, h * 0.36f, w * 0.88f, h * 0.62f)
                badgePath.cubicTo(w * 0.88f, h * 0.84f, w * 0.71f, h * 0.96f, w * 0.50f, h * 0.96f)
                badgePath.cubicTo(w * 0.27f, h * 0.96f, w * 0.12f, h * 0.82f, w * 0.12f, h * 0.60f)
                badgePath.cubicTo(w * 0.12f, h * 0.45f, w * 0.21f, h * 0.33f, w * 0.28f, h * 0.26f)
                badgePath.cubicTo(w * 0.27f, h * 0.36f, w * 0.32f, h * 0.41f, w * 0.37f, h * 0.41f)
                badgePath.cubicTo(w * 0.36f, h * 0.24f, w * 0.45f, h * 0.12f, w * 0.56f, h * 0.05f)
                badgePath.close()
                drawPath(badgePath, color = color)

                badgePath.reset()
                badgePath.moveTo(w * 0.52f, h * 0.50f)
                badgePath.cubicTo(w * 0.62f, h * 0.58f, w * 0.66f, h * 0.68f, w * 0.64f, h * 0.77f)
                badgePath.cubicTo(w * 0.62f, h * 0.84f, w * 0.56f, h * 0.88f, w * 0.49f, h * 0.88f)
                badgePath.cubicTo(w * 0.41f, h * 0.88f, w * 0.36f, h * 0.81f, w * 0.37f, h * 0.72f)
                badgePath.cubicTo(w * 0.38f, h * 0.63f, w * 0.45f, h * 0.56f, w * 0.52f, h * 0.50f)
                badgePath.close()
                drawPath(badgePath, color = cutoutColor)
            }
            CardBadgeKind.MULTI -> {
                // Solid dual-player silhouette for multiplayer-focused modes
                drawCircle(color = color, radius = w * 0.17f, center = Offset(w * 0.36f, h * 0.32f))
                drawCircle(color = color, radius = w * 0.14f, center = Offset(w * 0.72f, h * 0.37f))
                badgePath.reset()
                badgePath.moveTo(w * 0.56f, h * 0.88f)
                badgePath.cubicTo(w * 0.58f, h * 0.65f, w * 0.94f, h * 0.65f, w * 0.94f, h * 0.88f)
                badgePath.close()
                drawPath(badgePath, color = color)

                badgePath.reset()
                badgePath.moveTo(w * 0.08f, h * 0.88f)
                badgePath.cubicTo(w * 0.08f, h * 0.60f, w * 0.64f, h * 0.60f, w * 0.64f, h * 0.88f)
                badgePath.close()
                drawPath(badgePath, color = color)
            }
            CardBadgeKind.DEEP -> {
                // Solid crisp 4-point sparkle for Deep Talks
                badgePath.reset()
                badgePath.moveTo(w * 0.46f, h * 0.06f)
                badgePath.quadraticTo(w * 0.52f, h * 0.44f, w * 0.88f, h * 0.50f)
                badgePath.quadraticTo(w * 0.52f, h * 0.56f, w * 0.46f, h * 0.94f)
                badgePath.quadraticTo(w * 0.40f, h * 0.56f, w * 0.04f, h * 0.50f)
                badgePath.quadraticTo(w * 0.40f, h * 0.44f, w * 0.46f, h * 0.06f)
                badgePath.close()
                drawPath(badgePath, color = color)
                drawCircle(color = color, radius = w * 0.09f, center = Offset(w * 0.82f, h * 0.20f))
            }
            CardBadgeKind.CAMERA -> {
                // Crisp monochrome camera lens glyph for live camera party modes
                drawRoundRect(
                    color = color,
                    topLeft = Offset(w * 0.08f, h * 0.26f),
                    size = androidx.compose.ui.geometry.Size(w * 0.84f, h * 0.62f),
                    cornerRadius = androidx.compose.ui.geometry.CornerRadius(w * 0.16f, w * 0.16f)
                )
                badgePath.reset()
                badgePath.moveTo(w * 0.30f, h * 0.28f)
                badgePath.lineTo(w * 0.38f, h * 0.12f)
                badgePath.lineTo(w * 0.62f, h * 0.12f)
                badgePath.lineTo(w * 0.70f, h * 0.28f)
                badgePath.close()
                drawPath(badgePath, color = color)
                drawCircle(color = cutoutColor, radius = w * 0.20f, center = Offset(w * 0.50f, h * 0.57f))
                drawCircle(color = color, radius = w * 0.10f, center = Offset(w * 0.50f, h * 0.57f))
            }
        }
    }
}

/**
 * Authentic Picoboom Pre-Game Mode Lobby:
 * - Top ~36% vibrant illustrated mode hero scene fading seamlessly into OLED #000000 / Light canvas
 * - Bare crisp white Back arrow top-left + bare crisp white Players & Settings icons top-right
 * - Stacked double-outlined Mode Title + clean muted grey centered 1-line subtitle
 * - Horizontal Coverflow Variant Card Carousel (sleek gradient cards + white active rim + die-cut stickers)
 * - Stacked dark charcoal "? How to play" pill above wide Pure White "Play" CTA pill
 */
@Composable
private fun ModeLobbyView(
    items: List<ModeSelectorItem>,
    initialModeIndex: Int,
    playerCount: Int,
    hapticsEnabled: Boolean,
    onBackToCatalog: () -> Unit,
    onOpenPlayers: () -> Unit,
    onOpenDecks: (MainGameMode) -> Unit,
    onOpenSettings: () -> Unit,
    onSelectMode: (MainGameMode, String) -> Unit
) {
    val themeColors = PicoboomTheme.colors
    val modePagerState = rememberPagerState(
        initialPage = initialModeIndex.coerceIn(0, items.lastIndex),
        pageCount = { items.size }
    )
    val currentModeIdx = modePagerState.currentPage.coerceIn(0, items.lastIndex)
    val currentItem = items[currentModeIdx]
    val modeAccent = currentItem.mode.cardColor()
    val variants = currentItem.variants
    var selectedVariantIdx by remember(currentItem.mode) { mutableIntStateOf(0) }
    val activeVariant = variants[selectedVariantIdx.coerceIn(0, variants.lastIndex)]
    var showHowToPlaySheet by remember { mutableStateOf(false) }
    var showModeSettingsSheet by remember { mutableStateOf(false) }

    val primaryPlayText = when (currentItem.mode.playTier()) {
        PlayRoutingTier.MULTI_ONLY -> "Create or Join"
        else -> "Play"
    }

    PartyAudioEffect(mood = currentItem.mode.defaultAudioMood(), tensionLevel = 0f)
    CompositionLocalProvider(
        LocalActiveGameTheme provides ActiveGameThemeState(
            mode = currentItem.mode,
            variantId = activeVariant.id
        )
    ) {
    Box(
        modifier = Modifier
            .fillMaxSize()
            .background(themeColors.stageBg)
    ) {
        // Top Hero Banner fading into stageBg; title overlaps its bottom fade with zero dark gap
        Box(
            modifier = Modifier
                .fillMaxWidth()
                .height(238.dp)
                .align(Alignment.TopCenter)
        ) {
            HorizontalPager(
                state = modePagerState,
                modifier = Modifier.fillMaxSize()
            ) { page ->
                val pageItem = items[page]
                ComicModeHeroBanner(
                    mode = pageItem.mode,
                    mascot = pageItem.mascot,
                    accentColor = pageItem.mode.cardColor(),
                    fadeIntoStage = true,
                    variantId = if (page == currentModeIdx) activeVariant.id else null,
                    modifier = Modifier.fillMaxSize()
                )
            }
        }

        // Scrollable Content overlapping the bottom fade of the hero banner (unclipped)
        Column(
            modifier = Modifier
                .fillMaxSize()
                .widthIn(max = 580.dp)
                .align(Alignment.TopCenter)
                .verticalScroll(rememberScrollState())
                .navigationBarsPadding()
                .padding(top = 184.dp, bottom = 24.dp),
            horizontalAlignment = Alignment.CenterHorizontally,
            verticalArrangement = Arrangement.SpaceBetween
        ) {
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 24.dp),
                horizontalAlignment = Alignment.CenterHorizontally
            ) {
                    StackedModeStickerTitle(
                        title = currentItem.title,
                        accentColor = if (modeAccent == PicoGold) PicoGold else PicoNeonYellow,
                        showOuterWhiteHalo = themeColors.isDark
                    )
                    Spacer(modifier = Modifier.height(10.dp))
                    Text(
                        text = currentItem.subtitle,
                        fontFamily = UiSansFontFamily,
                        fontWeight = FontWeight.Normal,
                        fontSize = 15.sp,
                        lineHeight = 21.sp,
                        color = themeColors.secondaryText,
                        textAlign = TextAlign.Center,
                        maxLines = 2,
                        overflow = TextOverflow.Ellipsis
                    )
                }

                // Coverflow Horizontal Variant Cards
                VariantStickerCardDeck(
                    modeKey = currentItem.mode,
                    variants = variants,
                    selectedIndex = selectedVariantIdx,
                    onSelectVariant = { idx -> selectedVariantIdx = idx },
                    onLaunchVariant = { variant -> onSelectMode(currentItem.mode, variant.id) },
                    hapticsEnabled = hapticsEnabled,
                    modifier = Modifier.fillMaxWidth()
                )

                // Stacked Picoboom Footer Pills: Centered "How to play" + "Decks"/"Pairs" + Wide Pure White "Play"
                Column(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(horizontal = 24.dp),
                    horizontalAlignment = Alignment.CenterHorizontally,
                    verticalArrangement = Arrangement.spacedBy(12.dp)
                ) {
                    Row(
                        horizontalArrangement = Arrangement.spacedBy(10.dp),
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Surface(
                            shape = RoundedCornerShape(50),
                            color = themeColors.pillMutedBg,
                            modifier = Modifier
                                .minimumInteractiveComponentSize()
                                .heightIn(min = 48.dp)
                                .clip(RoundedCornerShape(50))
                                .testTag("mode_lobby_how_to_play_button")
                                .clickable(role = Role.Button) { showHowToPlaySheet = true }
                        ) {
                            Row(
                                modifier = Modifier.padding(horizontal = 18.dp),
                                verticalAlignment = Alignment.CenterVertically,
                                horizontalArrangement = Arrangement.spacedBy(7.dp)
                            ) {
                                Icon(
                                    imageVector = Icons.AutoMirrored.Rounded.HelpOutline,
                                    contentDescription = null,
                                    tint = themeColors.primaryText,
                                    modifier = Modifier.size(18.dp)
                                )
                                AutoFitPillLabel(
                                    text = "How to play",
                                    color = themeColors.primaryText,
                                    maxFontSize = 14.sp,
                                    minFontSize = 12.sp
                                )
                            }
                        }

                        if (currentItem.mode.supportsContentCustomization()) {
                            Surface(
                                shape = RoundedCornerShape(50),
                                color = themeColors.pillMutedBg,
                                modifier = Modifier
                                    .minimumInteractiveComponentSize()
                                    .heightIn(min = 48.dp)
                                    .clip(RoundedCornerShape(50))
                                    .testTag("mode_lobby_decks_button")
                                    .clickable(role = Role.Button) { onOpenDecks(currentItem.mode) }
                            ) {
                                Row(
                                    modifier = Modifier.padding(horizontal = 18.dp),
                                    verticalAlignment = Alignment.CenterVertically,
                                    horizontalArrangement = Arrangement.spacedBy(7.dp)
                                ) {
                                    StickerIcon(
                                        kind = StickerIconKind.DECK_CARDS,
                                        size = 18.dp,
                                        stickerHalo = false
                                    )
                                    AutoFitPillLabel(
                                        text = currentItem.mode.contentButtonLabel(),
                                        color = themeColors.primaryText,
                                        maxFontSize = 14.sp,
                                        minFontSize = 12.sp
                                    )
                                }
                            }
                        }
                    }

                    PicoboomSolidPillButton(
                        text = primaryPlayText,
                        onClick = { onSelectMode(currentItem.mode, activeVariant.id) },
                        containerColor = themeColors.highContrastCtaBg,
                        contentColor = themeColors.highContrastCtaFg,
                        height = 58.dp,
                        fontSize = 18.sp,
                        hapticsEnabled = hapticsEnabled,
                        modifier = Modifier.fillMaxWidth(),
                        testTag = "mode_lobby_play_button"
                    )
                }
            }

        // Bare crisp white top bar actions pinned on top (Back left, Players + Mute + Settings right)
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .align(Alignment.TopCenter)
                .statusBarsPadding()
                .padding(horizontal = 14.dp, vertical = 12.dp),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically
        ) {
            PicoboomBareIconAction(
                onClick = onBackToCatalog,
                hapticsEnabled = hapticsEnabled,
                testTag = "mode_lobby_back_button"
            ) {
                Icon(
                    imageVector = Icons.AutoMirrored.Rounded.ArrowBack,
                    contentDescription = "Back",
                    tint = PureWhite,
                    modifier = Modifier.size(28.dp)
                )
            }

            Row(
                horizontalArrangement = Arrangement.spacedBy(4.dp),
                verticalAlignment = Alignment.CenterVertically
            ) {
                HeaderMuteButton(
                    containerColor = PureBlack.copy(alpha = 0.28f),
                    sizeDp = 38
                )

                PicoboomBareIconAction(
                    onClick = onOpenPlayers,
                    hapticsEnabled = hapticsEnabled,
                    testTag = "mode_lobby_players_badge",
                    accessibilityLabel = if (playerCount > 0) "Players, $playerCount selected" else "Players"
                ) {
                    Box(contentAlignment = Alignment.Center) {
                        Icon(
                            imageVector = Icons.Rounded.PersonAdd,
                            contentDescription = null,
                            tint = PureWhite,
                            modifier = Modifier.size(25.dp)
                        )
                        if (playerCount > 0) {
                            Box(
                                modifier = Modifier
                                    .align(Alignment.TopEnd)
                                    .offset(x = 5.dp, y = (-3).dp)
                                    .clip(CircleShape)
                                    .background(PicoElectricGreen)
                                    .padding(horizontal = 5.dp, vertical = 1.dp)
                                    .clearAndSetSemantics {}
                            ) {
                                Text(
                                    text = "$playerCount",
                                    fontFamily = UiSansFontFamily,
                                    fontWeight = FontWeight.ExtraBold,
                                    fontSize = 11.sp,
                                    color = RichInk
                                )
                            }
                        }
                    }
                }

                PicoboomBareIconAction(
                    onClick = {
                        if (currentItem.mode.supportsLoserConsequences() || currentItem.mode.supportsContentCustomization()) {
                            showModeSettingsSheet = true
                        } else {
                            onOpenSettings()
                        }
                    },
                    hapticsEnabled = hapticsEnabled,
                    testTag = "mode_lobby_settings_button"
                ) {
                    Icon(
                        imageVector = Icons.Rounded.Settings,
                        contentDescription = "Settings",
                        tint = PureWhite,
                        modifier = Modifier.size(26.dp)
                    )
                }
            }
        }
    }
    }

    if (showHowToPlaySheet) {
        InGameTutorialDialog(
            mode = currentItem.mode,
            hapticsEnabled = hapticsEnabled,
            onDismiss = { showHowToPlaySheet = false }
        )
    }

    if (showModeSettingsSheet) {
        InGameLoserSettingsSheet(
            mode = currentItem.mode,
            hapticsEnabled = hapticsEnabled,
            extraActionLabel = "App Settings",
            extraActionIcon = StickerIconKind.SETTINGS_GEAR,
            onExtraAction = onOpenSettings,
            onDismiss = { showModeSettingsSheet = false }
        )
    }
}

@Composable
private fun PicoboomBareIconAction(
    onClick: () -> Unit,
    hapticsEnabled: Boolean,
    testTag: String,
    accessibilityLabel: String? = null,
    content: @Composable () -> Unit
) {
    val haptic = LocalHapticFeedback.current
    Box(
        modifier = Modifier
            .minimumInteractiveComponentSize()
            .size(48.dp)
            .clip(CircleShape)
            .testTag(testTag)
            .then(
                if (accessibilityLabel != null) {
                    Modifier.semantics(mergeDescendants = true) {
                        contentDescription = accessibilityLabel
                    }
                } else Modifier
            )
            .clickable(
                role = Role.Button,
                onClick = {
                    if (hapticsEnabled) haptic.performHapticFeedback(HapticFeedbackType.TextHandleMove)
                    onClick()
                }
            ),
        contentAlignment = Alignment.Center
    ) {
        content()
    }
}
