# Visual verification

The standalone showcase uses local synthetic product, category, basket and account examples. Its fixtures and original headphone illustration ship only in `src/debug`. Data and actions stay in the Compose UI. The fixture image is original vector-like raster art drawn locally for this project. Build with blank client configuration for verification. The showcase uses local drawable images and works without client configuration. The production activity continues to require authorized configuration.

## Open the showcase

Install the debug APK on the approved emulator. Run the following in PowerShell. The supported pages run from 0 to 4 for Foundations, Products, Navigation, Forms and Feedback.

```powershell
$adb = Join-Path $env:LOCALAPPDATA 'Android/Sdk/platform-tools/adb.exe'
& $adb -s emulator-5554 install -r app/build/outputs/apk/debug/app-debug.apk
& $adb -s emulator-5554 shell am start -S -W -n ir.truelearn.digikala/.debug.DesignShowcaseActivity --es locale fa --ei page 1 --ez dark false --ef fontScale 1.0
```

Use `locale en` for English LTR, `dark true` for the dark palette and `fontScale 1.5` for an enlarged showcase. Open Android Studio previews from `DesignShowcaseActivity.kt` for compact and representative product states.

## Scope of verification

The captures use the Android 13 Pixel 6a emulator with synthetic data. Generated PNGs are kept under `app/build/outputs/design-system/` and ignored by Git. Compare Persian and English navigation, mixed-script text, card and image proportions, line breaks, status bar legibility, focus/keyboard, and loading, confirmation and sheet states.

Device playback with TalkBack, tablets, landscape and configured live storefront and payment flows require separate verification. The phase uses established regression fixtures for Retrofit, AES, Room and checkout protections and never places a real order.

## Screenshot index

Captures use Pixel 6a, Android 13 (API 33), 1080 × 2400 pixels, density 420 dpi. All examples use synthetic data. Default font scale is 1.0.

| PNG files | Theme | Locale | Scale | Content |
| --- | --- | --- | --- | --- |
| `fa-light-foundations.png` | Light | Persian RTL | 1.0 | Semantic colors, type, spacing and corners |
| `fa-light-products.png`, `fa-light-product-variants.png`, `fa-light-product-options.png` | Light | Persian RTL | 1.0 | Product cards, prices, image and fallback, swatches |
| `fa-light-navigation.png` | Light | Persian RTL | 1.0 | Search, back arrow, categories and bottom navigation |
| `fa-light-controls.png`, `fa-light-selection.png` | Light | Persian RTL | 1.0 | Buttons, quantity, chips and selection controls |
| `fa-light-address-form.png`, `fa-light-form-keyboard.png` | Light | Persian RTL | 1.0 | Profile/address form, field error and keyboard |
| `fa-light-feedback.png`, `fa-light-feedback-actions.png` | Light | Persian RTL | 1.0 | Loading, basket empty state, error, offline and setup |
| `fa-light-confirmation.png`, `fa-light-bottom-sheet.png` | Light | Persian RTL | 1.0 | Confirmation and modal sheet |
| `en-light-navigation.png` | Light | English LTR | 1.0 | English storefront navigation and categories |
| `en-dark-feedback.png` | Dark | English LTR | 1.0 | Loading and feedback |
| `fa-dark-products-font150.png` | Dark | Persian RTL | 1.5 | Product layout, fonts, price and discount |

Initial review found that selected and unselected tabs used the same emphasis. The tab row now uses muted inactive labels and an action-colored active label and indicator. Selection rows now announce their label and state together and accept taps on the text. The basket badge example uses digits for the selected language. Capture waits for the activity launch animation and local image rendering before saving the initial view of each page.

## Build, regression and isolation

Verified on JDK 17.0.14 and Gradle 8.9 with blank client configuration. The Gradle wrapper version check, `help`, `:app:assembleDebug`, `:app:testDebugUnitTest`, `:app:lintDebug` and `:app:connectedDebugAndroidTest` succeeded using the existing Google Maven CDN opt-in and warmed caches.

- All 36 prior JVM tests and 10 prior Android tests passed. The new contrast test and six Compose tests passed, for totals of 37 JVM and 16 Android tests.
- The Compose tests cover enabled, disabled and loading states, bounded quantities, RTL ordering, 48 dp targets, an image-less dark card at 150% font scale, a 3 billion Toman price, optional metadata, retry and password semantics and an accessible labeled checkbox.
- Lint reported zero errors, 386 warnings and five informational findings. Of the warnings, 248 flag temporary Material 2 and Material 3 coexistence and 138 are other warnings. The nine screen configuration measurement warnings were removed.
- The 29 Retrofit contracts, request serialization and AES regression fixtures passed. Room remains at version 2 with identity `32b8ebf70965e6a728c82d488805a965`. The 1→2 migration passed on the emulator. Data models, network interfaces, repositories, session storage, the production manifest and payment verification code match the previous checkpoint.
- `:app:processReleaseMainManifest` and `:app:compileReleaseKotlin` succeeded using the pinned Napier release artifact from Maven Central. Verification found the showcase in the debug output and excluded it from the release manifest, Kotlin classes and packaged resources. The debug Activity has no production graph, session, repository or payment bindings.

## Phase 5A

See [Home redesign](HOME_REDESIGN.md) for the preview entry point and Home screenshot index.

## Phase 5B

See [category and listing redesign](CATEGORY_LISTING_REDESIGN.md) for the standalone debug entry, scroll and paging states, and screenshot index.

## Phase 5C

See [Product Details redesign](PRODUCT_DETAILS_REDESIGN.md) for the debug entry point, synthetic scenarios and screenshot index.

## Phase 5D

See [Basket and checkout redesign](BASKET_CHECKOUT_REDESIGN.md) for the debug entry point, screenshot index and visual corrections.

## Phase 5E

See [authentication redesign](AUTHENTICATION_REDESIGN.md) for debug scenarios and device evidence.
