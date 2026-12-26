<!-- Copyright (c) 2026 Mark Hunter. SPDX-License-Identifier: GPL-3.0-or-later -->

# Harmonia System Test Plan

- Revision · **000.006** · BL-0016 configuration supplement changes the Calliope reference only.
- Prior proposal · **000.005** · BL-0016 2A heartbeat vector update only. System gates unchanged.
- Previous revision · **000.004** · Calliope plan reference only. Existing schedule and gates unchanged.

- Revision · **000.003** · Kleio plan reference aligned with [1.1.46/001](../../design/review/1.1.46/hcrl-1.1.46-001.pending.md#dr-6). The 000.002 schedule is unchanged.
- Original standing · Top-level maintained verification plan accepted under [Architecture 1.1.30/001](../../design/register/1.1.30/hcrl-1.1.30-001.complete.md).
- Schedule · [software-0.0.2 DR-10](../../design/register/software-0.0.2/hcrl-software-0.0.2-001.complete.md#dr-10) revises 000.001 at `623eeee9b3f8e04c5d8e848352b60a575f9a1676`.

## Purpose and scope

This plan identifies verification responsibilities that cross Harmonia subsystem
boundaries, and links to the maintained subsystem plans that specify the
applicable scenarios. Backlog acceptance criteria and accepted Architecture
contracts establish requirements. The [Software Development Praxis](../../governance/software-development-praxis.md#6-solution-wide-candidate-submission-and-evidence)
governs candidate submissions and evidence.

Plan hierarchy governs how specifications are maintained. Each subsystem owns
its cases and their vector bindings, including those cited for solution-wide verification. Apply the
[Test Identification Convention](../../governance/test-identification.md).
Classify each executable test by its actual boundary.

| Level | Executable boundary |
| --- | --- |
| Unit | Individual file, class or object and its contracts. |
| Integration | Module or component and its collaborators or infrastructure. Independently deployed Central nodes can be exercised at this level. |
| UI | Separately governed UI behaviour where applicable. |
| System | Complete Harmonia operation with applicable ingress, egress and operational dependencies. |

## Cross-component verification

| Obligation | Applicable specification and evidence |
| --- | --- |
| Integrated candidate and regression | For the exact candidate, identify affected consumers and boundaries. Perform the applicable unit/component, solution-wide regression, integration and conformance checks required by the Praxis. Report which deployed dependencies and actual boundaries the execution exercised. |
| Governed ingress, internal handoff and egress | Themis scenarios [THEMIS-FLOW-0001](themis-test-plan.md#themis-flow-0001) and [THEMIS-FACT-0004](themis-test-plan.md#themis-fact-0004) define real consumer enforcement, trusted exact-IU facts and Krites integration under the accepted Themis contracts. Execute when their owning increments and required dispositions provide the actual integrations. |
| Audit and recovery | Themis scenarios [THEMIS-AUDIT-0003](themis-test-plan.md#themis-audit-0003) and [THEMIS-RECOV-0004](themis-test-plan.md#themis-recov-0004) govern Kleio capture/import and Kybernetes control, halt and verified restoration at their respective integrated boundaries. Trace local readiness and externally granted processing permission distinctly. |
| Other-language participation | Themis scenario [THEMIS-INTEROP-0001](themis-test-plan.md#themis-interop-0001) is applicable once the owning increment establishes an accepted cross-language participation contract. |

## Integrated Paradeigma gate

Use one maintained Paradeigma reference solution for staging and System verification from 0.0.4 onward.
Keep production independent of this leaf. Retain versioned provisioning and reset procedures, synthetic
workloads, security and policy profiles, HA topology, fault controls, observation budgets and evidence capture.
Do not build a disposable Kybernetes System environment.

| Due point | Required observations |
| --- | --- |
| Before dependent use | Correct affected defects and exercise focused negative controls. Continue normal unit and component integration testing. At both submissions run exact-source solution regression, integration and architecture and Implementation Guide checks under [K12](../../design/evidence/software-0.0.2/001/after/kybernetes-outstanding-issues.md#outstanding-verification). |
| 0.0.3 Kleio | Complete K01 and K03 before reliance. Witness THEMIS-AUDIT-0003 and LOGGING-SYSTEM-0003 for durable capture, journal import and diagnostic separation. Missing deployed prerequisites require specific Solution Architect approval before 0.0.3 closure to carry these witnesses to 0.0.4. |
| 0.0.4 before acceptance and progression to 0.0.5 | Repeat every K01–K11 witness, all Kybernetes cases and vectors across CP-1–3, THEMIS-RECOV-0004 (TF-SY03) and LOGGING-SYSTEM-0002. The latter two move from 0.0.2 under DR-10. Include any expressly carried Kleio witnesses. Each unmet obligation requires explicit Solution Architect disposition. |

Create, progress and read back real synthetic InformationUnits through Mneme and authoritative Mnemosyne
with deployed Themis, Echo, Kybernetes, Kleio, secured peers and PostgreSQL HA. Observe admission and
denial, durable effects, partition, rejoin, clearance and recovery. Require real ingress, downstream ACK,
queued work during required Ergon loss and applicable egress. Missing participants leave cases open.
Preserve LOGGING-SYSTEM-0001 and all consumer-specific triggers. Reuse the deployment when prerequisites exist.
From 0.0.3 bind every run to complete source and effective configuration inventories under
[K13](../../design/evidence/software-0.0.2/001/after/kybernetes-outstanding-issues.md#documentation-and-evidence-deficiencies), with secrets excluded.

## Subsystem plans

- [Calliope 000.005](calliope-test-plan.v000.005.md) adds 8 declaration and 23 environmental vectors to the 45 retained in 2A under BL-0016 000.005. Existing System gates and classifications remain unchanged.
- [Calliope 000.003](calliope-test-plan.v000.003.md) previously specified BL-0016 utility, value and inherited component vectors from [000.001](calliope-test-plan.v000.001.md).
- [Mechane 000.001](mechane-test-plan.v000.001.md) exercises Foundation, plant composition, suspension, supervision, metrics and downstream demonstrations. Existing System due points stand.

- [Kleio 000.003](kleio-test-plan.v000.003.md) records the revised verification scope for BL-0015 and software 0.0.3.
  The integrated Paradeigma gate and existing case ownership remain unchanged.
- [Kybernetes 000.004](kybernetes-test-plan.v000.004.md) covers distributed control and host effects.
- [Logging 000.007](logging-test-plan.md) covers Echo delivery, control observations and Audit separation.

- [Themis Test Plan 000.002](themis-test-plan.md) defines Unit, Integration and System
  verification, including previously specified cross-component obligations.
  Cite its stable scenario identifiers. Add other subsystem plans when the governing
  requirements and verification responsibilities are established.

Use Paradeigma for applicable solution-level scenarios when the executable harness
and actual downstream components support them. Record the interfaces exercised,
faults observed, current authorities and outcomes. A candidate-specific Test Report
belongs in the applicable HCRL evidence iteration. It identifies the exact source,
plan revision, executed tests, required but unavailable checks and their
dispositions. The HCRL records acceptance.
