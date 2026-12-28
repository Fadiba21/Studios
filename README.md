<div align="center">

<img src="Banner.png" alt="Studios Banner" width="100%" />

# Studios

**Liquid Glass Android music client powered by Media3, a 26-unit native Rust core (`libstudios_rust.so`), expressive player styles, real-time karaoke DSP, and synced Listen Together rooms.**

[![Website](https://img.shields.io/badge/Website-fyrostudios.vercel.app-000000?style=flat-square&logo=vercel&logoColor=white)](https://fyrostudios.vercel.app)
[![Release](https://img.shields.io/badge/Release-2.6.2-1ED760?style=flat-square)](https://github.com/Fadiba21/Studios/releases/tag/v2.6.2)
[![APK Build](https://img.shields.io/github/actions/workflow/status/Fadiba21/Studios/build.yml?branch=main&style=flat-square&label=APK%20Build)](https://github.com/Fadiba21/Studios/actions/workflows/build.yml)
[![Rust](https://img.shields.io/badge/Rust%20Core-26%20Units-CE422B?style=flat-square&logo=rust&logoColor=white)](#native-rust-core-libstudios_rustso)
[![Android](https://img.shields.io/badge/Android-8.0%2B%20(12%2B%20Rec.)-3DDC84?style=flat-square&logo=android&logoColor=white)](https://developer.android.com)
[![License](https://img.shields.io/badge/License-GPLv3-blue?style=flat-square)](LICENSE)

[Website](https://fyrostudios.vercel.app) · [Download v2.6.2](https://github.com/Fadiba21/Studios/releases/latest) · [Release Notes](docs/releases/RELEASE_NOTES_2.6.2.md) · [Report Bug](https://github.com/Fadiba21/Studios/issues/new?template=bug_report.yml)

</div>

---

## Download

Get the signed **64-bit (`arm64-v8a`)** APK from **[GitHub Releases](https://github.com/Fadiba21/Studios/releases/latest)** or the **[Official Website](https://fyrostudios.vercel.app)**.

| Item | Details |
|---|---|
| **Asset** | `SpotifyBitChord-2.6.2_arm64-v8a.apk` |
| **Android** | Android 8.0+ (`minSdk 26`; **Android 12+** recommended for `RenderEffect` Liquid Glass) |
| **Architecture** | `arm64-v8a`, 16KB ELF/ZIP page-aligned, APK Signature v2 + v3 |

---

## What's New in v2.6.2

Compact highlights (full notes: [RELEASE_NOTES_2.6.2.md](docs/releases/RELEASE_NOTES_2.6.2.md)):

- **Dynamic Liquid Glass Lyrics Pill**: Adapts width from instrumental dots (`64dp`) to short/long lyrics (`76–218dp`) with smooth scrolling, punch-hole animation, and auto-hide on pause or inside the player.
- **Smooth Floating Lyrics**: 60fps interpolated progress with Original-style feathered word sweep and vocal-synced horizontal scrolling.
- **Karaoke Rust DSP & Preload**: Ported STFT/mask/ISTFT DSP to Rust (`libstudios_rust.so`, 26 units), added Karaoke to alternate Liquid Glass 3-dot menus, fixed model preparation, and added half-song-then-full preload.
- **Turntable, Bedside & Selector Polish**: Fixed Turntable preview swipe crashes, smoothed Bedside landscape blur transitions and controls, and culled inactive styles/backdrops.
- **Settings, Lock Screen & Localization**: Mochy Bento Grid Settings with shared-element morphs, Lock Screen Player with live lyrics, clean single-dot Listening Together hub (Auvalys / BitChord / Custom), and full English & Indonesian support.
- **Stability & Speed**: Fixed `PlaybackService` startup NPE crash, removed legacy `CrashGuard`, and culled off-screen Liquid Glass layers.

---

## Screenshots

*Optimized in a 2-column layout for crisp viewing on both mobile and desktop.*

<div align="center">
<table>
  <tr>
    <td align="center" width="50%"><img src="screenshots/home.jpg?v=263" alt="Home and Liquid Glass" width="100%" /><br /><sub><b>Home &amp; Liquid Glass</b></sub></td>
    <td align="center" width="50%"><img src="screenshots/player.jpg?v=263" alt="Original Media Player" width="100%" /><br /><sub><b>Original Media Player</b></sub></td>
  </tr>
  <tr>
    <td align="center" width="50%"><img src="screenshots/lockscreen.jpg?v=263" alt="Lock Screen Player" width="100%" /><br /><sub><b>Lock Screen Player</b></sub></td>
    <td align="center" width="50%"><img src="screenshots/lockscreen_lyrics.jpg?v=263" alt="Lock Screen Live Lyrics" width="100%" /><br /><sub><b>Lock Screen Live Lyrics</b></sub></td>
  </tr>
  <tr>
    <td align="center" width="50%"><img src="screenshots/lyrics.jpg?v=263" alt="Live Synced Lyrics" width="100%" /><br /><sub><b>Live Synced Lyrics</b></sub></td>
    <td align="center" width="50%"><img src="screenshots/poster.jpg?v=263" alt="Poster Player Style" width="100%" /><br /><sub><b>Poster Player Style</b></sub></td>
  </tr>
  <tr>
    <td align="center" width="50%"><img src="screenshots/styles.jpg?v=263" alt="Player Styles Selector" width="100%" /><br /><sub><b>Styles Selector</b></sub></td>
    <td align="center" width="50%"><img src="screenshots/listen_together.jpg?v=263" alt="Listen Together Hub" width="100%" /><br /><sub><b>Listen Together Hub</b></sub></td>
  </tr>
  <tr>
    <td align="center" width="50%"><img src="screenshots/settings.jpg?v=263" alt="Settings Bento Grid" width="100%" /><br /><sub><b>Settings &amp; Member Card</b></sub></td>
    <td align="center" width="50%"><img src="screenshots/chords.jpg" alt="Real-Time Chords" width="100%" /><br /><sub><b>Real-Time Chords</b></sub></td>
  </tr>
  <tr>
    <td align="center" width="50%"><img src="screenshots/hyper_island.jpg" alt="Hyper Island Lyrics" width="100%" /><br /><sub><b>Hyper Island Lyrics</b></sub></td>
    <td align="center" width="50%"><img src="screenshots/replay.jpg" alt="Replay and Listening Stats" width="100%" /><br /><sub><b>Replay &amp; Stats</b></sub></td>
  </tr>
</table>

<br />

<img src="screenshots/bedside.jpg?v=263" alt="Bedside Landscape Mode" width="100%" />
<sub><b>Bedside Landscape Mode · Split Blur &amp; Synced Lyrics</b></sub>
</div>

---

## Key Features

### Interface & Player Styles
- **5 Curated Player Styles**: `Original`, `Turntable`, `iPod`, `Bedside` (auto-landscape), and `Poster` — with live scaled previews and inactive style culling.
- **Liquid Glass & Motion**: Hardware `RenderEffect` navigation bar, bottom search bar, dynamic 1-line punch-hole lyrics pill, and smooth Mini Player morphing.
- **Bento Settings & Lock Screen Player**: Mochy-inspired Bento Grid with shared-element card transitions, plus a dedicated Lock Screen Player with live synced lyrics.
- **Dynamic Identity & Languages**: Switch between **Studios**, **Spotify**, **SoundCloud**, and **Apple Music** identities, with full **English** and **Indonesian** localization.

### Audio Engine, Karaoke & Rust Core
- **Mochy Audio Lab**: On-device EQ, 8D Binaural Audio, Spatial Sound (BS2B & HRTF), Studio Reverb, Loudness, and Peak Limiter.
- **Karaoke Stem Separation**: Real-time vocal/instrumental control powered by ONNX models (`SCNet 4-Stem` + `open-unmix`) with Rust STFT/mask/ISTFT DSP and smart preloading.
- **Audiophile Pipeline**: 32-bit float processing, gapless playback, equal-power crossfade, SACD/DSD support, and USB DAC bit-perfect mode via Media3 / ExoPlayer.

### Native Rust Core (`libstudios_rust.so`)
- **26 Units** (`rust/studios-dsp-rs`, `arm64-v8a`, 16KB ELF page-aligned) bridged via `StudiosRustBridge`:
  - **DSP & Audio**: `ColourStage`, `PeakLimiter`, `MochyParametricEqProcessor`, `EightDAudioProcessor`, `LoudnessAudioProcessor`, `ReverbAudioProcessor`, `MochySpatialAudioProcessor`, `EqualizerProcessor`, `LoudnessProcessor`, `SpatialAudioProcessor`, `TransitionFilterProcessor`, `MixWaveform`, `VersionAudioAligner`, `LiveAudioSpectrum`, `KaraokeDsp`.
  - **Analysis & Containers**: `FeatureExtractor`, `BeatTracker`, `ChordRecognizer`, `DstFrameCrc`, `Mp4Sidx`, `EmbeddedLyrics`, `WebmTagger`, `BucketMath`.
  - **Graphics**: `BackdropBlur`, `PosterGrade`, `EnhanceFilter`.

### Lyrics, Chords & Listen Together
- **Real-Time Chords & Floating Lyrics**: Local DSP chord recognition synced to lyrics, 60fps floating lyrics bubble, and Xiaomi Hyper Island live lyrics.
- **Listen Together Hub**: Connect via **Auvalys Live**, **BitChord**, or a **Custom Server** with synced playback, room queues, song suggestions, and global/room chat.
- **Poster Studio & Time Leaderboard**: Shareable posters, monthly/yearly Replay recaps, and email-hashed GitHub-backed listening leaderboard.

---

## Repository Structure

| Path | Purpose |
|---|---|
| [`app/`](app) | Android phone app (Kotlin, Jetpack Compose, Media3, JNI) |
| [`rust/studios-dsp-rs/`](rust/studios-dsp-rs) | 26-unit native Rust DSP, Karaoke, Spectrum, analysis & container core |
| [`website/`](website) | Official Next.js website & Poster Studio ([fyrostudios.vercel.app](https://fyrostudios.vercel.app)) |
| [`backend/`](backend) | Go WebSocket server for Listen Together rooms |
| [`shared/`](shared) & [`sharedUi/`](sharedUi) | KMP shared domain & Compose UI modules |
| [`wearos/`](wearos) & [`tv/`](tv) | Wear OS & Android TV companion modules |
| [`docs/`](docs) | Specs, guides, and release notes |

---

## Build from Source

```bash
git clone https://github.com/Fadiba21/Studios.git
cd Studios
./gradlew :app:assembleProdRelease -x lintVitalProdRelease
```

Prebuilt `libstudios_rust.so` (`arm64-v8a`) is included under `app/src/main/jniLibs/arm64-v8a/`. See [CONTRIBUTING.md](CONTRIBUTING.md), [MAINTAINERS.md](MAINTAINERS.md), and [CODE_OF_CONDUCT.md](CODE_OF_CONDUCT.md) for guidelines.

---

## Credits & License

Built on **BitChord** ([@kushagrasinghx](https://github.com/kushagrasinghx)), inspired by **Auvalys**, **Mochy Music**, and **Auris**. Listen Together cross-play is powered by **Auvalys**.

Licensed under **[GPLv3](LICENSE)**.
