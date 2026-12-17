
# HCIM Increment 3B — PractitionerRole

**Date:** 15 December 2026  
**Status:** Solution Architect agreed candidate design  
**Classification:** Design Note  
**Implementation status:** Not authorised

## 1. Purpose

Capture the architectural and semantic design of the HCIM PractitionerRole Element and its associated supporting Elements, relationships and datatypes.

The design has been informed by:

- Analysis of FHIR R5 PractitionerRole semantics.
- The HCIM ArchiMate-aligned Element hierarchy.
- The architectural separation between canonical information representation and operational behaviour.
- Workforce allocation and coordination requirements.
- Organisational role-based communication.
- Themis authorisation considerations.
- The requirement for enduring, independently referenceable organisational roles.

The design deliberately separates the identity of an organisational role from its fulfilment arrangements and contextual relationships.

## 2. Architectural Principles

The following principles underpin the candidate design:

- An organisational role has an identity independent of the individuals fulfilling it.
- An organisational role may exist without being currently fulfilled.
- Multiple Practitioners may concurrently fulfil a single organisational role.
- An archetype defines the characteristics of a role independently of its organisational realisation.
- Temporal and contextual relationships must not determine the identity of the organisational role.
- Workforce availability, requirements and allocations are separate information concerns.
- Communication endpoints associated with organisational roles are independent of those associated with individual Practitioners.
- FHIR correspondence is required but does not dictate the internal HCIM class structure.
- HCIM represents information rather than implementing workforce management, communication routing or authorisation processing.

## 3. Conceptual Model

The candidate establishes the following distinct concepts.

| Concept | Classification | Semantic purpose |
|---|---|---|
| Practitioner | BusinessActor | Represents the individual healthcare professional. |
| PractitionerPosition | DataObject | Defines the static archetype of an organisational practitioner role. |
| PractitionerRole | BusinessRole | Represents a durable, independently referenceable organisational role. |
| Fulfiller | Supporting datatype | Describes who fulfils a PractitionerRole, how and when. |
| PractitionerRoleContext | Relationship | Associates a PractitionerRole with another Element within a qualified temporal and contextual scope. |
| Roster | BusinessObject | Represents workforce requirements, availability and allocations. |

The distinction between PractitionerPosition, PractitionerRole, Fulfiller and PractitionerRoleContext is fundamental to the design.

## 4. PractitionerPosition

### 4.1 Semantics

PractitionerPosition represents the static archetype of a practitioner role.

Examples include:

- Registered Nurse.
- Nurse Unit Manager.
- Ward Clerk.
- Consultant Cardiologist.
- Specialist Medical Officer.
- Physiotherapist.
- Clinical Pharmacist.

PractitionerPosition specialises DataObject.

It does not represent a particular Practitioner, an allocated workforce resource or a particular manifestation of an organisational role.

Multiple PractitionerRole instances may reference the same PractitionerPosition.

For example, an Emergency Department may establish twenty independently identifiable Registered Nurse PractitionerRoles, all referencing the same PractitionerPosition archetype.

### 4.2 Candidate Class

```java
public class PractitionerPosition extends DataObject {

    CodeableConcept title;

    List<CodeableConcept> specialties;

    ElementDigest characteristics;

    List<ExtendedContactDetail> contact;
    List<CommunicationRequirement> communication;
    List<InternalReference> endpoints;
}
```

### 4.3 Attribute Semantics

| Attribute | Semantic purpose |
|---|---|
| title | Governed designation of the PractitionerPosition. |
| specialties | Specialties associated with the archetype. |
| characteristics | Extensible representation of archetype characteristics. |
| contact | Contact arrangements defined for the position. |
| communication | Communication characteristics and requirements of the position. |
| endpoints | Endpoint definitions associated with the position. |

The precise distinction between archetype-level communication definitions and concrete organisational endpoint bindings requires further refinement.

Actual telephone numbers, collaboration Rooms and other uniquely addressable endpoints must be capable of being associated with individual organisational role realisations without requiring duplication of the archetype.

## 5. PractitionerRole

### 5.1 Semantics

PractitionerRole represents an established organisational role.

PractitionerRole specialises BusinessRole.

PractitionerRole is independently identifiable and referenceable irrespective of:

- Its current Fulfiller or Fulfillers.
- Whether it is currently fulfilled.
- Its current roster allocations.
- Its membership of particular CareTeams.
- Its relationships with HealthcareServices.
- Its applicable security associations.

