Report-Produced-At: 2026-11-29T21:51:22.691938Z

Event source: architecture_review_evidence.emit_record system UTC clock immediately after completed initial Report emission; field/filename synchronization is provenance maintenance.

<!-- Copyright (c) 2026 Mark Hunter. SPDX-License-Identifier: GPL-3.0-or-later -->

# BL-0006 Calliope Deltion and Pragma Implementation Report

**Agent** · Codex  
**Scope** · [Backlog Item 0006 v000.001][backlog], [accepted Draft.000.003][design] and
the [implementation and resumption instructions][resumption]  
**Target** · [Software HCRL 0.1.0, iteration 012][hcrl] · Architecture `1.1.26` · development `0.1.0-SNAPSHOT`  
**Branch and base** · `feature/BL-0006-Calliope-Pragma`, commit
`e9b9587c113be79980201f5d0bf6a15fdc0c0dba`, tree
`58468650152378a2df1a5b2b54cd5619f736b4f8`. The accepted BL-0005 development
increment is recorded in [HCRL 011][predecessor]. [Original assignment][task]

## Candidate and conformance

[Candidate 001][candidate] is a 15-file patch against that exact base. Its SHA-256
is `f585b50a1b39e44497e7f42f42dce2eb40d7658a83ac18375d04805b2c6842fa`.
The patch was applied in a scratch tree and reproduced all 15 files byte-for-byte.
It includes the new Java source and tests and the authorised Draft.000.003
signature edit. The source draft was already untracked and its exact reviewed
bytes are retained in [iteration evidence][snapshot].

| Backlog criterion | Result and evidence |
| --- | --- |
| AC-1 — Model and identity | `Pragma` projects exactly the four agreed methods from a composed Deltion. Complete versioned Topics remain distinct from the independent occurrence UUID. Both references include all specified fields and full Topic entry data in equality and hashing. [Reference tests][references-test] · [Cross-package compatibility tests][adapter-test] |
| AC-2 — Canonical assembly and restore | `PragmaAssembly.assemble()` creates detached snapshots. Restore checks the supplied UUID and expected role and validates the three exact keys and their canonical strings. Invalid field data returns a value-free structured diagnostic. Stored-data failures identify the restore operation. Tests use independent text fixtures, escaped and Unicode Topics, malformed records and Managed Revision boundaries. The map contract leaves detection of duplicate raw keys with a future carrier before it constructs a map. [Assembly][assembly] · [Assembly tests][assembly-test] |
| AC-3 — Immutability and metadata | Deltion owns a defensive read-only map snapshot. Same-identity validation enforces common origin and Managed Revision invariants, fixed Pragma security requirements and canonical role-attribute preservation. Valid replacements retain all four properties. Tests cover separately assembled invalid successors, version-only changes, valid metadata replacement, cache facts and business activity, and a separate role whose attributes may change. [Deltion][deltion] · [Metadata tests][metadata-test] |
| AC-4 — Scope and verification | Production adds `net.fhirfactory.harmonia.model.core.operational`, reuses existing Naming and IU metadata, and adds no Maven dependency. Javadocs describe the detached responsibilities, the validation boundaries and the canonical split. Draft.000.003 §5 uses `assemble()`. [Amended assembly design][design-assembly] |

The implementation reuses the existing structured exception, uses
`SecurityMetadata.equals()` for version-sensitive requirements, and keeps
runtime authority with the owning components under AX-04, AX-05, AX-07 and
AX-12. It preserves identity and distinct version axes under AX-14. Rejected
candidates leave preceding representations usable. No conflict with the accepted
design was found in the model scope.

## Verification

Executed on Java 21.0.13.1 and Maven 3.8.7. Maven operations used bounded timeouts.

