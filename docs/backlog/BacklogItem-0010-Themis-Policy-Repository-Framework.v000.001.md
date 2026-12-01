<!-- Copyright (c) 2026 Mark Hunter. SPDX-License-Identifier: GPL-3.0-or-later -->

# Backlog Item: BL-0010 — Themis Policy Repository Framework

**Backlog Item ID:** BL-0010  
**Backlog Item Revision:** 000.001  
**Standing:** Draft for Solution Architect review. No implementation authority granted.  
**Implementation increment:** `software-0.0.0` — Themis Foundational Services  
**Integrated target:** `Harmonia-Software-R0.5.0`  
**Architecture baseline:** `1.1.26` (confirm applicable governed Themis authority before assignment)

## Overview

### High-Level Synopsis of Effort

Establish the **generic Themis Policy Repository foundation**: Policy Encapsulation Model, PolicyVocabulary framework, policy evaluation capability, governed capture and persistence, policy servicing, and exposed authorisation APIs. This item builds the **machinery**, not the actual release-specific clinical PolicyVocabulary. BL-0011 supplies the initial vocabulary.

### High-Level Synopsis of Activities

Reconcile the accepted Themis DRPs, Architecture Continuum and repository security invariants with the semantic contracts below. Produce an implementable architecture-conformant component specification and, following separate authorisation, an independently testable generic framework using *synthetic* vocabulary entries. Junie determines internal engineering design.

### High-Level Synopsis of Outcome

A reusable, governed policy framework capable of accepting named policy definitions, associating policies with clients, evaluating the permitted foundational mnemonic/InformationMask/ActionMask semantics and servicing authorised requests. Its behaviour must be demonstrable without FHIR-specific vocabulary or a Themis management UI.

## Context and governing distinctions

- **SecurityPolicyMnemonic:** A system-wide recognised name used by Harmonia components to request security decisions. It is **not itself a Policy**.
- **PolicyVocabulary:** Defines each mnemonic's supported InformationConceptMask / ActionMask associations. The **framework** is BL-0010; the initial **actual vocabulary** is BL-0011.
- **Policy:** A governed collection of security mnemonics, with its applicable policy identity, authority, associations and lifecycle as required by the accepted architecture.
- **Client:** A governed participant to which a **mandatory Policy Filter** applies. Enforcement cannot depend solely on a programmer remembering to invoke an authorisation method.
- **Policy Repository (PR):** Captures, validates, manages, versions where applicable, persists, resolves and services the governed policies, vocabulary and client associations. PR authority and policy evaluation responsibilities must be clearly distinguished from the enforcement responsibilities of consumers.
- **Enforcement boundaries:** Petasos governs routing/work-distribution boundaries and Kybernetes governs operational participation/processing permission. Individual components retain enforcement responsibility for their other governed internal operations. None acquires a general exemption from Themis.

These are conceptual responsibilities, **not mandated Java classes or storage tables**. Verify any conflict against existing architectural authority and present it for Solution Architect disposition rather than silently redefining the architecture.

## Foundational PolicyVocabulary semantic contract

Working conceptual model (not a prescribed Java API):

```java
Map<String /* SecurityPolicyMnemonic */,
    List<Map<Optional<TopicMask> /* InformationConceptMask */,
             List<TopicMask> /* ActionMasks */>>>
```

An implementation may use an explicit unqualified/sentinel entry instead of `Optional` as a map key, provided it preserves the semantic distinction between **no InformationConceptMask** and a restrictive mask.

Required observable semantics:

1. Resolve the supplied system-wide mnemonic within the applicable governed policy/client context.
2. Each mapping optionally qualifies applicability by matching an InformationConceptMask against the information being considered.
3. If the InformationConceptMask is absent, it adds **no information-concept restriction**; associated ActionMasks are evaluated directly.
4. Evaluate the ActionMasks associated with eligible mappings against the appropriate authorisation facts.
5. **OR semantics:** Any eligible mapping that authorises the operation is sufficient within this foundational mechanism.
6. **Default deny:** Missing mnemonic, no applicable mapping, no authorising ActionMask, unavailable authoritative policy/security context or an invalid request must never create a grant.
7. Do not infer deny-overrides, policy precedence, arbitrary Boolean expressions, relationship traversal or ordered orchestration merely because external policy systems support them.

**Unresolved authoritative boundary:** Precisely identify the inputs and trusted source against which ActionMasks are evaluated (for example, established authenticated security context and the requested action). Likewise, clarify how multiple Policies applicable to one Client are resolved without silently introducing additional combining semantics. Do not invent these definitions if the accepted Themis architecture does not settle them.

## Expected / Associated Activity

