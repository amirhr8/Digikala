# Android architecture

Digikala uses one Android application module with Compose, Hilt and Navigation Compose. Feature packages colocate presentation, route boundaries and screen state. Retrofit, Room and the encrypted Preferences DataStore continue to use their existing contracts.

```mermaid
flowchart TD
    Activity["MainActivity and navigation"]
    Route["Feature route"]
    Screen["Compose presentation"]
    VM["Feature ViewModel"]
    Store["SessionStore"]
    Repos["Repositories"]
    API["Retrofit services"]
    DB["Room DAOs"]
    Prefs["Encrypted Preferences DataStore"]
    Gateway["ZarinPal and storefront verification"]
    Pending["Private pending payment store"]
    Activity --> Route
    Route --> Screen
    Screen -->|"User action"| Route
    Route -->|"Action"| VM
    VM -->|"Immutable UI state"| Route
    VM --> Repos
    VM --> Store
    Repos --> API
    Repos --> DB
    Store --> Prefs
    Activity -->|"Validated callback"| VM
    VM --> Pending
    API --> Gateway
```

## Packages and dependencies

| Package | Responsibility |
|---|---|
| Root application and `navigation` | Android entry points, application setup, route registration and cross-feature back stack. |
| `feature/home`, `category`, `product`, `favorites` | Catalog presentation, product and comments loading, paging and favorites. |
| `feature/authentication`, `profile`, `address`, `orders`, `settings` | Sign-in, profile, address selection, orders and preferences UI. |
| `feature/basket`, `checkout` | Basket, selected shipping address, order submission, payment routing and confirmation. |
| `core/session` | Hilt-scoped observable account state, app-local language and existing preferences access. |
| `data`, `repository`, `di` | Wire DTOs, services, DAOs, preferences, shared network mapper and Hilt bindings. |
| `ui/components`, `ui/theme`, `util` | Existing Material 2 theme and shared UI or pure formatting and money logic. |

Route composables connect ViewModels and navigation. Presentation reads immutable inputs where a split is useful. Feature ViewModels expose read-only flows, and Compose collects them with lifecycle awareness. Product color selection is saved as a product-local ID. Use explicit actions, a cancellable job for a replaceable request, and state with acknowledgement for durable navigation. Keep document or media data out of argument paths where it can be reloaded. Retain the single app module and use the smallest useful package boundary.

## Network and data errors

The shared suspend transport mapper produces a safe error kind for connectivity, HTTP, authorization, serialization, business rejection and unexpected results. Repository methods map Retrofit responses and feature state handles missing configuration, invalid input and local storage. Feature-specific local state distinguishes loading, empty and unavailable data where the screen can act on it. Cancellation propagates. UI uses localized resources for user-visible errors. Existing endpoint-specific success semantics are retained, including strict checkout envelope checks and isolated payment verification.

Hilt owns the shared OkHttp client, named Retrofit instances, single Room database and its DAOs, and a single DataStore and SessionStore. The OkHttp interceptor reads only the stored application language for the storefront header. The SessionStore depends on preferences, so the interceptor does not depend on authentication networking.

## Navigation

The existing route families are registered in catalog, account and checkout graph functions. Path and query arguments are encoded independently, identifiers and numeric values are validated at entry, and invalid destinations offer a localized return action. Product description, technical details and price charts use the product ID for new navigation. The existing screen accepts legacy argument forms. Orders reload for the current authenticated account instead of reading order data from the route. Top-level tabs save and restore state with a Home anchor and reject reselect duplicates. Payment return delivery is collected while the Activity is resumed and acknowledged after navigation.

## Session and checkout

The activity-owned startup ViewModel restores preferences before configured navigation starts. SessionStore publishes current identity, authentication state, language and selected address to Compose. Authenticated requests use the app-private token from that snapshot. The stored legacy password is obtained only by the refresh path. Refresh conditionally commits against the expected prior identity/token/password, and logout removes the same fields atomically. The AES wire format and DataStore name are preserved.

Room basket lists and totals are projected as one snapshot per emission. Checkout owns the selected address, quoted shipping, submitted basket, amount, order identity and navigation receipt. Shipping for an obsolete address cannot overwrite the current quote. The receipt is saved using primitives. A process interruption with no authoritative receipt requires review rather than repeating an order creation request automatically.

Payment callback validation and claim state retain the Phase 2D boundary. The Activity delivers a parsed result, the payment ViewModel verifies only the matching persisted pending record, and the storefront must acknowledge before confirmation. Cart cleanup applies only to the same fingerprint. No architectural change removes the independent backend ownership and idempotency verification requirement. See [security remediation](SECURITY_REMEDIATION.md).

## Design system handoff

The existing Material 2 theme, product cards, image painter, search affordance, price formatting, app bars, navigation bar, dialogs, loading and empty states are the Phase 4 inventory. Product and catalog presentation now accept state at clearer boundaries. Remaining detailed card, profile and checkout composition can be decomposed when extracting verified design tokens and components. Configured navigation, screenshot parity and real service behavior require an authorized test setup.

See [migration stages and verification](ARCHITECTURE_MIGRATION.md) and [Android architecture guidance](https://developer.android.com/topic/architecture/recommendations).

## Storefront presentation

The single app module owns `core/designsystem`. Compose components receive UI data and callbacks. The Material 3 root coexists with the existing Material 2 adapter in `ui/theme`. The debug showcase has its own source-set manifest, assets and local synthetic state. See the [design system](DESIGN_SYSTEM.md).
