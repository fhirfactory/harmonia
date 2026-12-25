<!-- Copyright (c) 2026 Mark Hunter. SPDX-License-Identifier: GPL-3.0-or-later -->

| Decision Review | Subject | Solution Architect Disposition | Comment |
| --- | --- | --- | --- |
| [DR-1](#dr-1) | Allocation and dependencies | ACCEPT | Incorporated |
| [DR-2](#dr-2) | Identity and containment | ACCEPT | Generation is control only |
| [DR-3](#dr-3) | Configuration reconciliation | ACCEPT | No shared lock across external waits |
| [DR-4](#dr-4) | Lifecycle and CDI composition | ACCEPT | Incorporated |
| [DR-5](#dr-5) | Registry and shared providers | ACCEPT | Incorporated |
| [DR-6](#dr-6) | Execution and supervision | ACCEPT | Incorporated |
| [DR-6.01](#dr-6-01) | Activity identity, lifecycle and observation | ACCEPT | Incorporated |
| [DR-6.02](#dr-6-02) | Suspension and managed execution | ACCEPT | Logical slot and reacquisition |
| [DR-6.03](#dr-6-03) | Local event signalling | ACCEPT | Plant-wide current waiters |
| [DR-7](#dr-7) | Metrics ownership and capture | ACCEPT | Incorporated |
| [DR-8](#dr-8) | Calculated reporting | ACCEPT | Incorporated |
| [DR-9](#dr-9) | Increment boundaries and delivery | ACCEPT | Incorporated |
| [DR-10](#dr-10) | Task issuance time | ACCEPT WITH QUALIFICATION | Original Task only |
| [DR-10.01](#dr-10-01) | Activity follow-up Task issuance time | ACCEPT WITH QUALIFICATION | Activity Task only |
| [DR-10.02](#dr-10-02) | Application Task issuance time | ACCEPT WITH QUALIFICATION | Application Task only |
| [DR-10.03](#dr-10-03) | Publication Task issuance time | ACCEPT WITH QUALIFICATION | Publication Task only |
| [DR-11](#dr-11) | Bounded Minutiae | ACCEPT | Bounded group only |

# HCRL · BL-0016 Mechane Foundation · Architecture 1.1.50/001

**Complete · Architecture 1.1.49 → 1.1.50 · iteration 001.** Codex · 26 December 2026 Sydney · Mark Hunter, Solution Architect.
[Task](../../evidence/1.1.50/001/before/ai-agent-tasks/unresolved-mechane-reconciliation.md)
originally authorised preparation only. [1.1.48](../../register/1.1.48/hcrl-1.1.48-001.complete.md)
and [1.1.49](../../register/1.1.49/hcrl-1.1.49-001.complete.md) are abbreviated 48 and 49.
Immediate origin is registered 1.1.49 in the working tree over HEAD 9e7d597e.
[Preflight](../../evidence/1.1.50/001/after/reconciliation.md) confirms eight incorporated hashes.
Mark Hunter’s [adjudication and application instruction](../../evidence/1.1.50/001/before/ai-agent-tasks/unresolved-architecture-150-application.md)
governs the original dispositions. The subsequent confirmation governs DR-10.02 and the follow-up to it governs DR-10.03. The [reviewed inputs](../../evidence/1.1.50/001/before/reviewed.zip)
and [hashes](../../evidence/1.1.50/001/before/reviewed.sha256) retain the exact prior wording and alternatives.
Applied one Architecture increment from 1.1.49 to 1.1.50. No additional increment at closure. No software acceptance.

[BL-0016 000.004](../../../backlog/BacklogItem-0016-Mechane-Foundation.v000.004.md) ·
[Engineering options](../../../implementation/bl-0016-increment-2-design-note.v000.002.md) ·
[Calliope](../../../testing/plans/calliope-test-plan.v000.002.md) ·
[Mechane](../../../testing/plans/mechane-test-plan.v000.001.md) ·
[Conditional assignment](../../evidence/1.1.50/001/after/proposed-junie-2a.md) ·
[Report](../../evidence/1.1.50/001/after/ai-agent-reports/20261225T223040Z-mechane-reconciliation.md)

**Revision within 001.** Mark Hunter’s [activity instruction](../../evidence/1.1.50/001/before/ai-agent-tasks/unresolved-activity-lifecycle.md)
supplies design direction for DR-6.01–6.03. The subsequent refinements govern.
[Original inputs](../../evidence/1.1.50/001/before/pre-activity/inputs.sha256) and
[follow-up Report](../../evidence/1.1.50/001/after/ai-agent-reports/20261225T224518Z-activity-lifecycle.md) preserve the change history. No iteration advance.

**Incorporated result.** [Application Report](../../evidence/1.1.50/001/after/ai-agent-reports/20261225T233801Z-architecture-150-application.md) ·
[Exact files](../../evidence/1.1.50/001/after/incorporation/incorporated.sha256) · [Verification](../../evidence/1.1.50/001/after/incorporation/correspondence.txt).
Canonical validation, manifest, deterministic projection, offline schema,
references, containment and navigation passed. The only Exchange changes are
five element descriptions and the release value. All 6,565 elements, 9,427
relationships and 19 existing classification uncertainties remain accounted for.
No actual Archi import, structural change or software execution.

**Confirmation and publication.** Mark Hunter [confirmed the incorporated result](../../evidence/1.1.50/001/before/ai-agent-tasks/unresolved-architecture-150-publication.md)
under Review Praxis §6 against the exact 26-file inventory linked above.
The [confirmed pending record](../../review/1.1.50/hcrl-1.1.50-001.pending.md) remains byte-identical.
The [Open Exchange model](../../archimate/published/1.1.50/Harmonia-Architecture.xml)
matches the confirmed projection. Both XML copies, the [reader](../../../documentation/continuum-manifest/published/1.1.50/continuum.html)
and the [narrative PDF](../../../documentation/continuum-rad/published/1.1.50/continuum-rad.pdf)
were generated from the same 1.1.50 source. [Structure comparison](../../evidence/1.1.50/001/after/closure/structural-checks.txt)
confirms unchanged organisation and five changed reader entries. The
[release checks](../../evidence/1.1.50/001/after/closure/links.json) and [DOM smoke](../../evidence/1.1.50/001/after/closure/browser.json)
passed. [All 105 tests](../../evidence/1.1.50/001/after/closure/test-coverage.txt) passed in both
the live and isolated trees using bounded groups. [Independent regeneration](../../evidence/1.1.50/001/after/closure/independent.json)
matched 20 derived files, with [PDF checks and formatting qualifications](../../evidence/1.1.50/001/after/closure/pdf-checks.txt)
verified separately. No new unresolved architectural findings. See the
[publication and closure Report](../../evidence/1.1.50/001/after/ai-agent-reports/20261225T234835Z-architecture-150-publication.md).
This registration leaves software acceptance, provider work, predecessor
sequencing and Paradeigma obligations unchanged. No Git transition.

<a id="dr-1"></a>
## DR-1 · Allocation and dependencies

**ACCEPT.** [Calliope](../../../continuum/application/application-component/466ad8f75a954c0581b5bba090443849.md#mechane-foundation) retains native ApplicationComponent, reusable naming, reference, state, configuration and heartbeat data and the JDK utility. Both abstract realised bases now belong to Mechane-Foundation, which depends only on Calliope among Harmonia modules. [§2](../../../../AGENTS.md#2-system-taxonomy--module-hierarchy) retires the 49 DR-4 exception. No Calliope source import or direct POM declaration required it. Actual CDI evidence remains mandatory for integration. No Maven changes. AC-1–7,10–11.

<a id="dr-2"></a>
## DR-2 · Identity and containment

**ACCEPT.** The plant solution supplies the case-sensitive namespace. The versioned reference and fresh lifetime UUID remain authoritative for instance identity. Parent membership changes maintain both directions atomically, including failed startup. [Kybernetes registration generation](../../../continuum/strategy/capability/ab05af1086b44ee3a866ff1beff76a5a.md#mechane-tracking) is a control-plane mechanism only. Re-registration preserves SoftwareComponent identity and restrictions. Prior grants cannot revive terminated instances. AC-4–5,15 and MECHANE-REG-0002.

<a id="dr-3"></a>
## DR-3 · Configuration reconciliation

**ACCEPT.** The plant bootstraps nested configuration. Kybernetes reconciles authorised revisions with effective behaviour. Serialise opt-in application and whole-snapshot publication against shutdown without holding shared resource locks across external waits. Retain prior snapshot on failure and hold dependent work on uncertain effects. AC-6,11–12,14 and CALLIOPE-SC-0026.02 cover the refinement. Reservation mechanics remain engineering choices.

<a id="dr-4"></a>
## DR-4 · Lifecycle and CDI composition

**ACCEPT.** The default Java JVM hosts one CDI container, ProcessingPlant and CamelContext with shared solution, site and platform contexts. Incorporated the four actor specialisations, explicit prerequisite initialisation, identity before INITIALISING, single finalisation, assessed actor readiness and child-first cleanup with failure preservation. Verify actual managed composition and proxy compatibility separately. AC-5–7,10–12,16.

<a id="dr-5"></a>
## DR-5 · Registry and shared providers

**ACCEPT.** The per-plant KybernetesAgent participates in its registry and serves ComponentRegistry, MetricsBroker and ConfigurationServer. Restricted shared views preserve individual attribution. [Themis](../../../continuum/application/application-component/899d34ec491948b68aad09e507dea6d1.md#mechane-enforcement), [Kleio](../../../continuum/application/application-component/fefda110e2274884ad58906733606efd.md#mechane-capture) and [Logging](../../../continuum/strategy/capability/ef724d5bd6514f2694c8303370f108cb.md#mechane-logging) bind their respective ports while retaining authority, mandatory capture, origin, privacy and delivery guarantees. Real adapters remain software work. AC-10,13–16.

<a id="dr-6"></a>
## DR-6 · Execution and supervision

**ACCEPT.** ProcessingPlant provides managed capacity with independent supervision. Actors own bounded cancellation, one immediate then fixed-delay non-overlapping watchdog and correlated heartbeat observations. Only assessment establishes readiness. Observation grants no permission. AC-6,15,17.

<a id="dr-6-01"></a>
### DR-6.01 — Activity identity, lifecycle and observation

**ACCEPT.** Incorporated all seven [protected methods](../../../continuum/application/application-component/466ad8f75a954c0581b5bba090443849.md#mechane-foundation) from the [activity direction](../../evidence/1.1.50/001/before/ai-agent-tasks/unresolved-activity-lifecycle.md). An immutable two-entry Topic carries process name then execution UUID as a value, replacing the identifier class proposal without changing Topic semantics. Kybernetes observes safe suspension details. Actors retain normal control. AC-17, ACT-0001–0002.

<a id="dr-6-02"></a>
### DR-6.02 — Suspension and managed execution

**ACCEPT.** True retains the logical concurrency slot. False releases it and requires reacquisition before continuation. Event pauses default to false. Both modes preserve original method flow, locals and stack. No suspension or external waits under shared locks, including ProtectedResource callbacks. Virtual threads remain conditional on actual WildFly managed execution and CDI verification. No workflow engine or continuation framework. AC-17, ACT-0003–0006 and ACT-0010.

<a id="dr-6-03"></a>
### DR-6.03 — Local event signalling

**ACCEPT.** A ProcessingPlant signal wakes all currently registered waiters for the exact event Topic, independently of Camel and Artemis. No persistence or queuing for future waiters. Prevent missed signals across condition check, enrolment and suspension. Recheck functional conditions after waking. Repeats may coalesce. Termination cancels outstanding waits. AC-17, ACT-0007–0009 and ACT-0011. Predicate binding remains an engineering choice.

<a id="dr-7"></a>
## DR-7 · Metrics ownership and capture

**ACCEPT.** Supersedes 48 DR-18 ownership. Each actor specifies one attributed set. Plant KybernetesAgent owns all sets including its own. Direct bounded capture accounts for oldest discards independently of transport measurements and asynchronous reporting. Algorithm and overhead limits require evidence. AC-9,15,18.

<a id="dr-8"></a>
## DR-8 · Calculated reporting

**ACCEPT.** MetricsBroker calculates lifetime and UTC observation-time windows asynchronously. Preserve coverage, loss, units, finality and immutable retryable results. Bound retention and final drain. Abrupt loss remains possible. No durable telemetry mandate. AC-9,18.

<a id="dr-9"></a>
## DR-9 · Increment boundaries and delivery

**ACCEPT.** Reconciled BL-0016 000.004, Design Note 000.002 and the Calliope, Mechane and System plans. Preserved Increment 1, typed relationships, recipient accountability and MC-01–06. Sequence 2A, 2B and 3A–C with separately assigned provider work. No implementation authority. Mesh mechanisms, [software predecessor and Kleio decisions](../../review/software-0.0.4/hcrl-software-0.0.4-001.pending.md) and [Paradeigma gates](../../../testing/plans/system-test-plan.md#integrated-paradeigma-gate) remain open. AC-7–8,11,13–18.

<a id="dr-10"></a>
## DR-10 · Task issuance time

**ACCEPT WITH QUALIFICATION.** The exception applies exclusively to the [original reconciliation Task](../../evidence/1.1.50/001/before/ai-agent-tasks/unresolved-mechane-reconciliation.md). The missing issuance timestamp and filename prefix remain UNRESOLVED. No other Task or Report is covered.

<a id="dr-10-01"></a>
### DR-10.01 — Activity follow-up Task issuance time

**ACCEPT WITH QUALIFICATION.** The independent exception applies exclusively to the [activity Task](../../evidence/1.1.50/001/before/ai-agent-tasks/unresolved-activity-lifecycle.md). Its issuance timestamp and filename prefix remain UNRESOLVED. No extension to application.

<a id="dr-10-02"></a>
### DR-10.02 — Application Task issuance time

**ACCEPT WITH QUALIFICATION.** Mark Hunter accepted a separate exception exclusively
for the [application Task](../../evidence/1.1.50/001/before/ai-agent-tasks/unresolved-architecture-150-application.md).
Its issuance time and filename prefix remain UNRESOLVED. This disposition
does not cover the publication instruction.

<a id="dr-10-03"></a>
### DR-10.03 — Publication Task issuance time

**ACCEPT WITH QUALIFICATION.** The [Solution Architect follow-up](../../evidence/1.1.50/001/before/ai-agent-tasks/unresolved-architecture-150-publication.md)
applies exclusively to that publication Task. Preserve its UNRESOLVED issuance
time and filename prefix. All four exceptions are independent, with no extension
to Reports, other work or future activities.

<a id="dr-11"></a>
## DR-11 · Bounded Minutiae

**ACCEPT.** Acceptance covers supporting Task and Report linkage, entry inventory, navigation and formatting within the reviewed group only. It excludes substantive changes and temporal exceptions.

```text
Minutiae-Accepted: Yes
Comment: Mark Hunter accepted DR-11 within its stated bounded minutiae scope.
```
