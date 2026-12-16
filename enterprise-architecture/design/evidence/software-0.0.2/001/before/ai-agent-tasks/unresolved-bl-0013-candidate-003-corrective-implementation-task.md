Task-Issued-At: UNRESOLVED

Event source: The operative issue entered this agent interaction. The available user-supplied time context was “2026-12-16 09:30” local, without a timezone or an attributable system timestamp for the instruction-entry event. It is not used to reconstruct Task-Issued-At.

Filename qualification: UNRESOLVED. The filename prefix is intentionally unresolved; no sortable UTC event time is inferred.

<!-- Copyright (c) 2026 Mark Hunter. SPDX-License-Identifier: GPL-3.0-or-later -->

# BL-0013 — Candidate 003 Corrective Implementation and Completion

**Target:** `software-0.0.2/001`  
**Backlog Item:** BL-0013 revision `000.004`  
**Test Plan:** `kybernetes-test-plan.v000.003`  
**Architecture:** `1.1.42`  
**Authoritative pending HCRL:** `enterprise-architecture/design/review/software-0.0.2/hcrl-software-0.0.2-001.pending.md`  
**Committed engineering checkpoint:** `137d79165f98539beee44b5faa6906d692894158`  
**Branch named by the assignment:** `feature/BL-0013-kybernetes-control-plane-initial-implementation`

## Issuance and execution authority

The Solution Architect accepted Codex's recommendation to request changes to Candidate 002. Candidate 002 is not accepted; retain it and its supporting evidence as historical engineering artefacts. Proceed with Candidate 003, intended as a complete, independently verifiable acceptance candidate within the existing software increment. Preserve Architecture `1.1.42`, BL-0013, Test Plan 000.003, DR-1 through DR-8, the Git index, existing staged/unstaged DesignNote changes, all prior candidate evidence, and the pending HCRL. Do not stage, commit, push, tag, merge, switch branches, close the HCRL, declare software acceptance, or implement production Kleio or software-0.0.3 obligations.

Load and comply with repository `AGENTS.md`, `.junie` instructions, Software Development Praxis, Implementation Guide, applicable architecture/subsystem contracts, existing Candidate 002 implementation assignments, and accepted HCRL dispositions. The principal independent review baseline is the complete report (sections A–H):

`enterprise-architecture/design/evidence/software-0.0.2/001/after/ai-agent-reports/20261215T222639.886998Z-bl-0013-candidate-002-distributed-independent-review.md`

Use its previous-findings closure matrix, acceptance-criteria matrix, findings F1–F11, distributed verification assessment, documentation findings and evidence ledger. The accepted architecture ownership is unchanged: Kybernetes owns operational status, supervision, processing permission, operational restrictions and operational recovery; Themis owns security, authentication, authorisation and security enforcement; Kleio owns AuditEvent capture, acknowledgement and durable audit records; Echo owns diagnostic Logging, delivery, persistence and governed retrieval. The independent review identifies no new architectural ambiguity. Do not create recovery authorities, competing services or protocols to compensate for incomplete implementation. Make ordinary engineering decisions inside the accepted responsibilities; escalate only a genuine authority conflict, missing architectural capability, blocking environmental limitation, or material unresolved risk.

## Assignment-derived work map

### Preserve the engineering foundation

Retain the useful existing Candidate 002 implementation, including Synkrisis reconciliation, Operational-Target-State XML and revision management, PostgreSQL authoritative persistence, disposable CentralEngine caches, host processing enforcement, host-local Themis Satellite integration, governed authorisation vocabulary, CentralEngine and Agent launchers, distributed deployment support, Python participant, HTTPS and JGroups integration, functional service-observation infrastructure, and database-independent halt and recovery mechanisms. Correct deficiencies cohesively; do not replace functioning components unnecessarily. Before modifying Candidate 002, preserve sufficient source evidence to identify and reproduce the exact implementation reviewed by Codex. The earlier incomplete candidate patch remains historical evidence and must not be silently replaced or rewritten.

### Mandatory corrective findings

Address every applicable independent-review finding F1–F11.

