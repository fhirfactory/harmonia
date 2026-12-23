package net.fhirfactory.harmonia.model.cim;

import java.util.ArrayList;
import java.util.List;
import java.util.Objects;
import java.util.Optional;
import net.fhirfactory.harmonia.model.cim.archimate.business.BusinessActor;
import net.fhirfactory.harmonia.model.cim.archimate.business.BusinessObject;
import net.fhirfactory.harmonia.model.cim.archimate.business.BusinessRole;
import net.fhirfactory.harmonia.model.cim.archimate.relationship.Assignment;
import net.fhirfactory.harmonia.model.cim.archimate.relationship.Association;
import net.fhirfactory.harmonia.model.cim.datatypes.Address;
import net.fhirfactory.harmonia.model.cim.datatypes.Coding;
import net.fhirfactory.harmonia.model.cim.datatypes.ContactPoint;
import net.fhirfactory.harmonia.model.cim.datatypes.FhirDate;
import net.fhirfactory.harmonia.model.cim.datatypes.HumanName;
import net.fhirfactory.harmonia.model.cim.datatypes.Identifier;
import net.fhirfactory.harmonia.model.cim.datatypes.Reference;

/**
 * An HCIM patient concept assembled from patient-specific information and related {@link Element}s.
 *
 * <p>This class occupies the {@link Element} &rarr; {@code BusinessElement} &rarr;
 * {@link CompositeBusinessElement} branch of the HCIM hierarchy. Its directly contained elements are the
 * optional person actor, patient role, demographic object, registration assignment, and managing-organisation
 * association, in that order. The person and role are not merged into this composite: they remain identifiable
 * elements with their own digests. The managing-organisation association is itself contained, while its
 * independently existing organisation endpoint is represented by that relationship and the optional
 * {@link Reference}; the organisation is not owned by this patient.
 *
 * <p>The constructor's required {@link LocalIdentifier} is the composite's HCIM identity. Values in
 * {@link #identifiers()} are external identifiers and do not replace that identity; this class does not add a
 * separate version field. The demographics fields use the foundational datatype classes, and this is a native
 * HCIM representation rather than a complete or automatically transformed FHIR R5 {@code Patient} resource.
 *
 * <p>Instances are mutable through the setters and adders. List setters take shallow defensive copies and list
 * accessors return unmodifiable snapshots, so subsequent changes to this instance are not reflected in an
 * earlier returned list. Datatype values and contained elements are retained as supplied. The supplied
 * {@link ElementDigest} belongs only to this composite; child elements retain their own digests, and no digest
 * entries are copied, propagated, or aggregated. Relationship endpoint-kind checks and consistency between
 * references and associations are not performed here and remain downstream validation responsibilities.
 */
