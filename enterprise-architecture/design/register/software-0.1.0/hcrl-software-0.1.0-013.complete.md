<!-- Copyright (c) 2026 Mark Hunter. SPDX-License-Identifier: GPL-3.0-or-later -->

| Decision Review | Subject | Solution Architect Disposition | Comment |
| --- | --- | --- | --- |
| [DR-1](#dr-1) | BL-0007 Candidate 001 implementation acceptance | Accepted with qualifications | Independent review found no blocking code defect against the five BL-0007 criteria. Acceptance binds the exact Candidate 001 SHA-256 and the DR-3 qualifications. |
| [DR-2](#dr-2) | Additive public helper visibility | Authorised — bounded; retained | The bounded authorisation for `Deltion.of(...)`, `Deltion.requireSuccessor(...)` and `OperationalCanonical.topicText(...)` / `parseTopic(...)` is retained without extension. |
| [DR-3](#dr-3) | Verification results and continuing qualifications | Accepted qualifications | Package-level compatibility implications and the four carried HCRL 012 obligations are accepted as continuing qualifications, not resolutions. |
| [DR-4](#dr-4) | Task/Report event timestamps | Explicit exception — `UNRESOLVED` preserved | The unavailable implementation Task and Report event timestamps and filename prefixes remain `UNRESOLVED`; no inferred or fabricated time is substituted. |
| [DR-5](#dr-5) | Bounded Minutiae | Accepted — limited | Candidate, source, branch and report provenance retained as directed. This is not implementation acceptance. |

# HCRL software-0.1.0 / 013 — BL-0007 Calliope Model Architecture Refactoring

**Status** · Complete for the accepted BL-0007 Calliope model architecture
refactoring development increment, with the continuing qualifications in DR-3.
The Solution Architect authorised the implementation commit, the closure-record
commit and the push in the [Git authorisation instruction][git-task]; no merge,
tag or release is authorised. The [retained review][review-record] preserves the
decision history, and the [reviewed pending snapshot][reviewed-pending]
preserves the exact reviewed input.

**Target and predecessor** · `software-0.1.0`, iteration `013`, on the
`0.1.0-SNAPSHOT` development line. The immediate accepted development
increment is BL-0006, registered in [software HCRL 012][predecessor], whose
accepted implementation commit `1302b9e0333e383e89836c2587fe68ab11e9f543` is an
ancestor of the BL-0007 base. The maintained software release allocation and
first formal baseline remain subject to the separately governed process.

**Architecture baseline** · `architecture-release.json` remains `1.1.26`. No
Architecture increment or Continuum publication is part of this software
transition.

**Backlog authority** · [Backlog Item 0007 revision 000.002][backlog], reviewed
and approved by the Solution Architect.

**Originating state** · Branch `feature/BL-0007-Calliope-Model-Architecture-Refactoring`,
commit `fe834fd1e8e34973e1857cbc18fb75f13d03bebe`, tree
`28ac816a7b2706d66f31f2607252445a77df4f2a`. `mainline`, the branch upstream and
the remote `mainline` and feature heads all resolved to that commit at closure
preflight.

<a id="dr-1"></a>
## DR-1 — Candidate 001 implementation acceptance

**Review finding** · The independent review of Candidate 001 found no blocking
code defect against the five accepted BL-0007 criteria.

**Exact candidate** · [Candidate 001 patch][candidate] ([sidecar][candidate-sha])
against the originating commit above: 19 Calliope files, 339 insertions and 84
deletions. Accepted SHA-256:

```text
551a58851dbfbbcf4f04206f150e390a836b8534e8013d5a8db2eab4815e8d48
```

At closure preflight the sidecar checksum passed, the patch reverse-applied
cleanly against the worktree, and the regenerated worktree diff against the base
reproduced the same SHA-256. The candidate was not changed after review.

### Solution Architect disposition

**Accepted with qualifications.** In the [review disposition and closure
instruction][closure-task], the Solution Architect accepted Candidate 001 with
the qualifications recorded in DR-3, including the package-level compatibility
implications and carried HCRL 012 obligations. Acceptance covers the Calliope
package refactoring: `Deltion` in `operations.entity`; operational metadata and
reusable references in `operations.entity.datatypes`; `Pragma` and
`PragmaAssembly` in `workflow.entity`; the updated tests and package
documentation; and the DR-2 helper visibility. Naming and InformationUnit
placements are unchanged. Acceptance allocates no software release and supplies
no Git, tag, merge or deployment authority.

| Criterion | Accepted result |
| --- | --- |
| AC-1 — Package hierarchy and cohesion | Accepted. Specified placements; operations has no workflow dependency; workflow depends on operations. |
| AC-2 — Accepted model behaviour | Accepted. Calliope 405 tests, 0 failures, errors or skips; identity, reference, transition and adapter-compatibility tests preserved. |
| AC-3 — Format and dependency boundaries | Accepted. No POM/dependency delta; `jdeps` lists only `java.base` and `java.xml`; canonical attributes and references unchanged. |
| AC-4 — Invariants and educational documentation | Accepted. Package and helper documentation; aliasing, immutable exposure, invalid-key, safe-diagnostic and rejected-successor tests. |
| AC-5 — Integrated verification and review | Accepted with the DR-3 qualifications. Reactor PASS across 50 modules; ArchUnit and runtime integration remain unverified. |

<a id="dr-2"></a>
## DR-2 — Additive public helper visibility

**Solution Architect disposition** · Authorised — bounded, and retained by the
[closure instruction][closure-task]. In the implementation interaction the
Solution Architect answered **“yes”** to the explicit question whether the
package split may widen public visibility despite the accepted Deltion/Pragma
construction boundary; the exact exchange is retained in the [implementation
Task][task].

The authorised additions are exactly `Deltion.of(...)`,
`Deltion.requireSuccessor(...)`, and `OperationalCanonical.topicText(...)` /
`parseTopic(...)`. The `Deltion` and `Pragma` constructors remain private;
`Deltion.of(...)` performs common structural validation only, and role-specific
validation remains in `PragmaAssembly`. Canonical reference grammar helpers
remain package-scoped. The authorisation is not an unrestricted API expansion.

<a id="dr-3"></a>
## DR-3 — Verification and continuing qualifications

**Submitted verification** · Linux, OpenJDK `21.0.13.1`, Maven `3.8.7`.
`mvn -q test -pl calliope` passed 405 tests with 0 failures, errors and skips;
`timeout 520s mvn test` reported all 50 reactor modules `SUCCESS`. The
architecture selector reported `No tests to run`. The [Implementation
Report][report] retains Javadoc, `jdeps`, POM and patch evidence.

**Closure verification** · Against the unchanged candidate worktree,
`timeout 540s mvn -o -B -ntp verify` exited `0`: all 50 reactor modules
`SUCCESS`, Calliope 405 tests with 0 failures, errors and skips (**PASS**).
`jdeps --ignore-missing-deps --list-deps calliope/target/classes` listed
`java.base` and `java.xml` (**PASS**).
`timeout 150s mvn -o -B -ntp test -pl paradeigma/paradeigma-test -am '-Dtest=*ArchitectureTest' -Dsurefire.failIfNoSpecifiedTests=false`
built successfully and reported `No tests to run` (**UNRESOLVED** coverage).

### Solution Architect disposition

**Accepted qualifications.** The Solution Architect accepted these
qualifications as recorded in the [reviewed pending HCRL][reviewed-pending].
They continue; none is claimed resolved.

| Qualification | Continuing treatment |
| --- | --- |
| **ArchUnit coverage remains unverified.** The selector discovered zero architecture tests. | Carried from [HCRL 012 DR-2][predecessor-dr-2]: record the actual result at the applicable architecture or runtime acceptance review when the suite is available. |
| **Cross-module runtime integration remains unverified.** This Calliope-only refactor executed no runtime integration. | Carried from HCRL 012: establish managed interactions and regression results in the owning runtime components' integration work before accepting that integration. |
| **Duplicate raw attribute-key rejection belongs to storage-carrier decoding.** A Java `Map` can collapse duplicates before Calliope receives it. | Carried from HCRL 012: the storage-carrier adapter must reject duplicate raw keys and demonstrate rejection before acceptance for managed use. |
| **Governed metadata mutation authorisation belongs to the runtime.** The detached model validates structure and transitions only. | Carried from HCRL 012: the runtime must establish and verify authorisation at the managed mutation boundary before accepting managed mutation. |
| **Package-level compatibility.** Relocated public types change Java fully-qualified names from `model.core.operational` to `model.core.operations.entity`, `model.core.operations.entity.datatypes` and `model.core.workflow.entity`. | In-repository consumers were updated and verified. External consumers were unavailable for verification and may require source/import updates and rebuilds. No serialized class names or canonical attribute strings changed. |

<a id="dr-4"></a>
## DR-4 — Task/Report temporal provenance

**Solution Architect disposition** · **Explicit exception.** The
[implementation Task][task] `Task-Issued-At` and filename prefix, and the
[Implementation Report][report] `Report-Produced-At` and filename prefix, remain
`UNRESOLVED`. The exception permits closure with that status preserved. No
inferred, fabricated, Git, filesystem, unrelated-command or current-clock time is
substituted, and the filenames are not renamed.

**Disclosed but not applied** · During closure the Junie session task log
(`session-261130-120551-ga8q/tasks.json`) was found to record `startedAtMs`
`1796000753813` (`2026-11-30T01:05:53.813Z`) for the implementation prompt.
Under this exception the record is not adopted as `Task-Issued-At`; adopting it
would require a separate Solution Architect disposition. No comparable
completed-emission event was found for the Implementation Report.

**Closure records** · The [closure Task][closure-task] carries the attributable
`Task-Issued-At` `2026-11-30T02:22:40.921Z` from the same task log, and the
[closure Report][closure-report] carries its own `Report-Produced-At`. Neither
relies on the exception.

<a id="dr-5"></a>
## DR-5 — Bounded Minutiae

Candidate patch and SHA-256 sidecar, originating commit/tree, branch, upstream
and remote correspondence, the reviewed pending snapshot (uncompressed SHA-256
`3f28ade6c8d8a4a8a71642b9829c126857924053fd1d0b13ee86e49c5cfb78cc`), and the
implementation and closure Task/Report links are retained at their originating
locations. Root Architecture release authority is unchanged.

```text
Minutiae-Accepted: Yes — limited
Comment: Limited to candidate identity, source/branch correspondence and Task/Report provenance retained as directed in the closure instruction. DR-4 temporal exception applies. This is not implementation acceptance.
```

## Closure and resulting state

Software remains `0.1.0-SNAPSHOT` and Architecture remains `1.1.26`. This
development increment supplies no release, tag or `mainline` merge.

**Repository transition** · Authorised by the [Git authorisation
instruction][git-task] on branch
`feature/BL-0007-Calliope-Model-Architecture-Refactoring`. The implementation
commit `eed5e7257c1e4006579be9f8f4247b66d185a0d8` (parent `fe834fd`, tree
`277327611d630e3a15faea17f9af6f32a5f51b52`) contains only Candidate 001: its
diff from the base reproduces the accepted SHA-256, and its tree is identical
to the tree produced by applying the candidate patch to the base. The
closure-record commit is its successor containing these records and the
supporting evidence. Under Software Development Praxis §8 this record does not
contain its own commit hash. The [Git transition Report][git-report] records
the verified pre-push state; the closure-record commit identity, push result
and remote correspondence are verified after the push and reported to the
Solution Architect as post-emission Git-state verification.

[predecessor]: hcrl-software-0.1.0-012.complete.md
[predecessor-dr-2]: hcrl-software-0.1.0-012.complete.md#dr-2
[backlog]: ../../../../docs/backlog/BacklogItem-0007-Calliope-Model-Architecture-Refactoring.v000.002.md
[task]: ../../evidence/software-0.1.0/013/before/ai-agent-tasks/UNRESOLVED-bl-0007-calliope-model-architecture-refactoring-task.md
[report]: ../../evidence/software-0.1.0/013/after/ai-agent-reports/UNRESOLVED-bl-0007-calliope-model-architecture-refactoring-implementation-report.md
[candidate]: ../../evidence/software-0.1.0/013/after/candidate-001/bl-0007-candidate-001.patch
[candidate-sha]: ../../evidence/software-0.1.0/013/after/candidate-001/bl-0007-candidate-001.patch.sha256
[reviewed-pending]: ../../evidence/software-0.1.0/013/before/acceptance-review/hcrl-software-0.1.0-013.pending.md.gz
[closure-task]: ../../evidence/software-0.1.0/013/before/ai-agent-tasks/20261130T022240Z-bl-0007-candidate-001-review-disposition-closure-task.md
[closure-report]: ../../evidence/software-0.1.0/013/after/ai-agent-reports/20261130T024612Z-bl-0007-candidate-001-review-disposition-closure-report.md
[review-record]: ../../review/software-0.1.0/hcrl-software-0.1.0-013.pending.md
[software-closure]: ../../../governance/software-development-praxis.md#8-closure-git-verification-and-next-baseline
[git-task]: ../../evidence/software-0.1.0/013/before/ai-agent-tasks/20261130T030251Z-bl-0007-git-commit-and-push-authorisation-task.md
[git-report]: ../../evidence/software-0.1.0/013/after/ai-agent-reports/20261130T030552Z-bl-0007-git-commit-and-push-transition-report.md
