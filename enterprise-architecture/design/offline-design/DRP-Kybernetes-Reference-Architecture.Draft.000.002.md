<!-- Copyright (c) 2026 Mark Hunter. SPDX-License-Identifier: GPL-3.0-or-later -->

# Kybernetes — Harmonia OAM Control Plane Reference Architecture

**Design Review Proposal (DRP)** · **Draft.000.002** · **For Solution Architect review**  
**Date:** 30 November 2026  
**Architecture baseline:** Harmonia 1.1.26 (current accepted baseline as understood in this design session; verify against the repository when incorporating)  
**Subject:** Kybernetes (formerly Harmonia-OAM-ControlPlane) — distributed operational management, SoftwareComponent orchestration and solution operational state  
**Authority:** This DRP records accepted design-session decisions and identifies matters requiring further design. It is not an incorporated Architecture Continuum baseline or an implementation instruction.

## 1. Purpose

Define the reference architecture for **Kybernetes**, the foundational distributed operational management framework required for controlled startup, supervision, operational-state coordination, ingress gating and recovery across Harmonia's heterogeneous SoftwareComponents.

This architecture has been identified while designing Ponos.Epistates, the SubscriptionMap and Petasos ingress behaviour. It is deliberately broader than those features: **the Control Plane is a common Harmonia runtime capability**, not a specialised subsystem of Ponos, Mneme or Petasos.

## 2. Decision and architectural position

**Naming decision (30 November 2026):** `Kybernetes` is the accepted proper name for the Harmonia OAM Control Plane. `Kybernetes.CentralEngine` names the central supervisory service/instances, and `Kybernetes.Agent` names its distributed runtime agents. Legacy wording `Harmonia-OAM-ControlPlane` denotes the same architectural subject, not an additional component.

The Solution Architect has selected **Kybernetes, a Harmonia-native OAM Control Plane**, rather than adopting Kubernetes, K3s, Juju or Apache Brooklyn as the defining operational-control framework.

The accepted reference-architecture direction is:

1. **Kybernetes** comprises a distributed set of applications/modules deployed on the relevant VMs and containers hosting Harmonia software.
2. The deployment forms include **WildFly WAR modules**, **standalone command-line Java applications**, and **discrete Python modules**.
3. The Control Plane uses **JGroups** to establish connectivity among its participating points.
4. **`Kybernetes.CentralEngine` instances** provide central management services.
5. `Kybernetes.CentralEngine` instances use **a replicated PostgreSQL engine for direct persistence** of Control-Plane-owned state.
6. `Kybernetes.CentralEngine` APIs are accessible over **HTTP** or **JGroups-RMI** services.
7. A Control-Plane capability must be available before other managed application modules are permitted to enter ordinary processing. Startup and processing permission are distinct conditions.

**Design boundary:** The decision selects the Control Plane's architecture, not a detailed JGroups topology, specific PostgreSQL replication mechanism, protocol version, class design or deployment packaging for every runtime.

## 3. Architectural drivers

### 3.1 Heterogeneous execution environment

Harmonia includes WildFly/Jakarta EE applications, independent Java/JVM facilities, Python services, and supporting infrastructure including messaging, logging, caching and persistence capabilities. Common control must not depend on every component being a Kubernetes workload or a WildFly application.

### 3.2 Availability and failure containment

The framework must support the governed N+1/multi-site resilience direction, component and site failures, recovery, and the distinction between local loss of operational control and a solution-wide hold. **Component connectivity, management-plane availability, control authority and application processing permission are different facts.**

### 3.3 Safe ingress and work processing

Pylai instances and other ingress participants must not accept normal traffic merely because a process is running when the solution has not established permission to process. Inability to obtain valid operational-control status is sufficient to prevent the affected participant from normal processing; this must not falsely assert that the authoritative *global* state changed.

### 3.4 Avoiding duplicated orchestration

The Control Plane is the common SoftwareComponent operational orchestration facility. Specialised services such as Ponos.Epistates and Praxis retain their domain-specific responsibilities rather than building independent, conflicting infrastructure supervisors.

