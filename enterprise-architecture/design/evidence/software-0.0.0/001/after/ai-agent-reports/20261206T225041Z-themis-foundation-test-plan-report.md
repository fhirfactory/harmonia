Report-Produced-At: 2026-12-06T22:50:41.700Z

Event source: Codex session 01a24d7e-6b17-7b02-ba67-f4b71121f499, system-stamped custom tool output emitting the completed Report, call call_uVFaUgXM0sbb3eRocNfCkUHJ, rollout line 405.

<!-- Copyright (c) 2026 Mark Hunter. SPDX-License-Identifier: GPL-3.0-or-later -->

# Themis Foundation Test Plan preparation report

- Target · [software-0.0.0/001 pending HCRL][hcrl], with Architecture [1.1.29][architecture].
- Task · [Themis Foundation Test Plan preparation][task].
- Accepted work specifications · [BL-0010/000.003][bl10] and [BL-0011/000.003][bl11].
- Source assessed · `bef761bd1a3dcb2e34ecadba6a6069c4b3fb770a` on `feature/BL-0010-Themis-Policy-Repository-Framework`.

## Outcome

Produced [Test Plan revision 000.001][plan]. It defines requirements-derived outcomes and links them to the pinned Java test methods with explicit reuse, extension, new-test, implementation prerequisite and downstream judgments. Selected documentation and planning evidence are contained in this iteration. The [previous standalone assessment][assessment] is retained as advisory input with source correspondence and portable links. The retained assessment preserves its original test execution limitations.

The plan defines 64 scenarios across all 14 acceptance criteria and the relevant architectural constraints. There are 6 Unit, 53 Integration and 5 System scenarios. The baseline coverage reconciliation identifies 5 Covered, 31 Partially covered, 10 Not covered, 13 Blocked and 5 Deferred. Blocked scenarios identify work within the Foundation acceptance boundary. Deferred scenarios identify the applicable downstream owner or governance qualification.

The plan distinguishes loss of acknowledgement from lost durability, pre-mutation audit refusal from post-mutation audit uncertainty, and a failed Satellite replica from confirmed authoritative repository corruption. It requires separately launched Central processes using the supported deployment configuration. Current loopback and live infrastructure tests provide useful component evidence. Deployed Themis operation requires a production assembly, representative host and some continuing control authority/recovery capabilities beyond what the pinned candidate demonstrates. Actual solution-level testing is carried to its owning increments. The pinned Paradeigma tree supplies descriptions and Maven modules.

## Performed verification and limits

- **PASS** · Read accepted Architecture dispositions, linked Framework and Policy contracts, backlog acceptance criteria, software DR-5/8/9/10, and the applicable governance and Implementation Guide. Checked the planned results against the specification and bound each coverage judgment to the assessed source. Inspected committed test setup/assertions and targeted service seams when confirming fixture limits and missing production paths. No new architecture meaning or design choice was adopted.
- **PASS** · Structural traceability check established all 64 unique complete scenario records, 14 AC index rows, 47 committed Java method locators, appropriate prerequisites and 146 local links in the plan and input records. The Task wording matched the original system-stamped user message. The governed iteration layout and recorded Task event/prefix check passed at the pre-emission checkpoint.
- **Scope limit** · This was test planning. No Foundation tests or builds were executed for this task and no behavioural result or implementation acceptance is claimed. The original independent assessment records its separate JDK 21 run and socket/Docker limitations. A runner with suitable Docker and local network permissions is required to execute the live cases.
- **Git state** · HEAD remained pinned to the named SHA. Only the planned evidence records were introduced in the worktree, including this Report. No source, tests, accepted backlog, HCRL, release authority or Git history was changed.

## Outstanding Solution Architect treatment

The plan records Q1–Q5. Confirm how the supported Role transition identifies its predecessor if the boundary remains ambiguous. Preserve the outstanding IU-less/pre-persistence fact, migration and external intent authority. Obtain the applicable decisions on unresolved audit-reconciliation ownership, integrated control freshness and verified clearance, and any unassigned operational recovery objectives before asserting outcomes that depend on them. Foundation-local scenarios with established authority can proceed once separately assigned.

[task]: ../../before/ai-agent-tasks/20261206T224603Z-themis-foundation-test-plan-task.md
[plan]: ../test-planning/themis-foundation-test-plan.v000.001.md.gz
[assessment]: ../../before/test-planning/20261206T224005Z-independent-themis-test-coverage-assessment.md
[hcrl]: ../../../../../review/software-0.0.0/hcrl-software-0.0.0-001.pending.md#dr-10
[architecture]: ../../../../../register/1.1.29/hcrl-1.1.29-001.complete.md
[bl10]: ../../../../../../backlog/BacklogItem-0010-Themis-Policy-Repository-Framework.v000.003.md
[bl11]: ../../../../../../backlog/BacklogItem-0011-Themis-Policy-Vocabulary.v000.003.md
