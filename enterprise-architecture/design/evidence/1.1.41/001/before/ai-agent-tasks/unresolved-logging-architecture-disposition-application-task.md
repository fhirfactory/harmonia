<!-- Copyright (c) 2026 Mark Hunter. SPDX-License-Identifier: GPL-3.0-or-later -->

# Task — Apply the Bounded Logging Architecture Reconciliation

Task-Issued-At: UNRESOLVED

The operative instruction is available, but its attributable entry
timestamp and derived UTC filename prefix are unavailable. Preserve
this qualification under DR-6.

**Target and iteration** · [Architecture 1.1.41/001][review], application
against accepted Architecture 1.1.40. HEAD
`131240d49d6782917bb6b639db694c255d66b1d9`, tree
`e3d4ceb14dfcb6acf499a8fb8be93b2d4afef30e`. The exact
[reviewed HCRL before disposition][reviewed] is recoverable from the
retained patch. The [matrix][matrix] and both reviewed patches are
unchanged.

## Operative instruction

```markdown
Please proceed with **Architecture HCRL `1.1.41/001` — Bounded Logging Architecture Reconciliation**.

The Solution Architect has agreed to proceed with the proposed dispositions following review of:

- `hcrl-1.1.41-001.pending.md`
- `logging-disposition-matrix.md`
- `logging-rad-and-invariant7.patch`
- `logging-roadmap.patch`

The review found no material architectural objections to the proposed reconciliation.

## 1. Record the Decision Review dispositions

Update the pending HCRL with the following dispositions.

| Decision | Disposition | Comment |
|---|---|---|
| DR-1 | ACCEPTED | End-to-end Logging is allocated to `software-0.0.1`, including PostgreSQL persistence and governed Grafana retrieval. Full Kybernetes operational-control integration remains in `software-0.0.2`. |
| DR-2 | ACCEPTED | Logging Retrieval API is the governed Grafana PEP. Themis retains authorisation authority; independent PHI-exclusion validation is mandatory. Grafana has no direct access to authoritative Logging tables. |
| DR-3 | ACCEPTED | Both lifecycle and persistence-recovery refinements are accepted as recorded in DR-3.01 and DR-3.02. |
| DR-3.01 | ACCEPTED | Orderly shutdown provides configurable bounded grace. Only a valid correlated ACK establishes successful synchronous delivery. Expiry produces an explicitly unconfirmed outcome. |
| DR-3.02 | ACCEPTED | Recoverable persistence failures retain Log-Central responsibility. Evidence-supported permanent loss is permissible after unrecoverable failure, with explicit PHI-safe reporting. Indeterminate outcomes remain distinct. |
| DR-4 | ACCEPTED | Structured, explicitly permitted PHI-safe LogEvents are the primary safeguard. Independent console, ingestion and retrieval enforcement remain mandatory. |
| DR-5 | ACCEPTED WITH SCOPE LIMITATION | Approve the narrowly scoped historical supersession approach identified in the disposition matrix. Preserve original historical content and apply notices only to the specifically identified assertions. |
| DR-6 | ACCEPTED WITH QUALIFICATION | Accept the bounded verification and provenance evidence. Preserve the unresolved original instruction-entry timestamps and filename-prefix limitation explicitly; do not fabricate or reconstruct them. |

Preserve the exact Solution Architect decisions and distinguish accepted architectural direction from unverified implementation conformance.

## 2. Apply the reviewed Architecture changes

Use the exact reviewed patches as the application basis:

- `enterprise-architecture/design/evidence/1.1.41/001/after/logging-rad-and-invariant7.patch`
- `enterprise-architecture/design/evidence/1.1.41/001/after/logging-roadmap.patch`

Before application, verify that their expected predecessor content matches the current working tree.

If any substantive difference or conflict exists, stop and report it rather than silently adapting the patches.

Apply the bounded changes to:

- The four identified existing RAD elements.
- `AGENTS.md` Invariant 7.
- The Software Delivery Roadmap.

Preserve all unrelated material, architectural identities, relationships, Views and navigation.

Do not introduce new architectural elements or modify unrelated delivery increments.

## 3. Historical supersession

Apply only the narrowly scoped historical notices approved under DR-5.

Use the established repository supersession conventions, including explicit boundaries and references to the accepted successor provisions.

Preserve the historical wording and evidence.

The scope is limited to the exact assertions identified in `logging-disposition-matrix.md`.

Do not rewrite historical documents or broaden their retirement standing.

## 4. Architecture verification

Perform the required governed Architecture verification, including:

- Exact patch application and source correspondence.
- Markdown RAD validation.
- ArchiMate/Open Exchange projection checks required by the repository.
- Verification that the four existing element identities remain unchanged.
- Verification that relationships, Views and navigation remain unchanged.
- Verification of Invariant 7 and roadmap correspondence.
- Verification of historical supersession notices and successor references.
- Verification that the pending software HCRL retains its separate standing.

Record commands, results, candidate identities, qualifications and any unexecuted checks.

Do not claim successful verification without executed evidence.

## 5. HCRL completion preparation

Update the HCRL and its supporting evidence according to the Architecture Review Praxis.

Prepare the exact Architecture candidate for final confirmation.

If all mandatory checks are satisfied or appropriately dispositioned, prepare the HCRL completion and registration materials for Solution Architect confirmation.

**Do not independently declare Architecture `1.1.41` accepted or released.**

Preserve `1.1.40` as the accepted baseline until the applicable confirmation and release requirements have been fulfilled.

Do not modify the pending Logging software implementation specifications except for necessary administrative cross-references.

## 6. Git restrictions

**No Git staging, commits, merges, tagging or pushing are authorised.**

Do not change the Git index.

Do not initiate Logging implementation.

Return:

1. Updated HCRL with recorded dispositions.
2. Exact applied-source inventory.
3. Architecture verification report.
4. Any remaining qualifications or conflicts.
5. Proposed closure and release actions requiring explicit Solution Architect authorisation.

The objective is to complete the bounded Architecture reconciliation and return to `software-0.0.1` Logging delivery without further architectural expansion.
```

[review]: ../../../../../review/1.1.41/hcrl-1.1.41-001.pending.md
[reviewed]: ../logging-reviewed-hcrl-before-disposition.patch
[matrix]: ../../after/logging-disposition-matrix.md
