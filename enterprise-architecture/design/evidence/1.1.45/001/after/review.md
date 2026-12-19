<!-- Copyright (c) 2026 Mark Hunter. SPDX-License-Identifier: GPL-3.0-or-later -->

# Architecture Review · Preservation of released software

**Proposal for disposition · 1.1.45/001** · [Pending HCRL](../../../../review/1.1.45/hcrl-1.1.45-001.pending.md) · [Exact amendments](governance.patch)

Preserve the implementation and evidence needed to substantiate each formal
software release. During development, make the exact candidate available to
reviewers and independent verifiers. A correction can replace it without
requiring an archive of previous source trees, patches and test runs.
Keep the decisions, material findings and outstanding obligations traceable.

## Scope and authority

The [instruction](../before/ai-agent-tasks/20261219T082306Z-software-preservation-review.md)
and [boundary confirmation](../before/ai-agent-tasks/20261219T082345Z-review-boundary-confirmation.md)
authorise a separate review only. The current Architecture is 1.1.43,
previously 1.1.42. Neither the next accepted release nor the predecessor
of this proposal is assumed. The review key was unused when selected.
No dependency on a disposition in 1.1.44/001 is asserted.

The starting branch is feature/BL-0015-Kleio-Implementation, HEAD
7aa6808758c71f74383a5aed5e46ce344b3ba990, with no staged changes.
All four affected sources matched HEAD. The 72 pre-existing modified or
untracked paths are outside this proposal. [Authority hashes](../before/authority.sha256)
and [source correspondence](correspondence.json) identify the inputs and proposed
outputs. The patch is the only proposed normative change. Live policy still applies.

This is material Architecture governance work. It changes the duration of
software preservation duties. No new architectural element, relationship,
implementation, test specification or release mechanism is proposed.
Before incorporation, recheck the root release, actual accepted predecessor,
governing sources, relevant dispositions and proposed patch. Reconcile any
drift and return changed meaning or an uncertain release mapping for decision.
An accepted normative transition requires the existing single Architecture
patch increment. Review allocates none.

## Findings and proposed treatment

| Authority | Finding | Proposed treatment |
| --- | --- | --- |
| [Software Development Praxis](../../../../../governance/software-development-praxis.md) §§2, 4 and 8 | Submission requires preserving an exact integrated candidate. Acceptance and completed release can occur at different times. | Define the boundary in §2 and use §8 to verify release evidence before closure. Use the completed software HCRL, exact accepted implementation commit and verified immutable software/vX.Y.Z tag as the formal release test. Retain any additional applicable closure requirements. |
| Same Praxis, engineering locations and §§6–7 | The present text requires candidate patches, results and retention through corrections and rejection. A literal reading would keep superseded material historically. | Require exact current inputs and independent review. Retain material findings, affected scope, reasons and treatment in formal records. Correct, retest and resubmit against identified source. End the archive duty for superseded engineering material. |
| [Architecture Change Provenance](../../../../../governance/architecture-change-provenance.md), evidence selection and recovery | The iteration locates evidence. Required source and result material must be recoverable. A hash alone cannot substantiate a claim. | Add a software-only clarification. The iteration remains the provenance location. The formal release determines historical preservation of engineering material. Reference evidence from its originating iteration and verify those links before release. Preserve formal Tasks and Reports throughout. |
| [AGENTS.md](../../../../../../AGENTS.md) §1.4, lifecycle dispatch and maintained specifications | Common preservation instructions and the Test Report direction can be read as unconditional retention of every software candidate. | Apply the software rule explicitly, including on correction, rejection and abandonment. Preserve the common decision history and exact review controls. Leave Architecture candidate preservation and human checkpoints unchanged. |
| [Test Identification Convention](../../../../../governance/test-identification.md), execution row | Requires retaining the candidate for each execution. Permanent vector definitions and run-specific observations serve different purposes. | Identify every run and record results at execution. Apply the software rule to the engineering files. Keep stable case and vector bindings, including retired IDs, and independent observations. |

### Related controls retained

