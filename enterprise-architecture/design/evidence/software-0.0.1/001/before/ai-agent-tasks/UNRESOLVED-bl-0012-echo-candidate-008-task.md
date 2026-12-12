Task-Issued-At: UNRESOLVED

Event source: The assignment entered the active Junie interaction as the user's operative message. The attributable system instruction-entry timestamp was unavailable; the supplied local time does not establish that event. Preserve the unresolved timestamp and filename prefix for Solution Architect treatment.

<!-- Copyright (c) 2026 Mark Hunter. SPDX-License-Identifier: GPL-3.0-or-later -->

# BL-0012 Echo Candidate 008 implementation Task

Target and iteration `software-0.0.1/001`. [Pending Software HCRL](../../../../../review/software-0.0.1/hcrl-software-0.0.1-001.pending.md) · [BL-0012 revision 000.006](../../../../../../backlog/BacklogItem-0012-Harmonia-Logging-Initial-Implementation.v000.006.md) · [Accepted Architecture 1.1.41](../../../../../register/1.1.41/hcrl-1.1.41-001.complete.md) · [Logging Draft 000.009](../../../../../offline-design/DRP-Harmonia-Logging-Architecture.Draft.000.009.md) · [Logging Test Plan 000.006](../../../../../../testing/plans/logging-test-plan.md) · [Candidate 007 independent review](../../after/ai-agent-reports/20261212T045623Z-bl-0012-candidate-007-independent-acceptance-readiness-report.md)

## Operative user assignment

### Objective

Correct the two demonstrated DR-9 defects identified in the Candidate 007 independent acceptance-readiness review.

Candidate 007 remains unaccepted. Software HCRL `software-0.0.1/001` remains pending. This is a narrowly bounded corrective implementation; do not reopen Echo architecture or unrelated implementation decisions.

### Governing authority and predecessor

Consult the applicable repository instructions, accepted Architecture 1.1.41, Logging Architecture Draft 000.009, BL-0012 revision 000.006, Logging Test Plan 000.006, the pending Software HCRL and the Candidate 007 independent review. Establish the exact Candidate 007 predecessor state before implementation.

The established predecessor is HEAD `81ff1866ab3dc29bf02b6a5332b4c321806cacc2`, tree `355f8e66b720eddd1e5341fc65397ccc2fc907f4`, plus the exact Candidate 007 patch with SHA-256 `dbf2f47163ac71b204c6d89f9b3fa9ef6046d099d365a3de0fcaef028bce7931`. Candidate 007's 18-path inventory matched the pre-implementation worktree; unrelated review artefacts remain outside the candidate.

### Corrective scope

1. **Historical epoch boundary correctness.** Establish the complete historical epoch eligibility conditions. Reject epochs containing records that violate their established rollback boundary. Preserve legitimate historical unsigned-record Retrieval under DR-9. Fail closed on missing, conflicting or ambiguous cutover evidence. Add focused PostgreSQL regressions reproducing the independent defect.
2. **Signature constraint correctness.** Replace insufficient constraint-fragment matching with validation that establishes the required signature-enforcement semantics. Reject weakened constraints even when they contain every expected textual fragment. Verify unsigned post-cutover records cannot be accepted, preserve authorised historical unsigned-record handling, apply consistent validation across migration, Retrieval and restore, and add positive/negative PostgreSQL regressions including the independently demonstrated weakened constraint.
3. **Preserve established behaviour.** Do not regress historical signature verification or key rotation, Retrieval snapshot consistency, additive migration or restore failure handling, Grafana API compatibility, essential Central startup independence, timestamp precision, credential recovery, loss-report chronology/capacity accounting, bounded duplicate reporting under DR-3B, or zero-PHI protections. Do not add loss-reporting or correlation capabilities.

### Verification and candidate integrity

Run the focused PostgreSQL regressions for both defects and the applicable full JDK 21 Maven verification. Retain the actual raw Maven execution transcripts and supporting test reports so independent review can verify the results. Reconcile against all 37 cases and 119 vectors in Logging Test Plan 000.006, distinguishing executed tests, blocked tests and outstanding deployed-system obligations.

Return the exact Candidate 007-to-008 patch, its SHA-256 and per-path inventory, focused PostgreSQL regression evidence, full Maven execution records and actual non-duplicated test totals, updated Test Plan reconciliation, required Task/Report provenance, and explicit outstanding deployment and assurance obligations. Preserve existing evidence and unrelated worktree changes.

### Restrictions

No software acceptance, HCRL completion, Architecture modification, release allocation, deployment, Git staging/commit/merge/tag/push, or modification of unrelated worktree state. Return Candidate 008 for independent review.
