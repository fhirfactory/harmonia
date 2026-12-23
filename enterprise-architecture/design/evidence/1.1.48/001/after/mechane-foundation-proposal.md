<!-- Copyright (c) 2026 Mark Hunter. SPDX-License-Identifier: GPL-3.0-or-later -->

# Mechane Foundation — architecture change proposal

**BL-0016 · Architecture 1.1.48/001 · proposed for review only**

[Instruction](../before/ai-agent-tasks/UNRESOLVED-bl-0016-mechane-foundation.md) · [Decision Review Log](../../../../review/1.1.48/hcrl-1.1.48-001.pending.md) · [Work specification](../../../../../backlog/BacklogItem-0016-Mechane-Foundation.v000.001.md)

## Origin and authority

Codex inspected `feature/BL-0016-Mechane-Foundation` at
`bf9a981ae305b2f7a9ef84327f9a26264b89a032` on 23 December 2026.
The index and tracked worktree were clean. The only untracked inputs were
the unrelated 1.1.45/001 Stage B Task and Report identified in this iteration's Report.
The [root](../../../../../../architecture-release.json) records 1.1.47 following 1.1.46.
[Registered 1.1.47](../../../../register/1.1.47/hcrl-1.1.47-001.complete.md)
governs Themis integrity reporting. No existing 1.1.48 review, evidence or registration
was found at entry. The next patch identifies this proposal only.

Apply [Governance](../../../../../governance/architecture-governance.md),
[Review Praxis §§1–3](../../../../../governance/architecture-review-praxis.md),
[Provenance](../../../../../governance/architecture-change-provenance.md)
and [Release Policy](../../../../../governance/architecture-release-policy.md).
Recheck the immediate baseline before application. Any authorised ADD must follow
[representation](../../../../../governance/continuum-representation.md) and
[incorporation](../../../../../governance/continuum-incorporation-praxis.md).
No Archi submission, round trip, allocation or publication is involved here.

