<!-- Copyright (c) 2026 Mark Hunter. SPDX-License-Identifier: GPL-3.0-or-later -->

# BL-0016 — Mechane Foundation: architecture 1.1.50 reconciliation
## Draft Codex assignment for Solution Architect review

**Status:** Proposed assignment, 25 December 2026. Not issued or accepted merely by its preparation.
**Solution Architect:** Mark Hunter.
**Assignment type:** Architecture reconciliation and engineering definition, not software implementation.
**Target:** Prospective Architecture 1.1.50/001, subject to verification of the current register and explicit approval.
**Working principle:** KISS. Reuse sound existing contracts and mechanisms; do not create infrastructure merely to demonstrate architectural compliance.

## 1. Objective and authority

Reconcile the existing Harmonia architecture and BL-0016 with the decisions below. They refine the accepted 1.1.48/1.1.49 Mechane foundation and supersede particular allocations and engineering proposals. The purpose is to establish a reusable operational software framework underneath Harmonia services, not to independently extend each service again.

The Solution Architect has agreed the design directions identified as requirements below. This assignment asks Codex to translate them into reviewable candidate architecture changes; it does not authorise publication, formal adoption, acceptance of existing software, or selection of unresolved design alternatives. Illustrative Java signatures identify intent; reconcile against existing APIs and distinguish any newly proposed signature or mechanism from an agreed requirement.

Use the actual checked-out repository and its governance rules. Keep changes to the proposed evidence, review records, design notes, draft backlog and test-plan revisions. Do not change active canonical Continuum content, production code, Maven configuration, released artefacts, accepted records, or Git state. Do not stage, commit, push, merge, tag, switch branches, or clean/reset anything.

Do not re-investigate the entire codebase. Inspect only what is necessary to establish baseline, locate affected contracts and reconcile the decisions.

## 2. Baseline and preservation

Expected branch: `feature/BL-0016-Mechane-Foundation`. Verify rather than assume.

- Architecture 1.1.48 was committed as `23065613a01afa858908926723505eb9e1c043af` (Architecture 1.1.48 - Mechane Foundation).
- Architecture 1.1.49/001 was subsequently completed and registered; last report placed 1.1.49 in the working tree. Verify its actual status and report differences. Treat 1.1.50 as prospective, not allocated.
- BL-0016 current expected revision: 000.003. Software review expected: pending `software-0.0.4/001`. Software release numbering and predecessor sequencing remain subject to formal disposition. Last accepted software was 0.0.2, restricted engineering acceptance; 0.0.3 (Kleio) remained pending. Preserve Paradeigma obligations.
- Read the accepted HCRLs 1.1.48/001 and 1.1.49/001, current BL-0016, pending software HCRL, applicable AGENTS.md, provenance and Review Praxis. Use the accepted canonical Calliope definition and relevant Mechane, Themis, Echo, Kleio and Kybernetes definitions.
- Reconcile `enterprise-architecture/implementation/bl-0016-increment-2-design-note.v000.001.md`, `enterprise-architecture/testing/plans/calliope-test-plan.v000.001.md`, the 1.1.49 reconciliation and proposed Junie Increment 2 assignment. The design note is a proposal; do not treat all of its engineering suggestions as accepted.

### 2.1 Increment 1 is preserved

The bounded HCIM import into Calliope is not being redesigned. Source: `fhirfactory/harmonia-canonical-model`, branch `feature/hcim-candidate-model`, pinned revision `3c03750a6863b2c48343c4fbe8c4e19fd846b6cf`; previously available locally at `/home/hunterm/Development/Code/harmonia-canonical-model`.

Reported import: 79 ArchiMate types, 37 datatype types, 11 support classes, 30 tests and three fixtures, preserving three existing Harmonia core implementations. Documentation correction added copyright/SPDX to 157 imported Java sources and semantic JavaDoc to 127 production types, with no executable-token differences when compared to the pinned source and all fixtures byte-identical. Reported HCIM tests: 537; Calliope: 539; earlier full reactor: 2,184. Mark has inspected the code and subsequently run `mvn -B -ntp clean verify` successfully. Record this as Solution Architect-reported verification, not a new independent execution or formal release acceptance.

Retain all import reconciliation and provenance evidence, existing regression tests, documentation corrections and acceptance obligations. Preserve any unrelated working-tree/index contents (including the two previously reported unrelated Architecture 1.1.45 evidence files). Do not attribute changes to an agent without evidence. Do not edit the index.

### 2.2 Historical exceptions are not reopened or extended

Preserve the separately accepted bounded timestamp exceptions for the original 1.1.49 design and application Tasks, and the four pre-existing Increment 1 provenance-format failures. Preserve the actual 1.1.49 serial test TIMEOUT results (420 and 600 seconds); equivalent grouped evidence was accepted only under the recorded qualification (105 tests, 20 byte-identical outputs). Retain 19 existing classification uncertainties, PDF formatting warnings, and the fact that actual Archi import was not performed. Do not reclassify them as PASS or reuse historical exceptions for new records. Record new timestamps only if attributable; seek specific disposition of new gaps. Do not invent Task issuance times.

## 3. Architecture: representation, realised software and operational actor

The following hierarchy is the agreed direction:

```text
Calliope
  cim.archimate.application.ApplicationComponent
             |
Mechane-Foundation
  abstract SoftwareComponent
             |
  abstract MechaneSoftwareComponent
      |-- ProcessingPlant
      |-- Workshop
      |-- MechaneErgon
      |-- MechaneWorker
```

ApplicationComponent represents a component in the broader solution architecture. SoftwareComponent represents a significant realised component in a software library; MechaneSoftwareComponent is a first-class operational actor in a deployed software landscape. Not every utility, DTO or helper is a SoftwareComponent.

Calliope retains canonical representation, Topic/TopicMask, SoftwareComponentInstanceReference, generic OperationalState/OperationalStatusEnum, ConfigurationObject and ProtectedResource. Generic heartbeat data belongs with reusable data contracts, not operational scheduling. Mechane-Foundation owns both abstract runtime component classes, their contracts and execution/lifecycle integration. Reconcile package names and Maven module allocation without introducing reverse dependencies or a full ArchiMate metamodel exercise. Reconsider the previous Calliope Jakarta annotation/test exception: retain only dependencies actually required by the newly allocated responsibilities. Do not injure Increment 1 to remove an obsolete dependency.

