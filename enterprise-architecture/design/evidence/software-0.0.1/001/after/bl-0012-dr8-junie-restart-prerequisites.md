<!-- Copyright (c) 2026 Mark Hunter. SPDX-License-Identifier: GPL-3.0-or-later -->

# DR-8 Junie restart prerequisites

Use this checklist for an independently controlled restart of pending
`software-0.0.1/001`. The [governance correction authorisation] covers the
historical record. Implementation restart requires an attributable instruction
under the [DR-8 candidate disposition].

1. **Record authority.** Open a new independently controlled session. Retain the
   operative Solution Architect instruction, its attributable entry event, the
   exact scope and applicable conditions in a formal Task for this iteration.
2. **Confirm the candidate.** Compare the branch
   `feature/BL-0012-Logging-Initial-Implementation`, HEAD
   `074dc04a120a5bff83d166931df834b02f3f028b`, index and source hashes to the
   [inventory]. Check the 37-file delta, including untracked paths, against the
   pre-stop snapshots in the [interaction extract]. Refer any mismatch before
   dependent work. Record the [DR-7 corrective patch] SHA-256
   `e0fe0403ab08610be0939830ba0dbc263330a90327d3303545a28b6b440c6c07`
   and [DR-8 implementation instruction] SHA-256
   `883ee609b510aa681dbc575782f30e3b0975127de4e52a7b4b5032828efa4a37`.
3. **Verify reading before work.** Open the DR-8 instruction in full and the
   applicable sources in §1. Retain the exact paths, revisions or digests,
   ranges viewed and tool evidence of coverage. Record a pre-work
   acknowledgement that identifies the constraints from those sources and how
   they apply to this candidate. The independent controller checks the evidence
   of access and coverage and the acknowledgement before source or test
   changes or test execution. A file view alone establishes access.
4. **Record the required conformance review.** Compare the preserved DR-8
   changes with the exact instruction and accepted upstream authority before
   further development. Record the comparison, discrepancies and any
   corrections required by the operative authority. Refer any contradiction
   or unmet condition through DR-8 before proceeding with affected work.
5. **Bind verification to the exact candidate.** Retain the earlier 708-test
   and post-change single targeted live result with their actual scope. Track
   the pending full reactor verification, Test Plan 000.006 obligations,
   B1/Grafana and other carried live-boundary checks. Submit the candidate
   and evidence to the Solution Architect with the HCRL still pending.

[governance correction authorisation]: ../before/ai-agent-tasks/20261210T085224.207Z-bl-0012-dr8-governance-reconciliation-closure-task.md
[DR-8 candidate disposition]: ../../../../review/software-0.0.1/hcrl-software-0.0.1-001.pending.md#dr-8-preserved-candidate-and-stop
[inventory]: bl-0012-dr8-candidate-preservation-inventory.tsv
[interaction extract]: bl-0012-dr8-junie-interaction-extract.json
[DR-7 corrective patch]: 20261210T033714Z-bl-0012-echo-corrective-candidate.patch
[DR-8 implementation instruction]: echo-retrieval-scope-implementation-instruction.md
