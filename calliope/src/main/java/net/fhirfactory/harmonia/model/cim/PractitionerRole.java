package net.fhirfactory.harmonia.model.cim;

import java.util.ArrayList;
import java.util.List;
import java.util.Objects;
import java.util.Optional;
import net.fhirfactory.harmonia.model.cim.archimate.business.BusinessRole;
import net.fhirfactory.harmonia.model.cim.archimate.relationship.Assignment;
import net.fhirfactory.harmonia.model.cim.archimate.relationship.Association;
import net.fhirfactory.harmonia.model.cim.datatypes.Availability;
import net.fhirfactory.harmonia.model.cim.datatypes.CodeableConcept;
import net.fhirfactory.harmonia.model.cim.datatypes.ExtendedContactDetail;
import net.fhirfactory.harmonia.model.cim.datatypes.Identifier;
import net.fhirfactory.harmonia.model.cim.datatypes.Period;
import net.fhirfactory.harmonia.model.cim.datatypes.Reference;

/**
 * An HCIM practitioner-role concept describing a professional's role in an organisation.
 *
 * <p>This class belongs to the {@link Element} &rarr; {@code BusinessElement} &rarr;
 * {@link CompositeBusinessElement} hierarchy. Its practitioner, organisation, and location designations are
 * {@link Reference} datatype values; those independently existing entities are not contained or copied into
 * this composite. In parallel, the contained {@link Assignment} and {@link Association} elements express
 * allocated roles, affiliation, organisation, and location relationships. The relationship elements belong to
 * this composite, but their endpoints retain the identities and ownership of the independently existing
 * entities. In the intended assembly, allocations connect a practitioner snapshot to a locally identified
 * role, while affiliation and place links use snapshot endpoints for external entities; endpoint direction and
 * kinds are retained, not checked, by this class.
 *
 * <p>The constructor requires this role composite's {@link LocalIdentifier}. The values returned by
 * {@link #identifiers()} are external identifiers and do not replace that identity. There is no separate
 * version field. Role codes, specialties, period, availability, and contacts use the supplied datatype values;
 * this class is not a full or automatically transformed FHIR R5 {@code PractitionerRole} resource.
 *
 * <p>The instance is mutable. List setters take shallow defensive copies, and list accessors return unmodifiable
 * snapshots that do not track later updates. Single-valued setters retain the supplied value or accept
 * {@code null} to clear it. The composite owns only its own {@link ElementDigest}; contained relationship and
 * role elements, and referenced practitioner, organisation, and location elements, keep their independent
 * digests. No digest aggregation or propagation occurs. Cross-checks between references and relationship
 * endpoints and validation that targets are of the expected semantic kinds are downstream responsibilities.
 */
