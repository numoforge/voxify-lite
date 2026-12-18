# Testing and audit status

Honest status: what was measured, what was checked statically, and what is
still unproven. Nothing here is invented.

## Measured

- Clean release builds succeed (`assembleFossRelease`, R8 + resource
  shrinking). `lintVital` was excluded during development builds because
  lint dependencies could not be downloaded through the build machine’s
  proxy; this limitation is recorded, not hidden.
- Final v1.2.4 APK: 7,733,912 bytes, `id.voxify.app`, versionCode 11,
  minSdk 26, targetSdk 36, signature scheme v2 verified, universal 4 ABIs.
- Permissions and foreground services audited from the final APK: playback
  and download services only; no microphone, boot receiver, exact-alarm, or
  install-packages permission.
- Search: request/response and parser verified against the real backend for
  multiple queries (artist, title, album, keyword), including filters and
  continuation; loading/empty/error states rendered from the real
  components. **Search results were then proven on the maintainer’s phone**
  with v1.2.4 (device screenshot showing top result and songs with covers).

## Proven on the maintainer's device (18 December 2026)

- Core features tested on the maintainer's phone with v1.2.4: no
  shortcomings found.
- Local Music: works on device.
- Battery: reported normal in the maintainer's use. No numeric
  measurement was recorded, so no battery percentage claim is made.

## Checked statically (code paths intact)

- Local Music (MediaStore scan, `READ_MEDIA_AUDIO`, playback handling)
- Background playback and lock-screen controls (media foreground service,
  media session, notifications)
- Bluetooth headset and audio focus handling
- Offline downloads (download service, separate download cache)
- Queue management (play next, add, reorder, swipe remove, shuffle, repeat)
- Settings routes (appearance, player, lyrics, privacy, storage, equalizer)

## Not yet proven / not measured

- RAM consumption: **not measured**. Battery was reported normal by the
  maintainer without a recorded percentage, so no numeric battery claim
  is made. For a numeric figure: play music for about one hour with the
  screen off, then read Android’s per-app battery usage; optionally
  `adb shell dumpsys meminfo id.voxify.app`.
- Unit tests and lint: not fully run during development because test/lint
  dependencies could not be downloaded through the build machine’s proxy.
  One pre-existing broken test (`LetterboxTest`) was temporarily set aside
  during render checks and restored unchanged.
- Source build validation (18 December 2026): an offline
  `:app:compileFossReleaseKotlin` check on a separate copy of the source
  tree succeeded (5m 17s). The full signed release build was then verified
  in GitHub Actions: run #3 on 18 December 2026 succeeded in 13m 58s on a
  standard GitHub-hosted `ubuntu-latest` runner, using balanced CI memory
  settings (Gradle heap 4 GB, Kotlin daemon heap 2 GB, parallel execution
  off, maximum 2 workers) with R8 minification active. The resulting APK
  SHA-256 is
  `66bb24a67deb173b97615f7fd9d3fb323e60e5262c76cd615e97b123b6f6356b`,
  and its signing certificate SHA-256 fingerprint is
  `a05891f8e72399d1d5f2a1772f2e073f841d1bb3ec694cc115556ae61d01fc66`,
  matching the maintainer's release keystore. Actual RAM consumption
  during the CI build was not recorded and is therefore not measured; no
  numeric RAM claim is made. The CI artifact zip containing the APK was
  7,246,943 bytes (compressed artifact size, not the APK file size).

## Maintainer device checklist (run 18 December 2026, no shortcomings found)

These checks can only be proven on a physical Android device. Record the
device model, Android version, app version, network, and result for each.

1. Search: search an artist, a song title, and an album; open a result and
   play it; open the artist and album pages. (Search results already proven
   on device with v1.2.4; playback from results still to record.)
2. Streaming: play a song end to end on Wi-Fi and on mobile data.
3. Background playback: start playback, turn the screen off for 10 minutes,
   confirm playback continues without interruption.
4. Lock screen: pause, resume, and skip from the lock-screen/media controls.
5. Bluetooth: connect a headset, play, pause from the headset, disconnect
   and confirm playback pauses (audio focus).
6. Queue: play next, add to queue, drag to reorder, swipe to remove,
   shuffle, repeat one/all; kill and reopen the app and confirm the queue
   is restored.
7. Lyrics: open synchronized lyrics for a playing song and confirm the
   active line follows playback.
8. Equalizer: open the equalizer, change a preset/band, confirm an audible
   change and no crash.
9. Offline download: download one song on Wi-Fi, enable airplane mode,
   play the downloaded song.
10. Local Music: open Local Music, confirm device audio files are listed,
    and play one.
11. Battery: note the battery percentage, play music for about one hour
    with the screen off, then record Android's per-app battery usage for
    Voxify Lite and the percentage drop. No battery claim is made before
    this measurement exists.
