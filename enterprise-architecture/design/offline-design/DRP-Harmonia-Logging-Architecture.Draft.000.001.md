<!-- Copyright (c) 2026 Mark Hunter. SPDX-License-Identifier: GPL-3.0-or-later -->

# Harmonia Logging Architecture — Draft 000.001

| Review field | Value |
| --- | --- |
| Revision | Draft.000.001 |
| Target | Harmonia R0.5.0 — Full-Function Operational Alpha |
| Architecture baseline | 1.1.26 |
| Standing | Offline design consolidation for Solution Architect review |
| Prepared by | Codex |
| Solution Architect | Mark Hunter |
| Predecessor | [Harmonia Logging Middleware Strategy, 2026-11-03, unnumbered][predecessor] |

## 1. Purpose and decision lineage

This DRP defines the operational Logging service for R0.5.0 using the
Solution Architect's selected components. It carries forward the predecessor's
in-JVM satellite, parallel console path, bounded buffering and receipt
acknowledgement, together with common, independent Log-Persistence.
Log-Central realises the reception and forwarding responsibility called
**Log-Server** in the predecessor and in the Continuum's operational logging
Features. This correspondence is at the responsibility level. Draft 000.001
is the first numbered revision in this document lineage. [Predecessor §§2 and 12][predecessor] ·
[Operational Log Satellite & Receipt][satellite] · [Log Server & Persistence Independence][independence]

For R0.5.0 the clustered JGroups Log-Central supersedes the rsyslog
foundation recorded in **DRP-LOG-STRATEGY-01**. This retires RELP as a
transport question and the proposed rsyslog inputs, outputs, plug-in or
bridge, including the rsyslog-specific path into PostgreSQL. JGroups provides
distributed communication, PostgreSQL provides Log-Persistence, and Grafana
provides authorised viewing and analysis. The predecessor retains the original
survey and decision history. The selected stack preserves the separation of
capture, distribution and storage, and uses FOSS middleware for the underlying
communication, persistence and visualisation capabilities. [Historical decision][old-decision] ·
[FOSSDeploymentConformant][foss]

## 2. Components and responsibilities

```text
Application JVM
  Log4j 2 or Logback
    ├─ Local-Logger ──► console
    └─ Log-Satellite ── JGroups ──► clustered Log-Central ──► Log-Persistence (PostgreSQL)

Receipt ACK: Log-Central ── JGroups ──► Log-Satellite.
Authorised viewing and analysis: Grafana reads from Log-Persistence.
```

| Component | Responsibility |
| --- | --- |
| Application-local logging framework | Log4j 2 or Logback captures application logging. The choice between the two remains open. Local-Logger writes to the console in parallel with the satellite path. |
| Log-Satellite | Runs in the application JVM. `InJVM-Log-Event-Receiver` receives local events, `InJVM-Log-Event-Buffer` provides bounded memory buffering and `InJVM-Log-Event-Forwarder` sends events to Log-Central and handles their receipt acknowledgements. |
| JGroups | Provides the membership, discovery and messaging used by satellites and the Log-Central cluster. Its observations support routing, affinity, availability assessment and failover. |
| Log-Central | Clustered JGroups participants receive LogEvents, coordinate reception and forwarding, and forward events to the same logical Log-Persistence service. |
| Log-Persistence | The common PostgreSQL-backed store for operational LogEvents. Logging, Kybernetes operational persistence and Mnemosyne retain separate logical ownership and access boundaries. A common logical store can span more than one physical instance or failure domain. |
| Grafana | Provides log viewing, exploration and analysis through governed read access. The essential delivery, acknowledgement and Harmonia processing paths operate independently of it. |

## 3. Delivery and recovery semantics

- The satellite buffers in bounded JVM memory. Exhaustion propagates
  backpressure to the producer without intentional LogEvent shedding. The
  satellite requires neither a durable local journal nor a dedicated persistent
  volume. A JVM crash can lose buffered and in-flight events.
