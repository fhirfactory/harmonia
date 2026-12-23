package net.fhirfactory.harmonia.model.cim;

import java.util.ArrayList;
import java.util.List;
import java.util.Objects;
import java.util.Optional;
import net.fhirfactory.harmonia.model.cim.archimate.business.BusinessEvent;
import net.fhirfactory.harmonia.model.cim.archimate.business.BusinessRole;
import net.fhirfactory.harmonia.model.cim.archimate.relationship.Assignment;
import net.fhirfactory.harmonia.model.cim.archimate.relationship.Association;
import net.fhirfactory.harmonia.model.cim.datatypes.CodeableConcept;
import net.fhirfactory.harmonia.model.cim.datatypes.Coding;
import net.fhirfactory.harmonia.model.cim.datatypes.FhirDateTime;
import net.fhirfactory.harmonia.model.cim.datatypes.Identifier;
import net.fhirfactory.harmonia.model.cim.datatypes.Period;
import net.fhirfactory.harmonia.model.cim.datatypes.Reference;

/**
 * An HCIM encounter concept that assembles encounter information, participants, and location bindings.
 *
 * <p>This class belongs to the {@link Element} &rarr; {@code BusinessElement} &rarr;
 * {@link CompositeBusinessElement} hierarchy. The contained elements collected by this class are its subject
 * and service-provider association elements, participant business roles, participant assignments, and business
 * events. Participant and location groups are value records rather than contained {@link Element}s: their
 * {@link Reference} values designate independently existing actors and locations, and their optional
 * {@link InternalReference} values bind to elements in the local composite subtree. The subject and service
 * provider references are likewise designations; the associated target entities are not owned by this
 * encounter. Association endpoint direction and semantic target kinds are retained but are not checked here.
 *
 * <p>The constructor's required {@link LocalIdentifier} is the encounter's HCIM identity. Values in
 * {@link #identifiers()} are external encounter identifiers and do not replace that identity; there is no
 * separate version field. Status and encounter classifications are represented by the supplied datatype
 * values. Planned start/end times are distinct from the actual {@link Period}. This is a representative native
 * HCIM assembly, not a complete or automatically transformed FHIR R5 {@code Encounter} resource.
 *
 * <p>Instances are mutable through setters and adders. List setters take shallow defensive copies; list
 * accessors return unmodifiable snapshots, and contained elements are retained by reference rather than copied.
 * The supplied {@link ElementDigest} belongs only to this encounter. Contained elements and any independently
 * referenced actors or locations keep their own digest ownership; no aggregation or propagation is performed.
 * Consistency between datatype references and relationship endpoints, and target-kind validation, remain
 * downstream obligations.
 */