- **F1 — Cause-specific audit recovery.** The operational evidence model and its production use must prevent unrelated successful audit work from establishing recovery. Preserve the original failure, affected operational capability/scope, control decision applicable when observation began, functional outcome actually observed and current recovery decision. Evidence labels alone do not prove restoration. Unrelated success, delayed observations, concurrent reassertion, failed captures, missing outcomes and conflicting evidence cannot clear early. Shared observations must genuinely restore their common failure domain. Kybernetes determines operational recovery; Kleio alone acknowledges individual AuditEvent capture; do not implement production Kleio prematurely.
- **F2 — Sustained halt and distributed clearance.** Confirm and clear `SYSTEM_HALT` without database dependency. Reachable hosts retain bounded essential processing during a sustained valid halt; retransmitted aged directives are not fresh confirmation. Preserve replay protection, freshness and restriction precedence across Central/Agent restart, late participation, competing decisions, missed restrictions/clearance, failed publication, isolation/rejoin and subsequent activation. Ordinary work remains inhibited; loss of valid essential authority stops work. Automatic clearance and fresh host permission must complete without deadlock.
- **F3 — Themis essential processing.** Bind Themis Central operations to Kybernetes host permission in production. Distinguish essential recovery from normal work at the enforcement boundary. Demonstrate which operations remain available under `HOLD_GLOBAL` and `SYSTEM_HALT`, including database unavailability. Deny unsafe repository-dependent actions, nonessential work, revoked authority and expired permission. Essential permission is not a general bypass and cannot depend circularly on normal permission.
- **F4 — Participant decision ordering.** Correct Java and Python participants so restrictions/withdrawals cannot be superseded by delayed or replayed positives; expired candidate grants, rejected grants and authoritative withdrawal remain distinct; genuinely fresh decisions can restore permission; request sequence is not authoritative ordering; endpoint/source/scope/incarnation bind correctly; status, capabilities, grant scope and intervals agree; security restrictions clear only on relevant evidence; isolation is authority-bounded; re-registration/rejoin retains unresolved restrictions. Python must exercise a local PEP and lifecycle, not merely parse/display. Preserve the 16-field HTTP response; do not add a seventeenth field.
- **F5 — Supersession and coherent startup.** Positive grants reflect current authoritative state. Superseded target revisions or expired mandatory observations do not produce fresh grants. Restart of one Central does not independently recreate `STARTING` eligibility inconsistent with system-wide operation. Preserve accepted ingress provisions and admission/durability dependencies. Verify concurrent activation, delayed notices, capability expiry and Central restart.
- **F6 — Registration and full control-plane outage.** Distinguish live registration continuity from historical presence after all Centrals are lost. Persisted registration/observation cannot prove fresh presence. Replacement processes do not inherit authority across incarnations. Verify short total outages, expired registration, concurrent same-identity registration, restart under restrictions, old-incarnation messages, and fresh registration/eligibility after recovery.
- **F7 — PostgreSQL HA and pair-loss qualification.** Unknown connection failures are not member loss; shared credential/configuration/connectivity failure cannot prove pair loss. Preserve confirmed availability/unavailability, insufficient/conflicting evidence, degraded survivor capacity and established HA-pair loss. Writer eligibility uses current authoritative evidence; process-local history is not the sole former-primary fence. Verify exclusive writer authority across promotion, partition, observer expiry/restart, durable outcomes and absence of old-primary writes.
- **F8 — Functional supervision and AC-7.** Supervise required services through actual functionality, not connectivity, heartbeat, probe, static configuration or accepted submission alone. Demonstrate Echo synchronous delivery, asynchronous admission and delivery, committed Log-Persistence, Kybernetes authoritative control/participant communication, applicable audit capture and required application capabilities. Preserve conflicting evidence until resolved; stale/conflicting repeats cannot restore positive assessment. Distinguish individual failure, survivors, degraded, logical loss and unknown; integrate outcomes into Synkrisis, operational status, permission and recovery. The runnable deployment must demonstrate a satisfied target and actual normal work eligibility.
- **F9 — Operational handoff and mesh capabilities.** Complete standalone cross-process delivery of operational Themis failure signals to Kybernetes with source, scope, cause, applicability and delivery result. Failed handoff remains observable/recoverable; local withholding alone is not global restriction. Complete accepted native Java and HTTP CP-Mesh operations: registration, heartbeat, observation, re-registration, state, permission, actual enforcement outcomes and shutdown. Membership/authentication alone is not operation authority. HTTPS plus JGroups notices is not a substitute where native Java mesh capability is required.
- **F10 — Logging, observability and lifecycle.** Integrate Echo's existing Logging facilities throughout operationally significant Kybernetes code. Provide bounded PHI-safe diagnostics for lifecycle, restrictions, decisions, communication/refresh failure, observations, withdrawal, degradation, failed clearance and recovery. Preserve independent Local-Logger output when distributed logging is unavailable/blocked; do not swallow significant errors. Reuse Echo retrieval. Correct freshness/status metrics. Verify least privilege, persistence separation, PHI exclusion and denial. Address bounded HTTP response consumption/cancellation, degraded startup and deployment isolation.
- **F11 — Candidate/source correspondence and System evidence.** Produce reproducible Candidate 003 source, exact patch/files and correspondence evidence bound to that source. Retain raw execution logs, not aggregate claims or mixed output directories. Preserve previous records and historic evidence limitations.

### Verification obligations

Address all 15 acceptance criteria in the complete review section C and every applicable case/vector in Kybernetes Test Plan 000.003. Specifically:

