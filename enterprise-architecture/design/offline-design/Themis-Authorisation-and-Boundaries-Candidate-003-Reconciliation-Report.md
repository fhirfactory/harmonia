<!-- Copyright (c) 2026 Mark Hunter. SPDX-License-Identifier: GPL-3.0-or-later -->

# Themis Authorisation and Shared Boundaries — Candidate 003 Reconciliation Report

**Standing** · Offline peer review for Solution Architect adjudication  
**Reviewed revisions** · Draft.000.004, assessed against Draft.000.003 and the Candidate 002 report  
**Originating state** · Architecture `1.1.26`, Git HEAD `60eb9b9f53fe971c54b4b01d368bf0fb2916ea45`  
**Disposition recommended** · Keep BL-0010 at architectural review. Complete-item matching, additive-only execution, the core refresh sequence and development/test PRP scope are established. The role-to-authority mapping, Passport-to-enforcement correspondence and validity of stale authority still admit materially different PERMIT decisions. [Release authority][release] · [Candidate 002 report][c2]

The revision comparisons were [Policy 003][p003] → [004][p004],
[Framework 003][f003] → [004][f004] and [Boundaries 003][b003] → [004][b004].
The approved Passport and distributed PEP Principles govern within their
stated scope. The existing Themis detail retains its qualified standing,
including the accepted IU-side security amendment. G01 and G03 supply the
accepted Ergon handoff and checkpoint boundaries. AX-05 and AX-06 bear on
policy persistence and authority, AX-07 and AX-14 on the enforcement
contract, and AX-15 and AX-17 on uncertain decisions and outstanding
authority. [Axioms][axioms] · [Themis][themis] · [Passport Principle][passport] ·
[Distributed PEP][distributed] · [G01][g01] · [G03][g03]

## 1. Disposition of Candidate 002 findings

The rows follow the order of the two finding tables in Candidate 002. A
resolved rule can still require evidence or a consequential edit to another
document. [Candidate 002 §§1–2][c2-findings]

