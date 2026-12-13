# Product Details redesign

Phase 5C replaces the fixed-height Material 2 scaffold, Accompanist image pager, fragmented sections and optimistic basket button with a Material 3 product page. The old seller section displayed stock and fulfillment claims without supporting fields. The new page gives visual priority to the gallery, name, color, price and purchase action.

The internal design reference is the Phase 4 design system and the approved Home and Catalog releases. Cafe Bazaar lists 3.2.4-CB, and Myket still points to the older 3.2.3-MK gallery. A current, comparable official product page was unavailable, so the visual direction remains provisional. See [visual references](DESIGN_REFERENCE.md).

## Capability matrix

| Capability | Verified source | Presentation |
| --- | --- | --- |
| Identity and rating | `getProductById` returns the product name, category, raw rating and comment count where present. | Wrap the full product name. Show category, valid rating and reported comment count separately. Independent brand and translated title fields are unavailable. |
| Product gallery | `imageSlider` contains product-level image records. | Manual RTL-aware Foundation pager, position announcement, page indicators and shared Coil fallback. Single images and missing images have dedicated rendering. The page uses a stable gallery height. |
| Color | `colors` contains ID, name and color code. | Save the selection under the route ID and resolve it only against the current product. The chip has a label, check mark and selected semantics. Invalid paint codes leave the label usable. |
| Variant availability and price | Color records carry no availability, price, seller relationship or media mapping. | Color selection changes the selected swatch. Pricing, media and seller remain product-level. |
| Current and original price | Product Long amount and percentage use existing Toman discount logic. | Show the valid payable value, original strikethrough and percentage when applicable. Invalid or absent monetary data disables purchase. Rial conversion stays in the existing payment flow. |
| Seller and availability | The detail response supplies seller name. Stock, warranty, fulfillment, seller ratings and multi-seller data are absent. | Show the supplied seller when present. An unavailable product response has its own presentation. |
| Description and specs | The product contains a description and a JSON object of technical attributes. | Native text previews, full description route and readable specification rows. HTML text is flattened through the platform text parser, without a WebView. |
| Reviews | Embedded comments, existing paginated comment endpoints and authenticated submission are supported. | Show available names, dates, text and ratings. Retain all-reviews, submit and sign-in destinations. No sentiment or histogram is inferred. |
| Price history | Product `priceList` contains recorded dates and Long Toman prices. | The history route shows individual observations and recorded values. Dots use the observed range and do not interpolate between dates. Single and missing-data states are explicit. |
| Related products | `getSimilarProducts` uses the product's category identifier. | The shared catalog card displays backend entries and passes their identifiers to the existing detail route. |
| Favorites | Existing local favorite repository keyed on product ID. | Reflect stored state, suppress repeated updates while saving and display failures. Existing favorites may be removed even when pricing is unavailable. |
| Basket | Existing Room entry and repository are keyed on the product ID. | Confirm persistence, preserve first usable image or no image, raw price, discount, seller, quantity and conflict rules. Show stored quantity and open the basket. |
| Sharing | Existing Android chooser and public storefront URL. | Share verified product name and valid price when present. No private fields are included. |

The Room basket entity has no variant ID, color or seller-ID columns. The product-level mapping is preserved without inventing fields or claiming that the visual color is stored. The sticky purchase bar reserves measured scaffold space and stacks for narrow layouts or large font scale. The existing quantity rule adds one unit for a new ID. Existing entries keep their observed quantity and open the basket. The screen does not initiate a network checkout.

## Architecture and access

The route collects lifecycle-aware product, basket and favorite state. The production renderer accepts explicit state and callbacks. Product results carry the request ID. When a new route begins, an older product response is withheld, the existing loader cancels replaced requests, and mismatched product IDs are prevented from mutating local state. The debug Activity uses the same component tree with in-memory fixtures.

The title, seller and images follow the existing semantic colors, Vazirmatn typography and 4–48 dp spacing scale. Directional navigation uses mirrored icons. Both tabs and gallery preserve start/end ordering. Status and navigation bar padding remain owned by the application shell.

Product Details, full description, specifications, reviews, review form and price history use Material 3. The old purchase bar, slider, seller section and product app bar were removed individually after checking source and configuration references. Other inactive legacy section implementations remain for separate review. The previous visual-only anonymous checkbox had no wire mapping and is omitted. The review rating range and actual request fields are kept. No independently verified variant stock or product stock is available for a synthetic out-of-stock claim. Zoom/full-screen gallery was deferred, keeping the existing browse interaction.

## Device verification

