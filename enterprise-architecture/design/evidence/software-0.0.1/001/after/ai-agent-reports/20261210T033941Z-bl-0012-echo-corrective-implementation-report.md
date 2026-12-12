Report-Produced-At: 2026-12-10T03:39:41Z

Event source: UTC system clock read immediately before emission of this Report. The corresponding Task-Issued-At and both continuation-disposition times remain UNRESOLVED (see the [corrective Task](../../before/ai-agent-tasks/unresolved-bl-0012-echo-corrective-implementation-task.md)).

<!-- Copyright (c) 2026 Mark Hunter. SPDX-License-Identifier: GPL-3.0-or-later -->

# Corrective Implementation Report — BL-0012 Echo (Software HCRL `software-0.0.1/001`)

**Status: corrective candidate SUBMITTED FOR INDEPENDENT REVIEW. Not accepted. Of the seven blockers, B3–B7 are corrected at Component level only, B1 is not closed (no deployed Grafana path), and B2 is fail-closed with the scope authority referred. No AC is met.**

## A. Revised implementation candidate

| Item | Value |
| --- | --- |
| Branch / base | `feature/BL-0012-Logging-Initial-Implementation` at HEAD `074dc04a120a5bff83d166931df834b02f3f028b` (Solution Architect transition; not reverted) |
| Candidate form | Unstaged working tree; no staging, commit, merge, tag or push performed |
| Candidate identity | [`20261210T033714Z-bl-0012-echo-corrective-candidate.patch`](../20261210T033714Z-bl-0012-echo-corrective-candidate.patch), SHA-256 `e0fe0403ab08610be0939830ba0dbc263330a90327d3303545a28b6b440c6c07`, 62 file diffs under `echo/` and `deployment/echo/`; applies cleanly to `git archive HEAD` (C5) |
| Preserved | The earlier candidate patches, independent review, matrix, executions and source-integrity records are unchanged |

New modules: none. New build dependency: the existing `themis-core` is declared directly in `echo-satellite` and `echo-central` for the existing `Ed25519SignatureService`/`TrustAnchors`, consistent with the Calliope → `themis-api` → `themis-core` direction. No Paradeigma, Ponos, JPA or Keycloak Java dependency is added.

## B. Per-blocker corrective record

### B1 — Grafana path (assignment §3.1) — NOT CLOSED

- **Original finding.** No representative application, hosted Echo assembly, Grafana source/dashboard, or TLS/operator forwarding existed.
- **Corrective action.** I added [`deployment/echo/grafana/`](../../../../../../../deployment/echo/grafana/README.md): an Infinity data source with OAuth pass-through, an allowed-host restriction and a Role request header, plus a dashboard. Grafana gets no database credentials and points only at Echo Retrieval. I added a runnable `LogCentralApplication`, `LogCentralAssembly` and `LogCentralConfiguration` host, plus [`echo-central.properties.example`](../../../../../../../deployment/echo/echo-central.properties.example). The host needs exactly one externally supplied `LogCentralThemisProvider`; there is no permissive fallback.
- **Executable tests.** `LogCentralConfigurationTest` (owner-only secrets, canonical UUIDv4, redaction).
- **Observed.** Configuration tests PASS (C4). Grafana was not installed, started or queried.
- **Limitation.** No Grafana, OAuth provider, TLS ingress, `LogCentralThemisProvider` implementation or representative application exists in the repository environment. Even when deployed, B2 makes Retrieval return `OPERATOR_SCOPE_UNRESOLVED`. **Grafana-mediated retrieval is UNRESOLVED.**

### B2 — Operator-specific retrieval scope (assignment §3.2) — FAIL-CLOSED; scope authority REFERRED

