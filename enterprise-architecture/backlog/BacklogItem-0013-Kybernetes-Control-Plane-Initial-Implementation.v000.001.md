<!-- Copyright (c) 2026 Mark Hunter. SPDX-License-Identifier: GPL-3.0-or-later -->

# Backlog Item: BL-0013 — Kybernetes Control Plane Initial Implementation

- **Backlog Item ID:** BL-0013 (proposed; verify allocation before registration)
- **Backlog Item Revision:** 000.001
- **Standing:** Draft for Solution Architect review. No implementation, architecture change or Git operation is authorised by this item.
- **Implementation increment:** `software-0.0.2`
- **Integrated target:** `Harmonia-Software-R0.5.0`
- **Architecture baseline:** `1.1.41` (root `architecture-release.json`; applicable accepted Continuum and HCRLs govern)
- **Software predecessor:** `software-0.0.1` — verify accepted tag, candidate and correspondence before assignment.
- **Verification specification:** Kybernetes Initial Implementation Test Plan — to be developed and approved before substantive implementation.
- **Software acceptance review:** `software-0.0.2/001` — prospective, not yet created.

## Overview

### High-Level Synopsis of Effort

Deliver a functioning foundational Operations, Administration and Management control plane for Harmonia. Implement distributed `Kybernetes.CentralEngine` supervision and deployment-local `Kybernetes.Agent` participation, with governed registration, current operational-state authority, processing permission, essential-service supervision, distributed control, persistence and failure recovery. Deliver the initial control plane **without** publication/subscription map services, which belong to `software-0.0.5`.

### High-Level Synopsis of Activities

- Establish the Kybernetes runtime modules and usable host-side integration interfaces using established Harmonia conventions.
- Implement registration and re-registration of logical SoftwareComponents and their runtime instances, preserving identity, lifetime and freshness.
- Implement startup, heartbeat, status-report, status-change and status-notification contracts, with distinct observation, operational-state and permission semantics.
- Implement active/active CentralEngine operation, authenticated/encrypted JGroups communication, Kybernetes-owned authoritative PostgreSQL persistence and qualified failure/recovery handling.
- Integrate the existing Themis Foundation contracts for governed operations, trust and fail-closed enforcement.
- Supervise Kybernetes and Echo as essential logical services, qualify HA availability, apply local/global holds and implement the `SYSTEM_HALT` and verified automatic-clearance contract.
- Supply operational management access through the authorised HTTP/JGroups-RMI boundaries and independently available PHI-safe essential diagnostics.
- Produce executable Test Plan, repeatable live-infrastructure verification and candidate-specific evidence for independent acceptance review.

### High-Level Synopsis of Outcome

A runnable control plane demonstrates multiple CentralEngine instances, managed Agents and representative SoftwareComponents operating with current authorised permission; continued service under a single-instance failure where surviving capacity functions; explicit local holds under lost valid control; governed global holds and halt; safe re-registration and recovery; accurate state, status and uncertainty reporting; and no dependency on Mneme/Mnemosyne for essential Kybernetes operation.

### High-Level Synopsis of Acceptance Criteria

Demonstrate correct authority and enforcement boundaries using live JGroups, the established PostgreSQL HA pair and Themis, with representative Echo supervision. Exercise startup, concurrent control requests, stale registrations, delayed messages, partitions, single-node loss, full database-pair loss, recovery and automatic clearance. Record actual applied control, not only messages sent. Produce a governed Test Plan and exact-candidate evidence, distinguishing simulated dependent-component behaviour from live integrated behaviour and retaining explicit qualifications.

## Context

The Solution Architect-agreed [Software Delivery Roadmap][roadmap] assigns `software-0.0.2` to initial Kybernetes control, excluding publication/subscription maps. Architecture release `1.1.41` and [HCRL 1.1.41/001][hcrl-1141] preserve full Kybernetes integration of foundational Echo Logging in this increment. The [Kybernetes Reference Architecture Draft 000.007][kybernetes] is a substantive design input cited in earlier accepted architecture dispositions; its original offline-draft heading **does not independently make every open design boundary accepted**. Reconcile each contract against current accepted Continuum/HCRLs before assignment and report genuine conflicts for Solution Architect adjudication.

Themis Foundation (`software-0.0.0`) and Echo Logging (`software-0.0.1`) are preceding software increments with qualified acceptance and retained downstream obligations. This item must not silently treat qualified, deferred or absent integrations as already proven. The applicable [Software Development Praxis][praxis] governs exact-source assignments, candidate verification, review and release closure.

### Scope and exclusions

**Included:**

