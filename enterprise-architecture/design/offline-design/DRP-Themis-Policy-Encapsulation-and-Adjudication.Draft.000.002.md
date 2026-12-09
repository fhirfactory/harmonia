<!-- Copyright (c) 2026 Mark Hunter. SPDX-License-Identifier: GPL-3.0-or-later -->

# DRP — Themis Policy Encapsulation and Adjudication — Draft 000.002

| Review field | Value |
| --- | --- |
| Standing | Offline proposal for Solution Architect and Codex reconciliation; **not** an accepted architecture-baseline amendment |
| Target increment | `software-0.0.0` — Themis Foundational Services |
| Integrated objective | `Harmonia-Software-R0.5.0` |
| Architectural reference | `1.1.26` (existing authority; proposed deltas explicitly identified) |
| Source | Solution Architect design discussion, 2026-12-02; existing Authentication/Authorisation DRP and Themis DesignNote |
| Related backlog | BL-0010 generic framework; BL-0011 release vocabulary; BL-0012 Logging |

## 1. Purpose and boundary

Propose the **Policy Encapsulation Model** and its adjudication semantics, as
expressed in the Solution Architect's latest model, for independent Codex
comparison against current DRPs, Architecture Continuum and existing accepted
software definitions. This is a model/behaviour contract, **not** a mandate
for specific Java inheritance, collection types, persistence schema or API
signatures. It deliberately does not implement the engine.

