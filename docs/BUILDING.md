# Building Voxify Lite

> These instructions describe the final v1.2.4 application as-is.

## Requirements

- JDK 21 (the project targets Java/Kotlin 21)
- Android SDK with platform 37 and build-tools 37.0.0
- Android Gradle Plugin 9.2.1, Kotlin 2.3.21
- compileSdk 37, minSdk 26, targetSdk 36

## Build the release APK

```bash
./gradlew :app:assembleFossRelease
```

The `foss` flavor is the only flavor in Voxify Lite (the upstream `gms` and
`izzy` flavors, including Cast, were removed). Release builds use R8
minification and resource shrinking.

## Signing

Development builds were signed with a persistent local debug key so updates
could install over previous builds without deleting data. Public releases
are signed with a dedicated Voxify release keystore through GitHub Actions
secrets; see `docs/SIGNING.md` for the certificate fingerprint, backup
guidance, and the one-time clean-reinstall consequence for anyone who
installed a development build. **Do not use a debug key for public
distribution.**

Never commit a keystore, key password, or `keystore.properties` to Git. They
are covered by `.gitignore`.

## Reproducibility note

The published source corresponds to the released APK. On 18 December 2026,
the release workflow (run #3) built and signed the APK successfully from
this source tree in 13m 58s on a standard GitHub-hosted `ubuntu-latest`
runner. The CI build used balanced memory settings for that runner
(Gradle heap 4 GB, Kotlin daemon heap 2 GB, parallel execution off,
maximum 2 workers) with R8 minification active; those settings live in the
workflow only and do not change the application. Actual RAM consumption
during the build was not recorded, so it is reported as not measured.

- Release APK SHA-256:
  `66bb24a67deb173b97615f7fd9d3fb323e60e5262c76cd615e97b123b6f6356b`
- Signing certificate SHA-256 fingerprint:
  `a05891f8e72399d1d5f2a1772f2e073f841d1bb3ec694cc115556ae61d01fc66`
