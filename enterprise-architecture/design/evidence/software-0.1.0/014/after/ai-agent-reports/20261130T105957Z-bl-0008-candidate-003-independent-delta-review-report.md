Report-Produced-At: 2026-11-30T10:59:57.830842Z

Event source: architecture_review_evidence.emit_record system UTC clock immediately after completed initial Report emission; field/filename synchronization is provenance maintenance.

<!-- Copyright (c) 2026 Mark Hunter. SPDX-License-Identifier: GPL-3.0-or-later -->

# BL-0008 Candidate 003 independent delta review

**Verdict · PASS WITH QUALIFICATIONS.** Candidate 003 addresses all three low-severity findings and continues to conform to the accepted specification. Recommend Solution Architect acceptance of the exact Calliope increment with explicit treatment of DR-12 verification limits and the DR-14 provenance action below. [Accepted specification][spec] · [Pending HCRL][hcrl]

## Provenance and scope

The branch is `feature/BL-0008-Calliope-InformationUnit-Digest`, HEAD `1eaac7979bb7e0e41b6b731c4527a7fd358065e8`, tree `9ab957315a48719c63588bb8098bfd4546c76652`. Verified the specification SHA-256 `49f16e98485127c1fb145b26994dfff4a9416bcde546fbbdf7c8aa78f106ba37`, Candidate 002 SHA-256 `09c60dba2a728d5855982f43f93f613210ff6a23ff20af8050fbd68aaff8b71d` and Candidate 003 SHA-256 `f25edef83e567bf7b5614f1136bb494a86a5ccf66ccfc1900d2dcd5e38cacffd`. Candidate 003 matches its sidecar and reverse-applies cleanly. Both patches replayed with whitespace checking on independent copies of the committed Maven sources. Candidate 003 matched all 14 worktree Calliope paths byte-for-byte. The comparison found the same five delta files as the implementation report: the Calliope README, `InformationUnitDigestMask.java` and the three focused Digest test files. Naming, POMs, the accepted specification and historical candidates retain their entry bytes. [Review Task][task] · [Candidate 002][prior-patch] · [Candidate 003][patch] · [Checksum][checksum] · [Implementation report][junie]

## Candidate 002 findings

| Finding | Disposition and evidence |
| --- | --- |
| Reciprocal filter documentation | **Resolved.** The README identifies `digest.filter(mask)` and `mask.filter(digest)` as the reciprocal whole-mask operations. It describes the three-argument overload separately as evaluating only the supplied pair. Existing public method signatures are preserved. [Calliope README][readme] |
| Regression assertions | **Resolved.** The AC-2 fixture starts with the documented literal version-1 qualifier, compares its complete canonical identity and checks both enum getters against version-2-only input. Value-version checks compare canonical values. The effective mixed IU batch starts at Managed Revision 7 and retains it. A two-entry negative fixture proves the key and value cannot match independently across entries. A populated opposing receiver verifies pair-only filtering. Existing immutable result and strict/no-op assertions still execute. [Binding test][binding] · [Value-version assertion][value-version] · [Batch fixture][revision-tests] · [Cross-entry test][cross-entry] · [Explicit-pair test][pair] |
| Reference-equality maps | **Resolved.** Named construction and shared batch add/replace validation use a private ordinary HashMap and `putIfAbsent` to reject incoming duplicate textual names as `INCONSISTENT_INPUT` on `digestMask.name`. Validation completes before any successor copy is published. Existing name uniqueness holds for ordinary Map input, and the collection path retains duplicate rejection. The new tests use different criteria under two distinct String references with equal text and check source preservation. An independent probe also rejected identical duplicate criteria mixed with a valid entry on all three entry points, while retaining input and source and preserving ordinary no-op identity. [Construction][mask] · [Batch validation][batch] · [Construction test][construction-test] · [Update test][updates-test] |

## AC-1 through AC-11 regression assessment

