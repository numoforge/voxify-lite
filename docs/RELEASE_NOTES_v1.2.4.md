# Voxify Lite v1.2.4

First public release of Voxify Lite: a lightweight, dark-premium Android
music player with its own visual identity — pure-black surfaces, charcoal
cards, a purple/lavender accent, a floating dock, and a large transparent
"V" watermark on the greeting card.

## Highlights

- Music playback with background playback, lock-screen/media controls,
  Bluetooth headset support, and audio-focus handling
- Search for songs, artists, albums, and keywords, with loading, empty, and
  error states and a retry action (search results fixed in v1.2.4: a
  chip-row edge fade no longer squeezes the results area to zero height)
- Offline downloads and playback of downloaded tracks
- Playlists and collections, including liked songs
- Local Music: play audio files stored on the device
- Synchronized lyrics (three providers) and a basic equalizer
- Full queue management: play next, add to queue, drag to reorder, swipe to
  remove, shuffle, repeat one/all, persistent queue
- Settings for appearance, player, lyrics, streaming quality, downloads and
  storage, equalizer, privacy, account, and backup/restore

## Why "Lite"?

Small, light, stable, and comfortable — stability and core function win
over chasing the smallest possible size.

- **Measured size:** the final v1.2.4 development-signed APK measured
  7,733,912 bytes (7.37 MiB), universal across four ABIs. For comparison,
  the upstream Blazify code built as a release with the same configuration
  measured 16,073,808 bytes, and the official Blazify release is about
  17 MB. Comparisons are release-versus-release only.
- **Smaller caches by default:** song cache 256 MB and image cache 128 MB
  (down from 1,024 MB / 512 MB upstream). Offline downloads are stored
  separately and are not affected by the cache limits.
- **Removed, not hidden:** Wrapped/year video, lyric video, What's New,
  Festival, Blaze Together, song recognition, Last.fm/Discord/ListenBrainz,
  the in-app updater, music alarm, Cast flavors, extra player/mini-player
  designs, and most lyric providers were deleted from the code and the APK.
- **No unnecessary background work:** periodic polling for Discord
  presence, widgets, update checks, scrobbling, recognition, and alarms was
  removed. Power-friendly defaults include a pure-black theme, dynamic
  album color off, and heavy audio effects off by default.

Battery use was reported as normal by the maintainer on a physical device,
with no numeric measurement recorded, and RAM consumption has not been
measured. No numeric battery or RAM claims are made.

## Download

- APK asset: `Voxify-Lite-v1.2.4.apk` (universal: arm64-v8a, armeabi-v7a,
  x86, x86_64), Android 8.0+ (minSdk 26)
- Size note: the release-signed CI build was delivered as a workflow
  artifact zip of 7,246,943 bytes; that is the compressed artifact
  containing the APK, not the APK file size itself. The measured
  development-signed final APK was 7,733,912 bytes (7.37 MiB).
- SHA-256: `66bb24a67deb173b97615f7fd9d3fb323e60e5262c76cd615e97b123b6f6356b`
- Signing certificate SHA-256 fingerprint:
  `a05891f8e72399d1d5f2a1772f2e073f841d1bb3ec694cc115556ae61d01fc66`

## Install / update

1. Download the APK asset from this release.
2. Verify the SHA-256 checksum above.
3. Allow installation from your browser/file manager when Android asks,
   then install.

Public releases are signed with a dedicated Voxify release key. If you
previously installed a development build (signed with a different debug
key), uninstall it once before installing this release; app data from the
development build is removed. After that, updates signed with the same
release key install over the previous version without deleting app data.

## Languages

The app interface is available in English and Indonesian. Other interface
languages fall back to English. Music content language/region can be
adjusted in Settings.

## Attribution and license

Voxify Lite is a trimmed fork of Blazify, which is based on Metrolist and
InnerTune. Original copyright and attribution are preserved in `LICENSE`
and `NOTICE`, and the app keeps a small attribution line on its About
screen. This program is free software under the GNU General Public License
v3.0 (or any later version). Source code for this release is the tagged
tree in this repository.

## Honest limitations

- Voxify Lite is not an official Google or YouTube application and is not
  affiliated with Google or YouTube.
- Streaming depends on the upstream YouTube Music service, which can
  change or restrict access at any time; features may break without
  notice.
- Battery and RAM consumption have not been measured numerically.