- The satellite owns each event until it receives the agreed Log-Central
  receipt acknowledgement. At that boundary Log-Central takes responsibility
  for forwarding the event to Log-Persistence. JGroups membership and
  transport delivery alone cannot establish application receipt. Receipt
  acknowledges acceptance at Log-Central. PostgreSQL commit is a distinct
  outcome and is unnecessary for that acknowledgement.
- A missing acknowledgement leaves receipt unconfirmed. The satellite may
  retransmit, including after failover. Delivery permits duplicate LogEvents
  without a deduplication requirement. A confirmed receipt can precede a
  Log-Central failure that loses an unpersisted event. Recovery and
  completeness claims must reflect these limitations.
- The Local-Logger console route remains parallel to the satellite. Validate
  caller behaviour under backpressure because both routes may share the
  application logging call path.

[ServerReceiptAccurate][receipt] · [LogServerAckDistinct][ack] ·
[BackpressureHandled][backpressure] · [SatelliteFailureQualification][memory] ·
[LogRecoveryQualified][recovery]

## 4. Essential services and operational supervision

Logging and Kybernetes are essential logical Harmonia services. For each
service the following terms describe logical service availability.

| Availability | Meaning |
| --- | --- |
| **OPERATIONAL** | The logical service is available and functioning normally. |
| **DEGRADED** | The logical service remains available through remaining HA capacity despite one or more component failures. |
| **DOWN** | The logical service as a whole is unavailable. |

Harmonia is DOWN when either essential service is DOWN. Losing one
Log-Central member may leave Logging DEGRADED if the remaining members
can provide it. Membership, connectivity and failure-detection observations
are inputs to availability assessment. A single participant's loss of
connectivity can require local fail-safe behaviour while global service
availability remains undetermined. Kybernetes owns authoritative operational
supervision, solution state and permission to process. The Logging integration
supplies evidence about the essential service, including the effect of
Log-Persistence impairment. Prometheus and Grafana observe and present
operational information. Grafana failure alone does not prevent otherwise
valid business processing. [Kybernetes Reference Architecture, Draft 000.003][kybernetes] ·
[Service Dependency Awareness][dependency] ·
[Degradation State Recognition][degradation] · [NoFalseHealthyOnIsolation][isolation]

## 5. Security, privacy and information integrity

**Logging and Audit are strictly separate.** Operational `LogEvent` records
support diagnostics and analysis. Kleio retains mandatory authoritative audit
capture and the associated `AuditEvent` evidence contract. Ordinary logging
acknowledgements, buffering, persistence and access confer no audit authority.
[AX-07 and Kleio capture authority][security] · [Audit Event Completeness][audit]

Security is holistic and pervasive. Privacy and information integrity are
mandatory from production to retrieval, including during startup, failure and
recovery. All governed operations remain subject to Themis policy evaluation
within an established trusted security context. This applies to runtime and
operator access across console configuration, cluster interfaces, persistence,
Grafana and any governed export. Direct database access and locally configured
viewer privileges cannot bypass the applicable policy. Keep PHI out of
non-clinical operational logs, including console output, exception diagnostics,
buffers, persisted data and associated views. Use governed sanitisation,
identity and access controls, and protect log content and source metadata
against unauthorised access and alteration. JGroups membership establishes
connectivity context. Themis retains authorisation authority.
[Zero-PHI Diagnostic Logging][zero-phi] · [LoggingPrivacyConformance][privacy] ·
[Evidence Integrity Check][integrity] · [Evidence Access Control][access]

## 6. Retrieval and progressive verification

R0.5.0 Grafana viewing must support retrieval by originating node and by
temporal range, including their combined use. The event contract must preserve
the origin and temporal information needed for those queries. Severity and
component filters, correlation identifiers, text search, dashboards and
historical analysis are desirable where the selected tools support them
economically. Advanced analytics are optional. Retention, indexing and
governed time-bounded bulk export remain matters for implementation definition.
Export operates on the authorised log representation without dereferencing
managed information or exporting audit data through the log path.
[Time-Bounded Evidence Selection][retrieval] · [Log Retention Visibility][retention] ·
[LogStoreIndependent][storage]

