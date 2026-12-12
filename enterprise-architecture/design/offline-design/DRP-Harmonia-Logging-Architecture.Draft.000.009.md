<!-- Copyright (c) 2026 Mark Hunter. SPDX-License-Identifier: GPL-3.0-or-later -->

# Harmonia Logging Architecture — Draft 000.009

| Review field | Value |
| --- | --- |
| Revision | Draft.000.009 |
| Target | `software-0.0.1` — End-to-end Logging for Harmonia R0.5.0 |
| Architecture baseline | [RAD 1.1.40][architecture], including the Logging dispositions in [RAD 1.1.29][logging-decision] |
| Standing | Offline design refinement for Solution Architect review |
| Prepared by | Codex |
| Solution Architect | Mark Hunter |
| Predecessor | [Harmonia Logging Architecture, Draft 000.008][predecessor] |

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
Solution Architect has directed that `software-0.0.1` deliver a runnable
end-to-end path from application emission to clustered acceptance, durable
PostgreSQL Log-Persistence and basic authorised Grafana retrieval and viewing.
This brings the established JDBC batching and Grafana realisations into
[BL-0012 revision 000.006][bl0012]. Full Kybernetes operational-control
integration remains in `software-0.0.2`. Logging must expose the evidence
that integration needs.

The [accepted Foundational Logging design][independence], [RAD 1.1.29
disposition][logging-decision] and [delivery roadmap][roadmap] retain the
earlier BL-0012 scope. The new allocation is recorded as Solution Architect
direction for this successor and the backlog revision. Disposition of the
differing baseline scope wording is tracked in the [pending review][review].
This successor records the Solution Architect’s DR-3 decisions on
bounded orderly shutdown and explicitly reported permanent loss following
unrecoverable failure. It carries forward structured, PHI-safe source
construction, independent ingestion and disclosure controls, and the
Logging Retrieval API as the Grafana Policy Enforcement Point (PEP). [Pending review][review]
[Draft 000.008][predecessor] · [Operational Log Satellite & Receipt][satellite]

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
Governed retrieval:
  Grafana ──► Logging Retrieval API (PEP) ──► Log-Persistence
                └─ uses Themis policy decisions and independently
                   validates PHI exclusion before release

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
| Logging Retrieval API | Owns the governed Logging query interface as PEP. Establishes trusted operator context, enforces Themis, restricts query scope and independently validates the representation for PHI exclusion before release. |
| Grafana | Provides basic viewing of LogEvents released by the Logging Retrieval API. It has no direct access to authoritative Logging tables. Essential delivery, acknowledgement, persistence and Harmonia processing operate independently of viewing. |

## 3. Delivery and recovery semantics

Use two separate JGroups clusters. The level of an emitted event determines
the delivery contract.

| JGroups cluster configuration | Levels | Application call completion |
| --- | --- | --- |
| `JGroups.ClusterName=Log-Event-Synchronous` | `WARN`, `ERROR` | During ordinary operation the caller blocks until the valid, correlated application acceptance ACK. Already-outstanding operations follow §3.3 during orderly shutdown. |
| `JGroups.ClusterName=Log-Event-Asynchronous` | `TRACE`, `DEBUG`, `INFO` | The caller may return after Log-Satellite accepts the event into its bounded in-JVM buffer. Forwarding and receipt acknowledgement proceed asynchronously. |

During ordinary operation, if no Log-Central instance can acknowledge
synchronous acceptance, the caller remains blocked. The synchronous path permits no silent timeout failure,
intentional shedding, automatic conversion to asynchronous delivery or implicit
fallback, including success based on console output. A transport timeout may
inform recovery and retransmission while the receipt remains unconfirmed.
Asynchronous buffer exhaustion backpressures the producer. Both paths prohibit
intentional LogEvent shedding. The satellite uses bounded JVM memory and
requires no durable local journal or dedicated persistent volume. These
delivery obligations apply to eligible operational LogEvents. Privacy
rejection before admission does not confer admission or application
acceptance.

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
unpersisted event. Qualify that exposure separately from confirmed loss,
application acceptance and confirmed persistence under §3.1.
The Local-Logger remains a parallel console path. A shared call path needs
verification under blocking and backpressure.

