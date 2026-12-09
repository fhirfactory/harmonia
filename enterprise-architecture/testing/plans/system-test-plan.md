<!-- Copyright (c) 2026 Mark Hunter. SPDX-License-Identifier: GPL-3.0-or-later -->

# Harmonia System Test Plan

- Revision · **000.001**
- Standing · Top-level maintained verification plan accepted under [Architecture 1.1.30/001](../../design/register/1.1.30/hcrl-1.1.30-001.complete.md).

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

## Subsystem plans

- [Themis Test Plan](themis-test-plan.md) defines Unit, Integration and System
  verification, including previously specified cross-component obligations.
  Cite its stable scenario identifiers. Add other subsystem plans when the governing
  requirements and verification responsibilities are established.

Use Paradeigma for applicable solution-level scenarios when the executable harness
and actual downstream components support them. Record the interfaces exercised,
faults observed, current authorities and outcomes. A candidate-specific Test Report
belongs in the applicable HCRL evidence iteration. It identifies the exact source,
plan revision, executed tests, required but unavailable checks and their
dispositions. The HCRL records acceptance.
