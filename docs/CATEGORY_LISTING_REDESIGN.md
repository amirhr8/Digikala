# Category and product listing redesign

Phase 5B replaces the category feed's fixed horizontal rows and the product listing's legacy one-column layout. The previous listing had no initial failure, empty, append, or completion UI. It chose the category service by checking for digits in a route identifier. This works for the known primary keys but cannot distinguish every valid subcategory ID.

The visual direction continues the Phase 4 tokens and Phase 5A Home. The official Cafe Bazaar listing still identifies version 3.2.4-CB, and Myket points to an older gallery. Neither yielded current, directly comparable category or listing captures. [Phase 4 design reference](DESIGN_REFERENCE.md).

## Capability matrix

| Capability | Verified backend data | UI behavior |
| --- | --- | --- |
| Primary and subcategory browsing | `getSubCategories` returns the established primary keys with lists of subcategory IDs, labels, images and counts. | Primary selector and adaptive subcategory grid. The group label is localized and the subcategory label comes from the response. |
| Primary listing | `getProductByCategory(categoryName, pageSize, pageNumber)`. Known keys are tool, digital, mobile, fashion, supermarket, native, toy, beauty, home, book and sport. | A group's View All action opens the existing listing route with its explicit category scope. |
| Subcategory listing | `getProductBySubCategory(subCategoryId, pageSize, pageNumber)`. | A subcategory passes the exact server ID and explicit subcategory scope. A positive reported count is shown in its header. |
| Product detail | Existing product details route and GET by product ID. | Cards pass the exact ID and use single-top navigation. |
| Home collections | The existing Home sections are independent collections. There is no separate promotional collection destination. | Home uses the existing shelves. The Home offer shelf is captured for regression verification. |
| Home shortcut mapping | `getCategories` supplies only a document ID, name and image. No contract relates those document IDs to primary listing keys. | Home shortcuts still open the Category tab. |
| Search, filtering and sorting | The catalog contracts expose a listing key and page parameters. They supply no global search, sort or additional filter parameters. | These controls are omitted from category and listing screens. Home keeps its explicitly unavailable header. |
| Availability and count | Listings supply seller and rating fields but no inventory or aggregate total. Subcategory metadata may supply a count. | Seller and valid ratings are displayed when supplied. No stock, inferred total, or synthetic discounts are shown. |

## Rendering and navigation

The standard and narrow layouts use a horizontal primary selector and an adaptive grid. Wide layouts use a primary rail within the same destination. The selected key is saveable and each primary group keeps its own grid scroll state. Buttons and selectors use semantic states and at least 48 dp targets. The selected group uses the store action color and border. Tiles use consistent image space, a two-line title area and directional affordances. Missing images have a local fallback.

The listings share Home's compact product cards, image scaling, price formatting, and Long discount logic. Cards reserve space for wrapped currency, with catalog-only seller and rating details. Grid columns adapt to the available content width and font scale. The listing has one header, a mirrored back action and a count only when reported. Loading, error, empty and appended pages are presented through the existing Paging 3 flow. A refresh or append failure leaves previously loaded rows visible. A terminal page shows the end of the current list.

New primary and subcategory actions add optional scope, title and count arguments to the existing listing route. Legacy argument-only links retain their prior endpoint selection. The underlying paging source retains its page keys, page size of five, cancellation propagation and existing repository calls. The new explicit scope selects the already supported endpoint without inspecting characters in a known subcategory ID. Product Details and Home's active layout are preserved.

Category and listing UI use the existing Material 3 tokens, typography, feedback and product presentation. Cleanup removed the unused tracked Home slider, passive search wrapper and old horizontal listing card after searching each declaration's production, test and configuration references. The retired category section and its private legacy call chain are still in source. Legacy Material 2 consumers outside this work remain.

## Device verification

The debug-only `CatalogPreviewActivity` displays the production `CategoryBrowse` and `CatalogListing` with in-memory fixture groups, products and Paging load states. Its standalone shell uses the existing bottom navigation on the category tab. Fixture interactions affect local Compose state only. Use the approved emulator with blank client configuration.

