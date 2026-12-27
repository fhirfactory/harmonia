<!-- Copyright (c) 2026 Mark Hunter. SPDX-License-Identifier: GPL-3.0-or-later -->

# Backlog Item: BL-0016 — Mechane Foundation

**Backlog Item ID:** BL-0016

**Backlog Item Revision:** 000.006

**Consequential planning revision** following the [Solution Architect allocation](../design/review/paradeigma-0.1.0/hcrl-paradeigma-0.1.0-001.pending.md#planning-baseline). Retain the architectural basis in [1.1.50/001](../design/register/1.1.50/hcrl-1.1.50-001.complete.md).
Successor to [000.005](BacklogItem-0016-Mechane-Foundation.v000.005.md).
[Software review](../design/review/software-0.0.4/hcrl-software-0.0.4-001.pending.md)
retains prior assignment bases. Separate issuance required for each increment.

## Overview

### High-Level Synopsis of Effort

Represent solution architecture, realised software structure and operational participation at three distinct levels while keeping Calliope independent of operational frameworks.

### High-Level Synopsis of Activities

Preserve HCIM, add reusable Calliope values, configuration declarations and environment access, then establish both realised bases,
configured plant composition, supervision and metrics in separately verified increments.
Coordinate the allocated Mesh, runtime and security work within BL-0016 after BL-0017 Increment 001. Containment depends on separate architectural acceptance.

### High-Level Synopsis of Outcome

Consumers can navigate components and engineering capabilities through approved typed contracts without starting services or inferring runtime authority.

### High-Level Synopsis of Acceptance Criteria

Demonstrate model fidelity, identity and containment integrity, explicit state semantics, typed operational associations, acyclic dependencies and preservation of the integrated solution. Report each unmet criterion.

Verify declaration fidelity, strict environmental lookup and diagnostic privacy.

## Context

[DR-9](../design/review/software-0.0.4/hcrl-software-0.0.4-001.pending.md#dr-9)
extends only 2A. Preserve the returned candidate and its earlier verification.
These additions require no existing consumer changes. Recheck affected consumers.
Exclude specialised component files, loaders, managers, XML binding, checksum
calculation or verification, signatures, runtime identity resolution, HA,
replication, Kubernetes, overrides and dynamic reconciliation from 2A.

[Architecture 1.1.48](../design/register/1.1.48/hcrl-1.1.48-001.complete.md)
and [1.1.49](../design/register/1.1.49/hcrl-1.1.49-001.complete.md) supply the predecessor decisions.
[Adjudicated changes](../design/register/1.1.50/hcrl-1.1.50-001.complete.md)
move SoftwareComponent, transfer metrics ownership and advance deferred runtime scope.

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

Exclude redesign of HCIM, clinical composites, Open Exchange Format, Pegacorn
imports and generic orchestration. Distributed delivery and new persistence remain excluded outside the explicitly allocated Mesh work and separately approved containment scope. Provider
refactors require separate assignments. Their outcomes remain gates where specified.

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
Preserve the native metamodel. Use [Design Note 000.005](../implementation/bl-0016-increment-2-design-note.v000.005.md)
for the agreed 2A contracts and later engineering options. Supplied declarations
remain separate from immutable effective configuration. Plant file ownership and
Themis authority remain unchanged. No new architectural requirement is introduced.

## Expected / Associated Activity

1. **ArchiMate integration · DR-4–7.** Retain the imported 79-type
   `net.fhirfactory.harmonia.model.cim.archimate` package from
   [fhirfactory/harmonia-canonical-model](https://github.com/fhirfactory/harmonia-canonical-model/tree/3c03750a6863b2c48343c4fbe8c4e19fd846b6cf),
   branch `feature/hcim-candidate-model`, approved SHA
   `3c03750a6863b2c48343c4fbe8c4e19fd846b6cf`. Preserve verified cim.Element
   closure, sealed datatype family and identified 37 files where required,
   abstract CompositeBusinessElement and applicable tests, fixtures and resources.
   Retain final methods and public semantics. Preserve existing Harmonia core,
   including Content, InformationRepresentation and AuthorisationProfileItem.
2. **2A · Calliope.** JDK-only ProtectedResource, actual condition, configuration base
   and generic heartbeat data. No provider or lifecycle dependency. AC-6 value subset and AC-11.
   Add ConfigurationFile, SolutionOwner and SoftwareComponentConfigurationFile
   in model.configuration and HarmoniaEnvironmentProperties in frameworks.configuration.
   Verify AC-19 and AC-20 without altering ConfigurationObject or introducing new dependencies.
3. **2B · Mechane-Foundation.** Establish module and ordinary SoftwareComponent.
   Verify AC-4–6,10–11 including container-created roots with real context input.
   Explicit parent fixtures establish graph outcomes only. No service provider needed.
4. **3A · Operational composition.** Establish MechaneSoftwareComponent, four concrete
   specialisations, host, typed associations, declarations, configured CDI assembly,
   plant resources and registry. Define every port and verify AC-7–8,10–16. After
   port definition separately assign downstream adapters, then bind real Kybernetes,
   Themis, Kleio and Echo in composition. Require actual WildFly/Camel integration.
   Verify startup through INITIALISING only until 3B. If concrete providers require
   supervision or metrics, leave those live gates open and re-run after 3B/3C.
5. **3B · Supervision.** Add the seven [protected activity operations](../implementation/bl-0016-increment-2-design-note.v000.002.md#activity)
   to MechaneSoftwareComponent. Use one immutable process-name/execution-UUID Topic
   per execution. Preserve the original method flow on suspension. Prefer managed
   virtual threads subject to WildFly/CDI proof. Retain the concurrency slot for true.
   For false, release it and reacquire before continuing. Event waits default to false.
   Signal all current exact-Topic waiters in the plant without storing signals.
   Prevent lost wakeups, allow coalescing, recheck conditions and cancel on termination. Keep signalling independent
   of Camel and Artemis. Exclude suspension and external waits under shared locks
   including ProtectedResource callbacks. Add watchdog and heartbeat behaviour
   with real plant resources. Repeat 3A with assessment, enforcement and live
   provider outcomes. AC-6,11,13–17. Never substitute a permissive provider.
6. **3C · Metrics.** Bind real Kybernetes ownership, measure concurrent capture,
   calculate and report. AC-9,11,15,18. Repeat complete integrated candidate.
   No BL-0016 completion with open provider obligations absent explicit disposition.
7. **Downstream.** Keep Petasos transport, unrelated routing, Artemis and Paradeigma demonstration separately scoped. Preserve all existing System due points.

### Coordinated production increments on resumption

The [accepted readiness assessment](../design/evidence/paradeigma-0.1.0/001/after/bl-0017-planning-readiness.v000.001.md) supplies the four capability descriptions, owner boundaries, findings and verification obligations. Its assignments are increments within this item. The [agreed sequence](../design/review/paradeigma-0.1.0/hcrl-paradeigma-0.1.0-001.pending.md#planning-baseline) controls resumption. Preserve prior increment identities, acceptance standing and outstanding checks. No new item, release target or authority to start follows.

| Allocated work | Correspondence and verification before claiming the capability |
| --- | --- |
| Authentic ProcessingPlant deployment and provider integration | Coordinate 3A–3C and [DR-11 provider findings](../design/evidence/paradeigma-0.1.0/001/after/bl-0017-provider-readiness.v000.001.md). Demonstrate WildFly Bootable CDI ownership, legitimate bootstrap, managed Moirai execution, real Kybernetes, Themis, Kleio and Echo bindings, denial and cleanup. Preserve Foundation dependency isolation and BL-0017 AC-3. |
| Mesh participant discovery and forwarding | Under [DR-8](../design/review/paradeigma-0.1.0/hcrl-paradeigma-0.1.0-001.pending.md#dr-8) and [DR-9](../design/review/paradeigma-0.1.0/hcrl-paradeigma-0.1.0-001.pending.md#dr-9), demonstrate authenticated Python resolution and current eligible forwarding across shared and distinct Bridges. Preserve domain, original endpoint identities, transport and placement transparency, all language directions and DR-10 response semantics. Verify affected native and Python consumers. BL-0017 AC-4 remains gated. |
| Autonomous supervision and passive observation | Coordinate 3B–3C with [DR-12](../design/evidence/paradeigma-0.1.0/001/after/bl-0017-supervision-readiness.v000.001.md) and the [DR-13 allocation](../design/evidence/paradeigma-0.1.0/001/after/bl-0017-observation-capability-allocation-and-readiness.v000.001.md). Demonstrate independent component watchdogs, collective assessment, autonomous renewal and recovery, passive reads and authorised evidence correlation. Correct mutating observations. Preserve state, metrics, diagnostic and audit ownership and BL-0017 AC-6/9. |
| Emergency Security Containment and specialised resource control | Subject to separate acceptance of [Architecture 1.1.53/001 scope](../design/evidence/paradeigma-0.1.0/001/after/mechane-security-containment-change-proposal.v000.001.md). Prove Themis authority, local precedence, persistence, reconciliation, safe supervision and protected MeshRepeater resource ownership under concurrency. Category A induction stays in Paradeigma. Preserve BL-0017 AC-7. |

Retain the linked assessments in full. Verify these outcomes alongside existing criteria, including AC-11 and applicable integrated checks. Keep defect correction in production and simulation in Paradeigma. Production completion alone cannot discharge the [BL-0017 verification obligations](../testing/plans/paradeigma-mesh-test-plan.v000.006.md) or replace the pinned DR-5 dependency.

## Expected Outcomes

Calliope can represent mutable supplied declarations and read explicitly requested
environment values independently of file processing and runtime composition.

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
| AC-7 · I3 specialisation | Actor is usable through both ancestors. ApplicationFunction, ApplicationService and ApplicationInterface associations are independently typed, each zero to many. | Compile typed consumers. Exercise empty, multiple and shared definitions without duplicate relationship stores or containment. Review exactly one lifetime plant host, plant self-hosting and distinct immediate parent. Exercise actual typed host binding in 3A. |
| AC-8 · I3 declarations | Independent zero-to-many published Topic and subscription TopicMask collections retain existing version and matching semantics. | Exercise empty and independent directions, exact duplicate rejection, permitted overlapping masks and version-sensitive cases without transport. |
| AC-9 · I3 metrics | Plant KybernetesAgent owns exactly one MetricsSet per actor lifetime with component-specific metrics and typed governed identities, preferably Topic where appropriate. | Verify stable ownership and attribution for two instances fulfilling the same Concept. Include self and verify direct capture through final drain. |
| AC-10 · I3 dependencies | Mechane-Foundation depends only on Calliope among Harmonia modules. No reverse or circular paths through Mechane, Themis, Kleio or Kybernetes. | Inspect Maven reactor, direct and transitive graphs, signatures and bytecode. Exercise forbidden-edge fixtures including core to CIM and Calliope to providers. |
| AC-11 · Every increment | Existing Harmonia behaviour is preserved for the exact candidate. | Compare focused and integrated results to the established baseline, including Topic, identity, InformationUnit, Pragma and affected consumers. Map conformance and deviations to ACs. |
| AC-12 · I3 configuration | Every actor owns a strongly typed object derived from its configuration content, including its audit defaults. | Exercise isolated objects with distinct defaults. Review plant-owned file, Workshop segment and nested MechaneErgon and MechaneWorker segments against containment. Exercise actual segment resolution without subordinate files. |
| AC-13 · I3 enforcement | Exactly one ThemisAgent per plant. Each actor including the plant has one or more PEPs using that agent. Themis governs authorisation and enforcement. | Verify contract cardinalities and per-PEP owner identity and applicable context. Review two actors sharing the agent without transferring grants or losing attribution. Verify live binding and expiry. |
| AC-14 · I3 capture | Every actor can submit via exactly one shared KleioAgent per plant. True origin, component defaults and mandatory obligations survive sharing. | Review captures for two children with different priority and granularity. Check omitted and explicit parameters, original references and mandatory Themis capture despite lower requested priority. Prove live binding through separately assigned integration. |
| AC-15 · I3 tracking | Kybernetes tracks every actor independently without granting execution authority or introducing bootstrap cycles. | Review contract examples distinguishing Concept, new and terminated instances, parent, host, state and metrics attribution. Verify control generation changes without identity change, rejection of stale control and fresh identity on replacement. |
| AC-16 · 3A composition | One plant, CDI container, CamelContext and context tuple per JVM. | PLANT, REG, CFG and BIND demonstrate configured startup, authority, safe forwarding and failure cleanup. |
| AC-17 · 3B supervision | Component-owned execution, assessed readiness and correlated observations. Kybernetes observes timed, event and blocking suspension without directing execution. | ACT-0001–0011 prove identity, preserved frames, context, lock safety and race handling. Retain EXEC, WATCH and HEART under saturation, timeout, cancellation and restart. |
| AC-18 · 3C reporting | Bounded attributed loss-aware capture and immutable calculated reports. | MET and STAT with measured overhead, retry, partial drain and abrupt loss. |
| AC-19 · I2A configuration declarations | Three extensible mutable classes preserve owner, inherited file metadata, independent declaration version, supplied checksum and distinct Concept and Role Topics without universal RDN constraints. Effective configuration remains unchanged. | CF-01–04, CO regression, inspect no-arg construction, conventional accessors, inheritance and semantic class and field JavaDoc. |
| AC-20 · I2A environmental property access | JDK-only locale-independent key normalisation. Mandatory Strings reject empty and whitespace-only input. Optional Strings preserve every supplied value verbatim. Only absent keys use optional defaults. Missing mandatory keys, malformed Boolean, Integer or type-safe Enum values and access failures produce explicit safe failures. | ENV-01–07, typed consumer compilation, controlled environment probes, dependency and diagnostic disclosure checks. |

[Calliope 000.005](../testing/plans/calliope-test-plan.v000.005.md) adds CF and ENV to the active HB coverage and preserves PR-01–15,
OS-01–04, CO-01–02 and SC-01–31 including both real CDI cases, stable wrappers,
serialised opt-in change without shared locks across external waits and effective failure evidence under AC-4–6 and AC-11.
[Mechane 000.001](../testing/plans/mechane-test-plan.v000.001.md) adds runtime cases
and preserves MC-01–06. Verify graph and provider independence at every increment.

Before any acceptance submission run component/unit, solution-wide regression and integration
tests and applicable architecture checks against the integrated candidate. Record commands,
environment, source, scope and PASS, FAIL, TIMEOUT, STALLED or UNRESOLVED results.
Identify unexecuted tests separately. Missing or failed required evidence and deferred
criteria require explicit Solution Architect treatment. A local increment check cannot
establish software acceptance.
