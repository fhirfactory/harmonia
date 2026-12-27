<!-- Copyright (c) 2026 Mark Hunter. SPDX-License-Identifier: GPL-3.0-or-later -->

# Paradeigma Mesh Network Test Bed · Test Plan 000.001

Proposed for [BL-0017 000.001](../../backlog/BacklogItem-0017-Paradeigma-Mesh-Network-Test-Bed.v000.001.md). All cases unexecuted. [Design](../../implementation/bl-0017-design.v000.001.md) and [increment plan](../../implementation/bl-0017-implementation-plan.v000.001.md) supply the contracts. Apply [case identification](../../governance/test-identification.md) and [System Test Plan](system-test-plan.md) classifications. These deployments exercise components together at Integration level. They do not satisfy the integrated Harmonia System gate. Add a subsystem reference on approval without changing that gate.

## Method

Record exact candidate, baseline, build and dependency inventories, images, OS, Docker and Compose versions, resources, credentials by safe reference, sanitised effective inputs, seeds, clocks, commands, deadlines, observers, raw files and independent expected results. Start each live test with isolated synthetic identities, authorised bindings, empty run-specific storage and verified management connectivity. Use bounded waits, capture last progress and reconcile unknown effects before any repeated action. Stop unsafe injection. Keep all adverse observations.

For each full case and vector record PASS, FAIL, TIMEOUT, STALLED or UNRESOLVED with evidence and actual scope. Mark unexecuted prerequisites explicitly. Separate harness verdict, measured Mesh outcomes and completeness. A failed Mesh transaction observed correctly can demonstrate the classifier. Required positive-path coverage still needs an actual success. Missing instrumentation cannot prove absence. No test result supplies acceptance.

## Cases and acceptance trace

| Case | Level · increment · criterion | Procedure and observable oracle |
| --- | --- | --- |
| PARADEIGMA-ISOLATION-0001 | Integration · 001 · AC-1 | Build new leaf and production separately. Inspect effective dependency graphs, source, imports, packaged classes and Python boundary. Confirm no reverse edges, flags, test fixtures or Docker SDK. Use isolated deliberately invalid fixtures to prove the checks discriminate. Confirm unchanged clinical modules and no Mesh linkage in CLI. |
| PARADEIGMA-CONFIG-0001 | Unit · 001 · AC-2 | Round-trip valid contracts. Reject unknown version, duplicate key, missing domain, untrusted credential reference, address collision, two Bridges, invalid peer, unsafe size, excess concurrency, nonpositive interval, malformed deadline and overlapping schedule. Check field-specific safe reasons and zero side effects. |
| PARADEIGMA-DEPLOY-0001 | Integration · 001 · AC-2 | Render twice and compare with independent service and address inventory. Validate using Compose config. Require 8/2/3 → 13 containers and 18 routers, then 2/2/4 → 8 and 24. Inspect six WSS listeners per Bridge, networks, permissions, generated-file drift detection and absence of secret values. |
| PARADEIGMA-BINDING-0001 | Integration · 002 · AC-3 | Inspect actual class origins, CDI selections, provider bindings and native package versions. Assert one Workshop and correct domain ownership. Demonstrate live authorised exchanges, wrong trust and disallowed Role failures with matching rejection evidence and adjacent valid controls. Verify no dispatch on denial. Observe beyond lease expiry. |
| PARADEIGMA-TRAFFIC-0001 | Integration · 002–003 · AC-4 | Execute every bound vector below. Compare intended body with receiver checksum and acknowledged ID and checksum. Detect corrupted body, incorrect reply and expiry. Verify no fabricated Notification response. Observe framework Heartbeat and operational state separately. |
| PARADEIGMA-REPLAY-0001 | Integration · 003–004 · AC-5 | Repeat with fixed generator and seeds under changed execution timing. Compare normalised planned operations and fault schedules. Vary each seed independently. Verify only its intended stream changes, no application resubmission and no overlapping outage when restoration is delayed. |
| PARADEIGMA-EVIDENCE-0001 | Integration · 003 · AC-6 | Exchange Java/Python golden records in both parsers. Verify three independent sources, source sequence, UTC and monotonic durations. Kill a writer after confirmed sync and during append. Require intact committed prefix, detectable gaps or truncated tail, new boot identity, no unsafe output. Exercise disk exhaustion and unavailable fields. |
| PARADEIGMA-CONTROL-0001 | Integration · 004 · AC-3, AC-8 | Start CLI before Mesh, observe during total unavailability, verify management still works and no functional channel exists there. Deny unauthorised, duplicate, stale and wrong-target commands. Trace child arguments, bounded timeout and interrupted control. Confirm no discovery, reconnection, reassessment or workload instructions. |
| PARADEIGMA-REPEATER-0001 | Integration · 004 · AC-7 | Target one live router, prove abrupt loss by independent listener and existing-client observations. Verify unchanged Bridge PID, boot, Repeater lifecycle, five sibling resources and gateway listeners within that JVM. Check timed return and independent framework observations. Fail orderly stop or surrogate loss. Blocked pending legitimate access. |
| PARADEIGMA-BRIDGE-0001 | Integration · 004 · AC-8 | Verify target identity and no automatic restart. Witness abrupt exit and absence of graceful sequence, timed restart, stable credential references and Role, new runtime Instances and survivor continuity. Preserve pre-kill durable evidence. Distinguish service availability from distributed recovery. |
| PARADEIGMA-OBSERVE-0001 | Integration · 003–005 · AC-9 | Compare external CPU, memory, process and I/O samples with independent runtime readings over the same interval within declared sampling tolerances. Compare framework reports, membership, router links and registrations, AUTH and JOIN events, bidirectional routes and exchanges per observer. Flag unsupported measurements, drift and sample gaps. |
| PARADEIGMA-ANALYSIS-0001 | Unit · 005 · AC-9 | Run the labelled oracle below twice offline with permuted file order. Compare exact facts, denominators, missingness, interval bounds, chart data and normalised summaries. Check raw digests unchanged and reject conflicting keys. |
| PARADEIGMA-INTEGRATION-0001 | Integration · 006 · AC-10 | Execute the short protocol below with uninterrupted generation. Require traceable injection, observation, restoration and terminal inventory, complete required witnesses and independent offline reproduction. |
| PARADEIGMA-CLEANUP-0001 | Integration · 004, 006 · AC-10 | Exercise normal completion, partial launch, lost control and cancellation during outage. Reconcile owned resources, preserve raw evidence, remove only run services and networks, verify processes, ports, workers where observable and mounts against initial inventory. Confirm independent readback and no unrelated changes. |
| PARADEIGMA-RELEASE-0001 | Integration review · 006 · AC-11 | Reconcile exact candidate, all AC and vector results, production isolation, affected builds, solution-wide regression, integration, security, architecture and Implementation Guide checks. Record exceptions and disposition. Verify separate target and absence of a Mechane resilience claim. |

