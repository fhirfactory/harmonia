<!-- Copyright (c) 2026 Mark Hunter. SPDX-License-Identifier: GPL-3.0-or-later -->

# Backlog Item: BL-0017 — Paradeigma 0.1.0 Mesh Network Test Bed

**Backlog Item ID:** BL-0017

**Backlog Item Revision:** 000.004

Applies [DR-14.01](../design/review/paradeigma-0.1.0/hcrl-paradeigma-0.1.0-001.pending.md#dr-14-01) to [revision 000.003](BacklogItem-0017-Paradeigma-Mesh-Network-Test-Bed.v000.003.md) with [Test Plan 000.006](../testing/plans/paradeigma-mesh-test-plan.v000.006.md). For Solution Architect review under [paradeigma-0.1.0/001](../design/review/paradeigma-0.1.0/hcrl-paradeigma-0.1.0-001.pending.md). [Revision 000.001](BacklogItem-0017-Paradeigma-Mesh-Network-Test-Bed.v000.001.md) remains available with its original provenance. Planning only.

## Overview

### High-Level Synopsis of Effort

Give engineers a reusable way to exercise the actual Mechane Mesh and explain what happened when a participant cannot complete an exchange. Control, observation and analysis must remain independent of Mesh availability.

### High-Level Synopsis of Activities

Build configurable participant and Bridge deployments, autonomous functional drivers, independent management, controlled infrastructure restoration and offline analysis against the [High-Level Design 000.004](../implementation/bl-0017-design.v000.004.md).

### High-Level Synopsis of Outcome

An operator can follow a directed exchange from intent to receiver and back where applicable, relate it to observed infrastructure and framework state, and identify where the evidence ends.

### High-Level Synopsis of Acceptance Criteria

Demonstrate a reproducible, isolated test bed with authentic bindings, traceable functional coverage, all three fault categories and trustworthy reporting through interruption and cleanup. Assess the test bed independently of Mechane resilience.

## Context

The [High-Level Design](../implementation/bl-0017-design.v000.004.md) defines the target. Sections 1–4 distinguish reusable test support from the reference deployment of eight Java plants, two native Python participants and three Bridge plants across six domains. The external Java Conductor never joins a Cluster. Sections 5–7 define the InteractionList, functions, control relationships and Test Points. Section 8 identifies production prerequisites.

Use the [recorded BL-0016 engineering input and independent release proposal](../implementation/bl-0017-release-governance.v000.001.md). Paradeigma acceptance is separate from Harmonia software and Architecture releases. DR-2 through DR-5 govern the stream and source baseline. Governance application and tooling remain separate gates. No BL-0016 dispensation transfers. Exclude clinical changes, production modifications, BL-0016 Increment 3, network impairment beyond dedicated Mesh disconnection and restoration for Category C, sustained campaigns and consolidated Mesh acceptance.

## Associated Requirements

- [Invariant 1](../../AGENTS.md#invariant-1-paradeigma-production-isolation) permits dependencies toward production only. Invariants 6 and 7 require default-deny enforcement and safe diagnostics.
- [Foundation](../continuum/application/application-component/466ad8f75a954c0581b5bba090443849.md#mechane-foundation) and [Themis](../continuum/application/application-component/899d34ec491948b68aad09e507dea6d1.md#mechane-enforcement) govern lifecycle, composition and authority. Preserve actual framework responsibilities under Architecture 1.1.50.
- [Q14, Q15, Q18 and Q19](../../docs/scratchpad/Mechane-Mesh-Corrective-06-disposition-matrix.md) motivate independent observations. The proposed reference catalogues describe engineering scope without establishing new accepted Continuum requirements.
- The Mesh Communications Network and Test Management Network shall remain separate in every operational circumstance. Mesh functional traffic, discovery, registration, Heartbeat and recovery must never use management. Verify effective isolation during normal operation, every interruption, complete loss and restoration.

## Expected / Associated Activity

1. Add the [approved module layout](../implementation/bl-0017-implementation-plan.v000.002.md#approved-target-layout) beneath Paradeigma and its aggregation edge. Keep common contracts independent of transport. Validate separate deployment, workload and scenario inputs and render isolated Compose projects from declared identities and relationships.
2. Supply reusable ProcessingPlant participants, native Python participants and a MeshBridge inheritor. Preserve production admission, credential ownership and qualified domain boundaries. Respect DR-7 through DR-10 and resolve outstanding DR-11 through DR-13 gates before dependent work. Return missing production capabilities for separate disposition.
3. Let participants originate and handle qualified RMI, MESSAGE and NOTIFICATION over the real Mesh. Bind planned intent to logical Nodes, resolved Instances and independent operation identities. Capture sender, listener and framework Test Points without assisting recovery.
4. Provide host CLI orchestration through bounded OS processes, independent authenticated management and external resource observation. Restore the selected router or whole Bridge without directing framework recovery. In a separate Category C run use Docker to disconnect and reattach only the dedicated Mesh network for all participants and Bridges. Preserve processes, Instances, workloads, supervision, management and evidence. Reconcile partial actions safely. Exclude latency, packet loss, arbitrary partitions and general impairment facilities.
5. Preserve independent functional, framework and external JSONL streams. Deliver offline correlation, uncertainty reporting, charts, operating guidance and safe interruption and cleanup procedures.
6. Submit the integrated candidate for independent review with applicable [System Test Plan](../testing/plans/system-test-plan.md) gates. Retain the six separately assigned and reviewed increments. Follow the [Implementation Plan 000.002](../implementation/bl-0017-implementation-plan.v000.002.md).

## Expected Outcomes

A configurable deployment and participant images, standalone Conductor, reproducible workload and fault intentions, preserved raw observations and regenerable reports. Engineers can distinguish an unavailable route, a rejected request, lost confirmation and an unknown remote effect without relying on the framework's health assessment alone.

## Acceptance Criteria

The criteria retain their original identifiers. The [Category C schedule](../testing/plans/paradeigma-mesh-test-plan.v000.006.md#category-c) uses the DR-14 observation window W. Freeze bounded disconnect and restoration allowances D and R before execution. The nominal live budget is 3W + D + R. Require all of W under confirmed loss even after early coverage. No production recovery deadline follows.

| Criterion | Observable result | Verification / expected evidence |
| --- | --- | --- |
| AC-1 | The simulation leaf builds without clinical implementations. Production contains no Paradeigma dependency, import, flag or behaviour. | Dependency, source and package inspection |
| AC-2 | Validated inputs generate repeatable reference and alternative deployments with correct ownership, domain isolation and independent networks. Invalid inputs fail before mutation. | Contract, attachment, route and rendered inventory comparisons |
| AC-3 | Authentic JVM, Python and Bridge bindings enforce authority. C retains independent control through Mesh loss. | Composition, admission and continuous management and path observations across all phases |
| AC-4 | Participants autonomously support the qualified InteractionList across all domains and directions. Successful RMI responses return the Test Operation Identifier and independently recomputed checksum to the caller. Each MESSAGE listener independently validates both. Require a positive Boolean aggregate only after all applicable listeners succeed and at least one handled the message. NOTIFICATION has no functional reply. Heartbeat remains separately observable. | Correlate each listener outcome with framework and caller evidence. Preserve capability gaps. |
| AC-5 | Independent seeds reproduce workload and fault intentions without application retries or overlapping intentional outages. | Planned and actual schedule reconciliation |
| AC-6 | Three independent, safe and attributable streams preserve committed observations and expose loss and uncertainty. | Schema, durability, operation and Parcel lineage, listener and acknowledgement evidence |
| AC-7 | An individual router can be abruptly interrupted and restored with the same JVM, Repeater lifecycle and sibling services intact. | Resource and continuity observations |
| AC-8 | Whole-Bridge interruption and return preserve Role and credentials across fresh Instances. No fault path assists healing. | External and framework lifecycle observations |
| AC-9 | Offline analysis separates functional effects, reported state, connectivity, convergence, costs and gaps. | Independently distinguish positive and negative aggregates, absent acknowledgement and communication failure with uncertain processing. Boolean false alone cannot establish destination failure. Compare regenerated facts. |
| AC-10 | Keep A/B unchanged. Separately demonstrate complete loss for W after independent confirmation, then equivalent network, address and alias restoration without restart, followed by at least W observing autonomous recovery. | Both run records, bounded transitions, identity and routing proof, partial-action reconciliation, independent recovery observations and terminal inventories |
| AC-11 | Exact-candidate review accounts for conformance, regressions, integration, provenance and unresolved gates independently of production acceptance. | Release recommendation and decision trace covering 9,843 vectors including 1,621 U conditions. Integrated feasibility remains open. Escalate genuine blockers. |
