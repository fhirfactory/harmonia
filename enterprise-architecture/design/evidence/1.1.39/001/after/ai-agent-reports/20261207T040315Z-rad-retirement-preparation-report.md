Report-Produced-At: 2026-12-07T04:03:15.572216Z

Event source: architecture_review_evidence.emit_record system UTC clock immediately after completed initial Report emission; field/filename synchronization is provenance maintenance.

<!-- Copyright (c) 2026 Mark Hunter. SPDX-License-Identifier: GPL-3.0-or-later -->

# Historical preservation and retirement execution preparation Report

[Task](../../before/ai-agent-tasks/20261207T035107Z-rad-retirement-preparation-task.md)
and [pending HCRL 1.1.39/001](../../../../../review/1.1.39/hcrl-1.1.39-001.pending.md).

## Authorised baseline and application

Applied the [accepted Architecture 1.1.38 retirement approach](../../../../../register/1.1.38/hcrl-1.1.38-001.complete.md)
at HEAD `d7e0a14f6901585bb2ef06a672dec329792ee8c9` on
`feature/BL-0010-Themis-Policy-Repository-Framework`. The review locator
1.1.39/001 is provisional. The release authority still records 1.1.38 with
predecessor 1.1.37. AX-17 applies to the route from historical sources to
maintained authority. Exact successors and historical reader links preserve
the original standing and the applicable candidate and deferred qualifications.

- The [history index](../../../../../legacy-rad-history.md) and its
  [machine-readable source registry](../../../../../legacy-rad-history.json)
  identify all 179 original paths and 5,019 section anchors. The pinned
  reader edition is distinguished from the provenance editions designated by
  each original record and the historical pin inventory.
- Git bundle verification, independent fetch into an empty bare repository and
  full object verification passed. The exact bundle is
  `/tmp/harmonia-rad-recovery-1.1.39/harmonia-d7e0a14f.bundle`, 744,300,034 bytes,
  SHA-256 `92c6193383c3e722ab7e7ccf336f1409eb623613381343b30c31eec5cf720dbc`.
  Verified 179 files, 212 historical pins, 855 section/whole-file hashes,
  both gzip digests, 68 edition tree references and 55 supporting historical files. The committed history
  through the browsing revision excludes the uncommitted 1.1.38 closure and
  current implementation work. [Recovery receipt](../recovery-receipt.json)
- The [navigation inventory](../reference-remediation.tsv) records 328
  remediated occurrences across 47 files. Of these, 222 lead to maintained
  authority and 106 to exact pinned historical targets. The resolver retains
  precedence for maintained successors and renders historical paths and section
  lines using the index. Existing canonical provenance, frozen publications,
  historical HCRLs and accepted evidence retain their bytes.
- Offline reader verification resolved the maintained file and section
  targets, every indexed section line and all 116 distinct generated HTML
  and 76 distinct generated LaTeX historical routes. Authenticated GitHub
  connector samples returned both pinned file editions and a remediated line
  matching the recovered source. Intended-reader permissions and durable
  availability require independent confirmation. [Reader results](../reader-links.json)
- Representative historical replay restored the original directory layout,
  framework, historical Exchange and selected fixtures. The original source
  accessor checked the 178 UTF-8 files and binary gzip specimen at the recorded
  source edition and reproduced 855 historical section/whole-carrier hashes.
  Historical mutators and frozen publication regeneration remained outside
  this replay exercise. [Replay results](../historical-replay.txt)

## Verification

- Canonical validation passed for 6,563 elements and 9,427 relationships.
  Offline Exchange projection passed schema, reference and containment checks.
  Comparison with the exact accepted 1.1.38 closure Exchange preserved all
  element identities, relationships, organisation and 1,304 Views. The raw
  comparator reported two documentation-field differences. Exact diff
  inspection identified four hyperlink-target substitutions within those fields.
- HTML and LaTeX generation and repeat-output checks passed in isolation.
  The stage contained OpenSpec and retained EA inputs and had no legacy sources,
  historical scripts, Git repository or archive mount. The DOM-contract smoke
  test passed. Current link verification checked 3,165 maintained targets and
  283 indexed historical link occurrences with no unresolved targets.
  The root release check and focused tooling tests ran in the same stage.
  The 12 current tooling tests and 24 provenance tests passed. Five of six
  narrative tests passed. The remaining test expects an empty Technology part.
  The same assertion failed with the accepted baseline renderer and test.
  [Isolation evidence and exact test outcomes](../isolation-verification.json)
- A durable accepted 1.1.38 reader comparison set is unavailable. Repeat-output
  checks used the candidate generated in the isolated workspace. The Exchange
  comparison used the accepted closure artifact. PDF compilation, live Archi
  import, the full tooling suite and the Maven software suite were outside the
  exercised verification scope. Solution Architect structural review of the
  generated readers is pending.
- The 179 original legacy paths and their bytes match entry. Git diff hygiene
  passed, branch and HEAD match entry and the index has no staged paths.
  The prior 1.1.38 release and evidence edits remain intact. Concurrent changes
  were observed within Themis during preparation, outside this change set.
  [Exact changed-file inventory](../changed-files.tsv)

## Handoff

The preparation is ready for Solution Architect review. A durable repository
mirror or bundle location, retention owner and intended-reader access still
require confirmation. Transfer and verify the exact artifact from that venue,
then apply the pre-removal and post-removal checks under separate removal
authority. The full set of prospective removals remains the accepted 179-file
inventory. [Retirement readiness and gates](../retirement-readiness.md)
