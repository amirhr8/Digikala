# Regression test matrix

| Priority | Area | Automated coverage | Remaining gap |
|---|---|---|---|
| Critical | Storefront and gateway service declarations | JVM snapshot compares all 29 Retrofit routes, request declarations and response types. | Review additions to the explicit service interface inventory. Live server parity is unverified. |
| Critical | Storefront wire contract | JVM tests cover login, order history, product detail, shipping, order creation and confirmation, address save, profile name and comment writes. Fixtures exercise all declared JSON write DTOs, the production header interceptor, encoding of representative query values, nullable product fields and deserialization. | Remaining GET responses and query combinations are snapshot-only. Live header acceptance and server schema validation are unverified. |
| Critical | Login, session and logout | JVM tests cover success, 401, synthetic connection failure, malformed JSON, loading cleanup, retry, cancellation, missing values, session reads through a second ViewModel and logout preference resets. | Real encrypted session restoration, configured account navigation and server logout semantics are unverified. The current logout action is local. |
| Critical | AES preference format | Device test checks known-answer CBC output, Android Base64 newline and wrapping, UTF-8 round trip and invalid Base64. | End-to-end encrypted DataStore file reopen and key rotation need separate coverage. |
| Critical | Basket and totals | Device test uses actual Room, BasketRepository and BasketViewModel for insertion, duplicate ID handling, quantities, rounded discount, totals, empty basket, current/next separation and removal. | No server cart synchronization exists in the inspected implementation. Full product color selection and large-number display remain open. |
| Critical | Database migration | Device test migrates a reconstructed v1 cart, preserves rows, writes favorites and reopens the v2 database. | Historical on-device database artifacts are outside this fixture. |
| Critical | Checkout and payment | JVM tests exercise actual order and gateway JSON, including string amount, callback URL, long reference and gateway header scope. Device test checks callback entry for accepted and foreign schemes/hosts plus absent URI. | Address and delivery UI, construction bindings in the checkout screen, decline/cancel behavior, malformed authority and replay protection are open. Server ordering, payment and reconciliation remain unverified. |
| Important | Startup safety | Compose checks the current locale's missing-configuration text after launch and recreation. | Locale-switch navigation and configured routes require separate fixtures or authorized settings. |
| Important | Empty and failed responses | JVM tests check empty order history, HTTP rejection, malformed JSON and network exception mapping. | Endpoint-specific empty/error states, paging and retry UI need follow-up. |
| Important | Sensitive logging | Wire requests are isolated and startup logging is sampled separately. | Configured authentication and gateway log paths need a redaction review and isolated fixtures. |
| Optional | Visual regressions | Legacy startup uses a semantic assertion. | Defer screenshot baselines until the redesigned UI stabilizes. |

## Phase 2D

| Area | Automated coverage | Remaining manual coverage |
|---|---|---|
| Payment | Callback parser, pending/claimed state, authoritative gateway codes and reference, unsuccessful storefront response, network error, reopening a local verification claim, and retaining a changed cart. | Provider and storefront behavior in an authorized integration environment, process death with a real browser handoff and server replay prevention. |
| Images | Product-to-cart mapping with absent, empty and blank media and first usable image selection. | Configured storefront screen semantics and gallery gestures. |
| Money | Large Long formatting, checked aggregation, invalid amounts, discount truncation and Toman-to-Rial conversion. | Configured backend totals and shipment pricing. |
| Session | Atomic removal in app code, logout test, isolated encrypted file reopen, wrong-key failure and blank startup. | Configured login and refresh, forced process restart and backup/device transfer. |
| WebView | HTTPS host, port and user-info validation. | Live redirects and rendering for the explicitly supported services. |

## Phase 3

| Area | Automated behavior |
|---|---|
| Transport | Safe HTTP, authorization and serialization categories, strict business success, connectivity error and cancellation. |
| Catalog | Product replacement and request deduplication using a suspended old response. |
| Account | Observable sign-in loading, retry, cancellation, restored session, stale refresh rejection and logout. |
| Checkout | Address and shipping alignment, immutable submission receipt, duplicate action and process interruption checks. |
| Navigation | Path/query encoding, malformed arguments and saved-state restoration in an isolated top-level NavHost. |

## Phase 5A

Home Compose tests cover section state, callback dispatch, fallback banner behavior, passive search, Long prices, equal-height pricing cards, navigation selection semantics, localized badge overflow and RTL ordering. Release source-set isolation is verified independently.

## Phase 5B

Catalog coverage exercises saved category selection, RTL ordering, exact callbacks, fallback content, the initial and empty listing states, Paging append recovery, explicit endpoint scope and unchanged page keys. See [category and listing redesign](CATEGORY_LISTING_REDESIGN.md).

## Phase 5C

Product tests exercise stale identity, variant ownership, gallery paging, invalid pricing, Long amounts, missing-image basket mapping, duplicate write prevention and favorite failure recovery. See [Product Details redesign](PRODUCT_DETAILS_REDESIGN.md).

## Phase 5D

The commerce renderer tests cover item identity, quantity and transfer callbacks, recommendation retry, the checkout amount and submit guard, the single delivery method, and server-confirmed payment status rendering. Existing Room migration, transport, session and checkout/payment checks remain part of the regression gate. See [Basket and checkout redesign](BASKET_CHECKOUT_REDESIGN.md).
