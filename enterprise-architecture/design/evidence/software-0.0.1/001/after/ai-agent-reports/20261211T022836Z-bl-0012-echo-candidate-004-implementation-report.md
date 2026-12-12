Report-Produced-At: 2026-12-11T02:28:36Z
Report-Amended-At: 2026-12-11T02:32:33Z — corrected repository-relative evidence links, exact supplementary test commands, and Candidate 004 reconciliation rows; original production timestamp preserved.
Task-Issued-At: UNRESOLVED — see the referenced Task; the operative instruction's attributable system time/offset was unavailable.

<!-- Copyright (c) 2026 Mark Hunter. SPDX-License-Identifier: GPL-3.0-or-later -->

# Implementation Report — BL-0012 Echo Candidate 004

## 1. Task and candidate identity

- Task: `../../before/ai-agent-tasks/UNRESOLVED-bl-0012-echo-candidate-004-implementation-task.md`.
- Authority: final BL-0012 Echo authority-clarification corrective instruction in this HCRL iteration; Software HCRL `software-0.0.1/001` DR-6 (ACCEPTED) and DR-3B (ACCEPTED WITH QUALIFICATION); Architecture `1.1.41`.
- Starting Git HEAD: `074dc04a120a5bff83d166931df834b02f3f028b`.
- Candidate 003 base patch SHA-256: `6516cd521af4860a4e09b468e6b09c6451569128a654f524b18dbc7be003d635`. The pre-implementation reverse-check succeeded against the worktree.
- Candidate 004 is the current uncommitted worktree: Candidate 003 Echo state plus the bounded changes inventoried below. The worktree also contained unrelated pre-existing changes outside this task; they were not altered, staged or discarded. No standalone incremental patch, commit or accepted HCRL was created. Independent review should inspect only the listed Candidate 004 files alongside the unchanged Candidate 003 baseline.
- Architecture-release identity remains unchanged. This is not software acceptance, HCRL completion, deployment, staging, commit, merge, tag or push.

## 2. Functional result and exact change inventory

### C3.2 — Reader credential rejection and recovery

- Added `echo/echo-central/src/main/java/net/fhirfactory/harmonia/echo/central/launch/RecoverableReaderDataSource.java`. It performs an explicit bounded login probe, classifies PostgreSQL SQLSTATE class `28` without exposing driver text, marks retrieval non-functional on connection failure, rereads the existing credential source during recovery, proves the refreshed login, and swaps the DataSource only after success.
- Updated `echo/echo-central/src/main/java/net/fhirfactory/harmonia/echo/central/launch/LogCentralAssembly.java` to prove the reader login before starting optional Themis-management/HTTP viewer services and to expose reader health/recovery through the existing viewer lifecycle.
- Updated `echo/echo-central/src/main/java/net/fhirfactory/harmonia/echo/central/LogCentralRuntime.java` with a reader-unavailable reason and an in-place recovery path. Essential receipt/persistence are not restarted when an already running viewer's reader credential is rejected; the existing host recovery loop remains the retry mechanism.
- Added `echo/echo-central/src/test/java/net/fhirfactory/harmonia/echo/central/retrieval/LogCentralReaderCredentialRecoveryTest.java` and a runtime in-place-recovery regression. The PostgreSQL 16.5/Testcontainers test uses a credential file, real Retrieval HTTP server and Themis authority fixture; it covers bad startup credentials, essential commits during reader failure, credential rotation after a successful read, same-viewer recovery, 503 `STORE_UNAVAILABLE` versus HTTP 200 empty results.
- Updated `echo/echo-central/src/test/java/net/fhirfactory/harmonia/echo/central/launch/LogCentralViewerStartupIsolationTest.java` for the revised persistence evidence contract.

### C3.3 — Contextually bound identifiers through persisted retrieval