Distinguish Pegacorn::Petasos from Harmonia::Petasos. Reuse the valuable Pegacorn ProcessingPlant/Workshop/WUP mechanics, not legacy combined task/monitoring/FHIR/container coupling. ProcessingPlant = deployed subsystem/module boundary; Workshop = collection of like-minded processing components; WUP maps to MechaneErgon. MechaneWorker represents important non-Ergon software. Component inheritance is not a replacement for architectural relationships.

## 4. Common SoftwareComponent contract

### 4.1 Identity and containment

- Every instance possesses a fresh immutable globally unique UUID for its actual lifetime. It dies with the software component. Restart/replacement creates a new UUID; never persist and resurrect the old one. The Concept survives. Reconcile the existing Kybernetes registration/incarnation model without redefining a new execution as the old instance.
- Concept and Role are mandatory immutable, complete Topics. Each concrete component explicitly specifies both, often via its default constructor or specification method. Validate them; retain once and use the retained values. Distinguish Role from identity equality and authorisation.
- Use existing SoftwareComponentInstanceReference(solutionName, concept, UUID) with its full version-sensitive semantics. getConcept() is reference-derived, not a duplicate mutable field. Obtain solutionName from the per-plant solution context, not a constant or inference. Preserve the existing reference encoding and namespace case. Do not assume Topic.equals is sufficient for every version-sensitive comparison.
- One lifetime parent (zero for root), zero or more children, no self-parent, cycles, duplicate UUID registration, multiple parents or live reparenting. Parent owns registration/removal. Remove terminated or failed-start membership; historical identity remains readable. Publish immutable membership snapshots, with no order guarantee. Parent/child changes must preserve inverse consistency atomically. Keep runtime containment distinct from inherited native ArchiMate children()/digest/relationship APIs.
- Root/parent configuration determines which children exist; no base-class reflection-driven discovery or generic assembly service. Preserve native Element invariants and avoid overriding final native APIs.
- Expose getConcept(), getInstanceId(), getInstanceReference(), getRole(), getParent(), and getSubComponents() (reconcile existing/proposed getChildren() naming; one canonical runtime children API, no redundant graph). Reject incomplete identity access before establishment; historical reads are not eligibility.

### 4.2 Specification and lifecycle contracts

The Java intent is as follows (visibility/exception details below and existing signatures govern final design):

```java
public abstract class SoftwareComponent extends ApplicationComponent {
    public abstract Topic specifyConcept();
    public abstract Topic specifyRole();

    public ConfigurationObject specifyConfigurationObject(); // default new base
    public Class<? extends ConfigurationObject> specifyConfigurationObjectType();
    // default ConfigurationObject.class
    public boolean specifyDynamicConfigurationSupported(); // default false

    @PostConstruct public void initialise();
    protected abstract String additionalInitialisation();
    protected void finaliseInitialisation(); // ordinary component: OPERATIONAL

    @PreDestroy public void terminate();
    protected abstract String additionalTermination();

    public OperationalState getOperationalState();
    protected void setOperationalState(OperationalState state);
    public <T extends ConfigurationObject> T getConfiguration(Class<T> type);
    protected String applyConfiguration(ConfigurationObject proposed);
}
```

This is explanatory pseudocode (not compilable or an instruction to write source). Common lifecycle admission and reconfiguration entry points must prevent bypass, but CDI proxyability and exact modifiers require review.

Construction creates identity and stable resource holders without invoking overridable methods. Initialise idempotently after injection: establish identity, publish INITIALISING, install validated complete configuration, associate supplied parent and execute additionalInitialisation(). Null means success; every non-null String means error. Do not interpret empty string as success. Then execute finaliseInitialisation() once. Ordinary SoftwareComponent becomes OPERATIONAL by default; MechaneSoftwareComponent starts its watchdog and defers OPERATIONAL to actual assessment. Reentrant/concurrent calls must not repeat effects or falsely report completion. Failure skips successful finalisation, prevents normal work, attempts cleanup and FAILED publication, retains primary cause. No restart on the same identity.

Termination closes admission before STOPPING, finishes or excludes admitted configuration changes as defined by the concurrency contract, calls additionalTermination() once (same null/error convention), attempts all applicable cleanup even on failure, and publishes STOPPED only when required cleanup succeeds; otherwise FAILED. No separate finaliseTermination hook. Repeated termination has no further effects. A failure to publish terminal state cannot mean successful termination; preserve last state as potentially stale, close admission and report the failure. Restore interrupted status where appropriate after bounded cleanup. Define child-first shutdown and failed-parent cleanup; do not silently introduce implicit cascading behaviour.

### 4.3 OperationalState

```java
public record OperationalState(
    OperationalStatusEnum status,
    String operationalStatusReason,
    String operationalStatusDescription
) {}
```

Exactly UNKNOWN, INITIALISING, OPERATIONAL, DEGRADED, FAILED, STOPPING, STOPPED. Status non-null; either String optional; convenience status-only constructor. Publish whole immutable records. Actual local operational condition is not desired state, observer freshness, granted permission or external health judgement. Scope status reasons/descriptions to safe diagnostics; never expose arbitrary exception text, secrets, payloads or PHI. Keep protected owner mutation and public snapshot retrieval.

### 4.4 Common ProtectedResource utility

Calliope, JDK-only; a single resource reference, private final nonfair ReentrantLock, final default Duration. Default acquisition timeout 1000 ms (not 5000). Constructor accepts initial value and optional custom default. Support eight public operations (each default and explicit Duration overload, timeout last):

| Operation | Contract |
|---|---|
| `<R> R read(Function<T,R> operation)` | Observe current value under exclusive access; return safe scalar, immutable snapshot or disjoint copy. |
| `void update(Consumer<T> operation)` | Compound in-place mutation while acquired. |
| `void replace(T replacement)` | Install a whole replacement. |
| `T getAndReplace(T replacement)` | Atomically install new value and detach old, returned after unlocking. |