| Component boundary | Required outcome |
| --- | --- |
| Policy Encapsulation Model | Consistent, validated representation of Policy, mnemonic vocabulary mappings and client/filter associations, preserving identity, scope, authority and information integrity as governed. |
| Policy Repository management | Governed capture, storage, retrieval, update/revision and resolution of policy definitions. Establish trustworthy current-policy and uncertain-update behaviour without mandating a storage schema or internal implementation pattern. |
| Policy decision framework | Evaluate the agreed foundational matching semantics on supplied, valid security facts; produce an unambiguous authorisation result or safe non-grant outcome. |
| Authorisation service/API | Expose an appropriate governed invocation for a mnemonic and the object/context being acted upon; support policy consumers while preserving authentication, provenance and error semantics. Method names are illustrative rather than binding. |
| Client Policy Filter | Establish the contracts through which every client is subject to filtering at relevant enforcement boundaries, including policy consumers Petasos and Kybernetes. Do **not** implement these other components as part of BL-0010. |
| Bootstrap/security | Support essential policy use without granting access because the repository, runtime or control plane is unavailable. Integrate with accepted Themis security governance; no bypass via test or recovery paths. |

## Explicit exclusions / deferred capabilities

- The actual FHIR R4-derived vocabulary, named clinical mnemonics and release-specific policy sets (**BL-0011**).
- Implementation of Petasos, Kybernetes or other client-enforcement internals.
- Full UI/policy administration console.
- Relationship/graph-based authorisation (identified for **R3**), and temporal/client-origin/location conditions (important future requirements, release **not allocated**).
- General-purpose XACML/Cedar/OPA feature parity, deny-overrides, arbitrary logical expressions, consent-orchestration workflows or policy-language interoperability unless specifically established as necessary by accepted Harmonia authority.
- Unnecessary class diagrams, prescribed algorithms, thread pools, persistence schema choices or data-structure commitments.

## Dependencies and implementation guardrails

- Read and reconcile the actual Themis DRPs, Continuum, architectural axioms, `AGENTS.md`, Software Development Praxis and Harmonia Implementation Guide before implementation; this draft is not a substitute for missing governing documents.
- Reuse existing Harmonia `Topic`/`TopicMask` semantics; do not silently change their wildcard, canonical-name or version-matching contracts.
- Maintain separation of Policy, Vocabulary, Client, PR, policy decision and boundary enforcement.
- Default deny; trustworthy identities/security contexts; secure repository administration and API access; privacy/integrity; meaningful failure and recovery behaviour; no security-sensitive data in ordinary diagnostics; Kleio Audit remains distinct.
- Avoid circular bootstrap dependencies; state the minimum credible trust material and policy authority needed for foundational services, requesting architectural adjudication if missing.
- **Junie retains implementation autonomy**: specify externally observable behaviour and governing boundaries, not internal code shape. The 95/5 philosophy applies to meaningful failures, not an arbitrary test count.

## Expected Outcomes

- Architecture-conformant, reusable policy framework and exposed service contracts (subject to separate implementation authority).
- Automated tests with synthetic vocabulary, covering positive grants, mismatches, absent qualifiers, OR, default deny, invalid inputs, concurrent requests and failure/unavailable-policy cases.
- Repository persistence/recovery and policy-version/currentness evidence appropriate to the chosen engineering implementation.
- Client-filter interface evidence showing that the enforcement boundary cannot be replaced by optional application calls; actual Petasos/Kybernetes integration may remain deferred and explicitly identified.
- Documentation of dependencies, limits, observable API outcomes and mapping from acceptance criteria to verification evidence.

## Acceptance Criteria

| Criterion | Observable result / evidence |
| --- | --- |
| AC-1 | Policy, PolicyVocabulary, mnemonic, Client, mandatory Policy Filter and PR responsibilities are distinct and documented against accepted architecture. |
| AC-2 | Synthetic vocabulary definitions can be captured, validated, persisted, retrieved and resolved through governed PR services; lifecycle/currentness and failure outcomes are accounted for. |
| AC-3 | An eligible InformationConceptMask enables its associated ActionMasks; an absent mask imposes no information qualifier. Multiple eligible authorising alternatives use OR; unmatched requests deny. Demonstrate with automated positive and negative cases. |
| AC-4 | Policy evaluation and exposed authorisation services yield unambiguous safe results; missing/invalid/unknown/unavailable inputs never produce an unauthorised grant. Evidence covers the established security context and the authoritative ActionMask matching contract. |
| AC-5 | A Client's mandatory Policy Filter and the distinct enforcement contracts of Petasos, Kybernetes and internal component boundaries are explicit and testable at the foundation interface; no false claim of completed downstream integration. |
| AC-6 | Repository and authorisation boundaries preserve Themis authority, security, privacy, information integrity and the separate Kleio Audit responsibility through bootstrap, normal operation and recovery. |
| AC-7 | Reproducible verification, class/operation documentation and review evidence demonstrate contract conformance and identify every deferred capability or unresolved architectural decision. |

## Review and assignment boundary

This is a **draft backlog specification**. The Solution Architect must adjudicate open architectural details and explicitly authorise implementation. This document does not authorise changes to the roadmap, DRPs, source code, HCRLs, Maven versions or Git history. No commit, push or merge is authorised.

[roadmap]: ../implementation/harmonia-software-delivery-roadmap.md