public class Patient extends CompositeBusinessElement {
    /**
     * Zero or more identifiers assigned to this patient by external systems, corresponding directly to FHIR
     * R5 {@code Patient.identifier}. These {@link Identifier} values describe the patient but do not establish
     * this Element's local identity or version. Duplicate values are accepted; iteration preserves insertion
     * order only, with no semantic sequence mechanism. The list is shallow-copied on replacement and exposed as
     * an unmodifiable snapshot; an empty list means no external identifiers are represented. Entries are
     * datatype values, not contained Elements.
     */
    private List<Identifier> identifiers = new ArrayList<>();
    /**
     * Optional Boolean assertion that the patient record is active, corresponding directly to FHIR R5
     * {@code Patient.active}. {@code null} means unspecified, not false; no lifecycle or terminology rule is
     * enforced. This is a scalar representation, not an Element identity, version, or digest qualification.
     */
    private Boolean active;
    /**
     * Zero or more human-name representations, corresponding directly to FHIR R5 {@code Patient.name} through
     * {@link HumanName}. Duplicate values are accepted and insertion order has no defined HCIM sequence
     * meaning; any name use or period semantics reside in each datatype value. The list is defensively copied
     * and returned as an unmodifiable snapshot; empty means no names are represented. Names are values, not
     * contained Elements.
     */
    private List<HumanName> names = new ArrayList<>();
    /**
     * Zero or more patient contact points, corresponding directly to FHIR R5 {@code Patient.telecom} through
     * {@link ContactPoint}. Duplicate values are accepted; list insertion order is not semantic ordering,
     * although a contact point may carry its own rank. The list is shallow-copied and exposed as an
     * unmodifiable snapshot; empty means no contact points are represented. These values do not contain or
     * resolve contact-person Elements.
     */
    private List<ContactPoint> telecom = new ArrayList<>();
    /**
     * Optional coded representation of administrative gender, partially corresponding to FHIR R5
     * {@code Patient.gender}. HCIM retains a {@link Coding}, whereas FHIR uses a code with a required binding;
     * this class does not enforce that binding or claim direct value-set equivalence. {@code null} means
     * unspecified. The coding describes the patient and is not an Element identity or a digest entry unless
     * separately qualified in the composite's digest.
     */
    private Coding gender;
    /**
     * Optional date representation of the patient's birth date, corresponding directly to FHIR R5
     * {@code Patient.birthDate} through the foundational {@link FhirDate} datatype. {@code null} means no date
     * is represented; no age is inferred and no precision conversion is performed here. The value describes
     * the patient and is not a separate Element or version.
     */
    private FhirDate birthDate;
    /**
     * Zero or more address values associated with the patient, corresponding directly to FHIR R5
     * {@code Patient.address} through {@link Address}. Duplicate values are accepted and collection order has
     * no defined semantic sequence; any address use or period belongs to the datatype. The list is copied
     * shallowly and returned as an unmodifiable snapshot; empty means no addresses are represented. Addresses
     * are values, not contained location Elements.
     */
    private List<Address> addresses = new ArrayList<>();
    /**
     * Zero or more datatype designations of general practitioners, corresponding directly to FHIR R5
     * {@code Patient.generalPractitioner}. Duplicate designations are not rejected and insertion order is not
     * semantic ordering. Each {@link Reference} is retained as a designation, not resolved to a live Element or
     * version-pinned snapshot, and does not transfer ownership or digest responsibility. The list is
     * shallow-copied and exposed as an unmodifiable snapshot; empty means no practitioners are designated.
     */
    private List<Reference> generalPractitioners = new ArrayList<>();
    /**
     * Optional datatype designation of the organisation responsible for managing this patient, corresponding
     * directly to FHIR R5 {@code Patient.managingOrganization}. It does not own or resolve the organisation;
     * {@link #managingOrganizationLink} is a separate contained Association and is not synchronized or
     * cardinality-coupled with this designation. {@code null} means unspecified. The reference is not a live
     * object or a version-pinned snapshot.
     */
    private Reference managingOrganization;
    /**
     * Optional contained {@link BusinessActor} representing the person constituent of this composite. The
     * actor is a distinct Element with its own local identity and digest, not a copied FHIR Patient field; FHIR
     * R5 has no direct counterpart for this HCIM containment. {@code null} means no person Element is included.
     * Reusing an actor instance elsewhere violates single-parent containment, and no relationship endpoint is
     * automatically rewritten when this slot changes.
     */
    private BusinessActor person;
    /**
     * Optional contained {@link BusinessRole} representing the patient's role as an HCIM constituent. The role
     * retains its own Element identity and digest; its registration association is represented separately by
     * {@link #registration}. This is HCIM-specific structure without a one-to-one FHIR R5 Patient element.
     * {@code null} means no role Element is included; endpoint direction and the role's semantic kind are not
     * validated by this field.
     */
    private BusinessRole patientRole;
    /**
     * Optional contained {@link BusinessObject} used as a demographic-representation constituent. This is
     * HCIM-specific and does not itself encode or validate the typed FHIR R5 demographic fields held in this
     * class. The object has its own Element identity and digest; {@code null} means that no such object is
     * included. No uniqueness or semantic correspondence with the scalar attributes is enforced.
     */
    private BusinessObject demographics;
    /**
     * Optional contained {@link Assignment} representing the registration relationship between constituent
     * elements (assembled as person-to-patient-role in the representative fixture). The relationship Element
     * has its own identity and digest; actual endpoint direction is encoded by the supplied Assignment and is
     * not checked against {@link #person} or {@link #patientRole}. This is HCIM-specific, with no general
     * one-to-one FHIR R5 Patient element. {@code null} means no registration edge is represented.
     */
    private Assignment registration;
    /**
     * Optional contained {@link Association} linking this patient composite to an independently existing
     * managing organisation; the representative assembly directs it from this patient to a snapshot of the
     * organisation. The association Element is owned here, but the organisation and its digest are not. This
     * relationship is an HCIM-specific expression alongside FHIR R5 {@code Patient.managingOrganization},
     * not a synchronized replacement for {@link #managingOrganization}. {@code null} means no association
     * Element is supplied; endpoint kinds and direction are retained, not validated.
     */
    private Association managingOrganizationLink;

