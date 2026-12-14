# Phase 2D security remediation

| Severity | Finding and root cause | Disposition |
|---|---|---|
| High | An exported callback accepted a matching scheme and host, then unconditionally used the returned Authority. Browser launch, verification and confirmation were tied to repeated composition. | Partially mitigated. Android validates and binds the return, claims verification once, and requires positive gateway and storefront confirmation. Server ownership and idempotency require independent evidence. |
| High | Signing and client configuration appeared in earlier Git commits. The app still needs client-visible storefront, legacy encryption and merchant configuration. | Blocked on owner coordination. Current tracked files and new changes were reviewed without extracting historical values. |
| Medium | Session password and token were in the same backup-eligible DataStore, session writes were separate, and profile/DataStore failure paths could emit exception or response text. | Partially mitigated. Backup exclusions, coordinated writes and removals, cancellation handling and sanitized logging are implemented. The legacy password is needed for startup re-authentication. |
| Medium | WebView loaded navigation strings and enabled JavaScript while leaving file and content access at defaults. | Partially mitigated. Initial and top-level navigation are restricted to reviewed HTTPS hosts. Local content, file access and mixed content are disabled, TLS errors use Android defaults, and the WebView is released with the screen. Verify real redirect chains with the owner. |
| Medium | Product gallery, favorite, comment and add-to-basket paths assumed a first image exists. | Resolved in the Android paths. Missing media now displays a local placeholder and valid products keep their IDs and persisted empty-image convention. |
| Medium | Formatting narrowed prices to Int and intermediate calculations could wrap Long or use floating-point discount percentages. | Resolved for the existing non-negative Long amount range. Unsupported totals are explicit and payment/order submission is unavailable when input or conversion cannot be represented. |
| Low | Window dimensions, visual resources and other historical lint findings remain. | Deferred to app UI and maintenance work. |

## Payment handling

The Android entry point consumes only ACTION_VIEW for the existing exact callback route. The validated Authority and Status are matched to private pending state holding the originating account, merchant fingerprint, order, original amount and one verification stage. State is written before launching the browser and before any verification request. A bound NOK return records cancellation. A bound OK return triggers the existing gateway verification request. Confirmation requires an accepted verification code, a positive reference ID and an explicit success envelope from the existing storefront endpoint. The app displays success and clears the active cart only after confirmation. The cart is cleared only if its current contents match the order snapshot; saved-for-later items are outside that operation. Verification failures and ambiguous responses require review, and are not automatically retried.

The original callback URI, API routes, payload field names, merchant configuration and Toman-to-Rial factor remain. The storefront exposes no documented authoritative order-total readback or server reconciliation in the existing client routes. The submitted order total is used as the legacy request amount, with the original amount retained and sent for gateway verification. Existing server-side proof of ownership, amount binding, reference uniqueness and idempotency is unverified. An individual device can enforce its own matching and avoid repeated callbacks, but server enforcement remains necessary. An interruption after a request has been sent can require the owner to reconcile the order from the provider and storefront rather than reissuing money-moving requests. A custom scheme does not authenticate the identity of the sending application.

Code includes MainActivity, PaymentCallback, PendingPaymentStore, PurchaseViewModel, CheckoutScreen, ConfirmPurchaseScreen, CheckoutRepository and the existing cart DAO. See the [backend contract](BACKEND_CONTRACT.md), the [ZarinPal SDK](https://github.com/ZarinPal/ZarinPal-node-SDK), and the [provider callback example](https://github.com/ZarinPal-Lab/SampleCode-Python-Flask/blob/master/zarinpal.py).

## Session and Android security

The existing login endpoint doubles as the startup token refresh and requires the original phone and password. Store that credential in the existing encrypted preferences for compatibility until an owner-approved server/session migration is available. Startup avoids duplicate composition-driven login and skips refresh with missing credentials. Logout removes the token, password, identity and address selection together and clears in-memory identity. The AES/CBC key, IV and file encoding are unchanged. Existing app-private DataStore and payment metadata are excluded from both cloud backup and device transfer, including the legacy backup format. In-place updates retain existing local data. Restoring to another device now requires signing in again, and the locale preference shares the excluded session file.

Manifest review found only the launcher/deep-link activity exported by app source and INTERNET and ACCESS_NETWORK_STATE requested. The payment browser Intent uses the existing gateway URL with a validated Authority. App code has no PendingIntent or SSL-error override. The manifest explicitly disables cleartext traffic on platforms that honor the flag. WebView uses the existing first-party host list and blocks unlisted main-frame navigation. Live storefront redirects, sign-in or browser handoffs should be verified before release.

Code includes AppConfig, DataStoreRepositoryImpl, DataStoreViewModel, ProfileViewModel, RegisterScreen, SettingScreen, BaseApiResponse, AndroidManifest, both backup rule resources and WebPageScreen. See [Android backup rules](https://developer.android.com/identity/data/autobackup).

## Monetary and image handling

Original Long JSON and Room types remain. Money uses checked integer addition and multiplication, calculates discounts without an overflowing intermediate, and preserves integer truncation. Invalid or unrepresentable totals are unavailable for checkout. DigitHelper formats Long values using deterministic grouping and Persian digit substitution where requested. The new placeholder is local, so absent media creates no fabricated requests. Gallery selection and auto-scroll handle zero available images.

## Owner actions and manual verification

- Arrange an authorized non-production environment to verify callback return after Android process death, provider verification codes, order ownership, response success semantics, server-side idempotency and reconciliation of ambiguous outcomes. Exercise failure, cancellation, repeat callbacks and the main browsers. No automated test creates real orders or payments.
- Rotate exposed storefront and merchant credentials with their issuers as applicable, and coordinate signing-key replacement with the distribution owner. Plan compatible preference migration or approved re-authentication before changing AES parameters. Keep release material private. Historical Git objects were left intact.
- Exercise configured login and refresh, logout across app restarts, existing sessions after an app update, language handling, and legitimate storefront WebView destinations. Android tests cover encrypted storage shutdown/reopen in one test process with synthetic keys, reopening claimed payment state, and a transactional check that a changed or saved cart survives confirmation. A separate OS-process restart and device backup/restore remain manual checks.

See the [regression matrix](REGRESSION_TEST_MATRIX.md) and [build baseline](BUILD_BASELINE.md) for executable checks.

## Phase 3 architecture follow-up

SessionStore owns the compare-and-replace refresh and atomic logout contract. Checkout carries the original account in the local receipt, and the payment path validates it before initiating payment for a new receipt. Pending callback claims and authoritative positive confirmation remain the existing verification boundary. The server-side checks and authorized integration steps above still apply.

## Phase 5E

The authentication forms map failure categories to localized strings and clear transient credentials when leaving the flow. Startup still needs the original reversibly encrypted password. See [authentication redesign](AUTHENTICATION_REDESIGN.md).
