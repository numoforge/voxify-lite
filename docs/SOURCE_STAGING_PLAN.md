# Source staging — completed 2026-12-18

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
- **Review before publication:** Google-API-key-shaped literals exist in
  `source/app/src/main/kotlin/com/blazify/music/utils/potoken/PoTokenWebView.kt`
  (1) and `source/innertube/src/main/kotlin/com/blazify/innertube/InnerTube.kt`
  (2). These are upstream client-key literals in the inherited code; they
  were left exactly as-is and must be reviewed by the maintainer before
  publication. Their values are intentionally not reproduced here.
- Signing references in `source/app/build.gradle.kts` read credentials from
  local properties/environment; no password values are in the tree.
- `source/LITE_PLAN.md` mentions the local build proxy setup (no credential
  values). It is an internal development record and is **not** on the
  publish-ready list.

## Not on the publish-ready list (kept in the exact copy, excluded from the
## proposed public repository)

- `source/docs/` — upstream Blazify marketing website (12 MB), including
  upstream screenshots/QR assets; not Voxify Lite documentation.
- `source/fastlane/`, `source/website-i18n/` — upstream store/website
  metadata.
- `source/AUDIT_FINAL.md`, `source/LITE_PLAN.md` — internal development
  records.
- `source/README.md`, `source/ROADMAP.md`, `source/MIGRATION.md`,
  `source/.github/` — upstream project documents, replaced in the proposed
  repository by the Voxify Lite README/docs/templates in this staging root.

Nothing has been uploaded or published. A verification build from staging
was not run, because the final APK must not be rebuilt or replaced without
separate maintainer approval.
