<!-- Copyright (c) 2026 Mark Hunter. SPDX-License-Identifier: GPL-3.0-or-later -->

# Task Details — BL-0016 Increment 1

**Target:** prospective `software-0.0.4/001`, as explicitly designated by the Solution Architect. This is a development and evidence target only; it does not allocate a software release, publish or accept a baseline.

**Task-Issued-At:** UNRESOLVED. The exact attributable system timestamp for the operative instruction entering this interaction is unavailable. The issue supplied local date/time `2026-12-23 17:27` without a timestamp precision or offset; it is not substituted for the governed event. Preserve the unresolved filename prefix for Solution Architect treatment before closure.

**Source:** direct user assignment expressly issued under Solution Architect authority, followed by the attributable Solution Architect target designation below. Both instructions are preserved verbatim in this Task.

**Originating Harmonia state:** branch `feature/BL-0016-Mechane-Foundation`, commit `23065613a01afa858908926723505eb9e1c043af`, Architecture 1.1.48; two unrelated untracked Architecture 1.1.45 evidence files are preserved.

**Last completed software HCRL:** [`software-0.0.2/001`](../../../../../register/software-0.0.2/hcrl-software-0.0.2-001.complete.md), with `software/v0.0.2` identified as its accepted release locator. The direct predecessor relationship for prospective `software-0.0.4` is not established: [`software-0.0.3/001`](../../../../../review/software-0.0.3/hcrl-software-0.0.3-001.pending.md) remains pending for BL-0015/Kleio, and the Solution Architect expressly preserves predecessor-acceptance, integration and Paradeigma closure conditions.

**Applicable work specification:** [BL-0016 revision 000.002](../../../../../../backlog/BacklogItem-0016-Mechane-Foundation.v000.002.md); governing decisions: [Architecture 1.1.48/001](../../../../../register/1.1.48/hcrl-1.1.48-001.complete.md), especially DR-4–7 and DR-24; reconciled proposal: [revision 002](../../../../1.1.48/001/after/mechane-foundation-proposal.002.md).

## Operative instruction — original assignment

````markdown
# BL-0016 — Mechane Foundation

## Increment 1 — ArchiMate Model Incorporation

### 1. Assignment authority

The Solution Architect authorises implementation of Increment 1 of BL-0016 revision 000.002.

The governing architecture is Harmonia Architecture 1.1.48.

Read and comply with the applicable repository governance, software-development and engineering instructions before commencing.

Authoritative artefacts:

- `enterprise-architecture/design/register/1.1.48/hcrl-1.1.48-001.complete.md`
- `enterprise-architecture/backlog/BacklogItem-0016-Mechane-Foundation.v000.002.md`
- `enterprise-architecture/design/evidence/1.1.48/001/after/mechane-foundation-proposal.002.md`

### 2. Repository baseline

Target repository: `fhirfactory/harmonia`

Branch: `feature/BL-0016-Mechane-Foundation`

Accepted architecture baseline commit:

`23065613a01afa858908926723505eb9e1c043af`

Preserve the two unrelated untracked Architecture 1.1.45 evidence files.

The HCIM source repository is available locally at:

`/home/hunterm/Development/Code/harmonia-canonical-model`

Use this local repository as the source of the incorporation.

Verify that the authorised commit `3c03750a6863b2c48343c4fbe8c4e19fd846b6cf` is available locally.

Read source files directly from that Git revision, irrespective of the current working-tree contents.

Treat the source repository as strictly read-only.

Do not modify its files, index, branches or working-tree state. Do not perform a checkout, pull, reset or stash.

No remote repository access is required if the authorised revision is available locally.

### 3. Objective

Incorporate the existing HCIM ArchiMate Java representation into Harmonia Calliope-Models, preserving its established semantics, strongly typed representation and applicable test coverage.

This is a bounded incorporation exercise, not a model redesign.

### 4. Stage 1 — Import and dependency reconciliation

Incorporate:

- All 79 production types within `net.fhirfactory.harmonia.model.cim.archimate`.
- The verified Element dependency closure.
- Required members of the sealed datatype family.
- The abstract CompositeBusinessElement support class.
- Applicable source tests and test fixtures.

Preserve:

- Existing Harmonia core implementations.
- Existing public API semantics.
- Existing final Element methods.
- Native ArchiMate type inventory.
- Existing dependency direction.
- Source copyright, licensing and provenance.