- Added API record `echo/echo-api/src/main/java/net/fhirfactory/harmonia/echo/api/provenance/LogEventSourceAttestation.java` and Central verifier `echo/echo-central/src/main/java/net/fhirfactory/harmonia/echo/central/provenance/SatelliteSourceAttestationVerifier.java`. Verification uses the existing provisioned Satellite Ed25519 trust anchor, signer/origin equality, severity-derived domain and recomputation of the canonical event digest; it introduces no new trust source.
- Changed `echo/echo-central/src/main/java/net/fhirfactory/harmonia/echo/central/transport/CentralLogMessageProvenance.java`, `JGroupsLogCentralReceiver.java`, `LogCentralEventHandler.java` and `LogCentralEventAdmission.java` to preserve and verify that source attestation before accepted Central admission. `LogCentralPersistenceService.admit` requires structural source/event correspondence.
- `echo/echo-central/src/main/java/net/fhirfactory/harmonia/echo/central/persistence/PendingWrite.java` now retains the immutable signature through retries. `LogEventJdbcBatch.java` writes `source_signature`; `echo/echo-central/src/main/resources/db/log-event-schema.sql` declares it as 64-byte `BYTEA NOT NULL`. Retrieval selects the proof and verifies every row before returning any result; missing, malformed, tampered or foreign-source-bound rows fail closed.
- Added `echo/echo-central/src/test/java/net/fhirfactory/harmonia/echo/central/testing/TestSatelliteAttestations.java`; updated persistence, admission, receiver, replay, PostgreSQL HA, query-service and live Retrieval fixtures to use real test Ed25519 signatures. Added PostgreSQL boundary negatives for a missing legacy signature, a changed correlation identifier, and a valid-looking foreign origin included in the query scope. `ContextualOpaqueIdentifierPrivacyTest.java` retains the synthetic UUIDv4/MRN contextual probes.
- Updated `echo/README.md` with an identifier ownership/use/binding inventory, persisted-signature behavior and the distinction between caller query filters and source provenance.

### C3.4 — Convergent terminal loss disposition

- Added package-private `echo/echo-central/src/main/java/net/fhirfactory/harmonia/echo/central/persistence/LossDispositionGate.java` to serialize explicit and automatic loss confirmation with per-event claim ownership, terminal report recording and once-only release. The terminal state is set before observer callbacks; unresolved evidence/reporting continues to retain ownership and retry responsibility.
- Updated `echo/echo-central/src/main/java/net/fhirfactory/harmonia/echo/central/persistence/LogCentralPersistenceService.java`, `PendingWrite.java`, `PermanentLossCoordinator.java` and `LossReport.java` to use the gate. `LossReport` now carries a Central-assigned `reconciliationId`; caller-supplied evidence identifiers are not emitted in the report. The generated report/reconciliation identifiers are distinct from the pending event and source node identities.
- Added the competing automatic/explicit, repeated/stale confirmation regression in `echo/echo-central/src/test/java/net/fhirfactory/harmonia/echo/central/persistence/LogCentralProductionLossReportingTest.java` and retained the existing retry, failure and alternative-channel tests. Updated `echo/echo-central/src/test/java/net/fhirfactory/harmonia/echo/central/privacy/ContextualOpaqueIdentifierPrivacyTest.java` to target the Central reconciliation identifier.

### Preserved C3.1

No C3.1 precision or half-open interval arithmetic was changed. Existing exact PostgreSQL boundary tests and the live Echo API partial-overlap test passed in the verification below.

### Complete source/test/document inventory

- Production: `echo/README.md`; `echo/echo-api/src/main/java/net/fhirfactory/harmonia/echo/api/provenance/LogEventSourceAttestation.java`; and under `echo/echo-central/src/main/java/net/fhirfactory/harmonia/echo/central/`: `LogCentralRuntime.java`, `launch/LogCentralAssembly.java`, `launch/RecoverableReaderDataSource.java`, `provenance/SatelliteSourceAttestationVerifier.java`, `transport/CentralLogMessageProvenance.java`, `transport/LogCentralEventHandler.java`, `transport/LogCentralEventAdmission.java`, `transport/JGroupsLogCentralReceiver.java`, `persistence/LossDispositionGate.java`, `persistence/LossReport.java`, `persistence/PermanentLossCoordinator.java`, `persistence/PendingWrite.java`, `persistence/LogCentralPersistenceService.java`, `persistence/LogEventJdbcBatch.java`, and `retrieval/LogEventQueryService.java`; plus `echo/echo-central/src/main/resources/db/log-event-schema.sql`.
- Tests: new `echo/echo-central/src/test/java/net/fhirfactory/harmonia/echo/central/retrieval/LogCentralReaderCredentialRecoveryTest.java` and `echo/echo-central/src/test/java/net/fhirfactory/harmonia/echo/central/testing/TestSatelliteAttestations.java`; updated under `echo/echo-central/src/test/java/net/fhirfactory/harmonia/echo/central/`: `LogCentralRuntimeTest.java`, `launch/LogCentralViewerStartupIsolationTest.java`, `transport/LogCentralEventAdmissionTest.java`, `transport/JGroupsLogCentralReceiverTest.java`, `persistence/LogCentralDuplicateReplayTest.java`, `persistence/LogCentralPersistenceServiceTest.java`, `persistence/LogCentralPermanentLossTest.java`, `persistence/LogCentralProductionLossReportingTest.java`, `persistence/LogCentralPostgreSQLHaLiveIT.java`, `retrieval/LogEventQueryServiceTest.java`, `retrieval/LogEventQueryServicePostgreSQLBoundaryTest.java`, `retrieval/LogRetrievalThemisPostgreSQLLiveIT.java`, and `privacy/ContextualOpaqueIdentifierPrivacyTest.java`.
- No changes were made to the maintained Logging Test Plan revision `000.006`. Its candidate-specific reconciliation is the additive companion `../20261211T022836Z-bl-0012-candidate-004-test-plan-000006-reconciliation.tsv`; it preserves the Candidate 003 matrix and updates only the listed rows. Unlisted case/vector results and their obligations remain exactly as recorded in `../bl-0012-candidate-003-independent-test-reconciliation-000006.tsv`.

