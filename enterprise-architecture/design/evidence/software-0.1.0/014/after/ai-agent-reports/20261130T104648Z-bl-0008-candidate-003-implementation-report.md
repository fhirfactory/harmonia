Report-Produced-At: 2026-11-30T10:46:48.852587Z

Event source: architecture_review_evidence.emit_record system UTC clock immediately after completed initial Report emission; field/filename synchronization is provenance maintenance.

# BL-0008 Candidate 003 — Bounded Corrections Report

**Result** · Candidate 003 is prepared for independent Codex review and separate Solution Architect disposition. HCRL 014 remains pending; no acceptance, closure, commit, push or release action is claimed.

**Task** · [Bounded-corrections Task](../../before/ai-agent-tasks/unresolved-bl-0008-candidate-002-bounded-corrections-task.md). Its exact instruction-entry timestamp was unavailable and is explicitly unresolved for Solution Architect treatment; it was not inferred from the minute-only prompt metadata.

**Accepted specification** · [BL-0008 revision 000.004](../../../../../../../docs/backlog/BacklogItem-0008-Calliope-InformationUnit-Digest.v000.004.md), SHA-256 `49f16e98485127c1fb145b26994dfff4a9416bcde546fbbdf7c8aa78f106ba37`; unchanged.

**Baseline and candidate** · Branch `feature/BL-0008-Calliope-InformationUnit-Digest`; base `1eaac7979bb7e0e41b6b731c4527a7fd358065e8`; Architecture `1.1.26`; software line `0.1.0-SNAPSHOT`. Candidate 002 patch SHA-256 remains `09c60dba2a728d5855982f43f93f613210ff6a23ff20af8050fbd68aaff8b71d`. [Candidate 003 patch](../candidate-003/bl-0008-candidate-003.patch), SHA-256 `f25edef83e567bf7b5614f1136bb494a86a5ccf66ccfc1900d2dcd5e38cacffd`; [checksum sidecar](../candidate-003/bl-0008-candidate-003.patch.sha256).

## Independent-review finding dispositions

1. **README filter signatures — corrected.** `calliope/README.md` now identifies `digest.filter(mask)` and `mask.filter(digest)` as the reciprocal whole-mask operations. It separately explains that `mask.filter(digest, qualifierMask, valueMask)` uses only the supplied pair and ignores receiver criteria. No API was added.
2. **Regression assertions — added.** Tests now build the AC-2 Digest entry from the documented literal, verify enum lookup misses on a version-2-only Digest, compare versioned value strings directly, retain Managed Revision 7 through mixed batch edits, prove qualifier/value matches cannot be combined across separate entries, and verify explicit-pair filtering ignores opposing receiver criteria.
3. **Reference-equality maps — corrected as a contract violation.** `IdentityHashMap` is a valid `Map` implementation and can expose two distinct String references with equal criterion-name text. Because both entries reach the public API, silently copying them to a normal map discards a named criterion and violates textual name uniqueness. `of(Map)`, batch `add(Map)`, and batch `replace(Map)` now reject visible duplicate textual names as `INCONSISTENT_INPUT` before publishing a result. Focused tests cover all three paths and verify the source mask remains unchanged. This rejects the malformed duplicate-name input; it does not add architectural or API behavior.

## AC-1 through AC-11 correspondence

