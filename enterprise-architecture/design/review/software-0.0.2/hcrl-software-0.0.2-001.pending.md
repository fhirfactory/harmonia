<!-- Copyright (c) 2026 Mark Hunter. SPDX-License-Identifier: GPL-3.0-or-later -->

| Decision Review | Subject | Solution Architect Disposition | Comment |
| --- | --- | --- | --- |
| [DR-1](#dr-1) | Candidate standing | Accepted — Request Changes | Retain 001 as the foundation for 002. No software acceptance. |
| [DR-2](#dr-2) | Essential-service supervision | Accepted — Complete AC-7 | Echo and Kybernetes require functional supervision and verification. |
| [DR-3](#dr-3) | SYSTEM_HALT | Accepted — Reject CentralEngine-loss quorum | Established loss of both PostgreSQL HA members is the trigger. |
| [DR-4](#dr-4) | Implementation and verification | Accepted — Complete outstanding obligations | All gates remain in force. |
| [DR-5](#dr-5) | Engineering choices | Conditionally accepted for items 1 and 3 | Item 2 rejected under DR-3. No new privileges. |
| [DR-6](#dr-6) | Historical provenance | Accepted — Preserve unresolved timestamps | Retain both Task qualifications and the assignment-specific plan selection. |
| [DR-7](#dr-7) | Kybernetes CentralEngine Themis PEP composition | **Accepted — Use the host-local Themis Satellite** | CentralEngine and Agent hosts enforce Satellite decisions. Integrated verification remains due. |
| [DR-8](#dr-8) | Themis vocabulary, essential processing and cause-specific recovery | **Accepted with conditions** | Candidate 002 requires correction and verification. |

# HCRL — BL-0013 Kybernetes Control Plane initial implementation

**Standing** · **Pending corrective implementation and verification** in `software-0.0.2/001`.
Candidate 001 remains unaccepted. Candidate 002 remains incomplete and unaccepted. No iteration advance is authorised.

**Candidate 002 documentation checkpoint** · The [Solution Architect's instruction](../../evidence/software-0.0.2/001/before/ai-agent-tasks/unresolved-bl-0013-documentation-closure-and-git-checkpoint.md)
accepts the [final corrections report](../../evidence/software-0.0.2/001/after/ai-agent-reports/20261214T212555Z-bl-0013-candidate-002-final-documentation-corrections.md).
The documentation checkpoint is **accepted and closed**, D1–D5 are **closed**, and the development hold is **lifted**.
Junie may resume implementation upon receipt of the next Solution Architect assignment. The
[combined review](../../evidence/software-0.0.2/001/after/ai-agent-reports/20261214T090718Z-bl-0013-candidate-002-combined-review.md)
and [checkpoint verification](../../evidence/software-0.0.2/001/after/ai-agent-reports/20261214T093844Z-bl-0013-candidate-002-documentation-checkpoint-verification.md)
retain their findings and qualifications. Closing documentation findings leaves the underlying implementation
and verification obligations open. DR-1 through DR-8 and all historical timestamp qualifications stand.

The Solution Architect authorises staging, committing and pushing this intermediate engineering checkpoint
on the originating feature branch only. This HCRL remains pending. No software acceptance, release, tag,
merge or promotion is authorised. Existing documentation obligations in `AGENTS.md`, the Implementation Guide
and applicable Praxis continue during implementation and ordinary independent review. Codex will assess
documentation alongside behaviour, including failure paths, in subsequent implementation reviews.

**Decision authority** · The [Solution Architect's issued decisions and original pending HCRL](../../evidence/software-0.0.2/001/before/ai-agent-tasks/unresolved-bl-0013-candidate-001-dispositions.md)
supply DR-1 through DR-6. The [Candidate 002 disposition Task](../../evidence/software-0.0.2/001/before/ai-agent-tasks/20261213T222908Z-bl-0013-dr-7-disposition.md) supplies DR-7. The [independent Codex review](../../evidence/software-0.0.2/001/after/ai-agent-reports/20261213T052729Z-bl-0013-candidate-001-independent-review.md)
records prior recommendations and findings. The verification summary and original proposals describe Candidate 001 as submitted.

**Target** · `software-0.0.2/001`. Work specification: BL-0013 revision 000.004, Kybernetes Test Plan revision 000.003,
implementation assignment revision 000.003. Governing architecture: accepted Architecture 1.1.42
([completed HCRL 1.1.42/001](../../register/1.1.42/hcrl-1.1.42-001.complete.md)). Accepted software predecessor:
[software-0.0.1](../../register/software-0.0.1/hcrl-software-0.0.1-001.complete.md).

**Originating state** · Branch `feature/BL-0013-kybernetes-control-plane-initial-implementation`, HEAD
`a8a4436a83f05727d61859a57ed8a4223dc03f69`, clean tree before work.

**Resulting state (working tree, uncommitted)** · `pom.xml` module addition and new `kybernetes/` (api, agent, central).
Exact [Candidate 001 patch](../../evidence/software-0.0.2/001/after/20261213T041534Z-bl-0013-candidate-001.patch),
SHA-256 `2f90b07f65343e0abd92a6ae832fd14073a46f7ed2fbd134c7f808e48ea751b1`.

**Provenance** · [Task](../../evidence/software-0.0.2/001/before/ai-agent-tasks/unresolved-bl-0013-implementation-assignment.md) ·
[Implementation Report](../../evidence/software-0.0.2/001/after/ai-agent-reports/20261213T041543Z-bl-0013-kybernetes-implementation-report.md) ·
[Focused verify log](../../evidence/software-0.0.2/001/after/20261213T041534Z-bl-0013-kybernetes-focused-jdk21-verify.log) ·
[Solution-wide test log](../../evidence/software-0.0.2/001/after/20261213T041534Z-bl-0013-solution-wide-jdk21-test.log)

## Verification summary (JDK 21)

| Scope | Outcome |
| --- | --- |
| Kybernetes unit/component tests (API 8, Agent 13, Central 10) | PASS |
| Kybernetes live PostgreSQL 16.5 single-node ITs (4: target revisions and lost-commit recovery; registry and cache; control hold/halt/recovery; SYSTEM_HALT two-Agent quorum) | PASS |
| Live protected JGroups two-channel notice delivery | PASS |
| Solution-wide `mvn -B test` (804 tests) | PASS |
| PostgreSQL HA failover, multi-process, live Themis/Keycloak, Echo, Python participant, System | NOT EXECUTED |

Controlled fixtures (controlled clock, controlled authoriser, controlled mesh client, JDBC commit-fault proxy, supplied
Themis/recovery verdicts) are not claimed as integrated-contract proof.

<a id="dr-1"></a>
## DR-1 — Candidate standing

Candidate 001 implements CP-1 state representations and PostgreSQL authority, CP-2 Synkrisis XML validation,
activation, rollback and reconciliation, and CP-3 interfaces, host enforcement, global hold, SYSTEM_HALT quorum and
verified recovery boundaries, as detailed in the Implementation Report §2. Acceptance-criteria status (Report §4): AC-13
mostly verified; AC-7 unresolved; all other ACs partial.

**Proposed for disposition** · Treat Candidate 001 as a reviewable intermediate candidate; authorise a subsequent candidate
closing DR-2–DR-4, or record alternative scope.

**Solution Architect disposition** · **Accepted — Request Changes.** Candidate 001 remains intermediate engineering
evidence and the foundation for Candidate 002. No software acceptance, release promotion or architecture change is
authorised. The independent review found incomplete evidence across all 15 criteria, including risks of stale
readiness and continued host admission after permission withdrawal.

<a id="dr-2"></a>
## DR-2 — Essential-service supervision (AC-7)

Only injected `ControlRecoveryVerifier` and `ComponentEvidenceQualifier` boundaries exist. No Echo or Kybernetes
functional-evidence assessor, degraded/qualified/unavailable classification or live Echo test is present.

**Solution Architect disposition** · **Accepted — Complete AC-7.** Implementation and verification of Echo and
Kybernetes supervision remain required under the accepted architecture. Functional evidence and surviving capacity
must distinguish individual member failure, degradation, uncertain observations and confirmed logical service loss.
Implementation mechanics remain Junie's responsibility.

<a id="dr-3"></a>
## DR-3 — Database-independent SYSTEM_HALT (AC-8)

Global SYSTEM_HALT is persisted in PostgreSQL after corroboration. When the PostgreSQL pair itself is lost, Agents fail
closed locally (heartbeat expiry; local halt latch on loss of both Centrals), but no protected database-independent halt
distribution is implemented.

**Solution Architect disposition** · **Accepted — Reject CentralEngine-loss quorum as the SYSTEM_HALT trigger.**
Established loss of both members of the authoritative PostgreSQL HA pair is the trigger. Reports of CentralEngine
loss cannot establish pair loss. The passing quorum test exercises the rejected rule. Independent qualification,
protected JGroups propagation without PostgreSQL, host enforcement and automatic verified recovery remain required.
No alternative trigger or architecture change is authorised.

<a id="dr-4"></a>
## DR-4 — Unexecuted mandatory verification

Not executed: PostgreSQL primary/standby promotion and old-primary fencing; two-Central/two-Agent multi-process boot,
partition and rejoin; HTTPS route tests; live Themis with Keycloak; Echo essential-service; representative Python HTTP
polling participant (not delivered); Test Plan System cases. `KybernetesCentralEngine` has no `main` bootstrap or
deployment descriptors. `KybernetesHttpApiServer` is 505 lines (over the 500-line convention).

**Solution Architect disposition** · **Accepted — Complete outstanding obligations.** All implementation and verification
gates remain in force. Missing deliverables include runnable deployment, the Python participant, equivalent mesh
operations, enforcement reporting and live service bindings. The independent review also identifies corrections to
registration, expiry, restart, decision freshness and clearance. These remain open separately from missing or
insufficient test evidence.

Verification remains due against Kybernetes Test Plan 000.003 and applicable predecessor System obligations,
including `THEMIS-RECOV-0004` and `LOGGING-SYSTEM-0002`. The 804 regression tests, single-node tests and controlled
fixtures do not discharge distributed or System gates. The class-length issue remains an engineering matter under
the Implementation Guide, with no architectural change or exception granted.

<a id="dr-5"></a>
## DR-5 — Implementation choices for confirmation

1. Kybernetes registers 13 Kybernetes-owned operation contexts in the host `AuthorisationContextRegistry`, bound to
   existing Themis ACCESS/CHANGE functions; Themis vocabulary is unchanged and no policy grants are supplied.
2. SYSTEM_HALT requires both configured Central IDs missing, reported by at least two distinct Agent identities within a
   heartbeat-lease window measured in database time.
3. The HTTP CP-Mesh conveys the SignedPassport as an opaque Base64URL `X-Harmonia-Passport` header verified by Themis.

**Solution Architect disposition** · **Conditionally accepted** for items 1 and 3 only. Host-owned operation contexts
and the opaque SignedPassport HTTP header remain subject to existing Themis contracts, privilege separation,
identity binding, transport security and interoperability verification. No additional privileges or authority
changes are authorised. Item 2 is rejected under [DR-3](#dr-3).

<a id="dr-6"></a>
## DR-6 — Provenance qualifications

The Task-Issued-At timestamp and the Task filename prefix are UNRESOLVED and preserved without reconstruction. Test Plan
revision 000.003 governs this assignment by explicit Solution Architect selection recorded in the Task; the Test Plan
source bytes were not modified.

**Solution Architect disposition** · **Accepted — Preserve unresolved timestamps.** Original issuance times and
filename prefixes remain UNRESOLVED for the implementation Task and the
[independent review Task](../../evidence/software-0.0.2/001/before/ai-agent-tasks/unresolved-bl-0013-candidate-001-independent-review.md).
Report production times, filesystem metadata and subsequent interactions cannot supply those events.
The assignment-specific selection of Test Plan 000.003 remains recorded with its existing standing unchanged.

<a id="dr-7"></a>
## DR-7 — Themis enforcement composition for the Kybernetes CentralEngine host (raised in Candidate 002)

**Provenance** · [Candidate 002 Task](../../evidence/software-0.0.2/001/before/ai-agent-tasks/unresolved-bl-0013-candidate-002-implementation-task.md) ·
[Recovery Task](../../evidence/software-0.0.2/001/before/ai-agent-tasks/unresolved-bl-0013-candidate-002-recovery-continuation-task.md) ·
[Interim Report](../../evidence/software-0.0.2/001/after/ai-agent-reports/20261213T215332Z-bl-0013-candidate-002-interim-recovery-report.md) §4.

Kybernetes OAM/CP-Mesh routes delegate decisions to a Themis `LocalAuthoriser` for the 13 DR-5 contexts. Themis
Central exposes no application-facing `LocalAuthoriser`; its `CentralOperationPolicy` adjudicates only the Themis
infrastructure catalogue. The only implementation is `SatelliteLocalAuthoriser`, and the accepted Themis element
(`899d34ec…`, Central and Satellite) assigns context registration and local adjudication to the host's local Themis
agent. The Candidate 002 assignment prohibits reusing the Satellite authoriser as a Central PEP merely to make the
runtime executable; composing a PEP in Kybernetes from Themis Core and the Themis repository would create a competing
policy path.

**Proposed for disposition** · Confirm or reject that each Kybernetes CentralEngine (and Agent) host runs a
host-local Themis Satellite, registered with a deployment-provisioned Satellite identity, whose `LocalAuthoriser`
adjudicates the DR-5 contexts, with no new privileges or vocabulary. Executable runtime wiring, reproducible deployment,
multi-process verification and the Python participant remain deferred until disposition.

**Solution Architect disposition** · **Accepted — Use the host-local Themis Satellite for Kybernetes authorisation.**
The [issued decision](../../evidence/software-0.0.2/001/before/ai-agent-tasks/20261213T222908Z-bl-0013-dr-7-disposition.md)
clarifies [Themis foundational infrastructure authorisation](../../../continuum/application/application-component/899d34ec491948b68aad09e507dea6d1.md#foundational-infrastructure-authorisation)
under Architecture 1.1.42 without amending it. A Kybernetes CentralEngine has no Themis Central authority by virtue
of its role. The decision resolves the composition question raised above. Candidate 002 remains pending.

- Both CentralEngine and Agent hosts must register the DR-5 contexts with their host-local Themis Satellite
  before governed use and enforce its decisions at the operational boundary. Use the deployment-provisioned
  Satellite identity. Components may share the host service where the accepted deployment permits sharing.
  There is no per-component instance requirement in that case.
- The Satellite remains the local Policy Decision Point. Apply the existing signed-policy, Passport lifecycle,
  identity verification, heartbeat and revocation rules. Themis Central retains authoritative policy management
  and distribution, Passport issuance, renewal and revocation. No alternative decision point, duplicate
  adjudication, new authorisation subsystem, privilege or vocabulary is authorised.
- Bootstrap and restricted recovery remain governed by the existing Themis contracts. The Bootstrap Role
  remains unavailable during normal operational use.
- Junie retains Candidate 002 implementation and verification. Runtime wiring, reproducible deployment,
  multi-process testing and the Python participant remain due under DR-4. Integrated tests with live Themis
  and Keycloak must demonstrate identity binding, privilege separation, enforcement of revocation and
  authorised recovery on both host roles. All DR-5 conditions and outstanding verification gates remain in force.

**Candidate 002 interim verification (JDK 21, recorded facts, not acceptance)** · Focused unit/component reactor PASS;
`TargetRevisionStoreLiveIT` 6/6 PASS; new `PostgresHaFailoverLiveIT` 4/4 PASS against a live PostgreSQL 16.5
primary/streaming-standby pair (promotion fencing, survivor non-halt, two-observer pair loss with database-independent
halt directive). Multi-process, active/active Central, live Themis/Keycloak, Echo cluster, Python participant and System
cases remain NOT EXECUTED. Candidate 002 is not yet submitted for review.

**Candidate 002 DR-7 application (JDK 21, recorded facts, not acceptance)** ·
[Task](../../evidence/software-0.0.2/001/before/ai-agent-tasks/unresolved-bl-0013-candidate-002-dr-7-continuation-task.md) ·
[Report](../../evidence/software-0.0.2/001/after/ai-agent-reports/20261213T225519Z-bl-0013-candidate-002-dr-7-host-satellite-report.md).
New `kybernetes-host` module composes the host-local Satellite only from existing Themis Satellite/Core classes and
registers the 13 contexts before start. It adds host request facts and a deployment-provisioned Passport-to-instance
binding. Two corrections: separate Kybernetes-owned concepts so policy can separate Agent and administrative
privileges, and post-persistence invalidation in the Themis hold sink (defect exposed by the live test). Focused
reactor PASS (16 modules, 0 failures). Live PASS: `HostLocalThemisAuthorisationLiveIT` 5/5 with Keycloak 26 and
PostgreSQL 16.5 (identity binding, privilege separation, eligibility, revocation and reissue on both host roles,
Themis integrity hold and authorised recovery, registration and currency loss), `TargetRevisionStoreLiveIT` 6/6,
`PostgresHaFailoverLiveIT` 4/4. Qualification: Satellite distribution used an in-process implementation of the Themis
control-channel contract, not JGroups Themis Central; HTTP routes were not run against the live Satellite. The
concept split and the per-process embedding under condition 8 are raised for Solution Architect review. Launchers,
deployment, multi-process, Python participant, Echo cluster and System cases remain NOT EXECUTED.

**Candidate 002 application of the information-type and recovery direction (JDK 21, recorded facts, not acceptance)** ·
[Task](../../evidence/software-0.0.2/001/before/ai-agent-tasks/unresolved-bl-0013-candidate-002-information-types-and-recovery-direction-task.md) ·
[Report](../../evidence/software-0.0.2/001/after/ai-agent-reports/20261214T050314Z-bl-0013-candidate-002-information-types-and-recovery-report.md).
The Task records the Solution Architect direction: the information-type separation is accepted with conditions,
and a resolved Themis integrity failure restores automatically from evidence. It is preserved verbatim; no
disposition row is added here.

*Information types.* Four Kybernetes-owned concepts carry the 13 unchanged contexts, using the governed Themis
ACCESS/CHANGE functions. The inert `SYSTEM_HALT_REPORT` returns to `OperationalState`+CHANGE, so no Role can be
authorised for it. `kybernetes/README.md` documents the correspondence and a wildcard-free reference policy.
`KybernetesPolicyCorrespondenceTest` adjudicates all 13 contexts for four Roles with the real Themis validator and
adjudicator.

*Recovery.* `ThemisIntegrityRestorationEvidence` (an epoch-bound, post-restriction Themis heartbeat) and
`CompositeRecoveryVerifier` feed the single clearance path, `ControlStateRecoveryMonitor`. It clears automatically
at the verified epoch. Operator `reassess` uses the same verifier and cannot bypass it. The Agent integrity latch now
clears on Central-verified recovery.

*Verification.* Focused 16-module reactor PASS, 853 tests. Live PASS 15/15: `HostLocalThemisAuthorisationLiveIT` 5/5
now demonstrates hold, refused reassessment without evidence, and automatic clearance after Themis heartbeats
return; `TargetRevisionStoreLiveIT` 6/6; `PostgresHaFailoverLiveIT` 4/4.

*Raised for review, not acted on.*

1. Incorporating the concepts into the governed `themis-foundation-vocabulary.json`, following the Echo precedent,
   would be a Themis vocabulary change.
2. Themis Central's `ProcessingPermissionSource` in a Kybernetes-governed deployment must follow essential
   permission, so that automatic recovery cannot deadlock.
3. Themis exposes no per-cause resolution signal. This is qualified in the Report §2.

Launchers, deployment, multi-process, Python participant, Echo cluster, Kleio port and System cases remain NOT
EXECUTED.

<a id="dr-8"></a>
## DR-8 — Themis vocabulary, essential processing and cause-specific recovery

**Solution Architect disposition · Accepted with conditions.** The [issued decision](../../evidence/software-0.0.2/001/before/ai-agent-tasks/20261214T050839Z-bl-0013-dr-8-disposition.md)
addresses the three issues Junie raised above and in the [Candidate 002 Report](../../evidence/software-0.0.2/001/after/ai-agent-reports/20261214T050314Z-bl-0013-candidate-002-information-types-and-recovery-report.md)
§§1–4. It applies the existing [Themis authorisation](../../../continuum/application/application-component/899d34ec491948b68aad09e507dea6d1.md#foundational-infrastructure-authorisation)
and [Kybernetes control and recovery](../../../continuum/strategy/capability/ab05af1086b44ee3a866ff1beff76a5a.md#kybernetes-halt-and-recovery)
contracts. Architecture 1.1.42 remains unchanged. No new Policy Decision Point, global consensus or persistence
service, or competing audit mechanism is authorised. Return any architectural conflict to the Solution Architect.

**Candidate 002 remains pending.** Junie retains implementation and verification. Prior test results describe
the earlier behaviour. All outstanding gates, including DR-4, remain open. Recording these decisions confers
no software acceptance.

### DR-8.1 — Kybernetes authorisation vocabulary

**Accepted.** Extend the release-governed Themis vocabulary through its existing registration mechanism.
This specific authorisation extends the scope of DR-5 and DR-7 only for registration of four independently
authorisable information types reported by Junie.

- Agent participation — `KybernetesAgentParticipation`
- Global control — `KybernetesGlobalControl`
- Target administration — `KybernetesOperationalTarget`
- State reads — `KybernetesOperationalState`

Preserve existing vocabulary identifiers, meanings and compatibility, all 13 operation contexts and their
semantics, and the governed `ACCESS` and `CHANGE` actions. Keep `SYSTEM_HALT_REPORT` inert and unauthorisable.
No new permissions, implicit grants, wildcards or alternative authorisation mechanisms are permitted.

**Still due** · Register the types and verify compatibility and correspondence across the governed vocabulary,
all contexts, reference policies and effective Themis decisions, including denials and privilege separation.

### DR-8.2 — Essential processing during operational restrictions

**Accepted with qualifications.** During both `HOLD_GLOBAL` and `SYSTEM_HALT`, Themis Central must retain
the essential policy, Passport, heartbeat, integrity and recovery operations needed to diagnose, control
and recover Harmonia. Identify each applicable operation explicitly and bound it by identity, function and
scope under the existing essential-service provisions. Recovery must remain possible without first granting
ordinary processing permission.

Kybernetes enforces restrictions at the host. Ordinary clinical, business and application processing remains
prohibited while the restriction applies. Themis denials, revocations and known security restrictions take
precedence. Essential permission supplies no general bypass or unrestricted processing authority.

**Still due** · Apply and verify these limits under each restriction. Demonstrate that essential control,
diagnostics and recovery remain functional without PostgreSQL while hosts continue to reject ordinary work
and enforce security restrictions.

### DR-8.3 — Cause-specific evidence for automatic recovery

**Accepted — Candidate 002 correction required.** A fresh signed Themis heartbeat establishes current
authenticated participation. Junie's reported clearance after heartbeat restoration does not establish
that mandatory revocation audit capture recovered. A heartbeat alone cannot clear a hold for that or any
other unresolved cause.

Retain enough attribution for each authoritative Themis-triggered hold to identify its cause. Require
current, qualified evidence that the specific condition has resolved, corresponding to the original failure
and authoritative control decision. That correspondence must remain valid across concurrent control changes
and recovery attempts. Reject stale, partial, conflicting or unrelated evidence. Operator reassessment may
initiate verification but cannot bypass it. Clearance must be automatic once recovery is verified and all
applicable conditions are met. Each host must obtain fresh processing permission before resuming ordinary work.

**Still due** · Correct and verify clearance, including persistent audit failure despite live heartbeats,
invalid evidence, concurrent changes, operator reassessment, automatic verified restoration and fresh host
permission. Junie reports no per-cause resolution signal. If existing Themis interfaces cannot establish
the required evidence, Junie must identify the precise missing contract for Solution Architect consideration.
Do not weaken the evidence requirement or create a competing authority.

**Candidate 002 DR-8 application (JDK 21, recorded facts, not acceptance)** ·
[Task](../../evidence/software-0.0.2/001/before/ai-agent-tasks/unresolved-bl-0013-candidate-002-dr-8-implementation-task.md) ·
[Report](../../evidence/software-0.0.2/001/after/ai-agent-reports/20261214T054539Z-bl-0013-candidate-002-dr-8-implementation-report.md).
The DR-8 dispositions above are unchanged.

*DR-8.1.* The four types and 13 contexts are registered in `themis-foundation-vocabulary.json` through its
existing mechanism. Release `software-0.0.2` follows the Echo precedent, and the generator now requires the new
keys. No existing identifier, policy item or Role changed. The default policy grants no Kybernetes item, and
`SYSTEM_HALT_REPORT` stays inert. Hosts refuse to compose on any divergence from the governed definitions.

*DR-8.3.* Each hold now records an attributable cause, and every new or re-asserted cause advances the epoch.
A verified clear resolves its causes atomically.

- Repository-integrity causes clear only with a fresh heartbeat plus complete, non-contradictory Themis Central
  Readiness facts requested after the cause.
- Audit-capture and unrecognised causes never clear automatically.
- An unattributed HOLD_GLOBAL never clears automatically.

**Precise missing contract (for Solution Architect consideration).** No existing Themis or Kleio interface
evidences that mandatory audit capture has recovered. `MandatoryAuditCapture` offers only
`captureConfirmed(occurrence)`, and `mandatoryAuditCaptureAvailable` means only that the port is installed.

*DR-8.2.*

- Under HOLD_GLOBAL and a durable SYSTEM_HALT, only declared essential providers receive grants, and only of
  ESSENTIAL scope.
- Without PostgreSQL, a designated host keeps ESSENTIAL work only while authenticated halt confirmations arrive
  within the grant bound. CentralEngines re-publish an active halt until verified recovery. Ordinary work stays
  refused, and Themis and integrity restrictions take precedence.
- Themis Central's existing `ProcessingPermissionSource` is supplied from essential permission without a new
  interface. That permission is granted to Themis Central's essential class as a whole.

*Verification.* Focused 16-module reactor PASS, 862 tests. Live PASS 16/16: `HostLocalThemisAuthorisationLiveIT`
6/6 (persistent audit hold despite heartbeats; repository hold with concurrent re-assertion, stale clears rejected,
then automatic clearance), `TargetRevisionStoreLiveIT` 6/6, `PostgresHaFailoverLiveIT` 4/4. Readiness and
essential-service evidence were supplied through their ports in the test.

Launchers, deployment, multi-process, Python participant, Echo cluster, Kleio port and System cases remain NOT
EXECUTED.
