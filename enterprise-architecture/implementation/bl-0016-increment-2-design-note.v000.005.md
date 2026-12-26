<!-- Copyright (c) 2026 Mark Hunter. SPDX-License-Identifier: GPL-3.0-or-later -->

# BL-0016 · Increment 2 engineering Design Note

Revision 000.005 · DR-9.03 corrected 2A supplement under Architecture 1.1.50/001.
[Review](../design/register/1.1.50/hcrl-1.1.50-001.complete.md) ·
[BL-0016 000.005](../backlog/BacklogItem-0016-Mechane-Foundation.v000.005.md) ·
[Contract sketches](../design/evidence/1.1.50/001/before/assignment.md) ·
[Previous note](bl-0016-increment-2-design-note.v000.004.md)

Review §§3–9 of the linked assignment as the detailed field and operation specification
with the qualifications below. The [adjudication](../design/evidence/1.1.50/001/before/ai-agent-tasks/unresolved-architecture-150-application.md) governs refinements. Java mechanisms, names where
unsettled, example budgets and failure surfaces are options. No implementation authority.

## 2A · Engineering decisions

[Solution Architect direction](../design/evidence/software-0.0.4/001/before/ai-agent-tasks/unresolved-bl-0016-2a-reconciliation.md)
supersedes the package and heartbeat alternatives in the sketches and prior note.

Under `net.fhirfactory.harmonia` use these Calliope packages.

- `frameworks.concurrent` for ProtectedResource and ProtectedResourceTimeoutException.
- `model.operations` for OperationalState, OperationalStatusEnum, Heartbeat,
  HeartbeatStatusEnum and HeartbeatSnapshot.
- `model.configuration` for ConfigurationObject, ConfigurationFile, SolutionOwner and SoftwareComponentConfigurationFile.
- `frameworks.configuration` for HarmoniaEnvironmentProperties.

## 2A · ProtectedResource

One wrapper owns one current T, one private final non-fair ReentrantLock and one final Duration.
Construct with T alone for 1,000 ms or with T and a default Duration. No fairness option, lock accessor,
read/write interface split or unlocked value accessor. Each row is public and has two signatures.
Both throw checked ProtectedResourceTimeoutException and InterruptedException independently.

| Default | Explicit override | Effect under exclusive access |
| --- | --- | --- |
| `<R> R read(Function<T, R> operation)` | `<R> R read(Function<T, R> operation, Duration timeout)` | Invoke once on current value and return safe result. |
| `void update(Consumer<T> operation)` | `void update(Consumer<T> operation, Duration timeout)` | Invoke once for an in-place compound change. |
| `void replace(T replacement)` | `void replace(T replacement, Duration timeout)` | Install complete replacement, relinquishing old value. |
| `T getAndReplace(T replacement)` | `T getAndReplace(T replacement, Duration timeout)` | Capture old value and install new value in one critical section. Return old after release. |

Validate before acquisition. Reject negative durations even below one millisecond. Reject null
resources, replacements, callbacks and timeouts. Preserve nanosecond precision and saturate positive overflow
at Long.MAX_VALUE nanoseconds. Use interruptible timed tryLock including zero. False means acquisition timeout.
An interrupt propagates independently. Neither failure enters the operation or releases an unowned lock.
Execute under try/finally after acquisition. Callback exceptions propagate unchanged. Unlock does not undo
partial mutations. Stage fallible work on a private copy where partial changes are unacceptable.
The limit covers acquisition only. No callback deadline, cancellation, starvation bound or ordering promise.

**Ownership.** A supplier gives up mutable aliases on installation. Read callbacks observe only. Neither
callback may return, store, capture for later, stream, iterate lazily over or otherwise export mutable
contents or their reachable aliases. Return a scalar, deeply immutable snapshot or independent copy.
A copied list of mutable elements alone is insufficient. Keep callbacks short and synchronous, without
external calls, nested exchanges or lock-order dependencies. These are caller obligations. Java generics
cannot enforce them. Exchange a distinct, disjoint empty buffer for a full buffer to process the old one
outside the lock. Same-object or overlapping replacement cannot transfer exclusive ownership. Reject
identical references under lock on exchange. Require disjoint ownership. The wrapper
never changes identity.

## 2A · Values

Use exactly UNKNOWN, INITIALISING, OPERATIONAL, DEGRADED, FAILED, STOPPING, STOPPED in
OperationalStatusEnum. The public record
`OperationalState(OperationalStatusEnum status, String operationalStatusReason, String operationalStatusDescription)`
requires non-null status in the canonical constructor. The one-argument status constructor supplies two
nulls. Either string may be absent independently. Publish a whole record for actual local condition.
A request, observation expiry, external availability judgement and execution permission have no write path
to that record. There is no universal transition table. Use safe failure codes and descriptions.
Never log arbitrary hook text, records, configuration, exceptions or clinical data.

