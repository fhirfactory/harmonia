<!-- Copyright (c) 2026 Mark Hunter. SPDX-License-Identifier: GPL-3.0-or-later -->

# Themis Authorisation and Shared Boundaries — Candidate 002 Reconciliation

**Standing** · Offline peer review for Solution Architect adjudication.  
**Basis** · Architecture `1.1.26`, HEAD `60eb9b9f53fe971c54b4b01d368bf0fb2916ea45`, and the supplied Draft.000.002 files. [Release authority][release]  
**Assessment** · Candidate 002 settles cross-item correlation, additive-only execution and safe rejection of unsupported blocking. BL-0010 still needs dispositions on intra-item matching, effective-policy selection, the Passport and local-agent authority contract, and the early PRP bootstrap.

The three comparisons were [Policy 001][policy-001] → [002][policy-002],
[Framework 001][framework-001] → [002][framework-002], and
[Boundaries 001][boundaries-001] → [002][boundaries-002]. The findings below
assess Candidate 002 independently of the corrective Draft.000.003 copies.
The Themis Continuum component retains its qualified standing and the
accepted 1.1.22 IU-side security amendment. The approved distributed PEP
and Passport Principles and the accepted, qualified G01 and G03 offline
designs govern within their scopes. [Previous peer review][previous] ·
[Continuum baseline standing][baseline] · [Themis][themis] ·
[Distributed PEP][distributed] · [Passport Principle][passport] ·
[G01 Ergon][ergon] · [G03 processing and checkpoints][checkpoints]

## 1. Disposition of previous findings

