<!-- Copyright (c) 2026 Mark Hunter. SPDX-License-Identifier: GPL-3.0-or-later -->

# Themis Foundation corrective implementation request for Junie

**Target** · `software-0.0.0/001`, [pending DR-11 corrective dispositions][dispositions]. The [Solution Architect instruction][instruction] authorised preparation of this request. Use it as the bounded assignment when issued to Junie. The first Foundation increment has no asserted software-release predecessor.

**Review basis** · The [independently reviewed candidate][review] is the [fixed baseline][manifest] with aggregate SHA-256 `b1f7ecffab180276ad7e344d640615ede0679a34c793dc79c3dccaf710ca63bf`. Its 90 manifest paths match the blobs at `823fec9a`. Establish actual source state against that baseline before making changes and preserve the original manifest and evidence. Apply [BL-0010/000.003][bl10] AC-5 and AC-8–9, and preserve affected [BL-0011/000.003][bl11] AC-3/5 behaviour. The design basis is the accepted [Architecture 1.1.29 DR-2/DR-6][architecture], with the maintained verification specification adopted in Architecture 1.1.30.

## Scope

Correct production Bootstrap startup reconciliation, durable revision eligibility and effective publication, and HA-pair loss detection and signalling. Preserve existing functionality, module responsibilities and applicable evidence. Junie owns internal design, including algorithms, classes and persistence schema. Use the [Implementation Guide][guide] and [Software Development Praxis][praxis].

