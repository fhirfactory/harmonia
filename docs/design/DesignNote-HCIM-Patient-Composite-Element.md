
# HCIM Increment 3B — Patient Composite Element

**Date:** 15 December 2026  
**Status:** Solution Architect agreed candidate design  
**Classification:** Design Note  
**Implementation status:** Not authorised

## 1. Purpose

Capture the architectural and semantic design of the HCIM Patient Composite Element and its associated supporting Elements and datatypes.

The design has been informed by analysis of FHIR R5 Patient semantics, the HCIM ArchiMate-aligned Element hierarchy and the architectural separation between canonical information representation and Digital Twin operational behaviour.

## 2. Architectural Principles

The following principles underpin the candidate design:

- HCIM is a canonical information model, not an operational processing model.
- Patient does not incorporate Digital Twin processing logic, Actions or operational State.
- Person retains an independent identity.
- Healthcare collaborations have independently identifiable lifecycles.
- Composite Elements may provide additional informational value through the summarisation of their constituent information.
- Independently governed Elements are referenced rather than duplicated.
- FHIR correspondence is an important requirement but does not dictate the internal HCIM class structure.
- Representational scope does not imply functional responsibility for the associated clinical services.

## 3. Patient Semantics

Patient represents the composite manifestation of a Person as a recipient of healthcare across multiple providers, services and periods of time.

Patient is not:

- An alternative representation of Person.
- A provider-specific patient registration.
- A particular healthcare interaction.
- A Digital Twin Participant.
- An operational processing engine.

Patient specialises CompositeBusinessElement.

The individual provider-specific manifestations of a Patient are represented through HealthcareContext Elements.

An explicit PatientRole or Assignment is not required to establish the association between Person and their healthcare provider. This association is expressed directly through HealthcareContext.

## 4. Patient Candidate Class

```java
public class Patient extends CompositeBusinessElement {

    InternalReference person;

    List<InternalReference> healthcareContexts;
    List<InternalReference> relatedPersons;

    List<CommunicationRequirement> communicationRequirements;
    List<HealthcarePreference> healthcarePreferences;

    List<InternalReference> healthcareDirectives;
    List<InternalReference> consents;

    PatientDisposition currentDisposition;
    PatientDisposition intendedDisposition;
}
```

### 4.1 Attribute Semantics

| Attribute | Semantic purpose |
|---|---|
| person | Reference to the underlying Person. |
| healthcareContexts | References to independently identifiable healthcare collaborations. |
| relatedPersons | References to individuals associated with the Patient in a healthcare capacity. |
| communicationRequirements | Healthcare-specific communication requirements and preferences. |
| healthcarePreferences | General preferences applicable to receiving healthcare. |
| healthcareDirectives | References to applicable healthcare directives. |
| consents | References to independently governed Consent Elements. |
| currentDisposition | Summarised representation of current healthcare circumstances. |
| intendedDisposition | Summarised representation of intended healthcare circumstances. |

The Patient composite does not establish ownership over the independently governed Elements that it references.

## 5. HealthcareContext

### 5.1 Semantics

HealthcareContext represents an established collaboration between a Person and a healthcare provider within the context of healthcare service provision.

HealthcareContext specialises BusinessCollaboration.

A HealthcareContext:

- Has its own identity.
- May exist independently of individual Encounters.
- May persist across multiple healthcare interactions.
- May encompass multiple healthcare purposes.
- Has its own temporal scope and lifecycle status.
- May have associated responsibilities.
- Contains identifiers applicable to the particular manifestation of the Patient.

HealthcareContext replaces the earlier candidate concept of PatientManifestation.

### 5.2 Candidate Class

```java
public class HealthcareContext extends BusinessCollaboration {

    InternalReference person;
    InternalReference provider;
    InternalReference service;

    List<Identifier> identifiers;

    List<CodeableConcept> purposes;

    List<InternalReference> responsibilities;

    HealthcareContextStatus status;
    EffectiveDateTime temporalScope;
}
```

### 5.3 Attribute Semantics

