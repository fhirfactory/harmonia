# Mechane Mesh Corrective Increment 06 — Engineering assurance

**Corrective Increment 06 — ACCEPT WITH QUALIFICATIONS.** See the
[Solution Architect disposition](#solution-architect-disposition-following-submission).
The [Q01–Q20 matrix](Mechane-Mesh-Corrective-06-disposition-matrix.md)
distinguishes the engineering findings from release decisions. See the
[evidence guide](Mechane-Mesh-Corrective-06-evidence/README.md) for commands,
environment, intermediate outcomes and reproduction limits.

## Scope and decision history

The Solution Architect authorised Q14 and Q16–Q18 under [CD-18](Todo-MechaneMesh-Corrective-02.md)
and the BL-0016 branch dispensation. Entry state was a clean working tree on
`feature/BL-0016-Mechane-Foundation`, HEAD
`7b84987e8688063dcb2b67c43d293539156ca74a`, Architecture 1.1.50. The index
matched HEAD at entry. No Git mutation was requested or performed.

- [01](Mechane-Mesh-Corrective-01-engineering-notes.md) established the qualified
  structural baseline. [02](Investigation-MechaneMesh-AuthenticationRecovery-02.md)
  separated admission, convergence and redundancy. Its timed-out control and
  failed Logging route check remain in the [02 record](Mechane-Mesh-Corrective-02-evidence/README.md).
- [03](Mechane-Mesh-Corrective-03-engineering-notes.md) established the six Topics,
  component settings and cross-language identity contract. [04](Mechane-Mesh-Corrective-04-engineering-notes.md)
  established Workshop coordination, assessed readiness, terminal stages and
  cleanup. [05](Mechane-Mesh-Corrective-05-engineering-notes.md) now records
  the Solution Architect's qualified acceptance of Q09–Q12 and preservation
  of 04 guarantees. Its five unexpected authentication rejections and three
  JOIN exhaustions remain part of the evidence.
- Original Increment 1 retains its historical qualification. Original Increment
  2 stays on hold. This submission supplies no acceptance, HCRL transition,
  architecture reconciliation, publication or software release. The existing
  [allocation, version and security standing questions](Investigation-MechaneMesh-EngineeringQuality-01.md#3-governing-design-and-engineering-conventions)
  remain open under AX-17.

## Q14 · Local observations and provider obligations

[MeshEventCounter](../../mechane/mechane-mesh/mechane-mesh-node/src/main/java/net/fhirfactory/harmonia/mechane/mesh/node/internal/instrumentation/MeshEventCounter.java)
and [Python observations](../../mechane/mechane-mesh/mechane-mesh-node-python/src/main/python/mechane_mesh/instrumentation.py)
keep bounded categories and the most recent diagnostic per event. Concurrent
events can replace a sample. Counts span starts and cannot reconstruct a
timeline. Each diagnostic can carry a component, closed domain, local generation,
phase or failure category, interaction kind and source, destination, parcel and
correlation fingerprints. Only a canonical opaque Instance suffix contributes
to a fingerprint (first 12 SHA-256 bytes rendered as hex). A dash indicates no
safe value. Fingerprints support correlation, carry no authority and can collide.
No free-form operation Topic, credential, body, certificate or exception text
enters this representation. TLS failures before peer identification have no
participant field. Session and channel callbacks retain original start context.

| Responsibility | Implemented observation boundary | Original Increment 3 obligation |
|---|---|---|
| MetricsBroker | Fixed counters exclude transient IDs. Endpoint submission, listener results and controller routing observations are separate. | Integrate governed Mesh measurements. Existing Foundation executor and execution contracts do not admit arbitrary Mesh metrics. |
| Echo | Read-only diagnostic samples and fixed local warning records. Sink errors are counted without repeating unsafe text. | Verify provider admission, filtering, disclosure and failure handling. Local process logging supplies no Echo receipt. |
| Kleio | Security denials remain distinguishable from invalid framing, dispatch errors and route unavailability. | Apply audit policy and verify mandatory retention, delivery and recovery. Volatile samples supply no durable evidence. |
| Local-Logger | Existing Foundation bootstrap and shutdown paths remain independent. Mesh reports local infrastructure failures through fixed diagnostics. | Verify actual availability through terminal shutdown and provider failures. No replacement provider was added. |

Native SENT means attempt, ACCEPTED means local future completion. WSS_ATTEMPT
and WSS_SENT distinguish socket submission from callback success. WSS_TO_MESH
means handoff to native submission. Python send_attempt, sent, send_failure and
send_unconfirmed distinguish cancellation from failure. Only matching RMI and
Message responses yield remote success or rejection. Heartbeat is wellbeing
evidence. Notification has no functional acknowledgement. Late completion,
timeout and interruption leave remote effects uncertain under AX-14 and AX-15.
A rejected group connection is distinct from TLS denial. JGroups' own AUTH
warnings and JOIN exhaustion remain separate library observations. Singleton
and shared views describe local membership only. No consensus is inferred.

## Q16 and Q17 · Cohesion and documentation review

- AX-04 keeps JGroups and Undertow responsible for machinery. ProcessingPlant
  consumes MeshManagement from one MeshNode Workshop. Its qualified controller
  coordinates sibling acquisition and reverse release. Registry containment
  remains independent of CDI injection. Operational reassessment can change
  while lifecycle remains STARTED. No framework or provider allocation changed.
- [Node](../../mechane/mechane-mesh/mechane-mesh-node/src/main/java/net/fhirfactory/harmonia/mechane/mesh/node/)
  keeps admission and exchange retirement with the endpoint. EndpointCredentials
  checks lifetime invariants and constructs a fresh channel using installed
  settings. NativeParcelBuilder constructs announcements. Controller views
  retain their domain and own lease and conflict decisions. Calls and listener
  execution remain outside the exchange monitor. A callback already admitted
  can outlive a stop. Test-only original-envelope submission still uses the
  existing package-visible relay.
- [Bridge](../../mechane/mechane-mesh/mechane-mesh-bridge/src/main/java/net/fhirfactory/harmonia/mechane/mesh/bridge/)
  keeps acquisition, expiry, withdrawal and shutdown in MeshWebSocketGateway.
  SecureListener builds the authenticated listener, pairs crossing IDs and
  observes asynchronous writes. A start captures the forwarding adapter and
  observation context together. The owner retains the server before opening it
  and retains worker evidence through release. Session conflicts are reported
  after leaving the ownership monitor.
- [Python](../../mechane/mechane-mesh/mechane-mesh-node-python/src/main/python/mechane_mesh/)
  separates immutable configuration, plant lifetime, endpoint work, observations,
  Topics and CBOR. The package preserves named entry points. The endpoint map
  and observation views are read-only. Pending inspection returns an immutable
  snapshot of keys. Fixture access to mutable sockets, jobs and pending futures
  uses private fields. Consumers that previously manipulated those internals
  must use the participant and listener operations. Reply matching now explicitly
  excludes unsolicited responses to an in-flight Notification.
- AX-07 and AX-18 preserve adjacent authentication and independent functional
  authority. Mesh keeps payloads opaque. A compromised admitted member could
  still assert a plausible origin. External provisioning, stable credential
  mounts, rotation and revocation assurance remain outside these tests.
  AX-09 and AX-10 support transient, bounded evidence and explicit degradation.
  Slow callbacks can still occupy library workers or block the Python loop.
  Cancellation requires cooperation. No sustained load, deadlock freedom or
  unlimited shutdown guarantee is claimed.

## Q18 · Verification ledger

The [original investigation §§4–8 and 12](Investigation-MechaneMesh-EngineeringQuality-01.md)
identified the following evidence limits. The [test inventory][cases] identifies
executed methods. [Reactor][java] passed 619 Calliope, 39 Foundation, 19 Moirai
and 15 Node cases (692 total, zero skips, errors or failures). [Python][python]
passed 16 tests. Bridge JVM tests run separately.

| Original verification gap | Correction and executed evidence | Remaining limit |
|---|---|---|
| Manual composition, registration totals and reference equality | [Lifecycle][life] checks both controller selections, one Workshop, 7 ordinary and 19 Bridge siblings, registration parents and ordered acquisition. [Replacement][replace] checks 18 selections, stable instances, reconstructed snapshots and a changed bound port. | Explicit Weld SE bean sets and synthetic local services only. |
| First-caller policy and default-domain assertions | MeshTest checks complete allocation, wrong or missing policy, lookup order and replacement. [Replacement][replace] checks independent budgets and missing required Role. Both languages consume all 42 shared Topic vectors. | URI spelling vectors complement live simple Role certificates. |
| STARTED, router links and sockets mistaken for health | [Lifecycle][life] observes INITIALISING → DEGRADED → FAILED → DEGRADED for the required Audit peer. The [04 peer-policy run](Mechane-Mesh-Corrective-04-evidence/peer-policy.txt) retains the case where local endpoints were operational but required peers missing. | Fresh local eligibility cannot establish all observers agree. |
| Listener restart bypass and terminal flags | [Replacement][replace] runs ordinary plant stop and restart. [Lifecycle][life] denies admission at startup and drain, submits during stage 06, checks reverse release at 07 and termination of 42 sampled workers per fully started case. Foundation and Moirai tests cover seven stages and Local-Logger fallback. | Direct gateway stop in the Bridge driver is an isolated fault stimulus. Stage 06 proves local submission only. |
| Incomplete historical release and bind failure | [Lifecycle][life] captures selection, missing router and actual BindException roots, checks zero remaining registrations and transport stacks, then primary and suppressed reporting failures. [Cleanup][cleanup] verifies interrupted stop and 12 released ports while preserving failure. | WELD-000019 remains visible for injected failures. No reconstruction of the original destruction cause or reclassification of the [historical runs](Mechane-Mesh-Increment-02-evidence/). |
| Listener authority, callback failure and withdrawal | MeshTest checks ownership and fan-out. [Python][python] checks exact handles, owner revocation, restart, terminal release and stop during fan-out. [Bridge][bridge] checks aggregate rejection and invocation of the second listener. | Already-started effects cannot be recalled. |
| Races, stale proofs and conflict recovery | TransportLifetimeTest exercises concurrent claims, reordered withdrawal and proof invalidation. [Bridge][bridge] requires one winner, proof after obsolete close, conflict exclusion while connected, then withdrawal and renewed eligibility. | Finite schedules, eventual propagation and independent observers. |
| Pending-free negative, altered expiry and retirement | TransportLifetimeTest rejects a wrong member while a valid slot remains live, then accepts the correct reply. It covers delayed failures, correlation reuse, interrupted admission and capacity. [Python][python] advances only the clock at exact expiry, checks blocked send cancellation, unsolicited Notification reply and slot release. | Remote effects after a timeout remain unknown. |
| Executor warning attribution and live recovery | [Native][native] exercises 3 → 2 → 3 and 0 → 3 links, delayed expiry, restart intervals 401–403 and the retired-reader barrier. TransportRejectionTest separates busy and terminated pools. | No inference about the original unforced warning, scheduling distribution or sustained saturation. |
| File exchange, stale Notification file and correlation | [CBOR][cbor] verifies a 1,048,576-byte base, one-byte excess rejection and exact enriched fields. [Native][native] covers eight kinds. [Bridge][bridge] checks paired crossings, waits for new bytes and matches the actual notify parcel fingerprint. | The codec boundary run is a file exchange. Live bidirectional functional traffic is on UserSpaceRMI. |
| Generic connection failure counted as credential rejection | [Bridge][bridge] requires three separate TLS_DENIED increments, no successful invalid upgrades and a valid same-listener control after each attempt. Malformed CBOR and three policy denials have distinct counters. [Native][native] checks the intentional mismatched AUTH exception and domain-specific GROUP_DENIED. | Missing certificate can fail before the trust manager. Evidence is no upgrade and a successful adjacent control. |
| Passive sockets during recovery | [Bridge][bridge] requires renewed controller-confirmed leases on every domain after isolated failover, preferred return and total outage. It separately checks socket continuity, peer discovery and functional calls. | Q15 retains ordered view agreement, every-domain peer exchanges and sustained redundancy. |
| Bare counters or warnings, unverified documentation and imports | [Bridge][bridge] checks local acceptance, two remote successes, two rejections and one timeout. [Python][python] checks privacy, failure and cancelled submission. Java checks generation and correlation samples. [Checks][checks], [assurance][cases] and [strict JavaDoc exit](Mechane-Mesh-Corrective-06-evidence/outcomes.txt) cover both modules, production size, explicit imports, acyclic declared dependencies, package placement and wire documentation. | Review supplements doclint. Static checks cover selected modules. Production provider verification remains Q20. |

## Continuing observations and boundaries

The [final Bridge run][bridge] completed seven expected Python dispatches with
zero duplicates and released all 36 ports (lines 698 and 724). Fresh eligibility
checks passed at lines 212, 541 and 603. **Transport reliability remains unresolved.**

- **Q15-A** — Three unexpected X509Token AuthHeader rejections during preferred
  return (362, 364, 368). Two IllegalBlockSizeException messages and one
  ArrayIndexOutOfBoundsException occurred nearby. The concurrency hypothesis
  remains unconfirmed. The native mismatched AUTH control was intentional.
- **Q15-B** — Two JOIN exhaustions (342, 450). Returning PID 572331 reported
  three links in every domain and view sizes 1, 1, 1, 1, 3, 4 (523–528).
  The [initial run](Mechane-Mesh-Corrective-06-evidence/bridge.txt) recorded
  two JOIN exhaustions and no unexpected AuthHeader rejections. These are
  distinct observations. Neither functional recovery nor a renewed WSS lease
  proves native convergence.
- **Q15-C** — The native driver restored three links. The returning Bridge
  reported OPERATIONAL under a fixture with no required remote peers. After
  total outage PID 578747 reported one link and DEGRADED in every domain
  (597–602, 701–706). The samples cannot establish continuous redundancy or
  reporting accuracy on every surviving member.

No dedicated Q15 investigation, JGroups change, weakened authentication or
warning suppression was undertaken. Q19 still requires measurement before
optimisation. Q20 retains production providers, autonomous supervision, registry,
managed runtime and integrated solution verification for Original Increment 3
under separate authority. The [evidence guide](Mechane-Mesh-Corrective-06-evidence/README.md)
records a corrected intermediate compilation failure and two launcher errors.
[Source and Git checks](Mechane-Mesh-Corrective-06-evidence/hygiene.txt)
document working-tree correspondence and index preservation.

## Solution Architect disposition following submission

**ACCEPT WITH QUALIFICATIONS.** The Solution Architect accepts Corrective
Increment 06 for engineering purposes under the existing BL-0016 branch
dispensation. All qualifications and evidence limits above remain in force.

- **Q14** remains partially resolved. Bounded local diagnostics cannot
  reconstruct an incident or establish provider admission, disclosure,
  metrics delivery, durable audit or independent logging through shutdown.
- **Q18** remains partially resolved. Stronger local assertions leave
  all-domain convergence, sustained redundancy and integrated provider and
  runtime assurance outstanding. The [final Python warning adjustment](Mechane-Mesh-Corrective-06-evidence/README.md#final-source-review)
  received focused regression verification (16 tests and source checks).
  Live deployment verification was not repeated after that adjustment.
- **Q15-A** remains unresolved. The [final Bridge run][bridge] recorded
  **three unexpected authentication rejections** during preferred return.
  The cause and the X509Token concurrency hypothesis remain open.
- **Q15-B** remains unresolved. The same run recorded **two JOIN exhaustions**.
  Functional recovery does not establish membership, discovery or routing
  convergence across all six domains.
- **Q15-C** remains unresolved. Sustained restoration of configured router
  links and registrations and accurate reporting across members remain unproven.

Lower counts than in Corrective 05 do not establish improved transport
reliability. Comparable execution conditions and sufficient evidence are
absent. Original Increment 1 retains its historical qualification. Original
Increment 2 remains on hold pending explicit Solution Architect disposition.
This decision grants no consolidated acceptance, authority to start Original
Increment 3 or formal software release acceptance.

[java]: Mechane-Mesh-Corrective-06-evidence/reactor-final.txt
[cases]: Mechane-Mesh-Corrective-06-evidence/assurance-reviewed.txt
[checks]: Mechane-Mesh-Corrective-06-evidence/checks-reviewed.txt
[life]: Mechane-Mesh-Corrective-06-evidence/lifecycle-final.txt
[replace]: Mechane-Mesh-Corrective-06-evidence/replacement.txt
[cleanup]: Mechane-Mesh-Corrective-06-evidence/cleanup.txt
[bridge]: Mechane-Mesh-Corrective-06-evidence/bridge-verified.txt
[native]: Mechane-Mesh-Corrective-06-evidence/native-verified.txt
[python]: Mechane-Mesh-Corrective-06-evidence/python-reviewed.txt
[cbor]: Mechane-Mesh-Corrective-06-evidence/cbor-final.txt
