<!-- Copyright (c) 2026 Mark Hunter. SPDX-License-Identifier: GPL-3.0-or-later -->

# Backlog Item: BL-0012 — Harmonia Logging Initial Implementation

- **Backlog Item ID:** BL-0012
- **Backlog Item Revision:** 000.006
- **Standing:** Draft for Solution Architect review. A separate assignment supplies implementation authority.
- **Implementation increment:** `software-0.0.1`
- **Integrated target:** `Harmonia-Software-R0.5.0`
- **Architecture baseline:** [RAD 1.1.40][architecture]
- **Predecessor:** [BL-0012 revision 000.005][predecessor]
- **Verification specification:** [Logging Implementation Test Plan][test-plan]
- **Review:** [software-0.0.1/001][review]

## Overview

### High-Level Synopsis of Effort

Deliver the first working Logging increment for representative Harmonia applications and foundational infrastructure.

Demonstrate governable application LogEvent delivery, clustered reception and acknowledgement, and independent essential infrastructure diagnostics within the [Software Delivery Roadmap][roadmap].

Deliver the end-to-end path from application emission through clustered acceptance and PostgreSQL commit to basic authorised Grafana viewing. Full Kybernetes operational-control integration remains in `software-0.0.2`.

### High-Level Synopsis of Activities

Integrate an application-local logging framework with Local-Logger and Log-Satellite. Construct structured, PHI-safe events from explicitly permitted fields and representations.

Implement bounded in-JVM reception, buffering and forwarding, establish the two JGroups delivery domains, and provide clustered Log-Central reception and acceptance.

Integrate the established Themis authorisation contracts and native JGroups transport protection.

Implement JDBC-batched transactional persistence on the established Harmonia-core PostgreSQL HA pair and basic node/time retrieval in Grafana through the Logging Retrieval API, which enforces Themis and independent PHI exclusion.

Verify application acceptance, commit and authorised retrieval at their respective boundaries. Exercise retransmission, backpressure, membership changes, partial and total database loss, write recovery and retrieval failure.

Establish independent console diagnostics for essential infrastructure bootstrap, failure handling, shutdown and recovery. Implement the bounded orderly shutdown lifecycle and evidence-based reporting of confirmed permanent loss.

### High-Level Synopsis of Outcome

A runnable Logging increment demonstrates:

- Application logging through an established Java logging framework.
- Independent console diagnostics.
- Severity-specific synchronous and asynchronous delivery.
- Clustered Log-Central acceptance and acknowledgement.
- Bounded resource consumption and backpressure.
- Distributed failure and recovery behaviour.
- Security, privacy and information-integrity controls.
- Committed LogEvents in Logging-owned PostgreSQL storage and basic authorised Grafana retrieval.
- Qualified operational evidence for future Kybernetes integration.
- Reproducible functional and failure-path verification.

Log-Central assumes responsibility for accepted events within bounded capacity and accounts for them through the write outcome.

The implementation distinguishes accepted receipt from durable persistence and makes its remaining limitations explicit.

### High-Level Synopsis of Acceptance Criteria

Demonstrate the precise call-return boundary for each severity class, correlated Log-Central acceptance, bounded backpressure, safe retransmission, clustered recovery, essential diagnostic independence and enforcement of applicable security and privacy requirements. Demonstrate confirmed writes, transaction recovery and authorised Grafana retrieval from live infrastructure. Verify bounded
orderly shutdown, continuing recoverable work and explicit confirmed-loss
reporting separately from persistence uncertainty.

Provide objective verification against the accepted architectural contracts rather than merely demonstrating successful execution of implementation methods.

Record the precise implementation candidate, verification environment, observed outcomes, limitations and deferred integrations.

## Context

[Logging Draft 000.009][logging] records the Solution Architect’s scope
direction. It is a candidate offline design successor to Draft 000.008.
[Accepted RAD 1.1.29 DR-3 and DR-5][rad-ha], the [Foundational Logging
DesignNote][foundational] and the [Kybernetes design input][kybernetes]
establish the governing runtime responsibilities. The older scope in the
accepted RAD and roadmap is recorded for disposition in the [pending review][review].

The relevant Logging design lineage establishes:

1. An application-local Log-Satellite and parallel console route.
2. Separate JGroups synchronous and asynchronous delivery domains.
3. Log-Central application-level acceptance acknowledgements.
4. Bounded buffering and backpressure.
5. Independent Local-Logger diagnostics for essential infrastructure.
6. Native JGroups authentication and encryption.
7. Direct Logging persistence against the Harmonia-core PostgreSQL HA pair.
8. Independence from Mneme and Mnemosyne.
9. Kybernetes responsibility for authoritative operational supervision.

This increment includes live PostgreSQL persistence and basic authorised Grafana viewing. Security and subsystem boundaries apply end to end. Full Kybernetes control integration is allocated to `software-0.0.2`.

The preceding `software-0.0.0` Themis Foundation increment is accepted with qualifications.

Its [completed HCRL][themis-hcrl] establishes the accepted implementation candidate and continuing obligations. The subsequent assignment must verify the exact release predecessor and source correspondence.

Themis Foundation provides implementation capabilities relevant to this increment, including Central and Satellite responsibilities, local authorisation enforcement, signed authority snapshots, PostgreSQL-backed policy state, Passport lifecycle, restricted bootstrap and fail-closed behaviour.