All propagate checked ProtectedResourceTimeoutException and InterruptedException independently; validate nulls and negative durations before acquisition. Zero means immediate interruptible attempt; preserve nanosecond precision, saturate overflow at Long.MAX_VALUE nanoseconds. Invoke only after acquisition, exactly once, finally unlock; callback exceptions propagate unchanged. No rollback, callback deadline, fairness guarantee or raw lock/value accessor. Reject identical-reference exchange; disjoint owned replacement and no escaped mutable aliases are caller obligations, not magically enforced by generics. Avoid callbacks invoking external services, lazy iteration or nested lock dependencies.

Stable wrapper identity enables shared plant views, not shared write authority. State/configuration accessors use one wrapper per resource and propagate checked failures. Install configuration as deeply immutable completed snapshots. Keep concurrency design small; no unnecessary read/write abstraction or generic lock manager. Reconcile the design note's separate admission-lock approach versus retaining exclusivity across configuration application; ensure serialization, failure and safe-read outcomes rather than assuming either implementation has already been selected.

## 5. Configuration and CDI composition

### 5.1 Configuration

ConfigurationObject is an empty extensible concrete base, with a public no-argument constructor. Subtypes define their own fields/invariants and immutable installed form. No generic deep copier, parser or loader framework is implied.

- ProcessingPlant owns the configuration file supplied at startup.
- Workshop owns a segment within that file.
- MechaneErgon/MechaneWorker owns a nested segment within its Workshop segment.
- Parent reads its entire configuration and determines local children and their configuration. Do not allow arbitrary mutation or arbitrary configuration file ownership by children.
- Two stages: initialConfigurationBootstrap from the plant file; configurationReconciliation ongoing under Kybernetes. Reconcile desired and effective config, not uncontrolled assignment.
- Whole-object replacement only. Explicit component opt-in via specifyDynamicConfigurationSupported() (default false); protected application hook, null success/non-null error. Validate declared type and proposal before application. Serialize apply and publication with lifecycle; reject after closing. On error retain previous object; specialisation must preserve/restore effective behaviour or signal operational failure. Do not claim rollback just because the old object remains installed; publication failure after successful application is an operational discrepancy.
- Keep typed configuration access without exposing mutable handles. Review assignable reads and type mismatch/unsupported/reentrant update outcomes in the existing note; do not silently decide unresolved API details.

MechaneConfigurationObject extends ConfigurationObject. Includes watchdog interval, heartbeat definitions (Topic identifier and min/max Duration), logging threshold, audit priority/granularity defaults, native metric enable flags and per-buffer capacities (default 1000), extensible specialised settings. Reuse existing audit/logging vocabulary without creating dependencies on concrete agents. Explicitly reconcile authorisation, revision/order, effective-state confirmation, configuration update failure and timeout handling. Define which settings are dynamically applicable rather than assuming all are.

### 5.2 Runtime and CDI

Default Java deployment: exactly one JVM, one CDI container, one ProcessingPlant and one CamelContext. CDI and Apache Camel are mandatory runtime capabilities. Prefer the Dricats pattern of a selectively provisioned WildFly Bootable JAR (WAR packaging; Galleon layers ee-core-profile-server, cdi, logging as starting point). Historical examples used maven-war-plugin 3.4.0, wildfly-jar-maven-plugin 12.0.0.Final; these are evidence, not version mandates. Add necessary layers only as capabilities require them (e.g. managed concurrency, security/Elytron/OAuth, persistence); verify compatibility during later implementation. Foundation contracts remain independent of WildFly-specific APIs. Weld SE can establish actual CDI test behaviour, not automatically prove production container behaviour.

One common CamelContext, routes attributed to their actual components. Camel provides REST/HTTP as needed; start with Undertow, assume multi-listener support provisionally and revisit if a real requirement fails. Petasos uses Artemis broker capabilities via Camel producer/consumer adapters; broker deployment, JMS/SJMS selection and binding details deferred. No new server capability experiments in this task.

One SolutionObject, SiteObject and PlatformObject per ProcessingPlant execution context:

```java
@Inject private SolutionObject solution;
@Inject private SiteObject site;
@Inject private PlatformObject platform;
```

Plant initialisation explicitly assists sequencing by invoking idempotent initialisers of prerequisite injected context objects, then bootstrapping its own configuration and configured workshops/components. This supplements rather than replaces CDI injection and @PostConstruct; a proxy invocation may itself cause contextual creation and lifecycle callbacks. Do not assume injection guarantees application-level readiness or that explicit calls are harmless unless guarded. No mandatory generic startup orchestrator or global container-readiness phase.

Review concrete CDI scope per binding, proxyability (including inherited final Element methods), contextual lifetime, eager versus lazy creation, parent/config delivery before child initialisation, cycles in injected agents, and one-per-plant composition. Do not blindly mark every component @ApplicationScoped or add duplicate inherited/overridden lifecycle callbacks. Verify real CDI construction and explicit repeated invocation outcomes. Missing details are design questions, not permission to implement an assembly framework.

## 6. Mechane operational structure and agents

ProcessingPlant is unit of deployment, replication and distributed hosting. Workshop groups related actors. Ergon and Worker are individually accountable functional participants. Replicate across plants (potentially sites); same capability replicated within one plant only for exceptional concurrency/performance requirements. All MechaneSoftwareComponents, including infrastructure agents and workshops, are individually visible to Kybernetes. Plant success never establishes child success.

Mechane-Foundation defines provider/consumer contracts, with implementations in downstream modules and bindings supplied by composition. Avoid dependencies on concrete agents and circular Maven/CDI relations.

| Injected contract | Intended provider and scope | Responsibility |
|---|---|---|
| ComponentRegistry | KybernetesAgent, one per plant | Runtime membership/index, individual state and relationship visibility; own its management activity. |
| MetricsBroker | Same KybernetesAgent | Own component MetricsSets, collect and calculate asynchronously, report. |
| ConfigurationServer | Same KybernetesAgent | Ongoing configuration reconciliation and management. |
| PolicyDecisionPoint | One ThemisAgent per plant | Authority/decisions; components have one or more component-specific PEPs. |
| AuditForwarder | One KleioAgent per plant | Forward audit with originating component identity and configured granularity/priority. |
| LogForwarder | Echo agent binding (reconcile existing naming/API) | Preserve established logging level, ACK/retry/failure semantics. |
| ExecutionResourceProvider | ProcessingPlant runtime infrastructure | Managed thread/scheduling/execution resources; not owned by Kybernetes. |

