# Source staging record — completed 2026-12-18

> Historical record. This document describes how the published source tree
> was prepared and verified before publication; paths below refer to the
> staging area used at that time.

The maintainer approved continuing publication preparation. The exact
committed final tree (v1.2.4, commit
`c4c446005fed73ace7f04182af4f16a53830ee3c`) was copied unchanged into
`source/` in this staging area with `git archive`. The original project and
the final APK were not modified.

- Tracked files copied: **1,176**
- SHA-256 comparison against the original tracked tree: **0 mismatches**
- Full per-file manifest: `docs/SOURCE_MANIFEST.sha256`
- `LICENSE` and `NOTICE` are byte-for-byte copies.

Excluded by construction (not tracked, not copied): `.git/`, `.gradle/`,
`.kotlin/`, all `build/` outputs, `local.properties` (absent), and
`app/persistent-debug.keystore` (present only in the original working tree,
never copied into staging, never to be published).

## Secret scan result (values never printed)

Scanned staging text files for private-key headers, GitHub/AWS tokens,
bearer literals, generic secret assignments, JWTs, URLs with credentials,
cookie literals, machine home paths, and proxy settings:

- No private keys, GitHub/AWS tokens, bearer literals, JWTs, credential
  URLs, cookie literals, or machine home paths found.
- **Reviewed:** Google-API-key-shaped literals exist in
  `app/src/main/kotlin/com/blazify/music/utils/potoken/PoTokenWebView.kt`
  (1) and `innertube/src/main/kotlin/com/blazify/innertube/InnerTube.kt`
  (2). These are upstream public client-key literals in the inherited code;
  they were left exactly as-is. The maintainer approved publishing as
  upstream, with the explanation in `SECURITY.md`, the narrow
  `.gitleaks.toml` allowlist, and the full audit in
  `docs/API_KEY_AUDIT.md`. Their values are intentionally not reproduced
  here.
- Signing references in `app/build.gradle.kts` read credentials from
  local properties/environment; no password values are in the tree.
- `LITE_PLAN.md` mentions the local build proxy setup (no credential
  values). It is an internal development record and is **not** on the
  publish-ready list.

## Excluded from the public repository (kept only in the exact staging copy)

- upstream `docs/` (website) — upstream Blazify marketing website (12 MB), including
  upstream screenshots/QR assets; not Voxify Lite documentation.
- upstream `fastlane/`, `website-i18n/` — upstream store/website
  metadata.
- `AUDIT_FINAL.md`, `LITE_PLAN.md` — internal development
  records.
- upstream `README.md`, `ROADMAP.md`, `MIGRATION.md`, `.github/` — upstream project documents, replaced in this repository by the Voxify Lite README/docs/templates.

After this staging step, the prepared tree was pushed to the maintainer's
private repository for review, and the signed release build was verified in
GitHub Actions on 18 December 2026 (run #3, 13m 58s, standard
GitHub-hosted `ubuntu-latest` runner, balanced CI memory, R8 active):
APK SHA-256
`66bb24a67deb173b97615f7fd9d3fb323e60e5262c76cd615e97b123b6f6356b`,
signing certificate fingerprint
`a05891f8e72399d1d5f2a1772f2e073f841d1bb3ec694cc115556ae61d01fc66`.
Actual RAM consumption during that build was not recorded and is not
measured. The final v1.2.4 application itself was not changed.
