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