| Candidate 002 finding | Candidate 003 disposition and evidence |
| --- | --- |
| 1. Blocking appeared executable in R1/R2 | **RESOLVED, retained.** The model represents both strategies. R1/R2 executes additive grants only. Unsupported blocking in an applicable composition, including through nested profiles, prevents a grant or positive enforcement projection. Existing Criterion remains positive. [Policy §3.1][p-strategies] · [Framework §8][f-criterion] · [Negative Criteria constraint][negative] |
| 2. Cross-item correlation and grant union | **RESOLVED, retained.** Complete applicable items are OR operands. A+READ and B+WRITE cannot produce A+WRITE through nesting, adjudication or PEP enforcement. [Policy §3][p-items] · [Framework §§8–9][f-criterion] · [PEP-Criteria][pep-criteria] |
| 3. Combining within a single item | **RESOLVED for combining rules.** AND across the dimensions of a complete concern or privilege, OR among masks within an envelope and among concerns and privileges within their respective lists, and AND between applicability and privilege satisfaction. Any matching concern makes the item applicable to its privilege alternatives. Each privilege must match as a whole. The residual wording defect about dimension presence is in §2 below. [Policy §§3 and 3.4][p-defaults] · [Framework §23B][f-decisions] |
| 4. Optional InformationConceptMask/ActionMask vocabulary | **PARTIALLY RESOLVED.** An unrestricted selector is explicit, using governed universal TopicMask semantics where applicable. Empty, missing or invalid authored scope supplies no implicit authority. BL-0010 AC-3 and BL-0011 AC-2 still rely on the older map. See §§2 and 4 below. [Policy §§2 and 3.4][p-defaults] · [TopicMask §4][topics] · [BL-0010][bl10] · [BL-0011][bl11] |
| 5. Overlapping SecurityContext identities | **PARTIALLY RESOLVED.** Policy §7 lists the separate contexts. The model and invocation still need consistent terms for the policy envelope, registered question, trusted runtime request, IU metadata, PEP-Context and platform or transport context. Exact class names are engineering choices within those identities. [Policy §7][p-followups] · [Framework §23A][f-refinement] · [IU metadata][iu] |
| 6. Policy, vocabulary, profiles, roles and assignments | **PARTIALLY RESOLVED.** Policy §3.5 specifies one selected human Role per Passport, reissuance on switch and revocation on withdrawal. Framework §10 still presents the earlier Identity union rule without human-session qualification. Role/profile/Policy/vocabulary identity and direct Criteria treatment remain open. [Policy §3.5][p-lifecycle] · [Framework §10][f-role] · [Themis][themis] · [AuthorisationRole][role] |
| 7. G01 identity-only delegation | **RESOLVED.** Framework §18 preserves the predecessor’s G01 qualification, and Policy §§3.2 and 3.5 retain identity-only processing-component handoff and separately governed non-human delegation. Governed FORWARD and Themis resolution continue to apply. [Framework §18][f-delegation] · [Policy §3.2][p-passport] · [G01 §4][g01] |
| 8. Authoritative references and composition | **PARTIALLY RESOLVED.** CURRENT references and coherent subsets narrow the resolution contract. An authoritative assignment and reference chain, applicable client/filter scope, complete nested dependencies and attributable policy/vocabulary versions still need definition. Missing, ambiguous, cyclic or incompatible required references must supply no authority. [Policy §§3.5 and 7][p-lifecycle] · [Framework §§23B and 24.12][f-decisions] · [Themis][themis] |
| 9. Trusted selector inputs and mandatory enforcement | **PARTIALLY RESOLVED.** A wildcard cannot stand in for required trusted IU attributes. The drafts preserve the distinction between ACCESS/CHANGE/FORWARD and READ/CRUD. Define how governed contexts bind facts to function and information selectors and how required client filtering participates at the relevant boundary. [Framework §§6–7 and 16][f-requirement] · [Policy §§3.4 and 7][p-defaults] · [Unknown effective attributes][unknown] |
| 10. Passport and enforcement projection correspondence | **PARTIALLY RESOLVED.** The Passport identifies identity, selected Role and applicable profile references. The drafts expressly retain the Passport Principle and positive PEP-Criteria, with derivation still open. A coherent current definition set alone establishes neither effective authority for an Identity nor a sufficient PEP-Context. [Policy §§3.2 and 3.5][p-passport] · [Framework §§11–12 and 23A][f-pep-context] · [Passport Principle][passport] · [PEP-Context][pep-context] |
| 11. Currentness, expiry, revocation and in-flight continuation | **PARTIALLY RESOLVED.** Polling, complete refresh, atomic activation, release-configured disconnected validity and respect for known expiry/revocation are explicit. The connected-but-stale window, synchronisation confirmation and application of valid-in-flight continuity still need adjudication. [Policy §3.5][p-lifecycle] · [Framework §§17 and 23B][f-validity] · [Valid context][valid-context] · [New context][new-context] · [Revocation][revocation] |
| 12. DENY versus invalid or unavailable authority | **RESOLVED, retained.** A complete supported evaluation with no applicable grant yields DENY. Required authority that cannot be established yields a safe non-grant with the applicable unavailable, invalid or unsupported outcome. Preserve INDETERMINATE and operational failure distinctly at enforcement and in evidence. [Policy §§3.1 and 3.3][p-execution] · [Framework §13][f-outcome] · [PDP unavailability][pdp-unavailable] |
| 13. Durable PRP and early trust bootstrap | **PARTIALLY RESOLVED overall.** H2 and the discrete loader settle the initial development/test facility. Production durability is deferred. The trusted test identity, configuration, policy and initial activation conditions still need to be stated, and older durability wording needs qualification. [Policy §§3.6, 6.7 and 7][p-bootstrap] · [Framework §§23A–B and 24.14][f-decisions] · [Configuration and Governance][cg] |
| 14. One-off occurrence anchor and external temporal reference | **PARTIALLY RESOLVED in the document.** Boundaries §§2–3 retain the 003 correction requiring a resolvable occurrence anchor and context-governed LOCAL/CENTRAL interpretation. §6 still asks whether an anchor is required. The rule is established and the open question should concern where the qualified reference is supplied. [Boundaries §§2–3][b-time] · [Boundaries §6][b-release] · [Distributed temporal consistency][temporal] |
| 15. Temporal interval/recurrence interpretation and reuse | **PARTIALLY RESOLVED.** Typed forms and reuse direction remain. Endpoint inclusion, equal/reversed bounds, cross-midnight meaning and date-bounded recurrence are still open. Resolve only the interval semantics needed for executable validity or interoperable foundation representation. [Boundaries §§2 and 6][b-time] · [Temporal provenance][time-provenance] |
| 16. Place/Geolocation reuse and provenance | **RESOLVED, retained.** Reuse the Place family. An observation’s provenance, reliability, precision and time differ from the constraint’s provenance and scope. IU location or origin has its own governed meaning. [Boundaries §§4–5][b-location] · [Place][place] · [Geolocation][geolocation] · [IU metadata][iu] |
| 17. Logical mapping and location comparison scope | **PARTIALLY RESOLVED.** Boundaries §4 keeps governed mappings and distinguishes unknown or insufficiently precise observations from an established mismatch. Typed mappings and comparison authority remain open before executable use. These are deferred for R1/R2 geographic or client-origin matching. [Boundaries §§4 and 6][b-location] · [LocationIdentity][location-id] |
| 18. Deferred temporal, geographic and relationship evaluation | **RESOLVED, retained.** The shared forms remain representable and Ergon use is limited to supported conditions. Advanced matching and relationship traversal remain outside R1/R2. Basic validity and explicit unrestricted semantics still apply. [Boundaries §§5–6][b-defaults] · [Policy §§3.1 and 4][p-strategies] |
| 19. Revision and document correspondence | **REGRESSION in companion references.** All three immediate predecessor links correctly identify their own Draft.000.003. Five active companion references still point to Draft.000.003, whereas the Candidate 002 corrections had aligned the then-current companions. Historical citations may retain the earlier revisions. [Policy §§4 and 6][p-correspondence] · [Framework §23A][f-refinement] · [Boundaries metadata][b004] |
| 20. BL-0010/BL-0011 scope and evidence | **UNRESOLVED.** Both items retain the mask-map contract. BL-0010’s persistence/recovery evidence lacks the initial H2 limit, while the local agent and currentness evidence is still absent. [Policy §7][p-followups] · [BL-0010][bl10] · [BL-0011][bl11] |
| 21. BL-0012 and roadmap sequencing | **UNRESOLVED.** BL-0012 identifies Logging as `software-0.0.1`. The roadmap omits `software-0.0.0` and both planning documents retain an obsolete BL-0010 Logging link. The early governed runtime dependency remains to be accounted for. [BL-0012][bl12] · [Roadmap][roadmap] · [Convergence plan][convergence] |
| 22. Policy item versus enforcement Criterion | **RESOLVED for semantic identities.** The predecessor’s correction survives. The PDP adjudicates complete profile items and Criterion expresses a positive governed combination for enforcement. Deriving the Identity-specific projection remains part of finding 10. [Framework §§8–12][f-criterion] · [Criterion][criterion] · [PEP-Criteria][pep-criteria] |
| 23. Startup registration and JVM-local adjudication | **PARTIALLY RESOLVED.** Ordinary checks are local and require usable registered contexts. Both registered contexts and presented Passports determine the subset, and a newly required dependency must be established before PERMIT. The authority and activation boundary for new context is still open. [Policy §§3.2 and 3.5][p-lifecycle] · [Framework §§23A–B][f-refinement] · [New context][new-context] |
| 24. Mandatory compile-time context declaration | **RESOLVED, retained.** Explicit startup registration remains the observable requirement. Policy §3.2 describes compile-time knowledge as facilitative and no draft makes it the sole representation. [Policy §3.2][p-passport] · [Framework §23A][f-refinement] |
| 25. Exceptional IU/message adjudication | **PARTIALLY RESOLVED.** Exceptional governed checks supplement registered contexts when the subject introduces additional requirements. Define the trigger, trusted fact owner and result when required facts or fresh authority are unavailable. Advanced IU predicates remain deferred. [Policy §§3.2 and 3.4][p-passport] · [Framework §§16 and 23A][f-effective] · [IU metadata][iu] |
| 26. Ergon failure blocking independently authorised persistence | **RESOLVED, retained.** Framework-managed Camel gates at admission and release have H02/H09 evidence. H06 authorised output establishment, H07 processing outcome and H09 release remain distinct. An outbound non-grant prevents release. Additional READs require a prior check inside `Ergon.process()`, and the serving component retains enforcement. [Policy §3.3][p-execution] · [Framework §§23A–B][f-refinement] · [G01 §4][g01] · [G03 §4][g03] |

