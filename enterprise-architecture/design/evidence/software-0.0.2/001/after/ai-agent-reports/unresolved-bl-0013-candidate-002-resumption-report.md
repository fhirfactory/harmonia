Report-Produced-At: UNRESOLVED

Known time context: 2026-12-15 08:31 local was supplied with the assignment; timezone/offset and seconds were unavailable. This is not treated as the attributable system report-emission timestamp.

Event source: The attributable system timestamp for completed Report emission was unavailable. Preserve the unresolved event and filename prefix for Solution Architect treatment before closure; do not infer a replacement time.

<!-- Copyright (c) 2026 Mark Hunter. SPDX-License-Identifier: GPL-3.0-or-later -->

# Implementation Report — BL-0013 Candidate 002 resumption

**Task** · [Resumption Task](../../before/ai-agent-tasks/unresolved-bl-0013-candidate-002-resumption-task.md)  
**Target** · `software-0.0.2/001`, Candidate 002  
**Baseline** · `137d79165f98539beee44b5faa6906d692894158`  
**Branch** · `feature/BL-0013-kybernetes-control-plane-initial-implementation`  
**Architecture** · Accepted `1.1.42`; unchanged  
**Backlog / Test Plan** · BL-0013 `000.004` / `kybernetes-test-plan.v000.003`; unchanged  
**Review authority** · [Pending software HCRL 001](../../../../../review/software-0.0.2/hcrl-software-0.0.2-001.pending.md); DR-1–DR-8 remain unchanged and Candidate 002 remains unaccepted.

## Outcome

This activity implements and verifies a bounded set of Candidate 002 corrections while preserving the accepted ownership boundaries and the Solution Architect's follow-up disposition on evidence correspondence. It does **not** complete the full BL-0013 assignment: the runnable/distributed deployment, actual HTTPS/Python CP-Mesh participant, two-Central/two-Agent Kybernetes System path, and required predecessor System demonstrations remain outstanding. Software acceptance remains the Solution Architect's decision; no HCRL, Backlog, Test Plan, Architecture or release identity was changed.

The solution-wide Java 21 regression, focused regressions and selected live suites pass as recorded below. Those results do not convert the remaining unexecuted integration/System cases into PASS.

## Changes and rationale