[ServerReceiptAccurate][receipt] · [LogServerAckDistinct][ack] ·
[BackpressureHandled][backpressure] · [SatelliteFailureQualification][memory] ·
[LogRecoveryQualified][recovery]

### 3.1 PostgreSQL write contract

For `software-0.0.1`, Log-Central uses JDBC prepared statements, batched
inserts and explicit transactions against the established [Harmonia-core
PostgreSQL HA pair][ha-pair]. Batch size, flush interval, write
concurrency and related tuning are implementation parameters. JDBC batching
fulfils the initial persistence requirement. PostgreSQL `COPY` is outside
the R0.5.0 write contract.

Log-Central accounts for each admitted event through the write outcome.
Separately represent the following observations, preserving the scope of
each event and transaction attempt.

| Observation | Required meaning |
| --- | --- |
| Log-Central acceptance | Log-Central has assumed responsibility and may acknowledge the event. Acceptance establishes no PostgreSQL write or commit. |
| Pending persistence | Accepted work remains to be durably established. Preserve pending work and pressure through recoverable impairment. |
| Confirmed commit | Authoritative transaction evidence establishes persistence. Statement or batch execution alone records progress. |
| Confirmed rollback | The transaction attempt did not commit. Recoverable work remains eligible for processing. |
| Indeterminate persistence outcome | A commit may or may not have occurred. Keep the original attempt indeterminate until evidence resolves it, including when a later attempt succeeds. |
| Confirmed permanent loss | Evidence establishes that the accepted event was lost and cannot be recovered following an unrecoverable infrastructure failure. |

Log-Central SHALL retain responsibility throughout recoverable persistence
failures. Recovery and applicable retransmission continue while feasible,
subject to bounded capacity and backpressure to upstream producers when
capacity is exhausted. Duplicate-tolerant replay of the same event is
permitted where the event contract preserves integrity. An unresolved
commit outcome supplies neither confirmation of commit nor confirmation
of loss.

Permanent loss of an already-acknowledged event is permissible only when
evidence establishes that the event cannot be recovered following an
unrecoverable infrastructure failure. Log-Central SHALL report confirmed
loss through available, PHI-safe diagnostic channels and expose it as
qualified operational evidence for later Kybernetes integration (§4).
Preserve available evidence about the source, scope and affected events,
and identify any uncertainty about the extent or prior commit outcome.
A retry count, outage or exhausted capacity alone gives no basis to
declare permanent loss or silently discard an event. Where observation
is incomplete, preserve uncertainty. Apply this contract within the
existing storage boundary. Mandatory durable satellite journals,
exactly-once delivery and new persistence infrastructure require
separate architectural authority. [AX-14 and AX-15][axioms]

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
contracts, including ordinary blocking for `WARN` and `ERROR` until Log-Central
acceptance is acknowledged, and the orderly shutdown treatment in §3.3.
Parallel console emission cannot confirm acceptance or act as fallback.

### 3.3 Outstanding synchronous operations during orderly shutdown

Orderly application shutdown SHALL provide a configurable, bounded grace
period for outstanding synchronous `WARN` and `ERROR` operations. During
the period they may complete successfully only upon receipt of their valid,
correlated Log-Central application acceptance ACK. Transport acknowledgement
and console output establish no successful acceptance. At expiry,
outstanding operations terminate with an explicitly **unconfirmed** outcome.
This outcome records what the caller could establish. Application
acceptance, commit or loss require their own evidence. A late ACK cannot
change the completed call outcome into a success. Log-Central continues
to own any already-accepted event after the application’s grace expires.