```powershell
$adb = Join-Path $env:LOCALAPPDATA 'Android/Sdk/platform-tools/adb.exe'
& $adb -s emulator-5554 install -r app/build/outputs/apk/debug/app-debug.apk
& $adb -s emulator-5554 shell am start -n ir.truelearn.digikala/.debug.CatalogPreviewActivity --es locale fa --es state listing --ez dark false --ef fontScale 1.0
```

The `state` extra accepts `categories`, `category-empty`, `category-loading`, `category-error`, `listing`, `listing-loading`, `listing-error`, `listing-empty`, `listing-append`, `listing-append-error` and `listing-large`. Set `--ez narrow true` to constrain the viewport to 320 dp. The debug activity accepts explicit starts and is absent from the release graph and manifest.

The initial screenshots showed a stacked section heading and View All action adding vertical space on the standard phone. The final header aligns them on one row when the available width and scale allow. At narrow widths or larger type the stack is preserved. The listing header reserves space to wrap long category names and the debug preview retains selection when returning from the listing.

| PNG files under `app/build/outputs/phase5b/` | Scenario |
| --- | --- |
| `fa-light-categories.png`, `fa-light-category-selected.png`, `fa-light-category-restored.png` | Persian RTL category hierarchy, long labels, missing category images, selection and return |
| `fa-light-subcategory-list.png`, `fa-light-listing.png` | Existing category-style grid, product details, large prices, known count and missing product photo |
| `fa-light-category-empty.png`, `fa-light-category-loading.png`, `fa-light-category-error.png` | Category empty, loading and retry |
| `fa-light-listing-loading.png`, `fa-light-listing-error.png`, `fa-light-listing-empty.png` | Initial listing load, retry and empty results |
| `en-light-listing-append.png`, `en-light-listing-append-error.png`, `en-light-listing-large.png` | English LTR paging progress, append failure, retry and larger collection |
| `en-light-category.png` | English LTR primary and subcategory alignment |
| `fa-dark-narrow-category.png`, `fa-dark-narrow-listing.png` | Persian RTL, dark, 320 dp at 150% font scale |
| `fa-light-home-offers-regression.png` | Production Home renderer with the existing promotional collection fixture |
| `en-light-landscape-category.png`, `en-light-landscape-listing.png` | English LTR in landscape, category rail and adaptive product columns |

The Pixel 6a runs Android 13 (API 33), 420 dpi. Portrait captures are 1080 × 2400 pixels and landscape captures are 2400 × 1080 pixels. All screenshots use synthetic data. The preview reuses a short listing fixture when opening a subcategory. Its displayed count comes from the independent synthetic subcategory metadata. Generated screenshots are ignored by Git.

## Executed regressions

- JDK 17.0.14 and Gradle 8.9 completed the wrapper version check, `help`, `:app:assembleDebug`, `:app:testDebugUnitTest` and `:app:lintDebug` with blank configuration and the existing Google Maven CDN option.
- All 40 JVM tests passed, including three new tests for explicit primary/subcategory scope, legacy classification, encoding and unchanged Paging keys.
- All 31 Android instrumentation tests passed via `:app:connectedDebugAndroidTest` on Pixel 6a. Six new tests cover selected category restoration and exact callbacks, fallback behavior, initial loading and empty state, Long prices, and recovery from an append failure. Room migration 1→2, AES compatibility and existing navigation, startup and payment-callback fixtures passed.
- Lint reported zero errors, 384 warnings and five informational findings. Phase 5A had 389 total warnings and 248 coexistence warnings. Phase 5B reduced those counts to 384 and 243 without suppressions.
- Unsigned `:app:processReleaseMainManifest` and `:app:compileReleaseKotlin` succeeded. The release manifest, Kotlin output and packaged resources exclude the catalog and Home previews. The catalog preview has no production repository, route, order or payment callbacks.
- The 29 Retrofit contracts still pass. Request and response DTOs, repository definitions, production manifest and session and payment code match the previous checkpoint. The generated Room version 2 identity is `32b8ebf70965e6a728c82d488805a965`.

The initial visual captures are available under `app/build/outputs/phase5b/before-corrections/`. The final Home capture was compared with the Phase 5A view after the shared price-mapping extraction. The existing card spacing and offer rendering remain consistent. Current official app comparison, production catalog with live credentials and manual TalkBack playback remain unverified.
