<!-- Copyright (c) 2026 Mark Hunter. SPDX-License-Identifier: GPL-3.0-or-later -->

# BL-0017 · Consolidated planning readiness · 000.001

**Submitted for Solution Architect review · paradeigma-0.1.0/001.** All 17 [register entries](../../../../review/paradeigma-0.1.0/hcrl-paradeigma-0.1.0-001.pending.md) have dispositions. The scope is sufficiently defined to prepare bounded assignments. No implementation or execution authority follows. All eleven acceptance criteria remain unexecuted. The production baseline remains unaccepted and there is no Paradeigma candidate or Test Execution Baseline.

**Recommended sequence.** Take the common governance amendments through Architecture review first. Make BL-0018 the next engineering assignment once the applicable rules are accepted and in force. In parallel with that review, prepare the production deployment work and containment review. The first independent BL-0017 assignment is Increment 001. Waiting for every Mesh correction would unnecessarily delay offline configuration and deployment work.

## Decision record and planning revisions

The [pending HCRL](../../../../review/paradeigma-0.1.0/hcrl-paradeigma-0.1.0-001.pending.md) retains the full qualifications and history. All entries below carry ACCEPT WITH QUALIFICATIONS except DR-1 (limited planning authority) and DR-16 (ACCEPT). Each disposition applies only within its stated scope.

