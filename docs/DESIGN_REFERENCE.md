# Design references and migration plan

Reviewed on December 12, 2026.

| Source | Evidence | Confidence |
|---|---|---|
| [Digikala on Cafe Bazaar](https://cafebazaar.ir/app/com.digikala) | Developer listing for 3.2.4-CB, updated 17 Azar 1405. The listing describes catalog browsing, product media, pricing, suggestions and promotions. Its public text view did not expose a usable set of current screenshots. | High for version metadata and product scope. Low for exact visual details. |
| [Digikala on Myket](https://myket.ir/app/com.digikala) | Developer listing for 3.2.3-MK, updated 5 Mordad 1405, with seven linked mobile screenshots. The separate image request failed during TLS negotiation in this environment. No APK was requested. | Medium for the older mobile gallery and catalog inventory. Visual detail and parity are unverified. |
| [Official mobile-app introduction](https://www.digikala.com/landings/new-app/) | Publisher emphasis on search, catalog variety, mobile offers and order-status visibility. | High for product priorities. Promotional art is not a precise design specification. |
| [Official storefront](https://www.digikala.com/) | Search and category routes, promotion hierarchy and Persian-first commercial language. | Medium for patterns shared by storefronts. Mobile dimensions cannot be inferred. |

Current official mobile recordings and owner-supplied reference captures were unavailable. The design direction is provisional and visually distinct. It uses a rose action color, soft rose surfaces, ink text, restrained 8–16 dp rounding and an original debug product illustration. The project does not ship assets from these reference pages.

Before migration, the app root used the starter purple/teal Material 2 scheme, hardcoded components and viewport-height assumptions. The bundled IRANYekan files had no redistribution license in the checkout. The phase introduces an OFL font and a Material 3 color hierarchy, then components, a debug showcase, and selective shared integration. Feature-specific visual redesign follows in Phase 5.

Use the current app or owner-approved mobile recordings in Phase 5 to review density, hierarchy, motion, gallery behavior and real redirects. Treat color, radius, icon size and interaction timing as app-owned provisional tokens.
