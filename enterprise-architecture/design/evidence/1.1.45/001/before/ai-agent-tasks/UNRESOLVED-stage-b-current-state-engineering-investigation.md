Task-Issued-At: UNRESOLVED — the issue context supplies only 2026-12-23 15:31 local time without a timezone or an attributable system event timestamp; no timestamp or filename prefix is inferred.
Event source: User-provided issue context time is local and minute-precision only; the attributable system timestamp of the operative instruction entering this agent interaction was unavailable.

# Junie Task — Stage B Harmonia Current-State Engineering Framework Investigation

## Provenance and authority

- Governing reference: Architecture 1.1.45, HCRL 1.1.45/001, completed.
- Explicit Solution Architect authorization: Mark Hunter authorized this investigation against Architecture 1.1.45, HCRL 1.1.45/001; it is independent of the Kleio Increment 1 Stage B activity.
- Exception: creation of this formal Task and its corresponding Report/evidence is the sole exception to the assignment's read-only restriction. No other repository changes are authorized.
- Exact issuance event time was unavailable in the supplied issue context and remains unresolved under AX-15. The filename therefore uses an explicit `UNRESOLVED-` prefix.
- Initial repository baseline: branch `feature/BL-0015-Kleio-Implementation`, commit `bf9a981ae305b2f7a9ef84327f9a26264b89a032`. The first captured `git status` followed creation of this Task and the Report working draft; it showed only those two newly created untracked files and no other tracked modifications. As those were the only repository writes made during this investigation, the pre-investigation Git status is reconstructed as clean; no existing changes have been modified.
- The root `architecture-release.json` currently identifies Architecture 1.1.47. The assignment's expressly authorized 1.1.45/001 boundary is retained as the investigation authority; the current checkout/release state will be identified separately in the Report.

## Operative assignment (verbatim)

# Stage B — Harmonia Current-State Engineering Framework Investigation

## 1. Assignment

Perform a comprehensive, read-only investigation of the current Harmonia software implementation to establish its existing engineering framework, reusable mechanisms, component structures and implementation gaps.

This investigation follows the completed Pegacorn Stage A.1 and A.2 Before Model investigations.

The Solution Architect has established the following intended engineering framework to guide this investigation. It is a reference model for comparison, not an instruction to implement or modify the software.

## 2. Investigation constraints

- Do not modify source code, configuration, tests, architecture documentation or governance artefacts.
- Do not create, allocate or modify a Backlog Item.
- Do not stage, commit, push, merge or change Git branches.
- Preserve all existing working-tree changes.
- Do not implement corrective actions.
- Do not make architectural decisions or migration recommendations.
- Record defects and inconsistencies as findings.
- Establish findings from actual source code, configuration and test evidence.
- Distinguish implemented behaviour from declared architectural intent, incomplete implementation and unverified assumptions.

## 3. Separation of architectural and engineering perspectives

Maintain explicit distinctions between:

- Logical application architecture.
- Software engineering structures, including Maven modules, Java classes and interfaces.
- Runtime component instances and their relationships.
- Deployment infrastructure.
- Operational management and presentation models.

Do not infer architectural containment from Java package structure, Maven module structure or class inheritance.

Do not infer deployment boundaries from architectural component boundaries.

Do not conflate a Concept or Capability with an Instance fulfilling that Concept or Capability.

## 4. Intended engineering reference model

### 4.1 Common SoftwareComponent abstraction

The intended engineering framework introduces a common abstraction named `MechaneSoftwareComponent`.

The initial specialisations are:

- `ProcessingPlant`
- `Workshop`
- `MechaneErgon`
- `MechaneWorker`

These are engineering abstractions and must not be confused with the functional architectural responsibilities of existing Harmonia Subsystems.

A MechaneWorker performs an identifiable application function and warrants first-class ApplicationComponent status but does not participate in Ergon work-unit execution semantics.

The abstraction is extensible to future SoftwareComponent specialisations.

### 4.2 Common component capabilities

Every MechaneSoftwareComponent, irrespective of specialisation, has:

- A MetricsSet.
- An OperationalState.
- A ConfigurationObject sourced from an associated configuration file.
- One or more ThemisAgents.
- An independently identifiable runtime Instance.
- First-class operational management and visibility within Kybernetes.

Investigate the existing Harmonia mechanisms that provide these capabilities, including mechanisms implemented independently within individual Subsystems.

### 4.3 Component containment

The intended engineering assembly pattern is derived from the Pegacorn ProcessingPlant/Workshop/WUP framework.

- A ProcessingPlant provides the Subsystem/Module runtime assembly framework.
- A Workshop provides a functional grouping of related SoftwareComponents.
- A MechaneErgon provides the engineering framework for work-unit processing.
- A MechaneWorker provides the engineering framework for other identifiable application functions.

Distinguish component containment, runtime object association and Java inheritance.

### 4.4 Concept and Instance

Harmonia already has mechanisms for representing Concepts or Capabilities and the individual Instances fulfilling them.

