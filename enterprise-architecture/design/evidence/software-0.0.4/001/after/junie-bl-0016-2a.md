<!-- Copyright (c) 2026 Mark Hunter. SPDX-License-Identifier: GPL-3.0-or-later -->

# Junie implementation Task · BL-0016 Increment 2A · Calliope only

**Unissued.** Begin only after the Solution Architect explicitly approves the choices below
and issues this Task. Preserve the [original proposal](../../../1.1.50/001/after/proposed-junie-2a.md).

## Base and authority

Use `fhirfactory/harmonia`, branch `feature/BL-0016-Mechane-Foundation`, commit
`7b5073e505461dc4eb7ab3a1b560ed18fd5da037`. This is also the accepted Increment 1 candidate
(**ACCEPT WITH QUALIFICATIONS**, [software HCRL DR-1](../../../../review/software-0.0.4/hcrl-software-0.0.4-001.pending.md#dr-1)).
Verify the base and working changes at entry. Preserve Increment 1, pending review edits,
evidence, progress records and unrelated work. Stop for conflicting changes or base drift.

Apply [registered Architecture 1.1.50/001](../../../../register/1.1.50/hcrl-1.1.50-001.complete.md)
DR-1, DR-6.02 and DR-9, [BL-0016 000.004](../../../../../backlog/BacklogItem-0016-Mechane-Foundation.v000.004.md),
[Design Note 000.002](../../../../../implementation/bl-0016-increment-2-design-note.v000.002.md)
2A sections and [Calliope Test Plan 000.002](../../../../../testing/plans/calliope-test-plan.v000.002.md).

## Engineering choices for explicit approval at issuance

The [open 2A choices](../../../../../implementation/bl-0016-increment-2-design-note.v000.002.md#remaining-engineering-decisions)
are proposed as follows.

- Place the wrapper and checked exception in `net.fhirfactory.harmonia.concurrent`.
  Place all 2A values and configuration in `net.fhirfactory.harmonia.model.operations`.
- Use the public utility and value signatures below. For heartbeat data require
  `minWaitForNext >= 0` and `maxWaitForNext > 0`, with no relative ordering.
  Use `HeartbeatIdentifier(Topic heartbeatTopic, UUID activityIdentifier)` with a required Topic
  and absent UUID for component scope. For activity scope use the activity UUID projection only.
  Expose a mutable `Heartbeat` with identifier and duration construction, typed data access
  under the owner's wrapper and a detached immutable `HeartbeatSnapshot` via `snapshot()`.
  Delegate accessor naming to Junie. Exclude both secrets from snapshots and rendering.

## Implementation

1. Implement JDK-only `ProtectedResource<T>` constructed with T and an optional default Duration
   (1,000 ms otherwise). Provide `<R> R read(Function<T,R>)`, `void update(Consumer<T>)`,
   `void replace(T)` and `T getAndReplace(T)`, each also with a trailing Duration override.
   All eight independently propagate checked `ProtectedResourceTimeoutException` and
   `InterruptedException`. Follow the Note for validation, interruptible timed acquisition,
   ownership transfer, alias safety and finally-unlock. No suspension or external waits in callbacks.
2. Implement public record `OperationalState(OperationalStatusEnum status, String operationalStatusReason, String operationalStatusDescription)`
   with mandatory status, independently optional strings and a status-only constructor.
   Preserve exactly UNKNOWN, INITIALISING, OPERATIONAL, DEGRADED, FAILED, STOPPING and STOPPED.
   Provide empty, concrete, extensible public `ConfigurationObject` with public no-arg construction.
3. Implement only the generic [§8.1 heartbeat data](../../../1.1.50/001/before/assignment.md#81-heartbeat-data-and-semantics)
   behind ProtectedResource. Preserve the three Instant fields lastHeartbeat, challengeIssued and
   lastAssessment, both Durations, challenge and response Strings, HeartbeatStatusEnum status
   and boolean awaitingResponse. Start UNKNOWN with no pending response or times. VALID,
   INVALID and EXPIRED are completed assessments. Preserve the last valid time on invalidity
   or expiry. Keep pending independent of status. Snapshot only identifier, durations, times,
   status and pending flag.

Keep Calliope runtime-independent and native/core packages unchanged. No CDI, realised component,
scheduler, watchdog, correlation engine, provider, service, transport, loader or deployment work.
Apply the [Implementation Guide](../../../../../implementation/Harmonia-Implementation-Guide-Philosophy.md)
including semantic JavaDoc for ownership, failures and interruption, adverse tests and the 500-line rule.

## Verification, evidence and stop

- During development use Java 21, focused Calliope and affected consumer checks, and full reactor
  compilation where appropriate. Run all 34 vectors (26 PR, 4 OS, 2 CO, 2 HB) under the plan's
  bounded harness. Inspect dependency tree, signatures, bytecode and packaged classes.
  Avoid repeated unrelated live suites.
- Before formal submission apply [DR-8](../../../../review/software-0.0.4/hcrl-software-0.0.4-001.pending.md#dr-8)
  and all applicable integrated gates. Run bounded `mvn -B -ntp clean verify` on the exact candidate,
  including live integration suites, solution regression and applicable architecture and Guide checks.
  Compare existing core, native model and affected consumers with the preserved baseline.
  Retain composed runtime and Paradeigma obligations at their System gates.
- Under [Software Development Praxis](../../../../../governance/software-development-praxis.md)
  use `enterprise-architecture/design/evidence/software-0.0.4/001/`. Preserve actual issuance in
  `before/ai-agent-tasks/`, Report in `after/ai-agent-reports/` and results under `after/`.
  Use attributable events and UTC prefixes, preserving unavailable times explicitly.
  Map AC-6 value coverage, AC-11 and vector IDs to exact sources, effective configuration,
  commands, environment, observed results, skips, gaps and conformance in evidence and pending HCRL.
  Escalate missing authority or verification. Distinguish FAIL, TIMEOUT, STALLED and UNRESOLVED.
- Return the 2A candidate for review and stop before 2B. No self-acceptance, release,
  publication, deployment, Git transition or Kleio/predecessor resolution.
