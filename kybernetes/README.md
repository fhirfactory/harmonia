<!-- Copyright (c) 2026 Mark Hunter. SPDX-License-Identifier: GPL-3.0-or-later -->

# Kybernetes Control Plane (BL-0013, software-0.0.2 Candidate 003)

## BL-0015 control plane changes

The current host verifies fourteen contexts. The additional context
`kybernetes.themis-integrity.report` requires an explicit complete
`KybernetesOperationalState` FORWARD privilege at each boundary. Provision
the Themis principal, instance, member, scope and trusted destination
independently. Preserve the other thirteen registrations and their rights.
Neither an unrestricted historical grant nor OAM authority supplies reporting rights.

Themis hosts bind the reporting sink to a private persistent directory
(mode 0700), stable dedicated key and verified observations. Keep this
directory separate from the audit journal. A replacement must recover
the same records under exclusive custody. Never renew a stale observation
on restart. Use protected native unicast or HTTPS POST
`/mesh/v1/themis-integrity`. Only a matching authenticated handling receipt
can resolve delivery. Kybernetes alone owns control and recovery.
The deployment must still verify actual enforcement at participating hosts.

------- Legacy Content - Superseded ------- Start ------
Superseded by:
[Architecture 1.1.46 DR-6](../enterprise-architecture/design/register/1.1.46/hcrl-1.1.46-001.complete.md#dr-6)
and [Architecture 1.1.47 DR-1](../enterprise-architecture/design/register/1.1.47/hcrl-1.1.47-001.complete.md#dr-1)
---------------------------------------------------------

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

------- Legacy Content - Superseded ------- Finish ----

## Recovery (evidence-verified, cause-specific, with verification limits)

`ControlStateRecoveryMonitor` attempts durable PostgreSQL control-state recovery after an authoritative refresh. A
clear is submitted only when `CompositeRecoveryVerifier` and the cause-specific verifier accept current evidence, and
it is bound to the verified snapshot epoch. If a later restriction advanced that epoch, PostgreSQL rejects the clear
as stale. `POST /oam/v1/control/recover` (requires `GLOBAL_RECOVERY`) requests the same verification immediately; it
cannot bypass missing or contradictory evidence. Database-independent `SYSTEM_HALT` recovery is separately attempted
by `DatabaseIndependentHaltRecovery` from both Central refresh and probe cycles; it preserves durable holds/causes and
clears only the transient halt after its independent recovery checks. Multi-Central restart, race, and recipient
convergence behavior remain unverified.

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
| Mandatory audit capture | `THEMIS_PASSPORT_AUDIT_UNAVAILABLE`, `THEMIS_PASSPORT_REVOCATION_AUDIT_UNAVAILABLE`, `THEMIS_ROLE_ASSIGNMENT_AUDIT_UNAVAILABLE`, `THEMIS_ROLE_ASSIGNMENT_RESULT_AUDIT_UNAVAILABLE`, `THEMIS_REPOSITORY_AUDIT_UNAVAILABLE`, `THEMIS_REPOSITORY_AUDIT_UNCONFIRMED` | A functional outcome is reported only when the capture's starting and completed control-decision epochs match; a changed or unavailable epoch suppresses positive evidence. The fixed `mandatory-audit-capture` path and post-assertion epoch check still do not identify the original operation/cause scope or prove that one shared functional observation covers every affected audit failure domain. |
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
separate transient path: it publishes `SYSTEM_HALT` without PostgreSQL, refreshes the issue time on continued
confirmation while retaining the halt epoch, and re-publishes a pending clear for recipient catch-up. Verified
recovery is wired through the Central recovery loop, but a successful publish is not confirmation that each recipient
applied the halt or clear. The halt remains process-local; restart reconstruction, concurrent halt/hold races, missed
directives, and multi-host convergence are not established by focused tests.

The independent clear checks newer control state, non-regressing Current-State and post-halt verification. The
Themis-to-Kybernetes handoff remains incomplete: the local Passport path contains signal-delivery failure, the sink
rejects a requested `SYSTEM_HALT`, and a valid `HOLD_GLOBAL` is persisted before notification is attempted. No
standalone cross-process handoff or recoverable delivery outcome is demonstrated. Such an outcome remains unresolved
and must not be reported as a confirmed global outage or successful durable handoff.

**Audit-event acknowledgement and operational recovery are different.** `MandatoryAuditCapture` confirms an
individual occurrence. A missing acknowledgement can block the affected obligation or leave its effect uncertain,
but it does not by itself prove logical service loss. The capture observer now brackets its result with the control
epoch and rejects evidence spanning an epoch change; the remaining gap is precise attribution from the original
failure and affected operation scope to a genuinely restorative functional observation. It is not that Themis or
Kleio must declare recovery. Clearing an operational restriction cannot acknowledge an earlier AuditEvent,
undo a revocation, or authorise retry of an uncertain operation. Themis retains security ownership, Kleio retains
AuditEvent capture and durable audit ownership, and Kybernetes retains operational status and recovery. AX-07's narrow
essential bootstrap/recovery journal supports operational continuity with later Kleio reconciliation; it is not a
durable audit store, a substitute capture function or an alternative owner.

`ThemisIntegrityRestorationEvidence` contributes only time-bounded host-local Satellite participation for a
restriction epoch. Under DR-8.3 it is not sufficient by itself to resolve an audit cause or establish complete
operational recovery; the verifier still requires cause-specific evidence.

Central and the Java Agent use the same closed 16-field state-response contract; no seventeenth field is defined.
A current withdrawal fences grants issued at or before the negative observation. A genuinely later
grant at the same tuple can qualify again. Recovery proof remains distinct from permission: a matching current clear directive and
authoritative recovery response are required before the halt latch clears, and the Agent polls again to acquire a
fresh grant. These code paths have focused tests; the multi-host recovery sequence remains unverified.

## Essential processing during restrictions (DR-8.2)

- **Designation.** A participant is an essential provider only when the active Operational-Target-State declares
  its component with capability `essential` and the participant advertises it. `PermissionAuthority` marks such
  grants `essentialDesignated` (new grant wire field).
- **HOLD_GLOBAL and durable SYSTEM_HALT.** Only satisfied essential providers receive a grant, and only of
  `ESSENTIAL` scope. `HostProcessingGate` admits only `ESSENTIAL` work.
- **SYSTEM_HALT without PostgreSQL.** A designated host keeps `ESSENTIAL` work only while authenticated halt
  directives keep confirming the latched halt within `maximumGrantLifetime`. The coordinator re-publishes an active
  halt with a fresh issue time on probe cycles, including when pair loss is no longer confirmed. Verified automatic
  clearance is wired through the recovery loop, which then requires a fresh host poll/grant; distributed recovery and
  rejoin remain unverified.
  HostAuthorityState clears designation on a changed authority tuple, accepted no-target result,
  applied withdrawal or new incarnation. Themis revocation separately invalidates the grant.
  Distributed expiry and rejoin still require verification.
- **Precedence.** Ordinary work is always refused. Themis revocation, the Kybernetes integrity latch, local
  readiness and the Themis decision are evaluated first.
- **Themis Central integration.** `EssentialProcessingPermission` remains an adapter, not a demonstrated production
  binding between Themis Central operations and host processing permission. The reviewed `CentralAssembly` discovers
  a permission provider with a deny fallback; no production registration of this adapter was found. Kybernetes grants
  and Themis security decisions remain separate controls, and the missing binding is not solved by a generic bypass.
- **Restricted scope.** The adapter exposes separate normal and essential suppliers.
  Themis CentralManagementEndpoint requires essential permission for snapshot reads and Passport
  renewal and revocation. Repository load, issue, Role changes and assignments use the ready gate.
  Readiness separately checks operational authority or a withheld deployment assertion.
  These distinctions leave production binding, narrow designation and database-independent
  essential recovery open. A normal grant admitting essential work cannot prove designation.
- **Remaining boundary.** Under PostgreSQL pair loss, Themis-authorised OAM reads depend on Satellite currency and
  Themis denials take precedence. The internal Kybernetes halt control, probes, re-confirmation and recovery
  evaluation do not themselves establish Themis policy or AuditEvent capture.

## Runtime provisioning and validation boundaries

- Hosts obtain and renew Passports through Themis's existing `JGroupsCentralManagementClient` (`PassportAuthority`)
  using deployment-provisioned identity evidence. Kybernetes validates and consumes that authority; it does not mint
  Roles, privileges or Passports.
- The CentralEngine binds `ThemisCentralReadinessProbe` to `JGroupsCentralManagementClient#readiness` with its own
  Passport. Deployment must grant its Role the existing `themis.central.readiness` context and configure trusted
  Themis members; runtime readiness checks do not provision those grants or identities.
- Java Central/Agent launchers, deployment templates and the Python HTTP participant exist. They are executable
  composition examples, not proof of production provisioning or of the complete distributed acceptance campaign.

## Runtime composition and lifecycle as implemented

`kybernetes` is a Maven aggregator, not a single executable distribution. `KybernetesCentralEngine` and
`KybernetesAgent` are assembly APIs, and their Java launcher classes bind validated properties files. The checked-in
deployment files are examples, not a production image, orchestrator or complete environment-specific deployment.
Constructor arguments remain programmatic integration requirements when the assembly APIs are embedded directly.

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

------- Legacy Content - Superseded ------- Start ------
Superseded by:
[Architecture 1.1.46 DR-6](../enterprise-architecture/design/register/1.1.46/hcrl-1.1.46-001.complete.md#dr-6)
and [Architecture 1.1.47 DR-1](../enterprise-architecture/design/register/1.1.47/hcrl-1.1.47-001.complete.md#dr-1)
---------------------------------------------------------

The host module composes the existing host-local Themis Satellite and validates the 13 operation contexts against the
release-governed Themis vocabulary before that Satellite is used. It supplies host-trusted request facts and the
deployment-provisioned Passport-to-instance binding. The launchers construct the host integration but do not create
an alternate PDP; Themis Central retains policy management and Passport issuance, renewal and revocation.

------- Legacy Content - Superseded ------- Finish ----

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

Central and the Java Agent use the same closed 16-field state-response contract, including `operationalStatus` and
`essentialServices`; the contract does not define a seventeenth field. State application binds the response source to
the endpoint that answered. Expired, rejected or withdrawn grants fence normal permission at the corresponding
authority tuple, so an older or same-tuple positive response cannot reinstate it. Recovery proof remains distinct from
permission: clearing a halt requires the matching current directive and authoritative recovery response, followed by a
fresh permission poll.

JGroups uses the configured authenticated/encrypted stack, fixed membership and exact physical sender mapping.
Versioned closed `StateChangeNotice`, `ControlDirective` and `PostgresProbeBatch` frames are bounded and checked.
Ordinary state notices only invalidate local caches and cause a PostgreSQL reread; they do not carry authoritative
state or grants. Control directives are protected host instructions but a `SYSTEM_HALT_CLEAR` still requires a
matching current authoritative poll. Probe batches are transient corroborating evidence, not replicated persistence.

The Python participant exercises the same 16-field contract and local normal-work gate, but is a contract participant,
not an application processor or a substitute for Themis operation authorization. A general enforcement-outcome
reporting endpoint and native Java CP-Mesh API parity still require acceptance-campaign evidence. Kybernetes does not
duplicate an Echo Logging retrieval route; the existing retrieval interface remains Echo-owned.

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
`HOLD_GLOBAL` or `SYSTEM_HALT` is active. A confirmed unavailable required service takes precedence over `NO_TARGET`;
when no such loss is established, target absence remains distinct from service incompleteness. Neither target
satisfaction nor overall status grants processing permission. Conversely, an operational status value does not
establish that the current Agent HTTP participant received or accepted a grant.

**AC-7 has focused implementation checks; live service-wide verification remains outstanding.** The evidence registry
checks configured observer identity, evidence type, scope, member, currency and ordering. An equal-time contradiction
remains indeterminate until a strictly newer observation arrives; replaying either conflicting sample cannot restore
availability. Assessments are bounded by reported validity and configured maximum age; `PermissionAuthority` caps
grants by the earliest required-service expiry. The required-service set includes payload-free `audit-capture` outcomes
and Central self/peer heartbeat evidence. The assessor distinguishes incomplete/conflicting evidence, degraded
survivors and corroborated unavailability, but observer identity alone does not prove independent failure domains or
sufficient capacity. Echo asynchronous `PENDING` is admission only, not delivered function; only a delivery outcome
can support that functional claim. Focused tests do not establish service-wide recovery.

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
identity. A process-local `PostgresTimelineFence` rejects rollback below its monotonic observed timeline, contradictory
claims of two writable members, non-authoritative samples, and evidence that has expired by writer-use time. Direct
probes test member reachability, role, timeline, readability and a rollback-only writer operation. The two-second query
bounds start only after `DataSource.getConnection()` returns; connection-acquisition duration still depends on that
DataSource. Only JDBC SQLState class `08` qualifies an acquisition failure as established connection loss; credential,
configuration and unknown failures remain non-authoritative and cannot prove HA-pair loss. The timeline high-water mark
is process-local, however, so promotion/partition exclusivity across Central restart and durable former-primary fencing
remain unproven. A functional survivor is degradation, not global halt.

## Echo, Themis, Kleio and observability boundaries

Echo remains Logging owner. `KybernetesEchoOperationalObserver` maps typed Echo outcomes to bounded service
observations without copying payloads or taking over delivery policy. It coalesces only the newest pending result per
path and reports asynchronously through the injected Agent boundary. Synchronous acceptance is evidence for that
path; asynchronous `PENDING` is admission only and is not reported as successful delivery. Persistence commit is
assessed separately. Viewer evidence is advisory. Central self/peer `KYBERNETES_MEMBER_HEARTBEAT` evidence remains
bounded by authenticated observations and current registration. Focused mapping tests do not establish live service
quorum, capacity or recovery after impairment.

Themis owns authentication and authorisation. Host-local Satellite decisions are enforced at route and host boundaries;
known denial/revocation is fail-closed. Kleio owns AuditEvent capture and durable audit records. Kybernetes contains
no Kleio persistence/API integration and must not treat a Themis heartbeat, a successful log, or a control-cause row
as proof that a mandatory AuditEvent was durably captured. Kybernetes models mandatory-capture function as a required
service and provides a payload-free observer wrapper around the actual capture call. The wrapper samples the control
epoch before and after the call and suppresses evidence if the decision changed or either read fails. The report carries
the fixed `mandatory-audit-capture` path; the Central route revalidates it against authoritative state. This does not
bind the original failure to an exact affected operation/cause scope or prove a shared observation restores every
failure domain. Missing, stale, conflicting, unauthoritative, wrong-epoch or unavailable evidence keeps recovery
blocked. The observation establishes operational availability only, never acknowledgement of an earlier AuditEvent,
reversal of a mutation, or authorisation to retry it. Production Kleio remains deferred to
`software-0.0.3`; live evidence and final integration verification remain due.

Metrics are observational and contain bounded aggregate labels. `kybernetes_service_evidence_current` is recalculated
against the injected trusted Clock for each scrape; it is a time-freshness indicator, not proof of functional delivery
or recovery. Agent and Central lifecycle paths emit fixed diagnostic event codes through `System.Logger`, without
exception content. Full integration with Echo's governed Logging delivery/retrieval, independent Local-Logger behavior,
complete PHI conformance, and Kleio audit conformance remain to be demonstrated.

## Startup, shutdown and recovery behavior

- Central opens protected mesh/HTTPS before PostgreSQL refresh so control reception can remain available through
  database trouble. It starts reconciliation and direct-probe workers, initializes the target schema and reads a
  fresh authoritative snapshot. Failed refresh invalidates the local cache; stale cached state is never returned as
  authority. Close stops listeners/workers and discards local cache only.
- The Agent registers before starting its state-notice channel and periodic heartbeat, observation and permission
  polling. It can continue only under the last valid, unexpired grant while isolated; known local hold, HALT, Themis
  revocation or integrity failure take precedence. A notice triggers an HTTP poll. A replacement incarnation retains
  host restrictions and needs new authority. A rejected registration is re-established before work resumes; rejoin
  does not reuse an old-incarnation grant. A failed notice-channel start is reported as `DEGRADED` while HTTPS polling
  continues. Database-independent cold joining, missed-decision catch-up and halt reconstruction after process restart
  are not demonstrated.
- `HOLD_GLOBAL` is persisted in PostgreSQL and records attributed causes with epochs. Repository-authority causes
  require current Themis readiness evidence requested after the cause. Audit-capture causes now require the separate
  post-assertion service outcome described above; unknown causes and un-attributed global holds remain unresolved.
  Timed Satellite evidence proves only Themis participation. Clearing operational restriction does not acknowledge or
  repair an individual audit event.
- PostgreSQL pair-loss `SYSTEM_HALT` uses the independent in-memory coordinator and protected mesh, not a PostgreSQL
  halt write. Verified recovery is invoked from refresh and probe cycles; a failed publication retains/retries the
  control frame, and the halt epoch stays stable while fresh issue times refresh host confirmation. The halt remains
  process-local and is not reconstructed after restart; recipient convergence, concurrent halt/hold races, missed
  restrictions/clearance and live distributed recovery still require verification. A durable restriction or active
  cause cannot be cleared by the independent recovery operation.
- The Agent preserves valid recovery proof even when a grant-bearing response is rejected by a latched host. It clears
  only the matching halt from an authoritative response, then performs a new poll; the first grant is never reused.
  Halt confirmations require strictly newer recent source issue times, so an exact delayed duplicate cannot renew the
  bounded continuation window. Each behavior has focused tests; live host restoration remains due.
- Recovery after repeated loss, concurrent cause reassertion, missed/reordered clear notices and recipient catch-up is
  not demonstrated end to end; successful publication is not proof of convergence.
- Halt epoch checks are local only. Initial directives and confirmations require a recent, strictly newer source issue
  time, preventing duplicate timestamps from extending the continuation window. The latch remains process-local and
  is not reconstructed across restart; transport replay resistance across restart remains unverified.
- PostgreSQL member-query timeouts do not bound connection acquisition; acquisition failures can be treated as
  qualified unavailable evidence by the pair-loss logic, as described above.
- There is no named `HOLD_LOCAL` enum value, wire directive, or Central endpoint. `ControlState` contains only
  `NONE`, `HOLD_GLOBAL` and `SYSTEM_HALT`. The Agent's `HostProcessingGate` independently tracks local readiness,
  rejoin fencing, transport loss, Themis revocation, integrity failure and the per-host SYSTEM_HALT latch; these
  local conditions are not a distributed `HOLD_LOCAL` state.

## Runnable process launchers

`KybernetesCentralApplication` and `KybernetesAgentApplication` are Java process entry points under their respective
modules' `launch` packages. Each takes one absolute UTF-8 properties-file path, validates its deployment topology and
secret-file permissions, starts owned resources, emits bounded `KYBERNETES_*_STATUS` markers, and closes listeners,
JGroups channels, the host-local Themis Satellite, and the optional Echo observer on shutdown. Example properties,
TLS/JGroups/Passport provisioning rules, and process commands are in `deployment/kybernetes/README.md`.

The Central launcher expects an existing HA-selected PostgreSQL writer endpoint plus direct endpoints for the two
independently probed members. It does not start PostgreSQL, a Themis Central, Echo, a CA, or a new transport service.
It connects to configured Themis Central management members for current readiness verification. The existing
`ControlSignalSink` is exposed through `CentralRuntime.themisControlSink()` for same-process composition; no
inter-process Themis-to-Kybernetes signal transport is defined or inferred by this candidate.

The Agent launcher runs the existing host-local Themis Satellite and closes processing by default. Hosted normal work
requires a host-packaged `KybernetesAgentProcessingPolicy` `ServiceLoader` provider that uses already governed
host-owned contexts and independently sourced time/location facts; no Kybernetes context or grant is created by the
launcher. Local readiness is a fresh owner-only `AVAILABLE` marker, not a persistent file-exists flag. Embedding hosts
can attach the optional `KybernetesEchoOperationalObserver` returned by
`AgentRuntime.echoOperationalObserver()` to their existing Echo runtime. The standalone process does not start an
application Echo service itself. A separate Echo-operation Passport supplier and the existing local Themis PEP are
exposed for host-owned Echo composition; the Echo service identity is distinct from CP-Mesh registration identity.

The standard-library Python example demonstrates verified HTTPS registration, heartbeats, observations, state polling,
active-Central retry, source/identity-bound authority ordering, re-registration and a local operation-admission counter.
The counter demonstrates the participant's normal-work PEP decision; it does not execute application work and does not
replace a host-local Themis PEP. The participant caps server grants with a 30-second local permission lease.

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
tests do not discharge those integration/System gates. `KybernetesDistributedControlPlaneLiveIT` now provides a
bounded Testcontainers/child-JVM proof for the explicitly listed process and protocol paths below; it does not establish
production endpoint provisioning, deployment readiness, or completion of the full System Test Plan.

Run the bounded distributed process proof with Java 21 and a working Docker-compatible container runtime:

```bash
mvn -pl kybernetes/kybernetes-central -am \
  -Dit.test=KybernetesDistributedControlPlaneLiveIT \
  -Dfailsafe.failIfNoSpecifiedTests=false verify
```

## Candidate 003 review status

Candidate 003 final-6 awaits [qualified acceptance review](../enterprise-architecture/design/review/software-0.0.2/hcrl-software-0.0.2-001.pending.md#dr-9).
Use the [open issues and restrictions](../enterprise-architecture/design/evidence/software-0.0.2/001/after/kybernetes-outstanding-issues.md)
when planning development. No production reliance is supported. Corrections include fresh sustained-halt
confirmations, cause-epoch-bound audit outcome evidence, qualification of PostgreSQL acquisition failures, current
writer-use freshness checks, equal-time service-conflict retention, async-delivery classification, Python participant
enforcement, bounded HTTP response-body reads, and static operational diagnostic codes. Their focused tests and
solution-wide evidence must be reported against the exact submitted source patch.

The following requirements remain to be established by the Candidate 003 evidence package; implementation presence or
focused unit tests alone do not count as completion:

- **F1/F2:** Audit evidence still lacks exact operation/cause scope and shared-failure-domain proof. Sustained halt
  confirmation is refreshed, but restart reconstruction, missed restrictions/clearance, recipient application, and
  multi-host automatic recovery have not been established here.
- **F3/F5/F6:** Production Themis Central binding for restricted essential operations, coherent startup across active
  Central peers, and fresh-incarnation behavior through total control-plane outage still require implementation and integration work.
- **F4:** Java and Python decision ordering, re-registration and local processing enforcement have focused regressions;
  the 16-field contract is unchanged. Cross-runtime distributed lifecycle and all authority-source cases remain to be
  verified.
- **F7/F8:** SQLState qualification and writer-use evidence expiry are implemented. The writer high-water mark remains
  process-local, connection acquisition is not bounded by the query timeout, and live HA promotion/pair-loss plus
  functional-service impairment/recovery remain unverified.
- **F9/F10:** Standalone Themis signal delivery and full native Java mesh operations remain unimplemented.
  Echo integration, independent Local-Logger continuation and governed retrieval/privacy assurance remain incomplete.
- **F11:** The final-5 regression and final-6 focused fixture rerun have distinct evidence.
  Full candidate verification, THEMIS-RECOV-0004 and LOGGING-SYSTEM-0002 remain open.
- `HostProcessingGate`, `JdbcCurrentStateStore` and `JdbcTargetRevisionStore` were decomposed into cohesive host
  authority/decision and caller-transaction query components. Their current production sources are each below the
  500-line guidance; the split remains subject to ordinary independent maintainability review.
