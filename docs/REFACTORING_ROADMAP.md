# Refactoring roadmap

Keep the existing single app module, backend and payment integration. Land changes in small reviews with measurable acceptance criteria. Start with a runnable build so modernization can be assessed against the existing feature set.

| Phase | Work | Exit criteria |
|---|---|---|
| 1. Establish the baseline | Clone and branch, inventory the code and Git history, document the client contract, externalize client and signing configuration, remove tracked artifacts and sensitive logging, attempt the baseline. | Branch and documentation are available. Ignore rules, request inventory and configuration are checked. Build environment and test gaps are recorded. |
| 2A. Recover the build | Establish JDK 17, SDK 34 and trusted repository access. Repair the existing JUnit tests, build the debug APK, run lint and smoke-test startup on an emulator. Record the setup and results in the [build baseline](BUILD_BASELINE.md). | The wrapper resolves dependencies, produces a debug APK and runs unit tests and lint. Phase 1 security and Android backend contracts are verified. |
| 2B. Pin behavior | Add representative Gson and Retrofit request tests with synthetic values, a Room 1→2 migration check, navigation smoke tests and a reproducible CI baseline. | Contract tests cover headers, token placement, order DTOs, amount conversion and both gateway calls. Authorized device checks cover both languages, catalog, login, cart and addresses. Checkout uses the authorized test environment. |
| 3. Harden session, payment and data flows | Move session and preference reads into lifecycle-owned async state. Review backup exclusions and migrate persisted data compatibly. Document payment state transitions, validate callbacks against the pending order, make side effects execute once and handle confirmation errors and cancellation. Coordinate credential hygiene with the owner. | Existing data survives upgrades or follows an approved re-authentication path. Authorized tests cover process death, duplicate callbacks, payment decline, verify/confirm failure and recovery. The cart stays recoverable until confirmation is resolved. |
| 4. Modernize toolchain and UI foundations | Update the Gradle/AGP and Kotlin/KSP/Compose combinations in reviewable increments. Use supported implementations for Accompanist APIs. Establish Material 3 tokens, edge-to-edge treatment, Persian typography, RTL behavior and reusable cards, app bars and screen states. Keep route identifiers and ViewModel state boundaries small. | Clean build and compatibility tests pass after each upgrade. Existing min SDK behavior and both languages are verified. Components support font scaling, accessible semantics and touch targets. |
| 5. Redesign by feature | Start with Home and catalog, then product detail and comments, basket and favorites, profile and addresses, then checkout and order confirmation. Use Digikala-inspired shopping patterns with distinct visual identity and owned assets. | Each slice preserves its flows, loading and retry behavior, navigation and saved data. Persian RTL and English LTR are checked on representative viewport sizes. |
| 6. Measure and package | Capture startup and scrolling baselines on a release-like build. Fix trace-backed issues, review resolved dependencies and lint, and prepare portfolio screenshots and setup documentation. | Report before/after metrics, release build and signing verification, feature coverage and known constraints. Publish assets only after credential and distribution review. |

## Phase 2B priorities

1. Reproduce the [Phase 2A build](BUILD_BASELINE.md) on a clean JDK 17 and SDK 34 environment. Make the same assemble, test and lint checks available in CI.
2. Characterize existing behavior before refactoring it. Prioritize login and startup re-authentication, active and saved carts, addresses, storefront failure mapping and the payment return path.
3. Use the [backend contract](BACKEND_CONTRACT.md) to review wire behavior with the owner. Confirm the authorization and payment test environments, resolve Postman drift and coordinate remediation for the historically exposed material.

## Review criteria for later phases

- Compare captured requests, responses and serialization before and after each integration-facing change.
- Include Persian and English screenshots or emulator evidence for visual changes. Exercise restart, rotation and the back stack for new navigation or payment state.
- Track maintainability and performance with evidence from tests and traces. Keep the module count and dependencies justified by the feature work.
- Record changed behavior, verification and remaining gaps in each review. Keep credentials, payment references and personal data out of screenshots, logs and fixtures.