Pay particular attention to the three differing core files identified during the architecture investigation.

Do not automatically overwrite existing Harmonia implementations with HCIM equivalents.

The previously identified 37 datatype files are the investigated dependency closure, not permission to import unrelated HCIM capabilities.

Where dependency reconciliation requires a material change to established public semantics, stop and report the conflict to the Solution Architect.

### 5. Import reconciliation register

Produce a persistent reconciliation register identifying every relevant source file.

For each file, record:

- Source path.
- Destination path, where applicable.
- Disposition: IMPORTED, REUSED, ADAPTED or EXCLUDED.
- Reason for the disposition.
- Nature of any differences.
- Associated verification evidence.

Include the pinned source revision and licence provenance.

Distinguish mechanical integration adaptations from semantic changes.

The register must enable independent verification without requiring the reviewer to reconstruct the import investigation.

### 6. Stage 2 — Verification

Establish and execute verification covering:

- Correspondence of all 79 authorised ArchiMate production types.
- Preservation of inheritance and strongly typed associations.
- Preservation of public API semantics.
- Correctness and completeness of the imported dependency closure.
- Compatibility with existing Harmonia core implementations.
- Preservation of sealed datatype constraints.
- Execution of applicable imported tests.
- Absence of reverse dependencies from existing core packages into the ArchiMate package.
- Absence of unintended HCIM healthcare model incorporation.
- Regression testing of existing Harmonia capabilities.

Record actual test execution results, including failures, errors and skipped tests.

Do not treat compilation alone as sufficient verification.

Do not remove, disable or weaken existing tests to achieve a passing result.

Where a required test cannot be executed, record the limitation explicitly.

### 7. Explicit exclusions

Do not introduce:

- SoftwareComponent.
- OperationalState or OperationalStatusEnum.
- MechaneSoftwareComponent.
- Mechane or Mechane-Foundation Maven modules.
- ProcessingPlant.
- Workshop.
- MechaneErgon.
- MechaneWorker.
- Concrete HCIM healthcare composites.
- Additional ArchiMate metamodel capabilities.

Do not refactor Themis, Echo, Kleio or Kybernetes.

Do not introduce new architectural capabilities or undertake opportunistic refactoring.

Do not modify the accepted architecture or backlog to accommodate implementation difficulties.

### 8. Completion evidence

Produce the applicable software-development evidence required by repository governance, including:

- Import reconciliation register.
- Source provenance record.
- Implementation summary.
- Test plan and execution results.
- Dependency verification results.
- Outstanding limitations or deviations.
- Changed-file inventory.

Identify any adjustments made during implementation and explain their necessity.

### 9. Git and release restrictions

Do not stage, commit, push, merge, tag or change the target branch.

Do not allocate a software release.

Do not infer acceptance of pending Kleio software or closure of Paradeigma obligations.

### 10. Completion boundary

Complete both stages of Increment 1 and stop.

Return a concise implementation and verification report for Solution Architect review and subsequent independent verification.

Do not commence Increment 2.

The implementation agent must not declare its own work formally accepted.
````

## Authoritative target clarification — subsequent instruction

````text
The Solution Architect authorises `software-0.0.4/001` as the prospective software development target and HCRL iteration for BL-0016.

The following qualifications apply:

- `software-0.0.3/001` remains exclusively associated with BL-0015/Kleio.
- `software-0.0.4/001` provides the development and evidence-management boundary for all three BL-0016 increments.
- Each increment remains independently verifiable and subject to separate implementation authority.
- This designation does not constitute formal software release allocation, publication or acceptance.
- Formal release closure remains conditional upon resolution of predecessor acceptance, integration and Paradeigma obligations.
- Preserve the sequencing qualifications established under Architecture 1.1.48/001 DR-24.

Confirm that this distinction between a prospective development target and formal release allocation is compatible with the governing software-development praxis.

If compatible, establish the applicable evidence structure and proceed with the authorised Increment 1 assignment.

If incompatible, identify the precise governance provision preventing progression and stop.

No additional implementation scope or Git operations are authorised.
````

**Application boundary:** the prospective software target is compatible with Software Development Praxis §§2 and 6. Work is limited to Increment 1; no software release allocation, acceptance, publication, stage 2/3 work, or prohibited Git operation is authorised. The unresolved issuance timestamp remains visible for Solution Architect disposition.