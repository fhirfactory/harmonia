<!-- Copyright (c) 2026 Mark Hunter. SPDX-License-Identifier: GPL-3.0-or-later -->

# Solution-wide temporal constraints and timeout governance

**DRP 2 · Draft 000.001 · 20 December 2026 · Codex for Mark Hunter, Solution Architect**

Proposed against Architecture 1.1.45. [Decision record](../review/1.1.46/hcrl-1.1.46-001.pending.md#dr-4).
No production durations, new service or operational change are authorised here.

## 1. Feature realisation

### 1.1 Existing scope

Digital Interoperability and Service Interaction already owns
[Timeout and Retry Discipline](../../continuum/strategy/capability/feature/f06a153cf7624c2c99a304a9591da7fb.md),
[ConfigurableBoundaryTimeouts](../../continuum/strategy/capability/feature/6e5b676107c3463c93973dea550d2ab9.md)
and [DeterminateTimedOutcome](../../continuum/strategy/capability/feature/672cafd49d114060977b1680658e0fad.md).
Governed Information Custody supplies [UnknownProviderOutcomeReported](../../continuum/strategy/capability/feature/023c9f0870a147f79bdc13c2b59a6508.md).
Together these support [accountable digital service handoff](../../continuum/strategy/capability/feature/c9a1862a4b0d47baaaad51563b4775ff.md).
Extend their application through a common constraint on all participating
components, including internal and non-Java participants. Avoid a second timing
capability or a central timer service.

### 1.2 Proposed requirements

1. Every applicable timeout SHALL have an explicit, finite, validated effective
   value at activation and at use. Configurability never makes it optional.
2. Every waiting boundary SHALL specify what it waits for, when its clock starts,
   how it stops, the observable effect of expiry and who owns outstanding work.
3. Participants SHALL demonstrate compatibility of composed limits under delay,
   failure, load and recovery, including hidden library waits and retries.
4. Expired evidence SHALL confer no continuing authority. An expired wait
   establishes only that the required observation was unavailable in time.

### 1.3 Motivation

AX-10 assumes distribution, load and failure. AX-11 requires responsive access.
AX-14 separates elapsed time, freshness and business time. AX-15 and
[REQ-FND-004](../../continuum/motivation/requirement/fc732b64fc564127b73174e28d9ccce8.md)
require explicit indeterminacy when the effect is unknown. AX-07 protects current
authority and AX-18 preserves ownership. AX-17 keeps unapproved numbers open.
[User responsiveness](../../continuum/motivation/requirement/non-functional-requirement/0f07f89a3a854bfdac4d4fc423feefca.md)
has unresolved thresholds. The [sub-second ingestion goal](../../continuum/motivation/goal/d43c345839e548589e2b6aa677022f8b.md)
is a performance objective for its own path, not a universal RPC timeout.

## 2. Proposal

Adopt one rule for specifying, composing, validating and enforcing time limits.
Keep values with the owners of the existing contracts. Require the integrated
release and deployment to resolve them into an inspectable inventory before
authorising the affected function. Preserve stronger protocol, safety and
availability constraints. Resolve incompatible requirements before activation.

## 3. Design context

Today Themis bounds disconnected adjudication by the last valid authorised
heartbeat. Kybernetes independently bounds permission. Echo distinguishes
normal application receipt from shutdown grace. Kleio requires bounded durable
confirmation. A shared numeric timeout would conflate four distinct effects.
A socket timeout alone leaves queue residence, repeated reads, storage, retry
and cleanup uncovered. See [source observations](../evidence/1.1.46/001/after/inspection.md).

## 4. Architectural definition

### 4.1 Ownership and effective values

| Owner | Required decision |
| --- | --- |
| Solution Architect and architecture governance | Define cross-component invariants, explicit exceptions, mandatory upper/lower bounds where architectural, and conflicts between owners. |
| Interaction or protocol owner with producer and provider | Define acknowledged milestone, total deadline where applicable, permissible repeats, endpoint compatibility, progress obligations, terminal results and reconciliation owner. |
| Subsystem owner | Account for every internal and external wait. Supply names, scope, units, supported ranges, resolution, constraints, safe outcomes and explicit fixed or configurable values. Include driver, middleware and upstream dependencies. |
| Deployment owner | Supply required environment values, peer bindings, clock quality, process termination allowance and topology assumptions. Prove actual negotiated and library settings match the release contract. |
| Integrated release engineering | Reconcile both ends, attest the effective values and constraints per supported profile, test the boundaries and preserve the inventory with exact software and configuration evidence. |
| Runtime owner at each consuming boundary | Validate loaded and negotiated settings, enforce remaining limits and report effective revision, scope, cause and safe outcome. Kybernetes evaluates readiness and operational effects within its existing authority. |

For each applicable parameter retain a stable semantic name, owner and peers,
operation, stage, reference event, unit and precision, clock, numeric effective
value and provenance, allowed bounds, dependencies, expiry behaviour, retry
and recovery route, lifecycle applicability and version. One semantic value
has one owner. Map existing property names to it and derive dependent values
explicitly. Record both inputs and evaluated numbers. Repeated settings with
different meanings remain separate even when numerically equal.

An approved fixed value or explicit versioned release default can supply the
value only where the contract permits it and the resolved number is visible.
A deployment-required setting has no implicit fallback. Reject missing,
ambiguous, non-finite, negative, overflowing or silently truncated durations,
unbounded sentinels and inherited unknown defaults. Positive durations must
remain positive after conversion. A named immediate action may explicitly use
zero only where the contract defines immediate behaviour and the runtime
cannot interpret zero as infinite. Zero retries is a count. Inapplicability
requires a documented reason and proof that the path cannot wait on that
condition. An unmeasured applicable wait cannot be marked inapplicable.

### 4.2 Catalogue and expiry consequences

Each comma-separated stage below needs an effective limit wherever used.
Document any common budget and how a stage is bounded by it. This catalogue
defines coverage, without prescribing configuration keys.

| Boundary and owner | Timed stages | Consequence at expiry |
| --- | --- | --- |
| Caller and provider | Overall request, queue/admission, dispatch, acceptance, processing, response and cancellation settlement | Stop waiting/admitting at the bound. Report known non-execution only with proof, otherwise preserve uncertainty after possible effect. |
| Transport and protocol adapter | Resolution, pool acquisition, connection, TLS/authentication, send, first response, inter-read idle, total body/frame, application ACK, session idle and lifetime | Bound or isolate the affected exchange, release resources safely and apply protocol error/reconnect rules. Progress cannot keep resetting the total limit. |
| Persistence and messaging owner | Acquisition, lock, statement, transaction, commit confirmation, replication where required, redelivery and acknowledgement | Roll back only where safe. Reconcile ambiguous commit or handoff at the authority. No blind write or new identity. |
| Agent, broker or worker | Batch residence, flush, queue backpressure observation, task acceptance, lease renewal, execution supervision and cancellation | Preserve accepted-work custody. Expired capability blocks new effects. Follow the owning task policy for escalation. Never infer successful delivery. |
| Themis | Heartbeat interval/maximum age, permitted clock skew, request age, Passport validity, revocation freshness, refresh and management request | Withhold affected adjudication at the earliest invalidation. Preserve denial versus unavailable authority. No renewal by retry or reconnect. |
| Kybernetes | Registration, heartbeat, polling, observation age, reporting, detection and probe windows, authority and processing leases, control delivery and acknowledgement | Discard stale observations. Enforce local hold on loss of effective permission. Reassess at the competent authority. One silence never proves global loss or SYSTEM_HALT. |
| Recovery owner | Startup grace, readiness check, recovery attempt, evidence age, stability interval where required, reassessment, failover, rejoin and reconciliation escalation | Keep affected service withheld, preserve pending causes and escalate unresolved work. No automatic release on elapsed time. |
| Lifecycle owner | Stop admission, drain, outstanding ACK, worker termination, deregistration, resource close and outer termination | Report unconfirmed obligations and transfer or preserve recovery responsibility. Distinguish forced termination and orderly completion. |

Include retry count, interval, backoff cap, maximum jitter, total retry horizon,
reconciliation attempt limit and escalation age. State missed-observation count,
clock uncertainty and scheduling margin wherever used. Values must be explicit
even if the subsystem does not expose a user-editable setting.

### 4.3 Composition and clocks

* Start a bounded request at its first governed acceptance for processing,
  including local queueing. Bound any preceding admission wait separately and
  include it in the caller's end-to-end limit starting at invocation. State
  exactly which milestone ends each wait. A receipt, responsibility transfer,
  durable commit and end-to-end completion can have different owners.
* Use monotonic elapsed time locally. At every blocking step enforce the lesser
  of the stage limit and remaining parent budget after required return and
  cleanup reserves. If no usable time remains, do not initiate the next attempt.
  Account for serial sums, parallel critical paths, failover and nested retries.
  Provide one accountable retry owner per effect. Cap total work as well as time.
* Across hosts carry protected correlation and a conservative remaining budget
  or equivalent enforceable deadline. Deduct queueing and transit, with bounded
  clock uncertainty where absolute times are compared. A remote monotonic
  timestamp cannot be compared locally. Never reset the budget per hop. Bound
  a remote effect separately if the caller's cancellation cannot reach it.
* Bind freshness to the authoritative observation, identity, epoch and applicable
  revision. Use trusted instants for durable chronology and owner-defined
  validity. Reject future evidence outside permitted skew. Subtract uncertainty
  conservatively, never extend validity. Replayed, delayed or duplicate messages
  cannot refresh their own age. After restart reconstruct from trusted durable
  evidence or reacquire. A wall-clock rollback, suspend or lost time source
  cannot prolong a permission.
* For elapsed limits the valid interval ends **before** the deadline. At equality
  expire. Serialize the decision with settlement. A verified result accepted
  before expiry remains valid even if its waiter runs late. A later reply may
  resolve a pending outcome separately. Preserve any stricter externally defined
  boundary including its comparison rule.
* Internal waits require cancellation, bounded resource isolation or a bounded
  provider mechanism. A timed-out caller with an unbounded worker or connection
  accumulating behind it does not conform. Track later authoritative results
  even after caller cancellation.

### 4.4 Detection, authority and restoration

Budget the worst valid heartbeat or poll gap, including generation, tolerated
misses, transport, scheduling and clock error, strictly inside the accepted
freshness window for intended continuity. If the environment cannot support it,
reject that continuity claim. Detection cadence plus probe duration and
notification delay must fit any promised detection deadline. Limit grants by
all applicable leases and immediately known restrictions. Validate producer
and consumer settings together. Preserve existing tighter subsystem bounds.

[Themis currency](../../continuum/strategy/capability/e01dc2cb39e94febac2f525ab54aca18.md)
permits established sufficient disconnected authority only within its existing
window. A new required decision after invalidation is withheld, including for
in-flight work. [Kybernetes](../../continuum/strategy/capability/ab05af1086b44ee3a866ff1beff76a5a.md)
retains its distinct permission, functional supervision and cause-specific
restoration rules. A fresh heartbeat establishes participation alone. A local
timeout cannot authorise [exceptional capture](DRP-Kleio-Governed-Operations-and-Exceptional-Mandatory-Audit-Capture.Draft.000.001.md).
If adopted, that evidence needs its own explicit maximum age and applicable
scope, checked again at use. DRP 2 stands independently if DRP 1 is declined.

After each failed recovery attempt retain causal identity, target, original
decision, evidence freshness and outstanding effects. Bound attempts and
reevaluation separately. Recheck freshness and concurrent restrictions through
clearance commit. Require fresh permission and observed resumption. Recovery
timeout or expired evidence leaves the relevant restriction in force.

### 4.5 Retries, reconciliation and shutdown

Distinguish a proven pre-dispatch failure, explicit rejection, pending accepted
work, uncertain effect and verified success. Retry only where the protocol and
current authority permit it. Use original operation identity and unchanged
assertion, bounded backoff and a fresh attempt identifier. If the action cannot
be safely repeated, obtain authoritative status or escalate. Exhausting retry
or reconciliation time ends that attempt and triggers accountable follow-up.
It never erases pending evidence or converts uncertainty to failure. Preserve
ownership across restarts. A newly scheduled recovery attempt has a separate
budget and cannot reopen the original caller wait.

Stop new admission at orderly shutdown. Cap each outstanding bounded wait by
the earlier of its own remaining limit and shared grace. Reserve time for
deregistration and resource release inside the outer process allowance. Avoid
multiplying grace by the number of workers. Preserve custody of already accepted
work and report unknowns safely. Forced termination carries no clean-drain
guarantee. Reconcile pending state on restart before relying on it.

### 4.6 Existing specialisations

* [LogServerAckDistinct](../../continuum/strategy/capability/feature/de02ea131665454f9bad1775e4911864.md)
  requires ordinary WARN/ERROR calls to await correlated application acceptance.
  Explicit attempt, supervision and retry timers govern continued waiting.
  There is no ordinary terminal caller timeout under this contract. A missed
  progress bound requires reporting and recovery while backpressure persists.
  Only orderly shutdown applies the explicit terminal grace. Preserve lower
  severity bounded admission and the separate database outcome.
* Kleio mandatory delivery awaits verified durable confirmation within one
  budget. No batching delay for mandatory work. Preserve per-occurrence outcomes
  under partial replies. Flush must fit the applicable residence budget. An
  expired wait with possible commit withholds dependent progression.
* [MLLP](../../continuum/strategy/course-of-action/implementation-guideline/267142b7a01a49c686458b9fc1c8d7b2.md)
  keeps configurable connection, I/O and applicable idle limits. Respect the
  negotiated ACK mode and downstream acceptance requirements. Never send AA
  after unconfirmed handoff. Apply AE where required by REC-001 and possible
  on the connection. Preserve duplicate reconciliation. Retain applicable
  [session constraints](../../continuum/strategy/course-of-action/implementation-guideline/886896239b2e40b0b3bda53e922a2ab6.md).
* Petasos retains accepted work and redelivery responsibility. Ponos supervises
  execution and checkpoints. Mneme cannot promote cached facts on Mnemosyne
  timeout. A technical expiry cannot change a clinical deadline, calendar rule,
  consent period, retention obligation or business outcome.

### 4.7 Activation and change

Validate at design, build/profile assembly, deployment, startup and each reload
or negotiation. Detect incompatible units, implicit defaults, rounding,
unreachable bounds, mixed revisions and retries hidden in libraries. Verify
effective settings at both endpoints, including the slowest supported failover
path. Where a dependency cannot enforce a required cap, constrain its use
externally or withhold the affected capability. Report safe diagnostics.

Apply a complete compatible revision atomically per participant. A rolling
transition must demonstrate old/new interoperability or coordinate a hold.
Reject invalid replacement. Continue the prior revision only while independently
valid and permitted. Otherwise withdraw affected readiness. Existing waits
retain the original ceiling and immediately observe stricter safety limits.
No renewal through reconfiguration. Preserve both revisions in evidence.

## 5. Explicitly not prescribed

No universal duration, common library, central configuration service, required
file format, mandatory hot reload or transport header. External protocol limits
and host termination policies are inputs. Developer test-run watchdogs under
AGENTS.md govern verification, outside runtime timing semantics.

## 6. Evidence and rationale

A synthetic interaction illustrates the check. All times here are milliseconds.
A caller permits 2,000 including 100 admission, two attempts of 700 each,
one backoff capped at 150 including jitter, 150 return and 200 cleanup.
Each attempt allows 100 connection, 100 send and 500 for the required reply.
The serial maximum is 2,000. If only 300 remain before retry, the 350 reserve
precludes it. A late verified commit goes to reconciliation. These figures
test arithmetic only. Applying this example to the sub-second ingestion path
would require a separate performance demonstration.

With a 1,000 heartbeat, one tolerated miss, 250 delivery and scheduling allowance
and 50 clock uncertainty, a 2,300 freshness limit leaves no margin and fails
the strict fit test. A 2,500 limit fits that calculation, subject to every
other lease and restriction. Neither value establishes service loss or creates
a production default. Effective deployment numbers require owner evidence.

## 7. Relationship to current architecture

Extend current explicit timing obligations to all applicable waits and require
cross-owner compatibility. Keep domain-specific deadlines, existing grant
bounds, control-state authority and established application ACK semantics.
A universal terminal timeout would contradict Echo. Local-only configuration
would leave silent incompatibilities across producers and consumers.

## 8. Conformance expectations

| Stimulus | Required witness |
| --- | --- |
| Missing/zero/infinite/overflow value, incompatible peer, rounded driver unit, invalid reload | Show resolved inventory and rejection before reliance. Show safe prior revision or withheld readiness. |
| Just before, exactly at and after expiry, late success, partial batch, slow stream, stalled worker | Record reference event, monotonic elapsed, remaining budget, milestone, resources released, explicit caller outcome and subsequent authority. |
| Nested retries, partition, competing writers, crash after commit, delayed ACK | Prove bounded total attempts, one authoritative effect or accountable uncertainty and restart-safe reconciliation. |
| Clock jump, stale or replayed evidence, revoked authority, missed heartbeat, rejoin | Observe actual host withholding and expiry. No local inference of global outage or automatic regrant. |
| Probe expires at clearance, concurrent cause, shutdown under load, forced exit | Verify persistent restriction, shared grace, unconfirmed callers, preserved responsibility and independently observed recovery. |

Use controlled clocks for deterministic limits and real distributed fault tests
for cancellation, saturation, Java/Python equivalence, persistence, failover
and shutdown. Retain correlation, scope, effective parameters, timing tolerance,
actual schedule and post-state without PHI. Tolerance qualifies measurement
precision only. Separate harness TIMEOUT or STALLED from application behaviour.
See [impact and test mapping](../evidence/1.1.46/001/after/inspection.md#impact).

## 9. Matters for review

Decide inventory ownership, mandatory validation, specialisation precedence and
migration at HCRL DR-4 and DR-5. Existing numeric settings are candidates for
measurement. No evidence here justifies product-wide numbers. A deployment with
unresolved applicable values cannot claim conformance.

## 10. Continuum update if accepted

* **10.1 Motivation.** Relate the common timing constraint to AX-10, AX-11,
  AX-15 and REQ-FND-004. No proposed change to those axioms.
* **10.2 Strategy.** Reuse the bounded outcome, protocol adaptation, persistence,
  authority currency and recovery capabilities in §§1 and 4.
* **10.3–10.4 Business.** Trace accountable handoff and deadline escalation
  without changing clinical schedules, work obligations or ownership.
* **10.5 Application information.** Relate effective limits, reference events,
  evidence age, operation identity and outcome to their owning contracts.
* **10.6–10.7 Behaviour and components.** Assign validation, expiry, supervision
  and reconciliation at existing boundaries. No new runtime component.
* **10.8–10.9 Cross-layer effects.** Trace producer/consumer dependencies and
  profile evidence. Leave external standards, data lifecycle, deployment
  topology and policy authority intact.

## 11. Review decision

Pending Solution Architect disposition in the linked HCRL.

## 12. Post-decision actions

None authorised.

## Appendix A — Design provenance

[Task](../evidence/1.1.46/001/before/ai-agent-tasks/UNRESOLVED-capture-and-timing.md).
The earlier offline Temporal and Location Boundaries discussion concerns
time-of-day and calendar applicability. It supplies no authority for runtime
timeout values.