Interruption cannot establish acceptance or silently abandon a call
during ordinary operation. Verify interruption during orderly shutdown
against the same ACK and expiry boundaries. Forced termination provides
no guarantee of delivery or call completion. PHI-safe essential
shutdown diagnostics remain available via the independent Local-Logger
route during orderly shutdown. The grace period applies only to that
lifecycle and introduces no ordinary-operation timeout. Selection of the
internal lifecycle, cancellation and concurrency mechanisms remains an
implementation choice.

## 4. Essential services and operational supervision

Logging and Kybernetes are essential logical Harmonia services. For each
service the following terms describe logical service availability.

| Availability | Meaning |
| --- | --- |
| **OPERATIONAL** | The logical service is available and functioning normally. |
| **DEGRADED** | The logical service remains available through remaining HA capacity despite one or more component failures. |
| **DOWN** | The logical service as a whole is unavailable. |

Harmonia is DOWN when either essential service is DOWN. The separate Kleio
rule also applies when required authoritative audit capture is unavailable.
Losing one
Log-Central member may leave Logging DEGRADED if the remaining members
can provide it. Membership, connectivity and failure-detection observations
are inputs to availability assessment. A single participant's loss of
connectivity can require local fail-safe behaviour while global service
availability remains undetermined. Kybernetes owns authoritative operational
supervision, solution state and permission to process. Logging exposes
qualified evidence in `software-0.0.1` for later Kybernetes consumption:

- Functional admission, forwarding and correlated acceptance on each delivery
  domain, with receiver membership and local connectivity as separate observations.
- Usable capacity, saturation, pending work, backpressure and sustained
  impairment, including shared receiver and JDBC resources.
- Store reachability, confirmed commits and rollbacks, indeterminate outcomes,
  failover and demonstrated restoration of writes and governed retrieval.
- Confirmed permanent loss, with available supporting evidence and its
  scope and uncertainty, kept distinct from acceptance and unknown outcomes.
- Source, scope and observation time, with stale, missing or conflicting
  evidence identified. A surviving channel or live member demonstrates only
  its observed capability.

Logging owns these observations. The control-plane integration in
`software-0.0.2` owns their use in supervision, global state, halt and
clearance, and processing permission. During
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

All governed operations use trusted security contexts and applicable Themis
policy from production through retrieval. Native JGroups authentication and
encryption protect both domains and replies. Verify source and acknowledgement
provenance and preserve log integrity. Transport membership establishes
communication context. Application acceptance separately transfers responsibility
and confirmed PostgreSQL commit separately establishes persistence.
[Evidence Integrity Check][integrity] · [Evidence Access Control][access]

### 5.1 Governed Grafana retrieval

The **Logging Retrieval API** is the Logging PEP and the sole retrieval
interface through which Grafana receives operational LogEvents. Grafana
SHALL NOT query the authoritative Logging PostgreSQL tables directly. Its
configuration and effective permissions must also preclude alternate
database access paths that bypass the API. The API uses least-privilege,
read-only access to the Logging representation within its responsibility.
Its database privileges confer no access to the other foundational stores.
Database privileges, Grafana permissions and dashboard restrictions are
supplementary controls.

For each governed retrieval the API SHALL establish trusted operator
identity and applicable security context, enforce the current applicable
Themis decision using the established Foundation contracts, restrict data
to the authorised query scope, and independently verify PHI exclusion in
the representation it is about to disclose. The check applies even to
previously persisted records and permitted requests. If authority or
disclosure validation cannot be established, the API SHALL fail closed
without releasing unchecked or prohibited data. Errors, diagnostics and any
permitted cached or shared views are subject to the same constraints.
Preserve distinct outcomes for denied access, unavailable authority,
unavailable storage, failed disclosure validation and an authorised empty
result, with safe operator feedback. A commit alone establishes no right
to disclose the record.