- **CP-Mesh producer/consumer:** `KybernetesHttpSupport.agentStateDocument(...)` now constructs the Agent response in one place, and the route uses it. `KybernetesHttpStateClient.applyState(...)` validates the producer's closed 16-field response, enums, booleans, requirement rows and essential-service rows, including exact nested fields and types. The Central producer → `CanonicalJsonCodec` → production Agent decoder test covers grant, no-grant, ESSENTIAL grant, recovery proof, malformed status and malformed service rows. The supplied plan calls the contract “17-key” while its named fields and the established producer total 16; no unnamed seventeenth field was invented. The test asserts the actual 16-field contract, so the wording/count discrepancy remains a visible qualification.
- **Agent recovery and designation:** A host-rejected or expired grant no longer discards independently verified recovery proof. `pollNow` clears only the matching pending halt/integrity state, then performs a new poll; the first grant is not reused. Authoritative tuple changes, no-target and grant withdrawal clear stale essential designation. During `HOLD_GLOBAL` and `SYSTEM_HALT`, the host accepts only ESSENTIAL-scoped grants and refuses NORMAL/INGRESS processing. Both directive and legacy control-signal halt paths require a recent, strictly newer source issue time; delayed equal-time duplicates cannot refresh continuation.
- **Audit-related operational recovery:** Kybernetes now assesses `audit-capture` as a required service. The payload-free `AuditCaptureOutcomeObserver` wraps the actual mandatory-capture result and emits the fixed `mandatory-audit-capture` path and the host's current control decision epoch through the existing service-observation shape. The Central route validates the path and rechecks the supplied epoch against its authoritative snapshot. `ThemisCauseResolutionVerifier` requires a current authoritative AVAILABLE/DEGRADED service assessment plus functional path evidence for the exact snapshot epoch, observed strictly after the attributed cause. Missing, stale, unauthoritative, wrong-path/epoch, contradictory, false, pre-cause and simultaneous-cause cases are covered. This establishes capture-function availability only; it does not claim that a particular earlier AuditEvent was durably captured, reverse a mutation or authorize a retry. Production Kleio remains deferred to `software-0.0.3`.
- **AC-7 evidence:** Same-observer contradictory equal-time evidence invalidates the prior sample; assessment validity is clamped by configured evidence age; confirmed required-service DOWN takes precedence over NO_TARGET. Permission leases are capped by the earliest current required-service expiry. Central self-heartbeat and authenticated peer notice/probe-batch evidence use the existing registry boundary.
- **Independent `SYSTEM_HALT` recovery:** `JdbcControlStateStore.recordIndependentHaltRecovery(...)` provides an idempotent serializable epoch CAS and rejects unverified recovery, durable restrictions and active durable causes. `CompositeRecoveryVerifier` no longer blocks on the transient independent halt, removing the circular prerequisite. The coordinator restores the HALT frame after failed clear publication and republishes a pending clear for peer catch-up. `DatabaseIndependentHaltRecovery` composes verify → advance/reuse → authoritative refresh → recovery evidence → clear in Central probe/refresh cycles. Independent halt state remains process-local and is not reconstructed across restart.
- **Themis DR-8.2:** `ProcessingPermissionSource` exposes separate normal and essential decisions with backward-compatible default behavior. `CentralOperationalGate`, `BootstrapAuthority`, `CentralManagementEndpoint`, `CentralAssembly` wrappers and JGroups Satellite lifecycle/publication use ESSENTIAL only for scoped diagnostics, reads, readiness, renewal/revocation, registration/polling and recovery; normal repository/Passport issuance/role mutation remains normally gated. Themis policy adjudication still applies. `EssentialProcessingPermission` exposes separate host-gate suppliers.
- **Documentation and test artifacts:** `kybernetes/README.md` and changed implementation classes/interfaces describe current contracts, validation, lifecycle, evidence, concurrency and failure behavior, distinguishing implemented/verified from outstanding. The corrected candidate patch is [unresolved-bl-0013-candidate-002-resumption-corrected.patch](../unresolved-bl-0013-candidate-002-resumption-corrected.patch), SHA-256 `cff0226aae1e1d723ef319c1fb9be2e3adf5b2a508ecfa4b67b016225774be5b`. The earlier resumption patch remains preserved unchanged. Both exclude the pre-existing design-note change and original candidate patch.

## Independent review finding traceability

| Finding | Corrective implementation | Verification and qualification |
| --- | --- | --- |
| I1 — HTTP CP-Mesh state mismatch | Shared 16-field builder and strict Agent consumer, including operational status and essential-service rows. | `KybernetesHttpStateContractTest` round-trips producer bytes through `CanonicalJsonCodec` to the production decoder; malformed variants fail closed. HTTP sockets and the plan's unnamed seventeenth field remain unresolved. |
| I2 — audit-cause recovery rejection | Six audit causes use current service status plus actual path/epoch evidence from the existing capture boundary. | Unit evidence tests cover all six reason codes and absent, false, stale, pre-cause, conflicting, unauthoritative, wrong-epoch and simultaneous causes; the live audit test uses live Themis/PostgreSQL but an in-process observation reporter. |
| I3 — AC-7 evidence defects | Registry invalidates equal-time contradictions; assessor bounds evidence age and prioritises confirmed DOWN; heartbeat evidence is produced at refresh and authenticated peer receipt. | `EssentialServiceEvidenceRegistryTest` and `EssentialServiceAssessorTest` pass; live multi-member Echo/Kybernetes capacity and independent-observer proof remain outstanding. |
| I4 — stale essential designation | Authoritative tuple change, no-target and withdrawal clear designation; transport loss and halt preserve only bounded continuation; restricted hosts install ESSENTIAL-only grants. | `HostProcessingGateTest` covers supersession, negative decisions, restriction scope and issue-time freshness; Agent clearance/re-poll is covered by `KybernetesAgentTest`. Live host enforcement remains outstanding. |
| I5 — SYSTEM_HALT and DR-8.2 | Independent halt fencing, durable CAS/reuse, recovery-cycle integration, failed-clear restoration/catch-up, strictly newer issue time, and separate Themis normal/essential controls. | Focused coordinator/engine tests, live JDBC compare-and-set and restriction tests, and live Themis management tests pass. Deployed two-Central/two-Agent recovery and actual Kybernetes host-to-Themis permission binding remain outstanding. |

