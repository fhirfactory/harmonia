Report-Produced-At: 2026-12-09T04:48:02.104082Z

Event source: architecture_review_evidence.emit_record system UTC clock immediately after completed initial Report emission; field/filename synchronization is provenance maintenance.

# Themis Foundation v000.003 Corrective Test Report — execution amendment

- Parent Test Report: [v000.003 Corrective Test Report](20261209T043323Z-themis-foundation-v000003-corrective-test-report.md)
- Candidate manifest: [v000.003 exact source manifest](../test-reports/themis-foundation-candidate-baseline.v000.003.md), aggregate SHA-256 `60cff59bbc50023c2bf1e30f1e079768894f3b724d01d9e87143fe6e761a2816`
- Task: [v000.003 corrective closure Task](../../before/ai-agent-tasks/unresolved-themis-foundation-v000003-corrective-closure-task.md)
- Test Plan: `000.001`, unchanged
- Standing: supplemental execution record; no stable-vector registration, independent stable-vector PASS, acceptance or HCRL completion is claimed.

## Amendment purpose

This amendment records final direct executions against the v000.003 candidate after the initial Report emission. It preserves the parent Report and makes the exact bounded command invocations, aggregate class counts and non-fatal infrastructure log events explicit.

## Final candidate executions

| Command | Outcome | Actual scope and result |
|---|---|---|
| `timeout 120s mvn -pl themis/themis-central -am -Dtest=CentralOperationalGateTest,PostgresMemberProbeTest -Dsurefire.failIfNoSpecifiedTests=false test -B` | PASS | 6 focused unit/wire tests (2 gate tests and 4 pgjdbc protocol-responder tests), 0 failures/errors/skips. |
| `timeout 300s mvn -pl themis/themis-central -am -Dtest=none -Dsurefire.failIfNoSpecifiedTests=false -Dit.test=PostgresMemberProbeLiveIT verify -B` | PASS | 1 real PostgreSQL `16.5` plain/TLS probe scenario, 0 failures/errors/skips; PostgreSQL containers started and all connection-classification assertions passed. Docker registry-auth lookup emitted a non-fatal no-auth-configuration notice. |
| `timeout 480s mvn -pl themis/themis-central -am -Dtest=none -Dsurefire.failIfNoSpecifiedTests=false -Dit.test=CentralProcessPlanLiveIT verify -B` | PASS | 1 independent-Central/real synchronous-HA scenario, 0 failures/errors/skips. Revision 5 remained committed but ineligible through Central restart and standby promotion, and the exact operation later reconciled once. |
| `timeout 300s mvn test -B` | PASS | All 52 reactor modules; 59 Surefire class summaries, 609 unit/component tests, 0 failures/errors/skips. |
| `timeout 540s mvn verify -pl themis/themis-central -am -B` | PASS | 7 reactor modules; same 59 unit-test class summaries and 609 rerun unit/component tests, plus 7/7 unique Failsafe live scenarios, all with 0 failures/errors/skips. This invocation executed 616 tests; across the candidate count 609 unique unit/component tests plus 7 unique live scenarios, not double-counted Maven reruns. |

The seven live classes were `ThemisPostgresHaLiveIT`, `KeycloakAuthenticationLiveIT`, `PostgresMemberProbeLiveIT`, `BootstrapJournalReconciliationLiveIT`, `ThemisCentralSatelliteLiveIT`, `CentralProcessPlanLiveIT` and `BootstrapBoundaryLiveIT`; each reported one passing scenario. The updated independent-process scenario reported revision `5` in its recovery fixture and verified the effective state remained revision `4` until matching acknowledgement, then advanced both Centrals to `5`.

## Runtime log observations

The final Central Failsafe run emitted non-fatal JGroups log events, including `SYM_ENCRYPT` rejections for messages from the test's non-member `satellite-live-1`, timed-out `GMS` join attempts, and missing multicast-interface notices. These logs did not result in failed or skipped Failsafe assertions; the reactor completed with `BUILD SUCCESS`. They are recorded as runtime observations, not classified as PASS evidence for production Kybernetes or distributed control behavior.

The acceptance-case mapping, deferred System Tests, Q1–Q5, partial audit and fixture-based recovery qualifications, prior `AUTHORITY_UNAVAILABLE` observation, unresolved Task time, and pre-edit working-tree capture deviation remain as recorded in the parent Test Report and Implementation Report. The accepted Test Plan remains unchanged under the Solution Architect's bounded waiver.