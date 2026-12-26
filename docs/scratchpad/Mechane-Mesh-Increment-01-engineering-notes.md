# Mechane-Mesh Increment 1 engineering review

26 December 2026 · `feature/BL-0016-Mechane-Foundation` · Architecture 1.1.50

**Recommendation** — Proceed to Increment 2 design and implementation only
after Solution Architect review and separate authorisation. The native
single-domain tests support that next step. Confirm the wire bindings and
group credential provisioning below before a second implementation depends
on them. Production deployment remains unverified.

This is branch-scoped engineering evidence for the supplied design consolidation
and native Java assignment. The [design](Todo-MechaneMesh-01.md) records the
accepted expiry, duplicate, conflicting reachability and sequencing decisions.
The [earlier experiment](Investigation-MechaneMesh-Transport-PoC-01.md)
remains historical, including its failed original AD-06 assurance check.
No architecture reconciliation, HCRL processing, release change, production
provider changes or Git operations were performed.

## Change inventory and responsibility

| Location | Changes |
| --- | --- |
| Root `pom.xml`, [Mesh POM](../../mechane/mechane-mesh/pom.xml) | Reactor entry and new Java 21 module |
| Calliope `model/core/messaging/mesh` | `MechaneMeshParcel.java` and `MechaneMeshInteractionTypeEnum.java` own the immutable envelope and eight interaction kinds |
| Calliope `model/configuration` | `MeshConfiguration.java` and `MeshDiscoveryConfiguration.java` own immutable settings, local file references and endpoint role policy |
| [Mesh sources](../../mechane/mechane-mesh/src/main/java/net/fhirfactory/harmonia/mechane/mesh/) | `ParcelCodec.java`, `NativeParcels.java`, `MeshListener.java`, `Listeners.java`, `Exchanges.java`, `MeshEvents.java`, `MeshTrust.java`, `NativeChannel.java`, `MeshNodeEndpoint.java`, `MeshNodeController.java`, `MeshRepeater.java` |
| [Java checks](../../mechane/mechane-mesh/src/test/java/net/fhirfactory/harmonia/mechane/mesh/) and [live driver](../../mechane/mechane-mesh/src/test/python/live.py) | `MeshTest.java`, `MeshFixture.java` and `live.py`. Python drives JVMs and checks CBOR. It has no production participant role. |
| Scratchpad | This report and `Todo-MechaneMesh-01.md` |

AX-04 and AX-10 place membership, reliable delivery and reconnection machinery
in JGroups. Harmonia owns expiry, eligible destinations and interaction
outcomes. AX-07 and AX-18 preserve functional policy and domain ownership.
AX-14 and AX-15 distinguish confirmed rejection, observed loss and uncertain
completion. AX-17 keeps the following engineering choices and limitations
visible for review.

## Native bindings

- Configure one controller, one endpoint and independently configured
  repeaters with Foundation configuration lookups and the same local registry
  binding within a plant. Initialise and start the controller first. Stop the
  endpoint before the controller. Each start owns a new channel or router.
  Foundation preserves component identities across stop/start and reports
  local operational state. The controller guards a single domain in this
  increment. The test fixture supplies the plant instance and local registry.
- Call `announce()` periodically before the lease expires and after
  reconnection. Startup and membership changes also advertise. The caller
  drives maintenance and heartbeat checks in this increment. No unmanaged
  executor or competing registry was added. Links are sampled on observation
  and use. A sampled zero clears claims and affinity even with an unchanged
  view. Short transitions between samples can be missed. Lease expiry is
  evaluated on access. Without renewal the endpoint becomes ineligible.
- Announcements multicast with the subject instance in both address fields.
  The interaction Topic is the endpoint Role. The payload type is the plant
  Role and the body is the canonical UTF-8 plant Instance Topic. Configuration
  maps each endpoint Role to its permitted plant Role. Validate the current
  member, both Role prefixes, canonical Instance suffixes, lease and stable
  ownership. Quarantine overlapping member or plant claims. Expose the
  asserted plant separately from observed membership. Heartbeat uses
  Calliope challenge assessment and confers no authentication.
- Version 1 uses a text-keyed CBOR map bounded to 1 MiB at the codec,
  version-preserving canonical Topics, ISO UTC instants, explicit null
  correlation for nonresponses and paired optional bridge keys. Native
  delivery refuses bridge claims. Functional bodies remain opaque. Replies
  use `Result=SUCCESS` or `Result=FAILURE` as payload type, with raw return
  bytes for successful RMI. `Optional.empty()` reports rejection and a
  present empty array represents successful void return. Message returns
  aggregate success. Notification completion means local submission only.
