Report-Produced-At: UNRESOLVED

Event source: No attributable system timestamp for completed Report emission was available in this interaction. The event time and corresponding filename prefix remain unresolved; neither is inferred from filesystem, commit or current-clock metadata.

<!-- Copyright (c) 2026 Mark Hunter. SPDX-License-Identifier: GPL-3.0-or-later -->

# Implementation Report — BL-0007 Calliope Model Architecture Refactoring

**Task** · [BL-0007 implementation Task](../../before/ai-agent-tasks/UNRESOLVED-bl-0007-calliope-model-architecture-refactoring-task.md)  
**Backlog Item** · [0007 revision 000.002](../../../../../../../docs/backlog/BacklogItem-0007-Calliope-Model-Architecture-Refactoring.v000.002.md), reviewed and approved by the Solution Architect  
**HCRL** · [software-0.1.0/013 pending](../../../../../review/software-0.1.0/hcrl-software-0.1.0-013.pending.md)  
**Target** · `0.1.0-SNAPSHOT`, Architecture baseline `1.1.26`  
**Branch and base** · `feature/BL-0007-Calliope-Model-Architecture-Refactoring`, `fe834fd1e8e34973e1857cbc18fb75f13d03bebe`, tree `28ac816a7b2706d66f31f2607252445a77df4f2a`  
**Accepted predecessor** · [HCRL software-0.1.0/012](../../../../../register/software-0.1.0/hcrl-software-0.1.0-012.complete.md), BL-0006, accepted with qualifications  
**Candidate** · [Candidate 001 patch](../candidate-001/bl-0007-candidate-001.patch), SHA-256 `551a58851dbfbbcf4f04206f150e390a836b8534e8013d5a8db2eab4815e8d48`; [sidecar](../candidate-001/bl-0007-candidate-001.patch.sha256); 19 Calliope files, 339 insertions and 84 deletions against the stated base.

The candidate is uncommitted and submitted for independent review. This Report does not accept the implementation, complete the HCRL, allocate a release, or authorise a commit, push, merge, tag, publication or deployment.

## Implementation Summary

### Resulting package hierarchy and class decisions

| Responsibility | Result | Rationale |
| --- | --- | --- |
| Operational entity | `Deltion` moved to `net.fhirfactory.harmonia.model.core.operations.entity`. Its constructor remains private; `of(...)` validates common structure and documents that callers must use role-specific assembly. `requireSuccessor(...)` retains common identity/lifecycle checks. | Deltion is role-neutral; the operational model has no workflow imports or workflow semantics. |
| Operational dependent values | `DeltionMetadata`, `ActivityMetadata`, `InformationUnitReference`, `SoftwareComponentInstanceReference` and `OperationalCanonical` moved to `operations.entity.datatypes`. | Metadata is owned by the operational entity; reference values are role-neutral and reused by workflow. Canonical reference grammar helpers remain package-scoped. |
| Workflow entity and assembly | `Pragma` and `PragmaAssembly` moved to `net.fhirfactory.harmonia.model.core.workflow.entity`. | Pragma composes Deltion; workflow assembly owns the role-specific binding, detached construction, reconstitution and transition validation. The dependency is workflow → operations. This explicit BL-0007 allocation takes precedence over the earlier illustrative `workflow.tasks` placement. |
| InformationUnit shared support | `ModelChecks`, `InformationModelException` and information metadata remain in `information.entity.datatypes`. | They remain part of the accepted InformationUnit-facing API and common validation support; moving them would broaden scope and alter that package contract. |
| Naming and InformationUnit | Their source placement and implementation were retained unchanged. | Naming remains in its accepted `naming.*` hierarchy; InformationUnit remains in `information.entity` with its accepted dependent packages, as confirmed by HCRLs 010 and 011 and the approved BL-0007 placement review. |

Package documentation now explains operational/workflow ownership, dependency direction, immutable dependent values and runtime exclusions. Existing tests and fixtures were relocated or updated; the cross-package adapter test continues to exercise only Calliope and Java APIs.

### Compatibility and representation

The relocated public types have new Java fully-qualified names. All identified in-repository Calliope consumers and fixtures were updated; external consumers compiled against the old package names will need to update imports and rebuild. No compatibility wrapper was added. This package-level compatibility implication is explicit for Solution Architect review.

In response to an explicit question about the package-split access requirement, the Solution Architect authorised these additive public helpers for this candidate: `Deltion.of(...)`, `Deltion.requireSuccessor(...)`, and `OperationalCanonical.topicText(...)` / `parseTopic(...)`. The authorization is recorded in the Task and pending HCRL. It did not authorise public constructors or bypassing `PragmaAssembly` role validation; implementation acceptance remains pending.

The canonical Deltion attribute keys, Topic/reference spellings, exact IU UUID/revision/concept correspondence, and immutable Pragma properties are unchanged. The moved core classes introduce no XML, JSON, mapper, persistence, transport or runtime imports; targeted source searches found no Java-serialization, JAXB or JSON annotations in the moved packages. Naming XML interchange remains unchanged; `PragmaAdapterCompatibilityTest` exercises XML Topic round-trip and exact reference reconstruction. No class-name-based serialized contract was found on the moved model classes.

## Verification Results

**Environment** · Linux; OpenJDK `21.0.13.1` (Ubuntu build); Apache Maven `3.8.7`; platform encoding UTF-8.  
**Actual base** · `mainline` and the feature branch both resolve to `fe834fd1e8e34973e1857cbc18fb75f13d03bebe` / tree `28ac816a7b2706d66f31f2607252445a77df4f2a`. The base is a descendant of accepted BL-0006 implementation commit `1302b9e0333e383e89836c2587fe68ab11e9f543`.

