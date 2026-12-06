<!-- Copyright (c) 2026 Mark Hunter. SPDX-License-Identifier: GPL-3.0-or-later -->

# Backlog Item: BL-0011 — Themis Policy Vocabulary

**Backlog Item ID:** BL-0011  
**Backlog Item Revision:** 000.003  
**Standing:** Accepted for implementation by the Solution Architect on 2026-12-06T02:08:23.735Z; acceptance is recorded in [HCRL software-0.0.0/001 DR-3][software-hcrl]. The implementation candidate and software release remain pending separate review and acceptance.  
**Proposed increment:** `software-0.0.0` — Themis Foundation  
**Integrated target:** `Harmonia-Software-R0.5.0`  
**Accepted Architecture baseline:** [1.1.29][baseline]

## Overview

### High-Level Synopsis of Effort

Supply the smallest initial governed policy and request vocabulary that exercises
the Themis foundation for subsequent infrastructure consumers. Include a bounded
FHIR R4-informed example using synthetic information. [BL-0010 candidate][bl0010]

### High-Level Synopsis of Activities

Specify release-attributable named policies, complete profile items, ordinary
profiles, Role compositions, and named request definitions. Establish how the
definitions produce the corresponding `AuthorisationDictionary` and which sources
supply trusted facts for each included request.

### High-Level Synopsis of Outcome

An initial governed content set can be loaded, resolved and adjudicated by the
generic BL-0010 framework. Developers can construct the same requests through
the release's generated dictionary or directly.

### High-Level Synopsis of Acceptance Criteria

Demonstrate definition-to-dictionary correspondence, governed loading and revision
change, positive and negative complete-item examples, and withholding when
identity, request or policy facts are invalid or unavailable.

## Context

Revision 000.001 modelled a Policy as a collection of mnemonics and applied
optional information masks with independent action masks. This candidate uses
Themis-governed named definitions, complete profile items and the selected Role
composition from the accepted design. BL-0011 supplies release-specific policy
and request definitions and the generated dictionary. BL-0010 supplies generic
validation, adjudication, the Policy Repository API and authoritative storage,
replication and recovery. The two items together exercise the policy content
through the centralised repository and the local Satellite.
[Revision 000.001][prior] · [Framework §§3–5 and 9.3][framework] · [BL-0010 candidate][bl0010]

The amended DRPs and HCRL 1.1.29/001 record the accepted design direction.
Architecture 1.1.29 is the accepted baseline, and HCRL 1.1.29/001 is registered
complete: DR-1 and DR-2 are ACCEPTED, and DR-6 is ACCEPTED WITH QUALIFICATIONS.
DR-6 resolves effective Role composition, the restricted Bootstrap Role and
Passport lifecycle. IU fact and vocabulary correspondence, control-recovery
evidence and cross-language obligations remain qualified for their owners. The
initial vocabulary and exact application scope remain subject to Solution
Architect acceptance before dependent implementation. The scope,
activities and acceptance criteria are unchanged in substance. [Framework][framework]
· [Policy][policy] · [HCRL DR-6][qualified] · [Review proposal][review]

Revision 000.003 applies administrative corrections to revision 000.002: it aligns
the stated baseline and accepted HCRL status, and updates the companion backlog
reference. Review the pending software HCRL and roadmap entry for this increment.
[Software HCRL][software-hcrl] · [Software delivery roadmap][roadmap]

## Associated Requirements

- AX-02 and AX-04 preserve Harmonia authority over policy meaning. FHIR R4 informs
  terminology and examples. Themis governs the actual meanings, mappings and
  applicability. [Axioms][axioms] · [Framework §3A.1][framework]
- AX-06/07/14 preserve explicit authority, intrinsic enforcement and distinctions
  among a name, a request fact, a policy condition and a grant. The selected Role
  is the authority root, and a `Role` is a specialisation of `AuthorisationProfile`.
  [Axioms][axioms] · [Distributed Enforcement][pep] · [HCRL DR-6][qualified]
- AX-17 and the accepted IU development qualifications govern unresolved metadata
  producer, migration and request-fact correspondence. Use concrete version-qualified
  requirement `Topic`s with governed policy-side `TopicMask`s. Themis-Krites retains
  authority over changes to security metadata. [IU acceptance qualifications][iu] · [Framework §§3A.2–3A.3 and 11][framework]

## Expected / Associated Activity

1. Specify the named definitions necessary for the representative foundation path.
   Include the minimal service cases for governed repository activity and Satellite
   registration, heartbeat, revision polling and retrieval, under the authority
   approved for those cases. Use the BL-0010 authentication and Passport path for
   example identities. Central verifies evidence from the separate provider and
   establishes Role eligibility and Passport authority. Policy content and generated
   helpers use that authority without assigning Roles from provider claims. Include
   the consumer-facing service requests needed to demonstrate the handoff to
   subsequent increments. The immutable
   Bootstrap Role definition and deployment eligibility sit within BL-0010's
   restricted bootstrap boundary. Operational vocabulary and the dictionary convey
   no bootstrap or issuance authority. [Framework §§6.1 and 9][framework]
2. Specify one bounded FHIR R4-informed protected-IU example with a concrete subject,
   requested function and version-qualified security requirements. Compare the
   relevant resource, interaction and security-label definitions with the proposed
   Harmonia meanings. Use synthetic identities and data, including an exact-revision
   fixture where live IU integration lies outside scope. Record any needed
   compartment, confidentiality or consent semantics as gaps if the selected case
   requires them, and keep comprehensive clinical vocabulary and FHIR Consent
   integration for separately governed delivery. [FHIR R4 Security][fhir-security] · [FHIR R4 REST][fhir-rest] · [FHIR R4 Security Labels][fhir-labels] · [Framework §3A.1][framework]
