# Design Review Proposal (DRP)

**DRP:** DRP-Authentication-Authorisation-Framework-001\
**Title:** Authentication and Authorisation Topic and Logical Model\
**Status:** Draft.000.004 — successor candidate for Solution Architect review\
**Predecessor:** [Draft.000.003](DRP-Authentication-Authorisation-Framework.Draft.000.003.md)\
**Prepared for:** Architecture Review\
**Prepared by:** ChatGPT, architecture peer\
**Solution Architect:** Mark Hunter\
**Date:** 2026-12-02

The [Candidate 002 reconciliation report][review] records corrections and
open decisions. Draft.000.001 records the unresolved unversioned predecessor
locator. [Draft.000.001](DRP-Authentication-Authorisation-Framework.Draft.000.001.md)

## 1. Proposal

Formalise the reusable Harmonia **Authentication and Authorisation
Framework** as explicit Topic and logical Class architecture.

The framework preserves a strict boundary:

``` text
Authentication
    establishes WHO an Individual or System is

Authorisation
    establishes WHAT that authenticated Identity may do
```

Authentication is a Separately Provided Capability (SEP). Themis
consumes trusted authenticated Identity; Themis does not authenticate
Identity.

Themis owns Harmonia authorisation policy association, reasoning and
enforcement semantics.

This DRP does not prescribe an identity provider, policy product, wire
protocol, persistence model or implementation framework.

## 2. Existing Architectural Position

The current architecture establishes:

-   trusted Identity is established before governed activity;
-   authentication is normally supplied by an external standards-based
    identity provider;
-   Harmonia does not own credential, password or MFA management;
-   Themis owns and manages the Harmonia Authorisation Model;
-   Themis provides PAP, PRP and PDP responsibilities;
-   enforcement occurs through distributed Themis-owned Policy
    Enforcement Point capability at the component capable of preventing
    an action;
-   policy, Criteria and enforcement determination are distinct;
-   authorisation actions include ACCESS, CHANGE and FORWARD and SHALL
    NOT collapse into CRUD;
-   absence of a matching applicable permission results in DENY;
-   unavailable authoritative policy determination is distinct from
    DENY;
-   PEP-Context supplies Identity-specific precomputed PEP-Criteria for
    constrained local enforcement;
-   security context is operational context and does not automatically
    become persisted information content.

This DRP formalises those semantics into reusable model constructs.

## 3. Architectural Position

Proposed foundational neighbourhood:

``` text
model
└── security
    ├── authentication
    └── authorisation
```

The exact final package location is a review matter. The important
architectural separation is that Authentication and Authorisation are
peer security concerns, not one nested inside the other.

The implementation root `net.fhirfactory.harmonia` is omitted from
architectural package names.

## 4. Authentication Topic Model

### 4.1 Authentication

**Topic:** `Authentication`

The process by which a trusted assertion of Identity is established for
an Individual or System.

Authentication establishes Identity; it does not establish Harmonia
permissions.

### 4.2 AuthenticationRequirement

**Topic:** `AuthenticationRequirement`

The authentication condition that must be satisfied before a governed
interaction or operation may proceed.

The Topic permits architecture to state that an Interaction requires
trusted authenticated Identity without coupling the Interaction to OIDC,
OAuth, Keycloak, MFA implementation or another provider mechanism.

Candidate conceptual states may include:

``` text
Required
NotRequired
Inherited
```

No final ValueSet is proposed by this DRP.

### 4.3 AuthenticatedIdentity

The existing `Identity` concept should be reused where its semantics are
sufficient.

A separate `AuthenticatedIdentity` Topic should be introduced only if
review determines that the state "Identity whose authentication
requirement has been satisfied" requires first-class semantic
representation.

Authentication identity SHALL remain distinct from:

-   Information Unit identity;
-   represented entity identity;
-   PractitionerCapacity;
-   AuthorisationRole;
-   Business Role.

## 5. Authorisation Topic Model

Proposed semantic structure:

``` text
Authorisation
├── Requirement
│   ├── Action
│   ├── Information
│   │   ├── Compartment
│   │   └── Classification
│   ├── Function
│   │   ├── Name
│   │   └── Scope
│   └── TemporalConstraint
├── Criterion
├── Criteria
├── AuthorisationRole
├── PEP-Criteria
├── PEP-Context
└── Determination
```

This is semantic structure, not a mandatory object hierarchy.

## 6. AuthorisationRequirement

