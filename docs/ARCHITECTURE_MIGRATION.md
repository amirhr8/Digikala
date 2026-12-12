# Phase 3 architecture migration

## Inventory at the approved checkpoint

The app is a single Hilt application with one exported Compose Activity and a Navigation Compose graph. The production tree contained 11 ViewModels and 11 repositories. Retrofit services, request/response DTOs, Room entities, DAOs and encrypted preferences sat under `data`, with DI bindings under `di`. Screens were grouped mostly by feature under `ui/screens`, but presentation and ViewModels were separated by horizontal package. Search was a visual affordance without its own repository or destination.

| Area | Finding | Migration |
|---|---|---|
| Home and catalog | Home exposed ten writable streams, refresh outlived its callers, product recommendation requests could repeat during rendering, and Paging flows were replaced without observation. | Route collects immutable state, owns refresh actions and starts keyed loads. Paging keeps a stable flow and preserves cancellation. |
| Account | Authentication, language and checkout depended on mutable singleton fields. Several UI reads blocked on encrypted DataStore. Orders were carried in a navigation JSON payload. | Application-scoped session and locale state, asynchronous persistence, scoped account state, and feature-owned order fetching. |
| Shopping | Basket collected the same Room query twice. Checkout combined selected address, amount and submitted order in Compose, and displayed the saved address while submitting the first. | A single Room basket snapshot and a checkout-owned request snapshot, with ahead-of-submit validation and explicit navigation acknowledgement. |
| Payment | Phase 2D established persisted, claimed transaction state. The navigation effect remains independent of composable recomposition. | Preserve the Activity scope and acknowledge delivery, maintaining matching, process recovery and authoritative verification. |
| Infrastructure | Repositories inherited a networking helper. Paging caught cancellation and logged exception text. Each DAO had its own Hilt module. | Shared transport mapper with typed failures and cancellation propagation, lifecycle-aware collection and grouped bindings on the same database. |
| Design system | Existing product imagery, cards, buttons, bars and theme could be reused by handing screens immutable data and callbacks. | Create seams for Phase 4 while retaining Material 2 screens and assets. |

## Stages

1. **A** — Network result classification, lifecycle-aware collection, paging cancellation and Hilt bindings.
2. **B** — Home, category/listing, product, comment and favorite presentation boundaries.
3. **C** — Session, sign-in, profile, addresses, orders and settings.
4. **D** — Coherent basket and checkout state, preserving Phase 2D payment guarantees.
5. **E** — Central routes, top-level navigation, cleanup and final verification.

Verification uses the Phase 2D libraries, blank client configuration, synthetic wire fixtures, isolated persistence and the Pixel 6a AVD. The existing Retrofit snapshot and Room schema identity are compatibility gates.

## Implemented checkpoints

| Stage | Local commit | Verified |
|---|---|---|
| A, infrastructure | `f2ecc8a` | Debug assembly, JVM and lint |
| B, catalog | `cc8889d` | Debug assembly, JVM and lint |
| C, accounts | `dc2f871` | Debug assembly, JVM, lint and nine device tests |
| D, shopping | `6c78d72` | Debug assembly, JVM, lint and nine device tests |
| E, navigation | `b0da7e2` | Debug assembly, 36 JVM tests, lint and ten device tests |

| Before | After |
|---|---|
| `ui/screens` and `viewmodel` split feature ownership | `feature/` colocates catalog, favorites, authentication, account, addresses, settings, orders and checkout |
| Mutable global auth, language and chosen color | Scoped SessionStore and locally saved product-color ID |
| Session restored by a composable, including blocking preference getters in screens | Activity-owned startup ViewModel, asynchronous preferences and atomic refresh/logout writes |
| Multiple cart observers and order construction in Compose | A coherent Room snapshot and a checkout-owned submission receipt |
| Monolithic graph and full order/product data in arguments | Feature graph registration, validated and encoded arguments, authenticated order reads and product IDs |
| Each DAO had its own Hilt module | One Room binding and both DAOs provided together |
| Raw request errors and cancellation absorbed by paging | Safe error categories, lifecycle collection and cancellation propagated |

The final run retained all 37 baseline tests and added nine targeted tests. New files are `ApiCallTest.kt`, `CatalogStateTest.kt`, `CheckoutStateTest.kt`, `RouteArgumentsTest.kt` and `NavigationRegressionTest.kt`. Existing repository, login, session, wire and Room test fixtures were adapted to the public state and dependencies while preserving their behavioral assertions. All 29 Retrofit routes, DTOs, headers and wire fixtures retained their contract. Room v2 and the 1→2 migration passed. See the [build baseline](BUILD_BASELINE.md#phase-3-verification) for the final reports, environment and screenshot scope.

Configured storefront navigation, RTL/LTR screenshot parity, production verification and backend payment idempotency remain unverified. Larger presentation components can be split when Phase 4 applies the design system. The app still has a shared settings/address ViewModel bridge under `viewmodel/`, a UI-only search affordance and the legacy encrypted password dependency documented in the [security report](SECURITY_REMEDIATION.md).
