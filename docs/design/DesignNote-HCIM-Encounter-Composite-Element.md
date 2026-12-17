# HCIM Increment 3B — Encounter Composite Element

**Date:** 16 December 2026  
**Status:** Solution Architect agreed candidate design  
**Classification:** Design Note  
**Implementation status:** Not authorised

## 1. Purpose

Capture the architectural and semantic design of the HCIM Encounter Composite Element and its associated HealthcareInteraction Element and supporting datatypes.

The design has been informed by:

- Analysis of FHIR R5 Encounter semantics.
- The HCIM ArchiMate-aligned Element hierarchy.
- The previously established Patient and HealthcareContext candidate models.
- The distinction between individual healthcare interactions and their composition.
- The representation of healthcare circumstances, coordination and intended activity.
- The architectural separation between canonical information representation and Digital Twin operational behaviour.

The design establishes Encounter as a coherent, independently identifiable composition of related healthcare interactions, rather than an individual interaction or processing sequence.

## 2. Architectural Principles

The following principles underpin the candidate design:

- HCIM is a canonical information model, not an operational processing model.
- HealthcareContext represents an enduring healthcare collaboration.
- HealthcareInteraction represents an individual, continuously scoped healthcare interaction.
- Encounter represents a composition of related HealthcareInteractions and potentially other Encounters.
- Constituent HealthcareInteractions may overlap, coincide or be separated by temporal gaps.
- Encounter composition does not inherently establish an execution sequence.
- Temporal containment does not inherently establish structural containment.
- Participation in an interaction does not inherently confer responsibility or authority.
- Independently governed Elements are referenced rather than duplicated.
- Composite Elements may provide additional informational value through summarisation.
- FHIR correspondence is required but does not dictate the internal HCIM class structure.
- Representational scope does not imply functional responsibility for clinical, financial or workforce management.

## 3. Conceptual Model

The candidate establishes the following distinct concepts.

| Concept | Classification | Semantic purpose |
|---|---|---|
| HealthcareContext | BusinessCollaboration | Represents an established healthcare collaboration between a Person and a healthcare provider. |
| HealthcareInteraction | BusinessInteraction | Represents an individual interaction within a healthcare collaboration. |
| Encounter | CompositeBusinessElement | Represents a coherent collection of related healthcare interactions. |
| EncounterDisposition | ElementDigest specialisation | Provides a structured summary of Encounter circumstances. |
| ClinicalInformationReference | Supporting datatype | Qualifies references to associated clinical information. |
| Episode | HCIM Element — definition deferred | Provides a broader context within which Encounters may occur. |

HealthcareContext, HealthcareInteraction and Encounter represent independently meaningful information concepts.

The previously proposed classification of Encounter as a BusinessInteraction is superseded by this candidate design.

## 4. Encounter

### 4.1 Semantics

Encounter represents a coherent composition of related healthcare interactions.

Encounter specialises CompositeBusinessElement.

An Encounter:

- Has an independent identity.
- Has an independently managed lifecycle.
- Contains references to HealthcareInteractions.
- May contain references to other Encounters.
- May encompass multiple HealthcareContexts.
- May be associated with one or more Episodes.
- Has overarching coordination arrangements.
- Provides summarised representations of current and intended circumstances.

Encounter is not constrained to a particular healthcare service, provider, location or continuous temporal interval.

### 4.2 Candidate Class

```java
public class Encounter extends CompositeBusinessElement {

    InternalReference patient;

    EncounterStatus status;

    InternalReference encounterManager;
    ExtendedContactDetail encounterContact;
    InternalReference encounterPlan;

    List<InternalReference> healthcareInteractions;
    List<InternalReference> encounters;
    List<InternalReference> episodes;

    EncounterDisposition currentDisposition;
    EncounterDisposition intendedDisposition;
}
```

### 4.3 Attribute Semantics

| Attribute | Semantic purpose |
|---|---|
| patient | Reference to the Patient associated with the Encounter. |
| status | Independently maintained lifecycle status of the Encounter. |
| encounterManager | Reference to the party responsible for coordinating the Encounter. |
| encounterContact | Designated point of contact for the Encounter. |
| encounterPlan | Reference to the plan describing intended healthcare activities and arrangements. |
| healthcareInteractions | References to constituent HealthcareInteractions. |
| encounters | References to constituent Encounters. |
| episodes | References to associated Episode Elements. |
| currentDisposition | Summarised representation of current Encounter circumstances. |
| intendedDisposition | Summarised representation of intended Encounter circumstances. |

