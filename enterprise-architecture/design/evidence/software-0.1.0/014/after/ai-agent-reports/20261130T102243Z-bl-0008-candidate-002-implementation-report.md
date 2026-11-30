Report-Produced-At: 2026-11-30T10:22:43.880915Z

Event source: architecture_review_evidence.emit_record system UTC clock immediately after completed initial Report emission; field/filename synchronization is provenance maintenance.

# BL-0008 Candidate 002 — Implementation Report

**Result** · Reviewable implementation candidate submitted for independent review and Solution Architect disposition. This report does not accept or close HCRL 014, accept a software release, or authorize commit or push.

**Task** · [Implementation Task](../../before/ai-agent-tasks/20261130T094101Z-bl-0008-digest-implementation-task.md), issued at `2026-11-30T09:41:01.788Z` as recorded from the Junie session index `lastPromptAt` for the operative instruction.

**Accepted specification** · [BL-0008 revision 000.004](../../../../../../../docs/backlog/BacklogItem-0008-Calliope-InformationUnit-Digest.v000.004.md), SHA-256 `49f16e98485127c1fb145b26994dfff4a9416bcde546fbbdf7c8aa78f106ba37`. The accepted source bytes were not changed.

**Governance** · [Pending software HCRL 014](../../../../../review/software-0.1.0/hcrl-software-0.1.0-014.pending.md). Candidate 001 remains historical and unaccepted; its recorded patch and checksum were preserved.

**Source and environment** · Branch `feature/BL-0008-Calliope-InformationUnit-Digest`, base commit `1eaac7979bb7e0e41b6b731c4527a7fd358065e8`, architecture baseline `1.1.26`, software line `0.1.0-SNAPSHOT`; OpenJDK `21.0.13.1`, Maven `3.8.7`.

**Candidate artifact** · [Candidate 002 patch](../candidate-002/bl-0008-candidate-002.patch), SHA-256 `09c60dba2a728d5855982f43f93f613210ff6a23ff20af8050fbd68aaff8b71d`; [checksum sidecar](../candidate-002/bl-0008-candidate-002.patch.sha256). The patch is against the stated base, contains 14 implementation/test/documentation files, passes `git apply --reverse --check`, and its sidecar passes `sha256sum -c`.

## Implementation summary

- Replaced the map-shaped Digest with immutable, version-qualified `DigestEntry` and `InformationUnitDigest` values. Construction rejects null inputs and exact duplicate qualifier keys; lookup is exact, projections are immutable, equality includes versions, updates are detached and atomic, and diagnostics redact entry data.
- Added immutable paired `DigestMaskCriterion` and named `InformationUnitDigestMask`. Criteria AND qualifier/value masks on one entry; named criteria OR over the full Digest union. Strict updates, whole-batch validation, no-op identity, readable role projections, universal masks and containment state are covered.
- Integrated Digest snapshots into InformationUnit builders and revisions. Same-UUID candidates preserve the source Managed Revision, no-ops return the source instance, clones inherit the full Digest, and minimum-metadata successors begin empty.
- Added the initial JDK-only standard vocabulary and documented the API and its disclosure, identity, authorization and persistence boundaries in `calliope/README.md`.
- No accepted Topic/TopicMask semantics, architecture-release identity, downstream ingress population, subscription behavior, Praxis forwarding, storage, authorization or security boundaries were changed.

## AC-1 through AC-11 evidence

| Criterion | Implementation and evidence |
| --- | --- |
| AC-1 | Immutable entry/Digest construction, defensive snapshots, duplicate exact-key rejection, version-qualified keys, exact lookup, order-independent equality/hash, immutable maps and explicit readable projection: `InformationUnitDigestTest`. |
| AC-2 | Binding selected under DR-7: `Harmonia.Ingress.Interface` → `System=Harmonia.Scope=Ingress.DigestEntry:1=Interface`. `DigestEntry.standardQualifier` resolves it deterministically. `InformationUnitDigestTest` verifies enum designation, Topic correspondence, exact enum/Topic lookup, absence, qualifier-version mismatch, and retained value Topic version. The binding is fixed for the `0.1.0-SNAPSHOT` software line. |
| AC-3 | `InformationUnitDigestRevisionTest` verifies builder defaults, detached edits, same UUID, source Managed Revision preservation, no-op identity, clone inheritance and independent post-clone editing; minimum-metadata derivation is empty unless supplied. |
| AC-4 | API usage, key/version semantics, selection semantics, immutability and safe boundaries documented in `calliope/README.md`; Javadoc generation with `-Xdoclint:all` completed successfully (two pre-existing warnings only). |
| AC-5 | Digest/mask code performs neutral data selection only; it introduces no Themis, Petasos, Praxis, persistence or authorization API/dependency. Existing `CalliopePackageBoundaryTest` and `InformationStructureTest` passed in the module suite. |
| AC-6 | `getEntriesByMask` and `getEntriesByValueMask` select by the respective complete Topic and return immutable version-preserving entry maps; covered by `InformationUnitDigestTest`. |
| AC-7 | `add`, `remove` and `edit` replace/remove exact version-qualified keys, reject duplicate batch targets atomically and return the original value for no-ops. IU same-UUID wrappers and Managed Revision behavior are covered by `InformationUnitDigestTest` and `InformationUnitDigestRevisionTest`. |
| AC-8 | Named immutable criteria, name validation, duplicate collection-name rejection, exact lookup, equality/hash and atomic `add`/`replace`/`remove` operations are covered by `InformationUnitDigestMaskTest`, including strict `overwrite` and `mustExist` preconditions. |
| AC-9 | Paired masks AND against one entry; named criteria OR; filtering returns the complete de-duplicated union; explicit pair filtering is receiver-independent; empty/universal cases and `matches(digest) == !filter(digest).isEmpty()` are tested in `InformationUnitDigestMaskTest`. The implementation delegates to unchanged `TopicMask.matches()` Boolean semantics. Existing `TopicMaskTest` (7) and `MatchDiagnosticsTest` (6) also pass; no Digest-specific evaluator fault-injection seam exists. |
| AC-10 | Invalid null/blank inputs, duplicate exact targets, strict existence preconditions, invalid-after-valid batches, source immutability and no-op object identity are tested in the Digest and mask tests. Construction and batch methods validate before publishing a new value. |
| AC-11 | Role-preserving mask readable projections identify universal masks and include ordinary canonical expression plus containment state; versioned expressions and both containment settings are tested. Digest, entry, criterion and mask `toString()` output is redacted; readable projections remain explicit disclosure surfaces. |

