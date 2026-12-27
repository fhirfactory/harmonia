<!-- Copyright (c) 2026 Mark Hunter. SPDX-License-Identifier: GPL-3.0-or-later -->

Task-Issued-At: UNRESOLVED

# Codex · BL-0017 Test Plan redevelopment · paradeigma-0.1.0/001

Solution Architect instruction in this interaction, following [planning correction](unresolved-bl-0017-planning-correction.md) under the [bounded planning exception](unresolved-bl-0017-establishment.md). No attributable instruction-entry timestamp is available. DR-15 applies to the event and filename prefix.

[BL-0017 000.002](../../../../../../backlog/BacklogItem-0017-Paradeigma-Mesh-Network-Test-Bed.v000.002.md) · [HLD 000.002](../../../../../../implementation/bl-0017-design.v000.002.md) · [Test Plan 000.001](../../../../../../testing/plans/paradeigma-mesh-test-plan.v000.001.md)

~~~~~
````
# Solution Architect Direction — BL-0017 Test Plan Redevelopment

## 1. Disposition

The revised Backlog Item and High-Level Design provide a satisfactory architectural foundation.

However, Test Plan revision `000.001` is not accepted.

The existing Test Plan predominantly defines a test strategy, coverage classifications and summaries of testing activities. It does not adequately specify individually identifiable behavioural requirements against which the implementation can be verified.

Redevelop the Test Plan as revision `000.002`, using the revised Backlog Item and High-Level Design as its authoritative architectural inputs.

## 2. Governing principles

The Backlog informs the developer.

The Test Plan constrains the developer.

The High-Level Design establishes the architectural elements, relationships and qualified Interactions.

The Test Plan establishes the specific behavioural obligations of those elements and Interactions within identified operational contexts.

The developer must not be required to infer architectural intent, invent verification obligations or determine their own acceptance criteria.

Preserve implementation freedom where implementation mechanics are not architecturally constrained.

## 3. Verification context

Organise the Test Plan around explicitly identified verification contexts comprising, as applicable:

- Scenario.
- Use-Case Context.
- Non-Functional Requirement.

### 3.1 Scenario

Identify the operational circumstances within which behaviour is exercised.

Describe relevant initial conditions, participating architectural elements, operational events, environmental conditions and changes in circumstances.

Examples include:

- Normal Mesh operation.
- Initial participant establishment.
- Unexpected individual Repeater failure.
- Repeater infrastructure restoration.
- Unexpected MeshBridge failure.
- MeshBridge infrastructure restoration.
- Complete Mesh unavailability.
- Controlled termination.

These examples are not an exhaustive scenario catalogue.

### 3.2 Use-Case Context

Identify the functional purpose, participating architectural elements and relevant qualified Interactions.

Reference the authoritative SubsystemList, NodeList, InteractionList and Test Points established in the High-Level Design.

Do not invent alternative architectural identities within the Test Plan.

### 3.3 Non-Functional Requirement

Identify applicable non-functional requirements governing the behaviour under verification.

Distinguish requirements applicable to Paradeigma from requirements applicable to Mechane.

Do not introduce new production performance, availability, recovery or security obligations without Solution Architect approval.

Where a production threshold has not been established, identify the measurement obligation without inventing an acceptance threshold.

## 4. Behaviour Requirements

Within the applicable verification contexts, establish two explicitly identified categories of Behaviour Requirement.

### 4.1 Component-Behaviour-Requirement (CBR)

A Component-Behaviour-Requirement specifies required behaviour of an identified architectural component under stated circumstances.

Each CBR shall establish:

- Permanent requirement identifier.
- Applicable Scenario, Use-Case Context and Non-Functional Requirement references.
- Architectural component reference.
- Applicable initial conditions.
- Stimulus or triggering condition.
- Required component behaviour.
- Required resulting state or postconditions.
- Applicable Test Points.
- Observable acceptance conditions.

Component behaviour includes, where applicable, configuration, lifecycle, resource ownership, admission, observation, failure detection, reporting, restoration and cleanup.

Do not combine multiple independently verifiable behavioural obligations into a single opaque requirement.

### 4.2 Interaction-Behaviour-Requirement (IBR)

An Interaction-Behaviour-Requirement specifies required behaviour of an identified, qualified architectural Interaction under stated circumstances.

Reference qualified Interactions directly from the High-Level Design.

For example:

```
Interaction.01.RMI
Interaction.01.MESSAGE
Interaction.01.NOTIFICATION
```

Each IBR shall establish:

- Permanent requirement identifier.
- Applicable Scenario, Use-Case Context and Non-Functional Requirement references.
- Qualified Interaction reference.
- Identified source and destination.
- Applicable initial conditions.
- Stimulus or invocation conditions.
- Required source behaviour.
- Required destination behaviour.
- Required response or acknowledgement semantics, where applicable.
- Required failure or uncertainty semantics, where applicable.
- Applicable Test Points.
- Observable acceptance conditions.

Preserve the distinction between RMI response, MESSAGE acknowledgement and NOTIFICATION without functional response.

Do not silently resolve outstanding discrepancies between intended behaviour and existing production contracts.

### 4.3 Context-dependent behaviour

The same component or qualified Interaction may be subject to multiple Behaviour Requirements under different verification contexts.

For example, `Interaction.01.RMI` may have distinct IBRs applicable during:

- Normal operation.
- Reduced infrastructure redundancy.
- Complete communications unavailability.
- Infrastructure restoration.

The qualified Interaction identifies the architectural subject.

The IBR identifies the particular behavioural obligation being verified.

Do not conflate these identifiers.

## 5. Test Cases and Test Vectors