Use the [Themis DesignNote][themis-design] for current authority and trusted
operation facts, including the consuming boundary’s obligations for IU-less
operations. Node and time select LogEvents inside the authorised scope.
Themis remains the policy decision authority. The API enforces that decision
without a parallel authorisation model. The operator-context binding,
query and deployment mechanics, database grants and validation techniques
remain design and engineering choices within the established boundary.
Raise any required unestablished trust or authority under AX-17. A
Grafana outage degrades viewing while the essential Logging paths remain
available where their dependencies permit. [Themis Foundation
acceptance][themis] · [Kybernetes monitoring][monitoring]

### 5.2 Structured, PHI-safe LogEvents at source

Applications SHALL construct structured operational LogEvents from explicitly
permitted diagnostic fields and representations. Safe construction at source
is the primary protection against PHI disclosure. The requirement applies
at every severity and in all operating conditions, including bootstrap,
failure, shutdown and recovery, regardless of caller privilege or runtime
configuration.

Permitted information includes contextually safe technical, component,
operation and event identifiers, timestamps, severity levels and predefined
diagnostic classifications. An opaque identifier is eligible only where
its use does not disclose prohibited information. The implementation shall
document the permitted fields, value representations and diagnostic
classifications used by its application integrations.

Operational LogEvents SHALL exclude arbitrary application object rendering
and unrestricted `toString()` output, FHIR serialization and clinical payload
fragments, patient-identifying information including MRNs, unvalidated
exception messages, nested causes and stack-trace content that may contain
PHI, and unrestricted diagnostic context, parameters or metadata. A
predefined safe failure classification may represent an exception without
copying its content. Structured formatting alone does not establish that
a field or its value is permitted.

### 5.3 Independent admission, console and disclosure safeguards

Local-Logger SHALL protect both ordinary console output and independent
essential diagnostics. Log-Satellite SHALL check applicable admission rules
before buffering and forwarding, and Log-Central SHALL enforce its receiving
boundary before application acceptance. Sanitisation and validation provide
additional safeguards. They do not make unsafe construction acceptable.
If the applicable check fails or safety cannot be established, suppress
unsafe or unchecked content and any unsafe derivatives. Report any failure
through independently safe diagnostic fields. Unsafe or unchecked input
cannot receive successful application acceptance or reach subsequent
transport, storage or console output. Independent essential diagnostics
retain their established security context and source-local route while
essential dependencies are impaired.

The Retrieval API independently validates disclosure under §5.1. Source
prevention, ingestion enforcement and retrieval enforcement each require
separate evidence. Clinical information and governed evidence remain with
their owning subsystems, including Kleio’s authoritative AuditEvent
capture. The [pending review][review] carries the proposed governance
reconciliation for the conflicting MRN example, historical helper guidance,
and historical PHI-bearing LogEvent and privileged console proposals.
[Invariant 7][zero-phi] · [LoggingPrivacyConformance][privacy]

## 6. Retrieval and progressive verification

`software-0.0.1` Grafana viewing must support retrieval by originating node and by
temporal range, including their combined use. The event contract must preserve
the trusted origin and documented event-time semantics needed for those queries.
Show committed historical LogEvents and verify inclusion and exclusion at
the supported time boundaries through the Logging Retrieval API. Deferred viewing capabilities include
advanced dashboards, analytics and governed bulk export. Additional filters
and correlation views are outside the minimum acceptance scope. Document the supported retention behaviour
and query bounds for the increment. Production-scale retention and index
tuning remain later work.
Any future export operates on the authorised log representation without dereferencing
managed information or exporting audit data through the log path.
[Time-Bounded Evidence Selection][retrieval] · [Log Retention Visibility][retention] ·
[LogStoreIndependent][storage]