public class Encounter extends CompositeBusinessElement {
    /**
     * Zero or more identifiers assigned to this encounter by external systems, corresponding directly to FHIR
     * R5 {@code Encounter.identifier}. These values do not establish this Element's local identity or version.
     * Duplicate identifiers are accepted and insertion order has no semantic sequence meaning. The list is
     * shallow-copied and exposed as an unmodifiable snapshot; empty means no external identifiers are
     * represented. Entries are datatype values, not contained Elements.
     */
    private List<Identifier> identifiers = new ArrayList<>();
    /**
     * Optional coding for the encounter's operational status, corresponding to FHIR R5 {@code Encounter.status}.
     * HCIM stores a {@link Coding}, but this class does not bind it to or validate it against FHIR's required
     * status value set. {@code null} means unspecified; status is not inferred from {@link #actualPeriod} or
     * {@link #events}, and it does not identify or version the encounter Element.
     */
    private Coding status;
    /**
     * Zero or more encounter-classification concepts, corresponding directly to FHIR R5 {@code Encounter.class}
     * through {@link CodeableConcept}. Duplicate concepts are accepted; insertion order has no semantic
     * sequence meaning. The list is shallow-copied and returned as an unmodifiable snapshot; empty means no
     * classification is represented. Values are not contained Elements, and terminology bindings are not
     * validated here.
     */
    private List<CodeableConcept> classes = new ArrayList<>();
    /**
     * Optional datatype designation of the encounter's subject, usually a patient, corresponding directly to
     * FHIR R5 {@code Encounter.subject}. It is retained as a {@link Reference}, not resolved to a live Element
     * or pinned revision, and does not transfer ownership. {@link #subjectLink} separately represents an HCIM
     * association and is not synchronized or cardinality-coupled with this value. {@code null} means no subject
     * designation is represented.
     */
    private Reference subject;
    /**
     * Optional datatype designation of the organisation responsible for providing the encounter, corresponding
     * directly to FHIR R5 {@code Encounter.serviceProvider}. The organisation remains independently owned and
     * is not resolved or version-pinned here. {@link #serviceProviderLink} is a separate contained relationship
     * and is not synchronized with this designation. {@code null} means no service provider is designated.
     */
    private Reference serviceProvider;
    /**
     * Optional planned start date-time, corresponding directly to FHIR R5 {@code Encounter.plannedStartDate}.
     * The foundational {@link FhirDateTime} value represents planned context and is distinct from the actual
     * {@link #actualPeriod}; {@code null} means no planned start is supplied. This field is not checked against
     * {@link #plannedEndDate} or any participant/location period.
     */
    private FhirDateTime plannedStartDate;
    /**
     * Optional planned end date-time, corresponding directly to FHIR R5 {@code Encounter.plannedEndDate}.
     * The value is not an actual completion time; {@code null} means no planned end is supplied. Temporal order
     * or consistency with {@link #plannedStartDate}, {@link #actualPeriod}, and nested periods is not validated.
     */
    private FhirDateTime plannedEndDate;
    /**
     * Optional actual encounter period, corresponding directly to FHIR R5 {@code Encounter.actualPeriod}
     * through {@link Period}. It represents actual rather than planned temporal context; {@code null} means no
     * actual period is supplied. The interval is retained as given and is not checked against planned dates,
     * participants, events, or location stays.
     */
    private Period actualPeriod;
    /**
     * Optional contained {@link Association} connecting this locally identified encounter to the independently
     * existing subject (assembled from local encounter to a snapshot of the subject). The relationship Element
     * is owned here; the subject and its digest are not. FHIR R5 {@code Encounter.subject} is represented
     * separately by {@link #subject}; neither value synchronizes the other, and direction/target kind are not
     * checked. {@code null} means no association Element is supplied.
     */
    private Association subjectLink;
    /**
     * Optional contained {@link Association} connecting this encounter to an independently existing service
     * provider (assembled from local encounter to a snapshot of the organisation). The association has its own
     * identity and digest, while the organisation remains independently owned. FHIR R5
     * {@code Encounter.serviceProvider} is held separately in {@link #serviceProvider}; no consistency check,
     * direction check, or target-kind validation is performed. {@code null} means no association Element is
     * supplied.
     */
    private Association serviceProviderLink;
    /**
     * Zero or more contained {@link BusinessRole} Elements representing encounter-specific roles for
     * participants. Each retains its own Element identity and digest; reusing the same instance in multiple
     * containment positions is invalid, and duplicate local identities are detected only by subtree
     * validation. Insertion order has no semantic sequence meaning. The list is defensively copied and
     * exposed as an unmodifiable snapshot; empty means no role Elements are included. These HCIM Elements
     * support but do not directly equal the FHIR R5 {@code Encounter.participant} backbone.
     */
    private List<BusinessRole> roles = new ArrayList<>();
    /**
     * Zero or more contained {@link Assignment} relationship Elements for encounter participant-role
     * associations. Each Assignment retains its own identity, digest, direction, and endpoints; this field
     * does not enforce endpoint kinds or require a corresponding entry in {@link #participants} or
     * {@link #roles}. Duplicate entries are accepted, while repeated containment of one Element or duplicate
     * local identities fail subtree validation. Insertion order has no semantic sequence meaning. The list is
     * shallow-copied and exposed as an unmodifiable snapshot; empty means no assignment relationships are
     * supplied. These are HCIM relationship Elements, not a direct FHIR R5 field.
     */
    private List<Assignment> participantAssignments = new ArrayList<>();
    /**
     * Zero or more contained {@link BusinessEvent} Elements recording event context associated with this
     * encounter. Each event retains its own identity and digest; the list does not assign event types or
     * establish a typed mapping to FHIR R5 {@code Encounter.event}, so projection semantics remain deferred.
     * Duplicate object instances cannot be validly contained more than once, and distinct entries are not
     * deduplicated. Insertion order has no semantic sequence meaning. The list is copied and returned as an
     * unmodifiable snapshot; empty means no event Elements are represented.
     */
    private List<BusinessEvent> events = new ArrayList<>();
    /**
     * Zero or more participant records, partially corresponding to FHIR R5 {@code Encounter.participant}.
     * Each record carries a datatype actor designation, type concepts, optional period, and optional local role
     * binding; the actor is not contained or resolved, while a non-null role binding is validated within this
     * encounter subtree. Duplicate records are accepted and list order has no semantic sequence meaning; no
     * explicit sequence mechanism exists. The list is shallow-copied and exposed as an unmodifiable snapshot,
     * but each immutable record retains its supplied datatype references. Empty means no participant records.
     * The record permits a null actor; FHIR correspondence therefore requires downstream completeness checks.
     */
    private List<Participation> participants = new ArrayList<>();
    /**
     * Zero or more location-stay records, corresponding partially to FHIR R5 {@code Encounter.location}
     * (location, status, and period). Each record designates an independently existing location and may carry
     * an internal local binding; it does not contain the location Element. Duplicate records are accepted and
     * list order has no semantic sequence meaning. The list is copied and exposed as an unmodifiable snapshot,
     * but record components are all nullable in this implementation, so absence and completeness must be
     * interpreted by the caller. A non-null binding participates in subtree validation. Empty means no
     * location stays are represented.
     */
    private List<Stay> locations = new ArrayList<>();

