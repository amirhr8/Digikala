# Screen redesign roadmap

Phase 4 introduces the shared visual language, migrates app-level UI and selected reusable entry points, and verifies isolated component rendering. Phase 5 requires its own approval.

| Order | Area | Work for Phase 5 |
| --- | --- | --- |
| 1 | Home and Category | Replace one-off sections with semantic surfaces, section headers, carousels and adaptive catalog layouts while preserving supported destinations. |
| 2 | Product Details and Favorites | Use the shared media, pricing, availability and favorite controls, with gallery and long-content states. Verify RTL image order and list restoration. |
| 3 | Basket and Checkout | Compose narrow and large-font layouts around the shared action/price footer. Migrate delivery and purchase sheets while preserving all account, cart, order and callback checks. |
| 4 | Profile, Authentication, Orders, Addresses and Settings | Replace remaining legacy shells and style constants. Verify focus traversal, keyboard interactions, localization, and account and address transitions. |
| 5 | Consolidation | Remove the Material 2 adapter and dependencies once production usages are gone. Verify the smallest supported window, landscape, tablets, screen readers and configured flows in an authorized environment. |

Material 2 remains in many feature-local lists, text and layouts, in some overlays and top bars, and compatibility color/typography APIs. Material icons remain reusable independently of the theme. The shared feedback component already covers startup and Favorites states. Migrate existing state-driven feature errors as each feature is redesigned.

The available public mobile references establish a provisional direction. Refresh the reference using current owner-provided screenshots or recordings if they become available. Keep backend contracts and Phase 2D and 3 protections throughout.

## Phase 5A

The Home and application shell redesign is recorded in [Home redesign](HOME_REDESIGN.md). Deeper screen redesign and configured storefront verification continue in separately approved work.

## Phase 5B

Category browsing and the existing primary and subcategory product listings use the shared design system. See [category and listing redesign](CATEGORY_LISTING_REDESIGN.md).

## Phase 5C

The product page and its supported detail destinations use the shared design system. See [Product Details redesign](PRODUCT_DETAILS_REDESIGN.md).

## Phase 5D

Basket, Checkout, Delivery Selection and Payment Result use Material 3. See [Basket and checkout redesign](BASKET_CHECKOUT_REDESIGN.md). The account, order and callback protections remain in force.

## Phase 5E

The two-step signed-out Profile flow uses the Material 3 design system. See [authentication redesign](AUTHENTICATION_REDESIGN.md).
