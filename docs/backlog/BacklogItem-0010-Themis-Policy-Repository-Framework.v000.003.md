<!-- Copyright (c) 2026 Mark Hunter. SPDX-License-Identifier: GPL-3.0-or-later -->

# Backlog Item: BL-0010 — Themis Policy Repository Framework

**Backlog Item ID:** BL-0010  
**Backlog Item Revision:** 000.003  
**Standing:** Accepted for implementation by the Solution Architect on 2026-12-06T02:08:23.735Z; acceptance is recorded in [HCRL software-0.0.0/001 DR-2][software-hcrl]. The implementation candidate and software release remain pending separate review and acceptance.  
**Proposed increment:** `software-0.0.0` — Themis Foundation  
**Integrated target:** `Harmonia-Software-R0.5.0`  
**Accepted Architecture baseline:** [1.1.29][baseline]

## Overview

### High-Level Synopsis of Effort

Establish the generic Themis policy container, request adjudication and distributed
Policy Repository framework needed by subsequent foundations. BL-0011 supplies the
initial governed vocabulary and policy content. [BL-0011 candidate][bl0011]

### High-Level Synopsis of Activities

Deliver the governed request and local enforcement contracts, the authoritative
Central repository and its complete signed replicas, and essential bootstrap and
recovery. Verify them through a representative JVM host, a working shared PostgreSQL
HA pair and Themis-authorised Central/Satellite communication.

### High-Level Synopsis of Outcome

A representative governed operation can use a verified Identity and one selected
Role for local adjudication. Themis can establish, change, validate and recover
policy authority, and withhold operations whose required authority is unavailable.

### High-Level Synopsis of Acceptance Criteria

Demonstrate whole-item grants, policy denials, invalid or unavailable authority,
revision and revocation propagation, restricted bootstrap and recovery, and the
separate evidence and permission gates for normal operation.

## Context

Revision 000.001 described mnemonic/mask mappings, client-to-Policy applicability
and a universal Client Policy Filter. This candidate replaces that proposed contract
with the selected-Role model and preserves host-owned enforcement. It covers the
generic policy encapsulation and repository lifecycle together under BL-0010.
BL-0011 remains responsible for release-specific content and dictionary correspondence.
[Revision 000.001][prior] · [BL-0011 candidate][bl0011]

The exact amended Themis DRPs and HCRL 1.1.29/001 supply the accepted design
direction, including Passport lifecycle ownership and the separate authentication
boundary. Architecture 1.1.29 is the accepted baseline. HCRL 1.1.29/001 is
registered complete: DR-1 and DR-2 are ACCEPTED, and DR-6 is ACCEPTED WITH
QUALIFICATIONS. DR-1/DR-2 record the accepted Passport/PEP correspondence,
direct repository persistence and bounded journal treatment. DR-6 resolves Role
composition, Bootstrap Role and Passport lifecycle while carrying IU fact and
vocabulary correspondence, control-recovery evidence and cross-language obligations
to their owners. This revision is submitted for separate Solution Architect
acceptance; it does not itself authorise implementation. The scope, activities and
acceptance criteria are unchanged in substance. [Framework][framework] ·
[Policy][policy] · [HCRL DR-1, DR-2 and DR-6][hcrl] · [Review proposal][review]

Revision 000.003 applies administrative corrections to revision 000.002: it aligns
the stated baseline and accepted HCRL status, and updates the companion backlog
reference. Review the pending software HCRL and roadmap entry for this increment.
[Software HCRL][software-hcrl] · [Software delivery roadmap][roadmap]

## Associated Requirements

- Preserve AX-04/05/06 and AX-10 through Themis-owned policy semantics, authoritative
  revisions and reconstructable replicas, with explicit loss and recovery behaviour.
  Direct Themis persistence on the shared pair is accepted in HCRL 1.1.29/001
  DR-2. [Axioms][axioms] · [Themis component element][themis] · [HCRL DR-2][distributed]
- Preserve AX-07 and distributed Themis-governed enforcement. Existing Passport
  Availability and Operational Passport Currency apply with the correspondence
  raised in HCRL DR-1 and DR-6. Mandatory Kleio capture continues in normal operation.
  [Passport Availability][passport] · [Distributed Enforcement][pep] · [Passport Currency][currency] · [Audit unavailability][audit]
- Preserve AX-14/15/17 through distinct decision and failure outcomes, explicit
  reconciliation of uncertain commits and referral of unresolved authority to the
  Solution Architect. [Axioms][axioms] · [HCRL DR-6][qualified]

## Expected / Associated Activity

### Policy authority and adjudication

- Integrate separately provided authentication through standards-based OIDC/OAuth.
  Use Keycloak with PostgreSQL as the default development, test and POC provider
  through the provider-independent contract. The production provider remains
  uncommitted. A future `Themis.Identity` facade is outside this increment.
  [Framework §2][framework] · [HCRL DR-6][qualified]
