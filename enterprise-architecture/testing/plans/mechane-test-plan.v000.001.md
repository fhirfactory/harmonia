<!-- Copyright (c) 2026 Mark Hunter. SPDX-License-Identifier: GPL-3.0-or-later -->

# Mechane Test Plan · BL-0016

Revision 000.001 · Aligned with Architecture 1.1.50/001 · all cases planned and unexecuted.
[Backlog](../../backlog/BacklogItem-0016-Mechane-Foundation.v000.004.md) ·
[Design and open choices](../../implementation/bl-0016-increment-2-design-note.v000.002.md) ·
[Inherited vectors and harness](calliope-test-plan.v000.002.md) ·
[System obligations](system-test-plan.md#integrated-paradeigma-gate).

Use synthetic inputs, bounded barriers, independent evidence of actual effects,
injected clocks for boundary tests and real providers for binding assertions.
U = Unit, I = Integration, S = System. Use the inherited integrated checks and
per-execution evidence rules. Set reviewed deadlines before each deployed run.
Record every missing prerequisite and every failed or uncertain assertion.
Conditional design oracles need disposition before execution.

## 2B · AC-4–6,10–11 · DR-1–4

Run every inherited SC vector in Foundation, including both dependent CDI cases.
Use a real contextual collaborator through a proxy where compatible.

| Case | Level | Stimulus → required observation |
| --- | --- | --- |
| MECHANE-LIFE-0001 | I | Race explicit initialisers against blocked callback, recurse and repeat after CDI creation → one set of hooks, no early success, injected context retained, one destruction. |
| MECHANE-LIFE-0002 | I | Return empty string from each specialised hook in separate runs → failure, primary retained, cleanup attempted once. Timeout terminal publication → admission stays closed and last snapshot marked unreliable. |
| MECHANE-LIFE-0003 | I | Fail parent after second child, then try parent-first shutdown with live child → explicit child-first unwind or failed cleanup with consistent inverses, no silent cascade or restart. |
| MECHANE-LIFE-0004 | U | Read identity before establishment, supply incomplete versioned Role, recurse on update and use incompatible token → reject each, no duplicate hook or leaked configuration. |

## 3A · AC-7–8,10–16 · DR-2–5,9

| Case | Level | Stimulus → required observation |
| --- | --- | --- |
| MECHANE-PLANT-0001 | I | Deploy real WildFly/Camel package with two Workshops, sibling Ergon and Worker and lazy context → one plant, CDI container, CamelContext and solution/site/platform tuple per JVM. Count callbacks, check parent, segment, route owner, self-host and individual registrations including providers. No bootstrap grants. |
| MECHANE-PLANT-0002 | I | Compile both ancestor consumers and navigate zero, multiple and shared function/service/interface references → unique definitions outside containment. Exercise independent publication and subscription, exact duplicate rejection and overlapping versioned masks. |
| MECHANE-REG-0001 | I | Race same-Concept replicas and version variants with removal → immutable coherent membership, exact resource identities and no cross-writes. Pause manager → direct capture continues. Late former incarnation cannot restore eligibility or remove successor. |
| MECHANE-REG-0002 | I | Re-register the same live object → new control generation, identical canonical reference, UUID and equality. Reject obsolete control, preserve restrictions. Restart → fresh reference and UUID. |
| MECHANE-CFG-0001 | I | Boot conflicting sibling defaults then missing required segment → isolated typed values on valid run, invalid branch cannot start. Race authorised revision with stale, denied and post-close proposals → confirm only authorised effective change and actual behaviour. Lose publication after apply → discrepancy held without replay. |
| MECHANE-BIND-0001 | I | Use real Themis with two actor PEPs, valid, absent, invalid and expired signed authority → only permitted actor admitted, expiry holds even in healthy plant. Verify per-origin mandatory Kleio capture over weaker defaults and explicit parameters, observe unavailable capture handling. |
| MECHANE-BIND-0002 | I | Delay Echo ACK, fill asynchronous queue, lose reply and retry → backpressure, no downgrade, correct origin, sync completion only on correlated acceptance, separate durable result. Shutdown grace expiry unconfirmed. Exercise unsafe diagnostics and verify suppression at every boundary. |

## 3B · AC-6,11,15,17 · DR-6

| Case | Level | Stimulus → required observation |
| --- | --- | --- |
| MECHANE-EXEC-0001 | I | Saturate functional capacity and stall reporting for three periods → main and watchdog run within approved budgets. Cancel transient work and throw in persistent work → distinct terminal outcomes, no active residue. Unresponsive work remains visible with escalation, never inferred progress. |
| MECHANE-WATCH-0001 | I | Block immediate assessment → INITIALISING. Drive healthy, degraded, thrown, timeout and recovery cases → policy-specific state, no overlap, fixed delay from completion. If enabled change interval. Stop during assessment → no late write. |
| MECHANE-HEART-0001 | U | Drive component and short-lived activity independently. Valid at deadline minus one tick, duplicate, wrong challenge, correlated wrong answer, equality and later response → only current timely validity changes lastHeartbeat. Under proposed equality expiry one assessment wins each timeout race. Next issue waits minimum from assessment. |
| MECHANE-HEART-0002 | I | Authorised separate responder has no initiator record. Reject unauthorised response, old cycle during newer request, callback after same-key restart and after shutdown. Check fresh challenge, safe snapshots, schedule cancellation and unchanged grants. |

<a id="activity"></a>
### Component-managed activities · AC-17 · DR-6.01–6.03

Planned and unexecuted. Exercise the [protected methods](../../implementation/bl-0016-increment-2-design-note.v000.002.md#activity)
through a concrete component. Use deterministic interleavings, bounded joins,
test-controlled clocks and an independent observation journal. Record chosen
semantics before assessing conditional outcomes. Missing decisions leave those
assertions unresolved. Do not use sleeps to establish ordering.

| Case | Level | Stimulus → required observation |
| --- | --- | --- |
| MECHANE-ACT-0001 | U | Register and start two executions of one process. Verify immutable two-entry Topics, ordered process name and distinct UUID values, canonical round-trip and no extra identity class. Reject malformed, duplicate, foreign and stale IDs without changing the original. |
| MECHANE-ACT-0002 | I | Exercise each pause overload and end. Observe owner, exact Topic, timed or event cause, blocking detail, start and deadline or safe event, then running and terminal removal. Retained snapshots stay immutable. Pause the observer and verify permitted local execution still progresses without a Kybernetes resume command. |
| MECHANE-ACT-0003 | I | In actual managed WildFly execution pause inside a nested method with live locals and an entry counter. Exercise all overloads. Verify one entry, same local object, next statement once, original return path and finally once. Record actual virtual-thread use, versions, injected contextual identity, authority expiry, cleanup and supervision under load. Unsupported binding stays unresolved. |
| MECHANE-ACT-0004 | U | Drive relative and absolute deadlines just before, at and after expiry with early wakes and wall-clock shifts. No early continuation under selected clock policy. Verify chosen zero, past, negative and overflow outcomes without accidental indefinite waits. |
| MECHANE-ACT-0005 | I | Compare both timed overloads using a single logical slot. True excludes a competitor during suspension. False lets it acquire the slot. Hold the competitor through expiry and prove no continuation until reacquisition. Both preserve the original flow and leave signalling and supervision available. Repeat slot-release check for event default false. |
| MECHANE-ACT-0006 | I | Inspect pause and external wait paths including hooks and ProtectedResource callbacks. Verify release before waiting with a competing writer and retained local snapshot. Reject unsafe paths by review or guard before waiting. No hanging negative test. |
| MECHANE-ACT-0007 | I | Without broker or routes, signal before registration with condition false → no later wake credit. Interleave signal with condition check, enrolment and parking, then signal after parking. No missed eligible wake. Wrong Topic, other plant and spurious wakes cannot satisfy the condition. |
| MECHANE-ACT-0008 | I | Register multiple waiters across components in one plant. Race two signals on the exact Topic → all current waiters wake, repeats may coalesce, no duplicate continuation. Clear condition before resumption → recheck and wait again until satisfied. No signal retained for a later waiter. |
| MECHANE-ACT-0009 | I | Race signal or deadline with interrupt, end and component shutdown. Observe one outcome, bounded cleanup, no stale waiter or late resume after closure. Start fresh execution of same process and replay old wake. Confirm no cross-execution effect or inherited grant. |
| MECHANE-ACT-0010 | I | Terminate while a woken non-blocking activity awaits slot reacquisition → cancel without functional continuation, remove waiter, no slot leak on a late grant. |
| MECHANE-ACT-0011 | I | Signal an exact event in plant A with a same-name waiter in B and prefix and differently qualified waiters in A → only exact A waiters wake. Recreate the registration and verify no queued notification. |

## 3C · AC-9,11,15,18 · DR-7–8

| Case | Level | Stimulus → required observation |
| --- | --- | --- |
| MECHANE-MET-0001 | I | Bind default, specialised, replica and agent sets → sole broker ownership, independent direct capture, no recursion. Verify both border directions, processing and external operations with known outcome, timestamps, elapsed duration, byte sizes and unknowns. No extra serialization, payload, secret or invented queue delay. |
| MECHANE-MET-0002 | I | At capacity 3 append 1–5 without drain → 3–5 retained, two evicted. Race producers and drain at capacities 1, 3 and default 1000 with stalled reporter → never exceed limit, no duplicate sequence or deadlock, accepted writes equal acquired plus discarded plus retained at quiescence. Label loss separately from inactivity. |
| MECHANE-MET-0003 | I | Compare uninstrumented, disabled and enabled paths under identical warmed workloads and stalled reporting. Verify proposed budgets below and bounded memory, separately by category. |
| MECHANE-STAT-0001 | U | UTC minute at seconds 0 and 59 has success 2 ms/10 B and failure 6 ms/unknown. Second 60 success 4 ms/20 B belongs to next. First count 2, one success, mean 4 ms, known bytes 10 over one. Lifetime count 3, two successes, mean 4 ms, known bytes 30 over two. Delay collection across boundary. |
| MECHANE-STAT-0002 | I | Seal after delay, inject late and skewed observations, overflow and empty interval → immutable closed totals and explicit coverage. Map specialty twice → same detached nested values and units, no collisions. Lose report ACK → retry same ID with no second calculation. |
| MECHANE-STAT-0003 | I | Stop producers during drain with unavailable reporter → bounded partial result, outstanding loss observable and eventual release. Kill plant abruptly → no inferred durability. Compare transport and functional counters independently. |

Proposed calibration for MET-0003. Use ten paired alternating runs per workload on
fixed JVM, heap and hardware after warmup. Record CPU per operation, allocated bytes,
peak retained heap, throughput and p99 latency with run dispersion. Initially flag
disabled median CPU or p99 growth above 2% and enabled above 5% for review,
reserving most of the functional latency budget for service work. Require zero
disabled observation allocations and a stable retained heap plateau after saturation.
If baseline noise exceeds a proposed margin, increase samples and report uncertainty.
Ratify margins against service headroom and measured noise before selection.

## Downstream · AC-8,11,15 · DR-9

Use real Paradeigma multi-plant traffic, component and process faults, correlated
recipient commit or service result and independently observed authority. Transport
ACK alone cannot pass. Delivery policy and cross-layer mapping remain open.

| Case | Alias | Level | Required observation |
| --- | --- | --- | --- |
| MECHANE-AVAIL-0001 | MC-01 | S | Concurrent eligible replicas serve requests. Withdraw one and verify continued service by the alternate. |
| MECHANE-AVAIL-0002 | MC-02 | S | Fail one actor in a connected plant → only affected actor loses eligibility, sibling still serves. |
| MECHANE-AVAIL-0003 | MC-03 | S | Prove host receipt with recipient gated → no admission, processing or false completion. |
| MECHANE-AVAIL-0004 | MC-04 | S | Fail after admission before outcome → trace each request to confirmed or explicit unresolved outcome, no silent loss. |
| MECHANE-AVAIL-0005 | MC-05 | S | Replace instance → fresh UUID, prior reference removed and ineligible, histories distinct. |
| MECHANE-AVAIL-0006 | MC-06 | S | Disable all providers with live plants → capability unavailable. |
| MECHANE-MESH-0001 | Mesh | S | Exercise overlap and replicas across Java JGroups and Python HTTP bridge during relay loss → preserve identity, authorisation and recipient outcomes. Judge duplicates and recovery against subsequently agreed policy. |
