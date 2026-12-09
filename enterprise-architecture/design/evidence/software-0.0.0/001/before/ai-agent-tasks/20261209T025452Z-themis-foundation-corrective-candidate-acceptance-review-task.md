<!-- Copyright (c) 2026 Mark Hunter. SPDX-License-Identifier: GPL-3.0-or-later -->

Task-Issued-At: 2026-12-09T02:54:52.914Z

Event source: Codex interaction log, attributable user message entry (`response_item`).

# Independent architectural acceptance review v000.002

- Increment: `software-0.0.0/001`.
- Candidate: [Themis Foundation v000.002 manifest](../../after/test-reports/themis-foundation-candidate-baseline.v000.002.md), aggregate SHA-256 `3d67fb4141009916f4baf4a7057fc5769f06037ec228f7c3383f8ef6e8f36508`.
- Work specifications: [BL-0010/000.003](../../../../../../backlog/BacklogItem-0010-Themis-Policy-Repository-Framework.v000.003.md) and [BL-0011/000.003](../../../../../../backlog/BacklogItem-0011-Themis-Policy-Vocabulary.v000.003.md).
- Retention: verbatim interaction content preserved under the later [closure instruction](../../before/ai-agent-tasks/20261209T051613Z-themis-foundation-hcrl-closure-task.md). The recorded event time belongs to the original interaction.

## Operative instruction as issued

