Task-Issued-At: UNRESOLVED

Known time context: 2026-12-15 08:31 local was supplied with the assignment; timezone/offset and seconds were unavailable. This is not treated as the attributable system instruction-entry timestamp.

Event source: The attributable system timestamp for the operative instruction entering this interaction was not available. Preserve the unresolved event and filename prefix for Solution Architect treatment before closure; do not infer a replacement time.

<!-- Copyright (c) 2026 Mark Hunter. SPDX-License-Identifier: GPL-3.0-or-later -->

# Junie resumption task — BL-0013 Candidate 002

**Issuer** · Solution Architect, as stated in the operative user instruction.  
**Repository** · `fhirfactory/harmonia`.  
**Branch** · `feature/BL-0013-kybernetes-control-plane-initial-implementation`.  
**Engineering baseline** · `137d79165f98539beee44b5faa6906d692894158`; the requested branch and `HEAD` match, but no pre-edit status capture exists, so initial working-tree cleanliness remains unresolved. The current status includes an `AM` change to `docs/design/DesignNote-Participant-Action-and-Interpreted-Processing-Architecture.md` and an existing `after/unresolved-bl-0013-candidate-002.patch`; their origin and prior evidence state cannot be established from a pre-edit capture. They were not changed or included in this activity's candidate patch.  
**Architecture** · Accepted Architecture `1.1.42`; do not modify it.  
**Software target** · `software-0.0.2/001`, Candidate 002 remains incomplete and unaccepted.  
**Backlog** · BL-0013 revision `000.004`; do not change it.  
**Test Plan** · Kybernetes Test Plan revision `000.003`, selected for this assignment by the prior Solution Architect disposition; do not change it.  
**Pending review** · [HCRL software-0.0.2/001](../../../../../review/software-0.0.2/hcrl-software-0.0.2-001.pending.md).  
**Prior implementation assignment** · [BL-0013 implementation assignment](unresolved-bl-0013-implementation-assignment.md).  
**Independent findings** · [Ownership reassessment](../../after/ai-agent-reports/20261214T070941Z-bl-0013-candidate-002-ownership-reassessment.md) and [consolidated review](../../after/ai-agent-reports/20261214T090718Z-bl-0013-candidate-002-combined-review.md).

## Operative authorization

The Solution Architect has lifted the development hold and directed Junie to resume and complete Candidate 002. The documentation checkpoint is accepted and closed; D1–D5 are resolved. Candidate 002 remains incomplete and unaccepted. The operative assignment is the user-issued **“Junie Assignment — Resume and Complete Candidate 002”** in the interaction entering this Task. Its execution scope is preserved below without changing the prior BL-0013, HCRL, Backlog or Test Plan sources.

### Authorized implementation and constraints

- Correct HTTP CP-Mesh producer/consumer correspondence; validate the full closed response contract and verify permission withdrawal, expiry, rejected responses, recovery evidence and fresh acquisition.
- Resolve audit-related operational recovery within Kybernetes's existing supervision, attribution, evidence qualification and recovery responsibilities. Preserve per-AuditEvent capture semantics; do not add Themis recovery authority or implement production Kleio.
- Restrict Themis essential Central operations during `HOLD_GLOBAL` and `SYSTEM_HALT`, while retaining only appropriately scoped diagnostics, control and recovery and continuing to enforce Themis policy.
- Complete database-independent `SYSTEM_HALT` recovery, eliminate the host clearance deadlock, require fresh issuance for repeated confirmation, fence permission while an independent halt is active, and exercise automatic evidence-qualified clearance and fresh host permission.
- Complete AC-7 functional operational supervision and integration with Synkrisis, restrictions and recovery, preserving member failure, degraded function, confirmed logical loss, and missing/stale/contradictory evidence as distinct states.
- Continue all original BL-0013 implementation and integration obligations: runnable CentralEngine and Agent launchers, reproducible multi-process deployment, two active Centrals, independent Agent hosts, Java CP-Mesh, representative Python HTTP CP-Mesh, live Themis and Echo, applicable audit boundaries, operational metrics, actual host enforcement, and startup/shutdown/isolation/failover/recovery.
- Update affected Java documentation and `kybernetes/README.md` as behavior changes; documentation must distinguish implemented, verified and outstanding functionality.
- Run applicable accepted Test Plan cases, focused regressions, live distributed integration, PostgreSQL HA failover/fencing, HTTP interoperability, host enforcement/restoration, essential-service failure/recovery, Themis authorization/revocation, database-independent halt/automatic clearance, predecessor System obligations `THEMIS-RECOV-0004` and `LOGGING-SYSTEM-0002`, and supported Java 21 solution-wide regression. Preserve actual logs and distinguish live from test-double evidence; count tests accurately.
- Produce Task/Report, candidate patch, verification records and AC-1–AC-15 / DR-1–DR-8 / independent-finding / Test Plan / implementation / evidence traceability. Preserve prior evidence and the committed engineering checkpoint; disclose all residual limitations.
- Do not modify accepted Architecture `1.1.42`, BL-0013, the Test Plan or DR-1–DR-8. Do not introduce new architectural responsibilities or recovery protocols, expand into later software increments, stage/commit/push/tag/merge, or declare software acceptance. Escalate only an actual architectural contradiction or missing authority that cannot be resolved from governed sources.

