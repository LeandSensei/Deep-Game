package com.example.ui.screens

import androidx.activity.compose.BackHandler
import androidx.compose.animation.animateColorAsState
import androidx.compose.animation.core.tween
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.WindowInsets
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.safeDrawing
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.layout.windowInsetsPadding
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.IconButton
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.material3.minimumInteractiveComponentSize
import androidx.compose.runtime.Composable
import androidx.compose.runtime.DisposableEffect
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.hapticfeedback.HapticFeedbackType
import androidx.compose.ui.platform.LocalClipboardManager
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.LocalHapticFeedback
import androidx.compose.ui.platform.LocalView
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.text.AnnotatedString
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.KeyboardCapitalization
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.credentials.CredentialManager
import androidx.compose.runtime.CompositionLocalProvider
import com.example.audio.HeaderMuteButton
import com.example.audio.LocalPartyAudio
import com.example.audio.PartyAudioEffect
import com.example.audio.SfxKind
import com.example.audio.defaultAudioMood
import com.example.multiplayer.GoogleAuthHelper
import com.example.multiplayer.PlayStyle
import com.example.multiplayer.QrAndHandshakeCodec
import com.example.multiplayer.RoomConnectionStatus
import com.example.multiplayer.UnifiedMultiplayerSnapshot
import com.example.multiplayer.displayTitle
import com.example.multiplayer.recommendedForMultiPhone
import com.example.multiplayer.shortPickerLabel
import com.example.ui.components.ActiveGameThemeState
import com.example.ui.components.DeepGameMascot
import com.example.ui.components.LocalActiveGameTheme
import com.example.ui.components.MascotKind
import com.example.ui.components.MascotMood
import com.example.ui.components.ComicSunburstBackground
import com.example.ui.components.PicoboomActionModal
import com.example.ui.components.PicoboomBackButton
import com.example.ui.components.PicoboomDisplayText
import com.example.ui.components.PicoboomInputFieldRow
import com.example.ui.components.PicoboomQuitSheet
import com.example.ui.components.PicoboomSolidPillButton
import com.example.ui.components.PlayerAvatar
import com.example.ui.components.QrCodeCard
import com.example.ui.components.QrScannerDialog
import com.example.ui.components.StickerIcon
import com.example.ui.components.StickerIconKind
import com.example.ui.theme.JetInk
import com.example.ui.theme.NunitoFontFamily
import com.example.ui.theme.PicoCobalt
import com.example.ui.theme.PicoCrimsonSplash
import com.example.ui.theme.PicoElectricGreen
import com.example.ui.theme.PicoGold
import com.example.ui.theme.PicoHeadlineFontFamily
import com.example.ui.theme.PicoMagenta
import com.example.ui.theme.PicoTangerine
import com.example.ui.theme.PicoViolet
import com.example.ui.theme.PicoboomTheme
import com.example.ui.theme.PureWhite
import com.example.ui.theme.RubikFontFamily
import com.example.ui.theme.picoboomOutlineFor
import com.example.viewmodel.MainGameMode
import com.google.firebase.auth.FirebaseUser

