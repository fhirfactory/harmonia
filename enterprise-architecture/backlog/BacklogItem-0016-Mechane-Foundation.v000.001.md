<!-- Copyright (c) 2026 Mark Hunter. SPDX-License-Identifier: GPL-3.0-or-later -->

# Backlog Item: BL-0016 — Mechane Foundation

**Backlog Item ID:** BL-0016

**Backlog Item Revision:** 000.001

**For Solution Architect review.** Software delivery target unassigned. Implementation requires separate authority.

## Overview

### High-Level Synopsis of Effort

Represent solution architecture, realised software structure and operational participation at three distinct levels while keeping Calliope independent of operational frameworks.

### High-Level Synopsis of Activities

Integrate the specified ArchiMate model and required foundations, specialise ApplicationComponent as SoftwareComponent in Calliope, then specialise SoftwareComponent in Mechane. Verify each increment separately.

### High-Level Synopsis of Outcome

Consumers can navigate components and engineering capabilities through approved typed contracts without starting services or inferring runtime authority.

### High-Level Synopsis of Acceptance Criteria

Demonstrate model fidelity, identity and containment integrity, explicit state semantics, typed operational associations, acyclic dependencies and preservation of the integrated solution. Report each unmet criterion.

## Context

[Architecture 1.1.47](../design/register/1.1.47/hcrl-1.1.47-001.complete.md) is the preparation baseline.
The [change proposal](../design/evidence/1.1.48/001/after/mechane-foundation-proposal.md)
and [pending HCRL](../design/review/1.1.48/hcrl-1.1.48-001.pending.md) require adjudication.
[Software 0.0.2](../design/register/software-0.0.2/hcrl-software-0.0.2-001.complete.md#dr-9)
is restricted. [Kleio 0.0.3](../design/review/software-0.0.3/hcrl-software-0.0.3-001.pending.md)
remains pending. Preserve the [delivery roadmap](../implementation/harmonia-software-delivery-roadmap.md#roadmap)
and all outstanding verification obligations. No software iteration, release or acceptance is implied.

Before each increment, establish applicable accepted design, precise contracts,
software assignment, baseline, target and verification scope under the
[Software Development Praxis](../governance/software-development-praxis.md).
Reference this ID, revision and exact specification locator in future Tasks, Reports
and software HCRLs. Carry forward actual prior results and recheck changed dependencies.
Stop affected work for unadjudicated architecture or missing authority.

Exclude Themis, Echo, Kleio and Kybernetes refactoring, Pegacorn framework import,
unassessed exploratory reuse, metamodel completion, Open Exchange Format, HCIM completion
or redesign, unaccepted healthcare composites and distributed communications.
ProcessingPlant, Workshop, MechaneErgon and MechaneWorker remain downstream.
Preserve individual Kybernetes tracking, per-actor state, metrics, configuration and
one or more Themis agents, one Kleio agent per plant, plant-level replication distinct
from local concurrency, and publication/subscription support for plants, MechaneErgon
and MechaneWorker as future constraints.

## Associated Requirements

This technical foundation supports [Calliope model ownership](../continuum/application/application-component/466ad8f75a954c0581b5bba090443849.md#calliope-realisation),
[Topic](../continuum/application/data-object/9e2ffa9b4a1d4422a33c2a4bbcfc86ef.md)
and [AuditParcel origin](../continuum/application/data-object/fe1004a41192482bbf2bc1e2d2e505eb.md).
Preserve [Themis](../continuum/application/application-component/899d34ec491948b68aad09e507dea6d1.md),
[Kleio capture](../continuum/application/application-component/fefda110e2274884ad58906733606efd.md#kleio-agent-contract)
and [Kybernetes control](../design/register/1.1.42/hcrl-1.1.42-001.complete.md#dr-5).
The new hierarchy and framework responsibilities are proposed under DR-1–3.
No existing requirement is claimed to mandate these Java types.

## Expected / Associated Activity

1. **ArchiMate integration · DR-4–7.** Pin the approved revision of
   [fhirfactory/harmonia-canonical-model](https://github.com/fhirfactory/harmonia-canonical-model/tree/feature/hcim-candidate-model),
   branch `feature/hcim-candidate-model`. Compare with reviewed `3c03750a6863b2c48343c4fbe8c4e19fd846b6cf`.
   Inventory `net.fhirfactory.harmonia.model.cim.archimate`, required cim.Element closure,
   generic fixtures, resources and tests. Reuse Harmonia core. Review deviations before import.
2. **SoftwareComponent · DR-7–13.** Extend ApplicationComponent in Calliope with typed
   Concept, instance identity, Parent, SubComponents and OperationalState. Reconcile Topic,
   SoftwareComponentInstanceReference, Element traversal and existing state concepts before
   adding types. Document any approved semantic gap and enforce the agreed lifecycle.
3. **MechaneSoftwareComponent · DR-7 and DR-14–23.** Extend SoftwareComponent in
   Mechane. Expose approved typed associations only. For unavailable frameworks document
   the missing contract, responsible owner and proposed binding point. Seek explicit
   disposition of each gap. Never use dummy agents, fabricated state or untyped substitutes.

## Expected Outcomes

Each increment yields a separately identifiable candidate, documented public and failure
behaviour, focused tests, dependency evidence and a criterion-indexed report. Apply the
[Implementation Guide](../implementation/Harmonia-Implementation-Guide-Philosophy.md).
Maintain the applicable test specification under [System Test Plan](../testing/plans/system-test-plan.md)
governance. Keep execution evidence with its software iteration.

## Acceptance Criteria

| Criterion | Observable result | Verification / expected evidence |
| --- | --- | --- |
| AC-1 · I1 provenance | Every imported source, test and resource maps to a reviewed revision and authorised scope. | Repository, branch, full SHA, source and destination paths, content comparisons, licences, adjustments and exclusion inventory. |
| AC-2 · I1 fidelity | Native type inventory, ancestry, constructors, digest matching, aspects, relationships, traversal and references retain source behaviour. | Paired source and destination results including invalid references, duplicate identifiers, cycles, shared containment and datatype constraints. Explain every difference. |
| AC-3 · I1 closure | Clean Java 21 build with existing core, no duplicate classes, clinical composites or reverse core dependency. | Compile and test from a clean destination without the sibling checkout on its classpath. Inspect bytecode, dependency graph, packaged classes and resource availability. |
| AC-4 · I2 identity | Typed Concept and instance reference agree. Exact versions survive round trips. | Exercise same display name with differing versions, namespaces and UUIDs, malformed input and approved unbound cases. Verify equality and hash semantics. |
| AC-5 · I2 navigation | Parent and direct typed children agree with root traversal. Invalid edits leave a valid graph intact. | Compile typed consumers. Exercise root, leaf, siblings, multiple levels, duplicates, self/ancestor cycles, sharing and approved move or rejection rules. |
| AC-6 · I2 state | Each component exposes its approved state. Missing or stale evidence cannot establish permission or health. | Test initial, valid, invalid, unknown and restart cases against the approved transition and observation mapping. Distinguish aggregate status. |
| AC-7 · I3 specialisation | A Mechane actor is usable through both ancestors. Host, functions, services and interfaces preserve distinct typed meanings. | Compile fixtures without casts or raw collections. Verify cardinality, missing host and sharing rules without a live plant. |
| AC-8 · I3 Topics | Published and subscribed views are independently navigable. | Test publish-only, subscribe-only, overlap, duplicates and version cases under the agreed matching rules. No transport required. |
| AC-9 · I3 ownership | Each actor has its own metrics, state, configuration/file correspondence and one or more Themis agent associations under approved binding rules. | Compare two actors, verify isolation and invalid associations including absent agents. No file access, authorisation or runtime activation by model inspection. |
| AC-10 · I3 dependencies | No Calliope path to Mechane or operational implementations. No cycle through Themis, Kleio or Kybernetes. | Inspect reactor, transitive dependencies, public signatures and bytecode. Exercise structural checks with forbidden-edge fixtures. List each deferred integration and disposition. |
| AC-11 · Every increment | Existing Harmonia behaviour is preserved for the exact candidate. | Compare focused and integrated results to the established baseline, including Topic, identity, InformationUnit, Pragma and affected consumers. Map conformance and deviations to ACs. |

Before any acceptance submission run component/unit, solution-wide regression and integration
tests and applicable architecture checks against the integrated candidate. Record commands,
environment, source, scope and PASS, FAIL, TIMEOUT, STALLED or UNRESOLVED results.
Identify unexecuted tests separately. Missing or failed required evidence and deferred
criteria require explicit Solution Architect treatment. A local increment check cannot
establish software acceptance.
