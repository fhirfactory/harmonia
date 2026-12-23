<!-- Copyright (c) 2026 Mark Hunter. SPDX-License-Identifier: GPL-3.0-or-later -->

# Proposed Junie assignment · BL-0016 Increment 2

**Draft only.** Requires subsequent Solution Architect approval and issuance. No current coding authority.

Use [BL-0016 000.002](../../../../../backlog/BacklogItem-0016-Mechane-Foundation.v000.002.md),
[Design Note 000.001](../../../../../implementation/bl-0016-increment-2-design-note.v000.001.md)
and [Calliope Test Plan 000.001](../../../../../testing/plans/calliope-test-plan.v000.001.md).
At issuance identify exact approved revisions including any successor item, the resulting accepted
Architecture after [pending reconciliation](../../../../review/1.1.49/hcrl-1.1.49-001.pending.md),
and applicable dispositions of open design questions. Start from 1.1.48 at
`23065613a01afa858908926723505eb9e1c043af` plus separately identified Increment 1 candidate
and authorised subsequent changes. Recheck drift and establish the exact permitted working base.
Preserve staged, unstaged and untracked work. Do not infer I1 acceptance.

Target software-0.0.4/001 development and evidence only. Last completed software release is restricted
software/v0.0.2. Kleio 0.0.3 is pending. Direct predecessor and release sequence remain unresolved.
Follow root instructions, Software Development Praxis, current Implementation Guide and review controls.
Retain the actual issued Task, not this proposal, and stop affected work for unadjudicated authority.

1. Implement 2A in Calliope and verify PR-01–15 including contention and transfer.
2. Then implement 2B and verify OS-01–04 and CO-01–02 with the adjudicated state form.
3. Then implement 2C, verify SC-01–31 including actual CDI, and preserve native model and reference
   semantics. Use only authorised dependencies. Record the exact candidate and checks at each step.

Document classes, constructors, public and protected operations, important private logic, failure paths,
ownership and locking for newcomers. Apply the 500-line exception rule. No Increment 3, plant, watchdog,
CDI parenting, loader, rollback framework, service refactor, transport or deployment changes.

Before submission execute the plan's integrated checks. Preserve exact source and configuration,
commands, test reports, deviations, consumer and dependency evidence, failure diagnostics and conformance
mapping for AC-4–6 and AC-11 under the target iteration. Record missing gates for explicit disposition.
Update the pending software HCRL with actual results and request only scoped implementation review.
Keep release, predecessor and Paradeigma conditions open until separately resolved. No staging, commit,
branch change, merge, tag, push, release, publication, deployment or self-acceptance.