@Composable
fun PlayStyleSelectorScreen(
    mode: MainGameMode,
    authUser: FirebaseUser?,
    hapticsEnabled: Boolean,
    joinOnlyMode: Boolean = false,
    multiOnlyMode: Boolean = false,
    onBack: () -> Unit,
    onSelectSinglePhone: () -> Unit,
    onHostHotspot: (hostName: String) -> Unit,
    onJoinHotspot: (selectedMode: MainGameMode, guestName: String) -> Unit,
    onHostOnline: (hostName: String) -> Unit,
    onJoinOnline: (selectedMode: MainGameMode, roomCode: String?, guestName: String) -> Unit,
    onAuthBanner: (String) -> Unit
) {
    val context = LocalContext.current
    val scope = rememberCoroutineScope()
    val credentialManager = remember(context) { CredentialManager.create(context) }

    val multiModes = remember { MainGameMode.entries.filter { it.recommendedForMultiPhone() } }
    var selectedJoinMode by remember(mode, joinOnlyMode) {
        mutableStateOf(
            if (!joinOnlyMode) mode
            else if (mode.recommendedForMultiPhone()) mode
            else MainGameMode.JUST_ONE
        )
    }
    val activeMode = if (joinOnlyMode) selectedJoinMode else mode

    var expandedStyle by remember { mutableStateOf<PlayStyle?>(if (joinOnlyMode || multiOnlyMode) PlayStyle.ONLINE_ROOM else null) }
    var isSigningIn by remember { mutableStateOf(false) }
    var authErrorMessage by remember { mutableStateOf<String?>(null) }
    var nameInput by remember(authUser) {
        mutableStateOf(authUser?.displayName?.take(20) ?: "")
    }
    var joinRoomCodeInput by remember { mutableStateOf("") }

    BackHandler(onBack = onBack)

    LaunchedEffect(Unit) {
        if (authUser == null) {
            GoogleAuthHelper.attemptAutoSignIn(
                context = context,
                credentialManager = credentialManager,
                onAuthSuccess = { user ->
                    if (nameInput.isBlank()) nameInput = user.displayName?.take(20).orEmpty()
                },
                onUnauthenticated = {},
                scope = scope
            )
        }
    }

    val themeColors = PicoboomTheme.colors
    val audio = LocalPartyAudio.current
    PartyAudioEffect(mood = activeMode.defaultAudioMood())

    CompositionLocalProvider(LocalActiveGameTheme provides ActiveGameThemeState(mode = activeMode)) {
    ComicSunburstBackground(primaryRed = PicoGold, mode = activeMode) {
        Column(
            modifier = Modifier
                .fillMaxSize()
                .windowInsetsPadding(WindowInsets.safeDrawing)
                .widthIn(max = 580.dp)
                .align(Alignment.Center)
        ) {
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 18.dp, vertical = 20.dp),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                PicoboomBackButton(
                    onClick = onBack,
                    hapticsEnabled = hapticsEnabled,
                    testTag = "play_style_back"
                )
                Surface(
                    shape = RoundedCornerShape(50),
                    color = themeColors.pillMutedBg,
                    border = BorderStroke(2.dp, themeColors.subtleBorder),
                    modifier = Modifier
                        .weight(1f, fill = false)
                        .padding(horizontal = 8.dp)
                ) {
                    Text(
                        text = activeMode.displayTitle(),
                        fontFamily = RubikFontFamily,
                        fontWeight = FontWeight.Black,
                        fontSize = 13.sp,
                        color = themeColors.primaryText,
                        maxLines = 1,
                        softWrap = false,
                        overflow = TextOverflow.Ellipsis,
                        modifier = Modifier.padding(horizontal = 16.dp, vertical = 8.dp)
                    )
                }
                HeaderMuteButton(sizeDp = 42)
            }

            Column(
                modifier = Modifier
                    .weight(1f)
                    .fillMaxWidth()
                    .verticalScroll(rememberScrollState())
                    .padding(horizontal = 20.dp),
                horizontalAlignment = Alignment.CenterHorizontally,
                verticalArrangement = Arrangement.spacedBy(16.dp)
            ) {
                Spacer(modifier = Modifier.height(6.dp))

                DeepGameMascot(
                    kind = mascotForMode(activeMode),
                    mood = MascotMood.CELEBRATING,
                    size = 76.dp,
                    animate = true
                )

                PicoboomDisplayText(
                    text = if (joinOnlyMode) "JOIN ROOM" else "PLAY STYLE",
                    fontSize = 30.sp,
                    fillColor = themeColors.primaryText,
                    fontFamily = PicoHeadlineFontFamily
                )

                Text(
                    text = when {
                        joinOnlyMode -> "Pick game & room"
                        multiOnlyMode -> "Multi-phone mode"
                        mode.recommendedForMultiPhone() -> "1 phone or multi-phone"
                        else -> "1 phone or sync"
                    },
                    fontFamily = NunitoFontFamily,
                    fontWeight = FontWeight.Normal,
                    fontSize = 14.sp,
                    color = themeColors.secondaryText,
                    textAlign = TextAlign.Center
                )

                if (joinOnlyMode) {
                    MultiplayerModePickerRow(
                        modes = multiModes,
                        selectedMode = selectedJoinMode,
                        onSelectMode = {
                            audio.playSfx(SfxKind.VARIATION_SWIPE)
                            selectedJoinMode = it
                        },
                        hapticsEnabled = hapticsEnabled,
                        testTagPrefix = "join_room_mode"
                    )
                }

                if (!joinOnlyMode && !multiOnlyMode) {
                    PlayStyleOptionCard(
                        title = PlayStyle.SINGLE_PHONE.title,
                        subtitle = PlayStyle.SINGLE_PHONE.subtitle,
                        stickerKind = StickerIconKind.PHONE_SINGLE,
                        accentColor = PicoViolet,
                        expanded = false,
                        onClick = onSelectSinglePhone,
                        hapticsEnabled = hapticsEnabled,
                        testTag = "play_style_single_phone"
                    )
                }

                PlayStyleOptionCard(
                    title = PlayStyle.LOCAL_HOTSPOT.title,
                    subtitle = PlayStyle.LOCAL_HOTSPOT.subtitle,
                    stickerKind = StickerIconKind.WIFI_HOTSPOT,
                    accentColor = PicoTangerine,
                    expanded = expandedStyle == PlayStyle.LOCAL_HOTSPOT,
                    onClick = {
                        expandedStyle = if (expandedStyle == PlayStyle.LOCAL_HOTSPOT) null else PlayStyle.LOCAL_HOTSPOT
                    },
                    hapticsEnabled = hapticsEnabled,
                    testTag = "play_style_local_hotspot"
                ) {
                    PicoboomInputFieldRow(
                        value = nameInput,
                        onValueChange = { nameInput = it.take(20) },
                        placeholder = "Your nickname",
                        onClearOrRemove = if (nameInput.isNotEmpty()) { { nameInput = "" } } else null
                    )
                    Spacer(Modifier.height(10.dp))
                    Text(
                        text = "Connect via host Wi-Fi Hotspot QR.",
                        fontFamily = NunitoFontFamily,
                        fontWeight = FontWeight.Normal,
                        fontSize = 13.sp,
                        color = themeColors.secondaryText
                    )
                    Spacer(Modifier.height(12.dp))
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.spacedBy(10.dp)
                    ) {
                        if (!joinOnlyMode) {
                            PicoboomSolidPillButton(
                                text = "Host",
                                onClick = { onHostHotspot(nameInput.ifBlank { "Host" }) },
                                containerColor = PicoElectricGreen,
                                contentColor = JetInk,
                                leadingIcon = StickerIconKind.QR_SCAN,
                                height = 52.dp,
                                fontSize = 15.sp,
                                hapticsEnabled = hapticsEnabled,
                                modifier = Modifier.weight(1f),
                                testTag = "play_style_host_hotspot"
                            )
                        }
                        PicoboomSolidPillButton(
                            text = "Join QR",
                            onClick = { onJoinHotspot(activeMode, nameInput.ifBlank { "Player" }) },
                            containerColor = themeColors.highContrastCtaBg,
                            contentColor = themeColors.highContrastCtaFg,
                            leadingIcon = StickerIconKind.QR_SCAN,
                            height = 52.dp,
                            fontSize = 15.sp,
                            hapticsEnabled = hapticsEnabled,
                            modifier = Modifier.weight(1f),
                            testTag = "play_style_join_hotspot"
                        )
                    }
                }

                PlayStyleOptionCard(
                    title = PlayStyle.ONLINE_ROOM.title,
                    subtitle = PlayStyle.ONLINE_ROOM.subtitle,
                    stickerKind = StickerIconKind.GLOBE_ONLINE,
                    accentColor = PicoCobalt,
                    expanded = expandedStyle == PlayStyle.ONLINE_ROOM,
                    onClick = {
                        expandedStyle = if (expandedStyle == PlayStyle.ONLINE_ROOM) null else PlayStyle.ONLINE_ROOM
                    },
                    hapticsEnabled = hapticsEnabled,
                    testTag = "play_style_online_room"
                ) {
                    if (authUser == null) {
                        Text(
                            text = "Sign in with Google once to create or join a 4-letter Online Room.",
                            fontFamily = NunitoFontFamily,
                            fontWeight = FontWeight.Normal,
                            fontSize = 13.sp,
                            color = themeColors.secondaryText
                        )
                        Spacer(Modifier.height(12.dp))
                        PicoboomSolidPillButton(
                            text = if (isSigningIn) "Signing in..." else "Sign in with Google",
                            onClick = {
                                if (!isSigningIn) {
                                    isSigningIn = true
                                    authErrorMessage = null
                                    GoogleAuthHelper.onGoogleSignInClicked(
                                        context = context,
                                        credentialManager = credentialManager,
                                        onAuthSuccess = { user ->
                                            isSigningIn = false
                                            authErrorMessage = null
                                            if (nameInput.isBlank()) {
                                                nameInput = user.displayName?.take(20).orEmpty()
                                            }
                                        },
                                        onAuthError = { msg ->
                                            isSigningIn = false
                                            authErrorMessage = msg
                                            onAuthBanner(msg)
                                        },
                                        onAuthCancelled = { isSigningIn = false },
                                        scope = scope
                                    )
                                }
                            },
                            enabled = !isSigningIn,
                            containerColor = PicoGold,
                            contentColor = JetInk,
                            leadingIcon = StickerIconKind.FORWARD_ARROW,
                            height = 52.dp,
                            fontSize = 15.sp,
                            hapticsEnabled = hapticsEnabled,
                            modifier = Modifier.fillMaxWidth(),
                            testTag = "online_google_signin_button"
                        )
                        Spacer(Modifier.height(8.dp))
                        PicoboomSolidPillButton(
                            text = if (isSigningIn) "Signing in..." else "Continue as Guest (Anonymous)",
                            onClick = {
                                if (!isSigningIn) {
                                    isSigningIn = true
                                    authErrorMessage = null
                                    GoogleAuthHelper.signInAnonymously(
                                        onAuthSuccess = { user ->
                                            isSigningIn = false
                                            authErrorMessage = null
                                            if (nameInput.isBlank()) {
                                                nameInput = user.displayName?.take(20).orEmpty()
                                            }
                                        },
                                        onAuthError = { msg ->
                                            isSigningIn = false
                                            authErrorMessage = msg
                                            onAuthBanner(msg)
                                        },
                                        scope = scope
                                    )
                                }
                            },
                            enabled = !isSigningIn,
                            containerColor = themeColors.surfaceInput,
                            contentColor = themeColors.primaryText,
                            height = 48.dp,
                            fontSize = 14.sp,
                            hapticsEnabled = hapticsEnabled,
                            modifier = Modifier.fillMaxWidth(),
                            testTag = "online_guest_signin_button"
                        )
                        if (!authErrorMessage.isNullOrBlank()) {
                            Spacer(Modifier.height(10.dp))
                            Surface(
                                shape = RoundedCornerShape(14.dp),
                                color = PicoCrimsonSplash.copy(alpha = 0.14f),
                                border = BorderStroke(1.5.dp, PicoCrimsonSplash),
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .testTag("online_google_signin_error")
                            ) {
                                Text(
                                    text = authErrorMessage.orEmpty(),
                                    fontFamily = NunitoFontFamily,
                                    fontWeight = FontWeight.Bold,
                                    fontSize = 12.5.sp,
                                    color = PicoCrimsonSplash,
                                    modifier = Modifier.padding(horizontal = 12.dp, vertical = 10.dp)
                                )
                            }
                        }
                    } else {
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.SpaceBetween,
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Text(
                                text = "Signed in: ${authUser.displayName ?: authUser.email ?: if (authUser.isAnonymous) "Guest" else "Player"}",
                                fontFamily = NunitoFontFamily,
                                fontWeight = FontWeight.Normal,
                                fontSize = 13.sp,
                                color = themeColors.secondaryText,
                                maxLines = 1,
                                overflow = TextOverflow.Ellipsis,
                                modifier = Modifier.weight(1f)
                            )
                            TextButton(
                                onClick = {
                                    GoogleAuthHelper.signOut(credentialManager, scope) {
                                        onAuthBanner("Signed out")
                                    }
                                }
                            ) {
                                Text(
                                    text = "Sign out",
                                    fontFamily = RubikFontFamily,
                                    fontWeight = FontWeight.Bold,
                                    color = PicoMagenta,
                                    fontSize = 12.sp
                                )
                            }
                        }
                        PicoboomInputFieldRow(
                            value = nameInput,
                            onValueChange = { nameInput = it.take(20) },
                            placeholder = "Room nickname",
                            onClearOrRemove = if (nameInput.isNotEmpty()) { { nameInput = "" } } else null
                        )
                        if (joinOnlyMode) {
                            Spacer(Modifier.height(10.dp))
                            PicoboomInputFieldRow(
                                value = joinRoomCodeInput,
                                onValueChange = { joinRoomCodeInput = QrAndHandshakeCodec.normalizeRoomCode(it) },
                                placeholder = "4-letter code",
                                keyboardOptions = KeyboardOptions(capitalization = KeyboardCapitalization.Characters),
                                onClearOrRemove = if (joinRoomCodeInput.isNotEmpty()) { { joinRoomCodeInput = "" } } else null,
                                testTag = "play_style_room_code_input"
                            )
                        }
                        Spacer(Modifier.height(12.dp))
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.spacedBy(10.dp)
                        ) {
                            if (!joinOnlyMode) {
                                PicoboomSolidPillButton(
                                    text = "Create Room",
                                    onClick = {
                                        onHostOnline(nameInput.ifBlank { authUser.displayName ?: "Host" })
                                    },
                                    containerColor = PicoElectricGreen,
                                    contentColor = JetInk,
                                    leadingIcon = StickerIconKind.PLAY_TRIANGLE,
                                    height = 52.dp,
                                    fontSize = 14.sp,
                                    hapticsEnabled = hapticsEnabled,
                                    modifier = Modifier.weight(1f),
                                    testTag = "play_style_host_online"
                                )
                            }
                            val guestName = nameInput.ifBlank { authUser.displayName ?: "Player" }
                            if (joinOnlyMode && joinRoomCodeInput.length == 4) {
                                PicoboomSolidPillButton(
                                    text = "Join",
                                    onClick = { onJoinOnline(activeMode, joinRoomCodeInput, guestName) },
                                    containerColor = PicoElectricGreen,
                                    contentColor = JetInk,
                                    leadingIcon = StickerIconKind.CHECK_YES,
                                    height = 52.dp,
                                    fontSize = 15.sp,
                                    hapticsEnabled = hapticsEnabled,
                                    modifier = Modifier.weight(1f),
                                    testTag = "play_style_join_online"
                                )
                            } else {
                                PicoboomSolidPillButton(
                                    text = if (joinOnlyMode) "Scan QR" else "Join Code",
                                    onClick = { onJoinOnline(activeMode, null, guestName) },
                                    containerColor = themeColors.highContrastCtaBg,
                                    contentColor = themeColors.highContrastCtaFg,
                                    leadingIcon = StickerIconKind.QR_SCAN,
                                    height = 52.dp,
                                    fontSize = 14.sp,
                                    hapticsEnabled = hapticsEnabled,
                                    modifier = Modifier.weight(1f),
                                    testTag = "play_style_join_online"
                                )
                            }
                        }
                    }
                }

                Spacer(modifier = Modifier.height(20.dp))
            }
        }
    }
    }
}