KybernetesAgent is itself a MechaneSoftwareComponent and implements ComponentRegistry, MetricsBroker and ConfigurationServer. It is not a second collection of unrelated agents. Define bootstrap/self-registration so the registry can account for itself and all providers without recursive initialisation or fake readiness/authority. Preserve Themis fail-closed behaviour, authority expiry, signed control and PEP attribution; Kleio mandatory capture and Echo delivery distinctions must survive refactoring. No direct dependency on concrete implementations in the foundation. Exact provider interfaces, bootstrap availability, binding names and restricted mutation rights to be reviewed.

### 6.1 Registry and shared resources

The ComponentRegistry is a central operational asset within the plant (not a global singleton). Its management thread coordinates registry functions; component functional activity must not require that thread for every observation.

Illustrative key semantics:
```java
ConcurrentHashMap<ConceptTopic, List<InstanceTopic>>
```
ConceptTopic and InstanceTopic indicate semantic roles; do not invent replacement Topic classes. A Concept may have zero/multiple live instances. Preserve exact full instance identity, atomic membership updates (e.g. compute and immutable lists), no returned mutable membership lists. Define version grouping explicitly. Maintain indexes of actual operational resources by instance identity, including state/configuration and metrics. Share the same protected resource where applicable, not competing copied mutable state. Metrics buffer ownership is the specific exception clarified in section 9. Keep containment, registry, subscription and transport membership distinct. Registration is not readiness or permission.

### 6.2 Functional participation and mesh

ProcessingPlant, MechaneErgon and MechaneWorker can independently publish and subscribe. Use existing Topic/TopicMask semantics; avoid duplicate identical registrations, permit overlapping masks. Workshop participation is not mandated. Plant transport hosting must never erase destination component identity, availability, permissions or completion state. Pegacorn's failure case was a message arriving at a live subsystem while the intended component had failed. Prevent false completion and silent loss at this boundary.

Retain downstream direction: Mechane::Mesh::Core (local shared data model), Mechane::Mesh::Endpoint (JGroups cluster services/endpoints; Mechane-Cluster services Mechane-Endpoint), Mechane::Mesh::Bridge (JGroups repeaters/relays with HTTP Python bridge in the same JVM). Prefer redundant relay deployment (three instances target) and Java-native JGroups cluster participation over HTTP-only Java internals. Python uses bridged HTTP. Preserve identity, routing accountability and security across interfaces. Do not claim a particular discovery or relay protocol configuration meets HA until tested. Mesh implementation, topology, routing, acknowledgement policies, selection among replicas, retry/recovery and exact delivery guarantees are deferred.

## 7. Execution resource management

MechaneSoftwareComponent offers common protected ways to start/stop watchdogs and heartbeat activities and manage component-owned activities. ProcessingPlant supplies managed execution facilities; components own their activity lifecycles, not container thread pools.

- Three long-lived Kybernetes activities: main, main-watchdog, main-reporting. Other agents and Pylai interfaces can have many activities; DigitalTwin workload may be heavily concurrent.
- Persistent execution via managed thread factory; recurring supervision through managed scheduling; ephemeral capture/process/forward via managed functional executor. Choose actual Jakarta/WildFly managed resource bindings later. Preserve supervision capacity independently of saturated functional work; isolate critical service pools where required, without prescribing proliferation of pools.
- Track logical activities, not reusable physical Java threads. Candidate ExecutionActivityIdentifier(Topic activityTopic, UUID instanceIdentifier); states REGISTERED, SCHEDULED, RUNNING, STOPPING, COMPLETED, CANCELLED, FAILED; times registeredAt, startedAt, lastExecutionAt, completedAt. Keep execution handles/futures outside reporting model. Remove terminal entries from active tracking; keep cumulative observations in metrics, not activity records.
- Stop cooperative activities in bounded fashion and expose failure/unresponsive activity honestly. Do not use forced unsafe thread termination; a failed process may require external restart. Activity availability, watchdog observation, permission and successful processing are distinct.
- Explicit progress timestamp/reportActivityProgress() and a universal progress timeout were not agreed; leave as open or deferred. Do not introduce automatic diagnosis of progress solely from thread liveness.

## 8. Heartbeats and watchdogs

### 8.1 Heartbeat data and semantics

Heartbeat is a general mutable record-like object protected by ProtectedResource, not itself a thread or proof of authorisation. Retain user-defined field names:

```java
public class Heartbeat {
    private Instant lastHeartbeat;
    private Duration maxWaitForNext;
    private Duration minWaitForNext;
    private String challenge;
    private String response;
    // Additional agreed correlation/assessment state:
    private Instant challengeIssued;
    private Instant lastAssessment;
    private HeartbeatStatusEnum status;
    private boolean awaitingResponse;
}
```

HeartbeatStatusEnum: UNKNOWN, VALID, INVALID, EXPIRED. lastHeartbeat means last verified valid response (not last attempted transmission). challengeIssued identifies current issue time; maxWaitForNext is the response deadline measured from issue. minWaitForNext is minimum interval following completion/assessment before the next challenge; these durations have distinct roles, not a requirement that min be less than max. lastAssessment records completed assessment. awaitingResponse is independent from last result status.

One outstanding correlated challenge per heartbeat. Generate a new challenge per cycle, validate only the current outstanding response, reject duplicates and stale/late responses; invalid/expired assessment does not erase last valid heartbeat. Dispatch outside the lock. If validation occurs outside lock, recheck correlation/current registration before commit. First-start scheduling, elapsed deadline implementation (monotonic time vs Instant reporting), and race-safe timeout boundary need precise design. Retry no earlier than minimum interval after assessment; no invented retry backoff.

Candidate key: HeartbeatIdentifier(Topic heartbeatTopic, UUID activityIdentifier), nullable activity identifier for component-scoped heartbeat and activity instance UUID otherwise. Registry: ConcurrentHashMap<HeartbeatIdentifier, ProtectedResource<Heartbeat>>. Start/stop protected idempotent methods; cancel schedules, invalidate pending request, remove active entry on stop. A restarted heartbeat with same logical key must reject old callbacks; terminate stops all. Heartbeats can be short-lived during an activity, not only periodic plant liveness.

