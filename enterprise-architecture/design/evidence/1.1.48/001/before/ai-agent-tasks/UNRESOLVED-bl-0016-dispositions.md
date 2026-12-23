<!-- Copyright (c) 2026 Mark Hunter. SPDX-License-Identifier: GPL-3.0-or-later -->

# Application Task — Architecture 1.1.48/001

Task-Issued-At: UNRESOLVED

Source: Mark Hunter, Solution Architect, direct consolidated dispositions in this Codex interaction. The entry event timestamp is unavailable. This Task requires separate treatment before closure. DR-25 covers only the preparation Task.

Origin: feature/BL-0016-Mechane-Foundation at bf9a981ae305b2f7a9ef84327f9a26264b89a032, Architecture 1.1.47. Reviewed bytes correspond to the four hashes in the [preparation Report](../../after/ai-agent-reports/20261223T055212Z-bl-0016-mechane-foundation.md).

## Operative instruction

````markdown
# Architecture 1.1.48/001 — Consolidated Solution Architect Dispositions

The Solution Architect has individually reviewed and adjudicated all 26 decision entries within the pending HCRL 1.1.48/001.

Apply the following authoritative dispositions under the normal Harmonia architecture change-management and provenance framework.

## DR-1 — ACCEPT

Adopt the three-level representation hierarchy:

- ApplicationComponent: component within the solution architecture.
- SoftwareComponent: component within a software library or realised software solution.
- MechaneSoftwareComponent: first-class actor within the operational software landscape.

## DR-2 — ACCEPT

ApplicationComponent and SoftwareComponent belong within Calliope-Models. MechaneSoftwareComponent belongs within Mechane.

Apply the corresponding architectural responsibility clarifications.

## DR-3 — ACCEPT

No formal ArchiMate or Continuum metamodel profile extension is required. The additional classes are software representation specialisations.

## DR-4 — ACCEPT

Approve source revision `3c03750a6863b2c48343c4fbe8c4e19fd846b6cf`.

Preserve the existing 79-type ArchiMate package, applicable tests, source provenance, licence evidence and implementation fidelity.

## DR-5 — ACCEPT

Admit the verified Element dependency closure, including the sealed datatype family and identified 37 datatype files where required.

Preserve existing Harmonia core implementations, including the three differing files.

Do not reduce the dependency closure by changing established public semantics.

## DR-6 — ACCEPT

Include the abstract CompositeBusinessElement support class and applicable test foundations.

Exclude concrete healthcare composites and wholesale HCIM integration.

## DR-7 — ACCEPT

Use direct Java subclassing in extension packages outside model.core and cim.archimate.

Preserve existing final Element methods, native ArchiMate type inventory and dependency direction.

## DR-8 — ACCEPT WITH QUALIFICATION

Use Topic as Concept.

A Concept exists independently of any fulfilling instance.

SoftwareComponent represents a particular instance fulfilling that Concept.

Derive getConcept() from the instance reference rather than maintaining duplicate mutable state.

## DR-9 — ACCEPT WITH QUALIFICATION

The Concept endures; the Instance is ephemeral.

Reuse SoftwareComponentInstanceReference, including solution namespace, complete Concept version information and instance UUID.

- Generate a globally unique UUID upon component instantiation.
- Retain that immutable UUID throughout the component's lifetime.
- The instance identity terminates with the SoftwareComponent.
- Restart, replacement and replication through new instantiation generate new UUIDs.
- Instance identities must never be reused or resurrected.
- Historical records may retain terminated instance identities.
- Do not persist instance UUIDs for restart continuity.

Reconcile existing Kybernetes incarnation semantics during downstream integration.

## DR-10 — ACCEPT WITH QUALIFICATION

Establish strongly typed containment navigation:

- Zero or one parent.
- Zero or more direct children.
- Consistent inverse associations.
- No duplicate instance identities, shared children or containment cycles.
- No semantic significance assigned to child ordering.

## DR-11 — ACCEPT WITH QUALIFICATION

Establish containment during initialisation.

Parent association remains fixed for the component's lifetime.

Children may be added or removed through instantiation and termination.

Maintain consistency in both navigation directions.

Live reparenting is prohibited.

## DR-12 — ACCEPT WITH QUALIFICATION

Introduce the following component-local representation within Calliope:

```
public class OperationalState {
    private OperationalStatusEnum status;
    private String operationalStatusReason;
    private String operationalStatusDescription;
}
```

OperationalStatusEnum contains:

- UNKNOWN
- INITIALISING
- OPERATIONAL
- DEGRADED
- FAILED
- STOPPING
- STOPPED

OperationalState represents actual component condition, not requested state, externally assessed availability or execution permission.

## DR-13 — ACCEPT WITH QUALIFICATION

- Initial state is UNKNOWN.
- The component owns and maintains its actual operational state.
- Kybernetes independently observes and assesses that state.
- Expired observations do not modify component-local state.
- Newly instantiated components establish their own state.
- Operational state does not confer execution permission.
- Do not impose a universal state-transition machine at this foundational level.

## DR-14 — ACCEPT WITH QUALIFICATION

Establish Mechane as a top-level Maven module, initially containing Mechane-Foundation.

Mechane-Foundation depends only upon Calliope among Harmonia modules.

Integration contracts may be defined without dependencies upon concrete Themis, Kleio or Kybernetes implementations.

Verify direct and transitive dependency direction.

## DR-15 — ACCEPT WITH QUALIFICATION

Every realised MechaneSoftwareComponent has exactly one hosting ProcessingPlant for its lifetime.

A ProcessingPlant is its own hosting ProcessingPlant.

Hosting is distinct from immediate parent containment.

