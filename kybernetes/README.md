<!-- Copyright (c) 2026 Mark Hunter. SPDX-License-Identifier: GPL-3.0-or-later -->

# Kybernetes Control Plane (BL-0013, software-0.0.2 Candidate 002)

This README is implementation documentation for the Kybernetes modules. It is **not** architectural authority:
Architecture 1.1.42, the pending HCRL `software-0.0.2/001` (DR-1 to DR-8) and the Solution Architect directions
recorded in its evidence prevail. Where this text and those sources differ, they win.

| Module | Responsibility |
| --- | --- |
| `kybernetes-api` | Wire/domain contracts, the 13 Themis operation contexts (`KybernetesOperationCatalogue`), PEP adapter (`KybernetesThemisAuthorizer`). |
| `kybernetes-host` | DR-7 host-local Themis Satellite composition shared by CentralEngine and Agent hosts; host request facts; provisioned Passport-to-instance binding; Themis integrity-restoration evidence. |
| `kybernetes-agent` | Agent lifecycle, `HostProcessingGate` (host-side enforcement), HTTP/JGroups CP-Mesh clients. |
| `kybernetes-central` | CentralEngine: PostgreSQL authority, Synkrisis, permission authority, control/recovery, pair-loss halt, HTTP routes. |

## Themis information types (Solution Architect condition)

Themis privileges match on **information concept**, **function**, time and location. The authorisation context
identifier is not a policy dimension. Kybernetes therefore uses one Kybernetes-owned information concept for each
privilege class that must be independently grantable. The function vocabulary is the governed Themis vocabulary
(`AuthorisationDictionary.ACCESS_FUNCTION` / `CHANGE_FUNCTION`, `themis-foundation-vocabulary.json`), unchanged.

| Information type (governed concept Topic, `Domain=Health.Owner=Harmonia.Standard:software-0\.0\.2=Themis.Concept:000\.001=…`) | Privilege class | Governed functions used |
| --- | --- | --- |
| `KybernetesAgentParticipation` | Agent participation | ACCESS, CHANGE |
| `KybernetesGlobalControl` | Global control (hold, recovery reassessment) | CHANGE |
| `KybernetesOperationalTarget` | Operational-Target-State administration | ACCESS, CHANGE |
| `KybernetesOperationalState` | Operational state and metrics reads | ACCESS |

### Context correspondence (13 accepted contexts, semantics unchanged)

| Context id | Operation | Concept | Function |
| --- | --- | --- | --- |
| `kybernetes.target.read` | TARGET_READ | OperationalTarget | ACCESS |
| `kybernetes.target.activate` | TARGET_ACTIVATE | OperationalTarget | CHANGE |
| `kybernetes.target.rollback` | TARGET_ROLLBACK | OperationalTarget | CHANGE |
| `kybernetes.agent.register` | AGENT_REGISTER | AgentParticipation | CHANGE |
| `kybernetes.agent.deregister` | AGENT_DEREGISTER | AgentParticipation | CHANGE |
| `kybernetes.agent.heartbeat` | AGENT_HEARTBEAT | AgentParticipation | CHANGE |
| `kybernetes.agent.observation` | AGENT_OBSERVATION | AgentParticipation | CHANGE |
| `kybernetes.agent.state.read` | AGENT_STATE_READ | AgentParticipation | ACCESS |
| `kybernetes.system-halt.report` | SYSTEM_HALT_REPORT (inert, DR-3) | OperationalState | CHANGE |
| `kybernetes.control.global-hold` | GLOBAL_HOLD | GlobalControl | CHANGE |
| `kybernetes.control.global-recovery` | GLOBAL_RECOVERY | GlobalControl | CHANGE |
| `kybernetes.system-state.read` | SYSTEM_STATE_READ | OperationalState | ACCESS |
| `kybernetes.metrics.read` | METRICS_READ | OperationalState | ACCESS |

All contexts are IU-less and registered in the host's Themis `AuthorisationContextRegistry` before any governed
use. The request's time and location are host-stamped and verified by `KybernetesHostRequestFacts`. The inert
`SYSTEM_HALT_REPORT` keeps its original concept/function. Because no policy grants CHANGE on `OperationalState`, no
Role is authorised for it and it has no route.

### Reference policy (explicit authorisation, no wildcards)

Each profile item names exactly **one** concept and exactly the functions above. Roles compose items:

| Profile item | Concept | Functions | Roles composing it |
| --- | --- | --- | --- |
| `item.kybernetes-agent-participation` | AgentParticipation | ACCESS, CHANGE | `role.kybernetes-agent` |
| `item.kybernetes-global-control` | GlobalControl | CHANGE | `role.kybernetes-control-operator` |
| `item.kybernetes-target-administration` | OperationalTarget | ACCESS, CHANGE | `role.kybernetes-target-administrator` |
| `item.kybernetes-state-read` | OperationalState | ACCESS | control operator, target administrator, `role.kybernetes-observer` |

`KybernetesPolicyCorrespondenceTest` (kybernetes-host) validates this policy with Themis's `PolicyValidator`. It then
adjudicates all 13 contexts for each Role with Themis's real `PolicyAdjudicator`, following the pattern of Themis's
own `VocabularyPlanTest`. An Agent Role cannot hold, recover or administer targets. A control operator cannot
administer targets or act as an Agent. No Role can use the inert context. `HostLocalThemisAuthorisationLiveIT`
applies the same item structure against live Keycloak and PostgreSQL.

