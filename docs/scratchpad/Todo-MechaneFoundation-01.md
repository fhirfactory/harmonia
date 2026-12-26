# Mechane Foundation — MechaneSoftwareComponent

## Objective

Establish the common runtime foundation for Harmonia software components.

Introduce MechaneSoftwareComponent as a reusable abstract base class suitable for ProcessingPlant, Workshop, MechaneErgon, MechaneWorker, MechaneEndpoint and infrastructure component implementations.

The objective is to establish a practical engineering foundation that can subsequently be refined through implementation and refactoring of its consumers.

## 1. Module allocation

Introduce a dedicated Mechane Foundation module, following existing repository naming and dependency conventions.

The foundation must be independently consumable without requiring the complete Mechane information processing framework.

```java
public abstract class MechaneSoftwareComponent
        <C extends ConfigurationObject>
        extends SoftwareComponent {
}
```

Use the revised Calliope SoftwareComponent identity contract.

## 2. CDI integration

Concrete MechaneSoftwareComponent implementations are CDI-managed ApplicationScoped beans.

Use PostConstruct to invoke common component initialisation and PreDestroy to invoke common component shutdown.

Distinguish CDI instantiation from logical runtime containment.

Do not require parent components to manually construct or initialise their contained CDI beans.

## 3. Existing capability interfaces

Review and reuse the capability interfaces established by Architecture 1.1.50:

- ComponentRegistry
- MetricsBroker
- ConfigurationServer
- PolicyDecisionPoint
- AuditForwarder
- LogForwarder

Kybernetes provides ComponentRegistry, MetricsBroker and ConfigurationServer.

Themis provides PolicyDecisionPoint.

Kleio provides AuditForwarder.

Echo provides LogForwarder.

Component-specific Policy Enforcement Points remain within the component.

Consume capability interfaces rather than concrete infrastructure agent implementations.

Do not introduce redundant agent interfaces, intermediary service abstractions or circular module dependencies.

## 4. Identity and configuration bootstrap

Concrete specialisations provide:

```java
protected abstract Topic specifyComponentConcept();

protected abstract Optional<Topic> specifyComponentName();
```

The optional Name Topic is a configuration selection discriminator.

Retrieve the component configuration through ConfigurationServer using the Concept Topic and optional Name Topic.

Derive the Role Topic from the resolved configuration.

Construct the Instance Topic using the agreed Calliope identity construction capability.

Generate the underlying instance UUID locally.

Establish SoftwareComponent identity once during initialisation.

Retain the established identity throughout the lifetime of the CDI-managed component, including stop/start cycles.

Review the existing Kybernetes configuration bootstrap design before implementing this sequence.

Do not introduce a separate configuration distribution mechanism.

## 5. Configuration ownership

Maintain the specialised configuration snapshot using:

```java
private final AtomicReference<C> configuration =
        new AtomicReference<>();
```

Configuration snapshots must be deeply immutable.

Provide a public configuration accessor.

Support replacement of the complete configuration snapshot.

Provide:

```java
public boolean supportsDynamicConfiguration() {
    return false;
}

public final void updateConfiguration(C proposedConfiguration);

protected abstract void applyConfiguration(C proposedConfiguration);
```

Dynamic configuration is explicitly opt-in.

Permit configuration replacement while STOPPED, independently of dynamic configuration support.

Serialise configuration application against lifecycle operations.

Publish the proposed configuration only after successful application.

Preserve the previously published snapshot on failure.

Preservation of the previous snapshot does not imply rollback of partially applied runtime changes.

## 6. Operational state

Maintain the independently observable operational state using:

```java
private final AtomicReference<OperationalState> operationalState =
        new AtomicReference<>(
                new OperationalState(OperationalStatusEnum.UNKNOWN));
```

Provide public observation and protected mutation methods.

Reject null state replacements.

Operational state represents the component's assessed ability to fulfil its intended role.

Do not conflate operational health with lifecycle progression.

## 7. Lifecycle state

