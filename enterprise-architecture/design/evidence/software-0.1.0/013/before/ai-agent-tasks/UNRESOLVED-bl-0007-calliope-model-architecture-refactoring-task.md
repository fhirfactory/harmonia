Task-Issued-At: UNRESOLVED

Event source: The issue context supplied only local date and minute `2026-11-30 12:05`, without an attributable system event timestamp, UTC offset or seconds. The authoritative event time and corresponding filename prefix remain unresolved; they are not inferred from Git metadata or the current clock.

<!-- Copyright (c) 2026 Mark Hunter. SPDX-License-Identifier: GPL-3.0-or-later -->

# AI-Agent Task Details — BL-0007 Calliope Model Architecture Refactoring

**Agent** · Junie  
**Repository and branch** · `fhirfactory/harmonia` · `feature/BL-0007-Calliope-Model-Architecture-Refactoring`  
**Software target** · `software-0.1.0` / iteration `013`, development identity `0.1.0-SNAPSHOT`  
**Architecture baseline** · `1.1.26`  
**Originating source** · commit `fe834fd1e8e34973e1857cbc18fb75f13d03bebe`, tree `28ac816a7b2706d66f31f2607252445a77df4f2a`; clean worktree at task start. This is the `mainline` baseline from which the active feature branch is forked.  
**Accepted predecessor** · [BL-0006, HCRL software-0.1.0/012](../../../../../register/software-0.1.0/hcrl-software-0.1.0-012.complete.md), accepted with the four qualifications recorded in DR-2.  
**Backlog specification** · [Item 0007 revision 000.002](../../../../../../../docs/backlog/BacklogItem-0007-Calliope-Model-Architecture-Refactoring.v000.002.md), marked reviewed and approved by the Solution Architect. Revision 000.001 is superseded as the working specification for this assignment.

This assignment authorises implementation and preparation of an exact candidate for independent review. It does not authorise acceptance, commit, push, merge, tag, release, publication or deployment.

## Explicit Solution Architect disposition captured during this interaction

The accepted [Deltion/Pragma model design](../../../../../offline-design/DRP-Calliope-Pragma-Information-Model.Draft.000.003.md) defines a small adapter API centred on validating `PragmaAssembly` operations. The package split in the accepted backlog requires cross-package access to common Deltion construction and canonical-topic helpers. In response to the explicit question whether the planned additive public API widening is authorised despite that construction boundary, the Solution Architect disposition was: **“yes.”** The authorised additions are `Deltion.of(...)`, `Deltion.requireSuccessor(...)`, and `OperationalCanonical.topicText(...)` / `parseTopic(...)`. This scope does not authorise changing their validation semantics, exposing the `Deltion` or `Pragma` constructors, or bypassing role-specific assembly validation. The disposition and its implications must be recorded in the candidate HCRL for independent review.

## Operative assignment (verbatim)