## Accepted Test Plan case correspondence

| Case / vector | Evidence in this iteration | Outcome / limitation |
| --- | --- | --- |
| `KYBERNETES-BOOT-0001` | Agent lifecycle unit tests and selected live Themis registration. | Partial; no runnable Kybernetes launcher or two-Central/two-Agent deployment. |
| `KYBERNETES-REGISTRY-0001` | Agent registration/lease unit coverage and transient evidence registry tests. | Component coverage; no System ghost-instance/restart proof. |
| `KYBERNETES-REGISTRY-0002` | TargetRevisionStore live cases and registration lifecycle tests. | Partial; no concurrent multi-Central registry/restart case. |
| `KYBERNETES-STATUS-0001` | Synkrisis, assessor, permission and host-gate tests. | Component PASS; no distributed heartbeat/status fault run. |
| `KYBERNETES-STATUS-0002` | Existing Agent Central-loss tests and host gate expiry. | Partial; real JGroups partition/rejoin and stale observation injection not run. |
| `KYBERNETES-AUTH-0001` | Themis policy/Passport live tests and essential-vs-normal endpoint test. | Partial; no live Kybernetes operation enforcement through deployed CP-Mesh. |
| `KYBERNETES-AUTH-0002` | Themis management live endpoint and existing Kybernetes Themis authorization tests. | Partial; actual Kybernetes HTTP OAM/CP-Mesh and Echo-owned Logging access not exercised together. |
| `KYBERNETES-STATE-0001` | JDBC control-state tests and PostgreSQL HA live tests. | Partial; competing Kybernetes commands across two Centrals not exercised. |
| `KYBERNETES-STATE-0002`, `.01`, `.02` | Existing transaction uncertainty tests at controlled store boundaries. | Partial; both real Kybernetes commit/no-response branches across failover not demonstrated. |
| `KYBERNETES-CONTROL-0001` | Host gate stale/duplicate/withdrawal and issue-time tests. | Component PASS; no actual connected/isolated mesh delivery evidence. |
| `KYBERNETES-SERVICE-0001`, `.01`–`.07` | Registry/assessor and path/epoch evidence tests. | Component PASS; no live Echo path impairment, two-vantage capacity or viewer-loss matrix. |
| `KYBERNETES-HALT-0001` | Live Themis audit-cause hold plus control-state unit coverage. | Partial; authoritative repository corruption/instance-fault distinction not fully exercised. |
| `KYBERNETES-HALT-0002`, `.01`–`.03` | Coordinator pair-loss unit cases, engine orchestration tests, live JDBC epoch CAS and fencing-related HA tests. | Partial; deployed two-Central/two-Agent pair-loss, reachable/isolated recipients and remote enforcement not run. |
| `KYBERNETES-RECOVERY-0001` | Cause-specific audit and repository unit coverage, live audit outcome test, epoch/clear retry tests. | Partial; full live HA restoration, missed-clear host rejoin and fresh permission across processes not run. |
| `KYBERNETES-BOOT-0002` | Bootstrap essential permission unit tests. | Partial; no live Mneme/Mnemosyne isolation, blocked Echo synchronous path and source-local diagnostics System case. |
| `KYBERNETES-PRIVACY-0001` | Closed schemas and payload-free evidence types. | Partial; no full marker sweep across console, HTTP, Themis and Echo boundaries. |
| `KYBERNETES-TARGET-0001`, `.01`–`.03` | Existing Synkrisis/schema component tests. | Partial; no complete Administrator declaration + live OAM semantic-completeness flow. |
| `KYBERNETES-TARGET-0002` | Six TargetRevisionStore live tests. | Partial; Themis-governed HTTP OAM activation and cross-Central effective revision not exercised. |
| `KYBERNETES-CACHE-0001` | Existing state cache unit tests in the solution-wide suite. | Component only; no two-Central partition, stale-Agent/rejoin or superseded-grant host observation. |
| `KYBERNETES-RECONCILE-0001`, `.01`–`.03` | Synkrisis and essential-service assessment unit cases. | Partial; no queued Ergon loss/degraded/expiry live operation. |
| `KYBERNETES-INGRESS-0001` | No System ingress path was exercised. | UNRESOLVED; actual downstream acceptance/ACK and hosted processing not run. |
| `KYBERNETES-TARGET-0003`, `.01`–`.02` | TargetRevisionStore live and controlled uncertainty tests. | Partial; no two-Central competing activation with both real lost-response branches and failover. |
| `KYBERNETES-TARGET-0004` | Existing rollback and target revision tests. | Partial; no live denied/allowed rollback plus actual host readiness/permission outcome. |
| `KYBERNETES-MESH-0001` | Producer → canonical codec → production Agent decoder test. | Focused PASS; actual HTTPS transport and representative Python participant not run. |
| `KYBERNETES-PERMISSION-0001`, `.01`–`.05` | PermissionAuthority and HostProcessingGate tests, including no-grant/recovery/re-poll. | Component PASS; connected/isolated live hosts and locally known halt/revocation precedence not end-to-end verified. |
| `THEMIS-RECOV-0004` | No complete predecessor-owned integrated restoration path was exercised. | UNRESOLVED. |
| `LOGGING-SYSTEM-0002` | No complete predecessor-owned Logging hold/impairment/restoration path was exercised. | UNRESOLVED. |