### 8.2 Component hooks and flows

Common mechanism owns lifecycle, request/response handling, scheduling, correlation and assessment state. Specialisations define actual challenge semantics and delivery:

```java
protected abstract String generateHeartbeatChallenge(HeartbeatIdentifier id);
protected abstract String generateHeartbeatResponse(HeartbeatIdentifier id, String challenge);
protected abstract boolean validateHeartbeatResponse(
    HeartbeatIdentifier id, String challenge, String response);
protected abstract void dispatchHeartbeatChallenge(HeartbeatIdentifier id, String challenge);
```

Illustrative signatures; reconcile exact checked failures and transport context. Common processHeartbeatRequest/processHeartbeatResponse methods service requests/responses; a responder need not own the initiator's active heartbeat instance. Account for authorization of cross-boundary traffic. No default echo/always-valid implementation, no heartbeat-derived permissions. Provide immutable operational snapshots keyed by HeartbeatIdentifier with timestamps, durations, status and awaiting flag; exclude challenge/response secrets from snapshots/reports.

### 8.3 Watchdog

Exactly one watchdog per successfully initialised MechaneSoftwareComponent. Start after successful common and specialised start path; first assessment immediately, recurring fixed delay from configuration, no concurrent overlaps. Only this component's real assessment establishes its locally observed operational readiness. Abstract protected OperationalState assessOperationalState() supplies component-specific conditions. Kybernetes monitors/report/reconciles independently; it does not manufacture component-local operational state. Stop on termination, prevent late assessment publishing operational status after closure. Use independent supervisor capacity. Specify safe exception/timeout outcomes and effect of changing watchdog interval on future scheduling. Do not implement a default unconditional OPERATIONAL assessment.

## 9. Metrics — cheap capture, asynchronous statistics, common reporting

### 9.1 Ownership and separation

**KybernetesAgent owns every MechaneSoftwareComponent MetricsSet in its ProcessingPlant.** The component specifies its required set, including any specialised extension:

```java
protected MechaneSoftwareComponentMetricsSet specifyMetricsSet() {
    return new MechaneSoftwareComponentMetricsSet();
}
```

The agent assumes ownership of the supplied set, with exclusive instance attribution and a direct local reference usable by the owning component for capture. No per-observation registry or Topic lookup, network transmission, synchronous reporting, expensive statistical calculation, or general shared mutation exposed to arbitrary consumers. This is a clarification/supersession of all earlier language that says the component owns its metrics resource. Kybernetes also owns its own metrics, without recursive registration.

A component records what it actually knows. Camel or Artemis supplies observations from its own layer, such as queue residence time; a component must not invent information it cannot observe. Keep transport and functional metrics distinguishable. Reconcile subsequent instrumentation patterns so the same logical operation is not counted twice as one observation.

### 9.2 Default native metric sets

Retain distinct ingress and egress types even though they have the same shape initially. Use the user-selected Ingres spelling in the Java names unless the Solution Architect explicitly approves a spelling change. The latest singular MetricSet naming below normalises the earlier inconsistent plural example.

```java
public class MechaneSoftwareComponentMetricsSet {
    private IngresActivityMetricSet ingresActivity;
    private EgressActivityMetricSet egressActivity;
    private ExternalAccessMetricSet externalQueryActivity;
    private ProcessingMetricSet processingActivity;
}

public class BorderActivityMetric {
    private Long sequenceNumber;
    private Instant interactionInstant;
    private Boolean interactionOutcome;
    private Integer interactionSize;
    private String interactionReceiver;
    private String interactionSender;
}

public class IngresActivityMetricSet {
    private Map<Long, BorderActivityMetric> ingresMetrics;
}

public class EgressActivityMetricSet {
    private Map<Long, BorderActivityMetric> egressMetrics;
}
```

External-access and processing native observation shapes (retain separate semantic categories):
```java
public class ExternalAccessMetric {
    private Long sequenceNumber;
    private Instant interactionInstant;
    private Boolean interactionOutcome;
    private Duration interactionDuration;
    private Integer requestSize;
    private Integer responseSize;
    private String externalResource;
    private String operation;
}
public class ProcessingMetric {
    private Long sequenceNumber;
    private Instant processingInstant;
    private Boolean processingOutcome;
    private Duration processingDuration;
    private Topic processingActivity;
    private Integer inputSize;
    private Integer outputSize;
}
```

Each respective set holds its own sequence-keyed observations. Capture outcome at the point known; timestamp actual observation and use monotonic elapsed duration for measured intervals. Sizes in bytes, nullable when not known without additional work. Do not serialize or inspect payloads merely to obtain metric sizes. Identify sender/receiver/resource using safe logical references; no payload or secrets. Freeze an observation before publishing to its buffer; do not mutate it afterwards. These field contracts do not mandate setters, Lombok or any particular collection representation.

### 9.3 Bounded native capture

- Each native buffer individually bounded to a configurable maximum (default 1000 entries). Per-category enable flags and capacities, including specialised sets. Disabled capture avoids observation allocation. Functional work must not wait for MetricsBroker's read, aggregation or network reporting.
- Sequence numbers local to each metric buffer; atomic sequence source (AtomicLong), cheap independent discard accounting (e.g. LongAdder). Concurrent ordered buffer (ConcurrentSkipListMap is a candidate, not an adopted algorithm). Select the simplest bounded concurrent mechanism that actually delivers the outcomes. Do not assume checking ConcurrentHashMap/ConcurrentSkipListMap.size() and inserting separately guarantees a bound, or that a concurrent counter snapshot is transactional.
- Drop oldest under overflow, account for discarded observations separately, and never misrepresent retained samples as complete capture. Broker consumes batches asynchronously, removes only observations actually acquired for consumption, avoids double counting or lost concurrent inserts. No buffer replacement that causes producers retaining a direct reference to append to an abandoned buffer.
- Prefer direct cheap append over modelling every metric write through a general protected exclusive lock. Use ProtectedResource for appropriate stable snapshots or ownership transfers, not by reflex on the functional capture path.
- Establish measurable overhead and strict capacity outcomes before selecting a buffer implementation. No arbitrary performance promises or complex lock-free framework without need.

### 9.4 Calculation and shared representation

Both default and specialised metrics sets must support a common calculation and mapping contract. Intended signatures:

```java
public void calculateMetrics();
public Map<Topic, Map<String, String>> mapMetricToCommonRepresentation();
```

The latter maps **calculated statistics**, not a dump of native observations. Use valid nested Map generic syntax, not the conversational shorthand. Allow specialised metric sets to do their own aggregation and produce entries in the common representation. Establish base/subtype participation without an unnecessary parallel mapper framework. Mapping is non-destructive, produces safe immutable/deeply detached reporting snapshots, and neither reconsumes samples nor resets statistics. Use explicit units and semantic metric Topics/keys; no collision or ambiguity across specialties. Retain component identity and scope alongside results.

MetricsBroker is asynchronous and performs or drives calculation. Maintain lifetime cumulative statistics as appropriate and fixed reporting windows aligned to UTC time using observation time, not collection time. Govern window duration centrally; configurable duration and finalisation delay. Closed windows are immutable, and timing/coverage and loss/partial information accompanies results. Distinguish current/open results, final closed windows and lifetime values; missing observations do not imply zero activity. Separate calculation/consumption from reporting (report retry must not recalculate/double count). Common statistics appropriate to the observation include counts, successes/failures, known sizes and measured durations; exact aggregates, quantiles, vocabulary and treatment of nulls to be proposed and reviewed, not proliferated automatically.

On component termination, stop new capture, allow final drain and final partial-window calculation/reporting, release owned set under a bounded retention policy. Document exact failure treatment; metric reporting is not an audit or durable delivery guarantee, particularly on abrupt plant loss. Do not let unavailable reporting block functional work indefinitely. Reconcile at design review: late samples after seal, wall-clock skew, snapshot and interval IDs, reporting retry/retention bounds, concurrent consumption, approximate counter semantics, final shutdown races and provider self-metrics. Do not assume central persistence or an external metrics system has already been chosen.

## 10. Explicit supersessions and continuity

Prepare a traceable before/after table against the actual accepted 1.1.48/1.1.49 decisions, not just the table below. Retain unaffected earlier decisions. Where an earlier statement conflicts with the now-agreed direction, propose explicit replacement wording and identify impacted acceptance criteria, dependencies and source/evidence locations.

| Earlier baseline/proposal | Reconciliation direction |
|---|---|
| SoftwareComponent in Calliope; Jakarta lifecycle exception for Calliope | Both runtime base classes in Mechane-Foundation; Calliope remains representation and generic values/utilities; reconcile dependency exception. |
| Logical instance survives restart, distinct incarnation | UUID dies with actual instance; new execution/replacement receives new UUID. Reconcile registrations/incarnations without preserving component UUID. |
| Each component has its own Themis agent | One ThemisAgent per ProcessingPlant; one or more component-specific PEPs. |
| Component-local audit agent and/or independent audit config file | One KleioAgent per ProcessingPlant; component attribution, priority, granularity and mandatory audit remain. Nested configuration segments. |
| Separate local configuration object/file ownership | Complete immutable config per component; plant file with nested workshop/component segments; bootstrap then Kybernetes reconciliation. |
| Component owns MetricsSet/shared protected metrics copy | KybernetesAgent owns set; direct cheap capture reference, async bounded collection/calculated reporting. |
| ComponentRegistry notion as ComponentMap | Operational ComponentRegistry implemented by KybernetesAgent, also broker and configuration server, not a map utility. |
| Implicit CDI availability/automatic start order | Explicit idempotent prerequisite calls, one context per ProcessingPlant, actual readiness via watchdog. Binding/assembly details remain reviewable. |
| Generic runtime thread availability assumed or dependent on Kybernetes | Plant execution resources with separate supervision; explicit persistent/scheduled/transient logical activity ownership. |
| Plant participation demonstrates service availability/completion | Transport/hosting only; every recipient instance has its own functional state, eligibility, attribution and delivery outcome. |

Do not recast already accepted historical HCRLs as erroneous or edit them. Use new change lineage. The following are continuing decisions: canonical identity/Topic contracts, representation independence, seven operational statuses, protected state/configuration resources, mandatory Role, lifecycle null/error semantics, fail-closed authority, nested ownership, replication and individual delivery accountability. Preserve established service guarantees and distinguish intended capability from current implementation.

## 11. Proposed BL-0016 revision and increment boundaries

Produce a new candidate revision following the repository's numbering convention (expected 000.004 if no intervening revision) and propose a revised increment structure. This suggested decomposition is for review, not new release allocation; adapt numbering to the existing backlog without silently deleting claims or changing scope.

| Increment | Proposed scope | Exit evidence (future implementation) |
|---|---|---|
| 1 — bounded HCIM import | Preserve exactly; no new import work. | Existing source comparison, documentation, regression and manual full-reactor report; independent/formal acceptance outstanding as applicable. |
| 2A — reusable Calliope foundations | ProtectedResource and generic values/configuration/heartbeat data; retain canonical model boundaries. | Existing PR and value outcome tests reconciled; Calliope stays runtime-independent. |
| 2B — Mechane SoftwareComponent | New module allocation, canonical reference, immutable Concept/Role/UUID, containment, lifecycle and configuration contracts; actual CDI root and composition outcomes. | Common SC behavioural test plan, dependency direction, failure/idempotence, configuration snapshots. |
| 3A — Mechane runtime and composition | MechaneSoftwareComponent and ProcessingPlant/Workshop/Ergon/Worker; runtime/CDI composition, per-plant provider contracts and registry, configuration bootstrap/reconciliation. | Multi-component configured plant outcomes, actual container verification, lifecycle graph and registry correctness; no fake authority. |
| 3B — execution/supervision | Managed activities, watchdogs and heartbeat mechanisms; resource isolation and shutdown. | Mechane supervision/activity/heartbeat outcome plan. |
| 3C — metrics | Native base and specialised sets, bounded cheap capture, Kybernetes ownership and asynchronous calculated reporting contracts. | Concurrent bounded capture, statistical correctness/report separation and functional overhead evidence. |
| Downstream integration | Refactor actual Themis/Echo/Kleio/Kybernetes bindings, Mechane Mesh and Petasos/Camel/Artemis patterns, subsequent Paradeigma demonstration. | Preserve explicit backlog obligations, dependent integration and MC scenarios; scope/release allocation separately adjudicated. |

