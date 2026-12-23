package net.fhirfactory.harmonia.model.cim;

import java.util.ArrayList;
import java.util.List;
import java.util.Objects;
import java.util.Optional;
import net.fhirfactory.harmonia.model.cim.archimate.business.BusinessProcess;
import net.fhirfactory.harmonia.model.cim.archimate.relationship.Association;
import net.fhirfactory.harmonia.model.cim.archimate.relationship.Composition;
import net.fhirfactory.harmonia.model.cim.datatypes.CodeableConcept;
import net.fhirfactory.harmonia.model.cim.datatypes.Coding;
import net.fhirfactory.harmonia.model.cim.datatypes.FhirDateTime;
import net.fhirfactory.harmonia.model.cim.datatypes.Identifier;
import net.fhirfactory.harmonia.model.cim.datatypes.Period;
import net.fhirfactory.harmonia.model.cim.datatypes.Reference;

/**
 * An HCIM care-plan concept representing intended care through linked goals, planned work, and care context.
 *
 * <p>This class belongs to the {@link Element} &rarr; {@code BusinessElement} &rarr;
 * {@link CompositeBusinessElement} hierarchy. The subject and custodian are datatype references to
 * independently existing elements, not contained entities. Goal references designate independent goals;
 * their contained association elements express links from this plan to those goals. Each {@link Activity} is a
 * value record: its {@link BusinessProcess} work element is contained by this plan, while its optional planned
 * activity reference remains a designation. Activity composition relationships and goal-support associations
 * are also contained relationship elements. The endpoint identities and directions supplied to these
 * relationships are retained, but this class does not verify that links match the parallel references or that
 * endpoints have expected semantic kinds.
 *
 * <p>The constructor requires the plan's HCIM {@link LocalIdentifier}. The values returned by
 * {@link #identifiers()} are external care-plan identifiers and do not replace that identity; there is no
 * separate version field. Status, intent, categories, temporal context, and references are the supplied
 * datatype values. The composite describes intended care only; it does not execute activities or provide a
 * workflow engine, and it is not a complete or automatically transformed FHIR R5 {@code CarePlan} resource.
 *
 * <p>Instances are mutable through setters and adders. List setters take shallow defensive copies, and list
 * accessors return unmodifiable snapshots that do not track later updates. Values and elements are retained as
 * supplied. The supplied {@link ElementDigest} belongs only to this plan; contained work and relationship
 * elements retain independent digests, and references to external goals or people do not transfer their digest
 * ownership. No digest aggregation or propagation occurs. Local-reference integrity and target-kind
 * validation are the responsibility of downstream validation.
 */
