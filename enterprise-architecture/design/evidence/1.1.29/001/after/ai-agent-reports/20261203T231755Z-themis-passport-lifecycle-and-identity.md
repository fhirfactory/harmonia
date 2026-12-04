Report-Produced-At: 2026-12-03T23:17:55.958666Z

Event source: architecture_review_evidence.emit_record system UTC clock immediately after completed initial Report emission; field/filename synchronization is provenance maintenance.

# Themis Passport lifecycle and identity reconciliation

Incorporated the supplied Solution Architect decisions in the two Themis DRPs,
the pending Continuum candidate for HCRL 1.1.29/001, both existing backlog
candidates at revision 000.002, and the dependency and acceptance wording of the
Themis Foundation roadmap proposal. The preceding Bootstrap Role candidate and
the two original backlog revisions remain independently identifiable.
[Operative Task](../../before/ai-agent-tasks/unresolved-themis-passport-lifecycle-and-identity.md) ·
[Pending HCRL DR-6](../../../../../review/1.1.29/hcrl-1.1.29-001.pending.md#dr-6)

## Reconciliation

Authentication remains externally provided over standards-based OIDC/OAuth.
Keycloak with PostgreSQL is the development, test and POC default. Harmonia
uses the provider-independent integration, and the production provider remains
uncommitted. A future Themis.Identity facade is outside software-0.0.0.
[Framework Draft.000.010](../passport-lifecycle/amended-drps/DRP-Authentication-Authorisation-Framework.Draft.000.010.md) ·
[Policy Draft.000.009](../passport-lifecycle/amended-drps/DRP-Themis-Policy-Encapsulation-and-Adjudication.Draft.000.009.md)

Central verifies trusted identity evidence and owns Role eligibility and selection
and Passport issuance, renewal, validity and revocation. A Passport carries one
selected eligible Role, which roots the effective profile composition. Role
change irreversibly terminates the prior Passport, and eligibility withdrawal
revokes affected Passports. Satellite verifies the currency of this authority,
uses the signed full repository for local adjudication, and applies known
revocation immediately. Passport validity and revocation changes must reach
Satellites with unchanged policy definitions. Established authority may continue
within the heartbeat limit. Missing required authority withholds the affected
operation, preserving the distinction from a policy denial. The host enforces
the result. Propagation and verification mechanisms remain engineering choices.
[Pending HCRL DR-2](../../../../../review/1.1.29/hcrl-1.1.29-001.pending.md#dr-2)

AX-04, AX-06 and AX-07 support the external authentication and intrinsic
Themis enforcement boundaries. AX-10, AX-14 and AX-15 support bounded
distributed use and distinct stale, unavailable and policy-denial outcomes.
AX-17 keeps the accepted design decision separate from approval of its
Continuum incorporation. The previous Bootstrap Role and journal semantics
are preserved by the DRP comparison.
[Architectural axioms](../../../../../../governance/architectural-axioms.md)

BL-0010 AC-1 and AC-7 now call for observable authentication-to-issuance,
untrusted or unavailable identity evidence, single eligible Role, renewal and
expiry, irrevocable replacement or revocation, retained-Passport replay,
verified local adjudication and unavailable revocation authority outcomes.
BL-0011 uses BL-0010's identity and Passport path for its examples. The proposal
removes Passport ownership and identity-provider selection as blocking questions
and retains the existing delivery ordering.
[BL-0010](../../../../../../../docs/backlog/BacklogItem-0010-Themis-Policy-Repository-Framework.v000.002.md) ·
[BL-0011](../../../../../../../docs/backlog/BacklogItem-0011-Themis-Policy-Vocabulary.v000.002.md) ·
[Roadmap proposal](../../../../../../../docs/implementation/harmonia-themis-foundation-roadmap-proposal.md)

## Verification

- **PASS** — The cumulative patch reconstructs the candidate byte for byte from
  Architecture 1.1.26 at Git dc30cfbc. Three existing elements changed relative
  to the Bootstrap Role candidate, with 28 cumulative element changes.
  Canonical and Exchange identities and the 9,427 relationships are preserved.
  All other Exchange sections, including Views and organisation, are byte-identical.
- **PASS** — Canonical validation of 6,563 elements, manifest, Exchange XSD and
  references, local Continuum links, and reproducible HTML reader and narrative
  generation. Reader and narrative outputs were checked in temporary storage.
- **PASS** — Both amended DRP copies and their recorded hashes agree. Planning
  structure, 14 criteria, 58 local references, 29 anchors and all 29 existing
  roadmap rows were verified. The 27 focused architecture evidence and release
  tooling tests passed.
- **UNRESOLVED** — The bounded Maven ArchUnit invocation returned exit 0 with
  zero tests. The module contains no test sources in this checkout. A source
  state containing the suite or explicit Solution Architect disposition is
  still required for that verification obligation.
- **UNRESOLVED** — The iteration evidence checker identifies the unavailable
  instruction-entry events and filename prefixes. Actual Archi transport
  remains an outstanding review checkpoint. The acceptance criteria describe
  future implementation evidence.

[Candidate patch](../passport-lifecycle/infrastructure-continuum.proposed.patch) ·
[Exchange candidate](../passport-lifecycle/Harmonia-Architecture.candidate.xml.gz) ·
[Element correspondence](../passport-lifecycle/element-reconciliation.json) ·
[Validation results](../passport-lifecycle/validation-results.json)

## Resulting review state

DR-6 records Passport lifecycle and identity as resolved design decisions. The
integrated candidate remains pending and unallocated in HCRL 1.1.29/001.
The accepted preconstructed-Passport principle and associated PEP
representations await the pending review treatment, along with the existing
PRP and AX-07 recovery-journal correspondence. IU compatibility and trusted
boundary facts, Kybernetes recovery evidence and the first operational
foundation boundary with live control and mandatory audit remain open.
This amendment identified no additional architectural decision required for
Passport ownership or identity-provider selection.
[HCRL DR-1, DR-2, DR-6 and DR-7](../../../../../review/1.1.29/hcrl-1.1.29-001.pending.md)

Architecture 1.1.26 remains the accepted baseline. The tracked working tree
matches HEAD 32e4acc3, including the live Continuum, release identity and
accepted roadmap. The retained candidate, planning and evidence files are
workspace artefacts ready for Solution Architect review.