- One pending slot per request checks member, source, destination, interaction,
  operation, correlation and original deadline. Callers wait synchronously
  against a monotonic budget. JGroups owns asynchronous transmission and
  receive threads. The receiver suppresses expired work and late completion
  without interrupting running listeners. A timeout leaves effects uncertain.
  Functional APIs own idempotency, retry and Themis authorisation.
- Explicit targets require live Foundation component credentials sharing the
  registry. Revocation prevents further invocation. Table access and maintenance
  reclaim dead registrations. Fixed event counters distinguish transport,
  dispatch and heartbeat outcomes. Identity anomalies also emit fixed local
  warning codes. Foundation MetricsBroker currently accepts execution and
  executor observations only. ComponentRegistry offers local reporting,
  LogForwarder exposes shutdown reporting and AuditForwarder exposes lifecycle.
  Global health publication, managed diagnostics, metrics export and durable
  audit delivery need provider integration. Local observations discharge no
  audit obligation.

## Security selection and limits

Blocking TUNNEL with TLS, PING (three discovery runs), MERGE3, FD_ALL3,
NAKACK2, UNICAST3, STABLE, AUTH, GMS and FRAG2. The reconnect interval is
400 ms and GMS join timeout 1,500 ms. Each stock blocking GossipRouter
has its own bind address and port, with diagnostics, JMX and router suspect
emission disabled. Channel diagnostics are disabled. Router count comes from
configuration. There is no direct TCP peer stack in this topology.

JSSE uses one externally mounted plant PKCS12 key, password file and PEM
trust anchor. Require client certificates and chain validation plus exactly
one permitted URI SAN, for example `urn:harmonia:Role=Worker`. The suffix
is the URI-escaped canonical Role identity. The router selector trusts the
configured Role, without per-host DNS pinning. Plant instances remain local.
Provision the same plant credentials to its components. Use restricted,
read-only, stable mounts and controlled plant restart for replacement.
The stock admission token reads its store on channel start. Do not replace
files in place during a plant lifetime.

AUTH uses stock X509Token with coordinator authentication enabled, a
separate per-domain shared RSA PKCS12 (alias `mesh`), password file and
64 lowercase hexadecimal characters of independently provisioned random
admission material. This group key is distinct from each plant's TLS key.
The stock comparison ignores case. Restrict provisioning to admitted members
and rotate group material together. GMS checks selected join and merge
traffic. An isolated first member can form a singleton. This mechanism
does not establish token freshness or authenticate each data message.

**Residual AD-06 risk** — Each TLS session ends at its adjacent peer.
A receiver sees a logical JGroups source and a plant assertion. A compromised
admitted member may present a plausible false origin. No individual parcel
signature or cryptographic origin guarantee exists. Themis still decides
functional authority. A compromised router, revocation during established
sessions, credential rotation and long partitions require further assurance.

## Verification ledger

Linux x86-64, OpenJDK 21.0.13.1, Maven 3.8.7, JGroups 5.4.4.Final,
Jackson Core and CBOR 2.18.4, JUnit Jupiter 5.10.2, Surefire 3.2.5,
CPython 3.12.3, cbor2 5.6.5 and OpenSSL 3.0.13. The isolated driver uses
the standard local Maven cache and the checksum-verified cbor2 wheel from
the PoC dependency specification. Run at the repository root on Linux with
loopback access, OpenSSL, Java 21 and cbor2 on the Python import path.

```sh
timeout -k 5 120 mvn -o -B -pl :mechane-mesh,:mechane-moirai -am test
timeout -k 5 150 python3 -u mechane/mechane-mesh/src/test/python/live.py
```

| Outcome | Evidence |
| --- | --- |
| PASS | Maven, 17.226 s. Calliope 619, Foundation 39, Moirai 19, Mesh 6. Total 683 with zero failures, errors or skips. |
| PASS | Immutable input and accessor copies, all interaction kinds, optional crossing pair, invalid revision, expiry, correlation, truncation, trailing data, duplicate keys, oversize and nonbinary payload rejection. Python → Java → Python equality for all eight kinds and 256 octet values. |
| PASS | Revocation, duplicate RMI, cross-owner denial, deregistration, missing targets, failure followed by successful invocation, aggregate Message and Notification observations, late and unmatched replies. |
| PASS | Sampled both eligible replicas, retained successful affinity, invalidated on failure and departure. Rejected unknown members, inconsistent roles and changed claims. Excluded conflicting ownership and cleared disconnected associations. |
| PASS | Live TLS positive controls, missing and expired client, wrong URI Role, reverse trust rejection, Java outbound Role checks and missing, wrong or expired local material. A valid TLS participant with a different admission value failed GMS with authentication failure. |
| PASS | Strict `javadoc --release 21 -Xdoclint:all -Werror` over all changed production Java sources with Calliope, Foundation, Jakarta annotation, JGroups and Jackson classpath. Filesystem diffs and whitespace, conflict marker, private key marker and Java length checks. POM graph traversal and reactor order confirm Mesh → Foundation → Calliope and Moirai → Foundation, with no cycle. |
| BLOCKED then resolved | Sandbox denied loopback sockets and Maven cache writes. Approved execution outside that sandbox enabled the bounded runs. |
| FAIL then corrected | Initial preflight passed EC as a JSSE server authentication type. Switched to the TLS 1.3 UNKNOWN check. An expanded negative fixture expected the wrong exception for an absent store. Corrected the assertion and reran. No outstanding assertion failure. |
| NOT EXECUTED | Full production reactor, WildFly deployment, managed CDI composition of Mesh, six domains, real infrastructure providers, sustained load, long partition and merge, revocation and complete MeshBridge failure. |