public class PractitionerRole extends CompositeBusinessElement {
    /**
     * Zero or more identifiers assigned to this practitioner-role concept externally, corresponding directly
     * to FHIR R5 {@code PractitionerRole.identifier}. These values do not establish this Element's local
     * identity or version. Duplicate identifiers are accepted and insertion order has no semantic sequence
     * meaning. The list is shallow-copied on replacement and exposed as an unmodifiable snapshot; empty means
     * no external identifiers are represented. Entries are datatype values, not contained Elements.
     */
    private List<Identifier> identifiers = new ArrayList<>();
    /**
     * Optional assertion that the role record is active, corresponding directly to FHIR R5
     * {@code PractitionerRole.active}. {@code null} means unspecified, not false; no consistency check with
     * {@link #period} is performed. This scalar does not identify or version the role Element.
     */
    private Boolean active;
    /**
     * Optional period during which this practitioner-role representation applies, corresponding directly to
     * FHIR R5 {@code PractitionerRole.period} through {@link Period}. {@code null} means no period is supplied;
     * interval validity and consistency with {@link #active} are not checked here. This value does not create
     * a version of the role Element.
     */
    private Period period;
    /**
     * Optional {@link Reference} designation of the independently existing practitioner, corresponding
     * directly to FHIR R5 {@code PractitionerRole.practitioner}. It neither contains nor resolves a live
     * practitioner Element or pins its revision. {@link #allocations} separately retains contained Assignment
     * Elements; this field is not synchronized or cardinality-coupled with them. {@code null} means no
     * practitioner designation is represented.
     */
    private Reference practitioner;
    /**
     * Optional {@link Reference} designation of the independently existing organisation in which the role is
     * performed, corresponding directly to FHIR R5 {@code PractitionerRole.organization}. It does not own,
     * resolve, or version-pin that organisation. The separately contained {@link #organizationLink} is not
     * synchronized or cardinality-coupled with this value. {@code null} means no organisation is designated.
     */
    private Reference organization;
    /**
     * Zero or more contained {@link BusinessRole} Elements elaborating the professional-role concepts in this
     * composite. Each member retains its own Element identity and digest; duplicate object instances cannot be
     * validly contained more than once, while distinct Elements are not deduplicated by this list. Insertion
     * order has no HCIM sequence meaning. The list is defensively copied and exposed as an unmodifiable
     * snapshot; empty means no such role Elements are included. FHIR R5 {@code PractitionerRole.code} is
     * represented separately by {@link #codes}; these BusinessRole Elements have no direct resource-element
     * correspondence.
     */
    private List<BusinessRole> professionalRoles = new ArrayList<>();
    /**
     * Zero or more contained {@link Assignment} relationship Elements allocating the independently existing
     * practitioner to locally contained professional roles. The representative assembly uses a snapshot
     * practitioner source and local role target; endpoint identity and direction are encoded by each
     * Assignment and not validated here. The relationship Elements are owned by this composite, but the
     * practitioner is not. Duplicate assignments are not rejected and list order has no semantic sequence
     * meaning; repeated containment of the same Element or duplicate local identities are caught only by
     * subtree validation. The list is copied and exposed as an unmodifiable snapshot; empty means no allocation
     * relationship is represented. This is HCIM-specific and only partially corresponds to FHIR R5
     * {@code PractitionerRole.practitioner}.
     */
    private List<Assignment> allocations = new ArrayList<>();
    /**
     * Optional contained {@link Association} expressing affiliation between independently existing
     * practitioner and organisation Elements (assembled with snapshot endpoints for both). The relationship
     * has its own identity and digest; neither endpoint becomes owned by this composite. Its endpoint direction
     * is retained but not validated. FHIR R5 has separate practitioner and organization references rather
     * than this additional HCIM relationship; {@code null} means no affiliation edge is supplied.
     */
    private Association affiliation;
    /**
     * Optional contained {@link Association} connecting this locally identified role composite to an
     * independently existing organisation (assembled from local role to snapshot organisation). The
     * association is owned here, not its endpoint, and its direction/target kind are not checked. FHIR R5
     * {@code PractitionerRole.organization} is held separately in {@link #organization}; these values are not
     * synchronized. {@code null} means no organisation-link Element is supplied.
     */
    private Association organizationLink;
    /**
     * Zero or more contained {@link Association} Elements connecting this role composite to independently
     * existing locations (assembled from local role to snapshot location). Each association retains its own
     * identity and digest; location Elements are not owned. Duplicate edges are not rejected and insertion
     * order has no semantic sequence meaning. The list is defensively copied and exposed as an unmodifiable
     * snapshot; empty means no location relationship Elements are supplied. FHIR R5 location designations are
     * held separately in {@link #locations}, without synchronization or cardinality coupling.
     */
    private List<Association> locationLinks = new ArrayList<>();
    /**
     * Zero or more role-code concepts corresponding directly to FHIR R5 {@code PractitionerRole.code} through
     * {@link CodeableConcept}. Duplicate values are accepted; iteration order is not a semantic ordering
     * mechanism. The list is copied shallowly and returned as an unmodifiable snapshot; empty means no codes
     * are represented. These are datatype values, not contained role Elements; binding and terminology
     * validation are not performed by this class.
     */
    private List<CodeableConcept> codes = new ArrayList<>();
    /**
     * Zero or more specialty concepts corresponding directly to FHIR R5 {@code PractitionerRole.specialty}
     * through {@link CodeableConcept}. Duplicate values are accepted and list order has no defined HCIM
     * sequence meaning. The list is shallow-copied and exposed as an unmodifiable snapshot; empty means no
     * specialties are represented. These values do not contain or identify specialty Elements, and terminology
     * binding is not validated here.
     */
    private List<CodeableConcept> specialties = new ArrayList<>();
    /**
     * Zero or more datatype designations of locations where this role is available, corresponding directly to
     * FHIR R5 {@code PractitionerRole.location}. Duplicate references are accepted and insertion order is not
     * semantic ordering. Each {@link Reference} is a retained designation, not a resolved live Element or
     * revision-pinned endpoint, and it does not transfer location ownership or digest responsibility. The list
     * is shallow-copied and returned as an unmodifiable snapshot; empty means no locations are designated.
     * Contained relationship edges are held separately in {@link #locationLinks}.
     */
    private List<Reference> locations = new ArrayList<>();
    /**
     * Zero or more availability values describing when the role may be available. The HCIM
     * {@link Availability} datatype is retained as supplied; there is no direct, validated FHIR R5
     * {@code PractitionerRole} element mapping in this class, so projection is deferred. Duplicate values are
     * accepted and insertion order has no semantic sequence meaning. The list is shallow-copied and exposed as
     * an unmodifiable snapshot; empty means no availability information is represented. These are values, not
     * contained Elements, and no calendar or period consistency checks are made here.
     */
    private List<Availability> availability = new ArrayList<>();
    /**
     * Zero or more extended contact-detail values for the role, partially corresponding to FHIR R5
     * {@code PractitionerRole.contact}. HCIM retains {@link ExtendedContactDetail}; this class does not assert
     * that every field maps to the FHIR contact backbone or provide a transformation. Duplicate values are
     * accepted; insertion order has no semantic sequence meaning. The list is shallow-copied and exposed as an
     * unmodifiable snapshot; empty means no contact details are represented. Values are not contained Elements.
     */
    private List<ExtendedContactDetail> contacts = new ArrayList<>();