BL-0012 must reuse applicable established Themis contracts rather than implement independent security or authorisation infrastructure.

The [Software Development Praxis][praxis] governs assignment, implementation evidence, acceptance and release closure.

The existing `software-0.1.0` development history and Maven build identities retain their independently recorded standing.

### Scope and exclusions

**Included within BL-0012:**

- Application-local logging framework integration.
- Parallel Local-Logger console output.
- Independent essential infrastructure diagnostic emission.
- In-JVM Log-Satellite reception, buffering and forwarding.
- Separate synchronous and asynchronous JGroups domains.
- Native JGroups channel authentication and encryption.
- Clustered Log-Central receipt and acceptance.
- Event-specific acknowledgement and retransmission.
- Bounded capacity, backpressure and recovery.
- JDBC-batched Log-Persistence and recovery against the established Harmonia-core PostgreSQL HA pair.
- Basic Grafana viewing of committed LogEvents, by originating node and time range separately and together, through the Logging Retrieval API as PEP.
- Structured, PHI-safe application LogEvents, independent console and ingress safeguards, and separate validation before retrieval disclosure.
- Qualified Logging evidence for subsequent Kybernetes integration.
- Integration with established Themis contracts at applicable security boundaries.
- Automated component and clustered integration verification.
- Reproducible deployment, operation and test instructions.

**Deferred beyond BL-0012:**

- Production-scale retention and index tuning, bulk export, and advanced operational dashboards or analytics.
- Complete Kybernetes operational supervision and processing-control integration (`software-0.0.2`).
- Full production-scale deployment, performance tuning and capacity validation.
- Complete R0.5.0 operational-alpha integration.
- Kleio Audit implementation.

Later alpha integrations retain their architectural obligations. This
increment supplies the event information and operational evidence needed
by downstream consumers.

### Dependencies and verification boundaries

#### Application logging framework

Select and integrate an appropriate supported framework from Log4j 2 or Logback, consistent with the Logging DRP and existing repository dependencies.

Prefer established Jakarta EE/CDI and container-managed facilities where they appropriately satisfy the required integration and lifecycle behaviour.

Avoid creating custom infrastructure where suitable established facilities already provide the necessary capability.

Do not make Logging depend on container services in a manner that prevents essential bootstrap or failure diagnostics from operating.

#### JGroups

Use real JGroups participants for clustered integration verification.

Establish the two distinct communication domains specified by the Logging architecture.

Native JGroups authentication and encryption must protect both domains and their associated acknowledgement traffic.

Transport identity and membership establish communication context; neither grants application-level authorisation nor establishes valid Log-Central acceptance.

#### Log-Central

Implement a real, bounded Log-Central acceptance path.

Log-Central must admit, own and account for an accepted event before issuing its application-level acceptance acknowledgement.

The receiver must demonstrate real capacity and backpressure behaviour.

Controlled downstream fixtures may isolate timing and capacity in component
tests. Use the live persistence path to establish durable writes, HA
recovery and integrated pressure propagation.

#### PostgreSQL

Use the established [Harmonia-core PostgreSQL HA pair][ha-pair] directly
for Logging’s separately governed Log-Persistence, independent of Mneme
and Mnemosyne. Use JDBC prepared statements, batches and explicit
transactions. Verify account of admitted events during concurrent batches,
partial execution, confirmed rollback, uncertain commit, failover and
recovery. Propagate sustained write impairment through bounded receiver
capacity and backpressure. Keep acceptance, pending persistence,
confirmed commit, confirmed rollback, indeterminate outcome and
confirmed permanent loss separately observable. Local admission,
transport delivery and authorised retrieval retain their own meanings.

#### Logging Retrieval API and Grafana

Deliver basic viewing of committed LogEvents by originating node and time
range, independently and together. Grafana consumes only the [Logging
Retrieval API][grafana]. The API is the PEP and must establish trusted
operator identity and applicable context, enforce Themis Foundation
decisions, constrain query and result scope, and independently validate
PHI exclusion before disclosure. There is no direct Grafana access to
authoritative Logging tables, including through alternate data sources or
shared database credentials. API database privileges are least-privilege
and read-only. Grafana and database controls supplement API enforcement.

Fail closed if trusted context, policy authority or disclosure validation
cannot be established. Preserve distinct outcomes for denial, unavailable
authority or store, failed validation and an authorised empty result.
Keep essential Logging independent of viewer availability.

#### Themis

Use the implemented Themis Foundation contracts where the accepted security model requires authorisation.

Themis remains responsible for policy evaluation and the applicable Passport and security-context lifecycle.

Logging must not create a competing authorisation repository, PDP, identity authority or policy model.

Establish conforming enforcement for LogEvent admission, service communications, governed diagnostic operations and operator retrieval.

Use the existing Themis Satellite and Central interfaces as appropriate to the established architecture.

Preserve fail-closed behaviour.

Restricted bootstrap authority must not become a general operational bypass.

Verification may use isolated policy fixtures where necessary, but those fixtures must be clearly distinguished from live integration with the accepted Themis runtime.

Fixture implementations must not enter production packaging.

Carry forward applicable Themis Foundation qualifications rather than assuming deferred downstream integrations have already been completed.

#### Kybernetes

Kybernetes remains the authority for operational supervision, solution state and processing permission.

Full Kybernetes Control Plane integration belongs to `software-0.0.2`.