    /**
     * Creates an encounter composite with the supplied local identity and an empty digest.
     *
     * @param identity required HCIM identity of the encounter, distinct from external encounter identifiers
     * @throws NullPointerException if {@code identity} is {@code null}
     */
    public Encounter(LocalIdentifier identity) {
        this(identity, ElementDigest.empty());
    }

    /**
     * Creates an encounter composite with an explicit identity and an encounter-owned digest.
     *
     * @param identity required HCIM identity of the encounter
     * @param digest required digest owned by the encounter; child digests are independent and are not
     *        aggregated into it
     * @throws NullPointerException if {@code identity} or {@code digest} is {@code null}
     */
    public Encounter(LocalIdentifier identity, ElementDigest digest) {
        super(digest);
        addLocalIdentifier(Objects.requireNonNull(identity, "identity"));
    }

    /**
     * Returns external identifiers assigned to this encounter.
     *
     * @return an unmodifiable snapshot in insertion order, separate from the encounter's HCIM identity
     */
    public List<Identifier> identifiers() {
        return List.copyOf(identifiers);
    }

    /**
     * Replaces the encounter's external identifiers with a shallow copy of the supplied list.
     *
     * @param identifiers non-null list containing only non-null identifiers
     * @throws NullPointerException if the list or any list entry is {@code null}
     */
    public void setIdentifiers(List<Identifier> identifiers) {
        this.identifiers = new ArrayList<>(List.copyOf(Objects.requireNonNull(identifiers, "identifiers")));
    }

    /**
     * Appends an external identifier without changing the encounter's HCIM identity.
     *
     * @param identifier non-null external identifier
     * @throws NullPointerException if {@code identifier} is {@code null}
     */
    public void addIdentifier(Identifier identifier) {
        identifiers.add(Objects.requireNonNull(identifier, "identifier"));
    }

    /**
     * Returns the optional coded operational status supplied for the encounter.
     *
     * @return the status coding, or empty when unspecified; this accessor does not infer a status from other
     *         temporal or event information
     */
    public Optional<Coding> status() {
        return Optional.ofNullable(status);
    }

    /**
     * Sets or clears the encounter status coding.
     *
     * @param status coding to retain, or {@code null} to clear it
     */
    public void setStatus(Coding status) {
        this.status = status;
    }

    /**
     * Returns the encounter classification concepts supplied for this encounter.
     *
     * @return an unmodifiable snapshot in insertion order
     */
    public List<CodeableConcept> classes() {
        return List.copyOf(classes);
    }

    /**
     * Replaces encounter classification concepts with a shallow copy of the supplied list.
     *
     * @param classes non-null list of non-null concepts
     * @throws NullPointerException if the list or any list entry is {@code null}
     */
    public void setClasses(List<CodeableConcept> classes) {
        this.classes = new ArrayList<>(List.copyOf(Objects.requireNonNull(classes, "classes")));
    }

