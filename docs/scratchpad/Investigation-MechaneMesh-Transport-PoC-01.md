# Mechane-Mesh transport PoC — Solution Architect review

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

The §4 scenario ledger records the contract exercised at the time. Its
unchanged-forwarding result applies to the original ten-field fixture.
It does not verify the revised CBOR fields, bridge enrichment or anomaly
reporting. The original readiness recommendation in §§12–14 does not
reinstate the superseded gate or authorise implementation.

The [current design](Todo-MechaneMesh-01.md) §§8.3 and 9 permit validated
bridge provenance enrichment while preserving functional payload bytes.
[Outstanding engineering considerations](Todo-MechaneMesh-01.md#open-engineering)
remain open.

---

**Historical investigation record.** The original wording below preserves
the evidence, qualifications and recommendations at the time of investigation.
The disposition above supersedes conflicting requirements and proposals.

## 1. Executive findings

**Hold production implementation.** The tested transport carried binary
parcels in both directions and enforced mutual TLS at the adjacent sockets.
The receiving JGroups application could not bind a native announcement or a
bridge advertisement to the authenticated sending plant. This fails the
mandatory AD-06 gate for the tested stack. AD-01 authorises trust in an
authenticated bridge. A member name alone cannot identify that bridge.

The [design](Todo-MechaneMesh-01.md) and [authentication investigation](Investigation-MechaneMesh-Authentication-01.md)
record the six accepted decisions. This experiment under the branch dispensation
neither changes those decisions nor performs formal reconciliation.

## 2. Versions and evidence

The [retained run](poc/mechane-mesh-transport/evidence.txt) used Linux x86-64,
OpenJDK and javac 21.0.13.1, JGroups 5.4.4.Final, Undertow Core 2.3.18.Final,
Jackson Core and CBOR 2.16.2, CPython 3.12.3, OpenSSL 3.0.13, websockets 10.4,
cbor2 5.6.5 and cryptography 41.0.7. The [Java manifest](poc/mechane-mesh-transport/dependencies.txt)
also pins XNIO API/NIO 3.8.16.Final, JBoss Logging 3.6.1.Final, JBoss Threads
3.6.1.Final, WildFly Common 1.7.0.Final and WildFly Client Config 1.0.1.Final.

## 3. Topology and reproduction

Run `timeout -k 5 240 bash run.sh` from the [isolated directory](poc/mechane-mesh-transport/README.md).
The retained run used `MESH_CACHE=/tmp/mesh.IgUYhY` and an outer 190-second
bound with dependencies already present. Use the default cache on another host.

```text
Python plant → WSS → one of b0, b1, b2 → TUNNEL → router JVM → TUNNEL → Java a
Python plant ← WSS ← same bridge       ← TUNNEL ← router JVM ← TUNNEL ← Java a
Java z       ↔ direct TCP ↔ Java a       (separate control group)
Java z       ↔ three TUNNEL routers ↔ Java a
```

Each router runs independently. Each bridge listener has its own JChannel
and shares its plant credential with the corresponding router. Three WSS
listeners and Java participants share a harness JVM. Plant roles use fixture
URI SANs. Test coordination uses pipes and shared fixture addresses. No
functional services, production APIs, production stores or signing layer ran.

## 4. Executable scenario ledger

The result applies only to the stated expectation. The retained stdout contains
the measured observations. Diagnostic startup failures before that run are
distinguished below.

| Scenario and expected result | Status | Actual evidence |
| --- | --- | --- |
| Fixture replicas share roles with independent keys | PASS | Generated public keys differed within each role. CA and leaf material was regenerated in temporary storage. |
| Direct TCP pair mutually authenticates and delivers | PASS | Worker TLS callbacks on both sides, two-member view and direct probe received. |
| TCP and router listeners reject missing, foreign, expired and wrong-role clients | PASS | Four negative TLS handshakes per listener and a valid control on offsets 3 and 0. |
| Client rejects an untrusted server chain on both listeners | PASS | Python TLS probes using the other anchor reported certificate verification failure. |
| TUNNEL participants authenticate three independent routers | PASS | Worker and router trust callbacks, two clients registered at each router, three connected stubs per worker. |
| Single discovery round reliably joins | FAIL | An initial run formed separate singleton views after a missing destination warning. The two-member condition missed its nine-second deadline. |
| Repeated initial discovery reaches a shared view | PASS | Three discovery runs configured. Observed two members and later five with bridge channels. |
| Distinct authenticated GMS admission policy | NOT EXECUTED | The stack exercised GMS membership with TLS at the socket layer. No separate AUTH policy was installed. |
| Direct receiver can bind a message to a verified member certificate through ordinary receive metadata | FAIL | Direct receiver exposed UUID and protocol headers. TLS callback was separate. |
| Native valid announcement can be authenticated at destination before and after rejoin | FAIL | Both attempts reached the receiver. The sending worker leaf was absent from its TUNNEL TLS observations. |
| Local role, instance, duplicate ownership and subsequent source constraints | PASS | Positive and negative in-process predicate assertions in Bridge.checkPolicy. |
| Live impersonation, conflicting network advertisements and false-origin parcel attempts | NOT EXECUTED | Only isolated defensive input validation was exercised. No live impersonation was performed. |
| Router loss, restart and continued delivery | PASS | Probe 12 arrived with two links, 13 after restoration to three. |
| All routers unavailable then restored | PASS | Zero links, no initial delivery during 750 ms, delayed probe 14 after reconnect, then 15 delivered. |
| Departure and new member registration | PASS | View changed from two to one to two, three links restored, probe 16 delivered. |
| WSS rejects missing, foreign, expired and wrong-role clients and untrusted server | PASS | Four upgrades failed, reverse trust check failed, valid connection succeeded. |
| Unsupported parcel version rejected | PASS | Version 2 caused local rejection and socket closure. |
| Bidirectional CBOR and unchanged forwarding | PASS | Eight request/reply pairs matched both wire digests and decoded fields. |
| Announcement, continued connection, withdrawal and reconnection | PASS | Four observed advertisements and withdrawals with one stable Python instance pair. |
| Authenticate the advertising bridge at the downstream receiver | FAIL | Three router identities were observable without an authenticated member association. |
| Affinity, non-preemption, all listeners down and recovery | PASS | Order b0, b1, b2, b0. Live b1 was retained when b0 recovered. |
| Whole bridge JVM crash, long partition and concurrent cross-bridge claims | NOT EXECUTED | Only listener loss, independent router process stops and sequential ownership changes were exercised. |
| WildFly deployment and Elytron mapping | NOT EXECUTED | Embedded Undertow only. |
| Bootstrap and bounded shutdown without remote services | PASS | JVMs exited and all eight ports rebound in 0.16 seconds during final shutdown. |

## 5. Execution qualifications

The first harness attempt accessed the diagnostics handler before JChannel
initialisation. Moving the disable operation after construction and before
connect corrected that harness error. The next run revealed the single-round
discovery failure. Repeated PING discovery during join improved convergence.
The final run still produced transient destination warnings on stderr. No
production defaults were changed. The one-round failure remains recorded.

The command completed despite the AD-06 findings. The harness checks for the
observed receiver surface and reports the resulting missing binding. This
is a negative result for that interface, not a proof about all possible
extensions. A failed assertion or incomplete process would invalidate the
affected observations.

## 6. JGroups authentication and identity

[Identity.java](poc/mechane-mesh-transport/Identity.java) supplies a JSSE context
to JGroups TLS with client authentication NEED and blocking sockets.
JSSE checks the chain and the fixture trust manager checks a single URI SAN
against allowed Roles. This additional Role policy is harness code. Handshake
controls use TLS 1.2 to observe client rejection synchronously. Positive Java
channels use JSSE negotiation. Reverse negative checks used Python against the
actual listeners. A negative Java client against an invalid server was not run.

The JSSE trust manager sees a leaf and Role during connection establishment.
GMS installs a membership view. The ordinary receiver saw an
`org.jgroups.util.UUID`, `TpHeader` and `UnicastHeader3`. No authenticated
mapping accompanied the message. The plant Role establishes entitlement only.
Neither a locally generated plant instance nor its endpoint is the Role.

For a native announcement from z, a observed only b0, b1 and b2 as TLS peers.
The diagnostic harness withheld authenticated admission. It separately
observed bridge traffic to measure forwarding. The route table is experimental
and cannot serve as a trusted registry. Comparing a logical name with a
certificate subject, or correlating handshake timing, would not close this gap.

## 7. Redundancy and failure semantics

Three routers counted 11, 10 and 3 forwarding calls including protocol traffic.
This establishes use of multiple routers. It does not establish a probability
distribution or attribute every parcel to a particular stub. The
[tagged manual](https://github.com/belaban/JGroups/blob/jgroups-5.4.4.Final/doc/manual/advanced.adoc)
describes attempts across routers. The [default policy](https://github.com/belaban/JGroups/blob/jgroups-5.4.4.Final/src/org/jgroups/protocols/TUNNEL.java)
uses one random connected stub per `forAny` call. No within-send fallback
guarantee was demonstrated.

The test configured 400 ms reconnect intervals, disabled router suspect
emission and used FD_ALL3. The short simultaneous outage left the two-member
view intact. Probe 14 returned locally in 76 microseconds while disconnected
and arrived after restoration. The application submitted it once. This is
consistent with reliable unicast retransmission, without a packet trace
proving the internal resend count. All 17 numbered probes arrived once in
the observation windows. Local submissions took 21–219 microseconds.
No durable guarantee follows. A timeout still leaves execution uncertain.
Never introduce automatic functional retry on this evidence.

## 8. WebSocket interoperability

Embedded Undertow required a client certificate and exposed the peer leaf
through the HTTPS exchange SSL session at upgrade. Python verified the
loopback IP SAN and bridge URI Role. The Java side accepted the Python Role
and associated a permitted endpoint with a live socket. The negative WSS
results establish failed upgrades. Python’s generic InvalidMessage alone
does not identify the exact server rejection reason. WildFly configuration,
security-domain mapping and managed lifecycle remain unverified.

## 9. CBOR interoperability

The fixture encodes all ten fields as a text-keyed CBOR map. Python supplied
a null correlation ID, UTC timestamp, enum text and all 256 possible byte
values. The Java destination parsed the request and generated a correlated
response. Python checked the response fields, timestamp, native bytes and
enumeration. Independent SHA-256 comparisons covered each direction across
the bridge. These are measurement checks only. Neither digest is sent as an
authentication mechanism. The fixture acknowledges announcements for
measurement and uses a separate withdrawal marker. Neither defines a new
production wire contract.

## 10. Bridged identity and affinity

One generated plant and Endpoint Instance Topic pair persisted through all
four connections. A local permission file supplied the expected endpoint.
The fixture combines Concept and Role in a test interaction Topic. It does
not implement general Topic derivation or distinguish concurrent replicas
of the same Role in a shared registry. Local owner and source predicates
were checked in isolation. The bridge forwarded the announcement unchanged,
and its close callback withdrew the route. A healthy socket remained selected
when a higher preference recovered. Listener stop and restart simulate WSS
availability independently of the router processes.

## 11. Limits and remaining verification

A single domain, sequential events and one machine cannot establish production
convergence, overlapping ownership, delayed withdrawal ordering, continuous
expiry enforcement, revocation or rotation by full plant restart. Generated
credentials and fixtures were disposable. No Themis, Kybernetes, Echo, Kleio
or Moirai service participated. The test has no production shutdown stages.

## 12. Smallest corrective direction for review

First evaluate a supported transport integration point at the authenticated
ingress where the TLS session, registered JGroups address and each originating
message are available together. Require a verified association for its lifetime,
invalidate it on disconnect and demonstrate that downstream receivers can
distinguish a trusted bridge advertisement from a native member claim across
every router. A local map at one router alone is insufficient. For direct TCP
investigate a connection-aware receive adapter separately. No such extension
has been proven here.

If the stock interfaces cannot preserve the required evidence, return the
choice of trusted mediation or standard authenticated origin evidence for
adjudication. No new protocol, signing framework or custom router was added.
R1 still has no mandatory parcel signing decision.

## 13. Decisions for the Solution Architect

1. Authorise or decline a bounded follow-up on authenticated ingress binding
   and downstream evidence, including how a router is trusted to attest it.
2. Determine the required handling of competing same-Role instances and stale
   advertisements across independent bridges and routers.
3. Select the WildFly profile and the failure, partition and credential
   lifecycle cases required for the next verification gate.

## 14. Readiness recommendation

Retain the demonstrated transports as candidates for further verification.
Keep production implementation on hold until AD-06 is demonstrably enforceable
and the missing acceptance cases receive review. No implementation authority
or architectural acceptance is inferred from these results.
