# Project audit

Phase 1 snapshot on 2026-12-11. The fresh clone used `origin/main` at `f2bf4936614865d4104f169dc84cd1b61f13a740`. The branch is `refactor/modernization`. The baseline has 106 commits, 330 tracked paths and 193 production Kotlin files. The audit covered the app module, resources and feature screens, data, dependency injection, navigation, tests, Postman and history affecting configuration and release artifacts. Findings about app behavior are based on source inspection.

## Architecture and feature coverage

| Area | Current implementation | Findings and direction |
|---|---|---|
| App shell and Compose | `MainActivity` hosts a Material 2 scaffold, theme, locale bootstrap and Navigation Compose graph. `ui/theme` defines spacing, typography, shapes and colors. `ui/components` provides shared loading, banner and icon components. | Reuse the theme and screen structure for the redesign. Localize hardcoded UI strings and audit RTL, contrast, semantics, font scaling and screen states. Locale setup and session initialization currently run from composition. |
| Home and catalog | `HomeScreen` composes sliders, banners, category cards and several product rails. `CategoryScreen` and `SubCategoryScreen` use server categories and Paging 3. | Consolidate recurring product cards and section loading states as their designs converge. `SearchBarSection` exposes the visual entry point without a catalog search endpoint in the current interfaces. Category paging chooses the endpoint by checking whether the route argument contains a digit. Use an explicit category type when those routes are migrated. |
| Product and comments | Product detail includes gallery, colors, specs, descriptions, similar products, price charts, local favorites and product/user comments. | `NavGraph` passes descriptions and serialized JSON for details, charts and orders. Route values containing reserved characters or large payloads need regression coverage. Pass identifiers and resolve the relevant state at the destination during migration. |
| Basket and favorites | `BasketRepository` uses Room for current and next carts and Retrofit for suggestions. Favorites use a Room DAO and a dedicated repository. | Room version 2 registers `MIGRATION_1_2` and disables schema export. Add migration fixtures and keep installed data accessible. `CartItem` is both a Room entity and an order wire model. Test serialized fields before splitting these roles. |
| Profile and session | Login and registration UI, profile, language and settings, account editing, addresses, favorites and order history. `AppConfig` and `DataStoreViewModel` populate process-wide state. | Composables and ViewModels mix `mutableStateOf`, public `MutableStateFlow` and global mutable user fields. Model one session state and expose read-only UI flows. Preserve the existing registration and login endpoint behavior. |
| Order and payment | `CheckoutScreen` creates an order after selecting shipping details. Dedicated Hilt ViewModels and a named Retrofit instance call the gateway. | Effects, callback state and cart updates are coupled to composition. Pending payment state is held in globals. Prefer lifecycle-aware state and observable confirmation outcomes before redesigning this flow. |
| Repositories and DI | Hilt supplies the application, activity, screen ViewModels, Room, DataStore and both Retrofit clients. Repositories call injected services or DAOs directly. | The boundaries are workable in one module. `BaseApiResponse` ignores the storefront `success` flag on HTTP success and catches broad exceptions, including cancellation. The gateway wrapper has a separate nullable/exception pattern. Characterize both before standardizing errors. |
| Navigation | `Screen`, `NavGraph`, `BottomNavigationBar` and the manifest callback define the entry points. | Main tabs navigate directly with string routes. Audit tab reselection, repeated destination entries, route encoding and back-stack restoration. Keep ViewModel scopes explicit. |

## Security findings

| Severity | Count | Phase 1 status |
|---|---:|---|
| High | 3 | Working-tree exposure reduced for signing, checked-in client configuration and sensitive logs. Residual risk requires follow-up. |
| Medium | 3 | Session storage and backup, payment callback processing and WebView boundaries are open. |