The Logging implementation must provide sufficient observable information to support later qualified assessment of:

- Synchronous delivery availability.
- Asynchronous delivery availability.
- Log-Central reception and acceptance capability.
- Bounded capacity and sustained impairment.
- Cluster membership and recovery.
- Shared store impairment, commit/rollback/uncertainty, failover and demonstrated recovery of writes and governed reads.
- Attribution, scope and observation time, including stale, missing or conflicting observations.

Membership alone cannot establish the availability of the logical Logging service.

A single local connectivity failure cannot establish that Logging is globally DOWN.

A surviving HA member may preserve service availability, subject to evidence of its functional capability.

Do not implement an independent global operational-state authority within Logging.

#### Essential infrastructure diagnostics

Essential Logging, Kybernetes and applicable Themis bootstrap/recovery diagnostics must remain capable of direct Local-Logger console output.

This path must not depend on:

- Log-Central acknowledgement.
- Log-Persistence availability.
- Kybernetes processing permission.
- Normal application LogEvent delivery.

It must not synchronously re-enter an unavailable Logging service.

Validate PHI exclusion before any essential console output, including
bootstrap, shutdown and recovery. If sanitisation or validation fails,
suppress unsafe content and emit only independently safe diagnostics
under the applicable security context.

#### Orderly shutdown and exhausted persistence recovery

Implement the [DR-3 contracts][dr-3] for this increment. Use a configurable,
bounded orderly shutdown grace period for outstanding synchronous calls
with an explicit unconfirmed outcome at expiry. Preserve ordinary
synchronous waiting and the independent PHI-safe Local-Logger route.

Retain responsibility and continue feasible recovery under bounded
capacity and backpressure. Report confirmed permanent loss through
available PHI-safe diagnostic channels and expose the basis, scope
and qualifications for later Kybernetes consumption. Preserve
indeterminate outcomes until established by supporting evidence.

## Associated Requirements

| Source and standing | Relevance |
| --- | --- |
| [Logging Draft 000.009][logging] (review candidate) | Revised delivery allocation, preserved contracts and governed viewing. |
| [RAD 1.1.29 DR-3][rad-ha], [DR-5][rad-logging], [Foundational Logging][foundational] and [LogStoreIndependent][log-store] (accepted) | Shared infrastructure, distinct store ownership, delivery, diagnostics and receipt/commit separation. |
| [Evidence Access Control][access] and [Time-Bounded Evidence Selection][retrieval] (accepted) | Governed access and evidence retrieval over the applicable time interval. |
| [Kybernetes Reference Architecture Draft 000.007][kybernetes] (accepted design input within RAD dispositions) | Essential-service supervision, qualified availability evidence, independent restoration and operational-control boundaries. |
| [Themis Foundation HCRL][themis-hcrl] | Accepted Themis implementation capabilities, qualifications and predecessor evidence. |
| [AX-07 and Kleio capture authority][security] | Themis governs applicable authorisation; Kleio retains authoritative AuditEvent capture. |
| [Repository security and diagnostic invariants][guardrails] | Default-deny security governance and protection of diagnostic information. |
| [LoggingPrivacyConformance][privacy] and [Invariant 7][zero-phi] | Exclude PHI before console output and distributed admission, and independently before governed disclosure. The pending review records the conflict in Invariant 7’s MRN example. |
| [ServerReceiptAccurate][receipt] | Log-Central application acceptance must be accurately distinguished from transport delivery. |
| [LogServerAckDistinct][receipt-distinction] | Application acceptance and durable storage have distinct outcomes. |
| [BackpressureHandled][backpressure] | Bounded capacity and propagation of pressure. |
| [SatelliteFailureQualification][failure] | Volatile event loss and component-failure limitations must be accurately represented. |
| [LogRecoveryQualified][recovery] | Recovery, retransmission and duplicate-tolerant delivery. |
| [Architectural Axioms][axioms] | Preserve authority, security, distribution, failure and information-integrity distinctions. |

The relevant operational contracts are described in [Logging delivery][delivery], [Logging diagnostics][diagnostics] and [Kybernetes supervision][supervision].

## Expected / Associated Activity

| Component boundary | Required behaviour |
| --- | --- |
| Application logging framework | Capture and route all five supported severity levels through an established logging framework. |
| Local-Logger | Provide parallel ordinary console output and direct independent essential infrastructure diagnostics. |
| Log-Satellite | Receive application LogEvents within the application JVM, retain bounded pending state, forward events and process correlated acceptance acknowledgements. |
| Synchronous JGroups domain | Deliver WARN and ERROR LogEvents under the synchronous application acceptance contract. |
| Asynchronous JGroups domain | Deliver TRACE, DEBUG and INFO LogEvents under the bounded local admission contract. |
| JGroups transport security | Authenticate and encrypt communication using established native JGroups facilities. |
| Log-Central | Provide clustered reception, bounded acceptance, responsibility accounting and event-specific acknowledgement. |
| Log-Persistence | Persist accepted LogEvents using JDBC batches with explicit transactions, outcome accounting and qualified recovery on the HA pair. |
| Logging Retrieval API | Enforce trusted operator context, Themis scope and independent PHI exclusion before disclosing committed LogEvents. |
| Grafana | Show released LogEvents by node/time through the Retrieval API, with no direct path to authoritative tables. |
| Themis integration | Apply the established security-context and authorisation contracts at governed operations including retrieval. |
| Kybernetes integration boundary | Expose qualified evidence needed for later supervision without assuming operational-control authority. |
| Verification infrastructure | Exercise representative application paths with live JGroups, PostgreSQL HA, Themis and Grafana. Identify isolated fault fixtures and evidence limits in the maintained plan. |