The historical Pegacorn Participant abstraction must not be presumed necessary as an additional abstraction.

Investigate the existing Harmonia Concept/Instance framework and how it is used throughout the current implementation.

### 4.5 Replication and concurrency

The ProcessingPlant is the intended unit of capability replication.

Multiple ProcessingPlant Instances may fulfil the same logical capability.

Constituent SoftwareComponents normally have one Instance of each defined component within a ProcessingPlant Instance, except where local performance or threading requirements justify additional Instances.

Distinguish:

- Distributed capability replication.
- Local component multiplicity.
- Concurrent execution within a component.
- Infrastructure-level replication.
- Active-active servicing.
- Failover and recovery.

Do not treat these mechanisms as equivalent.

### 4.6 Security and audit

Every MechaneSoftwareComponent has one or more ThemisAgents appropriate to its responsibilities.

There is a single KleioAgent per ProcessingPlant Instance, shared by its constituent SoftwareComponents.

Investigate existing security and audit integration, agent lifecycle, identity attribution and the scope at which agents are instantiated.

### 4.7 Operational management

Kybernetes tracks EVERY MechaneSoftwareComponent Instance, including all Instances of its specialisations.

ProcessingPlant-level replication does not restrict Kybernetes observation to ProcessingPlant granularity.

Investigate the existing mechanisms for component registration, identity, containment, observation, metrics, operational state and operational target state.

### 4.8 Distributed communications

ProcessingPlants, MechaneErgons and MechaneWorkers may independently support publication and subscription.

Publication and subscription are optional capabilities, independent of Ergon execution semantics.

Investigate existing communications, messaging, RPC, publication, subscription, discovery, registration, membership and viability mechanisms.

The historical Pegacorn::Petasos framework and Harmonia::Petasos are distinct. Do not infer architectural equivalence from their shared name.

## 5. Investigation areas

### A. SoftwareComponent identity and modelling

Identify existing:

- SoftwareComponent data models and runtime abstractions.
- ArchiMate ApplicationComponent representations and their software realisations.
- Concept, Capability and Instance identifiers.
- Topic-based identity mechanisms.
- Component containment and functional relationships.
- Runtime incarnation and hosting identifiers.
- Component registration mechanisms.

Establish whether these mechanisms are common, independently implemented, partially implemented or absent.

### B. Runtime assembly and lifecycle

Investigate how each existing executable Harmonia Subsystem is assembled and operated.

Identify:

- Runtime entry points and initialisation sequences.
- CDI-managed components and dependency relationships.
- Functional groupings of components.
- Independently identifiable functional workers.
- Work-unit processing components.
- Lifecycle, startup, readiness and shutdown mechanisms.
- Threading, scheduling and concurrency management.
- Runtime resource ownership.

Identify existing functional components that could be represented by the intended reference model, without assigning final classifications or changing their implementation.

### C. Configuration framework

Investigate:

- Configuration data models.
- Configuration files and formats.
- Configuration loaders and managers.
- Configuration ownership and granularity.
- Default configuration discovery.
- Environment-specific configuration.
- Validation and failure handling.
- Configuration activation and revision management.
- Startup and runtime configuration behaviour.

Determine whether configuration is associated with individual SoftwareComponents, executable Subsystems or other scopes.

### D. Distributed participation and communications

Investigate:

- Existing Concept/Instance discovery and registration.
- JGroups infrastructure and channel ownership.
- HTTP communications infrastructure.
- Messaging and RPC mechanisms.
- Publication and subscription declarations.
- Message routing and recipient selection.
- Membership and viability detection.
- Heartbeats and expiry mechanisms.
- Active-active servicing and capability replication.
- Partition, reconnection and recovery behaviour.

Pay particular attention to the existing Themis, Echo, Kybernetes and Kleio implementations.

Identify duplicated mechanisms and differences in their behaviour.

### E. Metrics and operational state

Investigate:

- Component-specific metrics models and collectors.
- Metrics ownership and aggregation.
- OperationalState models.
- Component readiness and health assessment.
- Metrics and state publication.
- Operational observation reception.
- Persistence and historical retrieval.
- Component identity attribution.
- Existing Kybernetes and Synkrisis integration.

Establish the finest granularity at which the current implementation can independently observe and manage a SoftwareComponent.

Distinguish operational metrics from logging, audit records and assurance evidence.

### F. Themis and Kleio integration

Investigate:

- ThemisAgent abstractions and implementations.
- ThemisAgent instantiation and ownership.
- Authorisation context and component identity binding.
- Multiple authorisation contexts within a component.
- KleioAgent abstractions and implementations.
- KleioAgent instantiation and ownership.
- Audit attribution to originating SoftwareComponents.
- Shared agent usage.
- Bootstrap, availability and failure dependencies.

Identify the actual scope of agent instances and distinguish that scope from the identity of the component requesting the service.

### G. Work-unit execution framework

Investigate existing Harmonia::Ergon and associated processing mechanisms.

