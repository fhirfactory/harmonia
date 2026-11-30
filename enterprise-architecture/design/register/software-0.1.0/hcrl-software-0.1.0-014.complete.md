<!-- Copyright (c) 2026 Mark Hunter. SPDX-License-Identifier: GPL-3.0-or-later -->

| Decision Review | Subject | Solution Architect Disposition | Comment |
| --- | --- | --- | --- |
| [DR-1](#dr-1) | Candidate 001 implementation | Historical, unaccepted | Candidate 003 is the only accepted implementation. |
| [DR-2](#dr-2) | Candidate 001 ingress entry | Historical, unadjudicated for Candidate 001 | DR-7 and DR-11 govern the specification and accepted binding. |
| [DR-3](#dr-3) | Candidate 001 minimum-metadata inheritance | Historical, unadjudicated for Candidate 001 | DR-9 governs the accepted successor contract. |
| [DR-4](#dr-4) | Candidate 001 Digest modification | Historical, unadjudicated for Candidate 001 | DR-9 governs detached edits and IU revision candidates. |
| [DR-5](#dr-5) | Candidate 001 verification | Historical | DR-12 carries the current implementation qualifications. |
| [DR-6](#dr-6) | Candidate 001 bounded Minutiae | Historical, no separate acceptance recorded | Original Task, Report and candidate evidence retained. |
| [DR-7](#dr-7) | Digest key identity, lookup and vocabulary | Architecturally resolved | The deterministic version-qualified binding, delegated to implementation, is verified under DR-11. |
| [DR-8](#dr-8) | DigestMask and selection | Architecturally resolved | The independent review verified the accepted behavior within the detached model. |
| [DR-9](#dr-9) | Revisions, inheritance and disclosure | Architecturally resolved | The independent review verified the detached model and its authority boundaries. |
| [DR-10](#dr-10) | Candidate 002 implementation | Historical, unaccepted | Retained as the comparison baseline for the Candidate 003 delta. |
| [DR-11](#dr-11) | AC-2 ingress Topic binding | Confirmed within Candidate 003 acceptance | Exact version-qualified binding documented and verified. |
| [DR-12](#dr-12) | Implementation verification | Accepted with continuing qualifications | ArchUnit coverage unresolved and cross-module runtime integration unexecuted. |
| [DR-13](#dr-13) | Candidate 002 bounded Minutiae | Historical, no separate acceptance recorded | Preserve the original Task, Report, patch and review correspondence. |
| [DR-14](#dr-14) | Candidate 003 and Task provenance | Accepted with qualifications | Exact candidate incorporated. The recovered Task event and original discrepancy are both retained. |

# HCRL software-0.1.0 / 014 — BL-0008 Calliope InformationUnit Digest

**Status.** Complete for the accepted detached Calliope development increment. The Solution Architect accepted exact Candidate 003 with the DR-12 qualifications and issued the separate closure and local commit instruction. The [pending review][pending] retains the adjudication history and earlier submissions. [Candidate 003 acceptance][acceptance] · [Closure instruction][closure-task] · [Closure report][closure-report]

**Target and predecessor.** `software-0.1.0`, iteration `014`, on the `0.1.0-SNAPSHOT` development line. The predecessor is [BL-0007 / HCRL 013][predecessor]. The originating commit is `1eaac7979bb7e0e41b6b731c4527a7fd358065e8` with tree `9ab957315a48719c63588bb8098bfd4546c76652`. The [BL-0006 Pragma/Deltion prerequisite][pragma] is in the predecessor history. The [Architecture release authority][architecture] remains `1.1.26`.

**Accepted inputs.** [BL-0008 revision `000.004`][spec] has SHA-256 `49f16e98485127c1fb145b26994dfff4a9416bcde546fbbdf7c8aa78f106ba37`. It supersedes revisions `000.001` through `000.003` for implementation, with their review history retained. The [accepted implementation source][candidate] is the Candidate 003 patch against the originating commit, SHA-256 `f25edef83e567bf7b5614f1136bb494a86a5ccf66ccfc1900d2dcd5e38cacffd`. Its [checksum sidecar][candidate-hash] and all 14 Calliope postimages were verified by replay. [Specification acceptance][spec-acceptance]

<a id="dr-1"></a>
## DR-1 — Candidate 001 implementation

Candidate 001 remains unaccepted historical evidence for revision `000.001`. Its patch and evaluation remain in [pending DR-1][history-1]. Candidate 003 is accepted against revision `000.004` under DR-14.

<a id="dr-2"></a>
## DR-2 — Candidate 001 ingress entry

The original key and adapter-value proposal remains in [pending DR-2][history-2]. The later accepted specification and implementation binding are recorded under DR-7 and DR-11.

<a id="dr-3"></a>
## DR-3 — Candidate 001 minimum-metadata inheritance

The original inheritance proposal remains in [pending DR-3][history-3]. The accepted design in DR-9 starts a minimum-metadata successor with an empty Digest and permits explicit supply of its successor Digest.

<a id="dr-4"></a>
## DR-4 — Candidate 001 Digest modification

The original modification question remains in [pending DR-4][history-4]. The accepted immutable edit and same-UUID revision contracts are recorded under DR-9.

<a id="dr-5"></a>
## DR-5 — Candidate 001 verification

[Pending DR-5][history-5] preserves the original 414-test result and reported verification limits. DR-12 records the applicable Candidate 003 results and continuing treatment.

<a id="dr-6"></a>
## DR-6 — Candidate 001 bounded Minutiae

[Pending DR-6][history-6] retains the Candidate 001 supporting records and original disposition fields. Their historical standing is preserved.

<a id="dr-7"></a>
## DR-7 — Digest key identity, lookup and vocabulary

The Solution Architect resolved the design in revision `000.004` and delegated the exact qualified path and version to implementation, with deterministic mapping, documentation and verification required under AC-2. The accepted design permits simultaneous versions and exact version-sensitive keys, with established Topic identity semantics preserved. The chosen binding is verified under DR-11. [Specification acceptance][spec-acceptance] · [Pending DR-7][history-7] · [Candidate 003 delta review][delta-review]

<a id="dr-8"></a>
## DR-8 — DigestMask representation and selection

Revision `000.004` prescribes named criteria, same-entry conjunction, reciprocal filtering and `false` from `TopicMask.matches()` as a non-match. It preserves argument validation, strict update preconditions and readable universal and containment projections. Candidate 003 verified these behaviors under AC-8 through AC-11, including rejection of duplicate textual names supplied through a reference-equality map and atomic batch failure. The corrections preserve the established TopicMask behavior. [Pending DR-8][history-8] · [Candidate 003 delta review][delta-review]

<a id="dr-9"></a>
## DR-9 — Revisions, inheritance and disclosure

An effective detached edit yields an immutable Digest. Applying an effective edit to an IU yields a same-UUID revision candidate with the existing Managed Revision expectation. No-ops return the existing value or IU, and rejected batches expose no partial result. Cloning carries the Digest forward, and minimum-metadata derivation starts empty. Candidate 003 verified the detached behavior and preserved the governed access and disclosure boundary. Mneme coordinates governed access and writes, and Mnemosyne establishes authoritative revision progression and durable state. [Pending DR-9][history-9] · [Candidate 003 delta review][delta-review]

<a id="dr-10"></a>
## DR-10 — Candidate 002 implementation

Candidate 002 remains unaccepted historical evidence and the comparison baseline for the Candidate 003 delta. The three low-severity findings were corrected in Candidate 003. The earlier patch, report and review retain their own identities. [Pending DR-10][history-10] · [Candidate 003 delta review][delta-review]

<a id="dr-11"></a>
## DR-11 — AC-2 ingress Topic binding

Accepted Candidate 003 binds `Harmonia.Ingress.Interface` to `System=Harmonia.Scope=Ingress.DigestEntry:1=Interface`. `1` is the `DigestEntry` path element version. The independent review verified the documented literal, exact enum and Topic lookup, and a miss when only a different version is present. [Pending DR-11][history-11] · [Candidate 003 delta review][delta-review]

<a id="dr-12"></a>
## DR-12 — Implementation verification and continuing qualifications

The independent review tested the exact replay and assessed AC-1 through AC-11. It found conformance within the detached scope, with AC-4 qualified. The focused Digest suite passed 18 tests. The Calliope suite passed 423 tests with zero failures, errors or skips. The Maven reactor passed all 50 modules. The review also records two pre-existing Javadoc missing-comment warnings and the production dependency check. [Candidate 003 delta review][delta-review]

**Closure verification.** `timeout 480s mvn -o -B -ntp verify` exited `0` on the byte-verified worktree. All 50 reactor modules succeeded, and Calliope ran 423 tests with zero failures, errors or skips. The prescribed architecture selector again exited `0` with zero discovered tests. [Closure report][closure-report]

The Solution Architect carried these qualifications for the detached Calliope increment. [Candidate 003 acceptance][acceptance] · [Pending DR-12][history-12] · [Predecessor qualifications][prior-qualifications]

| Qualification | Continuing treatment |
| --- | --- |
| Inherited ArchUnit coverage **UNRESOLVED** | The designated selector discovered zero tests on both the predecessor and Candidate 003. Record actual suite coverage at the applicable architecture or runtime acceptance review when available. |
| Cross-module runtime integration **UNEXECUTED** | Establish evidence in the owning components' integration work before acceptance of managed runtime interactions. The detached model and Maven reactor results do not establish deployed behavior. |

<a id="dr-13"></a>
## DR-13 — Candidate 002 bounded Minutiae

[Pending DR-13][history-13] preserves Task, Report, patch and checksum correspondence, supporting review, and the original disposition fields. The Candidate 003 decision leaves this group in its historical standing.

<a id="dr-14"></a>
## DR-14 — Candidate 003 bounded corrections and provenance

The Solution Architect accepted the exact Candidate 003 patch with DR-12 qualifications. The closure instruction confirms that result for registration and authorises a local commit on `feature/BL-0008-Calliope-InformationUnit-Digest`. [Pending DR-14][history-14] · [Candidate 003 acceptance][acceptance] · [Closure instruction][closure-task]

The Solution Architect authorised the additive correction of the Junie prompt-entry time, recovered as `2026-11-30T10:39:11.899Z`. The [recovered Task][recovered] supplies the operative wording and timestamp. The [original Task][original-task] and [original Report][original-report] retain their original bytes and identities. The checker still returns **UNRESOLVED** solely for the original Task field and filename prefix. The recovered record passes its own event and prefix check. This preserved historical discrepancy carries the treatment stated in the acceptance and closure instructions. [Acceptance and provenance report][acceptance-report] · [Closure report][closure-report]

## Closure and resulting state

The local feature-branch commit contains the exact incorporated Candidate 003 implementation and BL-0008 governance records. The accepted source remains identifiable by its base and patch independently of the closure-record commit. The commit and the unchanged `mainline` refs are verified after the repository transition. Push and advancement of `mainline` belong to the Solution Architect. Software remains on `0.1.0-SNAPSHOT`, and Architecture remains `1.1.26`. [Closure instruction][closure-task] · [Software Development Praxis §8][software-closure]

[pending]: ../../review/software-0.1.0/hcrl-software-0.1.0-014.pending.md
[history-1]: ../../review/software-0.1.0/hcrl-software-0.1.0-014.pending.md#dr-1
[history-2]: ../../review/software-0.1.0/hcrl-software-0.1.0-014.pending.md#dr-2
[history-3]: ../../review/software-0.1.0/hcrl-software-0.1.0-014.pending.md#dr-3
[history-4]: ../../review/software-0.1.0/hcrl-software-0.1.0-014.pending.md#dr-4
[history-5]: ../../review/software-0.1.0/hcrl-software-0.1.0-014.pending.md#dr-5
[history-6]: ../../review/software-0.1.0/hcrl-software-0.1.0-014.pending.md#dr-6
[history-7]: ../../review/software-0.1.0/hcrl-software-0.1.0-014.pending.md#dr-7
[history-8]: ../../review/software-0.1.0/hcrl-software-0.1.0-014.pending.md#dr-8
[history-9]: ../../review/software-0.1.0/hcrl-software-0.1.0-014.pending.md#dr-9
[history-10]: ../../review/software-0.1.0/hcrl-software-0.1.0-014.pending.md#dr-10
[history-11]: ../../review/software-0.1.0/hcrl-software-0.1.0-014.pending.md#dr-11
[history-12]: ../../review/software-0.1.0/hcrl-software-0.1.0-014.pending.md#dr-12
[history-13]: ../../review/software-0.1.0/hcrl-software-0.1.0-014.pending.md#dr-13
[history-14]: ../../review/software-0.1.0/hcrl-software-0.1.0-014.pending.md#dr-14
[predecessor]: hcrl-software-0.1.0-013.complete.md
[prior-qualifications]: hcrl-software-0.1.0-013.complete.md#dr-3
[pragma]: hcrl-software-0.1.0-012.complete.md
[architecture]: ../../../../architecture-release.json
[spec]: ../../../../docs/backlog/BacklogItem-0008-Calliope-InformationUnit-Digest.v000.004.md
[spec-acceptance]: ../../review/software-0.1.0/hcrl-software-0.1.0-014.pending.md#specification-acceptance
[candidate]: ../../evidence/software-0.1.0/014/after/candidate-003/bl-0008-candidate-003.patch
[candidate-hash]: ../../evidence/software-0.1.0/014/after/candidate-003/bl-0008-candidate-003.patch.sha256
[delta-review]: ../../evidence/software-0.1.0/014/after/ai-agent-reports/20261130T105957Z-bl-0008-candidate-003-independent-delta-review-report.md
[acceptance]: ../../evidence/software-0.1.0/014/before/ai-agent-tasks/20261130T110607Z-bl-0008-candidate-003-acceptance-task.md
[acceptance-report]: ../../evidence/software-0.1.0/014/after/ai-agent-reports/20261130T110934Z-bl-0008-candidate-003-acceptance-and-provenance-report.md
[recovered]: ../../evidence/software-0.1.0/014/before/ai-agent-tasks/20261130T103911Z-bl-0008-candidate-002-bounded-corrections-task-recovered.md
[original-task]: ../../evidence/software-0.1.0/014/before/ai-agent-tasks/unresolved-bl-0008-candidate-002-bounded-corrections-task.md
[original-report]: ../../evidence/software-0.1.0/014/after/ai-agent-reports/20261130T104648Z-bl-0008-candidate-003-implementation-report.md
[closure-task]: ../../evidence/software-0.1.0/014/before/ai-agent-tasks/20261130T111152Z-bl-0008-hcrl-014-closure-task.md
[closure-report]: ../../evidence/software-0.1.0/014/after/ai-agent-reports/20261130T111550Z-bl-0008-hcrl-014-closure-report.md
[software-closure]: ../../../governance/software-development-praxis.md#8-closure-git-verification-and-next-baseline