| Previous finding | Candidate 002 disposition and evidence | Remaining correction or disposition |
| --- | --- | --- |
| §3, blocking appeared executable in R1/R2. §5, retention of both strategies and safe unsupported-policy rejection | **RESOLVED.** Policy §§3.1 and 6 and Framework §§8, 10 and 23 explicitly separate representation from execution. Policy §3.1 rejects a sufficient grant with a reachable unsupported blocking item and forbids a derived positive result, including nested profiles. | Retain both representations, additive-only execution and positive Criterion/PEP-Criteria semantics. Future introduction of negative Criteria remains subject to demonstrated business need and separate adjudication. [Policy §3.1][p-strategies] · [Framework §8][f-criterion] · [Negative Criteria constraint][negative] |
| §3, cross-item correlation and grant union | **RESOLVED.** Policy §3 makes the complete item the OR operand, with the A+READ/B+WRITE negative cross-pair case. Framework §§9 and 23A retain conjunction and the cross-item prohibition. | Preserve the invariant through nested composition and PEP enforcement. A+WRITE gives DENY when those are the only complete applicable grants. [Policy §3][p-adjudication] · [Framework §9][f-correlation] · [Criterion][criterion] |
| §3, correlation and combining within a single item | **PARTIALLY RESOLVED.** Policy §3 and Framework §§23A–24 explicitly leave matching among multiple concerns, privileges and dimension values open. They prevent inference from Java lists. | Approve examples that settle within-item AND/OR, overlapping concerns, which privileges their matches can activate, conjunctive dimensions and missing/empty values. No new association class is required by the decision about evaluation semantics. [Policy §3][p-adjudication] · [Framework §24][f-open] · [Criterion][criterion] |
| §3, earlier optional InformationConceptMask/ActionMask vocabulary | **UNRESOLVED.** Policy §§2 and 7 explicitly supersede the map as design direction, while BL-0010 AC-3 and BL-0011's foundational contract still rely on it. | Establish the mapping of an intentionally unqualified information selector. Preserve distinct empty, missing, unknown and invalid cases, and required effective compartment/classification. Map old examples only after the full-item contract is settled. [Policy §2][p-model] · [BL-0010][bl10] · [BL-0011][bl11] · [Unknown required attributes][unknown] |
| §3, overlapping SecurityContext identities | **PARTIALLY RESOLVED.** Policy §§6–7 and Framework §23A recognise the distinction, but the sketch retains the same name and lacks an explicit identity mapping. | Distinguish policy envelope, trusted request or transport context, IU-side requirements, PEP-Context and platform security context. Exact Java names are downstream of the semantic identities. [Policy §7][p-follow-up] · [Framework §23A][f-refinement] · [IU Metadata][iu] · [Repository invariant 6][agents-security] |
| §§3–4, Policy, vocabulary, profiles, roles and assignments | **PARTIALLY RESOLVED.** Policy §§2–3 and 7 distinguish Policy, mnemonic and Client and say the role/profile association preserves direct Criteria and governed roles. No authority-bearing correspondence is defined. | Define how a governed assignment and any direct Criteria contribute to the Identity's scope, how profiles/collections correspond, and how mnemonic identity and vocabulary versions are resolved. Avoid an implicit second assignable-role model or hard-coded authoritative vocabulary. [Policy §§2–3][p-model] · [AuthorisationRole][role] · [Runtime vocabulary membership][vocabulary] |
| §3, G01 identity-only delegation | **PARTIALLY RESOLVED.** Policy §3.2 and Framework §23A expressly preserve the G01 rule. Framework §18 still describes generic Identity/PEP-Criteria pass-off as the current rule. | Qualify §18 at the exact G01 processing-component boundary. Preserve identity provenance and governed FORWARD, and allow Themis to resolve the applicable enforcement material independently. Draft.000.003 makes that qualification. [Policy §3.2][p-passport] · [Framework §18][f-delegation] · [G01 §4][ergon-definition] |
| §4.1, authoritative profile/mnemonic references and composition | **PARTIALLY RESOLVED.** Policy §§3.2 and 7 and Framework §24 now identify version/validity provenance and missing, ambiguous, cyclic or incompatible references. The effective snapshot, assignment and failure rules are still open. | Define identity, client/applicability and governed version resolution for a coherent policy/vocabulary/profile composition. Reject the affected incomplete or invalid composition as a source of authority. Cycle detection mechanics are delegated engineering. [Policy §§3.2 and 7][p-passport] · [Framework §24][f-open] · [Themis][themis] |
| §4.2, trusted selector inputs and mandatory enforcement | **PARTIALLY RESOLVED.** Policy §§3.2–3.3 and 7 preserve subject facts and no grant without required authority. Framework §§6–7 and 16 retain independent intent and operation dimensions and fail-closed effective attributes. Precise bindings and client/filter applicability remain open. | Bind identity, client, operation, resource and scope to trusted facts. Specify `ACCESS`, `CHANGE` and `FORWARD` against function name/scope and the independent READ/CRUD action where used. Define enforcement for unavoidable governed operations and exceptional IU/message facts. [Framework §§6–7][f-requirement] · [Policy §7][p-follow-up] · [Themis][themis] · [TopicMask consumers][topics] |
| §4.3, Passport and enforcement projection correspondence | **PARTIALLY RESOLVED.** Policy §3.2 and Framework §§11–12 and 23A retain the existing concepts and describe a reference-based Passport with version and validity provenance. They expressly leave the mapping open. | Confirm that the reference carries or resolves a preconstructed Themis snapshot of effective capability for the identity and scope. Establish how local adjudication supplies or preserves PEP-Context and Identity-specific positive PEP-Criteria. No flattened collection is needed in the Passport. An unconstrained live profile lookup supplies insufficient authority. [Policy §3.2][p-passport] · [Framework §12][f-pep-context] · [Passport Principle][passport] · [PEP-Context][pep-context] |
| §§4.3 and 5, currentness, expiry, explicit revocation and in-flight continuation | **PARTIALLY RESOLVED.** Policy §§3.1–3.2 and Framework §§17 and 23A require validity, identify refresh and retain valid in-flight continuation. No contract establishes currency at startup, during policy changes or after loss of refresh. | Define what the agent can establish locally, safe treatment of stale/indeterminate or revoked authority, coherent activation or refusal of unsupported updates, and when renewal or replacement requires authoritative PDP processing. Preserve validity and revocation even when more expressive temporal predicates are deferred. [Policy §3.2][p-passport] · [Framework §17][f-validity] · [Valid-context constraint][valid-context] · [New-context constraint][new-context] · [Revocation][revocation] |
| §4.3, DENY versus unavailable or invalid authority | **RESOLVED.** Policy §§3.1 and 3.3 and Framework §§13 and 23A distinguish determined denial, INDETERMINATE and operational failure. Unsupported or invalid policy/context requires safe non-grant. | Exact external outcome projection remains detailed boundary work. Preserve internal distinctions and avoid successful operation on any affected non-grant. [Policy §3.3][p-execution] · [Framework §13][f-outcome] · [PDP unavailability][pdp-unavailable] |
| §4.4, durable PRP and early trust bootstrap | **UNRESOLVED.** Policy §§5–7 and Framework §§15 and 24 identify the prior dependency without resolving it. BL-0010 still seeks durable policy and governed service before later Mnemosyne and Mneme increments. | Establish which authorised persistence, policy and identity material supports initial operation, recovery and authority migration if applicable. Preserve Themis PRP semantics and coherent Configuration & Governance. A test repository cannot evidence authoritative durable operation. [Policy §7][p-follow-up] · [Themis PRP][themis] · [Configuration and Governance][cg] · [BL-0010][bl10] |
| §4 temporal use, occurrence anchor and external zone/reference | **RESOLVED.** Boundaries §§2–3 require a resolvable anchor for one-off clock/day windows, identify external selection of tested time and trusted LOCAL/CENTRAL interpretation, exclude a JVM host-default assumption and withhold grants when required authority is unavailable. | Align §2 table's older “may be required” wording with the mandatory rule. Keep distinct tested time, clock/zone authority and endpoint meaning. Draft.000.003 aligns the table. [Boundaries §§2–3][b-time] · [Distributed temporal consistency][temporal] |
| §4 temporal use, interval/recurrence interpretation and reuse | **PARTIALLY RESOLVED.** Boundaries §§2 and 6 distinguish date, weekday, wall clock, instant and elapsed versus calendar-relative periods. Endpoint inclusion, equal/reversed bounds, interval crossing and the scope of date-bounded recurrence remain questions. §6 calls for reuse without mapping the sources. | Agree only the semantics needed for lossless representation and any baseline executable validity bounds. Reuse scoped event/entry/last-activity instants and temporal provenance as appropriate. Defer recurrence, DST/leap anomaly evaluation and scheduling. [Boundaries §§2 and 6][b-time] · [Temporal provenance][time-provenance] · [Calliope OriginMetadata][origin] |
| §4 location use, Place/Geolocation reuse and provenance | **RESOLVED.** Boundaries §§4–5 explicitly reuse the Place family and distinguish asserted observations and their provenance, precision, reliability and time from the constraint and its provenance. IU location and origin provide scoped information, not automatic requester location. | Use existing Place authority only in its governed meaning. Keep a known out-of-scope observation distinct from unavailable or untrusted evidence. [Boundaries §4][b-location] · [Place][place] · [Geolocation][geolocation] · [IU Metadata][iu] |
| §4 location use, logical mappings and comparison scope | **PARTIALLY RESOLVED.** Boundaries §4 requires governed node/domain mappings and §6 requires safe treatment of insufficiently precise or unknown facts. The typed mappings, comparison across types and authority/precision rules for actual evaluation are open. | Preserve the facts and qualified references in the model. Govern source/mapping and comparison semantics before using them to grant authority. Geographic or client-location matching remains deferred. [Boundaries §§4 and 6][b-location] · [LocationIdentity][location-id] |
| §5, future temporal/geographic and relationship evaluation | **RESOLVED.** Policy §4, Framework §23A and Boundaries §6 separate representation from executable scope. The R3 relationship direction is separate from scoped blocking and other unallocated advanced predicates. | Qualify Boundaries §6's assertion of present Ergon usage as applicable only to supported conditions. The minimum validity subset remains open under the currency finding. [Policy §4][p-boundaries] · [Boundaries §6][b-release] |
| §6 and §8, document correspondence | **PARTIALLY RESOLVED.** Policy §6 points to Framework Draft.000.002 and Policy/Boundaries refer to one another's revised versions. Framework Draft.000.002 still lists the unavailable unversioned Framework as its immediate predecessor. | Draft.000.003 links exact Candidate 002 predecessors and current companion drafts. The unversioned source locator remains unresolved for historical traceability. [Policy §6][p-correspondence] · [Framework 002][framework-002] · [Previous verification][previous-verification] |
| §7, BL-0010 and BL-0011 executable scope and evidence | **UNRESOLVED.** Policy §7 records necessary edits, but both specifications still use the earlier contract and lack the Candidate 002 agent/Passport acceptance boundary. | Separate generic machinery and release vocabulary in consequential reviews. See §4 below for exact work and evidence deltas. [Policy §7][p-follow-up] · [BL-0010][bl10] · [BL-0011][bl11] |
| §7, BL-0012 and roadmap sequencing | **UNRESOLVED.** BL-0012 remains Logging under `software-0.0.1`. The roadmap lacks `software-0.0.0`, identifies BL-0010 as Logging and retains the stale Logging link. The convergence plan has the same stale review target. | Add foundational delivery scope for BL-0010/0011, relink Logging to BL-0012, and resolve actual release identity/predecessor treatment under the Praxis. Preserve accepted software history. [Roadmap][roadmap] · [Convergence plan][convergence] · [BL-0012][bl12] · [Software identities][software-ids] |