| Attribute | Semantic purpose |
|---|---|
| person | Person participating in the healthcare collaboration. |
| provider | Provider participating in the collaboration. |
| service | HealthcareService within which the collaboration exists. |
| identifiers | Identifiers applicable to this healthcare manifestation, including provider-specific patient identifiers. |
| purposes | One or more purposes of the healthcare collaboration. |
| responsibilities | References to Assignment Elements expressing designated responsibilities. |
| status | Current lifecycle status of the collaboration. |
| temporalScope | Effective temporal scope of the collaboration. |

The identity of a HealthcareContext is independent of its purposes.

Changes to the purposes of an established collaboration do not inherently require creation of another HealthcareContext.

### 5.4 Responsibilities

The HealthcareContext establishes the collaboration.

An Assignment establishes a particular responsibility within that collaboration.

For example, a Patient may have multiple HealthcareContexts involving general practitioners, with an Assignment designating a particular practitioner as their primary healthcare provider.

This removes the requirement for a dedicated generalPractitioner attribute within Patient.

### 5.5 Relationship to Encounter

HealthcareContext represents a structural collaboration.

Encounter represents an interaction occurring within a healthcare collaboration.

The following candidate distinction is established:

```java
public class HealthcareContext extends BusinessCollaboration {
    // Collaboration information
}
```

```java
public class Encounter extends BusinessInteraction {

    InternalReference healthcareContext;

    // Encounter-specific information
}
```

The collaboration persists; individual interactions occur within it.

The detailed Encounter model remains subject to subsequent analysis.

## 6. RelatedPerson

### 6.1 Semantics

RelatedPerson represents the capacity in which a Person is associated with a Patient in relation to healthcare.

RelatedPerson specialises BusinessRole.

The following concepts remain distinct:

- The underlying Person.
- Their relationship to the Patient.
- Any responsibilities formally assigned to that individual.
- Any designation of that individual as a nominated contact.

Being related to a Patient does not inherently confer authority to make healthcare decisions or access healthcare information.

### 6.2 Candidate Class

```java
public class RelatedPerson extends BusinessRole {

    InternalReference person;
    InternalReference patient;

    Optional<InternalReference> healthcareContext;

    List<Topic> relationships;

    EffectiveDateTime temporalScope;
}
```

Where healthcareContext is absent, the relationship applies at the Patient level.

Where healthcareContext is present, the relationship is scoped to the identified healthcare collaboration.

Multiple relationship semantics may apply to the same RelatedPerson.

Specific allocated responsibilities may be represented through existing Assignment Elements.

### 6.3 Contact Designation

Contact designation is semantically distinct from RelatedPerson.

A RelatedPerson is not necessarily a nominated contact, and a nominated contact may be an Organisation rather than a Person.

The detailed representation of ContactDesignation remains outstanding.

## 7. CommunicationRequirement

### 7.1 Semantics

CommunicationRequirement represents a preference or requirement concerning communication.

The datatype is reusable across Person, Patient and HealthcareContext.

| Scope | Meaning |
|---|---|
| Person | General communication capabilities and preferences. |
| Patient | Communication requirements when receiving healthcare. |
| HealthcareContext | Communication requirements specific to a healthcare collaboration. |

Communication preferences and requirements must be distinguishable.

### 7.2 Candidate Datatype

```java
public class CommunicationRequirement {

    CodeableConcept language;
    CodeableConcept communicationMethod;

    CommunicationRequirementLevel requirementLevel;

    boolean interpreterRequired;

    String additionalInstructions;
}
```

```java
public enum CommunicationRequirementLevel {

    ACCEPTABLE,
    PREFERRED,
    REQUIRED
}
```

The candidate supports requirements extending beyond language selection, including alternative communication methods and interpreter requirements.

## 8. HealthcarePreference

### 8.1 Semantics

HealthcarePreference represents a preference applicable to receiving healthcare.

Examples include:

- Preferred healthcare providers.
- Preferred care locations.
- Practitioner gender preferences.
- Cultural considerations.
- Preferences regarding family involvement.

HealthcarePreference does not represent a clinical directive, Consent or authorisation decision.

