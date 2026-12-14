# Authentication redesign

Phase 5E is based on `5575dde`. The previous signed-out Profile used a large illustration, inactive header actions, unlabeled or visually muted inputs, and transient toasts. Its `RegisterScreen` was the password step for the same sign-in request. The redesigned form keeps the two steps and the Profile destination with Material 3 fields, explicit labels, compact text branding, and inline feedback.

## Client capabilities

| Operation | Existing contract and Phase 5E behavior |
| --- | --- |
| Identify an account | The first step accepts the existing Iranian mobile-number check (11 digits beginning with `09`) or Android's email validator. The identifier is passed verbatim as `LoginRequest.phone`. The email input keyboard also allows entering a mobile number. |
| Sign in / existing registration entry | The second step accepts a nonblank password of at least six characters. Both entry labels in the old UI mapped to the same `POST v1/login` with `phone` and `password`. The client has no separate registration request or documented account provisioning guarantees. No extra fields are requested. |
| Restore a session | Startup restores the existing encrypted preferences and reuses the same login request for reauthentication. It applies the response only when the expected prior identity, token and password still match. |
| Sign out | Local logout cancels outstanding profile work and removes the existing session fields together. |
| OTP, email verification, password reset and provider sign-in | The Retrofit client has no corresponding operations. |

## Forms and navigation

The shared outlined field handles visible labels, inline validation with polite announcements, read-only identifier review, password masking and a labeled 48 dp visibility control. Credential text runs left to right inside the localized field. Inputs retain their original characters and selection, including leading and trailing spaces in accepted passwords. The page uses a scrollable 480 dp maximum-width column and consumes available IME insets. Next runs the same local validation as Continue. Done and the primary button call the same submit handler, with the existing ViewModel job guarding duplicate requests.

The signed-out Profile route is the same entry for the basket and product review actions. Successful sign-in updates the existing session and displays Profile. Returning to the basket retains its own checkout action. There is no automatic order submission after sign-in. Favorites remain a local list reached through the signed-in Profile menu. The password step supports editing the identifier and Android Back. Leaving the guest form clears its transient state and cancels pending manual sign-in.

The app presents localized connectivity, rejected sign-in and unavailable messages based on existing failure categories. Server response text is never rendered. Password visibility and validation state use in-memory Compose state. The ViewModel holds input only during the guest flow and clears it on departing or exchanging account identity. Failed requests can be retried explicitly.

## Security and verification boundaries

Retrofit, authentication headers, DTO mappings, TLS, Room, session storage, and the payment flow are outside the UI change. The storage format remains AES/CBC with existing app-configured key and IV for installed-data compatibility. The original password remains reversibly encrypted in the app-private preferences file because startup reauthentication needs it. Backup exclusions and conditional refresh writes remain in effect. Isolated client tests do not establish production service security or demonstrate account provisioning.

`AuthenticationPreviewActivity` passes synthetic in-memory state and callbacks to the same renderer. The debug entry point uses no repository, authentication network call, or persistent session. Supported scenes include `empty`, `populated`, `invalid`, `password`, `password-invalid`, `hidden`, `visible`, `loading`, `rejected`, `network`, `success`, `keyboard`, and `password-keyboard`.

## Executed local verification

- Gradle 8.9 with JDK 17.0.14 assembled the Debug app and instrumentation APKs offline with blank configuration and the existing Google Maven CDN option. The instrumentation APK includes three new authentication tests. No instrumentation session ran in Phase 5E.
- All 46 JVM tests passed with no failures or skips. This includes the 45 baseline tests and a new test that exercises duplicate submission, cancellation and credential cleanup with a delayed isolated response.
- Android Lint completed with zero errors, 358 warnings and one informational finding. The Phase 5D baseline was 356 warnings and one informational finding. Material 2/3 coexistence warnings fell from 164 to 157. Lint rules were kept enabled.
- Unsigned Release Kotlin compilation and manifest processing succeeded. The release manifest, Kotlin output and packaged resources exclude the debug authentication preview.
- The 29-contract Retrofit snapshot and wire serialization fixtures passed. Source comparison against `5575dde` preserved transport, repositories, startup restoration, AES configuration and implementation, Room, production graph and payment sources. The generated Room version 2 identity is `32b8ebf70965e6a728c82d488805a965`. The AES known-vector and Room 1→2 device tests remain at their verified Phase 5D baseline.

## Device verification

After reviewing the attachment, the user limited this turn to local checks and changes. The device suite, keyboard-visible and responsive screenshot captures, visual correction pass, and on-device accessibility review were outside the final scope. No Phase 5E screenshot was captured in `app/build/outputs/phase5e/`. The preview scene list above documents the available isolated cases. The device and visual acceptance checks remain open before a full Phase 5E sign-off or Phase 5F readiness claim.
