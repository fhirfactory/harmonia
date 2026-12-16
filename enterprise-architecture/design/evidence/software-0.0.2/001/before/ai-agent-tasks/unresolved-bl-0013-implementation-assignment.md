Task-Issued-At: UNRESOLVED

Known time context: 2026-12-13 08:12 local was supplied with the assignment; timezone/offset and seconds were unavailable. This is not treated as the attributable system instruction-entry timestamp.

Event source: Original instruction-entry timestamp was not exposed in attributable system evidence. Preserve the unresolved event and filename prefix for Solution Architect treatment before closure; do not infer a replacement time.

<!-- Copyright (c) 2026 Mark Hunter. SPDX-License-Identifier: GPL-3.0-or-later -->

# Junie implementation assignment — BL-0013 Kybernetes Control Plane

**Issuer** · Solution Architect, as stated in the operative assignment.  
**Repository** · `fhirfactory/harmonia`.  
**Branch** · `feature/BL-0013-kybernetes-control-plane-initial-implementation`.  
**Implementation baseline** · `a8a4436a83f05727d61859a57ed8a4223dc03f69`; verified as current `HEAD`, with a clean working tree.  
**Architecture** · Accepted Architecture `1.1.42`, HCRL `1.1.42/001`.  
**Software target** · `software-0.0.2`; accepted predecessor `software-0.0.1`, Candidate 008 at `34bc7ec5be465b1a8b1bd1c219ac44a8ea9f78fc` (`software/v0.0.1`), confirmed locally and an ancestor of the implementation baseline.  
**Backlog** · BL-0013 revision `000.004`.  
**Test Plan** · Kybernetes Test Plan revision `000.003`; its source-file standing says candidate for independent review. Following the agent's clarification, the Solution Architect explicitly selected **“Accept 000.003”** as the governing plan for this assignment. This is an assignment-specific disposition and does not rewrite the Test Plan file.  
**Assignment source** · Proposed Junie assignment revision `000.003`, explicitly issued by the operative user instruction below.

## Operative instruction

The following is an execution synopsis. The full operative assignment wording is preserved verbatim in the appendix below; the Backlog and Test Plan remain the detailed specifications.