## Acceptance-criteria traceability

| Criterion | Candidate 002 resumption evidence | Status after this activity |
| --- | --- | --- |
| AC-1 — Boot and register | Existing registration/lifecycle unit tests; selected Themis live registration. No runnable Kybernetes CentralEngine/Agent launchers or two-process deployment. | **Partial** |
| AC-2 — Registry integrity | Existing registry/lease tests and live TargetRevisionStore cases; equal-time service evidence conflict test. No multi-Central live registry race/restart System case. | **Partial** |
| AC-3 — Heartbeat and status | Host gate expiry, status assessment and evidence freshness tests; peer/self heartbeat producers. Real partition/rejoin scope not exercised. | **Partial** |
| AC-4 — Authorised processing control | Host gate and Themis policy tests; essential/normal Themis gate and endpoint cases. No end-to-end live Kybernetes host work markers through deployed CP-Mesh. | **Partial** |
| AC-5 — HA authoritative persistence | Four live PostgreSQL HA cases and live control-store independent-recovery CAS/idempotency/restriction checks. Two-Central ambiguous transition/reconciliation is not demonstrated. | **Partial** |
| AC-6 — Distributed state | JGroups/Themis live coverage and Agent re-poll/rejoin unit coverage. Two active Kybernetes Central processes plus isolated Agent enforcement is outstanding. | **Partial** |
| AC-7 — Essential-service qualification | Registry/assessor tests cover stale, equal-time conflict, DOWN/NO_TARGET precedence, age bounds and audit capture. Live multi-member Echo impairment/capacity evidence is outstanding. | **Partial** |
| AC-8 — Global hold and SYSTEM_HALT | Themis-originated live hold and independent halt coordinator/store tests; gate freshness tests. A deployed two-Central/two-Agent database-independent halt System case is outstanding. | **Partial** |
| AC-9 — Verified restoration | Path/epoch-qualified audit recovery live test; engine-level epoch advance/reuse/failed-clear retry tests. Full live HA loss → halt → restoration → remote host rejoin is outstanding. | **Partial** |
| AC-10 — Management and security | Live Themis management and Passport lifecycle under essential-only permission; exact producer/consumer contract test. Actual HTTPS socket interoperability, Python participant and equivalent live Kybernetes interfaces remain outstanding. | **Partial** |
| AC-11 — Essential diagnostics and independence | Themis bootstrap and essential/normal permission tests. No complete live Mneme/Mnemosyne isolation, Echo synchronous block and source-local diagnostics System case. | **Partial** |
| AC-12 — Evidence and scope | Task, this Report, candidate patch and bounded logs retained; source/tests pass `git diff --check` for this activity. No acceptance or HCRL closure requested/granted. | **Partial** |
| AC-13 — XML validation and dynamic activation | Existing Synkrisis/target tests and six TargetRevisionStore live cases. Actual Themis-governed Kybernetes OAM XML activation across two Centrals remains outstanding. | **Partial** |
| AC-14 — Target, cache and readiness | Synkrisis/evidence/NO_TARGET behavior tests and target-store live evidence. Actual distributed cache partition, Ergon loss and host readiness/work effect are outstanding. | **Partial** |
| AC-15 — Concurrent revisions and rollback | Existing revision/rollback tests and TargetRevisionStore live tests. Two-Central concurrent activation, failover and actual host permission effect remain outstanding. | **Partial** |