public class CarePlan extends CompositeBusinessElement {
    /**
     * Zero or more identifiers assigned to this care-plan concept by external systems, corresponding directly
     * to FHIR R5 {@code CarePlan.identifier}. They do not establish this Element's local identity or version.
     * Duplicate identifiers are accepted and insertion order has no semantic sequence meaning. The list is
     * shallow-copied and exposed as an unmodifiable snapshot; empty means no external identifiers are
     * represented. Entries are datatype values, not contained Elements.
     */
    private List<Identifier> identifiers = new ArrayList<>();
    /**
     * Optional coding for the plan's current status, corresponding to FHIR R5 {@code CarePlan.status}. HCIM
     * retains a {@link Coding}, but this class does not enforce FHIR's required status binding or validate a
     * code. {@code null} means unspecified; status is not inferred from activities or temporal data and does
     * not identify or version the plan Element.
     */
    private Coding status;
    /**
     * Optional coding that qualifies the plan's intent, corresponding to FHIR R5 {@code CarePlan.intent}.
     * HCIM stores a {@link Coding} without enforcing FHIR's required intent binding. {@code null} means
     * unspecified; the coding's terminology supplies meaning, and no workflow execution follows from this
     * field.
     */
    private Coding intent;
    /**
     * Zero or more category concepts classifying the care plan, corresponding directly to FHIR R5
     * {@code CarePlan.category} through {@link CodeableConcept}. Duplicate values are accepted and insertion
     * order has no semantic sequence meaning. The list is shallow-copied and exposed as an unmodifiable
     * snapshot; empty means no categories are represented. Values are not contained Elements, and terminology
     * binding is not validated here.
     */
    private List<CodeableConcept> categories = new ArrayList<>();
    /**
     * Optional human-readable title for the plan, corresponding directly to FHIR R5 {@code CarePlan.title}.
     * A {@code null} value means no title is represented; an empty string is retained as supplied. The string
     * is descriptive content, not an Element identity, identifier, or version.
     */
    private String title;
    /**
     * Optional period during which the care plan applies, corresponding directly to FHIR R5 {@code CarePlan.period}
     * through {@link Period}. {@code null} means no period is supplied; temporal validity and consistency with
     * {@link #created} or activity timing are not checked by this composite.
     */
    private Period period;
    /**
     * Optional date-time at which the plan was created, corresponding directly to FHIR R5 {@code CarePlan.created}
     * through {@link FhirDateTime}. {@code null} means the creation time is not represented; this value is not
     * inferred from the Element's digest or revision and is not checked against {@link #period}.
     */
    private FhirDateTime created;
    /**
     * Optional datatype designation of the individual or group for whom the plan is intended, corresponding
     * directly to FHIR R5 {@code CarePlan.subject}. It is retained as a {@link Reference}, not resolved to a
     * live Element or pinned revision, and does not transfer ownership. {@link #subjectLink} separately
     * represents an HCIM association and is not synchronized or cardinality-coupled with this value.
     * {@code null} means no subject is designated.
     */
    private Reference subject;
    /**
     * Optional datatype designation of the entity responsible for maintaining the plan, corresponding directly
     * to FHIR R5 {@code CarePlan.custodian}. The referenced entity remains independently owned and is not
     * resolved or version-pinned here. {@link #custodianLink} is a separate contained Association, not
     * synchronized or cardinality-coupled with this designation. {@code null} means no custodian is designated.
     */
    private Reference custodian;
    /**
     * Optional contained {@link Association} connecting this locally identified plan to its independently
     * existing subject (assembled from local plan to snapshot subject). The relationship Element is owned here,
     * but the subject and its digest are not. FHIR R5 {@code CarePlan.subject} is represented separately by
     * {@link #subject}; endpoint direction and target kind are retained, not validated, and the two
     * representations are not synchronized. {@code null} means no association Element is supplied.
     */
    private Association subjectLink;
    /**
     * Optional contained {@link Association} connecting this plan to an independently existing custodian
     * (assembled from local plan to snapshot custodian). The relationship has its own Element identity and
     * digest, while the custodian remains independently owned. FHIR R5 {@code CarePlan.custodian} is held
     * separately in {@link #custodian}; there is no consistency, direction, or target-kind check.
     * {@code null} means no association Element is supplied.
     */
    private Association custodianLink;
    /**
     * Zero or more datatype designations of independently existing clinical goals, corresponding directly to
     * FHIR R5 {@code CarePlan.goal}. References are retained as designations rather than resolved live Elements
     * or revision-pinned snapshots; target ownership and digest remain independent. Duplicates are accepted and
     * insertion order has no semantic sequence meaning. The list is shallow-copied and exposed as an
     * unmodifiable snapshot; empty means no goals are designated. {@link #goalLinks} holds separate
     * relationship Elements, with no one-to-one matching enforced.
     */
    private List<Reference> goals = new ArrayList<>();
    /**
     * Zero or more contained {@link Association} Elements linking this plan to independently existing goals
     * (assembled from local plan to snapshot goal). The relationship Elements are owned here; goal Elements
     * and their digests are not. Duplicate edges are accepted and collection order has no semantic sequence
     * meaning. Repeated containment of one Association or duplicate local identities are detected only by
     * subtree validation. The list is shallow-copied and exposed as an unmodifiable snapshot; empty means no
     * such edges are represented. FHIR R5 {@code CarePlan.goal} is held separately in {@link #goals}; the two
     * lists are not synchronized or cardinality-coupled.
     */
    private List<Association> goalLinks = new ArrayList<>();
    /**
     * Zero or more planned-activity records. Each record pairs a required, contained {@link BusinessProcess}
     * Element with an optional FHIR-style planned-activity {@link Reference}; the process keeps its own
     * identity and digest, while the referenced activity is not resolved or owned. Duplicate records are not
     * rejected, but sharing one work Element between records violates single-parent containment. Insertion
     * order has no semantic sequence meaning and no explicit sequence mechanism exists. The list is copied and
     * exposed as an unmodifiable snapshot; empty means no planned activities are represented. This is a partial
     * HCIM representation of FHIR R5 {@code CarePlan.activity}, not an executable workflow.
     */
    private List<Activity> activities = new ArrayList<>();
    /**
     * Zero or more contained {@link Composition} relationship Elements expressing composition between this
     * plan and locally contained activity work (assembled from local plan to local work). Relationship
     * direction and endpoints are retained as supplied, not checked or automatically matched to a particular
     * {@link #activities} record. Duplicate relationships are accepted; repeated containment of one Element or
     * duplicate local identities fail subtree validation. Insertion order has no semantic sequence meaning.
     * The list is shallow-copied and exposed as an unmodifiable snapshot; empty means no explicit composition
     * edges are supplied. This is HCIM-specific structure with only partial correspondence to FHIR R5
     * {@code CarePlan.activity}.
     */
    private List<Composition> activityCompositions = new ArrayList<>();
    /**
     * Zero or more contained {@link Association} Elements expressing support from planned work to independent
     * goals (assembled from local work to snapshot goal). The association Elements are owned by this plan,
     * while goal Elements remain independently owned. Duplicate edges are accepted and insertion order has no
     * semantic sequence meaning; repeated containment or duplicate local identities are detected by subtree
     * validation. The list is shallow-copied and exposed as an unmodifiable snapshot; empty means no support
     * edges are represented. These edges are not tied to specific {@link #activities} records and have no
     * faithful direct FHIR R5 mapping; mapping to {@code CarePlan.goal} / activity context is deferred.
     */
    private List<Association> goalSupport = new ArrayList<>();

