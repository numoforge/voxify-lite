# Contributing to Voxify Lite

Thank you for your interest. Voxify Lite’s priorities are stability, core
function, lightness, and battery-friendliness — in that order. A change
that makes the app heavier or less stable needs a strong justification.

## Before you start

- Search existing issues first; open an issue before large changes.
- Keep changes focused. Do not bundle redesigns with bug fixes.
- Core features must not be removed or degraded to shrink the APK:
  playback, search, offline downloads, playlists, Local Music, synchronized
  lyrics, equalizer, background playback, and queue management.
- Removed features stay removed; do not re-add heavy background polling,
  trackers, or bundled extras without discussion.
- Preserve upstream copyright and attribution. Contributions are accepted
  under the project license, GPL-3.0.

## Development

- JDK 21, Android SDK platform 37. Build with
  `./gradlew :app:assembleFossRelease` (see `docs/BUILDING.md`).
- Never commit keystores, passwords, API keys, or `local.properties`.
- Test on a real device when your change affects playback, downloads,
  Local Music, search, or layout; say plainly what you did and did not test.
- Screenshots in pull requests must be real device screenshots, labelled as
  such; renders must be labelled as renders.

## Pull requests

Describe the problem, the change, and how you verified it. Include the APK
size before/after if your change could affect it (release builds only).