**Governed vocabulary registration (DR-8.1).** The four concepts (`kybernetesAgentParticipation`,
`kybernetesGlobalControl`, `kybernetesOperationalTarget`, `kybernetesOperationalState`) and all 13 contexts
(`kybernetesTargetRead` … `kybernetesMetricsRead`) are registered in the release-governed
`themis-foundation-vocabulary.json` through its existing mechanism, following the `EchoOperationalEvent` precedent.
The vocabulary release is `software-0.0.2`, and the regenerated `AuthorisationDictionary` differs only in
`SOFTWARE_RELEASE`. `AuthorisationDictionaryGenerator` refuses a vocabulary that omits any of them. Existing
identifiers, meanings and the default policy repository's Roles are unchanged; the default policy grants no
Kybernetes item. `GovernedKybernetesVocabulary` checks at host start-up that every registered Kybernetes context
equals its governed definition (concept, function, IU flag) and that the vocabulary has no other `kybernetes.*`
context. `HostLocalThemisSatellite` refuses to compose on any divergence.

Deployment obligation: Themis administrators must load policy that grants these items explicitly (Themis PAP,
`PolicyRepositoryManagement`). Kybernetes holds no policy and cannot widen a grant (DR-7 conditions 2 to 5).

## Recovery (evidence-verified, cause-specific, with unwired paths identified)

`ControlStateRecoveryMonitor` attempts durable PostgreSQL control-state recovery after an authoritative refresh. A
clear is submitted only when `CompositeRecoveryVerifier` and the cause-specific verifier accept current evidence, and
it is bound to the verified snapshot epoch. If a later restriction advanced that epoch, PostgreSQL rejects the clear
as stale. `POST /oam/v1/control/recover` (requires `GLOBAL_RECOVERY`) requests the same verification immediately; it
cannot bypass missing or contradictory evidence. This JDBC path does not clear an active database-independent
`SYSTEM_HALT`: `CompositeRecoveryVerifier` rejects that active halt, and the coordinator's independent clearance
method has no production call site.

### Cause attribution (DR-8.3)

Every hold records an attributable cause in `kybernetes_control_cause`, in the same transaction that advances the
control epoch (`JdbcControlStateStore.recordThemisCause` for Themis, `holdGlobal` for operators). A repeated
cause is re-asserted, which advances the epoch again. A hold during `SYSTEM_HALT` records its cause and the halt
is kept. A verified clear resolves exactly the causes asserted at or before the cleared epoch, in the same
transaction. A cause recorded during verification therefore always makes the pending clear stale.
Cause rows identify source, reason and a fixed actor, but do not distinguish affected operation paths when multiple
operations use the same reason code; the current record is not path-level attribution.

### Conditions

`CompositeRecoveryVerifier` requires all of the following:

- fresh PostgreSQL-writer authority;
- no active database-independent pair-loss halt;
- every required essential service (Echo sync/async/persistence, Kybernetes) current and AVAILABLE or DEGRADED;
- **cause-specific resolution of every active cause** (`ThemisCauseResolutionVerifier`):

| Cause class (`ThemisCauseCatalogue`) | Themis reason codes | Implemented resolution behavior |
| --- | --- | --- |
| Repository authority | `THEMIS_REPOSITORY_AUTHORITY_UNAVAILABLE`, `THEMIS_REPOSITORY_INTEGRITY_FAILURE` | Fresh post-restriction Themis heartbeat plus Themis Central `Readiness` requested after the cause: at least one member reports all three repository facts true; no member reports a false or `haPairLossEstablished`; missing facts remain unresolved. |
| Mandatory audit capture | `THEMIS_PASSPORT_AUDIT_UNAVAILABLE`, `THEMIS_PASSPORT_REVOCATION_AUDIT_UNAVAILABLE`, `THEMIS_ROLE_ASSIGNMENT_AUDIT_UNAVAILABLE`, `THEMIS_ROLE_ASSIGNMENT_RESULT_AUDIT_UNAVAILABLE`, `THEMIS_REPOSITORY_AUDIT_UNAVAILABLE`, `THEMIS_REPOSITORY_AUDIT_UNCONFIRMED` | **No qualified Kybernetes observation of current capture-function success.** The current verifier keeps each cause unresolved even when heartbeats return; automatic check and operator reassessment cannot clear it. This is not a finding that Themis or Kleio lacks a recovery declaration. |
| Operator directed | `OPERATOR_GLOBAL_HOLD` | Themis participation plus the complete general recovery conditions. |
| Unrecognised | any other code | No matching evidence contract; remains unresolved. |

The six audit reason codes represent different operation outcomes, not one generic rollback: unconfirmed Passport
issue capture blocks that path or can prompt compensating revocation; an unconfirmed revocation-result capture does
not undo the revocation; assignment-capture failure can deny a grant/withdrawal before mutation, while
result-capture failure can occur after the Role mutation; repository-capture failures signal a hold or leave the
operation's audit result uncertain. Cause rows retain source and reason but cannot identify which operation path
shared a reason code.

