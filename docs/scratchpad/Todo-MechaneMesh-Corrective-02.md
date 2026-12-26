# Mechane-Mesh corrective design decisions

The Solution Architect supplied CD-01 through CD-18 in the Corrective Design
Consolidation assignment for BL-0016. These decisions govern branch engineering
under the existing dispensation. Formal Architecture reconciliation remains
open. This record grants no implementation, release or publication authority.

## Baseline and scope of supersession

Read these decisions with the [Mesh design](Todo-MechaneMesh-01.md) (D),
[Foundation component](Todo-MechaneFoundation-01.md) and
[ProcessingPlant](Todo-MechaneFoundation-02.md) designs. Only the provisions
identified below change. The [engineering investigation](Investigation-MechaneMesh-EngineeringQuality-01.md)
(Q) records historical findings. Its proposed sequence in §11 yields to CD-18.
Fixture choices and observations remain evidence of what ran.

- [Original 1](Mechane-Mesh-Increment-01-engineering-notes.md) retains qualified acceptance.
- [Original 2](Mechane-Mesh-Increment-02-engineering-notes.md) remains on hold.
  Preserve the [original evidence](Mechane-Mesh-Increment-02-evidence/), including incomplete and failed runs.
- [Corrective 01](Mechane-Mesh-Corrective-01-engineering-notes.md) is accepted
  with qualification as the structural baseline. Its [evidence](Mechane-Mesh-Corrective-01-evidence/)
  leaves Q15 open. Findings are not closed by this consolidation.

D §§1, 3–11 continue to apply subject to the refinements below. Mesh carries
machinery communications. Petasos carries Tasks and InformationUnits over
Artemis. Preserve six mandatory isolated domains, one Java channel per endpoint,
N > 2 Bridges, component-bound ownership, functional API ownership of opaque
payloads, immutable CBOR parcels, paired crossing identities, absolute expiry
and bounded exchanges. Python retains one independent connection per domain,
stable endpoint identities and shared, ordered, non-preemptive Bridge affinity.
All six connections remain necessary for functional processing.

Retain AD-01 through **revised AD-06**. Require mTLS, authenticated cluster
admission, provisioned plant credentials, Role binding and validated Bridge
advertisements. Correlate observed membership, connections and registered
identities, reject detectable inconsistencies, report anomalies and withdraw
stale associations. A compromised admitted member may still misattribute a
parcel through a plausible origin claim across GossipRouter. Correlation
cannot prove individual origin. Themis retains independent functional
authorisation. Preserve audit obligations and the [security principle](Todo-ArchitectureSecurityPrinciple-01.md).

## Approved decisions

### Solution Architect refinement during Corrective Increment 04 — MeshNode Workshop

This decision explicitly supersedes the Controller-facing allocation in CD-01,
the containment and direct plant coordination implied by CD-03, and the
plant-to-Controller CDI selection in CD-06. The original text below preserves
the decision history. CD-02 keeps its four operations. Stage 07 calls
MeshManagement.shutdown() on the Workshop.

Every ProcessingPlant contains one MeshNode extending Workshop, itself a
MechaneSoftwareComponent. The same MeshNode implements MeshManagement in
ordinary plants and MeshBridge. ProcessingPlant invokes MeshManagement.
The Workshop delegates communications coordination to its qualified
MeshNodeController or specialised MeshBridgeController. The plant never selects
the Controller. No Bridge Workshop subclass or second coordinator is authorised.

Kybernetes establishes the Workshop under the plant. Within it the Controller
and six domain endpoints are siblings. A Bridge also has six sibling repeaters
and six sibling gateways. Each owns its resources. MeshNode has independent
Concept, configured Role, locally generated Instance, snapshot, registration,
lifecycle, operational state and instrumentation. It reports aggregate wellbeing
from the Controller. Resolve containment through ComponentRegistry, without
Java parent references, duplicate registries or a universal Topic naming rule.
All remaining lifecycle, cleanup, admission and verification decisions continue.

### CD-01 — Mesh lifecycle ownership (original allocation superseded above)

Add mandatory ProcessingPlant-facing CDI service `MeshManagement` in
`net.fhirfactory.harmonia.mechane.foundation.services`, implemented by
MeshNodeController. ProcessingPlant owns overall choreography. Its controller
coordinates Mesh components, each of which owns its transports. This scopes
D §2 delegation and supersedes the Original 2 BridgeResources publication
lifecycle binding. Neither PublicationManagement nor SubscriptionManagement
manages Mesh infrastructure.

### CD-02 — MeshManagement contract

Exactly four operations reuse inherited MechaneSoftwareComponent methods.

```java
public interface MeshManagement {
    void initialise();
    void start();
    void stop();
    void shutdown();
}
```