PractitionerRole is not merely a temporal association between a Practitioner, Organisation, Location and HealthcareService.

Those relationships must not be conflated with the identity of the role itself.

### 5.2 Candidate Class

```java
public class PractitionerRole extends BusinessRole {

    InternalReference practitionerPosition;

    InternalReference manager;
    InternalReference owner;

    List<InternalReference> services;

    List<Fulfiller> fulfillerMap;

    ElementDigest characteristics;
}
```

### 5.3 Attribute Semantics

| Attribute | Semantic purpose |
|---|---|
| practitionerPosition | Reference to the applicable PractitionerPosition archetype. |
| manager | Reference to the Element responsible for managing the role. |
| owner | Reference to the Element having organisational ownership of the role. |
| services | References to associated HealthcareServices. |
| fulfillerMap | Temporal fulfilment arrangements associated with the role. |
| characteristics | Characteristics applicable to the particular organisational role. |

The precise permitted reference targets and cardinalities remain subject to detailed modelling.

### 5.4 Durable Identity

Consider the PractitionerRole representing the Ward 3 Nurse Unit Manager.

This role retains its identity when:

- The substantive appointment changes.
- Another Practitioner temporarily acts in the role.
- Multiple Practitioners share fulfilment of the role.
- The position is temporarily vacant.
- Its roster arrangements change.
- Its CareTeam memberships change.

The role may continue to be referenced by other Elements throughout these changes.

Its identity is not dependent upon the identity of its current Fulfiller.

### 5.5 Active and Vacant Semantics

Whether a PractitionerRole is active is derived from its current fulfilment arrangements.

A PractitionerRole is active if and only if at least one Practitioner is effectively fulfilling the role at the relevant point in time.

Conceptually:

```java
boolean isActive(Instant effectiveAt) {

    return fulfillerMap.stream()
        .anyMatch(
            fulfiller -> fulfiller.isEffectiveAt(effectiveAt)
        );
}
```

This is illustrative derivation logic rather than an authorised Java implementation.

The following concepts remain distinct:

| Concept | Meaning |
|---|---|
| Established | The PractitionerRole exists as an organisational role. |
| Active | At least one Practitioner is effectively fulfilling the role. |
| Vacant | No Practitioner is effectively fulfilling the role. |
| Available | Availability established through the applicable Roster information. |

An independently maintained active flag is not required to represent fulfilment status.

Organisational establishment, retirement and information-record lifecycle remain separate considerations.

## 6. Fulfiller

### 6.1 Semantics

Fulfiller identifies a Practitioner undertaking fulfilment of a PractitionerRole within an effective temporal period.

Fulfiller is intrinsic to PractitionerRole.

It is not a replacement for PractitionerRoleContext.

A PractitionerRole may have:

- No current Fulfillers.
- One current Fulfiller.
- Multiple concurrent Fulfillers.
- Historical Fulfillers.
- Future Fulfillers.

### 6.2 Candidate Datatype

```java
public class Fulfiller {

    Topic fulfillmentType;

    EffectivePeriod fulfillmentPeriod;

    InternalReference practitioner;
}
```

### 6.3 Attribute Semantics

| Attribute | Semantic purpose |
|---|---|
| fulfillmentType | Governed concept identifying the nature of the fulfilment arrangement. |
| fulfillmentPeriod | Effective temporal period of the fulfilment arrangement. |
| practitioner | Reference to the Practitioner fulfilling the role. |

Potential fulfilment types include:

- Substantive appointment.
- Acting appointment.
- Temporary appointment.
- Relief coverage.
- Shared appointment.

These are illustrative concepts rather than an established terminology binding.

### 6.4 Concurrent Fulfilment

Multiple effective Fulfiller entries are permitted.

Concurrent fulfilment may represent arrangements such as job sharing, overlapping appointments or shared responsibility.

The existence of concurrent fulfilment arrangements does not inherently represent an information inconsistency.

The interpretation and applicability of particular fulfilment arrangements remain subject to organisational governance.

### 6.5 Authorisation Boundary

A Fulfiller entry records an organisational fulfilment arrangement.

It does not independently grant authority to undertake particular actions, access information or exercise system privileges.

Themis remains authoritative for authorisation decisions.

## 7. PractitionerRoleContext

### 7.1 Semantics

PractitionerRoleContext represents a qualified relationship between an independently identifiable PractitionerRole and another Element.

PractitionerRoleContext specialises Relationship.

