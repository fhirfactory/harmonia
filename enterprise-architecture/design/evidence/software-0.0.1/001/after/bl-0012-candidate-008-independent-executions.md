<!-- Copyright (c) 2026 Mark Hunter. SPDX-License-Identifier: GPL-3.0-or-later -->

# Candidate 008 independent verification evidence

## Exact source and environment

All builds ran in a disposable directory extracted from `git archive HEAD` at commit `81ff1866ab3dc29bf02b6a5332b4c321806cacc2`, tree `355f8e66b720eddd1e5341fc65397ccc2fc907f4`. From that state, `git apply --check` and `git apply` succeeded for Candidate 007 and then Candidate 008, with the reported checksums and all path preimage/postimage checks satisfied. The [independent inventory](bl-0012-candidate-008-independent-integrity.tsv) records the Candidate 008 before, after and worktree digests. Every Candidate 007 inventory result unaffected by the Candidate 008 patch matched the reconstruction and worktree. No build ran in the shared worktree.

Independent environment was Linux amd64, OpenJDK `21.0.13.1` under `/usr/lib/jvm/java-21-openjdk-amd64`, Maven `3.9.12`, with Maven offline against the available dependency cache. Each Maven command used `JAVA_HOME=/usr/lib/jvm/java-21-openjdk-amd64`. Direct `timeout 10s docker info --format '{{.ServerVersion}}'` returned Docker API permission denied on `/var/run/docker.sock`. No standalone `psql` or `postgres` executable was available. The attempted Testcontainers suites reproduced the setup failure, with `java.net.SocketException: Operation not permitted` and `Could not find a valid Docker environment`. No command timed out or stalled.

## Independent execution

| Command | Observed outcome |
| --- | --- |
| `timeout 300s mvn -o -B test -pl echo/echo-central -am -Dtest=LogEventQueryServiceTest,LogEventGrafanaDashboardTest,LogCentralProductionLossReportingTest,PermanentLossCoordinatorTest,LogEventProvenanceMigrationIT -Dsurefire.failIfNoSpecifiedTests=false` | **PASS** for 27 component tests (11 query, 1 Grafana, 13 reporting, 2 coordinator). **UNRESOLVED** for `LogEventProvenanceMigrationIT.startDatabase`. The class setup error is counted as one error by Surefire and none of the 31 PostgreSQL cases ran. Maven exit 1 after 12.674 s. |
| `timeout 900s mvn -o -B verify` | **UNRESOLVED** independent full verification. 622 class-level executions reported across 60 suites, including 615 passes and seven socket errors, with zero assertion failures. Reactor 6 success, 1 failure, 49 skipped. Themis Central stopped on `PostgresMemberProbeTest` (4 errors), `OidcJwtVerifierTest` (2) and `JGroupsControlChannelTest` (1), each with socket permission errors. Maven exit 1 after 12.267 s. |
| `timeout 300s mvn -o -B test -pl echo/echo-central -am -Dtest=LogEventQueryServiceTest,LogEventGrafanaDashboardTest,LogCentralProductionLossReportingTest,PermanentLossCoordinatorTest,LogRetrievalCredentialRecoveryTest,LogEventQueryServicePostgreSQLBoundaryTest -Dsurefire.failIfNoSpecifiedTests=false` | **PASS** for the same 27 component executions, counted once in the assessment. **UNRESOLVED** for the PostgreSQL timestamp boundary suite at class setup. The credential selector in this invocation matched no class. Maven exit 1 after 6.000 s. |
| `timeout 300s mvn -o -B test -pl echo/echo-central -am -Dtest=LogCentralReaderCredentialRecoveryTest,LogCentralViewerStartupIsolationTest,ContextualOpaqueIdentifierPrivacyTest,CentralLogMessageProvenanceTest,SatelliteLogMessageProvenanceTest,LocalLoggerAppenderTest,LogCentralPersistenceServiceTest,LogCentralPermanentLossTest,LogCentralEventAdmissionTest,SatelliteAuthorityStateTest,PolicyRepositoryCodecTest -Dsurefire.failIfNoSpecifiedTests=false` | **PASS** for 66 tests across 10 suites. **UNRESOLVED** for `LogCentralReaderCredentialRecoveryTest` at PostgreSQL fixture setup. Maven exit 1 after 11.069 s. |
| JDK 21 direct probe of compiled `HistoricalProvenanceEpochs`, using synthetic JDBC rows | **PASS**, 10 checks. Valid epoch membership and matching count/digest. Rejection of changed count, re-entry at the rollback boundary, absent rollback, absent establishment, duplicate cutover ID, decreasing boundary, orphan rollback, missing boundary and empty history. This probe makes no SQL engine, request transport or deployment claim. [Probe source](bl-0012-candidate-008-independent-epoch-probe.java.txt) |

