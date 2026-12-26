# Mechane-Mesh Corrective Increment 01 engineering submission

26 December 2026 · Solution Architect review requested · Architecture 1.1.50

[Structural assignment](Todo-MechaneMesh-Corrective-01.md) ·
[Quality investigation](Investigation-MechaneMesh-EngineeringQuality-01.md) ·
[Corrective evidence](Mechane-Mesh-Corrective-01-evidence/)

This branch engineering submission retains Increment 1's qualified acceptance
and the Increment 2 hold. It covers only the supplied working sources and
the requested verification population. No Git state was queried or changed.
The continuing BL-0016 engineering dispensation and existing formal
reconciliation questions remain as recorded in the investigation §3.
No HCRL transition, release or acceptance is claimed.

## Allocation and dependencies

The root reactor still points to the [Mesh POM](../../mechane/mechane-mesh/pom.xml).
It has packaging `pom`, two Java children and no dependencies of its own.
The two package roots are `net.fhirfactory.harmonia.mechane.mesh.node` and
`net.fhirfactory.harmonia.mechane.mesh.bridge`.

| Module | Source allocation | Verification sources |
| --- | --- | --- |
| [mechane-mesh-node](../../mechane/mechane-mesh/mechane-mesh-node/) | MeshNodeController, MeshNodeEndpoint, DomainRoutes, Exchanges, Listeners, MeshEvents, MeshListener, MeshTrust, NativeChannel, NativeParcels, ParcelCodec. New MeshForwarding and MeshTransportTrust. | MeshTest, TransportRejectionTest, MeshFixture, ReceiveBarrier, TransportProbe |
| [mechane-mesh-bridge](../../mechane/mechane-mesh/mechane-mesh-bridge/) | MeshBridge, BridgeResources, MeshRepeater, WebSocketGateway | BridgeFixture, BridgePeer and the repeater process extracted into RepeaterFixture |
| [mechane-mesh-node-python](../../mechane/mechane-mesh/mechane-mesh-node-python/) | requirements.txt and src/main/python/mechane_mesh/{__init__.py,wire.py} | src/test/python/{test_participant.py,live.py,bridge_live.py} |

```text
Bridge → Node → Mechane-Foundation → Calliope
Bridge → Undertow Core 2.3.18.Final, JGroups 5.4.4.Final
Node   → JGroups 5.4.4.Final, Jackson CBOR 2.18.4
Python → cbor2 5.6.5, websockets 10.4
```

Bridge uses GossipRouter directly, provided Jakarta APIs and test-only
Weld and Node fixtures. JUnit runs in Node. Maven builds the Node fixture
jar during test compilation and writes Bridge's resolved test classpath
to `target/live-classpath.txt`. Only the cross-language drivers launch JVMs.
The native Python package, requirements and Python unit suite compare
byte-for-byte with the starting files. Calliope owns the unchanged
configuration and messaging models.

## Boundary review

- **Composition and routing.** BridgeResources previously selected a
  package-private DomainRoutes and called the matching endpoint constructor.
  MeshForwarding now constructs the same pair for one named domain using
  the supplied policy. BridgeResources still initialises, starts and releases
  components in the original order. The gateway can validate a delegated
  claim, test observation or unique paired ownership, and resolve a native
  destination. The returned sender captures the original lookup without
  exposing the member address. Resolution still precedes the source check.
  Observation, unique ownership and delivery remain distinct.
- **Inbound callbacks.** MeshNodeEndpoint used to hold WebSocketGateway.
  MeshForwarding.Receiver supplies synchronous deliver and confirm callbacks.
  The gateway retains socket ownership, authentication, enrichment and
  session selection. The Node channel and route maps remain package-private.
  No new executor, queue, retry, readiness check or lifecycle step was added.
- **Wire and trust.** MeshForwarding submits group control traffic and
  creates withdrawals through NativeParcels and the existing withdrawal
  Topic. ParcelCodec remains the sole Java codec. MeshTransportTrust
  delegates server credential checks, role extraction and URI formatting
  to MeshTrust. Each listener owns its TLS binding. Group admission and
  client-side trust construction remain internal to Node.