Its purpose is to preserve contextual and temporal association without introducing those characteristics into the identity of the PractitionerRole.

### 7.2 Candidate Class

```java
public class PractitionerRoleContext extends Relationship {

    InternalReference practitionerRole;

    InternalReference associatedElement;

    Topic contextType;

    EffectivePeriod temporalScope;
}
```

### 7.3 Attribute Semantics

| Attribute | Semantic purpose |
|---|---|
| practitionerRole | Reference to the durable PractitionerRole. |
| associatedElement | Reference to the Element with which the role is associated. |
| contextType | Governed concept defining the nature of the contextual relationship. |
| temporalScope | Effective temporal scope of the relationship. |

The proposed attributes must be reconciled with the existing HCIM Relationship superclass to avoid duplicating inherited relationship semantics.

### 7.4 Contextual Manifestations

PractitionerRoleContext may represent associations including:

| Associated Element | Relationship semantics |
|---|---|
| Roster | Association with a particular workforce allocation context. |
| Security role | Association with an applicable security role. |
| HealthcareService | Association with a healthcare service delivery context. |
| CareTeam | Membership of a particular care collaboration. |
| Organisation | Association with an organisational context. |
| Location | Association with a physical or operational location. |

These contextual relationships may have independently varying temporal scopes.

### 7.5 Distinction from Fulfiller

Fulfiller and PractitionerRoleContext must not be conflated.

| Concept | Question answered |
|---|---|
| Fulfiller | Who fulfils the role, how and when? |
| PractitionerRoleContext | In relation to what, where and when does the role apply? |

The fulfilment of an organisational role is intrinsic to that role.

Contextualisation describes the role's relationships with other Elements.

A change in Fulfiller does not inherently require changes to the role's contextual relationships.

### 7.6 Direct References

PractitionerRoleContext is not required for every reference to PractitionerRole.

Other Elements may reference PractitionerRole directly when temporal or contextual qualification is unnecessary.

This preserves ease of use and avoids introducing an additional relationship Element merely to express an ordinary reference.

## 8. Specialty, Capability and Characteristics

### 8.1 Separation of Professional Characteristics

The model distinguishes between characteristics associated with:

- The PractitionerPosition archetype.
- The particular PractitionerRole.
- The individual Practitioner.

These have independently meaningful semantics.

For example:

| Element | Representation |
|---|---|
| PractitionerPosition | Registered Nurse. |
| PractitionerRole | Registered Nurse providing dialysis services. |
| Practitioner | Registered Nurse qualified in dialysis and intensive care. |

The Practitioner may possess capabilities beyond those required by the PractitionerRole.

The existence of a qualification or capability does not establish that the Practitioner is currently fulfilling a role requiring it.

### 8.2 ElementDigest

The existing ElementDigest mechanism provides an extensible representation of characteristics.

```java
ElementDigest characteristics;
```

Individual ElementDigestEntries use the established semantics of:

| Attribute | Meaning |
|---|---|
| sequence | Explicit ordering semantics. |
| qualifier | Governed concept identifying the characteristic. |
| structure | Governed datatype or information structure. |
| value | Serialised characteristic value. |

This permits the representation of additional characteristics without continually expanding PractitionerPosition or PractitionerRole.

### 8.3 FHIR Characteristic Correspondence

FHIR R5 PractitionerRole.characteristic provides a collection of coded characteristics.

Its example terminology binding includes service delivery modes such as:

- In-person.
- Telephone.
- Videoconference.
- Chat.

HCIM may represent these and other governed characteristics through ElementDigest.

The precise allocation of specialty and capability constraints between PractitionerPosition and PractitionerRole, including whether explicit capability attributes are required, remains subject to detailed refinement.

A separate general-purpose Capability model is not established by this Design Note.

## 9. Communication and Addressability

### 9.1 Organisational Role Addressability

The organisational role must be independently addressable.

The communication identity of a role is distinct from the communication identity of the Practitioner fulfilling it.

For example:

| Addressable entity | Communication arrangement |
|---|---|
| Michelle, Practitioner | Individual telephone number. |
| Ward 3 Nurse Unit Manager | Dedicated NUM telephone number. |
| Ward 3 Nurse Unit Manager | Shared physical telephone. |
| Ward 3 Nurse Unit Manager | Collaboration Room. |

A caller may wish to communicate with the Nurse Unit Manager rather than a particular individual.

The caller does not necessarily need to know who currently fulfils the role.

### 9.2 Contact Information

