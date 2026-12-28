# Studios v2.6.2 (`versionCode 262`)

## Highlights
- **Dynamic Liquid Glass Lyrics Pill**: Resizes smoothly for instrumental dots (`64dp`), short lyrics, and long lines (`76–218dp` with vocal-synced scroll). Pops from the punch-hole outside the player and hides automatically on pause, inside Media Player, or when the Volume/BT pill is active.
- **Smooth Floating Lyrics**: Added 60fps local position interpolation, Original-style feathered word sweep, and smooth horizontal scrolling for long lines with lower Binder polling overhead.
- **Karaoke Rust DSP & Preload**: Ported STFT/mask/ISTFT DSP into `libstudios_rust.so` (26 units), added Karaoke controls to alternate Liquid Glass 3-dot menus, fixed model preparation timeouts/downgrades, and implemented half-song-then-full preloading.
- **Player Styles & Selector Fixes**: Fixed Turntable preview swipe crashes (`BlurEffect`, `TileMode.Repeated`, cached vinyl disc, preview gesture guards), improved Bedside landscape transitions & controls, and added tighter inactive style/backdrop culling.
- **Settings, Lock Screen & Localization**: Mochy Bento Grid Settings with shared-element morphs, Lock Screen Player with live synced lyrics, cleaner Listening Together hub (single active status dot, unified enter animation, Auvalys/BitChord/Custom servers), and full English & Indonesian localization.
- **Stability**: Fixed `PlaybackService` startup NPE crash, removed legacy `CrashGuard`, and bumped default quality to High to prevent upgrade stalls.

## Packaging
- Version: `2.6.2` (`versionCode 262`) · Package: `com.spotify.bitchord`
- Build: `arm64-v8a` only, 16KB ELF/ZIP page-aligned, APK Signature v2 + v3
- Asset: `SpotifyBitChord-2.6.2_arm64-v8a.apk`
