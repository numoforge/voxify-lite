# GitHub Release format

## Tag and title

- Tag: `vX.Y.Z` (the first public release is `v1.2.4`, matching the final
  development version)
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

## v1.2.4 release data (verified 18 December 2026)

- Changes: search results fixed (chip-row fade no longer squeezes results
  to zero height); loading/empty/error states with retry; stale-result
  protection.
- Development-signed final APK measured 7,733,912 bytes (7.37 MiB). The
  release-signed CI build (workflow run #3, 13m 58s, standard
  GitHub-hosted `ubuntu-latest` runner, Gradle heap 4 GB / Kotlin daemon
  heap 2 GB / parallel off / maximum 2 workers, R8 active) was delivered
  as a workflow artifact zip of 7,246,943 bytes; that is the compressed
  artifact size, not the APK file size itself. Actual RAM consumption
  during the build was not recorded and is not measured.
- SHA-256 of the release-signed v1.2.4 APK:
  `66bb24a67deb173b97615f7fd9d3fb323e60e5262c76cd615e97b123b6f6356b`
- Signing certificate SHA-256 fingerprint:
  `a05891f8e72399d1d5f2a1772f2e073f841d1bb3ec694cc115556ae61d01fc66`
- Never reuse a checksum from a differently signed file.