## 4. Conceptual architecture

```text
              Kybernetes

       +----------------------------------------+
       | Kybernetes.CentralEngine instances    |
       | - supervisory control                 |
       | - SoftwareComponent orchestration     |
       | - operational-state authority         |
       | - HTTP and JGroups-RMI interfaces     |
       +-------------------+--------------------+
                           |
                           | Direct governed OAM persistence
                           v
                 +---------------------+
                 | Replicated          |
                 | PostgreSQL          |
                 +---------------------+

           JGroups connectivity / control exchange
                   (topology TBD)
                /          |           \
               v           v            v
     +----------------+ +---------------+ +----------------+
     | WildFly OAM    | | Standalone    | | Python-facing  |
     | runtime module | | Java OAM app  | | OAM module     |
     +-------+--------+ +-------+-------+ +-------+--------+
             |                  |                 |
       WildFly modules     JVM services      Python services
       incl. Pylai,       / processes       / processes
       Ponos, etc.

    The mechanism by which Python modules participate in the
    Java/JGroups control domain is an explicit design question.
```

The drawing is a logical view, **not** an assertion that every module connects directly to JGroups through the same in-process library or that any CentralEngine is a single active master.

## 5. Logical building blocks and responsibilities

### 5.1 `Kybernetes.Agent` — distributed Control-Plane runtime

A deployment-local Control-Plane participant:

- establishes and maintains its applicable connection to the Control Plane;
- reports the operational condition of the software it manages;
- receives and makes available Control-Plane status updates;
- maintains and enforces the local **effective** permission to process;
- provides lifecycle and supervision integration appropriate to its host/runtime; and
- enters a fail-safe local hold when valid authoritative operational control is unavailable.

Java and Python realisations should expose equivalent *logical* contracts; this DRP does not require identical language APIs or assert that a Python module runs JGroups natively.

### 5.2 `Kybernetes.CentralEngine`

The **`Kybernetes.CentralEngine` instances** collectively provide:

- registration/discovery and operational supervision of SoftwareComponent instances;
- visibility of component health, readiness and operational relationships;
- coordination of startup, shutdown and recovery;
- the authoritative solution operational-state management capability;
- distribution of appropriate state changes to runtime participants;
- HTTP and JGroups-RMI service access; and
- direct persistence of Control-Plane-owned information to replicated PostgreSQL.

The precise distribution of responsibilities between `Kybernetes.CentralEngine` instances, including leadership, concurrent control decisions, fencing and recovery, is **not yet decided**.

### 5.3 Replicated PostgreSQL persistence

Replicated PostgreSQL provides the persistent store used **directly by CentralEngines** for OAM control-plane state. This is a **specific Control-Plane persistence boundary**, not a general authorisation to bypass Mneme/Mnemosyne for InformationUnits or application information.

The data requiring durability, authoritative update rules, replica consistency, failure response and restore semantics remain to be defined. Persisted operational records must not be confused with proof that a currently referenced process is alive.

### 5.4 JGroups communications

JGroups is the selected distributed connectivity mechanism among Control-Plane points. It supports the intended heartbeat, state-notification and control interactions; **JGroups-RMI** is one of the specified service interface forms.

Cluster membership alone is neither authoritative permission to process nor proof that a remote component's previous work has ceased. The membership/partition/authority protocol must address these distinctions explicitly.

### 5.5 Managed SoftwareComponents

All relevant Harmonia SoftwareComponents, including **every Pylai instance**, participate in operational-state control. The population encompasses Ergon and its subclassed forms, Ponos.Epistates, the Praxis Management Engine, Mneme, Petasos and the supporting services managed by the Control Plane.

The precise allocation of agent/host boundaries to PostgreSQL, Artemis, Infinispan, rsyslog and other third-party infrastructure is a realisation question: the architecture requires their orchestration and health/dependency awareness, not necessarily an in-process OAM library inside every third-party daemon.

## 6. Operational state model

### 6.1 Solution states

The initial named operational-state vocabulary derives from the established design discussion:

```java
SOLUTION_OPERATIONAL_STATE {
    STARTING,
    OPERATIONAL,
    HOLD_LOCAL,
    HOLD_GLOBAL,
    STOPPING
}
```

**Important semantic distinction:** `HOLD_LOCAL` denotes the *effective local hold condition* of a participant; it does not necessarily mean that a globally authoritative solution-state record has become `HOLD_LOCAL`. The exact state types and their allocation to solution versus component may be refined in subsequent modelling, preserving this distinction.

### 6.2 Bidirectional status contract

The Control Plane follows a **bidirectional status/reporting model**, rather than a simple polling-only heartbeat:

```text
HeartbeatClient.StatusReport:
    STARTING | STOPPING | FAILED | OPERATIONAL | INDETERMINATE

HeartbeatClient.StatusChangeRequest:
    CAN_PROCESS | LOCAL_HOLD

HeartbeatClient.StatusReceiver:
    receives operational status updates/notifications
```

These names record the conceptual contract discussed; their exact API signatures, direction-of-authority semantics and transition rules remain design work. A component's self-reported `OPERATIONAL` condition is **not by itself authority to process**.

### 6.3 Processing permission and fail-safe behaviour

- A participant may process normal traffic only when the effective operational-control decision permits it.
- Loss of access to valid authoritative heartbeat/control information is sufficient for the **affected local participant** to adopt `HOLD_LOCAL`/not-process behaviour.
- A local communication failure must not automatically be interpreted as an authoritative `HOLD_GLOBAL` decision for every participant.
- A `HOLD_GLOBAL` decision must be distributed to and enforced by the affected participants, subject to eventual protocol design.
- `STARTING`, `STOPPING` and recovery must not be silently treated as full processing permission.
- Safety of already accepted/in-flight work, draining and replay remain responsibilities of the owning application/workflow contracts and require explicit transition semantics.

## 7. Lifecycle and startup dependency

The OAM capability is a **foundational bootstrap dependency**:

1. Deploy or start the local Control-Plane runtime and establish its required operational capability.
2. Establish the applicable connection/status/control contract with the Control Plane.
3. Start or enable the managed runtime's application modules and specialised services under lifecycle orchestration.
4. Permit **normal processing only after** the required Control-Plane permission and service readiness conditions are satisfied.

These are **logical ordering constraints**, not a mandate that every workload start strictly sequentially or that every deployment use a particular WildFly boot hook. A healthy OAM module does not imply that the whole solution is already `OPERATIONAL`.

The Control Plane's own bootstrap and recovery cannot depend circularly on a downstream Harmonia service that is itself prohibited from starting until Control Plane readiness.

## 8. Relationships to other Harmonia components

### 8.1 Ponos and Ponos.Epistates

**Ponos** remains the conceptual framework grouping Ergons and associated services. **Ponos.Epistates** is the named highly available WildFly application providing centralised Ergon-enabling and supervisory services. Ponos.Epistates is **managed by the OAM Control Plane**; it does not replace the common SoftwareComponent Control Plane.

### 8.2 Praxis and Praxis Management Engine

Praxis governs non-Digital-Twin execution rules. Its management engine operates within the Ponos domain and coordinates the relevant work lifecycle. The OAM Control Plane manages the operational availability and permission-to-process of the hosting SoftwareComponents; it does **not** assume responsibility for Pragmatosis/JobCard execution semantics.

### 8.3 Kybernetes SoftwareComponent registry; Mneme, Mnemosyne and SubscriptionMap

The logical **SubscriptionMap** is:

```java
Map<Topic, List<PragmaSubscription>>
```

The associated registered-component map discussed in this design is:

```java
Map<Topic, List<SoftwareComponentReference>>
```

The first represents logical subscriptions. The second represents registered runtime instances for a software concept and permits multiple instances of one Ergon for high availability and workload distribution.

**Accepted ownership:** `Kybernetes` **owns and maintains** the live SoftwareComponent registry, `Map<Topic, List<SoftwareComponentReference>>`. `Topic` identifies the logical SoftwareComponent concept; a `SoftwareComponentReference` identifies a registered runtime instance. Operational registration and presence are **not** a second Mneme-managed map. Historical or persisted records must not be treated as proof that an instance remains active after complete Control-Plane recovery.

