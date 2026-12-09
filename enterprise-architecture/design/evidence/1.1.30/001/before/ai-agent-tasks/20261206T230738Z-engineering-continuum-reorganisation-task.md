Task-Issued-At: 2026-12-06T23:07:38.651Z

Event source: Codex session 01a24d7e-6b17-7b02-ba67-f4b71121f499, system-stamped user response_item entering the interaction, rollout line 441.

Follow-up disposition issued at 2026-12-06T23:11:06.567Z, same session and event type, rollout line 517.

<!-- Copyright (c) 2026 Mark Hunter. SPDX-License-Identifier: GPL-3.0-or-later -->

# Engineering Continuum reorganisation

- Accepted predecessor · [Architecture 1.1.29](../../../../../register/1.1.29/hcrl-1.1.29-001.complete.md), source bef761bd1a3dcb2e34ecadba6a6069c4b3fb770a.
- Review boundary · [Architecture governance candidate 1.1.30/001](../../../../../review/1.1.30/hcrl-1.1.30-001.pending.md). The locator allocates no release.
- Prior uncommitted input · Four Themis planning artefacts under software-0.0.0/001, including the [source plan](../../../../software-0.0.0/001/after/test-planning/themis-foundation-test-plan.v000.001.md.gz).

## Operative instruction (verbatim)

`````text
````
# Task: Reorganise Harmonia's Engineering Continuum

## 1. Authority and objective

The Solution Architect directs Codex to reorganise the Harmonia repository so that **`enterprise-architecture/` is the authoritative home for engineering lifecycle artefacts**.

The existing `docs/` directory is to become the eventual publication destination, rather than the permanent location of authoritative engineering specifications.

This assignment is a **structural reorganisation**, not an architectural redesign or content revision.

Preserve existing accepted decisions, requirements, implementation obligations, governance history and evidence.

## 2. Target structure

Establish the following organisation:

```text
enterprise-architecture/
├── governance/
├── design/
├── backlog/
├── implementation/
└── testing/
    └── plans/
```

### Backlog

Relocate authoritative backlog specifications from:

`docs/backlog/`

to:

`enterprise-architecture/backlog/`

Preserve existing filenames, version identifiers, content and acceptance status.

### Implementation

Relocate authoritative implementation standards and guidance from:

`docs/implementation/`

to:

`enterprise-architecture/implementation/`

Preserve their existing content and authority.

Actual software implementation remains in its existing Maven modules.

### Testing

Establish:

`enterprise-architecture/testing/`

as the authoritative location for maintained testing specifications.

Relocate the current **Themis Foundation Test Plan, revision `000.001`**, into:

`enterprise-architecture/testing/plans/`

Preserve its normative test scenarios, expected outcomes, identifiers and traceability.

The Test Plan is a reusable engineering asset, maintained across subsequent software releases.

Its ownership is not limited to `software-0.0.0/001`, although that increment is its initial applicability and provenance context.

Do not invent additional testing directories or processes without demonstrated need.

### Documentation publication

Retain:

`docs/`

as the intended destination for published documentation.

Do not undertake publication-system implementation or a wholesale migration of unrelated documentation in this assignment.

Identify remaining authoritative material under `docs/` that may require subsequent migration, but do not broaden the authorised scope.

## 3. Testing lifecycle distinction

Preserve the following separation:

| Artefact | Authority and lifecycle |
|---|---|
| Backlog Item | Engineering requirements and acceptance criteria |
| Test Plan | Reusable, versioned verification specification |
| Test implementation | Executable tests in the appropriate software modules |
| Test Report | Candidate-specific execution results and evidence |
| HCRL | Authoritative acceptance and disposition |

Test Plans belong in:

`enterprise-architecture/testing/plans/`

Candidate-specific execution reports and supporting evidence remain under the applicable:

`enterprise-architecture/design/evidence/<target>/<iteration>/`

The pending Themis Foundation HCRL remains under its existing review location.

Do not move historical evidence merely because it references a relocated authoritative document.

## 4. Separate normative specifications from candidate observations

The current Themis Foundation Test Plan includes:

- Normative scenarios and expected results.
- Existing implementation coverage.
- Candidate-specific execution readiness.
- Identified implementation prerequisites.
- Unresolved Solution Architect questions.

Preserve all this information.

However, identify the appropriate separation between:

**Enduring verification specification**
- Test scenario identifiers.
- Requirement correspondence.
- Preconditions.
- Procedures.
- Expected results.
- Failure criteria.
- Required evidence.

**Candidate-specific assessment**
- Existing Java test coverage.
- Commit-specific findings.
- Current execution readiness.
- Implementation deficiencies.
- Candidate-specific test references.

Do not silently discard or rewrite either category.

If separation can be achieved mechanically without changing meaning, produce appropriately cross-referenced artefacts.

If it requires substantive interpretation, record the proposed separation for Solution Architect disposition rather than inventing a new testing governance contract.

## 5. Repository reference migration

Identify and update references affected by the authorised relocations.

This includes, where applicable:

- `AGENTS.md`.
- Architecture and software governance documents.
- Backlog specifications.
- Implementation guidance.
- HCRL records.
- Task and Report records.
- Test Plans.
- Maven/build tooling.
- Scripts and automation.
- README files.
- Relative Markdown links.

Preserve the meaning of every reference.

### Historical provenance

Existing HCRL and evidence records are historical records.

Do not rewrite their decisions, acceptance status, timestamps or recorded outcomes.

Where a historical reference must change to remain navigable, make only the minimum necessary path correction.

Retain historical references to the original paths where they are themselves evidence of a historical repository state.

Distinguish historical references from operational references before changing them.

## 6. Implementation constraints

- Prefer Git-recognisable file moves.
- Preserve document content except for necessary path/reference corrections.
- Preserve document versions and identifiers.
- Do not renumber backlog items or test scenarios.
- Do not alter accepted requirements or architectural decisions.
- Do not modify Java production code or test logic.
- Do not change Maven module organisation.
- Do not advance or close `software-0.0.0/001`.
- Do not change the Themis Foundation acceptance status.
- Do not perform unrelated repository cleanup.

Avoid introducing compatibility copies that create competing authoritative documents.

## 7. Governance and provenance

Apply the existing Architecture Change Provenance and applicable governance requirements.

Create the Task and Report records required for this substantive repository reorganisation.

Determine the appropriate existing governance boundary for the relocation.

Do not create a new Architecture baseline or HCRL iteration merely because files are being moved if the governing process does not require one.

If the activity cannot be completed within an existing authorised provenance boundary, identify the exact governance requirement and request Solution Architect disposition before proceeding with the affected change.

This assignment does not authorise an architectural change to Harmonia's functional solution.

## 8. Verification

Before reporting completion:

1. Inventory the files to be relocated and their current references.
2. Confirm all intended source files have been relocated exactly once.
3. Check for broken relative Markdown links.
4. Check references in governance documents and `AGENTS.md`.
5. Check Maven, script and automation references to relocated paths.
6. Verify no duplicate authoritative specifications remain.
7. Verify no accepted content or requirement has changed.
8. Confirm the current Themis candidate's source and executable tests remain unchanged.
9. Run applicable repository validation and conformance checks.
10. Run `git diff --check` and inspect the complete change set.

Report any unresolved references or intentionally retained historical paths.

## 9. Deliverables

Provide:

1. The reorganised repository structure.
2. Relocated authoritative backlog and implementation documents.
3. The Themis Foundation Test Plan in its maintained testing location.
4. Updated operational references.
5. Required governance Task and Report evidence.
6. A relocation and reference-correction inventory.
7. Verification results.
8. Any unresolved governance or testing-structure decisions.

Clearly distinguish completed changes from proposed changes awaiting disposition.

## 10. Git authority

Codex may make the authorised working-tree changes.

**Do not commit, push, merge or change branches without explicit Solution Architect authorisation.**

Do not modify implementation code or advance any pending software acceptance.

Report the resulting working-tree state for review.

## 11. Completion principle

The intended result is:

**`enterprise-architecture/` owns Harmonia's authoritative engineering continuum.**

**`docs/` becomes its eventual publication destination.**

This task establishes that organisation without changing the engineering contracts or disturbing the pending Themis Foundation implementation.
````
`````

