# Mechane-Mesh foundation design

This scratchpad records the Solution Architect’s agreed design under the existing
branch-scoped engineering dispensation for `feature/BL-0016-Mechane-Foundation`.
Formal reconciliation remains open. This note authorises no implementation.

## 1. Mesh boundaries and component structure

Mechane-Mesh carries communications for the machinery. Task and InformationUnit
traffic shall never traverse Mesh. Petasos is exclusively an Apache Artemis
wrapper. Mesh has no durable delivery or store-and-forward obligation.

Every ProcessingPlant shall contain exactly one MeshNodeController and exactly
six MeshNodeEndpoint instances, one per mandatory communications Mesh.

1. ControlPlane — Metrics
2. ControlPlane — Configuration
3. Logging
4. Authorisation
5. Audit
6. UserSpaceRMI

Traffic isolation and congestion management are the principal reasons for
separating these Meshes.

In Java, MeshNodeController and MeshNodeEndpoint shall extend MechaneSoftwareComponent.
Each component shall have its own identity, configuration, lifecycle, operational
state and instrumentation. In Java, each MeshNodeEndpoint shall own exactly one
JGroups Channel.

## 2. Configuration and lifecycle

All MeshNodeController and MeshNodeEndpoint configuration shall originate in the
ProcessingPlant configuration file. Bootstrap shall use local configuration
and provisioned credentials without depending on Kybernetes, Themis or other
remote infrastructure services. Python requires transport connectivity to a
MeshBridge before functional processing can start (§8.5).

ProcessingPlant shall delegate Mesh startup and shutdown choreography to
MeshNodeController. The controller shall check configuration validity before
allowing startup and coordinate endpoint startup and shutdown. Each endpoint
shall retain ownership of its channel resources and lifecycle.

## 3. MeshNodeEndpoint API

MeshNodeEndpoint shall expose a lightweight transport API broadly reflecting
JGroups communications capabilities. The conceptual operations are `registerListener`,
`rmi`, `message` and `notify`. Callers supply the destination Endpoint Instance
Topic and interaction Topic for functional sends. The endpoint neither resolves
Roles implicitly nor selects destinations. Detailed language bindings remain open.

Each endpoint maintains three distinct listener mechanisms.

```text
Map<Topic, RegisteredMethod> rmiListenerMap;
Map<Topic, List<RegisteredMethod>> messageListenerMap;
Map<Topic, List<RegisteredMethod>> notificationListenerMap;
```

### 3.1 Dispatch by interaction Topic

- **RMI_SERVER** — The Topic uniquely identifies one explicitly registered
  invocation target. Reject duplicate registration for that Topic. Invoke only
  registered targets. The request needs no separate method name.
- **MESSAGE_RECEIVER** — Multiple components may register for one Topic.
  Invoke every registered method even if another fails. Return the aggregate
  outcome in `MESSAGE_RESPONSE`. `SUCCESS` requires at least one registration
  and successful completion of every invocation. Any failure or an empty list
  yields `FAILURE`. Successful invocations carry no rollback guarantee.
- **NOTIFICATION_RECEIVER** — Multiple components may register for one Topic.
  Invoke all registered methods and calculate aggregate outcomes for local
  instrumentation. Return no application response.

### 3.2 Registration ownership

Reuse Mechane-Moirai’s component-bound credential mechanism. Require a valid
component-bound credential for registration and deregistration. Bind each entry
to its owning Component Instance Topic. During normal operation only that owner
may deregister its entries. Remove its registrations on component withdrawal.
Verify ownership locally without a remote Themis call.

## 4. Functional Integration APIs

Each functional domain shall own its Integration APIs. Examples include the
following associations.

| Integration API | Owner |
| --- | --- |
| AuthorisationIntegrationAPI | Themis |
| AuditIntegrationAPI | Kleio |
| LoggingIntegrationAPI | Echo |
| MetricsIntegrationAPI | Kybernetes |
| ConfigurationIntegrationAPI | Kybernetes |

These APIs shall use Mesh infrastructure while hiding transport implementation
details from consumers. Mechane-Mesh shall remain independent of functional
payload semantics.

