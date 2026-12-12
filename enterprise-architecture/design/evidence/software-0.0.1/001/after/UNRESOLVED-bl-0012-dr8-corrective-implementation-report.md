# BL-0012 DR-8 Corrective Implementation Report

## Report provenance and disposition

- **Target:** Software HCRL `software-0.0.1/001`, DR-8; remains pending and unaccepted.
- **Authority:** Solution Architect's BL-0012 DR-8 Corrective Continuation assignment, recorded in `../before/ai-agent-tasks/UNRESOLVED-bl-0012-dr8-corrective-continuation-task.md`.
- **Report-Produced-At:** UNRESOLVED. No attributable system timestamp for the completed report-emission event is available; it has not been inferred from a later clock or filesystem metadata.
- **Filename prefix:** UNRESOLVED for the same reason.
- **Scope:** Correct C1–C7, run applicable tests under Logging Test Plan `000.006`, and return a distinct candidate for independent review. This report does not accept software, complete the HCRL, or allocate an Architecture release.

## Governing inputs applied

- `AGENTS.md` and `.junie/guidelines.md`, including fail-closed governance, Architecture Change Provenance and the software-target HCRL boundary.
- `enterprise-architecture/governance/software-development-praxis.md` and `enterprise-architecture/implementation/Harmonia-Implementation-Guide-Philosophy.md`.
- `enterprise-architecture/backlog/BacklogItem-0012-Harmonia-Logging-Initial-Implementation.v000.006.md` and `enterprise-architecture/design/offline-design/DRP-Harmonia-Logging-Architecture.Draft.000.009.md`.
- Accepted Architecture `1.1.41`, pending Software HCRL `software-0.0.1/001`, and `enterprise-architecture/testing/plans/logging-test-plan.md` revision `000.006`.
- The controlled entry-verification report and authorised DR-8 scope; the entry-reading process was not restarted.

## Candidate identity and repository state

- **Branch / base:** `feature/BL-0012-Logging-Initial-Implementation` at `074dc04a120a5bff83d166931df834b02f3f028b`.
- **Distinct candidate patch:** `UNRESOLVED-bl-0012-dr8-corrective-candidate-002.patch`; 90 path entries, 8,425 lines; SHA-256 `44fb474e6fe4fa4d8b2d67819d190bae7fd25d0da418012bce914f17f4b37d4f`.
- **Correspondence:** The patch captures the integrated working-tree delta from the stated base for `calliope/`, `themis/`, `echo/`, and `deployment/echo/`, including untracked candidate source and tests. The earlier corrective patch `UNRESOLVED-bl-0012-dr8-corrective-candidate.patch` is preserved unchanged.
- **Git controls:** No staged paths; no commit, merge, tag, push, reset or clean. The pending HCRL was not edited.

## Corrective changes

| Finding | Change and evidence |
| --- | --- |
| **C1 — Bootstrap Role validation** | `PolicyValidator` now accepts an immutable set of restricted Role IDs and rejects retrieval scopes attached to them as `INVALID_RETRIEVAL_SCOPE`. `CentralAssembly` supplies the configured Bootstrap Role ID. The no-argument validator remains compatible, and `BootstrapAuthority`'s lifecycle/authority checks are unchanged. `ThemisPolicyCoreTest` adds a restricted Bootstrap negative case and ordinary-Role positive controls, including the default validator. |
| **C2 — Stale documentation** | Replaced the obsolete unresolved-scope description in `LogRetrievalHttpServer`'s Javadoc, `deployment/echo/README.md` and `deployment/echo/grafana/README.md`. Searches of `echo/echo-central/` and `deployment/echo/` found no remaining `OPERATOR_SCOPE_UNRESOLVED` text. Historical reports and task artifacts were preserved. |
| **C3 — Implementation documentation** | Expanded architectural purpose, authority boundaries, invariants and failure semantics in `RoleRetrievalScope`, `ScopedAuthorisationDecision`, `ScopedLocalAuthoriser`, `SatelliteLocalAuthoriser`, `ThemisOperationGate`, `LogEventQuery`, `RequestedLogEventFilters`, `RetrievalScopeIntersection`, `LogEventQueryRepository`, `LogEventQueryService` and `LogRetrievalHttpServer`. The documentation distinguishes a data-selection scope from a Themis grant and explains why missing scope, stale authority and unsafe rows fail closed. |
| **C4 — Query breadth classification** | `LogEventQueryService.validateRange` now throws `LogEventQueryTooBroadException` for a valid effective interval above the configured bound, mapped to HTTP 422 `QUERY_TOO_BROAD`. A non-positive effective interval is an internal invariant failure. Invalid syntax remains 400, an authorised empty intersection remains 200 with no rows, and missing/invalid authority remains denied or unavailable. |
| **C5 — Exception classification** | Removed the broad `IllegalArgumentException`→400 mapping at the HTTP boundary. Internal `IllegalArgumentException`, `IllegalStateException` and `NullPointerException` now map to fixed HTTP 500 `RETRIEVAL_INTERNAL_FAILURE`; other unavailable-runtime paths remain 503. The body does not include exception messages, tokens or PHI. HTTP regressions verify classification and non-echo. |
| **C6 — Grafana integration** | Dashboard time values now use `${__from:date:iso}` and `${__to:date:iso}`. The dashboard has an all-Role-origins panel with no `origin` parameter and a separate optional-origin panel; the textbox default is empty. The API treats `origin=` as omission, still applies the full verified Role scope, and continues to reject malformed non-empty UUIDs. The unit test `emptyOptionalOriginFilterIsEquivalentToOmittingOrigin` validates this behavior. The datasource continues to call Echo Retrieval only and has no Logging-table credentials. |
| **C7 — Themis dependency observation** | No module restructure was made. The direct Echo Central → Themis Central runtime dependency exists in the base commit; `CentralAccessDeniedException` uses that existing integration boundary. The added Themis Central test-JAR dependency is test-only. The explicit `themis-core` dependency makes the existing `InfrastructureOperationCatalogue` source reference direct rather than transitively supplied. No new runtime service/process boundary or conflict with the reviewed accepted architecture was identified. |

