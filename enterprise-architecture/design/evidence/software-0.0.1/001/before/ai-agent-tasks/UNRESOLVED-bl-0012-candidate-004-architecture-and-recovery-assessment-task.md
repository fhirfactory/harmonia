Task-Issued-At: UNRESOLVED

The operative user instruction entered this interaction without an exposed attributable system entry timestamp. The assessment capture and report emission are separate events. The unresolved original entry time and filename prefix require Solution Architect treatment before closure.

<!-- Copyright (c) 2026 Mark Hunter. SPDX-License-Identifier: GPL-3.0-or-later -->

[BL-0012 revision 000.006](../../../../../backlog/BacklogItem-0012-Harmonia-Logging-Initial-Implementation.v000.006.md) · [Software HCRL](../../../../review/software-0.0.1/hcrl-software-0.0.1-001.pending.md) · [Exact Candidate 004 review](../../after/ai-agent-reports/20261211T024210Z-bl-0012-candidate-004-independent-review-report.md)

## Operative user assignment

# Assignment — BL-0012 Candidate 004: Architecture and Recovery Assessment

## Objective

Assess the three outstanding Candidate 004 findings requiring architectural clarification.

Do not implement corrections.

Candidate 004 remains unaccepted. Architecture 1.1.41 and the existing Software HCRL dispositions remain authoritative.

## 1. Contextual identifier safety

Determine where the existing architecture establishes the authoritative binding between:

- An operational identifier.
- Its permitted operational referent.
- Its governed assigning source.
- Its permitted diagnostic use.

Evaluate how this binding can be verified by Echo's existing admission, persistence and Retrieval boundaries.

Distinguish source authentication, data integrity and semantic authorisation.

Identify whether the existing Logging and Themis contracts are sufficient, or whether additional architectural adjudication is required.

Do not propose a new policy subsystem without demonstrating that existing responsibilities cannot satisfy the requirement.

## 2. Durable permanent-loss disposition

Determine whether Echo.Central's existing PostgreSQL persistence responsibility can support:

- Durable terminal disposition of accepted-event responsibilities.
- Idempotent reporting across service recreation and restart.
- Convergence of automatic and explicit confirmation paths.
- Exactly one logical release of responsibility.
- Recovery and replay without duplicate terminal outcomes.

Distinguish durable disposition from the separate, unresolved requirement for authoritative evidence of production permanent loss.

Identify any additional authority or infrastructure requirements explicitly.

## 3. Persistence compatibility and migration

Assess the Candidate 004 `source_signature` change against existing PostgreSQL stores.

Identify the minimum governed decisions required for:

- Existing-schema migration.
- Unsigned historical records.
- Signature verification after key rotation.
- Restoration and recovery of historical signing authority.

Evaluate alternatives within existing accepted responsibilities.

Do not select a destructive migration, delete historical records, weaken signature requirements or implement a compatibility mechanism without Solution Architect disposition.

## Deliverables

Produce a concise assessment identifying, for each issue:

1. Existing architectural authority and relevant provisions.
2. The demonstrated Candidate 004 defect or limitation.
3. Available corrective approaches within accepted architecture.
4. Any genuinely new architectural authority required.
5. Explicit questions requiring Solution Architect adjudication.
6. A recommended bounded corrective scope for Junie.

Record the activity through the existing Software HCRL provenance process.

Do not modify implementation, complete the HCRL, declare acceptance or perform Git operations.

Return the assessment for Solution Architect review.
