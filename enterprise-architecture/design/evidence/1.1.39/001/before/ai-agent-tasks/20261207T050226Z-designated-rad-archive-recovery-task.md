Task-Issued-At: 2026-12-07T05:02:26.330Z

Event source: system-stamped user instruction entering Codex session 01a24d7e-6b17-7b02-ba67-f4b71121f499, rollout line 4630

<!-- Copyright (c) 2026 Mark Hunter. SPDX-License-Identifier: GPL-3.0-or-later -->

# Designated RAD archive recovery and reader inspection Task

Follow-up verification of [completed Architecture 1.1.39/001 DR-4](../../../../../register/1.1.39/hcrl-1.1.39-001.complete.md#dr-4).
Record the archive designation and verified result within this evidence boundary.

## Operative instruction

The Solution Architect has copied the historical RAD Git bundle to:

`~/Development/code/archives/harmonia/harmonia-rad-history-1.1.39.bundle`

Use this as the designated archive location.

Please:

1. Verify the bundle's integrity and compare its SHA-256 against the previously verified recovery bundle.
2. Independently restore the archive from this location and confirm the existing historical preservation checks.
3. Update the maintained history index and recovery evidence with the verified archive location.
4. Complete the outstanding structural inspection of the generated HTML and LaTeX readers.
5. Report any remaining requirements preventing physical retirement of `docs/markdown/`.

The archive directory is outside the active Harmonia repository. Do not modify the bundle.

Do not delete or relocate `docs/markdown/`, stage, commit, push, switch branches or modify Junie's Themis implementation.

Report the verification results and retirement readiness.
