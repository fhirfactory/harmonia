<!-- Copyright (c) 2026 Mark Hunter. SPDX-License-Identifier: GPL-3.0-or-later -->

# Temporal Parameter Catalogue · DR-4 consolidated review

[Pending HCRL](../../../../../review/1.1.46/hcrl-1.1.46-001.pending.md#dr-4)
against Architecture 1.1.45. DR-4 accepted with qualifications, pending incorporation.
The configuration remains inactive. Architectural constraints govern all
adjustments to initial defaults. Record changes, rationale and verification
in the Development Run Log. Future estimates have no deployment validation. The
[parameter register](catalogue.csv) contains the 241 explicit defaults, units,
owners, existing configuration keys, purposes and consequences. The
[configuration directory](configuration/) contains 20 startup XML companions,
four property overlays and one Python seconds profile. None replaces a live file.

| Basis | Entries | Standing |
| --- | ---: | --- |
| Numbered section | 61 | Solution Architect dispositions, including §4.15, subject to their recorded conditions |
| E | 158 | Delegated engineering estimates for shared and current responsibilities |
| F | 22 | Integration estimates for future or separately governed hosts. No activation or new interaction implied |

## Applying the register

Solution owns common limits and all cross-owner relationships. The named
subsystem owns internal stages and its side of each contract. Database and
transport profiles allocate existing responsibilities within each owner.
Calliope models have no independent runtime deadlines. Use the shared profile
for ordinary operations, then the named specialised contract for the same
stage. An enclosing deadline still bounds nested work. Never layer ordinary
retries on Kleio reconciliation or impose the ordinary request limit on Echo
synchronous waiting. DR-5 retains disposition of general expiry semantics.

Resolve each applicable owner.parameter once from explicit supplied values
and authorised overrides. Regenerate all affected representations together.
Reject absent, unknown, duplicate, conflicting, fractional, overflowed or
incompatible settings before activation. Validate version, units, endpoint
agreement, transport limits, resource availability and the relationships in
[the checker](verify.py) at profile assembly, deployment, startup and any
supported reload. Retain the valid profile on rejected reload only while it
remains valid. Expose effective values, source, revision and validation outcome
without protected content. No implementation fallback or mixed partial activation.

Register values are positive integers through 2,147,483,647 in the stated
unit except the two zero intentional delays. Use checked wide conversions.
One MiB is 1,048,576 bytes. Jitter entries are inclusive maxima starting at
zero. Count and factor are dimensionless. Property seconds require exact whole
seconds. Python uses fractional seconds. Resource ceilings apply before
allocation. Existing stricter host, policy and protocol limits still apply.
The Kleio persistence v1 XML stays separate. Its maximumInlineContentBytes
setting governs content independently of all frame and queue settings.

## Engineering assumptions and limits

**Ordinary calls.** Allow 10 s for admission (250 ms), connection including
resolution and security (1 s), send (500 ms), response (4 s to first byte plus
2.5 s body) and settlement (500 ms), leaving 1.25 s. An application ACK
has its own 5 s ceiling from dispatch. Processing and acceptance consume that
wait. Pool wait consumes admission. Flush consumes send. Batch residence
consumes the original deadline. A 7 s database ceiling must shrink inside
a 3.5 s processing budget. A dependency that needs the full 7 s cannot
assume this synchronous path will work. For separately authorised safe retries,
three calls and worst capped delays fit 32.2 s of 35 s. Three outcome checks
and two intervals use 35 s of 40 s. Keep age across restarts and report
unresolved work at 60 s. These are supervision limits only.

**Authority and operational health.** Use monotonic local deadlines. Evaluate
the original issue/sample time, effective expiry, known invalidations and
conservative clock uncertainty at every reliance. Never refresh on arrival,
replay, reordered grant or repeated notification. The 50 ms clock target is
a measurement assumption. Use the actual qualified bound and withhold on
insufficient evidence. The 1 s allowed skew supplies no grace. Two missed
observations trigger diagnosis only. Expire permission independently of
registration, enforcing HOLD_LOCAL or stronger restrictions. Require fresh
readiness and authorised transition to restore processing.

| Boundary | Budget calculation in ms | Consequence |
| --- | --- | --- |
| Themis currency | 500 poll + 1,000 refresh + 1,000 uncertainty + 50 slip = 2,550 of 3,000 | Stop at earlier revocation or evidence expiry |
| Control | 250 open including handshake + 25 exchange + 75 warm lookup + 50 body = 400. Two attempts + 100 settlement = 900 | No extra endpoint budget |
| Full permission | 500 poll + 900 renewal + 1,000 uncertainty + 50 slip = 2,450 of 2,500 | Recompute on receipt. A 650 ms residual cannot fund a full renewal |
| Observation | 2,000 cadence + 900 send + 1,000 uncertainty + 50 slip = 3,950 of 4,000 | Discard stale support even between reconciliation ticks |
| PostgreSQL pair | Two parallel 250 acquisition + 600 SQL + 150 cleanup probes, then 500 collection = 1,500 | One outstanding cycle, coalesce overlap, preserve independent results |
| Exceptional capture | Reassess within 2,000 and cap at 4,000 or earlier support expiry | Verify independently at Agent and Central. Restoration invalidates immediately |

Schedule renewal early against actual remaining validity. If timely renewal
fails, hold even while a request is pending. A delayed response cannot cover
a gap. For probes, 1,500 execution + 500 interval + 50 slip + 50 clock target
fits 3,000. Greater uncertainty can interrupt coverage. No timeout establishes
functional loss. Require qualified evidence across applicable alternatives.
At Central, design and prove a final eligibility check tied to the authoritative
write, including transaction delays and fencing. A prior queue check alone is
insufficient. Later expiry leaves a valid establishment and its receipt intact.

**Kleio.** The 5,000 ms origin wait allocates 250 preparation + 250 maximum LOW
delay + 750 transfer + 250 admission + 250 validation + 3,000 persistence +
250 receipt. There is no slack at all maxima. HIGH and MANDATORY have zero
intentional delay. Dispatch mandatory first without preemption. Evaluate
remaining budgets before persistence. Within 3,000 allow 500 acquisition,
1,250 aggregate transactional processing, 1,000 commit and 250 cleanup.
Lock and statement caps share processing. Replication shares commit. Preserve
confirmed rollback, confirmed commitment and uncertain outcome separately.
Report cleanup overrun and retain protected reconciliation evidence.

Three retries with 1, 2 and 4 s delays, maximum jitter and full submissions
consume 22.75 s of 30 s. Persist original age, backoff position, identity and
protected assertion across suspension and restart. Suspend on qualified
outage. After exhaustion delay 30 s, doubling to 300 s plus up to 5 s jitter.
Coalesce restoration and stagger eligible work by 0–5 s. Enforce four attempts
in parallel per origin, one per assertion. Accept a verified late receipt even
after transient correlation expires. Suppress resolved retries. Escalate at
60 s from original outstanding time even during suspension.

**Aggregate resources per target.** Reserve four of 16 execution opportunities
for new mandatory work and four for mandatory recovery. Cap optional work at
four. Use age within eligible classes and rotate between competing mandatory
classes. Limit scheduling to 150 ms and allow 100 ms to signal refusal.
Preserve age on re-entry. Bound queue occupancy by both 32 assertions and
256 MiB. A design option is partitioned credits within existing HA membership.
Fence prior holders before reallocation, including under partition. Withhold
uncertain credits. Prove aggregate bounds and absence of a new single point
of failure before reliance.

| Stage | MiB charged across all instances |
| --- | --- |
| Ingress | 16 streams × two 8 MiB bodies + 64 overhead = 320 within 384 |
| Queue | 256 content + 64 overhead = 320 within 384 |
| Execution | 16 × 32 reserved = 512 within 1,024, charge additional copies before allocation |
| Combined | 384 + 384 + 1,024 = 1,792 within 2,048. Keep 256 unallocated |

Charge overlapping allocations during handoff. Track actual bytes including
decoding, driver copies and expansion. Reserve direct execution before
consuming an unqueueable stream. Apply the same fairness and security gates.
Bind frames to authenticated origin, occurrence and transfer, verify order,
completeness and whole assertion integrity before establishment. Refuse
incomplete or unaffordable transfers explicitly. Preserve original custody.
No truncation or reference substitution. A 300 MiB assertion needs 38 frames,
400 MiB/s over 750 ms or 600 MiB/s after 250 ms opening, before overhead.
This is a feasibility test, not an assertion size ceiling.

**Recovery and shutdown.** Inside 120 s startup, allow 60 s Kybernetes
supervision. Within 30 s recovery allow 15 s failover, 10 s rejoin and 5 s
readiness. Stability observation is diagnostic only. Within 30 s termination
allocate 1 s stop admission, 15 s shared drain, 3 s workers, 2 s deregistration,
4 s close and 5 s reserve. Run Echo's 10 s and Kleio's 3 s waits concurrently
inside drain with earlier individual limits respected. Preserve outstanding
custody and report forced or incomplete shutdown. Echo's 1 s ACK attempt
and 5 s supervision do not terminate ordinary WARN/ERROR waiting.

## Verification and adoption

Run `python3 -B enterprise-architecture/design/evidence/1.1.46/001/after/temporal/verify.py`
from repository root. Only explicit `--emit` regenerates review files.
[Recorded results](verification.txt) cover ordered HCRL numbers and units,
projections, selected existing property names, relationships, negative controls
and illustrative arithmetic. These checks do not exercise production parsers,
security, scheduling, capacity or distributed execution.

Follow the [source inspection and Test Plan mapping](../inspection.md#impact)
and [workload sources](../ai-agent-reports/20261220T073808Z-dr4-capacity.md).
AX-07 and AX-18 preserve current authority and ownership. AX-10/11 require
load and failure trials. AX-14 separates clock domains. AX-15 preserves
uncertain effects. AX-17 keeps estimates and missing proof visible.

| Verification still required | Evidence to collect |
| --- | --- |
| Configuration and compatibility | Adapt strict XML readers and property loaders, compare both endpoints, inspect defaults and overrides, reject missing, malformed, stale or mixed profiles and hidden library retries. Exercise equality and either side of each limit. |
| Themis and Kybernetes | Replace Python single cadence and 30 s observation and grant caps. Separate Java connect and complete request limits. Test HTTP and JGroups cold/warm, skew, scheduler delays, partitions, stale and contradictory evidence, revocation, delayed grants, failover, local holds and restoration. |
| HA and exceptional authority | Bound JDBC below whole-second timer precision. Exercise pool starvation, slow SQL, asymmetric reachability, promotion, fencing, partial service, expired support at write, delayed commit and late receipts. |
| Kleio | Replace single-body assumptions and transient-only correlation. Exercise malformed, duplicate and incomplete frames, streaming above queue capacity, concurrent large assertions, exact replay, rollback, indeterminate commit, replication lag, recovery surges, repeated restart and starvation. |
| Integrated capacity | Replay 100,000 inputs in eight hours with 100 practitioners and 10 OA&M users. Verify completion by hour 24 from start. Measure fan-out, burst rates, independent demand, retries, slot occupancy, memory peaks, refusals, oldest backlog and drain during HA changes. |
| Other owners | Exercise Echo ACK loss, persistence backlog, shutdown and forced interruption. Test future adapter ACK correctness, redelivery, worker fencing, cancellation, durable access and business deadlines when applicable. |

At 3.4722 inputs/s, five assertions per input occupying one second each would
need 17.36 slots before retries and independent load. Both inputs to that
example are assumptions. Measure actual amplification and service times before
claiming sustainable capacity. No feasibility failure or release conformance
can be inferred from arithmetic alone.
