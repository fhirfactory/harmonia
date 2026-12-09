Task-Issued-At: 2026-12-04T00:23:18.054Z

Event source: Codex system rollout 01a23e6e-e291-7302-a2c0-38c2c9cc4aac, user response_item carrying the operative instruction

<!-- Copyright (c) 2026 Mark Hunter. SPDX-License-Identifier: GPL-3.0-or-later -->

# Task — Reconstruct the 1.1.28 candidate against committed 1.1.27

Codex, Architecture candidate preparation for [HCRL 1.1.28/001](../../../../../review/1.1.28/hcrl-1.1.28-001.pending.md). Entry HEAD is `b9f93574f73d0758f56917a648de3e8c0c51ad0e` on `feature/BL-0010-Themis-Policy-Repository-Framework` with a clean worktree. The registered [1.1.27/002](../../../../../register/1.1.27/hcrl-1.1.27-002.complete.md) and the approved DR-8/DR-9 patches establish the review inputs.

## Operative instruction

```text
# Codex Task — Architecture 1.1.28/001

## Objective

Prepare the previously reviewed Topic/TopicMask Architecture Continuum candidate for incorporation as **Architecture 1.1.28**.

Do not reopen accepted architectural decisions.

## Required work

1. Verify that Architecture 1.1.27/002 is complete and that the committed 1.1.27 state provides the correct predecessor.

2. Review HCRL 1.1.28/001, its existing Solution Architect dispositions, approved patches and validation evidence.

3. Confirm that the two-path retained-input correction was incorporated in 1.1.27. **Do not reapply it.**

4. Reconstruct the 1.1.28 candidate against the actual committed 1.1.27 predecessor.

5. Verify preservation of existing architectural identities, relationships, Views and navigation.

6. Apply the established Archi round-trip equivalence rules. Report only previously uncharacterised differences.

7. Run the applicable canonical, Exchange, documentation and release-integrity checks.

8. Prepare proposed HCRL closure dispositions and the exact incorporation actions.

## Constraints

- No new architectural design or scope expansion.
- No changes to accepted Topic/TopicMask semantics.
- Preserve historical evidence and recorded qualifications.
- No release increment or baseline advancement.
- No HCRL closure.
- **No Git commit, push or merge without explicit authorisation.**

## Deliverables

Return the reconstructed candidate, validation results, proposed closure dispositions and any genuine blockers.

Stop at Solution Architect review.
```
