<!-- Copyright (c) 2026 Mark Hunter. SPDX-License-Identifier: GPL-3.0-or-later -->

Task-Issued-At: UNRESOLVED

# BL-0017 planning correction · Codex · paradeigma-0.1.0/001

Solution Architect direction in this interaction following [establishment and bounded exception](unresolved-bl-0017-establishment.md). No attributable instruction-entry timestamp supplied. Time and prefix require DR-15 treatment before closure. [Originating item 000.001](../../../../../../backlog/BacklogItem-0017-Paradeigma-Mesh-Network-Test-Bed.v000.001.md) → [proposed 000.002](../../../../../../backlog/BacklogItem-0017-Paradeigma-Mesh-Network-Test-Bed.v000.002.md).

~~~~~
````
# Solution Architect Direction — BL-0017 Planning Correction

## 1. Disposition

BL-0017 Backlog Item revision `000.001` and its associated Design Definition are not accepted in their current form.

The documents contain useful engineering requirements, constraints, implementation considerations and dependency findings, but do not adequately establish the target architecture or identify the architectural interactions subject to verification.

Redevelop the Backlog Item and its associated High-Level Design as revision `000.002`.

## 2. Governing distinction

The Backlog informs the developer.

The Test Plan constrains the developer.

The Backlog Item must either contain or explicitly reference a sufficiently complete High-Level Design.

The developer must be able to understand the intended solution and its architectural behaviour without having to reverse-engineer the Test Plan.

The High-Level Design establishes what is being tested.

The Test Plan establishes how it is tested and what constitutes success.

## 3. High-Level Design

Redevelop the existing Design Definition as a genuine High-Level Design.

Distinguish between:

- The architecture of the Paradeigma Mesh Network Test Bed.
- The reference Mesh deployment exercised by the Test Bed.

Establish explicitly identified architectural elements, containment relationships, communication relationships and qualified interactions.

Use the following Solution Architect-directed modelling approach.

### 3.1 SubsystemList

Establish a named population of subsystems.

```
SubsystemList:

    Paradeigma.MeshTest.JVM.Subsystem-One
    Paradeigma.MeshTest.JVM.Subsystem-Two
    ...
    Paradeigma.MeshTest.JVM.Subsystem-XXX

    Paradeigma.MeshTest.Python.Subsystem-One
    ...
    Paradeigma.MeshTest.Python.Subsystem-YYY

    Paradeigma.MeshTest.JVM.MeshBridge-One
    Paradeigma.MeshTest.JVM.MeshBridge-Two
    Paradeigma.MeshTest.JVM.MeshBridge-Three

    Paradeigma.MeshTest.JVM.Conductor
```

For the initial reference topology:

- XXX = Eight.
- YYY = Two.
- Three MeshBridge subsystems.
- One external Test Conductor.

These are logical architectural identities, not transient runtime Instance identities.

The Conductor does not participate in the Mesh Clusters under test.

The reference topology must not constrain the configurable population supported by the implemented Test Bed.

### 3.2 NodeList

Establish explicitly identified domain-specific Mesh Nodes contained within the relevant subsystems.

For example:

```
NodeList:

    Paradeigma.MeshTest.JVM.Subsystem-One.Mesh.Node-Audit
    Paradeigma.MeshTest.JVM.Subsystem-One.Mesh.Node-Authorisation
    Paradeigma.MeshTest.JVM.Subsystem-One.Mesh.Node-Logging
    Paradeigma.MeshTest.JVM.Subsystem-One.Mesh.Node-ControlPlaneMetrics
    Paradeigma.MeshTest.JVM.Subsystem-One.Mesh.Node-ControlPlaneConfiguration
    Paradeigma.MeshTest.JVM.Subsystem-One.Mesh.Node-UserSpaceRMI

    Paradeigma.MeshTest.JVM.Subsystem-Two.Mesh.Node-Audit
    ...
```

Establish the complete reference NodeList across the JVM, Python and MeshBridge subsystems.

Identify the associated Mesh Cluster memberships.

Identify the Bridge Repeater and WebSocket Gateway elements and their relationships to the relevant communications domains.

Maintain correspondence with the existing Mechane architecture and its component responsibilities.

### 3.3 InteractionList

Establish explicitly named, directed information-flow relationships between identified Nodes.

For example:

```
Interaction.01 = Paradeigma.MeshTest.Interaction[
    Paradeigma.MeshTest.JVM.Subsystem-One.Mesh.Node-Audit,
    Paradeigma.MeshTest.JVM.Subsystem-Two.Mesh.Node-Audit
]
```

The ordered elements identify the source and destination respectively.

