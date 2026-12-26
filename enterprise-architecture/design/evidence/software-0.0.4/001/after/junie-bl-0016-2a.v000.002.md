<!-- Copyright (c) 2026 Mark Hunter. SPDX-License-Identifier: GPL-3.0-or-later -->

# Junie implementation Task · BL-0016 Increment 2A · Calliope only

**Revision 000.002 · Unissued.** Await explicit Solution Architect issuance.
[Engineering decisions](../before/ai-agent-tasks/unresolved-bl-0016-2a-reconciliation.md) supersede
the options in the [previous Task](junie-bl-0016-2a.md). Preserve the [original proposal](../../../1.1.50/001/after/proposed-junie-2a.md).

## Base and authority

Use `fhirfactory/harmonia`, branch `feature/BL-0016-Mechane-Foundation`, commit
`7b5073e505461dc4eb7ab3a1b560ed18fd5da037`. This is also the accepted Increment 1 candidate
(**ACCEPT WITH QUALIFICATIONS**, [software HCRL DR-1](../../../../review/software-0.0.4/hcrl-software-0.0.4-001.pending.md#dr-1)).
Verify the base and working changes at entry. Preserve Increment 1, pending review edits,
evidence, progress records and unrelated work. Stop for conflicting changes or base drift.

Apply [registered Architecture 1.1.50/001](../../../../register/1.1.50/hcrl-1.1.50-001.complete.md)
DR-1, DR-6.02 and DR-9, [BL-0016 000.004](../../../../../backlog/BacklogItem-0016-Mechane-Foundation.v000.004.md),
[Design Note 000.003](../../../../../implementation/bl-0016-increment-2-design-note.v000.003.md)
2A sections and [Calliope Test Plan 000.003](../../../../../testing/plans/calliope-test-plan.v000.003.md).

## Confirmed allocation

Under `net.fhirfactory.harmonia` use these Calliope packages.

- `frameworks.concurrent` for ProtectedResource and ProtectedResourceTimeoutException.
- `model.operations` for OperationalState, OperationalStatusEnum, Heartbeat,
  HeartbeatStatusEnum and HeartbeatSnapshot.
- `model.configuration` for ConfigurationObject.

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
3. Implement only generic heartbeat data as specified in the Note. Start UNKNOWN with
   no pending response or recorded instants. Preserve lastHeartbeat on INVALID or EXPIRED.
   Keep pending independent of the prior result. Retain VALID for verified responses.
   Use Instant lastHeartbeat, challengeIssued and lastAssessment, Duration minWaitForNext
   and maxWaitForNext, String challenge and response, HeartbeatStatusEnum status and
   boolean awaitingResponse. Scheduling and correlation remain in 3B.

The owner supplies one mandatory opaque Topic as the heartbeat identifier for either
component or activity scope. Use it directly. No HeartbeatIdentifier, extra activity UUID,
RDN inspection or UUID conversion. Preserve Topic identity and matching semantics.
Both cycle bounds are required. Enforce `0 ≤ minWaitForNext ≤ maxWaitForNext` and
`maxWaitForNext > 0` on construction and any change. Preserve a valid pair on rejection.
The owner protects mutable Heartbeat externally with ProtectedResource. No internal lock.
Create a detached immutable HeartbeatSnapshot under that protection with only the Topic,
both durations, all three timestamps, status and awaitingResponse. Exclude challenge
and response from snapshots and all diagnostics, including generated string rendering.

Keep Calliope runtime-independent and native/core packages unchanged. No identifier migration, codec, CDI, realised component,
scheduler, watchdog, correlation engine, provider, service, transport, loader or deployment work.
Apply the [Implementation Guide](../../../../../implementation/Harmonia-Implementation-Guide-Philosophy.md)
including semantic JavaDoc for ownership, failures and interruption, adverse tests and the 500-line rule.

## Verification, evidence and stop

- During development use Java 21, focused Calliope and affected consumer checks, and full reactor
  compilation where appropriate. Run all 45 active 2A vectors (26 PR, 4 OS, 2 CO, 13 HB) under the plan's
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
