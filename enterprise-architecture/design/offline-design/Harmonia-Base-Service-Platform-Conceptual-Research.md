<!-- Copyright (c) 2026 Mark Hunter. SPDX-License-Identifier: GPL-3.0-or-later -->

# Harmonia Base-Service Platform — Conceptual Research

## 1. Executive Summary

Pegacorn used the same JGroups machinery to join several independently named service groups, observe each group's members and call a selected peer. Audit, metrics and topology used that machinery for different work. The useful idea is to share the mechanics of participating in a group while each service decides who can serve a request, what a reply means and how to recover when an outcome is uncertain. [Channel setup][channel-start] · [Service group names][names] · [Audit calls][audit-rpc] · [Topology calls][topology-rpc]

**Proposed minimum.** Use JGroups for three common responsibilities wherever a subsystem already needs it: configure and manage participation in its own communication domain, expose that domain's membership observations and current peer addresses, and support bounded exchanges with selected peers. Service owners interpret those observations and exchanges. The first consumer can use these capabilities in its existing delivery work. Broader sharing can follow demonstrated common needs, with internal implementation choices left to Junie.

This is a standalone offline study. **Observed** identifies code evidence, **Inferred** identifies conclusions drawn from it, and **Proposed** identifies possible Harmonia applications. The Pegacorn sources are historical research evidence. The study used static inspection of selected files from `feature/petasos-version-1.5` at commit `e01624aaa90f74b8797fa9961480cd8e888dde27`. Production availability, performance and recovery behaviour were outside the evidence available from those files. [Pegacorn snapshot][snapshot]

## 2. Observed Design Concepts

### Named groups and channel lifecycle

**Observed.** The common channel setup loads a protocol stack from a supplied file, assigns a channel name, suppresses receipt of its own messages, installs an RPC dispatcher and membership listener, then connects to a supplied group name. Audit, OAM metrics and topology select their own stack configuration and use `Petasos.Audit`, `Petasos.Metrics` and `Petasos.Topology`, respectively. That gave each service its own view of the participating peers while reusing the mechanics of opening a channel. [Channel setup][channel-start] · [Group names][names] · [Audit stack][config-audit] · [Audit group][audit-cluster] · [Metrics endpoint][config-metrics] · [Topology endpoint][config-topology]

### Discovery and address resolution

**Observed.** The inter-zone repeater starts distinct JGroups `GossipRouter` instances for several services, including topology, metrics and audit, in the same repeater runtime. Each receives a host and port from the YAML deployment configuration. The endpoint code supplies stack filenames. The inspected branch provides no corresponding client stack files to establish the deployed discovery protocol, failure-detector settings, security configuration or router redundancy. [Router configuration][gossip-config] · [Router startup][gossip-repeaters] · [Channel setup][channel-start]

**Observed.** A logical channel name includes site, zone, subsystem, function and an instance qualifier. Address lookup scans the current view and resolves the name to a JGroups address. The audit path narrows the view by a substring match on the parsed subsystem name and selects the first resulting address. **Inferred.** A caller can rediscover peers as the group changes. The suitability of a peer remains a separate service decision. Substring matching and positional selection can choose a peer whose label matches while its readiness or role differs from what the caller expected. [Name construction][names] · [Address lookup][channel-address] · [Subsystem matching][adapter-selection] · [Audit target selection][audit-selection]

### RPC dispatch and service replies

**Observed.** A dispatcher invokes named Java methods on an addressed peer. The probe, audit and metrics examples use unicast `GET_FIRST` with a five-second response timeout. The audit agent submits one event or a batch, expects a Boolean and also returns `false` when a call throws. The metrics agent uses a timestamp and can return a local timestamp when it skips an exchange. The topology endpoint requests component details and updates its own topology map. **Inferred.** The shared pattern is an addressed exchange. Payloads, method contracts and the meaning of a return value vary by service. These paths demonstrate request/reply. Evidence for an asynchronous logging delivery contract, durable replay or application-level acceptance would need to come from elsewhere. [Timeout setting][channel-timeout] · [Probe RPC][probe-exchange] · [Audit RPC][audit-rpc] · [Metrics RPC][metrics-rpc] · [Topology RPC and map update][topology-rpc]

### Membership changes, probing and supervision

