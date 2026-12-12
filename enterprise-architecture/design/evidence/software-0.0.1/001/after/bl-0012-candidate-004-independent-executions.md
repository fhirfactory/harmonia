<!-- Copyright (c) 2026 Mark Hunter. SPDX-License-Identifier: GPL-3.0-or-later -->

# Candidate 004 independent execution record

**Subject** · BL-0012 rev 000.006, Logging Test Plan rev 000.006, Software HCRL `software-0.0.1/001`. Base `074dc04a120a5bff83d166931df834b02f3f028b`, Candidate 003 patch SHA-256 `6516cd521af4860a4e09b468e6b09c6451569128a654f524b18dbc7be003d635`, Candidate 004 delta SHA-256 `10d348ff4e293153110a9a039118435a99a072de07d62598a90072e60871a6fb`. The runs used an isolated reconstruction of the reactor's working sources. R4 added only the retained review probes inside that copy. [Delta](bl-0012-candidate-004-independent-delta-from-003.patch) · [Probe patch](bl-0012-candidate-004-independent-review-probes.patch)

**Environment** · Linux x86_64 7.0.0-48-generic, Ubuntu OpenJDK 21.0.13.1, Maven 3.9.12, local Maven dependency cache in offline mode. Each Maven command ran from the root of the isolated reactor with the following environment.

```bash
export JAVA_HOME=/usr/lib/jvm/java-21-openjdk-amd64
export PATH=/usr/lib/jvm/java-21-openjdk-amd64/bin:$PATH
```

| Run | Bound and actual result | Observation |
| --- | --- | --- |
| R1 | 600 s plus 10 s kill grace. Maven exited 1 in 12.136 s. **UNRESOLVED** for socket-backed behavior and unexecuted downstream modules. | 60 suites, 615 PASS and seven harness errors. Themis Central `PostgresMemberProbeTest` (4), `OidcJwtVerifierTest` (2), and `JGroupsControlChannelTest` (1) stopped at socket creation/bind with `java.net.SocketException: Operation not permitted`. |
| R2 | 600 s plus 10 s kill grace. Maven exited 1 in 23.897 s. **UNRESOLVED** for the HTTP boundary and unexecuted downstream modules. | 80 suites, 737 PASS and 11 HTTP setup errors. After excluding the three denied Themis classes and the socket-dependent Echo receiver, `LogRetrievalHttpServerTest` could not bind its configured internal endpoint on loopback. Its one socket-free case passed. |
| R3 | 600 s plus 10 s kill grace. Maven exited 0 in 25.090 s. **PASS** for this selection. | All 56 reactor modules reached success. 79 Surefire suites / 736 PASS, zero failures, errors or skips within that selection. Test exclusions and `-DskipITs` limit coverage. Full unfiltered verification remains **UNRESOLVED**. |
| R4 | 120 s plus 10 s kill grace. Maven exited 0 in 4.194 s. **PASS** for four characterization assertions. | Probe substitutions relied on a PostgreSQL reader stub, JDBC row proxy and storage/witness fixtures. Two observations are adverse to the wider DR-6 and DR-3B contracts. No additional live scenario was executed. |
| P1 | 30 s plus 3 s kill grace. Exit 1. **FAIL** for iteration metadata validation. | Eight inherited mechanical errors and 20 unresolved records, including the Candidate 004 implementation and current review entry timestamps. [Validator result](bl-0012-candidate-004-independent-provenance-check.json) |
| S1 | 10 s bound. Docker CLI exited 1. **UNRESOLVED** for dependent live and PostgreSQL tests. | `permission denied while trying to connect to the docker API at unix:///var/run/docker.sock`. No escalation or alternate daemon was used. Loopback socket denial independently prevents the applicable HTTP/JGroups fixtures here. |

```bash
# R1
timeout -k 10s 600s mvn -B -o '-Dtest=*Test,!LogCentralReaderCredentialRecoveryTest,!LogEventQueryServicePostgreSQLBoundaryTest' -Dsurefire.failIfNoSpecifiedTests=false -DskipITs verify

# R2
timeout -k 10s 600s mvn -B -o '-Dtest=*Test,!LogCentralReaderCredentialRecoveryTest,!LogEventQueryServicePostgreSQLBoundaryTest,!PostgresMemberProbeTest,!OidcJwtVerifierTest,!JGroupsControlChannelTest,!JGroupsLogCentralReceiverTest' -Dsurefire.failIfNoSpecifiedTests=false -DskipITs verify

# R3
timeout -k 10s 600s mvn -B -o -fae '-Dtest=*Test,!LogCentralReaderCredentialRecoveryTest,!LogEventQueryServicePostgreSQLBoundaryTest,!PostgresMemberProbeTest,!OidcJwtVerifierTest,!JGroupsControlChannelTest,!JGroupsLogCentralReceiverTest,!LogRetrievalHttpServerTest' -Dsurefire.failIfNoSpecifiedTests=false -DskipITs verify

# R4 — apply the retained probe patch in a scratch copy of the exact Candidate 004 tree
timeout -k 10s 120s mvn -B -o -pl echo/echo-central -am '-Dtest=LogEventQueryServiceTest#independentReview*,LogCentralProductionLossReportingTest#independentReview*,LogCentralViewerStartupIsolationTest#independentReview*' -Dsurefire.failIfNoSpecifiedTests=false test

# P1, S1
timeout -k 3s 30s python3 enterprise-architecture/tooling/architecture_review_evidence.py --version software-0.0.1 --iteration 001
timeout 10s docker info --format '{{.ServerVersion}}'
```

The [JUnit inventory](bl-0012-candidate-004-independent-junit.tsv) records observations by run. R1, R2 and R3 repeat tests, so their counts are separate. R3 Echo counts were 11 API, 27 Satellite and 83 Central. The separately selected `LogCentralPostgreSQLHaLiveIT` and `LogRetrievalThemisPostgreSQLLiveIT`, container-backed `LogCentralReaderCredentialRecoveryTest` and `LogEventQueryServicePostgreSQLBoundaryTest`, and the Themis Failsafe live suites remain unexecuted here. There was no independent TIMEOUT or STALLED outcome. Junie's standalone reports of 94 focused passes, all 56 reactor modules, the two named Echo LiveITs and the earlier 300-second TIMEOUT retain their own attribution. [Junie report](ai-agent-reports/20261211T022836Z-bl-0012-echo-candidate-004-implementation-report.md)

Read-only conformance inspection compared the candidate with Architecture 1.1.41 DR-2–DR-4, Software DR-3B, DR-6 and DR-8 and the defined Echo/Themis boundaries. Candidate 004 introduced no POM delta from Candidate 003. Inspected the concrete writer, receiver, and Retrieval wiring, schema, source trust, execution and query bounds. Material exceptions are recorded in the review. No deployed architecture, policy activation, grant inspection or production HA check was available.
