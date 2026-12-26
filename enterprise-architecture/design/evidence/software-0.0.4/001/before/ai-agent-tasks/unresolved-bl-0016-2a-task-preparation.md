Task-Issued-At: UNRESOLVED

Event source: Instruction-entry timestamp unavailable; SA treatment required

<!-- Copyright (c) 2026 Mark Hunter. SPDX-License-Identifier: GPL-3.0-or-later -->

# Codex preparation Task · software-0.0.4/001 · DR-7

Mark Hunter, Solution Architect, issued the instruction below for preparation only.
[BL-0016 revision 000.004](../../../../../../backlog/BacklogItem-0016-Mechane-Foundation.v000.004.md)
at `7b5073e505461dc4eb7ab3a1b560ed18fd5da037` with the independent review and acceptance
records present. No attributable entry time is available. Retain the unresolved event
and prefix for separate treatment before closure. This record does not issue Junie's Task.

## Operative instruction

# BL-0016 — Increment 2A Assignment Finalisation

Prepare the formal Junie implementation Task for BL-0016 Increment 2A, using the existing proposed assignment:

`enterprise-architecture/design/evidence/1.1.50/001/after/proposed-junie-2a.md`

Preserve the existing assignment's engineering intent and implementation scope. Do not unnecessarily rewrite or expand it.

## 1. Established authority

- Architecture 1.1.50 is published, registered and preserved in Git, as confirmed by the Solution Architect.
- Architecture HCRL 1.1.50/001 is COMPLETE.
- BL-0016 Increment 1 is ACCEPT WITH QUALIFICATIONS.
- Software HCRL software-0.0.4/001 remains PENDING.
- BL-0016 revision 000.004.
- Engineering Design Note revision 000.002.
- Calliope Test Plan revision 000.002.

Verify these against the current repository state.

## 2. Assignment finalisation

Resolve the existing proposed assignment's outstanding prerequisites:

- Identify the exact implementation base and preserved Increment 1 candidate.
- Confirm the approved package allocations and API contracts.
- Confirm the approved generic heartbeat data model and its Increment 2A allocation.
- Confirm the applicable software evidence boundary.
- Identify any outstanding authority requiring explicit Solution Architect disposition.

Do not infer authority where it has not been established.

## 3. Implementation boundary

Retain the existing bounded scope:

- ProtectedResource, its checked timeout exception and eight operations.
- OperationalState.
- OperationalStatusEnum.
- ConfigurationObject.
- Approved generic heartbeat data model.
- Associated tests, semantic JavaDoc and implementation evidence.

Calliope must remain runtime-independent.

Preserve Increment 1 and existing working changes.

No Increment 2B or subsequent implementation is authorised.

## 4. Verification approach

Apply the distinction recorded in DR-8 of the pending software HCRL:

- During development, use focused verification of affected modules, applicable dependency consumers and increment-specific behavioural tests.
- Execute all applicable PR, OS, CO and HB vectors and integrated gates.
- Inspect dependencies and packaged classes.
- Perform mandatory solution-wide verification before formal acceptance submission.

Avoid repeated execution of unrelated live integration suites during development.

Do not waive mandatory verification requirements.

## 5. Deliverable

Prepare a self-contained, issuable Junie implementation Task containing the resolved authority, exact candidate base, implementation scope, verification requirements, evidence obligations and stopping conditions.

Retain the existing proposed assignment as historical planning evidence.

Submit the finalised Task to the Solution Architect for explicit issuance approval.

If any prerequisite remains unresolved, identify the specific outstanding decision.

## 6. Constraints

- No production code or test modifications.
- No architectural changes.
- No reopening of accepted design decisions.
- No implementation commencement.
- No software acceptance or release closure.
- No resolution of unrelated Kleio acceptance or predecessor sequencing.
- No Git staging, commit, push, merge, tag or branch transition.
- No fabricated provenance timestamps.

Prepare the Task, report readiness and stop.

KISS. Keep this exercise proportionate to finalising an already substantially complete assignment.
