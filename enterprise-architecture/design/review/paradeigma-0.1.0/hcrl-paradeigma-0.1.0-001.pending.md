<!-- Copyright (c) 2026 Mark Hunter. SPDX-License-Identifier: GPL-3.0-or-later -->

| Decision Review | Subject | Solution Architect Disposition | Comment |
| --- | --- | --- | --- |
| [DR-1](#dr-1) | Planning exception | Authorised for planning only | §1.5 direction in Task |
| [DR-2](#dr-2) | Independent Paradeigma release stream | ACCEPT WITH QUALIFICATIONS | Option A and all seven qualifications. Unaccepted dependencies require precise identification and preservation. |
| [DR-3](#dr-3) | Normative governance changes | ACCEPT WITH QUALIFICATIONS | Option A and all nine qualifications. Preparation only, separate Architecture adjudication required. |
| [DR-4](#dr-4) | Evidence tooling | ACCEPT WITH QUALIFICATIONS | Option B and all eleven qualifications. Separate assignment after normative acceptance. |
| [DR-5](#dr-5) | Source dependency | ACCEPT WITH QUALIFICATIONS | Option B and all ten qualifications. Initial production dependency pinned. Replacement requires explicit authorisation. |
| [DR-6](#dr-6) | Planning package | Test Plan 000.003 — ACCEPT WITH QUALIFICATIONS | Agreed planning basis only. All outstanding decisions and execution gates retained. |
| [DR-7](#dr-7) | Category A resource boundary | ACCEPT WITH QUALIFICATIONS | Alternative inheritance-based resource access. AC-7 and dependent gates remain open. |
| [DR-8](#dr-8) | Python-to-Python delivery | ACCEPT WITH QUALIFICATIONS | Option A, eleven qualifications and three principles. Production deficiency. AC-4 remains open. |
| [DR-9](#dr-9) | Python target resolution | ACCEPT WITH QUALIFICATIONS | Option A, qualification 6 amended. Existing discovery contract retained. Python capability outstanding. |
| [DR-10](#dr-10) | MESSAGE echo | ACCEPT WITH QUALIFICATIONS | Option B, twelve qualifications plus uncertainty. Paradeigma verification corrected. Production Boolean contract retained. |
| [DR-11](#dr-11) | Plant and provider composition | ACCEPT WITH QUALIFICATIONS | Option A, fourteen qualifications. WildFly Bootable and authentic production providers. AC-3 remains gated. |
| [DR-12](#dr-12) | Autonomous framework supervision | ACCEPT WITH QUALIFICATIONS | Option A, sixteen qualifications. Existing supervision obligations incompletely implemented. Execution remains gated. |
| [DR-13](#dr-13) | Passive observation fidelity | ACCEPT WITH QUALIFICATIONS | Option A, eighteen qualifications. Existing owners retained. Two mutating reads require correction. AC-6 and AC-9 remain gated. |
| [DR-14](#dr-14) | Short verification and later use | ACCEPT WITH QUALIFICATIONS | Option A, seventeen qualifications. Initial functional correctness only. Later campaigns separate. See subsequent DR-14.01 disposition. |
| [DR-14.01](#dr-14-01) | Complete unavailability context | ACCEPT WITH QUALIFICATIONS | Docker mechanism accepted for planning with qualifications 1–15. Separate 3W + D + R run. Integrated proof outstanding. |
| [DR-15](#dr-15) | Temporal provenance | ACCEPT WITH QUALIFICATIONS | Option A, qualifications 1–11. Bounded exception for 20 Task records covering 21 issuance events. |
| [DR-16](#dr-16) | Bounded Minutiae | ACCEPT | Option A. Six disclosed categories only, subject to six qualifications. |

# HCRL — Paradeigma 0.1.0 / 001 · BL-0017 establishment

**Planning entry history · planning accepted with qualifications and suspended.** Target `paradeigma-0.1.0/001` under the limited planning exception. The Solution Architect supplied the identifiers, scope, layout, sequence and branch clarification in the [Task][task]. Codex prepared the proposed arrangements against [Architecture 1.1.50](../../register/1.1.50/hcrl-1.1.50-001.complete.md) and [recorded source][governance]. Original submission [BL-0017][item] revision 000.001. See [DR-6](#dr-6) for the earlier planning basis and the [planning disposition](#planning-baseline) for the accepted revisions. No accepted Paradeigma predecessor established. No implementation candidate, tests, waiver, release allocation, Git mutation, final confirmation or publication. All AC-1 through AC-11 remain unexecuted. The [design dependency review][design] supports DR-7 through DR-13.

<a id="increment-001"></a>
## Increment 001 · COMPLETE WITH QUALIFICATIONS · BL-0017 SUSPENDED

The [Solution Architect decision](../../evidence/paradeigma-0.1.0/001/before/ai-agent-tasks/unresolved-bl-0017-increment-001-disposition.md) accepts the offline foundation and all
24 assigned vectors (6 isolation, 13 configuration, 5 deployment) for manifest
`fe0e0e8e3d84796b9e30ef3642b8293347a237a6e8b733cdfd571489eeab684e`. The Solution Architect confirms the active branch
`feature/BL-0017-Paradeigma-0.1.0`. [Recording Report](../../evidence/paradeigma-0.1.0/001/after/ai-agent-reports/20261227T070108Z-bl-0017-increment-001-disposition.md).

Retain the verification limitations below, including disabled Maven test execution,
outstanding solution-wide and live System proof, independent review and dependency
correspondence. The Solution Architect subsequently directed “Accept the bounded
temporal provenance exception for the current adjudication Task.” This applies only
to the linked Increment 001 disposition Task. Its original issuance time and filename
prefix remain unresolved pending attributable evidence. The Report timestamp stands.

The Solution Architect reports having committed and pushed the current state as
Snapshot 1. This records the supplied attribution only. No commit identifier or
independent Git confirmation is asserted. Junie owns all implementation and
corrective engineering. Codex retains design, governance and independent review.

Suspend BL-0017 before Increment 002 pending the [required BL-0016 capabilities](../../../implementation/bl-0016-progress.md#resumption).
Keep DR-5 replacement authority, impact assessment, reverification and separate
progression authority in force. This HCRL remains pending. No release acceptance.

### Increment 001 submission history

Following [BL-0018 completion](../software-0.0.4/hcrl-software-0.0.4-001.pending.md#dr-10),
the [shared instruction](../../evidence/paradeigma-0.1.0/001/before/ai-agent-tasks/unresolved-bl-0017-increment-001.md) directs Increment 001 using the accepted
planning baseline below. All decisions stand. The same issuance event lacks
an authoritative timestamp and prefix. Preserve the software-side exception
and obtain explicit Paradeigma treatment before closure. No new dispensation.

[Implementation Report](../../evidence/paradeigma-0.1.0/001/after/ai-agent-reports/20261227T065902Z-bl-0017-increment-001.md) and [candidate](../../evidence/paradeigma-0.1.0/001/after/bl-0017-increment-001/candidate.sha256)
record the structural and offline scope of BL-0017 000.004. AC-1 and offline AC-2
passed 6 isolation, 13 configuration and 5 deployment vectors. All 71 reactor
projects built with Maven tests disabled. Request review of this increment only.
No claim of live isolation or completion of other cases. Solution-wide regression,
integration, System evidence, independent review, DR-5 correspondence and later
production gates remain open. No implicit progression or release acceptance.
The historical planning statements below describe the earlier unexecuted state.

<a id="planning-baseline"></a>
## Planning baseline and suspension · ACCEPT WITH QUALIFICATIONS

The [Solution Architect disposition](../../evidence/paradeigma-0.1.0/001/before/ai-agent-tasks/unresolved-planning-readiness-and-governance-review.md) accepts [readiness assessment 000.001](../../evidence/paradeigma-0.1.0/001/after/bl-0017-planning-readiness.v000.001.md), [BL-0017 000.004](../../../backlog/BacklogItem-0017-Paradeigma-Mesh-Network-Test-Bed.v000.004.md), [High-Level Design 000.004](../../../implementation/bl-0017-design.v000.004.md), [Implementation Plan 000.002](../../../implementation/bl-0017-implementation-plan.v000.002.md) and [Test Plan 000.006](../../../testing/plans/paradeigma-mesh-test-plan.v000.006.md) with its [000.004 inventory](../../../testing/plans/paradeigma-mesh-vectors.v000.004.csv) as the engineering planning baseline. Preserve all 15 cases and 9,843 vectors, including 1,621 complete-unavailability conditions. This disposition qualifies the assessment's proposed ordering and its earlier temporal status.

**Planning sufficiently established and suspended** pending resolution of governance and production engineering dependencies. All 17 decisions and qualifications remain in force. This HCRL remains pending. AC-1 through AC-11 remain unexecuted. No implementation, dependency replacement, verification waiver, release acceptance or closure follows.

[Planning acceptance Report](../../evidence/paradeigma-0.1.0/001/after/ai-agent-reports/20261227T034811Z-planning-readiness-and-governance-review.md) records the inventory checks and allocation correspondence.

### Agreed engineering sequence

1. [Architecture 1.1.52/001](../1.1.52/hcrl-1.1.52-001.pending.md) — generalised release governance.
2. [Architecture 1.1.53/001](../../evidence/paradeigma-0.1.0/001/after/mechane-security-containment-change-proposal.v000.001.md) — Emergency Security Containment, subject to separate architectural acceptance.
3. [BL-0018](../../../backlog/BacklogItem-0018-Governed-Evidence-Targets.v000.001.md) — governed release targets in evidence tooling.
4. BL-0017 Increment 001 — structural and deployment foundation.
5. Resume [BL-0016 Mechane Foundation 000.006](../../../backlog/BacklogItem-0016-Mechane-Foundation.v000.006.md) for coordinated increments covering authentic ProcessingPlant deployment and providers, Mesh discovery and forwarding, autonomous supervision and passive observation, and separately approved containment and specialised resource control. Preserve the assessment's production owners, deficiencies, dependencies and independent proofs. No separate items or release targets.
6. Obtain explicit [DR-5](#dr-5) replacement authority after impact analysis. Preserve precise dependency provenance and standing, bind the exact Test Execution Baseline, reverify affected behaviour and retain all applicable regression and conformance checks.
7. Remaining BL-0017 increments and integrated verification, including unchanged A/B and separate Category C.
8. Independent Paradeigma 0.1.0 release acceptance.
9. Separately authorised sustained Mechane resilience campaigns.

Each step requires its own applicable authority and gates. Review identifiers confer no allocation. The ordering governs over earlier recommendations for parallel work.

<a id="dr-1"></a>
## DR-1 — Planning exception

The Solution Architect explicitly authorised the §1.5 exception in the [Task][task] for this pending review and BL-0017 planning Task/Report provenance. Manual verification applies where target support is absent. It grants no implementation, release acceptance, permanent rule or tooling change. No BL-0016 dispensation applies.

<a id="dr-2"></a>
## DR-2 — Independent Paradeigma release stream

Approve formal establishment of paradeigma-X.Y.Z for the simulation leaf, starting with paradeigma-0.1.0 with no asserted predecessor and intended immutable tag paradeigma-0.1.0. Scope first acceptance to the Mesh test bed, retain clinical modules outside change scope and keep Harmonia software and Architecture acceptance independent. Current software governance recognises only a solution-wide software stream.

### Solution Architect disposition — ACCEPT WITH QUALIFICATIONS

The [Solution Architect](../../evidence/paradeigma-0.1.0/001/before/ai-agent-tasks/unresolved-bl-0017-dr-2-release-stream.md) accepts Option A and establishes Paradeigma as an independently governed simulation and verification release stream using `paradeigma-X.Y.Z`. All seven qualifications apply.

1. Preserve Paradeigma production isolation.
2. Require each Paradeigma release to identify its exact production dependency baseline.
3. Preserve applicable integrated regression, architecture and conformance verification.
4. Establish `paradeigma-0.1.0` as the initial target with no asserted predecessor.
5. Limit the initial delivery scope to the Mesh Network Test Bed, leaving existing clinical simulation modules unchanged.
6. Preserve independent acceptance authority for Harmonia Software, Architecture and Paradeigma.
7. Require separate authorisation of consequential normative governance and tooling changes.

A Paradeigma release may depend on an unaccepted Harmonia Software engineering candidate provided the exact dependency baseline is precisely identified and preserved. Acceptance of Paradeigma does not constitute or imply acceptance of its production dependencies.

This disposition selects no specific dependency candidate and leaves all execution gates in force. Consequential normative governance and tooling changes require separate adjudication and authorisation. The HCRL remains pending. No implementation, release acceptance or Git operation is authorised.

[Recording checks](../../evidence/paradeigma-0.1.0/001/after/ai-agent-reports/20261226T235520Z-bl-0017-dr-2-release-stream.md) confirmed the scope of the entry and preservation of the other decisions.

<a id="dr-3"></a>
## DR-3 — Normative governance changes

Approve separate Architecture review of the [proposed contract changes][governance], including preservation, verification, lifecycle dispatch, common template and agent instructions. Preserve normal solution-wide checks and existing System gates. Apply the governed patch rule only upon separately accepted normative change. This log cannot enact that change.

### Solution Architect disposition — ACCEPT WITH QUALIFICATIONS

The [Solution Architect direction](../../evidence/paradeigma-0.1.0/001/before/ai-agent-tasks/unresolved-bl-0017-dr-3-governance.md) accepts Option A. Extend the existing Harmonia normative framework for independent Paradeigma simulation and verification releases. Generalise the common lifecycle wherever practical. Introduce stream-specific provisions only for genuine semantic distinctions. All nine qualifications apply.

1. Establish `paradeigma-X.Y.Z` as a recognised formal governance target.
2. Retain the common Architecture Review, HCRL, Task and Report provenance model.
3. Preserve independent release versioning, acceptance, closure and historical preservation.
4. Preserve applicable component, integration, regression, architectural conformance and production isolation verification obligations.
5. Require precise identification and historical preservation of production dependency baselines necessary to substantiate accepted Paradeigma releases, including unaccepted engineering candidates.
6. Preserve the original acceptance standing of every production dependency.
7. Preserve existing Harmonia Software and Architecture release semantics, including existing System Test Plan obligations.
8. Subject the normative changes to a separate Architecture-target review and Solution Architect acceptance, with the applicable Architecture patch increment upon acceptance.
9. Retain separate adjudication and authorisation for consequential tooling changes.

Historical preservation serves the release relying on the evidence. Preserving an unaccepted production engineering candidate as a dependency of an accepted Paradeigma release leaves that candidate unaccepted.

The [proposed amendments](../../evidence/paradeigma-0.1.0/001/after/bl-0017-governance-amendments.v000.001.md) are prepared for separate Architecture review. The existing prospective 1.1.51/001 review concerns unrelated work. No target is assigned here. No normative application, tooling modification, implementation, release acceptance or Git operation is authorised.

[Preparation checks](../../evidence/paradeigma-0.1.0/001/after/ai-agent-reports/20261226T235813Z-bl-0017-dr-3-governance.md) confirmed correspondence for eight source comparisons. The maintained contracts remain unchanged.

<a id="dr-4"></a>
## DR-4 — Evidence tooling

Approve separate work to recognise a third strict target kind, retaining existing validation and Architecture-only preparation. The current parser rejects this identifier. Require the positive, negative and isolation tests in the [governance proposal][governance]. No tooling has changed.

### Solution Architect disposition — ACCEPT WITH QUALIFICATIONS

The [Solution Architect direction](../../evidence/paradeigma-0.1.0/001/before/ai-agent-tasks/unresolved-bl-0017-dr-4-evidence-targets.md) accepts Option B. Apply KISS with a closed enumeration of governed release target kinds and explicit capability associations. All eleven qualifications apply.

1. Recognise only Architecture, Harmonia Software and Paradeigma as governed target kinds.
2. Retain the strict numeric version grammar and exact case-sensitive stream prefixes. Reject malformed and unrecognised identifiers.
3. Reuse common Task/Report emission, iteration validation, timestamp verification and evidence correspondence mechanisms.
4. Isolate full target namespaces, including HCRLs and evidence at identical numeric versions.
5. Preserve Architecture-only ArchiMate review preparation, Architecture release allocation and Continuum publication.
6. Fail closed on unsupported target-operation combinations before consequential processing or filesystem mutation.
7. Preserve existing Architecture and Harmonia Software evidence paths, identifiers and validation behaviour.
8. Prohibit arbitrary user-defined streams, plugins, dynamic handler registration and external capability configuration.
9. Preserve operational entry points and keep the change proportionate. Introduce no additional lifecycle framework.
10. Require independent positive, negative, regression and cross-stream isolation tests, including unchanged governed artefacts on rejection.
11. Prepare a separate bounded engineering assignment for execution only after acceptance of the applicable normative governance changes.

The previously unassigned DR-2 and DR-3 amendments now have a confirmed available [prospective Architecture 1.1.52/001 review](../1.1.52/hcrl-1.1.52-001.pending.md). The unrelated 1.1.51/001 work remains separate. This assignment allocates no release. [Proposed BL-0018 000.001](../../../backlog/BacklogItem-0018-Governed-Evidence-Targets.v000.001.md) defines the future tooling work. It grants no execution authority. No tooling implementation, normative application, release acceptance or Git operation is authorised.

[Preparation checks](../../evidence/paradeigma-0.1.0/001/after/ai-agent-reports/20261227T000052Z-bl-0017-dr-4-evidence-targets.md) confirmed target separation and review correspondence.

<a id="dr-5"></a>
## DR-5 — Source dependency

The [entry record][governance] establishes matching BL-0016 and BL-0017 tips, origin and common ancestor at e051a959b2cec15e8d470f485c35edee762e8315 with clean entry status. Confirm use as pinned engineering input subject to the capability gates below. Require explicit replacement review if production changes. No production acceptance follows.

### Solution Architect disposition — ACCEPT WITH QUALIFICATIONS

The [Solution Architect direction](../../evidence/paradeigma-0.1.0/001/before/ai-agent-tasks/unresolved-bl-0017-dr-5-source-dependency.md) accepts Option B, a controlled, replaceable engineering dependency baseline. Distinguish three records.

| Identity | Meaning and current standing |
| --- | --- |
| Production Dependency Baseline | The exact production engineering inputs consumed by BL-0017. The initial source is designated below. It remains unaccepted production software. |
| Paradeigma Engineering Candidate | The exact Paradeigma test-bed implementation under review, identified independently of the production inputs. No candidate is established here. |
| Test Execution Baseline | The precise combination of those two identities and the applicable build, configuration and deployment artefacts actually exercised. Attribute every run and result to that combination. No execution is established here. |

All ten qualifications apply.

1. **Initial baseline.** Establish commit `e051a959b2cec15e8d470f485c35edee762e8315` and source tree `8a2c393a0a6850a36e03d79325c1260ef6f6df13` as the initial BL-0017 Production Dependency Baseline.
2. **Acceptance standing.** Preserve its status as an unaccepted Harmonia Software engineering candidate.
3. **Dependency scope.** Identify all applicable source, build inputs, artefacts, native Python dependencies and effective configuration.
4. **Controlled replacement.** Require explicit Solution Architect authorisation before adopting a replacement. Preserve precise provenance linking the original and proposed baselines.
5. **Impact assessment.** Before replacement identify changes to contracts, behaviour, dependencies and architectural implications, and determine the affected Paradeigma verification obligations.
6. **Verification correspondence.** Bind each result to its exact Test Execution Baseline. Reverify affected behaviour. Preserve earlier evidence and rely on it for the changed baseline only where continuing applicability is explicitly established. Retain the original attribution. No applicable regression or conformance obligation is waived.
7. **Historical preservation.** Preserve each accepted Paradeigma release’s exact dependency baseline and substantiating evidence irrespective of later production development or acceptance.
8. **Production ownership.** Reserve production corrections for separately authorised production engineering activities. Preserve Paradeigma production isolation.
9. **Capability gates.** Retain all outstanding decisions and execution gates. Baseline designation supplies no capability waiver.
10. **Release separation.** Keep Paradeigma and production acceptance decisions independent. Neither dependency selection nor replacement constitutes production acceptance. DR-2 continues to permit reliance on a precisely identified and preserved unaccepted candidate.

No production modification, dependency replacement, implementation, release acceptance or Git operation is authorised.

[Recording checks](../../evidence/paradeigma-0.1.0/001/after/ai-agent-reports/20261227T000222Z-bl-0017-dr-5-source-dependency.md) confirmed correspondence with the recorded source identifiers.

<a id="dr-6"></a>
## DR-6 — Planning package

**Original submission**

Review [BL-0017][item], [design][design], [six increments][plan] and [test plan][tests] at revision 000.001. The approved module layout and sequence are retained. Approve the proposed configuration, evidence and verification contracts subject to individual decisions. Each increment needs a separate assignment, focused evidence and Solution Architect review. No execution is requested here.

### Planning correction

The [Solution Architect direction](../../evidence/paradeigma-0.1.0/001/before/ai-agent-tasks/unresolved-bl-0017-planning-correction.md) withheld acceptance of the original item and design because the architecture and subjects of verification were insufficiently defined. Review [BL-0017 000.002](../../../backlog/BacklogItem-0017-Paradeigma-Mesh-Network-Test-Bed.v000.002.md) and its [High-Level Design 000.002](../../../implementation/bl-0017-design.v000.002.md). The proposed reference uses every ordered distinct participant pair in six domains, with 540 directed flows and 1,620 function qualifications bound to named Test Points. The external Conductor remains outside membership. Python participates through Bridge crossings. The population defines intended relationships independently of the original 72 vectors.

The [plan impacts](../../../implementation/bl-0017-plan-impacts.v000.002.md) reserve implementation and verification plan revision until design acceptance. The 000.001 plans remain unchanged. DR-7 through DR-13 remain open, including unsupported flows, acknowledgement semantics and visibility. Retain independent release decisions and the DR-15 uncertainty for this correction too. [Catalogue checks](../../evidence/paradeigma-0.1.0/001/after/ai-agent-reports/20261226T232808Z-bl-0017-planning-correction.md) address document consistency only. No implementation, acceptance, release or iteration advance.

### Test Plan redevelopment

The [Solution Architect direction](../../evidence/paradeigma-0.1.0/001/before/ai-agent-tasks/unresolved-bl-0017-test-plan-redevelopment.md) establishes the revised item and HLD as satisfactory inputs and rejects Test Plan 000.001 for insufficient individual behavioural obligations. Review [Test Plan 000.002](../../../testing/plans/paradeigma-mesh-test-plan.v000.002.md) and its [traffic bindings](../../../testing/plans/paradeigma-mesh-traffic.v000.002.csv). The proposal identifies 108 component and 9,724 interaction obligations, each with a permanent vector. The 72 former vectors retain historical classification correspondence. Section 8 identifies downstream plan impacts. No changes to inputs or Implementation Plan. DR-7 through DR-13 remain open. DR-15 also applies to this instruction. [Specification checks](../../evidence/paradeigma-0.1.0/001/after/ai-agent-reports/20261226T233910Z-bl-0017-test-plan-redevelopment.md) passed for catalogue correspondence and unique bindings. No runtime verification.

### Test Plan 000.003 review

The [Solution Architect direction](../../evidence/paradeigma-0.1.0/001/before/ai-agent-tasks/unresolved-bl-0017-test-plan-003.md) withheld acceptance of 000.002 because individual cases required readers to reconstruct the specification across tables. Review [000.003](../../../testing/plans/paradeigma-mesh-test-plan.v000.003.md) and its [vector index](../../../testing/plans/paradeigma-mesh-vectors.v000.003.csv). The 15 cases now describe their own contexts, procedures and assertions. Reusable definitions replace repeated statements while the index preserves all 9,832 vector identities and former requirement correspondence. No substantive change to verification scope is proposed. The earlier planning inputs, production questions and DR-14.01 stand. DR-15 applies to this instruction. [Document checks](../../evidence/paradeigma-0.1.0/001/after/ai-agent-reports/20261226T234906Z-bl-0017-test-plan-003.md) passed for binding correspondence and local navigation. No execution results.

### Solution Architect disposition — ACCEPT WITH QUALIFICATIONS

The [Solution Architect direction](../../evidence/paradeigma-0.1.0/001/before/ai-agent-tasks/unresolved-bl-0017-qualified-planning-acceptance.md) accepts [Test Plan 000.003](../../../testing/plans/paradeigma-mesh-test-plan.v000.003.md) with qualifications following representative review of Configuration Validation (PARADEIGMA-CONFIG-0001), Functional Mesh Traffic (PARADEIGMA-TRAFFIC-0001) and Repeater Failure and Recovery (PARADEIGMA-REPEATER-0001).

The agreed planning basis comprises [BL-0017 000.002](../../../backlog/BacklogItem-0017-Paradeigma-Mesh-Network-Test-Bed.v000.002.md), [High-Level Design 000.002](../../../implementation/bl-0017-design.v000.002.md) and Test Plan 000.003 with its [vector index](../../../testing/plans/paradeigma-mesh-vectors.v000.003.csv). Consequential changes remain subject to explicit Design Decision adjudication. The earlier submissions and dispositions remain historical.

All outstanding Design Decisions, production dependencies and associated execution gates remain in force, including DR-14 and DR-14.01. The representative review establishes no execution result or waiver. [Recording checks](../../evidence/paradeigma-0.1.0/001/after/ai-agent-reports/20261226T235404Z-bl-0017-qualified-planning-acceptance.md) confirmed planning input correspondence. The Implementation Plan retains its prior standing. This HCRL remains pending. No implementation, production modification, release acceptance or Git operation is authorised.

<a id="dr-7"></a>
## DR-7 — Category A resource boundary

MeshRepeater privately owns LimitedRouter and exposes no approved independent interruption and restoration via RouterPort or MeshBridge. Keep AC-7 mandatory. Refer the missing general resource ownership capability for separate production adjudication before Increment 004. Lifecycle stop, replacement router and simulated partition cannot meet this criterion.

### Solution Architect disposition — ACCEPT WITH QUALIFICATIONS

The [issued direction](../../evidence/paradeigma-0.1.0/001/before/ai-agent-tasks/unresolved-bl-0017-dr-7-containment.md) selects **alternative inheritance-based resource access** in place of the proposed separate production abstraction. Introduce neither a separate resource-management abstraction nor an independently controllable resource-binding framework. The original capability gap above remains until separately authorised engineering and verification.

**Production purpose.** Establish Emergency Security Containment in MechaneSoftwareComponent. Themis owns authority. The component enforces locally and specialised inheritors contain their resources. Kybernetes observes effectiveness, Kleio preserves security audit evidence and Echo provides operational diagnostics. Themis-directed or autonomous HALT immediately inhibits functional admission and initiates resource containment independently of the ordinary lifecycle lock, orderly drain, persistence or Central acknowledgement. It takes precedence over lifecycle and operational reconciliation and remains distinct from STOP and SHUTDOWN.

ContainmentState is independent of lifecycle and health. UNKNOWN, HALTING, HALTED and HALT_FAILED all prohibit functional work. Distinguish initiation from confirmed cessation. Failure retains the latch and requires security escalation. Only UNRESTRICTED permits consideration of work under other applicable controls. Any applicable Instance or Role Topic restriction suffices to prohibit work. Only Themis may authorise RELEASE of a restriction. All must clear before work is permissible. Release never resumes work automatically. Ordinary lifecycle and operational reconciliation govern resumption.

Themis Central PostgreSQL preserves authoritative directives. The host-local Satellite durably records autonomous containment pending reconciliation. Preserve issuance and release authority, provenance, reason, scope and evidence correlation. Persistence failure cannot prevent containment. Establish standing before functional startup and prevent bypass through lifecycle, disconnection or applicable replacement.

**Category A qualifications.** MeshRepeater retains private ownership and specialises containment using protected resource cessation. Only the Paradeigma-specific inheritor exercises the underlying mechanisms for test induction and restoration on its own actual production GossipRouter. Bypass public HALT. Create no Themis directive, initiate no ContainmentState or LifecycleState transition and supply no explicit failure notification or reassessment instruction. Preserve the containing JVM and siblings. Restore infrastructure only. Mechane detects, reports and recovers independently. All simulation behaviour stays in Paradeigma.

Retain authenticated, authorised, run-scoped and replay-protected control, audit and credential protection. Expose no raw handle or public test control in production. Verify unique CDI ownership, exact target and generation, concurrency with startup, shutdown and genuine HALT, stale command rejection and no resource leaks. Real containment always prevails. Independently witness listener and client loss, restoration, unaffected sibling routers and gateways, JVM and lifecycle continuity and unassisted framework behaviour. A running flag alone cannot establish cessation.

**Review and gates.** See the [decision capture](../../../../docs/scratchpad/Todo-MechaneSecurityContainment-01.md) and [Architecture Change Proposal 000.001](../../evidence/paradeigma-0.1.0/001/after/mechane-security-containment-change-proposal.v000.001.md). Identify prospective Architecture 1.1.53/001 for separate review only. Kybernetes operational clearance cannot release security containment. Local durable custody, lost-state recovery, replacement scope, concurrent release, CDI selection and faithful router cessation remain to be resolved or demonstrated. Keep AC-7, Increment 004 and dependent execution and integrated verification gates open until implementation and independent demonstration. Preserve DR-5 replacement control and all other gates. No normative application, engineering, dependency change or release acceptance. DR-15 applies to this instruction.

[Investigation and document checks](../../evidence/paradeigma-0.1.0/001/after/ai-agent-reports/20261227T001646Z-bl-0017-dr-7-containment.md) cover static evidence only.

<a id="dr-8"></a>
## DR-8 — Python-to-Python delivery

The native-destination rule excludes a bridged target. Retain the direct coverage requirement and seek separate production disposition before Increment 002. A Java relay would test a different route. Affected AC-4 vectors remain open.

### Solution Architect disposition — ACCEPT WITH QUALIFICATIONS

The [Solution Architect direction](../../evidence/paradeigma-0.1.0/001/before/ai-agent-tasks/unresolved-bl-0017-dr-8-delivery.md) accepts Option A. The native destination restriction is a production capability deficiency. A Python Node participates fully in the Mesh. WebSocket and JGroups are transport choices. The existing BL-0017 verification scope stands.

**Three architectural principles**

* **Transport transparency.** The origin need not know whether the destination is native or bridged.
* **Placement transparency.** Neither participant needs to know which MeshBridge serves the other.
* **Identity preservation.** MeshBridge forwards communications. The original application endpoints retain their identities in both directions.

**Eleven accepted qualifications**

1. Mechane owns production bridged-to-bridged delivery. All simulation behaviour remains in Paradeigma.
2. Support shared and distinct MeshBridges with identical externally observable communication semantics.
3. Confine forwarding to the applicable communications domain and Mesh Cluster.
4. Preserve the authenticated origin and its authorised identity throughout forwarding. The Bridge gains no application-origin authority.
5. Require current eligible destination registration and crossing. DR-9 remains separate.
6. Preserve trusted provenance for the source and destination crossings and original communication identity.
7. Prevent loops, unauthorised transit, stale-association delivery and uncontrolled repeated bridging.
8. Preserve RMI response, MESSAGE acknowledgement and NOTIFICATION semantics, correlation, deadlines and uncertainty. Outstanding contract discrepancies remain open.
9. Preserve native-to-native and both existing native/bridged directions. Assess compatibility explicitly for any wire changes.
10. Independently observe real production delivery in both placements. Exclude JVM application relays, management forwarding and synthetic substitutes.
11. Require separate architecture review and production engineering authorisation. Preserve DR-5 replacement control, AC-4 and affected Increment 002 and subsequent gates pending independent demonstration.

**Engineering considerations.** Prefer local forwarding between current authorised sessions on a shared Bridge, avoiding unnecessary JGroups traversal. For distinct Bridges use same-domain Mesh forwarding between crossings. Apply equivalent eligibility, security and evidence checks on either path. Exact mechanisms remain open.

Static inspection finds that Python `native_roles` checks permitted Role membership on both inbound and outbound traffic. The Gateway and native routing lookup separately constrain delivery. Investigate a single transport-neutral counterpart Role policy, preserving default denial and existing permissions without adding `bridged_roles`. No configuration rename or wire change is authorised. Reconcile HLD Link.Cross and the production dependency descriptions in subsequent authorised planning. The current plans remain unchanged. DR-15 applies to this instruction.

[Investigation and checks](../../evidence/paradeigma-0.1.0/001/after/ai-agent-reports/20261227T024002Z-bl-0017-dr-8-delivery.md) cover static evidence only.

<a id="dr-9"></a>
## DR-9 — Python target resolution

Python exchange requires a current target Instance. Establish an approved production resolution path before Increment 002. Do not make the Conductor an authoritative endpoint directory or provide recovery hints.

### Solution Architect disposition — ACCEPT WITH QUALIFICATIONS

The [Solution Architect decision](../../evidence/paradeigma-0.1.0/001/before/ai-agent-tasks/unresolved-bl-0017-dr-9-discovery.md) accepts Option A with qualification 6 amended. The deficiency is missing production Python Mesh discovery. Establish equivalent Python discovery through authenticated Mesh infrastructure using the existing [MeshDiscovery](../../../../mechane/mechane-mesh/mechane-mesh-node/src/main/java/net/fhirfactory/harmonia/mechane/mesh/node/services/MeshDiscovery.java) contract.

```java
Topic resolveEndpointInstance(Topic domain, Topic role);
```

1. **Production ownership.** Mechane owns endpoint discovery and resolution.
2. **Participant parity.** JVM and Python participants receive equivalent functional discovery capabilities.
3. **Transport transparency.** Resolution requires no knowledge of the destination's underlying transport.
4. **Placement transparency.** Resolution requires no knowledge of the destination's serving MeshBridge.
5. **Domain isolation.** Resolution remains constrained to the applicable communications domain and authorised counterpart population.
6. **Identity precision (amended).** Existing Concept, Role and Instance Topic semantics suffice. Paradeigma subsystems such as `Paradeigma.MeshTest.JVM.Subsystem-One` and `Paradeigma.MeshTest.JVM.Subsystem-Two` have individually distinguished Concept and Role Topics. Each runtime occurrence has its own Instance Topic. Correct Role binding removes the proposed ambiguity for Paradeigma. Retain the existing discovery contract. Introduce no additional identity construct, alternative discovery semantics or Paradeigma-specific discovery mechanism.
7. **Current eligibility.** Resolve against current production registration, ownership and routing eligibility. Previously resolved identity alone cannot establish continuing eligibility.
8. **Replacement and recovery.** Support fresh Instance resolution following replacement or recovery without Test Conductor intervention.
9. **Security and disclosure.** Authenticate and authorise discovery operations. Disclose only information required for permitted communication.
10. **Failure semantics.** Preserve unresolved, unavailable, ambiguous and stale destination conditions. Do not silently substitute another participant or automatically repeat an invocation whose effects are uncertain.
11. **Verification independence.** Prohibit authoritative Test Conductor directories, management-network discovery, injected endpoint mappings and recovery hints.
12. **Governance and execution.** Require separate production review and engineering authorisation. Preserve DR-5 dependency controls, AC-4 and affected Increment 002 and subsequent execution gates until independently demonstrated.

The earlier shared-Role concern is resolved for this deployment. The missing production capability remains an execution dependency. All other gates stand. DR-15 applies to this instruction.

[Decision and contract checks](../../evidence/paradeigma-0.1.0/001/after/ai-agent-reports/20261227T030450Z-bl-0017-dr-9-discovery.md) cover static evidence only.

<a id="dr-10"></a>
## DR-10 — MESSAGE echo

Both language bindings return aggregate Boolean status. Retain the ID and checksum echo requirement pending a separate production contract decision. Alternatively the Solution Architect could revise AC-4 explicitly to require independent receiver validation plus Boolean acknowledgement. These two meanings are distinct.

### Solution Architect disposition — ACCEPT WITH QUALIFICATIONS

The [Solution Architect direction](../../evidence/paradeigma-0.1.0/001/before/ai-agent-tasks/unresolved-bl-0017-dr-10-message.md) accepts Option B. The preceding mismatch is a correction to Paradeigma verification. No production deficiency is established by the absence of a MESSAGE echo.

1. Preserve the JVM and Python production aggregate Boolean MESSAGE acknowledgement contract.
2. Require successful processing by every applicable listener before positive acknowledgement.
3. An empty listener set cannot establish success.
4. Each Paradeigma listener independently validates the Test Operation Identifier and recomputes and checks the payload checksum before success.
5. Any listener rejection or processing failure prevents positive acknowledgement.
6. Preserve independent receipt, dispatch, validation and completion evidence for each listener.
7. Correlate submission, destination processing and source acknowledgement through independent evidence.
8. Preserve uncertainty on timeout, lost acknowledgement and communication failure.
9. Successful RMI retains caller-visible identifier and checksum echo. MESSAGE retains aggregate acknowledgement. NOTIFICATION has no functional response.
10. Prohibit synthetic acknowledgements, fabricated echoes, extra application exchanges, acknowledgement payloads and production API or wire changes solely for verification.
11. Revise AC-4, HLD, IBR-MESSAGE-001, affected vectors, fixtures, correlation and analysis assertions with historical correspondence intact.
12. Retain every implementation, evidence, verification and acceptance gate. This disposition supplies no conformance result.

**Additional qualification — acknowledgement and uncertainty.** Separate a correlated positive aggregate, a correlated negative aggregate reporting processing failure, confirmed non-receipt by the deadline and communication failure leaving processing uncertain. Absence of acknowledgement proves no destination failure. If the binding collapses outcomes into false, preserve the raw result and distinguish causes from framework observations and independent listener evidence. Never infer processing failure from the Boolean alone. Leave unproven effects unresolved.

**Consequential review package.** [BL-0017 000.003](../../../backlog/BacklogItem-0017-Paradeigma-Mesh-Network-Test-Bed.v000.003.md) AC-4, AC-6 and AC-9, [HLD 000.003](../../../implementation/bl-0017-design.v000.003.md) §§5, 7–8 and [Test Plan 000.004](../../../testing/plans/paradeigma-mesh-test-plan.v000.004.md) with [vector index](../../../testing/plans/paradeigma-mesh-vectors.v000.004.csv) apply the correction for review. Historical revisions and all 9,832 prior bindings remain traceable. Three traffic and eight offline controls add independent conditions. The corrected assertions supersede earlier MESSAGE echo assumptions in planning inputs. No implementation, provider approval, dependency replacement or release acceptance. DR-15 applies to instruction time.

[Document and binding checks](../../evidence/paradeigma-0.1.0/001/after/ai-agent-reports/20261227T031014Z-bl-0017-dr-10-message.md) establish planning correspondence only.

<a id="dr-11"></a>
## DR-11 — Plant and provider composition

Require supported CDI, security, registration, execution, logging, audit and configuration bindings before live use. Decide the admissible provider baseline. Historical Weld test fixtures supply no authority for substitute services or default-allow behaviour. No change to production provider obligations.

### Solution Architect disposition — ACCEPT WITH QUALIFICATIONS

The [Solution Architect direction](../../evidence/paradeigma-0.1.0/001/before/ai-agent-tasks/unresolved-bl-0017-dr-11-providers.md) adopts Option A with all twelve proposed qualifications and two additions. Paradeigma simulates functional application activity. It operates as a legitimate isolated Harmonia deployment using authentic infrastructure with synthetic workloads, identities, configuration and permissions.

1. Bind required Foundation contracts to authentic production providers.
2. Confine simulation to synthetic application functions, workload, deployment preparation, authorised fault induction, independent observation and analysis.
3. Use the minimum authentic composition satisfying the applicable contracts. Exclude unrelated clinical and application dependencies.
4. Preserve CDI injection, lifecycle, qualification and ownership. Verify one intended ProcessingPlant and unambiguous bindings per plant JVM.
5. Preserve Themis authority, enforcement, identity attribution and default denial. Establish synthetic identities and permissions through legitimate security arrangements.
6. Retain production configuration bootstrap and reconciliation, component registration and ownership through the designated providers.
7. Preserve managed execution, resource ownership and lifecycle coordination. No unmanaged fallback executors.
8. Preserve Kleio and Echo responsibilities, component attribution, evidence protection and diagnostic privacy.
9. Isolate service deployments, synthetic configuration and dedicated credentials. No production dependency on Paradeigma or access to live clinical resources.
10. Retain bounded component fixtures only for legitimate engineering tests. They cannot establish production-integrated verification or discharge live provider acceptance.
11. Identify missing production providers and integration bindings explicitly for separate investigation and engineering.
12. Preserve exact provider, configuration, provenance and composition evidence. Retain DR-5, AC-3 and all dependent execution and acceptance gates pending independent demonstration.
13. **Deployment fidelity.** WildFly Bootable is the intended production runtime for Java ProcessingPlants. Weld-based engineering fixtures cannot substitute for that deployment.
14. **No parallel infrastructure implementation.** Missing or incomplete providers, integration bindings and composition capabilities are Harmonia engineering deficiencies. Their production owners must resolve them through separately authorised assignments. Prohibit Paradeigma substitute providers.

**Bounded investigation.** The [provider-readiness assessment](../../evidence/paradeigma-0.1.0/001/after/bl-0017-provider-readiness.v000.001.md) identifies existing implementations, historical verification limits, required bindings, bootstrap dependencies, deployment prerequisites and prospective assignments. Production Mesh and Moirai components exist. Complete plant bindings for configuration, registration, metrics, security, audit and logging remain unestablished. Moirai's JDK worker and deadline pools require explicit WildFly management reconciliation. A lifecycle check alone cannot establish policy authority. No complete Bootable composition was verified. Keep live verification blocked. No provider set, production change, dependency replacement, normative application or release accepted here. DR-15 applies to instruction time.

[Investigation and document checks](../../evidence/paradeigma-0.1.0/001/after/ai-agent-reports/20261227T031624Z-bl-0017-dr-11-providers.md) establish planning correspondence only.

<a id="dr-12"></a>
## DR-12 — Autonomous framework supervision

Require evidence of framework-owned lease renewal, Heartbeat and state reassessment across lease expiry and failure. The inherited explicit assessment paths do not establish this. Confirm the required production prerequisite before live acceptance. No Paradeigma recovery loop or BL-0016 Increment 3 work.

### Solution Architect disposition — ACCEPT WITH QUALIFICATIONS

The [Solution Architect direction](../../evidence/paradeigma-0.1.0/001/before/ai-agent-tasks/unresolved-bl-0017-dr-12-supervision.md) accepts Option A with all fourteen proposed qualifications and two additions. Record incomplete implementation of the [established supervision obligations](../../register/1.1.50/hcrl-1.1.50-001.complete.md#dr-6). Retain the existing architecture.

1. Retain the MechaneSoftwareComponent watchdog and managed execution architecture.
2. Supervise autonomously, independently of functional activity, Paradeigma workloads, observation and Conductor intervention.
3. Each component assesses its own resources and operational circumstances through applicable specialisation.
4. Each successfully initialised actor runs one watchdog immediately and then at configured fixed delay without overlap.
5. Protect supervision capacity from functional load exhaustion under DR-11 runtime requirements.
6. Maintain legitimate endpoint advertisements and registration leases autonomously, including during idle operation.
7. Distinguish component, activity and Mesh peer Heartbeat, transport keepalive and functional exchange. No automatic substitution.
8. Derive OperationalState from actual assessment against capability requirements. Distinguish connectivity, membership, eligibility, responsiveness and functional availability.
9. Production mechanisms detect and report failures without explicit Paradeigma notification, reassessment instruction or recovery assistance.
10. After infrastructure restoration Mechane independently determines reconnection, registration renewal, eligibility, reassessment and functional recovery.
11. Coordinate with lifecycle, resource ownership and containment. Fence stale results and prevent HALT bypass or resurrection of intentionally released resources.
12. Paradeigma may observe passively and assess effectiveness independently. It cannot invoke operational mechanisms to create the behaviour being verified.
13. Retain governed timing and Heartbeat semantics. Introduce no BL-0017 production recovery threshold. Preserve missing, stale, contradictory and incomplete observations.
14. Resolve production gaps within existing owners through separate authorisation. Preserve DR-5, DR-7, DR-11 and all applicable execution, verification and acceptance gates.
15. **Assessment and coordination.** MeshNodeEndpoint assesses its communications resources, peer responsiveness and registration obligations. MeshRepeater assesses its GossipRouter and associated resources. MeshWebSocketGateway assesses connections and bridged participant eligibility. MeshNodeController assesses collective MeshNode capability. MeshBridgeController extends that assessment to Repeaters and Gateways. Kybernetes observes and reconciles broader circumstances. Every component owns its wellbeing and watchdog. Controllers cannot take over constituent watchdogs or resource assessments. No additional Mesh-wide supervisor.
16. **Containment-aware supervision.** Inhibit functional activity and unauthorised recovery while preserving, wherever technically possible, assessment of containment effectiveness, failure detection and reporting, operational and containment reporting and authorised security management. Supervision cannot circumvent HALT or restore contained resources without appropriate Themis release. Release alone never resumes work. Preserve the [DR-7 proposal](../../evidence/paradeigma-0.1.0/001/after/mechane-security-containment-change-proposal.v000.001.md).

**Investigation.** The [supervision assessment](../../evidence/paradeigma-0.1.0/001/after/bl-0017-supervision-readiness.v000.001.md) distinguishes synchronous controller calls into constituents from independent watchdog execution. Python renewal, native startup and view advertisements and available scheduling primitives do not establish sustained autonomous supervision. Complete protected early scheduling, legitimate renewal, peer assessment, collective evaluation and containment-safe monitoring in production. Some apparent observation calls can alter routing state. Retain DR-13 separately. No implementation, dependency replacement, normative application or release acceptance. DR-15 applies to instruction time.

[Investigation and document checks](../../evidence/paradeigma-0.1.0/001/after/ai-agent-reports/20261227T032034Z-bl-0017-dr-12-supervision.md) cover static evidence only.

<a id="dr-13"></a>
## DR-13 — Passive observation fidelity

Determine the supported read-only contract for full membership, router registrations, per-operation acceptance, parcel linkage, AUTH and routing events. Prefer separate production provision where missing. Current counts, latest samples and visibility limits cannot substantiate every AC-6 and AC-9 claim. Preserve unknowns and block affected claims.

### Solution Architect disposition — ACCEPT WITH QUALIFICATIONS

The [Solution Architect direction](../../evidence/paradeigma-0.1.0/001/before/ai-agent-tasks/unresolved-bl-0017-dr-13-observation.md) accepts Option A with the fifteen proposed qualifications and three additions.

1. Production components own observability of their behaviour.
2. Preserve equivalent observation semantics for native and bridged participants, including Python.
3. Observation must not trigger discovery, renewal, assessment, Heartbeat, routing maintenance, reconnection or recovery.
4. Provide immutable attributable observations of applicable state, membership, connections, registration, crossings and eligibility.
5. Preserve attributable operational occurrences and transitions where snapshots cannot establish behaviour.
6. Components expose their own observations and controllers their collective assessments. Kybernetes retains broader observation and reconciliation.
7. Support reliable correlation of production Parcels, attempts, returns and outcomes without Paradeigma-specific production identifiers.
8. Expose loss, gaps, truncation, unavailable information and uncertainty. Missing evidence alone proves no absence.
9. Bound observation cost and congestion. Functional communication and supervision must remain independent of collection.
10. Govern access, identity confidentiality, zero-PHI diagnostics, credential protection and disclosure.
11. Retain Kybernetes, Echo and Kleio responsibilities. Operational instrumentation confers no audit authority.
12. Prohibit simulation flags, Paradeigma-specific production instrumentation, private reflection, unsupported internal access and reverse dependencies.
13. Paradeigma owns independent collection, correlation, durable test evidence and analysis. Production operates independently.
14. Verify accuracy, attribution, completeness limits, overhead and behavioural non-interference independently.
15. Retain separate production authorisation, DR-5, DR-10, DR-11, DR-12, AC-6, AC-9 and all applicable execution, verification and acceptance gates.
16. **Existing allocation first.** Map every Test Point before proposing additions. Kybernetes owns current operational state, topology, wellbeing and quantitative metrics. Echo owns operational history and diagnostics. Kleio owns authoritative audit records for activities subject to applicable policy. Logging is not Audit. Audit is not Logging. Do not duplicate history in individual components without demonstrated architectural necessity.
17. **Separate observation and assessment.** Reading state must not advance state. Record two production implementation deficiencies. MeshNodeEndpoint.connections() can cause disconnection handling and routing mutation. DomainRoutingTable.wellbeing() can expire registrations and mutate routing state. Assign loss detection and routing maintenance to autonomous DR-12 production owners. Expose retained observations with timestamps, currency and uncertainty without inducing any operational state transition.
18. **Evidence consumption.** Consume and independently correlate authentic evidence. No parallel production observation framework, Paradeigma-specific instrumentation contract or general event distribution infrastructure without demonstrated necessity and separate Solution Architect approval. Preserve safety, privacy, bounded consumption and non-interference.

**Investigation.** The [Observation Capability Allocation and Readiness Assessment](../../evidence/paradeigma-0.1.0/001/after/bl-0017-observation-capability-allocation-and-readiness.v000.001.md) covers all 22 Test Points. Completing DR-11 integration alone cannot supply omitted producer facts, recover overwritten events, prove exact Parcel lineage or correct mutating reads. Verify existing capabilities and authorised disclosure first. No architectural deficiency requiring additional infrastructure has been established. The investigation supplies no execution credit or application authority. DR-15 applies to instruction time.

[Investigation and document checks](../../evidence/paradeigma-0.1.0/001/after/ai-agent-reports/20261227T032637Z-bl-0017-dr-13-observation.md) establish planning correspondence only.

<a id="dr-14"></a>
## DR-14 — Short verification and later use

Approve the proposed short protocol and evidence thresholds in the [test plan][tests], including measured lease-dependent bounds, per-cell coverage and independent classifier oracle. Reserve sustained A and B for subsequent separate authorisation after release. No Mesh recovery threshold or consolidated BL-0016 acceptance is implied.

Review the revised §7 short protocol and fixed reference targets under [Test Plan 000.002](../../../testing/plans/paradeigma-mesh-test-plan.v000.002.md). The original protocol remains historical. Distinguish apparatus verdicts, observed outcomes and production conformance. No production threshold is proposed.

For the current review use the same proposed schedule in [000.003 §6](../../../testing/plans/paradeigma-mesh-test-plan.v000.003.md#short). No timing decision is inferred.

### Solution Architect disposition — ACCEPT WITH QUALIFICATIONS

The [Solution Architect decision](../../evidence/paradeigma-0.1.0/001/before/ai-agent-tasks/unresolved-bl-0017-dr-14-protocol.md) adopts Option A with the fifteen proposed qualifications and two additions. The [Test Plan 000.005 short protocol](../../../testing/plans/paradeigma-mesh-test-plan.v000.005.md#short) retains the reviewed schedule. The decision approves the protocol only.

1. Separate initial Paradeigma release verification from subsequent Mechane resilience assessment.
2. Exercise the complete 8 JVM, 2 Python and 3 Bridge reference deployment with authentic production infrastructure and the applicable approved dependency baseline.
3. Require independently witnessed positive normal-operation coverage of all 1,620 qualified Interactions for an unqualified baseline recommendation.
4. Retain the deterministic workload, independent seeds, payload construction, timing and concurrency limits in Test Plan §6.
5. Freeze W before execution at the larger of 60 seconds and the next whole ten-second multiple strictly greater than the longest configured lease or assessment interval.
6. Exercise B1.R.AU.GossipRouter alone and then the entire B2 MeshBridge, with independently witnessed loss and restoration. Hold each outage for ten seconds from witnessed loss. Observe for at least W after each witnessed return.
7. Prohibit overlapping intentional failures, unrecorded rescheduling, blind repetition and operational recovery assistance.
8. Continue autonomous workload throughout safe fault and restoration periods. Preserve missed slots, refusals, failures and uncertainty.
9. Account for all expected writers and observations. Preserve committed evidence and expose gaps and contradictions. Missing mandatory proof blocks its claim.
10. Require the independent analytical oracle including DR-10 classifications and reproducible offline report regeneration.
11. Preserve the 180-second launch, 30-second individual witness waits, 3W + 140 second live limit and 120-second cleanup bound. Suppress further injection on unsafe or uncertain infrastructure or restoration.
12. Assess Paradeigma apparatus correctness, actual observed production behaviour and production architectural and software conformance independently. Correctly observing a production failure may satisfy an apparatus observation obligation without earning positive delivery credit.
13. The windows establish no production resilience, availability, throughput or recovery-time requirement.
14. Reserve both sustained campaigns for separate authorisation following Paradeigma release acceptance.
15. Retain production engineering dependencies, DR-5 replacement controls and all execution, verification and acceptance gates. No live execution or release acceptance is authorised.
16. **Verification scope and endurance limitation.** Subject to satisfactory completion of applicable obligations, the short protocol establishes initial Test Bed functional correctness only. Preserve explicitly in initial verification and acceptance evidence that sustained endurance, arbitrary-duration workload stability, long-duration resource consumption characteristics and indefinite evidence retention capability remain unestablished. Record and address later Paradeigma deficiencies discovered during sustained campaigns as Paradeigma defects through its release governance.
17. **Sustained Mechane campaigns.** Use a fresh deployment for each category. A targets one randomly selected GossipRouter by Bridge and domain. B targets an entire randomly selected MeshBridge JVM. Each has five minutes of initial stabilisation, 45 minutes of active fault injection, random intervals of 120–180 seconds, random outages of 10–60 seconds and at least five minutes of final recovery observation. Preserve [campaign independence, workload, selection, evidence, recovery and analysis](../../../testing/plans/paradeigma-mesh-test-plan.v000.005.md#later-campaigns). Neither campaign enters initial Paradeigma acceptance criteria.

**Consequential planning.** [INTEGRATION](../../../testing/plans/paradeigma-mesh-test-plan.v000.005.md#paradeigma-integration-0001) and [RELEASE](../../../testing/plans/paradeigma-mesh-test-plan.v000.005.md#paradeigma-release-0001) carry the scope limitations into future verification and acceptance evidence. The existing 000.004 vector index remains unchanged. DR-14.01 is expressly excluded. Retain all 1,620 U traffic bindings and the independent live management condition as blocked. No waiver, execution result, production change, dependency replacement or normative application. DR-15 applies to this instruction.

[Planning and correspondence checks](../../evidence/paradeigma-0.1.0/001/after/ai-agent-reports/20261227T032950Z-bl-0017-dr-14-protocol.md) supply no execution evidence.

<a id="dr-14-01"></a>
### DR-14.01 — Complete unavailability context

Solution Architect direction is requested on an admissible means of establishing complete Mesh unavailability with live participants and independent management. No such mechanism is established within the bounded A/B faults. Keep 1,620 U vectors and CBR-53 blocked. No overlapping outages, partition injection or substitute transport are authorised.

#### Solution Architect disposition — ACCEPT WITH QUALIFICATIONS

**Narrowly scoped Option A**, subject to infrastructure feasibility investigation. The [Solution Architect direction](../../evidence/paradeigma-0.1.0/001/before/ai-agent-tasks/unresolved-bl-0017-dr-14-01-category-c.md) retains Category C — Complete Mesh Network Disconnection within Paradeigma 0.1.0. This subsequent decision qualifies the open status recorded under DR-14. Live execution remains blocked.

1. C uses existing Docker disconnect and reconnect controls for applicable participant and MeshBridge containers. No general fault framework.
2. Permit only complete dedicated Mesh network disconnection and restoration. Preserve latency, packet loss and arbitrary partition exclusions.
3. Keep processes, runtime identities, autonomous workloads and evidence capture continuous.
4. Preserve Test Management Network attachments, communications, Conductor operations and external observation throughout.
5. Independently confirm actual complete Mesh loss beyond command results.
6. Verify no fallback via management or any alternative path.
7. Restore original attachments, addressing, aliases and configuration without restart or production recovery calls.
8. Leave reconnection, registration, discovery, eligibility reassessment and functional recovery to Mechane.
9. Control Category C separately without A/B fault overlap.
10. Preserve the entire sequence, partial actions, failures and uncertainty. Begin U verification only after independent confirmation.
11. Retain all 1,621 U vectors and their identities within 9,843 registered vectors. No deferral.
12. Assess Paradeigma control and observation independently of actual recovery and production conformance.

**Investigation.** The [feasibility assessment and provisional schedule](../../../implementation/bl-0017-category-c-feasibility.v000.001.md) identify per-owner Docker controls and non-atomic transitions. Address and alias restoration, surviving management routes, runtime continuity and independent isolation evidence require deployment proof. Stale TCP state and DNS fallback preclude reliance on connection status alone. The existing ten-second A/B outage cannot guarantee a whole scheduled round and final deadline. Review the separate phase, witness bindings and bounds before finalisation. No additional mechanism selected. Retain DR-5, all dependencies and execution, verification and acceptance gates. No live action, implementation, production change, normative application, dependency replacement or release acceptance. DR-15 applies.

[Investigation report](../../evidence/paradeigma-0.1.0/001/after/ai-agent-reports/20261227T033437Z-bl-0017-dr-14-01-category-c.md) records static checks and their limits.

#### Consequential investigation disposition — ACCEPT WITH QUALIFICATIONS

The [Solution Architect](../../evidence/paradeigma-0.1.0/001/before/ai-agent-tasks/unresolved-bl-0017-dr-14-01-category-c-disposition.md) accepted the [assessment](../../../implementation/bl-0017-category-c-feasibility.v000.001.md) as the engineering planning basis for Category C in Paradeigma 0.1.0. Retain qualifications 1–12 above as amended below. This disposition supersedes the provisional H calculation and pending assessment status.

13. **Schedule.** Keep A/B unchanged. In a separately controlled run use DR-14 W for normal operation, bounded D for disconnection and confirmation, full W from independent confirmation of complete loss, bounded R for restoration and confirmation, then at least W observing autonomous recovery. Nominal live budget **3W + D + R**. Establish allowances before execution. Early functional coverage never shortens W. Preserve autonomous workloads, supervision, management and evidence throughout. No production availability or recovery-time requirement follows.
14. **Deployment isolation.** Mesh communications must never use the Test Management Network. Verify effective separation of the Mesh Communications Network in normal operation, every interruption, complete loss and restoration, including functional exchanges, discovery, registration, Heartbeat and recovery.
15. **Integrated feasibility remains outstanding.** Demonstrate process and runtime identity continuity, equivalent network attachment, addresses and aliases, effective routing isolation, independently established total loss, safe partial disconnection and restoration and autonomous production recovery without Conductor assistance. Return genuine blockers for Solution Architect adjudication.

**Acceptance correspondence.** [Backlog 000.004](../../../backlog/BacklogItem-0017-Paradeigma-Mesh-Network-Test-Bed.v000.004.md) AC-2/3 and [HLD 000.004](../../../implementation/bl-0017-design.v000.004.md) §§6–7 establish deployment and observation boundaries. [Implementation Plan 000.002](../../../implementation/bl-0017-implementation-plan.v000.002.md) allocates work across the six increments. [Test Plan 000.006](../../../testing/plans/paradeigma-mesh-test-plan.v000.006.md#category-c) retains all 9,843 bindings including 1,620 U traffic subjects (AC-4) and CONTROL .10 (AC-3). AC-10 requires separate run evidence and AC-11 retains independent release review. AC-5/6/9 govern timing, evidence and analysis. AC-7/8 retain A/B obligations. All criteria remain unexecuted. Preserve production dependencies, DR-5 replacement controls and every execution, verification and acceptance gate. Planning only. DR-15 applies.

[Planning amendment report](../../evidence/paradeigma-0.1.0/001/after/ai-agent-reports/20261227T033916Z-bl-0017-dr-14-01-category-c-disposition.md) records the correspondence checks and remaining limitations.

<a id="dr-15"></a>
## DR-15 — Temporal provenance

Instruction-entry event times for the assignment and follow-up were unavailable to Codex. The Task uses UNRESOLVED and an unresolved filename prefix. Obtain attributable event evidence or explicit Solution Architect treatment before closure. The planning exception does not waive event requirements.

### Solution Architect disposition — ACCEPT WITH QUALIFICATIONS

The [Solution Architect decision](../../evidence/paradeigma-0.1.0/001/before/ai-agent-tasks/unresolved-bl-0017-dr-15-temporal-provenance.md) accepts Option A for the identified records in this iteration. The deficiency has received explicit treatment. All 21 original issuance times remain unknown.

1. Bound the exception to the nineteen existing formal planning Tasks in paradeigma-0.1.0/001, with the sole addition in qualification 11.
2. Preserve original Task content, attributable instructions, decision context and Task-to-Report correspondence.
3. Preserve each unresolved Task-Issued-At field and unresolved filename prefix explicitly.
4. Never manufacture, estimate or substitute an issuance time from later capture, Report production, filesystem metadata or sequence.
5. Preserve each independently established Report production timestamp and its corresponding filename.
6. Recover authoritative original times if they become available. Identify the evidence for each event and preserve the original provenance and correspondence.
7. Carry this limitation, its inventory, accepted treatment and any subsequent recovery into eventual closure evidence. No closure is recorded here.
8. Grant no general governance exception or automatic dispensation for later assignments.
9. Require separate adjudication for changes to timestamp capture, provenance tooling or normative governance. The [Architecture Change Provenance contract](../../../governance/architecture-change-provenance.md) remains unchanged.
10. The [establishment Task][task] preserves the original BL-0017 establishment direction and the later §1.5 planning exception authorisation separately. Retain their distinct decision contexts and independent unknown times. Never assign a shared issuance time.
11. The DR-15 adjudication itself lacks an authoritative entry timestamp. Include only this additional Task with its unresolved event and filename prefix.

| Exception population | Formal Tasks | Instruction issuance events |
| --- | ---: | ---: |
| Establishment and subsequent planning authorisation | 1 | 2 |
| Other original planning Tasks through DR-14.01 disposition | 18 | 18 |
| DR-15 adjudication under qualification 11 | 1 | 1 |
| **Total** | **20** | **21** |

[Exception inventory and verification Report](../../evidence/paradeigma-0.1.0/001/after/ai-agent-reports/20261227T034116Z-bl-0017-dr-15-temporal-provenance.md) identifies the exact Task and Report pairs. Preserve this reference for closure.

### Bounded extension at planning acceptance

The [planning disposition](#planning-baseline) retains all eleven DR-15 qualifications and explicitly adds the following two Tasks. The original inventory above remains historical evidence. No attributable instruction-entry time is available for either addition.

| Cumulative inventory | Tasks | Issuance events |
| --- | ---: | ---: |
| Original DR-15 population | 20 | 21 |
| Including [DR-16 adjudication](../../evidence/paradeigma-0.1.0/001/before/ai-agent-tasks/unresolved-bl-0017-dr-16-planning-readiness.md) | 21 | 22 |
| Including [planning readiness adjudication](../../evidence/paradeigma-0.1.0/001/before/ai-agent-tasks/unresolved-planning-readiness-and-governance-review.md) | **22** | **23** |

Retain the two distinct establishment directions, all original instructions, unresolved times and filename prefixes, independent Report timestamps, correspondence, recovery obligation and closure disclosure. This resolves the treatment requested in the earlier DR-16 record only for the specified Paradeigma Tasks. No prospective exception or transfer to Architecture 1.1.52/001.

<a id="dr-16"></a>
## DR-16 — Bounded Minutiae

The bounded group covers descriptive filenames, cross-links, source locators, planning inventory, Task and Report formatting and manual correspondence checks only. The decisions, capability gaps and timestamp uncertainty above retain separate standing. See the [planning Report][report] for actual checks and limits.

```text
Minutiae-Accepted: Yes
Comment: Restrict acceptance to the six disclosed administrative and documentary categories.
```

The [Solution Architect decision](../../evidence/paradeigma-0.1.0/001/before/ai-agent-tasks/unresolved-bl-0017-dr-16-planning-readiness.md) accepts Option A with all six qualifications.

1. Limit acceptance to the six categories disclosed above.
2. Preserve all substantive decisions and qualifications from DR-1 through DR-15, including DR-14.01.
3. Retain the exact DR-15 temporal exception and recovery obligations.
4. Preserve production dependencies and all governance, implementation, verification and acceptance gates.
5. Return any subsequently identified material architectural issue for separate adjudication.
6. Grant no implementation authority, release acceptance or HCRL closure.

All registered decisions have dispositions. The [planning readiness assessment](../../evidence/paradeigma-0.1.0/001/after/bl-0017-planning-readiness.v000.001.md) is submitted for review. This Task has no attributable instruction-entry time. Its issuance event and filename prefix remain unresolved outside DR-15 and require separate treatment before closure. Minutiae acceptance supplies no exception.

[Consolidation Report](../../evidence/paradeigma-0.1.0/001/after/ai-agent-reports/20261227T034336Z-bl-0017-dr-16-planning-readiness.md) records planning checks and limits.

[item]: ../../../backlog/BacklogItem-0017-Paradeigma-Mesh-Network-Test-Bed.v000.001.md
[design]: ../../../implementation/bl-0017-design.v000.001.md
[tests]: ../../../testing/plans/paradeigma-mesh-test-plan.v000.001.md
[plan]: ../../../implementation/bl-0017-implementation-plan.v000.001.md
[governance]: ../../../implementation/bl-0017-release-governance.v000.001.md
[task]: ../../../design/evidence/paradeigma-0.1.0/001/before/ai-agent-tasks/unresolved-bl-0017-establishment.md
[report]: ../../../design/evidence/paradeigma-0.1.0/001/after/ai-agent-reports/20261226T230019Z-bl-0017-establishment.md