| Criterion | Assessment |
| --- | --- |
| AC-1 | **PASS.** Digest construction and immutable version-qualified entries retain the Candidate 002 behavior and focused coverage. |
| AC-2 | **PASS.** The binding remains `System=Harmonia.Scope=Ingress.DigestEntry:1=Interface`. The new literal and version-mismatch cases exercise the implementation through the public lookup APIs. |
| AC-3 | **PASS.** IU equality and derivation are unchanged. Clones carry the Digest, minimum-metadata successors start empty unless explicitly supplied, and existing lifecycle and provenance checks pass. |
| AC-4 | **QUALIFIED.** Corrected usage documentation, local conformance checks and doclint support the implementation. Full ArchUnit coverage and runtime evidence remain subject to DR-12. |
| AC-5 | **PASS for detached scope.** The production delta validates names within the existing Calliope value. Topic/TopicMask, Themis, consumer responsibilities and dependencies retain their contracts. |
| AC-6 | **PASS.** Exact and mask lookups retain version-sensitive keys and original immutable entries. The version-only value assertion now compares full canonical data. |
| AC-7 | **PASS.** Mixed IU edits preserve the expected Managed Revision and same UUID. Atomic rejection and no-op behavior retain their tested scope. |
| AC-8 | **PASS.** Named-mask validation now rejects visible textual duplicates even when the source Map uses reference equality. Different names can still hold equal criteria. |
| AC-9 | **PASS.** Both whole-mask calls remain equivalent. Split-entry mismatch, explicit-pair receiver independence, normal-result parity and independent immutable results are exercised. |
| AC-10 | **PASS.** Strict preconditions and no-op identity remain covered. Duplicate-name validation precedes batch publication and preserves the existing source. |
| AC-11 | **PASS.** Immutable readable projections, explicit universality, roles, containment and redacted diagnostics retain their existing behavior and tests. |

The delta changes only named-criterion input validation in production. The [Candidate 002 assessment][prior-review] remains relevant to the unchanged source paths, with independent replay and the full regression suite repeated here.

## Independent verification and test counts

| Check | Outcome |
| --- | --- |
| Candidate 003 focused tests copied to an isolated Candidate 002 replay, then `timeout 150s mvn -o -B -ntp -pl calliope -Dtest=InformationUnitDigestTest,InformationUnitDigestMaskTest,InformationUnitDigestRevisionTest test` | **FAIL**, expected reproduction. 18 tests, two failures and zero errors or skips. The named-construction and batch-update tests failed at the new `assertThrows` because Candidate 002 silently collapsed visible duplicates. |
| Same focused command on exact Candidate 003 | **PASS**, 18 tests with zero failures, errors and skips. |
| `timeout 150s mvn -o -B -ntp test -pl calliope` | **PASS**, 423 tests across 33 suites with zero failures, errors and skips. |
| `timeout 480s mvn -o -B -ntp verify` on clean Candidate 003 replay | **PASS**, all 50 reactor modules. All 33 executed suites and 423 tests were in Calliope. |
| `timeout 180s mvn -o -B -ntp test -pl paradeigma/paradeigma-test -am '-Dtest=*ArchitectureTest' -Dsurefire.failIfNoSpecifiedTests=false` on base and Candidate 003 | **UNRESOLVED** coverage. Both builds exited successfully and reported no test sources and no tests to run. |
| `timeout 60s javadoc -quiet -Xdoclint:all` for the InformationUnit package hierarchy and `timeout 30s jdeps --ignore-missing-deps --list-deps calliope/target/classes` | **PASS**. Doclint emitted the two existing `InformationModelException` field-comment warnings. Dependencies were `java.base` and `java.xml`. |

Runs used OpenJDK 21.0.13.1 and Maven 3.8.7, offline. The reported counts reconcile. Both candidate source trees have seven Digest, six DigestMask and five DigestRevision test methods. Candidate 003 adds assertions inside those 18 methods, which remain a subset of the 423 Calliope tests. The two pre-fix failures are failed test methods within that subset. No cross-module runtime or deployed-service tests ran.

## DR-14 Task provenance

The retained [bounded-corrections Task][junie-task] marks both `Task-Issued-At` and the filename prefix unresolved. The missing precise entry time is recoverable. In Junie's `session-261130-204059-76bj/events.jsonl`, line 3297 is the operative `UserPromptEvent`, with `requestId` `prompt-261130-213911-1xsh` and `timestampMs` `1796035151899`, or **2026-11-30T10:39:11.899Z**. The immediately following `TaskStartedEvent` links that request ID to Junie task `task-261130-213912-ak2z`. Its start event is distinct. The prompt explicitly names the Candidate 002 checksum and the prior Codex review. The full event prompt UTF-8 SHA-256 is `cf800cf38c53f4cda282be89bf9625c50fd3dd037740e606b34e4fff4e678a29`. The retained Task is an abridged rendering of that prompt and covers the operative scope and constraints. A correction should preserve the exact recovered wording as well as the event time.