## Solution Architect disposition (verbatim)

`````text
**Solution Architect disposition — Engineering Continuum Reorganisation**

Proceed under a dedicated pending Architecture governance review.

Use `1.1.30/001` as the provisional review locator, based on accepted Architecture `1.1.29`.

This does not allocate or accept Architecture release `1.1.30`.

You are authorised to prepare the bounded repository reorganisation as a **working-tree review candidate**, including the required Task, Report and pending HCRL records.

Preserve the existing `software-0.0.0/001` HCRL and its acceptance status.

The authorised target structure is:

```text
enterprise-architecture/
├── governance/
├── design/
├── backlog/
├── implementation/
└── testing/
    └── plans/
        ├── system-test-plan.md
        └── themis-test-plan.md
```

**Testing-plan organisation**

The intended testing model is hierarchical and reusable.

`system-test-plan.md` is Harmonia's top-level maintained verification plan. It identifies solution-level verification responsibilities and references applicable subsystem plans.

`themis-test-plan.md` is the maintained Themis verification plan. It contains the applicable Unit, Integration and System verification obligations, retaining the existing stable `TF-*` scenario identifiers and normative expected outcomes.

The hierarchy of plans must not be confused with the classification of executable tests.

The current Themis Foundation Test Plan revision `000.001` is source material for establishing these maintained plans.

Separate its enduring test specifications from candidate-specific coverage, readiness, implementation findings and execution references. Preserve the latter as cross-referenced evidence associated with `software-0.0.0/001`.

Do not invent detailed System Test scenarios for components whose verification requirements have not yet been established. The System Test Plan should initially define its role, scope, references and applicable cross-component obligations.

**Governance changes**

Update the Software Development Praxis and other applicable operational references to establish:

- `enterprise-architecture/backlog/` as the authoritative backlog location.
- `enterprise-architecture/implementation/` as the authoritative location for implementation specifications and guidance.
- `enterprise-architecture/testing/plans/` as the authoritative location for maintained Test Plans.
- `docs/` as the intended publication destination, not the authoritative engineering source.
- Candidate-specific Test Reports and execution evidence remaining within the applicable HCRL evidence boundary.

Preserve accepted engineering requirements and historical decisions.

**Scope and verification**

Proceed with the previously identified bounded relocations and necessary reference corrections.

Preserve the historical records identified during preflight.

Do not change Java implementation, executable tests, Maven module structure or the pending Themis acceptance.

Create the required `1.1.30/001` Task, Report and pending HCRL records.

Verify relocation completeness, reference integrity, governance consistency and absence of unintended substantive changes.

Report any governance ambiguity requiring Solution Architect disposition.

**Git restrictions**

Working-tree modifications are authorised.

No commit, push, merge or branch changes are authorised.

Present the complete candidate and verification results for Solution Architect review.
`````