```text
# Junie Implementation Assignment — BL-0013

## 1. Authority and baseline

Repository: fhirfactory/harmonia
Branch: feature/BL-0013-kybernetes-control-plane-initial-implementation
Implementation baseline commit: a8a4436a83f05727d61859a57ed8a4223dc03f69
Architecture: 1.1.42 — Accepted
Software increment: software-0.0.2
Backlog: BL-0013 revision 000.004
Test Plan: Kybernetes Test Plan revision 000.003
Implementation assignment: Revision 000.003

AUTHORISATION GRANTED — Commence implementation of BL-0013.

Implement the accepted Kybernetes Control Plane architecture, including its foundational Synkrisis reconciliation capability. The governing repository artifacts are AGENTS.md; BacklogItem-0013 revision 000.004; Kybernetes Test Plan revision 000.003; the proposed Junie assignment revision 000.003; completed Architecture HCRL 1.1.42/001; Software Development Praxis; and Harmonia Implementation Guide. Verify the implementation baseline and read these documents before substantial implementation. The accepted architecture, backlog and Test Plan govern this assignment.

## 2. Implementation objective

Deliver a functioning, distributed Kybernetes Operational Management System. Kybernetes establishes required operational state, determines actual operational state, reconciles the two and governs the result. Kybernetes.Synkrisis is the foundational reconciliation capability, not an optional analytical subsystem.

Harmonia must not be declared OPERATIONAL without current, authoritative evidence that Current-State satisfies the complete effective Operational-Target-State.

## 3. Engineering checkpoints

Implement and verify the complete BL-0013 scope in one software increment.

CP-1 — State representations and distributed consistency: active/active CentralEngine instances; deployment-local Agents; live SoftwareComponent registration and supervision; qualified Current-State; distributed non-authoritative State-Cache; authoritative PostgreSQL persistence; versioned Operational-Target-State representations; coherent control authority; concurrency, stale observation, PostgreSQL failover and uncertain transaction outcomes.

CP-2 — Synkrisis reconciliation: XML schema and validation; Themis-governed configuration administration; dynamic submission/activation; immutable revision history; authorised rollback as a new revision; automatic reconciliation after target and relevant Current-State changes; overall readiness; identification of missing, unavailable, insufficient or unverified required components. An absent required intermediary Ergon prevents OPERATIONAL; restored capability triggers automatic reassessment. Ingress may operate during STARTING only under its admission/durability contract and does not imply general processing permission. Automatic Pub/Sub, Praxis, Digital Twin and specialised-processing target derivation remains deferred; reconciliation itself is in scope now.

CP-3 — Control, enforcement and recovery: interfaces Kybernetes-JGroups-CP-Mesh, Kybernetes-HTTP-CP-Mesh, Kybernetes-HTTP-OAM-API, Kybernetes-RESTful-Metrics-API, and Kybernetes-RESTful-Logging-API (the latter uses Echo-owned Echo-Log-Access-API without duplication). CP-Mesh logical contracts are equivalent; Java participants use JGroups notifications and representative non-Java participants use HTTP polling. Demonstrate actual host processing-permission enforcement and heartbeat-bound validity for isolated Agents. Implement accepted Themis, Echo, essential-service supervision, global hold, SYSTEM_HALT and verified automatic recovery contracts; exercise failure, partition, rejoin and recovery.

## 4. Engineering autonomy

Choose internal Java structures, concurrency/cache synchronization, transactions, schemas, JEE/CDI integration, lifecycle integration and tests within accepted contracts. Prefer existing Harmonia infrastructure and standard facilities. Do not introduce a distributed cache product merely because State-Cache is distributed. JGroups is preferred; all choices must satisfy accepted consistency/authority requirements. Do not create additional architecture merely to facilitate implementation.

## 5. Verification and evidence

Use the accepted Kybernetes Test Plan revision 000.003. Retain stable test identifiers and traceability to all 15 backlog acceptance criteria. Execute applicable unit/component, multi-process, PostgreSQL HA, JGroups, Themis, Echo, host-enforcement, distributed-consistency, Synkrisis, activation/rollback, System and solution-wide Maven regression checks. Distinguish controlled fixtures from live integration; a mock does not prove an integrated contract. Record exact source correspondence, environment, outcomes, failures and limitations. At each checkpoint report implemented capability, tests and outcomes, defects/qualifications, and architectural conflicts.

## 6. Scope boundaries

Do not implement future roadmap increments: automatic target derivation; software-0.0.5 publication/subscription mapping; Petasos routing/queue management; Ponos execution; Kleio Audit; advanced topology/RETE diagnosis; production-scale observability; broad Python/third-party adapters beyond the required representative HTTP participant. Preserve ownership/security boundaries. Do not modify accepted architecture without escalation.

## 7. Implementation completion

Execute required verification; retain exact implementation/test evidence; prepare the software acceptance candidate under Software Development Praxis and applicable pending software HCRL; disclose limitations and deferred System verification; submit for independent verification and Solution Architect acceptance. Implementation completion is not software acceptance.

## 8. Git authority

Source, tests, configuration, deployment support and required engineering evidence may be modified in the working tree. Do not stage, commit, push, merge, rebase or tag without separate authorisation. Do not alter accepted Architecture 1.1.42.

## Final instruction

Implement BL-0013 against the accepted architecture and Test Plan. Exercise engineering discretion within established component responsibilities and interfaces. Escalate genuine architectural conflicts, not ordinary implementation decisions. KISS. Build the software, not another architecture framework. The objective is a functioning Kybernetes Control Plane whose operational decisions are demonstrably correct under normal operation, failure and recovery. Proceed with implementation.
```

## Accepted execution approach

The Solution Architect explicitly instructed the agent to execute the preceding plan step by step, with its touchpoints and approach as the source of truth, and not to remap the repository or create another plan. The selected implementation boundaries are a root Maven addition and `kybernetes` aggregator with `kybernetes-api`, `kybernetes-agent` and `kybernetes-central`; reuse Calliope identity/topic types, Themis APIs and secured JGroups, PostgreSQL JDBC, and Echo interfaces without taking ownership of their persistence or logging implementations.

The implementation must keep PostgreSQL authoritative and State-Cache disposable/non-authoritative; confirm durable operations before publication; reconcile uncertain transaction outcomes by operation identity; gate permissions on current authoritative target and qualified observations; enforce restrictions at the actual host; validate and reconcile complete declared XML requirements; preserve rollback as a new immutable revision; and keep automatic target-source derivation deferred. Tests should use stable Kybernetes identifiers, distinguish controlled fixtures from live services, and report unexecuted or limited verification precisely.

## Governing sources and constraints

