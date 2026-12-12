<!-- Copyright (c) 2026 Mark Hunter. SPDX-License-Identifier: GPL-3.0-or-later -->

# BL-0012 Echo Candidate 006 independent executions

Ubuntu OpenJDK 21.0.13.1 and Maven 3.9.12 on sandboxed Linux. Maven used the existing offline cache. Runs used separate disposable copies of the reactor sources, resources and deployment inputs. Candidate 006 source and dashboard bytes were checked against the inventory before the supplemental scratch-only test. The most recent matching 27-path delta is pinned by the [independent integrity table](bl-0012-candidate-006-independent-integrity.tsv). The repository checkout includes inherited reactor files outside that delta.

Use `JAVA_HOME=/usr/lib/jvm/java-21-openjdk-amd64` with the commands below. Maven exit 1 means the command stopped with errors or a failing assertion as specified. None of the commands timed out or stalled.

| Run | Result |
| --- | --- |
| Root verification | **UNRESOLVED**. Exit 1, 16.572 s. Of 56 modules, six succeeded, Themis Central stopped, and 49 were skipped. Across 60 Surefire suites, 622 tests recorded 615 passes and seven errors, with zero assertion failures or test skips. Four PostgreSQL member-probe tests, two OIDC verifier tests and one JGroups test hit `Socket Operation not permitted` during setup. |
| Initial focused Echo run | **UNRESOLVED** for live reader credentials. Exit 1, 15.306 s. Ten modules succeeded and Echo Central recorded 36 component passes and one credential-recovery Testcontainers setup error across eight suites. Docker had no accessible socket. |
| Corrective component run | **PASS**. Exit 0, 5.584 s. All 11 modules succeeded. Across 11 suites, 69 passed, with zero failures, errors or skips. The suites cover wire codec (7), Central source provenance (2), query service (11), dashboard (1), historical format-2 bytes (1), contextual privacy (23), loss coordinator (1), production writer with fixtures (11), bounded register (2), viewer startup isolation (5) and configuration (5). |
| Carried Test Plan controls | **PASS**. Exit 0, 9.101 s. All 11 modules succeeded. Across eight suites, 47 passed, with zero failures, errors or skips. Rechecked ACK, writer batch and capacity, controlled admission/loss and root Role scope boundaries. |
| Live PostgreSQL selection | **UNRESOLVED**. Exit 1, 10.039 s. Four Testcontainers setup errors, zero test-body passes. Affected suites were migration/restore, PostgreSQL query precision, Echo–Themis Retrieval and PostgreSQL HA. `timeout 12s docker version --format '{{.Server.Version}}'` separately returned exit 1 with permission denied on the Docker socket. No local `postgres`, `initdb` or `psql` was available. |
| Independent same-process eviction probe | **FAIL**. Exit 1, 6.211 s. One executed assertion failure, zero errors or skips. The qualified event produced three distinct report IDs, while the test expected one. In each of two cycles, 256 other qualified events evicted its report before replay, pending writes drained and all 512 permits were available. A controlled recovery witness supplied evidence in an otherwise normal writer path. The fixture establishes same-process report renewal and capacity recovery. |
| Independent replay-timestamp probe | **FAIL**. Exit 1, 4.415 s. One executed assertion failure, zero errors or skips. A second accepted responsibility reused one emitted report and recovered its permit. Its terminal loss observation was timestamped before its own rollback. |

## Commands