## 2. Contradictions and final-candidate corrections

| Location | Smallest correction for the final review candidate |
| --- | --- |
| Policy §§3 and 3.4, Framework §§23A–B, Boundaries §5 | Replace “populated dimensions” with the four complete envelope dimensions, including explicit universal values where intentionally unrestricted. Distinguish explicit default construction from silent repair of incomplete authored, received or stored definitions. A universal TopicMask requires a non-null Topic. Unknown required IU attributes still prevent a grant. Describe defaults semantically and leave the Java constructor to Junie. [Policy §3.4][p-defaults] · [Framework §23B][f-decisions] · [Boundaries §5][b-defaults] · [TopicMask §4][topics] |
| Framework §10 versus §23B and Policy §§3, 3.2 and 3.5 | Scope the earlier union formula explicitly. Preserve legacy authority with its standing while identifying what the selected human Role proposal changes and what remains open for direct Criteria, system identities and G01 delegation. Use one semantic account of Role, AuthorisationRole, Profile and the proposed association. Keep credential proof distinct from identity, the role assignment and the Passport. [Framework §10][f-role] · [Policy §3.5][p-lifecycle] · [Themis][themis] |
| Policy §§3.2 and 3.5, Framework §§11–12, 17 and 23A–B | Separate Passport issuance/assignment provenance from the effective decision snapshot and from a derived PEP-Context. Clarify what CURRENT means in connected and disconnected operation. Make explicit whether, and how, reference-based resolution fulfils the preconstructed effective-capability requirement. Any change to that requirement needs adjudication. [Policy §3.2][p-passport] · [Framework §23A][f-refinement] · [Passport Principle][passport] · [PEP-Context][pep-context] |
| Policy §3.5 and Framework §23B | Use the same subset inputs in both texts. Framework’s “active/passport-presented profiles” risks treating selected profile names as the whole input. Effective scope also depends on the trusted Passport and its assignment. Identify the dependencies a change indicator covers and describe the effect of detecting a change without completing refresh. Keep the existing complete-subset, atomic activation and bounded validity decisions. [Policy §3.5][p-lifecycle] · [Framework §23B][f-decisions] |
| Policy §§6–7, Framework §§23A–B and 24, Boundaries §6 | Retire the still-open list-combination language in Policy §6.2 and the apparent early durable PRP requirement in Policy §6.7 and Framework §23A. Narrow §23B’s blanket supersession statement to the decisions actually made. Move settled §24.11/.14 statements to conformance/scope and narrow §24.12 to unresolved authority and validity semantics. Update Boundaries §6 to reflect the mandatory occurrence anchor in §2. Policy §6 should identify the Solution Architect as adjudicator. [Policy §§6–7][p-correspondence] · [Framework §§23A–24][f-refinement] · [Boundaries §6][b-release] |
| Policy §4 and §6.1, Framework §23A, Boundaries metadata | Update current Policy–Boundaries, Policy–Framework, Framework–Policy, Framework–Boundaries and Boundaries–Policy links to the companion revision in the final candidate. Retain the reviewed-set revision identities, correct immediate predecessor links and Candidate 002 provenance. The unversioned Framework source remains an explicitly unresolved historical locator. [Policy §§4–6][p-correspondence] · [Framework metadata and §23A][f004] · [Boundaries metadata][b004] |