    /**
     * Creates a practitioner-role composite with the supplied local identity and an empty digest.
     *
     * @param identity required HCIM identity of this role composite, distinct from external identifiers
     * @throws NullPointerException if {@code identity} is {@code null}
     */
    public PractitionerRole(LocalIdentifier identity) {
        this(identity, ElementDigest.empty());
    }

    /**
     * Creates a practitioner-role composite with an explicit identity and composite-owned digest.
     *
     * @param identity required HCIM identity of this role composite
     * @param digest required digest owned by this composite; it is not aggregated with the digests of child or
     *        referenced elements
     * @throws NullPointerException if {@code identity} or {@code digest} is {@code null}
     */
    public PractitionerRole(LocalIdentifier identity, ElementDigest digest) {
        super(digest);
        addLocalIdentifier(Objects.requireNonNull(identity, "identity"));
    }

    /**
     * Returns identifiers assigned to this practitioner-role concept by external systems.
     *
     * @return an unmodifiable snapshot in insertion order, separate from the role's HCIM local identity
     */
    public List<Identifier> identifiers() {
        return List.copyOf(identifiers);
    }

    /**
     * Replaces the role's external identifiers with a shallow copy of the supplied list.
     *
     * @param identifiers non-null list containing only non-null identifiers
     * @throws NullPointerException if the list or any list entry is {@code null}
     */
    public void setIdentifiers(List<Identifier> identifiers) {
        this.identifiers = new ArrayList<>(List.copyOf(Objects.requireNonNull(identifiers, "identifiers")));
    }

