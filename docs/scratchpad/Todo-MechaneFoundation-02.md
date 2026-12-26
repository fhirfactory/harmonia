# Mechane Foundation — ProcessingPlant

## 1. Objective

Introduce the ProcessingPlant abstraction as the common application runtime foundation for Harmonia Java applications.

This work continues the Mechane Foundation engineering activity under the existing branch-scoped engineering dispensation on `feature/BL-0016-Mechane-Foundation`.

Preserve the previously implemented Calliope and Mechane Foundation contracts unless a change is necessary to accommodate the requirements described herein.

## 2. ProcessingPlant abstraction

Introduce `ProcessingPlant` as an abstract specialisation of `MechaneSoftwareComponent`.

ProcessingPlant is the common runtime foundation for all Harmonia Java applications, including:

- Kybernetes Central and Satellite.
- Themis Central and Satellite.
- Echo Central and Satellite.
- Kleio Central and Satellite.
- Clinical and non-clinical information processing applications.
- Other Harmonia Java-based operational applications.

The sole application-level exception is `harmoniaCLI`, which operates as an administrative and diagnostic client outside the ProcessingPlant runtime abstraction.

ProcessingPlant shall remain agnostic to the application-specific capabilities implemented by its inheritors.

## 3. Design principles

ProcessingPlant is responsible for lifecycle choreography.

Individual participating capabilities remain responsible for their respective:

- Implementation.
- Resource ownership.
- Configuration application.
- Initialisation semantics.
- Startup semantics.
- Operational readiness.
- Stopping semantics.
- Shutdown semantics.
- Metrics instrumentation.

ProcessingPlant shall not absorb capability-specific implementation logic.

All delegated capabilities shall be accessed through CDI-injected Java interfaces. Avoid direct construction or injection of concrete capability implementations.

ProcessingPlant lifecycle methods shall remain small, readable and explicitly concerned with choreography.

## 4. Lifecycle specialisation

ProcessingPlant shall implement the lifecycle hooks inherited from `MechaneSoftwareComponent` as final methods.

Introduce the following protected abstract specialisation hooks:

```java
protected abstract void initialiseProcessingPlantInheritor();

protected abstract void startProcessingPlantInheritor();

protected abstract void stopProcessingPlantInheritor();

protected abstract void shutdownProcessingPlantInheritor();
```

The inherited lifecycle implementations shall follow the following pattern:

```java
@Override
protected final void initialiseComponent() {
    // ProcessingPlant initialisation choreography
    // Invoke initialiseProcessingPlantInheritor()
    // at the appropriate point.
}

@Override
protected final void startComponent() {
    // ProcessingPlant startup choreography
}

@Override
protected final void stopComponent() {
    // ProcessingPlant stopping choreography
}

@Override
protected final void shutdownComponent() {
    // ProcessingPlant shutdown choreography
}
```

The ProcessingPlant inheritor shall not be able to bypass the common lifecycle choreography.

Preserve the existing `MechaneSoftwareComponent` lifecycle state machine, serialisation, failure handling and identity establishment semantics.

## 5. Configuration bootstrap

ProcessingPlant represents the root of the local application configuration hierarchy.

The ProcessingPlant XML configuration file shall contain the configuration required for the ProcessingPlant and its contained components, including applicable:

- Workshops.
- Ergons.
- MechaneWorkers.
- Endpoints.
- Infrastructure capabilities.

Introduce a dedicated `ProcessingPlantConfigurationLoader` capability, accessed through a CDI interface.

The loader is responsible for loading, parsing, validating and assembling the initial configuration representation.

ProcessingPlant shall not directly implement XML parsing or configuration assembly.

Preserve the established separation between configuration loading and configuration management.

### 5.1 Two-stage configuration management

Configuration management comprises two distinct stages:

**Initial configuration bootstrap**

`initialConfigurationBootstrap()`

Establish the local configuration using the ProcessingPlant XML configuration file.

ProcessingPlant choreographs the bootstrap activity. Kybernetes owns the ConfigurationServer capability and its managed configuration state.

**Configuration reconciliation**

`configurationReconciliation()`

Kybernetes reconciles the initially bootstrapped configuration with the applicable authoritative configuration.

Kybernetes retains responsibility for subsequent configuration management and reconciliation.

