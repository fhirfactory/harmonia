Report-Produced-At: 2026-12-09T04:33:23.926574Z

Event source: architecture_review_evidence.emit_record system UTC clock immediately after completed initial Report emission; field/filename synchronization is provenance maintenance.

# Themis Foundation v000.003 Corrective Test Report — software-0.0.0/001

- Task: [v000.003 corrective closure Task](../../before/ai-agent-tasks/unresolved-themis-foundation-v000003-corrective-closure-task.md)
- Candidate: [v000.003 exact source manifest](../test-reports/themis-foundation-candidate-baseline.v000.003.md), aggregate SHA-256 `60cff59bbc50023c2bf1e30f1e079768894f3b724d01d9e87143fe6e761a2816`
- Parent candidate: [v000.002 source manifest](../test-reports/themis-foundation-candidate-baseline.v000.002.md), aggregate SHA-256 `3d67fb4141009916f4baf4a7057fc5769f06037ec228f7c3383f8ef6e8f36508`
- HCRL: [pending software-0.0.0/001 DR-11](../../../../../../design/review/software-0.0.0/hcrl-software-0.0.0-001.pending.md)
- Test Plan: [`themis-test-plan.md`](../../../../../../testing/plans/themis-test-plan.md), revision `000.001`, unchanged
- Standing: verification evidence for independent review; no Solution Architect acceptance or HCRL completion is claimed.

## Summary

The focused member-probe and operational-gate checks, real PostgreSQL probe scenario, independent-Central restart/promotion scenario, full repository unit/component regression and complete Central Failsafe suite all passed on the final candidate. The unique verification result is **609 unit/component tests plus 7 live integration scenarios** with zero failures, errors or skips. The Central `verify` lifecycle reran the same 609 unit/component tests and added the seven live scenarios; those reruns are not counted twice.

The accepted Test Plan's 59 executable cases remain PASS. Five downstream System Tests remain DEFERRED: `THEMIS-FACT-0004`, `THEMIS-FLOW-0001`, `THEMIS-AUDIT-0003`, `THEMIS-RECOV-0004` and `THEMIS-INTEROP-0001`. The Solution Architect's bounded waiver remains in force: supplemental checks below are mapped to existing parent cases and actual executable identifiers, were not pre-registered stable vectors, and do not claim independent stable-vector PASS. No Test Plan identifier, requirement or content was changed.

## Environment and verification commands

- Environment: Linux (`amd64`), OpenJDK `21.0.13.1`, Maven `3.9.12`; Docker `29.1.3`, Testcontainers `2.0.5`, PostgreSQL `16.5`, Keycloak `26.0.0` where used. Test identities, policies and operation data are synthetic.
- `mvn -pl themis/themis-central -am -Dtest=CentralOperationalGateTest,PostgresMemberProbeTest -Dsurefire.failIfNoSpecifiedTests=false test -B` — **PASS**, 6 focused unit/wire tests, zero failures/errors/skips.
- `timeout 300s mvn -pl themis/themis-central -am -Dtest=none -Dsurefire.failIfNoSpecifiedTests=false -Dit.test=PostgresMemberProbeLiveIT verify -B` — **PASS**, 1 real-PostgreSQL probe scenario.
- `timeout 480s mvn -pl themis/themis-central -am -Dtest=none -Dsurefire.failIfNoSpecifiedTests=false -Dit.test=CentralProcessPlanLiveIT verify -B` — **PASS**, 1 independent-Central/process and synchronous-HA scenario.
- `timeout 300s mvn test -B` — **PASS**, all 52 reactor modules; 609 unit/component tests, zero failures/errors/skips.
- `timeout 540s mvn verify -pl themis/themis-central -am -B` — **PASS**, the repeated 609-test Themis reactor plus 7/7 live Failsafe scenarios, zero failures/errors/skips. It is 616 executions within this invocation; across the candidate, count 609 unique unit/component tests plus 7 unique live scenarios.
- `git diff --check` — **PASS**, no whitespace errors.

## Supplemental corrective assertions

These are candidate-specific supplemental checks under the existing Solution Architect waiver, not separately registered Test Plan vectors.

