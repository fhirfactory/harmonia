<!-- Copyright (c) 2026 Mark Hunter. SPDX-License-Identifier: GPL-3.0-or-later -->

# Backlog Item: 0007 — Calliope Model Architecture Refactoring

**Backlog Item ID:** 0007

**Backlog Item Revision:** 000.001

**Standing:** Proposed work specification for Solution Architect review.
A separate assignment will authorise implementation from a branch forked
from the agreed `mainline` baseline.

## Overview

### High-Level Synopsis of Effort

Refactor the existing Calliope Java models into cohesive, function- and
domain-oriented packages while preserving their accepted contracts.

### High-Level Synopsis of Activities

Review package placement across Naming, InformationUnit and the Deltion/Pragma
model. Align entities, dependent values and supporting types with their
responsibilities. Preserve format boundaries and verify the affected
consumers, tests and model documentation.

### High-Level Synopsis of Outcome

Calliope groups models by domain and responsibility. 

Workflow entities use `net.fhirfactory.harmonia.model.core.workflow.entity`. 

Operational entities use `net.fhirfactory.harmonia.model.core.operations.entity` —  including Deltion.

Owned metadata and  representations remain dependent values. Domain models retain their accepted
identity, behaviour and lifecycle semantics and remain format-neutral.

### High-Level Synopsis of Acceptance Criteria

A package and dependency review demonstrates the agreed boundaries.
Regression tests demonstrate unchanged supported behaviour, safe rejection
of invalid input, protection against mutable aliases and fidelity of affected
canonical and interchange representations.

## Context

The planning baseline is `mainline` at `8e9ec4998ddee17388c8f2818ed41cfd821b88b0`,
Architecture `1.1.26` and software development identity `0.1.0-SNAPSHOT`.
It includes the accepted Naming, InformationUnit and Deltion/Pragma increments.
The eventual implementation assignment establishes the exact starting source
and carries forward the qualifications of those increments.
[Architecture baseline][baseline] · [Naming acceptance][naming-hcrl] · [InformationUnit acceptance][iu-hcrl] · [Deltion/Pragma acceptance][pragma-hcrl]

Assess the existing Java models and supporting classes across
`net.fhirfactory.harmonia.model.core.naming`,
`net.fhirfactory.harmonia.model.core.information.entity` and
`net.fhirfactory.harmonia.model.core.operational`. These paths describe the
starting tree. Review each area for fit and retain placements that already
conform. The scope includes affected construction, validation, reference,
metadata, representation, value-set and interchange code, together with the
mechanical consumer, test, fixture and documentation updates required by
the refactoring. Implementation details belong to the later assignment.
[Initial Model Architecture §4][packages] · [Supported Naming packages][naming-packages]

### Design correspondence

- **Operational and workflow entity packages.** The agreed package allocations are:  `net.fhirfactory.harmonia.model.core.operations.entity` — generic operational entities, including Deltion; and `net.fhirfactory.harmonia.model.core.workflow.entity` — workflow entities, including Pragma.  Deltion is a role-neutral operational entity. Pragma is a workflow entity that composes a Deltion. The dependency is from the workflow model to the operational model; the operational model must not depend on workflow-specific classes or semantics.  The Initial Model Architecture provides the broader function- and domain-oriented hierarchy. These explicit allocations govern the refactoring where they differ from its initial illustrative placements. Owned metadata and representation structures remain dependent values, allocated according to their responsibilities and ownership. Reusable reference types and supporting classes should be placed according to their semantics and consumers, without introducing unnecessary abstractions or package fragmentation.
- **Classification and identity.** The ConceptFDN/InstanceFDN draft supplies
  guidance on distinguishing classification, containment and instance
  identity. Its illustrative Topic subclasses and IU and Pragma mappings
  differ from the accepted Calliope contracts. Apply the accepted Naming model,
  the IU's independent UUID and `informationConcept : Topic`, and the
  Deltion/Pragma UUID, role, undertaking Topic and reference contracts.
  [ConceptFDN and InstanceFDN §§5–7][fdn] · [Naming design][naming] · [IU dispositions][iu-decisions] · [Pragma facade and references][pragma-design]
- **Format boundaries.** The Serialization note's contextual format preferences
  apply at interchange boundaries. Naming's supported XML codec facade,
  strict XML contract and validating Java serialization proxies remain part
  of its accepted implementation. Preserve the canonical Deltion attributes
  and reference text as model contracts. Any storage carrier remains a
  separate runtime adapter with its own obligations.
  [Serialization guidance][serialization] · [Naming interchange and construction][naming-packages] · [Deltion/Pragma qualification][pragma-hcrl]