## Execution sequence supplied with the operative instruction

Apply the implementation sequence supplied in the same interaction, without remapping the repository or creating a replacement plan:

1. **HTTP CP-Mesh:** add the centralized `agentStateDocument(...)` response builder; make `KybernetesHttpStateClient.applyState` accept the exact 17-key wire contract including `operationalStatus` and `essentialServices`, validate enum and closed element keys/types, and remain fail-closed. Add a real producer-to-consumer contract test through `CanonicalJsonCodec`, including grant/no-grant/essential/recovery and malformed responses.
2. **Agent recovery and designation:** preserve `recoveryVerified` when a grant-bearing state is rejected because the host is latched, discharge only the matching clear, then repoll for fresh permission. Clear stale `essentialDesignated` on authoritative negative/superseding decisions, retain it over transport loss/halt signals, and accept only refreshed ESSENTIAL grants while latched. Require a strictly newer `issuedAt` for confirmation.
3. **Independent halt and permission:** pass independent-halt state into `PermissionAuthority`, restrict it like `SYSTEM_HALT`, clamp permission expiry to service-evidence expiry, and expose recovery as verified only when independent halt is inactive. Persist an idempotent CAS epoch advance for independent halt recovery, remove the circular verifier veto, restore frames on failed clear, republish current clearance for catch-up, and integrate verify → epoch advance/reuse → refresh → evidence → clear into engine probe/refresh cycles.
4. **Audit operational evidence:** add payload-free audit-capture outcomes and required-service assessment; assess only evidence observed after each cause assertion; correct the audit function cause vocabulary; resolve the six audit causes only on authoritative post-assertion AVAILABLE/DEGRADED evidence and return a specific gap otherwise. Wrap the actual capture boundary and report observations through existing Kybernetes service-observation routes.
5. **AC-7 evidence:** invalidate disputed equal-time contradictory evidence; bound assessment validity by observation age; let confirmed DOWN outrank NO_TARGET; produce Kybernetes member-heartbeat evidence at successful refresh and authenticated peer notice/probe receipt.
6. **Themis Central essential processing:** add a separately scoped essential-processing permission supplier; classify only control/readiness/bootstrap/recovery operations as essential. Keep general loading, issuance, policy/role mutation and withdrawal under normal permission, while Themis adjudication still applies.
7. Maintain the README, affected Javadocs, and focused regression tests listed in the supplied sequence. Execute focused Java 21 reactor, live ITs and then solution-wide `mvn test` with bounded waits; retain logs in this iteration's `after/` evidence directory.

## Authority and boundaries

This task applies the [Software Development Praxis](../../../../../../governance/software-development-praxis.md), [Architecture Change Provenance](../../../../../../governance/architecture-change-provenance.md), [Architecture Governance](../../../../../../governance/architecture-governance.md), [Architecture Review Praxis](../../../../../../governance/architecture-review-praxis.md), [Harmonia Implementation Guide](../../../../../../implementation/Harmonia-Implementation-Guide-Philosophy.md), `AGENTS.md`, accepted Architecture 1.1.42, and the dispositions in the exact pending software HCRL. The user-issued implementation sequence is an execution direction within existing accepted authority and does not change architecture or HCRL semantics.

