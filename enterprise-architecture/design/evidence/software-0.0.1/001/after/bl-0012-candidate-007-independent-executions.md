<!-- Copyright (c) 2026 Mark Hunter. SPDX-License-Identifier: GPL-3.0-or-later -->

# BL-0012 Candidate 007 independent execution and integrity evidence

[Candidate 007 patch](UNRESOLVED-bl-0012-echo-candidate-007.patch) · [SHA-256 sidecar](UNRESOLVED-bl-0012-echo-candidate-007.patch.sha256) · [Published inventory](UNRESOLVED-bl-0012-echo-candidate-007-integrity.tsv) · [Test Plan reconciliation](bl-0012-candidate-007-independent-test-plan-000006.tsv)

## Source and environment

- The review ran in a disposable copy of the Maven inputs, deployment fixtures and repository scripts. The Candidate 006 baseline test used a separate copy of the preserved prior independent reactor source with only the Candidate 007 writer regression class overlaid.
- Linux x86-64, Ubuntu OpenJDK 21.0.13.1 at /usr/lib/jvm/java-21-openjdk-amd64, Maven 3.9.12 in offline mode. Direct Docker access returned permission denied. Testcontainers reported “Operation not permitted” opening the Docker Unix socket and had no available alternative. Local sockets required by Themis and JGroups also returned “Operation not permitted”.
- Independent SHA-256 values are dbf2f47163ac71b204c6d89f9b3fa9ef6046d099d365a3de0fcaef028bce7931 (C007) and c735c63061dd19134d78dcaa37d890a42c68b2f4a43cdf5a15577ba3137dff96 (C006). The patch headers and inventories agree on 18 and 27 unique paths respectively. C007 has 13 updates and five additions. The inventories overlap on 11 paths.
- GNU patch -p1 --batch --fuzz=0 reversed C007, reversed C006, reapplied C006 and reapplied C007 on the inventoried bytes in scratch. Every intervening and final file was checked against its inventory, including absence for additions. No offset, fuzz or reject occurred.
- Compared path, type and SHA-256 for 670 Candidate 006 and 671 Candidate 007 reactor input files, excluding target, node_modules, .git and .pki directories. All 13 reactor differences are declared Echo paths and match the inventoried states. All 658 other reactor inputs match, including the root and module POMs, deployment fixtures and other module sources. The recorded C006 full-tree identity is commit 81ff1866ab3dc29bf02b6a5332b4c321806cacc2, tree 355f8e66b720eddd1e5341fc65397ccc2fc907f4. This comparison used the preserved C006 review copy and the scratch reactor inputs. The full unfiltered tree object and Junie's transient execution-time inputs were not independently reconstructed.
- For each scratch input inventory, sort by path and concatenate UTF-8 relative-path, file-or-link type and SHA-256 fields separated by tabs and terminated by LF. The digest is 9590b8af5bd21d46c0810ad89e9b258d91281a011cf48b8f1442299984f2ac74 for C006 and f40d202f3ee1fb0c9651434c0a22f1cb15bffbeeca26e7a02a99a3e6e64f3804 for C007. The C006 comparison source was the prior review's scratch full directory. The C007 copy used the root POM, AGENTS, README and release JSON, all reactor modules, deployment and scripts.

## Commands and results

All invocations returned control before the relevant limit. JAVA_HOME and PATH selected JDK 21.

