# Phase 2C dependency compatibility

The comparison starts from Phase 2B checkpoint `2bd9811`. The chosen versions form a bounded upgrade from that baseline and preserve Android API 21. Versions in the old column come from the Gradle declarations or the resolved Phase 2B debug runtime classpath.

| Component | Phase 2B version | Selected Phase 2C version | Compatibility evidence |
|---|---|---|---|
| Gradle wrapper | 8.0 | 8.9 | AGP 8.7 requires Gradle 8.9. Pin the official binary checksum. [AGP 8.7 release notes](https://developer.android.com/build/releases/agp-8-7-0-release-notes) · [Gradle checksums](https://gradle.org/release-checksums/) |
| Android Gradle Plugin | 8.1.4 | 8.7.2 | Supports JDK 17, SDK 35 and Build Tools 34.0.0. The Kotlin 2.1.21 support range ends at AGP 8.7.2. [Kotlin Gradle compatibility](https://kotlinlang.org/docs/gradle-configure-project.html) · [AGP Kotlin bytecode support](https://developer.android.com/build/kotlin-support) |
| Android Lint toolchain | AGP default (8.1.4) | 8.8.2 | Pin the stable lint version using Android's documented override while retaining AGP 8.7.2. [Compose Runtime release notes](https://developer.android.com/jetpack/androidx/releases/compose-runtime#1.9.0) |
| Kotlin Gradle plugin and standard library | 1.9.20 | 2.1.21 | Gradle 8.9 and AGP 8.7.2 are in the supported ranges. Use typed compiler options with JVM 1.8. [Kotlin compatibility](https://kotlinlang.org/docs/gradle-configure-project.html) |
| Compose compiler | 1.5.4 | 2.1.21 | Kotlin 2.x supplies the Compose compiler through the same-version Gradle plugin. [Compose compiler setup](https://developer.android.com/develop/ui/compose/setup-compose-dependencies-and-compiler) |
| KSP | 1.9.20-1.0.14 | 2.1.21-2.0.1 | Matching Kotlin release, with KSP2. [KSP release](https://github.com/google/ksp/releases/tag/2.1.21-2.0.1) |
| Hilt plugin, runtime and compiler | 2.48.1 | 2.56.2 | Align all three components. Upgrade alongside Kotlin and KSP because Hilt processes Kotlin metadata in the build. [Dagger release](https://github.com/google/dagger/releases/tag/dagger-2.56.2) · [Dagger KSP support](https://dagger.dev/dev-guide/ksp.html) |
| Compose runtime, UI, Foundation, Animation, Material 2, tooling and UI testing | 1.5.4 | 1.8.2 via BOM 2025.05.01 | The published BOM supplies the version across library, test and tooling configurations. Keep the Material 2 screen APIs. Material 3 has no direct dependency. [Compose BOM mapping](https://developer.android.com/develop/ui/compose/bom/bom-mapping) |
| Navigation Compose | 2.7.5 | 2.9.0 | The 2.8.9 trial bundled lint checks rejected by AGP 8.7. The existing string routes remain in use. [Navigation releases](https://developer.android.com/jetpack/androidx/releases/navigation) · [Navigation lint matrix](https://googlesamples.github.io/android-custom-lint-rules/checks/androidx_navigation_navigation-runtime.md.html) |
| Lifecycle Runtime KTX | 2.6.2 | 2.8.7 declared, 2.9.0 resolved | Navigation 2.9.0 raises the Lifecycle runtime. Keep existing ViewModel scopes and lifecycle entry points. [Lifecycle releases](https://developer.android.com/jetpack/androidx/releases/lifecycle) |
| Activity Compose | 1.8.1 | 1.10.1 | Stable Activity 1.x on the SDK 35 build. [Activity releases](https://developer.android.com/jetpack/androidx/releases/activity) |
| Core KTX | 1.12.0 | 1.15.0 | SDK 35-era AndroidX Core. Keep target SDK 34 and min SDK 21. [Core releases](https://developer.android.com/jetpack/androidx/releases/core) |
| AndroidX Hilt Navigation Compose | 1.1.0 | 1.2.0 | Keep the current `hiltViewModel` API and package. [AndroidX Hilt releases](https://developer.android.com/jetpack/androidx/releases/hilt) |
| Room runtime and compiler | 2.6.0 | 2.7.2 | Room 2.7 requires Kotlin 2.0+ and recommends KSP2. Preserve entities, DAOs and migration. Check schema identity across builds and rerun the device tests. [Room releases](https://developer.android.com/jetpack/androidx/releases/room) |
| Room KTX | 2.6.0 | Merged into Room Runtime 2.7.2 | Remove the empty standalone artifact after its APIs moved to Runtime. [Room 2.7 release notes](https://developer.android.com/jetpack/androidx/releases/room#2.7.0) |
| Preferences DataStore | 1.0.0 | 1.1.7 | Keep the same delegate and preferences file name. This patch includes the 1.1.6 metadata repair and 1.1.7 Android shrinker rules. [DataStore releases](https://developer.android.com/jetpack/androidx/releases/datastore) |
| Retrofit and Gson converter | 2.9.0 | 2.11.0 | Stable Retrofit 2.x. The route snapshot and real request serialization tests gate this change. [Retrofit changelog](https://square.github.io/retrofit/changelog/) |
| OkHttp | 4.10.0 | 4.12.0 | Keep OkHttp 4 and its Android API 21 support. [OkHttp 4.x changelog](https://square.github.io/okhttp/changelogs/changelog_4x/) |
| Gson | 2.9.1 | 2.11.0 | Stable Gson 2.x with the same converter options. Verify DTO fields, nullability and error handling with the wire suite. [Gson release](https://github.com/google/gson/releases/tag/gson-parent-2.11.0) |
| Paging Compose | 3.3.0-alpha02 | 3.3.6 | Stable continuation of the current Paging line. [Paging releases](https://developer.android.com/jetpack/androidx/releases/paging) |
| Coil Compose | 2.0.0-rc01 | 2.7.0 | Stable Coil 2 keeps the existing artifact, package and OkHttp image loading. [Coil changelog](https://coil-kt.github.io/coil/changelog/) |
| Coroutines Android and test | 1.7.3 resolved runtime and declared test | 1.10.2 | Use one version across runtime and deterministic JVM tests. [Coroutines release](https://github.com/Kotlin/kotlinx.coroutines/releases/tag/1.10.2) |
| JUnit | 4.13.2 | 4.13.2 | Retain JUnit 4 for the existing runner and assertions. [JUnit 4 releases](https://github.com/junit-team/junit4/releases) |
| Mockito Kotlin | 5.1.0 | 5.4.0 | Keep existing JVM 1.8 test compilation and run mocks on JDK 17. [Mockito Kotlin releases](https://github.com/mockito/mockito-kotlin/releases) |
| AndroidX Test JUnit and Espresso | 1.1.5 and 3.5.1 | 1.2.1 and 3.6.1 | Stable pair for the existing AndroidJUnitRunner. Compose test artifacts follow the BOM. [AndroidX Test releases](https://developer.android.com/jetpack/androidx/releases/test) |
| Extended Material icons | 1.5.4 | 1.7.8 via Compose BOM | Preserve the existing Material 2 icons and align the artifact with the published BOM constraint. |
| Accompanist pager and indicators | 0.29.0-alpha | Retain existing pin if compatible | Existing UI relies on this API. A pager migration needs interaction coverage on configured screens. [Accompanist pager migration](https://google.github.io/accompanist/pager/) |
| Accompanist SwipeRefresh and System UI Controller | 0.27.0 and 0.28.0 | Retain existing pins if compatible | Screen behavior and status-bar handling are existing UI responsibilities. |
| Lottie Compose and Vico Compose | 5.2.0 and 1.13.0 | Retain existing pins if compatible | Keep animation and chart behavior outside this dependency tranche. |

Use JDK 17 to run Gradle. Keep Java source and bytecode at 1.8 and Kotlin bytecode at JVM 1.8. Raise only compile SDK from 34 to 35 for the AndroidX tranche. Target SDK 34, min SDK 21 and explicit Build Tools 34.0.0 remain the platform baseline. The project has no core-library desugaring dependency. The existing Google Maven CDN option and Groovy scripts remain the repository and build entry points.

The highest migration risks are Kotlin 2 source and metadata checks, KSP processor compatibility, Compose binary compatibility for the retained UI libraries, and changes to Room generation or Gson serialization. Validate each stage with debug assembly, lint, all 17 JVM tests and all six Android tests.

Stage A includes the Room upgrade because Room 2.6.0 failed inside its KSP query processor with `unexpected jvm signature V` under KSP2. It also brings forward the Compose BOM and compile SDK 35 because the Compose 1.5.4 `AutoboxingStateCreation` lint detector crashed under the new lint frontend. Compose 1.8 supports AGP/Lint 8.6.0 and later. [Compose lint compatibility](https://developer.android.com/develop/ui/compose/tooling/lint)

Stage B exposed a binary incompatibility in the Lifecycle 2.9.0 `NullSafeMutableLiveData` detector with AGP 8.7.2's default lint frontend. The `android.experimental.lint.version` override selects the stable lint tool shipped with AGP 8.8.2 and emits an experimental-option notice during Gradle configuration. Lint runs all checks through the override. Activity Compose 1.10.1 also reports `ContextCastToActivity`, so the language setting now obtains its host through `LocalActivity` for the same activity restart. [Lifecycle lint compatibility note](https://developer.android.com/jetpack/androidx/releases/lifecycle#2.9.0-rc01) · [Activity Compose release notes](https://developer.android.com/jetpack/androidx/releases/activity#1.10.0)

The Windows scratch experiment with build outputs on D: and sources on C: failed during KSP path relativization. Run KSP with build outputs on the same logical drive as the checkout. The resumed verification used the repository's normal build directory after disk space became available again.

The CDN intermittently returned HTTP 404 for the published `androidx.graphics:graphics-path:1.0.1` coordinate. Verification used the same POM, Gradle module metadata and AAR downloaded over HTTPS from the official CDN, with the AAR checked against the SHA-256 from the module metadata. A temporary init script exposed only that coordinate to Gradle. Repository settings and production dependency versions were unaffected.

Gradle may report an SDK XML version warning when the installed SDK metadata is newer than its parser. This occurred during the Windows runs with SDK 35. The DataStore 1.1.5 trial failed to resolve Kotlin extensions such as `edit` and `stringPreferencesKey` due to incomplete upstream metadata. Stage C selects 1.1.7, which includes the metadata and shrinker fixes. [DataStore issue](https://issuetracker.google.com/issues/413061399) · [DataStore releases](https://developer.android.com/jetpack/androidx/releases/datastore#1.1.7)

DataStore contributes `libdatastore_shared_counter.so`. Debug packaging can include the library as supplied when symbol stripping is unavailable. Inspection of the Stage C APK confirmed the library was packaged for four ABIs, with 16 KiB ELF load segment alignment in each. Device verification ran on Android 13.

## Verification by stage

| Stage | Debug assembly | JVM tests | Pixel 6a API 33 | Lint |
|---|---|---|---|---|
| Phase 2B checkpoint `2bd9811` | Passed | 17 passed | 6 passed | 0 errors, 130 warnings, 6 informational |
| A, toolchain and coupled processors/Compose `ff2a715` | Passed | 17 passed | 6 passed | 0 errors, 140 warnings, 6 informational |
| B, Compose and AndroidX `0ca09a1` | Passed | 17 passed | 6 passed | 0 errors, 140 warnings, 6 informational |
| C, infrastructure `a15a5a5` | Passed | 17 passed | 6 passed | 0 errors, 140 warnings, 6 informational |
| D, test dependencies and Gradle cleanup `f9a59e1` | Passed | 17 passed | 6 passed | 0 errors, 140 warnings, 6 informational |

Stage A added nine `ConfigurationScreenWidthHeight` reports for existing window measurements and one `DefaultLocale` report in `ProductDetailHeaderSection.kt`. Kotlin also reports deprecation of direction-specific Material icons. These require UI and localization review. The warning and informational counts stayed the same in B through D. Stage D restores the default fatal-on-error policy for debug lint and keeps the existing release lint setting.

Each accepted stage ran Gradle `--version`, `help`, `:app:assembleDebug`, `:app:testDebugUnitTest --rerun`, `:app:lintDebug` and `:app:connectedDebugAndroidTest` on Windows with JDK 17.0.14 and the Google CDN option. Final XML results recorded zero test failures, errors or skips. The resolved test graphs confirmed Lifecycle 2.9.0, Coroutines 1.10.2, Mockito Kotlin 5.4.0, AndroidX Test JUnit 1.2.1, Espresso 3.6.1 and Compose UI testing 1.8.2. The connected graph resolves AndroidX Test Runner 1.6.1.

The 29-route Retrofit snapshot and wire assertions match Phase 2B. The AES known-answer check and both Room device checks passed. Room version 2 kept schema identity `32b8ebf70965e6a728c82d488805a965`, and the 1→2 migration reopened the synthetic persisted rows. APK metadata confirmed compile SDK 35, min SDK 21 and target SDK 34. Verification used blank configuration and isolated fixtures. Configured storefront navigation, encrypted DataStore reopen across processes, live backend behavior and payment reconciliation remain open integration checks.
