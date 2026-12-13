# Android build baseline

This guide covers the current checkout on `refactor/modernization`. Phase 2A historical evidence starts from Phase 1 checkpoint `40dcff9`, based on upstream `f2bf493`.

## Local requirements

| Component | Baseline |
|---|---|
| Gradle JVM | JDK 17. Verified on Windows with JetBrains Runtime 17.0.14. |
| Wrapper and Android plugin | Gradle 8.9 and Android Gradle Plugin 8.7.2. The checked-in wrapper pins the official binary checksum. |
| Android Lint | 8.8.2 through the project property. This aligns the lint frontend with Lifecycle 2.9 checks. |
| Android SDK | Platform 35 and Build Tools 34.0.0. The app targets API 34 and supports API 21 and above. Install Platform Tools for `adb` and an Android 21 or newer emulator image for device checks. |
| Compiler | Kotlin and Compose compiler plugin 2.1.21, with KSP2 2.1.21-2.0.1. The app produces JVM 1.8 bytecode. |
| Repositories | Google Maven, Gradle Plugin Portal and Maven Central. Use the Google download CDN option below if direct Google Maven access fails. |

AGP 8.7 requires JDK 17 and Gradle 8.9 or later. Select JDK 17 as the Gradle JDK in Android Studio even when the IDE itself runs on a newer Java version. [AGP 8.7 compatibility](https://developer.android.com/build/releases/agp-8-7-0-release-notes) · [Gradle Java compatibility](https://docs.gradle.org/current/userguide/compatibility.html)

Set `JAVA_HOME` and `ANDROID_HOME` in the PowerShell session that runs the wrapper. Android Studio can also create the ignored `local.properties` with `sdk.dir`. `GRADLE_USER_HOME` is optional and should be a writable per-user or per-build directory. Avoid placing these paths into committed Gradle properties.

```powershell
$env:JAVA_HOME = 'C:/path/to/jdk-17'
$env:ANDROID_HOME = Join-Path $env:LOCALAPPDATA 'Android/Sdk'
.\gradlew.bat --version
.\gradlew.bat --console=plain help
.\gradlew.bat --console=plain :app:assembleDebug
.\gradlew.bat --console=plain :app:testDebugUnitTest
.\gradlew.bat --console=plain :app:lintDebug
```

The debug APK is written to `app/build/outputs/apk/debug/app-debug.apk`. Unit-test XML and HTML reports are under `app/build/test-results/testDebugUnitTest/` and `app/build/reports/tests/testDebugUnitTest/`. Android lint reports are under `app/build/reports/`. The debug lint task fails when it finds errors. Inspect the report for remaining warnings and informational findings.

## Google Maven recovery

On this machine, the default Java 25 caused Gradle 8.0 to fail with unsupported class-file major version 69. Using JDK 17 fixed the JVM error. Gradle then received HTTP 404 from the configured Google Maven endpoint for the AGP 8.1.4 plugin marker. Direct requests with Windows TLS verification enabled returned the same status on IPv4 and IPv6 for the AGP POM and Google's Maven index. The official Maven alias redirected to the same endpoint. DNS resolved, Maven Central and the Gradle Plugin Portal were reachable, and no configured WinHTTP/WinINET proxy, Gradle init script or user Gradle properties override was found. A Gradle retry with `--refresh-dependencies --info` reproduced the repository error.

The Google download CDN served the same AGP coordinate. The opt-in Gradle property uses `https://redirector.gvt1.com/edgedl/android/maven2/` for the required Google-hosted groups in plugin and library resolution. The default continues to use `google()`. TLS and certificate validation stay enabled. [Android repository configuration](https://developer.android.com/build/remote-repositories) · [Google download host documentation](https://support.google.com/chrome/a/answer/6334001)

```powershell
.\gradlew.bat --console=plain -PuseGoogleDownloadCdn=true help
.\gradlew.bat --console=plain -PuseGoogleDownloadCdn=true :app:assembleDebug :app:testDebugUnitTest :app:lintDebug
.\gradlew.bat --console=plain -PuseGoogleDownloadCdn=true :app:connectedDebugAndroidTest
```

In Phase 2A, AGP 8.1.4 defaulted to missing Build Tools 33.0.1 and SDK download manifests returned HTTP 404. Phase 2A selected Build Tools 34.0.0 alongside Platform 34. The current compile platform is 35. The Maven CDN property applies to Gradle dependencies, while the Android SDK is provisioned separately.

Keep KSP build outputs on the same logical drive as the checkout on Windows. The [compatibility matrix](DEPENDENCY_COMPATIBILITY_MATRIX.md#verification-by-stage) records Phase 2C test results and the temporary recovery used for an intermittent Google CDN artifact failure.

## Build and runtime configuration

The debug build and JVM tests can use an empty client configuration. To exercise storefront navigation and the real backend, obtain authorized values privately and copy [the example](../key.properties.example) to ignored root `key.properties`. Environment variables take precedence.

| Property | Environment variable | Purpose |
|---|---|---|
| `X_API_KEY` | `DIGIKALA_X_API_KEY` | Existing storefront API key. |
| `KEY` | `DIGIKALA_KEY` | Existing AES key required to read persisted preferences. |
| `IV` | `DIGIKALA_IV` | Existing AES initialization vector required to read persisted preferences. |
| `ZARINPAL_MERCHANT_ID` | `DIGIKALA_ZARINPAL_MERCHANT_ID` | Existing payment merchant identifier. |

Missing storefront settings show a localized configuration message before preferences, session refresh or navigation initialize. Debug builds use standard Android debug signing. Release signing can be configured independently with the four `RELEASE_*` entries, as documented in [AGENTS.md](../AGENTS.md#local-setup-and-verification).

## Historical Phase 2A unit test recovery

JUnit remains at 4.13.2. Test-only Mockito Kotlin 5.1.0 supports the existing mocks, including suspended calls. Test-only coroutines-test 1.7.3 lets `ProfileViewModelTest` substitute the main dispatcher and advance queued work. The test suspends the repository call to observe loading before completing it and asserting the emitted result and cleared indicator. The ViewModel now clears its login loading flag when that call finishes. The repository tests supply the full login DTO, check the actual synthetic HTTP error from Retrofit 2.9.0 and cover a simulated connection failure. Production dependency versions and the Retrofit request remain unchanged. [Coroutine test utilities](https://kotlinlang.org/api/kotlinx.coroutines/kotlinx-coroutines-test/) · [Retrofit response implementation](https://github.com/square/retrofit/blob/2.9.0/retrofit/src/main/java/retrofit2/Response.java)

The first unit-test compile after dependency recovery rejected inlining Mockito Kotlin's JVM 11 helpers into JVM 1.8 test classes. The tests now call the regular Mockito mock and stubbing APIs, with Mockito Kotlin's non-inline suspend answer where needed. The test runner executes on JDK 17 and app and test compilation keep their existing JVM 1.8 target.

## Device smoke procedure

Select an authorized emulator from `adb devices`, replace the emulator serial below if needed and use a debug APK built with blank configuration for the missing-configuration check.

```powershell
$adb = Join-Path $env:ANDROID_HOME 'platform-tools/adb.exe'
& $adb devices
& $adb -s emulator-5554 install -r app/build/outputs/apk/debug/app-debug.apk
& $adb -s emulator-5554 shell am start -W -n ir.truelearn.digikala/.MainActivity
& $adb -s emulator-5554 shell pidof ir.truelearn.digikala
```

Verify the localized configuration message and check app-scoped Logcat for a launch failure or sensitive logging. Run storefront navigation and live read-only checks only with authorized configuration and an authorized backend environment. Purchase and payment calls are outside this smoke check.

## Verification results

Verified on Windows on 2026-12-11 using JDK 17.0.14, Gradle 8.0, AGP 8.1.4 and the Google CDN property.

| Check | Result |
|---|---|
| `gradlew.bat --version` | Gradle 8.0 launched on JDK 17.0.14. |
| `help` | Passed after the Google Maven endpoint change. |
| `:app:assembleDebug` | Passed. Generated `app/build/outputs/apk/debug/app-debug.apk` (20,093,747 bytes). |
| `:app:testDebugUnitTest` | Passed. Five tests across three suites, with zero failures, errors or skips. This includes successful login, HTTP error and simulated connection failure at the repository, plus ViewModel loading and result assertions. |
| `:app:lintDebug` | Passed. The XML report records zero errors, 130 warnings and six informational findings. Most warnings are drawable placement and unused attributes or resources. |
| Device smoke | Installed and cold-launched the blank-configuration APK on the Pixel 6a Android 13 AVD. Verified the localized message in the UI hierarchy and the running process. Sampled app Logcat and the crash buffer contained no detected crash, credential or payment patterns. |
| Backend and persistence | Compared 86 integration, payment, storage and manifest files against Phase 1. All 27 storefront and two payment routes, DTOs, headers, encryption and Room definitions match. The activity's payment callback handler also matches. |

The AVD needed software graphics with Vulkan disabled after its default graphics startup failed. The smoke check used `-gpu swiftshader_indirect -feature -Vulkan`. In a restricted Windows shell, setting `ANDROID_USER_HOME` to the actual user `.android` directory avoids ADB trying to write at the drive root.

## Historical Phase 2A verification limits

Local compile, APK assembly, JVM tests and lint are ready for Phase 2B. Configured storefront navigation and live read-only API testing require authorized storefront values and an authorized backend environment. Payment and instrumentation suites remain outside the observed results.

## Phase 2B verification

Phase 2A is checkpointed locally as `b077124`. Phase 2B verified debug assembly, 17 JVM tests and six Android 13 instrumented tests with the original toolchain. Lint reported zero errors, 130 warnings and six informational findings. The [testing strategy](TESTING_STRATEGY.md) records the commands, coverage and report locations. The Phase 2A table above is the historical build baseline.

## Phase 2C verification

The final Windows run passed `help`, debug assembly and strict debug lint on Gradle 8.9 and JDK 17.0.14. All 17 JVM tests and six instrumentation tests on Pixel 6a Android 13 passed with zero failures, errors or skips. Debug lint reported zero errors, 140 warnings and six informational findings. The 29-route Retrofit snapshot, AES vector and Room version 2 identity matched Phase 2B, and the Room 1→2 migration test passed. See the [dependency matrix](DEPENDENCY_COMPATIBILITY_MATRIX.md#verification-by-stage) for the stage checkpoints, warning deltas and integration verification limits.

## Phase 2D verification

The Windows checkout began with about 7.9 GiB free on C: and 25.5 GiB on D:. After verification C: had about 9.5 GiB free and D: still had 25.5 GiB. Gradle used the existing per-user cache and the normal C: project outputs. The D: scratch cache and output configuration were unused. KSP sources and generated output remained on the same drive. JDK 17.0.14, SDK Platform 35, Build Tools 34.0.0, Gradle 8.9 and AGP 8.7.2 match Phase 2C.

The final run used the existing opt-in Google CDN flag with `--offline --no-daemon --console=plain --max-workers=4 --continue`, and the previously prepared temporary init script for the verified `androidx.graphics:graphics-path:1.0.1` artifact. The standard online commands remain in [Google Maven recovery](#google-maven-recovery). Offline mode requires a populated cache. No repository configuration changed.

| Check | Result |
|---|---|
| Wrapper version, `help`, `:app:assembleDebug` | All passed. |
| `:app:testDebugUnitTest --rerun` | 28 passed, including the 17 Phase 2B JVM tests. Zero failures, errors or skips. |
| `:app:connectedDebugAndroidTest` | Nine passed on the Pixel 6a Android 13 AVD, including the six previous device tests. Zero failures, errors or skips. |
| `:app:lintDebug` | Zero errors, 139 warnings and six informational findings. The implicit product-rating locale warning was removed. |
| Backend and persistence | The Retrofit snapshot, interfaces and AES source compare byte-for-byte against Phase 2C. Isolated wire serialization, AES vectors and Room migration 1→2 passed. Room version 2 retained identity `32b8ebf70965e6a728c82d488805a965`. |
| Logcat | A bounded sample after the final run returned zero matches for the tested synthetic credential or crash markers. The application displayed its missing-configuration startup screen. |

The initial device test launch/cleanup failed because ActivityScenario used the mutated callback Intent as a lifecycle identity filter. The final fixture launches the plain activity, dispatches the new Intent explicitly and restores the harness launch Intent. The final verification exercised the fixed fixture. Live storefront and gateway transactions remain outside this run.

## Phase 3 verification

Phase 3 used JDK 17.0.14, Gradle 8.9, AGP 8.7.2, compile SDK 35, target SDK 34 and the existing min SDK 21. The effective Lifecycle version remained 2.9.0. Its Compose runtime was declared directly to use lifecycle-aware collection. The checkout and build outputs used C: with the existing Gradle cache and verified temporary Google artifact init script. At the final check C: had about 8.5 GiB and D: had 25.5 GiB free. The run used `--offline --no-daemon --console=plain --max-workers=4 --continue`, with the existing Google Maven CDN option and blank client settings.

| Check | Result |
|---|---|
| Gradle wrapper version, `help`, `:app:assembleDebug` | Passed |
| `:app:testDebugUnitTest --rerun` | 36 passed |
| `:app:connectedDebugAndroidTest` | Ten passed on Pixel 6a Android 13 |
| `:app:lintDebug` | Zero errors, 140 warnings and four informational findings |
| Compatibility | The Retrofit snapshot, interfaces, DTOs, AES, DataStore, manifest and backup rules match Phase 2D. Runtime request serialization, AES vectors and Room migration 1→2 passed. Room version 2 kept identity `32b8ebf70965e6a728c82d488805a965`. |

No final test failed or was skipped. The sign-in flow now changes screen from session state, and lint reports the former sign-in success toast string as unused. Two autoboxing informational findings disappeared. The other warning categories remain as before.

The verified blank-configuration APK was installed on the isolated emulator and the accessible startup view was captured under `app/build/outputs/visual-baseline/phase3-startup.png`. A separately constructed Compose test graph verifies top-level tab restoration. Configured storefront screenshots, live API calls, order creation and gateway behavior were outside the verified scope.

## Phase 4 visual verification

Use the existing Gradle wrapper, JDK 17 and blank client configuration to build the design showcase. See [visual verification](VISUAL_VERIFICATION.md) for verified build tasks, local output and the unsigned release checks.
