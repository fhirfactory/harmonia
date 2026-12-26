# Mechane-Mesh engineering quality and design alignment

Submitted for Solution Architect review · 26 December 2026 · BL-0016 branch engineering investigation

## 1. Executive assessment

**Keep Increment 2 on hold.** Return the Bridge composition and session ownership code for bounded partial reimplementation under a separate assignment. Preserve Increment 1’s qualified engineering acceptance and reopen the shared defects below for correction. The evidence supports continued use of the transport libraries, parcel model and much of the native endpoint. It cannot support qualified acceptance of the current Bridge.

Three observations drive this recommendation.

1. The plant can declare itself operational with unresolved cluster membership. Its normal shutdown closes communications before stage 06 even though it also registers a stage 07 callback. A failed start exposes a second, predictable failure during cleanup.
2. A live socket, a lease observed by the local channel and an unambiguous destination are three different facts. The implementation sometimes treats them as interchangeable. Concurrent session changes and delayed callbacks need controlled verification.
3. Two unexpected authentication rejections occurred **after** a restarted member had already formed a singleton. Later functional recovery used a different JVM. Neither the initial split nor its resolution can be inferred from the authentication errors.

The positive tests are valuable. They establish specific exchanges, exclusions and recovery observations. They do not establish controller-led operation, managed readiness or safe termination. No correction or Increment 3 work is authorised by this assessment.

## 2. Scope, evidence boundary and source inventory

I inspected the working files, both engineering inventories, the scratchpad decisions and investigations, the retained transcripts, harnesses and relevant 5.4.4.Final library sources. This is static review and evidence analysis. I did not run the builds, drivers or tests, inspect Git, or change existing evidence. The branch designation `feature/BL-0016-Mechane-Foundation` comes from the instructions and notes. No historical tree comparison or exact source-to-binary attestation is implied. In particular the failed-bind stack names BridgeResources line 96, now line 98 for gateway startup.

The following key resolves all bare filenames and line ranges in this report. Java type names denote the corresponding `.java` files. Lines are one-based in the reviewed working files.

- [J](../../mechane/mechane-mesh/src/main/java/net/fhirfactory/harmonia/mechane/mesh/) contains the entire Mesh Java production package. [P](../../mechane/mechane-mesh/src/main/python/) contains `requirements.txt` and `mechane_mesh/{__init__.py,wire.py}`. Below, **participant** means that initializer.
- [C](../../calliope/src/main/java/net/fhirfactory/harmonia/model/) contains `configuration/Mesh*.java` and `core/messaging/mesh/*.java`. Other Calliope references use `operations` or `core/naming`.
- [F](../../mechane/mechane-foundation/src/main/java/net/fhirfactory/harmonia/mechane/foundation/) contains components MechaneSoftwareComponent (**MSC**) and ProcessingPlant (**PP**), services and valuesets. [Moirai](../../mechane/mechane-moirai/src/main/java/net/fhirfactory/harmonia/mechane/moirai/) supplies execution infrastructure.
- [Java fixtures](../../mechane/mechane-mesh/src/test/java/net/fhirfactory/harmonia/mechane/mesh/), [Python drivers and tests](../../mechane/mechane-mesh/src/test/python/) and [E, the retained evidence directory](Mechane-Mesh-Increment-02-evidence/) are indexed in §4.

### Production review and semantic documentation ledger

The 20 Java rows cover all production Java files identified by the two inventories and filesystem cross-check. The increment column records origin and known subsequent work. The last column assesses the contract a maintainer can learn from the source.

| File | Increment | Responsibility, useful documentation and material omissions |
|---|---|---|
| C MechaneMeshInteractionTypeEnum 4–26 | 1 | Eight wire names and reply predicate are clear. The announcement label describes renewal only, while withdrawal now shares it. |
| C MechaneMeshParcel 10–95 | 1 | Good field meanings, paired provenance, defensive copies, positive lifetime and safe rendering. Explain Topic equality, control bodies and why bridge IDs convey correlation rather than proof. |
| C MeshConfiguration 13–129 | 1 | Sealed settings, Identity, Admission, Endpoint and Repeater describe file references and independent budgets well. Explain replacement limits, overflow, peer policy and who checks settings subtype. |
| C MeshDiscoveryConfiguration 9–60 | 1 → 2 | Native and delegated permissions are distinguished. Document map/set consistency, controller Role scope, denied cases and the difference between entitlement and observed ownership. |
| C MeshBridgeConfiguration 10–134 | 2 | Domain and Binding give a useful inventory. Explain fixed participation, empty prerequisites, shared credentials, lease reuse, validation limits and restart rules. Distinct strings do not guarantee distinct listeners. |
| J ParcelCodec 20–143 | 1 | Explicit binary map, checked failures and sanitised decode errors. Specify field presence, maximum encoded size and interoperability limits after enrichment. |
| J NativeParcels 14–75 | 1 | Explains reply status and deadline preservation. Document null failure versus zero-length success, valid input kinds and provenance added on crossing. |
| J MeshListener 7–21 | 1 | Correctly puts policy on functional owner. Missing callback thread, blocking, concurrent use, interruption and non-null RMI result obligations. |
| J Listeners 19–130 | 1 | Useful snapshot and lazy sweep rationale. Explain same-registry capability, fan-out removal multiplicity, concurrent revocation and callbacks already selected. |
| J Exchanges 23–109 | 1 → 2 | Describes pending calls and no replay. Explain all matching predicates, membership races, uncertain timeout effects and which failures invalidate affinity. |
| J MeshEvents 7–31 | 1 | Cumulative semantics clear. Fixed names are a caller convention over an unrestricted String map. Explain approximate concurrent samples and local-only warning delivery. |
| J MeshTrust 33–184 | 1 → 2 | Useful adjacent-peer and single-key scope. Document preflight versus handshake, URI rendering, material lifetime, group-store reread and failure disclosure. |
| J NativeChannel 28–130 | 1 | Stack choices and asynchronous handoff have rationale. Generation guarantee exceeds entry checks. Explain callback context, pool rejection, closure and unconfirmed sends. |
| J MeshNodeEndpoint 36–492 | 1 → 2 | Public calls explain rejection, timeout and submission well. Missing state/lock contract, gateway mode, renewal duty, race boundaries, partial release and restrictions on calling back into transport. |
| J MeshNodeController 29–198 | 1 → 2 | Describes discovery and default lookup. No useful contract for policy installation, domain selection, reconfiguration, readiness or coordination. |
| J MeshRepeater 17–126 | 1 | Single router ownership is clear. Explain start prerequisites, health evidence, restart identity and what confirms release after failure. |
| J MeshBridge 20–90 | 2 | Summarises inheritance. Comments on resource retention and quiescence overstate implementation. No replacement or failed-shutdown contract. |
| J BridgeResources 22–135 | 2 | Group order documented. Missing concrete binding dependency, single-use assumptions, ignored lookup arguments, partial progress, failure aggregation and lifecycle authority. |
| J WebSocketGateway 25–290 | 2 | Useful TLS and buffer comments. “Only” live bindings understates server, identity, advertisement and shutdown ownership. Session lacks an atomicity, lock and callback contract. |
| J DomainRoutes 23–286 | 2 | Helpful member/endpoint key and conflict rationale. Explain monitor scope, native dependency, policy fallback, renewal ordering, withdrawal matching, eligibility and cost. |
| P participant 1–320 | 2 | Loop affinity, non-preemption and outcome summaries help. Public mutable state, ownership, cancellation, reconnect supervision, job limits and shutdown obligations need contracts. |
| P wire.py 1–176 | 2 | Explains timestamp equivalence and duplicate-key protection. Specify supported Topic grammar, version comparison, map forms and framing limits. |
| P requirements.txt 1–2 | 2 | Pins cbor2 5.6.5 and websockets 10.4. Record the Python runtime requirement alongside them. `asyncio.timeout` needs Python 3.11 or later. |