| Check and command | Actual result |
| --- | --- |
| `mvn -o -B -ntp test -pl calliope -am` | **PASS**. 399 tests total, 318 existing and 81 new. Zero failures, errors or skips. New cases comprised 39 reference, 26 assembly, 13 metadata/transition and 3 cross-package compatibility cases. |
| `mvn -o -B -ntp verify` | **PASS**. All 50 Maven reactor modules completed. The test execution was the same 399 Calliope tests. The reactor result verifies the repository build and available regression tests. |
| `mvn -o -B -ntp test -pl paradeigma/paradeigma-test -am '-Dtest=*ArchitectureTest' -Dsurefire.failIfNoSpecifiedTests=false` | **UNRESOLVED**. The command exited successfully and discovered zero tests. This supplies no ArchUnit coverage. |
| Cross-module runtime integration | **UNRESOLVED**. The branch has no applicable executable cross-module runtime integration suite for this model. The adapter fixture verifies public Calliope and IU interoperability locally. |
| `jdeps --list-deps calliope/target/classes` and package-level `jdeps` | **PASS**. The module uses `java.base` and `java.xml`. The new package references only `java.base` and existing Calliope Naming and metadata packages. |
| `mvn -o -B -ntp -pl calliope -DskipTests -DstaleDataPath=/tmp/harmonia-bl0006-javadoc-verified-stale.txt javadoc:javadoc` | **PASS**. Javadoc generation completed. Two existing warnings concern undocumented private fields in `InformationModelException`. New source produced no warnings. |

## Review standing

DR-1 records the Solution Architect's design and governance acceptance. DR-3's
accepted Minutiae cover verified governance reconciliation and supporting
provenance. DR-2 is pending independent candidate review and treatment of the
ArchUnit and runtime-integration evidence gaps. Runtime vocabulary, reference
resolution and attribution, and storage-carrier work retain their stated
design qualifications. The worktree holds the uncommitted candidate and
review records. The Architecture baseline remains `1.1.26`.
[Pending implementation review][hcrl] · [Design qualifications][qualifications]

[backlog]: ../../../../../../../docs/backlog/BacklogItem-0006-Calliope-Pragma.v000.001.md
[hcrl]: ../../../../../review/software-0.1.0/hcrl-software-0.1.0-012.pending.md#dr-2
[predecessor]: ../../../../../register/software-0.1.0/hcrl-software-0.1.0-011.complete.md
[design]: ../../../../../offline-design/DRP-Calliope-Pragma-Information-Model.Draft.000.003.md
[design-assembly]: ../../../../../offline-design/DRP-Calliope-Pragma-Information-Model.Draft.000.003.md#5-validating-assembly-and-reconstitution
[qualifications]: ../../../../../offline-design/DRP-Calliope-Pragma-Information-Model.Draft.000.003.md#8-implementation-qualifications-and-outstanding-decisions
[task]: ../../before/ai-agent-tasks/20261129T213105Z-bl-0006-calliope-deltion-pragma-implementation-task.md
[resumption]: ../../before/ai-agent-tasks/20261129T214305Z-bl-0006-implementation-resumption-task.md
[snapshot]: ../../before/reviewed-design/DRP-Calliope-Pragma-Information-Model.Draft.000.003.md.gz
[candidate]: ../candidate-001/bl-0006-candidate-001.patch
[assembly]: ../../../../../../../calliope/src/main/java/net/fhirfactory/harmonia/model/core/operational/PragmaAssembly.java
[deltion]: ../../../../../../../calliope/src/main/java/net/fhirfactory/harmonia/model/core/operational/Deltion.java
[references-test]: ../../../../../../../calliope/src/test/java/net/fhirfactory/harmonia/model/core/operational/OperationalReferenceTest.java
[assembly-test]: ../../../../../../../calliope/src/test/java/net/fhirfactory/harmonia/model/core/operational/PragmaAssemblyTest.java
[metadata-test]: ../../../../../../../calliope/src/test/java/net/fhirfactory/harmonia/model/core/operational/DeltionMetadataTransitionTest.java
[adapter-test]: ../../../../../../../calliope/src/test/java/net/fhirfactory/harmonia/model/core/information/entity/PragmaAdapterCompatibilityTest.java