1. Extend distributed processing proof through actual target activation, mandatory obligations, normal grant, independently observable work on multiple hosts, permission withdrawal/cessation, bounded isolated continuation, hold/halt enforcement, verified recovery and actual resumed work. Notices, grants, queue entries, callbacks and participant status alone are insufficient.
2. Exercise two active Centrals, multiple Agents, Java and Python participants, concurrent target activation/rollback, mandatory capability loss/restoration, evidence expiry/conflict, Central failure/full outage, isolation/restart/rejoin, standby promotion, former-primary fencing, both lost-commit outcomes, pair loss, database-independent halt, sustained essential work, missed decisions, Themis integrity failure/signal delivery and automatic verified recovery. Record recipients whose application remains unknown.
3. Complete `SERVICE-0001` vectors and actual service impairment/survivor/logical loss/recovery, including positive and negative outcomes. Do not use manual healthy status as functional evidence.
4. Execute predecessor obligations `THEMIS-RECOV-0004` and `LOGGING-SYSTEM-0002` against their authoritative plans and predecessor HCRL: live Satellites, clustered Log-Centrals, both Logging paths, committed persistence, impairment, partition and rejoin. Preserve existing qualifications and authorised future points. Production Kleio and explicit `software-0.0.3` work are out of scope. Do not invent new deferrals.
5. Run supported Java 21 solution-wide regression, live integration, conformance and System suites, plus Python tests. For each execution retain exact command, candidate identity, environment/configuration/topology, start/completion evidence, raw logs/reports, tests executed, failures/errors/skips/timeouts, Test Plan mapping and evidence limits. Count distinct executions once; a unit test does not prove a deployed System obligation.

### Documentation and maintainability

The Candidate 002 documentation checkpoint is accepted and closed; documentation remains a continuing obligation. Correct inaccuracies identified in independent-review section F, including obsolete descriptions of HTTP incompatibility, absent Python, unwired recovery, audit authority, restricted essential work, halt freshness, decision ordering, retries/failures, deployment/isolation, Themis privilege versus Kybernetes permission, and provisioning versus runtime validation. Maintain newcomer-quality Javadocs for significant code. Resolve class-length exceptions for `HostProcessingGate`, `JdbcCurrentStateStore` and `JdbcTargetRevisionStore` using cohesive decomposition, not artificial abstractions; any necessary residual exception requires an explicit precise rationale for Solution Architect treatment.

### Candidate 003 evidence and terminal boundary

Within the existing HCRL iteration produce the formal Task, Implementation Report, Test Report, complete patch/source correspondence, logs/results, AC traceability and factual pending-HCRL evidence. The final report contains an F1–F11 disposition matrix; AC-1–15 status; case-by-case Test Plan coverage; DR-1–DR-8 obligations; predecessor System results; documentation/maintainability status; exact source correspondence; and remaining limitations. Preserve reports, patches, historical evidence and unresolved timestamp qualifications. Do not close the HCRL, declare software acceptance, or exercise commit/push/tag/merge/branch authority.

## User-directed execution plan (derived scope index)

The user directed this plan as the implementation source of truth:

> **Goal.** Produce Candidate 003: preserve exact Candidate 002 sources, correct confirmed defects behind F1, F2, F4, F7, F8 and F10, correct README/Javadoc inaccuracies from review §F, run Java 21 regression and Python tests with retained raw logs, and produce Task, Implementation and Test Reports plus exact patch/SHA-256 manifest. Each AC-1–15 and F1–F11 receives a truthful status. Mandatory incomplete obligations are explicitly unsatisfied, not passed or deferred.
>
> **Scope.** In: `kybernetes-agent`, `kybernetes-central`, Python participant, `kybernetes/README.md`, and evidence under `design/evidence/software-0.0.2/001`. Out: production Kleio, software-0.0.3, HCRL disposition changes, index/commit/branch operations, and historical DesignNote/evidence edits.
>
> **Preservation first.** Save the tracked diff against `137d79165f98539beee44b5faa6906d692894158`, include new files using `--no-index`, retain a SHA-256 manifest, and reproduce review fingerprint `d91906fb…`.
>
> **F2.** Republish a freshly dated `SYSTEM_HALT` confirmation frame with the same halt epoch and `issuedAt=now`; accept only a strictly later issue time inside the bound; keep aged duplicates rejected. Do not drop a pending clear until the incoming halt is accepted.
>
> **F7.** Only SQLState class `08` qualifies as established member communication loss. Credential/configuration/unknown failures are cause-unknown and excluded from qualified unavailability. Recheck evidence age when opening a writer.
>
> **F8.** Preserve equal-time evidence conflicts as conflict markers until strictly newer evidence arrives; async `PENDING` is admission only, not delivery.
>
> **F4.** Record a negative fence when a grant is expired or rejected at the authority tuple so an older in-time grant cannot pass. In Python, compare authority tuples, preserve withdrawal, re-register after rejection, cap server validity with a local heartbeat bound, and enforce/count actual local admitted work.
>
> **F1.** Sample decision epoch/start before capture; reject a label if epoch changes during capture. Missing/thrown capture produces no positive evidence.
>
> **F10.** Bound HTTP body consumption by an overall deadline and cancellation; log swallowed exceptions using existing safe `System.Logger`/Local-Logger patterns.
>
> **Documentation/tests.** Correct obsolete README statements; add focused regressions for the above. Resolve class-length issues cohesively; where not justified, report exact rationale. Run `JAVA_HOME=jdk21 mvn -B test`, targeted Kybernetes live tests where feasible, and Python unit tests. Retain raw logs in `after/`. Do not stage files. Full distributed System campaigns and F3/F5/F6/F9 are large; attempt feasible work and report each unsatisfied obligation without claiming pass.