### 5.2 Bootstrap independence

ProcessingPlant initialisation shall not require an already operational Kybernetes Central or Satellite.

In particular:

```java
public class KybernetesCentral extends ProcessingPlant
```

```java
public class KybernetesSatellite extends ProcessingPlant
```

The bootstrap design shall accommodate these specialisations without recursive initialisation, circular operational dependencies or artificial readiness declarations.

ProcessingPlant may complete initialisation using its bootstrapped configuration.

Permission to commence operational activity remains subject to applicable readiness, authorisation and configuration requirements.

## 6. Delegated infrastructure capabilities

The following capability allocations shall be preserved.

| Capability interface | Owning capability |
|---|---|
| ProcessingPlantConfigurationLoader | Mechane configuration infrastructure |
| ConfigurationServer | Kybernetes |
| ComponentRegistry | Kybernetes |
| MetricsBroker | Kybernetes |
| ThreadManagement | Mechane-Moirai |
| SubscriptionManagement | Mechane-Mesh |
| PublicationManagement | Mechane-Mesh |
| Petasos connectivity interface | Petasos |
| CamelEngineManagement | Mechane Camel infrastructure |
| PolicyDecisionPoint | Themis |
| AuditForwarder | Kleio |
| LogForwarder | Echo |

Reuse existing interfaces where available.

Do not introduce duplicate abstractions or speculative generic agent interfaces.

The precise Petasos connectivity interface name remains to be established.

### 6.1 ComponentRegistry

ProcessingPlant shall invoke the appropriate Kybernetes capability to establish the local component registry.

Kybernetes retains exclusive ownership of the underlying registry structures and their mutation.

ProcessingPlant may query ComponentRegistry to determine the observed readiness of contained components.

Do not introduce a duplicate component registry or a separate Java object hierarchy representing logical containment.

### 6.2 Mechane-Moirai

Mechane-Moirai provides the `ThreadManagement` capability.

ProcessingPlant and its contained components shall be able to utilise this shared capability.

Thread management implementation details, including executor services, thread pools and virtual threads, remain encapsulated within Mechane-Moirai.

### 6.3 Mechane-Mesh

Mechane-Mesh provides the `SubscriptionManagement` and `PublicationManagement` capabilities.

Publication and subscription participation shall be determined by ProcessingPlant configuration.

Do not require publication or subscription participation where the application does not require it.

### 6.4 Petasos

Petasos connectivity shall be configuration-dependent.

Do not require Petasos connectivity for ProcessingPlants that do not participate in Petasos-managed processing activities.

## 7. Camel Engine management

Introduce or reuse the `CamelEngineManagement` CDI interface.

Camel Engine support shall be:

- Enabled by default.
- Explicitly disableable through ProcessingPlant configuration.
- Based on a single shared CamelContext per ProcessingPlant.
- Managed exclusively through CamelEngineManagement.

ProcessingPlant owns the shared Camel Engine lifecycle.

Individual Workshops, Ergons, MechaneWorkers and Endpoints own their respective route definitions and register them through CamelEngineManagement.

### 7.1 Camel Engine initialisation

During initialisation:

- Establish the CamelContext.
- Apply the applicable configuration.
- Configure metrics instrumentation.
- Register applicable metric definitions.
- Make the Camel Engine available for route registration.

Initialisation shall not automatically commence message processing.

### 7.2 Camel Engine startup

During startup:

- Ensure the required contained components have initialised.
- Ensure instrumentation is active for registered routes.
- Start the Camel Engine.
- Enable configured metric collection and reporting.

### 7.3 Camel Engine stopping

Stop operational processing whilst retaining registered route definitions and the resources necessary to support subsequent restart.

### 7.4 Camel Engine shutdown

Release the Camel Engine resources at the appropriate stage of the ProcessingPlant shutdown sequence.

## 8. Metrics instrumentation

Metrics configuration is an integral part of capability initialisation and startup.

This principle applies to Camel Engine Management, Mechane-Moirai, Mechane-Mesh and other applicable ProcessingPlant capabilities.

Each capability shall own its instrumentation implementation.

Kybernetes provides the common metrics infrastructure through MetricsBroker.

ProcessingPlant choreographs the establishment of these capabilities but shall not implement their capability-specific instrumentation.

