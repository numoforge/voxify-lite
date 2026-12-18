# Attribution

## Upstream projects

Voxify Lite is a modified fork of **Blazify**
(https://github.com/rajendra7169/blazify), which is based on **Metrolist**
(https://github.com/MetrolistGroup/Metrolist), itself based on **InnerTune**.
All are licensed under the GNU General Public License v3.0.

Original copyright notices are preserved. The `LICENSE` and `NOTICE` files
from upstream ship unchanged, and the app’s About screen keeps a small
attribution line. Branding, interface, theming, feature trimming, cache and
power defaults, and the Lite identity are the Voxify Lite changes; see
`docs/CHANGES_FROM_BLAZIFY.md`.

## Dependencies

Direct dependencies are defined in `gradle/libs.versions.toml` and the
module build files (`app`, `innertube`, `lrclib`) in the staged source.
Repositories: Google Maven, Maven Central, and JitPack
(`settings.gradle.kts`).

| Component (version from catalog) | License |
|---|---|
| AndroidX / Jetpack Compose 1.11.2, Activity 1.13.0, Lifecycle 2.10.0, Material3 1.5.0-alpha20, AppCompat 1.7.1, Browser 1.10.0, DataStore 1.2.1, Palette 1.0.0, Hilt Navigation 1.3.0, Concurrent Futures 1.3.0 | Apache-2.0 |
| Media3/ExoPlayer 1.10.1 (exoplayer, session, HLS, OkHttp datasource) | Apache-2.0 |
| Room 2.8.4 | Apache-2.0 |
| Hilt 2.59.2 | Apache-2.0 |
| Ktor client 3.5.0 | Apache-2.0 |
| Kotlin 2.3.21 / KSP 2.3.6 / coroutines-guava 1.11.0 | Apache-2.0 |
| Guava 33.6.0-jre, ZXing core 3.5.3, Jsoup 1.22.2, Apache Commons Lang3 3.20.0, Coil 3.4.0, uCrop 2.2.11, compose-shimmer 1.4.0, reorderable 3.1.0, TinyPinyin 2.0.3.RELEASE, Timber 5.0.1 | Apache-2.0 |
| material-kolor 4.1.1 | MIT |
| org.json:json 20260522 | Public domain (JSON license) |
| BlazifyExtractor v1.0.0 (`com.github.rajendra7169`, via JitPack; NewPipe Extractor lineage) | GPL-3.0 (verified 18 Dec 2026 against the upstream repository, https://github.com/rajendra7169/BlazifyExtractor) |
| Kuromoji IPADIC 0.9.0 (`com.atilika.kuromoji:kuromoji-ipadic`) | Apache-2.0 (verified 18 Dec 2026 against Atilika, https://www.atilika.com/en/kuromoji/); the bundled IPADIC dictionary data carries its own upstream notice, which must be kept with any redistribution |
| Brotli dec 0.1.2 (`org.brotli:dec`) | MIT (verified 18 Dec 2026 against the Maven Central parent POM for 0.1.2, https://central.sonatype.com/artifact/org.brotli/parent/) |
| Test-only: JUnit 4.13.2 (EPL-1.0), Robolectric 4.14.1 (MIT), AndroidX Test Core 1.6.1 (Apache-2.0), Ktor mock 3.5.0 (Apache-2.0) | As noted |
| Build-only: AGP 9.2.1, desugar_jdk_libs_nio 2.1.5 | Apache-2.0 / GPL-2.0 with classpath exception (desugaring) |

Catalog entries for Cast/mediarouter remain in the version catalog, but the
Cast flavor and SDK were removed from the app; they are not app
dependencies of Voxify Lite. Removed during trimming: protobuf,
Last.fm, ShazamKit, Kugou, BetterLyrics, Paxsenix modules, and the Cast
SDK (`gms` flavor).

## Trademark note

“Voxify” is also used by other, unrelated music/audio apps. The maintainer
reviewed that conflict (see `docs/BRAND_REVIEW.md`) and decided to publish
as “Voxify Lite”, accepting the residual name risk rather than changing the
final application. This project is not affiliated with YouTube or Google.
