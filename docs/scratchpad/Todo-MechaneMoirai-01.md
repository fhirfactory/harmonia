# Mechane-Moirai — Thread Management Foundation

## 1. Objective

Introduce Mechane-Moirai as the shared thread management capability within a ProcessingPlant.

Mechane-Moirai provides a managed, instrumented and secured abstraction over standard Java concurrency infrastructure.

It shall leverage existing Java concurrency mechanisms rather than introduce a bespoke execution framework.

Continue under the existing branch-scoped engineering dispensation on `feature/BL-0016-Mechane-Foundation`.

## 2. Architectural responsibility

Mechane-Moirai owns:

- Execution resource allocation.
- ExecutorService management.
- Managed execution identity.
- Execution registration.
- Execution lifecycle management.
- Scheduling.
- Ownership enforcement.
- Applicable security enforcement.
- Monitoring and metrics reporting.

The requesting MechaneSoftwareComponent owns:

- Executable behaviour.
- Application-specific execution semantics.
- Application-specific resource management.
- Cooperative termination behaviour.
- Workload delivery and recovery semantics.

ProcessingPlant owns the lifecycle choreography of Mechane-Moirai.

Kybernetes owns the broader operational management and metrics collection capabilities.

Themis owns applicable authorisation decisions.

## 3. Execution categories

Introduce two distinct execution categories:

- `primary-services-threads`
- `transient-activity-threads`

Represent these categories through:

```java
public enum ThreadCategoryEnum {
    PRIMARY_SERVICES,
    TRANSIENT_ACTIVITY
}
```

### 3.1 Primary Services Threads

Primary Services Threads represent ongoing service execution associated with an owning MechaneSoftwareComponent.

Examples include:

- Queue consumers.
- Heartbeat assessment.
- Service listeners.
- Reconciliation activities.
- Periodic maintenance activities.

Primary Services Threads are individually identifiable and managed.

Their registration persists beyond the termination of an individual execution, permitting inspection, restart and explicit deregistration.

### 3.2 Transient Activity Threads

Transient Activity Threads represent discrete, bounded execution activities.

Examples include:

- Information transformation.
- Individual request processing.
- Discrete processing tasks.
- Asynchronous application activities.

Transient Activity Threads remain registered whilst awaiting execution or executing.

Following actual termination, record applicable execution metrics and remove the active registration.

Mechane-Moirai shall not retain an unbounded history of completed transient activities.

## 4. Common ThreadManagement API

Reuse and extend the existing `ThreadManagement` CDI interface established during ProcessingPlant foundation development.

Both execution categories shall be accessible through the same API.

The requesting component explicitly identifies the required execution category.

The underlying ExecutorServices and thread creation mechanisms shall remain encapsulated within Mechane-Moirai.

Do not expose unrestricted access to underlying ExecutorServices.

Support executable behaviour supplied through standard Java concurrency contracts, including:

```java
Runnable
Callable<V>
```

Preserve type-safe result handling for Callable executions.

## 5. ExecutorService infrastructure

Each ProcessingPlant shall have two independently managed execution ExecutorServices:

| Execution category | Execution infrastructure |
|---|---|
| PRIMARY_SERVICES | Dedicated ExecutorService |
| TRANSIENT_ACTIVITY | Dedicated ExecutorService |

The two categories shall not compete for a common execution capacity allocation.

Each category shall independently support configuration of:

- Platform thread or virtual thread execution.
- Maximum concurrent executions.
- Maximum pending execution capacity.
- Applicable termination timeouts.
- Metrics configuration.

The distinction between Primary Services Threads and Transient Activity Threads is semantic and shall not be determined by whether platform or virtual threads are used.

Additional internal scheduling infrastructure may be introduced where required to support standard scheduling semantics.

Such infrastructure shall remain encapsulated within Mechane-Moirai and shall not constitute an additional application-visible execution category.

## 6. Managed execution identity

Primary Services Threads and Transient Activity Threads are individually identifiable managed execution entities.

They are not MechaneSoftwareComponents and shall not be registered as application topology components.

Each managed execution shall have the following identity attributes:

| Attribute | Responsibility |
|---|---|
| Owning Component Instance Topic | Identifies the requesting MechaneSoftwareComponent |
| Thread Role Topic | Identifies the purpose of the execution |
| Thread Instance Topic | Uniquely identifies the managed execution entity |

