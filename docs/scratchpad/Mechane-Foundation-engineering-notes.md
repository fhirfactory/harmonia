# BL-0016 consolidated Foundation engineering notes

Branch `feature/BL-0016-Mechane-Foundation`. Intermediate engineering under the
Solution Architect's branch dispensation. Formal reconciliation and independent
acceptance remain open. The third Calliope Todo supersedes the second on identity.
The assignment supersedes the first Todo's preparation-only boundary.

## Reconcile against [Architecture 1.1.50](../../enterprise-architecture/design/register/1.1.50/hcrl-1.1.50-001.complete.md)

- **DR-1 and DR-2.** Calliope now owns concrete SoftwareComponent with one
  atomic Concept, Role and Instance tuple. Mechane Foundation owns the abstract
  runtime base. Instance Topics extend the version-preserving Role with optional
  Site, Node, Platform and Pod entries and a terminal Instance entry containing
  a locally generated UUID. Reconcile this with solution namespace and versioned
  SoftwareComponentInstanceReference semantics before crossing that boundary.
  The existing reference and its consumers are unchanged. Topic equality ignores
  versions, so replacement checks the full versioned Role.
- **DR-3 through DR-5.** The six architecture capabilities had no corresponding
  Java interfaces in the checkout. The Solution Architect directed minimal
  ConfigurationServer and ComponentRegistry interfaces and Role from configuration.
  SoftwareComponentConfiguration extends the generic ConfigurationObject.
  Subtypes must ensure deep immutability. Resolve by Concept and optional Name.
  Apply before publishing. An unsuccessful update retains the prior snapshot.
  Specialisations must inhibit dependent work when runtime effects are uncertain.
  Dynamic updates are allowed in INITIALISED and STARTED on opt-in and always
  in STOPPED. Role changes require a new identity.
- **Composition.** Keep final methods. Use application-scoped beans restricted
  with `@Typed` to real business interfaces. Weld SE verified this with a test
  ConfigurationServer. The local registry owns containment independently of CDI.
  Bootstrap requires available providers and fails closed on lookup or registration
  failure. Real plant bootstrap, Kybernetes self-registration and reconciliation,
  child-first shutdown, managed deployment and the four unused ports remain open.
  No infrastructure migration or Mesh implementation was attempted.
- **DR-6 and DR-7.** Replace zero and sub-100 ms acquisition vectors with a
  100 ms minimum and 500/1000/2000 ms timing checks. Heartbeat scheduling starts
  at construction and subsequently uses actual assessment time. Response expiry
  uses issue time and an independent positive window. The owner correlates
  responses and drives assessment. Future Mechane supervision should emit
  `internal-component-heartbeat-extended-delay` once when a scheduling maximum
  is exceeded without issuance and `internal-component-heartbeat-failure` once
  per INVALID or EXPIRED assessment. Attribute each to Instance and heartbeat
  Topic independently of polling frequency. Neither metric changes health directly.

AX-04 and AX-14 keep lifecycle, CDI ownership, containment and operational health
distinct. AX-15 and AX-17 require uncertain effects and pending architecture
decisions to remain visible. Preserve System, Kleio and provenance obligations
for later review, including the full-reactor budget of at least 1,200 seconds.

## Engineering verification

JDK 21, Maven 3.8.7, Weld SE 5.1.2.Final.
`mvn -o -pl mechane/mechane-foundation -am clean test` passed 619 Calliope
and 13 Foundation tests with no skips. Initial placement failed two structural
checks. Moving the new component and its naming utility into model.operations
preserved the closed naming API and model.core dependency boundary.
Strict JavaDoc checks passed for the affected production sources.
Solution-wide regression, formal Test Plan and backlog reconciliation, HCRL
processing and independent acceptance remain deferred.

## ProcessingPlant increment · [Todo 02](Todo-MechaneFoundation-02.md)

The abstract Foundation `ProcessingPlant<C>` owns choreography for Java
applications other than harmoniaCLI. Its four final component hooks delegate
application work to the four inheritor hooks. The existing lifecycle lock,
transitions, atomic identity, registration, failure handling and CDI callbacks
remain common. Two package-private extension points allow local configuration
resolution before identity and validation before replacement. Ordinary
components retain their existing lookup and replacement behaviour.

### Bootstrap and operational admission

- Calliope `ProcessingPlantConfiguration` extends the resolved component
  snapshot with immutable required Concepts and capability participation.
  Application subtypes own deeply immutable nested settings. Camel defaults
  on. Publication, subscription and Petasos default off independently.
  Changing participation requires a fresh plant lifetime. Other supported
  replacements retain the inherited STOPPED and dynamic update rules.
- The CDI loader owns XML parsing, validation and assembly. The local
  `ConfigurationServer.Plant` binding bootstraps managed settings, then resolves
  by Concept and optional Name. The same `ComponentRegistry.Plant` binding
  establishes local membership, registers the root, observes contained
  components and withdraws the root. No second topology or parent graph exists.
  These two bindings must work without an operational Central or Satellite.
