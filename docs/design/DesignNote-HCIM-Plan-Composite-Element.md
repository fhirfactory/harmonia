# HCIM Increment 3B — Plan Composite Element

**Date:** 16 December 2026  
**Status:** Solution Architect agreed candidate design  
**Classification:** Design Note  
**Implementation status:** Not authorised

## 1. Purpose

Capture the architectural and semantic design of the HCIM Plan Composite Element, including its applicability to the representation of healthcare planning information corresponding to FHIR R5 CarePlan.

The design has been informed by:

- The existing HCIM ArchiMate-aligned Element and Relationship hierarchy.
- ArchiMate Motivation Elements.
- ArchiMate Implementation & Migration Elements.
- Analysis of FHIR R5 CarePlan semantics.
- The previously established Patient, PractitionerRole and Encounter candidate models.
- The distinction between planning, undertaking, execution and assessment.
- The architectural separation between canonical information representation and operational processing.

The design establishes a generic Plan Element rather than introducing a healthcare-specific CarePlan class.

## 2. Architectural Principles

The following principles underpin the candidate design:

- HCIM is a canonical information model, not an operational processing model.
- A Plan is not a Task.
- A Plan may contain or reference Tasks without inheriting Task semantics.
- A Plan encapsulates Motivation and Implementation & Migration Elements connected through Relationships.
- The semantic richness of a Plan arises primarily from its constituent Elements and their Relationships.
- Existing HCIM Elements and Relationships are reused wherever appropriate.
- Domain-specific planning semantics do not inherently require domain-specific Java classes.
- A Plan has an identity independent of its constituent Elements.
- A Plan may exist before its implementation activities have been identified.
- Plans may be recursively composed.
- Independently governed information is referenced rather than duplicated.
- Planning information is distinct from processing and execution logic.
- FHIR correspondence is required but does not dictate the internal HCIM class structure.

## 3. Plan Semantics

A Plan is a coherent composition of Motivation and Implementation & Migration Elements, connected through Relationships, describing intent and its proposed realisation.

A Plan may represent:

- Why a change or undertaking is required.
- The circumstances motivating that change.
- The objectives to be achieved.
- The intended outcomes.
- The requirements to be satisfied.
- The constraints applicable to realisation.
- The work intended to be undertaken.
- The deliverables expected to result.
- The intended intermediate and final circumstances.

A Plan is not:

- A Task.
- A processing sequence.
- A workflow engine.
- A Digital Twin Behaviour.
- An ActionDefinition.
- An executable Praxis.
- A mechanism for determining clinical or operational decisions.

A Plan describes intent and its proposed realisation without itself implementing the mechanisms required to realise that intent.

## 4. ArchiMate Foundation

### 4.1 Motivation Elements

The existing HCIM representation of ArchiMate Motivation Elements provides the foundation for expressing the rationale and objectives of a Plan.

| Element | Applicability within Plan |
|---|---|
| Stakeholder | Identifies parties having interests or concerns associated with the Plan. |
| Driver | Identifies circumstances motivating the Plan. |
| Assessment | Represents conclusions concerning relevant circumstances. |
| Goal | Identifies an intended achievement. |
| Outcome | Represents an intended result. |
| Principle | Represents governing principles applicable to the Plan. |
| Requirement | Represents conditions or needs that must be satisfied. |
| Constraint | Represents limitations applicable to realisation. |
| Meaning | Represents the interpretation or significance of relevant information. |
| Value | Represents the relative worth or benefit associated with intended outcomes. |

The inclusion of a particular Motivation Element depends upon the purpose and nature of the Plan.

Not every Plan is required to contain every type of Motivation Element.

### 4.2 Implementation & Migration Elements

The existing HCIM representation of ArchiMate Implementation & Migration Elements provides the foundation for describing the proposed realisation of the Plan.

| Element | Applicability within Plan |
|---|---|
| WorkPackage | Represents work intended to achieve specified objectives. |
| Deliverable | Represents a defined result expected from work. |
| ImplementationEvent | Represents a significant occurrence associated with implementation. |
| Plateau | Represents a relatively stable intended or existing state. |
| Gap | Represents a difference between relevant states. |

