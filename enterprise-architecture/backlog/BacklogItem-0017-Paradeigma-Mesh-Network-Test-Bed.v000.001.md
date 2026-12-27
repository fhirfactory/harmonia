<!-- Copyright (c) 2026 Mark Hunter. SPDX-License-Identifier: GPL-3.0-or-later -->

# Backlog Item: BL-0017 — Paradeigma 0.1.0: Mesh Network Test Bed

**Backlog Item ID:** BL-0017

**Backlog Item Revision:** 000.001

Proposed for Solution Architect review. Planning only. [Baseline, provenance and decisions](../implementation/bl-0017-release-governance.v000.001.md).

## Overview

### High-Level Synopsis of Effort

Extend Paradeigma with a reusable Docker Compose test bed that can observe the actual Mechane Mesh even when that Mesh cannot carry traffic.

### High-Level Synopsis of Activities

Define configurable deployments, build reusable participants and a test Bridge, generate autonomous traffic, control faults externally and correlate three independent evidence streams.

### High-Level Synopsis of Outcome

An operator can reproduce the intended workload and outage schedule, inspect what each observer actually saw and regenerate results offline after abrupt failures.

### High-Level Synopsis of Acceptance Criteria

Demonstrate the harness against known outcomes and a short authenticated 8 Java + 2 Python + 3 Bridge deployment. Prove both fault mechanisms and accurate classification including uncertainty. A correctly recorded Mechane failure can be a successful observation. Missing required test-bed capability precludes an unqualified pass.

## Context

The Solution Architect specified target `paradeigma-0.1.0/001`. Start from the [recorded BL-0016 source snapshot](../implementation/bl-0017-release-governance.v000.001.md#entry-state). Its dispensation does not transfer. Keep existing clinical simulations outside scope. No production modifications, BL-0016 Increment 3, network impairment injection, sustained campaigns, release or Git action. Independent release governance requires adjudication.

## Associated Requirements

- [Invariant 1](../../AGENTS.md#invariant-1-paradeigma-production-isolation) requires a one-way simulation leaf. Apply Invariants 6 and 7 to security and safe diagnostics.
- [Mechane Foundation](../continuum/application/application-component/466ad8f75a954c0581b5bba090443849.md#mechane-foundation), [Themis](../continuum/application/application-component/899d34ec491948b68aad09e507dea6d1.md) and [Architecture 1.1.50](../design/register/1.1.50/hcrl-1.1.50-001.complete.md) govern applicable production responsibilities. [Design](../implementation/bl-0017-design.v000.001.md) maps relevant axioms and limitations.
- Engineering justification comes from the [corrective register](../../docs/scratchpad/Mechane-Mesh-Corrective-06-disposition-matrix.md), especially Q14, Q15, Q18 and Q19. This assignment defines a test-support capability. No new accepted Continuum requirement is asserted.

## Expected / Associated Activity

Follow [increments 001–006](../implementation/bl-0017-implementation-plan.v000.001.md) under separate assignments. Add only the new Paradeigma subtree and its aggregation edge. Check all production modules for reverse dependencies, validate packaging, generated configuration and every affected consumer. Existing clinical modules receive regression coverage only. Return missing production contracts for separate adjudication before dependent work. Keep the [System Test Plan](../testing/plans/system-test-plan.md) gates intact.

## Expected Outcomes

Versioned configuration contracts, reproducible deployment generation, participant images, external CLI, fault controls, raw JSONL and regenerable analysis, operating and cleanup instructions, and a separate acceptance recommendation with exact candidate evidence.

## Acceptance Criteria

The [test plan](../testing/plans/paradeigma-mesh-test-plan.v000.001.md) owns the full case IDs. All suffixes below use the PARADEIGMA prefix.

| Criterion | Observable result | Verification / expected evidence |
| --- | --- | --- |
| AC-1 | New leaf builds independently of clinical implementations. Production contains no Paradeigma dependency, import, flag or behaviour. | ISOLATION-0001 graph, source and package inspection |
| AC-2 | Three contracts reject invalid input before mutation and generate repeatable, configurable topology with six domains and isolated planes. | CONFIG-0001 and DEPLOY-0001 input, failure and rendering comparisons |
| AC-3 | Real inherited Java plants, native Python and Bridge authenticate. Conductor operates through Mesh loss. | BINDING-0001 and CONTROL-0001 identity, denial and isolation traces |
| AC-4 | All four language directions and three interactions exercise all six domains autonomously. Acknowledged replies echo ID and checksum. Observe real Heartbeat separately. | TRAFFIC-0001 per-combination witnesses and negative controls |
| AC-5 | Separate seeds reproduce intentions without retries or accidental overlapping outages. | REPLAY-0001 schedule and intent comparisons |
| AC-6 | Three attributable JSONL streams survive termination and preserve uncertain effects without sensitive data. | EVIDENCE-0001 schema, durability and loss checks |
| AC-7 | Abrupt single-router loss and restoration preserve its JVM and other resources. | REPEATER-0001 independent witnesses |
| AC-8 | Abrupt whole-Bridge loss and timed return preserve Role and credentials across new runtime identities. Neither fault assists healing. | BRIDGE-0001 and CONTROL-0001 command and identity records |
| AC-9 | Offline regeneration correctly separates outcomes, state, recovery, resource cost and gaps. | ANALYSIS-0001 and OBSERVE-0001 independent expected results and charts |
| AC-10 | Short representative run verifies both faults, evidence completeness and terminal cleanup. | INTEGRATION-0001 and CLEANUP-0001 run inventory and release checks |
| AC-11 | Independent exact-candidate review covers regressions, integration, conformance, provenance and unresolved gates. | RELEASE-0001 decision and evidence reconciliation |
