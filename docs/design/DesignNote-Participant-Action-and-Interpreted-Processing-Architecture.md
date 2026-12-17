<!-- Copyright (c) 2026 Mark Hunter. SPDX-License-Identifier: GPL-3.0-or-later -->

# Design Note — Participant, Action and Processing Architecture

**Status:** Consolidated Candidate Design  
**Date:** 15 December 2026  
**Architectural Domain:** Harmonia Digital Twin Framework  
**Model Ownership:** Calliope

## 1. Architectural Intent

Establish a common operational Actor abstraction for Harmonia Digital Twins, supported by a reusable, extensible mechanism for defining, invoking and processing Actions.

The design maintains a clear separation between:

- Canonical information representation.
- Operational state representation.
- Action definition.
- Processing logic.
- Processing execution.
- Operational assurance.

It leverages the existing Harmonia Digital Twin, Behaviour, Ergon, Praxis, Pragma, Mneme and Stimulus/Effector architecture rather than introducing alternative execution or orchestration mechanisms.

## 2. HCIM Boundary

The Harmonia Canonical Information Model remains an information representation model.

HCIM provides Simple and Composite Elements, their relationships, attributes and associated information semantics.

Operational intelligence is not incorporated into HCIM Elements.

Participant specialises an HCIM BusinessActor but belongs to the Digital Twin model family within Calliope.

HCIM has no dependency upon Participant or the Digital Twin processing model.

## 3. Participant

Participant represents the Context-loaded operational Actor associated with a Digital Twin.

```java
public abstract class Participant extends BusinessActor {

    // Identity and Definition
    Identifier twinId;
    InternalReference entity;
    BusinessRole role;

    // Responsibilities
    Assignment owner;
    Assignment assurer;
    Assignment executor;
    Assignment responsibleParty;
    Assignment fundingParty;

    // Operational State
    ParticipantState state;

    // Actions
    Map<Topic, ActionDefinition> actionCatalogue;
    Map<Topic, ActionDefinition> supportedActions;
    Map<Topic, ActionDefinition> allowableActions;

    // Activity
    List<InternalReference> executingActions;
}
```

Participant provides the operational Context upon which Behaviour operates.

Participant does not independently implement workflow execution, persistence, scheduling or authorisation.

### 3.1 Action Collections

| Collection | Semantics |
|---|---|
| ActionCatalogue | Actions defined for the Participant's operational domain. |
| SupportedActions | Actions supported by the particular Participant. |
| AllowableActions | Supported Actions considered applicable under the current operational state and Context. |
| ExecutingActions | References to Action occurrences currently being undertaken. |

AllowableActions does not constitute an authorisation grant. Applicable Themis decisions remain authoritative.

## 4. ParticipantState

ParticipantState represents the operational state available to Behaviour following Context Load.

```java
public class ParticipantState {

    Map<String, StateElement> statusSet;
}
```

```java
public class StateElement extends ElementDigestEntry {

    String stateElementName;
}
```

StateElement reuses the existing ElementDigestEntry semantics.

| Attribute | Semantics |
|---|---|
| stateElementName | Symbolic name within ParticipantState. |
| qualifier | Governed information concept. |
| structure | Governed datatype or information structure. |
| value | Serialised state value. |
| sequence | Order of state evaluation or checking. |

The statusSet provides direct named access to individual StateElements.

The inherited sequence provides deterministic evaluation ordering independently of Map iteration order.

ParticipantState is materialised through Context Load and does not establish an alternative authoritative persistence mechanism.

## 5. ActionVocabulary

ActionVocabulary establishes the governed vocabulary of Actions applicable to a particular operational domain.

Actions are identified through Topics.

Existing Topic and TopicMask mechanisms support Action identification, classification and Behaviour interest matching.

ActionVocabulary establishes common semantics across Participant implementations, Behaviour, collaboration interfaces and external Action invocation mechanisms.

## 6. ActionDefinition

ActionDefinition describes the operational contract and processing specification of an Action.

```java
public class ActionDefinition {

    Topic name;
    String objective;

    Map<String, ActionParameter> parameters;

    List<Exclusion> exclusions;
    List<Predecessor> predecessors;

    List<Condition> preconditions;
    List<Condition> postconditions;

    ActionBody body;
}
```