The [root POM](../../pom.xml) 46–49 includes the reactor entry. [Mesh POM](../../mechane/mechane-mesh/pom.xml) 24–85 inherits the parent and declares Undertow Core 2.3.18.Final (2), JGroups 5.4.4.Final, Jackson CBOR 2.18.4, Foundation, provided Jakarta APIs and test-only Weld SE/JUnit. [Foundation](../../mechane/mechane-foundation/pom.xml) 31–40 depends on Calliope, [Moirai](../../mechane/mechane-moirai/pom.xml) 31–40 on Foundation. [Calliope](../../calliope/pom.xml) 31–44 has no reverse edge. These directions fit the engineering boundary. Transport implementations stay out of Calliope. Mesh consumes Foundation contracts without a direct Moirai dependency. Python is source-tree only.

Neither increment inventory lists a Foundation or Moirai edit. Production references there identify pre-existing publication/subscription and shutdown contracts, with no Mesh implementation import found. I examined those integration points, configuration, credential, lifecycle and execution behaviour as shared dependencies. The earlier Foundation reshaping and Moirai import moves belong to the [Foundation notes](Mechane-Foundation-engineering-notes.md). Attributing additional edits to either Mesh increment would require a baseline beyond the supplied inventories.

## 3. Governing design and engineering conventions

The [Mesh design](Todo-MechaneMesh-01.md) (**D**) §§1–12 and the Solution Architect dispositions in the [native notes](Mechane-Mesh-Increment-01-engineering-notes.md) and [Bridge notes](Mechane-Mesh-Increment-02-engineering-notes.md) govern this branch assessment. The later assignments establish the increment boundaries. The [security principle](Todo-ArchitectureSecurityPrinciple-01.md), [authentication study](Investigation-MechaneMesh-Authentication-01.md), [cluster survey](Investigation-MechaneMesh-JGroups-ClusterAuthentication-01.md) and [transport PoC](Investigation-MechaneMesh-Transport-PoC-01.md) preserve the original failed assurance experiment. Revised AD-06 and D §§8.3, 9–11 govern now. The PoC’s ten-field comparison, proposed signing studies and original mandatory origin guarantee do not define current acceptance.

[Foundation 01](Todo-MechaneFoundation-01.md) (**F1**) §§2–10, [Foundation 02](Todo-MechaneFoundation-02.md) (**F2**) §§3–11 and [Moirai](Todo-MechaneMoirai-01.md) §§7–14 distinguish CDI creation, logical containment, assessed health, managed behaviour and seven-stage release. The Calliope [heartbeat](Todo-CalliopeUpdateForMechane-01.md), [base](Todo-CalliopeUpdateForMechane-02.md) and [identity refinement](Todo-CalliopeUpdateForMechane-3.md) decisions distinguish externally protected assessments and contextual Instance Topics from the earlier separate UUID proposal.

The [Implementation Guide](../../enterprise-architecture/implementation/Harmonia-Implementation-Guide-Philosophy.md) (**G**) §§2–8, 11 requires defensive failure paths, educational documentation and cohesion. Under the [axioms](../../enterprise-architecture/governance/architectural-axioms.md), AX-04/10 support stock transport and explicit failure handling, AX-07/18 preserve security and functional ownership, AX-14/15 distinguish rejection, uncertain effects and release, and AX-17 preserves unresolved authority. [Architecture 1.1.50 DR-1–6](../../enterprise-architecture/design/register/1.1.50/hcrl-1.1.50-001.complete.md) remains authoritative. The branch’s concrete Calliope SoftwareComponent and Topic identity still require reconciliation with Foundation allocation and versioned reference semantics. This pre-existing discrepancy is separate from Mesh’s own validator.

This is a scratchpad report under the continuing branch dispensation. Review and provenance are bounded to this investigation. No HCRL iteration, candidate acceptance, architectural change, release, publication or repository transition is asserted. Explicit decisions include controller leadership, six independent domains, N > 2 bridges, local bootstrap, assessed readiness, authenticated participation and opaque functional payloads. Language bindings, internal helpers, status encoding, local acknowledgement and library selection allow engineering judgement within those constraints. Neither successful execution nor convention grants an exception.