- **Original finding.** Retrieval asked Themis only for the generic operation and executed the caller's query unchanged.
- **Solution Architect disposition (adopted plan).** Refer the scope question and fail closed. Themis establishes identity and Role only. No widening through query parameters or forwarded headers. Operator origin/time scope stays UNRESOLVED. No change to Themis Topics or the adjudicator.
- **Corrective action.** `LogRetrievalHttpServer` now binds in `start()` instead of the constructor. It rejects request bodies, forwarded or proxy-identity headers and unknown query parameters. It requires the Passport's `selectedRoleId` to equal the requested Role, and rejects expired and not-yet-valid Passports before local authorisation. After a Themis PERMIT it returns `503 OPERATOR_SCOPE_UNRESOLVED`; no query is executed and no rows are released.
- **Executable tests.** `LogRetrievalHttpServerTest` (9): forwarded identity, unknown parameter, Role mismatch, expired Passport, client origin cannot widen scope, denied, unavailable authority, unresolved scope.
- **Observed.** PASS at Component (C4).
- **Limitation.** AUTH-0001/0002, VIEW-0001–0003 and STORE-0006 can't pass until Themis provides an authoritative operator scope. That needs Solution Architect adjudication (see E).

### B3 — Viewer startup isolation (assignment §3.5) — CORRECTED (Component)

- **Corrective action.** `LogCentralRuntime` now has separate essential (persistence, receiver) and viewer (Themis management client, Retrieval) lifecycles. If the viewer fails to start, the viewer resources close, `retrievalAvailable()=false`, and the fixed diagnostic `HARMONIA_ECHO_CENTRAL_VIEWER_UNAVAILABLE` is emitted; essential receipt and persistence keep running. An essential failure still aborts startup.
- **Tests.** `LogCentralRuntimeTest` (3), including a check that a synthetic marker never appears in the diagnostic.
- **Observed.** PASS (C4).
- **Limitation.** No live Grafana outage, restoration or authorised retrieval (HEALTH-0001 UNRESOLVED).

### B4 — ACK and producer identity binding (assignment §3.3) — CORRECTED (Component and loopback JGroups)

- **Solution Architect disposition (adopted plan).** Use per-node Ed25519 provenance, provisioned by deployment, through the existing Themis `Ed25519SignatureService` and `TrustAnchors`.
- **Corrective action.**
  - New `SignedLogEventMessage` and `SignedApplicationAcknowledgementMessage` envelopes and canonical `LogMessageProvenance` signing inputs. The wire version is 2 and the bound is 1 KiB.
  - The event signature covers domain, signer, event ID and SHA-256 content digest. The ACK signature covers domain, event ID, receiver = signer, `acceptedAt`, outcome and digest.
  - `JGroupsEventSender` and `JGroupsLogCentralReceiver` no longer call `setName` or read `NameCache`; identity is taken from the verified signer key.
  - Unsigned, altered, cross-domain, replayed and untrusted messages are ignored.
  - `EventDeliveryService` handles ACKs under the pending monitor.
- **Tests.**
  - `SatelliteLogMessageProvenanceTest` (3): replay across event, domain and acceptance time; untrusted key.
  - `CentralLogMessageProvenanceTest` (2): altered content; cross-domain; untrusted signer.
  - `JGroupsLogCentralReceiverTest`: two real protected loopback domains with Ed25519 keys and an outsider.
  - `LogWireCodecTest`: signed round-trip.
  - `EventDeliveryServiceTest`.
- **Observed.** PASS (C4).
- **Limitation.** Not a deployed multi-host secured topology (SECURITY-0001 UNRESOLVED). Key provisioning and rotation are deployment obligations.

### B5 — Independent PHI enforcement (assignment §3.4) — CORRECTED (Component)

- **Corrective action.**
  - A shared `LogEventTimeWindow` (366-day maximum age, 5-minute future skew) is applied independently by the source/Local-Logger validator (`StructuredLogEventValidator` → `ContextualLogEventValidator`), Satellite admission, Central admission (`LogCentralEventAdmission`) and the disclosure validator (`PermittedLogEventValidator`).
  - At Retrieval, the new `LogEventCandidateDisclosureValidator` checks raw JDBC columns before trusted restoration: canonical, distinct UUIDv4 identities; allow-listed enum names; the time window.
  - Contamination raises the fixed `LogEventDisclosureException` without echoing the value. It is distinct from a store error.
- **Tests.**
  - `LocalLoggerAppenderTest#sourceBoundaryRejectsImplausiblyFutureEventTime`.
  - `EventDeliveryServiceTest#satelliteAdmissionRejectsImplausiblyFutureEventTime`.
  - `LogCentralEventAdmissionTest#implausiblyTimedEventIsRejectedBeforeThemisOrStorage`.
  - `LogEventQueryServiceTest` (7): contaminated enum per column, missing enum, repeated ID, non-v4 ID, stale and future time.
  - `LogRetrievalHttpServerTest#disclosureValidatorRejectsImplausibleEventTime`.