## DR-1–DR-8 correspondence

| HCRL DR | Application and remaining qualification |
| --- | --- |
| DR-1 — Candidate standing | Candidate 002 remains incomplete and unaccepted; no release or iteration transition. |
| DR-2 — Essential-service supervision | AC-7 model corrections and focused evidence tests are implemented; service-wide live capacity/impairment remains due. |
| DR-3 — SYSTEM_HALT trigger | Retained: established loss of both PostgreSQL HA members; CentralEngine-loss quorum was not introduced. Full remote System enforcement/recovery remains due. |
| DR-4 — Verification | Applicable focused, live and solution regression checks ran; missing deployment/System checks remain explicit for Solution Architect disposition before acceptance. |
| DR-5 — Engineering choices | Accepted software-level changes stay within Kybernetes/Themis/Echo/Kleio ownership. No new service, recovery authority or Themis/Kleio recovery protocol was added. |
| DR-6 — Provenance | Original and current Task/Report event timestamps remain unresolved; no timestamps were inferred. |
| DR-7 — CentralEngine PEP | Host-local Themis Satellite remains the enforcement boundary. The live Themis tests exercise policy/Satellite behavior; deployed Kybernetes CentralEngine composition remains part of outstanding integration. |
| DR-8 — Vocabulary, essential processing and cause-specific recovery | Vocabulary/ownership retained; essential permission is separately scoped; audit capture evidence is bound to the existing capture path and exact snapshot decision epoch. No HCRL wording was modified. |

## Verification

All commands used the supported JDK 21 at `/usr/lib/jvm/java-21-openjdk-amd64`. Logs are retained under `enterprise-architecture/design/evidence/software-0.0.2/001/after/`.