Instrumentation shall be established sufficiently early to observe initialisation and startup activities, subject to bootstrap availability.

## 9. Startup choreography

ProcessingPlant is the startup choreographer.

Kybernetes participates in that choreography as a capability provider. It does not own ProcessingPlant startup sequencing.

ProcessingPlant shall:

- Establish the initial local configuration.
- Establish the applicable local component registry.
- Establish thread management.
- Establish metrics infrastructure.
- Establish applicable Mesh publication and subscription capabilities.
- Establish applicable Petasos connectivity.
- Initialise the Camel Engine where enabled.
- Invoke the appropriate inheritor lifecycle hook.
- Evaluate readiness before commencing operational processing.

This list identifies the required choreography activities. Detailed initialisation ordering shall respect actual capability dependencies.

ProcessingPlant shall determine startup readiness using its declared configuration and the observed component states available through ComponentRegistry.

Do not rely upon incidental CDI initialisation ordering or arbitrary startup delays.

Do not introduce a separate startup coordinator.

Distinguish bootstrap readiness, component initialisation readiness and operational readiness.

## 10. Shutdown choreography

ProcessingPlant shall implement the following mandatory relative shutdown sequence.

| Stage | Capability |
|---:|---|
| 01 | General processes |
| 02 | Kleio — Audit |
| 03 | Camel Engine |
| 04 | Themis — Authorisation |
| 05 | Echo — Logging |
| 06 | Mechane-Moirai — Thread Management |
| 07 | Mechane-Mesh — Communications |

General processes include applicable application-specific processing and contained Workshops, Ergons, MechaneWorkers and Endpoints.

The inheritor shutdown hook shall participate in the general processes stage.

Each capability owns its respective shutdown semantics, including applicable draining, completion criteria and resource release.

ProcessingPlant owns the shutdown sequencing.

The shutdown sequence shall not be an incidental consequence of CDI destruction ordering.

Capabilities that are not enabled or applicable shall not require artificial initialisation merely to participate in shutdown.

Mechane-Mesh final shutdown shall not depend upon Moirai-managed executors or Echo logging, as these capabilities will already have shut down.

Local-Logger shall remain available throughout the shutdown process, including after Echo termination.

Preserve existing mandatory audit, authorisation and logging obligations. Identify any dependency conflicts exposed by the prescribed shutdown sequence rather than silently changing the sequence.

## 11. Implementation scope

This increment establishes the ProcessingPlant foundation and its capability contracts.

It does not authorise:

- Wholesale refactoring of existing infrastructure applications.
- Complete implementation of Mechane-Moirai.
- Complete implementation of Mechane-Mesh.
- Complete implementation of Petasos connectivity.
- Replacement of existing Kybernetes, Themis, Echo or Kleio runtime implementations.
- Speculative implementation of future application capabilities.

Where a required capability is not yet available, establish the minimum appropriate contract and document the outstanding implementation dependency.

Do not introduce production no-op implementations, fabricated readiness or false operational success.

## 12. Engineering verification

Provide focused engineering verification covering:

- ProcessingPlant inheritance and lifecycle specialisation.
- CDI interface-based injection and proxy compatibility.
- Configuration bootstrap and identity establishment.
- Bootstrap independence from operational Kybernetes connectivity.
- Lifecycle choreography and inheritor hook invocation.
- Configuration-dependent capability participation.
- Separation of Camel Engine initialisation and startup.
- Metrics configuration and instrumentation ordering.
- Startup readiness evaluation.
- Mandatory shutdown sequencing.
- Failure propagation and preservation of lifecycle semantics.
- Absence of duplicate component registry ownership.

Use controlled test implementations of delegated capabilities to verify choreography independently of infrastructure capabilities that have not yet been implemented.

Retain comprehensive semantic JavaDoc.

Record implementation decisions, unresolved dependencies, verification results and any deviations in the existing Mechane Foundation engineering notes.

## 13. Engineering governance

Continue under the existing branch-scoped engineering dispensation.

Do not undertake intermediate architecture publication, HCRL closure, formal candidate acceptance or backlog reconciliation.

Preserve the evidence required for subsequent consolidated architecture and software reconciliation.

Do not stage, commit, push, merge, tag or transition Git branches without explicit Solution Architect authorisation.
