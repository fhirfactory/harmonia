Report-Produced-At: 2026-12-07T05:13:21.105028Z

Event source: architecture_review_evidence.emit_record system UTC clock immediately after completed initial Report emission; field/filename synchronization is provenance maintenance.

<!-- Copyright (c) 2026 Mark Hunter. SPDX-License-Identifier: GPL-3.0-or-later -->

# Historical RAD physical retirement Report

[Task](../../before/ai-agent-tasks/20261207T050856Z-historical-rad-physical-retirement-task.md)
· [Pending physical-retirement HCRL](../../../../../review/1.1.40/hcrl-1.1.40-001.pending.md)
· [Accepted Architecture 1.1.39](../../../../../register/1.1.39/hcrl-1.1.39-001.complete.md)

## Pre-removal validation and execution

The Solution Architect authorised physical removal, accepted intended-reader
access for the Solution Architect and accepted the reader structural
verification with its recorded qualifications. The baseline remains 1.1.39.
The working-tree review uses provisional locator 1.1.40/001.

Matched all 179 paths from the [accepted source inventory](../../../../1.1.38/001/after/legacy-source-inventory.tsv)
to the Git index and complete on-disk legacy tree, including file sizes and
SHA-256 digests. The preflight found no extra files, directories or symlinks.
Canonical and current-link validation passed before removal.

The [designated archive receipt](../../../../1.1.39/001/after/designated-archive-recovery.json)
matched a new restore into a bare Git repository outside the workspace.
The bundle SHA-256 remains
`92c6193383c3e722ab7e7ccf336f1409eb623613381343b30c31eec5cf720dbc`.
Verified Git bundle integrity and full object storage, 179 source files,
212 historical pins, 855 section or whole-file hashes, 68 edition tree
references, both gzip digests and 55 exact supporting files.

Removed the 179 verified files and their empty containing directories under
`docs/markdown/`. The directory is absent. The [exact deletion inventory](../deleted-legacy-rad-files.tsv)
records each removed path and its pre-removal byte count, digest and
original blob identity.

## Post-removal validation

- Canonical validation and current-link verification on the working tree
  returned the same reports as preflight. The isolated offline Exchange
  passed schema, containment and reference checks. Its bytes match the
  accepted 1.1.39 closure Exchange, preserving 6,563 canonical identities,
  9,427 relationships and 1,304 Views.
- HTML and LaTeX were generated in a disposable stage assembled from the
  resulting working tree, without a legacy tree, Git repository or archive
  mount. Both repeat-output checks passed. The formats agreed on 7,103
  hierarchy entries. The HTML DOM smoke and release/provenance checks passed.
- The reference checks resolved all 328 maintained navigation occurrences
  across 47 files. Rechecked 5,019 indexed section lines and all 116 distinct
  historical HTML routes and 76 historical LaTeX routes against recovered
  Git bytes. A representative authenticated hosted fetch matched the
  recovered pinned line. Original provenance citations resolve in their
  recorded historical trees rather than the active checkout.
- Repeated representative historical replay after removal in the original
  recovered layout outside the active repository. The 855 historical hashes
  and gzip checks passed again. The designated archive and earlier accepted
  evidence retain their exact bytes.
- No unexpected regression or unresolved current operational dependency was
  observed. The unavailable accepted 1.1.38 publication comparison set and
  the pre-existing Technology narrative assertion remain the accepted
  qualifications. The prior Solution Architect structural disposition
  covers the LaTeX layout diagnostics and HTML visual-inspection limit.
  Post-removal verification exercised HTML and LaTeX source generation and
  navigation. It did not recompile a PDF or run a visual browser session.

[Machine-readable verification](../retirement-verification.json)

## Repository state

The work is limited to 179 unstaged deletions and the Task, Report, deletion
inventory, verification record and pending HCRL. Branch
`feature/BL-0010-Themis-Policy-Repository-Framework`, HEAD
`d7e0a14f6901585bb2ef06a672dec329792ee8c9` and the empty index are preserved.
The accepted release file, original publications and provenance, pending
software HCRL and Junie's implementation were outside the write set.
