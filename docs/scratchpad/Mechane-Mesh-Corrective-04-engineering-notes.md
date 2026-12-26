# Mechane-Mesh Corrective Increment 04 — Lifecycle and orchestration

**Submitted for Solution Architect review.** BL-0016 branch engineering,
Architecture 1.1.50. The [approved corrective design](Todo-MechaneMesh-Corrective-02.md)
includes the subsequent Workshop direction and the CD-05 and CD-07
clarifications. [Increment 03](Mechane-Mesh-Corrective-03-engineering-notes.md)
records the Solution Architect's qualified acceptance. Original Increment 1
retains historical qualified acceptance. Original Increment 2 remains on hold.

## Result for review

ProcessingPlant invokes the mandatory four-operation MeshManagement service.
The same MeshNode Workshop implements it in both deployments. A local
controller coordinates its siblings. During terminal shutdown the plant
retains Mesh through stage 06 and releases it at stage 07. The probes
distinguish successful local release, a failed release with continued cleanup,
and unresolved remote recovery. **Q15-A, Q15-B and Q15-C remain open.**

The branch engineering dispensation and the [outstanding reconciliation
matters](Investigation-MechaneMesh-EngineeringQuality-01.md#3-governing-design-and-engineering-conventions)
continue. The work preserves lifecycle versus health under AX-14, unconfirmed
outcomes under AX-15 and the distinction between branch decisions and accepted
architecture under AX-17. The existing 1.1.50 allocation, version semantics
and security principle questions remain for formal treatment. No release,
publication, HCRL transition or Git action is claimed.

## Component types and containment

```text
MechaneSoftwareComponent
├── ProcessingPlant
│   └── MeshBridge
├── Workshop
│   └── MeshNode implements MeshManagement
├── MeshNodeController
│   └── MeshBridgeController
├── MeshNodeEndpoint
├── MeshRepeater
└── MeshWebSocketGateway
```

Kybernetes owns the following runtime topology.

| Deployment | Plant child | Direct children of the Workshop | Total registrations including plant |
| --- | --- | --- | ---: |
| Ordinary | MeshNode | MeshNodeController and six endpoints | 9 |
| Bridge | MeshNode | MeshBridgeController, six endpoints, six repeaters and six gateways | 21 |

[Foundation](../../mechane/mechane-foundation/src/main/java/net/fhirfactory/harmonia/mechane/foundation/)
owns Workshop and MeshManagement. [Node](../../mechane/mechane-mesh/mechane-mesh-node/src/main/java/net/fhirfactory/harmonia/mechane/mesh/node/)
owns MeshNode, the ordinary controller and native endpoints.
[Bridge](../../mechane/mechane-mesh/mechane-mesh-bridge/src/main/java/net/fhirfactory/harmonia/mechane/mesh/bridge/)
owns the plant, controller specialisation, repeaters and gateways. The
Node module has no Bridge or Undertow dependency.

- MeshNode exposes MeshManagement and MeshWellbeing through restricted
  `@Typed` application scope. The latter permits observation, reassessment
  and STOPPED maintenance. It has no lifecycle commands. The plant has no
  controller injection. The four service operations remain inherited and final.
- MeshNode injects `@LocalController MeshDiscovery`. In the Bridge deployment
  CDI `@Specializes` selects MeshBridgeController and inherits the qualifier.
  Both expose MeshDiscovery and the internal EndpointRouting interface.
  The two verification deployments use separate Weld containers.
- Static application-scoped bindings select MeshPort, RouterPort and
  GatewayPort by `@MeshDomain`. The bindings restrict exposure to interfaces.
  Endpoint construction captures the controller proxy and delays its routing
  lookup until start. Gateway admission reads a live phase decision through
  a CDI BooleanSupplier. There is no Java parent chain.
- The Workshop validates its registered parent against the configured
  plant Role and checks the controller's Role and registered parent. The
  controller checks that acquired participants share its registered parent.
  It tracks acquisition order for cleanup. Only ComponentRegistry supplies
  containment. The live test provider implements that contract locally.
- BridgePublicationBinding and BridgeBinding were removed. The previous
  WebSocketGateway was replaced by MeshWebSocketGateway. PublicationManagement
  and SubscriptionManagement retain optional functional participation.
  The Bridge no longer requests a publication provider to acquire transports.

## Configuration, identity and ownership

[Calliope](../../calliope/src/main/java/net/fhirfactory/harmonia/model/configuration/)
holds immutable settings. A qualifier picks a bean. ConfigurationServer
selects by Concept and, for repeated components, a bootstrap Name unique
within that Concept. The plant, Workshop and controller each use singleton
selection. Every Role comes from configuration. MechaneSoftwareComponent
generates each Instance and registers it independently.

| Owner | Snapshot and operational responsibilities |
| --- | --- |
| ProcessingPlant | Local loader, bootstrap, reconciliation, authorisation, configured capability checks and ordered shutdown |
| MeshNode | MeshNodeConfiguration declares plant, Workshop and controller Roles and the domain-to-Role allocations. Own registration, aggregate state and assessment counters |
| Controller | Six discovery policies, maximum discovery window, wellbeing, reachability and conflict intervals, minimum view sizes and remote Role requirements. Owns membership, discovery, affinity and health views |
| Endpoint | One native channel, authenticated connections, discovery announcements, listener registrations, exchanges, deadlines, capacity, Heartbeat and framing |
| Repeater | One GossipRouter, TLS, bind address, port and connection limit |
| Gateway | TLS context, Undertow listener, worker settings, termination budget, session limit, admission and connection idle limits, frame bounds, session withdrawal and counters |

The configured gateway Role produces the registered bridgeWebSocketId.
The native endpoint in that domain supplies bridgeJGroupsId. Forwarding
retains sourceId and targetId. No additional endpoint, session registration,
transport identity or wire field was introduced.

Validated STOPPED replacements take effect on restart. The plant accepts
equivalent declarations by value. The Workshop preserves containment,
and the transport owners preserve their assigned domain and credentials.
Live changes remain disabled. Credential changes require controlled restart.

## Lifecycle and failure behaviour

1. **Initialise.** The plant establishes Local-Logger, local configuration
   and registry access before resolving Mesh. Identity, configuration
   application and registration precede each component's specialised hook.
   MeshNode initialises the selected controller. The controller acquires
   the six endpoints, with Bridge repeaters before them and gateways after.
   CDI's creation callback handles its own failed construction. Cleanup
   visits acquired references without resolving unused beans.
2. **Start.** The plant checks reconciliation, policy and declared component
   observations. Managed execution and applicable Camel instrumentation
   precede Mesh. The controller enables discovery. The Bridge starts all
   routers before any dependent channel, then all endpoints, then listeners.
   Ordinary endpoints connect to their configured remote routers. A bound
   listener requires a ready native endpoint and a STARTED plant before
   admitting a participant. Remote requirements are assessed independently
   so missing peers can connect. Optional functional capabilities retain
   their plant choreography.
3. **Ordinary stop.** The plant quiesces functional processing, calls
   MeshManagement.stop(), then stops managed execution and metrics. The
   Workshop delegates to the controller. Reverse order closes gateways,
   then native channels, then routers. Identities and settings survive.
4. **Terminal shutdown.** ProcessingPlant uses the existing isFinalStop()
   signal during automatic stop. It skips ordinary Mesh and Moirai stop.
   The ordered release sequence is 01 general processes including applicable
   Petasos, 02 Kleio, 03 Camel, 04 Themis, 05 Echo, 06 metrics and Moirai,
   07 functional subscriptions and publications where enabled, followed
   by MeshManagement.shutdown(). New admission closes before the drains.
   Existing transports remain available subject to their actual condition.
   Local-Logger remains the diagnostic fallback. Final release requires no
   Moirai tasks, Echo forwarding, remote authorisation or audit completion.

A failed start triggers reverse cleanup. Cleanup attempts later participants
despite earlier failures, retains primary and suppressed causes and preserves
unconfirmed plant steps. A FAILED component can release resources without
publishing a forbidden successful health transition. Listener workers and
JGroups executor termination are checked on close. The probes also inspect
transport stacks before JVM exit. An observed worker count covers the sampled
threads only. The bounds in the harness do not guarantee progress under
arbitrary blocked third-party code.

## Interpreting readiness

A live link, local membership, remote route and completed exchange answer
different questions. The local endpoint checks authenticated router links
and a connected view containing itself. A Bridge also checks its actual
router server and listener. Native functional traffic requires a started
endpoint and controller. Remote requirements apply per domain to the
aggregate across all six domains.

The configuration accepts a minimum native view size including self.
Each listed remote endpoint Role requires one unambiguous, unexpired
nonlocal route. Its configured count is the desired redundancy. Negative
Heartbeat observations exclude that route from the assessment. Unlisted
Roles are optional. Existing declarations without remote requirements use
a minimum view of one. These are engineering semantics for review.

An unmet initial requirement yields INITIALISING. Loss after usable service
yields FAILED operational status while lifecycle may remain STARTED.
Reduced redundancy with required capability intact yields DEGRADED.
OPERATIONAL means the configured checks passed at sampling time. A local
view size cannot prove all members agree. An advertisement cannot prove
an end-to-end exchange. Reassessment is explicit at startup and on demand.
No mandatory self-probe, automatic functional retry or unmanaged scheduler
was introduced. Managed periodic work and macro Heartbeat remain with
Original Increment 3. Conflict restoration remains with Corrective 05.

## Verification ledger

[Commands and environment](Mechane-Mesh-Corrective-04-evidence/README.md)
identify the host, test scope and intermediate runs. [Checks](Mechane-Mesh-Corrective-04-evidence/checks.txt)
record source digests, package boundaries, absence of superseded binaries,
dependency direction and compiled service signatures. All timings and PIDs
refer to the individual recorded runs.

| Evidence | Result and limit |
| --- | --- |
| [Java reactor](Mechane-Mesh-Corrective-04-evidence/regression.txt) and [selected Surefire cases](Mechane-Mesh-Corrective-04-evidence/test-cases.txt) | PASS. 619 Calliope, 39 Foundation, 19 Moirai and 11 Node tests. 688 total with zero failures, errors or skips. Strict [JavaDoc](Mechane-Mesh-Corrective-04-evidence/doclint.txt) passed. |
| [Python](Mechane-Mesh-Corrective-04-evidence/python.txt) and [CBOR](Mechane-Mesh-Corrective-04-evidence/cbor.txt) | PASS. Eight Python cases. Both runtimes consumed 42 shared Topic vectors. The base limit of 1,048,576 encoded bytes passed and the next byte failed. Enriched round-trip retained exact fields and binary payload. |
| [ProcessingPlantTest](../../mechane/mechane-foundation/src/test/java/net/fhirfactory/harmonia/mechane/foundation/components/ProcessingPlantTest.java) | PASS. Real inherited plant lifecycle and Weld test capabilities exercised all seven ordered stages, repeatable stop, no premature terminal Mesh stop, stage failures and Local-Logger fallback. MoiraiTest separately verifies Mesh release after real primary cancellation, including the unconfirmed Moirai case. |
| [LifecycleProbe](../../mechane/mechane-mesh/mechane-mesh-bridge/src/test/java/net/fhirfactory/harmonia/mechane/mesh/bridge/fixtures/LifecycleProbe.java) and [live trace](Mechane-Mesh-Corrective-04-evidence/lifecycle.txt) | PASS. Both CDI selections, Workshop topology, all routers before endpoints before listeners, listener admission denied during startup and final drain. At stage 06 the Workshop was STARTED, a native announcement was submitted and listeners remained live. Stage 07 recorded gateways, endpoints, routers, controller and Workshop. Each of the two fully started Bridge cases observed termination of 42 sampled workers with zero remaining transport stacks. The Bridge uses a bounded test Moirai control. |
| [Failure paths](Mechane-Mesh-Corrective-04-evidence/lifecycle.txt) and [interrupted release](Mechane-Mesh-Corrective-04-evidence/cleanup.txt) | PASS. Failed gateway selection, channel without any authenticated router, and occupied Audit listener all cleaned up. Two injected STOPPED reporting failures preserved the primary cause and suppressed the second. An independent interrupted repeater stop left a live router for FAILED cleanup. All twelve local ports were released while the plant retained MESH as unconfirmed. Weld destruction errors remain visible in deliberately failed shutdown cases and existing Foundation and Moirai fixtures. |
| [Replacement](Mechane-Mesh-Corrective-04-evidence/replacement.txt) | PASS. Equivalent reconstructed plant and Workshop, changed controller requirements, router limit and gateway port, stable Workshop, endpoint and gateway identities, rejected live replacement, terminal shutdown from STARTED. An absent required Java Role kept the aggregate INITIALISING with local admission open. |
| [Two plants](Mechane-Mesh-Corrective-04-evidence/lifecycle.txt) | PASS. A second Weld container ran an ordinary ProcessingPlant with remote routers and six live domains. A required Audit peer produced INITIALISING → DEGRADED → FAILED → DEGRADED as it appeared, departed and returned. The fixture used a shared synthetic bootstrap model with an ordinary Workshop allocation. |
| [Native driver](Mechane-Mesh-Corrective-04-evidence/native.txt) | PASS for eight interaction types, trust and admission negatives, Heartbeat, RMI, notifications, expiry, link loss and return, three restarts, departure, rediscovery and port reuse. The forced retirement control again produced JGRP000053 after executor termination. |
| [Bridge driver](Mechane-Mesh-Corrective-04-evidence/bridge.txt) | PASS for exercised assertions, qualified by Q15. Three Bridge JVMs, preferred affinity, preserved parcel identities and crossing pair, functional traffic, exclusion and withdrawal, isolated failover, preferred return, total outage recovery with seven expected Python dispatches and zero duplicates, all 36 ports released. |

These are complementary checks. The seven-stage test uses injected capability
fixtures, the live Bridge uses real JGroups and Undertow, and MoiraiTest uses
the actual execution implementation. No production-provider or WildFly
deployment is implied. The historical [controller-only run](Mechane-Mesh-Corrective-04-evidence/before-workshop/bridge.txt)
also exposed unexpected authentication rejections and JOIN exhaustion.
It predates the additional Workshop instruction.

## Finding dispositions for this submission

| Finding | Engineering assessment |
| --- | --- |
| Q01 | Lifecycle ownership and terminal ordering implemented under the superseding Workshop decision. |
| Q02 | Static CDI allocation complete for this scope. Verified nine and twenty-one registrations and registry-reported sibling relationships. |
| Q03 | Configured health and lifecycle admission implemented. Remote recovery convergence remains qualified below. |
| Q04 | Partial setup, startup rollback, FAILED cleanup and continued release verified. Unconfirmed release remains visible. |
| Q05–Q08 | Prior qualified disposition retained. Domain selection, replacement and cross-runtime identity regression checks passed. |
| Q09 | Atomic session ownership remains for 05. |
| Q10 | Conflict restoration and positive eligibility confirmation remain for 05. |
| Q11 | Transport generations, retirement races and atomic exchange admission remain for 05. |
| Q12 | Python component credentials and ownership remain for 05. |
| Q13 | Component-local policy and STOPPED replacement implemented for 04. Managed assessment scheduling remains separate. |
| Q14 | Consolidated attribution and provider instrumentation remain for 06 and the applicable production work. |
| Q15 | Three continuing qualifications below. |
| Q16–Q18 | Focused organisation, documentation and assertions included. Consolidated assurance remains for 06. |
| Q19 | No discovery optimisation or performance conclusion. |
| Q20 | Original Increment 3 managed runtime and production integration remain outside scope. |

## Q15 observations

**Q15-A — unresolved.** The native mismatch is an intentional rejection.
The default Bridge run recorded three unexpected AuthHeader rejections
on member `mhasus18-58044` at lines 328–339, alongside two
IllegalBlockSizeException messages and one ArrayIndexOutOfBoundsException.
Their timing establishes no cause. The historical authentication question
remains unresolved. No authentication mechanism, workaround or dependency
version changed.

**Q15-B — unresolved.** The default run recorded two JOIN exhaustions
at lines 311 and 439. Returning b0 PID 417880 reported three links per
domain but four single-member views at lines 520–525. Its policy required
no remote participants and only local membership. The OPERATIONAL aggregate
therefore described only local readiness. Later total-outage recovery used
PID 423263. Functional recovery does not prove convergence of the earlier
PID, all ordered views or all eligible routes.

**Q15-C — unresolved.** The native run recovered 3 → 2 → 3 and 0 → 3.
In the default Bridge run the first, second and third JVMs sampled one,
two and three links respectively. The first two reported DEGRADED.
After total outage only one Bridge was running. Its six one-link observations
were DEGRADED at startup and before stop. Samples do not establish continuous
restoration of all configured links and router registrations across all
survivors after interruption.

### Explicit peer requirement control

The [second three-Bridge run](Mechane-Mesh-Corrective-04-evidence/peer-policy.txt)
configured every domain to require at least two view members and one
remote Bridge, with two remote replicas desired. These are test inputs.
The three successive Bridge starts reported INITIALISING, DEGRADED and
OPERATIONAL respectively. At preferred return PID 438113 had three links
per domain but five single-member views. The Workshop aggregate correctly
remained INITIALISING even though all six local endpoints reported
OPERATIONAL (lines 522–528). This run saw three JOIN exhaustions
(lines 304, 448 and 587) and three unexpected authentication rejections
(lines 318–328). The third exhaustion followed total outage. With just one
Bridge remaining, the Workshop correctly stayed INITIALISING for missing
required peers. The exercised exchange recovered with seven expected Python
dispatches, zero duplicates and all 36 ports released (lines 622–648).
The additional policy changes what is assessed. It does not repair the
underlying recovery problem.

## Boundary

The submission covers the requested branch engineering increment only.
The integrated solution release gate, production Kybernetes, Echo, Themis
and Kleio providers, WildFly verification and subsequent increments remain
outside this assignment. No acceptance or closure is inferred. Stop for
Solution Architect review.

## Solution Architect disposition after submission

**ACCEPT WITH QUALIFICATIONS** under the existing branch engineering
dispensation. The Solution Architect accepts the reported implementation
and verification of MeshNode Workshop abstraction, identity, configuration,
registration, containment, Controller specialisation, CDI allocation,
MeshManagement delegation, lifecycle choreography, seven-stage shutdown,
admission and configuration-dependent readiness, partial failure handling,
resource cleanup and regression. This grants no formal software release acceptance.

Q15-A (unexpected authentication rejections and the unresolved X509Token
concurrency hypothesis), Q15-B (discovery and routing convergence including
JOIN exhaustion) and Q15-C (router redundancy restoration and reporting)
remain open. Retain all evidence. Observe, instrument and report during
Increment 05 verification without dedicated investigation, authentication
weakening, warning suppression, dependency upgrades or speculative workarounds.
Original Increment 2 remains on hold pending corrective programme acceptance.
