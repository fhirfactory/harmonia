<!-- Copyright (c) 2026 Mark Hunter. SPDX-License-Identifier: GPL-3.0-or-later -->

# Architecture Review — BL-0015 Kleio initial implementation

**Recommendation** · Submit the bounded changes below for disposition. The agreed design
is implementable in principle. Production receipt attribution, trusted sources of mandatory obligations and native
event meaning still need decisions before dependent work. [Readiness and sequencing](#readiness)
lists the remaining work. [Pending HCRL 1.1.43/001](../../../../../design/review/1.1.43/hcrl-1.1.43-001.pending.md) holds all proposed decisions.
[BL-0015 revision 000.001](../../../../../backlog/BacklogItem-0015-Kleio-Initial-Implementation.v000.001.md) describes the future engineering increment.

The [Solution Architect follow-up](../before/ai-agent-tasks/20261217T041148Z-bl-0015-agent-instructions.md) resolves
the invocation and configuration questions in Draft 004 §11 item 3 to the extent
described below. It replaces the §4 signature limit and specifies the §5 component
defaults. Draft 004 remains the unchanged review input. The original proposals
are linked from the follow-up. No change to the parcel, subsystem boundaries,
persistence contract or DR-3/4 is proposed by this revision.

## Review basis

Codex, 17 December 2026 · [Task](../../../../../design/evidence/1.1.43/001/before/ai-agent-tasks/20261217T031819Z-bl-0015-kleio-scope.md) · [Exact Draft 004](../../../../../design/evidence/1.1.43/001/before/review-inputs/DRP-Kleio-Audit-Agent-and-Satellite.Draft.000.004.md).
The supplied file was untracked. Its preserved copy has SHA-256
`d4733471a2143f62bfff05ab87eb188f855e7eb69509da0662798efca9c69601`.
All repository paths and code symbols below refer to branch
`feature/BL-0015-Kleio-Implementation` at `57ebcbdb8e02d57c4c24133886cf323cdd648884`
unless explicitly qualified. Findings are static. No code or canonical material was changed.

- [Root authority](../../../../../../architecture-release.json) and [completed 1.1.42](../../../../../design/register/1.1.42/hcrl-1.1.42-001.complete.md)
  agree. The predecessor of that accepted architecture is 1.1.41.
- [Software 0.0.2 DR-9–11](../../../../../design/register/software-0.0.2/hcrl-software-0.0.2-001.complete.md#dr-9) accepts final-6 at
  `623eeee9b3f8e04c5d8e848352b60a575f9a1676` with qualifications.
  Local `software/v0.0.2` peels to `e63dc3b31d98bf796a0e14d120bf6b297383980a`.
  The intervening closure changes concern governance, evidence, BL-0014, roadmap
  and plans. HEAD adds five unrelated design notes only. No executable delta.
  Historical 0.1.0 records and Maven versions do not displace this predecessor.
- The [roadmap](../../../../../implementation/harmonia-software-delivery-roadmap.md) and [System gate](../../../../../testing/plans/system-test-plan.md#integrated-paradeigma-gate) supersede historical sequencing for this work.
  Use only independently contained synthetic environments. No production deployment
  or clinical effects. Do not assume conformance, writer safety during partition,
  promotion or restart, automatic halt delivery, integrity handoff, recovery or sustained
  essential access. Never infer permission from presence, STARTING, stale, replayed or
  isolated grants or peer status. Reconcile unknown effects before retry.
  No 0.0.2 test waiver transfers. No restriction expires automatically.

## What changed since the predecessor proposals

| Input | Finding and treatment |
| --- | --- |
| [Draft 001](../../../../../design/offline-design/DRP-Kleio-Audit-Agent-and-Satellite.Draft.000.001.md) §§2–7 | Retain local Agent/Satellite, resolution, priority and replay distinctions. Artemis was a candidate. Its staging question is settled. |
| [Draft 002](../../../../../design/offline-design/DRP-Kleio-Audit-Agent-and-Satellite.Draft.000.002.md) §§1–5 | Moves to protected JGroups and direct Kleio persistence independent of Mneme. Follow accepted standing below, including journal limitations. |
| [Draft 003](../../../../../design/evidence/1.1.29/001/before/accepted-inputs/DRP-Kleio-Audit-Agent-and-Satellite.Draft.000.003.md) §§1–7 | Offline bytes equal the retained input. [1.1.29 DR-2–4 and 6](../../../../../design/register/1.1.29/hcrl-1.1.29-001.complete.md#dr-4) settle foundational authority, direct HA storage, essential Themis journal, and durable Pragmatosis separation. §7 predates that outcome. Verification and cross-language participation remain due. |
| [Mneme §4.5](../../../../../design/offline-design/DRP-Mneme-Audit.Draft.000.003.md) and [Petasos–Kleio §2A](../../../../../design/offline-design/DRP-Interaction-Petasos-to-Kleio-Audit-Capture.draft.000.002.md) | Preserve the contributor obligation. Retire reliance on illustrative signatures and shared Artemis transactions. Durable Pragmatosis establishment with target Ergon reference remains significant. Missing mandatory capture blocks dependent progression without undoing work. Petasos owns queueing and delivery. Later increments own those producers. |
| Draft 004 §§1–10 | Extends the common input to significant point-in-time information, including non-activity subjects. Replaces the illustrative occurrence call. Preserves the occurrence concept and Themis contract. Echo is the engineering reference. Prior viewer dates yield to software DR-10. |

<a id="mapping"></a>
## Smallest proposed Continuum change

Under [representation](../../../../../governance/continuum-representation.md) and [incorporation](../../../../../governance/continuum-incorporation-praxis.md),
use native Application DataObjects for the two new logical definitions. No current canonical
AuditParcel or AuditParcelContent definition was identified. Recheck identity before authorised
creation. Preserve existing identities and qualified historical contributions. A Java subtype
does not establish a native Class, relationship, deployment node or separate authority.

| Target and source | Proposed assertion | Observable consequence |
| --- | --- | --- |
| AuditParcel, §3 | One UUID `identifier`, one original `timeCaptured`, optional `timePersisted` until establishment then exactly one, one `origin`, zero or more integer-indexed `routing` entries, optional replicated `classification` Topic, one `information` of type AuditParcelContent. | Order by sequence key. Permit repeated components at distinct positions. Reject ambiguous keys. Preserve separate origin and final establishing Kleio instance. Routes describe parcel traversal only. |
| AuditParcelContent, §3.3 | Reuse ContainerMetadata, ContentMetadata and Content via InformationRepresentation with one String `auditChecksum` over the captured payload bytes alone. | Verify inline binary, encoded text and resolved historical reference bytes. Neither locator, metadata, classification nor route enters this checksum. Changes to these fields still need integrity and assertion checks. |
| [InformationRepresentation](../../../../../continuum/application/data-object/b9891b88150840ada3daefdec6f26c35.md) and [Calliope](../../../../../continuum/application/application-component/466ad8f75a954c0581b5bba090443849.md), §§2–3 | Permit this bounded representation reuse and name model ownership under Calliope-Models. Preserve one representation per [IU](../../../../../continuum/application/data-object/class/74ec609de1ae498fbf9d13e4ef8c6cbe.md), version distinctions, portable native Content and transformation provenance. | No second IU representation, new persistence path, mandatory CoreObject inheritance or Calliope runtime capture. [1.1.22](../../../../../design/register/1.1.22/hcrl-1.1.22-001.complete.md) and [1.1.25 DR-2–4](../../../../../design/register/1.1.25/hcrl-1.1.25-001.complete.md#dr-4) remain binding. |
| [Kleio foundational capture](../../../../../continuum/application/application-component/fefda110e2274884ad58906733606efd.md#foundational-kleio-capture), §§2, 4–8 | Record the three input forms with six overloads and the [capture instructions](#instructions), protected cluster participation, immutable assertion, durable result and governed read. Refine the unresolved client API statement only to that extent. | [BL-0015](../../../../../backlog/BacklogItem-0015-Kleio-Initial-Implementation.v000.001.md) AC-1–12 exercise the responsibility split. Add adjudicated policy, mapping and import details only within DR-2–4. |

Preserve the [Themis](../../../../../continuum/application/application-component/899d34ec491948b68aad09e507dea6d1.md#foundational-infrastructure-authorisation)
and [Kybernetes](../../../../../continuum/strategy/capability/ab05af1086b44ee3a866ff1beff76a5a.md#kybernetes-halt-and-recovery)
boundaries. If DR-4 is adopted, record Themis's reconciliation side at that existing
authority and reference it from Kleio. [One HA pair](../../../../../continuum/strategy/capability/feature/5201fc52992d4eaba0cd2e8efbc2c3f2.md)
backs distinct stores. [Independent target semantics](../../../../../continuum/motivation/constraint/e84fc7e020474eda99a0e32def0a6371.md)
apply only to genuinely independent targets. The superseded storage paragraphs and
qualified F15/D12 material do not displace DR-4 of 1.1.29. No changes to Principles,
Motivation, capability hierarchy, Echo, Petasos or infrastructure allocation are proposed.

### Trace from capability to evidence

[Mandatory Audit Contribution](../../../../../continuum/strategy/capability/c9876be3523c4c82bb7cead743139ff4.md)
requires sources to contribute significant evidence, including
[actor and context](../../../../../continuum/strategy/capability/feature/62ab2a45a8ee4d40901583f9d603d5d9.md)
and [sensitive evidence protection](../../../../../continuum/strategy/capability/feature/13ead4faddad4f758d40897214a8afd9.md).
All six overloads need governed context even when the content has no activity fields
(AC-1–5). [Immutable AuditEvent management](../../../../../continuum/strategy/capability/70e9f760ebd34045b8dd92f31fb8a00b.md)
requires Central to establish, protect and recover the event, including independent
access attribution (AC-6–9). [Logging cannot substitute](../../../../../continuum/strategy/capability/feature/146c69ee9f154c908ff17df70b03b0cf.md).
The operational recovery contract constrains actual processing after failure
(AC-10–12). Use the maintained ownership boundaries in [1.1.37 DR-2](../../../../../design/register/1.1.37/hcrl-1.1.37-001.complete.md#dr-2).
No upstream gap requires a new capability.

### Architectural checks

The [canonical Principles](../../../../../governance/architectural-axioms.md) constrain both the proposal and its tests.

| Principles | Application and check |
| --- | --- |
| AX-02/03/04/12/13 | Keep native FHIR at Central. Expose a small information API. Verify no FHIR or infrastructure requirement leaks into callers, and no public export or new protocol is inferred. Reuse existing engines. |
| AX-05/06/07/18 | Preserve IU ownership and exact source authority. Test a denied subject act captured under Kleio authority, unauthorised reads, cross-store denial and no borrowed privileges. |
| AX-08/09/14/16 | Retain meaningful subject evidence and capture lineage. Keep retry internals transient. Verify durable work, eligible policy, capture, diagnostics and recovery separately. |
| AX-10/15/17 | Bound resource use and preserve uncertain outcomes during partitions, restart and lost replies. Prove authoritative reconciliation before new effects. Keep missing authority visible. |

## Engineering evidence

### Calliope and module placement

In [Calliope information datatypes](../../../../../../calliope/src/main/java/net/fhirfactory/harmonia/model/core/information/entity/datatypes/InformationRepresentation.java),
`InformationRepresentation` is final. Its private constructor assumes `of` has checked
all three inputs. Its `instanceof` equality compares only the base fields. Merely
opening the constructor would let a subtype bypass checks, and adding checksum only
in subtype equality could break symmetry. Constrain extension to the agreed value,
share validated construction, protect accessors and test both equality directions,
hash collections and mutation attempts. Retain `Content.inline` and `getData` defensive
copies, UTF-8 `inlineText` and exclusive URI carrier. A URI does not resolve itself.

Review `InformationUnit`, `InformationUnitBuilder`, `MinimumMetadataSuccessorBuilder`,
revision and digest paths, `InformationFixtures`, `InformationRepresentationTest`,
`InformationUnitRevisionTest` and `StandardDefinedTopicHierarchyTest`. Check the separate
experimental `IuCodec` for impact without making it a production dependency.
[`SoftwareComponentInstanceReference.equals`](../../../../../../calliope/src/main/java/net/fhirfactory/harmonia/model/core/operations/entity/datatypes/SoftwareComponentInstanceReference.java) compares case-sensitive solutionName,
complete Topic entries and UUID. Ordinary [`Topic.equals`](../../../../../../calliope/src/main/java/net/fhirfactory/harmonia/model/core/naming/Topic.java) deliberately ignores entry
versions. Preserve full entries in wire, origin, route and exact replay comparisons.
Bind supplied `me` to the actual deployment. Do not infer trust from equality.

[Root reactor](../../../../../../pom.xml) already includes [Kleio](../../../../../../kleio/pom.xml).
Only the aggregator and three child POMs are tracked. No capture implementation,
test or downstream Kleio dependency is established by their descriptions.
A feasible use of the existing modules keeps the public contract and local behaviour
free of FHIR/JDBC, native mapping in `kleio-fhir` and store access in `kleio-persistence`.
Keep JGroups behind the Satellite/Central contract and compose the actual runtime
without a dependency cycle. The host supplying the Themis Central port may depend on
both sides. Keep Central's journal types out of Calliope and Themis API. Preserve
Calliope → Themis API → Core → Satellite or Central build order. No reverse dependency
on the host or Paradeigma. No new module or universal transport library is assumed.

### What Echo actually supplies

| Source under [Echo](../../../../../../echo/README.md) | Reference and limit |
| --- | --- |
| `echo-api` wire codecs and attestations, `EchoSatelliteRuntime`, [`EventDeliveryService.forward`](../../../../../../echo/echo-satellite/src/main/java/net/fhirfactory/harmonia/echo/satellite/delivery/EventDeliveryService.java) | Separate bounded permits, pending identity map, send workers, scheduled retry, duplicate suppression while pending and operational observers are useful patterns. Echo severity chooses a domain. Kleio uses governed priority and granularity. Do not copy indefinite synchronous waiting or asynchronous shutdown drain. |
| [`JGroupsEventSender.send`](../../../../../../echo/echo-satellite/src/main/java/net/fhirfactory/harmonia/echo/satellite/transport/JGroupsEventSender.java), [`JGroupsLogCentralReceiver`](../../../../../../echo/echo-central/src/main/java/net/fhirfactory/harmonia/echo/central/transport/JGroupsLogCentralReceiver.java), `DomainChannelConfiguration` | Echo builds separate domain channels with Themis Core `JGroupsTransportConfiguration` (TCP/TCPPING, AUTH and SYM_ENCRYPT), signs submissions, verifies source and replies to sender. A null destination sends to the group. This is not a single-writer selection algorithm. Evaluate targeted eligible Central delivery or duplicate-safe concurrent reception. Limit payload visibility to authorised recipients, including among cluster members. |
| `EventDeliveryService` acknowledgement handler and `LogCentralEventAdmission.admit` | Echo verifies signer, allowlisted Central ID, receiver, event ID, domain and ACCEPTED. The receiver acknowledges admitted queue ownership. [`LogCentralPersistenceService`](../../../../../../echo/echo-central/src/main/java/net/fhirfactory/harmonia/echo/central/persistence/LogCentralPersistenceService.java) drains the queue and commits later. Kleio must bind authenticated replies to the exact assertion and authoritative result after commit. Reject stale, wrong-signer and cross-parcel replies. |
| `LogEventJdbcBatch`, `LogCentralPersistenceService` and `PermanentLossCoordinator` | Reuse lessons on bounded batches, backpressure, writer errors and recovery. Resolve uncertain commits against authoritative state. Neither silent duplicate skipping nor a diagnostic loss disposition can satisfy mandatory evidence. |
| `LogCentralAssembly`, `ThemisOperationGate`, `LogEventQueryService`, `EchoOperationalObserver` and [deployment](../../../../../../deployment/echo/README.md) | Follow explicit configuration, protected material, service Passport, local PDP, scoped retrieval, constrained readers and separate observations. Echo's vocabulary, channels, keys, tables, Grafana and diagnostics confer no audit authority. |

Echo uses JGroups 5.4.4.Final and Central JDBC 42.7.3. Check compatibility at assignment.
Use `JGroupsLogCentralReceiverTest`, `LogCentralPostgreSQLHaLiveIT` and
`LogRetrievalThemisPostgreSQLLiveIT` as test references only. [1.1.41](../../../../../design/register/1.1.41/hcrl-1.1.41-001.complete.md)
and [Echo DR-6](../../../../../design/register/software-0.0.1/hcrl-software-0.0.1-001.complete.md#dr-6) require safe construction and independent checks.
The current LogEvent has no generic correlationId. Demonstrate retrospective
correspondence using permitted attribution and the test timeline. Do not add
clinical identifiers, arbitrary exception text, payload hashes or an audit sink to Echo.

<a id="instructions"></a>
### Agreed capture instructions and configuration

The developer supplies `AuditGranularity` on every call. Each of the IU,
raw and classified raw forms has an explicit `AuditPriority` overload and a
convenience overload. See the [six signatures](../../../../../backlog/BacklogItem-0015-Kleio-Initial-Implementation.v000.001.md#agent-api).
Priority and granularity travel as capture instructions. The seven AuditParcel
attributes, evidence checksum and classification retain their existing meanings.

At instantiation each Agent obtains its component/module-specific configuration.
`defaultPriority` selects an AuditPriority only when the invocation omits priority.
`granularityThreshold` selects an AuditLevelAssignment. A single invocation can
raise or lower priority without changing either configured value for later calls.
For example, even a MANDATORY default can be replaced by explicit LOW for
an otherwise optional operation. A mandatory obligation established by the host
under Themis is independent of that default.
A governed mandatory requirement prevails over both priority sources. An effective
MANDATORY request always requires synchronous durable capture. Selecting that
priority confers no additional privileges.

`AuditGranularity` describes evidence resolution from finest to coarsest.
`AuditLevelAssignment` uses the same five levels to select optional evidence.
Read each row as an inclusive threshold for an authorised, optional invocation.

| AuditLevelAssignment | AuditGranularity values retained |
| --- | --- |
| VERY_FINE | VERY_FINE, FINE, NORMAL, COARSE, ANECDOTAL |
| FINE | FINE, NORMAL, COARSE, ANECDOTAL |
| NORMAL | NORMAL, COARSE, ANECDOTAL |
| COARSE | COARSE, ANECDOTAL |
| ANECDOTAL | ANECDOTAL |

ANECDOTAL describes coarse evidence that may be insufficient to reconstruct a
sequence. It says nothing about IU quality or content integrity. A filtered call
is a definitive local no-op. It produces no Satellite work or AuditEvent and
supplies neither a failure signal nor proof of capture or recovery. Missing
configuration or unresolved authority cannot justify a filtered result.
Keep Themis denial and indeterminate outcomes distinct.

| Effective AuditPriority | Satellite behaviour |
| --- | --- |
| MANDATORY | Bypass granularity filtering, best-effort loss and deferred batching. Wait synchronously within bounds for exact authoritative durable confirmation. Preserve failure and uncertain commit separately and withhold dependent normal work. |
| HIGH | Expedite admitted optional work ahead of queued MEDIUM and LOW batches. |
| MEDIUM | Apply ordinary configured dispatch, including permitted batching or streaming. |
| LOW | Allow bounded deferral, buffering, batching or streaming under policy. |

Individual, batched and streamed submissions preserve each parcel identity and
outcome. Keep waits and queues bounded and any permitted loss explicit. A batch
acknowledgement alone establishes no parcel's durable outcome.

**Examples for adjudication and AC-3–5.** Assume an Agent configured with
`defaultPriority=HIGH` and `granularityThreshold=COARSE`.

| Invocation | Expected observation |
| --- | --- |
| Optional COARSE, explicit LOW, then COARSE with priority omitted | First eligible for LOW deferral, second expedited as HIGH. |
| Optional FINE, explicit HIGH | Filtered locally. Urgency cannot change resolution. |
| FINE, explicit MANDATORY or governed mandatory with explicit LOW | Bypass the threshold. Require Themis and exact confirmation in both cases. |
| Mandatory capture denied by Themis | No authorised submission or success. Withhold affected normal work. |

AX-07 preserves Themis enforcement. AX-08 and AX-14 separate evidence from
capture instructions and distinguish filtering from failure. AX-15 precludes
converting uncertain capture into a no-op. AX-17 leaves trusted operation facts
and authorisation scopes for DR-2. No new configuration service is implied.

<a id="authority"></a>
### Capture policy and trust

[Themis](../../../../../../themis/README.md) supplies `LocalAuthoriser`, service Passports, trusted
facts, `AuthorisationDictionaryGenerator` and `InfrastructureOperationCatalogue`.
The [release vocabulary](../../../../../../themis/themis-api/src/main/resources/net/fhirfactory/harmonia/themis/api/vocabulary/themis-foundation-vocabulary.json)
has Echo and Kybernetes terms. No equivalent Kleio operations were found.
DR-2 proposes operation-specific checks. Preserve existing vocabulary and grants.
Verify separately who may submit, who may persist, who may query a result,
who may import and who may read protected evidence. A policy denial of the subject
act can itself require capture. No caller-selected Topic or transport membership
establishes authority.

Identical `me`, IU, priority and granularity values can accompany different
operations. These inputs cannot establish which operation requires audit. Bind policy to a trusted operation at invocation, preserving actor,
subject, applicable action, outcome and relevant Task/IU references from governed
context or contained evidence. Do not infer them from a payload or attach a
security context wholesale. Validate classification correspondence against the known
source. Where supplied and extracted classifications conflict, do not silently pick one.
Missing optional classification alone cannot filter away mandatory evidence.

<a id="native"></a>
### Establishment and native evidence

Under DR-3 the proposed R5 mapping must demonstrate truthful `AuditEvent.code`,
`agent.who`, `source.observer` and `recorded`, with applicable subject, entity,
action, outcome and occurrence time. Define who actually observed the event.
A denied transaction and successful capture have different outcomes. A configuration
snapshot does not imply a configuration update. Keep an original time where known,
capture time, receipt and persistence time distinct. Specify which database event
a timestamp measures. A transaction-start timestamp cannot prove a commit.

For an IU, capture the relevant representation and sufficient identity, revision,
provenance and temporal facts to recover that state. Resolve reference Content under
authority against the historical version. If future retrieval is unreliable, retain
only necessary verified evidence in or linked to the event. If the bytes cannot be
verified now, leave capture unconfirmed. A changing URI, matching digest over a
different actor's identical bytes or changed classification cannot validate a replay.
Compare the immutable assertion, including evidence context and metadata, independently
of changing delivery hops and Kleio-assigned fields. Freeze the successful route,
event reference and times. Use authoritative lookup after uncertain commit and return
the original result on exact retry. Rejection of conflicts must survive concurrent
Centrals and failover.

The [separate read history](../../../../../continuum/strategy/capability/feature/b5aa4c45d2ea4f8b9dad19c3031e7f20.md)
and [non-recursive read](../../../../../continuum/strategy/capability/feature/d167dd95ceb44c83a00a976d23d1f592.md)
Features apply even without a viewer. Retain access attribution independently.
The [offline discussion §3.4](../../../../../design/offline-design/DRP-Logging-AuditEvent-Provenance-Governance-and-Export.md)
illustrates an approach. It supplies no new retention period, release authority or
permission to extend this work to general Provenance management.

<a id="recovery"></a>
### Themis and Kybernetes dependencies

**Themis source and reconciliation.** `CentralAssembly` selects exactly one
[`MandatoryAuditCapture`](../../../../../../themis/themis-central/src/main/java/net/fhirfactory/harmonia/themis/central/audit/MandatoryAuditCapture.java) provider with a negative fallback. `CentralOperationalGate`
uses provider availability, which cannot establish capture. `Occurrence` contains
occurrenceId, originalTime, actorIdentity, context and outcomeCode. [`FileOccurrenceJournal`](../../../../../../themis/themis-central/src/main/java/net/fhirfactory/harmonia/themis/central/journal/FileOccurrenceJournal.java)
uses locking, owner permissions, a verified HMAC/hash chain and forced writes.
Themis retains custody and must verify before export. Kleio validates provenance and
contents at import. The record does not by itself carry the full original component
tuple or a separate capture time. Prove these from protected source bindings or preserve
the gap under DR-4. Do not assign a replacement UUID, assume the importing node was
the origin or label replay time as original time. A repeated import of a live-captured
completion must return the existing result.

[`ThemisBootstrapRepositoryLoader`](../../../../../../themis/themis-central/src/main/java/net/fhirfactory/harmonia/themis/central/bootstrap/ThemisBootstrapRepositoryLoader.java) journals completion using operation ID, then requires
capture before eligibility. `BootstrapAuthority` records the authorisation decision
separately. `BootstrapRoleEligibilityProvisioner` also contributes journal entries.
[`PolicyRepositoryManagementService.load`](../../../../../../themis/themis-central/src/main/java/net/fhirfactory/harmonia/themis/central/repository/PolicyRepositoryManagementService.java) creates a fresh completion occurrence ID
after commit. `JdbcPolicyRepositoryStore.confirmEligibility` records the acknowledged
occurrence with the operation and revision. A boolean result alone cannot reconstruct
an interrupted production exchange. Preserve recoverable correspondence across a crash
before submission, after commit and before eligibility. Keep the previous eligible
revision effective subject to independent restrictions and block a later commit until
the pending one is resolved. Do not extend the essential journal to routine operations.
Verify `PassportService` and `IdentityRoleAssignmentService` separately, including
revocation already applied when completion capture fails. Reconcile evidence without
replaying a mutation or undoing a security restriction.

**K01.** [`AuditCaptureOutcomeObserver`](../../../../../../kybernetes/kybernetes-agent/src/main/java/net/fhirfactory/harmonia/kybernetes/agent/AuditCaptureOutcomeObserver.java) brackets a boolean result by decision epoch.
`ServiceMemberObservation` uses a common `mandatory-audit-capture` path.
`ControlCause` records cause ID, epoch, source, reason, recorder and assertion time.
`ThemisCauseCatalogue` groups six repository, Passport and Role audit reasons.
[`ThemisCauseResolutionVerifier`](../../../../../../kybernetes/kybernetes-central/src/main/java/net/fhirfactory/harmonia/kybernetes/central/control/ThemisCauseResolutionVerifier.java) checks freshness and matching epoch. A different
function's receipt in that epoch could still be unrelated. Follow evidence through
`KybernetesServiceEvidenceRoutes`, `EssentialServiceEvidenceRegistry`,
`CompositeRecoveryVerifier`, automatic and operator-triggered reassessment and
the authoritative control transaction. Carry protected, payload-free correspondence
through affected DTOs, codecs, persistence, restart and participant readers.
Prove any claimed shared failure domain. Recheck every cause and evidence lifetime
through commit. A receipt confirming restored function cannot settle another
assertion. Failure to report a confirmed capture leaves control evidence missing
without changing the durable capture result.

**K03.** [`ProcessingPermissionSource`](../../../../../../themis/themis-central/src/main/java/net/fhirfactory/harmonia/themis/central/control/ProcessingPermissionSource.java) can default essential to normal.
[`EssentialProcessingPermission`](../../../../../../kybernetes/kybernetes-agent/src/main/java/net/fhirfactory/harmonia/kybernetes/agent/control/EssentialProcessingPermission.java) offers separate suppliers, [`HostProcessingGate`](../../../../../../kybernetes/kybernetes-agent/src/main/java/net/fhirfactory/harmonia/kybernetes/agent/control/HostProcessingGate.java)
evaluates work class and [`ThemisProcessingAuthorizer`](../../../../../../kybernetes/kybernetes-agent/src/main/java/net/fhirfactory/harmonia/kybernetes/agent/control/ThemisProcessingAuthorizer.java) consults local authority.
These pieces do not prove the live Themis operation was designated, admitted and
enforced at use. Bind each operation at host assembly and actual effect, including
launch, management, shutdown and recovery. The immutable Bootstrap Role retains
only its existing pre-repository scope. Do not create a circular requirement for
normal service availability before independent bootstrap. The test-only
`KybernetesAuditCaptureObservation` and `HostLocalThemisAuthorisationLiveIT`
are references, not production wiring. Reconcile changed services, policies,
registrations, configuration, fixtures and deployment examples. Preserve the
[1.1.42 limits](../../../../../design/register/1.1.42/hcrl-1.1.42-001.complete.md#dr-3) on Themis signals. Themis Bootstrap code requests SYSTEM_HALT on journal
failure. The existing in-process `KybernetesThemisControlSink.request` accepts
only HOLD_GLOBAL and rejects that request. This is no proof of a delivered global
restriction. Withhold affected work and test actual local denial and independent
control observations. A local journal problem or endpoint failure cannot establish
loss of both PostgreSQL members. Distinguish
essential-service DOWN when required authoritative capture is unavailable from
SYSTEM_HALT triggered by proven loss of the pair.

<a id="readiness"></a>
## Implementation readiness

| Point | Assessment and next evidence |
| --- | --- |
| Review now | The bounded proposal and work specification are ready for Solution Architect review. DR-1 and DR-2 record the agreed overloads, defaults, filtering and dispatch. The remaining DR-2 question covers trusted mandatory facts and Themis scopes. DR-3 and DR-4 cover native evidence and receipt authority. No application is authorised. |
| Before dependent work | Obtain dispositions, apply only authorised refinements under the Architecture Review Praxis and establish the governing source. Validate changed elements, identity, links, projections and affected views under incorporation rules. Preserve deferrals and obtain exact-result confirmation. Recheck predecessor and formally assign reviewed BL-0015 and the relevant BL-0014 scope separately. Confirm the requested patch-shaped 0.0.3 identity for added functionality under the roadmap and Software Praxis. |
| Within assignment | Specify the remaining §11 engineering choices with reproducible examples. Cover subtype safety, source forms, canonical bytes, algorithm, limits, sequence semantics, timestamps, wire outcomes, topology, batching, HA and access controls. Use a maintained Kleio plan before execution. A JVM proof alone cannot establish Python participation. The [Python Kybernetes participant](../../../../../../kybernetes/participants/python/kybernetes_participant.py) speaks HTTP control. It supplies no audit transport. Demonstrate the protected common path or obtain disposition before introducing another boundary or deferring participation. |
| Before reliance | Demonstrate K01 and K03 with the [register's negative controls](../../../../../design/evidence/software-0.0.2/001/after/kybernetes-outstanding-issues.md). Inspect K02 and K04–K11 for dependencies, especially writer safety, permission freshness, signal delivery and supervision. Correct before first use or obtain explicit treatment. No automatic broad remediation is implied. |
| Before submission and closure | Meet BL-0015 AC-12–13 and [System gates](../../../../../testing/plans/system-test-plan.md#integrated-paradeigma-gate). K13 starts with the first run. K12 applies to the integrated candidate. Carry neither System case silently. A separate software HCRL must identify the accepted architecture and exact tested solution. |

A later assignment should exercise two end-to-end examples early. First, lose the
response after a committed revocation audit, then let a different operation succeed.
The revocation must stand, the second receipt cannot clear the first cause, and an
authorised lookup must recover the first result without a duplicate. Second, restart
after a journaled Bootstrap completion with a pending revision. Replay the same
source twice. Expect one authoritative event, one eligibility transition and a
separate Kybernetes decision before ordinary work resumes.

The [Guide](../../../../../implementation/Harmonia-Implementation-Guide-Philosophy.md) governs future code. No implementation, runnable Kleio deployment,
test execution, assurance, acceptance or release is represented by this assessment.
