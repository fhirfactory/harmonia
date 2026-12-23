<!-- Copyright (c) 2026 Mark Hunter. SPDX-License-Identifier: GPL-3.0-or-later -->

# Task Details — BL-0016 proposal and backlog

Architecture 1.1.48/001 (prospective) · Codex · direct user assignment under Solution Architect direction, 23 December 2026 (session date, Australia/Sydney).

**Task-Issued-At** UNRESOLVED. The interaction exposes no attributable instruction-entry timestamp. Preserve the unresolved prefix for Solution Architect treatment before closure. No prior exception applies.

Originating Harmonia commit `bf9a981ae305b2f7a9ef84327f9a26264b89a032`, branch `feature/BL-0016-Mechane-Foundation`, Architecture 1.1.47. Normal governance applies. [Review](../../../../../review/1.1.48/hcrl-1.1.48-001.pending.md).

## Operative user instruction

````markdown
# BL-0016 — Mechane Foundation

## 1. Assignment

Acting under the direction of the Solution Architect, prepare the architecture change proposal and software backlog definition for the introduction of the Mechane engineering foundation into Harmonia.

The Solution Architect has created the new BL-0016 feature branch.

Apply all normal Harmonia architecture, provenance, change-management and software-development governance requirements.

The temporary governance suspension associated with the earlier Mechane exploratory branch does not apply.

## 2. Preflight

Establish and report:

- Current Git branch, commit and working-tree status.
- Current authoritative architecture release.
- Applicable architecture change and review praxis.
- Existing backlog allocation and software release boundaries.
- Relevant architecture definitions and existing Calliope model capabilities.

Do not assume that previously discussed architecture version numbers remain current.

## 3. Architectural intent

Introduce three distinct levels of software component representation.

### ApplicationComponent

Represents an application component within the rich tapestry of the solution architecture, consistent with the ArchiMate reference metamodel.

### SoftwareComponent

Specialises ApplicationComponent to represent a component within a software library or realised software solution.

Its fundamental attributes and navigation capabilities include:

- Concept.
- Instance identity.
- Parent software component.
- Contained software components.
- Operational state.

### MechaneSoftwareComponent

Specialises SoftwareComponent to represent a first-class actor within the operational software landscape.

Its additional engineering capabilities include:

- Hosting ProcessingPlant association.
- Application functions.
- Application services.
- Application interfaces.
- Published Topics.
- Subscribed Topics.
- Metrics set.
- Configuration object and associated configuration file.
- One or more Themis agents.

The precise Java contracts, cardinalities, lifecycle semantics and dependency arrangements remain subject to Solution Architect review.

## 4. Architectural allocation

The intended inheritance hierarchy is:

```
ApplicationComponent
    └── SoftwareComponent
            └── MechaneSoftwareComponent
```

ApplicationComponent and SoftwareComponent belong within Calliope's canonical model.

MechaneSoftwareComponent belongs within the Mechane engineering framework.

The canonical model must not acquire dependencies upon Mechane or operational service implementations.

Identify and explicitly address potential circular dependencies arising from Mechane's future integration with Themis, Kleio and Kybernetes.

## 5. BL-0016 implementation scope

### Increment 1 — ArchiMate model integration

Import the existing `net.fhirfactory.harmonia.model.cim.archimate` model from:

- Repository: `fhirfactory/harmonia-canonical-model`
- Branch: `feature/hcim-candidate-model`

Establish the required dependency closure, including applicable `cim.Element` foundations and associated tests.

Preserve existing model semantics and previously accepted behaviour.

Do not undertake wholesale HCIM integration, introduce unaccepted healthcare composites or attempt to complete the entire ArchiMate metamodel.

Record the exact source revision and provenance of imported artefacts.

### Increment 2 — SoftwareComponent

Introduce SoftwareComponent as a specialisation of ApplicationComponent.

Establish strongly typed access to:

- Concept.
- Instance identity.
- Parent.
- SubComponents.
- OperationalState.

Reuse existing Harmonia identity, naming and operational-state contracts where semantically appropriate.

Do not introduce parallel representations without explicit architectural justification.

### Increment 3 — MechaneSoftwareComponent

Introduce MechaneSoftwareComponent as a specialisation of SoftwareComponent.

Establish the foundational contracts for the additional engineering capabilities identified in Section 3.

Distinguish model representation from runtime service implementation.

Where a capability depends upon a downstream framework that does not yet exist, identify the dependency and proposed implementation boundary rather than inventing an interim implementation.

## 6. Downstream architectural context

The following intended specialisations are relevant architectural context but are not implementation deliverables of BL-0016:

- ProcessingPlant.
- Workshop.
- MechaneErgon.
- MechaneWorker.

The subsequent engineering framework will observe the following Solution Architect decisions:

- Every MechaneSoftwareComponent is individually tracked by Kybernetes.
- Each component has its own metrics set, operational state, configuration and one or more Themis agents.
- A single Kleio agent is associated with each ProcessingPlant.
- Distributed capability replication occurs at ProcessingPlant level, distinct from local execution concurrency.
- ProcessingPlant, MechaneErgon and MechaneWorker can support publication and subscription.

Preserve these decisions as downstream architectural context without prematurely implementing them.

## 7. Explicit exclusions

BL-0016 does not authorise:

- Refactoring Themis, Echo, Kleio or Kybernetes.
- Importing the complete Pegacorn engineering framework.
- Reusing exploratory Mechane implementation changes without assessment.
- Completing the full ArchiMate metamodel or Open Exchange Format support.
- Completing or redesigning HCIM.
- Implementing the distributed communications framework.
- Implementing ProcessingPlant, Workshop, MechaneErgon or MechaneWorker.

## 8. Verification strategy

Each implementation increment must establish an independently verifiable acceptance boundary.

The eventual test plan must address:

- Imported model fidelity and regression.
- Dependency closure and compatibility.
- SoftwareComponent identity and containment semantics.
- Operational-state representation.
- MechaneSoftwareComponent specialisation.
- Strongly typed navigation.
- Architectural dependency direction.
- Preservation of existing Harmonia behaviour.

No implementation increment is to commence before the applicable design and software-development authority has been established.

## 9. Required outcome

Prepare the formal architecture change proposal, associated decision records and BL-0016 backlog definition in accordance with the current Harmonia governance framework.

Identify unresolved design decisions individually for Solution Architect disposition.

Do not infer acceptance of detailed design decisions from acceptance of the overall architectural intent.

Do not modify production software, initiate implementation, stage, commit, push, merge or change branches.

Return the proposed architecture and backlog artefacts for Solution Architect review.
````
