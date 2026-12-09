<!-- Copyright (c) 2026 Mark Hunter. SPDX-License-Identifier: GPL-3.0-or-later -->

Task-Issued-At: 2026-12-09T05:00:50.245Z

Event source: Codex interaction log, attributable user message entry (`response_item`).

# Independent architectural acceptance review v000.003

- Increment: `software-0.0.0/001`.
- Candidate: [Themis Foundation v000.003 manifest](../../after/test-reports/themis-foundation-candidate-baseline.v000.003.md), aggregate SHA-256 `60cff59bbc50023c2bf1e30f1e079768894f3b724d01d9e87143fe6e761a2816`.
- Work specifications: [BL-0010/000.003](../../../../../../backlog/BacklogItem-0010-Themis-Policy-Repository-Framework.v000.003.md) and [BL-0011/000.003](../../../../../../backlog/BacklogItem-0011-Themis-Policy-Vocabulary.v000.003.md).
- Retention: verbatim interaction content preserved under the later [closure instruction](../../before/ai-agent-tasks/20261209T051613Z-themis-foundation-hcrl-closure-task.md). The recorded event time belongs to the original interaction.

## Operative instruction as issued

```
# Harmonia — Themis Foundation Final Independent Acceptance Review

## 1. Assignment

Conduct a **final, focused independent architectural acceptance review** of the Themis Foundation corrective candidate v000.003.

**Increment:** `software-0.0.0/001`  
**Candidate:** `themis-foundation-candidate-baseline.v000.003.md`  
**Aggregate SHA-256:**

`60cff59bbc50023c2bf1e30f1e079768894f3b724d01d9e87143fe6e761a2816`

The previous independent reviews identified three Foundation acceptance blockers.

The first was subsequently closed. The remaining two have now been addressed by Junie and submitted for verification.

**The objective is to determine whether all three original blockers are closed and whether the candidate can be accepted with the previously established qualifications.**

This is an assessment-only activity.

## 2. Authoritative basis

Read the applicable maintained authority and evidence:

1. Pending HCRL `software-0.0.0/001`, particularly DR-11 and its corrective dispositions.
2. Original independent architectural acceptance review of v000.001.
3. Focused independent acceptance review of v000.002.
4. Authorised corrective implementation requests.
5. Candidate manifests v000.001, v000.002 and v000.003.
6. v000.003 Test Report, Implementation Report and amendments.
7. BL-0010/000.003 and BL-0011/000.003.
8. Maintained Themis Test Plan.
9. Relevant production source and executable tests.
10. Harmonia Implementation Guide and Software Development Praxis.

Use maintained architectural authority rather than superseded historical sources.

Do not reopen previously settled architectural decisions.

## 3. Candidate integrity and evidence correspondence

Verify that:

- The current source corresponds to the v000.003 candidate manifest.
- The aggregate SHA-256 can be independently reproduced.
- The implementation and test evidence correspond to the exact candidate.
- The previously reviewed baselines remain identifiable and preserved.
- Changes introduced since v000.002 are attributable to the authorised corrective assignment.

Junie disclosed that the pre-edit working-tree state was not captured before implementation began.

Assess whether that omission materially compromises candidate integrity, reproducibility or verification correspondence.

Distinguish a documented provenance-process deviation from an actual inability to establish the reviewed candidate.

Do not reject solely for an administrative deviation unless it materially undermines the evidence or applicable mandatory governance requirements.

The reported v000.003 verification results are:

- **609 unit/component tests**, passing across 52 modules.
- **Seven live Failsafe integration scenarios**, passing.
- No reported failures, errors or skipped tests.

Verify these counts against the retained execution evidence.

Do not double-count rerun test suites or Maven summary totals.

## 4. Finding 1 — Bootstrap reconciliation

**Previous disposition: CLOSED.**

Confirm that the v000.003 changes have not invalidated the previously verified correction.

The established contract requires:

- No operational readiness from an ineligible initial revision.
- Reconciliation using the original operation and required evidence.
- Restricted Bootstrap identity.
- Protection against restart or peer startup bypassing reconciliation.
- Bootstrap privilege unavailable during `OPERATIONAL`.

This is a **regression and conformance check**, not an invitation to redesign or expand Bootstrap verification.

Report **REMAINS CLOSED / REGRESSED**, with evidence.

## 5. Finding 2 — Revision eligibility across restart and failover

**Previous disposition: OPEN — verification incomplete.**

The v000.002 implementation separated durable commitment from publication eligibility.

The remaining obligation was to demonstrate that a committed-but-ineligible revision remains unpublished through Central restart and PostgreSQL HA failover.

Junie reports that v000.003 now verifies:

1. Revision N is eligible and effective.
2. N+1 commits but remains ineligible.
3. A Central restarts while N+1 is unresolved.
4. PostgreSQL synchronous standby promotion occurs before eligibility confirmation.
5. Independent Centrals continue using N as effective authority.
6. N+1 cannot be signed, advertised or distributed as effective authority.
7. Subsequent commits remain blocked.
8. Exact-operation reconciliation confirms N+1.
9. Eligibility is recorded once.
10. Independent Centrals subsequently recognise N+1 as effective.

Review the implementation, actual assertions and retained execution evidence.

Confirm that **the failover occurs while N+1 is still ineligible**, rather than after confirmation.

Distinguish evidence from independently launched Central JVMs from same-JVM component tests.

Report **CLOSED / OPEN**, with supporting evidence.

Do not require a redesign of the eligibility mechanism unless the reviewed evidence demonstrates an architectural defect.

## 6. Finding 3 — PostgreSQL HA loss classification

**Previous disposition: OPEN — implementation defect.**

The v000.002 implementation could classify certain PostgreSQL connection failures as member unreachability solely from SQLState class `08`.

This could produce a false-positive `SYSTEM_HALT` request when two PostgreSQL members were actually reachable but rejected or could not complete connection establishment.

Junie reports that v000.003 distinguishes:

- Established TCP refusal.
- PostgreSQL server rejection.
- Authentication failure.
- TLS verification failure.
- Connection timeout.
- Indeterminate connectivity.
- Confirmed authoritative repository corruption.

Review `PostgresMemberProbe`, the pair-loss classification path and the associated control handoff.

Verify that:

1. `SYSTEM_HALT` requires independently established loss of both configured members.
2. PostgreSQL protocol rejection does not establish member loss.
3. Authentication and TLS verification failures do not establish member loss.
4. Timeout or uncertain connectivity does not establish member loss without sufficient evidence.
5. Local withholding remains fail-closed.
6. Confirmed authoritative corruption continues to request `HOLD_GLOBAL`.
7. Two genuinely unavailable members still result in the required `SYSTEM_HALT` request.

Examine the new protocol-responder tests and real PostgreSQL plain/TLS verification.

Pay attention to the actual distinction between **TCP endpoint reachability** and **PostgreSQL authority availability**.

Do not impose a new HA coordination architecture or production Kybernetes implementation.

Report **CLOSED / OPEN**, with supporting evidence.

## 7. Existing qualifications

Preserve previously established qualifications unless there is concrete evidence that their status has changed.

These include:

- Q1–Q5, particularly Q3 production audit acknowledgement and reconciliation ownership.
- The unresolved intermittent `AUTHORITY_UNAVAILABLE` observation.
- Partial mandatory-audit vector coverage.
- RECOV-0002 fixture restoration rather than production physical backup recovery.
- PASS-0001/SATL-0009 traceability observations.
- The five deferred downstream System Tests.
- Controlled audit and operational-control ports rather than production Kleio/Kybernetes integration.

Do not require implementation of downstream components within Foundation.

### Administrative and provenance matters

Review the disclosed:

- Missing pre-edit working-tree snapshot.
- Late reading of authoritative documents in the previous corrective iteration.
- Historical timestamp-prefix and field-precision issues.
- Existing Solution Architect waiver for supplemental corrective verification.

Determine whether any matter genuinely affects acceptance.

Preserve historical evidence without inventing timestamps or retrospectively asserting compliance.

## 8. Required findings

Produce a concise independent review containing:

### A. Candidate integrity

State the exact candidate reviewed and whether its source and verification evidence are reproducible and attributable.

### B. Three-blocker disposition

| Original blocker | Required disposition |
|---|---|
| Bootstrap reconciliation | REMAINS CLOSED / REGRESSED |
| Revision eligibility and publication | CLOSED / OPEN |
| HA-pair loss classification | CLOSED / OPEN |

For each, identify the actual implementation and verification evidence supporting the finding.

### C. Remaining acceptance conditions

Classify remaining matters as:

- **Foundation blockers**
- **Acceptance qualifications**
- **Downstream obligations**
- **Administrative observations**

Do not introduce new acceptance criteria without identifying the established architectural authority requiring them.

### D. Final recommendation

Recommend one of:

**ACCEPT / ACCEPT WITH QUALIFICATIONS / REJECT**

State explicitly whether further Foundation implementation or verification is required.

The Solution Architect retains final acceptance authority.

## 9. Constraints

This is a read-only architectural acceptance review.

Do not:

- Modify implementation or test code.
- Add verification scenarios.
- Modify the maintained Test Plan.
- Change architectural specifications.
- Modify candidate manifests or historical reports.
- Update or complete the pending HCRL.
- Stage, commit, push, merge or change branches.
- Allocate a software release.
- Begin another increment.

Use existing source, retained test evidence and read-only inspection.

Present the findings directly to the Solution Architect.

Do not create repository review artifacts unless separately authorised.

## 10. Review principle

**This is a closure assessment, not another general architecture review.**

The three original blockers define the scope.

A remaining blocker must be supported by a specific architectural obligation and concrete evidence that the candidate fails to satisfy it.

Equally, a passing test does not establish conformance unless its assertions genuinely exercise the required boundary.

Distinguish implementation defects from verification gaps and administrative imperfections.

If all three blockers are closed, recommend acceptance with the previously established qualifications rather than generating additional development work.

**The objective is to establish whether `software-0.0.0/001` is now ready for Solution Architect acceptance.**
```
