<!-- Copyright (c) 2026 Mark Hunter. SPDX-License-Identifier: GPL-3.0-or-later -->

# Themis Authorisation and Shared Boundaries — Peer Reconciliation

**Standing** · Offline peer review for Solution Architect adjudication.  
**Baseline examined** · Architecture `1.1.26`, repository HEAD `1811ae5406902e10d8d47b71c9f7d779a01c6cb5`, and the three supplied working-tree Draft 000.001 files.  
**Disposition sought** · Resolve the authorisation composition and policy-authority boundaries before assigning dependent BL-0010 work. Preserve the additive-only R1/R2 implementation decision and the broader representational model.

## 1. Architectural correspondence

The Continuum is canonical with each element's recorded standing. Themis,
Criterion, AuthorisationRole, PEP-Criteria and PEP-Context carry qualified
Domain05 Step-B standing. The Themis component also carries the accepted
1.1.22 Information Unit security amendment. The approved distributed PEP and
Passport Principles, AX-07, and the qualified accepted G01 Ergon offline
design give stronger authority within their respective scopes. The Themis
and Identity DesignNotes explain source semantics. Their wording supplies
no independent approval of unresolved details.
[Baseline acceptance][baseline-standing] · [Themis][themis] · [Distributed PEP][distributed-pep] · [Passport availability][passport] · [G01][ergon] · [Themis DesignNote][themis-note] · [Identity DesignNote][identity-note]

| Proposed concept | Correspondence and reuse |
| --- | --- |
| Authentication, Identity and authorisation request | Reuse the separately provided Identity.Authentication and trusted human/system Identity. Themis receives trusted identity and derives authority. An AuthorisationRequirement describes the proposed operation and its applicable dimensions. A mnemonic or a credential assertion supplies no Harmonia permission. Preserve the qualified development/test/POC IdP direction without making it a production choice or a dependency of the logical model. [Themis][themis] · [AX-07][security] |
| Policy envelope, Concern and Privilege | A concern identifies what decision is sought or when a policy association is applicable. A privilege expresses the corresponding scoped authority. When a grant becomes enforceable, its complete, governed combination corresponds semantically to a positive Criterion. The proposed policy envelope has a separate role from IU-side SecurityContext, transported `ThemisSecurityContext`, PEP-Context and a Jakarta security context. Calliope's `SecurityMetadata` carries protected-subject requirements. [Criterion][criterion] · [IU metadata][iu-metadata] · [Calliope SecurityMetadata][security-model] · [Repository invariant 6][agents-security] |
| Profile item, Profile, Criteria collection and AuthorisationRole | A profile item is a named policy association. A profile offers policy-side composition and reuse. Existing Criteria collections already nest with additive semantics, and AuthorisationRole is a governed identity-assignment construct. Reuse these semantics and define the mapping from policy composition to assignment and effective Criteria. Neither structural similarity nor the name `Profile` establishes identity with a role or collection. Preserve directly assigned Criteria, human and system assignments, and the distinction from PractitionerCapacity, FHIR PractitionerRole and Business Role. [AuthorisationRole][role] · [Additive containment][additive] · [Themis][themis] |
| Policy, mnemonic and PolicyVocabulary | A mnemonic identifies a governed meaning within the policy system. Vocabulary defines and versions those meanings. Policy uses named definitions and governed associations to establish applicable authority. Client/filter applicability and Identity/role assignments are separate bindings. Reuse Calliope's naming and vocabulary contracts and distinguish Calliope structural definition or governed dataset membership from Themis ownership of policy meaning, association and evaluation. A compiled enum may expose known values but cannot by itself establish current governed membership. [Themis][themis] · [Calliope Models and DataSets][calliope-datasets] · [Runtime vocabulary membership][vocabulary] |
| `Topic` and `TopicMask` | Use the established qualified-path identity, explicit universal kind, containment and version matching for Topic-valued facts. Topic equality excludes entry versions. Use the version-sensitive contract wherever scope depends on a version. Empty or absent policy qualification requires an explicit policy meaning. It does not become a universal mask, and even an explicit universal mask matches only a non-null Topic and grants no authority. [Accepted Topic/TopicMask Final.003 §§1, 4 and 7][topics] |
| PAP, PRP, PDP, Passport and local PEP | PAP administers policy. Themis PRP owns authoritative repository semantics. Themis PDP can determine a request or derive Identity-specific PEP-Criteria for PEP-Context. The applicable preconstructed Themis Passport can be available by governed reference. The exact Passport-to-PEP-Context representation remains open. Hosts prevent the actual operation through Themis-owned PEPs. Petasos enforces its own routing/distribution or FORWARD boundary, Kybernetes its operational-participation boundary, and Ergon its pre-processing and pre-release boundaries. Operational permission, routing eligibility and Themis authorisation remain distinct. [Themis][themis] · [PEP-Context][pep-context] · [PEP-Criteria][pep-criteria] · [Passport DRP, candidate][passport-draft] · [G01][ergon] · [Kybernetes offline DRP][kybernetes] |
| Temporal and location primitives | Reuse shared Calliope value semantics and existing temporal facts or Place concepts where their meanings fit. Add a reusable constraint description only where the existing concepts fall short. A consuming contract selects the subject, facts and authority for evaluation. Calliope supplies representation and validation. Themis owns the authorisation use of those facts. [Calliope Models and DataSets][calliope-datasets] · [Temporal basis][temporal-basis] · [Place][place] |