## 2. New or changed Candidate 002 findings

| Finding | Disposition and evidence | Smallest supported correction |
| --- | --- | --- |
| Policy unit versus enforcement representation | **REGRESSION.** Framework §8 newly calls Criterion the executable R1/R2 permission unit, while Policy §3 and Framework §23A require PDP evaluation of the complete profile item. A single term for both stages obscures the correlation that PEP enforcement must preserve. [Framework §8][f-criterion] · [Policy §3][p-adjudication] · [Criterion][criterion] · [PEP-Criteria][pep-criteria] | Framework 003 §8 distinguishes the policy-side item from the positive governed combination in Criterion and derived Criteria. Exact derivation/correspondence remains open. Policy 003 §3 qualifies OR by policy support and established required authority. |
| Startup registration and JVM-local adjudication | **PARTIALLY RESOLVED.** Policy §3.2 and Framework §23A require explicit startup registration, readiness and ordinary JVM-local checks without a per-check central round trip. They preserve Themis ownership and the absence of a grant from registration. The duties of a local agent in preparing, resolving and renewing authoritative context remain open. [Policy §3.2][p-passport] · [Framework §§14–15][f-pep] · [PEP-Context][pep-context] · [Constrained PEP][constrained] | Policy and Framework 003 distinguish local adjudication from independent host policy interpretation or authority creation. Keep the JVM-local normal path. Establish how authoritative Themis processing and constrained enforcement coexist in that agent and when it can establish new authority. |
| Source of startup context definitions | **REGRESSION.** Framework §23A adds mandatory “compile-time-declared” wording. Policy §3.2 and the issued decision require known contexts explicitly registered at startup. They supply no build-time-only representation rule. [Framework §23A][f-refinement] · [Policy §3.2][p-passport] | Framework 003 keeps explicit registration and successful readiness as requirements. Junie retains the choice of internal representation for known contexts within the approved contract. |
| Exceptional IU/message adjudication | **PARTIALLY RESOLVED.** Policy §3.2 and Framework §23A identify additional subject requirements as exceptional and withhold permission if required facts or authority are unavailable. The trigger and ownership of facts and resulting authority still need an observable contract. [Policy §3.2][p-passport] · [Framework §16][f-effective] · [IU Metadata][iu] | Define when registered context is insufficient, which protected subject supplies the additional facts and when the operation waits for authoritative Themis determination. Keep client/host enforcement at the operation boundary and avoid an alternative general-purpose evaluation path. |
| Ergon failure wording could block independently authorised persistence | **REGRESSION.** Policy §3.3 says a failed check must not publish or persist unauthorised results without identifying the operation controlled. In the accepted G03 route, governed output establishment can precede the independent outbound PEP at H09. G01 separates processing and release. Read as one veto, the candidate clause would erase these separate outcomes. [Policy §3.3][p-execution] · [G01 §4][ergon-definition] · [G03 processing and checkpoints §4][checkpoints-route] | Policy and Framework 003 clarify the existing inbound admission and outbound release or handoff gates. A failed determination prevents its governed operation. Additional READ checks occur before access and may need processing-specific handling, with serving-side enforcement retained. Framework manages checkpoint failures. DENY, INDETERMINATE and operational failure stay distinct. No new execution framework or numerical checkpoint-coverage target is required. |

