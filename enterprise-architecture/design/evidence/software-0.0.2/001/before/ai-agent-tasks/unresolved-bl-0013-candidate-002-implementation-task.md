Task-Issued-At: UNRESOLVED

Known time context: 2026-12-13 17:38 local was supplied with the assignment; timezone/offset and seconds were unavailable. This is not treated as the attributable system instruction-entry timestamp.

Event source: The original instruction-entry timestamp was not exposed in attributable system evidence. Preserve the unresolved event and filename prefix for Solution Architect treatment before closure; do not infer a replacement time.

<!-- Copyright (c) 2026 Mark Hunter. SPDX-License-Identifier: GPL-3.0-or-later -->

# Junie Assignment — BL-0013 Candidate 002

**Issuer** · User instruction entering this interaction; the issuer's role is not stated in the operative message.  
**Repository** · `fhirfactory/harmonia`.  
**Branch** · `feature/BL-0013-kybernetes-control-plane-initial-implementation`.  
**Software target** · `software-0.0.2`, HCRL iteration `001`; Candidate 001 retained as incomplete foundation.  
**Architecture authority** · Accepted `1.1.42`; no architecture change authorised.  
**Backlog** · BL-0013 revision `000.004`.  
**Test Plan** · Kybernetes Test Plan revision `000.003`, explicitly selected for this assignment in the Candidate 001 Task.  
**Reviewed authority** · HCRL `software-0.0.2/001`, DR-1 through DR-6 accepted as recorded there.  
**Independent review** · `20261213T052729Z-bl-0013-candidate-001-independent-review.md`.  
**Candidate standing** · Corrective implementation and verification only. No acceptance, iteration advance, release transition, staging, commit, tag, merge or push.

## Task authority and source selection

This task follows the accepted DR-1 through DR-6 in `enterprise-architecture/design/review/software-0.0.2/hcrl-software-0.0.2-001.pending.md`. Candidate 001 remains an incomplete engineering foundation. Preserve its useful XML/revision persistence, Synkrisis, PostgreSQL, disposable cache, Agent enforcement and Themis contracts. Correct the independent review findings and complete the accepted BL-0013 scope without changing Architecture `1.1.42` or expanding the software increment.

The exact work specification, Test Plan cases, accepted dispositions and independent review are repository-held sources linked above and in the applicable HCRL. Do not reinterpret authority from this task alone. Preserve the original unresolved issuance times and prefixes; do not reconstruct them.

## Operative assignment

The following is the operative user assignment, preserved verbatim from the submitted task description.

~~~~markdown
# Junie Assignment — BL-0013 Candidate 002

## 1. Authority and context

Continue implementation of **BL-0013 — Kybernetes Control Plane Initial Implementation**, producing **Candidate 002**.

Repository: `fhirfactory/harmonia`\
Branch: `feature/BL-0013-kybernetes-control-plane-initial-implementation`\
Software increment: `software-0.0.2`\
Architecture authority: `1.1.42`\
Backlog authority: `BL-0013 v000.004`\
Test Plan: `kybernetes-test-plan.v000.003`

Candidate 001 is retained as an incomplete engineering foundation.

The Solution Architect has reviewed the independent assessment and accepted DR-1 through DR-6 in:

`enterprise-architecture/design/review/software-0.0.2/hcrl-software-0.0.2-001.pending.md`

Read the complete independent review:

`enterprise-architecture/design/evidence/software-0.0.2/001/after/ai-agent-reports/20261213T052729Z-bl-0013-candidate-001-independent-review.md`

**The accepted HCRL dispositions and existing architecture are authoritative.**

Do not reinterpret requirements from this assignment alone.

## 2. Engineering objective

Complete BL-0013 to produce a verifiable, integrated Kybernetes Control Plane implementation.

Retain the useful Candidate 001 foundations, including:

- Operational-Target-State XML and revision persistence.
- Synkrisis reconciliation.
- PostgreSQL authoritative state.
- Disposable CentralEngine caches.
- Agent-side processing enforcement.
- Existing Themis integration contracts.

Correct the independent review findings without unnecessarily rebuilding working components.

You retain responsibility for implementation design, class organisation, threading, algorithms and engineering choices within the accepted architectural contracts.

## 3. Mandatory corrections

### 3.1 Processing permission and authoritative decisions

Correct the conditions under which an Agent can retain or regain permission after authoritative withdrawal.

A fresh `NO_GRANT`, known restriction, expired authority or superseding decision must prevent inappropriate continuation of work.

Demonstrate correct behaviour across:

- Concurrent and delayed responses.
- Replayed decisions.
- Same-epoch ordering.
- Observation and lease expiry.
- Network isolation and reconnection.
- Agent restart and re-registration.