@Composable
private fun MultiplayerModePickerRow(
    modes: List<MainGameMode>,
    selectedMode: MainGameMode,
    onSelectMode: (MainGameMode) -> Unit,
    hapticsEnabled: Boolean,
    testTagPrefix: String
) {
    val themeColors = PicoboomTheme.colors
    val haptic = LocalHapticFeedback.current
    LazyRow(
        modifier = Modifier.fillMaxWidth(),
        horizontalArrangement = Arrangement.spacedBy(8.dp),
        verticalAlignment = Alignment.CenterVertically
    ) {
        items(modes, key = { it.name }) { gameMode ->
            val selected = gameMode == selectedMode
            Surface(
                shape = RoundedCornerShape(50),
                color = if (selected) themeColors.highContrastCtaBg else themeColors.surfaceCard,
                border = BorderStroke(
                    width = if (selected) 2.dp else 1.dp,
                    color = if (selected) themeColors.highContrastCtaBg else themeColors.subtleBorder
                ),
                modifier = Modifier
                    .minimumInteractiveComponentSize()
                    .heightIn(min = 48.dp)
                    .clip(RoundedCornerShape(50))
                    .testTag("${testTagPrefix}_${gameMode.name.lowercase()}")
                    .clickable(role = Role.RadioButton) {
                        if (hapticsEnabled) haptic.performHapticFeedback(HapticFeedbackType.TextHandleMove)
                        onSelectMode(gameMode)
                    }
            ) {
                Row(
                    modifier = Modifier.padding(horizontal = 14.dp, vertical = 10.dp),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    DeepGameMascot(
                        kind = mascotForMode(gameMode),
                        size = 24.dp,
                        animate = false
                    )
                    Text(
                        text = gameMode.shortPickerLabel(),
                        fontFamily = RubikFontFamily,
                        fontWeight = FontWeight.Bold,
                        fontSize = 13.sp,
                        color = if (selected) themeColors.highContrastCtaFg else themeColors.primaryText,
                        maxLines = 1,
                        softWrap = false
                    )
                }
            }
        }
    }
}

