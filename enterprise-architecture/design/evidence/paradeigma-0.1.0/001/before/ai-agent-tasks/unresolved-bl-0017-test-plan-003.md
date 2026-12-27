<!-- Copyright (c) 2026 Mark Hunter. SPDX-License-Identifier: GPL-3.0-or-later -->

Task-Issued-At: UNRESOLVED

# Codex · BL-0017 Test Plan 000.003 · paradeigma-0.1.0/001

Solution Architect instruction in this interaction following [Test Plan redevelopment](unresolved-bl-0017-test-plan-redevelopment.md) under the [bounded planning exception](unresolved-bl-0017-establishment.md). No attributable instruction-entry timestamp available. Preserve event and filename prefix for DR-15 treatment.

[BL-0017 000.002](../../../../../../backlog/BacklogItem-0017-Paradeigma-Mesh-Network-Test-Bed.v000.002.md) · [HLD 000.002](../../../../../../implementation/bl-0017-design.v000.002.md) · [Test Plan 000.002](../../../../../../testing/plans/paradeigma-mesh-test-plan.v000.002.md)

~~~~~
```
# Solution Architect Direction — BL-0017 Test Plan 000.003

## 1. Disposition

Test Plan revision 000.002 is not accepted.

The architectural traceability, verification detail and preservation of unresolved decisions are substantial improvements over revision 000.001.

However, the document is unnecessarily difficult to comprehend. It resembles a normalised relational dataset rather than an engineering specification intended for human consumption.

Redevelop the Test Plan as revision 000.003.

## 2. Primary documentation principle

**Local comprehensibility takes precedence over information compression.**

Write the document for a human reader who cannot memorise its entire contents.

A developer or reviewer navigating directly to an individual Test Case must be able to understand its purpose, applicable context, behavioural obligations, execution procedure and expected outcomes without reconstructing its meaning from numerous unrelated tables and sections.

Use:

- Meaningful, descriptive headings.
- Explanatory prose where appropriate.
- Explicit statements of required behaviour.
- Tables where they improve comprehension.
- Cross-references for supporting detail rather than fundamental meaning.

Deliberate repetition of descriptive context is acceptable. Duplication of authoritative requirement definitions is not.

Avoid cryptic composite references such as `V/Build/P2 · AC-2` as substitutes for meaningful descriptions.

## 3. Preserve the abstraction hierarchy

Maintain a clear distinction between:

1. Scenario / Use-Case Context / Non-Functional Requirement.
2. Component-Behaviour-Requirement and Interaction-Behaviour-Requirement.
3. Test Case.
4. Test Vector.
5. Test Execution Result.

Each represents a distinct engineering concept.

Do not flatten these concepts into a single verification matrix.

### Behaviour Requirements

A Behaviour Requirement is a statement of required behaviour, not a description of a particular test stimulus.

For example:

**CBR-CONFIG-001 — Deployment Configuration Validation**

The Conductor shall validate the supplied Deployment Configuration against its supported configuration schema before undertaking deployment activity.

Multiple Test Vectors may verify this requirement using supported, unsupported, missing and malformed schema versions.

Do not create a separate Behaviour Requirement merely because a different input value is being tested.

Similarly:

**IBR-RMI-001 — Normal RMI Exchange**

Under normal operational conditions, an RMI invocation shall result in execution of the registered operation at the identified destination and return of the corresponding functional response to the source.

This requirement may apply to all qualified RMI Interactions identified in the High-Level Design.

Do not create hundreds of semantically identical Behaviour Requirements merely to associate them with different architectural Interactions.

Define reusable Behaviour Requirements with explicit applicability.

Create distinct Behaviour Requirements where the required behaviour genuinely differs.

## 4. Test Case organisation

Make the Test Case a first-class, independently comprehensible section of the Test Plan.

Each Test Case shall contain:

- Permanent identifier and descriptive title.
- Purpose.
- Applicable Scenario, Use-Case Context and Non-Functional Requirements.
- Applicable Behaviour Requirements.
- Architectural subjects.
- Preconditions.
- Execution procedure.
- Applicable Test Points.
- Expected outcomes.
- Constituent Test Vectors or an explicit reference to their population.
- Evidence requirements.
- Known dependencies and limitations.

Present the Test Case as a coherent engineering specification.

A Test Case identifier must not exist merely as a prefix for Test Vector identifiers.

## 5. Test Vectors and fixtures

Retain individually identifiable Test Vectors and their explicit verification assertions.

Parameterised Test Vector populations are acceptable and encouraged where they avoid unnecessary repetition.

Large mechanically generated populations may reside in associated CSV artefacts.

However, the human-readable Test Case must explain what those vectors verify and how their results are assessed.

Move detailed workload-generation algorithms, deterministic payload construction, timing calculations and reusable synthetic input definitions into appropriately referenced Test Fixture specifications.

The Test Plan must remain understandable without requiring the reader to mentally execute those algorithms.

Do not arbitrarily reduce the verification population to make the document shorter.

Equally, do not multiply verification obligations merely because a Cartesian product can be generated. Establish the justification for each applicable population.

## 6. Document organisation

Organise the revised specification broadly as follows:

1. Introduction, purpose and scope.
2. Verification Contexts.
3. Component-Behaviour-Requirements.
4. Interaction-Behaviour-Requirements.
5. Test Cases, with their constituent Test Vectors.
6. Shared Test Fixtures.
7. Execution and evidence requirements.
8. Coverage, traceability and outstanding dependencies.

Associated artefacts may contain extensive fixture definitions, generated vector populations and traceability matrices.

These are supporting artefacts, not substitutes for a comprehensible Test Plan.

## 7. Preservation and boundaries

Retain the substantive engineering work undertaken in revisions 000.001 and 000.002.

Preserve verification coverage, historical identifier correspondence, architectural bindings, evidence obligations and unresolved production dependencies.

Do not silently introduce, remove or modify behavioural obligations during restructuring.

Identify any proposed substantive change separately for Solution Architect adjudication.

The revised Backlog Item and High-Level Design remain the architectural basis.

Do not commence implementation, modify production code or adjudicate outstanding decisions.

No Git staging, commit, push, merge, tag or branch transition is authorised.

## 8. Review criterion

Before submitting revision 000.003, assess the document from the perspective of a developer who has been assigned one Test Case and has not previously read the entire Test Plan.

Can that developer understand what is being verified, why it is being verified, how to execute the verification and what constitutes success?

If not, the document requires further refinement.

**The Test Plan is an engineering communication artefact first and a machine-processable verification specification second. It must serve both purposes.**

Submit revision 000.003 for Solution Architect review.
```
~~~~~