## 3. Architectural decision register

| Priority for BL-0010 | Decision needed | Effect of deferring it |
| --- | --- | --- |
| **Blocks evaluator contract** | Approve within-item applicability, privilege matching, dimension presence/combining semantics and trusted bindings. Include same-item mismatched combinations as well as the established cross-item negative case. | Implementations could permit different requests while passing the cross-item test. |
| **Blocks authority resolution** | Decide the mapping among PolicyVocabulary, Policy, profiles, direct Criteria, governed role assignments and client/filter applicability. Define claimant and reference identity, effective versions and outcomes for incomplete or incompatible applicable graph resolution. | The evaluator cannot establish the complete applicable policy authority or safely activate an R1/R2 policy. |
| **Blocks local enforcement contract** | Establish how a reference Passport identifies effective Themis authority and how the JVM-local PDP/PEP honours the PEP-Context and PEP-Criteria obligations. Define usable startup context, trusted and complete prepared state, activation/currentness, expiry and revocation, and re-establishment during refresh or outage. Confirm the minimum executable temporal validity and authoritative exception path. | Local checks could rely on a profile or snapshot whose applicability cannot be established. A new or renewed context cannot be inferred from old state. |
| **Blocks durable repository and bootstrap work** | Confirm the governed PRP durability and trusted startup/recovery path available in `software-0.0.0`, ahead of Mneme/Mnemosyne. Keep initial policy provenance, currentness and failure outcomes attributable. | A fixture could verify an interface, leaving the promised authoritative repository unproved. |
| **Before assignment or software acceptance, as applicable** | Establish the authorised exact backlog revision, source baseline, actual accepted software predecessor or first-baseline disposition, and release identity under the Praxis. The local `software/v0.0.0` tag alone cannot supply acceptance. | Roadmap labels and a branch name cannot resolve release or implementation authority. |
| **Later integration or deferred capability** | Refine host-specific failure reporting, checkpoint/READ evidence and future boundary matching. Decide unresolved temporal interchange semantics before any foundation representation needing them. Decide recurrence/date-bound interpretation, geographical comparison/precision and logical-node mapping before executable use. | These matters do not require R1/R2 execution of deferred predicates or changes to the accepted Ergon framework. |

