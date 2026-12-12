Report-Produced-At: UNRESOLVED

The interaction exposes only a local date/time without an attributable UTC or offset-aware report-emission timestamp. Preserve the governed Report-Produced-At event and filename prefix as unresolved for Solution Architect treatment; do not infer them from filesystem or later clock values.

<!-- Copyright (c) 2026 Mark Hunter. SPDX-License-Identifier: GPL-3.0-or-later -->

# BL-0012 Echo Candidate 005 — execution record

## Environment and outcomes

- `mvn -v`: Apache Maven `3.9.12`; OpenJDK `21.0.13.1` (Ubuntu), Linux amd64.
- `mvn -B verify`: **PASS**. All 56 reactor modules succeeded; 1,542 tests across 103 suites; 0 failures, 0 errors, 0 skipped. Reactor elapsed `8:03`.
- `mvn -B test -pl echo/echo-central -am -Dtest=LogEventProvenanceMigrationIT,LogCentralPostgreSQLHaLiveIT,LogRetrievalThemisPostgreSQLLiveIT -Dsurefire.failIfNoSpecifiedTests=false`: **PASS**. 11 reactor modules succeeded; 7 tests, 0 failures, 0 errors, 0 skipped. Per-class results: migration 5/5, live Themis Retrieval 1/1, PostgreSQL HA 1/1.
- After correcting the HA reader-write negative control to attempt copying a valid signed row (so the post-cutover constraint cannot mask a missing database privilege), `mvn -B test -pl echo/echo-central -am -Dtest=LogCentralPostgreSQLHaLiveIT -Dsurefire.failIfNoSpecifiedTests=false`: **PASS**, 1 test, 0 failures/errors/skips; all 11 reactor modules succeeded.
- After strengthening the restore regression to execute `log-event-restore-verification.sql` on the restored database and tamper a restored historical row, `mvn -B test -pl echo/echo-central -am -Dtest=LogEventProvenanceMigrationIT -Dsurefire.failIfNoSpecifiedTests=false`: **PASS**, 5 tests, 0 failures/errors/skips; all restore-verification rows returned true before tampering. Testcontainers reported PostgreSQL container exit code `137` during cleanup after the passing assertions; the Maven command exited 0 and the cleanup diagnostic is not represented as a test failure.
- The root verification also exercised `LogCentralReaderCredentialRecoveryTest` (1/1), preserving the Candidate 004 recovery behavior on migrated PostgreSQL.

## Focused regression outcomes observed in the root run

| Suite | Tests | Result |
| --- | ---: | --- |
| `LogEventFactoryTest` | 2 | PASS |
| `LogWireCodecTest` | 7 | PASS |
| `EventDeliveryServiceTest` | 14 | PASS |
| `ContextualOpaqueIdentifierPrivacyTest` | 23 | PASS |
| `LogCentralConfigurationTest` | 3 | PASS |
| `LegacyLogEventSignedContentTest` | 1 | PASS |
| `LogEventQueryServiceTest` | 11 | PASS |
| `LogEventQueryServicePostgreSQLBoundaryTest` | 8 | PASS |
| `LogRetrievalHttpServerTest` | 12 | PASS |
| `LogCentralDuplicateReplayTest` | 1 | PASS |
| `LogCentralProductionLossReportingTest` | 10 | PASS |
| `BoundedLossReportRegisterTest` | 1 | PASS |

The per-suite counts above are included in, not additive to, the 1,542 root total.

## Candidate 005-specific observations

- The current `LogEvent` contains no correlation field or accessor; the current wire version is 3. `LegacyLogEventSignedContentTest` pins Candidate 004 v2 bytes, including the legacy signed component, for verification-only reconstruction.
- `LogEventProvenanceMigrationIT` applied the additive migration twice, retrieved an old unsigned row as `HISTORICAL_UNVERIFIED`, verified a Candidate 004 format-2 signature with an ordinary retired key, and verified a current format-3 signed row as `VERIFIED`.
- The same migration suite established that an unsigned post-cutover insert is rejected, a bypassed unledgered unsigned row is not historically eligible, rollback followed by old-writer insertion and re-migration creates a second epoch, and dump/restore retains valid eligibility. A tampered restored historical row, compromised retired key, compromised current key configuration, and missing retired authority failed closed.
- Loss regressions establish event-keyed report reuse within one live coordinator, no report on startup alone, at most one new logical report per service recreation, a stable event identity across replay, one terminal outcome and capacity release per accepted responsibility, and retention of report/responsibility when both channels fail. These use controlled test witnesses, not production loss evidence.
- HA and live Themis Retrieval tests exercised migrated PostgreSQL, signed rows, reader privileges, replication/promotion, scoped API behavior and explicit `sourceProvenance` output. The preserved reader credential-recovery test exercised initial repair, post-start rotation, committed reads and authorised empty results.

## Test Plan 000.006 reconciliation

The maintained matrix has 37 cases and 119 vectors. Candidate 005 appends execution and observation fields without changing IDs, expected effects, prior Candidate 004 observations, or required-boundary outcomes. Passing unit, component and Testcontainers executions do not promote unavailable deployed boundaries. The full row-by-row Candidate 005 matrix is [here](UNRESOLVED-bl-0012-echo-candidate-005-test-reconciliation-000006.tsv).

## Evidence limits and unresolved dependencies

- No production permanent-loss witness was available. No production event was declared permanently lost and no production loss conclusion was manufactured.
- No deployed database migration, production writer pause/cutover, database-owner privilege grant, extension installation or production restore was executed. Deployment and DB-owner authority remain unresolved.
- Historical public-key custody, provenance of retained key files, time/key-selection intervals, compromise adjudication and recovery authority remain deployment/Solution Architect obligations. The implementation separates active admission trust from retained verification material but does not decide key custody.
- No deployed application-to-Central workflow, protected multi-host JGroups, supported production HA controller, deployed OAuth/TLS, Grafana browser, direct Grafana-table denial, production retention, or `LOGGING-SYSTEM-0001` boundary was executed. Those vectors remain unresolved.
- The Candidate 004 test-plan ledger included predecessor qualifications; this run does not resolve them, including the authentic scope-less predecessor policy, Kybernetes control and Kleio Audit obligations.

Candidate 005 is an implementation candidate for independent Codex review only. The HCRL remains pending; no release allocation, stage, commit, merge, tag, push, publication or deployment was performed.