<!-- Copyright (c) 2026 Mark Hunter. SPDX-License-Identifier: GPL-3.0-or-later -->

# BL-0012 Echo Candidate 005 independent review — Task

Task-Issued-At: UNRESOLVED. The operative user message is available, but the interaction does not expose an attributable instruction-entry timestamp with UTC or explicit offset. The filename preserves that uncertainty.

**Attribution and scope.** The user issued the following assignment in the Codex interaction for pending Software HCRL `software-0.0.1/001`. The exact assignment governs this independent review. The backlog item remains [BL-0012 revision 000.006](../../../../../../backlog/BacklogItem-0012-Harmonia-Logging-Initial-Implementation.v000.006.md). The candidate is identified by the [submitted patch checksum](../../after/UNRESOLVED-bl-0012-echo-candidate-005.patch.sha256) and [final inventory](../../after/UNRESOLVED-bl-0012-echo-candidate-005-integrity.tsv).

## Operative instruction

> # Assignment — BL-0012 Echo Candidate 005 Independent Review
>
> ## Objective
>
> Independently review Candidate 005 against the accepted Architecture 1.1.41, the current Software HCRL dispositions and Logging Test Plan.
>
> Candidate 005 is unaccepted. Establish its exact identity, predecessor and repository state before review.
>
> ## Authority
>
> Read the governing repository instructions, applicable governance Praxes, Logging Architecture Draft 000.009, BL-0012 revision 000.006, Logging Test Plan 000.006 and pending Software HCRL `software-0.0.1/001`.
>
> Review Candidate 005's Task, Report, patch, checksum, integrity inventory, execution record and test reconciliation.
>
> Treat Junie's reported results as claims requiring independent assessment.
>
> ## Review priorities
>
> ### 1. DR-6 — LogEvent contract
>
> Verify removal of unsupported `correlationId` semantics from the current model, wire representation, persistence and Retrieval contracts.
>
> Confirm that retained historical v2 bytes are used only for authorised compatibility and signature verification.
>
> Preserve governed event/source identities, ACK matching and zero-PHI protections.
>
> Do not introduce assurance or correlation responsibilities into Echo.
>
> ### 2. DR-9 — Historical provenance and migration
>
> Independently assess:
>
> - Non-destructive additive migration of existing PostgreSQL stores.
> - Trustworthy identification of genuinely historical unsigned records.
> - Explicit `HISTORICAL_UNVERIFIED` disclosure status.
> - Rejection of unsigned post-cutover records.
> - Digest verification and tamper resistance.
> - Historical signature verification across v2/v3 representations.
> - Ordinary key rotation and retained verification-key selection.
> - Compromised-key treatment and database restoration.
>
> Determine whether implementation establishes the accepted distinctions without relying on caller-controlled timestamps or unsupported assumptions.
>
> Identify which outstanding matters genuinely require deployment authority rather than software corrections.
>
> ### 3. DR-3B — Permanent-loss reporting
>
> Verify bounded reporting and event-keyed reuse across restart/replay.
>
> Confirm:
>
> - No uncontrolled reporting loop.
> - Correct terminal responsibility accounting.
> - One capacity release per accepted responsibility.
> - No unsupported assertion of permanent loss.
> - No unnecessary durable exactly-once reporting infrastructure.
>
> **Bounded duplicate loss reports across restart are explicitly permitted. Do not reinstate the retired exactly-once requirement.**
>
> The authoritative production loss-evidence source remains unresolved.
>
> ### 4. Regression preservation
>
> Verify that Candidate 005 preserves previously established:
>
> - Timestamp-precision corrections.
> - Retrieval credential recovery.
> - Essential Logging independence.
> - Source/ACK provenance.
> - Zero-PHI enforcement.
>
> ## Independent verification
>
> Subject to authorised execution-environment capabilities:
>
> 1. Verify the exact Candidate 005 patch, checksum and change inventory.
> 2. Inspect the changed implementation and tests.
> 3. Independently execute focused regressions where possible.
> 4. Execute the applicable JDK 21 Maven reactor.
> 5. Reconcile evidence against all 37 cases and 119 vectors.
>
> Distinguish Junie's reported execution from independent verification.
>
> Do not attempt to bypass sandbox or cybersecurity restrictions. Record blocked execution as an environment limitation.
>
> ## Acceptance assessment
>
> For each remaining obligation, distinguish:
>
> - Software defect requiring correction.
> - Missing verification evidence.
> - Deployment/configuration dependency.
> - Explicitly deferred future-increment responsibility.
> - Genuine architectural decision requiring Solution Architect adjudication.
>
> Do not treat every unresolved deployment obligation as a new software defect.
>
> Review provenance deficiencies without inventing historical timestamps.
>
> ## Deliverables
>
> Produce:
>
> 1. Independent Candidate 005 Review Report.
> 2. Candidate identity and integrity confirmation.
> 3. Actual independently verified test results.
> 4. Test Plan 000.006 reconciliation.
> 5. Classified acceptance blockers and dependencies.
> 6. Recommendation for Solution Architect disposition.
>
> Retain required Task/Report provenance under Software HCRL `software-0.0.1/001`.
>
> ## Restrictions
>
> Review and verification only.
>
> No implementation changes, Architecture baseline modification, HCRL completion, software acceptance or Git operations.
>
> Return the findings for Solution Architect review.