The current recovery monitor checks snapshot and service currency before potentially slow external probes, then passes
a boolean resolution result to storage. It does not re-establish evidence expiry and conflicting-evidence checks
through the eventual decision if probe delays occur without a control-epoch change. A positive probe can therefore
outlive the freshness check made before it; this flow is not evidence that recovery stayed current through commit.

A `HOLD_GLOBAL` with no attributed cause is never cleared automatically. The PostgreSQL pair-loss coordinator is a
separate, transient path: it publishes `SYSTEM_HALT` without PostgreSQL and re-publishes confirmations, but its
`clearAfterVerifiedRecovery` operation has no production call site in `KybernetesCentralEngine`. The coordinator can
therefore remain halted after pair recovery; the durable recovery monitor neither clears that in-memory latch nor
establishes an independent recovered control epoch when the halt made no PostgreSQL write. A successful publish does
not confirm that recipients received the clear; the failed-clear path also replaces the pending halt frame before
send, so its non-confirmed-loss branch cannot simply reconfirm that frame. These are implementation gaps, not
automatic-restoration guarantees.

The independent clear is exercised by tests only and checks newer control state, non-regressing Current-State and
post-halt verification; it is not the path the production CentralEngine invokes. The Themis-to-Kybernetes handoff is
also incomplete: the local Passport path contains signal-delivery failure, the sink rejects a requested
`SYSTEM_HALT`, and a valid `HOLD_GLOBAL` is persisted before notification is attempted. No production handoff is
demonstrated for a failed signal. Such an outcome remains unresolved and must not be reported as a confirmed global
outage or successful durable handoff.

**Audit-event acknowledgement and operational recovery are different.** `MandatoryAuditCapture` confirms an
individual occurrence. A missing acknowledgement can block the affected obligation or leave its effect uncertain,
but it does not by itself prove logical service loss. The current gap is that Kybernetes supplies no qualified,
current observation of successful capture-function operation bound to the relevant causes/epoch; it is not that
Themis or Kleio must declare recovery. Clearing an operational restriction cannot acknowledge an earlier AuditEvent,
undo a revocation, or authorise retry of an uncertain operation. Themis retains security ownership, Kleio retains
AuditEvent capture and durable audit ownership, and Kybernetes retains operational status and recovery. AX-07's narrow
essential bootstrap/recovery journal supports operational continuity with later Kleio reconciliation; it is not a
durable audit store, a substitute capture function or an alternative owner.

`ThemisIntegrityRestorationEvidence` contributes only time-bounded host-local Satellite participation for a
restriction epoch. Under DR-8.3 it is not sufficient by itself to resolve an audit cause or establish complete
operational recovery; the verifier still requires cause-specific evidence.

The Agent needs an authoritative poll with `recoveryVerified=true` to clear a local integrity hold or halt latch.
Central currently emits 16 fields and the Agent accepts exactly 14, so the current HTTP exchange cannot supply
that proof. For a compatible response with current authority and an active target, the grant outcome matters.

- An expired grant returns `NO_GRANT / GRANT_EXPIRED`. If the host rejects installation, the result is
  `UNVERIFIED / GRANT_REJECTED_BY_HOST`. Both retain `authoritative=true` and set `recoveryVerified=false`.
- While a local `SYSTEM_HALT` is latched, the host rejects installation. Only a response without a grant can
  preserve proof in this case, and clearance also requires a matching clear directive. A fresh poll must then
  supply permission. Central may keep offering grants, so this clearance path is unreliable.
- Successful installation preserves the reported recovery proof, even with an integrity hold alone. When the Agent
  clears that hold, it discards the installed grant and immediately polls again for fresh permission.

## Essential processing during restrictions (DR-8.2)

- **Designation.** A participant is an essential provider only when the active Operational-Target-State declares
  its component with capability `essential` and the participant advertises it. `PermissionAuthority` marks such
  grants `essentialDesignated` (new grant wire field).
- **HOLD_GLOBAL and durable SYSTEM_HALT.** Only satisfied essential providers receive a grant, and only of
  `ESSENTIAL` scope. `HostProcessingGate` admits only `ESSENTIAL` work.
- **SYSTEM_HALT without PostgreSQL.** A designated host keeps `ESSENTIAL` work only while authenticated halt
  directives keep confirming the latched halt within `maximumGrantLifetime`. The coordinator re-publishes an active
  halt on probe cycles, including when pair loss is no longer confirmed. Because its verified-clear method is not
  wired into production, clearance and fresh host permission after pair restoration are not yet demonstrated.
  An isolated host stops within the bound, and a new incarnation is not designated. The current host flag can remain
  stale after a newer authority tuple, no-target result or no-grant decision because those paths clear the grant but
  do not clear `essentialDesignated`.
- **Precedence.** Ordinary work is always refused. Themis revocation, the Kybernetes integrity latch, local
  readiness and the Themis decision are evaluated first.
- **Themis Central integration.** `EssentialProcessingPermission` is an adapter example, not a production
  installation: the reviewed `CentralAssembly` discovers a permission provider with a deny fallback, and no
  production registration of this adapter was found. The assembly's normal-operation gate does not establish that
  Themis Central currently receives host ESSENTIAL permission through this class.
