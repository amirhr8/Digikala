# Known issues and Phase 2D status

| Severity | Status | Issue and remaining work |
|---|---|---|
| High | Partially mitigated | Payment status, Authority binding and duplicate callback handling are enforced by Android. Verify backend order ownership, amount binding, idempotency and reconciliation before production use. |
| High | Blocked | Historical credential and signing exposure requires owner coordination with the issuers and distribution service. |
| Medium | Resolved | Empty product image lists no longer prevent basket insertion, favorite selection, gallery display or comment navigation. |
| Medium | Resolved | Prices above the 32-bit range format and total with checked Long arithmetic. Values outside the supported range are rejected without narrowing. |
| Medium | Partially mitigated | Session data is excluded from backup and removed on logout. The existing startup refresh still requires reversibly encrypted credentials pending an approved auth migration. |
| Medium | Partially mitigated | WebView validates main-frame destinations and restricts local access. Verify configured storefront redirects in an authorized environment. |
| Low | Deferred | Remaining visual lint warnings and related layout debt are tracked in the roadmap. |

See the [security remediation report](SECURITY_REMEDIATION.md) for root causes, implementation and manual checks.

## Phase 3 follow-up

Backend ownership, credential rotation and configured service validation stay as classified above. Design-system work can further split legacy presentation components and refine localized error and empty states. Search currently has a UI affordance and no independent API or route.

## Home limits after Phase 5A

The existing backend exposes no storefront search, collection-wide destination, offer expiry, or confirmed mapping from Home category document IDs to catalog keys. Live storefront calls and real payment still require an authorized configured environment. See [Home redesign](HOME_REDESIGN.md).

## Catalog limits after Phase 5B

Global search, general sorting and extra filters are unavailable in the verified catalog contract. Legacy argument-only routes retain their historical endpoint selection. Live catalog behavior and Home-to-catalog ID mapping remain unverified. See [category and listing redesign](CATEGORY_LISTING_REDESIGN.md).

## Product Details limits after Phase 5C

Product colors carry no price, availability, image relationship or variant-specific basket representation. Seller metadata lacks stock, fulfillment and warranty details. See [Product Details redesign](PRODUCT_DETAILS_REDESIGN.md).

## Phase 5E

The login protocol still uses reversibly encrypted password storage for startup reauthentication. Live sign-in, server provisioning behavior and an approved session migration remain separate concerns. See [authentication redesign](AUTHENTICATION_REDESIGN.md).
