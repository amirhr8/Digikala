# Home and main navigation redesign

Phase 5A replaces Home's inconsistent cards, screen-fixed sizing, duplicate local loading flags and silent per-section failures with a Persian-first catalog feed. The previous hero stretched images and wrote pager state while composing. Its center banners could index beyond a short response. The fixed-height navigation came from the stock Material 3 component.

## Reference and scope

The provisional direction follows the Persian storefront hierarchy visible in public listings and the publisher's mobile introduction. Cafe Bazaar listed 3.2.4-CB on December 13, 2026, but its accessible listing supplied version and scope rather than usable current app screenshots. Myket links to an older 3.2.3-MK gallery, and its asset URLs did not yield an inspectable image in the reference session. Owner captures were unavailable. See [visual references](DESIGN_REFERENCE.md). The redesign uses the project's own palette and geometry. Current official app comparison requires verified screenshots.

## Backend mapping

| Existing response | Home presentation and interaction |
| --- | --- |
| Slider | Swipe-only responsive hero with stable aspect ratio and a labeled position indicator. A single banner has no pager indicator. The prior presentation had no banner action. |
| Categories | Horizontal, labeled shortcuts using backend-supplied names and images. A shortcut opens the existing Category tab via its saved navigation stack. The response exposes a document ID but does not establish a mapping to the listing's catalog keys. |
| Amazing products | Branded promotional row using valid server-provided discounts and the same Long discount calculation. |
| Supermarket amazing products | Secondary-color promotional collection with the same product and money rules. |
| Four proposal banners | Compact horizontal image shelf. |
| Center banners | Inline image panels between product collections. Rendering uses bounds-safe access and handles fewer than five images. |
| Bestselling products | Standard compact card collection. |
| Most favorite products | Standard compact card collection. |
| Most visited products | Standard compact card collection. |
| Most discounted products | Standard compact card collection. |
| Existing service shortcuts | Lazy row of the eight previous links to the existing WebView route. URL validation continues in the existing WebView. |

Products open the existing Product Details route using their server ID. No collection destination exists for View All. Home search is an explicitly unavailable visual header. The API has no search endpoint or trusted offer expiry in the Home response. No countdown, stock or urgency estimates appear.

## Rendering and navigation

HomeRoute collects the unchanged ViewModel lifecycle-aware StateFlow and forwards callbacks to existing routes. HomeScreen is the shared stateless renderer for production and debug fixtures. Pull-to-refresh and retry call the existing guarded refresh. Individual empty sections collapse, available sections remain visible on partial failure, and a compact recovery block exposes retry. Cold loading uses placeholders sized for the banner and cards.

Home uses Vazirmatn and the existing design tokens. Horizontal shelves limit content to the available viewport and preserve lazy scroll state. Compact cards reserve two title lines, align price and discount metadata, and use the shared Coil fallback. Wide layouts center the feed and keep a maximum readable width. Larger font scale widens cards. The bottom bar uses the same four tabs, selected semantics, a thin active indicator, localized badge digits and a 99+ overflow cap. Scaffold content consumes system padding once. Application authentication, payment routes, WebView host rules and all data sources remain under their existing owners.

The redesigned Home renderer and active main navigation use Material 3. Legacy consumers outside the phase still use Material 2. Some superseded Home source files are retained for review, including the shared legacy card still used by Product Details.

## Device verification

Use the approved Pixel 6a Android 13 emulator with blank client configuration. The debug-only activity renders production `HomeScreen` with in-memory fixture state and inert callbacks. Its two locally drawn banner illustrations and the existing project resources are debug inputs. The production missing-configuration path is verified separately.

```powershell
$adb = Join-Path $env:LOCALAPPDATA 'Android/Sdk/platform-tools/adb.exe'
& $adb -s emulator-5554 install -r app/build/outputs/apk/debug/app-debug.apk
& $adb -s emulator-5554 shell am start -S -W -n ir.truelearn.digikala/.debug.HomePreviewActivity --es locale fa --es state full --ez dark false --ef fontScale 1.0
```

The `state` extra accepts `full`, `loading`, `partial`, `empty`, `error` or `missing`. Use `--ez narrow true` to constrain the viewport to 320 dp. For verification, the 150% case combines the 320 dp viewport and dark mode. The production launcher keeps the normal configuration gate.

The initial Pixel 6a review found low-contrast category glyphs and awkward tab-label wrapping at 320 dp and 150% font scale. The correction uses the semantic accent for outlined category and basket glyphs, a consistent 24 dp glyph size, and shorter localized Catalog and Account labels. The English pass exposed uneven card heights when a large price put the unit on a second line. Compact prices now reserve two lines and a regression test checks their row alignment.

| Local captures under `app/build/outputs/phase5a/` | Locale, theme and content |
| --- | --- |
| `startup-missing-configuration.png` | Production configuration gate, emulator default locale |
| `fa-light-01-home.png`, `fa-light-02-scroll.png` through `fa-light-07-scroll.png` | Persian RTL, light, 100%. Scroll sequence from hero and categories through offers, standard collections and linked services. |
| `fa-light-loading.png`, `fa-light-error.png`, `fa-light-empty.png`, `fa-light-missing-banner.png` | Persian RTL, light, 100%. Loading, retry, empty state and single banner fallback. |
| `en-light-partial.png`, `en-light-partial-retry.png` | English LTR, light, 100%. Partial feed, large badge and retry. |
| `fa-dark-home.png` | Persian RTL, dark, 100%. Home and navigation. |
| `en-light-landscape.png` | English LTR, light, 100%. 2400 × 1080 pixels. The banner extends below the initial landscape viewport and remains reachable by vertical scrolling. |
| `fa-dark-narrow-150.png`, `fa-dark-narrow-150-offers.png` | Persian RTL, dark, 150%, 320 dp viewport. Navigation, large prices, wrapped titles and fallback product image. |

The preview screenshots use synthetic data. Portrait captures are 1080 × 2400 pixels, density 420 dpi, API 33. Generated images are ignored by Git. The three initial diagnostic captures are retained in the `before-corrections/` subdirectory.

## Executed regressions

- Gradle 8.9 with JDK 17.0.14 completed the wrapper version check, `help`, `:app:assembleDebug`, `:app:testDebugUnitTest`, `:app:lintDebug`, and `:app:connectedDebugAndroidTest` with blank client configuration. The Google Maven CDN option and existing dependency stack were preserved.
- All 37 JVM and 25 device tests passed, including the 53 baseline tests and nine new Home Compose tests for product and category callbacks, missing media, Long prices, passive search, loading, empty and partial failure, localized retry, bottom navigation, RTL order and badge overflow.
- Lint reported zero errors, 389 warnings and five informational findings. Coexistence warnings stayed at 248. The difference from Phase 4 is three additional unused-resource warnings. The active Home renderer and bottom navigation have no Compose Material 2 widget imports. The shared icon library and remaining legacy feature compositions retain their existing dependencies. Superseded Home-only compositions were kept after automated review rejected grouped deletion of tracked source.
- Release manifest processing and unsigned Kotlin compilation succeeded. The preview Activity and package are absent from its manifest and Kotlin output, and fixture images are absent from its packaged resources. The debug output includes the preview entry point.
- All 29 Retrofit contracts and serialization regressions passed. The generated Room version 2 identity remains `32b8ebf70965e6a728c82d488805a965`, and the instrumented migration 1→2 passed. AES fixtures and session/payment regression tests passed. The Home ViewModel, backend contract, Room and checkout code match checkpoint `c62e539`.

Configured storefront behavior, real provider responses, current official mobile fidelity and TalkBack playback require separate verification.