    /**
     * Creates a care-plan composite with the supplied local identity and an empty digest.
     *
     * @param identity required HCIM identity of the plan, distinct from external care-plan identifiers
     * @throws NullPointerException if {@code identity} is {@code null}
     */
    public CarePlan(LocalIdentifier identity) {
        this(identity, ElementDigest.empty());
    }

    /**
     * Creates a care-plan composite with an explicit identity and plan-owned digest.
     *
     * @param identity required HCIM identity of the plan
     * @param digest required digest owned by the plan; it is not aggregated with digests of child or referenced
     *        elements
     * @throws NullPointerException if {@code identity} or {@code digest} is {@code null}
     */
    public CarePlan(LocalIdentifier identity, ElementDigest digest) {
        super(digest);
        addLocalIdentifier(Objects.requireNonNull(identity, "identity"));
    }

    /**
     * Returns identifiers assigned to this care plan by external systems.
     *
     * @return an unmodifiable snapshot in insertion order, distinct from the plan's HCIM identity
     */
    public List<Identifier> identifiers() {
        return List.copyOf(identifiers);
    }

    /**
     * Replaces the external care-plan identifiers with a shallow copy of the supplied list.
     *
     * @param identifiers non-null list containing only non-null identifiers
     * @throws NullPointerException if the list or any list entry is {@code null}
     */
    public void setIdentifiers(List<Identifier> identifiers) {
        this.identifiers = new ArrayList<>(List.copyOf(Objects.requireNonNull(identifiers, "identifiers")));
    }

    /**
     * Appends an external identifier without changing the plan's HCIM identity.
     *
     * @param identifier non-null external identifier
     * @throws NullPointerException if {@code identifier} is {@code null}
     */
    public void addIdentifier(Identifier identifier) {
        identifiers.add(Objects.requireNonNull(identifier, "identifier"));
    }