3. For each included case, trace the named policy definition and the complete
   concern/privilege item to the ordinary profiles and selected Role that use it.
   State the in-scope request facts, their trusted source, the requested-function
   Topic and approved `ACCESS`, `CHANGE` or `FORWARD` correspondence where applicable.
   Record exact code-system/code identity separately from human-readable terminology.
   Missing authority remains an open dependency. [Framework §§3–4 and 11][framework] · [HCRL DR-6][qualified]
4. Produce or verify the generated `AuthorisationDictionary` from the governed
   release definitions and trace the helper outputs to the corresponding named
   policy definitions. Helpers construct request items, including multi-item requests
   where needed. Direct construction remains supported through the same checks.
   Incompatible generated API use surfaces at build time, and runtime rejects
   invalid or unsupported requests. [Framework §3A.1][dictionary]

Use only supported additive R1/R2 adjudication with explicit universal temporal
and location bounds. Defer contextual Client Policy Filtering, non-universal
temporal/location and graph predicates, scoped blocking execution, and the R3
`InformationConcept` object. Consumer rollout, full administration and cross-release
negotiation are outside this increment. Junie chooses generator and build mechanics
under the Implementation Guide. [Policy §§3.1, 3.4 and 3.7][policy] · [Implementation Guide][guide]

## Expected Outcomes

- A reviewed initial policy/request vocabulary and generated dictionary, each
  attributable to the same proposed software release and governed definitions.
- Reproducible examples linking concrete facts, complete items, selected Roles,
  the effective policy revision and observed decision. Examples document deferred
  bindings and identify which fixtures establish contract evidence only.
- An initial content set usable by the generic framework without embedding
  release-specific names or clinical semantics in it. [BL-0010 candidate][bl0010]

## Acceptance Criteria

| Criterion | Observable result | Verification / expected evidence |
| --- | --- | --- |
| AC-1 | The scoped infrastructure and FHIR R4-informed examples have traceable names, meanings, exact Topic identities and versions, approved applicable intent correspondence, trusted fact sources and complete Role/profile/item mappings. | Review a content inventory and source correspondence. Identify governed authorities and any later consumer binding. Verify that FHIR terminology alone confers no Harmonia permission. |
| AC-2 | The dictionary and policy definitions correspond to the same release definitions. Generated and directly constructed equivalents have the same runtime decision. | Verify generated methods and request facts against the specified definitions. Demonstrate a build-time incompatible helper use and a runtime unsupported direct request. Include a grouped request and show its failed member prevents the whole operation. |
| AC-3 | The generic BL-0010 path loads, validates and resolves the initial content and serves it through a full verified snapshot. | Load through the governed API and exercise a representative infrastructure grant and targeted IU grant. Change one governed definition and correlate the changed result to the newly activated revision, with a still-valid Passport. Verify an unauthorised load cannot establish a revision. |
| AC-4 | Non-matching complete items produce `DENY`. Invalid or unavailable trust, metadata, or policy supplies no grant, with distinct evidence. | Exercise another eligible but unselected Role, a split concern/privilege example, a requirement-version mismatch, an untrusted or unavailable IU fact, an expired or known-revoked Passport and an obsolete repository revision. Trace the observed outcomes to BL-0010 AC-1–AC-7. |
| AC-5 | Operational content has no authority to expand the restricted Bootstrap Role or replace authoritative recovery/audit evidence. | Review the operational and bootstrap content boundary with BL-0010 AC-8 and AC-9. Identify which real consumer, Kleio and Kybernetes results belong to later increments. Use synthetic data in documentation and evidence. |

[Dependency and acceptance-criteria reconciliation][review]

[baseline]: ../../architecture-release.json
[prior]: BacklogItem-0011-Themis-Policy-Vocabulary.v000.001.md
[bl0010]: BacklogItem-0010-Themis-Policy-Repository-Framework.v000.003.md
[review]: ../implementation/harmonia-themis-foundation-roadmap-proposal.md
[framework]: ../../enterprise-architecture/design/evidence/1.1.29/001/after/passport-lifecycle/amended-drps/DRP-Authentication-Authorisation-Framework.Draft.000.010.md
[dictionary]: ../../enterprise-architecture/design/evidence/1.1.29/001/after/passport-lifecycle/amended-drps/DRP-Authentication-Authorisation-Framework.Draft.000.010.md#3a1-generated-developer-dictionary-without-restricting-direct-construction
[policy]: ../../enterprise-architecture/design/evidence/1.1.29/001/after/passport-lifecycle/amended-drps/DRP-Themis-Policy-Encapsulation-and-Adjudication.Draft.000.009.md
[qualified]: ../../enterprise-architecture/design/register/1.1.29/hcrl-1.1.29-001.complete.md#dr-6
[axioms]: ../../enterprise-architecture/governance/architectural-axioms.md
[pep]: ../../enterprise-architecture/continuum/motivation/principle/architectural-axiom/172720628fa540928e34b52562c7067f.md#architectural-content
[iu]: ../../enterprise-architecture/design/register/software-0.1.0/hcrl-software-0.1.0-011.complete.md#qualifications
[guide]: ../implementation/Harmonia-Implementation-Guide-Philosophy.md
[software-hcrl]: ../../enterprise-architecture/design/review/software-0.0.0/hcrl-software-0.0.0-001.pending.md
[roadmap]: ../implementation/harmonia-software-delivery-roadmap.md#roadmap
[fhir-security]: https://hl7.org/fhir/R4/security.html
[fhir-rest]: https://hl7.org/fhir/R4/http.html
[fhir-labels]: https://hl7.org/fhir/R4/security-labels.html
