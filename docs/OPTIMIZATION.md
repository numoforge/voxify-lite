# Optimization record

All numbers below are measured, release-versus-release, from the project
audit. No battery or RAM figures are claimed, because they have not been
measured on a physical device.

## APK size

| Build | Size |
|---|---|
| Blazify upstream code, foss release, same configuration | 16,073,808 bytes |
| Voxify Lite v1.0.0 clean release | 7,901,151 bytes (7.53 MiB), −50.8% |
| Voxify Lite v1.2.4 final release | **7,733,912 bytes (7.37 MiB)** |

The official Blazify v9.21.0 release is about 17 MB. A debug build is never
compared against a release build.

Where the space went (v1.0.0 audit, compressed): `resources.arsc` shrank
from about 6.34 MB to about 305 KB after removing 63 languages; dex from
about 7.52 MB to about 6.43 MB; resources from about 1.29 MB to about
581 KB; native libraries unchanged at 73,584 bytes. The APK stays universal
across four ABIs because an arm64-only build would save only about 55 KB
while reducing compatibility.

Kotlin code went from 718 files upstream (all modules) to 502 files /
132,299 lines (`app` + `innertube` + `lrclib`) at audit time.

## Cache

- Song cache default: 1,024 MB → **256 MB**
- Image cache default: 512 MB → **128 MB**
- Least-recently-used eviction; caches cannot grow without bound.
- A one-time migration moved existing installs that still held the old
  defaults to the new limits, without touching manual choices.
- Offline downloads live in a separate cache and are unaffected.
- Cache sizes remain adjustable in Settings.

## Background work and defaults

Removed periodic background work: Discord presence polling, widget
updates, update checks, scrobbling, Blaze Together, song recognition, and
music alarm. Remaining foreground services are playback and downloads.

Power-friendly defaults: pure-black theme (OLED), dynamic album color off,
normalization/crossfade/spatial/glow off by default, downloads on Wi-Fi
only by default, balanced (AUTO) streaming quality, three lyric providers.

Streaming still uses battery and data; the goal is removing the extra drain
from side features. Battery use was reported as normal by the maintainer without a numeric
measurement, and RAM consumption has not been measured — see
`docs/TESTING.md`. No numeric battery or RAM claim is made.
