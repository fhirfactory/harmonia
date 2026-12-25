<!-- Copyright (c) 2026 Mark Hunter. SPDX-License-Identifier: GPL-3.0-or-later -->

# Backlog Item: BL-0016 — Mechane Foundation

**Backlog Item ID:** BL-0016

**Backlog Item Revision:** 000.003

Architecture traceability revision for [1.1.49/001](../design/review/1.1.49/hcrl-1.1.49-001.pending.md).
Successor to [000.002](BacklogItem-0016-Mechane-Foundation.v000.002.md) for prospective planning.
Prior assignments and evidence retain their original revision. Separate assignment required.
Prospective software-0.0.4/001 remains a development and evidence target only.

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
The [reconciled proposal](../design/evidence/1.1.48/001/after/mechane-foundation-proposal.002.md)
applies the [Solution Architect dispositions](../design/evidence/1.1.48/001/before/ai-agent-tasks/UNRESOLVED-bl-0016-dispositions.md).
[HCRL 1.1.48/001](../design/register/1.1.48/hcrl-1.1.48-001.complete.md)
records the confirmed predecessor. Architecture 1.1.49 DR-2 supersedes the exact DR-12 class form.
DR-19 assigns file ownership to the plant. DR-20 supersedes the original
agent allocation with plant sharing and component-level enforcement.