These Elements retain their generic semantics.

They do not require healthcare-specific specialisations merely because they participate in a Plan classified as a CarePlan.

### 4.3 Relationships

Relationships establish the semantic associations between the constituent Elements.

Illustrative associations include:

- An Assessment influencing a Goal.
- A Driver motivating a Requirement.
- A Constraint limiting a proposed implementation approach.
- A WorkPackage realising a Requirement.
- A Deliverable contributing to an Outcome.
- An ImplementationEvent associated with achievement of a Plateau.

The existing HCIM Relationship model remains authoritative for permitted relationship types, directions and semantics.

The illustrative associations above do not establish new ArchiMate relationship rules.

### 4.4 Plan as a Bounded Information Model

A Plan may be considered a bounded information model describing intent and its proposed realisation.

Its semantic content is represented through independently meaningful Elements and their Relationships, rather than through an extensive collection of domain-specific Plan attributes.

This approach leverages the existing investment in the HCIM ArchiMate-aligned metamodel.

## 5. Plan Candidate Class

```java
public class Plan extends CompositeBusinessElement {

    Topic planType;
    Topic intent;

    PlanStatus status;

    InternalReference subject;
    InternalReference custodian;

    EffectivePeriod temporalScope;

    List<InternalReference> motivationElements;
    List<InternalReference> implementationElements;

    List<InternalReference> relationships;
}
```

Plan is a concrete HCIM class.

A separate Java class is not required for each domain-specific manifestation of Plan.

### 5.1 Attribute Semantics

| Attribute | Semantic purpose |
|---|---|
| planType | Governed classification identifying the nature of the Plan. |
| intent | Governed concept expressing the nature of the planning intent. |
| status | Lifecycle status of the Plan. |
| subject | Reference to the Element that is the subject of the Plan. |
| custodian | Reference to the party having custodial responsibility for the Plan. |
| temporalScope | Effective temporal scope of the Plan. |
| motivationElements | References to constituent Motivation Elements. |
| implementationElements | References to constituent Implementation & Migration Elements. |
| relationships | References to Relationships establishing the semantic connections within and associated with the Plan. |

Identity, name, description and other common information are expected to be provided through the existing HCIM Element hierarchy, subject to verification.

The candidate attributes must be reconciled with inherited attributes to avoid unnecessary duplication.

## 6. Plan Classification

The planType identifies the domain-specific manifestation of a Plan.

Illustrative Plan classifications include:

- CarePlan.
- TreatmentPlan.
- DischargePlan.
- RehabilitationPlan.
- OperationalPlan.
- MaintenancePlan.
- RecoveryPlan.
- ImplementationPlan.
- MigrationPlan.

These classifications do not require separate Java classes.

For example:

```text
Plan
    planType = CarePlan
    subject  = Patient reference
```

And:

```text
Plan
    planType = MaintenancePlan
    subject  = Device reference
```

Both manifestations utilise the same underlying HCIM Plan structure.

The applicable information concepts, constituent Elements, Relationships and semantic constraints may differ according to the Plan classification.

### 6.1 Calliope Governance

Calliope provides the appropriate architectural location for governed definitions associated with particular Plan classifications.

These definitions may establish:

- Applicable subject types.
- Permitted constituent Element types.
- Required information.
- Applicable terminology.
- Permitted relationship semantics.
- Domain-specific information constraints.

The precise mechanism for expressing and validating these definitions remains subject to subsequent design.

No alternative planning metamodel is introduced.

## 7. CarePlan

### 7.1 Semantics

CarePlan represents a healthcare-specific manifestation of Plan.

CarePlan is not established as a separate HCIM Java class.

Instead, CarePlan is represented by a Plan whose planType identifies the applicable healthcare planning semantics.

The subject may reference a Patient or another permitted healthcare subject.

The detailed subject cardinality and permitted reference types remain subject to correspondence assessment.

### 7.2 Illustrative CarePlan

