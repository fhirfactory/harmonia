<!-- Copyright (c) 2026 Mark Hunter. SPDX-License-Identifier: GPL-3.0-or-later -->

# Kybernetes Initial Implementation Test Plan

**Revision** · 000.004
**Standing** · Maintained successor to [000.003][previous] under [software DR-10](../../design/register/software-0.0.2/hcrl-software-0.0.2-001.complete.md#dr-10).
**Basis** · [BL-0013 revision 000.004][backlog], accepted Architecture [1.1.42/001][review], qualified Echo `software-0.0.1`, target `software-0.0.2`.

## Authority and environments

Use the [System Test Plan][system], the [Test Identification Convention][ids] and the [Software Development Praxis][praxis]. The Kybernetes plan owns the identifiers below. The Themis and Logging plans retain ownership of their System cases. Use maintained Paradeigma for deployed System work under the [integrated gate](system-test-plan.md#integrated-paradeigma-gate).

| Level | Environment and limits |
| --- | --- |
| Unit/component | Deterministic transition, expiry, permission, parsing and privacy checks with controlled clock, transport or storage. Fixtures exercise branches and boundary handling with precisely controlled failures. |
| Integration | At least two independent CentralEngine processes and two Agent/host processes including a Java JGroups notification participant and a representative non-Java HTTP polling participant, secured real JGroups, a real primary/standby PostgreSQL HA pair with verified replication/promotion, and real Themis Central/Satellite policy, revision and Passport lifecycle. Include live Echo Satellites and clustered Log-Centrals for severity-path and persistence checks. Exercise the approved management interfaces. Real Testcontainers and controlled fault injection can establish the stated topology and path, including a real database commit with a lost client response. A simulated authoriser, mocked ACK or JDBC stub establishes only its controlled boundary. |
| System | A representative deployed Harmonia operation with applicable ingress and egress, actual hosted work, real authority, both Echo paths and the supported PostgreSQL HA topology. Exercise the deployment topology, faults and operational observations needed for each owning System case. A representative Agent host used as a probe for blocked/admitted work establishes the host integration unless it drives the actual governed operation end to end. |

Use isolated non-production resources and synthetic data. Record runtime and deployment identities, topology, PostgreSQL version and actual role/failover and fencing behavior, JGroups configuration with sensitive fields suppressed, effective policy revision, workload and fault controls. Verify membership, recognised senders, selected channel protections and the authoritative PostgreSQL endpoint independently before injecting faults. Provide positive controls for operation admission, delivery and recovery where applicable. Time observations against configured budgets and retain provenance and measurement limits, including missed recipients, observation scopes, and ordering where clocks differ.

## Engineering checkpoints

Under [Architecture DR-7][review] CP-1–3 remain requirements of `software-0.0.2`. All three have overdue executions. They organise verification without creating separate releases or prescribing engineering sequence.

| Checkpoint | Required evidence | Cases |
| --- | --- | --- |
| CP-1 — State representations and distributed consistency | Show live identity, freshness and cache convergence against authoritative PostgreSQL selection. Exercise competing updates and ambiguous commits. | KYBERNETES-REGISTRY-0001/0002, KYBERNETES-STATUS-0001/0002, KYBERNETES-STATE-0001/0002, KYBERNETES-CACHE-0001, KYBERNETES-TARGET-0002/0003 |
| CP-2 — Synkrisis reconciliation and readiness | Validate the Administrator’s declared target, reconcile with qualified observations, exercise required Ergon loss and demonstrate how entry and exit from `OPERATIONAL` differ from early ingress and permission. | KYBERNETES-TARGET-0001/0002/0004, KYBERNETES-RECONCILE-0001, KYBERNETES-INGRESS-0001 |
| CP-3 — Enforcement, failure handling and recovery | Witness heartbeat-bound host enforcement, equivalent mesh operations, Themis authority and precedence, qualified HA/halt/clearance and rejoin. | KYBERNETES-BOOT-0001/0002, KYBERNETES-AUTH-0001/0002, KYBERNETES-MESH-0001, KYBERNETES-PERMISSION-0001, KYBERNETES-CONTROL-0001, KYBERNETES-SERVICE-0001, KYBERNETES-HALT-0001/0002, KYBERNETES-RECOVERY-0001, KYBERNETES-PRIVACY-0001 |

## Scenario cases

| Stable case and level | Stimulus and expected observable result | Required witnesses | BL-0013 |
| --- | --- | --- | --- |
| KYBERNETES-BOOT-0001 · Integration | Cold-start two Centrals and two separate hosts. Register distinct instances (including multiple for one concept), then independently open readiness and current permission. Exercise withheld authority, missing readiness and a restarted host. | Verified registration and per-host processing markers before and after grant. | AC-1 |
| KYBERNETES-REGISTRY-0001 · Unit/component | Repeat a current registration, expire it, submit a stale update and attempt reuse by an earlier incarnation. Verify idempotent identity, expiry and invalidation. | Identity, scope, freshness and current-versus-history assertions. | AC-2 |
| KYBERNETES-REGISTRY-0002 · Integration | Race registrations and reads through separate Centrals. Restart hosts separately and then all Centrals while retaining historical state. Only valid fresh registrations restore presence. | Coherent scoped reads at both Centrals, stable identity for a live instance, no ghost instances. | AC-2 |
| KYBERNETES-STATUS-0001 · Unit/component | Exercise state/report/request vocabulary and the readiness, permission and local enforcement gates. Vary invalidity and heartbeat-bound expiry deterministically at the approved boundary. | Checked transition and host admission outcomes, including distinction from observed status. | AC-3, AC-4 |
| KYBERNETES-STATUS-0002 · Integration | Delay, lose and replay heartbeat/status across a real JGroups partition and rejoin; inject absent, stale and conflicting observations. One participant becomes disconnected with appropriate affected scope; a timeout alone establishes no global result. | Sender and receiver scope and time, observed health/readiness vs state, control and local work markers. | AC-3, AC-6 |
| KYBERNETES-AUTH-0001 · Integration | Through live Themis evaluate valid, denied, revoked, expired and wrong-scope credentials plus invalid transition state. Exercise permission without authorisation and authorisation without permission. | Actual PEP and revision/PDP evidence with database and host outcomes. No denied mutation or work admission. | AC-4, AC-10 |
| KYBERNETES-AUTH-0002 · Integration | Exercise permitted and denied registry, status and control via the approved CP-Mesh and HTTP OAM interfaces. Observe scoped Metrics and the existing Echo-owned Logging access independently. Check malformed inputs, unsafe scope, unauthenticated channel admission, a legitimate channel member without policy authority, and missing mandatory audit acknowledgement where applicable. | Actual operations across approved named boundaries, transport checks and absence of unauthorized disclosures/effects; controlled audit unavailability supports the denial observation only. | AC-10 |
| KYBERNETES-STATE-0001 · Integration | Submit competing mutually exclusive commands through independent Centrals. Exercise conflicting initial snapshots, failover and an isolated old primary. | One authoritative state and ordered transition history at the current writer; no conflicting effective decisions or side effects on stale nodes. | AC-5 |
| KYBERNETES-STATE-0002 · Integration | Lose the client result on both sides of the commit boundary with real PostgreSQL. Restart the originating Central and exercise promotion before resolution. Reconcile against authoritative state across peers and retry where safe. | Independent transaction and operation identity, both established outcomes, uncertainty before reconciliation, and host effects counted without duplication. | AC-5 |
| KYBERNETES-CONTROL-0001 · Integration | Deliver duplicate, old, delayed, wrong-target and superseded decisions. Isolate an Agent from halt/hold and rejoin it after it has missed a decision. | Independent local hold, recipient application evidence distinct from packet/ACK, known versus unconfirmed recipients and safe current rejoin. | AC-4, AC-6 |
| KYBERNETES-SERVICE-0001 · Integration | Drive real Echo `WARN`/`ERROR` through acceptance ACK, asynchronous events through bounded admission and eventual Central delivery, and committed persistence separately. Impair each domain, then persistence, a single Central and full Echo or Kybernetes logical capacity. Exercise stale metrics and viewer loss. | End-to-end event correspondence within each path; functional survivors, qualified unknowns and established logical DOWN. No inference of service-wide DOWN from one member or one vantage point. | AC-7 |
| KYBERNETES-HALT-0001 · Integration | Induce actual authoritative Themis repository integrity failure and separately an instance fault, unreachable endpoint and unqualified request. Verify Themis withholding and attributed Kybernetes global decision. | Actual Themis producer and control handoff, scoped `HOLD_GLOBAL` and host effect. Local/indeterminate faults cannot unilaterally assign global state. | AC-8 |
| KYBERNETES-HALT-0002 · Integration | Lose one PostgreSQL member with functional survivor, simulate isolated reachability separately, then establish both-member loss. Maintain a reachable Agent and a partitioned Agent during halt. | Proof of distinct member and authoritative role/function outcomes, secured halt without database access, remote enforcement and isolated local permission expiry. | AC-8 |
| KYBERNETES-RECOVERY-0001 · Integration | Restore one endpoint without valid authoritative state, then restore authoritative state with one essential function impaired. Present stale/conflicting results, restart a Central during halt and reconnect a host that missed clearance. Restore all applicable functions. | No early clearance; positively verified persistence/state/service evidence, automatic clearance only, fresh readiness/permission and applicable Themis authority independently evidenced for each resumption. | AC-9 |
| KYBERNETES-BOOT-0002 · Integration | Start, hold, shut down and recover with actual restricted Themis bootstrap/recovery, no Mneme/Mnemosyne, unavailable Echo and a separately blocked ordinary synchronous Logging caller. Establish Echo recovery while business processing stays inhibited. | Control and recovery advance, bootstrap cannot admit normal operations, PHI-safe source-local events remain available throughout. | AC-11 |
| KYBERNETES-PRIVACY-0001 · Integration | Carry synthetic unsafe markers and a safe positive control through malformed requests, observations, failure exceptions, console and governed management outputs. Check configured control-store privileges and Echo source handling. | Boundary-specific sanitised output and suppression, no secret or PHI disclosure; Kybernetes cannot access other owned stores. | AC-10, AC-11 |
| KYBERNETES-TARGET-0001 · Unit/component | Exercise Synkrisis validation against the XML schema and the Administrator’s declared obligations and dependencies. The Administrator is accountable for completeness; validation uses the declarations available to Synkrisis. Exercise syntactically malformed input, structurally invalid input, and schema-valid input missing a declared obligation or required dependency. Validate the complete target before proposing an effective revision. | Validator result distinguishing invalid shape and semantic incompleteness; positive control with complete target. | AC-13 |
| KYBERNETES-TARGET-0002 · Integration | Submit valid, partially invalid and forbidden XML through the actual Themis-governed HTTP OAM path. Exercise authorisation at submission and activation. Repeat with a second valid revision while processes remain up. Observe activation, immutable IDs, history, revision synchronization and automatic reconciliation. | Attributed request/decision, authoritative PostgreSQL revision and effective selection before and after, rejection without partial effect, qualified projections and continued process identity. | AC-13, AC-14 |
| KYBERNETES-CACHE-0001 · Integration | Split two active Centrals, activate a revision on the authorised path, and exercise stale observations, a disappeared/restarted Agent and delayed old-effective-revision data. Check previously issued grants under the accepted invalidation contract and use the dedicated permission case for host effects. Rejoin by refreshing the confirmed target and current observations. | Compare authoritative target ID, cache views, instance freshness and reconciliation result per peer. A peer lacking current authority never advertises fresh readiness or grants from superseded evidence. Observe host admission. | AC-14 |
| KYBERNETES-RECONCILE-0001 · Integration | Enter `OPERATIONAL` with a satisfied target. Remove, impair, expire or restore a required intermediary Ergon. Exercise a dependency explicitly declared by the Administrator and absent at runtime. The declaration consistency and omission case is exercised separately in target validation. Observe a representative queue containing previously accepted work. | Status transitions and qualified discrepancy, plus host grant/work markers. Queue growth and endpoint reachability cannot satisfy an Ergon obligation; Petasos retains accepted-work responsibility. | AC-14 |
| KYBERNETES-INGRESS-0001 · System | Exercise a representative ingress during `STARTING` with target unsatisfied and existing admission and durability obligations enforced. Demonstrate endpoint availability separately from permitted acceptance and normal processing. Then satisfy the target and re-establish applicable permission. | Real ingress, its acknowledgement/admission and downstream durable-acceptance conditions, host processing effect and status before/after. Ingress availability supplies no system-wide permission. Exercise refusal or withholding where admission conditions fail. For MLLP, witness existing downstream acceptance before `AA`. | AC-14 |
| KYBERNETES-TARGET-0003 · Integration | Submit competing activations to independent Centrals. Lose the response on either side of commit and fail over the actual PostgreSQL primary. Check which candidate took effect and when peers may publish it. | Independent authoritative durability and immutable history, one effective selection, withheld unconfirmed effect and safe authoritative reconciliation before retry or publication. | AC-13, AC-15 |
| KYBERNETES-TARGET-0004 · Integration | Submit forbidden rollback, then authorised rollback from current revision B to prior accepted content A while a required capability is stale or absent. Recover current readiness separately. | Unchanged state on denial; new immutable revision C with A content, preserved A/B history, fresh Synkrisis reconciliation on current qualified observations, no inferred or restored grant, actual host only resumes when newly eligible. | AC-15 |
| KYBERNETES-MESH-0001 · Integration | Exercise equivalent registration/re-registration, heartbeat and observation, operational-state reporting, effective permission, enforcement-outcome reporting, state-change reception and deregistration/orderly shutdown via both CP-Mesh interfaces. Use Java JGroups notifications and non-Java HTTP polling. | Governed transport and operation outcomes, state changes received and actually enforced, registration lifecycle evidence on both paths. | AC-1, AC-2, AC-6, AC-10 |
| KYBERNETES-PERMISSION-0001 · Integration | Activate a confirmed target revision with connected and isolated Agents holding valid earlier permissions. Observe immediate supersession at authority, connected enforcement, isolated bounded continuation without renewal, earlier locally known restriction, and verified rejoin. | Correlated authoritative revision and grant identity, per-host timing relative to the established heartbeat timeout, no isolated renewal, observed hold and resumption only after current target/authority/readiness verification. | AC-3, AC-4, AC-6, AC-14, AC-15 |


### Preassigned vectors

Each vector fixes a distinct execution condition. Run the parent scenario at its stated boundary in each variant and report actual results under the full IDs.

| Vector | Condition |
| --- | --- |
| KYBERNETES-STATE-0002.01 | The authoritative transaction commits and the successful client response is not observed. |
| KYBERNETES-STATE-0002.02 | The transaction does not commit and its terminal response is not observed. |
| KYBERNETES-SERVICE-0001.01 | Impair only Echo synchronous delivery. |
| KYBERNETES-SERVICE-0001.02 | Impair only Echo asynchronous delivery. |
| KYBERNETES-SERVICE-0001.03 | Both Echo channels can deliver but authoritative Log-Persistence is unavailable. |
| KYBERNETES-SERVICE-0001.04 | One Log-Central is lost and verified functional capacity remains. |
| KYBERNETES-SERVICE-0001.05 | Lose logical Echo delivery capacity across the relevant deployment scope. |
| KYBERNETES-SERVICE-0001.06 | Lose logical Kybernetes functional capacity across the relevant deployment scope. |
| KYBERNETES-SERVICE-0001.07 | The optional viewer is unavailable while observed essential service paths continue. |
| KYBERNETES-HALT-0002.01 | Lose one HA member and retain authoritative persistence through the surviving member. |
| KYBERNETES-HALT-0002.02 | Isolate one Central from both members while another trusted path verifies functional persistence. |
| KYBERNETES-HALT-0002.03 | Establish loss of both members with one Agent reachable and one isolated. |
| KYBERNETES-TARGET-0001.01 | XML cannot be parsed. |
| KYBERNETES-TARGET-0001.02 | Well-formed XML violates the target schema. |
| KYBERNETES-TARGET-0001.03 | Schema-valid XML omits a dependency independently declared under the approved completeness boundary. |
| KYBERNETES-RECONCILE-0001.01 | A required registered Ergon disconnects while its capability remains in the confirmed target. |
| KYBERNETES-RECONCILE-0001.02 | A registered required Ergon remains connected while its qualified evidence establishes function below the required capability. |
| KYBERNETES-RECONCILE-0001.03 | The only qualifying observation of a required Ergon expires. |
| KYBERNETES-TARGET-0003.01 | Target activation commits but its successful response is lost before promotion. |
| KYBERNETES-TARGET-0003.02 | Target activation does not commit and its terminal response is lost before promotion. |
| KYBERNETES-PERMISSION-0001.01 | A connected Agent receives the update after activation and enforces the current decision. |
| KYBERNETES-PERMISSION-0001.02 | An isolated Agent retains its last valid permission, cannot renew, holds at heartbeat expiry and re-establishes authority on rejoin. |
| KYBERNETES-PERMISSION-0001.03 | A halt becomes locally known to an isolated Agent before heartbeat expiry. |
| KYBERNETES-PERMISSION-0001.04 | A Themis revocation becomes locally known to an isolated Agent before heartbeat expiry. |
| KYBERNETES-PERMISSION-0001.05 | An integrity failure invalidating authority becomes locally known to an isolated Agent before heartbeat expiry. |


## System verification and submission

- At 0.0.3 apply K01/K03, K12 and K13. Before accepting 0.0.4 execute every checkpoint case and vector including all outstanding negative controls and [K01–K11](../../design/evidence/software-0.0.2/001/after/kybernetes-outstanding-issues.md) on the integrated candidate at the specified levels. Include both predecessor System cases below. No historical result gains credit through this schedule change.

- Record the Administrator’s declared test obligations and completeness accountability, and the chosen ingress path’s existing admission and durability contract. Retain the original omitted-dependency vector when a dependency is explicitly declared independently of the omitted required entry. Do not credit an inferred obligation absent from all declarations. Keep the control-plane observation, live host test and full ingress-to-processing System evidence separate. Treat any unavailable governed dependency as an unmet prerequisite for its case.

- Link [THEMIS-RECOV-0004][themis] and [LOGGING-SYSTEM-0002][echo-control] to actual integrated hold/halt, Echo impairment, recovery, rejoin and enforced processing. Reuse evidence only where the actual boundary, candidate and oracle match. Record unmet System prerequisites explicitly. The separate end-to-end delivery/view [LOGGING-SYSTEM-0001][logging-system] remains subject to its qualified due point and environment.
- For AC-12, perform focused unit/component and integration checks, bounded solution-wide Maven regression and applicable integration (including explicit execution of live suites per module wiring), and review capability/ownership, scope, dependency, educational documentation, failure handling and privacy conformance. Capture exact authorised candidate and predecessor, commands, runtime/configuration identity, conditions, vector/executable references, timestamps, actual result and evidence. Record issued traces for authorisation, authoritative transactions, propagation and host enforcement with permitted identifiers.
- Report PASS, FAIL, TIMEOUT, STALLED and UNRESOLVED distinctly. Record unexecuted tests and the precise prerequisites, and preserve existing authorised deferrals. Use a bounded fault/progress window and collect process, transport and database evidence before termination where needed. Keep component and System evidence linked without counting a rerun or overlapping counts twice. Obtain explicit Solution Architect disposition for missing required evidence before acceptance.

[backlog]: ../../backlog/BacklogItem-0013-Kybernetes-Control-Plane-Initial-Implementation.v000.004.md
[system]: system-test-plan.md
[ids]: ../../governance/test-identification.md
[praxis]: ../../governance/software-development-praxis.md#6-solution-wide-candidate-submission-and-evidence
[themis]: themis-test-plan.md#themis-recov-0004
[echo-control]: logging-test-plan.md
[logging-system]: logging-test-plan.md
[previous]: kybernetes-test-plan.v000.003.md
[review]: ../../design/register/1.1.42/hcrl-1.1.42-001.complete.md
