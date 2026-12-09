Report-Produced-At: 2026-12-03T22:45:40.221648Z

Event source: architecture_review_evidence.emit_record system UTC clock immediately after completed initial Report emission; field/filename synchronization is provenance maintenance.

# Themis Role specialisation amendment

The Solution Architect's follow-up was applied within pending HCRL 1.1.29/001.
The two accepted Themis DRPs retain their assigned filenames and revision
identifiers. Their pre-amendment bytes remain in the original accepted-input
evidence. The amended copies and derived candidate have distinct evidence
paths. [Operative Task](../../before/ai-agent-tasks/unresolved-themis-role-specialisation.md)
· [HCRL 1.1.29/001](../../../../../review/1.1.29/hcrl-1.1.29-001.pending.md)

## Result

Every identity-based authorisation requires a Role. Themis governs eligibility
and selection. A Passport identifies the verified Identity and one active
Role. An identity may be eligible for multiple Roles. Identity-provider
claims alone convey no Harmonia authority. A Role specialises
AuthorisationProfile and may compose ordinary profiles. Roles cannot be
contained in Roles or ordinary profiles. Ordinary profiles cannot be assigned
directly to identities.

The selected Role is the effective composition root. Themis resolves from it
through composed profiles to complete items and then adjudicates. The separate
Role-to-profile assignment and Passport profile reference are retired. Policy
governs named definitions. Its governance supplies no separate applicability
or privilege-selection step. Complete-item OR and grouped-request AND semantics
continue. DR-6 records effective Policy composition as resolved by Solution
Architect decision. [Framework amendment](../role-specialisation/amended-drps/DRP-Authentication-Authorisation-Framework.Draft.000.010.md)
· [Policy amendment](../role-specialisation/amended-drps/DRP-Themis-Policy-Encapsulation-and-Adjudication.Draft.000.009.md)
· [DR-6](../../../../../review/1.1.29/hcrl-1.1.29-001.pending.md#dr-6)

The amendment touches seven elements already changed in the initial candidate.
The governed AuthorisationRole identity and the Passport Availability Principle
retain their canonical and Exchange identities. The remaining 21 changed
elements of the initial candidate retain their existing candidate bytes.
The Markdown describes the conceptual specialisation at the retained
AuthorisationRole and Themis elements. [Amended patch](../role-specialisation/infrastructure-continuum.proposed.patch)
· [Element correspondence](../role-specialisation/element-reconciliation.json)
· [Pre-amendment patch](../infrastructure-continuum.proposed.patch)

## Remaining conflict and review boundary

The existing immutable bootstrap policy must authorise essential operations
before the operational repository is available. Where this authorisation is
identity-based, the new rule requires a Role. The approved inputs do not
establish how that Role authority is verified before the repository is available.
DR-6 records the conflict for disposition. Existing Passport issuance, renewal,
eligibility and revocation evidence, IU compatibility and trusted facts, and
Kybernetes control recovery questions keep their prior standing.
[DR-6](../../../../../review/1.1.29/hcrl-1.1.29-001.pending.md#dr-6)

The cumulative patch remains based on accepted Architecture 1.1.26, Git
`dc30cfbc`. Application still requires review against the eventual accepted
predecessor. The live Continuum, release, roadmap and HEAD remain unchanged.
The amended candidate awaits Solution Architect review in the same iteration.

## Verification

- **PASS** — The cumulative patch reconstructed the verified Markdown tree.
  Seven existing element bodies changed relative to the prior candidate. The
  Exchange comparison preserved all identities, organisations, relationships,
  Views and other non-element sections.
- **PASS** — Canonical validation, manifest, local links, Exchange XSD and
  references, HTML reader and narrative RAD reproduction checks. The DRP
  checks verified removal of the separate association and preservation of
  the request model and other targeted contracts.
- **PASS** — 27 focused governance tooling tests.
- **UNRESOLVED** — Maven found zero ArchUnit tests in the current checkout.
  Task issuance timestamps remain unavailable. The Exchange file retains
  candidate standing. No actual Archi transport was exercised.

[Exchange candidate](../role-specialisation/Harmonia-Architecture.candidate.xml.gz)
· [Validation results](../role-specialisation/validation-results.json)