Use the existing audit and control boundaries for this correction. Exercise them with controlled ports and report fixture scope. Kleio capture/import, Kybernetes global control and downstream consumers stay in their owning increments. Preserve the [independent review's Q1–Q5 dispositions][questions] subject to the explicit DR-11 decisions. Keep the HCRL pending and submit the resulting candidate and evidence for review. Staging, commit, push, merge and branch changes require separate explicit authority.

## Acceptance criteria and focused verification

### 1. Production Bootstrap startup reconciliation

- Exercise the production launcher and a separate Central peer against a real PostgreSQL store whose first revision is durably committed and lacks confirmed mandatory release evidence. Interrupt or stop startup after the commit. Show that neither a restarting Central nor a peer can establish operational readiness or offer normal effective authority against that populated store.
- Reconcile the same Bootstrap operation. Observe the exact operation ID and revision, the protected occurrence evidence, the correlated authoritative acknowledgement at the port and the persisted eligibility result. Show that reconciliation leaves one committed initial revision and that startup can become ready once eligibility and the other established gates are satisfied.
- Exercise restricted Bootstrap privileges with a verified eligible deployment identity. Verify failure for an ineligible identity and for an attempt to exercise Bootstrap privileges during `OPERATIONAL`. Preserve the protected journal for essential operations. Journal custody alone does not establish an authoritative audit acknowledgement. Keep startup withheld where evidence required for eligibility remains unresolved.

Trace to BL-0010 AC-8/9 and [BOOT-0004][boot], with affected [CENT-0001][startup] and [CENT-0005][recovery] verification.

### 2. Authoritative revision eligibility and effective publication

- From an eligible revision N, commit N+1 on one Central while withholding the mandatory release acknowledgement. Observe N+1's durable commit with eligibility unresolved. Verify from two independent Centrals that authorised consumers, including the representative Satellite, receive N as effective authority while its independent authority gates still hold. Check both full snapshot and revision/currency paths so no response advertises N+1 as effective before the transition. Competing or subsequent loads cannot commit another revision while N+1 remains ineligible.
- Exercise an acknowledgement for the wrong operation ID or revision, a matching authoritative acknowledgement, and replay of the matching acknowledgement. Only the matching acknowledgement advances eligibility. Verify durable atomicity by observing coherent before/after authority from the other Central and a single logical eligibility transition under replay. Once effective, verify that the signed full snapshot, advertised revision and Satellite activation correspond to N+1.
- Exercise Central restart and supported failover on the real synchronous PostgreSQL pair around the commit-to-eligibility boundary. Show that any unresolved durable commit remains ineligible after transition, that the latest eligible revision is retained subject to independent withholding gates, and that the verified eligibility transition survives restart and failover. Observe that loss of audit availability leaves previously confirmed eligibility intact while operations requiring new mandatory capture withhold. Retain the exact operation, revision, commit, acknowledgement and publication observations.

Trace to BL-0010 AC-5/9 and [REPO-0001 through REPO-0007][repository], [AUDIT-0002][audit] and [CENT-0002][processes]. Limit new audit vectors to the repository release boundary and preserve the wider audit coverage qualification.

### 3. HA-pair loss detection and operational signalling

- With two configured PostgreSQL members and independently launched Centrals, exercise an unavailable local endpoint while the other member is independently observable. Show local withholding of affected operations, each member's probe outcome and the absence of a `SYSTEM_HALT` request for single-member loss. Exercise supported standby promotion.
- Separately establish confirmed authoritative repository corruption and observe `HOLD_GLOBAL`. Keep replica verification faults and inability to obtain authoritative state distinct from confirmed repository corruption.
- Establish loss of both configured members using independent probes and observe the Themis `SYSTEM_HALT` handoff while PostgreSQL is unavailable. Preserve uncertainty where available observations do not establish pair loss. A controlled handoff proves the Themis action at its port. It supplies no global halt or clearance result.
- Restore repository availability and observe the authority, eligibility and operational-permission checks separately. Demonstrate withholding when one of these gates is unsatisfied and resumed operation only when all applicable gates are satisfied. Use the existing fixture-restoration boundary where applicable and record precisely what was restored and verified.

Trace to BL-0010 AC-5/9 and [REPO-0007][single], [RECOV-0001 through RECOV-0003][outage] and [CENT-0004/0005][failover].

## Evidence and handback

Use focused negative and positive controls at the three corrected boundaries and reuse the maintained cases where applicable. Retain evidence with this iteration. For each affected case or vector, record the executable locator, candidate fingerprint, command and environment, actual outcome, independent node/store observations, and applicable fixture or integration limits. Report pass, failure, timeout, stall and unresolved outcomes distinctly. Before requesting acceptance of the resulting exact candidate, perform applicable component/unit, solution-wide regression and integration, and architectural conformance verification under Software Development Praxis §6. Report any incomplete required verification for Solution Architect disposition.

Preserve the original Test Report as history. The reviewed baseline was **598 unit/component tests and six live integration scenarios**. Report the corrective candidate's actual counts. Carry the unresolved Satellite intermittency, limited audit coverage, RECOV-0002 fixture restoration, PASS-0001/SATL-0009 traceability observations and all five deferred System Tests. Carry any open Bootstrap acknowledgement or reconciliation authority to the Solution Architect when it becomes material. A commit, local journal or test fixture supplies no production authority to invent that binding.

[dispositions]: ../../../../../review/software-0.0.0/hcrl-software-0.0.0-001.pending.md#dr-11-corrective-dispositions
[instruction]: ../../before/ai-agent-tasks/20261209T002229Z-themis-foundation-corrective-dispositions-task.md
[review]: ../ai-agent-reports/20261209T001258Z-themis-foundation-independent-acceptance-review.md
[questions]: ../ai-agent-reports/20261209T001258Z-themis-foundation-independent-acceptance-review.md#d-q1q5-dispositions
[manifest]: ../test-reports/themis-foundation-candidate-baseline.v000.001.md
[bl10]: ../../../../../../backlog/BacklogItem-0010-Themis-Policy-Repository-Framework.v000.003.md
[bl11]: ../../../../../../backlog/BacklogItem-0011-Themis-Policy-Vocabulary.v000.003.md
[architecture]: ../../../../../register/1.1.29/hcrl-1.1.29-001.complete.md#dr-2
[guide]: ../../../../../../implementation/Harmonia-Implementation-Guide-Philosophy.md
[praxis]: ../../../../../../governance/software-development-praxis.md
[boot]: ../../../../../../testing/plans/themis-test-plan.md#themis-boot-0004
[startup]: ../../../../../../testing/plans/themis-test-plan.md#themis-cent-0001
[recovery]: ../../../../../../testing/plans/themis-test-plan.md#themis-cent-0005
[repository]: ../../../../../../testing/plans/themis-test-plan.md#themis-repo-0001
[audit]: ../../../../../../testing/plans/themis-test-plan.md#themis-audit-0002
[processes]: ../../../../../../testing/plans/themis-test-plan.md#themis-cent-0002
[single]: ../../../../../../testing/plans/themis-test-plan.md#themis-repo-0007
[outage]: ../../../../../../testing/plans/themis-test-plan.md#themis-recov-0001
[failover]: ../../../../../../testing/plans/themis-test-plan.md#themis-cent-0004