## 3. Decisions required before BL-0010 assignment

| Effect on BL-0010 | Decision for the Solution Architect |
| --- | --- |
| **Blocks authoritative assignment and grant resolution** | Define how a trusted human Identity and credential association leads to the selected Role and applicable profiles. Reconcile that with direct Criteria, AuthorisationRoles, PolicyVocabulary, Policy and mandatory client/filter applicability. Clarify the prior Passport’s status on Role switching within a session and across concurrent sessions. Role withdrawal revocation is already decided. Define what makes a composed reference set authoritative, including required scope, version, completeness and rejection of unresolved dependencies. [Policy §§3.2 and 3.5][p-lifecycle] · [Framework §§10 and 24][f-role] · [Runtime vocabulary membership][vocabulary] |
| **Blocks Passport and JVM-local enforcement contract** | Specify the authority resolved by a Passport reference, the coherent version to which each determination is attributable, and how Themis derives or otherwise satisfies the named positive PEP-Criteria and PEP-Context obligations. Clarify when the local Themis PDP can establish a new, renewed or replacement context and when authority must be obtained before the operation proceeds. Preserve sufficient valid in-flight authority and G01 identity-only delegation. [Passport Principle][passport] · [PEP-Context][pep-context] · [Valid context][valid-context] · [New context][new-context] · [G01 §4][g01] |
| **Blocks Satellite validity and recovery semantics** | Define required dependency closure of the relevant subset, including nested items, assignments, revocation, vocabulary and context definitions where applicable. Establish what constitutes successful authoritative synchronisation, including an unchanged indicator and newly encountered Passport dependencies. Define when the validity window starts and resets and what happens after a failed poll, detected change with failed refresh, rejected incompatible update or expiry. Decide when new checks in an in-flight activity need fresh authority while preserving earlier authorised effects. Known invalid authority cannot grant. [Policy §§3.1 and 3.5][p-lifecycle] · [Framework §§17 and 23B][f-decisions] · [Revocation][revocation] |
| **Blocks evaluator and interface acceptance on the affected paths** | Define the minimum trusted selector facts, accepted action/function/READ distinctions, effective IU compartment/classification binding, exceptional additional-adjudication trigger and required outcomes. Set the minimum shared meaning and validation of explicit unrestricted envelopes and executable validity bounds. Leave class layout, encoding within the agreed contract, timing implementation, cache design and algorithms to Junie. [Framework §§6–7, 16–17][f-requirement] · [Policy §§3.2 and 3.4][p-passport] · [Boundaries §§5–6][b-defaults] · [Software Development Praxis §5][software-autonomy] |
| **Blocks test bootstrap and recovery acceptance** | Identify the minimum trusted test configuration, identity and policy inputs and who establishes usable authority after loading or reloading. Require evidence that the service cannot grant before that authority exists and that the dataset loader remains separate from runtime startup and PAP authority. Carry durable Mneme/Mnemosyne transition forward as a later dependency. [Policy §3.6][p-bootstrap] · [Framework §23B][f-decisions] · [Configuration and Governance][cg] |