Consider a Plan concerning the management of a Patient's renal healthcare circumstances.

```text
Plan — Renal Care Plan

    Subject
        Patient

    Motivation
        Driver
            Deteriorating renal function

        Assessment
            Assessment of current healthcare circumstances

        Goal
            Stabilisation of renal function

        Requirement
            Appropriate monitoring and treatment

        Constraint
            Limitations imposed by associated conditions

        Outcome
            Intended stable healthcare circumstances

    Implementation & Migration
        WorkPackage
            Undertake planned treatment and monitoring

        Deliverable
            Required treatment and investigation results

        ImplementationEvent
            Completion of a scheduled review

        Plateau
            Intended ongoing healthcare arrangements

    Relationships
        Applicable semantic associations
```

The example illustrates information representation rather than clinical recommendations or clinical decision-making.

The underlying clinical information remains independently governed.

## 8. Assessment, Problem, Condition and Constraint

### 8.1 Semantic Distinction

A clinical Condition or Problem is not intrinsically equivalent to an ArchiMate Assessment or Constraint.

The significance of clinical information depends upon its relationship to the particular Plan.

For example, the same Condition may:

- Motivate a Plan.
- Provide evidence supporting an Assessment.
- Establish a limitation represented through a Constraint.
- Influence a Requirement.
- Provide context for an intended Outcome.

The underlying Condition retains its independent identity and semantics.

### 8.2 Assessment

Assessment retains its generic ArchiMate-aligned semantics.

Healthcare-specific information may contribute to an Assessment without requiring the introduction of a ClinicalAssessment subclass.

An Assessment may reference independently maintained information concerning:

- Conditions.
- Problems.
- Observations.
- Diagnostic findings.
- Existing healthcare circumstances.
- PatientDisposition.
- EncounterDisposition.

The detailed clinical information model remains within the appropriate Clinical Services domain.

### 8.3 Constraint

Constraint retains its generic ArchiMate-aligned semantics.

Healthcare-specific constraints may arise from independently maintained information, including:

- Clinical conditions.
- Healthcare directives.
- Applicable consent.
- Resource limitations.
- Organisational limitations.
- Relevant temporal requirements.

The nature of the limitation is expressed through the Constraint and its Relationships.

A clinical Condition does not become a Constraint merely because it is referenced by a Plan.

### 8.4 No Healthcare-Specific Specialisation

The candidate does not introduce:

- ClinicalAssessment.
- ClinicalConstraint.
- ClinicalRequirement.
- ClinicalGoal.
- ClinicalWorkPackage.

The existing generic Elements provide the required conceptual foundations.

Healthcare-specific meaning is established through classification, information references, terminology and Relationships.

## 9. Recursive Plan Composition

Plan supports recursive composition through the existing Composition relationship.

A CarePlan may encompass other Plans, including:

- TreatmentPlan.
- DischargePlan.
- RehabilitationPlan.
- InvestigationPlan.

For example:

```text
Plan — CarePlan
    |
    +-- Plan — TreatmentPlan
    |
    +-- Plan — InvestigationPlan
    |
    +-- Plan — DischargePlan
    |
    +-- Plan — RehabilitationPlan
```

Each constituent Plan retains its own identity and applicable planning semantics.

A dedicated childPlans attribute is not established by this candidate.

The existing Relationship model provides the required composition mechanism.

Recursive Plan composition must be acyclic.

The precise ownership, containment and reference semantics must be reconciled with the existing HCIM Composition relationship.

## 10. Relationship to Task and Execution

### 10.1 Plan and Task

Plan and Task are independently meaningful concepts.

A Task describes an undertaking.

A Plan describes intent and its proposed realisation.

A Plan may reference Tasks without itself becoming a Task.

A Plan may exist before all constituent Tasks have been identified.

The constituent Tasks may change without necessarily changing the identity of the Plan.

### 10.2 WorkPackage

WorkPackage provides the ArchiMate-aligned representation of work within the Plan.

A WorkPackage may have relationships with existing HCIM Task-related Elements.

