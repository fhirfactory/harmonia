# Design Review Proposal (DRP)

**DRP:** Digital Twin Behaviour — Cognitive Processing and Agora Projection  
**Title:** Digital Twin Behaviour Execution, Cognitive Activity and Agora-Space Projection  
**Revision:** Draft.000.001  
**Status:** Draft — for Solution Architect review; no implementation authority  
**Prepared:** 10 December 2026  
**Prepared by:** ChatGPT (architecture peer)  
**Scope:** Harmonia Digital Twin Behaviours; relationship to Ponos/Ergon, Mneme information access, Iris-Workflow and Agora  

## 1. Purpose

Investigate a model of **coexisting Digital Twin Behaviours with distinct temporal and cognitive responsibilities**, and the projection of their *cognitive activity, inputs, outputs and interactions* into **Agora-Space**. The proposal is intended to reconcile ordered, timely information processing with parallel, potentially long-duration business and cognitive activity **without** treating every incoming Stimulus as equally significant or introducing another authoritative information repository.

The proposal is **not** an implementation specification. It records architectural distinctions and bounded candidate directions requiring review.

## 2. Established context and architectural authorities

The following are prior architecture concepts to **reuse**, subject to confirmation against the current accepted Architecture Continuum:

1. **Mneme contextualisation / Pragmaton.** Mneme establishes a bounded, version-correlated working information environment for an Ergon execution. The Pragma's immutable input and included information provide an initial information basis; each concurrent execution has an independent Pragmaton working state. A Pragmaton is not authoritative durable state or a globally transactionally consistent snapshot.
2. **Expected resource set.** The Ergo definition identifies information normally needed by business logic, enabling efficient, framework-managed Context Load instead of application-authored retrieval for the ordinary case.
3. **Adhoc Resource Access and Adhoc Search.** A governed, explicit route for developer-authored processing to acquire information beyond the anticipated working context. Execution authority does not imply unrestricted disclosure; Themis, provenance and audit obligations remain effective.
4. **Mneme / Mnemosyne separation.** Mneme governs managed information access and active working information; authoritative persistence and reporting remain with Mnemosyne according to accepted contracts.
5. **Ponos / Digital Twin separation.** Ponos executes/co-ordinates operational activity; Digital Twins provide entity-centred coordination through their Behaviours. No presentation technology becomes workflow or information authority.
6. **Praxis integration.** Non-Digital-Twin routing, translation and integration activity continues independently; it must not be reclassified as Digital Twin cognitive processing merely to support Agora.
7. **Iris application direction.** Iris-Clinical, Iris-Administration and Iris-Workflow retain their Vue/PrimeVue/TypeScript direction. Agora (the Matrix/Element-derived interaction environment) is a possible **parallel interface**, not a replacement decision. Iris-Console's presentation direction remains under investigation.

**Sources for reconciliation:** *DesignNote — Mneme Context and Pragma Management*; *DRP — Mneme Pragmaton Model, Draft.003*; *DRP — Interaction::Ergon-to-Mneme — Adhoc Information Access, Draft.002*; and the 10 December 2026 *Iris-Console Architecture Investigation* bootstrap. These are source/evidence references, not assertions that their draft terminology has all been accepted in the current baseline.

## 3. Problem statement

Harmonia faces two interacting execution concerns:

- **Arrival, causal and processing order:** Individual Pragma/Stimulus occurrences can have ordering and timeliness requirements, e.g. HL7v2 updates that maintain an LHR and must be forwarded to downstream systems.
- **Long-duration work:** Other Behaviours interpret evolving circumstances and may deliberate, coordinate, wait on human or AI participation, and resume later.

Requiring every Behaviour to process every occurrence in strict order would impose unnecessary coupling and head-of-line blocking. Allowing unrestricted reordering or interpreting apparently redundant updates as disposable would be unsafe: a framework cannot infer the significance of the content of each Stimulus.

A Behaviour interpreting a patient’s business context may need an up-to-date view of what is happening, but need not necessarily execute as an independent long-running transaction for each low-level occurrence. *Only appropriately defined processing logic and its declared contracts can determine which occurrences, derived facts, transitions and obligations are significant.*

## 4. Proposed conceptual model

### 4.1 Coexisting Behaviour responsibilities

Investigate multiple Behaviour types or profiles **coexisting for the same Digital Twin**, with declarative temporal and ordering requirements. The following names are **provisional classifications**, not an approved enum or class hierarchy:

| Candidate Behaviour responsibility | Primary concern | Illustrative role |
|---|---|---|
| **Reflexive / temporally driven** | Timely, sequence-sensitive reaction to occurrences | Interpret a clinical update; maintain the patient record/demographics; propagate required updates |
| **Interpretive / significance-detecting** | Determine, from occurrences and context, whether relevant circumstances or changes warrant attention | Identify a care-related pattern or business condition; generate an appropriate further Stimulus |
| **Business / cognitive** | Work on meaningful business circumstances, possibly for extended periods and across humans/agents | Coordinate a clinical review, discharge planning, or other multi-participant activity |

