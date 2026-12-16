<!-- Copyright (c) 2026 Mark Hunter. SPDX-License-Identifier: GPL-3.0-or-later -->

# Backlog Item: BL-0013 — Kybernetes Control Plane Initial Implementation

**Backlog Item ID:** BL-0013  
**Backlog Item Revision:** 000.004  
**Standing:** Candidate for Solution Architect review against the proposed Architecture 1.1.42. Implementation requires accepted applicable architecture and an issued assignment.

## Overview

### High-Level Synopsis of Effort

Deliver a runnable Kybernetes control plane for `software-0.0.2`, a constituent of the Harmonia R0.5.0 operational alpha.

### High-Level Synopsis of Activities

Implement active/active CentralEngine supervision, deployment-local Agent and host enforcement, a live instance registry, governed management, authoritative PostgreSQL control, protected JGroups communication, and live Themis and Echo integration. Use Kybernetes.Synkrisis to reconcile Current-State with the dynamically managed Operational-Target-State and determine system operational status.

### High-Level Synopsis of Outcome

Demonstrate multiple active CentralEngines and managed processes operating under current permission, including safe withholding, failure, recovery and restoration using the actual foundational services.

### High-Level Synopsis of Acceptance Criteria

Witness authoritative outcomes and actual host processing alongside status, message delivery and acknowledgement. Exercise concurrent transitions, infrastructure failure, disconnection and recovery in the approved [Test Plan candidate][plan].

## Context

This successor preserves [000.003][prior] and follows the three accepted dispositions in [Architecture 1.1.42/001][review]. The accepted root baseline is [1.1.41][release]. The state-reconciliation extensions are proposed in [Architecture 1.1.42/001][review]. `software/v0.0.1` resolves to accepted qualified Echo Candidate 008, commit `34bc7ec5be465b1a8b1bd1c219ac44a8ea9f78fc`. The feature branch contains its implementation unchanged. Retain the [Themis][themis] and [Echo][echo] qualifications at their demonstrated boundaries.

The live SoftwareComponent registry and its governed current-instance reads are in scope. Publication/subscription mapping belongs to `software-0.0.5`. Ponos owns its Mneme-managed logical subscriptions. Automatic Operational-Target-State derivation from Pub/Sub, Praxis, specialised Praxis, Digital Twin, capability or other governed processing definitions is deferred beyond this increment. Exclude their implementation, Petasos routing, Ponos/Pylai business integration, workflow drain and replay, Kleio implementation, new Themis authority, Python or third-party adapter breadth beyond a representative non-Java HTTP polling participant for the accepted CP-Mesh contract, advanced topology, RETE-style diagnosis, service-deliverability inference and production-scale observability. Themis adopting Echo as its own logger retains its existing deferral.

## Associated Requirements

| Source | Applicable contract |
| --- | --- |
| [Controlled Service Recovery][control] and [Architecture 1.1.29 DR-3/DR-6][rad29] | Control authority, registry, current permission, HALT and qualified restoration. Apply the accepted heartbeat and target-revision dispositions. |
| [Service Dependency Awareness][ha] | Shared physical PostgreSQL HA pair and isolated ownership, stores and privileges. |
| [Foundational Logging][logging] and [Architecture 1.1.41][rad41] | Both delivery domains, separate persistence outcome, independent Local-Logger and full Kybernetes control integration in this increment. |
| [Themis][themis] and [Echo][echo] completed software HCRLs | Reuse accepted interfaces under their qualifications. Demonstrate the actual bindings and relevant predecessor evidence due before operational reliance. |
| [Architecture 1.1.42/001 candidate][review] | State reconciliation, target revisions, cache, heartbeat-bound control, qualified HA and Themis evidence, interface names and ownership. |
| [Kybernetes draft 000.007][draft] | Historical design lineage and preserved residual dependencies. See the candidate review for interface correspondence. |
| [Architectural Axioms][axioms] and [Roadmap][roadmap] | Ownership, current authority, distributed failure, scoped delivery and explicit uncertainty. |

## Expected / Associated Activity