## 3. Verification evidence

All final commands below ran on Linux with `JAVA_HOME=/usr/lib/jvm/java-21-openjdk-amd64` and JDK 21. PostgreSQL-backed tests used Testcontainers PostgreSQL `16.5`; the live Retrieval test used the repository's Keycloak/Themis/PostgreSQL test fixture.

1. Focused Candidate 004 selection — **PASS**, 94 tests, 0 failures, 0 errors, 0 skipped; 11 Maven reactor modules succeeded:

   `JAVA_HOME=/usr/lib/jvm/java-21-openjdk-amd64 PATH=/usr/lib/jvm/java-21-openjdk-amd64/bin:$PATH mvn -B -pl echo/echo-central -am -Dtest=LogCentralReaderCredentialRecoveryTest,LogCentralRuntimeTest,LogCentralProductionLossReportingTest,LogCentralPersistenceServiceTest,LogCentralPermanentLossTest,LogCentralEventAdmissionTest,LogEventQueryServiceTest,LogEventQueryServicePostgreSQLBoundaryTest,ContextualOpaqueIdentifierPrivacyTest,LogRetrievalHttpServerTest,LogCentralViewerStartupIsolationTest -Dsurefire.failIfNoSpecifiedTests=false test`

2. Full solution verification — **PASS**, `JAVA_HOME=/usr/lib/jvm/java-21-openjdk-amd64 PATH=/usr/lib/jvm/java-21-openjdk-amd64/bin:$PATH mvn -B verify`; all 56 reactor modules succeeded in 7m44s, with no build/test failures. The command was bounded at 600 seconds. Repository-wide unit, integration, and architecture/conformance suites configured for this Maven lifecycle completed.

3. PostgreSQL HA LiveIT — **PASS**, 1/1 live test; controlled synchronous primary/standby, least-privilege writer/reader, failover/promotion, signed-row readback and replay. Command: `JAVA_HOME=/usr/lib/jvm/java-21-openjdk-amd64 PATH=/usr/lib/jvm/java-21-openjdk-amd64/bin:$PATH mvn -B -pl echo/echo-central -am -Dtest=LogCentralPostgreSQLHaLiveIT -Dsurefire.failIfNoSpecifiedTests=false test`.

4. Echo Retrieval LiveIT — **PASS**, 1/1 live test; Keycloak test provider, Themis authority fixture, PostgreSQL, actual HTTP API, scoped/empty queries, partial overlap, denial and validation-failure scenarios. Command: `JAVA_HOME=/usr/lib/jvm/java-21-openjdk-amd64 PATH=/usr/lib/jvm/java-21-openjdk-amd64/bin:$PATH mvn -B -pl echo/echo-central -am -Dtest=LogRetrievalThemisPostgreSQLLiveIT -Dsurefire.failIfNoSpecifiedTests=false test`.

5. Credential recovery is also included in the 94-test focus and full verify. Its exercised boundary is the actual PostgreSQL/HTTP/Themis test fixture, not the deployed `LogCentralAssembly`, production identity provider, Grafana or TLS ingress.

6. Transport/replay regressions — **PASS**, 2 tests, 0 failures/errors/skips; `JGroupsLogCentralReceiverTest` and `LogCentralDuplicateReplayTest`. Command: `JAVA_HOME=/usr/lib/jvm/java-21-openjdk-amd64 PATH=/usr/lib/jvm/java-21-openjdk-amd64/bin:$PATH mvn -B -pl echo/echo-central -am -Dtest=LogCentralDuplicateReplayTest,JGroupsLogCentralReceiverTest -Dsurefire.failIfNoSpecifiedTests=false test`. JGroups emitted the expected invalid-`FixedMembershipToken` authentication warning for its rejection case.

### Bounded diagnostic outcome

