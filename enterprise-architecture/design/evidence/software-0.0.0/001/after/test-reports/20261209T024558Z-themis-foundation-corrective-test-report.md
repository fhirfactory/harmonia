Report-Produced-At: 2026-12-09T02:45:58.576936Z

Event source: architecture_review_evidence.emit_record system UTC clock immediately after completed initial Report emission; field/filename synchronization is provenance maintenance.

# Themis Foundation corrective Test Report — software-0.0.0/001

- Task: [Themis Foundation corrective implementation Task](../../before/ai-agent-tasks/20261209T0033Z-themis-foundation-corrective-implementation-task.md)
- Candidate: [v000.002 source manifest](../test-reports/themis-foundation-candidate-baseline.v000.002.md), aggregate SHA-256 `522ca6de3f3042af7dcc2a9203dd70a9634ef6be1e8f846611f48cbbfee79c41`
- Historical candidate: [v000.001 source manifest](../test-reports/themis-foundation-candidate-baseline.v000.001.md), aggregate SHA-256 `b1f7ecffab180276ad7e344d640615ede0679a34c793dc79c3dccaf710ca63bf`
- Test Plan: [`themis-test-plan.md`](../../../../../../testing/plans/themis-test-plan.md), revision `000.001`, unchanged
- Originating Backlog Items: `BL-0010/000.003` and `BL-0011/000.003`
- Standing: candidate-specific verification evidence for independent review; no architectural acceptance or HCRL completion is claimed.

## Summary

This is a subsequent Test Report emission. It preserves the earlier `20261209T024123Z-themis-foundation-corrective-test-report.md` unchanged and updates the candidate fingerprint after the formal Task field was normalized to the conventional `Task-Issued-At` form. No implementation or test file changed in that normalization, so the executed results below remain applicable; the earlier report is historical and this emission identifies the current candidate fingerprint.

| Outcome | Plan cases / execution result |
|---|---|
| PASS | 59 executable Unit/Integration cases; all corresponding suites were rerun for this candidate. Detailed prior case definitions and locators remain preserved in the [original Test Report](../test-reports/20261209T000319Z-themis-foundation-test-report.md); corrective-boundary results are updated below. |
| DEFERRED | 5 downstream System Tests: `THEMIS-FACT-0004`, `THEMIS-FLOW-0001`, `THEMIS-AUDIT-0003`, `THEMIS-RECOV-0004`, `THEMIS-INTEROP-0001`. Their accepted preconditions remain outside Foundation. |
| FAIL / BLOCKED | 0 / 0. |
| UNRESOLVED | 0 new plan-case outcomes. The prior `AUTHORITY_UNAVAILABLE` intermittency remains an unreproduced, unresolved observation and is carried forward. |

The Solution Architect authorized a bounded waiver for supplemental corrective assertions: keep the Test Plan unchanged, report under existing parent cases with executable test identifiers and observed results, and do not claim independent stable-vector PASS. The initial proposed supplemental vector labels were withdrawn. The checks below are explicitly supplemental, not pre-registered stable vectors. See the [Task record](../../before/ai-agent-tasks/20261209T0033Z-themis-foundation-corrective-implementation-task.md) for the attributable disposition. No Test Plan identifier or requirement was modified.

## Environment and commands

- Environment: Linux `7.0.0-44-generic` (`amd64`); OpenJDK `21.0.13.1` (Ubuntu); Apache Maven `3.9.12`; locale `en_AU`, UTF-8.
- Live infrastructure: Testcontainers PostgreSQL `16.5`; Keycloak `26.0.0` backed by PostgreSQL `16.5`; real PostgreSQL primary plus synchronous streaming standby where specified; secured JGroups TCP loopback. Identities, policy content and operation data are synthetic.
- `timeout 300s mvn test -B` — **PASS**, all 52 reactor modules; 58 test-class summaries, 605 unit/component tests, zero failures/errors/skips; Maven `BUILD SUCCESS` (13.294 s reported by Maven).
- `mvn verify -pl themis/themis-central -am -B` — **PASS**, Themis reactor unit suite rerun (605 tests) plus six Failsafe live classes (6/6), zero failures/errors/skips. This is 611 executions within this command, not 611 unique candidate tests. Across both commands, report 605 unique unit/component tests plus six unique live scenarios, not a sum of Maven rollups.

