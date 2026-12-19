Report-Produced-At: 2026-12-17T06:39:30.963260Z

Event source: architecture_review_evidence.emit_record system UTC clock immediately after completed initial Report emission; field/filename synchronization is provenance maintenance.

<!-- Copyright (c) 2026 Mark Hunter. SPDX-License-Identifier: GPL-3.0-or-later -->

# Architecture 1.1.43 closure report — BL-0015 Kleio

**Architecture 1.1.42 → 1.1.43 · HCRL 001 · 17 December 2026**

Mark Hunter, Solution Architect, [accepted the exact candidate and authorised closure](../../before/ai-agent-tasks/20261217T062630Z-bl-0015-architecture-closure.md).
Codex applied the single expected-current increment, published the architecture
and verified the result. The [completed HCRL](../../../../../register/1.1.43/hcrl-1.1.43-001.complete.md)
records the decisions, qualifications and deferred observation.
[BL-0015 revision 000.001](../../../../../../backlog/BacklogItem-0015-Kleio-Initial-Implementation.v000.001.md)
now identifies the accepted architecture. Software implementation remains unassigned.

## What was released

| Artefact | Verification |
| --- | --- |
| [Accepted patch](../architecture-candidate/candidate.patch) | SHA-256 `49d8a9c36673d42f46a7f512c07de06bad8558996c466b368bc9c249cd435f4c` |
| [Published Open Exchange](../../../../../archimate/published/1.1.43/Harmonia-Architecture.xml) and [reader copy](../../../../../../documentation/continuum-manifest/published/1.1.43/Harmonia-Architecture.xml) | Identical SHA-256 `453439d7a6abb4499099d53afab379e11353b2e6fb05b06deaa740a437ab9905` |
| [Continuum reader](../../../../../../documentation/continuum-manifest/published/1.1.43/continuum.html) and [catalogue](../../../../../../documentation/continuum-manifest/published/1.1.43/README.md) | Deterministic regeneration and browser DOM contract passed. |
| [Narrative PDF](../../../../../../documentation/continuum-rad/published/1.1.43/continuum-rad.pdf) and [LaTeX source](../../../../../../documentation/continuum-rad/published/1.1.43/continuum-rad.tex) | 2,114 pages. Verified release and predecessor. Sampled PDF pages 1,640, 1,661–1,662 and 1,695. The 32 overfull box warnings remain in existing material. No missing characters or unresolved references were reported. |

All 53 entries of the [candidate inventory](../architecture-candidate/SHA256SUMS)
matched before allocation, including the unmodified pending HCRL and reviewed
backlog. The checked projection matched the exact candidate XML. The root and
accepted predecessor agreed, the three target publication directories and
register entry were absent, and the index was clean. The release tool advanced
the patch once with `bump --expect 1.1.42`. The [correspondence record](../release-1.1.43/correspondence.json)
locates the original bytes of the nine files updated for closure. To recheck
the original inventory, use the indicated preserved files for those nine paths.
Other entries remain at their original paths.

The release adds the acceptance evidence and updates the six scoped standing
statements. After accounting for those statements and the release label, the
serialised parsed XML trees match exactly. All 6,565 descriptions, 9,427
relationships, 462 qualified predicates, 1,304 Views and the navigation structure
remain intact. No identity was allocated during publication. The separately
governed formal names for AuditParcel and AuditParcelContent remain unresolved.
All 19 existing unresolved information naming classifications remain explicit.

## Release verification

[Detailed results and commands](../release-1.1.43/validation.json) ·
[Release file inventory](../release-1.1.43/SHA256SUMS)

The maintained Continuum and RAD publication targets passed. Release, canonical
validation, containment, navigation, provenance coverage, offline XSD, references,
staleness and 3,188 rendered local links passed. The no-edit checks found zero
changes on the same XML input. No native Archi import was performed.

**PASS for independent reproduction and test coverage.** All 19 generated
publication files and the root Manifest matched the isolated rebuild byte
for byte. All 6,565 canonical source files matched across the working tree,
the verifier’s isolated tree and its separate copy. Neither isolated tree
contained Git metadata, `docs/` or `scripts/`. All 105 architecture tooling
tests passed in 14 bounded groups on each of the working tree and the
isolated copy. I compared the passing test IDs with discovery in both
environments. Each test ran exactly once per grouped suite.

**TIMEOUT for the combined verifier.** Its first 12 operations passed. The
outer 600-second limit terminated the process during serial test execution
at `test_qualified_predicates_keep_subject_target_and_standing`. It had continued to make
progress. No combined success report was emitted. The bounded runs above
covered the same tests, including this one, and the direct byte comparisons
checked the remaining outputs. The limit affects the serial command.
Per-test timing would help diagnose its runtime if investigated separately.

## Scope carried forward

- DR-1 retains the seven parcel attributes and all eight Agent refinements.
  DR-2 and DR-3 retain their qualifications. The authenticated component,
  applicable audited identity and capture authority remain distinct. The R5
  AuditEvent attests to point-in-time capture and preserves native information.
- DR-4 keeps authoritative capture with Kleio, eligibility with Themis and
  operational recovery with Kybernetes. DR-5 accepts only the disclosed
  architectural preparation evidence.
- DR-6 defers the ArchiMate model’s visual presentation, view organisation
  and navigability to a separate future review and improvement task. The
  Solution Architect made this observation non-blocking. No such work began.
- The backlog’s activities, outcomes, six API declarations and 13 acceptance
  criteria are unchanged. The restricted software 0.0.2 baseline and BL-0014
  obligations continue. K01 and K03 remain due before dependent use in 0.0.3.
  Preserve first-reliance conditions, K12/K13, both 0.0.3 System cases and
  the integrated 0.0.4 campaign. Release classification and a software
  assignment remain separate. No software tests or software acceptance are claimed.

The result is local to `feature/BL-0015-Kleio-Implementation`, HEAD
`57ebcbdb8e02d57c4c24133886cf323cdd648884`. The supplied Draft 004,
reviewed candidate, pending HCRL and existing 1.1.42 publications were preserved.
The work remains unstaged and uncommitted. No push, branch transition or
software implementation was performed.