Junie retains class decomposition, protocols or encodings within governed
contracts, cache/invalidation mechanisms, cycle detection, persistence schemas,
and concurrency choices. The table asks for observable semantic contracts
where a choice could change authority or the effect of a failed check.
[Software Development Praxis §5][software-autonomy] · [Implementation autonomy][roadmap-autonomy]

## 4. Backlog and roadmap impact assessment

| Artefact | Consequential revision proposed for separate review |
| --- | --- |
| **BL-0010 — Themis Policy Repository Framework** | Replace the foundational mask map and AC-3/AC-4 only after disposition of intra-item matching, assignments and trusted fact bindings. Keep generic PAP/PRP/PDP, JVM-local service contract, explicit startup registration, mandatory enforcement interfaces and durable policy evidence. Use synthetic policies to prove complete-item OR, both correlation boundaries, no grant from registration, safe nested unsupported-policy rejection, applicable snapshot resolution and currentness, DENY/INDETERMINATE and operational failure. Demonstrate the exceptional additional-fact boundary without implementing the downstream Ergon, Petasos, Kybernetes or vocabulary work. [BL-0010][bl10] |
| **BL-0011 — Themis Policy Vocabulary** | Replace the foundational map and AC-2–AC-5 assumptions with the reviewed item/reference semantics. Provide governed mnemonic meanings and initial FHIR R4-informed additive policy definitions with client applicability and provenance. Mark blocking and advanced boundaries as representation or rejection examples where useful, with no R1/R2 entitlement. Keep framework engineering in BL-0010. [BL-0011][bl11] |
| **BL-0012 — Logging** | Update dependencies and AC-6 to reference the Themis foundation and actual governed bootstrap security context. Demonstrate the independent essential console path during Logging/Kybernetes outages with Themis governance intact. Distinguish a test fixture from real runtime policy enforcement. Delivery and ACK contracts are unaffected. [BL-0012][bl12] · [Logging diagnostics][logging] |
| **Roadmap and convergence plan** | Add the intended `software-0.0.0` Themis foundation entry, map BL-0010/0011 to it, and correct the Logging reference to BL-0012 under `software-0.0.1`. Correct both next-review links. Keep planned increments, accepted software source, Architecture `1.1.26`, R1/R2/R3 capability qualifications and `Harmonia-Software-R0.5.0` distinct. [Roadmap][roadmap] · [Convergence plan][convergence] · [Software identities][software-ids] |

