Task-Issued-At: UNRESOLVED

Event source: Instruction-entry timestamp unavailable; SA treatment required

<!-- Copyright (c) 2026 Mark Hunter. SPDX-License-Identifier: GPL-3.0-or-later -->

Codex received the following user assignment with Solution Architect decisions for [BL-0016 revision 000.002](../../../../../../backlog/BacklogItem-0016-Mechane-Foundation.v000.002.md). One instruction covers software-0.0.4/001 design and the linked prospective Architecture 1.1.49/001 review. Outer message fence omitted.

# BL-0016 — Mechane Foundation

## Increment 2 — Design Consolidation and Test Plan

### 1. Assignment

Prepare the detailed engineering Design Note and outcome-based Test Plan for BL-0016 Increment 2, incorporating the following Solution Architect decisions.

Reconcile these decisions against architecture 1.1.48 and BL-0016 revision 000.002. Identify and prepare any necessary architectural changes through the established governance process.

The prospective software development and evidence target remains `software-0.0.4/001`.

Do not implement software as part of this assignment.

### 2. Implementation scope

Increment 2 comprises three sequential implementation steps:

| Step | Scope |
| --- | --- |
| 2A | ProtectedResource concurrency utility |
| 2B | OperationalState, OperationalStatusEnum and ConfigurationObject |
| 2C | Abstract SoftwareComponent |

All capabilities shall reside within Calliope, without dependencies on Mechane or concrete Harmonia subsystems.

Apply the KISS principle throughout. Do not introduce speculative abstractions, generic lifecycle engines or configuration transaction frameworks.

### 3. Step 2A — ProtectedResource

Introduce a general-purpose `ProtectedResource<T>` engineering utility.

#### Engineering decisions

- Encapsulate the resource and its concurrency protection within a single object.
- Use a non-fair `ReentrantLock`.
- Do not provide configurable lock fairness.
- Use `java.time.Duration` for timeout specifications.
- Default acquisition timeout: 1,000 milliseconds.
- Permit an alternative default timeout at construction.
- The established default timeout is immutable.
- Permit explicit per-operation timeout overrides.
- Reject negative timeout durations.
- Zero duration represents an immediate acquisition attempt.
- Introduce a dedicated checked `ProtectedResourceTimeoutException`.
- Propagate `InterruptedException` independently.
- Guarantee lock release when resource operations throw exceptions.
- Do not expose the underlying lock.
- Do not introduce separate readable and writable resource interfaces.

#### API

Provide the following four fundamental operations, each with default and explicit timeout variants:

```
public <R> R read(Function<T, R> operation)
        throws ProtectedResourceTimeoutException,
               InterruptedException;

public void update(Consumer<T> operation)
        throws ProtectedResourceTimeoutException,
               InterruptedException;

public void replace(T replacement)
        throws ProtectedResourceTimeoutException,
               InterruptedException;

public T getAndReplace(T replacement)
        throws ProtectedResourceTimeoutException,
               InterruptedException;
```

The wrapper retains its identity when the contained resource is replaced.

Document the callback access contract explicitly. Mutable resource references must not escape the protected access boundary through callbacks.

`getAndReplace()` supports atomic resource exchange and ownership transfer, permitting subsequent processing of the detached resource outside the lock.

#### Outcome-based acceptance tests

| ID | Required outcome |
| --- | --- |
| PR-01 | Resource can be read successfully. |
| PR-02 | Resource can be updated and replaced. |
| PR-03 | Concurrent compound updates do not lose changes. |
| PR-04 | Readers cannot observe partially completed protected updates. |
| PR-05 | Contended acquisition respects the configured default timeout. |
| PR-06 | Explicit timeout overrides the default. |
| PR-07 | An exception during a protected operation does not leave the resource locked. |
| PR-08 | Interrupted acquisition propagates interruption correctly. |
| PR-09 | Collection and replacement occur as one indivisible operation. |
| PR-10 | Independent protected resources do not block one another. |
| PR-11 | Resource replacement preserves wrapper identity. |
| PR-12 | Failed acquisition does not invoke the supplied operation or modify the resource. |
| PR-13 | Subsequent updates affect the replacement resource rather than the detached resource. |
| PR-14 | Negative timeout durations are rejected. |
| PR-15 | Zero timeout permits immediate acquisition but does not wait for a contended resource. |