[Software 0.0.2](../design/register/software-0.0.2/hcrl-software-0.0.2-001.complete.md#dr-9)
is restricted. [Kleio 0.0.3](../design/review/software-0.0.3/hcrl-software-0.0.3-001.pending.md)
remains pending. Preserve the [delivery roadmap](../implementation/harmonia-software-delivery-roadmap.md#roadmap)
and all outstanding verification obligations. No software release or acceptance is implied.

Feature-branch development and verification are permitted under DR-24 once
an applicable software assignment establishes design authority, baseline,
target and verification scope for the increment under the
[Software Development Praxis](../governance/software-development-praxis.md).
Resolve predecessor, integration and release sequencing before formal allocation.

Reference this ID, revision and exact specification locator in future Tasks, Reports
and software HCRLs. Carry forward actual prior results and recheck changed dependencies.
Stop affected work for unadjudicated architecture or missing authority.

Exclude Themis, Echo, Kleio and Kybernetes refactoring, Pegacorn framework import,
unassessed exploratory reuse, metamodel completion, Open Exchange Format, HCIM completion
or redesign, unaccepted healthcare composites and distributed communications.
ProcessingPlant, Workshop, MechaneErgon and MechaneWorker remain downstream.
Preserve plant-level replication separately from local concurrency. Plants,
MechaneErgon and MechaneWorker may publish and subscribe. Defer distributed
registration, routing, authorisation and delivery. Preserve individual tracking,
the configuration hierarchy and shared agents as downstream constraints.

## Associated Requirements

This technical foundation supports [Calliope model ownership](../continuum/application/application-component/466ad8f75a954c0581b5bba090443849.md#calliope-realisation),
[Topic](../continuum/application/data-object/9e2ffa9b4a1d4422a33c2a4bbcfc86ef.md)
and [AuditParcel origin](../continuum/application/data-object/fe1004a41192482bbf2bc1e2d2e505eb.md).
Preserve [Themis](../continuum/application/application-component/899d34ec491948b68aad09e507dea6d1.md),
[Kleio capture](../continuum/application/application-component/fefda110e2274884ad58906733606efd.md#kleio-agent-contract)
and [Kybernetes control](../design/register/1.1.42/hcrl-1.1.42-001.complete.md#dr-5).
Apply the [component model](../continuum/application/application-component/466ad8f75a954c0581b5bba090443849.md#mechane-foundation),
[PEP allocation](../continuum/application/application-component/899d34ec491948b68aad09e507dea6d1.md#mechane-enforcement),
[shared capture rules](../continuum/application/application-component/fefda110e2274884ad58906733606efd.md#mechane-capture)
and [individual tracking](../continuum/strategy/capability/ab05af1086b44ee3a866ff1beff76a5a.md#mechane-tracking).
No metamodel extension or runtime integration is in scope.

## Expected / Associated Activity

1. **ArchiMate integration · DR-4–7.** Import the existing 79-type
   `net.fhirfactory.harmonia.model.cim.archimate` package from
   [fhirfactory/harmonia-canonical-model](https://github.com/fhirfactory/harmonia-canonical-model/tree/3c03750a6863b2c48343c4fbe8c4e19fd846b6cf),
   branch `feature/hcim-candidate-model`, approved SHA
   `3c03750a6863b2c48343c4fbe8c4e19fd846b6cf`. Include verified cim.Element
   closure, sealed datatype family and identified 37 files where required,
   abstract CompositeBusinessElement and applicable tests, fixtures and resources.
   Retain final methods and public semantics. Preserve existing Harmonia core,
   including Content, InformationRepresentation and AuthorisationProfileItem.
2. **SoftwareComponent · 1.1.48 DR-7–13 as amended by 1.1.49 DR-1–4.**
   In Calliope-Models sequence 2A ProtectedResource, 2B OperationalStatusEnum,
   OperationalState and ConfigurationObject, then 2C abstract SoftwareComponent.
   Directly subclass ApplicationComponent. Keep extensions outside model.core
   and cim.archimate. Derive getConcept() from SoftwareComponentInstanceReference.
   Preserve lifetime identity, typed containment and local state ownership.
   Use the [Design Note](../implementation/bl-0016-increment-2-design-note.v000.001.md)
   and [Calliope plan](../testing/plans/calliope-test-plan.v000.001.md) subject to
   software review and issuance. Preserve MC-01–06 and DR-5 for downstream plans.
3. **MechaneSoftwareComponent · DR-14–23.** Establish top-level Maven module
   Mechane containing Mechane-Foundation. Directly subclass SoftwareComponent.
   Supply typed architectural associations, declarations, metrics, configuration
   and provider-independent integration contracts. Specify deferred host and
   shared-agent obligations with reviewable examples. Use no placeholder plant,
   fake services or concrete runtime dependencies. Defer ConfigManager, file
   loading, segment resolution, provisioning, binding, enforcement implementation,
   metric aggregation, publication, history, interpretation and incarnation mapping.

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
| AC-4 · I2 identity | A Topic endures independently. Each instance has a solution namespace, fully versioned Concept, distinct Role attribute and globally unique immutable UUID. Concept and Role are mandatory immutable Topics. | Reject missing Topics. Check getConcept() derives from the reference and Role changes neither identity nor authority. Compare version differences and round trips. Restart, replacement and replication create fresh UUIDs. Verify termination ends identity, history remains readable and no UUID is reused, resurrected or persisted for restart continuity. |
| AC-5 · I2 navigation | Zero or one parent fixed at initialisation and zero or more direct children. Both directions agree independently of child order. | Compile typed consumers. Instantiate and terminate children. Reject duplicate identities, sharing, cycles and live reparenting without corrupting either direction. |
| AC-6 · I2 state | Public OperationalState record has mandatory non-null OperationalStatusEnum status and optional String operationalStatusReason and operationalStatusDescription. The actor owns its actual condition. | Verify exactly UNKNOWN, INITIALISING, OPERATIONAL, DEGRADED, FAILED, STOPPING and STOPPED. Start every instance UNKNOWN. Distinguish requests, external availability and permission. Expiry cannot mutate local state. Check no universal transition machine. |
| AC-7 · I3 specialisation | Actor is usable through both ancestors. ApplicationFunction, ApplicationService and ApplicationInterface associations are independently typed, each zero to many. | Compile typed consumers. Exercise empty, multiple and shared definitions without duplicate relationship stores or containment. Review exactly one lifetime plant host, plant self-hosting and distinct immediate parent. Defer typed plant binding without a placeholder. |
| AC-8 · I3 declarations | Independent zero-to-many published Topic and subscription TopicMask collections retain existing version and matching semantics. | Exercise empty and independent directions, exact duplicate rejection, permitted overlapping masks and version-sensitive cases without transport. |
| AC-9 · I3 metrics | Each actor owns exactly one lifetime MetricsSet with component-specific metrics and typed governed identities, preferably Topic where appropriate. | Verify stable ownership and attribution for two instances fulfilling the same Concept. No aggregation or export dependency. |
| AC-10 · I3 dependencies | Mechane-Foundation depends only on Calliope among Harmonia modules. No reverse or circular paths through Mechane, Themis, Kleio or Kybernetes. | Inspect Maven reactor, direct and transitive graphs, signatures and bytecode. Exercise forbidden-edge fixtures including core to CIM and Calliope to providers. |
| AC-11 · Every increment | Existing Harmonia behaviour is preserved for the exact candidate. | Compare focused and integrated results to the established baseline, including Topic, identity, InformationUnit, Pragma and affected consumers. Map conformance and deviations to ACs. |
| AC-12 · I3 configuration | Every actor owns a strongly typed object derived from its configuration content, including its audit defaults. | Exercise isolated objects with distinct defaults. Review plant-owned file, Workshop segment and nested MechaneErgon and MechaneWorker segments against containment. Require no subordinate files or runtime loader. |
| AC-13 · I3 enforcement | Exactly one ThemisAgent per plant. Each actor including the plant has one or more PEPs using that agent. Themis governs authorisation and enforcement. | Verify contract cardinalities and per-PEP owner identity and applicable context. Review two actors sharing the agent without transferring grants or losing attribution. Defer provisioning and live binding. |
| AC-14 · I3 capture | Every actor can submit via exactly one shared KleioAgent per plant. True origin, component defaults and mandatory obligations survive sharing. | Review captures for two children with different priority and granularity. Check omitted and explicit parameters, original references and mandatory Themis capture despite lower requested priority. No Kleio implementation change. |
| AC-15 · I3 tracking | Kybernetes tracks every actor independently without granting execution authority or introducing bootstrap cycles. | Review contract examples distinguishing Concept, new and terminated instances, parent, host, state and metrics attribution. Record downstream incarnation reconciliation. No live control-plane change. |

For Increment 2 also verify the following as part of AC-6 and AC-11.

- PR-01–15 and OS-01–04 cover protected access, exchange, failure isolation and immutable actual condition.
- CO-01–02 and SC-01–29 cover configuration, identity, containment and lifecycle.
  Require stable wrappers, immutable snapshots, serialised opt-in change, closure of admission
  at termination and separate evidence of effective behaviour after failed application.
- SC-30–31 require real CDI execution including injection. Check production dependency scope
  against [DR-4](../design/review/1.1.49/hcrl-1.1.49-001.pending.md#dr-4).
  Permit only the Jakarta lifecycle annotations in production under that exception.
  Defer CDI child creation and parent binding. Preserve specialised deferred readiness.

Before any acceptance submission run component/unit, solution-wide regression and integration
tests and applicable architecture checks against the integrated candidate. Record commands,
environment, source, scope and PASS, FAIL, TIMEOUT, STALLED or UNRESOLVED results.
Identify unexecuted tests separately. Missing or failed required evidence and deferred
criteria require explicit Solution Architect treatment. A local increment check cannot
establish software acceptance.