## User-approved execution plan (verbatim)

The following assistant-proposed plan was explicitly adopted by the user with the instruction “IMPLEMENT FROM CREATE_PLAN” and is retained as operative sequencing direction:

### Goal

Produce Candidate 003: preserve exact Candidate 002 sources, correct the confirmed code-level defects behind F1, F2, F4, F7, F8 and F10, correct the README and Javadoc inaccuracies from review §F, run Java 21 regression and the Python tests with raw retained logs, and produce Task, Implementation and Test Reports plus an exact patch with a SHA-256 manifest. Each AC-1–15 and F1–F11 item gets a truthful status. Any mandatory obligation not completed is stated explicitly as unsatisfied, not as passed or deferred.

### Scope

- in: `kybernetes-agent`, `kybernetes-central`, Python participant, `kybernetes/README.md`, evidence under `design/evidence/software-0.0.2/001`.
- out: production Kleio; software-0.0.3; changes to HCRL disposition, index, commit or branch; edits to existing DesignNotes or historical evidence.

### Touch points

- Preservation (first): `after/<ts>-bl-0013-candidate-002-reviewed-source.patch` (`git diff` of tracked files against `137d7916`, plus new files via `--no-index`) and a `.sha256` manifest. Must reproduce review fingerprint `d91906fb…`.
- F2 central/halt/`DatabaseIndependentHaltCoordinator`: republish a freshly dated confirmation frame carrying the same halt epoch (`issuedAt=now`) during sustained halt. agent/control/`SystemHaltLatch.confirm`: accepts a strictly later `issuedAt` within the bound, so a fresh confirmation works and an aged duplicate is still rejected. Fix comments. `KybernetesAgent`: do not drop a pending clear before the incoming halt is accepted.
- F7 central/halt/`PostgresMemberProbe` and `DatabaseMemberEvidence`: separate acquisition failures. Only a connect/communication failure (SQLState class `08`) counts as established unreachability. Auth, configuration and other failures (`28xxx`, `3D000`, null) become cause-unknown and are excluded from `qualifiedUnavailable`. `PostgresTimelineFence`: recheck evidence age when a writer is opened.
- F8 central/service/`EssentialServiceEvidenceRegistry`: retain an equal-time conflict as a conflict marker; only strictly newer evidence replaces it, and repeating the first sample cannot reinstate it. `KybernetesEchoOperationalObserver`: async `PENDING` is admission only, not delivered function.
- F4 agent `HostProcessingGate` / `KybernetesHttpStateResponseDecoder`: record a negative fence on expired or rejected outcomes at the authority tuple, so an older in-time grant at the same tuple cannot pass. Python participant: track the authority tuple (control/state epoch) and withdrawal, refuse older positive documents after a restriction, re-register on rejection instead of exiting, cap server validity with a local heartbeat bound, and add a processing PEP (`admit_operation`) with a work counter.
- F1 agent/`AuditCaptureOutcomeObserver`: sample decision epoch and start time before the capture and reject the label if the epoch changed during capture; a missing or thrown outcome yields no positive evidence.
- F10 agent/mesh/`KybernetesHttpStateClient`: bounded body read with an overall deadline. Log the swallowed exceptions in `KybernetesAgent` and Engine through the existing Local-Logger/`System.Logger` pattern (check what the module uses).
- Docs: `kybernetes/README.md` sections listed in review §F; Javadoc on changed classes.

### Tests

- existing: `HostProcessingGateTest`, `KybernetesAgentTest`, `DatabaseIndependentHaltCoordinatorTest`, `EssentialServiceEvidenceRegistryTest`, `AuditCaptureOutcomeObserverTest`, `KybernetesHttpStateClientTest`, `test_kybernetes_participant.py`, PairLossQualifier tests.
- add: sustained-halt fresh confirmation keeps essential continuation and an aged duplicate is rejected; common-mode credential failure gives no pair loss; equal-time conflict retained and not reinstated; expired grant at the same tuple not re-admitted after a later stale grant; epoch change during audit capture is rejected; Python stale-positive-after-hold refused, re-register on rejection, PEP blocks work without a grant.
- run: `JAVA_HOME=jdk21 mvn -B test` (solution-wide), selected Kybernetes LiveITs if time allows, Python unittest. Logs go to evidence `after/`.

### Corner cases and risks

- The full distributed System campaign (`THEMIS-RECOV-0004`, `LOGGING-SYSTEM-0002`, promotion, fault campaign) and F3/F5/F6/F9 native-mesh parity are large. I'll attempt what is feasible and report anything not executed as UNSATISFIED/not executed for Solution Architect disposition, with no claimed pass.
- Class-length: `HostProcessingGate` etc. may grow; extract cohesive helpers where touched, otherwise report.

## Applicable repository sources and boundaries

