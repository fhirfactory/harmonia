<!-- Copyright (c) 2026 Mark Hunter. SPDX-License-Identifier: GPL-3.0-or-later -->

# DRP — Authentication and Authorisation Framework — Draft.000.007

| Field | Value |
| --- | --- |
| Standing | **Proposed conceptual-model replacement**; requires Solution Architect approval and governed architecture reconciliation; NOT an accepted baseline |
| Predecessor | [Draft.000.006](DRP-Authentication-Authorisation-Framework.Draft.000.006.md) |
| Architecture reference | 1.1.26 — existing authority to reconcile, not an assertion of incorporation |
| Proposed increment | `software-0.0.0` — Themis Foundational Services (development/test scope) |
| Related proposals | [Policy Encapsulation Draft.000.006](DRP-Themis-Policy-Encapsulation-and-Adjudication.Draft.000.006.md); [Temporal and Location Boundaries Draft.000.006](DRP-Harmonia-Temporal-and-Location-Boundaries.Draft.000.006.md) |
| Review evidence | [Candidate 003 Reconciliation Report](Themis-Authorisation-and-Boundaries-Candidate-003-Reconciliation-Report.md) |

## 1. Change of architectural model — read first

**This proposal REPLACES the prior authorisation conceptual model.** It is not an additive refinement to a Criterion/Criteria-centred framework. The previous DRP's Topic hierarchy, Criterion-first execution description, role-union formulation and precomputed-permission Passport interpretation are **superseded as proposed design**, subject to reconciliation with governing Architecture 1.1.26. They are preserved in the predecessor for change traceability, not silently carried forward here.

The new primary concepts are `AuthorisationRequest` / `AuthorisationRequestItem` (request-side facts), generated `AuthorisationDictionary` (convenience), `SecurityContext` (policy-side envelope), `AuthorisationConcern`, `AuthorisationPrivilege`, `AuthorisationProfileItem`, `AuthorisationProfile`, governed Role-to-Profile association, a **reference-based Passport**, and `Themis.Central` plus local `Themis.Satellite/Agent` authorisation. Established `Criterion`, `Criteria`, `AuthorisationRole`, `PEP-Context` and `PEP-Criteria` are **reconciliation obligations**, not coequal competing execution models. No change to an accepted Continuum element occurs merely by issuing this proposal.

This DRP states semantic and observable architectural contracts. It does not prescribe Java implementation types, class packaging, tables, polling transport, algorithms or caching internals.

## 2. Authentication and governed identity

Authentication establishes the identity of a person or system through separately provided trusted authentication. It does **not** grant Harmonia authority. Credential management, passwords and MFA remain outside Themis's authentication responsibility.

For a human actor, the proposed authority chain is:

```text
Person <-> Identity.Credential <-> trusted Identity
                                      |
                              eligible Roles
                                      |
                          explicit Role selection
                                      |
                            ONE active Role
                                      |
                      Role -> AuthorisationProfile
                                      |
                              issued Passport
```

A person may be eligible for multiple Roles, but **only one selected Role is active in a Passport**. The Role-Selector is an explicit authentication/session transition. Changing Role requires a newly issued Passport and **irrevocable termination** of the prior Passport. Merely retaining an old copy must never restore its authority. Withdrawal of Role eligibility revokes a Passport issued under that Role, even before ordinary expiry. Auditable history is retained separately from usable authority. Separate simultaneous session and distributed revocation propagation rules must preserve this invariant and are flagged for final adjudication.

System/service identities and the accepted G01 processing-component ID-only delegation contract must be reconciled separately; do not infer that interactive human Role selection applies to machines. A processing-component handoff does not pass a caller's credentials, Passport or PEP-Criteria; Themis establishes the permitted authority at the receiving boundary.

## 3. New authorisation data model

Conceptually (not a mandated Java implementation):

