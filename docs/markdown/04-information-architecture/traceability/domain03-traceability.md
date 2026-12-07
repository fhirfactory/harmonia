# Domain 03 to Domain 04 Traceability Framework

<a id="1-the-four-tier-derivation-framework"></a>

## 1. The Four-Stage Derivation Framework

The Information Architecture (Domain 04) is derived systematically from the business semantics established in the Business Architecture (Domain 03).

Information Concepts, Relationships and Assemblies trace through established business responsibility using the following four-stage derivation framework. It does not allocate Capability Tiers or require invented hierarchy, Feature associations or dependencies:

```text
1. Business Capability / Feature (Domain 02 / Domain 03)
      ↓ delivers
2. Business Function / Process (Domain 03)
      ↓ establishes
3. Business Information Responsibility (Domain 03 Matrix)
      ↓ realised as
4. Domain 04 Information Concepts, Relationships & Assemblies
```

```mermaid
graph TD
    CAP["1. Owning Business Capability / Feature<br/>(Domain 02 / Domain 03)"]
    FUNC["2. Business Function / Stateful Process<br/>(Domain 03 Behaviour & Processes)"]
    RESP["3. Business Information Responsibility<br/>(Domain 03 Ownership Matrix)"]
    D04["4. Domain 04 Information Concepts, Relationships & Assemblies<br/>(Entities, Activities, Events, Assertions, Definitions, Assemblies)"]

    CAP -->|"delivers"| FUNC
    FUNC -->|"establishes & governs"| RESP
    RESP -->|"formally realised as"| D04
```

### 1.1 Traceability Principles
1. **Derivation, Not Redefinition**: Domain 04 does not invent new business capabilities or alter the ownership boundaries established in Domain 03.
2. **Purity of Information Responsibilities**: The Business Information Responsibility matrix (`docs/markdown/03-business-architecture/information-responsibility/information-responsibility.md`) is the authoritative source for architectural information responsibilities. Architectural information responsibility is a capability property and is distinct from the governance role of `Information Steward`.
------- Legacy Content - Superseded ------- Start ------
Superseded by (accepted Architecture 1.1.36/001):
[Architecture Authoring Praxis](../../../../enterprise-architecture/governance/architecture-authoring-praxis.md#business-to-information-traceability) for the bounded material below.
---------------------------------------------------------

3. **Bounded Responsibility Derivation**: Information Concepts for which Harmonia claims architectural responsibility SHALL trace to an owning Domain 03 Information Responsibility. Referenced, consumed, externally authoritative or contextual Information Concepts may be represented where required to discharge a traced Harmonia responsibility, but SHALL NOT thereby acquire Harmonia ownership or authority.
4. **Truthful Traceability**: Under [AX-17](../../governance/architectural-axioms.md#ax-17), traceability represents established relationships and explicitly preserves unestablished ones. Unresolved Capability Tier, complete ancestry or full Canonical ID does not prevent derivation from an established owning element and responsibility. Candidates remain non-authoritative until accepted.


------- Legacy Content - Superseded ------- Finish ----

---

## 2. Representative Derivation Examples

The following representative examples demonstrate how Domain 03 capabilities, functions, and information responsibilities realise concrete Domain 04 Information Concepts, Relationships, and Assemblies:

### 2.1 Representative Example 1: Health Service Administration (Mandatory Reference)

------- Legacy Content - Superseded ------- Start ------
Superseded by (accepted Architecture 1.1.37/001):
[Maintained successor](../../../../enterprise-architecture/governance/architecture-authoring-praxis.md#healthcare-service-trace-reference) for the bounded material below.
---------------------------------------------------------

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

Under the [Business ownership matrix](../../03-business-architecture/information-responsibility/information-responsibility.md#2-canonical-business-information-ownership-matrix), Health Service Administration owns the mapping associations; it does not own the mapped Provider, Location or Practitioner entities. The example references their participation without transferring their established information responsibility or originating authority. This clarification adds no Business relationship or replacement service-binding model.


------- Legacy Content - Superseded ------- Finish ----

### 2.2 Representative Example 2: Person Identity Administration

```text
Person Identity (Capability / Feature: Cross-Authority Identifier Correlation)
    ↓ delivers
Correlate Person Identifiers (Function)
    ↓ establishes
Person Identity Record, Identifier Namespace Bindings, Cross-Authority Correlation Graph (Information Responsibility)
    ↓ realised as
Person (Entity)
Identifier Namespace Binding (Assertion)
Cross-Authority Correlation Link (Relationship with Qualification & Authority)
```

<a id="23-representative-example-3-clinical-order-administration"></a>

### 2.3 Representative Example 3: Order Administration

```text
Order Administration (Capability)
    ↓ established Features
FEAT-SA-11 — Order Request Ingestion
FEAT-SA-12 — Order Destination Resolution & Routing
FEAT-SA-13 — Order Closed-Loop Progression Tracking
FEAT-SA-14 — Order Cancellation & Modification Coordination
    ↓ established Functions / exposed Services
Receive Order Request / Order Requisition Ingress
Resolve Order Destination / Order Dispatch Service
Manage Order Progression / Order Status & Tracking Query
Associate Order Outcome / Order Outcome Notification (Capability-scoped; Feature association not established)
    ↓ governed Process
Closed-Loop Order Progression Process
    ↓ establishes
Clinical Order & Closed-Loop Matrix (Information Responsibility)
Supporting: Clinical Order Master Record, Closed-Loop Tracking Ledger, Order-Result Correlation Matrix
    ↓ realised as
Order (Associated Direction Mechanism)
Order Routing Directive (Assertion / Instruction)
Order-Result Correlation Link (Relationship with Provenance & Status)
```

This retained Foundation example supplies canonical terminology, not Package2 derivation. A ledger/history label does not establish comprehensive retention; correlation does not establish conflict adjudication. Each Function/Service remains in its evidenced owning context without inferring a one-to-one Feature association.

---

### 2.4 Bounded Task / Work Responsibility Basis

The [Task / Work model](../information-families/task-work.md#4-relationship-to-domain03-business-work-classifications)
traces to Workflow & Activity Coordination's established Functions
(`Coordinate Work Order`, `Coordinate To Do`, `Coordinate Synthetic Task`,
`Supervise Activity Timeout / Escalation`) and generic Activity Instance
Registry, Task State Progression Graph and SLA Deadline & Timer Ledger
information responsibilities. Work Order, To Do and Synthetic Task retain
their distinct Business meanings and progression authority.

The authorised Task information concepts distinguish archetype, particular
work, undertaking and governed ActionableTask resolution without assuming
ownership of business meaning or clinical outcome. This responsibility basis
allocates no unestablished definition-authoring/outcome-authority owner or specialised
archetype/undertaking/outcome subclasses. ActionableTask governs its orthogonal
execution-concurrency, outcome-participation and output-rule controls; that
information policy does not transfer originating domain authority.
ReportedTask and remaining detailed TaskOutcome questions remain unresolved.

---

## 3. Scope Boundary for Detailed Model Population

This foundation establishes the canonical derivation mechanism and validates it through representative references.

> **Scope Note**: Full, detailed derivation across the 137 established Strategy Features and their evidenced owning contexts and the complete Domain 03 Business Information Responsibility matrix remains reserved for subsequent, dedicated Domain 04 modelling packages.