## 5. Corrected successors and verification

| Created file | Correction boundary |
| --- | --- |
| [Candidate 002 reconciliation report](Themis-Authorisation-and-Boundaries-Candidate-002-Reconciliation-Report.md) | Candidate 002 dispositions, decision register and planning impact evidence. |
| [Policy Encapsulation Draft.000.003][policy-003] | §§3, 3.2–3.3, 4 and 6 distinguish supported policy, governing Passport authority, existing PEP obligations and operation-specific Ergon outcomes. Leaves the selection, derivation and refresh decisions open. |
| [Authentication/Authorisation Framework Draft.000.003][framework-003] | §§8, 14, 18 and 23A separate policy item from Criterion, qualify G01 delegation, preserve explicit registration and accepted Ergon gates, and expose the Passport authority constraints. Corrects predecessor and companion links. |
| [Shared Boundaries Draft.000.003][boundaries-003] | §§2 and 6 align mandatory occurrence anchors and qualify Ergon consumer use by supported Themis semantics. Leaves interval, mapping and deferred evaluation questions open. |

- Compared all three Draft.000.001/000.002 pairs and rechecked the previous
  findings against individual Continuum elements, the Themis and Identity
  DesignNotes, Passport DRP, accepted G01/G03 designs, Calliope contracts,
  backlog, roadmap and software governance. The unversioned Framework
  predecessor locator and the two obsolete Logging backlog links remain
  issues in the input documents.
  [Themis DesignNote][themis-note] · [Identity DesignNote][identity-note] ·
  [Passport DRP][passport-draft] · [Information origin][origin] ·
  [Topic and TopicMask][topics] · [Previous verification][previous-verification]
- Checked 103 local references, revision lineage, byte preservation of the
  Draft.000.001 and Draft.000.002 inputs and the documentation-only change set. Backlog,
  roadmap, implementation, tests and accepted Continuum remain unchanged.
  Runtime implementation conformance was outside the review.
- The bounded repository ArchUnit Maven command completed with zero tests
  to run in the scoped module. ArchUnit coverage remains unverified.
- No applicable governed HCRL iteration was identified for this offline
  candidate review. Use the existing provenance rules if these documents
  enter a governed transition. No baseline change, implementation,
  incorporation, commit, push, merge or pull request occurred.
  [Review scope][review-praxis] · [Provenance][provenance]