```java
class SecurityContext { // policy envelope; see naming qualification
    List<TopicMask> informationEnvelope;
    List<TopicMask> functionEnvelope;
    TemporalBoundary temporalEnvelope;
    LocationBoundary locationEnvelope;
}
class AuthorisationConcern extends SecurityContext {
    List<Topic> supportedSecurityRequirements;
}
class AuthorisationPrivilege extends SecurityContext { }

enum AuthorisationProfileItemAdjudicationStrategy {
    ADDITIVE_PRIVILEGE_GRANTING,
    SCOPED_PRIVILEGE_BLOCKING
}
class AuthorisationProfileItem {
    String id;
    String name; // governed system-wide mnemonic
    List<AuthorisationConcern> securityConcerns;
    List<AuthorisationPrivilege> grantedPrivileges;
    AuthorisationProfileItemAdjudicationStrategy authorisationItemRole;
}
class AuthorisationProfile {
    String id;
    String name;
    List<String> authorisationPrimitives; // references to items
    List<String> containedProfiles;       // references to profiles
}
```

`AuthorisationProfileVocabulary` identifies recognised mnemonic names. `Policy` governs the association and composition of named definitions; it is not the same as a mnemonic or Profile. Themis PRP governs authoritative definitions, assignments, versions and policy meaning. Governed client/filter applicability remains mandatory. A Java enum alone cannot establish authoritative runtime vocabulary membership.

**Naming note:** the proposed `SecurityContext` here is the *policy envelope* and is not automatically the IU SecurityMetadata, transmitted ThemisSecurityContext, runtime authorisation request, Jakarta SecurityContext or `PEP-Context`. Resolve qualified canonical identity before implementation; do not confuse these sources of trust.

## 3A. Authorisation request — developer-facing model

**The prior `AuthorisationRequirement` hierarchy is replaced as the proposed request data model.** The application asks a question using *facts*, not policy masks, an `AuthorisationConcern`, or an `AuthorisationPrivilege`. Preserve historical `ACCESS`, `CHANGE`, and `FORWARD` intents as architectural correspondence to be reconciled with the requested-function Topic vocabulary, rather than quietly adding extra request fields.

```java
public class AuthorisationRequestItem {
    private Topic targetIUConcept;
    private List<Topic> dataSecurityRequirements;
    private InformationUnitReference targetIU;
    private Topic requestedFunction;
    private Instant associatedInstant;
    private Location associatedLocation;
}
```

This class sketch records the **agreed six fields**, not a mandatory Java signature or constructor. `dataSecurityRequirements` carries the effective security-requirement Topics for the requested data; `targetIUConcept` identifies the relevant kind of information; `targetIU` identifies a specific IU when one exists; `requestedFunction` identifies the requested operation; and `associatedInstant` / `associatedLocation` carry the relevant temporal and location facts. The request reference/context, rather than the boundary objects, establishes which event, locality and location are being evaluated. Themis obtains any *required* additional protected-subject facts from trusted sources. Neither omission nor untrusted caller input is a policy wildcard or authority.

`AuthorisationRequest` conceptually groups a set of `AuthorisationRequestItem` objects. **Every item must independently receive PERMIT** for the grouped request to succeed (AND). If *any* item returns DENY, the grouped operation is denied; missing/invalid authority or INDETERMINATE cannot produce PERMIT, and the originating outcomes remain distinguishable. **An empty set cannot grant authority.** This AND applies to *requests* and is distinct from the OR across complete granting `AuthorisationProfileItem`s on the policy side.

```text
AuthorisationRequest — all items required (AND)
    item 1 --> PDP/PEP --> PERMIT required
    item 2 --> PDP/PEP --> PERMIT required
    ...
Each item: OR across complete applicable additive profile items;
within one item: matching concern (OR) AND matching privilege (OR).
```

### 3A.1 Generated developer dictionary, without restricting direct construction

`AuthorisationRequestVocabulary` is a governed set of **named request definitions**. A generated Java helper `AuthorisationDictionary` exposes discoverable, strongly typed methods which build the corresponding request items. For example, an illustrative method is:

```java
List<AuthorisationRequestItem> items =
    AuthorisationDictionary.AllowPatientDemographicsRead(iu);
```

The method constructs request facts; it does **not** grant permission or select the caller's privileges. It may return multiple items, all of which require PERMIT. Developers **may also construct `AuthorisationRequestItem`s directly**, and direct requests undergo the same Themis validation and adjudication. Generated methods are a convenience rather than an exclusive API or second policy authority.

The **governed vocabulary definitions** are the source for both the developer dictionary and the corresponding named policy definitions/mappings. The initial use case is FHIR R4-informed (resources, interactions, confidentiality/security labels, compartments and related semantics); FHIR vocabulary does **not** automatically dictate Harmonia permission meaning. Generate/verify corresponding dictionary methods from the governed definitions to avoid independently maintained names and version drift. This initial governed content belongs in **BL-0011**, while generic request evaluation, validation and interfaces belong in **BL-0010**. Generated code shape and build integration remain Junie's engineering choices within this correspondence contract.

### 3A.2 SecurityMetadata binding and immutable IU requirement semantics

Calliope currently represents an IU's `SecurityMetadata` as an immutable `NavigableSet<Topic> requirements`. It stores security requirements without assigning their authorisation meaning. `SecurityMetadata.none()` denotes **no IU-specific requirements recorded**, not an unrestricted resource or an implicit grant. Themis, not Calliope, determines whether an operation against the IU is permitted.

The `AuthorisationRequestItem.dataSecurityRequirements` list makes the applicable data requirements visible to the concern matcher. A matching concern MUST support **every** effective requirement, within that **single concern**; other contexts or concerns cannot contribute missing elements. For a referenced IU the Themis-controlled enforcement path must obtain or validate the IU's effective security metadata independently of potentially manipulable caller request fields. Dictionary-built and manually built requests are subject to **identical** validation; any mismatch, unknown requirement, unverifiable IU state, or missing mandatory metadata cannot produce PERMIT.

An authorised addition to IU security requirements cannot broaden access. Subsequent checks require the expanded set, and will be denied unless a complete applicable policy concern supports it (along with all other established checks). Existing Themis-Krites adjudication of **all proposed IU security-metadata changes** (including additions, reductions and replacement) remains a distinct precondition; neither a generated dictionary nor an ordinary request grants authority to alter labels.

**Open for review:** exact lifecycle/authority for fetching current IU metadata and validating its identity, revision and label version; matching canonical Topic versions; and complete required request facts for pre-persistence or IU-less operations. These are not grounds to invent bypasses or force prior IU READ authorisation merely to enforce metadata.

### 3A.2 Enforcement and trusted facts

At a Checkpoint or in developer code, the component submits a Passport and a request (or request items) to the JVM-resident Themis agent. The registered authorisation context identifies an expected class of security question; the actual request supplies its facts. `InformationUnitReference` is **not** proof that the caller can read the referenced IU. For an existing protected IU, Themis must establish the authoritative `SecurityMetadata.requirements` and bind/verify them against the request item’s `dataSecurityRequirements`; the caller may not omit or downgrade labels to obtain a grant. Metadata inspection for this purpose is part of trusted enforcement, not a prior ordinary READ permission. For a request without a target IU, the source and completeness of declared requirements must be validated under the applicable governed request-context contract. A client-supplied `Topic` or IU reference cannot bypass mandatory client/filter applicability or trusted identity/scope validation.

**Review questions, not invented answers:** exact optionality/validation of individual fields; the source and trust authority for an `associatedInstant` or `associatedLocation`; how governed ACCESS/CHANGE/FORWARD intentions map to `requestedFunction` Topics; and whether the generated method returns a list directly or an `AuthorisationRequest` wrapper in the eventual Java API. None permits default-to-PERMIT handling of incomplete applicable authority.

## 4. Complete-item R1/R2 decision semantics

For a trusted `AuthorisationRequestItem` `R`, each **complete `AuthorisationProfileItem`** is the atomic unit evaluated for additive granting. Its `securityConcerns` determine *applicability*; its `grantedPrivileges` determine *authority*. Both must be satisfied by the same request. The following combination semantics are explicit:

| Level | Semantics |
| --- | --- |
| TopicMasks inside one information or function envelope | OR (alternative allowed matches) |
| The four envelope dimensions inside a `SecurityContext` | AND (each explicit constraint must match) |
| Security requirements within a matching `AuthorisationConcern` | ALL request `dataSecurityRequirements` must be covered by the **same concern** `supportedSecurityRequirements` (subset inclusion, AND) |
| Concerns in an item | OR (any complete matching concern establishes applicability) |
| Privileges in an item | OR (any complete matching privilege suffices for authority) |
| Concern applicability versus privilege match | AND |
| Distinct additive profile items, including those reached through nested profiles | OR **across complete item outcomes** |

```text
ItemGrants(item, request)
  = AnyCompleteConcernMatches(item, request)
    AND AnyCompletePrivilegeMatches(item, request)

PERMIT(request)
  = AnyCompleteApplicableAdditiveItemGrants(request)
    AND RequiredAuthorityIsValidAndComplete
```

The security-requirement coverage check is an additional conjunct of a *complete concern* match: `concern.supportedSecurityRequirements` must contain all effective `request.dataSecurityRequirements` (with governed Topic identity/version semantics). For example, requirements `{A, B, C}` match concern support `{A, B, C, D}` but not `{A, B}`. Neither two separate concerns each covering only part of the set nor concerns from different items can be merged. Empty verified IU requirements impose no additional IU-specific restriction but never constitute a PERMIT; absent, unknown or unverified requirements must not be silently treated as empty.

Conjunction of conditions is expressed **within one concern/context**, not by placing multiple conditions into separate alternative concerns. It is permitted to offer multiple alternatives within a single item; this intentionally makes each concern applicable to the item's privilege alternatives. No engine may mix dimensions from **different** items to create a grant. For example, a Compartment A + READ item and a Compartment B + WRITE item do not imply A + WRITE. If the policy author needs narrower same-item correlation, author a narrower concern/privilege or separate items; do not silently add hidden pairing rules.

**Explicit default construction:** a new policy envelope provides an intentionally universal/wildcard value for each of its four dimensions. This is a semantic default, not permission to silently repair incomplete authored, received or persisted policy data. Universal `TopicMask` follows its governed semantics (including non-null Topic matching). An empty, missing, malformed or unsupported authored envelope must never silently become unrestricted. Wildcards relax a *policy dimension* only; they do not establish identity, action, effective IU classification/compartment or any other mandatory trusted fact. Exact temporal/location universal representations require Core Object review.

The request's governed authorisation intent (`ACCESS`, `CHANGE`, `FORWARD`) is separate from READ/UPDATE/TRANSMIT and from function name/scope. Bind those selectors to trusted request and protected-subject facts; never treat an untrusted caller-supplied mask as established authority.

**R1/R2 executes `ADDITIVE_PRIVILEGE_GRANTING` only.** The information model also represents `SCOPED_PRIVILEGE_BLOCKING` for later use. An applicable policy closure containing unsupported blocking, even through nested profiles, is rejected as unsupported and **cannot yield a PERMIT or a positive local projection**. Future block-overrides semantics are not R1/R2 execution requirements.

A complete, supported authoritative evaluation with no granting item yields **DENY**. Missing/unavailable required authority yields **INDETERMINATE** or a separately identifiable invalid/unsupported outcome, never an implicit PERMIT. Do not conflate policy DENY with failed transport, unsupported policy or operational failure.

## 5. Authorisation assignment, Passport and reference resolution

The governed association `AuthorisationMap<Role, AuthorisationProfile>` associates the **selected active Role** with applicable profile references. A Passport is an identity-bound **reference to applicable profiles**, not a flattened collection of privileges or precomputed Boolean decisions. It carries or resolves enough identity, active Role, assignment, provenance and validity information to establish that the referenced profile set is authoritative for that request.