The operative ownership remains: Kybernetes controls operational status, supervision, restrictions and operational recovery; Themis controls security and authorization; Kleio owns AuditEvent capture and durable audit records; Echo owns diagnostic Logging. Production Kleio implementation remains deferred to `software-0.0.3`.

## Resulting evidence

The corresponding [Implementation Report](../../after/ai-agent-reports/unresolved-bl-0013-candidate-002-resumption-report.md) and [corrected resumption candidate patch](../../after/unresolved-bl-0013-candidate-002-resumption-corrected.patch) are retained under the existing `software-0.0.2/001` evidence boundary. The earlier `unresolved-bl-0013-candidate-002-resumption.patch` remains preserved unchanged; the corrected candidate uses a distinct destination. The report identifies uncompleted obligations and preserves PASS, FAIL, TIMEOUT, STALLED and UNRESOLVED as distinct outcomes. This task grants no acceptance or Git-transition authority.

## Additional Solution Architect direction — evidence correspondence

Task-Issued-At: UNRESOLVED. The attributable system timestamp for this direction entering the interaction was unavailable; the response is preserved verbatim below and no timestamp is inferred.

> Option 2 is authorised.
>
> Extend the existing Kybernetes service-observation evidence to establish correspondence with the affected capability/path and relevant control decision epoch, as required by DR-8.3.
>
> This is an internal refinement of Kybernetes's existing operational evidence model, not a new architectural contract.
>
> Preserve payload-free observations, evidence freshness, attribution and authority. Evidence must demonstrate restoration of the affected capability, rather than merely repeat a supplied path or epoch identifier.
>
> Do not introduce a new service, recovery authority or Themis/Kleio recovery protocol.
>
> Update the implementation, tests and associated documentation together.
>
> Proceed under the existing Candidate 002 assignment. No additional architectural decision is required.

## Appendix A — Original resumption assignment, verbatim

~~~~markdown
# Junie Assignment — Resume and Complete Candidate 002

## 1. Solution Architect Authorisation

**The development hold is lifted. Resume implementation of BL-0013 Candidate 002.**

Repository: `fhirfactory/harmonia`\
Branch: `feature/BL-0013-kybernetes-control-plane-initial-implementation`\
Engineering baseline: `137d79165f98539beee44b5faa6906d692894158`\
Architecture: `1.1.42`\
Software increment: `software-0.0.2`\
Backlog: `BL-0013 v000.004`\
Test Plan: `kybernetes-test-plan.v000.003`

Candidate 002 remains incomplete and unaccepted.

## 2. Authoritative Inputs

Before resuming implementation, read:

- `AGENTS.md`
- Software Development Praxis.
- Implementation Guide.
- Accepted architecture `1.1.42`.
- BL-0013 and its accepted Test Plan.
- Pending HCRL `software-0.0.2/001`, including DR-1 through DR-8.
- Existing Candidate 002 implementation assignment.

In particular, read the independent ownership reassessment:

`enterprise-architecture/design/evidence/software-0.0.2/001/after/ai-agent-reports/20261214T070941Z-bl-0013-candidate-002-ownership-reassessment.md`

And the consolidated independent review:

`enterprise-architecture/design/evidence/software-0.0.2/001/after/ai-agent-reports/20261214T090718Z-bl-0013-candidate-002-combined-review.md`

These reports establish outstanding corrective obligations.

## 3. Architectural Ownership

Apply the established system boundaries consistently:

- **Kybernetes owns operational status, supervision, restrictions and operational recovery.**
- **Themis owns security and authorisation.**
- **Kleio owns AuditEvent capture and durable audit records.**
- **Echo owns diagnostic Logging.**

Do not redistribute these responsibilities to accommodate implementation difficulties.

In particular, the independent reassessment has established that the audit-recovery issue does not require a new architectural recovery contract.

Resolve it within Kybernetes's existing operational-management responsibilities.

Production Kleio implementation remains deferred to `software-0.0.3`.

## 4. Outstanding Corrective Work

### 4.1 HTTP CP-Mesh