**Topic:** `AuthorisationRequirement`

A structured statement of the authorisation dimensions that must be
satisfied for a proposed governed action.

An Authorisation Requirement may include:

``` text
Action
Information.Compartment
Information.Classification
Function.Name
Function.Scope
TemporalConstraint
```

The requirement is representation-independent.

The architecture SHALL NOT define a monolithic `RequirementMask` as the
semantic model.

Individual dimensions may later have efficient logical representations,
including bit sets or masks where appropriate.

Not every dimension is necessarily a mask.

## 7. Governed Authorisation Actions

The current authorisation action vocabulary includes:

``` text
ACCESS
CHANGE
FORWARD
```

These describe authorisation intent and SHALL NOT be collapsed into
information-operation verbs such as CREATE, READ, UPDATE, DELETE or
SEARCH.

The two dimensions may be used together.

Examples:

``` text
Authorisation.Action = ACCESS
Information.Action   = READ

Authorisation.Action = CHANGE
Information.Action   = UPDATE

Authorisation.Action = ACCESS
Information.Action   = SEARCH

Authorisation.Action = FORWARD
Information.Action   = TRANSMIT
```

This preserves the difference between permission and the information
operation being attempted.

## 8. Criterion

**Existing concept:** `Criterion`

A Criterion represents one governed permitted combination of applicable
authorisation dimensions.

Conceptually:

``` text
Criterion =
    Information.Compartment
    AND Information.Classification
    AND Function.Name
    AND Function.Scope
    AND applicable TemporalConstraint
```

Dimensions within one Criterion are conjunctive.

Between Criteria, grants are additive:

``` text
EffectiveCriteria =
    Criterion A
    UNION Criterion B
    UNION Criterion C
```

Only explicitly governed combinations have authorisation meaning.

No matching applicable Criterion means DENY.

The existing positive `Criterion` expresses one governed permitted
combination in Criteria and derived PEP-Criteria. In the proposed policy
model, the PDP evaluates each complete `AuthorisationProfileItem` as the
additive adjudication unit. Preserve Criterion conjunction at the enforcement
boundary. The exact correspondence from the policy item to effective Criteria
remains open. The conceptual `AuthorisationProfileItem` model can **represent**
`ADDITIVE_PRIVILEGE_GRANTING` and `SCOPED_PRIVILEGE_BLOCKING`, but R1/R2
executes **additive granting only**. Scoped blocking / deny override is a
future adjudication capability, *not* an R1/R2 negative Criterion or
PEP-Criteria change. Policies containing applicable unsupported blocking
semantics, including through nested profiles, cannot be activated or evaluated
as if those items were absent. See the companion Policy Encapsulation DRP.

## 9. Correlation Invariant

A logical representation SHALL preserve correlation between dimensions
belonging to the same Criterion.

For example:

``` text
Criterion 1 = Compartment A AND Function X
Criterion 2 = Compartment B AND Function Y
```

MUST NOT be flattened into independent global masks that accidentally
imply:

``` text
Compartment A AND Function Y
Compartment B AND Function X
```

Therefore efficient representations may exist inside individual
Requirement or Criterion dimensions, but the Criterion remains the
semantic unit of permitted conjunction.

This is a critical conformance requirement.

## 10. Criteria and AuthorisationRole

**Criteria** represents an additive collection of Criterion instances.

Criteria collections may support nesting for management and reuse
provided flattening retains the same additive semantics.

**AuthorisationRole** is an existing governed assignable collection of
Criteria and/or Criteria collections.

``` text
EffectiveCriteria(AuthorisationRole)
    = UNION(contained complete positive Criteria)

IdentityEffectiveCriteria
    = DirectCriteria
    UNION assigned AuthorisationRole Criteria

R1/R2: additive positive Criteria only; no executable scoped blocking.
```

AuthorisationRole SHALL remain distinct from:

-   PractitionerCapacity;
-   FHIR PractitionerRole;
-   Domain03 Business Role.

PractitionerCapacity may supply operational context to authorisation
reasoning but does not itself confer authority.

## 11. PEP-Criteria

**Existing concept:** `PEP-Criteria`

The precomputed Identity-specific set of permitted combinations derived
by Themis for constrained local enforcement.

PEP-Criteria is not:

-   the complete Authorisation Model;
-   an arbitrary policy language;
-   a monolithic GrantedMask.

The logical representation may optimise individual dimensions, but it
SHALL preserve the Criterion correlation invariant.

