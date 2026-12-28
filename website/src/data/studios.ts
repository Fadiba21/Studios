export interface ScreenshotItem {
  id: number;
  src: string;
  cat: "playback" | "social" | "dsp";
  num: string;
  title: string;
  desc: string;
}

export interface ReleaseInfo {
  tag: string;
  name: string;
  publishedAt: string;
  apkName: string;
  apkSizeMB: string;
  downloadUrl: string;
  htmlUrl: string;
  notes: string[];
}

export const STUDIO_FONTS = [
  { family: "'Bebas Neue', sans-serif", weight: "400", style: "normal", ls: "0.16em" },
  { family: "'Anton', sans-serif", weight: "400", style: "normal", ls: "0.1em" },
  { family: "'Rubik Glitch', system-ui", weight: "400", style: "normal", ls: "0.06em" },
  { family: "'Oswald', sans-serif", weight: "700", style: "normal", ls: "0.14em" },
  { family: "'Teko', sans-serif", weight: "700", style: "normal", ls: "0.16em" },
  { family: "'Permanent Marker', cursive", weight: "400", style: "normal", ls: "0.06em" },
  { family: "'Instrument Serif', Georgia, serif", weight: "400", style: "italic", ls: "0.08em" },
  { family: "'Syne', sans-serif", weight: "800", style: "normal", ls: "0.08em" },
] as const;

export const SCREENSHOTS: ScreenshotItem[] = [
  { id: 0, src: "/assets/ss_home_rewrap.jpg?v=263", cat: "playback", num: "01", title: "Home & Yearly Rewrap", desc: "Yearly Rewrap hero stack, Top Picks for You, and floating Liquid Glass mini player dock." },
  { id: 1, src: "/assets/ss_now_playing.jpg?v=263", cat: "playback", num: "02", title: "Full-Bleed Now Playing", desc: "Ambient blurred artwork canvas, synced live lyric preview, and clean iOS-inspired controls." },
  { id: 2, src: "/assets/ss_lock_screen.jpg?v=263", cat: "playback", num: "03", title: "Lock Screen Player", desc: "Full-screen lock screen playback card with glass clock layering and instant transport controls." },
  { id: 3, src: "/assets/ss_lock_lyrics.jpg?v=263", cat: "playback", num: "04", title: "Lock Screen Live Lyrics", desc: "Depth-of-field blurred synced lyrics right on the lock screen with progressive word highlights." },
  { id: 4, src: "/assets/ss_poster_style.jpg?v=263", cat: "playback", num: "05", title: "Poster Player Style", desc: "Curved live audio spectrum bar, editorial typography, and smooth progressive lyric sweep." },
  { id: 5, src: "/assets/ss_styles_selector.jpg?v=263", cat: "playback", num: "06", title: "Player Styles Selector", desc: "Live previews for Original, Turntable, iPod, Bedside, and Poster plus Lock Screen toggle." },
  { id: 6, src: "/assets/ss_synced_lyrics.jpg?v=263", cat: "playback", num: "07", title: "Live Synced Lyrics", desc: "Smooth progressive word sweep with depth-of-field blur across non-active lyric lines." },
  { id: 7, src: "/assets/ss_bedside.jpg?v=263", cat: "playback", num: "08", title: "Bedside Landscape Mode", desc: "Auto-landscape split view with full-screen artwork and low-res feathered blur lyrics pane." },
  { id: 8, src: "/assets/ss_lyrics_chords.jpg", cat: "playback", num: "09", title: "Live Lyrics & Inline Chords", desc: "Real-time chord progression strip with Capo & Diagrams synced above bold active lyrics." },
  { id: 9, src: "/assets/ss_audio_fx.jpg", cat: "dsp", num: "10", title: "Audio FX & 8D Spatial", desc: "Flat, Studio Warm, Concert Hall & 8D presets with live Reverb and 360° binaural orbit radar." },
  { id: 10, src: "/assets/ss_audio_lab.jpg", cat: "dsp", num: "11", title: "Audio Lab & Output Precision", desc: "Custom Equalizer, Loudness FX, Wi-Fi High quality, 5s Crossfade, and 48.0 kHz PCM telemetry." },
  { id: 11, src: "/assets/ss_song_poster.jpg", cat: "playback", num: "12", title: "Song Poster Studio", desc: "1:1 Square shareable posters with Orbit floating track cards, Shuffle Design, and custom photos." },
  { id: 12, src: "/assets/ss_explore.jpg", cat: "social", num: "13", title: "Explore Moods & Genres", desc: "Curated Chill, Commute, Focus, Gaming, and Sleep tiles above the translucent Liquid Glass dock." },
  { id: 13, src: "/assets/ss_speed_dial.jpg?v=263", cat: "social", num: "14", title: "Home Hero Discovery", desc: "Dynamic full-bleed hero artwork on Home with Liquid Glass search and one-tap playback." },
  { id: 14, src: "/assets/ss_listen_together.jpg?v=263", cat: "social", num: "15", title: "Listen Together Hub", desc: "Synced live listening rooms, active listener count, quick join codes, and Public Chat tab." },
  { id: 15, src: "/assets/ss_public_chat.jpg", cat: "social", num: "16", title: "Live Global Public Chat", desc: "Real-time community Public Chat with live online counter embedded right on the Home feed." },
  { id: 16, src: "/assets/ss_liked_playlist.jpg", cat: "playback", num: "17", title: "Liked Music & Playlists", desc: "Auto playlists with dynamic artwork tint, track duration overview, and one-tap Make Poster." },
  { id: 17, src: "/assets/ss_settings_bento.jpg?v=263", cat: "dsp", num: "18", title: "Settings Bento Grid", desc: "Mochy-inspired Bento cards with shared-element morphs and your live Time Leaderboard member card." },
  { id: 18, src: "/assets/ss_mod_studio.jpg", cat: "dsp", num: "19", title: "Mod Studio — Lyrics Engine", desc: "Auvalys inline chord toggle, Active Line alignment (Top/Balanced/Center), and typography sliders." },
  { id: 19, src: "/assets/ss_appearance.jpg", cat: "dsp", num: "20", title: "Appearance & Identity", desc: "Switch App Style between Studios, Spotify, SoundCloud, and Apple Music with Light/Dark themes." },
];

export const FALLBACK_RELEASES: ReleaseInfo[] = [
  {
    tag: "v2.6.2",
    name: "Studios v2.6.2",
    publishedAt: "2026-12-28T03:20:00Z",
    apkName: "SpotifyBitChord-2.6.2_arm64-v8a.apk",
    apkSizeMB: "76.2 MB",
    downloadUrl: "https://github.com/Fadiba21/Studios/releases/download/v2.6.2/SpotifyBitChord-2.6.2_arm64-v8a.apk",
    htmlUrl: "https://github.com/Fadiba21/Studios/releases/tag/v2.6.2",
    notes: [
      "Dynamic Liquid Glass 1-line lyrics pill: adapts to dots/short/long lyrics and auto-hides on pause or inside player",
      "60fps smooth floating lyrics with Original-style feathered sweep and vocal-synced horizontal scroll",
      "Karaoke Rust DSP port (26 units), Liquid Glass 3-dots Karaoke menu, and half-song-then-full preloading",
      "Turntable swipe crash fix, Bento Settings morphs, Lock Screen player, single-dot Listen Together, and EN/ID polish",
    ],
  },
];

export const SOCIAL_LINKS = {
  github: "https://github.com/Fadiba21/Studios",
  instagram: "https://instagram.com/f2iba_21",
  telegram: "https://t.me/FeyiShi",
} as const;