- `Kybernetes.CentralEngine` and `Kybernetes.Agent` foundational runtime responsibilities and host integration.
- Managed SoftwareComponent live registry, status and operational-control interfaces.
- Startup and heartbeat supervision, instance freshness, re-registration and recovery.
- Active/active Central operation with durable, exclusive and reconciled authoritative control transitions on Kybernetes-owned PostgreSQL storage.
- Authenticated and encrypted JGroups control communication, with HTTP and JGroups-RMI management access where applicable.
- Themis-enforced registration, control, management, recovery and disclosure.
- Processing permission and locally enforced holds; governed global hold/halt, including PostgreSQL-pair loss and automatic verified clearance.
- Qualified essential-service availability assessment for Kybernetes and Echo and independently operational bootstrap/recovery diagnostics.
- Basic operational status retrieval needed to verify and operate this control plane; explicit freshness, scope and uncertainty.
- Automated component and live multi-process integration verification, deployment instructions and recorded failure evidence.

**Excluded/deferred:**

- Kybernetes publication/subscription map services, concept-to-publication/subscription topology and associated management/query capabilities (`software-0.0.5`). The **live SoftwareComponent instance registry is in scope** and must not be confused with the deferred map.
- Ownership or implementation of the Mneme-managed `Pragma SubscriptionMap`; subscription matching, routing, queueing or Ponos/Petasos business processing.
- Kleio authoritative Audit repository and viewer (`software-0.0.3`/`0.0.4`); never substitute Logging for mandatory Audit.
- New Themis PDP, policy repository, Passport issuer or identity authority.
- RETE-style causal diagnosis, topology-based deliverability inference, root-cause analysis and advanced operational dashboards.
- Full Python and third-party integration breadth, Ponos/Petasos/Pylai business-path integration and production-scale performance tuning unless separately authorised as essential to demonstrate the bounded control contract. Preserve common logical boundaries and record deferred adapters explicitly.

## Associated Requirements

| Source / standing | Governing relevance |
| --- | --- |
| [Architecture release authority][architecture] and accepted Continuum/HCRLs | Current normative architecture; check all operative successors before implementation. |
| [Software Delivery Roadmap][roadmap] | Allocates `software-0.0.2` and explicitly defers map services to `software-0.0.5`. |
| [Kybernetes Reference Architecture Draft 000.007][kybernetes] (design input, accepted aspects to be reconciled) | Central/Agent responsibility, distinctions among status facts, registry, HA supervision, halt, diagnostics, control and recovery guardrails. |
| [HCRL 1.1.41/001][hcrl-1141] | Assigns complete initial Echo/Kybernetes operational-control integration to this increment. |
| [BL-0012 revision 000.006][logging] and accepted `software-0.0.1` HCRL | Actual Echo runtime contract, qualified signals, previous acceptance limitations. |
| [BL-0010 revision 000.003][themis] and accepted `software-0.0.0` HCRL | Themis Foundation's available authorisation, identity, policy and recovery interfaces and qualifications. |
| [Architectural Axioms][axioms] | Distributed authority, uncertainty, integrity, state, security and distinct ownership. |
| [Software Development Praxis][praxis] and [Implementation Guide][guide] | Controlled assignment, verification, engineering autonomy and qualified acceptance. |

### Essential contract distinctions

- **Presence** is not connectivity; connectivity is not health; health is not readiness; readiness is not authoritative operational state; and operational state does not by itself authorise processing.
- Reports (`STARTING`, `STOPPING`, `FAILED`, `OPERATIONAL`, `INDETERMINATE`) are observations. Requests (`CAN_PROCESS`, `LOCAL_HOLD`) communicate requested control intent. CentralEngine owns authoritative control decisions; Agents enforce applicable effective decisions. These conceptual vocabularies must be reconciled with existing model/API terminology before committing concrete signatures.
- Solution-state terms (`STARTING`, `OPERATIONAL`, `HOLD_LOCAL`, `HOLD_GLOBAL`, `STOPPING`) are distinct from **logical service availability** (`OPERATIONAL`, `DEGRADED`, `DOWN`). Local holds and attributable global state must not be conflated.
- JGroups presence, heartbeat reception, metrics, logs or an HTTP reply are evidence with limited scope, **not** a replacement for effective operation-level authorisation, readiness or observed enforcement.
- Kybernetes owns the live `Map<Topic, List<SoftwareComponentReference>>` concept-to-instance registry. Mneme retains the separate logical subscription map.

## Expected / Associated Activity