- `AGENTS.md` and the Software Development Praxis govern implementation, review and candidate evidence.
- `enterprise-architecture/backlog/BacklogItem-0013-Kybernetes-Control-Plane-Initial-Implementation.v000.004.md` defines scope, 15 acceptance criteria, ownership and exclusions.
- `enterprise-architecture/testing/plans/kybernetes-test-plan.v000.003.md` defines case/vector IDs and required boundaries. Its accepted-for-this-assignment status derives from the explicit Solution Architect response recorded above; its source bytes and prior standing remain unchanged.
- `enterprise-architecture/design/register/1.1.42/hcrl-1.1.42-001.complete.md` is accepted Architecture authority. Relevant axioms include AX-04, AX-05, AX-06, AX-07, AX-10, AX-14, AX-15, AX-17 and AX-18; this assignment authorises software implementation, not architecture modification.
- `enterprise-architecture/governance/software-development-praxis.md`, `architecture-change-provenance.md`, `architecture-governance.md`, `architecture-review-praxis.md`, and `enterprise-architecture/implementation/Harmonia-Implementation-Guide-Philosophy.md` apply.
- The accepted predecessor and qualification are in `enterprise-architecture/design/register/software-0.0.1/hcrl-software-0.0.1-001.complete.md`; the later exact tag correspondence and ancestry were checked against this baseline.
- No architecture release mutation, Git staging/commit/push/merge/rebase/tag, deployment or software acceptance is authorised by this assignment.

## Provenance qualification

The original interaction-entry system timestamp for this implementation assignment was unavailable. The provided local date/time is retained only at its supplied precision; no offset, seconds or UTC value has been inferred. The filename prefix and `Task-Issued-At` therefore remain explicitly unresolved for Solution Architect treatment before HCRL closure.

## Verbatim operative assignment

