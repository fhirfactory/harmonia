<!-- Copyright (c) 2026 Mark Hunter. SPDX-License-Identifier: GPL-3.0-or-later -->

| Decision Review | Subject | Solution Architect Disposition | Comment |
| --- | --- | --- | --- |
| [DR-1](#dr-1) | Historical source and replay preservation | ACCEPTED | Exact source preservation and established replay scope approved. |
| [DR-2](#dr-2) | Maintained references and current-operation independence | ACCEPTED | Reference approach and stated verification qualifications approved. |
| [DR-3](#dr-3) | Recommended retirement mechanism and gates | ACCEPTED WITH QUALIFICATIONS | Git history, maintained index and established replay scope approved. Execution arrangements require separate preparation. |

# HCRL 1.1.38 / 001 — Historical RAD retirement proposal

**COMPLETE — Solution Architect acceptance of the retirement approach recorded.**

[Architecture 1.1.37][baseline] is the immediate predecessor. The
reviewed assessment originated at HEAD `d7e0a14f6901585bb2ef06a672dec329792ee8c9`
on `feature/BL-0010-Themis-Policy-Repository-Framework`. The [Task][task], [pending HCRL][pending]
and [Report][report] retain the exact proposal and its evidence.

**Solution Architect disposition**, 2026-12-07T03:47:13.676Z. Source: system-stamped
user instruction entering Codex session 01a24d7e-6b17-7b02-ba67-f4b71121f499, rollout line 3920.

> Accept DR-1 and DR-2 for Architecture `1.1.38/001` as proposed.
>
> Accept DR-3 with the following qualifications:
>
> 1. Retain Git history as the authoritative historical source.
> 2. Establish a maintained history index identifying exact revisions, original paths, source editions and recovery information.
> 3. Use an existing independently recoverable repository mirror or verified Git bundle where suitable. Do not introduce a new archival service without a demonstrated requirement.
> 4. Use commit-pinned historical browsing links where accessible, preserving original provenance.
> 5. Preserve historical replay capability within its established scope. Do not impose wholesale modernisation of obsolete tooling.
> 6. Determine exact storage, retention and reader-access arrangements during the subsequent execution preparation.
>
> Complete the HCRL and record Architecture `1.1.38` as the accepted working-tree baseline, with `1.1.37` as predecessor.
>
> This acceptance approves the retirement approach and its preservation requirements. It does not authorise physical deletion, relocation or archival execution.
>
> Preserve all historical source material and Junie's concurrent implementation.
>
> Do not stage, commit, push, switch branches or reset.
>
> Report the completed HCRL, validation results and Git status.

**Application and verification.** The [release authority][release] records
1.1.38 with predecessor 1.1.37 after one expected-current patch increment.
Closure reverified the original 179 source bytes, 212 pin paths and 855
historical section/whole-carrier digests, including the gzip evidence.
The accepted offline Exchange passed canonical, schema, containment and
reference checks and differs from the accepted 1.1.37 Exchange only in its
release annotation. Current links, governed Task/Report evidence and
`git diff --check` passed. The [assessment Report][report] preserves the
OpenSpec fixture failure and broad-suite timeout, the passing focused
no-legacy test, and the absence of a durable 1.1.37 comparison publication.
Publications and the twelve reviewed evidence/proposal files retain their
prior bytes. No live Archi import or publication was performed. The working
tree contains the release allocation and completed record. Branch, HEAD,
index and software acceptance retain their existing state. Junie's
implementation was outside the write set.

<a id="dr-1"></a>
## DR-1 — Historical preservation and replay

**Accepted disposition.** Preserve exact editions using source revisions,
logical paths, range selectors and reviewed representation correspondence.
The [preservation inventory][inventory] accounts for 179 current source files,
212 canonical/corpus pin records, original revisions and the gzip specimen.
The [replay assessment][replay] separates actual current inputs from historical
programs, exact fixtures and any separately required originating replay.
Preserve historical HCRLs, evidence and publication bytes. Preserve all
qualified decisions and tombstones. No architecture reconciliation is reopened.

<a id="dr-2"></a>
## DR-2 — Active references and operations

**Accepted disposition.** Use the [reference actions][actions] during later authorised execution for maintained
navigation and render historical reader routes separately from authority.
Current EA generation and validation do not need legacy source-file reads
when their maintained inputs are present. Reader access and historical replay
depend on exact preservation and corrected history links. Keep OpenSpec and
retained EA evidence inputs. The general independence harness has a fixture
omission affecting OpenSpec targets and 1.1.37 lacks a durable publication
comparison set. [Report][report] records verification and its limits.

<a id="dr-3"></a>
## DR-3 — Recommended mechanism and readiness

**Accepted with qualifications.** The [retirement approach][proposal] is approved
for subsequent execution preparation under these conditions:

1. Git history remains the authoritative historical source.
2. Establish a maintained history index identifying exact revisions, original
   paths, source editions and recovery information.
3. Use an existing independently recoverable repository mirror or verified Git
   bundle where suitable. A new archival service requires a demonstrated need.
4. Use commit-pinned historical browse links where accessible, preserving the
   original provenance and its exact selectors.
5. Preserve historical replay within its established scope. Wholesale
   modernisation of obsolete tooling is excluded.
6. Determine exact storage, retention and reader-access arrangements during
   subsequent execution preparation.

This approves the approach and preservation requirements. The legacy source
tree and existing citations remain in place. Physical deletion, relocation,
archival execution, software acceptance and Git changes require separate
authorisation. Existing historical dependencies and the retirement verification
gates remain applicable in their recorded scope.

[baseline]: ../../register/1.1.37/hcrl-1.1.37-001.complete.md
[task]: ../../evidence/1.1.38/001/before/ai-agent-tasks/20261207T033353Z-rad-retirement-assessment-task.md
[inventory]: ../../evidence/1.1.38/001/after/legacy-source-inventory.tsv
[replay]: ../../evidence/1.1.38/001/after/replay-dependencies.md
[actions]: ../../evidence/1.1.38/001/after/later-reference-actions.md
[proposal]: ../../evidence/1.1.38/001/after/retirement-proposal.md
[report]: ../../evidence/1.1.38/001/after/ai-agent-reports/20261207T034345Z-rad-retirement-assessment-report.md

[pending]: ../../review/1.1.38/hcrl-1.1.38-001.pending.md
[release]: ../../../../architecture-release.json
