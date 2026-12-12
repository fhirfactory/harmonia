Report-Produced-At: UNRESOLVED

Event source: The attributable completed-report-emission system timestamp was unavailable. No local-clock or filesystem timestamp was substituted; preserve the timestamp and filename-prefix limitation for Solution Architect treatment.

<!-- Copyright (c) 2026 Mark Hunter. SPDX-License-Identifier: GPL-3.0-or-later -->

# BL-0012 Echo Candidate 007 execution record

**Task:** [Candidate 007 Task](../before/ai-agent-tasks/UNRESOLVED-bl-0012-echo-candidate-007-task.md). **Candidate:** exact delta from Candidate 006, whose established base is commit `81ff1866ab3dc29bf02b6a5332b4c321806cacc2`, tree `355f8e66b720eddd1e5341fc65397ccc2fc907f4`. The Candidate 006 patch SHA-256 was verified as `c735c63061dd19134d78dcaa37d890a42c68b2f4a43cdf5a15577ba3137dff96`.

## Environment

- Linux x86_64; OpenJDK `21.0.13.1` (Ubuntu build, runtime `/usr/lib/jvm/java-21-openjdk-amd64`); Maven `3.9.12`.
- PostgreSQL integration tests used the repository's Testcontainers fixture with `postgres:16.5`.
- The pre-edit worktree had no tracked changes and six untracked Candidate 006 independent-review artefacts. Those six paths were left unchanged and are outside the Candidate 007 patch.

## Executed verification

| Command | Scope and result |
| --- | --- |
| In a disposable `git archive HEAD` copy, overlay only the Candidate 007 migration and loss-reporting regression test files, then run `JAVA_HOME=/usr/lib/jvm/java-21-openjdk-amd64 timeout 300s mvn -B test -pl echo/echo-central -am -Dtest=LogEventProvenanceMigrationIT,LogCentralProductionLossReportingTest -Dsurefire.failIfNoSpecifiedTests=false` | **Expected baseline FAIL**, establishing the regressions before production changes: 36 tests, 12 failures, 0 errors/skips. `LogEventProvenanceMigrationIT`: 23 run, 11 failed; `LogCentralProductionLossReportingTest`: 13 run, 1 failed. The failures were the invalid historical/migration/restore states and replay terminal chronology. Ten other reactor modules succeeded. No Candidate 007 production source was present in the disposable copy. |
| `JAVA_HOME=/usr/lib/jvm/java-21-openjdk-amd64 timeout 300s mvn -B test -pl echo/echo-central -am -Dtest=LogEventProvenanceMigrationIT,LogCentralProductionLossReportingTest,PermanentLossCoordinatorTest -Dsurefire.failIfNoSpecifiedTests=false` | **PASS**; 38 tests, 0 failures, 0 errors, 0 skipped. The 11-module reactor built the root, Calliope, Themis aggregate/API/core/Satellite/Central, Echo aggregate/API/Satellite/Central. `LogEventProvenanceMigrationIT`: 23/23; `LogCentralProductionLossReportingTest`: 13/13; `PermanentLossCoordinatorTest`: 2/2. PostgreSQL 16.5 Testcontainers exercised migration, historical Retrieval, restore verification and restoration round-trip. |
| `JAVA_HOME=/usr/lib/jvm/java-21-openjdk-amd64 timeout 600s mvn -B verify` | **PASS**; all 56 reactor modules succeeded, 1,560 tests across 105 suite summaries, 0 failures, 0 errors, 0 skipped. The final reactor log reported `BUILD SUCCESS` in 7:52. This is repository verification, not deployed integration or a System Test. |
| `JAVA_HOME=/usr/lib/jvm/java-21-openjdk-amd64 mvn -v` and `/usr/lib/jvm/java-21-openjdk-amd64/bin/java -version` | **PASS**; confirmed Maven `3.9.12` and OpenJDK `21.0.13.1` for the required verification environment. |
| `cd enterprise-architecture/design/evidence/software-0.0.1/001/after && sha256sum -c UNRESOLVED-bl-0012-echo-candidate-006.patch.sha256` | **PASS**; the preserved Candidate 006 patch checksum matched before Candidate 007 work. |

Baseline reproduction counts reconcile to the two failing class summaries: `23 + 13 = 36` tests, with 11 migration/retrieval/restore failures and one replay-chronology failure. Candidate 007 focused counts reconcile to the three class summaries in the emitted Maven output: `23 + 13 + 2 = 38`. The root total reconciles to 1,560 test executions over 105 suite summaries, independently summed from the actual Maven log; the Candidate 007 focused and root invocations both exited successfully within their bounded waits. Testcontainers used the available Docker daemon and PostgreSQL 16.5 image; no harness or dependency failure blocked verification.