### Final live run, 26 December 2026 around 11:03 UTC

Three loopback router JVMs (46589, 46590, 46591) each reported two
registrations. JVM 46820 formed the initial group. JVM 46881 failed AUTH.
JVM 46930 joined and exchanged RMI, explicit rejection, Message,
Notification and a valid heartbeat. A 180 ms call timed out while its
500 ms listener finished and the endpoint suppressed the response.

The driver stopped one router, observed two links per endpoint, completed
RMI and restored three links with JVM 47125. It paused all router processes
after a held invocation began, released the listener and observed the
caller timeout. A second short request expired during the pause. Resuming
forwarding produced one late reply, one rejected expired request and the
still-live notification. All router processes were then stopped. Both
endpoints observed zero links and the attempted call reported unavailable.
Replacement routers 47229, 47230 and 47231 restored three links. Fresh
announcements restored discovery and RMI succeeded.

After an additional 800 ms the receiver counted five successful RMI
dispatches (including the slow and held operations), two notifications and
one message, exactly as submitted for successful dispatch. No duplicate
was observed in that window. This supplies no exactly-once guarantee.
Same-endpoint stop/start succeeded. Departure removed the peer from
resolution and replacement JVM 47420 was discovered and served RMI.
Final termination and rebinding all three router ports took 0.339 seconds.
Temporary credentials were confined to a disposable directory.

JGroups logged transient missing destinations around departures and one
JGRP000053 pool warning during restart (maximum 200, active 0). The cause
of that warning remains unresolved. Repeat restart under load with pool
and shutdown observations before drawing capacity conclusions. Protect
third-party runtime logs separately from Mesh counters.

## Deferred work

Increment 2 owns WebSocket, MeshBridge ProcessingPlant, native Python,
provenance enrichment, bridged discovery, non-preemptive affinity and
conflicting Bridge ownership. Increment 3 owns six-domain composition,
ProcessingPlant choreography, Moirai-managed primary executions, integrated
metrics and wellbeing, wider failure recovery and WildFly assurance.
Neither increment has started.

## Follow-up engineering investigation, 26 December 2026

This supplements the original run above. The review request was based on
the completion report. It does not constitute independent verification or
Solution Architect acceptance. Changes are confined to tests and this note.

### JGRP000053 on the retiring endpoint

**Confirmed rejection, probable shutdown race.** The original log names
the retiring channel (mhasus18-47336). It predates the replacement channel's
address assignment. No stack or executor state was recorded for that event.
The new evidence demonstrates a matching mechanism without proving the
identity of the original rejected task.

