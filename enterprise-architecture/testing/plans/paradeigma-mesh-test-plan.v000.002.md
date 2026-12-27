<!-- Copyright (c) 2026 Mark Hunter. SPDX-License-Identifier: GPL-3.0-or-later -->

# Paradeigma Mesh Network Test Bed · Test Plan 000.002

**Submitted for Solution Architect review. All vectors unexecuted.** This plan uses [BL-0017 000.002](../../backlog/BacklogItem-0017-Paradeigma-Mesh-Network-Test-Bed.v000.002.md) and [High-Level Design 000.002](../../implementation/bl-0017-design.v000.002.md) (HLD) as its architectural inputs. The [traffic matrix](paradeigma-mesh-traffic.v000.002.csv) is part of this specification. [000.001](paradeigma-mesh-test-plan.v000.001.md) remains the historical binding record. [Pending decisions](../../design/review/paradeigma-0.1.0/hcrl-paradeigma-0.1.0-001.pending.md) govern unresolved capabilities. No candidate, production extension or release is approved here.

## 1. How to read and execute the specification

Start with a component row (§5 or §6) or a qualified Interaction in the CSV. Join its context to §2, its inputs to §3 and its required behaviour to the named row or §4 rule. Read across to the permanent case and vector. Section 7 defines the run and evidence record. The tables are also the traceability matrix. A shared execution never merges dispositions.

* Preserve [test identity](../../governance/test-identification.md). All 15 case names from 000.001 retain their areas. TRAFFIC-0001.01 through .72 under the PARADEIGMA prefix are retired as executable vectors, permanently reserved as classification references. CSV legacy_class maps every replacement to its original domain, direction and function. New numbers never depend on the order of execution.
* The [System Test Plan](system-test-plan.md) applies independently. CONFIG and ANALYSIS are Unit cases when executed against the individual validator or classifier. Other cases are Integration, including deployment and release evidence review. No vector here discharges a Harmonia System gate.
* A requirement states the observable obligation. Its vector supplies the concrete stimulus. Unless explicitly varied, begin with a fresh copy of the specified fixture, perform the stated action once and compare the named observations to every required postcondition. Equality means exact equality except for explicitly normalised fields. A witnessed contradiction fails the corresponding assertion. Missing proof leaves it unresolved. A blocked prerequisite prevents execution and stays visible. Never award a positive condition for an adverse observation.
* Record separately **apparatus verdict**, **actual Mesh observations** and **production conformance**. Evaluate production conformance only against an identified applicable approved contract. Otherwise mark measurement only. A correctly recorded failed call can satisfy an observation obligation while leaving positive delivery unsatisfied. Record FAIL, PASS, TIMEOUT, STALLED and UNRESOLVED distinctly. A measured call timeout is data, separate from the test runner timing out.

## 2. Verification contexts

### Scenarios

| ID | Initial circumstances and event |
| --- | --- |
| V | Clean source or input workspace, no services. Build, validate or render without launch. |
| E | Fresh isolated reference project. Start approved images with empty run directories and establish identities. |
| N | Established reference deployment, no planned outage. Run the positive workload and observe actual framework supervision. |
| A | N established. Abruptly interrupt B1.R.AU.GossipRouter alone. Witness lost service while B1 lives. |
| AR | A witnessed. Restore that resource alone and observe from independent listener return. |
| B | Restored infrastructure and safe injection state. Abruptly terminate B2 without graceful shutdown or automatic restart. |
| BR | B witnessed. Start B2 with unchanged Role configuration and credential mounts. Observe from new process start. |
| U | Separate context with live drivers, prior identities, functioning management and independently established complete Mesh unavailability. No authorised live induction mechanism identified. |
| X | Isolated negative control. Reset N or the named offline fixture for each mutation. No mutation of production code or third-party resources. |
| D | Durable run directory or read-only synthetic corpus. Interrupt a writer or analyse offline with no network. |
| T | Active project or stated partial launch. Terminate, reconcile and inventory resources. |
| G | Frozen candidate and accumulated run evidence. Reconcile obligations for release review. |

### Use-Case Contexts and associated requirements

| ID | Purpose and architectural anchors | BL-0017 correspondence |
| --- | --- | --- |
| Build | C, common contracts, renderer and Deploy(s), HLD §§1–3 | AC-1/2, Invariant 1 and Foundation containment |
| Bind | J1–J8, P1–P2, B1–B3, Link.Native/Access/Cross/Discovery, HLD §§2–4 | AC-3/4, Foundation and Themis |
| Exchange | Source S and destination D from the CSV, HLD §§4–5 and §7 | AC-4/5, credential ownership and directed semantics |
| Control | C, adapters, host CLI, Mgmt, Fault and Restore, HLD §6 | AC-3/7/8/10, authority separation |
| Record | Participant, framework and C writers, collector and offline analysis, HLD §7 | AC-6/9, Invariant 7, Q14/Q15/Q18/Q19 |
| Close | C, Deploy, Observe.Host, run files and candidate, HLD §§1,6–8 | AC-10/11, production isolation and independent release |

### Non-functional requirements

| ID | Owner and obligation |
| --- | --- |
| P1 | Paradeigma preserves production isolation, authenticated management, least authority and safe output. |
| P2 | Paradeigma reproduces intent, bounds work and never conceals failure by retries or intervention. |
| P3 | Paradeigma preserves attributable observations, committed data, uncertainty and independent regeneration. |
| P4 | Paradeigma targets only authorised infrastructure, reconciles effects and releases owned resources. |
| M1 | Mechane owns actual transport, admission, routing, Heartbeat, detection and distributed recovery. Measure connectivity, ordered views, eligibility, state, latency, loss and recovery per observer. No new availability, performance or recovery limit. |
| M2 | Existing Foundation lifecycle and Themis enforcement apply at governed bindings. No fixture dispensation or new production security policy. |

## 3. Fixed vector inputs

**R** is the exact HLD SubsystemList, NodeList, six Cluster columns and 18 resource pairs. Use one isolated Compose project per run, management and Mesh networks disjoint, restart disabled, all three same-domain routers, P1 gateway preference B2/B1/B3 and P2 B3/B1/B2 in every domain. Provision all directed participant pairs for synthetic work only, subject to approved policy. Use one owned listener per destination, domain and function. No alternative identities. R-small is render-only, retaining J1, J2, P1, P2 and all three Bridges with their six columns and induced edges. The earlier four-Bridge example remains a scalability proposal pending a named extra binding.