To reproduce the direct probe after compiling Echo Central in a reconstructed candidate, set `review_tmp` to a writable disposable directory and copy the linked source there as `HistoricalEpochReviewProbe.java`. From the reconstruction root, run the following with JDK 21.

```bash
candidate_classes="$PWD/echo/echo-central/target/classes"
javac -cp "$candidate_classes" -d "$review_tmp" "$review_tmp/HistoricalEpochReviewProbe.java"
java -cp "$review_tmp:$candidate_classes" net.fhirfactory.harmonia.echo.central.retrieval.HistoricalEpochReviewProbe
```

## Retained execution and accounting

Class-level Surefire summaries were counted once per run. Named class summaries and Maven aggregate summaries were parsed separately. All nine archive XML files were cross-checked by counting individual `testcase` elements and their failure/error/skip children against the suite declarations. Reactor counts include long module names printed without dot padding. Files, selected resources and reported environment were checked against the candidate submission. The current review did not observe Junie's checkout at execution time.

| Run | Class executions and reactor result |
| --- | --- |
| Exact Candidate 007 baseline with Candidate 008 migration tests overlaid | 31 tests, six assertion failures, 0 errors/skips. Extended baseline adds 15 passing loss controls for 46 total, still six failures. Both reproduce the same defects. [Baseline transcript](UNRESOLVED-bl-0012-echo-candidate-008-maven-c007-baseline.log) · [Extended baseline](UNRESOLVED-bl-0012-echo-candidate-008-maven-c007-baseline-loss-controls.log) |
| Candidate 008 focused PostgreSQL 16.5 and loss controls | 46/46, 0 failures/errors/skips, 11/11 reactor modules. The XML contains 31 migration/restore and Retrieval cases, 13 production-loss reporting controls and 2 coordinator cases. The transcript records the actual container and psql rejection reasons for the new bounds and constraint checks. [Focused transcript](UNRESOLVED-bl-0012-echo-candidate-008-maven-focused-regressions.log) · [Surefire XML](surefire-reports-candidate-008.tar.gz) |
| Initial full Candidate 008 run and fixture correction | 780 class executions across 96 suites with one error in the signed-only Retrieval mock, which had omitted the empty initial ledger. Reactor 10 success, 1 failure, 45 skipped. The corrected mock supplied both empty epoch and INITIAL cutover rows. Targeted rerun passed 11/11. [Initial transcript](UNRESOLVED-bl-0012-echo-candidate-008-maven-full-verify.log) · [Fixture rerun](UNRESOLVED-bl-0012-echo-candidate-008-maven-retrieval-fixture.log) |
| Final JDK 21 `mvn -B verify` | 780 class executions across 96 named summaries, 0 failures/errors/skips, 56/56 reactor modules. Nine aggregate summaries repeat the same 780 executions. The default root selection omits `LogEventProvenanceMigrationIT`, verified in the separate focused run. The full run includes 8 PostgreSQL timestamp tests and 1 PostgreSQL reader credential recovery test. [Final transcript](UNRESOLVED-bl-0012-echo-candidate-008-maven-full-verify-retry-1.log) |
| Supplemental raw logs outside the Candidate 008 inventory | Four additional transcripts correspond to intermediate baseline or focused runs. The baseline logs show, in their reported progression, 30 with 3 failures/3 errors, 30 with 5 failures, and 31 with 6 failures. The additional focused log reports 46 passes. They were inspected as supplementary history and do not contribute to the final accounting. |
