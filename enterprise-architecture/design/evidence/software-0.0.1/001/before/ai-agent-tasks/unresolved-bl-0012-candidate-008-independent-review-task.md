Task-Issued-At: UNRESOLVED

Event source: The assignment entered the active Codex interaction as the user message headed “Assignment — BL-0012 Echo Candidate 008 Independent Acceptance Review.” The interaction did not expose its attributable instruction-entry timestamp. Preserve the original event time and filename prefix as unresolved for Solution Architect treatment.

<!-- Copyright (c) 2026 Mark Hunter. SPDX-License-Identifier: GPL-3.0-or-later -->

Applicable [Software HCRL](../../../../../review/software-0.0.1/hcrl-software-0.0.1-001.pending.md), [BL-0012 revision 000.006](../../../../../../backlog/BacklogItem-0012-Harmonia-Logging-Initial-Implementation.v000.006.md), and [Candidate 007 independent review](../../after/ai-agent-reports/20261212T045623Z-bl-0012-candidate-007-independent-acceptance-readiness-report.md).

# Assignment — BL-0012 Echo Candidate 008 Independent Acceptance Review

## Objective

Independently verify Candidate 008 against the two demonstrated DR-9 defects from Candidate 007 and determine its readiness for Solution Architect acceptance.

Candidate 008 remains unaccepted. Software HCRL `software-0.0.1/001` remains pending.

**This is a bounded acceptance-readiness review. Do not reopen settled architecture or previously accepted simplifications without new evidence.**

## Governing authority

Read the applicable repository instructions and governance Praxes, accepted Architecture 1.1.41, Logging Architecture Draft 000.009, BL-0012 revision 000.006, Logging Test Plan 000.006, pending Software HCRL, and Candidate 007 independent review.

Establish the exact Candidate 007 predecessor and Candidate 008 identity.

## 1. Candidate integrity

Independently verify:

- Candidate 008 patch SHA-256:  
  `5ec1d278078a6e8c3a13608df4b087971bd232131662e2a8641f7337685af8b9`
- The 18-path integrity inventory.
- Exact Candidate 007-to-008 correspondence.
- Absence of undeclared candidate dependencies.
- Preservation of prior candidate evidence.

The reported patch is:

`enterprise-architecture/design/evidence/software-0.0.1/001/after/UNRESOLVED-bl-0012-echo-candidate-008.patch`

Do not alter unrelated worktree state.

## 2. DR-9 — Historical epoch boundaries

Verify that Retrieval, migration and restore:

- Validate the complete applicable cutover sequence.
- Reject re-entry epochs containing records inconsistent with the preceding rollback boundary.
- Preserve legitimate historical unsigned-record eligibility.
- Fail closed on missing, contradictory or ambiguous provenance evidence.

Examine the PostgreSQL regressions reproducing the Candidate 007 defects.

## 3. DR-9 — Signature constraint integrity

Verify that migration and restore:

- Establish the required signature-enforcement semantics.
- Reject weakened active constraints containing otherwise expected fragments.
- Correctly distinguish authorised historical adoption from post-cutover enforcement.
- Preserve valid signed-record handling.

Assess the same-server canonical deparse approach against the actual PostgreSQL behaviour.

Do not introduce additional schema-management machinery without demonstrated necessity.

## 4. Regression preservation

Confirm that Candidate 008 does not regress:

- Grafana Retrieval compatibility.
- Historical provenance consistency.
- Historical-key verification and startup isolation.
- Credential recovery.
- Timestamp precision.
- Loss-report chronology, bounded repetition and responsibility accounting.
- Zero-PHI enforcement.

Bounded duplicate loss reports remain acceptable under DR-3B.

The authoritative production-loss witness remains unresolved.

## 5. Independent verification

Inspect the retained raw Maven transcripts and Surefire reports.

Verify Junie's test accounting independently, avoiding duplicate counting of reactor aggregates.

Where permitted by the execution environment:

1. Execute focused DR-9 regressions.
2. Execute the applicable JDK 21 Maven verification.
3. Execute PostgreSQL-backed checks.
4. Reconcile evidence against all 37 cases and 119 vectors of Test Plan 000.006.

Distinguish independent execution, verified retained evidence and unavailable live verification.

Do not circumvent sandbox or cybersecurity restrictions.

## 6. Acceptance-readiness assessment

Classify any remaining obligations as:

- Demonstrated software defects.
- Missing software verification.
- Production deployment/configuration dependencies.
- System-level assurance requirements.
- Explicitly deferred future-increment responsibilities.
- Architectural decisions requiring Solution Architect adjudication.

**Identify the minimum conditions for accepting the BL-0012 implementation, separately from authorising production deployment.**

Do not convert deployment obligations into speculative software corrections.

## Deliverables

Provide:

1. Independent Candidate 008 acceptance-readiness report.
2. Patch and inventory integrity results.
3. Independent DR-9 findings.
4. Reconciled Maven and PostgreSQL verification results.
5. Test Plan 000.006 reconciliation.
6. Explicit remaining acceptance conditions.
7. Recommendation for Solution Architect disposition.

Retain required Task/Report provenance in the existing Software HCRL iteration.

## Restrictions

No implementation changes, Architecture modification, HCRL completion, software acceptance, release allocation, deployment or Git staging/commit/merge/tag/push.

Return the findings for Solution Architect review.