## 4. Functional evidence assessment

The following results refer to the retained runs. Reproduction commands, environment and bounds are in the two notes. All transcript names below are relative to E.

| Evidence and assertions | Supported conclusion and limit |
|---|---|
| baseline.txt 196,396,548,596,607 and i2tests.txt 198,407,568,627,638 | Both affected reactors passed 619 + 39 + 19 + 8 = 685 with zero skips, failures or errors. Original 683 gained two rejection controls. No new Java Bridge JUnit population. Foundation/Moirai destruction diagnostics in deliberate failure cases are distinct from the Bridge bind failure. |
| MeshTest 60–163,179–219,239–322 | Positive copies, all kinds, malformed CBOR, owner removal, fan-out, affinity, conflicting native claims and disconnection. Random sampling checks reachability of both choices, not distribution. The unmatched test has no active slot, so cannot prove a wrong reply leaves a live Java call intact. |
| MeshFixture 45–118,122–222,234–342 and live.py 30–64,111–225,268–313 against native-final.txt 1,128–176,222–235 | Independent loopback routers and peers, synthetic TLS controls, mismatched admission failure, genuine pause/resume and loss, late and expired traffic, replacement and restricted policy with zero observed invocation. Codec round trip is a file exchange. Counts cover a finite window. |
| TransportRejectionTest 18–63, TransportProbe 20–68, ReceiveBarrier 25–86, live.py 228–267 and native-final.txt 179–216 | Distinguishes busy versus terminated pools. Three ordinary samples peaked at 3/2/2 of 200. One forced late handoff rejected after termination. Probe wraps stock rejection and reads private fields. The 173 earlier unforced observations remain historical. Neither the original warning’s cause nor arbitrary shutdown safety follows. |
| test_participant.py 14–97 and pyresults.txt 1–10 | Five unit passes include a live pending future, bad source, expiry, removal handles and fan-out. Stub plant, direct dispatch and no real socket. The late case changes deadline as well as age. |
| BridgeFixture 25–176,178–214, BridgePeer 24–154, bridge_live.py 26–129,156–205 and bridged.txt 1–132 | Weld SE with explicit bean selection, three Bridge JVMs, one independent Java peer, one Python process running participant and driver. Six WSS connections, bidirectional RMI, Message, Notification and heartbeat on USER_SPACE_RMI. Exact synthetic Notification comparisons include 256 octets and normalised timestamps. They use null correlation and manual relay/send for the originals. Other calls test correlation indirectly. |
| bridge_live.py 206–248,251–292 and bridged.txt 147–161,232–233,410–489 | Duplicate on another bridge excluded at sample, withdrawal and renewed discovery, domain failover, JVM kills, non-preemption, total loss, restored identities and calls. Seven recorded Python callbacks, no excess in that sample. Clean final exits and 36 successful binds give process-level evidence. SIGKILL proves loss only. |
| interrupted.txt 547–551 and following, bind-failure.txt 118–149 | Earlier recovery and release **UNRESOLVED**. Separate third-Bridge bind **FAIL** blocked that attempt. A later isolated pass cannot clear either historical qualification. |
| initial-doclint.txt 1–6, check-results.txt 1–4, checks.py 5–24 | First strict documentation check failed, recorded rerun passed after constructor prose. Text and direct POM checks have narrow scope. The reproduction command’s Calliope scan glob covers configuration only, while the JavaDoc command includes the parcel package. |

Reproduction depends on Linux signals, OpenSSL, loopback, local Maven artifacts, the Surefire XML classpath, the pinned Python environment and enabled assertions. The live drivers run separately from Maven. Selected ports are released before launch. Moving below the usual ephemeral range reduces collision exposure without reserving ports. Outer time limits and process cleanup matter even where individual waits are bounded.

## 5. Engineering quality

The code is readable in parts. The Calliope records copy collections, the parcel protects bytes on entry and access, and native exchanges separate routing, correlation and target invocation. Explicit target registration avoids dynamic loading. A 493-line endpoint remains below G §7.4’s exception threshold, but a reader must understand lifecycle, admission, trust, discovery, routing, exchanges, listener API and heartbeat to change one receive branch. Mechanical reformatting alone would leave that problem intact.

I counted 48 wildcard import statements across the reviewed Java sources, including 34 ordinary wildcards concentrated in the four new Bridge-side types and MeshBridgeConfiguration. Foundation and Moirai use selected static enum wildcards themselves (MSC 4, PP 4, Moirai 4–5). Treating all stars as equally contrary to precedent would be misleading. Broad copied imports, one-letter locals, nested ternaries, long boolean chains and repetitive hook comments make security and state transitions harder to inspect. The Python package initializer combines configuration, plant lifetime and endpoint implementation. Its public dictionaries and socket handles also serve as fixture access points.

### Disposition of the Solution Architect observations