    /**
     * Creates a patient composite with the supplied local identity and an empty digest.
     *
     * @param identity required HCIM identity for this composite; it is distinct from any external patient
     *        identifiers added through {@link #addIdentifier(Identifier)}
     * @throws NullPointerException if {@code identity} is {@code null}
     */
    public Patient(LocalIdentifier identity) {
        this(identity, ElementDigest.empty());
    }

    /**
     * Creates a patient composite with an explicit identity and composite-owned digest.
     *
     * @param identity required HCIM identity for this composite, not an external patient identifier
     * @param digest required digest owned by this composite; it is not shared automatically with contained
     *        elements or aggregated from them
     * @throws NullPointerException if {@code identity} or {@code digest} is {@code null}
     */
    public Patient(LocalIdentifier identity, ElementDigest digest) {
        super(digest);
        addLocalIdentifier(Objects.requireNonNull(identity, "identity"));
    }

    /**
     * Returns the external identifiers assigned to this patient by other systems.
     *
     * @return an unmodifiable snapshot in insertion order; these identifiers are not the composite's
     *         {@link LocalIdentifier}
     */
    public List<Identifier> identifiers() {
        return List.copyOf(identifiers);
    }

    /**
     * Replaces the external patient identifiers, preserving their supplied order.
     *
     * @param identifiers non-null list of non-null external identifiers; the list is copied shallowly
     * @throws NullPointerException if the list or any list entry is {@code null}
     */
    public void setIdentifiers(List<Identifier> identifiers) {
        this.identifiers = new ArrayList<>(List.copyOf(Objects.requireNonNull(identifiers, "identifiers")));
    }

    /**
     * Appends an external identifier without changing the patient's HCIM identity.
     *
     * @param identifier non-null external identifier
     * @throws NullPointerException if {@code identifier} is {@code null}
     */
    public void addIdentifier(Identifier identifier) {
        identifiers.add(Objects.requireNonNull(identifier, "identifier"));
    }

    /**
     * Returns whether the patient is marked active, when that status has been supplied.
     *
     * @return an optional containing the value, or empty when unspecified
     */
    public Optional<Boolean> active() {
        return Optional.ofNullable(active);
    }

    /**
     * Sets or clears the supplied active-status representation; no lifecycle validation is performed.
     *
     * @param active {@code true} or {@code false}, or {@code null} to clear the value
     */
    public void setActive(Boolean active) {
        this.active = active;
    }

    /**
     * Returns the patient's human-name representations.
     *
     * @return an unmodifiable snapshot in insertion order
     */
    public List<HumanName> names() {
        return List.copyOf(names);
    }

    /**
     * Replaces the patient's human-name representations.
     *
     * @param names non-null list of non-null names; the list is copied shallowly
     * @throws NullPointerException if the list or any list entry is {@code null}
     */
    public void setNames(List<HumanName> names) {
        this.names = new ArrayList<>(List.copyOf(Objects.requireNonNull(names, "names")));
    }

    /**
     * Appends a human-name representation.
     *
     * @param name non-null name
     * @throws NullPointerException if {@code name} is {@code null}
     */
    public void addName(HumanName name) {
        names.add(Objects.requireNonNull(name, "name"));
    }