- **Restricted scope.** Even if the example adapter is wired to the common gate, its one Boolean cannot distinguish
  operation-specific authority. The same normal-gate prerequisite applies to repository load/read, Passport
  issue/renew/Role change/revoke, and Role grant/withdrawal; routine management operations are not differentiated
  from narrowly essential recovery work. Readiness follows a separate operational Passport/policy or withheld
  deployment-identity path. `CentralOperationalGate` also requires repository authority, so a true permission
  Boolean does not itself sustain database-independent recovery. `NORMAL` host grants admit `ESSENTIAL` work too;
  checking that work class alone does not establish current essential designation. No narrower operation-specific
  Themis authority is claimed here, and the proposed adapter is not evidence of a deployed authorization bypass.
- **Remaining boundary.** Under PostgreSQL pair loss, Themis-authorised OAM reads depend on Satellite currency and
  Themis denials take precedence. The internal Kybernetes halt control, probes, re-confirmation and recovery
  evaluation do not themselves establish Themis policy or AuditEvent capture.

## Runtime prerequisites identified (not yet complete)

- Hosts obtain and renew Passports through Themis's existing `JGroupsCentralManagementClient` (`PassportAuthority`)
  using deployment-provisioned identity evidence.
- The CentralEngine binds `ThemisCentralReadinessProbe` to `JGroupsCentralManagementClient#readiness` with its own
  Passport. The CentralEngine's Role must be granted the existing `themis.central.readiness` context. While Themis
  Central is withheld, it answers only verified deployment identities, and that provisioning is outstanding.
- The CentralEngine and Agent launchers, the reproducible multi-process deployment and the Python HTTP participant
  are outstanding; see the Candidate 002 report.

## Runtime composition and lifecycle as implemented

`kybernetes` is a Maven aggregator, not an executable distribution. `KybernetesCentralEngine` and `KybernetesAgent`
are assembly APIs; this repository contains no `main` launcher, environment-variable/property binder, deployment
descriptor, container image, or reproducible multi-process runtime. Constructor arguments described below are
programmatic integration requirements, not a deployable configuration format.

The Central assembly receives the HA-selected PostgreSQL `DataSource`, one direct `DataSource` per configured HA
member, exact member address mappings, a JGroups stack, HTTPS `SSLContext`, host-local Themis context registry and
`LocalAuthoriser`, Passport/JSON codecs, service-evidence and recovery ports, and a trusted `Clock`. It composes the
stores, Themis-protected routes, mesh, probes and disposable `StateCache`. `start()` opens the secured mesh and HTTPS
listener before attempting schema/read recovery, then schedules refresh and member-probe work. The initial database
failure invalidates the cache but does not prevent listeners from starting. A listener-start failure is propagated;
the instance cannot retry `start()` after a failed attempt or close. `close()` stops listeners/executors and discards
local cache state; it does not change durable PostgreSQL state or establish deployment shutdown behavior.

The Agent assembly receives its canonical Calliope instance reference, target component ID, HTTPS control client,
local health provider, per-incarnation gate factory, optional state-notice channel factory, trusted clock and bounded
heartbeat/observation/poll intervals. It registers before creating scheduled work, renews the Central-assigned
incarnation, submits typed observations and polls authoritative state. Re-registration binds a later incarnation to
the existing gate so restrictions survive. Notice-channel startup failure does not replace HTTPS polling. Shutdown
revokes local Themis authority, stops tasks/channel and attempts deregistration; remote deregistration may remain
unresolved.

The host module composes the existing host-local Themis Satellite and validates the 13 operation contexts against the
release-governed Themis vocabulary before that Satellite is used. It supplies host-trusted request facts and the
deployment-provisioned Passport-to-instance binding. The Central and Agent assemblies do not create an alternate
PDP; Themis Central retains policy management and Passport issuance, renewal and revocation. No application in this
repository automatically constructs or starts the host integration on behalf of a launcher.

## Configuration and identity assumptions

There is no checked-in runtime configuration file. A deployment/composition layer must supply, at minimum:

- Exactly two configured Central identities and their explicit JGroups physical-address mapping, cluster identity,
  authenticated/encrypted transport and node IDs.
- HTTPS bind address, certificates/keys and the TLS `SSLContext`; the HTTPS Agent client must be provided with a
  correctly configured TLS-verifying `HttpClient`. Kybernetes refuses a non-HTTPS Central base URI but does not
  install a trust store.
- The selected PostgreSQL HA writer `DataSource`, a separate direct `DataSource` for each HA member, exact server
  address-to-member mappings, and bounded timeouts/leases. Member identity is not inferred from DNS suffixes.
- Host-local Themis Satellite identity evidence, trust anchors, trusted Themis Central identities, a protected
  Themis control channel, and the settings/clock used to constrain heartbeat and request freshness.
- A current Themis Passport source and explicit role/policy grants. Context registration creates no Role, privilege
  or policy grant. Host identity binding remains separate from Themis operation authorisation.
- An `AgentHealthProvider`, `EssentialServiceEvidenceSource`, `ComponentEvidenceQualifier` and recovery verifier;
  their actual runtime implementations are injected and are not supplied as launchers here.

`CentralEngineSettings` validates the pair, timing relationships and address map. `HostSatelliteSettings` requires
provisioned Satellite identity evidence, trusted Central IDs and positive freshness bounds. The Agent constructor also
accepts Central IDs and a Central heartbeat timeout but currently only validates these values; this `KybernetesAgent`
class does not itself monitor Central peer liveness. The heartbeat timeout parameter's implementation purpose remains
unclear and is recorded as a finding below. Configuration must not be inferred from Maven versions or test defaults.