## 12. PEP-Context

**Existing concept:** `PEP-Context`

The Themis-derived operational enforcement context established for an
authenticated Identity and supplying applicable PEP-Criteria.

Conceptually:

``` text
PEP-Context
├── Identity
├── PEP-Criteria
├── applicable contextual state
└── sufficient provenance/reference for governed derivation
```

The exact schema remains unresolved.

The same authenticated Identity may have different PEP-Contexts for
materially different relevant contexts.

PEP-Context is operational context and SHALL NOT automatically become
persisted Information Unit content.

## 13. AuthorisationDetermination

**Topic:** `AuthorisationDetermination`

The result of applying applicable authorisation semantics to a
particular Authorisation Requirement.

At minimum the semantic model SHALL distinguish:

``` text
PERMIT
DENY
INDETERMINATE / authoritative determination unavailable
```

The exact controlled vocabulary is subject to review.

Critically:

``` text
DENY ≠ authoritative policy determination unavailable
```

A boundary may deliberately project these outcomes differently, but the
internal semantic distinction SHALL be preserved.

## 14. Policy Enforcement Point

Policy enforcement occurs at the component capable of preventing the
proposed governed action.

The PEP capability and enforcement semantics remain Themis-owned even
when the PEP is embedded within another Harmonia component.

A PEP performs constrained deterministic evaluation against:

-   authenticated Identity context;
-   the Authorisation Requirement;
-   effective information Compartment;
-   effective information Classification;
-   Function.Name;
-   Function.Scope;
-   applicable temporal state;
-   valid PEP-Criteria.

A PEP SHALL NOT become an independent general-purpose policy
interpreter.

Host components SHALL NOT independently reinterpret Themis policy.

The proposed JVM-local Themis agent in §23A must preserve the distinction
between authoritative Themis PDP adjudication and constrained PEP
enforcement at the point capable of preventing the operation.

## 15. PAP, PRP and PDP

Themis owns:

**PAP --- Policy Administration Point**\
Management and lifecycle of the Authorisation Model.

**PRP --- Policy Repository Point**\
Authoritative repository semantics for the Authorisation Model.

**PDP --- Policy Decision Point**\
Authoritative reasoning over policy, authenticated Identity and
applicable context.

Persistence of PRP information may be delegated through normal Harmonia
information-management/persistence services without transferring model
ownership.

The PDP may produce an immediate determination and/or reusable
PEP-Criteria through PEP-Context.

## 16. Effective Information Security Attributes

Absence of explicit security metadata SHALL NOT mean unrestricted
information.

Where Compartment and/or Classification are required but not explicitly
available, effective values must be established by governed
deterministic rules.

If required effective values cannot be established, enforcement fails
closed.

Deriving effective security attributes for authorisation is distinct
from permanently assigning those attributes to an Information Unit.

Exact derivation ownership and precedence remain outside this DRP.

## 17. Temporal Validity and Revocation

Temporal validity and revocation are distinct.

``` text
Temporal validity
    = predetermined applicability bounds

Revocation
    = withdrawal of otherwise valid authority
```

Revocation SHALL NOT be represented merely as expiry.

Propagation/invalidation of already-issued PEP-Criteria and PEP-Contexts
remains unresolved.

## 18. Delegation / Forwarding

For G01 delegation between processing components, pass only the calling
agent's ID. Themis resolves the applicable authority under trusted context
at invocation. The serving component retains enforcement and applicable
FORWARD authority is required. The caller's credentials, Passport, profile
and PEP-Criteria are excluded from the delegation exchange. The earlier
Identity / PEP-Criteria pass-off wording describes broader unresolved
delegation representation. [Accepted G01 §§4 and 7][ergon]

Delegation SHALL preserve provenance sufficient to identify:

-   originating Identity;
-   receiving/acting Identity;
-   source of delegated authority.

Delegation establishes neither unrestricted impersonation nor automatic
authority broadening.

Detailed delegation mechanics remain deferred.

## 19. Proposed Logical Class Model

Candidate logical namespace:

``` text
model.security.authentication
    AuthenticationRequirement

model.security.authorisation
    AuthorisationRequirement
    Criterion
    Criteria
    AuthorisationRole
    PepCriteria
    PepContext
    AuthorisationDetermination
```

Existing logical Classes/DataObjects SHALL be reused where semantically
equivalent.

Candidate efficient logical structure:

``` text
AuthorisationRequirement
    actionMask
    compartmentMask
    classificationMask
    functionMask
    scopeMask
    temporalConstraint
```

This structure is illustrative.

It establishes only that individual dimensions may use efficient logical
representations.

It SHALL NOT imply that all dimensions are masks or that a monolithic
RequirementMask exists.

A Criterion may use a structurally parallel representation while
preserving its conjunction as a single correlated permission.

## 20. Proposed Topic Registry Changes

**Reuse/formalise existing** - Identity - Criterion -
AuthorisationRole - PEP-Criteria - PEP-Context

**Candidate additions/formalisations** - Authentication -
AuthenticationRequirement - Authorisation - AuthorisationRequirement -
AuthorisationAction - Criteria - AuthorisationDetermination -
TemporalAuthorisationConstraint

**Reuse controlled nomenclature** - Information.Compartment -
Information.Classification - Function.Name - Function.Scope

Existing semantically equivalent Topics SHALL be reused rather than
duplicated.

## 21. Proposed Class Registry Changes

Subject to Architecture Review:

``` text
model.security.authentication.AuthenticationRequirement

model.security.authorisation.AuthorisationRequirement
model.security.authorisation.Criterion
model.security.authorisation.Criteria
model.security.authorisation.AuthorisationRole
model.security.authorisation.PepCriteria
model.security.authorisation.PepContext
model.security.authorisation.AuthorisationDetermination
```

Exact package structure and class names require reconciliation against
current Continuum Classes/DataObjects before canonicalisation.

## 22. Explicitly Not Prescribed

This DRP does not prescribe:

-   production identity provider;
-   Keycloak-specific model semantics;
-   credential storage;
-   MFA mechanism;
-   policy language;
-   OPA, Cedar, Casbin or other policy engine;
-   PEP wire format;
-   PEP-Context serialization;
-   cache/distribution mechanism;
-   mask width or bit allocation;
-   Java implementation type;
-   persistence schema;
-   authorisation UI;
-   revocation propagation mechanism;
-   arbitrary Boolean policy expressions.

## 23. Conformance Expectations

A conformant implementation:

-   obtains trusted authenticated Identity before operations requiring
    authentication;
-   does not treat authentication as authorisation;
-   uses Themis-owned authorisation semantics;
-   represents proposed action as a structured Authorisation
    Requirement;
-   preserves Criterion conjunction and additive granting in R1/R2;
-   represents scoped blocking without executing it in R1/R2 and rejects
    unsupported applicable policy safely;
-   preserves correlation between Criterion dimensions;
-   distinguishes ACCESS, CHANGE and FORWARD from CRUD/search
    operations;
-   defaults to DENY when no applicable permission exists;
-   distinguishes DENY from inability to obtain authoritative
    determination;
-   fails closed when required effective security attributes cannot be
    established;
-   does not persist operational PEP context as Information Unit content
    by default;
-   does not create independent component-specific interpretations of
    Themis policy.

## 23A. Policy, Passport and shared-boundary refinement

This is a **candidate reconciliation** against the accepted Architecture
1.1.26, the three original Draft.000.001 DRPs and the independent Codex peer
report. It does not modify accepted historical architectural authority.

The proposed policy-envelope `SecurityContext` has information and function
`TopicMask` envelopes and references to reusable `TemporalBoundary` and
`LocationBoundary`. A complete `AuthorisationProfileItem` contains its
`AuthorisationConcern` applicability and `AuthorisationPrivilege` scope and
has an adjudication strategy. The **OR is across fully evaluated additive
items**, never independently across concerns/privileges or dimensions from
separate items. Within-item matching is specified below in §23B: AND across populated
context dimensions, OR among alternative masks/concerns/privileges, AND
between matched concern and matching privilege, and OR only across complete
items. Conformance tests must enforce this correlation.

The identity-bound **Passport carries applicable profile references**, rather
than a flattened collection of privileges or positive decisions. The proposed
`AuthorisationMap<Role, Profile>` associates governed roles and profiles but
is not automatically a replacement for existing `AuthorisationRole` and
direct-assignment authority. Policy definitions, passport provenance, version
and currency remain governed by Themis.

Developers call the conceptual `SecurityCheckHere(Passport, Context)` through
a Themis-owned **JVM-local PEP/PDP agent**. Components explicitly register
their known authorisation contexts with that agent at **startup**.
The agent prepares the applicable governed context definitions for ordinary
local adjudication when applicable authority is established and current.
A successfully registered context is not itself authority, and the host cannot
process governed operations until required contexts are usable. Exceptional
message/Information Unit details can require additional security evaluation.

