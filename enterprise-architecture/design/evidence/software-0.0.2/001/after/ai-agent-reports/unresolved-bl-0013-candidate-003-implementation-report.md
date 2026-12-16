Report-Produced-At: UNRESOLVED

Event source: This Implementation Report is emitted in the current agent interaction. No attributable system timestamp for the completed report-emission event is available in the retained interaction state; the user-supplied local time has no timezone. No unrelated timestamp or filesystem metadata is substituted.

Filename qualification: UNRESOLVED. The filename prefix is intentionally unresolved; no sortable UTC event time is inferred.

<!-- Copyright (c) 2026 Mark Hunter. SPDX-License-Identifier: GPL-3.0-or-later -->

# BL-0013 Candidate 003 — Implementation Report

**Standing:** Implementation candidate returned for independent review; not accepted.  
**Target:** `software-0.0.2/001`; Architecture `1.1.42`; pending HCRL DR-1 through DR-8 unchanged.  
**Base:** `137d79165f98539beee44b5faa6906d692894158`.  
**Source patch:** `../../bl-0013-candidate-003-source-final-5.patch`, SHA-256 `e9cb4dbb52340aa246d505b62aca5be8f2a94696f0b3a7903a96b357e2863826`.  
**Source manifest:** `../../bl-0013-candidate-003-source-final-5-manifest.sha256`, SHA-256 `0c403312db51b35b0eee9b67ab060ca8b939a896d8d01be9224c7f231fb6f882`.  
**Test Report:** [unresolved-...-test-report](unresolved-bl-0013-candidate-003-test-report.md).

## Result and boundaries

Candidate 003 preserves the useful Candidate 002 control-plane foundation and implements bounded corrective changes in
the existing Kybernetes/Themis/Echo responsibilities. The implementation and verification are materially improved,
including actual normal work on multiple live hosts and re-observation after Central restart. It does **not** satisfy
all F1–F11 findings, all AC-1–AC-15, the complete Test Plan, the mandatory predecessor System cases, or the full System
fault campaign. The pending HCRL remains pending; no software acceptance, closure, release, merge, stage or commit is
claimed. The Solution Architect retains acceptance authority and Codex retains independent assurance.

Candidate 002 remains historical and unaccepted. Its reviewed source/evidence patch remains preserved at
`../../20261215T223413.771227985Z-bl-0013-candidate-002-reviewed-source.patch`; its recorded review fingerprint
`d91906fb…` was reproduced before corrective implementation. Earlier Candidate 003 patch/manifest snapshots remain
unchanged and are not represented as the final source.

## Implemented changes

- **Host authority and decision boundaries.** `HostAuthorityPollFence` separates local HTTP poll order from
  authoritative tuple order and records timestamped negative decisions. `HostAuthorityState` owns grant, authority,
  incarnation, withdrawal and transport state. `HostProcessingDecisionEvaluator` applies scope, hold/halt, readiness
  and Themis checks. The synchronized `HostProcessingGate` facade is 398 lines and stays under the Implementation
  Guide's 500-line guidance.
- **F1 audit observation.** `AuditCaptureOutcomeObserver` samples decision epoch and start time before invoking its
  capture port, compares the completed epoch, rejects unavailable/changed epochs, and never promotes a failed capture.
  Tests reject a cross-epoch outcome. Live DIT uses timestamped occurrence receipts from the existing test-only
  Themis capture fixture through the existing authenticated service-observation route; this is not production Kleio.
- **F2 halt freshness.** `DatabaseIndependentHaltCoordinator` emits a new issue time for continued confirmation without
  changing the halt epoch. The Agent retains pending clear until the accepted halt state is installed. Freshness and
  stale replay behavior have focused regression coverage.
- **F7 PostgreSQL evidence.** `PostgresMemberProbe` qualifies only SQLState class `08` acquisition failures as
  established member communication loss. Credential, configuration and unknown causes are non-authoritative.
  `DatabaseMemberEvidence.qualifiedUnavailable` requires qualification, and `PostgresTimelineFence` removes expired
  evidence at writer-use time. Live failover tests verify current writer behavior; process-restart durability of the
  timeline high-water mark and actual pair-loss halt remain open.