- Read and applied `AGENTS.md`, current `.junie` instructions, `enterprise-architecture/governance/software-development-praxis.md`, `architecture-change-provenance.md`, architecture axioms and review praxis, and the Implementation Guide.
- Governing source of work specification: `enterprise-architecture/backlog/BacklogItem-0013-Kybernetes-Control-Plane-Initial-Implementation.v000.004.md`.
- Governing candidate verification plan: `enterprise-architecture/testing/plans/kybernetes-test-plan.v000.003.md` (candidate standing unchanged).
- Accepted software dispositions: pending HCRL `software-0.0.2/001`, DR-1 through DR-8; no disposition is added by this Task.
- Independent corrective baseline: the full Candidate 002 distributed independent review linked above (sections A–H).

## Initial state and implementation scope

The assignment identified branch `feature/BL-0013-kybernetes-control-plane-initial-implementation`, checkpoint `137d79165f98539beee44b5faa6906d692894158`, Architecture `1.1.42`, and software increment `software-0.0.2`. The current Git index contains pre-existing staged DesignNote work outside this assignment. The task explicitly preserves that index/content and all historical candidate artefacts; no staging, commit, push, tag, merge, branch switch, HCRL closure or software acceptance is authorized.

## Verbatim source issue description

The following is the operative user-issued issue description reproduced for provenance. Repository governance and the exact reviewed sources cited above remain authoritative; this transcription does not create acceptance or additional architectural authority.

### Issue Task

