<!-- Copyright (c) 2026 Mark Hunter. SPDX-License-Identifier: GPL-3.0-or-later -->

# Logging Implementation Test Plan

- Revision · **000.007**
- Schedule · [DR-10](../../design/register/software-0.0.2/hcrl-software-0.0.2-001.complete.md#dr-10) updates 000.006 at `623eeee9b3f8e04c5d8e848352b60a575f9a1676`. See the [Paradeigma gate](system-test-plan.md#integrated-paradeigma-gate) and original [software-0.0.1 obligation](../../design/register/software-0.0.1/hcrl-software-0.0.1-001.complete.md).
- Earlier source · [Exact reviewed revision 000.005 source][prior-plan]
- Parent · [Harmonia System Test Plan][system]
- Initial applicability · [BL-0012 revision 000.006][backlog], [software-0.0.1/001][review]
- Originating review basis · Architecture 1.1.40
- Subsequently accepted Logging authority · [Architecture 1.1.41, completed HCRL 1.1.41/001][accepted-logging]
- Original standing · Maintained verification specification updated under [Software HCRL DR-8][scope-review].
- Conventions · [Test Identification Convention][ids] · [Themis Test Plan][themis-plan]

## Authority and test levels

The expected outcomes derive from [BL-0012][backlog], [Draft 000.009][logging],
the accepted [Logging disposition][rad-logging] and [Foundational Logging
DesignNote][foundational], the [shared PostgreSQL allocation][ha], the
[Kybernetes design input][kybernetes], the [Themis Foundation
acceptance][themis], and the [architectural axioms][axioms] and [repository invariants][invariants]. Apply the [Implementation Guide][guide] to adverse
paths, defensive programming and newcomer-readable execution instructions.
Case selection follows failure consequences and observable obligations under
the guide’s 95/5 philosophy.

Unit tests verify an individual operation or object. Component tests verify
one Logging responsibility through its public or supported seam with
controlled collaborators. Under the parent plan, component tests that
exercise cooperating objects or dependencies count as Integration at that
boundary. Live Integration tests verify actual subsystem boundaries with
the deployed dependencies identified below. A System Test exercises a
complete Harmonia operation through its applicable ingress and egress and
observes Logging within that operation. A standalone application-to-Grafana
test is live Integration. Grafana checks use its supported operator and
data-source paths and assert the governed result.

## Environments, infrastructure and fault controls

Provision only the environments required by each case. These labels identify
test configurations and do not prescribe product topology or classes.

| Environment | Required infrastructure and responsibility |
| --- | --- |
| Unit | Local runner. Use synthetic event IDs, distinct origins, fixed instants and known policy inputs. Exercise validation and outcome semantics without a network. |
| Component | Representative framework and real component under test, captured console, controlled collaborators at its boundaries. An ACK gate can release, omit or replay an acceptance response independently of a transport indication. A programmable write collaborator can hold completion, return confirmed rollback or leave an outcome indeterminate. A policy collaborator returns explicit permit, deny or unavailable outcomes with a separate positive control. These collaborators establish response handling and ordering only. |
| JGroups | Supported Linux/container launch with at least two independently controllable Log-Central processes and representative application JVMs. Use real participants on both secured domains, distinct test identities and credentials, controlled connectivity, and membership observation. For transport-only cases use an identified controlled downstream sink where needed. Observe node identity, application acceptance and connection state independently. |
| Persistence | JGroups environment plus two actual PostgreSQL instances configured as the supported Harmonia-core HA pair, one separately governed Logging store, distinct non-Logging test namespaces and a fresh authoritative read witness. Record replication mode, both node roles and the actual failover path. Observe JDBC batch/transaction phases using bounded test instrumentation and independent database state. A fault gate must establish whether it interrupted before commit, after confirmed rollback, or while the commit result was in flight. |
| Governed retrieval | Persistence environment plus the live Logging Retrieval API, Grafana and implemented Themis authority and enforcement, with the supported identity provider where required. Use distinct producer, writer, operator and out-of-scope identities, scoped operator data, and the same API-mediated path as the operator. Provision positive authorisation and known denials. Test affected service boundaries using real Themis under this environment. Record the policy/context source and currency, and establish loss of required authority separately from temporary Central unreachability where local authority remains valid. |
| System | Exact integrated Harmonia candidate and applicable real ingress, processing, egress and operational dependencies. Use the governed retrieval environment for logging observations. Use Paradeigma where its supported interfaces can drive the applicable scenario. Full Kybernetes supervision and Kleio capture require their real implementations and owning increments. |

A test-controlled delay, process stop, network interruption or database
failover against a real dependency is a controlled fault in live Integration.
A stand-in that decides what the dependency would have returned supplies
fixture evidence only. Use isolated containers or equivalent supported
test deployment, independent process and network controls, and synthetic
credentials and data. Keep fixtures out of deployment packaging. Mark any
dependency substituted in an execution even when its other boundaries
were live.

For read cases, preload by emitting known LogEvents through both application
paths. Use at least two origins and events before, at, within, at the end
of and after the supported query interval. Use a second authorised scope,
an out-of-scope record and a nonexistent result. Record the supported time
source, precision, zone conversion and interval inclusivity before executing.
Use safe correlation identifiers and an independent store witness to
distinguish duplicate copies from distinct events. Inspect only synthetic
or redacted evidence. The independent witness uses a dedicated authorised
test identity and stays outside Grafana's retrieval path.

### Shutdown and persistence fault evidence

Use the supported orderly shutdown path and the candidate’s configured
grace interval. Establish outstanding synchronous calls before issuing
shutdown. Observe the lifecycle transition, configured expiry, valid ACK
receipt or its absence, and the caller-visible result. Use separately
correlated controls for transport ACK and application acceptance. Bound the
observer independently of the application grace. Observe the outcome
before harness cleanup. For forced process termination, record the last
established call, receipt and persistence observations and the process
termination. Unobserved completion or delivery remains unconfirmed.

Use the real PostgreSQL HA pair for recoverable write impairment,
failover, total unavailability and recovery. For permanent-loss logic
use an isolated, test-controlled recovery scenario with a positively
established acceptance ACK and independent witnesses for the write attempt
and recoverable copies. Vary whether a copy remains or the commit outcome
is unknown. Inspect the actual result, PHI-safe diagnostic output and
qualified operational evidence emitted by the candidate. The fixture
establishes behaviour under its controlled facts. It cannot establish
that an actual PostgreSQL pair was unrecoverable. A missing row, retry
exhaustion or temporary outage alone supplies insufficient loss evidence.

### Separate source, ingestion and retrieval evidence

Use only synthetic clinical information, diagnostic inputs and records.
Before execution, identify the applicable permitted fields, value
representations and predefined classifications for the tested paths. At a
supported observation point, inspect the actual candidate event as produced
by application integration, upstream of Local-Logger, satellite and Central
safeguards. For rejected construction, observe that no unsafe event was
constructed or handed off. Correlate the positive control to console output,
decoded transport, committed rows and authorised retrieval. Use structural
assertions about fields and values alongside synthetic marker checks. An
empty downstream result alone cannot establish safe construction.

Challenge Local-Logger, Log-Satellite and Log-Central independently using
isolated controlled inputs after the source check. Record where each input
was introduced, the observed admission result and the output at the
relevant downstream boundaries. A downstream rejection supplies evidence
for that boundary only.

Define distinct stand-in PHI
markers and safe correlation values before each test. Include structured fields
and rendered unstructured text, exception chains, and diagnostic metadata.
Capture the actual output at the boundaries under test. Inspect decrypted
event representations through authorised test observation points on JGroups;
wire encryption alone cannot demonstrate payload exclusion. Inspect buffer
admission, the Central acceptance result, independently queried committed
records and console output. Do not place raw contaminated inputs in retained
operational evidence. Record probe placement and safe marker assertions.

For retrieval-specific tests, present a synthetic contaminated candidate or
force a validation failure *after* ingestion, through isolated test setup.
Use a disposable Logging store under a separate test-only fixture identity
to seed candidate records for live tests. Use a component collaborator to
establish validation failure deterministically before reproducing it through
the live API and Grafana path. The fixture is separate from production
admission and cannot be deployed with it. Prove that the API received the
contaminated candidate, or reached the failing validation step, before
claiming disclosure enforcement. Inspect API result and error bodies,
available data-source responses, rendered output and diagnostic emissions
under the asserted operator context. A missing record or a marker removed
earlier at ingestion cannot establish retrieval enforcement. Capture clean
positive controls for both checks, including the accepted event, actual
commit and scoped API release as applicable.

## Execution and evidence protocol

1. Pin candidate source and test revision. Record JDK, build and test tooling,
   OS, dependency and image versions, topology, policy/configuration
   fingerprints, clocks, supported limits and commands. Establish a working
   positive control before each fault family and verify that the intended fault
   occurred at its specified boundary.
2. Use explicit barriers and bounded test observers. Observe the pending call
   at a known stage, then restore the required condition and verify progress.
   The observer deadline must not release, cancel or convert the production
   call. Tests of the supported orderly shutdown lifecycle observe the
   configured grace independently of the test deadline. In all shutdown
   tests, clean up the disposable process only after capturing the final
   observed state.
3. For each case, correlate applicable observations for transport delivery,
   application receipt and responsibility, transaction outcome, authorised API
   release and Grafana presentation. Use an authoritative read for committed rows and record row
   content and counts for replay. A JDBC update count, member presence, a
   database connection or an HTTP status alone supplies no evidence of the
   later effect. For unknown commit, preserve the original uncertainty and
   record independent reconciliation and any subsequent attempt separately.
   Preserve acceptance, pending work, commit, rollback, uncertainty and
   confirmed permanent loss at their actual event or attempt scope. Record
   observed loss evidence separately from availability and recovery signals.
4. Report PASS when the specified effects, absences and failure disposition
   are observed. Report FAIL for a contradicted outcome, unintended side
   effect or unauthorised disclosure. Use UNRESOLVED if the harness cannot
   establish the fault or required effect. Distinguish TIMEOUT and STALLED
   under AGENTS.md §5.1. Bound runs and capture the last meaningful progress,
   evidence and termination action when investigation is needed. Record what
   failed, what remained functional, what recovered and what remains uncertain.
5. Retain one result per case and per executed vector with the plan revision,
   executable locator, exact candidate, command, environment, fault proof,
   expected and observed outcomes, and useful redacted evidence. Use the
   [Software Development Praxis][praxis] for candidate-specific Test Reports,
   applicable solution-wide regression, integration and conformance.
   Reconcile each acceptance criterion and refer missing required evidence
   to the Solution Architect. Execution status is recorded in the HCRL
   evidence, outside this maintained plan.

## Test cases

Each row specifies the action, observable PASS condition and minimum evidence.
An observed contradiction is FAIL under the protocol above. Where listed,
the numbered conditions are permanent vector bindings to the case ID
(for example, `LOGGING-SYNC-0002.03`). Execute each one independently.
Unnumbered multi-step procedures form a single scenario. Scenario families
may add new bindings under unused numbers in a later plan revision.

### Application delivery, acceptance and clustered operation

| Case | Level and environment | Procedure and PASS conditions | Minimum evidence |
| --- | --- | --- | --- |
| LOGGING-APP-0001 | Live Integration · JGroups | Emit through a deployed representative application. Vectors .01 TRACE, .02 DEBUG, .03 INFO, .04 WARN, .05 ERROR. Each reaches only its assigned domain, produces ordinary console output and correlates with the originating event. | App call, console marker, receiver/domain and safe event correlation. |
| LOGGING-ACK-0001 | Unit · Unit | Validate an ACK against the pending operation. Vectors .01 correct ACK, .02 different event, .03 wrong domain, .04 untrusted provenance. Only .01 establishes correlated acceptance. | Input identities and outcome for each vector. |
| LOGGING-SYNC-0001 | Component · Component | Hold acceptance independently of transport and console. Vectors .01 transport indication alone, .02 console alone, .03 arbitrary transport timeout, .04 unrelated ACK, .05 invalid ACK. WARN/ERROR caller remains pending throughout the bounded observation, then returns after its own valid ACK with no downgrade or fallback. | Barrier, pending call, withheld/invalid condition and release timeline. |
| LOGGING-SYNC-0002 | Live Integration · JGroups | Vectors .01 missing receiver, .02 delayed application ACK, .03 lost ACK after central admission. Show caller pending and no premature completion. Restore an eligible receiver or release the ACK; an unconfirmed event can be retransmitted and only corresponding valid acceptance releases the call. | Separate transport, admission, retry and call-stop observations. |
| LOGGING-ASYNC-0001 | Component · Component | Gate delivery for TRACE/DEBUG/INFO. Observe return at bounded admission, retained work until matching ACK, then capacity release. Fill the local buffer and show producer backpressure until capacity returns, with accepted IDs accounted for. | Call and buffer observations at each barrier. |
| LOGGING-ASYNC-0002 | Live Integration · Persistence | Hold storage progress under sustained asynchronous load until receiver and satellite limits apply. Then restore writes. Capacity stays bounded, new unsupported admission does not receive an ACK, producers recover with accounted work. Exercise concurrent WARN/ERROR and demonstrate progress under contention while their required dependencies and capacity remain usable. | Load profile, bounded occupancy, call and ACK timelines and committed rows after recovery. |
| LOGGING-CENTRAL-0001 | Live Integration · Persistence | Pause commit after bounded admission, observe valid ACK and a fresh read without the uncommitted row, then release commit. Verify the receiver assumed responsibility before ACK and the same event appears after confirmed commit. | Admission, correlated ACK, transaction phase and before/after reads. |
| LOGGING-CENTRAL-0002 | Live Integration · JGroups | Suppress ACK after acceptance, stop the selected receiver, retransmit to a surviving eligible member, and rejoin the first member. An accepted duplicate preserves event integrity, produces attributable evidence and completes only the correlated wait. Record what remains uncertain or volatile at member loss. | Receiver identities, safe event content/correlation, duplicate observations and rejoin. |
| LOGGING-CENTRAL-0003 | Live Integration · Persistence | Vectors .01 receiver JVM loss after ACK and before commit, .02 application JVM loss with local unaccepted work, .03 receiver restart after a confirmed commit. Observe the actual loss window and qualified outcomes. Volatile work carries no durability claim. Independently observe the continued committed result in .03 and fresh end-to-end operation after restart. | Pre-fault milestones, process-stop proof, reconciled event ledger and restored read/write evidence. |
| LOGGING-SHUTDOWN-0001 | Live Integration · JGroups with independent console observation, Persistence for .09 | Start with real outstanding WARN and ERROR calls and control application ACK delivery separately from transport and console. Vectors .01 valid correlated ACK during orderly grace, .02 expiry without an ACK, .03 transport ACK and ordinary console output without application ACK before expiry, .04 interrupted caller during orderly shutdown with ACK withheld through expiry, .05 interrupted caller during ordinary operation, .06 forced process termination while acceptance is unconfirmed, .07 essential shutdown diagnostics while the distributed path is unavailable, .08 late correlated ACK after an explicit expiry result, .09 ACK withheld after observed Central acceptance, with commit gated until after expiry. Check that .01 succeeds, .02 and .03 terminate explicitly unconfirmed, and .04 remains pending during grace and terminates explicitly unconfirmed at expiry. For .05 observe the call pending past the configured interval, then establish the result with a valid ACK. For .06 preserve the actual termination, last known receipt and persistence evidence, and any unknown completion. For .07 observe PHI-safe source-local console diagnostics despite the failure. In .08, the recorded call result remains unconfirmed. In .09, verify an unconfirmed caller result alongside continuing Central responsibility. Release the commit gate and independently observe persistence in PostgreSQL. Demonstrate configurability by rerunning .02 with a second supported grace interval; record both expiry bounds. | Shutdown trigger, configured intervals, fault and ACK timing, caller-visible outcomes, process evidence and safe console output. |
| LOGGING-RESILIENCE-0001 | Live Integration · Persistence | Under concurrent bounded load, vary membership, block an ordinary caller and interrupt or shut down a process using supported lifecycle actions. Required release, receipt, recovery and diagnostics can make progress when their dependencies are available. Record call disposition without claiming acceptance on cancellation or shutdown. | Progress timeline, controlled load and blocked-call evidence, thread/process observations if progress stops. |

### PostgreSQL batching and recovery

| Case | Level and environment | Procedure and PASS conditions | Minimum evidence |
| --- | --- | --- | --- |
| LOGGING-STORE-0001 | Component · Component | Vectors .01 successful statement/batch progress before commit, .02 confirmed rollback, .03 disconnected with indeterminate commit, .04 confirmed commit. The write boundary classifies all four truthfully and accounts for admitted work. | Controlled outcomes, pending state and attribution by attempt. |
| LOGGING-STORE-0002 | Live Integration · Persistence | Emit distinguishable records through both domains across overlapping JDBC batches. Hold one transaction before commit while another progresses where supported. Observe batched prepared writes, explicit transaction boundaries and isolation of uncommitted rows. Check committed content by event and origin. | JDBC phase witness, independent reads and per-attempt ledger. |
| LOGGING-STORE-0003 | Live Integration · Persistence | Establish a committed control. Interrupt a later batch after partial statement execution and drive confirmed rollback. A fresh read shows no effects from the rolled-back transaction. Restore and replay eligible work with attributable outcomes. | Batch progress, rollback proof, reads and replay outcome. |
| LOGGING-STORE-0004 | Live Integration · Persistence | Conceal the commit result from the real writer using controlled connection loss. Vectors .01 database committed, .02 transaction did not commit. Establish each actual result via an independent authoritative read and fault witness. The writer preserves uncertainty until reconciled and neither branch reports confirmed loss while the outcome remains unknown. Only safe same-event replay may proceed and duplicates retain integrity. | Fault timing, writer outcome, independent truth and separate retry/commit records. |
| LOGGING-STORE-0005 | Live Integration · Persistence | Stop one actual HA member during writes. Exercise supported failover to authoritative capacity, verify previous committed records under the agreed HA contract and reconcile outstanding batches while Log-Central retains responsibility. Demonstrate new commits and readback, with impairment and surviving capacity recorded. | Replication/topology evidence, failover proof and pre/post authoritative reads. |
| LOGGING-STORE-0006 | Live Integration · Governed retrieval | Isolate both database instances under load. Observe loss of writes, pending work, bounded pressure and distinct unavailable retrieval. Observe retained responsibility while recovery remains feasible and pressure up to the originating producers at capacity. Restore supported HA operation and show outstanding-work recovery, fresh commits and authorised reads while Mneme/Mnemosyne remain absent. Record concurrent Themis availability and attribute failed operations to the observed dependency. Report actual losses and uncertain attempts. | Both node failures, pressure and diagnostic evidence, restoration milestones, committed rows and Grafana output. |
| LOGGING-STORE-0007 | Component with controlled storage and recovery witnesses · Component | Establish real application acceptance at the exercised Log-Central boundary, then induce .01 confirmed rollback with a recoverable copy, .02 known non-commit and positively witnessed unrecoverable loss of the accepted event, .03 unavailable volatile copy with indeterminate commit, .04 uncertain attempt followed by safe duplicate-tolerant replay, .05 confirmed loss with the normal diagnostic channel impaired and another PHI-safe channel available. In .01 retain pending responsibility and recover the event. In .02 and .05 observe explicit PHI-safe loss reporting and qualified operational evidence with the affected scope and its supported basis. In .03 preserve uncertainty without confirming loss or commit. In .04 verify the same event identity and separate original attempt and replay results. An ACK cannot stand in for any persistence outcome. | Correlated acceptance, fault and controlled recovery witnesses, state and outcome observations, captured PHI-safe diagnostics and qualified evidence. Label every result as fixture-limited. |

### Governed access, transport security and viewing

| Case | Level and environment | Procedure and PASS conditions | Minimum evidence |
| --- | --- | --- | --- |
| LOGGING-AUTH-0001 | Live Integration · Governed retrieval | Exercise service admission and applicable ACK authorisation under real Themis. Vectors .01 authorised service, .02 policy denial, .03 missing or invalid context, .04 required authority unavailable, .05 restored valid authority. Only authorised operations have governed effects. Negative cases yield no accepted event or accepted ACK. | Policy/context provenance, correlated receipt and store evidence. |
| LOGGING-AUTH-0002 | Live Integration · Governed retrieval | Verify identities and role privileges for writer and retrieval. Vectors .01 permitted read, .02 attempted write via read path, .03 out-of-scope Logging data, .04 another foundational store, .05 supported alternate operator query surface if enabled. The allowed action works and negative cases have no out-of-scope disclosure or mutation. If no alternate surface exists, record that deployment fact. Vector .06 uses the deployed Grafana identity and configuration to verify that direct authoritative-table access is impossible. Inspect effective grants and data-source paths, and show a direct read is denied or unreachable while the same authorised query succeeds through the API. | Role/grant inspection, effective policy and independent state/read observations. |
| LOGGING-SECURITY-0001 | Live Integration · JGroups | Vectors .01 trusted/unauthorised participants on the synchronous domain, .02 equivalent probes on the asynchronous domain. Under supported native auth/encryption, valid peers exchange protected event and ACK traffic and invalid peers cannot join or participate. Verify negotiated protection and on-wire diagnostics with synthetic markers. | Redacted native configuration, membership and flow evidence for both directions. |
| LOGGING-SECURITY-0002 | Live Integration · Governed retrieval | Send synthetic sensitive markers and untrusted source metadata through ordinary and essential diagnostic inputs, including failure paths. Inspect allowed observations at console, delivery, storage and viewing. No prohibited marker or forged provenance crosses the governed boundary; legitimate safe provenance remains available. | Safe marker report, authorised path evidence and inspection scope. |
| LOGGING-VIEW-0001 | Live Integration · Governed retrieval | Vectors .01 origin-only, .02 time-only including documented edges, .03 combined origin/time, .04 authorised empty scope. Retrieve via live Grafana, observe the API release and compare results with committed store observations and the predeclared dataset. Include and exclude the correct records. | Operator context, query parameters, expected and actual IDs, PostgreSQL and Grafana evidence. |
| LOGGING-VIEW-0002 | Live Integration · Governed retrieval | Vectors .01 valid scoped operator, .02 denied operator, .03 invalid or missing context, .04 required authority unavailable, .05 store unavailable with applicable policy still established, .06 authority/store restored. The live API enforces the decision before disclosure. Observe both API and Grafana. Disclosure occurs only within live policy and intended scope. Distinguish denial, unavailable authority and unavailable storage from an authorised empty result. | Decision/source observations, actual returned content or error, no prohibited disclosure. |
| LOGGING-VIEW-0003 | Live Integration · Governed retrieval | Stop Grafana under representative application traffic. Observe continued application acceptance and PostgreSQL commit. Restore Grafana and show authorised retrieval of the events committed during the outage. | Fault and recovery timeline, ACK, commits and later view results. |

### DR-8 Echo Retrieval Role scope

Preserve the existing case and vector bindings. The new vectors below
apply to the absolute historical interval, with an inclusive start and
an exclusive end. Use distinct identities and synthetic origin and event
IDs. Observe the exact Role, adjudication and scope revision, API outcome
and committed results without exposing credentials or policy contents.
Establish a permitted positive control before testing each authority
failure. Report API and Grafana observations separately.

| Vector | Procedure and PASS conditions |
| --- | --- |
| LOGGING-VIEW-0001.05 | Request a partially overlapping historical interval. Return only the committed records within the intersection, including its start and excluding its end. |
| LOGGING-VIEW-0001.06 | Issue identical queries from two distinct authorised operators holding the same Role under the same revision. Both receive the same scoped records. |
| LOGGING-VIEW-0001.07 | Through deployed Grafana request a wider origin/time range than the Role allows. The API releases only the intersection. Compare Grafana output with committed records and observe the API release. |
| LOGGING-VIEW-0001.08 | Omit origin and time filters through a supported query path. Use the Role's origin set and absolute interval, subject to existing query and response bounds. |
| LOGGING-VIEW-0002.07 | Select an otherwise authorised Role with no retrieval scope. The API denies the query without a store read or a successful empty response. |
| LOGGING-VIEW-0002.08 | Advertise a required newer revision before the Satellite can activate it. While the existing replica is stale, the API fails closed even for a query with disjoint filters. |
| LOGGING-VIEW-0002.09 | Present an expired Passport against a previously working scope. Return the applicable authority failure with zero disclosure. |
| LOGGING-VIEW-0002.10 | Present a retained copy of a Passport after its revocation becomes known. Return the applicable authority failure with zero disclosure. |
| LOGGING-VIEW-0002.11 | Supply an invalid scope in a candidate revision. Verify rejection without partial activation. If that revision is required for currency, the retrieval path fails closed. |
| LOGGING-VIEW-0002.12 | Make the required scope-bearing revision unverifiable. Verify rejection and the applicable fail-closed response with zero disclosure. |

For LOGGING-VIEW-0001.04, use a valid permit and a verified Role scope with
disjoint requested filters. Assert a successful empty response and no store
read. A missing or invalid authority uses its established denial or
unavailable outcome, including when filters would have been disjoint.

| Case | Level and environment | Procedure and PASS conditions | Minimum evidence |
| --- | --- | --- | --- |
| LOGGING-AUTH-0003 | Component and Live Integration · Governed retrieval | Vectors .01–.06 below verify the scope contract at the Themis and Echo boundaries. | Canonical byte and digest comparisons, revision and Role attribution, verified activation and observed API result as applicable. |

| Vector | Level | Procedure and PASS conditions |
| --- | --- | --- |
| LOGGING-AUTH-0003.01 | Component | Decode and re-encode a retained scope-less revision. Verify byte-identical canonical content, unchanged digest and continued verification by existing consumers. |
| LOGGING-AUTH-0003.02 | Component | Verify a scope belongs directly to the selected root Role. Composed profiles confer no retrieval scope. Reject invalid and bootstrap attachments through the existing validation path. |
| LOGGING-AUTH-0003.03 | Component | Force a revision replacement during adjudication. A permit and its scope come from one verified revision and selected Role. A mismatched or unverified pair releases no data. |
| LOGGING-AUTH-0003.04 | Live Integration | Distribute a signed scope-bearing revision from real Themis Central to a real Satellite. Change the origin set and verify the change takes effect only after the new governed revision activates. Verify the superseded revision and stored representation are preserved. |
| LOGGING-AUTH-0003.05 | Component | Feed the Retrieval API an otherwise valid query result with an out-of-scope row. Release no rows and distinguish the disclosure validation failure from an authorised empty response. |
| LOGGING-AUTH-0003.06 | Live Integration | Change the absolute interval through the governed repository path and verify the change takes effect only after a new signed revision activates. Verify the superseded revision and stored representation are preserved. |

Retain component coverage for malformed scope values and canonical
encoding, unregistered contexts, heartbeat expiry, rejected client
identity and claim inputs, and the distinction between authority failure
and store failure. Execute the affected query and privacy vectors at the
live API boundary with Keycloak OIDC, the real Passport service and
PostgreSQL. The live Grafana cases require OAuth pass-through and TLS
ingress. Record unavailable live boundaries as UNRESOLVED.

### Zero-PHI enforcement

| Case | Level and environment | Procedure and PASS conditions | Minimum evidence |
| --- | --- | --- | --- |
| LOGGING-PRIVACY-0004 | Component and live Integration · Component then Governed retrieval | Exercise the application integration at the source observation point before any downstream sanitisation. Vectors .01 permitted structured fields and classifications, .02 an opaque technical identifier safe in context, .03 an opaque identifier whose use would disclose prohibited information, .04 arbitrary Java object or unrestricted `toString()` rendering, .05 synthetic FHIR resource serialization, .06 clinical payload fragment, .07 synthetic MRN, .08 exception message and nested causes, .09 stack-trace content, .10 unrestricted diagnostic context, parameters and metadata. Run clean and contaminated inputs across applicable severity and lifecycle paths, including bootstrap, failure, shutdown and recovery. A defined safe event or safe rejection is observed as applicable. The source output contains only the predeclared structured fields and permitted values. In the clean live control, correlate actual console, transport, commit and authorised API/Grafana output. | Permitted-field definitions, source event shape or non-construction witness with a passing clean control, and independently observed live outputs. |
| LOGGING-PRIVACY-0001 | Live Integration · Governed retrieval | Exercise real application integration across all severities with .01 structured payload fields, .02 unstructured/rendered text, .03 exception messages and nested causes, .04 diagnostic context and metadata including a synthetic MRN, .05 contaminated essential bootstrap diagnostic, .06 contaminated essential failure/recovery diagnostic, .07 legacy gated diagnostic route under its enabling configuration if present, .08 contaminated event at the Log-Central receive seam using an isolated trusted test participant, paired with a clean control. For .01–.07 inspect console, buffer admission and both actual JGroups event paths as applicable. Only validated content may enter. For .08 inspect the receiver's actual result, no acceptance for unsafe input, and no write of it. Across the live scenarios inspect independently queried committed rows and diagnostic output. No prohibited content appears at an emitted or admitted boundary, even under a privileged test identity. Report an absent legacy route by reviewing effective deployment configuration and representative output. Vector .09 introduces unsafe or unvalidated input at Log-Satellite’s admission boundary independently of source construction. Verify no unsafe buffering, forwarding or later acceptance or write. Vector .10 introduces unsafe or unvalidated input directly at the essential Local-Logger boundary during bootstrap and recovery. Verify safe console output with a positive control. | Synthetic marker map, safe positive controls, probe locations, console, buffer, decoded event observations, Central acceptance or non-admission and independent store checks. |
| LOGGING-PRIVACY-0002 | Component and live Integration · Component then Governed retrieval | Induce a failed privacy check with contaminated input. Vectors .01 application ingress sanitisation failure, .02 Log-Central ingress validation failure, .03 essential Local-Logger validation failure during adverse operation. Witness the invoked failure and inspect actual emitted representations and downstream effects. The affected path suppresses unsafe content and never falls back to raw output. For .01 verify no distributed admission or unsafe console output. For .02 verify no acceptance or persistence for the unchecked event. For .03 verify safe diagnostic independence via a separately safe positive control. Vector .04 forces Log-Satellite admission validation failure. Witness the failure and verify no buffering, forwarding, acceptance, persistence or unsafe failure diagnostic for that event. Identify fixture-only fault evidence explicitly. | Failure witness, console and relevant admission/transmission/ACK/store effects; safe control and post-fault recovery. |
| LOGGING-PRIVACY-0003 | Component and live Integration · Component then Governed retrieval | Challenge the retrieval side independently using the isolated setup above. Vectors .01 scoped authorised operator with contaminated candidate records, .02 denied operator with those records present, .03 required Themis authority unavailable with those records present, .04 permitted request with a forced disclosure-validation failure. Observe the candidate or validation witness in .01/.04 and the real no-permit reason in .02/.03. No PHI leaves the API, reaches Grafana or appears in diagnostics. The affected request releases no diagnostic records in .02/.03/.04. Verify an authorised safe positive control through the same API and browser view; preserve separately observable validation failure, denial and unavailable authority. | Candidate fixture or validator witness, real Themis decision for live cases, API response/errors, Grafana responses and rendered output, safe diagnostics. |

### Essential diagnostics, operational evidence and conformance

| Case | Level and environment | Procedure and PASS conditions | Minimum evidence |
| --- | --- | --- | --- |
| LOGGING-DIAG-0001 | Live Integration · Governed retrieval | Trigger essential diagnostics during .01 bootstrap before distributed delivery, .02 receiver loss with a blocked WARN/ERROR caller, .03 total PostgreSQL unavailability, .04 shutdown, .05 recovery, .06 absent Kybernetes processing permission. Governed safe console evidence appears directly and restoration can progress while ordinary delivery retains its contract. Use absent Kybernetes or a clearly scoped control fixture to establish lack of permission. | Lifecycle, fault and console timeline, no satellite dependency, blocked-caller and recovery observations. |
| LOGGING-HEALTH-0001 | Live Integration · Persistence | Vectors .01 one receiver down with surviving capacity, .02 local isolation while service survives elsewhere, .03 all receivers unavailable, .04 only one delivery domain functional, .05 sustained store impairment and restored writes, .06 stale or missing observation. Inspect evidence attribution, time, scope and functional status. Membership/reachability alone cannot yield whole-service success or a global control decision. | Independent topology and functional probes, qualified evidence and scope/time per observation. |
| LOGGING-BOUNDARY-0001 | Live Integration and conformance inspection · Governed retrieval | Keep Mneme/Mnemosyne unavailable and exercise both delivery domains, commit, retrieval and essential diagnostics. Inspect dependencies and deployed grants for Logging’s own store, no Audit authority, and Kybernetes ownership of permission/control. | Runtime proof of absent dependencies, end-to-end event evidence and dependency/grant inventory. |
| LOGGING-VERIFY-0001 | Component and live Integration rerun, with candidate conformance review | From maintained instructions, reproduce a representative delivery-to-view run and one fault/recovery case. Review newcomer documentation and actual candidate verification coverage, including applicable solution-wide commands and evidence. PASS requires reproducible outcomes and explicit reporting of remaining qualifications. | Exact candidate, tests and plan revision, documented commands, observed results and qualifications. |

### Integrated Harmonia System Tests

| Case | Applicability | Procedure and PASS conditions | Minimum evidence |
| --- | --- | --- | --- |
| LOGGING-SYSTEM-0001 | System · Actual governed Harmonia ingress/processing/egress path where available for the candidate. Record any unavailable dependency for disposition. | Drive a representative governed operation and correlate its supported diagnostic emission with accepted LogEvents, confirmed persistence and authorised viewing. Check the operation’s actual ingress and egress outcomes, privacy and existing authority boundaries. | Workflow/transaction observations and linked Logging effect evidence from real deployment. |
| LOGGING-SYSTEM-0002 | System · Kybernetes Control Plane, carried from `software-0.0.2` to integrated Paradeigma at `software-0.0.4` | Exercise qualified impairment and restoration observations in the real integrated halt, readiness, rejoin, clearance and processing permission path. Logging supplies evidence, and Kybernetes exercises decision authority. Follow [THEMIS-RECOV-0004][themis-recovery] where relevant. | Attributed Logging observations, operational state, permission and recovery evidence. |
| LOGGING-SYSTEM-0003 | System · Kleio Audit, `software-0.0.3` | Exercise a governed occurrence requiring Audit capture and related Logging diagnostics. Observe Kleio’s authoritative outcome and separately correlated historical LogEvents. Follow [THEMIS-AUDIT-0003][themis-audit] where relevant. | Separate durable evidence authorities and transaction progression obligations. |

## Test-to-acceptance-criterion traceability

The table maps to the exact [BL-0012 revision 000.006][backlog]. System cases
supplement the cited criteria where applicable; they carry their own execution
scope and prerequisites.

| Criterion | Primary cases | Governing evidence boundary |
| --- | --- | --- |
| AC-1 | LOGGING-APP-0001, LOGGING-PRIVACY-0004 | Structured source output, actual application, console and severity-specific receiver. |
| AC-2 | LOGGING-ACK-0001, LOGGING-SYNC-0001, LOGGING-SYNC-0002, LOGGING-SHUTDOWN-0001 | Correlated ACK governs success. Bounded orderly shutdown and explicit unconfirmed expiry. |
| AC-3 | LOGGING-ASYNC-0001, LOGGING-ASYNC-0002, LOGGING-RESILIENCE-0001 | Bounded admission, pressure and observed progress. |
| AC-4 | LOGGING-CENTRAL-0001, LOGGING-CENTRAL-0002, LOGGING-CENTRAL-0003, LOGGING-SYNC-0002 | Responsibility transfer, retransmission, replay and clustered recovery. |
| AC-5 | LOGGING-DIAG-0001, LOGGING-RESILIENCE-0001, LOGGING-SHUTDOWN-0001, LOGGING-PRIVACY-0001, LOGGING-PRIVACY-0002 | Independent, governed diagnostic emission and recovery. |
| AC-6 | LOGGING-AUTH-0001, LOGGING-AUTH-0003, LOGGING-SECURITY-0001, LOGGING-SECURITY-0002, LOGGING-ACK-0001, LOGGING-PRIVACY-0001, LOGGING-PRIVACY-0002, LOGGING-PRIVACY-0004 | Trusted context, transport protection, structured source prevention, ingestion and console PHI exclusion, denial and integrity. |
| AC-7 | LOGGING-VERIFY-0001 and applicable suite results | Reproduction, traceability, guide conformance and solution-wide verification. |
| AC-8 | LOGGING-BOUNDARY-0001, LOGGING-STORE-0006, LOGGING-SYSTEM-0001 where applicable, LOGGING-SYSTEM-0003 in its owning increment | Foundational independence and preservation of authority. |
| AC-9 | LOGGING-HEALTH-0001, LOGGING-STORE-0005, LOGGING-STORE-0006, LOGGING-STORE-0007, LOGGING-SYSTEM-0002 in its owning increment | Qualified operational evidence, confirmed-loss reporting and observed functional recovery. |
| AC-10 | LOGGING-STORE-0001, LOGGING-STORE-0002, LOGGING-STORE-0003, LOGGING-STORE-0004, LOGGING-STORE-0005, LOGGING-STORE-0006, LOGGING-STORE-0007, LOGGING-CENTRAL-0001, LOGGING-CENTRAL-0003, LOGGING-PRIVACY-0001 | Transaction phases, authoritative durable result, recoverable impairment, uncertainty and confirmed loss. |
| AC-11 | LOGGING-AUTH-0002, LOGGING-AUTH-0003, LOGGING-VIEW-0001, LOGGING-VIEW-0002, LOGGING-VIEW-0003, LOGGING-SECURITY-0002, LOGGING-PRIVACY-0003, LOGGING-SYSTEM-0001 where applicable | API enforcement and independent disclosure validation, Grafana result and isolation from the authoritative tables. |

## Adjudication and testability

- **Shutdown lifecycle.** Establish the real supported lifecycle transition
  and observable terminal outcome in LOGGING-SHUTDOWN-0001. A test timer or
  cleanup kill cannot supply the explicit unconfirmed result. Preserve
  UNRESOLVED if the required observation cannot be made.
- **Permanent-loss evidence.** LOGGING-STORE-0007 tests classification and
  reporting under controlled facts. The live HA cases establish recoverable
  behaviour. Keep the basis for confirmed loss and the limits of each
  fixture explicit. [HCRL DR-3][lifecycle-review]
- **Retrieval API trust and enforcement.** LOGGING-AUTH-0002,
  LOGGING-VIEW-0002 and LOGGING-PRIVACY-0003 require attributable operator
  context, live Themis enforcement and independent disclosure evidence at
  the Logging Retrieval API. Record how the deployed path establishes
  trusted context and proves direct database isolation. Raise any necessary
  unestablished authority, trust boundary or vocabulary through HCRL.
- **Privacy testability.** Register permitted fields and representations,
  source observations before downstream checks, independent admission
  and disclosure probes, and privacy-failure controls before running. Record UNRESOLVED if the required fault or relevant output boundary
  cannot be observed. [HCRL DR-6][privacy-review] records the MRN and legacy
  PHI-route conflicts that require governing disposition.
- **Indeterminate commit fault witness.** Prove that the writer lost the
  response and independently establish the database outcome for each vector.
  If the deployment or harness cannot place or witness the fault, retain
  UNRESOLVED for that vector and refer the missing required evidence for
  disposition. Fixture evidence augments the live transaction scenario.
- **Integrated scope and legacy allocation.** The [pending review][review]
  records the earlier accepted scope wording and deferred Kybernetes and
  Kleio test obligations. Record candidate-specific coverage and qualifications
  there before any acceptance claim.

[system]: system-test-plan.md
[themis-plan]: themis-test-plan.md
[themis-recovery]: themis-test-plan.md#themis-recov-0004
[themis-audit]: themis-test-plan.md#themis-audit-0003
[ids]: ../../governance/test-identification.md
[backlog]: ../../backlog/BacklogItem-0012-Harmonia-Logging-Initial-Implementation.v000.006.md
[review]: ../../design/review/software-0.0.1/hcrl-software-0.0.1-001.pending.md
[logging]: ../../design/offline-design/DRP-Harmonia-Logging-Architecture.Draft.000.009.md
[rad-logging]: ../../design/register/1.1.29/hcrl-1.1.29-001.complete.md#dr-5
[foundational]: ../../continuum/strategy/capability/ef724d5bd6514f2694c8303370f108cb.md#foundational-logging
[ha]: ../../continuum/strategy/capability/feature/5201fc52992d4eaba0cd2e8efbc2c3f2.md#harmonia-core-postgresql-ha-pair
[kybernetes]: ../../design/evidence/1.1.29/001/before/accepted-inputs/DRP-Kybernetes-Reference-Architecture.Draft.000.007.md#5-essential-service-supervision
[themis]: ../../design/register/software-0.0.0/hcrl-software-0.0.0-001.complete.md
[invariants]: ../../../AGENTS.md#3-derived-architectural-invariants-and-guardrails
[guide]: ../../implementation/Harmonia-Implementation-Guide-Philosophy.md
[praxis]: ../../governance/software-development-praxis.md#6-solution-wide-candidate-submission-and-evidence
[axioms]: ../../governance/architectural-axioms.md
[prior-plan]: ../../design/evidence/software-0.0.1/001/before/logging-test-plan-000.005-reviewed-source.patch
[accepted-logging]: ../../design/register/1.1.41/hcrl-1.1.41-001.complete.md
[privacy-review]: ../../design/review/software-0.0.1/hcrl-software-0.0.1-001.pending.md#dr-6
[lifecycle-review]: ../../design/review/software-0.0.1/hcrl-software-0.0.1-001.pending.md#dr-3
[scope-review]: ../../design/review/software-0.0.1/hcrl-software-0.0.1-001.pending.md#dr-8