| Boundary | Required behaviour |
| --- | --- |
| CentralEngine / CentralEngine | Multiple active instances retain distinct identities and one coherent source of control authority. Concurrent mutually exclusive state changes resolve without split-brain effective outcomes. |
| CentralEngine / PostgreSQL HA | Use the existing Harmonia-core pair through Kybernetes-owned state and privileges, independently of Mneme/Mnemosyne. Publish durable transitions only after confirmed authoritative outcomes; reconcile uncertain writes before unsafe retry. |
| Agent / CentralEngine | Register current instance, report qualified observations, heartbeat and obtain current control, enforce effective local processing permission and hold, acknowledge/report actual application where appropriate. |
| Registry / consumers | Provide scoped, current, repeatable live-instance discovery. Repeat registration of one live instance is identity-preserving; stale or prior-incarnation updates never restore presence. |
| Themis / every governed operation | Bind trusted identity, current Role/Passport and applicable scope through existing PEP/PDP contracts; fail closed for absent/invalid authority. Bootstrap/recovery authority cannot bypass normal operational policy. |
| JGroups / management interfaces | Use protected JGroups channels and authorised HTTP/JGroups-RMI operations. Delivery and membership provide neither policy grants nor proof a state decision was applied. |
| Essential services / Echo | Evaluate both required Echo delivery paths and common persistence using qualified functional evidence. One failed member may mean DEGRADED rather than DOWN; missing observations do not automatically mean globally DOWN. |
| Local/global control | Loss of valid authoritative control triggers effective `HOLD_LOCAL`. An independently attributable Kybernetes decision establishes `HOLD_GLOBAL`. Neither `STARTING` nor recovery permits normal processing. |
| `SYSTEM_HALT` / recovery | Established loss of **both** PostgreSQL HA members causes system halt, propagated over secured JGroups independently of the database. Retain essential diagnostics and recovery; automatically clear only on verified authoritative persistence, state and essential-service restoration. Each agent separately re-establishes readiness and valid processing permission. |
| Diagnostics / Logging / Kleio | Essential control and recovery remain possible while synchronous ordinary Logging is blocked. Use the independent safe Local-Logger route. Emit appropriate ordinary diagnostic events through established Echo where safe. Preserve Audit boundary and future Kleio integration obligations. |
| Operational visibility | Expose registered instances, qualified observations, effective state and permission, decision authority, freshness and uncertain/unknown outcomes without leaking PHI or secrets. Observability systems remain advisory. |

### Implementation autonomy and escalation

Junie selects class/package structure, concurrency strategy, transaction design, schema, lifecycle wiring and test harness implementation within the accepted contracts. Prefer appropriate Java/Jakarta EE/CDI facilities and existing Harmonia infrastructure over new custom frameworks. Do not mandate WildFly deployment for every Agent unless the host requires it.

Before substantive implementation, Codex should reconcile (a) accepted architecture versus the offline Kybernetes draft and its open boundary points, (b) existing reusable Themis/Echo code and qualified acceptance evidence, and (c) actual managed-host integration interfaces. Refer only genuine architectural ambiguity or contract conflict to the Solution Architect. In particular, agree enough observable semantics for permission validity/rejoin, exclusive durable control under HA, qualified Echo availability and successful recipient enforcement. Do not expand the architectural scope to solve these through generic diagnosis or new infrastructure.

## Expected Outcomes

1. Buildable, runnable Kybernetes foundation integrated into the Harmonia Maven reactor.
2. Documented and usable CentralEngine, Agent, management and host processing-permission contracts.
3. Authoritative, recoverable, HA-compatible control state; independent local enforcement.
4. Live instance registration and scoped operational visibility with qualified freshness.
5. Integrated Themis control security and qualified Echo essential-service supervision.
6. Repeatable startup/failure/halt/recovery verification with live JGroups, PostgreSQL HA and Themis, plus representative Echo processes.
7. Governed Test Plan and exact-candidate Task/Report/evidence package, including component, solution-wide and architecture conformance checks and stated deferrals.

## Acceptance Criteria