- **Observed.** PASS (C4). Each boundary is probed by its own test; no boundary relies on another's result.
- **Limitation.** Retrieval disclosure can't be observed live while B2 is fail-closed. PRIVACY-0001–0004 and DIAG-0001 stay UNRESOLVED at their live levels.

### B6 — Orderly shutdown (assignment §3.6) — CORRECTED (Component)

- **Original reproduction (C0, FAIL).** A synchronous caller waiting for a permit at shutdown got `IllegalStateException` instead of `UNCONFIRMED`.
- **Corrective action.** `EventDeliveryService.close()` publishes the grace deadline before `closing` under the pending monitor. ACK completion runs under the same monitor, so a valid correlated ACK inside grace returns `ACCEPTED`. Synchronous callers blocked on a permit, or admitted after closing began, wait within grace and return explicit `UNCONFIRMED` with interruption restored. No ACK is ever synthesised. Asynchronous admission during shutdown still fails explicitly.
- **Tests.** `EventDeliveryServiceTest` (15 total). Shutdown-relevant: expiry, permit-blocked waiter, ACK during grace, interrupted permit waiter, interrupted outstanding call, interrupted ordinary wait continuing until ACK.
- **Observed.** PASS (C4).
- **Limitation.** No actual-host process shutdown, forced termination, late ACK across live JGroups, or `.09` post-acceptance commit through PostgreSQL. SHUTDOWN-0001 stays UNRESOLVED at Live Integration. `LogCentralApplication` registers a JVM shutdown hook, but it has not been exercised as a process.

### B7 — Persistence responsibility and permanent-loss reporting (assignment §3.7) — CORRECTED (Component; fixture-limited)

- **Corrective action.**
  - `LossEvidenceVerifier` now returns a `LossEvidenceAssessment` (`LossBasis`, reconciliation watermark, `verifiedAt`) instead of a Boolean.
  - `PermanentLossCoordinator` releases work only for `VERIFIED_NO_RECOVERABLE_COPY`, with a watermark that covers every observed attempt and a verification time that is neither before the evidence nor in the future. It refuses retry exhaustion, temporary impairment, missing-row-only, recoverable copy and indeterminate-unreconciled.
  - Release also requires that a PHI-safe `LossReport` (event, origin, evidence, basis, attempts, latest/observed outcomes; no payload) is retained in `BoundedLossReportRegister` and emitted through the primary listener or the essential console alternate.
  - `PersistenceEventStatus` now carries the origin and the latest outcome.
- **Writer correction.** An intermediate `ON CONFLICT`/read-back design was withdrawn after C6 showed `permission denied` for the INSERT-only writer. `LogEventJdbcBatch` keeps INSERT-only, duplicate-tolerant rows, matching the storage-sequence keyed schema.
- **Tests.**
  - `LogCentralPermanentLossTest` (3).
  - `LogCentralDuplicateReplayTest` (1).
  - `LogCentralPersistenceServiceTest` (6), including positive loss with an impaired primary and console fallback through `FixtureRecoveryWitness`.
  - `LogCentralEventAdmissionTest#acceptedCentralAdmissionWithQualifiedLossUsesSafeAlternateWhenPrimaryFails`.
  - `LogCentralPostgreSQLHaLiveIT` (C3).
- **Observed.** All PASS (C3/C4).
- **Limitation.** All loss evidence is fixture-limited (`FixtureRecoveryWitness`). STORE-0007.02 and .05 PASS at Component through Central admission. .01, .03 and .04 were exercised only at the persistence-service boundary and stay UNRESOLVED. No production `LossEvidenceVerifier` exists.

## C. Updated test reconciliation

[`echo-corrective-test-reconciliation-matrix.tsv`](../echo-corrective-test-reconciliation-matrix.tsv) covers all **139 rows (36 cases, 103 vectors)**. The baseline columns are unchanged; five corrective columns are appended. **Baseline 10 PASS / 129 UNRESOLVED → corrective 12 PASS / 127 UNRESOLVED.** The only status changes are STORE-0007.02 and .05 (Component, fixture-limited). No Component or fixture evidence is promoted to a live Integration or System PASS. Executions: [`echo-corrective-executions.tsv`](../echo-corrective-executions.tsv), runs C0–C6, including the FAIL, TIMEOUT and historical runs.