Preserve the accepted, bounded continuation behaviour for genuinely isolated Agents.

### 3.2 Synkrisis evidence and operational readiness

Ensure that qualifying evidence is bound to the correct registered identity, capability and deployment scope.

Prevent stale, conflicting or out-of-scope observations from satisfying mandatory Operational-Target-State obligations.

Maintain the distinction between:

- Current-State.
- Operational-Target-State.
- Target satisfaction.
- Overall operational status.
- Processing permission.

A target match alone must not establish that Harmonia is `OPERATIONAL`.

Correct evidence freshness, concurrent authority changes, restart behaviour and prerequisite-sensitive ingress eligibility.

### 3.3 AC-7 — Essential-service supervision

Complete the supervision of Echo and Kybernetes as essential services.

Distinguish:

- Individual member failure.
- Degraded but functioning service.
- Confirmed logical service unavailability.
- Insufficient or contradictory evidence.

Integrate service assessment with operational status, processing control and recovery.

Use the existing service contracts and architectural responsibilities.

Do not introduce a new monitoring subsystem.

### 3.4 AC-8 — SYSTEM_HALT

Remove CentralEngine-loss quorum as the authoritative SYSTEM_HALT trigger.

Implement the accepted requirement:

**Confirmed loss of both members of the authoritative PostgreSQL HA pair causes SYSTEM_HALT.**

Ensure that:

- Evidence is independently qualified.
- One failed observer cannot establish pair loss.
- An available surviving database member is distinguished from complete pair loss.
- A former primary cannot continue acting as an authoritative writer after fencing.
- Halt propagation and host enforcement remain functional without PostgreSQL.
- Isolated hosts cease inappropriate work within their bounded authority.
- Unconfirmed recipients remain explicitly unknown.
- Essential diagnostic, control and recovery capabilities remain available.

Do not introduce an alternative durable authority or independent consensus framework.

### 3.5 Registration, lifecycle and recovery

Correct registration expiry, replacement and re-registration behaviour.

Ensure:

- Expired registrations cannot be renewed through timing races.
- Old process identities cannot regain authority.
- Restart and complete control-plane outage are handled safely.
- Restrictions survive identity replacement until legitimately resolved.
- Recovery is based on current, qualified evidence.
- A later restriction cannot be cleared by verification of an earlier state.
- Normal operation resumes automatically when the accepted recovery conditions are satisfied.

Manual reassessment may initiate verification but must not bypass recovery requirements.

### 3.6 Themis integration

Complete the required integration with the existing Themis services.

Demonstrate:

- Actual identity and Passport verification.
- Appropriate separation between Agent and administrative privileges.
- Authorised bootstrap and recovery operations.
- Correct reaction to authoritative Themis integrity failure.
- Revocation and restoration semantics.
- Enforcement at the appropriate operational boundaries.

The accepted DR-5 engineering choices remain conditional on conformance and verification.

Do not extend Themis privileges or redefine its authority.

## 4. Cross-cutting integration

### Echo Logging

Integrate the established Echo logging facilities throughout Kybernetes.

Provide meaningful diagnostics for lifecycle transitions, failures, rejected operations, lost authority and recovery.

Preserve the independent Local-Logger path for bootstrap and essential-service failure.

Do not silently swallow operationally significant exceptions.

Avoid logging credentials, sensitive payloads or unsafe exception content.

### Metrics and operational visibility

Expose meaningful operational metrics, including service health, evidence freshness, restrictions, failed decisions and recovery progress.

Use the established metrics architecture.

JMX integration is appropriate where it supports the runtime design, but this assignment does not create a separate JMX mandate.

### Kleio Audit

Respect existing audit obligations for significant governed actions, including target activation, rollback, control changes and recovery where required by policy.

Do not make routine heartbeats or invalidation notifications into AuditEvents without justification.

Do not implement Kleio prematurely or create a competing audit repository.

Preserve applicable predecessor qualifications.

### CDI and lifecycle

Ensure the chosen runtime provides correct dependency management, resource ownership, startup, shutdown and recovery.

Use Jakarta CDI/container facilities where appropriate.

A standalone runtime is acceptable where consistent with the architecture.

Avoid building unnecessary framework infrastructure.

### Documentation

Document component responsibilities, wire contracts, XML configuration, authority assumptions, deployment, failure handling and operational recovery.

Correct inconsistencies between Javadoc and implemented behaviour.

Resolve the existing class-length convention issue through cohesive engineering decomposition or a justified exception.

## 5. Complete the operational deliverables

Provide a reproducible executable deployment supporting:

