# Phase 2B testing strategy

Phase 2B starts from the verified Phase 2A checkpoint `b077124`. The suite protects Android behavior during dependency, architecture and UI work. It uses JUnit, Mockito, coroutine test, Room and Compose test APIs. Phase 2B carried forward the Phase 2A production tree, schema, runtime dependencies and Google Maven CDN option.

## Contract and fixture design

- The [checked-in Retrofit snapshot](../app/src/test/resources/retrofit-contract.txt) records all 27 storefront and two payment declarations across the nine current service interfaces. The JVM test compares method and path, ordered query names and types, body DTOs, response generics and query-encoding annotations. Review snapshot changes against the [backend contract](BACKEND_CONTRACT.md). When a new interface is introduced, add it to the service inventory in the test. The snapshot describes the client declarations only.
- Wire tests use the production Retrofit, Gson and OkHttp configuration. A test interceptor returns synthetic responses and records actual serialized OkHttp requests. It terminates the chain before any socket opens, with a failing DNS resolver as a second safeguard. Assertions cover actual JSON POST bodies, content type, storefront headers, gateway header exclusion, token placement, representative query encoding and response fields. The client declares JSON bodies for writes and query parameters for reads. The fixture suite has no form-encoded endpoint.
- Repository and ViewModel tests use synthetic sessions and deterministic dispatchers. The session test uses shared in-memory preferences to exercise the actual ViewModel and logout action. It covers session key mapping and reads from a second ViewModel. The Android AES test covers encryption format independently using an independently calculated known vector and Android Base64. Full encrypted DataStore reopen across processes requires additional coverage.
- Device tests use an in-memory Room database for basket operations and a uniquely named disposable database in the target app sandbox for migration. The fixture is reconstructed from the historical version 1 cart entity. Room applies the real 1→2 migration, validates the resulting schema and reopens the persisted rows. The test creates and removes only its own synthetic database.
- Startup and callback tests use an existing Android 13 AVD with a blank-config app. They verify the startup message through Compose, recreation and routing by callback scheme and host. Tests stop before checkout navigation can perform network work. Receiving a callback demonstrates routing only. Payment success, cancel, malformed authority, replay and transaction binding require dedicated follow-up.

## Running the suite

Use the JDK 17 and Android SDK setup in the [build baseline](BUILD_BASELINE.md). Use a checkout with the client values blank in the ignored properties file and environment. Attach only the authorized emulator before the connected task.

```powershell
.\gradlew.bat --console=plain -PuseGoogleDownloadCdn=true :app:assembleDebug :app:testDebugUnitTest :app:lintDebug
.\gradlew.bat --console=plain -PuseGoogleDownloadCdn=true :app:connectedDebugAndroidTest
```

JVM results are in `app/build/test-results/testDebugUnitTest`, device results in `app/build/outputs/androidTest-results/connected`, and lint results in `app/build/reports`. Use the default Google Maven endpoint on networks where it works. Keep test diagnostics free of real tokens, addresses, passwords, keys and payment identifiers.

## Verified results

The Phase 2B Windows verification used JDK 17.0.14, Gradle 8.0, AGP 8.1.4 and cached dependencies with the CDN option. Debug assembly passed. XML reports recorded **17 JVM and six instrumented tests passed**, with zero failures, errors or skips. The device was the Pixel 6a Android 13 AVD. Lint reported zero errors, 130 warnings and six informational findings. A bounded emulator Logcat sample contained zero occurrences of the synthetic password, session, merchant or authority markers. The Phase 2A production sources, build scripts and database schema matched the Phase 2B checkpoint.

For later runs, use the toolchain in the [current build baseline](BUILD_BASELINE.md). The [Phase 2C matrix](DEPENDENCY_COMPATIBILITY_MATRIX.md#verification-by-stage) records reruns of the same suite after each dependency tranche.

## Defects and risks to address separately

- `BaseApiResponse` maps HTTP success and a decoded envelope to success without consulting the envelope's `success` field. The suite verifies HTTP rejection and malformed JSON without endorsing that behavior. Broad exception handling also catches cancellation internally. The ViewModel cancellation check protects the observable loading and response state.
- Before Phase 2D the exported callback checked only scheme and host. The confirmation screen read `Authority` from the returned URI, ignored `Status` and could turn an absent query value into the string `"null"`. That flow lacked a tracked pending transaction. Phase 2D replaces it with the checks below. The tests verify routing only and make no verification requests.
- Product color selection is UI state. The cart inserts using the product ID alone and has no persisted variant identifier. An empty non-null image list can throw at `imageSlider?.get(0)`. These cases need product decisions and targeted tests before redesign.
- Cart totals are `Long` values, while `DigitHelper.digitBySeparator` parses the display value with `Integer.valueOf`. Values above the 32-bit integer range can fail during rendering. The tests protect arithmetic for supported inputs without making that display failure a regression requirement.
- Request-body logging was removed in Phase 1. Sampled startup Logcat and the isolated transport checks are limited observations. Some profile UI error branches still log response-derived messages, so credential leakage through live server errors cannot be ruled out. Keep the existing fixed-IV AES compatibility tests while treating storage hardening and sanitized error logging as separate work.

See the [test matrix](REGRESSION_TEST_MATRIX.md) for priorities, coverage and gaps. Configured navigation and live read-only integration tests require authorized storefront settings and an authorized backend environment. Real orders and payments are outside this baseline.

## Phase 2D additions

The existing fixture suite remains the baseline. Critical correctness tests cover callback parsing and pending-state matching, authoritative response handling, network failure, large integer amounts, overflow, Toman-to-Rial conversion, image-free cart insertion and WebView input validation. The storage test reopens an isolated encrypted Preferences DataStore across independent store scopes and tests removal. The callback Activity test asserts intent sanitization and blank-config startup. See [security remediation](SECURITY_REMEDIATION.md).

## Phase 3 additions

Repository fixtures assert classified errors and propagated cancellation. Catalog state tests cover replacing keyed requests. The session suite uses the production SessionStore with in-memory preferences. Checkout tests assert the selected address, a stable submitted monetary snapshot and one submission. Route fixtures cover argument encoding and validation, and an isolated Compose graph verifies restoring top-level tab state without using network services.

## Design system UI verification

Design-system Compose tests use the current instrumentation runner and blank client configuration. The debug showcase supplies synthetic, in-memory examples for deliberate emulator inspection. See [visual verification](VISUAL_VERIFICATION.md) for capture commands, scope and release isolation.

## Phase 5E

Authentication renderer tests exercise identifier and password validation, IME actions, RTL password visibility and sanitized error retry. The ViewModel test covers duplicate submit and cancellation on identifier edit. See [authentication redesign](AUTHENTICATION_REDESIGN.md).
