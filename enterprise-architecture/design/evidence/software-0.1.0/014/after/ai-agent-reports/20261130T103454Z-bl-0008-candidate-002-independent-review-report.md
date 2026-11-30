Report-Produced-At: 2026-11-30T10:34:54.189229Z

Event source: architecture_review_evidence.emit_record system UTC clock immediately after completed initial Report emission; field/filename synchronization is provenance maintenance.

<!-- Copyright (c) 2026 Mark Hunter. SPDX-License-Identifier: GPL-3.0-or-later -->

# BL-0008 Candidate 002 independent implementation review

**Verdict · PASS WITH QUALIFICATIONS.** The exact candidate conforms to the supported Calliope behavior in the accepted specification. Recommend Solution Architect acceptance of the detached-model increment subject to explicit DR-12 dispositions on the inherited verification gaps. The API documentation and focused regression assertions have the low-severity limitations below. [Accepted specification][spec] · [Pending HCRL][hcrl]

## Candidate provenance

Verified revision `000.004` SHA-256 `49f16e98485127c1fb145b26994dfff4a9416bcde546fbbdf7c8aa78f106ba37` and Candidate 002 SHA-256 `09c60dba2a728d5855982f43f93f613210ff6a23ff20af8050fbd68aaff8b71d`, including the patch sidecar. The review branch was `feature/BL-0008-Calliope-InformationUnit-Digest` at `1eaac7979bb7e0e41b6b731c4527a7fd358065e8`, tree `9ab957315a48719c63588bb8098bfd4546c76652`. Replayed the patch on that base's Maven sources under a temporary directory using `git apply --whitespace=error`. All 14 resulting files matched the worktree byte-for-byte. The patch file list, Calliope worktree delta and implementation report file list agree. The reverse-application check also passed. Scope consists of eight production Java files, five of them new, four test files, one package declaration documentation file and one README. The base and patch supply implementation provenance. Candidate 001 remains historical. [Review task][task] · [Junie task][junie-task] · [Implementation report][junie] · [Patch][patch] · [Sidecar][checksum]

## Acceptance criteria assessment