## 2. Confirmed decisions

- Authentication establishes trusted Identity. Themis owns policy decision and
  enforcement semantics. Distributed PEPs apply the appropriate, current
  authority at the operation boundary. Kleio retains authoritative audit.
  Passport or PEP-Context is operational authority, while an IU carries its
  own security requirements. G01 processing-component delegation carries the
  caller's ID, with Themis resolving permitted authority in trusted context.
  FORWARD authority and provenance of originating and acting identities still
  apply. [Security axiom][security] · [G01 §§4 and 7][ergon] · [FORWARD constraint][forward]
- Complete applicable granting Criteria combine by logical OR. Applicable
  dimensions inside a Criterion are conjunctive. Preserve authoritative
  action, information compartment/classification, function name/scope and
  required context. `ACCESS`, `CHANGE` and `FORWARD` describe authorisation
  intent distinct from CRUD, search, transport or a FHIR interaction code.
  [Themis][themis] · [Criterion][criterion] · [Additive containment][additive]
- With a valid, sufficient context and supported policy, no complete grant
  means DENY. An unavailable authoritative determination remains
  INDETERMINATE and the affected action fails closed. A valid and sufficient
  established PEP-Context can support in-flight enforcement during PDP
  unavailability. When new, renewed or replacement authority is required,
  the affected action waits at that boundary. Expiry, revocation and
  policy/context currency retain distinct meanings.
  [Valid-context constraint][valid-context] · [New-context constraint][new-context] ·
  [PDP unavailability][pdp-unavailable] · [Revocation][revocation]
- Under the supplied Solution Architect decision, the information model
  represents both adjudication strategies. R1/R2 executes only
  `ADDITIVE_PRIVILEGE_GRANTING` and safely rejects unsupported blocking
  semantics. The future meaning of a supported block is confined to its
  matched scope and can override a grant only within that scope. Shared
  boundaries carry constraints. Consumers select the reference circumstance
  and apply policy or other inclusion/exclusion semantics.
  [Policy proposal][policy-draft] · [Boundary proposal][boundaries-draft]

## 3. Conflicts and consequences