~~~~markdown
```markdown
# Junie Assignment — BL-0007 Calliope Model Architecture Refactoring

## Goal

Implement **Backlog Item 0007 — Calliope Model Architecture Refactoring**, using the accepted backlog specification on `mainline`.

Refactor the existing Calliope Java model into a cohesive, function- and domain-oriented package structure while preserving accepted model behaviour, identity, lifecycle, immutability and representation contracts.

This is an authorised software refactoring task, not a new architecture design activity.

## Expected Outcome

A coherent, maintainable Calliope model implementation that conforms to the agreed package architecture and implementation guidelines.

The refactoring must preserve the existing functional behaviour, supported public contracts and regression coverage.

The principal entity allocations are:

- `net.fhirfactory.harmonia.model.core.operations.entity` — `Deltion`
- `net.fhirfactory.harmonia.model.core.workflow.entity` — `Pragma`
- `net.fhirfactory.harmonia.model.core.information.entity` — `InformationUnit`
- `net.fhirfactory.harmonia.model.core.naming` — Naming model

`Pragma` composes `Deltion`. The operational model must remain independent of workflow-specific implementation and semantics.

## Context

**Repository:** Harmonia

**Backlog:** `docs/backlog/BacklogItem-0007-Calliope-Model-Architecture-Refactoring.v000.001.md`, or the accepted revision currently registered on `mainline`.

**Architecture baseline:** `1.1.26`

**Software development line:** `0.1.0-SNAPSHOT`

**Implementation branch:** `feature/BL-0007-Calliope-Model-Architecture-Refactoring`, forked from the accepted `mainline` baseline.

Use the accepted backlog item and its references as the implementation authority.

The relevant design guidance includes:

- `DesignNote-Calliope-Initial-Model-Architecture.md`
- `DesignNote-ConceptFDN-and-InstanceFDN.md`
- `DesignNote-Object-and-Class-Granularity.md`
- `DesignNote-Object-Immutability-and-Modification-Guidelines.md`
- `DesignNote-Serialization-and-Format-Selection.md`
- `docs/implementation/Harmonia-Implementation-Guide-Philosophy.md`

Also respect the accepted Naming, InformationUnit and Deltion/Pragma model specifications and their recorded HCRL dispositions.

## Constraints

1. **Preserve accepted model semantics.** Do not redesign Naming, InformationUnit, Deltion or Pragma. Preserve identity, classification, reference, lifecycle, mutation and failure contracts.
2. **Follow domain ownership.** Place entities, metadata, dependent values, representations and supporting classes according to functional responsibility and cohesion.
3. **Preserve dependency direction.** Workflow may depend on the generic operational model; the operational model must not acquire workflow-specific dependencies.
4. **Maintain format neutrality.** Canonical Java models must remain independent of XML, JSON, persistence schemas, transport and mapper frameworks. Preserve existing accepted codec and serialization contracts at their appropriate boundaries.
5. **Avoid unnecessary decomposition.** Do not introduce interfaces, wrappers, builders or classes solely to satisfy stylistic preferences or mirror illustrative package diagrams.
6. **Protect mutable state.** Apply defensive copying and immutable exposure to mutable buffers, collections and dependent values.
7. **Preserve failure semantics.** Invalid construction, reconstitution and transitions must reject safely without corrupting valid state or exposing sensitive information in diagnostics.
8. **Keep runtime concerns separate.** Do not introduce dependencies on Mneme, Mnemosyne, Petasos, Infinispan or other runtime components.
9. **Respect established compatibility.** Update affected imports, consumers, tests, fixtures and documentation. Identify material incompatibilities rather than silently altering accepted public or serialization contracts.
10. **Follow the Harmonia Implementation Guide.** Apply its educational documentation standards, defensive programming and meaningful unhappy-path treatment under the 95/5 philosophy. This is not a numerical code-coverage target.

## Authorised Activity / Scope

Implement the accepted BL-0007 specification.

Within that scope, Junie is authorised to:

- Inspect the current Calliope classes, package relationships and applicable consumers.
- Relocate and, where justified by cohesion, reorganise model classes and supporting types.
- Make necessary internal changes to constructors, factories, visibility and supporting code while preserving accepted external contracts.
- Update package declarations, imports, tests, fixtures and affected documentation.
- Correct structural deficiencies and unsafe mutable-state handling where required by the accepted backlog.
- Add targeted unit tests for architectural boundaries, immutability, canonical fidelity and meaningful failure scenarios.
- Run the relevant Calliope, Maven reactor and available architectural verification checks.

Use engineering judgement for unspecified Java types, implementation techniques and class decomposition, within the accepted contracts.

Do not add unrelated features, redesign the model, modify Architecture Continuum decisions or expand into runtime implementation.

A genuine conflict with an accepted contract should be reported for adjudication rather than resolved through an unauthorised behavioural change.

## Verification

Verify all five BL-0007 acceptance criteria.

Include evidence for:

- The resulting package hierarchy and dependency directions.
- Significant class relocations, retained placements and their rationale.
- Preserved Naming, InformationUnit and Deltion/Pragma contracts.
- Canonical representation and interchange round-trip behaviour.
- Defensive ownership and immutability.
- Safe rejection and unhappy-path behaviour.
- Updated consumer compatibility.
- Complete Calliope test-suite results.
- Applicable Maven reactor and architecture-verification results.

Run tests on Java 21 using the repository's established Maven configuration.

Report actual test counts, failures, errors, skips and unavailable checks. A test selector discovering zero tests must be reported as unverified coverage, not as a successful architectural test.

## Report

Prepare an implementation report through the repository's established Software Development Praxis and evidence conventions.

Include:

### Implementation Summary

Describe the actual refactoring, resulting package hierarchy, significant class decisions and any compatibility implications.

### Verification Results

List the commands executed, environment, test counts, results, dependency checks and remaining verification gaps.

### Implementation Guide Conformance

Provide concrete code and test evidence covering:

1. Functional correctness and relevant tests.
2. Significant unhappy and failure paths, including rejection, interruption, recovery or retry behaviour where applicable.
3. Educational class/method documentation and comprehensibility.
4. Architectural, dependency and security boundary conformance.
5. Known limitations, untested scenarios and exceptions.

### Outstanding Matters

Identify genuine unresolved conformance issues and any required Solution Architect decisions.

## Completion Boundary

Produce an implementation candidate and supporting evidence for independent review under the established HCRL process.

**Do not commit, push, merge or create a software release without explicit Solution Architect authorisation.**

Return the implementation result and verification evidence for review.
```
~~~~