| Severity / confidence | Evidence | Risk and follow-up |
|---|---|---|
| High / high | Baseline `app/build.gradle` hardcodes release signing fields and a machine-specific keystore path. `key.jks` and signed APKs are in Git history. | Treat the signing credential as exposed. Identify whether the key was used for app signing or uploads before deciding on a Play signing-key upgrade, upload-key reset or other distribution-specific recovery. The current tree removes the material and accepts developer-managed signing settings. History and previously distributed APKs still exist. |
| High / high | Tracked `key.properties` supplies the storefront API key and AES parameters. The Postman collection repeats the API key. The gateway merchant identifier was a source literal. | Client values can be recovered from historical artifacts and from builds that contain them. The current tree externalizes the values and parameterizes Postman. Coordinate API key replacement and an installed-data migration before changing the AES parameters. Treat the merchant identifier as payment configuration, with provider secrets held outside the APK. |
| High / high | Baseline `NetworkModule` installs unrestricted OkHttp BODY logging. DataStore and checkout code also emit encrypted preferences and payment identifiers. | Headers, authentication bodies, address data and gateway replies could be recorded by the client. Phase 1 removes the body logger, callback URI, ciphertext, order ID and payment reference logs. Generic exception and server-message logs on individual screens still merit a review. |
| Medium / high | `AppConfig` and `DataStoreViewModel` persist the login password and token. `AES` uses CBC with a fixed, app-distributed IV and key, and both backup XML files have default rules with backup enabled. | The local data is weakly protected against someone who obtains the app and its stored preferences. Audit compatibility for device-bound key storage, backups and re-authentication. Preserve readable existing data via a tested migration. |
| Medium / high | The exported custom-scheme callback in `AndroidManifest.xml` and `MainActivity` checks scheme and host. `ConfirmPurchaseScreen` uses the returned authority and process globals. Browser launch, cart clearing and order confirmation run in the composable body. | Untrusted, repeated or stale callbacks need validation against a stored pending payment. Process death can lose the order context. Cart data can be cleared before order confirmation succeeds. Persist and validate pending payment state, ensure idempotent client effects and verify the backend's reconciliation guarantees. |
| Medium / high | `WebPageScreen` enables JavaScript for link content and reloads the URL in `AndroidView.update`. Storefront banners can supply URLs. | Apply a documented HTTPS destination policy, review redirects and use browser/custom tabs for general links where appropriate. Test all existing landing-page routes and loading states. |

Git history shows `key.properties` first added in `6ba2850` and the keystore and original release output introduced in `4abceec`. It also contains historical release APKs and IDE deployment selections. Phase 1 removes the tracked files from the current working tree, strips stale IDE preview paths and extends ignore rules. Any prior public copies remain outside this branch's working tree.

## Dependencies and build conventions