- Metrics definition support precedes Moirai and provider instrumentation.
  The shared Camel engine is prepared before application route registration.
  Every start requires successful Kybernetes reconciliation of the effective
  snapshot and explicit Themis permission. For each required Concept the
  registry must supply a complete current nonempty set of observations.
  Each must be INITIALISED or STARTED and assessed OPERATIONAL. Unknown,
  degraded, missing or incomplete evidence blocks startup. The plant never
  infers its own health from lifecycle progression.
- Activate route instrumentation before traffic. Start publication, application
  work, Petasos, subscriptions and Camel as applicable, then enable configured
  metrics reporting. Stop retains route definitions and restart resources.
  The component-level policy, audit and privacy obligations remain with providers.

### Mandatory shutdown and failure disposition

The Solution Architect directed all applicable releases to be attempted even
after earlier failure. `ShutdownStepEnum` orders only participants whose setup
was attempted, including partial acquisitions.

| Stage | Release order |
|---|---|
| 01 | Inheritor and contained general processing, then Petasos |
| 02 | Kleio audit |
| 03 | Camel engine |
| 04 | Themis authorisation |
| 05 | Echo forwarding only |
| 06 | Final metrics drain, then Moirai managed execution |
| 07 | Mesh subscriptions, then publications |

Petasos and metrics placement are engineering choices within the prescribed
order. Providers must bound their calls and throw on failure or unconfirmed
completion. Each owns safeguarding, durable retention and recovery as required.
The plant retains exact failures privately for its lifetime, propagates the
first with secondary failures suppressed and exposes immutable failed step
identifiers. Reporting uses only those identifiers through Echo until its
release, with independent Local-Logger fallback. Reporting failures cannot
interrupt cleanup. Unconfirmed release keeps FAILED across repeated shutdown
and CDI destruction without rerunning terminated capabilities.

### Dependencies and implementation limits

These are capability contracts and controlled bindings. Production XML loading,
local Kybernetes services, actual reconciliation and readiness observation,
instrumentation, shared Camel route binding, Moirai, Mesh, Petasos, Themis,
Kleio and Echo adapters remain downstream. `PetasosConnectivity` is the
provisional interface name. The host must supply one shared engine and shared
managed execution, keep providers alive during shutdown and prevent recursive
construction. Providers must enforce progress bounds. The plant cannot force
a non-returning provider to complete. Durable recovery and real managed
deployment have not been verified.

The existing `EchoSatelliteRuntime.close()` detaches and stops its local
appender. Direct stage 05 binding would disable required diagnostics. Keep
Local-Logger alive independently through final withdrawal. Mesh release must
be self-contained after Echo and Moirai. Any later operation needing new audit
capture after stage 02 or authorisation after stage 04 needs a provider-level
resolution before integration. No infrastructure runtime was refactored.

### Focused verification

JDK 21 and Weld SE 5.1.2.Final. The command
`mvn -o -pl mechane/mechane-foundation -am clean test` passed 619 Calliope
and 39 Foundation tests, including 26 ProcessingPlant cases, with zero failures,
errors or skips. Strict `javadoc -Xdoclint:all -Werror` passed on the Foundation
production package and the new Calliope configuration.

Weld logged three WELD-000019 destruction errors in deliberately failed
shutdown scenarios. The tests verified continued release, primary and
secondary failure preservation, Echo and local reporting, and that another
destruction callback neither repeats releases nor changes FAILED to success.
No solution-wide verification or formal acceptance is claimed.

## Mechane-Moirai · [Todo 01](Todo-MechaneMoirai-01.md)

### Implementation and integration

- New reactor module `mechane/mechane-moirai` depends on Foundation. The
  application-scoped `Moirai` bean exposes only `ThreadManagement`. One CDI
  application scope hosts one plant. Calliope supplies `ThreadCategoryEnum`,
  immutable `ExecutionConfiguration` and `MoiraiConfiguration.Pool` budgets.
  Existing plant constructors remain usable. This provider requires explicit
  budgets for both categories. Changing them requires a new plant lifetime.
- The common interface now separates plant-only lifecycle control from the
  component-bound execution view. Existing lifecycle implementations must
  migrate direct initialisation and shutdown calls to `ThreadManagement.Control`.
  ProcessingPlant binds it once with its own credential and the same broker
  and policy interfaces used by the plant. Consumers use
  `threadManagement.forComponent(componentCredential())` privately.
- Each category uses its own Java 21 ScheduledThreadPoolExecutor, with an
  independent deadline timer so saturated workers cannot suppress timeouts.
  Configured platform or virtual workers execute behaviour directly. Java
  therefore owns fixed-rate, fixed-delay and non-overlap semantics. Both
  modes reuse workers. Code must clean up thread-local context and never use
  JVM worker identity for authority. Inheritable thread locals are disabled.
- Admission bounds outstanding activations by concurrency plus pending
  capacity before insertion into the JDK scheduler. Delayed and periodic
  work also reserves a pending slot for its activation lifetime. Zero pending
  capacity excludes these schedules. Cancelled entries are removed from
  scheduler queues. The deadline timer has at most one live deadline per
  running invocation. There is no automatic retry or application recovery.