| Existing parent case(s) | Executable identifier(s) | Observed result |
|---|---|---|
| `THEMIS-REPO-0007`, `THEMIS-RECOV-0002`, `THEMIS-CENT-0004` | `CentralOperationalGateTest#independentlyClassifiesMemberObservationsAndCommittedCorruption`; `PostgresMemberProbeTest#refusedEndpointIsUnreachable`; `#serverAuthenticationAndStartupRejectionsAreNotMemberLoss`; `#sslRejectionAndTlsFailureAreClassifiedSeparately`; `#closedAndSilentAcceptedSocketsRemainIndeterminate` | Refused TCP with a pgjdbc `ConnectException` cause is `UNREACHABLE`; server/authentication rejection is `CONNECTION_REJECTED` / `AUTHENTICATION_FAILED`; TLS failure is `TLS_FAILED`; timeout, immediate close and unresolved connectivity are not treated as loss. Gate assertions withhold and emit no `SYSTEM_HALT` for rejected/uncertain observations. Confirmed corrupt repository bytes still produce `HOLD_GLOBAL`; two positive unavailable-member observations remain the only pair-loss condition. PASS; supplemental, not a stable-vector PASS. |
| `THEMIS-REPO-0007`, `THEMIS-RECOV-0002`, `THEMIS-CENT-0004` | `PostgresMemberProbeLiveIT#distinguishesLivePostgresAccessFailureAndPairLoss` | Against PostgreSQL `16.5` plain and TLS containers, valid endpoints are `REACHABLE`; wrong credentials are `AUTHENTICATION_FAILED`; SSL negotiation rejection is `CONNECTION_REJECTED`; an untrusted snakeoil certificate under `verify-full` is `TLS_FAILED`. One stopped member plus a reachable peer yields `UNAVAILABLE` with `[UNREACHABLE, REACHABLE]`; after both are stopped, observations are `[UNREACHABLE, UNREACHABLE]` and health is `HA_PAIR_LOST`. PASS; existing Central control-boundary tests/process scenario verify request signalling. |
| `THEMIS-CENT-0002`, `THEMIS-REPO-0001`, `THEMIS-RECOV-0002`, `THEMIS-CENT-0004` | `CentralProcessPlanLiveIT#twoProductionProcessesUseAndRecoverTheSynchronousPostgresAuthority` | With revision 4 eligible, revision 5 commits while its exact mandatory audit operation is withheld. Central B restarts; both independent Central JVMs' signed snapshot path and the JDBC authority snapshot reader remain on 4; another load is rejected with `REVISION_ELIGIBILITY_PENDING`. After supported synchronous standby promotion, persisted latest-committed state is revision 5 while effective/current state remains 4 and its operation has no eligibility row; both Centrals continue serving 4 and another commit is blocked. Clearing the hold and replaying the exact operation makes revision 5 eligible once (one operation row, one eligibility row, one matching acknowledgement); both Centrals and the authority reader then observe revision 5. PASS; this process check adds no eligibility implementation change. |

## Complete live Failsafe scenario outcomes

Each of these seven executable scenarios ran once in the final Central Failsafe suite and passed:

| Executable scenario | Result and boundary |
|---|---|
| `PostgresMemberProbeLiveIT#distinguishesLivePostgresAccessFailureAndPairLoss` | PASS; real PostgreSQL plain/TLS connection, authentication, member-loss and pair-loss outcomes described above. |
| `ThemisPostgresHaLiveIT#activeActiveCentralCommitsCoherentlyAndSurvivesSynchronousStandbyPromotion` | PASS; existing real PostgreSQL HA eligibility, exact acknowledgement and failover coverage preserved. |
| `KeycloakAuthenticationLiveIT#authenticatesAgainstRealKeycloakAndRejectsWrongAudience` | PASS; live Keycloak identity verification and rejection behavior. |
| `BootstrapJournalReconciliationLiveIT#postCommitJournalFailureIsReconciledAgainstLivePostgres` | PASS; real PostgreSQL and protected-journal reconciliation path. |
| `ThemisCentralSatelliteLiveIT#twoActiveCentralNodesRegisterSatelliteAndPropagateRevisionAndRevocation` | PASS; existing real PostgreSQL/Keycloak/JGroups Satellite activation remains bounded by eligibility. This remains same-JVM Central/Satellite evidence, not independent JVM proof. |
| `CentralProcessPlanLiveIT#twoProductionProcessesUseAndRecoverTheSynchronousPostgresAuthority` | PASS; independent Central JVMs, real synchronous PostgreSQL HA and the new unresolved-revision restart/promotion case. Recovery uses the existing permitted fresh-store fixture, not physical restoration of the original database. |
| `BootstrapBoundaryLiveIT#bootstrapRejectsInvalidAndUnlistedOidcIdentities` | PASS; existing live PostgreSQL/Keycloak Bootstrap identity boundary. |

## Validation notes and limitations

- Intermediate targeted live attempts exposed and corrected test-fixture issues: the TLS fixture initially matched PostgreSQL's initialization readiness line too early; `verify-full` initially lacked an explicit CA bundle; a stopped container's mapped port was queried after shutdown; and the process test initially inspected the pre-promotion audit log instead of the promoted Central's log. Each issue was corrected in the test fixture/assertion, and the final focused scenarios and full Central suite passed. These were not unresolved production failures.
- The v000.002 manifest was supplied as the parent fingerprint. The parent paths were rehashed after implementation, not before the first edit: exactly five parent hashes differ, all on the member probe/gate and process test/support files intentionally changed here. The exact pre-edit working-tree bytes were not captured before changes; no claim of a pre-edit state verification is made. No other parent-manifest path mismatch was observed in the later comparison.
- The current issue supplied local time only to minute precision and the attributable system timestamp/offset was not retained. The Task record and filename therefore preserve the event as unresolved; seconds and UTC time were not guessed. The previously disclosed source-reading sequencing deviation and all historical time qualifications remain recorded without retrospective modification.
- Carry Q1–Q5 with existing standing, the prior unreproduced `AUTHORITY_UNAVAILABLE` observation, limited/partial audit vectors, fixture-based disaster recovery, and the five deferred System Tests. The test audit and control providers prove Themis behavior at their local boundaries only; no production Kleio ownership/import, Kybernetes distribution/clearance, partition/rejoin, or downstream integration is claimed.
- The applicable package/module boundary tests ran in the full reactor. No production module, dependency direction, persistence responsibility, external contract or architecture authority changed. HCRL DR-11 remains pending independent review and Solution Architect acceptance.