@Composable
private fun PlayStyleOptionCard(
    title: String,
    subtitle: String,
    stickerKind: StickerIconKind,
    accentColor: Color,
    expanded: Boolean,
    onClick: () -> Unit,
    hapticsEnabled: Boolean,
    testTag: String,
    expandedContent: (@Composable () -> Unit)? = null
) {
    val themeColors = PicoboomTheme.colors
    val haptic = LocalHapticFeedback.current
    val borderColor by animateColorAsState(
        targetValue = if (expanded) accentColor else themeColors.subtleBorder,
        animationSpec = tween(180),
        label = "playStyleBorder"
    )
    Surface(
        shape = RoundedCornerShape(24.dp),
        color = themeColors.surfaceCard,
        border = BorderStroke(if (expanded) 2.dp else 1.dp, borderColor),
        modifier = Modifier
            .fillMaxWidth()
            .clip(RoundedCornerShape(24.dp))
            .testTag(testTag)
            .clickable(role = Role.Button) {
                if (hapticsEnabled) haptic.performHapticFeedback(HapticFeedbackType.TextHandleMove)
                onClick()
            }
    ) {
        Column(modifier = Modifier.padding(18.dp)) {
            Row(
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(14.dp)
            ) {
                Box(
                    modifier = Modifier
                        .size(52.dp)
                        .clip(RoundedCornerShape(16.dp))
                        .background(accentColor)
                        .border(2.5.dp, picoboomOutlineFor(accentColor), RoundedCornerShape(16.dp)),
                    contentAlignment = Alignment.Center
                ) {
                    StickerIcon(kind = stickerKind, size = 30.dp, stickerHalo = true)
                }
                Column(modifier = Modifier.weight(1f)) {
                    Text(
                        text = title,
                        fontFamily = RubikFontFamily,
                        fontWeight = FontWeight.Bold,
                        fontSize = 17.sp,
                        letterSpacing = (-0.25).sp,
                        color = themeColors.primaryText
                    )
                    Spacer(Modifier.height(2.dp))
                    Text(
                        text = subtitle,
                        fontFamily = NunitoFontFamily,
                        fontWeight = FontWeight.Normal,
                        fontSize = 13.sp,
                        color = themeColors.mutedCaption,
                        maxLines = 2,
                        overflow = TextOverflow.Ellipsis
                    )
                }
            }

            if (expanded && expandedContent != null) {
                Spacer(Modifier.height(14.dp))
                expandedContent()
            }
        }
    }
}