A concrete case for adjudication is a Satellite that receives a changed
indicator after a Role withdrawal, then fails to load the replacement subset.
Central can remain reachable, so the disconnected limit alone does not
establish the last valid instant for a new PERMIT. The final candidate needs
an explicit outcome for this case and for its counterpart where the failed
refresh results from an unsupported nested item. It also needs to distinguish
an already sufficient, still-valid PEP-Context from an attempt to derive new
authority from the older policy. [Policy §§3.1 and 3.5][p-lifecycle] ·
[Valid context][valid-context] · [New context][new-context]

Before assignment, resolve the exact backlog revision, source and accepted
software predecessor or first-baseline disposition under the Software
Development Praxis. This is a delivery authority decision separate from the
evaluator contract. The numeric poll interval and validity period belong to
release configuration within the adjudicated semantics. Advanced interval,
recurrence, geographic and logical-location comparison, executable blocking
and relationship-graph adjudication remain deferred. [Software Development
Praxis §§2–3][software-ids] · [Boundaries §6][b-release]

## 4. Consequential delivery corrections

| Artefact | Proposed for separate review |
| --- | --- |
| **BL-0010 — Themis Policy Repository Framework** | Replace the mask-map contract and AC-3/AC-4 with the reviewed complete-item semantics, trusted inputs and observable enforcement outcomes. Revise AC-1/AC-5 around the agreed authority and filter interfaces while keeping downstream integrations deferred. Align AC-2/AC-6 and recovery evidence with repeatable H2 load, activation, restart and re-establishment of test authority. Use synthetic policies to verify startup registration, local enforcement, version and assignment resolution, full refresh and stale/withdrawn/unsupported cases under the adjudicated contract. Keep the generic machinery independent of FHIR R4 vocabulary. [BL-0010][bl10] |
| **BL-0011 — Themis Policy Vocabulary** | Replace AC-2–AC-5 mask-map and missing-qualifier assumptions with governed mnemonic, complete item, explicit wildcard, applicable Policy/Client and profile/assignment examples. Provide initial FHIR R4-informed additive content and version/provenance evidence. Keep any blocking examples representational or rejection-only. Use BL-0010’s generic contract for evaluation. [BL-0011][bl11] |
| **Roadmap and convergence plan** | Add the planned `software-0.0.0` Themis foundation with BL-0010/0011 and the development/test qualification. Relink Logging to BL-0012 under `software-0.0.1` and correct both next-review pointers. Track governed runtime Themis bootstrap and durable persistence before the respective operational claims. Keep Architecture `1.1.26`, software planning labels, accepted software history, capability releases R1/R2/R3 and the integrated `Harmonia-Software-R0.5.0` distinct. [Roadmap][roadmap] · [Convergence plan][convergence] · [Software Development Praxis §2][software-ids] |
| **BL-0012 dependency check** | Preserve Logging delivery, acknowledgement and independent diagnostics. Confirm AC-6 identifies the actual governed runtime security path and the bounded uses of fixtures. The H2 development/test path cannot by itself establish the runtime bootstrap condition for Logging. If that condition remains unavailable, report the dependency before operational acceptance. [BL-0012][bl12] · [Logging diagnostics][logging] |