| Run | Command | Independent result |
| --- | --- | --- |
| C007 corrective selection | `timeout 300s mvn -B -o test -pl echo/echo-central -am '-Dtest=LogCentralProductionLossReportingTest,PermanentLossCoordinatorTest,BoundedLossReportRegisterTest,LogCentralConfigurationTest,LogCentralAssemblyTest,LogEventGrafanaDashboardTest,LogEventQueryServiceTest,LogEventReadAuthorizationTest,LogEventReadProvenanceTest,*Essential*,*Phi*' -Dsurefire.failIfNoSpecifiedTests=false` | **PASS**, 12.287 seconds. All 11 modules succeeded. Six matching suites ran 34 tests with zero failures, errors or skips. |
| C007 PostgreSQL/integration selection | `timeout 300s mvn -B -o test -pl echo/echo-central -am '-Dtest=LogEventProvenanceMigrationIT,LogCentralReaderCredentialRecoveryTest,LogRetrievalThemisPostgreSQLLiveIT,LogCentralPostgreSQLHaLiveIT' -Dsurefire.failIfNoSpecifiedTests=false` | **UNRESOLVED**, 2.593 seconds. Maven exited 1 after reporting one setup error per selected class. No intended SQL, credential, HA or live authorisation assertion ran. |
| C007 full reactor | `timeout 600s mvn -B -o verify` | **UNRESOLVED**, 11.793 seconds. Maven exited 1. Six modules succeeded, Themis Central stopped on seven socket errors and 49 modules were skipped. Named suite summaries before exit total 622 attempts, zero assertion failures and seven errors. Setup errors occurred in PostgresMemberProbeTest (four), OidcJwtVerifierTest (two) and JGroupsControlChannelTest (one). |
| C007 Echo regression selection | `timeout 300s mvn -B -o test -pl echo/echo-central -am '-Dtest=LogCentralViewerStartupIsolationTest,LegacyLogEventSignedContentTest,ContextualOpaqueIdentifierPrivacyTest,LogEventFactoryTest,LocalLoggerAppenderTest,CentralLogMessageProvenanceTest,SatelliteLogMessageProvenanceTest,LogCentralEventAdmissionTest,LogCentralPersistenceServiceTest,LogCentralDuplicateReplayTest,LogCentralPermanentLossTest,LogWireCodecTest,ThemisOperationAuthoriserTest,RetrievalScopeIntersectionTest,EchoSatelliteRuntimeTest,EventDeliveryServiceTest,JGroupsLogCentralReceiverTest,LogEventQueryServicePostgreSQLBoundaryTest' -Dsurefire.failIfNoSpecifiedTests=false` | **87 component PASS**, two intended environments **UNRESOLVED**, 11.562 seconds. Maven exited 1 after the JGroups receiver socket allocation and PostgreSQL precision Testcontainers setup errors. Both stopped before assertions. No assertion failures or skips. |
| C007 Themis Role selection | `timeout 180s mvn -B -o test -pl themis/themis-satellite -am '-Dtest=RoleRetrievalScopeTest,ThemisPolicyCoreTest,SatelliteAuthorityPlanTest,SatelliteAuthorityStateTest,RepresentativeGovernedHostTest' -Dsurefire.failIfNoSpecifiedTests=false` | **PASS**, 3.586 seconds. Five suites, 49 tests, zero failures, errors or skips. |
| C006 loss chronology control | `timeout 180s mvn -B -o clean test -pl echo/echo-central -am '-Dtest=LogCentralProductionLossReportingTest' -Dsurefire.failIfNoSpecifiedTests=false` | **Expected FAIL**, 12.736 seconds. C007 test overlaid on C006 source. Thirteen tests, one assertion failure, zero errors or skips. The replay timestamp regression reported “replay terminal observation precedes its own rollback”. The same test class passed 13/13 on C007 source. |
| C007 historical/restore predicates | Run the linked probe with Python 3 from the repository root. | **FAIL at the checked predicate boundary** for two malformed conditions. The probe evaluates the extracted portable SQL predicates in an in-memory SQLite fixture and checks the extracted constraint fragments separately. PostgreSQL, psql and live Retrieval outcomes remain unexecuted in this probe. |