| Component | Baseline | Follow-up |
|---|---|---|
| Gradle / AGP | 8.0 / 8.1.4, SDK 34 for compile and target, min SDK 21, JVM bytecode target 1.8 | Pair the wrapper and AGP in a dedicated toolchain change. Use JDK 17 for this baseline and verify the minimum supported device when evaluating upgrades. Convert the deprecated `task clean(type: Delete)` declaration and legacy Gradle properties when touching those areas. [AGP compatibility](https://developer.android.com/build/releases/about-agp) |
| Kotlin / KSP / Compose | 1.9.20 / 1.9.20-1.0.14 / Compose UI and compiler 1.5.4 | Baseline compiler and Kotlin versions are compatible. Upgrade Kotlin, KSP and the Compose compiler together. Adopt a Compose BOM when aligning UI dependencies and migrate Material 2 screen by screen. [Compose compiler compatibility](https://developer.android.com/jetpack/androidx/releases/compose-kotlin) |
| Accompanist | SwipeRefresh 0.27.0, System UI Controller 0.28.0, Pager 0.29.0-alpha | Replace deprecated libraries with supported pull-to-refresh, edge-to-edge and Foundation Pager APIs while testing insets, RTL and indicator behavior. [Accompanist migration index](https://google.github.io/accompanist/) |
| Lifecycle / Navigation / Paging | 2.6.2 / 2.7.5 / 3.3.0-alpha02 | Move Paging off the alpha dependency after verifying end-of-list and retry behavior. Use lifecycle-aware collection for streams with active upstream work. [Android architecture recommendations](https://developer.android.com/topic/architecture/recommendations) |
| Coil / Lottie / Vico | 2.0.0-rc01 / 5.2.0 / 1.13.0 | Replace the Coil release candidate with a compatible stable line and check image sizing/caches. Verify animation and chart behavior before upgrading. |
| Retrofit / OkHttp / Gson | 2.9.0 / 4.10.0 via logging interceptor / 2.9.1 | Phase 1 declares the same OkHttp core version directly. Resolve and review transitive dependencies and advisories once repository access works. Capture serialization tests before converter or runtime upgrades. |
| Hilt / Room / DataStore | 2.48.1 / 2.6.0 / 1.0.0 | Keep Hilt/KSP compatible. Export Room schemas and test migrations before changing database versions. Audit DataStore schema and backup behavior before changing encryption. |

This dependency inventory is based on declared versions. Transitive resolution and an advisory scan require a working Gradle dependency build. Release disables lint checking in the DSL and lint failures do not abort the build. There is no tracked CI workflow.

## Performance and reliability

- `DataStoreViewModel` performs blocking `runBlocking` reads called from `AppConfig` during composition. Startup work can stall the UI and repeated composition can repeat login and writes. Move initialization into a lifecycle-owned coroutine and expose observable preferences and session state.
- `HomeViewModel.getAllDataFromServer` launches ten child requests in a separate ViewModel job. The suspend function returns without awaiting the group. Pull to refresh can overlap requests and stop its indicator before completion. Tie progress and errors to the request lifecycle and prevent stale results.
- `ProductByCategoryDataSource`, `ProductCommentsDataSource` and `UserCommentsDataSource` duplicate paging logic and always set a next page. Handle absent and empty pages distinctly, preserve cancellation and confirm end-of-list semantics before consolidating the sources.
- AndroidView reloads the WebView destination from its update block. Several list sections collect independently and repeated product tiles reimplement rendering and image options. Measure cold start, catalog scrolling and product image loading on a release-like build before prioritizing rendering changes.

## Build and test baseline

| Check | Result |
|---|---|
| Original debug build and unit test attempt with default Java 25 | Gradle 8.0 stopped compiling settings with unsupported class file major version 69. [Gradle Java compatibility](https://docs.gradle.org/current/userguide/compatibility.html) |
| Original debug build and unit test attempt with JDK 17 | Stopped in root Gradle configuration. Plugin marker `com.android.application:com.android.application.gradle.plugin:8.1.4` could not resolve. Direct checks of the official Google Maven artifact URLs returned HTTP 404 in this environment, while Maven Central was reachable. |
| Updated debug build, unit test and lint attempt with JDK 17 | Stopped at the same plugin resolution error before app-module compilation. Device tests, live integrations and performance measurements are pending a build. |
| Static contract and configuration checks | Passed. Verified coverage of 27 storefront and two payment routes, unchanged Retrofit interfaces and DTOs, preserved shapes for all 19 Postman requests, ignore rules and the updated Gradle configuration with synthetic inputs. The configuration check exercised Groovy parsing, local and environment settings, and partial signing validation independently of AGP. |

The test tree contains a JUnit arithmetic sample, two profile test classes and one instrumentation package-name check. The profile tests import Mockito and Mockito Kotlin without matching declared test dependencies, and `ProfileViewModelTest` references an undefined `coroutineRule`. These are source-level issues pending a successful Gradle setup. The current suites lack checkout, callback, paging, migration and Compose behavior coverage.

After restoring dependency access, use JDK 17 and the original wrapper to run `gradlew.bat :app:assembleDebug :app:testDebugUnitTest :app:lintDebug`, then run connected tests on an emulator. See [the roadmap](REFACTORING_ROADMAP.md) for phase gates and [the contract](BACKEND_CONTRACT.md) for requirements that span features.

## Phase 2A follow-up

Build recovery is verified on JDK 17 with the original wrapper, AGP and production dependencies. An opt-in Google download CDN resolved the repository failure, and selecting installed Build Tools 34.0.0 resolved the missing SDK tool revision. The debug APK assembled, all five local tests passed and Android lint completed with zero errors, 130 warnings and six informational findings. The API 33 emulator displayed the missing-configuration message after a cold launch with blank credentials. Live backend and configured navigation checks require authorized values. See the [build baseline](BUILD_BASELINE.md) for commands, evidence and known limitations.

## Phase 2B follow-up

The [testing strategy](TESTING_STRATEGY.md) records independent evidence for the Retrofit contracts, basket persistence and pricing, AES compatibility and startup. Source review also identified an unchecked first-image access in product-to-basket mapping, a 32-bit display conversion for long totals, and callback handling that can proceed without validating payment status or a pending authority. These behaviors are documented for follow-up and are excluded from required regression expectations.

## Phase 2C follow-up

See the [dependency compatibility matrix](DEPENDENCY_COMPATIBILITY_MATRIX.md) for updated versions, stage results and tool compatibility. The [known issues](KNOWN_ISSUES.md) capture the payment, basket and price defects with source references and proposed remediation.

## Phase 2D follow-up

See [security remediation](SECURITY_REMEDIATION.md) for the current Android controls and owner-dependent work. Earlier phase findings describe the historical source.

## Phase 3 follow-up

Feature presentation and ViewModels now live under `feature/`. Immutable UI state, lifecycle collection, scoped authentication and checkout snapshots replace the earlier global and composition-owned state. The [architecture inventory](ARCHITECTURE_MIGRATION.md) describes the historical risks and the current boundaries.
