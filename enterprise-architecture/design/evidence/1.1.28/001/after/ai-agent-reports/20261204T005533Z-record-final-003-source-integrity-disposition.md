Report-Produced-At: 2026-12-04T00:55:33.894257Z

Event source: architecture_review_evidence.emit_record system UTC clock immediately after completed initial Report emission; field/filename synchronization is provenance maintenance.

<!-- Copyright (c) 2026 Mark Hunter. SPDX-License-Identifier: GPL-3.0-or-later -->

# Final.003 retained-source disposition and verification

Under the [Solution Architect's instruction](../../before/ai-agent-tasks/20261204T005222Z-record-final-003-source-integrity-disposition.md),
the exact `DRP-Topic-and-TopicMask.Final.003.md` bytes from Git
`46a08484e5c824b870fecda59b943ba37a241e2b` were read and retained at the
[accepted-input location](../../before/accepted-input/DRP-Topic-and-TopicMask.Final.003.md).
The file contains 51,561 bytes and matches SHA-256
`3902908dbffec9b35c15f3d31bf05b9b3a3e885dabecc71780c51fe4d9886043`.
The existing Final.003 file, including the separately accepted Software HCRL
010 addendum, retains its exact bytes and verified digest.

The [correction](../retained-source-disposition/dr8-retained-source-locator.patch)
is a separate patch against the seven reviewed DR-8 postimages. Each hunk
replaces a single `retainedAt` value with the accepted-input locator. Each
corrected postimage matches a replay with that one locator substituted. Reverse
substitution reproduces the pinned postimage exactly. The source, selector,
digest and authority of each binding, and all other candidate content, are
preserved. The original DR-8 and DR-9 patch evidence and live preimages match
entry hashes. [Validation results](../retained-source-disposition/validation-results.json)

The [pending HCRL](../../../../../review/1.1.28/hcrl-1.1.28-001.pending.md)
records the source-integrity approval under DR-8 and DR-10. It retains the
accepted qualifications of the prior review results. Strict Archi transport
remains FAIL with previously characterised differences. The broader tooling
suite retains TIMEOUT and the inherited historical-identity diagnostic retains
FAIL as observed identically on accepted 1.1.27. The 1.1.27/002 ArchUnit
retirement and historical zero-test qualification retain their standing.

All five recovered original Task times and filename-prefix correspondences
were verified against the original system events. The
[supplement](../retained-source-disposition/historical-task-timestamps.md)
preserves that correspondence and the original record digests. The original
Task files and filenames match entry evidence. Conventional layout checking
continues to identify the preserved historical fields as unresolved.

Live canonical validation passed for 6,563 elements and 9,427 relationships.
The live Continuum, governance and prior evidence matched their entry hashes.
The release authority remains 1.1.27 with predecessor 1.1.26. Git access for
this task consisted of the authorised exact blob retrieval. DR-8 and DR-9
application, publication, exact-result confirmation and HCRL completion are
pending. The resulting working-tree changes are this pending HCRL update and
new source-integrity and Task/Report evidence in 1.1.28/001.