## Permanent TRAFFIC bindings

One vector requires a distinct sender and receiver on the named domain. Use at least one verified positive delivery per cell, one intended submission per operation and independent callback evidence. RMI and MESSAGE require the specified echo. MESSAGE Boolean alone cannot pass. NOTIFICATION uses receiver observation and never infers delivery from submission. Record unavailable cells individually. Python-to-Python cannot be credited through a Java relay.

| Domain | Direction | RMI | MESSAGE | NOTIFICATION |
| --- | --- | --- | --- | --- |
| ControlPlaneMetrics | Java → Java | PARADEIGMA-TRAFFIC-0001.01 | PARADEIGMA-TRAFFIC-0001.02 | PARADEIGMA-TRAFFIC-0001.03 |
| ControlPlaneMetrics | Java → Python | PARADEIGMA-TRAFFIC-0001.04 | PARADEIGMA-TRAFFIC-0001.05 | PARADEIGMA-TRAFFIC-0001.06 |
| ControlPlaneMetrics | Python → Java | PARADEIGMA-TRAFFIC-0001.07 | PARADEIGMA-TRAFFIC-0001.08 | PARADEIGMA-TRAFFIC-0001.09 |
| ControlPlaneMetrics | Python → Python | PARADEIGMA-TRAFFIC-0001.10 | PARADEIGMA-TRAFFIC-0001.11 | PARADEIGMA-TRAFFIC-0001.12 |
| ControlPlaneConfiguration | Java → Java | PARADEIGMA-TRAFFIC-0001.13 | PARADEIGMA-TRAFFIC-0001.14 | PARADEIGMA-TRAFFIC-0001.15 |
| ControlPlaneConfiguration | Java → Python | PARADEIGMA-TRAFFIC-0001.16 | PARADEIGMA-TRAFFIC-0001.17 | PARADEIGMA-TRAFFIC-0001.18 |
| ControlPlaneConfiguration | Python → Java | PARADEIGMA-TRAFFIC-0001.19 | PARADEIGMA-TRAFFIC-0001.20 | PARADEIGMA-TRAFFIC-0001.21 |
| ControlPlaneConfiguration | Python → Python | PARADEIGMA-TRAFFIC-0001.22 | PARADEIGMA-TRAFFIC-0001.23 | PARADEIGMA-TRAFFIC-0001.24 |
| Logging | Java → Java | PARADEIGMA-TRAFFIC-0001.25 | PARADEIGMA-TRAFFIC-0001.26 | PARADEIGMA-TRAFFIC-0001.27 |
| Logging | Java → Python | PARADEIGMA-TRAFFIC-0001.28 | PARADEIGMA-TRAFFIC-0001.29 | PARADEIGMA-TRAFFIC-0001.30 |
| Logging | Python → Java | PARADEIGMA-TRAFFIC-0001.31 | PARADEIGMA-TRAFFIC-0001.32 | PARADEIGMA-TRAFFIC-0001.33 |
| Logging | Python → Python | PARADEIGMA-TRAFFIC-0001.34 | PARADEIGMA-TRAFFIC-0001.35 | PARADEIGMA-TRAFFIC-0001.36 |
| Authorisation | Java → Java | PARADEIGMA-TRAFFIC-0001.37 | PARADEIGMA-TRAFFIC-0001.38 | PARADEIGMA-TRAFFIC-0001.39 |
| Authorisation | Java → Python | PARADEIGMA-TRAFFIC-0001.40 | PARADEIGMA-TRAFFIC-0001.41 | PARADEIGMA-TRAFFIC-0001.42 |
| Authorisation | Python → Java | PARADEIGMA-TRAFFIC-0001.43 | PARADEIGMA-TRAFFIC-0001.44 | PARADEIGMA-TRAFFIC-0001.45 |
| Authorisation | Python → Python | PARADEIGMA-TRAFFIC-0001.46 | PARADEIGMA-TRAFFIC-0001.47 | PARADEIGMA-TRAFFIC-0001.48 |
| Audit | Java → Java | PARADEIGMA-TRAFFIC-0001.49 | PARADEIGMA-TRAFFIC-0001.50 | PARADEIGMA-TRAFFIC-0001.51 |
| Audit | Java → Python | PARADEIGMA-TRAFFIC-0001.52 | PARADEIGMA-TRAFFIC-0001.53 | PARADEIGMA-TRAFFIC-0001.54 |
| Audit | Python → Java | PARADEIGMA-TRAFFIC-0001.55 | PARADEIGMA-TRAFFIC-0001.56 | PARADEIGMA-TRAFFIC-0001.57 |
| Audit | Python → Python | PARADEIGMA-TRAFFIC-0001.58 | PARADEIGMA-TRAFFIC-0001.59 | PARADEIGMA-TRAFFIC-0001.60 |
| UserSpaceRMI | Java → Java | PARADEIGMA-TRAFFIC-0001.61 | PARADEIGMA-TRAFFIC-0001.62 | PARADEIGMA-TRAFFIC-0001.63 |
| UserSpaceRMI | Java → Python | PARADEIGMA-TRAFFIC-0001.64 | PARADEIGMA-TRAFFIC-0001.65 | PARADEIGMA-TRAFFIC-0001.66 |
| UserSpaceRMI | Python → Java | PARADEIGMA-TRAFFIC-0001.67 | PARADEIGMA-TRAFFIC-0001.68 | PARADEIGMA-TRAFFIC-0001.69 |
| UserSpaceRMI | Python → Python | PARADEIGMA-TRAFFIC-0001.70 | PARADEIGMA-TRAFFIC-0001.71 | PARADEIGMA-TRAFFIC-0001.72 |