A Passport normally remains usable through policy *definition* changes: its references resolve to **CURRENT authoritative definitions**. It must not accumulate other eligible human Roles. Role switching irrevocably terminates the prior Passport, and removal of the selected Role's eligibility revokes the Passport. A Passport's apparently valid expiry does not override known revocation.

`CURRENT` is not a blind live name lookup. Local resolution must use a **coherent, complete, previously authoritative policy snapshot**, including nested profiles, the applicable policy/vocabulary, assignment and client scope. No missing, ambiguous, cyclic, incompatible or unsupported required dependency can be treated as a grant. Snapshot identity and effective version/authority provenance must accompany decisions and local enforcement evidence.

### 5.1 Governing Continuum correspondence — explicit design change

The accepted Passport Principle calls for preconstructed effective authorisation capability, potentially available by governed reference; existing `PEP-Context` and positive `PEP-Criteria` were described in terms of derived permissions. **Under the new model, a preconstructed *selection of applicable profile/item names* is the proposed effective reference/projection**, while locally resolved governed definitions supply their complete semantics. A `PEP-Criteria` representation as a named selection of complete items is a **candidate interpretation**, not yet an accepted replacement of Continuum definitions. The derived set, its scope and its provenance must remain identity-specific and verifiable.

Do **not** implement both a flattened privileged-criteria evaluator and an independent profile-item evaluator merely because both appear in historical DRPs. The implementation contract is the new reference-based model *once formally reconciled with the approved Passport and distributed PEP Principles*. Whether the existing canonical `PEP-Criteria` / `PEP-Context` names can directly represent this selection, or require an explicit amendment, is a **blocking Architecture Review decision**. Do not misstate this unresolved contradiction as already accepted.

Direct Criteria and previous `AuthorisationRole` assignment semantics are **not automatically additional additive sources** for human Passports. Their authority, conversion, and any legacy compatibility must be explicitly adjudicated against the new single-active-Role model. Identity, role, profile and client bindings are distinct; the selected Role does not grant authority without a valid governed mapping.

## 6. Themis subsystem — Central and Satellite/Agent

**Themis** denotes the collective subsystem, not just one process:

- `Themis.Central` provides authoritative PRP/PAP/PDP functions and serves governed policy snapshots and change indicators.
- `Themis.Satellite/Agent` resides in the component JVM and supplies Themis-owned local PEP/PDP functions. The host must not independently reinterpret policy.

Components **explicitly register** their known authorisation contexts with their local agent during startup; compile-time awareness is helpful but neither automatic discovery nor a mandatory build-time source of truth. A governed operation cannot proceed until its required security check is registered and usable. Registration declares questions, **not privileges**.

The local agent derives the policy subset it needs from **both registered contexts and Passports it encounters**. A new Passport or changed context may require additional authoritative definitions before a permit is possible. The agent obtains only its relevant **dependency-complete subset**, not the repository as a whole. Dynamic IU/message requirements may trigger exceptional additional adjudication; a missing required subject fact or definition produces no grant.

### 6.1 Synchronisation and disconnection

Default mechanism: **periodic poll of Central's change indicator → if changed, download the entire relevant subset → validate its complete dependency closure → atomically activate**. This is a pull/refresh-all approach, not proactive push, delta updates or globally coordinated activation. The polling interval and maximum disconnected-validity period are **Harmonia release configuration items**. A failed retrieval cannot leave a partially installed policy set.

An agent may use its **last established valid authoritative snapshot while disconnected**, subject to its configured maximum disconnected-validity period, policy expiry, Passport validity and known invalidation/revocation. Successful authoritative synchronisation, not mere reconnection, re-establishes currency. A current-but-locally-unresolved Passport dependency cannot be permitted using an incomplete subset.

