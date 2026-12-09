<!-- Copyright (c) 2026 Mark Hunter. SPDX-License-Identifier: GPL-3.0-or-later -->

# Backlog Item: BL-0009 — Calliope PragmaSubscription

**Backlog Item ID** · BL-0009  
**Backlog Item Revision** · 000.001  
**Standing** · Initial design draft for Solution Architect review; **not accepted and not authorised for implementation**.  
**Proposed filename** · `BacklogItem-0009-Calliope-PragmaSubscription.v000.001.md`.  
**Architecture baseline for reconciliation** · 1.1.26  
**Software development line** · 0.1.0-SNAPSHOT  
**Predecessor / dependency** · BL-0008 Calliope InformationUnit Digest revision 000.004 (accepted specification; implementation verification still pending at time of drafting).

## Overview

### High-Level Synopsis of Effort

Establish the **Calliope PragmaSubscription information contract** used to describe which published Pragma work items are of interest to a subscriber, while keeping subscription *description and selection* separate from Petasos runtime matching, realised work creation, queue routing, persistence, policy enforcement and execution.

A subscription is **to Pragma** (and applicable Pragma subclasses), **not to an InformationUnit**. A Pragma references an input InformationUnit, whose metadata and Digest may supply selection facts. This does not turn the IU itself into the subscribed publication.

### High-Level Synopsis of Activities

1. Define the immutable subscription description and its identity/ownership, if required by the accepted core model.
2. Define how a subscription combines the accepted Pragma characteristics, input-IU characteristics and selection masks without conflating source data with consumer decisions.
3. Specify matching semantics, scope and diagnostics at the **Calliope model boundary**.
4. Specify publication-to-subscription cardinality and realised-work identity contracts relevant to the model.
5. Supply tests and documentation once a revised specification is approved for implementation.

### High-Level Synopsis of Outcome

A reusable, testable PragmaSubscription model that allows Petasos to evaluate a published Pragma against a subscribing Ergon's criteria and, when matched, initiate the correct downstream realised work **without assigning runtime processing responsibilities to Calliope**.

## Context and established direction

The following captures prior architectural discussion, **not a claim that every item has already been incorporated into a final governed DRP**. Review the named design and governance sources before acceptance.

- `Pragma` is the **originating work object/facade**, not an InformationUnit subscription target. The agreed basic shape is `id`, `concept()`, `whereFrom()`, `input()` (exactly one IU reference), and an outcome contract as applicable to its lifecycle. Do not assume that the originating, pre-routing Pragma exposes a realised `output()` list.
- The input IU reference identifies an **exact immutable IU revision**. Derived / forwarded / cloned input is governed by existing IU identity, immutability and provenance contracts.
- A **Pragmatosis** is the realised form for an Ergon subscriber: **one Pragmatosis per subscribing Ergon per originating Pragma**. This is not one per matching criterion and not a single shared Pragmatosis for all subscribers.
- `Stimulus` is the corresponding Digital Twin realised-work form; **Noesis** is the agreed realised assurance form. Selection/realisation rules for these must not be silently equated with ordinary Pragmatosis if their owning designs differ.
- `Petasos` owns and performs subscription matching and subsequent queue routing/management; `Mneme` is involved in IU access and Pragmatosis generation. The accepted responsibility direction has been recorded as: subscription matching **Owner/Worker Petasos; Involved Mneme**, and Pragmatosis generation **Owner Petasos; Worker Mneme**.
- `PetasosParcel` conveys **Pragmatosis identity** into defined queues for defined Ergons, rather than carrying the complete work content by value. `Pragmaton` is the Mneme execution envelope; execution state and attempts belong with the separate `JobCard` / `ExecutionAttempt` model, not with subscription criteria.
- The publishing path applies a **PublishingMask before PragmaFactory**; the default publishing decision is allow-all, and non-passing output is filtered rather than treated as an execution failure. This is a *publication* concern and must not be merged into *subscription* evaluation.
- **Praxis forwarding** is a second, independent work-progression mechanism. Although it may reuse information/mask selection capabilities, subscription matching and Praxis forwarding have separate owner decisions and must not be conflated.
- `InformationUnitDigest`, `DigestEntry`, `InformationUnitDigestMask` and `DigestMaskCriterion` are separately specified under BL-0008. A Digest supplies facts; its mask yields selections. Neither acts as an authorisation decision or automatically makes a positive PragmaSubscription decision.
- `Themis` retains authorisation and disclosure authority; subscription evaluation must never bypass the relevant PEP/PDP/Passport and IU access boundaries.

