<!-- Copyright (c) 2026 Mark Hunter. SPDX-License-Identifier: GPL-3.0-or-later -->

# Kybernetes Reference Architecture — Draft 000.003

| Review field | Value |
| --- | --- |
| Revision | Draft.000.003 |
| Target | Harmonia R0.5.0 — Full-Function Operational Alpha |
| Architecture baseline | 1.1.26 |
| Standing | Offline design consolidation for Solution Architect review |
| Prepared by | Codex |
| Solution Architect | Mark Hunter |
| Predecessor | [Kybernetes Reference Architecture, Draft 000.002, 2026-11-30][predecessor] |

## 1. Purpose and decision lineage

Kybernetes is Harmonia's common OAM Control Plane. It supervises the startup,
operation, recovery and shutdown of heterogeneous Harmonia SoftwareComponents,
maintains their registration and operational status, and controls when they
can process work. The former name `Harmonia-OAM-ControlPlane` refers to this
same architectural subject. `Kybernetes.Agent` names its distributed runtime
agents and `Kybernetes.CentralEngine` names the central supervisory service and
its instances. Draft 000.003 consolidates the selected R0.5.0 operational
infrastructure alongside the registration, lifecycle, state and responsibility
decisions in Draft 000.002. Its HA direction retains N+1 and multi-site
resilience. [Predecessor §§1–3][predecessor]

## 2. Control-plane components and deployment

| Component | Architectural responsibility |
| --- | --- |
| `Kybernetes.Agent` | Deployment-local integration for the managed runtime. Maintains its control connection, reports the operational condition of managed software, receives status updates, supports lifecycle operations, enforces effective local processing permission, and enters local hold when valid authoritative control is unavailable. |
| `Kybernetes.CentralEngine` | Instances collectively provide SoftwareComponent registration and discovery, authoritative operational status and supervision, startup/shutdown/recovery coordination, authoritative solution state, and processing permission and applicable state changes. They distribute decisions to participants and expose HTTP and JGroups-RMI management interfaces. |
| JGroups | Distributed connectivity between participating points, including communications for heartbeats, status, notifications and control. Membership and delivery provide observations. Kybernetes determines their operational meaning. |
| Replicated PostgreSQL | Direct persistence for Kybernetes-owned operational information, used by CentralEngine instances. The authoritative update and recovery rules remain Kybernetes responsibilities. |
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

Kybernetes persistence, Logging's Log-Persistence and Mnemosyne have distinct
logical ownership, information and access boundaries even where they use
the same database technology. CentralEngine's direct use of its PostgreSQL
store is specific to Kybernetes-owned information. Mneme-facing access and
Mnemosyne's authoritative durable state govern managed InformationUnits.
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
effective local decision. API signatures, transition and acknowledgement
details, stale-state handling and rejoin behaviour remain for subsequent
design. [Predecessor §6][predecessor-state]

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

[Predecessor §7][predecessor-startup] · [NoFalseHealthyOnIsolation][isolation] ·
[RestorationVerified][restoration]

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
governed registry boundary. [Predecessor §8.3][predecessor-registry]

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
state transition. Incidents affecting persistence or connectivity must be
assessed for their effect on the service's actual ability to operate and
recover. [Service Dependency Awareness][dependency] ·
[Degradation State Recognition][degradation]

The essential Logging path is in-JVM Log-Satellite over JGroups to clustered
Log-Central, then onward to common PostgreSQL Log-Persistence. A parallel
Local-Logger writes to the console. Log-Central receipt acknowledgement
transfers forwarding responsibility from the satellite. Persistence commit
is a separate event. Kybernetes uses Logging availability evidence for
operational supervision while Logging retains responsibility for its
delivery path. The R0.5.0 Logging decision supersedes the predecessor's
rsyslog references, including the rsyslog bridge and supervision assumptions.
[Harmonia Logging Architecture, Draft 000.001][logging]

## 6. Monitoring and visualisation

Prometheus provides observations and measurements for service health,
dependencies and performance. A missing, stale or conflicting observation
retains that qualification. Kybernetes owns the interpretation used for
authoritative operational state and permission to process. Collection and
translation responsibilities at the metrics boundary remain a design detail
so long as observations retain their meaning and qualification.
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

The predecessor §8.2 placed Praxis Management Engine wording within the Ponos
domain. Apply the repository's established Praxis and Ponos ownership
boundary above. The detailed runtime allocation of management integration
remains open. [Repository Praxis/Ponos boundary][guardrails] ·
[Predecessor responsibilities][predecessor-responsibilities] ·
[Kleio Audit Agent and Satellite][kleio] · [Mneme Cache Architecture][mneme-cache]

## 8. Security, privacy and integrity

**Logging and Audit are strictly separate.** LogEvents support operational
diagnostics. Kleio retains mandatory authoritative AuditEvent capture.
Kybernetes operational records, Prometheus observations and Grafana views
carry their own scope and establish no audit authority.
[AX-07 and Kleio capture authority][security] · [Harmonia Logging Architecture][logging]

Security is holistic and pervasive. Privacy and information integrity are
mandatory. All governed operations remain subject to Themis, including
registration, service-to-service communications, state requests and
notifications, HTTP and JGroups-RMI management, persistence and disclosure
through observability interfaces. Apply the applicable PEP/PDP and Passport
rules, authenticate participating identities and establish their authorised
control scope. Keep processing permission separate from authorisation.
Protect the origin and integrity of observations and decisions, enforce
governed access to historical data, and keep PHI out of non-clinical
diagnostic output, metrics and views. Preserve uncertainty about a
state-changing outcome or exclusive authority across partitions and
timeouts. [AX-14, AX-15 and AX-18][axioms] ·
[Themis and diagnostic logging invariants][security-guardrails]

