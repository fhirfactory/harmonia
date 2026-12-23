<!-- Copyright (c) 2026 Mark Hunter. SPDX-License-Identifier: GPL-3.0-or-later -->

# BL-0016 · Increment 2 engineering Design Note

Revision 000.001 · Proposed for Solution Architect review · software-0.0.4/001

[Issued decisions and signatures](../design/evidence/software-0.0.4/001/before/ai-agent-tasks/unresolved-bl-0016-increment-2-design.md) ·
[Backlog 000.002](../backlog/BacklogItem-0016-Mechane-Foundation.v000.002.md) ·
[Reconciliation](../design/evidence/1.1.49/001/after/increment-2-reconciliation.md) ·
[Outcome tests](../testing/plans/calliope-test-plan.v000.001.md) ·
[Draft assignment](../design/evidence/software-0.0.4/001/after/proposed-junie-increment-2.md)

The assignment supplies engineering decisions. The proposals below fill in execution details for review.
[Architecture review](../design/review/1.1.49/hcrl-1.1.49-001.pending.md) governs changes to the
[accepted component contract](../continuum/application/application-component/466ad8f75a954c0581b5bba090443849.md#mechane-foundation).
No implementation authority follows. Work in order 2A → 2B → 2C in Calliope-Models, outside
`model.core` and `cim.archimate`. Keep the JDK utility independent of the component model.
No Mechane, service, persistence, runtime container or provider dependency in production.
Only the proposed Jakarta annotation exception is in review.

## 2A · ProtectedResource

One wrapper owns one current T, one private final non-fair ReentrantLock and one final Duration.
Construct with T alone for 1,000 ms or with T and a default Duration. No fairness option, lock accessor,
read/write interface split or unlocked value accessor. Each row is public and has two signatures.
Both throw checked ProtectedResourceTimeoutException and InterruptedException independently.

| Default | Explicit override proposed | Effect under exclusive access |
| --- | --- | --- |
| `<R> R read(Function<T, R> operation)` | `<R> R read(Function<T, R> operation, Duration timeout)` | Invoke once on current value and return safe result. |
| `void update(Consumer<T> operation)` | `void update(Consumer<T> operation, Duration timeout)` | Invoke once for an in-place compound change. |
| `void replace(T replacement)` | `void replace(T replacement, Duration timeout)` | Install complete replacement, relinquishing old value. |
| `T getAndReplace(T replacement)` | `T getAndReplace(T replacement, Duration timeout)` | Capture old value and install new value in one critical section. Return old after release. |

Validate before acquisition. Reject negative durations even below one millisecond. Propose rejecting null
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
outside the lock. Same-object or overlapping replacement cannot transfer exclusive ownership. Propose
rejecting identical references on exchange and documenting disjointness as a precondition. The wrapper
never changes identity.

## 2B · Values

Use exactly UNKNOWN, INITIALISING, OPERATIONAL, DEGRADED, FAILED, STOPPING, STOPPED in
OperationalStatusEnum. The proposed public record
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

## 2C · Realised components

`public abstract class SoftwareComponent extends ApplicationComponent` is non-generic and reserved for
significant realised components. Preserve native constructors' semantics, digest, identifiers, aspects,
validation, traversal and final Element methods. Keep inherited model children() distinct from runtime
getChildren(). Do not add runtime links to the native model graph or infer a runtime UUID from a digest.

### Identity and retained specifications

At construction create a fresh final UUID and two private final ProtectedResource wrappers.
Start state at UNKNOWN. Propose a private uninstalled configuration sentinel of the base type behind
an access guard. Never return it as a default. No overridable calls during construction.
At initialisation obtain the case-sensitive solution namespace from an explicit, validated source
(open below). Build the existing SoftwareComponentInstanceReference(solutionName, concept, id) once.
Reject missing or malformed identity inputs. Publish the established attributes together before the
specialised hook. Expose getConcept() from the reference, plus proposed getInstanceReference() and
getRole(). Reject access before establishment. Keep historical identity readable after termination.
Each restart, replica and replacement has a new UUID. Never import or persist an ID for restart continuity.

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
during initialisation. Reserve terminal writes to common code. No lock held by a hook may be needed by
a thread the hook waits for.

### Lifecycle traces

**Start.** Jakarta `@PostConstruct public void initialise()` admits a single start.
Publish INITIALISING, establish retained attributes, install validated configuration, then register
any supplied parent before `protected abstract String additionalInitialisation()`. Null alone indicates
success. Then call `protected void finaliseInitialisation()` once. Its default establishes OPERATIONAL.
A specialisation can leave INITIALISING for later assessment. No watchdog here.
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

`public SoftwareComponent getParent()` returns null at a root. `public Set<SoftwareComponent> getChildren()`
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
or composition in the base. CDI parent delivery before child initialisation remains deferred. Real CDI
tests can establish root lifecycle and injection only. Propose child-first shutdown by the owner. If a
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
2. Keep admission through application and publication. The hook sees a complete immutable proposal.
   Readers continue to see the previous snapshot. Null alone authorises complete replacement under
   the existing configuration wrapper. A returned error or exception leaves the old reference installed.
3. If application changed behaviour and then failed, the specialisation restores or preserves effective
   behaviour or signals operational failure. If publication fails after the hook succeeded, the old
   snapshot remains installed. Block further work and report FAILED or unresolved state publication
   until the discrepancy is addressed. Never replay the hook blindly or claim generic rollback.

### Open decisions before dependent work

| Question | Proposed treatment and affected observation |
| --- | --- |
| How is solutionName supplied without a new service or superclass callback? | Explicit construction input from the concrete component, validated through the reference. Confirm CDI construction and getter names before SC-02–04. |
| What is the common update surface and failure contract? | Review protected entry above, type mismatch, safe error result versus propagated exception, assignable reads and closure admission point for SC-07 and SC-23–28. |
| How does a failed CDI start or lost state publication reach the owner? | Review safe unchecked startup failure after recording FAILED, destruction reporting independent of container exception handling, and handling when admission itself times out. A timed-out caller cannot assume shutdown. SC-09–16 and SC-30 need these exceptional paths settled. |
| How is explicit association supplied and parent-first shutdown handled? | Review assembly and shutdown rules above for SC-17–22. Defer CDI association delivery. Do not require normal-scope proxying of inherited final methods. |
| Which optional utility conventions apply? | Confirm proposed timeout argument order, null, overflow and exchange alias handling during API review. No change to the eight required operations. |

## Downstream inputs only

A ProcessingPlant hosts itself and each actor has one lifetime host independent of its immediate parent.
Keep the containment tree separate from operational indexes. The illustrative
`ConcurrentHashMap<ConceptTopic, List<InstanceTopic>>` expresses semantic roles only.
Use atomic membership updates and immutable snapshots. Preserve exact instance references and decide
version-sensitive Concept grouping before choosing keys. Index state, configuration, metrics and other
resources by instance. Plant and component reference the same protected objects. Sharing conveys no
write authority. Defer registration, removal choreography, metrics, configuration files and segments,
shared agents, watchdog assessment and Kybernetes incarnation mapping.

Keep plant and component publication Topics and subscription TopicMasks independent. Shared transport
must preserve individual availability, eligibility, attribution and delivery accountability.
[MC-01 through MC-06](../testing/plans/calliope-test-plan.v000.001.md#downstream) await Mechane plans.
Routing, acknowledgement, retry, recovery and delivery policy remain open.
