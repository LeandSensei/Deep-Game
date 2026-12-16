# Deep Game — Project Rules

## Tech Stack
- Native **Android (Kotlin + Jetpack Compose)** application (`:app`).
- Keep UI, state, and navigation idiomatic to Jetpack Compose and Material 3.

## Visual & Design System (Picoboom Aesthetic)
- Preserve the **flat 2D vector Picoboom aesthetic** across all screens.
- Use **thick black outlines** (`ComicInk` / `JetInk`) and crisp cel-shaded/sticker contrast.
- Use **sharp-cornered, ultra-bold display typography** (`PicoDisplayFontFamily`, etc.) for titles, headers, and arcade controls.
- Maintain **consistent googly-eyed object mascots** (`DeepGameMascot` / `MascotKind`) across **Home, Lobby, Variations, Gameplay, and Results** screens.

## Audio
- Keep Android audio (`PartyAudioEngine` / `LocalPartyAudio`) unlocked cleanly from user interactions (`unlockFromUserInteraction()`).
- Keep audio playback strictly synced with the mute toggles (`HeaderMuteButton` and settings).

## Build & Verification
- Always run `./gradlew assembleDebug` to verify builds after making changes.