**Execution boundary:** Reuse the existing Camel route and explicit framework
Checkpoints for Ergon's inbound admission and independent outbound release or
handoff gates. G03 H02 and H09 record the outcomes of the corresponding PEPs.
The framework prevents the affected operation when authority is
denied or cannot be established. Additional READs inside `Ergon.process()`
require a check before access and may need processing-specific failure handling.
The serving component retains enforcement at its own boundary. Preserve
separate processing and release outcomes and distinguish DENY, INDETERMINATE
and operational failure. [Accepted G01][ergon] · [G03 framework][checkpoints]

**Compatibility obligation:** The existing `Criterion`, `Criteria`,
`PEP-Criteria` and `PEP-Context` authority must be explicitly reconciled with
the locally prepared policy/Passport model, including currency, revocation,
valid-in-flight continuation and G01's **identity-only** processing-component
handoff. The approved Passport Principle requires a preconstructed Themis
snapshot of effective authorisation capability and allows availability by
governed reference. Valid and sufficient established authority supports
in-flight enforcement during PDP unavailability. New, renewed or replacement
contexts require authoritative Themis PDP processing. The identity/reference correspondence to PEP-Criteria remains under
review; §23B now defines the agreed polling and bounded disconnected
continuity contract. R1/R2 performs additive granting only,
with default DENY and safe refusal of unsupported applicable blocking items.
[Passport Principle][passport-principle] · [Valid-context constraint][valid-context] · [New-context constraint][new-context]

Shared boundaries are descriptive, not intrinsic inclusion/exclusion rules.
Their tested time/location source and LOCAL/CENTRAL interpretation are supplied
by the referencing context. Advanced temporal/location adjudication and
relationship traversal are not included in this foundation merely because
the descriptors are representable.

The independent Codex reconciliation also raises policy resolution/cycles,
trusted selector inputs, policy snapshot identities, early PRP durable
persistence/bootstrap, and BL-0010/BL-0011 plus roadmap corrections. Those
are architectural follow-ups, not unconstrained implementation assignments.
See the [Policy Encapsulation DRP][policy], [Shared Boundaries DRP][boundaries]
and the [Candidate 002 reconciliation report][review].

## 23B. Subsequent Solution Architect decisions — 2026-12-02

These decisions supersede the matching, Passport, synchronisation and
bootstrap questions raised in Draft.000.003. Their incorporation remains
subject to architectural review.

**Complete-item additive decision:** A single `SecurityContext` requires
AND across all its populated information, function, temporal and location
dimensions. Within each information/function envelope, multiple `TopicMask`
alternatives are OR. Within a single `AuthorisationProfileItem`, any
matching concern suffices for applicability; any matching privilege
suffices for authority; applicability AND authority are both required.
Complete additive item results are OR, with no cross-item recombination.
If multiple conditions must both hold, combine them within one constrained
concern instead of separate alternative concerns.

**Explicit wildcard defaults:** The default `SecurityContext` constructor
supplies explicit universal/wildcard scope for all four envelopes, rather
than using `null` to denote unrestricted. Information/function `TopicMask`
universal semantics must follow their accepted definition. Temporal/location
wildcard representation remains a shared-model detail. Empty lists,
invalid masks and missing required trusted facts cannot create a grant.
An explicit wildcard is not permission to ignore required IU security.

**Identity → active Role → Passport:** `Person → Identity.Credential → Role
→ Profile` is the human role-assignment chain. A person may be *eligible*
for several roles but selects **one** during authentication. Its selected
role remains fixed for the Passport's life; role switching requires a new
Passport. Role-eligibility withdrawal revokes the existing Passport for
that role. Profile-definition changes do not themselves require Passport
reissuance; profile references resolve to CURRENT authoritative definitions.
Existing direct Criteria and non-human identity arrangements require
correspondence to the accepted role/assignment model without silently
accumulating multiple human roles.

**Subsystem and local-agent contract:** Themis includes Central and
Satellite/Agent as one logical subsystem. Each component explicitly
registers its known contexts with its JVM-local Themis agent at startup.
The Satellite derives the required policy subset from registered contexts
**and** active/passport-presented profiles, fetching newly required policy
before granting an operation. It polls Central for a change indicator,
then refreshes the **complete relevant subset**, validates and atomically
replaces its local policy snapshot. Other subsystems may similarly have
Central/Satellite/Client parts without requiring push/delta distribution.
Polling interval and maximum disconnected-validity period are Harmonia
**release configuration items**. A disconnected agent may use its last
valid authoritative snapshot only while within that bound, without
ignoring known expiry/revocation. Reconnection alone does not re-establish
authority. The snapshot-to-PEP-Context/PEP-Criteria derivation must preserve
accepted in-flight and new-context requirements.

