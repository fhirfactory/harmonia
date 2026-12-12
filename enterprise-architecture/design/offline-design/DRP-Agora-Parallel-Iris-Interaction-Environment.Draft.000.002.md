# Design Review Proposal (DRP)

**DRP:** Agora — Parallel Iris Interaction Environment  
**Title:** Agora-Space as a Parallel, Contextual Interaction Environment for Harmonia  
**Revision:** Draft.000.002  
**Status:** Draft — for Solution Architect review; no implementation authority  
**Prepared:** 10 December 2026  
**Prepared by:** ChatGPT (architecture peer)  
**Scope:** Iris-Clinical, Iris-Administration, Iris-Workflow, Iris-Console; Agora/Omilia; contextual Digital Twin and operational interaction; widgets and specialised viewers

## 1. Purpose

Investigate and define a **parallel interaction environment** for Harmonia using the established **Agora collaboration-control capability**, its **Agora-Space** interaction constructs and the **Omilia** collaboration platform. This is deliberately broader than an Iris-Console technology choice or a Digital Twin cognitive-activity projection alone.

The proposition is that Harmonia may offer **two complementary user-interaction paradigms**:

1. **Application-oriented Iris:** the existing specialised Vue/PrimeVue/TypeScript applications for Clinical, Administration and Workflow, with Iris-Console's technical direction still under investigation.
2. **Context-oriented Agora:** Spaces/Rooms, collaboration, notifications, user/agent interaction and embedded specialised Iris viewers/widgets that offer the same governed business capabilities from the context in which work is occurring.

Neither paradigm becomes the authority for clinical information, business processing, operational supervision or security. This DRP records proposed architectural semantics, boundaries, reuse opportunities and unresolved decisions. It **does not** authorise replacement of Iris applications or implementation work.

## 2. Related architectural evidence and established direction

### 2.1 Existing Agora/Omilia design — reuse, do not reinvent

The existing *DesignNote — Agora Controlled Collaboration and Omilia Realisation* documents an earlier adjudicated **working candidate architecture** (its own status explicitly states that it is not independently current RADS authority):

- **Agora controls; Omilia operates.** Agora owns collaboration-control semantics and intent for Agora-managed Rooms/Spaces; Omilia.Server performs collaboration-platform operations via an Application Services API.
- **Omilia.Server** was envisaged as a Harmonia-specific derivative of **Matrix Synapse**; **Omilia.Client** as a derivative of **Element**. The product lineage and the architectural identities are distinct.
- Agora controls managed Room/Space lifecycle and membership intent; Omilia performs corresponding operations.
- Agora may convey clinical, workflow, administrative and operational information without taking ownership of its authoritative source.
- Agora retains responsibility for its *native* collaboration record; defined actions/dialogue may be captured/derived into governed Harmonia Information Units and/or Pragma without ownership transfer.
- Not every message/utterance is automatically a Pragma; Logging, Kleio audit, provenance and collaboration records retain distinct meanings.
- The boundary between **Omilia.Client and Iris** was explicitly deferred: **this DRP addresses that open issue**.

This proposal shall be reconciled with the **current accepted Architecture Continuum**, not treat the DesignNote as having automatically become normative authority. The prior Omilia derivative strategy is existing design intent, **not a new decision or a mandate to fork upstream projects** in this DRP.

### 2.2 Parallel Iris direction established in current discussion

- **Iris-Clinical**, **Iris-Administration** and **Iris-Workflow** retain their established Vue/PrimeVue/TypeScript direction. They are not being retired or replaced.
- **Iris-Console** remains open to Grafana, Agora/Omilia, Vue or complementary views; the established BL-0012 Logging work is unaffected.
- The recent *DRP — Digital Twin Behaviour Execution, Cognitive Activity and Agora-Space Projection (Draft.000.001)* discusses the **Digital Twin cognitive projection** in depth. This DRP is its **cross-application presentation/interaction companion**, not a duplicate Behaviour scheduling proposal.
- Existing Mneme **Pragmaton/contextualisation** and **Adhoc Resource Access/Search** cover execution-context information access. No new `Mneme.Worldview` service is introduced.

