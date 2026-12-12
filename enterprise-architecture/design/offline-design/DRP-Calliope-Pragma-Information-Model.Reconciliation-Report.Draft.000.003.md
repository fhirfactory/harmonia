<!-- Copyright (c) 2026 Mark Hunter. SPDX-License-Identifier: GPL-3.0-or-later -->

# Reconciliation Report — Calliope Pragma Information Model

The Solution Architect supplied the decisions in **Codex Assignment — BL-0006
Pragma Design Finalisation**, §§2–3, following review of Draft.000.002. This
report accompanies Draft.000.003 for review. The inspected branch was
`feature/BL-0006-Calliope-Pragma` at
`e9b9587c113be79980201f5d0bf6a15fdc0c0dba` with Architecture 1.1.26 and
software `0.1.0-SNAPSHOT`. Both Draft.000.002 documents are preserved
byte-for-byte. [Revised proposal][proposal] · [Predecessor][previous] · [Previous report][previous-report]

| Decision incorporated | Reconciliation |
| --- | --- |
| Independent role and undertaking Topics | Validate `Deltion.role` against the explicitly bound operational role. Validate the undertaking `Pragma.concept()` separately and encode it in the role map. Preserve complete versioned entries for both. |
| Generic producing-instance reference | Use immutable `SoftwareComponentInstanceReference(String solutionName, Topic concept, UUID id)`. It replaces the provisional Ergon-specific shape. The reference carries logical identity and uses `Topic.getName()` for the friendly full name. |
| Exact IU reference | Use immutable `InformationUnitReference(Topic concept, UUID id, long managedRevision)`. The UUID and revision address the exact IU representation. The full concept corroborates it. Current `InformationUnit` supplies all three fields and requires no modification. Both references compare complete Topic entries to retain version data. [IU source][iu] · [Managed Revision][revision] · [Topic semantics][topic] |
| Canonical attributes | Replace the earlier four-key proposal with the three keys `concept`, `whereFrom` and `input`. Reference strings use the versioned canonical Topic and bounded UUID/revision suffixes. The source adds a case-sensitive namespace token before the first colon. Existing Naming canonical parsing and its escaping rules handle the enclosed Topic. [Encodings and examples][encoding] |
| Metadata, immutability and assembly | Reuse all five metadata values. Propose a small immutable metadata parameter group and a validating public Calliope `PragmaAssembly` API for detached values, projection and same-identity checks. The applicable role checks compare the entire canonical Pragma map, including versions, across successors. Authority, registration and persistence remain runtime operations. [Assembly and transition rules][assembly] |

## Remaining implementation qualifications

Draft.000.003 proposes the namespace lexical profile, reference grammar,
three-key map and assembly signatures for review. Runtime integration still
needs the deployed Pragma role Topic and version and approved undertaking
vocabularies, source namespace and instance attribution rules, and governed
creation metadata and reference-resolution evidence. The originating facade's
correspondence to the canonical Pragma input/output envelope and any storage
compatibility belong to their respective integration work. The accepted Deltion
transaction-control design continues to govern its original scope.
[Qualifications][qualifications] · [Accepted transaction-control design][transaction]

## Verification and review standing

- **PASS** for the existing Calliope suite using `mvn -o test -pl calliope -am`
  on Java 21. 318 tests ran with zero failures, errors or skips.
- **PASS** for compatibility of the documented encoding examples with
  existing Calliope Naming. A temporary Java check exercised the three
  document values and a Topic value ending in an escaped period. It checked
  exact canonical Topic re-emission, version and name preservation, UUID
  spelling and the IU revision suffix. The BL-0006 model tests remain
  proposed acceptance criteria. [Unit-test criteria][criteria]
- **UNRESOLVED** for ArchUnit coverage. The repository's focused command,
  `mvn -o test -pl paradeigma/paradeigma-test -am '-Dtest=*ArchitectureTest' -Dsurefire.failIfNoSpecifiedTests=false`,
  exited successfully with zero tests. Maven found no test sources or
  tests to run in `paradeigma-test` on this branch.
- **PASS** for filenames, local link targets and fragments, preservation of
  Draft.000.002 and the design-only Git delta. This assignment adds the two
  Draft.000.003 Markdown files. Tracked production and Continuum content
  show no changes.

The assignment does not identify a governing HCRL target or iteration, and
repository-held review records do not establish one for this revision. The
formal Task and Report placement and the attributable instruction-entry
timestamp remain unresolved for Solution Architect disposition before closure.
[Review Praxis §1][review] · [Architecture Change Provenance][provenance]

[proposal]: DRP-Calliope-Pragma-Information-Model.Draft.000.003.md
[previous]: DRP-Calliope-Pragma-Information-Model.Draft.000.002.md
[previous-report]: DRP-Calliope-Pragma-Information-Model.Reconciliation-Report.Draft.000.002.md
[iu]: ../../../calliope/src/main/java/net/fhirfactory/harmonia/model/core/information/entity/InformationUnit.java
[revision]: ../register/1.1.25/hcrl-1.1.25-001.complete.md#dr-4
[topic]: DRP-Topic-and-TopicMask.Final.003.md#1-topic-identity-and-structure
[encoding]: DRP-Calliope-Pragma-Information-Model.Draft.000.003.md#4-canonical-role-attributes-and-reference-text
[assembly]: DRP-Calliope-Pragma-Information-Model.Draft.000.003.md#5-validating-assembly-and-reconstitution
[criteria]: DRP-Calliope-Pragma-Information-Model.Draft.000.003.md#7-unit-test-acceptance-criteria
[qualifications]: DRP-Calliope-Pragma-Information-Model.Draft.000.003.md#8-implementation-qualifications-and-outstanding-decisions
[transaction]: DRP-Deltion-Transaction-State-Representation-Comparison.Draft.000.001.md#8-accepted-transaction-control-design-and-r1r2-implementation
[review]: ../../governance/architecture-review-praxis.md#1-establish-the-task-and-originating-state
[provenance]: ../../governance/architecture-change-provenance.md#ai-agent-activity-provenance
