Task-Issued-At: UNRESOLVED

Event source: Original instruction-entry system timestamp unavailable in attributable interaction context; Solution Architect treatment required before closure.

<!-- Copyright (c) 2026 Mark Hunter. SPDX-License-Identifier: GPL-3.0-or-later -->

# BL-0013 architecture reconciliation and implementation-readiness Task

The operative instruction below entered this Codex interaction as the user assignment. The associated boundary is prospective `software-0.0.2/001`, as identified by the submitted revision. The input [BL-0013 revision 000.001][origin] was untracked at discovery and retained in place with SHA-256 `cf5fed0cfdfc04bf7318a05ea1df9f053fbe671fc4ee74341382ca4af30a1cfe`. Branch HEAD was `8b6e8bd5a5bbad0cb5e547e8b2f854694703dff6`.

## Operative instruction

```
# Codex Task — BL-0013 Kybernetes Control Plane Initial Implementation

## 1. Context

Repository: `fhirfactory/harmonia`

Working branch:\
`feature/BL-0013-kybernetes-control-plane-initial-implementation`

Architecture baseline: `1.1.41`

Software increment: `software-0.0.2`

Backlog candidate:

`enterprise-architecture/backlog/BacklogItem-0013-Kybernetes-Control-Plane-Initial-Implementation.v000.001.md`

**Assignment: Architecture reconciliation, backlog review and implementation-readiness assessment.**

Do not commence software implementation.

## 2. Governance

Read and follow:

- `AGENTS.md`
- Architecture Review Praxis
- Software Development Praxis
- Architecture Change Provenance
- Harmonia Software Delivery Roadmap
- Relevant accepted architecture and Continuum elements
- Completed Themis and Echo software HCRLs

The root architecture release and accepted Continuum/HCRLs establish architectural authority.

Historical DRPs are supporting material, not independently authoritative.

The Solution Architect retains architectural and acceptance authority.

Do not stage, commit, push, merge or tag.

## 3. Architecture reconciliation

Examine BL-0013 revision 000.001 against the accepted Kybernetes architecture.

In particular, reconcile:

1. Kybernetes.CentralEngine responsibilities and active/active operation.
2. Kybernetes.Agent responsibilities and host integration.
3. SoftwareComponent registration, identity, lifetime and re-registration.
4. Operational-state semantics and processing permission.
5. Startup, heartbeat, disconnection and recovery.
6. Authoritative PostgreSQL persistence and concurrent state transitions.
7. JGroups communications, membership and security.
8. Themis authorisation and enforcement.
9. Echo Logging essential-service supervision.
10. Global hold, SYSTEM_HALT and automatic restoration.
11. Operational management interfaces.
12. Independence of essential bootstrap and recovery.
13. Operational observation, freshness and uncertainty.

Distinguish:

- Accepted architectural requirements.
- Implementation choices left to engineering.
- Contracts already established by preceding software increments.
- Genuine architectural ambiguities or contradictions.

Do not manufacture architectural decisions to fill implementation details.

## 4. Existing implementation assessment

Inspect the current Maven reactor and existing software.

Identify reusable implementation and integration facilities, particularly from:

- Themis Foundation (`software-0.0.0`).
- Echo Logging (`software-0.0.1`).
- Calliope models and SoftwareComponent references.
- Existing JGroups infrastructure.
- Existing PostgreSQL HA integration.
- Existing Jakarta EE/CDI facilities.
- Existing test harnesses and deployment infrastructure.

Confirm the actual state of `software/v0.0.1` and its correspondence with the accepted Echo candidate.

Identify what can be reused without modifying established component ownership or introducing unnecessary dependencies.

Do not assume that source-code presence establishes an accepted, functioning integration.

## 5. BL-0013 review

Review the candidate backlog against the established repository backlog conventions.

Assess:

- Scope completeness.
- Architectural correspondence.
- Component responsibility allocation.
- External interface contracts.
- Security and operational invariants.
- Failure and recovery obligations.
- Acceptance criteria.
- Explicit exclusions and deferred capabilities.
- Dependencies on preceding implementation increments.

Ensure `software-0.0.2` delivers a functioning operational control plane.

Do not expand the increment into:

- Publication/subscription mapping (`software-0.0.5`).
- Kleio implementation.
- Ponos/Petasos business processing.
- Advanced topology analysis.
- RETE-style diagnosis.
- Service-deliverability inference.
- Production-scale observability infrastructure.

Preserve the distinction between the live SoftwareComponent registry and the deferred publication/subscription map.

## 6. Architectural attention points

Pay particular attention to four areas.

### A. Distributed authority

Verify that the backlog requires coherent, authoritative state transitions across active/active CentralEngine instances.

An unconfirmed PostgreSQL transaction must not establish an effective state change.

Recovery must reconcile uncertain outcomes.

### B. Effective processing permission

Receiving a control message is not equivalent to enforcing it.

Verify that the required contracts distinguish:

- Observed component status.
- Authoritative operational state.
- Permission to process.
- Actual enforcement by the managed component.

### C. Essential-service availability

Kybernetes must distinguish:

- Component failure.
- Local disconnection.
- Degraded logical service.
- Confirmed logical-service unavailability.
- System-wide halt.

Heartbeat timeout establishes component disconnection.

It must not independently establish global service failure.

### D. Bootstrap and recovery independence

Kybernetes must retain sufficient functionality to supervise and restore essential services while normal processing is held.

Ensure no circular dependency is introduced between Kybernetes, Themis, Echo or PostgreSQL.

## 7. Test Plan preparation

Assess the proposed 12 acceptance criteria.

Identify the required verification scenarios and recommend a governed Test Plan structure with stable test identifiers.

Include:

- Component tests.
- Multi-process integration tests.
- Live PostgreSQL HA verification.
- Live JGroups verification.
- Themis integration.
- Echo integration.
- Concurrent state changes.
- Failure, partition and restart.
- System halt and automatic recovery.
- Security, authority and privacy enforcement.

Distinguish live integrated verification from controlled fixtures.

Do not claim that a simulated dependency proves an integrated operational contract.

The Test Plan must be ready for Solution Architect review before Junie receives an implementation assignment.

## 8. Deliverables

Produce:

**A. Architecture Reconciliation Report**

Identify accepted contracts, their source references, implementation implications and any discrepancies.

**B. Existing Implementation Inventory**

Identify reusable modules, contracts, infrastructure and test facilities.

**C. BL-0013 Review**

Provide a specific recommendation:

- ACCEPT candidate;
- ACCEPT subject to identified corrections; or
- REJECT with reasons.

Where corrections are required, prepare a successor BL-0013 revision 000.002 for review, preserving the original revision.

Do not silently alter architectural requirements.

**D. Implementation Readiness Assessment**

Identify genuine blockers requiring Solution Architect decisions.

Avoid escalating ordinary engineering choices.

**E. Test Plan Candidate**

Prepare the initial governed Test Plan for independent review.

**F. Proposed Junie Assignment**

Prepare, but do not execute, an implementation assignment covering:

- Architectural contracts.
- Component responsibilities.
- Required outcomes.
- Acceptance criteria.
- Verification obligations.
- Scope exclusions.

Leave internal implementation decisions to Junie unless an accepted architectural contract constrains them.

## 9. Repository permissions

You may create or modify the necessary backlog successor, review reports and Test Plan candidate within the existing working tree.

Preserve predecessor documents and original evidence.

Do not modify accepted architecture, existing software or implementation modules.

Do not create a software acceptance HCRL prematurely.

Do not stage, commit, push, merge or tag.

Report all changed and newly created files.

## 10. Completion

Return a concise summary containing:

1. Architecture reconciliation outcome.
2. Existing implementation findings.
3. BL-0013 disposition recommendation.
4. Genuine architectural blockers, if any.
5. Proposed Test Plan scope.
6. Proposed implementation boundaries.
7. Files created or modified.
8. Recommended next action.

**Stop for Solution Architect review.**

### Governing principle

Kybernetes establishes operational control.

Themis authorises it.

Echo records diagnostics.

Kleio retains audit evidence.

Managed components enforce the applicable operational controls.

**KISS. Build the software, not another architecture framework.**
```

[origin]: ../../../../../../backlog/BacklogItem-0013-Kybernetes-Control-Plane-Initial-Implementation.v000.001.md