Themis is a platform service providing pervasive security governance. Themis
owns policy modelling, PAP/PRP/PDP semantics and Themis-built distributed PEP
capability; Petasos and Kybernetes enforce their respective routing and
operational-control boundaries through those capabilities. Internal governed
operations still require appropriate enforcement. Authentication establishes
identity and is separately provided; neither framework nor repository replaces
Kleio Audit.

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
class AuthorisationConcern extends SecurityContext { }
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
    List<String> containedProfiles;       // profile references
}
```

`AuthorisationProfileVocabulary` denotes the recognised mnemonic names,
whose values correspond to `AuthorisationProfileItem.name`. An enum was
illustrated by the Solution Architect; the governance and extensibility of the
actual vocabulary representation require confirmation, not an automatic fixed
Java enum requirement.

The **Policy** is a governed collection/composition of mnemonic-defined items;
the mnemonic itself is **not a Policy**. A Client is a separately governed
participant with a mandatory Policy Filter. The repository's management of
profiles, vocabulary and clients must not collapse those distinct identities.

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
item. Internal agreement on a complete item is a single YES/NO result for the
requested context, not a source of arbitrarily recombined permissions.

The additive rule is **OR across completed item decisions**:

`PERMIT(request) = EXISTS applicable item WHERE ItemGrants(item, request)`

An example to reject: if item A grants Compartment A + READ and item B grants
Compartment B + WRITE, A + WRITE must **not** become permitted by combining
information from the first with function from the second. The same invariant
applies when nested profiles are resolved, at the PDP and in local enforcement.
The complete item's semantics must remain intact; this does not require a new
concern-to-privilege association class merely to perform OR. The precise
conjunction/disjunction and cardinality rules **within one item**, where
multiple concerns or privileges are present, are a bounded semantic detail
requiring explicit test cases before implementation. They cannot accidentally
widen authority, and Junie must not infer their meaning from Java List types.

The proposed request/adjudication chain is:

1. A caller presents a trusted `AuthorisedId.PassportX` and governed request
   `Context` to a Themis-owned PEP/PDP agent in the same JVM.
2. The locally available governed mapping `AuthorisationMap<Role, Profile>`
   identifies the identity's applicable profiles, including assignments and
   profile containment as authorised by Themis.
3. Profiles resolve to complete profile items, preserving correlation.
4. The decision engine evaluates each complete **applicable** additive item
   against the request, producing OR over item decisions, not across fields.
5. No matching complete grant produces **DENY**. Missing, invalid, unsupported
   or unavailable *required* authority cannot produce a permissive result.

The `AuthorisationMap<Role, Profile>` is a proposed association contract, not
yet a specified map storage layout or replacement for the existing
`AuthorisationRole`, direct Criteria assignments or governed role bindings.

### 3.1 Strategy allocation by capability release

The **information model represents both** `ADDITIVE_PRIVILEGE_GRANTING` and
`SCOPED_PRIVILEGE_BLOCKING`. **R1/R2 evaluates only additive grants**. Future
support for scoped blocking means a matching block overrides a grant *within
the blocked scope*, but the formula
`AnyApplicableGrant AND NOT AnyApplicableBlock` is **future semantics only**.
The existing positive `Criterion` / `Criteria` and PEP-Criteria contracts remain
positive in R1/R2; no negative Criterion execution is authorised here.

An R1/R2 policy activation, applicable composition or local adjudication
**must reject an unsupported blocking item**, including one reachable via a
nested profile. An otherwise adequate grant cannot cause PERMIT if the
applicable policy composition contains unsupported semantics. Do not interpret
unsupported items as empty, inapplicable, or non-blocking. The exact
transactional activation and fallback behaviour against a valid previous
snapshot remain to be established; enforcement fails closed.

| R1/R2 scenario | Required result |
| --- | --- |
| One complete applicable additive grant | PERMIT |
| Two complete applicable additive grants | PERMIT (OR across items) |
| Compartment A + READ item and Compartment B + WRITE item; request A + WRITE | DENY |
| No complete applicable grant | DENY |
| Sufficient grant plus applicable unsupported blocking item (direct or nested) | Reject policy/adjudication; no PERMIT or derived positive authority |
| Required authoritative determination unavailable | INDETERMINATE; fail closed at enforcement boundary |

### 3.2 Passport and local Themis agent

**The Passport is an identity-bound reference to applicable authorisation
profiles**, not a flattened collection of permissions or pre-adjudicated
answers. Its conceptual contents include the authorised identity, applicable
profile references, and sufficient authority/version/validity provenance for
safe resolution. Do not prescribe its Java class layout or equate its
references with permissions.

A developer uses the conceptual call `SecurityCheckHere(Passport, Context)`.
The enforcement/adjudication function is Themis-provided through a PEP/PDP
agent resident in the same JVM; it is not a developer-built policy evaluator.

A component **explicitly registers its known authorisation contexts at
startup** with the JVM-resident Themis agent. At startup the agent can resolve
and prepare the governed definitions needed for local adjudication. Runtime
Passport/profile interpretation may then be performed locally without a
central PDP round-trip per ordinary check, provided the prepared definitions,
profile references and security facts are sufficiently authoritative, current
and valid. Compile-time known contexts facilitate this model but do **not**
imply automatic discovery or implicit registration.

**Registration is not a grant**: it describes potential security questions,
not an identity's privileges. A component must not execute a governed
operation before its required contexts are successfully registered and usable.

Dynamic message/IU security facts can require exceptional additional
adjudication. Such cases are still governed by Themis and cannot bypass an
Information Unit's effective security requirements. If the local agent lacks
a required authoritative fact or current policy, the check does not permit
by default. Policy currency, revocation and retrieval/recovery require a
separately governed local snapshot/refresh contract.

**Existing architectural correspondence:** `PEP-Context`, `PEP-Criteria` and
Passport are not presumed synonyms. The earlier precomputed-criteria design
must be reconciled to this reference-based Passport/local evaluator model,
including offline continuation with valid prepared authority and the existing
G01 ID-only processing-component delegation rule. No component hop is thereby
licensed to forward a caller's enforcement material.

### 3.3 Security decision consequences at owned execution points

`SecurityCheckHere` is not a bare instruction to do nothing when authorisation
fails. Each consuming component must define meaningful execution outcomes for
PERMIT, policy DENY, unavailable/INDETERMINATE authority, and unsupported or
invalid security context. Themis owns decision and enforcement semantics; the
host component owns its operation's consequences. A failed check must not
publish or persist unauthorised results.

For Ergon, the dominant bounded enforcement locations are **explicit Camel
Route Checkpoints**, where the framework manages transitions and standard
unhappy paths, and **additional READ operations inside `Ergon.process()`**,
where application logic must handle unavailable or denied information access.
The suggested ~75% Checkpoint share is a design expectation, not measured
coverage or a required numerical target. A pre-processing check and a
pre-publication check may demand different safe responses. Operational failure,
policy denial and inability to determine authority must remain distinguishable
for retry, audit, Praxis and Assurance. Themis does not take ownership of Ergon
workflow, Petasos routing, or Kleio Audit.

## 4. Shared boundary dimensions

`SecurityContext` refers to reusable `TemporalBoundary` and
`LocationBoundary`, not constructs owned by Themis. Their forms and exclusions
are documented in `DRP-Harmonia-Temporal-and-Location-Boundaries.Draft.000.002.md`.
The containing/referencing context decides which event-time/location is tested,
and provides the `LOCAL`/`CENTRAL` time-reference flag; the boundary does not
itself encode those choices. **Inclusion/exclusion is applied externally** by
the consumer/adjudicator, not by either boundary object.

Initial representation of these dimensions does **not** assert that R1/R2
engines implement recurring-time, client-origin location or relationship-graph
authorisation. Relationship traversal was explicitly deferred to R3; other
advanced temporal/location evaluation is future/unallocated pending authority.

## 5. Themis/host responsibility and repository separation

- **Policy vocabulary:** Governs system-wide mnemonic meanings. Actual
  release-specific vocabulary content is BL-0011 (FHIR R4 is the initial
  candidate reference domain, not the framework's core schema).
- **Policy/profile model:** Represents named items and composable profiles.
- **PAP:** Governs administration/lifecycle of the Authorisation Model.
- **PRP:** Owns authoritative policy repository semantics; persistence may be
  delegated without surrendering Themis authority.
- **PDP:** Reasons over policies, identity and relevant context to issue
  determinations and/or derived Criteria/PEP-Context.
- **Themis PEP:** Distributed enforcement capability owned by Themis,
  deployed at the component that can prevent the action. PEP-Context is a
  contextual policy projection, not the full Policy Repository.
- **Petasos:** Host routing/distribution enforcement boundary.
- **Kybernetes:** Host operational-participation enforcement boundary.
- **Other components:** Enforce applicable internal operations through
  Themis-governed PEP, not independent reinterpretations of policy.

A Client's mandatory filter is not equivalent to explicit calls within
application methods. Both requested and unavoidable enforcement paths must
be accounted for at their actual owned boundaries.

## 6. Architectural correspondence requiring Codex adjudication

1. **Negative criterion conflict:** The earlier
   `DRP-Authentication-Authorisation-Framework.Draft.000.002.md` §8 explicitly excludes
   negative Criteria/deny-overrides. Scoped blocking is representable in the model, but executable negative
   Criteria are **not** included in R1/R2; the earlier constraint remains
   operative for those releases.
2. **Conjunction/correlation:** The complete profile item is the additive OR
   unit. Preserve internal matching and positive Criterion correlation;
   specify within-item list semantics without cross-item grants.
3. **Model naming:** Determine whether `AuthorisationProfile` maps to existing
   `AuthorisationRole`/Criteria or is distinct. No silent synonym or duplicate
   canonical model.
4. **Action semantics:** Keep `ACCESS`, `CHANGE`, `FORWARD` distinct from CRUD
   and information-specific operations. Explain their mapping to function masks.
5. **SecurityContext naming:** Reconcile proposed policy-envelope
   `SecurityContext` with existing IU/operational context and
   Jakarta/JAX-RS `SecurityContext`; avoid accidental conflation.
6. **PEP/PDP:** Preserve `PEP-Context`, valid cached Criteria during PDP
   unavailability, and the distinction between DENY and INDETERMINATE.
7. **Policy ownership:** Themis PRP owns authority; reconcile delegated durable
   persistence with early software increments and the later Mneme/Mnemosyne
   work, without inventing a second authoritative repository.
8. **Temporal/location:** Confirm common Core Object ownership, sources,
   unknown/ambiguous values and deferrals without overdesigning evaluators.

## 7. Codex reconciliation follow-ups

The independent `Themis-Authorisation-and-Boundaries-Reconciliation-Report.md`
identified further issues not settled merely by changing the Passport:

- **Naming:** distinguish policy-envelope `SecurityContext`, IU-side
  SecurityMetadata, transmitted `ThemisSecurityContext`, `PEP-Context` and
  Jakarta's SecurityContext. Qualified names remain to be reviewed.
- **Role/profile authority:** keep governed Identity assignments, direct
  Criteria, `AuthorisationRole`, mnemonic vocabulary and profile composition
  distinct. Profiles do not automatically replace assignable roles.
- **Resolution:** resolve missing/ambiguous/cyclic/incompatible profile
  references and versioned policy snapshots without fabricating permission.
- **Trusted facts:** record which protected object, action, client and
  effective information-security attributes each selector consumes;
  missing compulsory attributes do not act as universal masks.
- **Persistence/bootstrap:** `software-0.0.0` needs a governed durable PRP
  and bootstrap security path before Mneme/Mnemosyne increments arrive. Do
  not assign a second authoritative repository or silently assume late
  services are already deployed.
- **Delivery:** BL-0010/0011 still carry the superseded map contract; the
  roadmap must include `software-0.0.0` and identify Logging as BL-0012.
  These require a separate bounded backlog/roadmap edit and review.

None of these review items authorises implementing R1/R2 blocking, complex
recurrence matching or geospatial authorisation.

## 8. Review standing

This is a **proposed architecture-refinement draft** for Codex independent
cross-check and Solution Architect adjudication. Do not reclassify it as
accepted ADD/RAD/Continuum material, revise historical DRPs or implement code.
The model is intentionally tight at the architectural boundary and open as to
internal class decomposition, algorithms, threading, persistence mechanics and
API-specific engineering choices assigned to Junie.