| Criterion | Review assessment and evidence |
| --- | --- |
| AC-1 · Construction and access | **PASS.** Complete canonical strings serve as version-qualified keys. Collection input is copied, null entries and duplicate exact keys are rejected, different versions coexist, and returned entries are immutable. Both IU builders default to an empty Digest. [Digest implementation][digest] · [Digest tests][digest-tests] · [Builder tests][revision-tests] |
| AC-2 · Ingress vocabulary | **PASS.** `Harmonia.Ingress.Interface` resolves to `System=Harmonia.Scope=Ingress.DigestEntry:1=Interface`, with version `1` on the last entry. The definition, parser and README agree. Independently looked up a Digest made with the documented literal, confirmed the original adapter value version, and verified an enum miss against a version-2-only Digest. [Enum][vocabulary] · [Resolver][entry] · [Binding test][binding-test] · [README][binding-doc] |
| AC-3 · Snapshot and derivation | **PASS.** Entry equality includes versions of both Topics. Digest mapping equality is order-independent. IU equality includes Digest. Clone keeps the complete Digest and adds provenance. Minimum-metadata derivation starts with an empty Digest for explicit caller population. Existing metadata and lifecycle rules continue through the accepted builders, and the post-clone revisions are independent. [Entry equality][entry-equality] · [IU derivation][derive] · [Successor builder][minimum] · [Revision tests][revision-tests] |
| AC-4 · Implementation Guide and evidence | **QUALIFIED.** The model is documented, uses structural failure fields and validates inputs before publishing immutable results. The largest touched production Java file is under 500 lines. Reactor, local boundary checks and doclint passed within their recorded scopes. The README's reciprocal-filter wording needs the clarification below. Broader verification requires DR-12 disposition. [README selection][filter-doc] · [Verification basis][software-praxis] |
| AC-5 · Responsibility and disclosure | **PASS for detached scope.** The patch adds no dependencies or changes to Naming, Themis or consumer modules. Selection calls the existing Boolean matcher, diagnostics redact Digest and mask data, and the explicit readable views are documented disclosure surfaces. Package-boundary and InformationStructure tests passed. Access enforcement continues with the owning consumers. [Criterion comparison][criterion] · [Disclosure guidance][binding-doc] |
| AC-6 · Lookup and projections | **PASS.** Exact and mask lookups return the original immutable entry or Topic. Key- and value-side mask operations test the intended Topic and preserve version-qualified map keys. Invalid arguments reject and valid misses produce empty results. [Exact and mask lookup][lookup] · [Mask lookup tests][lookup-tests] |
| AC-7 · Digest edits and atomic revision | **PASS.** Exact-key `add`, `remove` and batch edits are detached. Batch validation rejects duplicate exact targets before creating a value, including otherwise no-op targets. Effective IU edits preserve UUID and expected Managed Revision, and no-ops return the source. An independent probe verified an effective version-only replacement in a mixed IU batch, retaining Managed Revision 7 and the original snapshot. [Digest batch][edit] · [IU revision wrapper][iu-revision] · [IU snapshot creation][iu-snapshot] · [Revision tests][revision-tests] |
| AC-8 · Named mask criteria | **PASS for the specified ordinary Map and collection inputs.** The map copies names and criteria, supports repeated qualifier masks under different names and rejects duplicate names in collection construction. Name validation, complete paired-mask equality and immutable access are covered. See the reference-key map edge below. [Named construction][mask-construction] · [Mask tests][mask-tests] |
| AC-9 · Selection | **PASS.** The two masks AND on one entry. Named criteria OR, and matching short-circuits while filtering emits a deduplicated full union. Both whole-mask entry points are equivalent. The supplied-pair overload ignores receiver criteria. Empty and all-match results are independent values. Public calls preserve TopicMask Boolean failure semantics. Existing tests and an independent cross-entry and opposing-receiver probe corroborate this. [Criterion comparison][criterion] · [Filter APIs][mask-filter] · [Mask tests][mask-tests] |
| AC-10 · Mask updates | **PASS for specified inputs.** Strict add rejects an identical existing name with `overwrite=false`. Strict replace rejects absence with `mustExist=true`. Ordinary upsert, absent removal, valid no-op identity and complete batch validation match the contract. [Strict methods][mask-updates] · [Batch validation][mask-batch] · [Mask update tests][mask-update-tests] |
| AC-11 · Readable projections | **PASS.** Digest output preserves both complete versioned Topics. Mask output preserves the name and both roles, represents universality explicitly, and carries the ordinary canonical expression with containment. Both map levels are immutable. Diagnostics redact data. The independent probe also checked universality on the value side. [Digest projection][digest-projection] · [Mask projection][mask-projection] · [Mask projection tests][mask-projection-tests] |

## Ranked findings and qualifications

