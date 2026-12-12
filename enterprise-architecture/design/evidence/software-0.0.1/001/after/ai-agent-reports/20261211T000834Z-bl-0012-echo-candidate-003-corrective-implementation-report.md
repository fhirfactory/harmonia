Report-Produced-At: 2026-12-11T00:08:34.473865Z

Event source: architecture_review_evidence.emit_record system UTC clock immediately after completed initial Report emission; field/filename synchronization is provenance maintenance.

# Corrective Implementation Report — BL-0012 Echo Candidate 003

**Status: corrective implementation and component verification submitted for independent Solution Architect review. Candidate 003 is not accepted. Software HCRL `software-0.0.1/001` remains pending.**

## 1. Authority, task and candidate identity

The bounded assignment authorises corrections to the four defects established by the Candidate 002 independent review. The governing sources remain accepted Architecture `1.1.41`, Logging Architecture Draft `000.009`, BL-0012 revision `000.006`, Logging Test Plan revision `000.006`, and pending Software HCRL `software-0.0.1/001`. No Architecture or scope changes were made.

| Item | Result |
| --- | --- |
| Formal Task | [Candidate 003 implementation Task](../../before/ai-agent-tasks/UNRESOLVED-bl-0012-echo-candidate-003-implementation-task.md) |
| Task-Issued-At | `UNRESOLVED`; the interaction supplied no attributable event timestamp with an unambiguous UTC offset. Neither the supplied local time nor unrelated filesystem/build times were substituted. |
| Candidate form | Unstaged worktree on `feature/BL-0012-Logging-Initial-Implementation`, base `074dc04a120a5bff83d166931df834b02f3f028b`; the patch reverse-checks against this exact base. |
| Patch | [Candidate 003 patch](../bl-0012-candidate-003.patch), 104 file diffs; 7,494 insertions and 461 deletions. |
| SHA-256 | `6516cd521af4860a4e09b468e6b09c6451569128a654f524b18dbc7be003d635` ([checksum file](../bl-0012-candidate-003.patch.sha256)). |
| Preserved | Candidate 002, its independent review, prior governance records and process dispositions remain unchanged. |

No software acceptance, HCRL completion/registration, Git staging, commit, merge, tag or push is claimed or performed. Candidate 003 is submitted for independent review only.

## 2. Corrective implementation and regression evidence

The preserved [pre-correction regression observations](../bl-0012-candidate-003-regressions-before-plan-observation.log) record the failing state before correction: the timestamp probe had three failures in five tests; viewer-startup isolation failed 3/3; contextual identifier privacy failed 20/27; and the production loss-reporting probe failed 3/6. The Candidate 002 independent review remains the source of the original defect observations.

### C3.1 — PostgreSQL timestamp boundaries

`LogEventTimePrecision` makes the PostgreSQL microsecond representation explicit. Source-generated times are truncated before an event is constructed; Central rejects a non-microsecond-aligned event instead of acknowledging a value the database would silently alter. Writer binds use UTC `OffsetDateTime`. Retrieval maps both half-open API bounds to the least representable microsecond not earlier than the bound and reads PostgreSQL timestamps as `OffsetDateTime`. Row checks and disclosure validation remain unchanged; the correction does not weaken scope or validation.

The exact lower/upper probes (400 ns lower and 600 ns upper), aligned inclusion/exclusion controls, and a contaminated-row disclosure probe passed **6/6** in `LogEventQueryServicePostgreSQLBoundaryTest` against PostgreSQL 16.5 via Testcontainers. This is query-service component evidence, not a live Echo/Themis/Grafana run.

### C3.2 — Viewer startup isolation

Essential configuration no longer requires `retrieval.*` or viewer `themis.*` settings. `LogCentralConfiguration` exposes an optional viewer configuration and the fixed `VIEWER_CONFIGURATION_UNAVAILABLE` reason. Viewer secret contents are not read while loading essential settings. `LogCentralAssembly` constructs viewer-only management, reader and HTTP services lazily through `ViewerFactory`; `LogCentralRuntime` starts persistence and receipt first, isolates viewer startup failure, exposes `retrievalAvailable`, and can recover the viewer. The host retries unavailable-viewer recovery every 30 seconds. The viewer stays fail-closed while unavailable.

`LogCentralViewerStartupIsolationTest` passed **5/5** and `LogCentralRuntimeTest` passed **4/4**. The startup regression starts the actual `LogCentralPersistenceService`, admits an event and observes the scripted JDBC commit while the reader credential is absent, then restores that credential and observes viewer-lifecycle recovery. The JDBC and receiver collaborators are controlled component fixtures; this does not establish a deployed receiver, live authorised Retrieval request or Grafana outage/recovery.

### C3.3 — Contextual zero-PHI identifier enforcement