    /**
     * Returns the optional coded status supplied for the care plan.
     *
     * @return the status coding, or empty when unspecified
     */
    public Optional<Coding> status() {
        return Optional.ofNullable(status);
    }

    /**
     * Sets or clears the care-plan status coding.
     *
     * @param status coding to retain, or {@code null} to clear it
     */
    public void setStatus(Coding status) {
        this.status = status;
    }

    /**
     * Returns the optional coding that qualifies the plan's intent.
     *
     * @return the supplied intent coding, or empty when unspecified; interpretation is provided by its
     *         terminology, not inferred by this class
     */
    public Optional<Coding> intent() {
        return Optional.ofNullable(intent);
    }

    /**
     * Sets or clears the plan-intent coding.
     *
     * @param intent coding to retain, or {@code null} to clear it
     */
    public void setIntent(Coding intent) {
        this.intent = intent;
    }

    /**
     * Returns categories describing the care plan.
     *
     * @return an unmodifiable snapshot in insertion order
     */
    public List<CodeableConcept> categories() {
        return List.copyOf(categories);
    }

    /**
     * Replaces care-plan categories with a shallow copy of the supplied list.
     *
     * @param categories non-null list of non-null concepts
     * @throws NullPointerException if the list or any list entry is {@code null}
     */
    public void setCategories(List<CodeableConcept> categories) {
        this.categories = new ArrayList<>(List.copyOf(Objects.requireNonNull(categories, "categories")));
    }

    /**
     * Appends a category concept.
     *
     * @param category non-null concept
     * @throws NullPointerException if {@code category} is {@code null}
     */
    public void addCategory(CodeableConcept category) {
        categories.add(Objects.requireNonNull(category, "category"));
    }

    /**
     * Returns the optional human-readable title of the plan.
     *
     * @return the title, or empty when unspecified
     */
    public Optional<String> title() {
        return Optional.ofNullable(title);
    }

    /**
     * Sets or clears the human-readable plan title.
     *
     * @param title title to retain, or {@code null} to clear it
     */
    public void setTitle(String title) {
        this.title = title;
    }

    /**
     * Returns the optional time period during which the care plan is intended to apply.
     *
     * @return the supplied plan period, or empty when unspecified
     */
    public Optional<Period> period() {
        return Optional.ofNullable(period);
    }

    /**
     * Sets or clears the plan's applicability period.
     *
     * @param period period to retain, or {@code null} to clear it
     */
    public void setPeriod(Period period) {
        this.period = period;
    }

    /**
     * Returns the optional date-time at which the plan was represented as created.
     *
     * @return the supplied creation date-time, or empty when unspecified
     */
    public Optional<FhirDateTime> created() {
        return Optional.ofNullable(created);
    }

    /**
     * Sets or clears the plan creation date-time.
     *
     * @param created creation date-time, or {@code null} to clear it
     */
    public void setCreated(FhirDateTime created) {
        this.created = created;
    }

    /**
     * Returns the optional datatype reference designating the subject of intended care.
     *
     * @return the subject designation, or empty when unspecified; the subject is not owned by this plan
     */
    public Optional<Reference> subject() {
        return Optional.ofNullable(subject);
    }

    /**
     * Sets or clears the subject designation without importing or containing the subject element.
     *
     * @param subject designation to retain, or {@code null} to clear it
     */
    public void setSubject(Reference subject) {
        this.subject = subject;
    }

    /**
     * Returns the optional datatype reference designating the care-plan custodian.
     *
     * @return the custodian designation, or empty when unspecified; the custodian is not a contained child
     */
    public Optional<Reference> custodian() {
        return Optional.ofNullable(custodian);
    }

    /**
     * Sets or clears the custodian designation without importing or owning that element.
     *
     * @param custodian designation to retain, or {@code null} to clear it
     */
    public void setCustodian(Reference custodian) {
        this.custodian = custodian;
    }

    /**
     * Returns the optional contained association linking this plan to its independently existing subject.
     *
     * @return the relationship element, or empty when absent; the subject endpoint remains independent
     */
    public Optional<Association> subjectLink() {
        return Optional.ofNullable(subjectLink);
    }