| Finding | Effect and adjudication needed |
| --- | --- |
| **Blocking is executable in the draft prose.** Framework §§8, 10, 23 and 23A apply blocking to effective Criteria and conformance. Policy proposal §3 presents a formula and block cases without the R1/R2 qualification. | A reader could implement deny-overrides now or change positive Criterion and PEP-Criteria into negative-capable constructs. The existing Candidate excludes negative Criteria and requires a demonstrated business requirement before introducing such semantics. Treat the latest decision as permission to represent a policy-item strategy and to defer its execution. Record the business justification and reconcile the scope of any future execution with the existing constraint before activation. The drafts' future block cases are model semantics for a later supported release. [Framework][framework-draft] · [Policy proposal][policy-draft] · [Negative Criteria constraint][negative] |
| **Item-level grouping leaves cross-list correlation undefined.** The policy sketch has independent concern and privilege lists, and each has information and function lists. | Example: grants for compartment A with Read and compartment B with Write must yield DENY for A with Write when these are the only applicable grants. A matched concern must not activate an unrelated privilege from the same item. Define explicit associations and within-envelope cardinality/combining rules that preserve the complete tuple through policy composition, PDP derivation and enforcement. OR is across complete eligible grants. The required semantics cannot be delegated to a collection type or left to Junie's choice. [Policy proposal §§2–3][policy-draft] · [Framework §9][framework-draft] · [Criterion][criterion] · [G01 §4][ergon] |
| **The old vocabulary contract cannot safely stand alongside the new one.** Both backlog drafts still use the superseded mnemonic-to-optional-information-mask/ActionMask structure. BL-0010 AC-3 treats absence as unqualified. | An intentionally unqualified information-concept selector can preserve the old intent only if explicitly governed. Omitted, empty, invalid and unknown values must not become a grant. Subject-required compartment or classification still needs governed effective values. Define the correspondence from the old examples to a supported correlated policy association before replacing either backlog contract. [BL-0010][bl10] · [BL-0011][bl11] · [Policy proposal §2][policy-draft] · [Unknown required attributes][unknown-attributes] |
| **Overlapping names disguise different authority and lifecycles.** `SecurityContext` already has IU and runtime meanings. Policy/profile, mnemonic vocabulary and AuthorisationRole are also presented with overlapping roles. | Establish qualified semantic identities before naming or allocating classes. Preserve the distinction between what the subject requires, the trusted requester/operation facts, policy definitions and Identity-specific projected authority. In R1/R2 there is no justification for a second canonical assignable-role model. [IU metadata][iu-metadata] · [Repository invariant 6][agents-security] · [AuthorisationRole][role] · [PEP-Context][pep-context] |
| **The framework's generic delegation language lacks the accepted G01 boundary.** Identity/PEP-Criteria pass-off in Framework §18 could be read as carrying the caller's enforcement material on a processing-component hop. | State the G01 ID-only rule explicitly for that boundary. Themis supplies the applicable PEP-Context separately. Preserve the prior design's open representation/lifecycle questions for other scopes and avoid inferring unrestricted impersonation or authority broadening. [Framework §18][framework-draft] · [Themis DesignNote §12][themis-note] · [G01 §§4, 7 and 9][ergon] |

## 4. Gaps affecting model correctness

### Themis contracts

1. Define profile and mnemonic reference identity, policy/vocabulary versions
   and applicability to a client, Identity and operation. Specify which
   snapshot is authoritative when evaluating a composition, how direct
   assignments and roles contribute, and the treatment of missing,
   ambiguous, cyclic or incompatible references. A partially resolved
   applicable composition cannot be treated as complete authority.
   Responsibility for cycle detection and reference representation within
   the agreed rules remains engineering work. [Policy proposal §§2–3][policy-draft] · [AuthorisationRole][role] · [AX-06, AX-14 and AX-15][axioms]
2. Bind each selector to the trusted fact it matches. An authorisation
   mnemonic and a Client's mandatory Policy Filter do not supply Identity,
   the governed operation, protected-subject requirements or the applicable
   policy set. Clarify composition across clients, policies, direct and
   role assignments, and where the host blocks each operation. Keep required
   container/content/IU facts encapsulated and avoid assuming a single generic
   information identifier can represent all these dimensions. A pathname,
   absent tag, caller-supplied mask or routing/processing permission cannot
   establish authority. [Framework §§6–9 and 14–16][framework-draft] · [Distributed PEP][distributed-pep] · [IU metadata][iu-metadata] · [Host enforcement constraint][host]
