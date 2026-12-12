Task-Issued-At: UNRESOLVED

Event source: Instruction-entry timestamp unavailable; SA treatment required

# Codex Task — Themis Role Specialisation

Follow-up amendment within the existing HCRL 1.1.29/001 provenance boundary.
The attributable source is the Solution Architect decision supplied in the
operative user instruction below. The original instruction-entry timestamp is
unavailable.

## Objective

Incorporate the Solution Architect's final Role/Profile decisions into the two accepted Themis DRPs and the pending Continuum candidate **HCRL 1.1.29/001**.

This is a targeted amendment, not a new architectural design exercise.

## Authoritative decisions

1. **Role is a specialisation of `AuthorisationProfile`.**
2. Every identity-based authorisation requires a Role.
3. An identity may be eligible for multiple Roles, but a Passport identifies exactly one active Role.
4. A Role may compose ordinary `AuthorisationProfile`s.
5. An `AuthorisationProfile` must not contain a Role.
6. Roles cannot contain other Roles.
7. Ordinary `AuthorisationProfile`s cannot be assigned directly to identities.
8. Themis governs Role eligibility and selection. External identity-provider claims do not independently grant Harmonia authority.

## Effective authorisation

The logical resolution path is:

`Identity → Selected Role → Composed AuthorisationProfiles → AuthorisationProfileItems → Adjudication`

The selected Role is the root of the effective authorisation composition.

Preserve the accepted complete-profile-item adjudication semantics. Do not introduce another Policy applicability or privilege-selection mechanism.

## Required changes

Update:

- `DRP-Authentication-Authorisation-Framework.Draft.000.010`
- `DRP-Themis-Policy-Encapsulation-and-Adjudication.Draft.000.009`
- The proposed Continuum changes and reconciliation evidence for HCRL `1.1.29/001`.

Remove the previously proposed separate `Role → AuthorisationProfile` association as an architectural requirement.

Retain historical traceability and preserve applicable existing element identities.

Record the effective Policy composition issue in **DR-6 as resolved by Solution Architect decision**.

Do not silently resolve the other outstanding DR-6 matters.

## Constraints

- Preserve the existing HCRL review boundary.
- Do not introduce another DRP or review cycle.
- Do not alter unrelated architecture.
- Do not change the roadmap or implement software.
- Revalidate the affected candidate and its evidence.
- Do not commit, push, merge or advance the accepted architecture baseline.

## Deliverables

Provide the amended files, a concise change summary and validation results.

Identify any genuine conflict introduced by Role specialisation rather than inventing additional mechanisms.