1. **Medium · Required verification coverage remains open.** The prescribed ArchUnit selector found zero tests on both the exact predecessor and Candidate 002. The predecessor's `paradeigma/paradeigma-test` contains only its POM. The exploratory test sources were removed at foundation reset commit `7d5c195a`. HCRL 009 DR-2 records that reset, while HCRL 011 DR-5 retains the general requirement and defers suite execution until complete-subsystem implementation. HCRL 013 DR-3 carries the gap forward. Candidate 002 introduces no build or selector delta. Recommend keeping full architecture coverage **UNRESOLVED**, with explicit Solution Architect disposition before using the verification prerequisite for acceptance. The local structure tests and dependency inspection are positive evidence within their narrower scopes. [Foundation reset DR-2][reset] · [HCRL 011 DR-5][iu-verification] · [HCRL 013 DR-3][prior-verification] · [DR-12][dr12]
2. **Medium · The reactor run supplies build and available model regression evidence.** All Surefire reports were from Calliope. Maven ran no Failsafe execution or cross-module runtime tests. The accepted scope is a detached Calliope model. Ingress population, Petasos/Praxis integration, managed persistence and deployed authorization are expressly outside it. There is no changed runtime interaction to exercise specifically for BL-0008. Record unexecuted integrated runtime coverage in DR-12. The Software Development Praxis still requires explicit treatment of applicable solution-wide gaps. Recommend carrying the qualification for this increment and verifying managed interactions in their existing owning work. [Accepted scope][spec-scope] · [Software Development Praxis §6][software-praxis] · [Prior runtime qualification][prior-verification]
3. **Low · The README pairs the wrong filter signatures.** Lines 301–303 place `digest.filter(mask)` and `mask.filter(digest, qualifierMask, valueMask)` together as reciprocal. The reciprocal whole-mask call is `mask.filter(digest)`. The three-argument call uses the explicit pair only. Clarify the documentation before relying on it as a downstream usage guide. The two implementations and their tests establish the specified behavior. [README selection][filter-doc] · [Filter APIs][mask-filter]
4. **Low · A few test assertions leave specific regressions undetected.** The binding test builds its test entry with the same resolver it exercises, and it compares the resolved Topic's raw designation. Add the documented literal as the independent source for the entry and test enum lookup on version-2-only input. The batch revision fixture starts without an established Managed Revision, and the value-version replacement assertion uses version-independent Topic equality. The selection tests exercise single-entry near misses and a positive union. A two-entry counterexample with the qualifier and value matching on different entries, plus a pair filter against a receiver with opposing criteria, would protect the complete AC-9 boundary. The temporary probes passed those cases against Candidate 002. [Binding test][binding-test] · [Digest edit test][digest-edit-test] · [Batch revision test][batch-test] · [Mask tests][mask-tests]
5. **Low · A nonstandard reference-key map can collapse names during copying.** Providing an `IdentityHashMap` with two distinct String objects equal to `"same"` and different criteria leaves one criterion after `of(Map)` or batch `add(Map)` copies them to a HashMap. The independent probe reproduced this. The accepted specification describes ordinary Map inputs, and collection construction rejects duplicate names. Carry this as an API scope qualification. If reference-equality maps are intended to be supported, reject visible duplicate textual names before copying. [Direct map construction][mask-construction] · [Batch map copying][mask-batch]

## Independent verification

| Check | Observed outcome |
| --- | --- |
| Offline `timeout 120s mvn -o -B -ntp test -pl calliope` on the replay | **PASS**, 423 tests with zero failures, errors and skips. The three new suites ran 18 tests. |
| Offline `timeout 480s mvn -o -B -ntp verify` on the clean replay | **PASS**, all 50 reactor modules. All 33 Surefire suites and all 423 tests were in Calliope. Included four InformationStructure tests, three CalliopePackageBoundary tests, three local Pragma adapter compatibility tests, seven TopicMask tests and six MatchDiagnostics tests. |
| `timeout 180s mvn -o -B -ntp test -pl paradeigma/paradeigma-test -am '-Dtest=*ArchitectureTest' -Dsurefire.failIfNoSpecifiedTests=false` on predecessor and replay | **UNRESOLVED** architecture coverage. Both commands exited 0 and printed `No tests to run` after finding no test sources. |
| `timeout 60s javadoc -quiet -Xdoclint:all -d <temporary-output> -sourcepath calliope/src/main/java -classpath calliope/target/classes -subpackages net.fhirfactory.harmonia.model.core.information.entity` | **PASS** with two existing missing-comment warnings on `InformationModelException.category` and `.field`. |
| `timeout 30s jdeps --ignore-missing-deps --list-deps calliope/target/classes` and changed-path review | **PASS** for the local dependency check. Dependencies were `java.base` and `java.xml`. The patch is confined to Calliope model, tests and documentation. |
| Temporary Java probe compiled against replayed Calliope classes | **PASS** for literal binding, exact batch revision and same-entry/filter behavior described above. Reproduced the reference-key map caveat. The probe ran outside the repository. |