- Run multiple active CentralEngines with distinct runtime identities and coherent authority. Central owns current registry and authoritative control and uses its own PostgreSQL store and privileges independently of Mneme/Mnemosyne. Publish durable transitions only after the authoritative outcome is confirmed. Preserve indeterminate outcomes and reconcile against current authority before unsafe replay. Keep history separate from active presence.
- Use the Calliope logical Topic and instance reference where their identity semantics fit. Repeated registration for one live instance preserves identity. Expiry, full control-plane restart and stale or earlier-incarnation updates cannot re-establish current presence or permission. Specify scoped, fresh registry reads without committing to future subscriber notification or snapshot contracts.
- Provide Agent host lifecycle, heartbeat, qualified observation, status request and decision reception. Require actual host enforcement at admission and evidence of that effect. Preserve distinctions between presence, connectivity, health, readiness, observed status, authoritative component or solution state, permission, and application of control. Terms such as `OPERATIONAL` may occur in different vocabularies. `CAN_PROCESS` in a request expresses intent. A current grant and local readiness govern processing, together with applicable operation-level Themis authority. Withhold normal processing through startup, stopping and recovery. Preserve uncertainty about recipients that have not evidenced enforcement.
- Use native authenticated and encrypted JGroups notifications for Java and governed HTTP polling for Python and other non-Java components. Target activation immediately supersedes earlier grants at the authoritative control plane. Connected Agents enforce updated decisions. Isolated Agents may continue with the last valid grant until heartbeat timeout or earlier local invalidation, without renewal. Known `SYSTEM_HALT`, Themis revocation and integrity failures take precedence. Reconnection verifies current target revision, authority and readiness; expiry or earlier invalidation requires host local hold. No timeout, single member loss, missing metric, TCP reply, JGroups membership or ACK alone establishes global outage, state or permission.
- Authorise registration, control, notifications, management, recovery and disclosure under established Themis contracts. Exercise the reviewed contracts for `Kybernetes-JGroups-CP-Mesh`, `Kybernetes-HTTP-CP-Mesh`, `Kybernetes-HTTP-OAM-API`, `Kybernetes-RESTful-Metrics-API` and `Kybernetes-RESTful-Logging-API`. Both CP-Mesh surfaces support equivalent registration/re-registration, heartbeats and operational observations, operational-state reporting, effective permission, enforcement-outcome reporting, state-change reception, and deregistration/orderly shutdown. OAM owns administration, revision management, activation, rollback and governed queries; Metrics remains observational. The last named interface uses the existing Echo-owned `Echo-Log-Access-API`. Carry forward historical JGroups-RMI operations only where consistent with the accepted contracts. Preserve attributable identity, current Passport and policy scope, operation-level enforcement and PHI-safe outputs. Mandatory Audit stays with Kleio and affected actions fail closed where authoritative capture is required.
- Supervise operational capability across Kybernetes and Echo. Qualify both Echo delivery domains and shared Logging persistence separately, using supported live evidence. Assess whether surviving capacity still provides the service. Keep missing, stale, conflicting and local observations qualified. Distinguish logical `OPERATIONAL`, `DEGRADED` and confirmed `DOWN` from global control. Keep optional viewing and metrics advisory.
- Authoritative Themis repository integrity failure requires a Kybernetes-coordinated `HOLD_GLOBAL`. Treat Themis control requests as attributed inputs. Establish loss of both PostgreSQL HA members before `SYSTEM_HALT`; distribute halt over protected JGroups independently of PostgreSQL. Automatically clear only on verified authoritative persistence, operational state and required essential service restoration. Each Agent independently re-establishes current registration as applicable, readiness, permission and Themis authority before resuming.
- Keep essential control, Echo delivery/recovery and Themis bootstrap/recovery able to progress during normal holds and failures. Demonstrate supported bootstrap authority, fail-closed ordinary operations and source-local PHI-safe diagnostics even when ordinary synchronous Logging is blocked. Preserve distinct service owners and avoid cross-service database access.
- Document chosen external contracts and their failure results, run the accepted Test Plan and provide exact-candidate and solution-wide evidence. Use supported JDK 21 Maven and available deployment/test facilities. Leave package structure, schema, transaction and concurrency mechanisms, configuration values and framework wiring to engineering within accepted boundaries.