**Observed.** The membership listener compares successive views and calls addition and removal handlers. The integration endpoint filters those events for topology peers and schedules validation. A probe supplies the caller's summary to the peer, records it in the peer's in-process endpoint map and returns the peer's own summary. A timer processes pending validations, which can reuse a cached operational result, recheck a peer or schedule removal. The separate processing-plant watchdog checks startup and ongoing aggregate status, counts suspect observations and can classify the aggregate as failed when one included endpoint fails. [Membership callbacks][channel-view] · [Probe scheduling][probe-schedule] · [Probe exchange][probe-exchange] · [Endpoint map][probe-map] · [Validation path][probe-validation] · [Cache and probe retry][probe-cache] · [Watchdog startup][watch-start] · [Watchdog checks][watch-live] · [Aggregate status][watch-aggregate]

**Observed.** Startup makes up to five channel construction/join attempts with half-second pauses between attempts. Exhausted attempts can return without installing a channel, and the caller proceeds to mark the endpoint operational. The base listener delegates `suspect` to the default implementation and the integration-point suspect hook is empty. The inspected endpoint path demonstrates initial connection retries, view-driven detection and peer rechecks. Explicit channel teardown, post-disconnect rejoin and recovery of in-flight service work remain unverified. **Inferred.** A view change, a successful probe and the recovery of the service are distinct observations with different implications. [Channel startup and retries][channel-start] · [Local status assignment][probe-startup] · [Suspect callback][channel-view] · [Integration-point hooks][probe-schedule] · [Peer validation and retry][probe-cache]

## 3. Conceptual Reuse Assessment

The classifications apply to possible Harmonia reuse. Kybernetes and Kleio have direct analogues in the reviewed OAM and audit paths. Themis and the two Logging paths are applications proposed for Harmonia and assessed here by analogy.

| Concept | Assessment | Proposed Harmonia benefit and limit |
| --- | --- | --- |
| Independent communication domains with configurable channel participation | **RETAIN CONCEPTUALLY** | All five candidate domains can reuse the same participation mechanics while joining and operating independently. Names separate traffic and membership at the group level. Shared runtime or network resources can still create common failures. |
| Current membership and peer addressing | **RETAIN CONCEPTUALLY** | All five can discover peers dynamically. OAM can consume view changes directly. Kleio, Themis and Logging can use the view as input to their own destination selection. A view is scoped to the connected member and can change between lookup and send. |
| Addressed exchange with bounded response waiting | **RETAIN CONCEPTUALLY** | Useful for OAM queries or control, audit submissions, policy exchanges and Logging receipt exchanges where selected. A transport deadline bounds a wait. Each service owns its reply, recovery and caller-completion contract. |
| A service probe beyond cluster membership | **RECONSIDER** | OAM is the clearest consumer. Kleio, Themis and Logging would probe different things, such as capture capacity, usable policy or ability to accept log events. Pegacorn's topology-specific validation provides limited evidence for a common probe or registry. |
| Dedicated gossip repeaters and automatic recovery | **RECONSIDER** | Any domain may need deployment-appropriate discovery and reconnection. The router code shows one topology and the endpoint code shows startup retries. Each leaves runtime rejoin and recovery guarantees open. |
| Topology encoded in names and first-match routing | **DISCARD** | The historical convention ties callers to a naming grammar and makes the first matching member a destination by default. All five can benefit from current addresses while retaining their own identity, eligibility and selection rules. |
| Common readiness verdict and generic reply semantics | **DISCARD** | The processing-plant watchdog aggregates subsystem status and historical agents interpret replies differently. Applying either policy across all five would couple otherwise independent services and obscure their individual failure conditions. |

## 4. Candidate Harmonia Base-Service Capabilities

**Proposed.** Keep the common scope to the following operational responsibilities:

1. **Channel participation.** Configure, start, observe and stop participation for one named communication domain at a time. Surface the transport state and connection failures to its owning service.
2. **Membership and addressing.** Make the current view, changes and transport addresses available within that domain. Treat these observations as transient. Service identity, role, eligibility and readiness are interpreted by the owner.
3. **Addressed exchange.** Carry service-owned messages and return the observed transport result or response within a caller-appropriate bound. A missing response can leave the remote operation's outcome indeterminate. Service contracts govern the action after that result.

These capabilities can use JGroups directly where its native behaviour suffices and operate independently of Mneme, Mnemosyne and InformationUnit persistence. This study leaves code organisation, process boundaries and deployment allocation open. [AX-04][ax04] · [AX-05][ax05] · [AX-15][ax15]

## 5. Subsystem Responsibilities

**Proposed boundaries.** The identifiers below denote the study's candidate communication domains.

