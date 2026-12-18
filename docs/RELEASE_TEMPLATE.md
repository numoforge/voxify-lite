# GitHub Release format (template — not a real release)

## Tag and title

- Tag: `vX.Y.Z` (decision pending: first public release as `v1.2.4` to match
  the final development version, or restart public numbering at `v1.0.0` —
  see the pre-publication report for the trade-off)
- Title: `Voxify Lite vX.Y.Z`

## Release notes skeleton

```markdown
## Voxify Lite vX.Y.Z

<One-paragraph summary of this release.>

### Changes
- <Change 1>
- <Change 2>

### Download
- `Voxify.apk` — <size> bytes (<size> MiB), universal (arm64-v8a,
  armeabi-v7a, x86, x86_64), Android 8.0+ (minSdk 26)
- SHA-256: `<checksum>`

### Install / update
Download the APK, verify the SHA-256, and install. Updates install over
the previous public release without deleting app data.
<First public release only: development builds used a different signing
key, so uninstall the development build once before installing this.>

### Notes
Based on Blazify (Metrolist/InnerTune), GPL-3.0. Source code for this
release is the tagged tree in this repository.
```

## Worked example from real v1.2.4 data (illustrative only)

- Changes: search results fixed (chip-row fade no longer squeezes results
  to zero height); loading/empty/error states with retry; stale-result
  protection.
- APK: 7,733,912 bytes (7.37 MiB)
- SHA-256 of the development-signed v1.2.4 APK:
  `8826df7d7f60427f89409d8c1a7bbbcd3bff0a3c526053ea0e055653f3df55ff`
  (the public release APK will have a different checksum once signed with
  the release key; never reuse this value for a differently signed file.)