Recommend an authorised additive provenance correction in iteration 014 using the authoritative prompt-entry event and prefix `20261130T103911Z-`. Retain the existing unresolved Task and Implementation Report bytes, including the original Report emission time and historical links. A timestamped successor record can identify the superseded temporal statement, link the original and preserve the full operative wording. The layout checker will continue to report the unresolved original if it remains among the active AI Task records. If formal closure requires resolving that machine result, the Solution Architect can disposition the historical record explicitly or authorise a mechanical active-record transition that preserves the original bytes and traceability. The present review leaves the original evidence in place. [Provenance contract][provenance] · [Candidate 003 report][junie]

## Recommended disposition

- **DR-12.** Carry the ArchUnit gap and unexecuted runtime integration as explicit qualifications for this Calliope-only increment. The same zero-test selector result exists on the committed predecessor. The verification obligation and follow-through remain at the owning architecture and runtime scopes. The reactor and focused coverage support the detached model and its integrated Maven build. [DR-12][dr12] · [Prior accepted qualification][prior-verification] · [Software Development Praxis §6][software-praxis]
- **DR-14.** Accept the bounded corrections in exact Candidate 003 once the verification qualifications are dispositioned. Authorise the additive provenance treatment for the recovered Task event or explicitly disposition the outstanding historical record before closure. Candidate 002 and its verification remain historical. [DR-14][dr14]

Candidate 003 and HCRL 014 remain pending Solution Architect disposition.

[spec]: ../../../../../../../docs/backlog/BacklogItem-0008-Calliope-InformationUnit-Digest.v000.004.md
[hcrl]: ../../../../../review/software-0.1.0/hcrl-software-0.1.0-014.pending.md
[dr12]: ../../../../../review/software-0.1.0/hcrl-software-0.1.0-014.pending.md#dr-12
[dr14]: ../../../../../review/software-0.1.0/hcrl-software-0.1.0-014.pending.md#dr-14
[task]: ../../before/ai-agent-tasks/20261130T105356Z-bl-0008-candidate-003-independent-delta-review-task.md
[junie-task]: ../../before/ai-agent-tasks/unresolved-bl-0008-candidate-002-bounded-corrections-task.md
[junie]: 20261130T104648Z-bl-0008-candidate-003-implementation-report.md
[prior-review]: 20261130T103454Z-bl-0008-candidate-002-independent-review-report.md
[prior-patch]: ../candidate-002/bl-0008-candidate-002.patch
[patch]: ../candidate-003/bl-0008-candidate-003.patch
[checksum]: ../candidate-003/bl-0008-candidate-003.patch.sha256
[prior-verification]: ../../../../../register/software-0.1.0/hcrl-software-0.1.0-013.complete.md#dr-3
[software-praxis]: ../../../../../../governance/software-development-praxis.md#6-solution-wide-candidate-submission-and-evidence
[provenance]: ../../../../../../governance/architecture-change-provenance.md#ai-agent-activity-provenance
[readme]: ../../../../../../../calliope/README.md#L301
[mask]: ../../../../../../../calliope/src/main/java/net/fhirfactory/harmonia/model/core/information/entity/datatypes/InformationUnitDigestMask.java#L47
[batch]: ../../../../../../../calliope/src/main/java/net/fhirfactory/harmonia/model/core/information/entity/datatypes/InformationUnitDigestMask.java#L323
[binding]: ../../../../../../../calliope/src/test/java/net/fhirfactory/harmonia/model/core/information/entity/InformationUnitDigestTest.java#L90
[value-version]: ../../../../../../../calliope/src/test/java/net/fhirfactory/harmonia/model/core/information/entity/InformationUnitDigestTest.java#L151
[revision-tests]: ../../../../../../../calliope/src/test/java/net/fhirfactory/harmonia/model/core/information/entity/InformationUnitDigestRevisionTest.java#L68
[cross-entry]: ../../../../../../../calliope/src/test/java/net/fhirfactory/harmonia/model/core/information/entity/InformationUnitDigestMaskTest.java#L40
[pair]: ../../../../../../../calliope/src/test/java/net/fhirfactory/harmonia/model/core/information/entity/InformationUnitDigestMaskTest.java#L135
[construction-test]: ../../../../../../../calliope/src/test/java/net/fhirfactory/harmonia/model/core/information/entity/InformationUnitDigestMaskTest.java#L87
[updates-test]: ../../../../../../../calliope/src/test/java/net/fhirfactory/harmonia/model/core/information/entity/InformationUnitDigestMaskTest.java#L210
