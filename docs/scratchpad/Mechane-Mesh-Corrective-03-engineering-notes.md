# Mechane-Mesh Corrective Increment 03 — Component Foundation

For the current candidate see [package verification](#package-verification).

Submitted for Solution Architect review under the BL-0016 engineering
dispensation for `feature/BL-0016-Mechane-Foundation`. No acceptance implied.

## Authority and scope

The assignment implements [CD-06, 08–10 and 15 within CD-18](Todo-MechaneMesh-Corrective-02.md).
The Solution Architect supplied the exact six Topic literals and the
Concept-scoped Name rule during this increment. Both refinements are recorded
there. [Original 1](Mechane-Mesh-Increment-01-engineering-notes.md) retains
qualified acceptance, [Original 2](Mechane-Mesh-Increment-02-engineering-notes.md)
remains on hold and [Corrective 01](Mechane-Mesh-Corrective-01-engineering-notes.md)
remains the accepted structural baseline with qualification. The
[Corrective 02 investigation](Investigation-MechaneMesh-AuthenticationRecovery-02.md#8-solution-architect-disposition-at-corrective-increment-03-assignment)
now records qualified acceptance of that investigation only.

This is branch engineering evidence. The [historical review](Investigation-MechaneMesh-EngineeringQuality-01.md#3-governing-design-and-engineering-conventions)
identifies outstanding Architecture 1.1.50 allocation, version semantics and
security principle reconciliation. AX-04 and AX-10 support stock transports
with explicit rejection. AX-07 and AX-18 preserve credential checks and
functional ownership. Under AX-14, AX-15 and AX-17, a completed exchange
proves neither remote convergence nor resolution of a historical cause.
[Mesh design §9 and revised AD-06](Todo-MechaneMesh-01.md#9-mechanemeshparcel-and-wire-encoding)
remain in force. A plausible origin claim by a compromised admitted member
remains possible. No authentication, dependency version, release, publication,
Git operation or production provider change was made.

## Findings and design

| Finding | Engineering disposition | Implementation and verification |
| --- | --- | --- |
| Q02 | Partial | CD-06 binds one local discovery controller, six endpoint ports, six router ports and six gateway ports through static ApplicationScoped beans with restricted Typed interfaces. Weld resolves each by injection. CD-03 and CD-05 specialisation and lifecycle ownership belong to 04. |
| Q05 | Addressed within 03 | CD-08 requires six explicit domain Topics. Controller views exist before first access. Reading a view cannot create or configure it. Unknown IDs, incomplete policies, ambiguous Names and misallocated resources fail. Tests change one domain and observe the other five remain excluded. |
| Q06 | Addressed for current components | CD-09 keeps the plant loader, bootstrap and reconciliation. The root accepts reconstructed equivalent declarations. Operational changes belong to individual owners. Foundation checks the versioned Role and STOPPED phase. Endpoint replacement also preserves plant, cluster, credentials and domain. The listener currently requires closed transport and a STOPPED native endpoint. Its independent Foundation state awaits 04. |
| Q07 | Addressed | CD-10 uses Calliope Role ancestry and ordered optional Site, Node, Platform and Pod entries followed by a canonical unpadded network-order UUID. Tests exercise all 16 combinations, malformed paths and actual route selection. |
| Q08 | Addressed for the shared contract | Python constructs immutable ordered Topics and preserves versions in CBOR text. Listener, response, participant and domain identity use qualifier/value equality. URI SAN comparison uses escaped versionless ASCII. Shared vectors cover spelling, versions, case, escapes, URI, domain and invalid identities. |
| Q13 | Component budgets implemented, assessment execution partial | CD-15 separates controller assessment, endpoint and transport settings in Calliope. Python keeps native settings. Live tests exercise replacement and timing. Managed assessment, recovery semantics and transport retirement remain separately scheduled. |

### Ownership and compatibility

- [Calliope configuration](../../calliope/src/main/java/net/fhirfactory/harmonia/model/configuration/)
  holds immutable settings, including the explicit controller Role. MeshNames
  validates a complete one-to-one allocation for one Concept. Bootstrap supplies
  that map. A repeated component passes its Concept and selected Name to
  ConfigurationServer. The singleton controller and plant omit Name.
  A qualifier selects a bean only. It supplies neither credentials nor a Role.
  The live fixture supplies local services without a production Kybernetes implementation.
- [Node](../../mechane/mechane-mesh/mechane-mesh-node/) owns the six discovery
  views, endpoint ports and native forwarding adapter. [Bridge](../../mechane/mechane-mesh/mechane-mesh-bridge/)
  injects these ports and its own routers and listeners. Individual components
  obtain their own snapshots. The controller does not distribute settings.
  The existing publication lifecycle remains in place. There are still 14
  Foundation registrations in the Bridge fixture, comprising plant, controller,
  six endpoints and six repeaters. The six CDI listeners have their own
  configuration but await independent registration in 04.
- [Python](../../mechane/mechane-mesh/mechane-mesh-node-python/) uses the same
  six Topic values as [MeshDomainEnum](../../calliope/src/main/java/net/fhirfactory/harmonia/model/core/messaging/mesh/valuesets/MeshDomainEnum.java).
  The shared ordered Bridge list and plant TLS context feed each independent
  connection. The [42 shared cases](../../mechane/mechane-mesh/mechane-mesh-node/src/test/resources/mesh-topics.tsv)
  are consumed directly by JUnit and unittest.
- For endpoint announcements the existing Bridge encoding carries
  `Concept=MeshNodeEndpoint` in the Role prefix. Both languages check that
  binding. The native and unit fixtures now use that same prefix. This
  engineering choice leaves unrelated plant certificate Roles, operation
  Topics and payloads alone. The existing WebSocket-facing crossing Role
  remains unchanged pending CD-05. No extra Parcel fields were introduced.
- Under CD-08 the previous default-domain assertions now exercise the explicit
  UserSpaceRMI Topic. Under CD-09 the fixture checks declaration equivalence
  instead of reference identity. CD-10 changes Python's test pending key to
  Topic identity. Existing rejection, ownership, correlation, transport and
  release assertions remain. The live fixture adds ordinary stop before root
  replacement. The independent replacement probe exercises terminal shutdown
  directly from STARTED after restart.

### Operational policy

The controller owns maximum discovery duration and the plant wellbeing,
reachability and conflict assessment periods. Discovery enforces its bound.
The other periods are configuration for later managed behaviour. Each native
endpoint owns PING runs, reconnect and join intervals, Heartbeat response,
request, notification, announcement and outstanding exchange budgets. The
router owns its listener, connection limit and TLS. The gateway owns worker,
shutdown, admission idle, ongoing idle, session, TLS and frame settings.
Python separates open, close, ping, reconnect, send, drain, Heartbeat,
functional timeout, expiry, lease and concurrency budgets. The session
idle setting does not establish positive routing eligibility.

The engineering default allows 1,048,576 **encoded bytes** before crossing
and 1,118,208 bytes after enrichment. Reserve 65,536 bytes for two maximum
Calliope Topic texts and 4,096 for keys, CBOR headers, chunking and runtime
re-encoding. Base admission counts metadata and binary framing. The frame
ceiling bounds inbound reassembly and outgoing encoding. A Bridge checks
native and WebSocket budget agreement. These are engineering settings for
review, with no new wire field or claim about available network capacity.

## Package organisation and class names

The Solution Architect directed the package correction within Increment 03
and supplied the Node and Bridge hierarchies. Following the
[Foundation conventions](../../mechane/mechane-foundation/src/main/java/net/fhirfactory/harmonia/mechane/foundation/),
each component package now contains only its two component classes.
The roots below are relative to `net.fhirfactory.harmonia.mechane.mesh`.
Each package documents its responsibility in `package-info.java`.

### [Node](../../mechane/mechane-mesh/mechane-mesh-node/src/main/java/net/fhirfactory/harmonia/mechane/mesh/node/)

```text
node
├── components               MeshNodeController, MeshNodeEndpoint
├── services                 MeshBootstrap, MeshDiscovery, MeshLifecycle,
│                            MeshListener, MeshPort
├── qualifiers               LocalController, MeshDomain
└── internal
    ├── configuration        EndpointDomainBinding
    ├── routing              BridgeForwardingAdapter, DomainRoutingTable,
    │                        EndpointRouting
    ├── transport            JGroupsChannel
    ├── security             ListenerTransportTrust, PlantTrustManager
    ├── messaging            ListenerRegistry, RequestExchangeTracker
    ├── instrumentation      MeshEventCounter
    └── wire                 NativeParcelBuilder, CborParcelCodec
```

### [Bridge](../../mechane/mechane-mesh/mechane-mesh-bridge/src/main/java/net/fhirfactory/harmonia/mechane/mesh/bridge/)

```text
bridge
├── components               MeshBridge, MeshRepeater
├── services                 BridgeBinding, BridgePlant, GatewayPort, RouterPort
└── internal
    ├── configuration        RepeaterDomainBinding, GatewayDomainBinding
    ├── lifecycle            BridgePublicationBinding
    └── websocket            WebSocketGateway
```

### Access and ownership

- The controller exposes public discovery operations through MeshDiscovery.
  Its second, internal CDI interface EndpointRouting selects an existing
  table for the endpoint. The table reads the installed snapshot through
  a supplier and checks controller activity and local registry credentials
  through callbacks. The controller keeps these checks private. Claim
  validation, Bridge destination lookup and association checks stay in routing.
- Cross-package Java calls require public types and selected methods under
  `internal`. This is a source organisation convention. Java classpath
  visibility alone does not enforce a module boundary. JGroupsChannel receives
  endpoint callbacks and configured TLS without acquiring the component
  itself. BridgeForwardingAdapter receives only binding and relay callbacks.
  Native receive, membership and gateway installation methods are private.
  The test fixture still shares package access to relay.
- GatewayDomainBinding subclasses the abstract WebSocketGateway through
  a protected constructor. Session state stays private. BridgePublicationBinding
  keeps the existing publication responsibility pending CD-01.
- MeshEventCounter exposes a read-only count view. Its Recorder accepts
  fixed event, assessment and interaction values. The raw string writers
  are private. The test-only second-listener marker moved to an atomic
  counter in BridgePeer, preserving the same driver assertion without a
  production diagnostic code for a fixture.
- The shared domain and interaction vocabularies remain in Calliope.
  TransportEventEnum is scoped to MeshEventCounter. Routing keys, listener
  registrations and pending exchanges remain private records of their
  owners. There are no independent Mesh records to move into a datatypes
  package. Bridge reuses the Node qualifiers.
- Node tests use `node.components` and Bridge fixtures use `bridge.fixtures`.
  Java imports and the Python drivers’ JVM entry points changed. Package
  relocation leaves CBOR fields, Topic text, Maven modules and dependencies
  unchanged.

### Renaming

| Previous name | Current name |
| --- | --- |
| Endpoints | EndpointDomainBinding |
| Repeaters | RepeaterDomainBinding |
| Gateways | GatewayDomainBinding |
| BridgeResources | BridgePublicationBinding |
| DomainRoutes | DomainRoutingTable |
| Exchanges | RequestExchangeTracker |
| Listeners | ListenerRegistry |
| NativeParcels | NativeParcelBuilder |
| NativeChannel | JGroupsChannel |
| ParcelCodec | CborParcelCodec |
| MeshEvents | MeshEventCounter |
| MeshEvents.TransportEvent | MeshEventCounter.TransportEventEnum |
| MeshForwarding | BridgeForwardingAdapter |
| MeshTrust | PlantTrustManager |
| MeshTransportTrust | ListenerTransportTrust |

## Verification ledger before package reorganisation

[Commands, environment and diagnostic history](Mechane-Mesh-Corrective-03-evidence/README.md)
include the initial fixture compilation errors and sandbox socket restriction.
The following results use the corrected sources and loopback permission.

| Check | Result and limits |
| --- | --- |
| [Offline Java regression](Mechane-Mesh-Corrective-03-evidence/regression.txt) | PASS, 688 cases. Calliope 619, Foundation 39, Moirai 19 and Node 11. No failures, errors or skips. Existing Weld fixture destruction diagnostics and deliberate rejection controls remain visible. Bridge uses live fixtures. |
| [Python regression](Mechane-Mesh-Corrective-03-evidence/python.txt) | PASS, eight cases including the original five. Equivalent versions share listener keys. Invalid identity, malformed frame and expiry cases remain exercised. The shared vectors sample Unicode and URI behaviour, without exhaustive comparison of runtime Unicode tables. |
| [Native and interoperable CBOR](Mechane-Mesh-Corrective-03-evidence/native.txt) | PASS, eight interaction types, nullable correlation, 256 octets, TLS and admission negatives, expiry and late completion, 3 → 2 → 3 and 0 → 3 router links, stable identities, departure, rediscovery and release. Three STOPPED replacements changed the observed TUNNEL reconnect interval to 401, 402 and 403 ms. Wrong Role, wrong domain and live updates were rejected. The forced retirement barrier still produces JGRP000053 with a terminated pool. |
| [Boundary interoperability](Mechane-Mesh-Corrective-03-evidence/cbor-boundary.txt) | PASS, exact 1,048,576-byte base, one additional byte rejected. Two long contextual crossing IDs yielded 1,075,606 Python bytes and 1,075,617 Java bytes. All decoded fields and binary data matched. Codec check only. |
| [Bridge driver](Mechane-Mesh-Corrective-03-evidence/bridge.txt) | PASS for the exercised assertions. Each plant resolved 18 distinct Concept/Name selections. Verified startup affinity, bidirectional exchanges, paired crossing IDs, credential and ownership negatives, conflict and withdrawal, one-domain isolation, outage, fresh-process recovery, non-preemption, seven expected Python dispatches and 36 released ports. JOIN warnings qualify recovery below. |
| [Weld restart probe](Mechane-Mesh-Corrective-03-evidence/replacement.txt) | PASS. Six distinct endpoint Instances and all 18 domain allocations matched. Observed request, Heartbeat, notification, lease and connection idle values of 3, 4, 5, 30 and 60 seconds. Rejected active listener updates. Installed reconstructed plant, changed router limit and changed Audit listener port while STOPPED. Restart released the old port, bound the replacement and retained plant and endpoint identities. Confirmed terminal port release. Connection saturation was not load-tested. |
| [Checks and candidate file digests](Mechane-Mesh-Corrective-03-evidence/checks.txt) | PASS for the bounded POM graph, explicit Mesh imports, production construction scan and Surefire counts. [Node validation](Mechane-Mesh-Corrective-03-evidence/node.txt), [dependency tree](Mechane-Mesh-Corrective-03-evidence/tree.txt) and [strict JavaDoc](Mechane-Mesh-Corrective-03-evidence/doclint.txt) passed. |

## Q15 observations before package reorganisation

- **Q15-A** No unexpected authentication rejection observed in the final
  Bridge driver. The native rejection at lines 162–165 is the deliberate
  mismatched admission control. The historical cause and cryptographic
  concurrency hypothesis remain unresolved. No new investigation was performed.
- **Q15-B** Recurrent JOIN exhaustion and singleton views. In the final
  Bridge transcript the preferred replacement JVM 285041 saw two such
  events at lines 284 and 374. After total outage JVM 290688 saw another
  at line 504. Line 532 confirms the later functional recovery assertion.
  The [first run](Mechane-Mesh-Corrective-03-evidence/bridge-first.txt)
  also recorded three singleton events. Neither run proves routing eligibility
  or discovery convergence in every domain of the same returning JVM.
- **Q15-C** The native probe observed restored links. The Bridge driver
  lacks per-domain measurements of all configured router links and their
  corresponding operational-state reports. Recurrence there is undetermined.
  Successful socket recovery cannot establish this obligation.

## Package verification

This is the current Increment 03 candidate. The earlier verification and
Q15 observations above remain attributable to the preceding layout.
The package change kept the existing Maven modules and dependency direction.
Both Java build directories were moved aside before offline test compilation
to exclude stale classes. The [reproduction commands](Mechane-Mesh-Corrective-03-evidence/README.md)
now reference the revised probe and checks.

| Check | Result |
| --- | --- |
| [Package and artifact checks](Mechane-Mesh-Corrective-03-evidence/component-layout/checks.txt) | PASS. Package declarations match source paths, no flat production or test binaries remain, and the Node fixture jar contains the relocated helpers. The source and bytecode match the requested 21 Node and 10 Bridge top-level types. javap confirms private callbacks and event writers, package access for relay and routing helpers, a protected WebSocketGateway constructor and no routing table on MeshDiscovery. |
| [Java regression](Mechane-Mesh-Corrective-03-evidence/component-layout/regression.txt) | PASS, 688 cases including all 11 Node cases. Zero failures, errors or skips. Known Foundation and Moirai test fixture destruction diagnostics remain. |
| [Python regression](Mechane-Mesh-Corrective-03-evidence/component-layout/python.txt) and [CBOR boundary](Mechane-Mesh-Corrective-03-evidence/component-layout/cbor-boundary.txt) | PASS, eight tests and exact enriched field and payload comparison. The shared vectors ran in both languages. The 1,048,576-byte base passed and the next byte failed. Enrichment produced 1,075,606 Python bytes and 1,075,617 Java bytes. |
| [Weld restart](Mechane-Mesh-Corrective-03-evidence/component-layout/replacement.txt) | PASS, 18 selections across six domains, distinct endpoint Instances, separate budgets, STOPPED replacement, changed port, stable identities and release. |
| [Native transport](Mechane-Mesh-Corrective-03-evidence/component-layout/native.txt) | PASS. Eight CBOR interactions, negative controls, 3 → 2 → 3 and 0 → 3 recovery, three replacement intervals and port reuse. The controlled post-termination rejection still emits JGRP000053. |
| [Strict JavaDoc](Mechane-Mesh-Corrective-03-evidence/component-layout/doclint.txt), [Node isolation](Mechane-Mesh-Corrective-03-evidence/component-layout/node.txt) and [dependency tree](Mechane-Mesh-Corrective-03-evidence/component-layout/tree.txt) | PASS. No added Maven dependency or module. |
| [Bridge transport](Mechane-Mesh-Corrective-03-evidence/component-layout/bridge.txt) | PASS for the exercised assertions, qualified by Q15-B. Verified six-domain affinity, bidirectional exchanges, provenance, rejection, withdrawal, isolated failover and rediscovery. After total outage, line 458 records recovery with stable identities and seven expected Python dispatches without duplicates. All 36 ports were released. |

### Current recovery observations

- **Q15-A remains open.** No unexpected authentication rejection appeared
  in the current Bridge transcript. The native driver deliberately mismatched
  credentials at lines 161–163. The historical cause and concurrency
  hypothesis remain unresolved. No authentication changes were made.
- **Q15-B recurred.** Preferred Bridge JVM 340224 logged JOIN exhaustion
  and singleton views at lines 272 and 304. Non-preemption passed at line
  394. After total outage, JVM 344696 logged another singleton at line
  430. Lines 432 and 453 show messages dropped in both directions between
  members of different views. The [intermediate run](Mechane-Mesh-Corrective-03-evidence/package-review/bridge.txt)
  also logged three singleton events at lines 280, 398 and 534, as did
  the earlier candidate. The evidence does not establish convergence for
  all six domains.
- **Q15-C remains unverified for Bridge recovery.** The native driver
  restored three links at lines 171 and 176. The Bridge driver cannot
  establish per-domain link counts and corresponding reported operational
  state during recovery. Recurrence is undetermined.

## Review boundary

Increment 04 still owns controller specialisation and MeshManagement,
independent gateway lifecycle, registration and wellbeing, readiness,
partial-start cleanup and ordinary versus terminal choreography. Confirm
the WebSocket-facing Topic binding and readiness criteria there. Existing
session ownership, reachability reassessment, generation safety and
Python registration qualifications remain for later authority. The
capacity limits here do not establish atomic retirement. Consolidated
assurance, managed executions, production providers, WildFly and the full
integrated solution gate were outside this branch increment. No later
increment was started. Stop for Solution Architect review.

## Solution Architect disposition at Corrective Increment 04 assignment

**ACCEPTED WITH QUALIFICATIONS.** The Solution Architect accepted Q05–Q08
as addressed within scope. Q02 and Q13 retain their documented dependencies
on Corrective Increment 04. Q15-A, Q15-B and Q15-C remain unresolved.
Original Increment 1 retains historical qualified acceptance. Original
Increment 2 remains on hold.
