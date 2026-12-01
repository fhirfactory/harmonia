<!-- Copyright (c) 2026 Mark Hunter. SPDX-License-Identifier: GPL-3.0-or-later -->

# DRP — Themis Policy Encapsulation and Adjudication — Draft 000.001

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

## 3. Proposed adjudication

The AuthorisationConcern specifies the scope of the question being assessed.
The AuthorisationPrivilege specifies the corresponding authority or restriction
associated with the matched concern. Their **information and function envelopes
remain correlated within the item**: do not flatten separate envelopes into
unrelated global masks or fabricate cross-combinations.

- Applicable `ADDITIVE_PRIVILEGE_GRANTING` items combine by logical **OR**.
- An applicable `SCOPED_PRIVILEGE_BLOCKING` item prohibits the matched
  information/function operation **within its scope**, even where another
  item grants it.
- A block does not revoke unrelated privileges outside the matched scope.
- Absent an applicable grant, authorisation defaults to **DENY**.
- An authoritative policy determination that cannot be obtained is
  **INDETERMINATE**, not a false statement that the policy denied the request;
  enforcement nonetheless fails closed as required by governing context.

For a request scoped to a particular operation:

`Authorised = AnyApplicableGrant AND NOT AnyApplicableBlock`.

This formula presumes **trusted identity and current applicable context** are
already established. The exact cross-list matching and cardinality semantics
for several concerns and several privileges in one item require explicit
reconciliation against existing Criterion conjunction; do not silently assume
an implementation algorithm. Recursive `containedProfiles` requires cycle and
reference-handling rules, likewise for follow-up design/review.

### Simple verification cases

| Scenario | Expected outcome |
| --- | --- |
| One matching additive grant, no block | PERMIT |
| Two independent applicable grants | PERMIT (OR) |
| General matching grant and same-scope block | DENY |
| General grant and block on unrelated scope | PERMIT for unblocked operation |
| No matching grant | DENY |
| Required authoritative context unavailable | INDETERMINATE determination, fail-closed enforcement |

These scenarios are independent of any FHIR-specific vocabulary.

## 4. Shared boundary dimensions

`SecurityContext` refers to reusable `TemporalBoundary` and
`LocationBoundary`, not constructs owned by Themis. Their forms and exclusions
are documented in `DRP-Harmonia-Temporal-and-Location-Boundaries.Draft.000.001.md`.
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
   `DRP-Authentication-Authorisation-Framework.md` §8 explicitly excludes
   negative Criteria/deny-overrides. Scoped blocking is a later Solution
   Architect design decision and is proposed as a superseding refinement.
2. **Conjunction/correlation:** Existing `Criterion` dimensions are conjunctive
   and multiple Criteria are additive. Preserve this while defining lists of
   concerns/privileges and scoped-block overlaps.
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

## 7. Review standing

This is a **proposed architecture-refinement draft** for Codex independent
cross-check and Solution Architect adjudication. Do not reclassify it as
accepted ADD/RAD/Continuum material, revise historical DRPs or implement code.
The model is intentionally tight at the architectural boundary and open as to
internal class decomposition, algorithms, threading, persistence mechanics and
API-specific engineering choices assigned to Junie.