Environment was Ubuntu OpenJDK 21.0.13.1 and Maven 3.8.7, with offline Maven dependencies. The accepted specification and Candidate 002 were inspected and preserved. Cross-module runtime and deployed-service checks remain unexecuted. These results independently reproduce the scope and outcomes reported by Junie. [Implementation verification][junie]

## Recommended HCRL dispositions

| Decision Review | Recommendation for the Solution Architect |
| --- | --- |
| [DR-10][dr10] | Accept the exact Calliope increment with the stated qualifications once DR-12 is dispositioned. Carry the README clarification and regression-assertion improvements as bounded follow-up, or request correction within the current scope. |
| [DR-11][dr11] | Confirm the documented version-qualified ingress binding for this development line and AC-2. The independent literal-based lookup corroborates the exact Topic. |
| [DR-12][dr12] | Explicitly carry the inherited architecture coverage and unexecuted runtime integration qualifications for this detached model scope, with verification in the relevant owning work. Preserve local results at their actual scope. |
| [DR-13][dr13] | Accept the bounded supporting correspondence if satisfied. The reviewed source, patch, checksum, implementation report and review Task/Report refer to the same candidate and iteration. |

Candidate 002 and HCRL 014 remain pending Solution Architect disposition. The review stops at the recommendation.

[spec]: ../../../../../../../docs/backlog/BacklogItem-0008-Calliope-InformationUnit-Digest.v000.004.md
[spec-scope]: ../../../../../../../docs/backlog/BacklogItem-0008-Calliope-InformationUnit-Digest.v000.004.md#context
[hcrl]: ../../../../../review/software-0.1.0/hcrl-software-0.1.0-014.pending.md
[dr10]: ../../../../../review/software-0.1.0/hcrl-software-0.1.0-014.pending.md#dr-10
[dr11]: ../../../../../review/software-0.1.0/hcrl-software-0.1.0-014.pending.md#dr-11
[dr12]: ../../../../../review/software-0.1.0/hcrl-software-0.1.0-014.pending.md#dr-12
[dr13]: ../../../../../review/software-0.1.0/hcrl-software-0.1.0-014.pending.md#dr-13
[task]: ../../before/ai-agent-tasks/20261130T102804Z-bl-0008-candidate-002-independent-review-task.md
[junie-task]: ../../before/ai-agent-tasks/20261130T094101Z-bl-0008-digest-implementation-task.md
[junie]: 20261130T102243Z-bl-0008-candidate-002-implementation-report.md
[patch]: ../candidate-002/bl-0008-candidate-002.patch
[checksum]: ../candidate-002/bl-0008-candidate-002.patch.sha256
[reset]: ../../../../../register/software-0.1.0/hcrl-software-0.1.0-009.complete.md#dr-2
[iu-verification]: ../../../../../register/software-0.1.0/hcrl-software-0.1.0-011.complete.md#dr-5
[prior-verification]: ../../../../../register/software-0.1.0/hcrl-software-0.1.0-013.complete.md#dr-3
[software-praxis]: ../../../../../../governance/software-development-praxis.md#6-solution-wide-candidate-submission-and-evidence
[digest]: ../../../../../../../calliope/src/main/java/net/fhirfactory/harmonia/model/core/information/entity/datatypes/InformationUnitDigest.java#L43
[digest-projection]: ../../../../../../../calliope/src/main/java/net/fhirfactory/harmonia/model/core/information/entity/datatypes/InformationUnitDigest.java#L83
[lookup]: ../../../../../../../calliope/src/main/java/net/fhirfactory/harmonia/model/core/information/entity/datatypes/InformationUnitDigest.java#L103
[edit]: ../../../../../../../calliope/src/main/java/net/fhirfactory/harmonia/model/core/information/entity/datatypes/InformationUnitDigest.java#L236
[entry]: ../../../../../../../calliope/src/main/java/net/fhirfactory/harmonia/model/core/information/entity/datatypes/DigestEntry.java#L99
[entry-equality]: ../../../../../../../calliope/src/main/java/net/fhirfactory/harmonia/model/core/information/entity/datatypes/DigestEntry.java#L73
[vocabulary]: ../../../../../../../calliope/src/main/java/net/fhirfactory/harmonia/model/core/information/entity/valuesets/InformationUnitDigestEntryNames.java#L16
[derive]: ../../../../../../../calliope/src/main/java/net/fhirfactory/harmonia/model/core/information/entity/InformationUnit.java#L359
[minimum]: ../../../../../../../calliope/src/main/java/net/fhirfactory/harmonia/model/core/information/entity/MinimumMetadataSuccessorBuilder.java#L41
[iu-revision]: ../../../../../../../calliope/src/main/java/net/fhirfactory/harmonia/model/core/information/entity/InformationUnit.java#L266
[iu-snapshot]: ../../../../../../../calliope/src/main/java/net/fhirfactory/harmonia/model/core/information/entity/InformationUnit.java#L432
[criterion]: ../../../../../../../calliope/src/main/java/net/fhirfactory/harmonia/model/core/information/entity/datatypes/DigestMaskCriterion.java#L61
[mask-construction]: ../../../../../../../calliope/src/main/java/net/fhirfactory/harmonia/model/core/information/entity/datatypes/InformationUnitDigestMask.java#L46
[mask-projection]: ../../../../../../../calliope/src/main/java/net/fhirfactory/harmonia/model/core/information/entity/datatypes/InformationUnitDigestMask.java#L116
[mask-filter]: ../../../../../../../calliope/src/main/java/net/fhirfactory/harmonia/model/core/information/entity/datatypes/InformationUnitDigestMask.java#L150
[mask-updates]: ../../../../../../../calliope/src/main/java/net/fhirfactory/harmonia/model/core/information/entity/datatypes/InformationUnitDigestMask.java#L206
[mask-batch]: ../../../../../../../calliope/src/main/java/net/fhirfactory/harmonia/model/core/information/entity/datatypes/InformationUnitDigestMask.java#L323
[binding-doc]: ../../../../../../../calliope/README.md#L266
[filter-doc]: ../../../../../../../calliope/README.md#L297
[digest-tests]: ../../../../../../../calliope/src/test/java/net/fhirfactory/harmonia/model/core/information/entity/InformationUnitDigestTest.java#L36
[binding-test]: ../../../../../../../calliope/src/test/java/net/fhirfactory/harmonia/model/core/information/entity/InformationUnitDigestTest.java#L90
[lookup-tests]: ../../../../../../../calliope/src/test/java/net/fhirfactory/harmonia/model/core/information/entity/InformationUnitDigestTest.java#L115
[digest-edit-test]: ../../../../../../../calliope/src/test/java/net/fhirfactory/harmonia/model/core/information/entity/InformationUnitDigestTest.java#L135
[revision-tests]: ../../../../../../../calliope/src/test/java/net/fhirfactory/harmonia/model/core/information/entity/InformationUnitDigestRevisionTest.java#L30
[batch-test]: ../../../../../../../calliope/src/test/java/net/fhirfactory/harmonia/model/core/information/entity/InformationUnitDigestRevisionTest.java#L68
[mask-tests]: ../../../../../../../calliope/src/test/java/net/fhirfactory/harmonia/model/core/information/entity/InformationUnitDigestMaskTest.java#L38
[mask-update-tests]: ../../../../../../../calliope/src/test/java/net/fhirfactory/harmonia/model/core/information/entity/InformationUnitDigestMaskTest.java#L170
[mask-projection-tests]: ../../../../../../../calliope/src/test/java/net/fhirfactory/harmonia/model/core/information/entity/InformationUnitDigestMaskTest.java#L128