An earlier focused Maven invocation was returned as **TIMEOUT** after a 300-second bound before Maven completion. Partial Surefire output showed the loss-reporting test class completed with 8 passing cases; no final reactor result, thread dump or durable exact command transcript was retained for that invocation. The exact selected-test command is **UNRESOLVED** and has not been reconstructed. The available evidence establishes only that a focused `mvn -B -pl echo/echo-central -am -Dtest=… -Dsurefire.failIfNoSpecifiedTests=false test` invocation did not return within 300 seconds; the tool returned control at the bound. No process dump was captured, so the last meaningful progress and cause beyond the completed class are unknown. This TIMEOUT is not used as verification evidence and does not establish an implementation failure. The prepared-statement test doubles were subsequently updated to accept the new JDBC `setBytes` binding; the final, explicitly listed focused command completed with 94 PASS and full `mvn -B verify` completed successfully. No unchanged retry was performed. If this timeout recurs, preserve the exact command and Maven log, capture thread/process state immediately at the 2-minute no-progress threshold, and terminate under the bounded-run rules before making any source change.

The focused run emitted a PostgreSQL container exit-code-137 cleanup notice after the boundary tests had passed; it did not fail the test command. The full reactor emitted non-fatal empty-JAR warnings for empty modules. Neither is counted as a test failure.

## 4. 37-case / 119-vector reconciliation

The additive reconciliation file references the accepted Test Plan `000.006` and prior complete Candidate 003 matrix. It records Candidate 004 observations, required-boundary outcomes, and remaining obligations for affected rows. It does not promote fixture results to live/System evidence. Among the changed rows:

- `LOGGING-STORE-0007.02` and `.05` are `PASS` only at their controlled component boundaries; the production loss evidence authority remains unresolved. `LOGGING-STORE-0007.03` and `.04` remain unresolved for the required independent loss/replay evidence.
- `LOGGING-PRIVACY-0004.03` has component-level PASS probes; full source-to-live-output assurance remains unresolved. Persisted missing/tampered/foreign-source tests pass at the PostgreSQL query-service boundary; API/Grafana disclosure assurance remains unresolved.
- `LOGGING-VIEW-0001.05`, `.06` and `.08` pass at the specified live Echo API boundary. This does not claim Grafana presentation.
- `LOGGING-VIEW-0002.05` and `.06` demonstrate reader rejection, 503-vs-empty distinction and recovery in the live test fixture. They remain unresolved at the broader deployed API/Grafana boundary.
- `LOGGING-STORE-0002`, `LOGGING-STORE-0005`, `LOGGING-STORE-0006`, `LOGGING-CENTRAL-0001`, `LOGGING-CENTRAL-0002`, `LOGGING-VERIFY-0001` and `LOGGING-SYSTEM-0001` retain the specific outstanding live HA-controller, overlap/fault, secured JGroups, deployed delivery-to-view or Grafana obligations recorded in the addendum. All other case/vector statuses inherit the prior matrix unchanged.

## 5. Unresolved dependencies and limits

- **Production permanent-loss evidence:** source, authority, freshness/coverage of durable and recoverable copies, and deployable verifier remain **UNRESOLVED** under DR-3B. Controlled fixtures establish only behavior under their stipulated facts; the implementation does not confirm production permanent loss without a positive verifier result.
- **Existing database migration:** the schema resource now requires `source_signature BYTEA NOT NULL CHECK (octet_length(source_signature) = 64)`. No deployed migration or historical-row backfill was performed or authorised. `CREATE TABLE IF NOT EXISTS` does not add this column to an existing table: deployment against an old schema will retain accepted work on writer INSERT failure and fail Retrieval closed when the column is absent. A database-owner-authorised migration and disposition of unsigned historical rows are required before rollout.
- **Trust-anchor retention:** removing/rotating an old Satellite anchor can make its historical rows unverifiable; Retrieval deliberately fails closed. Production key-retention/rotation treatment was not established here.
- **Deployed assurance:** no production Grafana/OAuth/TLS/browser, two-host secured JGroups, actual Harmonia HA controller, both-member outage, full production assembly, representative System ingress/processing/egress, Kybernetes or Kleio exercise was performed. Preserve all corresponding Test Plan obligations.
- **Historical timeout provenance:** exact selected-test command and thread-level diagnostics from the earlier 300-second timeout were not retained; it remains a reported TIMEOUT, not a PASS/FAIL inference.

## 6. Review disposition

Candidate 004 is returned in the current worktree for independent Codex review. Software HCRL `software-0.0.1/001` remains pending; no software acceptance or HCRL completion is asserted. No repository changes were staged or committed, and no merge, tag, push or deployment was performed.