```text
# BL-0013 — Candidate 003 Corrective Implementation and Completion

## 1. Solution Architect Direction

The Solution Architect accepts Codex's recommendation to request changes to Candidate 002.

**Candidate 002 is not accepted. Retain it and its supporting evidence as historical engineering artefacts.**

Proceed with Candidate 003, addressing all outstanding implementation, integration, documentation and verification obligations.

The objective is to complete BL-0013 within the existing software increment.

**Candidate 003 is intended to be a complete, independently verifiable software acceptance candidate, not another intermediate implementation milestone.**

## 2. Governing Authority

- Repository: `fhirfactory/harmonia`
- Branch: `feature/BL-0013-kybernetes-control-plane-initial-implementation`
- Committed engineering checkpoint: `137d79165f98539beee44b5faa6906d692894158`
- Architecture baseline: `1.1.42`
- Software increment: `software-0.0.2`
- Backlog: `BL-0013 v000.004`
- Test Plan: `kybernetes-test-plan.v000.003`
- Pending HCRL: `software-0.0.2/001`
- Accepted architectural dispositions: DR-1 through DR-8

Read and comply with:

- `AGENTS.md`
- `.junie` instructions
- Software Development Praxis
- Implementation Guide
- Applicable architecture and subsystem contracts
- Existing Candidate 002 implementation assignments
- Accepted HCRL dispositions

The principal independent review authority for this corrective assignment is:

`enterprise-architecture/design/evidence/software-0.0.2/001/after/ai-agent-reports/20261215T222639.886998Z-bl-0013-candidate-002-distributed-independent-review.md`

**Read the entire report, including sections A–H, not merely the executive assessment.**

Use its previous-findings closure matrix, acceptance-criteria matrix, findings F1–F11, distributed verification assessment, documentation findings and evidence ledger as the corrective baseline.

## 3. Architectural Boundaries

The accepted architectural responsibilities remain unchanged.

**Kybernetes owns operational status, supervision, processing permission, operational restrictions and operational recovery.**

**Themis owns security, authentication, authorisation and security enforcement.**

**Kleio owns AuditEvent capture, acknowledgement and durable audit records.**

**Echo owns diagnostic Logging, delivery, persistence and governed retrieval.**

Maintain these ownership boundaries throughout implementation.

The independent review identifies no new architectural ambiguity requiring resolution.

Do not introduce additional recovery authorities, competing services or new architectural protocols merely to compensate for incomplete implementation.

Resolve ordinary engineering problems within your existing implementation authority.

## 4. Preserve the Engineering Foundation

Retain the useful existing Candidate 002 implementation, including:

- Synkrisis reconciliation.
- Operational-Target-State XML and revision management.
- PostgreSQL authoritative persistence.
- Disposable CentralEngine caches.
- Host processing enforcement.
- Host-local Themis Satellite integration.
- Existing governed authorisation vocabulary.
- CentralEngine and Agent launchers.
- Distributed deployment support.
- Python participant.
- Existing HTTPS and JGroups integration.
- Existing functional service-observation infrastructure.
- Database-independent halt and recovery mechanisms.

Correct deficiencies cohesively.

Do not replace functioning components unnecessarily.

Before modifying Candidate 002, preserve sufficient source evidence to identify and reproduce the exact implementation reviewed by Codex.

The earlier incomplete candidate patch must remain preserved as historical evidence. Do not silently replace or rewrite it.

## 5. Mandatory Corrective Outcomes

Address every applicable finding F1–F11 from the independent review.

### F1 — Cause-specific audit recovery

Correct the operational evidence model and its production use so that recovery cannot be established by an unrelated successful audit operation.

Preserve correspondence between:

- The original failure.
- The affected operational capability and scope.
- The control decision applicable when observation began.
- The functional outcome actually observed.
- The current recovery decision.

Evidence labels alone do not demonstrate functional restoration.

Demonstrate that unrelated success, delayed observations, concurrent reassertion, failed captures, missing outcomes and conflicting evidence cannot cause premature clearance.

Where multiple failure causes share a functional recovery observation, establish that the observation genuinely demonstrates restoration of their common failure domain.

Kybernetes determines operational recovery.

Kleio alone acknowledges successful individual AuditEvent capture.

Themis continues enforcing its security and audit obligations.

Do not implement production Kleio prematurely.

### F2 — Sustained halt and distributed clearance

Correct database-independent SYSTEM_HALT confirmation and clearance.

Reachable hosts must be able to retain appropriately bounded essential processing throughout a sustained, valid halt.

Repeated transmission of an aged directive must not be mistaken for current confirmation.

Preserve replay protection, freshness constraints and restriction precedence.

Ensure effective restrictions and applicable recovery decisions survive or are safely reconstructed across:

- CentralEngine restart.
- Agent restart.
- Late participation.
- Competing control decisions.
- Missed directives.
- Missed clearance.
- Failed publication.
- Isolation and rejoin.
- Subsequent target activation.

Demonstrate that ordinary processing remains inhibited and that loss of valid essential authority causes appropriate cessation.

Complete automatic clearance and fresh host permission acquisition without deadlock.

### F3 — Themis essential processing

Complete the actual production binding between Themis Central operations and Kybernetes host processing permission.

Distinguish essential recovery operations from ordinary processing at the appropriate enforcement boundary.

Demonstrate which operations remain available under HOLD_GLOBAL and SYSTEM_HALT, including during database unavailability.

Preserve denial of unsafe repository-dependent operations, nonessential processing, revoked authority and expired permission.

Do not allow essential permission to become a general-purpose bypass.

Do not introduce circular dependencies in which normal processing permission is required to establish recovery eligibility.

### F4 — Participant decision ordering

Correct authority handling across both Java and Python participants.

Ensure that:

- Current restrictions and withdrawals cannot be superseded by delayed or replayed positive decisions.
- Expired candidate grants, rejected grants and authoritative withdrawal remain distinct outcomes.
- A genuinely fresh positive decision can restore permission when appropriate.
- Request sequence ordering is not mistaken for authoritative decision ordering.
- Endpoint identity, decision source, participant scope and incarnation are correctly bound.
- Operational status, required capabilities, grant scope and validity intervals are semantically consistent.
- Security restrictions are cleared only on evidence relevant to those restrictions.
- Isolation remains bounded by the accepted authority.
- Re-registration and rejoin do not discard unresolved restrictions.

The Python participant must demonstrate applicable processing enforcement and lifecycle behaviour, not merely parse and display permission responses.

The 16-field HTTP state-response contract is correct. Do not introduce a seventeenth field.

### F5 — Supersession and coherent startup

Ensure positive processing decisions are based on current authoritative state when published.

A superseded target revision or expired mandatory observation must not produce a fresh positive grant.

Correct startup determination across active CentralEngine peers.

Restart of one CentralEngine must not independently recreate STARTING eligibility inconsistent with the current system-wide operational state.

Preserve the accepted STARTING ingress provisions and their admission, durability and dependency requirements.

Demonstrate correctness through concurrent target activation, delayed notices, mandatory capability expiry and CentralEngine restart.

### F6 — Registration and complete control-plane outage

Distinguish live registration continuity from historical presence following complete loss of the control plane.

Previously persisted registrations and observations must not establish fresh presence merely because their original validity interval has not expired.

Prevent restarted or replacement processes from inheriting inappropriate authority through a previous incarnation.

Demonstrate correct behaviour for:

- Short complete CentralEngine outages.
- Expired registrations.
- Concurrent same-identity registration.
- Agent restart during restrictions.
- Old-incarnation messages.
- Fresh registration and eligibility following recovery.

### F7 — PostgreSQL HA and pair-loss qualification

Correct qualification of authoritative PostgreSQL member availability.

Do not treat an unknown connection failure as established loss of a database member.

In particular, common-mode configuration, credential or connectivity failures across observers must not create false pair-loss confirmation.

Preserve the distinction between:

- Confirmed functional availability.
- Confirmed unavailability.
- Insufficient or conflicting evidence.
- Degraded surviving capacity.
- Established loss of the authoritative HA pair.

Ensure writer eligibility depends on current authoritative evidence at use.

Process-local knowledge of an earlier timeline must not be the sole former-primary fence.

Demonstrate exclusive writer authority across promotion, partition, observer expiry and process restart.

Verify actual durable outcomes and absence of writes through an ineligible former primary.

### F8 — Functional supervision and AC-7

Complete actual functional observation and supervision of required services.

Do not equate connectivity, heartbeat receipt, probe traffic, static configuration or accepted submission with successful service functionality.

Demonstrate relevant operational capabilities, including:

- Echo synchronous delivery.
- Echo asynchronous admission and delivery.
- Committed Log-Persistence.
- Kybernetes authoritative control and effective participant communication.
- Applicable audit-capture functionality.
- Required application capabilities.

Preserve conflicting evidence until appropriately resolved.

Prevent repeated stale or conflicting observations from recreating an unjustified positive assessment.

Distinguish individual failure, functional survivors, degraded service, logical service loss and unknown conditions.

Integrate the qualified outcomes into Synkrisis, operational status, processing permission and recovery.

The runnable deployment must be capable of demonstrating a satisfied target and actual normal processing eligibility.

### F9 — Production operational handoff and mesh capabilities

Complete standalone cross-process delivery of operationally significant Themis failure signals to Kybernetes.

Preserve attributable source identity, affected scope, cause, applicability and delivery outcome.

A failed handoff must remain observable and recoverable; local withholding alone does not establish successful global restriction.

Only Kybernetes determines system-wide operational consequences.

Complete the applicable native Java and HTTP CP-Mesh capabilities required by the accepted architecture.

Demonstrate governed registration, heartbeat, observation, re-registration, operational state, processing permission, actual enforcement outcomes and shutdown.

Channel membership or transport authentication alone must not confer operation-level authority.

Do not substitute HTTPS operations plus JGroups notifications for native Java mesh capabilities where the accepted architecture requires those capabilities.

### F10 — Logging, operational observability and lifecycle

Integrate the existing Echo Logging facilities throughout the operationally significant Kybernetes implementation.

Provide meaningful, bounded, PHI-safe diagnostics for:

- Startup and shutdown.
- Operational restrictions.
- Authority changes and rejected operations.
- Communication and refresh failures.
- Failed observations.
- Permission withdrawal.
- Degradation.
- Failed clearance and recovery.

Preserve independent Local-Logger output when distributed Logging is unavailable or synchronous delivery is blocked.

Do not silently swallow operationally significant exceptions.

Reuse Echo's existing governed retrieval interface.

Correct metrics whose current meaning does not accurately represent evidence freshness or service status.

Demonstrate least-privilege access, appropriate persistence-store separation, PHI exclusion and denied access.

Address the runtime lifecycle findings in the independent report, including bounded HTTP response consumption, cancellation, degraded startup and deployment-scope isolation.

### F11 — Exact candidate correspondence and System evidence

Produce a complete, reproducible Candidate 003 source submission.

Its patch and associated required files must correspond exactly to the implementation being submitted for independent review.

Bind verification evidence to that precise candidate.

Retain attributable raw execution evidence rather than relying on aggregate claims or potentially mixed build-output directories.

Preserve all previous candidate records and identified historical evidence limitations.

## 6. Complete the Mandatory Verification

The independent review's acceptance-criteria matrix in section C and distributed verification assessment in section E define the outstanding verification obligations.

**Address all 15 acceptance criteria and all applicable Test Plan cases.**

Do not treat this assignment's summary as a substitute for the accepted Test Plan or Codex's detailed findings.

### 6.1 Actual distributed processing

The existing distributed test demonstrates useful connectivity and infrastructure integration, but does not establish normal processing enforcement.

Extend the distributed verification to include:

- Activation of an actual Operational-Target-State.
- Satisfaction of its mandatory processing obligations.
- Establishment of normal processing permission.
- Real, independently observable work on multiple hosts.
- Withdrawal of permission and cessation of work.
- Bounded isolated continuation.
- Hold and halt enforcement.
- Fresh permission and actual resumed work following verified recovery.

A grant, queue entry, notice count, callback or participant status message is not sufficient evidence of actual processing.

Use independently observable operation identifiers and resulting effects.

### 6.2 Distributed fault and recovery campaign

Exercise the applicable Test Plan scenarios involving:

- Two active CentralEngines.
- Multiple independent Agents.
- Native Java and Python participation.
- Concurrent target activation and rollback.
- Mandatory capability loss and restoration.
- Evidence expiry and contradictory observations.
- CentralEngine failure and complete outage.
- Participant isolation, restart and rejoin.
- PostgreSQL standby promotion.
- Former-primary fencing.
- Both uncertain commit-response outcomes.
- PostgreSQL HA-pair loss.
- Database-independent SYSTEM_HALT.
- Sustained essential processing.
- Missed restrictions and clearance.
- Themis integrity failure and standalone signal delivery.
- Automatic verified recovery.

Record actual enforcement outcomes, including recipients whose application of a decision remains unknown.

### 6.3 Essential-service verification

Complete the SERVICE-0001 vectors and other applicable operational supervision cases.

Exercise actual service impairment, surviving functionality, complete logical loss and recovery.

Demonstrate both successful and unsuccessful functional outcomes.

Do not replace functional evidence with manually supplied healthy status.

### 6.4 Mandatory predecessor System obligations

Complete:

- `THEMIS-RECOV-0004`
- `LOGGING-SYSTEM-0002`

Use their existing authoritative Test Plans and accepted predecessor HCRL obligations.

In particular, exercise real deployed Themis recovery behaviour, live Satellites, the required clustered Log-Central topology, both Logging delivery paths, committed persistence, impairment, partition and rejoin.

Preserve existing predecessor qualifications and authorised future verification points.

Production Kleio implementation and the explicitly deferred `software-0.0.3` obligations remain outside this increment.

Do not create new deferrals for mandatory current verification.

### 6.5 Regression and retained evidence

Run the applicable supported Java 21 solution-wide regression, live integration, conformance and System suites.

Run and retain the Python participant test results.

Report distinct test executions accurately.

Do not double-count class results, module summaries, retries or overlapping executions.

For each execution, retain:

- Exact command.
- Candidate identity.
- Environment and applicable configuration.
- Relevant topology.
- Start and completion evidence.
- Raw result logs and reports.
- Tests executed.
- Failures, errors, skips and timeouts.
- Applicable Test Plan correspondence.
- Outstanding evidence limitations.

A passing unit test must not be presented as proof of a deployed System obligation.

## 7. Documentation and Maintainability — Mandatory Throughout

The previous documentation checkpoint remains accepted and closed.

However, documentation compliance is a continuing engineering obligation.

Codex has identified new documentation inaccuracies introduced by subsequent implementation changes.

**Correct those inaccuracies as part of Candidate 003.**

Address the complete documentation and maintainability findings in section F of the independent review.

In particular:

- Remove obsolete README descriptions of the earlier HTTP incompatibility, absent Python participant and previously unwired recovery mechanisms.
- Document the actual audit evidence and its authority boundaries.
- Describe restricted essential processing accurately.
- Maintain consistency between halt retransmission, freshness predicates and host enforcement.
- Document decision ordering, mutation sequencing, retries and failure outcomes.
- Document actual deployment scope and isolation.
- Distinguish Themis privileges from Kybernetes processing permission.
- Distinguish provisioning requirements from runtime validation.

Maintain meaningful class, interface and method Javadoc as implementation changes are made.

Document responsibilities, invariants, security boundaries, lifecycle, concurrency assumptions and failure semantics.

**Do not defer documentation until implementation is complete.**

Resolve existing class-length exceptions in accordance with the Implementation Guide, particularly:

- `HostProcessingGate`
- `JdbcCurrentStateStore`
- `JdbcTargetRevisionStore`

Use cohesive engineering decomposition where appropriate.

Do not introduce artificial abstractions merely to satisfy a line-count threshold.

Where a justified exception remains necessary, report the precise rationale for Solution Architect disposition.

## 8. Candidate 003 Evidence and Governance

Follow the established Software Development and Review Praxis.

Produce the required:

- Task record.
- Implementation Report.
- Test Report.
- Complete Candidate 003 patch and source correspondence evidence.
- Test logs and required result artefacts.
- Acceptance-criteria traceability.
- Pending HCRL factual implementation and verification evidence, as required by existing governance.

The final Report must include:

1. A disposition matrix for F1–F11.
2. AC-1 through AC-15 implementation and verification status.
3. Case-by-case Test Plan coverage.
4. Outstanding DR-1 through DR-8 obligations.
5. Predecessor System verification results.
6. Documentation and maintainability compliance.
7. Exact candidate source correspondence.
8. Remaining limitations, if any.

Preserve original reports, patches and unresolved historical timestamp qualifications.

Do not modify historical evidence to make earlier results appear more complete than they were.

## 9. Engineering Autonomy and Escalation

You are authorised to make ordinary engineering decisions necessary to satisfy the accepted architecture and this assignment.

This includes internal data structures, algorithms, class decomposition, runtime composition, evidence representation and test-harness design.

Do not request Solution Architect approval for routine implementation refinements that remain within established responsibilities.

Escalate only:

- A genuine contradiction in authoritative requirements.
- A genuinely missing architectural capability or authority.
- An environmental limitation that prevents required verification despite reasonable engineering efforts.
- A material residual risk that cannot be resolved within the authorised scope.

**Do not stop merely to report another intermediate implementation milestone.**

Proceed through corrective implementation, integration, documentation and verification.

## 10. Constraints

- Preserve architecture `1.1.42`.
- Preserve BL-0013 and Test Plan 000.003.
- Preserve DR-1 through DR-8.
- Do not introduce new architectural responsibilities.
- Do not implement deferred production Kleio functionality.
- Do not expand into later software increments.
- Preserve existing staged and unstaged DesignNote changes.
- Preserve the Git index.
- Preserve all previous candidate evidence.
- Do not stage, commit, push, tag, merge or change branches without explicit authorisation.
- Do not close the HCRL.
- Do not declare software acceptance.

## 11. Completion Gate

Return Candidate 003 for independent review when:

- F1–F11 have been addressed.
- All required implementation capabilities are complete.
- Actual distributed processing and enforcement have been demonstrated.
- Required fault, halt and recovery scenarios have been exercised.
- Mandatory current System obligations have been executed.
- Documentation accurately describes the completed implementation.
- The candidate is reproducible from its declared source evidence.
- Verification evidence corresponds to that exact candidate.
- All acceptance criteria and applicable Test Plan cases have traceable results.

If any mandatory obligation remains unsatisfied, identify it explicitly.

Do not present an incomplete obligation as passed or unilaterally defer it.

**The objective is a functioning, documented, operationally safe and independently verifiable Kybernetes Control Plane.**

Implementation responsibility remains with Junie.

Independent assurance remains with Codex.

Software acceptance remains solely with the Solution Architect.
```