## 5. Recommended final review and verification

After adjudication, consolidate the decisions at their owning sections and
issue coordinated successor revisions. Give the final review examples that
distinguish a whole same-item alternative from cross-privilege recombination,
explicit universal scope from a missing required fact, role switching from
role withdrawal, and an already valid in-flight context from one needing
fresh authority. Include a changed or newly relevant subset, a rejected or
interrupted refresh, nested unsupported blocking, H2 restart and reload, and
separate H06, H07, H09 and READ consequences. These are conformance examples
for the reviewed contracts. Junie retains the internal implementation.
[Policy §§3.3–3.6][p-execution] · [Framework §§23A–B][f-refinement] ·
[G03 §4][g03] · [Software Development Praxis §5][software-autonomy]

The review used bounded Continuum element reads, the six draft files and
Candidate 002, and checked correspondence with G01/G03, TopicMask, the
backlogs and delivery guidance. The bounded repository ArchUnit Maven command
(`timeout --kill-after=10s 120s mvn -o -B test -pl paradeigma/paradeigma-test -am '-Dtest=*ArchitectureTest' -Dsurefire.failIfNoSpecifiedTests=false`)
exited successfully with “No tests to run” in `paradeigma-test`. No ArchUnit
coverage was established.

This report is the sole new deliverable. The existing drafts, prior report,
backlogs, roadmap, accepted Architecture, source code and tests were
preserved. The review has offline standing. It initiated no implementation,
HCRL, ADD, RAD or ArchiMate incorporation, commit, push, merge or pull
request. [Architecture Review Praxis][review-praxis] · [Change Provenance][provenance]