These are **responsibilities and processing contracts**, not necessarily three distinct engines, a mandatory pipeline or mutually exclusive categories. Behaviours may cooperate and issue further Stimuli; reflexive processing can continue as cognitive activity remains outstanding.

### 4.2 Information significance is determined by Behaviour semantics

A Pragma/Stimulus is not inherently “noise”, “information”, “obsolete” or “business-significant” merely because of arrival timing or payload type. Context-dependent Behaviours interpret it.

Filtering in this model means **selective attention, interpretation, summarisation and onward stimulation**, not loss of mandatory source occurrences, provenance, required delivery or authoritative audit evidence. Any coalescing, suppression or supersession must be justified by the receiving Behaviour's declared contract and governing information obligations.

### 4.3 Two information access paths for `.process()`

Reuse—not recreate—the established information access model:

- **Normal path:** Framework-provided contextualisation supplies the expected information associated with the incoming Pragma/Stimulus, using the existing Pragmaton/Context Load design. The developer ordinarily works with these already available values.
- **Extended path:** Processing may request additional governed information through Mneme **Adhoc Resource Access** or **Adhoc Search**, acknowledging that the broader authoritative information environment may change while the Behaviour is operating.

Do **not** establish `Mneme.Worldview` as a new service or information authority. It is only an informal description of the existing *on-demand governed access* experience.

**Extension to Digital Twin Behaviours is proposed, not claimed as already governed:** the existing DesignNote/DRPs establish this pattern primarily for Ergon execution. Determine how Behaviour execution reuses or specialises it without duplicating Mneme services.

### 4.4 Working information versus evolving world

The supplied context is a version-correlated execution basis, not a guarantee that the whole distributed world stops changing. A long-duration cognitive Behaviour can retain evidence of its original basis while acquiring newer information when needed. Before consequential state changes, it must respect the applicable version, conflict, authority and revalidation contracts, which remain to be defined or located in accepted architecture.

### 4.5 Behaviour activity and Agora-Space

**Agora** names the proposed Matrix/Element-derived interaction environment; **Agora-Space** names the model of Spaces, Rooms, Widgets and associated interaction constructs.

Agora-Space is a **projection of Digital Twin cognitive activity and its inputs/outputs**, *not* a projection or replacement of the Digital Twin's entire Mneme-accessible information environment.

An Agora Room represents a **contextual interaction environment**. For example, Rooms projected for a Patient Digital Twin may contain related assessment, review, coordination, request and outcome activity arising from **multiple Behaviours and Ergons**, as their shared business context warrants. There is no required one-Behaviour-to-one-Room or one-Twin-to-one-Room rule.

Iris viewers/widgets may provide rich clinical and transactional presentation by querying governed Harmonia APIs, rather than loading full records or high-volume provenance into Agora messages.

### 4.6 Iris-Workflow as a developer-facing interaction capability

Investigate a reusable **Iris-Workflow library/contract** through which an `Ergon.process()` or `DigitalTwin.behaviour.process()` implementation can express relevant information, interaction requests and outcomes without writing Matrix/Element-specific integration logic or selecting Rooms directly.

The platform may project those interactions into Agora-Space, present them through conventional Iris applications, or provide other authorised interaction channels. The existence, identity and completion of business obligations must not depend on a UI client or a Matrix Room remaining available.

### 4.7 Independent Praxis activity

Praxis-based information routing, transformation and integration—including Rhapsody/Mirth-like integration responsibilities—continues in parallel with the entity-centred Behaviour processing model. A routed update can simultaneously support sequence-sensitive distribution and stimulate a Digital Twin Behaviour as appropriate; the two are not equivalent operations and must not be forced into a single execution schedule.

## 5. Candidate execution and sequencing contract dimensions

A Behaviour definition may need to declare one or more of the following **independent** constraints, rather than selecting a single global FIFO policy:

- **Occurrence obligations:** whether each qualifying occurrence must be processed individually, or whether specifically defined interpretation/coalescing is permitted.
- **Ordering scope:** which identity, entity, stream, causality boundary or dependency requires order; global ordering is not implied.
- **Timeliness:** required reaction/processing deadlines or priorities, distinct from the total duration of business work.
- **Concurrency and exclusivity:** what may run in parallel and what mutable state or operation requires coordination.
- **Completion dependencies:** what must be committed or acknowledged before consequent activities become eligible.
- **Long-duration interaction:** whether activity may await human/agent participation, and how its outstanding obligation is correlated and resumed.
- **State revalidation:** what information/version assumptions must be checked again before producing consequential effects.

**These are questions for design review, not accepted interface fields.** This DRP does not approve a specific lock, queue, lease, scheduler, transaction or resumption algorithm.

## 6. Authority and governance boundaries

