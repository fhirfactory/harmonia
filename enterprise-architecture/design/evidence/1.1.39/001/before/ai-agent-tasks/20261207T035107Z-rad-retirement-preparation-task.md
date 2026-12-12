Task-Issued-At: 2026-12-07T03:51:07.852Z

Event source: system-stamped user instruction entering Codex session 01a24d7e-6b17-7b02-ba67-f4b71121f499, rollout line 3991.

<!-- Copyright (c) 2026 Mark Hunter. SPDX-License-Identifier: GPL-3.0-or-later -->

# Historical preservation and retirement execution preparation Task

Baseline: [accepted Architecture 1.1.38](../../../../../register/1.1.38/hcrl-1.1.38-001.complete.md)
in the working tree, at HEAD `d7e0a14f6901585bb2ef06a672dec329792ee8c9` on `feature/BL-0010-Themis-Policy-Repository-Framework`.
The review locator 1.1.39/001 is provisional. Physical retirement and Git
changes in the shared repository are outside scope.

## Operative instruction

# Harmonia — Legacy RAD Retirement
## Historical Preservation and Retirement Execution Preparation

### Goal

Implement the historical preservation, reference remediation and verification arrangements accepted under Architecture `1.1.38/001`.

Prepare `docs/markdown/` for physical retirement without deleting or relocating the directory.

**This is an execution task, not another architectural assessment.**

### Expected Outcome

The repository is ready for a separately authorised removal of `docs/markdown/`, with:

- Historical source editions preserved and recoverable.
- A maintained history index.
- An independently verified recovery mechanism.
- Current documentation and agent references redirected appropriately.
- Historical provenance and replay dependencies preserved.
- Current architectural operations verified independently of the legacy directory.

### Context

- Accepted working-tree Architecture baseline: `1.1.38`.
- Architecture `1.1.31`–`1.1.37` reconciled the historical RAD's architectural authority.
- Architecture `1.1.38/001` accepted the historical preservation and retirement approach, with qualifications.
- Git history remains the authoritative historical source.
- The legacy directory contains 179 tracked files.
- The retirement assessment identified 328 maintained navigation references across 47 files.

**Authoritative inputs:**

- `enterprise-architecture/design/register/1.1.38/hcrl-1.1.38-001.complete.md`
- `enterprise-architecture/design/evidence/1.1.38/001/after/retirement-proposal.md`
- `enterprise-architecture/design/evidence/1.1.38/001/after/later-reference-actions.md`
- `enterprise-architecture/design/evidence/1.1.38/001/after/replay-dependencies.md`
- `enterprise-architecture/design/evidence/1.1.38/001/after/legacy-source-inventory.tsv`

Follow the current repository governance and accepted authority.

### Constraints

1. Preserve all accepted architectural decisions, canonical identities, relationships and Views.
2. Preserve historical source bytes, original logical paths, source selectors, revision identifiers and provenance.
3. Do not rewrite accepted historical HCRLs, evidence or frozen publications.
4. Do not promote historical RAD material into current architectural authority.
5. Use existing repository and Git capabilities where suitable; avoid introducing unnecessary archival infrastructure.
6. Maintain current architectural operations independently of historical archive availability.
7. Preserve the original execution context for historically required replay.
8. Do not modify Junie's ongoing Themis implementation.
9. Do not delete or relocate `docs/markdown/` during this increment.
10. Do not introduce unrelated architectural or software changes.

### Authorised Activity / Scope

#### 1. Establish the maintained history index

Create the maintained index required by `1.1.38/001`.

Record the original source paths, relevant revisions, source editions, recovery information and links to existing provenance evidence.

The index must distinguish authoritative historical source editions from convenient browsing editions.

Avoid duplicating the entire historical RAD corpus in the active repository.

#### 2. Establish and verify historical recovery

Use the accepted Git-based preservation approach.

Determine the appropriate existing recovery facility, such as a Git bundle or independently recoverable repository mirror.

Prepare the recovery arrangement and verify that it can reconstruct the required historical source editions.

Verification must cover:

- All 179 original source files.
- The 212 historical source-pin records.
- The 855 section or whole-file hashes.
- The original gzip specimen and its recorded digests.
- Relevant historical HCRLs, evidence and replay fixtures.

If permanent storage or access arrangements require Solution Architect action, prepare the verified artifact and identify the specific outstanding action.

Do not invent a new archival service or claim independent recovery until it has actually been demonstrated.

#### 3. Correct maintained references

Apply the accepted reference-action inventory.

For each affected maintained reference, distinguish:

- Current architectural authority.
- Historical source navigation.
- Immutable provenance.
- Historical replay.

Redirect current architectural references to the maintained Continuum or governance.

Provide commit-pinned historical navigation where appropriate.

Preserve original source identifiers, paths and revision information in provenance records.

Do not indiscriminately rewrite historical references.

#### 4. Verify reader accessibility

Verify that maintained reader documentation can navigate to:

- Current architectural authority.
- Historical source editions.
- Relevant original sections or line ranges.

Test actual resolved targets rather than relying solely on syntactically valid links.

Do not assume GitHub-hosted availability without verification.

#### 5. Verify current operational independence

In an isolated environment where `docs/markdown/` is absent, verify:

- Canonical architecture validation.
- Offline ArchiMate Exchange generation and comparison.
- Current HTML and LaTeX publication.
- Maintained link resolution.
- Required release and provenance tooling.

Retain OpenSpec and the existing non-legacy evidence inputs.

Record any test-harness omissions, timeouts or unavailable comparison baselines explicitly.

#### 6. Verify historical replay

Demonstrate recovery of representative original source editions and the replay inputs required by existing historical obligations.

Preserve original layouts where historical tools depend on them.

Do not modernise obsolete tooling unless necessary to demonstrate an existing preservation obligation.

#### 7. Prepare retirement readiness evidence

Produce a final readiness assessment identifying:

- Completed preservation and reference work.
- Verified recovery and reader access.
- Remaining operational or historical dependencies.
- Any external storage or access actions requiring Solution Architect approval.
- Exact files that would be removed under the subsequent retirement operation.
- Verification required immediately before and after removal.

Do not perform the physical removal.

### Deliverables

Provide the maintained history index, verified recovery artifact or arrangement, corrected maintained references, verification evidence, and a concrete retirement-readiness report.

Prepare the governed change for Solution Architect review using established repository evidence locations.

### Report

Include:

- Exact changed-file inventory.
- Historical source and pin verification results.
- Recovery method and independently verified recovery evidence.
- Reader-navigation verification results.
- Current-operation isolation results.
- Historical replay results and limitations.
- Remaining decisions or actions required before physical retirement.
- Git status and confirmation that Junie's work was untouched.

### Git and concurrent-work restrictions

Do not stage, commit, push, switch branches, reset or otherwise manipulate the repository's Git state without explicit authorisation.

Read-only Git operations and isolated recovery verification are permitted.

Preserve Junie's concurrent Themis implementation.

### Completion Criterion

The accepted historical preservation mechanism is implemented, maintained references are reconciled, and the repository's readiness for physical retirement is demonstrated.

Any remaining external storage, access or recovery obligations are specifically identified.

**Physical deletion or relocation of `docs/markdown/` remains separately authorised.**