[release]: ../../../architecture-release.json
[c2]: Themis-Authorisation-and-Boundaries-Candidate-002-Reconciliation-Report.md
[c2-findings]: Themis-Authorisation-and-Boundaries-Candidate-002-Reconciliation-Report.md#1-disposition-of-previous-findings
[p003]: DRP-Themis-Policy-Encapsulation-and-Adjudication.Draft.000.003.md
[p004]: DRP-Themis-Policy-Encapsulation-and-Adjudication.Draft.000.004.md
[f003]: DRP-Authentication-Authorisation-Framework.Draft.000.003.md
[f004]: DRP-Authentication-Authorisation-Framework.Draft.000.004.md
[b003]: DRP-Harmonia-Temporal-and-Location-Boundaries.Draft.000.003.md
[b004]: DRP-Harmonia-Temporal-and-Location-Boundaries.Draft.000.004.md
[p-items]: DRP-Themis-Policy-Encapsulation-and-Adjudication.Draft.000.004.md#3-adjudication-complete-profile-items-not-independent-masks
[p-strategies]: DRP-Themis-Policy-Encapsulation-and-Adjudication.Draft.000.004.md#31-strategy-allocation-by-capability-release
[p-passport]: DRP-Themis-Policy-Encapsulation-and-Adjudication.Draft.000.004.md#32-passport-and-local-themis-agent
[p-execution]: DRP-Themis-Policy-Encapsulation-and-Adjudication.Draft.000.004.md#33-security-decision-consequences-at-owned-execution-points
[p-defaults]: DRP-Themis-Policy-Encapsulation-and-Adjudication.Draft.000.004.md#34-adjudication-and-default-envelope-decisions--2026-12-02
[p-lifecycle]: DRP-Themis-Policy-Encapsulation-and-Adjudication.Draft.000.004.md#35-passport-role-selection-and-policy-subset-lifecycle--2026-12-02
[p-bootstrap]: DRP-Themis-Policy-Encapsulation-and-Adjudication.Draft.000.004.md#36-developmenttest-prp-bootstrap--2026-12-02
[p-correspondence]: DRP-Themis-Policy-Encapsulation-and-Adjudication.Draft.000.004.md#6-architectural-correspondence-requiring-codex-adjudication
[p-followups]: DRP-Themis-Policy-Encapsulation-and-Adjudication.Draft.000.004.md#7-codex-reconciliation-follow-ups
[f-requirement]: DRP-Authentication-Authorisation-Framework.Draft.000.004.md#6-authorisationrequirement
[f-criterion]: DRP-Authentication-Authorisation-Framework.Draft.000.004.md#8-criterion
[f-role]: DRP-Authentication-Authorisation-Framework.Draft.000.004.md#10-criteria-and-authorisationrole
[f-pep-context]: DRP-Authentication-Authorisation-Framework.Draft.000.004.md#12-pep-context
[f-outcome]: DRP-Authentication-Authorisation-Framework.Draft.000.004.md#13-authorisationdetermination
[f-effective]: DRP-Authentication-Authorisation-Framework.Draft.000.004.md#16-effective-information-security-attributes
[f-validity]: DRP-Authentication-Authorisation-Framework.Draft.000.004.md#17-temporal-validity-and-revocation
[f-delegation]: DRP-Authentication-Authorisation-Framework.Draft.000.004.md#18-delegation--forwarding
[f-refinement]: DRP-Authentication-Authorisation-Framework.Draft.000.004.md#23a-policy-passport-and-shared-boundary-refinement
[f-decisions]: DRP-Authentication-Authorisation-Framework.Draft.000.004.md#23b-subsequent-solution-architect-decisions--2026-12-02
[b-time]: DRP-Harmonia-Temporal-and-Location-Boundaries.Draft.000.004.md#2-temporalboundary--required-representable-forms
[b-location]: DRP-Harmonia-Temporal-and-Location-Boundaries.Draft.000.004.md#4-locationboundary--conceptual-coverage
[b-defaults]: DRP-Harmonia-Temporal-and-Location-Boundaries.Draft.000.004.md#5-exclusioninclusion-and-ownership
[b-release]: DRP-Harmonia-Temporal-and-Location-Boundaries.Draft.000.004.md#6-progressive-delivery-and-open-questions
[themis]: ../../continuum/application/application-component/899d34ec491948b68aad09e507dea6d1.md
[passport]: ../../continuum/motivation/principle/architectural-axiom/284b53f4a3c54acdba9e707124e997b8.md
[distributed]: ../../continuum/motivation/principle/architectural-axiom/172720628fa540928e34b52562c7067f.md
[criterion]: ../../continuum/application/data-object/b5be4886ec77466e860209443a03771b.md
[role]: ../../continuum/application/data-object/bad6431f87bd4bf59645c0962cc219a7.md
[iu]: ../../continuum/application/data-object/c05b7e37278141488ecc90b9a9ef96eb.md
[pep-context]: ../../continuum/application/data-object/90c3f7e03448452baec5c425c34fd77a.md
[pep-criteria]: ../../continuum/application/data-object/7e10287b7e634bce8aa2481eb481bb76.md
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
[place]: ../../continuum/application/data-object/topic/36539e3eee7041e585aa3c5a06424bcc.md
[geolocation]: ../../continuum/application/data-object/topic/771b2e814946401bbe6dd6b4fdd3fb42.md
[location-id]: ../../continuum/application/data-object/topic/5f8299e31ee5410583007473c75d578f.md
[g01]: DRP-Ergon-Authorisation-and-Identity-Delegation.Final.001.md#4-architectural-definition
[g03]: DRP-Harmonia-Processing-Framework-and-Checkpoints.Final.001.md#4-reference-ponos--ergon-processing-route
[topics]: DRP-Topic-and-TopicMask.Final.003.md#4-topicmask-kinds-and-matching
[logging]: DRP-Harmonia-Logging-Architecture.Draft.000.003.md#32-essential-infrastructure-diagnostics
[bl10]: ../../../docs/backlog/BacklogItem-0010-Themis-Policy-Repository-Framework.v000.001.md
[bl11]: ../../../docs/backlog/BacklogItem-0011-Themis-Policy-Vocabulary.v000.001.md
[bl12]: ../../../docs/backlog/BacklogItem-0012-Harmonia-Logging-Initial-Implementation.v000.001.md
[roadmap]: ../../../docs/implementation/harmonia-software-delivery-roadmap.md
[convergence]: ../../../docs/implementation/harmonia-convergence-runtime-integration-plan.md
[axioms]: ../../governance/architectural-axioms.md
[software-ids]: ../../governance/software-development-praxis.md#2-baselines-and-release-identities
[software-autonomy]: ../../governance/software-development-praxis.md#5-autonomous-implementation-and-escalation
[review-praxis]: ../../governance/architecture-review-praxis.md#1-establish-the-task-and-originating-state
[provenance]: ../../governance/architecture-change-provenance.md#selecting-required-evidence