### Application logging and Local-Logger

The selected application logging framework must support ordinary application logging without requiring applications to interact directly with JGroups transport APIs.

Application integration must construct structured, PHI-safe operational
LogEvents from explicitly permitted diagnostic fields and representations.
Document the permitted fields, value representations and diagnostic
classifications. These may include contextually safe technical, component,
operation and event identifiers, timestamps, severity levels and
predefined diagnostic classifications. Opaque values are eligible only
where they do not disclose prohibited information.

Exclude arbitrary object rendering and unrestricted `toString()` output,
FHIR serialization and other clinical payload fragments, MRNs and other
patient-identifying information, unvalidated exception content including
nested causes and stack traces, and unrestricted context, parameters or
metadata. Use permitted representations across all levels and operating
conditions. Eligible events can follow the ordinary Local-Logger and
Log-Satellite routes. Each applicable boundary still enforces its own
safeguards.

Console emission is not equivalent to Log-Central acceptance.

Essential infrastructure diagnostics use the independent Local-Logger route directly, outside Log-Satellite.

The implementation must prevent recursive logging dependencies during bootstrap, transport failure, blocked synchronous delivery and shutdown.

### Log-Satellite

Log-Satellite runs within the application JVM.

Its responsibilities include:

- Local LogEvent reception.
- Bounded event admission, including checks against the permitted representation before buffering and forwarding.
- Event retention pending acknowledgement.
- Severity-specific forwarding.
- Acknowledgement correlation and validation.
- Retransmission following unconfirmed acceptance.
- Backpressure and recovery.

The architectural design identifies the logical receiver, buffer and forwarder responsibilities.

Junie may determine their internal implementation structure and concurrency mechanisms, provided the accepted external contracts are preserved.

### JGroups delivery

Use the two established communication domains.

| JGroups cluster configuration | Log levels | Application call-return contract |
| --- | --- | --- |
| `JGroups.ClusterName=Log-Event-Synchronous` | WARN, ERROR | Ordinary operation blocks until the corresponding valid Log-Central acceptance ACK. Outstanding calls during orderly shutdown follow the bounded grace contract. |
| `JGroups.ClusterName=Log-Event-Asynchronous` | TRACE, DEBUG, INFO | Caller may return once the event has been admitted to bounded local satellite capacity. |

Both domains must support the applicable JGroups authentication and encryption mechanisms.

Cluster membership, transport acknowledgement and application acceptance remain separate concepts.

### Log-Central

Log-Central is a clustered receiver responsible for accepting eligible LogEvents and writing them to the authoritative Log-Persistence path.

Before acknowledging an event, Log-Central must:

1. Establish the applicable identity and authorisation conditions.
2. Validate event admissibility, including PHI exclusion at the receiving boundary.
3. Confirm available bounded acceptance capacity.
4. Assume ownership of the accepted event.
5. Establish the event-specific acknowledgement relationship.

This specifies observable responsibility rather than a prescribed internal algorithm or class structure.

Log-Central may acknowledge application acceptance before PostgreSQL commit, as established by the Logging architecture.

That acknowledgement must not claim persistence durability.

The implementation must account for accepted events during normal processing, loss of acknowledgement, receiver failure and recovery.

## Mandatory Implementation Guardrails

### Delivery correctness

During ordinary operation, WARN and ERROR calls remain blocked until the
originating satellite receives a valid Log-Central acceptance acknowledgement
for the corresponding event. Interruption and transport timeout cannot
establish success or silently terminate ordinary waiting.

A missing receiver or missing acknowledgement leaves acceptance unconfirmed.

The following must not establish successful synchronous acceptance:

- JGroups transport acknowledgement.
- Console output.
- Expiration of an arbitrary transport timeout.
- Acknowledgement of another event.
- An invalid or unauthorised acknowledgement.
- Automatic conversion to asynchronous delivery.
- Expiry of the orderly shutdown grace period.

During the configurable, bounded grace period, valid correlated acceptance
allows normal completion. Calls still outstanding at expiry terminate
explicitly unconfirmed. Forced termination supplies no guarantee of
delivery or completion. Preserve PHI-safe essential Local-Logger
diagnostics during orderly shutdown.

TRACE, DEBUG and INFO calls may return following successful bounded local admission.

When local admission capacity is exhausted, backpressure must propagate to the producer.

Neither delivery path may intentionally shed events or silently fall back to an alternative delivery contract.

### Responsibility and recovery

The satellite retains responsibility for an event until the corresponding Log-Central acceptance acknowledgement is received.

Log-Central assumes responsibility before sending that acknowledgement.

Loss of an acknowledgement may cause retransmission.

Duplicate LogEvents are acceptable.

Exactly-once delivery is not required.

Do not invent deduplication requirements absent from the accepted architecture.