## Live integration outcomes

| Executable test | Result | Observed boundary and limit |
|---|---|---|
| `ThemisPostgresHaLiveIT#activeActiveCentralCommitsCoherentlyAndSurvivesSynchronousStandbyPromotion` | PASS | Real PostgreSQL primary/synchronous standby; durable revision and operation state; pending eligibility keeps the previous revision effective; wrong operation/revision confirmations reject; exact matching occurrence is persisted and replay is idempotent; confirmed state survives standby promotion. The two service objects in this class share one JVM. |
| `KeycloakAuthenticationLiveIT#authenticatesAgainstRealKeycloakAndRejectsWrongAudience` | PASS | Real Keycloak `26.0.0` identity evidence and PostgreSQL-backed Themis state; existing authentication/Passport behaviour preserved. |
| `BootstrapJournalReconciliationLiveIT#postCommitJournalFailureIsReconciledAgainstLivePostgres` | PASS | Real PostgreSQL commit plus protected HMAC journal failure/replay; committed state remains ineligible until the mandatory capture boundary confirms and the exact operation is reconciled. This test exercises the loader directly; process startup is covered separately below. |
| `ThemisCentralSatelliteLiveIT#twoActiveCentralNodesRegisterSatelliteAndPropagateRevisionAndRevocation` | PASS | Real PostgreSQL, Keycloak and JGroups; while N+1 is audit-unconfirmed, Central continues to publish N and Satellite remains on N; after matching acknowledgement, Satellite activates N+1. A later audit-capture outage blocks a new snapshot while the previously eligible N+1 and active Satellite decision remain valid. The two Central nodes and Satellite in this test share one JVM; it is not independent-JVM evidence. |
| `CentralProcessPlanLiveIT#twoProductionProcessesUseAndRecoverTheSynchronousPostgresAuthority` | PASS | Independent production Central JVMs against real synchronous PostgreSQL and Keycloak. Both observe N while N+1 is committed but ineligible; a competing load receives `REVISION_ELIGIBILITY_PENDING`; same-operation reconciliation changes effective authority coherently. A single stopped member yields `[UNREACHABLE, REACHABLE]` and no `SYSTEM_HALT`; both stopped members yield `[UNREACHABLE, UNREACHABLE]` and a test control-port `SYSTEM_HALT`. The restored process verifies eligible authority and is withheld while permission is false, then resumes when permission returns. Confirmed corrupt bytes on a disposable recovered PostgreSQL store cause local withholding and a test control-port `HOLD_GLOBAL`. Recovery reseeds a permitted fresh fixture; it is not physical restoration of the original database. |
| `BootstrapBoundaryLiveIT#bootstrapRejectsInvalidAndUnlistedOidcIdentities` | PASS | Production Bootstrap boundary rejects ineligible and unlisted identities against live PostgreSQL/Keycloak. |

The Failsafe run reported each live class once, one test each, with zero failures/errors/skips. The actual durations were: `ThemisPostgresHaLiveIT` 15.90 s; `KeycloakAuthenticationLiveIT` 35.01 s; `BootstrapJournalReconciliationLiveIT` 32.47 s; `ThemisCentralSatelliteLiveIT` 101.7 s; `CentralProcessPlanLiveIT` 138.9 s; `BootstrapBoundaryLiveIT` 36.55 s. These are test durations, not accepted service-level objectives.

## Corrective acceptance observations by existing parent case