Contact information associated with the role must remain distinct from the personal or professional contact information of its Fulfillers.

A change in Fulfiller does not inherently require a change in the role's contact information.

### 9.3 Communication Characteristics

Communication characteristics describe the supported communication arrangements and requirements associated with the position or its organisational realisation.

The existing candidate CommunicationRequirement datatype may be reused where applicable.

The precise correspondence between FHIR PractitionerRole.communication, which represents languages, and broader HCIM communication requirements must be established during detailed mapping.

### 9.4 Endpoints

Communication endpoints provide independently addressable interaction points associated with the organisational role.

Potential endpoint types include:

- Telephone.
- Messaging.
- Collaboration Room.
- Video conferencing.
- Electronic service endpoint.

The endpoint remains conceptually distinct from its current delivery or routing arrangements.

For example, a dedicated Nurse Unit Manager telephone number might be routed to:

- A shared physical device.
- The current Fulfiller's telephone.
- Multiple current Fulfillers.
- An Omilia-managed collaboration Room.

The number itself need not change as those routing arrangements change.

### 9.5 Archetype and Realisation

PractitionerPosition establishes static communication and contact definitions.

The concrete organisational role must support independently identifiable communication arrangements and actual endpoint bindings.

Multiple PractitionerRoles referencing the same PractitionerPosition must not inadvertently share the same concrete telephone number, collaboration Room or electronic endpoint.

The detailed model for expressing concrete bindings remains outstanding.

## 10. Omilia Implications

The durable identity of PractitionerRole provides a foundation for role-based communication and collaboration.

A collaboration Room may represent an organisational role rather than a particular individual.

The effective Fulfiller arrangements provide information that may contribute to determining appropriate participation within that collaboration Room.

For example:

- A substantive appointment becomes effective.
- An acting appointment becomes effective.
- A relief arrangement expires.
- A Practitioner ceases to fulfil the role.

These changes may provide inputs to the existing Omilia and Agora collaboration management mechanisms.

Themis remains authoritative for applicable participation and access decisions.

The respective architectural responsibilities remain:

| Component | Responsibility |
|---|---|
| HCIM | Represents roles, fulfilment arrangements and communication endpoint information. |
| Omilia | Supports communication and collaboration delivery. |
| Agora | Provides governed collaboration service capabilities. |
| Themis | Determines applicable authorisation. |

This Design Note does not establish a communication routing implementation or automatic Room membership policy.

The detailed communication, routing and collaboration implications should be addressed within the appropriate Harmonia architectural activities.

## 11. Availability and Roster

### 11.1 Architectural Decision

**Availability belongs within the Roster information model rather than as an intrinsic attribute of PractitionerRole.**

Availability must be distinguished from:

- Organisational role establishment.
- Role fulfilment.
- Workforce requirements.
- Workforce allocations.
- Actual attendance or activity.

The fact that a Practitioner is currently fulfilling a PractitionerRole does not necessarily establish that the Practitioner is currently available.

### 11.2 Roster as a First-Class Element

Roster is identified as a required first-class HCIM Element.

Roster has applicability beyond individual Practitioners and may accommodate other rosterable resources.

Its detailed design is deliberately deferred.

### 11.3 Preliminary Candidate Structure

The following preliminary structures record the concepts identified during the PractitionerRole discussion.

```java
public class Roster extends BusinessObject {

    InternalReference owner;
    InternalReference manager;

    EffectivePeriod temporalScope;

    List<RosterEntry> entries;
}
```

```java
public class RosterEntry {

    EffectivePeriod temporalScope;

    List<RequiredRosterEntry> requirements;
    List<AvailabilityEntry> availability;
    List<AllocatedRosterEntry> allocations;
}
```

A RosterEntry represents a particular rostered temporal window.

Within that window, it provides information concerning the requirements, available resources and allocations.

### 11.4 RequiredRosterEntry

RequiredRosterEntry describes the workforce capacity and capabilities required during a particular period.

The preliminary candidate is:

```java
public class RequiredRosterEntry {

    InternalReference practitionerPosition;

    List<CodeableConcept> capabilities;
    List<CodeableConcept> specialties;
    List<CodeableConcept> characteristics;

    InternalReference context;

    EffectivePeriod requiredPeriod;

    int requiredQuantity;
}
```

This allows workforce requirements to be represented independently of actual allocations.

### 11.5 AvailabilityEntry and AllocatedRosterEntry