The existing ActionableTask and FulfillmentTask concepts must be assessed for their applicability.

No competing Task hierarchy is introduced by this Design Note.

### 10.3 Planning, Execution and Assessment

The following concerns remain distinct.

| Concern | Semantic purpose |
|---|---|
| Planning | Represents intent and proposed realisation. |
| Undertaking | Represents work to be undertaken. |
| Execution | Represents the actual performance of work. |
| Assessment | Represents conclusions concerning relevant circumstances or achieved results. |

A Plan may reference information associated with all four concerns without implementing the corresponding processing mechanisms.

### 10.4 Harmonia Execution Architecture

The existing Harmonia architecture remains authoritative for:

- Praxis.
- Pragma.
- Pragmatosis.
- Ergon.
- Behaviour.
- Stimulus and Effector processing.
- Action execution.
- Operational lifecycle management.

Plan is not an alternative representation of these execution mechanisms.

## 11. Relationship to Patient and Encounter

### 11.1 Patient

A Plan classified as CarePlan may have Patient as its subject.

Relevant Motivation Elements may reference the Patient's current healthcare circumstances.

Relevant Goals, Outcomes and Plateaus may contribute to the derivation of Patient.intendedDisposition.

The Patient composite remains independently identifiable.

### 11.2 Encounter

The previously established Encounter candidate contains:

```java
InternalReference encounterPlan;
```

The Plan model provides an appropriate candidate reference target for encounterPlan.

An Encounter Plan may be represented as a Plan classified according to its healthcare planning purpose.

A separate EncounterPlan Java class is not required solely to express planning at Encounter granularity.

The precise permissible reference classifications remain subject to detailed validation.

### 11.3 HealthcareInteraction

HealthcareInteraction contains:

```java
List<InternalReference> basedOn;
```

This collection may reference applicable Plans and other initiating information.

A Plan may express intended healthcare activities that subsequently correspond to realised HealthcareInteractions.

The association between a Plan and a HealthcareInteraction does not establish that the Plan itself implements or executes the interaction.

### 11.4 Current and Intended Disposition

The existing Patient and Encounter candidates provide representations of current and intended disposition.

Plan provides a source of information concerning intended circumstances.

Relevant Goals, Outcomes, Plateaus and associated Implementation Elements may contribute to the derivation of intended disposition.

Current disposition remains derived from relevant current healthcare information.

The actual achievement of intended circumstances may provide information supporting subsequent Assessments.

The derivation and refresh mechanisms remain outside the Plan information model.

## 12. Plan Lifecycle and Temporal Scope

Plan has an independently identifiable lifecycle.

Its lifecycle is distinct from the lifecycle of individual WorkPackages, Tasks and associated activities.

Completion of all currently identified Tasks does not necessarily establish completion of the Plan.

A Plan may be revised while retaining its identity.

The candidate includes:

```java
Topic intent;
PlanStatus status;
EffectivePeriod temporalScope;
```

These attributes distinguish:

- The nature of the planning intent.
- The lifecycle status of the Plan.
- The period during which the Plan applies.

The detailed status and intent vocabularies remain to be established.

The preservation of original and revised planning information must be reconciled with existing HCIM information lifecycle and versioning mechanisms.

No operational Plan lifecycle engine is established.

## 13. Plan Custodianship and Associated Parties

The custodian identifies the party having custodial responsibility for the Plan.

Custodianship is distinct from:

- The subject of the Plan.
- Contributors to the Plan.
- Stakeholders.
- Responsible parties undertaking implementation.
- Parties responsible for funding.
- Parties authorised to modify the Plan.

Relevant associations may be expressed through existing Relationship and Assignment mechanisms.

A CareTeam may be associated with a Plan without requiring a healthcare-specific careTeam attribute within the generic Plan class.

The detailed relationship vocabulary and reference constraints remain subject to subsequent modelling.

## 14. FHIR R5 CarePlan Correspondence

The following table records the candidate semantic disposition of the 23 FHIR R5 CarePlan-specific attributes.

It is not a completed or validated transformation specification.

