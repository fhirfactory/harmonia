Task-Issued-At: 2026-12-07T00:08:08.999Z

Event source: Codex session 01a24d7e-6b17-7b02-ba67-f4b71121f499, system-stamped user instruction entering the interaction, rollout line 1414.

<!-- Copyright (c) 2026 Mark Hunter. SPDX-License-Identifier: GPL-3.0-or-later -->

# Architecture Completion Plan reconciliation task

The following is the operative Solution Architect instruction.

# Harmonia — Legacy RAD Retirement
## Architecture Completion Plan Reconciliation

### Goal

Resolve the remaining authoritative status of:

`docs/markdown/architecture-completion-plan.md`

as part of the controlled retirement of the historical RAD repository.

### Expected Outcome

The Architecture Completion Plan no longer serves as an independent source of current architectural or programme authority.

Any enduring obligations are preserved within the appropriate maintained Architecture Continuum or governance documentation.

Historical plans, completed activities, obsolete assumptions and superseded instructions retain their historical standing without being promoted into current authority.

### Context

- Accepted Architecture baseline: `1.1.30`.
- The Architecture Continuum is the canonical architecture.
- The legacy RAD documentation inventory identifies the Architecture Completion Plan as one of four remaining authoritative documents.
- Architecture `1.1.30/001` explicitly deferred disposition of this plan.
- `AGENTS.md` currently references the plan, including its context-loading guidance.

Consult the existing migration evidence, accepted HCRLs and current repository governance.

### Constraints

1. Preserve accepted architectural decisions and canonical identities.
2. Do not reopen completed architectural reconciliations.
3. Do not automatically promote historical programme instructions into current governance.
4. Do not create duplicate authority.
5. Distinguish continuing architectural obligations from obsolete programme planning.
6. Preserve historical traceability.
7. Do not modify unrelated legacy RAD documents.
8. Follow established Architecture Continuum change governance.

### Authorised Activity / Scope

1. Examine the Architecture Completion Plan against the current authoritative architecture and governance.
2. Identify provisions that remain operative, have established successors, are superseded, or are purely historical.
3. Reconcile remaining operative provisions into their appropriate maintained locations, preserving their intended scope.
4. Update current references, including `AGENTS.md`, where the reconciliation establishes an appropriate replacement.
5. Retain historical references where they serve provenance rather than current authority.
6. Produce the necessary governed change and supporting evidence.

Do not delete or relocate the original Architecture Completion Plan during this increment.

### Report

Provide:

- The disposition of each operative provision.
- Existing or newly established authoritative successors.
- Changes to current governance and navigation.
- Any unresolved architectural or governance conflicts requiring Solution Architect disposition.
- Validation results demonstrating that no operative authority has been lost or duplicated.

Use the established evidence locations under:

`enterprise-architecture/design/evidence/<version>/<iteration>/`

Do not commit or push without explicit authorisation.

**Completion criterion:** The Architecture Completion Plan can be treated solely as historical RAD material, with its enduring obligations preserved elsewhere and its live dependencies reconciled.

## Originating state

- Accepted Architecture: 1.1.30.
- Branch: feature/BL-0010-Themis-Policy-Repository-Framework.
- HEAD: f2e5173308fe14cb9859118e208df5d180ab0667.
- Legacy source: [Architecture Completion Plan](../../../../../../../docs/markdown/architecture-completion-plan.md), SHA-256 `dbdeafec13c1b8f10c5eaa46943a8bb7b6e5761d60024df854f5a3ba61c3a73a` at entry.
- Review locator: 1.1.31/001, the prospective patch and first iteration. The locator reserves no release and confers no acceptance.
