# Design Review Proposal (DRP)

**DRP:** DRP-Authentication-Authorisation-Framework-001\
**Title:** Authentication and Authorisation Topic and Logical Model\
**Status:** Draft.000.001 — successor candidate for Solution Architect/Codex review\
**Predecessor:** `DRP-Authentication-Authorisation-Framework.md` (historical draft; preserved)\
**Prepared for:** Architecture Review\
**Prepared by:** ChatGPT, architecture peer\
**Solution Architect:** Mark Hunter\
**Date:** 2026-12-02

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

The earlier framework excluded explicit negative Criteria and deny-overrides.
**Proposed refinement:** `AuthorisationProfileItem` now distinguishes
`ADDITIVE_PRIVILEGE_GRANTING` from `SCOPED_PRIVILEGE_BLOCKING`. Applicable
blocks override additive grants **within the matched scope only**. This
refinement requires reconciliation with the existing Criterion/Criteria and
PEP-Criteria projections; arbitrary Boolean policy expressions remain outside
scope. See the companion Policy Encapsulation DRP.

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
    = UNION(contained applicable granting Criteria), subject to applicable scoped blocks

IdentityEffectiveCriteria
    = DirectCriteria
    UNION assigned AuthorisationRole Criteria
    subject to applicable scoped blocking criteria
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

Delegation currently means governed Identity / PEP-Criteria pass-off or
forwarding subject to applicable FORWARD authority.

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
-   preserves Criterion conjunction, additive granting and scoped blocking semantics;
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

## 23A. Proposed Policy Encapsulation and Shared Boundary Refinement (2026-12-02)

This successor records the Solution Architect's later proposed model, without
misrepresenting it as already incorporated into Architecture baseline 1.1.26.
Companion documents provide the full proposal:

- `DRP-Themis-Policy-Encapsulation-and-Adjudication.Draft.000.001.md`
- `DRP-Harmonia-Temporal-and-Location-Boundaries.Draft.000.001.md`

The proposed `SecurityContext` has an information envelope, function envelope,
`TemporalBoundary`, and `LocationBoundary`. In the policy model,
`AuthorisationConcern` and `AuthorisationPrivilege` specialise that context.
An `AuthorisationProfileItem` has id, mnemonic name, security concerns,
granted privileges, and an adjudication strategy. An `AuthorisationProfile`
composes profile-item references and contained-profile references.

A `Policy`/profile, the system-wide mnemonic vocabulary, client applicability,
PAP/PRP management, PDP interpretation, PEP-Context projection and local PEP
enforcement remain **distinct architectural concerns**. Authentication remains
separately provided. `ACCESS`, `CHANGE` and `FORWARD` remain distinct from CRUD.

The proposal introduces scoped blocking, which modifies the earlier purely
additive model and must be checked against the Criterion conjunction/correlation
invariant, distributed PEP-Context validity, and governance of unavailable
policy determination. Do not flatten correlated dimensions or equate policy
`DENY` with `INDETERMINATE`.

Temporal and location boundaries are reusable domain-independent constructs.
They do not encode inclusion/exclusion or the identity of the event/location
being tested. Interpretation source (e.g. event, execution, client origin) and
LOCAL/CENTRAL time-reference selection belong to the consuming/reference
context. Sophisticated temporal, location and relationship evaluation remains
deferred; representability is not proof of evaluator conformance.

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