Functional Integration APIs own serialisation and deserialisation of functional
parameters and return values. For RMI the sending API constructs and serialises
the ordered parameter set. The receiving API reconstructs it and invokes the
functional operation. The response carries the serialised return value or an
explicit invocation failure. Mesh shall neither marshal functional parameters
through a universal framework nor dynamically load functional payload classes.

### 4.1 Completion and failure

Mesh owns transport, dispatch, correlation, timeouts and communication failures.
RMI and MESSAGE are synchronous bounded request-response interactions. Configure
default response timeouts per endpoint and allow per-invocation overrides.
Discard and instrument late or unmatched responses. NOTIFICATION has no
application response.

A timeout leaves remote execution uncertain. Mesh shall never automatically
retry functional interactions. Functional Integration APIs decide whether to
retry. Functional rejection is distinct from communication failure.

## 5. MeshNodeController and discovery

MeshNodeController shall maintain local Mesh participation and discovery
information for its ProcessingPlant. Discovery shall use JGroups membership
views and endpoint identity announcements. The controller shall expose the
conceptual operation `Topic resolveEndpointInstance(Topic role)`.

The controller resolves an Endpoint Role Topic to an eligible Endpoint Instance
Topic. Each endpoint reports relevant communications outcomes to the controller.

- Prefer `lastGood`, the most recently successfully contacted eligible instance.
  A successful exchange establishes it even when the functional result is a
  rejection. Resolution alone never establishes it.
- Invalidate it on membership departure or confirmed communication failure.
- Without a valid `lastGood`, choose randomly among eligible instances.

## 6. Wellbeing and ComponentRegistry integration

Reuse existing Calliope Heartbeat capabilities where applicable. Heartbeat
assessment shall operate at two distinct levels.

### 6.1 Endpoint-level wellbeing

Each MeshNodeEndpoint shall send and receive heartbeats over its own Mesh.
Endpoint health observations shall inform `MeshNodeController.Wellbeing`.

### 6.2 ProcessingPlant-level wellbeing

`MeshNodeController.Wellbeing` shall exchange macro-level heartbeats with peer
controllers. These heartbeats shall carry ProcessingPlant wellbeing information
over **ControlPlane — Configuration**. ControlPlane — Metrics shall not carry
this exchange.

### 6.3 ComponentRegistry reporting

`MeshNodeController.Wellbeing` shall act as an agent for Kybernetes’
GlobalComponentRegistry. Conceptual operations include `sendHeartbeat()`,
`receiveHeartbeat()` and `reportHealth()`.

Health reporting shall use the GlobalComponentRegistry API to add, update and
remove relevant component observations. Kybernetes retains ownership of the
authoritative registry and its underlying mutations.

## 7. Execution model

In Java the MeshNodeController shall have one Moirai-managed primary-service execution.
Each MeshNodeEndpoint shall have one of its own. These executions sustain autonomous
behaviour, including wellbeing assessment, channel management and coordination.

Functional Integration API calls shall run synchronously in the caller’s
execution context unless explicitly designed otherwise. Primary-service
executions shall never serve as implicit dispatch queues for synchronous calls.

Preserve the inherent execution and concurrency behaviour of JGroups and Apache
Camel. Moirai need not manage every JVM thread. Introduce additional managed
executions for load management, transformation, credential stewardship or other
purposes only when subsequent requirements justify them.

Python participants shall meet equivalent architectural obligations through
native Python mechanisms. Literal Java inheritance, CDI and Moirai implementation
mechanisms are unnecessary.

### 7.1 ProcessingPlant shutdown

Stage 06 terminates Moirai-managed Mesh primary-service executions. At stage 07
the ProcessingPlant shutdown execution synchronously invokes Mesh shutdown
through the controller. Close JChannels, WebSockets, listeners and GossipRouters
without depending on Moirai-managed execution, Echo, remote authorisation or
remote audit. Local-Logger remains available.

## 8. MeshBridge

