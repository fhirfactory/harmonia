<!-- Copyright (c) 2026 Mark Hunter. SPDX-License-Identifier: GPL-3.0-or-later -->

# Proposed Continuum changes · Architecture 1.1.50/001

Evidence only. Apply no text until adjudicated. [Before/after correspondence](reconciliation.md)
and [engineering options](../../../../../implementation/bl-0016-increment-2-design-note.v000.002.md)
distinguish changes to meaning from implementation choices. Use the existing
[Calliope Mechane section](../../../../../continuum/application/application-component/466ad8f75a954c0581b5bba090443849.md#mechane-foundation)
as the boundary description. The following paragraphs replace conflicting clauses only.
Preserve all remaining constraints and source history. No new ArchiMate elements,
formal edges, identity changes or navigation moves. The relationships below describe
software responsibilities within existing elements.

<a id="dr-1"></a>
## DR-1 · Replace opening allocation and Jakarta paragraph

Calliope-Models owns ApplicationComponent and reusable Topic, TopicMask,
SoftwareComponentInstanceReference, OperationalState, OperationalStatusEnum,
ConfigurationObject, ProtectedResource and heartbeat data. Mechane-Foundation
owns abstract SoftwareComponent for significant realised software and abstract
MechaneSoftwareComponent for deployed operational actors. Each directly extends
its predecessor, outside native packages. Utilities need no component identity.
Only Calliope may be a Harmonia dependency of Foundation. Runtime composition
supplies provider implementations. CDI lifecycle integration belongs with the
realised classes and requires actual container evidence.

Matching proposed root AGENTS.md §2 change, subject to separate guardrail review
with this allocation. Remove the Calliope DR-4 annotation and CDI test exception
and its table reference after dependency verification. Preserve all unrelated
dependencies. Permit provided Jakarta lifecycle annotations in Foundation,
CDI and injection APIs where binding requires them and a test provider for actual
CDI tests. Runtime packaging supplies CDI and Camel outside Calliope. No WildFly
API or concrete service dependency in Foundation.

<a id="dr-2"></a>
## DR-2 · Extend identity, containment and individual tracking

Establish immutable Concept and Role from complete specifications. Source the
case-sensitive namespace from the hosting solution context. Publish runtime
membership as immutable snapshots. Parent registration and removal change
both directions atomically, including failed-start cleanup. Keep native
relationships independent. Historical references never establish eligibility.

Append at [Controlled Service Recovery](../../../../../continuum/strategy/capability/ab05af1086b44ee3a866ff1beff76a5a.md#mechane-tracking).
Registration incarnation qualifies the full live instance reference. Reject
evidence from previous registrations and terminated identities. A new execution
has a new UUID even when configured under the same logical designation.
Re-registration of a surviving object cannot clear restrictions. Preserve
authoritative registration, current lease and target revision checks.

<a id="dr-3"></a>
## DR-3 · Replace loading deferral and extend configuration

ProcessingPlant bootstraps the supplied file. A parent resolves its complete
segment and configured children. Each owns its immutable effective snapshot.
Kybernetes reconciles authorised desired revisions with confirmed effective
behaviour after bootstrap. Only opted-in changes may replace a complete typed
snapshot. Serialise application and publication against shutdown. Retain the
prior snapshot on failure and prevent dependent work on uncertain effects.
Confirm effective behaviour separately. Preserve the plant, Workshop and
nested Ergon or Worker hierarchy and per-origin audit defaults.

<a id="dr-4"></a>
## DR-4 · Replace lifecycle ordering and concrete-type deferral

The default Java deployment has one JVM, one CDI container, one ProcessingPlant
and one shared CamelContext. Each plant has one solution, site and platform
context. Explicit idempotent prerequisite initialisation accompanies injection.
The plant hosts itself and each actor has exactly one lifetime host. ProcessingPlant,
Workshop, MechaneErgon and MechaneWorker specialise MechaneSoftwareComponent
as deployment unit, functional grouping, work unit and significant non-Ergon actor.

After injection establish identity before INITIALISING, install validated
configuration and associate the supplied parent before specialised startup.
Null alone signals hook success. Finalise once. Ordinary components default
to OPERATIONAL. Operational actors await assessment. Close admission before
STOPPING, coordinate child-first shutdown and attempt every applicable cleanup.
Only confirmed success permits STOPPED. Preserve primary failures, attempt
FAILED and treat failed publication as stale evidence with participation closed.
Never restart the same object.

<a id="dr-5"></a>
## DR-5 · Replace downstream registry paragraph and extend provider bindings

One KybernetesAgent per plant is itself an actor. It provides ComponentRegistry,
MetricsBroker and ConfigurationServer. Register the plant, workshops, workers,
Erga and infrastructure actors including that agent exactly once per live instance.
The registry indexes complete references by Concept with atomic immutable
membership views and restricted access to the same state and configuration
resources. Preserve independent authority for control, containment, subscriptions
and transport. Registration confers neither readiness nor permission.

At [Themis enforcement](../../../../../continuum/application/application-component/899d34ec491948b68aad09e507dea6d1.md#mechane-enforcement)
retain one plant ThemisAgent serving PolicyDecisionPoint and one or more PEPs
per actor. Enforce established authority, signed control and expiry at each origin.
At [Kleio capture](../../../../../continuum/application/application-component/fefda110e2274884ad58906733606efd.md#mechane-capture)
bind AuditForwarder to the shared KleioAgent with true origin and mandatory capture.
At [Logging delivery](../../../../../continuum/strategy/capability/ef724d5bd6514f2694c8303370f108cb.md)
bind LogForwarder to the JVM Log-Satellite. Preserve origin, privacy, severity,
backpressure, correlated acceptance, retry, custody and shutdown rules.

<a id="dr-6"></a>
## DR-6 · Add execution and observation under Mechane responsibilities

ProcessingPlant provides managed execution resources. Actors own logical activities,
bounded cancellation and failure reporting. Protect supervision independently of
functional load. Each successfully initialised actor runs one non-overlapping
watchdog immediately and then at configured fixed delay. Only actual local
assessment can establish operational readiness. Fence late results after closure.
Component and activity heartbeats correlate one fresh outstanding challenge
per registration. Bound response time from issue and space subsequent attempts
from assessment. Preserve last valid time and disclose only safe snapshots.
Neither liveness nor a valid response grants permission or proves progress.

<a id="activity"></a>
### DR-6.01–6.03 · Component-owned suspension and continuation

[Solution Architect direction](../before/ai-agent-tasks/unresolved-activity-lifecycle.md)
replaces the identifier sketch in [original §7](../before/assignment.md).
MechaneSoftwareComponent owns each logical execution and its protected operations.

```java
protected void activityRegister(Topic activityId);
protected void activityStart(Topic activityId);
protected void activityPause(Topic activityId, long milliseconds, boolean activityBlocking);
protected void activityPause(Topic activityId, Instant continueInstant, boolean activityBlocking);
protected void activityPause(Topic activityId, Topic event);
protected void activityEnd(Topic activityId);
protected void activitySignal(Topic event);
```

Use one immutable [Topic](../../../../../continuum/application/data-object/9e2ffa9b4a1d4422a33c2a4bbcfc86ef.md)
with exactly two ordered entries, process name and fresh execution UUID.
Retire ExecutionActivityIdentifier. The UUID names the execution through the
entry value. It adds no identifier field to Topic and changes no component identity.

A pause retains the original method frame, locals, stack and execution position.
Prefer Java virtual threads where WildFly managed execution and CDI context support
are demonstrated. No workflow engine, continuation framework or unmanaged fallback.
No activity suspension or external wait while holding any shared resource lock,
including inside ProtectedResource callbacks. Local event signalling requires
neither Artemis nor Camel. Coordinate condition checking and waiter registration
against concurrent notification. Recheck after waking and before continuing.

Extend [individual tracking](../../../../../continuum/strategy/capability/ab05af1086b44ee3a866ff1beff76a5a.md#mechane-tracking)
with immutable per-activity observations distinguishing timed, event and blocking
suspension, start of suspension, deadline or safe event reference and owning instance.
Kybernetes observes. The component retains normal sequencing, pause, resumption and
termination. Observation grants no permission. Blocking semantics, pre-wait signals
and delivery cardinality require adjudication in DR-6.02–6.03.

<a id="dr-7"></a>
## DR-7 · Replace actor ownership of MetricsSet

Each actor specifies one instance-attributed, possibly specialised MetricsSet.
The hosting KybernetesAgent owns it, including its own set. The actor captures
directly through a stable restricted reference. Each enabled category has a
bounded buffer with local sequence and explicit oldest-discard accounting.
Do not delay functional work for collection or reporting. Preserve distinct
component and transport observations.

<a id="dr-8"></a>
## DR-8 · Replace aggregation deferral

MetricsBroker calculates asynchronously from acquired samples once. Report
lifetime and UTC observation-time windows separately, with coverage, loss,
units, attribution and finality. Closed results remain immutable. Retry detached
calculated reports without consuming observations again. Bound final partial
drain and retention. Abrupt loss may destroy telemetry. Audit, durable history
and transport completion retain their distinct contracts.

<a id="dr-9"></a>
## DR-9 · Qualify participation and downstream work

Retain typed ApplicationFunction, ApplicationService and ApplicationInterface
associations independent of inheritance. Replicate capability across plants,
possibly across sites. Same-plant replicas require exceptional local concurrency
or performance need. Plants, Erga and Workers may publish and subscribe
independently. Workshop participation is optional. Require observable individual
recipient admission, processing outcome and failure accountability across shared
hosting. Distributed mechanisms and delivery guarantees remain deferred.
