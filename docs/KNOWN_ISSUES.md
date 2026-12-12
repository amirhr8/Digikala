# Known issues and Phase 2D status

| Severity | Status | Issue and remaining work |
|---|---|---|
| High | Partially mitigated | Payment status, Authority binding and duplicate callback handling are enforced by Android. Verify backend order ownership, amount binding, idempotency and reconciliation before production use. |
| High | Blocked | Historical credential and signing exposure requires owner coordination with the issuers and distribution service. |
| Medium | Resolved | Empty product image lists no longer prevent basket insertion, favorite selection, gallery display or comment navigation. |
| Medium | Resolved | Prices above the 32-bit range format and total with checked Long arithmetic. Values outside the supported range are rejected without narrowing. |
| Medium | Partially mitigated | Session data is excluded from backup and removed on logout. The existing startup refresh still requires reversibly encrypted credentials pending an approved auth migration. |
| Medium | Partially mitigated | WebView validates main-frame destinations and restricts local access. Verify configured storefront redirects in an authorized environment. |
| Low | Deferred | Remaining visual lint warnings and related layout debt are tracked in the roadmap. |

See the [security remediation report](SECURITY_REMEDIATION.md) for root causes, implementation and manual checks.