```
# Harmonia — Themis Foundation Corrective Candidate Acceptance Review

## 1. Assignment

Conduct a **focused independent architectural acceptance review** of the Themis Foundation corrective implementation candidate.

**Increment:** `software-0.0.0/001`  
**Candidate:** `themis-foundation-candidate-baseline.v000.002.md`  
**Aggregate SHA-256:** `3d67fb4141009916f4baf4a7057fc5769f06037ec228f7c3383f8ef6e8f36508`

The purpose is to determine whether the three Foundation acceptance blockers identified in the previous independent review have been satisfactorily corrected.

This is an assessment-only activity.

Do not undertake implementation, refactoring or additional test development.

## 2. Review authority

Read the applicable maintained authority and evidence:

1. Pending HCRL `software-0.0.0/001`, particularly DR-11 and its Solution Architect corrective dispositions.
2. The original independent acceptance review:
   `20261209T001258Z-themis-foundation-independent-acceptance-review.md`
3. The authorised corrective implementation request:
   `themis-foundation-corrective-implementation-request.md`
4. The v000.001 and v000.002 candidate manifests.
5. The corrective Test Report and its amendment.
6. The corrective Implementation Report and its amendment.
7. BL-0010/000.003 and BL-0011/000.003.
8. The maintained Themis Test Plan.
9. Relevant production implementation and executable tests.

Use maintained authority rather than retired historical documents.

Confirm that the reviewed source matches the v000.002 candidate fingerprint.

The original v000.001 evidence must remain intact.

## 3. Review scope

### Finding 1 — Bootstrap reconciliation

Determine whether production startup now prevents an unresolved committed Bootstrap revision from establishing operational readiness.

Specifically assess:

- Restart against a populated but ineligible repository.
- Peer Central startup against the same repository.
- Reconciliation using the original operation ID and mandatory evidence.
- Persistent eligibility confirmation.
- Restricted Bootstrap identity and operational privilege separation.

Verify that the implementation cannot bypass reconciliation through an alternate production startup path.

**Outcome required:** CLOSED or OPEN, with evidence.

### Finding 2 — Revision eligibility and publication

Determine whether the implemented revision lifecycle satisfies the Solution Architect's decisions:

- COMMITTED and ELIGIBLE are distinct authoritative states.
- Only eligible revisions become effective authority.
- Revision N remains effective while N+1 awaits mandatory acknowledgement, subject to independent authority gates.
- No subsequent revision commits while N+1 remains unresolved.
- Acknowledgement correlation is exact, durable, atomic and idempotent.
- Every Central independently derives eligibility from authoritative PostgreSQL state.
- Snapshot signing, revision advertisement and Satellite distribution respect eligibility.
- Restart and supported HA failover preserve the contract.
- Audit unavailability does not retrospectively invalidate already eligible authority.

Pay particular attention to concurrent Central instances and any path that might publish the committed head rather than the latest eligible revision.

**Outcome required:** CLOSED or OPEN, with evidence.

### Finding 3 — PostgreSQL HA loss classification

Determine whether Themis correctly distinguishes:

- Local endpoint failure.
- Uncertain repository availability.
- Confirmed authoritative corruption.
- Independently established loss of both PostgreSQL members.

Verify the required operational responses:

- Local withholding without unjustified `SYSTEM_HALT`.
- `HOLD_GLOBAL` for confirmed authoritative corruption.
- `SYSTEM_HALT` only for established HA-pair loss.
- Independent member probing.
- Reverification of authority, eligibility and permission following restoration.

Do not impose a new HA coordination or disaster-recovery architecture.

Kybernetes global control remains outside this increment.

**Outcome required:** CLOSED or OPEN, with evidence.

## 4. Verification assessment

Assess whether the corrective Test Report's assertions substantiate closure of the three findings.

The reported corrective candidate passed:

- **605 unit/component tests** across 52 modules.
- **Six live Failsafe integration scenarios.**

These results are reported evidence, not proof of architectural acceptance.

Distinguish:

- Independently launched Central JVM evidence.
- Same-JVM Central/Satellite integration.
- Real PostgreSQL and Keycloak infrastructure.
- Controlled audit and control ports.
- Fixture-based restoration versus production disaster recovery.

The Solution Architect authorised a bounded waiver for supplemental corrective tests lacking pre-registered stable vector IDs.

Respect that disposition.

Assess their actual assertions under the existing parent Test Plan cases. Do not reject the candidate merely because those supplemental checks lack independent stable-vector identifiers.

Do not retrospectively assign identifiers.

## 5. Existing qualifications

Preserve the previously identified qualifications unless the corrective evidence materially changes their disposition:

- Q1–Q5, including Q3 production Bootstrap acknowledgement and reconciliation ownership.
- The unresolved intermittent `AUTHORITY_UNAVAILABLE` observation.
- Limited AUDIT-0001/0002 vector coverage.
- RECOV-0002 fixture restoration rather than physical backup recovery.
- PASS-0001/SATL-0009 test-labelling observations.
- Five deferred downstream System Tests.

Do not require Kleio, Kybernetes, Krites or downstream consumers to be implemented within Foundation.

### Governance deviations

The corrective implementation reports disclose:

- Authoritative documents being read after substantive implementation rather than before it.
- Timestamp precision and historical evidence-layout issues.

Assess whether these affect architectural conformance, evidence integrity or acceptance.

Do not treat documented administrative deviations as implementation defects without identifying a material consequence.

Do not invent timestamps or rewrite historical evidence.

## 6. Required output

Produce a concise independent review containing:

### A. Candidate integrity

Confirm the exact baseline reviewed, including source fingerprint and relevant evidence.

### B. Corrective finding dispositions

For each original blocker, provide:

- **CLOSED / OPEN**
- Applicable architectural obligation.
- Relevant implementation evidence.
- Verification evidence.
- Any remaining material limitation.

### C. Residual acceptance conditions

Classify remaining matters as:

- Foundation acceptance blockers.
- Acceptance qualifications.
- Downstream obligations.
- Administrative observations.

Do not introduce new acceptance criteria without identifying their established architectural authority.

### D. Final recommendation

Recommend one of:

**ACCEPT / ACCEPT WITH QUALIFICATIONS / REJECT**

State explicitly whether the candidate requires further Foundation implementation.

The Solution Architect retains final acceptance authority.

## 7. Constraints

**No implementation or governance modifications are authorised.**

Do not:

- Modify production code or tests.
- Modify the maintained Test Plan.
- Modify architectural specifications.
- Update or complete the HCRL.
- Change the candidate manifest.
- Stage, commit, push, merge or change branches.
- Initiate another development increment.
- Begin Logging.

Read-only repository inspection and examination of existing verification evidence are authorised.

Present the review findings directly. Do not create repository review artifacts unless separately authorised.

## 8. Review principle

This is **a corrective acceptance review, not a second general architecture review**.

Concentrate on whether the three original blockers are closed and whether any remaining limitations genuinely prevent Foundation acceptance.

Do not reopen previously settled architectural decisions, introduce speculative requirements or expand the implementation scope.

**The objective is to determine whether `software-0.0.0/001` can now be accepted, with explicitly recorded qualifications where appropriate.**
```
