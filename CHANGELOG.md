# Changelog

Development history of Voxify Lite. Versions before the first public
release were development builds signed with a persistent debug key.

## v1.2.5 — 18 December 2026

- About page description and attribution now follow the app language
  (English / Indonesian) instead of always showing Indonesian.
- "Report a problem" issue tracker now opens the Voxify Lite repository
  (numoforge/voxify-lite) instead of the upstream Blazify repository.

## v1.2.4 — 18 December 2026

- Fixed search results being squeezed to zero height by the chip-row edge
  fade (results, loading, and error states were all invisible).
- Search hardening: explicit loading, 30-second timeout with error + retry,
  stale-result protection, login-aware search requests.
- APK: 7,733,912 bytes. Search proven on the maintainer’s device.

## v1.2.3 — 18 December 2026

- Search failures no longer fail silently: error message, retry, and
  automatic session renewal before giving up. (Superseded by v1.2.4’s root
  cause fix.)

## v1.2.2 — 18 December 2026

- Floating dock given safe spacing above the Android system navigation bar
  (gesture and three-button navigation).
- Library cards: full descriptions, icon no longer overlaps text.

## v1.2.1 — 18 December 2026

- Home refinement: balanced bento cards, large transparent “V” watermark
  behind the greeting card, compact Mood & Genre, slimmer dock.

## v1.2.0 — 17 December 2026

- Floating Dock Bento interface applied across the app; own visual identity
  distinct from upstream.

## v1.1.1 — 17 December 2026

- One-time cache migration so existing installs actually move to the
  256 MB song / 128 MB image cache limits.

## v1.1.0 — 17 December 2026

- Editorial Minimalist redesign (later replaced by v1.2.0) and lighter
  cache defaults.

## v1.0.3 / v1.0.2 / v1.0.1 — 17 December 2026

- Theme-preview navigation fixes; full Voxify branding on user-visible
  surfaces with GPL attribution preserved; language lists left unchanged.

## v1.0.0 — 17 December 2026

- First Lite release after the Final Quality Audit: clean release build,
  7,901,151 bytes versus 16,073,808 bytes for upstream code built the same
  way. Features removed completely, core features preserved, cache and
  power defaults set.