| Observation | Assessment | Evidence and attribution |
|---|---|---|
| Dense formatting | Partially substantiated | J has consistent indentation and wrapping. BridgeResources 58–88, DomainRoutes 142–203 and participant 125–205 concentrate policy in terse control flow (2). NativeParcels 54–74 already nested choices (1). |
| Wildcards and abbreviated identifiers | Substantiated | MeshNodeEndpoint 5–6,147–160 (1 lineage), BridgeResources 4–20,58–88 and WebSocketGateway 4–22 (2). |
| Minimal semantic JavaDoc | Partially substantiated | Strong value and caller contracts coexist with weak internal lifecycle and concurrency documentation across both increments, §2. |
| Flat package | Substantiated | All 15 J types share one package, 11 from 1 plus four from 2. Package depth itself is discretionary. |
| Fixed Undertow threads, shutdown and binary limit | Substantiated | WebSocketGateway 61–69,180–182 (2). One I/O thread, three workers, 3,000 ms, 1,048,576 bytes. Wire ceiling already in 1. |
| Embedded Undertow | Substantiated | WebSocketGateway 59–98 (2). WildFly incompatibility is **not substantiated**. |
| Gateway runtime ownership | Substantiated | WebSocketGateway 29–98,147–289 (2). Independent server and session lifetime. |
| Synchronized transport operations | Substantiated | WebSocketGateway 205–239,269–288 (2). A deadlock is unproven. |
| CDI Singleton | Substantiated | MeshBridge 24–42 and BridgeResources 26–42 (2), Jakarta Inject singleton. |
| Reference equality | Substantiated | MeshBridge 59–65 (2). |
| Operational assignment without assessment | Substantiated for Bridge and controller | MeshBridge 73–77 (2), MeshNodeController 164–171 (1 lineage). Endpoint and repeater perform narrower checks. |
| Claimed admission quiescence | Substantiated as a documentation and enforcement gap | MeshBridge 79–83 (2). Publication stop later closes sockets. |
| BridgeResources coordinates lifecycle | Substantiated | BridgeResources 51–130 (2). |
| String domain, empty default, first caller determines policy | Each substantiated | MeshNodeController 65–78,93–125 and DomainRoutes 39–49. Multi-domain adaptation in 2, exact first appearance of individual lines unavailable. |
| Contextual Instance Topics excluded | Substantiated | MeshNodeController 186–198 (native lineage) and wire.py 22–29 (2) versus ComponentInstanceTopics 41–53. |

## 6. Architectural alignment and runtime ownership

| Runtime responsibility | Actual owner and boundary | Assessment against D |
|---|---|---|
| Root bootstrap, registration, reconciliation, policy and releases | PP 119–162,172–237,245–292 and MSC 271–324,362–407. MeshBridge inherits PP. | Common lifecycle lock, transition machine, callbacks and local registry retained. Real providers deferred. |
| Plant composition and sequencing | BridgeResources creates and initialises one controller and six each of repeaters, endpoints and gateways. MeshBridge calls concrete bind. PP selects PublicationManagement. | Correct counts, wrong coordinating owner. Publication participation is a legitimate Foundation service. Its use as sole Mesh lifecycle manager displaces D §§2,7.1. |
| Domain membership, ownership, eligibility, affinity and sampled health | MeshNodeController holds DomainRoutes per String. DomainRoutes maintains member, route, native claim, affinity and health maps under its monitor. | Cohesive controller-owned helper, no independent execution or topology registry. Mutable view exposed to endpoint and gateway couples policy and transport. |
| One channel per active endpoint | MeshNodeEndpoint extends MSC. NativeChannel owns one JChannel and listener callbacks per start. MeshTrust supplies JSSE and AUTH. | Sensible resource and trust helpers. Gateway mode diverts *all* accepted non-announcements before local target, response or challenge handling (446–484). Bridge transparency is preserved, local endpoint probe semantics need resolution. |
| One router per repeater | MeshRepeater extends MSC, owns one blocking TLS GossipRouter with diagnostics and JMX disabled. | Sound stock delegation. A successful bind establishes local listening only. |
| WSS identity, server, ingress, leases, forwarding, withdrawal | WebSocketGateway constructs a WSS Instance Topic, TLS context and Undertow server. Its Session owns socket and claim. Gateway and endpoint hold each other. | An independently startable transport service in practice. No independent assessment, scope or release contract. A WSS provenance Topic alone does not authorise a seventh MeshNodeEndpoint. |
| Explicit calls, targets, replies and instrumentation | MeshListener defines functional boundary. Listeners, Exchanges, MeshEvents, ParcelCodec and NativeParcels implement local mechanisms. | Helpers need no independent lifecycle. Functional owner remains responsible for Themis, payload meaning, retries and idempotence. No Task/InformationUnit routing or durable delivery feature identified. Opaque bytes cannot enforce caller payload classification. |
| Python lifecycle, credentials, sockets and dispatch | Participant loads plant TLS, creates six Endpoints. Each drives ordered WSS attempts, renewal, pending calls and bounded active jobs. wire.Parcel handles encoding. | Native asyncio is legitimate. No incoming HTTP service. Stable IDs and non-preemption demonstrated within one plant. Listener authority and termination need work. |
| Autonomous maintenance and reporting | Caller-driven native announce/heartbeat, WSS-triggered advertisements, local counters and System.Logger. Fixture ThreadManagement supplies no execution. | Moirai primary services, global wellbeing, provider metrics, Echo/Kleio and independent local diagnostics remain later integration work. |

**Normal shutdown trace.** MSC 367–378 invokes stop with finalStop set. PP 245–254 skips ordinary thread stop in this case but still calls publications.stop. BridgeResources 101–121 stops gateways, endpoints, routers and controller. Endpoint 167–186 closes the channel and repeater 106–119 stops the router. Only then does PP 264–279 iterate ShutdownStepEnum 9–28 through Moirai at 06 and publications at 07. Final withdrawal and shutdown hooks still run. A RELEASED line cannot establish when sockets closed. Ordinary stop/start preserves component identities, creates fresh transport resources and retains endpoint registrations. A whole Bridge plant stop/start was not demonstrated.

**Failure trace.** Publication release is registered before initialisation. A later start failure stops the start loop without immediate quiescence of earlier listeners. MSC marks FAILED and relies on shutdown for cleanup. During shutdown from FAILED, MSC 385–390 sets SHUTTING_DOWN while operational status remains FAILED. MeshBridge 85–89 calls setOperationalState(STOPPED), which MSC 183–195 expressly rejects in this combination. PP records GENERAL_PROCESSES, continues releases and propagates failure. This predicts the marker at bind-failure.txt 119 and is consistent with WELD-000019 at 127. The log lacks the nested destruction cause. Neither a leaked server nor the owner of the colliding port is established. Automatic rollback is not a Foundation requirement.

**Portability.** Weld SE with disabled discovery and explicit classes proves this fixture can instantiate the root and invoke inherited hooks. It does not test normal bean discovery, interface proxyability with final lifecycle methods, Bootable WildFly socket bindings, Elytron peer evidence, duplicate Undertow/XNIO/JGroups modules or managed shutdown. Embedded servers and stock internal workers can be legitimate implementation choices. Their resource ownership, effective versions and interaction with the selected image need executable demonstration. The survey’s WildFly 40 comparison uses a different JGroups version. No verified runtime incompatibility or compatibility finding follows.