Document volatile-loss exposure. A received ACK establishes application
acceptance only. During recoverable persistence failure, keep responsibility
and continue feasible recovery or safe replay. Propagate exhaustion of
bounded capacity upstream. Permanent loss is permissible only when an
unrecoverable infrastructure failure leaves the event unrecoverable and
the loss is confirmed. Report it through available PHI-safe diagnostics
and expose qualified Logging evidence for later Kybernetes integration.
Commit uncertainty supplies no basis to confirm loss or persistence.
Keep the established storage boundary and avoid requiring a durable
satellite journal, exactly-once delivery or new persistence infrastructure.

### Bounded resources and progress

Bound retained LogEvents and in-flight bookkeeping at the satellite and receiver.

A saturated asynchronous path must not indefinitely starve synchronous processing while the synchronous path's required dependencies remain functional.

Receipt processing, resource release, membership management and recovery must remain capable of progress while ordinary callers are blocked.

Avoid dependency cycles in which the resources needed to acknowledge or restore Logging are themselves unavailable because a caller is waiting for Logging.

The implementation must demonstrate meaningful contention and saturation behaviour rather than relying solely on uncongested happy-path tests.

### Security and privacy

Themis governs applicable authorisation.

Native JGroups authentication and encryption protect the communication channels but do not replace Themis.

Validate the provenance and event-specific correlation of application acknowledgements.

Preserve trusted identity and security-context boundaries.

Exclude PHI, credentials, tokens, security secrets and other prohibited
information through the entire operational lifecycle. Privilege, level,
configuration and recovery mode do not relax PHI exclusion. Structured,
safe construction is the primary protection. Independent safeguards apply
at Local-Logger, Log-Satellite and Log-Central. A failed sanitisation or
validation check prevents unsafe or unchecked content from reaching a
later boundary or receiving successful application acceptance. Safe diagnostic
feedback may report the failure without echoing the content. Pre-admission
rejection is distinct from loss or shedding of an admitted event.

Keep PHI exclusion, Themis decisions, database privileges, application
acceptance, confirmed commit and authorised retrieval separately observable.
The Retrieval API validates disclosure independently of ingestion.

Logging must not become an alternative Audit mechanism or authoritative operational-control service.

### Foundational subsystem independence

Logging must operate without Mneme or Mnemosyne.

Authoritative Log-Persistence uses direct access to the Harmonia-core PostgreSQL HA pair.

Themis, Kleio, Logging and Kybernetes retain distinct architectural responsibilities.

The Local-Logger diagnostic capability remains independently available when the distributed Logging service or operational control is impaired.

### Implementation discretion

Junie owns internal implementation decisions within the authorised scope.

This includes internal class and package structure, concurrency, buffering, retry scheduling, worker organisation, framework integration, schema and JDBC tuning, and the conforming realisation of the Retrieval API, Grafana integration and PHI exclusion controls. Diagnostic field definitions within the permitted categories, exception representations, validation techniques, interfaces and internal structure remain delegated within the established contracts.

Architectural contracts and acceptance behaviour remain mandatory.

Escalate a proposed implementation choice when it changes a specified contract, introduces a new architectural dependency or crosses a governed component boundary.

[Implementation autonomy][autonomy]

## Expected Outcomes

The completed increment must provide:

1. A runnable representative application integration.
2. An operational in-JVM Log-Satellite.
3. Two protected JGroups delivery domains.
4. A clustered Log-Central with real bounded acceptance and acknowledgement.
5. An independent Local-Logger diagnostic route.
6. Applicable Themis integration.
7. JDBC-batched Log-Persistence with verified recovery on the HA pair.
8. The Logging Retrieval API as PEP and basic Grafana viewing of its PHI-safe releases.
9. Qualified Logging evidence for Kybernetes.
10. A maintained test plan and automated functional, component and live integration tests.
11. Reproducible build, startup, shutdown and verification instructions.
12. Newcomer-readable implementation documentation.
13. An evidence-backed implementation report identifying limitations and deferred integrations.

The implementation must comply with the [Harmonia Implementation Guide][guide].

The Guide's 95/5 philosophy requires meaningful defensive programming and unhappy-path coverage rather than an arbitrary numeric code-coverage threshold.

Source documentation must explain significant component relationships, responsibilities, processing behaviour and failure handling.

## Acceptance Criteria

### AC-1 — Application framework integration and severity routing

**Observable result**

A representative application produces LogEvents through the selected framework.

All five severity levels are routed to their intended JGroups delivery domains.

Ordinary application console output occurs in parallel.

**Verification**

Exercise TRACE, DEBUG, INFO, WARN and ERROR through a real application call path.

Observe console emission and delivery to real JGroups receiver participants.

Verify that console output does not determine the application delivery outcome.

### AC-2 — Synchronous acknowledgement contract

**Observable result**

Ordinary WARN and ERROR calls remain blocked until their own valid
Log-Central application acceptance ACK. An orderly shutdown provides a
configurable bounded grace period. Valid ACK can complete the call within
that period. Expiry yields an explicit unconfirmed outcome for remaining
calls. Forced termination carries no guarantee of delivery or completion.

**Verification**

Exercise:

- Missing receiver.
- Delayed acknowledgement.
- Lost acknowledgement.
- Transport acknowledgement without application acceptance.
- Console output without application acceptance.
- Unrelated event acknowledgement.
- Invalid or unauthorised acknowledgement.
- Subsequent valid correlated acknowledgement.

Use bounded test observers to demonstrate that the caller remains blocked.

The observer's timeout must not alter the application delivery contract.

