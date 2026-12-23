
# BL-0016 — Mechane Mesh Framework

**Revision:** 000.001  
**Status:** Draft — Solution Architect Review  
**Development Branch:** `feature/mechane-introduction-and-refactoring`

## 1. Objective

Establish the Harmonia Mechane::Mesh framework as the common distributed communications, participation and operational visibility foundation for Harmonia SoftwareComponents.

The framework shall consolidate the existing distributed communications capabilities within Harmonia and incorporate applicable, proven engineering patterns from the Pegacorn BuildingBlocks Endpoint framework.

The framework shall support concurrent, active-active participation by multiple Instances of a Participant Concept, without imposing application-level primary/standby relationships.

## 2. Software Component Structure

The Mechane::Mesh framework shall comprise three principal modules.

### 2.1 Mechane::Mesh::Core

Provide the shared data model and associated contracts localised to the Mechane::Mesh framework.

Responsibilities include:

- Participant Concept representation.
- Participant Instance representation.
- Participant and Instance identity.
- Information Exchange representation.
- Heartbeat representation.
- Message and remote invocation contracts.
- Mesh configuration models.
- Mesh membership and operational observation models.
- Common interfaces, enumerations and supporting data structures.

Mesh::Core shall not depend upon the Mesh::Endpoint or Mesh::Bridge implementations.

Existing Harmonia common data models shall be reused where appropriate rather than unnecessarily duplicated.

### 2.2 Mechane::Mesh::Endpoint

Provide the Java-native distributed communications and Endpoint framework, incorporating JGroups cluster services.

Responsibilities include:

- JGroups configuration, initialisation and lifecycle management.
- Cluster membership management.
- Participant and Instance registration, discovery and resolution.
- Association of logical Participant and Instance identities with underlying communications addresses.
- Instance viability assessment and heartbeat management.
- Point-to-point and group messaging.
- Publication and subscription.
- Remote Method Invocation (RMI).
- Logical Participant-level and explicit Instance-level communications.
- Concurrent participation by multiple equivalent Instances.
- Communications failure detection and recovery.
- Provision of operational observations for Kybernetes.
- Integration with Themis for applicable authentication and authorisation enforcement.

The Endpoint framework shall draw upon the existing Pegacorn BuildingBlocks Endpoint implementation where appropriate.

JGroups-specific implementation details should be encapsulated within the Mesh framework rather than unnecessarily exposed to consuming SoftwareComponents.

### 2.3 Mechane::Mesh::Bridge

Provide the infrastructure necessary to facilitate Mesh connectivity and participation by SoftwareComponents that cannot directly utilise the Java-native Endpoint framework.

Responsibilities include:

- JGroups Repeater infrastructure.
- Support for a deployment comprising three concurrently operational Repeater Instances.
- Facilitation of JGroups cluster discovery and connectivity.
- HTTP/HTTPS-based Python-Bridge services.
- Bidirectional communications between Python SoftwareComponents and Java-native Mesh Participants.
- Preservation of logical Participant and Instance identities across the Bridge.
- Support for messaging, registration, heartbeat and remote invocation contracts applicable to non-Java Participants.
- Bridge availability, operational status and metrics.
- Integration with Themis for applicable authentication and authorisation enforcement.

The Bridge shall not become an exclusive communications intermediary for Java-native Mesh Participants.

## 3. Architectural and Engineering Principles

The implementation shall preserve the following conceptual distinctions:

1. **Participant Concept:** The logical capability represented by a Participant, identified using the Harmonia Topic model.
2. **Participant Instance:** A concrete runtime realisation of a Participant Concept.
3. **Information Exchange and Heartbeat:** The communications relationships and mechanisms through which Instance viability is established.
4. **Message and RMI:** The mechanisms through which Participants exchange information and invoke capabilities.

Multiple Instances of a Participant Concept shall be capable of concurrent operation.

Cluster membership shall not, by itself, establish Participant viability, application readiness or authorisation to exchange information.

