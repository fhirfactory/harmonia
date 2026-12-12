Report-Produced-At: UNRESOLVED

Event source: The attributable completed-report-emission system timestamp was unavailable. No local-clock or filesystem timestamp was substituted; preserve the timestamp and filename-prefix limitation for Solution Architect treatment.

<!-- Copyright (c) 2026 Mark Hunter. SPDX-License-Identifier: GPL-3.0-or-later -->

# BL-0012 Echo Candidate 008 execution and integrity record

**Task:** [Candidate 008 Task](../before/ai-agent-tasks/UNRESOLVED-bl-0012-echo-candidate-008-task.md). **Pending HCRL:** [software-0.0.1/001](../../../../review/software-0.0.1/hcrl-software-0.0.1-001.pending.md). Candidate 007 remains unaccepted; this record does not accept Candidate 008, complete the HCRL, allocate a release, or authorise deployment or Git transitions.

## Environment and exact predecessor

- Linux x86_64; OpenJDK `21.0.13.1` (Ubuntu build, `/usr/lib/jvm/java-21-openjdk-amd64`); Maven `3.9.12`; PostgreSQL Testcontainers image `postgres:16.5`.
- The pre-implementation state was HEAD `81ff1866ab3dc29bf02b6a5332b4c321806cacc2`, tree `355f8e66b720eddd1e5341fc65397ccc2fc907f4`, plus the exact Candidate 007 patch. The Candidate 007 patch checksum `dbf2f47163ac71b204c6d89f9b3fa9ef6046d099d365a3de0fcaef028bce7931` matched its sidecar; its 18-path inventory matched the pre-implementation worktree. Candidate 007 and pre-existing independent-review artefacts were preserved outside this corrective delta.
- Candidate 007 baseline regressions were run in a disposable archive reconstructed from `git archive HEAD` plus the exact Candidate 007 patch, with only the Candidate 008 PostgreSQL regression test source overlaid. No Candidate 008 production source was present in that baseline.

## Executed Maven verification

All commands used the bounded `timeout` shown and the explicit JDK 21 environment. Raw stdout/stderr transcripts are retained beside this record.

| Result | Command and evidence |
| --- | --- |
| **FAIL — expected C007 defect reproduction** | `JAVA_HOME=/usr/lib/jvm/java-21-openjdk-amd64 timeout 300s mvn -B test -pl echo/echo-central -am -Dtest=LogEventProvenanceMigrationIT -Dsurefire.failIfNoSpecifiedTests=false` in the C007 archive with C008 regression tests overlaid: `31` tests, `6` failures, `0` errors, `0` skipped. The failures were the three re-entry lower-bound paths (Retrieval, migration, restore), invalid global cutover ordering in Retrieval, and weakened proof-constraint acceptance in migration and restore. [Raw transcript](UNRESOLVED-bl-0012-echo-candidate-008-maven-c007-baseline.log) |
| **FAIL — expected C007 defect reproduction with preservation controls** | `JAVA_HOME=/usr/lib/jvm/java-21-openjdk-amd64 timeout 300s mvn -B test -pl echo/echo-central -am -Dtest=LogEventProvenanceMigrationIT,LogCentralProductionLossReportingTest,PermanentLossCoordinatorTest -Dsurefire.failIfNoSpecifiedTests=false` against the same C007 source: `46` tests, `6` failures, `0` errors, `0` skipped. The `13` production-loss reporting tests and `2` coordinator tests passed; the six failures remained confined to the new DR-9 regression cases. [Raw transcript](UNRESOLVED-bl-0012-echo-candidate-008-maven-c007-baseline-loss-controls.log) |
| **PASS — focused PostgreSQL and preservation selection** | The same three-class selection against Candidate 008: `46` tests, `0` failures/errors/skips, comprising `31` `LogEventProvenanceMigrationIT`, `13` `LogCentralProductionLossReportingTest` and `2` `PermanentLossCoordinatorTest`. PostgreSQL `16.5` Testcontainers exercised the new lower-bound, global cutover, weakened-constraint, positive canonical constraint, historical unsigned retrieval and restore cases. [Raw transcript](UNRESOLVED-bl-0012-echo-candidate-008-maven-focused-regressions.log) |
| **PASS — corrected Retrieval unit fixture** | `JAVA_HOME=/usr/lib/jvm/java-21-openjdk-amd64 timeout 300s mvn -B test -pl echo/echo-central -am -Dtest=LogEventQueryServiceTest -Dsurefire.failIfNoSpecifiedTests=false`: `11` tests, `0` failures/errors/skips. The test double now supplies a valid empty `INITIAL` epoch and cutover, matching the migrated-store contract. [Raw transcript](UNRESOLVED-bl-0012-echo-candidate-008-maven-retrieval-fixture.log) |
| **FAIL — first full verification attempt, fixture error** | `JAVA_HOME=/usr/lib/jvm/java-21-openjdk-amd64 timeout 900s mvn -B verify`: `780` test executions across `96` class summaries, `0` assertion failures, `1` error and `0` skipped. The run reached Echo Central and reported one error in `LogEventQueryServiceTest.permittedPersistedCandidateRestoresOnlyAfterRawValidation`. The old signed-only mock had no epoch/cutover rows, which the new fail-closed Retrieval validation correctly rejects. The mock was corrected; this was a fixture error, not a production behavior change. The bounded command completed in approximately eight minutes without timeout or stall. [Raw transcript](UNRESOLVED-bl-0012-echo-candidate-008-maven-full-verify.log) |
| **PASS — full JDK 21 repository verification** | The unchanged `JAVA_HOME=/usr/lib/jvm/java-21-openjdk-amd64 timeout 900s mvn -B verify` command: all `56/56` reactor modules succeeded. Raw class-level results total `780` test executions across `96` class suite summaries, `0` failures, `0` errors, `0` skipped. The root run excludes the `*IT` migration suite under the repository's Surefire selection, so the PostgreSQL IT evidence is separately established by the focused `46/46` run above. [Raw transcript](UNRESOLVED-bl-0012-echo-candidate-008-maven-full-verify-retry-1.log) |