`OpaqueIdentifierPolicy` rejects non-v4/IETF-variant UUIDs, decimal-only UUID encodings, runs of eight or more identical nibbles, and identifiers with fewer than six distinct nibbles. `LogEventFactory` generates locally sourced identifiers with bounded regeneration and microsecond timestamps. The policy is independently applied in contextual event validation, Satellite validation before authorization/buffering/transport, Central admission and persistence admission, typed Retrieval disclosure, raw persisted-row disclosure, and loss evidence/report construction. Rejection and diagnostics use fixed safe messages; the regression does not add a privileged bypass.

The policy is a structural rejection rule, **not proof that an arbitrary UUID is random or contextually safe**. Local source generation remains the primary control. Synthetic decimal, repeated and low-diversity clinical-marker encodings are used in tests; no real patient data is used.

`OpaqueIdentifierPolicyTest` passed **2/2**; `ContextualOpaqueIdentifierPrivacyTest` **28/28**; `EventDeliveryServiceTest` **14/14**; `LogCentralEventAdmissionTest` **6/6**; `LocalLoggerAppenderTest` **7/7**; and the PostgreSQL boundary/disclosure probe **6/6**. Tests cover safe source generation, Local-Logger suppression, Satellite no-authorization/no-buffer/no-forward rejection, Central no-admission/no-persistence-queue rejection, fixed Retrieval disclosure failure for a contaminated persisted row, and PHI-safe loss diagnostics. These are component-boundary results, not a live cross-process privacy or browser-viewing PASS.

### C3.4 — Evidence-qualified production loss reporting

After a confirmed commit, the writer releases responsibility without consulting the loss witness. After any noncommitted attempt, it records the actual outcome and asks the configured `LossEvidenceVerifier` to reconcile fresh evidence against the current attempt state. Only `VERIFIED_NO_RECOVERABLE_COPY` with a sufficient reconciliation watermark and valid evidence/verification times may proceed to a PHI-safe report. A recoverable rollback, indeterminate commit, temporary impairment, retry exhaustion or missing-row observation alone cannot establish loss; absent or failed reconciliation leaves the event owned and retryable.

The report register retains an unemitted report until one channel succeeds, marks it emitted only after channel success, withdraws it when both channels fail, evicts only the oldest emitted report when full, counts evictions, and refuses admission when all retained reports are still unemitted. The primary observer and essential console remain independent channels.

`LogCentralProductionLossReportingTest` passed **7/7** through the production persistence-writer path; `BoundedLossReportRegisterTest` **1/1**; and `LogCentralPermanentLossTest` **3/3**. The tests distinguish commit, recoverable rollback, indeterminate outcome, temporary outage/retry exhaustion, missing-row-only evidence, positive evidence-supported loss and reporting-channel failure. The positive loss witness is controlled fixture evidence. It does **not** prove that an actual PostgreSQL HA pair was permanently unrecoverable; deployment must supply the production `LossEvidenceVerifier`.

## 3. Verification actually executed

Environment: Linux; OpenJDK `21.0.13.1` (Ubuntu); Apache Maven `3.9.12`. The PostgreSQL boundary regressions used Testcontainers PostgreSQL `16.5`.

The complete requested command, `mvn -B verify`, completed **PASS** in 7:06. The reactor completed 56 modules; class-level Surefire/Failsafe summaries counted once yielded **92 class summaries and 767 actual test executions**, with zero skipped, failed or errored executions. Maven reactor/aggregate summaries were not added to the test count. The full output is retained at [JDK 21 Maven verification log](../bl-0012-candidate-003-mvn-verify-jdk21-final.log).

The consolidated focused command below completed **PASS**: 17 class-level suites, **118 actual executions**, zero skips/failures/errors; 11 reactor entries built. This selection includes all four defect regressions and the directly affected Local-Logger, Satellite, Central, Retrieval and persistence tests. Its output is retained at [consolidated focused regression log](../bl-0012-candidate-003-focused-regressions-jdk21-consolidated.log).

```bash
mvn -B -pl echo/echo-api,echo/echo-satellite,echo/echo-central -am \
  -Dtest=LogEventFactoryTest,OpaqueIdentifierPolicyTest,LocalLoggerAppenderTest,EventDeliveryServiceTest,LogCentralConfigurationTest,LogCentralViewerStartupIsolationTest,LogCentralEventAdmissionTest,LogEventQueryServicePostgreSQLBoundaryTest,LogEventQueryServiceTest,LogCentralRuntimeTest,LogCentralDuplicateReplayTest,LogCentralProductionLossReportingTest,LogCentralPermanentLossTest,BoundedLossReportRegisterTest,LogCentralPersistenceServiceTest,LogRetrievalHttpServerTest,ContextualOpaqueIdentifierPrivacyTest \
  -Dsurefire.failIfNoSpecifiedTests=false test
```

The earlier focused logs are preserved separately; this consolidated rerun is the final selected-regression result and is not added to the complete-suite execution count.

## 4. Updated reconciliation and acceptance assessment

