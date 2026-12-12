<!-- Copyright (c) 2026 Mark Hunter. SPDX-License-Identifier: GPL-3.0-or-later -->

# Candidate 005 independent execution record

Ubuntu OpenJDK 21.0.13.1 and Apache Maven 3.9.12. Build outputs were isolated under `/tmp/harmonia-c5-review.G3YVul`. The root copy used the checkout's root POM and module, deployment and script inputs. The focused copy used the root and reactor POMs and the Echo, Calliope and Themis module sources. Existing compiled targets were excluded. Candidate paths and hashes were checked against the final inventory. Maven used the available local artifacts in offline mode. [Source correspondence](bl-0012-candidate-005-independent-integrity.tsv) · [Per-suite counts](bl-0012-candidate-005-independent-execution-suites.tsv)

## Commands

The reactor execution below used the `source` copy. The three focused commands used the `focused` copy. Selectors were narrowed after the observed HTTP setup errors. Only the existing tests were executed.

```sh
JAVA_HOME=/usr/lib/jvm/java-21-openjdk-amd64 timeout -k 10s 540s mvn -o -B verify

JAVA_HOME=/usr/lib/jvm/java-21-openjdk-amd64 timeout -k 10s 240s mvn -o -B test \
  -pl echo/echo-central,echo/echo-satellite -am \
  -Dtest=LogEventFactoryTest,LogWireCodecTest,EventDeliveryServiceTest,ContextualOpaqueIdentifierPrivacyTest,LogCentralConfigurationTest,LegacyLogEventSignedContentTest,LogEventQueryServiceTest,LogRetrievalHttpServerTest,LogCentralDuplicateReplayTest,LogCentralProductionLossReportingTest,BoundedLossReportRegisterTest,LocalLoggerAppenderTest,LogCentralEventAdmissionTest \
  -Dsurefire.failIfNoSpecifiedTests=false

JAVA_HOME=/usr/lib/jvm/java-21-openjdk-amd64 timeout -k 10s 180s mvn -o -B test \
  -pl echo/echo-central,echo/echo-satellite -am \
  -Dtest=LogEventFactoryTest,LogWireCodecTest,EventDeliveryServiceTest,ContextualOpaqueIdentifierPrivacyTest,LogCentralConfigurationTest,LegacyLogEventSignedContentTest,LogEventQueryServiceTest,LogCentralDuplicateReplayTest,LogCentralProductionLossReportingTest,BoundedLossReportRegisterTest,LocalLoggerAppenderTest,LogCentralEventAdmissionTest \
  -Dsurefire.failIfNoSpecifiedTests=false

JAVA_HOME=/usr/lib/jvm/java-21-openjdk-amd64 timeout -k 10s 180s mvn -o -B test \
  -pl echo/echo-central,echo/echo-satellite -am \
  -Dtest=LogCentralPersistenceServiceTest,LogCentralPermanentLossTest,SatelliteLogMessageProvenanceTest,CentralLogMessageProvenanceTest,LogCentralViewerStartupIsolationTest,RoleRetrievalScopeTest,ThemisPolicyCoreTest,BootstrapAuthorityTest,SatelliteAuthorityStateTest,RetrievalScopeIntersectionTest \
  -Dsurefire.failIfNoSpecifiedTests=false

timeout 12s docker version --format '{{.Server.Version}}'
```

## Results

| Execution | Maven result | Observed tests | Classification |
| --- | --- | --- | --- |
| reactor | Exit 1, 14.184 s. Six modules succeeded, Themis Central stopped at seven of 56. | 622 in 60 suites. 615 passed, seven setup errors, zero assertion failures or skips. | UNRESOLVED in this sandbox. `PostgresMemberProbeTest` (4), `OidcJwtVerifierTest` (2) and `JGroupsControlChannelTest` (1) raised `java.net.SocketException: Operation not permitted`. |
| focused | Exit 1, 15.095 s. Echo Central stopped at 11 of 11. | 98 in 13 suites. 87 passed, 11 setup errors, zero assertion failures or skips. | 11 HTTP cases UNRESOLVED at endpoint bind. Representative error was `Log Retrieval API could not bind its configured internal endpoint`. |
| focused-local | Exit 0, 8.277 s. All 11 modules succeeded. | 86 in 12 suites. Zero failures, errors or skips. | PASS for selected unit/component checks. |
| focused-carried | Exit 0, 10.524 s. All 11 modules succeeded. | 51 in 10 suites. Zero failures, errors or skips. | PASS for selected unit/component checks. |
| Docker preflight | Exit 1, Docker API permission denied at `unix:///var/run/docker.sock`. | Database-dependent selections unexecuted. | UNRESOLVED in this sandbox, including real PostgreSQL boundary, reader credential rotation, migration, restore, HA and live Themis Retrieval. |

Commands completed inside their timeouts. No timeout or stall was observed. Execution blockers above identify the sandbox boundary. Reproduction of these tests requires an authorised environment with the necessary sockets and fixtures. [Junie's separate execution claims](UNRESOLVED-bl-0012-echo-candidate-005-executions.md)

## Post-emission provenance check

`python3 enterprise-architecture/tooling/architecture_review_evidence.py --version software-0.0.1 --iteration 001` returned **FAIL** for the iteration. The checker read 46 records, reported 24 unresolved original event times, and flagged eight pre-existing record-format issues. Six flags concern fractional-second filename prefixes, which the tool compares with a whole-second rendering of the recorded event. The other flags concern a prior implementation report's offset-aware production time and a prior DR-8 corrective Task's conventional timestamp field. The independent review Report passed its emission check. The independent review Task has an explicitly unresolved issuance time. This check establishes layout and timestamp-field correspondence only. The older sources and checker were preserved for Solution Architect treatment.
