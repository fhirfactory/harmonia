<!-- Copyright (c) 2026 Mark Hunter. SPDX-License-Identifier: GPL-3.0-or-later -->

| Decision Review | Subject | Solution Architect Disposition | Comment |
| --- | --- | --- | --- |
| [DR-1](#dr-1) | BL-0006 implementation basis and bounded Calliope authorisation | Accepted design and authorised implementation | Draft.000.003 with `PragmaAssembly.assemble()`. Governance reconciliation precedes Java work. |
| [DR-2](#dr-2) | Candidate 001 implementation acceptance and qualifications | Accepted with qualifications | The Solution Architect accepted the exact Candidate 001 and all four qualifications. |
| [DR-3](#dr-3) | Bounded Minutiae | Accepted — limited | Verified governance reconciliation and supporting provenance only. |

# HCRL software-0.1.0 / 012 — BL-0006 Calliope Deltion and Pragma

**Status** · Complete for the accepted BL-0006 Calliope Deltion/Pragma
development increment, with the four continuing qualifications in DR-2.
The [retained review][review-record] preserves the decision history.

**Target and predecessor** · `software-0.1.0`, iteration `012`, on the
`0.1.0-SNAPSHOT` development line. The immediate accepted development
increment is BL-0005, registered in [software HCRL 011][predecessor], which
records the accepted implementation commit `3f71dc3d6e5e2955c09a112ea94b858a0181f83f`.
That commit is an ancestor of the BL-0006 working source. The maintained
software release allocation and first formal baseline remain subject to
the separately governed process.

**Originating state** · [Architecture 1.1.26][architecture], branch
`feature/BL-0006-Calliope-Pragma`, starting commit
`e9b9587c113be79980201f5d0bf6a15fdc0c0dba`, tree
`58468650152378a2df1a5b2b54cd5619f736b4f8`. The worktree already contained
the Draft.000.002 and Draft.000.003 design and reconciliation-report files.
The exact Draft.000.003 input is identified in DR-1.

<a id="dr-1"></a>
## DR-1 — Accepted implementation basis, naming amendment and scope

**Solution Architect disposition** · The [implementation assignment][task]
accepts [Draft.000.003][design] as the basis for Calliope implementation and
directs the rename of `PragmaAssembly.create(...)` to
`PragmaAssembly.assemble(...)`. The [governance reconciliation instruction][reconciliation-task]
confirms that the implementation authorisation remains in effect and directs
that it proceed after these records are reconciled without another design
review. The Solution Architect accepted the reconciliation and directed
implementation to proceed in this iteration in the [resumption instruction][resumption-task].

**Exact design correspondence** · The [reviewed Draft.000.003 snapshot][reviewed-design]
preserves the untracked design input before its authorised naming edit, with
SHA-256 of the Markdown bytes
`f03781d754d06f345f736e07cb6239974a1d00739a6e8ffca64696a0e8e65d58`.
Apply the naming amendment to §5 in the implementation increment. The
amendment preserves assembly's detached, validated result. The conceptual
`PragmaCache.create(...)` keeps its separate managed meaning.

**Bounded realisation** · [Backlog Item 0006 revision 000.001][backlog]
records the scope and observable criteria. Preserve the distinct operational
role and undertaking concept, complete reference Topics, exact IU Managed
Revision and four immutable Pragma properties. Use the accepted three-key
encoding and validating assembly. The implementation concerns the Calliope
model and tests, with the bounded design documentation update and report.
The governing runtime retains registration, authorisation, coordination and
durable state. The [accepted design qualifications][qualifications] delimit
future vocabulary, attribution, reference resolution and storage work.

**Architecture correspondence** · The [canonical Pragma description][canonical]
retains its envelope and output semantics. Draft.000.003 defines the
originating Java facade and leaves broader correspondence to the applicable
integration work. This review applies the Solution Architect's bounded
software decision and preserves the accepted transaction-control design and
Architecture baseline. The pending [framework decomposition][framework] is
wider and does not enlarge this assignment.

<a id="dr-2"></a>
## DR-2 — Candidate 001 implementation acceptance and qualifications

**Review finding** · The Solution Architect's [peer review disposition][peer-review]
found no blocking defect against [Backlog Item 0006 revision 000.001][backlog]
and the [accepted Draft.000.003][design] with the `PragmaAssembly.assemble()`
amendment. The review found the structure, immutable Pragma facade,
version-sensitive references, canonical representations, detached assembly and
transition validation consistent with the accepted design.

**Exact candidate** · [Candidate 001][candidate] adds 15 files to commit
`e9b9587c113be79980201f5d0bf6a15fdc0c0dba`, tree
`58468650152378a2df1a5b2b54cd5619f736b4f8`. Patch SHA-256 is
`f585b50a1b39e44497e7f42f42dce2eb40d7658a83ac18375d04805b2c6842fa`.
Reapplication reproduced all 15 candidate files byte-for-byte. The
[Implementation Report][implementation-report] retains the conformance
mapping and original verification evidence.

**Verification to carry forward** · Java 21 Calliope and the 50-module Maven
reactor passed. The Calliope suite ran 399 tests, including 318 existing and
81 new, with zero failures, errors or skips. The reactor ran those same tests
and established module build regression evidence. The architecture selector
discovered zero tests. The [BL-0005 verification disposition][prior-verification]
retains its original scope.

### Solution Architect disposition

**Accepted with qualifications.** In the [acceptance and closure instruction][closure-task],
the Solution Architect accepted the exact Candidate 001, identified by the
SHA-256 above, as the BL-0006 development increment on `0.1.0-SNAPSHOT`
against Architecture `1.1.26`. Acceptance covers the Calliope
Deltion/Pragma model, its tests and the authorised Draft.000.003
assembly-signature amendment. The Solution Architect accepted all four
qualifications and their follow-through as written in the [reviewed
pending HCRL][reviewed-pending]. The table preserves that reviewed wording.

| Qualification | Proposed treatment and follow-through |
| --- | --- |
| **ArchUnit coverage remains unverified.** The selector discovered zero architecture tests. Architecture rules beyond the evidence actually collected remain untested by ArchUnit. | Carry the gap forward for architecture conformance work when the applicable suite is available. Record its actual result at the applicable architecture or runtime acceptance review. Proposed as a continuing qualification for this model increment. |
| **Cross-module runtime integration remains unverified.** The local adapter fixture and reactor results cover their stated scopes. | Carry runtime integration verification to the owning runtime components' integration work. Establish the applicable managed interactions and regression results before accepting that integration. Proposed as a continuing qualification for this model increment. |
| **Duplicate attribute keys belong to storage-carrier decoding.** Constructing a map can collapse a duplicate before Calliope sees it. | The storage-carrier adapter must reject duplicate raw keys before constructing the map supplied to Calliope. Demonstrate rejection before accepting the carrier for managed use. |
| **Governed metadata mutation belongs to the runtime.** Detached transition validation establishes structural conformance. | The runtime must establish authorisation at the managed mutation boundary and retain its governed coordination and persistence responsibilities. Verify that enforcement in runtime integration before accepting managed mutation. |

### Closure and resulting state

The qualified acceptance resolves the verification disposition for this
bounded development increment. The reactor verification passed on Java 21
again across 50 modules, executing 399 Calliope tests with zero failures,
errors or skips. The architecture selector again discovered zero tests.
Cross-module runtime integration remains unverified. The storage-carrier
and governed metadata obligations remain attached to their runtime boundaries.
[Implementation Report][implementation-report] · [Closure Report][closure-report]

Implementation commit `1302b9e0333e383e89836c2587fe68ab11e9f543` on `feature/BL-0006-Calliope-Pragma`
has tree `9d75aa53ec2006a57794fdd941e8de3b904a9b3f` and parent `e9b9587c113be79980201f5d0bf6a15fdc0c0dba`.
The committed tree equals Candidate 001 applied to that parent. The
closure-record commit succeeds the implementation commit and holds the
review, registration and retained evidence. Its identity and verified
push result are reported after the local Git checks.

Software remains `0.1.0-SNAPSHOT` and Architecture remains `1.1.26`.
This development increment supplies no release, tag or mainline merge.
[Acceptance-preparation report][acceptance-report]

<a id="dr-3"></a>
## DR-3 — Bounded Minutiae

Supporting evidence covers the backlog and iteration identity checks, Task
event and filename correspondence, local references, and the mechanics
documented in the [governance reconciliation report][reconciliation-report].
The [resumption instruction][resumption-task] accepts this bounded group.
DR-2 records the separate qualified implementation acceptance.

```text
Minutiae-Accepted: Yes
Comment: Limited to the verified governance reconciliation and supporting provenance. This does not constitute implementation acceptance.
```

[predecessor]: ../../register/software-0.1.0/hcrl-software-0.1.0-011.complete.md
[architecture]: ../../register/1.1.26/hcrl-1.1.26-001.complete.md
[task]: ../../evidence/software-0.1.0/012/before/ai-agent-tasks/20261129T213105Z-bl-0006-calliope-deltion-pragma-implementation-task.md
[reconciliation-task]: ../../evidence/software-0.1.0/012/before/ai-agent-tasks/20261129T213239Z-bl-0006-governance-reconciliation-task.md
[design]: ../../offline-design/DRP-Calliope-Pragma-Information-Model.Draft.000.003.md
[reviewed-design]: ../../evidence/software-0.1.0/012/before/reviewed-design/DRP-Calliope-Pragma-Information-Model.Draft.000.003.md.gz
[backlog]: ../../../../docs/backlog/BacklogItem-0006-Calliope-Pragma.v000.001.md
[qualifications]: ../../offline-design/DRP-Calliope-Pragma-Information-Model.Draft.000.003.md#8-implementation-qualifications-and-outstanding-decisions
[canonical]: ../../../continuum/application/data-object/27ad143e7c784e378556af8a57c438f7.md#architectural-content
[framework]: ../../offline-design/DRP-Harmonia-Undertaking-and-Execution-Framework.Draft.000.009.md#10-proposed-implementation-backlog-decomposition
[software-praxis]: ../../../governance/software-development-praxis.md#6-solution-wide-candidate-submission-and-evidence
[reconciliation-report]: ../../evidence/software-0.1.0/012/after/ai-agent-reports/20261129T213531Z-bl-0006-governance-reconciliation-report.md
[prior-verification]: ../../register/software-0.1.0/hcrl-software-0.1.0-011.complete.md#dr-5
[resumption-task]: ../../evidence/software-0.1.0/012/before/ai-agent-tasks/20261129T214305Z-bl-0006-implementation-resumption-task.md
[candidate]: ../../evidence/software-0.1.0/012/after/candidate-001/bl-0006-candidate-001.patch
[implementation-report]: ../../evidence/software-0.1.0/012/after/ai-agent-reports/20261129T215122Z-bl-0006-calliope-deltion-pragma-implementation-report.md
[peer-review]: ../../evidence/software-0.1.0/012/before/ai-agent-tasks/20261129T220140Z-bl-0006-candidate-001-acceptance-preparation-task.md
[review-closure]: ../../../governance/architecture-review-praxis.md#6-confirm-and-complete-the-transition
[software-closure]: ../../../governance/software-development-praxis.md#8-closure-git-verification-and-next-baseline
[acceptance-report]: ../../evidence/software-0.1.0/012/after/ai-agent-reports/20261129T220300Z-bl-0006-candidate-001-acceptance-preparation-report.md
[closure-task]: ../../evidence/software-0.1.0/012/before/ai-agent-tasks/20261129T235838Z-bl-0006-candidate-001-acceptance-closure-task.md
[reviewed-pending]: ../../evidence/software-0.1.0/012/before/acceptance-review/hcrl-software-0.1.0-012.pending.md.gz
[closure-report]: ../../evidence/software-0.1.0/012/after/ai-agent-reports/20261130T000109Z-bl-0006-candidate-001-acceptance-closure-report.md
[review-record]: ../../review/software-0.1.0/hcrl-software-0.1.0-012.pending.md