Derive Test Cases and Test Vectors from the identified CBRs and IBRs.

Each Test Case shall reference the Behaviour Requirements it verifies.

Each independently verifiable Test Vector shall have a permanent identifier and establish:

- Applicable Behaviour Requirement references.
- Exact architectural subjects and bindings.
- Preconditions.
- Test input values or referenced immutable fixtures.
- Stimulus and execution procedure.
- Expected observations at identified Test Points.
- Expected results and postconditions.
- Explicit pass/fail assertions.
- Required evidence.

Define the actual test inputs and expected results.

Do not merely instruct the developer to devise suitable inputs, exercise a capability or demonstrate that something works.

Where parameterised vectors are appropriate, define the parameter population, generation rules and expected-result derivation sufficiently to make verification reproducible and independently assessable.

Preserve individual vector-level dispositions even where multiple vectors are executed through a common automated test method.

## 6. Traffic verification

Redevelop the existing 72 traffic-vector definitions.

The existing domain × language-direction × interaction-type matrix is a coverage classification, not a complete definition of the verification population.

Bind traffic verification to the actual qualified Interactions established in the High-Level Design.

Establish the applicable IBRs before deriving their Test Cases and Test Vectors.

Retain the agreed coverage of:

- All six Mesh communications domains.
- JVM-to-JVM.
- JVM-to-Python.
- Python-to-JVM.
- Python-to-Python.
- RMI, MESSAGE and NOTIFICATION.

Do not preserve the number 72 as an arbitrary constraint on the resulting verification population.

The required population must derive from the architectural Interaction catalogue and its applicable Behaviour Requirements.

## 7. Fault and resilience verification

Bind fault scenarios to explicitly identified architectural infrastructure elements.

Identify:

- The infrastructure element subject to failure.
- Relevant component Behaviour Requirements.
- Relevant Interaction Behaviour Requirements.
- Affected and unaffected architectural relationships.
- Applicable Test Points.
- Expected behaviour and observation obligations before, during and after the fault.

Preserve the separation between infrastructure restoration by Paradeigma and distributed recovery by Mechane.

Distinguish:

- Correct operation of the Paradeigma test apparatus.
- Actual observed Mechane behaviour.
- Conformance of Mechane behaviour to established requirements.

A correctly observed Mechane failure may satisfy a Paradeigma Behaviour Requirement without satisfying a Mechane Behaviour Requirement.

Do not conflate these outcomes.

Preserve the distinction between short-duration Paradeigma release verification and subsequent sustained Mechane resilience campaigns.

## 8. Analysis and evidence verification

Preserve and develop the existing independent analysis oracle.

Establish explicit Behaviour Requirements for evidence collection, durability, correlation, classification, uncertainty preservation and offline report regeneration.

Assign permanent Test Vector identifiers to independently verifiable analysis conditions.

Define actual input records or immutable fixture references and their expected analytical results.

Retain explicit verification of missing evidence, duplicate records, duplicate delivery, late completion, conflicting observations, clock uncertainty and incomplete recovery.

Do not allow absence of evidence to be interpreted automatically as absence of an event.

## 9. Traceability

Establish explicit traceability through the following relationships:

```
Backlog Item / Associated Requirements
    |
High-Level Design
    |
Architectural Components / Qualified Interactions / Test Points
    |
Scenario / Use-Case Context / Non-Functional Requirement
    |
Component-Behaviour-Requirement
Interaction-Behaviour-Requirement
    |
Test Cases
    |
Test Vectors
    |
Expected Observations and Acceptance Assertions
    |
Actual Evidence and Test Results
```

The Test Plan shall permit independent determination of:

- Which architectural behaviours require verification.
- Which Behaviour Requirements apply in each context.
- Which Test Cases and Test Vectors verify each Behaviour Requirement.
- Which Test Points provide the required observations.
- Which obligations remain unverified, blocked or unresolved.

Coverage summaries shall be derived from these relationships, not substituted for them.

## 10. Preservation of existing work

Retain the useful material from Test Plan revision `000.001`, including:

- Existing test identifiers where their meaning can legitimately be preserved.
- Acceptance-criteria traceability.
- Production isolation verification.
- Configuration validation.
- Evidence durability verification.
- Independent analysis oracle.
- Fault-control verification.
- Cleanup and release verification.
- Short-duration integrated verification protocol.
- Identified production dependencies.

Where existing identifiers require replacement, splitting or retirement, preserve their historical correspondence.

Do not silently change the meaning of previously established identifiers.

## 11. Required deliverables

Submit:

1. Test Plan revision `000.002`.
2. Identified verification-context catalogue.
3. Component-Behaviour-Requirement catalogue.
4. Interaction-Behaviour-Requirement catalogue.
5. Fully specified Test Cases and Test Vectors.
6. Architecture-to-requirement-to-test traceability matrix.
7. Coverage and outstanding dependency assessment.
8. Consequential Implementation Plan changes, where required.

These may be maintained as sections or associated versioned artefacts, according to existing repository conventions.

Prefer coherent, maintainable specifications over unnecessary document proliferation.

## 12. Assignment boundaries

This is a Test Plan redevelopment assignment.

Do not reopen the agreed target architecture or Backlog Item scope.

Identify any architectural ambiguity or missing requirement and submit it for Solution Architect adjudication rather than inventing a resolution.

Do not commence implementation.

Do not modify production code.

Do not resolve outstanding production capability decisions without authorisation.

Do not record acceptance on behalf of the Solution Architect.

Retain revision `000.001` and its provenance.

No staging, commit, push, merge, tag or branch transition is authorised.

Submit the revised Test Plan and associated artefacts for Solution Architect review.
````
~~~~~
