Task-Issued-At: 2026-12-07T03:06:33.189Z

Event source: system-stamped user instruction entering Codex session 01a24d7e-6b17-7b02-ba67-f4b71121f499, rollout line 3250.

<!-- Copyright (c) 2026 Mark Hunter. SPDX-License-Identifier: GPL-3.0-or-later -->

# Final residual RAD authority disposition Task

Baseline: [accepted Architecture 1.1.36](../../../../../register/1.1.36/hcrl-1.1.36-001.complete.md)
at HEAD `86c519070650745a9a12f0e511dc9383b54b1cc5` on `feature/BL-0010-Themis-Policy-Repository-Framework`.
The review locator 1.1.37/001 is provisional. Concurrent Themis work is outside scope.

## Operative instruction

# Harmonia — Legacy RAD Retirement
## Final Residual Authority Disposition

### Goal

Resolve the remaining architectural authority questions recorded in Architecture `1.1.36/001`, establishing whether each provision represents continuing authority, existing maintained authority or historical-only material.

The objective is to **complete the architectural authority disposition necessary for eventual retirement of `docs/markdown/`**, without reopening completed design or undertaking further architectural development.

### Expected Outcome

Every remaining authority dependency has an explicit, evidence-supported disposition:

1. **Continuing authority:** An accepted, operative provision requiring a maintained authoritative home.
2. **Existing authority:** A provision already adequately represented by the Architecture Continuum or maintained governance.
3. **Historical-only:** A provision describing historical methodology, superseded decisions, examples, candidates or deferred proposals without current independent authority.

Where continuing authority is established, identify its necessary maintained successor.

Do not treat a candidate or deferred proposal as an accepted obligation merely because it remains unresolved.

### Context

- Accepted Architecture baseline: `1.1.36`.
- Architecture `1.1.31`–`1.1.34` retired the four originally authoritative legacy RAD documents.
- Architecture `1.1.35/001` reconciled the 27 previously unresolved legacy documents.
- Architecture `1.1.36/001` established additional maintained provisions and explicitly retained residual authority questions under DR-4.

**Primary input:**

`enterprise-architecture/design/register/1.1.36/hcrl-1.1.36-001.complete.md`

Use its DR-4 disposition and the corresponding provision matrix:

`enterprise-architecture/design/evidence/1.1.36/001/after/provision-dispositions.md`

Consult current governance, canonical elements and earlier accepted reconciliation evidence as necessary.

### Constraints

1. Preserve all accepted architectural decisions, identities, relationships and qualifications.
2. Distinguish an accepted architectural obligation from historical modelling methodology.
3. Do not reinstate superseded Capability/Feature definitions.
4. Do not promote candidate, deferred or withdrawn assertions into accepted architecture.
5. Do not reopen Q-10, B2.1 or other previously completed dispositions.
6. Do not invent missing architectural identifiers, relationships or responsibilities.
7. Do not introduce new implementation, deployment or recovery obligations.
8. Preserve source provenance, historical citations and existing qualification records.
9. Do not modify Junie's software implementation.
10. Do not delete, relocate or archive `docs/markdown/` during this increment.

### Authorised Activity / Scope

Adjudicate the remaining provisions identified under DR-4 of Architecture `1.1.36/001`.

**Strategy**

Determine the standing of the 18 technical enablement lens profiles and the historical five-stage Capability derivation and formula.

Distinguish enduring qualification rules from methodology used to construct superseded Capability models.

**Business**

Determine the standing of:

- Naming and structural-reference rules.
- K9 applicability.
- Capacity and reusable composition.
- Historical truth and contextual obligations.
- Healthcare Service context and sufficiency qualifications.

Preserve current Business Architecture responsibilities and Capability/Feature semantics.

**Information**

Determine the standing of:

- Remaining Information categories and qualification rules.
- Temporal semantics.
- Recursive containment and hierarchy.
- Context relationships.
- Mandatory Healthcare Service reference scope.

Preserve accepted Information authority, provenance and relationship semantics.

**Information Systems — Domain05**

Determine the standing of:

- Availability and vocabulary boundaries.
- Compartment boundaries.
- Narrow handoff and forwarding dependencies.
- Praxis and fan-out qualifications.
- Detailed Pylai interaction patterns.

Preserve accepted application responsibilities, established canonical contributions and qualified candidate material.

For each provision:

1. Establish its original scope and recorded standing.
2. Determine whether later accepted authority already governs it.
3. Assign one of the three dispositions.
4. Identify an exact maintained successor where applicable.
5. Preserve historical qualifications and source correspondence.
6. Identify any genuinely undecidable architectural question requiring Solution Architect judgement.

### Deliverable

Prepare a governed Architecture review candidate containing:

- A provision-level disposition matrix for every remaining DR-4 dependency.
- The supporting architectural evidence for each classification.
- Exact maintained successors for continuing and already-established authority.
- Explicit historical-only dispositions where justified.
- A concise set of genuine architectural decisions requiring Solution Architect review.
- Any necessary bounded governance and reference amendments.
- Validation evidence and a complete changed-file inventory.

Avoid creating another indefinite list of unresolved authority dependencies. Where current evidence establishes the answer, make a supported recommendation rather than deferring it.

Do not resolve genuinely undecidable architectural questions through assumptions.

### Report

Report:

- The number of provisions assigned to each disposition.
- Any remaining decisions requiring Solution Architect judgement.
- Whether any independent architectural authority remains in `docs/markdown/`.
- Whether architectural authority reconciliation is complete.
- Any remaining historical preservation or reference dependencies.
- Verification results and Git status.

Use established repository governance and evidence locations:

`enterprise-architecture/design/evidence/<version>/<iteration>/`

### Git and concurrent-work restrictions

Do not stage, commit, push, switch branches, reset or otherwise modify Git state without explicit authorisation.

Preserve Junie's concurrent Themis implementation.

### Completion Criterion

Every residual authority dependency identified by Architecture `1.1.36/001` has a defensible disposition or a specific decision presented for Solution Architect judgement.

The resulting review establishes whether **architectural authority is sufficiently reconciled to proceed to historical preservation and physical directory retirement**.

Physical deletion, relocation or archival of `docs/markdown/` is not authorised.
