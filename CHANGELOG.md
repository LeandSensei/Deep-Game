# Changelog

All notable changes to **Deep Game** are documented in this file.

## [v1.0.2] - 2026-12-16
### Changed
- **100% Offline-Only**: Stripped all Online / Firebase Auth & Firestore multiplayer flows so Deep Game runs purely offline via **Pass & Play** and **Hotspot / Local Wi-Fi**.
- **Direct TCP LAN Sync (`LanHostServer` & `LanGuestClient`)**: Replaced the two-step WebRTC QR handshake with a direct TCP `ServerSocket` (`8989` with fallback) and persistent guest socket with auto-reconnect, `SYNC` recovery, and single-QR (`deepgame://<ip>:<port>/<roomCode>`) or IP + 4-letter code join.
- **Updated Web Hub (`docs/`)**: Removed online room dependencies so the browser hub is 100% offline-only.

## [v1.0.1] - 2026-12-16
### Changed
- Renamed repository, documentation, and release APK artifact naming to **Deep Game** (`Deep-Game-v1.0.1.apk`).

## [v1.0.0] - 2026-12-16
### Added
- **20 Complete Offline-First Party Game Modes** across 42 variants with Picoboom cel-shaded 2D UI and googly-eyed mascots.
- **On-Device Offline Referee Suite (`com.example.referee`)**:
  - `WordClueReferee`: Deterministic stemming, Soundex-style phonetic keys, Levenshtein distance (`<= 2`), and root-word blocking across Just One, DeCrypto, So Clover!, Codenames, Comedy God, and Wavelength.
  - `DrawingIntegrityReferee`: Blank/tiny canvas blocking, handwritten letter/number detection, and stroke ink budget for Telestrations.
  - `MotionTiltReferee`: `SensorManager` accelerometer tilt-to-score/pass and shake-to-flip/pass with cooldown debouncing and haptic pulses for Charades, Paranoia, Monikers, Tik Tik Banana, Truth or Dare, and Color Hunt.
  - `OfflineVoiceReferee`: On-device `SpeechRecognizer` (`EXTRA_PREFER_OFFLINE = true`) with live RMS mic waveform and tap-to-buzz fallback for Monikers, Charades, and Insider.
  - `CameraPoseFaceReferee`: CameraX + ML Kit Pose Detection & Face Detection for Hole in the Wall silhouette alignment, Freeze motion checks, and smile/wink detection with instant non-camera fallbacks.
- **Accessibility & Inclusivity**: TalkBack `contentDescription` and `liveRegion` semantics, `>= 48.dp` touch targets, icon + text + color status pairing, and one-tap alternatives for every sensor, voice, and camera action.
- **Updated Brand Icon & Splash Artwork**: Adaptive (`mipmap-anydpi-v26`) and legacy (`mdpi`–`xxxhdpi`) launcher icons + splash artwork.
