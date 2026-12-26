# Mechane-Mesh Increment 2 engineering submission

26 December 2026 · `feature/BL-0016-Mechane-Foundation` · branch-scoped engineering evidence

**Hold acceptance and further implementation.** The Solution Architect accepted
[Increment 1 with qualifications](Mechane-Mesh-Increment-01-engineering-notes.md)
for continued engineering development. The accepted population was 685 tests
with zero failures, errors or skips. That disposition and all earlier
qualifications remain in force. This submission stops at Increment 2 for
separate engineering-quality and implementation-alignment assessment of both
increments. No corrective refactoring, Increment 3, Git operation, formal EA
reconciliation, release or provider change is part of this submission.

## Candidate and boundaries

The [Mesh design](Todo-MechaneMesh-01.md) and the Solution Architect's
Increment 2 assignment govern this exercise. AX-04 and AX-10 inform reuse of
stock transport services. AX-07 and AX-18 keep payload semantics and
functional policy with their owners. AX-14 and AX-15 require distinct
treatment of rejection, loss and uncertain completion. Under AX-17 the
choices and open questions below remain visible for review. Functional
tests and doclint cannot settle architectural alignment, maintainability,
semantic documentation quality or compliance with implementation conventions.

| Location | Candidate changes |
| --- | --- |
| [Calliope configuration](../../calliope/src/main/java/net/fhirfactory/harmonia/model/configuration/) | New MeshBridgeConfiguration with six domain bindings. MeshDiscoveryConfiguration retains native construction and adds explicit Bridge and delegated Role policy. |
| [Mesh module](../../mechane/mechane-mesh/pom.xml) and [Java sources](../../mechane/mechane-mesh/src/main/java/net/fhirfactory/harmonia/mechane/mesh/) | Undertow Core dependency. New MeshBridge, BridgeResources, WebSocketGateway and DomainRoutes. MeshNodeController owns scoped views. MeshNodeEndpoint forwards at the transport boundary and confirms local advertisement reception. Exchanges uses the relevant domain for affinity. MeshTrust shares URI extraction and formatting. |
| [Python sources](../../mechane/mechane-mesh/src/main/python/) | requirements.txt and mechane_mesh/{__init__.py,wire.py} provide a source-tree asyncio participant, six independent socket loops, explicit registration, deadlines, correlation and CBOR. |
| [Java fixtures](../../mechane/mechane-mesh/src/test/java/net/fhirfactory/harmonia/mechane/mesh/) and [Python tests](../../mechane/mechane-mesh/src/test/python/) | BridgeFixture, BridgePeer, bridge_live.py and test_participant.py. The original live.py has an import guard and optional Python certificate generation. Existing native assertions remain. |
| Scratchpad | Appended the acceptance disposition to the original notes. Added this report and [execution evidence](Mechane-Mesh-Increment-02-evidence/). |

### Transport and lifecycle choices for assessment

- A Weld SE fixture instantiates a ProcessingPlant inheritor with one
  controller, six native endpoints, six stock GossipRouter repeaters and six
  Undertow listeners. Each domain has a separate channel, cluster, router
  list, ports, admission settings and discovery view. Configuration takes
  N greater than two. The live fixture selects three. The single controller
  bootstraps with the user-space policy and binds each domain separately.
  The registry fixture supplies local component registration. Kybernetes
  retains global authority.
- BridgeResources uses Foundation PublicationManagement to start routers,
  endpoints and listeners in order and release them in reverse groups.
  Final release is synchronous. The test ThreadManagement binding provides
  no component executors. JGroups and Undertow own their respective threads.
  This allocation and stage 07 release must be assessed against the
  [Foundation design](Todo-MechaneFoundation-02.md). No production Moirai
  execution, Echo delivery or Kleio audit is demonstrated. MeshEvents uses
  local counts and fixed-name diagnostics. LocalLogger is a fixture and
  final diagnostic delivery has no independent assertion.
- Python initiates WSS on /mesh, checks the server certificate and Role,
  and renews each lease at one third of its duration. The participant
  gates functional processing on all six connections. Ordered attempts
  resume after loss. The startup wait has no automatic functional fallback.
  The caller supplies a destination Instance. Python checks configured
  native Roles and has no global discovery authority. The verified paths
  are Java to Python and Python to Java. No Python-to-Python transit or
  production Python packaging is claimed.