## User-adopted implementation plan (transcribed from the conversation)

~~~~markdown
## Goal
BL-0007 rev 000.001 is implemented: Deltion is in `model.core.operations.entity` and Pragma in `model.core.workflow.entity`. Dependent values sit with their owners, operations has no dependency on workflow, and Naming and InformationUnit placements are retained. Behaviour is unchanged and verified. A candidate patch, Task, Report and pending HCRL software-0.1.0-013 are prepared, with no commit or push.

## Scope
- in: calliope `model.core.operational` → split into operations/workflow packages; tests, fixtures and package docs; new boundary and aliasing tests; evidence and HCRL.
- out: Naming and InformationUnit redesign. Their placements are retained after review because they already conform (`naming.*` supported packages; `information.entity` with datatypes/factory/valuesets). Also out: runtime, pom dependencies and the Continuum.

## Touch points (main, calliope)
- `operations/entity/Deltion.java` (moved). The constructor stays private. `of(...)` and `requireSuccessor(...)` become public: the role assembler now lives in another package, and the DRP forbids package-placement workarounds. Docs will say these give common-structure validity only and role validity comes from the role assembly. A local `invalid` helper replaces `OperationalCanonical.invalid`.
- `operations/entity/datatypes/`: DeltionMetadata and ActivityMetadata (owned metadata, mirroring `information.entity.datatypes`), plus InformationUnitReference and SoftwareComponentInstanceReference. The references are role-neutral, reusable and consumed by workflow, so they belong in operations.
- `operations/entity/datatypes/OperationalCanonical.java`: the class becomes public, with only `topicText` and `parseTopic` public (used by PragmaAssembly). Grammar helpers stay package-private.
- `workflow/entity/Pragma.java` and `PragmaAssembly.java` (moved). Pragma keeps its package-private `fromValidated`. PragmaAssembly gets a local `invalid` helper.
- package-info for each new package, with educational docs on ownership, invariants and the dependency direction. Delete the old `operational` package.