Use deterministic concurrency coordination where practical. Avoid tests that depend unnecessarily upon arbitrary thread sleeps.

### 4. Step 2B — Supporting model

#### OperationalStatusEnum

```
public enum OperationalStatusEnum {
    UNKNOWN,
    INITIALISING,
    OPERATIONAL,
    DEGRADED,
    FAILED,
    STOPPING,
    STOPPED
}
```

#### OperationalState

```
public record OperationalState(
        OperationalStatusEnum status,
        String operationalStatusReason,
        String operationalStatusDescription) {

    public OperationalState(OperationalStatusEnum status) {
        this(status, null, null);
    }
}
```

Status is mandatory and non-null. Reason and description are optional.

OperationalState represents the component's actual operational condition. It does not represent execution permission, requested operational state or externally observed availability.

#### ConfigurationObject

```
public class ConfigurationObject {
}
```

ConfigurationObject is a concrete, extensible base class without mandatory attributes.

Configuration objects are treated as immutable once installed, including their nested objects and collections.

Do not introduce a generic configuration-loading or validation framework.

#### Outcome-based acceptance tests

| ID | Required outcome |
| --- | --- |
| OS-01 | Every agreed operational status is representable. |
| OS-02 | Status, reason and description constitute a coherent immutable value. |
| OS-03 | Null operational status is rejected. |
| OS-04 | Reason and description can be omitted. |
| CO-01 | A default ConfigurationObject can be instantiated. |
| CO-02 | Strongly typed configuration specialisations can be defined and used. |

### 5. Step 2C — SoftwareComponent

```
public abstract class SoftwareComponent
        extends ApplicationComponent
```

SoftwareComponent is a non-generic abstract class.

It is intended for significant realised software components, not every Java object or engineering utility.

#### Identity

- Every component possesses an immutable lifetime instance identity.
- Generate a globally unique UUID on instantiation.
- Restart, replacement and replication establish new instance identities.
- Terminated instance identities are never resurrected.
- Concept and Role are mandatory Topic values.
- Concept and Role remain immutable throughout the instance lifetime.
- Preserve the established architecture semantics for component instance references and solution identity.

#### Specification methods

```
public abstract Topic specifyConcept();

public abstract Topic specifyRole();

public ConfigurationObject specifyConfigurationObject() {
    return new ConfigurationObject();
}

public Class<? extends ConfigurationObject>
        specifyConfigurationObjectType() {
    return ConfigurationObject.class;
}

public boolean specifyDynamicConfigurationSupported() {
    return false;
}
```

Evaluate specification methods during initialisation, not through overridable method invocation from the superclass constructor.

Retain the established specification results. Runtime accessors shall not repeatedly evaluate specification methods.

#### Protected resources

Use stable ProtectedResource wrappers for:

- OperationalState.
- ConfigurationObject.

The wrapper identity remains constant throughout the component lifetime.

This supports subsequent registration of the same resources within the hosting ProcessingPlant without duplication or synchronisation between competing copies.

#### Operational state access

```
public OperationalState getOperationalState()
        throws ProtectedResourceTimeoutException,
               InterruptedException;

protected void setOperationalState(OperationalState state)
        throws ProtectedResourceTimeoutException,
               InterruptedException;
```

The component owns its actual operational state.

External observation does not confer authority to modify that state.

#### Configuration access

```
public <T extends ConfigurationObject> T getConfiguration(
        Class<T> configurationType)
        throws ProtectedResourceTimeoutException,
               InterruptedException;
```

Do not parameterise the SoftwareComponent class hierarchy by configuration type.

Installed configuration objects are immutable snapshots.

#### Initialisation

```
@PostConstruct
public void initialise();

protected abstract String additionalInitialisation();

protected void finaliseInitialisation();
```