## D. Acceptance-criterion assessment

| AC | Status | Basis |
| --- | --- | --- |
| AC-1 | UNRESOLVED | APP-0001 requires a deployed representative application. PRIVACY-0004 is live-level. |
| AC-2 | UNRESOLVED | ACK seam PASS. SYNC-0001/0002 and SHUTDOWN-0001 still need isolated barriers and live JGroups. |
| AC-3 | UNRESOLVED | ASYNC-0001 (TRACE gated path) not added. ASYNC-0002 and RESILIENCE-0001 are live. |
| AC-4 | UNRESOLVED | CENTRAL-0001–0003 and SYNC-0002 need live JGroups and PostgreSQL. |
| AC-5 | UNRESOLVED | Shutdown is corrected at Component only. DIAG and PRIVACY live vectors outstanding. |
| AC-6 | UNRESOLVED | Signed provenance and boundary probes are Component and loopback only. AUTH-0001, SECURITY-0001/0002 are live. |
| AC-7 | UNRESOLVED | Full reactor PASS (C4). Independent conformance review of this candidate is pending. |
| AC-8 | UNRESOLVED | BOUNDARY-0001 and STORE-0006 are blocked by B2. SYSTEM-0001 has no environment. SYSTEM-0003 is deferred to `software-0.0.3`. |
| AC-9 | UNRESOLVED | STORE-0007 is partial. HEALTH-0001 is live. SYSTEM-0002 is deferred to `software-0.0.2`. |
| AC-10 | UNRESOLVED | STORE-0001 PASS and fixture HA PASS (C3). A deployed HA controller and the live STORE-0002–0004 rows are outstanding. |
| AC-11 | UNRESOLVED | VIEW-* and AUTH-0002 are blocked by B2 and by the missing Grafana deployment. |

## E. Outstanding obligations

1. **Architectural referral (B2).** An authoritative Themis source for operator origin/time scope. Until it exists, Retrieval cannot release rows. Needs Solution Architect adjudication; not resolved here.
2. **Unavailable integration dependencies.** Deployed Grafana (Infinity ≥ Grafana 11.6) with an OAuth provider and TLS ingress; a `LogCentralThemisProvider` implementation (local authoriser, Central-issued service Passport, production `LossEvidenceVerifier`); provisioned Ed25519 node keys and trust anchors; a deployed secured multi-host JGroups topology; a PostgreSQL HA controller; a representative application; an integrated Harmonia environment for SYSTEM-0001.
3. **Remaining implementation and verification gaps.**
   - SYNC-0001: per-vector isolated barriers with WARN variants.
   - ASYNC-0001: TRACE through the gated delivery service.
   - STORE-0007 .01/.03/.04 through correlated Central admission.
   - Process-level SHUTDOWN-0001 including `.09`.
   - `LogCentralPostgreSQLHaLiveIT` is not part of the default reactor run.
4. **Downstream System deferrals retained.** `LOGGING-SYSTEM-0002` → `software-0.0.2` (Kybernetes). `LOGGING-SYSTEM-0003` → `software-0.0.3` (Kleio).

## Implementation Guide conformance notes

- **Defensive behaviour.** Every new failure path fails closed with fixed, PHI-safe text: signature or trust failure, disclosure contamination, an unqualified loss basis, shutdown expiry, viewer startup failure, configuration secrets that aren't owner-only.
- **Educational documentation.** New classes carry responsibility and failure-behaviour documentation.
- **File size.** `LogCentralPersistenceService` is below 500 lines (JDBC batch extracted). `EventDeliveryService` is 454 lines.
- **Known limitations.** Recorded under B1–B7 and E.

## Process qualifications

Two corrective-assignment entry-condition breaches occurred before the mandatory readings were completed, followed by an inaccurate completion statement. They are recorded with both Solution Architect continuation dispositions in HCRL DR-5 and in the corrective Task, with the original wording preserved. Runs C0 and C1 predate the actual completion of the readings and are historical only. All conclusions in this Report rest on C2–C6, which were executed afterwards.