## Predicate observations

    valid control: rollback boundary=6
      Retrieval [epoch, first, last, establishing count, establishing boundary]: [(1, 1, 1, 1, 5), (2, 7, 7, 1, 10)]
      migration: order and establishing-range guards both accept
      restore: order and establishing-range guards both accept
    invalid re-entry interval: rollback boundary=8
      Retrieval [epoch, first, last, establishing count, establishing boundary]: [(1, 1, 1, 1, 5), (2, 7, 7, 1, 10)]
      migration: order and establishing-range guards both accept
      restore: order and establishing-range guards both accept
    migration: fragment check accepts the OR-weakened constraint text; an unsigned null-correlation row satisfies it
    restore: fragment check accepts the OR-weakened constraint text; an unsigned null-correlation row satisfies it


[Reproducible probe source](bl-0012-candidate-007-independent-ledger-probe.py.txt)

## Named focused suite summaries

| Run | Suite | Executed | Failures | Errors | Skipped |
| --- | --- | ---: | ---: | ---: | ---: |
| focused | LogEventQueryServiceTest | 11 | 0 | 0 | 0 |
| focused | LogEventGrafanaDashboardTest | 1 | 0 | 0 | 0 |
| focused | PermanentLossCoordinatorTest | 2 | 0 | 0 | 0 |
| focused | LogCentralProductionLossReportingTest | 13 | 0 | 0 | 0 |
| focused | BoundedLossReportRegisterTest | 2 | 0 | 0 | 0 |
| focused | LogCentralConfigurationTest | 5 | 0 | 0 | 0 |
| pg | LogRetrievalThemisPostgreSQLLiveIT | 1 | 0 | 1 | 0 |
| pg | LogEventProvenanceMigrationIT | 1 | 0 | 1 | 0 |
| pg | LogCentralReaderCredentialRecoveryTest | 1 | 0 | 1 | 0 |
| pg | LogCentralPostgreSQLHaLiveIT | 1 | 0 | 1 | 0 |
| regressions | LogWireCodecTest | 7 | 0 | 0 | 0 |
| regressions | LogEventFactoryTest | 2 | 0 | 0 | 0 |
| regressions | SatelliteLogMessageProvenanceTest | 3 | 0 | 0 | 0 |
| regressions | ThemisOperationAuthoriserTest | 2 | 0 | 0 | 0 |
| regressions | LocalLoggerAppenderTest | 7 | 0 | 0 | 0 |
| regressions | EventDeliveryServiceTest | 14 | 0 | 0 | 0 |
| regressions | EchoSatelliteRuntimeTest | 1 | 0 | 0 | 0 |
| regressions | LogCentralEventAdmissionTest | 6 | 0 | 0 | 0 |
| regressions | JGroupsLogCentralReceiverTest | 1 | 0 | 1 | 0 |
| regressions | CentralLogMessageProvenanceTest | 2 | 0 | 0 | 0 |
| regressions | RetrievalScopeIntersectionTest | 4 | 0 | 0 | 0 |
| regressions | LogEventQueryServicePostgreSQLBoundaryTest | 1 | 0 | 1 | 0 |
| regressions | LegacyLogEventSignedContentTest | 1 | 0 | 0 | 0 |
| regressions | ContextualOpaqueIdentifierPrivacyTest | 23 | 0 | 0 | 0 |
| regressions | LogCentralPersistenceServiceTest | 6 | 0 | 0 | 0 |
| regressions | LogCentralPermanentLossTest | 3 | 0 | 0 | 0 |
| regressions | LogCentralDuplicateReplayTest | 1 | 0 | 0 | 0 |
| regressions | LogCentralViewerStartupIsolationTest | 5 | 0 | 0 | 0 |
| role | RoleRetrievalScopeTest | 3 | 0 | 0 | 0 |
| role | ThemisPolicyCoreTest | 13 | 0 | 0 | 0 |
| role | SatelliteAuthorityPlanTest | 21 | 0 | 0 | 0 |
| role | SatelliteAuthorityStateTest | 4 | 0 | 0 | 0 |
| role | RepresentativeGovernedHostTest | 8 | 0 | 0 | 0 |
| baseline | LogCentralProductionLossReportingTest | 13 | 1 | 0 | 0 |