    /**
     * Returns contact points represented for the patient.
     *
     * @return an unmodifiable snapshot in insertion order
     */
    public List<ContactPoint> telecom() {
        return List.copyOf(telecom);
    }

    /**
     * Replaces the patient's contact-point representations.
     *
     * @param telecom non-null list of non-null contact points; the list is copied shallowly
     * @throws NullPointerException if the list or any list entry is {@code null}
     */
    public void setTelecom(List<ContactPoint> telecom) {
        this.telecom = new ArrayList<>(List.copyOf(Objects.requireNonNull(telecom, "telecom")));
    }

    /**
     * Appends a patient contact point.
     *
     * @param contact non-null contact point
     * @throws NullPointerException if {@code contact} is {@code null}
     */
    public void addTelecom(ContactPoint contact) {
        telecom.add(Objects.requireNonNull(contact, "contact"));
    }

    /**
     * Returns the coded gender representation when present.
     *
     * @return an optional containing the coding, or empty when unspecified; interpretation is governed by the
     *         coding's terminology rather than by this composite
     */
    public Optional<Coding> gender() {
        return Optional.ofNullable(gender);
    }

    /**
     * Sets or clears the coded gender representation.
     *
     * @param gender coding to retain, or {@code null} to clear it
     */
    public void setGender(Coding gender) {
        this.gender = gender;
    }

    /**
     * Returns the patient's represented birth date when supplied.
     *
     * @return an optional containing the foundational FHIR date datatype, or empty when unspecified
     */
    public Optional<FhirDate> birthDate() {
        return Optional.ofNullable(birthDate);
    }

    /**
     * Sets or clears the patient's birth-date representation.
     *
     * @param birthDate date to retain, or {@code null} to clear it
     */
    public void setBirthDate(FhirDate birthDate) {
        this.birthDate = birthDate;
    }

    /**
     * Returns address representations associated with the patient.
     *
     * @return an unmodifiable snapshot in insertion order
     */
    public List<Address> addresses() {
        return List.copyOf(addresses);
    }

    /**
     * Replaces the patient's address representations.
     *
     * @param addresses non-null list of non-null addresses; the list is copied shallowly
     * @throws NullPointerException if the list or any list entry is {@code null}
     */
    public void setAddresses(List<Address> addresses) {
        this.addresses = new ArrayList<>(List.copyOf(Objects.requireNonNull(addresses, "addresses")));
    }

    /**
     * Appends an address representation.
     *
     * @param address non-null address
     * @throws NullPointerException if {@code address} is {@code null}
     */
    public void addAddress(Address address) {
        addresses.add(Objects.requireNonNull(address, "address"));
    }

    /**
     * Returns designations of general practitioners associated with the patient.
     *
     * @return an unmodifiable snapshot in insertion order; these datatype references do not make the referenced
     *         practitioners contained children
     */
    public List<Reference> generalPractitioners() {
        return List.copyOf(generalPractitioners);
    }

    /**
     * Replaces the general-practitioner designations.
     *
     * @param generalPractitioners non-null list of non-null references; the list is copied shallowly
     * @throws NullPointerException if the list or any list entry is {@code null}
     */
    public void setGeneralPractitioners(List<Reference> generalPractitioners) {
        this.generalPractitioners = new ArrayList<>(List.copyOf(
                Objects.requireNonNull(generalPractitioners, "generalPractitioners")));
    }

    /**
     * Appends a designation of a general practitioner without copying that practitioner's element into this
     * composite.
     *
     * @param practitioner non-null reference designation
     * @throws NullPointerException if {@code practitioner} is {@code null}
     */
    public void addGeneralPractitioner(Reference practitioner) {
        generalPractitioners.add(Objects.requireNonNull(practitioner, "practitioner"));
    }

    /**
     * Returns the optional datatype reference designating the patient's managing organisation.
     *
     * @return an optional containing the designation, or empty when unspecified; the organisation remains an
     *         independent element
     */
    public Optional<Reference> managingOrganization() {
        return Optional.ofNullable(managingOrganization);
    }