- A `Role` specialises `AuthorisationProfile` and roots effective composition.
  Every identity-based authorisation requires a Role. A Passport identifies the
  verified Identity and exactly one selected, eligible Role with verifiable scope,
  provenance and validity. It carries neither a separate ordinary profile association
  nor flattened grants. A Role or ordinary profile may compose ordinary profiles.
  No composition may contain a Role, and ordinary profiles cannot be directly
  assigned to identities. Central verifies trusted identity evidence before issuing
  a Passport and owns authoritative Role eligibility and selection, Passport
  issuance and renewal, and validity and revocation state. External claims convey
  no independent Harmonia authority. Preserve G01 identity-only processing handoff.
  [Framework §§2–5.1 and 7][framework] · [HCRL DR-6][qualified]
- Policy governs named definitions. The selected Role supplies the complete
  profile items through its verified composition. An item requires one complete
  matching concern and one complete matching privilege. Information, function,
  temporal and location envelope dimensions combine by AND. Information/function
  alternatives combine by OR. Every concrete, version-qualified security requirement
  must match a supported `TopicMask` within that same concern. OR applies across
  complete additive items. Every item in a non-empty request must independently
  receive `PERMIT`. Prevent partial matches across concerns or items from becoming
  grants. [Framework §§3–4][framework] · [Policy §§3–3.4][policy]
- Execute additive granting with explicit universal temporal/location bounds and
  enforce expiry and freshness using trusted current time. Reject unsupported
  scoped blocking in the selected composition, including nested items alongside an
  otherwise sufficient grant. Missing, malformed, empty or unsupported authored
  envelope values cannot silently become universal. Contextual Client Policy
  Filtering, non-universal temporal/location predicates and graph authorisation
  remain R3 work. [Framework §§4 and 8][framework] · [Policy §§3.1 and 3.4][policy]

### Governed requests and enforcement

- Validate the six request facts `targetIUConcept`, `dataSecurityRequirements`,
  `targetIU`, `requestedFunction`, `associatedInstant` and `associatedLocation`.
  Support direct construction and the same validation and adjudication path for
  generated `AuthorisationDictionary` requests. Governed facts carry concrete
  `Topic`s where applicable. Keep `ACCESS`, `CHANGE` and `FORWARD` distinct from
  CRUD or transport operation names. BL-0011 provides the release's governed
  definitions and generated dictionary. [Framework §§3A–4][framework] · [BL-0011 candidate][bl0011]
- Bind applicable security requirements to the actual IU and exact referenced
  revision through trusted enforcement. A caller-supplied reference or a generated
  request supplies no evidence of read authority. Metadata verification is part of
  enforcement and needs no prior ordinary READ grant. Verified empty metadata adds
  no IU-specific requirement. Missing, downgraded, mismatched or unverifiable
  metadata withholds authority. Preserve Themis-Krites adjudication of additions,
  reductions and replacements. A controlled exact-revision fixture can demonstrate
  the generic contract pending the real consumer binding. [Framework §§3A.2–3A.3][framework] · [IU acceptance and qualifications][iu]
- A JVM-local Themis.Satellite/Agent verifies Passport authority and currency,
  resolves the selected Role, applies known invalidity and revocation, and
  provides Themis-owned local PDP adjudication.
  The host registers known authorisation contexts at startup and enforces operation
  outcomes at its owned boundaries. Framework checkpoints and developer checks
  cover the actual operation and its facts, with placement and completeness
  demonstrated through code review for the representative path. Registration
  establishes the question and supplies no privilege. [Framework §§6–7][framework] · [Distributed Enforcement][pep]

### Repository, bootstrap and recovery

- Themis.Central owns governed policy administration, API-based initial loading
  and migration, and authoritative revisions on the Harmonia-core PostgreSQL HA
  pair. Active/active Central instances retain individual identities. PostgreSQL
  establishes coherent commit outcomes. Reconcile an uncertain result against
  authoritative state before publishing a revision. Sign complete snapshots bound
  to content and revision under the deployment-managed logical Themis signing
  identity. The framework has no dependency on Mneme/Mnemosyne for its repository.
  [Framework §§6 and 9][framework] · [HCRL DR-2][distributed]
- Use the established native JGroups authentication and encryption, plus Themis
  operation-level authorisation for registration, heartbeats, polling and retrieval.
  Each Satellite activates a complete verified current snapshot atomically before
  initial or restarted normal use. Local adjudication needs no per-request Central
  round trip. Disconnected use for an already operational Satellite is bounded by
  the configured timeout from the last valid authorised heartbeat and by continued
  authority validity. Known required revision, failed required verification or known
  revocation blocks affected authority immediately. Re-establishment requires
  verification of current repository and applicable authority. Central communicates
  Passport validity and revocation changes even when ordinary policy definitions
  stay the same. A signed policy snapshot alone cannot establish current Passport
  authority. Ordinary decisions use established authority locally.
  [Framework §§5–6.1][framework]
