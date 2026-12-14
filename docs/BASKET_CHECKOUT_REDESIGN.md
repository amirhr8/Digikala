# Basket and checkout redesign

Phase 5D starts from the approved `0a437e9` checkpoint on `refactor/modernization`.

| Surface | Presentation and behavior |
| --- | --- |
| Basket and Saved for later | Material 3 tabs with localized counts and independently saved scroll positions. Product links, quantity editing, removal and transfers use existing identifiers and actions. Signed-out shoppers retain local basket access and go to Profile when continuing to checkout. The empty basket uses the existing recommendation request and add-to-basket action. |
| Checkout | Address and recipient, shipment contents, invoice guidance and an itemized price summary. The footer reserves its measured height for the existing submit action. It stacks at narrow widths or above 125% font scale. The displayed payable amount comes from `CheckoutUiState.total`. Zero shipping is a valid quote. Missing address, shipping failure, loading, review and submission states remain visible. |
| Delivery selection | The Material 3 sheet presents the existing standard post method and its estimate. It is the only supported method in the existing client. Dismissal returns to checkout without changing the address or quote. |
| Payment result | Pending, verifying, confirmed, cancelled, failed and review-required states use text and semantic color. A polite live region announces the status. The result shows the order code and Toman total and keeps the existing Return to Home action. |

The purchase route still observes the original payment state for its order. It retains the account-scoped checkout receipt, gateway browser launch and persisted verification sequence. Success still requires existing gateway verification and storefront confirmation. The checkout and payment ViewModels, Retrofit contracts, request serialization, session storage, payment callback, Room schema and fingerprint-based cart clearing remain untouched. Order placement uses the same validated Toman total and existing Rial conversion.

The basket renders persisted item count and price data. Per-unit prices use the existing discount arithmetic. Seller information comes from the item record. Static generic warranty and fulfillment claims were removed from the item cards, since the basket payload provides no per-item evidence for those badges.

## Reproducing the preview

Use the approved Pixel 6a AVD and a debug APK built with blank configuration. `CommercePreviewActivity` passes synthetic state and inert callbacks to the production renderers. Only the debug manifest registers it. The preview has no repository, order submitter, gateway browser or payment callback access.

```powershell
$adb = Join-Path $env:LOCALAPPDATA 'Android/Sdk/platform-tools/adb.exe'
& $adb -s emulator-5554 install -r app/build/outputs/apk/debug/app-debug.apk
& $adb -s emulator-5554 shell am start -n ir.truelearn.digikala/.debug.CommercePreviewActivity --es locale fa --es state delivery
```

Set `--es locale en --ez dark true --ez narrow true --ef fontScale 1.5` for the dark, 320 dp English layout. Supported states include `basket`, `saved`, `empty`, `guest`, `loading`, `checkout`, `delivery`, `missing-address`, `shipping-error`, `submitting`, `review`, `free-shipping` and `result-waiting`, `result-verifying`, `result-confirmed`, `result-cancelled`, `result-failed`, `result-review`.

## Visual review

The first Pixel 6a capture exposed a truncated checkout title in the 320 dp, 150% English layout and a Persian delivery sheet that picked up the emulator's English resources. The final checkout title is short enough for the narrow layout. Checkout resolves the sheet copy in the current screen locale before opening the dialog. The review also replaced generic quantity copy with localized plurals, gave the per-unit amount an explicit label for multi-quantity lines, and removed a repeated sign-in heading. A second pass found the saved-list tab clipped at 320 dp and the delivery sheet ignoring the preview font scale. Both tab labels now wrap in equal-width tabs, and the sheet uses the screen density so its text scales with the viewport.

Captures use the Pixel 6a at API 33 and 420 dpi. The 25 final captures are local under `app/build/outputs/phase5d/` and use synthetic fixtures. The `before-corrections/` directory holds the first pass.

| Capture files | Verified layout |
| --- | --- |
| `fa-light-basket.png`, `fa-light-saved.png`, `fa-light-guest.png`, `fa-light-basket-loading.png` | Persian current, saved, signed-out empty and loading states |
| `fa-light-checkout.png`, `fa-light-checkout-summary.png`, `fa-light-missing-address.png`, `fa-light-submitting.png`, `fa-light-checkout-review.png`, `en-light-shipping-error.png` | Checkout summary, address and quote handling, in-progress and review feedback |
| `fa-light-delivery.png`, `fa-light-delivery-dismissed.png`, `fa-dark-delivery.png`, `en-light-narrow-delivery.png` | Existing delivery method, sheet dismissal, dark mode and 200% English font scale |
| `fa-light-waiting.png`, `en-light-verifying.png`, `fa-light-confirmed.png`, `fa-dark-cancelled.png`, `fa-light-failed.png`, `en-dark-review.png` | Payment stage presentation with synthetic order data |
| `fa-dark-narrow-basket.png`, `en-dark-narrow-checkout.png`, `en-light-landscape-checkout.png`, `en-light-landscape-summary.png` | 320 dp, 150% text, and landscape with zero shipping |

## Executed regressions

- Gradle 8.9 with JDK 17.0.14 completed the wrapper check, `help`, `:app:assembleDebug`, `:app:testDebugUnitTest`, `:app:lintDebug` and `:app:connectedDebugAndroidTest` with blank client configuration. All 45 JVM tests and 42 emulator tests passed with zero failures or skips. The device run includes the 36 baseline tests and six new commerce renderer tests.
- Android Lint reported zero errors, 356 warnings and one informational finding. The Phase 5C baseline had 386 warnings and three informational findings. Material 2/3 coexistence warnings fell from 221 to 164. No lint rules were suppressed.
- The 29 Retrofit contract snapshot entries and serialization, cryptography and session tests passed. The generated Room version 2 identity is `32b8ebf70965e6a728c82d488805a965`. The Room migration 1→2 passed on the emulator. Transport, persistence, ViewModel guards and payment callback sources matched `0a437e9`.
- Unsigned `:app:processReleaseMainManifest` and `:app:compileReleaseKotlin` succeeded. The merged release manifest, Kotlin output and packaged resources exclude the commerce preview and synthetic fixtures.

## Verification scope

Configured storefront checkout, live gateway behavior, server-side reconciliation, and manual TalkBack playback require separate verification. Phase 5D uses local synthetic models, a blank client configuration, and the repository's existing transport, persistence and payment regression fixtures.