- Maintain Current-State from qualified Agent observations and live registrations. Maintain synchronised CentralEngine State-Cache projections of Current-State and the currently effective Operational-Target-State. Give CP-Mesh and OAM their scoped views. Assess JGroups synchronisation as the preferred direction. Require a confirmed current revision and qualified observations before a peer can establish readiness or issue a positive grant. Keep authoritative PostgreSQL distinct from cache convergence.
- Use Kybernetes.Synkrisis as the foundational reconciliation capability. It validates the Administrator’s declaration, compares the complete effective target with qualified Current-State after activation and relevant observation changes, and determines overall system operational status. `OPERATIONAL` requires current authoritative evidence of satisfaction. A declared intermediary Ergon that is missing, unavailable, insufficient or unverified prevents full readiness, regardless of queue accumulation. Distinguish readiness from hold/halt and effective permission. Preserve Petasos and Ponos responsibilities.
- The Administrator is accountable for a complete XML declaration. Define the schema and validation for the declared obligations and dependencies. Use Themis to authorise dynamic submission through `Kybernetes-HTTP-OAM-API` and activation. Persist accepted revisions and history with immutable identities in Kybernetes-owned PostgreSQL. Activate atomically, reconcile uncertain outcomes before effective publication or unsafe retry, synchronise the confirmed effective revision, and reconcile automatically without restart. Rollback requires authority, creates a fresh revision with previous accepted content, and triggers fresh reconciliation and permission decisions from current evidence.
- Demonstrate representative ingress during `STARTING` when its existing admission and durability obligations are met. Ingress availability does not establish system-wide processing permission.

Before issuing the implementation assignment, bind the exact accepted Architecture, backlog and Test Plan. Apply CP-1 for state representations and distributed consistency, CP-2 for Synkrisis reconciliation and readiness, and CP-3 for enforcement, failure handling and recovery within this software increment. Compare reliance on predecessor functions against continuing verification obligations in their HCRLs.

## Expected Outcomes

1. A runnable Maven-integrated CentralEngine and Agent with usable host, registry and management contracts.
2. Coherent durable control, independent local enforcement, dynamic immutable target revisions and qualified reconciled status.
3. Live Themis enforcement, Echo essential-service supervision and a repeatable protected multi-process deployment and recovery demonstration.
4. Evidence of the approved cases, prerequisite qualifications and solution-wide regressions against the exact integrated candidate.

## Acceptance Criteria