| Service and domain | Responsibilities owned by the subsystem |
| --- | --- |
| Kybernetes — `jgroups.cluster.oam` | Registration, heartbeat and control protocols, operational readiness, supervision, recovery decisions and persistence of Kybernetes-owned state. Membership provides evidence for operational assessment. |
| Kleio — `jgroups.cluster.audit` | Audit intake, authoritative AuditEvent construction, mandatory capture, durability, replay and reconciliation. A reply carries only the capture assurance defined by Kleio's governing contract. |
| Themis — `jgroups.cluster.security` | Policy distribution and validation, revision and freshness, policy authority, adjudication and fail-closed behaviour. A member's address conveys routing information. |
| Logging synchronous — `jgroups.cluster.logging.synchronous` | Event classification, caller wait conditions, application-level acceptance and acknowledgement, recovery and persistence. |
| Logging asynchronous — `jgroups.cluster.logging.asynchronous` | Local admission and buffering, background forwarding, backpressure, receipt handling and persistence. Local admission and remote acceptance can occur at different times. |

Each service owns its protocol, operational state, consistency and failure semantics. Separate Logging communications can serve the same Logging-owned persistence boundary. This usage is consistent with the offline Logging draft's distinction between local acceptance, remote receipt and durable persistence. The Kleio architecture separately establishes a durable-capture condition for governed auditable operations. [Kybernetes offline draft][kybernetes-draft] · [Kleio architecture][kleio] · [Themis architecture][themis] · [Logging offline draft][logging-draft]

## 6. Architectural Risks and Trade-offs

- **Logical isolation can conceal shared failures.** The historical repeater starts separate routers in one runtime, so runtime loss could affect all of them. Shared executors and I/O paths can similarly allow load or blocked calls on one domain to affect another. For Harmonia, the consequential case is synchronous Logging blocking while OAM, audit or security still needs to progress. Logical names alone establish no resource or fault isolation. [Repeater startup][gossip-repeaters] · [Logging offline draft][logging-draft] · [AX-10][ax10]
- **A reachable peer can be unable to serve.** The historical startup can report operational without a channel, and the validation path can reuse an operational cache entry. A connected channel, a view member, a recent probe and a currently usable service are distinct. After a disconnect or timeout, an earlier state-changing call may already have taken effect. This matters for audit capture, OAM commands and logging receipt. Rejoining the group alone resolves none of those outcomes. [Channel startup][channel-start] · [Local status assignment][probe-startup] · [Cached validation][probe-cache] · [AX-15][ax15]
- **Membership conveys reachability information with limited security meaning.** The historical routing uses display names parsed from addresses, and the deployed stack's admission controls remain unverified. Themis-owned security policy and an established security context still govern operations. Cross-domain diagnostic exposure also matters: the historical audit caller sends an event object to its diagnostic logger. That practice is unsuitable for Harmonia's zero-PHI diagnostic boundary. [Subsystem matching][adapter-selection] · [Audit RPC][audit-rpc] · [AX-07][ax07] · [Harmonia guardrails][guardrails]
- **Transport independence and end-to-end service independence have different scope.** The accepted Kleio architecture uses Mneme/Mnemosyne for authoritative audit durability. The accepted Themis architecture permits delegation of durable policy persistence through that path. Applying the study's independence criterion to the entire audit service would conflict with the accepted Kleio arrangement. Applying it to all of Themis would constrain its permitted persistence option. The three proposed common capabilities can be evaluated independently of either decision. [Kleio architecture][kleio] · [Themis architecture][themis] · [AX-17][ax17]

## 7. Questions for the Solution Architect

1. Does independence from Mneme/Mnemosyne apply to the communication layer alone, or must an existing milestone deliver end-to-end infrastructure functions during its outage? If the latter, which functions must complete, and how should the accepted Kleio durable-capture path and Themis's permitted policy-persistence path be treated? [Kleio architecture][kleio] · [Themis architecture][themis]
2. What failure independence is required across these domains, particularly when synchronous Logging blocks or shared discovery is unavailable? The answer determines whether logical separation satisfies the service obligations or whether specific shared dependencies are unacceptable. [Kybernetes offline draft][kybernetes-draft] · [Logging offline draft][logging-draft]
3. What authority may establish infrastructure peer trust at startup or when central Themis services are unreachable, and which governed operations must remain unavailable when that authority cannot be established? [AX-07][ax07] · [Themis architecture][themis]
4. What role, if any, should the audit domain play alongside the offline Kleio draft's Artemis candidate? The decision concerns the responsibilities of each path and the boundary at which mandatory capture may be acknowledged. [Kleio architecture][kleio] · [Kleio offline draft][kleio-draft]