MeshBridge shall extend ProcessingPlant and inherit its controller, six
endpoints and other ProcessingPlant infrastructure. Each MeshBridge shall
also provide six independent MeshRepeater instances and WebSocket/JGroups
bridging for all six Meshes. Deploy N redundant MeshBridge
ProcessingPlants with N > 2. Do not hard-code three.

### 8.1 MeshRepeater

Each MeshRepeater shall extend MechaneSoftwareComponent and wrap exactly one
JGroups GossipRouter. Reuse Pegacorn’s straightforward GossipRouter pattern.
Do not build a bespoke routing or repeating engine.

Allocate repeater resources independently for each Mesh. Each repeater shall
own its configuration, lifecycle, operational state, instrumentation and one
Moirai-managed primary-service execution.

### 8.2 WebSocket/JGroups bridge

Participants without native JGroups support, initially Python participants,
shall initiate persistent bidirectional WebSocket connections. Each Python
ProcessingPlant shall have six independent logical MeshNodeEndpoints with a
separate WebSocket connection for each Mesh. Python participants shall expose
no HTTP callback endpoints.

Python endpoints shall provide communications capabilities logically equivalent
to Java endpoints. The bridge shall support RMI, messages, notifications and
heartbeats in both directions.

### 8.3 Bridge transparency

Use the same CBOR parcel contract over JGroups and WebSocket. One WebSocket
binary message carries exactly one parcel. MeshBridge may inspect the envelope
for routing and enrich it with its own validated `bridgeWebSocketId` and
`bridgeJGroupsId`. It may encode a new immutable envelope for forwarding.
This supersedes the requirement for byte-for-byte equality of the whole parcel.

Preserve the original source and destination identities, parcel and correlation
identities, interaction semantics, functional payload type and every functional
payload byte. MeshBridge shall never deserialise, transform or reinterpret
functional payload content, resolve functional destination Roles, execute
functional operations, substitute endpoint identities or make functional
authorisation decisions.

### 8.4 Bridged participant discovery

On connection the Python endpoint announces its Concept, Role and Instance
Topics. Before advertising reachability, MeshBridge shall validate the
authenticated WebSocket participant’s identity and entitlement to announce
that endpoint against permitted configuration. Associate the validated
endpoint with its owning plant and live WebSocket connection, then advertise
its identity and reachability to the corresponding JGroups Mesh. Withdraw
obsolete associations on connection loss. Repeat validation on authenticated
reconnection before restoring the association and advertisement.

Reuse MeshNodeController discovery and ComponentRegistry mechanisms. Role
resolution returns the actual destination Endpoint Instance Topic. Transport
mappings identify the current bridge. The bridge assumes no ownership of the
endpoint identity. Introduce neither proxy functional identities nor a separate
functional endpoint registry.

### 8.5 Affinity and failover

Each Python ProcessingPlant configures one shared affinity-ordered list of
MeshBridge addresses. All six endpoints independently establish and maintain
one active WebSocket connection each, following that ordering for connection
and failover. Preserve each Endpoint Instance Topic throughout reconnections
and failover within the same ProcessingPlant lifetime.

Failover is non-preemptive. Recovery of a preferred bridge shall leave healthy
connections intact. Active-active sockets and associated duplicate parcel
suppression are unnecessary. If no bridge is reachable, remain in startup
and retry periodically. Functional processing requires all six connections.

## 9. MechaneMeshParcel and wire encoding