### 2.3 Earlier Pegacorn/ITOps implementation evidence

The Solution Architect's earlier Matrix/Element implementation used a topology-to-Spaces/Rooms mapping engine; dynamically maintained structures and room membership; updated pinned operational status; contextual operational CLI; and provenance-derived Journey/pathway views. The later plan was to use **specialised embedded viewers** (Dricats) rather than publish every provenance occurrence into Matrix.

The principal observed throughput problem was the **individual publication of high-volume provenance messages**, rather than the topology, status and statistics interaction pattern itself. It is evidence for **selective projection**, not evidence that all Matrix/Element operation is unsuitable.

## 3. Architectural proposition: parallel interaction paradigms

Harmonia should investigate **one underlying set of governed business and operational capabilities, exposed through multiple interaction surfaces**.

| Business capability | Conventional Iris interaction | Agora/Omilia interaction — candidate |
|---|---|---|
| Clinical | Iris-Clinical screens and workflows | Patient/Encounter/Ward-centred Rooms, selected notifications and embedded clinical viewers |
| Administration | Iris-Administration screens and forms | Role/context-relevant administrative Rooms, governed configuration or action widgets |
| Workflow | Iris-Workflow task/activity views | Cognitive/activity Rooms, interaction requests, decisions, acknowledgements and task widgets |
| Operational console | Iris-Console and/or Grafana views | Component/topology Rooms, status, notifications, operational commands, embedded Grafana and specialised investigations |

**Parallel** does not mean that every feature must be duplicated in both UIs, that all UIs must always be open, or that Agora is the mandated primary clinical interface. It means they are **alternative/complementary interaction channels** over the same authoritative Harmonia contracts, with feature availability determined by explicit use-case and safety requirements.

## 4. Agora-Space: contextual projection, not a mirror of the world

### 4.1 Conceptual meaning

**Agora-Space** is the proposed conceptual interaction space of Spaces, Rooms and associated widgets/collaboration constructs delivered through Agora/Omilia.

In the Digital Twin setting, it projects **cognitive activity and the relevant inputs/outputs/interactions**, **not the whole Mneme-accessible worldview**. A Patient-oriented Room may bring together activity originating in multiple Behaviours and Ergons. The Room is organised around its **business interaction context**, not one-to-one Behaviour ownership.

Broader Agora-managed contexts also include services, practitioners, facilities, operational topology and administration; **not every Agora Room must map to a Digital Twin**, and not every Digital Twin must own a Room.

### 4.2 Multiple projections and navigation

The same underlying entity or activity may be visible through multiple contextual Spaces/Rooms (e.g., Patient, Encounter, Ward, practitioner team, or operational subsystem). Room identity, containment, cross-listing and which representations share the same underlying Room are **separate design decisions**, not assumed universal one-to-one mappings.

An Agora projection must not become a competing authority for patient identity, clinical record content, workflow progression, topology, routing or membership eligibility rules owned elsewhere. Agora retains its established collaboration-control responsibilities for managed Rooms.

### 4.3 Projection rather than high-volume replay

- Project **selected state, contextual notifications, significant occurrences, invitations and interaction points** into Rooms.
- Preserve authoritative clinical data, Information Units, execution evidence and provenance in their governed Harmonia responsibilities.
- Refer to and retrieve detailed records through governed service APIs and specialised viewers/widgets, rather than inserting all event/provenance content as individual Room messages.
- Pinned/updated status messages, contextual summaries and links to detailed views are candidate projection techniques; their frequency, lifecycle and eventual consistency need design review.
- Agora is not a substitute for Petasos routing, Praxis integration, Kleio audit, Logging or Mneme information management.

## 5. Widgets and embedded Iris viewers

The investigation should consider **independently hosted specialised Iris viewers** that can operate standalone *and*, when client support permits, within Omilia.Client/Element-derived Room widgets.

Candidate specialised viewers include:

- Clinical data and structured transactional information (including LHR-related views) that would be unusable as message streams.
- Workflow tasks, decision forms, approval/acknowledgement interactions and active business context.
- Administrative forms and controlled operational actions.
- Pub/Sub topology and routing relationships; Praxis intended pathways; actual **provenance-derived Journeys** (do not equate a Journey with an intended Praxis or an audit/log history).
- Grafana operational dashboards and governed Logging Retrieval API views where appropriate.

**Widget hosting is a presentation mechanism**, not a new source of application authority. A widget shall obtain protected information and submit consequential commands through governed Harmonia service contracts. It must not rely on Room membership alone as a grant of Themis authorisation or query authoritative databases directly.

**Implementation compatibility is an investigation item:** verify actual supported Widget API permissions, embedding/origin requirements, authentication/SSO, client platform coverage, upstream compatibility and long-term maintainability against the selected Omilia/Element versions. Do not assume an upstream widget's support on every desktop/mobile client.

## 6. Unified Harmonia presentation experience and contextual navigation

### 6.1 Desired outcome: integrated experience, independent implementations

**Proposed architectural objective:** A user moving among Vue/PrimeVue Iris applications, Grafana visualisations and Omilia.Client SHALL experience a recognisably integrated Harmonia environment, even where they are independently developed and deployed. Harmonised visual identity, terminology, interaction conventions and contextual navigation take precedence over requiring identical UI frameworks, pixel-level styling or a monolithic application shell.

This is a **user-experience and interoperability requirement**, not a decision to fork Grafana or Element, mandate a common toolbar, require a single SPA, or suppress the useful native features of each product.

The candidate shared presentation conventions encompass branding, colour and status semantics, typography where practicable, entity naming, command/action language, consistent authentication experience and clear navigation/return cues. Each product may implement these conventions using its supported theme, plugin, widget or application-extension mechanisms. Where constraints prevent close visual alignment, continuity of context and navigation is more important than cosmetic equivalence.

### 6.2 Minimum contextual navigation contract

All participating presentation capabilities SHALL be able to produce or consume a common **minimum logical navigation context**, including:

| Minimum element | Meaning |
|---|---|
| `Target.Entity.Type` | Canonical type of the subject being targeted |
| `Target.Entity.Instance` | Harmonia-scoped canonical identity of the target instance |
| `Target.Entity.Scope/Function` | Entity aspect, responsibility or operation in focus |
| `Target.UI.Page` | Requested destination presentation page/capability |
| `Target.UI.Scope` | Requested view or interaction scope within that page |
| `Source.UI.Page/Context` | Originating page and sufficient context to understand/return to the previous activity |

These are **logical contract elements**, not prescribed URL query parameters, Java DTO fields, a new shared state repository or a physical transport format. A source and destination may resolve scope-qualified canonical identities using the existing Harmonia model. A destination's implementation-specific IDs must not replace canonical target identity in this contract.

A navigation transition SHALL carry or resolve enough of the minimum context to meaningfully reconstruct the destination interaction. It MAY enrich that context with selected related subjects, filter selections, time bounds, activity/Pragma correlation, investigation trail, navigation history and other relevant state, subject to disclosure policy and destination support. Additional optional fields SHALL NOT become universal preconditions for ordinary navigation.

### 6.3 Security and continuity

Navigation context **describes intent, not authority**. No UI SHALL treat a navigation payload, entity identifier, prior Room membership or return link as proof of permission. The receiving capability must establish the authenticated principal through the governed identity mechanism and independently enforce relevant Themis decisions for data disclosure and commands. Do not embed credentials or reusable authorisation grants in navigational parameters.

The user SHOULD be able to move from an Omilia component Room to a Grafana dashboard, then to an Iris specialised viewer and return without manually rediscovering the operational subject. This continuity may be realised by independent windows, deep links, widgets or embedded UI, and should survive a change of host interface where the receiving application supports the contract.

### 6.4 Deliberately deferred decisions

The contract does not yet prescribe canonical encoding, capability discovery, deep-link resolution, transport of larger optional UI state, persistence/lifetime of a navigation session, cross-application SSO mechanism, or a common visual shell/header. These require separate decisions grounded in the accepted Harmonia identity, Topic, security and application-service contracts.