1. **Focused reactor** — `mvn -B -pl themis/themis-central,kybernetes/kybernetes-agent,kybernetes/kybernetes-central -am -Dtest=AuditCaptureOutcomeObserverTest,KybernetesHttpStateClientTest,KybernetesHttpStateContractTest,HostProcessingGateTest,KybernetesAgentTest,KybernetesAgentCentralLossTest,CompositeRecoveryVerifierTest,EssentialServiceEvidenceRegistryTest,EssentialServiceAssessorTest,DatabaseIndependentHaltCoordinatorTest,DatabaseIndependentHaltRecoveryTest,PermissionAuthorityTest,CentralOperationalGateTest,BootstrapAuthorityTest -Dsurefire.failIfNoSpecifiedTests=false test` — **PASS**, 82 tests across 14 class summaries, 0 failures/errors/skips across 14 reactor modules. Log: [focused JDK 21 test](../unresolved-bl-0013-decomposition-focused-jdk21-test.log).
2. **Solution-wide unit/regression** — `mvn -B test` — **PASS**, 885 test cases across 115 class summaries in 61 reactor modules, 0 failures/errors/skips. Class summaries were counted once; module summaries were not added. Log: [solution-wide JDK 21 test](../unresolved-bl-0013-decomposition-solution-wide-jdk21-test.log).
3. **Selected live integration reactor** — `mvn -B -pl themis/themis-central,kybernetes/kybernetes-central -am -Dit.test=ThemisCentralSatelliteLiveIT,HostLocalThemisAuthorisationLiveIT,PostgresHaFailoverLiveIT,TargetRevisionStoreLiveIT -Dfailsafe.failIfNoSpecifiedTests=false -Dsurefire.failIfNoSpecifiedTests=false verify` — **PASS**, 17 Failsafe test cases across four `*LiveIT` classes, 0 failures/errors/skips; all 14 reactor modules succeeded. This count excludes rerun Surefire unit classes and is not added to the 885 full-suite count. Log: [selected live JDK 21 verify](../unresolved-bl-0013-decomposition-live-jdk21-verify.log).
4. **Patch/whitespace checks** — `git diff --check -- kybernetes themis/themis-central` and the trailing-whitespace scan of all new source/test files — **PASS**. `git apply --reverse --check` confirms the retained candidate patch corresponds to the current working tree. Repository-wide `git diff --check` reports trailing whitespace in the pre-existing `AM` file `docs/design/DesignNote-Participant-Action-and-Interpreted-Processing-Architecture.md` (lines 5–7); that user change was not modified or included in this patch.

**Corrections during verification:** One focused compile attempt failed because the new service-evidence route called a nonexistent numeric helper; the route was changed to the bounded `nonNegativeLong` parser, and the final focused suite passed. An earlier live test attempt blocked Satellite readiness after the test revoked a Passport for the same user identity used by the active Satellite. Renewal/revocation assertions were moved to a separate Administrator identity; the final selected live suite passed. These were corrected test/compile failures, not suppressed or counted as passing test cases.

## Explicitly outstanding obligations

- Runnable CentralEngine and Agent launchers, reproducible deployment, two active Kybernetes Centrals, multiple independent Agent hosts, representative Python HTTP CP-Mesh participant and actual HTTPS producer/consumer interoperability.
- Live Kybernetes multi-process JGroups/HTTP operation with actual host enforcement, isolated continuation/expiry, new permission acquisition after recovery, and peer-recipient convergence.
- Full PostgreSQL HA failover/fencing plus database-independent SYSTEM_HALT across the deployed Kybernetes Central/Agent processes; in-memory halt reconstruction across Central restart is not implemented.
- Actual Echo synchronous/asynchronous/persistence impairment and restoration, plus the required System cases `THEMIS-RECOV-0004` and `LOGGING-SYSTEM-0002`. Existing selected live cases do not establish those System obligations.
- End-to-end audit outcome reporting over HTTPS from the deployed host gate's current epoch to the Central registry. The selected live audit scenario uses live Themis/PostgreSQL but an in-process reporter and test service source.
- A seventeenth CP-Mesh state-response key is not named in the supplied plan. The existing producer plus named fields form the tested 16-key schema; no unspecified key was invented. Solution Architect disposition or correction of the plan's count is required before claiming a literal 17-key requirement.
- No accepted software baseline, HCRL completion, release, staging, commit, tag, merge, push or deployment has been performed.

## Repository state and evidence qualifications

`HEAD` remains `137d79165f98539beee44b5faa6906d692894158` on the requested feature branch. No source from this activity was staged or committed. The initial pre-edit working-tree state could not be captured; current status includes the pre-existing staged/unstaged `AM` DesignNote above and the pre-existing `after/unresolved-bl-0013-candidate-002.patch`. Neither was overwritten or included in this activity's corrected candidate patch. The earlier resumption patch was also preserved; the current submission patch is [unresolved-bl-0013-candidate-002-resumption-corrected.patch](../unresolved-bl-0013-candidate-002-resumption-corrected.patch).

This Report submits the bounded implementation and its limitations for independent assessment. It does not declare Candidate 002 complete or accepted.