## HTTP and JGroups contracts

The Central HTTPS server registers these path families; every route is Themis-authorised and request bodies/worker
queues are bounded:

| Path | Methods | Request contract |
| --- | --- | --- |
| `/oam/v1/state` | `GET` | Themis-authorised operational-state read; empty body |
| `/oam/v1/target` | `GET`, `POST` | `GET` returns the operational projection (revision, target ID and requirement outcomes), not original XML. `POST` carries XML with `Content-Type: application/xml`, `Idempotency-Key` and `X-Expected-Revision` |
| `/oam/v1/target/rollback` | `POST` | Exact JSON field `previousRevision` plus the same operation/revision headers; copies retained XML into a new revision |
| `/oam/v1/control/hold`, `/oam/v1/control/recover` | `POST` | Exact JSON field `expectedEpoch`, `Idempotency-Key` header, and Themis Passport; hold/recovery effects are durable and cause-aware |
| `/mesh/v1/register` | `POST` | Exact JSON fields: `operationId`, `solutionName`, `componentConcept`, `instanceId`, `componentId` |
| `/mesh/v1/heartbeat` | `POST` | Exact instance identity fields: `solutionName`, `componentConcept`, `instanceId`, `incarnation` |
| `/mesh/v1/observation` | `POST` | Instance identity plus `componentId`, `capabilities`, `availability`, `observedAt`, `validUntil` |
| `/mesh/v1/deregister` | `POST` | Idempotency key, instance identity and `componentId` |
| `/mesh/v1/service-observation` | `POST` | Instance identity, `componentId`, `serviceId`, `deploymentScope`, `memberId`, `evidenceType`, `functional`, `observedAt`, `validUntil` |
| `/mesh/v1/state` | `GET` | Exact query identity: `solutionName`, `componentConcept`, `instanceId`, `incarnation` |
| `/metrics` | `GET` | Themis-authorised Prometheus text-format operational metrics |

Requests use canonical JSON or the bounded target XML document. JSON objects use exact field sets; unknown fields,
wrong primitive types, oversized frames and malformed values are rejected rather than ignored. The Agent carries its
opaque SignedPassport in `X-Harmonia-Passport`; decoding the envelope does not validate trust, expiry or revocation—
the host-local Themis Satellite does that. Routes additionally bind an Agent Passport identity to the claimed
Calliope component instance and current registration. A server rejection, confirmed acceptance and unresolved remote
outcome remain distinct.

State reads return `sourceCentralId`, target revision/identity, target readiness, `OperationalStatus`, global control
state/epoch, Current-State epoch/authority, read and expiry times, per-requirement outcomes, and essential-service
summaries. The Agent poll response also carries the requested participant incarnation, optional bounded
`PermissionGrant`, and a separate `recoveryVerified` result. Grants name the exact component incarnation, scope,
target/control revisions and issue/expiry times; they contain no policy or Passport claims.

**The current Java HTTP state exchange is not interoperable.** Central emits 16 top-level fields, including
`operationalStatus` and `essentialServices`; `KybernetesHttpStateClient` accepts exactly 14 and excludes those two.
Its closed-schema check rejects current Central responses as `STATE_RESPONSE_INVALID`, latches an integrity hold and
applies neither grant nor recovery proof. The field inventory above describes the producer, not a successfully
exchanged response. No compatibility or successful Java HTTP state poll is established by this candidate.

There is a second recovery limitation if a response with the consumer's expected shape is considered: when a latched
host receives a recovery-verified response containing a new grant, `HostProcessingGate.installGrant` rejects the grant
while the local `SYSTEM_HALT` latch is set. The client then returns without `recoveryVerified`, so
`KybernetesAgent.pollNow` cannot clear the latch. A no-grant response can preserve the proof, but relying on such a
response is not a dependable clearance path. The current 16/14 mismatch prevents the real producer from reaching
either result.

JGroups uses the configured authenticated/encrypted stack, fixed membership and exact physical sender mapping.
Versioned closed `StateChangeNotice`, `ControlDirective` and `PostgresProbeBatch` frames are bounded and checked.
Ordinary state notices only invalidate local caches and cause a PostgreSQL reread; they do not carry authoritative
state or grants. Control directives are protected host instructions but a `SYSTEM_HALT_CLEAR` still requires a
matching current authoritative poll. Probe batches are transient corroborating evidence, not replicated persistence.

The HTTP and JGroups surfaces do not yet implement all accepted interface requirements: there is no representative
Python participant, enforcement-outcome reporting endpoint, equivalent non-Java polling implementation, or
Kybernetes Logging API route. The existing Logging retrieval API remains Echo-owned and has not been duplicated.

## Operational target, state and status

The Administrator supplies XML in namespace `urn:harmonia:kybernetes:operational-target-state:v1`. The bundled XSD
limits documents to 1 MiB at the codec, up to 512 requirements and 512 dependencies per requirement; identifiers
are bounded, minimum instance counts are positive and at most 10,000. Domain validation rejects duplicate
requirements, undeclared dependencies and cycles. External entities, DTD/schema retrieval and content-echoing parse
errors are blocked. The target is complete only to the Administrator's declaration: Synkrisis does not derive
requirements from queues, Pub/Sub, Praxis, Ergon topology or other architecture models.