- Two independent active CentralEngine processes.
- Multiple independent Agent processes.
- Secure Java CP-Mesh participation.
- HTTP CP-Mesh participation, including a representative Python participant.
- Themis-governed OAM operations.
- Operational metrics and scoped management queries.
- Evidence of actual host-side permission enforcement.

Demonstrate equivalent applicable contracts across the Java and HTTP participant interfaces.

Ensure the deployment can be started, exercised, stopped and cleaned up reproducibly.

The architecture does not mandate a particular `main()` implementation.

## 6. Testing and verification

Use the accepted Kybernetes Test Plan as the verification authority.

Complete the applicable cases and explicitly report each result.

In particular, demonstrate:

1. Actual host processing stops following permission withdrawal.
2. Concurrent responses cannot restore superseded authority.
3. Synkrisis rejects stale, conflicting and incorrectly scoped evidence.
4. PostgreSQL HA failover preserves authoritative writer semantics.
5. Confirmed PostgreSQL pair loss produces database-independent SYSTEM_HALT enforcement.
6. A functioning database survivor does not cause an inappropriate global halt.
7. Essential-service degradation, loss and recovery are correctly distinguished.
8. Agent expiry, restart, re-registration and rejoin preserve restrictions.
9. Themis authorisation and revocation operate with real integrated services.
10. Echo logging and applicable audit obligations are exercised.
11. Java and Python participants operate against the deployed interfaces.
12. Operational restoration requires current, trustworthy evidence.

Use genuine independent processes and live infrastructure wherever required by the Test Plan.

Test doubles may supplement, but must not replace, required live evidence.

Include relevant predecessor integration and System Test obligations identified in the independent review.

Run the supported JDK 21 regression and integration suites.

Preserve exact results, environmental assumptions, failures and unresolved limitations.

**Do not report a test as passed merely because related unit tests exist.**

## 7. Candidate 002 records

Follow `AGENTS.md` and the applicable Software Development and Review Praxis.

Produce the required Task, engineering Report, candidate patch, verification evidence and pending-HCRL updates.

Maintain clear traceability between:

- The seven principal independent-review findings.
- AC-1 through AC-15.
- DR-1 through DR-6.
- The accepted Test Plan cases.
- Actual implementation and verification evidence.

Preserve Candidate 001 and the independent review as historical evidence.

Do not reconstruct unresolved Task timestamps.

## 8. Scope boundaries

Do not:

- Change accepted architecture `1.1.42`.
- Expand BL-0013 beyond the accepted software increment.
- Implement automated Pub/Sub-derived Operational-Target-State.
- Implement the deferred `software-0.0.5` topology map.
- Transfer responsibilities from Themis, Echo, Kleio, Petasos or Ponos into Kybernetes.
- Treat Candidate 002 as automatically accepted.
- Stage, commit, tag, merge or push without explicit Solution Architect authorisation.

Where a genuine architectural conflict is discovered, report the conflict and the options rather than silently changing the contract.

## 9. Completion criteria

Candidate 002 is ready for independent review when:

- All required BL-0013 capabilities are implemented.
- Confirmed Candidate 001 nonconformances are corrected.
- Required integration and System verification has been executed.
- Outstanding limitations are explicitly reported.
- Evidence is traceable to the accepted requirements and Test Plan.
- The existing implementation and governance history are preserved.

Report the completed candidate to the Solution Architect.

**Do not declare software acceptance or perform a Git release transition.**

---

**Engineering direction:** Preserve the sound foundations of Candidate 001. Correct the identified defects, complete the missing operational capabilities and produce convincing evidence that Kybernetes safely governs real distributed processing.

Implementation details remain your responsibility.
~~~~

## Execution directive

The user explicitly adopted the immediately preceding implementation plan as the source of truth and directed execution step-by-step: preserve its touchpoints and approach, reuse its findings, do not remap the repository, do not create a competing plan, and continue on the same plan when a local blocker is found. The plan’s concrete scope includes Agent permission ordering/rebind, Synkrisis evidence scoping, readiness and ingress prerequisites, PostgreSQL HA pair-loss qualification and database-independent protected halt, service assessment, Themis/Echo/metrics integration, runnable deployment, Python HTTP participation, test evidence and Candidate 002 records. Its exclusions are the assignment’s exclusions above. This directive supplies no architecture change, release transition or Git operation authority.

## Provenance note

This formal Task was recorded after implementation activity began. The original instruction-entry time remains unresolved; the supplied local time is preserved only at its supplied precision and is not used as a substitute. The Implementation Report must identify the actual activity and resulting working-tree correspondence without claiming that the Task existed before the first edits.