Verify orderly shutdown with outstanding calls, including valid ACK
within grace, expiry without ACK, interruption, attempted false completion
from transport or console, and forced termination. Show independent
PHI-safe shutdown diagnostics and observe ordinary operation beyond the
same configured interval without silent abandonment. Verify only a valid
event-specific ACK permits a successful result.

### AC-3 — Asynchronous admission and backpressure

**Observable result**

TRACE, DEBUG and INFO calls may return after successful bounded local admission.

Unacknowledged events remain retained for onward delivery.

Capacity exhaustion propagates pressure without intentional shedding or silent fallback.

**Verification**

Exercise:

- Local admission while receiver acknowledgement is delayed.
- Satellite buffer saturation.
- Log-Central acceptance-capacity saturation.
- Sustained asynchronous load.
- Recovery following capacity restoration.
- Concurrent synchronous delivery while asynchronous traffic is saturated.

Confirm bounded resource use and continued synchronous progress where its dependencies remain usable.

### AC-4 — Log-Central responsibility, retransmission and recovery

**Observable result**

Log-Central assumes responsibility before acknowledging an admitted event.

The satellite retains unacknowledged events.

Lost acknowledgement or receiver failure can result in safe retransmission.

Duplicates are tolerated.

**Verification**

Exercise:

- Normal acceptance.
- Lost and delayed acknowledgements.
- Receiver member failure.
- JGroups connectivity interruption.
- Member rejoin.
- Retransmission following unconfirmed receipt.
- Duplicate LogEvent reception.
- Recovery of processing capacity.

Distinguish confirmed receipt, unconfirmed receipt, possible volatile loss and durable persistence.

Use AC-10 evidence to establish confirmed PostgreSQL persistence independently of acceptance.

### AC-5 — Essential diagnostic independence

**Observable result**

Essential infrastructure console diagnostics remain available during bootstrap, failure handling, shutdown and recovery, independently of distributed Logging and Kybernetes processing permission.

**Verification**

Exercise direct diagnostic output with:

- Log-Central unavailable.
- The synchronous delivery path unavailable.
- The asynchronous delivery path unavailable.
- Log-Persistence unavailable in live integration, with controlled component evidence as supplemental coverage.
- Kybernetes absent or processing permission withheld.
- Ordinary synchronous application logging blocked.

Verify that essential diagnostics do not re-enter Log-Satellite or depend on successful Log-Central acknowledgement.

Verify that recovery activity can continue while ordinary logging remains impaired.

### AC-6 — Themis, security, privacy and information integrity

**Observable result**

Applicable Logging operations use established Themis enforcement and trusted security contexts.

Both JGroups domains use native authentication and encryption.

Invalid or unauthorised events and acknowledgements cannot establish application acceptance.

Operational Logging remains separate from Audit and clinical information
management. Applications construct structured LogEvents from explicitly
permitted, contextually safe fields. Independent checks protect console
emission, satellite buffering and Log-Central acceptance. Unsafe or
unchecked content cannot progress when a safeguard fails, regardless of
caller privilege, diagnostic level or lifecycle phase.

**Verification**

Exercise:

- Authorised delivery.
- Denied authorisation.
- Unavailable or invalid security context.
- Invalid acknowledgement provenance.
- Unrelated acknowledgement correlation.
- Rejected or unauthorised JGroups participants.
- Protected communication across both domains.
- At application construction, verify permitted fields and safe
  representations alongside attempts to log arbitrary Java objects,
  synthetic FHIR resources or clinical fragments, patient identifiers,
  exceptions and nested causes, stack-trace text and contaminated
  diagnostic context. Observe the candidate event before downstream checks.
- Separately inject unsafe or unvalidated synthetic input at applicable
  admission boundaries and induce safeguard failures. Inspect actual
  console, satellite admission, JGroups event representation, Log-Central
  acceptance and PostgreSQL records. Verify failure reporting stays safe.
- Exercise contaminated synthetic diagnostics in bootstrap, failure,
  shutdown and recovery, including any legacy PHI diagnostic route if
  present. Verify valid essential console diagnostics can still operate.
- Essential console diagnostics under the applicable bootstrap/recovery security context.

Identify which tests use the implemented Themis runtime and which use fixtures.

Verify that no fixture is packaged as a production security implementation.

Inspect diagnostic and test output for prohibited information disclosure.

### AC-7 — Reproducibility and implementation quality

**Observable result**

The implementation can be built, executed, inspected and verified by a developer unfamiliar with the codebase.

Its architectural responsibilities and failure behaviour are understandable.

**Verification**

Provide:

- Exact implementation candidate and baseline identifiers.
- Build and execution commands.
- Environment and dependency details.
- Reproducible test instructions.
- Component and clustered integration results.
- Relevant solution-wide regression evidence.
- Architecture conformance evidence.
- The maintained [Logging Implementation Test Plan][test-plan], its exact revision and acceptance-criterion-to-test mapping.
- Explicit limitations and deferred work.

The implementation report must include an **Implementation Guide Conformance** section covering:

1. Functional correctness and supporting tests.
2. Significant unhappy paths, interruptions and recovery behaviour.
3. Educational class, method and component documentation.
4. Architectural, security and privacy conformance.
5. Known limitations, untested scenarios and exceptions.

Compilation or successful happy-path tests alone do not establish conformance.

### AC-8 — Foundational independence and future integration boundaries

**Observable result**

