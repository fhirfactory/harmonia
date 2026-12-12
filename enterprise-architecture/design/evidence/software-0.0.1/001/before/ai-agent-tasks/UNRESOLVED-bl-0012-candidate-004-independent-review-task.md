Task-Issued-At: UNRESOLVED

The operative assignment entered this Codex interaction as a user message. Its attributable system entry timestamp is unavailable in the supplied interaction context. The environment date and the review's capture clock are separate observations. This unresolved timestamp and filename prefix require Solution Architect treatment before closure.

<!-- Copyright (c) 2026 Mark Hunter. SPDX-License-Identifier: GPL-3.0-or-later -->

[BL-0012 revision 000.006](../../../../../backlog/BacklogItem-0012-Harmonia-Logging-Initial-Implementation.v000.006.md) · [Pending Software HCRL](../../../../review/software-0.0.1/hcrl-software-0.0.1-001.pending.md)

## Operative user assignment

# Assignment — BL-0012 Echo Candidate 004 Independent Review

## 1. Objective

Independently review Candidate 004 against the accepted architectural contracts, Software HCRL dispositions and Logging Test Plan.

Candidate 004 is an uncommitted implementation candidate. It has not received software acceptance.

Establish the exact repository state and candidate identity before beginning.

## 2. Governing authority

Read the applicable repository instructions and governance requirements, including:

- Accepted Architecture 1.1.41.
- Logging Architecture Draft 000.009.
- BL-0012 revision 000.006.
- Logging Test Plan revision 000.006.
- Software HCRL `software-0.0.1/001`, especially DR-6 and DR-3B.
- Final Candidate 004 corrective instruction.
- Candidate 004 Task, Report and test reconciliation.

Do not substitute Junie's implementation report for independent evidence.

## 3. Review priorities

### C4.1 — Retrieval credential recovery

Verify that rejected credentials do not permanently disable Retrieval and that credential correction permits recovery without restarting essential Logging.

Confirm that Retrieval failures cannot compromise Log-Central receipt or persistence.

### C4.2 — Contextual identifier safety

Verify the complete DR-6 contract:

- Permitted operational referent.
- Governed assigning source.
- Permitted diagnostic use.
- Verifiability at applicable boundaries, including persisted-record Retrieval.

**Distinguish cryptographic source authentication from proof of contextual identifier safety.**

Determine whether the implementation establishes both, or whether further governing information or architectural authority is required.

### C4.3 — Source signature and persistence migration

Review the introduction of `source_signature` for:

- Compatibility with accepted Logging and Themis contracts.
- Signature verification across persistence and retrieval.
- Behaviour for missing, invalid or mismatched signatures.
- Existing PostgreSQL schema migration requirements.
- Explicit treatment of unsigned historical rows.
- Fail-closed behaviour without silent data loss or unauthorised disclosure.

Identify whether the required migration and historical-data dispositions fit existing software authority or need Solution Architect architectural adjudication.

Do not implement a migration or choose a historical-data disposition without authorisation.

### C4.4 — Permanent-loss convergence

Independently examine automatic and explicit loss-confirmation paths.

Verify:

- One terminal disposition per accepted responsibility.
- One logical PHI-safe permanent-loss report.
- One release of associated capacity.
- Correct behaviour under concurrency, restart and replay.
- No premature loss confirmation.

Preserve the unresolved production evidence-source qualification.

### C4.5 — Regression preservation

Confirm that Candidate 004 preserves the independently verified C3.1 timestamp-precision correction and does not regress other accepted Candidate 003 behaviour.

## 4. Independent verification

Subject to the execution environment's permitted capabilities:

1. Independently inspect the implementation and test changes.
2. Verify the claimed focused regressions.
3. Run applicable JDK 21 Maven verification.
4. Execute relevant live integration tests where authorised infrastructure is available.
5. Reconcile actual evidence against all 37 Test Plan cases and 119 vectors.

Distinguish independent execution from examination of Junie's evidence.

**Do not attempt to bypass sandbox permissions or cybersecurity restrictions.** If a test is blocked, record the exact limitation and classify the result appropriately.

## 5. Governance and acceptance

Review Candidate 004's required Task/Report provenance, recording any inherited deficiencies separately from new Candidate 004 deficiencies.

Identify all unresolved deployed integration and system-assurance obligations.

Do not infer software acceptance from a successful Maven reactor or focused integration tests.

## 6. Deliverables

Produce:

1. Independent Candidate 004 Review Report.
2. Exact candidate identity and change-integrity evidence.
3. Findings classified by severity and architectural significance.
4. Independently verified test results and complete Test Plan reconciliation.
5. Explicit software-acceptance blockers and outstanding dependencies.
6. Recommendations for Solution Architect adjudication.

Retain the required Task/Report evidence within the existing Software HCRL iteration.

## 7. Restrictions

- Review and verification only.
- No production implementation changes.
- No schema migration or historical-data disposition.
- No Architecture baseline modification.
- No software acceptance or HCRL completion.
- No Git staging, commit, merge, tag or push.

Return the findings for Solution Architect review.
