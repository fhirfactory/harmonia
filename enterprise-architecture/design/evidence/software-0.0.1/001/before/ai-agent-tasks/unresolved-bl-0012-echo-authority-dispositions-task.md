Task-Issued-At: UNRESOLVED

Event source · The user supplied the operative instruction as the Solution
Architect's dispositions in this Codex interaction. The attributable
instruction-entry timestamp was unavailable. The original time and filename
prefix require Solution Architect treatment before closure.

<!-- Copyright (c) 2026 Mark Hunter. SPDX-License-Identifier: GPL-3.0-or-later -->

# BL-0012 Echo authority dispositions and corrective instruction — Codex Task

Target · [Pending Software HCRL `software-0.0.1/001`][hcrl].
Work specification · [BL-0012 revision 000.006][bl].
Disposition input · [Candidate 003 independent review][review] ·
[Authority Clarification Report][clarification] · [Proposed instruction][proposal].

## Operative instruction

````markdown
# Assignment — BL-0012 Echo: Record Dispositions and Finalise Corrective Instructions

## 1. Objective

Complete the architectural-authority clarification arising from the independent review of Echo Candidate 003.

Record the Solution Architect's dispositions in the existing Software HCRL `software-0.0.1/001`, then finalise the bounded corrective instructions for Junie.

**Candidate 003 remains unaccepted. Architecture 1.1.41 remains the accepted baseline.**

This assignment does not authorise software implementation, acceptance or Git operations.

## 2. Governing authority

Establish the exact current repository state and consult:

- `AGENTS.md` and applicable governance Praxes.
- Accepted Architecture 1.1.41.
- Logging Architecture Draft `000.009`.
- BL-0012 `000.006`.
- Logging Test Plan `000.006`.
- Pending Software HCRL `software-0.0.1/001`.
- Candidate 003 independent review, test reconciliation and integration-gap analysis.
- The Echo Authority Clarification Report and proposed corrective instruction.

Use repository-held authority. Preserve existing decisions, evidence and candidate identities.

## 3. Solution Architect dispositions

### DR-6 — Contextual identifier safety: ACCEPT

An operational identifier may enter Logging only when the following are established:

1. Its referent is a permitted operational entity.
2. Its assigning source is governed and authorised.
3. Its diagnostic use is permitted.
4. Its provenance and contextual meaning remain verifiable at each applicable enforcement boundary, including Echo.Retrieval when examining persisted records.

UUID syntax, uniqueness and authenticated transport do not independently establish contextual safety.

Apply this interpretation using existing structured Logging and Themis contracts.

Do not introduce additional policy vocabulary, clinical-identity lookups, independent security authority or new infrastructure.

### Permanent-loss confirmation: ACCEPT WITH QUALIFICATION

Echo.Central owns the determination and PHI-safe reporting of permanent loss of accepted LogEvents.

Kybernetes retains responsibility for system-wide supervision and operational control.

Automatic and explicit confirmation must converge on:

- One authoritative terminal disposition per accepted event responsibility.
- One logical permanent-loss report.
- One release of the associated capacity.

An evidence verifier may reside within Echo.Central where it operates using existing authorised observations and responsibilities.

**The authoritative production evidence source remains UNRESOLVED.**

Temporary unavailability, missing rows, retry exhaustion or unsupported assumptions must not establish permanent loss.

Any correction requiring new trust or authority, clinical-identity access or new persistence infrastructure must return for Architecture-level adjudication.

## 4. Corrective implementation scope

Finalise Junie's instructions to address the following Candidate 003 findings:

**C3.2 — Retrieval credential recovery**

Correct the condition where readable but rejected viewer credentials can prevent Echo.Retrieval from recovering after the credentials are corrected.

Preserve isolation between optional Retrieval functionality and essential Logging receipt/persistence.

**C3.3 — Contextual identifier safety**

Implement and verify the accepted DR-6 interpretation across applicable Logging boundaries, including persisted-record retrieval.

Do not rely on UUID shape or transport authentication as proof of contextual safety.

**C3.4 — Permanent-loss convergence**

Ensure automatic and explicit confirmation paths cannot independently release responsibility or produce duplicate logical permanent-loss reports.

Implement only the production evidence verification that is possible using established authority and available evidence sources.

Preserve unresolved obligations where sufficient production evidence cannot be established.

**C3.1 — Timestamp precision**

Preserve the verified correction. Do not reopen it without new evidence.

## 5. Verification requirements

The final Junie instruction must require:

- Focused regression tests for each corrected defect.
- Explicit evidence of viewer credential recovery.
- Negative and positive contextual identifier tests, including persisted-record retrieval.
- Concurrency and recovery testing of automatic/explicit permanent-loss confirmation.
- Verification that accepted event responsibility is never prematurely released.
- Full applicable Maven verification.
- Reconciliation against the existing 37-case/119-vector Test Plan.
- Accurate PASS, FAIL, TIMEOUT, STALLED and UNRESOLVED classifications.

Do not convert component-level success into claims of deployed-system acceptance.

Preserve all outstanding integration obligations, including Grafana OAuth/TLS, real Echo–Themis integration, secured JGroups, PostgreSQL HA and applicable system verification.

## 6. Deliverables

1. Updated pending Software HCRL containing the exact accepted dispositions and qualifications.
2. Final bounded Junie corrective instruction.
3. Explicit list of unresolved architectural and production-assurance dependencies.
4. Confirmation that Candidate 003, prior evidence and accepted architecture remain unchanged.

Retain the required attributable Task/Report provenance within the existing HCRL iteration.

## 7. Constraints

- No software implementation.
- No Architecture baseline modification.
- No HCRL completion or software acceptance.
- No speculative new services, trust authorities or persistence mechanisms.
- No instruction to Junie to commence work.
- No Git staging, commit, merge, tag or push.

Return the updated HCRL and final Junie instruction for Solution Architect review.
````

[hcrl]: ../../../../../review/software-0.0.1/hcrl-software-0.0.1-001.pending.md
[bl]: ../../../../../../backlog/BacklogItem-0012-Harmonia-Logging-Initial-Implementation.v000.006.md
[review]: ../../after/ai-agent-reports/20261211T003234Z-bl-0012-candidate-003-independent-review-completion-report.md
[clarification]: ../../after/ai-agent-reports/20261211T003808Z-bl-0012-echo-authority-clarification-report.md
[proposal]: ../../after/bl-0012-echo-authority-clarification-corrective-instruction.proposed.md