## Focused regression outcomes

- Historical provenance: Retrieval rejects an establishing boundary before the epoch end and duplicate establishing links. Migration reapplication and the documented restore command reject both malformed states. Migration rejects an unrecognised same-named legacy proof constraint and a degraded current proof constraint when the ledger is absent. The positive Candidate 005 adoption fixture now restores both exact legacy constraints and succeeds only for that identified schema.
- Restore command: the actual documented psql invocation, without a command-line `ON_ERROR_STOP` override, rejects malformed and mismatched baselines with a non-zero exit and no `restoration_valid` row. Positive restore verification exits zero and emits the affirmative row only after validation.
- Loss chronology: a replayed terminal observation is not earlier than its own rollback. A stale assessment whose `verifiedAt` precedes the latest recorded attempt is rejected; the controlled replay retains correct responsibility/capacity release.
- Loss repetition: same-process eviction/replay admitted the same event three times and produced three distinct reports, each following a new responsibility. All 515 accepted responsibilities produced one `CONFIRMED_LOSS`; all 512 permits returned, and no new report appeared during the post-settlement quiet interval. This demonstrates bounded permitted repetition, not exactly-once reporting.
- Existing Grafana selector/API compatibility, Retrieval snapshot consistency, timestamp precision, credential recovery, historical-key startup isolation, historical signature validation and zero-PHI coverage were not reopened. Their existing suites were included in the full root verification.

## Test Plan reconciliation and evidence limits

The [Candidate 007 reconciliation](UNRESOLVED-bl-0012-echo-candidate-007-test-reconciliation-000006.tsv) copies Candidate 006's 156 rows and all prior dispositions, retaining exactly 37 case IDs and 119 vector IDs. It adds Candidate 007 observations only to the relevant historical-integrity, permanent-loss/replay and verification rows. Candidate-specific component/Testcontainers results remain separate from the required live/deployed boundaries.

The focused Maven invocation requires unchanged in-repository reactor inputs outside the patch: `pom.xml`, `calliope/pom.xml`, `themis/pom.xml`, `themis/themis-api/pom.xml`, `themis/themis-core/pom.xml`, `themis/themis-satellite/pom.xml`, `themis/themis-central/pom.xml`, `echo/pom.xml`, `echo/echo-api/pom.xml`, `echo/echo-satellite/pom.xml` and `echo/echo-central/pom.xml`, plus their in-repository module sources. No external worktree path outside the project root was required. Testcontainers also required the `postgres:16.5` image; that is an execution dependency, not a worktree path.

The authoritative production-loss witness, production database-owner cutover/rollback/restore authority, independent restore-baseline custody, deployed Echo–Themis binding, secured multi-host JGroups, supported production HA, Grafana OAuth/TLS/browser/direct-table controls, authentic predecessor-policy evidence and integrated `LOGGING-SYSTEM-0001` remain **UNRESOLVED**. No production database operation, deployment, Git staging, commit, merge, tag or push occurred. Candidate 007 remains pending independent review; this record does not accept the implementation or complete the HCRL.

## Candidate integrity and repository state

- The exact Candidate 006-to-007 patch contains 18 unique paths: 13 updates and five additions. The per-path Candidate 006 and Candidate 007 SHA-256 values in the [integrity inventory](UNRESOLVED-bl-0012-echo-candidate-007-integrity.tsv) match the corresponding repository bytes; every inherited preimage matches `HEAD`.
- `git apply --check` passed against a clean `git archive HEAD` of Candidate 006. `git apply --reverse --check` passed against the resulting Candidate 007 worktree. `git diff --check HEAD` passed.
- The Candidate 007 patch checksum sidecar and preserved Candidate 006 patch checksum sidecar both verified. The Git index remained empty; no staging or commit operation occurred.
- The initial worktree's six Candidate 006 independent-review artefacts were neither modified nor included in the Candidate 007 patch. The Candidate 007 matrix was reused with only its empty final observation cells encoded as quoted empty values; its first 18 fields match the Candidate 006 matrix, with exactly five new observations and no change to any prior disposition.

**Related evidence:** [Task](../before/ai-agent-tasks/UNRESOLVED-bl-0012-echo-candidate-007-task.md) · [Report](ai-agent-reports/UNRESOLVED-bl-0012-echo-candidate-007-report.md) · [Patch](UNRESOLVED-bl-0012-echo-candidate-007.patch) · [Patch checksum](UNRESOLVED-bl-0012-echo-candidate-007.patch.sha256) · [Integrity inventory](UNRESOLVED-bl-0012-echo-candidate-007-integrity.tsv)