The initial operational status is UNKNOWN.

Common initialisation:

1. Establish INITIALISING.
2. Establish common identity, specification and configuration attributes.
3. Establish applicable containment associations.
4. Invoke additionalInitialisation().
5. On success, invoke finaliseInitialisation().
6. On failure, establish FAILED and retain the failure information.

The additionalInitialisation() hook returns null on success or an error description on failure.

The default finaliseInitialisation() implementation establishes OPERATIONAL.

Future MechaneSoftwareComponent specialisations will override finaliseInitialisation() to commence watchdog-based operational assessment. Do not implement that capability in Increment 2.

#### Termination

```
@PreDestroy
public void terminate();

protected abstract String additionalTermination();
```

Common termination:

1. Establish STOPPING.
2. Invoke additionalTermination().
3. Attempt common resource cleanup irrespective of specialised termination outcome.
4. Establish STOPPED on success or FAILED on failure.
5. Prevent subsequent operational activity by the terminated instance.

The additionalTermination() hook returns null on success or an error description on failure.

Do not introduce a finaliseTermination() hook.

Jakarta lifecycle callbacks must handle checked exceptions internally. Failure handling must not obscure the original lifecycle failure.

#### Containment

```
public SoftwareComponent getParent();

public Set<SoftwareComponent> getChildren();

protected void registerChild(SoftwareComponent child);

protected void removeChild(SoftwareComponent child);
```

Enforce:

- Zero or one parent.
- Zero or more children.
- Bidirectional association consistency.
- Unique child membership.
- No shared children.
- No containment cycles.
- Immutable child collection snapshots.
- No live reparenting.
- Registration during initialisation and removal accompanying termination.

Parent components determine their required children through their configuration.

Generic SoftwareComponent shall not implement child discovery, reflection-based construction, CDI lookup machinery or configuration-driven composition.

The precise CDI mechanism for establishing parent associations during child creation remains deferred. Identify any resulting limitation in Increment 2 without introducing speculative machinery.

#### Dynamic configuration

Dynamic configuration is explicitly opt-in.

```
protected String applyConfiguration(
        ConfigurationObject proposedConfiguration) {
    return "Dynamic configuration is not supported";
}
```

Components supporting dynamic configuration override both the capability declaration and application hook.

The application hook returns null on success or an error description on failure.

The common framework shall:

- Validate the proposed configuration type.
- Serialise validation, application and replacement.
- Replace the complete configuration object.
- Publish the replacement only after successful application.
- Retain the previous installed configuration on failure.
- Prohibit reconfiguration once termination has commenced.

Specialised implementations are responsible for preserving or restoring effective behaviour following unsuccessful application, or reporting an appropriate operational failure.

Do not introduce a generic rollback engine.

### 6. SoftwareComponent outcome-based acceptance tests

| ID | Required outcome |
| --- | --- |
| SC-01 | Concrete specialisations retain ApplicationComponent semantics. |
| SC-02 | Distinct component instances possess distinct lifetime identities. |
| SC-03 | Concept and Role are mandatory and immutable after establishment. |
| SC-04 | Specification methods are not invoked prematurely during superclass construction. |
| SC-05 | Default configuration is available without specialised configuration declarations. |
| SC-06 | Specialised configuration is accessible through the typed accessor. |
| SC-07 | Incompatible configuration types are rejected. |
| SC-08 | Successful default initialisation establishes OPERATIONAL. |
| SC-09 | Additional initialisation failure establishes FAILED with retained failure information. |
| SC-10 | Unexpected initialisation exceptions are handled without false operational readiness. |
| SC-11 | Specialised finalisation can defer establishment of OPERATIONAL. |
| SC-12 | Operational state updates publish coherent immutable values. |
| SC-13 | Operational state and configuration access propagate acquisition failures. |
| SC-14 | Successful termination establishes STOPPED. |
| SC-15 | Failed termination establishes FAILED without false successful termination reporting. |
| SC-16 | Common cleanup is attempted despite specialised termination failure. |
| SC-17 | Valid parent-child registration establishes consistent inverse associations. |
| SC-18 | Duplicate membership and shared children are prevented. |
| SC-19 | Direct and indirect containment cycles are prevented. |
| SC-20 | External callers cannot modify containment through returned collections. |
| SC-21 | Live reparenting is prohibited. |
| SC-22 | Termination removes applicable active containment membership. |
| SC-23 | Dynamic configuration is disabled by default. |
| SC-24 | Successful supported reconfiguration installs the complete replacement. |
| SC-25 | Failed reconfiguration retains the previous installed configuration. |
| SC-26 | Concurrent reconfiguration requests cannot apply conflicting changes concurrently. |
| SC-27 | Readers observe coherent configuration snapshots. |
| SC-28 | Reconfiguration is prohibited after termination commences. |
| SC-29 | ProtectedResource wrapper identities survive content replacement. |
| SC-30 | Actual Jakarta CDI lifecycle execution invokes initialisation and termination appropriately. |
| SC-31 | CDI-injected dependencies are available during additional initialisation. |