- One binary message carries one v1 CBOR map, bounded to 1 MiB. Jackson
  and cbor2 exchange opaque bytes. Re-encoding may normalise UTC fractional
  precision. Both Bridge Instance fields are added at the crossing.
  The Bridge validates the announcement body as a canonical UTF-8 plant
  Instance. The endpoint Role includes its Concept in the fixture.
  The observed local advertisement is echoed over WSS. This acknowledges
  observation only. It cannot prove remote convergence or unique ownership.
  The withdrawal uses ENDPOINT_ANNOUNCEMENT, Action=Withdraw, the last
  lease parcel ID as payload type and empty bytes. These control bindings
  are implementation choices requiring assessment.
- Controller associations are scoped to a member and actual endpoint
  Instance. Admission checks cover membership, declared plant, Role,
  Instance and both provenance fields. Multiple live owners exclude the
  endpoint and invalidate affinity. Disconnect withdrawal, membership
  changes and access-time expiry allow resolution to resume. A lost or
  reordered withdrawal can leave uncertainty until lease expiry. The
  driver renews native announcements during discovery. Clocks must be
  reasonably synchronised. There is no functional retry, additional
  duplicate cache, distributed lock or consensus service.

### Security and limitations

The [AD-01 through revised AD-06 investigation](Investigation-MechaneMesh-JGroups-ClusterAuthentication-01.md)
and [authentication investigation](Investigation-MechaneMesh-Authentication-01.md)
remain relevant. JSSE requires an authenticated client and one configured
Role URI SAN on the adjacent certificate. Python verifies the host and
expected server URI. Entitlement maps constrain advertised Roles. The
native stack, TUNNEL mTLS, stock AUTH/X509Token and coordinator settings
remain as recorded in Increment 1. Cluster admission checks selected
join and merge exchanges. An isolated member can form a singleton.

**Residual risk** remains for a legitimately admitted compromised member
or trusted Bridge asserting a plausible false identity. Role certificates
do not independently authenticate plant Instances or individual parcel
origins. Security tests cover observable inconsistencies. No per-parcel
signature, functional authorisation, key rotation or established-session
revocation assurance is claimed. No private keys are included.

## Verification ledger

Linux, OpenJDK 21.0.13.1, Maven 3.8.7, JUnit Jupiter 5.10.2, Surefire
3.2.5, Weld SE 5.1.2.Final, JGroups 5.4.4.Final, Undertow 2.3.18.Final,
XNIO 3.8.16.Final, Jackson Core and CBOR 2.18.4, CPython 3.12.3,
websockets 10.4, cbor2 5.6.5 and OpenSSL 3.0.13. Evidence transcripts
normalise workspace prefixes and trailing whitespace. Process IDs refer
to the individual run. Tests used synthetic data and disposable credentials.

| Outcome | Scope and evidence |
| --- | --- |
| PASS | [First affected reactor](Mechane-Mesh-Increment-02-evidence/baseline.txt) and [repeat](Mechane-Mesh-Increment-02-evidence/i2tests.txt). Both ran Calliope 619, Foundation 39, Moirai 19 and Mesh 8. Total 685, zero failures, errors or skips. Existing Foundation and Moirai fixture Weld destruction diagnostics and deliberate pool controls are retained. No new Java JUnit count is implied. |
| PASS | [Native process regression](Mechane-Mesh-Increment-02-evidence/native-final.txt). CBOR, mTLS, AUTH refusal, router loss, delay, recovery, same-instance restart, departure and rediscovery. Both peers compared resolved endpoint and asserted plant to actual peer identities. A restricted controller denied the announcement, left the Role unresolved and reported IDENTITY_DENIED on unassociated traffic with zero invocations. |
| PASS | Three ordinary restarts terminated with peaks 3, 2 and 2 of 200, zero rejections. Forced receive barrier produced JGRP000053, one rejected JGroups BatchHandlerLoop after termination, zero active, peak 2 of 200. This characterises the forced retiring-pool race. The historical warning's exact cause remains unproven. The prior 173 unforced restart observations remain historical. No warning suppression, pool resizing or extra retry. |
| PASS | [Five Python units](Mechane-Mesh-Increment-02-evidence/pyresults.txt) cover binary immutability, validation, malformed maps, correlation, late replies, ownership handles, expired work, notification fan-out and removal. |
| UNRESOLVED | [Interrupted earlier live run](Mechane-Mesh-Increment-02-evidence/interrupted.txt) progressed through preferred return and loss of all three JVMs. Its recovery and shutdown were unconfirmed. This run preceded the local observation acknowledgement check. |
| FAIL | [Subsequent startup](Mechane-Mesh-Increment-02-evidence/bind-failure.txt) failed on the third Bridge with Undertow BindException and WELD-000019 during destruction. The failed run blocked later scenarios. Listener selection overlapped the Linux ephemeral range. The competing socket owner was unconfirmed. The isolated rerun selects available ports 15000–31999. Partial-start cleanup remains an open qualification. |
| FAIL then PASS | [Initial strict JavaDoc](Mechane-Mesh-Increment-02-evidence/initial-doclint.txt) reported one missing BridgeResources constructor description. Added the description and reran strict production doclint successfully. This comment was the only production edit after the final Maven run. |
| PASS | Affected POM graph and source scan. Mesh and Moirai each depend on Foundation, Foundation depends on Calliope, and Calliope has no reverse edge. Filesystem comparison to the starting copies of Mesh sources, POM, discovery configuration and prior notes, plus new files. No Git comparison. |
| BLOCKED | The bind failure prevented that attempt from reaching multi-party operation. The separate isolated run below has its own result. |
| NOT EXECUTED | Full production reactor, WildFly, real provider composition, packaged deployment, production six-domain choreography, extended load, partition and credential-rotation assurance. |

