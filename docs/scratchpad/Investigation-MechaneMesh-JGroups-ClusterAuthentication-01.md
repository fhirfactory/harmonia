# Mechane-Mesh — JGroups cluster authentication literature survey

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

The four proposed Topic identifiers in §8 are now accepted. The earlier
recommendation to keep them local and the unchanged-envelope condition in
§13 are superseded. The assessments in §§7–14 address the original assurance
criterion. The proposed follow-up studies are historical recommendations,
without execution authority.

The [current design](Todo-MechaneMesh-01.md) §§8.3 and 9 permit validated
bridge provenance enrichment while preserving functional payload bytes.
[Outstanding engineering considerations](Todo-MechaneMesh-01.md#open-engineering)
remain open.

---

**Historical investigation record.** The original wording below preserves
the evidence, qualifications and recommendations at the time of investigation.
The disposition above supersedes conflicting requirements and proposals.

Branch-scoped research for `feature/BL-0016-Mechane-Foundation`. Submitted for
Solution Architect review. AD-01 through AD-06 remain accepted. The four
provenance fields, recommendations and verification plan remain proposals.

## 1. Executive findings

**No reviewed stock configuration establishes AD-06 across TUNNEL.** JGroups
can authenticate a socket peer, restrict group admission and distribute a
group key. The ordinary receiver still needs evidence linking the logical
sender of this particular message to an authenticated plant. A controller
can store that association only after some trusted component establishes it.

The most useful reuse opportunity is the separation already present in
WildFly and Infinispan. Manage TLS credentials and trust through runtime
facilities, use JGroups for membership and delivery, and keep application
identity policy explicit. Neither product documents a transferable guarantee
that every received message is independently attributable to one certificate
among mutually admitted members.

**Investigate the existing ingress interfaces before changing the parcel.**
First establish whether they expose the authenticated connection and the
origin of each delivered message together, including legitimate forwarding
and retransmission. Keep the CBOR parcel unchanged meanwhile. The proposed
identifiers improve traceability but do not supply the missing evidence.
The prior implementation hold remains warranted.

### Evidence and scope

- **Documented** means the linked manual or product guide describes the
  behaviour. **Source** means the named release code implements the indicated
  path. **Observed** refers only to the existing PoC. **Assessment** identifies
  conclusions or proposed requirements for a future experiment.
- Inputs were the [design §§5, 8–11](Todo-MechaneMesh-01.md), the
  [authentication investigation §§3–10](Investigation-MechaneMesh-Authentication-01.md)
  and the [PoC report §§4–14](Investigation-MechaneMesh-Transport-PoC-01.md).
  This survey ran no transport tests and makes no new executable pass claims.
- JGroups **5.4.4.Final** controls the applicability assessment. WildFly 40
  and Infinispan 16.3 are comparisons. Their dependency versions differ from
  Harmonia’s. Section 15 identifies the sources and release boundaries.

## 2. JGroups security architecture

The [JGroups 5 manual, §6.16](https://javagroups.sourceforge.net/manual5/index.html#Security)
separates admission and protection of group traffic. Its TLS section describes
authenticated encrypted sockets for blocking TCP and TUNNEL. Its encryption
section describes a common secret held by members. These statements answer
different questions.

| Question | Evidence available | Remaining boundary |
| --- | --- | --- |
| Who established this connection? | Validated TLS peer chain and key possession, subject to client authentication and peer policy | TLS terminates at each router and WSS server. |
| May this node join or merge? | GMS outcome and any configured AUTH check | A view records addresses. It does not distribute the verifying session. |
| Who can read the message? | TLS protects a hop. Group encryption restricts protected content to key holders. | Routers terminate TLS. Group members share group access. |
| Was content preserved? | TLS records have integrity on the connection. Group protection depends on the configured protocol, cipher and covered fields. | Neither group possession nor a byte comparison singles out an originator. |
| Who owns an endpoint? | AD-05 Role entitlement plus validated instance and endpoint associations under AD-06 | Requires evidence for every later source claim, including advertisements. |
| May a functional operation run? | Themis policy and functional security context | Transport acceptance supplies no functional permission. |

An authenticated plant can be entitled to a Role without being entitled to
every endpoint in that Role. Two replicas can hold different certificates
with the same URI SAN. A certificate identifies an authorised Role under
AD-05. The plant creates its Instance Topic locally. Each of its six endpoints
has its own Instance Topic and communications domain while sharing the plant
credential. A router and bridge endpoint within the same plant also share
credentials. The certificate alone cannot distinguish those responsibilities.

## 3. Detailed mechanism assessment

The table combines documented purposes with **5.4.4.Final source** findings
in §4. The final column is the Harmonia assessment. None of the rows alone
satisfies AD-06.

| Mechanism | Purpose, guarantee and trust assumption | TUNNEL applicability and exposed identity | AD-06 contribution |
| --- | --- | --- | --- |
| AUTH | Checks selected GMS exchanges using a configured token. Trust depends on token policy and verifier. | Runs in member stacks over TUNNEL. The verifier sees a token and GMS message. Router registration is separate. | Admission filter only. Ordinary data has no resulting authenticated principal. |
| AuthToken and AuthHeader | Pluggable token lifecycle, wire representation and boolean decision. | Token code can inspect the admission message. Its interface promises no TLS session or replicated identity record. | A custom token would require separate authority and still need a data-path binding. |
| X509Token | Uses a configured X.509 key pair to protect a common authentication value. The verifier compares the recovered value with its configuration. | Works at AUTH scope. Successful comparison establishes shared-token acceptance. | Does not verify each plant’s distinct URI SAN or prove which replica sent a parcel. |
| FixedMembershipToken, RegexMembership, Krb5Token | Apply address/name policy or use Kerberos credentials under the respective trust arrangements. | Address filters depend on meaningful mappings. Kerberos introduces its own provisioning assumptions. | No built-in Harmonia Role-to-endpoint association. Existing fixed-host checks cannot distinguish replicas by themselves. |
| SSL_KEY_EXCHANGE | Certificate-authenticated exchange with the group key server. Optional SessionVerifier inspects the SSL session. | Separate reachable SSL socket required. A TUNNEL route offers no guarantee of that connectivity. Session identity is local to key exchange. | Useful peer policy hook for key retrieval only. No message-origin export. |
| ASYM_ENCRYPT | Coordinator manages a shared traffic key with internal or external exchange. Trust depends on admission and key distribution. | Can protect content across routers. Members use the same traffic key. View checks apply on specific paths. | Useful group confidentiality and key lifecycle. No individual sender proof. |
| SYM_ENCRYPT | Members load the same pre-provisioned secret. Operators control distribution and replacement. | Can protect content through routers outside the key group. No individual credential is surfaced on receipt. | Gives no differentiation among holders. No automatic membership-driven rekey. |
| SERIALIZE | Places the inner JGroups message, including addresses and headers, in an outer payload for protection by a lower encryption protocol. | Works above encryption through TUNNEL. Outer routing data and selected GMS metadata still serve the stack. | Extends coverage. It supplies neither independent authentication nor a certificate binding. It is unrelated to functional CBOR encoding. |
| GMS, MERGE3 and views | Coordinate membership, view ordering and partition reconciliation assuming participating coordinators follow the stack. | Receivers see view IDs, member addresses and merge information. | Good lifecycle and invalidation signals. Membership does not certify endpoint ownership. |
| TCP and TLS | Blocking peer sockets can authenticate both ends under configured trust, name and client-certificate policy. | Direct transport alternative. TCP under a router connection authenticates the adjacent router or client. | Strong local peer evidence, with no automatic link to the delivered logical source. |
| TUNNEL | Carries unicast and multicast over outbound router connections. Trust is hop-by-hop under TLS. | A member authenticates routers and receives JGroups source metadata. | Supports reachability and redundancy. Original client certificate evidence does not traverse the stock path. |
| GossipRouter | Maintains per-group routes from registrations and forwards frames. TLS can authenticate a client at ingress. | Knows the client connection and registered address data. Stock routing entries contain no certified plant identity. | Candidate observation point. No standard AD-06 enforcement contract identified. |
| UUID, ExtendedUUID, NameCache, PingData, physical address cache | Name and locate logical members, optionally carrying application or topology attributes. | Can correlate logical members to transport destinations including tunnel participants. | Descriptive metadata requires independent validation. A UUID, name or IP match cannot confer ownership. |

The manual’s discussion of members leaving a group is important. When an
external key server trusts certificates, leaving the view and losing
certificate entitlement are different events. Rekeying does not itself
withdraw certificate trust. Keep credential replacement under AD-04 and
remove stale endpoint eligibility independently.

## 4. Version-specific upstream source findings

References below use paths relative to `src/org/jgroups/` in the release
[tree](https://github.com/belaban/JGroups/tree/jgroups-5.4.4.Final/src/org/jgroups).
The line ranges identify the examined version.

### 4.1 Address creation, discovery and admission

1. [JChannel](https://github.com/belaban/JGroups/blob/jgroups-5.4.4.Final/src/org/jgroups/JChannel.java#L775-L812)
   establishes a local address at channel connection, normally a random UUID.
   It records a logical name in NameCache and supplies the address to stack
   protocols. AddressGenerator and ExtendedUUID allow added metadata.
   Discovery exchanges PingData and populates routing caches. Neither process
   establishes the authenticated issuer of the metadata.
2. `protocols/pbcast/ClientGmsImpl` discovers a coordinator and requests
   admission or can form a singleton view. First-member bootstrap therefore
   cannot depend solely on a remote coordinator’s approval.
3. [AUTH](https://github.com/belaban/JGroups/blob/jgroups-5.4.4.Final/src/org/jgroups/protocols/AUTH.java#L67-L185)
   initialises its local token and attaches AuthHeader on selected outgoing
   GMS traffic. AuthHeader serialises the token type and token data. On
   receipt, AUTH invokes the local AuthToken’s `authenticate(token, message)`.
   It handles single messages and batches. The protected set includes join,
   join with state transfer and merge requests. With coordinator authentication
   enabled by default it also includes successful join responses, merge
   responses and merge-view installation. Rejected joins have distinct
   handling. Ordinary parcel messages are outside that exchange.
4. [X509Token](https://github.com/belaban/JGroups/blob/jgroups-5.4.4.Final/src/org/jgroups/auth/X509Token.java#L98-L161)
   loads certificate material, prepares the encrypted configured value and
   serialises token bytes. Verification compares the recovered value.
   The boolean success path passes the GMS message onward. It does not
   populate a certificate directory for all members.

### 4.2 View installation, departure and merge

`CoordGmsImpl.handleMembershipChange` constructs membership changes.
[GMS](https://github.com/belaban/JGroups/blob/jgroups-5.4.4.Final/src/org/jgroups/protocols/pbcast/GMS.java#L528-L688)
installs and disseminates views and sends join responses. A View carries a
ViewId and ordered member addresses. Digests concern delivery state.
`JChannel` delivers view changes to the receiver. MERGE3 detects differing
views. `pbcast/Merger` coordinates subgroup responses and merged views,
which retain subgroup membership information. AUTH checking selected merge
traffic does not constitute fresh individual authentication of every subgroup
member by every recipient.

Controller implications include invalidating departed associations and
`lastGood`, reconciling conflicting claims after a merge and checking current
eligibility before reuse. A new channel address requires fresh association.
A router reconnect can retain the channel address without any view change.
A bridged Python endpoint may disappear while the bridge stays a member.

### 4.3 Transport and message source

[TP](https://github.com/belaban/JGroups/blob/jgroups-5.4.4.Final/src/org/jgroups/protocols/TP.java#L1106-L1139)
supplies the local address for an absent source. Its comment explicitly
allows preserving an original source during retransmission on another
member’s behalf. `TP.receive` checks transport framing and version and
dispatches decoded single messages or batches. Cluster-name filtering
checks the intended cluster. JChannel ultimately hands a Message or batch
to the receiver. A transport sender, the message’s logical source and the
endpoint in a CBOR parcel have distinct semantics.

This matters even for direct TCP. `TCP.start` installs the socket factory.
`blocks/cs/TcpConnection` handles physical peer addressing. TLS trust checks
occur at connection establishment. The normal receive callback lacks a
verified member-to-session relation. **A blanket equality test between the
immediate TLS peer and every inner sender would mishandle legitimate relay
or retransmission.** Any proposed enforcement must account for these paths.

### 4.4 Router registration, transmission and recovery

- `util/TLS.createSocketFactory` builds SSL sockets. Client authentication
  defaults to NONE. Require NEED on accepting sockets, valid trust anchors,
  appropriate peer checks and explicit URI Role policy. A configured server
  SSL context alone does not establish all these conditions. The PoC added
  Role validation in its trust manager.
- [TUNNEL](https://github.com/belaban/JGroups/blob/jgroups-5.4.4.Final/src/org/jgroups/protocols/TUNNEL.java#L197-L332)
  passes its factory to RouterStubManager. Each RouterStub connects and
  registers the group, address, logical name and physical address. A
  GossipData message includes routing information, sender and message bytes.
- [GossipRouter](https://github.com/belaban/JGroups/blob/jgroups-5.4.4.Final/src/org/jgroups/stack/GossipRouter.java#L465-L482)
  associates registration data with a client address. Its Entry at lines
  759–772 stores client address, physical address and logical name.
  `receive` and `route` use group and destination to forward traffic.
  The stock [GossipData](https://github.com/belaban/JGroups/blob/jgroups-5.4.4.Final/src/org/jgroups/stack/GossipData.java)
  contract carries no validated originating certificate or plant principal.
- The destination stub dispatches GossipData to TUNNEL, which passes the
  sender and bytes to TP. The receiving TLS session ends at its router.
  Connection closure removes routes associated with that connection.
  RouterStubManager reconnects and re-registers using the existing channel
  information. Routers maintain independent maps.
- The manual describes trying multiple connections per send. The inspected
  default policy uses `RouterStubManager.forAny` with one randomly selected
  connected stub. The PoC observed late reliable delivery after reconnection.
  These facts establish neither transfer of identity state nor automatic
  functional retry.

### 4.5 Group encryption and available hooks

[SSL_KEY_EXCHANGE](https://github.com/belaban/JGroups/blob/jgroups-5.4.4.Final/src/org/jgroups/protocols/SSL_KEY_EXCHANGE.java#L324-L389)
requires client authentication by default. Its SessionVerifier can inspect
the SSLSession after handshake on the accepting and connecting paths. The
result passed up is a secret key and version. The separate key-server socket
uses an explicit IP location or physical-address resolution and configured
ports. Verify reachability independently in tunnel-only networks.

`ASYM_ENCRYPT` tracks the coordinator as key server. Ordinary departure
rekey is opt-in and coordinator change rekey defaults on. Its multicast
view check and `Encrypt` checks for older keys reason about logical membership.
`SYM_ENCRYPT` uses pre-provisioned material. [SERIALIZE](https://github.com/belaban/JGroups/blob/jgroups-5.4.4.Final/src/org/jgroups/protocols/SERIALIZE.java)
wraps and restores the message, retaining a GMS header externally when
present. None returns a per-origin certificate with a delivered message.

The documented custom socket factory, AuthToken, AddressGenerator,
MembershipChangePolicy, protocol insertion, UpHandler and Receiver are
different integration points. A socket factory sees socket construction.
An admission token sees selected control messages. A protocol can examine
message and view events. Combining them requires a trustworthy common
association. In this release GossipRouter has connection callbacks and
protected registration methods. TcpConnection holds its socket in a
protected field. These implementation details do not establish a supported
public principal-bearing registration or per-frame API. Treat reliance on
overrides or internal fields as a compatibility decision.

## 5. WildFly cluster security

**Documented.** The [WildFly 40 HA Guide §§9.1–9.3](https://docs.wildfly.org/40/High_Availability_Guide.html#ssltls-support-to-jgroups-tcp-based-transports)
describes managed channels, ordered protocol stacks, discovery and, since
WildFly 39, client and server SSL contexts for TCP-based transports. It
presents TLS as an alternative to combining AUTH and ASYM_ENCRYPT for this
use. [Elytron](https://docs.wildfly.org/40/WildFly_Elytron_Security.html#enable-two-way-ssltls-in-wildfly-for-applications)
manages key and trust managers and two-way TLS settings. Cluster discovery,
HA failover and application authentication serve distinct purposes.

**Source.** The 40.0.0.Final POM selects JGroups **5.5.5.Final**.
SocketTransportResourceDefinitionRegistrar marks the paired SSL context
attributes at **COMMUNITY** stability in that tag. TLSManagedSocketFactory
uses server-managed SSL contexts. The upstream TLSServerSetupTasks configures
key and trust managers and required client authentication. The separate
AuthProtocolResourceDefinitionRegistrar wires WildFly token resources to
JGroups AUTH. Product token options cannot be assumed present in standalone
5.4.4.Final. The later stability proposal is separate evidence from the
40.0.0.Final release.

**Assessment.** Reuse Elytron lifecycle and peer trust configuration where
the selected runtime supports them. Verify profile, stability and module
versions before selecting that integration. The guide’s example targets
TCP. No equivalent managed TUNNEL/GossipRouter origin-attestation path was
established. Trusted cluster transport is the documented assurance. No
independent certificate verification per application message was identified
in this integration. WSS upgrade identity remains a separate responsibility.

## 6. Infinispan cluster security

**Documented.** The [stable Security Guide §7](https://infinispan.org/docs/stable/titles/security/security.html#secure-cluster-transport)
was on the 16.3 documentation line when consulted. It recommends a dedicated
cluster transport security realm, separate from client endpoints. It describes
TLS identities for cluster traffic including configured RELAY traffic,
certificate-authenticated coordinator key exchange with SSL_KEY_EXCHANGE
and ASYM_ENCRYPT, and a shared-keystore SYM_ENCRYPT alternative. The
[embedding guide](https://infinispan.org/docs/stable/titles/embedding/embedding.html)
also documents a built-in tunnel stack using multiple router addresses.
These examples do not establish that every combination has been verified.

**Source.** The 16.3.0 build pins JGroups **5.5.7.Final**. Server constructs
a NamedSocketFactory from the realm’s client and server SSL contexts and
supplies it to JGroupsTransport. Its ChannelCallbacks handle views and
messages and generate an address with topology metadata. `processMessage`
uses `message.src()`. The shipped tunnel configuration references
`jgroups.tunnel.hosts`. These are useful precedents for separating runtime
trust, topology metadata and message delivery.

**Assessment.** Chain acceptance and group-key distribution restrict
participation to trusted nodes under the configured policy. The reviewed
path gives no independent guarantee of origin among admitted nodes.
Treat the guide’s key-exchange narrative as a conceptual explanation.
For Harmonia, the 5.4.4.Final SSL_KEY_EXCHANGE code actually transfers
the current group key over a separate SSL connection. The Red Hat Data
Grid 8.5 guide corroborates separation of cluster and endpoint realms.
Neither product example supplies AD-06 by configuration.

## 7. Existing mechanisms applicable to Harmonia

Use the following chain as the acceptance test for any proposed reuse.
Each row requires a different kind of evidence.

| Association | Available evidence | Missing or conditional evidence |
| --- | --- | --- |
| Connection ↔ plant Role | AD-03 mTLS and validated AD-05 URI SAN at the terminating peer | Verify expected peer purpose and Mesh permission. A common CA alone does not grant a Role. |
| Role ↔ plant instance | Authenticated plant declares a locally generated instance | Establish a live, exclusive association under the permitted configuration. Same-Role certificates do not resolve competing ownership. |
| Plant instance ↔ endpoint instance | Existing controller discovery and endpoint announcements | Validate domain, Concept, Role and ownership. Reject and instrument conflicts before making the endpoint eligible. |
| JGroups member ↔ authenticated plant | GMS view plus local TLS observations at the connection terminator | No stock distributed binding identified. A matching name, address or observation time is insufficient. |
| Parcel source ↔ current owner | Source Topic and local association lookup | Every delivery needs trustworthy evidence of the originating member or validated bridge. A lookup on self-asserted input alone is circular. |
| Python endpoint ↔ bridge ↔ member | WSS session and bridge-side configuration check, followed by a reachability advertisement | The recipient still has to authenticate the advertising bridge and distinguish its delegated traffic from a native member’s traffic. |

Reuse MeshNodeController discovery and existing ComponentRegistry responsibilities.
Do not make the authoritative registry, Themis, a key service or a remote
lookup a new bootstrap prerequisite. Keep policy files and credentials local
under AD-04. Each Mesh has separate membership and reachability even when
all six use one plant credential.

## 8. Proposed parcel provenance correlation — candidate only

The Solution Architect proposed four Topic identifiers. Their placement,
wire names, cardinality and mandatory presence are undecided. The accepted
version 1 fields remain `source` and `target`.

| Candidate | Meaning to evaluate | Independent correlation required |
| --- | --- | --- |
| `sourceId` | Original sending Endpoint Instance Topic | Native authenticated member and current owner, or validated originating WSS association attested by the authorised bridge |
| `targetId` | Intended destination Endpoint Instance Topic | Local recipient or current route for that destination. Destination matching says nothing about source authenticity. |
| `bridgeWebSocketId` | WebSocket-facing bridge endpoint identity | The accepted bridge plant, Mesh and live WSS association. Endpoint identity alone does not identify a connection lifetime. |
| `bridgeJGroupsId` | JGroups-facing bridge endpoint identity | Current JGroups member address and authenticated bridge plant. This need not identify the GossipRouter selected for a send. |

**Direction matters.** From Python to Java, the bridge can associate a source
with its authenticated WSS connection. The downstream peer needs evidence
that the JGroups sender represents that bridge and is permitted to advertise
the source. From Java to Python, the bridge must validate the native origin
and select the target’s live WSS association. In neither direction should the
bridge replace the participant’s source or target. A native-only route has
no WSS crossing even if it uses GossipRouter. A route involving two bridges
could have two distinct pairs. A single pair has no agreed meaning there.

**Byte preservation.** Three possible treatments have different consequences.

1. **Local correlation outside the parcel** preserves the existing bytes and
   wire format. Record the observed bridge identities with the parcel ID,
   Mesh, route lifetime and authenticated evidence where available. This
   improves local tracing only. A receiver cannot infer a remote observation.
2. **Sender-populated fields** could preserve bytes through forwarding after
   an agreed schema change. A sender might not know the eventual bridge.
   During non-preemptive failover the same endpoint can move while an older
   parcel is in flight. Earlier route data must never establish current trust.
3. **Enrichment at the bridge** changes the encoded parcel if it inserts or
   replaces CBOR fields. Preserving the functional payload alone would violate
   the existing whole-parcel rule. An outer transport envelope could keep
   inner bytes intact but changes framing or transport metadata agreements.
   In particular, a WSS wrapper requires review against one binary message per
   parcel. Additional metadata also needs its own authenticated provenance.

Prefer local correlation during investigation. Keep request correlation
through `parcelId` and `correlationId`. Neither a bridge endpoint nor a
request ID represents session freshness. Do not allocate new mandatory
endpoints or change the six-endpoint requirement by interpreting field names.

## 9. AD-06 compliance and threat assessment

**Observed.** The [retained PoC evidence](poc/mechane-mesh-transport/evidence.txt)
shows router TLS peers b0–b2, a UUID and transport/unicast headers at the
destination. A native announcement remained unbound before and after rejoin.
The bridge’s local predicate and WSS tests establish narrower facts.
No live member-impersonation result was recorded. The stock receiver path
failed AD-06. The following assessment does not generalise that experiment
to every possible extension.

All six options below retain the accepted mTLS baseline. **Yes** assumes
required mutual authentication and validated trust on every ingress.
**Partial** means a narrower check exists. **Conditional** means the proposed
enforcement requires proof. **No** means the stated option supplies no
sufficient assurance for that threat.

| Option | Unauthenticated external participant | Authenticated plant claiming an unauthorised Role | Admitted member claiming another member’s endpoint | Unauthorised bridged advertisement |
| --- | --- | --- | --- | --- |
| 1. Stock configuration | Yes at TLS boundaries | No automatic SAN-to-claim policy | No | No |
| 2. Admission plus controller | Yes | Partial at a verifier with trusted Role evidence | No independent data-path binding | Partial at WSS ingress only |
| 3. Supported extension points | Yes | Conditional on verified policy input | Conditional on connection-to-message evidence | Conditional on authenticated bridge attribution |
| 4. Authenticated router ingress | Yes | Conditional at each router | Partial if only local registration is verified | Partial without downstream evidence |
| 5. Trusted infrastructure assertions | Yes | Conditional on trusted issuer scope | Conditional on each original source and association lifetime | Conditional on explicit bridge permission and fresh delegation |
| 6. Additional cryptographic evidence | Yes | Conditional on entitlement checks | Conditional on verifier, evidence coverage and freshness | Conditional on authorised delegation. Proof of key possession alone is insufficient. |

These judgements assume no implicit trust in every admitted member’s claims.
AD-01 gives a validated bridge a specific responsibility. It does not turn all
cluster members into trusted advertisers. A compromise of a trusted bridge
falls outside what reliance on its own assertions can independently detect.

## 10. Comparative assessment of candidate approaches

| Option | Native Java and Python path | Provenance and lifecycle | Compatibility and cost |
| --- | --- | --- | --- |
| 1. Configuration alone | Direct mTLS identifies peers. TUNNEL and WSS terminate independently. | All four IDs remain claims. View and transport recovery do not recreate ownership. | Available in 5.4.4.Final. Low incremental cost. Insufficient. |
| 2. AUTH plus MeshNodeController | Filter admission and maintain native and delegated endpoint mappings. WSS validation remains local to the bridge. | Correlate IDs and invalidate stale entries on view or route changes. Cannot authenticate the original inputs solely by caching them. | Existing interfaces. Moderate policy and lifecycle cost. Useful foundation only. |
| 3. Supported JGroups extensions | Probe socket, protocol and membership callbacks for a common verified source. Python still relies on bridge validation. | Could associate all four IDs if the evidence survives batching, retransmission and view changes. | APIs exist in 5.4.4.Final. End-to-end composition unverified. Moderate investigation cost. |
| 4. Authenticated GossipRouter ingress | Check the native or bridge member at its incoming connection. The router cannot independently see Python’s WSS session. | Must cover each registration and message, all N routers, re-registration and competing replicas. A local check cannot by itself identify the source downstream. | No complete stock hook established. High coupling if private implementation work is needed. Stop before a custom router. |
| 5. Trusted infrastructure-mediated assertions | Authorised infrastructure vouches for the native member or trusted bridge. The bridge validates Python ownership. | Could preserve inner CBOR and correlate IDs separately. Require current evidence through every permitted path, including bridge changes. | Fits AD-01 only within its accepted scope. Additional router attestation needs a decision. No ready-made 5.4.4.Final facility identified. High assurance cost. |
| 6. Additional cryptographic origin evidence | Consider established verifiable origin mechanisms only if the preceding combinations fail. Define whether a bridge may attest Python origin. | Coverage must include sender, intended scope and current delegation. Same-Role replica keys and stale evidence still require policy. | Separate design and interoperability review. Highest new credential and wire burden. No mandatory signing in R1. |

For every option, require independent handling of six Meshes, N > 2 routers,
replica-specific connections, non-preemptive bridge failover and local
bootstrap without Themis. A route change must preserve the running plant’s
endpoint identity while invalidating obsolete reachability. A delayed close
must not withdraw a newer route. Options 3–6 are conditional where satisfying
these constraints has not been demonstrated. None justifies a new online
authority dependency.

## 11. Recommended minimal coherent approach — proposal

Retain AD-01 through AD-06, unchanged CBOR, per-plant mTLS and the existing
controller. Reuse the runtime’s supported certificate validation and local
Role policy. Use GMS for lifecycle signals and AUTH only where an additional
admission policy has a defined purpose. Adding group encryption or a new
token solely to solve endpoint attribution would leave the decisive
association unproven.

Prioritise **option 3 to evaluate option 4**, alongside the existing controller.
Require evidence that binds authenticated ingress to the delivered logical
origin. If only a local identity is available, stop and report that result.
Then consider option 5 under explicit trust authority. Reserve option 6 for
a separate decision if the required assurance cannot otherwise be obtained.
No new protocol or signing scheme is proposed here.

## 12. Remaining technical uncertainties

- Can supported APIs correlate a particular accepted socket with registration
  and each relevant message, without depending on internal socket fields,
  thread identity, names or timing?
- Can the receiver distinguish a verified original member from a legitimate
  retransmitter or bridge, across concurrent independent routers?
- How should same-Role replicas establish exclusive ownership of locally
  generated instances and resolve conflicts after partition and merge?
- What ordering evidence distinguishes current reachability from a delayed
  advertisement or withdrawal when the JGroups view is unchanged?
- Which WildFly profile and managed stack will actually run, and will its
  TLS and lifecycle integration preserve the required separation?

## 13. Proposed bounded executable verification — separate authority required

Use one isolated domain, synthetic credentials, two same-Role plants with
distinct keys, three routers and one Python participant with redundant
bridges. Keep the existing PoC and production code untouched during this
survey. For a future assignment, cap each scenario at 30 seconds and the
suite at five minutes. Preserve timeouts separately from semantic failures.

| Stage | Required observation and stop condition |
| --- | --- |
| A. Direct control | Trace the verified TLS peer, member, plant instance and endpoint through documented APIs. Check single and batched delivery. Stop if association depends only on timing or a display name. |
| B. Native tunnel | Compare the same observations at ingress and receiver for two independent replicas. Repeat after router reconnect, channel rejoin and view merge. Record where evidence ends. |
| C. Delivery semantics | Verify legitimate retransmission and delayed delivery preserve the correct origin. Distinguish immediate hop from original sender and observe any change in eligibility. |
| D. Delegation | Observe WSS authentication, the permitted endpoint, both candidate bridge IDs and downstream advertiser evidence. Require unchanged parcel bytes in both directions. Repeat through non-preemptive failover. |
| E. Policy and recovery | Use isolated policy fixtures for missing, conflicting and stale associations. Require rejection and safe instrumentation, withdrawal of only the obsolete route and no dependence on remote functional services. |

A successful send, matching parcel ID or matching digest cannot pass the
identity gate. Require an attributable observation for each association in
§7. If native evidence fails, record dependent assurance cases as blocked.
Return to the Solution Architect before any new mediation or wire design.

## 14. Decisions requested from the Solution Architect

1. Authorise or decline the bounded API feasibility study in §13. Keep the
   implementation hold until executable AD-06 evidence is available.
2. Clarify whether a trusted MeshBridge’s repeater function may attest native
   member origin and what evidence peers must receive. AD-01 already covers
   validated bridged reachability. Broader delegation remains undecided.
3. Specify ownership precedence for overlapping replica claims, stale
   withdrawals and delayed messages after failover.
4. Decide whether the four identifiers should remain local observations or
   enter a future wire revision. If on wire, resolve direction, absent or
   multiple bridge pairs, source/target naming, field ownership and the
   whole-parcel preservation rule before changing the contract.
5. Select the WildFly target and stability profile for later verification.
   Defer any additional cryptographic origin mechanism pending the results.

## 15. Primary references and reproducibility

### JGroups

- [Bela Ban, JGroups 5 manual](https://javagroups.sourceforge.net/manual5/index.html)
  including [addresses](https://javagroups.sourceforge.net/manual5/index.html#Address),
  [custom addresses](https://javagroups.sourceforge.net/manual5/index.html#CustomAddresses),
  [TUNNEL](https://javagroups.sourceforge.net/manual5/index.html#TUNNEL_Advanced),
  [socket factories](https://javagroups.sourceforge.net/manual5/index.html#_using_a_custom_socket_factory),
  [discovery](https://javagroups.sourceforge.net/manual5/index.html#DiscoveryProtocols),
  [MERGE3](https://javagroups.sourceforge.net/manual5/index.html#MERGE3),
  [GMS](https://javagroups.sourceforge.net/manual5/index.html#GMS) and
  [SSL key exchange](https://javagroups.sourceforge.net/manual5/index.html#SSL_KEY_EXCHANGE).
- Release-tagged [protocols manual](https://github.com/belaban/JGroups/blob/jgroups-5.4.4.Final/doc/manual/protocols-template.adoc)
  and [advanced manual](https://github.com/belaban/JGroups/blob/jgroups-5.4.4.Final/doc/manual/advanced.adoc).
  [JGRP-2638 / PR 657](https://github.com/belaban/JGroups/pull/657) records
  GossipRouter TLS integration history. The release code determines scope.
- [5.4.4.Final sources](https://repo.maven.apache.org/maven2/org/jgroups/jgroups/5.4.4.Final/jgroups-5.4.4.Final-sources.jar)
  inspected locally, SHA-256
  `b7feb2f30bf736b5a249c4303e2f72bf49d66c4d1ab61a587cfa96346d02ad11`.
  In addition to §4, see [TLS](https://github.com/belaban/JGroups/blob/jgroups-5.4.4.Final/src/org/jgroups/util/TLS.java),
  [router stubs](https://github.com/belaban/JGroups/blob/jgroups-5.4.4.Final/src/org/jgroups/stack/RouterStubManager.java),
  [membership](https://github.com/belaban/JGroups/tree/jgroups-5.4.4.Final/src/org/jgroups/protocols/pbcast),
  [tokens](https://github.com/belaban/JGroups/tree/jgroups-5.4.4.Final/src/org/jgroups/auth)
  and [protocol implementations](https://github.com/belaban/JGroups/tree/jgroups-5.4.4.Final/src/org/jgroups/protocols).

### WildFly

- [40.0.0.Final dependencies](https://github.com/wildfly/wildfly/blob/40.0.0.Final/pom.xml),
  [socket transport registrar](https://github.com/wildfly/wildfly/blob/40.0.0.Final/clustering/jgroups/extension/src/main/java/org/jboss/as/clustering/jgroups/subsystem/SocketTransportResourceDefinitionRegistrar.java),
  [TLSManagedSocketFactory](https://github.com/wildfly/wildfly/blob/40.0.0.Final/clustering/jgroups/extension/src/main/java/org/jboss/as/clustering/jgroups/TLSManagedSocketFactory.java),
  [AUTH registration](https://github.com/wildfly/wildfly/blob/40.0.0.Final/clustering/jgroups/extension/src/main/java/org/jboss/as/clustering/jgroups/subsystem/AuthProtocolResourceDefinitionRegistrar.java)
  and [TLS integration test setup](https://github.com/wildfly/wildfly/blob/40.0.0.Final/testsuite/integration/clustering/src/test/java/org/jboss/as/test/clustering/cluster/jgroups/tls/TLSServerSetupTasks.java).
- Upstream proposals [WFLY-15836](https://github.com/wildfly/wildfly-proposals/blob/main/clustering/jgroups/WFLY-15836_Add_TLS_support_to_JGroups_TCP-based_transports.adoc)
  and [WFLY-21473](https://github.com/wildfly/wildfly-proposals/blob/main/clustering/jgroups/WFLY-21473_Promote_TLS_support_to_JGroups_TCP-based_transport_to_default_stability.adoc).
  Product guides are linked in §5.

### Infinispan and Red Hat

- [Stable documentation index](https://infinispan.org/docs/stable/),
  [16.3.0 dependency versions](https://github.com/infinispan/infinispan/blob/16.3.0/build/configuration/pom.xml),
  [Server transport setup](https://github.com/infinispan/infinispan/blob/16.3.0/server/runtime/src/main/java/org/infinispan/server/Server.java#L347-L357),
  [realm SSL contexts](https://github.com/infinispan/infinispan/blob/16.3.0/server/runtime/src/main/java/org/infinispan/server/configuration/security/RealmConfiguration.java#L194-L203),
  [NamedSocketFactory](https://github.com/infinispan/infinispan/blob/16.3.0/core/src/main/java/org/infinispan/remoting/transport/jgroups/NamedSocketFactory.java),
  [JGroupsTransport](https://github.com/infinispan/infinispan/blob/16.3.0/core/src/main/java/org/infinispan/remoting/transport/jgroups/JGroupsTransport.java#L1398-L1416)
  and [tunnel stack](https://github.com/infinispan/infinispan/blob/16.3.0/core/src/main/resources/org/infinispan/configuration/default-jgroups-tunnel.xml).
- [Red Hat Data Grid 8.5 Security Guide, Encrypting cluster transport](https://docs.redhat.com/en/documentation/red_hat_data_grid/8.5/html-single/data_grid_security_guide/index#secure-cluster-transport).
  Infinispan security and embedding guides are linked in §6.
