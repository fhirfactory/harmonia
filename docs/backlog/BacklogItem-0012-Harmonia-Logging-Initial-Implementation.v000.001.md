<!-- Copyright (c) 2026 Mark Hunter. SPDX-License-Identifier: GPL-3.0-or-later -->

# Backlog Item: BL-0012 — Harmonia Logging Initial Implementation

**Backlog Item ID:** BL-0012  
**Backlog Item Revision:** 000.001  
**Standing:** Draft for Solution Architect review. A separate assignment supplies implementation authority.  
**Implementation increment:** `software-0.0.1`  
**Integrated target:** `Harmonia-Software-R0.5.0`  
**Architecture baseline:** [1.1.26][architecture]

## Overview

### High-Level Synopsis of Effort

Deliver the first working Logging increment for a representative Harmonia
application. Demonstrate governable application LogEvent delivery and
independent infrastructure diagnostics within the [delivery roadmap][roadmap].

### High-Level Synopsis of Activities

Integrate the application-local logging framework and Local-Logger, provide
in-JVM Log-Satellite buffering and forwarding, and establish both JGroups
delivery domains and a minimal clustered Log-Central. Verify bounded
acceptance, application-level acknowledgement, retransmission and recovery.

### High-Level Synopsis of Outcome

A runnable increment demonstrates both application delivery contracts and
the availability of essential console diagnostics during service outages.
Log-Central takes real responsibility for admitted events within the
bounded receiver scope.

### High-Level Synopsis of Acceptance Criteria

Show the precise call-return boundary for each severity class, correlated
Log-Central receipt, bounded backpressure, fault and membership recovery,
and security, privacy and integrity at the application and service
boundaries. Record the scope and limitations of the evidence.

## Context

[Logging Architecture Draft 000.003][logging] and
[Kybernetes Reference Architecture Draft 000.005][kybernetes] record the
selected R0.5.0 design direction as offline design drafts. Read them
alongside the accepted Continuum and guardrails below. Their offline
standing is preserved. Escalate any missing architectural authority or
scope conflict before the dependent implementation activity.

The roadmap sequences prospective delivery. The existing
`software-0.1.0` development history and Maven build identity retain
their recorded standing. The eventual assignment establishes the exact
software source baseline and predecessor treatment under the
[Software Development Praxis][praxis].

### Scope and exclusions

The increment covers application integration, parallel local console
output, independent essential-infrastructure console diagnostics,
in-JVM Log-Satellite, separate synchronous and asynchronous JGroups
domains, and clustered Log-Central receipt and acceptance. It covers the
capacity and responsibility boundary needed for valid receipt and retry.

Defer full PostgreSQL Log-Persistence and its JDBC batching, Grafana
retrieval and operational views, complete Kybernetes integration,
and production-scale deployment and tuning. Preserve the required
Logging persistence, viewing and control integration work for the alpha.
This item supplies initial delivery evidence. PostgreSQL durability,
full essential-service supervision and end-to-end alpha readiness require
their own evidence. Kleio Audit implementation is separate.

### Dependencies and verification boundaries

- Select an application-local framework from Log4j 2 or Logback within
  the existing design. Use real JGroups participants and a representative
  application call path for delivery integration tests.
- The minimal Log-Central must admit, own and account for accepted events
  in a bounded processing path. A test-only substitute, such as a
  controllable downstream sink, may supply the downstream conditions for
  verifying handoff, saturation and recovery. The real receiver must
  demonstrate acceptance and pressure behaviour. Durable persistence
  and real storage-failure recovery remain deferred.
- Prove console independence with Log-Central or its delivery path
  unavailable and with Kybernetes absent or permission withheld. A
  controlled outage or test fixture suffices for that dependency check.
  It cannot confer processing permission or establish Kybernetes
  integration.
- This checkout contains [Themis API][themis-api] and
  [Themis Core][themis-core] build descriptors without runtime sources.
  Confirm a governed policy-enforcement and established security-context
  path for runtime use before dependent implementation, including
  bootstrap diagnostics. Isolated tests may use test identities and a
  policy fixture that exercises allow, deny and unavailable cases at
  the approved enforcement boundary. Such evidence is limited to that
  boundary. A missing approved runtime integration is a dependency for
  Solution Architect disposition. Keep fixtures out of runtime packaging
  and preserve default-deny behaviour.
- The Logging DRP leaves interruption and shutdown disposition for
  already-blocked ordinary application calls open. Verify transport
  interruption, loss of a receiver and subsequent recovery without
  choosing final caller-cancellation semantics. Surface this boundary if
  the assigned runtime requires an interruption or shutdown decision.

## Associated Requirements