Correct the identified CentralEngine/Agent state-response incompatibility.

Ensure producer and consumer wire contracts correspond and that valid responses do not trigger inappropriate integrity failures.

Verify permission withdrawal, expiry, rejected responses, recovery evidence and fresh permission acquisition.

### 4.2 Audit-related operational recovery

Remove the unconditional rejection of recovery for the six audit-related causes.

Use existing Kybernetes supervision, evidence qualification, cause attribution and recovery mechanisms to determine whether the affected operational capability has been restored.

Themis may block or wait for Kybernetes's operational decision while continuing to enforce its security and audit obligations.

Preserve the distinction between operational availability and successful capture of an individual AuditEvent.

Do not introduce a separate Themis audit-recovery authority or prematurely implement Kleio.

### 4.3 Essential processing — DR-8.2

Correct the insufficiently scoped Themis Central permission binding identified by Codex.

Ensure essential processing during `HOLD_GLOBAL` and `SYSTEM_HALT` is appropriately restricted.

Demonstrate that essential diagnostic, control and recovery operations remain available without permitting nonessential processing or overriding Themis restrictions.

### 4.4 SYSTEM_HALT recovery

Complete the production integration of database-independent halt clearance.

Correct the host-side clearance deadlock identified by Codex.

Demonstrate automatic, evidence-qualified recovery, communication of clearance and acquisition of fresh host processing permission.

### 4.5 Essential-service supervision — AC-7

Complete functional operational supervision and integrate it with Synkrisis, operational restrictions and recovery.

Preserve the distinctions between:

- Individual member failure.
- Degraded but functioning service.
- Confirmed logical service loss.
- Missing, stale or contradictory evidence.

Kybernetes owns the resulting operational assessment.

## 5. Complete the Original Implementation Assignment

Complete all remaining BL-0013 implementation and integration obligations, including:

- Runnable CentralEngine and Agent launchers.
- Reproducible distributed deployment.
- Two active CentralEngine processes.
- Multiple independent Agent hosts.
- Java CP-Mesh participation.
- Representative Python HTTP CP-Mesh participant.
- Live Themis and Echo integration.
- Applicable audit integration boundaries.
- Operational metrics.
- Actual host processing enforcement.
- Startup, shutdown, isolation, failover and recovery.

Use existing Harmonia services, libraries and implementation patterns where appropriate.

Implementation details remain your engineering responsibility.

## 6. Documentation Is Part of Implementation

The documentation checkpoint is closed, but the existing documentation requirements remain mandatory.

**Maintain documentation as you modify the code.**

For every implementation change:

- Update affected class, interface and method Javadoc.
- Explain relevant contracts, invariants, lifecycle, concurrency and failure behaviour.
- Correct documentation describing defects once those defects are resolved.
- Maintain consistency between the implementation and `kybernetes/README.md`.
- Distinguish implemented, verified and outstanding functionality.

Do not defer documentation to a subsequent assignment.

Documentation must remain accurate throughout development and will be independently assessed as part of the normal Candidate 002 review.

## 7. Verification and Assurance

Execute the applicable accepted Test Plan cases against the completed implementation.

Include:

- Targeted regression tests for the independent review findings.
- Live distributed integration.
- PostgreSQL HA failover and fencing.
- Actual HTTP interoperability.
- Real host processing restriction and restoration.
- Essential-service failure and recovery.
- Themis authorisation and revocation.
- Database-independent SYSTEM_HALT and automatic clearance.
- Applicable predecessor System obligations, including `THEMIS-RECOV-0004` and `LOGGING-SYSTEM-0002`.
- Supported Java 21 solution-wide regression.

Distinguish actual live evidence from test-double evidence.

Do not represent deferred Kleio-dependent functionality as having passed production integration.

Report test counts accurately. Do not aggregate per-class results and module summaries as separate tests.

Retain all required test evidence, including logs ordinarily excluded by Git ignore rules.

## 8. Candidate Evidence

Produce the required Task, Report, candidate patch, verification records and acceptance-criteria traceability.

Maintain correspondence between:

- AC-1 through AC-15.
- DR-1 through DR-8.
- Independent review findings.
- Accepted Test Plan cases.
- Implementation changes.
- Actual verification evidence.

