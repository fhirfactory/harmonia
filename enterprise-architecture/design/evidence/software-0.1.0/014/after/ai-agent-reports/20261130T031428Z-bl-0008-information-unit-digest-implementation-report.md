Report-Produced-At: 2026-11-30T03:14:28.287283Z

Event source: architecture_review_evidence.emit_record system UTC clock immediately after completed initial Report emission; field/filename synchronization is provenance maintenance.

<!-- Copyright (c) 2026 Mark Hunter. SPDX-License-Identifier: GPL-3.0-or-later -->

# BL-0008 InformationUnit Digest implementation report

**Review target** · Software development HCRL `software-0.1.0/014`, Candidate 001
under Architecture 1.1.26. [Pending HCRL][hcrl]

**Assignment** · [BL-0008 revision 000.001][backlog] and the
[operative implementation Task][task]. The Backlog Item records the work
specification in that assignment. There was no BL-0008 file in the originating tree.

## Baseline and candidate

The starting `mainline` and its local `origin/mainline` tracking ref were
`1eaac7979bb7e0e41b6b731c4527a7fd358065e8`, tree
`9ab957315a48719c63588bb8098bfd4546c76652`, with a clean worktree.
The accepted Pragma/Deltion implementation
`1302b9e0333e383e89836c2587fe68ab11e9f543` and closure
`8e9ec4998ddee17388c8f2818ed41cfd821b88b0` are both ancestors. The
immediate accepted development increment is BL-0007, implementation
`eed5e7257c1e4006579be9f8f4247b66d185a0d8`, closed by the starting commit.
The Maven development identity is `0.1.0-SNAPSHOT`. These accepted development
increments do not constitute a formal 0.1.0 release. [HCRL 012][pragma] · [HCRL 013][predecessor]

The [eight-file patch][patch] and [SHA-256 sidecar][hash] identify the exact
uncommitted solution candidate against that base. Reverse-application checked
against the working files. Forward replay from the base versions into a
temporary directory succeeded with whitespace errors enabled and reproduced
all eight candidate files byte-for-byte. The worktree holds the candidate and
review evidence. HEAD is at the originating commit, and the candidate has no
commit, push, tag or acceptance.

## Implementation Guide conformance

| Review area | Implementation and observed evidence |
| --- | --- |
| Functional correctness · AC-1, AC-3 | `InformationUnit` stores a top-level immutable `Map<Topic, Topic>`. Both builders accept empty or omitted Digest input. Ordinary map lookup uses qualified Topic identity. Snapshot comparison and hash composition use full ordered Topic entry data for each key and value, including versions, independent of map order. Tests cover empty equivalence, arbitrary extension keys, entry order, changed values, changed key/value versions, equal hash codes, and version-independent lookup. |
| Standard vocabulary · AC-2 | `InformationUnitDigestEntryNames` defines the sole standard entry in the JDK-only valuesets package. The candidate key `System=Harmonia.Scope=Ingress.Entity=Interface` projects to `Harmonia.Ingress.Interface`. Callers supply the adapter's own Topic as the value. The fixture retains the qualifier and version and uses `getName()` to obtain the designation, including a literal period in a Topic value. The raw designation is an unqualified projection and can be ambiguous. |
| Defensive paths · AC-1, AC-3 | `InformationUnitBuilder` validates and copies Digest input at build time, and `MinimumMetadataSuccessorBuilder` reuses that check. The tests exercise null maps, keys and values, duplicate qualified identities in a caller map with reference-equality keys, correction and retry, input aliasing, and rejected modification through the returned map and its entry view. Exceptions carry structural field names. The snapshot's diagnostic rendering is UUID-only. The input must remain stable during a caller-confined build. |
| Lifecycle and authority · AC-3 | Existing same-UUID paths retain the Digest, with tests exercising expected Managed Revision, coordinate and authority revisions, and description replacement. Clone derivation copies Digest entries into a new IU with source provenance. The minimum-metadata successor takes an optional explicit Digest for its new UUID, defaulting to empty. Existing lifecycle reinitialisation and inherited origin, security and provenance remain governed by the accepted IU decision and covered by the existing tests. [IU review DR-13][iu] |
| Educational documentation · AC-4 | The Calliope README gives a construction and read example and explains key identity, copy timing, failure categories, retry and derivation. The updated model and builder Javadocs define their responsibilities, the immutable map contract, and the required input lifetime. The enum and package documentation explain where vocabulary lives. The largest touched Java file is 401 lines. |
| Architecture and security boundaries · AC-4 | AX-12 supports direct access to supplied characteristics inside the governed IU. AX-14 preserves the distinct meanings of IU identity, qualified Topic identity, raw designation and version data. AX-05 and AX-06 retain existing managed revision and information-authority responsibilities. AX-07 and AX-13 retain governed access and external publication boundaries. AX-17 keeps the qualified vocabulary and lifecycle-policy questions explicit in the HCRL. The implementation uses only Java collections and existing Calliope naming/model APIs. Calliope package-boundary and InformationUnit structure tests passed. [Architectural Axioms][axioms] · [Implementation Guide][guide] |