## 7. Security and concurrency assessment

### Authentication and dispatch

| Decision | Evidence and judgement |
|---|---|
| AD-01 trusted Bridge | WebSocketGateway 71–85,205–239 obtains the TLS leaf at upgrade, matches plant Role and validates claims. DomainRoutes 142–203,224–245 checks native member, delegated Role and both crossing IDs. Enrichment 126–141 preserves identities, deadline and opaque bytes. No independent cryptographic proof downstream. |
| AD-02 one plant identity | MeshBridgeConfiguration 85–134 reuses plant material with listener-specific peers. Participant 44–57 shares a client context. Standalone Endpoint/Repeater settings accept independent identities. Consistent provisioning outside the Bridge is a composition obligation. Group admission material is separate. |
| AD-03 mutual TLS and cluster admission | MeshTrust 73–150,156–183, NativeChannel 39–68, MeshRepeater 83–91 and WebSocketGateway 65–81 require authenticated adjacent links. Python 130–137 checks hostname through its default TLS context and URI Role. Native outbound checks configured Role, without host pinning. AUTH with coordinator checks covers selected GMS exchanges. This topology has no direct TCP peer path. |
| AD-04 external provisioning | File references, local validation and no dynamic credential setter are appropriate. A snapshot freezes paths, not file contents. Stock group store loading on channel construction and local material reuse require stable mounts through plant lifetime and controlled replacement. Extended revocation and rotation remain unverified. |
| AD-05 certificate Role | MeshTrust 46–62,101–107,116–126 enforces one URI and configured Role, independent of locally generated Instance. Python compares raw text. Only simple URI examples exercised. See Q08. |
| Revised AD-06 | Current membership, plant assertion, pair matching, lease expiry, conflict and withdrawal are meaningful controls. WSS acknowledges local observation even for an ambiguous claim. Source and target checks still gate forwarding. Detection, generation ordering and owner withdrawal require stronger evidence. |

The accepted residual risk remains exactly the plausible false origin asserted by a compromised legitimately admitted member across router-mediated communication. It does not excuse detectable inconsistencies, unexplained authentication failures, incomplete reporting or weak local ownership. Preserve mTLS, authenticated admission, explicit trust, functional authorisation and independent audit. No new signing, token protocol or assumptions about acceptable loss are proposed.

### Recovery reconstruction

In [bridged.txt](Mechane-Mesh-Increment-02-evidence/bridged.txt) 51–59,88–96,233–241 the first named channels of b1, b2 and restarted b0 (104240) are respectively mhasus18-48901, -23907 and -695. EnumMap startup order (BridgeResources 29–31,95–98 and MeshBridgeConfiguration 16–28) points to **METRICS**. This is an inference from ordering in interleaved output, without a domain tag on AUTH.

At 22:23:32 local time, -695 exhausted ten joins and formed a singleton. Lines 258–265 show incompatible views, including an older view containing -43195. At 22:23:49 lines 312–319 show two X509Token BadPaddingException messages and two AuthHeader validation failures at -695 from -48901 and -23907. AUTH reports dropping and rejecting. The initial singleton predates these errors by 17 seconds. The transcript does not identify the GMS message types, prove one-to-one exception correspondence, establish successful subsequent merge or show an unauthorised admission. The negative WSS cases had finished at line 155. The intended native mismatched-token test is a separate run.

BridgeFixture 72–77 uses one group store and separate per-domain admission files created once by bridge_live.py 136–138. Different configured values alone do not establish the reason for a decryption exception. Stock 5.4.4.Final `org/jgroups/protocols/AUTH.java` 68–73,177–180 delegates to a local token. `auth/X509Token.java` 68,98–124 holds mutable verification state. Concurrent use is a diagnostic question. There is no thread trace demonstrating overlap or proof of a material mismatch. The two messages alone cannot establish cause. Lines 410–414 show the socket check followed by termination of all three Bridges. Recovery at 471 uses b0 **106159**. It does not demonstrate healing of 104240.

### Execution and lock boundaries

Java callers wait on independent futures. Exchanges 49–84 subtracts elapsed time, checks completion against a monotonic budget and removes pending entries in finally. Expiry uses UTC. Timeout leaves effects uncertain. A completed functional rejection can earn affinity. The endpoint submits through JGroups asynchronously with DONT_BLOCK. Stock `stack/Protocol.java` 329–338 and `util/AsyncExecutor.java` 66–86 support exceptional completion on rejection. Notification exposes a stage, while relay, advertisement and reply paths generally discard that stage. Submission counters cannot prove receipt.

JGroups dispatch invokes arbitrary listeners on its callback path. Listeners 93–129 releases the table monitor first and restores interruption after fan-out. Slow targets can occupy transport capacity. A nested synchronous call can contend for the same capacity. No observed deadlock or sustained saturation follows. Expiry is checked before the aggregate begins. Whether later targets count as new dispatches after an earlier slow callback needs an explicit interpretation consistent with invoking every registered target.

WSS callbacks decode, check routes and initiate sends directly. Session.accept holds its monitor across route checks, previous socket closure, endpoint announcement and relay. Announcement can reach MSC’s lifecycle lock and registry reporting. Session.withdraw holds its monitor while initiating relay. Closing a socket may trigger a close callback. Exact scheduling and blocking duration are unmeasured. DomainRoutes.attach takes the route monitor then controller monitor. Controller.clear releases its monitor before calling views, so that pair alone supplies no reverse lock cycle. Asynchronous send does not remove synchronous work or guarantee callback progress.

Python runs six independent logical loops on one event loop. A blocking callback can delay all renewals. The 128-job admission check limits active dispatch per endpoint, with no comparable explicit outbound pending limit. Cancellation is cooperative. The 10 and 3 second waits in participant 76–84,274–278 cannot force termination of uncooperative tasks. Timeout in the first wait can skip subsequent drain. A runner ending outside the caught exception set can leave start waiting without supervision. These are code-path risks, with no observed hung run attributed to them.