Preserve the committed engineering checkpoint and all previous candidate evidence.

Identify any residual limitations explicitly.

## 9. Constraints

- Do not modify accepted architecture `1.1.42`.
- Do not change the backlog or Test Plan.
- Do not reinterpret accepted DR-1 through DR-8.
- Do not introduce new architectural responsibilities or recovery protocols.
- Do not expand implementation into subsequent software increments.
- Do not stage, commit, push, tag or merge without further explicit authorisation.
- Do not declare software acceptance.

Resolve ordinary engineering problems within the accepted architectural boundaries.

Escalate only genuine architectural contradictions or missing authority that cannot be resolved from the governing documents.

## 10. Completion

Continue through the outstanding implementation, integration and verification work.

Return Candidate 002 for independent review when the implementation and supporting evidence are complete, or identify precisely any remaining obligations that cannot be satisfied.

**The objective is a functioning, documented and verifiable Kybernetes Control Plane—not another partial collection of individually tested classes.**

Software acceptance remains the Solution Architect's decision.
~~~~

## Appendix B — User-selected implementation plan, verbatim

~~~~markdown
## Goal
Fix the Candidate 002 findings I1–I5 within the Kybernetes, Themis, Kleio and Echo ownership boundaries. Keep Javadoc and kybernetes/README.md accurate. Run focused and live verification. Produce the Task, Report, patch and traceability evidence, and list precisely every obligation that remains unmet.

## Scope
- in: §4.1–4.5 corrections, regression tests, live ITs (Testcontainers PostgreSQL HA, live Themis), docs, evidence.
- out (to be reported precisely if not reached): runnable launchers, reproducible multi-process deployment, Python HTTP participant, multi-host live System cases. No Kleio production code. No changes to architecture, backlog, Test Plan or DRs. No staging or commit.