### 6.1 Action Parameters

```java
public class ActionParameter {

    String name;
    Topic concept;
    Topic structure;
    boolean mandatory;
}
```

ActionParameter describes the information expected when invoking an Action.

Information concepts and structures reuse governed canonical vocabulary.

### 6.2 Action Constraints

```java
public record Exclusion(
    Topic other,
    Topic overlap
) {}
```

```java
public record Predecessor(
    Topic action,
    Topic completion
) {}
```

```java
public record Condition(
    Topic concept,
    Topic test
) {}
```

| Constraint | Purpose |
|---|---|
| Exclusion | Defines incompatible or mutually exclusive Action activity. |
| Predecessor | Defines required preceding Action activity. |
| Precondition | Defines conditions applicable before processing. |
| Postcondition | Defines conditions associated with successful fulfilment. |

The precise condition expression and evaluation mechanisms require further refinement.

## 7. ActionBody

ActionBody describes the processing logic through which an Action is realised.

```java
public abstract class ActionBody {

    // Common housekeeping attributes
}
```

Two initial specialisations are established.

### 7.1 SequentialActionBody

SequentialActionBody describes an ordered sequence of processing function invocations.

```java
public class SequentialActionBody extends ActionBody {

    Map<Integer, MethodInvocation> processingSequence;
}
```

```java
public class MethodInvocation {

    String methodName;
    Map<Integer, String> parameterSet;
}
```

The processingSequence key establishes invocation order.

The parameterSet key establishes argument order.

Each parameter is a serialised JSON or XML representation.

The registered processing function definition establishes the expected meaning and structure of each parameter.

### 7.2 InterpretedActionBody

InterpretedActionBody describes processing logic expressed in a supported interpreted language.

```java
public class InterpretedActionBody extends ActionBody {

    Topic language;
    String processingLogic;
}
```

The language identifies the applicable interpretation mechanism.

The processingLogic contains the actual logic to be interpreted.

Apache FreeMarker FTL is the initial candidate language, subject to experimental validation.

### 7.3 Common Processing Foundation

Both ActionBody specialisations utilise the same ProcessingFunction framework.

```text
SequentialActionBody       InterpretedActionBody
         |                          |
 MethodInvocation             Interpreter
         |                          |
         +------------+-------------+
                      |
             ProcessingFunction
                      |
             Processing Capability
```

Neither specialisation introduces an independent workflow execution or persistence mechanism.

## 8. ProcessingFunction

ProcessingFunction provides a reusable processing capability independently of its invocation mechanism.

```java
public interface ProcessingFunction {

    Topic getFunctionName();

    String execute(Map<Integer, String> parameterSet);
}
```

Parameters and return values use serialised JSON or XML representations.

ProcessingFunction does not require explicit knowledge of:

- Participant.
- Digital Twin.
- Behaviour.
- Ergon.
- Praxis.
- Pragma.

### 8.1 ProcessingFunctionDefinition

```java
public class ProcessingFunctionDefinition {

    Topic functionName;
    String description;

    Map<Integer, FunctionParameter> parameters;

    Topic returnStructure;
}
```

```java
public class FunctionParameter {

    String parameterName;
    Topic parameterConcept;
    Topic parameterStructure;
    boolean mandatory;
}
```

ProcessingFunctionDefinition establishes the discoverable contract of a ProcessingFunction.

### 8.2 Processing Context

ProcessingFunctions may operate entirely upon their supplied parameters.

Where a ProcessingFunction requires access to Harmonia services or execution Context, these capabilities may be obtained through appropriate CDI-managed services.

Pragma and other execution machinery are not explicitly passed to every ProcessingFunction.

### 8.3 Discovery and Invocation

CDI is the preferred candidate mechanism for discovering and supplying ProcessingFunction implementations within Jakarta EE execution environments.

ProcessingFunctions may be invoked by:

- SequentialActionBody.
- InterpretedActionBody.
- Conventional Java Behaviour.
- Conventional Java Ergon.
- Interpreted Ergon processing.

The ProcessingFunction framework is not specific to Digital Twins.

## 9. Interpreted Processing Environment

The interpreted processing environment exposes a controlled set of information and processing capabilities.

Candidate named Context objects include:

| Object | Purpose |
|---|---|
| participant | Context-loaded Participant, where applicable. |
| stimulus | Incoming Stimulus. |
| parameters | Supplied invocation parameters. |
| action | Applicable ActionDefinition, where applicable. |
| pragma | Current processing Context, where applicable. |
| functions | Available ProcessingFunction capabilities. |

The interpreter must not require unrestricted access to arbitrary Java methods or objects.

ProcessingFunction invocation is mediated through the execution environment.

The precise interpreter bindings, directives, expression semantics and security constraints are subject to experimental validation.

## 10. Behaviour and Action Processing

An Action invocation is a Stimulus.

The existing Digital Twin Framework receives the Stimulus and invokes an interested Behaviour through the established processing mechanisms.

The Behaviour:

1. Receives the Action Stimulus and Context-loaded Participant.
2. Resolves the applicable ActionDefinition.
3. Applies the relevant Action constraints.
4. Executes the ActionBody through the applicable processing mechanism.
5. Produces applicable processing outputs.
6. Evaluates outcomes where completion has been established.

The Behaviour may execute a sequence of ProcessingFunctions or interpret supplied processing logic.

A separate Behaviour implementation is not required for every Action.

For example, a BedDigitalTwin may provide a common Behaviour capable of processing multiple supported Bed Actions.

Specialised Behaviours remain available where appropriate.

ActionBody processing may emit additional Action Stimuli through the established Harmonia mechanisms. Such emissions do not bypass Digital Twin serial processing or established governance.

## 11. Action Assessment and Assurance

ActionAssessment and ActionAssuranceRecord provide mechanisms for assessing and recording Action-related evidence.

These are distinct from ParticipantState and ActionBody.

Candidate assurance information includes:

- Intended outcomes.
- Observed outcomes.
- Assessed outcomes.
- Associated work.
- Applicable assurance evidence.
- The specific Action occurrence being assessed.

The detailed relationship between ActionAssessment and ActionAssuranceRecord remains subject to further design.

Existing Dokimasia, Kleio and Themis architectural responsibilities remain unchanged.

## 12. Architectural Principles

1. HCIM represents information rather than operational intelligence.
2. Participant represents the operational Actor rather than the execution engine.
3. ActionDefinition describes the operational contract.
4. ActionBody describes the processing logic.
5. ProcessingFunction provides reusable processing capability.
6. Behaviour hosts ActionBody execution.
7. Action invocation uses the established Stimulus mechanism.
8. ProcessingFunctions are not unnecessarily coupled to Harmonia execution machinery.
9. Existing Harmonia governance, persistence and workflow mechanisms remain authoritative.
10. No additional general-purpose workflow engine is introduced.

## 13. Independent Processing Experiment

A standalone experimental implementation should validate the ProcessingFunction framework and FreeMarker-based processing before integration into Harmonia.

The experiment should demonstrate:

- ProcessingFunction registration and discovery.
- JSON and XML parameter handling.
- Ordered MethodInvocation processing.
- ProcessingFunction return values.
- FreeMarker interpretation.
- Conditional processing and iteration.
- Invocation of the same ProcessingFunction through both execution mechanisms.
- Standalone and Context-aware ProcessingFunctions.
- Controlled exposure of functions to the interpreter.
- Failure propagation and bounded execution.
- Independent unit testing of ProcessingFunctions.

The experiment should not depend upon implementing Participant, Digital Twin, Behaviour or the complete Harmonia runtime.

Its purpose is to establish the suitability of the processing mechanism for subsequent integration.

## 14. Outstanding Design Matters

The following matters remain open and are not resolved by this candidate:

- Verification that ElementDigestEntry supports the proposed StateElement specialisation.
- Final Participant entity representation and reference semantics.
- Action occurrence reference semantics.
- Exact Action condition expression and evaluation mechanisms.
- ActionBody housekeeping attributes.
- JSON/XML serialisation selection and Context parameter resolution.
- ProcessingFunction naming and exact version resolution.
- ProcessingFunction failure and return-value semantics.
- Interpreter language bindings and execution constraints.
- Execution-scoped CDI Context availability.
- Detailed ActionAssessment and ActionAssuranceRecord structures.

These matters should be resolved incrementally rather than through premature expansion of the model.