Ordinary plant stop calls MeshManagement.stop(). Terminal shutdown bypasses
premature Mesh stop. Preserve communications through the preceding stages of
ProcessingPlant §10 in order, 01 general processes, 02 Kleio, 03 Camel,
04 Themis, 05 Echo, 06 Moirai, 07 Mesh. Stage 06 ends managed primary
executions. Stage 07 synchronously releases Mesh without Moirai, Echo or
remote infrastructure. Retain Local-Logger. This enforces D §7.1 and replaces
the early close traced in Q §6. No additional lifecycle state machine.

### CD-03 — Controller specialisation (containment refined above)

D §§1 and 8 retain one controller per plant. MeshNodeController coordinates
six mandatory MeshNodeEndpoints. In mechane-mesh-bridge, MeshBridgeController
extends it and also coordinates six MeshRepeaters and six MeshWebSocketGateways.
This replaces parallel Bridge composition. No reverse dependency or generic
supplementary transport framework.

### CD-04 — Template Method lifecycle specialisation

MeshNodeController owns inherited lifecycle hooks and provides protected
specialisation hooks for MeshBridgeController. Start repeaters before dependent
JGroups channel connections. Admit WebSocket participants only when the
corresponding endpoints are ready. Release in reverse dependency order,
including partial starts. Attempt all applicable cleanup, preserve failures
and never report success after failed cleanup. This refines D §§2 and 8.

### CD-05 — MeshWebSocketGateway component

Replace the existing gateway allocation with MeshWebSocketGateway extending
MechaneSoftwareComponent. Each gateway owns configuration, identity, lifecycle,
operational state, listener, TLS context, sessions, admission, withdrawal,
instrumentation and wellbeing. Register each independently with Kybernetes.
Sessions stay internal. The gateway is distinct from the six MeshNodeEndpoints.
D §9 crossing fields retain their transport-facing meanings.

#### Solution Architect refinement during Corrective Increment 04

Use the registered MeshWebSocketGateway Instance Topic as bridgeWebSocketId
and the registered MeshNodeEndpoint Instance Topic in that domain as
bridgeJGroupsId. Each Role comes from its own configuration and each Instance
from MechaneSoftwareComponent. Preserve sourceId and targetId through traversal.
No separate transport identities or duplicate registrations.

### CD-06 — CDI component selection (plant selection superseded above)

Replace manual component construction with CDI injection. Qualify controllers
and domains. Ordinary plants receive MeshNodeController as MeshManagement,
MeshBridge receives MeshBridgeController. Retain ApplicationScoped and
interface-restricted Typed exposure. Qualifiers select wiring only. Runtime
identity and configuration follow CD-08–10. No factories or dynamic bean
registration frameworks.

### CD-07 — Operational readiness

STARTED alone cannot establish OPERATIONAL. Each constituent assesses its
wellbeing. The controller combines assessments with configured requirements
using existing operational states for connectivity unestablished, required
capabilities available, redundancy reduced and required capabilities unavailable.
All six domains are mandatory. Configuration determines required remote
participants. Loss of redundancy alone can leave communications usable.
This refines D §§2, 6 and 8.5 and supersedes unconditional readiness.

#### Solution Architect refinement during Corrective Increment 04

Assess live GossipRouter, channel, membership and listener observations locally.
Assess configured remote availability and redundancy separately. Resource
creation alone cannot establish operation or end-to-end communication.
Retain Heartbeat and wellbeing obligations. No mandatory Bridge self-probe in 04.

### CD-08 — Topic-identified communications domains

Calliope MeshDomainEnum follows Calliope taxonomy conventions. Its six values
are CONTROL_PLANE_METRICS, CONTROL_PLANE_CONFIGURATION, LOGGING,
AUTHORISATION, AUDIT and USER_SPACE_RMI. Each has an immutable Topic id,
getId() and corresponding fromId(Topic) lookup. Use Topics in configuration
and across languages. Reject unknown domains. Assign each endpoint, repeater
and gateway exactly one domain. Replace implicit defaults, arbitrary strings,
enum names or ordinals as identifiers, dynamic domains and first-caller policy
selection. D §9 interaction type encoding remains unchanged.

#### Solution Architect refinement during Corrective Increment 03

Define these canonical Calliope identifiers explicitly in MeshDomainEnum.
Java and Python share this vocabulary. Never derive identifiers from names.

- CONTROL_PLANE_METRICS → `Mesh=Communications.Domain=ControlPlaneMetrics`
- CONTROL_PLANE_CONFIGURATION → `Mesh=Communications.Domain=ControlPlaneConfiguration`
- LOGGING → `Mesh=Communications.Domain=Logging`
- AUTHORISATION → `Mesh=Communications.Domain=Authorisation`
- AUDIT → `Mesh=Communications.Domain=Audit`
- USER_SPACE_RMI → `Mesh=Communications.Domain=UserSpaceRMI`