The Encounter composite does not establish ownership over the independently governed Elements that it references.

### 4.4 Recursive Composition

Encounter supports recursive composition.

For example:

```text
Encounter — Hospital Admission
    |
    +-- HealthcareInteraction — Admission
    |
    +-- HealthcareInteraction — Inpatient Care
    |
    +-- Encounter — Dialysis Treatment
    |       |
    |       +-- HealthcareInteraction — Pre-dialysis Assessment
    |       +-- HealthcareInteraction — Dialysis
    |       +-- HealthcareInteraction — Post-dialysis Assessment
    |
    +-- Encounter — Diagnostic Investigation
    |       |
    |       +-- HealthcareInteraction — MRI
    |       +-- HealthcareInteraction — Specialist Review
    |
    +-- HealthcareInteraction — Discharge
```

Each constituent Encounter retains its own identity, lifecycle and coordination arrangements.

The composition hierarchy must be acyclic.

Recursive composition does not inherently establish a processing or orchestration sequence.

### 4.5 HealthcareContext Association

HealthcareContext association is established at the HealthcareInteraction level.

An Encounter may therefore encompass interactions associated with multiple HealthcareContexts.

For example, an inpatient Encounter may encompass interactions delivered by:

- Inpatient ward services.
- Renal services.
- Diagnostic imaging services.
- Specialist consultation services.

Encounter does not require an independently maintained HealthcareContext reference that would artificially constrain all constituent interactions to the same collaboration.

## 5. Encounter Coordination

### 5.1 Encounter Manager

The encounterManager identifies the party responsible for coordinating the overall Encounter.

The Encounter Manager is distinct from the parties responsible for individual HealthcareInteractions.

Potential Encounter Manager reference targets include:

- Practitioner.
- PractitionerRole.
- CareTeam.
- Other appropriate organisational Elements.

The permitted reference types remain subject to detailed modelling.

An Encounter Manager may retain responsibility for the overall Encounter whilst individual HealthcareInteractions have independently assigned responsibilities.

### 5.2 Encounter Contact

The encounterContact identifies the designated communication arrangements associated with the Encounter.

It is independent of the identity of the Encounter Manager.

This distinction allows an Encounter to remain independently contactable despite changes in its management or participating Practitioners.

The Encounter Contact may potentially be associated with a persistent Omilia collaboration endpoint.

The detailed representation of such communication endpoints remains subject to subsequent architectural investigation.

### 5.3 Encounter Plan

The encounterPlan references a plan describing intended healthcare activities and arrangements associated with the Encounter.

The referenced information is a Care Plan in the semantic sense.

This does not establish that the reference must target the HCIM CarePlan class.

The precise reference target is deferred until the CarePlan modelling activity.

The CarePlan analysis must consider planning at the granularity of an individual Encounter, rather than exclusively at the granularity of an Episode of Care.

## 6. Encounter Lifecycle

Encounter has its own independently maintained lifecycle status.

The lifecycle status of an Encounter is informed by, but is not necessarily derived solely from, the statuses of its constituent HealthcareInteractions.

For example:

| HealthcareInteraction | Status |
|---|---|
| Admission | Completed |
| Inpatient care | In progress |
| Dialysis | Completed |
| MRI | Planned |
| Discharge | Planned |

The overarching Encounter is in progress.

However, completion of all currently identified HealthcareInteractions does not necessarily establish that the Encounter itself is complete.

Additional HealthcareInteractions may be anticipated but not yet identified.

Consequently, Encounter retains:

```java
EncounterStatus status;
```

The detailed EncounterStatus vocabulary and lifecycle semantics remain to be established.

HCIM represents the lifecycle information without assuming responsibility for managing the associated operational lifecycle.

## 7. HealthcareInteraction

### 7.1 Semantics

HealthcareInteraction represents an individual healthcare interaction occurring within a HealthcareContext.

HealthcareInteraction specialises BusinessInteraction.

A HealthcareInteraction captures the following information dimensions.

| Dimension | Semantic purpose |
|---|---|
| What | Nature of the interaction. |
| When | Intended and actual temporal scope. |
| Where | Physical or virtual delivery location. |
| How | Mode or mechanism of healthcare delivery. |
| Who | Participants in the interaction. |
| Why | Purpose, rationale and initiating information. |
| Who pays | Parties responsible for funding. |
| Who is responsible | Parties having designated responsibilities. |
| Related appointments | Associated planned arrangements. |
| Related resources | Resources associated with the interaction. |