1. **Mneme:** authoritative governed information access interface; no direct business-logic bypass to storage or cache.
2. **Mnemosyne:** authoritative persistence and related durability contracts.
3. **Digital Twin/Behaviour:** interpretation and entity-centred coordination within its governed responsibilities; it does not confer independent unrestricted data or command authority.
4. **Ponos/Ergon:** operational execution and progression according to existing responsibilities.
5. **Praxis/Petasos:** governed non-Digital-Twin routing/publication/subscription responsibilities remain unchanged.
6. **Themis:** each disclosure and action remains subject to the required authorisation checks, including those originating in Agora and agent interactions.
7. **Kleio/Logging/Provenance:** continue as distinct concerns. Agora is not the authoritative audit, log, provenance or transaction-history store.
8. **Agora/Iris:** presentation and interaction projections only; they do not acquire business-state or scheduling authority.

## 7. Desired architectural outcomes / conformance tests

A satisfactory architecture should demonstrate that:

1. A sequence-sensitive HL7v2-derived processing path can meet defined order/timeliness obligations while another Behaviour on the same Digital Twin waits for a practitioner response.
2. The framework does **not** discard or coalesce Stimuli solely because they arrived close together or because a later state exists; a Behaviour's contract and information semantics govern such decisions.
3. An Ergon/Behaviour normally receives anticipated information with minimal developer-authored acquisition logic and can deliberately request additional authorised information.
4. A long-duration activity does not require indefinite ownership of a processing thread or global exclusion over all Digital Twin Behaviours.
5. The activity can distinguish the information basis it previously used from information acquired later, and respects accepted update/conflict rules.
6. A patient-oriented Agora Room may project related interactions from multiple Behaviours/Ergons without mirroring the whole patient record or relocating authoritative state into Matrix.
7. The same governed interaction can be realised through Agora or an Iris application without making developer-authored business logic dependent on presentation technology.
8. Failure or absence of Agora does not prevent essential non-UI processing or cause the loss of accepted business obligations.
9. Existing implementation increments, accepted architecture and current Junie assignments remain unaffected by this proposal.

## 8. Questions requiring Solution Architect determination

**DR-1 — Behaviour classification.** Are reflexive/temporal, interpretive and business/cognitive responsibilities formal classifications, composable contract features, or simply useful explanatory groupings?

**DR-2 — Ordering boundaries.** What precisely identifies an ordered stream or causal dependency, and which subsystem enforces it? In particular, distinguish Pragma arrival order, delivery order, eligibility, execution and completion.

**DR-3 — Significance and downstream stimulation.** How do Behaviours express interpreted business significance and stimulate other Behaviours while preserving correlation and provenance?

**DR-4 — Long-duration activity ownership.** What is the durable and authoritative representation of an outstanding human/agent interaction or cognitive obligation? How does it resume, expire, compensate or cancel?

**DR-5 — Working context.** How does the established Pragmaton/Adhoc Information Access contract apply to Digital Twin Behaviours? What is the consistency and revalidation expectation across long-running activity boundaries?

**DR-6 — Agora projection.** What is the identity and lifecycle of a contextual Agora Room, particularly when it combines activity from multiple Behaviours and Ergons?

**DR-7 — Iris-Workflow contract.** What are the minimum technology-neutral developer-facing interaction semantics, and how do they relate to existing Ponos/Ergon and Digital Twin responsibilities?

**DR-8 — Technology selection.** Does Agora become a supported parallel Iris interaction environment, and under which circumstances? Matrix/Element, widgets and Grafana remain candidate implementation technologies; no selection is made here.

**DR-9 — Scope and roadmap.** Which of these capabilities are necessary for R0.5.0, and which belong to subsequent increments? No backlog or roadmap change is authorised.

## 9. Explicit non-decisions

This proposal does **not**:

- rename or replace Pragmaton, Context Load, Adhoc Resource Access or Adhoc Search;
- establish `Mneme.Worldview` as a separately deployed service;
- define new authoritative Information Units, Pragma fields, Behaviour types, task records or database schemas;
- mandate an AI agent, jBPM, Matrix, Element, Grafana or any other runtime framework;
- assert that all Digital Twin activity uses a sequential pipeline or that all business activity is asynchronous;
- authorise dropping individual information events in transit or relaxing downstream sequencing obligations;
- replace Iris-Clinical, Iris-Administration or Iris-Workflow;
- authorise code changes, Git operations, backlog updates or changes to existing implementation assignments.

## 10. Review and succession

Review this DRP against the **current accepted Architecture Continuum** (rather than treating older draft documents as normative). Reuse existing architectural elements where their identity and contracts suffice; expose any genuine gap explicitly. If accepted, record decisions using the normal Harmonia design-review/HCRL process before producing implementation backlog changes.

**Proposed next review focus:** DR-1 (classification versus composable execution semantics), followed by DR-2 (ordering/causality). These decisions materially constrain any later Iris-Workflow and Agora implementation design.