The implementation must maintain the versioned [Logging Test Plan][test-plan] under
`enterprise-architecture/testing/plans/` and map observable outcomes to
BL-0012 acceptance criteria. Apply the [Test Identification Convention][test-ids]
and the [System Test Plan][system-tests]. Use live clustered JGroups, the
PostgreSQL HA pair, Grafana and applicable Themis integration for end-to-end
claims. Fixtures support controlled component faults and must be identified
in the evidence. Use realistic failure and recovery
scenarios under Harmonia's 95/5 philosophy. Document class and operation
responsibilities, concurrency assumptions and failure behaviour for
newcomers. Apply the same contract clarity at Java/Jakarta EE,
Vue/TypeScript and Python integration points where applicable.
[Harmonia Implementation Guide][implementation-guide]

1. Exercise both severity mappings, console emission and the exact return
   boundary for each call. Hold back Log-Central ACKs, exhaust the asynchronous
   buffer and exercise interruption, re-entry, orderly shutdown and forced
   termination. Verify valid ACK completion within the configured grace,
   explicit unconfirmed expiry and independent PHI-safe diagnostics.
   Exercise ordinary operation past the same interval with no valid ACK
   to show that the grace does not apply.
2. Exercise both JGroups domains across Linux/Ubuntu and container
   deployments. Inject lost ACKs, member outages and sustained asynchronous
   load. Verify failover, replay, duplicates and documented loss exposure.
   Show that acknowledgement and recovery can progress under contention
   when their required dependencies remain functional.
3. Exercise live Log-Persistence on the Harmonia-core PostgreSQL
   HA pair, including failover, loss of both database instances and recovery
   with Mneme/Mnemosyne unavailable. Exercise concurrent JDBC batches,
   partial batch execution, rollback,
   a lost commit response and persistence recovery. Independently exercise
   verified permanent loss and reporting in a controlled fixture, preserving
   that evidence boundary. Verify truthful outcomes,
   bounded pressure propagation, and committed node/time retrieval through
   Grafana. Confirm appropriate denial of unauthorised viewing and database
   access. Exercise viewer outage, and bootstrap and recovery with one
   essential path impaired.
4. Verify deployment footprint, realistic latency, throughput and resource
   use. Observe application event construction upstream of defensive
   checks and verify the permitted representation with clean and
   deliberately contaminated synthetic inputs. Separately challenge
   Local-Logger, satellite and Central admission and inspect console,
   transport and PostgreSQL outputs during normal and failed checks.
   In an isolated retrieval test, supply contaminated candidates downstream
   of ingestion and verify Themis enforcement, independent disclosure
   validation and Grafana output. Verify effective Grafana isolation from
   authoritative tables. Use synthetic inputs only.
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
| LS-R09 | Decision recorded; implementation verification | Verify retained responsibility, bounded backpressure, evidence-based permanent loss and available PHI-safe reporting under §3.1. |
| LS-R10 | Implementation verification | Verify JDBC batch outcomes, write impairment and recovery, deployment failure domains, and replication and backup as applicable. |
| LS-R11 | Implementation definition and verification | Verify authorised node/time retrieval and document supported retention. Production-scale tuning and governed bulk export are later work. |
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
| Lifecycle and critical dependencies | Keep the independent console path usable during bootstrap, failure handling, shutdown and recovery. Logging, Kybernetes and their dependencies must be able to restore essential capabilities while normal processing is held. A blocked ordinary application caller must not prevent the work needed to acknowledge it or restore service. Ordinary blocking and the bounded orderly shutdown lifecycle follow §3 and §3.3. |
| Accurate persistence outcomes | Use the transaction boundary in §3.1 for batching, verification and recovery. Account for admitted events under concurrent writes and failures. Report pending work, transaction uncertainty, saturation and confirmed permanent loss through governed diagnostics. |
| Integrity and governed access | Construct structured, PHI-safe events at source and apply independent PHI exclusion controls at admission and disclosure. Preserve ACK provenance, safe failure diagnostics and exclusively API-mediated Grafana access. Preserving progress never authorises policy bypass or unsafe output. |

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
| Framework and container lifecycle ↔ Log-Satellite | Verify the supported lifecycle hook, bounded grace configuration and observable unconfirmed outcome under §3.3. |
| Log-Central ↔ Log-Persistence | Verify recoverability, outcome evidence and reporting under §3.1. Fault observation and diagnostic mechanics remain implementation choices within the established boundaries. |
| Logging ↔ Kybernetes | §4 defines evidence required now. Binding, freshness/rejoin and integrated validation of control and automatic halt clearance remain in `software-0.0.2`. |
| Grafana ↔ Logging Retrieval API ↔ Log-Persistence and Themis | §5.1 establishes the API as PEP. Establish conforming operator-context and database privilege bindings during design. Escalate any required new trust, authority or deployment boundary. |

