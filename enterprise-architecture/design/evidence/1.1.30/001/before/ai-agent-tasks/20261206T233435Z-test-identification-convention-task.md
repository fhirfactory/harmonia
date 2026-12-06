Task-Issued-At: 2026-12-06T23:34:35.451Z

Event source: Codex session 01a24d7e-6b17-7b02-ba67-f4b71121f499, system-stamped user response_item entering the interaction, rollout line 711.

<!-- Copyright (c) 2026 Mark Hunter. SPDX-License-Identifier: GPL-3.0-or-later -->

# Test identification convention

This instruction extends the [Engineering Continuum reorganisation Task](20261206T230738Z-engineering-continuum-reorganisation-task.md)
under the same [pending Architecture review 1.1.30/001](../../../../../review/1.1.30/hcrl-1.1.30-001.pending.md#dr-2).
Architecture 1.1.29 remains accepted. The immediate input is the uncommitted
reorganisation candidate at bef761bd1a3dcb2e34ecadba6a6069c4b3fb770a.

## Operative instruction (verbatim)

````text
**Solution Architect direction — Test Identification Convention**

Extend the existing Engineering Continuum reorganisation candidate under pending Architecture review `1.1.30/001`.

The Solution Architect has agreed to establish a consistent, reusable test-identification convention across Harmonia.

### 1. Identifier format

Adopt:

`<SUBSYSTEM>-<FUNCTIONAL-AREA>-<SEQUENCE>`

Examples:

- `THEMIS-AUTHZ-0001` — Authorisation.
- `THEMIS-PASS-0001` — Passport lifecycle.
- `THEMIS-CENT-0001` — Central operations.
- `THEMIS-SATL-0001` — Satellite operations.
- `HARMONIA-AVAIL-0001` — Solution-wide availability.

Test vectors use a suffix:

`<TEST-ID>.<VECTOR>`

For example:

`THEMIS-AUTHZ-0001.01`

Identifiers must be unique across the maintained Test Plans, stable across releases, and never reused after retirement.

Each Test Plan manages its own identifiers. No central sequence-allocation mechanism is required.

Do not embed software releases, test execution runs or test levels in identifiers.

### 2. Apply the convention

Update:

- `enterprise-architecture/testing/plans/system-test-plan.md`
- `enterprise-architecture/testing/plans/themis-test-plan.md`
- The corresponding Themis candidate-specific coverage assessment.

Replace the existing 64 `TF-*` scenario identifiers with identifiers conforming to the new convention.

Preserve every existing scenario's normative meaning, requirements, procedures, expected results and failure criteria.

Retain a complete, unambiguous old-to-new identifier correspondence table so historical references remain traceable.

Preserve individual test-vector identity and reporting requirements.

### 3. Governance

Document the naming rules in the appropriate testing governance material.

Maintain the distinction between:

- Test Plan identity.
- Test Case identity.
- Test Vector identity.
- Test execution and result identity.

The System Test Plan remains the top-level verification plan and references subsystem plans.

Component-specific scenarios retain subsystem ownership even when their results contribute to solution-wide verification.

### 4. Scope boundaries

This is a bounded extension to the existing `1.1.30/001` working-tree candidate.

Update applicable Task, Report and HCRL provenance records.

Do not create another Architecture review iteration.

Do not modify Java source, executable tests, accepted backlog requirements or Themis implementation evidence beyond necessary test-identifier correspondence.

Do not change `software-0.0.0/001` acceptance status.

### 5. Verification

Verify:

1. All 64 scenarios have unique identifiers.
2. Every old identifier maps to exactly one new identifier.
3. Every new identifier maps back to its original.
4. All scenario references and coverage mappings resolve.
5. No scenario or expected outcome has been lost or substantively altered.
6. Test Plans remain reusable independently of software releases.
7. Applicable governance and Markdown validation passes.

Report the mapping, modified files and validation results.

**Working-tree changes are authorised. No commit, push, merge or branch change is authorised.**
````
