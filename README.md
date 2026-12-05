<div align="center">

# Studios

**A refined, Liquid Glass Android music client crafted with real-time on-device DSP chord detection, Xiaomi Hyper Island live lyrics, iOS 26 / macOS punch-hole HUDs, Mochy-inspired motion, and an interactive Playlist Poster Studio.**

[![Release](https://img.shields.io/badge/Release-1.1.0-1ED760?style=for-the-badge)](https://github.com/Fadiba21/Studios/releases)
[![Platform](https://img.shields.io/badge/Platform-Android%2012%2B-1ED760?style=for-the-badge&logo=android&logoColor=white)](https://developer.android.com)
[![Kotlin](https://img.shields.io/badge/Kotlin-2.x-7F52FF?style=for-the-badge&logo=kotlin&logoColor=white)](https://kotlinlang.org)
[![Jetpack Compose](https://img.shields.io/badge/Jetpack%20Compose-Material%203-4285F4?style=for-the-badge&logo=jetpackcompose&logoColor=white)](https://developer.android.com/jetpack/compose)
[![Media3](https://img.shields.io/badge/AndroidX-Media3%20%2F%20ExoPlayer-FF6F00?style=for-the-badge)](https://developer.android.com/media/media3)
[![16KB Page Size](https://img.shields.io/badge/16KB%20Page%20Aligned-Ready-00C853?style=for-the-badge)](#building-from-source)

</div>

---

## Overview

**Studios** is an open-source, performance-tuned Android music player built on top of the **BitChord** audio engine and **Kotlin Multiplatform / Jetpack Compose** architecture. It combines audiophile-grade playback (32-bit Float DSP pipeline, gapless transitions, crossfade, USB DAC bit-perfect routing, Dolby/Spatial processing) with fluid, tactile motion design inspired by **iOS 26 Liquid Glass**, **macOS**, **Mochy-Music**, and **Auralys**.

Every visual layer is engineered for 120Hz responsiveness without idle GPU waste — from refractive `RenderEffect` Liquid Glass navigation and punch-hole volume/Bluetooth HUDs to zero-network local chord analysis and background-only Xiaomi Hyper Island live lyrics.

---

## What's New in 1.1.0

- **GitHub Releases Update Notification Pill**: Automatically checks `https://github.com/Fadiba21/Studios/releases/` on launch (`StudiosUpdateChecker`) and displays a 5-second top-center **Liquid Glass Update Pill** (matching the Volume/Bluetooth punch-hole pill) with a white **Download** indicator and a clickable **`# Update`** button whenever a newer semantic release is published.
- **Tuned `1.045x` Navbar Breathing Scale**: Refined the floating Liquid Glass navbar capsule press/drag scale to `1.045x` with instant spring return to `1.0x` on finger release.
- **Auvalys Poster Assets Bundled**: Bundled `poster/modnet.aumn` and `poster/realesr.aumn` into `app/src/main/assets/poster/` alongside the Playlist Song Poster Studio.

### Previous Highlights (1.0.1)

- **Authentic Original Mochy-Music Rewrap**: Integrated Mochy-Music's original Rewrap files verbatim (`RewarpStory.kt`, `RewarpBackdrop.kt` with AGSL shaders & streaked sliding photos, `RewarpTimeline.kt`, `RewarpSceneKit.kt`, `RewarpOpenScenes.kt`, `RewarpMusicScenes.kt`, `RewarpArtistScenes.kt`, `RewrapCard.kt`, `AgslShader.kt`, and `BackdropBlurTransformation.kt`) directly wired to Studios' local `ListeningStats`.
- **Crisp 1.08x Navbar Touch Breathing Scale**: Increased the Liquid Glass navbar capsule touch-scale to `1.08x` while pressed/held/dragged and tied release directly to finger-up (`barInteracting`) so the bar immediately springs back to `1.0x` on touch release.

### Previous Highlights (1.0.0)

- **Direct ExoPlayer Hyper Island Background Sync + No-Lyrics Sequence**: Bridged `XiaomiHyperIslandLyrics` directly to `PlaybackService`'s active ExoPlayer (`PlaybackHyperIslandBridge` + `onMediaItemTransition`) so manual skips, auto-advance, Bluetooth controls, and notification skips sync lyrics immediately in the background without reopening the app. Tracks without synced lyrics follow the exact sequence: **4s Song Title → 3s Artist Name → Bold Note (`♫`)** until the next track.
- **Refined Liquid Glass Navbar Micro-Motion & Default Preset**: Added spring capsule touch-scale breathing (`1.028x`), rubber-band edge nudge, and continuous lens-proximity icon scaling/lift on `FloatingTabBar`. Applied the tuned Liquid Glass defaults (**Blur `6 dp`**, **Surface Refraction `0.56x`**, **Navbar Lens Refraction `1.20x`**, **Navbar Hold Lens Grow `1.15x`**, **Vibrancy `1.00x`**, **Tint `24%`**, **Rim Highlight `50%`**, **Chromatic Aberration ON**, **3D Depth ON**, **Progressive Blur ON**).
- **Spotify Branding on Native Replay**: Updated Replay cards, posters, and story watermarks to **Spotify** with the **white Spotify mark** while preserving 100% of native Replay animations and visual effects.
- **Complete Mochy-Music Rewrap Story**: Upgraded `SpotifyRewarpStudio` with Mochy's 5-tone diagonal liquid aurora backdrop (`Aurora`, `Warm`, `Rose`, `Violet`, `VioletBright`), floating kinetic bokeh particles, 6 animated chapters (Opening Year, Kinetic Minutes Count-Up, Top Artist Halo, Top Song Floating Sleeve, Staggered Top 5 Cascade, and Rewrap Share Card) wired to real `ListeningStats`.

### Previous Highlights (Pre-1.0.0)

- **Interactive Press-Hold Liquid Glass Navbar Lens**: Pressing & holding any tab (or dragging horizontally) on the floating navbar instantly inflates a crystal-clear magnifying Liquid Glass bubble overflowing the bar with rainbow chromatic aberration, 3D depth curvature, velocity-based elastic stretch/squash, and haptic ticks on every tab crossing.
- **Complete Liquid Glass Controls in Appearance Settings**: Full real-time customization under **Settings → Appearance → Liquid Glass** including *Chromatic Aberration (Rainbow Prism)*, *3D Lens Depth Curvature*, *Blur Radius*, *Surface Refraction*, *Navbar Lens Refraction*, *Navbar Hold Lens Grow*, *Color Vibrancy*, *Surface Tint Opacity*, *Specular Rim Highlight*, and *Reset Liquid Glass Defaults*.
- **Auvalys 5.0.0 Chords Engine + Inline Over Lyrics Mode**: Upgraded the audio chord analyzer to Auvalys 5.0.0's exact 6-harmonic HPCP (`harmonicDecay=0.6`, `harmonics=6`, `bassWeight=0.22`, `rootWeight=1.5`, `seventhBias=-0.03`, `stay=0.82`) with timed `TimedChordEntry` alignment, selectable layout modes (**Top Carousel**, **Inline Over Lyrics**, or **Both**), plus **Transpose (`-6..+6`)** and **Guitar Capo (`Off / Fret 1–7`)**.
- **Explore In/Out Animations & Clean Navigation**: Removed Shared Element & Container Transform overlays for crisp lightweight page switches, preserved full year-round BitChord Replay animations, and added tactile spring press-bounce and staggered fade/scale/slide In & Out animations to Explore category cards.

### Previous Highlights (v28)

- **Complete Year-Round BitChord Replay Animations & Visual Effects**: Unlocked `ReplayYearStories` year-round (removed the December-only gate with automatic previous-year / `ALL_TIME` fallback) so tapping **Play your Replay** from any period launches the complete 13-slide cinematic BitChord Replay (`CoverWall`, `Confetti`, kinetic count-up `Minutes`, `YearGrid` heatmap, `Clock`, `ArtistReveal`, `SongReveal`, haptics, and `BestPart` music chorus previews). Also enabled live animated `MeshGradientBackground` on `ReplayScreen` & `ReplayStories` plus smooth 3D-depth pager motion.
- **Native Compose Shared Element & Container Transform Overhaul**: Inspired by `skydoves/TransformationLayout`, rebuilt app transitions on Jetpack Compose `SharedTransitionLayout`, `Modifier.studiosSharedElement` (`ArcMode.ArcAbove` arc path motion), `Modifier.studiosSharedBounds`, and `ContainerTransformOverlay` (tap-origin spring morph, animated corner-radius `28dp -> 0dp`, and scrim fade-through) across Home/Explore/Library cards → `DetailScreen`, Replay Stories, and full-screen overlays.

### Previous Highlights (v27)

- **Full BitChord Replay & Year Story Animations**: Restored the complete native BitChord `ReplayYearStories` experience (`ReplayYearHost`, `ReplayYearMotion`, `ReplayYearSlides`, `ReplayYearAudio`) when launching Yearly Replay, plus smooth `fade + scale` transitions for Weekly, Monthly, and Lifetime `ReplayStories`.
- **Animated Mochy Rewrap Hero & Real Listening Data**: Ported Mochy's drifting teal-to-peach liquid wash, breathing 2-digit year typography, and staggered floating 4-cover staircase directly into the Home Hero carousel, wired to real on-device `ListeningStats` inside `SpotifyRewarpStudio`.
- **Mochy Summon Speed Dial**: Added the tilted `-17°` 4×4 cover wall Hero card with animated summon chevrons and an interactive 3×3 paged Speed Dial sheet with a hopping Random track picker.
- **Background-Synced Xiaomi Hyper Island Live Lyrics**: Automatically tracks manual and auto track changes in the background via Media3 `currentMediaItem` and auto-fetches new song lyrics without reopening the app, featuring uniform aligned instrumental gap dots (`○ ○ ○` → `● ● ●`) and zero-overhead lifecycle cleanup.
- **iOS-Style Bluetooth HUD & Battery Ring**: Punch-hole Volume, Bluetooth Connected, and Bluetooth Disconnected pills with device-type morphing icons, tap-to-switch audio routing, AVRCP volume triggers, anti-delay battery polling, and an animated circular white battery ring (`0–100%`).
- **GPU & Battery Optimizations**: Frame-clock loops (`withFrameNanos`) in Rewrap Hero and Rewrap Story automatically pause when off-screen, dragged, scrolled, or paused to eliminate idle GPU drain.

---

## Screenshots

<div align="center">

| Home & Liquid Glass Nav | Full-Screen Media Player | Word-Synced Lyrics | Live Local DSP Chords |
| :---: | :---: | :---: | :---: |
| <img src="screenshots/home.jpg" width="210" alt="Home Screen" /> | <img src="screenshots/player.jpg" width="210" alt="Media Player" /> | <img src="screenshots/lyrics.jpg" width="210" alt="Synced Lyrics" /> | <img src="screenshots/chords.jpg" width="210" alt="Live Local Chords" /> |

| Mochy-Style Settings | Native Replay & Stats |
| :---: | :---: |
| <img src="screenshots/settings.jpg" width="210" alt="Settings" /> | <img src="screenshots/replay.jpg" width="210" alt="Replay and Stats" /> |

### Xiaomi Hyper Island — Real-Time Live Lyrics
<img src="screenshots/hyper_island.jpg" width="460" alt="Xiaomi Hyper Island Live Lyrics" />

</div>

---

## Key Features

### Audio & Real-Time DSP
- **32-bit Float DSP Pipeline (`DspChain`)**: Spatial audio, multi-band equalizer, transition filter, loudness normalization, and bit-perfect USB DAC output routing.
- **Local Real-Time Chord Detection (`RealTimeChordAnalyzerProcessor`)**: 100% offline on-device harmonic chord recognition powered by log-compressed 3-harmonic HPCP + Radix-2 FFT + real-time musical key tracking & Markov progression prediction. Works seamlessly on both **streaming** and **local audio** with zero overhead when toggled off.
- **Customizable Horizontal 3-Slot Chord Carousel**: Transparent, bold left–center–right sliding chord HUD (`Prev  [ACTIVE]  Next`) directly inside full-screen lyrics, with configurable styles (`3-Slot Slide`, `Minimal Glow`, `Glass Pill`, `Stage Mono`), accent colors, text scale, spacing, position, and detection sensitivity.

### Xiaomi Hyper Island & Live Lyrics
- **Background-Only Live Lyrics (`XiaomiHyperIslandLyrics`)**: Automatically activates when the app is minimized to Home, stays lightweight with cached system icons & throttled IPC, syncs automatically across track changes in the background, and clears immediately when returning to the app or force-closing.
- **4 Selectable Notification Engines**: `Live Update` (Android 16 Promoted Ongoing + Xiaomi `param_v2`/`param_island`), `Focus Progress`, `Media Capsule`, and `Status Ticker`.
- **Precision Sync & Controls**: Uses Media3's live interpolated clock with manual sync offset calibration (`-800ms` to `+800ms`), configurable rolling word window (`1–4 words`), single-word or full-line modes, and progressive instrumental gap indicators (`○ ○ ○` → `● ● ●`) synchronized strictly to lyric gaps.
- **Full-Screen Tap-to-Seek Lyrics**: Tap any lyric line across the entire screen (top, middle, or bottom) to jump playback directly to that timestamp.

### iOS 26 / macOS Liquid Glass & System HUDs
- **Real Refractive Liquid Glass (`Modifier.liquidGlass`)**: Hardware-accelerated `RenderEffect` blur, chromatic aberration lens refraction, vibrancy, and directional specular rim highlights across the floating 4-tab navigation bar, mini-player, and HUD overlays.
- **Punch-Hole Volume & Audio Output Pill (`MacOsVolumeHudOverlay`)**: Emerges smoothly from the top-center camera cutout in both the main app and full-screen Media Player (suppressing Android's stock volume panel). Features a 2-stage slim slider morph, touch scrubbing, Bluetooth AVRCP volume triggers, and a **clickable white device-type icon** to switch audio output between Phone Speaker and connected Bluetooth audio devices.
- **Bluetooth Connect & Disconnect Pop-Up + iOS Battery Ring**: Detects Bluetooth device form factor (`Earbuds`, `Headphones`, `Speaker`, `Car Audio`, `USB/Wired`) and draws an animated **iOS-style circular white battery ring** (`0–100%` from top-center, no percentage clutter) around the device icon on both the Connect pill and Volume pill.

### Discovery, Personalization & Creation
- **Full-Bleed Hero Carousel, Pull-to-Search & Summon Speed Dial**: Smooth pull-down gesture on Home, animated Mochy Rewrap Hero card, and Mochy Summon Speed Dial with a 3×3 cover grid and hopping Random picker.
- **Native Replay & Animated Year Stories**: Weekly, Monthly, Yearly, and Lifetime listening analytics, top songs/artists/albums, cinematic `ReplayYearStories`, interactive Replay stories, and shareable cards — stored 100% locally on device.
- **Playlist Song Poster Studio (`PosterStudioSheet`)**: Open from any playlist (`Make poster`) to compose shareable posters with up to 5 playlist tracks, 6 card arrangements (`Orbit`, `Stack`, `Row`, `Column`, `Grid`, `One large`), 5 glass card styles, photo foreground cut-out, color grades, star glints, film grain, custom text, and 8 export ratios (`9:16`, `4:5`, `1:1`, `3:4`, `2:3`, `16:9`, `3:2`, `4:3`) in PNG/JPEG.
- **Spotify Mod Studio**: Complete English in-app control center for global UI/font scale, navigation bar geometry, Liquid Glass parameters, player/lyrics/chords layout, Hyper Island engines, Floating Lyrics, and motion settings.

---

## Project Architecture

```text
Studios/
├── app/                         # Android application module
│   └── src/main/java/com/music/bitchord/
│       ├── MainActivity.kt      # Root Compose host, navigation, Media3 bridge & volume intercept
│       ├── playback/            # ExoPlayer/Media3 PlaybackService, AudioRouting & Float32 DSP
│       │   └── audio/
│       │       ├── DspChain.kt
│       │       └── RealTimeChordAnalyzerProcessor.kt
│       ├── floating/            # Xiaomi Hyper Island & Floating Lyrics overlay engine
│       ├── data/                # Local ListeningStats, settings & SpotifyModPrefs
│       └── ui/                  # Liquid Glass, HUD overlays, Settings, Poster Studio, Speed Dial & Replay
├── shared/                      # Shared domain models, lyrics parsers & data sources
├── sharedUi/                    # Shared Compose UI (HomeScreen, PlayerLyrics, SpotifyModState)
├── wearos/                      # Companion Wear OS module
└── screenshots/                 # App screenshots used in this README
```

---

## Building from Source

### Prerequisites
- **JDK 17** (`openjdk-17-jdk`)
- **Android SDK** (Compile SDK 35/36, Build Tools `35.0.0`, NDK/CMake for native audio components)
- **Gradle 8.11+** (bundled via `./gradlew`)

### Build Release APK

```bash
git clone https://github.com/Fadiba21/Studios.git
cd Studios

# Build production arm64-v8a release APK
./gradlew :app:assembleProdRelease -x lintVitalProdRelease
```

The unsigned release APK will be generated at:
```text
app/build/outputs/apk/prod/release/app-prod-arm64-v8a-release-unsigned.apk
```

### 16KB Page Alignment & Signing

```bash
zipalign -f -P 16 4 \
  app/build/outputs/apk/prod/release/app-prod-arm64-v8a-release-unsigned.apk \
  Studios-aligned.apk

apksigner sign \
  --ks your-release-keystore.jks \
  --v2-signing-enabled true \
  --v3-signing-enabled true \
  --out Studios-release.apk \
  Studios-aligned.apk
```

---

## Credits & Acknowledgments

- **[BitChord](https://github.com/kushagrasinghx/BitChord)** — Core audio engine, Media3 playback architecture, and native Replay analytics.
- **[Kyant0/backdrop](https://github.com/Kyant0/AndroidLiquidGlass)** — Android `RenderEffect` Liquid Glass backdrop refraction pipeline.
- **[Mochy-Music](https://github.com/realidkroo/Mochy-Music)** — Motion language, Hero carousel, Rewrap animation, Summon Speed Dial, and Settings UI inspiration.
- **[Adam Stark — Chord-Detector-and-Chromagram](https://github.com/adamstark/Chord-Detector-and-Chromagram)** — Real-time chromagram & chord recognition DSP reference.
- **Auralys** — Song Poster Studio layout & visual inspiration.

---

## Author & Contact

Maintained by **Diba** ([@Fadiba21](https://github.com/Fadiba21)).

## License

This project is distributed under the **GNU General Public License v3.0 (GPL-3.0)** in accordance with its upstream open-source components.