| Command / check | Scope and actual result |
| --- | --- |
| Initial `mvn -q test -pl calliope` | **FAIL**: 405 tests, 2 failures, 0 errors, 0 skips during implementation; the new package-boundary and lifecycle-rejection checks were corrected. |
| Final `mvn -q test -pl calliope` | **PASS**: 405 tests, 0 failures, 0 errors, 0 skips. |
| `timeout 520s mvn test` | **PASS**: all 50 reactor modules reported `SUCCESS`. The reactor ran the 405 Calliope tests, 0 failures/errors/skips; no other test-summary lines were emitted. Modules reporting no tests still count only as successful builds, not behavioral coverage. |
| `timeout 280s mvn test -pl paradeigma/paradeigma-test -am -Dtest="*ArchitectureTest" -Dsurefire.failIfNoSpecifiedTests=false` | Build **SUCCESS**, but Surefire reported `No tests to run`. Architecture/ArchUnit coverage is **UNVERIFIED**, not PASS; carry the HCRL 012 qualification forward. |
| `jdeps --ignore-missing-deps -summary --class-path calliope/target/classes calliope/target/classes/net/fhirfactory/harmonia/model/core/operations calliope/target/classes/net/fhirfactory/harmonia/model/core/workflow` | **PASS** for package direction: operations resolves to Calliope classes and `java.base`; workflow resolves to Calliope classes, `java.base` and operations. No reverse operations → workflow edge or new external model dependency was observed. |
| `git diff -- calliope/pom.xml pom.xml` | Empty; no Maven dependency or POM delta. |
| `git diff --check` | **PASS**, no whitespace errors. The candidate patch was then generated with `--binary --full-index --find-renames`; `git apply --stat` reports 19 files, `git apply --check --reverse` succeeds against the current worktree, and `sha256sum -c` verifies the sidecar. |
| `timeout 150s mvn -B -ntp -pl calliope javadoc:javadoc` | Build **SUCCESS**. Two warnings remain in untouched `InformationModelException.java` for undocumented private fields `category` and `field`; no warning points to the moved model classes or added public-helper documentation. |

The old package imports/declarations are absent from Calliope Java sources, and the new `CalliopePackageBoundaryTest` passes its checks for the one-way dependency, model-package imports and removal of the old main-source package. Existing and new Calliope coverage includes Naming, IU identity/revisions/representations, Pragma assembly/transition/reconstitution, canonical references, the adapter/XML round-trip, and the new boundary and Deltion aliasing/failure tests.

## Implementation Guide Conformance

1. **Functional correctness:** Existing Calliope regression tests passed together with the package-specific compatibility test; all 405 Calliope tests pass in both the module and full reactor runs. Canonical references and interchange fidelity are exercised without changing their encodings.
2. **Defensive and unhappy paths:** `DeltionContractTest` verifies copy-on-input, immutable map exposure, rejection of raw non-string and blank keys without exposing an attribute value, and preservation of the predecessor after a rejected identity-changing successor. Existing `PragmaAssemblyTest` covers invalid assembly, reconstitution and transition rejection. The model path is synchronous and in-memory; interruption, retry and recovery of remote or persisted work are not applicable here and remain runtime responsibilities.
3. **Educational documentation:** The new `operations.entity`, `operations.entity.datatypes` and `workflow.entity` package documentation records ownership, invariants, direction and runtime boundaries. Public helpers document common validation, the continuing role-assembly obligation, canonical behavior and safe diagnostic field usage. Javadoc generation succeeded with only the two unrelated warnings listed above.
4. **Architecture and dependency boundaries:** Deltion and its reusable operational values are isolated from workflow implementation; Pragma/PragmaAssembly depend on operations. This software-only refactor preserves domain semantics and the distinction from runtime machinery (AX-04, AX-12 and AX-14); AX-17 is reflected by leaving candidate acceptance and unresolved event times pending. The architecture selector discovered zero tests. No runtime component, external model dependency, POM change or Architecture Continuum change was introduced. The Solution Architect-authorised helper visibility expansion is identified explicitly for review.
5. **Limitations and exceptions:** External downstream Java consumers were not available for verification; package moves require their import/rebuild update. The ArchUnit selector found zero tests, and runtime integration was not run. The accepted HCRL 012 storage-carrier duplicate-key and managed-mutation authorization obligations remain outside Calliope and are not claimed as resolved.

## Outstanding Matters

- Request Solution Architect review and acceptance of this exact Candidate 001 against all five BL-0007 criteria. The candidate is not accepted by this Report.
- Preserve the HCRL 012 qualifications: ArchUnit selector coverage is unverified; cross-module runtime integration is unverified; raw duplicate-key rejection remains a storage-carrier obligation; and managed metadata mutation authorization remains a runtime obligation. The candidate HCRL requests explicit treatment for their continuation.
- `Task-Issued-At` and `Report-Produced-At`, and their filename prefixes, remain `UNRESOLVED` because the attributable event timestamps required by provenance were unavailable. Do not infer them; obtain Solution Architect treatment before HCRL closure.
- The two Javadoc warnings are in unchanged `InformationModelException` private fields. They are reported, not silently fixed as unrelated scope.
- No commit, push, merge, release, tag, publication or deployment was performed. Architecture remains `1.1.26`; software remains `0.1.0-SNAPSHOT`.