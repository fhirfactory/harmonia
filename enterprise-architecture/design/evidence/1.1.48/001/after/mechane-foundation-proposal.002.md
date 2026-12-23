<!-- Copyright (c) 2026 Mark Hunter. SPDX-License-Identifier: GPL-3.0-or-later -->

# Mechane Foundation — reconciled architecture change proposal

**Revision 002 · Architecture 1.1.48/001 · incorporated for final confirmation**

[Solution Architect dispositions](../before/ai-agent-tasks/UNRESOLVED-bl-0016-dispositions.md) ·
[Decision Review Log](../../../../review/1.1.48/hcrl-1.1.48-001.pending.md) ·
[BL-0016 revision 000.002](../../../../../backlog/BacklogItem-0016-Mechane-Foundation.v000.002.md)

This revision supersedes the [original proposal](mechane-foundation-proposal.md)
for design and work planning. Its source inventory remains the comparison basis.
The reviewed originals preserve the history of DR-19 and DR-20. The plant owns
the configuration file and both shared agents. Each component owns its configuration
object, enforcement points, actual state and metrics. The original per-component
Themis agent allocation is superseded.

## Representation and import · DR-1–7

[Calliope-Models](../../../../../continuum/application/application-component/466ad8f75a954c0581b5bba090443849.md#mechane-foundation)
owns ApplicationComponent for solution architecture and SoftwareComponent for
a particular library or realised solution instance. Mechane owns its operational
specialisation MechaneSoftwareComponent. Direct Java inheritance preserves native
ArchiMate meaning. Extensions sit outside model.core and cim.archimate. No
Continuum or ArchiMate profile change, element allocation or deployment follows.

Use [the approved revision](https://github.com/fhirfactory/harmonia-canonical-model/tree/3c03750a6863b2c48343c4fbe8c4e19fd846b6cf)
of feature/hcim-candidate-model. Preserve all 79 native types, final Element
methods, applicable tests and fixtures, provenance, licence evidence and behaviour.
Verify the required Element closure including the sealed datatype family and
the identified 37 datatype files where needed. Include abstract CompositeBusinessElement.
Exclude concrete healthcare composites and wholesale HCIM. Retain Harmonia core,
including Content, InformationRepresentation and AuthorisationProfileItem.

## Concept, lifetime and containment · DR-8–13

A Topic can exist before and after any fulfilling instance. Derive getConcept()
from SoftwareComponentInstanceReference. Keep the solution namespace, complete
versioned Concept and a globally unique immutable UUID for one lifetime only.
Each instantiation, including restart, replication or replacement, creates a
new UUID. Terminated identities may appear in history. Never resurrect them or
persist UUIDs for restart continuity.

Fix the optional single parent during initialisation. Zero or more direct children
enter through instantiation and leave through termination. Typed inverse navigation
must agree. Reject duplicate identities, cycles, shared children and live reparenting.
Traversal order carries no semantic weight.

Use the [DR-12 class and closed vocabulary](../../../../review/1.1.48/hcrl-1.1.48-001.pending.md#dr-12)
in Calliope. Each component starts UNKNOWN and owns its actual condition, reason
and description. No universal transition machine applies. Requested state,
external assessment and execution permission remain distinct.

## Operational participation · DR-14–18

Establish top-level Maven module Mechane with Mechane-Foundation upon assignment.
Its only Harmonia dependency is Calliope. Prevent both direct and transitive
cycles by keeping concrete providers outside foundation contracts. Each realised
actor has one lifetime ProcessingPlant host, independent of its immediate parent.
The plant hosts itself. Defer concrete host binding until the plant exists.

Maintain three independent, strongly typed zero-to-many associations to application
functions, services and interfaces. They share architectural definitions without
component containment or duplicate relationship stores. Declare zero or more
published Topic values and zero or more subscription TopicMask values. Reject
exact duplicates, permit overlapping masks and preserve governed matching and
versions. Defer distributed registration, routing, authorisation and delivery.
Each instance owns one lifetime MetricsSet with typed identities, preferably
Topic where appropriate, and component-specific attributable metrics. Aggregation,
publication, historical persistence and interpretation remain downstream.

## Configuration, enforcement and audit · DR-19–21

| Owner | Configuration source | Operational responsibility |
| --- | --- | --- |
| ProcessingPlant | Owns the file and derives its own typed object | Self-hosts, owns exactly one ThemisAgent and one KleioAgent and has its own PEPs |
| Workshop | Own segment of the plant file | Own typed object and PEPs |
| MechaneErgon or MechaneWorker | Own segment nested in the containing Workshop segment | Own typed object and PEPs |

Containment determines the configuration structure. No subordinate file is required.
Every actor has one or more [PEPs](../../../../../continuum/application/application-component/899d34ec491948b68aad09e507dea6d1.md#mechane-enforcement).
Each uses the hosting plant's ThemisAgent with the owning instance identity and
applicable authorisation context. Themis retains authorisation and enforcement.

Every actor can submit through the plant's [KleioAgent](../../../../../continuum/application/application-component/fefda110e2274884ad58906733606efd.md#mechane-capture).
For two workers sharing an agent, preserve their different origins and resolve
priority and granularity from each worker's own configuration. Apply explicit
capture parameters and always honour mandatory Themis capture. The file owner
cannot replace the originating actor. Loading, segment resolution, ConfigManager,
provisioning, operational binding and enforcement implementation are deferred.

## Tracking and delivery · DR-22–26

[Kybernetes](../../../../../continuum/strategy/capability/ab05af1086b44ee3a866ff1beff76a5a.md#mechane-tracking)
tracks every component's Concept, instance, parent, host, state and metrics.
Separate terminated and new instances. Observation expiry leaves local state
intact. Avoid bootstrap cycles and defer incarnation reconciliation. Tracking
provides no permission. AX-03/04 preserve native and domain semantics, AX-07/08
protect enforcement and evidence, AX-09/10 and AX-14/15 separate local state,
freshness and authority, and AX-17 preserves explicit deferrals.

Plant replication remains distinct from local concurrency. Plants, MechaneErgon
and MechaneWorker may publish and subscribe. Defer all four specialisations,
including Workshop. No automatic exploratory reuse. Retain three independently
verifiable increments, separate assignment authority, pending Kleio acceptance
and the Paradeigma gate. Formal software allocation awaits sequencing.
The original Task exception and accepted minutiae are bounded to the reviewed
records. The incorporated result awaits confirmation.