The design notes guide this refactoring within their recorded standing.
The registered software decisions govern the accepted model contracts.
Architecture incorporation obligations, runtime integration, storage-carrier
verification and runtime authorisation retain their scope. Record a material
conflict that cannot be reconciled within these contracts and submit it for
adjudication before dependent implementation.
[Architecture Axioms][axioms] · [IU incorporation obligation][iu-incorporation] · [Software Development Praxis][praxis]

## Associated Requirements

| Authority | Application to this item |
| --- | --- |
| [Calliope-Models][calliope-models] and [Architectural Axioms][axioms] | Keep shared model responsibilities in a pure library. AX-04 and AX-12 preserve domain semantics and direct model access. AX-05, AX-07 and AX-14 preserve distinct active state, durable authority, structural validity and security decisions. AX-17 governs unresolved authority. |
| [Initial Model Architecture][packages] and [class granularity guidance][granularity] | Group by function and domain. Use identity, independent meaning and lifecycle to distinguish entities from dependent values. Use separate classes or supporting subpackages where they provide a cohesive modelling or engineering benefit. |
| [Immutability and modification guidance][immutability] and the accepted [IU][iu-design] and [Deltion/Pragma][pragma-design] contracts | Preserve established identities, lifecycle and permitted transitions. Document and enforce ownership and exposure rules for mutable state, buffers and collections. Keep structural validation separate from runtime authorisation. |
| [Structured Information Encapsulation][nfr-099] and [Serialization and Format Selection][serialization] | Keep the canonical model independent of XML, JSON, mapper frameworks, storage schema and transport. Apply format preferences to suitable boundary contracts and preserve existing supported representations. |
| [Implementation Guide][guide] | Apply educational class and significant-method documentation, defensive programming and meaningful unhappy-path verification. |

## Expected / Associated Activity

1. Review relevant Calliope classes, their responsibilities, dependencies and
   affected consumers. Identify supported API, package-sensitive imports and
   fixtures, and any class names significant to an accepted serialized
   representation. Document the rationale for material moves or retained
   placements. Use the applicable package hierarchy without filling
   illustrative branches or introducing model types solely to match a diagram.
2. Organise principal entities in the appropriate domain packages. Place owned
   metadata and representation structures with their owning models as dependent
   values. Use supporting `datatypes`, `valuesets`, `factory` or related
   packages where they clarify cohesion and visibility. Explain any new split
   or abstraction by its responsibility. Detailed design owns unspecified Java
   types, builder signatures, decomposition and media-detail validation within
   accepted contracts.
3. Preserve accepted behaviour for each affected model. For Deltion/Pragma,
   preserve the UUID, distinct role and undertaking Topic, version-sensitive
   references, canonical attribute strings, detached assembly, immutable facade
   and same-identity transition rules. For InformationUnit, preserve identity,
   classification, lifecycle, successor derivation, metadata and representation
   fidelity. For Naming, preserve the supported API and its distinct identity,
   version, selector, validation, diagnostic and interchange contracts.
4. Keep format handling at the applicable codec or adapter boundary. Preserve
   domain invariants through construction, copy, transition and reconstitution.
   Protect mutable input and returned data through established ownership and
   defensive copying. Keep exceptions and diagnostics free of sensitive
   values. Document invariants, permitted changes and failure behaviour in
   affected classes and significant methods.
5. Update affected references and fixtures and run the applicable Calliope and
   solution-wide verification. Record the source, commands, environment,
   scope, counts and actual results for the implementation review. Surface
   changes to accepted contracts or unresolved compatibility as dependencies
   for adjudication. [Software Development Praxis §6][verification]

Runtime services, persistence and transport implementations, new general-purpose
serialization facilities and new runtime dependencies are outside this item.

## Expected Outcomes

- A coherent Calliope package hierarchy with operational and workflow entities under the agreed
  package and dependent values organised by ownership and responsibility.
- Preserved model and interchange behaviour, updated consumer references, and
  documentation that explains construction, invariants, allowed transitions
  and failure behaviour.
- Review evidence for structural conformance, dependency isolation, functional
  preservation and available regression and integration verification. Outstanding
  coverage and deferred runtime obligations are explicit.

## Acceptance Criteria