The debug-only `ProductPreviewActivity` displays the production product page, description and price history with isolated models and callbacks. Its images are local original illustrations. Favorite and basket examples update only Compose state. It has no production repository, external share intent or payment callbacks.

```powershell
$adb = Join-Path $env:LOCALAPPDATA 'Android/Sdk/platform-tools/adb.exe'
& $adb -s emulator-5554 install -r app/build/outputs/apk/debug/app-debug.apk
& $adb -s emulator-5554 shell am start -n ir.truelearn.digikala/.debug.ProductPreviewActivity --es locale fa --es state full
```

The `state` extra accepts `full`, `single`, `missing`, `loading`, `error`, `invalid`, `unavailable`, `in-basket`, `description` and `history`. Set `--ez narrow true --ef fontScale 1.5 --ez dark true` to see the narrow, enlarged dark layout. For verification, use the approved emulator and blank client configuration.

On the first visual pass, the discount badge occupied a separate line from the original amount. That consumed valuable height in the stacked purchase bar at 320 dp and 150% font scale. The final bar aligns the discount and original price on one row and keeps the payable price separate and readable. The scroll review also corrected a heading borrowed from the account review page, removed a duplicate section heading from the full description and localized the history date digits without changing the dates.

| Local captures under `app/build/outputs/phase5c/` | Scenario |
| --- | --- |
| `fa-light-01-product.png`, `fa-light-gallery-second.png` | Persian RTL, light, 100%. Upper product page, long mixed-script name, gallery and second image. |
| `fa-light-variant-selected.png`, `fa-light-02-information.png` | Persian RTL, light, 100%. Color selection and backend-supported seller. |
| `fa-light-03-scroll.png` through `fa-light-06-scroll.png` | Persian RTL, light, 100%. Full scroll sequence through description, specifications, reviews, history and related products. |
| `fa-light-description.png`, `fa-light-history.png` | Persian RTL, light, 100%. Expanded description and observed price history. |
| `fa-light-single.png`, `fa-light-missing.png`, `fa-light-in-basket.png` | Persian RTL, light, 100%. Single image, missing images, stored quantity and favorite. |
| `fa-light-loading.png`, `fa-light-error.png`, `fa-light-invalid.png`, `fa-light-unavailable.png` | Persian RTL, light, 100%. Loading, retry, invalid price and unavailable product. |
| `en-light-product.png`, `en-light-landscape.png` | English LTR, light, 100%. Product page and short viewport in landscape. |
| `fa-dark-narrow.png`, `fa-dark-narrow-scroll.png` | Persian RTL, dark, 150% font scale at 320 dp. Responsive bar, title wrapping and stacked variant choices. |
| `fa-light-home-regression.png`, `fa-light-catalog-regression.png` | Persian RTL, light, 100%. Existing Home and Catalog renderers for shared-component comparison. |

The approved Pixel 6a runs Android 13 (API 33) at 420 dpi. Portrait images are 1080 × 2400 pixels and landscape images are 2400 × 1080 pixels. All captures use synthetic data and remain local. The initial comparison images are under `before-corrections/`.

## Executed regressions

- Gradle 8.9 with JDK 17.0.14 completed the wrapper version check, `help`, `:app:assembleDebug` and `:app:testDebugUnitTest` with blank configuration and the existing Google Maven CDN option. All 45 JVM and 36 emulator tests passed, including the 71 baseline tests and ten new focused tests. The connected run covered gallery swiping, variant semantics, stale identity, retry and the sticky purchase action.
- Android Lint reported zero errors, 386 warnings and three informational findings. The Phase 5B baseline had 384 total warnings, 243 coexistence warnings and five informational findings. Coexistence warnings fell to 221. Removed legacy references exposed additional unused-resource findings. No lint rules were suppressed.
- Unsigned `:app:processReleaseMainManifest` and `:app:compileReleaseKotlin` succeeded. The release manifest, Kotlin output and packaged resources exclude the product preview and other synthetic preview infrastructure.
- The 29 Retrofit contracts, request serialization and AES tests passed. Product, comment, basket and favorite repositories, Room entities and DAO queries, authentication and payment verification were preserved. The generated Room version 2 identity is `32b8ebf70965e6a728c82d488805a965` and the emulator migration 1→2 passed. Existing route registrations were preserved.
- Local test fixtures cover validated product identity, missing-image basket mapping, duplicate write prevention, the existing review acknowledgement and favorite persistence failure. No live basket mutation or order was performed.

Configured backend behavior, production payment, manual TalkBack playback and comparison with current official product pages remain unverified.
