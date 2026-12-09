<!-- Copyright (c) 2026 Mark Hunter. SPDX-License-Identifier: GPL-3.0-or-later -->

| Decision Review | Subject | Solution Architect Disposition | Comment |
| --- | --- | --- | --- |
| [DR-1](#dr-1) | Historical index, independent recovery and replay | ACCEPTED | Historical source editions, independent recovery evidence and representative replay accepted. |
| [DR-2](#dr-2) | Maintained navigation and provenance continuity | ACCEPTED | Reference remediation and preservation of original provenance accepted. |
| [DR-3](#dr-3) | Current operational independence | ACCEPTED WITH LIMITATIONS | The accepted 1.1.38 publication comparison set is unavailable. The pre-existing Technology narrative test failure remains recorded. |
| [DR-4](#dr-4) | Durable recovery and removal readiness | ACCEPTED WITH QUALIFICATIONS | Preparation and readiness assessment accepted. Durable recovery, intended-reader access, structural reader review and separate removal authorisation remain outstanding. |

# HCRL 1.1.39 / 001 — Legacy RAD retirement execution preparation

**COMPLETE — Solution Architect acceptance of retirement preparation recorded.**

[Architecture 1.1.38][predecessor] is the immediate accepted predecessor.
The review candidate originated at HEAD `d7e0a14f6901585bb2ef06a672dec329792ee8c9` on
`feature/BL-0010-Themis-Policy-Repository-Framework`. The [pending HCRL][pending], [Task][task] and
[Report][report] retain the exact review input and execution evidence.

**Solution Architect disposition**, 2026-12-07T04:08:20.593Z. Source: system-stamped
user instruction entering Codex session 01a24d7e-6b17-7b02-ba67-f4b71121f499, rollout line 4576.

> Accept DR-1 and DR-2 for Architecture `1.1.39/001`.
>
> Accept DR-3 with its recorded verification limitations: the unavailable accepted 1.1.38 publication comparison set and the pre-existing Technology narrative test failure.
>
> Accept DR-4 with qualifications. The retirement preparation and readiness assessment are accepted, but durable recovery, intended-reader access, structural reader review and separate removal authorisation remain outstanding.
>
> Complete the HCRL and advance the accepted working-tree Architecture baseline to `1.1.39`, with `1.1.38` as predecessor.
>
> Preserve the verified recovery evidence, history index, reference remediation and historical provenance.
>
> Do not delete or relocate `docs/markdown/`.
>
> Do not stage, commit, push, switch branches, reset or modify Junie's concurrent Themis implementation.
>
> Report the completed HCRL, verification results and Git status.

**Application and verification.** The [release authority][release] records 1.1.39
with predecessor 1.1.38 after one expected-current patch increment. Closure
rechecked the 179 legacy files against their original bytes, the verified bundle
digest and Git bundle integrity, representative historical replay, the scoped
candidate and Task/Report provenance. Canonical, offline schema, containment,
Exchange reference and current-link checks passed in the legacy-free stage.
The isolated 1.1.39 Exchange differs from the reviewed preparation Exchange
only at the Architecture release annotation. Its SHA-256 is
`03861605ca6dac3cde5e7e2f8cd1a80507472f6580bc9184a4962c42c0338282`. The accepted verification
limitations remain under DR-3. No reader publication is accepted through this
closure. The Solution Architect retains the structural reader review as an
outstanding prerequisite under DR-4. Original historical records, the pending
software HCRL and concurrent software work are outside the closure write set.
Branch, HEAD and staging retain their entry state.

<a id="dr-1"></a>
## DR-1 — Historical index, independent recovery and replay

Git remains the authoritative historical source. The [history index][history]
records the exact browsing revision and separately identifies evidence editions,
original paths, selectors and recovery instructions. A complete-history Git
bundle from `d7e0a14f6901585bb2ef06a672dec329792ee8c9` recovered independently in
a fresh bare repository. Verification covered all 179 tracked files, 212 pin
records, 855 section or whole-carrier digests, both gzip digests, 68 edition tree
references and 55 supporting files. Representative replay invoked the original source accessor
in the recovered historical layout. The Solution Architect accepted the scoped
preservation and replay evidence. [Recovery receipt][receipt]

<a id="dr-2"></a>
## DR-2 — Maintained navigation and provenance continuity

The [reference actions][references] were applied to 328 maintained occurrences.
Current references resolve to maintained successors. Historical routes resolve
to commit-pinned source and section lines, with representative authenticated
hosted access and comprehensive offline verification against recovered bytes.
The canonical records changed only at four body hyperlinks. Historic HCRL,
evidence, source-pin and frozen publication bytes retain their original standing.
The Solution Architect accepted the reference remediation and provenance
continuity. Structural reader review remains outstanding under DR-4. [Reader evidence][reader]

<a id="dr-3"></a>
## DR-3 — Current operational independence

In disposable isolation with maintained OpenSpec and retained evidence, current
canonical, offline Exchange, reader and link tooling ran without the legacy
tree or a Git archive mount. The exact Exchange comparison with accepted 1.1.38
preserves model organisation, identities, relationships and Views. Its two
documentation deltas are the four in-scope hyperlink changes. Reader artifact
checks compare repeated generation of the candidate. An approved durable
1.1.38 publication set is unavailable for a frozen-byte comparison. The
Technology narrative assertion fails independently against the accepted
baseline. The Solution Architect accepted the operational-independence result
with both limits retained in the [verification evidence][isolation].

<a id="dr-4"></a>
## DR-4 — Durable recovery and removal readiness

The verified bundle is in temporary local storage. Confirm an approved durable
mirror or bundle location, retention owner and reader access, then demonstrate
independent retrieval from that venue. The [readiness record][readiness]
identifies the exact removal set and pre- and post-removal verification.
The Solution Architect accepted the preparation and readiness assessment with
durable recovery, intended-reader access, structural reader review and separate
physical removal authorisation explicitly outstanding. The legacy directory
and source editions remain intact.

[task]: ../../evidence/1.1.39/001/before/ai-agent-tasks/20261207T035107Z-rad-retirement-preparation-task.md
[report]: ../../evidence/1.1.39/001/after/ai-agent-reports/20261207T040315Z-rad-retirement-preparation-report.md
[history]: ../../legacy-rad-history.md
[receipt]: ../../evidence/1.1.39/001/after/recovery-receipt.json
[references]: ../../evidence/1.1.39/001/after/reference-remediation.tsv
[reader]: ../../evidence/1.1.39/001/after/reader-links.json
[isolation]: ../../evidence/1.1.39/001/after/isolation-verification.json
[readiness]: ../../evidence/1.1.39/001/after/retirement-readiness.md

[pending]: ../../review/1.1.39/hcrl-1.1.39-001.pending.md
[predecessor]: ../1.1.38/hcrl-1.1.38-001.complete.md
[release]: ../../../../architecture-release.json
