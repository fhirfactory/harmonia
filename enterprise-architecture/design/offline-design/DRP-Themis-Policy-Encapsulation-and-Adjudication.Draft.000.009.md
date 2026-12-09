<!-- Copyright (c) 2026 Mark Hunter. SPDX-License-Identifier: GPL-3.0-or-later -->

# DRP — Themis Policy Encapsulation and Adjudication — Draft 000.009

| Review field | Value |
| --- | --- |
| Standing | Solution Architect-accepted design with the Role, Bootstrap Role and Passport lifecycle amendments. Continuum incorporation remains pending. |
| Predecessor | [Draft.000.008](DRP-Themis-Policy-Encapsulation-and-Adjudication.Draft.000.008.md) |
| Delivery scope | Themis BL-0010/0011 foundation for R0.5.0. The draft backlogs identify the proposed planning label `software-0.0.0`. |
| Integrated objective | `Harmonia-Software-R0.5.0` |
| Architectural reference | `1.1.26` (existing authority; proposed deltas explicitly identified) |
| Source | Successor framework and Solution Architect direction for foundational infrastructure |
| Related backlog | BL-0010 generic framework; BL-0011 release vocabulary; BL-0012 Logging |

Earlier reviews preserve the request-model decision history. The [Candidate 004 independent review][review] preserves the earlier Policy composition and distributed authority findings. The Solution Architect resolved effective composition in [HCRL 1.1.29/001 DR-6](../review/1.1.29/hcrl-1.1.29-001.pending.md#dr-6).

## 1. Purpose and boundary

Define the **Policy Encapsulation Model** and its adjudication semantics,
including the Solution Architect's Role specialisation decision. This is a model/behaviour contract, **not** a mandate
for specific Java inheritance, collection types, persistence schema or API
signatures. It deliberately does not implement the engine.

Themis is a platform service providing pervasive security governance. Themis
owns policy modelling, PAP/PRP/PDP semantics and Themis-built distributed PEP
capability; Petasos and Kybernetes enforce their respective routing and
operational-control boundaries through those capabilities. Internal governed
operations still require appropriate enforcement. Authentication establishes
identity through separately provided standards-based OIDC/OAuth. Keycloak with
PostgreSQL is the default FOSS provider for development, testing and POC. The
integration stays provider-independent, with the production provider uncommitted.
`Themis.Identity` is an optional future facade outside `software-0.0.0`.
Kleio retains audit authority.

## 2. Proposed conceptual model

The following sketch preserves *semantic names and cardinalities* from the
Solution Architect's proposal; precise language constructs are illustrative:

```java
class SecurityContext {
    List<TopicMask> informationEnvelope;
    List<TopicMask> functionEnvelope;
    TemporalBoundary temporalEnvelope;
    LocationBoundary locationEnvelope;
}
class AuthorisationConcern extends SecurityContext {
    List<TopicMask> supportedSecurityRequirements;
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
    List<String> authorisationPrimitives; // profile-item references
    List<String> containedProfiles;       // references to ordinary profiles
}
class Role extends AuthorisationProfile { } // conceptual specialisation
```

`AuthorisationProfileVocabulary` denotes the recognised mnemonic names,
whose values correspond to `AuthorisationProfileItem.name`. An enum was
illustrated by the Solution Architect; the governance and extensibility of the
actual vocabulary representation require confirmation, not an automatic fixed
Java enum requirement.

A `Role` is a specialisation of `AuthorisationProfile` and is the root of effective authorisation. A Role may compose ordinary profiles. An ordinary profile may compose other ordinary profiles. Neither a Role nor an ordinary profile may contain a Role. Ordinary profiles cannot be assigned directly to identities.

Themis governs identity eligibility and Role selection. Every identity-based authorisation requires a Role. External identity-provider claims do not independently confer Harmonia authority.

`Policy` governs named definitions and remains distinct from an item mnemonic. Effective authorisation is resolved from the selected Role through its composed profiles to the complete items. No separate Policy applicability or privilege-selection step participates in that resolution. Client trust and contextual Client Policy Filtering are distinct governance concerns **deferred to R3**; this supersedes the old mandatory-filter execution requirement for R1/R2, pending formal Continuum change. The repository's management of profiles, vocabulary and identities must not collapse distinct identities.

The initial model no longer uses the previously proposed
`Map<String, List<Map<Optional<TopicMask>, List<TopicMask>>>>` as its governing
logical schema. That was an earlier design hypothesis; new terms are
`AuthorisationConcern`, `AuthorisationPrivilege`, and named `AuthorisationProfileItem`.

## 3. Adjudication: complete profile items, not independent masks

**Accepted semantic clarification for this proposal:** the indivisible unit of
additive adjudication is the **complete `AuthorisationProfileItem`**, not each
`AuthorisationConcern` or `AuthorisationPrivilege` separately. Its concerns
collectively determine whether the item applies to the request; its privileges
collectively establish whether that applicable item authorises the requested
operation. Neither list is independently OR-combined with lists from another
item. Each complete, evaluable additive item contributes one grant or no
grant for the request. Unavailable required authority and unsupported policy
retain their separate outcomes and cannot contribute a grant.

After the selected Role composition and its required authority have been
verified, the additive rule is **OR across completed item decisions**:

`PERMIT(request) = EXISTS applicable item WHERE ItemGrants(item, request)`

An example to reject: if item A grants Compartment A + READ and item B grants
Compartment B + WRITE, A + WRITE must **not** become permitted by combining
information from the first with function from the second. The same invariant
applies when nested profiles are resolved, at the PDP and in local enforcement.
The complete item's semantics must remain intact; this does not require a new
concern-to-privilege association class merely to perform OR. Within a complete additive item, each `SecurityContext` matches only when **all four explicit dimensions** match (AND). Alternative `TopicMask` values within an
information/function envelope are OR. Alternative concerns are OR for item
applicability; alternative privileges are OR for item authority. Applicability
and privilege satisfaction are AND. The final OR is across complete item
results, never separately across items' concerns or privileges. A condition
requiring conjunction must be expressed within one concern/context, not
as two separate alternative concerns. This preserves the complete-item
correlation rule and requires conformance cases for same-item combinations.

The proposed request/adjudication chain is:

1. A caller presents a trusted `AuthorisedId.PassportX` and governed request
   `Context` to a Themis-owned PEP/PDP agent in the same JVM.
2. Themis verifies the identity and its one selected Role in the Passport, with
   eligibility and currency established against authoritative facts.
3. Starting from that Role, Themis resolves the composed ordinary profiles to
   complete profile items, preserving correlation.
4. The decision engine evaluates each complete applicable additive item and
   combines complete item decisions by OR.
5. A complete supported evaluation without a grant yields DENY. Missing,
   invalid, unsupported or unavailable required authority cannot grant access.

### 3.1 Strategy allocation by capability release

The **information model represents both** `ADDITIVE_PRIVILEGE_GRANTING` and
`SCOPED_PRIVILEGE_BLOCKING`. **R1/R2 evaluates only additive grants**. Future
support for scoped blocking means a matching block overrides a grant *within
the blocked scope*, but the formula
`AnyApplicableGrant AND NOT AnyApplicableBlock` is **future semantics only**.
The replacement preserves the earlier positive-grant correlation semantics.
The proposed R1/R2 execution unit is the complete profile item.

An R1/R2 policy activation, applicable composition or local adjudication
**must reject an unsupported blocking item**, including one reachable via a
nested profile. An otherwise adequate grant cannot cause PERMIT if the
selected Role composition contains unsupported semantics. Do not interpret
unsupported items as empty, inapplicable, or non-blocking. A required replacement that cannot be verified or activated leaves the Satellite `BLOCKED`. Subsequent disconnection cannot restore the known-invalid or known-stale authority.

| R1/R2 scenario | Required result |
| --- | --- |
| One complete applicable additive grant | PERMIT |
| Two complete applicable additive grants | PERMIT (OR across items) |
| Compartment A + READ item and Compartment B + WRITE item; request A + WRITE | DENY |
| No complete applicable grant | DENY |
| Sufficient grant plus applicable unsupported blocking item (direct or nested) | Reject policy/adjudication; no PERMIT or derived positive authority |
| Required authoritative determination unavailable | INDETERMINATE; fail closed at enforcement boundary |

### 3.2 Passport and local Themis agent

**The Passport identifies the verified Identity and exactly one selected Role.**
It carries or resolves sufficient authority, version and validity provenance
for Themis to verify that binding. The selected Role is the effective
composition root. Central verifies trusted identity evidence and owns eligibility,
selection, issuance, renewal, validity and revocation. Identity-provider claims
confer no independent Harmonia authorisation. The Satellite verifies current
Passport authority and adjudicates locally. The host enforces the decision at
its operational boundary.

The approved Passport Principle describes a preconstructed Themis snapshot
of effective authorisation capability, available by governed reference. The
pending Continuum candidate replaces that interpretation with the verified
selected Role and local adjudication of its composition against the complete
repository replica. A Role name alone does not establish eligibility or
currency. The PEP-Context enforcement boundary remains in scope.
[Passport Principle][passport-principle] · [PEP-Context][pep-context]

A developer uses the conceptual call `SecurityCheckHere(Passport, AuthorisationRequest)`.
The enforcement/adjudication function is Themis-provided through a PEP/PDP
agent resident in the same JVM; it is not a developer-built policy evaluator.

A component **explicitly registers its known authorisation contexts at
startup** with the JVM-resident Themis agent. At startup the agent can resolve
and prepare the governed definitions needed for local adjudication. Runtime
Passport and selected Role composition may then be resolved locally without a
central PDP round-trip per ordinary check, provided the prepared definitions,
Role and profile dependencies and security facts are sufficiently authoritative, current
and valid. Compile-time known contexts facilitate this model but do **not**
imply automatic discovery or implicit registration.

**Registration is not a grant**: it describes potential security questions,
not an identity's privileges. A component must not execute a governed
operation before its required contexts are successfully registered and usable.

Dynamic message/IU security facts can require exceptional additional
adjudication. Such cases are still governed by Themis and cannot bypass an
Information Unit's effective security requirements. If the local agent lacks
a required authoritative fact or current policy, the check does not permit
by default. The governing snapshot and recovery contract is in §§3.5–3.6 and the [successor framework][infrastructure].

Only established valid authority supports disconnected enforcement before
heartbeat timeout. Startup and restart require verified current authority
from Central. Context registration and a local snapshot confer no
independent authority. See §3.5.

[Valid-context constraint][valid-context] · [New-context constraint][new-context]

**Existing architectural correspondence:** `PEP-Context`, `PEP-Criteria` and
Passport are not presumed synonyms. The earlier precomputed-criteria design
must be reconciled to this reference-based Passport/local evaluator model,
including offline continuation with valid prepared authority and the existing
G01 ID-only processing-component delegation rule. No component hop is thereby
licensed to forward a caller's enforcement material.

### 3.3 Security decision consequences at owned execution points

`SecurityCheckHere` is not a bare instruction to do nothing when authorisation
fails. Each consuming component must distinguish PERMIT, policy DENY,
INDETERMINATE authority and operational failure. Unsupported policy and
invalid context require safe rejection under their applicable contracts.
Themis owns decision and enforcement semantics. The host owns the operation's
consequences. A failed check prevents the operation it governs. Separately
authorised output establishment and subsequent release retain their own
outcomes.

Ergon's existing Camel route associates the framework-managed checks with
explicit Checkpoints. The inbound PEP gates admission before
`Ergon.process()` and the outbound PEP independently gates release or handoff.
In G03, H02 and H09 provide evidence of the corresponding PEP outcomes.
The framework withholds the affected operation on denial or unavailable
authority. An additional READ inside `Ergon.process()` requires authorisation
before access and may need processing-specific handling. The serving component
retains enforcement at its operation boundary. Distinguish operational failure,
policy denial and unavailable authority in evidence for retry, audit, Praxis
and Assurance. [G01 Ergon architecture][ergon] · [G03 processing framework][checkpoints]

### 3.4 Adjudication and default-envelope decisions — 2026-12-02

The following **Solution Architect decisions** refine §3 and supersede the
Draft.000.003 open question about within-item matching; they remain proposed
DRP content pending governed review.

- `SecurityContext` combines information, function, temporal and location
  dimensions using **AND**; alternative values within an information or
  function `TopicMask` envelope use **OR**.
- Within one matching `AuthorisationConcern`, **every** concrete, version-qualified `AuthorisationRequestItem.dataSecurityRequirements` Topic must match at least one `TopicMask` from that *same* concern’s `supportedSecurityRequirements`, in addition to all four `SecurityContext` envelope matches. This is AND across requirement Topics and OR across supported masks; exact masks for `{A,B,C,D}` cover `{A,B,C}`, but masks for only `{A,B}` do not. Broad masks intentionally cover future matching requirements and require policy governance. No union across alternative concerns or profile items may satisfy a partial coverage shortfall. Governing `Topic` identity/version matching rules apply.
- Within one `AuthorisationProfileItem`, **any** `AuthorisationConcern` may
  make the item applicable (OR); **any** matching `AuthorisationPrivilege`
  may satisfy the requested authority (OR); both applicability and a matching
  privilege are necessary (AND).
- Across complete applicable `ADDITIVE_PRIVILEGE_GRANTING` items, results
  combine by OR. Different items' dimensions must never be recombined.
- Default construction establishes an **explicit wildcard** for every
  envelope, rather than making `null` or an omitted value synonymous with
  unrestricted. For information/function use the governed `TopicMask`
  universal-kind semantics; temporal/location wildcard representations must
  be defined consistently in the shared Core Object contract. These examples
  do not prescribe concrete Java constants.
- Explicit empty collections, invalid masks and unresolved required
  constraints are not implicit wildcards and cannot grant authority.
  A wildcard is a scope match, not a grant or a bypass of protected-IU
  requirements.
- Scoped blocking remains representable but non-executable in R1/R2;
  unsupported applicable blocking semantics cause safe rejection.

**IU security invariant:** `SecurityMetadata.requirements` is carried immutably by Calliope and its changes remain subject to Themis-Krites; Calliope itself does not decide permission. A verified empty IU requirement set imposes no extra label coverage but **does not grant access**. Unknown or untrusted metadata is never equivalent to empty. Adding a requirement cannot broaden access; subsequent requests require policy support for the expanded set, though a sufficiently authorised Passport may still pass. Authorisation of a metadata change and authorisation of subsequent IU operations are independent decisions.

**Illustrative tests:** two concerns `A` and `B` with a privilege `READ`
permit a request satisfying `B` and `READ`; a request satisfying `B` but
not any privilege is denied. A single concern containing constrained
information **AND** function matches only when both dimensions match.
Two separate items `A+READ` and `B+WRITE` never permit `A+WRITE`.

### 3.5 Passport, role selection and full-PR lifecycle

**Effective authorisation:** `Identity → Selected Role → Composed AuthorisationProfiles → AuthorisationProfileItems → Adjudication`. Central owns authoritative Role eligibility and selection. An identity can be eligible for multiple Roles. The one selected Role is fixed in the Passport for its lifetime. A practitioner selects an eligible Role interactively. System and service identities receive their selected Role through governed configuration. Preserve G01 identity-only component delegation.

Central issues and renews Passports under current trusted identity and Role
authority. Role change requires a new Passport and irrevocably terminates the old
one. Withdrawing eligibility for the selected Role revokes affected Passports.
Expiry or revocation prevents further grants. Retained revoked Passports cannot
regain authority through replay or renewal. The Satellite resolves the selected
Role composition from its current coherent PR replica. Changes to governed
definitions do not themselves require reissuing a still-valid Passport.

**R1/R2 full replication:** Every JVM-local Themis.Satellite maintains the **entire authoritative Policy Repository** and performs local PDP checks. There is no selective subset derivation by startup contexts or encountered Passports, no per-Passport permissions cache requirement, and no precomputed navigable grant map. Components still register their known authorisation contexts at startup; registration is not authority. Later optimisations are deferred pending measured need.

**Registration and refresh:** Deployment provisions Satellite identities.
Native JGroups authentication and encryption protect the communication.
Themis explicitly authorises registration, heartbeat and repository
operations. Startup and restart require authorised registration and a
current, signed, verified full repository from Central. Heartbeat interval
and timeout are release/deployment parameters. The timeout from the last
valid authorised Central heartbeat is the definitive limit on disconnected
normal authorisation. At timeout the Satellite becomes `BLOCKED`, including
when its last snapshot remains cryptographically valid.

A known required newer revision blocks normal authorisation immediately until
a full verified replacement is atomically activated. Invalid signatures also
block affected authority immediately. Central communicates validity and revocation
changes even when ordinary policy definitions stay the same. Satellites refuse
further affected grants immediately on known revocation or invalidity. They also
withhold the affected operation when required authority cannot be established.
A heartbeat or transport reconnection cannot clear known stale, invalid or revoked
authority. Verification of current authority supports local adjudication without a
Central call for each ordinary decision. The framework governs re-establishment
after timeout. [Satellite lifecycle][satellite-lifecycle]

### 3.6 Bootstrap, persistence and recovery

Central obtains deployment-managed secrets from protected filesystem mounts.

The immutable Themis bootstrap policy defines a restricted **Bootstrap Role**
that specialises `AuthorisationProfile`. It defines the deployment identities
eligible to assume that Role and grants only the privileges necessary for
essential bootstrap and recovery. Themis verifies the deployment identity and
its authority to assume the Bootstrap Role independently of PostgreSQL, Kleio
and other Harmonia services. The Role follows the existing Role/Profile
composition and complete-profile-item adjudication rules.

Themis makes Bootstrap Role authority unavailable during normal `OPERATIONAL`
operation, even while valid bootstrap credentials remain present. The immutable
bootstrap policy has no authority as an operational Policy Repository.
[HCRL 1.1.29/001 DR-6](../review/1.1.29/hcrl-1.1.29-001.pending.md#dr-6)

Themis records essential bootstrap and recovery
audit occurrences in a protected durable journal independent of PostgreSQL
and Kleio. Kleio later imports, validates and reconciles them into authoritative
FHIR AuditEvents. Normal operations retain the mandatory Kleio audit contract.
Initial loading and migration use the Themis API.
The committed operational PR is authoritative in the Harmonia-core
PostgreSQL HA pair, accessed directly by active/active Central instances.
Themis retains repository semantics and PostgreSQL transactions and
revision control preserve coherent updates. Neither H2 runtime persistence
nor a JGroups distributed lock is required.

One logical signing identity serves the Central population and individual
instance identities remain attributable. Deployment manages signing-key
rotation separately from policy. Central validates authoritative repository
integrity before entering `OPERATIONAL`. Local faults remain local.
Authoritative repository integrity failure requires `HOLD_GLOBAL`. Loss of
both PostgreSQL instances requires `SYSTEM_HALT`. Kybernetes distributes it
over existing JGroups communications and clears it automatically after
validating restoration. Essential recovery can proceed while PostgreSQL or
Kleio is unavailable. Normal operations require restored authority, readiness
and processing permission. Initial administration uses the API. Iris administration is
deferred. [Framework bootstrap and persistence][infrastructure]

### 3.7 Request model and governed developer vocabulary — 2026-12-02

The new policy model is paired with a **separate request-side model**, replacing the previous Criterion-first `AuthorisationRequirement` hierarchy as the proposed developer contract. A request item describes facts, while concerns/privileges describe policy conditions:

```java
class AuthorisationRequestItem {
    Topic targetIUConcept;
    List<Topic> dataSecurityRequirements;
    InformationUnitReference targetIU;
    Topic requestedFunction;
    Instant associatedInstant;
    Location associatedLocation;
}
```

`AuthorisationRequest` groups these items. `dataSecurityRequirements` carries the effective security-requirement Topics applicable to the targeted data; the policy-side `AuthorisationConcern.supportedSecurityRequirements` contains `TopicMask` patterns that must collectively cover every concrete, version-qualified requirement within that one concern. **All requested items must be individually authorised**; no item may be ignored or interpreted as an optional grant. The AND across request items is separate from (and does not alter) the OR across complete applicable `AuthorisationProfileItem` decisions when adjudicating *one* request item. An empty group grants nothing. The exact missing-field and trusted-fact contract remains subject to validation; null, incomplete, unknown or invalid values do not silently become wildcard authorisations.

The `AuthorisationRequestVocabulary` governs named construction recipes. `AuthorisationDictionary` is a developer-friendly generated helper, for example:

```java
List<AuthorisationRequestItem> items =
    AuthorisationDictionary.AllowPatientDemographicsRead(iu);
```

The dictionary is generated from the **governed vocabulary definitions**, coordinated with the corresponding policy definitions; it is neither the policy authority nor the only construction mechanism. Developers may create bespoke `AuthorisationRequestItem`s directly, subject to exactly the same Themis checks. Both governed vocabulary and generated dictionary are **per Harmonia software release**: incompatible generated API usage is rejected at compilation/build time, and manual request authors own testing. Human-readable terminology descriptions are separate from exact code-system/code identity; `InformationConcept` is deferred to R3. The initial BL-0011 content is **FHIR R4-informed on both the policy and request-dictionary sides**, without equating FHIR interactions mechanically with permission semantics. BL-0010 owns the generic engine and interface; BL-0011 owns named governed content and the dictionary vocabulary. The generator's Java/build implementation is Junie's responsibility.

A `targetIU` reference never itself confers read authority. Where a real IU is targeted, Themis must bind or verify `dataSecurityRequirements` against its authoritative, current `SecurityMetadata.requirements`; a caller cannot reduce the requirements by constructing or editing a request. The same check applies to generated dictionary requests and manually authored ones. If required IU security metadata is missing, stale, contradictory or unverifiable, the request cannot be permitted. Themis verifies identity/Role/authority and validates supplied facts as far as its boundary can establish them; **the developer/framework must supply correct and complete checks for its actual operation**, verified through code review. Themis cannot discover an arbitrary omitted developer check. Contextual client trust/filter evaluation is explicitly R3, not an R1/R2 prerequisite. Temporal and location values in a request identify facts for comparison; `TemporalBoundary` and `LocationBoundary` remain policy-side constraints and do not select their own tested facts or policy inclusion/exclusion. Existing ACCESS/CHANGE/FORWARD distinctions require explicit vocabulary mapping, not an extra unreviewed action field. See [revised framework][framework].

## 4. Shared boundary dimensions

`SecurityContext` refers to reusable `TemporalBoundary` and
`LocationBoundary`, not constructs owned by Themis. Their forms and exclusions
are documented in [Temporal and Location Boundaries Draft.000.007][boundaries].
The containing/referencing context decides which event-time/location is tested,
and provides the `LOCAL`/`CENTRAL` time-reference flag; the boundary does not
itself encode those choices. **Inclusion/exclusion is applied externally** by
the consumer/adjudicator, not by either boundary object.

R1/R2 excludes advanced recurring-time, client-origin or geographic matching
and relationship-graph authorisation. Reject an unsupported applicable
condition safely. Relationship traversal remains deferred to R3. Other
advanced temporal/location evaluation remains unallocated.

## 5. Themis/host responsibility and repository separation

- **Policy vocabulary:** Governs system-wide mnemonic meanings. Actual
  release-specific vocabulary content is BL-0011 (including the governed request vocabulary and generated AuthorisationDictionary; FHIR R4 is the initial
  candidate reference domain, not the framework's core schema).
- **Policy/profile model:** Governs named items and composable profiles. The selected Role is the effective composition root.
- **PAP:** Governs administration/lifecycle of the Authorisation Model.
- **PRP:** Owns the policy repository and accesses its authoritative durable state directly in the Harmonia-core PostgreSQL HA pair. Mneme/Mnemosyne are outside that dependency.
- **PDP:** Executes locally within Themis.Satellite against its full replicated PR to issue determinations, without flattening or creating derived Criteria/PEP-Context maps.
- **Themis PEP:** Distributed enforcement capability owned by Themis, deployed at the component that can prevent the action. Local PDP has the complete PR replica; old PEP-Context and PEP-Criteria representations require formal retirement/redefinition.
- **Petasos:** Host routing/distribution enforcement boundary.
- **Kybernetes:** Host operational-participation enforcement boundary.
- **Other components:** Enforce applicable internal operations through
  Themis-governed PEP, not independent reinterpretations of policy.

Contextual **Client Policy Filtering**, including client trust and temporal/location restriction, is deferred to R3 as a proposed departure from the prior mandatory-filter model. Developers and framework-owned checkpoints are responsible for placing accurate authorisation checks at their owned boundaries; code review is the completeness control.

### Prior Solution Architect dispositions and infrastructure correspondence

The [independent review](Themis-Architecture-Reconciliation-Independent-Review.md) classified C1–C4 and H1–H4. The Solution Architect's subsequent dispositions define the proposed R1/R2 behaviour: **C1** one selected Role per Passport as the composition root and full PR replication/local PDP; **C2** correctness/completeness of requests rests with framework and developer, assured by code review; **C3** exact version-qualified concrete IU/request Topics matched by `List<TopicMask>` within one concern, with IU revision as actually identified; **C4** established authority before heartbeat timeout. A known required newer revision, invalid signature or known revocation immediately withholds affected authority. §§3.5–3.6 record the successor infrastructure rules. **H1** system and human Passports identify exactly one active Role. The Role specialises `AuthorisationProfile` and composes ordinary profiles. **H2** contextual Client Policy Filtering is R3. **H3** governed vocabulary/dictionary are per-release and build-compatible, with manual authoring tested by developer. **H4** R1/R2 Themis executes only explicit universal temporal/location policy constraints; richer predicates and contextual client-trust conditions are R3. Trusted clock evaluation remains mandatory for Passport/policy expiry and freshness irrespective of `associatedInstant`.

These are **candidate dispositions**, not changes to Architecture baseline 1.1.26. The previous mandatory client filtering, positive PEP-Criteria/preconstructed permission and other canonical Continuum constructs require explicit acceptance/replacement records. BL-0010 implementation is not authorised by this draft.

## 6. Architectural correspondence requiring Codex adjudication

1. **Negative Criteria:** [Framework Draft.000.010 §4][framework] preserves
   positive Criterion semantics and additive-only R1/R2 execution. The
   [existing negative-Criteria constraint][negative] requires a demonstrated
   business requirement before future introduction of negative Criteria.
2. **Conjunction/correlation:** The complete profile item is the additive OR
   unit. Preserve internal matching and positive Criterion correlation;
   specify within-item list semantics without cross-item grants.
3. **Model correspondence:** Existing `AuthorisationRole` represents the Role
   specialisation of `AuthorisationProfile`. Criterion remains historical.
   Preserve the Role identity in the pending Continuum candidate.
4. **Action semantics:** Keep `ACCESS`, `CHANGE`, `FORWARD` distinct from CRUD
   and information-specific operations. Explain their mapping to function masks.
5. **SecurityContext naming:** Reconcile proposed policy-envelope
   `SecurityContext` with existing IU/operational context and
   Jakarta/JAX-RS `SecurityContext`; avoid accidental conflation.
6. **PEP/PDP:** Formally reconcile or retire legacy `PEP-Context`/Criteria; preserve established local authority before heartbeat timeout and subject to immediate blocking conditions, and the distinction between DENY and INDETERMINATE.
7. **Policy ownership:** Themis PRP directly owns its PostgreSQL persistence. Reconcile the existing Continuum delegation to Mneme/Mnemosyne in the bounded infrastructure scope. Preserve coherent C&G authority and managed IU boundaries.
8. **Temporal/location:** Confirm common Core Object ownership, sources,
   unknown/ambiguous values and deferrals without overdesigning evaluators.

## 7. Codex reconciliation follow-ups

The independent `Themis-Authorisation-and-Boundaries-Reconciliation-Report.md`
identified further issues not settled merely by changing the Passport:

- **Naming:** distinguish policy-envelope `SecurityContext`, IU-side
  SecurityMetadata, transmitted `ThemisSecurityContext`, `PEP-Context` and
  Jakarta's SecurityContext. Qualified names remain to be reviewed.
- **Role and Passport authority:** demonstrate Central's verified issuance,
  renewal and revocation and the Satellite's local currency checks using the
  accepted ownership and lifecycle in [HCRL DR-6](../review/1.1.29/hcrl-1.1.29-001.pending.md#dr-6).
- **Resolution:** resolve missing/ambiguous/cyclic/incompatible profile
  references and versioned policy snapshots without fabricating permission.
- **Request vocabulary:** cross-validate generated named request recipes against their governed policy meanings; preserve direct construction and AND across multiple request items.
- **Trusted facts:** record which protected object, action, client and
  effective information-security attributes each selector consumes;
  missing compulsory attributes do not act as universal masks.
- **Persistence/bootstrap:** Verify deployment trust, immutable bootstrap scope, API loading and recovery, concurrent PostgreSQL revision control, and signed replica activation using §§3.5–3.6. Verify heartbeat timeout, signing-key rotation and immediate blocking. Demonstrate essential recovery with independent journal capture and later Kleio import.
- **Delivery:** BL-0010/0011 need reconciliation against the successor model and infrastructure contract. Verify their proposed increment against the [existing roadmap](../../../docs/implementation/harmonia-software-delivery-roadmap.md#roadmap) before the bounded assignment. Logging is BL-0012. This proposal does not allocate a release.

None of these review items authorises implementing R1/R2 blocking, complex
recurrence matching or geospatial authorisation.

## 8. Review standing

This is Solution Architect-accepted design with the Role, Bootstrap Role and
Passport lifecycle amendments. The integrated Continuum candidate remains pending in
[HCRL 1.1.29/001](../review/1.1.29/hcrl-1.1.29-001.pending.md).
The model is intentionally tight at the architectural boundary and open as to
internal class decomposition, algorithms, threading, persistence mechanics and
API-specific engineering choices assigned to Junie.

[review]: Themis-Architecture-Reconciliation-Candidate-004-Independent-Review.md
[passport-principle]: ../../continuum/motivation/principle/architectural-axiom/284b53f4a3c54acdba9e707124e997b8.md#approved-definition
[pep-context]: ../../continuum/application/data-object/90c3f7e03448452baec5c425c34fd77a.md#architectural-content
[valid-context]: ../../continuum/motivation/constraint/5a6285eb1a1646e1badd693b8c175f01.md
[new-context]: ../../continuum/motivation/constraint/80629d4c229e4b7095d011bf77d704aa.md
[ergon]: DRP-Ergon-Authorisation-and-Identity-Delegation.Final.001.md#4-architectural-definition
[checkpoints]: DRP-Harmonia-Processing-Framework-and-Checkpoints.Final.001.md
[boundaries]: DRP-Harmonia-Temporal-and-Location-Boundaries.Draft.000.007.md
[framework]: DRP-Authentication-Authorisation-Framework.Draft.000.010.md#4-complete-item-r1r2-decision-semantics
[infrastructure]: DRP-Authentication-Authorisation-Framework.Draft.000.010.md#9-bootstrap-persistence-recovery-and-delivery
[satellite-lifecycle]: DRP-Authentication-Authorisation-Framework.Draft.000.010.md#61-satellite-registration-synchronisation-and-disconnection
[negative]: ../../continuum/motivation/constraint/820e647c43614052aa25e385d6fe1dac.md