    /**
     * Appends an external identifier without changing the HCIM identity.
     *
     * @param identifier non-null external identifier
     * @throws NullPointerException if {@code identifier} is {@code null}
     */
    public void addIdentifier(Identifier identifier) {
        identifiers.add(Objects.requireNonNull(identifier, "identifier"));
    }

    /**
     * Returns the optional active-state value for this practitioner role.
     *
     * @return the supplied active value, or empty when it is unspecified
     */
    public Optional<Boolean> active() {
        return Optional.ofNullable(active);
    }

    /**
     * Sets or clears the active-state value; this does not validate it against a time period.
     *
     * @param active {@code true}, {@code false}, or {@code null} to clear the value
     */
    public void setActive(Boolean active) {
        this.active = active;
    }

    /**
     * Returns the optional period during which this practitioner-role information applies.
     *
     * @return the supplied period, or empty when unspecified
     */
    public Optional<Period> period() {
        return Optional.ofNullable(period);
    }

    /**
     * Sets or clears the role's applicability period.
     *
     * @param period period to retain, or {@code null} to clear it
     */
    public void setPeriod(Period period) {
        this.period = period;
    }

    /**
     * Returns the optional designation of the independently existing practitioner for this role.
     *
     * @return the supplied reference, or empty when unspecified; the practitioner is not a contained child
     */
    public Optional<Reference> practitioner() {
        return Optional.ofNullable(practitioner);
    }

    /**
     * Sets or clears the practitioner designation without importing or owning the practitioner element.
     *
     * @param practitioner designation to retain, or {@code null} to clear it
     */
    public void setPractitioner(Reference practitioner) {
        this.practitioner = practitioner;
    }

    /**
     * Returns the optional designation of the independently existing organisation associated with this role.
     *
     * @return the supplied reference, or empty when unspecified; the organisation is not a contained child
     */
    public Optional<Reference> organization() {
        return Optional.ofNullable(organization);
    }

    /**
     * Sets or clears the organisation designation without importing or owning that organisation element.
     *
     * @param organization designation to retain, or {@code null} to clear it
     */
    public void setOrganization(Reference organization) {
        this.organization = organization;
    }

    /**
     * Returns the business-role elements that qualify the practitioner's professional function.
     *
     * @return an unmodifiable snapshot; these role elements are contained children and preserve their own
     *         identities and digests
     */
    public List<BusinessRole> professionalRoles() {
        return List.copyOf(professionalRoles);
    }

    /**
     * Replaces the contained professional-role elements with a shallow copy of the supplied list.
     *
     * @param professionalRoles non-null list of non-null business roles
     * @throws NullPointerException if the list or any list entry is {@code null}
     */
    public void setProfessionalRoles(List<BusinessRole> professionalRoles) {
        this.professionalRoles = new ArrayList<>(List.copyOf(
                Objects.requireNonNull(professionalRoles, "professionalRoles")));
    }

    /**
     * Adds a business role as a contained constituent of this composite.
     *
     * @param role non-null role element; its identity and digest remain its own
     * @throws NullPointerException if {@code role} is {@code null}
     */
    public void addProfessionalRole(BusinessRole role) {
        professionalRoles.add(Objects.requireNonNull(role, "role"));
    }

    /**
     * Returns contained assignment elements representing practitioner-to-role allocations.
     *
     * @return an unmodifiable snapshot in insertion order; assignment endpoint direction is the direction
     *         encoded in each relationship and is not altered by this accessor
     */
    public List<Assignment> allocations() {
        return List.copyOf(allocations);
    }

    /**
     * Replaces the contained allocation assignments with a shallow copy of the supplied list.
     *
     * @param allocations non-null list of non-null assignment elements
     * @throws NullPointerException if the list or any list entry is {@code null}
     */
    public void setAllocations(List<Assignment> allocations) {
        this.allocations = new ArrayList<>(List.copyOf(Objects.requireNonNull(allocations, "allocations")));
    }

