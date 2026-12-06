<!-- Copyright (c) 2026 Mark Hunter. SPDX-License-Identifier: GPL-3.0-or-later -->

# Backlog Item: BL-0011 — Themis Policy Vocabulary

**Backlog Item ID:** BL-0011  
**Backlog Item Revision:** 000.001  
**Standing:** Draft for Solution Architect review. No implementation authority granted.  
**Implementation increment:** `software-0.0.0` — Themis Foundational Services  
**Integrated target:** `Harmonia-Software-R0.5.0`  
**Architecture baseline:** `1.1.26` (confirm applicable governed Themis authority before assignment)

## Overview

### High-Level Synopsis of Effort

Establish the **actual system-wide Themis PolicyVocabulary and initial governed policy content**, with **FHIR R4 security** as the first concrete reference/use case, suitable for deployment through the generic PR framework defined by BL-0010.

### High-Level Synopsis of Activities

Survey official FHIR R4 security guidance and relevant policy-repository models; correlate the concepts with Harmonia's Themis DRPs, Architecture Continuum, `Topic`/`TopicMask` rules, SecurityContext and governed client boundaries. Derive candidate mnemonics and associations, document their semantics and test them against the accepted foundational matching contract. Distinguish supported R1/R2 vocabulary from later capabilities and identify actual architectural gaps before committing to policy content.

### High-Level Synopsis of Outcome

An architecture-reviewed initial policy vocabulary consisting of **system-wide security mnemonics** and their **optional InformationConceptMask / ActionMask associations**, with governed Policies as collections of mnemonics and explicit intended Client/filter applicability. Provide representative configurations and verification cases consumable by BL-0010 without altering its core framework.

## Context and governing distinctions

- **BL-0010 provides the machinery**: Policy Encapsulation Model, mnemonic mapping framework, PR persistence/servicing, policy evaluation and API contracts.
- **BL-0011 provides initial semantic content**: accepted mnemonic names/meanings and governed policy definitions for release-specific deployment.
- A **SecurityPolicyMnemonic** is a system-wide understood security operation/meaning; it is not identical to a Policy.
- A **Policy** groups mnemonics. A **Client** has a mandatory Policy Filter; filtering must not rely solely on explicit calls inside an application class.
- Petasos and Kybernetes are existing enforcement boundaries for routing/distribution and operational participation respectively. Individual components enforce other governed internal operations. Do not transfer these domains to Themis.
- FHIR R4 supplies a realistic reference domain, **not** the universal vocabulary format, a complete access-control system or permission to implement full FHIR Consent semantics.

## Foundational vocabulary contract

Definitions must be expressible using the BL-0010 conceptual form:

```java
Map<String /* SecurityPolicyMnemonic */,
    List<Map<Optional<TopicMask> /* InformationConceptMask */,
             List<TopicMask> /* ActionMasks */>>>
```

A semantic equivalent for the absent InformationConceptMask is permitted by the framework. Each candidate entry must specify its name, meaning, InformationConceptMask (or unqualified standing), associated ActionMasks, intended governed information/action facts and any applicable release-level constraints.

The foundational evaluator uses **OR** among eligible authorising associations; no qualifying grant means **deny**. Do not claim this model implements explicit deny-overrides, arbitrary conjunctions, complete Consent, relationship traversal, or temporal/geographic conditions.

## Reference-domain analysis

Review and correlate FHIR R4's resource types, interactions/actions, security labels, confidentiality/sensitivity, purpose of use, consent-related concepts, actor roles, compartments and context where applicable. Distinguish:

1. Concepts FHIR R4 actually defines or recommends.
2. Vocabulary content Harmonia elects to govern.
3. Metadata available to Themis via existing Topic/TopicMask and security-context contracts.
4. Important FHIR security requirements the current foundation **cannot** express or enforce.

Use official R4 references and cite exact versions and relevant sections. Survey selected external policy models (for example XACML, Cedar, OPA, Keycloak and relationship-based authorisation) **only to test concept coverage and identify limits**; do not select or import their whole policy languages.

### Scope allocation