@Composable
fun MultiplayerLobbyScreen(
    snapshot: UnifiedMultiplayerSnapshot,
    authUser: FirebaseUser?,
    hapticsEnabled: Boolean,
    onUpdateDisplayName: (String) -> Unit,
    onSelectGuestMode: ((MainGameMode) -> Unit)? = null,
    onJoinOnlineRoom: (code: String, nickname: String) -> Unit,
    onAcceptHostOfferAsGuest: (offerCode: String, nickname: String) -> Unit,
    onAcceptGuestAnswerOnHost: (answerCode: String) -> Unit,
    onRefreshHotspotInvite: () -> Unit,
    onRemovePlayer: (String) -> Unit,
    onStartGame: () -> Unit,
    onLeaveOrEndRoom: () -> Unit,
    onNotify: (String) -> Unit
) {
    val view = LocalView.current
    DisposableEffect(view) {
        view.keepScreenOn = true
        onDispose { view.keepScreenOn = false }
    }

    var showLeaveDialog by remember { mutableStateOf(false) }
    var showQrScanner by remember { mutableStateOf(false) }
    var showPasteHandshakeDialog by remember { mutableStateOf(false) }
    var manualHandshakeInput by remember { mutableStateOf("") }
    var roomCodeInput by remember { mutableStateOf("") }
    var nicknameInput by remember(snapshot.myDisplayName) { mutableStateOf(snapshot.myDisplayName) }
    val clipboard = LocalClipboardManager.current
    val haptic = LocalHapticFeedback.current

    BackHandler {
        if (snapshot.status == RoomConnectionStatus.IDLE || snapshot.status == RoomConnectionStatus.CONNECTING && snapshot.roomCode.isBlank()) {
            onLeaveOrEndRoom()
        } else {
            showLeaveDialog = true
        }
    }

    val themeColors = PicoboomTheme.colors
    val accentColor = if (snapshot.playStyle == PlayStyle.LOCAL_HOTSPOT) PicoTangerine else PicoCobalt
    PartyAudioEffect(mood = snapshot.mode.defaultAudioMood())

    CompositionLocalProvider(LocalActiveGameTheme provides ActiveGameThemeState(mode = snapshot.mode)) {
    ComicSunburstBackground(primaryRed = PicoGold, mode = snapshot.mode) {
        Column(
            modifier = Modifier
                .fillMaxSize()
                .windowInsetsPadding(WindowInsets.safeDrawing)
                .widthIn(max = 580.dp)
                .align(Alignment.Center)
        ) {
            // Minimal Picoboom Header
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 16.dp, vertical = 10.dp),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                PicoboomBackButton(
                    onClick = { showLeaveDialog = true },
                    contentDescription = "Leave Lobby",
                    hapticsEnabled = hapticsEnabled,
                    testTag = "lobby_exit_button"
                )
                Surface(
                    shape = RoundedCornerShape(50),
                    color = themeColors.pillMutedBg,
                    border = BorderStroke(1.dp, themeColors.subtleBorder)
                ) {
                    Text(
                        text = if (snapshot.playStyle == PlayStyle.LOCAL_HOTSPOT) "Hotspot Lobby" else "Online Lobby",
                        fontFamily = RubikFontFamily,
                        fontWeight = FontWeight.Bold,
                        fontSize = 13.sp,
                        color = themeColors.primaryText,
                        modifier = Modifier.padding(horizontal = 14.dp, vertical = 7.dp)
                    )
                }
                Row(
                    horizontalArrangement = Arrangement.spacedBy(8.dp),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    if (snapshot.playStyle == PlayStyle.LOCAL_HOTSPOT && snapshot.isHost) {
                        Box(
                            modifier = Modifier
                                .size(48.dp)
                                .clip(CircleShape)
                                .testTag("lobby_refresh_qr")
                                .clickable(role = Role.Button) {
                                    if (hapticsEnabled) haptic.performHapticFeedback(HapticFeedbackType.TextHandleMove)
                                    onRefreshHotspotInvite()
                                },
                            contentAlignment = Alignment.Center
                        ) {
                            Box(
                                modifier = Modifier
                                    .size(44.dp)
                                    .clip(CircleShape)
                                    .background(themeColors.pillMutedBg)
                                    .border(1.dp, themeColors.subtleBorder, CircleShape),
                                contentAlignment = Alignment.Center
                            ) {
                                StickerIcon(kind = StickerIconKind.REFRESH_SPIN, contentDescription = "New Invite QR", size = 22.dp)
                            }
                        }
                    }
                    HeaderMuteButton(sizeDp = 42)
                }
            }

            LazyColumn(
                modifier = Modifier
                    .weight(1f)
                    .fillMaxWidth(),
                contentPadding = PaddingValues(horizontal = 20.dp, vertical = 8.dp),
                verticalArrangement = Arrangement.spacedBy(14.dp),
                horizontalAlignment = Alignment.CenterHorizontally
            ) {
                // Vibrant Mode & Room Code Hero Card
                item {
                    Surface(
                        shape = RoundedCornerShape(26.dp),
                        color = accentColor,
                        border = BorderStroke(1.5.dp, themeColors.subtleBorder),
                        modifier = Modifier.fillMaxWidth()
                    ) {
                        val heroBrush = remember(accentColor) {
                            Brush.verticalGradient(
                                listOf(accentColor, accentColor.copy(alpha = 0.85f))
                            )
                        }
                        Column(
                            modifier = Modifier
                                .fillMaxWidth()
                                .background(heroBrush)
                                .padding(20.dp),
                            horizontalAlignment = Alignment.CenterHorizontally
                        ) {
                            DeepGameMascot(
                                kind = mascotForMode(snapshot.mode),
                                mood = MascotMood.WARM,
                                size = 68.dp,
                                animate = true
                            )
                            Spacer(Modifier.height(6.dp))
                            PicoboomDisplayText(
                                text = snapshot.mode.displayTitle().uppercase(),
                                fontSize = 24.sp,
                                fillColor = PureWhite,
                                outlineColor = JetInk,
                                strokeDp = 4.dp,
                                fontFamily = PicoHeadlineFontFamily
                            )
                            if (snapshot.roomCode.isNotBlank()) {
                                Spacer(Modifier.height(12.dp))
                                Surface(
                                    shape = RoundedCornerShape(18.dp),
                                    color = themeColors.surfaceCard,
                                    border = BorderStroke(1.5.dp, themeColors.subtleBorder)
                                ) {
                                    Row(
                                        verticalAlignment = Alignment.CenterVertically,
                                        horizontalArrangement = Arrangement.Center,
                                        modifier = Modifier.padding(start = 18.dp, end = 8.dp, top = 6.dp, bottom = 6.dp)
                                    ) {
                                        PicoboomDisplayText(
                                            text = snapshot.roomCode,
                                            fontSize = 26.sp,
                                            fillColor = themeColors.primaryText
                                        )
                                        Spacer(Modifier.width(10.dp))
                                        IconButton(
                                            onClick = {
                                                clipboard.setText(AnnotatedString(snapshot.roomCode))
                                                onNotify("Copied code ${snapshot.roomCode}")
                                            }
                                        ) {
                                            StickerIcon(kind = StickerIconKind.COPY_CLIPBOARD, size = 22.dp, contentDescription = "Copy code")
                                        }
                                    }
                                }
                            }
                        }
                    }
                }

                // Online Host QR
                if (snapshot.playStyle == PlayStyle.ONLINE_ROOM && snapshot.isHost) {
                    if (snapshot.status == RoomConnectionStatus.CONNECTING) {
                        item {
                            Column(
                                modifier = Modifier.padding(24.dp),
                                horizontalAlignment = Alignment.CenterHorizontally
                            ) {
                                CircularProgressIndicator(color = PicoCobalt)
                                Spacer(Modifier.height(10.dp))
                                Text("Opening room...", fontFamily = NunitoFontFamily, fontWeight = FontWeight.Bold, color = themeColors.primaryText)
                            }
                        }
                    } else if (snapshot.roomCode.length == 4) {
                        item {
                            QrCodeCard(
                                content = QrAndHandshakeCodec.encodeOnlineRoomQr(snapshot.roomCode),
                                caption = "Friends can scan QR or type code ${snapshot.roomCode}",
                                qrSize = 180.dp
                            )
                        }
                    }
                }

                // Online Guest Join Card
                if (snapshot.playStyle == PlayStyle.ONLINE_ROOM && !snapshot.isHost && snapshot.roomCode.isBlank()) {
                    item {
                        Surface(
                            shape = RoundedCornerShape(24.dp),
                            color = themeColors.surfaceCard,
                            border = BorderStroke(1.dp, themeColors.subtleBorder),
                            modifier = Modifier.fillMaxWidth()
                        ) {
                            Column(
                                modifier = Modifier.padding(18.dp),
                                verticalArrangement = Arrangement.spacedBy(12.dp)
                            ) {
                                Text(
                                    text = "Join room",
                                    fontFamily = RubikFontFamily,
                                    fontWeight = FontWeight.Bold,
                                    fontSize = 16.sp,
                                    letterSpacing = (-0.2).sp,
                                    color = themeColors.primaryText
                                )
                                if (onSelectGuestMode != null && snapshot.playStyle != PlayStyle.ONLINE_ROOM) {
                                    val multiModes = remember { MainGameMode.entries.filter { it.recommendedForMultiPhone() } }
                                    MultiplayerModePickerRow(
                                        modes = multiModes,
                                        selectedMode = if (snapshot.mode.recommendedForMultiPhone()) snapshot.mode else MainGameMode.JUST_ONE,
                                        onSelectMode = onSelectGuestMode,
                                        hapticsEnabled = hapticsEnabled,
                                        testTagPrefix = "lobby_guest_mode"
                                    )
                                }
                                PicoboomInputFieldRow(
                                    value = nicknameInput,
                                    onValueChange = {
                                        nicknameInput = it.take(20)
                                        onUpdateDisplayName(nicknameInput)
                                    },
                                    placeholder = "Your nickname",
                                    testTag = "join_nickname_input"
                                )
                                PicoboomInputFieldRow(
                                    value = roomCodeInput,
                                    onValueChange = {
                                        roomCodeInput = QrAndHandshakeCodec.normalizeRoomCode(it)
                                    },
                                    placeholder = "4-letter code (e.g. K7MP)",
                                    keyboardOptions = KeyboardOptions(capitalization = KeyboardCapitalization.Characters),
                                    testTag = "join_room_code_input"
                                )
                                Row(
                                    modifier = Modifier.fillMaxWidth(),
                                    horizontalArrangement = Arrangement.spacedBy(10.dp)
                                ) {
                                    PicoboomSolidPillButton(
                                        text = "Scan QR",
                                        onClick = { showQrScanner = true },
                                        containerColor = themeColors.pillMutedBg,
                                        contentColor = themeColors.primaryText,
                                        leadingIcon = StickerIconKind.QR_SCAN,
                                        height = 52.dp,
                                        fontSize = 15.sp,
                                        hapticsEnabled = hapticsEnabled,
                                        modifier = Modifier.weight(1f),
                                        testTag = "join_scan_qr_button"
                                    )
                                    PicoboomSolidPillButton(
                                        text = if (snapshot.status == RoomConnectionStatus.CONNECTING) "Joining..." else "Join",
                                        onClick = {
                                            val cleanName = nicknameInput.ifBlank { authUser?.displayName ?: "Player" }
                                            onJoinOnlineRoom(roomCodeInput, cleanName)
                                        },
                                        enabled = roomCodeInput.length == 4 && snapshot.status != RoomConnectionStatus.CONNECTING,
                                        containerColor = PicoElectricGreen,
                                        contentColor = JetInk,
                                        leadingIcon = StickerIconKind.CHECK_YES,
                                        height = 52.dp,
                                        fontSize = 15.sp,
                                        hapticsEnabled = hapticsEnabled,
                                        modifier = Modifier.weight(1f),
                                        testTag = "join_room_submit"
                                    )
                                }
                            }
                        }
                    }
                }

                // Local Hotspot Host Card
                if (snapshot.playStyle == PlayStyle.LOCAL_HOTSPOT && snapshot.isHost) {
                    item {
                        Surface(
                            shape = RoundedCornerShape(24.dp),
                            color = themeColors.surfaceCard,
                            border = BorderStroke(1.dp, themeColors.subtleBorder),
                            modifier = Modifier.fillMaxWidth()
                        ) {
                            Column(
                                modifier = Modifier.padding(18.dp),
                                horizontalAlignment = Alignment.CenterHorizontally,
                                verticalArrangement = Arrangement.spacedBy(12.dp)
                            ) {
                                Text(
                                    text = "1. Turn on your Wi-Fi Hotspot\n2. Friend scans Invite QR\n3. You scan Friend's Answer QR",
                                    fontFamily = NunitoFontFamily,
                                    fontWeight = FontWeight.Normal,
                                    fontSize = 13.sp,
                                    color = themeColors.secondaryText,
                                    textAlign = TextAlign.Center
                                )
                                if (snapshot.isCreatingHandshake || snapshot.activeOfferCode.isNullOrBlank()) {
                                    CircularProgressIndicator(color = PicoGold)
                                    Text("Preparing Hotspot QR...", fontFamily = NunitoFontFamily, fontWeight = FontWeight.Bold, color = themeColors.primaryText)
                                } else {
                                    QrCodeCard(
                                        content = snapshot.activeOfferCode,
                                        caption = "Invite QR • Next player scans this",
                                        qrSize = 200.dp
                                    )
                                    Row(
                                        modifier = Modifier.fillMaxWidth(),
                                        horizontalArrangement = Arrangement.spacedBy(8.dp)
                                    ) {
                                        PicoboomSolidPillButton(
                                            text = "Scan Answer",
                                            onClick = { showQrScanner = true },
                                            containerColor = PicoElectricGreen,
                                            contentColor = JetInk,
                                            leadingIcon = StickerIconKind.QR_SCAN,
                                            height = 50.dp,
                                            fontSize = 14.sp,
                                            hapticsEnabled = hapticsEnabled,
                                            modifier = Modifier.weight(1f),
                                            testTag = "hotspot_host_scan_answer"
                                        )
                                        PicoboomSolidPillButton(
                                            text = "Paste Code",
                                            onClick = {
                                                manualHandshakeInput = ""
                                                showPasteHandshakeDialog = true
                                            },
                                            containerColor = themeColors.pillMutedBg,
                                            contentColor = themeColors.primaryText,
                                            leadingIcon = StickerIconKind.PASTE_CLIPBOARD,
                                            height = 50.dp,
                                            fontSize = 14.sp,
                                            hapticsEnabled = hapticsEnabled,
                                            modifier = Modifier.weight(1f),
                                            testTag = "hotspot_host_paste_answer"
                                        )
                                    }
                                    TextButton(
                                        onClick = {
                                            clipboard.setText(AnnotatedString(snapshot.activeOfferCode))
                                            onNotify("Copied Host Invite code")
                                        }
                                    ) {
                                        StickerIcon(kind = StickerIconKind.COPY_CLIPBOARD, size = 18.dp)
                                        Spacer(Modifier.width(6.dp))
                                        Text(
                                            text = "Copy Invite Text Code",
                                            fontFamily = RubikFontFamily,
                                            fontWeight = FontWeight.Bold,
                                            color = themeColors.primaryText
                                        )
                                    }
                                }
                            }
                        }
                    }
                }

                // Local Hotspot Guest Card
                if (snapshot.playStyle == PlayStyle.LOCAL_HOTSPOT && !snapshot.isHost) {
                    val connectedWithRoster = snapshot.roster.isNotEmpty()
                    if (!connectedWithRoster) {
                        item {
                            Surface(
                                shape = RoundedCornerShape(24.dp),
                                color = themeColors.surfaceCard,
                                border = BorderStroke(1.dp, themeColors.subtleBorder),
                                modifier = Modifier.fillMaxWidth()
                            ) {
                                Column(
                                    modifier = Modifier.padding(18.dp),
                                    horizontalAlignment = Alignment.CenterHorizontally,
                                    verticalArrangement = Arrangement.spacedBy(12.dp)
                                ) {
                                    PicoboomInputFieldRow(
                                        value = nicknameInput,
                                        onValueChange = {
                                            nicknameInput = it.take(20)
                                            onUpdateDisplayName(nicknameInput)
                                        },
                                        placeholder = "Your nickname",
                                        testTag = "hotspot_guest_nickname"
                                    )

                                    if (snapshot.activeAnswerCode.isNullOrBlank()) {
                                        Text(
                                            text = "Join the Host's Wi-Fi Hotspot, then scan their Invite QR.",
                                            fontFamily = NunitoFontFamily,
                                            fontWeight = FontWeight.Normal,
                                            fontSize = 13.sp,
                                            color = themeColors.secondaryText,
                                            textAlign = TextAlign.Center
                                        )
                                        Row(
                                            modifier = Modifier.fillMaxWidth(),
                                            horizontalArrangement = Arrangement.spacedBy(8.dp)
                                        ) {
                                            PicoboomSolidPillButton(
                                                text = "Scan Host QR",
                                                onClick = { showQrScanner = true },
                                                containerColor = PicoElectricGreen,
                                                contentColor = JetInk,
                                                leadingIcon = StickerIconKind.QR_SCAN,
                                                height = 52.dp,
                                                fontSize = 14.sp,
                                                hapticsEnabled = hapticsEnabled,
                                                modifier = Modifier.weight(1f),
                                                testTag = "hotspot_guest_scan_offer"
                                            )
                                            PicoboomSolidPillButton(
                                                text = "Paste Code",
                                                onClick = {
                                                    manualHandshakeInput = ""
                                                    showPasteHandshakeDialog = true
                                                },
                                                containerColor = themeColors.pillMutedBg,
                                                contentColor = themeColors.primaryText,
                                                leadingIcon = StickerIconKind.PASTE_CLIPBOARD,
                                                height = 52.dp,
                                                fontSize = 14.sp,
                                                hapticsEnabled = hapticsEnabled,
                                                modifier = Modifier.weight(1f),
                                                testTag = "hotspot_guest_paste_offer"
                                            )
                                        }
                                    } else {
                                        Text(
                                            text = "Now show this Answer QR to the Host phone!",
                                            fontFamily = RubikFontFamily,
                                            fontWeight = FontWeight.Bold,
                                            fontSize = 15.sp,
                                            color = themeColors.primaryText,
                                            textAlign = TextAlign.Center
                                        )
                                        QrCodeCard(
                                            content = snapshot.activeAnswerCode,
                                            caption = "Host scans this Answer QR to link you",
                                            qrSize = 204.dp
                                        )
                                        TextButton(
                                            onClick = {
                                                clipboard.setText(AnnotatedString(snapshot.activeAnswerCode))
                                                onNotify("Copied Answer code")
                                            }
                                        ) {
                                            StickerIcon(kind = StickerIconKind.COPY_CLIPBOARD, size = 18.dp)
                                            Spacer(Modifier.width(6.dp))
                                            Text(
                                                text = "Copy Answer Text Code",
                                                fontFamily = RubikFontFamily,
                                                fontWeight = FontWeight.Bold,
                                                color = themeColors.primaryText
                                            )
                                        }
                                    }
                                }
                            }
                        }
                    }
                }

                // Connected Roster
                if (snapshot.roster.isNotEmpty()) {
                    item {
                        Text(
                            text = "Players in room (${snapshot.roster.size})",
                            fontFamily = NunitoFontFamily,
                            fontWeight = FontWeight.ExtraBold,
                            fontSize = 13.sp,
                            color = themeColors.mutedCaption,
                            modifier = Modifier
                                .fillMaxWidth()
                                .padding(top = 4.dp)
                        )
                    }
                    items(snapshot.roster, key = { it.uid }) { player ->
                        Surface(
                            shape = RoundedCornerShape(20.dp),
                            color = themeColors.surfaceCard,
                            border = BorderStroke(
                                width = if (player.isHost) 2.dp else 1.dp,
                                color = if (player.isHost) PicoGold else themeColors.subtleBorder
                            ),
                            modifier = Modifier.fillMaxWidth()
                        ) {
                            Row(
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .padding(horizontal = 14.dp, vertical = 12.dp),
                                verticalAlignment = Alignment.CenterVertically,
                                horizontalArrangement = Arrangement.SpaceBetween
                            ) {
                                Row(
                                    verticalAlignment = Alignment.CenterVertically,
                                    modifier = Modifier.weight(1f)
                                ) {
                                    PlayerAvatar(name = player.name, photoDataUrl = "", size = 40.dp)
                                    Spacer(Modifier.width(12.dp))
                                    Column {
                                        Text(
                                            text = player.name + if (player.uid == snapshot.myPlayerId) " (You)" else "",
                                            fontFamily = RubikFontFamily,
                                            fontWeight = FontWeight.Bold,
                                            fontSize = 15.sp,
                                            color = themeColors.primaryText,
                                            maxLines = 1,
                                            overflow = TextOverflow.Ellipsis
                                        )
                                        Text(
                                            text = if (player.isHost) "Host" else "Connected",
                                            fontFamily = NunitoFontFamily,
                                            fontWeight = FontWeight.Normal,
                                            fontSize = 12.sp,
                                            color = themeColors.mutedCaption
                                        )
                                    }
                                }
                                Row(
                                    verticalAlignment = Alignment.CenterVertically,
                                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                                ) {
                                    Surface(
                                        shape = RoundedCornerShape(50),
                                        color = if (player.isHost) PicoGold else PicoElectricGreen
                                    ) {
                                        Text(
                                            text = if (player.isHost) "HOST" else "READY",
                                            fontFamily = RubikFontFamily,
                                            fontWeight = FontWeight.Black,
                                            fontSize = 11.sp,
                                            color = JetInk,
                                            modifier = Modifier.padding(horizontal = 10.dp, vertical = 4.dp)
                                        )
                                    }
                                    if (snapshot.isHost && !player.isHost) {
                                        IconButton(onClick = { onRemovePlayer(player.uid) }) {
                                            StickerIcon(kind = StickerIconKind.TRASH_DELETE, size = 20.dp, contentDescription = "Remove player")
                                        }
                                    }
                                }
                            }
                        }
                    }
                }
            }

            // Sticky Bottom Bar
            Box(
                modifier = Modifier
                    .fillMaxWidth()
                    .navigationBarsPadding()
                    .padding(horizontal = 20.dp, vertical = 14.dp)
            ) {
                if (snapshot.isHost) {
                    val minRequired = if (snapshot.mode in listOf(
                            MainGameMode.DECRYPTO,
                            MainGameMode.SECRET_COUNCIL,
                            MainGameMode.MYSTERY_HEIST,
                            MainGameMode.HUGOT,
                            MainGameMode.COMEDY_GOD,
                            MainGameMode.MOST_LIKELY_TO,
                            MainGameMode.CODENAMES,
                            MainGameMode.INSIDER
                        )
                    ) 2 else 1
                    PicoboomSolidPillButton(
                        text = if (snapshot.roster.size >= minRequired) {
                            "Start Game (${snapshot.roster.size})"
                        } else {
                            "Waiting for Players..."
                        },
                        onClick = onStartGame,
                        enabled = snapshot.roster.size >= minRequired && snapshot.status == RoomConnectionStatus.LOBBY,
                        containerColor = PicoElectricGreen,
                        contentColor = JetInk,
                        leadingIcon = StickerIconKind.PLAY_TRIANGLE,
                        height = 58.dp,
                        fontSize = 18.sp,
                        hapticsEnabled = hapticsEnabled,
                        modifier = Modifier.fillMaxWidth(),
                        testTag = "multiplayer_start_game"
                    )
                } else if (snapshot.roomCode.isNotBlank()) {
                    Surface(
                        shape = RoundedCornerShape(50),
                        color = themeColors.surfaceCard,
                        border = BorderStroke(1.5.dp, PicoGold),
                        modifier = Modifier.fillMaxWidth()
                    ) {
                        Text(
                            text = "Waiting for Host to start the game...",
                            fontFamily = RubikFontFamily,
                            fontWeight = FontWeight.Bold,
                            fontSize = 15.sp,
                            color = themeColors.primaryText,
                            textAlign = TextAlign.Center,
                            modifier = Modifier
                                .fillMaxWidth()
                                .padding(vertical = 16.dp)
                        )
                    }
                }
            }
        }
    }
    }

    if (showQrScanner) {
        val scanTitle = when {
            snapshot.playStyle == PlayStyle.ONLINE_ROOM -> "Scan Online Room QR"
            snapshot.isHost -> "Scan Friend's Answer QR"
            else -> "Scan Host Invite QR"
        }
        QrScannerDialog(
            title = scanTitle,
            subtitle = "Point your camera at the Deep Game QR code",
            hapticsEnabled = hapticsEnabled,
            onScanned = { scanned ->
                showQrScanner = false
                when {
                    snapshot.playStyle == PlayStyle.ONLINE_ROOM -> {
                        val normalized = QrAndHandshakeCodec.normalizeRoomCode(scanned)
                        roomCodeInput = normalized
                        if (normalized.length == 4) {
                            val cleanName = nicknameInput.ifBlank { authUser?.displayName ?: "Player" }
                            onJoinOnlineRoom(normalized, cleanName)
                        }
                    }
                    snapshot.isHost -> onAcceptGuestAnswerOnHost(scanned)
                    else -> onAcceptHostOfferAsGuest(scanned, nicknameInput.ifBlank { "Player" })
                }
            },
            onDismiss = { showQrScanner = false }
        )
    }

    if (showPasteHandshakeDialog) {
        PicoboomActionModal(
            title = if (snapshot.isHost) "PASTE GUEST CODE" else "PASTE HOST CODE",
            subtitle = "Paste the handshake code copied from the other phone.",
            headerColor = PicoViolet,
            iconKind = StickerIconKind.PASTE_CLIPBOARD,
            primaryLabel = "Connect",
            primaryEnabled = manualHandshakeInput.isNotBlank(),
            primaryButtonColor = PicoElectricGreen,
            primaryButtonContentColor = JetInk,
            onPrimaryClick = {
                val trimmed = manualHandshakeInput.trim()
                showPasteHandshakeDialog = false
                if (trimmed.isNotBlank()) {
                    if (snapshot.isHost) {
                        onAcceptGuestAnswerOnHost(trimmed)
                    } else {
                        onAcceptHostOfferAsGuest(trimmed, nicknameInput.ifBlank { "Player" })
                    }
                }
            },
            dismissLabel = "Cancel",
            onDismiss = { showPasteHandshakeDialog = false },
            hapticsEnabled = hapticsEnabled,
            bodyContent = {
                PicoboomInputFieldRow(
                    value = manualHandshakeInput,
                    onValueChange = { manualHandshakeInput = it },
                    placeholder = if (snapshot.isHost) "DGHA1:..." else "DGHO1:...",
                    singleLine = false
                )
            }
        )
    }

    if (showLeaveDialog) {
        PicoboomQuitSheet(
            title = if (snapshot.isHost) "CLOSE ROOM?" else "LEAVE ROOM?",
            subtitle = if (snapshot.isHost) {
                "All connected players will return to the menu."
            } else {
                "You will disconnect from ${snapshot.roomCode.ifBlank { "the lobby" }}."
            },
            quitLabel = if (snapshot.isHost) "Close Room" else "Leave",
            keepPlayingLabel = "Stay",
            onKeepPlaying = { showLeaveDialog = false },
            onQuit = {
                showLeaveDialog = false
                onLeaveOrEndRoom()
            },
            hapticsEnabled = hapticsEnabled
        )
    }
}