Resolve which provider integration is mandatory for each foundation increment and what is a later implementation item. Do not defer existing BL-0016 acceptance obligations merely by moving them to the last row. In particular, do not put a circular dependency or fake runtime into an intermediate increment to make tests pass. If a foundation outcome requires a concrete provider, state the dependency and propose a separately verifiable sequence.

## 12. Outcome-oriented verification requirements

Prepare revised test plans with stable scenario IDs, mapping old vectors to retained/revised/deferred outcomes. Preserve existing regression cases (including 52 planned outcomes, 72 vectors, two actual CDI scenarios and six MC scenarios from earlier planning), without treating their count as an acceptance measure. Separate tests of Harmonia behaviour from library tests proving JGroups, PostgreSQL, Java, or the test framework works. A regression PASS is necessary but not proof of system availability. The broader functional/system assurance exercise must be demonstrated with Paradeigma when available. The following are required design coverage, not asserted executions.

### 12.1 Foundation and CDI

- PR: uncontended access and replacement; contending timeout including zero/submillisecond; interruption; failure before entry; exception propagation and subsequent successful access; atomic detach with no lost concurrent compound updates; custom defaults; null/negative/overflow, same-object exchange, immutable returned snapshots and stable shared wrapper identity. Preserve existing PR01–15 traceability.
- Identity: two independent instances of one Concept have separate UUIDs, restart receives new UUID, complete Topic versioning and canonical namespace round-trip; reject incomplete specifications; immutable retained Role, no role-based automatic permissions. Test old instance removal and replacement identity.
- Containment: register siblings of same Concept, reject duplicate/self/cycle/multi-parent/reparent, preserve inverse and point-in-time immutable snapshot; failed-start/termination cleanup; parent shutdown with children; separate runtime containment from inherited native model graph.
- Lifecycle: actual CDI injection before callback, explicit repeat initialisation does not repeat hooks; concurrent/reentrant invocation, success and non-null error including empty string, unexpected exception, timeout and interruption, cleanup and primary failure retention, incomplete readiness, failed shutdown and cannot resume after closure. Test through actual CDI proxy/context, not only manual @PostConstruct invocation. Include actual WildFly/Camel plant composition in downstream verification; Weld SE root tests alone do not prove product packaging.
- Configuration: initial type/default, nested parent file/segment resolution and independent siblings, deep immutability, wrong type, opt-out, authorised whole-object update and consistent old/new readers, failed application retains old snapshot without false rollback claim, publication failure, concurrent reconcile and shutdown, late update rejection, reconcile desired vs effective. Verify metadata and effective behaviour where observable, not only record equality.

### 12.2 Plant, registry, execution and supervision

- Configured plant starts exactly one shared solution/site/platform context, CDI container and CamelContext; expected workshops/components instantiated from configuration. Validate each actor's actual identity, containment, scope and registry entries. Root and agents register without circular startup, false authority or duplicate initialisation.
- Registry retrieves per-instance state/configuration/metrics with correct ownership, supports multiple replicas, immutable membership snapshots, concurrent updates/removals, no stale references interpreted as current availability. Separate registry access from functional capture.
- Component PEPs enforce real Themis policy; test missing authority, invalid/expired control and attribution. Audit/logging forwarders retain originating component identity and established failure/mandatory capture semantics. Plant health and registry presence do not override denied authority.
- Kybernetes main, watchdog and reporting activities behave independently. Saturate functional executor and demonstrate supervision still runs within specified bounds; cancel transient activities and ensure active tracking clears, terminal outcomes retained as defined. Exercise service exception and unresponsive activity; distinguish thread running from progress or completion.
- Watchdog: no OPERATIONAL from successful constructor or initialisation alone; first assessment, subsequent changes, failure/degradation/recovery, no overlap, stop and no stale publication after termination; configure interval changes if supported.
- Heartbeat deterministic time and correlation tests: component/activity scope, fresh challenge, valid response, wrong challenge/response, duplicate, expiry edge, late response while newer challenge outstanding, independent last-valid instant, min interval from assessment, stop/restart reusing key, concurrent response/timeout and late shutdown callback; ensure no challenge content in snapshots and no implicit authorisation. Demonstrate responder that does not hold initiator's active heartbeat record.

### 12.3 Metrics outcomes

- Component declares default/specialised set, correct per-instance Kybernetes ownership and direct capture; no recursive agent self-registration; independent sets for replicas/categories.
- Enable/disable and per-buffer capacity: exactly bounded even with concurrent producers and asynchronous drain, oldest-discard policy, monotonic local sequence semantics, explicit loss accounting, no deadlock, no unbounded retention, no functional wait on slow/stalled reporter. Distinguish actual capture loss from lack of activity.
- Verify real known inputs/outputs, outcomes, durations, sizes including null unknowns, timestamp and component attribution. Exercise external access and processing metrics independently; no extra serialization or payload capture. Test disabled and enabled overhead against an uninstrumented functional baseline with repeated comparable workloads, allocation and CPU/memory/latency measurements. Propose measurable budgets for review, not arbitrary thresholds or tests of AtomicLong internals.
- Staged deterministic observation stream with hand-calculated expected statistics; per-window and lifetime results, window boundaries, delayed collection and finalisation, reporting retry and duplicate prevention, overflow/partial signalling, unknown data and empty intervals distinguished. Specialised set calculates and maps to correct nested common representation. Mapping repeated without mutation or double consumption.
- Final partial drain and bounded shutdown, reporter unavailable, abruptly lost plant (no promise of metric durability). Verify no telemetry secrets or PHI. Separate Camel/Artemis measurements from component-derived results; defer final cross-layer mapping until instrumentation patterns chosen.

### 12.4 Preserve downstream MC-01–MC-06 outcomes

| ID | Required observation in a realistic multi-component/multi-plant demonstration |
|---|---|
| MC-01 | Multiple eligible replicas of a Concept can service functional requests concurrently; capability remains available with an eligible alternate. |
| MC-02 | Fail target component while its plant stays connected; that component becomes ineligible, without treating every other component as failed. |
| MC-03 | Transport/plant receipt alone is not recipient component admission, successful processing or completion. |
| MC-04 | In-flight component failure produces explicit accountability; no silent loss or false success. Do not prescribe delivery/retry algorithm yet. |
| MC-05 | Replacement obtains new UUID; old instance is removed/ineligible, identity and attribution not accidentally reused. |
| MC-06 | All instances of a Concept unavailable while hosting plants remain live; capability is unavailable, not falsely healthy. |

