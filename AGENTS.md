# Digikala Android development

## Objectives and scope

- Modernize this Kotlin and Jetpack Compose application incrementally. Make the storefront, catalog, product, cart, checkout and profile experience portfolio-ready.
- Use Digikala as a reference for Persian-first commerce flows, information hierarchy and interaction patterns. Keep the visual identity distinct and use assets you have rights to use.
- Retain all working capabilities. Keep changes feature-sized and independently verifiable. Keep the single app module unless a demonstrated build, ownership or testability problem justifies another module.
- Phase 1 covers the audit, baseline and configuration hardening. Follow the [roadmap](docs/REFACTORING_ROADMAP.md) for subsequent work.

## Backend compatibility

- Integrate with the existing backend and payment provider. Preserve base URLs, endpoint paths, HTTP methods, headers, authentication, query names, payload types, Gson field names and cryptographic protocols. Read [the contract](docs/BACKEND_CONTRACT.md) before touching network, session, cart or payment code.
- Use Retrofit declarations, DTOs and call sites as the Android contract. The Postman collection is historical evidence. Resolve disagreements with the owner before changing wire behavior.
- Keep server changes, replacement backends, official Digikala private APIs and production mock data out of scope. Use test doubles and synthetic fixtures in test source sets.
- Preserve the payment callback URI, amount conversion, verification and order confirmation contract. Exercise those flows with authorized test accounts and payment credentials. Preserve persisted Room and DataStore data with tested migrations when formats need to change.

## Architecture and UI

- Keep feature routes, UI, state and actions in `feature/`. Use `navigation/` for the shared graph, `core/session/` for session state, `core/designsystem/` for shared storefront components and tokens, and `ui/` for the Material 2 adapter and legacy shared UI. Integration remains in `repository/` and `data/`, with Hilt bindings in `di/`. Follow the [architecture guide](docs/ARCHITECTURE.md) and reuse the existing Hilt, Room, Retrofit and DataStore stack.
- Prefer immutable screen state, read-only flows, structured coroutines and lifecycle-aware collection. Keep network calls, writes and navigation events out of composable bodies. Pass small stable identifiers through navigation and load screen data through the relevant ViewModel.
- Support Persian RTL and English LTR, meaningful semantics, readable font scaling, touch targets and loading, empty, error and retry states. Verify list state and back navigation while migrating screens. Follow the [design system guidance](docs/DESIGN_SYSTEM.md) and [component catalog](docs/COMPONENT_CATALOG.md).
- Keep preview fixtures and entry points in debug or test source sets. Keep the Material 2 adapter while production consumers remain. Use the [screen redesign roadmap](docs/UI_REDESIGN_ROADMAP.md) for subsequent feature work.

- Use the [Home redesign guide](docs/HOME_REDESIGN.md) for the production renderer, confirmed Home endpoint usage, saved navigation behavior and debug fixture isolation.

- Use the [catalog redesign guide](docs/CATEGORY_LISTING_REDESIGN.md) for verified listing scopes, saveable category selection and Paging state rendering.

- Use the [Product Details guide](docs/PRODUCT_DETAILS_REDESIGN.md) for product-owned color selection, validated price and the existing basket and favorite identity.

- Use the [Basket and checkout redesign guide](docs/BASKET_CHECKOUT_REDESIGN.md) for the shared Toman amount presentation, delivery method boundaries and isolated payment status previews.

- Use the [authentication redesign guide](docs/AUTHENTICATION_REDESIGN.md) for the actual two-step login contract, credential lifetime and isolated preview rules.

## Local setup and verification

- Use JDK 17 for Gradle 8.9 and AGP 8.7.2. Install Android SDK Platform 35 and Build Tools 34.0.0. Let Android Studio generate ignored `local.properties`, or set `ANDROID_HOME` locally. See [the build baseline](docs/BUILD_BASELINE.md) for Windows setup, the optional Google Maven CDN property and the [dependency matrix](docs/DEPENDENCY_COMPATIBILITY_MATRIX.md) before upgrading versions.
- Copy `key.properties.example` to ignored root `key.properties`. Obtain authorized client values privately. Local properties accept unquoted values and retain support for the original quoted client values. Environment variables take precedence, using the same names prefixed with `DIGIKALA_`.
- Static compilation and the missing-configuration startup check can use blank client values. Storefront initialization requires the authorized `X_API_KEY`, `KEY` and `IV`, including for compatibility with existing local data. Payment also requires the existing `ZARINPAL_MERCHANT_ID`. Release signing is optional for local builds. Supply all four `RELEASE_*` entries for signed releases. Relative keystore paths resolve from the project root.
- Keep credentials, keys, personal data and build products out of commits, test fixtures, output and logs. Values embedded in `BuildConfig` are accessible to APK holders. Keep signing and server-only secrets outside the app. Use a developer-managed keystore or CI secret storage for release signing.
- Use the Gradle wrapper. Run `./gradlew :app:assembleDebug :app:testDebugUnitTest :app:lintDebug` (Windows `gradlew.bat`) and report any blockers. Run `:app:connectedDebugAndroidTest` on an authorized emulator or device when changing UI, migration or callback behavior.
- Run regression tests with blank client configuration. Keep wire fixtures in-process and synthetic. Review [the testing strategy](docs/TESTING_STRATEGY.md) and [coverage matrix](docs/REGRESSION_TEST_MATRIX.md) before updating the Retrofit snapshot or persistence fixtures.
- Keep changes local unless the owner explicitly approves pushing. Coordinate any credential rotation, signing-key action or history rewrite with the owner.

- Keep payment callback handling bound to a persisted pending transaction and authoritative provider and storefront responses. Review [security remediation](docs/SECURITY_REMEDIATION.md) before changing checkout or session persistence.