| Accepted source | Relevance |
| --- | --- |
| [AX-07 and Kleio capture authority][security], [repository invariants 6 and 7][guardrails] and [LoggingPrivacyConformance][privacy] | Themis governs trusted contexts and authorisation. Protect information and exclude PHI from non-clinical diagnostics. Kleio retains authoritative AuditEvent capture. |
| [ServerReceiptAccurate][receipt] and [LogServerAckDistinct][receipt-distinction] | Application receipt indicates Log-Central acceptance. Durable storage has its own outcome. |
| [BackpressureHandled][backpressure], [SatelliteFailureQualification][failure] and [LogRecoveryQualified][recovery] | Bound capacity, propagate congestion and state honestly what can be lost, replayed or recovered. |
| [AX-10, AX-14, AX-15 and AX-17][axioms] | Preserve contracts under distribution and failure, keep observed transport, receipt and persistence outcomes distinct, and surface any unresolved authority. |

The offline DRPs supply the specific cluster names, severity mapping,
receipt boundary and independent console route used to prepare this
item. [Logging delivery][delivery] · [Logging diagnostics][diagnostics] ·
[Kybernetes supervision][supervision]

## Expected / Associated Activity

| Component boundary | Required behaviour |
| --- | --- |
| Application logging and Local-Logger | Integrate one supported logging framework. Provide parallel console output for ordinary logs. Essential infrastructure diagnostics during bootstrap, failure, shutdown and recovery go directly to Local-Logger outside Log-Satellite. Console output supplies no application delivery result. |
| In-JVM Log-Satellite and JGroups | Provide bounded reception, buffering and forwarding. Use `JGroups.ClusterName=Log-Event-Synchronous` for `WARN` and `ERROR`, and `JGroups.ClusterName=Log-Event-Asynchronous` for `TRACE`, `DEBUG` and `INFO`. Retain responsibility for unacknowledged events. |
| Clustered Log-Central acceptance | Take onward responsibility for each admitted event before issuing its valid, event-specific application ACK. Support retransmission after missing receipts and member changes. Permit duplicate LogEvents without requiring deduplication. |

Provide automated component and clustered integration evidence for the
criteria below. Apply the [Implementation Guide][guide]'s defensive
programming and 95/5 philosophy to negative, interruption and recovery
scenarios. Document class and significant operation responsibilities,
observable behaviour and failure handling for newcomers, with reproducible
run and test instructions.

Junie owns the internal design and implementation sequence within the
authorised scope. Raise any choice that would change a specified contract,
cross a governed component boundary or introduce an architectural
dependency before proceeding with it.
[Implementation autonomy][autonomy]

### Mandatory implementation guardrails

- `WARN` and `ERROR` calls block until the satellite receives the valid
  Log-Central application acceptance ACK for that event. A missing
  receiver or ACK leaves the call blocked. Transport ACK, console output
  and elapsed time cannot complete it.
- `TRACE`, `DEBUG` and `INFO` calls may return after bounded satellite
  admission. The satellite retains unacknowledged events for onward
  delivery. Propagate pressure when capacity is exhausted. Preserve
  both contracts without intentional shedding or silent fallback.
- Validate identity, authorisation, event admissibility and event-specific
  correlation before accepting or completing receipt. Bound retained
  events and in-flight bookkeeping by available capacity while preserving
  the caller's blocking contract. Keep acceptance, ACK processing and
  recovery runnable under load, including synchronous progress while its
  dependencies remain usable.
- Essential console diagnostics must remain usable without Log-Central
  acknowledgement, Log-Persistence or Kybernetes processing permission.
  Use an established security context under Themis policy and avoid
  re-entry into blocked delivery. Keep PHI and security secrets out of
  diagnostics and evidence. Preserve integrity and the separate Audit
  responsibility.
- Document the exposure to loss of volatile events on JVM or receiver
  failure. A confirmed receipt supports an acceptance claim within this
  increment. Durability requires separate evidence.

## Expected Outcomes

- Application integration and configuration, a runnable satellite and
  clustered receiver, and the independent Local-Logger diagnostic route.
- Automated component and multi-participant integration tests. Isolate
  any verification fixtures used for deferred dependencies.
- Newcomer-readable source documentation, operating and test instructions,
  and recorded limitations and deferred work.
- Review evidence tied to BL-0012 revision 000.001 and the exact candidate.

## Acceptance Criteria

