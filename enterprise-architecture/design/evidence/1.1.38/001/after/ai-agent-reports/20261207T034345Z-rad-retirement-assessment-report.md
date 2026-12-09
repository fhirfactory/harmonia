Report-Produced-At: 2026-12-07T03:43:45.861Z

Event source: completed Report emission in Codex session 01a24d7e-6b17-7b02-ba67-f4b71121f499, system-stamped tool output, rollout line 3894.

<!-- Copyright (c) 2026 Mark Hunter. SPDX-License-Identifier: GPL-3.0-or-later -->
<!-- governed completed report emission: harmonia-rad-138-001-2b579 -->

# Legacy RAD historical preservation and dependency assessment Report

The [Task][task] applies to accepted [Architecture 1.1.37][baseline],
predecessor 1.1.36, at `d7e0a14f6901585bb2ef06a672dec329792ee8c9` on
`feature/BL-0010-Themis-Policy-Repository-Framework`. The [1.1.38/001 HCRL][hcrl]
is a pending assessment review. Its locator allocates no release.

## Findings and recommendation

The accepted succession records and the inspected dependencies identify no
independent current authority that needs to be read from the legacy tree.
Canonical and application evidence still cites original material. Some reader
and agent links still reach maintained meaning through an old local URL.
This assessment classifies those dependencies and makes no new architectural
dispositions.

The [proposal][proposal] recommends retained Git history, a small maintained
history index and a verified independent versioned recovery copy. Existing
Git objects supplied the exact assessed source editions. Locally recorded
upstream history contains both explicit historical source revisions. A SHA and
path alone do not guarantee hosted retention, shallow-clone access or reader
navigation. Tests in an approved recovery location and active reference
corrections are necessary before the separate decision to remove the tree.

The [source inventory][source] accounts for 179 files and completed review pins.
The [pin ledger][pins] has 212 distinct revision/path/digest records. All 179
digest-bearing records match their originating Git bytes. The other 33 paths
resolve at their recorded revision without a recorded digest. The gzip specimen
and its expanded evidence were both verified against the recorded ledger.
Its filename suffix is part of a SHA-256 label. The [edition index][editions]
records 68 accepted-line commits affecting the source tree.

The [reference inventory][refs] finds 328 maintained navigation occurrences
across 47 callers, 323 source/evidence occurrences and five current mapped
occurrences. The [carrier inventory][carriers] lists 2,632 tracked textual
carriers outside the legacy tree. The
[actual retained-path inventory][retained] identifies all 34 evidence paths
that current validation opens and confirms they lie outside the legacy tree.
The [exact later edits][actions] identify active agent, reader and tooling files.
The [replay assessment][replay] identifies historical filesystem/Git needs and
supporting files. No archive, release output, dependency rewrite or removal was
created. The work adds twelve evidence/review files only.

Bare removal would break active reader and instruction navigation and historical
same-tree replay. Current canonical, offline projection and reader generation are
independent of the legacy files with their maintained inputs available. The
assessment found no tracked Maven, workflow or runtime shell dependency on the
tree. It did not run the integrated software build.

## Validation

| Check | Outcome |
| --- | --- |
| Source identity and recovery | PASS. 179 unchanged present-edition SHA-256 values; all 212 explicit pin paths resolve. Invoked the historical `continuum_source_succession.original` reader on 178 text members of the original edition and binary Git access for the gzip member. All 179 original whole-file digests and 855 section/whole-carrier digests match. Compressed and expanded historical evidence pins match. |
| Maintained output without legacy | PASS in a disposable maintained-input tree. Existing `verify_continuum_reproducibility.py` passed canonical validation, Manifest generation, offline Exchange, HTML and LaTeX publication and their corresponding in-stage deterministic checks. Both reader generators worked without any legacy tree. |
| General isolation harness | FAIL on an existing fixture omission. The harness excluded `openspec/`, so link verification reported 784 missing occurrences across 421 distinct OpenSpec targets. It stopped before further checks and comparison to the durable release. Durable 1.1.37 publication outputs are independently absent, so a full release comparison was unavailable. No publication was reconstructed in the repository. |
| Focused no-legacy fixture | PASS. The disposable fixture retained canonical files, governance/tooling, active design/template/support paths, declared retained evidence, release record and OpenSpec, with no `docs/`, old scripts or Git data. The Exchange hash `15693eecf8fabda07b767f5e5739de50eab3ab6a1587e1db4035978064ccd146` matches accepted 1.1.37. Current link check passed at 3,151 verified local occurrences. Eleven current-EA and 24 evidence-tooling tests passed. Historical hyperlinks are outside that current link gate. |
| Broad exploratory unit run | TIMEOUT after 180 seconds in the matched no-legacy fixture. Its last output was passing test progress dots. The bounded subprocess was terminated. Exchange and link checks had already passed. The focused rerun isolated the relevant current-EA and provenance tests. No full-suite result is asserted. |
| Proposal and repository boundary | PASS. Source and exact scope fingerprints, 103 review/evidence links before this Report, and `git diff --check`. HEAD, branch, accepted release and empty index retain entry state. Junie's 21 modified and 44 untracked Themis paths at verification were outside the write set. Two files changed independently and one new path appeared during the assessment. |

Approval is needed for the archive venue and retained ref, the later
reference-routing implementation and the bounded historical replay set.
No physical retirement readiness is asserted until those arrangements are
verified. No live Archi import, historical publication regeneration or hosted
archive access test was performed.

[task]: ../../before/ai-agent-tasks/20261207T033353Z-rad-retirement-assessment-task.md
[baseline]: ../../../../../register/1.1.37/hcrl-1.1.37-001.complete.md
[hcrl]: ../../../../../review/1.1.38/hcrl-1.1.38-001.pending.md
[proposal]: ../retirement-proposal.md
[source]: ../legacy-source-inventory.tsv
[pins]: ../historical-source-pins.tsv
[editions]: ../legacy-edition-revisions.tsv
[refs]: ../maintained-reference-dependencies.tsv
[carriers]: ../tracked-reference-carriers.tsv
[retained]: ../current-retained-evidence.tsv
[actions]: ../later-reference-actions.md
[replay]: ../replay-dependencies.md