    /**
     * Sets or clears the managing-organisation designation. This does not create, contain, or resolve the
     * organisation, nor does it synchronize the separate {@link #managingOrganizationLink()} relationship.
     *
     * @param managingOrganization reference designation, or {@code null} to clear it
     */
    public void setManagingOrganization(Reference managingOrganization) {
        this.managingOrganization = managingOrganization;
    }

    /**
     * Returns the optional person actor contained as a constituent of this patient composite.
     *
     * @return an optional containing the same actor instance supplied to {@link #setPerson(BusinessActor)}, or
     *         empty when absent; the actor retains its own identity and digest
     */
    public Optional<BusinessActor> person() {
        return Optional.ofNullable(person);
    }

    /**
     * Sets or clears the person actor contained by this composite. Replacing it does not rewrite relationships
     * that may already refer to the prior actor.
     *
     * @param person actor to contain, or {@code null} to clear the child slot
     */
    public void setPerson(BusinessActor person) {
        this.person = person;
    }

    /**
     * Returns the optional patient role contained by this composite.
     *
     * @return an optional containing the role instance, or empty when absent; the role remains a distinct
     *         {@link Element} with its own local identity and digest
     */
    public Optional<BusinessRole> patientRole() {
        return Optional.ofNullable(patientRole);
    }

    /**
     * Sets or clears the patient role child. This method does not create or validate its registration
     * relationship.
     *
     * @param patientRole role to contain, or {@code null} to clear the child slot
     */
    public void setPatientRole(BusinessRole patientRole) {
        this.patientRole = patientRole;
    }

    /**
     * Returns the optional demographic-representation object contained by the composite.
     *
     * @return an optional containing the same object instance, or empty when absent; the object's digest is
     *         independent of the patient digest
     */
    public Optional<BusinessObject> demographics() {
        return Optional.ofNullable(demographics);
    }

    /**
     * Sets or clears the contained demographic-representation object.
     *
     * @param demographics object to contain, or {@code null} to clear the child slot
     */
    public void setDemographics(BusinessObject demographics) {
        this.demographics = demographics;
    }

    /**
     * Returns the optional contained assignment representing the patient registration relationship.
     *
     * @return an optional containing the assignment element, or empty when absent; the assignment's direction
     *         and endpoints are those encoded in that relationship and are not rewritten here
     */
    public Optional<Assignment> registration() {
        return Optional.ofNullable(registration);
    }

    /**
     * Sets or clears the contained registration assignment.
     *
     * @param registration assignment element to contain, or {@code null} to clear the child slot
     */
    public void setRegistration(Assignment registration) {
        this.registration = registration;
    }

    /**
     * Returns the optional association element linking this patient composite to its independently existing
     * managing organisation.
     *
     * @return an optional containing the contained association, or empty when absent; the relationship element
     *         is owned here, but its external endpoint is not
     */
    public Optional<Association> managingOrganizationLink() {
        return Optional.ofNullable(managingOrganizationLink);
    }

    /**
     * Sets or clears the contained managing-organisation association. The relationship's endpoints and
     * direction are retained as supplied; consistency with {@link #managingOrganization()} and endpoint kinds
     * are not checked by this setter.
     *
     * @param managingOrganizationLink association element to contain, or {@code null} to clear the child slot
     */
    public void setManagingOrganizationLink(Association managingOrganizationLink) {
        this.managingOrganizationLink = managingOrganizationLink;
    }

    /**
     * Appends the composite's owned constituent elements in its defined traversal order.
     *
     * <p>The identity-bearing person, role, demographic object, assignment, and association elements are
     * contained; datatype references to practitioners or organisations are deliberately excluded. Nullable
     * slots are passed through because {@link Element#children()} removes null entries after this hook runs.
     * The external organisation endpoint is not a child of this patient.
     *
     * @param children mutable destination list supplied by the {@link Element} traversal implementation
     */
    @Override
    protected void collectChildren(List<Element> children) {
        children.add(person);
        children.add(patientRole);
        children.add(demographics);
        children.add(registration);
        children.add(managingOrganizationLink);
    }
}