Activation is Themis-governed and revisioned. Each accepted revision stores the exact XML bytes, SHA-256, actor,
operation identity and optional rollback source. Operation reservation precedes activation; uncertain commits are
resolved against durable idempotency records, not assumed successful or retried blindly. Rollback creates a new
revision with prior accepted content, never overwriting history. Current target selection, control state and registry
observations are read from one repeatable-read PostgreSQL snapshot; the source lease expires and stale data is not a
fallback authority.

These concepts are separate in the current implementation:

| Concept | Current meaning |
| --- | --- |
| Current-State | The observed, registered component and service facts read from the authoritative snapshot, with their epochs, authority and validity. |
| Operational-Target-State | The Administrator-declared XML requirements and dependencies; Synkrisis does not infer extra requirements from topology. |
| Target satisfaction | Synkrisis `SystemReadiness`, calculated from the declared target and qualified Current-State observations. This does not account for global control. |
| Overall `OperationalStatus` | `EssentialServiceAssessor` combines target readiness with required service assessments. It carries but does not inspect `SynkrisisAssessment.controlState`. |
| Host processing permission | A separate bounded grant plus `HostProcessingGate` checks for identity, authority epochs, expiry, restrictions, local readiness and operation-level Themis authorization. |

Accordingly, a satisfied target and healthy required-service assessments can yield `OperationalStatus.OPERATIONAL` while
`HOLD_GLOBAL` or `SYSTEM_HALT` is active. `EssentialServiceAssessor` returns `NO_TARGET` before it evaluates confirmed
service loss. Neither target satisfaction nor overall status grants processing permission. Conversely, an operational
status value does not establish that the current Agent HTTP participant received or accepted a grant.

**AC-7 remains partially implemented.** The evidence registry checks configured observer identity, evidence type,
scope, member, currency and ordering. The assessor returns indeterminate for incomplete/conflicting member evidence,
degraded when some function survives, and unavailable only when two distinct observer IDs each cover every member as
unavailable. Distinct IDs do not establish independent failure domains or sufficient surviving capacity. A same-observer
contradictory equal-time update is rejected while its prior sample remains usable. Registry pruning applies maximum age
on collection, but an assessment expires at the earliest reported `validUntil` and cached reads can reuse that
assessment; the evidence qualification age is not enforced consistently across those paths. `PermissionAuthority`
does not explicitly cap grants by service-evidence expiry, and timely grant withdrawal on service-only changes is
unverified. Echo asynchronous `PENDING` is admission rather than eventual delivery, and this source set has no
production producer for `KYBERNETES_MEMBER_HEARTBEAT`. Essential-service assessment and AC-7 therefore must not be
described as fully operational or as demonstrated live service-wide recovery.

Synkrisis evaluates each declared requirement against current, fresh, verified observations for the exact component
and capability. A required minimum that is absent, unavailable, insufficient or unverified is not satisfied. Declared
dependencies must also be satisfied. `PermissionAuthority` issues a bounded, revision/control-epoch-qualified grant
only from a fresh authoritative projection. The host checks incarnation, state/control epochs, grant expiry, control
restrictions, local readiness and operation-level Themis before admitting work. A lost transport does not extend an
existing grant.

## PostgreSQL schema and authority

Kybernetes owns its PostgreSQL schema in `schema.sql`; it does not use Mneme or Mnemosyne as a data-access shortcut.
The tables are `kybernetes_target_revision`, `kybernetes_target_operation`, `kybernetes_effective_target`,
`kybernetes_control_state`, `kybernetes_control_operation`, `kybernetes_control_cause`,
`kybernetes_component_registration`, `kybernetes_component_observation`, `kybernetes_registration_history`,
`kybernetes_current_state_epoch` and `kybernetes_writer_probe`. They hold immutable target revisions and activation
operations, effective target selection, durable control state and cause/operation history, component registration and
observation rows, registration event history, current state epoch, and a small writer-probe table. Control changes,
cause attribution and idempotency are transactionally
bound. Registry and target mutations use bounded transactions; coherent reads use repeatable read. SHA-256 is checked
before stored target XML is parsed.

`KybernetesCentralEngine.initializeSchemaAndRefresh()` invokes `JdbcTargetRevisionStore.initializeSchema()` during
startup. The installer executes bundled DDL statements separately with auto-commit and seeds missing singleton rows.
Therefore the runtime database identity needs DDL privileges at startup; a failure can leave earlier statements
installed and requires a later retry/reconciliation. This actual startup behavior conflicts with historical
`JdbcTargetRevisionStore` guidance that production should pre-provision schema through a database-owner path. No
deployment-owned migration or privilege separation procedure is implemented here. This documentation records the
existing behavior and does not decide which schema-provisioning model should replace it.