Pin the exact source, dependency and image digests, typed settings, cluster names, addresses, trust references, approved synthetic Roles, operation and encoding Topics, lease and assessment settings, resource limits, host inventory and clock error bounds in a read-only manifest **before** live execution. Reject unresolved or drifted bindings. DR-5/11 must supply or confirm deployable material. No invented provider, certificate or production Topic is a fixture. Record environment, Docker and Compose versions, UTC and boot-local monotonic origin, expected writers and disk budget. For offline CONFIG and DEPLOY checks take synthetic manifest values only. Number the 13 owners in SubsystemList order from 1, use management address 172.29.0.(10+owner) and Mesh address 172.28.0.(10+owner), management port 9443, router port 12000+d and WSS port 13000+d where d=1…6 in NodeList column order. Use the HLD Cluster names and distinct read-only credential references keyed by owner and domain. Bind to the real pinned image and typed inputs for launch. Use the [input and evidence contracts](../../implementation/bl-0017-design.v000.001.md#three-input-contracts) as proposed engineering detail subject to the HLD.

**Traffic fixture.** Number participants J1 through J8, P1, P2 from 1 to 10. For printed Interaction number n, function index f = 0, 1, 2 for RMI, MESSAGE, NOTIFICATION respectively, let q = 3(n−1)+f+1. For each source sort its 162 q values numerically. For each ten-second workload round r starting at 0, rotate that list left by (1000 + source number) mod 162. Keep the same rotation across rounds so each subject recurs every ten seconds. Slots k = 0…161 start at round origin + 50k ms. Planned ordinal = 162r+k+1. Use independent workload seeds 1001…1010 and fault seed 701. This fixed profile constrains test inputs only. Local generation continues through adverse outcomes. Cap outstanding work at 64 per source, call budget or notification lifetime 2,000 ms. Record missed slots or capacity refusal without catch-up. A missed required invocation receives no coverage.

For the valid workload use equal edge weights, 32-byte minimum and maximum, 50 ms slot interval, supported capacity of at least 64, and input schemaVersion 1. The fixed order is a reproducibility fixture, independent of the general workload selection algorithm.

For each operation use the ordered tuple (unique run ID, source key, execution epoch, ordinal) as Test Operation Identifier. Epoch starts at 1 and increases on replacement. The version 1 synthetic envelope carries that tuple, ordered peer keys, domain, function, byte count, body and SHA-256 of body bytes. Body byte at index i = (q + i + ordinal) mod 256 for i = 0…31. Expect 32 bytes, compare exact bytes and independently computed digest at D. Return the original tuple and recomputed digest on successful acknowledged work. Compare logical fields irrespective of serialisation. Never log bodies or credentials. No payload establishes authority. Test Operation Identifier is independent of Parcel ID.

**Timing.** The short protocol uses continuous local rounds anchored at baseline start, independent of fault timing. Attribute each submission by witnessed interval, retaining straddling outcomes under the originating operation. For each vector select the first scheduled slot whose planned and observed submission starts both fall in the context, keeping all repeats and misses. For explicit pre-submit refusals use the observed refusal time. Record intervals as half-open from each witnessed transition to the next control action. Exclude command-to-witness transition gaps from contextual credit. If time uncertainty crosses a boundary or no slot qualifies, record the coverage gap. No individual call command from C.

## 4. Interaction-Behaviour-Requirement catalogue and traffic vectors

Each CSV requirement is permanent. Join its scenario prefix to the context rule below and its function suffix to the exchange rule. Both apply, including the common failure rule. The resulting IBR identifies one contextual obligation for its exact source, destination and qualified Interaction. Its vector invokes the §3 fixture once at the selected slot. Retain planned intent, authenticated binding, independent sender and receiver records, available Parcel lineage, path witnesses, clock bounds and observed result for each vector.

| Scenario | Required behaviour and postcondition |
| --- | --- |
| N | With listeners established, submit once to the resolved current D. Require one matching receipt, dispatch and successful completion and the function-specific result. No substitute peer or relay counts. |
| A | During witnessed B1 router loss continue the same submission policy. Attribute AU exposure and preserve other columns as controls. Record the real branch below and B1 continuity. |
| AR | After router return perform fresh work without forcing routes. Record the first observed eligible route and successful exchange separately or mark each censored. |
| B | During B2 absence retain every intent, including previously attached Python paths. Record old crossing loss, surviving path or refusal without substituting a JVM target. |
| BR | After B2 process return distinguish previous and fresh Instances. Attribute the observed crossing, membership and actual effect independently. No forced migration from healthy crossings. |
| U | With unavailability witnessed across the invocation, preserve attempted work and explicit refusal or uncertainty. A local notification send proves no delivery. Investigate any apparent remote success against the unavailability premise and event times. Never infer no late effect. |

| Function | Source and destination obligation on delivery | Return assertion |
| --- | --- | --- |
| RMI | S invokes the selected operation once. D validates the authenticated peer and envelope before completing the one registered handler. | One correlated success with exact ID and independently computed checksum. Functional rejection is distinct from wait expiry. |
| MESSAGE | S submits once. D validates and records each applicable listener outcome. | Positive aggregate only after all listeners succeed, with exact ID and checksum echo. Boolean alone cannot satisfy this obligation (DR-10). |
| NOTIFICATION | S records local send status. D independently records receipt and handling when reached. | No functional acknowledgement, response wait or inferred delivery. Require listener evidence for confirmed completion. |

**Failure rule.** For A, AR, B, BR and U, pass the apparatus observation assertion only when the recorded branch matches independent witnesses. On actual success apply the function assertions. On pre-submit refusal keep intent and reason, no fabricated acceptance. On explicit denial or expiry retain the enforcing point and scope. On partial delivery retain every reached stage and actual handler result. On timeout preserve unknown remote effect unless independently resolved, retaining late completion alongside timeout. Mark contradictory records and incomplete observation. Never promote an adverse branch to a positive delivery. Count repeated invocations separately and fail concealed retry or false success. An actual Mesh duplicate is a measured outcome. A missed scheduled slot cannot discharge an invocation requirement.

**Point sets.** F = TP.Intent(S), TP.Submit(S), TP.Accept(S), TP.Receive(D), TP.Dispatch(D), TP.Complete(D), TP.Outcome(S). R in the points column adds TP.Return(D) and TP.Reply(S). L applies HLD §7 path bindings for TP.Link, TP.View, TP.Router, TP.Gateway, TP.Auth, TP.Route, TP.Heartbeat, TP.State, TP.Resource and TP.Collect. Bind by actual domain and observer, including both legs where relevant. Join fault contexts to the loss and return witnesses in §5. Record each point as observed, unreached with proof, inapplicable or unavailable. Unknown paths stay unknown. Required unavailable proof blocks the corresponding claim.

**Worked trace.** AC-4 → Interaction.01.RMI → J1.AU to J2.AU → N/Exchange/P2+P3+M1 → IBR-N-0001 → PARADEIGMA-TRAFFIC-0001.73. At baseline round 0 the rotation is 29, so q=1 occupies slot 133 at 6,650 ms, ordinal 134. Body runs from 135 to 166 decimal. Require J2.AU completion and the exact echo at J1.AU. During A the same subject has IBR-A-0001 and vector .1693, with a separately witnessed production outcome.

### Negative interaction controls

These additional AC-4 IBRs use X/Exchange/P2+P3, the worked trace with ordinal 134 held fixed and q adjusted to the function, F+L and R only for acknowledged functions. Run each independently with the specified single change. Keep the same witness set as its positive comparator. Where the binding cannot produce the stated condition, use the specified offline boundary only and withhold live credit.

| IBR | Qualified subject and invocation | Required observations and assertion | Vector |
| --- | --- | --- | --- |
| IBR-X-01 | Interaction.01.RMI, J1.AU → J2.AU. Flip bit 0 of first body byte after digest generation before submission. | D detects mismatch, records rejection without successful completion. S cannot report valid echo. | PARADEIGMA-TRAFFIC-0001.9793 |
| IBR-X-02 | Interaction.01.RMI, J1.AU → J2.AU. D returns correct digest but ordinal 135 for request 134. | D records actual return. S retains mismatched reply and rejects correlation. | PARADEIGMA-TRAFFIC-0001.9794 |
| IBR-X-03 | Interaction.01.MESSAGE, J1.AU → J2.AU. Register two owned listeners, second rejects. | D records one success and one rejection. S cannot receive positive aggregate. Boolean failure gives no echo credit. | PARADEIGMA-TRAFFIC-0001.9795 |
| IBR-X-04 | Interaction.01.NOTIFICATION, J1.AU → J2.AU. Feed offline receiver validator an envelope with lifetime ended 1 ms before receipt. | S fixture has local submission only. D validator records expiry with zero listener calls and no generated acknowledgement. No live transport expiry claim. | PARADEIGMA-TRAFFIC-0001.9796 |

## 5. Component-Behaviour-Requirement and vector matrix

Each CBR is an obligation on the named owner under its scenario, use case and NFR. Each multi-owner row applies universally to the exact listed owners. Record a separate assertion per owner and point under its vector. A single counterexample fails the universal condition. The action column fixes the vector's initial variation and trigger. The postcondition is required behaviour and the pass predicate. The last column names the case before the dot and its permanent vector after it. Each case verifies precisely the rows bearing its prefix. Apply §7 evidence rules throughout.

Point names omit TP. and inherit the row target. F and R use §4 where applicable. For static work no live point exists. Preserve exact input, output, diagnostic and before/after inventories at the named inspection location. For every invalid configuration require a safe field-specific rejection, zero launch or resource mutation and an unchanged valid control. For every denied control require no target action. For CBR-04/05 use copies only. CBR-22 uses port 9444. For CBR-38/39 use a B2 framework TP.State record (STARTED, origin, sequence 1, boot 1, run ORACLE) as the synced first line. For CBR-41 use the first two J1 records of §6. For CBR-43 present intent 1 I from the J1 participant writer under a framework source label. For CBR-51 require a recorded timeout at the 5 s deadline and recovery of control before the 6 s fixture exit. Use status command ID 41, current run and generation, B1 target and expiry 60 s after issue as the valid comparator. Issue each negative command separately in an otherwise valid session. Use generation 2 for the stale test and present generation 1. All adverse fixtures are disposable.

| Requirement | Context · criterion | Owner | Initial variation and stimulus | Required observable postcondition | Points or evidence | Case and vector |
| --- | --- | --- | --- | --- | --- | --- |
| CBR-01 | V/Build/P1 · AC-1 | production reactor | Build without Paradeigma and inspect effective graphs and archives | No Paradeigma dependency or packaged simulation class | graph and archive listing | PARADEIGMA-ISOLATION-0001.01 |
| CBR-02 | V/Build/P1 · AC-1 | production source | Scan imports and simulation flags against Invariant 1 | Zero reverse imports or simulation branches | source findings | PARADEIGMA-ISOLATION-0001.02 |
| CBR-03 | V/Build/P1 · AC-1 | C | Inspect resolved runtime classpath | No Mesh, clinical module or Docker Java SDK | classpath | PARADEIGMA-ISOLATION-0001.03 |
| CBR-04 | V/Build/P1 · AC-1 | isolation checker | Add net.fhirfactory.harmonia:paradeigma-common dependency to disposable POM copy | Report that reverse edge and reject copy | checker result | PARADEIGMA-ISOLATION-0001.04 |
| CBR-05 | V/Build/P1 · AC-1 | isolation checker | Add simulationMode boolean to disposable production fixture | Reject named simulation flag | checker result | PARADEIGMA-ISOLATION-0001.05 |
| CBR-06 | V/Build/P1 · AC-1 | Paradeigma leaf | Build new subtree with clinical modules absent | Java artefacts build, Python remains outside Maven | reactor inventory | PARADEIGMA-ISOLATION-0001.06 |
| CBR-07 | V/Build/P2 · AC-2 | C validator | Validate R unmodified | Accept, no deployment | validation result | PARADEIGMA-CONFIG-0001.01 |
| CBR-08 | V/Build/P2 · AC-2 | C validator | Set deployment schemaVersion to 99 | Reject version | validation result | PARADEIGMA-CONFIG-0001.02 |
| CBR-09 | V/Build/P2 · AC-2 | C validator | Repeat workload id key with same value | Reject duplicate key | validation result | PARADEIGMA-CONFIG-0001.03 |
| CBR-10 | V/Build/P2 · AC-2 | C validator | Remove J1.AU binding | Reject missing domain | validation result | PARADEIGMA-CONFIG-0001.04 |
| CBR-11 | V/Build/P2 · AC-2 | C validator | Use unresolved trust reference missing-01 for B1 | Reject trust reference | validation result | PARADEIGMA-CONFIG-0001.05 |
| CBR-12 | V/Build/P2 · AC-2 | C validator | Assign B2.R.AU the B1.R.AU address and port | Reject collision | validation result | PARADEIGMA-CONFIG-0001.06 |
| CBR-13 | V/Build/P2 · AC-2 | C validator | Remove B3 and all its links | Reject two Bridges | validation result | PARADEIGMA-CONFIG-0001.07 |
| CBR-14 | V/Build/P2 · AC-2 | C validator | Select C as Interaction.01.RMI destination | Reject nonparticipant | validation result | PARADEIGMA-CONFIG-0001.08 |
| CBR-15 | V/Build/P2 · AC-2 | C validator | Set minimum and maximum body length to −1 | Reject byte range | validation result | PARADEIGMA-CONFIG-0001.09 |
| CBR-16 | V/Build/P2 · AC-2 | C validator | Set outstanding limit to configured capacity plus one | Reject over-capacity profile | validation result | PARADEIGMA-CONFIG-0001.10 |
| CBR-17 | V/Build/P2 · AC-2 | C validator | Set interval to 0 ms | Reject interval | validation result | PARADEIGMA-CONFIG-0001.11 |
| CBR-18 | V/Build/P2 · AC-2 | C validator | Set RMI deadline to −1 ms | Reject deadline | validation result | PARADEIGMA-CONFIG-0001.12 |
| CBR-19 | V/Build/P2 · AC-2 | C validator | Schedule B at A start + 5 s while A lasts 10 s | Reject overlap | validation result | PARADEIGMA-CONFIG-0001.13 |
| CBR-20 | V/Build/P1 · AC-2 | C renderer | Render R twice with reversed input list order and run Compose config | Identical normalised topology, 13 services, 78 endpoints, 18 routers and 18 WSS listeners | render and inventory | PARADEIGMA-DEPLOY-0001.01 |
| CBR-21 | V/Build/P1 · AC-2 | C renderer | Render R-small | Seven services, 42 endpoints, 18 routers and 18 WSS listeners | render and inventory | PARADEIGMA-DEPLOY-0001.02 |
| CBR-22 | V/Build/P1 · AC-2 | C renderer | Change generated B1 management port by one before launch | Reject drift before mutation | Control | PARADEIGMA-DEPLOY-0001.03 |
| CBR-23 | V/Build/P1 · AC-2 | C renderer | Render with secret file carrying sentinel FIXTURE-SECRET-71 | Read-only references only, no sentinel bytes in generated files or diagnostics | files and logs | PARADEIGMA-DEPLOY-0001.04 |
| CBR-24 | V/Build/P1 · AC-2 | C renderer | Inspect all R interface bindings and published ports | No Mesh listener on management or management listener on Mesh, no Docker socket in subjects | Compose inventory | PARADEIGMA-DEPLOY-0001.05 |
| CBR-25 | E/Bind/M2 · AC-3 | J1–J8 and B1–B3 | Start R and inventory CDI selections and actual class origins | One plant, Workshop and admission binding per JVM, supplied production providers only | State Auth | PARADEIGMA-BINDING-0001.01 |
| CBR-26 | E/Bind/M2 · AC-3 | P1 and P2 | Start R and inspect endpoint owners | Native package with six endpoint runners each, no JVM proxy | Link State | PARADEIGMA-BINDING-0001.02 |
| CBR-27 | E/Bind/M2 · AC-3 | all native Nodes | Compare observed domain views after establishment | 11 distinct configured native owners per column, no Python or C membership for baseline admission | View | PARADEIGMA-BINDING-0001.03 |
| CBR-28 | E/Bind/M2 · AC-3 | P1 and P2 | Inspect each established WSS association | One authenticated active crossing per domain and current generation | Gateway Link Auth | PARADEIGMA-BINDING-0001.04 |
| CBR-29 | X/Bind/M2 · AC-3 | P1.AU | In isolated launch replace P1.AU trust roots with unrelated test CA | No trusted crossing or admission under wrong trust | Auth Gateway | PARADEIGMA-BINDING-0001.05 |
| CBR-30 | X/Bind/M2 · AC-3 | J1.AU | Attempt Interaction.01.RMI with authenticated but explicitly denied operation entitlement | Record denial, no J2.AU handler entry under that attempt | Auth Dispatch | PARADEIGMA-BINDING-0001.06 |
| CBR-31 | N/Bind/M2 · AC-3 | J1.AU | Restore authorised R in fresh project and repeat Interaction.01.RMI | One matching J2.AU result under N rule | F R | PARADEIGMA-BINDING-0001.07 |
| CBR-32 | V/Exchange/P2 · AC-5 | all drivers | Generate two rounds twice under identical seeds, delay second run launch 3 s | Identical normalised slots, bodies and peers, 324 intents per source | Intent | PARADEIGMA-REPLAY-0001.01 |
| CBR-33 | V/Exchange/P2 · AC-5 | J1 driver | Increase only seed 1001 to 1002 | First rotation 30, other nine sequences identical | Intent | PARADEIGMA-REPLAY-0001.02 |
| CBR-34 | V/Exchange/P2 · AC-5 | C | Render fault choices twice with seed 701 then once with 702 using §7 rule | Same choices twice, third changes only fault choices | Control | PARADEIGMA-REPLAY-0001.03 |
| CBR-35 | V/Exchange/P2 · AC-5 | J1 driver | In offline pacing fixture occupy all 64 slots at ordinal 1 then release before ordinal 2 | One recorded refusal, ordinal 2 on original slot, zero retries | Intent Submit Outcome | PARADEIGMA-REPLAY-0001.04 |
| CBR-36 | V/Exchange/P2 · AC-5 | C | Withhold restoration confirmation until B is due in schedule fixture | Mark B skipped, no replacement action | Control | PARADEIGMA-REPLAY-0001.05 |
| CBR-37 | D/Record/P3 · AC-6 | J1 and P1 writers | Encode §6 intent 1 independently and cross-read both encodings | Identical typed fields after observer and boot normalisation | Collect | PARADEIGMA-EVIDENCE-0001.01 |
| CBR-38 | D/Record/P3 · AC-6 | B2 framework writer | After confirmed sync of sequence 1 kill writer before sequence 2 | Exact first line remains readable after restart under new boot | Collect | PARADEIGMA-EVIDENCE-0001.02 |
| CBR-39 | D/Record/P3 · AC-6 | B2 framework writer | After sync append bytes 7B 22 hex without newline then interrupt | Prefix preserved, incomplete tail quarantined unchanged | Collect | PARADEIGMA-EVIDENCE-0001.03 |
| CBR-40 | D/Record/P3 · AC-6 | C collector | Supply manifest for R and remove P2 functional stream | Identify missing writer, dependent results incomplete | Collect | PARADEIGMA-EVIDENCE-0001.04 |
| CBR-41 | D/Record/P3 · AC-6 | J1 writer | Return ENOSPC on append of second record in isolated storage fixture | Retain first synced line, expose loss and inhibit new faults | Collect Control | PARADEIGMA-EVIDENCE-0001.05 |
| CBR-42 | D/Record/P3 · AC-6 | all writer types | Offer exception detail FIXTURE-SECRET-71 and body bytes from worked trace | No body or sentinel in JSONL or logs, bounded reason only | Collect | PARADEIGMA-EVIDENCE-0001.06 |
| CBR-43 | D/Record/P3 · AC-6 | C collector | Supply one participant record relabelled as framework with wrong writer identity | Reject origin mismatch, no independent framework credit | Collect | PARADEIGMA-EVIDENCE-0001.07 |
| CBR-44 | E/Control/P1 · AC-3 | C | Before Mesh startup invoke inventory then query host with Mesh absent | C runs without Mesh, accurately reports unavailable services | Control Resource | PARADEIGMA-CONTROL-0001.01 |
| CBR-45 | X/Control/P1 · AC-3 | B1 adapter | Replay identical accepted status command ID twice | Second rejected without a second effect | Control | PARADEIGMA-CONTROL-0001.02 |
| CBR-46 | X/Control/P1 · AC-3 | B1 adapter | Present valid command for prior generation | Reject stale command | Control | PARADEIGMA-CONTROL-0001.03 |
| CBR-47 | X/Control/P1 · AC-3 | B1 adapter | Present B2-scoped command to B1 | Reject wrong target | Control | PARADEIGMA-CONTROL-0001.04 |
| CBR-48 | X/Control/P1 · AC-3 | B1 adapter | Use credential without management authority | Deny command | Control Auth | PARADEIGMA-CONTROL-0001.05 |
| CBR-49 | X/Control/P1 · AC-3 | B1 adapter | Set expiry one second before verified issue time | Reject expired command | Control | PARADEIGMA-CONTROL-0001.06 |
| CBR-50 | X/Control/P1 · AC-3 | C | Suppress management status in isolated control fixture before A | Inhibit new fault, retain unknown status | Control | PARADEIGMA-CONTROL-0001.07 |
| CBR-51 | X/Control/P1 · AC-3 | C | Use child fixture that emits no output and remains active for 6 s with 5 s budget | Bound wait, record timeout, inspect host before any repeat | Control Resource | PARADEIGMA-CONTROL-0001.08 |
| CBR-52 | N/Control/P1 · AC-3 | C and adapters | Capture management operation names throughout N | Only run controls and status, no payload, route hint or per-call command | Control | PARADEIGMA-CONTROL-0001.09 |
| CBR-53 | U/Control/P1 · AC-3 | C | Query Mgmt.Status for all live subjects in U | Management remains reachable independently of Mesh | Control | PARADEIGMA-CONTROL-0001.10 |
| CBR-54 | A/Control/P4 · AC-7 | C | Issue Fault.A(1,AU) after durable intent | One scoped abrupt action, no lifecycle stop | Control State | PARADEIGMA-REPEATER-0001.01 |
| CBR-55 | A/Control/P4 · AC-7 | B1.R.AU | Compare established router connections and new client admission with baseline | Existing service lost and listener unavailable independently of command receipt | Loss Router Link | PARADEIGMA-REPEATER-0001.02 |
| CBR-56 | A/Control/P4 · AC-7 | B1 | Compare boot, PID and Repeater lifecycle across A | Same JVM and Repeater lifecycle | State Resource | PARADEIGMA-REPEATER-0001.03 |
| CBR-57 | A/Control/P4 · AC-7 | B1 sibling resources | Inspect five other routers and six WSS listeners throughout A | No collateral infrastructure interruption | Router Gateway | PARADEIGMA-REPEATER-0001.04 |
| CBR-58 | AR/Control/P4 · AC-7 | C | Issue Restore.A(1,AU) after witnessed outage | Only selected router restored and independently listening | Control Restored Router | PARADEIGMA-REPEATER-0001.05 |
| CBR-59 | AR/Control/P4 · AC-7 | C and B1 adapter | Inspect all actions through AR | No explicit reconnect, discovery, reassessment or affinity operation | Control | PARADEIGMA-REPEATER-0001.06 |
| CBR-60 | B/Control/P4 · AC-8 | C | Issue Fault.B(2) with restart disabled | Runtime confirms abrupt termination without graceful sequence or automatic restart | Control Loss Resource | PARADEIGMA-BRIDGE-0001.01 |
| CBR-61 | B/Control/P4 · AC-8 | B2 | Compare B2 resources with pre-loss inventory | All six routers and six gateways unavailable with process absent | Loss Router Gateway Resource | PARADEIGMA-BRIDGE-0001.02 |
| CBR-62 | B/Control/P4 · AC-8 | B1 and B3 | Compare process generations and listeners during B | Survivors retain process identities and services | Resource Router Gateway | PARADEIGMA-BRIDGE-0001.03 |
| CBR-63 | BR/Control/P4 · AC-8 | C | Start B2 through Restore.B(2) | New process independently witnessed, Role and credential references identical | Control Restored Resource | PARADEIGMA-BRIDGE-0001.04 |
| CBR-64 | BR/Control/P4 · AC-8 | B2 | Compare component inventory after return | Fresh runtime Instances, no reuse of prior live identities | State Link | PARADEIGMA-BRIDGE-0001.05 |
| CBR-65 | BR/Control/P4 · AC-8 | C | Audit action history across B and BR | No assistance to distributed recovery | Control | PARADEIGMA-BRIDGE-0001.06 |
| CBR-66 | N/Record/P3+M1 · AC-9 | C | Compare first host sample with independent reading of same raw runtime snapshot | Exact CPU time, memory bytes, process count, network and storage counters after unit conversion, unavailable threads flagged | Resource | PARADEIGMA-OBSERVE-0001.01 |
| CBR-67 | N/Record/P3+M1 · AC-9 | all Nodes | Observe through first lease boundary without manual renewal | Record Heartbeat and renewal, absence or gaps separately from keepalives and functional work | Heartbeat Link State | PARADEIGMA-OBSERVE-0001.02 |
| CBR-68 | N/Record/P3+M1 · AC-9 | C | Compare ordered native views against raw per-observer lists | Report exact missing, extra and reordered members independently per column | View Collect | PARADEIGMA-OBSERVE-0001.03 |
| CBR-69 | N/Record/P3+M1 · AC-9 | C | Compare eligibility in both directions for all CSV N pairs | Record observed directional decisions or unavailable evidence without inference from connectivity | Route Link | PARADEIGMA-OBSERVE-0001.04 |
| CBR-70 | N/Record/P3+M1 · AC-9 | C | Reconcile admissions, joins, registrations and active crossings against exposed events | Attribute every available event to generation and domain, mark incomplete visibility | Auth Router Gateway View | PARADEIGMA-OBSERVE-0001.05 |
| CBR-71 | N/Close/P3 · AC-10 | C | Execute §7 baseline and reconcile scheduled N population | All 1,620 positive subjects independently witnessed for unqualified baseline | F R Collect | PARADEIGMA-INTEGRATION-0001.01 |
| CBR-72 | G/Close/P3 · AC-10 | C | Reconcile complete §7 timeline against fault intents | Both intended losses and returns witnessed in order, no overlapping interruption | Control Loss Restored | PARADEIGMA-INTEGRATION-0001.02 |
| CBR-73 | G/Close/P3 · AC-10 | C | Join run manifest and all required streams | Zero unexplained writer gaps, duplicate operation IDs, hidden retries or conflicting keys | Collect | PARADEIGMA-INTEGRATION-0001.03 |
| CBR-74 | G/Close/P3 · AC-10 | C | Regenerate reports from frozen run files offline twice | Same facts and chart series, unchanged input digests | Collect | PARADEIGMA-INTEGRATION-0001.04 |
| CBR-75 | T/Close/P4 · AC-10 | C | Terminate normally after BR | Owned services, workers, networks, mounts and ports released, raw files retained | Resource Collect | PARADEIGMA-CLEANUP-0001.01 |
| CBR-76 | T/Close/P4 · AC-10 | C | Abort launch immediately after first Bridge starts | Remove that project's partial resources only | Resource Control | PARADEIGMA-CLEANUP-0001.02 |
| CBR-77 | T/Close/P4 · AC-10 | C | Cancel during witnessed A | Reconcile target, restore when authorised before teardown, preserve unresolved effects | Control Restored Resource | PARADEIGMA-CLEANUP-0001.03 |
| CBR-78 | T/Close/P4 · AC-10 | C | Cancel with management unreachable in host fixture containing R and unrelated service | Inspect host independently, preserve unrelated service and unresolved state, no blind repeat | Control Resource | PARADEIGMA-CLEANUP-0001.04 |
| CBR-79 | G/Close/P3 · AC-11 | C run manifest | Compare candidate source and image digests to every submitted result | No evidence from a different candidate credited | manifest | PARADEIGMA-RELEASE-0001.01 |
| CBR-80 | G/Close/P3 · AC-11 | release review | Join all permanent active bindings to execution records | List every gap or blocker individually, no unconditional recommendation with missing gates | results | PARADEIGMA-RELEASE-0001.02 |
| CBR-81 | G/Close/P3 · AC-11 | release review | Compare integrated build, regression, security, conformance and System evidence to applicable Praxis gates | Explicit status and disposition for each missing check, Paradeigma recommendation separate from Mesh acceptance | review record | PARADEIGMA-RELEASE-0001.03 |

### Fault trace and independent observation requirements

Apply these AC-9 CBRs to C under Record/P3+M1 with the §7 protocol. Compare raw one-second samples and event boundaries to the resulting per-domain timelines. Preserve snapshots, interval bounds and attribution. Missing production visibility blocks positive proof even if C correctly identifies the gap.

| CBR | Context and related obligations | Trigger and required result | Test Points | Vector |
| --- | --- | --- | --- | --- |
| CBR-82 | A, CBR-54…57, IBR-A-* | At loss compare all 11 AU native Nodes' B1 links and registrations with B2/B3 and the other five columns. Mark 270 AU subjects potentially exposed and 1,350 other subjects as controls. Record actual path changes, independent of reported health. | TP.Loss, TP.Router, TP.Link, TP.State | PARADEIGMA-OBSERVE-0001.06 |
| CBR-83 | AR, CBR-58…59, IBR-AR-* | From listener return measure registration, view agreement, bidirectional eligibility, operational assessment and successful calls separately. Preserve unknown or right-censored intervals for every unestablished signal. | TP.Restored, TP.View, TP.Route, TP.Router, TP.State, F | PARADEIGMA-OBSERVE-0001.07 |
| CBR-84 | B, CBR-60…62, IBR-B-* | At B2 exit mark all six columns exposed. Compare B2 crossings with B1/B3 crossings and survivor-only paths. Record whether B2 disappears from each ordered view and whether each affected Python endpoint changes crossing. | TP.Loss, TP.View, TP.Gateway, TP.Link | PARADEIGMA-OBSERVE-0001.08 |
| CBR-85 | BR, CBR-63…65, IBR-BR-* | From process return compare old and new B2 identities in all columns. Report registration, association, routing, state and first positive calls independently, retaining stale observations and incomplete recovery. | TP.Restored, TP.Auth, TP.Router, TP.Gateway, TP.Route, TP.State, F | PARADEIGMA-OBSERVE-0001.09 |

No workload endpoint is deliberately stopped in A or B. In B the surviving routers and gateways are infrastructure controls. No participant pair is guaranteed unaffected. Use actual Link.Cross observations, never initial preference alone, to assign a crossing. A healthy report cannot replace a successful exchange.

## 6. Independent analysis oracle

Each row below is a CBR on C's offline analysis under D/Record/P3, AC-9. Read the specified immutable logical records through TP.Collect. Preserve the input, computed facts, rejected keys, output and raw digests. Match the stated facts exactly, regardless of file order. No output from the classifier under test supplies expected values.

**Record expansion.** Use schema version 1, run ORACLE, boot 1, epoch 1 and UTC origin 2026-01-01T00:00:00Z. Each numbered intent i uses operation (ORACLE,J1,1,i), J1.AU → J2.AU, Interaction.01.RMI except 6 which uses Interaction.01.NOTIFICATION. Body is the three ASCII bytes abc, digest `ba7816bf8f01cfea414140de5dae2223b00361a396177a9cb410ff61f20015ad`. Deadline = origin + 1000i + 100 ms. Within intent i, token t starting at 0 occurs at offset 1000i + 10t ms unless overridden with @ milliseconds relative to 1000i. Elapsed nanoseconds equal offset ms × 1,000,000. Use zero clock error unless varied. Assign contiguous sequence numbers from 1 per (source, observer, boot) in listed input order before mutation. This defines semantic fixture records independent of wire formatting.

| Token | Record source, observer and meaning |
| --- | --- |
| I, S, K, T, Y, W | Participant J1, respectively TP.Intent, TP.Submit, capacity rejection, wait timeout, valid matched reply, reply with 64 zero digest digits. Last four include the corresponding caller outcome. |
| A, E | Framework J1.AU admission or J2.AU explicit pre-dispatch expiry respectively. |
| D1, C1, D2, C2 | Participant J2, TP.Dispatch or successful TP.Complete for invocation 1 or 2 of the same listener L1. |
| H | Framework J2.AU successful TP.Return for the operation with the expected digest. |

Use the first eight rows together as the base corpus, in order, with no other functional records. Evaluate each condition individually. For 09 onward start from a fresh base unless a standalone input is specified. For infrastructure facts use framework observers J1.AU and J2.AU at origin + 1 s unless stated. External records use C. Bind units and relative times exactly as printed.

| Requirement | Input or single mutation | Required analytical fact | Vector |
| --- | --- | --- | --- |
| CBR-86 | 1 = I S A D1 C1 H Y | One confirmed remote completion and one valid echo | PARADEIGMA-ANALYSIS-0001.01 |
| CBR-87 | 2 = I K | Explicit local rejection before submission, zero accepted submissions | PARADEIGMA-ANALYSIS-0001.02 |
| CBR-88 | 3 = I S A E | Receiver expiry before dispatch at J2.AU, no inferred success | PARADEIGMA-ANALYSIS-0001.03 |
| CBR-89 | 4 = I S A D1 T@100 C1@130 | Timeout retained, late completion 30 ms after deadline | PARADEIGMA-ANALYSIS-0001.04 |
| CBR-90 | 5 = I S A T@100 | Accepted, timed out, remote effect unknown | PARADEIGMA-ANALYSIS-0001.05 |
| CBR-91 | 6 = I S | Notification submitted, remote delivery unknown, no reply expected | PARADEIGMA-ANALYSIS-0001.06 |
| CBR-92 | 7 = I S A D1 C1 D2 C2 | Two invocations, one excess delivery for L1 | PARADEIGMA-ANALYSIS-0001.07 |
| CBR-93 | 8 = I S A D1 C1 H W | Invalid checksum, zero valid echoes for 8, retain receiver completion | PARADEIGMA-ANALYSIS-0001.08 |
| CBR-94 | Append exact copy of intent 1 D1 including sequence | One ingestion duplicate, still one invocation for 1 | PARADEIGMA-ANALYSIS-0001.09 |
| CBR-95 | Append intent 1 C1 with identical key and status changed to rejection | Quarantine conflict, no unconditional completion verdict for 1 | PARADEIGMA-ANALYSIS-0001.10 |
| CBR-96 | Remove intent 1 D1 after sequencing | One J2 gap, completion record remains, dispatch evidence missing | PARADEIGMA-ANALYSIS-0001.11 |
| CBR-97 | Move intent 1 C1 UTC back 1 s leaving elapsed unchanged | Flag discontinuity, withhold cross-clock ordering, retain local sequence | PARADEIGMA-ANALYSIS-0001.12 |
| CBR-98 | Give intent 4 T and C1 independent ±20 ms uncertainty | Difference interval [−10,70] ms, late ordering indeterminate | PARADEIGMA-ANALYSIS-0001.13 |
| CBR-99 | Standalone TP.View lists [J1,J2,B1] and [J1,J2,B2] in AU | Equal sizes, disagreement on B1 and B2 | PARADEIGMA-ANALYSIS-0001.14 |
| CBR-100 | Same two views both [J1,J2,B1], TP.Route J1→J2 false, reverse true | View agreement, asymmetric eligibility | PARADEIGMA-ANALYSIS-0001.15 |
| CBR-101 | Add TP.State J1 OPERATIONAL at intent 5 timeout | Preserve state and failed wait independently | PARADEIGMA-ANALYSIS-0001.16 |
| CBR-102 | Add J1.AU TP.Link count 2 of 3 during intent 1 | Successful call with degraded redundancy | PARADEIGMA-ANALYSIS-0001.17 |
| CBR-103 | Mark TP.Auth J2.AU source unavailable for entire run | AUTH coverage unknown, never zero denials by inference | PARADEIGMA-ANALYSIS-0001.18 |
| CBR-104 | Standalone B2 TP.Restored at 10 s, J1.AU→B2.AU ineligible every second through 40 s, then end | No witnessed recovery, right-censored observation span 30 s | PARADEIGMA-ANALYSIS-0001.19 |
| CBR-105 | Change invocation 2 in intent 7 to registered listener L2 and kind of all records for 7 to MESSAGE | Two listener deliveries, zero excess per listener, acknowledgement unknown | PARADEIGMA-ANALYSIS-0001.20 |
| CBR-106 | Reverse file order and replay base offline twice | Eight unique intents, two wait timeouts, one excess delivery, one valid echo, identical normalised charts and raw digests | PARADEIGMA-ANALYSIS-0001.21 |
| CBR-107 | Standalone C TP.Resource J1 CPU total 2 s then 3 s over 2 s, RSS 1024 then 2048 bytes, network receive 100 then 160 bytes | 0.5 CPU cores average, peak sampled RSS 2048 bytes, 30 bytes/s receive | PARADEIGMA-ANALYSIS-0001.22 |
| CBR-108 | Assign intent 1 H and Y the same reply Parcel ID distinct from the request with valid correlation to original request, retaining ID and digest | Same single logical exchange, distinct parcel identities preserved | PARADEIGMA-ANALYSIS-0001.23 |

For .23 set request Parcel ID 101, H ID 102, Y observed reply ID 102 and both correlation references 101. Fixture numbers are logical opaque tokens. Never infer missing production parcel linkage from this example.

## 7. Short integrated protocol and actual evidence

1. Preflight R, pin approved inputs and inventory unrelated resources. Capture writer inventory for ten participant functional sources, thirteen subject framework sources and C external observations, including per-boot replacement files. Verify storage readback, separate management reachability, identity, available capacity and clock bounds. No injection with missing critical monitoring. Limit launch to 180 s and cleanup to 120 s.
2. Let W be the larger of 60 s and the next whole ten-second multiple strictly greater than the longest configured lease or assessment interval. Freeze W before launch. Sample once a second and capture transitions independently. Establish W seconds of N with confirmed positive coverage, current claims and all writers. If prerequisites fail, preserve gaps and stop dependent injection.
3. Seed 701 selects B1.R.AU then B2. For the offline seed comparator only, 702 selects B3.R.RM then B1. These are fixed test schedule inputs. Plan A at W relative to N start, subject to confirmed readiness. Persist command intent first. Time each 10 s outage from independently witnessed loss. Restore only the target. Observe AR and BR for at least W each from witnessed infrastructure return.
4. To allow for command latency, set B at 2W+70 s, reserving 30 s each to witness loss and restoration. Bound each witness wait at 30 s. If target state is unsafe or uncertain, suppress further injection, reconcile and record the missed slot. No rescheduling or blind repetition. End live observation by 3W+140 s and preserve censored intervals. Continue safe workload throughout, including between faults. Use separately reviewed clean runs for missed coverage.
5. Stop drivers, reconcile partial actions, inventory terminal resources against preflight, retain evidence and regenerate offline. Require zero unexplained missing writers, conflicting records, lost synchronised prefixes, duplicate operation IDs, concealed retries, unintended targets, control-path workload exchanges and unaccounted resources for an unqualified recommendation. Explicitly identified missing mandatory evidence still blocks its claim.
6. U is separate and pending disposition. If an approved context becomes available require an independently witnessed unavailable interval spanning a complete ten-second round plus the last deadline. Never substitute a single Bridge loss, network partition, simultaneous intentional outages or application simulation. No sustained 45-minute campaigns, BL-0016 acceptance or production SLA follows.

**Result record per vector.** In the applicable execution HCRL retain plan and matrix digests, BL revision, exact candidate, executable reference, run, vector, CBR or IBR, scenario, AC, actual logical and runtime bindings, inputs, expected assertions, observed facts by Test Point with raw file and record keys, timing uncertainty, verdicts, evidence gaps, blocking DR and disposition. Keep independent observations for every rerun. Unexecuted vectors start with no evidence or result. The static matrix is the denominator. Left join results by full vector and candidate, flag unexpected results and preserve missing rows. Roll up by requirement, AC, context, function, domain, direction and gate. Never count retired classifications as successes.

Keep append-only JSONL by writer and boot with UTC, monotonic elapsed time, unique run/source/observer/boot/sequence, reason codes and digest inventory. Capture sync boundaries, generation, command exit and independently observed effects. Retain required fields and explicit missingness from the [shared evidence contract](../../implementation/bl-0017-design.v000.001.md#shared-evidence-contract). Retain only safe metadata. For CBR-74 independently bucket by one-second elapsed intervals from N start. Count submissions by submit time and errors by observed outcome time. Compute p50 and p95 on completed acknowledged calls using sorted caller-local durations at one-based rank ceil(p × count), with p = 0.50 or 0.95. Empty buckets have no percentile. Compare each count and duration to the independent reduction and mark missing samples as gaps. Derived reports must show denominators, rates, error counts, latency distributions, per-observer recovery and resource series with gaps. Compare normalised outputs excluding only run-specific paths and report generation timestamps. Report observation overhead separately.

## 8. Coverage, blockers and Implementation Plan consequences

Per context the HLD yields 336 JVM→JVM, 96 JVM→Python, 96 Python→JVM and 12 Python→Python directed pairs across six domains. Three functions give 1,620 subjects per context. The CSV binds 9,720 IBRs and vectors across six contexts, plus four explicit X IBRs in §4. Sections 5–6 bind 108 CBRs and vectors. Total 9,832 active vectors across 15 cases. All are unexecuted. These are planned checks, no empirical coverage claim.

| Dependency | Unverified scope and decision needed |
| --- | --- |
| DR-2…5, DR-11 | Confirm independent governance, source and approved live provider, Topic, credential and policy bindings. Withhold live and release claims until applicable gates clear. |
| DR-7 | A and AR require legitimate isolated interruption and restoration. Their 3,240 rows remain gated. B and BR also depend on safe progression in the combined run. |
| DR-8/9 | Per context 36 Python→Python qualifications lack direct delivery, included in 324 Python-origin subjects needing current target resolution. No relay or C directory. |
| DR-10 | Each context has 540 MESSAGE subjects with positive echo unavailable. Preserve intended acknowledgement and separate Boolean observations. |
| DR-12/13 | Autonomous supervision and passive evidence remain unestablished. Counts cannot prove ordered views, every decision or per-operation correlation. Withhold affected assertions even when partial observations exist. |
| U | Seek Solution Architect direction on a safe complete-unavailability context for the 1,620 U subjects and CBR-53. No new outage mechanism authorised. |
| DR-14/15 | Review proposed verification inputs, timing and gates separately from later campaigns. Resolve temporal provenance before closure. |

CSV dependency numbers identify applicable DRs, U the additional context question. These overlap. Apply global prerequisites above as well. No test result resolves a production decision.

**Implementation Plan impact only.** Keep the [existing plan](../../implementation/bl-0017-implementation-plan.v000.001.md) and [earlier impact note](../../implementation/bl-0017-plan-impacts.v000.002.md). For 001 add immutable input and catalogue reconciliation (CBR-01…24). For 002 bind CBR-25…31 and live IBR prerequisites. For 003 expose per-slot and listener identity, point provenance and durability (CBR-32…43 and §4). For 004 correlate bounded control and infrastructure witnesses (CBR-44…65, 75…78). For 005 support independent corpus replay and per-observer timelines (CBR-66…70, 82…108). For 006 reconcile every binding, gaps and separate recommendations (CBR-71…81). Preserve focused review before progression. This specification assigns no implementation work.