[release]: ../../../architecture-release.json
[baseline]: ../register/1.1.7/hcrl-1.1.7-001.complete.md
[previous]: Themis-Authorisation-and-Boundaries-Reconciliation-Report.md
[previous-verification]: Themis-Authorisation-and-Boundaries-Reconciliation-Report.md#8-verification-and-review-standing
[policy-001]: DRP-Themis-Policy-Encapsulation-and-Adjudication.Draft.000.001.md
[policy-002]: DRP-Themis-Policy-Encapsulation-and-Adjudication.Draft.000.002.md
[policy-003]: DRP-Themis-Policy-Encapsulation-and-Adjudication.Draft.000.003.md
[framework-001]: DRP-Authentication-Authorisation-Framework.Draft.000.001.md
[framework-002]: DRP-Authentication-Authorisation-Framework.Draft.000.002.md
[framework-003]: DRP-Authentication-Authorisation-Framework.Draft.000.003.md
[boundaries-001]: DRP-Harmonia-Temporal-and-Location-Boundaries.Draft.000.001.md
[boundaries-002]: DRP-Harmonia-Temporal-and-Location-Boundaries.Draft.000.002.md
[boundaries-003]: DRP-Harmonia-Temporal-and-Location-Boundaries.Draft.000.003.md
[p-model]: DRP-Themis-Policy-Encapsulation-and-Adjudication.Draft.000.002.md#2-proposed-conceptual-model
[p-adjudication]: DRP-Themis-Policy-Encapsulation-and-Adjudication.Draft.000.002.md#3-adjudication-complete-profile-items-not-independent-masks
[p-strategies]: DRP-Themis-Policy-Encapsulation-and-Adjudication.Draft.000.002.md#31-strategy-allocation-by-capability-release
[p-passport]: DRP-Themis-Policy-Encapsulation-and-Adjudication.Draft.000.002.md#32-passport-and-local-themis-agent
[p-execution]: DRP-Themis-Policy-Encapsulation-and-Adjudication.Draft.000.002.md#33-security-decision-consequences-at-owned-execution-points
[p-boundaries]: DRP-Themis-Policy-Encapsulation-and-Adjudication.Draft.000.002.md#4-shared-boundary-dimensions
[p-correspondence]: DRP-Themis-Policy-Encapsulation-and-Adjudication.Draft.000.002.md#6-architectural-correspondence-requiring-codex-adjudication
[p-follow-up]: DRP-Themis-Policy-Encapsulation-and-Adjudication.Draft.000.002.md#7-codex-reconciliation-follow-ups
[f-requirement]: DRP-Authentication-Authorisation-Framework.Draft.000.002.md#6-authorisationrequirement
[f-criterion]: DRP-Authentication-Authorisation-Framework.Draft.000.002.md#8-criterion
[f-correlation]: DRP-Authentication-Authorisation-Framework.Draft.000.002.md#9-correlation-invariant
[f-pep-context]: DRP-Authentication-Authorisation-Framework.Draft.000.002.md#12-pep-context
[f-outcome]: DRP-Authentication-Authorisation-Framework.Draft.000.002.md#13-authorisationdetermination
[f-pep]: DRP-Authentication-Authorisation-Framework.Draft.000.002.md#14-policy-enforcement-point
[f-effective]: DRP-Authentication-Authorisation-Framework.Draft.000.002.md#16-effective-information-security-attributes
[f-validity]: DRP-Authentication-Authorisation-Framework.Draft.000.002.md#17-temporal-validity-and-revocation
[f-delegation]: DRP-Authentication-Authorisation-Framework.Draft.000.002.md#18-delegation--forwarding
[f-refinement]: DRP-Authentication-Authorisation-Framework.Draft.000.002.md#23a-policy-passport-and-shared-boundary-refinement-2026-12-02
[f-open]: DRP-Authentication-Authorisation-Framework.Draft.000.002.md#24-open-questions--matters-for-review
[b-time]: DRP-Harmonia-Temporal-and-Location-Boundaries.Draft.000.002.md#2-temporalboundary--required-representable-forms
[b-location]: DRP-Harmonia-Temporal-and-Location-Boundaries.Draft.000.002.md#4-locationboundary--conceptual-coverage
[b-release]: DRP-Harmonia-Temporal-and-Location-Boundaries.Draft.000.002.md#6-progressive-delivery-and-open-questions
[themis]: ../../continuum/application/application-component/899d34ec491948b68aad09e507dea6d1.md
[distributed]: ../../continuum/motivation/principle/architectural-axiom/172720628fa540928e34b52562c7067f.md
[passport]: ../../continuum/motivation/principle/architectural-axiom/284b53f4a3c54acdba9e707124e997b8.md
[ergon]: DRP-Ergon-Authorisation-and-Identity-Delegation.Final.001.md
[ergon-definition]: DRP-Ergon-Authorisation-and-Identity-Delegation.Final.001.md#4-architectural-definition
[checkpoints]: DRP-Harmonia-Processing-Framework-and-Checkpoints.Final.001.md
[checkpoints-route]: DRP-Harmonia-Processing-Framework-and-Checkpoints.Final.001.md#4-reference-ponos--ergon-processing-route
[themis-note]: ../../../docs/markdown/05-information-systems-architecture/design-notes/DesignNote-Themis-Authorisation-Model-and-Distributed-Policy-Enforcement.md
[identity-note]: ../../../docs/markdown/05-information-systems-architecture/design-notes/DesignNote-Identity-Authentication-and-Authorisation-Architecture.md
[passport-draft]: DRP-Themis-Policy-Passport-Enforcement.draft.001.md
[agents-security]: ../../../AGENTS.md#invariant-6-default-deny-security-governance-themis
[criterion]: ../../continuum/application/data-object/b5be4886ec77466e860209443a03771b.md
[role]: ../../continuum/application/data-object/bad6431f87bd4bf59645c0962cc219a7.md
[iu]: ../../continuum/application/data-object/c05b7e37278141488ecc90b9a9ef96eb.md
[pep-context]: ../../continuum/application/data-object/90c3f7e03448452baec5c425c34fd77a.md
[pep-criteria]: ../../continuum/application/data-object/7e10287b7e634bce8aa2481eb481bb76.md
[constrained]: ../../continuum/motivation/constraint/8c9ef077cb5d4cc9aacb55d743b1af92.md
[negative]: ../../continuum/motivation/constraint/820e647c43614052aa25e385d6fe1dac.md
[unknown]: ../../continuum/motivation/constraint/7ea0d91ed25848f4add672ddf08f42a2.md
[vocabulary]: ../../continuum/motivation/constraint/872a5f1aa5a44fd4ba68d793c022adf2.md
[valid-context]: ../../continuum/motivation/constraint/5a6285eb1a1646e1badd693b8c175f01.md
[new-context]: ../../continuum/motivation/constraint/80629d4c229e4b7095d011bf77d704aa.md
[revocation]: ../../continuum/motivation/constraint/462d94a9a14d4eb8a74710fff4b12402.md
[pdp-unavailable]: ../../continuum/motivation/constraint/8d0e87312d1f4d6f9298843ce840e654.md
[cg]: ../../continuum/motivation/constraint/7cdbc752ca2e4ebf9ee5acff84fd7400.md
[temporal]: ../../continuum/motivation/principle/architectural-axiom/ed3e8d7923d14f8cbc6f08d3673248f2.md
[time-provenance]: ../../continuum/strategy/capability/feature/57d97c8298db4e7cbc885de71d19d4d7.md
[origin]: ../../../calliope/src/main/java/net/fhirfactory/harmonia/model/core/information/entity/datatypes/OriginMetadata.java
[place]: ../../continuum/application/data-object/topic/36539e3eee7041e585aa3c5a06424bcc.md
[geolocation]: ../../continuum/application/data-object/topic/771b2e814946401bbe6dd6b4fdd3fb42.md
[location-id]: ../../continuum/application/data-object/topic/5f8299e31ee5410583007473c75d578f.md
[topics]: DRP-Topic-and-TopicMask.Final.003.md#7-consumer-boundaries
[bl10]: ../../../docs/backlog/BacklogItem-0010-Themis-Policy-Repository-Framework.v000.001.md
[bl11]: ../../../docs/backlog/BacklogItem-0011-Themis-Policy-Vocabulary.v000.001.md
[bl12]: ../../../docs/backlog/BacklogItem-0012-Harmonia-Logging-Initial-Implementation.v000.001.md
[roadmap]: ../../../docs/implementation/harmonia-software-delivery-roadmap.md
[roadmap-autonomy]: ../../../docs/implementation/harmonia-software-delivery-roadmap.md#implementation-autonomy
[convergence]: ../../../docs/implementation/harmonia-convergence-runtime-integration-plan.md
[logging]: DRP-Harmonia-Logging-Architecture.Draft.000.003.md#32-essential-infrastructure-diagnostics
[software-ids]: ../../governance/software-development-praxis.md#2-baselines-and-release-identities
[software-autonomy]: ../../governance/software-development-praxis.md#5-autonomous-implementation-and-escalation
[review-praxis]: ../../governance/architecture-review-praxis.md#1-establish-the-task-and-originating-state
[provenance]: ../../governance/architecture-change-provenance.md#selecting-required-evidence