* [1.1.26 DR-1–3](../../../../register/1.1.26/hcrl-1.1.26-001.complete.md)
  establishes integrated acceptance and verification. Preserve solution-wide
  testing even for local changes, explicit exceptions, and Solution Architect
  confirmation. [1.1.28 DR-9](../../../../register/1.1.28/hcrl-1.1.28-001.complete.md#dr-9)
  addresses compatibility and consumer reconciliation. It supplies no independent
  disposal authority. [1.1.30 DR-2](../../../../register/1.1.30/hcrl-1.1.30-001.complete.md#dr-2)
  governs plan ownership and stable identifiers. Keep all historical decisions intact.
* [Architecture Governance](../../../../../governance/architecture-governance.md),
  [Review Praxis](../../../../../governance/architecture-review-praxis.md),
  [HCRL template](../../../../../governance/templates/hcrl-template.pending.md)
  and [release policy](../../../../../governance/architecture-release-policy.md)
  already distinguish decision authority, evidence locations, exact-result
  confirmation and release identities. They can continue to use the software
  specialisation. No change to immutable completed records or historical releases.
  The Junie instructions delegate to AGENTS.md. The evidence tool checks record
  layout and clocks, without adjudicating sufficiency or disposing of files.
* [System Test Plan](../../../../../testing/plans/system-test-plan.md) and
  subsystem plans require attributable observations. In particular the
  [Kleio plan](../../../../../testing/plans/kleio-test-plan.md) requires a
  report and evidence for every execution from 0.0.3. The proposed §2 governs
  duration across plans. Keep every execution and reporting requirement.
  [Software 0.0.2 DR-9–11](../../../../register/software-0.0.2/hcrl-software-0.0.2-001.complete.md#dr-11)
  and [BL-0014](../../../../../backlog/BacklogItem-0014-Kybernetes-Corrections-and-Integrated-Assurance.v000.001.md)
  require K13 full source and configuration attribution at each run and K12
  integrated checks at the applicable submissions. No reduction of those duties,
  independent witnesses, test levels, plan revisions or acceptance criteria.
  Report a conflict with a specific binding retention obligation before acting.
* [Canonical Axioms](../../../../../governance/architectural-axioms.md)
  AX-08 supports preserving the substance of decisions and evidence. AX-09
  distinguishes transient material from evidence by purpose. It does not
  independently authorise disposal. AX-14 separates observed results, review,
  acceptance and release. AX-15 keeps uncertain effects visible through
  correction. AX-17 requires explicit disposition of missing authority.
  Runtime audit, security and managed information retention are outside this rule.

## Scenario checks against the proposed text

| Situation | Required action | Historical preservation |
| --- | --- | --- |
| Local failure followed by a correction | Attribute the run, report material failures and reverify the fix. | No archive of the replaced binary, patch or superseded results merely because they existed. |
| Submitted candidate changes during independent review | Identify the replacement, reassess impact, repeat required verification and obtain review against the replacement. Do not rely on invalidated conclusions. | Preserve the review decision and material changes. Retain the engineering inputs only while needed or if used to substantiate release. |
| Rejection or abandonment | Record the decision, scope, reasons, unresolved effects and actual remaining state. Respect recovery and repository authority. | No software release follows. Keep the governance record without requiring a historical candidate archive. |
| Increment accepted or final confirmation given but tag or other closure action outstanding | Report closure pending. Maintain exact source and proof for verification and recovery. | No independent preservation milestone at acceptance. No permission to lose the pending result. |
| An earlier test supports the release | Demonstrate applicability to the exact released source and configuration. Preserve evidence needed to verify that claim, including limitations. If support is insufficient, reverify or obtain a permitted explicit disposition. | Evidence relied upon belongs to the release even when produced earlier. A bare hash or broken link cannot replace it. |
| Release complete | Verify source, tag, artefacts where applicable, requirements, plans, criteria, independent checks, exceptions and decisions against the release. | Retain the accepted implementation and evidence necessary to substantiate it through the software HCRL. A later correction follows the existing release process. |

These are document reviews. No application, deletion, history rewrite,
publication, software execution or release rehearsal was undertaken.