internal fun mascotForMode(mode: MainGameMode): MascotKind = when (mode) {
    MainGameMode.TRUTH_OR_DARE -> MascotKind.BLAZE_STAR
    MainGameMode.WAVELENGTH -> MascotKind.WAVEY_DIAL
    MainGameMode.JUST_ONE -> MascotKind.MYSTERY_CLUE
    MainGameMode.MONIKERS -> MascotKind.MONIKER_MASK
    MainGameMode.TELESTRATIONS -> MascotKind.DOODLE_BRUSH
    MainGameMode.DECRYPTO -> MascotKind.CIPHER_BOT
    MainGameMode.SECRET_COUNCIL -> MascotKind.COUNCIL_OWL
    MainGameMode.MYSTERY_HEIST -> MascotKind.HEIST_FOX
    MainGameMode.SO_CLOVER -> MascotKind.CLOVER_BUDDY
    MainGameMode.DEEP_TALKS -> MascotKind.DEEP_LANTERN
    MainGameMode.HUGOT -> MascotKind.SPROUT_POET
    MainGameMode.PARANOIA -> MascotKind.WHISPER_COIN
    MainGameMode.CHARADES -> MascotKind.MIME_CLAPPER
    MainGameMode.COMEDY_GOD -> MascotKind.JESTER_CROWN
    MainGameMode.MOST_LIKELY_TO -> MascotKind.SPOTLIGHT_BUD
    MainGameMode.CODENAMES -> MascotKind.AGENT_SHADES
    MainGameMode.INSIDER -> MascotKind.MYSTERY_MASK
    MainGameMode.COLOR_HUNT -> MascotKind.COLOR_CAM
    MainGameMode.HOLE_IN_THE_WALL -> MascotKind.WALL_DANCER
    MainGameMode.TIK_TIK_BANANA -> MascotKind.BANANA_BOMB
}