## 7. Developer-facing interaction contracts

For `Ergon.process()` and `DigitalTwin.behaviour.process()` developers, investigate a reusable **Iris-Workflow interaction library/contract** allowing code to express:

- a contextual information/notification output;
- a request for human, system or authorised agent interaction;
- the related operational identity, purpose, correlation and expected result;
- receipt or resolution of an interaction outcome through the owning execution framework.

The developer should not have to create Matrix Rooms, manage membership, send raw Matrix messages, or select an Element widget. The interaction might appear through conventional Iris, Agora or another supported delivery channel.

This DRP **does not** determine whether such interactions suspend execution, how durable obligations are represented, or how Pragma/Stimulus causal/ordering semantics are enforced. Those matters belong to the companion Behaviour DRP and accepted Ponos/Praxis contracts.

## 8. Authority, security and information boundaries

1. **Iris / Agora / Omilia are interaction surfaces**; the originating Harmonia subsystems remain authoritative for their own managed information, commands and state.
2. **Agora controls, Omilia operates** for Agora-managed Spaces/Rooms, consistent with the prior DesignNote; no new competing membership-control service is proposed.
3. **Themis governs disclosure and action**, independent of Room visibility, client identity, widget possession or UI pathway. Room membership does not equal clinical privilege.
4. **Kleio Audit, Logging, provenance and Agora-native collaboration** have different authority, retention and evidentiary semantics.
5. **Captured interactions** may produce governed Information Units/Pragma; they do not automatically turn raw chat into a clinical record, and the resulting business processing remains in the appropriate execution framework.
6. **Mneme/Mnemosyne** continue to own governed information management/persistence; no direct widget/database shortcuts.
7. **Kybernetes, Petasos and Ponos** retain topology/control, publication/subscription and execution responsibilities, respectively.
8. **Operational resilience:** loss of Agora/Omilia or Grafana must not, by itself, invalidate already accepted business obligations or halt essential independent services. Relevant degraded operator-interaction behaviour requires explicit design.
9. **Privacy:** Room titles, membership, presence, notification summaries, widget context tokens and telemetry may themselves expose protected information; apply relevant Themis and information-control rules at all channels.

## 9. Desired conformance outcomes

A satisfactory architecture should be able to demonstrate that:

1. A user can undertake an appropriately authorised clinical or workflow interaction from either a conventional Iris UI or an Agora contextual workspace, with the same authoritative business result.
2. A Patient-oriented Room can present meaningful activity and widgets involving multiple Behaviours/Ergons without duplicating the patient record into Matrix messages.
3. A structured clinical viewer remains usable standalone and, where supported, embedded in Omilia.Client, without modifying the underlying clinical data authority.
4. A room-based workflow response is correlated to its initiating activity and subjected to Themis; the same response via Iris cannot bypass those contracts.
5. Topology and status projection works without using Matrix messages as a high-volume provenance ingestion store; detailed Journey investigation uses authoritative evidence and a specialised viewer.
6. Room and widget failures do not corrupt Ponos/Behaviour state or cause untracked completion of business obligations.
7. Agora-native collaboration retains its own record; defined meaningful collaboration actions can be captured into Harmonia without conflating conversation, audit, logging and provenance.
8. Current Vue Iris applications and BL-0012 Logging deliverables are unchanged until an independently reviewed decision authorises otherwise.
9. An operator can traverse Omilia → Grafana → specialised Iris viewer using the six-element minimum navigation context, without reselecting the same entity; each destination applies its own Themis checks.
10. The three independently implemented presentation environments are recognisably part of Harmonia, without demanding pixel-perfect UI identity or a common frontend framework.

## 10. Matters for Solution Architect determination

**DR-1 — Parallel-interface scope.** Confirm Agora/Omilia as a supported alternative/complementary interaction paradigm across Clinical, Administration, Workflow and Console. Is feature parity required, optional or use-case-specific?

