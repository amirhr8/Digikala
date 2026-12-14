# Storefront component catalog

| Source | Components | State and usage |
| --- | --- | --- |
| `ShopControls.kt` | Primary, secondary, outlined, text and icon buttons, quantity stepper, selection/filter chips, radio, checkbox, switch | Loading buttons retain their label, announce loading and disable clicks. Pass allowed quantity bounds and the localized quantity. |
| `ShopControls.kt` | Text, password, phone and multiline address fields | Supply a translated label and an optional existing validation error. Phone opens the phone keyboard and passwords are masked. |
| `ShopNavigation.kt` | Search header, top bar, back action, bottom navigation, tabs, badge, section header | Supply selection and callbacks. Search can be a visual header where no search route exists. Use stable IDs from the caller. |
| `ShopProduct.kt` | Vertical, horizontal, grid, promotional and bestseller cards, Coil image, title, price, strikethrough, discount, rating, favorite, swatch, availability | Supply optional values only when available from the source. Price uses Long and existing formatting. Coil accepts a local drawable or nullable URL and shows the shared fallback for pending, empty and failed images. Images fit their frame. |
| `ShopCategory.kt` | Shortcut, category icon, circular category, grid and subcategory row | Caller supplies label, painter and destination callback. |
| `ShopFeedback.kt` | Skeleton/loading, empty, retry/error, offline, configuration, snackbar, confirmation and modal bottom sheet | Provide state-specific text and an optional retry action. Retry, confirmation and dismissal are explicit callbacks. |

Product images incorporated into a labeled card are decorative. Standalone images take a meaningful description when they convey information. Unavailable optional price, rating, stock and seller metadata should be omitted. Accessibility verification covers 48 dp stepper targets, state and password semantics and retry dispatch. See [visual verification](VISUAL_VERIFICATION.md) for emulator coverage.

## Home components

The Home renderer uses the shared compact product card, passive search header, semantic section titles and state feedback. Its feature-local banner pager, category shortcuts and service row receive explicit models and callbacks. See [the Home redesign](HOME_REDESIGN.md).

## Catalog components

Category browsing uses lightweight semantic primary selectors, subcategory tiles and adaptive grids. Listing layouts reuse the compact product card with optional catalog details and state-specific Paging feedback. See [category and listing redesign](CATEGORY_LISTING_REDESIGN.md).

## Product Details components

Product Details uses a manual Foundation gallery, labeled color chips, responsive purchase bar, native description and specification sections, and observed price history. See [Product Details redesign](PRODUCT_DETAILS_REDESIGN.md).

## Basket and checkout components

Shared Material 3 components cover tabs, product media, feedback, controls and the delivery sheet. The feature's commerce panels and measured footer present exact Toman amounts from the existing basket and checkout state. See [Basket and checkout redesign](BASKET_CHECKOUT_REDESIGN.md).
