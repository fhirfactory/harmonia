Task-Issued-At: 2026-11-29T21:31:05.156Z

Event source: Codex session JSONL response_item timestamp for this operative user instruction at interaction entry.

<!-- Copyright (c) 2026 Mark Hunter. SPDX-License-Identifier: GPL-3.0-or-later -->

# AI-Agent Task Details — BL-0006 Calliope Deltion and Pragma Implementation

**Agent** · Codex  
**Repository and branch** · `fhirfactory/harmonia` · `feature/BL-0006-Calliope-Pragma`  
**Software target** · `software-0.1.0` / `012`, development identity `0.1.0-SNAPSHOT`  
**Architecture baseline** · `1.1.26`  
**Originating source** · commit `e9b9587c113be79980201f5d0bf6a15fdc0c0dba`, tree `58468650152378a2df1a5b2b54cd5619f736b4f8`. Draft.000.002 and Draft.000.003 design and report files were already untracked.  
**Backlog specification** · [Item 0006 revision 000.001](../../../../../../../docs/backlog/BacklogItem-0006-Calliope-Pragma.v000.001.md)  
**Accepted design** · [Draft.000.003](../../../../../offline-design/DRP-Calliope-Pragma-Information-Model.Draft.000.003.md) with the [recorded `assemble()` amendment](../../../../../review/software-0.1.0/hcrl-software-0.1.0-012.pending.md#dr-1). The [reviewed bytes](../reviewed-design/DRP-Calliope-Pragma-Information-Model.Draft.000.003.md.gz) preserve the input before amendment.  
**Accepted development predecessor** · [BL-0005, HCRL software-0.1.0/011](../../../../../register/software-0.1.0/hcrl-software-0.1.0-011.complete.md)

This record formalises the original assignment. At issuance the Backlog Item
revision and HCRL iteration had yet to be established. The [reconciliation
instruction](20261129T213239Z-bl-0006-governance-reconciliation-task.md)
preserves the authorisation and resolves that sequencing. Implementation
and its candidate verification follow the reconciliation activity.

## Operative instruction (verbatim)

~~~~markdown
````
# Codex Assignment — BL-0006 Calliope Deltion/Pragma Implementation

**Repository:** `fhirfactory/harmonia`  
**Branch:** `feature/BL-0006-Calliope-Pragma`  
**Architecture baseline:** `1.1.26`  
**Software version:** `0.1.0-SNAPSHOT`

## 1. Objective

Implement and comprehensively test the Calliope Deltion and Pragma object models according to:

`DRP-Calliope-Pragma-Information-Model.Draft.000.003.md`

The Solution Architect has accepted this design as the implementation basis, with one naming adjustment:

**Rename `PragmaAssembly.create(...)` to `PragmaAssembly.assemble(...)`.**

The assembly operation creates a detached, validated representation. It does not register or persist a managed Pragma.

This assignment authorises implementation within Calliope only.

## 2. Required implementation

Implement the model elements specified in Draft.000.003:

1. `SoftwareComponentInstanceReference`
2. `InformationUnitReference`
3. `ActivityMetadata`
4. `DeltionMetadata`
5. `Deltion`
6. `Pragma`
7. `PragmaAssembly`
8. Associated strict canonical encoding and decoding

Reuse the existing Calliope `Topic`, metadata values, naming conventions, validation patterns and exception mechanisms.

Do not duplicate existing functionality.

### Reference semantics

`SoftwareComponentInstanceReference` contains:

- Solution namespace.
- Complete versioned software-component Topic.
- Instance UUID.

`InformationUnitReference` contains:

- Complete versioned IU Topic.
- IU UUID.
- Exact positive Managed Revision.

Both provide friendly, fully qualified `name()` values and unambiguous canonical representations.

Preserve Topic versions in equality, hashing, encoding and decoding.

### Deltion and Pragma

Deltion is the generic operational CoreObject representation.

Pragma composes Deltion and exposes only:

```java
UUID id();
Topic concept();
SoftwareComponentInstanceReference whereFrom();
InformationUnitReference input();
```

All four Pragma properties are immutable after creation.

`Deltion.role` identifies Pragma as an operational object type and is distinct from `Pragma.concept()`.

Pragma has no `output()`, `outcome()`, setters, persistable subclass hierarchy or generic facade interface.

Use the accepted three-key canonical attribute representation.

### Assembly

Implement the validating `PragmaAssembly` operations described in Draft.000.003, using `assemble(...)` instead of `create(...)`.

Maintain clear separation between:

- Detached model assembly and validation.
- Managed object registration and retrieval.
- Transaction coordination.
- Authoritative persistence.

Only the first responsibility belongs to this implementation increment.

## 3. Validation and invariants

Enforce:

- Required identity, role, reference and metadata fields.
- Strict canonical reference parsing.
- Complete Topic version preservation.
- Defensive copying and immutable representation exposure.
- Pragma role-attribute immutability across same-identity transitions.
- Governed metadata replacement rules.
- Reconstitution without generating new identities or changing established properties.
- Whole-candidate rejection when validation fails.
- Safe, structured diagnostic information.

Do not silently repair malformed stored representations.

## 4. Unit testing

Implement the acceptance criteria from Draft.000.003 §7.

Tests must cover valid construction, malformed input, canonical round trips, reference equality and hashing, revision boundaries, Topic versions, immutable Pragma properties, metadata transitions and rejection of invalid successors.

Use independent expected fixtures rather than deriving expected values from the implementation being tested.

Maintain the existing Calliope test suite without regressions.

Where practical, include tests verifying that the new model has no runtime dependencies on Mneme, Mnemosyne, Infinispan or workflow components.

## 5. Scope restrictions

Do not implement:

- `DeltionCacheClient` runtime behaviour.
- `PragmaCache` runtime behaviour.
- Infinispan transaction-control caches.
- Mneme transaction orchestration.
- Mnemosyne persistence.
- Themis runtime enforcement.
- Petasos subscription or publication behaviour.
- Pragmatosis execution behaviour.
- Distributed object lifecycle management.

Do not alter accepted Architecture Continuum content.

Do not introduce new runtime frameworks to satisfy future integration concerns.

## 6. Verification

Run the complete applicable Calliope tests using Java 21 and Maven.

Report:

- New and existing test counts.
- Failures, errors and skips.
- Package and dependency changes.
- Any unresolved acceptance criteria.
- Any genuine conflicts between the accepted design and existing code.

Do not report successful Maven execution with zero discovered tests as architecture-test verification.

## 7. Deliverables

1. Complete Calliope model implementation.
2. Comprehensive unit tests.
3. Updated Draft.000.003 documentation reflecting the accepted `assemble()` naming adjustment, preserving the accepted design semantics.
4. Concise implementation report covering changes, validation and outstanding issues.

Do not create another design revision unless a genuine contradiction requires Solution Architect adjudication.

**Do not commit or push.**

Stop after implementation and verification, and submit the results for independent review and the BL-0006 acceptance process.

## Completion condition

A complete, independently testable Calliope Deltion/Pragma model that satisfies the accepted design and is ready for HCRL review.

No distributed runtime implementation is required for this backlog increment.
````
~~~~
