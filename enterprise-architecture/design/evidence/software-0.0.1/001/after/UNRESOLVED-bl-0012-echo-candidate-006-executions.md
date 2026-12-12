<!-- Copyright (c) 2026 Mark Hunter. SPDX-License-Identifier: GPL-3.0-or-later -->

# Candidate 006 execution record

**Task-Issued-At:** UNRESOLVED. **Report-Produced-At:** UNRESOLVED. The attributable instruction-entry and completed-report-emission timestamps were not available as governed system events; no filesystem time, commit time or local-clock estimate was substituted. The filename prefix is consequently unresolved.

This record reports the final Candidate 006 verification under the pending Software HCRL `software-0.0.1/001`. Candidate 005 remains unaccepted. The exact starting state is recorded by the 59-path Candidate 005 inventory and patch; the Candidate 006 inventory and patch are linked in the [implementation Report](ai-agent-reports/UNRESOLVED-bl-0012-echo-candidate-006-report.md).

## Environment

- OpenJDK `21.0.13.1`, Ubuntu vendor, runtime `/usr/lib/jvm/java-21-openjdk-amd64`.
- Apache Maven `3.9.12`, Linux `amd64`, UTF-8, locale `en_AU`.
- PostgreSQL Testcontainers image `postgres:16.5`; Docker-backed migration, restore, HA and Themis cases executed successfully.

## Focused PostgreSQL migration/restore

**Command:**

```bash
JAVA_HOME=/usr/lib/jvm/java-21-openjdk-amd64 timeout 300s mvn -B test -pl echo/echo-central -am -Dtest=LogEventProvenanceMigrationIT -Dsurefire.failIfNoSpecifiedTests=false
```

**Result:** PASS — `LogEventProvenanceMigrationIT` ran 14 tests, 0 failures, 0 errors, 0 skips; all 11 reactor modules succeeded. PostgreSQL 16.5 Testcontainers started and shut down normally.

Coverage includes historical row content and identity replacement against a long-lived Retrieval service, format-2/format-3 compatibility, active migration no-op and epoch preservation, conservative adoption of one intact Candidate 005 active epoch, old nullable-constraint upgrade and NULL-format rejection, uncovered unsigned row rejection, missing Candidate 006 cutover ledger and missing rollback/re-entry rejection, recorded `INITIAL → ROLLBACK → REENTRY`, restore round-trip with the externally supplied digest, and missing baseline/empty ledger/removed epoch/tampering failures.

## Focused Echo verification

**Command:**

```bash
JAVA_HOME=/usr/lib/jvm/java-21-openjdk-amd64 timeout 300s mvn -B test -pl echo/echo-central -am -Dtest=LogCentralConfigurationTest,LogCentralViewerStartupIsolationTest,LogEventGrafanaDashboardTest,LogEventProvenanceMigrationIT,LogEventQueryServiceTest,LogEventQueryServicePostgreSQLBoundaryTest,BoundedLossReportRegisterTest,PermanentLossCoordinatorTest,LogCentralProductionLossReportingTest,LogCentralPostgreSQLHaLiveIT,LogRetrievalThemisPostgreSQLLiveIT,LogCentralReaderCredentialRecoveryTest -Dsurefire.failIfNoSpecifiedTests=false
```

**Result:** PASS — 61 tests, 0 failures, 0 errors, 0 skips across all 11 reactor modules; Maven completed in 2:11. This selection includes the 14 migration/restore tests, API/dashboard selector compatibility, missing/malformed historical-key behavior, compromised-current-key rejection, precision boundaries, reader credential recovery, access-order loss retention, evidence refresh, capped automatic reporting, explicit recovery, PostgreSQL HA, and live Themis Retrieval. `LogCentralViewerStartupIsolationTest` emitted its expected `VIEWER_CONFIGURATION_UNAVAILABLE` negative-path message; the test passed.

## Full applicable JDK 21 Maven verification

**Command:**

```bash
JAVA_HOME=/usr/lib/jvm/java-21-openjdk-amd64 timeout 540s mvn -B verify
```

**Result:** PASS — all 56 reactor modules succeeded; 105 suites ran 1,554 tests with 0 failures, 0 errors and 0 skips. Maven reported `BUILD SUCCESS` and `Total time: 08:13 min`, finishing at `2026-12-12T12:36:09+11:00`. The test log includes non-fatal empty-JAR warnings for modules with no sources/content; no dependency, Docker or test failure blocked verification.

`mvn -v` reported Apache Maven `3.9.12` and Java `21.0.13.1`. The independent Test Plan reconciliation preserves 37 case IDs and 119 vector IDs; it adds Candidate 006 observations at 11 applicable rows and does not change Candidate 005 status or claim a deployed/System PASS.

## Candidate patch reproducibility

`patch --dry-run -p1` succeeded against the preserved Candidate 005 snapshot. The patch was then applied to a disposable snapshot copy; a per-path SHA-256 comparison confirmed all 27 resulting paths matched Candidate 006 exactly. The resulting Candidate 006 patch, checksum sidecar and inventory are delivered separately and do not alter the Candidate 005 base or repository Git state.

## Scope and limits

- No production migration, rollback, restore, external database-owner operation, Grafana browser/OAuth/TLS exercise, deployment or Git write was performed.
- Closing `git status --short --untracked-files=all` listed 238 modified/untracked paths. Of the union of the 59-path Candidate 005 inventory and 27-path Candidate 006 patch, 169 status paths are outside; those additional paths were not reviewed, modified or staged. `echo/echo-central/src/main/resources/db/log-event-schema.sql` appears in the Candidate 005 inventory but is not status-dirty. `git diff --cached --quiet` passed, confirming an empty staged index.
- The controlled loss witness in tests does not establish an authoritative production-loss witness. Bounded duplicates across restart remain permitted; no durable exactly-once or global deduplication was added.
- The migration adopts only an active Candidate 005 state with the old equality-based proof constraint and at most one intact epoch. Multiple legacy epochs, a missing active constraint, uncovered historical rows, a missing Candidate 006 cutover ledger or an unrecorded rollback remain fail-closed and require owner review; the original Candidate 005 cutover time is unavailable.
- Historical Retrieval intentionally uses current-only trust when historical key verification cannot be established; signatures requiring unavailable retired keys remain unverifiable and undisclosed.
- Per-query historical digest verification prioritises correctness over caching and has not been performance-tested at production data volume.
- Deployed Echo–Themis binding, secured multi-host JGroups, supported production PostgreSQL HA/restore, key custody/compromise disposition, Grafana OAuth/TLS/browser controls, and `LOGGING-SYSTEM-0001` remain UNRESOLVED.

The [Candidate 006 Test Plan reconciliation](UNRESOLVED-bl-0012-echo-candidate-006-test-reconciliation-000006.tsv) retains all 37/119 items and their prior dispositions. This execution record does not accept Candidate 006 or complete the HCRL.