    /**
     * Sets or clears the contained subject association. Its endpoint identities and direction are retained;
     * consistency with {@link #subject()} is not checked.
     *
     * @param subjectLink association element to contain, or {@code null} to clear the child slot
     */
    public void setSubjectLink(Association subjectLink) {
        this.subjectLink = subjectLink;
    }

    /**
     * Returns the optional contained association linking this plan to its independently existing custodian.
     *
     * @return the relationship element, or empty when absent; the custodian itself is not contained
     */
    public Optional<Association> custodianLink() {
        return Optional.ofNullable(custodianLink);
    }

    /**
     * Sets or clears the contained custodian association. The supplied endpoint direction and identity are
     * retained; correspondence with {@link #custodian()} is not checked.
     *
     * @param custodianLink association element to contain, or {@code null} to clear the child slot
     */
    public void setCustodianLink(Association custodianLink) {
        this.custodianLink = custodianLink;
    }

    /**
     * Returns datatype designations of the independently existing goals supported by the plan.
     *
     * @return an unmodifiable snapshot in insertion order; the goals are not contained by this composite
     */
    public List<Reference> goals() {
        return List.copyOf(goals);
    }

    /**
     * Replaces goal designations with a shallow copy of the supplied list.
     *
     * @param goals non-null list of non-null references
     * @throws NullPointerException if the list or any list entry is {@code null}
     */
    public void setGoals(List<Reference> goals) {
        this.goals = new ArrayList<>(List.copyOf(Objects.requireNonNull(goals, "goals")));
    }

    /**
     * Appends a designation of an independent goal; this does not contain or copy the goal element.
     *
     * @param goal non-null reference designation
     * @throws NullPointerException if {@code goal} is {@code null}
     */
    public void addGoal(Reference goal) {
        goals.add(Objects.requireNonNull(goal, "goal"));
    }

    /**
     * Returns contained associations linking this plan to independently existing goals.
     *
     * @return an unmodifiable snapshot in insertion order; each association is owned here, but its goal endpoint
     *         is not
     */
    public List<Association> goalLinks() {
        return List.copyOf(goalLinks);
    }

    /**
     * Replaces goal-link associations with a shallow copy of the supplied list.
     *
     * @param goalLinks non-null list of non-null association elements
     * @throws NullPointerException if the list or any list entry is {@code null}
     */
    public void setGoalLinks(List<Association> goalLinks) {
        this.goalLinks = new ArrayList<>(List.copyOf(Objects.requireNonNull(goalLinks, "goalLinks")));
    }

    /**
     * Adds a goal association as a contained relationship element.
     *
     * @param goalLink non-null association; its endpoints and direction are retained as supplied
     * @throws NullPointerException if {@code goalLink} is {@code null}
     */
    public void addGoalLink(Association goalLink) {
        goalLinks.add(Objects.requireNonNull(goalLink, "goalLink"));
    }

    /**
     * Returns activity records, each pairing a contained work process with an optional planned-activity
     * designation.
     *
     * @return an unmodifiable snapshot in insertion order; the records are values, while each record's work
     *         element is collected as a child of this plan
     */
    public List<Activity> activities() {
        return List.copyOf(activities);
    }

    /**
     * Replaces activity records with a shallow copy of the supplied list.
     *
     * @param activities non-null list of non-null activity records; each record requires a non-null work element
     * @throws NullPointerException if the list or any list entry is {@code null}
     */
    public void setActivities(List<Activity> activities) {
        this.activities = new ArrayList<>(List.copyOf(Objects.requireNonNull(activities, "activities")));
    }

    /**
     * Appends an activity record; its work process becomes a contained child during element traversal.
     *
     * @param activity non-null activity record with non-null work
     * @throws NullPointerException if {@code activity} is {@code null}
     */
    public void addActivity(Activity activity) {
        activities.add(Objects.requireNonNull(activity, "activity"));
    }

    /**
     * Returns contained composition relationships associated with planned work elements.
     *
     * @return an unmodifiable snapshot in insertion order; the relationship direction and endpoints are retained
     *         as supplied
     */
    public List<Composition> activityCompositions() {
        return List.copyOf(activityCompositions);
    }