The authoritative connection must select the current HA writer, pass role checks and match the exact mapped member
identity. A process-local `PostgresTimelineFence` rejects rollback below its monotonic observed timeline and
contradictory claims of two writable members. Direct probes test member reachability, role, timeline, readability and
a rollback-only writer operation. The two-second query bounds start only after `DataSource.getConnection()` returns;
connection-acquisition bounds depend on the supplied DataSource. An acquisition `SQLException` becomes unreachable /
`UNKNOWN` evidence. `DatabaseMemberEvidence.qualifiedUnavailable` accepts such evidence, so two observers with a
shared configuration or connection failure can satisfy pair-loss coverage without proving the HA members themselves
are lost. Pair-loss qualification also checks scope, freshness, observer coverage and surviving-member function, but
does not distinguish these common probe failures from member loss. This is a known qualification limitation, not a
confirmed outage; one functional survivor is degradation, not a global halt.

## Echo, Themis, Kleio and observability boundaries

Echo remains Logging owner. `KybernetesEchoOperationalObserver` maps typed Echo outcomes to bounded service
observations without copying payloads or taking over delivery policy. It coalesces only the newest pending result per
path and reports asynchronously through the injected Agent boundary. Synchronous acceptance is evidence for that
path; asynchronous `PENDING` means admission only, not eventual Central delivery. Persistence commit is assessed
separately. Viewer evidence is advisory. `KYBERNETES_MEMBER_HEARTBEAT` has a service mapping but this source set has
no production producer establishing control-plane function across surviving members.

Themis owns authentication and authorisation. Host-local Satellite decisions are enforced at route and host boundaries;
known denial/revocation is fail-closed. Kleio owns AuditEvent capture and durable audit records. Kybernetes contains
no Kleio persistence/API integration and must not treat a Themis heartbeat, a successful log, or a control-cause row
as proof that a mandatory AuditEvent was durably captured. The six mandatory audit-capture causes remain unresolved
because Kybernetes has no qualified current observation of capture-function success. The cause enum's
`AUDIT_CAPTURE_CONTRACT_ABSENT` name is historical and does not claim that Themis or Kleio lacks a recovery
declaration. Operational recovery is distinct from acknowledgement of an individual AuditEvent; no competing audit
mechanism is present.

Metrics are observational and contain bounded aggregate labels. The metric named
`kybernetes_service_evidence_current` currently reports the assessment's `authoritative` flag, not a separate
`isCurrentAt(now)` result. Its name must not be read as proof of live evidence freshness. HTTP error mapping avoids
raw exceptions and payloads; the present code does not establish a complete PHI-safe diagnostic/Logging integration
or Kleio audit conformance.

## Startup, shutdown and recovery behavior

- Central opens protected mesh/HTTPS before PostgreSQL refresh so control reception can remain available through
  database trouble. It starts reconciliation and direct-probe workers, initializes the target schema and reads a
  fresh authoritative snapshot. Failed refresh invalidates the local cache; stale cached state is never returned as
  authority. Close stops listeners/workers and discards local cache only.
- The Agent registers before starting its state-notice channel and periodic heartbeat, observation and permission
  polling. It can continue only under the last valid, unexpired grant while isolated; known local hold, HALT, Themis
  revocation or integrity failure take precedence. A notice triggers an HTTP poll. A replacement incarnation retains
  host restrictions and needs new authority. Reconnection does not reuse an old grant. Because registration precedes
  the channel and depends on Central registration state, database-independent cold joining and missed-decision
  catch-up are not demonstrated; process-local halt epochs are not reconstructed after restart.
- `HOLD_GLOBAL` is persisted in PostgreSQL and records attributed causes with epochs. Repository-authority causes
  can recover only from current Themis readiness evidence requested after the cause. The six audit-capture causes and
  unknown causes remain unresolved; an un-attributed global hold remains unresolved. The timed Satellite evidence is
  only Themis participation, not sufficient cause-specific recovery evidence. Clearing the operational restriction
  does not acknowledge or repair an individual audit event.
- PostgreSQL pair-loss `SYSTEM_HALT` uses the independent in-memory coordinator and protected mesh, not a PostgreSQL
  write. The existing clear method is not invoked from production Central composition; successful database recovery
  alone therefore does not clear that halt or requalify hosts. This differs from the accepted automatic restoration
  outcome and is an outstanding implementation correction. The JDBC recovery verifier rejects an active independent
  halt, and no production path independently advances the recovered epoch when the halt itself made no database write.
  Central grant issuance is not fenced by the independent halt: once writer reads resume, an otherwise eligible host
  may be offered NORMAL authority while the halt remains active. This offer is not consumed by the current Java Agent
  because of the separate HTTP response-shape mismatch, but the issuance gap remains.
- Local SYSTEM_HALT clearance also has a host-side deadlock: while the latch is set, a grant-bearing recovery poll is
  rejected by `installGrant`, which causes the HTTP client to drop `recoveryVerified`; `KybernetesAgent.pollNow` then
  cannot clear the latch. A no-grant response can preserve proof, but is not dependable. Successful publication does
  not prove recipient confirmation; a failed clear replaces the pending halt frame before sending, so the former
  non-confirmed-loss branch cannot reconfirm that frame.
- Recovery after repeated loss, concurrent cause reassertion, missed/reordered clear notices and recipient catch-up is
  not demonstrated end to end; successful publication is not proof of convergence.
- Halt epoch checks are local only. A matching same-epoch confirmation refreshes the receipt-time continuation window;
  the receiver does not validate directive issuance age/sequence, guarantee replay resistance across restart, or
  reconstruct the in-memory latch on restart. Transport replay guarantees remain unverified.