## 9. Outstanding viability issues

- **Authoritative control and durable recovery (OD-01–03, OD-06).** Establish
  how CentralEngine instances preserve a single authoritative control outcome
  across membership splits, competing updates and recovery, including what
  survives in PostgreSQL and what establishes a valid permission after
  write uncertainty, replica lag or loss.
- **Essential-service availability and bootstrap (OD-04, OD-08, OD-10).**
  Establish which observations qualify Logging and Kybernetes availability
  during partial and complete failure and recovery. Ensure the supervision
  and recovery paths can run while normal processing is held.
- **Registration, permission and work transitions (OD-06–09).** Qualify
  instance presence and current decisions at admission and re-entry so stale
  registrations or delayed control messages cannot reopen ingress or enable
  invalid destinations. Owning workflows must define the fate of accepted work
  during holds and shutdown.
- **Governed access and control (OD-11).** Establish trusted participant
  identity and Themis enforcement across registration, automated control and
  disclosure so unauthorised participants cannot change state or read
  protected information.

The predecessor's deployment/release reconciliation (OD-12) is outside this
R0.5.0 design consolidation. The VM and container participation assumptions
in §2 carry forward. [Predecessor open decisions][predecessor-open]

## 10. Boundary Points for Subsequent Definition

| Boundary | Outstanding definition |
| --- | --- |
| `Kybernetes.CentralEngine` ↔ peer instances / PostgreSQL | Allocation of authoritative updates, durable operational records and safe recovery across HA members and persistence (OD-01–03). |
| `Kybernetes.Agent` ↔ `Kybernetes.CentralEngine` | Status, permission and hold exchange, including currency and recovery across JGroups membership changes (OD-04, OD-06). |
| Python modules ↔ Kybernetes | Participation in the common status and control contract (OD-05). |
| Kybernetes ↔ Ponos.Epistates / Petasos | Governed registry access, snapshot consistency and notification semantics (OD-08–09). |
| Kybernetes ↔ Pylai / Petasos / work executors | Handoff from effective holds to admission, draining and recovery of work (OD-07). |
| Kybernetes ↔ Logging and other managed infrastructure | Availability and lifecycle signals, their qualification and where supervision attaches (OD-10). |
| Prometheus ↔ instrumented components / Kybernetes | Collection, translation, and consumption of qualified measurements. |
| Grafana ↔ operational data sources | Governed read access and presentation of observations and history. |

## 11. Conformance and review standing

Progressive verification should exercise the existing control contracts and
the selected observation and persistence paths together.

1. Verify HTTP and JGroups-RMI access, relevant Java/WildFly/Python agent
   participation, registry lifetime and re-registration, and startup gating
   through controlled permission and readiness.
2. Exercise agent, CentralEngine, Log-Central and site failure, partial and
   full loss of each essential service, PostgreSQL lag/partition/recovery,
   and JGroups partition and rejoin. Establish the actual control outcome
   where communication fails during a state change. Verify the difference
   between local hold and an attributable global decision.
3. Verify Pylai, Petasos and work-executor behaviour during holds, recovery,
   delayed registration/status messages and in-flight work. Check that the
   registry and SubscriptionMap retain their distinct meaning and ownership.
4. Verify Themis enforcement, privacy and integrity during normal operation
   and failures. Exercise stale or missing metrics and unavailable dashboards
   while measuring their actual impact on otherwise valid processing and
   Logging delivery.

AX-04 and AX-18 keep decision authority with Kybernetes and domain
responsibilities with their owners. AX-05 and AX-06 distinguish live
presence, history and authoritative durable information. AX-07 governs
control and observation access. AX-10, AX-14 and AX-15 apply to distributed
failure, distinctions among availability and control facts, and unresolved
outcomes. AX-17 preserves open boundaries for subsequent definition. This
revision records the selected design at draft standing. Continuum
incorporation and implementation verification are outside this consolidation.
[Architectural Axioms][axioms]

[predecessor]: DRP-Kybernetes-Reference-Architecture.Draft.000.002.md
[predecessor-components]: DRP-Kybernetes-Reference-Architecture.Draft.000.002.md#4-conceptual-architecture
[predecessor-state]: DRP-Kybernetes-Reference-Architecture.Draft.000.002.md#6-operational-state-model
[predecessor-startup]: DRP-Kybernetes-Reference-Architecture.Draft.000.002.md#7-lifecycle-and-startup-dependency
[predecessor-registry]: DRP-Kybernetes-Reference-Architecture.Draft.000.002.md#83-kybernetes-softwarecomponent-registry-mneme-mnemosyne-and-subscriptionmap
[predecessor-responsibilities]: DRP-Kybernetes-Reference-Architecture.Draft.000.002.md#8-relationships-to-other-harmonia-components
[predecessor-open]: DRP-Kybernetes-Reference-Architecture.Draft.000.002.md#11-open-design-decisions
[logging]: DRP-Harmonia-Logging-Architecture.Draft.000.001.md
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
[kleio]: DRP-Kleio-Audit-Agent-and-Satellite.Draft.000.001.md
[mneme-cache]: DRP-Mneme-Cache-Architecture.Final.001.md
