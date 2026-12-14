# Refactoring roadmap

Keep the existing single app module, backend and payment integration. Land changes in small reviews with measurable acceptance criteria. Start with a runnable build so modernization can be assessed against the existing feature set.

| Phase | Work | Exit criteria |
|---|---|---|
| 1. Establish the baseline | Clone and branch, inventory the code and Git history, document the client contract, externalize client and signing configuration, remove tracked artifacts and sensitive logging, attempt the baseline. | Branch and documentation are available. Ignore rules, request inventory and configuration are checked. Build environment and test gaps are recorded. |
| 2A. Recover the build | Establish JDK 17, SDK 34 and trusted repository access. Repair the existing JUnit tests, build the debug APK, run lint and smoke-test startup on an emulator. Record the setup and results in the [build baseline](BUILD_BASELINE.md). | The wrapper resolves dependencies, produces a debug APK and runs unit tests and lint. Phase 1 security and Android backend contracts are verified. |
| 2B. Pin behavior | Add the [credential-free regression suite](TESTING_STRATEGY.md), Retrofit snapshot, Room 1→2 migration check and accessible startup and callback smoke tests. | Debug build, JVM tests and lint run with the pinned toolchain. Device tests exercise isolated storage, cryptography and startup. The [matrix](REGRESSION_TEST_MATRIX.md) records configured navigation and integration gaps. |
| 2C. Update the technology stack | Upgrade the wrapper, Kotlin, compiler plugins, Compose BOM, AndroidX, infrastructure and test dependencies in verified stages. [Dependency matrix](DEPENDENCY_COMPATIBILITY_MATRIX.md) | Debug build, 17 JVM tests and six device tests pass. Lint has zero errors and the API snapshot and Room identity match Phase 2B. |
| 3. Harden session, payment and data flows | Move session and preference reads into lifecycle-owned async state. Review backup exclusions and migrate persisted data compatibly. Document payment state transitions, validate callbacks against the pending order, make side effects execute once and handle confirmation errors and cancellation. Coordinate credential hygiene with the owner. | Existing data survives upgrades or follows an approved re-authentication path. Authorized tests cover process death, duplicate callbacks, payment decline, verify/confirm failure and recovery. The cart stays recoverable until confirmation is resolved. |
| 4. Modernize UI foundations | Use supported implementations for Accompanist APIs. Establish Material 3 tokens, edge-to-edge treatment, Persian typography, RTL behavior and reusable cards, app bars and screen states. Keep route identifiers and ViewModel state boundaries small. | The compatibility suite passes. Existing min SDK behavior and both languages are verified. Components support font scaling, accessible semantics and touch targets. |
| 5. Redesign by feature | Start with Home and catalog, then product detail and comments, then basket and checkout, including delivery and payment result. Continue with the remaining account and order features in a separately approved slice. Use Digikala-inspired shopping patterns with distinct visual identity and owned assets. | Each slice preserves its flows, loading and retry behavior, navigation and saved data. Persian RTL and English LTR are checked on representative viewport sizes. |
| 6. Measure and package | Capture startup and scrolling baselines on a release-like build. Fix trace-backed issues, review resolved dependencies and lint, and prepare portfolio screenshots and setup documentation. | Report before/after metrics, release build and signing verification, feature coverage and known constraints. Publish assets only after credential and distribution review. |

## After Phase 2C

1. Use the [regression suite](TESTING_STRATEGY.md) with the [updated build baseline](BUILD_BASELINE.md) as the gate for the next authorized phase.
2. Resolve the [known issues](KNOWN_ISSUES.md) and review gaps in startup re-authentication, encrypted persistence and payment returns before refactoring those paths.
3. Use the [backend contract](BACKEND_CONTRACT.md) to review wire behavior with the owner. Confirm the authorization and payment test environments, resolve Postman drift and coordinate remediation for the historically exposed material.

## Review criteria for later phases

- Compare captured requests, responses and serialization before and after each integration-facing change.
- Include Persian and English screenshots or emulator evidence for visual changes. Exercise restart, rotation and the back stack for new navigation or payment state.
- Track maintainability and performance with evidence from tests and traces. Keep the module count and dependencies justified by the feature work.
- Record changed behavior, verification and remaining gaps in each review. Keep credentials, payment references and personal data out of screenshots, logs and fixtures.

## Phase 2D checkpoint

The [security remediation report](SECURITY_REMEDIATION.md) records the focused payment, image, amount, session and Android hardening. Phase 3 may proceed incrementally with the regression suite. Production payment readiness requires the server-side verification listed in the report.

## Phase 3 checkpoint

Use the [architecture](ARCHITECTURE.md) and [migration verification](ARCHITECTURE_MIGRATION.md) for feature ownership. Phase 4 can begin with shared components and existing Material 2 behavior as its baseline. Configured visual parity and payment validation remain authorized integration checks.

## Phase 4 storefront foundation

See the [design system](DESIGN_SYSTEM.md), [visual verification](VISUAL_VERIFICATION.md) and [screen redesign roadmap](UI_REDESIGN_ROADMAP.md). Use these shared components for subsequent screen work.

## Phase 5D checkpoint

The [basket and checkout redesign](BASKET_CHECKOUT_REDESIGN.md) records the Material 3 commerce screens, the preserved payment workflow, and the local regression and emulator evidence.