Defer concrete typed binding until ProcessingPlant is introduced. Do not introduce a placeholder ProcessingPlant class.

## DR-16 — ACCEPT WITH QUALIFICATION

Provide independent strongly typed associations to zero or more:

- ApplicationFunctions.
- ApplicationServices.
- ApplicationInterfaces.

These are architectural associations, not SoftwareComponent containment relationships.

Preserve their distinct semantics without duplicate architectural definitions or independently maintained relationship copies.

## DR-17 — ACCEPT WITH QUALIFICATION

Maintain independent publication and subscription declarations:

- Published Topics: zero or more Topic values.
- Subscription selections: zero or more TopicMask values.

Prohibit exact duplicate declarations. Permit overlapping subscription masks.

Preserve existing governed Topic and TopicMask matching and version semantics.

Distributed registration, routing, authorisation and delivery remain downstream.

## DR-18 — ACCEPT WITH QUALIFICATION

Each MechaneSoftwareComponent owns exactly one MetricsSet for its lifetime.

Metrics have governed, typed identities, preferably using Topic where semantically appropriate.

Preserve originating component instance attribution and support component-specific metrics.

Aggregation, publication, historical persistence and interpretation remain downstream.

## DR-19 — ACCEPT WITH QUALIFICATION

Configuration ownership and structure are:

- ProcessingPlant: owns the configuration file.
- Workshop: owns a configuration segment within the ProcessingPlant configuration file.
- MechaneErgon and MechaneWorker: own configuration segments within their containing Workshop segment.

Every MechaneSoftwareComponent owns its own strongly typed configuration object derived from the corresponding configuration content.

Configuration file structure reflects component containment.

Subordinate components do not require separate configuration files.

Detailed loading, segment resolution and ConfigManager implementation remain downstream.

## DR-20 — ACCEPT WITH QUALIFICATION

IMPORTANT: This disposition explicitly supersedes the earlier decision concerning one or more Themis agents per MechaneSoftwareComponent.

The approved allocation is:

- Exactly one ThemisAgent per ProcessingPlant.
- One or more Policy Enforcement Points (PEPs) per MechaneSoftwareComponent, including the ProcessingPlant itself.
- Each PEP is associated with its owning component's instance identity and applicable authorisation context.
- PEPs utilise the hosting ProcessingPlant's ThemisAgent.
- Authorisation and enforcement remain governed by Themis.
- Preserve component-level attribution despite sharing the agent.

Detailed provisioning, binding and enforcement implementation remain downstream.

## DR-21 — ACCEPT WITH QUALIFICATION

Exactly one KleioAgent per ProcessingPlant.

Every MechaneSoftwareComponent can submit audit captures through its hosting ProcessingPlant's KleioAgent.

Component-specific default priority and granularity reside within the component's configuration object.

Preserve the true originating component instance identity with each capture.

Apply applicable component defaults, explicit per-capture parameters and mandatory Themis-governed capture requirements.

Sharing the agent must not compromise attribution or mandatory audit capture.

No Kleio refactoring is authorised by BL-0016.

## DR-22 — ACCEPT WITH QUALIFICATION

Kybernetes individually tracks every MechaneSoftwareComponent.

Preserve:

- Concept and lifetime instance identity.
- Parent containment and ProcessingPlant hosting associations.
- Individual operational state and metrics attribution.
- Distinction between terminated and newly instantiated components.

Tracking does not confer execution authority.

Avoid circular bootstrap dependencies.

Defer reconciliation of existing Kybernetes incarnation contracts until downstream integration.

## DR-23 — ACCEPT

Preserve downstream engineering decisions, incorporating the amended configuration and agent ownership decisions above.

Defer implementation of ProcessingPlant, Workshop, MechaneErgon and MechaneWorker.

Capability replication occurs at ProcessingPlant level, distinct from local execution concurrency.

ProcessingPlant, MechaneErgon and MechaneWorker may support publication and subscription.

No automatic reuse of exploratory Mechane implementation work is authorised.

## DR-24 — ACCEPT WITH QUALIFICATION

Retain the three independently verifiable BL-0016 implementation increments.

Permit feature-branch development and verification subject to applicable software-development assignment authority.

Preserve pending Kleio acceptance and integrated Paradeigma obligations.

Defer formal software release allocation until predecessor, integration and release sequencing are explicitly resolved.

## DR-25 — ACCEPT WITH QUALIFICATION

Accept the bounded provenance exception for this specific Task.

Retain the original instruction verbatim.

Preserve issuance timestamp and filename prefix as UNRESOLVED.

Retain attributable Solution Architect authority and actual Report timestamp.

Do not fabricate or retrospectively infer an issuance timestamp.

This exception establishes no precedent for subsequent Tasks.

## DR-26 — ACCEPT

Minutiae-Accepted: Yes

Comment: Administrative minutiae accepted within the defined review boundary. Substantive decisions and the bounded provenance exception are governed by DR-1 through DR-25.

## Finalisation assignment

All 26 dispositions are authorised by the Solution Architect.

Apply the accepted decisions to the relevant architecture definitions, proposal, backlog and governance records in accordance with normal Harmonia praxis.

Pay particular attention to consistency across the superseding DR-19 and DR-20 decisions and their implications for DR-21, DR-23 and BL-0016 acceptance criteria.

Preserve historical Task and Report evidence.

Complete the applicable architecture review finalisation, subject to existing governance requirements. Identify any mandatory final confirmation or unresolved authority rather than inferring it.

Do not commence production software implementation.

Do not stage, commit, push, merge or change branches.

Return a concise finalisation report identifying the resulting architecture release, HCRL status, backlog revision, affected artefacts and outstanding software-development prerequisites.

Avoid repeating completed investigations or reopening accepted decisions without a material conflict.
````