**Initial PRP test bootstrap:** `software-0.0.0` development/test uses an
**in-memory H2** database and a **discrete, repeatable policy dataset
loader** for future test harnesses. This validates the PRP logical
contract, not durable production authority. The persistence abstraction
must not make H2 part of canonical policy semantics; integration with
Mneme/Mnemosyne comes later. The test loader is not a PAP.

**Enforcement consequences:** G03 Camel route Checkpoints are the normal
framework-managed Ergon admission/release gates. Other required READ checks
occur inside `Ergon.process()` and are handled at their operation boundary.
DENY, INDETERMINATE, invalid/unsupported authority and operational failure
remain distinct; a failed check prevents its *own* governed operation,
not necessarily a separately authorised prior persistence outcome.

**Still open for review:** policy-snapshot-to-positive-Criterion/PEP-Context
mapping; trusted fact/assignment and version-resolution details;
revocation propagation latency implications; precise temporal/location
wildcard representation; production durable persistence and rollout
acceptance. These are not licences to invent a parallel policy engine.


## 24. Open Questions / Matters for Review

1.  Final Package hierarchy beneath `model.security`.
2.  Whether `AuthenticationRequirement` needs a controlled ValueSet and
    its values.
3.  Whether `AuthorisationAction` is a Topic, ValueSet, or both
    structural definition and runtime dataset.
4.  Final logical representation of Requirement and Criterion
    dimensions.
5.  Whether `Criteria` warrants a first-class Topic/Class or is
    collection semantics around Criterion.
6.  Final naming of `PepCriteria` and `PepContext` Classes.
7.  Exact semantic model for `AuthorisationDetermination`.
8.  Revocation/invalidation semantics.
9.  Effective Compartment/Classification derivation ownership and
    precedence.
10. Relationship between this framework and Information Unit security
    metadata after both DRPs are accepted.
11. Within-item matching is established in §23B; verify its conformance
    cases rather than reopen the combining rules.
12. Profile/role/identity assignment, policy reference identity, version
    resolution, cycle/unknown handling and local snapshot refresh.
13. Relationship of Passport profile references and local prepared contexts
    to accepted PEP-Criteria/PEP-Context authority and G01 ID-only delegation.
14. Initial development/test PRP bootstrap is established as H2 plus a
    discrete loader; production durability remains a later dependency.
15. Release-specific minimum context validity and unsupported-policy
    enforcement criteria.

## 25. Review Decision

**Decision:** Pending\
**Decision authority:** Solution Architect / Architecture Review\
**Decision notes:**

(To be completed during review.)

## 26. Post-Decision Actions

If accepted:

1.  reconcile candidate Topics against the current Topic registry;
2.  establish accepted Package hierarchy;
3.  update/rehome existing Themis-related DataObjects without changing
    canonical identity unnecessarily;
4.  add accepted missing Topics and Classes;
5.  establish explicit semantic realisation relationships;
6.  update dependent Interaction DRPs to reference
    AuthenticationRequirement and AuthorisationRequirement rather than
    restating security semantics;
7.  use the canonical framework as implementation constraint.

[review]: Themis-Authorisation-and-Boundaries-Candidate-002-Reconciliation-Report.md
[policy]: DRP-Themis-Policy-Encapsulation-and-Adjudication.Draft.000.003.md
[boundaries]: DRP-Harmonia-Temporal-and-Location-Boundaries.Draft.000.003.md
[ergon]: DRP-Ergon-Authorisation-and-Identity-Delegation.Final.001.md#4-architectural-definition
[checkpoints]: DRP-Harmonia-Processing-Framework-and-Checkpoints.Final.001.md
[passport-principle]: ../../continuum/motivation/principle/architectural-axiom/284b53f4a3c54acdba9e707124e997b8.md#approved-definition
[valid-context]: ../../continuum/motivation/constraint/5a6285eb1a1646e1badd693b8c175f01.md
[new-context]: ../../continuum/motivation/constraint/80629d4c229e4b7095d011bf77d704aa.md
