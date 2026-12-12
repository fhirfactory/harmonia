Task-Issued-At: UNRESOLVED

Event source: The interaction supplies local date/time 2026-12-11 22:14 without a timezone or attributable system-entry timestamp. It is not sufficient to assert the governed Task-Issued-At event or filename prefix; preserve both as unresolved for Solution Architect treatment.

<!-- Copyright (c) 2026 Mark Hunter. SPDX-License-Identifier: GPL-3.0-or-later -->

# Assignment — BL-0012 Echo Candidate 006

**Target:** Software HCRL `software-0.0.1/001`, pending and unaccepted. **Backlog:** BL-0012 revision `000.006`. **Accepted Architecture baseline:** `1.1.41`. **Candidate basis:** Candidate 005 remains unaccepted; its base is `074dc04a120a5bff83d166931df834b02f3f028b`, and its 59-path inventory and `5640f9de0c2cb52f4b73f640d3eb377b36c11a295dbb3e767b23d03d04880d47` patch were verified before modification. A transient snapshot was used for byte correspondence; the durable Candidate 005 patch and inventory remain the baseline records.

## Operative assignment

The following is the operative assignment as issued:

````markdown
## Issue Task
# Assignment — BL-0012 Echo Candidate 006

## Objective

Correct the bounded software defects identified by Codex's independent Candidate 005 review.

Candidate 005 remains unaccepted. Architecture 1.1.41 and the accepted Software HCRL dispositions remain authoritative.

**Keep Echo simple. Do not introduce additional frameworks or services.**

## Governing sources

Read the applicable repository instructions, pending Software HCRL `software-0.0.1/001`, Logging contracts, Test Plan 000.006 and Candidate 005 independent review.

Establish the exact Candidate 005 state before modifying the worktree.

## Required corrections

### 1. Grafana API compatibility

Remove obsolete `correlationId` requests from both panels.

Verify their compatibility with the current Echo.Retrieval API.

### 2. Historical provenance validity

Ensure Retrieval cannot disclose historical records using stale cached provenance when the underlying authoritative state has changed.

Prefer simple correctness over caching optimisation.

Preserve DR-9 historical unsigned-record treatment and post-cutover signature enforcement.

### 3. Migration and restore

Ensure the authorised additive migration is safely repeatable.

Preserve established cutover and epoch evidence across re-entry and database restoration.

Provide focused regression evidence.

Do not invent new persistence infrastructure or migration authority.

### 4. Historical verification-key availability

Missing or malformed historical verification-key material must not prevent essential Echo.Central startup.

Historical Retrieval must fail appropriately where verification cannot be established.

Preserve existing signature validation and compromised-key safeguards.

### 5. Permanent-loss reporting

Ensure loss reporting remains bounded and does not enter uncontrolled repetition.

Preserve correct terminal responsibility and capacity accounting.

Do not report permanent loss without sufficient evidence.

**Bounded duplicate reports across restart are explicitly permitted. Do not implement durable exactly-once reporting or global deduplication.**

The authoritative production-loss witness remains unresolved.

## Verification

Provide focused regression evidence for each correction and execute the full applicable JDK 21 Maven verification.

Reconcile results against the existing 37-case/119-vector Logging Test Plan.

Distinguish independent software failures from unavailable Docker, network or deployed-system infrastructure.

Preserve previously verified timestamp precision, credential recovery, zero-PHI protections and historical signature compatibility.

## Deliverables

Return:

1. Candidate 006 with exact change inventory and reproducible patch.
2. Focused and full Maven verification results.
3. Updated Test Plan reconciliation.
4. Remaining software defects, deployment dependencies and verification gaps.
5. Required Task/Report provenance.

Do not declare software acceptance, complete the HCRL or perform Git staging, commit, merge, tag, push or deployment.
````

The user then directed: “The plan above is the source of truth for this task. Execute the plan step by step (touch points → approach → tests); reuse plan facts; open/search code only for a concrete gap or failed assumption; reuse any existing artifacts rather than recreating them; do not broadly re-explore the repository or create another plan.”

## Adopted implementation sequence

- **S1 — Grafana contract:** Replace `correlationId` in both logging panel selectors with a field emitted by Retrieval and add a dashboard-selector/API-response regression.
- **S2 — Historical proof:** Remove process-lifetime epoch validation caching. Load structural epoch metadata and validate required historical epoch counts/digests in the same read-only `REPEATABLE READ` transaction as each query; require establishing cutover linkage and fail closed on changed row content or membership.
- **S3 — Cutover and restore:** Extend only the authorised Logging schema migration with explicit `INITIAL`, `ROLLBACK` and `REENTRY` boundaries; revalidate epochs on reapplication; reject uncovered unsigned rows and unrecorded re-entry; preserve epochs and cutovers across rollback/re-entry; require an externally retained ledger baseline for restore verification. Update existing reader grants and the Echo runbook; introduce no persistence service or new authority.
- **S4 — Historical key isolation:** Keep current admission anchors and compromised-current-key safeguards essential; treat retained historical key paths/bytes as optional to essential startup and fall back to current-only persisted verification when historical verification cannot be established.
- **S5 — Bounded loss reporting:** Use access-ordered bounded report retention, refresh current evidence on an unemitted report while retaining its IDs, and cap automatic report-dispatch rounds at three per retained report. Explicit confirmation and eventual commit remain available; bounded duplicate reports across restart remain permitted.

The plan's terminal restrictions are followed: Candidate 006 remains unaccepted, the HCRL remains pending, no Git staging/commit/merge/tag/push or deployment is authorised, and no production migration or restore is performed. The authoritative production-loss witness and deployed cutover/restore authority remain unresolved.

## Verification obligations

Run the focused regressions for each correction and the full applicable root Maven `verify` under JDK 21 with bounded execution. Preserve all 37 Logging Test Plan `000.006` case IDs and 119 vector IDs; distinguish component/Testcontainers results from deployed, browser and system evidence. Preserve the previously verified timestamp-precision, reader-credential-recovery, zero-PHI and historical-signature behavior. Report actual executed commands/results and all unexecuted deployment dependencies; a successful build does not accept the candidate.

**Source references:** [Pending Software HCRL](../../../../../review/software-0.0.1/hcrl-software-0.0.1-001.pending.md) · [BL-0012 000.006](../../../../../../backlog/BacklogItem-0012-Harmonia-Logging-Initial-Implementation.v000.006.md) · [Logging Test Plan 000.006](../../../../../../testing/plans/logging-test-plan.md) · [Candidate 005 independent review](../../after/ai-agent-reports/20261211T102609Z-bl-0012-candidate-005-independent-review-report.md) · [Candidate 005 patch](../../after/UNRESOLVED-bl-0012-echo-candidate-005.patch) · [Candidate 005 integrity inventory](../../after/UNRESOLVED-bl-0012-echo-candidate-005-integrity.tsv)
