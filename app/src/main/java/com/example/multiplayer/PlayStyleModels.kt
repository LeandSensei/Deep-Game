package com.example.multiplayer

import com.example.viewmodel.MainGameMode

enum class PlayStyle(
    val title: String,
    val subtitle: String,
    val badge: String
) {
    SINGLE_PHONE(
        title = "1 PHONE (PASS & PLAY)",
        subtitle = "Offline on this device — no sign-in needed",
        badge = "PASS & PLAY"
    ),
    LOCAL_HOTSPOT(
        title = "LOCAL HOTSPOT (OFFLINE MULTI-PHONE)",
        subtitle = "Connect phones over Wi-Fi hotspot via QR — zero internet",
        badge = "HOTSPOT P2P"
    ),
    ONLINE_ROOM(
        title = "ONLINE ROOM (4-LETTER CODE)",
        subtitle = "Internet multiplayer with 4-letter code (uses Google Sign-In)",
        badge = "ONLINE CODE"
    )
}

enum class RoomConnectionStatus {
    IDLE,
    CONNECTING,
    LOBBY,
    PLAYING,
    ENDED,
    ERROR
}

data class RemotePlayerInfo(
    val uid: String,
    val name: String,
    val avatarSeed: Int = 0,
    val ready: Boolean = true,
    val isHost: Boolean = false
)

data class PlayerActionEnvelope(
    val senderUid: String,
    val senderName: String,
    val actionType: String,
    val payload: Map<String, Any?> = emptyMap()
)

data class UnifiedMultiplayerSnapshot(
    val playStyle: PlayStyle = PlayStyle.SINGLE_PHONE,
    val isHost: Boolean = true,
    val roomCode: String = "",
    val hostUid: String = "",
    val myPlayerId: String = "",
    val myDisplayName: String = "",
    val mode: MainGameMode = MainGameMode.JUST_ONE,
    val status: RoomConnectionStatus = RoomConnectionStatus.IDLE,
    val roster: List<RemotePlayerInfo> = emptyList(),
    val publicData: Map<String, Any?> = emptyMap(),
    val privateData: Map<String, Any?> = emptyMap(),
    val stateSeq: Long = 0L,
    val errorMessage: String? = null,
    val activeOfferCode: String? = null,
    val activeOfferSlotId: String? = null,
    val activeAnswerCode: String? = null,
    val isCreatingHandshake: Boolean = false
)

enum class PlayRoutingTier {
    MULTI_ONLY,         // Tier 1: Multi-Phone Required (14 Comedy God, 16 Codenames)
    HYBRID,             // Tier 2: 1-Phone Pass-and-Peek OR Multi-Phone Sync (3, 5, 6, 7, 8, 9, 11, 15, 17)
    CIRCLE_SINGLE_PHONE // Tier 3: 1-Phone Circle Play immediately (1, 2, 4, 10, 12, 13)
}

fun MainGameMode.playTier(): PlayRoutingTier = when (this) {
    MainGameMode.COMEDY_GOD,
    MainGameMode.CODENAMES -> PlayRoutingTier.MULTI_ONLY

    MainGameMode.JUST_ONE,
    MainGameMode.TELESTRATIONS,
    MainGameMode.DECRYPTO,
    MainGameMode.SECRET_COUNCIL,
    MainGameMode.MYSTERY_HEIST,
    MainGameMode.SO_CLOVER,
    MainGameMode.HUGOT,
    MainGameMode.MOST_LIKELY_TO,
    MainGameMode.INSIDER -> PlayRoutingTier.HYBRID

    MainGameMode.TRUTH_OR_DARE,
    MainGameMode.WAVELENGTH,
    MainGameMode.MONIKERS,
    MainGameMode.DEEP_TALKS,
    MainGameMode.PARANOIA,
    MainGameMode.CHARADES,
    MainGameMode.COLOR_HUNT,
    MainGameMode.HOLE_IN_THE_WALL,
    MainGameMode.TIK_TIK_BANANA -> PlayRoutingTier.CIRCLE_SINGLE_PHONE
}

fun MainGameMode.recommendedForMultiPhone(): Boolean =
    playTier() != PlayRoutingTier.CIRCLE_SINGLE_PHONE

fun MainGameMode.displayTitle(): String = when (this) {
    MainGameMode.TRUTH_OR_DARE -> "TRUTH OR DARE"
    MainGameMode.WAVELENGTH -> "WAVELENGTH"
    MainGameMode.JUST_ONE -> "JUST ONE"
    MainGameMode.MONIKERS -> "MONIKERS"
    MainGameMode.TELESTRATIONS -> "TELESTRATIONS"
    MainGameMode.DECRYPTO -> "DECRYPTO"
    MainGameMode.SECRET_COUNCIL -> "SECRET COUNCIL"
    MainGameMode.MYSTERY_HEIST -> "MYSTERY HEIST"
    MainGameMode.SO_CLOVER -> "SO CLOVER!"
    MainGameMode.DEEP_TALKS -> "DEEP TALKS"
    MainGameMode.HUGOT -> "HUGOT"
    MainGameMode.PARANOIA -> "PARANOIA"
    MainGameMode.CHARADES -> "CHARADES"
    MainGameMode.COMEDY_GOD -> "COMEDY GOD"
    MainGameMode.MOST_LIKELY_TO -> "MOST LIKELY TO"
    MainGameMode.CODENAMES -> "CODENAMES"
    MainGameMode.INSIDER -> "INSIDER"
    MainGameMode.COLOR_HUNT -> "COLOR HUNT"
    MainGameMode.HOLE_IN_THE_WALL -> "HOLE IN THE WALL"
    MainGameMode.TIK_TIK_BANANA -> "TIK TIK BANANA"
}

fun MainGameMode.supportsContentCustomization(): Boolean = when (this) {
    MainGameMode.COLOR_HUNT,
    MainGameMode.HOLE_IN_THE_WALL,
    MainGameMode.TIK_TIK_BANANA -> false
    else -> true
}

fun MainGameMode.contentButtonLabel(): String = when (this) {
    MainGameMode.WAVELENGTH -> "Pairs"
    else -> "Decks"
}

fun MainGameMode.shortPickerLabel(): String = when (this) {
    MainGameMode.TRUTH_OR_DARE -> "Truth or Dare"
    MainGameMode.WAVELENGTH -> "Wavelength"
    MainGameMode.JUST_ONE -> "Just One"
    MainGameMode.MONIKERS -> "Monikers"
    MainGameMode.TELESTRATIONS -> "Telestrations"
    MainGameMode.DECRYPTO -> "DeCrypto"
    MainGameMode.SECRET_COUNCIL -> "Secret Council"
    MainGameMode.MYSTERY_HEIST -> "Mystery Heist"
    MainGameMode.SO_CLOVER -> "So Clover!"
    MainGameMode.DEEP_TALKS -> "Deep Talks"
    MainGameMode.HUGOT -> "Hugot"
    MainGameMode.PARANOIA -> "Paranoia"
    MainGameMode.CHARADES -> "Charades"
    MainGameMode.COMEDY_GOD -> "Comedy God"
    MainGameMode.MOST_LIKELY_TO -> "Most Likely"
    MainGameMode.CODENAMES -> "Codenames"
    MainGameMode.INSIDER -> "Insider"
    MainGameMode.COLOR_HUNT -> "Color Hunt"
    MainGameMode.HOLE_IN_THE_WALL -> "Hole in Wall"
    MainGameMode.TIK_TIK_BANANA -> "Tik Tik Banana"
}