    /**
     * Adds an allocation assignment as a contained relationship element.
     *
     * @param allocation non-null assignment; its endpoints and direction are retained as supplied
     * @throws NullPointerException if {@code allocation} is {@code null}
     */
    public void addAllocation(Assignment allocation) {
        allocations.add(Objects.requireNonNull(allocation, "allocation"));
    }

    /**
     * Returns the optional contained association between the independently existing practitioner and
     * organisation.
     *
     * @return the affiliation relationship element, or empty when absent; the endpoints are not owned by this
     *         composite
     */
    public Optional<Association> affiliation() {
        return Optional.ofNullable(affiliation);
    }

    /**
     * Sets or clears the contained practitioner-organisation affiliation association.
     *
     * @param affiliation association element to contain, or {@code null} to clear the child slot
     */
    public void setAffiliation(Association affiliation) {
        this.affiliation = affiliation;
    }

    /**
     * Returns the optional contained association linking this role composite to its designated organisation.
     *
     * @return the relationship element, or empty when absent; the external organisation endpoint is not
     *         contained here
     */
    public Optional<Association> organizationLink() {
        return Optional.ofNullable(organizationLink);
    }

    /**
     * Sets or clears the contained organisation association. Its endpoint direction and identity are retained;
     * correspondence with {@link #organization()} is not checked.
     *
     * @param organizationLink association element to contain, or {@code null} to clear the child slot
     */
    public void setOrganizationLink(Association organizationLink) {
        this.organizationLink = organizationLink;
    }

    /**
     * Returns contained associations linking this role to independently existing locations.
     *
     * @return an unmodifiable snapshot in insertion order; location elements themselves are not contained
     */
    public List<Association> locationLinks() {
        return List.copyOf(locationLinks);
    }

    /**
     * Replaces the contained location-association elements with a shallow copy of the supplied list.
     *
     * @param locationLinks non-null list of non-null association elements
     * @throws NullPointerException if the list or any list entry is {@code null}
     */
    public void setLocationLinks(List<Association> locationLinks) {
        this.locationLinks = new ArrayList<>(List.copyOf(
                Objects.requireNonNull(locationLinks, "locationLinks")));
    }

    /**
     * Adds a location association as a contained relationship element.
     *
     * @param locationLink non-null association whose endpoints and direction are retained as supplied
     * @throws NullPointerException if {@code locationLink} is {@code null}
     */
    public void addLocationLink(Association locationLink) {
        locationLinks.add(Objects.requireNonNull(locationLink, "locationLink"));
    }

    /**
     * Returns the coded concepts that describe the role.
     *
     * @return an unmodifiable snapshot in insertion order
     */
    public List<CodeableConcept> codes() {
        return List.copyOf(codes);
    }

    /**
     * Replaces the role code concepts with a shallow copy of the supplied list.
     *
     * @param codes non-null list of non-null concepts
     * @throws NullPointerException if the list or any list entry is {@code null}
     */
    public void setCodes(List<CodeableConcept> codes) {
        this.codes = new ArrayList<>(List.copyOf(Objects.requireNonNull(codes, "codes")));
    }

    /**
     * Appends a coded concept describing the role.
     *
     * @param code non-null concept
     * @throws NullPointerException if {@code code} is {@code null}
     */
    public void addCode(CodeableConcept code) {
        codes.add(Objects.requireNonNull(code, "code"));
    }

    /**
     * Returns the specialty concepts associated with the practitioner role.
     *
     * @return an unmodifiable snapshot in insertion order
     */
    public List<CodeableConcept> specialties() {
        return List.copyOf(specialties);
    }