3. Preserve decision provenance and currency across Policy → PDP →
   PEP-Criteria → PEP-Context/Passport → enforcement. Define criteria for a
   context's applicable scope, validity and accepted policy source. Preserve
   expiry and revocation even if richer temporal matching is deferred.
   Diagnostic detail must distinguish an invalid or unsupported policy and an
   unavailable authoritative decision from a valid policy's established
   denial. Exact response vocabulary and the mapping at external boundaries
   remain open. [Themis DesignNote §§9–11][themis-note] · [PEP-Context][pep-context] · [Revocation][revocation] · [AX-14 and AX-15][axioms]
4. BL-0010 requires durable policy capture and recovery in `software-0.0.0`,
   ahead of Mnemosyne `software-0.1.1` and Mneme `software-0.1.2`. The
   Continuum permits delegation through Mneme to Mnemosyne Configuration &
   Governance. That describes a compatible authority boundary and supplies
   no early physical persistence assignment. Confirm what governed
   persistence and bootstrap security path is available for the foundation,
   including who establishes initial trusted identity and policy authority,
   revision/currentness and safe recovery. A fixture can verify an interface
   but cannot prove durable authoritative policy or authorise real requests.
   Avoid a second authoritative repository or circular dependence on later
   runtime services. [Themis PRP][themis] · [Configuration and Governance][cg] · [AX-05 and AX-07][axioms] · [Roadmap][roadmap]

### TemporalBoundary

Reuse the distinction between event, observation, persistence, effective and
execution facts already present in the architecture. Calliope
`OriginMetadata.entryInstant` and `ActivityMetadata` supply examples of
specific, attributable instants. `ContentDetail.duration` measures content,
so its presence supplies no policy-window contract. The distributed temporal
consistency Principle and the temporal-provenance and deadline Features
support consistent interpretation and recoverability. None of the inspected
Core Objects supplies the proposed reusable boundary model.
[OriginMetadata][origin] · [ActivityMetadata][activity] · [ContentDetail][content-detail] ·
[Distributed temporal consistency][temporal-consistency] · [Temporal provenance][temporal-provenance] · [Temporal constraint handling][temporal-handling]

| Forms | Semantic definitions needed |
| --- | --- |
| One-off TimeOfDay and one-off DayOfWeek | A clock time alone repeats daily and a weekday repeats weekly. One-off meaning needs a governed date/occurrence or week anchor respectively. Decide what the anchor identifies, what happens when an interval crosses midnight or week-end, and how equal or reversed bounds are interpreted or rejected. |
| One-off Date-Range | Calendar dates differ from instants. Define endpoint inclusion, precision and how the consuming zone interprets a calendar boundary. |
| Ongoing TimeOfDay/DayOfWeek, Date-Range/DayOfWeek/TimeOfDay and Date-Range/TimeOfDay | Distinguish a weekly recurrence from date-bounded weekly or daily recurrences. Define the anchor/day for an overnight window and whether the date range bounds eligible starts or all included instants. Preserve cross-midnight, week-boundary, leap-day and daylight-saving gap/overlap cases as explicit semantic questions. |
| EffectiveStart/EffectiveEnd and EffectiveStart/Period | Distinguish two absolute endpoints, elapsed duration and a calendar-relative period. The same start plus one calendar day and plus 24 elapsed hours can produce different endpoints across a clock change. Define which meaning is representable, including endpoint and invalid interval treatment. |

Keep the tested occurrence selector and `LOCAL`/`CENTRAL` frame outside
the boundary. The consuming contract must identify which locality or central
authority supplies the zone, the authority for the time fact and what happens
when the zone or reference fact cannot be established. A host default zone
is insufficient for consistent cross-node decisions. Core Object review
should settle the logical form discriminators and information required to
preserve their meaning in interchange. Recurrence evaluation, scheduling
and domain-specific anomaly algorithms can remain deferred. In authorisation,
unknown or unsupported required facts cannot default to an unrestricted match.
[Boundary proposal §§2–3 and 6][boundaries-draft] · [Temporal basis][temporal-basis] · [Distributed temporal consistency][temporal-consistency]

