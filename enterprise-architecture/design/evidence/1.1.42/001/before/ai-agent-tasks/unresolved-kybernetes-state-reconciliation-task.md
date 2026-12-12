Task-Issued-At: UNRESOLVED

Event source: Original instruction-entry timestamp unavailable in attributable interaction context; Solution Architect treatment required before closure.

<!-- Copyright (c) 2026 Mark Hunter. SPDX-License-Identifier: GPL-3.0-or-later -->

# Kybernetes State Reconciliation Architecture Task

The operative user instruction below governs preparation of Architecture 1.1.42 iteration 001. Originating HEAD `8b6e8bd5a5bbad0cb5e547e8b2f854694703dff6`; accepted Architecture 1.1.41. The existing software review package remains a predecessor.

```
# Codex Task — Kybernetes State Reconciliation Architecture

**Repository:** `fhirfactory/harmonia`

**Branch:** `feature/BL-0013-kybernetes-control-plane-initial-implementation`

**Architecture baseline:** 1.1.41

**Proposed successor:** 1.1.42

**Software increment:** `software-0.0.2`

## Objective

Incorporate the Solution Architect's accepted Kybernetes decisions into the architecture and implementation backlog.

The principal architectural refinement is the introduction of:

- Current-State
- Operational-Target-State
- Configuration-Analyser
- Distributed State-Cache
- State reconciliation and system operational-status determination

Preserve the existing Kybernetes, Themis, Echo, Petasos and Ponos responsibility boundaries.

Do not commence software implementation.

## 1. Architectural model

### Current-State

Represents the actual operational condition of Harmonia, established through registered components and qualified operational observations.

Maintained by Kybernetes.CentralEngine using information supplied by Kybernetes.Agents.

### Operational-Target-State

Represents the complete operational environment required for Harmonia to fulfil its declared processing obligations.

The system cannot become `OPERATIONAL` unless Current-State satisfies Operational-Target-State.

### Configuration-Analyser

A core Kybernetes capability responsible for:

1. Establishing Operational-Target-State.
2. Reconciling Current-State against Operational-Target-State.
3. Determining overall system operational status.
4. Identifying missing, unavailable or insufficient operational components and capabilities.
5. Providing the reconciliation outcome to Kybernetes operational-control mechanisms.

### State-Cache

A distributed, synchronised, in-memory operational-state repository maintained by CentralEngine instances.

It is populated from Agent observations and contains the applicable Current-State and effective Operational-Target-State representations.

Accessible through the appropriate CP-Mesh and OAM interfaces.

The State-Cache does not replace PostgreSQL authority for durable operational decisions.

Review JGroups-based synchronisation as the preferred implementation direction without prematurely prescribing algorithms or coordination mechanisms.

## 2. Operational-Target-State derivation

The intended architecture derives Operational-Target-State from:

- Publication/subscription contracts.
- Praxis and specialised Praxis definitions.
- Digital Twin definitions.
- Component and subsystem capability declarations.
- Other applicable governed processing definitions.

Existing contracts should be reused wherever they already express the required operational dependencies.

Avoid introducing redundant configuration models.

**This automatic derivation machinery is deferred beyond software-0.0.2.**

## 3. Initial implementation — XML configuration

For software-0.0.2, an Administrator supplies Operational-Target-State using an XML configuration document.

Requirements:

- Defined and validated XML schema.
- Dynamic submission through `Kybernetes-HTTP-OAM-API`.
- Themis-governed administration.
- Complete configuration validation.
- Atomic activation.
- Immutable revision identities.
- PostgreSQL persistence of accepted revisions.
- Retention of historical revisions.
- Synchronisation of effective revisions across CentralEngine instances.
- Automatic reconciliation following activation.
- No CentralEngine restart required.

An authorised rollback reactivates the content of a previous accepted configuration as a new revision.

Rollback must not restore stale operational observations or automatically reinstate processing permission.

## 4. Operational behaviour

Harmonia cannot enter `OPERATIONAL` until Current-State satisfies Operational-Target-State.

Ingress interfaces may become available during `STARTING`, subject to their established admission, durability and processing-permission contracts.

A missing required component must prevent full operational readiness.

For example:

If an active processing obligation requires an intermediary Ergon that is neither configured nor available, Harmonia must not report `OPERATIONAL`.

Petasos queue accumulation must not conceal the absence of required processing capabilities.

Preserve Petasos responsibility for already accepted work, routing, retry and queue management.

## 5. Previously accepted decisions

Incorporate the four decisions from the BL-0013 discussion:

- DR-1 — Heartbeat-bound processing permission, partition recovery and host enforcement.
- DR-2 — Qualified HA evidence, essential-service availability and automatic halt clearance.
- DR-3 — Themis recovery authority and qualified operational signals.
- DR-4 — The five named Kybernetes interfaces.

The interfaces are:

1. `Kybernetes-JGroups-CP-Mesh`
2. `Kybernetes-HTTP-CP-Mesh`
3. `Kybernetes-HTTP-OAM-API`
4. `Kybernetes-RESTful-Metrics-API`
5. `Kybernetes-RESTful-Logging-API`

The fifth is the existing Echo-owned `Echo-Log-Access-API`, not a duplicate implementation.

## 6. Architecture governance

Reconcile these decisions against the accepted Continuum and Kybernetes Reference Architecture.

Prepare the necessary architecture amendments under the Architecture Review Praxis.

Preserve accepted authority and historical provenance.

Do not publish Architecture 1.1.42 or modify the authoritative release identity without Solution Architect acceptance.

Identify any genuine architectural conflicts rather than silently resolving them.

## 7. Backlog and Test Plan

Prepare the appropriate BL-0013 successor revision incorporating the accepted architecture.

Update the Kybernetes Test Plan candidate to cover:

- XML validation and activation.
- Dynamic target revisions.
- Distributed State-Cache consistency.
- Current-State reconciliation.
- Missing required components.
- Transition into and out of `OPERATIONAL`.
- Ingress readiness before full system readiness.
- Administrative rollback.
- Concurrent CentralEngine updates.
- PostgreSQL failover and uncertain outcomes.
- Stale Agent observations.
- Processing-permission enforcement.

Maintain traceability to the accepted architectural contracts.

Preserve the scope boundary excluding automatic Pub/Sub/Praxis derivation from software-0.0.2.

## 8. Deliverables

Prepare:

1. Architecture change candidate and review evidence.
2. Updated BL-0013 backlog candidate.
3. Updated Kybernetes Test Plan.
4. Reconciled Junie implementation assignment.
5. Concise list of genuine architectural issues requiring adjudication.

No production implementation.

No Git staging, commit, push, merge or tag.

**Stop for Solution Architect review and acceptance.**

### Governing principle

**Operational-Target-State defines what Harmonia must be capable of doing. Current-State establishes what it can actually do. Kybernetes reconciles the two and determines whether Harmonia is operational.**
```