    /**
     * Appends an encounter classification concept.
     *
     * @param encounterClass non-null concept
     * @throws NullPointerException if {@code encounterClass} is {@code null}
     */
    public void addClass(CodeableConcept encounterClass) {
        classes.add(Objects.requireNonNull(encounterClass, "encounterClass"));
    }

    /**
     * Returns the optional datatype reference designating the encounter's subject.
     *
     * @return the designation, or empty when unspecified; the subject remains an independent element and is not
     *         contained by this encounter
     */
    public Optional<Reference> subject() {
        return Optional.ofNullable(subject);
    }

    /**
     * Sets or clears the subject designation without importing or owning the subject element.
     *
     * @param subject reference designation, or {@code null} to clear it
     */
    public void setSubject(Reference subject) {
        this.subject = subject;
    }

    /**
     * Returns the optional datatype reference designating the encounter's service provider.
     *
     * @return the designation, or empty when unspecified; the provider is not a contained child
     */
    public Optional<Reference> serviceProvider() {
        return Optional.ofNullable(serviceProvider);
    }

    /**
     * Sets or clears the service-provider designation without importing or owning that element.
     *
     * @param serviceProvider reference designation, or {@code null} to clear it
     */
    public void setServiceProvider(Reference serviceProvider) {
        this.serviceProvider = serviceProvider;
    }

    /**
     * Returns the planned encounter start time, if supplied.
     *
     * @return the planned start date-time, or empty when unspecified; it is not the actual start in
     *         {@link #actualPeriod()}
     */
    public Optional<FhirDateTime> plannedStartDate() {
        return Optional.ofNullable(plannedStartDate);
    }

    /**
     * Sets or clears the planned encounter start time.
     *
     * @param plannedStartDate planned start date-time, or {@code null} to clear it
     */
    public void setPlannedStartDate(FhirDateTime plannedStartDate) {
        this.plannedStartDate = plannedStartDate;
    }

    /**
     * Returns the planned encounter end time, if supplied.
     *
     * @return the planned end date-time, or empty when unspecified; it is not the actual end in
     *         {@link #actualPeriod()}
     */
    public Optional<FhirDateTime> plannedEndDate() {
        return Optional.ofNullable(plannedEndDate);
    }

    /**
     * Sets or clears the planned encounter end time.
     *
     * @param plannedEndDate planned end date-time, or {@code null} to clear it
     */
    public void setPlannedEndDate(FhirDateTime plannedEndDate) {
        this.plannedEndDate = plannedEndDate;
    }

    /**
     * Returns the represented actual encounter period, if known.
     *
     * @return the actual period, or empty when unspecified; this value is distinct from planned times
     */
    public Optional<Period> actualPeriod() {
        return Optional.ofNullable(actualPeriod);
    }

    /**
     * Sets or clears the actual encounter period.
     *
     * @param actualPeriod actual period representation, or {@code null} to clear it
     */
    public void setActualPeriod(Period actualPeriod) {
        this.actualPeriod = actualPeriod;
    }

    /**
     * Returns the optional contained association linking the encounter to its independently existing subject.
     *
     * @return the association element, or empty when absent; the subject endpoint is not owned by this
     *         composite
     */
    public Optional<Association> subjectLink() {
        return Optional.ofNullable(subjectLink);
    }

    /**
     * Sets or clears the contained subject association. Its endpoint direction and identities are retained as
     * supplied; correspondence with {@link #subject()} is not checked.
     *
     * @param subjectLink association element to contain, or {@code null} to clear the child slot
     */
    public void setSubjectLink(Association subjectLink) {
        this.subjectLink = subjectLink;
    }

    /**
     * Returns the optional contained association linking the encounter to its independently existing service
     * provider.
     *
     * @return the association element, or empty when absent; the provider endpoint is not owned here
     */
    public Optional<Association> serviceProviderLink() {
        return Optional.ofNullable(serviceProviderLink);
    }

    /**
     * Sets or clears the contained service-provider association. Its endpoints and direction are retained;
     * consistency with {@link #serviceProvider()} is not checked.
     *
     * @param serviceProviderLink association element to contain, or {@code null} to clear the child slot
     */
    public void setServiceProviderLink(Association serviceProviderLink) {
        this.serviceProviderLink = serviceProviderLink;
    }

    /**
     * Returns business-role elements used to represent participant roles within the encounter.
     *
     * @return an unmodifiable snapshot of contained roles, each retaining its own identity and digest
     */
    public List<BusinessRole> roles() {
        return List.copyOf(roles);
    }