AvailabilityEntry describes resources available for allocation.

AllocatedRosterEntry describes resources allocated against workforce requirements.

The distinction between availability and allocation must be preserved.

The absence of an allocation does not establish availability.

Likewise, the existence of an allocation does not necessarily establish that availability has been confirmed.

### 11.6 Deferred Literature Survey

Before progressing the detailed Roster model, a dedicated literature and technology survey of existing rostering systems and workforce scheduling approaches shall be undertaken.

The survey should inform the subsequent representation of:

- Workforce demand.
- Resource availability and unavailability.
- Professional capabilities and specialties.
- Shift allocation.
- Temporal constraints.
- Concurrent responsibilities.
- Workforce scheduling rules.
- Planned versus actual fulfilment.
- Existing interoperability approaches.

The preliminary Roster structures are retained to preserve the architectural direction but do not constitute an accepted detailed Roster model.

Roster modelling must not obstruct completion of the remaining Increment 3B Composite Element analysis.

## 12. FHIR R5 PractitionerRole Correspondence

The following table records the candidate semantic disposition of the fourteen FHIR R5 PractitionerRole-specific attributes.

It is not a completed or validated transformation specification.

| FHIR attribute | Candidate HCIM representation |
|---|---|
| identifier | PractitionerRole identity and applicable contextual identifiers. |
| active | Information-record lifecycle semantics, distinct from derived HCIM fulfilment status. |
| period | PractitionerRole establishment, Fulfiller effective periods or PractitionerRoleContext temporal scope, according to semantics. |
| practitioner | Fulfiller.practitioner. |
| organization | PractitionerRole ownership or applicable organisational context. |
| code | PractitionerPosition designation. |
| specialty | PractitionerPosition and applicable PractitionerRole specialty characteristics. |
| location | PractitionerRoleContext. |
| healthcareService | PractitionerRole.services and applicable contextual relationships. |
| contact | PractitionerPosition contact definitions and concrete role contact arrangements. |
| characteristic | ElementDigest characteristics. |
| communication | PractitionerPosition communication definitions and applicable role communication information. |
| availability | Roster. |
| endpoint | PractitionerPosition endpoint definitions and concrete role endpoint bindings. |

### 12.1 Active Semantics

FHIR PractitionerRole.active describes whether the PractitionerRole information record is in active use.

HCIM PractitionerRole active status describes whether the organisational role is currently fulfilled.

These concepts must not be conflated.

A vacant organisational role may remain a valid and active information record.

The FHIR transformation must preserve the original information-record lifecycle semantics rather than directly substituting the derived HCIM fulfilment status.

### 12.2 Multiple Fulfillers

FHIR PractitionerRole contains a single optional practitioner reference.

HCIM PractitionerRole permits multiple Fulfiller entries, including concurrent fulfilment arrangements.

Consequently, projecting an HCIM PractitionerRole into FHIR may require multiple FHIR PractitionerRole resource manifestations.

The identity, reference and transformation semantics for these manifestations require detailed design.

### 12.3 Temporal Correspondence

FHIR PractitionerRole.period may describe the effective period during which a Practitioner is authorised to perform the represented role.

HCIM separates:

- Organisational role establishment.
- Practitioner fulfilment periods.
- Contextual relationship periods.
- Rostered periods.

The transformation must preserve the relevant temporal semantics without conflating these periods.

### 12.4 Coverage Assessment

Conceptual representation has been identified for all fourteen FHIR R5 PractitionerRole-specific attributes.

This establishes conceptual coverage.

It does not establish completed, lossless FHIR correspondence.

A subsequent correspondence assessment must verify preservation of:

- Attribute cardinalities.
- Optionality.
- Nested datatype structures.
- Terminology semantics.
- Resource identity.
- Temporal information.
- Inherited Resource and DomainResource attributes.
- Valid FHIR references.
- Round-trip transformations.

## 13. Relationship to Other HCIM Elements

### 13.1 Practitioner

Practitioner represents the individual healthcare professional.

Practitioner retains an identity independent of the PractitionerRoles that the individual fulfils.

A Practitioner may fulfil multiple PractitionerRoles concurrently or over time.

### 13.2 HealthcareService

HealthcareService may reference PractitionerRoles associated with its delivery.

The relevant PractitionerRole may exist independently of its current Fulfillers.

### 13.3 CareTeam

CareTeam may reference PractitionerRole as a participant in collective healthcare activity.

This allows the CareTeam to retain an organisational role as a member even when the individual fulfilling that role changes.