Retain pub/sub overlap and attribution, replica behavior, JGroups/HTTP bridge identity and Python interoperability as subsequent Mesh acceptance outcomes. Future implementation plans should identify real process/container/cluster fault injection and actual end-to-end assertions (e.g. recipient commit or successful service result, rather than simply a send/ACK). Do not conflate transport delivery with business completion, assume exactly-once semantics, or claim reliability/HA because infrastructure exists.

## 13. Open decisions and deferrals

Create an explicit review register with candidate options, consequences, dependencies and affected tests. The items below are not a licence to expand the work. Prefer the smallest mechanism consistent with outcomes; avoid introducing significant classes or services just to resolve a naming problem.

| Subject | Still to settle |
|---|---|
| Module boundaries | Exact module/package names, dependency direction including Jakarta scope, generic heartbeat data allocation, existing class/interface name reconciliation. |
| Runtime API | Runtime child getter name, reference/identity access failure details, common reconfigure surface and lock/admission mechanics, assignable read/type failure rules, lifecycle error surfacing with safe exception handling. |
| CDI | Scope/proxy constraints, contextual creation and parent/config supply, bootstrap of provider dependencies, self-registration, parent shutdown, actual production packaging/resource bindings. |
| Context | Exact SolutionObject, SiteObject, PlatformObject homes/contract and bootstrap source; no duplicate solution namespaces. |
| Configuration | Schema, authority, revisions, effective-state reconciliation, application and publication failures, settings that support change, initial file and nested segment loading. |
| Registry | Exact instance keys and version-sensitive Concept grouping, update atomicity, membership/eligibility removal choreography and view ownership; thread-safety without global contention. |
| Provider APIs | Exact ComponentRegistry/MetricsBroker/ConfigurationServer/PDP/AuditForwarder/LogForwarder/ExecutionResourceProvider signatures and integration sequence; make existing services fit the shared framework without breaking their accepted guarantees. |
| Execution | Managed facilities/layer choices, resource limits, cancellation and escalation, scope of activity progress tracking. No universal progress timeout. |
| Heartbeat | First schedule and deadline clock, correlation implementation, secure dispatch/response context, race handling, snapshot/report policy and update/stop semantics. |
| Watchdog | Operational reason vocabulary, assessment failure rules and interval reconciliation. Do not infer generic permission or external availability. |
| Metrics | Truly bounded concurrent capture algorithm, sequence/eviction accounting, report structure and units, exact statistics, window duration/finalisation, late/clock-skew treatment, retention, shutdown/drain and reporting failure; measured overhead budget. |
| Transport/system | Mesh discovery/topology, relay and bridge redundancy implementation, routing, recipient admission, delivery acknowledgement, replay/retry/recovery and storage; Petasos/Artemis and Camel instrumentation; not selected in this task. |
| Governance | Software predecessor sequencing, independent Increment 1 disposition, final increment/release allocation, outstanding Kleio/Paradeigma obligations. |

Defer full Mesh construction, distributed task recovery and routing, a generic metrics persistence/export platform, detailed Pylai/DigitalTwin execution pattern, additional WildFly layering/Undertow tests, and integration implementation. Do not require a new PoC to close a merely deferred item. Conversely, identify decisions that genuinely block the next bounded increment.

## 14. Required Codex outputs

Use established repository templates and paths. Prepare:

1. **Preflight and focused reconciliation assessment:** verified branch/revision and index/working-tree status, authoritative architecture and pending software status; map every material decision in this assignment to the current canonical statement, backlog and engineering note. Identify actual source reuse vs gap. Record before/after wording, affected elements/relationships/dependencies and acceptance criteria. No wholesale architecture regeneration.
2. **Architecture change proposal:** prospective 1.1.50; draft canonical wording/relationship changes only in evidence, covering class allocation, runtime composition, shared agents, configuration, execution, heartbeat/watchdog and metrics ownership/accountability. Identify all supersessions and preserve accepted history.
3. **Pending HCRL 1.1.50/001** (or next prospective number if preflight contradicts it): concise, separately adjudicable substantive DRs with decision options, consequences, evidence and traceability, separate bounded minutiae/provenance entry. Record no Solution Architect dispositions on Mark's behalf. Do not make one review decision cover unrelated new exceptions.
4. **Revised BL-0016 candidate and engineering Design Note:** agreed contracts, dependency boundaries, increments/prerequisites, open decisions and explicit deferrals. Reconcile prior Calliope test/lifecycle proposals and obsolete Junie instruction. Include diagrams or signature sketches only as necessary, not production source.
5. **Revised outcome-based test plans and traceability:** maintain original vector lineage even if allocation changes; propose Mechane-specific scenarios, verification levels, measurable outcomes and deferred system demonstrations. Mark all new tests as planned/unexecuted. Propose the next bounded implementation assignment, conditional on relevant architecture and software authorisation; no implementation today.
6. **Task and Report evidence:** use required copyright/SPDX and semantic documentation governance. Record attributable task and report times, checks actually performed, limitations, decisions still requiring Mark's approval and actual untouched areas. Verify relative links, document structure, decision numbering, traceability, dependency consistency and preservation. Report only checks actually completed. Do not run the entire software reactor or regenerate publications as a substitute for reconciliation; there are no software changes in this assignment.

Suggested decision groupings: runtime/model allocation; identity and configuration; lifecycle/CDI/runtime; processing-plant and provider/registry architecture; execution/heartbeat/watchdog; metrics ownership/capture/statistics; downstream delivery/increment boundaries; bounded minutiae. Split further only where independent authorisation is necessary. Keep the review concise enough for Mark to adjudicate without re-reading every inherited design decision.

## 15. Stop condition

Deliver candidate documents and a concise report listing the paths, material changes, open decisions and verification results (including any FAIL/UNRESOLVED/TIMEOUT). Await Solution Architect review. No software implementation, canonical application, architecture release allocation/publication/registration, software acceptance or Git action is authorised by this assignment.