    /**
     * Replaces participant role elements with a shallow copy of the supplied list.
     *
     * @param roles non-null list of non-null business roles
     * @throws NullPointerException if the list or any list entry is {@code null}
     */
    public void setRoles(List<BusinessRole> roles) {
        this.roles = new ArrayList<>(List.copyOf(Objects.requireNonNull(roles, "roles")));
    }

    /**
     * Adds a business role as a contained element of this encounter.
     *
     * @param role non-null role element; its identity and digest remain independent
     * @throws NullPointerException if {@code role} is {@code null}
     */
    public void addRole(BusinessRole role) {
        roles.add(Objects.requireNonNull(role, "role"));
    }

    /**
     * Returns the contained assignment elements representing participant-to-role relationships.
     *
     * @return an unmodifiable snapshot in insertion order; assignment endpoint direction is retained as
     *         encoded in each element
     */
    public List<Assignment> participantAssignments() {
        return List.copyOf(participantAssignments);
    }

    /**
     * Replaces participant assignments with a shallow copy of the supplied list.
     *
     * @param participantAssignments non-null list of non-null assignment elements
     * @throws NullPointerException if the list or any list entry is {@code null}
     */
    public void setParticipantAssignments(List<Assignment> participantAssignments) {
        this.participantAssignments = new ArrayList<>(List.copyOf(
                Objects.requireNonNull(participantAssignments, "participantAssignments")));
    }

    /**
     * Adds an assignment as a contained participant relationship element.
     *
     * @param assignment non-null assignment with its own local identity and digest
     * @throws NullPointerException if {@code assignment} is {@code null}
     */
    public void addParticipantAssignment(Assignment assignment) {
        participantAssignments.add(Objects.requireNonNull(assignment, "assignment"));
    }

    /**
     * Returns business events contained as part of this encounter representation.
     *
     * @return an unmodifiable snapshot in insertion order; each event retains its own identity and digest
     */
    public List<BusinessEvent> events() {
        return List.copyOf(events);
    }

    /**
     * Replaces contained business events with a shallow copy of the supplied list.
     *
     * @param events non-null list of non-null business events
     * @throws NullPointerException if the list or any list entry is {@code null}
     */
    public void setEvents(List<BusinessEvent> events) {
        this.events = new ArrayList<>(List.copyOf(Objects.requireNonNull(events, "events")));
    }

    /**
     * Adds a business event as a contained constituent element.
     *
     * @param event non-null business event
     * @throws NullPointerException if {@code event} is {@code null}
     */
    public void addEvent(BusinessEvent event) {
        events.add(Objects.requireNonNull(event, "event"));
    }

    /**
     * Returns participant value records, including their actor designations and optional role bindings.
     *
     * @return an unmodifiable snapshot in insertion order; the records are not {@link Element} children and do
     *         not contain their referenced actors
     */
    public List<Participation> participants() {
        return List.copyOf(participants);
    }

    /**
     * Replaces participant records with a shallow copy of the supplied list.
     *
     * @param participants non-null list of non-null participation records
     * @throws NullPointerException if the list or any list entry is {@code null}
     */
    public void setParticipants(List<Participation> participants) {
        this.participants = new ArrayList<>(List.copyOf(Objects.requireNonNull(participants, "participants")));
    }

    /**
     * Appends a participant record. Any local role reference in the record is included in this element's
     * internal-reference collection for validation; the actor itself remains independently referenced.
     *
     * @param participant non-null participation record
     * @throws NullPointerException if {@code participant} is {@code null}
     */
    public void addParticipant(Participation participant) {
        participants.add(Objects.requireNonNull(participant, "participant"));
    }

    /**
     * Returns location-stay records for the encounter.
     *
     * @return an unmodifiable snapshot in insertion order; locations are designations, not contained Elements
     */
    public List<Stay> locations() {
        return List.copyOf(locations);
    }

    /**
     * Replaces location-stay records with a shallow copy of the supplied list.
     *
     * @param locations non-null list of non-null stay records
     * @throws NullPointerException if the list or any list entry is {@code null}
     */
    public void setLocations(List<Stay> locations) {
        this.locations = new ArrayList<>(List.copyOf(Objects.requireNonNull(locations, "locations")));
    }

