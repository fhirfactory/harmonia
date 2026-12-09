> **Current EA operational succession (RAD-1.1.6):** This maintained contract
> is promoted under the Solution Architect's instruction to sever Legacy-RAD
> operational dependencies. Current sources and procedures are the
> [Continuum Representation](continuum-representation.md),
> [Incorporation Praxis](continuum-incorporation-praxis.md),
> [Archi workbench](../design/archimate/README.md) and
> [EA tooling](../tooling/README.md). Release-specific migration/adoption
> accounts and links labelled “Historical source” preserve decision provenance;
> they supply no current configuration, schema, source capture or authority.
> The promoted rules retain their existing precedence, qualifications and
> unresolved matters. Historical identity registers, RAD source adapters,
> publication slices and processing layouts are not current procedures.

> **RAD-1.1.5 representation:** Use the [element incorporation Praxis](continuum-incorporation-praxis.md) for current canonical Markdown placement and resource allocation. The semantic authoring and review rules below continue to govern; historical document carriers do not receive new architecture after successful ingestion.

<!-- Copyright (c) 2026 Mark Hunter. SPDX-License-Identifier: GPL-3.0-or-later -->

# Architecture Authoring and Round-Trip Praxis — Increment 2C

## Purpose and authority

This Praxis establishes how Solution Architects and authorised architecture
contributors work repeatedly with Harmonia architecture. The practical entry
point is [EA operational entry point](../tooling/README.md).
This RADS contract is the normative lifecycle authority behind that entry point.
It establishes no ingestion or reconciliation engine.

[Architecture Change Provenance](architecture-change-provenance.md) is the single
contract for durable transition evidence across all representations and agents.
Its 2026-10-20 adoption decision supersedes this Praxis's former unqualified
submission/run preservation wording. Input pins, working snapshots and detailed
processing records support active recovery, validation and unresolved matters;
they are not permanent architectural evidence by participating in this lifecycle.
Retain them while needed, including for migration dependencies. Final closure
and any separately authorised disposal follow that contract.

[Architecture Governance](architecture-governance.md)
now defines common Architecture Review and HCRL as the single final semantic
Decision Review Log for the release transition. This Praxis and the specialised
Change Review retain their specialised authoring/submission/reconciliation and
validation purposes, feeding relevant material into HCRL. Governance knowledge
requires no ArchiMate element or continuum counterpart merely through durability.
The target structure does not authorise moving this Praxis or its machinery;
existing paths and specialised semantics remain pending bounded migration.