The **SubscriptionMap**, `Map<Topic, List<PragmaSubscription>>`, remains a **Mneme-managed** information capability under **Ponos** control, using `SubscriberClient` and Ponos.Epistates. The registry and subscriptions therefore have distinct owners and lifecycles. Ponos.Epistates and Petasos must consult or consume the Kybernetes registry through governed interfaces; exact access, snapshot consistency and notification contracts remain open, but **registry ownership is not open**.

Previously established `SubscriberClient` operations include:

```java
registerSoftwareComponent(Topic softwareConcept,
                          SoftwareComponentReference component);

registerSubscription(Topic softwareConcept,
                     SoftwareComponentReference component,
                     List<PragmaSubscription> subscriptions);
```

These are illustrative discussion signatures, not implementation commitments.

**Persisted logical subscriptions and ephemeral live component registrations are different kinds of state.** Active SoftwareComponent registrations do **not** survive complete loss or shutdown of the Control Plane as authoritative evidence of live instances. On recovery, Kybernetes must re-establish current instance presence; any retained history does not make a stale registration live. Loss of all Ponos.Epistates instances alone does not transfer this registry to Mneme or imply that Kybernetes itself has lost its active registrations.

### 8.4 Petasos and Pylai

Pylai ingress and Petasos processing must respect effective Control-Plane processing permission. This addresses the initially identified danger of admitting traffic while operational state is unavailable or registrations are being reconstructed.

Subscription matching, work creation and routing remain Petasos responsibilities. The Control Plane does not decide a Pragmatosis's final destination instance or redefine Petasos queue semantics as part of this DRP.

### 8.5 Logging, audit, cache and messaging

The Control Plane must supervise or integrate with Harmonia's selected/candidate middleware without substituting for their own functional responsibilities:

- **Operational logging:** in-JVM Log-Satellite and rsyslog-based Log-Server strategy, with the separate console Local-Logger path.
- **Audit:** Kleio Audit Agent/Satellite logical capture integration; Artemis is the preferred **candidate** transport, with mandatory-audit durability boundaries still subject to design.
- **Mneme Standard Cache:** multi-site distributed Infinispan Server with Hot Rod access, subject to topology validation.
- **Mneme Workflow Cache:** embedded Infinispan LOCAL cache in the execution JVM.
- **Information persistence:** Mnemosyne/PersistenceService retain governed InformationUnit authority; replicated PostgreSQL in this DRP is explicitly for Control-Plane-owned persistence.

The Control Plane must not bypass Themis. Operational permission to process and Themis authorisation are **separate requirements**: neither substitutes for the other.

## 9. Security and authority invariants

1. **Nothing bypasses Themis.** Control-Plane registration, management operations, notifications, control APIs, service-to-service communications and information disclosure must comply with applicable Themis-governed PEP/PDP and Passport rules.
2. Identity/authentication of each participating node, process or module and its authorised scope of control must be established; mere network membership is not sufficient authority.
3. A status reporter does not automatically have authority to declare global solution state.
4. Local holds and the global control decision must be distinguishable and attributable.
5. When the Control Plane is partitioned, authority to perform mutually exclusive state-changing operations must not be inferred from connectivity or timeouts alone.
6. The OAM state store is not an alternative authorisation or audit authority.

## 10. Failure and recovery scenarios requiring explicit contracts

The detailed model shall account for at least:

- a single OAM runtime/agent failure and subsequent restart;
- loss of connectivity from one Pylai or Ergon instance while the rest of the solution remains operational;
- CentralEngine instance failure and restoration;
- loss of all CentralEngines and their later recovery;
- loss, lag or partition of replicated PostgreSQL;
- JGroups split membership / site partition and potential competing management authorities;
- loss of communication while a permission/state change is in flight;
- startup or shutdown during active ingress or work execution;
- component registration races, stale references and delayed notifications;
- differing observed health, advertised readiness and permission to process; and
- orderly re-entry from `HOLD_LOCAL` or `HOLD_GLOBAL` without prematurely reopening ingress.

