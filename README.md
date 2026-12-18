# Voxify Lite

<p align="center">
  <img src="assets/logo.png" alt="Voxify Lite logo" width="160">
</p>

<p align="center"><strong>A lightweight, dark-premium Android music player.</strong></p>


> **Latest release: v1.2.5.** The signed release APK is available from
> [GitHub Releases](https://github.com/numoforge/voxify-lite/releases).

<p align="center">
  <a href="https://github.com/numoforge/voxify-lite/releases/latest">
    <img src="assets/download-android.png" alt="Download for Android" width="260">
  </a>
</p>

Voxify Lite is a trimmed fork of
[Blazify](https://github.com/rajendra7169/blazify) (itself based on Metrolist
and InnerTune), rebuilt with its own visual identity: pure-black surfaces,
charcoal cards, and a purple/lavender accent, with a floating dock and a
large transparent “V” watermark on the greeting card.

## Screenshots

| Home | Search | Yours |
|---|---|---|
| ![Home](screenshots/home.png) | ![Search](screenshots/search.png) | ![Yours](screenshots/yours.png) |

| Library | Full Player | Settings |
|---|---|---|
| ![Library](screenshots/library.png) | ![Full Player](screenshots/player.png) | ![Settings](screenshots/settings.png) |

Screenshot provenance is tracked in
[`screenshots/README.md`](screenshots/README.md).

## Features

- Music playback with background playback, lock-screen/media controls,
  Bluetooth headset support, and audio-focus handling
- Search for songs, artists, albums, and keywords, with loading, empty, and
  error states and a retry action
- Offline downloads and playback of downloaded tracks
- Playlists and collections, including liked songs
- Local Music: play audio files stored on the device
- Synchronized lyrics (reduced to three providers)
- Basic equalizer
- Full queue management: play next, add to queue, drag to reorder, swipe to
  remove, shuffle, repeat one/all, persistent queue
- Settings for appearance, player, lyrics, streaming quality, downloads and
  storage, equalizer, privacy, account, and backup/restore

See [`docs/FEATURES.md`](docs/FEATURES.md) for the full list and for what was
removed.

## Why “Lite”?

The goal is small, light, stable, and comfortable — in that order of
protection: stability and core function win over chasing the smallest
possible size.

- **Measured APK size:** the final v1.2.4 development-signed APK measured
  **7,733,912 bytes (7.37 MiB)**, universal across four ABIs. The
  release-signed CI build was delivered as a workflow artifact zip of
  7,246,943 bytes; that figure is the compressed artifact containing the
  APK, not the APK file size itself. For comparison, the upstream
  Blazify code built as a release with the same configuration measured
  16,073,808 bytes, and the official Blazify v9.21.0 release is about 17 MB.
  Comparisons are release-versus-release only.
- **Smaller caches by default:** song cache 256 MB and image cache 128 MB
  (down from 1,024 MB / 512 MB upstream), with automatic eviction of the
  least recently used items. Offline downloads are stored separately and are
  not affected by the cache limits.
- **Removed, not hidden:** Wrapped/year video, lyric video, What’s New,
  Festival, Blaze Together, song recognition, Last.fm/Discord/ListenBrainz,
  the in-app updater, music alarm, Cast flavors, extra player/mini-player
  designs, and most lyric providers were deleted from the code and the APK.
  Translation resources were reduced to Indonesian and English/default.
- **No unnecessary background work:** periodic polling for Discord presence,
  widgets, update checks, scrobbling, recognition, and alarms was removed.
  Power-friendly defaults include a pure-black theme, dynamic album color
  off, and heavy audio effects off by default.

Battery use was reported as normal by the maintainer on a physical device,
with no numeric measurement recorded, and RAM consumption has **not** been
measured. This project therefore makes no numeric battery or RAM claims. See
[`docs/TESTING.md`](docs/TESTING.md).

## Installation

Install from [**GitHub Releases**](https://github.com/numoforge/voxify-lite/releases):

1. Open the repository’s **Releases** page.
2. Download the APK asset from the latest release.
3. Verify the SHA-256 checksum listed in the release notes.
4. Allow installation from your browser/file manager when Android asks, then
   install. Updates install over the previous version without deleting app
   data, as long as they are signed with the same release key.

> Public releases are signed with a dedicated Voxify release key, not the
> persistent debug key used during development. Anyone who installed a
> development build must uninstall it once before installing the public
> release; after that, updates signed with the same release key install in
> place. See
> [`docs/SIGNING.md`](docs/SIGNING.md).

## Building from source

Requirements: JDK 21 and the Android SDK (compile SDK 37, min SDK 26,
target SDK 36). The project uses AGP 9.2.1 and Kotlin 2.3.21.

```bash
./gradlew :app:assembleFossRelease
```

Full instructions, including signing configuration, are in
[`docs/BUILDING.md`](docs/BUILDING.md). Architecture notes are in
[`docs/ARCHITECTURE.md`](docs/ARCHITECTURE.md), and the optimization record
is in [`docs/OPTIMIZATION.md`](docs/OPTIMIZATION.md).

## Attribution and license

Voxify Lite is based on Blazify, which is based on Metrolist and InnerTune.
Original copyright and attribution are preserved in `LICENSE` and `NOTICE`,
and the app keeps a small attribution line on its About screen.

This program is free software: you can redistribute it and/or modify it
under the terms of the **GNU General Public License v3.0** as published by
the Free Software Foundation, either version 3 of the License, or (at your
option) any later version. See [`LICENSE`](LICENSE) for the full text and
[`docs/ATTRIBUTION.md`](docs/ATTRIBUTION.md) for third-party credits.

Voxify Lite is not affiliated with YouTube or Google. Streaming availability
depends on the upstream service and can change at any time.

## Feedback

Found a bug, have an idea, or just want to say hello? Send feedback by
email to [genduck@astermail.org](mailto:genduck@astermail.org?subject=Voxify%20Lite%20feedback),
or open an issue in this repository.