```bash
timeout -k 10s 540s mvn -o -B verify

timeout -k 10s 150s mvn -o -B test -pl echo/echo-central -am \
  -Dtest=LogCentralConfigurationTest,LogCentralViewerStartupIsolationTest,LogEventGrafanaDashboardTest,LogEventQueryServiceTest,BoundedLossReportRegisterTest,PermanentLossCoordinatorTest,LogCentralProductionLossReportingTest,LogCentralReaderCredentialRecoveryTest,LogCentralSourceProvenanceIT,LogEventWireCodecTest \
  -Dsurefire.failIfNoSpecifiedTests=false

timeout -k 10s 150s mvn -o -B test -pl echo/echo-central -am \
  -Dtest=LogWireCodecTest,LegacyLogEventSignedContentTest,ContextualOpaqueIdentifierPrivacyTest,CentralLogMessageProvenanceTest,LogEventQueryServiceTest,LogCentralConfigurationTest,LogCentralViewerStartupIsolationTest,LogEventGrafanaDashboardTest,BoundedLossReportRegisterTest,PermanentLossCoordinatorTest,LogCentralProductionLossReportingTest \
  -Dsurefire.failIfNoSpecifiedTests=false

timeout -k 10s 150s mvn -o -B test -pl echo/echo-central,echo/echo-satellite -am \
  '-Dtest=SatelliteLogMessageProvenanceTest,EventDeliveryServiceTest,LogCentralPersistenceServiceTest,LogCentralEventAdmissionTest,RoleRetrievalScopeTest,ThemisPolicyCoreTest,BootstrapAuthorityTest#bootstrapPolicyCannotCarryEchoRetrievalScope,SatelliteAuthorityStateTest#scopedAuthorisationReturnsScopeFromThePermittingRoleAndDeniesMissingScope' \
  -Dsurefire.failIfNoSpecifiedTests=false

timeout -k 10s 150s mvn -o -B test -pl echo/echo-central -am \
  -Dtest=LogEventProvenanceMigrationIT,LogEventQueryServicePostgreSQLBoundaryTest,LogCentralPostgreSQLHaLiveIT,LogRetrievalThemisPostgreSQLLiveIT \
  -Dsurefire.failIfNoSpecifiedTests=false

timeout -k 10s 150s mvn -o -B test -pl echo/echo-central -am \
  '-Dtest=LogCentralProductionLossReportingTest#independentSameProcessReplayDoesNotRenewReportAfterRepeatedEviction' \
  -Dsurefire.failIfNoSpecifiedTests=false

timeout -k 10s 150s mvn -o -B test -pl echo/echo-central -am \
  '-Dtest=LogCentralProductionLossReportingTest#independentReplayTerminalTimestampReflectsItsCurrentAssessment' \
  -Dsurefire.failIfNoSpecifiedTests=false
```

The first focused run included two selectors with no matching class in the checkout, `LogCentralSourceProvenanceIT` and `LogEventWireCodecTest`. The corrective component run used the actual class names. A narrowed run between those two runs also passed the 36 component checks, with no new coverage. For the supplemental probes, insert the [retained test methods](bl-0012-candidate-006-independent-loss-probe.java.txt) before the first `start` helper in a scratch copy of `LogCentralProductionLossReportingTest`. The test methods were added only to that disposable copy after the root verification. The two failures were `same-process replay renewed the logical loss report after eviction ==> expected: <1> but was: <3>` and `replay terminal observation precedes its own rollback ==> expected: <false> but was: <true>`.

## Junie’s execution evidence

Junie’s summary reports 1,554 tests in 105 suites across 56 modules, 61 focused tests and 14 migration tests. The attached full log ends at `2026-12-12T10:32:30+11:00` after 8:11, whereas the purported final full run ends at `2026-12-12T12:36:09+11:00` after 8:13. The 96 named test-suite summaries in the attached full log total 777 tests, and the log has no `LogEventProvenanceMigrationIT` result. The attached migration log ends at `2026-12-12T08:17:04+11:00` and reports 109 tests for Echo Central, with no named `LogEventProvenanceMigrationIT` result. Neither log establishes the reported final focused or migration runs. The Echo Central POM has no Failsafe binding for `*IT` suites. Explicit Surefire selection is required for the migration suite on this candidate’s build entry points. Retain the reported runs as Junie observations pending matching raw output and exact execution-time input correspondence. [Junie’s summary](UNRESOLVED-bl-0012-echo-candidate-006-executions.md) · [Attached full log](UNRESOLVED-bl-0012-echo-candidate-006-full-jdk21-verify.log) · [Attached migration log](UNRESOLVED-bl-0012-echo-candidate-006-migration-verification.log)