| Criterion | Candidate 003 evidence and retained behavior |
| --- | --- |
| AC-1 | Immutable version-qualified Digest entries, defensive construction, exact lookup, projections and equality remain covered by `InformationUnitDigestTest`. |
| AC-2 | Literal binding `System=Harmonia.Scope=Ingress.DigestEntry:1=Interface`, enum correspondence, exact lookup and version-2-only enum misses are asserted in `InformationUnitDigestTest`. |
| AC-3 | Builder defaults, detached edits, same-UUID revisions, clone behavior and empty minimum-metadata inheritance remain covered by `InformationUnitDigestRevisionTest`. |
| AC-4 | API documentation is corrected; doclint passed with only the two pre-existing `InformationModelException` comment warnings. |
| AC-5 | No Themis, Petasos, Praxis, persistence or authorization API/dependency was added; selection remains data-only. |
| AC-6 | Exact and mask lookup behavior remains covered by `InformationUnitDigestTest`; no Topic/TopicMask implementation changed. |
| AC-7 | Atomic edits, value-version-sensitive revision evidence and Managed Revision 7 retention are asserted by Digest and revision tests. |
| AC-8 | Named criteria and unique textual names are covered by collection tests and new duplicate-name `IdentityHashMap` checks for construction and batch updates. |
| AC-9 | Same-entry AND, union selection, cross-entry non-match, reciprocal whole-mask selection and receiver-independent explicit-pair selection are tested in `InformationUnitDigestMaskTest`. |
| AC-10 | Strict preconditions, atomic batches, source immutability and no-op identity remain covered by the mask and Digest tests. |
| AC-11 | Role-preserving readable projections and redacted diagnostics remain covered by existing tests; this correction does not change projection behavior. |

## Change scope

Candidate 003 is the full 14-path Calliope candidate against the stated base. Relative to Candidate 002, the bounded correction touches only `calliope/README.md`, `InformationUnitDigestMask.java`, `InformationUnitDigestTest.java`, `InformationUnitDigestMaskTest.java`, and `InformationUnitDigestRevisionTest.java`. No POM, accepted specification, Topic or TopicMask source changed. Candidate 001 and Candidate 002 patches and sidecars remain byte-for-byte unchanged.

## Verification

| Command | Outcome |
| --- | --- |
| `timeout 150s mvn -o -B -ntp -pl calliope -Dtest=InformationUnitDigestTest,InformationUnitDigestMaskTest,InformationUnitDigestRevisionTest test` before the fix | **FAIL as expected** — 18 tests; the two new duplicate-map assertions failed because no exception was thrown. This reproduced the review finding. |
| Same focused command after the fix | **PASS** — 18 tests, 0 failures, 0 errors, 0 skipped. |
| `timeout 150s mvn -o -B -ntp test -pl calliope` | **PASS** — 423 tests, 0 failures, 0 errors, 0 skipped. |
| `timeout 480s mvn -o -B -ntp verify` | **PASS** — all 50 reactor modules; Calliope ran 423 tests. Other modules had no tests or reported no tests to run; empty-module JAR warnings did not fail the build. |
| `timeout 180s mvn -o -B -ntp test -pl paradeigma/paradeigma-test -am -Dtest=*ArchitectureTest -Dsurefire.failIfNoSpecifiedTests=false` | **UNRESOLVED** — build succeeded but the selector found no test sources and Surefire reported no tests to run. This does not resolve DR-12. |
| `timeout 60s javadoc -quiet -Xdoclint:all -d calliope/target/bl-0008-candidate-003-javadoc -sourcepath calliope/src/main/java -classpath calliope/target/classes -subpackages net.fhirfactory.harmonia.model.core.information.entity` | **PASS with existing warnings** — exit 0; only the two pre-existing missing-comment warnings on `InformationModelException.category` and `.field`. |
| Candidate patch/hash and scope checks | **PASS** — Candidate 003 sidecar and reverse-application check validated; accepted specification and Candidate 001/002 patch checksums remain unchanged; no Topic/TopicMask or POM diff. |

## Qualifications and disposition

- DR-12 remains **Not recorded** and its architecture-test coverage remains **UNRESOLVED**. No separate cross-module runtime integration or deployed-service integration tests were run; the Maven result is limited to executed module/reactor tests.
- The bounded Task's original instruction-entry timestamp and filename prefix remain explicitly unresolved for Solution Architect treatment under the provenance contract.
- Candidate 003 is unaccepted and is submitted only for independent Codex review. HCRL 014 remains pending; no release, commit, push or deployment was performed.

See [pending HCRL DR-14](../../../../../review/software-0.1.0/hcrl-software-0.1.0-014.pending.md#dr-14) for the corresponding review record.