The Solution Architect's Increment 2C task authorises this lifecycle. Existing
[repository authority](../../AGENTS.md#1-architectural-authority), accepted
decisions and the [Architectural Axioms](architectural-axioms.md) continue to govern:

| Axiom | Application to this Praxis |
| --- | --- |
| [AX-04](architectural-axioms.md#ax-04) | The governed architecture determines meaning; Archi and processing tools provide machinery. |
| [AX-14](architectural-axioms.md#ax-14) | Working state, submission, architectural acceptance, execution and publication remain distinct, as do semantics and presentation. |
| [AX-15](architectural-axioms.md#ax-15) | Interrupted processing preserves evidence and uncertain effects; a failure does not prove that no mutation occurred. |
| [AX-17](architectural-axioms.md#ax-17) | Proposed or unknown architecture stays distinguishable from accepted architecture; missing meaning returns for adjudication. |

This applies those axioms without changing subsystem responsibilities or runtime
boundaries. Detailed governance remains in its existing contracts:

| Increment | Question answered | Authority |
| --- | --- | --- |
| 2C | How do I work with Harmonia architecture? | This lifecycle and its practical entry point. |
| 2A | How are submitted architectural changes reviewed and authorised? | [Executable Ingestion Change Review](archimate-ingestion-change-review.md), including dispositions, instructions, dependencies and processing evidence. |
| 2B | How are authorised architectural changes interpreted, represented, organised and published? | [Ingestion and Publication Semantics](archimate-ingestion-publication-semantics.md). |

## Reusable engineering mechanism — 2026-10-20

The [ArchiMate Round-Trip Engineering Praxis](archimate-round-trip-engineering-praxis.md)
now establishes the repository-discoverable engineering stages, two-trigger
vocabulary, review/application checkpoints and framework responsibilities for
this lifecycle. Its current containment and submitted-View preservation rules
qualify older general wording below. This is governed agent execution through
shared tools; historical bounded reconcilers are not a universal automatic engine.

## Working model and representations

**The Harmonia repository is the governed architecture system of record.**
Markdown RADS are its governed textual architecture source. Archi is the
interactive architecture workbench. ArchiMate Open Exchange XML is the interchange
mechanism between the repository and that workbench. LaTeX RAD is a publication
representation, with the normal direction `Markdown RAD -> LaTeX RAD -> publication
output`; it supplies no alternative architecture authority or reverse-authoring
path. Governed projection metadata retains its existing subordinate role.

Architects may consume and review architecture through these representations
and other governed projections. None becomes a competing architecture repository.
An incoming Archi model proposes changes to repository-held architecture; merely
existing in Archi confers no governed standing.

## Terms that must remain distinct

| Term | Meaning |
| --- | --- |
| **Architecture Release** | The governed repository release identifier controlled by the [release policy](architecture-release-policy.md) and root [release authority](../../architecture-release.json). This Praxis changes no increment rule. |
| **Publication** | Production of coherent governed architecture representations after the applicable reconciliation, validation and publication gates. |
| **Published Baseline** | A specific governed publication from which architectural work may safely proceed, identified by its publication/release and exact artefact provenance. |
| **Authoring Iteration** | Mutable architect working state derived from exactly one identifiable Published Baseline, ending at deliberate Submission. It may contain progressive edits and multiple Archi saves; it is not an Architecture Release. |
| **Submission** | The explicit handover of one completed Authoring Iteration to governed ingestion. Submission closes that Authoring Iteration. |
| **Change Review** | The Increment 2A governance transaction in which detected architectural proposals are decomposed into independently adjudicable Change Requests and adjudicated. |

```text
save != submission
submission != acceptance
acceptance != reconciliation
reconciliation != publication
authoring iteration != architecture release
```

## Begin from a published baseline

For editing in Archi, the architect SHALL obtain and import the current applicable
published Harmonia Open Exchange model and confirm the specific baseline/release
before authoring. Use the [current publication entry point](../README.md)
and its publication/inspection evidence. A root release increment alone is not
proof that a corresponding exchange package or new Published Baseline exists.
Do not choose an arbitrary old Archi working file when a newer applicable governed
publication is available. If the applicable publication cannot be established,
raise that uncertainty before starting governed work.

The originating baseline/release and exact published artefact SHALL remain
identifiable throughout the iteration and submission. Retain its source locator
and provenance so the prescribed review can pin the exact baseline hash. Keep
ordinary working copies/backups as needed; they are working state and carry no
independent authority. Exactly one baseline underlies each iteration.

## Author architecture progressively

> Architect authors architecture; Harmonia machinery authors governance machinery.

During an Authoring Iteration, the architect MAY experiment, edit progressively
and save repeatedly. Intermediate saves and autosaves are working state. They
neither submit the iteration nor create a release or governed architecture.

The architect normally authors appropriate native ArchiMate element types,
meaningful native Names, applicable authorised Harmonia `[xxx]` qualifiers,
intended semantic relationships, useful architectural Views and review layouts,
and other architect-owned content already permitted by governance. Use
[2B recognition and naming rules](archimate-ingestion-publication-semantics.md#recognition-classification-and-published-names)
for qualifier/type compatibility; brackets alone grant no classification.

Routine authoring SHOULD NOT require manual manufacture or maintenance of
Canonical IDs, derived `displayName`, `friendlyName` or `canonicalName`, derivable
machine-governed classification metadata, generated relationship navigation homes,
deterministic publication Views or repository processing artefacts. Authorised
machinery supplies these under [2B metadata rules](archimate-ingestion-publication-semantics.md#author-supplied-information-and-machine-governed-metadata)
and existing [identity/naming governance](canonical-identity-and-naming.md), after
the necessary architectural acceptance and resolution of semantic inputs.
Architects MAY inspect machine-governed metadata. This division of labour does
not authorise deletion or alteration of established governed identities.

### Express semantic intent explicitly

Ease of authoring does not remove responsibility for architectural meaning.
Where intended architecture depends on a semantic relationship, the architect
SHOULD explicitly author that relationship as appropriate: Composition,
Realization, Serving, Flow or another valid ArchiMate relationship, with intended
endpoints and direction. Native validity and Harmonia meaning remain subject to
the existing [relationship profile](archimate-model-mapping.md#5-relationship-profile-and-direction)
and adjudication. This Praxis creates no new interpretation of those types.

Folder placement, View nesting and diagram geometry do not substitute for
semantic relationships. Ingestion SHALL NOT be relied upon to infer architecture
never expressed. Where the appropriate meaning is genuinely unknown, preserve
and explain the uncertainty for review rather than invent an edge to make
processing succeed.

### Apply the Definition-to-Accountability pattern

> **Accepted source succession:** [HCRL 1.1.33/001, DR-1](../design/register/1.1.33/hcrl-1.1.33-001.complete.md#dr-1).

Use the five-stage progression as reusable guidance when deriving Information
Concepts from the semantics of a domain.

| Stage | Question for the model |
| --- | --- |
| Definition | What kind of service or work is permitted, and under which constraints? |
| Contextualisation / Binding | How does the definition apply in a particular context? |
| Fulfilment | What undertaking or delivery occurred? |
| Outcome | What result, change or other consequence was established? |
| Accountability | What evidence supports accounting for or assessing fulfilment or outcome, where that responsibility is established? |

Where the domain establishes distinct concepts, model their independent
identity, authority, lifecycle, cardinality and provenance. Preserve these
distinctions when selecting a representation. A state field alone cannot
express distinct Information Concepts. Combine or omit stages where the
domain semantics warrant it. The progression requires no five-stage instance,
universal multiplicity, lifecycle, provenance schema or accountability record.

A definition describes the permitted semantic space. As applicable, it
specifies participants and qualifications, allowed inputs and parameters,
prerequisites, indications and contraindications, supported relationships
and composition, expected outputs and completion criteria. Bind contextualised
or fulfilment instances to the governing definition by reference, including
its version and namespace, without replicating the whole specification.

Apply the [Q-10 disposition](../design/review/1.1.5/hcrl-1.1.5-002.pending.md#applied-reconciliation-and-final-residual-boundary)
as accepted through [Architecture 1.1.7, DR-1](../design/register/1.1.7/hcrl-1.1.7-001.complete.md#dr-1).
A stage label does not establish a concept, instance correspondence, native
relationship, provider contract or owner. Information responsibility follows
the established Capability, Function or Process. Capturing a result or
completing work does not, by itself, establish accountability or independent
assurance. Universal Delivery and Outcome ownership and the Accountability
intersection with `ReportedTask` remain unresolved.

### Evaluate strategic logical component boundaries

> **Accepted source succession:** [HCRL 1.1.32/001, DR-1](../design/register/1.1.32/hcrl-1.1.32-001.complete.md#dr-1).

Assess a proposed strategic logical component boundary by its architectural
responsibility. Consider its coherent purpose, cohesion of responsibilities,
authority over information, state and decisions, use of reusable capabilities
without duplicating ownership, explicit exclusions and ability to survive
substitution of implementation technology. Representation, standards, framework,
packaging and storage choices do not determine the boundary or transfer
responsibility. A successful boundary assessment does not establish a runtime
allocation, a native relationship or approval of an application realisation.

### Apply Step B capability and information traceability

> **Accepted source succession:** [HCRL 1.1.34/001, DR-1](../design/register/1.1.34/hcrl-1.1.34-001.complete.md#dr-1).

This method governs authorised Step B derivation and assessment. It retains
the bounded A4 decision: the reconstructed candidate was sufficiently faithful
for traceability. A4 does not establish final Solution Architecture, upstream
coverage or MVP. B2.1 records only the approved L1 and six L2 enablement
relationships at their original endpoints. It supplies neither a separate
B1 PASS nor authority to commence B2.2. The [B2.1 record](../../docs/markdown/05-information-systems-architecture/traceability/b2-1-individual-care-delivery-health-information-access.md)
and [worked example](../../docs/markdown/05-information-systems-architecture/traceability/health-information-access-worked-example.md) retain their original scope.

#### Harmonia Function, Service and Process definitions

These are the cross-view definitions adjudicated for B1. Domain-specific
responsibility and exposure rules continue to apply. Function size and external
exposure do not determine its type. A Service may use Functions directly,
Processes, or both. Existing owning Capability/Feature rules and [current
Capability framing](capability-feature-profile.md#bec-composition-hierarchy) govern
without establishing a mandatory Service → Process → Function hierarchy.

<a id="step-b-function-definition"></a>

> A **Function** is a mechanism that moves the state of information, or the state
> of a capability concern as a whole, from one status to another. A Function may
> operate over a small, medium or large concern. Its architectural meaning
> derives from what it does to or within the capability, not from what it exposes
> externally.

A Function answers **what change is effected?** Function accountability concerns
achievement of the defined state transition. Function size does not determine
whether something is a Function.

<a id="step-b-service-definition"></a>

> A **Service** is a mechanism through which a client interacts with a capability
> to request change, request information, or be informed of change. A Service
> represents the interface between the capability and its client and operates
> according to a Service Contract. A Service may use one or more Functions and/or
> Processes to fulfil that contract.

A Service answers **what can the client ask for, obtain, or be informed about?**
Service accountability concerns fulfilment of the **Service Contract**. A Service
may use Functions directly, Processes, or both; a Function need not be exposed
through a Service.

<a id="step-b-process-definition"></a>

> A **Process** is an ordered chain of Functions used to realise a complex
> change. A Process provides a convenient mechanism for decomposing, structuring
> and managing change that would otherwise be difficult to understand or control
> as a single Function. A Function may itself require one or more Processes where
> the change for which that Function is responsible requires further decomposition.

A Process answers **how is a complex change decomposed and coordinated?**
Process accountability concerns progression and coordination of its constituent
Functions. Function and Process may be recursively composed:

```text
Function
   └── may require → Process
                       ├── Function
                       ├── Function
                       └── Function
                              └── may require → Process
```

A Business Process applies this meaning to progressing Business behaviour within
an owning Capability or Feature responsibility boundary. There is no mandatory
Service → Process → Function hierarchy.

#### Governing concepts and rules

[Metabolē](../continuum/business/business-object/c34b4929f71946708d37dbe6c1da920a.md) governs ActivityContext, additive
progression, provenance and architectural Realisation. The rules below apply
those existing semantics to traceability. They remain subject to the
[Architectural Axioms](architectural-axioms.md).

<a id="b1-r01"></a>

#### B1-R01 — Dual Anchor

Traceability SHALL begin from both **Business Capability**, representing why
enterprise support is required, and **Business Enabling Capability**, representing
what reusable enabling capability Harmonia provides. Their architectural purposes
SHALL remain distinguishable. Existing upstream names/identities and unresolved
ancestry SHALL be preserved; neither anchor may be manufactured to fill a view.

<a id="b1-r02"></a>

#### B1-R02 — No Layer Skipping

Traceability SHALL preserve meaningful intermediate reasoning through enabling
capability, Service/Function, Information and application responsibility. A direct
Capability → Application Component mapping MAY be derived for reporting or
navigation; it SHALL NOT replace that reasoning. This does not require every
individual trace to visit every possible graph node.

<a id="b1-r03"></a>

#### B1-R03 — Information Relationship Semantics

Function/Information traceability SHALL distinguish at least:

| Relationship | Meaning |
| :--- | :--- |
| **Requires** | Information that must be available for a Function to perform its state transition correctly but upon which the Function is not necessarily acting as the subject of that transition. |
| **Consumes** | Information upon which the Function **semantically acts** while performing its state transition. |
| **Produces** | Information established by the Function as a consequence of that state transition. |

`Consumes` denotes semantic action; it does not imply destructive removal from
the progressing information. Information merely carried within a Metabolē does
not thereby become `requires` or `consumes` information for every Function.

<a id="b1-r04"></a>

#### B1-R04 — Function Semantics

Use the canonical [Function definition](#step-b-function-definition).
Identify the defined state change and its bounded concern, irrespective of size
or external exposure.

<a id="b1-r05"></a>

#### B1-R05 — Service Semantics

Use the canonical [Service definition](#step-b-service-definition).
Identify what the client can request, obtain or be informed about, and the
governing Service Contract.

<a id="b1-r06"></a>

#### B1-R06 — Process Semantics

Use the canonical [Process definition](#step-b-process-definition).
Primary Information traceability SHALL remain with the Function responsible for
the information interaction. Process-level views MAY aggregate Function
relationships for navigation/analysis; they SHALL NOT replace Function-level
traceability.

<a id="b1-r07"></a>

#### B1-R07 — Semantic Independence from Modelling Frameworks

Harmonia architecture definitions govern Service, Function and Process meaning.
External modelling frameworks may represent them where useful; framework
semantics SHALL NOT redefine their Harmonia meaning. Use framework concepts where
they accurately express Harmonia relationships, including architectural
**Realisation** between Metabolē and Pragma/Pylai.Diadromí.

<a id="b1-r08"></a>

#### B1-R08 — Accountability

Service, Function and Process definitions SHALL be sufficiently bounded to assign
meaningful accountability:

| Construct | Accountability |
| :--- | :--- |
| Service | Fulfilment of the Service Contract. |
| Function | Achievement of the defined state change. |
| Process | Progression and coordination of constituent Functions. |

<a id="b1-r09"></a>

#### B1-R09 — Additive Metabolē Progression

Service fulfilment MAY progress through a Metabolē carrying governing Context and
accumulated information associated with fulfilment of the Service Request.
Functions operate upon information relevant to their state transition and add
resulting information. Information established by preceding Functions remains
available to subsequent Functions, subject to applicable information-management,
security and lifecycle constraints.

<a id="b1-r10"></a>

#### B1-R10 — Function Information Accountability

Presence within a Metabolē SHALL NOT imply that every Function consumes, requires
or is accountable for that information. Traceability SHALL identify only
information relationships material to the Function's defined state transition.

<a id="b1-r11"></a>

#### B1-R11 — Derivation Provenance

A progressing Metabolē SHALL retain sufficient provenance/derivation to establish
the derivation of accumulated information and its relationship to the originating
activity/request. Provenance / derivation ≠ Audit Evidence ≠ Assurance Evidence.
Kleio audit and Dokimasia assurance responsibilities SHALL NOT transfer into
Metabolē.

<a id="b1-r12"></a>

#### B1-R12 — Metabolē Realisation

Metabolē is the conceptual Information Architecture construct for bounded
information progression through change/activity. Concrete constructs may realise
it within their architectural domains. Explicit current realisations are
**Pragma** and **Pylai.Diadromí**, as established in the
[canonical Realisation relationship](../continuum/business/business-object/c34b4929f71946708d37dbe6c1da920a.md#metabole-architectural-realisation).
Realisation does not imply a common runtime type, lifecycle, persistence or
application-management responsibility.

#### Traceability graph

Step B uses a graph, not a rigid 1:1 hierarchy:

```mermaid
flowchart TD
    BC["Business Capability"] -->|"enabled-by"| BEC["Business Enabling Capability"]
    BEC -->|"provides"| S["Service"]
    BEC -->|"performs"| F["Function"]
    S -->|"fulfilled-by"| F
    S -->|"may use"| P["Process"]
    F -->|"may require"| P
    P -->|"chains Functions"| F
    F -->|"requires"| I["Information"]
    F -->|"consumes"| I
    F -->|"produces"| I
    I -->|"managed / realised through"| AR["Application Responsibility"]
    AR -->|"realised by"| AC["Application Component"]
```

The graph is a reasoning shape, not a claim that these are all the same
relationship type. Information/application responsibility relationships must
state the relevant responsibility; information use alone does not allocate
ownership. Service/Function/Process identities and relationships remain bounded
by their owning capability responsibility.

Not every Function is exposed by a Service; not every Function needs a Process.
A Service may use Functions and/or Processes. Capabilities may relate many to
many; a Function may have multiple Information relationships; multiple
application responsibilities/components may collaborate in realising a
capability. No trace must pass through every node.

For subsequent passes, retain source references, relationship type and rationale,
the relevant bounded state change/contract/progression, and the standing of each
relationship. Record unresolved relationships explicitly under AX-17. A derived
component summary must remain navigable back to this reasoning. These recording
requirements establish a method, not a B2 mapping or a new identifier scheme.

<a id="capability-enablement-semantics"></a>

#### Capability-enablement semantics

`enabled-by` expresses a **material capability-enablement relationship**. It
does not transfer Business Capability accountability to the Business Enabling
Capability. It does not mean every runtime exercise of the Business Capability
must invoke the Business Enabling Capability. Capability traceability SHALL NOT
be treated as a mandatory runtime dependency model.

For B2.1, Health Information Access enables governed access to relevant health
and care information; it does not interpret, judge, plan, authorise or perform
clinical care. Information access does not itself confer authority to act on
that information. The [B2.1 record](../../docs/markdown/05-information-systems-architecture/traceability/b2-1-individual-care-delivery-health-information-access.md)
holds the approved L1 and six L2 relationships and their rationales.

The canonical Domain02 rules govern capability/context distinction:

- [B2-R05 — Capability Is Independent of Care Delivery Context](capability-feature-profile.md#b2-r05).
- [B2-R06 — Context Independence Test](capability-feature-profile.md#b2-r06).

<a id="b2-r07"></a>

#### B2-R07 — Health Information Access Scope

Health Information Access enables governed access to information concerning an
individual's health, clinical state, care intent, care delivery and health
outcomes. It does not represent general-purpose access to operational,
workforce, financial, corporate or service-resource information merely because
such information may be relevant to healthcare activity.

| Information concern | Capability boundary |
| :--- | :--- |
| Individual clinical / health / care information | Health Information Access |
| Operational / workforce / financial / corporate / service-resource information | Appropriate other enabling capability |

This scope rule preserves the conceptual distinction without resolving every
edge case or assigning additional enabling-capability relationships.
`Health Information Access` here denotes the enabling scope adjudicated for
B2.1. The [historical capability identity](../continuum/strategy/capability/cc253aea3c5f489da0502df74dde1669.md) has
[replacement-scope correspondence](../continuum/strategy/capability/43146a505617462f96c38459b465bcf1.md) to E02.01
Governed Information Access under [Architecture 1.1.20, DR-4](../design/register/1.1.20/hcrl-1.1.20-001.complete.md#dr-4).
That correspondence does not establish complete equivalence or transfer the B2.1
relationship set to current catalogue endpoints. B2-R07 establishes no new
constraint on the full scope of E02.01.

#### Application responsibility restraint

The [worked example](../../docs/markdown/05-information-systems-architecture/traceability/health-information-access-worked-example.md) validates
Function-level information semantics without premature allocation. Later Step B
passes establish application realisation traceability against the accepted
candidate. Existing responsibilities remain:

| Responsibility | Existing owner |
| :--- | :--- |
| Context and Pragma management | Mneme |
| Authoritative persistence/search management | Mnemosyne |
| Authorisation decisions and enforcement | Themis |
| Definitions, models and nomenclature | Calliope |
| Audit information | Kleio |
| Assurance | Dokimasia |
| External interoperability | Pylai |

The six example Functions are not six components or six new Services.
Metabolē establishes no common manager. Existing detailed deferrals remain.
B2.1 records capability enablement only; it adds no application allocation and
does not commence B2.2.

### Model information assembly, projection and membership

<a id="assembly-view-semantics"></a>

#### Information Assembly and Information View

> **Information Assembly**: A governed semantic composition of independently meaningful Information Concepts assembled under explicit business rules for a defined operational or clinical purpose.
>
> **Information View**: A purpose- or consumer-oriented projection of information from one or more Information Concepts or Assemblies tailored for a specific actor, role, presentation display, or external integration contract.

> **Assemblies and Views SHALL NOT acquire originating authority over their constituent information merely through composition, aggregation, or presentation.**

- Every clinical or demographic fact within an assembly or view retains its **original Information Authority**, **original Information Responsibility**, and **original Provenance**.
- An assembly owns only the *governance rules and metadata of the composition itself* (e.g. assembly snapshot timestamp, inclusion criteria applied, correlation algorithm version).
- A view owns only the *presentation projection configuration* (e.g. field selection, sorting, redaction masks, display templates).

The canonical [Information Unit](../continuum/business/business-object/10284034c8534b639284386b064f2c54.md) defines the governed information
management boundary. Structured, composite or related Content does not redefine
Assembly or View. Composition or projection alone establishes neither an
Information Unit nor acceptance of management responsibility. No Assembly/View
to Information Unit mapping follows.

<a id="assembly-lifecycle"></a>

#### Assembly and constituent lifecycles

1. **Independent Lifecycle Progression**: An assembly instance (e.g. an active `Encounter Context`) has an operational lifecycle that progresses independently of the lifecycles of the entities it binds (e.g. the patient, the attending doctor, or the physical bed).
2. **Dynamic Aggregation vs. Static Snapshot**:
   - **Dynamic Assembly**: Continuously evaluates constituent facts to reflect the current active state across the HIE.
   - **Historical Snapshot / Document Assembly**: Freezes constituent facts at a specific moment in time (e.g. a *Clinical Discharge Summary* assembly) for legal non-repudiation.
3. **Fail-Closed Privacy Projections**: When projecting an assembly into an Information View for a specific consumer, privacy directives and access control policies (governed by *Client Privacy* and *Health Information Control*) must be evaluated at projection time.

The canonical [Search Result Set](../continuum/business/business-object/b683ae87c72a4c16aba948a4b8cb0998.md) governs ordinary
Harmonia-managed search. Its metadata records membership by Information Unit
Version reference without copying member content. Snapshot, export, document
generation, archival and transmission packaging are separate semantic acts.

<a id="collection-membership"></a>

#### Collection membership and containment

A common failure mode in domain modelling is conflating **Collection Membership** with **Containment / Composition**. Harmonia enforces a strict semantic boundary:

> **Containment and Collection Membership are distinct relationship semantics represented through the common Information Relationship pattern.**
> **Collection Membership does not imply containment, hierarchy, composition, or ownership unless the semantics of that Collection explicitly establish it.**
>
> $$\text{Containment} \neq \text{Membership}$$

This rule preserves the common Information Relationship semantics. It supplies
neither a native ArchiMate edge nor a TopicMask containment rule.

### Apply the Business clinical-work integration boundary

This is the Business Architecture specialisation of [AX-18](../continuum/motivation/principle/architectural-axiom/b8cafe3cf5904d2bb9a9767260fddf78.md).
The clinical and operational responsibilities remain distinct at this layer.

<a id="clinical-operational-privilege"></a>

#### Clinical and Operational Privilege

**Clinical Privilege** concerns whether a practitioner is authorised/credentialed to undertake applicable clinical activity. **Operational Privilege** concerns whether an actor is authorised to undertake applicable operational activity. They are distinct responsibilities; an activity may require both.

Practitioner Role information may contextualise or contribute to a privilege determination, but Practitioner Role Resolution establishes neither Clinical Privilege nor Operational Privilege. These distinctions do not allocate new Roles, Services or policy mechanisms.

<a id="clinical-work-integration"></a>

#### Clinical-work integration and progression

**Harmonia may integrate and coordinate around clinical work; it does not thereby manage clinical work.** It may exchange work information, receive externally established requirements, route operational activity, observe progression, coordinate Harmonia-managed consequences and apply established qualification, privilege and policy constraints. It SHALL NOT thereby determine clinical work, manage clinical handover, acquire clinical allocation or decision authority, own clinical worklists or assume EMR workflow ownership. Information assembly for handover is distinct from performing or managing the handover.

Clinical facts retain their originating authority when consumed by patient-flow, capacity or discharge coordination. Clinical progression and operational patient progression SHALL remain distinct. A clinical/professional clearance may affect discharge readiness without the operational consumer acquiring authority to establish that clearance. Clinical Privilege and Operational Privilege retain the [established distinct meanings](#clinical-operational-privilege).

Harmonia terminology remains **Work Order = human doing**, **To Do = human review/update/approval**, and **Task = synthetic task**. External work/task vocabulary does not redefine Harmonia Task. Coordination of a To Do supports an authorised review or approval; it does not confer clinical-work management authority.

### Qualify Strategy constructs

<a id="strategic-qualification"></a>

The [Capability and Feature profile](capability-feature-profile.md) governs
current Capability/Feature classification and ancestry. Use technical enablement
lenses as cross-cutting evaluation criteria for realisation. A lens is neither a
peer Business Enabling Capability nor an alternative Enterprise Capability.
Review enduring responsibility independently of the mechanism that realises it.

#### Technology substitution

To maintain enduring architectural documentation and prevent transient software products from masquerading as capabilities, Harmonia applies the **Technology-Substitution Test**:

$$\text{\bf Question: } \text{\it "If the named product, protocol, programming language, or deployment mechanism were replaced tomorrow, would the capability still exist?"}$$

- **If YES**: It represents an enduring capability or technical enablement lens.
- **If NO**: It is a technology realization, concrete software product, or transient implementation detail.

A positive result alone does not distinguish a Capability from a lens or
classify a native element. Use established identities and responsibility tests.

#### Courses of Action

Derive the technology-neutral approach from established Drivers, Goals, Business
Outcomes or Axioms and applicable reusable Capability responsibilities.

Every proposed Course of Action must satisfy five mandatory quality criteria:

1. **Motivational Traceability**: Explicitly addresses one or more strategic Drivers, Goals, Business Outcomes, or Architectural Axioms in the [current authoritative register](architectural-axioms.md), including AX-17 as the authority and explicit-uncertainty guardrail.
2. **Capability Influence**: Materially shapes how Enterprise Capabilities within their established scopes are configured, scoped, and delivered.
3. **Technology Invariance**: Remains valid, meaningful, and binding even if underlying software libraries, databases, or runtime platforms are replaced.
4. **Architectural Breadth**: Spans more than a single component implementation decision, establishing broad platform-wide architectural direction.
5. **Downstream Direction**: Provides actionable architectural constraints and guidance for downstream execution domains (Domains 03 through 13).

A product selection, deployment step or implementation mechanism alone does not
qualify. The test supplies no new Course of Action or Capability relationship.

#### Strategic Resource significance

A Strategic Resource is an asset whose own enduring strategic significance
enables Harmonia's capabilities or courses of action and whose absence would
materially impair that mission.

To adjudicate whether a candidate asset qualifies as a Domain 02 Strategic Resource, Harmonia applies a formal qualification test:

> **The Strategic Significance Test:**
> *"If this asset disappeared or became unavailable, would Harmonia's strategic ability to realise its intended capabilities or Courses of Action materially change?"*

[Continuum Representation](continuum-representation.md) governs native placement.
The historical Domain-placement tree is evidence of the earlier modelling view.

### Qualify Business participants and behaviour

<a id="actor-role-qualification"></a>

The seven Business Actor categories are Person, Group, Organisation,
Organisational Unit, Government / Regulatory Body, System and Device. A
Government / Regulatory Body is used when an identifiable participating
organisation needs a BusinessActor facet. A reference to an external authority
alone does not require an Actor. Q-03 preserves existing Actor and Role
identities and the participation test. A Person is an individual human. A Group
is a collective with a shared purpose or common structure outside the categories
of incorporated Organisation and formal Organisational Unit. An Organisation is
a formally constituted entity. An Organisational Unit is a defined subdivision.
A System is an autonomous external software participant and a Device a physical
clinical instrument or appliance participating directly. These classifications
supply no Actor instances, identities or automatic Role bindings.

#### 3.1 Actor vs. Role Demarcation
- An **Actor** defines *who or what* exists (e.g., `Person`, `Organisation`, `System`).
- A **Role** defines *in what capacity* the actor acts (e.g., `Patient`, `Clinician`, `InformationSupplier`).
- Actors fulfil Roles; an Actor must **never** be conflated with the Role it fulfils.

#### 3.2 External Systems vs. Internal Application Components
- **System and Device as Business Actors**: External software applications (e.g., `ACT Pathology LIS`) and clinical appliances (e.g., `Bedside Monitor`) are legitimate Business Actors when they autonomously initiate or receive business interactions.
- **Internal Harmonia Components are NOT Business Actors**: Internal software modules, pipelines, queues, or databases (such as ingress gateways, persistence engines, or workflow coordinators) are implementation mechanisms that realise capabilities. They **must never be modelled as Business Actors**.

<a id="business-behaviour-qualification"></a>

Describe Business behaviour within its established owning Capability or Feature
responsibility. The five healthcare contextual views are navigation. Unresolved
ancestry, tier or structural code does not prevent bounded derivation from an
established owner, and the view supplies no ownership or identity. A Feature
association requires material semantic realisation. Shared subject matter, Role,
information or clinical purpose alone supplies no association. When unestablished,
record the Feature association as unresolved and preserve the established owner.

Use the [cross-view definitions](#step-b-function-definition) with their
respective accountability. Exposure requires an identifiable consumer outside
the owning responsibility boundary and creates no transfer of the underlying
Function or information. Neither a Function nor a Feature mechanically requires
a corresponding Service. Record information responsibility where material.

Role, Actor, Function, Service, Interaction, Collaboration and Process relationships SHALL be established where they materially explain responsibility, participation, exposure, collaboration or Business progression. Their absence alone does not establish missing architecture. Exhaustive Function-to-Role, Function-to-Service, Interaction-to-Service or Actor-to-Function matrices are not required.

A Service dependency requires consuming behaviour that needs behaviour actually exposed by that Service. Related information or subject matter is insufficient. Capability dependency, Service consumption, Interaction participation and Collaboration involvement SHALL retain their distinct types and meanings. Descriptive or abbreviated references do not create aliases. An unestablished element or relationship SHALL remain explicitly unresolved; no replacement dependency is inferred.

<a id="business-process-qualification"></a>

#### Process justification, ownership and consistency

> **Model a Business Process where ordered Function decomposition is material to
> understanding, structuring or managing a complex Business change and its
> progression.**

Meaningful states, dispositions and outcomes may justify that decomposition.
Not all Functions require a Process. Search, lookup, mapping, verification or
presentation labels alone neither establish a Process nor exclude one where
the bounded change requires decomposition. Primary Information traceability
remains with the responsible Functions; Process-level aggregation does not
replace it. Existing named Business Processes and responsibility boundaries are
preserved; this rule creates no new catalogue entry.

##### 4.2 Cross-Capability Process Guardrail
If a proposed Business Process appears to span multiple Capability responsibility boundaries:
1. Examine whether the process has been scoped incorrectly (conflating independent sequential activities with a single process); or
2. Examine whether an architectural responsibility is missing or misassigned.

**Cross-capability processes must never be used to erase or blur Capability ownership boundaries.** Cross-boundary coordination is achieved via event notifications and service invocations between bounded capabilities.

##### 4.3 Behaviour and Process Consistency

A Business Process may elaborate progression for a defined activity within its owning Capability or Feature without reproducing the Behaviour stage list. It SHALL preserve established responsibility, ownership, authority boundaries and supported obligations. Scoped applicability, compound checkpoints and alternative dispositions SHALL remain explicit; additional Process detail SHALL NOT silently become a universal requirement or redefine owning responsibility.

Omission of a Process checkpoint from a Behaviour summary does not invalidate that checkpoint; omission of Behaviour responsibility from a Process does not remove that responsibility. Stage-count equality is not required. Greater Process detail does not override established responsibility.

Illustrations do not establish transitions. Show material uncertainty about
outcomes, terminal behaviour or post-completion relationships in the text and
the relevant diagram, under [AX-15](architectural-axioms.md#ax-15). This supplies no universal
indeterminate Process state.

### Model Information Concepts and Relationships

<a id="information-modelling-guardrails"></a>

The numbered Domain04 guardrails follow. Apply them to conceptual models,
relationships and downstream derivation. Information Unit-specific constraints
retain their distinct scope in the [Information Unit](../continuum/business/business-object/10284034c8534b639284386b064f2c54.md).

1. **Business meaning precedes representation.** Derive each Information Concept
   from established business meaning and responsibility. Syntax, wire payload
   and storage do not determine meaning.
2. **FHIR independence.** Boundary standards retain their native meaning under
   [AX-02](architectural-axioms.md#ax-02) and [AX-03](architectural-axioms.md#ax-03). FHIR resource boundaries and
   profiles do not define Harmonia's Information Concepts.
3. **No class or schema conflation.** Keep Information Concept, Application Data
   Object, FHIR Resource, persistence entity, Java Class, database table and
   API payload distinct. Do not introduce implementation attributes or storage
   definitions in a Concept.
4. **Shared physical mapping.** An Information Concept may have multiple
   representations. Distinct Concepts may share physical storage or machinery
   while retaining their conceptual meaning. The Business Work Order, To Do
   and Synthetic Task meanings remain distinct. The generic Task family can
   represent their work without imposing Information Architecture subclasses.
5. **Structural similarity.** Shared attributes establish no semantic identity
   where meaning, lifecycle or responsibility differs.
6. **Bounded ownership.** Apply the [Business-to-Information trace](#business-to-information-traceability)
   to Concepts for which Harmonia claims responsibility. Representation of
   referenced, consumed, contextual or externally authoritative Concepts
   confers no ownership.
7. **Non-transfer by operation.** Access, query, transport, cache, index,
   coordination, transformation, presentation and persistence do not in
   themselves transfer responsibility or originating authority.
   [AX-06](architectural-axioms.md#ax-06) and [AX-18](architectural-axioms.md#ax-18) control explicit authority.
8. **Role boundary.** A Relationship Role is local to an Information
   Relationship. It does not create or imply a Business Role and does not
   establish that an Actor holds one. Healthcare Subject is an entity/subject
   context distinct from the Patient Business Role.
9. **Containment versus membership.** Apply [the maintained distinction](#collection-membership)
   and [qualified containment](#qualified-information-containment). The
   TaskOutcome constraint excludes recursive outcome containment. TaskOutcome
   references participating undertakings and contains Task Completion Metadata
   and contains/represents Task.Output(s). General containment supplies no
   aggregation hierarchy or detailed metadata/output structure.
10. **Forward authoring.** Apply the [forward and authority rules](#information-relationship-pattern).
11. **Distinct semantic stages.** Definition, Contextualisation, Fulfilment,
    Outcome and Accountability are distinct semantic concerns with independent
    identities, authority and lifecycles where established. Task archetype,
    work instance, undertaking and outcome retain distinct meanings. Preserve
    ActionableTask ExecutionConcurrency, OutcomeConcurrency.Mode and
    Outcome.OutputRules.Mode as orthogonal. TaskOutcome identity, additional
    cardinality and lifecycle matters, and ReportedTask accountability remain
    unresolved where reserved.
12. **Granular authority.** Bind originating or attesting authority to
    individual assertions and relationships where their meaning requires it.
13. **Concept-specific lifecycles.** Lifecycle must reflect the Concept's
    authentic progression. An undertaking's execution state does not by
    itself establish satisfaction or completion of its ActionableTask.
14. **Assemblies preserve authority.** Apply [Assembly and View semantics](#assembly-view-semantics)
    and their [lifecycles and projection rules](#assembly-lifecycle).
15. **Preserve multi-party meaning.** Use the [Relationship pattern](#information-relationship-pattern)
    where lossy binary relationships would erase contextual or N-ary meaning.
16. **No speculative Concepts.** Justify a Concept with established business
    requirements, behaviour or information responsibility. A downstream
    representation, standard or product is insufficient authority.

The general [Information Concept characteristics](#information-concept-characteristics)
apply where architecturally or clinically meaningful. They supply no universally
populated schema.

Harmonia governs observable information according to the established semantics
of its own constructs. Encapsulated domain content supplies no intrinsic domain
comprehension. Optional interpretation by developer-defined Ergo logic supplies
no new architectural authority. See the [Information Unit](../continuum/business/business-object/10284034c8534b639284386b064f2c54.md)
and [Ergo](../continuum/application/application-component/49c9eb2bef0c47b8b5328621d5fc5479.md).

<a id="information-concept-characteristics"></a>

#### Concept identity, classification and characteristics

An Information Concept is an identifiable unit of governed business meaning.
Entity, Activity, Event, Assertion, Relationship, Definition, Collection and
Assembly are semantic categories. A Concept may combine their characteristics
where meaningful. The categories supply no inheritance tree, native
classification or instance. Activity information represents an undertaking.
An Event is an instantaneous, immutable occurrence represented as information.
Use [Assembly and View semantics](#assembly-view-semantics) for compositions
and projections. A Collection groups Concepts under common criteria subject
to the [membership rule](#collection-membership).

| Characteristic | Semantic test |
| --- | --- |
| Identity and reference | Preserve the conceptual instance across changes to attributes, states or representations. More than one business identifier may bind to that instance. |
| Classification | Apply meaningful clinical, operational and legal dimensions independently. |
| Relationships | Use the forward [Information Relationship pattern](#information-relationship-pattern). |
| Responsibility | Identify established owning responsibility where Harmonia claims it. Use, custody or representation leave that allocation intact. |
| Authority | Distinguish originating and attesting authority from custody and link the authority to the relevant assertion or relationship. |
| Provenance and lineage | Preserve who asserted or recorded the information, when, in what context and on what evidence. Retain applicable derivation and transformation history. |
| Qualification and usage context | Record meaningful confidence, verification, evidence and preconditions for valid use. |
| Lifecycle | Use concept-specific progression. |
| Temporal and effective context | Keep effective time distinct from recording/assertion time and preserve the distinction for historical reconstruction where applicable. |

These semantic tests establish no common attributes, value sets, lifecycle
states, temporal storage implementation or mandatory reconstruction mechanism.

<a id="information-relationship-pattern"></a>

#### Governed Information Relationships

Use a reified semantic association for an Information Relationship. Source,
target and type describe the association, including where an association binds
multiple participants. The available characteristics are concept-level semantics,
separate from native ArchiMate edges, implementation schemas and TopicMasks.

Harmonia establishes a clear distinction between what is **fundamental** to every relationship and what is an **available semantic characteristic**:

1. **Fundamental Elements (Present in all Relationships)**:
   - **Relationship Source**: The Information Concept in the source position of the forward relationship expression; this position does not identify the originating assertion authority.
   - **Relationship Target**: The destination Information Concept.
   - **Relationship Type**: The primary semantic nature of the association (e.g. *Contains*, *Delivers*, *Performs*, *Targets*, *Asserts*, *Directs*, *ParticipatesIn*, *MemberOf*).

2. **Available Semantic Characteristics (Applied where meaningful)**:
   - **Relationship Roles**: The specific semantic role occupied by the source and/or target within the relationship context.
   - **Relationship Qualification**: Contextual nuance, clinical setting, or degree of association (e.g. *Direct Clinical Supervision*, *Emergency Proxy*).
   - **Effective Period**: The bounded real-world temporal validity during which the relationship holds true (`start_time` $\to$ `end_time`).
   - **Authority / Evidence**: The legal, professional, or evidentiary basis asserting the relationship (e.g. legal mandate, statutory certificate, practitioner attestation).
   - **Primacy**: Priority or ordering in multi-target associations (e.g. *Primary Nominated Next-of-Kin*, *Secondary Emergency Contact*).
   - **Validity / Status**: The verification or lifecycle state of the relationship (e.g. *Active*, *Suspended*, *Refuted*, *Entered-in-Error*).
   - **Provenance**: The author, time, mechanism, and transaction through which the relationship was established or modified.

These available characteristics **SHALL be used where they carry architectural or clinical meaning**, but are not universally mandatory properties of trivial or structurally opaque links.

Domain 04 enforces **Forward Semantic Clarity**:
- Relationships are modeled, authored, and validated in their natural forward semantic direction (e.g. `Organisation.contains(OrganisationalUnit)`, `Practitioner.delivers(HealthcareService)`).
- Forward direction does not identify who is entitled to assert the relationship. Assertion authority and provenance follow the [established information responsibility and source](#business-to-information-traceability), which may be another participant or an external authority. [AX-06](architectural-axioms.md#ax-06) and [AX-18](architectural-axioms.md#ax-18) preclude acquiring that authority merely through representation or coordination.
- Inverse navigability (e.g. finding the parent organisation of a unit, or finding all services delivered by a practitioner) is a **derived query and indexing concern** in Application and Integration architectures, not a distinct conceptual entity.
- Bidirectional relationship definitions that duplicate authority or create dual-source inconsistencies are forbidden.

Where healthcare scenarios involve multi-party or contextual associations (such as a multidisciplinary clinical encounter involving a patient, primary physician, specialist consultant, and family carer):
- The relationship is modeled through a reified association concept (e.g. `CareTeamMembership` or `EncounterParticipation`) rather than collapsing the association into artificially decoupled, lossy binary pairs.
- Each participant attaches to the association with its own specific `Relationship Role`, `Effective Period`, and `Authority`.

<a id="qualified-information-containment"></a>

#### Qualified containment and membership

Use `Object.contains(Object)` for the forward semantics of containment.

- **Forward Direction**: Containment is expressed as `Container.contains(Contained)`. The container's position does not make it the authoritative asserting source; authority and provenance remain attributable to the established governing responsibility/source under the [relationship direction boundary](#information-relationship-pattern).
- **Inverse Derivation**: Navigating upward from child to container (`Child.parent()`) is an operational convenience and query projection derived downstream in Application and Integration architectures. Inverse pointers are never modeled as primary conceptual relationships.
- **Qualified Containment**: The containment relationship may be qualified to denote physical containment, legal jurisdiction, administrative subordination, or clinical composition.

> **Person-oriented concepts SHALL NOT use recursive containment merely to represent familial, social, care, representation or authority relationships. Those semantics SHALL use appropriate Information Relationships or Collections.**

- Familial, guardian, or caregiving associations (e.g. parent/child, legal proxy) are modeled via distinct relationship patterns (e.g. `Relationship Roles`, `Support Network Associations`), never via structural containment (`Person.contains(Person)`).
- Practitioner relationships such as clinical supervision, care team collaborations, and referral networks are modeled via explicit participation and role bindings rather than recursive containment.

Despite their distinct business semantics, **Collection Membership does not require a second, redundant relationship engine**.

Membership is expressed using the canonical Information Relationship pattern:
- **Relationship Source**: The `Collection` concept.
- **Relationship Target**: The member `Information Concept`.
- **Relationship Type**: `IncludesMember` (or inversely queried as `MemberOf`).
- **Available Characteristics**: `Membership Role` (e.g. *Principal Subject*, *Control Subject*), `Effective Period`, `Inclusion Basis / Criterion`, and `Authority`.

<a id="permitted-recursive-containment"></a>

#### Permitted recursive containment

The Organisation, Location and OfferedHealthcareService families may use
recursive containment where their established meanings justify containment.
Members of compatible subtypes may participate within the same semantic family.
These permissions supply neither an exhaustive list nor a required parent,
universal cardinality, cross-family binding or any instance. The Person and
membership rules above still apply.

<a id="business-to-information-traceability"></a>

#### Trace Business responsibility into conceptual information

Trace from the established Business Capability or Feature, through the Business
Function or Process that discharges the responsibility, to the Business
Information Responsibility and the Information Concepts, Relationships or
Assemblies that express it. This is a semantic derivation. It does not derive a
new Capability, alter ownership or prescribe native relationship endpoints.
Architectural information responsibility is a Capability property, distinct from
the governance role of Information Steward. Use the evidenced owner and
responsibility preserved through Q-10 and subsequent accepted changes.

3. **Bounded Responsibility Derivation**: Information Concepts for which Harmonia claims architectural responsibility SHALL trace to an owning Domain 03 Information Responsibility. Referenced, consumed, externally authoritative or contextual Information Concepts may be represented where required to discharge a traced Harmonia responsibility, but SHALL NOT thereby acquire Harmonia ownership or authority.
4. **Truthful Traceability**: Under [AX-17](architectural-axioms.md#ax-17), traceability represents established relationships and explicitly preserves unestablished ones. Unresolved Capability Tier, complete ancestry or full Canonical ID does not prevent derivation from an established owning element and responsibility. Candidates remain non-authoritative until accepted.

The Healthcare Service example distinguishes responsibility for the mapping
associations from responsibility and originating authority for the Providers,
Locations and Practitioners referenced by them. That distinction survives any
change to an example label or identifier. The established examples confer no
additional ownership or unestablished Feature relationship.

### Preserve Business accountability across contexts

<a id="business-context-and-sufficiency"></a>

#### Capacity, reusable composition and Healthcare Service context

Business Architecture SHALL describe responsibility meaningful to the Business at its declared architectural layer. Shared downstream machinery does not establish a shared Business Function. In service-delivery operational contexts, **Capacity Management** concerns understanding and managing available, committed and utilised service capacity. Contexts may have materially different capacity semantics. A generalised operational-state capture mechanism is a downstream derivation concern and SHALL NOT replace those Business responsibilities. The [capacity boundary](../continuum/motivation/principle/architectural-axiom/b8cafe3cf5904d2bb9a9767260fddf78.md) distinguishes context-specific capacity from resource state and higher-order consumers.

A domain-specific Business Enabling Feature MAY be realised through composition of established reusable capabilities and configured workflow/Praxis without a correspondingly specialised Business Function. The composition must sufficiently express the required responsibility; clinical purpose or setting alone does not establish another Harmonia information-management responsibility. Do not create a Feature-to-Function relationship where only a composition-level sufficiency decision is established.

Interpret an element according to its declared architectural layer and Business meaning. Cache, index, routing, topic, session and similar terms do not prescribe a technology or product merely because those words also have technical uses. Preserve clear Business meanings; implementation structures or bindings require explicit downstream authority.

Where Healthcare Service context is material to an activity's meaning, authority, coordination, progression or accountability, that context SHALL remain identifiable through relevant Business behaviour and information responsibility. Organisation, Location, Practitioner or Role association does not imply that context. The obligation is contextual, not universal, and defines no representation, identifier structure, persistence mechanism, FHIR representation or implementation binding.

<a id="historical-operational-truth"></a>

#### Historical operational truth

Managing, preserving, governing access to, communicating, contextualising or maintaining the history of information SHALL NOT imply originating authority for the represented facts.

Within Harmonia's operational boundaries, Harmonia may maintain durable, immutable, append-only historical truth concerning what it received, knew, asserted, managed, decided, communicated or did. Subsequent correction, supersession or changed knowledge SHALL NOT retrospectively alter that historical record. Current authoritative state and historical operational truth remain distinct. This does not make every transient observation durable evidence or weaken the active/durable-state separation.

<a id="business-semantic-sufficiency"></a>

#### Business semantic sufficiency

The human architectural adjudication of 2026-10-09 establishes semantic sufficiency rather than graph density. Domain03 must express the Business behaviour required by Strategy without mirroring Strategy's structure. Complete identifier allocation is not a prerequisite for semantic completeness; deterministic corrections preserve established identities, while unresolved ancestry, tiers and code allocations remain explicit.

Semantic completeness requires sufficient Business expression to derive Strategy's required behaviour. It requires neither one Function per Feature, one Service per Function, exhaustive Role/Function or Feature/Function mappings, identical decomposition nor structural symmetry. A composition/workflow realisation under the [bounded composition rule](#business-context-and-sufficiency) may suffice without a specialised Function; unestablished individual relationships remain unestablished. For historical decision provenance, the residual SD-03, SD-08 and SD-14 decisions are recorded in the [Service Delivery catalogue](../../docs/markdown/03-business-architecture/behaviours/03-service-delivery.md#residual-feature-sufficiency), while HSO-09 and HSO-16 are reconciled within their [operational responsibilities](../../docs/markdown/03-business-architecture/behaviours/04-health-service-operations.md).

The current approved assurance authority boundary and the three assurance Process purposes/progression descriptions are sufficient for this baseline. Detailed approval allocation and lifecycle transitions remain unestablished and may be revisited if later architecture demonstrates a genuine Business requirement. Evidentiary use alone establishes no Service, Interaction or dependency. The approved assurance catalogue remains two Roles, five Functions, three Processes, three Services and three Interactions; financial governance exclusion and non-recursion remain intact.

The approved G1 capability-scoped corrections and unresolved Feature/dependency relationships remain valid unless a separately authorised semantic decision establishes more. No exhaustive Value Stream derivation, participant/exposure matrix, Twin Business Actor or workflow, or organisational risk-management responsibility is required for structural completeness.

<a id="healthcare-service-trace-reference"></a>

#### Mandatory bounded Healthcare Service derivation reference

Use this reference for the service/location/provider association boundary.
Names in the diagram are the original decision locators. They supply no new
Capability, Feature ownership, current identity correspondence or mandatory
allocation. The maintained trace and Q-10 apply within their established scope.

```text
Health Service Administration (Capability / Feature: Service-Location-Provider Binding)
    ↓ delivers
Maintain Service / Location / Provider Map (Function)
    ↓ establishes
Service / Location / Provider Mapping Matrix (Information Responsibility)
    ↓ realised as
OfferedHealthcareService (Definition)
DeliverableHealthcareService (Contextual Binding)
Service-Provider-Location Relationships & Qualified Containment
    ↓ references participating entities; does not own their meaning
Service Provider / Healthcare Organisation (Entity; responsibility retained by its established owner)
Healthcare Location (Entity; Location Administration responsibility retained)
```

```mermaid
graph TD
    subgraph D03 ["Domain 03: Business Architecture"]
        HSA["Capability: Health Service Administration"]
        FUNC_MAP["Function: Maintain Service / Location / Provider Map"]
        RESP_MAP["Information Responsibility: Service / Location / Provider Mapping Matrix"]
        HSA --> FUNC_MAP --> RESP_MAP
    end

    subgraph D04 ["Domain 04: Information Architecture"]
        OFFERED["OfferedHealthcareService (Definition)"]
        DELIV["DeliverableHealthcareService (Contextual Binding)"]
        ORG["Healthcare Organisation (Entity)"]
        LOC["Healthcare Location (Entity)"]
        REL_MAP["Information Relationships:<br/>• Organisation.delivers(DeliverableHealthcareService)<br/>• DeliverableHealthcareService.locatedAt(HealthcareLocation)<br/>• OfferedHealthcareService.contains(OfferedHealthcareService)"]
    end

    RESP_MAP -.->|"realised as"| OFFERED
    RESP_MAP -.->|"realised as"| DELIV
    RESP_MAP -.->|"references mapped entity; responsibility retained"| ORG
    RESP_MAP -.->|"references mapped entity; responsibility retained"| LOC
    RESP_MAP -.->|"realised as"| REL_MAP
```

In the original scoped responsibility decision, Health Service Administration owns the mapping associations; it does not own the mapped Provider, Location or Practitioner entities. The example references their participation without transferring their established information responsibility or originating authority. This clarification adds no Business relationship or replacement service-binding model.

### Preserve bounded Application specialisation

<a id="application-specialisation-succession"></a>

> Specialised Harmonia execution constructs SHALL reuse the common platform
> management, assurance, reporting and integration capabilities inherited through
> their base architectural constructs. Specialisation introduces only those
> behaviours and information semantics necessary for the specialised role.

“Inherited” expresses architectural specialisation/reuse, not mandatory
programming-language inheritance or runtime containment. DigitalTwin and
Dokimasia reuse Ponos execution, Ergo/Ergon activity contracts, Mneme Pragma
Management, process-management and platform integration. Behaviour reuses
Context Loading and Context Unloading, process-management mechanisms,
Petasos/platform integration, assurance integration, logging/observability,
reporting, checkpoint/platform integration and other common Ergo/Ergon facilities.
Stimulus/Effector reuse common Pragma process-management, assurance, reporting
and management facilities. Neither specialisation establishes a parallel
messaging, context, task/progression, reporting, assurance or persistence framework;
Dokimasia's explicit terminal rules constrain common assurance/evidence hooks.

This is the bounded Domain05 U02/U06/U19 direction. It preserves the standing
of each individual reuse assertion. A candidate example establishes no native
Realisation, new application allocation or required physical structure. The
[finite assurance boundary](../continuum/motivation/constraint/3ba73277abf146728ca8c1f5846227d7.md) and
[own-execution evidence constraint](../continuum/motivation/constraint/e1ce978457e543d5894de24e9be9ac2c.md) govern the
Dokimasia exceptions at their recorded standing. Keep detailed representation,
lifecycle, interfaces and relationship classifications expressly qualified.

### Use Views for reasoning and review

Archi Views are legitimate authoring artefacts. The architect MAY create Views,
add or remove element appearances, expose existing semantic relationships,
arrange presentation and adjust geometry for reasoning, review and readability.

A visual connection referencing an existing semantic relationship is another
appearance of that relationship; it creates no new semantic edge. An intended
new relationship must exist in the semantic model. Its drawn appearance alone
supplies no semantics. Accepted authored Views and generated deterministic Views
retain their distinct [2B preservation/publication obligations](archimate-ingestion-publication-semantics.md#views-as-projections-and-preservation-of-authored-views).
Architects need not manually reproduce deterministic publication Views.

## Submit once and close the iteration

Submission occurs when the architect deliberately exports the completed iteration
and places or provides that artefact to the governed ingestion process according
to the [canonical workbench procedure](../design/archimate/README.md)
and [iteration evidence convention](architecture-change-provenance.md#ai-agent-activity-provenance).
The deliberate handover, rather than an incidental file operation, is the
lifecycle event. An Archi save, autosave, local backup export, intermediate
working copy or Git commit unrelated to that mechanism is not Submission.

Retain sufficient provenance to establish the originating governed baseline and
release, exact submitted artefact and submission/run identity as applicable.
Pin incoming and baseline hashes under 2A for active processing and recovery.
Use the originating HCRL iteration, explicit baseline/submission locators and review template, subject to
Architecture Change Provenance for durable evidence; this Praxis defines no new
allocation or storage mechanism. The engine remains future work; an explicitly
authorised human/agent procedure must still honour those governance boundaries.

**Submission closes that Authoring Iteration.** Once submitted, it SHALL NOT
remain an open source for another Harmonia submission. Additional changes SHALL
NOT be submitted as another descendant of that closed iteration. Preserve the
submitted model while required for recovery, validation, unresolved decisions or
migration dependencies, and retain local copies for inspection as needed under
Architecture Change Provenance. These copies are no longer starting points for
new governed submissions; Submission does not impose permanent export retention.

The 2A provision for a distinct incoming revision and a predecessor-linked new
run preserves evidence and processing identity; it does not authorise reopening
an iteration or making another descendant submission. Review/instruction revisions
for the same immutable input, or governed processing recovery, are not fresh
Authoring Iterations. A new architecture proposal must follow the next-baseline
rule below.

## Review, reconcile, validate and publish

**Submission means “this is the architecture change proposed for governance.”**
It does not mean that the proposal is now governed Harmonia architecture.

After submission, 2A governs detection, decomposition into independently
adjudicable CRs, Change Review generation, Solution Architect adjudication and
decision-linked authorised reconciliation instructions. Only the Solution
Architect issues Dispositions: Accept, Reject, On-Hold and Manual Intervention
are [calls to action to the processing agent](archimate-ingestion-change-review.md#solution-architect-dispositions).
[Outcome and Outcome Reason](archimate-ingestion-change-review.md#outcome-and-outcome-reason)
independently record the CR's resulting state and why. Issued Dispositions remain
auditable after later resolution. A Resolved Outcome does not accept a proposal
or supply reconciliation authority.

Only authorised architectural changes may enter governed architecture.
Reconciliation applies accepted CRs under their 2A executable instructions,
2B semantics, existing identity/naming/mapping/navigation governance and higher
architectural authority. The executing agent SHALL NOT re-architect the proposal.
Unresolved meaning, missing authority or instruction ambiguity returns for
adjudication; it is not filled in to complete execution.

After authorised reconciliation, validate the resulting governed architecture,
retain working recovery/validation records and record material conclusions in
the applicable HCRL DR under Architecture Change Provenance, satisfy the existing
[release/publication gates](architecture-release-policy.md#review-and-publication-gate)
and [mapping verification gates](archimate-model-mapping.md#8-deterministic-publication-and-verification),
then produce the next coherent publication through its applicable representations.
Only completion of that lifecycle establishes the next Published Baseline.
Ingestion success, Change Review acceptance, a release increment or reconciliation
alone does not establish it. Validation limitations and unresolved effects must
remain explicit.

## Continue from the next publication

```text
Governed Architecture -> Published Baseline N
    -> Authoring Iteration N (multiple edits, saves and Views)
    -> Submission (Iteration N closes)
    -> Detection / Change Review
    -> Solution Architect Adjudication
    -> Authorised Reconciliation
    -> Validation and applicable publication gates
    -> Published Baseline N+1
    -> Authoring Iteration N+1
```

After a submitted iteration closes, further governed architectural authoring
SHALL begin from the next applicable Published Baseline, incorporating the actual
adjudicated and reconciled outcome. The submitted model SHALL NOT be continued
and submitted again. Baseline N/N+1 denotes successive publications in this
example, not a change to release numbering rules.

During the interval before the next publication, the safe default is to refrain
from commencing another governed iteration from the submitted/closed model.
Architects MAY inspect the submission and evidence, participate in Change Review,
answer adjudication questions and discuss or design prospective changes outside
the governed authoring stream. Work intended for subsequent governed submission
begins from the next publication; prospective sketches do not create an exception.

The current Praxis uses a **serial governed publication lineage**. It deliberately
avoids multiple simultaneously submitted descendants of the same baseline or
iteration. It establishes no architectural branches, competing submissions,
parallel reconciliation streams, merge semantics, automatic three-way merge or
conflict-resolution machinery. A future explicit governance mechanism would be
needed to introduce those capabilities. This is a governance simplification,
not a claim that branching and merging are technically impossible.

## Human and processing responsibilities

| Participant | Responsibility |
| --- | --- |
| Architect / authorised contributor | Architectural intent, appropriate elements and explicit relationships, useful authored Views, identification of uncertainty, baseline provenance and deliberate one-time submission. Contributes to review within their authority. |
| Solution Architect | Architectural adjudication, CR dispositions and decisions requiring human architectural authority, including unresolved meaning. |
| Harmonia processing / authorised agents | Detection, evidence capture, deterministic rule application, authorised identity/naming generation, navigation projection, authorised reconciliation, validation, deterministic publication and audit evidence. |

Agents SHALL NOT fill architectural gaps merely to complete processing. Their
authority is bounded by existing governance and the recorded decision-linked
instructions. Contributing or operating a tool does not confer adjudication
authority.

## Recovery and interrupted work

| Situation | Required handling |
| --- | --- |
| Working iteration lost before Submission | Recover from ordinary working copies/backups where available, retaining the original published-baseline provenance. No Submission occurred; the governed baseline remains unchanged. |
| Processing fails after Submission | The iteration remains closed. Preserve the submitted artefact and evidence; follow [2A processing/recovery rules](archimate-ingestion-change-review.md#processing-record-and-audit-evidence), including instruction history and before/after evidence. Do not reopen the model or create an untracked replacement submission. |
| Reconciliation cannot complete or its effects are uncertain | Preserve the actual state and uncertainty under AX-15. Return necessary matters through Change Review for adjudication or Manual Intervention as governed by 2A; an agent cannot assign a disposition. Do not presume rollback, non-occurrence, success or a new baseline. |

The recovery records above remain available while needed. After an authorised
transition, its durable evidence and closure conditions follow Architecture
Change Provenance; permanent recovery histories are not an additional evidence
requirement. Existing dependencies must be resolved through separately authorised
work before any affected workspace is eligible for disposal.

This is practical lifecycle guidance, not a new retry, recovery or reconciliation
system.

## Worked example — illustrative, not architecture authority

This fictional example concerns no current blind-test proposal and approves no
element, relationship, name, identity or classification instance.

1. A Solution Architect imports **Published Baseline N**, records its release and
   exact package provenance, and starts one Authoring Iteration.
2. While exploring a fictional “Workshop Booking” change, they author appropriate
   Business Process and Business Service proposals, explicitly express an intended
   valid Realization between them, and build a useful review View. They save
   several times. These are working proposals with no accepted architectural standing.
3. Once ready, they export and deliberately submit **once**. The iteration closes;
   its export and provenance remain evidence.
4. Harmonia detection produces a Change Review. The Solution Architect adjudicates
   its independent CRs under 2A, using Accept, Reject, On-Hold or Manual Intervention
   as appropriate. This example selects no disposition or architectural outcome.
5. Authorised changes are reconciled under 2A/2B, the resulting architecture is
   validated, and applicable gates complete before **Published Baseline N+1** is
   produced. Rejected and unresolved material remains auditable and does not enter
   the publication as accepted architecture.
6. The architect imports that new publication to start the next iteration, including
   the actual governed outcome. They do not resume authoring from the old submission.

## Increment boundary

This increment formalises Praxis only. It processes or adjudicates no blind-test
proposal, allocates no incoming identities and changes no semantic model. It
implements no ingestion/reconciliation pipeline, Containment View layout engine,
branching or merge system. The existing 2B Name/displayName findings and deferred
metamodel decisions remain unresolved and unmigrated. Stop after documentation,
required patch handling, bounded validation and the implementation report.