Where necessary, PractitionerRoleContext provides temporal qualification of CareTeam membership.

### 13.4 Organisation

Organisation may own, manage or otherwise have contextual relationships with PractitionerRoles.

Organisational association does not inherently identify the individual fulfilling a role.

### 13.5 Roster

Roster represents the requirements, availability and allocations associated with workforce scheduling.

It may reference established PractitionerRoles without requiring those roles to be currently fulfilled.

## 14. Relationship to Digital Twin Architecture

PractitionerRole belongs to HCIM and remains a canonical information representation.

The operational manifestation of a PractitionerRole within a Digital Twin belongs to the separate Digital Twin Participant model family within Calliope.

| Concept | Responsibility |
|---|---|
| PractitionerPosition | Defines the static role archetype. |
| PractitionerRole | Represents the durable organisational role. |
| Fulfiller | Represents temporal fulfilment arrangements. |
| PractitionerRoleContext | Represents contextual relationships. |
| Participant | Represents the Context-loaded operational Actor. |
| ParticipantState | Represents operational state available to Behaviour. |
| ActionDefinition | Defines an operational Action contract. |
| ActionBody | Defines processing logic. |
| Behaviour | Provides governed processing execution. |

The durable PractitionerRole identity provides a potential foundation for a corresponding Digital Twin, independently of changes to its Fulfillers.

However, HCIM must not incorporate:

- Action processing.
- Operational Behaviour.
- Digital Twin lifecycle management.
- Workforce allocation logic.
- Communication routing logic.
- Authorisation decision logic.

HCIM has no dependency upon the Digital Twin Participant model.

## 15. Outstanding Design Matters

| Matter | Required activity |
|---|---|
| PractitionerPosition | Confirm compatibility with the existing DataObject hierarchy. |
| PractitionerRole | Confirm compatibility with the existing BusinessRole hierarchy. |
| Archetype characteristics | Refine specialty, capability and characteristic semantics. |
| Role lifecycle | Establish organisational establishment and retirement semantics independently of fulfilment status. |
| Fulfiller | Establish fulfilment terminology, temporal boundaries and cardinality constraints. |
| Concurrent fulfilment | Determine applicable information consistency requirements. |
| EffectivePeriod | Verify correspondence with existing HCIM temporal datatypes. |
| PractitionerRoleContext | Reconcile proposed attributes with the existing Relationship superclass. |
| Context vocabulary | Define governed contextual relationship concepts. |
| Owner and manager | Establish permitted reference targets and semantics. |
| Contact definitions | Refine archetype-level and concrete role contact information. |
| Communication | Establish detailed correspondence with CommunicationRequirement and FHIR communication semantics. |
| Endpoints | Define concrete role endpoint bindings and identity. |
| Omilia integration | Investigate role-based communication and collaboration implications. |
| Themis integration | Establish how fulfilment and contextual information contribute to applicable authorisation decisions. |
| Roster | Undertake dedicated literature survey and subsequent detailed modelling. |
| FHIR active | Preserve information-record lifecycle independently of derived fulfilment status. |
| FHIR projection | Establish resource identity and projection semantics for multiple Fulfillers and contextual manifestations. |
| FHIR correspondence | Complete detailed attribute-level and round-trip validation. |

These matters are not implicitly resolved through agreement to the candidate conceptual model.

## 16. Design Conclusion

The proposed HCIM model deliberately separates four fundamentally different information concerns:

1. **Archetype** — PractitionerPosition.
2. **Durable organisational identity** — PractitionerRole.
3. **Temporal fulfilment** — Fulfiller.
4. **Contextual association** — PractitionerRoleContext.

This separation prevents PractitionerRole from becoming merely a temporal and contextual nexus between Practitioners, Organisations and HealthcareServices.

It establishes an independently referenceable organisational role that persists through changes in fulfilment, availability, contextual association and communication arrangements.

The model provides a foundation for:

- Workforce representation.
- CareTeam composition.
- HealthcareService association.
- Role-based communication.
- Omilia collaboration.
- Themis authorisation inputs.
- Digital Twin operational representation.

Availability is explicitly assigned to the deferred Roster model.

Conceptual coverage of FHIR R5 PractitionerRole has been established, subject to subsequent detailed correspondence assessment.

The candidate maintains the architectural separation between canonical information representation and operational processing.

It provides the foundation for subsequent HCIM Increment 3B modelling and implementation assessment.