| Criterion | Observable result | Verification / expected evidence |
| --- | --- | --- |
| AC-1 | The application produces LogEvents through one supported framework. Parallel console output and severity routing reach the intended paths. | Drive all five severities through the application. Observe the console and the intended JGroups domains with real receiver participants. |
| AC-2 | WARN and ERROR calls remain blocked until their own valid Log-Central acceptance ACK. | Automated evidence covers transport receipt, missing receiver or ACK, console output, unrelated or invalid ACK, and delayed valid ACK. Test observation is bounded and only the matching valid acceptance completes each call. |
| AC-3 | TRACE, DEBUG and INFO may return on bounded local admission. Full satellite or receiver capacity propagates pressure without intentional shedding or silent fallback. | Evidence shows return after admission while receipt is pending, backpressure and event retention at saturation, and progress after capacity returns. Verify synchronous progress under asynchronous load while its dependencies remain available. |
| AC-4 | Log-Central owns each admitted event before its ACK, and the satellite retains unacknowledged events. Loss of an ACK or receiver can cause safe retransmission and tolerated duplicates. | Evidence distinguishes ownership and receipt across lost or delayed ACKs, connectivity interruption, member loss, rejoin and recovery. Account for possible volatile loss after process failure and distinguish it from a confirmed durable outcome. |
| AC-5 | Essential console diagnostics remain usable while either essential service is unavailable, independently of ordinary blocked application logging and processing permission. | Evidence covers bootstrap, failure handling, shutdown and recovery across independent unavailability of Log-Central receipt, Log-Persistence and Kybernetes permission. Show direct console emission, no Log-Satellite re-entry, and continued recovery progress. |
| AC-6 | Themis policy, privacy and information integrity govern application delivery and diagnostic output. Logging conveys no Audit authority. | Exercise denial, unavailable security context and invalid or unrelated ACK cases, and inspect output with synthetic sensitive inputs for prohibited disclosure. Identify which policy checks use fixtures and which use the actual governed runtime path. |
| AC-7 | The implementation, limitations and verification are reproducible and understandable. | Review documentation of ownership, ACK semantics, blocking, relevant concurrency assumptions and failure behaviour. Supply exact candidate and baseline locators, commands, environments, test scope and outcomes, and an AC-to-evidence mapping. Include applicable component, solution-wide regression and integration, and architectural conformance evidence under the Praxis. Report failed, unavailable or unexecuted verification and unresolved dependencies for review. |

[architecture]: ../../architecture-release.json
[roadmap]: ../implementation/harmonia-software-delivery-roadmap.md
[autonomy]: ../implementation/harmonia-software-delivery-roadmap.md#implementation-autonomy
[logging]: ../../enterprise-architecture/design/offline-design/DRP-Harmonia-Logging-Architecture.Draft.000.003.md
[kybernetes]: ../../enterprise-architecture/design/offline-design/DRP-Kybernetes-Reference-Architecture.Draft.000.005.md
[delivery]: ../../enterprise-architecture/design/offline-design/DRP-Harmonia-Logging-Architecture.Draft.000.003.md#3-delivery-and-recovery-semantics
[diagnostics]: ../../enterprise-architecture/design/offline-design/DRP-Harmonia-Logging-Architecture.Draft.000.003.md#32-essential-infrastructure-diagnostics
[supervision]: ../../enterprise-architecture/design/offline-design/DRP-Kybernetes-Reference-Architecture.Draft.000.005.md#5-essential-service-supervision
[praxis]: ../../enterprise-architecture/governance/software-development-praxis.md
[guide]: ../implementation/Harmonia-Implementation-Guide-Philosophy.md
[themis-api]: ../../themis/themis-api/pom.xml
[themis-core]: ../../themis/themis-core/pom.xml
[axioms]: ../../enterprise-architecture/governance/architectural-axioms.md
[security]: ../../enterprise-architecture/continuum/motivation/principle/architectural-axiom/5de2ae2c3b794c2d9f3a14efd51d564f.md
[guardrails]: ../../AGENTS.md#invariant-6-default-deny-security-governance-themis
[privacy]: ../../enterprise-architecture/continuum/strategy/capability/feature/59773e0223744e3e8f90facd34b30d26.md
[receipt]: ../../enterprise-architecture/continuum/strategy/capability/feature/2c0ab4695b74432db374a53ba467ebe9.md
[receipt-distinction]: ../../enterprise-architecture/continuum/strategy/capability/feature/de02ea131665454f9bad1775e4911864.md
[backpressure]: ../../enterprise-architecture/continuum/strategy/capability/feature/c344747794f946aea0a7411e0b93623f.md
[failure]: ../../enterprise-architecture/continuum/strategy/capability/feature/3029e82e7f974441b767bbad4ecc32c6.md
[recovery]: ../../enterprise-architecture/continuum/strategy/capability/feature/5186955c069e43f08df37f35bdcf2069.md