### 8.2 Candidate Datatype

```java
public class HealthcarePreference extends ElementDigestEntry {

    PreferenceLevel preferenceLevel;
    EffectiveDateTime temporalScope;
}
```

The inherited ElementDigestEntry attributes provide:

| Attribute | Meaning |
|---|---|
| sequence | Explicit ordering semantics. |
| qualifier | Governed concept identifying the preference. |
| structure | Governed datatype or information structure. |
| value | Serialised preference value. |

This allows additional healthcare preference concepts to be introduced without expanding the Patient class.

HealthcarePreference may be reused at both Patient and HealthcareContext levels.

The proposed specialisation is subject to verification of the existing ElementDigestEntry implementation.

PreferenceLevel remains to be defined.

## 9. Consent

Consent is identified as a required first-class HCIM Element.

Its applicability extends beyond healthcare to information sharing, privacy, disclosure and other domains.

An investigation is required to establish whether a suitable Consent representation already exists within HCIM or the Harmonia security model.

Where an existing representation is suitable, it should be reused or appropriately extended rather than establishing a competing model.

Patient references applicable Consent Elements.

### 9.1 Themis Boundary

Consent is information that may contribute to an authorisation determination.

Consent is not itself a Themis authorisation decision.

Themis retains authority for authorisation decisions within Harmonia.

The detailed Consent model is deferred to a dedicated modelling activity.

## 10. Healthcare Directives

Healthcare directives represent independently governed information that may apply to a Patient across multiple HealthcareContexts.

The detailed clinical semantics belong within the Clinical Services domain.

Patient provides references to applicable directives without assuming responsibility for their creation, clinical interpretation or management.

HCIM must be capable of representing, preserving and exchanging such information without requiring Harmonia to provide the associated clinical functionality.

The detailed HealthcareDirective model is deferred.

## 11. PatientDisposition

### 11.1 Semantics

PatientDisposition provides a derived, structured summary of the healthcare circumstances of a Patient.

It is distinct from lifecycle status.

Patient does not require an independently maintained overarching lifecycle status merely because its associated HealthcareContexts have lifecycle statuses.

PatientDisposition captures clinically and operationally meaningful information derived from associated HealthcareContexts and their related information.

For example:

> Inpatient — receiving dialysis, awaiting MRI.

This disposition represents multiple concurrent circumstances.

| Dimension | Disposition |
|---|---|
| Care setting | Inpatient |
| Treatment | Receiving dialysis |
| Pending investigation | Awaiting MRI |

These dimensions are not necessarily mutually exclusive.

The disposition is a summary rather than a replication of the constituent information.

### 11.2 Candidate Class

```java
public class PatientDisposition extends ElementDigest {

    Instant assessedAt;
}
```

Each ElementDigestEntry represents a meaningful aspect of the Patient's disposition using governed information concepts and structures.

The proposed specialisation is subject to verification of the existing ElementDigest implementation.

### 11.3 Current Disposition

The currentDisposition summarises the Patient's current healthcare circumstances.

It is derived from the associated HealthcareContexts and relevant information concerning their current circumstances.

### 11.4 Intended Disposition

The intendedDisposition summarises the Patient's intended healthcare circumstances.

It is derived from relevant HealthcareContexts, CarePlans and associated information expressing intended outcomes.

For example:

| Disposition | Summary |
|---|---|
| Current | Inpatient, receiving dialysis, awaiting MRI. |
| Intended | Discharged home, receiving community nursing support, continuing outpatient dialysis. |

The intended disposition represents recorded healthcare intent rather than a clinical decision generated by HCIM.

### 11.5 Architectural Characteristics

PatientDisposition is:

- Derived.
- Summarised.
- Multidimensional.
- Temporally qualified.
- Extensible through governed vocabulary.
- Machine-interpretable.
- Suitable for human presentation.

The underlying Elements remain authoritative for the information from which the disposition is derived.

The derivation, refresh and persistence mechanisms remain subject to subsequent design.

## 12. FHIR R5 Patient Correspondence

The following table records the candidate semantic disposition of the Patient-specific FHIR R5 attributes.