The root transcript also prints reactor-module aggregate totals in addition to class-level results. Those module totals sum to the same `780` executions and must not be added to the `780` class-level count. Summing both reporting layers would produce `1,560` tests across `105` summaries and double-count the same execution. This Candidate 008 raw log establishes `780/96`; the Candidate 007 raw full transcript was not supplied as predecessor evidence, so its previously reported total is not independently recalculated here.

The supporting [Surefire XML report bundle](surefire-reports-candidate-008.tar.gz) contains the C007 baseline and C008 focused class reports plus the C008 full-run Retrieval/Grafana reports. The raw full Maven transcript remains the authoritative source for the complete reactor test totals.

## Logging Test Plan 000.006 reconciliation

The maintained [Test Plan](../../../../../testing/plans/logging-test-plan.md) has SHA-256 `e385959bc3c8a23f798d6a8dffb835c062231a48dd78bcc9b59c1df157c8c3bf`. The [Candidate 008 reconciliation](test-reconciliation-000006.tsv) retains all `37` case IDs and `119` vector IDs from Candidate 007, preserving previous outcomes and adding a separate Candidate 008 observation column. Candidate-specific component and full-reactor evidence does not promote any live Integration or System result. In particular, LOGGING-SYSTEM-0001 remains unresolved; LOGGING-SYSTEM-0002 and LOGGING-SYSTEM-0003 remain deferred to their owning increments.

No Maven test was blocked, timed out or stalled. Unexecuted work is the Plan's deployed/live and System boundary evidence, not a Maven harness result. Applicable deployment and assurance obligations remain explicit below and in the Candidate 008 Report.

## Candidate integrity and restrictions

The [Candidate 007-to-008 patch](UNRESOLVED-bl-0012-echo-candidate-008.patch), its [SHA-256 sidecar](UNRESOLVED-bl-0012-echo-candidate-008.patch.sha256) and [per-path integrity inventory](integrity.tsv) identify the exact corrective delta. The patch excludes Maven `target/` outputs and the scratch reconstruction. The [Candidate 008 Report](ai-agent-reports/UNRESOLVED-bl-0012-echo-candidate-008-report.md) records the affected architecture axioms, implementation conformance, test limits and outstanding obligations.

No software acceptance, HCRL completion, Architecture modification, release allocation, production database operation, deployment, Git staging, commit, merge, tag or push occurred. Candidate 008 is returned for independent review; `software-0.0.1/001` remains pending.
