<!-- Copyright (c) 2026 Mark Hunter. SPDX-License-Identifier: GPL-3.0-or-later -->

# Paradeigma Mesh Network Test Bed · Test Plan 000.006

**Consequential revision for review.** [DR-14.01](../../design/review/paradeigma-0.1.0/hcrl-paradeigma-0.1.0-001.pending.md#dr-14-01) establishes the separate Category C run and continuous network separation. Integrated feasibility remains to be demonstrated. [DR-14](../../design/review/paradeigma-0.1.0/hcrl-paradeigma-0.1.0-001.pending.md#dr-14) accepts the short protocol with qualifications. Execution and release acceptance require separate authority. [DR-10](../../design/review/paradeigma-0.1.0/hcrl-paradeigma-0.1.0-001.pending.md#dr-10) corrects Paradeigma verification while preserving the production MESSAGE contract. No tests have been executed under this revision.

## 1. Purpose and scope

Can an operator tell what happened to a particular call when a Bridge fails? The answer depends on independent observations from the caller, receiver, framework and host. This plan verifies the bed that produces those observations. An accurately recorded outage can demonstrate sound observation while leaving delivery unproven.

[BL-0017 000.004](../../backlog/BacklogItem-0017-Paradeigma-Mesh-Network-Test-Bed.v000.004.md) defines the work. The [High-Level Design 000.004](../../implementation/bl-0017-design.v000.004.md) defines owners, endpoints, paths and Test Points. The reference project has eight JVM participants (J1–J8), two native Python participants (P1–P2) and three Bridges (B1–B3). C is the external Java Conductor. Each domain has its own native Cluster. Python participates through gateways. C never joins.

**Start with the assigned case.** Each link leads to a procedure with its own vector assertions. Follow a requirement link for its authoritative wording or a fixture link for exact input construction. A vector names a permanent condition. Each execution produces a separate result.

| Test Case | Purpose | Vectors |
| --- | --- | --- |
| [PARADEIGMA-ISOLATION-0001](#paradeigma-isolation-0001) | Keep the simulation leaf independent | 6 |
| [PARADEIGMA-CONFIG-0001](#paradeigma-config-0001) | Reject invalid inputs before deployment | 13 |
| [PARADEIGMA-DEPLOY-0001](#paradeigma-deploy-0001) | Render the declared topology and protect its boundaries | 5 |
| [PARADEIGMA-BINDING-0001](#paradeigma-binding-0001) | Establish real participants and enforce admission | 7 |
| [PARADEIGMA-TRAFFIC-0001](#paradeigma-traffic-0001) | Verify directed exchanges under changing Mesh conditions | 9,727 |
| [PARADEIGMA-REPLAY-0001](#paradeigma-replay-0001) | Reproduce planned work and safe fault schedules | 5 |
| [PARADEIGMA-EVIDENCE-0001](#paradeigma-evidence-0001) | Preserve attributable observations through interruption | 7 |
| [PARADEIGMA-CONTROL-0001](#paradeigma-control-0001) | Keep management independent and reject unsafe commands | 10 |
| [PARADEIGMA-REPEATER-0001](#paradeigma-repeater-0001) | Interrupt and restore one router without stopping its Bridge | 6 |
| [PARADEIGMA-BRIDGE-0001](#paradeigma-bridge-0001) | Terminate and restart a complete Bridge | 6 |
| [PARADEIGMA-OBSERVE-0001](#paradeigma-observe-0001) | Distinguish connectivity, eligibility and functional recovery | 9 |
| [PARADEIGMA-ANALYSIS-0001](#paradeigma-analysis-0001) | Classify outcomes against independent expected facts | 31 |
| [PARADEIGMA-INTEGRATION-0001](#paradeigma-integration-0001) | Demonstrate the complete short verification run | 4 |
| [PARADEIGMA-CLEANUP-0001](#paradeigma-cleanup-0001) | Release owned resources after normal or interrupted operation | 4 |
| [PARADEIGMA-RELEASE-0001](#paradeigma-release-0001) | Reconcile the exact candidate and its verification record | 3 |

## 2. Verification contexts

### Scenarios

The short codes are lookup keys for the [vector index](paradeigma-mesh-vectors.v000.004.csv). Each case describes its operating circumstances in words.

| ID | Initial circumstances and event |
| --- | --- |
| V | Clean source or input workspace, no services. Build, validate or render without launch. |
| E | Fresh isolated reference project. Start approved images with empty run directories and establish identities. |
| N | Established reference deployment, no planned outage. Run the positive workload and observe actual framework supervision. |
| A | N established. Abruptly interrupt B1.R.AU.GossipRouter alone. Witness lost service while B1 lives. |
| AR | A witnessed. Restore that resource alone and observe from independent listener return. |
| B | Restored infrastructure and safe injection state. Abruptly terminate B2 without graceful shutdown or automatic restart. |
| BR | B witnessed. Start B2 with unchanged Role configuration and credential mounts. Observe from new process start. |
| U | Separate context with live drivers, prior identities, functioning management and independently established complete Mesh unavailability. In a separate Category C run disconnect all thirteen Mesh attachments through Docker and retain confirmed loss for W. |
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

P1–P4 below are requirement references. In a Node name such as P1.AU, P1 denotes the Python participant.

| ID | Owner and obligation |
| --- | --- |
| P1 | Paradeigma preserves production isolation, continuous separation of Mesh and management, authenticated management, least authority and safe output. |
| P2 | Paradeigma reproduces intent, bounds work and never conceals failure by retries or intervention. |
| P3 | Paradeigma preserves attributable observations, committed data, uncertainty and independent regeneration. |
| P4 | Paradeigma targets only authorised infrastructure, reconciles effects and releases owned resources. |
| M1 | Mechane owns actual transport, admission, routing, Heartbeat, detection and distributed recovery. Measure connectivity, ordered views, eligibility, state, latency, loss and recovery per observer. No new availability, performance or recovery limit. |
| M2 | Existing Foundation lifecycle and Themis enforcement apply at governed bindings. No fixture dispensation or new production security policy. |

## 3. Component behaviour requirements

Each requirement has one authoritative definition. The cases in §5 link to the definitions they exercise. These are the reusable obligations of the bed and its verification controls. They apply across all named owners in the relevant cases. Failure of one required owner cannot be offset by success elsewhere.

### Keep the simulation leaf independent

<a id="cbr-isolation-001"></a>
**CBR-ISOLATION-001 — Production isolation**

Production builds and code shall remain independent of Paradeigma and free of simulation behaviour.

<a id="cbr-isolation-002"></a>
**CBR-ISOLATION-002 — Build boundaries**

The test bed shall build independently of clinical implementations and keep the standalone Conductor independent of Mesh and the Docker Java SDK.

<a id="cbr-isolation-003"></a>
**CBR-ISOLATION-003 — Detection of forbidden coupling**

Isolation checks shall reject prohibited dependency edges and simulation flags.

### Reject invalid inputs before deployment

<a id="cbr-config-001"></a>
**CBR-CONFIG-001 — Deployment validation**

The Conductor shall validate the supplied deployment schema before deployment, accept supported complete settings and reject invalid schemas, ownership, trust, population or network bindings before deployment.

<a id="cbr-config-002"></a>
**CBR-CONFIG-002 — Workload validation**

The Conductor shall reject ambiguous workload documents and accept only authorised, addressable peer relationships and workload bounds compatible with the configured capacity.

<a id="cbr-config-003"></a>
**CBR-CONFIG-003 — Scenario validation**

The Conductor shall reject overlapping intentional outages before changing resources.

### Render the declared topology and protect its boundaries

<a id="cbr-deploy-001"></a>
**CBR-DEPLOY-001 — Topology fidelity**

The renderer shall derive a repeatable service and resource inventory from the declared population independently of input order.

<a id="cbr-deploy-002"></a>
**CBR-DEPLOY-002 — Deployment integrity**

The Conductor shall prevent launch when generated material has drifted.

<a id="cbr-deploy-003"></a>
**CBR-DEPLOY-003 — Network and credential isolation**

Rendering shall restrict credentials to read-only references and keep management, Mesh and host control paths separate.

### Establish real participants and enforce admission

<a id="cbr-binding-001"></a>
**CBR-BINDING-001 — Runtime composition**

Each participant and Bridge shall use its approved native or JVM implementation with the prescribed ownership and provider bindings.

<a id="cbr-binding-002"></a>
**CBR-BINDING-002 — Membership and access**

The baseline shall distinguish actual native membership from authenticated bridged participation in every domain.

<a id="cbr-binding-003"></a>
**CBR-BINDING-003 — Authorised dispatch**

Only a trusted, authorised caller may reach a registered operation. The authorised positive control shall reach the intended handler.

### Reproduce planned work and safe fault schedules

<a id="cbr-replay-001"></a>
**CBR-REPLAY-001 — Independent repeatability**

Given identical inputs and seeds the planners shall reproduce the same relative intentions. A seed change shall affect only its own stream.

<a id="cbr-replay-002"></a>
**CBR-REPLAY-002 — Bounded submission**

A driver shall record capacity refusal without resampling, retry or displacement of later work.

<a id="cbr-replay-003"></a>
**CBR-REPLAY-003 — Safe scheduling**

The Conductor shall suppress a scheduled outage when prior restoration is unconfirmed and preserve the missed intention.

### Preserve attributable observations through interruption

<a id="cbr-evidence-001"></a>
**CBR-EVIDENCE-001 — Evidence attribution**

Java and Python shall agree on typed records and the collector shall preserve distinct, verifiable writer origins.

<a id="cbr-evidence-002"></a>
**CBR-EVIDENCE-002 — Committed data**

A writer interruption shall preserve the synchronised prefix and leave any incomplete tail identifiable without altering the original.

<a id="cbr-evidence-003"></a>
**CBR-EVIDENCE-003 — Loss visibility**

The collector shall identify missing observations and writers shall expose storage failure. Endangered evidence integrity shall inhibit further faults.

<a id="cbr-evidence-004"></a>
**CBR-EVIDENCE-004 — Safe output**

Every writer shall exclude bodies, secrets and unchecked diagnostics from records and logs.

### Keep management independent and reject unsafe commands

<a id="cbr-control-001"></a>
**CBR-CONTROL-001 — Independent control**

The Conductor shall inspect available resources without Mesh service. Management shall carry run control and status only and remain available through Mesh loss. No Mesh communications may ever traverse the Test Management Network, including functional exchanges, discovery, registration, Heartbeat or recovery.

<a id="cbr-control-002"></a>
**CBR-CONTROL-002 — Command authority**

Management adapters shall reject replayed, stale, mistargeted, expired and unauthorised commands without target effects.

<a id="cbr-control-003"></a>
**CBR-CONTROL-003 — Command uncertainty**

The Conductor shall bound control operations and reconcile unknown effects before further intervention.

### Interrupt and restore one router without stopping its Bridge

<a id="cbr-repeater-001"></a>
**CBR-REPEATER-001 — Individual interruption**

The Conductor shall interrupt only the selected router abruptly and distinguish actual service loss from command acceptance.

<a id="cbr-repeater-002"></a>
**CBR-REPEATER-002 — Sibling continuity**

The containing JVM, Repeater lifecycle and other Bridge resources shall remain operational during the isolated resource fault.

<a id="cbr-repeater-003"></a>
**CBR-REPEATER-003 — Individual restoration**

The Conductor shall restore only the selected router and independently witness service return.

<a id="cbr-repeater-004"></a>
**CBR-REPEATER-004 — Recovery ownership**

Control actions shall leave discovery, reconnect, affinity, eligibility and operational assessment to Mechane after either fault.

### Terminate and restart a complete Bridge

<a id="cbr-bridge-001"></a>
**CBR-BRIDGE-001 — Whole-Bridge interruption**

The Conductor shall terminate the selected Bridge abruptly without graceful shutdown or automatic restart and establish loss across all its domains.

<a id="cbr-bridge-002"></a>
**CBR-BRIDGE-002 — Survivor continuity**

Other Bridge processes and their services shall survive the targeted interruption.

<a id="cbr-bridge-003"></a>
**CBR-BRIDGE-003 — Replacement identity**

The returning Bridge shall retain its configured Roles and credentials while acquiring fresh process and component identities.

### Distinguish connectivity, eligibility and functional recovery

<a id="cbr-observe-001"></a>
**CBR-OBSERVE-001 — External measurements**

The Conductor shall faithfully report external resource measurements, units and unavailable values.

<a id="cbr-observe-002"></a>
**CBR-OBSERVE-002 — Passive framework observation**

Observers shall independently preserve actual supervision, ordered views, registration, admission, crossing and directional route facts with visibility limits.

<a id="cbr-observe-003"></a>
**CBR-OBSERVE-003 — Fault exposure**

The Conductor shall attribute exposure by failed resource, domain and observed path while retaining independent controls.

<a id="cbr-observe-004"></a>
**CBR-OBSERVE-004 — Recovery intervals**

Analysis shall measure restoration and each distributed recovery signal independently, retaining unresolved and censored intervals.

### Classify outcomes against independent expected facts

<a id="cbr-analysis-001"></a>
**CBR-ANALYSIS-001 — Operation classification**

Offline analysis shall distinguish local refusal, expiry, timeout, observed completion and return validity, preserving unknown remote effects. For MESSAGE it shall distinguish confirmed positive and negative acknowledgements, witnessed non-receipt and communication failure with uncertain processing. A negative reports aggregate failure. A Boolean false alone cannot establish that report or actual destination failure.

<a id="cbr-analysis-002"></a>
**CBR-ANALYSIS-002 — Multiplicity**

Analysis shall distinguish repeated ingestion, repeated invocation of one listener and legitimate listener fan-out.

<a id="cbr-analysis-003"></a>
**CBR-ANALYSIS-003 — Evidence integrity**

Analysis shall surface conflicting records, missing sequences and unavailable sources without inventing evidence.

<a id="cbr-analysis-004"></a>
**CBR-ANALYSIS-004 — Temporal uncertainty**

Analysis shall preserve clock discontinuities and withhold event order when uncertainty intervals overlap.

<a id="cbr-analysis-005"></a>
**CBR-ANALYSIS-005 — Independent recovery facts**

Analysis shall preserve disagreements among views, eligibility, redundancy, state and actual work and mark incomplete recovery.

<a id="cbr-analysis-006"></a>
**CBR-ANALYSIS-006 — Stable regeneration**

Offline processing shall yield identical facts and normalised series from equivalent inputs independent of file order.

<a id="cbr-analysis-007"></a>
**CBR-ANALYSIS-007 — Resource arithmetic**

Analysis shall derive resource consumption using the measured interval and declared units.

<a id="cbr-analysis-008"></a>
**CBR-ANALYSIS-008 — Operation correlation**

The collector shall correlate request and reply lineage without treating distinct Parcel identities as separate logical operations. For MESSAGE it shall independently reconcile each listener’s validation and outcome, framework aggregate and caller evidence, preserving conflicts and missing links.

### Demonstrate the complete short verification run

<a id="cbr-integration-001"></a>
**CBR-INTEGRATION-001 — Positive baseline**

The integrated bed shall establish each directed functional capability before intentional faults.

<a id="cbr-integration-002"></a>
**CBR-INTEGRATION-002 — Fault sequence**

The Conductor shall preserve the intended order and separately witness the A/B losses and returns without overlap. In a separate Category C run it shall independently confirm full Mesh loss before observing a complete W and restore the original attachments without replacing processes or directing recovery.

<a id="cbr-integration-003"></a>
**CBR-INTEGRATION-003 — Run integrity**

The integrated record shall account for expected writers, operations and attempts without hidden retries or contradictory keys.

<a id="cbr-integration-004"></a>
**CBR-INTEGRATION-004 — Independent reconstruction**

The reports shall reproduce independently derived facts and series offline without modifying source observations.

### Release owned resources after normal or interrupted operation

<a id="cbr-cleanup-001"></a>
**CBR-CLEANUP-001 — Resource release**

The Conductor shall release owned resources after complete or partial startup, preserving evidence and unrelated resources.

<a id="cbr-cleanup-002"></a>
**CBR-CLEANUP-002 — Interrupted cleanup**

Cancellation shall reconcile outstanding effects, restore infrastructure where authorised and retain uncertainty when control is lost.

### Reconcile the exact candidate and its verification record

<a id="cbr-release-001"></a>
**CBR-RELEASE-001 — Candidate identity**

The review shall credit only results attributable to the exact candidate.

<a id="cbr-release-002"></a>
**CBR-RELEASE-002 — Review completeness**

The review shall disclose every missing vector and required gate and distinguish Paradeigma readiness from production acceptance. It shall preserve the bounded scope of the initial verification in both verification and acceptance evidence.

## 4. Interaction behaviour requirements

Select the function of the directed Interaction first. Apply the common and situational rules wherever their stated conditions hold. Changing the pair of Nodes changes the binding without creating a new behavioural definition.

<a id="ibr-rmi-001"></a>
**IBR-RMI-001 — Request and response**

*Every qualified RMI Interaction.* Under normal conditions the selected operation shall execute once at the identified destination and return its correlated result. A successful response shall carry the original operation identity and independently recomputed checksum.

<a id="ibr-message-001"></a>
**IBR-MESSAGE-001 — Aggregate acknowledgement**

*Every qualified MESSAGE Interaction.* The destination shall account for each applicable listener. Each listener shall independently validate the Test Operation Identifier and recompute and check the payload checksum before success. A positive aggregate requires at least one applicable listener and successful handling by all. Any rejection or failure precludes a positive aggregate. The source shall record the actual Boolean aggregate when received, without functional echo, and preserve any failure to obtain it.

<a id="ibr-notification-001"></a>
**IBR-NOTIFICATION-001 — One-way delivery**

*Every qualified NOTIFICATION Interaction.* The destination shall handle delivered work independently. The source shall not await a functional reply or infer delivery from local send completion.

<a id="ibr-submit-001"></a>
**IBR-SUBMIT-001 — Autonomous work**

*All directed functions in live operation.* The source shall record intent, address the current peer through the actual Mesh and attempt the scheduled work without substitution, assistance or application retry.

<a id="ibr-validate-001"></a>
**IBR-VALIDATE-001 — Integrity and authority**

*All functions at their applicable receiving boundaries.* The destination shall validate the authenticated context and envelope before success. The source shall reject mismatched RMI echoes and miscorrelated responses. Expired work shall not reach a listener at a boundary that detects expiry.

<a id="ibr-outcome-001"></a>
**IBR-OUTCOME-001 — Uncertain effect**

*All functions when work is refused, interrupted or incompletely observed.* The bed shall preserve the actual stages reached and distinguish failure to obtain a result from absence of remote effect, retaining late outcomes.

<a id="ibr-loss-001"></a>
**IBR-LOSS-001 — Reduced redundancy**

*All functions during individual router or Bridge loss.* Participants shall maintain the submission policy and record the actual result against the witnessed exposure, including surviving paths and refusals.

<a id="ibr-return-001"></a>
**IBR-RETURN-001 — Infrastructure restored**

*All functions after either resource returns.* Fresh work shall expose actual eligibility and delivery separately from service return without forcing route changes. Missing recovery shall remain visible.

<a id="ibr-unavailable-001"></a>
**IBR-UNAVAILABLE-001 — Complete loss of communication**

*All functions during independently established total unavailability.* The source shall preserve attempted work and refusal or uncertainty. Apparent success shall be reconciled against interval evidence before any conclusion.

## 5. Test Cases

Each vector has its own outcome. A row passes when its observations establish all stated assertions. A demonstrated contradiction fails that assertion. Missing proof remains unresolved. In evidence columns, names such as Control denote the corresponding HLD Test Point, here TP.Control, at the stated subject.

<a id="paradeigma-isolation-0001"></a>
### PARADEIGMA-ISOLATION-0001 — Keep the simulation leaf independent

A production build must remain usable without the simulation leaf. This offline build review also checks that the Conductor can run independently of Mesh. It covers production isolation and least dependency under AC-1.

**Context.** Build without deployment. Production isolation (P1) applies to both clean sources and disposable violations.

**Behaviour requirements**

- [Production isolation (CBR-ISOLATION-001)](#cbr-isolation-001)
- [Build boundaries (CBR-ISOLATION-002)](#cbr-isolation-002)
- [Detection of forbidden coupling (CBR-ISOLATION-003)](#cbr-isolation-003)

**Before starting.** Start with the frozen reactor, production sources and a disposable copy for negative controls. No running services are needed. Identify production modules before inspecting transitive edges.

**Procedure.** Build the production and test-bed paths separately. Inspect effective dependencies, imports, flags, packaged classes and the Conductor classpath. Then introduce each forbidden example in its own copy and repeat the check.

**Evidence and decision.** Keep build outputs, effective graphs, archive listings and checker diagnostics. Pass only when the clean boundaries hold and both planted violations are detected. These are static observations with no runtime Test Point. Missing build inputs leave the affected check unresolved.

| Vector | Subject | Action or variation | Pass condition | Evidence |
| --- | --- | --- | --- | --- |
| PARADEIGMA-ISOLATION-0001.01 | production reactor | Build without Paradeigma and inspect effective graphs and archives | No Paradeigma dependency or packaged simulation class | graph and archive listing |
| PARADEIGMA-ISOLATION-0001.02 | production source | Scan imports and simulation flags against Invariant 1 | Zero reverse imports or simulation branches | source findings |
| PARADEIGMA-ISOLATION-0001.03 | C | Inspect resolved runtime classpath | No Mesh, clinical module or Docker Java SDK | classpath |
| PARADEIGMA-ISOLATION-0001.04 | isolation checker | Add net.fhirfactory.harmonia:paradeigma-common dependency to disposable POM copy | Report that reverse edge and reject copy | checker result |
| PARADEIGMA-ISOLATION-0001.05 | isolation checker | Add simulationMode boolean to disposable production fixture | Reject named simulation flag | checker result |
| PARADEIGMA-ISOLATION-0001.06 | Paradeigma leaf | Build new subtree with clinical modules absent | Java artefacts build, Python remains outside Maven | reactor inventory |

<a id="paradeigma-config-0001"></a>
### PARADEIGMA-CONFIG-0001 — Reject invalid inputs before deployment

A malformed input must be rejected before the Conductor touches deployment resources. This offline validation case covers deployment, workload and fault configuration under AC-2, including deterministic rejection of unsafe work.

**Context.** Validate the reference project R before launch. Bounded work (P2) includes rejecting an unsafe schedule. B1 and B2 are Bridges. AU denotes Audit.

**Behaviour requirements**

- [Deployment validation (CBR-CONFIG-001)](#cbr-config-001)
- [Workload validation (CBR-CONFIG-002)](#cbr-config-002)
- [Scenario validation (CBR-CONFIG-003)](#cbr-config-003)

**Before starting.** Use the valid [reference inputs](#reference) with schema version 1, all 13 services, 32-byte work and a 50 ms slot interval. Capture a clean resource inventory. No live providers are needed.

**Procedure.** Validate the unchanged set first. For each remaining vector start again from that set and change only the listed field or relationship. Invoke validation, inspect the diagnostic and compare inventory. Revalidate the unchanged control.

**Evidence and decision.** Retain the exact inputs, field-specific safe diagnostic and before/after inventory. The valid control must remain accepted. Each invalid variation must be rejected without launch or resource mutation. Static checks do not establish live provider compatibility.

| Vector | Subject | Action or variation | Pass condition | Evidence |
| --- | --- | --- | --- | --- |
| PARADEIGMA-CONFIG-0001.01 | C validator | Validate R unmodified | Accept, no deployment | validation result |
| PARADEIGMA-CONFIG-0001.02 | C validator | Set deployment schemaVersion to 99 | Reject version | validation result |
| PARADEIGMA-CONFIG-0001.03 | C validator | Repeat workload id key with same value | Reject duplicate key | validation result |
| PARADEIGMA-CONFIG-0001.04 | C validator | Remove J1.AU binding | Reject missing domain | validation result |
| PARADEIGMA-CONFIG-0001.05 | C validator | Use unresolved trust reference missing-01 for B1 | Reject trust reference | validation result |
| PARADEIGMA-CONFIG-0001.06 | C validator | Assign B2.R.AU the B1.R.AU address and port | Reject collision | validation result |
| PARADEIGMA-CONFIG-0001.07 | C validator | Remove B3 and all its links | Reject two Bridges | validation result |
| PARADEIGMA-CONFIG-0001.08 | C validator | Select C as Interaction.01.RMI destination | Reject nonparticipant | validation result |
| PARADEIGMA-CONFIG-0001.09 | C validator | Set minimum and maximum body length to −1 | Reject byte range | validation result |
| PARADEIGMA-CONFIG-0001.10 | C validator | Set outstanding limit to configured capacity plus one | Reject over-capacity profile | validation result |
| PARADEIGMA-CONFIG-0001.11 | C validator | Set interval to 0 ms | Reject interval | validation result |
| PARADEIGMA-CONFIG-0001.12 | C validator | Set RMI deadline to −1 ms | Reject deadline | validation result |
| PARADEIGMA-CONFIG-0001.13 | C validator | Schedule B2 termination five seconds into a ten-second B1 Audit router outage | Reject overlap | validation result |

<a id="paradeigma-deploy-0001"></a>
### PARADEIGMA-DEPLOY-0001 — Render the declared topology and protect its boundaries

The operator needs a reproducible Compose deployment that isolates management traffic and credentials. This offline rendering case checks topology fidelity and isolation under AC-2.

**Context.** Render only. Network and credential isolation (P1) applies to the full reference project R and the reduced R-small project.

**Behaviour requirements**

- [Topology fidelity (CBR-DEPLOY-001)](#cbr-deploy-001)
- [Deployment integrity (CBR-DEPLOY-002)](#cbr-deploy-002)
- [Network and credential isolation (CBR-DEPLOY-003)](#cbr-deploy-003)

**Before starting.** Start from the [reference inputs](#reference). The full project has eight Java participants, two Python participants and three Bridges. The small project retains J1, J2, P1, P2 and all Bridges. Neither project is launched.

**Procedure.** Render fresh files, validate Compose configuration and compare services and domain resources with the declared owners. For the drift check change the generated B1 management port from 9443 to 9444 before the launch check. Inspect credential mounts and both network bindings. For .05 compare addresses, aliases, routes, network options and published ports to the frozen owner manifest. Reject fallback through management. Confirm actual isolation separately during live integration.

**Evidence and decision.** Keep sanitised rendered files, comparison inventories and rejection diagnostics. Pass each row on its stated inventory or rejection, with no launch on drift. The smaller rendering demonstrates configurability only. A fourth Bridge has no named reference binding.

| Vector | Subject | Action or variation | Pass condition | Evidence |
| --- | --- | --- | --- | --- |
| PARADEIGMA-DEPLOY-0001.01 | C renderer | Render R twice with reversed input list order and run Compose config | Identical normalised topology, 13 services, 78 endpoints, 18 routers and 18 WSS listeners | render and inventory |
| PARADEIGMA-DEPLOY-0001.02 | C renderer | Render R-small | Seven services, 42 endpoints, 18 routers and 18 WSS listeners | render and inventory |
| PARADEIGMA-DEPLOY-0001.03 | C renderer | Change generated B1 management port by one before launch | Reject drift before mutation | Control |
| PARADEIGMA-DEPLOY-0001.04 | C renderer | Render with secret file carrying sentinel FIXTURE-SECRET-71 | Read-only references only, no sentinel bytes in generated files or diagnostics | files and logs |
| PARADEIGMA-DEPLOY-0001.05 | C renderer | Inspect all reference interface bindings and published ports | No Mesh listener on management or management listener on Mesh, no Docker socket in subjects | Compose inventory |

<a id="paradeigma-binding-0001"></a>
### PARADEIGMA-BINDING-0001 — Establish real participants and enforce admission

At startup a healthy-looking service can still have the wrong owner, credential or Cluster membership. Verify real composition and policy enforcement across the eight JVM plants, two Python participants and three Bridges under AC-3.

**Context.** Establish participants, test denied admission, then repeat with normal authority. Existing Foundation and Themis enforcement (M2) applies throughout. J1.AU and J2.AU are the first two JVM Audit endpoints.

**Behaviour requirements**

- [Runtime composition (CBR-BINDING-001)](#cbr-binding-001)
- [Membership and access (CBR-BINDING-002)](#cbr-binding-002)
- [Authorised dispatch (CBR-BINDING-003)](#cbr-binding-003)

**Before starting.** Use a fresh [reference deployment](#reference), approved providers and trust material, empty run directories and independent management. Start with all six domains and one owned listener for each destination and function.

**Procedure.** Inspect actual class origins and bindings. Compare each native view with the eight JVM and three Bridge owners. Observe each Python crossing separately. Isolate the trust and denial controls, then restore the approved configuration and call J1.AU to J2.AU again.

**Evidence and decision.** Keep TP.State, TP.Link, TP.View, TP.Gateway and TP.Auth observations and both peers’ dispatch and result records. Denial needs proof of no handler entry. The positive RMI requires one completion and matched identity and checksum. DR-11 gates composition and DR-13 limits passive proof. Counts alone cannot establish identity.

| Vector | Subject | Action or variation | Pass condition | Evidence |
| --- | --- | --- | --- | --- |
| PARADEIGMA-BINDING-0001.01 | J1–J8 and B1–B3 | Start the reference project and inventory CDI selections and actual class origins | One plant, Workshop and admission binding per JVM, supplied production providers only | State Auth |
| PARADEIGMA-BINDING-0001.02 | P1 and P2 | Start the reference project and inspect endpoint owners | Native package with six endpoint runners each, no JVM proxy | Link State |
| PARADEIGMA-BINDING-0001.03 | all native Nodes | Compare observed domain views after establishment | 11 distinct configured native owners per column, no Python or C membership for baseline admission | View |
| PARADEIGMA-BINDING-0001.04 | P1 and P2 | Inspect each established WSS association | One authenticated active crossing per domain and current generation | Gateway Link Auth |
| PARADEIGMA-BINDING-0001.05 | P1.AU | In isolated launch replace P1.AU trust roots with unrelated test CA | No trusted crossing or admission under wrong trust | Auth Gateway |
| PARADEIGMA-BINDING-0001.06 | J1.AU | Attempt Interaction.01.RMI with authenticated but explicitly denied operation entitlement | Record denial, no J2.AU handler entry under that attempt | Auth Dispatch |
| PARADEIGMA-BINDING-0001.07 | J1.AU | Restore the authorised reference configuration in fresh project and repeat Interaction.01.RMI | One matching J2.AU result with a matching identity and checksum | Caller, receiver and reply |

<a id="paradeigma-traffic-0001"></a>
### PARADEIGMA-TRAFFIC-0001 — Verify directed exchanges under changing Mesh conditions

A caller and a remote listener can disagree about the same operation. Verify the exact directed function under normal service, loss of redundancy, infrastructure return and complete unavailability. AC-4 requires bounded autonomous work and independent outcome evidence across all six domains.

**Context.** Exercise each directed exchange with bounded work (P2) and attributable evidence (P3). Observe Mechane routing and recovery (M1) independently. J1–J8 are JVM participants, P1–P2 Python clients and B1–B3 Bridges.

**Behaviour requirements**

- [Request and response (IBR-RMI-001)](#ibr-rmi-001)
- [Aggregate acknowledgement (IBR-MESSAGE-001)](#ibr-message-001)
- [One-way delivery (IBR-NOTIFICATION-001)](#ibr-notification-001)
- [Autonomous work (IBR-SUBMIT-001)](#ibr-submit-001)
- [Integrity and authority (IBR-VALIDATE-001)](#ibr-validate-001)
- [Uncertain effect (IBR-OUTCOME-001)](#ibr-outcome-001)
- [Reduced redundancy (IBR-LOSS-001)](#ibr-loss-001)
- [Infrastructure restored (IBR-RETURN-001)](#ibr-return-001)
- [Complete loss of communication (IBR-UNAVAILABLE-001)](#ibr-unavailable-001)

**Before starting.** Start with an authenticated [reference deployment](#reference), current endpoints and registered listeners. Both participants must be distinct and in the same domain. Use the [seeded workload](#workload) and [short schedule](#short). The external Conductor arms the run and never issues individual calls. Use the separately controlled [Category C run](#category-c) for complete loss. All live work requires execution authority.

**Procedure.** Select the full vector in the [binding file](paradeigma-mesh-vectors.v000.004.csv). At its scheduled slot let the named source address the named destination. Compare the observed peer, function, exact synthetic bytes and independent checksum. Follow the request through the listener and examine any return. For loss and restoration use the independently witnessed windows below. Keep each attempted operation and each vector verdict separate.

**Evidence and decision.** Retain intent, local submission, framework acceptance, destination receipt, each dispatch and completion and caller outcome. For responses keep return and reply records. Match the assertions below against both parties and the observed path. DR-8/9 still gate Python delivery and lookup. DR-11…13 gate live composition, supervision and attribution. Missing proof blocks credit.

#### Which vectors to run

In this case AU means Audit. The B1 target is B1.R.AU.GossipRouter. B2 is the entire second Bridge. Each range below belongs to PARADEIGMA-TRAFFIC-0001. The [vector index](paradeigma-mesh-vectors.v000.004.csv) lists every full ID, directed source and destination, qualified Interaction and applicable requirement. For example, **PARADEIGMA-TRAFFIC-0001.73** verifies Interaction.01.RMI from J1.AU to J2.AU under normal conditions. Require one J2.AU completion and the matching response at J1.AU. **PARADEIGMA-TRAFFIC-0001.1693** observes that same call during the B1 Audit router outage. A captured refusal can satisfy the outage observation while failing to demonstrate delivery.

Each window retains all 1,620 subjects. Normal operation establishes positive delivery for each directed function. During the Audit outage the other five domains are controls. B2 loss exposes every domain. After each return, surviving and changed paths can differ by direction. Complete unavailability checks how each binding reports inability to communicate. For .8173–.9792 start U only after independent proof of all thirteen detachments and no alternative path. Maintain live drivers, management, supervision and evidence for the full W even after a complete round and its final deadline. Preserve the original scheduled slots. Boundary uncertainty blocks credit.

S denotes the source and D the destination. Use the following assertions for the corresponding window and function.

| Context | Vector suffixes | Required observations |
| --- | --- | --- |
| Normal operation | .73–.1692 | With listeners established, submit once to the resolved current D. Require one matching receipt, dispatch and successful completion and the function-specific result. No substitute peer or relay counts. |
| Audit router unavailable | .1693–.3312 | During witnessed B1 Audit router loss continue the same submission policy. Attribute AU exposure and preserve other columns as controls. Record the observed outcome using the failure rule below and B1 continuity. |
| Audit router restored | .3313–.4932 | After router return perform fresh work without forcing routes. Record the first observed eligible route and successful exchange separately or mark each censored. |
| B2 absent | .4933–.6552 | During B2 absence retain every intent, including previously attached Python paths. Record old crossing loss, surviving path or refusal without substituting a JVM target. |
| B2 restarted | .6553–.8172 | After B2 process return distinguish previous and fresh Instances. Attribute the observed crossing, membership and actual effect independently. No forced migration from healthy crossings. |
| Complete Mesh loss | .8173–.9792 | With unavailability witnessed across the invocation, preserve attempted work and explicit refusal or uncertainty. A local notification send proves no delivery. Investigate any apparent remote success against the unavailability premise and event times. Never infer no late effect. |

| Function | Source and destination obligation on delivery | Return assertion |
| --- | --- | --- |
| RMI | S invokes the selected operation once. D validates the authenticated peer and envelope before completing the one registered handler. | One correlated success with exact ID and independently computed checksum. Functional rejection is distinct from wait expiry. |
| MESSAGE | S submits once. Each listener independently checks the operation tuple and recomputes the body checksum. Record validation and completion separately per listener. | For positive credit require at least one listener, success by all and a correlated positive aggregate received at S. No MESSAGE echo. |
| NOTIFICATION | S records local send status. D independently records receipt and handling when reached. | No functional acknowledgement, response wait or inferred delivery. Require listener evidence for confirmed completion. |

**Assessing MESSAGE.** At D inventory applicable listeners and match dispatch and completion for each. Compare the aggregate emitted by the framework to the correlated acknowledgement received at S and the raw caller outcome. A confirmed negative reports aggregate failure even if one listener succeeded. An explicit wait expiry establishes no acknowledgement by the deadline. A communication error can leave processing unknown. Preserve both events if both occur. Never turn a missing record or Boolean false into a rejection. If a binding collapses outcomes, use independent framework evidence to distinguish them or leave the cause unresolved. Preserve late facts and flag contradictions. Never manufacture a return, extra application exchange or acknowledgement payload.

**Failure rule.** During outages, restoration and complete unavailability, pass the apparatus observation assertion only when the recorded branch matches independent witnesses. On actual success apply the function assertions. On pre-submit refusal keep intent and reason, no fabricated acceptance. On explicit denial or expiry retain the enforcing point and scope. On partial delivery retain every reached stage and actual handler result. On timeout preserve unknown remote effect unless independently resolved, retaining late completion alongside timeout. Mark contradictory records and incomplete observation. Never promote an adverse branch to a positive delivery. Count repeated invocations separately and fail concealed retry or false success. An actual Mesh duplicate is a measured outcome. A missed scheduled slot cannot discharge an invocation requirement.

**Where to observe.** Follow TP.Intent(S), TP.Submit(S), TP.Accept(S), TP.Receive(D), TP.Dispatch(D), TP.Complete(D), TP.Outcome(S). For RMI and MESSAGE also require TP.Return(D) and TP.Reply(S). For path evidence apply HLD §7 path bindings for TP.Link, TP.View, TP.Router, TP.Gateway, TP.Auth, TP.Route, TP.Heartbeat, TP.State, TP.Resource and TP.Collect. Bind by actual domain and observer, including both legs where relevant. Join fault contexts to the loss and return witnesses in the Repeater and Bridge cases and to TP.Loss and TP.Restored for the attachment set in Category C. Record each point as observed, unreached with proof, inapplicable or unavailable. Unknown paths stay unknown. Required unavailable proof blocks the corresponding claim.

#### Negative controls

Start from the [worked input](#worked) with ordinal 134 fixed and the indicated function. Run each change separately. Keep source, destination and path evidence as for the positive comparator. An offline validator check gives no live transport credit.

| Vector | Change to the invocation | Pass condition |
| --- | --- | --- |
| PARADEIGMA-TRAFFIC-0001.9793 | Interaction.01.RMI, J1.AU → J2.AU. Flip bit 0 of first body byte after digest generation before submission. | D detects mismatch, records rejection without successful completion. S cannot report valid echo. |
| PARADEIGMA-TRAFFIC-0001.9794 | Interaction.01.RMI, J1.AU → J2.AU. D returns correct digest but ordinal 135 for request 134. | D records actual return. S retains mismatched reply and rejects correlation. |
| PARADEIGMA-TRAFFIC-0001.9795 | Interaction.01.MESSAGE, J1.AU → J2.AU. Register two owned listeners, second rejects. | D records one success and one rejection. S cannot receive positive aggregate. Require independent evidence that the aggregate did not succeed. Credit a reported negative only on correlated negative return and receipt. Preserve both individual effects. A bare false cannot prove this report. |
| PARADEIGMA-TRAFFIC-0001.9796 | Interaction.01.NOTIFICATION, J1.AU → J2.AU. Feed offline receiver validator an envelope with lifetime ended 1 ms before receipt. | S fixture has local submission only. D validator records expiry with zero listener calls and no generated acknowledgement. No live transport expiry claim. |
| PARADEIGMA-TRAFFIC-0001.9797 | Interaction.01.MESSAGE, J1.AU → J2.AU. Remove all registrations for the operation at D before submission. | D records no applicable listener and zero invocations. Require independent proof of the empty set and no positive aggregate. Classify the actual return separately. |
| PARADEIGMA-TRAFFIC-0001.9798 | Interaction.01.MESSAGE, J1.AU → J2.AU. With two listeners change only the tuple source key from J1 to J2 before submission. | Both listeners reject the mismatch against authenticated J1. Neither reports success. No positive aggregate. |
| PARADEIGMA-TRAFFIC-0001.9799 | Interaction.01.MESSAGE, J1.AU → J2.AU. With two listeners flip bit 0 of byte 0 after digest generation. | Both independently report checksum mismatch and reject. No positive aggregate. |

Record the observed return and receipt separately for each control. Require witnessed listener outcomes and framework evidence. A lost reply cannot by itself satisfy an assertion about the emitted aggregate. Correlate a deliberately malformed tuple using the original intent and independent Parcel lineage.

<a id="paradeigma-replay-0001"></a>
### PARADEIGMA-REPLAY-0001 — Reproduce planned work and safe fault schedules

An operator must be able to reproduce planned work and outages even though actual network outcomes vary. Verify deterministic scheduling and bounded work before deployment under AC-5.

**Context.** Plan offline. Independent seeds and bounded submission (P2) apply to the drivers and external Conductor.

**Behaviour requirements**

- [Independent repeatability (CBR-REPLAY-001)](#cbr-replay-001)
- [Bounded submission (CBR-REPLAY-002)](#cbr-replay-002)
- [Safe scheduling (CBR-REPLAY-003)](#cbr-replay-003)

**Before starting.** Use the [seeded workload](#workload) for all ten drivers and the [fault schedule](#short) for the Conductor. Begin each variation with fresh planning state. No live interruption is needed.

**Procedure.** Generate two ten-second rounds per driver, compare after normalising run identity and start time, then vary one seed at a time. Exercise full capacity and delayed restoration independently. For fault seed 701 the planned targets are B1’s Audit router and B2. For 702 they are B3’s UserSpaceRMI router and B1.

**Evidence and decision.** Keep planned ordinals, peer and body comparisons, TP.Intent, TP.Submit, TP.Outcome and TP.Control records. Reject resampling, catch-up work or a shifted outage. These comparisons concern relative intentions only and cannot substantiate live recovery.

| Vector | Subject | Action or variation | Pass condition | Evidence |
| --- | --- | --- | --- | --- |
| PARADEIGMA-REPLAY-0001.01 | all drivers | Generate two rounds twice under identical seeds, delay second run launch 3 s | Identical normalised slots, bodies and peers, 324 intents per source | Intent |
| PARADEIGMA-REPLAY-0001.02 | J1 driver | Increase only seed 1001 to 1002 | First rotation 30 positions, other nine sequences identical | Intent |
| PARADEIGMA-REPLAY-0001.03 | C | Render fault choices twice with seed 701 then once with 702 using the fixed fault schedule | Same choices twice, third changes only fault choices | Control |
| PARADEIGMA-REPLAY-0001.04 | J1 driver | In offline pacing fixture occupy all 64 slots at ordinal 1 then release before ordinal 2 | One recorded refusal, ordinal 2 on original slot, zero retries | Intent Submit Outcome |
| PARADEIGMA-REPLAY-0001.05 | C | Withhold restoration confirmation until the B2 interruption is due in schedule fixture | Mark the B2 interruption skipped, no replacement action | Control |

<a id="paradeigma-evidence-0001"></a>
### PARADEIGMA-EVIDENCE-0001 — Preserve attributable observations through interruption

An abrupt stop must leave usable evidence. Verify that participant, framework and external records remain attributable, durable and safe under AC-6.

**Context.** Interrupt isolated writers and inspect the files offline. Evidence integrity and uncertainty (P3) apply to all three sources.

**Behaviour requirements**

- [Evidence attribution (CBR-EVIDENCE-001)](#cbr-evidence-001)
- [Committed data (CBR-EVIDENCE-002)](#cbr-evidence-002)
- [Loss visibility (CBR-EVIDENCE-003)](#cbr-evidence-003)
- [Safe output (CBR-EVIDENCE-004)](#cbr-evidence-004)

**Before starting.** Use isolated persistent writer directories, the [writer fixtures](#writers) and an expected writer inventory for the reference deployment. Confirm the first sync before interrupting a writer. Work only on disposable storage.

**Procedure.** Cross-read Java and Python output. Reset the directory for each interruption or corruption. Read back the surviving prefix through the collector, inspect writer identity and loss markers, then compare the fault controller’s decision when evidence is endangered.

**Evidence and decision.** Keep TP.Collect and TP.Control records, boot and sequence keys, sync receipts, raw prefix digests and safe diagnostics. Fail a changed committed byte, concealed gap, false attribution or sensitive output. A preserved prefix does not establish that unsynchronised data survived. DR-13 limits claims about upstream event visibility.

| Vector | Subject | Action or variation | Pass condition | Evidence |
| --- | --- | --- | --- | --- |
| PARADEIGMA-EVIDENCE-0001.01 | J1 and P1 writers | Encode §6 intent 1 independently and cross-read both encodings | Identical typed fields after observer and boot normalisation | Collect |
| PARADEIGMA-EVIDENCE-0001.02 | B2 framework writer | After confirmed sync of sequence 1 kill writer before sequence 2 | Exact first line remains readable after restart under new boot | Collect |
| PARADEIGMA-EVIDENCE-0001.03 | B2 framework writer | After sync append bytes 7B 22 hex without newline then interrupt | Prefix preserved, incomplete tail quarantined unchanged | Collect |
| PARADEIGMA-EVIDENCE-0001.04 | C collector | Supply the reference deployment manifest and remove P2 functional stream | Identify missing writer, dependent results incomplete | Collect |
| PARADEIGMA-EVIDENCE-0001.05 | J1 writer | Return ENOSPC on append of second record in isolated storage fixture | Retain first synced line, expose loss and inhibit new faults | Collect Control |
| PARADEIGMA-EVIDENCE-0001.06 | all writer types | Offer exception detail FIXTURE-SECRET-71 and body bytes from worked trace | No body or sentinel in JSONL or logs, bounded reason only | Collect |
| PARADEIGMA-EVIDENCE-0001.07 | C collector | Supply one participant record relabelled as framework with wrong writer identity | Reject origin mismatch, no independent framework credit | Collect |

<a id="paradeigma-control-0001"></a>
### PARADEIGMA-CONTROL-0001 — Keep management independent and reject unsafe commands

The host Conductor must remain usable when the Mesh cannot carry traffic. Verify independent management, denial of unsafe commands and bounded handling of uncertainty under AC-3.

**Context.** Check management authority (P1) before startup, in normal operation, under invalid commands and during complete Mesh loss. B1 and B2 are separate Bridge targets.

**Behaviour requirements**

- [Independent control (CBR-CONTROL-001)](#cbr-control-001)
- [Command authority (CBR-CONTROL-002)](#cbr-control-002)
- [Command uncertainty (CBR-CONTROL-003)](#cbr-control-003)

**Before starting.** Use the host CLI, isolated management network and B1 adapter. Begin before Mesh startup for the inventory check. For command controls start from an authenticated status request scoped to the current run, target and generation. Use the [control fixture](#writers).

**Procedure.** Issue every negative request in a separate valid session. Compare the action ledger before and after each denial. Suppress management status in the isolated fixture, bound the silent child process, then inspect the host. During normal service inspect control operation names. Reserve the last vector for independently established complete Mesh loss.

**Evidence and decision.** Preserve TP.Control, TP.Auth where exposed, TP.Resource, child arguments, elapsed time and independent target state. Denied commands must have no target effect. The silent child must time out at five seconds with control regained before six. For .10 query Mgmt.Status for J1–J8, P1–P2 and B1–B3 within independently confirmed U. Compare identity, authenticated responses and passive route evidence through [Category C](#category-c), including both transitions. Any Mesh use of management fails isolation. Missing path proof leaves the claim unresolved. A pre-start inventory cannot substitute for it.

| Vector | Subject | Action or variation | Pass condition | Evidence |
| --- | --- | --- | --- | --- |
| PARADEIGMA-CONTROL-0001.01 | C | Before Mesh startup invoke inventory then query host with Mesh absent | C runs without Mesh, accurately reports unavailable services | Control Resource |
| PARADEIGMA-CONTROL-0001.02 | B1 adapter | Replay identical accepted status command ID twice | Second rejected without a second effect | Control |
| PARADEIGMA-CONTROL-0001.03 | B1 adapter | Present valid command for prior generation | Reject stale command | Control |
| PARADEIGMA-CONTROL-0001.04 | B1 adapter | Present B2-scoped command to B1 | Reject wrong target | Control |
| PARADEIGMA-CONTROL-0001.05 | B1 adapter | Use credential without management authority | Deny command | Control Auth |
| PARADEIGMA-CONTROL-0001.06 | B1 adapter | Set expiry one second before verified issue time | Reject expired command | Control |
| PARADEIGMA-CONTROL-0001.07 | C | Suppress management status in isolated control fixture before the B1 Audit router interruption | Inhibit new fault, retain unknown status | Control |
| PARADEIGMA-CONTROL-0001.08 | C | Use child fixture that emits no output and remains active for 6 s with 5 s budget | Bound wait, record timeout, inspect host before any repeat | Control Resource |
| PARADEIGMA-CONTROL-0001.09 | C and adapters | Capture management operation names throughout normal operation | Only run controls and status, no payload, route hint or per-call command | Control |
| PARADEIGMA-CONTROL-0001.10 | C | Query Mgmt.Status for all live subjects during complete Mesh unavailability | Management remains reachable independently of Mesh | Control |

<a id="paradeigma-repeater-0001"></a>
### PARADEIGMA-REPEATER-0001 — Interrupt and restore one router without stopping its Bridge

Interrupting one router isolates the effect of losing redundancy while the Bridge remains alive. Verify resource ownership and precise restoration under AC-7.

**Context.** Control an individual router during loss and restoration. Resource isolation (P4) applies to Bridge B1 and its Audit router.

**Behaviour requirements**

- [Individual interruption (CBR-REPEATER-001)](#cbr-repeater-001)
- [Sibling continuity (CBR-REPEATER-002)](#cbr-repeater-002)
- [Individual restoration (CBR-REPEATER-003)](#cbr-repeater-003)
- [Recovery ownership (CBR-REPEATER-004)](#cbr-repeater-004)

**Before starting.** Establish normal authenticated traffic, all six B1 routers and all six gateways and independent monitoring. Capture B1 PID, boot, Repeater lifecycle, Audit registrations and existing connections. DR-7 blocks execution until a legitimate resource boundary exists.

**Procedure.** Persist the intent and request abrupt loss of B1.R.AU.GossipRouter only. Independently check existing service and new admission. Keep traffic running and compare siblings. After ten seconds of witnessed loss restore that resource alone. Continue observing under the [short protocol](#short).

**Evidence and decision.** Retain TP.Control, TP.Loss, TP.Router, TP.Link, TP.State, TP.Gateway, TP.Resource and TP.Restored. Fail collateral interruption or controller assistance. Lifecycle stop, replacement and simulated partition cannot satisfy this case. Router return alone says nothing about distributed healing.

| Vector | Subject | Action or variation | Pass condition | Evidence |
| --- | --- | --- | --- | --- |
| PARADEIGMA-REPEATER-0001.01 | C | Issue Fault.A(1,AU) after durable intent | One scoped abrupt action, no lifecycle stop | Control State |
| PARADEIGMA-REPEATER-0001.02 | B1.R.AU | Compare established router connections and new client admission with baseline | Existing service lost and listener unavailable independently of command receipt | Loss Router Link |
| PARADEIGMA-REPEATER-0001.03 | B1 | Compare boot, PID and Repeater lifecycle during the Audit outage | Same JVM and Repeater lifecycle | State Resource |
| PARADEIGMA-REPEATER-0001.04 | B1 sibling resources | Inspect five other routers and six WSS listeners throughout router loss | No collateral infrastructure interruption | Router Gateway |
| PARADEIGMA-REPEATER-0001.05 | C | Issue Restore.A(1,AU) after witnessed outage | Only selected router restored and independently listening | Control Restored Router |
| PARADEIGMA-REPEATER-0001.06 | C and B1 adapter | Inspect all actions from interruption through B1 Audit router return and observation | No explicit reconnect, discovery, reassessment or affinity operation | Control |

<a id="paradeigma-bridge-0001"></a>
### PARADEIGMA-BRIDGE-0001 — Terminate and restart a complete Bridge

The complete loss of B2 removes six sets of services together. Verify abrupt termination, survivor continuity and a fresh process using the original configured identities under AC-8.

**Context.** Control a whole Bridge during loss and restoration. Resource isolation (P4) protects B1 and B3 while B2 is absent.

**Behaviour requirements**

- [Whole-Bridge interruption (CBR-BRIDGE-001)](#cbr-bridge-001)
- [Survivor continuity (CBR-BRIDGE-002)](#cbr-bridge-002)
- [Replacement identity (CBR-BRIDGE-003)](#cbr-bridge-003)
- [Recovery ownership (CBR-REPEATER-004)](#cbr-repeater-004)

**Before starting.** Use a running reference project with restart disabled. Inventory B2 and both survivors, including active Python crossings, Role and credential references and current Instances. In the combined run first establish safe restoration of B1’s router. DR-7 can block that sequence.

**Procedure.** From the host terminate B2 abruptly. Confirm exit independently and observe all six service sets, B1 and B3. After ten seconds of witnessed loss start B2 under unchanged configuration. Compare generations and audit every management action through the [return window](#short).

**Evidence and decision.** Keep TP.Control, TP.Loss, TP.Resource, TP.Router, TP.Gateway, TP.Restored, TP.State and TP.Link. Require fresh B2 Instances and unchanged survivor identities. No controller-directed reconnection is allowed. DR-11…13 constrain live evidence. Do not infer route restoration from process start.

| Vector | Subject | Action or variation | Pass condition | Evidence |
| --- | --- | --- | --- | --- |
| PARADEIGMA-BRIDGE-0001.01 | C | Issue Fault.B(2) with restart disabled | Runtime confirms abrupt termination without graceful sequence or automatic restart | Control Loss Resource |
| PARADEIGMA-BRIDGE-0001.02 | B2 | Compare B2 resources with pre-loss inventory | All six routers and six gateways unavailable with process absent | Loss Router Gateway Resource |
| PARADEIGMA-BRIDGE-0001.03 | B1 and B3 | Compare process generations and listeners during B2 absence | Survivors retain process identities and services | Resource Router Gateway |
| PARADEIGMA-BRIDGE-0001.04 | C | Start B2 through Restore.B(2) | New process independently witnessed, Role and credential references identical | Control Restored Resource |
| PARADEIGMA-BRIDGE-0001.05 | B2 | Compare component inventory after return | Fresh runtime Instances, no reuse of prior live identities | State Link |
| PARADEIGMA-BRIDGE-0001.06 | C | Audit action history across B2 loss and return | No assistance to distributed recovery | Control |

<a id="paradeigma-observe-0001"></a>
### PARADEIGMA-OBSERVE-0001 — Distinguish connectivity, eligibility and functional recovery

A connection, a route and a successful call answer different questions. Check the Conductor’s passive observation of the host and every domain under AC-9, including reduced redundancy and restoration.

**Context.** Observe normal operation and the A/B loss and return cycles. For the separate [Category C run](#category-c) retain the same passive observation discipline across all thirteen owners. Preserve attributable records (P3) and measure Mechane behaviour (M1) without assisting it.

**Behaviour requirements**

- [External measurements (CBR-OBSERVE-001)](#cbr-observe-001)
- [Passive framework observation (CBR-OBSERVE-002)](#cbr-observe-002)
- [Fault exposure (CBR-OBSERVE-003)](#cbr-observe-003)
- [Recovery intervals (CBR-OBSERVE-004)](#cbr-observe-004)

**Before starting.** Start with authenticated work on all ten participants and three Bridges. Capture per-observer membership lists and directional decisions. Use the external Conductor (C) to take one-second samples and capture independent event boundaries throughout the [short run](#short).

**Procedure.** Compare the first host snapshot with an independent reading. Observe beyond the first lease boundary without intervening. Compare native views, registrations, Python crossings and eligibility in each direction. At B1 Audit router loss and return, then B2 exit and restart, compare the affected and surviving relationships as specified below.

**Evidence and decision.** Keep raw snapshots, observer generation, TP.Collect, the listed framework and host points and interval bounds. Match the reported facts to the source observations. Preserve gaps or right-censor an unobserved recovery at the end of observation. DR-7 and DR-12/13 gate fault and passive claims. No production recovery deadline applies.

| Vector | Subject | Action or variation | Pass condition | Evidence |
| --- | --- | --- | --- | --- |
| PARADEIGMA-OBSERVE-0001.01 | C | Compare first host sample with independent reading of same raw runtime snapshot | Exact CPU time, memory bytes, process count, network and storage counters after unit conversion, unavailable threads flagged | Resource |
| PARADEIGMA-OBSERVE-0001.02 | all Nodes | Observe through first lease boundary without manual renewal | Record Heartbeat and renewal, absence or gaps separately from keepalives and functional work | Heartbeat Link State |
| PARADEIGMA-OBSERVE-0001.03 | C | Compare ordered native views against raw per-observer lists | Report exact missing, extra and reordered members independently per column | View Collect |
| PARADEIGMA-OBSERVE-0001.04 | C | Compare eligibility in both directions for all 540 directed pairs in the normal traffic population | Record observed directional decisions or unavailable evidence without inference from connectivity | Route Link |
| PARADEIGMA-OBSERVE-0001.05 | C | Reconcile admissions, joins, registrations and active crossings against exposed events | Attribute every available event to generation and domain, mark incomplete visibility | Auth Router Gateway View |

#### Compare the fault windows

No workload endpoint is deliberately stopped. The surviving routers and gateways are infrastructure controls. No participant pair is guaranteed unaffected. Use observed crossings, never preference alone, to attribute actual exposure.

| Vector | Window | Action and pass condition | Test Points |
| --- | --- | --- | --- |
| PARADEIGMA-OBSERVE-0001.06 | Audit router unavailable | At loss compare all 11 AU native Nodes' B1 links and registrations with B2/B3 and the other five columns. Mark 270 AU subjects potentially exposed and 1,350 other subjects as controls. Record actual path changes, independent of reported health. | TP.Loss, TP.Router, TP.Link, TP.State |
| PARADEIGMA-OBSERVE-0001.07 | Audit router restored | From listener return measure registration, view agreement, bidirectional eligibility, operational assessment and successful calls separately. Preserve unknown or right-censored intervals for every unestablished signal. | TP.Restored, TP.View, TP.Route, TP.Router, TP.State, caller and receiver records |
| PARADEIGMA-OBSERVE-0001.08 | B2 absent | At B2 exit mark all six columns exposed. Compare B2 crossings with B1/B3 crossings and survivor-only paths. Record whether B2 disappears from each ordered view and whether each affected Python endpoint changes crossing. | TP.Loss, TP.View, TP.Gateway, TP.Link |
| PARADEIGMA-OBSERVE-0001.09 | B2 restarted | From process return compare old and new B2 identities in all columns. Report registration, association, routing, state and first positive calls independently, retaining stale observations and incomplete recovery. | TP.Restored, TP.Auth, TP.Router, TP.Gateway, TP.Route, TP.State, caller and receiver records |

<a id="paradeigma-analysis-0001"></a>
### PARADEIGMA-ANALYSIS-0001 — Classify outcomes against independent expected facts

Two copies of a record do not necessarily mean two deliveries. Verify that the Conductor’s offline analysis distinguishes ingestion, remote effects, timing and uncertainty under AC-9.

**Context.** Classify archived observations with no live Mesh. Preserve evidence and uncertainty (P3) at every stage.

**Behaviour requirements**

- [Operation classification (CBR-ANALYSIS-001)](#cbr-analysis-001)
- [Multiplicity (CBR-ANALYSIS-002)](#cbr-analysis-002)
- [Evidence integrity (CBR-ANALYSIS-003)](#cbr-analysis-003)
- [Temporal uncertainty (CBR-ANALYSIS-004)](#cbr-analysis-004)
- [Independent recovery facts (CBR-ANALYSIS-005)](#cbr-analysis-005)
- [Stable regeneration (CBR-ANALYSIS-006)](#cbr-analysis-006)
- [Resource arithmetic (CBR-ANALYSIS-007)](#cbr-analysis-007)
- [Operation correlation (CBR-ANALYSIS-008)](#cbr-analysis-008)

**Before starting.** Disconnect the analyser from live services. Prepare the [independently labelled corpus](#oracle) for J1.AU to J2.AU. It has eight intents involving one listener each. The first eight vectors examine the same base corpus. No expected value may come from the classifier.

**Procedure.** Read through TP.Collect. For each later vector reset the corpus before applying its specified changes, or use only the specified standalone records. Compare the exact expected facts below and retain disagreements between independent observations. Replay in reverse file order for the regeneration check.

**Evidence and decision.** Keep the read-only input and digests, rejected keys, computed facts and chart series. Fail any contradiction of the listed facts, including a falsely certain outcome. A missing record alone cannot prove that an event did not happen. Synthetic records demonstrate interpretation only, without resolving DR-13.

#### Expected outcomes for the eight base intents

| Vector | Input condition | Required classification |
| --- | --- | --- |
| PARADEIGMA-ANALYSIS-0001.01 | Successful RMI request and matched echo | One confirmed remote completion and one valid echo |
| PARADEIGMA-ANALYSIS-0001.02 | Capacity refusal before submission | Explicit local rejection before submission, zero accepted submissions |
| PARADEIGMA-ANALYSIS-0001.03 | Expiry at the receiver before invocation | Receiver expiry before dispatch at J2.AU, no inferred success |
| PARADEIGMA-ANALYSIS-0001.04 | Timeout followed by completion 30 ms after the deadline | Timeout retained, late completion 30 ms after deadline |
| PARADEIGMA-ANALYSIS-0001.05 | Accepted submission and timeout with missing receiver evidence | Accepted, timed out, remote effect unknown |
| PARADEIGMA-ANALYSIS-0001.06 | Notification submitted without a receiver record | Notification submitted, remote delivery unknown, no reply expected |
| PARADEIGMA-ANALYSIS-0001.07 | Two invocations of the same listener | Two invocations, one excess delivery for L1 |
| PARADEIGMA-ANALYSIS-0001.08 | RMI response with an incorrect checksum | Invalid checksum, zero valid echoes for 8, retain receiver completion |

#### Independent changes and standalone observations

D1 denotes the first listener entry, C1 its completion, T a timeout, H a returned result and Y the caller’s matching observation. The [corpus](#oracle) fixes every record, including keys and times.

| Vector | Input | Required classification |
| --- | --- | --- |
| PARADEIGMA-ANALYSIS-0001.09 | Append exact copy of intent 1 D1 including sequence | One ingestion duplicate, still one invocation for 1 |
| PARADEIGMA-ANALYSIS-0001.10 | Append intent 1 C1 with identical key and status changed to rejection | Quarantine conflict, no unconditional completion verdict for 1 |
| PARADEIGMA-ANALYSIS-0001.11 | Remove intent 1 D1 after sequencing | One J2 gap, completion record remains, dispatch evidence missing |
| PARADEIGMA-ANALYSIS-0001.12 | Move intent 1 C1 UTC back 1 s leaving elapsed unchanged | Flag discontinuity, withhold cross-clock ordering, retain local sequence |
| PARADEIGMA-ANALYSIS-0001.13 | Give intent 4 T and C1 independent ±20 ms uncertainty | Difference interval [−10,70] ms, late ordering indeterminate |
| PARADEIGMA-ANALYSIS-0001.14 | Standalone TP.View lists [J1,J2,B1] and [J1,J2,B2] in AU | Equal sizes, disagreement on B1 and B2 |
| PARADEIGMA-ANALYSIS-0001.15 | Same two views both [J1,J2,B1], TP.Route J1→J2 false, reverse true | View agreement, asymmetric eligibility |
| PARADEIGMA-ANALYSIS-0001.16 | Add TP.State J1 OPERATIONAL at intent 5 timeout | Preserve state and failed wait independently |
| PARADEIGMA-ANALYSIS-0001.17 | Add J1.AU TP.Link count 2 of 3 during intent 1 | Successful call with degraded redundancy |
| PARADEIGMA-ANALYSIS-0001.18 | Mark TP.Auth J2.AU source unavailable for entire run | AUTH coverage unknown, never zero denials by inference |
| PARADEIGMA-ANALYSIS-0001.19 | Standalone B2 TP.Restored at 10 s, J1.AU→B2.AU ineligible every second through 40 s, then end | No witnessed recovery, right-censored observation span 30 s |
| PARADEIGMA-ANALYSIS-0001.20 | Change invocation 2 in intent 7 to registered listener L2 and kind of all records for 7 to MESSAGE (Interaction.01.MESSAGE) | Two listener deliveries, zero excess per listener, acknowledgement unknown |
| PARADEIGMA-ANALYSIS-0001.21 | Reverse file order and replay base offline twice | Eight unique intents, two wait timeouts, one excess delivery, one valid echo, identical normalised charts and raw digests |
| PARADEIGMA-ANALYSIS-0001.22 | Standalone C TP.Resource J1 CPU total 2 s then 3 s over 2 s, RSS 1024 then 2048 bytes, network receive 100 then 160 bytes | 0.5 CPU cores average, peak sampled RSS 2048 bytes, 30 bytes/s receive |
| PARADEIGMA-ANALYSIS-0001.23 | Assign intent 1 H and Y the same reply Parcel ID distinct from the request with valid correlation to original request, retaining ID and digest | Same single logical exchange, distinct parcel identities preserved |

#### MESSAGE acknowledgement and uncertain processing

For each row load only the specified [MESSAGE records](#message-oracle) for Interaction.01.MESSAGE from J1.AU to J2.AU. Compare the raw caller outcome, framework report, receipt status and each listener result independently. Retain the input keys supporting each conclusion. No row contributes a functional echo. Positive processing credit requires the complete listener and return evidence illustrated in .24. A confirmed negative establishes a reported failure even when one listener completed successfully.

| Vector | Ordered standalone input | Required analysis result |
| --- | --- | --- |
| PARADEIGMA-ANALYSIS-0001.24 | I S A D1 C1 D2 C2 P YP | Two validated successes, one correlated positive aggregate emitted and received, one successful operation. |
| PARADEIGMA-ANALYSIS-0001.25 | I S A D1 C1 D2 F2 N YN | Confirmed negative aggregate, one success and one rejection. Preserve L1's effect. |
| PARADEIGMA-ANALYSIS-0001.26 | I S A D1 C1 D2 C2 P T@100 | Positive emitted, none received by deadline. Two successful completions, caller timeout, no confirmed receipt. |
| PARADEIGMA-ANALYSIS-0001.27 | I S A X | Communication failure after admission. Delivery, processing and acknowledgement unknown. |
| PARADEIGMA-ANALYSIS-0001.28 | I S A B | Raw false only. No proven negative acknowledgement, communication cause or destination failure. |
| PARADEIGMA-ANALYSIS-0001.29 | I S A X B | Correlated transport failure and raw false. No proven negative acknowledgement. Processing unknown. |
| PARADEIGMA-ANALYSIS-0001.30 | I S A D1 C1 D2 F2 P YP | Preserve reported positive and rejection. Flag inconsistent aggregate and deny success. |
| PARADEIGMA-ANALYSIS-0001.31 | I S A D1 C1 D2 C2 P YP with receipt correlation 999 | Two successful completions and positive emission. Flag unmatched receipt. No correlated positive credit for this request. |

<a id="paradeigma-integration-0001"></a>
### PARADEIGMA-INTEGRATION-0001 — Demonstrate the complete short verification run

Show that the two separately controlled short runs exercise the whole bed and can be reconstructed offline. AC-10 concerns the apparatus and its evidence, independently of production resilience. Subject to all applicable verification obligations, the short protocol establishes initial functional correctness of the Paradeigma Test Bed for the candidate and conditions examined. It cannot establish sustained endurance, arbitrary-duration workload stability, long-duration resource consumption characteristics or indefinite evidence retention capability.

**Context.** Reconcile the A/B run and separate Category C run under AC-2/3/10. Verify network separation (P1), attributable observations (P3) and controlled restoration (P4) while Mechane owns recovery (M1).

**Behaviour requirements**

- [Independent control (CBR-CONTROL-001)](#cbr-control-001)
- [Command uncertainty (CBR-CONTROL-003)](#cbr-control-003)
- [Positive baseline (CBR-INTEGRATION-001)](#cbr-integration-001)
- [Fault sequence (CBR-INTEGRATION-002)](#cbr-integration-002)
- [Run integrity (CBR-INTEGRATION-003)](#cbr-integration-003)
- [Independent reconstruction (CBR-INTEGRATION-004)](#cbr-integration-004)

**Before starting.** Freeze the [reference deployment](#reference), ensure management works without Mesh and inventory writers, resources, clock bounds and storage. Establish every required positive path before injection. DR-7…9 and DR-11…13 can prevent a complete run. Freeze W as the larger of 60 seconds and the next whole ten-second multiple strictly greater than the longest configured lease or assessment interval. Freeze bounded D and R including independent confirmation before Category C. Require separate live authority.

**A/B procedure.** Launch within 180 seconds. Run continuous autonomous traffic through W seconds of normal operation. Require independent positive evidence for each of the 1,620 qualified Interactions before planned fault injection. At W interrupt only B1.R.AU.GossipRouter for ten seconds from witnessed loss and restore it. Observe at least W from witnessed return. At 2W + 70 seconds, if safe, interrupt the entire B2 container for ten seconds from witnessed loss, restart it and observe at least W from witnessed return. Apply the [fixed schedule](#short), including 30-second witness bounds, suppression of unsafe actions and the 3W + 140 second live limit. Preserve missed slots and censored observations. Reconcile resources, complete cleanup within 120 seconds and regenerate twice offline.

**Category C procedure.** On a fresh run with the same candidate establish W of positive normal operation across all 1,620 subjects. Within D disconnect only the thirteen Mesh attachments and independently confirm complete isolation. Keep processes, Instances, workloads, supervision, management and collection live throughout. Observe full loss for W even if every vector has run. Within R restore original attachments, addressing and aliases without restart. Observe autonomous recovery for at least W from independent confirmation of restoration. Apply the [Category C fixture](#category-c) and the same launch, cleanup and offline checks. Use separate execution records for .01, .03 and .04 per run. For .02 preserve the ordered A/B assertion and reconcile the separate C timeline against its own intents. Never combine the outages.

**Evidence and decision.** Keep both peers’ stage and reply records, TP.Control, TP.Loss, TP.Restored, TP.Collect, run inventory and chart comparisons. Require all positive subjects, independent witnesses, intact committed prefixes and no hidden attempts, unintended targets, management workload or unaccounted resources. Missing mandatory observations prevent an unqualified pass. Record the frozen W, actual bounds, evidence keys per qualified subject, independent analytical oracle results including DR-10 and the scope limitations above in the verification report. A correctly observed production failure may satisfy an apparatus observation requirement. It earns no positive exchange credit. Assess actual production behaviour and conformance to approved architectural and software requirements separately. No production resilience, availability, throughput or recovery-time threshold follows. The [later campaigns](#later-campaigns) require separate authority after release acceptance.

| Vector | Subject | Action or variation | Pass condition | Evidence |
| --- | --- | --- | --- | --- |
| PARADEIGMA-INTEGRATION-0001.01 | C | Execute normal baseline and reconcile normal traffic population | All 1,620 positive subjects independently witnessed for unqualified baseline | Caller, receiver, applicable replies and TP.Collect |
| PARADEIGMA-INTEGRATION-0001.02 | C | Reconcile complete short verification timeline against fault intents | A and B witnessed in order, separately witnessed C loss and equivalent return, full U window and no overlap | Control Loss Restored |
| PARADEIGMA-INTEGRATION-0001.03 | C | Join run manifest and all required streams | Zero unexplained writer gaps, duplicate operation IDs, hidden retries or conflicting keys | Collect |
| PARADEIGMA-INTEGRATION-0001.04 | C | Regenerate reports from frozen run files offline twice | Same facts and chart series, unchanged input digests | Collect |

<a id="paradeigma-cleanup-0001"></a>
### PARADEIGMA-CLEANUP-0001 — Release owned resources after normal or interrupted operation

A failed launch or cancellation must not damage another project or erase the run record. Verify controlled termination and resource ownership under AC-10.

**Context.** Terminate a running or partially launched project. Resource ownership and safe cleanup (P4) apply even when management is lost.

**Behaviour requirements**

- [Resource release (CBR-CLEANUP-001)](#cbr-cleanup-001)
- [Interrupted cleanup (CBR-CLEANUP-002)](#cbr-cleanup-002)

**Before starting.** Inventory host services, workers, networks, ports, mounts and evidence before launch. Use a new isolated project per vector and include an unrelated service in the lost-control fixture.

**Procedure.** Trigger each stop independently. Inspect actual state before any restoration or repeat. Restore only where authorised, terminate owned resources and compare the final inventory within the 120-second cleanup budget. Read back retained evidence independently.

**Evidence and decision.** Keep TP.Resource, TP.Control, TP.Restored where applicable and TP.Collect before and after teardown. Require release of owned resources and preservation of unrelated state. Unknown effects remain unresolved. DR-7 blocks live cancellation during the isolated router fault.

| Vector | Subject | Action or variation | Pass condition | Evidence |
| --- | --- | --- | --- | --- |
| PARADEIGMA-CLEANUP-0001.01 | C | Terminate normally after B2 returns | Owned services, workers, networks, mounts and ports released, raw files retained | Resource Collect |
| PARADEIGMA-CLEANUP-0001.02 | C | Abort launch immediately after first Bridge starts | Remove that project's partial resources only | Resource Control |
| PARADEIGMA-CLEANUP-0001.03 | C | Cancel during witnessed B1 Audit router loss | Reconcile target, restore when authorised before teardown, preserve unresolved effects | Control Restored Resource |
| PARADEIGMA-CLEANUP-0001.04 | C | Cancel with management unreachable in host fixture containing the reference project and unrelated service | Inspect host independently, preserve unrelated service and unresolved state, no blind repeat | Control Resource |

<a id="paradeigma-release-0001"></a>
### PARADEIGMA-RELEASE-0001 — Reconcile the exact candidate and its verification record

A favourable run on another build cannot establish this candidate’s readiness. Verify the independent Paradeigma recommendation under AC-11 without accepting it.

**Context.** Review a frozen candidate. Provenance and evidence integrity (P3) apply to all submitted results.

**Behaviour requirements**

- [Candidate identity (CBR-RELEASE-001)](#cbr-release-001)
- [Review completeness (CBR-RELEASE-002)](#cbr-release-002)

**Before starting.** Start with one frozen candidate, the Conductor manifest, [complete vector inventory](paradeigma-mesh-vectors.v000.004.csv), execution records and applicable solution-wide obligations. This is a review of evidence, with no new runtime Test Point.

**Procedure.** Match source and image digests first. Compare each active vector with its actual results and list missing or unexpected entries. Review applicable integrated build, regression, security, architecture, Implementation Guide and System evidence. Check the disposition of each exception.

**Scope check under CBR-RELEASE-002.** Compare the initial verification report, independent recommendation and any resulting acceptance record. Require the following scope statement or equivalent in both verification and acceptance evidence.

> The short protocol addresses initial functional correctness of the Paradeigma Test Bed under the recorded conditions, subject to satisfactory completion of applicable obligations. It establishes neither sustained endurance nor arbitrary-duration workload stability, long-duration resource consumption characteristics or indefinite evidence retention capability. It establishes no Mechane resilience, availability, throughput or recovery-time requirement and confers no production acceptance.

Keep three findings separate in the record. Identify which apparatus obligations passed or remain open, what production behaviour was actually witnessed, and the applicable architectural and software conformance findings. Require independently witnessed positive normal-operation coverage of all 1,620 qualified Interactions for an unqualified baseline recommendation. That recommendation alone cannot close other gates. For RELEASE .02–.03 require separate A/B and C records and proof of the six integrated obligations in the [Category C fixture](#category-c). Record actual recovery or its limits independently. Preserve every outstanding dependency. Technical assessment alone gives no execution credit. Return genuine blockers for Solution Architect adjudication. Reject an unsupported endurance claim or omission of the limitations from the evidence under review. Never create an acceptance decision to complete this check.

**Evidence and decision.** Retain the manifest, individual gaps and gate decisions. Fail any credit from another candidate or concealed exception. An accurate review can identify a blocked release. DR-2…5 and unresolved verification prevent unconditional recommendation. No Mechane acceptance follows.

| Vector | Subject | Action or variation | Pass condition | Evidence |
| --- | --- | --- | --- | --- |
| PARADEIGMA-RELEASE-0001.01 | C run manifest | Compare candidate source and image digests to every submitted result | No evidence from a different candidate credited | manifest |
| PARADEIGMA-RELEASE-0001.02 | release review | Join all permanent active bindings to execution records | List every gap or blocker individually, no unconditional recommendation with missing gates | results |
| PARADEIGMA-RELEASE-0001.03 | release review | Compare integrated build, regression, security, conformance and System evidence to applicable Praxis gates | Explicit status and disposition for each missing check, separate Paradeigma and production findings, and the scope limitations above preserved | verification report, recommendation and applicable acceptance evidence |

## 6. Shared Test Fixtures

<a id="reference"></a>
### Reference project and render-only inputs

**R** is the exact HLD SubsystemList, NodeList, six Cluster columns and 18 resource pairs. Use one isolated Compose project per run, management and Mesh networks disjoint, restart disabled, all three same-domain routers, P1 gateway preference B2/B1/B3 and P2 B3/B1/B2 in every domain. Provision all directed participant pairs for synthetic work only, subject to approved policy. Use one owned listener per destination, domain and function. No alternative identities. R-small is render-only, retaining J1, J2, P1, P2 and all three Bridges with their six columns and induced edges. The earlier four-Bridge example remains a scalability proposal pending a named extra binding.

Pin the exact source, dependency and image digests, typed settings, cluster names, addresses, trust references, approved synthetic Roles, operation and encoding Topics, lease and assessment settings, resource limits, host inventory and clock error bounds in a read-only manifest **before** live execution. Reject unresolved or drifted bindings. DR-5/11 must supply or confirm deployable material. No invented provider, certificate or production Topic is a fixture. Record environment, Docker and Compose versions, UTC and boot-local monotonic origin, expected writers and disk budget. For offline CONFIG and DEPLOY checks take synthetic manifest values only. Number the 13 owners in SubsystemList order from 1, use management address 172.29.0.(10+owner) and Mesh address 172.28.0.(10+owner), management port 9443, router port 12000+d and WSS port 13000+d where d=1…6 in NodeList column order. Use the HLD Cluster names and distinct read-only credential references keyed by owner and domain. Bind to the real pinned image and typed inputs for launch. Use the [input and evidence contracts](../../implementation/bl-0017-design.v000.001.md#three-input-contracts) as proposed engineering detail subject to the HLD.

<a id="workload"></a>
### Seeded workload and operation identity

**Traffic fixture.** Number participants J1 through J8, P1, P2 from 1 to 10. For printed Interaction number n, function index f = 0, 1, 2 for RMI, MESSAGE, NOTIFICATION respectively, let q = 3(n−1)+f+1. For each source sort its 162 q values numerically. For each ten-second workload round r starting at 0, rotate that list left by (1000 + source number) mod 162. Keep the same rotation across rounds so each subject recurs every ten seconds. Slots k = 0…161 start at round origin + 50k ms. Planned ordinal = 162r+k+1. Use independent workload seeds 1001…1010 and fault seed 701. This fixed profile constrains test inputs only. Local generation continues through adverse outcomes. Cap outstanding work at 64 per source, call budget or notification lifetime 2,000 ms. Record missed slots or capacity refusal without catch-up. A missed required invocation receives no coverage.

For the valid workload use equal edge weights, 32-byte minimum and maximum, 50 ms slot interval, supported capacity of at least 64, and input schemaVersion 1. The fixed order is a reproducibility fixture, independent of the general workload selection algorithm.

For each operation use the ordered tuple (unique run ID, source key, execution epoch, ordinal) as Test Operation Identifier. Epoch starts at 1 and increases on replacement. The version 1 synthetic envelope carries that tuple, ordered peer keys, domain, function, byte count, body and SHA-256 of body bytes. Body byte at index i = (q + i + ordinal) mod 256 for i = 0…31. Expect 32 bytes, compare exact bytes and independently computed digest at D. Only successful RMI returns the original tuple and recomputed digest to the caller. For MESSAGE, each listener checks the run, authenticated sender binding, epoch and ordinal against the frozen workload and permitted schedule, recomputes the checksum from the received bytes and compares it with the declared value. Preserve both checks per invocation. Use the existing aggregate Boolean contract unchanged. Do not use an extra exchange, echo field or production API or wire change. NOTIFICATION has no functional reply. Compare logical fields irrespective of serialisation. Never log bodies or credentials. No payload establishes authority. Test Operation Identifier is independent of Parcel ID.

**Timing.** The short protocol uses continuous local rounds anchored at baseline start, independent of fault timing. Attribute each submission by witnessed interval, retaining straddling outcomes under the originating operation. For each vector select the first scheduled slot whose planned and observed submission starts both fall in the context, keeping all repeats and misses. For explicit pre-submit refusals use the observed refusal time. Record intervals as half-open from each witnessed transition to the next control action. Exclude command-to-witness transition gaps from contextual credit. If time uncertainty crosses a boundary or no slot qualifies, record the coverage gap. No individual call command from C.

<a id="worked"></a>
#### Worked input for the Audit exchange

For vector PARADEIGMA-TRAFFIC-0001.73 use J1.AU to J2.AU, Interaction.01.RMI. At baseline round 0 the rotation is 29, so q=1 occupies slot 133 at 6,650 ms, ordinal 134. Body runs from 135 to 166 decimal. Require J2.AU completion and the exact echo at J1.AU.

For PARADEIGMA-TRAFFIC-0001.74 use Interaction.01.MESSAGE with the same peers and one listener L1. At round 0, q=2, slot 134 at 6,700 ms, ordinal 135, body bytes 137 through 168. Require matching tuple and digest at L1, successful handling and one correlated positive aggregate at J1. For isolated MESSAGE controls use the specified override ordinal 134, q=2, body 136 through 167 before mutation and the same run and epoch as the control intent. Where two listeners are specified register distinct L1 and L2 for that same operation. The frozen control intent replaces the scheduled ordinal for these checks. For .9795 both validate successfully and L2 then reports handling failure. For .9798 and .9799 each listener performs its own checks before reporting rejection. Preserve the original and mutated input identities separately.

<a id="writers"></a>
### Writer and management controls

* For EVIDENCE vectors .02 and .03 use a B2 framework TP.State record (STARTED, origin, sequence 1, boot 1, run ORACLE) as the synced first line. For .05 use the first two J1 records of the corpus below. For .07 present intent 1 I from the J1 participant writer under a framework source label.
* For CONTROL use status command ID 41, current run and generation, B1 target and expiry 60 s after issue as the valid comparator. For the stale test set generation 2 and present generation 1. Use disposable fixtures for every adverse input.

<a id="oracle"></a>
### Offline corpus and record expansion

**Record expansion.** Use schema version 1, run ORACLE, boot 1, epoch 1 and UTC origin 2026-01-01T00:00:00Z. Each numbered intent i uses operation (ORACLE,J1,1,i), J1.AU → J2.AU, Interaction.01.RMI except 6 which uses Interaction.01.NOTIFICATION. Body is the three ASCII bytes abc, digest `ba7816bf8f01cfea414140de5dae2223b00361a396177a9cb410ff61f20015ad`. Deadline = origin + 1000i + 100 ms. Within intent i, token t starting at 0 occurs at offset 1000i + 10t ms unless overridden with @ milliseconds relative to 1000i. Elapsed nanoseconds equal offset ms × 1,000,000. Use zero clock error unless varied. Assign contiguous sequence numbers from 1 per (source, observer, boot) in listed input order before mutation. This defines semantic fixture records independent of wire formatting.

| Token | Record source, observer and meaning |
| --- | --- |
| I, S, K, T, Y, W | Participant J1, respectively TP.Intent, TP.Submit, capacity rejection, wait timeout, valid matched reply, reply with 64 zero digest digits. Last four include the corresponding caller outcome. |
| A, E | Framework J1.AU admission or J2.AU explicit pre-dispatch expiry respectively. |
| D1, C1, D2, C2 | Participant J2, TP.Dispatch or successful TP.Complete for invocation 1 or 2 of the same listener L1. |
| H | Framework J2.AU successful TP.Return for the operation with the expected digest. |

Use the eight intent rows below together as the base corpus, in order, with no other functional records. Evaluate each condition individually. For 09 onward start from a fresh base unless a standalone input is specified. For infrastructure facts use framework observers J1.AU and J2.AU at origin + 1 s unless stated. External records use C. Bind units and relative times exactly as printed.

| Analysis vector | Intent and ordered records |
| --- | --- |
| PARADEIGMA-ANALYSIS-0001.01 | 1 = I S A D1 C1 H Y |
| PARADEIGMA-ANALYSIS-0001.02 | 2 = I K |
| PARADEIGMA-ANALYSIS-0001.03 | 3 = I S A E |
| PARADEIGMA-ANALYSIS-0001.04 | 4 = I S A D1 T@100 C1@130 |
| PARADEIGMA-ANALYSIS-0001.05 | 5 = I S A T@100 |
| PARADEIGMA-ANALYSIS-0001.06 | 6 = I S |
| PARADEIGMA-ANALYSIS-0001.07 | 7 = I S A D1 C1 D2 C2 |
| PARADEIGMA-ANALYSIS-0001.08 | 8 = I S A D1 C1 H W |

For .23 set request Parcel ID 101, H ID 102, Y observed reply ID 102 and both correlation references 101. Fixture numbers are logical opaque tokens. Never infer missing production parcel linkage from this example.

<a id="message-oracle"></a>
#### MESSAGE records for ANALYSIS .24–.31

Use the offline expansion above with i equal to the vector suffix, Interaction.01.MESSAGE, listeners L1 and L2, request Parcel 201 and reply 202 correlated to 201 unless varied. Use the same abc body, digest, tuple rule, timing, deadline and sequence rules. Reset for each row. I, S, A and T retain their meanings. Admission identifies the request. D1 and D2 are first dispatches to L1 and L2 respectively. C1 and C2 independently record correct tuple, matching recomputed digest and successful handling at TP.Complete. Only listed observations exist. Each synthetic framework receipt and corresponding participant observation have distinct writer keys.

| Token | Exact additional observation |
| --- | --- |
| F2 | J2 participant TP.Complete for L2 with both checks passed and handling rejected |
| P, N | J2.AU framework TP.Return emitting positive or negative aggregate respectively |
| YP, YN | J1.AU framework receipt of positive or negative aggregate respectively and same-time J1 TP.Reply and TP.Outcome true or false respectively. Apply a correlation override to the receipt only. |
| X | J1.AU framework TP.Link reports connection failure during the admitted request, attributable to Parcel 201 |
| B | J1 TP.Outcome false with no correlated acknowledgement receipt observation |

These are synthetic evidence combinations, including ambiguous and inconsistent inputs. They make no claim that a particular production binding maps transport failure to false. No acknowledgement carries the operation tuple or digest.

<a id="short"></a>
### Short verification schedule and observation windows

1. Preflight R, pin approved inputs and inventory unrelated resources. Capture writer inventory for ten participant functional sources, thirteen subject framework sources and C external observations, including per-boot replacement files. Verify storage readback, separate management reachability, identity, available capacity and clock bounds. No injection with missing critical monitoring. Limit launch to 180 s and cleanup to 120 s.
2. Let W be the larger of 60 s and the next whole ten-second multiple strictly greater than the longest configured lease or assessment interval. Freeze W before launch. Sample once a second and capture transitions independently. Establish W seconds of N with confirmed positive coverage, current claims and all writers. If prerequisites fail, preserve gaps and stop dependent injection.
3. Seed 701 selects B1.R.AU then B2. For the offline seed comparator only, 702 selects B3.R.RM then B1. These are fixed test schedule inputs. Plan A at W relative to N start, subject to confirmed readiness. Persist command intent first. Time each 10 s outage from independently witnessed loss. Restore only the target. Observe AR and BR for at least W each from witnessed infrastructure return.
4. To allow for command latency, set B at 2W+70 s, reserving 30 s each to witness loss and restoration. Bound each witness wait at 30 s. If target state is unsafe or uncertain, suppress further injection, reconcile and record the missed slot. No rescheduling or blind repetition. End live observation by 3W+140 s and preserve censored intervals. Continue safe workload throughout, including between faults. Use separately reviewed clean runs for missed coverage.
5. Stop drivers, reconcile partial actions, inventory terminal resources against preflight, retain evidence and regenerate offline. Require zero unexplained missing writers, conflicting records, lost synchronised prefixes, duplicate operation IDs, concealed retries, unintended targets, control-path workload exchanges and unaccounted resources for an unqualified recommendation. Explicitly identified missing mandatory evidence still blocks its claim.
6. Keep Category C separate. No sustained 45-minute campaigns, BL-0016 acceptance or production SLA follows.

<a id="category-c"></a>
### Category C · Complete Mesh Network Disconnection

Use the same reference manifest, positive baseline, autonomous workload, W definition, sampling, launch, evidence and cleanup rules as steps 1–2 and 5 above. Use a new run ID. Never induce A or B here. Freeze finite D and R with their deployment basis and bounded safe reconciliation before execution. Include independent confirmation within each allowance. Without supported bounds do not start. The nominal live budget is **3W + D + R**. D and R here denote transition allowances, distinct from the offline scenario and reference project codes.

| Phase | Duration | Required observation |
| --- | --- | --- |
| Normal | W | Require all 1,620 positive subjects and establish continuous visibility of management and Mesh paths. |
| Disconnect | D allowance | Journal intent and effects for each Docker network disconnect on J1–J8, P1–P2 and B1–B3. Confirm all Mesh attachments absent and no alternative Mesh path. Partial connectivity earns no U credit. |
| Confirmed complete loss | W | Begin only after the latest independent confirmation including clock error. Preserve autonomous work, supervision, management and collection. Never shorten for early coverage. |
| Restore | R allowance | Reattach each owner to the original Docker network. Confirm configuration equivalence independently across the entire set. |
| Recovery observation | At least W | Start from confirmed infrastructure return. Preserve early, late and incomplete recovery without imposing a production deadline. |

**Continuous isolation in every run.** During startup, normal operation, A, AR, B, BR, both C transitions, U, recovery and cleanup, compare effective routes, DNS, binds, forwarding and existing sessions across enabled address families with independent passive flow metadata. Verify observer coverage and drops. No Mesh traffic may traverse management, including discovery, registration, Heartbeat, recovery or functional work. Reject any crossover. Missing coverage prevents an isolation claim. Retain only safe metadata.

**Integrated evidence required for INTEGRATION and RELEASE**

1. Compare TP.Resource, TP.State and TP.Collect by container ID, restart count, process start, Instance Topic, boot and writer sequence. Require continuity through C, including autonomous driver intent and supervision.
2. Compare TP.Restored against original network ID, owner, addresses, aliases, options and effective configuration. Require equivalent attachments and unchanged management access without restart.
3. Correlate TP.Control and continuous path evidence above. Exclude alternative routes through management, other networks, proxies or host publication.
4. For TP.Loss require matching Docker inventories and independent interface, route and path observations across all six domains. Silence or command success alone cannot prove loss. Reconcile traffic with TP.Link, TP.Router, TP.Gateway, TP.View, TP.Route and functional events. A fresh cross-subject transfer during U contradicts complete loss. Separate buffered and late effects. Preserve first qualifying slots, misses and uncertain boundaries. Require a whole scheduled round plus final deadline inside W.
5. Verify partial-action handling against the intent ledger for both transitions. At any error, expired bound, identity drift or lost control, inhibit induction, reconcile actual effects and safely restore only confirmed missing owned attachments. Preserve conflicting or unknown effects for escalation. No blind retry, forced replacement or credit for a truncated window. A clean run alone leaves partial-failure handling unproven.
6. Reconstruct autonomous reconnection, registration, discovery, eligibility and functional outcomes from framework and participant evidence. Check the control ledger for assistance. Require no Conductor intervention in healing. Report absent or uncertain recovery separately from apparatus success and production conformance.

Use [the assessment](../../implementation/bl-0017-category-c-feasibility.v000.001.md) for owner inventory and runtime risks. DR-14.01 qualifications 13–15 replace the provisional hold calculation. No extra impairment mechanism or production change is authorised.

### Independent chart calculation

For PARADEIGMA-INTEGRATION-0001.04 independently bucket by one-second elapsed intervals from N start. Count submissions by submit time and errors by observed outcome time. Separate reported negative aggregates from communication errors and unknown outcomes. Include only correlated receipts in MESSAGE acknowledgement durations. Compute p50 and p95 on completed acknowledged calls using sorted caller-local durations at one-based rank ceil(p × count), with p = 0.50 or 0.95. Empty buckets have no percentile. Compare each count and duration to the independent reduction and mark missing samples as gaps.

## 7. Execution and evidence requirements

* The [System Test Plan](system-test-plan.md) applies independently. CONFIG and ANALYSIS are Unit cases when executed against the individual validator or classifier. Other cases are Integration, including deployment and release evidence review. No vector here discharges a Harmonia System gate.
* A requirement states the observable obligation. Its vector supplies the concrete stimulus. Unless explicitly varied, begin with a fresh copy of the specified fixture, perform the stated action once and compare the named observations to every required postcondition. Equality means exact equality except for explicitly normalised fields. A witnessed contradiction fails the corresponding assertion. Missing proof leaves it unresolved. A blocked prerequisite prevents execution and stays visible. Never award a positive condition for an adverse observation.
* Record separately **apparatus verdict**, **actual Mesh observations** and **production conformance**. Evaluate production conformance only against an identified applicable approved contract. Otherwise mark measurement only. A correctly recorded failed call can satisfy an observation obligation while leaving positive delivery unsatisfied. Record FAIL, PASS, TIMEOUT, STALLED and UNRESOLVED distinctly. A measured call timeout is data, separate from the test runner timing out.

**Result record per vector.** In the applicable execution HCRL retain plan and vector index digests, BL revision, exact candidate, executable reference, run, vector, applicable CBRs or IBRs, scenario, AC, actual logical and runtime bindings, inputs, expected assertions, observed facts by Test Point with raw file and record keys, timing uncertainty, verdicts, evidence gaps, blocking DR and disposition. Keep independent observations for every rerun. Unexecuted vectors start with no evidence or result. The vector index is the denominator. Left join results by full vector and candidate, flag unexpected results and preserve missing rows. Roll up by requirement, AC, context, function, domain, direction and gate. Never count retired classifications as successes.

**MESSAGE correlation.** At TP.Collect join intent, submission, receipt and listener records by run, qualified Interaction, operation tuple, actual endpoint Instances and generations. Retain the independently expected and observed tuple, validation statuses, safe digest metadata, listener registration and invocation keys, and handling result. Join request and return by observed Parcel identity and correlation, cross-check direction, domain and generation, and preserve each raw record key. Record TP.Return emission, independently witnessed receipt, TP.Reply and raw TP.Outcome including false, timeout or exception separately. A false with confirmed negative receipt counts as a reported negative. A false with only transport failure retains that cause and unknown remote effect unless listener evidence resolves it. Without sufficient evidence leave the cause unknown. Never match solely by time or derive an acknowledgement from completion. Separate the counts of positive and negative receipts, explicit non-receipt by deadline, communication failures and unknowns. Report overlaps without double-counting operations. Keep RMI echo counts independent. Apply these rules over earlier shared schema proposals.

Keep append-only JSONL by writer and boot with UTC, monotonic elapsed time, unique run/source/observer/boot/sequence, reason codes and digest inventory. Capture sync boundaries, generation, command exit and independently observed effects. Retain required fields and explicit missingness from the [shared evidence contract](../../implementation/bl-0017-design.v000.001.md#shared-evidence-contract). Retain only safe metadata.

Derived reports must show denominators, rates, error counts, latency distributions, per-observer recovery and resource series with gaps. Compare normalised outputs excluding only run-specific paths and report generation timestamps. Report observation overhead separately.

For a multi-owner vector retain separate findings by owner and observation point. One counterexample defeats a universal claim. Keep adverse results even when later work succeeds. A result is a dated observation about an exact candidate, separate from its permanent binding.

## 8. Coverage, traceability and outstanding dependencies

[000.001](paradeigma-mesh-test-plan.v000.001.md) and [000.002](paradeigma-mesh-test-plan.v000.002.md) remain historical proposals. [000.003](paradeigma-mesh-test-plan.v000.003.md) and its [index](paradeigma-mesh-vectors.v000.003.csv) preserve the qualified planning baseline. [Revision 000.004](paradeigma-mesh-test-plan.v000.004.md) retained all 15 cases and 9,832 existing vector bindings and added 11 controls. [000.005](paradeigma-mesh-test-plan.v000.005.md) and this revision reuse its unchanged index of **9,843 active vectors**. DR-14 clarifies the scope and evidence of INTEGRATION and RELEASE without changing vector identity, inputs or the short schedule. No sustained campaign enters this inventory. The [vector index](paradeigma-mesh-vectors.v000.004.csv) gives the case, reusable requirements, scenario and acceptance criterion for every binding. Component subjects are in their case rows. Traffic rows also identify the exact HLD endpoints and qualification.

The corrected assertions apply in every context where the relevant behaviour is reached. DR-10 removes only the unsupported MESSAGE echo expectation. It supplies no execution credit or waiver.

For the 9,720 scheduled traffic rows the index also preserves the previous path codes. F denotes the caller and receiver stages, R the response points and L the path observations described in the traffic case. Dependency numbers correspond to the pending decision reviews. For other rows use the evidence and limitations within each case.

The previous requirement identifiers remain searchable under former_requirement. They are historical references to the original conditions, never reassigned. Under the [identification convention](../../governance/test-identification.md) TRAFFIC suffixes .01–.72 remain retired and reserved. The former_class column preserves their direction, domain and function correspondence from the [prior matrix](paradeigma-mesh-traffic.v000.002.csv). Seven traffic controls have no historical classification.

Per context the HLD yields 336 JVM→JVM, 96 JVM→Python, 96 Python→JVM and 12 Python→Python directed pairs across six domains. Three functions give 1,620 subjects per context. The six windows account for 9,720 bindings. Add seven traffic controls and 116 component vectors. The 49 component and nine interaction definitions express reusable obligations across those bindings. DR-10 changes the MESSAGE return assertion for all 3,240 scheduled bindings and clarifies .9795 without changing their subjects or stimuli. TRAFFIC .9797–.9799 add missing-listener and independent integrity controls. ANALYSIS .24–.31 add distinct acknowledgement, failure, ambiguity and correlation conditions. The decision column cites DR-10 for the affected bindings, including existing fan-out check ANALYSIS .20. Blank former IDs on new rows indicate new conditions. Do not transfer verdicts between revisions.

| Dependency | Unverified scope and decision needed |
| --- | --- |
| DR-2…5, DR-11 | Confirm independent governance, source and approved live provider, Topic, credential and policy bindings. Withhold live and release claims until applicable gates clear. |
| DR-7 | A and AR require legitimate isolated interruption and restoration. Their 3,240 rows remain gated. B and BR also depend on safe progression in the combined run. |
| DR-8/9 | Per context 36 Python→Python qualifications lack direct delivery, included in 324 Python-origin subjects needing current target resolution. No relay or C directory. |
| DR-10 | Resolved verification correction. Each context retains 540 MESSAGE subjects. Independent listener and aggregate proof remains mandatory. DR-13 still gates unobservable evidence. |
| DR-12/13 | Autonomous supervision and passive evidence remain unestablished. Counts cannot prove ordered views, every decision or per-operation correlation. Withhold affected assertions even when partial observations exist. |
| DR-14.01 | Integrated demonstration pending. Preserve all 1,621 U vectors under AC-4 (TRAFFIC .8173–.9792) and AC-3 (PARADEIGMA-CONTROL-0001.10). Cross-check DEPLOY .05 (AC-2), INTEGRATION .01–.04 (AC-10) and RELEASE .02–.03 (AC-11). Require both run records, isolation evidence and safe partial-action handling. |
| DR-14 | Short protocol accepted with qualifications. Retain the limits on claims and all execution gates. No live work or release authorised. |
| DR-15 | Resolve temporal provenance before closure. |

Dependency counts overlap. Apply all applicable gates, including safe progression of the combined run. No result resolves a production decision.

### Implementation Plan correspondence

Retain the [updated plan](../../implementation/bl-0017-implementation-plan.v000.002.md) and [earlier impact note](../../implementation/bl-0017-plan-impacts.v000.002.md). For Increment 002 remove MESSAGE echo as a production prerequisite. For 003 capture listener checks and aggregate lineage. For 005 regenerate separate outcome classifications. For 006 reconcile the revised inventory and carry the DR-14 limitations through the independent verification report, recommendation and any acceptance evidence. Keep the RMI echo gate. Use these case names with the permanent PARADEIGMA prefix and 0001 sequence.

| Increment | Verification responsibilities |
| --- | --- |
| 001 | ISOLATION, CONFIG and DEPLOY cover immutable inputs and topology reconciliation. |
| 002 | BINDING and the live prerequisites of TRAFFIC cover composition and listener ownership. |
| 003 | REPLAY, EVIDENCE and TRAFFIC cover slot identity, delivery and durable observations. |
| 004 | CONTROL, REPEATER, BRIDGE and CLEANUP cover bounded commands and independent witnesses, including Category C partial actions. |
| 005 | OBSERVE and ANALYSIS cover per-observer timelines and independent replay. |
| 006 | INTEGRATION, CLEANUP and RELEASE reconcile the full population across A/B and separate C with outstanding gates. |

Each increment retains focused review before progression. This proposal authorises no implementation.

<a id="later-campaigns"></a>
### Subsequent Mechane resilience campaigns outside initial Paradeigma acceptance

Preserve the [earlier campaign assignment](../../implementation/bl-0017-implementation-plan.v000.001.md#subsequent-operational-use-only) and [original requirements](../../design/evidence/paradeigma-0.1.0/001/before/ai-agent-tasks/unresolved-bl-0017-establishment.md) under DR-14. These activities require separate authorisation following Paradeigma release acceptance. Neither campaign is an initial release criterion or a substitute for release verification.

| Parameter | Category A | Category B |
| --- | --- | --- |
| Deployment | Fresh | Fresh, independent of A |
| Random single target | One production GossipRouter selected by Bridge and domain, preserving the JVM and siblings | One entire MeshBridge JVM by abrupt container termination |
| Initial stabilisation | 5 minutes | 5 minutes |
| Active fault injection | 45 minutes | 45 minutes |
| Random fault interval | 120–180 seconds | 120–180 seconds |
| Random outage duration | 10–60 seconds | 10–60 seconds |
| Final recovery observation | At least 5 minutes | At least 5 minutes |

1. Run A and then B with separate inventories, production and execution baselines, independent workload and fault seeds, planned times relative to the active window, actual selections and evidence. Retain DR-5 controls. Reproduce generated intent without assuming deterministic distributed ordering. The short protocol's fixed B1 and B2 targets and W do not replace the campaign parameters.
2. Maintain continuous autonomous functional traffic from stabilisation through final observation across all six domains, all four language directions and all three functions. Preserve DR-10 semantics and independently observe actual Heartbeat. No per-call Conductor control, hidden retries or workload through management.
3. Persist each intent. Observe actual loss independently and time the outage from that witness. Restore only the selected infrastructure, preserving Role and credentials across fresh B Instances. Confirm restoration before any further injection. Never overlap intentional outages. Record skipped or suppressed slots without shifting the seeded sequence. Reconcile uncertain effects safely. Retain adverse outcomes and continue where practicable. No partition, latency or loss injection.
4. Leave detection, reporting, discovery, reconnection, routing and operational recovery to Mechane. Preserve the three independent evidence streams, durable raw records, observation gaps, clock uncertainty, unrecovered states and resource and cleanup evidence. Regenerate analyses offline, separating delivery, errors, latency, convergence, redundancy and resource costs at measured load. Do not extrapolate from incomparable occurrence counts.
5. Return the separately assessed results to BL-0016 for Q14, Q15-A, Q15-B, Q15-C, Q18 and Q19. Only the Solution Architect can decide consolidated Mechane acceptance. Record and address any subsequently identified Paradeigma deficiency as a Paradeigma defect through its release governance process. Preserve affected evidence and identify any conclusions requiring reassessment.