## Test evidence

The exact command lines, environment, outcomes, test-plan vector mapping and invocation failures are retained in `UNRESOLVED-bl-0012-dr8-test-plan-reconciliation-000006.md`.

- Final JDK 21 `mvn -B verify`: **PASS**, 56 modules, 1,428 tests across 95 test-result entries, zero failures/errors/skips; completed in `07:06` at `2026-12-11T08:37:15+11:00`.
- Focused HTTP/query-service tests: **PASS**, 23 tests, including empty optional origin, too-broad range, 422 mapping, and safe internal 500 responses.
- Live operator retrieval: **PASS**, `LogRetrievalThemisPostgreSQLLiveIT` 1/1 against PostgreSQL `16.5`, Keycloak `26.0.0`, the live test Passport service and signed Satellite authority. It verifies origin/time intersections, boundary semantics, authorised empty results, expiry/revocation, contaminated rows and no-read denial behavior.
- Logging store HA: **PASS**, `LogCentralPostgreSQLHaLiveIT` 1/1 on the final source snapshot, exercising synchronous primary/standby commit and promotion.
- Themis Central/Satellite distribution and revision preservation: **PASS**, `ThemisCentralSatelliteLiveIT` 1/1 in the full reactor; revision 2's canonical stored bytes remain unchanged after revision 3 and the revised interval is checked.
- Scope-less compatibility: the constructed canonical scope-less codec test **passes**, but the required comparison against an actual retained `software-0.0.0` predecessor remains **UNRESOLVED** because no such retained revision artifact was found in the repository evidence or Themis JSON test resources.
- Earlier JDK/test-selection invocations failed before tests for environment or Surefire selection reasons; the corrected commands passed. No pre-fix test failure was actually captured. Two progress statements claiming pre-fix test failures were erroneous and are explicitly withdrawn in the reconciliation record.

## AC-1 through AC-11 candidate assessment

These are evidence assessments against Test Plan `000.006`, not acceptance determinations.

| Criterion | Assessment | Evidence and remaining boundary |
| --- | --- | --- |
| **AC-1** | **PARTIAL** | Candidate and source/privacy suites passed in the full reactor. Actual application source observation, console output and severity-specific receiver correlation remain unverified live. |
| **AC-2** | **PARTIAL** | ACK, sync, shutdown and lifecycle component suites passed. A live correlated ACK-through-shutdown/explicit-unconfirmed-expiry trace was not established in this assignment. |
| **AC-3** | **PARTIAL** | Bounded admission, asynchronous delivery and resilience tests passed. No live sustained-pressure/progress observation was produced. |
| **AC-4** | **PARTIAL** | Central responsibility, transport and Logging PostgreSQL HA tests passed, including primary promotion. The complete live transfer/retransmission/replay/clustered-recovery chain remains unverified. |
| **AC-5** | **PARTIAL** | Diagnostic/privacy and recovery component suites passed. Required lifecycle-linked independent diagnostics and live failure/recovery observations remain outstanding. |
| **AC-6** | **PARTIAL** | Keycloak OIDC, Passport, Themis scope, signed Central/Satellite revision and privacy tests passed. Secured deployed JGroups evidence and integrated source/console/transport PHI exclusion remain unresolved. |
| **AC-7** | **PASS for candidate verification and reporting** | Test Plan `000.006` was applied, the distinct patch and exact JDK 21 full-reactor result are recorded, documentation was improved, and qualifications are explicit. This does not imply software acceptance. |
| **AC-8** | **PARTIAL** | No new Mneme/Mnemosyne or Audit authority dependency was introduced; relevant full-suite tests passed. The required runtime unavailability/dependency/grant inspection was not performed. |
| **AC-9** | **PARTIAL** | Logging PostgreSQL HA and recovery tests passed. Qualified whole-service health observations, confirmed-loss reporting and the full functional-recovery evidence remain outstanding. |
| **AC-10** | **PARTIAL** | `LOGGING-STORE-0001/.0005` passed in the live Logging primary/standby test. The complete transaction-phase, indeterminate-commit, confirmed-loss and recovery vectors `.0002–.0007` were not all exercised. |
| **AC-11** | **BLOCKED** | The live Echo API and independent disclosure checks pass, but no compatible Grafana runtime, OAuth passthrough, TLS ingress, deployed direct-table isolation or browser result was available. The unavailable Grafana path remains the explicitly required acceptance blocker. |

## Outstanding obligations and continuation status

- Obtain the actual retained scope-less predecessor revision and verify byte/digest equality and existing-consumer compatibility; the constructed codec test is not a substitute.
- Complete the live Grafana `11.6+` Infinity/OAuth pass-through/TLS path, including the browser result and direct authoritative-table isolation. This remains an acceptance blocker, not a scope reduction.
- Establish secured JGroups peer/channel evidence and the exact integrated pending-revision / invalid-scope API path; component-level results are not promoted to live Integration PASS.
- Preserve the unresolved Task-Issued-At and Report-Produced-At events and filename prefixes for Solution Architect treatment; they were not guessed from current time or file metadata.
- No architectural contradiction requiring a stop was identified for C1–C7. The candidate is returned for independent review only; it is not accepted and the HCRL remains pending.