### Source material to reconcile (repository paths are indicative; confirm current standing)

- `enterprise-architecture/backlog/BacklogItem-0008-Calliope-InformationUnit-Digest.v000.004.md` — accepted Digest/Mask contracts.
- `enterprise-architecture/design/offline-design/DRP-Pragma-Publication-and-Subscription.draft.000.003.md` — publication/subscription proposal; independently confirm current revision and standing.
- `enterprise-architecture/design/offline-design/DRP-Harmonia-Undertaking-and-Execution-Framework.Draft.000.009.md` — work progression, publishing, Praxis forwarding and runtime responsibilities; confirm standing.
- `enterprise-architecture/design/register/software-0.1.0/hcrl-software-0.1.0-012.complete.md` — Pragma/Deltion decisions.
- `enterprise-architecture/design/review/software-0.1.0/hcrl-software-0.1.0-014.pending.md` — BL-0008 selection capability and implementation qualification.
- Accepted `Topic`, `TopicMask`, `InformationUnit`, `Deltion`, `Pragma`, `Ergon`, `Petasos`, `Mneme` and `Themis` architecture/contracts.

## Expected / Associated Activity

### 1. Model and responsibility boundary

Define a **PragmaSubscription** as the declarative statement of interest in published Pragma instances. It is evaluated by Petasos on behalf of an identified subscriber / Ergon, but is not itself a queue, executing process, authorisation rule, publishing rule or IU.

**To be settled explicitly before implementation:**

- Is `PragmaSubscription` a Calliope core value object, a distinct InformationUnit content type, or a model value later carried within an IU? The prior direction supports a Calliope model object but does **not** alone settle its governed persistence / ownership representation.
- Does it have an independent subscription identifier, or is its identity defined by owning Ergon plus subscription name/version? Clarify how this relates to the one-Pragmatosis-per-Ergon cardinality.
- Which lifecycle operations are required (register, replace, suspend, retire), and which component owns them? Avoid inventing a runtime administration API inside Calliope.

The information contract should be immutable and version-aware, consistently with accepted Calliope conventions, but the exact data structure is **not prescribed in this initial draft**.

### 2. Selection inputs / facets

Previous R1/R2 discussion identified these potential independent facets for subscription/forwarding decisions:

| Facet | Candidate source / boundary | Standing for BL-0009 |
| --- | --- | --- |
| Pragma concept/type | `Pragma.concept()`; structural `Topic` | Required candidate; decide mask type and exact matching semantics. |
| Pragma role | Pragma / Ergon process role | Required candidate; confirm representation and whether it is source or evaluation context. |
| Input IU concept | `InformationUnit` concept `Topic` | Candidate IU-derived fact. |
| Input IU content type | IU representation content metadata | Candidate IU-derived fact. |
| Input IU container type | IU representation container metadata | Candidate IU-derived fact. |
| Information origin | IU origin / provenance metadata | Candidate IU-derived fact. |
| Intended destination | Work/InformationCoordinates where legitimately available | Candidate; define semantics and ownership. |
| Previous Ergon / `whereFrom()` | Prior processing / work provenance | Candidate; avoid conflating originating source with previous hop. |
| Information temporal envelope | IU content / metadata temporal context | Candidate; separate from processing time. |
| Pragma temporal envelope | Pragma work context / scheduling metadata | Candidate; separate from IU facts. |
| Security disposition | Governing Themis policy and legitimate exposure | **Selection facet is not authorisation**; needs precise boundary. |
| Status | Pragma / IU status as appropriate | Candidate; specify whose state and at which instant. |
| Ingress interface | IU Digest `Harmonia.Ingress.Interface` | Candidate standard Digest fact. |
| Extensible Digest characteristics | Accepted `InformationUnitDigest` and `InformationUnitDigestMask` | Required extensibility path, subject to authorised IU access. |

**Do not interpret this table as a final required-field list or a commitment to introduce a separate mask class for each facet.** The next design review must determine the minimal compositional selection model and distinguish mandatory fields from optional criteria.

### 3. Candidate matching and evaluation contract

The model must support the concept of **matching a subscription to one published Pragma**, using only the facts the evaluation context may lawfully supply. The following are requirements to resolve, not invented final APIs:

1. Identify which fields are used for matching, how each field's `Topic`/`TopicMask` rules apply, and how absent or unknown facets are treated.
2. Determine composition across *different facets* (for example AND between constraints) and alternative subscriptions/criteria (for example OR), rather than inferring it from DigestMask's internal AND/OR semantics.
3. Permit the input IU's Digest to be tested using the accepted `InformationUnitDigestMask`; make explicit whether a missing Digest criterion is unconstrained or a non-match.
4. Specify zero-criterion/unconstrained subscription semantics independently of the **empty DigestMask matches nothing** rule. Do not accidentally treat an empty mask as an automatic wildcard.
5. Preserve `TopicMask.matches()` fail-closed Boolean behavior (`false` means non-match, including evaluator failures represented as `false`); observable exceptions and missing authorised data follow their owning contracts.
6. Distinguish a deterministic match result from a decision not to evaluate because the data is unavailable or access denied. Petasos/Mneme/Themis retain relevant operational, failure and policy decisions.
7. Avoid any filter API that leaks IU Content, unauthorised Digest values or policy details merely to decide subscription eligibility.
8. Define result identity / statelessness so repeat evaluation of the same immutable inputs is deterministic within the same policy and configuration context.

No concrete `PragmaSubscription.matches(...)` signature is asserted here; the contract must be agreed against the actual published Pragma shape and accepted Calliope APIs before Junie implementation.

### 4. Publication and subscription boundary

- **Publication eligibility** is evaluated upstream using `PublishingMask` before PragmaFactory. An output that fails the publishing mask is not published and therefore is not a subscription candidate.
- **Subscription matching** occurs on published Pragma instances under Petasos ownership, possibly using a reference to their input IU and its exposed metadata/Digest.
- Pub/Sub decisions must not be mixed with **Praxis forwarding**, whose ownership and routing conditions are separately governed.
- Avoid creating one subscription match for each IU or each Digest entry. The unit of subscription is the originating **Pragma**; the cardinality of realised work is per subscribing Ergon and originating Pragma.

### 5. Realised work and routing boundary

On a positive subscription decision, the downstream contract is **one Pragmatosis for each subscribing Ergon for the particular originating Pragma**, regardless of how many criteria or subscriptions belonging to that same Ergon matched.

The model must preserve enough stable identity for Petasos/Mneme to avoid duplicate realised work under retry or repeated matching. **The deduplication key, concurrency behavior and durable registry mechanism are not agreed by this draft** and belong to the applicable Petasos/Mneme operational design rather than an invented Calliope cache.

The originating Pragma and its input IU remain immutable. The realised Pragmatosis has provenance back to the originating Pragma and the agreed cloned input/reference relationship. Its output list is associated with the realised work, not assumed to be present on the originating pre-routing Pragma. PetasosParcel subsequently carries Pragmatosis identity for routing; it is not the subscription model.

Digital Twin `Stimulus` and assurance `Noesis` are distinct realised forms. Confirm their relationship to the general subscription contract separately rather than silently treating all subscriber types as Ergon Pragmatosis subscriptions.

### 6. Security, authority and information disclosure

- Themis remains the governing authorisation authority; PEP/PDP/Passport operation is **not** bypassed by a subscription match or a Digest projection.
- Mneme's IU reference resolution and information access remain governed. A Digest/Mask evaluates supplied information; it does not grant access to source or transformed Content.
- A subscription predicate must not be used as an implicit release of a sensitive IU characteristic to a subscriber or logs.
- Kleio audit event responsibilities and granularity are separate from `PragmaSubscription` modelling.
- Denied access, missing remote IU, indeterminate writes, retries and queue delivery are managed at owning components, not encoded as extra `TopicMask` semantics.

### 7. Scope explicitly excluded from initial Calliope increment

Unless later separately accepted, this backlog item does **not** authorise:

- Petasos subscription registry implementation, dynamic discovery or queue topology.
- Mneme/Mnemosyne persistence changes or content retrieval mechanisms.
- PragmaFactory / PublishingMask implementation or altered publication eligibility.
- Praxis forwarding engine implementation.
- Ergon runtime execution, workspace loading, JobCard / ExecutionAttempt or Pragmaton changes.
- Themis policy engine, authorisation or PEP/PDP changes.
- Kleio audit capture / transport changes.
- Digital Twin Behaviour/Stimulus or Dokimasia/Noesis implementation.
- Changes to the accepted `Topic`, `TopicMask`, `InformationUnitDigest`, or `InformationUnitDigestMask` contracts.

### 8. Suggested design-review decisions (open)

**D-1 — Subscription owner/identity.** What unambiguously identifies a subscription, and how is the subscribing Ergon represented?