The immutable parcel follows **Just-Enough-Information** and is independent of
language and transport. Use [RFC 8949 CBOR](https://www.rfc-editor.org/rfc/rfc8949)
with explicit field conversions.

| Attribute | Semantic type | CBOR representation |
| --- | --- | --- |
| parcelVersion | Integer, initially 1 | Integer |
| parcelId | Topic | Text string |
| correlationId | Topic where applicable | Text string or null |
| sourceId | Originating MeshNodeEndpoint Instance Topic | Text string |
| targetId | Destination MeshNodeEndpoint Instance Topic | Text string |
| bridgeWebSocketId | Participating MeshBridge WebSocket-facing endpoint Topic | Text string when present |
| bridgeJGroupsId | Participating MeshBridge JGroups-facing endpoint Topic | Text string when present |
| interactionType | MechaneMeshInteractionTypeEnum | Enumeration name as text |
| interactionTopic | Topic | Text string |
| sendInstant | Instant | ISO-8601 UTC text string |
| expiryInstant | Absolute exclusive expiry Instant | ISO-8601 UTC text string |
| payloadType | Topic | Text string |
| payload | Binary content | Native byte string |

The CBOR keys `sourceId` and `targetId` replace `source` and `target`.
Do not emit duplicate aliases. For communications that do not traverse a
MeshBridge, omit both bridge keys entirely. For a bridge crossing, the
identifiers always name the respective transport-facing endpoints, regardless
of direction. They do not swap on the return path.

These four Topics provide architectural provenance and identity correlation
keys. They do not independently prove cryptographic origin. Section 8.3
governs enrichment and payload preservation.

Encode Topics as their Topic text and enumeration names exactly as listed below.
A response’s `correlationId` identifies the originating request’s `parcelId`.
Protect binary contents defensively against mutation on input and access.
Derive size from the payload. No separate size field is maintained.

The interaction types are `RMI_REQUEST`, `RMI_RESPONSE`, `MESSAGE`,
`MESSAGE_RESPONSE`, `NOTIFICATION`, `HEARTBEAT_CHALLENGE`,
`HEARTBEAT_RESPONSE` and `ENDPOINT_ANNOUNCEMENT`.

Exclude Java object serialisation, fully qualified Java class names, reflection
artefacts, Base64 payloads and language-specific default object mappings.
Use Jackson CBOR in Java and the corresponding Python cbor2 map representation.

<a id="mesh-trust"></a>

## 10. Accepted Solution Architect decisions for R1

Mechane-Mesh adopts **explicitly trusted cluster membership** under the
[Harmonia security principle](Todo-ArchitectureSecurityPrinciple-01.md).
Require both mutual TLS and authenticated cluster admission. Use externally
provisioned ProcessingPlant credentials, certificate-bound Role Topics and
explicitly trusted MeshBridge infrastructure. Correlate architectural
identities and provenance with observed membership and registered endpoints.
Authenticated membership grants no unrestricted functional authority.
Themis independently authorises functional operations.

Kybernetes monitors membership, topology and wellbeing. Echo provides
actionable diagnostics without PHI or credentials. Kleio retains durable
audit evidence where applicable. Diagnostic reporting cannot substitute for
required audit evidence. These responsibilities preserve the bootstrap and
shutdown independence in §§2 and 7.1.

Support standalone Linux files, Compose mounted secrets, Swarm secrets and
Kubernetes/OpenShift secret volumes. Introduce no bespoke secrets manager.
Transport private keys never form part of parcel provenance.

### AD-01 — Trusted MeshBridge

MeshBridge authenticates participants, validates endpoint announcements and
advertises authenticated reachability. Peers trust validated advertisements
from authenticated bridges. Themis retains functional authorisation. R1 does
not mandate end-to-end cryptographic parcel signing.

### AD-02 — One identity per ProcessingPlant

Every endpoint and repeater shares its owning plant’s transport credentials.
Replicas may have independently issued certificates for the same Role Topic.
They need not share private keys.

### AD-03 — X.509 mutual TLS

Require mTLS for JGroups TCP, TUNNEL/GossipRouter and Python–MeshBridge WSS
independently of Themis. Heartbeat challenge-response assesses wellbeing only.
Actual enforcement requires executable verification.

### AD-04 — External provisioning

Deployment infrastructure issues, distributes, protects and renews credentials
and trust anchors. Configuration references files only. Load them during plant
initialisation. Missing, invalid, expired or untrusted credentials shall prevent
authenticated connectivity. Replacement requires a controlled ProcessingPlant
restart. Dynamic reload and automated issuance are outside R1.

### AD-05 — Role binding

An X.509 URI Subject Alternative Name carries the ProcessingPlant Role Topic
and establishes entitlement to that Role. The plant generates its Instance
Topic locally and keeps it out of the certificate. Independently certified
replicas may assert the same Role.

<a id="revised-ad-06"></a>

### AD-06 — Endpoint identity correlation, validation and anomaly reporting

**ACCEPTED — REVISED**

This disposition supersedes the previous mandatory endpoint assurance gate.

- Validate announcements against available authenticated identity associations
  and permitted configuration. Associate Endpoint Instance Topics with their
  owning ProcessingPlant identities.
- Correlate parcel provenance with observed JGroups membership, WebSocket
  connection identity and registered endpoint relationships, as applicable.
- Reject inconsistent, conflicting or unauthorised claims where detectable.
  Detect and promptly report unexpected membership and identity changes.
- Preserve provenance for downstream Themis functional authorisation,
  operational diagnostics and audit. Distinguish observed associations from
  asserted identities.
- Withdraw obsolete identity and reachability associations following
  departure, disconnection or applicable expiry.

MeshBridge shall validate authenticated WebSocket participants and their
entitlement to announce endpoint identities before advertising reachability
as specified in §8.4. Themis remains independently responsible for functional
authorisation.

#### Explicit residual security risk

The investigated stock mechanisms in JGroups 5.4.4.Final do not provide
independently verifiable individual parcel-origin authentication across
GossipRouter-mediated communications. A compromised but legitimately admitted
member may forge an otherwise plausible originating identity claim. Such a
claim could misattribute an operation or its provenance even when membership
appears normal.

Identity correlation and anomaly detection reduce this risk but cannot
eliminate it. Independent functional authorisation and component ownership
boundaries limit the consequences. The accepted layered security model
retains this risk without claiming cryptographic assurance of individual
parcel origin. R1 requires neither end-to-end parcel signing nor a bespoke
authentication protocol.

<a id="open-engineering"></a>

## 11. Accepted delivery and reachability decisions

The originating MeshNodeEndpoint sets `Instant expiryInstant` once. RMI_REQUEST
and MESSAGE use the effective response timeout, including overrides. A
HEARTBEAT_CHALLENGE uses its response window. Each response retains its
request deadline and must be suppressed if already out of time. NOTIFICATION
uses an independently configurable lifetime. ENDPOINT_ANNOUNCEMENT uses a
bounded discovery lease renewed by fresh announcements. Deployment requires
reasonably synchronised clocks. MeshBridge preserves expiry. Reconnection and
retransmission cannot extend it. Reject and instrument arrivals at or past
expiry before functional dispatch. Expiry alone never interrupts work in progress.

Rely on transport duplicate suppression. Test duplicate delivery during failure
and recovery. A Mesh duplicate cache requires executable justification and
separate approval. Mesh never retries functional interactions automatically.
Functional Integration APIs own retry decisions and operation idempotency.

If multiple valid Bridge associations claim one Endpoint Instance Topic,
detect, instrument and report the conflict. Exclude that endpoint from
resolution until membership, Heartbeat and expiry establish unambiguous valid
reachability. Never choose an arbitrary association. Introduce no distributed
lock or additional consensus mechanism.

## 12. Accepted implementation sequence

1. **Native Java Mesh** covers the parcel and CBOR, listener registration and
   dispatch, JGroups MeshNodeEndpoint, MeshNodeController, MeshRepeater,
   authentication, identity correlation and native Java transport verification.
2. **MeshBridge and Python** covers WebSocket transport, MeshBridge ProcessingPlant,
   native Python participants, provenance enrichment, bridged discovery and
   reachability, affinity-based non-preemptive failover and concurrent Bridge ownership.
3. **ProcessingPlant integration and assurance** covers all six mandatory domains,
   full ProcessingPlant lifecycle integration, Moirai execution management,
   metrics and wellbeing integration, failure recovery and WildFly verification.

The separate assignment authorises only Increment 1. See the
[engineering notes](Mechane-Mesh-Increment-01-engineering-notes.md) for the
native bindings, stock admission selection, verification and remaining limits.
Whole MeshBridge JVM loss and stale withdrawal ordering require subsequent
verification. Formal Enterprise Architecture reconciliation remains open.