ConfigurationObject is an empty public concrete extensible class with a public no-argument constructor.
Specialisations own their invariants. Finish construction before publication, defensively copy nested
inputs and expose only deeply immutable values. For example, a limits snapshot copies each mutable input
into immutable limit values before freezing the list. No generic loader, deep copier or validation framework.

## 2A · Supplementary configuration foundation

[Scope decision](../design/evidence/software-0.0.4/001/before/ai-agent-tasks/unresolved-bl-0016-2a-supplement.md) ·
[Solution Architect dispositions and backlog criteria](../design/review/software-0.0.4/hcrl-software-0.0.4-001.pending.md#dr-9)

### Supplied declarations

Use public, concrete, extensible classes in `net.fhirfactory.harmonia.model.configuration`.
Give each a public no-argument constructor, private fields and conventional public
getters and setters. Document the class purpose, mutability, lifetime and limits
of authority, each field's meaning below and accessor behaviour in semantic JavaDoc.

| Declaring class | Field and type | Meaning |
| --- | --- | --- |
| ConfigurationFile | String configurationFileName | Supplied file name. Assigning it performs no file access. |
| ConfigurationFile | String version | Revision of the declaration, independent of the software release and Topic versions. |
| ConfigurationFile | String checksum | Supplied content integrity identifier. Preserve its text without inferring validity. |
| SolutionOwner | String organisationName | Name of the organisation responsible for the solution. |
| SolutionOwner | String contactName | Designated contact for that organisation. |
| SolutionOwner | String contactDetail | Supplied means of reaching that contact. Treat contact data as sensitive. |
| SoftwareComponentConfigurationFile | SolutionOwner solutionOwner | Declared owner and contact details, conferring no permissions. |
| SoftwareComponentConfigurationFile | String solutionName | Name of the solution to which the declaration belongs. |
| SoftwareComponentConfigurationFile | Topic componentConcept | Concept the component is declared to fulfil. |
| SoftwareComponentConfigurationFile | Topic componentRole | Independent role in the solution, conferring no security grant. |
| SoftwareComponentConfigurationFile | String componentDescription | Human-readable purpose of the declared component. |

SoftwareComponentConfigurationFile extends ConfigurationFile directly and inherits its
three properties without shadowing. SolutionOwner is a separate mutable value.
Support incremental population and reassignment. Preserve both supplied
`net.fhirfactory.harmonia.model.core.naming.Topic` values including order and versions.
No universal RDN shape, derivation of one Topic from the other or runtime identity lookup.

Keep this mutable input hierarchy separate from ConfigurationObject. Leave that class
unchanged. Never publish the declaration or its mutable children as effective state.
The ProcessingPlant still owns one file with nested segments. No actor gains a file.
SHA-256 is intended. Defer canonicalisation, calculation and verification to a future
ConfigurationLoader. A checksum establishes neither authenticity nor permission.
Future Themis integration governs both. No specialised component files beyond this
common declaration, loader, manager, XML binding, signature checks, HA, replication,
Kubernetes support or dynamic reconciliation in 2A.

### Environmental access

Place `HarmoniaEnvironmentProperties` in `net.fhirfactory.harmonia.frameworks.configuration`.
Use JDK APIs only. Uppercase with Locale.ROOT and replace each period and hyphen
with an underscore. Read the resulting key from the process environment. Provide
mandatory and explicit-default optional access for String, Boolean, Integer and
Enum. Bind the enum class, result and optional default to the same
`<E extends Enum<E>>` using `Class<E>`. No system-property fallback, file overrides,
precedence rules, reconciliation, infrastructure adapters or authorisation.

**Accepted with correction under DR-9.03.** Reject empty and whitespace-only
mandatory Strings as invalid. Preserve every supplied optional String verbatim,
including empty and whitespace-only values. Preserve padding around nonblank
Strings in both modes. Method names and internal structure remain with Junie.

| Environment observation | Mandatory lookup | Optional lookup |
| --- | --- | --- |
| Key absent | Missing property | Explicit default |
| Present empty String | Invalid value | Empty String |
| Present whitespace-only String | Invalid value | Supplied String verbatim |
| Present empty typed input | Invalid value | Invalid value |
| Present valid input | Supplied or parsed value | Supplied or parsed value |
| Present malformed typed input | Invalid value | Invalid value |
| Environment access failure | Explicit failure | Explicit failure |

Require a nonblank key and a valid enum type. Never trim values. Accept only
ASCII true or false ignoring case, signed or unsigned ASCII decimal digits within
Java Integer range (optional leading + or -), and exact enum constant names.
Reject overflow, whitespace around tokens, alternative spellings and unknown constants.
Distinguish invalid arguments, missing keys, malformed values and failed environment
access. Never substitute defaults on failure. Keep diagnostics value-free including
causes, suppressed exceptions and debug output. Parser exceptions can echo input.
Translate them safely without attaching unsafe text. Avoid logging values or defaults
even on success. Do not render declaration contents or owner details in diagnostics.

## 2A · Heartbeat data boundary

The owner supplies one mandatory opaque Topic as the heartbeat identifier for either
component or activity scope. Use it directly. No HeartbeatIdentifier, extra activity UUID,
RDN inspection or UUID conversion. Preserve Topic identity and matching semantics.
Both cycle bounds are required. Enforce `0 ≤ minWaitForNext ≤ maxWaitForNext` and
`maxWaitForNext > 0` on construction and any change. Preserve a valid pair on rejection.
The owner protects mutable Heartbeat externally with ProtectedResource. No internal lock.
Create a detached immutable HeartbeatSnapshot under that protection with only the Topic,
both durations, all three timestamps, status and awaitingResponse. Exclude challenge
and response from snapshots and all diagnostics, including generated string rendering.

Retain §8.1's Instant fields lastHeartbeat, challengeIssued and lastAssessment,
Duration fields minWaitForNext and maxWaitForNext, String challenge and response,
HeartbeatStatusEnum status and boolean awaitingResponse. Start UNKNOWN with no times
and no pending response. VALID, INVALID and EXPIRED are completed assessments.
Pending is independent of the previous result. Only a verified valid response advances
lastHeartbeat. Preserve it on invalidity and expiry. Scheduling and correlation stay in 3B.

## 2B · Realised components in Mechane-Foundation

`public abstract class SoftwareComponent extends ApplicationComponent` is non-generic and reserved for
significant realised components. Preserve native constructors' semantics, digest, identifiers, aspects,
validation, traversal and final Element methods. Keep inherited model children() distinct from runtime
getSubComponents(). Do not add runtime links to the native model graph or infer a runtime UUID from a digest.

### Identity and retained specifications

At construction create a fresh final UUID and two private final ProtectedResource wrappers.
Start state at UNKNOWN. Propose a private uninstalled configuration sentinel of the base type behind
an access guard. Never return it as a default. No overridable calls during construction.
At initialisation obtain the case-sensitive solution namespace from the validated per-plant SolutionObject. Build the existing SoftwareComponentInstanceReference(solutionName, concept, id) once.
Reject missing or malformed identity inputs. Publish the established attributes together before the
specialised hook. Expose getConcept() from the reference, plus getInstanceId(), getInstanceReference() and
getRole(). Reject access before establishment. Keep historical identity readable after termination.
Each restart, replica and replacement has a new UUID. Never import or persist an ID for restart continuity.
Kybernetes registration generation belongs only to control-plane evidence.
Re-registration changes neither the reference nor identity equality. Reject stale grants
and retain restrictions across generation changes.

| Public specification evaluated once on the successful path | Retained consequence |
| --- | --- |
| `abstract Topic specifyConcept()` | Mandatory, complete versioned Topic in the reference. Concept can exist without an instance. |
| `abstract Topic specifyRole()` | Mandatory immutable Role Topic, separate from reference equality and authorisation. |
| `ConfigurationObject specifyConfigurationObject()` | Default new base object. Validate non-null and install once. |
| `Class<? extends ConfigurationObject> specifyConfigurationObjectType()` | Default ConfigurationObject.class. Retain the declared type. |
| `boolean specifyDynamicConfigurationSupported()` | Default false. Retain even if a later direct specification call would differ. |

Runtime getters use only retained values. Keep the actual configuration in its single wrapper.
Use complete entry comparisons for version-sensitive observations. Do not use Topic.equals alone
for instance comparison. Preserve namespace case and the canonical reference round trip.

### Access and serialisation

- `public OperationalState getOperationalState()` reads the snapshot. `protected void setOperationalState(OperationalState state)`
  replaces a non-null snapshot on behalf of the component. No public writer or mutable handle.
- `public <T extends ConfigurationObject> T getConfiguration(Class<T> configurationType)` reads once
  and casts the installed snapshot with the requested token. Propose allowing assignable supertypes,
  rejecting null tokens and failing incompatible reads with ClassCastException. A successful base read
  grants no right to install arbitrary subtypes.
- All three propagate ProtectedResourceTimeoutException and InterruptedException. The two getters
  acquire only their respective wrapper. Preserve wrapper references for future plant views without
  exposing a general mutation path.

Proposed minimal coordination uses one private per-instance admission lock for lifecycle, state writes
and configuration changes. Acquire it interruptibly with a bounded wait for checked operations, then
acquire at most one resource at a time. Readers take no admission lock. Use a short separate shared
containment critical section for graph operations only. Never wait for admission or resource locks or
invoke specialised code inside graph updates. Keep hooks bounded and prohibit recursive lifecycle or
configuration entry with an in-progress guard even on the same thread. Allow the owner to set state
during initialisation. Reserve terminal writes to common code. Admission means logical exclusivity. Reserve the operation under the short guard,
release it before hooks, waits or other lock acquisition, and revalidate the reservation
before publication. Retain serialisation through completion. No activity suspension or
external wait under any shared resource lock, including ProtectedResource callbacks.
Stage data, release the resource, wait, then recheck assumptions before mutation.

### Lifecycle traces

**Admission.** Keep common start, termination and change entry under owner control.
Check a guarded phase even on recursive calls. An already completed start returns
without effects. A competing caller waits within budget for the actual result or
receives an explicit incomplete outcome. Never report a recursive start as completed.
Review final methods on dependent beans versus delegation behind proxyable interfaces.

**Start.** Jakarta `@PostConstruct public void initialise()` admits a single start.
Establish retained identity, publish INITIALISING, install validated configuration, then register
any supplied parent before `protected abstract String additionalInitialisation()`. An empty string is a failure. Null alone indicates
success. Then call `protected void finaliseInitialisation()` once. Its default establishes OPERATIONAL.
A specialisation can leave INITIALISING for later assessment. No watchdog for the ordinary base.
On a returned error or unexpected exception skip remaining success work, retain the primary failure,
block normal work, undo any incomplete membership and attempt FAILED. Never retry start on this identity.

**End.** Jakarta `@PreDestroy public void terminate()` closes admission on winning the same lock,
before STOPPING. Finish an earlier admitted update first. Reject subsequent reconfiguration even during
the termination hook. A visible closing flag allows prompt rejection. Call
`protected abstract String additionalTermination()` once. In finally attempt each applicable cleanup
including membership removal, even if an earlier step failed. Null indicates hook success. Publish
STOPPED only if all required steps succeeded, otherwise FAILED. Seal the instance on either outcome,
including cleanup failure. Repeated termination must not repeat effects. No finaliseTermination hook.
Historical reads do not imply eligibility. Specialised operations must respect closure too.

**Failure precedence.** Lifecycle callbacks declare no checked exceptions. Catch checked access
failures internally, including inside the default finalisation hook. Convey failures to the enclosing
lifecycle handler without losing the cause. Preserve the first returned error or exception, attach
secondary cleanup/publication errors separately and restore interruption on exit after bounded cleanup.
Retain restricted details locally and expose safe summaries only. A lock timeout during FAILED publication
cannot guarantee a visible FAILED record. Close work admission independently, preserve the last observed
value as potentially stale, surface the failure to the lifecycle owner and record the unresolved publication.
Never report a successful start or stop on that path. No unchecked diagnostic echo.

### Containment

`public SoftwareComponent getParent()` returns null at a root. `public Set<SoftwareComponent> getSubComponents()`
returns an immutable point-in-time set of direct members without order semantics.
`protected void registerChild(SoftwareComponent child)` and `protected void removeChild(SoftwareComponent child)`
are parent operations. Under the same graph guard as both reads, validate before changing either side.
Require a viable parent and initialising child with established identity. Reject null, self, duplicate UUID,
existing or former live parent, closed participants and any child on the prospective parent's ancestor path.
Check identity independently of object equality. Preserve distinct same-Concept siblings and reject equality
collisions that would lose members. Add membership and inverse together. Remove only the matching pair
as part of termination or failed-start cleanup. Never leave a detached live child free to move.
A snapshot freezes membership only. Separate reads can span real graph changes.

A parent decides required children from its own configuration. For ordinary tests use explicit assembly
with a supplied parent at the association phase. No lookup, reflection, discovery, automatic construction
or composition in the base. 2B proves root lifecycle and injection in CDI. 3A must prove configured CDI child delivery. The owner coordinates child-first shutdown. If a
parent is stopped first with live children, report failed cleanup, prevent new admissions and preserve
inverse consistency until child cleanup. No implicit cascade.

### Dynamic configuration

Propose a protected, non-overridable common entry `String reconfigure(ConfigurationObject proposed)`
with the two checked acquisition exceptions, subject to review of CDI proxy constraints. Only the
specialised owner can route authorised requests here. The protected `String applyConfiguration(ConfigurationObject proposedConfiguration)`
hook defaults to “Dynamic configuration is not supported”. Both the declaration and hook must be
overridden for effective support.

1. Under admission, reject closed, uninitialised, failed-start, recursive or unsupported requests.
   Check the retained declared type against the non-null proposal. Never call the hook on rejection.
2. Keep the logical reservation through application and publication.
   Release shared locks before external waits. Exclude competing updates, revalidate
   the reservation and authority before publishing, and reconcile uncertain effects. The hook sees a complete immutable proposal.
   Readers continue to see the previous snapshot. Null alone authorises complete replacement under
   the existing configuration wrapper. A returned error or exception leaves the old reference installed.
3. If application changed behaviour and then failed, the specialisation restores or preserves effective
   behaviour or signals operational failure. If publication fails after the hook succeeded, the old
   snapshot remains installed. Block further work and report FAILED or unresolved state publication
   until the discrepancy is addressed. Never replay the hook blindly or claim generic rollback.

## 3A · Composition and configuration

Reuse Pegacorn::Petasos concepts of ProcessingPlant, Workshop and WUP (MechaneErgon)
without legacy monitoring, FHIR, task or container coupling. Harmonia::Petasos
retains its opaque messaging boundary. A MechaneWorker carries significant non-Ergon work.
The configured parent selects children. Resolve the supplied startup file once
per plant through initialConfigurationBootstrap. Validate complete parent content
before deriving Workshop and independent child segments. Reject ambiguous, missing
required or invalid content before starting that branch. No generic file discovery.

One JVM hosts one plant, CDI container and CamelContext by default. Inject SolutionObject,
SiteObject and PlatformObject. Initialise prerequisites explicitly and idempotently,
allowing for callbacks during proxy creation. Validate the namespace before reference
construction. Keep the file bootstrap source independent of any identity it must establish.
Proposed sequence within common startup, subject to CDI proof:

1. Bind ready context values and managed execution infrastructure. Create the root
   with admission closed. Bootstrap configuration before specialised assembly.
2. Construct the KybernetesAgent with local holder storage available before lifecycle
   registration. Seed its own reference and metrics once without invoking its own
   injected services. Register the root from its established holders. Stage the other
   agents individually and expose only safe bootstrap operations. Failed registration
   unwinds the matching entries. No permissive fallback during cycles.
3. Bind real decisions, capture and logging. Supply parent and validated segment before
   each child callback. Register as starting, then assess independently in 3B.
   Keep service access closed until actual dependencies, permission and readiness hold.
4. On parent failure close admissions and explicitly unwind created children in reverse
   dependency order. Stop functional children before shared agents, retain supervision
   through bounded cleanup and withdraw registry visibility last. Revoke eligibility
   first. Preserve unresolved cleanup and stale views on timeout.

ProcessingPlant supplies ExecutionResourceProvider. ComponentRegistry indexes full
references to restricted reads of actual holders. Group by namespace plus complete
versioned entries provisionally. A per-group atomic immutable list update alone
cannot maintain two indexes. Prefer a short plant-local membership transaction
covering duplicate UUID, inverse and resource-index checks, separate from hooks,
reads and capture. Check generation on removal to avoid deleting replacements.
Management activity observes changes independently of functional reads.

MechaneConfigurationObject extends ConfigurationObject with watchdog interval,
heartbeat Topic/min/max definitions, log threshold, audit defaults and per-category
enablement and capacity (1,000 each), plus typed extensions. Propose startup-only
identity, topology, capacity and provider binding. Consider live threshold, audit
defaults within policy, interval and enablement only with explicit support and
tested effective transitions. Keep existing Echo LogSeverity and Kleio AuditPriority,
AuditGranularity and AuditLevelAssignment meanings via adapter mapping. No provider
imports or relaxation of mandatory policy.

For configurationReconciliation propose authenticated target, full instance,
expected effective revision, proposed revision and complete validated object.
Check Themis decision and current control before admission, reject stale/conflicting
changes and reconcile unknown prior results before replay. Confirm actual applied
revision and behaviour before acknowledging convergence. Timeouts before entry have
no effect. After ambiguous application hold affected work and query owner evidence.
Keep this configuration distinct from authoritative Operational-Target-State activation.

## 3B · Execution and observation

Use managed thread factory for persistent work, scheduling for supervision and
managed functional executor for transient work. Protect supervisor capacity.
Kybernetes main, main-watchdog and main-reporting operate independently. The middle
activity is its sole component watchdog. Track each execution by its single two-entry Topic, retain handles privately, remove terminal entries and count outcomes.
Cancel cooperatively under bounds, report unresponsive work and escalate for external
restart where necessary. No forced death, generic progress timeout or liveness inference.

<a id="activity"></a>
### Activity lifecycle · DR-6.01–6.03

The [follow-up direction](../design/evidence/1.1.50/001/before/ai-agent-tasks/unresolved-activity-lifecycle.md)
supersedes §7’s proposed ExecutionActivityIdentifier. MechaneSoftwareComponent
offers the following protected operations to its own specialisations.

```java
protected void activityRegister(Topic activityId);
protected void activityStart(Topic activityId);
protected void activityPause(Topic activityId, long milliseconds, boolean activityBlocking);
protected void activityPause(Topic activityId, Instant continueInstant, boolean activityBlocking);
protected void activityPause(Topic activityId, Topic event);
protected void activityEnd(Topic activityId);
protected void activitySignal(Topic event);
```

**Identity and ownership.** Build a completed immutable Topic using existing
TopicBuilder.addEntry twice. First supply the process name, then the fresh execution
UUID as text. For new compact UUID values follow the [Guide](Harmonia-Implementation-Guide-Philosophy.md#topic-identification).
Keep the agreed two-entry activity contract specific to activities. Qualifier spelling
and version policy remain for 3B. No codec or activity work in 2A.
Topic equality ignores versions, so a version cannot separate executions. No UUID
property on Topic. Keep full owner reference separate. Reject invalid shape, conflicting
registration and foreign or stale calls without disturbing a live execution.

**Lifecycle.** Register before entry, start once on the executing path and end in
cleanup. Starting records RUNNING. Retain REGISTERED, SCHEDULED where applicable,
STOPPING, COMPLETED, CANCELLED and FAILED with registeredAt, startedAt,
lastExecutionAt and completedAt. A pause transitions only from RUNNING.
Propose SUSPENDED_TIMED and SUSPENDED_EVENT plus a blocking dimension so a timed
wait can also be blocking. Expose the effective blocking mode, false for event waits. Record an immutable
observation containing owner, activityId, status, suspension onset, expected resume
Instant or safe event Topic, mode, observation time and generation. Redact unsafe
values. Keep handles, locals and stack private. Never infer failure from suspension
alone. Publish terminal outcome before active removal. Distinguish cancellation
and exceptions from normal end even when cleanup runs. Decide how the void API
surfaces invalid transitions, interruption and failure to the owner.

**Same execution.** Pause suspends the caller at the call site. On successful
continuation the next instruction sees the same local values and nested frames.
No method restart, callback replay, durability or process-restart continuation.
Prefer virtual threads only through a supported managed binding. Verify the exact
WildFly/JDK/CDI combination, required scopes and security context, cancellation,
pinning under load and shutdown. Do not extend expired request or transaction
lifetimes. If unsupported, hold that binding for review of a managed platform-thread
alternative and its capacity limits. A virtual thread alone establishes no context
propagation or permission.

**Timed waits.** Propose monotonic elapsed time for milliseconds and a wall-clock
deadline rechecked against the supplied Instant. Review negative and overflowing
durations, immediate return at zero or past instants, clock jumps and scheduler
lateness. Wakeup only permits rechecking. After any wait verify current owner,
generation, shutdown, authority and applicable predicate before resuming work.
A concurrent stop invalidates the wait and wakes the caller for bounded cleanup.
Only the owner may commit one outcome for that pause. A stale timer cannot resume
a later pause. Never treat interruption as successful expiry.

**Suspension and admission (DR-6.02).** Both timed overloads preserve the
original method execution. True retains the logical concurrency slot. False releases
it during suspension and requires reacquisition before continuation. Event pauses
default to false. Wakeup alone cannot admit work. After reacquisition, check closure,
authority and the functional condition. Coordinate cancellation with acquisition so a
late grant cannot leak a slot. Retaining a slot never permits holding a shared lock.
Keep supervision and notification able to run independently of occupied slots.

**Plant events (DR-6.03).** Within one ProcessingPlant, signal every currently
registered waiter for the exact event Topic, across components. Compare the complete
ordered qualifier/value path under existing Topic identity rules. No masks, prefixes,
cross-plant delivery, persistence or queue for later waiters. Repeated signals may
coalesce. The owner rechecks the functional condition after waking. Termination
cancels outstanding waits including any pending reacquisition.

One possible coordination protocol is to enrol provisionally before the decisive
condition check. Link the waiter to the plant event under a short guard and release
the guard. Check the owner predicate again before sleeping. If already satisfied,
withdraw the waiter without suspending. Otherwise publish the pause and transfer
the slot according to the mode. A concurrent signal marks every already enrolled
waiter under the same guard before notification outside it. Each waiter's own
wake flag covers the check-to-park gap and expires on withdrawal. A signal with
no waiter leaves nothing behind. Never sleep or invoke external code under the
guard. Reacquire the slot before continuing, recheck the predicate and re-enrol
if still false. Resolve stop, signal and timeout once per wait generation.
A functional condition may outlive a signal. The signal itself cannot.

### Watchdog and heartbeat

After successful startup run assessOperationalState immediately then fixed delay
after completion. Propose invalidating prior assessment generation before any stop
or interval reschedule. Never overlap a stuck call with another. On exception or
missed budget inhibit new work, record safe assessment failure and attempt FAILED
or policy-defined DEGRADED. Recovery requires fresh evidence and separate permission.

For §8.2 hooks use protected start/stop and common processHeartbeatRequest and
processHeartbeatResponse. Key each protected record directly by the owner-supplied heartbeat Topic.
Choose distinct qualified paths for independent registrations. Versions alone cannot distinguish them.
Propose immediate first issue, monotonic deadlines, Instant reporting.
Generate a fresh challenge per cycle, commit pending state and issue time together,
dispatch outside the lock. Authorise both directions in trusted context. A responder
generates its answer from the request without the initiator's registry. Recheck
registration generation, challenge and pending status after external validation.
Propose a single commit before deadline for validity, expiry at equality or later.
Ignore unrelated, duplicate or obsolete replies. Correlated wrong answers complete
INVALID. Dispatch uncertainty cannot establish validity. Preserve last valid instant.
Wait at least minWaitForNext from assessment. Cancel and invalidate before removal,
including activity end and termination. Restart gets a distinct generation.

## 3C · Capture and calculation

Use §9.1–2 exact native shapes including MechaneSoftwareComponentMetricsSet,
IngresActivityMetricSet, EgressActivityMetricSet, ExternalAccessMetricSet and
ProcessingMetricSet. Keep ingress and egress distinct. Capture known outcome and
Instant at observation, elapsed Duration from monotonic time, safe logical endpoints
or operation Topic and nullable byte sizes. Freeze before append. No payload inspection,
serialization for sizing or disabled observation allocation. Transport owns queue timing.

Candidate for measurement: a stable fixed ring per category, short producer-only
serialization for sequence assignment and publication, AtomicLong sequence, atomic
slot handoff to one asynchronous consumer. Replace oldest unclaimed entry on wrap.
Consumer must claim in sequence with an identity-checked atomic removal and advance
over proven evictions only. Never clear a newer publication. Count overwritten
unclaimed entries once, track acquired batches separately and cap outstanding work.
No reporter-held producer gate. Test stalled producers, wrap, memory visibility,
sequence exhaustion and drain races before selection. A map size check plus insert
cannot enforce capacity. LongAdder may estimate loss during activity. Reconcile
exact counts at quiescence. No buffer swapping behind producers.

Broker drives calculateMetrics() including subtype contributions exactly once per
acquired batch. mapMetricToCommonRepresentation() yields detached deeply immutable
`Map<Topic, Map<String, String>>` of calculated statistics with collision-checked
versioned keys. Reject key collisions under actual Topic equality. Carry reference,
category, scope, bounds, revision, coverage and loss alongside. Propose counts by
outcome, known count/sum/min/max and derived mean for bytes and elapsed milliseconds.
Exclude nulls from denominators and flag arithmetic overflow. No inferred quantiles.

Propose centrally configured half-open UTC minutes by observation time, 10 s sealing
delay, separate lifetime totals and provisional snapshots. Never reopen sealed windows.
Count late samples once in lifetime with a late indicator and separate correction
notice. Quarantine implausible future timestamps under a reviewed skew bound.
For unknown loss placement qualify all potentially affected windows. Retry the same
immutable snapshot ID (instance, metric, scope, bounds and revision), with receiver
deduplication required for duplicate suppression. Bound pending snapshots by count
and age, expose exhaustion and release after explicit loss accounting. Stop capture,
settle writers, drain, calculate partial final interval, attempt bounded forwarding
and release. Report incomplete coverage on timeout. No durability on abrupt loss.

## Remaining engineering decisions

Rows refer to the registered Architecture decisions. Only implementation choices remain open in this table. Test prefixes refer to the [Calliope](../testing/plans/calliope-test-plan.v000.005.md)
and [Mechane](../testing/plans/mechane-test-plan.v000.001.md) plans.

| DR / gate | Choice and consequence | Witness |
| --- | --- | --- |
| 1 / 2B | Consider mechane/mechane-foundation and harmonia.mechane.foundation with provided lifecycle API versus composition-only injection APIs. Verify effective scopes against the revised guardrail. | AC-10 |
| 2 / 2B | Prefer getSubComponents over getChildren. Reject early reads by safe illegal-state exception versus explicit unavailable result. Confirm registration sequence authority across live re-registration and replacement before 3A. | SC, REG |
| 3 / 2B | Choose reservation mechanics preserving old reads and publication timeout without a shared lock across waits. Review assignable reads, typed rejection, reentrancy and safe exceptions. | SC, LIFE |
| 3 / 3A | Versioned nested schema versus explicit typed segment readers. Decide who signs desired revisions, order, authority expiry in flight and owner confirmation. Live resizing requires bounded migration, so prefer startup-only. | CFG |
| 4 / 2B–3A | Dependent concrete roots with explicit destruction versus normal-scoped producer facades over interfaces. Inherited final Element methods impede class proxies. Keep one inherited callback pair. Compare safe unchecked start failure and external journal for failed destruction. Choose explicit contextual factory inputs versus prebound child-specific injection. Prove no eager cycles or hidden second instance. | SC-30/31, LIFE, PLANT |
| 4 / 3A | Plant-scoped context contracts in Foundation versus reusable data in Calliope with binding in composition. Choose validated deployment inputs versus a preliminary file section as single namespace source. Prefer Dricats-style WildFly Bootable JAR from WAR, Galleon ee-core-profile-server, cdi and logging. Assess managed concurrency, Elytron/OAuth and persistence layers on need. Historical war plugin 3.4.0 and jar plugin 12.0.0.Final require compatibility review. | PLANT |
| 5 / 3A | Compare short membership transaction with immutable index snapshot replacement under load. Explicit version aggregation only as secondary view. Review restricted register/withdraw/read, MetricsBroker attach/drain, ConfigurationServer reconcile, PolicyDecisionPoint decide, AuditForwarder capture, LogForwarder forward and ExecutionResourceProvider submit/schedule ports versus existing service adapters. Concrete request, outcome, checked error and lifetime signatures open. | REG, BIND |
| 6 / 3B | Review managed quotas versus isolated critical pools, cancellation deadline and escalation owner. Progress reporting remains optional. Choose first issue timing, clock and deadline equality, authenticated correlation, snapshot visibility, stop races and live interval reset versus restart. Define reason codes and assessment failure policy. | EXEC, WATCH, HEART |
| 6.01 / 3B | Confirm two-entry encoding, lifecycle errors and safe observation fields. Keep owner and execution identity separate. | ACT-0001–0002 |
| 6.02 / 3B | Verify slot accounting, cancellation races, timer boundaries and managed context support. | ACT-0003–0006, ACT-0010 |
| 6.03 / 3B | Choose predicate binding, waiter registration guard and cancellation cleanup under plant broadcast semantics. | ACT-0007–0009, ACT-0011 |
| 7 / 3C | Compare ring with bounded ordered queue under measured contention. Set loss and overhead budgets before adoption. Keep metrics capture independent of state locks. | MET |
| 8 / 3C | Review units and statistics, window/delay/skew bounds, late exclusion versus correction, immutable IDs, retry limits and shutdown retention versus explicit drop. | STAT |
| 9 / later | Mesh Core shared model, Endpoint served by Mechane-Cluster, Bridge with JGroups relays and same-JVM HTTP for Python. Prefer three redundant relays and native Java membership. Compare routing, replica selection, replay, recovery and storage only with actual recipient evidence. Camel REST/HTTP starts provisionally with Undertow multi-listener. Defer Artemis broker location, JMS/SJMS adapter and cross-layer measurement mapping. Keep Petasos API isolated. | MC, MESH |
| 9 / software | Separate incremental evidence from integrated release. I1 is accepted with qualifications. Preserve predecessor, Kleio and Paradeigma gates. Defer Pylai and DigitalTwin specifics, infrastructure experiments and export platform. | AC-1–3,11 and System gate |