HealthcareInteraction describes the interaction itself rather than incorporating the clinical information management, workflow execution or operational behaviour associated with it.

### 7.2 Candidate Class

```java
public class HealthcareInteraction extends BusinessInteraction {

    InternalReference healthcareContext;

    Topic interactionType;
    Topic priority;

    HealthcareInteractionStatus status;

    EffectivePeriod intendedPeriod;
    EffectivePeriod actualPeriod;

    ElementDigest sessionDetail;
    ElementDigest subjectDisposition;
    ElementDigest interactionRequirements;

    List<InternalReference> locations;

    CodeableConcept deliveryMode;

    List<InternalReference> participants;
    List<CodeableConcept> purposes;

    List<InternalReference> responsibilities;
    List<InternalReference> fundingParties;
    List<InternalReference> accounts;

    List<InternalReference> appointments;
    List<InternalReference> resources;
    List<InternalReference> basedOn;

    List<ClinicalInformationReference> clinicalInformation;
}
```

### 7.3 Attribute Semantics

| Attribute | Semantic purpose |
|---|---|
| healthcareContext | Reference to the applicable healthcare collaboration. |
| interactionType | Governed concept identifying the nature of the interaction. |
| priority | Governed concept identifying relative urgency or importance. |
| status | Lifecycle status of the interaction. |
| intendedPeriod | Intended continuous temporal scope. |
| actualPeriod | Actual continuous temporal scope. |
| sessionDetail | Supplementary information specific to the interaction type. |
| subjectDisposition | Circumstances of the subject within the interaction. |
| interactionRequirements | Requirements and arrangements applicable to the interaction. |
| locations | Physical or virtual locations associated with delivery. |
| deliveryMode | Mechanism through which healthcare is delivered. |
| participants | Elements directly participating in the interaction. |
| purposes | Purposes of undertaking the interaction. |
| responsibilities | References to applicable Assignment Elements. |
| fundingParties | Parties responsible for funding the interaction. |
| accounts | Associated financial accounts. |
| appointments | References to associated Appointments. |
| resources | References to associated resources. |
| basedOn | References to initiating requests, plans or undertakings. |
| clinicalInformation | Qualified references to associated clinical information. |

## 8. Temporal Semantics

### 8.1 Continuous Interaction Scope

A single HealthcareInteraction has a continuous temporal scope.

Discontinuous healthcare activity may be represented through multiple HealthcareInteractions.

HealthcareInteractions are not required to be sequential or mutually exclusive.

For example:

| HealthcareInteraction | Start | End |
|---|---|---|
| Inpatient care | Monday 08:00 | Thursday 14:00 |
| Nursing visit | Monday 10:00 | Monday 10:30 |
| Dialysis | Tuesday 09:00 | Tuesday 13:00 |
| MRI | Wednesday 11:00 | Wednesday 11:45 |
| Discharge assessment | Thursday 10:00 | Thursday 11:00 |

The inpatient HealthcareInteraction spans several other HealthcareInteractions.

It remains a HealthcareInteraction in its own right.

### 8.2 Intended and Actual Periods

HealthcareInteraction distinguishes intended and actual temporal scopes.

```java
EffectivePeriod intendedPeriod;
EffectivePeriod actualPeriod;
```

The intendedPeriod describes the anticipated temporal scope of the interaction.

The actualPeriod describes its realised temporal scope.

A HealthcareInteraction may be identified before it commences.

Changes to its intended completion time do not inherently establish a new HealthcareInteraction.

For example, an inpatient stay originally anticipated to last three days may subsequently be expected to last five days whilst retaining its identity.

The precise semantics for recording original and revised intended periods remain subject to subsequent design.

### 8.3 Encounter Duration

Encounter duration is not necessarily the sum of the durations of its constituent HealthcareInteractions.

Constituent HealthcareInteractions may overlap.

An Encounter may also encompass periods in which no HealthcareInteraction occurs.

Consequently, Encounter duration is a derived characteristic whose interpretation depends upon the information being requested.

Examples include:

- Overall elapsed duration.
- Inpatient duration.
- Duration of a particular treatment type.
- Duration excluding periods of absence.

The derivation mechanism must account for overlapping temporal intervals.

No single independently maintained Encounter length attribute is established by this candidate.

The preservation of externally supplied duration information remains a FHIR correspondence consideration.

