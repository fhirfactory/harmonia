<!-- Copyright (c) 2026 Mark Hunter. SPDX-License-Identifier: GPL-3.0-or-later -->

# DRP — Authentication and Authorisation Framework — Draft.000.010

| Field | Value |
| --- | --- |
| Standing | Solution Architect-accepted design with the Role, Bootstrap Role and Passport lifecycle decisions recorded in [HCRL 1.1.29/001 DR-6](../review/1.1.29/hcrl-1.1.29-001.pending.md#dr-6). Continuum incorporation remains pending. |
| Predecessor | [Draft.000.009](DRP-Authentication-Authorisation-Framework.Draft.000.009.md) |
| Architecture reference | 1.1.26 — existing authority to reconcile, not an assertion of incorporation |
| Delivery scope | Themis BL-0010/0011 foundation for R0.5.0. Both draft backlogs already identify the proposed planning label `software-0.0.0`. |
| Related proposals | [Policy Encapsulation Draft.000.009](DRP-Themis-Policy-Encapsulation-and-Adjudication.Draft.000.009.md); [Temporal and Location Boundaries Draft.000.007](DRP-Harmonia-Temporal-and-Location-Boundaries.Draft.000.007.md) |
| Infrastructure companions | [Kybernetes Draft.000.007](DRP-Kybernetes-Reference-Architecture.Draft.000.007.md), [Kleio Draft.000.003](DRP-Kleio-Audit-Agent-and-Satellite.Draft.000.003.md), [Logging Draft.000.005](DRP-Harmonia-Logging-Architecture.Draft.000.005.md) |
| Review evidence | [Independent Themis Architecture Reconciliation Review](Themis-Architecture-Reconciliation-Independent-Review.md), C1–C4 / H1–H4; subsequent Solution Architect dispositions, 2026-12-03 |

## 1. Change of architectural model — read first

**This proposal REPLACES the prior authorisation conceptual model.** It is not an additive refinement to a Criterion/Criteria-centred framework. The previous DRP's Topic hierarchy, Criterion-first execution description, role-union formulation and precomputed-permission Passport interpretation are **superseded as proposed design**, subject to reconciliation with governing Architecture 1.1.26. They are preserved in the predecessor for change traceability, not silently carried forward here.

The new primary concepts are `AuthorisationRequest` / `AuthorisationRequestItem` (request-side facts), generated `AuthorisationDictionary` (convenience), `SecurityContext` (policy-side envelope), `AuthorisationConcern`, `AuthorisationPrivilege`, `AuthorisationProfileItem`, `AuthorisationProfile`, governed Role specialisation, a **reference-based Passport**, and `Themis.Central` plus local `Themis.Satellite/Agent` authorisation. Established `Criterion`, `Criteria`, `AuthorisationRole`, `PEP-Context` and `PEP-Criteria` are **reconciliation obligations**, not coequal competing execution models. No change to an accepted Continuum element occurs merely by issuing this proposal.

This DRP states semantic and observable architectural contracts. It does not prescribe Java implementation types, class packaging, tables, polling transport, algorithms or caching internals.

## 2. Authentication and governed identity

Authentication is separately provided and establishes the identity of a person
or system. Harmonia integrates through standards-based OIDC/OAuth. Keycloak
backed by PostgreSQL is the default FOSS identity provider for development,
testing and POC. The integration is provider-independent, and the production
provider remains uncommitted. Credential management, passwords and MFA remain
outside Themis. A future `Themis.Identity` facade is optional and outside
`software-0.0.0`.

`Themis.Central` verifies trusted identity evidence before issuing a Passport
and owns authoritative Role eligibility and selection for human and system
identities. External identity-provider claims confer no independent Harmonia
authorisation. Every identity-based authorisation requires a Role. An identity
may be eligible for multiple Roles, and a Passport identifies exactly one
selected Role.

```text
Identity → Selected Role → Composed AuthorisationProfiles
         → AuthorisationProfileItems → Adjudication
```

A practitioner selects an eligible Role in a governed session transition. A
system or service receives its selected Role through governed configuration.
Central verifies this selection and applies the issuance, renewal and revocation
contract in §5. Auditable history is retained separately from usable authority.

Preserve G01 processing-component ID-only delegation. A handoff does not pass the caller's credentials, Passport or PEP-Criteria. Themis establishes the permitted authority at the receiving boundary.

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
    List<String> authorisationPrimitives; // references to items
    List<String> containedProfiles;       // references to ordinary profiles
}
class Role extends AuthorisationProfile { } // conceptual specialisation
```

A `Role` is a specialisation of `AuthorisationProfile` and is the root of effective authorisation. A Role may compose ordinary profiles. An ordinary profile may compose other ordinary profiles. Neither a Role nor an ordinary profile may contain a Role. Ordinary profiles cannot be assigned directly to identities.

`AuthorisationProfileVocabulary` identifies recognised mnemonic names. `Policy` governs named definitions. The selected Role determines which complete items reach adjudication through its composition. There is no separate Policy applicability or privilege-selection step. Themis PRP governs authoritative definitions, assignments, versions and policy meaning. Contextual Client Policy Filtering (including client trust, location and time) is deferred to R3 as an explicit proposed change to existing architecture; ordinary identity/Role enforcement remains in R1/R2. A Java enum alone cannot establish authoritative runtime vocabulary membership.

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

The request vocabulary and generated dictionary are **per Harmonia software release**. Incompatible generated API changes are build/compile-time issues; manual request authors remain responsible for testing. Runtime Themis still rejects invalid or unsupported requests, and no cross-release dictionary negotiation service is required for R1/R2. Human-readable terminology descriptions are governed separately from exact code-system/code identity; do not introduce the proposed R3 `InformationConcept` object in R1/R2.

The **governed vocabulary definitions** are the source for both the developer dictionary and the corresponding named policy definitions/mappings. The initial use case is FHIR R4-informed (resources, interactions, confidentiality/security labels, compartments and related semantics); FHIR vocabulary does **not** automatically dictate Harmonia permission meaning. Generate/verify corresponding dictionary methods from the governed definitions to avoid independently maintained names and version drift. This initial governed content belongs in **BL-0011**, while generic request evaluation, validation and interfaces belong in **BL-0010**. Generated code shape and build integration remain Junie's engineering choices within this correspondence contract.

### 3A.2 SecurityMetadata binding and immutable IU requirement semantics

Calliope currently represents an IU's `SecurityMetadata` as an immutable `NavigableSet<Topic> requirements`. It stores security requirements without assigning their authorisation meaning. `SecurityMetadata.none()` denotes **no IU-specific requirements recorded**, not an unrestricted resource or an implicit grant. Themis, not Calliope, determines whether an operation against the IU is permitted.

The `AuthorisationRequestItem.dataSecurityRequirements` list makes the applicable data requirements visible to the concern matcher. A matching concern MUST support **every** effective requirement by matching each concrete, version-qualified requirement Topic against at least one of that single concern’s `TopicMask` entries; other contexts or concerns cannot contribute missing elements. For a referenced IU the Themis-controlled enforcement path must obtain or validate the IU's effective security metadata independently of potentially manipulable caller request fields. Dictionary-built and manually built requests are subject to **identical** validation; any mismatch, unknown requirement, unverifiable IU state, or missing mandatory metadata cannot produce PERMIT.

An authorised addition to IU security requirements cannot broaden access. Subsequent checks require the expanded set, and will be denied unless a complete applicable policy concern supports it (along with all other established checks). Existing Themis-Krites adjudication of **all proposed IU security-metadata changes** (including additions, reductions and replacement) remains a distinct precondition; neither a generated dictionary nor an ordinary request grants authority to alter labels.

**Resolution of C3:** The protected subject is exactly the concept, IU reference (including its identified revision), or IU supplied in the request; Themis must not substitute the latest IU revision for an explicitly identified one. Calliope IU metadata and request facts retain concrete `Topic`s, while concern-side support uses `TopicMask`. Matching must respect version-qualified Topic semantics, not rely solely on `Topic.equals()` or unqualified set membership. Junie chooses mechanics, preserving Calliope equality semantics. The actual operation and subject must correspond to the submitted request by correct implementation and code review; Themis cannot discover arbitrary omitted checks. Metadata verification and trusted origin for IU-less/pre-persistence cases remain boundary-specific design responsibilities, not grounds for bypass. These are not grounds to invent bypasses or force prior IU READ authorisation merely to enforce metadata.

### 3A.3 Enforcement and trusted facts

At a Checkpoint or in developer code, the component submits a Passport and a request (or request items) to the JVM-resident Themis agent. The registered authorisation context identifies an expected class of security question; the actual request supplies its facts. `InformationUnitReference` is **not** proof that the caller can read the referenced IU. For an existing protected IU, Themis must bind/verify `SecurityMetadata.requirements` for the actual referenced IU and revision against the request item’s `dataSecurityRequirements`; the caller may not omit or downgrade labels to obtain a grant. Metadata inspection for this purpose is part of trusted enforcement, not a prior ordinary READ permission. For a request without a target IU, the consuming boundary owns correct construction of the required facts and checks, with appropriate review and tests. Themis validates what it is supplied and what it can independently establish; it cannot generally prove an arbitrary developer operation is fully represented by the submitted request. A client-supplied `Topic` or IU reference cannot bypass trusted identity/scope validation. Contextual Client Policy Filtering is an R3 concern, not an R1/R2 mechanism.

**Review questions, not invented answers:** exact optionality/validation of individual fields; the source and trust authority for an `associatedInstant` or `associatedLocation`; how governed ACCESS/CHANGE/FORWARD intentions map to `requestedFunction` Topics; and whether the generated method returns a list directly or an `AuthorisationRequest` wrapper in the eventual Java API. None permits default-to-PERMIT handling of incomplete applicable authority.

## 4. Complete-item R1/R2 decision semantics

For a trusted `AuthorisationRequestItem` `R`, each **complete `AuthorisationProfileItem`** is the atomic unit evaluated for additive granting. Its `securityConcerns` determine *applicability*; its `grantedPrivileges` determine *authority*. Both must be satisfied by the same request. The following combination semantics are explicit:

| Level | Semantics |
| --- | --- |
| TopicMasks inside one information or function envelope | OR (alternative allowed matches) |
| The four envelope dimensions inside a `SecurityContext` | AND (each explicit constraint must match) |
| Security requirements within a matching `AuthorisationConcern` | ALL concrete, version-qualified request requirements must each match at least one `TopicMask` in the **same concern** (AND across requirements, OR across support masks) |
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

The security-requirement coverage check is an additional conjunct of a *complete concern* match: each concrete, version-qualified requirement in `request.dataSecurityRequirements` must match at least one governed `TopicMask` in `concern.supportedSecurityRequirements`. For example, `{A, B, C}` is covered by exact masks for `{A, B, C, D}`, or suitable broader masks; exact support masks for only `{A, B}` do not cover `C`. A broad mask intentionally covers new matching Topics and requires governed policy review. Neither two separate concerns each covering only part of the set nor concerns from different items can be merged. Empty verified IU requirements impose no additional IU-specific restriction but never constitute a PERMIT; absent, unknown or unverified requirements must not be silently treated as empty.

Conjunction of conditions is expressed **within one concern/context**, not by placing multiple conditions into separate alternative concerns. It is permitted to offer multiple alternatives within a single item; this intentionally makes each concern applicable to the item's privilege alternatives. No engine may mix dimensions from **different** items to create a grant. For example, a Compartment A + READ item and a Compartment B + WRITE item do not imply A + WRITE. If the policy author needs narrower same-item correlation, author a narrower concern/privilege or separate items; do not silently add hidden pairing rules.

**Explicit default construction:** a new policy envelope provides an intentionally universal/wildcard value for each of its four dimensions. This is a semantic default, not permission to silently repair incomplete authored, received or persisted policy data. Universal `TopicMask` follows its governed semantics (including non-null Topic matching). An empty, missing, malformed or unsupported authored envelope must never silently become unrestricted. Wildcards relax a *policy dimension* only; they do not establish identity, action, effective IU classification/compartment or any other mandatory trusted fact. Exact temporal/location universal representations require Core Object review.

The request's governed authorisation intent (`ACCESS`, `CHANGE`, `FORWARD`) is separate from READ/UPDATE/TRANSMIT and from function name/scope. Bind those selectors to trusted request and protected-subject facts; never treat an untrusted caller-supplied mask as established authority.

**R1/R2 executes `ADDITIVE_PRIVILEGE_GRANTING` only.** The information model also represents `SCOPED_PRIVILEGE_BLOCKING` for later use. A selected Role composition containing unsupported blocking, even through nested profiles, is rejected as unsupported and **cannot yield a PERMIT or a positive local projection**. Future block-overrides semantics are not R1/R2 execution requirements.

A complete, supported authoritative evaluation with no granting item yields **DENY**. Missing/unavailable required authority yields **INDETERMINATE** or a separately identifiable invalid/unsupported outcome, never an implicit PERMIT. Do not conflate policy DENY with failed transport, unsupported policy or operational failure.

## 5. Authorisation assignment, Passport and reference resolution

`Themis.Central` owns Passport issuance, renewal and revocation, and the
authoritative validity and revocation state. Central establishes the binding
between a verified Identity and exactly one eligible selected Role before
issuance. Renewal requires current authority for the Identity and selected Role.
Untrusted identity assertions or unavailable required authority prevent issuance
or renewal. The Passport carries or resolves the provenance and validity facts
needed to verify the binding. The selected Role roots the effective composition.
The Passport carries no separate ordinary profile reference or precomputed grants.

A valid Passport normally remains usable through policy definition changes. The
local PDP resolves the selected Role and its composition against the current
verified repository snapshot. Other eligible Roles contribute no authority to
that Passport. A Role change requires a new Passport and irrevocably terminates
the previous one. Withdrawal of Role eligibility revokes affected Passports
before ordinary expiry. Expiry and known revocation each prevent further grants.
Renewal or presentation of a retained copy cannot restore revoked authority.

The Satellite verifies Passport authority and currency using established
Central authority, including the Identity binding and selected Role eligibility,
validity and applicable revocation state. It resolves the Role's profiles and
items against a coherent, complete, current verified policy snapshot under §6.1.
Missing, ambiguous, cyclic, incompatible or unsupported required dependencies
cannot grant authority. Preserve snapshot identity and effective authority
provenance with decision and enforcement evidence.

### 5.1 Governing Continuum correspondence — explicit design change

The accepted Passport Principle calls for preconstructed effective authorisation capability, potentially available by governed reference; existing `PEP-Context` and positive `PEP-Criteria` were described in terms of derived permissions. **Under the new model, the Passport identifies the verified Identity and its selected Role as the composition root**, while locally resolved governed definitions supply their complete semantics. `PEP-Criteria` as a flattened precomputed capability set is proposed for replacement by the Passport’s governed selected Role and local full-PR evaluation; this remains subject to formal Continuum amendment. The established assignment, its scope and provenance must remain identity-specific and verifiable.

Do **not** implement both a flattened privileged-criteria evaluator and an independent profile-item evaluator merely because both appear in historical DRPs. The implementation contract is the new reference-based model *once formally reconciled with the approved Passport and distributed PEP Principles*. Whether the existing canonical `PEP-Criteria` / `PEP-Context` names can directly represent this selection, or require an explicit amendment, is a **blocking Architecture Review decision**. Do not misstate this unresolved contradiction as already accepted.

Direct Criteria and previous `AuthorisationRole` assignment semantics are **not automatically additional additive sources** for human Passports. Their authority, conversion, and any legacy compatibility must be explicitly adjudicated against the new single-active-Role model. Themis verifies the identity’s eligibility for its selected Role before resolving its composition. Direct Criteria and other eligible Roles are outside that composition.

## 6. Themis subsystem — Central and Satellite/Agent

**Themis** denotes the collective subsystem. Central bootstrap, policy persistence, recovery and Satellite authorisation operate independently of Mneme/Mnemosyne. Governed IU access and other existing consumer responsibilities retain their own boundaries.

- `Themis.Central` instances operate active/active. They provide authoritative
  policy administration, repository and Passport lifecycle functions, serve
  signed repository snapshots and communicate Passport validity and revocation
  changes. Each Central instance keeps its own identity. They act under one
  logical policy-signing identity.
- `Themis.Satellite/Agent` resides in the component JVM. It verifies Passport
  authority and currency, resolves the selected Role and composed profiles,
  applies known invalidity and revocation, and adjudicates locally. The host
  enforces the result at its operational boundary.

Components **explicitly register** their known authorisation contexts with their local agent during startup; compile-time awareness is helpful but neither automatic discovery nor a mandatory build-time source of truth. A governed operation cannot proceed until its required security check is registered and usable. Registration declares questions, **not privileges**.

**R1/R2 simplification:** every Satellite maintains a **complete local replica of the authoritative Policy Repository (PR)** and executes its PDP within the local JVM. Neither the Passport nor the Satellite carries/derives a precomputed navigable permission map. Full-PR replication eliminates context/Passport-specific subset-distribution requirements for R1/R2. Selective replication, policy precomputation and performance optimisations are deferred unless justified by measured operational need. Authoritative identity and selected-Role eligibility, validity and revocation still must be established and verified; full replication does not itself authenticate a Passport.

### 6.1 Satellite registration, synchronisation and disconnection

Deployment provisions each Satellite's identity. Native JGroups authentication
and encryption protect Central/Satellite traffic. Themis explicitly authorises
registration, heartbeat, revision polling and repository retrieval. Central and
Satellites enforce known revocations immediately at their own boundaries. A
revoked Satellite cannot register, refresh or continue normal authorisation.

Startup and restart require authorised registration and successful verification
and activation of a current signed repository from Central. The Satellite remains
`BLOCKED` when Central is unavailable. A retained snapshot supplies no startup
authority.

Central communicates authoritative Passport validity and revocation changes to
Satellites even when ordinary policy definitions are unchanged. A verified
repository snapshot is one prerequisite for adjudication. Each Satellite also
requires established, current authority for the Passport it evaluates. Known
revocation or invalidity prevents further affected grants immediately. If the
necessary authority is unavailable, the affected operation fails closed. Ordinary
checks use established authority locally without a per-decision Central round
trip. Propagation and validity mechanisms are implementation choices within these
contracts.

Heartbeat interval and timeout are release/deployment configuration parameters.
The timeout measured from the last valid heartbeat from authorised Central is
the definitive limit on disconnected normal authorisation. A previously
operational Satellite may continue before timeout while its repository,
identity, assignment and Passport remain valid. At timeout it becomes
`BLOCKED`, even if the last snapshot remains cryptographically valid.
Transport membership and failed heartbeats cannot extend authority.

A known required newer PR revision immediately blocks normal authorisation
until the complete replacement is fetched, verified and atomically activated.
Invalid signatures and other required verification failures immediately block
affected authority. A subsequent
disconnection, transport reconnection or heartbeat alone cannot clear known
stale, invalid or revoked authority. To resume after timeout, the Satellite
must re-establish its authorised connection and verify that its repository
and applicable authority are current. Record the reason for withholding
the operation separately from policy DENY.

Central and Satellites use deployment-provided signing or verification
material as appropriate. Each published PR snapshot carries a cryptographic
signature attributable to the logical Themis signing identity, bound to the
authoritative repository revision and contents. Central instance identity
remains attributable separately. Rotation uses deployment-managed secrets
and verified trust material. A cryptographically valid obsolete revision
cannot re-establish authority. JGroups authentication and encryption protect
communication and remain separate from Themis operation-level authorisation
and snapshot verification.

## 7. Behaviour at enforcement boundaries

Developer-facing conceptual call: `SecurityCheckHere(Passport, AuthorisationRequest)` (or its item-level equivalent), implemented by a Themis-injected local agent, not application-built adjudication. The developer or owning framework must define what occurs when the governed operation is blocked, deferred or fails. **C2 disposition:** developers and framework owners are responsible for supplying every required authorisation check and accurate operation facts at their decision/enforcement points; **code review** is the means of assuring that placement and completeness. Themis adjudicates supplied requests; it cannot prove that arbitrary developer-authored code omitted no essential check. Generated dictionaries reduce errors but provide no universal completeness guarantee. A DENY, INDETERMINATE, invalid policy and operational failure are distinguishable.

In **Ergon**, framework-owned Apache Camel Route Checkpoints concentrate the normal authorisation decisions. The inbound admission PEP and outbound release/handoff PEP are separately governed. Authorised result establishment/persistence is **not retroactively invalidated** solely because a later outbound release check fails. Additional READs within `Ergon.process()` require prior authorisation and application-specific handling; the data-serving component retains its own PEP. Preserve the G01 ID-only processing handoff and existing G03 H02/H06/H07/H09 outcome distinctions. Kleio/Audit and Assurance observe required evidence without becoming the policy authority.

The same allocation principle applies to Petasos routing/FORWARD and Kybernetes operational-participation boundaries. Local Themis adjudication does not transfer ownership of those host operations to Themis.

## 8. Shared temporal and location boundary concepts

`TemporalBoundary` and `LocationBoundary` are reusable Calliope/Core Object constraints, **not Themis-owned policy engines**. A containing/reference object chooses which event/observation/request time or which location is tested, and supplies the LOCAL/CENTRAL temporal interpretation. Inclusion/exclusion and how boundaries compose are consumer decisions. Preserve the seven grouped temporal forms and reuse Place/Geolocation concepts according to [Boundaries Draft.000.007](DRP-Harmonia-Temporal-and-Location-Boundaries.Draft.000.007.md).

**R1/R2 executes explicit universal temporal and location policy boundaries only.** All non-universal temporal/location *policy predicates*, including recurring-time, geographic and client-origin trust conditions, are deferred to R3; reusable boundary representation is retained. Trusted current time still governs Passport/policy expiry and heartbeat timeout and must not be confused with request `associatedInstant`. The model may represent richer temporal/location predicates, but R1/R2 does not thereby acquire recurring-time, geographic, client-origin, relationship-graph or scoped-blocking execution. Unsupported required constraints prevent a grant. Basic expiry and authority validity must remain enforceable.

## 9. Bootstrap, persistence, recovery and delivery

### 9.1 Bootstrap and administration

Deployment exposes the required bootstrap credentials, database connection
secrets, transport trust material and signing credentials through protected
filesystem mounts scoped to the receiving instance's responsibility. Satellites
receive verification material appropriate to their role. Credentials and
signing keys are separate from governed policy content and diagnostics.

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

Initial policy establishment and resumption of normal operation still require
an authoritative repository on the Harmonia-core PostgreSQL HA pair. Routine
administration and grants use operational authorisation. The Themis API is
the governed path for initial policy loading and migration. Direct SQL loads,
local files and the bootstrap policy do not establish an operational repository
revision. Iris-based policy administration is deferred.
[HCRL 1.1.29/001 DR-6](../review/1.1.29/hcrl-1.1.29-001.pending.md#dr-6)

Themis maintains a protected, durable journal for essential bootstrap and
recovery audit occurrences. The journal operates independently of PostgreSQL
and Kleio. Record the occurrence identity, original time, attributable actor
and context, and outcome under the bounded bootstrap or recovery authority.
Kleio later imports, validates and reconciles these occurrences into
authoritative FHIR AuditEvents. The journal holds source evidence for that
import and is limited to the bootstrap and recovery boundary. Normal
operations retain Kleio's mandatory authoritative audit requirements.
[Kleio import and evidence boundary](DRP-Kleio-Audit-Agent-and-Satellite.Draft.000.003.md#51-themis-bootstrap-and-recovery-occurrences)

### 9.2 Authoritative persistence and recovery

Themis directly owns access to and operation of its policy repository on the
Harmonia-core PostgreSQL HA pair. PostgreSQL is authoritative once an initial
policy load is committed. Central instances may serve concurrently. PostgreSQL
transactions and repository revision control establish one coherent committed
result across those instances. JGroups supplies communication without an
additional distributed lock. The foundation has no H2 runtime persistence
requirement. An uncertain transaction response requires reconciliation
against authoritative PostgreSQL state before any new revision is published.

A recovering Central instance validates authoritative repository state,
revision and applicable signing and trust material before becoming
`OPERATIONAL`. A local Central fault leaves that instance non-operational
under its applicable local state. Confirmed integrity failure of the
authoritative repository requires `HOLD_GLOBAL` and withholds normal use of
affected authority. A Satellite verification problem alone establishes a
local `BLOCKED` condition until the source of the failure is known. Loss of
both instances of the Harmonia-core PostgreSQL HA pair requires
`SYSTEM_HALT`. Kybernetes distributes it through existing JGroups communications
independent of PostgreSQL and clears it automatically after validating
restoration. Themis withholds normal processing upon loss or invalidity of its
authority and resumes only after its readiness and processing permission are
re-established.
[Kybernetes lifecycle](DRP-Kybernetes-Reference-Architecture.Draft.000.007.md#31-foundational-integrity-failure-and-system-halt)

Themis retains policy ownership. Sharing the HA pair with other foundational
subsystems does not merge their authority, data access, evidence or persistence
responsibilities. Managed InformationUnit persistence retains its own allocation.
[AX-04, AX-05, AX-06, AX-07, AX-10, AX-14, AX-15 and AX-17](../../governance/architectural-axioms.md)

### 9.3 Delivery correspondence

BL-0010 supplies the generic framework, authoritative PRP and API-based loading,
local agent, replication, Themis-side recovery journal and conformance. Kleio
owns later import in its existing Audit increment. Verify the Themis journal
independently so essential recovery does not acquire an earlier Kleio delivery
dependency. BL-0011 supplies the initial FHIR
R4-informed policy and request vocabulary and generated dictionary. Their
draft specifications require separate reconciliation before implementation
assignment. The delivery roadmap already sequences Logging, Kybernetes and
Kleio as `software-0.0.1`, `software-0.0.2` and `software-0.0.3`. The Themis
planning identity appears in BL-0010/0011 and requires confirmation against
the existing roadmap and accepted software predecessor. This proposal
allocates no release. [Delivery roadmap](../../../docs/implementation/harmonia-software-delivery-roadmap.md#roadmap)

## 9A. Prior Solution Architect dispositions and infrastructure correspondence

The predecessor records the 2026-12-03 dispositions arising from the [independent review](Themis-Architecture-Reconciliation-Independent-Review.md). The table maps those proposed dispositions to this successor. §§6.1 and 9 incorporate the current foundational infrastructure directions.

| Finding | Disposition |
| --- | --- |
| C1 Passport/PEP | Identity-bound Passport identifies its one active Role, the root of authorisation composition; Satellite maintains **full PR** and locally executes PDP. Precomputed flattened effective permissions and selective replication are **not R1/R2 requirements**. Formally reconcile/replace old Passport/PEP-Criteria precomputation principle; no parallel legacy evaluator. |
| C2 Request completeness | Correct request construction and placement are **developer/framework and code-review responsibilities**, not something Themis can infer for arbitrary code. Framework-owned checkpoints still enforce their own checks. |
| C3 IU requirements | Concrete version-qualified `Topic` for IU and request; `List<TopicMask>` in concern. ALL required concrete Topics must match within **one** concern. Use actual identified IU/revision; keep human-readable descriptions separately in governed vocabulary. No R3 `InformationConcept` implementation. |
| C4 Distributed validity | Full signed PR replication and atomic activation. No cached-policy startup. Required refresh failure, invalid authority, known revocation or heartbeat timeout blocks the affected authority under §§6.1 and 9. |
| H1 Roles | Every identity-based authorisation requires a Role. Each Passport identifies one active Role. A Role specialises `AuthorisationProfile` and composes ordinary profiles. Practitioners select an eligible Role; system Roles assigned through governance. Retire multiple-active-Role/direct-Criteria union. |
| H2 Client filter | Contextual **Client Policy Filtering** (trust, temporal/location effects) explicitly **deferred to R3**, with formal reconciliation of the previous mandatory-filter architecture. Ordinary R1/R2 system identity checks remain. |
| H3 Vocabulary | Vocabulary and generated dictionary are **per software release**. Incompatible generated calls fail build/compilation; manual request authors must test them. No special cross-release vocabulary negotiation framework for R1/R2. |
| H4 Time/location | Boundary objects reusable; R1/R2 PDP uses explicit universal temporal/location constraints only, other policy predicates deferred R3. Trusted current time still used for expiry and freshness. |

**Remaining governance:** Architecture 1.1.26 contains conflicting accepted Passport/PEP and Client Filter concepts. These decisions are **not** incorporated baseline amendments; Codex must verify replacement/retirement correspondence. Conformance tests must cover valid/invalid authority, requirement masks and versions, grouped requests, revocation, heartbeat timeout and failed PR refresh. No BL-0010 implementation assignment is authorised here.

## 10. Architecture correspondence and validation register

The following is a **semantic validation against the architectural requirements identified in Codex's Candidate 002/003 evidence and previous DRPs**, not a claim of direct re-validation of every individual Continuum element in the repository. Codex must verify actual element standing and source text before incorporation.

| Existing authority / guidance | Replacement-model treatment | Disposition |
| --- | --- | --- |
| Authentication is separate from authorisation | External OIDC/OAuth establishes trusted identity evidence. Central verifies it and owns Passport and Role authority. | Accepted identity decision in DR-6 |
| Themis PAP / PRP / PDP ownership; distributed Themis PEP | Collective Central/Satellite functions; host controls its operation | Preserved with explicit locality |
| ACCESS / CHANGE / FORWARD not reducible to CRUD | Distinct intent versus function and information operation | Preserved |
| Positive Criterion correlation, default deny | Complete-item correlation, explicit AND/OR and no unmatched grants | Proposed replacement; positive enforcement correspondence requires approval |
| Approved preconstructed Passport effective capability | One verified identity and selected Role, with its composition evaluated locally against a verified complete PR snapshot | **Blocking reconciliation** with Passport Principle |
| PEP-Context and PEP-Criteria established in Continuum | Verified Identity and selected Role with fully replicated local PR; no flattened permission duplication | Formal replacement of canonical representations required |
| AuthorisationRole and direct Criteria assignment | Themis governs eligibility and selection for both human and system identities. The Passport identifies one active Role and the Role is the composition root. | Disposition settled; Continuum amendment required |
| Valid in-flight context during PDP outage | Established authority remains usable only before heartbeat timeout and subject to immediate blocking conditions. | Reconcile accepted-context and revocation constraints |
| Invalid/unknown required IU security attributes | No implicit wildcard/permissive match | Preserved |
| G01 caller-ID-only delegation; G03 Ergon checkpoints | Caller ID only; inbound, processing, persistence, outbound outcomes distinct | Preserved |
| Negative Criteria constraint | Both strategies representable, blocking evaluation deferred beyond R1/R2 | Proposed model extension; activation safely rejects unsupported cases |
| Calliope/TopicMask semantics | Governing wildcard/non-null semantics and version-aware references retained | Check exact canonical definitions before implementation |
| PRP persistence authority | Direct Themis-owned PostgreSQL on the Harmonia-core HA pair, established through the Themis API | Reconcile the Continuum's qualified Themis PRP and Mnemosyne C&G delegation |
| Mandatory authoritative audit capture | Bounded Themis journal supplies essential bootstrap and recovery occurrences for later Kleio validation and import. Normal Kleio mandatory capture continues. | Reconcile the bounded recovery treatment with AX-07 and the Kleio contract |
| Software Development/Architecture Review Praxis | Draft only; no automatic replacement of Continuum authority or implementation scope | Preserved |

## 11. Former review blockers and formal reconciliation obligations

1. **Formal incorporation (C1):** Record and reconcile replacement of the canonical `Criterion` / `Criteria`, `PEP-Criteria`, `PEP-Context` and Passport *semantics* by reference/named-item authority; decide what is retained, redefined, or deprecated. The new model must not run as a second competing authority system.
2. **Formal incorporation (H1):** Reconcile canonical `AuthorisationRole` and direct Criteria assignment with selected-Role composition and Central authority in §§2 and 5. The lifecycle ownership and identity-provider decisions are settled under [HCRL 1.1.29/001 DR-6](../review/1.1.29/hcrl-1.1.29-001.pending.md#dr-6). Integrated incorporation remains pending.
3. **Conformance detail:** Demonstrate authenticated issuance, untrusted evidence rejection, one eligible Role, renewal and expiry, and irrevocable termination or revocation on Role switch and eligibility withdrawal. Client Policy Filtering remains R3.
4. **Distributed authority:** Demonstrate local verification using current Central authority, immediate withholding on known revocation even with unchanged policy definitions, bounded disconnected use, fail-closed behaviour when authority is unavailable and verified re-establishment. Verify deployment-managed signing-key rotation under §6.1.
5. **Before conformance:** Verify the agreed six request-item fields, authoritative IU `SecurityMetadata` binding and requirement completeness, single-concern all-requirements coverage, trusted selector/fact binding, generated dictionary vocabulary correspondence, grouped-request AND semantics and wildcard/validity interchange semantics necessary for the supported R1/R2 test subset; do not expand deferred engines.
6. **Bootstrap and recovery:** Verify essential recovery and durable journal capture with PostgreSQL and Kleio unavailable, later Kleio import and the separate gates for normal operation. Record the bounded journal treatment against [AX-07 mandatory capture](../../continuum/motivation/principle/architectural-axiom/5de2ae2c3b794c2d9f3a14efd51d564f.md#kleio-mandatory-capture-authority) during governed reconciliation.
7. **Continuum:** Reconcile the direct PRP allocation with [Themis](../../continuum/application/application-component/899d34ec491948b68aad09e507dea6d1.md#accepted-information-unit-framework-incorporation--1122), [Mnemosyne](../../continuum/application/application-component/7985e647bf9e4ca3ba70faf9e3e4ae02.md), and [Configuration and Governance Has Coherent Authority](../../continuum/motivation/constraint/7cdbc752ca2e4ebf9ee5acff84fd7400.md#architectural-content). Preserve [Operational Passport Currency](../../continuum/strategy/capability/e01dc2cb39e94febac2f525ab54aca18.md#architectural-content) and record the applicable local and global failure semantics.

## 12. Review request and standing

**Reconciliation:** The pending Continuum candidate records the replacement of earlier authorisation constructs and the remaining decisions.

**Standing:** Solution Architect-accepted design with the Role, Bootstrap Role and Passport lifecycle amendments. The integrated Continuum candidate remains pending under [HCRL 1.1.29/001](../review/1.1.29/hcrl-1.1.29-001.pending.md).
