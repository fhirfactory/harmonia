<!-- Copyright (c) 2026 Mark Hunter. SPDX-License-Identifier: GPL-3.0-or-later -->

# BL-0017 · Incremental implementation plan · 000.001

Proposed for review against [BL-0017 000.001](../backlog/BacklogItem-0017-Paradeigma-Mesh-Network-Test-Bed.v000.001.md), [design](bl-0017-design.v000.001.md), [test plan](../testing/plans/paradeigma-mesh-test-plan.v000.001.md) and [release arrangements](bl-0017-release-governance.v000.001.md). Nothing has started. This sequence governs the proposed test bed only. It does not advance the [Harmonia convergence programme](harmonia-convergence-runtime-integration-plan.md) or BL-0016.

## Approved target layout

```text
paradeigma/
└── paradeigma-mesh-network-test-bed/
    ├── pom.xml
    ├── paradeigma-mesh-common/
    ├── paradeigma-mesh-participant-java/
    ├── paradeigma-mesh-participant-python/
    ├── paradeigma-mesh-bridge/
    ├── paradeigma-mesh-conductor/
    ├── deployment/
    ├── scenarios/
    └── docs/
```

Add one aggregation edge to paradeigma/pom.xml. The new POM aggregates four Java modules using the existing Java 21 build. Common owns test contracts, validation and evidence types independent of Mesh. Participant Java consumes common, Foundation and Node. Bridge consumes common and production Bridge. Supply approved Moirai and other provider bindings at composition. The CLI consumes common without Mesh or clinical dependencies. Python stays outside the Maven reactor, packages the actual native library with its pinned requirements and shares language-neutral schemas and vectors. Deployment holds generation inputs and image definitions, scenarios holds versioned scenarios, docs holds operator, recovery and evidence guides. Generated Compose belongs to the run. No production build edge into Paradeigma.

## Progression rule

Before each increment require explicit assignment citing exact item, source, prior dispositions and applicable HCRL. Apply the [Implementation Guide](Harmonia-Implementation-Guide-Philosophy.md), including defensive failures and educational documentation. Retain source and configuration inventory, changes, case results, limitations and rollback or cleanup observations. Submit focused verification and unresolved dependencies for Solution Architect review. Stop until the result is dispositioned and the next increment authorised. A failed prerequisite blocks affected work. No automatic iteration advance. Case names below omit the PARADEIGMA prefix.

| Increment | Build and integration sequence | Exit evidence and dependency |
| --- | --- | --- |
| 001 · Structural and deployment foundation | Establish the layout and dependency direction. Define three contracts, typed bindings, deterministic validation, inventory and Compose rendering. Document isolated networks and secure mounts. | ISOLATION-0001, CONFIG-0001, DEPLOY-0001. Require release governance and BL-0017 implementation authority first. Reject unsupported live capabilities explicitly. |
| 002 · Functional participants and test Bridge | Package reusable inherited plants and native Python image. Validate admission, registration, configuration loading, startup, listeners and supported live exchanges. Confirm container routing and control isolation. | BINDING-0001, initial TRAFFIC-0001 and CONTROL-0001 isolation checks. Resolve provider composition, Python routing and target discovery, MESSAGE semantics and sustained framework behaviour before claiming coverage. |
| 003 · Workload and evidence | Bind deterministic local schedules, synthetic envelopes, bounded work, receiver validation, independent framework collection and crash-safe JSONL. | TRAFFIC-0001, workload part of REPLAY-0001, EVIDENCE-0001 and framework part of OBSERVE-0001. Require approved passive observations. |
| 004 · Test Conductor and fault injection | Add external CLI lifecycle, independent management, seeded fault plan, external sampling, confirmed restoration and interrupted-run cleanup. | CONTROL-0001, REPLAY-0001, REPEATER-0001, BRIDGE-0001, OBSERVE-0001 and CLEANUP-0001. A requires a separately authorised resource boundary. B cannot replace A. |
| 005 · Evidence analysis and reporting | Validate streams, correlate operations, distinguish local state and real outcomes, derive per-domain recovery intervals, costs and time-series charts. | ANALYSIS-0001 and OBSERVE-0001 against independently labelled fixtures, including incomplete evidence. |
| 006 · Integrated test-bed verification | Freeze the candidate, rerun applicable cases and short representative deployment, exercise both faults and terminal cleanup, regenerate results offline and submit independent Paradeigma recommendation. | INTEGRATION-0001, CLEANUP-0001, RELEASE-0001 and all preceding criteria. Require a specific disposition for every exception. No sustained campaign or Mechane acceptance. |

## Dependency and risk assessment

| Risk and earliest gate | Production responsibility | Paradeigma responsibility and containment |
| --- | --- | --- |
| Critical · 002 · bootstrap and security | Provide supported configuration, registry, managed execution, policy, audit and logging contracts and bindings | Inventory required beans, verify one plant and admission gate, deny unauthorised traffic. Do not borrow BL-0016 fixture privileges. |
| Critical · 002 · traffic coverage | Supply current target resolution, bridged-to-bridged delivery and acknowledged reply semantics | Preserve unsupported cells. No management data path, Java relay or invented acknowledgement. |
| High · 002 · expiry and recovery | Sustain discovery, Heartbeat, membership, redundancy, service state and recovery | Exercise beyond lease windows and observe without repair. Preserve Q15 failures, avoid long leases that mask expiry. |
| High · 003 · incomplete telemetry | Expose legitimate read-only scope and attribution | Track sampling gaps and unavailable IDs. Stop claims requiring full fidelity. |
| Critical · 004 · private router | Own and isolate the actual GossipRouter | Require an approved way to interrupt that resource alone. Do not simulate a crash with orderly stop. |
| High · 004 · control-plane loss | No obligation to operate the external CLI | Lock actions to current run resources. Bound commands, inspect unknown effects, inhibit further faults, preserve evidence and reconcile availability. |
| High · 005 · misleading inference | Retain native outcome semantics | Separate callback, reply, affinity, readiness, eligibility and convergence. Keep independent expected results. |
| High · 006 · capacity and source drift | Identify any independently reviewed replacement production baseline | Pin source, dependencies, images and environment. Preflight ports, CPU, memory, clock offsets and storage. Repeat affected verification on any change. |

## Subsequent operational use only

After independent Paradeigma acceptance and separate authorisation, provision Phase A, then a fresh deployment for Phase B. Use continuous autonomous workload from initial stabilisation through final observation. Record separate seeds, input inventories and actual choices for each phase.

| Phase | Stabilise | Active period | Random single target every 120–180 seconds | Outage | Final observation |
| --- | --- | --- | --- | --- | --- |
| A | 5 min | 45 min | One Repeater resource selected by Bridge and domain | 10–60 s | At least 5 min |
| B | 5 min | 45 min | One complete Bridge container | 10–60 s | At least 5 min |

Measure starts relative to the planned active window. Keep intentional outages disjoint. Confirm restoration before another fault, record suppressed actions and continue through individual failures where practicable. Preserve unrecovered states. No network partition, latency or loss injection. Return evidence to BL-0016 for Q14 attribution, Q15-A rejection, Q15-B convergence, Q15-C redundancy, Q18 assurance and Q19 costs at measured load. No extrapolation from occurrence counts across incomparable runs. Only the Solution Architect can decide consolidated Mechane acceptance.