### LocationBoundary

Reuse `Place`, `Location`, `Geolocation`, `LocationIdentity` and
`LocationClassification` for their existing meanings. Geolocation covers
position, address and geofence concepts. LocationIdentity supplies
authority-qualified place identifiers. These concepts can describe physical
places and areas and some logical facilities or sites, but they do not
establish a generic runtime node/deployment-domain mapping, an asserted
client location's trust, or a point/area containment decision.
`InformationCoordinates.InformationLocation` is logical resolution.
`OriginMetadata` records system, component and entry-time facts. Neither is
automatically client origin, information-origin geography or execution location.
[Place][place] · [Location][location] · [Geolocation][geolocation] · [LocationIdentity][location-identity] · [LocationClassification][location-classification] · [LocationContextAccuracy][location-accuracy] · [IU metadata][iu-metadata] · [Calliope InformationCoordinates][coordinates] · [OriginMetadata][origin]

Separate the constraint (area, qualified logical place or permitted precision)
from the observed location and its evidence (subject, source, relevant time,
precision and reliability). Provenance for the boundary definition is also
distinct from provenance for the observed fact. Settle typed reference and
authority semantics for facilities/sites/nodes/domains, what counts as
unknown or insufficiently precise, and whether a consuming contract can
compare across place types. A stale or untrusted assertion and a known
location outside the scope are different facts. Leave geospatial matching
algorithms and engines outside the Core Object proposal. For an authorisation
constraint, unresolved required location gives no grant.
[Boundary proposal §§4–6][boundaries-draft] · [AX-06, AX-07, AX-14 and AX-15][axioms]

## 5. Implementation release allocation

| Capability | Allocation and verification |
| --- | --- |
| Foundational representation | Represent both item strategy identities and all agreed boundary descriptions. Preserve the distinction between representability and activation. Model round-trip, validation and repository handling are separate claims from runtime support. |
| R1/R2 evaluator | Execute additive granting only, with complete eligible grants and default deny. Validate support before an applicable policy composition contributes to an active evaluation or PEP projection. An otherwise sufficient grant plus a reachable blocking item is a rejection case. Report the unsupported semantics and prevent a PERMIT or positive PEP projection from that composition. Cover nested profiles and unsupported required dimensions. Scope of candidate validation, activation atomicity and recovery/continuation with a still-authoritative prior snapshot remain to be defined. |
| Validity in R1/R2 | Preserve required validity, expiry, revocation and applicable context. Confirm the minimum supported executable temporal subset of the policy and assignment contracts. Reject unsupported conditions rather than treating them as absent. The full boundary representation creates no scheduling or recurrence obligation. |
| Deferred | Scoped-blocking execution is beyond R1/R2 with no release allocated here. Relationship-graph authorisation is separately identified for R3 in the supplied direction. Advanced recurring-time, client-origin and geographic evaluation remain unallocated. No general-purpose policy language, full FHIR Consent, scheduling engine or geospatial engine belongs in this scope. |

`software-0.0.0` and `software-0.0.1` are intended roadmap increments.
`Harmonia-Software-R0.5.0` is the integrated objective. The R1/R2/R3
capability qualifications have their own meaning. A tag or a planning label
does not establish an accepted software baseline or release chronology.
[Roadmap][roadmap] · [Software Development Praxis §2][praxis-identities]

## 6. Recommended corrections by draft