In JGroups 5.4.4.Final, [ThreadPool.java](https://github.com/belaban/JGroups/blob/jgroups-5.4.4.Final/src/org/jgroups/util/ThreadPool.java#L234-L251)
increments the rejection counter and logs ThreadPoolFull on
`RejectedExecutionException`. That submission returns false. The warning
is rate limited, so warning counts cannot establish rejection counts.
The final argument labelled `active` comes from `getThreadPoolSize()`
(lines 171–181), which reads worker count. Busy worker count is a different
accessor. `destroy()` issues shutdownNow and a bounded termination wait.
The pool rejects new submissions once shutdown starts, even at zero load.

The endpoint detaches its channel before closing it. NativeChannel marks
itself closed before JChannel.close. In the stock TCP receive loop,
TcpConnection.Receiver.stop clears a flag. An already entered receive
can still reach RouterStub, TUNNEL, TP and the message processing policy.
The handoff to the transport executor occurs before the Mesh receiver
callback. Moirai has no role in that handoff.

| Test | Result |
| --- | --- |
| Isolated stock pool, one busy worker and capacity one | PASS. Rejected while running. Warning showed max 1 and active 1. |
| Isolated stock pool, one past worker and completed shutdown | PASS. Rejected with max 200 and active 0, matching the original text. |
| 20 ordinary restarts, 50 with peer renewals during restart, 100 with renewals before and during restart, then three ordinary restarts | PASS. 173 retired pools terminated by the post-restart sample. Peaks were 2–4 of 200. Zero observed running, closing or asynchronous rejections. Each generation rediscovered its peer and completed RMI. |
| Separate forced interleaving on live TUNNEL | PASS. One inbound multicast paused before stock processing. The old endpoint stopped and the held receiver resumed before restart. One rejection occurred on the terminated executor. No running or asynchronous rejection. The new generation rediscovered its peer and completed RMI. |

Selected evidence from the forced run at approximately 11:10 UTC follows.

```text
REJECT shutdown=true terminated=true size=0 active=0 peak=2 max=200 task=org.jgroups.util.MaxOneThreadPerSender$BatchHandlerLoop
WARNING: JGRP000053: mhasus18-28851: thread pool is full (max=200, active=0)
BARRIER true 2 200 0 1 1 0
PASS shutdown and port reuse 0.173
```

The captured stack ran from TcpConnection.Receiver through RouterStub,
TUNNEL.receive, TP.handleSingleMessage, the test barrier and
MaxOneThreadPerSender.Entry.submit to ThreadPool.execute. This additional
run deliberately widened a scheduling window. Count it separately from
the 173 unforced restarts. The four suites used three independent routers
and separate participant JVMs. Final port reuse took 0.109, 0.157, 0.207
and 0.173 seconds respectively. This checks executor termination and port
release, without proving absence of all resource leaks or safety under
arbitrary concurrent application work.

**Disposition recommended for review** — Keep the warning visible. No
evidence justifies increasing pool capacity, transferring work to Moirai,
changing shutdown order or retrying functional operations. Before adding
concurrency, retain the restart regression. Investigate rejection during
steady operation, a pool surviving retirement, unexpected listener activity
after withdrawal or a failed recovery as separate failures. A rejected
submission can drop work even when it is consistent with shutdown. The
original operation's effect remains unknown.

### Revised AD-06 live evidence

All four suites checked both directions against independently read fixture
identities. After router recovery and each participant restart the resolved
endpoint matched the remote component Instance and the controller's
asserted plant matched the remote plant Instance. Stop/start preserved
identity. Process departure removed eligibility. A fresh process acquired
a different endpoint Instance and was rediscovered.

**Live negative control passed.** The replacement receiver allowed the
peer through mTLS and cluster admission but omitted its endpoint Role
from local discovery policy. The controller recorded IDENTITY_DENIED,
resolution remained missing, and the endpoint separately recorded
IDENTITY_DENIED for the peer's notification. The registered listener
invocation count remained zero. The process logs contained the fixed
warning code. This exercises local reporting, without proving delivery to
Echo, Kybernetes or Kleio. Simultaneous conflicting claims were checked
in unit tests only. No live compromised-member impersonation was tested.
The original residual risk remains.

### Reproduction and verification

The [live driver](../../mechane/mechane-mesh/src/test/python/live.py)
uses the existing dependencies above. [MeshFixture](../../mechane/mechane-mesh/src/test/java/net/fhirfactory/harmonia/mechane/mesh/MeshFixture.java)
exposes only test commands. TransportProbe reads two named private fields
in the test JVM and delegates to the stock rejection handler. ReceiveBarrier
temporarily gates a single multicast in the controlled run only. The
`POOL` rows include the iteration index. The remaining fields in both
`POOL` and `BARRIER` are terminated, lifetime peak, maximum, observed
running and closing rejections, stock rejected messages and async rejections.

```sh
driver=mechane/mechane-mesh/src/test/python/live.py
MESH_RESTARTS=20 timeout -k 5 150 python3 -u "$driver"
MESH_RESTARTS=50 MESH_OVERLAP=1 timeout -k 5 150 python3 -u "$driver"
MESH_RESTARTS=100 MESH_OVERLAP=2 timeout -k 5 150 python3 -u "$driver"
MESH_RESTARTS=3 MESH_BARRIER=1 timeout -k 5 150 python3 -u "$driver"
```

TransportRejectionTest intentionally emits two warnings. The first
sandboxed Maven attempt was BLOCKED during JGroups network-interface
enumeration. The approved rerun passed both controls. No production
code, transport policy, pool configuration or Moirai lifecycle was changed.

Final verification passed with the affected reactor command above in
14.960 seconds. Calliope 619, Foundation 39, Moirai 19 and Mesh 8 total
685 tests with no failures, errors or skips. Strict production JavaDoc,
changed-file whitespace and dependency direction checks passed.

## Subsequent Solution Architect disposition

The Increment 2 assignment accepts Increment 1 with qualifications for
continued engineering development on `feature/BL-0016-Mechane-Foundation`.
The baseline is 685 passing tests with zero failures, errors or skips.
Keep the AD-06 residual risk, the original shutdown event's uncertainty,
the restart regression, runtime and provider qualifications, and all
deferred assurance obligations above. This authorises Increment 2 alone.
