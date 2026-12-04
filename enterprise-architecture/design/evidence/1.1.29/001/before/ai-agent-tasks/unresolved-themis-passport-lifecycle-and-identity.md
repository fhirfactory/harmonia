Task-Issued-At: UNRESOLVED

Event source: Instruction-entry timestamp unavailable; SA treatment required

# Codex Task — Themis Passport Lifecycle and Identity

## Objective

Incorporate the Solution Architect's accepted Passport lifecycle and identity-provider decisions into the existing Themis architecture and `software-0.0.0` planning artefacts.

This is a targeted reconciliation, not a new architectural design exercise.

## Accepted architectural decisions

### 1. Identity authentication

- Authentication is a separately provided capability.
- **Keycloak + PostgreSQL** is the default FOSS identity provider for development, testing and POC environments.
- Integration uses standards-based OIDC/OAuth.
- Harmonia must not acquire Keycloak-specific architectural dependencies.
- The production identity provider remains uncommitted.
- `Themis.Identity` may eventually provide a facade over external identity services, but is **not required for `software-0.0.0`**.

### 2. Passport lifecycle

**Themis.Central owns:**
- Passport issuance and renewal.
- Passport revocation.
- Authoritative Role eligibility and selection.
- Verification of trusted identity evidence before issuing a Passport.
- Authoritative Passport validity and revocation state.

**Themis.Satellite owns:**
- Local PDP adjudication.
- Verification of Passport authority and currency.
- Resolution of the selected Role and its composed profiles.
- Application of known revocations and authority-invalidity conditions.

The component hosting the Satellite remains responsible for enforcing decisions at its operational boundary.

### 3. Role and Passport invariants

- Every identity-based authorisation requires a Role.
- `Role` specialises `AuthorisationProfile`.
- A Passport identifies exactly one selected Role.
- Role changes terminate the previous Passport irrevocably.
- Withdrawal of Role eligibility revokes affected Passports.
- External identity-provider claims never independently confer Harmonia authorisation.
- The selected Role determines the effective profile-item composition.

### 4. Distributed authority

Preserve the existing signed full-repository replication and heartbeat contracts.

Passport revocation and validity changes must be communicated to Satellites without relying solely on ordinary policy-definition changes.

A known revocation must prevent further grants immediately. Disconnected authority remains bounded by the established heartbeat timeout.

Do not introduce a Central round-trip for every ordinary authorisation decision.

## Required reconciliation

Update the applicable content of:

1. Authentication and Authorisation Framework — Draft.000.010.
2. Themis Policy Encapsulation and Adjudication — Draft.000.009.
3. BL-0010 — Themis Policy Repository Framework, v000.002.
4. BL-0011 — Themis Policy Vocabulary, v000.002, only where identity assumptions require correction.
5. Pending Continuum candidate — HCRL 1.1.29/001.
6. Themis Foundation roadmap proposal, only where dependency or acceptance wording requires correction.

Preserve existing document identities and review boundaries.

## Acceptance expectations

The reconciled contracts must support observable evidence of:

- Successful authentication-to-Passport issuance.
- Rejection of untrusted identity assertions.
- Selection of exactly one eligible Role.
- Passport renewal and expiry.
- Revocation following Role change or eligibility withdrawal.
- Rejection of a retained revoked Passport.
- Satellite verification using established current authority.
- Fail-closed behaviour when necessary identity or revocation authority is unavailable.

The precise propagation and validity mechanisms remain engineering choices provided they satisfy the accepted distributed authority contracts.

Do not introduce unrelated identity-management functionality.

## Constraints

- Preserve Architecture 1.1.26 as the currently accepted baseline.
- Do not advance HCRL 1.1.29/001.
- Do not modify the accepted delivery roadmap.
- Do not introduce `Themis.Identity` as a required implementation component.
- Do not create new backlog items or implementation milestones.
- Do not implement software.
- Follow existing repository governance and traceability requirements.
- **Do not commit, push or merge.**

## Deliverables

Return the revised artefacts, a concise reconciliation summary, validation results and any genuine remaining architectural conflicts.

Stop at Solution Architect review.

---

This reconciliation follows the supplied Solution Architect decision in the
existing [pending HCRL 1.1.29/001](../../../../../review/1.1.29/hcrl-1.1.29-001.pending.md).
The exact preceding candidate is the [Bootstrap Role
patch](../../after/bootstrap-role/infrastructure-continuum.proposed.patch).
The instruction-entry event is unavailable in the agent interaction.