## Tests
- Move the operational tests to the new packages. OperationalFixtures and PragmaAssemblyTest go to `workflow.entity`. OperationalReferenceTest goes to `operations.entity.datatypes`, with fixtures made accessible or the needed constants copied. DeltionMetadataTransitionTest stays with its fixtures. PragmaAdapterCompatibilityTest only needs import updates (it is the cross-package adapter evidence).
- Add `CalliopePackageBoundaryTest`, a source-import scan over src/main covering: operations has no workflow imports; Calliope has no non-JDK/non-Calliope imports; no old `operational` package remains.
- Add Deltion aliasing and failure cases (`DeltionContractTest`): the source map is mutated after `of`; the `roleAttributeData` map is unmodifiable; non-string or blank keys are rejected through the raw map without exposing their values; `requireSuccessor` rejection leaves the predecessor intact.
- Run: `mvn -q test -pl calliope`, the full `mvn test` reactor and the AGENTS.md architecture selector (expect zero tests, reported as unverified). Also `jdeps` on the calliope classes and a pom diff (no dependency delta).

## Evidence artefacts (after implementation)
- `enterprise-architecture/design/evidence/software-0.1.0/013/before/ai-agent-tasks/<UTC>-bl-0007-...-task.md`: the issued wording. The Task-Issued-At time is recorded as unresolved or approximate per the provenance rules; the local session time is 2026-11-30 12:05 +11:00.
- `after/ai-agent-reports/<UTC>-bl-0007-...-implementation-report.md`
- `after/candidate-001/bl-0007-candidate-001.patch` plus its SHA-256, with base b2a7b143.
- `review/software-0.1.0/hcrl-software-0.1.0-013.pending.md`: DR table, acceptance request, the visibility-widening matter and carried qualifications.

## Corner cases & risks
- Widening the public API (`Deltion.of`, `requireSuccessor`, `OperationalCanonical.topicText` helpers) is a compatibility point. It is flagged as a DR for SA adjudication versus DRP §5 "constructors private to validating assembly paths". The constructor stays private, and no reflection or package workaround is used.
- Package-sensitive consumers: Calliope only (grep confirmed). The evidence patches under 012 are historical and left unchanged.
- The ArchUnit suite is missing: the qualification is carried forward.
~~~~

### Plan authority corrections applied

The transcribed plan retains its historical wording. Its reference to Backlog Item revision `000.001` is superseded by the Solution Architect-approved revision `000.002`, and its proposed base `b2a7b143` is superseded by the exact verified `mainline`/feature-branch baseline `fe834fd1e8e34973e1857cbc18fb75f13d03bebe`. The proposed no-external-import scan was bounded to the new `operations` and `workflow` model packages because Calliope converters are permitted to depend on HAPI FHIR; the moved core model packages themselves remain JDK/Calliope-only.

## Operative follow-up instructions and clarifications

The user directed execution from the preceding plan as the task source of truth, with these exact constraints:

~~~~text
### IMPLEMENT FROM CREATE_PLAN
The plan above is the source of truth for this task.

DO:
- Execute the plan step by step (touch points → approach → tests).
- Reuse plan facts; open/search code only for a concrete gap or failed assumption.
- If the plan lists created artifacts (repro/scripts), reuse those paths — do not recreate.
- On a real blocker (missing symbol, red expected test, conflict with guidelines/issue): fix locally or do a targeted lookup. Stay on the same plan.

DO NOT:
- Re-map / broadly re-explore the repo "from scratch".
- Invent a competing private plan that replaces the one already supplied.
- Call create_plan again for this task.
- Deviate from the plan without a concrete blocker.

Next action: start implementing from the plan (edits/tests as it says).
~~~~

The user subsequently clarified that the approved work specification is revision `000.002`, which is present on the same `mainline` baseline and states “Reviewed and approved by Solution Architect.” This later approved revision supersedes the revision number in the original assignment wording.

## Execution boundary

Perform the bounded Calliope refactoring, focused tests and evidence/report preparation only. Preserve the accepted behavior and all explicit qualifications carried from HCRL 012. Do not change Naming or InformationUnit placements absent a concrete conflict, add runtime coupling, or alter Architecture Continuum content. Do not commit, push, merge, tag, publish, release or deploy. Submit the exact uncommitted candidate and verification evidence for independent review.