    /**
     * Appends a location-stay record. Its optional internal binding participates in local-reference validation;
     * its location designation does not make the location a child.
     *
     * @param location non-null stay record
     * @throws NullPointerException if {@code location} is {@code null}
     */
    public void addLocation(Stay location) {
        locations.add(Objects.requireNonNull(location, "location"));
    }

    /**
     * Appends directly owned encounter elements in their declared traversal order.
     *
     * <p>The subject and service-provider association elements, participant roles, assignments, and events are
     * contained. The actor/location designations in participant and stay records are not children. Nullable
     * association slots are filtered by {@link Element#children()} after collection.
     *
     * @param children mutable destination list supplied by the {@link Element} traversal implementation
     */
    @Override
    protected void collectChildren(List<Element> children) {
        children.add(subjectLink);
        children.add(serviceProviderLink);
        children.addAll(roles);
        children.addAll(participantAssignments);
        children.addAll(events);
    }

    /**
     * Appends local bindings carried by participant and location records to this encounter's internal
     * references.
     *
     * <p>The actor and location {@link Reference} datatype values are not internal local bindings. A non-null
     * participant role binding or stay binding is attached to the encounter element for subtree validation;
     * this hook does not resolve or validate the designated external entities.
     *
     * @param references mutable destination list supplied by the {@link Element} traversal implementation
     */
    @Override
    protected void collectReferences(List<InternalReference> references) {
        for (Participation participant : participants) {
            if (participant.role() != null) {
                references.add(participant.role());
            }
        }
        for (Stay location : locations) {
            if (location.binding() != null) {
                references.add(location.binding());
            }
        }
    }

    /**
     * Value record for one encounter participant, with an independent actor designation and optional local role
     * binding.
     *
     * <p>The compact constructor makes a defensive immutable copy of {@code types}. It requires the list and its
     * entries to be non-null; it does not require the actor, period, or role binding. Any role binding is
     * collected by the enclosing encounter as an internal local reference, not as a contained relationship
     * element.
     *
     * @param actor datatype designation of the independently existing participant, corresponding to FHIR R5
     *        {@code Encounter.participant.actor}; this implementation accepts {@code null}, does not resolve
     *        the designation, and does not transfer ownership or digest responsibility
     * @param types zero or more participant-type concepts corresponding to FHIR R5
     *        {@code Encounter.participant.type}; the list and entries must be non-null, duplicates are
     *        accepted, and list order has no semantic sequence meaning
     * @param period optional participation period corresponding to FHIR R5
     *        {@code Encounter.participant.period}; may be {@code null}, and is not checked against the
     *        encounter or location periods
     * @param role optional HCIM-specific local reference to a participant role in the encounter subtree; may
     *        be {@code null}, and when present is validated as a local binding rather than as an external actor
     */
    public record Participation(Reference actor, List<CodeableConcept> types,
            Period period, InternalReference role) {
        /**
         * Creates a participation record, taking an immutable shallow copy of the required types list.
         *
         * @param actor datatype designation of an independently existing actor; nullable in this implementation
         * @param types non-null list of non-null participant-type concepts
         * @param period optional participation period; may be {@code null}
         * @param role optional local role binding; may be {@code null}
         * @throws NullPointerException if {@code types} or any item in it is {@code null}
         */
        public Participation {
            types = List.copyOf(Objects.requireNonNull(types, "types"));
        }
    }

    /**
     * Value record describing one encounter location stay, without containing the independently existing
     * location.
     *
     * <p>The enclosing encounter collects a non-null {@code binding} as an internal local reference. This
     * record has no compact-constructor validation, so all components may be {@code null}; callers that need
     * required fields must enforce them separately.
     *
     * @param location datatype designation of an independently existing location, corresponding to FHIR R5
     *        {@code Encounter.location.location}; it may be {@code null}, is not resolved, and does not make
     *        the location an owned Element
     * @param binding optional HCIM-specific local reference binding to an Element in the encounter subtree, or
     *        {@code null}; when present the enclosing encounter includes it in local-reference validation
     * @param status optional coding for the location's status, corresponding to FHIR R5
     *        {@code Encounter.location.status}, or {@code null}; this record does not enforce a terminology
     *        binding
     * @param period optional location-stay period corresponding to FHIR R5 {@code Encounter.location.period},
     *        or {@code null}; no interval consistency is checked
     */
    public record Stay(Reference location, InternalReference binding, Coding status, Period period) {
    }
}