## 8. Classified findings register

Each entry gives the governing basis, source evidence, effect, corrective direction and dependencies. **Confirmed** means visible in source or recorded execution. **Risk** identifies a possible consequence without a reproduced failure. **Open** identifies unanswered evidence or design questions. Dependencies concern remediation. A dash means none.

### Q01 · CRITICAL · Controller displaced and communications closed early

**Confirmed, 2.** D §§2,7.1,8 and F2 §§9–10. MeshBridge 26–44,67–89, BridgeResources 51–130 and MeshNodeController 152–184 establish a parallel coordinator over the inherited lifecycle. The §6 trace through MSC 362–397 and PP 245–279 shows that earlier services cannot rely on communications through their final drains. No actual audit loss is established. Delegate the Mesh sequence through the controller, distinguish quiescence from physical release and verify ordinary restart separately from terminal stage 07. **Dependencies** —.

### Q02 · MAJOR · Concrete construction and selection bypass

**Confirmed, 1 pattern expanded in 2.** F1 §§2–4, F2 §§3,5–6. MeshBridge 24–44 and BridgeResources 26–88 use singleton scope and concrete injection, manually initialise children and answer all Concept/Name lookups from captured variables. Controller Role comes from USER_SPACE_RMI discovery. Endpoint 72–82, repeater 40–50 and controller 53–63 always omit Name. Role derivation and registry credentials still work through MSC 298–315. The binding cannot demonstrate rejection of wrong or ambiguous selection (ConfigurationServer 16–25). Use interface-restricted CDI exposure with explicit per-domain selection and one local authority. Prove six distinct child instances without changing final lifecycle methods. Optional Name absence alone is valid. **Dependencies** Q01.

### Q03 · MAJOR · Readiness and admission are conflated

**Confirmed, 1 and 2.** F1 §6, F2 §§9,11, D §§2,8.5. PP 216–237 still checks reconciliation and permission. MeshBridgeConfiguration 89–93 supplies no required Concepts. MeshBridge 73–83 and MeshNodeController 164–171 assign success without assessment. NativeChannel 65–68 and MeshNodeEndpoint 147–160,217–232 observe links, while MeshRepeater 80–97 observes router start. WebSocketGateway 84–97,158–168,205–239 can admit work before all listeners start and has no plant STOPPING gate. Local start, degraded remote reachability and permission to accept work can diverge. Define per-role readiness and an enforceable admission barrier including partial start, loss and stop. Preserve independent cold bootstrap. **Dependencies** Q01, Q02.

### Q04 · MAJOR · Failed-start shutdown conflicts with Foundation

**Confirmed path, 2.** F1 §§8–9 and PublicationManagement 6–37. MeshBridge 85–89 versus MSC 183–195,385–397 causes the secondary failure detailed in §6. BridgeResources 94–130 attempts later releases for RuntimeException only, whereas PP 264–306 also protects against Error and self-suppression. Gateway 91–98 clears the server reference before stop returns. Release may remain unconfirmed or lose its diagnostic context. Preserve FAILED, retain primary and secondary causes, track partial acquisitions and confirm all applicable releases. Capture a controlled bind failure through destruction. **Dependencies** Q01, Q03.

### Q05 · MAJOR · Domain selection can silently retain the wrong policy

**Confirmed semantics, 2.** D §§1–2,5 and G §7.2. MeshNodeController 65–78,84–125 accepts arbitrary keys including the empty default. First lookup fixes scoped policy or fallback. Clear empties views but retains domains. DomainRoutes 39–49 never replaces a scoped policy. BridgeResources 55–66 creates six enum-name views, while MeshNodeEndpoint 52–64 and public controller operations select the unrelated empty key. There is no public domain selector. A lookup can therefore see an empty view or disregard supplied policy. No observed cross-domain delivery. Bind one validated domain set before use, reject inconsistent rebinding and expose scoped operations without creating views on read. **Dependencies** Q02.

### Q06 · MAJOR · Replacement depends on object identity

**Confirmed, 2.** F1 §5, DR-3, MSC 241–268 and PP 130–139. MeshBridge 59–65 rejects even a semantically identical reconstructed snapshot while STOPPED. BridgeResources 45–89 caches initial settings. Endpoint 118–136 and MeshRepeater 55–69 instead check selected lifetime fields. Reconciliation cannot express benign replacement or coherent domain updates. Specify restart-only material, compare governed values including applicable versions, stage supported changes and retain the previous effective snapshot on failure. Do not enable credential hot reload. **Dependencies** Q05.

### Q07 · MAJOR · Contextual identities rejected

**Confirmed, native lineage and 2.** Identity refinement §3, ComponentInstanceTopics 24–53, D §§5,8.4. MeshNodeController 186–198 requires exactly one extra entry. DomainRoutes 51–58,142–152,168–172 reuses this for local and remote claims. Python wire.py 22–29 expects a direct suffix. A valid Role plus Site plus Instance already fails both tests. Ordinary default identities work. Centralise Java construction and validation in a reusable Calliope contract and mirror it through shared vectors for ordered optional Site, Node, Platform, Pod, malformed entries and canonical terminal UUIDs. Keep unrelated Topics unconstrained. **Dependencies** —.

### Q08 · MAJOR · Cross-language identity and authority comparisons diverge

**Confirmed rules, unmeasured deployment impact, 2 over 1.** G §7.2, AD-05/06. Topic 259–278 ignores versions, TopicEntry 130–141 includes them. Controller 190–197 compares prefix entries, MeshTrust 46–52 uses versionless ASCII URI rendering and participant 133–137 concatenates raw text. Python 113–118,212–228,247 and wire.py 27–71,105–118 use literal strings. A version-only change can create distinct Python listener keys for one Java Topic. A space in a Role requires URI escaping. Agree canonical identity, version-sensitive policy checks and URI conversion separately. D §8.4 also needs an explicit Concept binding beyond the fixture’s Role prefix (BridgeFixture 44–53 and participant 89–96,162–164). Verify common vectors. **Dependencies** Q07.

