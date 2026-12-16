<!-- Copyright (c) 2026 Mark Hunter. SPDX-License-Identifier: GPL-3.0-or-later -->

Task-Issued-At: UNRESOLVED

Codex received the following Solution Architect assignment in this interaction without a system issuance timestamp. The filename prefix remains unresolved. Origin HEAD `137d79165f98539beee44b5faa6906d692894158`. Specification at `enterprise-architecture/backlog/BacklogItem-0013-Kybernetes-Control-Plane-Initial-Implementation.v000.004.md`.

```text
# Codex Assignment — Kybernetes Release Preparation

## 1. Solution Architect Direction

The Solution Architect has decided to revise the delivery and System verification sequence for the foundational Harmonia software increments.

The intention is to accept `software-0.0.2` with explicitly recorded outstanding issues, proceed with Kleio (`software-0.0.3`), and subsequently implement Mneme/Mnemosyne (`software-0.0.4`).

The first meaningful integrated Paradeigma reference solution and reusable System Test environment will be established in conjunction with `software-0.0.4`.

This will provide genuine InformationUnit transactions exercising the foundational Harmonia services, rather than continuing to construct disposable Kybernetes-specific System Test harnesses.

**Prepare software-0.0.2 for qualified acceptance and a clean Git commit.**

This is a release-preparation assignment, not another corrective implementation assignment.

## 2. Governing Authority

- Repository: `fhirfactory/harmonia`
- Branch: `feature/BL-0013-kybernetes-control-plane-initial-implementation`
- Architecture baseline: `1.1.42`
- Software increment: `software-0.0.2`
- Backlog: `BL-0013 v000.004`
- Test Plan: `kybernetes-test-plan.v000.003`
- Pending HCRL: `software-0.0.2/001`
- Current engineering candidate: Candidate 003, final-6 checkpoint

Read and comply with `AGENTS.md`, the applicable governance Praxis, Implementation Guide, software acceptance and release-management conventions.

Review the latest Candidate 003 implementation and continuation reports, candidate patch, source manifest, verification evidence and previous independent findings.

## 3. Consolidate the Candidate Baseline

Establish the exact current Candidate 003 implementation baseline.

Verify:

- Source correspondence against the final-6 patch and manifest.
- Completeness of the candidate source inventory.
- Preservation of previous candidates and engineering evidence.
- Correspondence between verification results and their respective source baselines.
- Completeness and retrievability of retained test evidence.
- Consistency of the current documentation.
- Absence of unintended or unrelated candidate changes.

Distinguish the final-5 regression evidence from the final-6 focused verification evidence.

Do not claim verification was executed against a source baseline unless that correspondence can be established.

Do not reconstruct unavailable historical timestamps.

## 4. Consolidate Outstanding Issues

Produce a definitive register of all outstanding Kybernetes issues.

Use the previous independent findings F1–F11, AC-1–AC-15, the accepted Test Plan, DR-1–DR-8 and Candidate 003 reports as authoritative inputs.

For each outstanding issue, identify:

- Unique issue identifier.
- Description.
- Relevant architecture, acceptance criterion and Test Plan references.
- Current implementation standing.
- Available verification evidence.
- Operational consequence and residual risk.
- Required corrective outcome.
- Dependencies on subsequent software increments.
- Proposed resolution and verification point.

Distinguish clearly between:

1. Known implementation defects.
2. Incomplete implementation.
3. Incomplete integration.
4. Outstanding verification.
5. Documentation or evidence deficiencies.

Do not reclassify implementation defects as verification-only deficiencies.

Do not close an issue merely because its correction or verification will occur in a subsequent increment.

Avoid duplicating issues where several existing findings describe the same underlying deficiency, but preserve complete traceability.

## 5. Revised Delivery Strategy

Prepare the governance records necessary to reflect the following Solution Architect direction.

| Software increment | Primary scope |
| --- | --- |
| software-0.0.2 | Kybernetes — qualified engineering acceptance with recorded outstanding issues |
| software-0.0.3 | Kleio — Audit foundation |
| software-0.0.4 | Mneme/Mnemosyne — InformationUnit access and persistence |
| software-0.0.4 | Establish the integrated Paradeigma reference solution and reusable System Test environment |
| software-0.0.5 | Pub/Sub capabilities and subscription topology |
| software-0.0.6 | HCIM integration |

The existing InformationUnit model is considered sufficiently mature to support meaningful information transactions through Mneme and Mnemosyne.

Paradeigma is to provide a maintained, reusable integrated environment supporting subsequent Harmonia development and System verification.

Outstanding foundational System verification obligations are to be addressed through this environment, subject to explicit acceptance of their revised due points.

This direction does not remove existing implementation or verification obligations.

Do not change accepted architectural responsibilities.

Where governed release-strategy or Test Plan amendments are necessary, identify the exact required changes and prepare them for Solution Architect consideration rather than silently modifying accepted authority.

## 6. Prepare Qualified Acceptance

Prepare the proposed qualified acceptance disposition for `software-0.0.2/001`.

The intended acceptance permits subsequent Harmonia development against the Kybernetes engineering baseline.

It does not establish:

- Production readiness.
- Complete architectural conformance.
- Complete System verification.
- Safe operational reliance on capabilities affected by outstanding critical defects.

Explicitly identify operational restrictions arising from unresolved permission, authoritative writer, halt, essential processing and recovery deficiencies.

Preserve the existing DR-1 through DR-8 decisions.

Identify the outstanding obligations that must be carried into subsequent development and those requiring integrated Paradeigma verification.

Prepare the proposed acceptance record in accordance with the established governance conventions.

**Do not formally close the HCRL or record final software acceptance. Return the proposed qualified acceptance disposition to the Solution Architect for approval.**

## 7. Repository Clean-up

Review the software-0.0.2 implementation and evidence for release hygiene.

Address, within the existing governance conventions:

- Candidate and evidence naming consistency.
- Broken documentation and evidence references.
- Missing required source or evidence artefacts.
- Obsolete statements concerning implementation standing.
- Test-result attribution and count discrepancies.
- Temporary files and generated build artefacts.
- Accidental inclusion of credentials, local PKI or environment-specific configuration.
- Required evidence files excluded by Git ignore rules.

Preserve historical candidate reports, patches, logs, failures and qualifications.

Do not delete historical evidence merely because a newer candidate exists.

No functional implementation changes are authorised.

If a material implementation defect is identified, record it in the outstanding-issues register.

## 8. Git Checkpoint

The Solution Architect authorises staging and committing the legitimate software-0.0.2 release-preparation changes to the existing feature branch.

### Important — existing Git index

The Git index contains unrelated HCIM and Participant DesignNote changes.

Preserve those changes and their staging status.

Do not include them in the Kybernetes commit.

Do not use an indiscriminate `git add -A` or an unrestricted commit that incorporates unrelated staged files.

Use an appropriately scoped commit procedure.

If the authorised commit cannot be performed while preserving unrelated staged changes, stop and report the precise constraint.

### Commit scope

Include:

- Candidate 003 implementation and associated tests.
- Current Kybernetes deployment and participant support.
- Current Javadoc and module documentation.
- Authorised Themis and other foundational integration changes belonging to BL-0013.
- Complete candidate evidence.
- Consolidated outstanding-issues register.
- Proposed qualified acceptance records.
- Required Task and Report records.

Use a commit message consistent with repository conventions.

Suggested message:

`BL-0013: prepare software-0.0.2 for qualified acceptance`

Push the commit to the existing remote feature branch and verify remote correspondence.

No force-push is authorised.

## 9. Constraints

- No new functional development.
- No additional architecture redesign.
- No exhaustive independent implementation review.
- No expensive regression or System Test campaign.
- No modification of accepted architecture 1.1.42.
- No silent weakening of acceptance criteria or Test Plan requirements.
- No alteration of accepted DR-1 through DR-8.
- No loss of existing engineering or governance evidence.
- No premature Kleio implementation.
- No modification of unrelated HCIM or Participant DesignNotes.
- No release tag.
- No merge or promotion to mainline.
- No formal software acceptance or HCRL closure.

Use proportionate static checks to establish release-preparation integrity.

## 10. Deliverables

Return a concise release-preparation Report containing:

1. Exact Candidate 003 baseline and source correspondence.
2. Repository and documentation clean-up performed.
3. Consolidated outstanding-issues register.
4. Proposed qualified acceptance disposition.
5. Proposed outstanding-obligation allocation and resolution points.
6. Operational restrictions and residual risks.
7. Required release-strategy or governance amendments.
8. Files created or modified.
9. Git commit SHA, message and remote correspondence.
10. Confirmation that unrelated staged and unstaged changes were preserved.
11. Any remaining blocker to formal qualified acceptance.

**Stop after preparing and committing the release candidate.**

The Solution Architect will subsequently determine formal qualified acceptance, HCRL completion, release tagging and mainline promotion.

Following formal release closure, development will proceed with Kleio under software-0.0.3.
```