**Still requiring explicit adjudication:** If Central is reachable and reports a *changed* policy snapshot but the required replacement cannot be obtained, validated or activated, the old snapshot is known not to be CURRENT. The disconnected-validity clock alone does not decide whether *new* PERMITs are lawful in this connected-but-stale state. Until decided, the conservative conformance rule is **no new PERMIT based on that known-stale subset**, while already authorised effects and any separately valid in-flight enforcement context are assessed under their distinct accepted continuity constraints. This is a proposal for safe interim review, not a claim that the final grace/activation contract is accepted.

Revocation of Role eligibility and irrevocable Role-switch Passport termination must be enforceable against retained old Passport copies. The precise revocation propagation/acknowledgement and concurrent-session representation remain a bounded architectural question, not permission to ignore revocation during an outage.

## 7. Behaviour at enforcement boundaries

Developer-facing conceptual call: `SecurityCheckHere(Passport, AuthorisationRequest)` (or its item-level equivalent), implemented by a Themis-injected local agent, not application-built adjudication. The developer or owning framework must define what occurs when the governed operation is blocked, deferred or fails. A DENY, INDETERMINATE, invalid policy and operational failure are distinguishable.

In **Ergon**, framework-owned Apache Camel Route Checkpoints concentrate the normal authorisation decisions. The inbound admission PEP and outbound release/handoff PEP are separately governed. Authorised result establishment/persistence is **not retroactively invalidated** solely because a later outbound release check fails. Additional READs within `Ergon.process()` require prior authorisation and application-specific handling; the data-serving component retains its own PEP. Preserve the G01 ID-only processing handoff and existing G03 H02/H06/H07/H09 outcome distinctions. Kleio/Audit and Assurance observe required evidence without becoming the policy authority.

The same allocation principle applies to Petasos routing/FORWARD and Kybernetes operational-participation boundaries. Local Themis adjudication does not transfer ownership of those host operations to Themis.

## 8. Shared temporal and location boundary concepts

`TemporalBoundary` and `LocationBoundary` are reusable Calliope/Core Object constraints, **not Themis-owned policy engines**. A containing/reference object chooses which event/observation/request time or which location is tested, and supplies the LOCAL/CENTRAL temporal interpretation. Inclusion/exclusion and how boundaries compose are consumer decisions. Preserve the seven grouped temporal forms and reuse Place/Geolocation concepts according to [Boundaries Draft.000.004](DRP-Harmonia-Temporal-and-Location-Boundaries.Draft.000.004.md).

The model may represent richer temporal/location predicates, but R1/R2 does not thereby acquire recurring-time, geographic, client-origin, relationship-graph or scoped-blocking execution. Unsupported required constraints prevent a grant. Basic expiry and authority validity must remain enforceable.

## 9. Development/test bootstrap and delivery

In `software-0.0.0`, Themis PRP's storage contract may be demonstrated using **in-memory H2**. A **discrete, repeatable Policy Dataset Loader** initializes/refreshes H2 from a governed development/test dataset; the loader is not a runtime PAP and does not issue real production authority. This is **non-durable initial testing**, not a claim that operational PRP durability or production trust bootstrap is complete. The eventual Mneme/Mnemosyne persistence transition is a later dependency. Verify denial before trusted initial activation, after restart before re-establishment, and when required policies are missing.

BL-0010 owns generic model/framework, policy resolution, Themis services, local-agent contract, test persistence and conformance. BL-0011 owns initially FHIR R4-informed governed policy vocabulary **and AuthorisationRequestVocabulary**, including the generated developer-facing dictionary contract, not the evaluator framework. Both backlog items currently retain the superseded mask-map contract and require separate updates **after** architectural approval. BL-0012 is Logging; roadmap and convergence pointers must be corrected separately. No implementation, backlog rewrite or baseline incorporation is authorised by this DRP.

## 10. Architecture correspondence and validation register

The following is a **semantic validation against the architectural requirements identified in Codex's Candidate 002/003 evidence and previous DRPs**, not a claim of direct re-validation of every individual Continuum element in the repository. Codex must verify actual element standing and source text before incorporation.