### Q09 · MAJOR · Gateway session changes span several unsynchronised decisions

**Confirmed structure, race and blocking risk, 2.** D §§7,8.4,11. WebSocketGateway 147–176,193–239,269–288 publishes the owner before assigning its claim. A competing callback can see that session as non-live and replace it before the first callback advertises. Session monitors differ. Conditional removal protects a successor, but cannot cancel an already initiated advertisement. Closing the previous socket and relaying under lock widen the window for re-entry or delay. No deadlock demonstrated. Establish an atomic per-owner transition and generation, perform I/O outside locks, revalidate results and test controlled concurrent replacement, close, stop and delayed callbacks. **Dependencies** Q03, Q05.

### Q10 · MAJOR · Observation and unique reachability diverge

**Confirmed, 2.** D §§8.4–8.5,11, revised AD-06. DomainRoutes 159–208 stores conflicting valid claims and reports CONFLICT. WebSocketGateway 116–124 confirms membership in the map even when unique fails. Participant 61–74,183–205 counts that acknowledgement toward readiness. Forwarding still checks via and nativeDestination. A connection can appear ready while traffic is excluded. Withdrawal checks the last parcel ID, a useful guard, but removal leaves no ordering history against later old advertisements. Resolution resumes on uniqueness without new heartbeat evidence (DomainRoutes 114–139,247–280). Separate observed, eligible and usable states. Adjudicate recovery criteria and test stale ordering, renewal and post-conflict health without relaxing exclusion. **Dependencies** Q03, Q09.

### Q11 · MAJOR · Callback retirement and dispatch capacity

**Risk, 1 and 2.** D §§4.1,7,11 and G §3. NativeChannel 28–34,79–103,126–130 and MeshNodeEndpoint 167–179,206–211,447–491 check generation on entry. A paused callback can pass this check before stop and resume after restart against shared routes or registrations. Listeners 105–129 runs arbitrary work inline. Java pending calls (Exchanges 40–84) and Python pending calls (participant 280–300) lack explicit capacity admission. Retired executor rejection is demonstrated, stale dispatch and exhaustion are not. Specify linearisation of admission, preserve admitted work uncertainty, bound outstanding work and test callbacks suspended after entry. Keep transport workers library-owned. **Dependencies** Q01, Q09.

### Q12 · MAJOR · Python listener capability lacks component ownership

**Confirmed, 2.** D §§3.2,7. Participant 91–118,247–260 accepts any callable, returns a removal closure and keeps a public mapping without a live component credential or withdrawal link. Close 76–84 leaves registrations intact. test_participant.py 56–75 proves stale handle behaviour only. Java Listeners 43–89,115–125 checks live registry credentials and lazily sweeps withdrawn owners. Neither check can retract already admitted work. Establish equivalent local Python owner-bound registration, revocation and withdrawal cleanup. Distinguish reconnect from owner termination. **Dependencies** —.

### Q13 · MAJOR · Operational policy embedded in transport code

**Confirmed, 1 and 2.** F1 §5, D §§2,4.1,11. NativeChannel 40–60 fixes reconnect, discovery and join choices. WebSocketGateway 61–69,165,180–182 fixes worker counts, shutdown, idle and size policy. BridgeResources 72–81 uses lease for all three endpoint windows despite MeshConfiguration 90–128. Participant 76–84,130–150,200,274–278 hard-codes timing and capacity. The same 1 MiB limit appears in NativeChannel 92, ParcelCodec 76,92 and wire.py 15,134–147. Adding provenance can push an accepted envelope over the next hop’s limit. Separate configurable budgets from protocol invariants, reserve enrichment overhead or reject clearly before submission and test boundary sizes. Preserve justified discovery defaults. **Dependencies** Q05, Q06.

### Q14 · MAJOR · Diagnostics lose actionable distinctions

**Confirmed, 1 and 2.** Revised AD-06, AX-14/15, G §6. MeshEvents 7–30 emits bare codes, DomainRoutes 68–100 counts view changes, NativeChannel 89–103 catches downstream failures as RECEIVE_FAILED, and WebSocketGateway 193–202 labels decode, identity and relay exceptions WSS_DENIED. Endpoint 91–96 and Gateway 227–239 do not observe send completion before counting relay. Participant 138–146 merges transport and policy failures. Operators cannot reliably identify domain, phase, owner or confirmed outcome. Add safe structured attribution and separate local attempt, rejection, asynchronous failure and unknown completion. Keep PHI, credentials, raw exceptions and arbitrary Topic text out. Provider delivery remains deferred. **Dependencies** Q05.

### Q15 · OBSERVATION · Unexpected authenticated recovery failures

**Observed events, cause open, 2 run using 1 stack.** AD-03–06, MeshTrust 156–183, NativeChannel 37–68, bridged.txt 233–265,312–331,410–471. The §7 reconstruction prevents a clean recovery assurance claim. Correlate safe domain, member, process generation, view, GMS phase, configuration revision and verification concurrency in bounded repeats. Compare isolated and simultaneous recovery using the same governed configuration. Require either demonstrated convergence or explicit degraded disposition per domain. No weaker authentication or silent retry. **Dependencies** Q14 for attribution.

### Q16 · MAJOR · Cohesion and semantic documentation

**Confirmed, both.** G §§4,7–8. The §2 ledger, MeshNodeEndpoint 84–104,413–492, BridgeResources 51–89, WebSocketGateway 25–98 and participant 41–320 show the combined responsibilities. Package access allows direct gateway replacement, relay and test lifecycle control. Misleading guarantees include NativeChannel 28 and MeshBridge 22,79. Separate public contracts, lifecycle, discovery and transport implementation along actual ownership lines. Keep genuinely private helpers local. Document preconditions, ownership, execution, negative outcomes and resource limits against the corrected behaviour. **Dependencies** Q01–Q05, Q09.

### Q17 · MINOR · Imports and naming impair review