Backlog allocations run through BL-0015 revision 000.003. The assignment supplies BL-0016.
Under the [Software Development Praxis](../../../../../governance/software-development-praxis.md)
the last formal [software-0.0.2 acceptance](../../../../register/software-0.0.2/hcrl-software-0.0.2-001.complete.md#dr-9)
is restricted to isolated synthetic engineering. Tag `software/v0.0.2` resolves to
`e63dc3b31d98bf796a0e14d120bf6b297383980a`, an ancestor of HEAD.
[BL-0015 software-0.0.3/001](../../../../review/software-0.0.3/hcrl-software-0.0.3-001.pending.md)
remains pending with verification and dependency questions. The
[roadmap](../../../../../implementation/harmonia-software-delivery-roadmap.md#roadmap)
assigns 0.0.4 to Mneme/Mnemosyne and the integrated Paradeigma gate before 0.0.5.
Preserve K01–K13 and [System obligations](../../../../../testing/plans/system-test-plan.md)
at their governed due points. The Maven 0.1.0-SNAPSHOT line and earlier
[development acceptance](../../../../register/software-0.1.0/hcrl-software-0.1.0-014.complete.md)
do not allocate BL-0016. Its placement, predecessor at assignment and version remain open.

## Proposed architectural delta

A solution description can identify a modular, replaceable unit that encapsulates
application behaviour behind interfaces without identifying a running instance.
A library can describe an instance and its parts without running infrastructure.
Operational participation adds separate obligations. Requiring every architectural
component to carry agents would couple design models to deployment and force
non-operating library objects to assert false operational facts.

| Level in specialisation order | Proposed owner and meaning | Boundary |
| --- | --- | --- |
| ApplicationComponent | [Calliope-Models](../../../../../continuum/application/application-component/466ad8f75a954c0581b5bba090443849.md#calliope-realisation), existing ArchiMate representation | Preserve native meaning and the supplied ApplicationElement ancestry. No mandatory runtime identity or deployment. |
| SoftwareComponent extends ApplicationComponent | Calliope-Models, component of a library or realised solution | Typed concept, instance reference, parent, direct subcomponents and operational state. Independent of service providers. |
| MechaneSoftwareComponent extends SoftwareComponent | Mechane engineering framework, individually accountable operational participant | Adds typed capability descriptions and associations. A declaration alone cannot establish registration, health, permission or execution. |

Propose capturing the model responsibility against Calliope and the engineering
rules as governed design guidance subject to the HCRL. The
[type catalogue](../../../../../governance/continuum/type-catalogue.json)
contains native ApplicationComponent. Neither proposed subtype has an established
catalogue entry. Java inheritance alone creates no Continuum specialisation,
canonical ID, relationship, new deployable or tenth core subproject.
If formal metamodel extension or independent architectural elements are wanted,
establish classification, identity, ownership and projection impacts before ADD.
No existing Mechane or ProcessingPlant definition was located by those names in the Continuum.

## Increment 1 source assessment

Inspected the clean local checkout of [fhirfactory/harmonia-canonical-model at 3c03750](https://github.com/fhirfactory/harmonia-canonical-model/tree/3c03750a6863b2c48343c4fbe8c4e19fd846b6cf).
Local `feature/hcim-candidate-model` and its cached origin ref both resolve to
`3c03750a6863b2c48343c4fbe8c4e19fd846b6cf`. No live remote-tip claim.
This is a proposed comparison point, with no imported artefacts or inferred upstream acceptance.
Both POMs target Java 21. Upstream uses JUnit Jupiter 5.10.2 and carries a GPLv3 licence text.
Verify rights, notices, source decisions and exact reviewed revision before copying.

Paths below are under `src/{main,test}/java/net/fhirfactory/harmonia/model/`.
Counts describe tracked source at the pin. Closure is a static assessment pending build proof.

| Source | Candidate treatment and reason |
| --- | --- |
| main `cim/archimate/**` | Preserve all 79 Java files. ApplicationComponent supports empty and ElementDigest construction. HierarchyTest enumerates the exact package and checks core bytecode for reverse CIM dependencies. Place new subtypes outside both the native package tree and model.core. |
| main `cim/` | Element traverses containment and validates local references and Relationship. Include ElementDigest, ElementDigestEntry, ElementValidationException, LocalIdentifier, InternalReference, Local, Current, Snapshot and DataConceptAspect with Element. Current and Snapshot depend on InformationUnitReference. Preserve their distinct meanings. |
| main `cim/datatypes/` | Relationship and DataConceptAspect need Coding and Period. Their sealed DataValue permits list, metadata and helper references reach all 37 files by name. Verify actual required closure and preserve constraints. Stripping permits or aspects would alter semantics. Review this breadth before import. |
| main `cim/CompositeBusinessElement.java` | Generic abstract BusinessElement used in hierarchy assertions and test fixtures. Recommend preserving it for this purpose subject to separate approval. Exclude Patient, Encounter, CarePlan, PractitionerRole and composite tests. |
| main `core/` | Reuse Harmonia in place. Of 120 source files compared by relative path, 117 matched byte for byte. Content, InformationRepresentation and AuthorisationProfileItem differed. Do not overwrite them. Prove compatibility of actual dependencies including Topic, TopicMask, InformationUnitReference, InformationVocabulary and transitive use. |
| test `cim/` and `cim/datatypes/` | Review all 10 top-level and 23 datatype Java files for applicable assertions and fixtures. Preserve hierarchy, relationship, element inspection, references, digest, aspect and datatype checks. FhirR5CorrespondenceTest reads the three fhir-r5 TSVs under the corresponding test resources path. Verify fixture licensing and retain test-only status. |

Require a source-to-destination manifest with revision, paths, content checks,
licence, exclusions, deviations and reasons. Compare upstream and destination results
under equivalent conditions. A failing fixture or additional dependency requires
investigation before widening scope or changing an assertion.

## Increment 2 information semantics

[Topic](../../../../../continuum/application/data-object/9e2ffa9b4a1d4422a33c2a4bbcfc86ef.md)
and [Calliope's audit model](../../../../../continuum/application/application-component/466ad8f75a954c0581b5bba090443849.md#calliope-audit-parcel)
support reuse. In Harmonia's `calliope/src/main/java/net/fhirfactory/harmonia/model/core/`,
`operations/entity/datatypes/SoftwareComponentInstanceReference` binds solutionName,
complete versioned Topic and UUID. Derive Concept from that reference where present.
`naming/Topic.equals` compares ordered qualifiers and values only. Two references
with the same solution, UUID and display name but different entry versions remain
distinct. Use exact reference equality for instance lookup. Keep local identifiers,
canonical architecture IDs, service names and process incarnations separate.

Propose a single containment tree per root. Direct typed children feed Element's
collectChildren hook once in declared order. Parent navigation is inverse only.
Element.children is final and generic, so expose a distinct typed view. Validate
the whole root for cycles, shared containment and duplicate local identifiers.
Decide separately how to reject duplicate instance identities across distinct objects,
whether detached definitions are allowed and how reparenting preserves both directions.

No equivalent general Calliope OperationalState was identified. In
`kybernetes/kybernetes-api`, ComponentIdentity adds incarnation,
ComponentObservation qualifies Availability by source and lifetime, and OperationalStatus
assesses overall service status. Importing those types reverses dependency direction.
Propose representing a component's own lifecycle condition with explicit uncertainty.
A stale observation cannot imply readiness, a processing grant or service loss.
Agree the vocabulary, transition owner and observation mapping before defining a type.
Preserve [Kybernetes state reconciliation](../../../../register/1.1.42/hcrl-1.1.42-001.complete.md#dr-5).

## Increment 3 operational boundary

| Typed access proposed | Meaning and deferred responsibility |
| --- | --- |
| Hosting ProcessingPlant | Resolve a typed host association independently of containment. Decide how the plant itself is represented before binding. No placeholder plant. |
| ApplicationFunction, ApplicationService, ApplicationInterface | Distinguish performed behaviour, exposed service and access point. References may be shared without introducing extra containment. No dispatcher or endpoint. |
| Published and subscribed Topics | Keep directional sets independent, including the same Topic in both. Decide version matching and TopicMask selection separately. No broker, subscriptions or delivery. |
| Metrics set | Per-instance attribution and ownership. Collection, aggregation and export remain downstream. |
| Configuration object and associated file | Preserve typed correspondence and ownership. Loading, secrets, reload and filesystem policy remain downstream. |
| One or more Themis agents | Per-component associations. Themis retains policy and authorisation. Missing bindings confer no permission. |

**Downstream decisions from Task §6.** Kybernetes tracks every MechaneSoftwareComponent
individually. Each owns its metrics set, state, configuration and one or more Themis
agents. Each ProcessingPlant has a single Kleio agent. Replication occurs at plant
level. More local workers do not constitute another distributed replica.
ProcessingPlant, MechaneErgon and MechaneWorker can each publish and subscribe.
Workshop is also a future specialisation. No further hierarchy or Workshop messaging
rule follows. None of the four is delivered here.

### Preventing circular dependencies

Propose only Mechane foundation → Calliope for the new production dependency.
A future composition layer can depend on both the foundation and provider APIs,
binding approved contracts from outside. No concrete provider in a public signature,
transitive dependency, static initialiser or callback factory. No new adapter now.
Observed POM references below motivate the risk analysis, without granting architecture authority.

| Possible cycle if providers later adopt Mechane | Proposed break and remaining question |
| --- | --- |
| Mechane → themis-satellite → themis-core → Mechane | Keep agent associations provider-independent. Map to [Themis](../../../../../continuum/application/application-component/899d34ec491948b68aad09e507dea6d1.md) outside the model. Decide how multiple associations select policy without bypassing host-local enforcement. |
| Mechane → kleio-core → themis-core → Mechane | Bind one agent at the plant. Preserve the actual component origin on every capture. [Kleio](../../../../../continuum/application/application-component/fefda110e2274884ad58906733606efd.md#kleio-agent-contract) obtains component/module defaults at instantiation. Resolve differing child priority and granularity defaults explicitly before sharing. |
| Mechane → kybernetes-api → themis-api → Mechane, or a direct reverse edge from an agent | Bind observations downstream using reference plus incarnation. Kybernetes owns control. Preserve [Themis reporting](../../../../register/1.1.47/hcrl-1.1.47-001.complete.md#dr-1) and independent signal verification. Decide bootstrap order so registration and permission cannot wait indefinitely on each other. |

### Axiom checks and application boundary

The [canonical principles](../../../../../governance/architectural-axioms.md) constrain all three increments.
AX-03/04 preserve native model meaning and Harmonia ownership of extensions.
AX-06/07/08 preserve explicit authority, default denial and attributable evidence.
AX-09/10 keep observations transient and tolerate loss of individual components.
AX-14/15 separate identity, lifecycle, evidence and control even under uncertainty.
AX-16 preserves observable progression when an actor handles governed activity.
AX-17 requires explicit treatment of open mappings. AX-18 prevents integration
from transferring domain authority. [NFR-093](../../../../../continuum/motivation/principle/architectural-axiom/d7e3f0388d0043259585d1e4c5c948d6.md)
provides qualified reporting context only. Its basic monitoring scope for logging
and OA&M needs reconciliation before any broader telemetry obligation.

Use the backlog's increment criteria as independent verification boundaries.
Return unresolved design to the HCRL before dependent work. No runtime authority,
persistence, model migration, operational refactoring or implementation is requested by this proposal.
