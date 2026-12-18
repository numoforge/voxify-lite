# Changes from Blazify to Voxify Lite

Base: Blazify v9.21.0. License and attribution are preserved (GPL-3.0,
`LICENSE` and `NOTICE` unchanged, attribution line kept on the About
screen). The internal namespace remains `com.blazify.music`; the
application ID is `id.voxify.app`.

## Identity and interface

- Rebranded to Voxify Lite: name, purple “V” icon, Dark Premium theme
  (black `#0A0A0C`, charcoal `#17171C`, purple `#8B5CF6`, lavender
  `#C4B5FD`), About/account surfaces under the Voxify brand.
- Own layout identity: floating dock navigation, capsule mini player,
  bento Home/Library, large transparent “V” watermark behind the greeting
  card, one premium full-player and mini-player design.
- Language lists deliberately left unchanged by the maintainer’s decision,
  even though translation resources were reduced to Indonesian and
  English/default.

## Removed completely

Wrapped/year video, lyric video, What’s New, Festival, Blaze Together
(including protobuf), song recognition (+ module, widget, microphone
permission), Last.fm/Discord/ListenBrainz, in-app updater, music alarm,
`gms`/`izzy` flavors including Cast SDK, six extra player designs, three
extra mini-player designs, Kugou/BetterLyrics/Paxsenix/LyricsPlus lyric
providers, Android Auto UI, and 63 translation languages.

Core-bound exceptions that remain are listed in `docs/FEATURES.md`.

## Defaults and behavior

- Song cache 256 MB, image cache 128 MB by default (from 1,024/512 MB),
  with a one-time migration for existing installs.
- Pure-black theme, dynamic album color off, heavy audio effects off by
  default, downloads Wi-Fi-only by default, balanced streaming quality.
- Search hardening: explicit loading state, 30-second total timeout with a
  clear error and retry, stale-result protection, and a layout fix so
  results are never squeezed to zero height.

## Result

Final v1.2.4 APK: 7,733,912 bytes (7.37 MiB), versus 16,073,808 bytes for
the upstream code built as a release with the same configuration.