| Draft | Sections and correction |
| --- | --- |
| Authentication/Authorisation Framework 000.001 | §§4–7 and 16 should bind the request dimensions, intent/action vocabulary and effective subject attributes to trusted sources. §§8, 10 and 23–23A should qualify scoped blocking as representable with additive-only R1/R2 conformance and safe unsupported-policy treatment. §§11–18 should preserve projected authority, valid-context continuity and G01 ID-only delegation. Keep §§19–21 at conceptual identity and semantic correspondence level and update §24 with decisions still needed. Recover or qualify the missing historical predecessor locator. |
| Themis Policy Encapsulation and Adjudication 000.001 | §§2–3 should define concern–privilege association and composition, distinguish the competing meanings of SecurityContext, and label the blocking formula and examples as future semantics. Add an R1/R2 criterion proving rejection when an applicable unsupported blocking item accompanies a sufficient grant. §§4–6 should define selector/reference applicability, Themis policy/vocabulary authority and the PRP/PEP/Passport handoffs. Replace the obsolete Framework locator in §6 with the exact reviewed revision. |
| Harmonia Temporal and Location Boundaries 000.001 | §§2–3 should express one-off anchors, endpoint/period meanings and external zone/occurrence authority. §§4–5 should cross-reference existing place and origin concepts and distinguish observation evidence from the constraint. §6 should identify representable forms, unsupported evaluation, and what must be settled before using a boundary to grant authority. Keep both temporal and location consumers responsible for choosing the fact assessed and its governing authority. |

Class decomposition, package placement, storage tables, algorithms,
concurrency and transport encoding remain engineering choices within a
settled architectural contract. Model identity, semantics of missing data,
effective policy selection and any rule that changes the set of granted
requests require architectural disposition.
[Implementation autonomy][roadmap-autonomy] · [Software Development Praxis §5][praxis-autonomy]

## 7. Backlog and roadmap implications

- **BL-0010 — Themis Policy Repository Framework.** After adjudication,
  replace the old shape and AC-3/AC-4 semantics with the governed correlation,
  assignment/context and supported-policy contracts. Keep the generic framework,
  durable PRP contract, PAP/PDP and exposed APIs, and mandatory-client-filter
  interface in scope. Use synthetic vocabulary for generic evidence. Include
  lossless representation of both strategies, negative cross-pair tests,
  default deny and safe rejection of unsupported applicable policy, including
  through nested profiles. Verify denied versus unavailable outcomes and
  current-context enforcement. Confirm the actual persistence/bootstrap
  authority before work that depends on it. Preserve the distinction between
  the generic capability and implementation of downstream hosts.
  [BL-0010][bl10]
- **BL-0011 — Themis Policy Vocabulary.** Replace the old map in the
  foundational vocabulary section and AC-2–AC-5 once the framework contract
  is settled. Use FHIR R4 to inform release content, map named meanings to
  the established Harmonia selectors and facts, and retain source and
  release attribution for effective definitions. Keep released policy
  examples within the supported additive subset. Any illustrative
  out-of-hours, location, relationship or blocking case demonstrates a
  boundary or non-grant, never an executable R1/R2 entitlement. Clinical
  vocabulary and policy content belong here. Framework and persistence
  engineering belong to BL-0010. [BL-0011][bl11]
- **Roadmap and BL-0012.** The current roadmap table omits the intended
  `software-0.0.0` Themis foundation and still names BL-0010 as Logging.
  Both the roadmap link and the convergence plan's next-review link point
  to the absent former Logging filename. Add the agreed Themis foundation
  row and its two backlog references, update current next-review guidance,
  and point Logging to BL-0012 under `software-0.0.1`. Confirm BL-0012's
  applicable Themis contract with the resulting foundation. Its independent
  Local-Logger diagnostics still need an established Themis-governed
  context and remain independent of Logging/Kybernetes permission. Preserve
  accepted software history and defer implementation of other Themis
  integration to its bounded assignments. [Roadmap][roadmap] · [Convergence plan][convergence] · [BL-0012][bl12] · [Logging DRP §3.2][logging-diagnostic]

## 8. Verification and review standing

- Examined all three original Draft 000.001 documents, relevant Themis
  DesignNotes and Passport/Ergon designs, individual Continuum elements and
  their standing, selected Calliope source and accepted Topic/TopicMask
  contracts, the roadmap and BL-0010–BL-0012. Used the manifest as navigation
  and the individual elements for semantic assertions. [Release authority][release] · [Framework][framework-draft] · [Policy proposal][policy-draft] · [Boundary proposal][boundaries-draft]