## 9. Interaction Classification and Session Details

### 9.1 Interaction Type

The nature of a HealthcareInteraction is identified through a governed Topic.

```java
Topic interactionType;
```

Illustrative interaction types include:

- Admission.
- Inpatient care.
- Outpatient consultation.
- Emergency care.
- Nursing visit.
- Dialysis.
- Diagnostic imaging.
- Virtual consultation.
- Telephone consultation.
- Discharge.

These examples do not constitute an established terminology binding.

The interactionType avoids requiring a separate HealthcareInteraction subclass for every type of healthcare activity.

### 9.2 Session Detail

Different HealthcareInteraction types require different supplementary information.

This is represented through:

```java
ElementDigest sessionDetail;
```

Illustrative examples include:

| Interaction type | Session detail |
|---|---|
| Virtual consultation | Conference endpoint, meeting identifier and connection arrangements. |
| Inpatient care | Ward, room and bed-related information. |
| Telephone consultation | Contact number and call reference. |
| Dialysis | Treatment station and equipment-related information. |
| Home visit | Access and arrival arrangements. |
| Admission | Admission source, origin and associated identifiers. |
| Discharge | Destination and discharge disposition. |

The interactionType establishes the semantics of the interaction.

The sessionDetail captures supplementary information specific to that interaction type.

Expected sessionDetail concepts and structures may be established through governed Calliope definitions.

Actual resource allocations, endpoint credentials and independently managed information must not be unnecessarily duplicated within sessionDetail.

### 9.3 Virtual Services

Virtual service delivery does not require a dedicated HealthcareInteraction subclass or a dedicated virtual-service attribute.

A virtual consultation is a HealthcareInteraction whose interactionType identifies its nature.

Relevant session-specific information is captured through sessionDetail.

Applicable communication endpoints may be independently referenced.

This provides a foundation for representing Omilia-supported interactions without introducing communication execution or routing logic into HCIM.

### 9.4 Delivery Mode

The deliveryMode describes how the interaction is delivered.

The precise distinction and correspondence between interactionType and deliveryMode remain subject to detailed vocabulary development.

The two attributes must not introduce conflicting classifications of the same interaction.

## 10. Participation, Location and Responsibility

### 10.1 Participation

Participation is specific to the HealthcareInteraction being represented.

```java
List<InternalReference> participants;
```

An overarching interaction does not need to accumulate all participants associated with other overlapping or constituent interactions.

For example:

| HealthcareInteraction | Participants |
|---|---|
| Inpatient care | Patient and Ward. |
| Nursing visit | Patient and PractitionerRole. |
| Dialysis | Patient, HealthcareService and applicable PractitionerRole. |
| Specialist consultation | Patient and specialist PractitionerRole. |

The model should exploit the granularity of HealthcareInteraction rather than introduce unnecessary relationship structures to compensate for insufficient granularity.

A separate HealthcareParticipation relationship is not established by this candidate.

The preservation of explicitly qualified participant roles and periods remains a detailed correspondence consideration.

### 10.2 Location

HealthcareInteraction references its relevant delivery locations.

```java
List<InternalReference> locations;
```

The location of healthcare delivery is distinct from the allocation of a location or resource to a Patient.

For example, changing a Patient's bed during an inpatient stay does not necessarily establish a new inpatient HealthcareInteraction.

Temporally qualified location or resource allocations may be represented through independently identifiable relationships.

Those allocation semantics are not incorporated into the HealthcareInteraction location reference itself.

### 10.3 Responsibility

Participation does not inherently confer responsibility.

Specific responsibilities are represented through the existing Assignment construct.

```java
List<InternalReference> responsibilities;
```

For example, during a dialysis interaction:

- The Patient receives healthcare.
- A Registered Nurse undertakes treatment.
- A Nephrologist may hold clinical responsibility.
- A HealthcareService may hold service delivery responsibility.
- A funding organisation may pay for treatment.

The Assignment establishes the nature of the responsibility rather than merely identifying the responsible party.

The detailed responsibility vocabulary remains subject to subsequent modelling.

### 10.4 Funding

Funding parties identify the parties responsible for financing the interaction.

```java
List<InternalReference> fundingParties;
```

Funding responsibility does not inherently confer clinical responsibility or authority over healthcare decisions.

## 11. Appointments, Resources and Initiating Information

### 11.1 Appointments

Appointments represent planned healthcare arrangements associated with an interaction.

