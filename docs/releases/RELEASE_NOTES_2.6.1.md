# Studios v2.6.1 (`versionCode 261`)

## Highlights
- **Mochy Player Styles Overhaul**: 5 curated styles (`Original`, `Turntable`, `iPod`, `Bedside`, `Poster`) with `Original` as the default, live scaled previews in the `Styles` selector (`[♪ | 🔒]` toggle), and inactive style culling for lighter playback.
- **Depth-of-Field Blurred & Progressive Lyrics**: Quantized `DECAL` `RenderEffect` blur (`mochyLyricBlurEffect`) across `MochyLyricsSheetOverlay`, `BedsideLyricsTilePage`, and `Poster` line transitions, complete with progressive active-line sweep, soft glow halo, breathing interlude dots, smooth recenter scrolling, and a `Next Song` queue card.
- **Bedside Landscape & Seamless Blur Blend**: Selecting `Bedside` launches directly into landscape mode (`SENSOR_LANDSCAPE`) and restores orientation on exit. Artwork stretches full-screen behind both panes with a low-resolution Rust-blurred right/bottom overlay feathered seamlessly across the middle divider.
- **Timeline Scrubbing Fixes**: Upgraded `Poster` (`CoverRing`), `Turntable` (arm/arc/vinyl), `Bedside`, and `iPod` scrubbers to `PointerEventPass.Initial` with wider touch zones and gesture exclusion so scrubbing no longer fights sheet dismiss or horizontal swipe gestures.
- **Liquid Glass 3-Dots Menu**: Replaced alternate-style floating circle menus with a unified `iosMenuPanel` Liquid Glass popover powered by zero-idle-cost `SnapshotBackdrop` (captures on open and releases immediately on close).
- **Smooth Return to Home & Light Selector Preload**: Tuned Liquid Glass re-enable timing (`0.4s`) on player dismiss and staged `beyondViewportPageCount` preload (`0 -> 1` after `180ms`) inside the style selector.
- **Studios Rebrand**: Updated visible UI branding (`Studios Live`, `STUDIOS` style badges, and `Pictures/STUDIOS` / `Movies/STUDIOS` export labels) without changing package names, server URLs, or preference keys.
- **Time Leaderboard (GitHub-Backed & Email-Keyed)**: Counts real listening time only while signed in and actively playing (`player.isPlaying`), keyed by SHA-256 hash of normalized YouTube Music email (no plaintext emails or write tokens in the APK/repo) and persisted via the website API to `.studios-data/leaderboard/<month>.json`.
- **Listen Together Routing**: Connected Settings `Listen Together` directly to the live rooms experience.

## Packaging
- Version bumped from 2.6.0 (`versionCode 260`) to 2.6.1 (`versionCode 261`) across app, bundled Wear OS app, Rust DSP crate, website, and docs.
- Package ID: `com.spotify.bitchord` (signed with repository release keystore).
- Release APK: 64-bit `arm64-v8a` only, 16KB page-aligned, APK Signature Scheme v2 + v3.
- Asset: `SpotifyBitChord-2.6.1_arm64-v8a.apk`
