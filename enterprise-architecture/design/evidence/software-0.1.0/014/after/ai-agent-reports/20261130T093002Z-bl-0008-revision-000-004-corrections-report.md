Report-Produced-At: 2026-11-30T09:30:02.545939Z

Event source: architecture_review_evidence.emit_record system UTC clock immediately after completed initial Report emission; field/filename synchronization is provenance maintenance.

<!-- Copyright (c) 2026 Mark Hunter. SPDX-License-Identifier: GPL-3.0-or-later -->

# BL-0008 revision 000.004 correction report

**Scope** · Applied the [issued correction dispositions][task] on
`feature/BL-0008-Calliope-InformationUnit-Digest`, HEAD
`1eaac7979bb7e0e41b6b731c4527a7fd358065e8`, under Architecture `1.1.26`
and [pending software HCRL 014][hcrl].

**Exact state** · The [corrected backlog item][spec] retains revision
`000.004` and has SHA-256
`df289e117376077ce589b1cf74c805452e871409a8b9fec776b099f44a525c9f`.
The [sanity-reviewed input snapshot][input] retains the original uncommitted
specification with uncompressed SHA-256
`22ff00aa23e304085a1b093a5f563ce2fa1bd17d35ea9920ebf2b0504ecc121d`.
The modified working documents are the backlog item and pending HCRL. The
snapshot and formal Task/Report preserve the evidence for this correction.
[Sanity review][sanity]

| Sanity-review finding | Disposition and result |
| --- | --- |
| TopicMask evaluation failure | Resolved in the specification. Digest selection treats `false` as a non-match, including evaluator failures represented by the accepted Boolean API. Validation and observable exceptions follow their respective contracts. AC-9 retains short-circuit matching, full-union filtering and normal-result parity. [DR-8][dr8] |
| Ingress vocabulary binding | Partially resolved. The release-specific developer vocabulary must resolve deterministically to an exact complete version-qualified Topic. The relevant sources supply the designation `Harmonia.Ingress.Interface`. The qualified path and entry versions have no approved locator in the reviewed material. AC-2 and the exact binding remain pending. [DR-7][dr7] |
| Readable mask projection | Resolved in the specification. AC-11 requires names, qualifier/value roles, explicit universal masks and the ordinary expression with its containment setting. Presentation syntax is delegated. [DR-8][dr8] |
| Detached Digest and IU revisions | Resolved in the specification. Effective detached edits yield immutable Digest values. Effective IU application yields one same-UUID candidate with the source expected Managed Revision. Exact-key `add` replaces a different value. No-ops and rejected atomic batches create no candidate. Minimum-metadata successors begin empty. Mneme coordinates governed access and writes, and Mnemosyne establishes authoritative durable progression. [DR-9][dr9] |
| Strict Mask update preconditions | Resolved in the specification. `overwrite=false` rejects even an identical existing criterion, `mustExist=true` rejects an absent name, and valid no-ops return the original mask. AC-10 reflects the strict cases and established atomic batches. [DR-8][dr8] |

**Verification** · Re-read the corrected contracts and reviewed AC-1 through
AC-11. AC-2, AC-7 and AC-9 through AC-11 reflect the dispositions. The five
findings are either resolved in the text or explicitly pending. Checked the
exact input and result hashes, local references, DR numbering, the retained
Candidate 001 patch and all 18 pre-existing out-of-scope working files. Source
and test bytes match the entry state. Verification is documentary.
Implementation verification, whole-specification acceptance and separate
implementation authorisation remain pending.

**Recommendation** · The corrected document is ready for Solution Architect
review. Record or cite the exact qualified ingress key and its entry
versions under DR-7 so AC-2 has an independent expected value. Resolve that
blocker and confirm the resulting specification before a separate Junie
assignment.

[spec]: ../../../../../../../docs/backlog/BacklogItem-0008-Calliope-InformationUnit-Digest.v000.004.md
[hcrl]: ../../../../../review/software-0.1.0/hcrl-software-0.1.0-014.pending.md
[dr7]: ../../../../../review/software-0.1.0/hcrl-software-0.1.0-014.pending.md#dr-7
[dr8]: ../../../../../review/software-0.1.0/hcrl-software-0.1.0-014.pending.md#dr-8
[dr9]: ../../../../../review/software-0.1.0/hcrl-software-0.1.0-014.pending.md#dr-9
[task]: ../../before/ai-agent-tasks/20261130T092550Z-bl-0008-revision-000-004-corrections-task.md
[input]: ../../before/sanity-reviewed-input/BacklogItem-0008-Calliope-InformationUnit-Digest.v000.004.md.gz
[sanity]: 20261130T085947Z-bl-0008-revision-000-004-sanity-review-report.md
