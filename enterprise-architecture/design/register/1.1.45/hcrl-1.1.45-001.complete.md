<!-- Copyright (c) 2026 Mark Hunter. SPDX-License-Identifier: GPL-3.0-or-later -->

| Decision Review | Subject | Solution Architect Disposition | Comment |
| --- | --- | --- | --- |
| [DR-1](#dr-1) | Formal software release and preservation | ACCEPT | Formal release establishes the boundary under the approved closure conditions. |
| [DR-2](#dr-2) | Pre-release corrections and independent verification | ACCEPT | Require active availability, exact attribution and independent verification. No mandatory archive of superseded engineering artefacts. |
| [DR-3](#dr-3) | Release evidence, formal provenance and scope | ACCEPT | Preserve release substantiation. A governance record alone creates no duty to retain the superseded artefacts it references. |
| [DR-4](#dr-4) | Bounded Minutiae | ACCEPT | Minutiae-Accepted: Yes · bounded mechanical verification and correspondence evidence. |

# HCRL · Software implementation and evidence preservation

**Complete · Architecture [1.1.44](../1.1.44/hcrl-1.1.44-001.complete.md) → 1.1.45 · iteration 001 · 19 December 2026**

The [Solution Architect's final direction](../../evidence/1.1.45/001/before/ai-agent-tasks/20261219T085150Z-governance-closure.md)
at 2026-12-19T08:51:50.268Z accepts the exact [revalidated result](../../evidence/1.1.45/001/after/revalidation/result.md)
and authorises application, allocation, publication and registration.
All four [prior dispositions][decision] stand. The [pending review](../../review/1.1.45/hcrl-1.1.45-001.pending.md)
preserves the original proposal, hold and revalidation history at SHA-256
`7fd6a960bc134d3a0fd7353fb2fed31e9cad2331872cca0d122b94a20612c1da`.

The [initial assignment][task] and [boundary confirmation][boundary] established
the separate review at 1.1.43. The hold ended after 1.1.44/001 completion.
The [revalidation instruction](../../evidence/1.1.45/001/before/ai-agent-tasks/20261219T084337Z-governance-revalidation.md)
and [actual predecessor checks](../../evidence/1.1.45/001/after/revalidation/checks.json)
established unchanged scope. Applied the [exact patch][patch] with SHA-256
`b2bd5405f67e8d629d86261e43126405da6fa8350209854294a7d109b19c6f1c`.
The [review][review] identifies the governing sources and affected obligations.

The revised rule applies to ongoing Kleio work from this closure. Junie's
Stage B requires a separate assignment. No implementation, evidence disposal,
software release or Git transition was authorised or performed.

<a id="dr-1"></a>
## DR-1 — Formal software release and preservation

Adopt formal release as software-X.Y.Z as the mandatory historical preservation
boundary for software implementations and associated engineering evidence.
Applied [Software Development Praxis §§2 and 8](../../../governance/software-development-praxis.md#software-preservation-boundary).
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

Replaced unconditional candidate retention in the Praxis, [AGENTS.md](../../../../AGENTS.md) and
[Test Identification Convention](../../../governance/test-identification.md) with active availability and exact attribution.
Superseded implementations, patches, intermediate results and engineering files
need no historical archive. Retain what is still needed for independent review,
recovery or an unresolved decision. Apply the same distinction on rejection
and abandonment. No cleanup is authorised by this review.

Require candidate identification, complete run attribution, independent checks,
integrated regression, integration and conformance evidence, disclosure of
failed or unperformed checks and attributable Solution Architect decisions.
Reassess and reverify changed work. Preserve criteria, test identities and
specific obligations, including K12 and K13. Per-run evidence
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

Applied the software clarification in [Architecture Change Provenance](../../../governance/architecture-change-provenance.md#software-engineering-material).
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
acceptance. The final acceptance above governs the resulting transition.

**Revalidation.** [Forward and reverse checks](../../evidence/1.1.45/001/after/revalidation/checks.json)
and [24 evidence-tool tests](../../evidence/1.1.45/001/after/revalidation/evidence-tests.txt)
passed. DR-1–3 remain consistent with the finalised 1.1.44 specifications.
No new preservation exception or waiver arose.

**Closure.** All four [result hashes](../../evidence/1.1.45/001/after/release-1.1.45/correspondence.json)
match the accepted candidate. Allocated one Architecture patch from 1.1.44.
Published [XML](../../archimate/published/1.1.45/Harmonia-Architecture.xml),
[reader](../../../documentation/continuum-manifest/published/1.1.45/continuum.html)
and [RAD](../../../documentation/continuum-rad/published/1.1.45/continuum-rad.pdf).
[Release checks](../../evidence/1.1.45/001/after/release-1.1.45/validation.json)
passed. XML changed only in its release property. No Continuum identity,
relationship, View, operational retention policy or software criterion changed.
See the [closure Report](../../evidence/1.1.45/001/after/ai-agent-reports/20261219T085403Z-governance-closure.md)
and [provenance check](../../evidence/1.1.45/001/after/release-1.1.45/iteration-check.json).

[decision]: ../../evidence/1.1.45/001/before/ai-agent-tasks/20261219T082818Z-governance-dispositions-and-hold.md
[task]: ../../evidence/1.1.45/001/before/ai-agent-tasks/20261219T082306Z-software-preservation-review.md
[boundary]: ../../evidence/1.1.45/001/before/ai-agent-tasks/20261219T082345Z-review-boundary-confirmation.md
[review]: ../../evidence/1.1.45/001/after/review.md
[patch]: ../../evidence/1.1.45/001/after/governance.patch
[mapping]: ../../evidence/1.1.45/001/after/correspondence.json
[checks]: ../../evidence/1.1.45/001/after/validation.json
[tests]: ../../evidence/1.1.45/001/after/evidence-tests.txt

[Review Report](../../evidence/1.1.45/001/after/ai-agent-reports/20261219T082705Z-software-preservation-review.md) · [Provenance check](../../evidence/1.1.45/001/after/iteration-check.json)

[Revalidation Report](../../evidence/1.1.45/001/after/ai-agent-reports/20261219T084737Z-governance-revalidation.md) · [Revalidation provenance check](../../evidence/1.1.45/001/after/revalidation/iteration-check.json)