- Verify the deployment Identity and its eligibility for the immutable Bootstrap
  Role independently of PostgreSQL, Kleio and other Harmonia services. Protected
  deployment material supplies scoped credentials, signing and verification trust.
  The Role follows ordinary composition and complete-item semantics, with privileges
  limited to essential bootstrap and recovery. Themis disables this authority in
  normal `OPERATIONAL` use. A committed API load on the HA pair establishes the
  operational repository. [Framework §§9.1–9.2][framework] · [HCRL DR-6][qualified]
- Keep a protected durable Themis journal for essential bootstrap and recovery
  occurrences, independent of PostgreSQL and Kleio. Preserve stable occurrence
  identity, original time, attributable actor and context, and outcome for later
  Kleio validation and reconciliation. Normal operations requiring mandatory
  capture remain subject to confirmed authoritative Kleio durability. Themis owns
  local withholding and repository readiness. Kybernetes owns global hold/halt
  distribution, automatic clearance and processing permission. [Framework §§9.1–9.3][framework] · [Kleio §5.1][kleio] · [Kybernetes §3.1][kybernetes]

### Foundation delivery boundary

Use representative infrastructure requests, governed content from BL-0011 and
controlled fixtures for downstream dependencies as agreed at review. Fixtures
can demonstrate contract behaviour. Live consumer enforcement, authoritative Kleio
import and integrated Kybernetes hold, halt and rejoin require evidence in their
own increments. Keep essential source-local diagnostics available independently of
Logging under an established Themis-governed context. Defer Iris administration,
selective replication, permission precomputation, cross-release dictionary
negotiation and production-scale tuning. Junie selects
internal design, concurrency, schema and algorithms under the Implementation Guide.
[Framework §9.3][framework] · [Review proposal][review] · [Implementation Guide][guide]

## Expected Outcomes

Themis-owned contracts for creating and validating policy content, authorising
requests locally, establishing current repository authority and recovering it safely.
The representative foundation path produces correlated decision, revision and
occurrence evidence without exposing credentials or PHI. A separately authorised
assignment establishes source, deployment and review details and records the
required component, solution-wide and architecture conformance results.
[Software Development Praxis][praxis]

## Acceptance Criteria

| Criterion | Observable result | Verification / expected evidence |
| --- | --- | --- |
| AC-1 | Trusted standards-based authentication enables Central to issue a Passport for one eligible selected Role. The Satellite verifies that authority and can grant through its composed ordinary profiles. | Demonstrate OIDC/OAuth authentication through the default development/test provider, subsequent Central issuance and a nested grant. Verify no issuance for untrusted assertions, unavailable required identity evidence, claims alone or absent/multiple/ineligible selected Roles. Reject direct profile assignment, contained Roles and invalid composition. Confirm provider-independent integration and record the effective revision and selected Role without credentials. |
| AC-2 | Complete additive items grant according to the defined AND/OR rules. A valid, supported evaluation without a complete grant returns `DENY`. | Exercise complete and split matches, partial label coverage across concerns, a mixed-outcome grouped request, an empty request, malformed envelopes and nested unsupported blocking alongside a sufficient grant. Check that each non-permit prevents the operation. |
| AC-3 | Direct and dictionary-built requests undergo identical protected-fact checks. Use the verified labels on the exact referenced IU revision. | Using controlled facts, demonstrate a valid empty requirement set and complete version-aware coverage. Reject newer-revision substitution, spoofed or missing labels and unverifiable state. Show an added requirement cannot broaden access and record the separate Krites change boundary. |
| AC-4 | A registered local check gates the host operation, and a policy `DENY` is distinguishable from invalid/unsupported input or policy and unavailable authority. | Show successful operation, denied operation, an unregistered check and loss of required authority. Confirm the host action is withheld for every non-permit and record the reason. Review the actual check placement and request completeness. |
| AC-5 | An authorised API load or update establishes a coherent authoritative revision on the shared HA pair. Only a confirmed revision is available as a signed full snapshot. | Exercise live active/active Central with authorised and unauthorised operations, a competing update, lost/uncertain commit response and loss of one database member. Verify coherent revisions, reconciliation before publication and separately attributable Central identities. Confirm direct SQL and local files are outside the supported policy loading path. |
| AC-6 | A Satellite starts and restarts only after authorised registration and atomic activation of a verified current full repository. Local decisions use the effective revision. | Demonstrate no Central call per decision, no cached startup, tamper or wrong signing trust, native transport membership without operation authority, and a known newer revision that blocks use before full activation. Show that an obsolete signed revision or heartbeat alone cannot restore authority and exercise deployment-managed signing trust rotation. |
| AC-7 | Central renews Passports only with current required authority. Expiry, Role change, eligibility withdrawal and known revocation prevent affected grants. Established disconnected authority ends by the heartbeat timeout. | Demonstrate renewal and expiry, irrevocable termination on Role change, revocation on eligibility withdrawal, and immediate rejection of a retained revoked Passport with unchanged policy definitions. Verify local decisions using current authority and fail-closed outcomes for unavailable identity or revocation authority. Exercise Satellite revocation, bounded disconnection, invalid heartbeats, timeout and verified rejoin. Show a still-valid Passport sees changed definitions without reissue. |
| AC-8 | Only an eligible deployment Identity can exercise restricted Bootstrap Role privileges. Normal `OPERATIONAL` authorisation excludes that Role. | Exercise essential bootstrap and recovery with PostgreSQL, Kleio and later infrastructure unavailable. Reject wrong identity, out-of-scope privilege and retained bootstrap credentials in normal operation. Show no normal repository authority before a confirmed governed API load. |
| AC-9 | Recovery preserves durable occurrence evidence and withholds normal processing until authority and applicable processing permission and audit prerequisites are established. | Recover journal occurrences after restart and verify their original identity, time, actor/context and outcome. Exercise failed evidence capture, a bad Satellite replica, confirmed repository corruption, loss of both database instances and verified restoration. Demonstrate Themis withholding/readiness and control handoff under the agreed foundation boundary. Prove the journal or a receipt cannot satisfy mandatory normal audit. Integrated halt clearance and authoritative AuditEvent import require later evidence. |