## Changed files

- `calliope/README.md`
- `calliope/src/main/java/net/fhirfactory/harmonia/model/core/information/entity/InformationUnit.java`
- `calliope/src/main/java/net/fhirfactory/harmonia/model/core/information/entity/InformationUnitBuilder.java`
- `calliope/src/main/java/net/fhirfactory/harmonia/model/core/information/entity/MinimumMetadataSuccessorBuilder.java`
- `calliope/src/main/java/net/fhirfactory/harmonia/model/core/information/entity/datatypes/DigestEntry.java`
- `calliope/src/main/java/net/fhirfactory/harmonia/model/core/information/entity/datatypes/DigestMaskCriterion.java`
- `calliope/src/main/java/net/fhirfactory/harmonia/model/core/information/entity/datatypes/InformationUnitDigest.java`
- `calliope/src/main/java/net/fhirfactory/harmonia/model/core/information/entity/datatypes/InformationUnitDigestMask.java`
- `calliope/src/main/java/net/fhirfactory/harmonia/model/core/information/entity/valuesets/InformationUnitDigestEntryNames.java`
- `calliope/src/main/java/net/fhirfactory/harmonia/model/core/information/entity/valuesets/package-info.java`
- `calliope/src/test/java/net/fhirfactory/harmonia/model/core/information/entity/InformationUnitDigestTest.java`
- `calliope/src/test/java/net/fhirfactory/harmonia/model/core/information/entity/InformationUnitDigestMaskTest.java`
- `calliope/src/test/java/net/fhirfactory/harmonia/model/core/information/entity/InformationUnitDigestRevisionTest.java`
- `calliope/src/test/java/net/fhirfactory/harmonia/model/core/information/entity/InformationUnitRevisionTest.java`

## Verification

| Command | Outcome |
| --- | --- |
| `timeout 120s mvn -o -B -ntp test -pl calliope` | **PASS** — 423 tests, 0 failures, 0 errors, 0 skipped. Includes the 18 focused Digest/mask/revision tests, Calliope structure/boundary checks, and existing Topic/TopicMask tests. |
| `timeout 480s mvn -o -B -ntp verify` | **PASS** — all 50 reactor modules succeeded; Calliope again ran 423 tests. Other modules reported no tests to run; several empty modules emitted empty-JAR warnings. |
| `timeout 180s mvn -o -B -ntp test -pl paradeigma/paradeigma-test -am -Dtest="*ArchitectureTest" -Dsurefire.failIfNoSpecifiedTests=false` | **UNRESOLVED** — command/build succeeded, but `paradeigma-test` has no sources and Surefire reported “No tests to run”; this is not an architecture-test pass. |
| `timeout 60s javadoc -quiet -Xdoclint:all -d calliope/target/bl-0008-javadoc -sourcepath calliope/src/main/java -classpath calliope/target/classes -subpackages net.fhirfactory.harmonia.model.core.information.entity` | **PASS with existing warnings** — exit 0; only two existing missing-comment warnings on `InformationModelException.category` and `.field`; no new Digest API doclint warnings. |
| `sha256sum -c enterprise-architecture/design/evidence/software-0.1.0/014/after/candidate-002/bl-0008-candidate-002.patch.sha256` | **PASS** — Candidate 002 patch hash matches the sidecar. |
| `git apply --reverse --check enterprise-architecture/design/evidence/software-0.1.0/014/after/candidate-002/bl-0008-candidate-002.patch` | **PASS** — the patch corresponds to the current candidate worktree. |

## Qualifications and disposition

- Required architecture verification is `UNRESOLVED`: the designated architecture test module contains no test sources. No substitute architecture-suite result is claimed; this qualification is referred to HCRL DR-12 for Solution Architect disposition.
- No separate cross-module runtime integration or deployed-service integration tests were executed. The Maven reactor result is limited to the tests and verifications actually run; no integration result is inferred.
- Javadoc has two pre-existing field-comment warnings in `InformationModelException`; no warning was introduced by the Digest API.
- Candidate 002 is not accepted. HCRL 014 remains pending; no software release acceptance, architecture-release increment, commit, push or deployment was performed.