### CD-09 — Configuration ownership and replacement

D §2 retains local plant-file bootstrap. Each component retrieves its own
immutable snapshot through ConfigurationServer by Concept and Name Topics.
The controller coordinates without redistributing configuration. Disable
dynamic replacement. Accept validated replacement while STOPPED for the
next start, preserving Concept, Role, Instance and domain. Replace reference
equality checks with validation of configuration meaning. AD-04 still
requires controlled plant restart for credential replacement.

#### Solution Architect refinement during Corrective Increment 03

Concept is mandatory. Local bootstrap supplies Name independently of CDI
qualifiers. Name is mandatory for repeated components of one Concept and
unique within that Concept in the ProcessingPlant. A singleton may omit
Name. ConfigurationServer must reject ambiguous selections. Configuration
supplies Role and local generation supplies Instance.

### CD-10 — Topic and endpoint identity consistency

Calliope governs construction, parsing and equality. Reuse ComponentInstanceTopics,
support permitted Site, Node, Platform and Pod contexts and validate Concept,
Role and Instance relationships. Replace fixed-shape validation and divergent
Python comparisons with equivalent semantics. Establish shared Java/Python
vectors for equality, context, versions and escaping. Preserve D §9 CBOR
Topic text. No Mesh normalisation or change to Calliope equality.

### CD-11 — Session admission and reachability

Under D §§5, 8.4–8.5 and 11, distinguish authenticated connection, established
endpoint identity and routing eligibility. The gateway owns local associations.
MeshNodeController assesses observed reachability. Confirm eligibility to
Python only after assessment. A local advertisement echo cannot establish it.
Exclude and report conflicting cross-Bridge claims for one Endpoint Instance
Topic. Restore eligibility only after a single valid association remains and
wellbeing is positively reassessed. Use membership, announcements, Heartbeat
and expiry. Observers may disagree while changes propagate. No distributed
lock, consensus or additional authoritative registry.

### CD-12 — Atomic session ownership

Refine D §8.4 with a gateway-local concurrent registry keyed by Endpoint
Instance Topic. Acquire atomically without silently replacing a valid owner.
Withdraw only while the withdrawing session still owns the association.
Invalidate retired transport associations. Obsolete callbacks cannot change
or remove a successor. Keep network I/O, close and application callbacks
outside registry mutations.

### CD-13 — Transport generations and exchange capacity

Bind callbacks and pending exchanges to a local transport generation.
Coordinate generation validation and exchange admission atomically with
lifecycle transitions. Stop closes admission. End of transport lifetime fails
outstanding exchanges exceptionally. Discard and instrument obsolete callbacks
and responses. Configure a maximum outstanding request-response count and
explicitly reject exhaustion. No indefinite queue, automatic functional retry
or generation field on the wire. Under D §§4.1 and 11 remote effects can
remain uncertain after failure.

### CD-14 — Python component ownership

Apply D §3.2 through lightweight local, opaque, non-serialisable Python
component credentials. Require valid owner credentials for registration and
deregistration. Prevent cross-component removal. Withdraw registrations on
component withdrawal, preserve valid entries across transport restart and
release them at terminal shutdown. This replaces reliance on a removal
closure alone. No full Python Foundation framework.

### CD-15 — Operational configuration

Replace embedded operational policy and coupled timing defaults. Java models
belong in Calliope. Keep Heartbeat, connection liveness and request-response
timing independent. Budget for CBOR overhead and Bridge enrichment.

| Owner | Configuration |
| --- | --- |
| Controller | Discovery, plant wellbeing, reachability and conflict reassessment |
| Endpoint | JGroups, Heartbeat, exchange timeouts, notification expiry and exchange capacity |
| Repeater | GossipRouter, listener addresses, connection limits and TLS |
| WebSocketGateway | Listener, TLS, session limits, frame sizes, admission timing and connection wellbeing |
| Python endpoint | Bridge affinity, reconnection, TLS, exchange limits and Heartbeat |

### CD-16 — Diagnostics and instrumentation

Each component owns instrumentation. Route quantitative observations to
MetricsBroker, diagnostics to Echo and auditable security events to Kleio
according to policy. Local-Logger remains independently available. Safely
attribute component, domain, remote endpoint, Parcel and correlation IDs,
transport generation, operation and failure class where relevant. Exclude PHI,
credentials and unchecked diagnostic text. Distinguish attempted transmission,
transport acceptance and confirmed functional completion. Local counters alone
cannot discharge these responsibilities. Establish boundaries without temporary
production providers.