| FHIR attribute | Candidate HCIM representation |
|---|---|
| identifier | Inherited Element identifier information. |
| instantiatesCanonical | Relationship to an applicable canonical Plan definition or archetype. |
| instantiatesUri | Relationship to an externally identified definition. |
| basedOn | Relationship to initiating information. |
| replaces | Qualified replacement relationship. |
| partOf | Recursive Plan composition. |
| status | PlanStatus. |
| intent | Plan intent. |
| category | Governed Plan classifications and associated classification information. |
| title | Inherited Element name. |
| description | Inherited Element description. |
| subject | Plan subject. |
| encounter | Relationship to the applicable Encounter. |
| period | Plan temporalScope. |
| created | Applicable information creation metadata. |
| custodian | Plan custodian. |
| contributor | Qualified contributor and Stakeholder associations. |
| careTeam | Relationship to applicable CareTeam Elements. |
| addresses | Associations with relevant clinical information, Drivers and Assessments. |
| supportingInfo | Relationships to supporting information. |
| goal | Constituent Goal Elements. |
| activity | Implementation Elements and associated planned and realised activity information. |
| note | Applicable annotation information. |

### 14.1 Activity Correspondence

FHIR CarePlan.activity contains nested information concerning:

- Planned activity references.
- Performed activities.
- Progress annotations.

The HCIM model must preserve the association between these information items.

It is insufficient merely to place all referenced activities into an undifferentiated collection of Implementation Elements.

Detailed correspondence must establish how existing Relationships, WorkPackages, Tasks and associated information preserve:

- The identity of each activity grouping.
- The association between planned and performed activities.
- Coded activity information.
- References to independently represented activity information.
- Activity-specific progress annotations.

No additional activity representation is established until the existing HCIM constructs have been assessed.

### 14.2 Classification Correspondence

FHIR CarePlan permits multiple category values.

The proposed Plan contains a governed planType.

The detailed correspondence activity must establish preservation of additional FHIR classifications without conflating them with the primary Plan classification.

### 14.3 Clinical Information Correspondence

FHIR CarePlan.addresses may contain coded concepts, references or both.

The HCIM correspondence must preserve these representations and their associations with the Plan.

Clinical Problems and Conditions must not be transformed into Assessments or Constraints merely to accommodate them within the Plan structure.

### 14.4 External Definition Correspondence

Canonical references and external definition URIs must retain their applicable identity and version semantics.

These references must not be reduced to unqualified local references where doing so would lose information.

### 14.5 Coverage Assessment

Conceptual correspondence has been identified for the substantive FHIR R5 CarePlan attributes.

However, the candidate does not establish that the current HCIM implementation can already represent every valid FHIR CarePlan instance without information loss.

That capability must be demonstrated through the separate correspondence and transformation activity established in Section 18.

## 15. Relationship to Digital Twin Architecture

Plan belongs to HCIM and remains a canonical information representation.

A Plan may provide information used by the Digital Twin Framework during Context Load and Action processing.

However, Plan does not incorporate the operational intelligence required to interpret or realise that information.

| Concept | Responsibility |
|---|---|
| Plan | Represents intent and proposed realisation. |
| Motivation Elements | Represent rationale, objectives, requirements and constraints. |
| Implementation Elements | Represent proposed implementation arrangements. |
| Participant | Represents the Context-loaded operational Actor. |
| ParticipantState | Represents operational state available to Behaviour. |
| ActionDefinition | Defines the operational Action contract. |
| ActionBody | Defines processing logic. |
| Behaviour | Provides governed processing execution. |

HCIM has no dependency upon the Digital Twin Participant model.

The execution of a Plan remains distinct from its information representation.

## 16. Clinical Services Boundary

The generic Plan model permits healthcare planning information to be represented without requiring Harmonia to assume responsibility for clinical planning or decision-making.

The following capabilities are distinct:

| Capability | Architectural scope |
|---|---|
| Represent recorded healthcare planning information | In scope |
| Preserve and exchange healthcare planning information | In scope |
| Represent relationships between clinical information and planning Elements | In scope |
| Represent intended healthcare circumstances | In scope |
| Represent planned and realised healthcare activities | In scope |
| Determine clinically appropriate treatment | Outside current functional scope |
| Generate clinical diagnoses | Outside current functional scope |
| Establish clinical treatment objectives autonomously | Outside current functional scope |
| Interpret clinical findings to prescribe treatment | Outside current functional scope |

Representational completeness does not imply clinical functional responsibility.

## 17. Outstanding Design Matters

| Matter | Required activity |
|---|---|
| Plan inheritance | Verify compatibility with CompositeBusinessElement. |
| Inherited attributes | Confirm identity, naming, description, annotation and metadata representation. |
| Motivation Elements | Verify existing implementations and their reference semantics. |
| Implementation Elements | Verify existing implementations and their reference semantics. |
| Relationship model | Verify permitted relationship types, directions and constraints. |
| Plan boundary | Establish membership and relationship-closure semantics. |
| PlanType | Establish governed classification vocabulary. |
| Intent | Establish generic planning intent vocabulary. |
| PlanStatus | Establish lifecycle vocabulary and semantics. |
| Subject | Establish cardinality and permitted reference targets. |
| Custodian | Establish applicable responsibility semantics. |
| Temporal scope | Verify EffectivePeriod compatibility. |
| Recursive composition | Establish acyclic composition and reference consistency. |
| Task association | Assess ActionableTask and FulfillmentTask correspondence. |
| WorkPackage | Establish detailed relationships with constituent undertakings. |
| Clinical information | Establish Problem and Condition reference semantics. |
| Assessment and Constraint | Establish appropriate association semantics without domain-specific specialisation. |
| EncounterPlan | Validate Plan as the permitted reference target. |
| BasedOn | Establish generic initiating relationship semantics. |
| Activity correspondence | Preserve planned and performed activity groupings and progress information. |
| Multiple classifications | Preserve FHIR category semantics. |
| External definitions | Preserve URI, canonical identity and version semantics. |
| Annotations | Preserve Plan-level and activity-specific annotations. |
| FHIR correspondence | Complete lossless bidirectional mapping and transformation verification. |

These matters are not implicitly resolved through agreement to the candidate conceptual model.

## 18. Increment 3B — Lossless FHIR and HCIM Correspondence

### 18.1 Additional Acceptance Requirement

Increment 3B shall include explicit verification of lossless bidirectional correspondence between the applicable FHIR R5 resources and their corresponding HCIM information representations.

This requirement applies to all four resource families considered during Increment 3B:

| FHIR R5 resource | Principal HCIM representation |
|---|---|
| Patient | Patient and associated supporting Elements. |
| PractitionerRole | PractitionerPosition, PractitionerRole, Fulfiller and PractitionerRoleContext. |
| Encounter | Encounter, HealthcareInteraction and associated supporting Elements. |
| CarePlan | Plan, Motivation Elements, Implementation Elements and Relationships. |

The mapping is not constrained to one FHIR resource corresponding to one HCIM Element.

A FHIR resource may correspond to a coherent composition of HCIM Elements and Relationships.

Likewise, a coherent HCIM representation may require multiple FHIR resources when projected into FHIR.

### 18.2 Semantic Preservation

The mapping shall preserve applicable source information, including:

- Identity.
- Identifiers.
- References.
- Reference versions.
- Cardinalities.
- Optionality.
- Terminology and coding information.
- Nested structures.
- Choice-type semantics.
- Temporal information and precision.
- Lifecycle semantics.
- Relationships.
- Annotations.
- Extensions and modifier extensions.
- Applicable Resource and DomainResource information.

The transformation must not silently:

- Discard valid source information.
- Infer information not supplied by the source.
- Conflate independently meaningful concepts.
- Replace authoritative information with derived summaries.
- Reduce information precision.
- Alter reference semantics.
- Substitute HCIM lifecycle semantics for different FHIR lifecycle semantics.

### 18.3 Mapping Specifications