The requesting component supplies the Thread Role Topic.

Mechane-Moirai generates the Thread Instance Topic.

Reuse existing Calliope Topic and identity-generation capabilities where appropriate.

Multiple concurrent transient executions may share the same owning Component Instance Topic and Thread Role Topic whilst retaining distinct Thread Instance Topics.

Managed execution identity shall remain distinct from underlying JVM thread identity.

Do not assume that a JVM thread is permanently associated with a particular managed execution.

## 7. Configuration

Distinguish between ExecutorService configuration and individual execution configuration.

### 7.1 ExecutorService configuration

ExecutorService configuration forms part of the ProcessingPlant configuration hierarchy.

Mechane-Moirai owns application of this configuration to its execution infrastructure.

Use immutable configuration representations consistent with the existing Calliope and Mechane Foundation design.

### 7.2 Individual execution configuration

Individual execution configuration shall include:

- Thread Category.
- Owning Component Instance Topic.
- Thread Role Topic.
- Optional execution timeout.
- Applicable metrics configuration.

Mechane-Moirai establishes the Thread Instance Topic during allocation.

Executable behaviour shall remain separate from the execution configuration representation.

Do not introduce execution priority in this increment.

## 8. Execution lifecycle management

### 8.1 Primary Services Threads

Support the following management capabilities:

- Registration.
- Startup.
- Execution state inspection.
- Cooperative stopping.
- Restart.
- Explicit deregistration.

Primary service registrations shall remain available following execution termination.

Restart shall remain subject to the operational state of the owning component and applicable authorisation requirements.

Do not automatically restart failed primary services.

### 8.2 Transient Activity Threads

Support:

- Submission.
- Pending execution inspection.
- Active execution inspection.
- Result handling.
- Cancellation.
- Timeout handling.
- Completion outcome reporting.

Remove the active registration following confirmed execution termination and applicable metrics recording.

### 8.3 Execution state

Distinguish between:

- Awaiting execution.
- Executing.
- Cancellation requested.
- Successful completion.
- Failed execution.
- Confirmed termination following cancellation.

Do not equate cancellation of a Future with confirmed termination of the underlying executable behaviour.

Define the minimum appropriate execution state representation.

## 9. Scheduling

Expose scheduling through the common ThreadManagement API.

Support standard Java scheduling patterns:

| Operation | Semantics |
|---|---|
| `submit()` | Immediate execution |
| `schedule()` | Delayed one-off execution |
| `scheduleAtFixedRate()` | Periodic execution at a defined rate |
| `scheduleWithFixedDelay()` | Periodic execution with a delay between completions |

Immediate and delayed one-off execution shall be available to both execution categories.

Recurring scheduled execution shall be restricted to PRIMARY_SERVICES.

Preserve the applicable Java scheduling semantics, including non-overlapping executions of an individual recurring scheduled task.

Where virtual thread execution is configured, scheduling infrastructure may dispatch executable behaviour into the applicable execution ExecutorService.

Do not silently change fixed-rate or fixed-delay semantics through the introduction of a dispatch mechanism.

All scheduled execution remains subject to identity, ownership, security, capacity and monitoring requirements.

Cancellation shall address both pending scheduling activity and applicable dispatched execution.

## 10. Capacity and overload management

Both execution categories shall have independent, explicitly configured capacity limits.

Enforce:

- Maximum concurrent executions.
- Bounded pending execution capacity.
- Explicit rejection when applicable capacity is exhausted.

Virtual thread execution shall not bypass configured concurrency or pending capacity limits.

Delayed and scheduled activities shall be subject to bounded resource management.

Do not introduce:

- Unbounded pending execution queues.
- Silent activity discard.
- Caller-runs execution policies.
- Implicit submission retries.
- Automatic workload recovery.

Rejected submissions shall be observable by the requesting component and reported through applicable metrics.

The requesting component retains responsibility for determining how rejected work is handled.

Mechane-Moirai manages execution capacity; it does not assume responsibility for workload delivery.

## 11. Security and ownership

### 11.1 Component-local execution management

A MechaneSoftwareComponent may register, submit, inspect and manage its own executions.

Mechane-Moirai shall enforce execution ownership.

