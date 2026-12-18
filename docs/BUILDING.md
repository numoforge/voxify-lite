# Building Voxify Lite

> Pre-publication staging. These instructions describe the final v1.2.4
> application as-is; building must not change the application.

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
could install over previous builds without deleting data. **Do not use a
debug key for public distribution.** The first public release must use a
dedicated Voxify release keystore; see `docs/SIGNING.md` for the plan,
backup guidance, and the one-time clean-reinstall consequence for anyone who
installed a development build.

Never commit a keystore, key password, or `keystore.properties` to Git. They
are covered by `.gitignore`.

## Reproducibility note

The published source must correspond exactly to the released APK. During
staging, a clean build from the staged source tree has **not** yet been
re-verified, because the final application must not be rebuilt or replaced
without the maintainer’s explicit approval. This verification is listed as
pending in the pre-publication report.
