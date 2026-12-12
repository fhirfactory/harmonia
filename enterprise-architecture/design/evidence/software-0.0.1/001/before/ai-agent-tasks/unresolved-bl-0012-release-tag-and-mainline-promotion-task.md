Task-Issued-At: UNRESOLVED

Event source: The Solution Architect's operative user message entered this interaction with the wording below. The attributable instruction-entry timestamp is unavailable. Preserve the original event time and filename prefix as unresolved under the existing qualified provenance treatment.

<!-- Copyright (c) 2026 Mark Hunter. SPDX-License-Identifier: GPL-3.0-or-later -->

[Completed Software HCRL](../../../../../register/software-0.0.1/hcrl-software-0.0.1-001.complete.md) · [Accepted Git transition](../../after/ai-agent-reports/20261212T064744Z-bl-0012-candidate-008-final-git-transition-report.md)

# Assignment — BL-0012: Release Tag and Mainline Promotion

## 1. Solution Architect Authorisation

The Solution Architect authorises:

1. Creation of the annotated release tag `software/v0.0.1`.
2. Promotion of the accepted `software-0.0.1` implementation to `main`.
3. Push of the authorised release tag and resulting mainline commit(s) to `origin`.

This authorisation applies exclusively to the **qualified-accepted BL-0012 implementation** and its associated governance and evidence.

It does not authorise unrelated changes, additional implementation, deployment or modification of Architecture 1.1.41.

## 2. Accepted release

- **Software release:** `software-0.0.1`
- **Backlog:** BL-0012 revision `000.006`
- **Accepted implementation:** Candidate 008
- **Architecture baseline:** 1.1.41
- **Acceptance:** Qualified
- **Completed HCRL:** `enterprise-architecture/design/register/software-0.0.1/hcrl-software-0.0.1-001.complete.md`
- **Candidate 008 patch SHA-256:** `5ec1d278078a6e8c3a13608df4b087971bd232131662e2a8641f7337685af8b9`

## 3. Establish release state

Before performing any Git mutation:

1. Establish the current branch, HEAD, upstream and working-tree/index state.
2. Verify that the accepted BL-0012 commit has been created and pushed successfully.
3. Establish the exact commit representing the accepted Candidate 008 implementation and completed HCRL.
4. Confirm the release commit includes only the authorised change set.
5. Inspect the current `main` branch and its relationship to the release commit.
6. Check whether `software/v0.0.1` already exists locally or remotely.

Do not assume the previous commit/push assignment completed successfully merely because it was authorised.

If the accepted release identity or Git state is ambiguous, stop and report the discrepancy.

## 4. Create the release tag

Create an **annotated Git tag**:

`software/v0.0.1`

The tag must identify the exact qualified-accepted release commit.

Suggested annotation:

`Harmonia software-0.0.1 — Echo Logging Initial Implementation — qualified acceptance under software-0.0.1/001`

Verify that the tag resolves to the intended commit.

Do not replace, move or force-update an existing tag.

If the tag already exists, verify its target and annotation before deciding whether any action is required.

## 5. Promote to mainline

Promote the accepted release to `main` using the repository's established branch and release governance.

Requirements:

- Preserve existing mainline history.
- Include the exact accepted implementation and governance evidence.
- Exclude unrelated development-branch changes.
- Do not silently alter the accepted implementation.
- Do not rewrite history or force-push.
- Do not squash away required provenance where governance requires it.

Where a clean fast-forward is possible and permitted, prefer it.

Where a merge is required, use the established repository workflow and verify the resulting tree against the accepted release.

If promotion would incorporate unrelated changes or requires unestablished conflict resolution, stop for Solution Architect adjudication.

## 6. Verify the promoted release

After promotion:

1. Verify the `main` branch contains the accepted release commit.
2. Verify the accepted Echo implementation and completed HCRL are present.
3. Confirm no unrelated development changes were incorporated.
4. Confirm the release tag identifies the intended release.
5. Confirm Architecture 1.1.41 remains unchanged.
6. Verify the resulting Git state and applicable repository checks.

Preserve the qualified-acceptance obligations. Mainline promotion does not constitute production deployment approval.

## 7. Push

Push the authorised mainline promotion and annotated release tag to `origin).

Do not force-push.

If remote branch protection or repository policy requires a pull request, use the governed PR workflow rather than bypassing protection.

Report any required human approval instead of attempting to circumvent it.

## 8. Report

Return:

- Accepted release commit SHA.
- Annotated tag name and target.
- Mainline promotion method.
- Resulting `main` commit SHA.
- Push results.
- Confirmation of accepted source correspondence.
- Remaining working-tree changes.
- Any outstanding release or governance obligations.

## Restrictions

No additional software implementation, architecture modification, deployment, unrelated Git changes or force operations.

If a mandatory release gate cannot be satisfied, stop at that boundary and report the precise blocker.
