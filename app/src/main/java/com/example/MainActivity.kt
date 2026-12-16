package com.example

import android.graphics.Color
import android.os.Bundle
import android.widget.Toast
import androidx.activity.ComponentActivity
import androidx.activity.SystemBarStyle
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.compose.animation.AnimatedContentTransitionScope
import androidx.compose.animation.core.tween
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.runtime.Composable
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.ui.platform.LocalContext
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.lifecycle.viewmodel.compose.viewModel
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.runtime.DisposableEffect
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.input.pointer.PointerEventPass
import androidx.compose.ui.input.pointer.pointerInput
import androidx.lifecycle.Lifecycle
import androidx.lifecycle.LifecycleEventObserver
import androidx.lifecycle.compose.LocalLifecycleOwner
import androidx.navigation.NavType
import androidx.navigation.compose.NavHost
import androidx.navigation.compose.composable
import androidx.navigation.compose.currentBackStackEntryAsState
import androidx.navigation.compose.rememberNavController
import androidx.navigation.navArgument
import com.example.audio.AudioControlsState
import com.example.audio.AudioMood
import com.example.audio.LocalAudioControls
import com.example.audio.LocalPartyAudio
import com.example.audio.PartyAudioEffect
import com.example.audio.PartyAudioEngine
import com.example.audio.defaultAudioMood
import com.example.data.LocalReducedMotion
import com.example.data.PartyPackMode
import com.example.data.rememberSystemReducedMotion
import com.example.ui.components.ActiveGameThemeState
import com.example.ui.components.LocalActiveGameTheme
import com.example.ui.components.LocalLoserConsequences
import com.example.ui.components.LocalOpenModeContent
import com.example.ui.components.LoserConsequencesControl
import com.example.ui.navigation.Routes
import com.example.ui.screens.DeckDetailScreen
import com.example.ui.screens.DeckManagerScreen
import com.example.ui.screens.DeepTalksPlayScreen
import com.example.ui.screens.DeepTalksSetupScreen
import com.example.ui.screens.DecryptoPlayScreen
import com.example.ui.screens.DecryptoSetupScreen
import com.example.ui.screens.HowToPlayScreen
import com.example.ui.screens.JustOneDeckDetailScreen
import com.example.ui.screens.JustOnePlayScreen
import com.example.ui.screens.JustOneSetupScreen
import com.example.ui.screens.ModeSelectScreen
import com.example.ui.screens.MonikersDeckDetailScreen
import com.example.ui.screens.MonikersPlayScreen
import com.example.ui.screens.MonikersSetupScreen
import com.example.ui.screens.MysteryHeistPlayScreen
import com.example.ui.screens.MysteryHeistSetupScreen
import com.example.multiplayer.PlayRoutingTier
import com.example.multiplayer.RoomConnectionStatus
import com.example.multiplayer.playTier
import com.example.ui.screens.CharadesPlayScreen
import com.example.ui.screens.CharadesSetupScreen
import com.example.ui.screens.ColorHuntPlayScreen
import com.example.ui.screens.ColorHuntSetupScreen
import com.example.ui.screens.HoleInWallPlayScreen
import com.example.ui.screens.HoleInWallSetupScreen
import com.example.ui.screens.HugotPlayScreen
import com.example.ui.screens.HugotSetupScreen
import com.example.ui.screens.InsiderPlayScreen
import com.example.ui.screens.InsiderSetupScreen
import com.example.ui.screens.MostLikelyPlayScreen
import com.example.ui.screens.MostLikelySetupScreen
import com.example.ui.screens.MultiplayerLobbyScreen
import com.example.ui.screens.MultiplayerPlayScreen
import com.example.ui.screens.ParanoiaPlayScreen
import com.example.ui.screens.ParanoiaSetupScreen
import com.example.ui.screens.PartyPackDetailScreen
import com.example.ui.screens.PlayStyleSelectorScreen
import com.example.ui.screens.PlayerGroupsManagerScreen
import com.example.ui.screens.SecretCouncilPlayScreen
import com.example.ui.screens.SecretCouncilSetupScreen
import com.example.ui.screens.SettingsScreen
import com.example.ui.screens.SoCloverPlayScreen
import com.example.ui.screens.SoCloverSetupScreen
import com.example.ui.screens.SpectrumManagerScreen
import com.example.ui.screens.SplashScreen
import com.example.ui.screens.TelestrationsPlayScreen
import com.example.ui.screens.TelestrationsSetupScreen
import com.example.ui.screens.TikTikBananaPlayScreen
import com.example.ui.screens.TikTikBananaSetupScreen
import com.example.ui.screens.TodDeckSetupScreen
import com.example.ui.screens.TodGroupSetupScreen
import com.example.ui.screens.TruthOrDarePlayScreen
import com.example.ui.screens.WavelengthPlayScreen
import com.example.ui.theme.TruthOrDareTheme
import com.example.viewmodel.CameraGameViewModel
import com.example.viewmodel.DeepTalksPlayMode
import com.example.viewmodel.ExtendedGameViewModel
import com.example.viewmodel.InsiderVariation
import com.example.viewmodel.JustOneInputMode
import com.example.viewmodel.MainGameMode
import com.example.viewmodel.MoreGameViewModel
import com.example.viewmodel.MultiplayerCoordinatorViewModel
import com.example.viewmodel.PartyViewModel

class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge(
            statusBarStyle = SystemBarStyle.auto(Color.TRANSPARENT, Color.TRANSPARENT),
            navigationBarStyle = SystemBarStyle.auto(Color.TRANSPARENT, Color.TRANSPARENT)
        )
        setContent {
            TruthOrDareTheme {
                DeepGameApp()
            }
        }
    }
}