| Criterion | Observable result | Verification / expected evidence |
| --- | --- | --- |
| AC-1 — Package hierarchy and cohesion | Deltion resides in net.fhirfactory.harmonia.model.core.operations.entity and Pragma resides in net.fhirfactory.harmonia.model.core.workflow.entity. The operational model remains independent of workflow-specific classes. Naming and InformationUnit follow their applicable hierarchy and accepted package contracts. Dependent values remain cohesive with their owning models.| Review the before/after package and dependency map. Verify the permitted dependency direction, explain significant moves and deliberate placements, and identify affected consumer references and any unresolved allocations.|
| AC-2 — Accepted model behaviour | Deltion/Pragma retains UUIDs, distinct role and concept, complete versioned reference values, immutable properties and governed transition limits. InformationUnit retains its identity, representation, revision and successor behaviour. Naming retains its API, equality, matching and validation semantics. | Run the existing Calliope regression tests and relevant consumer tests. Use targeted fixtures where the refactoring affects identity, boundaries, transition rejection or canonical fidelity and existing tests lack coverage. |
| AC-3 — Format and dependency boundaries | Canonical classes have no new format, mapper, storage, transport or runtime coupling. Existing Naming interchange and validating serialization behaviour, and Deltion's canonical attribute and reference encodings, retain their supported semantics. | Inspect package imports and the Maven dependency delta, and use `jdeps` or equivalent compiled dependency evidence. Exercise affected canonical and round-trip fixtures and strict rejection cases. Account for any package-sensitive serialized or consumer contract. |
| AC-4 — Invariants and educational documentation | Classes and significant methods explain ownership, permitted changes, validation and failure behaviour. Mutable inputs and exposed values respect the existing ownership contracts. Rejected input and invalid transitions preserve valid state and diagnostics omit sensitive values. | Review affected documentation against the Implementation Guide. Verify aliasing, immutability, invalid construction or reconstitution and safe diagnostic cases relevant to the changed code. |
| AC-5 — Integrated verification and review | The complete Calliope suite and applicable solution-wide regression, integration and architecture checks have recorded outcomes. Unavailable checks are explicit. | Run Java 21 and Maven for Calliope and the applicable reactor and architecture verification. Record counts, scope and gaps, including any selector that discovers zero tests. Treat incomplete required coverage under the established Software Development Praxis. [Candidate verification][verification] |

[baseline]: ../../architecture-release.json
[naming-hcrl]: ../../enterprise-architecture/design/register/software-0.1.0/hcrl-software-0.1.0-010.complete.md
[iu-hcrl]: ../../enterprise-architecture/design/register/software-0.1.0/hcrl-software-0.1.0-011.complete.md
[pragma-hcrl]: ../../enterprise-architecture/design/register/software-0.1.0/hcrl-software-0.1.0-012.complete.md#dr-2
[packages]: ../design/DesignNote-Calliope-Initial-Model-Architecture.md#4-target-information-model-package-hierarchy
[workflow-initial]: ../design/DesignNote-Calliope-Initial-Model-Architecture.md#425-workflowtasks
[fdn]: ../design/DesignNote-ConceptFDN-and-InstanceFDN.md#5-relationship-between-conceptfdn-and-instancefdn
[naming]: ../../enterprise-architecture/design/offline-design/DRP-Topic-and-TopicMask.Final.003.md#1-topic-identity-and-structure
[naming-packages]: ../../enterprise-architecture/design/offline-design/DRP-Topic-and-TopicMask.Final.003.md#supported-api-and-implementation-packages
[iu-decisions]: ../../enterprise-architecture/design/register/software-0.1.0/hcrl-software-0.1.0-011.complete.md#design-decisions
[iu-incorporation]: ../../enterprise-architecture/design/register/software-0.1.0/hcrl-software-0.1.0-011.complete.md#dr-8
[iu-design]: ../../enterprise-architecture/design/offline-design/DRP-Information-Unit-Framework.Draft.002.007.md#1-draft-002007--informationunit-model-for-calliope
[pragma-design]: ../../enterprise-architecture/design/offline-design/DRP-Calliope-Pragma-Information-Model.Draft.000.003.md#3-pragma-facade-and-reference-types
[calliope-models]: ../../enterprise-architecture/continuum/application/application-component/307b3440a507403f8bc214d290bffb6a.md#architectural-content
[axioms]: ../../enterprise-architecture/governance/architectural-axioms.md
[granularity]: ../design/DesignNote-Object-and-Class-Granularity.md#8-guidance-for-calliope-redesign
[immutability]: ../design/DesignNote-Object-Immutability-and-Modification-Guidelines.md#4-how-to-apply-cbx
[serialization]: ../design/DesignNote-Serialization-and-Format-Selection.md#4-object-model-independence
[nfr-099]: ../../enterprise-architecture/continuum/motivation/principle/6973441f2d62448188af9bfce5ad9d9f.md#architectural-content
[guide]: ../implementation/Harmonia-Implementation-Guide-Philosophy.md
[praxis]: ../../enterprise-architecture/governance/software-development-praxis.md#5-autonomous-implementation-and-escalation
[verification]: ../../enterprise-architecture/governance/software-development-praxis.md#6-solution-wide-candidate-submission-and-evidence