**DR-2 — Omilia.Client and Iris boundary.** Define integration options: independent navigation, embedded widgets, unified entry point or some combination. Preserve the earlier Agora/Omilia responsibility allocation.

**DR-3 — Agora-Space taxonomy.** Define entity/activity/context Room identity, cross-projection and containment rules; decide when a Room represents one enduring context versus a temporary activity.

**DR-4 — Widget integration contract.** Establish invocation context, authentication, Themis enforcement, capability scoping, standalone operation and host-to-widget interactions without prescribing frontend class design.

**DR-5 — Business interaction contract.** Relate Iris-Workflow library, captured Agora actions, Communication Information Units/Pragma and authorised execution outcomes; defer detailed temporal semantics to companion DRP.

**DR-6 — Collaboration and protected information.** Confirm visibility, membership, redaction, retention, notification and audit treatment for clinical contexts, including metadata privacy and cross-context user roles.

**DR-7 — Operational tools.** Decide complementary responsibilities for Grafana, Agora/Omilia and any bespoke Iris-Console, including advanced topology/Journey viewers and governed Logging integration.

**DR-8 — Technical realisation.** Reassess the historic Omilia fork/derivation plan versus upstream-compatible integration, maintenance cost and widget support; do not decide based solely on older documentation.

**DR-9 — Reliability and throughput.** Define permissible projection rates, summarisation/selective publication, rebuild/reconciliation, outage behaviour and treatment of event bursts; avoid high-volume provenance message replay.

**DR-11 — Unified presentation and navigation.** Confirm the minimum six-element contextual navigation contract, the integrated-experience objective, and the separation of logical navigation context from authentication/authorisation. Defer encoding, optional state persistence and shared chrome.

**DR-10 — Roadmap and authority.** Identify increment boundaries only after review. No change to the accepted Architecture Continuum, current assignments, BL-0012 or roadmap is authorised here.

## 11. Explicit non-decisions and implementation guardrails

This DRP does **not**:

- replace or retire Iris-Clinical, Iris-Administration, Iris-Workflow or Iris-Console;
- establish Agora/Omilia as the mandatory clinical user interface;
- redefine Agora's native collaboration authority, its control of managed Rooms, or Omilia's operational role;
- treat the entire Digital Twin worldview as an Agora projection;
- make one Room mandatory per Digital Twin, Behaviour, Ergon, Patient or Encounter;
- turn all raw clinical information, provenance, audit or routing occurrences into Matrix messages;
- treat a widget, Room membership or AI agent identity as sufficient authorisation;
- select a production Matrix/Element version or authorise a fork;
- define new business-state persistence, Pragma sequencing rules, durable activity records or Ponos execution scheduling;
- amend the accepted architecture, backlog, roadmap or Junie's current Logging assignment;
- authorise code changes, commits, pushes or merges.

## 12. Review and succession

Draft.000.002 extends Draft.000.001 with the agreed unified-presentation target state and six-element minimum contextual navigation contract; all proposed implementation mechanisms remain open.

This is a **new, complementary DRP** because the existing Agora/Omilia DesignNote addresses collaboration control and platform operations, while the Digital Twin Behaviour DRP addresses cognition and execution. Neither by itself establishes Agora as a cross-application **parallel Iris interaction environment**.

Review against current accepted architectural authority and reconcile with:

- *DesignNote — Agora Controlled Collaboration and Omilia Realisation* (working candidate design; **Agora controls; Omilia operates**).
- *DRP — Digital Twin Behaviour Execution, Cognitive Activity and Agora-Space Projection*, Draft.000.001.
- *DesignNote — Mneme Context and Pragma Management* and related Pragmaton/Adhoc Access DRPs.
- *Harmonia — Iris-Console Architecture Investigation*, session bootstrap dated 10 December 2026.
- Current Iris, Themis, Kleio, Kybernetes, Ponos, Petasos and Logging contracts in the accepted Continuum.

**Proposed first review focus: DR-1**, then DR-2. No succession into authoritative RAD and no implementation instruction until explicitly accepted through Harmonia governance.
