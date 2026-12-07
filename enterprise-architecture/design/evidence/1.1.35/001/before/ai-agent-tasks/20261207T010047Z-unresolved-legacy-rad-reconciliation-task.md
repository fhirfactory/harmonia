Task-Issued-At: 2026-12-07T01:00:47.768Z

Event source: Codex session 01a24d7e-6b17-7b02-ba67-f4b71121f499, system-stamped user instruction entering the interaction, rollout line 2453.

<!-- Copyright (c) 2026 Mark Hunter. SPDX-License-Identifier: GPL-3.0-or-later -->

# Unresolved legacy RAD material reconciliation task

The following is the operative Solution Architect instruction.

# Harmonia — Legacy RAD Retirement
## Reconciliation of Unresolved Historical RAD Material

### Goal

Resolve the standing of the 27 documents previously classified as unresolved under:

`docs/markdown/`

Determine whether any remaining operative architectural obligations require maintained authority before retirement of the historical RAD directory.

### Expected Outcome

Every previously unresolved document has a defensible disposition against the current accepted Architecture Continuum and governance.

The reconciliation distinguishes:

- Accepted architectural obligations already represented in maintained authority.
- Accepted obligations requiring bounded incorporation.
- Historical proposals, investigations and superseded material.
- Genuinely unresolved architectural questions that retain their existing qualifications.

The objective is to remove dependencies on the historical RAD repository as an architectural authority, **not to reopen or complete previously deferred architectural design**.

### Context

The original Legacy RAD documentation inventory classified 179 files:

| Classification | Files |
|---|---:|
| Migrated | 38 |
| Historical evidence | 83 |
| Superseded | 16 |
| Publication material | 11 |
| Still authoritative | 4 |
| Unresolved | 27 |

Architecture `1.1.31`–`1.1.34` reconciled the four independently authoritative documents.

Use the current accepted repository baseline, including those reconciliations, subsequent accepted changes and the original migration evidence.

### Constraints

1. Preserve accepted architectural decisions, identities, relationships and qualifications.
2. Do not promote candidate or deferred assertions into accepted architecture without an established decision.
3. Do not treat an unresolved historical proposal as an outstanding implementation obligation.
4. Do not reopen completed architectural reconciliations.
5. Preserve existing source-to-canonical correspondence and historical provenance.
6. Prefer established canonical authority and maintained governance.
7. Do not introduce duplicate architectural authority.
8. Do not modify unrelated software or Junie's implementation.
9. Do not delete or relocate historical RAD files during this task.
10. Follow current repository release and change governance.

### Authorised Activity / Scope

1. Examine the 27 unresolved documents against current authoritative architecture, governance and accepted reconciliation evidence.
2. Establish the disposition of their substantive provisions, including mixed documents containing both accepted and candidate material.
3. Identify any genuinely operative obligations without a maintained successor.
4. Reconcile such obligations into existing maintained authority where their accepted meaning and scope are established.
5. Preserve unresolved design questions as qualified historical or deferred material unless a current accepted decision explicitly establishes their authority.
6. Reconcile live references where exact authoritative successors are available.
7. Record the resulting standing of each document and its relevant provisions.
8. Prepare the governed architectural change and supporting evidence for Solution Architect review.

Do not automatically classify a document as historical-only merely because its accepted elements have been migrated. Confirm that no independent operative rules remain.

### Report

Provide:

- A disposition matrix covering all 27 documents.
- Provision-level treatment of mixed accepted, superseded and deferred material.
- Maintained successor locations for operative obligations.
- Explicit identification of any remaining authority dependencies.
- Historical and provenance dependencies that must survive eventual directory retirement.
- Architectural conflicts requiring Solution Architect disposition.
- Changed-file inventory and validation evidence.
- Git status and concurrent-work considerations.

Use established evidence locations under:

`enterprise-architecture/design/evidence/<version>/<iteration>/`.

**Git restrictions:** Do not stage, commit, push, switch branches, reset or otherwise manipulate Git state without explicit authorisation.

### Completion criterion

All 27 documents have a recorded disposition, and any remaining authoritative dependencies are explicitly identified or reconciled.

The historical RAD directory is not yet authorised for deletion. That decision follows assessment of the remaining references and historical preservation requirements.

## Originating state

- Accepted baseline: [Architecture 1.1.34](../../../../../register/1.1.34/hcrl-1.1.34-001.complete.md).
- Branch: feature/BL-0010-Themis-Policy-Repository-Framework.
- HEAD: 2c9c4c1953566cf8bc166c9da1ac1f27493c9e74.
- Entry changes: concurrent Themis implementation paths, excluded from writes.
- Review locator: 1.1.35/001, provisional. Preparation allocates no release.