- PostgreSQL member-query timeouts do not bound connection acquisition; acquisition failures can be treated as
  qualified unavailable evidence by the pair-loss logic, as described above.
- There is no named `HOLD_LOCAL` enum value, wire directive, or Central endpoint. `ControlState` contains only
  `NONE`, `HOLD_GLOBAL` and `SYSTEM_HALT`. The Agent's `HostProcessingGate` independently tracks local readiness,
  rejoin fencing, transport loss, Themis revocation, integrity failure and the per-host SYSTEM_HALT latch; these
  local conditions are not a distributed `HOLD_LOCAL` state.

## Tests and verification infrastructure

The Maven reactor has 4 modules: `kybernetes-api`, `kybernetes-host`, `kybernetes-agent` and
`kybernetes-central`. The API, host, Agent and Central modules contain unit/component tests; Central also contains
`*LiveIT` Testcontainers tests for PostgreSQL, HA failover and live host-local Themis/Keycloak. Failsafe is configured
to run those `LiveIT` cases during `verify`; they require the applicable container runtime and external test services
and are not part of a documentation-only check unless explicitly invoked.

Run the non-disruptive Kybernetes reactor tests with Java 21:

```bash
mvn test -pl kybernetes/kybernetes-api,kybernetes/kybernetes-host,kybernetes/kybernetes-agent,kybernetes/kybernetes-central -am
```

The maintained `Kybernetes Test Plan 000.003` identifies additional two-Central/two-Agent, live PostgreSQL HA,
JGroups, Themis, Echo, host-enforcement, Python participant, System and solution-wide regression obligations. Unit
tests or passing module tests do not discharge those integration/System gates. No deployment cleanup instructions
are given because no launcher or deployment environment is implemented.

## Known gaps and documentation findings

The implementation is a reviewable but unaccepted Candidate 002 under pending HCRL `software-0.0.2/001`; this
documentation does not close its outstanding acceptance criteria. Confirmed findings preserved for Solution Architect
review include:

1. `DatabaseIndependentHaltCoordinator.clearAfterVerifiedRecovery` has no production call site; pair-loss recovery
   clearance is not wired. The JDBC verifier rejects the active independent halt, no independent epoch-advance path
   is wired, and host-side grant rejection can prevent the Agent from consuming recovery proof.
2. The six audit-capture causes remain unresolved because there is no qualified Kybernetes observation of current
   capture-function success; this is not a claim that Themis or Kleio lacks a recovery declaration. Unknown causes
   remain fail-closed. Operational recovery does not acknowledge an individual AuditEvent.
3. Async Echo `PENDING` currently counts as functional admission; eventual delivery is not observed. The
   `KYBERNETES_MEMBER_HEARTBEAT` mapping has no production producer.
4. `kybernetes_service_evidence_current` reports the authority flag, not current freshness.
5. Central/Agent launchers, reproducible deployment, HTTP non-Java participant, enforcement-outcome reporting and
   the Kybernetes Logging route are absent.
6. `/oam/v1/target` `GET` returns a derived state projection rather than the accepted XML/complete declared target;
   the immutable target-read operation does not expose retained source content.
7. Central startup automatically executes schema DDL, requiring runtime DDL privileges despite older store guidance
   recommending deployment-owner pre-provisioning.
8. Agent Central IDs/heartbeat timeout are validated constructor inputs but do not cause peer-liveness evaluation in
   `KybernetesAgent`.
9. `HostLocalThemisAuthorisationLiveIT` has a display name suggesting automatic clearance after Themis integrity
   restoration; the audit-capture scenario actually verifies that heartbeats do not clear the hold. The test itself
   has not been changed in this documentation assignment.
10. The requested `HOLD_LOCAL` behavior has no named enum, wire directive or Central operation; local host-gate
    restriction flags are the implementation boundary, so no distributed HOLD_LOCAL transition is demonstrated.
11. The Central state response has 16 top-level fields while the Java Agent parser requires exactly 14; the additional
    `operationalStatus` and `essentialServices` fields cause an integrity rejection. The Java HTTP participant is not
    currently interoperable with this producer.
12. `OperationalStatus` ignores global control state, `NO_TARGET` precedes service-loss assessment, and `OPERATIONAL`
    can coexist with a hold. AC-7 remains partial: observer independence, surviving capacity, evidence-age consistency,
    service-expiry grant withdrawal and end-to-end service recovery are not demonstrated.
13. The `EssentialProcessingPermission` method-reference adapter is not installed in production. If used with the
    common Themis Central gate, one Boolean does not differentiate routine repository, Passport or Role operations
    from narrowly essential work; `NORMAL` host scope also admits ESSENTIAL work, and designation can remain stale
    after a newer authority or no-grant decision.
14. `ControlDirective` validates ranges/syntax but not monotonic receiver order or freshness; same-epoch confirmation
    can refresh local receipt time. `PostgresMemberProbe` does not bound `DataSource.getConnection()` acquisition, and
    acquisition failures can contribute to a pair-loss assessment without proving member loss.

The four production Java sources now over 500 lines (`HostProcessingGate`, `KybernetesHttpStateClient`,
`JdbcCurrentStateStore`, `JdbcTargetRevisionStore`) are documented in place under the explicit Solution Architect
exception recorded for this assignment. Decomposition remains deferred; no implementation refactor was performed.