| Criterion | Observable result | Verification / expected evidence |
| --- | --- | --- |
| AC-1 — Boot and register | Two active Centrals and at least two Agent/host processes boot and register under correct identity and authority. Hosts withhold processing until independently ready and permitted. | Observe fresh registration and first actual work for each host; exercise unavailable authority and missing readiness. |
| AC-2 — Registry integrity | Scoped queries describe current instances; concurrent repeat registration is identity-preserving and history cannot resurrect presence after expiry or complete outage. | Duplicate, stale incarnation, restarted host, concurrent observation and full Central outage with fresh registration. |
| AC-3 — Heartbeat and status | Participant disconnection, available observations, readiness, authoritative state and grant remain distinguishable under delay, partition and stale evidence. | Observe scope, origin, freshness and local hold; single timeout cannot establish global DOWN, hold or halt. |
| AC-4 — Authorised processing control | Governed transitions require current valid Themis authority and applicable preconditions. A hold actually blocks normal host work; valid renewed permission and readiness permit resumption. | Live authority denial, expiry, revocation, wrong scope and separated authority/permission cases with actual host markers. |
| AC-5 — HA authoritative persistence | Competing durable commands yield one coherent result. Unknown outcomes confer no effective transition until reconciled, including across crash, failover and stale replicas. | Witness both ambiguous commit branches, durable state and effects at both Centrals and recipients. |
| AC-6 — Distributed state | Confirmed activation supersedes earlier grants at authority. Connected Agents enforce updates; isolated Agents cannot renew and locally hold on heartbeat expiry or earlier known invalidation. | Witness connected enforcement, isolated continuation only within the valid window, known-restriction precedence and verified rejoin via current target, authority and readiness. |
| AC-7 — Essential-service qualification | Both services are assessed by current functional evidence; single failures with surviving function are degraded, incomplete evidence remains qualified, and confirmed logical unavailability is distinguishable. | Drive actual Echo synchronous ACK, asynchronous lifecycle and committed persistence independently; impair each path and surviving capacity. |
| AC-8 — Global hold and system halt | Attributable Themis authoritative integrity failure reaches global hold; established PostgreSQL pair loss causes protected database-independent halt and hosts enforce applicable controls. | Exercise live signal, integrity and reachability distinctions, one member, both members, and partition/local hold. |
| AC-9 — Verified restoration | Partial, stale or conflicting recovery evidence leaves halt effective. Verified restoration clears it automatically, and each host separately conditions resumption on current readiness, permission and applicable authority. | Observe independently the restoration evidence, clearance and actual resumed work, with restart and missed-distribution cases. |
| AC-10 — Management and security | Approved management paths correctly scope reads and control; invalid identity, scope, input or authority cannot disclose or change governed state. | Verify equivalent CP-Mesh lifecycle and permission operations through Java notifications and representative non-Java HTTP polling. Exercise OAM, observational Metrics and Echo-owned Logging access under existing security and privacy obligations. |
| AC-11 — Essential diagnostics and independence | Control, supervision and recovery progress without Mneme/Mnemosyne, while ordinary processing is held and when normal synchronous Echo is blocked. | Use live failure/isolation, source-local safe diagnostics, and negative proof against bootstrap privilege on normal work. |
| AC-12 — Evidence and scope | Exact candidate, approved Test Plan and solution-wide verification support independent review. Predecessor qualifications, exclusions and incomplete evidence retain their standing. | Produce execution records, ownership and dependency checks, and submit for explicit HCRL disposition after implementation. |
| AC-13 — XML validation and dynamic activation | An accountable Administrator declares all obligations. Synkrisis rejects invalid schema or inconsistent declared obligations/dependencies. Themis authorises submission and atomic activation without restart. Immutable identities, history and confirmed effect are observable across Centrals. | Schema and semantic tests, live authorised/denied requests, mixed valid and invalid input, and cache/state reconciliation under control. |
| AC-14 — Target, cache and readiness | Synkrisis reconciles qualified Current-State and one confirmed effective target. Stale observations and cache partitions cannot preserve or re-establish false readiness or permission. Missing, unavailable or insufficient required capability prevents full readiness, including the required Ergon case with queued work. | Observe entry to and exit from `OPERATIONAL`, isolated and rejoining peers, and representative ingress during `STARTING` subject to admission and durability, without inferring system-wide permission. |
| AC-15 — Concurrent revisions and rollback | Concurrent activations preserve one effective result across PostgreSQL failover. Uncertain outcomes confer no activation or grant. Authorised rollback creates a new revision using prior accepted content and current observations. | Witness both lost-response outcomes, durable history, authoritative read-back, subsequent cache refresh, denied rollback, and actual host permission effects. |

[prior]: BacklogItem-0013-Kybernetes-Control-Plane-Initial-Implementation.v000.003.md
[plan]: ../testing/plans/kybernetes-test-plan.v000.003.md
[review]: ../design/review/1.1.42/hcrl-1.1.42-001.pending.md
[release]: ../../architecture-release.json
[control]: ../continuum/strategy/capability/ab05af1086b44ee3a866ff1beff76a5a.md#kybernetes-halt-and-recovery
[ha]: ../continuum/strategy/capability/feature/5201fc52992d4eaba0cd2e8efbc2c3f2.md#harmonia-core-postgresql-ha-pair
[rad29]: ../design/register/1.1.29/hcrl-1.1.29-001.complete.md#dr-3
[rad41]: ../design/register/1.1.41/hcrl-1.1.41-001.complete.md
[themis]: ../design/register/software-0.0.0/hcrl-software-0.0.0-001.complete.md
[echo]: ../design/register/software-0.0.1/hcrl-software-0.0.1-001.complete.md#candidate-008-accepted-qualifications
[logging]: ../continuum/strategy/capability/ef724d5bd6514f2694c8303370f108cb.md
[draft]: ../design/evidence/1.1.29/001/before/accepted-inputs/DRP-Kybernetes-Reference-Architecture.Draft.000.007.md#10-boundary-points-for-subsequent-definition
[axioms]: ../governance/architectural-axioms.md
[roadmap]: ../implementation/harmonia-software-delivery-roadmap.md