### Isolated Bridge run

See [process transcript](Mechane-Mesh-Increment-02-evidence/bridged.txt).
One Python process hosts the actual participant and orchestrates Java
processes over test-only pipes. Functional traffic goes over WSS and
JGroups. The three initial Bridge JVMs were 102610, 103071 and 103264.
The independent Java peer was 103586. Each Bridge fixture required 14
local registrations before readiness. All six WSS domains connected.
Functional traffic ran on USER_SPACE_RMI. This leaves independent
functional load across the other five domains unverified.

| Outcome | Observable result |
| --- | --- |
| PASS | With no available Bridge the Python startup future remained pending at the observation point. All six domains subsequently selected the preferred address. Java resolved the Python endpoint Instance. |
| PASS | Bidirectional RMI, Message, Notification and Heartbeat. Both Message aggregates failed when one listener threw and the other still ran. Missing RMI listeners yielded functional rejection. Caller deadlines expired on slow calls and both receivers recorded late completion. |
| PASS | Full original and received synthetic Notification fields compared in each direction after accounting for both validated Bridge fields and equivalent nanosecond timestamps. All 256 octet values survived. Response correlation was exercised by the exchanges. The exact envelope comparison used null Notification correlation. |
| PASS | Paused Java receiver with SIGSTOP, sent a 300 ms Notification, resumed after 800 ms. EXPIRED increased and the prior listener observation stayed unchanged. This tests delayed arrival. The native run independently exercised a late wire reply. A late reply crossing WSS was covered at Python unit level only. |
| PASS | A second test-only authenticated session on Bridge 2 advertised the same endpoint and plant. CONFLICT increased, Role resolution returned missing, then disconnection increased WITHDRAWN and restored the original Instance. No arbitrary destination was returned in the sampled conflict. |
| PASS | Missing, expired, untrusted and wrong-Role credentials failed to upgrade. Mismatched endpoint Role, inconsistent source and injected provenance closed test connections. The prior Java Notification observation stayed unchanged. Negative cases use synthetic claims. The test does not prove the absence of all possible impersonation or separately measure every negative case's route state. |
| PASS | Stopped and restored the metrics listener. That domain selected Bridge 1 and retained it. The other five socket objects remained unchanged. SIGKILL of JVM 102610 returned -9. All endpoints moved to Bridge 1 and Java resolved and called the original Python endpoint. |
| PASS | Restarted the same Python participant while the preferred Bridge was absent. All six selected Bridge 1. Preferred JVM 104240 returned and the six healthy socket objects remained unchanged during the observation window. |
| UNRESOLVED | During preferred restart at 22:23:49 +11:00, stock X509Token logged two BadPaddingException errors and AUTH rejected two headers. This was outside the intentional negative credential tests. The transcript also records exhausted JOIN attempts, singleton views, missing destinations and non-member drops. No cause is established. Healthy WSS affinity alone cannot certify cluster convergence. |
| PASS | SIGKILL of 104240, 103264 and 103071 returned -9 for each. All six sockets became unavailable. After JVM 106159 started, all six original endpoint IDs were retained, role discovery recovered and both directions completed RMI. The test observed seven expected Python functional callbacks in its recording listener, with no excess invocation. This limited observation gives no exactly-once guarantee. |
| PASS | Final plant close, Java peer exit 0, six Undertow stops, RELEASED b0 and Bridge exit 0. The driver allowed 20 seconds per graceful process exit and rebound all 36 ports. Fixture assertions require an empty local registry, ThreadManagement shutdown and no unconfirmed plant shutdown steps. SIGKILL exits demonstrate failure only. |
| UNRESOLVED | Individual Undertow and Bridge JGroups worker termination before JVM exit was not instrumented. Native retirement counters apply only to the native fixture. Final remote service independence was exercised with local stand-ins. Production executor termination, shutdown ordering under partial failure and local diagnostic availability remain unverified. |