Do not treat a caller-supplied Component Instance Topic as sufficient evidence of caller identity.

Establish ownership using the existing trusted component identity mechanisms or an appropriately bound component-local access mechanism.

Local execution management shall not require an already operational Themis service during bootstrap.

This requirement is necessary because Themis itself is hosted within a ProcessingPlant and utilises Mechane-Moirai.

### 11.2 Cross-component execution management

Inspection or manipulation of another component's managed executions shall require explicit Themis authorisation.

This includes applicable management requests originating from Kybernetes and harmoniaCLI.

Cross-component management shall fail closed when applicable authorisation cannot be established.

Reuse the existing PolicyDecisionPoint and component-local policy enforcement capabilities.

Do not introduce an independent authorisation framework within Mechane-Moirai.

### 11.3 Bootstrap boundary

Bootstrap independence shall not constitute an unrestricted authorisation bypass.

Ownership enforcement remains mandatory throughout the lifecycle.

If the existing foundation does not provide sufficient trusted caller identity mechanisms, identify the deficiency explicitly rather than implement fabricated identity assurance.

## 12. Metrics and monitoring

Metrics instrumentation shall be configured as part of Mechane-Moirai initialisation and activated as appropriate during startup.

Mechane-Moirai owns execution instrumentation.

Kybernetes provides the common metrics infrastructure through MetricsBroker.

### 12.1 ExecutorService metrics

Provide applicable observations for each execution category, including:

- Configured concurrency capacity.
- Configured pending capacity.
- Active execution count.
- Pending execution count.
- Completed execution count.
- Rejected submission count.
- Failed execution count.
- Cancelled execution count.
- Timed-out execution count.

Attribute these observations to the ProcessingPlant and execution category.

### 12.2 Managed execution metrics

Provide applicable observations including:

- Execution state.
- Submission time.
- Start time.
- Completion time.
- Execution duration.
- Completion outcome.
- Cancellation status.
- Timeout status.

Execution observations shall be attributable to the owning Component Instance Topic, Thread Role Topic and Thread Instance Topic.

### 12.3 Metrics cardinality

Do not use unique transient Thread Instance Topics as persistent aggregate metrics dimensions.

Aggregate transient execution metrics by appropriate dimensions, including:

- Owning Component Instance Topic.
- Thread Role Topic.
- Execution category.

Individual execution identity remains available for live inspection and applicable diagnostic reporting.

Mechane-Moirai is not a historical execution repository.

## 13. Termination and timeout semantics

Use standard Java cooperative cancellation and interruption mechanisms.

Do not introduce unsafe forced thread termination.

An execution timeout shall initiate applicable cancellation behaviour.

A timeout or cancellation request shall not establish that executable behaviour has actually terminated.

The component supplying executable behaviour remains responsible for:

- Responding appropriately to interruption.
- Cooperative termination.
- Releasing application-specific resources.

Mechane-Moirai shall report unconfirmed termination accurately.

Do not automatically release execution capacity or remove active execution registrations merely because cancellation has been requested.

## 14. ProcessingPlant lifecycle integration

Integrate Mechane-Moirai through the existing ThreadManagement capability contract.

ProcessingPlant retains responsibility for lifecycle choreography.

Mechane-Moirai retains responsibility for its internal execution infrastructure and lifecycle semantics.

### 14.1 Initialisation

Establish:

- Applicable configuration.
- Independent execution infrastructure.
- Managed execution registries.
- Scheduling infrastructure where required.
- Ownership enforcement mechanisms.
- Metrics configuration and registration.

### 14.2 Startup

Enable applicable execution participation and metrics reporting.

Do not commence application-specific executable behaviour merely as a consequence of constructing an ExecutorService.

### 14.3 Stopping

Support cessation of operational execution activity consistent with the existing ProcessingPlant lifecycle.

Distinguish stopping from final shutdown so that subsequent ProcessingPlant restart remains possible.

### 14.4 Shutdown

Mechane-Moirai participates at stage 06 of the mandatory ProcessingPlant shutdown sequence.

The internal Mechane-Moirai shutdown sequence shall be:

1. Reject new transient activity submissions.
2. Drain outstanding transient activities within configured time limits.
3. Request cancellation of remaining transient activities.
4. Confirm transient execution infrastructure termination.
5. Stop primary services and prevent further primary execution submissions.
6. Confirm primary execution infrastructure termination.
7. Release remaining Mechane-Moirai resources and report the shutdown outcome.