- **F8 service evidence.** `EssentialServiceEvidenceRegistry` retains equal-time conflicts until strictly newer
  evidence and rejects replay of either conflicting sample. Echo `PENDING` is admission only, not delivered function.
  The metric `kybernetes_service_evidence_current` now evaluates freshness at scrape time. The DIT exercises actual
  synchronous delivery, asynchronous admission, committed persistence, confirmed async delivery, Passport
  revoke/reissue and normal work; it does not exercise the complete service-impairment matrix.
- **F4 Python and HTTP boundaries.** Python validates the fixed 16-field response, endpoint/source binding, monotonic
  `(controlEpoch,stateEpoch)`, negative fence, scope, required capabilities, evidence/lease intervals, bounded local
  grant lifetime and re-registration. `admit_operation` increments a counter only after an admitted local PEP check.
  Java expiry and rejected-grant outcomes withdraw at the response's authoritative `readAt`; only a later same-tuple
  issue time can clear that negative fence. No seventeenth field was added.
- **F5 startup and live verification.** The DIT activates a two-phase target: it verifies `STARTING`/`INGRESS_ONLY`
  with normal work denied, then reaches `OPERATIONAL`, obtains fresh grants and performs distinct work effects on two
  hosts. Both Central OAM projections are compared for target, status and non-regressing epochs. After one Central
  restarts, its empty process-local service evidence is not treated as healthy; real fresh service probes and audit
  receipts reconstruct its evidence before normal work resumes. This verifies the exercised path only, not every
  startup/expiry/race interleaving.
- **F10 lifecycle and HTTP consumption.** A dedicated `BoundedHttpResponseBodyReader` enforces a response-body
  deadline, byte ceiling, cancellation and stream closure. Central and Agent failure paths emit fixed safe
  `System.Logger` event codes. The Agent reports `DEGRADED` when its notice channel fails while HTTPS authority polling
  remains active. Full Echo Logging and independent Local-Logger integration is not implemented.
- **Maintainability and documentation.** `JdbcCurrentStateStore` (432 lines) delegates registration/history mapping
  to `JdbcCurrentStateQueries`; `JdbcTargetRevisionStore` (380 lines) delegates transactional SQL mapping to
  `JdbcTargetRevisionQueries`. `HostProcessingGate` (398 lines) delegates to the authority/poll and evaluator
  collaborators. README/Deployment documentation corrects prior HTTP, Python, recovery, status, audit, ingress,
  deployment and verification statements. Significant changed code has responsibility/failure documentation.

## F1–F11 disposition matrix

| Finding | Implementation disposition | Verification/remaining obligation |
|---|---|---|
| F1 | **PARTIAL** — decision-epoch bracketing and suppression are implemented; test fixture receipts use existing HTTPS service evidence. | No exact original failure/operation scope or shared failure-domain relation; production Kleio remains deferred; no production cause-specific recovery proof. |
| F2 | **PARTIAL** — sustained issue-time refresh and accepted-halt-before-clear state are implemented. | No distributed HALT/catch-up/restart reconstruction, missed recipient or sustained essential System campaign. |
| F3 | **UNSATISFIED** — Themis normal/essential test inputs and deployment-identity readiness are separated. | No production Central operation-to-Kybernetes host permission binding or DB-unavailable essential recovery proof. |
| F4 | **PARTIAL** — Java read-time negative fences and host reasons; Python tuple/lease/re-registration/PEP. | No complete isolated multi-runtime restriction, incarnation, expiry and rejoin campaign. |
| F5 | **PARTIAL** — startup ingress and coherent live peer status are tested; a restarted Central fails closed until fresh functional evidence arrives. | Concurrent activation/rollback, delayed notices and mandatory capability expiry remain. |
| F6 | **UNSATISFIED** — bounded single-Central failover and fresh registration code paths exist. | Complete control-plane outage and stale-presence/incarnation fault campaign not executed. |
| F7 | **PARTIAL** — SQLState cause qualification, writer-use freshness and failed-evidence denial. | No live pair-loss halt, durable former-primary fence after restart, or pair-loss distributed campaign. |
| F8 | **PARTIAL** — conflict replay is fail-closed; async admission differs from delivery; healthy live paths are functionally observed. | No full SERVICE-0001 impairment, degraded capacity, logical loss or recovery campaign; no production Kleio. |
| F9 | **UNSATISFIED** — live HTTP/JGroups notices and Agent processing are exercised. | Standalone Themis-to-Kybernetes signal handoff and accepted native Java/HTTP mesh parity remain. |
| F10 | **PARTIAL** — bounded/cancelled HTTP reads, safe fixed-code logs, lifecycle reporting, fresh metrics. | No full Echo Logging/Local-Logger, governed retrieval/PHI or persistence separation campaign. |
| F11 | **PARTIAL** — final patch/manifest and raw-log hash ledger identify the current candidate. | Full mandatory System evidence and independent exact-candidate assurance remain; prior candidate limitations are preserved. |