@Composable
fun DeepGameApp(
    viewModel: PartyViewModel = viewModel(),
    extViewModel: ExtendedGameViewModel = viewModel(),
    moreViewModel: MoreGameViewModel = viewModel(),
    cameraViewModel: CameraGameViewModel = viewModel(),
    mpViewModel: MultiplayerCoordinatorViewModel = viewModel()
) {
    val navController = rememberNavController()
    val context = LocalContext.current

    val playerGroups by viewModel.playerGroups.collectAsStateWithLifecycle()
    val decksFull by viewModel.decksFull.collectAsStateWithLifecycle()
    val justOneDecksFull by viewModel.justOneDecksFull.collectAsStateWithLifecycle()
    val monikersDecksFull by viewModel.monikersDecksFull.collectAsStateWithLifecycle()
    val partyPackDecksFull by extViewModel.partyPackDecksFull.collectAsStateWithLifecycle()
    val selectedPackIdsByMode by extViewModel.selectedDeckIdByMode.collectAsStateWithLifecycle()
    val spectrumPairs by viewModel.spectrumPairs.collectAsStateWithLifecycle()
    val settings by viewModel.settings.collectAsStateWithLifecycle()
    val selectedMode by viewModel.selectedMode.collectAsStateWithLifecycle()
    val selectedModeVariantId by viewModel.selectedModeVariantId.collectAsStateWithLifecycle()
    val selectedGroupId by viewModel.selectedGroupId.collectAsStateWithLifecycle()
    val selectedStartingPlayerId by viewModel.selectedStartingPlayerId.collectAsStateWithLifecycle()
    val selectedDeckIds by viewModel.selectedDeckIds.collectAsStateWithLifecycle()
    val selectedJustOneDeckIds by viewModel.selectedJustOneDeckIds.collectAsStateWithLifecycle()
    val selectedMonikersDeckIds by viewModel.selectedMonikersDeckIds.collectAsStateWithLifecycle()
    val excludedMonikersCategoryIds by viewModel.excludedMonikersCategoryIds.collectAsStateWithLifecycle()
    val monikersPlayStyle by viewModel.monikersPlayStyle.collectAsStateWithLifecycle()
    val monikersTeamAssignments by viewModel.monikersTeamAssignments.collectAsStateWithLifecycle()
    val monikersTimerSeconds by viewModel.monikersTimerSeconds.collectAsStateWithLifecycle()
    val monikersTargetDeckSize by viewModel.monikersTargetDeckSize.collectAsStateWithLifecycle()
    val monikersCuratedPreview by viewModel.monikersCuratedPreview.collectAsStateWithLifecycle()
    val justOneInputMode by viewModel.justOneInputMode.collectAsStateWithLifecycle()
    val excludedCategoryIds by viewModel.excludedCategoryIds.collectAsStateWithLifecycle()
    val todSession by viewModel.todSession.collectAsStateWithLifecycle()
    val waveSession by viewModel.waveSession.collectAsStateWithLifecycle()
    val justOneSession by viewModel.justOneSession.collectAsStateWithLifecycle()
    val monikersSession by viewModel.monikersSession.collectAsStateWithLifecycle()
    val telestrationsSession by extViewModel.telestrationsSession.collectAsStateWithLifecycle()
    val decryptoSession by extViewModel.decryptoSession.collectAsStateWithLifecycle()
    val councilSession by extViewModel.councilSession.collectAsStateWithLifecycle()
    val heistSession by extViewModel.heistSession.collectAsStateWithLifecycle()
    val cloverSession by extViewModel.cloverSession.collectAsStateWithLifecycle()
    val deepTalksSession by extViewModel.deepTalksSession.collectAsStateWithLifecycle()
    val selectedDeepTalksPackIds by extViewModel.selectedDeepTalksPackIds.collectAsStateWithLifecycle()
    val morePackIdsByMode by moreViewModel.selectedDeckIdByMode.collectAsStateWithLifecycle()
    val hugotSession by moreViewModel.hugotSession.collectAsStateWithLifecycle()
    val paranoiaSession by moreViewModel.paranoiaSession.collectAsStateWithLifecycle()
    val charadesSession by moreViewModel.charadesSession.collectAsStateWithLifecycle()
    val mostLikelySession by moreViewModel.mostLikelySession.collectAsStateWithLifecycle()
    val insiderSession by moreViewModel.insiderSession.collectAsStateWithLifecycle()
    val colorHuntSession by cameraViewModel.colorHuntSession.collectAsStateWithLifecycle()
    val holeInWallSession by cameraViewModel.holeInWallSession.collectAsStateWithLifecycle()
    val tikTikBananaSession by cameraViewModel.tikTikBananaSession.collectAsStateWithLifecycle()
    val statusMessage by viewModel.statusMessage.collectAsStateWithLifecycle()
    val extStatusMessage by extViewModel.statusMessage.collectAsStateWithLifecycle()
    val mpSnapshot by mpViewModel.snapshot.collectAsStateWithLifecycle()
    val mpAuthUser by mpViewModel.authUser.collectAsStateWithLifecycle()
    val mpBanner by mpViewModel.statusBanner.collectAsStateWithLifecycle()

    val reducedMotion = rememberSystemReducedMotion(settings.reducedMotionEnabled)
    val lifecycleOwner = LocalLifecycleOwner.current
    val audioEngine = remember {
        PartyAudioEngine().also { PartyAudioEngine.sharedInstance = it }
    }

    LaunchedEffect(settings.soundEnabled, settings.musicEnabled) {
        audioEngine.configure(
            soundEnabled = settings.soundEnabled,
            musicEnabled = settings.musicEnabled
        )
    }

    DisposableEffect(lifecycleOwner, audioEngine) {
        val observer = LifecycleEventObserver { _, event ->
            when (event) {
                Lifecycle.Event.ON_PAUSE -> audioEngine.setLifecyclePaused(true)
                Lifecycle.Event.ON_RESUME -> audioEngine.setLifecyclePaused(false)
                else -> Unit
            }
        }
        lifecycleOwner.lifecycle.addObserver(observer)
        onDispose {
            lifecycleOwner.lifecycle.removeObserver(observer)
            audioEngine.release()
            if (PartyAudioEngine.sharedInstance === audioEngine) {
                PartyAudioEngine.sharedInstance = null
            }
        }
    }

    val backStackEntry by navController.currentBackStackEntryAsState()
    val currentRoute = backStackEntry?.destination?.route
    val currentRouteMode: MainGameMode? = when (currentRoute) {
        Routes.TOD_GROUP_SETUP, Routes.TOD_DECK_SETUP, Routes.PLAY_TRUTH_OR_DARE -> MainGameMode.TRUTH_OR_DARE
        Routes.WAVE_GROUP_SETUP, Routes.PLAY_WAVELENGTH, Routes.SPECTRUM_MANAGER -> MainGameMode.WAVELENGTH
        Routes.JUST_ONE_SETUP, Routes.PLAY_JUST_ONE -> MainGameMode.JUST_ONE
        Routes.MONIKERS_SETUP, Routes.PLAY_MONIKERS -> MainGameMode.MONIKERS
        Routes.TELESTRATIONS_SETUP, Routes.PLAY_TELESTRATIONS -> MainGameMode.TELESTRATIONS
        Routes.DECRYPTO_SETUP, Routes.PLAY_DECRYPTO -> MainGameMode.DECRYPTO
        Routes.SECRET_COUNCIL_SETUP, Routes.PLAY_SECRET_COUNCIL -> MainGameMode.SECRET_COUNCIL
        Routes.MYSTERY_HEIST_SETUP, Routes.PLAY_MYSTERY_HEIST -> MainGameMode.MYSTERY_HEIST
        Routes.SO_CLOVER_SETUP, Routes.PLAY_SO_CLOVER -> MainGameMode.SO_CLOVER
        Routes.DEEP_TALKS_SETUP, Routes.PLAY_DEEP_TALKS -> MainGameMode.DEEP_TALKS
        Routes.HUGOT_SETUP, Routes.PLAY_HUGOT -> MainGameMode.HUGOT
        Routes.PARANOIA_SETUP, Routes.PLAY_PARANOIA -> MainGameMode.PARANOIA
        Routes.CHARADES_SETUP, Routes.PLAY_CHARADES -> MainGameMode.CHARADES
        Routes.MOST_LIKELY_SETUP, Routes.PLAY_MOST_LIKELY -> MainGameMode.MOST_LIKELY_TO
        Routes.INSIDER_SETUP, Routes.PLAY_INSIDER -> MainGameMode.INSIDER
        Routes.COLOR_HUNT_SETUP, Routes.PLAY_COLOR_HUNT -> MainGameMode.COLOR_HUNT
        Routes.HOLE_IN_WALL_SETUP, Routes.PLAY_HOLE_IN_WALL -> MainGameMode.HOLE_IN_THE_WALL
        Routes.TIK_TIK_BANANA_SETUP, Routes.PLAY_TIK_TIK_BANANA -> MainGameMode.TIK_TIK_BANANA
        Routes.HOW_TO_PLAY, Routes.PLAY_STYLE_SELECT, Routes.MULTIPLAYER_LOBBY, Routes.PLAY_MULTIPLAYER -> selectedMode
        Routes.DECK_MANAGER_ROUTE -> {
            val modeArg = backStackEntry?.arguments?.getString("modeName").orEmpty()
            MainGameMode.entries.firstOrNull { it.name == modeArg } ?: selectedMode
        }
        else -> null
    }
    val routeDefaultMood = currentRouteMode?.defaultAudioMood() ?: AudioMood.HOME_PARTY

    LaunchedEffect(statusMessage) {
        statusMessage?.let { msg ->
            Toast.makeText(context, msg, Toast.LENGTH_SHORT).show()
            viewModel.clearStatusMessage()
        }
    }
    LaunchedEffect(extStatusMessage) {
        extStatusMessage?.let { msg ->
            Toast.makeText(context, msg, Toast.LENGTH_SHORT).show()
            extViewModel.clearStatusMessage()
        }
    }
    LaunchedEffect(mpBanner) {
        mpBanner?.let { msg ->
            Toast.makeText(context, msg, Toast.LENGTH_SHORT).show()
            mpViewModel.clearStatusBanner()
        }
    }
    LaunchedEffect(mpSnapshot.status) {
        if (mpSnapshot.status == RoomConnectionStatus.PLAYING &&
            navController.currentDestination?.route == Routes.MULTIPLAYER_LOBBY
        ) {
            navController.navigate(Routes.PLAY_MULTIPLAYER) {
                launchSingleTop = true
            }
        }
    }

    val openModeContent: (MainGameMode) -> Unit = { mode ->
        if (mode == MainGameMode.WAVELENGTH) {
            navController.navigate(Routes.SPECTRUM_MANAGER)
        } else {
            navController.navigate(Routes.deckManager(mode.name))
        }
    }

    var preMuteSound by rememberSaveable { mutableStateOf(true) }
    var preMuteMusic by rememberSaveable { mutableStateOf(true) }

    TruthOrDareTheme(darkTheme = settings.darkModeEnabled) {
        CompositionLocalProvider(
            LocalReducedMotion provides reducedMotion,
            LocalOpenModeContent provides openModeContent,
            LocalPartyAudio provides audioEngine,
            LocalAudioControls provides AudioControlsState(
                soundEnabled = settings.soundEnabled,
                musicEnabled = settings.musicEnabled,
                hapticsEnabled = settings.hapticsEnabled,
                onToggleSound = { viewModel.setSoundEnabled(!settings.soundEnabled) },
                onToggleMusic = { viewModel.setMusicEnabled(!settings.musicEnabled) },
                onToggleAllMuted = {
                    val currentlyAnyEnabled = settings.soundEnabled || settings.musicEnabled
                    if (currentlyAnyEnabled) {
                        preMuteSound = settings.soundEnabled
                        preMuteMusic = settings.musicEnabled
                        audioEngine.configure(soundEnabled = false, musicEnabled = false)
                        viewModel.setSoundEnabled(false)
                        viewModel.setMusicEnabled(false)
                    } else {
                        val restoreSound = preMuteSound || !preMuteMusic
                        val restoreMusic = preMuteMusic
                        audioEngine.configure(soundEnabled = restoreSound, musicEnabled = restoreMusic)
                        viewModel.setSoundEnabled(restoreSound)
                        viewModel.setMusicEnabled(restoreMusic)
                    }
                }
            ),
            LocalActiveGameTheme provides ActiveGameThemeState(
                mode = currentRouteMode,
                variantId = selectedModeVariantId?.ifBlank { null }
            ),
            LocalLoserConsequences provides LoserConsequencesControl(
                enabled = settings.loserConsequencesEnabled,
                onToggle = { viewModel.setLoserConsequencesEnabled(it) }
            )
        ) {
            LaunchedEffect(currentRoute, routeDefaultMood) {
                audioEngine.updateScene(routeDefaultMood, 0f)
            }
            Box(
                modifier = Modifier
                    .fillMaxSize()
                    .pointerInput(audioEngine) {
                        awaitPointerEventScope {
                            while (true) {
                                awaitPointerEvent(pass = PointerEventPass.Initial)
                                audioEngine.unlockFromUserInteraction()
                            }
                        }
                    }
            ) {
            NavHost(
            navController = navController,
            startDestination = Routes.SPLASH,
            enterTransition = {
                slideIntoContainer(
                    towards = AnimatedContentTransitionScope.SlideDirection.Start,
                    animationSpec = tween(260)
                ) + fadeIn(tween(220))
            },
            exitTransition = {
                slideOutOfContainer(
                    towards = AnimatedContentTransitionScope.SlideDirection.Start,
                    animationSpec = tween(260)
                ) + fadeOut(tween(180))
            },
            popEnterTransition = {
                slideIntoContainer(
                    towards = AnimatedContentTransitionScope.SlideDirection.End,
                    animationSpec = tween(260)
                ) + fadeIn(tween(220))
            },
            popExitTransition = {
                slideOutOfContainer(
                    towards = AnimatedContentTransitionScope.SlideDirection.End,
                    animationSpec = tween(260)
                ) + fadeOut(tween(180))
            }
        ) {
            // Screen 0 — Brief Launch Splash ("Deep Game") -> directly to Unified Rainbow Home Hub
            composable(Routes.SPLASH) {
                SplashScreen(
                    hapticsEnabled = settings.hapticsEnabled,
                    onPlayClick = {
                        navController.navigate(Routes.MODE_SELECT) {
                            popUpTo(Routes.SPLASH) { inclusive = true }
                            launchSingleTop = true
                        }
                    }
                )
            }

            // Screen 1 — Unified Rainbow Home Hub + Coverflow Mode Lobby (All 17 Modes & Variants)
            composable(Routes.MODE_SELECT) {
                val activePlayerCount = playerGroups
                    .firstOrNull { it.group.id == selectedGroupId }
                    ?.players?.size
                    ?: playerGroups.firstOrNull()?.players?.size
                    ?: 2
                ModeSelectScreen(
                    hapticsEnabled = settings.hapticsEnabled,
                    onBack = { navController.popBackStack() },
                    onOpenSettings = { navController.navigate(Routes.SETTINGS) },
                    playerCount = activePlayerCount,
                    onOpenPlayers = { navController.navigate(Routes.PLAYER_GROUPS_MANAGER) },
                    onOpenDecks = { mode -> openModeContent(mode) },
                    onJoinRoomClick = { navController.navigate(Routes.JOIN_ROOM_SELECT) },
                    onSelectMode = { mode, variantId ->
                        viewModel.selectMode(mode, variantId)
                        mpViewModel.setActiveVariant(variantId)
                        when (variantId) {
                            "wave_team_dial" -> viewModel.setWavelengthCoopMode(false)
                            "wave_quick_coop" -> viewModel.setWavelengthCoopMode(true)
                            "just_one_phone_clues" -> viewModel.setJustOneInputMode(JustOneInputMode.PHONE_CLUES)
                            "just_one_paper_table" -> viewModel.setJustOneInputMode(JustOneInputMode.PAPER_OR_DEVICE)
                            "monikers_full_deck" -> viewModel.setMonikersTargetDeckSize(24)
                            "monikers_quick_party" -> viewModel.setMonikersTargetDeckSize(20)
                            "deep_all_levels", "deep_level_1_3" -> extViewModel.selectAllDeepTalksPacks()
                            "deep_taglish" -> extViewModel.selectOnlyDeepTalksPack("starter_pack_deep_talks_3")
                            "hugot_taglish_deck" -> moreViewModel.selectPackForMode(PartyPackMode.HUGOT, "starter_pack_hugot_1")
                            "hugot_english_deck" -> moreViewModel.selectPackForMode(PartyPackMode.HUGOT, "starter_pack_hugot_2")
                            "paranoia_50_50" -> moreViewModel.setParanoiaRevealProbability(0.5f)
                            "paranoia_high_stakes" -> moreViewModel.setParanoiaRevealProbability(0.75f)
                        }
                        when (variantId) {
                            "tod_custom_deck", "codenames_custom_bank" -> {
                                openModeContent(mode)
                            }
                            "telestrations_multi_phone",
                            "decrypto_multi_phone",
                            "clover_multi_phone",
                            "hugot_multi_phone",
                            "comedy_custom_twist",
                            "comedy_quick_prompts",
                            "most_likely_multi_phone",
                            "codenames_multi_phone" -> {
                                viewModel.ensureDefaultSelections()
                                navController.navigate(Routes.PLAY_STYLE_SELECT)
                            }
                            else -> {
                                // Skip auto-tutorial — jump directly into game/team setup!
                                viewModel.ensureDefaultSelections()
                                val explicitSinglePhone = variantId in setOf(
                                    "just_one_paper_table",
                                    "telestrations_draw_guess",
                                    "decrypto_two_team_code",
                                    "clover_coop",
                                    "hugot_taglish_deck",
                                    "hugot_english_deck",
                                    "most_likely_shield",
                                    "insider_classic",
                                    "insider_black"
                                )
                                val goSingleSetup = {
                                    when (mode) {
                                        MainGameMode.TRUTH_OR_DARE -> navController.navigate(Routes.TOD_GROUP_SETUP)
                                        MainGameMode.WAVELENGTH -> navController.navigate(Routes.WAVE_GROUP_SETUP)
                                        MainGameMode.JUST_ONE -> navController.navigate(Routes.JUST_ONE_SETUP)
                                        MainGameMode.MONIKERS -> navController.navigate(Routes.MONIKERS_SETUP)
                                        MainGameMode.TELESTRATIONS -> navController.navigate(Routes.TELESTRATIONS_SETUP)
                                        MainGameMode.DECRYPTO -> navController.navigate(Routes.DECRYPTO_SETUP)
                                        MainGameMode.SECRET_COUNCIL -> navController.navigate(Routes.SECRET_COUNCIL_SETUP)
                                        MainGameMode.MYSTERY_HEIST -> navController.navigate(Routes.MYSTERY_HEIST_SETUP)
                                        MainGameMode.SO_CLOVER -> navController.navigate(Routes.SO_CLOVER_SETUP)
                                        MainGameMode.DEEP_TALKS -> navController.navigate(Routes.DEEP_TALKS_SETUP)
                                        MainGameMode.HUGOT -> navController.navigate(Routes.HUGOT_SETUP)
                                        MainGameMode.PARANOIA -> navController.navigate(Routes.PARANOIA_SETUP)
                                        MainGameMode.CHARADES -> navController.navigate(Routes.CHARADES_SETUP)
                                        MainGameMode.MOST_LIKELY_TO -> navController.navigate(Routes.MOST_LIKELY_SETUP)
                                        MainGameMode.INSIDER -> navController.navigate(Routes.INSIDER_SETUP)
                                        MainGameMode.COLOR_HUNT -> navController.navigate(Routes.COLOR_HUNT_SETUP)
                                        MainGameMode.HOLE_IN_THE_WALL -> navController.navigate(Routes.HOLE_IN_WALL_SETUP)
                                        MainGameMode.TIK_TIK_BANANA -> navController.navigate(Routes.TIK_TIK_BANANA_SETUP)
                                        MainGameMode.COMEDY_GOD,
                                        MainGameMode.CODENAMES -> navController.navigate(Routes.PLAY_STYLE_SELECT)
                                    }
                                }
                                if (explicitSinglePhone) {
                                    goSingleSetup()
                                } else {
                                    when (mode.playTier()) {
                                        PlayRoutingTier.CIRCLE_SINGLE_PHONE -> goSingleSetup()
                                        PlayRoutingTier.MULTI_ONLY,
                                        PlayRoutingTier.HYBRID -> navController.navigate(Routes.PLAY_STYLE_SELECT)
                                    }
                                }
                            }
                        }
                    }
                )
            }

            // Screen 2 — Mode-Specific Swipeable Interactive Tutorial Deck (Clean 3-Tier Play Routing)
            composable(Routes.HOW_TO_PLAY) {
                HowToPlayScreen(
                    mode = selectedMode,
                    hapticsEnabled = settings.hapticsEnabled,
                    onBack = { navController.popBackStack() },
                    onNext = {
                        viewModel.ensureDefaultSelections()
                        val explicitSinglePhone = selectedModeVariantId in setOf(
                            "just_one_paper_table",
                            "telestrations_draw_guess",
                            "decrypto_two_team_code",
                            "clover_coop",
                            "hugot_taglish_deck",
                            "hugot_english_deck",
                            "most_likely_shield",
                            "insider_classic",
                            "insider_black"
                        )
                        val navigateToSingleSetup = {
                            when (selectedMode) {
                                MainGameMode.TRUTH_OR_DARE -> navController.navigate(Routes.TOD_GROUP_SETUP)
                                MainGameMode.WAVELENGTH -> navController.navigate(Routes.WAVE_GROUP_SETUP)
                                MainGameMode.JUST_ONE -> navController.navigate(Routes.JUST_ONE_SETUP)
                                MainGameMode.MONIKERS -> navController.navigate(Routes.MONIKERS_SETUP)
                                MainGameMode.TELESTRATIONS -> navController.navigate(Routes.TELESTRATIONS_SETUP)
                                MainGameMode.DECRYPTO -> navController.navigate(Routes.DECRYPTO_SETUP)
                                MainGameMode.SECRET_COUNCIL -> navController.navigate(Routes.SECRET_COUNCIL_SETUP)
                                MainGameMode.MYSTERY_HEIST -> navController.navigate(Routes.MYSTERY_HEIST_SETUP)
                                MainGameMode.SO_CLOVER -> navController.navigate(Routes.SO_CLOVER_SETUP)
                                MainGameMode.DEEP_TALKS -> navController.navigate(Routes.DEEP_TALKS_SETUP)
                                MainGameMode.HUGOT -> navController.navigate(Routes.HUGOT_SETUP)
                                MainGameMode.PARANOIA -> navController.navigate(Routes.PARANOIA_SETUP)
                                MainGameMode.CHARADES -> navController.navigate(Routes.CHARADES_SETUP)
                                MainGameMode.MOST_LIKELY_TO -> navController.navigate(Routes.MOST_LIKELY_SETUP)
                                MainGameMode.INSIDER -> navController.navigate(Routes.INSIDER_SETUP)
                                MainGameMode.COLOR_HUNT -> navController.navigate(Routes.COLOR_HUNT_SETUP)
                                MainGameMode.HOLE_IN_THE_WALL -> navController.navigate(Routes.HOLE_IN_WALL_SETUP)
                                MainGameMode.TIK_TIK_BANANA -> navController.navigate(Routes.TIK_TIK_BANANA_SETUP)
                                MainGameMode.COMEDY_GOD,
                                MainGameMode.CODENAMES -> navController.navigate(Routes.PLAY_STYLE_SELECT)
                            }
                        }
                        if (explicitSinglePhone) {
                            navigateToSingleSetup()
                        } else {
                            when (selectedMode.playTier()) {
                                PlayRoutingTier.CIRCLE_SINGLE_PHONE -> navigateToSingleSetup()
                                PlayRoutingTier.MULTI_ONLY,
                                PlayRoutingTier.HYBRID -> navController.navigate(Routes.PLAY_STYLE_SELECT)
                            }
                        }
                    }
                )
            }

            // Screen 2.5 — 3-Option Play Style Selector (1 Phone / Local Hotspot / Online Room)
            composable(Routes.PLAY_STYLE_SELECT) {
                val forceMultiForVariant = selectedModeVariantId in setOf(
                    "telestrations_multi_phone",
                    "decrypto_multi_phone",
                    "clover_multi_phone",
                    "hugot_multi_phone",
                    "most_likely_multi_phone",
                    "comedy_custom_twist",
                    "comedy_quick_prompts",
                    "codenames_multi_phone"
                )
                PlayStyleSelectorScreen(
                    mode = selectedMode,
                    authUser = mpAuthUser,
                    hapticsEnabled = settings.hapticsEnabled,
                    joinOnlyMode = false,
                    multiOnlyMode = selectedMode.playTier() == PlayRoutingTier.MULTI_ONLY || forceMultiForVariant,
                    onBack = { navController.popBackStack() },
                    onSelectSinglePhone = {
                        viewModel.ensureDefaultSelections()
                        when (selectedMode) {
                            MainGameMode.TRUTH_OR_DARE -> navController.navigate(Routes.TOD_GROUP_SETUP)
                            MainGameMode.WAVELENGTH -> navController.navigate(Routes.WAVE_GROUP_SETUP)
                            MainGameMode.JUST_ONE -> navController.navigate(Routes.JUST_ONE_SETUP)
                            MainGameMode.MONIKERS -> navController.navigate(Routes.MONIKERS_SETUP)
                            MainGameMode.TELESTRATIONS -> navController.navigate(Routes.TELESTRATIONS_SETUP)
                            MainGameMode.DECRYPTO -> navController.navigate(Routes.DECRYPTO_SETUP)
                            MainGameMode.SECRET_COUNCIL -> navController.navigate(Routes.SECRET_COUNCIL_SETUP)
                            MainGameMode.MYSTERY_HEIST -> navController.navigate(Routes.MYSTERY_HEIST_SETUP)
                            MainGameMode.SO_CLOVER -> navController.navigate(Routes.SO_CLOVER_SETUP)
                            MainGameMode.DEEP_TALKS -> navController.navigate(Routes.DEEP_TALKS_SETUP)
                            MainGameMode.HUGOT -> navController.navigate(Routes.HUGOT_SETUP)
                            MainGameMode.PARANOIA -> navController.navigate(Routes.PARANOIA_SETUP)
                            MainGameMode.CHARADES -> navController.navigate(Routes.CHARADES_SETUP)
                            MainGameMode.MOST_LIKELY_TO -> navController.navigate(Routes.MOST_LIKELY_SETUP)
                            MainGameMode.INSIDER -> navController.navigate(Routes.INSIDER_SETUP)
                            MainGameMode.COLOR_HUNT -> navController.navigate(Routes.COLOR_HUNT_SETUP)
                            MainGameMode.HOLE_IN_THE_WALL -> navController.navigate(Routes.HOLE_IN_WALL_SETUP)
                            MainGameMode.TIK_TIK_BANANA -> navController.navigate(Routes.TIK_TIK_BANANA_SETUP)
                            MainGameMode.COMEDY_GOD,
                            MainGameMode.CODENAMES -> Unit
                        }
                    },
                    onHostHotspot = { hostName ->
                        mpViewModel.startHotspotHostLobby(selectedMode, hostName)
                        navController.navigate(Routes.MULTIPLAYER_LOBBY)
                    },
                    onJoinHotspot = { pickedMode, guestName ->
                        viewModel.selectMode(pickedMode)
                        mpViewModel.startHotspotGuestJoin(pickedMode, guestName)
                        navController.navigate(Routes.MULTIPLAYER_LOBBY)
                    },
                    onHostOnline = { hostName ->
                        mpViewModel.createOnlineRoom(selectedMode, hostName)
                        navController.navigate(Routes.MULTIPLAYER_LOBBY)
                    },
                    onJoinOnline = { pickedMode, roomCode, guestName ->
                        viewModel.selectMode(pickedMode)
                        mpViewModel.prepareOnlineGuestJoin(pickedMode, guestName)
                        if (!roomCode.isNullOrBlank()) {
                            mpViewModel.joinOnlineRoom(roomCode, guestName)
                        }
                        navController.navigate(Routes.MULTIPLAYER_LOBBY)
                    },
                    onAuthBanner = { msg -> Toast.makeText(context, msg, Toast.LENGTH_SHORT).show() }
                )
            }

            // Direct Guest Join Hub from Home
            composable(Routes.JOIN_ROOM_SELECT) {
                PlayStyleSelectorScreen(
                    mode = selectedMode,
                    authUser = mpAuthUser,
                    hapticsEnabled = settings.hapticsEnabled,
                    joinOnlyMode = true,
                    onBack = { navController.popBackStack() },
                    onSelectSinglePhone = {},
                    onHostHotspot = {},
                    onJoinHotspot = { pickedMode, guestName ->
                        viewModel.selectMode(pickedMode)
                        mpViewModel.startHotspotGuestJoin(pickedMode, guestName)
                        navController.navigate(Routes.MULTIPLAYER_LOBBY)
                    },
                    onHostOnline = {},
                    onJoinOnline = { pickedMode, roomCode, guestName ->
                        viewModel.selectMode(pickedMode)
                        mpViewModel.prepareOnlineGuestJoin(pickedMode, guestName)
                        if (!roomCode.isNullOrBlank()) {
                            mpViewModel.joinOnlineRoom(roomCode, guestName)
                        }
                        navController.navigate(Routes.MULTIPLAYER_LOBBY)
                    },
                    onAuthBanner = { msg -> Toast.makeText(context, msg, Toast.LENGTH_SHORT).show() }
                )
            }

            // Unified Host/Join Lobby (Hotspot QR Handshake & Online 4-Letter Room)
            composable(Routes.MULTIPLAYER_LOBBY) {
                val packMode = when (mpSnapshot.mode) {
                    MainGameMode.TELESTRATIONS -> PartyPackMode.TELESTRATIONS
                    MainGameMode.DECRYPTO -> PartyPackMode.DECRYPTO
                    MainGameMode.SECRET_COUNCIL -> PartyPackMode.SECRET_COUNCIL
                    MainGameMode.MYSTERY_HEIST -> PartyPackMode.MYSTERY_HEIST
                    MainGameMode.SO_CLOVER -> PartyPackMode.SO_CLOVER
                    MainGameMode.DEEP_TALKS -> PartyPackMode.DEEP_TALKS
                    MainGameMode.HUGOT -> PartyPackMode.HUGOT
                    MainGameMode.COMEDY_GOD -> PartyPackMode.COMEDY_GOD
                    MainGameMode.MOST_LIKELY_TO -> PartyPackMode.MOST_LIKELY_TO
                    MainGameMode.CODENAMES -> PartyPackMode.CODENAMES
                    MainGameMode.INSIDER -> PartyPackMode.INSIDER
                    else -> null
                }
                val deckIds = when (mpSnapshot.mode) {
                    MainGameMode.JUST_ONE -> selectedJustOneDeckIds
                    MainGameMode.TRUTH_OR_DARE -> selectedDeckIds
                    else -> emptySet()
                }
                MultiplayerLobbyScreen(
                    snapshot = mpSnapshot,
                    authUser = mpAuthUser,
                    hapticsEnabled = settings.hapticsEnabled,
                    onUpdateDisplayName = { mpViewModel.updateDisplayName(it) },
                    onSelectGuestMode = if (!mpSnapshot.isHost && mpSnapshot.roomCode.isBlank()) {
                        { pickedMode ->
                            viewModel.selectMode(pickedMode)
                            mpViewModel.updateGuestPendingMode(pickedMode)
                        }
                    } else null,
                    onJoinOnlineRoom = { code, name -> mpViewModel.joinOnlineRoom(code, name) },
                    onAcceptHostOfferAsGuest = { offer, name -> mpViewModel.acceptHostOfferAsGuest(offer, name) },
                    onAcceptGuestAnswerOnHost = { answer -> mpViewModel.acceptGuestAnswerOnHost(answer) },
                    onRefreshHotspotInvite = { mpViewModel.generateFreshHotspotInvite() },
                    onRemovePlayer = { mpViewModel.removePlayerFromLobby(it) },
                    onStartGame = {
                        mpViewModel.startMultiPhoneGame(
                            selectedDeckIds = deckIds,
                            selectedPackId = packMode?.let { selectedPackIdsByMode[it] },
                            variantId = selectedModeVariantId
                        )
                    },
                    onLeaveOrEndRoom = {
                        mpViewModel.leaveOrEndRoom()
                        navController.popBackStack()
                    },
                    onNotify = { msg -> Toast.makeText(context, msg, Toast.LENGTH_SHORT).show() }
                )
            }

            // Unified Multi-Phone Gameplay Screen (Hotspot P2P & Online Firestore)
            composable(Routes.PLAY_MULTIPLAYER) {
                MultiplayerPlayScreen(
                    snapshot = mpSnapshot,
                    hapticsEnabled = settings.hapticsEnabled,
                    onAction = { actionType, payload -> mpViewModel.dispatchAction(actionType, payload) },
                    onExitRoom = {
                        mpViewModel.leaveOrEndRoom()
                        navController.popBackStack(Routes.MODE_SELECT, inclusive = false)
                    }
                )
            }

            // Truth or Dare Pre-Game Step 1: Saved Player Group + Tappable Starter
            composable(Routes.TOD_GROUP_SETUP) {
                TodGroupSetupScreen(
                    groups = playerGroups,
                    selectedGroupId = selectedGroupId,
                    selectedStartingPlayerId = selectedStartingPlayerId,
                    roleBadgeText = "GOES FIRST",
                    hapticsEnabled = settings.hapticsEnabled,
                    onBack = { navController.popBackStack() },
                    onSelectGroup = { viewModel.selectPlayerGroup(it) },
                    onSelectStartingPlayer = { viewModel.selectStartingPlayer(it) },
                    onCreateGroup = { name -> viewModel.createPlayerGroup(name) },
                    onAddPlayer = { gid, pName, uri -> viewModel.addPlayerWithUri(gid, pName, uri) },
                    onDeletePlayer = { pid -> viewModel.deletePlayer(pid) },
                    onConfirm = {
                        viewModel.ensureDefaultSelections()
                        navController.navigate(Routes.TOD_DECK_SETUP)
                    }
                )
            }

            // Truth or Dare Pre-Game Step 2: Select 1 or Combine Multiple Decks
            composable(Routes.TOD_DECK_SETUP) {
                TodDeckSetupScreen(
                    decks = decksFull,
                    selectedDeckIds = selectedDeckIds,
                    hapticsEnabled = settings.hapticsEnabled,
                    onBack = { navController.popBackStack() },
                    onOpenDeckManager = { openModeContent(MainGameMode.TRUTH_OR_DARE) },
                    onToggleDeck = { viewModel.toggleDeckSelection(it) },
                    onStartGame = {
                        viewModel.startTruthOrDareGame()
                        navController.navigate(Routes.PLAY_TRUTH_OR_DARE)
                    }
                )
            }

            // Wavelength Pre-Game Step: Saved Player Group + Tappable First Psychic
            composable(Routes.WAVE_GROUP_SETUP) {
                TodGroupSetupScreen(
                    groups = playerGroups,
                    selectedGroupId = selectedGroupId,
                    selectedStartingPlayerId = selectedStartingPlayerId,
                    roleBadgeText = "FIRST PSYCHIC",
                    confirmButtonText = "START GAME",
                    enableTeamAssigner = selectedModeVariantId == "wave_team_dial",
                    hapticsEnabled = settings.hapticsEnabled,
                    onBack = { navController.popBackStack() },
                    onSelectGroup = { viewModel.selectPlayerGroup(it) },
                    onSelectStartingPlayer = { viewModel.selectStartingPlayer(it) },
                    onCreateGroup = { name -> viewModel.createPlayerGroup(name) },
                    onAddPlayer = { gid, pName, uri -> viewModel.addPlayerWithUri(gid, pName, uri) },
                    onDeletePlayer = { pid -> viewModel.deletePlayer(pid) },
                    onConfirm = {
                        viewModel.startWavelengthGame()
                        navController.navigate(Routes.PLAY_WAVELENGTH)
                    }
                )
            }

            // Just One Pre-Game Step: Input Mode + Tappable First Guesser + 5-Word Decks
            composable(Routes.JUST_ONE_SETUP) {
                JustOneSetupScreen(
                    groups = playerGroups,
                    selectedGroupId = selectedGroupId,
                    selectedStartingPlayerId = selectedStartingPlayerId,
                    justOneDecks = justOneDecksFull,
                    selectedJustOneDeckIds = selectedJustOneDeckIds,
                    inputMode = justOneInputMode,
                    hapticsEnabled = settings.hapticsEnabled,
                    onBack = { navController.popBackStack() },
                    onSelectGroup = { viewModel.selectPlayerGroup(it) },
                    onSelectStartingPlayer = { viewModel.selectStartingPlayer(it) },
                    onAddPlayer = { gid, pName, uri -> viewModel.addPlayerWithUri(gid, pName, uri) },
                    onSetInputMode = { viewModel.setJustOneInputMode(it) },
                    onToggleJustOneDeck = { viewModel.toggleJustOneDeckSelection(it) },
                    onOpenDeckManager = { openModeContent(MainGameMode.JUST_ONE) },
                    onStartGame = {
                        viewModel.startJustOneGame()
                        navController.navigate(Routes.PLAY_JUST_ONE)
                    }
                )
            }

            // Monikers Pre-Game Step: Teams/Co-op + Timer + Curated Deck + Categories
            composable(Routes.MONIKERS_SETUP) {
                MonikersSetupScreen(
                    groups = playerGroups,
                    selectedGroupId = selectedGroupId,
                    selectedStartingPlayerId = selectedStartingPlayerId,
                    playStyle = monikersPlayStyle,
                    teamAssignments = monikersTeamAssignments,
                    timerSeconds = monikersTimerSeconds,
                    targetDeckSize = monikersTargetDeckSize,
                    monikersDecks = monikersDecksFull,
                    selectedMonikersDeckIds = selectedMonikersDeckIds,
                    curatedPreview = monikersCuratedPreview,
                    hapticsEnabled = settings.hapticsEnabled,
                    onBack = { navController.popBackStack() },
                    onSelectGroup = { viewModel.selectPlayerGroup(it) },
                    onSelectStartingPlayer = { viewModel.selectStartingPlayer(it) },
                    onAddPlayer = { gid, pName, uri -> viewModel.addPlayerWithUri(gid, pName, uri) },
                    onSetPlayStyle = { viewModel.setMonikersPlayStyle(it) },
                    onTogglePlayerTeam = { viewModel.togglePlayerMonikersTeam(it) },
                    onSetTimerSeconds = { viewModel.setMonikersTimerSeconds(it) },
                    onSetTargetDeckSize = { viewModel.setMonikersTargetDeckSize(it) },
                    onToggleMonikersDeck = { viewModel.toggleMonikersDeckSelection(it) },
                    onRefreshCurated = { viewModel.refreshMonikersCuratedPreview() },
                    onSwapCuratedCard = { viewModel.swapOutCuratedMonikersCard(it) },
                    onOpenDeckManager = { openModeContent(MainGameMode.MONIKERS) },
                    onStartGame = {
                        viewModel.startMonikersGame()
                        navController.navigate(Routes.PLAY_MONIKERS)
                    }
                )
            }

            // Gameplay: Truth or Dare (Group Turn + Fair Consequence Randomizer)
            composable(Routes.PLAY_TRUTH_OR_DARE) {
                TruthOrDarePlayScreen(
                    session = todSession,
                    allDecks = decksFull,
                    selectedDeckIds = selectedDeckIds,
                    excludedCategoryIds = excludedCategoryIds,
                    hapticsEnabled = settings.hapticsEnabled,
                    onPickTruth = { viewModel.pickTruth() },
                    onPickDare = { viewModel.pickDare() },
                    onToggleFollowUp = { viewModel.toggleFollowUp() },
                    onNextTurn = { viewModel.nextTurnAfterCardOrConsequence() },
                    onToggleDeckMidGame = { viewModel.toggleDeckSelectionMidGame(it) },
                    onToggleCategoryMidGame = { viewModel.toggleCategoryActive(it) },
                    onOpenDeckStudio = { openModeContent(MainGameMode.TRUTH_OR_DARE) },
                    onExitGame = {
                        navController.popBackStack(Routes.MODE_SELECT, inclusive = false)
                    }
                )
            }

            // Gameplay: Wavelength (Real 180° Semi-Circle Dial + 360° Spin Wheel)
            composable(Routes.PLAY_WAVELENGTH) {
                WavelengthPlayScreen(
                    session = waveSession,
                    hapticsEnabled = settings.hapticsEnabled,
                    onSelectPsychic = { viewModel.selectWavelengthPsychic(it) },
                    onTogglePsychicPeek = { viewModel.togglePsychicPeek() },
                    onSetTargetAngle = { viewModel.setWavelengthTargetAngle(it) },
                    onUpdateGuessAngle = { viewModel.updateGuessAngle(it) },
                    onRevealScore = { viewModel.revealWavelengthTarget() },
                    onNextRound = { viewModel.nextWavelengthRound() },
                    onOpenSpectrumManager = { navController.navigate(Routes.SPECTRUM_MANAGER) },
                    onExitGame = {
                        navController.popBackStack(Routes.MODE_SELECT, inclusive = false)
                    }
                )
            }

            // Gameplay: Just One (5-Word Card Draw, Phone Clues / Paper Mode, Review & Guess)
            composable(Routes.PLAY_JUST_ONE) {
                JustOnePlayScreen(
                    session = justOneSession,
                    hapticsEnabled = settings.hapticsEnabled,
                    onSelectGuesser = { viewModel.selectJustOneGuesserInRound(it) },
                    onPickNumber = { viewModel.pickJustOneWordNumber(it) },
                    onProceedFromWordReveal = { viewModel.proceedFromJustOneWordReveal() },
                    onSubmitPhoneClue = { viewModel.submitJustOnePhoneClue(it) },
                    onToggleCancelClue = { viewModel.toggleCancelJustOneClue(it) },
                    onFinishClueReview = { viewModel.finishJustOneClueReview() },
                    onToggleSecretPeek = { viewModel.toggleJustOneSecretWordPeek() },
                    onResolveGuess = { guess, correct -> viewModel.resolveJustOneGuess(guess, correct) },
                    onNextRound = { nextGuesserId -> viewModel.nextJustOneRound(nextGuesserId) },
                    onExitGame = {
                        navController.popBackStack(Routes.MODE_SELECT, inclusive = false)
                    }
                )
            }

            // Gameplay: Monikers (3 Escalating Rounds, Timer, Privacy Lock, Same Curated Deck)
            composable(Routes.PLAY_MONIKERS) {
                MonikersPlayScreen(
                    session = monikersSession,
                    allDecks = monikersDecksFull,
                    selectedDeckIds = selectedMonikersDeckIds,
                    excludedCategoryIds = excludedMonikersCategoryIds,
                    hapticsEnabled = settings.hapticsEnabled,
                    onStartTurn = { viewModel.startMonikersTurn() },
                    onGotIt = { viewModel.markMonikersGotIt() },
                    onPass = { viewModel.passMonikersCard() },
                    onUndo = { viewModel.undoLastMonikersAction() },
                    onToggleHint = { viewModel.toggleMonikersHintVisible() },
                    onProceedFromTimesUp = { viewModel.proceedFromTimesUpLock() },
                    onStartNextRound = { viewModel.startNextMonikersRound() },
                    onPlayAgain = {
                        viewModel.refreshMonikersCuratedPreview()
                        viewModel.startMonikersGame()
                    },
                    onSetTimerSeconds = { viewModel.setMonikersTimerSeconds(it) },
                    onToggleDeckMidGame = { viewModel.toggleMonikersDeckSelectionMidGame(it) },
                    onToggleCategoryMidGame = { viewModel.toggleMonikersCategoryActive(it) },
                    onApplyNewDeckMidGame = { viewModel.applyMonikersSettingsMidGame() },
                    onOpenDeckStudio = { openModeContent(MainGameMode.MONIKERS) },
                    onExitGame = {
                        viewModel.exitMonikersGame()
                        navController.popBackStack(Routes.MODE_SELECT, inclusive = false)
                    }
                )
            }

            // Mode 5: Telestrations Setup & Play
            composable(Routes.TELESTRATIONS_SETUP) {
                val activeGroup = playerGroups.find { it.group.id == selectedGroupId } ?: playerGroups.firstOrNull()
                TelestrationsSetupScreen(
                    groups = playerGroups,
                    selectedGroupId = selectedGroupId,
                    selectedStartingPlayerId = selectedStartingPlayerId,
                    packs = partyPackDecksFull.filter { it.deck.mode == PartyPackMode.TELESTRATIONS },
                    selectedPackId = selectedPackIdsByMode[PartyPackMode.TELESTRATIONS],
                    hapticsEnabled = settings.hapticsEnabled,
                    onBack = { navController.popBackStack() },
                    onSelectGroup = { viewModel.selectPlayerGroup(it) },
                    onSelectStartingPlayer = { viewModel.selectStartingPlayer(it) },
                    onAddPlayer = { gid, pName, uri -> viewModel.addPlayerWithUri(gid, pName, uri) },
                    onSelectPack = { extViewModel.selectPackForMode(PartyPackMode.TELESTRATIONS, it) },
                    onOpenDeckManager = { openModeContent(MainGameMode.TELESTRATIONS) },
                    onStartGame = { singleChain ->
                        val g = activeGroup
                        if (g != null) {
                            extViewModel.startTelestrations(g.group.name, g.players, selectedStartingPlayerId, singleChain)
                            navController.navigate(Routes.PLAY_TELESTRATIONS)
                        }
                    }
                )
            }

            composable(Routes.PLAY_TELESTRATIONS) {
                TelestrationsPlayScreen(
                    session = telestrationsSession,
                    hapticsEnabled = settings.hapticsEnabled,
                    onOpenInput = { extViewModel.openTelestrationsActiveInput() },
                    onSubmitDrawing = { extViewModel.submitTelestrationsDrawing(it) },
                    onSubmitGuess = { extViewModel.submitTelestrationsGuess(it) },
                    onAdvanceReveal = { extViewModel.advanceTelestrationsReveal() },
                    onPlayAgain = {
                        extViewModel.startTelestrations(
                            telestrationsSession.groupName,
                            telestrationsSession.players,
                            telestrationsSession.players.firstOrNull()?.id,
                            telestrationsSession.singleChainMode
                        )
                    },
                    onExitGame = { navController.popBackStack(Routes.MODE_SELECT, inclusive = false) }
                )
            }

            // Mode 6: Decrypto Setup & Play
            composable(Routes.DECRYPTO_SETUP) {
                DecryptoSetupScreen(
                    groups = playerGroups,
                    selectedGroupId = selectedGroupId,
                    packs = partyPackDecksFull.filter { it.deck.mode == PartyPackMode.DECRYPTO },
                    selectedPackId = selectedPackIdsByMode[PartyPackMode.DECRYPTO],
                    hapticsEnabled = settings.hapticsEnabled,
                    onBack = { navController.popBackStack() },
                    onSelectGroup = { viewModel.selectPlayerGroup(it) },
                    onAddPlayer = { gid, pName, uri -> viewModel.addPlayerWithUri(gid, pName, uri) },
                    onSelectPack = { extViewModel.selectPackForMode(PartyPackMode.DECRYPTO, it) },
                    onOpenDeckManager = { openModeContent(MainGameMode.DECRYPTO) },
                    onStartGame = { whitePlayers, blackPlayers ->
                        val activeGroup = playerGroups.find { it.group.id == selectedGroupId } ?: playerGroups.firstOrNull()
                        extViewModel.startDecrypto(activeGroup?.group?.name.orEmpty(), whitePlayers, blackPlayers)
                        navController.navigate(Routes.PLAY_DECRYPTO)
                    }
                )
            }

            composable(Routes.PLAY_DECRYPTO) {
                DecryptoPlayScreen(
                    session = decryptoSession,
                    hapticsEnabled = settings.hapticsEnabled,
                    onStartFirstEncryptor = { extViewModel.startDecryptoEncryptorPrivacy() },
                    onOpenEncryptorWrite = { extViewModel.openDecryptoEncryptorWrite() },
                    onSubmitClues = { extViewModel.submitDecryptoClues(it) },
                    onOpenInterceptGuess = { extViewModel.openDecryptoInterceptGuess() },
                    onSubmitInterceptGuess = { extViewModel.submitDecryptoInterceptGuess(it) },
                    onOpenDecryptGuess = { extViewModel.openDecryptoDecryptGuess() },
                    onSubmitDecryptGuess = { extViewModel.submitDecryptoDecryptGuess(it) },
                    onAdvanceNextTurn = { extViewModel.advanceDecryptoNextTurn() },
                    onPlayAgain = {
                        extViewModel.startDecrypto(
                            decryptoSession.groupName,
                            decryptoSession.whiteTeam.players,
                            decryptoSession.blackTeam.players
                        )
                    },
                    onExitGame = { navController.popBackStack(Routes.MODE_SELECT, inclusive = false) }
                )
            }

            // Mode 7: Secret Council Setup & Play
            composable(Routes.SECRET_COUNCIL_SETUP) {
                val activeGroup = playerGroups.find { it.group.id == selectedGroupId } ?: playerGroups.firstOrNull()
                SecretCouncilSetupScreen(
                    groups = playerGroups,
                    selectedGroupId = selectedGroupId,
                    packs = partyPackDecksFull.filter { it.deck.mode == PartyPackMode.SECRET_COUNCIL },
                    selectedPackId = selectedPackIdsByMode[PartyPackMode.SECRET_COUNCIL],
                    preferredBracketHint = selectedModeVariantId,
                    hapticsEnabled = settings.hapticsEnabled,
                    onBack = { navController.popBackStack() },
                    onSelectGroup = { viewModel.selectPlayerGroup(it) },
                    onAddPlayer = { gid, pName, uri -> viewModel.addPlayerWithUri(gid, pName, uri) },
                    onSelectPack = { extViewModel.selectPackForMode(PartyPackMode.SECRET_COUNCIL, it) },
                    onOpenDeckManager = { openModeContent(MainGameMode.SECRET_COUNCIL) },
                    onStartGame = {
                        val g = activeGroup
                        if (g != null) {
                            extViewModel.startSecretCouncil(g.group.name, g.players)
                            navController.navigate(Routes.PLAY_SECRET_COUNCIL)
                        }
                    }
                )
            }

            composable(Routes.PLAY_SECRET_COUNCIL) {
                SecretCouncilPlayScreen(
                    session = councilSession,
                    hapticsEnabled = settings.hapticsEnabled,
                    onToggleRolePeek = { extViewModel.toggleCouncilRolePeek(it) },
                    onAdvanceRolePeek = { extViewModel.advanceCouncilRolePeek() },
                    onNominateCoChair = { extViewModel.nominateCouncilCoChair(it) },
                    onSubmitVote = { extViewModel.submitCouncilVote(it) },
                    onProceedFromVoteResult = { extViewModel.proceedFromCouncilVoteResult() },
                    onOpenChairDiscard = { extViewModel.openCouncilChairDiscard() },
                    onChairDiscard = { extViewModel.chairDiscardPolicy(it) },
                    onOpenCoChairEnact = { extViewModel.openCouncilCoChairEnact() },
                    onCoChairEnact = { extViewModel.coChairEnactPolicy(it) },
                    onProposeVeto = { extViewModel.proposeCouncilVeto() },
                    onResolveVeto = { extViewModel.resolveCouncilVeto(it) },
                    onProceedFromEnacted = { extViewModel.proceedFromPolicyEnacted() },
                    onApplyExecutivePower = { extViewModel.applyCouncilExecutivePower(it) },
                    onFinishExecutivePower = { extViewModel.finishCouncilExecutivePower() },
                    onPlayAgain = {
                        extViewModel.startSecretCouncil(
                            councilSession.groupName,
                            councilSession.players.map { it.player }
                        )
                    },
                    onExitGame = { navController.popBackStack(Routes.MODE_SELECT, inclusive = false) }
                )
            }

            // Mode 8: Mystery Heist Setup & Play
            composable(Routes.MYSTERY_HEIST_SETUP) {
                val activeGroup = playerGroups.find { it.group.id == selectedGroupId } ?: playerGroups.firstOrNull()
                MysteryHeistSetupScreen(
                    groups = playerGroups,
                    selectedGroupId = selectedGroupId,
                    selectedStartingPlayerId = selectedStartingPlayerId,
                    packs = partyPackDecksFull.filter { it.deck.mode == PartyPackMode.MYSTERY_HEIST },
                    selectedPackId = selectedPackIdsByMode[PartyPackMode.MYSTERY_HEIST],
                    initialIncludeExtras = selectedModeVariantId != "heist_standard",
                    hapticsEnabled = settings.hapticsEnabled,
                    onBack = { navController.popBackStack() },
                    onSelectGroup = { viewModel.selectPlayerGroup(it) },
                    onSelectDetective = { viewModel.selectStartingPlayer(it) },
                    onAddPlayer = { gid, pName, uri -> viewModel.addPlayerWithUri(gid, pName, uri) },
                    onSelectPack = { extViewModel.selectPackForMode(PartyPackMode.MYSTERY_HEIST, it) },
                    onOpenDeckManager = { openModeContent(MainGameMode.MYSTERY_HEIST) },
                    onStartGame = { includeAccomplice, includeWitness ->
                        val g = activeGroup
                        if (g != null) {
                            extViewModel.startMysteryHeist(
                                groupName = g.group.name,
                                players = g.players,
                                detectiveId = selectedStartingPlayerId,
                                includeAccomplice = includeAccomplice,
                                includeWitness = includeWitness
                            )
                            navController.navigate(Routes.PLAY_MYSTERY_HEIST)
                        }
                    }
                )
            }

            composable(Routes.PLAY_MYSTERY_HEIST) {
                MysteryHeistPlayScreen(
                    session = heistSession,
                    hapticsEnabled = settings.hapticsEnabled,
                    onOpenNightView = { extViewModel.openHeistNightRoleView() },
                    onSubmitThiefPick = { clue, method -> extViewModel.submitHeistThiefSolution(clue, method) },
                    onAdvanceNight = { extViewModel.advanceHeistNightCursor() },
                    onSetTileMarker = { tid, opt -> extViewModel.setHeistTileMarker(tid, opt) },
                    onFinishDetectiveTiles = { extViewModel.finishDetectiveTiles() },
                    onReplaceTile = { tid, opt -> extViewModel.replaceHeistTile(tid, opt) },
                    onSubmitAccusation = { acc, susp, c, m -> extViewModel.submitHeistAccusation(acc, susp, c, m) },
                    onResolveWitnessGuess = { extViewModel.resolveHeistWitnessSteal(it) },
                    onAdvanceRound = { extViewModel.advanceHeistRound() },
                    onPlayAgain = {
                        extViewModel.startMysteryHeist(
                            groupName = heistSession.groupName,
                            players = heistSession.players.map { it.player },
                            detectiveId = heistSession.detective?.player?.id,
                            includeAccomplice = heistSession.accomplice != null,
                            includeWitness = heistSession.witness != null
                        )
                    },
                    onExitGame = { navController.popBackStack(Routes.MODE_SELECT, inclusive = false) }
                )
            }

            // Mode 9: So Clover! Setup & Play
            composable(Routes.SO_CLOVER_SETUP) {
                val activeGroup = playerGroups.find { it.group.id == selectedGroupId } ?: playerGroups.firstOrNull()
                SoCloverSetupScreen(
                    groups = playerGroups,
                    selectedGroupId = selectedGroupId,
                    selectedStartingPlayerId = selectedStartingPlayerId,
                    packs = partyPackDecksFull.filter { it.deck.mode == PartyPackMode.SO_CLOVER },
                    selectedPackId = selectedPackIdsByMode[PartyPackMode.SO_CLOVER],
                    hapticsEnabled = settings.hapticsEnabled,
                    onBack = { navController.popBackStack() },
                    onSelectGroup = { viewModel.selectPlayerGroup(it) },
                    onSelectStartingPlayer = { viewModel.selectStartingPlayer(it) },
                    onAddPlayer = { gid, pName, uri -> viewModel.addPlayerWithUri(gid, pName, uri) },
                    onSelectPack = { extViewModel.selectPackForMode(PartyPackMode.SO_CLOVER, it) },
                    onOpenDeckManager = { openModeContent(MainGameMode.SO_CLOVER) },
                    onStartGame = {
                        val g = activeGroup
                        if (g != null) {
                            extViewModel.startSoClover(g.group.name, g.players, selectedStartingPlayerId)
                            navController.navigate(Routes.PLAY_SO_CLOVER)
                        }
                    }
                )
            }

            composable(Routes.PLAY_SO_CLOVER) {
                SoCloverPlayScreen(
                    session = cloverSession,
                    hapticsEnabled = settings.hapticsEnabled,
                    onOpenEnterClues = { extViewModel.openSoCloverEnterClues() },
                    onSubmitClues = { extViewModel.submitSoCloverClues(it) },
                    onSelectTrayCard = { extViewModel.selectSoCloverTrayCard(it) },
                    onPlaceAtSlot = { extViewModel.placeSoCloverCardAtSlot(it) },
                    onRotateSlot = { extViewModel.rotateSoCloverSlot(it) },
                    onCheckSolution = { extViewModel.checkSoCloverSolution() },
                    onNextRound = { extViewModel.nextSoCloverRound() },
                    onExitGame = { navController.popBackStack(Routes.MODE_SELECT, inclusive = false) }
                )
            }

            // Mode 10: Deep Talks Setup & Play
            composable(Routes.DEEP_TALKS_SETUP) {
                val activeGroup = playerGroups.find { it.group.id == selectedGroupId } ?: playerGroups.firstOrNull()
                DeepTalksSetupScreen(
                    groups = playerGroups,
                    selectedGroupId = selectedGroupId,
                    selectedStartingPlayerId = selectedStartingPlayerId,
                    packs = partyPackDecksFull.filter { it.deck.mode == PartyPackMode.DEEP_TALKS },
                    selectedPackIds = selectedDeepTalksPackIds,
                    initialPlayMode = if (selectedModeVariantId == "deep_level_1_3") DeepTalksPlayMode.SINGLE_LEVEL else DeepTalksPlayMode.STEP_UP,
                    hapticsEnabled = settings.hapticsEnabled,
                    onBack = { navController.popBackStack() },
                    onSelectGroup = { viewModel.selectPlayerGroup(it) },
                    onSelectStartingPlayer = { viewModel.selectStartingPlayer(it) },
                    onAddPlayer = { gid, pName, uri -> viewModel.addPlayerWithUri(gid, pName, uri) },
                    onTogglePack = { extViewModel.toggleDeepTalksPackSelection(it) },
                    onOpenDeckManager = { openModeContent(MainGameMode.DEEP_TALKS) },
                    onStartGame = { flowMode, startLevel, includeWildcards ->
                        val g = activeGroup
                        if (g != null) {
                            extViewModel.startDeepTalks(
                                groupName = g.group.name,
                                players = g.players,
                                startingPlayerId = selectedStartingPlayerId,
                                playMode = flowMode,
                                startLevel = startLevel,
                                includeWildcards = includeWildcards
                            )
                            navController.navigate(Routes.PLAY_DEEP_TALKS)
                        }
                    }
                )
            }

            composable(Routes.PLAY_DEEP_TALKS) {
                DeepTalksPlayScreen(
                    session = deepTalksSession,
                    hapticsEnabled = settings.hapticsEnabled,
                    onNextCard = { skipped -> extViewModel.drawNextDeepTalksCard(skipped) },
                    onLevelUp = { extViewModel.levelUpDeepTalks() },
                    onToggleFollowUp = { extViewModel.toggleDeepTalksFollowUp() },
                    onExitGame = { navController.popBackStack(Routes.MODE_SELECT, inclusive = false) }
                )
            }

            // Mode 11: Hugot Setup & Play
            composable(Routes.HUGOT_SETUP) {
                val activeGroup = playerGroups.find { it.group.id == selectedGroupId } ?: playerGroups.firstOrNull()
                HugotSetupScreen(
                    groups = playerGroups,
                    selectedGroupId = selectedGroupId,
                    packs = partyPackDecksFull.filter { it.deck.mode == PartyPackMode.HUGOT },
                    selectedPackId = morePackIdsByMode[PartyPackMode.HUGOT],
                    hapticsEnabled = settings.hapticsEnabled,
                    onBack = { navController.popBackStack() },
                    onSelectGroup = { viewModel.selectPlayerGroup(it) },
                    onSelectPack = { moreViewModel.selectPackForMode(PartyPackMode.HUGOT, it) },
                    onAddPlayer = { gid, pName, uri -> viewModel.addPlayerWithUri(gid, pName, uri) },
                    onOpenDeckManager = { openModeContent(MainGameMode.HUGOT) },
                    onStartGame = { targetScore ->
                        val g = activeGroup
                        if (g != null) {
                            moreViewModel.startHugot(g.group.name, g.players, targetScore)
                            navController.navigate(Routes.PLAY_HUGOT)
                        }
                    }
                )
            }

            composable(Routes.PLAY_HUGOT) {
                HugotPlayScreen(
                    state = hugotSession,
                    hapticsEnabled = settings.hapticsEnabled,
                    onOpenPickerShield = { moreViewModel.hugotOpenFirstPlayerShield() },
                    onRevealHand = { moreViewModel.hugotRevealPickerHand() },
                    onSwapCard = { pid, idx -> moreViewModel.hugotSwapCard(pid, idx) },
                    onPickWord = { pid, word -> moreViewModel.hugotPickWord(pid, word) },
                    onAwardWinner = { wid -> moreViewModel.hugotAwardWinner(wid) },
                    onNextRound = { moreViewModel.hugotNextRound() },
                    onExitToMenu = { navController.popBackStack(Routes.MODE_SELECT, inclusive = false) }
                )
            }

            // Mode 12: Paranoia Setup & Play
            composable(Routes.PARANOIA_SETUP) {
                val activeGroup = playerGroups.find { it.group.id == selectedGroupId } ?: playerGroups.firstOrNull()
                ParanoiaSetupScreen(
                    groups = playerGroups,
                    selectedGroupId = selectedGroupId,
                    packs = partyPackDecksFull.filter { it.deck.mode == PartyPackMode.PARANOIA },
                    selectedPackId = morePackIdsByMode[PartyPackMode.PARANOIA],
                    hapticsEnabled = settings.hapticsEnabled,
                    onBack = { navController.popBackStack() },
                    onSelectGroup = { viewModel.selectPlayerGroup(it) },
                    onSelectPack = { moreViewModel.selectPackForMode(PartyPackMode.PARANOIA, it) },
                    onAddPlayer = { gid, pName, uri -> viewModel.addPlayerWithUri(gid, pName, uri) },
                    onOpenDeckManager = { openModeContent(MainGameMode.PARANOIA) },
                    onStartGame = { roundLimit ->
                        val g = activeGroup
                        if (g != null) {
                            moreViewModel.startParanoia(g.group.name, g.players, roundLimit)
                            navController.navigate(Routes.PLAY_PARANOIA)
                        }
                    }
                )
            }

            composable(Routes.PLAY_PARANOIA) {
                ParanoiaPlayScreen(
                    state = paranoiaSession,
                    hapticsEnabled = settings.hapticsEnabled,
                    onRevealQuestion = { moreViewModel.paranoiaRevealQuestion() },
                    onProceedToCoin = { moreViewModel.paranoiaProceedToCoin() },
                    onFlipCoin = { moreViewModel.paranoiaFlipCoin() },
                    onNextTurn = { moreViewModel.paranoiaNextTurn() },
                    onExitToMenu = { navController.popBackStack(Routes.MODE_SELECT, inclusive = false) }
                )
            }

            // Mode 13: Charades Setup & Play
            composable(Routes.CHARADES_SETUP) {
                val activeGroup = playerGroups.find { it.group.id == selectedGroupId } ?: playerGroups.firstOrNull()
                CharadesSetupScreen(
                    groups = playerGroups,
                    selectedGroupId = selectedGroupId,
                    packs = partyPackDecksFull.filter { it.deck.mode == PartyPackMode.CHARADES },
                    selectedPackId = morePackIdsByMode[PartyPackMode.CHARADES],
                    initialTiltControls = selectedModeVariantId == "charades_tilt_mode",
                    hapticsEnabled = settings.hapticsEnabled,
                    onBack = { navController.popBackStack() },
                    onSelectGroup = { viewModel.selectPlayerGroup(it) },
                    onSelectPack = { moreViewModel.selectPackForMode(PartyPackMode.CHARADES, it) },
                    onAddPlayer = { gid, pName, uri -> viewModel.addPlayerWithUri(gid, pName, uri) },
                    onOpenDeckManager = { openModeContent(MainGameMode.CHARADES) },
                    onStartGame = { cats, timerSec, passLimit, tiltControls, rounds ->
                        val g = activeGroup
                        if (g != null) {
                            moreViewModel.startCharades(g.group.name, g.players, cats, timerSec, passLimit, tiltControls, rounds)
                            navController.navigate(Routes.PLAY_CHARADES)
                        }
                    }
                )
            }

            composable(Routes.PLAY_CHARADES) {
                CharadesPlayScreen(
                    state = charadesSession,
                    hapticsEnabled = settings.hapticsEnabled,
                    onBeginTurn = { moreViewModel.charadesBeginTurn() },
                    onGotIt = { moreViewModel.charadesGotIt() },
                    onPass = { moreViewModel.charadesPass() },
                    onFinishTurnEarly = { moreViewModel.charadesFinishTurnEarly() },
                    onNextTurn = { moreViewModel.charadesNextTurn() },
                    onExitToMenu = { navController.popBackStack(Routes.MODE_SELECT, inclusive = false) }
                )
            }

            // Mode 15: Most Likely To Setup & Play
            composable(Routes.MOST_LIKELY_SETUP) {
                val activeGroup = playerGroups.find { it.group.id == selectedGroupId } ?: playerGroups.firstOrNull()
                MostLikelySetupScreen(
                    groups = playerGroups,
                    selectedGroupId = selectedGroupId,
                    packs = partyPackDecksFull.filter { it.deck.mode == PartyPackMode.MOST_LIKELY_TO },
                    selectedPackId = morePackIdsByMode[PartyPackMode.MOST_LIKELY_TO],
                    hapticsEnabled = settings.hapticsEnabled,
                    onBack = { navController.popBackStack() },
                    onSelectGroup = { viewModel.selectPlayerGroup(it) },
                    onSelectPack = { moreViewModel.selectPackForMode(PartyPackMode.MOST_LIKELY_TO, it) },
                    onAddPlayer = { gid, pName, uri -> viewModel.addPlayerWithUri(gid, pName, uri) },
                    onOpenDeckManager = { openModeContent(MainGameMode.MOST_LIKELY_TO) },
                    onStartGame = { roundLimit, consequencesEnabled ->
                        val g = activeGroup
                        if (g != null) {
                            moreViewModel.startMostLikelyTo(g.group.name, g.players, roundLimit, consequencesEnabled)
                            navController.navigate(Routes.PLAY_MOST_LIKELY)
                        }
                    }
                )
            }

            composable(Routes.PLAY_MOST_LIKELY) {
                MostLikelyPlayScreen(
                    state = mostLikelySession,
                    hapticsEnabled = settings.hapticsEnabled,
                    onOpenVoterCard = { moreViewModel.mostLikelyOpenVoterCard() },
                    onCastVote = { vid, tid -> moreViewModel.mostLikelyCastVote(vid, tid) },
                    onStartRunoff = { moreViewModel.mostLikelyStartRunoff() },
                    onShowConsequence = { moreViewModel.mostLikelyShowConsequence() },
                    onNextRound = { moreViewModel.mostLikelyNextRound() },
                    onExitToMenu = { navController.popBackStack(Routes.MODE_SELECT, inclusive = false) }
                )
            }

            // Mode 17: Insider Setup & Play
            composable(Routes.INSIDER_SETUP) {
                val activeGroup = playerGroups.find { it.group.id == selectedGroupId } ?: playerGroups.firstOrNull()
                InsiderSetupScreen(
                    groups = playerGroups,
                    selectedGroupId = selectedGroupId,
                    packs = partyPackDecksFull.filter { it.deck.mode == PartyPackMode.INSIDER },
                    selectedPackId = morePackIdsByMode[PartyPackMode.INSIDER],
                    initialVariation = if (selectedModeVariantId == "insider_black") InsiderVariation.BLACK else InsiderVariation.CLASSIC,
                    hapticsEnabled = settings.hapticsEnabled,
                    onBack = { navController.popBackStack() },
                    onSelectGroup = { viewModel.selectPlayerGroup(it) },
                    onSelectPack = { moreViewModel.selectPackForMode(PartyPackMode.INSIDER, it) },
                    onAddPlayer = { gid, pName, uri -> viewModel.addPlayerWithUri(gid, pName, uri) },
                    onOpenDeckManager = { openModeContent(MainGameMode.INSIDER) },
                    onStartGame = { variation, quizSec, teamBattle ->
                        val g = activeGroup
                        if (g != null) {
                            moreViewModel.startInsider(g.group.name, g.players, variation, quizSec, teamBattle)
                            navController.navigate(Routes.PLAY_INSIDER)
                        }
                    }
                )
            }

            composable(Routes.PLAY_INSIDER) {
                InsiderPlayScreen(
                    state = insiderSession,
                    hapticsEnabled = settings.hapticsEnabled,
                    onRevealRoleCard = { moreViewModel.insiderRevealRoleCard() },
                    onNextRolePeek = { moreViewModel.insiderNextRolePeek() },
                    onIncrementCounter = { kind -> moreViewModel.insiderIncrementCounter(kind) },
                    onMarkWordGuessed = { gid -> moreViewModel.insiderMarkWordGuessed(gid) },
                    onOpenVote1Card = { moreViewModel.insiderOpenVote1Card() },
                    onSubmitVote1 = { vid, isIns -> moreViewModel.insiderSubmitVote1(vid, isIns) },
                    onOpenVote2Card = { moreViewModel.insiderOpenVote2Card() },
                    onSubmitVote2 = { vid, sid -> moreViewModel.insiderSubmitVote2(vid, sid) },
                    onResolveTieBreak = { sid -> moreViewModel.insiderResolveTieBreak(sid) },
                    onExitToMenu = { navController.popBackStack(Routes.MODE_SELECT, inclusive = false) }
                )
            }

            // Mode 18: Color Hunt Setup & Play
            composable(Routes.COLOR_HUNT_SETUP) {
                val activeGroup = playerGroups.find { it.group.id == selectedGroupId } ?: playerGroups.firstOrNull()
                ColorHuntSetupScreen(
                    groups = playerGroups,
                    selectedGroupId = selectedGroupId,
                    initialBlitzTimer = selectedModeVariantId == "color_hunt_team_clash",
                    hapticsEnabled = settings.hapticsEnabled,
                    onBack = { navController.popBackStack() },
                    onSelectGroup = { viewModel.selectPlayerGroup(it) },
                    onAddPlayer = { gid, pName, uri -> viewModel.addPlayerWithUri(gid, pName, uri) },
                    onStartGame = { rounds, secs ->
                        val g = activeGroup
                        if (g != null) {
                            cameraViewModel.startColorHunt(g.group.name, g.players, rounds, secs)
                            navController.navigate(Routes.PLAY_COLOR_HUNT)
                        }
                    }
                )
            }

            composable(Routes.PLAY_COLOR_HUNT) {
                ColorHuntPlayScreen(
                    state = colorHuntSession,
                    soundEnabled = settings.soundEnabled,
                    hapticsEnabled = settings.hapticsEnabled,
                    onBeginTurn = { cameraViewModel.colorHuntBeginTurn() },
                    onToggleCamera = { cameraViewModel.colorHuntToggleCamera() },
                    onEnableFallback = { cameraViewModel.colorHuntEnableFallback() },
                    onSubmitSnap = { bmp, manualColor -> cameraViewModel.colorHuntSubmitSnap(bmp, manualColor) },
                    onNextTurn = { cameraViewModel.colorHuntNextTurn() },
                    onPlayAgain = {
                        cameraViewModel.startColorHunt(
                            groupName = colorHuntSession.groupName,
                            players = colorHuntSession.players,
                            roundsPerPlayer = colorHuntSession.roundsPerPlayer,
                            turnSeconds = colorHuntSession.turnSeconds
                        )
                    },
                    onExitToMenu = { navController.popBackStack(Routes.MODE_SELECT, inclusive = false) }
                )
            }

            // Mode 19: Hole in the Wall Setup & Play
            composable(Routes.HOLE_IN_WALL_SETUP) {
                val activeGroup = playerGroups.find { it.group.id == selectedGroupId } ?: playerGroups.firstOrNull()
                HoleInWallSetupScreen(
                    groups = playerGroups,
                    selectedGroupId = selectedGroupId,
                    initialIncludeDuoPoses = selectedModeVariantId != "hole_wall_speed_wall",
                    hapticsEnabled = settings.hapticsEnabled,
                    onBack = { navController.popBackStack() },
                    onSelectGroup = { viewModel.selectPlayerGroup(it) },
                    onAddPlayer = { gid, pName, uri -> viewModel.addPlayerWithUri(gid, pName, uri) },
                    onStartGame = { rounds, countdownSecs, includeDuo ->
                        val g = activeGroup
                        if (g != null) {
                            cameraViewModel.startHoleInWall(g.group.name, g.players, rounds, countdownSecs, includeDuo)
                            navController.navigate(Routes.PLAY_HOLE_IN_WALL)
                        }
                    }
                )
            }

            composable(Routes.PLAY_HOLE_IN_WALL) {
                HoleInWallPlayScreen(
                    state = holeInWallSession,
                    soundEnabled = settings.soundEnabled,
                    hapticsEnabled = settings.hapticsEnabled,
                    onBeginCountdown = { cameraViewModel.holeInWallBeginCountdown() },
                    onToggleCamera = { cameraViewModel.holeInWallToggleCamera() },
                    onEnableFallback = { cameraViewModel.holeInWallEnableFallback() },
                    onFreezeFrame = { bmp -> cameraViewModel.holeInWallFreezeFrame(bmp) },
                    onCastVote = { passed -> cameraViewModel.holeInWallCastVote(passed) },
                    onNextTurn = { cameraViewModel.holeInWallNextTurn() },
                    onPlayAgain = {
                        cameraViewModel.startHoleInWall(
                            groupName = holeInWallSession.groupName,
                            players = holeInWallSession.players,
                            roundsPerPlayer = holeInWallSession.roundsPerPlayer,
                            countdownSeconds = holeInWallSession.countdownSeconds,
                            includeDuoPoses = holeInWallSession.includeDuoPoses
                        )
                    },
                    onExitToMenu = { navController.popBackStack(Routes.MODE_SELECT, inclusive = false) }
                )
            }

            // Mode 20: Tik Tik Banana Setup & Play
            composable(Routes.TIK_TIK_BANANA_SETUP) {
                val activeGroup = playerGroups.find { it.group.id == selectedGroupId } ?: playerGroups.firstOrNull()
                TikTikBananaSetupScreen(
                    groups = playerGroups,
                    selectedGroupId = selectedGroupId,
                    initialChaosStuntsOnly = selectedModeVariantId == "banana_chaos_prompts",
                    hapticsEnabled = settings.hapticsEnabled,
                    onBack = { navController.popBackStack() },
                    onSelectGroup = { viewModel.selectPlayerGroup(it) },
                    onAddPlayer = { gid, pName, uri -> viewModel.addPlayerWithUri(gid, pName, uri) },
                    onStartGame = { roundCount, chaosOnly ->
                        val g = activeGroup
                        if (g != null) {
                            cameraViewModel.startTikTikBanana(g.group.name, g.players, roundCount, chaosOnly)
                            navController.navigate(Routes.PLAY_TIK_TIK_BANANA)
                        }
                    }
                )
            }

            composable(Routes.PLAY_TIK_TIK_BANANA) {
                TikTikBananaPlayScreen(
                    state = tikTikBananaSession,
                    soundEnabled = settings.soundEnabled,
                    hapticsEnabled = settings.hapticsEnabled,
                    onStartFuse = { cameraViewModel.tikTikBananaStartFuse() },
                    onToggleCamera = { cameraViewModel.tikTikBananaToggleCamera() },
                    onEnableFallback = { cameraViewModel.tikTikBananaEnableFallback() },
                    onPassPhone = { cameraViewModel.tikTikBananaPassPhone() },
                    onTriggerBoom = { bmp -> cameraViewModel.tikTikBananaTriggerBoom(bmp) },
                    onNextRound = { cameraViewModel.tikTikBananaNextRound() },
                    onPlayAgain = {
                        cameraViewModel.startTikTikBanana(
                            groupName = tikTikBananaSession.groupName,
                            players = tikTikBananaSession.players,
                            roundCount = tikTikBananaSession.roundCount,
                            chaoticStuntsOnly = tikTikBananaSession.chaoticStuntsOnly
                        )
                    },
                    onExitToMenu = { navController.popBackStack(Routes.MODE_SELECT, inclusive = false) }
                )
            }

            // Scoped Deck Manager (Strictly for the Active Game Mode)
            composable(
                route = Routes.DECK_MANAGER_ROUTE,
                arguments = listOf(navArgument("modeName") { type = NavType.StringType })
            ) { backStackEntry ->
                val modeName = backStackEntry.arguments?.getString("modeName").orEmpty()
                val scopedMode = MainGameMode.entries.firstOrNull { it.name == modeName }
                    ?: MainGameMode.TRUTH_OR_DARE
                DeckManagerScreen(
                    scopedMode = scopedMode,
                    decks = decksFull,
                    justOneDecks = justOneDecksFull,
                    monikersDecks = monikersDecksFull,
                    partyPackDecks = partyPackDecksFull,
                    hapticsEnabled = settings.hapticsEnabled,
                    onBack = { navController.popBackStack() },
                    onOpenDeckDetail = { deckId -> navController.navigate(Routes.deckDetail(deckId)) },
                    onCreateDeck = { name, emoji -> viewModel.createDeck(name, emoji) },
                    onRenameDeck = { deck, name, emoji -> viewModel.renameDeck(deck, name, emoji) },
                    onDuplicateDeck = { df -> viewModel.duplicateDeck(df) },
                    onDeleteDeck = { id -> viewModel.deleteDeck(id) },
                    onEncodeDeckCode = { df -> viewModel.encodeDeckCode(df) },
                    onImportDeckCode = { code, cb -> viewModel.importDeckCode(code, cb) },
                    onOpenJustOneDeckDetail = { deckId -> navController.navigate(Routes.justOneDeckDetail(deckId)) },
                    onCreateJustOneDeck = { name, emoji -> viewModel.createJustOneDeck(name, emoji) },
                    onRenameJustOneDeck = { deck, name, emoji -> viewModel.renameJustOneDeck(deck, name, emoji) },
                    onDuplicateJustOneDeck = { df -> viewModel.duplicateJustOneDeck(df) },
                    onDeleteJustOneDeck = { id -> viewModel.deleteJustOneDeck(id) },
                    onEncodeJustOneDeckCode = { df -> viewModel.encodeJustOneDeckCode(df) },
                    onImportJustOneDeckCode = { code, cb -> viewModel.importJustOneDeckCode(code, cb) },
                    onOpenMonikersDeckDetail = { deckId -> navController.navigate(Routes.monikersDeckDetail(deckId)) },
                    onCreateMonikersDeck = { name, emoji -> viewModel.createMonikersDeck(name, emoji) },
                    onRenameMonikersDeck = { deck, name, emoji -> viewModel.renameMonikersDeck(deck, name, emoji) },
                    onDuplicateMonikersDeck = { df -> viewModel.duplicateMonikersDeck(df) },
                    onDeleteMonikersDeck = { id -> viewModel.deleteMonikersDeck(id) },
                    onEncodeMonikersDeckCode = { df -> viewModel.encodeMonikersDeckCode(df) },
                    onImportMonikersDeckCode = { code, cb -> viewModel.importMonikersDeckCode(code, cb) },
                    onOpenPartyPackDetail = { deckId -> navController.navigate(Routes.partyPackDetail(deckId)) },
                    onCreatePartyPack = { mode, name, emoji -> extViewModel.createPartyPackDeck(mode, name, emoji) },
                    onRenamePartyPack = { deck, name, emoji -> extViewModel.renamePartyPackDeck(deck, name, emoji) },
                    onDuplicatePartyPack = { pf -> extViewModel.duplicatePartyPackDeck(pf) },
                    onDeletePartyPack = { id -> extViewModel.deletePartyPackDeck(id) },
                    onEncodePartyPackCode = { pf -> extViewModel.encodePartyPackCode(pf) },
                    onImportPartyPackCode = { code, cb -> extViewModel.importPartyPackCode(code, cb) }
                )
            }

            // Deck Detail (Sub-Categories + Truth/Dare Cards)
            composable(
                route = Routes.DECK_DETAIL,
                arguments = listOf(navArgument("deckId") { type = NavType.StringType })
            ) { backStackEntry ->
                val deckId = backStackEntry.arguments?.getString("deckId").orEmpty()
                val deckFull = decksFull.find { it.deck.id == deckId }
                val categories by viewModel.observeCategoriesForDeck(deckId)
                    .collectAsStateWithLifecycle(initialValue = emptyList())
                val cards by viewModel.observeCardsForDeck(deckId)
                    .collectAsStateWithLifecycle(initialValue = emptyList())

                DeckDetailScreen(
                    deckFull = deckFull,
                    categories = categories,
                    cards = cards,
                    hapticsEnabled = settings.hapticsEnabled,
                    onBack = { navController.popBackStack() },
                    onCreateCategory = { name -> viewModel.createCategory(deckId, name) },
                    onRenameCategory = { cat, newName -> viewModel.renameCategory(cat, newName) },
                    onDeleteCategory = { cid -> viewModel.deleteCategory(cid) },
                    onAddCard = { cid, type, text, sec -> viewModel.addCard(deckId, cid, type, text, sec) },
                    onUpdateCard = { card -> viewModel.updateCard(card) },
                    onToggleFavorite = { card -> viewModel.toggleCardFavorite(card) },
                    onDeleteCard = { cardId -> viewModel.deleteCard(cardId) },
                    onBulkImport = { cid, type, raw -> viewModel.bulkImportCards(deckId, cid, type, raw) },
                    onEncodeDeckCode = { df -> viewModel.encodeDeckCode(df) }
                )
            }

            // Just One Deck Detail (5-Word Cards CRUD + Bulk Import + Share Code)
            composable(
                route = Routes.JUST_ONE_DECK_DETAIL,
                arguments = listOf(navArgument("deckId") { type = NavType.StringType })
            ) { backStackEntry ->
                val deckId = backStackEntry.arguments?.getString("deckId").orEmpty()
                val deckFull = justOneDecksFull.find { it.deck.id == deckId }
                val cards by viewModel.observeJustOneCardsForDeck(deckId)
                    .collectAsStateWithLifecycle(initialValue = emptyList())

                JustOneDeckDetailScreen(
                    deckFull = deckFull,
                    cards = cards,
                    hapticsEnabled = settings.hapticsEnabled,
                    onBack = { navController.popBackStack() },
                    onAddCard = { words -> viewModel.addJustOneCard(deckId, words) },
                    onUpdateCard = { card -> viewModel.updateJustOneCard(card) },
                    onToggleFavorite = { card -> viewModel.toggleJustOneCardFavorite(card) },
                    onDeleteCard = { cardId -> viewModel.deleteJustOneCard(cardId) },
                    onBulkImport = { raw -> viewModel.bulkImportJustOneCards(deckId, raw) },
                    onEncodeCode = { df -> viewModel.encodeJustOneDeckCode(df) }
                )
            }

            // Monikers Deck Detail (Categories + Name|Hint Cards CRUD + Bulk Import + Share Code)
            composable(
                route = Routes.MONIKERS_DECK_DETAIL,
                arguments = listOf(navArgument("deckId") { type = NavType.StringType })
            ) { backStackEntry ->
                val deckId = backStackEntry.arguments?.getString("deckId").orEmpty()
                val deckFull = monikersDecksFull.find { it.deck.id == deckId }
                val categories by viewModel.observeMonikersCategoriesForDeck(deckId)
                    .collectAsStateWithLifecycle(initialValue = emptyList())
                val cards by viewModel.observeMonikersCardsForDeck(deckId)
                    .collectAsStateWithLifecycle(initialValue = emptyList())

                MonikersDeckDetailScreen(
                    deckFull = deckFull,
                    categories = categories,
                    cards = cards,
                    hapticsEnabled = settings.hapticsEnabled,
                    onBack = { navController.popBackStack() },
                    onCreateCategory = { name -> viewModel.createMonikersCategory(deckId, name) },
                    onRenameCategory = { cat, newName -> viewModel.renameMonikersCategory(cat, newName) },
                    onDeleteCategory = { cid -> viewModel.deleteMonikersCategory(cid) },
                    onAddCard = { cid, name, hint -> viewModel.addMonikersCard(deckId, cid, name, hint) },
                    onUpdateCard = { card -> viewModel.updateMonikersCard(card) },
                    onToggleFavorite = { card -> viewModel.toggleMonikersCardFavorite(card) },
                    onDeleteCard = { cardId -> viewModel.deleteMonikersCard(cardId) },
                    onBulkImport = { cid, raw -> viewModel.bulkImportMonikersCards(deckId, cid, raw) },
                    onEncodeDeckCode = { df -> viewModel.encodeMonikersDeckCode(df) }
                )
            }

            // Party Pack Detail (Modes 5-9 Categories + Items CRUD + Bulk Import + DEEPPACK1 Share Code)
            composable(
                route = Routes.PARTY_PACK_DETAIL,
                arguments = listOf(navArgument("deckId") { type = NavType.StringType })
            ) { backStackEntry ->
                val deckId = backStackEntry.arguments?.getString("deckId").orEmpty()
                val deckFull = partyPackDecksFull.find { it.deck.id == deckId }
                val categories by extViewModel.observePartyPackCategories(deckId)
                    .collectAsStateWithLifecycle(initialValue = emptyList())
                val items by extViewModel.observePartyPackItems(deckId)
                    .collectAsStateWithLifecycle(initialValue = emptyList())

                PartyPackDetailScreen(
                    deckFull = deckFull,
                    categories = categories,
                    items = items,
                    hapticsEnabled = settings.hapticsEnabled,
                    onBack = { navController.popBackStack() },
                    onCreateCategory = { name -> extViewModel.createPartyPackCategory(deckId, name) },
                    onRenameCategory = { cat, newName -> extViewModel.renamePartyPackCategory(cat, newName) },
                    onDeleteCategory = { cid -> extViewModel.deletePartyPackCategory(cid) },
                    onAddItem = { cid, p, s, k -> extViewModel.addPartyPackItem(deckId, cid, p, s, k) },
                    onUpdateItem = { item -> extViewModel.updatePartyPackItem(item) },
                    onToggleFavorite = { item -> extViewModel.togglePartyPackItemFavorite(item) },
                    onDeleteItem = { itemId -> extViewModel.deletePartyPackItem(itemId) },
                    onBulkImport = { cid, raw, k -> extViewModel.bulkImportPartyPackItems(deckId, cid, raw, k) },
                    onEncodeCode = { df -> extViewModel.encodePartyPackCode(df) }
                )
            }

            // Wavelength Left/Right Spectrum Pairs Manager
            composable(Routes.SPECTRUM_MANAGER) {
                SpectrumManagerScreen(
                    pairs = spectrumPairs,
                    hapticsEnabled = settings.hapticsEnabled,
                    onBack = { navController.popBackStack() },
                    onAddPair = { l, r -> viewModel.addSpectrumPair(l, r) },
                    onUpdatePair = { p -> viewModel.updateSpectrumPair(p) },
                    onToggleSelected = { p -> viewModel.toggleSpectrumSelected(p) },
                    onToggleFavorite = { p -> viewModel.toggleSpectrumFavorite(p) },
                    onSetAllSelected = { sel -> viewModel.setAllSpectrumSelected(sel) },
                    onDeletePair = { id -> viewModel.deleteSpectrumPair(id) },
                    onBulkImport = { raw -> viewModel.bulkImportSpectrumPairs(raw) }
                )
            }

            // Player Groups Manager
            composable(Routes.PLAYER_GROUPS_MANAGER) {
                PlayerGroupsManagerScreen(
                    groups = playerGroups,
                    hapticsEnabled = settings.hapticsEnabled,
                    onBack = { navController.popBackStack() },
                    onCreateGroup = { name -> viewModel.createPlayerGroup(name) },
                    onRenameGroup = { g, name -> viewModel.renamePlayerGroup(g, name) },
                    onDeleteGroup = { id -> viewModel.deletePlayerGroup(id) },
                    onAddPlayer = { gid, pName, uri -> viewModel.addPlayerWithUri(gid, pName, uri) },
                    onUpdatePlayer = { p, n, uri, clear -> viewModel.updatePlayerWithUri(p, n, uri, clear) },
                    onDeletePlayer = { pid -> viewModel.deletePlayer(pid) }
                )
            }

            // Settings
            composable(Routes.SETTINGS) {
                SettingsScreen(
                    settings = settings,
                    onBack = { navController.popBackStack() },
                    onSetHapticsEnabled = { viewModel.setHapticsEnabled(it) },
                    onSetReducedMotionEnabled = { viewModel.setReducedMotionEnabled(it) },
                    onSetLoserConsequencesEnabled = { viewModel.setLoserConsequencesEnabled(it) },
                    onSetDarkModeEnabled = { viewModel.setDarkModeEnabled(it) },
                    onSetSoundEnabled = { viewModel.setSoundEnabled(it) },
                    onSetMusicEnabled = { viewModel.setMusicEnabled(it) },
                    onGetBackupJson = { viewModel.getFullBackupJson() },
                    onRestoreBackupJson = { json -> viewModel.restoreFullBackupJson(json) },
                    onResetStarterContent = { viewModel.resetStarterContent() }
                )
            }
        }
        }
    }
    }
}