```java
List<InternalReference> appointments;
```

An Appointment may exist without a realised HealthcareInteraction.

A HealthcareInteraction may occur without an associated Appointment.

Appointments and HealthcareInteractions retain independent identities and lifecycles.

### 11.2 Resources

HealthcareInteraction may reference associated resources.

```java
List<InternalReference> resources;
```

Examples include:

- Beds.
- Medical devices.
- Diagnostic equipment.
- Treatment stations.
- Consumables.

Referencing a resource does not inherently establish:

- Exclusive allocation.
- Actual utilisation.
- Consumption.
- Availability.
- Ownership.

These are independently meaningful information concerns.

### 11.3 Initiating Information

The basedOn attribute references the information associated with initiating the HealthcareInteraction.

```java
List<InternalReference> basedOn;
```

The following concepts remain distinct:

| Concept | Question answered |
|---|---|
| purposes | Why is the interaction undertaken? |
| appointments | What arrangements were made for the interaction? |
| basedOn | What request, plan or undertaking initiated the interaction? |

Potential reference targets include requests, Care Plans and existing HCIM Task-related Elements.

The permissible reference types remain subject to the CarePlan modelling activity and assessment of existing ActionableTask and FulfillmentTask semantics.

The basedOn concept may have broader applicability across HCIM.

No separate general-purpose initiating relationship is established by this Design Note.

## 12. Interaction Requirements and Subject Disposition

### 12.1 Interaction Requirements

A HealthcareInteraction may have requirements that apply specifically to that interaction.

```java
ElementDigest interactionRequirements;
```

These are distinct from the Patient's general healthcare preferences or communication requirements.

Illustrative examples include:

- Fasting requirements.
- Accessibility arrangements.
- Dietary requirements.
- Interpreter arrangements.
- Special assistance.
- Other interaction-specific arrangements.

This provides an extensible representation without requiring dedicated attributes for every possible interaction requirement.

The requirements may reference applicable independently maintained Patient information where appropriate.

### 12.2 Subject Disposition

The subjectDisposition describes the circumstances of the subject within the particular HealthcareInteraction.

```java
ElementDigest subjectDisposition;
```

Illustrative examples include:

| HealthcareInteraction | Subject disposition |
|---|---|
| Outpatient consultation | Arrived and awaiting consultation. |
| MRI | Awaiting investigation. |
| Inpatient care | Admitted. |
| Dialysis | Receiving treatment. |

Subject disposition is distinct from the lifecycle status of the HealthcareInteraction.

It provides information that may contribute to the derivation of EncounterDisposition and PatientDisposition.

### 12.3 ElementDigest Information Sets

Three complementary ElementDigest attributes are established within HealthcareInteraction.

| Attribute | Semantic purpose |
|---|---|
| sessionDetail | Information specific to the interaction type. |
| subjectDisposition | Circumstances of the subject within the interaction. |
| interactionRequirements | Requirements and arrangements applicable to the interaction. |

Each uses the established ElementDigestEntry semantics of governed qualifiers, structures, serialised values and explicit ordering.

These attributes must not become substitutes for independently governed information Elements where references are more appropriate.

## 13. Clinical Information Associations

### 13.1 Purpose, Reason and Diagnosis

The following concepts remain distinct:

| Concept | Example |
|---|---|
| Purpose | Undertake diagnostic imaging. |
| Reason | Investigate suspected spinal injury. |
| Diagnosis | Lumbar vertebral fracture. |

Purpose identifies the objective of undertaking the HealthcareInteraction.

Reason and diagnosis identify clinically significant information associated with the interaction.

HealthcareInteraction does not assume responsibility for managing or interpreting clinical information.

### 13.2 ClinicalInformationReference

Associated clinical information is represented through qualified references.

```java
public class ClinicalInformationReference {

    Topic associationType;
    InternalReference information;
}
```

HealthcareInteraction contains:

```java
List<ClinicalInformationReference> clinicalInformation;
```

The associationType identifies the nature of the clinical information association.

Illustrative association types include:

- Reason for interaction.
- Admission diagnosis.
- Discharge diagnosis.
- Other associated clinical information.

The referenced clinical information remains independently governed.

### 13.3 Clinical Services Boundary

Detailed clinical information modelling belongs within the appropriate Clinical Services domain.

HCIM must be capable of representing and exchanging associations with clinical information without assuming responsibility for:

- Establishing diagnoses.
- Clinical decision-making.
- Determining treatment.
- Clinical interpretation.
- Managing clinical outcomes.

The detailed clinical information reference targets remain subject to subsequent modelling.

FHIR permits coded clinical reasons as well as references to clinical information. Preservation of coded-only information requires explicit consideration during detailed correspondence assessment.

### 13.4 Outcomes

Dedicated intended and actual outcome attributes are not established within HealthcareInteraction by this candidate.

The occurrence or completion of a HealthcareInteraction is distinct from fulfilment of a clinical objective.

For example:

- A ServiceRequest may identify the requested investigation.
- HealthcareInteraction records the investigation activity.
- A DiagnosticReport represents the associated findings.
- A Care Plan may express the intended healthcare outcome.

The detailed representation of intended and actual outcomes is deferred until analysis of CarePlan and the existing Task model.

## 14. Financial Information

### 14.1 Funding and Accounts

The party responsible for funding a HealthcareInteraction is distinct from the account against which associated charges are recorded.

HealthcareInteraction therefore retains:

```java
List<InternalReference> fundingParties;
List<InternalReference> accounts;
```

An interaction may have multiple funding parties and associated financial accounts.

The Account reference identifies independently managed financial information.

### 14.2 Financial Services Boundary

The detailed Account model is deferred to the appropriate financial information domain.

HCIM represents associations with financial information without assuming responsibility for:

- Billing.
- Financial reconciliation.
- Claims processing.
- Payment processing.
- Financial account management.

## 15. Admission and Discharge

Admission and discharge are HealthcareInteractions in their own right.

They do not require a dedicated Admission datatype.

For example:

```text
Encounter — Hospital Admission
    |
    +-- HealthcareInteraction — Admission
    +-- HealthcareInteraction — Inpatient Care
    +-- HealthcareInteraction — Dialysis
    +-- HealthcareInteraction — MRI
    +-- HealthcareInteraction — Discharge
```

Admission and discharge may each have their own:

- Identity.
- Temporal scope.
- Participants.
- Locations.
- Responsibilities.
- Requirements.
- Session-specific information.

Admission-related information may include origin, admission source, pre-admission identifiers and readmission classification.

Discharge-related information may include destination and discharge disposition.

These concepts may be represented through applicable sessionDetail entries.

The FHIR admission backbone also contains information applicable to the overall inpatient stay. Detailed correspondence must preserve that broader scope where information does not belong exclusively to the admission or discharge interaction.

## 16. Episode Association

Encounter may be associated with one or more Episodes.

```java
List<InternalReference> episodes;
```

An Episode may encompass multiple Encounters without itself being an Encounter.

The detailed HCIM Episode model is deferred.

Episode association must not be conflated with recursive Encounter composition.

This establishes Episode as an explicit model dependency without prematurely defining its class structure or lifecycle semantics.

## 17. EncounterDisposition

### 17.1 Semantics

EncounterDisposition provides a derived, structured summary of healthcare circumstances within the scope of a particular Encounter.

It is distinct from Encounter lifecycle status.

It provides additional informational value beyond aggregation of references to constituent HealthcareInteractions.

The representation follows the architectural approach established for PatientDisposition.

### 17.2 Candidate Class

```java
public class EncounterDisposition extends ElementDigest {

    Instant assessedAt;
}
```

The proposed specialisation is subject to verification of the existing ElementDigest implementation.

### 17.3 Current Disposition

The currentDisposition summarises the current circumstances of the Encounter.

For example:

- Admitted to Ward 3.
- Dialysis completed.
- MRI outstanding.
- Specialist review pending.

The currentDisposition is derived from relevant constituent HealthcareInteractions, Encounters and associated information.

### 17.4 Intended Disposition

The intendedDisposition summarises the intended circumstances of the Encounter.

For example:

- MRI completed.
- Specialist review undertaken.
- Discharged home.

The intendedDisposition is derived from recorded healthcare intent, including the applicable Encounter Plan and associated information.

It does not represent a clinical decision generated by HCIM.

### 17.5 Architectural Characteristics

EncounterDisposition is:

- Derived.
- Summarised.
- Multidimensional.
- Temporally qualified.
- Extensible through governed concepts.
- Machine-interpretable.
- Suitable for human presentation.

The underlying Elements remain authoritative for the information from which EncounterDisposition is derived.

Derivation, refresh and persistence mechanisms remain subject to subsequent design.

## 18. Relationship to Patient