- A primary registration survives completion for inspection and explicit
  restart or removal. Owners must deregister unused services. New starts of
  terminated services require a live, operational owner in an eligible phase.
  Transient registrations end after observation of actual termination.
  Read-only typed Futures report outcomes. Cancellation uses the authenticated
  view. A running invocation retains capacity until behaviour returns, even
  after timeout or interruption. Timeouts run per invocation from dispatch.

### Solution Architect dispositions and boundaries

1. Foundation issues an opaque, non-serializable credential after registration
   and revokes it before attempting withdrawal. Binding requires the identical
   local registry reference used by the plant. Composition must share that
   binding. The credential remains private to the component and trusted
   infrastructure. Possession grants local ownership only. This assumes
   cooperating code within the JVM. It is not hostile-code isolation.
   Cross-owner inspection, start, cancellation and deregistration each require
   explicit Themis approval. Missing decisions and exceptions deny access.
   Local primary services can be explicitly started during bootstrap without
   Themis. Transient activity opens at plant startup. No service starts merely
   because an executor was created. Withdrawal blocks queued dispatch but
   cannot terminate already-running application code.
2. The bounded branch dispensation covers standalone Java 21 and Weld SE
   verification of platform and virtual workers. Actual WildFly managed
   execution and managed-container CDI verification remain mandatory for
   later integration. These results establish no WildFly deployment readiness.
3. The seven stages and stage 06 ordering are unchanged. Ordinary stop
   quiesces work for restart. Automatic stop during final shutdown keeps
   execution available for earlier stages. Moirai closes observation admission
   under the same monitor as broker calls and waits for those calls to finish
   before broker release. Provider calls must be bounded and non-blocking.
   Prior metrics rejection is surfaced during detach without preventing broker
   release or Moirai termination. Final shutdown drains admitted transient
   work within budget, cancels outstanding work, checks actual termination,
   then attempts primary termination even on failure. Pending schedules
   cannot introduce new work during category shutdown. Unconfirmed outcomes
   remain failures. ProcessingPlant reports them through Local-Logger without
   needing live Themis, Echo or metrics services.

### Observations and downstream responsibilities

`ExecutorObservation` carries category capacity, gauges and cumulative counts.
`ExecutionObservation` carries managed identity, timings and outcome, without
payloads or exception text. Its aggregate key excludes Thread Instance.
The production Kybernetes broker must use owner, role, plant and category for
transient aggregation and bound diagnostic retention. Production Themis
decisions, authenticated administrative adapters, configuration file mapping,
actual metrics delivery and independent Local-Logger availability remain
integration dependencies. Application code owns cooperative cleanup, secure
context handling and recovery of outstanding workload. A non-cooperative
invocation can outlive the termination budget. No forced termination is used.

### Focused verification

On Java 21 and Weld SE 5.1.2.Final,
`mvn -o -pl mechane/mechane-moirai -am clean test` passed 619 Calliope,
39 Foundation and 19 Moirai cases (677 total, zero failures, errors or skips).
The Moirai tests exercise real CDI binding, independent worker types and
limits, overload, shared roles, registration, identity revocation, Themis
decisions, result handling, scheduling cadence, timeouts, metrics dimensions,
stop/restart, graceful drain and continued shutdown after unconfirmed
termination. Five WELD-000019 destruction diagnostics arose from deliberately
failed shutdown cases, including the metrics rejection and non-cooperative
activity cases. These preserve FAILED on subsequent CDI destruction.
Strict JavaDoc validation with `-Xdoclint:all -Werror` passed for the affected
Calliope sources and both Mechane production packages. No Mesh implementation,
infrastructure migration or release acceptance was undertaken.

### Foundation package organisation

The current increment groups types under `net.fhirfactory.harmonia.mechane.foundation`.

| Subpackage | Contents |
|---|---|
| `services` | All 13 capability and service interfaces, including ThreadManagement, ComponentRegistry and ConfigurationServer |
| `datatypes` | ComponentObservation, ExecutionSubmission, ExecutionDimensions, ExecutionObservation and ExecutorObservation |
| `valuesets` | LifecycleStateEnum, ShutdownStepEnum, ExecutionStateEnum and ExecutionOperationEnum |
| `components` | MechaneSoftwareComponent and ProcessingPlant |

Consumers must update imports for the new package names. ComponentCredential
remains nested in MechaneSoftwareComponent with its private constructor.
The restricted plant and execution interfaces remain nested in their owning
service contracts. Calliope packages, Maven modules and capability ownership
are unchanged.

Foundation tests now share the component package. Moirai production and
test imports use the relocated contracts. The clean regression command
`mvn -o -pl mechane/mechane-moirai -am clean test` passed all 677 tests
(619 Calliope, 39 Foundation and 19 Moirai) with zero skips. The clean
output contained only the four expected Foundation subpackages. Strict
JavaDoc validation passed for both Mechane production modules.