The [revision 000.006 reconciliation](../bl-0012-candidate-003-reconciliation-000006.tsv) still covers **37 cases and 119 vectors**. Its current required-boundary totals are **23 PASS, 133 UNRESOLVED, zero FAIL**. Component evidence was not promoted to live Integration or System PASS. The Candidate 003 evidence updates the relevant timestamp, viewer, contextual privacy, production loss-reporting and verification entries while preserving the original Candidate 002 history and residual qualifications.

**AC-1 through AC-11 all remain UNRESOLVED; no acceptance criterion is claimed met.**

| AC | Status | Candidate 003 basis and remaining boundary |
| --- | --- | --- |
| AC-1 | UNRESOLVED | Source and Local-Logger component checks pass; no representative deployed application and multi-host delivery path was exercised. |
| AC-2 | UNRESOLVED | Existing ACK/shutdown component results remain; the full required per-severity barriers and live receiver/process outcomes remain outstanding. |
| AC-3 | UNRESOLVED | Bounded component tests pass; sustained integrated load and full async-path obligations remain. |
| AC-4 | UNRESOLVED | Central admission and persistence component results pass; correlated live receipt, ACK and commit/recovery obligations remain. |
| AC-5 | UNRESOLVED | Contextual and essential-report component negatives pass; the full live diagnostic operating-phase matrix remains. |
| AC-6 | UNRESOLVED | Component Themis gates and protected loopback results do not establish real Echo–Themis integration or secured multi-host JGroups operation. |
| AC-7 | UNRESOLVED | Full `mvn -B verify` and focused regressions pass; independent Candidate 003 review and remaining Test Plan gates are pending. |
| AC-8 | UNRESOLVED | No deployed governed Harmonia ingress/egress/System path was available; existing authority boundaries remain unchanged. |
| AC-9 | UNRESOLVED | Viewer isolation and fixture recovery pass; production health/fault attribution and deployed recovery remain. |
| AC-10 | UNRESOLVED | Production-writer loss tests use controlled JDBC/witness fixtures; actual HA-controller recovery and permanent-loss proof remain outstanding. |
| AC-11 | UNRESOLVED | Retrieval stays fail-closed for unresolved scope; Grafana, OAuth identity propagation, TLS ingress and authorised browser viewing were unavailable. |

## 5. Outstanding obligations and limitations

1. **Grafana acceptance blocker:** no deployed Grafana path, OAuth identity propagation, TLS ingress or browser-based retrieval was available. No live Grafana PASS is claimed.
2. **Real Echo–Themis integration:** a deployed `LogCentralThemisProvider` and production `LossEvidenceVerifier` remain unavailable. Existing Themis live tests do not substitute for the actual Echo integration.
3. **Secured JGroups:** protected loopback/component checks do not prove secured multi-host operation.
4. **PostgreSQL HA:** the repository retains earlier controlled Testcontainers HA evidence, but this Candidate 003 `mvn -B verify` did not execute an Echo HA live test and does not prove deployment-controller recovery or permanent irrecoverability. A real PostgreSQL HA recovery run remains required.
5. **Historical policy representation:** no attributable retained `software-0.0.0` scope-less policy bytes and digest were available. The related test uses constructed fixture bytes only; no predecessor artifact or digest was fabricated.
6. **Integrated Harmonia System Test:** no candidate-linked deployed workflow/environment was available. The applicable system-level path remains UNRESOLVED.
7. All remaining case/vector obligations, including the live query-boundary rerun through Echo/Themis/Grafana, remain in the reconciliation. No limitation is treated as an implementation PASS.

## 6. Implementation quality and process

Changes follow the existing Java/CDI/JDBC boundaries and fixed safe-diagnostic patterns. New timestamp and privacy policy utilities document precision and the limits of structural UUID checks; viewer settings, secrets and lifecycle are isolated from essential receipt/persistence; permanent loss requires explicit independent evidence and successful reporting. Focused positive/negative tests exercise each corrected component path.

The Candidate 003 Task timestamp remains explicitly unresolved in its filename and content for Solution Architect treatment before HCRL closure. The independent Solution Architect review, software acceptance and HCRL completion remain pending. No new architectural decision or release allocation is asserted.

## Evidence references

- [Candidate 002 independent review](20261210T215949Z-bl-0012-independent-corrective-candidate-002-review-report.md)
- [Preserved pre-correction observations](../bl-0012-candidate-003-regressions-before-plan-observation.log)
- [Candidate 003 reconciliation](../bl-0012-candidate-003-reconciliation-000006.tsv)
- [Candidate 003 patch](../bl-0012-candidate-003.patch)
- [Candidate 003 SHA-256](../bl-0012-candidate-003.patch.sha256)
- [Full Maven verification](../bl-0012-candidate-003-mvn-verify-jdk21-final.log)
- [Consolidated focused regressions](../bl-0012-candidate-003-focused-regressions-jdk21-consolidated.log)