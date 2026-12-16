<div align="center">

<img src="docs/assets/deep-game-logo.png" alt="Deep Game Logo" width="220" />

# Deep Game

**Offline-first 20-mode Android party game suite with on-device ML Kit vision, sensor referees, and zero-internet multiplayer.**

[![Platform](https://img.shields.io/badge/Platform-Android%20(API%2024%2B)-3DDC84?style=for-the-badge&logo=android&logoColor=white)](https://github.com/LeandSensei/Deep-Game)
[![Stack](https://img.shields.io/badge/Stack-Kotlin%20%26%20Jetpack%20Compose-7F52FF?style=for-the-badge&logo=kotlin&logoColor=white)](https://github.com/LeandSensei/Deep-Game)
[![Offline AI](https://img.shields.io/badge/Offline%20AI-ML%20Kit%20Vision%20%26%20Sensors-FF0055?style=for-the-badge)](https://github.com/LeandSensei/Deep-Game)
[![Latest Release](https://img.shields.io/github/v/release/LeandSensei/Deep-Game?style=for-the-badge&label=Latest%20APK&color=FFD200)](https://github.com/LeandSensei/Deep-Game/releases/latest)

> **🌐 [Play Free in Browser Now (All Devices)](https://leandsensei.github.io/Deep-Game/)** — Zero login, zero sign-up! Works on iPhone, iPad, Android, Windows, Mac & Chromebook.
>
> **⬇️ [Download Latest APK](https://github.com/LeandSensei/Deep-Game/releases/latest)** — Grab the ready-to-install Android APK directly from GitHub Releases (100% offline-ready, no cloud AI or internet required).

</div>

---

## Complete 20-Mode Showcase

Every game mode ships with multiple curated variants, custom deck support, and an active **on-device offline referee** (`com.example.referee`).

### Camera & Motion Referees
| Mode | Variants | Offline Referee |
| :--- | :--- | :--- |
| **Hole in the Wall** | Pose Challenge, 5-Sec Crunch | CameraX + ML Kit Pose Detection silhouette alignment + non-camera toggle |
| **Color Hunt** | Quick Hue Race, Rainbow Blitz | Live CameraX RGB/HSL perceptual reticle scoring + color swatch fallback |
| **Charades** | Tap Zones, Tilt Mode | `SensorManager` forward/back tilt + offline `SpeechRecognizer` silent buzz |
| **Tik Tik Banana** | Hot Potato, Chaos Stunts | `SensorManager` shake-to-pass fuse + hidden timer tension engine |
| **Paranoia** | 50/50 Coin, High Stakes | `SensorManager` shake-to-flip coin + tap fallback |

### Word & Voice Referees
| Mode | Variants | Offline Referee |
| :--- | :--- | :--- |
| **Just One** | Phone Clues, Paper / Table | Stemming, phonetic key, Levenshtein (`<= 2`), & duplicate clue blocker |
| **DeCrypto** | 2-Team Code, Multi-Phone | Cipher clue root-word validation against team secret keywords |
| **So Clover!** | Co-Op Clover, Multi-Phone | Edge keyword root-word & duplicate clue validation |
| **Codenames** | Multi-Phone, Custom Bank | Spymaster 1-word clue check against all 25 unrevealed board words |
| **Monikers** | Full Deck, Quick Party | Offline `SpeechRecognizer` forbidden-word buzz + tilt-to-score |
| **Insider** | Classic Insider, Insider Black | Offline mic secret-word detector + manual buzz fallback |

### Drawing & Social Deduction
| Mode | Variants | Offline Referee |
| :--- | :--- | :--- |
| **Telestrations** | Draw & Guess, Multi-Phone | Stroke bounding-box & glyph-row anti-text referee + ink budget meter |
| **Secret Council** | 5–6 Players, 7–10 Players | Vote & role integrity referee with pass-phone privacy shields |
| **Mystery Heist** | Standard, Full Cast | Forensic clue & deduction referee |
| **Most Likely To** | 1-Phone Shield, Multi-Phone | Secret ballot & runoff referee |

### Classic Party & Talk Modes
| Mode | Variants | Offline Referee |
| :--- | :--- | :--- |
| **Truth or Dare** | Classic Circle, Custom Deck | Shake-to-pick Truth/Dare + consequence roulette |
| **Wavelength** | Team Dial, Quick Co-Op | Spectrum clue integrity referee + tactile dial |
| **Comedy God** | Custom Twist, Quick Prompts | Prompt-echo & duplicate punchline referee |
| **Deep Talks** | All Levels, Level 1–3, Taglish | Prompt & turn referee |
| **Hugot** | Taglish Deck, English Deck, Multi-Phone | Line match & delivery referee |

---

## Architecture & Offline Referee Engine

All refereeing runs **100% on-device** with zero network calls:

- **Vision (`CameraPoseFaceReferee`)**: CameraX `ImageAnalysis` + ML Kit Pose Detection (`18.0.0-beta5`) and Face Detection (`16.1.7`) for real-time body landmark alignment, freeze movement deltas, and smile/wink detection.
- **Motion (`MotionTiltReferee`)**: `SensorManager` accelerometer listener with hysteresis, cooldown debouncing, and `HapticFeedbackType` pulses.
- **Voice (`OfflineVoiceReferee`)**: Android `SpeechRecognizer` (`EXTRA_PREFER_OFFLINE = true`) with live RMS audio level bar and instant tap-to-buzz fallback.
- **Word & Clue (`WordClueReferee`)**: Lightweight English/Taglish prefix/suffix stemming, Soundex-style phonetic signatures, Levenshtein edit distance, and substring root checks.
- **Drawing (`DrawingIntegrityReferee`)**: Evaluates normalized canvas `DrawStroke` paths for blank canvases, tiny scribbles, horizontal glyph rows (letters/numbers), and stroke budgets.
- **Multiplayer**: Supports single-device Pass & Play, zero-internet **Local Hotspot / WebRTC**, and optional **Firebase Firestore** online rooms.

---

## Accessibility & Inclusivity

- **TalkBack Ready**: Descriptive `contentDescription` labels and `LiveRegionMode.Polite` alerts across interactive buttons, icons, and referee banners.
- **Large Touch Targets**: Minimum `48.dp` interactive targets across all controls, variant cards, and HUD buttons.
- **Never Color Alone**: Every clue violation, team tag, and referee state pairs color with an icon and explicit text label.
- **100% Optional Sensors**: Every tilt, shake, voice, and camera challenge includes an instant one-tap on-screen alternative.

---

## Local Build Instructions

1. Clone the repository:
   ```bash
   git clone https://github.com/LeandSensei/Deep-Game.git
   cd Deep-Game
   ```
2. Place your `google-services.json` in `app/google-services.json` (if using Firebase online rooms; offline modes build with the fallback config).
3. Build the debug APK (requires JDK 17+ / Android Studio JBR):
   ```powershell
   $env:JAVA_HOME = "C:\Program Files\Android\Android Studio\jbr"
   .\gradlew.bat assembleDebug
   ```
4. Output APK: `app/build/outputs/apk/debug/app-debug.apk`.

---

## License & Contributing

Bug reports and feature ideas are welcome via [GitHub Issues](https://github.com/LeandSensei/Deep-Game/issues). See [CHANGELOG.md](CHANGELOG.md) for release history.
