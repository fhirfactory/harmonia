Task-Issued-At: UNRESOLVED

Event source: The operative assignment entered the current agent interaction. The supplied local time (2026-12-12 15:01) has no timezone or attributable system-entry timestamp and does not establish the governed Task-Issued-At event or filename prefix. Preserve both as unresolved for Solution Architect treatment.

Agent: Junie (JetBrains).

<!-- Copyright (c) 2026 Mark Hunter. SPDX-License-Identifier: GPL-3.0-or-later -->

# Assignment — BL-0012 Echo Candidate 007

**Target:** Software HCRL `software-0.0.1/001`, pending and unaccepted. **Backlog:** BL-0012 revision `000.006`. **Accepted Architecture baseline:** `1.1.41`. **Candidate basis:** Candidate 006 remains unaccepted. The exact predecessor is HEAD `81ff1866ab3dc29bf02b6a5332b4c321806cacc2`, tree `355f8e66b720eddd1e5341fc65397ccc2fc907f4`; the retained Candidate 006 patch SHA-256 is `c735c63061dd19134d78dcaa37d890a42c68b2f4a43cdf5a15577ba3137dff96`. The pending software HCRL and its accepted dispositions remain unchanged in authority.

## Governing sources

- Repository instructions and applicable Architecture 1.1.41, especially DR-3.02, DR-4 and DR-6.
- Pending Software HCRL `software-0.0.1/001`, especially DR-3B and DR-9.
- BL-0012 revision `000.006` and maintained Logging Test Plan revision `000.006`.
- Candidate 006 independent review and its preserved execution, integrity and plan-reconciliation evidence.
- Software Development Praxis, Architecture Governance, Architecture Review Praxis, Architecture Change Provenance and the Harmonia Implementation Guide.

## Operative assignment

Correct the remaining demonstrated software defects identified in the Candidate 006 independent review. Do not reopen the Echo architecture or introduce additional implementation frameworks.

1. **Historical cutover and legacy adoption:** reject ambiguous historical provenance and cutover evidence. Preserve DR-9's distinction between demonstrably historical unsigned records and post-cutover records requiring valid signatures. Ambiguous evidence must not establish historical eligibility. Recognise only the exact Candidate 005 legacy schema using same-server deparsed reference constraints; reject unrecognised or degraded same-named constraints and absent-ledger states.
2. **Restore verification:** make verification failures fail the documented psql command, ensure restoration status reflects completed verification, and add focused regressions for negative and positive command paths.
3. **Loss-report chronology:** ensure terminal timestamps do not precede the rollback or other event that caused the disposition; preserve correct responsibility and capacity accounting.
4. **Loss-report repetition:** retain the accepted DR-3B disposition permitting bounded duplicate reports across restart and replay. Do not add exactly-once delivery, durable deduplication or persistence infrastructure. Verify repetition is bounded and cannot form an uncontrolled loop; describe a controlled duplicate accurately rather than declaring duplication itself a defect.

Preserve verified Grafana compatibility, Retrieval snapshot consistency, timestamp precision, credential recovery, historical-key startup isolation, historical signature behavior and zero-PHI protections unless new evidence requires revisiting them. Keep deployed integration and production-authority obligations distinct from software defects.

## Verification and deliverables

- Add focused regressions for the three required correctness corrections and a bounded-repetition regression under the existing DR-3B rules.
- Run focused Maven verification and full applicable JDK 21 `mvn -B verify` with bounded execution. Reconcile test totals to actual execution logs.
- Preserve and reconcile exactly 37 Logging Test Plan case IDs and 119 vector IDs; do not promote component/Testcontainers results to deployed or System PASS.
- Return Candidate 007 with exact Candidate 006-to-007 patch, sidecar checksum, per-path integrity inventory, execution record and updated reconciliation.
- Identify external worktree inputs actually required by the candidate and leave unrelated pre-existing worktree changes untouched.
- Do not declare software acceptance, complete the HCRL, or stage, commit, merge, tag, push or deploy. Do not perform production database migration or restoration.

## Original assignment wording

### Objective

Correct the remaining demonstrated software defects identified in the Candidate 006 independent review.

Candidate 006 remains unaccepted. Software HCRL `software-0.0.1/001` remains pending.

**Do not reopen the Echo architecture or introduce additional implementation frameworks.**

### Governing authority

Consult the applicable repository instructions, accepted Architecture 1.1.41, current Software HCRL dispositions, Logging Test Plan 000.006 and Candidate 006 independent review.

Establish the exact Candidate 006 predecessor state before making changes.

### Required corrections

1. **Historical cutover and legacy adoption:** Correct the identified conditions that permit ambiguous historical provenance or cutover evidence. Preserve the accepted DR-9 distinction between demonstrably historical unsigned records and post-cutover records requiring valid signatures. Ambiguous evidence must not establish historical eligibility.
2. **Restore verification:** Correct the restoration verification command so that verification failures cannot produce a successful result. Ensure reported restoration status accurately reflects the completed verification outcome. Add a focused regression reproducing the independent finding.
3. **Loss-report chronology:** Correct replay handling so that terminal timestamps accurately represent the sequence of operational events. A recorded terminal disposition must not precede the rollback or other event that caused it. Preserve correct responsibility and capacity accounting.
4. **Loss-report repetition:** Retain the accepted DR-3B disposition: **Bounded duplicate loss reports are permitted across restart and replay.** Do not introduce exactly-once reporting, durable deduplication or additional persistence infrastructure. Confirm that repetition remains bounded and cannot become an uncontrolled reporting loop. If a controlled duplicate is the only observed outcome, report it accurately rather than treating duplication itself as a defect.

### Preserve completed corrections

Do not reopen verified Grafana compatibility, Retrieval snapshot consistency, timestamp precision, credential recovery or historical-key startup isolation without new evidence.

### Verification and candidate integrity

Provide:

1. Focused regressions for the three required correctness corrections.
2. Applicable Maven verification with counts reconciled to actual execution logs.
3. Accurate reconciliation against the 37 cases and 119 vectors.
4. An exact Candidate 006-to-007 patch and integrity inventory.
5. Identification of any external worktree paths actually required by the candidate.

Do not modify unrelated worktree changes.

Preserve outstanding deployed integration and production-authority obligations separately from software defects.

### Deliverables

Return Candidate 007 for independent review, with the required Task/Report provenance.

Do not declare software acceptance, complete the HCRL, or perform Git staging, commit, merge, tag, push or deployment.

## Follow-up implementation instruction

The supplied plan above is the source of truth for this task.

DO:
- Execute the plan step by step (touch points → approach → tests).
- Reuse plan facts; open/search code only for a concrete gap or failed assumption.
- If the plan lists created artifacts (repro/scripts), reuse those paths — do not recreate.
- On a real blocker (missing symbol, red expected test, conflict with guidelines/issue): fix locally or do a targeted lookup. Stay on the same plan.

DO NOT:
- Re-map / broadly re-explore the repo "from scratch".
- Invent a competing private plan that replaces the user's plan.
- Call create_plan again for this task.
- Deviate from the plan without a concrete blocker.

Next action: start implementing from the plan (edits/tests as it says).

## Bounded implementation scope

Keep the changes within Echo historical-provenance retrieval and the existing Log-Persistence migration/restore/reporting responsibilities. Preserve the existing one-terminal-disposition/one-capacity-release rule and the per-retained-report limit of three automatic channel rounds. No architecture, deployment boundary, release identity, module, dependency or persistence framework is changed.