[Dependency and acceptance-criteria reconciliation][review]

[baseline]: ../../architecture-release.json
[prior]: BacklogItem-0010-Themis-Policy-Repository-Framework.v000.001.md
[bl0011]: BacklogItem-0011-Themis-Policy-Vocabulary.v000.003.md
[review]: ../implementation/harmonia-themis-foundation-roadmap-proposal.md
[framework]: ../../enterprise-architecture/design/evidence/1.1.29/001/after/passport-lifecycle/amended-drps/DRP-Authentication-Authorisation-Framework.Draft.000.010.md
[policy]: ../../enterprise-architecture/design/evidence/1.1.29/001/after/passport-lifecycle/amended-drps/DRP-Themis-Policy-Encapsulation-and-Adjudication.Draft.000.009.md
[hcrl]: ../../enterprise-architecture/design/register/1.1.29/hcrl-1.1.29-001.complete.md
[distributed]: ../../enterprise-architecture/design/register/1.1.29/hcrl-1.1.29-001.complete.md#dr-2
[qualified]: ../../enterprise-architecture/design/register/1.1.29/hcrl-1.1.29-001.complete.md#dr-6
[axioms]: ../../enterprise-architecture/governance/architectural-axioms.md
[themis]: ../../enterprise-architecture/continuum/application/application-component/899d34ec491948b68aad09e507dea6d1.md#accepted-information-unit-framework-incorporation--1122
[passport]: ../../enterprise-architecture/continuum/motivation/principle/architectural-axiom/284b53f4a3c54acdba9e707124e997b8.md#architectural-content
[pep]: ../../enterprise-architecture/continuum/motivation/principle/architectural-axiom/172720628fa540928e34b52562c7067f.md#architectural-content
[currency]: ../../enterprise-architecture/continuum/strategy/capability/e01dc2cb39e94febac2f525ab54aca18.md#architectural-content
[audit]: ../../enterprise-architecture/continuum/motivation/constraint/6c5d5f1d872642f2b7770248d4e1e1f4.md#architectural-content
[iu]: ../../enterprise-architecture/design/register/software-0.1.0/hcrl-software-0.1.0-011.complete.md#qualifications
[kleio]: ../../enterprise-architecture/design/evidence/1.1.29/001/before/accepted-inputs/DRP-Kleio-Audit-Agent-and-Satellite.Draft.000.003.md#51-themis-bootstrap-and-recovery-occurrences
[kybernetes]: ../../enterprise-architecture/design/evidence/1.1.29/001/before/accepted-inputs/DRP-Kybernetes-Reference-Architecture.Draft.000.007.md#31-foundational-integrity-failure-and-system-halt
[guide]: ../implementation/Harmonia-Implementation-Guide-Philosophy.md
[software-hcrl]: ../../enterprise-architecture/design/review/software-0.0.0/hcrl-software-0.0.0-001.pending.md
[roadmap]: ../implementation/harmonia-software-delivery-roadmap.md#roadmap
[praxis]: ../../enterprise-architecture/governance/software-development-praxis.md#6-solution-wide-candidate-submission-and-evidence
