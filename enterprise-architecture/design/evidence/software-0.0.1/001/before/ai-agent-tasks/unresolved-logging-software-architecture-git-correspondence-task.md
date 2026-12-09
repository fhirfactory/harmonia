<!-- Copyright (c) 2026 Mark Hunter. SPDX-License-Identifier: GPL-3.0-or-later -->

# Task — Reconcile Logging software review references and Architecture correspondence

Task-Issued-At: UNRESOLVED

The operative instruction is available. Its attributable instruction-entry
time and UTC filename prefix are unresolved.

**Target** · [Pending software-0.0.1/001][software]. Starting HEAD
`131240d49d6782917bb6b639db694c255d66b1d9`. The [reviewed pending HCRL
predecessor][prior] has SHA-256
`5662a9beec85a2421b85c3ed2c476a34da8280d4713b2f5881b070972b359f5b`.
The accepted Architecture is [1.1.41][architecture]. The pre-existing
index addition and distinct working copy of BL-0012 000.002 are both
outside the proposed commits.

## Operative instruction

```markdown
The proposed two-commit structure is supported:

- Commit 1: Architecture 1.1.41 — exact 57-file scope.
- Commit 2: Logging software preparation — the four pending software documents and any strictly necessary supporting evidence.

Before execution, resolve the two reported qualifications.

**1. Remaining software references**

Review the 14 unresolved links in `remaining-software-links.tsv`.

Classify each as:

- A reviewed predecessor requiring preservation.
- Existing Task, Report or other governance evidence requiring inclusion.
- A genuinely missing dependency.
- An incorrect reference requiring administrative correction.

Propose the minimum correction needed to produce a coherent clean checkout.

Do not fabricate missing evidence or recreate historical material from assumptions.

Preserve all reviewed predecessors and original provenance.

Do not broaden the activity into further architecture or implementation work.

**2. Software HCRL Architecture correspondence**

Preserve Architecture 1.1.40 as the actual originating review basis.

Add the minimum necessary correspondence identifying Architecture 1.1.41 as the subsequently accepted Logging architecture, including its completed HCRL.

Do not retrospectively change the original review history or imply that the pending software specifications have been accepted.

**3. Git preparation**

Retain the exact 57-file Architecture commit scope.

Prepare a revised software preparation commit manifest containing the four software documents and only the additional files required by the preceding review.

Preserve the pre-existing staged BL-0012 revision 000.002 and its separate working copy.

Verify the proposed combined result using a clean-checkout projection, including internal Markdown references and exact candidate correspondence.

Report any remaining unresolved dependencies explicitly.

**Do not stage, commit, merge, tag or push.**

Return the final manifests, verification results and execution sequence for Solution Architect authorisation.
```

[software]: ../../../../../review/software-0.0.1/hcrl-software-0.0.1-001.pending.md
[prior]: ../hcrl-software-0.0.1-001-before-accepted-architecture-correspondence.patch
[architecture]: ../../../../../register/1.1.41/hcrl-1.1.41-001.complete.md