**Confirmed, both, concentrated in 2.** G §8 and §5 census. BridgeResources 4–20,58–88, DomainRoutes 4–20,142–203 and MeshBridge 4–18 import broad namespaces and obscure meaning with short names. Use explicit imports, descriptive policy and resource names, braces and smaller predicates. Preserve narrowly justified static constants. **Dependencies** Q16 for final organisation.

### Q18 · MAJOR · Acceptance assertions leave material gaps

**Confirmed limits, both.** G §5, D §§2,8,11. BridgeFixture 106–175,187–211 checks reference identity, 14 registrations, an empty registry, a shutdown flag and no reported steps. It exercises manual composition and bypasses the controller for listener restart. It cannot validate assessed health, stage ordering or the correctness of reference equality. MeshTest 239–315 exercises default-domain convenience and a pending-free negative. bridge_live.py 175–184 may reread the prior Notification file after notify. Lines 253–261 accept generic connection failure, and 223–227 sample existing sockets without proving renewed eligibility or convergence. Add per-parcel observations, discriminating negative controls, component state and release traces, and independent domain assertions. Preserve valid earlier results. **Dependencies** Q01, Q03, Q10, Q15.

### Q19 · OBSERVATION · Discovery cost under contention

**Open impact, 2.** AX-10 and G §3. DomainRoutes 85–139,247–262 scans routes repeatedly, reparses plant bytes and checks uniqueness inside monitored operations. Resolution can do quadratic work across many candidates. Measure realistic route counts and renewal bursts before choosing indexes or cached validated identities. Preserve exclusion semantics. **Dependencies** Q10.

### Q20 · DEFERRED · Managed runtime and wider assurance

**Explicit D §§6–7,8.1,12 allocation.** MeshNodeEndpoint 213–245,420–444, MeshRepeater 78–98, MeshNodeController 152–184, BridgeFixture 146–176 and Moirai 34–59,80–104,113–148. No real primary services, autonomous supervision, configuration-domain macro heartbeat, global registry reporting, full metrics, persistent audit, provider lifecycle, production six-domain plant or WildFly verification established. Schedule only under later authority, with stage 06 termination and independent stage 07 release. These absences alone carry no current defect rating. **Dependencies** Q01–Q04, Q15.

## 9. Increment attribution

**Increment 1** introduced the reactor module, envelope, native settings, discovery, endpoint/controller/repeater, transport, trust, listeners and exchange mechanisms. Caller-driven maintenance and manually assembled single-domain fixtures were disclosed. The subsequent investigation added TransportProbe, ReceiveBarrier and TransportRejectionTest coverage. Preserve the qualified 685-test disposition and original JGRP000053 uncertainty.

**Increment 2** added the Bridge configuration, four Bridge-side Java types, Undertow, Python participant, BridgeFixture, BridgePeer, bridge_live.py and test_participant.py. It extended discovery configuration, controller, endpoint, Exchanges, MeshTrust and live.py. This moved manual composition into a production binding and introduced the six-domain policy and WSS lifecycle issues. A finding labelled native lineage concerns a capability already described in 1. The inventories do not date every individual predicate or import.

## 10. Recommended corrective strategy

Retain the Calliope value types and defensive copies, explicit CBOR binding, opaque payload handling, owner checks in Java, reply correlation, expiry model, stock router/channel and adjacent TLS controls. Preserve all evidence, especially the interrupted and failed runs, the retirement controls and the live negative cases. Retain Python’s stable per-domain endpoint identities and non-preemptive affinity algorithm.

Partially reimplement Bridge composition, admission and session transitions. Realign controller and transport boundaries. Correct identity, configuration and ownership contracts systematically across languages. Make local changes to diagnostics, imports, naming and budget handling. Retain the useful DomainRoutes predicates behind a narrower interface. Wholesale replacement would discard tested capabilities without resolving the ownership decisions.

## 11. Proposed corrective implementation sequence

Each step is a recommendation for separate authorisation.

1. Resolve the decisions in §12. Preserve this baseline and define observable failure and release criteria. Characterise recovery with safe attribution before changing transport settings.
2. Establish domain, configuration, identity and wire-size contract tests. Cover all optional contexts, versions, equivalent snapshots, incompatible updates and cross-domain selection.
3. Restore controller-led lifecycle through restricted interfaces. Verify readiness, partial start at every resource group, admission closure, restart, failure preservation and actual stage ordering.
4. Repair session ownership, stale-generation handling and Python registration. Use deterministic callback barriers, controlled expiry and explicit teardown observations. Verify no automatic functional replay.
5. Complete package, readability, semantic documentation and diagnostics work alongside each affected class. Repeat the retained unit, native, forced retirement and isolated Bridge scenarios with attributable assertions. Compare every remaining qualification with this register.
6. Return the corrected bounded increment for independent Solution Architect review. Leave production choreography, provider deployment and WildFly assurance under their separate Increment 3 boundary.

## 12. Outstanding investigations and qualifications

- **Solution Architect decisions.** Confirm how publication participation relates to mandatory Mesh infrastructure, how six CDI children are selected, which readiness observations allow degraded operation, whether Bridge endpoints must answer their own transport probes, and what evidence restores eligibility after conflict. Keep component registration authority with Kybernetes.
- **Recovery.** Explain the two authentication rejections with per-domain evidence. Verify view agreement, live announcements and bounded control exchanges on each domain, including the recovered preferred member. Separate connection continuity from cluster healing. Retain the accepted residual trust boundary.
- **Shutdown and concurrency.** Capture the actual destruction exception, resource ownership at failed bind, worker termination before process exit, local diagnostic availability, stale withdrawal ordering and cooperative cancellation. No reproduced deadlock, permanent leak or cause for the original pool warning is asserted.
- **Formal reconciliation.** Carry forward the existing 1.1.50 allocation and identity discrepancy, security principle standing, provider and managed-container obligations. No new architectural exception, release decision or broadening of the branch dispensation is inferred.

**Submitted for Solution Architect review. Increment 2 remains on hold pending disposition. Investigation ends here.**