Expand these outcomes into concrete test vectors and acceptance criteria. Preserve traceability to the architectural and engineering decisions.

Distinguish tests requiring actual CDI execution from ordinary unit and component tests.

### 7. Downstream Mechane design commitments

Preserve the following decisions as downstream design inputs. Do not implement them during Increment 2.

#### ProcessingPlant operational registries

The containment hierarchy describes software organisation. Operational registries provide independent views of the same realised components.

A principal registry resolves enduring Concepts to their realised instances:

```
ConcurrentHashMap<ConceptTopic, List<InstanceTopic>>
```

The names ConceptTopic and InstanceTopic express semantic roles; do not introduce new Topic types solely on the basis of this illustrative declaration.

Additional registries are expected to index operational state, configuration, metrics and other operational resources by instance identity.

The component and its hosting ProcessingPlant reference the same protected resource, not independently maintained copies.

Use atomic registry updates and immutable membership snapshots where appropriate.

#### Publication and subscription

Preserve distinct component-level and ProcessingPlant-level publication and subscription interests.

Shared communications infrastructure must not collapse individual component identity, availability or delivery accountability into subsystem identity.

**Aggregate communications infrastructure, not operational availability or delivery accountability.**

#### Downstream outcome-test scenarios

Preserve these scenarios for subsequent Mechane Test Plans:

| ID | Scenario | Required outcome |
| --- | --- | --- |
| MC-01 | Two eligible instances fulfil the same Concept. | The capability can be serviced through an eligible instance. |
| MC-02 | A component fails while its ProcessingPlant remains operational. | The failed component is not treated as available solely because its host is available. |
| MC-03 | A ProcessingPlant receives a message intended for a failed component. | Subsystem receipt is not misrepresented as successful component processing. |
| MC-04 | A component fails during processing. | The request is not silently lost or falsely acknowledged as complete. |
| MC-05 | A failed component is reinstantiated. | The replacement is recognised as a distinct lifetime instance. |
| MC-06 | All instances fulfilling a Concept become unavailable while their hosts remain operational. | Capability unavailability is correctly represented. |

Detailed routing, acknowledgement, retry, recovery and delivery semantics remain subject to subsequent design decisions.

### 8. Required deliverables

Prepare:

1. Detailed Increment 2 Design Note.
2. Architectural reconciliation assessment and applicable change-management artefacts.
3. Explicit Increment 2 Test Plan covering steps 2A, 2B and 2C.
4. Decision-to-test traceability.
5. Identification of unresolved engineering questions and downstream deferrals.
6. Proposed implementation assignment for Junie, for subsequent Solution Architect approval.

The Test Plan must primarily verify intended engineering outcomes, not merely demonstrate the behaviour of underlying Java or Jakarta mechanisms.

Preserve existing Increment 1 evidence and working-tree changes. Do not infer formal Increment 1 acceptance from successful regression execution.

Do not modify executable software, commence Increment 2 implementation, stage, commit, push, merge or change branches.

Submit the completed design and test artefacts for Solution Architect review.
