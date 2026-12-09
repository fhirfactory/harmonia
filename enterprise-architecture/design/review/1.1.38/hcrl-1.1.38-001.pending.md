<!-- Copyright (c) 2026 Mark Hunter. SPDX-License-Identifier: GPL-3.0-or-later -->

| Decision Review | Subject | Solution Architect Disposition | Comment |
| --- | --- | --- | --- |
| [DR-1](#dr-1) | Historical source and replay preservation | Pending | Review exact source, edition, range and replay preservation. |
| [DR-2](#dr-2) | Maintained references and current-operation independence | Pending | Review navigation work and isolation evidence. |
| [DR-3](#dr-3) | Recommended retirement mechanism and gates | Pending | Decide archival venue, recovery and later execution scope. |

# HCRL 1.1.38 / 001 — Historical RAD retirement proposal

**Pending assessment review.** The accepted baseline is [Architecture
1.1.37][baseline], predecessor 1.1.36, at
`d7e0a14f6901585bb2ef06a672dec329792ee8c9`. [Task][task] authorises
preparing a proposal. The locator allocates no release and the assessment
changes no normative source.

<a id="dr-1"></a>
## DR-1 — Historical preservation and replay

**Proposed disposition.** Preserve exact editions using source revisions,
logical paths, range selectors and reviewed representation correspondence.
The [preservation inventory][inventory] accounts for 179 current source files,
212 canonical/corpus pin records, original revisions and the gzip specimen.
The [replay assessment][replay] separates actual current inputs from historical
programs, exact fixtures and any separately required originating replay.
Preserve historical HCRLs, evidence and publication bytes. Preserve all
qualified decisions and tombstones. No architecture reconciliation is reopened.

<a id="dr-2"></a>
## DR-2 — Active references and operations

**Proposed disposition.** Use the [reference actions][actions] for maintained
navigation and render historical reader routes separately from authority.
Current EA generation and validation do not need legacy source-file reads
when their maintained inputs are present. Reader access and historical replay
depend on exact preservation and corrected history links. Keep OpenSpec and
retained EA evidence inputs. The general independence harness has a fixture
omission affecting OpenSpec targets and 1.1.37 lacks a durable publication
comparison set. [Report][report] records verification and its limits.

<a id="dr-3"></a>
## DR-3 — Recommended mechanism and readiness

**Proposed disposition.** Approve the [combined approach][proposal] for separate
execution planning, using retained Git history, a maintained archive index and
an independently verified recovery copy. Determine storage venue, audience,
replay set and release-appropriate verification under that execution.
The legacy tree stays in place. Acceptance of this proposal would supply
neither directory removal nor Git change authority. The existing accepted
baseline, concurrent software and software acceptance are outside the write set.

[baseline]: ../../register/1.1.37/hcrl-1.1.37-001.complete.md
[task]: ../../evidence/1.1.38/001/before/ai-agent-tasks/20261207T033353Z-rad-retirement-assessment-task.md
[inventory]: ../../evidence/1.1.38/001/after/legacy-source-inventory.tsv
[replay]: ../../evidence/1.1.38/001/after/replay-dependencies.md
[actions]: ../../evidence/1.1.38/001/after/later-reference-actions.md
[proposal]: ../../evidence/1.1.38/001/after/retirement-proposal.md
[report]: ../../evidence/1.1.38/001/after/ai-agent-reports/20261207T034345Z-rad-retirement-assessment-report.md