## Touch points
- I1 · central/http/KybernetesHttpSupport: add one agentStateDocument(...) builder used by KybernetesAgentMeshRoutes.agentState, so the producer is defined in one place. agent/mesh/KybernetesHttpStateClient.applyState: accept the exact 17-key contract (including operationalStatus and essentialServices). Validate the operationalStatus enum and the closed per-element keys and types of essentialServices, and keep everything else fail-closed.
- I5.5 · KybernetesHttpStateClient: when the host rejects a grant after the authority tuple was applied, still return the reported recoveryVerified. KybernetesAgent.pollNow: discharge a matching pending clear, then repoll for fresh permission.
- I4 stale designation · agent/control/HostProcessingGate: clear essentialDesignated on authoritative negative or superseding decisions (applyNoTarget, withdrawGrant, and applyAuthority when the tuple changes). Keep it across transport loss and mesh halt signals. While latched, accept only ESSENTIAL-scope grants, which refresh the designation, and keep refusing NORMAL and INGRESS.
- I5.2 · SystemHaltLatch and HostProcessingGate.confirmSystemHalt: require a strictly newer directive issuedAt within the bound, so a delayed duplicate cannot extend continuation. KybernetesAgent passes issuedAt.
- I5.3 · central/control/PermissionAuthority.issue: take an independent-halt-active input and treat it like SYSTEM_HALT (ESSENTIAL only to declared essential providers). Clamp validUntil to required service-assessment expiry. KybernetesAgentMeshRoutes: report recoveryVerified only when no independent halt is active, via a BooleanSupplier passed through KybernetesHttpApiServer.
- I5.4 · repository/JdbcControlStateStore: add recordIndependentHaltRecovery(opId, expectedEpoch, actor, verified). It advances the epoch with state NONE under a CAS, is rejected if a durable restriction is active, and is idempotent. CompositeRecoveryVerifier: remove the independent-halt veto to break the circular prerequisite, and update its callers. DatabaseIndependentHaltCoordinator: add isHalted() and haltControlEpoch(); on a failed clear, restore the halt frame; republish the latest clear on each cycle for catch-up. KybernetesCentralEngine: add a recovery step in the probe and refresh cycle (verify → advance epoch, or reuse a peer's advance → refresh → RecoveryEvidence → clearAfterVerifiedRecovery).
- I2 audit · api ServiceEvidenceType gains AUDIT_CAPTURE_OUTCOME. EssentialServiceAssessor gains AUDIT_CAPTURE ("audit-capture") in REQUIRED_SERVICE_IDS, so established capture loss yields DOWN. The registry maps the type, and a new EssentialServiceEvidenceSource.assessSince(serviceId, notBefore, now) assesses only evidence observed after the cause assertion. ThemisCauseCatalogue renames AUDIT_CAPTURE_CONTRACT_ABSENT to AUDIT_CAPTURE_FUNCTION. ThemisCauseResolutionVerifier resolves audit causes only when the post-assertion audit-capture assessment is AVAILABLE or DEGRADED and authoritative; otherwise it surfaces a specific gap code. New agent class AuditCaptureOutcomeObserver (generic, payload-free) wraps a capture call that returns a boolean and reports outcomes through the existing reportServiceObservation route. The Themis Central host composes it around MandatoryAuditCapture by lambda.
- I3 AC-7 · EssentialServiceEvidenceRegistry: invalidate disputed same-time contradictory evidence instead of keeping the prior sample. EssentialServiceAssessor: bound validUntil by min(observedAt)+maxAge, and let DOWN take precedence over NO_TARGET. Add a Kybernetes member-heartbeat producer: each CentralEngine records KYBERNETES_MEMBER_HEARTBEAT for itself after a successful authoritative refresh, and for a peer when an authenticated peer notice or probe batch is received, through the engine's EssentialServiceEvidenceSource where it supports record. Exact wiring to be settled during implementation.
- I4 Themis Central (DR-8.2) · ProcessingPermissionSource gains a default mayProcessEssential() (defaults to mayProcess()) and a static of(normal, essential). CentralOperationalGate gains permitsEssentialOperation(), and startup may complete under essential permission. CentralManagementEndpoint: ReadSnapshot, RenewPassport, RevokePassport and Readiness become essential; Load, Issue, ChangeRole, AssignRole and WithdrawRole stay normal. JGroupsCentralNode register, poll and publish become essential. The CentralAssembly passport wrapper is split the same way. Themis policy adjudication still applies throughout. Agent EssentialProcessingPermission exposes normal() and essential() suppliers.
- Docs: Javadoc for every changed class; README sections on wire contract, recovery, halt, essential processing and supervision (correcting the D1–D5 caveats that become obsolete).

## Tests
- existing: KybernetesHttpStateClientTest, HostProcessingGateTest, KybernetesAgentTest, KybernetesAgentCentralLossTest, PermissionAuthorityTest, CompositeRecoveryVerifierTest, DatabaseIndependentHaltCoordinatorTest, EssentialServiceAssessorTest/RegistryTest, StateCacheTest, HostLocalThemisAuthorisationLiveIT, PostgresHaFailoverLiveIT, TargetRevisionStoreLiveIT, Themis central tests.
- add: a real producer→consumer contract test in central (actual agentStateDocument → CanonicalJsonCodec → agent applyState), covering grant, no-grant, essential, recovery and malformed variants. Gate tests: stale designation, ESSENTIAL install while latched, duplicate or old confirmation. Agent test: halt clear with a grant-bearing recovery response, then fresh grant. Coordinator and engine-level halt recovery: epoch advance, peer reuse, failed clear retry. Audit verifier: all six reasons, false/stale/pre-assertion/conflicting/missing evidence, simultaneous causes. Registry dispute test. Themis gate and endpoint essential-versus-normal test. A live IT for audit hold that clears automatically on post-assertion capture evidence, plus an essential-restriction case.
- Run: focused reactor on JDK 21, then live ITs, then solution-wide `mvn test` on JDK 21. Logs go to the evidence after/ directory.

## Corner cases & risks
- Adding audit-capture to the required services changes registry configuration; update all constructors in tests and LiveIT.
- Removing the CompositeRecoveryVerifier veto: the independent halt still fences grants and host latches, so a durable clear cannot resume ordinary work.
- Concurrent engines advancing the epoch: CAS and idempotency mean only one advance is applied, and the peer reuses it.
- Restart loses the in-memory halt. Cross-peer reconstruction is not implemented; report it as a residual.
~~~~