## Independent analysis oracle

Use a manually labelled synthetic corpus held separately from the classifier. Include eight unique intents, each with one intended receiver and listener.

| Intent | Input observations | Required conclusion |
| --- | --- | --- |
| 1 | Correct matched RMI echo | One confirmed completion |
| 2 | Intent, capacity denial before submission | Local rejection, no transport acceptance |
| 3 | Explicit receiver expiry before invocation | Expired, no dispatch at that receiver |
| 4 | Submission, timeout, later receiver completion | Preserve timeout and late remote effect |
| 5 | Accepted submission then timeout with missing receiver evidence | Uncertain remote effect |
| 6 | Notification submission only | Remote delivery unconfirmed |
| 7 | Two distinct invocations for one operation and listener | One duplicate delivery beyond first |
| 8 | Returned checksum mismatch | Invalid result, no valid echo |

Replay an identical record without adding a delivery. Insert a conflicting key, sequence gap and clock discontinuity separately. Require quarantine or explicit uncertainty. Include equal membership counts with different member sets, agreed views with absent routes, OPERATIONAL with failed traffic, recovered calls with degraded redundancy and incomplete AUTH coverage. No combined healthy verdict from any one signal.

## Short verification protocol

Proposed engineering window for review, independent of later campaigns. Preflight resources, sample every second, cap launch at 180 seconds and cleanup at 120 seconds. Use the representative 8/2/3 deployment. Establish a 60-second baseline with all writers and confirmed positive paths. Run A for 10 seconds, observe 60 seconds after restoration, then B for 10 seconds with at least 60 seconds of final observation. Extend baseline and observation in the reviewed configuration where actual leases or assessment windows require it. Bound every extension before launch. Do not inject B before confirmed infrastructure restoration. If the first outage remains unsafe, record the missed case and use a separately reviewed clean execution.

Require zero unexplained missing required writers, conflicting records, lost synchronised prefixes, duplicate operation IDs, concealed retries, unintended fault targets, control-path workload exchanges or unaccounted terminal resources. Compare every planned fault with command and independent effect witnesses. Preserve missing observations explicitly. Derive time-series for rates, errors, latency distributions, resource use and per-domain recovery with gaps visible. Verify stable reports against raw evidence with tooling offline. A performance or recovery target for Mechane requires separate authority. The 45-minute phases are outside this release test.
