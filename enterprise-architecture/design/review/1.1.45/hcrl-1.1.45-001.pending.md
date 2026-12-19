<!-- Copyright (c) 2026 Mark Hunter. SPDX-License-Identifier: GPL-3.0-or-later -->

| Decision Review | Subject | Solution Architect Disposition | Comment |
| --- | --- | --- | --- |
| [DR-1](#dr-1) | Formal software release and preservation | ACCEPT | Formal release establishes the boundary under the proposed closure conditions. |
| [DR-2](#dr-2) | Pre-release corrections and independent verification | ACCEPT | Require active availability, exact attribution and independent verification. No mandatory archive of superseded engineering artefacts. |
| [DR-3](#dr-3) | Release evidence, formal provenance and scope | ACCEPT | Preserve release substantiation. A governance record alone creates no duty to retain the superseded artefacts it references. |
| [DR-4](#dr-4) | Bounded Minutiae | ACCEPT | Minutiae-Accepted: Yes · bounded mechanical verification and correspondence evidence. |

# HCRL · Software implementation and evidence preservation

**Pending · prospective Architecture 1.1.45/001 · review only**

The Solution Architect [requested a separate review][task] and
[confirmed this prospective boundary][boundary]. Architecture 1.1.43 was current at review entry
at HEAD 7aa6808758c71f74383a5aed5e46ce344b3ba990. Recheck the actual accepted
predecessor and resulting release mapping before incorporation. This review
leaves 1.1.44/001 independent and unchanged.

Review the [four-file governance patch][patch] with the [impact analysis][review].
Patch SHA-256 is `b2bd5405f67e8d629d86261e43126405da6fa8350209854294a7d109b19c6f1c`.
The Solution Architect [accepted DR-1 through DR-4][decision] on 2026-12-19T08:28:18.309Z.
The [reviewed version](../../evidence/1.1.45/001/before/reviewed-hcrl.md.txt)
precedes these dispositions. The HCRL remains pending.

**Original hold instruction.** Wait for Architecture 1.1.44/001 to complete.
Then establish the actual accepted predecessor and revalidate the amendments
against it before presenting the exact incorporated result for Solution Architect
confirmation. No incorporation, final confirmation, allocation, publication or
Git transition has occurred.

**Revalidation after 1.1.44 completion.** The [subsequent instruction](../../evidence/1.1.45/001/before/ai-agent-tasks/20261219T084337Z-governance-revalidation.md)
authorises revalidation against the [actual predecessor](../../register/1.1.44/hcrl-1.1.44-001.complete.md).
The predecessor condition is met. The [exact isolated result](../../evidence/1.1.45/001/after/revalidation/result.md)
matches all four previously reviewed result hashes. The dispositions stand.
Application and release remain pending separate exact-result confirmation and authority.

**Further direction from the Solution Architect**

> Record these dispositions and hold incorporation until Architecture 1.1.44/001 is completed.
>
> Revalidate the governance amendments against the actual accepted predecessor before presenting the exact incorporation result for Solution Architect confirmation.
>
> No release allocation, publication or Git mutation is authorised at this point.

<a id="dr-1"></a>
## DR-1 — Formal software release and preservation

Adopt formal release as software-X.Y.Z as the mandatory historical preservation
boundary for software implementations and associated engineering evidence.
Confirm the proposed application of Software Development Praxis §§2 and 8.
Require the completed software HCRL, accepted implementation commit, verified
immutable software/vX.Y.Z tag and applicable closure correspondence. Submission,
iteration advancement and incremental acceptance do not trigger archiving.
Keep exact inputs available for outstanding closure actions until resolved.
This changes the retention obligation for software only.

**[Solution Architect disposition][decision] · ACCEPT**

> Formal software release constitutes the mandatory historical preservation boundary for software implementations and associated engineering evidence.
>
> Candidate submission, iteration advancement and incremental acceptance do not establish preservation boundaries.
>
> Accept the proposed formal release conditions.

<a id="dr-2"></a>
## DR-2 — Pre-release corrections and independent verification

Replace unconditional candidate retention in the Praxis, AGENTS.md and
Test Identification Convention with active availability and exact attribution.
Superseded implementations, patches, intermediate results and engineering files
need no historical archive. Retain what is still needed for independent review,
recovery or an unresolved decision. Apply the same distinction on rejection
and abandonment. No cleanup is authorised by this review.

Require candidate identification, complete run attribution, independent checks,
integrated regression, integration and conformance evidence, disclosure of
failed or unperformed checks and attributable Solution Architect decisions.
Reassess and reverify changed work. Preserve criteria, test identities and
specific obligations, including K12 and K13. Confirm that per-run evidence
instructions govern capture and availability under the proposed duration rule.

**[Solution Architect disposition][decision] · ACCEPT**

> Accept active availability and exact attribution in place of mandatory historical retention of pre-release engineering artefacts.
>
> Superseded candidate implementations, patches, intermediate test results and associated engineering evidence need not be preserved.
>
> Preserve independent verification, acceptance criteria and applicable verification obligations without imposing unnecessary historical retention.

<a id="dr-3"></a>
## DR-3 — Release evidence, formal provenance and scope

Require retrievable evidence against the formal release for every claim used
to substantiate it, including relevant earlier observations, independent
verification, limitations and accepted exceptions. Verify exact applicability
and source correspondence before closure. Missing proof prevents unsupported
acceptance. No duplication of originating evidence is required.

Confirm the software clarification in Architecture Change Provenance.
Retain formal Tasks and Reports, decision history and material findings under
their existing rules. Preserve architectural evidence, independent verification,
Solution Architect authority, prior releases and active recovery duties.
Apply prospectively without rewriting earlier decisions, authorising disposal
or changing operational information retention.

**[Solution Architect disposition][decision] · ACCEPT**

> Accept retention of evidence relied upon to substantiate the formal software release.
>
> Formal governance provenance remains distinct from engineering artefact preservation. Retention of a formal Task, Report or decision does not establish an obligation to preserve the superseded implementation or engineering evidence to which it refers.
>
> Preserve existing architectural governance and previously released software baselines.

<a id="dr-4"></a>
## DR-4 — Bounded Minutiae

**[Solution Architect disposition][decision] · ACCEPT**

Minutiae-Accepted: Yes

Comment: Accept the bounded mechanical verification and correspondence evidence.

Only [source fingerprints][mapping], links and [mechanical verification][checks]
are grouped. The proposed patch reproduced all four files from HEAD and
reversed exactly in isolation. Four new anchor references resolved. All
[24 evidence-tool tests][tests] passed. These checks supply no semantic
acceptance. Actual incorporation, release checks and exact-result confirmation
remain outstanding.

**Revalidation.** [Forward and reverse checks](../../evidence/1.1.45/001/after/revalidation/checks.json)
and [24 evidence-tool tests](../../evidence/1.1.45/001/after/revalidation/evidence-tests.txt)
passed. DR-1–3 remain consistent with the finalised 1.1.44 specifications.
No new preservation exception or waiver arose.

[decision]: ../../evidence/1.1.45/001/before/ai-agent-tasks/20261219T082818Z-governance-dispositions-and-hold.md
[task]: ../../evidence/1.1.45/001/before/ai-agent-tasks/20261219T082306Z-software-preservation-review.md
[boundary]: ../../evidence/1.1.45/001/before/ai-agent-tasks/20261219T082345Z-review-boundary-confirmation.md
[review]: ../../evidence/1.1.45/001/after/review.md
[patch]: ../../evidence/1.1.45/001/after/governance.patch
[mapping]: ../../evidence/1.1.45/001/after/correspondence.json
[checks]: ../../evidence/1.1.45/001/after/validation.json
[tests]: ../../evidence/1.1.45/001/after/evidence-tests.txt

[Review Report](../../evidence/1.1.45/001/after/ai-agent-reports/20261219T082705Z-software-preservation-review.md) · [Provenance check](../../evidence/1.1.45/001/after/iteration-check.json)

[Revalidation Report](../../evidence/1.1.45/001/after/ai-agent-reports/20261219T084737Z-governance-revalidation.md) · [Current provenance check](../../evidence/1.1.45/001/after/revalidation/iteration-check.json)
