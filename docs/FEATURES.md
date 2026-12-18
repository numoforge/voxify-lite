# Features

## Kept (core)

- Playback, including background playback, lock-screen/media controls,
  Bluetooth headset support, and audio focus
- Search (songs, artists, albums, keywords) with loading, empty, and error
  states plus retry; stale results cannot overwrite newer ones
- Offline downloads and playback of downloaded tracks
- Playlists and collections, liked songs
- Local Music (device audio via MediaStore)
- Synchronized lyrics, reduced to three providers
- Basic equalizer
- Queue management: play next, add to queue, drag reorder, swipe remove,
  shuffle, repeat one/all, persistent queue
- Settings: appearance/theme, player, lyrics, streaming quality, downloads
  and storage, equalizer, privacy, account, backup/restore, About

## Removed completely (code and APK, not just hidden)

- Wrapped / year video
- Lyric video
- What’s New
- Festival
- Blaze Together, including its protobuf code
- Song recognition, its module, widget, and microphone permission
- Last.fm, Discord, ListenBrainz integrations
- In-app updater
- Music alarm
- `gms` and `izzy` flavors, including the Cast SDK
- Six extra player designs and three extra mini-player designs
- Kugou, BetterLyrics, Paxsenix, and LyricsPlus lyric providers
- Android Auto UI
- Translation resources other than Indonesian and English/default
  (the in-app language lists were deliberately left unchanged by the
  maintainer’s decision)

## Core-bound exceptions (still present, honestly reported)

- Android Auto media-session callback plumbing
- No-op Cast stub without the Cast SDK
- Internal `com.blazify.music` namespace
- `WAKE_LOCK` permission for screen-off streaming