Logging delivery, persistence, retrieval and essential diagnostics operate independently of Mneme and Mnemosyne.

Logging uses its own governed PostgreSQL store. Kleio retains Audit authority and Kybernetes retains operational-control authority.

**Verification**

Demonstrate the bounded Logging implementation with Mneme and Mnemosyne unavailable.

Verify that Logging cannot exercise Audit capture authority, global state transitions or processing permission.

Inspect component dependencies and interfaces for unintended architectural coupling.

Confirm that the event representation preserves trusted origin and time from emission through authorised retrieval.

### AC-9 — Operational failure classification and recovery evidence

**Observable result**

Logging exposes qualified operational evidence without independently assuming Kybernetes authority.

Local failure, surviving HA capacity and logical service unavailability remain distinguishable.
Confirmed permanent loss is explicitly reported via PHI-safe diagnostic
channels when available and exposed as qualified operational evidence.
Keep loss, pending work and indeterminate persistence separately visible.

**Verification**

Exercise:

- Loss of one Log-Central member.
- Continued acceptance through surviving members.
- Loss of all available receivers.
- Local connectivity interruption.
- Cluster rejoin.
- Restoration of receiver capability.
- Sustained capacity impairment.
- HA failover, total store unavailability and demonstrated restoration of both writes and governed reads.
- A controlled unrecoverable failure with an independently established
  loss basis. Observe the PHI-safe diagnostic and operational evidence.
  Qualify fixture evidence separately from live HA recovery.

Record the observed scope, functional capability and limitations of each condition.

Do not infer global DOWN from a single member's loss of connectivity.

Do not infer OPERATIONAL merely from JGroups membership or transport reachability.

Record which operational-state conclusions require later Kybernetes integration.

### AC-10 — PostgreSQL persistence, transaction integrity and recovery

**Observable result**

Log-Central persists accepted LogEvents in JDBC batches with explicit transaction
boundaries on the Harmonia-core HA pair. It distinguishes acceptance,
pending persistence, confirmed commit, confirmed rollback, indeterminate
outcome and confirmed permanent loss. Log-Central retains responsibility
and continues feasible recovery during recoverable failures, with
backpressure at capacity. Confirmed permanent loss after unrecoverable
failure is reported explicitly.

**Verification**

Observe JDBC batch and transaction boundaries and independently read
committed rows through the authoritative store. Use distinguishable events to
verify concurrent batches, partial execution and rollback, lost commit replies
and safe duplicate-tolerant replay. Exercise supported single-member failover,
loss of both members, sustained pressure, and restored writes and reads.
Verify confirmed loss only when evidence establishes that an accepted
event cannot be recovered after unrecoverable failure. Exercise the
classification and reporting contract with a controlled fixture and
record its limits. Distinguish this evidence from actual PostgreSQL HA
recovery. Independently verify that unresolved commit and temporary
impairment do not lead to a confirmed-loss claim.

### AC-11 — Governed Grafana retrieval

**Observable result**

Authorised operators can retrieve committed PHI-free LogEvents by origin
and time, independently and together. Grafana uses only the Logging
Retrieval API. The API enforces current Themis policy and authorised scope
and independently validates PHI exclusion before disclosure. It fails
closed for missing authority or failed disclosure validation. Grafana
has no direct access to authoritative Logging tables.

**Verification**

Correlate live application acceptance, confirmed commit, API release and
Grafana presentation. Check query bounds, authorised empty results,
denial, invalid context, unavailable Themis authority and store loss.
Inspect effective privileges and demonstrate that Grafana cannot query
authoritative Logging tables directly or obtain results through a bypass.

Independently challenge retrieval with synthetic contaminated candidate
records supplied downstream of ingestion in isolated tests. Verify that
neither authorised nor unauthorised requests can disclose PHI. Induce
disclosure-validation failure and inspect API responses, errors and
Grafana output, including configured fallbacks. Show a valid positive
control and separate this evidence from source construction and ingestion verification. Interrupt
Grafana and verify continued acceptance and commits, then restore viewing.

## Verification Approach

Use the [maintained Logging Implementation Test Plan][test-plan] as the
verification specification accompanying this revision. Keep it current as
implementation establishes executable locators, supported deployment and
fault controls. Preserve stable case and vector identifiers. Distinguish
unit, component, live Logging integration and complete Harmonia System
Test evidence. Run the applicable solution-wide verification under the
[Software Development Praxis][praxis].

Use externally observable results at the delivery, commit and retrieval
boundaries. Use bounded observers for blocking cases without changing the
production call contract. Record the fault, surviving capability, verified
restoration and residual uncertainty. A fixture outcome establishes only
its controlled scope. Exercise meaningful negative, interruption,
saturation and recovery scenarios using the Implementation Guide’s 95/5
philosophy. Retain candidate-specific results and dispositions in the
applicable HCRL evidence.

## Outstanding Boundaries and Deferred Obligations