Future verification should establish the following through progressive
integration of the selected stack.

1. Exercise JVM reception, both output paths, queue saturation, in-flight
   responsibility, shutdown and restart using the selected application-local
   framework.
2. Exercise JGroups discovery, membership, affinity, routing and failover
   across Linux/Ubuntu and container deployments. Inject lost ACKs, node
   failures and outages. Establish actual receipt, replay, duplication and
   loss behaviour.
3. Exercise concurrent writes to common PostgreSQL Log-Persistence,
   interruption, recovery, retention and node/time retrieval through Grafana.
   Verify database and Grafana access isolation and the effect of each
   failure on delivery and essential-service availability.
4. Verify deployment footprint, realistic latency, throughput and resource
   use, including buffer saturation. Verify sanitisation, integrity, identity
   and Themis enforcement during normal and adverse operation, and check
   the licences, dependencies and notices of the actual FOSS distribution.

## 7. Risk and issue register

| ID | Standing | Issue or verification |
| --- | --- | --- |
| LS-R01 | Accepted limitation | Failure after Log-Central ACK and before commit may lose an event. Verify failure exposure and recovery outcomes. |
| LS-R02 | Resolved decision | Missing ACK or failover permits retransmission. Duplicates are acceptable. Verify lost-ACK handling and accurate duplicate reporting. |
| LS-R03 | Implementation verification | Saturate the satellite buffer and verify backpressure without shedding, deadlock or unintended framework fallback. |
| LS-R04 | Implementation verification | Establish console behaviour when a shared caller encounters central-path backpressure. |
| LS-R05 | Superseded | The rsyslog/RELP ACK question is closed. The JGroups-era receipt boundary is tracked in §9. |
| LS-R06 | Resolved decision | JGroups provides the messaging fabric. Verify the selected deployment's discovery, membership and transport behaviour. |
| LS-R07 | Implementation verification | Establish affinity, preferred-member routing, handover, failover and retry behaviour. |
| LS-R08 | Implementation verification | Verify trusted identity, Themis enforcement, secure transport, privacy, integrity and isolation across the delivery and viewing paths. |
| LS-R09 | Open boundary | Define Log-Central acceptance, capacity, flow control, recovery and the effect of a blocked downstream persistence path. See §9. |
| LS-R10 | Implementation verification | PostgreSQL is selected. Establish deployment failure domains, replication and backup as applicable, recovery, and service behaviour when writes are unavailable. |
| LS-R11 | Implementation definition and verification | Establish retention and authorised time-bounded retrieval and export. Verify indexing and export without dereferencing. |
| LS-R12 | Implementation definition and verification | Establish source identity, time semantics, identifiers and permitted correlation metadata for receipt and retrieval. Verify their preservation end to end. |
| LS-R13 | Superseded | Retire the rsyslog plug-in, bridge and native integration questions. |
| LS-R14 | Implementation verification | Check licence compatibility, actual modules, dependencies and distribution notices. |
| LS-R15 | Implementation verification | Validate resource use, health reporting, shutdown and recovery across intended Linux and container deployments, including OpenShift where applicable. |
| LS-R16 | Implementation verification | Measure realistic latency, throughput and resource use during normal operations and failure recovery. |

## 8. Outstanding viability issues

- **Receipt and congestion.** The exact Log-Central acceptance point and
  response to unavailable persistence must preserve the agreed responsibility
  transfer and bounded upstream backpressure. Issuing ACKs without acceptance
  would release the satellite's copy prematurely.
- **Service availability through startup, impairment and recovery.** The
  Logging signals used by Kybernetes must distinguish a failed member, a
  local loss of visibility, and loss of the essential logical service.
  Detection and recovery must work without circular dependency on the
  failed Logging or Kybernetes path.
- **Governed access.** Establish how service identities and operator access
  remain subject to Themis across cluster traffic, persistence and viewing.
  These paths must preserve privacy and information integrity during failures
  as well as during normal operations.

## 9. Boundary Points for Subsequent Definition