| Capability | Disposition |
| --- | --- |
| Initial meaningful FHIR R4-derived mnemonic vocabulary, information/action associations and basic positive-grant policies | BL-0011 R1/R2 candidate, subject to review |
| OR and default-deny evaluation of defined mappings | BL-0010 generic framework contract; BL-0011 supplies test cases |
| Mandatory Client filtering and applicable policy collection semantics | Document applicability and integration expectations; full consumer enforcement developed in respective component increments |
| Relationship-graph authorisation, intersection/exclusion/traversal | **R3**, deferred |
| Temporal policies such as `PatientDemographicsView.OutOfHours` | Important future capability; **not R1/R2**, release unallocated |
| Location/client-origin conditional policies | Important future capability; **not R1/R2**, release unallocated |
| Full FHIR Consent enforcement, exceptions/deny-overrides or complex orchestration | Not inferred from FHIR; record gaps and seek separate authority |
| Administrative policy UI | Deferred; not a prerequisite for defining vocabulary |

## Expected / Associated Activity

- Establish a **candidate concept inventory** from FHIR R4 and selected comparator frameworks; correlate with Harmonia requirements and classify each as supported now, supported with defined foundation contract, deferred or not applicable.
- Specify a coherent initial set of mnemonic names, definitions and mask associations using existing governed Harmonia naming/matching capabilities. `PatientDemographicsView` and `PatientDemographicsView.OutOfHours` are **illustrative discussion examples**, not automatically accepted entries or proof of R1/R2 temporal support.
- Identify a small number of representative **Policies** as collections of mnemonics and associated **Clients/mandatory Filters** for evaluation, with clearly described test identities and synthetic information.
- Document release-specific configuration, governance and compatibility assumptions separately from the stable BL-0010 mechanism.
- Produce a traceability matrix from each mnemonic to the supporting FHIR/Harmonia rationale, applicable masks, expected positive/negative behaviour and test evidence.
- Review any mismatch between proposed ActionMask semantics and the available authoritative security context with the Solution Architect before requiring implementation changes.

## Boundaries and guardrails

- Do not silently change the BL-0010 information model, OR/default-deny semantics or existing `Topic`/`TopicMask` matching contract.
- Do not equate resource security labels with complete access-control decisions, nor infer that FHIR provides a turnkey policy engine.
- Do not hard-code a clinical vocabulary into the generic repository framework.
- Maintain Themis authority, privacy/integrity and mandatory filtering. Synthetic examples must not disclose PHI or credentials.
- Keep actual policy vocabulary changes governable by release without recompiling every consuming component.
- Junie has broad internal engineering autonomy when implementation is subsequently authorised; this backlog specifies semantic content, external contracts and evidence, not low-level implementation design.

## Expected Outcomes

- Reviewed, source-traceable FHIR R4-based **candidate vocabulary** and explicitly governed initial R1/R2 subset.
- Concrete Policies and Client/Filter examples that do not conflate mnemonic, Policy, Client and Repository responsibilities.
- Versioned/release-attributable vocabulary artefacts suitable for capture, service and evaluation by BL-0010, once its foundation is implemented.
- Automated or reproducible example cases establishing expected matching, OR/default-deny and important negative outcomes; limitations and future features explicitly listed.

## Acceptance Criteria

| Criterion | Observable result / evidence |
| --- | --- |
| AC-1 | FHIR R4 and other surveyed models are documented with authoritative references; Harmonia's existing Themis/Continuum requirements are correlated without claiming external concepts are already adopted. |
| AC-2 | Each candidate SecurityPolicyMnemonic has a precise system-wide meaning and traceable InformationConceptMask (or unqualified association) and ActionMask mapping compatible with the BL-0010 contract. |
| AC-3 | Proposed Policies are clearly collections of mnemonics; Client/filter applicability is distinguished from the mnemonic definition and from explicit authorisation calls. |
| AC-4 | Positive, negative, missing-qualifier, multiple-match OR and default-deny outcomes are demonstrated with representative non-PHI FHIR R4 test scenarios, including unhandled cases. |
| AC-5 | The governed R1/R2 subset, deferred R3 relationship semantics, and deferred/unallocated temporal/location capabilities are explicitly and consistently recorded. No full-Consent or deny-overrides claim is made without authority. |
| AC-6 | Vocabulary content and deployment assumptions are distinguishable from the stable framework; acceptance evidence identifies unresolved semantics, source versions, exact artefacts and reproducible tests. |

## Review and assignment boundary

The Solution Architect reviews and approves vocabulary content before deployment. Research and architectural correlation may precede BL-0010 runtime implementation; deployed/evaluated vocabulary depends on the BL-0010 framework. This draft does not authorise code changes, DRP amendments, HCRLs, Maven version changes or any commit, push or merge.

[roadmap]: ../implementation/harmonia-software-delivery-roadmap.md