It is not a completed or validated transformation specification.

| FHIR attribute | Candidate HCIM representation |
|---|---|
| identifier | Person, Patient or HealthcareContext, according to identifier semantics. |
| active | HealthcareContext lifecycle status, subject to projection semantics. |
| name | Person. |
| telecom | Person or context-specific contact information. |
| gender | Person. |
| birthDate | Person. |
| deceased[x] | Person. |
| address | Person or context-specific information where applicable. |
| maritalStatus | Person. |
| multipleBirth[x] | Person. |
| photo | Person. |
| contact | RelatedPerson and ContactDesignation. |
| communication | CommunicationRequirement. |
| generalPractitioner | HealthcareContext and designated responsibilities. |
| managingOrganization | Information custodianship; distinct from healthcare provider. |
| link | Patient manifestation association and record reconciliation semantics. |

The Patient composite provides a mechanism for associating multiple provider-specific patient manifestations.

However, identity reconciliation, record replacement and uncertain identity correspondence remain separate concerns. The composite structure does not automatically resolve all FHIR Patient.link semantics.

A complete FHIR correspondence assessment must establish preservation of all valid FHIR R5 Patient information, including inherited attributes and nested structures.

## 13. Relationship to Digital Twin Architecture

The Patient Composite Element belongs to HCIM.

The operational representation of a Patient within a Digital Twin belongs to the separate Digital Twin Participant model family within Calliope.

The distinction is:

| Concept | Responsibility |
|---|---|
| Patient | Composite canonical information representation. |
| PatientDisposition | Derived summary of healthcare circumstances. |
| Participant | Context-loaded operational Actor. |
| ParticipantState | Operational state available to Behaviour. |
| ActionDefinition | Operational Action contract. |
| ActionBody | Processing logic. |
| Behaviour | Governed processing execution. |

PatientDisposition must not become an alternative ParticipantState or operational processing mechanism.

HCIM has no dependency upon the Digital Twin Participant model.

## 14. Outstanding Design Matters

The following matters remain explicitly unresolved:

| Matter | Required activity |
|---|---|
| HealthcareContextStatus | Define lifecycle vocabulary and semantics. |
| HealthcareContext cardinalities | Establish mandatory and optional provider and service relationships. |
| Provider reference | Establish permitted provider Element types. |
| RelatedPerson relationship vocabulary | Establish governed relationship concepts. |
| ContactDesignation | Establish an appropriate reusable representation. |
| CommunicationRequirement | Refine cardinalities, optionality and vocabulary. |
| PreferenceLevel | Define applicable preference semantics. |
| ElementDigestEntry specialisation | Verify compatibility with the accepted Increment 3A implementation. |
| ElementDigest specialisation | Verify compatibility with the accepted Increment 3A implementation. |
| Consent | Investigate existing model and undertake dedicated modelling. |
| HealthcareDirective | Capture Clinical Services model dependency. |
| PatientDisposition | Establish derivation, temporal validity and refresh semantics. |
| Reference consistency | Establish consistency requirements between Patient, Person and referenced HealthcareContexts and RelatedPersons. |
| Identity reconciliation | Preserve uncertain, replaced and superseded patient manifestation semantics. |
| FHIR correspondence | Complete attribute-level and nested-structure mapping and round-trip validation. |
| Information custodianship | Establish correspondence with FHIR managingOrganization. |

These matters are not implicitly resolved through agreement to the candidate class structures.

## 15. Design Conclusion

Patient is established as a genuine CompositeBusinessElement.

It provides a coherent representation of a Person's healthcare participation across multiple independently identifiable healthcare collaborations.

Its informational value extends beyond the aggregation of references through the representation of:

- Healthcare-specific relationships.
- Communication requirements.
- Healthcare preferences.
- Applicable directives and consents.
- Current healthcare disposition.
- Intended healthcare disposition.

The design maintains the separation between canonical information representation, clinical functional responsibility and Digital Twin operational intelligence.

This candidate provides the foundation for subsequent HCIM Increment 3B modelling and implementation assessment.