EncounterDisposition and PatientDisposition provide summaries at different scopes.

| Aspect | Patient | Encounter |
|---|---|---|
| Constituent information | HealthcareContexts and associated information. | HealthcareInteractions and constituent Encounters. |
| Current disposition | Overall healthcare circumstances. | Circumstances within the Encounter. |
| Intended disposition | Intended overall healthcare circumstances. | Intended circumstances within the Encounter. |
| Lifecycle status | No independent overarching status established. | Independently maintained. |
| Coordination | Across healthcare contexts. | Encounter Manager, Contact and Plan. |

HealthcareInteraction subjectDisposition may contribute to EncounterDisposition.

EncounterDisposition and related healthcare information may contribute to PatientDisposition.

The respective summaries must not become competing authoritative representations of their constituent information.

## 19. FHIR R5 Encounter Correspondence

The following table records the candidate semantic disposition of the 28 FHIR R5 Encounter-specific attributes.

It is not a completed or validated transformation specification.

| FHIR attribute | Candidate HCIM representation |
|---|---|
| identifier | Inherited Element identity and identifier information. |
| status | EncounterStatus and HealthcareInteractionStatus, according to scope. |
| class | HealthcareInteraction interactionType and applicable classification information. |
| priority | HealthcareInteraction priority; overarching scope requires validation. |
| type | HealthcareInteraction interactionType. |
| serviceType | HealthcareContext and associated HealthcareService information. |
| subject | Encounter patient reference; Group and absent-subject semantics require resolution. |
| subjectStatus | HealthcareInteraction subjectDisposition and applicable EncounterDisposition. |
| episodeOfCare | Encounter episodes. |
| basedOn | HealthcareInteraction basedOn. |
| careTeam | HealthcareInteraction participants and applicable relationships. |
| partOf | Recursive Encounter composition. |
| serviceProvider | HealthcareContext provider and applicable responsibility information. |
| participant | HealthcareInteraction participants and applicable responsibility or relationship information. |
| appointment | HealthcareInteraction appointments. |
| virtualService | InteractionType and sessionDetail. |
| actualPeriod | HealthcareInteraction actualPeriod and derived Encounter temporal information. |
| plannedStartDate | HealthcareInteraction intendedPeriod. |
| plannedEndDate | HealthcareInteraction intendedPeriod. |
| length | Derived temporal characteristics, with explicit source values preserved where necessary. |
| reason | ClinicalInformationReference and applicable purpose information. |
| diagnosis | ClinicalInformationReference. |
| account | HealthcareInteraction accounts. |
| dietPreference | InteractionRequirements and applicable Patient preferences. |
| specialArrangement | InteractionRequirements. |
| specialCourtesy | InteractionRequirements. |
| admission | Admission, inpatient and discharge HealthcareInteractions with applicable sessionDetail. |
| location | HealthcareInteraction locations and qualified location allocation relationships. |

### 19.1 Composition and Granularity

A FHIR Encounter may correspond to:

- An HCIM Encounter.
- An HCIM HealthcareInteraction.
- A composition involving multiple HCIM Elements.

The internal HCIM structure is deliberately not constrained to the granularity of the external FHIR resource.

The precise transformation and resource identity semantics must be established before claiming lossless correspondence.

### 19.2 Nested Information

Detailed correspondence must address the complete structure of the FHIR Encounter attributes, including:

- Participant type and period.
- Qualified reasons.
- Qualified diagnoses.
- Admission and discharge information.
- Location status, form and period.
- Virtual service details.
- Multiple classifications and interaction types.

Conceptual coverage does not establish that all valid combinations of these attributes can already be faithfully represented by the candidate class structures.

### 19.3 EncounterHistory

FHIR R5 provides EncounterHistory as a separate resource for representing historical Encounter circumstances.

Correspondence with EncounterHistory requires subsequent assessment.

The HCIM design must distinguish historical healthcare circumstances from information-record version history.

### 19.4 Coverage Assessment

A conceptual representation has been identified for the substantive FHIR R5 Encounter attributes.

Full correspondence remains subject to verification of:

- Resource identity.
- Cardinalities.
- Optionality.
- Nested datatypes.
- Terminology semantics.
- Temporal semantics.
- Qualified relationships.
- Inherited Resource and DomainResource attributes.
- Valid FHIR references.
- Round-trip transformations.

## 20. Relationship to Digital Twin Architecture

Encounter and HealthcareInteraction belong to HCIM and remain canonical information representations.