    /**
     * Replaces the specialty concepts with a shallow copy of the supplied list.
     *
     * @param specialties non-null list of non-null concepts
     * @throws NullPointerException if the list or any list entry is {@code null}
     */
    public void setSpecialties(List<CodeableConcept> specialties) {
        this.specialties = new ArrayList<>(List.copyOf(Objects.requireNonNull(specialties, "specialties")));
    }

    /**
     * Appends a specialty concept.
     *
     * @param specialty non-null concept
     * @throws NullPointerException if {@code specialty} is {@code null}
     */
    public void addSpecialty(CodeableConcept specialty) {
        specialties.add(Objects.requireNonNull(specialty, "specialty"));
    }

    /**
     * Returns datatype designations of locations associated with this practitioner role.
     *
     * @return an unmodifiable snapshot in insertion order; designations do not contain or copy location
     *         elements, and are separate from {@link #locationLinks()}
     */
    public List<Reference> locations() {
        return List.copyOf(locations);
    }

    /**
     * Replaces the location designations with a shallow copy of the supplied list.
     *
     * @param locations non-null list of non-null references
     * @throws NullPointerException if the list or any list entry is {@code null}
     */
    public void setLocations(List<Reference> locations) {
        this.locations = new ArrayList<>(List.copyOf(Objects.requireNonNull(locations, "locations")));
    }

    /**
     * Appends a designation of an independently existing location.
     *
     * @param location non-null reference designation; the referenced location is not made a child
     * @throws NullPointerException if {@code location} is {@code null}
     */
    public void addLocation(Reference location) {
        locations.add(Objects.requireNonNull(location, "location"));
    }

    /**
     * Returns the availability representations supplied for this role.
     *
     * @return an unmodifiable snapshot in insertion order
     */
    public List<Availability> availability() {
        return List.copyOf(availability);
    }

    /**
     * Replaces availability representations with a shallow copy of the supplied list.
     *
     * @param availability non-null list of non-null availability values
     * @throws NullPointerException if the list or any list entry is {@code null}
     */
    public void setAvailability(List<Availability> availability) {
        this.availability = new ArrayList<>(List.copyOf(Objects.requireNonNull(availability, "availability")));
    }

    /**
     * Appends an availability representation.
     *
     * @param value non-null availability value
     * @throws NullPointerException if {@code value} is {@code null}
     */
    public void addAvailability(Availability value) {
        availability.add(Objects.requireNonNull(value, "value"));
    }

    /**
     * Returns extended contact details supplied for this practitioner role.
     *
     * @return an unmodifiable snapshot in insertion order
     */
    public List<ExtendedContactDetail> contacts() {
        return List.copyOf(contacts);
    }

    /**
     * Replaces the role's extended contact details with a shallow copy of the supplied list.
     *
     * @param contacts non-null list of non-null contact details
     * @throws NullPointerException if the list or any list entry is {@code null}
     */
    public void setContacts(List<ExtendedContactDetail> contacts) {
        this.contacts = new ArrayList<>(List.copyOf(Objects.requireNonNull(contacts, "contacts")));
    }

    /**
     * Appends an extended contact detail.
     *
     * @param contact non-null contact detail
     * @throws NullPointerException if {@code contact} is {@code null}
     */
    public void addContact(ExtendedContactDetail contact) {
        contacts.add(Objects.requireNonNull(contact, "contact"));
    }

    /**
     * Appends the elements owned by this role composite in stable field order.
     *
     * <p>Business roles and assignment/association relationship elements are contained, while practitioner,
     * organisation, and location designations are datatype values and their target elements remain independent.
     * Nullable relationship slots are removed by {@link Element#children()} after collection.
     *
     * @param children mutable destination list supplied by the {@link Element} traversal implementation
     */
    @Override
    protected void collectChildren(List<Element> children) {
        children.addAll(professionalRoles);
        children.addAll(allocations);
        children.add(affiliation);
        children.add(organizationLink);
        children.addAll(locationLinks);
    }
}