An Interaction establishes an architectural information-flow relationship. It does not specify a test payload, execution frequency, fault condition or test vector.

Reverse-direction communication constitutes a separately identified Interaction.

Establish the reference InteractionList necessary to exercise the agreed communications architecture, including:

- JVM-to-JVM.
- JVM-to-Python.
- Python-to-JVM.
- Python-to-Python.
- All six Mesh communications domains.

Also identify the relevant infrastructure, management and observation relationships necessary to describe the complete Test Bed architecture.

Do not conceal unsupported production capabilities by omitting their intended architectural interactions.

### 3.4 Interaction qualification

Qualify each applicable Interaction by the functions exercised through it.

For example:

```
Interaction.01.RMI
Interaction.01.MESSAGE
Interaction.01.NOTIFICATION
```

These qualified Interactions are the identified subjects of functional verification.

For each applicable function, describe its architectural semantics, including the nature of the exchange and expected return behaviour.

Distinguish:

- RMI request and response.
- MESSAGE and acknowledgement.
- NOTIFICATION without functional response.

Do not specify the actual test messages or payload contents within the High-Level Design.

Preserve any unresolved discrepancy between intended behaviour and existing production contracts for separate Solution Architect adjudication.

### 3.5 Test Point identification

Identify and name the architectural observation points associated with the relevant Interactions and infrastructure elements.

Establish where observations can be obtained, including applicable:

- Source submission and outcome.
- Destination receipt and dispatch.
- Destination functional completion.
- Response or acknowledgement.
- Framework connectivity and membership.
- Routing eligibility.
- Infrastructure failure and restoration.
- Operational-state assessment.
- External resource observation.

Test Points identify where behaviour is observable. They do not themselves prescribe test cases, evidence thresholds or acceptance results.

Establish traceability between qualified Interactions and their associated Test Points.

### 3.6 Architectural views

Provide coherent architectural views covering:

- System context.
- Subsystem composition.
- Reference deployment topology.
- Mesh Cluster membership.
- Directed information flows.
- Independent Test Management Network.
- Fault-control and infrastructure-restoration relationships.
- Evidence-generation, collection and analysis relationships.

Use consistent architectural identifiers across all views and catalogues.

Use appropriate diagrams where they communicate relationships more effectively than prose.

The architecture must be understandable independently of the Test Plan.

## 4. Backlog Item redevelopment

Rewrite the Backlog Item to communicate the intended solution to the developer.

Include:

- Architectural purpose and context.
- Target architecture, through explicit reference to the High-Level Design.
- Intended functional and operational outcomes.
- Principal component responsibilities.
- Qualified interaction capabilities.
- Identified observation and Test Point capabilities.
- Scope and architectural boundaries.
- Associated implementation activities.
- High-level acceptance criteria.

The Backlog Item must not become a condensed Test Plan.

Preserve the agreed independent Paradeigma release lifecycle and production isolation requirements.

## 5. Test Plan traceability

The subsequent Test Plan must derive its verification population from the accepted High-Level Design.

For example, test cases and vectors should reference:

```
Interaction.01.RMI
```

and its associated Test Points.

The Test Plan owns:

- Test messages and payloads.
- Test inputs and preconditions.
- Execution sequences.
- Workload frequencies and concurrency.
- Fault conditions.
- Expected results.
- Negative controls.
- Evidence requirements.
- Acceptance thresholds.

Do not treat the existing population of 72 traffic vectors as the architectural definition.

The architectural interaction population must be established first. The verification population must subsequently be derived from it.

## 6. Preservation of existing work

Preserve the useful engineering material already produced, including:

- Configuration contracts.
- Evidence contracts.
- Workload-generation considerations.
- Fault-injection and recovery responsibilities.
- Production dependency findings.
- Security and isolation requirements.
- Release governance proposals.

Allocate this material to the appropriate architectural, implementation or verification artefact.

Do not discard substantive findings merely because the current document structure is inadequate.

The outstanding production dependency decisions remain open.

## 7. Assignment boundary

For this corrective assignment:

1. Redevelop the High-Level Design.
2. Redevelop the Backlog Item against that High-Level Design.
3. Identify consequential changes required in the Implementation Plan and Test Plan.
4. Submit the revised architectural and backlog artefacts for Solution Architect review.

Do not finalise the revised Implementation Plan or Test Plan until the architectural foundation has been accepted.

Do not commence implementation.

Do not modify production code.

Do not adjudicate the outstanding production capability decisions on behalf of the Solution Architect.

Retain revision `000.001` and its provenance.

No staging, commit, push, merge, tag or branch transition is authorised.
````
~~~~~
