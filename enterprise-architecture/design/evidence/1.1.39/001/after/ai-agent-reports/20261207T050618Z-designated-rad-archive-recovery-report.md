Report-Produced-At: 2026-12-07T05:06:18.595367Z

Event source: architecture_review_evidence.emit_record system UTC clock immediately after completed initial Report emission; field/filename synchronization is provenance maintenance.

<!-- Copyright (c) 2026 Mark Hunter. SPDX-License-Identifier: GPL-3.0-or-later -->

# Designated RAD archive recovery and reader inspection Report

[Follow-up Task](../../before/ai-agent-tasks/20261207T050226Z-designated-rad-archive-recovery-task.md)
and [completed HCRL 1.1.39/001 DR-4](../../../../../register/1.1.39/hcrl-1.1.39-001.complete.md#dr-4).
The accepted Architecture release remains 1.1.39.

## Designated archive and independent replay

The designated copy at
`~/Development/code/archives/harmonia/harmonia-rad-history-1.1.39.bundle`
contains 744,300,034 bytes. Both the designated and preparation copies
returned SHA-256
`92c6193383c3e722ab7e7ccf336f1409eb623613381343b30c31eec5cf720dbc`.
Bundle verification, a fetch into a fresh bare repository from the designated
bundle alone, and full Git object verification passed. Git configuration and
alternate object sources were excluded from the restore.

The recovered objects reproduced the 179 original files, 212 historical pins,
855 section or whole-carrier hashes, 68 edition tree references, both gzip
digests and the 55 supporting files from preparation. Representative replay
used the original source accessor and repository-relative layout restored from
this recovery repository. The [designated archive receipt](../designated-archive-recovery.json)
preserves the verified location, comparison, results and replay output. The
[history index](../../../../../legacy-rad-history.md) now supplies that location
and its recovery instructions.

## Technical reader inspection

Inspected the exact HTML and LaTeX preparation readers, carrying the 1.1.38
generation label. All 14 retained artifact digests matched the reviewed
preparation records. The readers agreed on 7,103 hierarchy entries and 6,563
canonical records, including the distinction between Business contextual
Capability references and canonical Strategy placements. Historical entries
retained their standing and recorded successor links. The HTML DOM smoke test
passed selection, identity lookup and filtering. Offline checks against the
designated recovery covered all 116 distinct generated HTML and 76 distinct
LaTeX historical URLs, maintained section samples and all 5,019 indexed section
lines. An authenticated hosted fetch matched the original pinned line. The
installed Firefox Snap launcher prevented a visual HTML browser check.

XeLaTeX and makeindex produced a 2,108-page PDF from the exact LaTeX sources.
All 7,103 hierarchy coordinates appeared in the PDF outline, and all 7,105
named outline destinations resolved, including the reading guide and name
index. Inspected the rendered cover, guide, Motivation, deep Strategy,
Business context, Application and historical reference pages. The sampled
pages retained visible hierarchy coordinates, contextual labels and
supersession markings. The PDF had no undefined hyper-reference or missing
character diagnostics. The compiler reported 32 horizontal box overflows and
97 glue-shrinkage diagnostics. The [reader inspection](../designated-archive-reader-inspection.json)
and [rendered sample pages](../designated-archive-reader-samples.png)
retain the results for Solution Architect inspection.

## Readiness and remaining authority

Independent recovery from the designated storage location passed. The
archive was readable by the verification account and has owner-only file
permissions. Confirm access and retrieval for the intended readership,
including hosted permissions or a usable archive route where appropriate.
Confirm who will retain the designated copy if ongoing custody is assigned
beyond the existing owner. The prior [readiness record](../retirement-readiness.md)
retains the authorised verification sequence and exact prospective removal set.

The Solution Architect's structural reader review and confirmation remains
outstanding under the Architecture Review Praxis. Separate authorisation is
required for physical removal. Before and after that removal, apply the
recorded checks against the actual proposed removal and resulting repository.

Changes in this follow-up comprise the Markdown and JSON history index,
the designated archive receipt, reader inspection and samples, and the
follow-up Task and Report. The completed HCRL, prior evidence, legacy tree,
archive, release authority and concurrent implementation were outside the
write set. No repository Git transition was authorised.