| Boundary | Outstanding definition |
| --- | --- |
| Application framework ↔ Log-Satellite / Local-Logger | Framework handoff and the effect of shared caller backpressure on parallel console emission. |
| Log-Satellite ↔ Log-Central ↔ Log-Persistence | Precise receipt point among Log-Central reception, buffering and onward persistence, including flow control during impairment. |
| Logging ↔ Kybernetes | Availability observations, their qualification and how Kybernetes consumes them during startup, failure and recovery. |
| Grafana ↔ Log-Persistence | Governed access and query boundary for node/time retrieval and optional analysis. |

## 10. Architecture correspondence and review standing

The design applies AX-04 and AX-18 by keeping acknowledgement, policy and
operational authority in Harmonia while reusing selected infrastructure.
AX-05 and AX-06 preserve the separate responsibilities of transient buffers,
Log-Persistence, Kybernetes operational persistence and Mnemosyne. AX-07
governs all operations. AX-10 applies to clustered deployment and capacity
loss. AX-14 and AX-15 distinguish receipt, commit, observation and
established service state. AX-17 keeps unresolved allocations visible for
review. The Continuum Features cited here retain their own architectural
identity and standing. The selected R0.5.0 design and its verification
expectations are recorded at draft standing. Continuum incorporation and
implementation evidence are outside this consolidation. [Architectural Axioms][axioms]

[predecessor]: DRP-Harmonia-Logging-Middleware-Strategy-rsyslog.md
[old-decision]: DRP-Harmonia-Logging-Middleware-Strategy-rsyslog.md#drp-log-strategy-01--rsyslog-based-log-server-strategy
[kybernetes]: DRP-Kybernetes-Reference-Architecture.Draft.000.003.md#5-essential-service-supervision
[axioms]: ../../governance/architectural-axioms.md
[security]: ../../governance/architectural-axioms.md#kleio-mandatory-capture-authority
[zero-phi]: ../../../AGENTS.md#invariant-7-zero-phi-diagnostic-logging
[satellite]: ../../continuum/strategy/capability/659d34c0e1194cdeaf5c555b58f48100.md
[independence]: ../../continuum/strategy/capability/ef724d5bd6514f2694c8303370f108cb.md
[foss]: ../../continuum/strategy/capability/feature/dc501fe013ef4fd39e6df0e92e5e1d87.md
[receipt]: ../../continuum/strategy/capability/feature/2c0ab4695b74432db374a53ba467ebe9.md
[ack]: ../../continuum/strategy/capability/feature/de02ea131665454f9bad1775e4911864.md
[backpressure]: ../../continuum/strategy/capability/feature/c344747794f946aea0a7411e0b93623f.md
[memory]: ../../continuum/strategy/capability/feature/3029e82e7f974441b767bbad4ecc32c6.md
[recovery]: ../../continuum/strategy/capability/feature/5186955c069e43f08df37f35bdcf2069.md
[dependency]: ../../continuum/strategy/capability/feature/5201fc52992d4eaba0cd2e8efbc2c3f2.md
[degradation]: ../../continuum/strategy/capability/feature/1713a61f19764fc685931e34da0ec979.md
[isolation]: ../../continuum/strategy/capability/feature/e5b17acd736342ca8208fe11a13321db.md
[audit]: ../../continuum/strategy/capability/feature/2db99f3968f44c2da668052eacdd4152.md
[privacy]: ../../continuum/strategy/capability/feature/59773e0223744e3e8f90facd34b30d26.md
[integrity]: ../../continuum/strategy/capability/feature/f20a16d633764c77a4252b44e7f6ac1e.md
[access]: ../../continuum/strategy/capability/feature/8c2f160998c240c9871d7514f4afd7c0.md
[retrieval]: ../../continuum/strategy/capability/feature/f639788998f74d368d3031030b133b30.md
[retention]: ../../continuum/strategy/capability/feature/fc5047d9f29444c0b26ae5f48b2e3c68.md
[storage]: ../../continuum/strategy/capability/feature/dc834220d641479583cddcba215507df.md