    /**
     * Replaces activity composition relationships with a shallow copy of the supplied list.
     *
     * @param activityCompositions non-null list of non-null composition elements
     * @throws NullPointerException if the list or any list entry is {@code null}
     */
    public void setActivityCompositions(List<Composition> activityCompositions) {
        this.activityCompositions = new ArrayList<>(List.copyOf(
                Objects.requireNonNull(activityCompositions, "activityCompositions")));
    }

    /**
     * Adds a composition relationship as a contained element of this plan.
     *
     * @param activityComposition non-null composition element with endpoints and direction retained as supplied
     * @throws NullPointerException if {@code activityComposition} is {@code null}
     */
    public void addActivityComposition(Composition activityComposition) {
        activityCompositions.add(Objects.requireNonNull(activityComposition, "activityComposition"));
    }

    /**
     * Returns contained associations connecting planned work with supporting independent goals.
     *
     * @return an unmodifiable snapshot in insertion order; target goals remain independently owned
     */
    public List<Association> goalSupport() {
        return List.copyOf(goalSupport);
    }

    /**
     * Replaces goal-support associations with a shallow copy of the supplied list.
     *
     * @param goalSupport non-null list of non-null association elements
     * @throws NullPointerException if the list or any list entry is {@code null}
     */
    public void setGoalSupport(List<Association> goalSupport) {
        this.goalSupport = new ArrayList<>(List.copyOf(Objects.requireNonNull(goalSupport, "goalSupport")));
    }

    /**
     * Adds a goal-support association as a contained relationship element.
     *
     * @param association non-null association with endpoints and direction retained as supplied
     * @throws NullPointerException if {@code association} is {@code null}
     */
    public void addGoalSupport(Association association) {
        goalSupport.add(Objects.requireNonNull(association, "association"));
    }

    /**
     * Appends this plan's contained elements in stable field order.
     *
     * <p>Subject/custodian and goal associations, each activity's work process, and the activity-composition
     * and goal-support relationships are children. Goal and planned-activity {@link Reference} values remain
     * designations and are not traversed as elements. Null relationship slots are filtered by
     * {@link Element#children()} after collection.
     *
     * @param children mutable destination list supplied by the {@link Element} traversal implementation
     */
    @Override
    protected void collectChildren(List<Element> children) {
        children.add(subjectLink);
        children.add(custodianLink);
        children.addAll(goalLinks);
        activities.stream().map(Activity::work).forEach(children::add);
        children.addAll(activityCompositions);
        children.addAll(goalSupport);
    }

    /**
     * Value record pairing one contained business process with an optional designation of a planned activity.
     *
     * <p>The work process is collected by the enclosing {@link CarePlan} as a child, preserving its own
     * identity and digest. The reference does not create, contain, or resolve another element. The compact
     * constructor requires non-null work; the planned activity reference is optional. The generated component
     * accessors return the stored component values.
     *
     * @param work required {@link BusinessProcess} Element contained by the enclosing plan; it retains its own
     *        local identity and digest and has no automatic one-to-one mapping to a FHIR activity detail
     * @param plannedActivityReference optional datatype designation of an intended activity, corresponding
     *        directly to FHIR R5 {@code CarePlan.activity.plannedActivityReference}; {@code null} means no such
     *        designation is represented, and this value is not resolved or owned by the plan
     */
    public record Activity(BusinessProcess work, Reference plannedActivityReference) {
        /**
         * Creates an activity record with a required business process and optional planned-activity
         * designation.
         *
         * @param work required process Element; the enclosing plan treats it as a contained child while
         *        preserving its independent Element identity and digest
         * @param plannedActivityReference optional datatype designation corresponding to FHIR R5
         *        {@code CarePlan.activity.plannedActivityReference}; {@code null} is accepted and means no
         *        external planned-activity designation
         * @throws NullPointerException if {@code work} is {@code null}
         */
        public Activity {
            Objects.requireNonNull(work, "work");
        }
    }
}