[snapshot]: https://github.com/fhirfactory/pegacorn-buildingblocks/tree/e01624aaa90f74b8797fa9961480cd8e888dde27
[channel-start]: https://github.com/fhirfactory/pegacorn-buildingblocks/blob/e01624aaa90f74b8797fa9961480cd8e888dde27/endpoints/src/main/java/net/fhirfactory/pegacorn/petasos/endpoints/technologies/jgroups/JGroupsAdapterBase.java#L194-L235
[channel-view]: https://github.com/fhirfactory/pegacorn-buildingblocks/blob/e01624aaa90f74b8797fa9961480cd8e888dde27/endpoints/src/main/java/net/fhirfactory/pegacorn/petasos/endpoints/technologies/jgroups/JGroupsAdapterBase.java#L89-L146
[channel-address]: https://github.com/fhirfactory/pegacorn-buildingblocks/blob/e01624aaa90f74b8797fa9961480cd8e888dde27/endpoints/src/main/java/net/fhirfactory/pegacorn/petasos/endpoints/technologies/jgroups/JGroupsAdapterBase.java#L299-L366
[channel-timeout]: https://github.com/fhirfactory/pegacorn-buildingblocks/blob/e01624aaa90f74b8797fa9961480cd8e888dde27/endpoints/src/main/java/net/fhirfactory/pegacorn/petasos/endpoints/technologies/jgroups/JGroupsAdapterBase.java#L42-L58
[probe-startup]: https://github.com/fhirfactory/pegacorn-buildingblocks/blob/e01624aaa90f74b8797fa9961480cd8e888dde27/endpoints/src/main/java/net/fhirfactory/pegacorn/petasos/endpoints/technologies/jgroups/JGroupsIntegrationPointBase.java#L137-L198
[probe-exchange]: https://github.com/fhirfactory/pegacorn-buildingblocks/blob/e01624aaa90f74b8797fa9961480cd8e888dde27/endpoints/src/main/java/net/fhirfactory/pegacorn/petasos/endpoints/technologies/jgroups/JGroupsIntegrationPointBase.java#L252-L291
[probe-schedule]: https://github.com/fhirfactory/pegacorn-buildingblocks/blob/e01624aaa90f74b8797fa9961480cd8e888dde27/endpoints/src/main/java/net/fhirfactory/pegacorn/petasos/endpoints/technologies/jgroups/JGroupsIntegrationPointBase.java#L425-L525
[probe-validation]: https://github.com/fhirfactory/pegacorn-buildingblocks/blob/e01624aaa90f74b8797fa9961480cd8e888dde27/endpoints/src/main/java/net/fhirfactory/pegacorn/petasos/endpoints/technologies/jgroups/JGroupsIntegrationPointBase.java#L543-L637
[probe-cache]: https://github.com/fhirfactory/pegacorn-buildingblocks/blob/e01624aaa90f74b8797fa9961480cd8e888dde27/endpoints/src/main/java/net/fhirfactory/pegacorn/petasos/endpoints/technologies/jgroups/JGroupsIntegrationPointBase.java#L639-L724
[config-audit]: https://github.com/fhirfactory/pegacorn-buildingblocks/blob/e01624aaa90f74b8797fa9961480cd8e888dde27/endpoints/src/main/java/net/fhirfactory/pegacorn/petasos/endpoints/services/audit/PetasosAuditServicesEndpoint.java#L105-L132
[config-metrics]: https://github.com/fhirfactory/pegacorn-buildingblocks/blob/e01624aaa90f74b8797fa9961480cd8e888dde27/endpoints/src/main/java/net/fhirfactory/pegacorn/petasos/endpoints/services/metrics/PetasosOAMMetricsEndpointBase.java#L62-L105
[config-topology]: https://github.com/fhirfactory/pegacorn-buildingblocks/blob/e01624aaa90f74b8797fa9961480cd8e888dde27/endpoints/src/main/java/net/fhirfactory/pegacorn/petasos/endpoints/services/topology/PetasosTopologyServicesEndpoint.java#L100-L123
[audit-cluster]: https://github.com/fhirfactory/pegacorn-buildingblocks/blob/e01624aaa90f74b8797fa9961480cd8e888dde27/endpoints/src/main/java/net/fhirfactory/pegacorn/petasos/endpoints/services/audit/PetasosAuditServicesEndpoint.java#L222-L229
[names]: https://github.com/fhirfactory/pegacorn-buildingblocks/blob/e01624aaa90f74b8797fa9961480cd8e888dde27/datamodels/core/src/main/java/net/fhirfactory/pegacorn/core/model/petasos/endpoint/JGroupsIntegrationPointNamingUtilities.java#L38-L107
[adapter-selection]: https://github.com/fhirfactory/pegacorn-buildingblocks/blob/e01624aaa90f74b8797fa9961480cd8e888dde27/endpoints/src/main/java/net/fhirfactory/pegacorn/petasos/endpoints/technologies/jgroups/JGroupsIntegrationPointAdapterBase.java#L110-L134
[audit-selection]: https://github.com/fhirfactory/pegacorn-buildingblocks/blob/e01624aaa90f74b8797fa9961480cd8e888dde27/endpoints/src/main/java/net/fhirfactory/pegacorn/petasos/endpoints/services/audit/PetasosAuditServicesEndpoint.java#L148-L179
[gossip-config]: https://github.com/fhirfactory/pegacorn-buildingblocks/blob/e01624aaa90f74b8797fa9961480cd8e888dde27/edge/interzonerepeater/src/main/java/net/fhirfactory/pegacorn/platform/edge/itops/configuration/JGroupsGossipRouterNode.java#L71-L100
[gossip-repeaters]: https://github.com/fhirfactory/pegacorn-buildingblocks/blob/e01624aaa90f74b8797fa9961480cd8e888dde27/edge/interzonerepeater/src/main/java/net/fhirfactory/pegacorn/platform/edge/messaging/InterZoneRepeater.java#L53-L169
[audit-rpc]: https://github.com/fhirfactory/pegacorn-buildingblocks/blob/e01624aaa90f74b8797fa9961480cd8e888dde27/auditservices/agent/src/main/java/net/fhirfactory/pegacorn/services/audit/endpoint/PetasosAuditAgentEndpoint.java#L88-L148
[metrics-rpc]: https://github.com/fhirfactory/pegacorn-buildingblocks/blob/e01624aaa90f74b8797fa9961480cd8e888dde27/oam/agent/src/main/java/net/fhirfactory/pegacorn/services/oam/endpoint/PetasosOAMMetricsAgentEndpoint.java#L92-L164
[topology-rpc]: https://github.com/fhirfactory/pegacorn-buildingblocks/blob/e01624aaa90f74b8797fa9961480cd8e888dde27/endpoints/src/main/java/net/fhirfactory/pegacorn/petasos/endpoints/services/topology/PetasosTopologyServicesEndpoint.java#L129-L195
[probe-map]: https://github.com/fhirfactory/pegacorn-buildingblocks/blob/e01624aaa90f74b8797fa9961480cd8e888dde27/endpoints/src/main/java/net/fhirfactory/pegacorn/petasos/endpoints/map/JGroupsIntegrationPointSharedMap.java#L43-L82
[watch-start]: https://github.com/fhirfactory/pegacorn-buildingblocks/blob/e01624aaa90f74b8797fa9961480cd8e888dde27/endpoints/src/main/java/net/fhirfactory/pegacorn/petasos/endpoints/services/common/ProcessingPlantJGroupsIntegrationPointWatchdog.java#L119-L173
[watch-live]: https://github.com/fhirfactory/pegacorn-buildingblocks/blob/e01624aaa90f74b8797fa9961480cd8e888dde27/endpoints/src/main/java/net/fhirfactory/pegacorn/petasos/endpoints/services/common/ProcessingPlantJGroupsIntegrationPointWatchdog.java#L240-L290
[watch-aggregate]: https://github.com/fhirfactory/pegacorn-buildingblocks/blob/e01624aaa90f74b8797fa9961480cd8e888dde27/endpoints/src/main/java/net/fhirfactory/pegacorn/petasos/endpoints/services/common/ProcessingPlantJGroupsIntegrationPointWatchdog.java#L294-L375
[ax04]: ../../governance/architectural-axioms.md#ax-04
[ax05]: ../../governance/architectural-axioms.md#ax-05
[ax07]: ../../governance/architectural-axioms.md#ax-07
[ax10]: ../../governance/architectural-axioms.md#ax-10
[ax15]: ../../governance/architectural-axioms.md#ax-15
[ax17]: ../../governance/architectural-axioms.md#ax-17
[guardrails]: ../../../AGENTS.md#invariant-7-zero-phi-diagnostic-logging
[kleio]: ../../continuum/application/application-component/fefda110e2274884ad58906733606efd.md#auditability-and-availability
[themis]: ../../continuum/application/application-component/899d34ec491948b68aad09e507dea6d1.md#accepted-information-unit-framework-incorporation--1122
[kybernetes-draft]: DRP-Kybernetes-Reference-Architecture.Draft.000.005.md
[kleio-draft]: DRP-Kleio-Audit-Agent-and-Satellite.Draft.000.001.md#5-transport-and-durability
[logging-draft]: DRP-Harmonia-Logging-Architecture.Draft.000.003.md#3-delivery-and-recovery-semantics
