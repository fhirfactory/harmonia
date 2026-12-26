# Mechane-Mesh authentication investigation

## Current Solution Architect disposition

The Solution Architect accepts these findings as engineering evidence and
adopts the [trusted cluster membership model](Todo-MechaneMesh-01.md#mesh-trust).
[Revised AD-06](Todo-MechaneMesh-01.md#revised-ad-06) requires identity
correlation, validation and prompt anomaly reporting. A compromised admitted
member may still assert a plausible false origin across GossipRouter.
The layered model explicitly retains that risk.

**The original AD-06 executable failure remains historically valid.** No
historical failure becomes a PASS. This disposition records no new test
result. No additional investigation of bespoke authentication or parcel
signing is required at this stage.

The original §7 text of AD-06 and the earlier whole-parcel comparison in
§2 are superseded. AD-01 through AD-05 remain unchanged. Transport
authentication and authenticated cluster admission are both required.
The stock admission configuration still needs selection and verification.

The [current design](Todo-MechaneMesh-01.md) §§8.3 and 9 permit validated
bridge provenance enrichment while preserving functional payload bytes.
[Outstanding engineering considerations](Todo-MechaneMesh-01.md#open-engineering)
remain open.

---

**Historical investigation record.** The original wording below preserves
the evidence, qualifications and recommendations at the time of investigation.
The disposition above supersedes conflicting requirements and proposals.

Branch-scoped engineering investigation for `feature/BL-0016-Mechane-Foundation`.
The [consolidated design](Todo-MechaneMesh-01.md) supplies the requirements.
AD-01 through AD-06 supersede the earlier alternatives. The original source
investigation is distinct from the [executable study](Investigation-MechaneMesh-Transport-PoC-01.md).

## 1. Executive findings

The Solution Architect accepted plant-scoped X.509 mTLS and trusted bridges.
Proving the binding from a connection to an endpoint remains essential.
A downstream TLS session authenticates the router while a parcel carries
a separate origin claim.

## 2. Verified baseline and limits

| Evidence | Finding |
| --- | --- |
| [Parent POM](../../pom.xml) | Java release 21. Current Mechane modules are Foundation and Moirai. |
| [Foundation](../../mechane/mechane-foundation/pom.xml) and [Moirai](../../mechane/mechane-moirai/pom.xml) | Jakarta APIs and Weld SE 5.1.2.Final for tests. Neither establishes a deployed MeshBridge runtime. |
| [Themis Central](../../themis/themis-central/pom.xml), [Satellite](../../themis/themis-satellite/pom.xml), [Echo Central](../../echo/echo-central/pom.xml), [Satellite](../../echo/echo-satellite/pom.xml), [Kybernetes Central](../../kybernetes/kybernetes-central/pom.xml), [Agent](../../kybernetes/kybernetes-agent/pom.xml), [Kleio Core](../../kleio/kleio-core/pom.xml) | All seven direct declarations specify `org.jgroups:jgroups:5.4.4.Final`. Matching binary and source archives are locally present. Other cached versions supply no evidence of the deployed version. |
| [Historical Iris description](../modules/iris.md) | WildFly 31.0.1.Final is a reference point only. No pinned MeshBridge distribution, provisioned WebSocket subsystem or effective server module version was established. Validate against the selected image, including class loading and JGroups provenance. |
| Local Python environment | CPython 3.12.3 with websockets 10.4. No cbor2 import found. These observations do not select deployment versions. |

The [Themis stack builder](../../themis/themis-core/src/main/java/net/fhirfactory/harmonia/themis/core/distribution/JGroupsTransportConfiguration.java)
uses TCP, TCPPING, SYM_ENCRYPT with AES and AUTH with FixedMembershipToken.
It takes external key settings and renders a password into transient stack XML.
Never persist or log that rendering. Themis channel classes, Kybernetes
`JGroupsCentralMesh` and `JGroupsAgentStateListener`, Echo `JGroupsEventSender`
and `JGroupsLogCentralReceiver`, and Kleio `ProtectedAuditChannel` use fixed
membership. Physical host checks do not identify six co-located endpoints.
This inspection established no existing Harmonia Mesh TUNNEL mTLS deployment.

In the adjacent `../pegacorn-buildingblocks` checkout, `endpoints` contains
`JGroupsAdapterBase.establishJChannel`, which loads a stack file, names the
channel, attaches an RPC dispatcher and connects. In `edge/interzonerepeater`,
`InterZoneRepeater` creates separate GossipRouters by address and port and
starts them independently. Reuse that resource separation. Its dispatcher,
retry logic and security assumptions do not define Harmonia’s contract.

### CBOR dependency assessment

No direct Jackson CBOR dependency was found in the POMs. Jackson 2.18 source
shows `CBORGenerator.writeBinary` emitting a native byte string and
`CBORParser.getBinaryValue` reading binary data. Evaluate
`com.fasterxml.jackson.dataformat:jackson-dataformat-cbor` with matching
Jackson Core, checking WildFly module alignment. Streaming avoids a requirement
for functional class binding. Python cbor2 provides `dumps` and `loads` with
native bytes, strings, integers and null. Neither library version is selected.

Use explicit Topic text, UTC Instant text and exact enum names. Avoid default
datetime tags, object mappings and string-reference extensions. Check the CBOR
type before accepting binary content. Agree the outer container, field keys,
timestamp precision, duplicate/unknown field handling and size limits. Verify
both directions with common reference parcels, including null correlation,
arbitrary bytes and every interaction type. Compare bridge input and output
byte-for-byte, including fragmented WebSocket messages after reassembly.

## 3. JGroups security in 5.4.4.Final

Findings below refer to the release source in §11.

| Mechanism | Verified scope | Consequence |
| --- | --- | --- |
| AUTH | Intercepts GMS join, join with state transfer and merge requests. Coordinator response authentication defaults on. Token-dependent. | Does not authenticate a router socket, every parcel or a Topic. A first member can form a view without proving membership to an existing coordinator. |
| FixedMembershipToken, X509Token, Krb5Token | Fixed membership compares physical addresses. X509Token protects a pre-shared authentication value. Kerberos token support exists. | Network location and shared tokens provide limited identity. X509Token is distinct from TLS client certificates. Kerberos adds credential and service dependencies. |
| SASL | No SASL protocol class in the inspected 5.4.4.Final source or binary. | Do not design around historic SASL examples. JDK SASL APIs alone supply no JGroups protocol. |
| SYM_ENCRYPT | Members load the same pre-provisioned group key. | Can conceal protected message content from routers outside the group. Requires coordinated replacement per Mesh when access changes. Shared possession cannot distinguish members. Do not infer integrity from the AES setting alone. |
| ASYM_ENCRYPT | Distributes a symmetric group key using asymmetric mechanisms. Supports external key exchange, including SSL_KEY_EXCHANGE. Ordinary leave rekey is opt-in and coordinator departure rekey defaults on. | Adds coordinator, merge, key distribution and recovery concerns. Authenticate admission and key exchange. A key exchange SSL socket does not secure TUNNEL. Check additional reachability before choosing it. |
| TCP with TLS | TCP installs a TLS socket factory. Direct peer connections can require client certificates. | Protects each peer link for confidentiality and integrity. Requires direct reachability, discovery and expected peer checks. Separate discovery or failure-detection sockets need independent review. |
| TUNNEL with TLS | TUNNEL passes its socket factory to RouterStubManager and blocking TcpClient. GossipRouter has its own TLS factory and blocking TcpServer. | Protect both legs independently. The router sees forwarded traffic unless additional content protection applies. Client and router configuration are separate. |

### Socket and membership consequences

- `util/TLS` defaults to client authentication `NONE`. Require `NEED` on
  accepting sockets. Use blocking sockets on both sides. The router CLI rejects
  NIO with TLS and the NIO path cannot be assumed equivalent. Inspect embedded
  router configuration separately from command-line setup.
- TLS accepts keystore, alias, truststore, protocol and provider settings.
  The inspected factory sets server SSL parameters. Automatic expected-host
  verification on outgoing JGroups sockets was not established. Require
  demonstrable expected router or peer identity checks in addition to chain
  validation. SNI matching alone is insufficient. Keep diagnostics disabled
  or independently protected since the router creates diagnostics before TLS.
- TUNNEL uses PING in the shipped example. TCPGOSSIP is a discovery alternative
  for direct transports. Its inspected stub creation does not show the same
  TLS factory handoff as TUNNEL. Do not assume TCP TLS protects discovery.
- Configure each Java channel with its own Mesh’s routers on all N bridges.
  Isolate listeners, permitted identities and cluster names per Mesh. Routers
  do not synchronise membership tables. Members need overlapping reachable
  routers. Monitor registrations, changing views, partitions and recovery.
- The tagged manual describes trying routers until a send succeeds. In
  `TUNNEL.DefaultTUNNELPolicy`, both send paths use `forAny`, which chooses
  one random connected stub. Send exceptions are logged and no stub means no
  action there. Stub reconnection (default interval 5 seconds) and protocol
  retransmission do not guarantee immediate alternate delivery or functional
  completion. Keep bounded correlation, no automatic functional retry and
  the distinction between timeout and confirmed communication failure.
- On departure invalidate affected `lastGood` associations. On rejoin or
  merge revalidate admission, current identity and reachability before
  selection. A membership view alone cannot validate a bridged endpoint.

## 4. WebSocket authentication

Server-authenticated WSS gives Python confidentiality, integrity and assurance
of the bridge when the chain and expected DNS name validate. It leaves client
identity open. Mutual TLS adds evidence of possession of the provisioned
client key before the WebSocket upgrade.

WildFly 31 documents an Undertow HTTPS listener referencing an Elytron
server SSL context with a key manager, trust manager and `need-client-auth`.
Use a listener requiring client certificates, with an authenticated web
security domain and certificate-to-principal mapping. Jakarta WebSocket
2.1 exposes `HandshakeRequest.getUserPrincipal()`. A trusted TLS connection
does not guarantee a populated or suitably specific application principal.
Prove the selected WildFly profile supports the upgrade and mapping. Reject
missing or unmapped principals before any advertisement. Terminate TLS at the
bridge or use pass-through routing. An arbitrary forwarded header is inadequate.

Python’s `ssl.create_default_context` supports trusted CA files and hostname
verification. `SSLContext.load_cert_chain` accepts PEM certificate chains and
keys. The websockets client accepts that context for WSS and bytes for binary
messages. Check the configured name for **each** affinity address. Every bridge
must recognise the same authorised participant scope while retaining its own
server identity. No HTTP callbacks or application password exchange are needed.

## 5. Comparative assessment

| Option | What it establishes | Operational cost and fit |
| --- | --- | --- |
| Existing fixed AUTH plus shared encryption | Host filtering and group secrecy | Simple on stable networks. Poor fit for mobile identities and leaves router admission separate. |
| Direct TCP mTLS | Peer link protection | Fewer intermediaries, more peer connectivity. Does not implement the agreed repeater topology on its own. |
| TUNNEL mTLS plus WSS mTLS | Authenticated adjacent connections on both transports | Reuses JSSE, Elytron and Python SSL. Requires trusted routers and enforceable principal bindings. Accepted for R1. |
| Add group encryption | Java group content protection across router hops | Extra keys and rotation. A participating bridge still handles the parcel. Does not prove individual authorship. |
| Independently verifiable origin evidence | Potential destination assurance across intermediaries | Requires a separately agreed standard, key scope, replay policy and wire compatibility. Outside the current parcel decision. |

## 6. Identity and trust boundaries

A ProcessingPlant credential identifies a deployed workload. Its six endpoints
have distinct Instance Topics. A Concept classifies an endpoint and a Role
describes what it may offer. None of these self-announced strings is proof.
Moirai credentials establish local listener ownership only.

Apply AD-06 at announcement and on every subsequent origin claim. Authenticate
again on reconnection. Withdrawal must respect the current association.

**Enforcement gap.** GossipRouter registration handles JGroups group and
address data. The reviewed stock path does not establish a certificate-to-Topic
binding or deliver the original TLS principal to recipients. A bridge can check
its Python socket locally, but Java recipients also need evidence that the
advertiser is an authorised bridge. A shared trust anchor, cluster name or
source field cannot supply that evidence. Do not assume a generic router can
police functional identities. Determine whether approved runtime facilities
can enforce these bindings, or require independent origin evidence. Do not
introduce a bespoke router or a second registry.

## 7. Accepted Solution Architect decisions for R1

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

### AD-06 — Mandatory endpoint assurance

Validate announcements against the authenticated plant and its permitted
endpoint configuration. Associate Endpoint Instance Topics with that plant
and check every subsequent parcel origin against the association. MeshBridge
must apply equivalent checks before advertising bridged participants. Reject
and instrument conflicting or unauthorised claims. Transport authentication
alone cannot be assumed to establish origin across a router or bridge.
Demonstrable enforcement is mandatory for implementation acceptance.

## 8. Credential provisioning and lifecycle

Use configuration references to files only. Provision certificates with
appropriate client/server usages, bridge DNS names, private keys, trust anchors
and any store passwords separately. Java can consume PKCS12 stores and Python
PEM files from the same issuer. Restrict mounts to the relevant service, keep
private material out of logs and images, and never forward a private key or
TLS session credential in a parcel.

| Environment | Provisioning and update |
| --- | --- |
| Standalone Linux | Service-owned restricted files, atomic replacement of a consistent set, controlled restart. |
| Docker Compose | Grant file-backed secrets per service under `/run/secrets`. Protect the host originals and recreate containers on replacement. |
| Docker Swarm | Use service-scoped secrets. Roll new versioned secrets through service updates before retiring old grants. |
| Kubernetes and OpenShift | Mount read-only Secret volumes with suitable permissions for the service UID. Allow for projected update delay. Avoid subPath for automatic updates. Roll plants through controlled restarts. |

Distribute trust changes before changing leaves. Stage replacements across
redundant plants with a controlled restart for every credential change.

Monitor expiry locally. Define maximum session age and how revoked credentials
are denied, including existing connections and resumed sessions. Short-lived
certificates and locally distributed revocation information can limit online
dependencies. Agree freshness and outage handling before relying on them.
On compromise withdraw affected routes, disconnect affected sessions, deny
re-admission and reprovision. No fallback to unauthenticated transport.

Invalid local material blocks readiness with safe diagnostics. For unavailable
bridges retry periodically in configured affinity order. Each Python endpoint
holds one active connection, retaining its identity on failover. Do not preempt
a healthy connection on preferred bridge recovery. Start functional work only
with all six connected. In shutdown stop managed executions at stage 06 and
close synchronously at stage 07 using Local-Logger without remote dependencies.

## 9. Pre-PoC review checks

Before implementation acceptance, verify the following in the actual runtime.

- Confirm deployed library versions, TLS peer checks in both directions,
  certificate-to-principal mapping and per-Mesh admission. Test missing,
  expired, revoked, wrong-name and wrong-domain credentials.
- Demonstrate rejection of unauthorised Topic claims, duplicate ownership,
  invalid bridge advertisements and mismatched parcel sources. Prove stale
  withdrawals cannot erase a valid reconnection.
- Exercise N > 2 routers, partial overlap, partition and merge, bridge loss,
  cold start without Themis, staggered renewal, unavailable remote services
  during shutdown and the stage 06/07 handoff. Verify bounded outcomes.
- Verify Java/Python CBOR interoperability and preservation of opaque payloads.
  Confirm that a blocked or rejected functional operation remains distinct
  from a failed transport. See the separate PoC report for executable results.

## 10. Residual implementation questions

Confirm the native origin evidence and bridge identification path, precedence
of overlapping claims and stale withdrawals, WildFly profile, session expiry
and revocation policy, and detailed wire bindings. These questions do not
reopen the trust model, certificate granularity or restart requirement.

## 11. References and reproducibility

- [JGroups 5.4.4.Final source archive](https://repo.maven.apache.org/maven2/org/jgroups/jgroups/5.4.4.Final/jgroups-5.4.4.Final-sources.jar)
  inspected from the Maven cache. Local SHA-256
  `b7feb2f30bf736b5a249c4303e2f72bf49d66c4d1ab61a587cfa96346d02ad11`.
  See the [tagged manual](https://github.com/belaban/JGroups/blob/jgroups-5.4.4.Final/doc/manual/advanced.adoc)
  and [source tree](https://github.com/belaban/JGroups/tree/jgroups-5.4.4.Final/src/org/jgroups).
  Relevant paths include `protocols/{AUTH,Encrypt,SYM_ENCRYPT,ASYM_ENCRYPT,TCP,TCPGOSSIP,TUNNEL}.java`,
  `auth/`, `stack/{GossipRouter,RouterStub,RouterStubManager}.java`,
  `blocks/cs/TcpConnection.java`, `util/TLS.java` and the bundled `tunnel.xml`.
- WildFly 31 [Elytron server SSL context](https://docs.wildfly.org/31/wildscribe/subsystem/elytron/server-ssl-context/index.html)
  and [Undertow HTTPS listener](https://docs.wildfly.org/31/wildscribe/subsystem/undertow/server/https-listener/index.html).
  [Jakarta WebSocket 2.1](https://jakarta.ee/specifications/websocket/2.1/),
  also checked in the cached 2.1.1 `HandshakeRequest.java`.
- [Python 3.12 SSL](https://docs.python.org/3.12/library/ssl.html) and
  [websockets 10.4 client](https://websockets.readthedocs.io/en/10.4/reference/client.html).
- [RFC 8949](https://www.rfc-editor.org/rfc/rfc8949.txt),
  [Jackson CBOR generator](https://github.com/FasterXML/jackson-dataformats-binary/blob/2.18/cbor/src/main/java/com/fasterxml/jackson/dataformat/cbor/CBORGenerator.java),
  [parser](https://github.com/FasterXML/jackson-dataformats-binary/blob/2.18/cbor/src/main/java/com/fasterxml/jackson/dataformat/cbor/CBORParser.java)
  and [cbor2 usage and type mappings](https://cbor2.readthedocs.io/en/latest/usage.html).
- [Compose secrets](https://docs.docker.com/compose/how-tos/use-secrets/),
  [Swarm secrets](https://docs.docker.com/engine/swarm/secrets/),
  [Kubernetes Secrets](https://kubernetes.io/docs/concepts/configuration/secret/)
  and [OpenShift pod secrets](https://docs.redhat.com/en/documentation/openshift_container_platform/4.16/html/nodes/working-with-pods).