## Reproduction

Run from the repository root on Linux with loopback sockets and process
signals enabled. Use a disposable Python environment with the pinned
requirements. The observed run used the local Maven cache and a verified
cbor2 wheel with system websockets. Populate a fresh cache before offline
execution. Leave assertions enabled. Run live drivers separately. The
Bridge driver derives the JVM classpath from Surefire's MeshTest XML.

```sh
M=mechane/mechane-mesh
C=calliope/src/main/java/net/fhirfactory/harmonia/model
export PYTHONPATH="$M/src/main/python${PYTHONPATH:+:$PYTHONPATH}"
export PYTHONDONTWRITEBYTECODE=1
# In a fresh environment only
timeout 120 python3 -m pip install -r "$M/src/main/python/requirements.txt"
timeout -k 5 120 mvn -o -B -pl :mechane-mesh,:mechane-moirai -am test
timeout 20 python3 -m unittest discover -v -s "$M/src/test/python"
MESH_RESTARTS=3 MESH_BARRIER=1 timeout -k 5 150 python3 -u "$M/src/test/python/live.py"
timeout -k 8 360 python3 -u "$M/src/test/python/bridge_live.py"
cp=$(python3 -c "import xml.etree.ElementTree as et,sys;print(et.parse(sys.argv[1]).find(\"properties/property[@name='java.class.path']\").get('value'))" "$M"/target/surefire-reports/*MeshTest.xml)
timeout 40 javadoc -quiet --release 21 -Xdoclint:all -Werror -classpath "$cp" \
  -d "$(mktemp -d)" $(find "$M/src/main" -name '*.java') \
  "$C"/core/messaging/mesh/*.java "$C"/configuration/Mesh*.java
E=docs/scratchpad/Mechane-Mesh-Increment-02-evidence
python3 "$E/checks.py" $(find "$M/src" -type f) "$M/pom.xml" "$C"/configuration/Mesh*.java \
  docs/scratchpad/Mechane-Mesh-Increment-0[12]-engineering-notes.md "$E"/*
```

The executable deployment is fixture-scoped. The driver generates a CA,
leaf certificates, group store, passwords and six admission values in a
temporary directory. It passes WORK and a list of 12 ports per Bridge to
BridgeFixture. The first six are router ports in Domain order and the next
six serve WSS. Bridge names b0, b1 and b2 select their own credentials.
The peer mode is a. The Python driver uses the same domain order, its own
leaf and the temporary trust anchor. No deployment keys are distributed.
The fixture shares one group key store across domains with distinct
admission values. This does not verify independent group key provisioning.
For actual provisioning retain the Increment 1 separate per-domain group
stores and restricted mounts. The test arrangement supplies no production
deployment authority.

## Matters for the separate assessment

1. **Lifecycle allocation differs from the agreed design.** Mesh design
   §§2, 7.1 and 8 specify inherited infrastructure and controller-led
   startup and shutdown. The candidate builds the composition in
   BridgeResources and drives lifecycle through PublicationManagement.
   The controller owns discovery views. This is an open alignment issue,
   even with full production choreography deferred. No architectural
   exception is inferred from the branch dispensation.
2. Review authentication errors during restart, convergence across all
   six domains, the failed-bind destruction diagnostic, stale associations,
   startup readiness versus observed reachability, and resource termination.
   Successful functional reconnection does not resolve these matters.
3. Assess source conventions, separation of responsibilities, semantic
   JavaDoc, error classification, listener execution and instrumentation
   across both increments. Existing counters, limited negative checks
   and fixture lifecycle assertions cannot certify those properties.
4. Increment 3 retains production ProcessingPlant choreography, managed
   execution and wellbeing, provider integration, failure assurance and
   WildFly verification. **Do not proceed** pending separate assessment
   and explicit Solution Architect disposition.

The [source and dependency checks](Mechane-Mesh-Increment-02-evidence/checks.py)
include trailing whitespace, merge markers, private key text markers and
Java source lengths. The initial evidence-directory scan matched the
checker's own literal pattern. Splitting the literal preserves the same
runtime expression. The [final check output](Mechane-Mesh-Increment-02-evidence/check-results.txt)
records the rerun. This is a bounded textual scan and POM graph check.