| Boundary | Standing | Required treatment |
| --- | --- | --- |
| Framework/container lifecycle and blocked application calls | Required in this increment | Verify supported orderly shutdown, the configurable bounded grace, explicit unconfirmed expiry and ordinary-operation continuity. |
| Log-Central to Log-Persistence | Required in this increment | Verify batching, authoritative commit, bounded impairment and recoverable failures. |
| Failure after acceptance but before persistence | Accepted limitation | Document volatile-loss exposure and duplicate-tolerant recovery. |
| Irrecoverable already-accepted event | Required outcome classification and reporting | Verify feasible recovery and incoming pressure. Classify loss only on supporting evidence and observe PHI-safe reporting and qualified operational evidence. |
| Logging to Kybernetes | Deferred integration | Provide qualified delivery and recovery evidence without creating independent operational-control authority. |
| Themis production integration | Required within applicable BL-0012 boundaries | Reuse accepted runtime contracts and distinguish live verification from fixtures. Carry forward relevant Foundation qualifications. |
| Grafana and authorised retrieval | Logging Retrieval API is the required PEP | Establish conforming trusted operator-context and read-only grant bindings. Escalate any necessary new trust, authority or deployment boundary. |
| Production deployment and tuning | Deferred verification | Record resource and capacity observations without claiming production-scale conformance. |

Unresolved matters must remain explicit.

Implementation convenience, successful test execution or the presence of a framework feature must not silently establish missing architectural decisions.

## Delivery and Reporting

The implementation agent must produce a complete report against the accepted BL-0012 revision and exact implementation candidate.

The report must distinguish:

- Implemented functionality.
- Verified functionality.
- Fixture-supported evidence.
- Live integration evidence.
- Deferred functionality.
- Failed or unavailable verification.
- Known architectural or implementation limitations.
- Unresolved decisions requiring Solution Architect treatment.

Retain implementation tasks, reports and supporting evidence under the applicable repository governance and provenance requirements.

No implementation report may declare its own Solution Architect acceptance.

No Git staging, commit, merge, tag or push authority is implied by this Backlog Item.

## References

[architecture]: ../../architecture-release.json
[roadmap]: ../implementation/harmonia-software-delivery-roadmap.md
[autonomy]: ../implementation/harmonia-software-delivery-roadmap.md#implementation-autonomy
[logging]: ../design/offline-design/DRP-Harmonia-Logging-Architecture.Draft.000.009.md
[kybernetes]: ../design/evidence/1.1.29/001/before/accepted-inputs/DRP-Kybernetes-Reference-Architecture.Draft.000.007.md
[delivery]: ../design/offline-design/DRP-Harmonia-Logging-Architecture.Draft.000.009.md#3-delivery-and-recovery-semantics
[diagnostics]: ../design/offline-design/DRP-Harmonia-Logging-Architecture.Draft.000.009.md#32-essential-infrastructure-diagnostics
[supervision]: ../design/evidence/1.1.29/001/before/accepted-inputs/DRP-Kybernetes-Reference-Architecture.Draft.000.007.md#5-essential-service-supervision
[praxis]: ../governance/software-development-praxis.md
[guide]: ../implementation/Harmonia-Implementation-Guide-Philosophy.md
[themis-hcrl]: ../design/register/software-0.0.0/hcrl-software-0.0.0-001.complete.md
[themis-central]: ../../themis/themis-central/pom.xml
[themis-satellite]: ../../themis/themis-satellite/pom.xml
[axioms]: ../governance/architectural-axioms.md
[security]: ../continuum/motivation/principle/architectural-axiom/5de2ae2c3b794c2d9f3a14efd51d564f.md
[guardrails]: ../../AGENTS.md#invariant-6-default-deny-security-governance-themis
[privacy]: ../continuum/strategy/capability/feature/59773e0223744e3e8f90facd34b30d26.md
[receipt]: ../continuum/strategy/capability/feature/2c0ab4695b74432db374a53ba467ebe9.md
[receipt-distinction]: ../continuum/strategy/capability/feature/de02ea131665454f9bad1775e4911864.md
[backpressure]: ../continuum/strategy/capability/feature/c344747794f946aea0a7411e0b93623f.md
[failure]: ../continuum/strategy/capability/feature/3029e82e7f974441b767bbad4ecc32c6.md
[recovery]: ../continuum/strategy/capability/feature/5186955c069e43f08df37f35bdcf2069.md
[predecessor]: BacklogItem-0012-Harmonia-Logging-Initial-Implementation.v000.005.md
[test-plan]: ../testing/plans/logging-test-plan.md
[review]: ../design/review/software-0.0.1/hcrl-software-0.0.1-001.pending.md
[rad-ha]: ../design/register/1.1.29/hcrl-1.1.29-001.complete.md#dr-3
[rad-logging]: ../design/register/1.1.29/hcrl-1.1.29-001.complete.md#dr-5
[foundational]: ../continuum/strategy/capability/ef724d5bd6514f2694c8303370f108cb.md#foundational-logging
[ha-pair]: ../continuum/strategy/capability/feature/5201fc52992d4eaba0cd2e8efbc2c3f2.md#harmonia-core-postgresql-ha-pair
[log-store]: ../continuum/strategy/capability/feature/dc834220d641479583cddcba215507df.md
[access]: ../continuum/strategy/capability/feature/8c2f160998c240c9871d7514f4afd7c0.md
[retrieval]: ../continuum/strategy/capability/feature/f639788998f74d368d3031030b133b30.md
[grafana]: ../design/offline-design/DRP-Harmonia-Logging-Architecture.Draft.000.009.md#51-governed-grafana-retrieval
[zero-phi]: ../../AGENTS.md#invariant-7-zero-phi-diagnostic-logging
[dr-3]: ../design/review/software-0.0.1/hcrl-software-0.0.1-001.pending.md#dr-3