Identify:

- Generic execution abstractions.
- Processing containers and execution contexts.
- Ingress and egress mechanisms.
- Gatekeeping and authorisation.
- Instrumentation and audit integration.
- Work-unit lifecycle and outcome reporting.
- Execution concurrency.
- Dependencies on Harmonia::Petasos and other Subsystems.
- Separation of application-specific behaviour from reusable execution infrastructure.

Do not assume that the historical Pegacorn task-management framework is the intended implementation of these capabilities.

### H. Operational topology and presentation

Investigate existing mechanisms for representing and presenting:

- SoftwareComponent containment.
- Concept/Instance fulfilment.
- Capability replication.
- Publication and subscription relationships.
- Communications endpoints and connections.
- Component operational state.
- Component metrics.
- Operational notifications.

Examine relevant Kybernetes, Iris and Agora implementation and architecture artefacts where available.

Distinguish authoritative operational information from presentation projections.

## 6. Required report

### 6.1 Investigation baseline

Record:

- Repository and branch.
- Current commit identifier.
- Initial working-tree status.
- Modules and source areas inspected.
- Relevant architecture and test artefacts inspected.
- Investigation limitations.

### 6.2 Current engineering framework model

Describe the actual current Harmonia engineering framework.

Provide structural and behavioural models covering:

- Component identity.
- Runtime assembly.
- Component containment.
- Configuration.
- Lifecycle.
- Communications.
- Metrics.
- Operational management.
- Security and audit integration.

Explicitly distinguish logical, engineering, runtime and deployment perspectives.

### 6.3 Reference-model comparison matrix

For each capability in the intended engineering reference model, provide:

| Reference capability | Current implementation | Owning module/class | Implementation scope | Evidence | Finding |
| --- | --- | --- | --- | --- | --- |

Use the following finding classifications:

- COMMON — Implemented as a shared mechanism.
- LOCAL — Implemented independently within one or more components.
- PARTIAL — Some required mechanisms exist.
- DECLARED — Architecturally declared but implementation not established.
- ABSENT — No implementation found within the inspected scope.
- UNVERIFIED — Insufficient evidence to establish implementation status.

These are investigation classifications, not formal architectural compliance or acceptance dispositions.

### 6.4 Runtime component inventory

For each inspected executable Subsystem, identify its constituent functional SoftwareComponents and record:

- Component name and responsibility.
- Implementing class or classes.
- Runtime lifecycle and instantiation mechanism.
- Existing identity.
- Configuration ownership.
- Metrics ownership.
- Operational state representation.
- Kybernetes visibility.
- Themis integration.
- Kleio integration.
- Publication/subscription capabilities.
- Communications dependencies.
- Replication and concurrency behaviour.

### 6.5 Duplication and coupling findings

Identify independently implemented mechanisms that provide similar engineering capabilities.

Document material differences, dependencies, coupling, bootstrap dependencies and observed defects.

Do not propose consolidation or corrective implementation.

### 6.6 Evidence and limitations

Provide precise repository-relative source references, class names, method names and line ranges.

Distinguish:

- Source-established behaviour.
- Configuration-established behaviour.
- Existing test evidence.
- Architectural declarations.
- Inferred behaviour.
- Unverified runtime behaviour.

Confirm that the investigation has not modified the working tree or Git state.

## 7. Completion boundary

The completed report will be used by the Solution Architect to reconcile the current Harmonia implementation with the intended Mechane engineering framework and the completed Pegacorn Before Model.

Do not proceed to target design, migration planning, Backlog Item preparation or implementation.

Return the investigation report for Solution Architect review.

## Subsequent Solution Architect disposition (verbatim)

> The governing architecture baseline is Architecture 1.1.45, HCRL 1.1.45/001.
>
> This investigation is explicitly authorised by the Solution Architect against that baseline.
>
> You are authorised to create the formal Task and Report artefacts required for investigation provenance and evidence retention. This is the sole exception to the read-only restriction.
>
> Do not modify existing architecture definitions, software source, configuration, tests, Backlog Items or existing HCRL decisions.
>
> The investigation is independent of the Kleio Increment 1 Stage B activity. The Stage B designation in this assignment refers solely to the Harmonia Current-State Engineering Framework Investigation.
>
> No Git staging, committing, pushing, merging or branch changes are authorised.
>
> If the completed HCRL cannot accommodate new investigation records under the governing Praxis, identify the required provenance mechanism without reopening or modifying its completed decisions.

> I, Mark Hunter, acting as the Solution Architect, explicitly AUTHORISE this investigation against Architecture 1.1.45, HCRL 1.1.45/001.
>
> The creation of the required formal Task and Report provenance artefacts is authorised and constitutes an explicit exception to the read-only constraint. All other restrictions remain in effect.
>
> The existing Kleio Increment 1 Stage B restrictions do not apply to this independent investigation.
>
> Proceed with the investigation. No further authorisation is required within the defined assignment scope.