## 10. Architecture correspondence and review standing

The design applies AX-04 and AX-18 by keeping acknowledgement, policy and
operational authority in Harmonia while reusing selected infrastructure.
AX-05 and AX-06 preserve the separate responsibilities of transient buffers,
Log-Persistence, Kybernetes operational persistence and Mnemosyne. AX-07
governs all operations. AX-10 applies to clustered deployment and capacity
loss. AX-14 and AX-15 distinguish receipt, commit, observation and
established service state. AX-17 keeps unresolved allocations visible for
review. The Continuum Features cited here retain their own architectural
identity and standing. [Foundational Logging][independence] and
[LogStoreIndependent][storage] establish ownership and direct persistence.
[Service Dependency Awareness][ha-pair] records the shared pair and store
isolation. [Controlled Service Recovery][controlled-recovery] and the
[accepted Kybernetes DesignNote input][kybernetes] ground the observational
and control boundary. [RAD 1.1.29 DR-5][logging-decision] records acceptance of the Logging
contracts. The [Kleio DesignNote][kleio-design] preserves the historical
evidence and operational authority distinctions. The [pending review][review] records
scope correspondence and matters requiring adjudication.
[Architectural Axioms][axioms]

[predecessor]: DRP-Harmonia-Logging-Architecture.Draft.000.008.md
[bl0012]: ../../backlog/BacklogItem-0012-Harmonia-Logging-Initial-Implementation.v000.006.md
[old-decision]: DRP-Harmonia-Logging-Middleware-Strategy-rsyslog.md#drp-log-strategy-01--rsyslog-based-log-server-strategy
[kybernetes]: ../evidence/1.1.29/001/before/accepted-inputs/DRP-Kybernetes-Reference-Architecture.Draft.000.007.md#5-essential-service-supervision
[implementation-guide]: ../../implementation/Harmonia-Implementation-Guide-Philosophy.md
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
[architecture]: ../../../architecture-release.json
[roadmap]: ../../implementation/harmonia-software-delivery-roadmap.md
[logging-decision]: ../register/1.1.29/hcrl-1.1.29-001.complete.md#dr-5
[ha-pair]: ../../continuum/strategy/capability/feature/5201fc52992d4eaba0cd2e8efbc2c3f2.md#harmonia-core-postgresql-ha-pair
[controlled-recovery]: ../../continuum/strategy/capability/ab05af1086b44ee3a866ff1beff76a5a.md#kybernetes-halt-and-recovery
[monitoring]: ../evidence/1.1.29/001/before/accepted-inputs/DRP-Kybernetes-Reference-Architecture.Draft.000.007.md#6-monitoring-and-visualisation
[themis]: ../register/software-0.0.0/hcrl-software-0.0.0-001.complete.md
[test-ids]: ../../governance/test-identification.md
[system-tests]: ../../testing/plans/system-test-plan.md
[review]: ../review/software-0.0.1/hcrl-software-0.0.1-001.pending.md
[themis-design]: ../../continuum/application/application-component/899d34ec491948b68aad09e507dea6d1.md#foundational-infrastructure-authorisation
[kleio-design]: ../../continuum/application/application-component/fefda110e2274884ad58906733606efd.md#foundational-kleio-capture
[test-plan]: ../../testing/plans/logging-test-plan.md