- Verified the original draft identities and peer-review references locally.
  The unversioned Framework predecessor referenced by the drafts was absent
  from the workspace and reachable Git history checked. The reviewed
  Framework Draft 000.001 and the independent Continuum Criterion/negative
  Criteria sources provide the evidence used here. The two former Logging
  backlog links are recorded in §7 for correction.
- The repository's bounded ArchUnit Maven invocation exited successfully.
  Maven found no test sources or tests to run in the checked module. ArchUnit
  coverage and runtime authorisation conformance remain unverified.
- This report is the only new file from the review. The interconnected
  policy contracts require disposition, so the three draft sources and their
  proposed corrections remain available for review at their existing
  revisions. No corresponding governed HCRL target or iteration was
  established for this peer review. If taken into a governed transition,
  establish that scope and evidence correspondence under the existing Praxis.
  [Review Praxis][review-praxis] · [Architecture Change Provenance][provenance]

[release]: ../../../architecture-release.json
[baseline-standing]: ../register/1.1.7/hcrl-1.1.7-001.complete.md
[framework-draft]: DRP-Authentication-Authorisation-Framework.Draft.000.001.md
[policy-draft]: DRP-Themis-Policy-Encapsulation-and-Adjudication.Draft.000.001.md
[boundaries-draft]: DRP-Harmonia-Temporal-and-Location-Boundaries.Draft.000.001.md
[themis]: ../../continuum/application/application-component/899d34ec491948b68aad09e507dea6d1.md#architectural-content
[distributed-pep]: ../../continuum/motivation/principle/architectural-axiom/172720628fa540928e34b52562c7067f.md#approved-definition
[passport]: ../../continuum/motivation/principle/architectural-axiom/284b53f4a3c54acdba9e707124e997b8.md#approved-definition
[ergon]: DRP-Ergon-Authorisation-and-Identity-Delegation.Final.001.md
[themis-note]: ../../../docs/markdown/05-information-systems-architecture/design-notes/DesignNote-Themis-Authorisation-Model-and-Distributed-Policy-Enforcement.md
[identity-note]: ../../../docs/markdown/05-information-systems-architecture/design-notes/DesignNote-Identity-Authentication-and-Authorisation-Architecture.md
[security]: ../../continuum/motivation/principle/architectural-axiom/5de2ae2c3b794c2d9f3a14efd51d564f.md#architectural-content
[axioms]: ../../governance/architectural-axioms.md
[criterion]: ../../continuum/application/data-object/b5be4886ec77466e860209443a03771b.md#architectural-content
[iu-metadata]: ../../continuum/application/data-object/c05b7e37278141488ecc90b9a9ef96eb.md#current-information-and-operational-allocation
[security-model]: ../../../calliope/src/main/java/net/fhirfactory/harmonia/model/core/information/entity/datatypes/SecurityMetadata.java
[agents-security]: ../../../AGENTS.md#invariant-6-default-deny-security-governance-themis
[role]: ../../continuum/application/data-object/bad6431f87bd4bf59645c0962cc219a7.md#architectural-content
[additive]: ../../continuum/motivation/constraint/d5cfaf6f8c224d1b9769b1edd7c27591.md
[calliope-datasets]: ../../../docs/markdown/05-information-systems-architecture/calliope-models-and-datasets.md
[vocabulary]: ../../continuum/motivation/constraint/872a5f1aa5a44fd4ba68d793c022adf2.md
[topics]: DRP-Topic-and-TopicMask.Final.003.md
[pep-context]: ../../continuum/application/data-object/90c3f7e03448452baec5c425c34fd77a.md
[pep-criteria]: ../../continuum/application/data-object/7e10287b7e634bce8aa2481eb481bb76.md
[passport-draft]: DRP-Themis-Policy-Passport-Enforcement.draft.001.md
[kybernetes]: DRP-Kybernetes-Reference-Architecture.Draft.000.005.md#8-security-privacy-and-integrity
[forward]: ../../continuum/motivation/constraint/5aed12f6540445ed85c1866adbef93af.md
[valid-context]: ../../continuum/motivation/constraint/5a6285eb1a1646e1badd693b8c175f01.md
[new-context]: ../../continuum/motivation/constraint/80629d4c229e4b7095d011bf77d704aa.md
[pdp-unavailable]: ../../continuum/motivation/constraint/8d0e87312d1f4d6f9298843ce840e654.md
[revocation]: ../../continuum/motivation/constraint/462d94a9a14d4eb8a74710fff4b12402.md
[negative]: ../../continuum/motivation/constraint/820e647c43614052aa25e385d6fe1dac.md
[unknown-attributes]: ../../continuum/motivation/constraint/7ea0d91ed25848f4add672ddf08f42a2.md
[host]: ../../continuum/motivation/constraint/80e5d019948b4c16acb510547d7a3ac6.md
[cg]: ../../continuum/motivation/constraint/7cdbc752ca2e4ebf9ee5acff84fd7400.md
[origin]: ../../../calliope/src/main/java/net/fhirfactory/harmonia/model/core/information/entity/datatypes/OriginMetadata.java
[activity]: ../../../calliope/src/main/java/net/fhirfactory/harmonia/model/core/operations/entity/datatypes/ActivityMetadata.java
[content-detail]: ../../../calliope/src/main/java/net/fhirfactory/harmonia/model/core/information/entity/datatypes/ContentDetail.java
[temporal-basis]: ../../continuum/strategy/capability/feature/9fd480ddffa4493287dd4ccfae213550.md
[temporal-consistency]: ../../continuum/motivation/principle/architectural-axiom/ed3e8d7923d14f8cbc6f08d3673248f2.md
[temporal-provenance]: ../../continuum/strategy/capability/feature/57d97c8298db4e7cbc885de71d19d4d7.md
[temporal-handling]: ../../continuum/strategy/capability/feature/a4197faac60e43af82d3624f3169105f.md
[place]: ../../continuum/application/data-object/topic/36539e3eee7041e585aa3c5a06424bcc.md
[location]: ../../continuum/application/data-object/topic/9ee4df4d76864bb1ac90fe1077c56c6f.md
[geolocation]: ../../continuum/application/data-object/topic/771b2e814946401bbe6dd6b4fdd3fb42.md
[location-identity]: ../../continuum/application/data-object/topic/5f8299e31ee5410583007473c75d578f.md
[location-classification]: ../../continuum/application/data-object/topic/3896c910c28646098f0707efe88169ee.md
[location-accuracy]: ../../continuum/strategy/capability/feature/84742d2e91364e67ac72cce991bca3a6.md
[coordinates]: ../../../calliope/src/main/java/net/fhirfactory/harmonia/model/core/information/entity/datatypes/InformationCoordinates.java
[praxis-identities]: ../../governance/software-development-praxis.md#2-baselines-and-release-identities
[praxis-autonomy]: ../../governance/software-development-praxis.md#5-autonomous-implementation-and-escalation
[roadmap]: ../../../docs/implementation/harmonia-software-delivery-roadmap.md
[roadmap-autonomy]: ../../../docs/implementation/harmonia-software-delivery-roadmap.md#implementation-autonomy
[convergence]: ../../../docs/implementation/harmonia-convergence-runtime-integration-plan.md#current-r050-delivery-baseline
[bl10]: ../../../docs/backlog/BacklogItem-0010-Themis-Policy-Repository-Framework.v000.001.md
[bl11]: ../../../docs/backlog/BacklogItem-0011-Themis-Policy-Vocabulary.v000.001.md
[bl12]: ../../../docs/backlog/BacklogItem-0012-Harmonia-Logging-Initial-Implementation.v000.001.md
[logging-diagnostic]: DRP-Harmonia-Logging-Architecture.Draft.000.003.md#32-essential-infrastructure-diagnostics
[review-praxis]: ../../governance/architecture-review-praxis.md#1-establish-the-task-and-originating-state
[provenance]: ../../governance/architecture-change-provenance.md#selecting-required-evidence
