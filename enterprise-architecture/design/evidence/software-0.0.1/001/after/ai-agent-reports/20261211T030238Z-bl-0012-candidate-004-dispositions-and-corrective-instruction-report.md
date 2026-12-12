Report-Produced-At: 2026-12-11T03:02:38.656670Z

Event source: architecture_review_evidence.emit_record system UTC clock immediately after completed initial Report emission; field/filename synchronization is provenance maintenance.

<!-- Copyright (c) 2026 Mark Hunter. SPDX-License-Identifier: GPL-3.0-or-later -->

# BL-0012 Candidate 004 dispositions and corrective instruction

**Result.** Recorded the Solution Architect's dispositions in pending Software HCRL `software-0.0.1/001`. Candidate 004 remains unaccepted. The [corrective instruction][instruction] is final text for review and requires a separate implementation assignment. [Operative Task][task] · [Pending HCRL][hcrl]

## Exact starting state

Branch `feature/BL-0012-Logging-Initial-Implementation` opened at `074dc04a120a5bff83d166931df834b02f3f028b`. The index diff was empty. The working tree contained 55 modified and 141 individually listed untracked paths. The peeled `software/v0.0.0` predecessor was `d323b610416e2218f30c72c403d62b2490c2fa51`. Root Architecture was 1.1.41. The opening HCRL SHA-256 was `c5b67511841b8823abb93036f9292c40253c436c903cd1b33770e2a786ca9029` and the Test Plan working copy SHA-256 was `e385959bc3c8a23f798d6a8dffb835c062231a48dd78bcc9b59c1df157c8c3bf`. All 33 Candidate 004 source paths corresponded to the retained independent manifest and the Candidate 004 delta SHA-256 `10d348ff4e293153110a9a039118435a99a072de07d62598a90072e60871a6fb`. [Integrity evidence][integrity] · [Independent review][review] · [Architecture and Recovery Assessment][assessment]

## Architectural correspondence and remaining decisions

- **DR-6.** Removing the unsupported `correlationId` narrows the permitted representation. Existing rules for event and deployment identity, diagnostic use, disclosure, and event-to-ACK matching still apply. Draft 000.009 LS-R12's conditional correlation language supplies no required field. Retain original signed bytes or their exact reproducible representation for historical verification and project only approved current fields. Retrospective assurance correlation retains its separate responsibility. [Architecture DR-2 and DR-4][arch] · [HCRL][hcrl]
- **DR-3B.** The relaxation applies to bounded duplicate delivery of qualified reports across recreation or restart. The accepted responsibility, terminal disposition and capacity release retain their original semantics. This fits the accepted distinction between receipt, durability, loss evidence and safe reporting. The production witness remains UNRESOLVED. If bounded behavior cannot be demonstrated with existing mechanisms, return the gap for adjudication instead of adding exactly-once infrastructure. [Architecture DR-3][arch] · [HCRL][hcrl]
- **DR-9.** Authorised, attributable pre-enforcement unsigned rows may expose explicit unverified cryptographic provenance under the existing Themis PEP, DR-8 scope and DR-6 contextual safety. A missing signature on a modern row, unknown historical eligibility, invalid proof or compromised/unverifiable trust remains a disclosure failure. The approved historical qualification changes neither PHI exclusion nor audit authority. The implementation and operating plan must establish the eligible historical population, safe cutover/rollback, existing trust and compromise handling, and the sources needed to restore historical verification. A bypass of required contextual validation, new trust authority or changed custody requires Architecture-level adjudication. [Architecture DR-2 and DR-4][arch] · [HCRL][hcrl]

The applicable AX-06/07/18 authority and boundary distinctions, AX-10 bounded failure and recovery, AX-14/15 semantic and uncertainty distinctions and AX-17 escalation requirements are preserved. No irreconcilable conflict was identified in the bounded interpretations. The separately maintained Draft 000.009, BL-0012 000.006 and Test Plan 000.006 remain pinned as inputs. The reconciliation is an additive software-iteration artifact. [Axioms][axioms] · [Reconciliation][reconciliation]

## Verification, evidence and remaining obligations

The row-level mapping covers all 156 original IDs, split into 37 cases and 119 vectors, with 88 corrective, 43 preserved and 25 carried rows. The independent Candidate 004 statuses and remaining obligations retain their historical attribution. The Candidate 003 timestamp precision and Candidate 004 reader-credential recovery checks remain explicit. Deployed assurance obligations and the supported HA, real Echo–Themis, multi-host JGroups, Grafana OAuth/TLS, authentic predecessor policy and System boundaries remain open as recorded in the instruction. No new software behavior was executed. [Test mapping][matrix] · [Corrective instruction][instruction]

The iteration metadata checker reported FAIL with eight inherited mechanical errors and 22 unresolved entries. The current Task's unavailable issuance timestamp and filename prefix add one unresolved entry. The original Candidate 003 count discrepancy, Candidate 004 Task deficiencies and earlier timeout qualification retain their historical standing. No timestamps were reconstructed. Changes were confined to the pending HCRL and iteration Task, Report, instruction and reconciliation evidence. There was no implementation, database operation, release allocation, software acceptance or Git mutation. [Previous metadata evidence][metadata] · [Task][task]

[task]: ../../before/ai-agent-tasks/UNRESOLVED-bl-0012-candidate-004-dispositions-and-corrective-instruction-task.md
[hcrl]: ../../../../../review/software-0.0.1/hcrl-software-0.0.1-001.pending.md
[instruction]: ../bl-0012-candidate-004-corrective-instruction.md
[reconciliation]: ../bl-0012-candidate-004-disposition-reconciliation.md
[matrix]: ../bl-0012-candidate-004-disposition-test-plan-000006.tsv
[integrity]: ../bl-0012-candidate-004-independent-integrity.tsv
[review]: 20261211T024210Z-bl-0012-candidate-004-independent-review-report.md
[assessment]: 20261211T024506Z-bl-0012-candidate-004-architecture-and-recovery-assessment.md
[metadata]: ../bl-0012-candidate-004-independent-provenance-check.json
[arch]: ../../../../../register/1.1.41/hcrl-1.1.41-001.complete.md
[axioms]: ../../../../../../governance/architectural-axioms.md