| Criterion | Observable result | Verification / expected evidence |
| --- | --- | --- |
| **AC-1 — Boot and register** | Multiple CentralEngines and at least two managed Agents establish authorised registration with distinct logical and instance identities. Normal processing is initially withheld until readiness and current permission are established. | Live multi-process startup and restart; failed initial authority and readiness; repeat registration, stale incarnation, withheld permission and safe bootstrap recovery. |
| **AC-2 — Registry integrity** | The live registry accurately resolves `Topic` to current `SoftwareComponentReference` instances and does not confuse subscription ownership or retained history with present instances. | Concurrent register/update/query; duplicate, delay, expiry, complete control-plane loss and fresh re-registration. Verify current snapshots and instance identity. |
| **AC-3 — Heartbeat and status** | Configurable heartbeat expiry establishes individual disconnection; report, request, authoritative operational state and effective permission remain distinguishable. | Lost/delayed/replayed heartbeats, partition and rejoin, invalid sender, timestamps and freshness checks. Show no extra failure detector or global inference from one timeout. |
| **AC-4 — Authorised processing control** | Only a permitted current actor can request a valid transition. Agents demonstrably apply effective `CAN_PROCESS`/hold outcomes, not merely receive commands. | Live Themis-valid/denied/revoked/expired authority, disallowed transitions, replay and actual host action inhibition/resumption. Verify fail-closed semantics and no bootstrap bypass. |
| **AC-5 — HA authoritative persistence** | Active/active CentralEngines preserve one durable, coherent effective control outcome; unconfirmed writes do not prematurely take effect. | Competing commands, lost commit response, PostgreSQL member loss/failover, reconciliation, Central crash/restart and resumed service. Separate committed, rejected and unknown results. |
| **AC-6 — Distributed state** | Current, attributable decisions propagate to the correct participants without stale or duplicate signals lifting a hold; locally disconnected participants independently hold. | JGroups member failure, partition, retransmission, out-of-order messages and verified rejoin. Record which recipients applied the decision versus unconfirmed recipients. |
| **AC-7 — Essential-service qualification** | Kybernetes and Echo logical availability is reported as `OPERATIONAL`/`DEGRADED`/`DOWN` according to qualified functional capability; a failed single member or stale metric is not automatically global DOWN. | Live Echo synchronous and asynchronous paths, common persistence and HA failover; isolated failure, total failure, recovery, inconclusive observations and surviving member functionality. |
| **AC-8 — Global hold and system halt** | Applicable Themis authoritative integrity failure causes global hold; established complete PostgreSQL HA-pair loss establishes `SYSTEM_HALT` even when the database cannot record it. | Live Themis failure signal, independent probes sufficient to establish both-member loss, protected JGroups halt delivery and local enforcement with partitions. Confirm ordinary processing stops and essential recovery remains available. |
| **AC-9 — Verified restoration** | System halt clears automatically only after authoritative persistence, state and required essential services are verified. Each Agent independently re-establishes registration, readiness, permission and applicable Themis authority before resuming. | Partial recovery that must not clear, complete recovery, stale evidence, conflicting members, missed distribution, Central restart and verified rejoin. No human approval gate for an otherwise valid automatic clearance. |
| **AC-10 — Management interfaces and security** | Authorised HTTP/JGroups-RMI operations provide bounded status and control; unauthorised, malformed or stale requests cannot disclose or change governed state. | Live representative management calls, operation-level Themis checks, native JGroups security, scope isolation, audit-boundary checks and PHI-safe results. |
| **AC-11 — Essential diagnostics and independence** | Bootstrap, holds, shutdown and restoration proceed when Echo is unavailable, ordinary synchronous Logging blocks, or Mneme/Mnemosyne are absent. | Fault injection and live dependency isolation; demonstrate PHI-safe independent console diagnostics and no circular wait on unavailable control/logging paths. |
| **AC-12 — Evidence and scope integrity** | Candidate satisfies governed component, integration and solution-wide checks, with explicit exclusions and qualifications. | Approved Test Plan with stable case IDs; actual pass/fail/deferred results, exact source and environment identity; independent Codex review; software HCRL and explicit Solution Architect disposition. No fabricated times or unapproved Git operations. |

## Proposed next governance action

Submit this **candidate backlog revision** for Solution Architect review. Before authorising Junie, reconcile its claims against current accepted Continuum identity/successor records, inspect existing reusable code and predecessor software evidence, prepare the governed Test Plan and create the specific implementation assignment. This backlog item alone grants no execution or repository-write authority.

[architecture]: ../../architecture-release.json
[roadmap]: ../implementation/harmonia-software-delivery-roadmap.md
[hcrl-1141]: ../design/register/1.1.41/hcrl-1.1.41-001.complete.md
[kybernetes]: ../design/evidence/1.1.29/001/before/accepted-inputs/DRP-Kybernetes-Reference-Architecture.Draft.000.007.md
[logging]: BacklogItem-0012-Harmonia-Logging-Initial-Implementation.v000.006.md
[themis]: BacklogItem-0010-Themis-Policy-Repository-Framework.v000.003.md
[axioms]: ../governance/architectural-axioms.md
[praxis]: ../governance/software-development-praxis.md
[guide]: ../implementation/Harmonia-Implementation-Guide-Philosophy.md