Introduce a LifecycleStateEnum containing:

- UNINITIALISED
- INITIALISING
- INITIALISED
- STARTING
- STARTED
- STOPPING
- STOPPED
- SHUTTING_DOWN
- SHUTDOWN
- FAILED

Maintain lifecycle state through an AtomicReference.

Initial state is UNINITIALISED.

Lifecycle state mutation is exclusively controlled by common lifecycle orchestration.

Provide public lifecycle state observation.

## 8. Lifecycle orchestration

Use the Template Method pattern:

```java
public final void initialise();
public final void start();
public final void stop();
public final void shutdown();

protected abstract void initialiseComponent();
protected abstract void startComponent();
protected abstract void stopComponent();
protected abstract void shutdownComponent();
```

Use a dedicated component-local ReentrantLock to serialise lifecycle operations and configuration application.

Do not impose the ProtectedResource acquisition timeout upon lifecycle operations.

Ensure lock release on exceptional completion.

Support the following normal transitions:

- UNINITIALISED to INITIALISED.
- INITIALISED to STARTED.
- STARTED to STOPPED.
- STOPPED to STARTED.
- INITIALISED or STOPPED to SHUTDOWN.

Use the corresponding transient lifecycle states during execution.

Repeated operations against their achieved lifecycle state are idempotent no-ops.

Reject unsupported transitions with IllegalStateException.

Shutdown automatically performs the stop sequence when the component is STARTED.

Permit shutdown from FAILED to support cleanup of partially initialised resources.

Do not permit direct reinitialisation or restart from FAILED.

## 9. Lifecycle failure handling

On lifecycle operation failure:

- Establish FAILED lifecycle state.
- Establish FAILED operational status.
- Provide an appropriate reason and description.
- Preserve and propagate the original exception.

Do not introduce automatic retries, rollback or restart.

Specialised shutdown implementations must accommodate partially established resources.

## 10. Component registration and containment

ComponentRegistry is the authoritative local runtime topology capability.

Do not maintain direct Java parent references or generic child collections within MechaneSoftwareComponent.

Resolve logical containment through ComponentRegistry using the established component identity Topics.

Kybernetes exclusively owns mutation of the underlying component registry structures.

The envisaged internal Kybernetes structures are:

```java
ConcurrentHashMap<Topic, List<Topic>> functionMap;

ConcurrentHashMap<Topic, List<Topic>> instanceContainmentMap;

ConcurrentHashMap<Topic, ComponentStatus> statusMap;
```

These are implementation structures, not additional public capability interfaces.

Register components after identity establishment and before specialised initialisation, where supported by infrastructure readiness.

Report operational state through the existing ComponentRegistry contract.

Review existing self-registration and bootstrap provisions for infrastructure components.

Do not introduce recursive CDI initialisation or fabricate infrastructure readiness.

## 11. Deferred engineering activities

Do not attempt to complete the following within this initial foundation activity:

- Full heartbeat and watchdog orchestration.
- Detailed metrics collection behaviour.
- Complete infrastructure bootstrap sequencing.
- ProcessingPlant and Workshop container implementations.
- Full refactoring of Themis, Echo, Kleio and Kybernetes.
- Mechane Mesh and JGroups integration.

These will be addressed incrementally through subsequent engineering activities.

Do not introduce speculative abstractions to accommodate them.

## 12. Verification and engineering approach

Review the existing implementation and Architecture 1.1.50 capability contracts before introducing changes.

Reuse existing classes and interfaces wherever appropriate.

Provide complete semantic JavaDoc and focused unit/component verification of the implemented contracts.

Identify material implementation conflicts requiring Solution Architect input.

Subject to the branch-scoped engineering dispensation, defer formal architecture reconciliation, HCRL updates, candidate acceptance and consolidated solution-wide verification.

Preserve existing governance artefacts and historical evidence.

Provide a concise implementation summary and test results.

Do not commit, push, merge, tag or transition Git branches without explicit Solution Architect authorisation.