```text
# Junie Implementation Assignment — BL-0013

## 1. Authority and baseline

**Repository:** `fhirfactory/harmonia`

**Branch:** `feature/BL-0013-kybernetes-control-plane-initial-implementation`

**Implementation baseline commit:**\
`a8a4436a83f05727d61859a57ed8a4223dc03f69`

**Architecture:** 1.1.42 — Accepted

**Software increment:** `software-0.0.2`

**Backlog:** BL-0013 revision 000.004

**Test Plan:** Kybernetes Test Plan revision 000.003

**Implementation assignment:** Revision 000.003

### Solution Architect authorisation

**AUTHORISATION GRANTED — Commence implementation of BL-0013.**

Implement the accepted Kybernetes Control Plane architecture, including its foundational Synkrisis reconciliation capability.

The governing repository artifacts are:

- `AGENTS.md`
- `enterprise-architecture/backlog/BacklogItem-0013-Kybernetes-Control-Plane-Initial-Implementation.v000.004.md`
- `enterprise-architecture/testing/plans/kybernetes-test-plan.v000.003.md`
- `enterprise-architecture/design/evidence/1.1.42/001/after/bl-0013-proposed-junie-assignment.v000.003.md`
- Completed Architecture HCRL `1.1.42/001`
- Software Development Praxis
- Harmonia Implementation Guide

Verify the implementation baseline and read these documents before commencing substantial implementation.

The accepted architecture, backlog and Test Plan govern the assignment. This instruction does not supersede their detailed contracts.

## 2. Implementation objective

Deliver a functioning, distributed **Kybernetes Operational Management System**.

Kybernetes must establish what Harmonia is required to have operational, determine what is actually operational, reconcile the two and govern the resulting operational state.

**Kybernetes.Synkrisis is the foundational reconciliation capability of the Control Plane.**

It is not an optional analytical subsystem.

The essential operational invariant is:

> Harmonia must not be declared OPERATIONAL without current, authoritative evidence that Current-State satisfies the complete effective Operational-Target-State.

## 3. Engineering checkpoints

Implement and verify the complete BL-0013 scope, using the following checkpoints to organise evidence.

These checkpoints are not separate software releases.

### CP-1 — State representations and distributed consistency

Deliver the foundational distributed runtime:

- Active/active Kybernetes.CentralEngine instances.
- Deployment-local Kybernetes.Agents.
- Live SoftwareComponent registration and supervision.
- Qualified Current-State.
- Distributed CentralEngine State-Cache.
- Authoritative PostgreSQL persistence.
- Versioned Operational-Target-State representations.
- Coherent control authority across CentralEngine instances.

Demonstrate correct operation under concurrent updates, stale observations, PostgreSQL failover and uncertain transaction outcomes.

The State-Cache must not become an independent authoritative persistence repository.

### CP-2 — Synkrisis reconciliation

Implement Kybernetes.Synkrisis.

For this increment, the Administrator supplies Operational-Target-State through XML.

Deliver:

- XML schema and validation.
- Themis-governed configuration administration.
- Dynamic target submission and activation.
- Immutable revision history.
- Authorised rollback as a new revision.
- Automatic reconciliation following target changes and relevant Current-State changes.
- Determination of overall system operational status.
- Identification of missing, unavailable, insufficient or unverified required components.

Demonstrate that a required intermediary Ergon which is absent from Current-State prevents Harmonia from entering `OPERATIONAL`.

Demonstrate that restoring the required capability permits automatic reassessment and, where all conditions are satisfied, restoration of operational readiness.

Demonstrate that ingress may operate during `STARTING` where its admission and durability contracts permit it, without implying general processing permission.

Automatic derivation from Pub/Sub, Praxis, Digital Twin and specialised processing definitions remains deferred.

**Implement the reconciliation capability now. Defer only its future automatic target-derivation sources.**

### CP-3 — Control, enforcement and recovery

Deliver the accepted Kybernetes interfaces:

1. `Kybernetes-JGroups-CP-Mesh`
2. `Kybernetes-HTTP-CP-Mesh`
3. `Kybernetes-HTTP-OAM-API`
4. `Kybernetes-RESTful-Metrics-API`
5. `Kybernetes-RESTful-Logging-API`

The last interface corresponds to the existing Echo-owned `Echo-Log-Access-API`. Do not duplicate Echo's implementation or persistence.

The CP-Mesh interfaces expose equivalent logical control contracts.

Use JGroups notifications for Java components and HTTP polling for representative non-Java participants.

Demonstrate actual host enforcement of processing permission, rather than merely observing status changes.

Preserve heartbeat-bound permission validity for temporarily isolated Agents.

Implement the accepted Themis, Echo, essential-service supervision, global hold, SYSTEM_HALT and verified automatic recovery contracts.

Exercise the accepted failure, partition, rejoin and recovery scenarios.

## 4. Engineering autonomy

You own the internal engineering implementation.

Within accepted contracts, select the appropriate:

- Java class and package structures.
- Concurrency mechanisms.
- Cache synchronisation implementation.
- Transaction mechanisms.
- Database schemas.
- Internal algorithms and data structures.
- Jakarta EE/CDI integration.
- Runtime lifecycle integration.
- Test harnesses and supporting utilities.

Prefer established Harmonia infrastructure and appropriate standard facilities.

Avoid unnecessary frameworks, duplicated infrastructure and speculative abstractions.

Do not introduce a distributed cache product merely because the architecture requires a distributed State-Cache.

JGroups is the preferred existing communication infrastructure, but implementation choices remain subject to the accepted consistency and authority requirements.

Do not create additional architecture merely to facilitate implementation.

## 5. Verification and evidence

Use the accepted Kybernetes Test Plan revision 000.003.

Retain stable test identifiers and traceability to all 15 backlog acceptance criteria.

Execute the applicable:

- Unit and component tests.
- Multi-process integration tests.
- PostgreSQL HA tests.
- JGroups communication and failure tests.
- Themis authorisation tests.
- Echo essential-service integration tests.
- Host processing-permission enforcement tests.
- Distributed state consistency tests.
- Synkrisis reconciliation tests.
- Dynamic activation and rollback tests.
- Applicable System tests.
- Solution-wide Maven regression tests.

Distinguish controlled fixtures from live integrated verification.

Do not claim that a mocked dependency proves an integrated contract.

Record exact source correspondence, execution environment, observed outcomes, failures and limitations.

At each checkpoint, retain a concise engineering report identifying:

1. Implemented capabilities.
2. Test cases executed.
3. Observed outcomes.
4. Outstanding defects or qualifications.
5. Architectural conflicts, if any.

Continue engineering within the accepted assignment unless a genuine architectural decision is required.

## 6. Scope boundaries

Do not implement future roadmap increments.

In particular, defer:

- Automatic Pub/Sub/Praxis/Digital Twin target derivation.
- Kybernetes publication/subscription mapping (`software-0.0.5`).
- Petasos routing and queue management.
- Ponos workflow execution.
- Kleio Audit implementation.
- Advanced topology analysis and RETE-style diagnosis.
- Production-scale observability extensions.
- Broad Python or third-party adapter implementations beyond the required representative HTTP participant.

Preserve existing component ownership and security boundaries.

Do not modify accepted architecture without escalation and Solution Architect approval.

## 7. Implementation completion

When the complete candidate is ready:

1. Execute the required verification.
2. Retain the exact implementation and test evidence.
3. Prepare the software acceptance candidate under the Software Development Praxis.
4. Prepare the applicable pending software HCRL.
5. Report remaining limitations and deferred System verification explicitly.
6. Submit the candidate for independent Codex verification and Solution Architect acceptance.

Do not represent implementation completion as software acceptance.

## 8. Git authority

You are authorised to create and modify implementation source, tests, configuration, deployment support and required engineering evidence within the working tree.

**Do not stage, commit, push, merge, rebase or tag without separate authorisation.**

Do not alter the accepted Architecture 1.1.42 release.

## 9. Final instruction

Implement BL-0013 against the accepted architecture and Test Plan.

Exercise engineering discretion within the established component responsibilities and interfaces.

Escalate genuine architectural conflicts, not ordinary implementation decisions.

**KISS. Build the software, not another architecture framework.**

The objective is a functioning Kybernetes Control Plane whose operational decisions are demonstrably correct under normal operation, failure and recovery.

**Proceed with implementation.**
```