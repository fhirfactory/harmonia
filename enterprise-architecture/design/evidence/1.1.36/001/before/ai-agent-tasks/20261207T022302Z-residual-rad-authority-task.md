Task-Issued-At: 2026-12-07T02:23:02.369Z

Event source: system-stamped user instruction entering Codex session 01a24d7e-6b17-7b02-ba67-f4b71121f499, rollout line 2908.

<!-- Copyright (c) 2026 Mark Hunter. SPDX-License-Identifier: GPL-3.0-or-later -->

# Residual RAD authority reconciliation Task

Baseline: [accepted Architecture 1.1.35](../../../../../register/1.1.35/hcrl-1.1.35-001.complete.md)
at HEAD `2c9c4c1953566cf8bc166c9da1ac1f27493c9e74` on `feature/BL-0010-Themis-Policy-Repository-Framework`.
The accepted architecture includes prior working-tree changes. The review
locator 1.1.36/001 is provisional. Concurrent Themis work is outside scope.

## Operative instruction

# Harmonia — Legacy RAD Retirement
## Residual Architectural Authority Reconciliation

### Goal

Resolve the remaining architectural authority dependencies identified during Architecture `1.1.35/001`, enabling the eventual retirement of `docs/markdown/` as a historical RAD repository.

This is an authority-succession exercise, **not a general architectural redesign or completion exercise**.

### Expected Outcome

Every remaining authority dependency has an explicit, evidence-supported disposition.

Accepted and enduring architectural rules have maintained authoritative homes outside `docs/markdown/`.

Historical, superseded, candidate and deferred material retains its existing standing without becoming new architectural obligations.

Any genuine conflict requiring Solution Architect judgement is identified rather than resolved through assumption.

### Context

- Accepted working-tree Architecture baseline: `1.1.35`.
- Architecture `1.1.31`–`1.1.34` retired the four originally authoritative legacy RAD documents.
- Architecture `1.1.35/001` reconciled all 27 previously unresolved documents and established three additional bounded authoritative provisions.
- The accepted `1.1.35/001` disposition matrix identifies the remaining authority dependencies.

**Authoritative input:**

`enterprise-architecture/design/evidence/1.1.35/001/after/provision-dispositions.md`

Also consult the original `1.1.5/002` reconciliation evidence and current Architecture Continuum governance.

### Constraints

1. Preserve accepted architectural decisions, identities, relationships and qualifications.
2. Do not promote candidate or deferred assertions into accepted authority.
3. Do not reopen Q-10, B2.1 or completed reconciliations.
4. Do not reinstate superseded Capability/Feature definitions.
5. Distinguish modelling methodology from architectural element definitions and implementation responsibilities.
6. Preserve established scope limitations and historical provenance.
7. Prefer existing maintained authority rather than creating duplicate governance.
8. Do not introduce canonical elements, relationships, responsibility allocations or implementation obligations without established authority.
9. Do not modify Junie's concurrent Themis implementation.
10. Do not delete or relocate legacy RAD files during this increment.

### Authorised Activity / Scope

Reconcile the residual provisions across four areas.

**Strategy**

Determine the continuing standing of residual Capability derivation, ICT foundation lenses, Course-of-Action qualification and Resource qualification methods.

Preserve accepted Capability/Feature semantics without reinstating superseded catalogues.

**Business**

Determine the continuing standing of Actor/Role qualification, contextual behaviour derivation and Business metamodel provisions.

Preserve the distinctions between Business Functions, Services, Processes and their relationships to Capability accountability.

**Information**

Determine the continuing standing of general Information Architecture modelling rules and Domain03-to-04 traceability.

Preserve established information authority, provenance, containment and relationship semantics without converting candidate concepts into accepted instances.

**Information Systems — Domain05**

Determine the continuing standing of bounded specialisation, handoff, terminal and interaction rules.

Preserve accepted application responsibilities while retaining candidate structures and deferred interfaces in their existing qualified state.

For each area:

1. Identify the exact residual provisions and their existing authority.
2. Determine whether they are already represented, superseded, historical/deferred, or require maintained succession.
3. Incorporate only established enduring rules into appropriate maintained authority.
4. Reconcile live references to their established successors.
5. Record source-level and provision-level dispositions.
6. Preserve original source content and historical provenance.

### Report

Provide:

- A provision-level disposition matrix covering all residual authority dependencies.
- Maintained successor locations for operative provisions.
- Explicit treatment of candidate, deferred and superseded material.
- Any genuine conflicts requiring Solution Architect disposition.
- Changes to governed architecture, governance and references.
- Validation results and exact changed-file inventory.
- Git status and concurrent-work considerations.
- An explicit assessment of whether any **architectural authority dependencies** still prevent retirement of `docs/markdown/`.

Prepare the governed change for Solution Architect review using established repository governance and evidence locations:

`enterprise-architecture/design/evidence/<version>/<iteration>/`

### Git and concurrent-work restrictions

Do not stage, commit, push, switch branches, reset or otherwise modify Git state without explicit authorisation.

Do not modify Junie's concurrent Themis work.

### Completion Criterion

All remaining architectural authority dependencies identified by `1.1.35/001` have been reconciled or explicitly presented for Solution Architect disposition.

The original legacy RAD documents remain intact.

**Physical retirement of `docs/markdown/` is not authorised by this task.**
