<!-- Copyright (c) 2026 Mark Hunter. SPDX-License-Identifier: GPL-3.0-or-later -->

# Kybernetes Reference Architecture — Draft 000.007

| Review field | Value |
| --- | --- |
| Revision | Draft.000.007 |
| Target | Harmonia R0.5.0 — Full-Function Operational Alpha |
| Architecture baseline | 1.1.26 |
| Standing | Offline design refinement for Solution Architect review |
| Prepared by | Codex |
| Solution Architect | Mark Hunter |
| Predecessor | [Kybernetes Reference Architecture, Draft 000.006][predecessor] |

## 1. Purpose and decision lineage

Kybernetes is Harmonia's common OAM Control Plane. It supervises the startup,
operation, recovery and shutdown of heterogeneous Harmonia SoftwareComponents,
maintains their registration and operational status, and controls when they
can process work. The former name `Harmonia-OAM-ControlPlane` refers to this
same architectural subject. `Kybernetes.Agent` names its distributed runtime
agents and `Kybernetes.CentralEngine` names the central supervisory service and
its instances. This successor specifies the Harmonia-core PostgreSQL HA pair,
native JGroups channel security and coordination of global hold and halt.
Draft 000.005 established the independent Local-Logger console path for
essential infrastructure diagnostics. N+1 and multi-site resilience remain
the HA direction. The existing roadmap allocates the initial Control Plane
to `software-0.0.2`, excluding Pub/Sub map services.
[Kybernetes Draft 000.006][predecessor] · [Earlier Draft 000.002][lineage] ·
[Delivery roadmap](../../../docs/implementation/harmonia-software-delivery-roadmap.md#roadmap)

## 2. Control-plane components and deployment

| Component | Architectural responsibility |
| --- | --- |
| `Kybernetes.Agent` | Deployment-local integration for the managed runtime. Maintains its control connection, reports the operational condition of managed software, receives status updates, supports lifecycle operations, enforces effective local processing permission, and enters local hold when valid authoritative control is unavailable. |
| `Kybernetes.CentralEngine` | Instances collectively provide SoftwareComponent registration and discovery, authoritative operational status and supervision, startup/shutdown/recovery coordination, authoritative solution state, and processing permission and applicable state changes. They distribute decisions to participants and expose HTTP and JGroups-RMI management interfaces. |
| JGroups | Supplies distributed communication for heartbeats, status, notifications and control, with native authentication and encryption. Membership and delivery provide observations. Kybernetes determines their operational meaning and Themis authorises governed operations. |
| Harmonia-core PostgreSQL HA pair | CentralEngine accesses Kybernetes-owned operational persistence directly. Kybernetes defines authoritative operational decisions, update and recovery semantics. |
| Prometheus | Collection of operational metrics and measurements across infrastructure, platform/runtime, network, middleware and application components, including relevant service health and performance observations. |
| Grafana | Operational visualisation, historical analysis and log exploration. Governed sources may include Prometheus measurements, Kybernetes operational information, PostgreSQL-backed operational history and Logging's separate Log-Persistence. |

Kybernetes is distributed across the relevant Harmonia VMs and containers.
The deployment forms include WildFly WAR modules, standalone command-line
Java applications and discrete Python modules. Java and Python participation
preserves equivalent logical control contracts. The Python-facing boundary
with the Java/JGroups domain remains open. For managed third-party services,
Kybernetes integrates their lifecycle and health at an appropriate host or
service boundary. Native agent placement inside each daemon is a deployment
detail. [Predecessor §§4–5][predecessor-components]

Kybernetes operates independently of Mneme and Mnemosyne for its own startup,
supervision, persistence and recovery. Kybernetes, Themis, Kleio and Logging
share a physical PostgreSQL HA pair and retain distinct logical ownership,
information and access boundaries. CentralEngine accesses only
Kybernetes-owned persistence through its own governed path. Mneme-facing
access and Mnemosyne's authoritative durable state govern managed
InformationUnits. Supervision of those services creates no dependency on
them for foundational operation.
Retained Kybernetes records establish historical facts within their scope.
Current process presence and valid control must be re-established on recovery.
[LogStoreIndependent][log-storage] · [AX-05 and AX-06][axioms]

## 3. Operational-state authority and lifecycle

Keep each fact distinct when reporting, supervising or deciding processing
permission.

| Fact | Meaning |
| --- | --- |
| Process presence | A runtime instance is observed to exist. |
| Connectivity | A participant can communicate over the applicable route or is visible in the applicable membership view. |
| Health | Observed functioning of the instance and relevant dependencies. |
| Readiness | The conditions for the instance to perform its role are satisfied. |
| Operational state | State established through the governed Kybernetes control process, at the applicable component or solution scope. |
| Permission to process | An effective Kybernetes control decision that allows normal processing for the participant. Themis authorisation is also required for its governed operations. |

The predecessor defines the conceptual `SOLUTION_OPERATIONAL_STATE`
vocabulary as `STARTING`, `OPERATIONAL`, `HOLD_LOCAL`, `HOLD_GLOBAL` and
`STOPPING`. `HOLD_LOCAL` denotes a participant's effective local hold.
Authoritative global state and local hold must remain distinguishable and
attributable. Preserve the bidirectional status contract.

```text
HeartbeatClient.StatusReport:
    STARTING | STOPPING | FAILED | OPERATIONAL | INDETERMINATE

HeartbeatClient.StatusChangeRequest:
    CAN_PROCESS | LOCAL_HOLD

HeartbeatClient.StatusReceiver:
    receives operational status updates / notifications
```

These are conceptual names. A report or request carries observations or
intent. CentralEngine retains decision authority and the agent applies the
effective local decision. Under membership change or reconnection, recipients
must establish the applicable authority, target and currency of a decision
before acting on it. Delivery or receipt of a status message alone establishes
neither a state change nor participant enforcement. API, acknowledgement
and rejoin details remain for subsequent design. [Draft 000.002 §6][predecessor-state]

1. Establish the applicable local agent and control connection during
   bootstrap. Start or enable managed modules under lifecycle supervision.
   Normal processing requires current valid permission and relevant readiness,
   including essential-service availability. The ordering constrains
   readiness and processing and allows concurrent startup where dependencies
   permit.
2. If a participant loses valid authoritative control information, it enters
   effective `HOLD_LOCAL` and stops normal processing. A participant's local
   failure or observation alone leaves any global transition unestablished.
3. Kybernetes establishes and distributes any authoritative `HOLD_GLOBAL`
   decision for affected participants, which enforce it. `STARTING`,
   `STOPPING` and recovery do not confer permission to process. The relevant
   application and workflow owners retain responsibility for accepted and
   in-flight work, including drain and replay behaviour.
4. Re-entry from hold requires current control and readiness to be
   re-established. During startup and recovery, Kybernetes and Logging must
   be able to establish their essential capabilities without depending on
   managed business processing that still awaits permission.

### 3.1 Foundational integrity failure and system halt

A Central or Satellite instance fault, lost heartbeat or unreachable
dependency is local or indeterminate until there is evidence of a wider
failure. Themis identifies authoritative policy repository integrity
failure. That failure requires `HOLD_GLOBAL`. Kybernetes establishes and
distributes the applicable global hold under its control authority.
Themis independently withholds authorisation based on invalid authority.
Participants without valid control or authorisation hold locally while
the applicable global outcome is being established.

Established loss of both instances of the Harmonia-core PostgreSQL HA pair
causes `SYSTEM_HALT`. Kybernetes distributes the halt through its existing
authenticated and encrypted JGroups communications, independently of
PostgreSQL. Participants enforce applicable halt decisions. Each participant
independently enters `HOLD_LOCAL` and stops normal processing when its
authoritative control expires, including across partitions. Loss of one
instance may leave the service degraded if authoritative persistence remains
available. An uncertain database commit confirms neither durable state nor
successful recovery.

Keep control, diagnostics and essential recovery available during halt.
Kybernetes automatically clears `SYSTEM_HALT` after validating authoritative
persistence, operational state and essential services. Clearance requires the
verified restoration, with no manual approval gate. Each participant
resumes only after its own readiness and processing permission are
re-established, with applicable Themis authorisation. The respective
workflow and subsystem owners retain responsibility for in-flight work,
drain and replay. The independent console diagnostic route remains available.

[Themis recovery][themis-recovery] · [Draft 000.002 §7][predecessor-startup] ·
[NoFalseHealthyOnIsolation][isolation] · [RestorationVerified][restoration]

## 4. SoftwareComponent registration

Kybernetes owns and maintains the live SoftwareComponent registry
`Map<Topic, List<SoftwareComponentReference>>`. `Topic` identifies the logical
SoftwareComponent concept. `SoftwareComponentReference` identifies a
registered runtime instance. Multiple instances can register for one
concept, including Ergon instances deployed for HA and workload
distribution.

The separate Pragma SubscriptionMap
`Map<Topic, List<PragmaSubscription>>` represents logical subscriptions.
It remains Mneme-managed under Ponos control through `SubscriberClient`
and Ponos.Epistates. Ponos.Epistates and Petasos obtain live registry
information through governed Kybernetes interfaces. Consumer projections
and notifications carry their applicable freshness and scope. Kybernetes
remains the sole live instance registry authority.

The predecessor records the following illustrative `SubscriberClient`
operations. Their logical concerns remain distinct and their signatures
carry no implementation commitment.

```java
registerSoftwareComponent(Topic softwareConcept,
                          SoftwareComponentReference component);

registerSubscription(Topic softwareConcept,
                     SoftwareComponentReference component,
                     List<PragmaSubscription> subscriptions);
```

Registration represents active presence. Following complete Kybernetes
loss or shutdown, re-registration and recovery must re-establish current
instance presence. Retained history cannot reactivate stale registrations.
Persisted logical subscriptions have their own lifecycle. Loss of
Ponos.Epistates alone neither invalidates active Kybernetes registrations
nor transfers ownership. Define instance lifetime, expiry, snapshot
consistency and the effects of delayed or repeated registration at the
governed registry boundary. Repeated registration for the same live instance
must preserve its identity and avoid creating a second live registration.
Late notifications or a prior incarnation's status cannot re-establish live
presence without current evidence. [Draft 000.002 §8.3][predecessor-registry]

## 5. Essential-service supervision

Logging and Kybernetes are essential logical Harmonia services. The three
availability terms below apply to each service as a whole. They are distinct
from the component reports, solution-state terms and processing-permission
decisions in §3, even where labels coincide.

| Availability | Meaning |
| --- | --- |
| **OPERATIONAL** | The logical service is available and functioning normally. |
| **DEGRADED** | The logical service remains available through remaining HA capacity despite one or more component failures. |
| **DOWN** | The logical service as a whole is unavailable. |

Harmonia is DOWN when either essential service is DOWN. A single
`Kybernetes.Agent`, `Kybernetes.CentralEngine` or Log-Central instance failure
may leave the relevant service DEGRADED if remaining HA capacity provides
it. A participant that cannot establish valid local control must hold
locally. A lost connection, missing scrape or unanswered heartbeat alone
does not establish that the logical service is DOWN or authorise a global
state transition. Assess remaining functional HA capacity using qualified
evidence about the service contract. A member rejoining JGroups or a
PostgreSQL endpoint accepting connections establishes only the observed
condition. Restoration requires evidence that the relevant function,
authority and dependencies can support current operation. A participant
with indeterminate control remains in effective local hold.
[Service Dependency Awareness][dependency] ·
[Degradation State Recognition][degradation]

The essential Logging path is in-JVM Log-Satellite over two JGroups
domains to clustered Log-Central, with common PostgreSQL Log-Persistence.
A parallel Local-Logger writes to the console. The synchronous domain
`JGroups.ClusterName=Log-Event-Synchronous` blocks `WARN` and `ERROR`
application calls until Log-Satellite receives Log-Central's application
receipt and acceptance ACK. On the asynchronous domain
`JGroups.ClusterName=Log-Event-Asynchronous`, `TRACE`, `DEBUG` and `INFO`
calls may return once the bounded satellite buffer accepts the event.
A full buffer backpressures callers. Neither path sheds events intentionally.
Log-Central assumes forwarding responsibility at acceptance, and the
satellite retains its copy until receipt of the ACK. JDBC-batched
PostgreSQL commit has distinct persistence semantics. Kybernetes supervises
Logging using evidence of both required delivery paths and their common
persistence dependency. Logging owns its acceptance, forwarding and
persistence responsibilities. A surviving channel cannot by itself establish
availability of the whole service. Supervise Themis policy integrity and Kleio
mandatory audit capture according to their own failure contracts. When Kleio
cannot authoritatively capture required audit, the affected operation fails
closed and Harmonia is DOWN under the Kleio contract.
[Harmonia Logging Architecture, Draft 000.005][logging] · [Kleio][kleio]

During startup and recovery, allow the essential services to establish their
capabilities while normal processing remains held. Logging progress cannot
depend on a normal-processing grant that in turn requires Logging. The
Kybernetes work that detects failures, maintains holds and restores control
must be able to progress when synchronous Logging is blocked. A required
Logging repair must likewise be able to progress during loss of Kybernetes
control.

Kybernetes uses the independent Local-Logger console path for essential
bootstrap, supervision, failure-handling, shutdown and recovery diagnostics.
Logging infrastructure uses the same diagnostic path. It remains usable
while either essential logical service is DOWN, independently of JGroups
Log-Central acknowledgement, PostgreSQL Log-Persistence availability and
Kybernetes processing permission. Emit these diagnostics at the source
through Local-Logger without synchronously re-entering the unavailable
Logging service. Ordinary application `WARN` and `ERROR` calls still block
until Log-Central's application-level acceptance is acknowledged. Hold and
processing-permission semantics in §3 apply throughout.
[Logging diagnostic contract][logging-diagnostics]

## 6. Monitoring and visualisation

Prometheus provides observations and measurements for service health,
dependencies and performance. Preserve source, scope and freshness when
consuming or presenting these measurements. Mark missing, stale and
conflicting observations explicitly. A stale healthy metric cannot justify a
fresh permission grant, and a scrape failure alone cannot establish a hold or
global outage. Qualified measurements can inform Kybernetes, which
establishes authoritative state and permission using the applicable control
evidence. Collection and translation
responsibilities at the metrics boundary remain a design detail so long as
observations retain their meaning and qualification.
[Service Health Visibility][health] · [Operational Performance Visibility][performance]

Grafana presents operational dashboards and historic views of suitable
governed sources. Logging supports initial retrieval by originating node
and temporal range. The observability paths confer no operational-control
authority. Grafana loss degrades visualisation while otherwise valid
Harmonia business processing and Logging delivery continue. Prometheus and
Grafana observations can inform operators and Kybernetes without becoming
processing-permission decisions. [Logging retrieval and delivery][logging]

## 7. Managed component boundaries

| Component | Responsibility retained |
| --- | --- |
| Ponos and Ponos.Epistates | Ponos owns governed execution. Ponos.Epistates provides highly available WildFly Ergon-enabling and supervisory services specific to that domain. Kybernetes supervises Ponos.Epistates as a SoftwareComponent. |
| Praxis and its management capability | Energeia owns and manages Praxis and Journey. Praxis defines the context, expected criteria and housekeeping for Pathway execution. Its management concerns and Pragmatosis/JobCard execution semantics stay with their established owners. Kybernetes manages the availability and processing permission of hosting components. |
| Mneme and Mnemosyne | Mneme governs active managed-information access and the Pragma SubscriptionMap. Mnemosyne and its PersistenceService retain authoritative durable InformationUnit responsibilities. |
| Pylai and Petasos | Every Pylai instance and relevant Petasos processing participant respect effective processing permission. Pylai owns its ingress/egress boundary. Petasos retains subscription matching, work creation and routing, including destination selection and queue semantics. |
| Themis and Kleio | Themis evaluates Harmonia policy. Kleio owns governed AuditEvent capture and the applicable durability obligations. The predecessor's Kleio Agent/Satellite design and Artemis transport candidate retain their standing. |
| Artemis and Infinispan | Kybernetes integrates operational status and lifecycle for managed infrastructure. Artemis supplies its messaging role. The Mneme Standard Cache uses the distributed multi-site Infinispan Server/Hot Rod direction subject to topology validation. The Workflow Cache uses embedded Infinispan LOCAL in the execution JVM. |
| Other managed SoftwareComponents | Ergon instances, managed services and middleware retain their respective execution and lifecycle semantics. Kybernetes supplies common operational supervision and processing control. |

Draft 000.003 reconciled the earlier Praxis Management Engine wording
with the repository's established Energeia/Praxis and Ponos ownership.
The detailed runtime allocation of management integration remains open.
[Repository Praxis/Ponos boundary][guardrails] ·
[Draft 000.003 responsibilities][predecessor-responsibilities] ·
[Kleio Audit Agent and Satellite][kleio] · [Mneme Cache Architecture][mneme-cache]

## 8. Security, privacy and integrity

LogEvents and AuditEvents carry historical evidence. Retrospective correlation
supports investigation and assurance. Current control state and processing
permission remain Kybernetes decisions. Prometheus observations and Grafana
views retain their evidential scope. Kleio retains mandatory authoritative
AuditEvent capture.
[AX-07 and Kleio capture authority][security] · [Harmonia Logging Architecture][logging]

Security is holistic and pervasive. Privacy and information integrity are
mandatory. All governed operations remain subject to Themis, including
registration, service-to-service communications, state requests and
notifications, HTTP and JGroups-RMI management, persistence and disclosure
through observability interfaces. Apply the applicable PEP/PDP and Passport
rules, authenticate participating identities and establish their authorised
control scope. Native JGroups authentication and encryption protect its
channels. Membership supplies connectivity information and conveys no
operation-level authority. Keep processing permission separate from
authorisation. Themis policy also governs bootstrap, diagnostic and recovery
operations. Themis can establish and recover itself independently of
Kybernetes processing permission.
The independent console path uses an appropriate established security
context under that policy, including while runtime processing permission
is unavailable. Essential console diagnostics remain subject to privacy and
information-integrity requirements.
Kleio retains responsibility for governed Audit.
Protect the origin and integrity of observations and decisions, enforce
governed access to historical data, and keep PHI out of non-clinical
diagnostic output, metrics and views. Preserve uncertainty about a
state-changing outcome or exclusive authority across partitions and
timeouts. [AX-14, AX-15 and AX-18][axioms] ·
[Themis and diagnostic logging invariants][security-guardrails]

## 9. Implementation guardrails

### 9.1 Mandatory architectural guardrails

| Guardrail | Required behaviour |
| --- | --- |
| Governed state changes | Validate the actor, scope, applicable current state and transition preconditions. Concurrent CentralEngines must preserve one authoritative outcome for mutually exclusive actions. JGroups membership, timeouts and database connectivity cannot confer authority. |
| Transaction boundaries and uncertain writes | For a transition that requires durable state, establish the authorised transaction outcome before applying or publishing the transition as effective. The §3.1 halt distribution is independent of database commit. Distinguish confirmed commit, confirmed non-occurrence and an indeterminate outcome, including loss of a commit response. Reconcile through authoritative evidence before any replay that could duplicate or conflict with the effect. Automatic retries require a demonstrably safe operation contract. |
| Recovery and registration freshness | Restore applicable authoritative control before issuing new permission. Re-establish current registration, readiness and control using evidence valid for the instance and deployment scope. Keep stale replica data, retained history and superseded status out of live permission and routing decisions. |
| Operational-state propagation | Preserve the scope, authority and currency of state decisions during propagation and rejoin. An affected agent unable to establish valid permission adopts local hold independently. A delayed or repeated message alone cannot lift a current hold or repeat an authoritative transition. Preserve uncertainty about which recipients have applied a decision where delivery or enforcement is unconfirmed. |
| Essential-service progress | Use qualified functional evidence for both essential services. Distinguish local reachability, surviving HA capacity and service-wide loss. Use the independent Local-Logger console path in §5 for essential infrastructure diagnostics. Keep failure detection, hold enforcement and restoration runnable while ordinary synchronous calls are blocked. |
| Observation and security boundaries | Keep Prometheus and Grafana observational. Apply Themis to registration, control, data retrieval and recovery. Preserve the origin, scope and integrity of decisions and observations, and exclude PHI from diagnostic output, metrics and views. |

### 9.2 Recommended implementation practices

- Correlate requests, transaction outcomes, propagated decisions and
  recovery observations with permitted identifiers. Record enough context
  to distinguish a rejected request, a lost reply and a committed decision
  during diagnosis.
- Check deployment startup, shutdown and restart dependencies beginning
  with JGroups, PostgreSQL, Themis and both Logging channels. Review
  lifecycle handlers and worker utilisation under blocked synchronous
  calls, including the resources needed by retries and restoration.
- Expose the time and scope of the last valid observation and show an
  explicit stale or unknown state in Grafana or any Vue/TypeScript
  operational view. Measure rejoin and state propagation behaviour using
  representative delays and interruption before tuning.

## 10. Boundary Points for Subsequent Definition

| Boundary | Outstanding definition |
| --- | --- |
| `Kybernetes.CentralEngine` ↔ peer instances / PostgreSQL | Establish the exclusivity and reconciliation mechanics for control decisions that require durable state after partition or failover (OD-01–03). Halt distribution and clearance follow §3.1. |
| `Kybernetes.Agent` ↔ `Kybernetes.CentralEngine` | Define when a permission remains current and how participants evidence effective hold or renewed permission across interruption and rejoin under §3.1 (OD-04, OD-06). |
| Python modules ↔ Kybernetes | Participation in the common status and control contract (OD-05). |
| Kybernetes ↔ Ponos.Epistates / Petasos | Governed registry access, snapshot consistency and notification semantics (OD-08–09). |
| Kybernetes ↔ Pylai / Petasos / work executors | Handoff from effective holds to admission, draining and recovery of work (OD-07). |
| Kybernetes ↔ Logging and other managed infrastructure | Define the qualified signals for loss of either Logging delivery path or persistence, and the evidence used to verify service readiness under the automatic halt-clearance rule (OD-04, OD-08, OD-10). The independent console diagnostic route is established in §5. |
| Themis ↔ automated control and operational data access | Define how the applicable service identities and policy enforcement attach during recovery and at governed read boundaries (OD-11). |

The deployment/release reconciliation recorded as OD-12 retains its deferred
standing. VM and container participation assumptions in §2 carry forward.
[Earlier open decisions][predecessor-open]

## 11. Conformance and review standing

Progressive verification should exercise the control, observation and
persistence paths together. Apply the 95/5 philosophy to meaningful
negative, interruption and recovery scenarios. Document class and operation
ownership, concurrency, authority and failure behaviour so newcomers can
follow the contracts across Java/Jakarta EE, Python and Vue/TypeScript
integration points where applicable. [Harmonia Implementation Guide][implementation-guide]

1. Verify HTTP and JGroups-RMI access, relevant Java/WildFly/Python agent
   participation, registry lifetime and re-registration, and startup gating
   through controlled permission and readiness.
2. Exercise agent, CentralEngine, Log-Central and site failure, partial and
   full loss of each essential service, PostgreSQL lag and failover, and
   JGroups partition and rejoin. Include competing updates, loss of a commit
   response and delayed status. Verify that uncertainty cannot grant
   permission, and distinguish local hold from an attributable global decision.
   Exercise an authoritative Themis integrity failure and total loss of the
   PostgreSQL pair. Verify JGroups halt distribution without database access,
   independent local hold on control expiry, automatic clearance after all
   restoration checks, and participant readiness and permission before resumption.
3. Verify Pylai, Petasos and work-executor behaviour during holds, recovery,
   delayed registration/status messages and in-flight work. Check that the
   registry and SubscriptionMap retain their distinct meaning and ownership.
4. Verify essential console diagnostics and control progress during
   bootstrap, failure handling, shutdown and recovery with either essential
   service DOWN and ordinary synchronous logging blocked pending acceptance.
   Verify holds and Themis enforcement, privacy and integrity during
   normal operation and failures. Exercise stale or missing metrics and
   unavailable dashboards while otherwise valid processing and Logging
   delivery continue.

AX-04 and AX-18 keep decision authority with Kybernetes and domain
responsibilities with their owners. AX-05 and AX-06 distinguish live
presence, history and authoritative durable information. AX-07 governs
control and observation access. AX-10, AX-14 and AX-15 apply to distributed
failure, distinctions among availability and control facts, and unresolved
outcomes. AX-17 preserves open boundaries for subsequent definition. This
revision records the selected design and verification expectations at offline
draft standing.
[Architectural Axioms][axioms]

[predecessor]: DRP-Kybernetes-Reference-Architecture.Draft.000.006.md
[lineage]: DRP-Kybernetes-Reference-Architecture.Draft.000.002.md
[predecessor-components]: DRP-Kybernetes-Reference-Architecture.Draft.000.002.md#4-conceptual-architecture
[predecessor-state]: DRP-Kybernetes-Reference-Architecture.Draft.000.002.md#6-operational-state-model
[predecessor-startup]: DRP-Kybernetes-Reference-Architecture.Draft.000.002.md#7-lifecycle-and-startup-dependency
[predecessor-registry]: DRP-Kybernetes-Reference-Architecture.Draft.000.002.md#83-kybernetes-softwarecomponent-registry-mneme-mnemosyne-and-subscriptionmap
[predecessor-responsibilities]: DRP-Kybernetes-Reference-Architecture.Draft.000.003.md#7-managed-component-boundaries
[predecessor-open]: DRP-Kybernetes-Reference-Architecture.Draft.000.002.md#11-open-design-decisions
[logging]: DRP-Harmonia-Logging-Architecture.Draft.000.005.md
[logging-diagnostics]: DRP-Harmonia-Logging-Architecture.Draft.000.005.md#32-essential-infrastructure-diagnostics
[implementation-guide]: ../../../docs/implementation/Harmonia-Implementation-Guide-Philosophy.md
[axioms]: ../../governance/architectural-axioms.md
[guardrails]: ../../../AGENTS.md#2-system-taxonomy--module-hierarchy
[security-guardrails]: ../../../AGENTS.md#invariant-6-default-deny-security-governance-themis
[security]: ../../governance/architectural-axioms.md#kleio-mandatory-capture-authority
[log-storage]: ../../continuum/strategy/capability/feature/dc834220d641479583cddcba215507df.md
[dependency]: ../../continuum/strategy/capability/feature/5201fc52992d4eaba0cd2e8efbc2c3f2.md
[degradation]: ../../continuum/strategy/capability/feature/1713a61f19764fc685931e34da0ec979.md
[isolation]: ../../continuum/strategy/capability/feature/e5b17acd736342ca8208fe11a13321db.md
[restoration]: ../../continuum/strategy/capability/feature/1e9ceeaf36f34096bc8a7e0ac7e0b1eb.md
[health]: ../../continuum/strategy/capability/a74e862ad1af4966b9d18fef2831a202.md
[performance]: ../../continuum/strategy/capability/e1aca875df3c479690da65cf77fca9c4.md
[kleio]: DRP-Kleio-Audit-Agent-and-Satellite.Draft.000.003.md
[themis-recovery]: DRP-Authentication-Authorisation-Framework.Draft.000.010.md#92-authoritative-persistence-and-recovery
[mneme-cache]: DRP-Mneme-Cache-Architecture.Final.001.md