No specific timing threshold, fencing algorithm, quorum scheme, retry policy or availability guarantee is asserted here without evidence.

## 11. Open design decisions

**OD-01 — State authority.** Exact central authority and replication model for global operational state; relationship between CentralEngine members and persisted state.

**OD-02 — HA and partition safety.** Leader/coordinator selection if needed, fencing, split-brain exclusion and recovery authority across sites.

**OD-03 — PostgreSQL durability.** Replication mode, write acknowledgement, failover semantics and which Control-Plane records must survive total service failure.

**OD-04 — JGroups topology.** Membership domains, transport, cross-site links, JGroups-RMI service exposure, network/security boundaries and failure detection.

**OD-05 — Python participation.** Bridge/proxy/sidecar or alternative interoperable access model for Python modules in the JGroups-based control domain, preserving the accepted connectivity direction.

**OD-06 — Operational state protocol.** Complete types, commands, transitions, acknowledgements, versioning, stale-state rejection, rejoin and recovery semantics.

**OD-07 — Ingress and in-flight work.** How Pylai, Petasos and work executors enforce each hold/stop condition; behaviour of accepted work during transitions.

**OD-08 — Component topology.** Logical SoftwareComponent identity, concrete instance identity, dependency graph, registration lifetime, health and readiness criteria.

**OD-09 — Registry consumption.** Define the governed Kybernetes registry query/notification interface for Ponos.Epistates and Petasos, including consistency, expiry and failure semantics. Ownership of `Map<Topic, List<SoftwareComponentReference>>` by Kybernetes is decided.

**OD-10 — Third-party supervision.** Effective management interface for Artemis, Infinispan, rsyslog, PostgreSQL and other managed external services.

**OD-11 — Security model.** Mutual authentication and Themis enforcement for all management entry points and internal automated operations.

**OD-12 — Deployment/Release implications.** Reconcile R1.x/R2.x assumptions against this technology-independent VM/container Control Plane, without silently adopting or excluding Kubernetes as a possible deployment substrate.

## 12. Explicit exclusions

This DRP does **not**:

- select Kubernetes, Juju or Brooklyn as the Harmonia application Control Plane;
- mandate that Harmonia deploy onto Kubernetes, nor prohibit Kubernetes as a deployment platform;
- require all runtime components to be Java-only;
- replace Artemis, Kleio, rsyslog, Infinispan, Themis, Mneme or Mnemosyne;
- prescribe source classes, interfaces, message schemas, SQL DDL, cluster configuration or framework-specific boot scripts;
- require a particular active/active or active/passive CentralEngine implementation before its safety model is defined; or
- authorise code generation, repository commits, architecture incorporation or a change to accepted release baselines.

## 13. Review disposition sought

**Review the reference architecture as a record of the Solution Architect's selected Kybernetes direction**, checking that the selected technology/deployment elements and authority boundaries are represented faithfully. Treat the items in §11 as bounded open design questions rather than presumed answers.

If accepted for this iteration, subsequent work may refine the state machine, CentralEngine HA and persistence guarantees, cross-language interoperation, and the SubscriptionMap/OAM registration interface under established Harmonia governance.

## 14. Related design sources

- `DRP-Kleio-Audit-Agent-and-Satellite.Draft.000.001.md` — common audit capture responsibilities, transport candidate and authority boundaries.
- `DRP-Mneme-Audit.Draft.000.003.md` — Mneme audit contribution responsibilities.
- `DRP-Interaction-Petasos-to-Kleio-Audit-Capture.draft.000.002.md` — Petasos audit capture integration and transaction questions.
- `DRP-Harmonia-Logging-Middleware-Strategy-rsyslog.md` — Log-Satellite/Log-Server strategy.
- `DRP-Mneme-Cache-Architecture.md` and related 1.1.24 consolidated review documents — selected distributed/embedded Infinispan cache models.
- Harmonia Architecture Continuum baseline 1.1.26 — remains authoritative pending governed reconciliation.
