Task-Issued-At: UNRESOLVED

Event source: Instruction-entry timestamp unavailable; SA treatment required

# Codex Task — Themis Bootstrap Role

Follow-up amendment within the existing HCRL 1.1.29/001 evidence boundary.
The operative user instruction supplies the Solution Architect decision. The
original instruction-entry timestamp is unavailable.

## Objective

Incorporate the Solution Architect's accepted bootstrap Role decision into the two Themis DRPs and the pending Continuum candidate **HCRL 1.1.29/001**.

## Architectural decision

The immutable Themis bootstrap policy defines:

1. A restricted **Bootstrap Role**, specialising `AuthorisationProfile`.
2. The deployment identities eligible to assume that Role.
3. Only the privileges necessary for essential bootstrap and recovery.
4. Identity and Role verification independent of PostgreSQL, Kleio and other Harmonia services.

The Bootstrap Role follows the established Role/Profile composition and adjudication semantics.

**Bootstrap authority must be unavailable during normal `OPERATIONAL` operation**, even when valid bootstrap credentials remain present.

The immutable bootstrap policy is not an alternative operational Policy Repository.

## Required changes

Update:

- `DRP-Authentication-Authorisation-Framework.Draft.000.010.md`
- `DRP-Themis-Policy-Encapsulation-and-Adjudication.Draft.000.009.md`
- The pending Continuum candidate and reconciliation evidence for HCRL `1.1.29/001`.

Record the bootstrap Role question in **DR-6 as resolved by Solution Architect decision**.

Preserve all other outstanding qualifications.

## Constraints

- Make only the necessary architectural corrections.
- Preserve existing element identities and relationships.
- Do not introduce another authorisation model or bootstrap service.
- Do not change the delivery roadmap.
- Do not implement software.
- Revalidate the affected candidate and evidence.
- **Do not commit, push, merge or advance the accepted baseline.**

## Deliverables

Provide the revised files, change summary, validation evidence and any genuine remaining conflicts.

Stop at the existing Solution Architect review boundary.
