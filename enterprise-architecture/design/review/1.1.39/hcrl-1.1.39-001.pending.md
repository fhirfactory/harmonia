<!-- Copyright (c) 2026 Mark Hunter. SPDX-License-Identifier: GPL-3.0-or-later -->

| Decision Review | Subject | Solution Architect Disposition | Comment |
| --- | --- | --- | --- |
| [DR-1](#dr-1) | Historical index, independent recovery and replay | Pending | Review the source editions, independently restored inputs and replay scope. |
| [DR-2](#dr-2) | Maintained navigation and provenance continuity | Pending | Review the routes and representative HTML and LaTeX reader structure. |
| [DR-3](#dr-3) | Current operational independence | Pending | Review the isolated results and publication-comparison qualification. |
| [DR-4](#dr-4) | Durable recovery and removal readiness | Pending | Specify the durable venue, retention owner, reader access and verification arrangements. |

# HCRL 1.1.39 / 001 — Legacy RAD retirement execution preparation

**PENDING — Provisional review locator.** The accepted working-tree baseline is
[Architecture 1.1.38](../../register/1.1.38/hcrl-1.1.38-001.complete.md).
The [Task][task] and [Report][report] record the exact preparation scope and
application evidence. Physical removal remains separately authorised.

<a id="dr-1"></a>
## DR-1 — Historical index, independent recovery and replay

Git remains the authoritative historical source. The [history index][history]
records the exact browsing revision and separately identifies evidence editions,
original paths, selectors and recovery instructions. A complete-history Git
bundle from `d7e0a14f6901585bb2ef06a672dec329792ee8c9` recovered independently in
a fresh bare repository. Verification covered all 179 tracked files, 212 pin
records, 855 section or whole-carrier digests, both gzip digests, 68 edition tree
references and 55 supporting files. Representative replay invoked the original source accessor
in the recovered historical layout. Confirm the scoped proof of preservation
and replay. [Recovery receipt][receipt]

<a id="dr-2"></a>
## DR-2 — Maintained navigation and provenance continuity

The [reference actions][references] were applied to 328 maintained occurrences.
Current references resolve to maintained successors. Historical routes resolve
to commit-pinned source and section lines, with representative authenticated
hosted access and comprehensive offline verification against recovered bytes.
The canonical records changed only at four body hyperlinks. Historic HCRL,
evidence, source-pin and frozen publication bytes retain their original standing.
Review the exact navigation changes and representative reader structure under
the applicable Architecture Review Praxis. [Reader evidence][reader]

<a id="dr-3"></a>
## DR-3 — Current operational independence

In disposable isolation with maintained OpenSpec and retained evidence, current
canonical, offline Exchange, reader and link tooling ran without the legacy
tree or a Git archive mount. The exact Exchange comparison with accepted 1.1.38
preserves model organisation, identities, relationships and Views. Its two
documentation deltas are the four in-scope hyperlink changes. Reader artifact
checks compare repeated generation of the candidate. An approved durable
1.1.38 publication set is unavailable for a frozen-byte comparison. One narrative test assertion about an empty
Technology part also fails against the accepted baseline.
Review the [verification evidence][isolation] with its stated limits.

<a id="dr-4"></a>
## DR-4 — Durable recovery and removal readiness

The verified bundle is in temporary local storage. Confirm an approved durable
mirror or bundle location, retention owner and reader access, then demonstrate
independent retrieval from that venue. The [readiness record][readiness]
identifies the exact removal set and pre- and post-removal verification.
Preparation supplies evidence for review. A subsequent removal requires its
own explicit authority.

[task]: ../../evidence/1.1.39/001/before/ai-agent-tasks/20261207T035107Z-rad-retirement-preparation-task.md
[report]: ../../evidence/1.1.39/001/after/ai-agent-reports/20261207T040315Z-rad-retirement-preparation-report.md
[history]: ../../legacy-rad-history.md
[receipt]: ../../evidence/1.1.39/001/after/recovery-receipt.json
[references]: ../../evidence/1.1.39/001/after/reference-remediation.tsv
[reader]: ../../evidence/1.1.39/001/after/reader-links.json
[isolation]: ../../evidence/1.1.39/001/after/isolation-verification.json
[readiness]: ../../evidence/1.1.39/001/after/retirement-readiness.md