| Existing authority / guidance | Replacement-model treatment | Disposition |
| --- | --- | --- |
| Authentication is separate from authorisation | Trusted identity and credential proof separated from Role/Profile authority | Preserved |
| Themis PAP / PRP / PDP ownership; distributed Themis PEP | Collective Central/Satellite functions; host controls its operation | Preserved with explicit locality |
| ACCESS / CHANGE / FORWARD not reducible to CRUD | Distinct intent versus function and information operation | Preserved |
| Positive Criterion correlation, default deny | Complete-item correlation, explicit AND/OR and no unmatched grants | Proposed replacement; positive enforcement correspondence requires approval |
| Approved preconstructed Passport effective capability | Identity/Role/profile references plus governed snapshot and named selection | **Blocking reconciliation** with Passport Principle |
| PEP-Context and PEP-Criteria established in Continuum | Named-item candidate projection; no flattened permission duplication | **Blocking reconciliation** with canonical representations |
| AuthorisationRole and direct Criteria assignment | Not implicitly combined across human Roles; legacy scope unresolved | **Blocking adjudication** |
| Valid in-flight context during PDP outage | Last valid bounded local state, separate from new/renewed context | Preserved, with connected-but-stale decision outstanding |
| Invalid/unknown required IU security attributes | No implicit wildcard/permissive match | Preserved |
| G01 caller-ID-only delegation; G03 Ergon checkpoints | Caller ID only; inbound, processing, persistence, outbound outcomes distinct | Preserved |
| Negative Criteria constraint | Both strategies representable, blocking evaluation deferred beyond R1/R2 | Proposed model extension; activation safely rejects unsupported cases |
| Calliope/TopicMask semantics | Governing wildcard/non-null semantics and version-aware references retained | Check exact canonical definitions before implementation |
| PRP persistence authority | In-memory H2 only for development/test; production durability deferred | Staged delivery decision; no operational durability claim |
| Software Development/Architecture Review Praxis | Draft only; no automatic replacement of Continuum authority or implementation scope | Preserved |

## 11. Architectural decisions outstanding before BL-0010 assignment

1. **Critical:** Explicitly adjudicate replacement of the canonical `Criterion` / `Criteria`, `PEP-Criteria`, `PEP-Context` and Passport *semantics* by reference/named-item authority; decide what is retained, redefined, or deprecated. The new model must not run as a second competing authority system.
2. **Critical:** Reconcile the canonical `AuthorisationRole` and direct Criteria assignment rules with selected human Role → Profile, and define authoritative system-identity handling.
3. **Critical:** Set the authoritative definition of effective policy/assignment snapshot identity, composition completeness, client/filter applicability and local PDP re-establishment requirements. The semantic rule (never grant from incomplete authority) is already settled.
4. **Critical:** Adjudicate connected-but-stale policy behaviour and revocation visibility, including a changed indicator followed by failed refresh and irrevocable old-Passport rejection.
5. **Before conformance:** Establish the six request-item fields, authoritative IU `SecurityMetadata` binding and requirement completeness, single-concern all-requirements coverage, trusted selector/fact binding, generated dictionary vocabulary correspondence, grouped-request AND semantics and wildcard/validity interchange semantics necessary for the supported R1/R2 test subset; do not expand deferred engines.
6. **Before dev/test acceptance:** Specify minimum trusted identity/Role/policy fixture and loader activation pathway. Keep production/bootstrap out of initial acceptance.

## 12. Review request and standing

**Requested review:** Treat this as a *replacement conceptual model*, not another iteration of the old DRP's Criterion-first hierarchy. Compare each former authorisation construct to the new model and explicitly recommend **retain / redefine / replace / retire**. Validate it against approved architectural axioms, Passport/PEP Principles, Calliope Core Object and Topic/TopicMask rules, G01/G03 Ergon invariants, and the Software Development Praxis. Provide issue-specific, evidenced conflicts rather than maintaining contradictory semantics for backwards textual compatibility.

**Standing:** Draft for Solution Architect adjudication. No code, implementation authority, Git transition, ADD/RAD/Continuum incorporation or accepted-baseline change.