The framework shall avoid unnecessary dependencies upon higher-level Harmonia services and shall explicitly address bootstrap and circular dependency considerations.

## 4. Operational Visibility

Mechane::Mesh shall provide the foundational observations necessary for Kybernetes to establish and maintain its understanding of distributed operational Current-State.

These observations shall include, where applicable:

- Registered Participant Concepts.
- Registered Participant Instances.
- Cluster membership.
- Instance availability and viability.
- Heartbeat freshness.
- Communications relationships.
- Communications failures.
- Membership changes.
- Repeater and Bridge availability.
- Communications metrics.

Mechane shall provide observations of the distributed communications environment. Responsibility for reconciliation against Operational-Target-State shall remain with Kybernetes.

The investigation of common SoftwareComponent identity, lifecycle, status and metrics capabilities shall inform the development of the Mesh framework.

## 5. Existing Software Refactoring

This Backlog Item includes authority, once approved, to refactor existing Harmonia software where necessary to introduce, integrate and validate the Mechane::Mesh framework.

Applicable software includes, but is not limited to:

- Themis.
- Echo.
- Kybernetes.
- Kleio.
- Associated shared models, configuration frameworks and test infrastructure.

Existing functional behaviour, security obligations, persistence guarantees and application-level high-availability capabilities shall be preserved.

Existing communications implementations may be progressively replaced by equivalent Mechane::Mesh capabilities.

## 6. Configuration

The framework shall utilise externally managed startup configuration consistent with Harmonia engineering conventions.

Configuration responsibilities shall be appropriately separated into configuration data models, configuration loaders and configuration managers.

Deployment topology, cluster membership configuration, communications parameters and Bridge configuration shall not be unnecessarily hard-coded within consuming SoftwareComponents.

## 7. Verification Objectives

Verification shall demonstrate:

- Java-native Mesh participation.
- Multiple concurrently operational Instances of a Participant Concept.
- Participant and Instance discovery.
- Point-to-point and group communications.
- Remote Method Invocation.
- Heartbeat and Instance viability assessment.
- Instance departure, failure and re-entry.
- Cluster partition and subsequent recovery behaviour.
- Concurrent Repeater operation.
- Python Participant registration and bidirectional communications.
- Preservation of Participant and Instance identity across the Bridge.
- Applicable Themis authorisation enforcement.
- Availability of operational observations to Kybernetes.
- Preservation of existing functional behaviour in refactored Harmonia components.

Detailed verification criteria and test plans shall be established as the framework implementation matures.

## 8. Development and Architecture Governance

This Backlog Item, upon explicit approval by the Solution Architect, establishes the software development authority for the introduction of Mechane::Mesh and the associated refactoring.

In accordance with the Solution Architect's existing direction, formal architecture compliance checking and architecture change-management activities are suspended for development undertaken on:

`feature/mechane-introduction-and-refactoring`

During this development activity:

- The existing architecture shall remain available as an informative reference.
- Architectural inconsistencies shall not independently constitute blockers to authorised development.
- Engineering discoveries, significant design decisions and architectural departures shall be retained for subsequent reconciliation.
- Unresolved engineering decisions shall be referred to the Solution Architect where necessary.
- Existing security, safety and functional integrity obligations shall continue to apply.

Upon completion of the refactoring, a consolidated architecture review, change-management, documentation and verification exercise shall be undertaken before formal release acceptance and promotion to mainline.

No intermediate architecture release is required solely to authorise individual implementation activities within the scope of this Backlog Item.

## 9. Completion Criteria

The Backlog Item shall be considered complete when:

- Mesh::Core, Mesh::Endpoint and Mesh::Bridge have been implemented.
- The framework's principal communications and participation capabilities have been demonstrated.
- Applicable existing Harmonia components have been refactored and verified.
- Outstanding deficiencies and limitations have been documented.
- The consolidated architecture reconciliation exercise has been completed.
- The Solution Architect has formally accepted the resulting implementation.