- **Observations.** MeshEvents.Recorder lets the owner count fixed
  TransportEvent values. The gateway uses its endpoint's counters and the
  repeater retains separate counters. UNROUTABLE and WSS_DENIED still warn.
  Callers of events() receive only the counter view. Arbitrary string writes
  and the counter map stay internal.
- **Test access.** RepeaterFixture takes over the router branch of the old
  native driver. MeshFixture shares synthetic identities, registry and
  driver output with the Bridge tests. Its sendOriginal and recordSecond
  helpers retain exact pre-send capture, address lookup and the second
  handler observation without publishing production test hooks.

AX-04 and AX-10 support reuse of transport and failure paths. AX-07 and
AX-18 preserve credential checks and opaque functional payloads. AX-14
and AX-15 keep local observations distinct from confirmed outcomes.
Under AX-17 the [existing discrepancies](Investigation-MechaneMesh-EngineeringQuality-01.md#3-governing-design-and-engineering-conventions)
with the 1.1.50 Foundation allocation and identity semantics remain open.

## Reproduction

Run from the repository root with Java 21, Maven 3.8.7, CPython 3.12.3,
OpenSSL, Linux signals and loopback sockets. The observed runs used
cached Maven dependencies, system websockets and a temporary pinned
cbor2 wheel. In a fresh Python environment install the pinned requirements.
Keep assertions enabled. Run the live drivers sequentially.

```sh
M=mechane/mechane-mesh
P=$M/mechane-mesh-node-python
C=calliope/src/main/java/net/fhirfactory/harmonia/model
export PYTHONPATH="$P/src/main/python${PYTHONPATH:+:$PYTHONPATH}"
export PYTHONDONTWRITEBYTECODE=1
timeout 120 python3 -m pip install -r "$P/requirements.txt"
timeout -k 5 120 mvn -o -B -pl :mechane-mesh-bridge,:mechane-moirai -am test
timeout 20 python3 -m unittest discover -v -s "$P/src/test/python"
MESH_RESTARTS=3 MESH_BARRIER=1 timeout -k 5 150 python3 -u "$P/src/test/python/live.py"
timeout -k 8 360 python3 -u "$P/src/test/python/bridge_live.py"
timeout 75 mvn -o -B -pl :mechane-mesh-bridge -am org.apache.maven.plugins:maven-dependency-plugin:3.7.0:tree
timeout 40 javadoc -quiet --release 21 -Xdoclint:all -Werror \
  -classpath "$(cat "$M/mechane-mesh-bridge/target/live-classpath.txt")" \
  -d "$(mktemp -d)" $(find "$M"/mechane-mesh-{node,bridge}/src/main -name '*.java') \
  "$C"/core/messaging/mesh/*.java "$C"/configuration/Mesh*.java
```

## Verification and qualifications

The [initial diagnostics](Mechane-Mesh-Corrective-01-evidence/initial-diagnostics.txt)
separate two new setup issues. Sandbox socket denial prevented JGroups
initialisation in both pool controls. A loopback-capable run passed both.
BridgePeer then failed test compilation on internal counter, parcel and
address access. Moving these operations to Node test helpers restored
compilation. No production visibility change was needed for these tests.

The first [native](Mechane-Mesh-Corrective-01-evidence/native.txt) and
[Bridge](Mechane-Mesh-Corrective-01-evidence/bridge.txt) runs both completed.
The latter showed two exhausted JOIN sequences and singleton views on
preferred return. Subsequent recovery used a fresh process. The final
fixture jar includes the native probes so the drivers no longer add Node's
test directory separately. The following checks cover this final packaging.
Text transcripts omit trailing whitespace.

| Check | Result and limits |
| --- | --- |
| [Java reactor](Mechane-Mesh-Corrective-01-evidence/regression.txt) | PASS. [Surefire XML](Mechane-Mesh-Corrective-01-evidence/checks.txt) confirms 619 Calliope, 39 Foundation, 19 Moirai and 8 Node, totalling 685 with zero failures, errors or skips. Bridge fixtures run in the live driver. Known Weld fixture destruction diagnostics and deliberate JGroups rejection controls remain visible. |
| [Native Python](Mechane-Mesh-Corrective-01-evidence/python.txt) | PASS. Five unit cases cover binary data, correlation, deadlines, invalid frames and listener behaviour. |
| [CBOR and native JGroups](Mechane-Mesh-Corrective-01-evidence/native-final.txt) | PASS. All eight interactions, optional correlation and 256 octets round-tripped. Mutual TLS, reverse trust, invalid local and peer credentials, mismatched group admission and unassociated traffic controls passed. A denied announcement left the Role unresolved and the invocation count zero. |
| Native recovery and shutdown | PASS. Three to two to three links, stalled and absent routers, late and expired work, recovered RMI, restart, peer departure, rediscovery and port reuse. Three ordinary restarts peaked at 3, 2 and 2 of 200 with no rejections. The forced barrier reproduced one JGRP000053 after termination with zero active workers. This does not explain every historical warning. |
| [Strict JavaDoc](Mechane-Mesh-Corrective-01-evidence/checks.txt) | PASS. Both Java production packages and the existing Calliope Mesh models passed all doclint checks with warnings fatal. The new contracts document callback timing, route uncertainty, credential checks and counter ownership. |
| [Maven tree](Mechane-Mesh-Corrective-01-evidence/tree.txt) and [Node isolation](Mechane-Mesh-Corrective-01-evidence/node.txt) | PASS. The Node-only reactor via `mvn -o -B -pl :mechane-mesh-node -am validate` excludes Bridge. An independent walk of the six relevant POMs including test edges found no cycle. No Undertow or Bridge import in Node. Explicit imports throughout the relocated Java sources. |
| [Three-Bridge exchange and controls](Mechane-Mesh-Corrective-01-evidence/bridge-final.txt) | PASS. Six-domain startup affinity, bidirectional RMI, exact crossing attributes, Message, Notification, aggregate rejection, heartbeat, timeout and expiry. Conflict excluded the destination and withdrawal restored it. Credential, role, entitlement, source and injected provenance negatives passed. One failed domain left five sockets unchanged. JVM loss, rediscovery and non-preemption on preferred return passed. |
| Preferred return and cluster assurance | UNRESOLVED, recurrent Q15. On 26 December at 22:44:37 +11:00, member `mhasus18-21039` exhausted ten JOIN attempts and formed a singleton. At 22:44:55 the same member rejected two AUTH headers with X509Token BadPaddingException diagnostics, outside the deliberate credential negatives. Another member exhausted JOIN attempts. The first singleton preceded those errors. Their cause and the convergence of all domains remain unestablished. The driver killed preferred JVM 159515 and later launched 161184. |
| Total outage and shutdown | PASS for the asserted scope. The fresh JVM also logged a singleton after exhausted JOIN attempts and a non-member drop. The driver subsequently established stable participant identities, bidirectional RMI, seven expected Python dispatches and zero duplicates. Peer and final Bridge exited 0, six Undertow stops and RELEASED were recorded, and all 36 ports rebound. Killed processes supply no graceful shutdown evidence. |

## Outstanding decisions

All [Q01–Q20](Investigation-MechaneMesh-EngineeringQuality-01.md#8-classified-findings-register)
retain their original standing and attribution. Explicit imports, interface
documentation and the structural split do not close any finding. The
historical notes, source references and evidence remain unchanged. Use
the allocation table above to locate moved sources.

Controller ownership, startup and release ordering, partial-start cleanup,
identity reconciliation, session concurrency, discovery readiness and the
cause of authentication failures still require the existing separate
dispositions. No new architectural decision was needed to compile the split.
The successful driver assertions cannot establish all-domain convergence,
individual worker termination or managed deployment behaviour. No full
solution acceptance run, production providers, WildFly or load assurance
were attempted. No MeshManagement, lifecycle realignment, Increment 3
or functional correction is included. Stop for Solution Architect review.

## Solution Architect disposition

**ACCEPTED WITH QUALIFICATION** under the Corrective Increment 02 assignment,
§1. The Solution Architect accepted the structural refactoring as the
continuing engineering baseline.

[Q15](Investigation-MechaneMesh-EngineeringQuality-01.md#8-classified-findings-register)
remains open. The unexpected authentication rejections remain unexplained.
Successful communications from a fresh JVM do not establish that the
affected restarted MeshBridge JVM rejoined the existing cluster.

Original Increment 1 retains its historical qualified acceptance.
Original Increment 2 remains on hold.