An explicit bidirectional mapping specification shall be prepared for each resource family.

Each specification shall identify:

- Source information paths.
- Target HCIM Elements and attributes.
- Applicable Relationships.
- Transformation rules.
- Cardinality transformations.
- Vocabulary transformations.
- Identity and reference transformations.
- Preservation mechanisms for information without direct correspondence.
- Reverse transformation rules.
- Applicable validation requirements.

Every identified correspondence gap shall have an explicit disposition.

### 18.4 FHIR-Originated Round Trip

The following transformation shall be demonstrated:

```text
FHIR R5
    |
    v
HCIM
    |
    v
FHIR R5
```

The resulting FHIR representation shall preserve the semantic information contained within the original FHIR representation.

The correspondence assessment must distinguish semantic equivalence from byte-for-byte serialisation equivalence.

A change in JSON property order, for example, does not inherently represent information loss.

Changes affecting clinically, operationally or structurally significant information are not acceptable.

### 18.5 HCIM-Originated Round Trip

The following transformation shall also be assessed:

```text
HCIM
    |
    v
FHIR R5
    |
    v
HCIM
```

HCIM is intentionally richer than the corresponding FHIR resource structures.

Consequently, native HCIM information may require:

- Multiple FHIR resources.
- Applicable FHIR extensions.
- Additional governed representation mechanisms.

The transformation specification shall define the supported FHIR representation boundary and demonstrate lossless round trips within that boundary.

Where information cannot be represented losslessly using the selected FHIR representation, the limitation must be explicitly identified and resolved or submitted to the Solution Architect for disposition.

A lossy projection must not be represented as a lossless mapping.

### 18.6 Original Information Preservation

Preserving an opaque copy of the original FHIR resource is not, by itself, evidence of successful semantic mapping into HCIM.

The mapped information must be available through the appropriate HCIM Elements, datatypes and Relationships.

Where additional source-preservation mechanisms are required, their purpose and limitations must be explicitly documented.

Such mechanisms must not conceal deficiencies in the canonical model.

### 18.7 Verification

The transformation Test Plan shall include representative and boundary-condition examples covering:

- Minimum valid resource instances.
- Populated optional attributes.
- Repeating attributes.
- Nested backbone elements.
- Multiple codings.
- Coded concepts and references.
- Missing optional information.
- Temporal boundaries and precision.
- Resource lifecycle differences.
- Versioned references.
- Recursive composition.
- Multiple healthcare manifestations.
- Concurrent role fulfilment.
- Multiple HealthcareInteractions.
- Planned and performed CarePlan activities.
- Extensions and modifier extensions.
- Invalid and unsupported information.
- Bidirectional round-trip transformations.

Validation shall include FHIR structural and semantic validation against the applicable R5 resource definitions.

HCIM validation shall assess the integrity of the resulting Elements and Relationships.

### 18.8 Architectural Review

Where the correspondence activity identifies deficiencies in the agreed candidate HCIM models, those deficiencies shall be recorded and submitted for architectural review.

The implementation must not silently introduce new Elements, attributes or relationships to accommodate transformation deficiencies.

Lossless correspondence is an architectural requirement as well as an implementation verification requirement.

## 19. Design Conclusion

Plan is established as a generic CompositeBusinessElement encapsulating Motivation and Implementation & Migration Elements connected through Relationships.

CarePlan is established as a governed classification of Plan rather than a separate Java class.

The design:

- Reuses the existing HCIM ArchiMate-aligned metamodel.
- Separates planning from undertaking and execution.
- Accommodates recursive Plan composition.
- Preserves the generic semantics of Assessment and Constraint.
- Accommodates healthcare-specific clinical information through appropriate references and Relationships.
- Provides a candidate reference target for Encounter.encounterPlan.
- Provides information relevant to intended Patient and Encounter dispositions.
- Has applicability beyond healthcare throughout Harmonia.

This completes the conceptual modelling of the four resource families addressed during HCIM Increment 3B.

Detailed model reconciliation, implementation and lossless FHIR correspondence remain subject to subsequent authorised activities.