## Acceptance criteria and Test Plan traceability

No AC is claimed complete. The detailed implementation/verification mapping for each criterion and the case-by-case
results for all 25 Scenario Cases and 25 preassigned vectors are in the [Test Report](unresolved-bl-0013-candidate-003-test-report.md)
(§§ “AC-1 through AC-15 traceability”, “Test Plan case-by-case results” and “Preassigned vectors”).

| Acceptance criterion | Status |
|---|---|
| AC-1 | PARTIAL |
| AC-2 | PARTIAL |
| AC-3 | PARTIAL |
| AC-4 | PARTIAL |
| AC-5 | PARTIAL |
| AC-6 | PARTIAL |
| AC-7 | PARTIAL |
| AC-8 | PARTIAL |
| AC-9 | PARTIAL |
| AC-10 | PARTIAL |
| AC-11 | NOT EXECUTED as a deployed System case |
| AC-12 | PARTIAL |
| AC-13 | PARTIAL |
| AC-14 | PARTIAL |
| AC-15 | PARTIAL |

## DR-1 through DR-8 obligations

| Disposition | Recorded status after this implementation |
|---|---|
| DR-1 | Candidate standing remains Request Changes. No acceptance/closure is asserted. |
| DR-2 / AC-7 | Happy-path functional Echo/Kybernetes service evidence is exercised; impairment, survivor capacity, logical loss and recovery cases remain. |
| DR-3 | PostgreSQL HA-pair loss remains the accepted HALT trigger; distributed `SYSTEM_HALT` execution is not complete. |
| DR-4 | Full mandatory Test Plan and predecessor System gates remain open; the root unit suite passed but the full `verify` timed out. |
| DR-5 | No new privilege, role or architecture authority is introduced; test-only Themis fixture behavior is not production binding. |
| DR-6 | Task/Report original event timestamps and filename prefixes remain explicitly unresolved. No timestamp is guessed. |
| DR-7 | Live Central/Agent host-local Satellite paths are used; full recovery/authorization scopes remain unverified. |
| DR-8.1 | Accepted Themis vocabulary registration is preserved unchanged. |
| DR-8.2 | Startup/essential behavior is bounded and focused paths tested; per-operation production Central binding and full halt/DB-loss System proof remain. |
| DR-8.3 | Audit epoch-bound outcome reporting exists; exact cause/operation correspondence and production recovery proof remain. |

## Defensive engineering, documentation and limitations

Modified rejection and timeout paths fail closed and use safe reason codes; the Python participant retains restriction
state across re-registration and counts work only under a current grant. The Testcontainers DIT captures actual work
IDs/effects, but its test-only Themis capture provider does not implement Kleio and must not be presented as production
AuditEvent assurance. The full root `mvn -B test` passed; `mvn -B verify` did not complete within 600 seconds while
Docker-backed Keycloak discovery was waiting, and a prior full `verify` failed at the withheld-readiness check before
the targeted correction. The two predecessor System obligations and the full F1–F11 fault campaign remain explicitly
unsatisfied/not executed. The current staged DesignNote diff hash differs from a prior independent review capture;
no staging action occurred in this task and those staged/unstaged files were not edited. This provenance mismatch is
preserved under AX-17 rather than reconciled by inference.

This Report records factual implementation/verification evidence only. It does not declare architecture closure,
software acceptance, release allocation or repository transition authority.