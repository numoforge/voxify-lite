# Architecture

Voxify Lite keeps the upstream Blazify architecture and trims it; it is not
a rewrite. The internal code namespace remains `com.blazify.music`, and the
application ID is `id.voxify.app`.

## Modules

From `settings.gradle.kts`, the published project contains three modules:

- `:app` — the Android application: UI (Jetpack Compose), playback service,
  downloads, database, settings, lyrics, equalizer, Local Music.
- `:innertube` — the YouTube Music client used for search, browse, and
  playback data.
- `:lrclib` — one of the remaining synchronized-lyrics providers.

Upstream modules for Last.fm, song recognition (ShazamKit), and the Kugou,
BetterLyrics, and Paxsenix lyric providers were removed, together with the
Blaze Together protobuf code.

## Main areas in `:app`

- `playback` — `MusicService` (foreground service, media session,
  notifications, audio focus), download service, and queue management.
  Background playback and the queue are core features and were not trimmed.
- `ui/screens` — Home, Search, Library, playlists, artist, and album.
- `ui/player` — one premium full-player design and one mini player
  (six other player designs and three mini-player designs were removed).
- `ui/screens/settings` — settings, with entries for removed features
  deleted so there are no dead menus.
- `lyrics` — synchronized lyrics with three providers.
- `eq` — basic equalizer.
- Local Music scans device audio through MediaStore
  (`READ_MEDIA_AUDIO`).

## Known core-bound exceptions

A few small pieces remain because core playback depends on them; they are
reported honestly rather than claimed as removed:

- Android Auto media-session callback plumbing (its UI/settings were
  removed).
- A no-op Cast stub in the foss flavor (no Cast SDK in the APK).
- The `com.blazify.music` code namespace.
- `WAKE_LOCK`, required for streaming with the screen off.

## Identity

Dark Premium theme: background `#0A0A0C`, charcoal surfaces `#17171C`,
purple accent `#8B5CF6`, lavender highlight `#C4B5FD`. Floating dock
navigation, capsule mini player, bento-style Home/Library, and a large
transparent “V” watermark behind the greeting card.
