<!-- Copyright (c) 2026 Mark Hunter. SPDX-License-Identifier: GPL-3.0-or-later -->

# Harmonia Logging Architecture — Draft 000.005

| Review field | Value |
| --- | --- |
| Revision | Draft.000.005 |
| Target | Harmonia R0.5.0 — Full-Function Operational Alpha |
| Architecture baseline | 1.1.26 |
| Standing | Offline design refinement for Solution Architect review |
| Prepared by | Codex |
| Solution Architect | Mark Hunter |
| Predecessor | [Harmonia Logging Architecture, Draft 000.004][predecessor] |

## 1. Purpose and decision lineage

This DRP defines the operational Logging service for R0.5.0 using the
Solution Architect's selected components. It carries forward the predecessor's
in-JVM satellite, parallel console path, bounded buffering and receipt
acknowledgement, together with common, independent Log-Persistence.
Log-Central realises the reception and forwarding responsibility called
**Log-Server** in the historical Logging Middleware Strategy and in the
Continuum's operational logging Features. Draft 000.002 refined the delivery
contract by severity and selected JDBC batching for Log-Central writes.
Draft 000.003 records the independent Local-Logger console path for essential
infrastructure diagnostics. Draft 000.004 specifies the shared
Harmonia-core PostgreSQL HA pair and native JGroups channel security. The
existing roadmap places Logging in `software-0.0.1`. BL-0012 covers the initial
delivery and diagnostics scope. Full PostgreSQL persistence with JDBC
batching and Grafana retrieval retain their existing deferral from that
bounded backlog item. [Logging Draft 000.004][predecessor] ·
[Delivery roadmap](../../../docs/implementation/harmonia-software-delivery-roadmap.md#roadmap) · [BL-0012][bl0012] ·
[Operational Log Satellite & Receipt][satellite] · [Log Server & Persistence Independence][independence]

For R0.5.0 the clustered JGroups Log-Central supersedes the rsyslog
foundation recorded in **DRP-LOG-STRATEGY-01**. This retires RELP as a
transport question and the proposed rsyslog inputs, outputs, plug-in or
bridge, including the rsyslog-specific path into PostgreSQL. JGroups provides
distributed communication, PostgreSQL provides Log-Persistence, and Grafana
provides authorised viewing and analysis. The historical Logging Middleware
Strategy retains the original decision history. The selected stack preserves
the separation of capture, distribution and storage. It uses FOSS middleware
for communication, persistence and visualisation. [Historical decision][old-decision] ·
[FOSSDeploymentConformant][foss]

## 2. Components and responsibilities

```text
Application JVM
  Log4j 2 or Logback
    ├─ Local-Logger ──► console
    └─ Log-Satellite
        ├─ Log-Event-Synchronous  ──► clustered Log-Central
        └─ Log-Event-Asynchronous ──► clustered Log-Central

Receipt ACKs return over the corresponding JGroups communication domain.
Both Log-Central paths write to Log-Persistence on the Harmonia-core PostgreSQL HA pair.
Authorised viewing and analysis: Grafana reads from Log-Persistence.

Essential Logging and Kybernetes infrastructure diagnostics
    └─ Local-Logger ──► console
```

| Component | Responsibility |
| --- | --- |
| Application-local logging framework | Log4j 2 or Logback captures application logging. The choice between the two remains open. Local-Logger writes to the console in parallel with the satellite path. |
| Local-Logger | Provides parallel console output for ordinary application logging and the independent console path for essential infrastructure diagnostics defined in §3.2. |
| Log-Satellite | Runs in the application JVM. `InJVM-Log-Event-Receiver` receives local events, `InJVM-Log-Event-Buffer` provides bounded memory buffering and `InJVM-Log-Event-Forwarder` sends events to Log-Central and handles their receipt acknowledgements. |
| JGroups | Provides membership, discovery and messaging in two separate communication domains. Native JGroups authentication and encryption protect both domains. Observations support routing, affinity, availability assessment and failover. |
| Log-Central | Clustered JGroups participants receive events over the two domains, accept responsibility and acknowledge receipt, then write accepted events to the same logical Log-Persistence service. |
| Log-Persistence | Log-Central accesses Logging's authoritative store directly on the Harmonia-core PostgreSQL HA pair. Logging, Kybernetes, Themis, Kleio and managed-information persistence retain separate ownership and access boundaries. Log-Persistence and Logging's essential paths have no Mneme/Mnemosyne dependency. |
| Grafana | Provides log viewing, exploration and analysis through governed read access. The essential delivery, acknowledgement and Harmonia processing paths operate independently of it. |

## 3. Delivery and recovery semantics

Use two separate JGroups clusters. The level of an emitted event determines
the delivery contract.

| JGroups cluster configuration | Levels | Application call completion |
| --- | --- | --- |
| `JGroups.ClusterName=Log-Event-Synchronous` | `WARN`, `ERROR` | The caller blocks until Log-Satellite receives Log-Central's application-level acknowledgement of receipt and acceptance for the event. |
| `JGroups.ClusterName=Log-Event-Asynchronous` | `TRACE`, `DEBUG`, `INFO` | The caller may return after Log-Satellite accepts the event into its bounded in-JVM buffer. Forwarding and receipt acknowledgement proceed asynchronously. |

If no Log-Central instance can acknowledge synchronous acceptance, the caller
remains blocked. The synchronous path permits no silent timeout failure,
intentional shedding, automatic conversion to asynchronous delivery or implicit
fallback, including success based on console output. A transport timeout may
inform recovery and retransmission while the receipt remains unconfirmed.
Asynchronous buffer exhaustion backpressures the producer. Both paths prohibit
intentional LogEvent shedding. The satellite uses bounded JVM memory and
requires no durable local journal or dedicated persistent volume.

**Receipt and responsibility.** ACK means Log-Central has accepted the event
into a processing path it owns and can account for, with capacity to assume
responsibility for onward persistence. Log-Central assumes that responsibility
before issuing the ACK. The satellite retains responsibility for its copy
until it receives the corresponding ACK. JGroups membership, transport delivery
and enqueueing into a transport queue provide no application receipt.
Log-Central can issue the receipt ACK before starting or committing the
PostgreSQL transaction.
Synchronous delivery therefore establishes stronger receipt confirmation at
the caller and carries the same persistence durability as asynchronous delivery.

A lost ACK leaves receipt unconfirmed to the satellite. It may retransmit,
including after failover, and Log-Central tolerates duplicate LogEvents.
Deduplication is unnecessary. A JVM or Log-Central failure can lose an
unpersisted event. Keep the difference between possible loss, confirmed
receipt and confirmed persistence visible during diagnosis and recovery.
The Local-Logger remains a parallel console path. A shared call path needs
verification under blocking and backpressure.

[ServerReceiptAccurate][receipt] · [LogServerAckDistinct][ack] ·
[BackpressureHandled][backpressure] · [SatelliteFailureQualification][memory] ·
[LogRecoveryQualified][recovery]

### 3.1 PostgreSQL write contract

Log-Central uses JDBC prepared statements, batched inserts and explicit
transaction boundaries for R0.5.0. Batch size, flush interval, write
concurrency and related tuning are implementation parameters. JDBC batching
fulfils the initial persistence requirement. PostgreSQL `COPY` is outside
the R0.5.0 write contract.

Log-Central accounts for each admitted event through the write outcome.
Statement execution, including individual batch update counts, shows
progress inside a transaction. Confirmed commit establishes persistence.
On a batch error, use the actual transaction outcome, including confirmed
rollback, to determine which events still require processing. A disconnect
during commit can leave the result indeterminate. Preserve that uncertainty
and retry only when the event contract makes replay safe. Duplicate tolerance
permits replay of the same LogEvent where integrity is preserved. The
original attempt remains indeterminate until its outcome is established.
Accepted events remain Log-Central's responsibility during recoverable
write failures. Continuing write impairment must propagate backpressure as
capacity is exhausted. [AX-14 and AX-15][axioms]

### 3.2 Essential infrastructure diagnostics

Foundational infrastructure uses the Local-Logger console path for essential
operational diagnostics during bootstrap, failure handling, shutdown and
recovery. This includes Logging and essential Kybernetes supervision, and
allows Themis bootstrap and recovery to operate independently of Logging. This path must remain usable while either
essential logical service is DOWN. It operates independently of JGroups
Log-Central acknowledgement, PostgreSQL Log-Persistence availability and
Kybernetes processing permission.

Select this route at the source of the infrastructure diagnostic and keep it
outside Log-Satellite so it cannot synchronously re-enter the unavailable
Logging service. Ordinary application LogEvents retain the §3 delivery
contracts, including blocking for `WARN` and `ERROR` until Log-Central
acceptance is acknowledged. Parallel console emission for an ordinary
LogEvent cannot complete that wait or act as a fallback.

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
supplies evidence about both delivery contracts and their shared
Log-Persistence, including sustained impairment. Establish functional
acceptance and forwarding capacity. A surviving channel or a live JGroups
member alone is insufficient evidence for the whole service. During
bootstrap and recovery, both essential services need a way to establish
their capabilities while normal processing is held. Their recovery paths
must be able to make progress without waiting on the failed capability they
restore. Prometheus and Grafana observe and present operational information.
Grafana failure alone does not prevent otherwise
valid business processing. The shared database pair loss, JGroups halt
distribution and automatic clearance follow the [Kybernetes halt contract](DRP-Kybernetes-Reference-Architecture.Draft.000.007.md#31-foundational-integrity-failure-and-system-halt).
Logging provides its own availability evidence.
[Kybernetes Reference Architecture, Draft 000.007][kybernetes] ·
[Service Dependency Awareness][dependency] ·
[Degradation State Recognition][degradation] · [NoFalseHealthyOnIsolation][isolation]

## 5. Security, privacy and information integrity

LogEvents and AuditEvents are historical evidence. Governed retrospective
correlation may reconstruct processing, investigate failures and help
determine historical success, failure or assurance outcomes. Operational
decisions and authoritative transaction state remain with their owning
subsystems. Log-Persistence is authoritative for persisted LogEvents and
Kleio is authoritative for captured AuditEvents. Neither is an authoritative
operational transaction store, and neither provides a runtime recovery
decision for Pragmatosis or Petasos queue state. Logging receipt and commit
retain their existing delivery meanings. Kleio retains mandatory authoritative
audit capture. Themis's essential bootstrap/recovery journal and subsequent
Kleio import use the [Kleio evidence contract](DRP-Kleio-Audit-Agent-and-Satellite.Draft.000.003.md#51-themis-bootstrap-and-recovery-occurrences).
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
against unauthorised access and alteration. Native JGroups authentication
and encryption protect both transport domains and their replies. Validate
application identities, operation scope and application-level acknowledgements
under Themis. Membership and transport delivery confer neither authorisation
nor application receipt.
[Zero-PHI Diagnostic Logging][zero-phi] · [LoggingPrivacyConformance][privacy] ·
[Evidence Integrity Check][integrity] · [Evidence Access Control][access]

Essential infrastructure console emission uses an appropriate established
security context under Themis-governed policy. It can proceed independently
of Kybernetes processing permission. Apply the same privacy and
information-integrity requirements to the diagnostic content and console
access. Kleio retains responsibility for governed Audit.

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
integration of the selected stack. Use realistic failure and recovery
scenarios under Harmonia's 95/5 philosophy. Document class and operation
responsibilities, concurrency assumptions and failure behaviour for
newcomers. Apply the same contract clarity at Java/Jakarta EE,
Vue/TypeScript and Python integration points where applicable.
[Harmonia Implementation Guide][implementation-guide]

1. Exercise both severity mappings, console emission and the exact return
   boundary for each call. Hold back Log-Central ACKs, exhaust the asynchronous
   buffer and exercise interruption, re-entry, shutdown and restart. Verify
   that transport ACK or console emission cannot complete a synchronous call.
2. Exercise both JGroups domains across Linux/Ubuntu and container
   deployments. Inject lost ACKs, member outages and sustained asynchronous
   load. Verify failover, replay, duplicates and documented loss exposure.
   Show that acknowledgement and recovery can progress under contention
   when their required dependencies remain functional.
3. Exercise the assigned persistence scope on the Harmonia-core PostgreSQL
   HA pair, including failover, loss of both database instances and recovery
   with Mneme/Mnemosyne unavailable. Exercise concurrent JDBC batches,
   partial batch execution, rollback,
   a lost commit response and persistence recovery. Verify truthful outcomes,
   bounded pressure propagation, retention and node/time retrieval through
   Grafana. Exercise bootstrap and recovery with one essential path impaired.
4. Verify deployment footprint, realistic latency, throughput and resource
   use. Exercise sanitisation, integrity, identity, database and Grafana
   access isolation, and Themis enforcement during adverse operation.
   Check licences, dependencies and notices of the actual FOSS distribution.
5. Verify essential console diagnostics during bootstrap, failure handling,
   shutdown and recovery with each essential service DOWN. Exercise lost
   Log-Central acknowledgement, unavailable Log-Persistence and absent
   Kybernetes processing permission. Verify governed console emission and
   restoration progress while ordinary synchronous calls remain blocked
   pending acceptance.

## 7. Risk and issue register

| ID | Standing | Issue or verification |
| --- | --- | --- |
| LS-R01 | Accepted limitation | Failure after Log-Central ACK and before commit may lose an event. Verify failure exposure and recovery outcomes. |
| LS-R02 | Resolved decision | Missing ACK or failover permits retransmission. Duplicates are acceptable. Verify lost-ACK handling and accurate duplicate reporting. |
| LS-R03 | Implementation verification | Sustain asynchronous saturation and synchronous unavailability. Verify bounded resource use, backpressure and faithful call completion without shedding or framework fallback. |
| LS-R04 | Implementation verification | Establish console behaviour when a shared caller encounters central-path backpressure. |
| LS-R05 | Superseded | The rsyslog/RELP ACK question is closed. §3 establishes the Log-Central acceptance commitment. |
| LS-R06 | Resolved decision | JGroups provides the two severity-specific communication domains. Verify independent discovery, membership and transport behaviour in the selected deployment. |
| LS-R07 | Implementation verification | Establish affinity, preferred-member routing, handover, failover and retry behaviour. |
| LS-R08 | Implementation verification | Verify trusted identity, Themis enforcement, secure transport, privacy, integrity and isolation across the delivery and viewing paths. |
| LS-R09 | Open boundary | Define disposition and recovery when an accepted event cannot be persisted. Verify capacity, backpressure and acceptance behaviour in §3 and §8. |
| LS-R10 | Implementation verification | Verify JDBC batch outcomes, write impairment and recovery, deployment failure domains, and replication and backup as applicable. |
| LS-R11 | Implementation definition and verification | Establish retention and authorised time-bounded retrieval and export. Verify indexing and export without dereferencing. |
| LS-R12 | Implementation definition and verification | Establish source identity, time semantics, identifiers and permitted correlation metadata for receipt and retrieval. Verify their preservation end to end. |
| LS-R13 | Superseded | Retire the rsyslog plug-in, bridge and native integration questions. |
| LS-R14 | Implementation verification | Check licence compatibility, actual modules, dependencies and distribution notices. |
| LS-R15 | Implementation verification | Validate resource use, health reporting, shutdown and recovery across intended Linux and container deployments, including OpenShift where applicable. |
| LS-R16 | Implementation verification | Measure realistic latency, throughput and resource use during normal operations and failure recovery. |

## 8. Implementation guardrails

### 8.1 Mandatory architectural guardrails

| Guardrail | Required behaviour |
| --- | --- |
| Correlated acceptance and bounded admission | Complete each receipt wait with a valid ACK for that event on its delivery path. Check event admissibility and capacity before Log-Central acknowledges. Bound retained events and in-flight state at the satellite and Log-Central. Forwarding retries and membership changes preserve the delivery contract and cannot complete an unrelated wait. |
| Resource isolation and backpressure | Keep asynchronous load from starving synchronous admission, acknowledgement and progress while dependencies remain usable. Account for shared Log-Central processing and JDBC capacity as well as separate JGroups clusters. When writes cannot keep up, propagate bounded backpressure to the corresponding callers. |
| Progress under blocking | Keep receipt, resource release, membership and recovery work runnable when callers are blocked. Avoid waiting for an ACK while holding locks or scarce resources that the accepting or recovering path needs. Send essential infrastructure diagnostics through the independent console path in §3.2 to prevent synchronous re-entry. |
| Lifecycle and critical dependencies | Keep the independent console path usable during bootstrap, failure handling, shutdown and recovery. Logging, Kybernetes and their dependencies must be able to restore essential capabilities while normal processing is held. A blocked ordinary application caller must not prevent the work needed to acknowledge it or restore service. The blocking contract applies whenever a synchronous application LogEvent is emitted. |
| Accurate persistence outcomes | Use the transaction boundary in §3.1 for batching, verification and recovery. Account for admitted events under concurrent writes and failures. Report transaction uncertainty, pending work and saturation truthfully through governed diagnostics. |
| Integrity and governed access | Apply the §5 controls at each admission and disclosure boundary, including ACK provenance and correlation, protected batch failure diagnostics, and Grafana queries. Preserving progress never authorises a policy bypass. |

### 8.2 Recommended implementation practices

- Review logging call sites in Java/Jakarta EE callbacks, framework
  appenders, startup and shutdown hooks, and infrastructure handlers for
  blocking and re-entry. Where the call-site contract permits, place
  synchronous application logging outside critical sections and work needed
  to release resources.
- Measure per-channel queue pressure, ACK latency and JDBC contention
  during sustained load. Consider dedicated worker or queue capacity, or
  explicit headroom at shared resources where measurements justify it.
- Use safe counters for queue pressure, receipt, transaction outcomes and
  replay. Prefer fault scenarios with bounded test observers to prove that
  a call stays blocked and resumes after acceptance. The test observation
  limit applies only to the observer.

## 9. Boundary Points for Subsequent Definition

| Boundary | Outstanding definition |
| --- | --- |
| Framework and container lifecycle ↔ Log-Satellite and Logging recovery | Define interruption and shutdown disposition for already-blocked ordinary application calls while preserving the application-level ACK contract. Essential infrastructure diagnostic routing is established in §3.2. |
| Log-Central ↔ Log-Persistence | Define the disposition of responsibility when an admitted event cannot be persisted after recoverable cases are exhausted. Indefinite reprocessing can stall a batch or exhaust admission capacity. Admission mechanics and tuning remain implementation choices under §3. |
| Logging ↔ Kybernetes | Define the Logging health evidence for either delivery path or storage under sustained impairment. Kybernetes validates essential-service recovery and automatically clears halt under its own contract. |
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
expectations are recorded at offline draft standing. [Architectural Axioms][axioms]

[predecessor]: DRP-Harmonia-Logging-Architecture.Draft.000.004.md
[bl0012]: ../../../docs/backlog/BacklogItem-0012-Harmonia-Logging-Initial-Implementation.v000.001.md
[old-decision]: DRP-Harmonia-Logging-Middleware-Strategy-rsyslog.md#drp-log-strategy-01--rsyslog-based-log-server-strategy
[kybernetes]: DRP-Kybernetes-Reference-Architecture.Draft.000.007.md#5-essential-service-supervision
[implementation-guide]: ../../../docs/implementation/Harmonia-Implementation-Guide-Philosophy.md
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