**D-2 — Model home and publication representation.** Is this a Calliope value object only, or is it persistently conveyed as governed IU content? Do not presume an implementation mechanism.

**D-3 — Minimum selection facets.** Which selection facets are mandatory for BL-0009 and which are reserved for R1/R2 extensions?

**D-4 — Composition.** How do constraints combine across facets, and how do several subscriptions for the same Ergon combine?

**D-5 — Universal/empty/absent semantics.** What does an unconstrained subscription mean, and how does it differ from an empty DigestMask?

**D-6 — Evaluation input and unavailable facts.** What is the minimal evaluation context, and which missing/denied states cause a non-match versus a deferred/unavailable decision?

**D-7 — Realisation idempotence.** Which stable identities are guaranteed by the model to allow one Pragmatosis per subscribing Ergon/originating Pragma across repeated matching?

**D-8 — Subtypes.** Does the initial BL-0009 contract concern ordinary Ergon/Pragmatosis only, or also Stimulus/Noesis-specific subscription declarations?

**D-9 — Separation from masks.** Which concepts belong to PragmaSubscription versus a reusable `TopicMask`/`InformationUnitDigestMask` versus Petasos runtime policy?

**D-10 — Interface shape.** Only after D-1 through D-9, agree the minimal immutable type signatures and constructors; do not generate speculative convenience methods.

## Expected Outcomes

An accepted subsequent revision of BL-0009 should be sufficiently precise for Junie to implement the **detached Calliope subscription model**, with clear selection semantics and focused tests, while not accidentally implementing Petasos, Praxis or Themis policy.

## Proposed Acceptance Criteria — draft, subject to architecture decisions

| Criterion | Observable result | Proposed verification / evidence |
| --- | --- | --- |
| AC-1 — Subscription model | The agreed immutable subscription representation can be constructed and inspected without runtime side effects. | Valid, invalid, empty and defensive-construction tests after D-1/D-2. |
| AC-2 — Identity/owner | Subscription identifiers and subscribing Ergon association follow agreed identity semantics. | Equality, version and duplicate-owner/subscription tests. |
| AC-3 — Pragma target | Subscriptions evaluate published Pragma, not IU publication; input IU is a referenced fact source. | Unit tests proving Pragma-to-IU separation. |
| AC-4 — Core facets | Accepted Pragma and IU facets are interpreted using approved Topic/TopicMask and IU contracts. | Per-facet match, miss, absent and version-sensitive cases. |
| AC-5 — Digest integration | Digest criteria use the accepted BL-0008 selection API without introducing authorisation or Content access. | Positive/negative mask cases; empty/unconstrained distinction; non-disclosure checks. |
| AC-6 — Composition | Cross-facet and alternative-criterion composition follows explicitly accepted rules. | Cross-entry false-positive and overlapping-criterion tests. |
| AC-7 — Evaluation boundaries | Boolean failure, validation, missing data and security outcomes follow agreed boundary semantics. | Negative/fail-closed and missing-input tests. |
| AC-8 — Subscriber cardinality | Multiple matching criteria for one Ergon and originating Pragma do not imply multiple Pragmatosis realisations. | Model contract assertions and Petasos-boundary test doubles, as applicable. |
| AC-9 — Immutability/provenance | Evaluation does not mutate Pragma, exact input IU revision, Digest or subscription. | Repeat evaluation and immutable source checks. |
| AC-10 — Responsibilities | No queue, persistence, authorisation, forwarding or workflow-engine responsibilities leak into Calliope selection. | Dependency/API review against accepted boundaries. |
| AC-11 — Documentation | Interfaces, semantics, accepted decisions, limitations and eventual tests are described in Calliope API documentation. | Reviewed documentation and AC mapping. |

**Implementation evidence is not requested by this draft.** Once the design is accepted, use a separately authorised Junie implementation task with Maven reactor checks and applicable architecture verification under the Software Development Praxis.

## Review and governance

- This is an **initial reconstruction from prior discussions**, offered for architectural review; it is not a verbatim transcript of an accepted specification.
- Confirm naming and canonical repository location. The user-requested filename spells `Subsription`; the intended architectural class term is `PragmaSubscription`.
- Reconcile the current Pub/Sub and Undertaking/Execution DRPs and accepted Pragma/Deltion model before treating the candidate facets and open decisions as settled.
- No implementation, candidate acceptance, commit, push or HCRL closure is authorised by this draft.