## Verification

Linux x86_64, Ubuntu OpenJDK 21.0.13.1, Apache Maven 3.8.7. Maven
ran offline against the local dependency cache. The commands below exercised the
Calliope sources retained in Candidate 001.

| Command | Result and actual scope |
| --- | --- |
| `timeout 120s mvn -o -B -ntp test -pl calliope` | **PASS**, exit 0, 3.553 s Maven time. 414 tests, with zero failures, errors or skips, including all nine tests in `InformationUnitDigestTest`. |
| `timeout 540s mvn -o -B -ntp verify` | **PASS** for reactor build and available test regression, exit 0, 2.333 s Maven time. All 50 modules reported success. Calliope ran the same 414 tests. The reactor ran no cross-module runtime integration tests. The Calliope adapter fixture covers local model and Topic XML correspondence. |
| `timeout 150s mvn -o -B -ntp test -pl paradeigma/paradeigma-test -am '-Dtest=*ArchitectureTest' -Dsurefire.failIfNoSpecifiedTests=false` | **UNRESOLVED** ArchUnit coverage. Maven exited 0 in 0.530 s and reported `No tests to run`. No matching test source is tracked in the checkout. |
| `timeout 60s javadoc -quiet -Xdoclint:all -d /tmp/harmonia-bl0008-javadoc -sourcepath calliope/src/main/java -subpackages net.fhirfactory.harmonia.model.core.information.entity` | **PASS**, exit 0. Two missing-comment warnings for existing private fields of `InformationModelException`. |
| `jdeps --ignore-missing-deps --list-deps calliope/target/classes` | **PASS**, exit 0. Dependencies are `java.base` and `java.xml`. Maven POMs are unchanged. |

## Pending decisions and limitations

- Confirm the candidate qualifier path for the standard ingress key and the
  adapter Topic representation. Governed downstream mappings remain outside this
  candidate's scope. The Pragma publication/subscription and Undertaking
  Framework drafts supply downstream context with their recorded standing.
- Decide whether an existing IU may change its Digest after construction,
  which entries may change, and through which authorised revision operation.
- Decide whether minimum-metadata successors should inherit any Digest entries
  automatically in future, and the governing rule for doing so. The candidate
  constructs them with caller-supplied data or an empty map.
- Cross-module runtime integration, production adapter population, storage/transport
  round-trip of a Digest, and subscription or forwarding behavior were unexecuted.
  The candidate adds the local API needed by downstream work. A conventional
  map can discard duplicate source keys before the model receives input, which
  leaves raw carrier decoding with the obligation to reject duplicates before
  constructing the map. Managed metadata mutation authorisation remains a runtime
  obligation.
- DR-5 requests disposition of unavailable ArchUnit and runtime integration
  verification before implementation acceptance. The existing HCRL 012 and
  013 qualifications retain their documented scope.

[hcrl]: ../../../../../review/software-0.1.0/hcrl-software-0.1.0-014.pending.md
[task]: ../../before/ai-agent-tasks/20261130T030846Z-bl-0008-information-unit-digest-task.md
[backlog]: ../../../../../../../docs/backlog/BacklogItem-0008-Calliope-InformationUnit-Digest.v000.001.md
[pragma]: ../../../../../register/software-0.1.0/hcrl-software-0.1.0-012.complete.md
[predecessor]: ../../../../../register/software-0.1.0/hcrl-software-0.1.0-013.complete.md
[iu]: ../../../../../review/software-0.1.0/hcrl-software-0.1.0-011.pending.md#dr-13
[patch]: ../candidate-001/bl-0008-candidate-001.patch
[hash]: ../candidate-001/bl-0008-candidate-001.patch.sha256
[axioms]: ../../../../../../governance/architectural-axioms.md
[guide]: ../../../../../../../docs/implementation/Harmonia-Implementation-Guide-Philosophy.md
