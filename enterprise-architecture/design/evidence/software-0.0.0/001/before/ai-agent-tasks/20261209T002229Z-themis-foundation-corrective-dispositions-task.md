<!-- Copyright (c) 2026 Mark Hunter. SPDX-License-Identifier: GPL-3.0-or-later -->

# Task — Themis Foundation corrective disposition incorporation

- Task-Issued-At: 2026-12-09T00:22:29.380Z
- Event source: Codex interaction log, attributable Solution Architect user message entry (`response_item`).
- Increment: `software-0.0.0/001`, [pending DR-11](../../../../../review/software-0.0.0/hcrl-software-0.0.0-001.pending.md#dr-11).
- Work specifications: [BL-0010/000.003](../../../../../../backlog/BacklogItem-0010-Themis-Policy-Repository-Framework.v000.003.md) and [BL-0011/000.003](../../../../../../backlog/BacklogItem-0011-Themis-Policy-Vocabulary.v000.003.md).
- Reviewed source: [independent acceptance review](../../after/ai-agent-reports/20261209T001258Z-themis-foundation-independent-acceptance-review.md) and [fixed candidate manifest](../../after/test-reports/themis-foundation-candidate-baseline.v000.001.md).
- Standing: Solution Architect decisions for incorporation into pending DR-11, with preparation of a corrective request for Junie. The operative instruction governs the scope of this activity.

## Operative instruction

```
# Harmonia — Themis Foundation Corrective Architecture Dispositions

**Increment:** `software-0.0.0/001`  
**Reference:** Independent Architectural Acceptance Review, DR-11  
**Status:** Solution Architect decisions for incorporation into the pending HCRL.

## 1. Objective

Incorporate the following Solution Architect decisions into the pending HCRL and prepare a narrowly scoped corrective implementation request for Junie.

These decisions address the three Foundation acceptance blockers identified by the independent review.

Do not undertake implementation.

## 2. Repository revision lifecycle

The authoritative PostgreSQL repository must distinguish:

- **COMMITTED:** Revision durably persisted, mandatory release evidence unresolved.
- **ELIGIBLE:** Mandatory evidence confirmed and eligibility durably recorded.
- **EFFECTIVE:** Latest eligible revision available to authorised consumers.

The following invariants apply:

1. Only eligible revisions may be published as effective authority.
2. Every Central determines eligibility from authoritative persisted state.
3. The latest eligible revision remains effective while a subsequent committed revision awaits reconciliation, provided no independent condition requires withholding.
4. No subsequent revision may commit while an earlier committed revision remains ineligible.
5. Eligibility requires an authoritative audit acknowledgement correlated to the exact operation ID and revision.
6. The eligibility transition must be persisted atomically in PostgreSQL.
7. Repeated acknowledgements must be handled idempotently.
8. Central restart, HA failover and concurrent operation must preserve these guarantees.
9. Loss of audit availability does not retrospectively invalidate eligible authority, but operations requiring new mandatory audit capture must be withheld.

## 3. Bootstrap reconciliation

Bootstrap and ordinary repository revisions use the same authoritative eligibility mechanism.

Bootstrap additionally retains:

- Restricted Bootstrap Role and verified deployment identity.
- Protected occurrence journal.
- Reconciliation of incomplete Bootstrap operations.
- Prohibition of Bootstrap privileges during `OPERATIONAL`.

A Central restarting against a populated repository must verify the initial revision's eligibility.

A committed Bootstrap revision with unresolved mandatory evidence must not establish operational readiness.

Production startup and peer startup must enforce this requirement.

## 4. Repository failure and operational signalling

The following conditions must remain distinct:

| Condition | Required behaviour |
|---|---|
| Local PostgreSQL endpoint unavailable | Withhold affected operations locally. |
| Confirmed authoritative repository corruption | Request `HOLD_GLOBAL`. |
| Confirmed loss of both PostgreSQL HA members | Request `SYSTEM_HALT`. |
| Repository availability restored | Reverify authority, eligibility and operational permission before resuming. |

Themis must independently probe both configured PostgreSQL members before concluding that the HA pair is unavailable.

Failure to access one configured endpoint is insufficient evidence for `SYSTEM_HALT`.

Themis owns local withholding and the control-plane handoff.

Kybernetes retains responsibility for global operational control.

## 5. Corrective implementation scope

Prepare a corrective implementation request addressing only:

1. Production Bootstrap startup reconciliation.
2. Authoritative revision eligibility and publication gating.
3. Correct HA-pair loss detection and operational signalling.

Include focused verification of these boundaries, particularly across independent Central instances, restart and failover.

Preserve existing functionality and previously established evidence where applicable.

Junie retains discretion over internal implementation design.

Do not prescribe algorithms, class structures or persistence schema details beyond the established architectural contracts.

## 6. Existing qualifications

Preserve Q1–Q5 and their existing review dispositions except where the decisions above explicitly resolve their architectural substance.

Preserve:

- The unresolved intermittent `AUTHORITY_UNAVAILABLE` observation.
- The limited audit vector coverage.
- The RECOV-0002 fixture-restoration qualification.
- The five deferred downstream System Tests.
- The PASS-0001/SATL-0009 traceability observations.

Correct the test-count interpretation in subsequent acceptance reporting: **598 unit/component tests and six live integration scenarios**.

Do not expand Foundation to implement Kleio, Kybernetes or downstream consumers.

## 7. Required deliverables

1. Updated pending HCRL containing the Solution Architect's decisions.
2. A focused corrective implementation request suitable for Junie.
3. Explicit acceptance criteria and verification obligations for the three identified blockers.
4. A concise report identifying the governance changes and any remaining architectural questions.

Do not modify production code or tests.

Do not accept or complete the HCRL.

Do not stage, commit, push, merge or change branches without explicit authorisation.

**The objective is to close three established architectural defects, not reopen Themis Foundation design.**
```