Their information may contribute to Context Load within the Digital Twin Framework.

However, they do not incorporate operational processing intelligence.

| Concept | Responsibility |
|---|---|
| Encounter | Composite representation of related healthcare interactions. |
| HealthcareInteraction | Representation of an individual healthcare interaction. |
| EncounterDisposition | Derived summary of Encounter circumstances. |
| Participant | Context-loaded operational Actor. |
| ParticipantState | Operational state available to Behaviour. |
| ActionDefinition | Operational Action contract. |
| ActionBody | Processing logic. |
| Behaviour | Governed processing execution. |

HCIM must not incorporate:

- Action execution.
- Workflow orchestration.
- Operational lifecycle management.
- Clinical decision-making.
- Workforce allocation logic.
- Communication routing.
- Financial processing.
- Authorisation decision logic.

HCIM has no dependency upon the Digital Twin Participant model.

## 21. Outstanding Design Matters

The following matters remain explicitly unresolved.

| Matter | Required activity |
|---|---|
| EncounterStatus | Establish lifecycle vocabulary and semantics. |
| HealthcareInteractionStatus | Establish interaction lifecycle vocabulary and semantics. |
| Recursive composition | Establish acyclic containment and reference consistency requirements. |
| Patient reference | Resolve Group and optional subject correspondence. |
| InteractionType | Establish governed interaction vocabulary. |
| DeliveryMode | Refine distinction from InteractionType. |
| Priority | Establish vocabulary and composite Encounter priority semantics. |
| SessionDetail | Establish interaction-specific information definitions through Calliope. |
| SubjectDisposition | Establish applicable information concepts and structures. |
| InteractionRequirements | Establish governed requirement and arrangement concepts. |
| Temporal periods | Verify EffectivePeriod semantics and open-ended period handling. |
| Intended period revisions | Establish preservation of original and revised intended periods. |
| Encounter duration | Establish derivation and preservation of externally supplied duration. |
| EncounterManager | Establish permitted reference targets and coordination semantics. |
| EncounterContact | Refine communication arrangements and endpoint representation. |
| EncounterPlan | Resolve reference target through CarePlan analysis. |
| Episode | Establish first-class Episode model. |
| Appointments | Refine associated Appointment semantics. |
| BasedOn | Determine permitted reference types and applicability of existing Task constructs. |
| Resources | Establish correspondence with independently managed resource allocations. |
| Responsibilities | Refine Assignment applicability and vocabulary. |
| ClinicalInformationReference | Establish reference targets and association vocabulary. |
| Coded clinical information | Preserve coded-only reasons and other applicable source information. |
| Accounts | Capture financial information model dependency. |
| Outcomes | Revisit during CarePlan and Task analysis. |
| EncounterDisposition | Establish derivation, refresh and temporal validity semantics. |
| ElementDigest specialisation | Verify compatibility with accepted Increment 3A implementation. |
| Reference consistency | Establish consistency across Patient, HealthcareContext, HealthcareInteraction and Encounter. |
| FHIR EncounterHistory | Establish historical information correspondence. |
| FHIR projection | Establish identity and granularity correspondence. |
| FHIR round-trip validation | Complete detailed lossless correspondence assessment. |

These matters are not implicitly resolved through agreement to the candidate conceptual model.

## 22. Design Conclusion

Encounter is established as a genuine CompositeBusinessElement.

HealthcareInteraction is established as a BusinessInteraction representing an individual, continuously scoped healthcare activity.

The design deliberately separates:

1. **Healthcare collaboration** — HealthcareContext.
2. **Individual healthcare activity** — HealthcareInteraction.
3. **Composite healthcare activity** — Encounter.
4. **Broader healthcare association** — Episode.
5. **Intended healthcare arrangements** — Encounter Plan.
6. **Summarised healthcare circumstances** — EncounterDisposition.

Encounter provides additional informational value through:

- Recursive composition.
- Independent lifecycle representation.
- Overarching coordination.
- Independent communication arrangements.
- Association with healthcare planning.
- Current disposition.
- Intended disposition.

The candidate accommodates multiple concurrent healthcare interactions without introducing unnecessary temporal or contextual complexity into each interaction.

It maintains the separation between canonical information representation, clinical functional responsibility and Digital Twin operational intelligence.

The design provides the foundation for subsequent HCIM Increment 3B modelling and implementation assessment, and establishes several explicit requirements for the forthcoming CarePlan analysis.
