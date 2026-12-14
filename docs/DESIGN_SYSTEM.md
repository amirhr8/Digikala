# Storefront design system

The storefront uses a Persian-first Material 3 theme with restrained borders, compact but readable hierarchy, and an independent visual identity. The rose and teal direction is provisional. See [visual references](DESIGN_REFERENCE.md) for what the public listings establish.

## Architecture and migration

The app module owns `core/designsystem/theme` (semantic tokens, typography, shapes and theme) and `core/designsystem/component` (state and callback driven UI). Components have no feature ViewModel, repository, Room, DataStore, backend configuration or navigation controller dependency. The legacy `ui/theme` adapter installs both themes so Material 2 screens can coexist with the migrated Material 3 root scaffold, navigation, controls and feedback. Keep existing route and feature ownership in `navigation/` and `feature/`.

The Compose BOM 2025.05.01 supplies Material 3 1.3.2. Dynamic wallpaper colors are disabled. System day/night selects explicitly designed palettes. The provisional light colors are shown below. Full light and dark values live in `DesignTokens.kt`.

| Role | Light | Dark | Use |
| --- | --- | --- | --- |
| Brand | `#EF4056` | `#FF7890` | Identity accent |
| Action | `#BD2445` | `#FF8FA3` | Primary action |
| Accent | `#137B87` | `#7ED7DF` | Secondary emphasis |
| Canvas | `#F7F5F5` | `#17151B` | Screen background |
| Surface | `#FFFFFF` | `#211E27` | Cards and controls |
| Ink | `#23253F` | `#F4EDF5` | Primary text |
| Muted | `#575A6D` | `#C9BECE` | Supporting text |
| Border | `#E1DCE1` | `#514858` | Decorative dividers |
| Outline | `#817781` | `#A398A8` | Interactive boundaries |
| Discount | `#AD2344` | `#FF8FA3` | Discount labels |
| Success | `#206638` | `#9FDBA6` | Success and availability |
| Warning | `#805612` | `#FFCF85` | Warning and ratings |
| Error | `#B42330` | `#FFB4B7` | Error messaging |
| Information | `#155E75` | `#9DD9F0` | Information |

Use explicit on-colors for action and discount labels. Pair validation and availability with text or icon semantics. Decorative borders and the identity accent serve different roles from readable labels and actionable boundaries.

## Typography and geometry

Vazirmatn 33.003 regular, medium and bold uses the SIL Open Font License 1.1. The license ships at `app/src/main/assets/licenses/Vazirmatn-OFL.txt`. The previous IRANYekan assets had no recorded redistribution license. Vazirmatn covers Persian and mixed Latin text. Compose roles use zero added tracking and scalable sp.

| Role | Size / line height | Use |
| --- | --- | --- |
| Headline small | 20 / 30 | Screen title |
| Title large | 18 / 28 | Section title |
| Title medium | 15 / 24 | Product title and price |
| Body medium | 14 / 23 | Body and form messages |
| Body small | 12 / 20 | Supporting or original price |
| Label large | 14 / 22 | Buttons |
| Label medium | 12 / 19 | Navigation, badges and captions |

Use spacing 4, 8, 12, 16, 20, 24, 32 and 48 dp. Corners are 4, 8, 12, 16 and 24 dp. Interactive components target 48 dp minimum, common icons 24 dp, search 56 dp minimum, thumbnails 88 dp, grid minimum 148 dp and showcase content maximum 840 dp. Preserve start/end alignment, use AutoMirrored directional glyphs and let product titles wrap. Use weight, adaptive grids and parent bounds. Reserve bottom action height through layout. Consume scaffold padding once and apply IME padding at the content boundary.

Motion uses ordinary Material interactions and a 140 ms selection token. The 200 ms appearance token is available for future content transitions. Animation must be visual only. Keep network, payment and navigation actions on explicit state and callbacks.

Use localized labels and meaningful control descriptions, suppress decorative image announcements, preserve keyboard focus and test increased font scale. Continue to feed formatted Toman values into shared UI using existing Long arithmetic and `DigitHelper`. Preserve the existing Rial conversion at the checkout/payment boundary.

## Home application

The `ShopCompactProductCard` uses the image and price components with two reserved title lines and a consistent card footprint. The navigation bar uses a thin top marker, localized badge text and a selectable row. See [the Home redesign](HOME_REDESIGN.md).

## Catalog application

Catalog uses the existing compact card and price logic. Its listing variation reserves space for supplied seller and rating metadata. The adaptive grid and selected category states are described in [category and listing redesign](CATEGORY_LISTING_REDESIGN.md).

## Product Details application

The detail page uses the shared imagery, price, rating, section and action components with a responsive purchase bar. See [Product Details redesign](PRODUCT_DETAILS_REDESIGN.md).

## Authentication fields

The shared outlined field accepts IME actions, logical credential direction, read-only review and a localized password visibility control. See [authentication redesign](AUTHENTICATION_REDESIGN.md).