Prevent pending schedules from introducing additional work into an execution category undergoing shutdown.

Failure to confirm transient execution termination shall not prevent attempting primary services shutdown.

Preserve failures and unconfirmed termination outcomes.

Do not report successful shutdown when mandatory termination requirements remain unconfirmed.

### 14.5 Shutdown dependencies

The established ProcessingPlant shutdown sequence is:

| Stage | Capability |
|---:|---|
| 01 | General processes |
| 02 | Kleio |
| 03 | Camel Engine |
| 04 | Themis |
| 05 | Echo |
| 06 | Mechane-Moirai |
| 07 | Mechane-Mesh |

Mechane-Moirai shutdown shall not require operational Themis or Echo services.

Use Local-Logger for applicable shutdown diagnostics.

Mechane-Mesh final shutdown shall not depend upon Moirai-managed execution resources.

Do not modify the prescribed ProcessingPlant shutdown sequence.

## 15. Explicit exclusions

Do not introduce:

- Execution priority.
- Priority queues.
- Custom application scheduling policies.
- Automatic primary service restart.
- Automatic execution retries.
- Workload delivery guarantees.
- Historical execution persistence.
- A bespoke concurrency framework.
- Container-style execution isolation.
- Registration of managed threads as MechaneSoftwareComponents.
- Wholesale refactoring of existing infrastructure applications.

The objective is a managed wrapper around standard Java concurrency infrastructure.

Keep the implementation straightforward.

## 16. Engineering verification

Provide focused engineering verification covering:

### Execution infrastructure

- CDI interface-based injection.
- Independent execution categories.
- Platform thread execution.
- Virtual thread execution.
- Independent concurrency limits.
- Bounded pending capacity.
- Explicit overload rejection.
- Capacity retention during unconfirmed cancellation.

### Identity and ownership

- Mandatory execution identity attributes.
- Unique Thread Instance Topic generation.
- Concurrent executions sharing a Thread Role Topic.
- Independence from underlying JVM thread identity.
- Component ownership enforcement.
- Rejection of caller identity impersonation.
- Themis-mediated cross-component authorisation.
- Bootstrap independence from operational Themis connectivity.

### Execution lifecycle

- Primary service registration.
- Primary service startup, stopping and restart.
- Primary service registration retention.
- Explicit primary service deregistration.
- Transient activity submission and result handling.
- Transient activity registration removal.
- Execution failure reporting.
- Cooperative cancellation.
- Timeout handling.
- Distinction between cancellation requested and confirmed termination.

### Scheduling

- Immediate execution.
- Delayed execution.
- Fixed-rate execution.
- Fixed-delay execution.
- Recurring execution category restrictions.
- Non-overlapping recurring executions.
- Scheduled execution cancellation.
- Scheduled execution capacity enforcement.

### Metrics

- ExecutorService instrumentation.
- Managed execution instrumentation.
- Ownership attribution.
- Rejected submission reporting.
- Controlled transient metrics cardinality.

### Lifecycle integration

- ProcessingPlant initialisation and startup.
- Stopping and subsequent restart.
- Transient-before-primary shutdown ordering.
- Continued shutdown following termination failure.
- Prevention of new work during shutdown.
- Accurate reporting of unconfirmed termination.
- Shutdown independence from operational Themis and Echo.
- Local-Logger diagnostic fallback.

Use deterministic concurrency coordination mechanisms where practical rather than arbitrary timing delays.

Retain comprehensive semantic JavaDoc.

Execute focused regression verification of the affected Calliope and Mechane Foundation modules.

## 17. Engineering governance

Continue under the existing branch-scoped engineering dispensation.

Record implementation decisions, verification results, outstanding dependencies and deviations in:

`docs/scratchpad/Mechane-Foundation-engineering-notes.md`

Identify material architectural ambiguities or dependency conflicts for Solution Architect resolution.

Do not undertake intermediate architecture publication, HCRL processing, formal candidate acceptance or backlog reconciliation.

Do not stage, commit, push, merge, tag or transition Git branches without explicit Solution Architect authorisation.

Provide an engineering implementation report upon completion.