### CD-17 — Authentication and recovery investigation

Investigate before changing authentication. Attribute membership, authentication
and lifecycle events, examine X509Token verification concurrency and credential
lifecycle, and determine cause where evidence permits. Demonstrate recovery
of the same restarted Bridge process while survivors remain operational.
Replacement JVM success cannot satisfy this requirement.

**Reasonably Hard Shell, Early Detection & Reporting, Defence-in-Depth.**
Preserve certificate validation and authentication diagnostics. No bespoke
authentication protocol. Any library upgrade or workaround requires separate
Solution Architect approval. This adds an evidence requirement to the
historical verification, leaving revised AD-06 intact.

### CD-18 — Corrective implementation sequencing

Each increment requires separate authority, focused verification and retained
engineering evidence. This sequence intervenes before D §12 original Increment 3.

| Corrective increment | Scope | Findings |
| --- | --- | --- |
| 01 | Structural refactoring | Q16, Q17 partial |
| 02 | Authentication investigation | Q15 |
| 03 | Component foundation | Q02, Q05–Q08, Q13 |
| 04 | Lifecycle and orchestration | Q01, Q03, Q04 |
| 05 | Transport correctness | Q09–Q12 |
| 06 | Engineering assurance | Q14, Q16–Q18 |

Measure Q19 before optimisation. Q20 stays in original Increment 3. Do not
commence that increment before Solution Architect acceptance of corrected
original Increments 1 and 2 and separate authority to proceed.

## Findings-to-decisions traceability matrix

[Historical register](Investigation-MechaneMesh-EngineeringQuality-01.md#8-classified-findings-register).
CD-18 governs scheduling for every row. Related decisions indicate dependencies,
not closure or an extension of the assigned increment.

| Finding | Applicable decisions | Evidence needed or retained limit |
| --- | --- | --- |
| Q01 Early release | CD-01–04 | Trace ordinary stop separately from terminal stages 06 and 07 |
| Q02 Construction | CD-03, CD-05, CD-06 | Verify restricted injection for both plant types and every domain |
| Q03 Readiness | CD-04, CD-07, CD-11 | Distinguish missing capability, reduced redundancy and admission |
| Q04 Failed start | CD-02, CD-04 | Preserve initial and cleanup failures and observe actual release |
| Q05 Wrong domain policy | CD-06, CD-08, CD-09 | Reject unknown domains and first-caller selection |
| Q06 Replacement | CD-09 | Reconstructed snapshots, identity invariants and next-start use |
| Q07 Context rejected | CD-10 | Valid contexts and inconsistent relationships |
| Q08 Comparison divergence | CD-08, CD-10 | Shared Topic vectors in both languages |
| Q09 Session races | CD-05, CD-12, CD-13 | Competing acquisition and obsolete withdrawal |
| Q10 Ambiguous reachability | CD-07, CD-11, CD-12 | Conflict exclusion and positive reassessment |
| Q11 Retirement and capacity | CD-13, CD-15, CD-16 | Admission versus stop, stale callbacks and exhaustion |
| Q12 Listener ownership | CD-14 | Cross-owner denial, restart and withdrawal |
| Q13 Embedded policy | CD-09, CD-15 | Independent budgets and enriched wire size |
| Q14 Attribution | CD-16 | Safe phase, owner and outcome distinctions |
| Q15 Authentication | CD-16, CD-17 | Attributable same-process recovery by domain |
| Q16 Cohesion and documentation | CD-01, CD-03–05, CD-18 | Explain ownership, contracts, execution and failure handling |
| Q17 Imports and naming | CD-18 | Retain partial structural work and review remaining readability |
| Q18 Assertion gaps | CD-04, CD-07, CD-11–14, CD-17, CD-18 | Assert actual identities, transitions, negative controls and release |
| Q19 Discovery cost | CD-11, CD-16, CD-18 | Measure contention before deciding whether to optimise |
| Q20 Managed runtime | CD-02, CD-07, CD-16, CD-18 | Deferred execution, macro Heartbeat, providers, registry and WildFly |

## Matters for Solution Architect consideration

- The Increment 03 refinements of CD-08 and CD-09 resolve domain IDs and Name selection.
- The Increment 04 refinements of CD-05 and CD-07 resolve the crossing
  identity and self-probe questions. CD-11 conflict restoration remains separate.
- Preserve the [existing reconciliation issues](Investigation-MechaneMesh-EngineeringQuality-01.md#3-governing-design-and-engineering-conventions)
  concerning Architecture 1.1.50 component allocation, version semantics and
  security principle standing. CD-10 preserves Calliope equality. No formal
  reconciliation or provider deployment follows from these decisions.