| Existing parent case(s) | Executable identifier(s) | Candidate observation and result |
|---|---|---|
| `THEMIS-CENT-0001` | `CentralConfigurationTest#acceptsTwoDistinctPostgresMembers`; `CentralConfigurationTest#rejectsIncompleteOrAmbiguousPostgresMemberSets` | Exactly two distinct PostgreSQL URLs are accepted. Explicit blank, one-member, duplicate and malformed pairs reject. PASS; supplemental configuration assertions, not stable vectors. |
| `THEMIS-BOOT-0004`, `THEMIS-CENT-0001`, `THEMIS-CENT-0002` | `CentralProcessPlanLiveIT#twoProductionProcessesUseAndRecoverTheSynchronousPostgresAuthority`; `BootstrapJournalReconciliationLiveIT#postCommitJournalFailureIsReconciledAgainstLivePostgres` | A durable initial Bootstrap commit with withheld acknowledgement leaves no eligible revision; restart, peer and ineligible identity fail startup; same persisted operation/content/actor reconciles, one initial revision remains and normal startup proceeds only after evidence confirmation. PASS; process launch and PG state asserted. |
| `THEMIS-REPO-0001`, `THEMIS-REPO-0003`, `THEMIS-REPO-0004` | `ThemisPostgresHaLiveIT#activeActiveCentralCommitsCoherentlyAndSurvivesSynchronousStandbyPromotion`; `CentralProcessPlanLiveIT#twoProductionProcessesUseAndRecoverTheSynchronousPostgresAuthority` | N+1 remains committed but ineligible while N is current/effective; subsequent commit is rejected; wrong operation and revision confirmations fail; matching acknowledgement persists its occurrence ID and replay returns `ALREADY_CONFIRMED` without a second eligibility row. PASS; real PG state queried. |
| `THEMIS-REPO-0002`, `THEMIS-AUDIT-0002`, `THEMIS-SATL-0009` | `ThemisCentralSatelliteLiveIT#twoActiveCentralNodesRegisterSatelliteAndPropagateRevisionAndRevocation` | Unconfirmed N+1 is not returned in the signed snapshot/current-revision path and is not distributed to the Satellite; after matching acknowledgement it becomes effective. Loss of new audit capture does not invalidate eligible N+1, but a new snapshot request is withheld. PASS; controlled audit port, not production Kleio. |
| `THEMIS-RECOV-0001`, `THEMIS-RECOV-0002`, `THEMIS-RECOV-0003`, `THEMIS-REPO-0007`, `THEMIS-CENT-0004`, `THEMIS-CENT-0005` | `CentralOperationalGateTest#independentlyClassifiesMemberObservationsAndCommittedCorruption`; `CentralOperationalGateTest#distinguishesRepositoryLossAndRestoresOnlyAfterAllGates`; `CentralProcessPlanLiveIT#twoProductionProcessesUseAndRecoverTheSynchronousPostgresAuthority` | Unreachable, reachable, authorization-error and timeout observations remain distinct; one-member loss withholds without global halt; confirmed pair loss requests `SYSTEM_HALT`; corrupt authoritative bytes request `HOLD_GLOBAL`; restored repository and permission are rechecked. PASS at Themis/test control boundary; physical restore and Kybernetes clearance remain qualified/deferred. |

## Qualifications and evidence limits

- The controlled `MandatoryAuditCapture` provider establishes Themis gating and receipt correlation only. It does not establish production Kleio capture, import, persistence authority or the unresolved Q3 owner/receipt-binding decision.
- The control-signal fixture observes Themis requests only; it does not establish Kybernetes global distribution, automatic clearance, partition/rejoin or production control behaviour.
- `THEMIS-RECOV-0002` recovery uses the Test Plan-permitted fresh-store fixture, with selected committed records reseeded. No physical dump/restore of the original PostgreSQL pair is claimed.
- The previous intermittent `AUTHORITY_UNAVAILABLE` observation was not reproduced in this candidate and remains UNRESOLVED. Carry Q1, Q2, Q3, Q4 and Q5 with their existing HCRL qualifications; carry all five deferred System Tests unchanged.
- The accepted source materials required before implementation were read after substantive code changes. They revealed no architectural conflict, but the sequencing does not satisfy the issue's “before implementation” instruction. This deviation is disclosed for Solution Architect review; no retroactive compliance is claimed.
- The user issue supplied Task time only to minute precision; seconds were not inferred. The Solution Architect's vector-waiver response timestamp was not retained and remains unresolved. The original baseline report and manifest remain unchanged.
- No report asserts stable-vector PASS for the supplemental checks. The maintained Test Plan remains revision `000.001` and unchanged under the Solution Architect's explicit bounded waiver.
- HCRL DR-11 remains pending; this report submits candidate results for independent review and does not accept or close the implementation.