| Decision | Disposition and consequence |
| --- | --- |
| DR-1 | Planning provenance and manual checks only. No continuation into engineering by exception. |
| DR-2 / DR-3 | A / A. Independent paradeigma-X.Y.Z releases under generalised governance. Preserve exact dependencies and independent acceptance standings. |
| DR-4 | B. Closed target kinds and explicit capabilities. Separate tooling work after normative acceptance. |
| DR-5 | B. Controlled, replaceable production baseline. Preserve impact and verification correspondence. |
| DR-6 | Backlog and HLD 000.002 with Test Plan 000.003 form the qualified planning basis. Later consequential revisions retain their own review standing. |
| DR-7 | Inheritance-based protected resource access tied to genuine production containment. Category A remains gated. |
| DR-8 / DR-9 | A / A with amended discovery qualification 6. Complete bridged delivery and Python discovery within existing identity semantics. |
| DR-10 | B. Verification correction in Backlog and HLD 000.003 and Test Plan 000.004. Preserve aggregate Boolean MESSAGE, listener validation and uncertainty. Only RMI echoes the identifier and checksum. NOTIFICATION has no functional response. |
| DR-11 / DR-12 / DR-13 | A / A / A. Authentic provider composition, component-owned supervision and passive observations through established owners. |
| DR-14 | A. Test Plan 000.005 limits claims to initial functional correctness. Sustained campaigns remain separate. |
| DR-14.01 | Narrow A and qualified [assessment](../../../../../implementation/bl-0017-category-c-feasibility.v000.001.md). Qualifications 13–15 replace the provisional hold calculation and require continuous network isolation and integrated proof. |
| DR-15 | A. Preserve the [exact inventory](../../../../review/paradeigma-0.1.0/hcrl-paradeigma-0.1.0-001.pending.md#dr-15) of 20 Tasks and 21 unresolved events, distinct establishment directions, Report times and recovery obligation. |
| DR-16 | A. Yes for the six disclosed administrative and documentary categories only. New material issues require separate adjudication. |

Use [Backlog 000.004](../../../../../backlog/BacklogItem-0017-Paradeigma-Mesh-Network-Test-Bed.v000.004.md), [HLD 000.004](../../../../../implementation/bl-0017-design.v000.004.md), [Implementation Plan 000.002](../../../../../implementation/bl-0017-implementation-plan.v000.002.md) and [Test Plan 000.006](../../../../../testing/plans/paradeigma-mesh-test-plan.v000.006.md) together for consequential review and cite exact revisions in any assignment. [Vector index 000.004](../../../../../testing/plans/paradeigma-mesh-vectors.v000.004.csv) remains unchanged. DR-16 grants no blanket approval of substantive revisions.

## Architecture and governance prerequisites

* **Release governance.** [Architecture 1.1.52/001](../../../../review/1.1.52/hcrl-1.1.52-001.pending.md) remains pending for the [common amendments](bl-0017-governance-amendments.v000.001.md). Keep 1.1.51 separate. Require explicit normative adjudication and authorised application under release policy. Root Architecture remains 1.1.50. Neither prospective target allocates a release.
* **Evidence tooling.** Following that decision, separately assign [BL-0018 000.001](../../../../../backlog/BacklogItem-0018-Governed-Evidence-Targets.v000.001.md). Preserve entry points, historical validation and exact namespaces. Prove valid dispatch for all three target kinds, cross-stream isolation and rejection of unknown, malformed or unsupported operations before mutation. Keep allocation and publication Architecture-only. Verify regression and independent review before relying on the tooling. This removes a common execution-provenance obstacle without requiring Mesh changes.
* **Emergency Security Containment.** The [change proposal](mechane-security-containment-change-proposal.v000.001.md) identifies prospective 1.1.53/001 for separate review. Resolve durable local custody and loss, release races and freshness, replacement and scope, essential management availability, cessation criteria and CDI ownership before dependent implementation. This is new architectural work. No separate production simulation facility is justified.
* **Other production work.** Review DR-8/9 compatibility, Bootable packaging, managed execution, bootstrap authority and approved disclosure with their owners. Escalate any necessary contract change before application. No new identity model, Mesh supervisor or observation infrastructure is established. AX-04/18 preserve ownership, AX-07 security, AX-10 continuity and AX-08/14/15/17 independent evidence and explicit uncertainty.

## Proposed production assignments and sequencing

These are capability groupings for separately authorised Harmonia engineering. Existing components and historical tests establish starting points only. Retain their original verification limits. Integrate work with existing owner assignments where scope permits.

### 1. Establish authentic plant deployment and provider integration

**First production assignment.** Foundation ProcessingPlant and runtime composition owners coordinate [DR-11 provider work](bl-0017-provider-readiness.v000.001.md). The primary gap is integration. Complete missing production providers within their owners. Establish WildFly Bootable packaging, one CDI root per plant, qualified configuration and registration, explicit startup, managed shutdown and rollback. Reconcile Moirai workers, timers, cancellation, managed context and early supervision with WildFly. Resolve Camel participation where needed.

Bind Kybernetes configuration, registry, metrics and processing standing, Themis authority, Kleio audit and Echo diagnostics. Break bootstrap cycles without bypassing admission. Prove one participant and one Bridge first, including stale or unavailable authority, wrong trust, denied dispatch and cleanup. Extend to all eleven JVMs, both Python participants and all six domains for AC-3. No Weld substitution, unmanaged fallback or Paradeigma provider.

### 2. Complete authenticated Mesh discovery and forwarding

**Production capability deficiencies.** MeshDiscovery, MeshNodeEndpoint, DomainRoutingTable, MeshWebSocketGateway, Bridge forwarding and the Python binding jointly own DR-8/9. Retain resolveEndpointInstance(domain, role), distinguished Roles and current authorised Instance eligibility. Review transport-neutral counterpart permissions instead of adding a second transport list. Preserve original application identities and domain isolation.

Develop against agreed bindings alongside plant integration. Prove discovery, stale registration rejection, forwarding on shared and distinct Bridges, replies, deadlines and uncertainty on the integrated deployment. Prefer local forwarding on a shared Bridge. Verify all four language directions without a Conductor directory or relay. Coordinate expiry and eligibility with assignment 3. Preserve the DR-10 contract.

### 3. Complete autonomous supervision and passive evidence

**Incomplete existing implementation plus integration.** Use the managed runtime from assignment 1. [DR-12](bl-0017-supervision-readiness.v000.001.md) requires protected, immediate, non-overlapping fixed-delay watchdogs for each initialised actor. Endpoint owns peer responsiveness, communications and renewal. Repeater owns GossipRouter assessment. Gateway owns connections and bridged eligibility. Node and Bridge controllers assess collective capability. Kybernetes observes and reconciles broader circumstances. Preserve supervision during containment wherever possible without reopening restricted resources.

Move expiry and mutation out of MeshNodeEndpoint.connections() and DomainRoutingTable.wellbeing() into autonomous assessment. Test that reads do not change state. Demonstrate quiet-cluster renewal, loss, expiry, reassessment and recovery without test assistance. Apply the [22-point allocation](bl-0017-observation-capability-allocation-and-readiness.v000.001.md) across assignments 1–4. Mesh and Python producers must expose missing stage, topology and Parcel correlation facts. Kybernetes supplies current state and metrics, Echo operational history and Kleio policy-governed audit. Provider wiring alone cannot recover overwritten events. Verify safe disclosure, currency, loss and overhead. Return genuinely unrepresentable or undisclosable facts for adjudication. AC-6 and AC-9 remain open.

### 4. Implement production containment and specialised resource control

**After separate architecture authority.** Calliope supplies agreed model values. MechaneSoftwareComponent enforces independent latched containment without waiting for ordinary lifecycle locks. Themis Central and Satellite own durable directives, local custody and reconciliation. Only Themis may release. Kybernetes reports effectiveness, Kleio retains audit and Echo diagnostics. Verify failure escalation, restart, races and absence of automatic resumption. Integrate with assignments 1 and 3 before claiming containment-safe behaviour.

MeshRepeater retains private ownership and minimal protected cessation and restoration mechanisms. Prove actual listener and client cessation and safe restoration. Only the Paradeigma inheritor later induces Category A, bypassing HALT without a directive, state transition, notification or reassessment. Genuine restrictions prevail. Prove sibling, JVM and lifecycle continuity independently. This gates AC-7 and dependent work.

## Paradeigma progression

Each increment needs an explicit assignment, exact inputs, applicable governance and provenance, focused verification, Solution Architect review and authority for progression. Technical independence does not reorder the approved increments.

| Increment | Independent work and remaining gate |
| --- | --- |
| 001 | Full offline scope can proceed independently of production corrections after release governance, evidence support and assignment authority. Verify leaf isolation, three input contracts, topology, secure mounts and deterministic Compose rendering without launching services (AC-1/2). |
| 002 | Packaging design can use known contracts. Live completion requires authentic composition, authenticated eligibility, discovery and traffic, current supervision and applicable Bridge ownership (AC-3/4). |
| 003 | Seeded scheduling, synthetic envelopes and durable writer tests are technically separable. Actual per-exchange correlation needs production observations and functioning participants (AC-4/5/6). |
| 004 | Offline command, schedule and partial-action checks are separable. Live A requires assignment 4. B requires authentic restart. C requires integrated Docker proof. All require independent witnesses and safe cleanup (AC-3/5/7/8/10). |
| 005 | The immutable analysis corpus and offline report regeneration are technically independent. Live fidelity needs complete authorised streams and uncertainty handling (AC-6/9). |
| 006 | No independent integrated exit. Freeze the candidate and exercise all applicable cases and both short runs. Reconcile every gap before recommendation (AC-10/11). |

## Dependency replacement and release gates

1. **Before adoption.** Preserve the [DR-5](../../../../review/paradeigma-0.1.0/hcrl-paradeigma-0.1.0-001.pending.md#dr-5) unaccepted Production Dependency Baseline at commit `e051a959b2cec15e8d470f485c35edee762e8315`, tree `8a2c393a0a6850a36e03d79325c1260ef6f6df13`. Compare proposed source, build, native Python dependencies, provider, contract, behaviour, security and deployment changes to that baseline. Identify affected ACs, Test Points and vectors. Obtain explicit Solution Architect replacement authority. Production corrections do not automatically change the dependency.
2. **Before execution.** Identify the Paradeigma Engineering Candidate separately. Bind both identities to exact builds, image digests, configuration, credentials by reference, deployment and environment in the Test Execution Baseline. Preserve original attribution. Reverify affected paths, including shared provider and evidence effects. Reuse earlier results only with explicit continuing applicability. Retain applicable regression and conformance. Require execution authority, preflight capacity, clock bounds, independent writers, monitoring, isolation and safe recovery.
3. **Integrated proof.** Preserve 15 cases and 9,843 vectors with individual dispositions. Require all 1,620 positive normal subjects independently witnessed for an unqualified baseline. Keep [A/B](../../../../../testing/plans/paradeigma-mesh-test-plan.v000.006.md#short) unchanged. Run [C](../../../../../testing/plans/paradeigma-mesh-test-plan.v000.006.md#category-c) separately with prebounded D/R, full W after independent complete loss and at least W after confirmed return, nominal 3W + D + R. Preserve 1,620 U traffic conditions and CONTROL .10. Prove process and Instance continuity, effective isolation throughout, no management fallback, partial-action safety, equivalent attachment restoration and unassisted recovery. Missing proof remains visible. Return genuine blockers for adjudication.
4. **Acceptance.** Verify cleanup, offline reconstruction, production isolation, applicable component, solution-wide regression, integration, security, architecture, Implementation Guide and [System](../../../../../testing/plans/system-test-plan.md) obligations. Preserve independent apparatus, observed production and conformance findings. Require explicit treatment of missing or failed obligations, exact-candidate evidence, separate Solution Architect acceptance and eventual HCRL confirmation. Preserve accepted release inputs and evidence without changing dependency standing. Initial correctness conveys no endurance, indefinite retention or production SLA. Sustained A/B campaigns require separate post-acceptance authority.
5. **Provenance.** Carry DR-15 into closure evidence. The DR-16 Task is outside its inventory. Recover the authoritative entry time and prefix or obtain separate treatment before closure. This planning submission supplies no release, closure, Git or implementation authority.
