<!-- Copyright (c) 2026 Mark Hunter. SPDX-License-Identifier: GPL-3.0-or-later -->

# Deltion Transaction-State Representation Comparison

**Standing** · Engineering investigation complete. The Solution Architect selected B2 and accepted the transaction-control design in §8 for BL-0006 implementation planning. R1/R2 qualification remains pending. Formal Continuum incorporation is a separate governance step.

**Basis** · Architecture 1.1.26, software `0.1.0-SNAPSHOT`, branch `feature/BL-0006-Calliope-Pragma`, Infinispan Server and Hot Rod `15.0.3.Final`. [Architecture 1.1.26][baseline]

## 1. Executive technical finding

**B2 is the selected design.** It uses a dedicated named transaction-control cache within the existing Infinispan Server infrastructure. Both split layouts reduced control traffic in the lab. Only B2 retained the `COMMITTING` record when the resource cache was cleared. Every registered transaction-managed Deltion has a UUID-keyed control record with explicit `AVAILABLE` when free. [Measurements](#4-empirical-tests-and-results) · [Accepted design](#8-accepted-transaction-control-design-and-r1r2-implementation) · [Standard Cache][standard]

The control entry records ownership in Mneme. A successful acquisition retrieves the authoritative representation through Mnemosyne. Ordinary getters may continue to return earlier coherent committed values. Loss of control history, including an unexpectedly missing record, closes admission until reconciliation establishes safety. [Ownership reassessment][ownership] · [Governed persistence interaction][interaction] · [AX-05/15][axioms]

## 2. Alternatives and evaluated configurations

| Option | Entry layout | Governing implication |
| --- | --- | --- |
| **A — Resource-associated** | A single UUID entry contains the committed payload and its control envelope. Phase changes leave the committed bytes untouched in meaning. | One conditional key mutation can update the envelope and retain the payload. Resource reload, eviction and publication must preserve or explicitly account for the ownership envelope. A resource miss cannot stand for a free slot. |
| **B1 — Split entries, shared cache** | Separate typed resource and control keys in the same named cache. Key kind and UUID establish logical association. | Control updates are independent of resource size. The cache's eviction, partition, bulk administration and access-policy configuration affect both key kinds. Per-entry lifespan overrides cannot isolate a cache-wide eviction or clear. Distinct keys can have different segment owners. |
| **B2 — Dedicated named control cache** | UUID-keyed control records in their own named cache. The resource cache keeps the committed representation separately. | Retention, authorised operations, readiness and incident response can differ by named cache. The two caches still share cluster, JVM, transport and resource failure domains. No dedicated physical cluster is required by this representation. |

All three used identical `DIST_SYNC` profiles in the experiment. That comparison isolates the layout for the chosen operations. The selected B2 design uses a protected control-cache profile and allows the resource cache to retain its own approved policy. The tests used explicit `AVAILABLE` for the like-for-like comparison and also exercised absence-based acquisition separately for both split layouts. The absence-based rounds remain experimental evidence. [15.0 memory settings][memory] · [15.0 partition handling][partition]

## 3. Verified Infinispan behaviour

- **Value transfer.** `ReplaceIfUnmodifiedOperation.executeOperation` serializes the key, expiration, expected metadata version and full replacement byte array. `getWithMetadata` returns the corresponding full value and metadata. A field change within an opaque value is a full value replacement on this path. `CacheRequestProcessor` obtains the entry, checks the metadata version and calls value-conditional `replaceAsync` or `removeAsync`. In core, `ReplaceCommand.writeTo` serializes the old and new values when the command is marshalled, and `NonTxDistributionInterceptor` handles owner routing and backup writes. These source paths establish whole-value work and no automatic field patch for the tested operations. The experiment counts Hot Rod stream bytes only. A different server-side method may avoid returning the entire value to the client, and its owner traffic would need separate verification. [15.0.3 Hot Rod client source][hotrod] · [15.0.3 Hot Rod server source][server-hotrod] · [15.0.3 core source][core]
- **Conditional coordination.** `putIfAbsent` supports one-key acquisition. With the default Hot Rod result handling a `null` can also reflect an omitted prior value, so verify the chosen response handling. The sparse tests requested `FORCE_RETURN_VALUE`. Versioned replacement and removal condition mutations on a read/version check and an expected value comparison. Use non-repeating record values across grants and phase changes so a stale action cannot match a recreated byte-identical state. A versioned replace by itself does not evaluate the deadline. A timeout leaves its effect uncertain until confirmed against the same grant/operation in a trusted view. [Hot Rod client source][hotrod] · [Hot Rod server source][server-hotrod] · [AX-15][axioms]
- **Scope of synchrony.** The clustered cache sends writes to configured owners and can restrict degraded access. Synchronous distribution does not establish linearizability for arbitrary distributed reads. The product documents a split-detection interval, owner loss and partition merge concerns. Neither replica health nor absence after transfer proves the whole history survived. Tests on independent Hot Rod clients can qualify particular conditional behaviour on a known topology. [15.0 read consistency][read-consistency] · [15.0 partition handling][partition] · [Cache integrity assessment][cache-integrity]
- **Retention and observability.** Lifespan and max idle can vary per entry, while eviction and lifecycle controls apply to the named cache. Health and events can reveal availability, topology or removal, but the engine cannot distinguish a legitimate release from a lost occupied record from absence alone. B2 permits a separately configured cache with no automatic expiry or eviction, a separate readiness check and a narrower set of writers. The protected lifecycle still needs Mneme to bound occupancy, handle administration and reject untrusted history. [15.0 memory settings][memory] · [15.0 permissions][rbac] · [Cache integrity assessment][cache-integrity]

## 4. Empirical tests and results

The measurements use two actual Infinispan Server processes and two independent Hot Rod client JVMs on one AMD Ryzen 7 260 Linux host with OpenJDK 21.0.13.1. The upstream `15.0.3.Final` server archive had SHA-256 `4d52cf16aa10bd719b17da622e481295e543f417fbe6803723e95c1438fd23a9`. The lab used loopback TCP and static discovery, opaque bytes via `IdentityMarshaller`, matching nontransactional `DIST_SYNC` named caches with two owners and `DENY_READ_WRITES`, initial state transfer and no persistence store, expiry, eviction or near cache. Servers used four active processors per JVM and a 384 MiB maximum heap. The clients used basic routing with one endpoint each and retries disabled. Two controlled TCP forwarders count protocol stream bytes at the client/server boundary. Those counts exclude TCP/IP headers, server-to-server traffic, setup and speculative payload sizes. The lab is isolated from Harmonia production code. [15.0.3.Final release][release]

Each performance block seeds a single UUID, warms up 180 transitions, then times 600 `getWithMetadata` and `replaceWithVersion` pairs. Each pair reads the preceding value, copies and changes its phase and sequence, then conditionally replaces it. The synthetic cycle uses `AVAILABLE`, `ACTIVE` and `COMMITTING` in order and substitutes an immediate test completion for real persistence. The three resource payloads are 1,024, 16,384 and 131,072 bytes. Control is a fixed 64-byte envelope. Order rotates across three measured blocks per cell. Setup, warmup and seed writes are excluded from counted traffic and timings. There is no PostgreSQL call, binding to Themis, lease-clock enforcement, serializer compatibility proof or site failure simulation in the benchmark.

### Control update measurements

Measured client traffic is rounded to bytes per read/replace pair. Latencies are medians of the per-block percentiles, in microseconds. The rate is the median completed pairs per second from each 600-pair block. The sample covers 16,200 measured pairs overall.

| Committed payload | Layout | Encoded updated value, B | Client → server / server → client, B per pair | p50 / p95 / p99, µs | Pairs/s |
| --- | --- | ---: | ---: | ---: | ---: |
| 1 KiB | A | 1,088 | 1,241 / 1,111 | 755 / 1,041 / 1,262 | 1,125 |
| 1 KiB | B1 | 64 | 216 / 86 | 637 / 934 / 1,478 | 1,190 |
| 1 KiB | B2 | 64 | 220 / 86 | 731 / 1,166 / 2,031 | 1,108 |
| 16 KiB | A | 16,448 | 16,604 / 16,474 | 827 / 1,283 / 43,181 | 514 |
| 16 KiB | B1 | 64 | 218 / 88 | 654 / 1,133 / 1,756 | 1,173 |
| 16 KiB | B2 | 64 | 222 / 88 | 605 / 779 / 881 | 1,429 |
| 128 KiB | A | 131,136 | 131,292 / 131,162 | 2,030 / 42,916 / 44,024 | 173 |
| 128 KiB | B1 | 64 | 218 / 88 | 638 / 922 / 1,119 | 1,236 |
| 128 KiB | B2 | 64 | 222 / 88 | 603 / 833 / 981 | 1,412 |

For the 128 KiB cells, median process CPU consumed across both servers in a 600-pair block was 4.05 s for A, 0.36 s for B1 and 0.32 s for B2, sampled from Linux process counters with 10 ms ticks. Combined server RSS after measured blocks ranged from approximately 622 to 685 MiB across the whole run. These are process observations shared by the JVMs and all caches. They neither measure per-entry residency or allocation nor isolate the source of the longer tail samples.

### Concurrency and failure observations

| Exercise | Observed result |
| --- | --- |
| Competing acquisition and conditional admission | For each layout, 24 two-client rounds expected the same `AVAILABLE` version. Each admitted exactly one `ACTIVE`. A fresh `ACTIVE → COMMITTING` replacement succeeded and the same predecessor was rejected in all 72 rounds across the three layouts. The committed resource was held constant. |
| Sparse acquisition | Each split layout had 16 two-client rounds against a fresh absent control key. Every round produced one confirmed winner with `FORCE_RETURN_VALUE` enabled. |
| Ordinary reads while control changes | A separate client issued 600 reads per layout while a writer ran 600 transitions. All 1,800 reads returned the intact committed bytes. The reads validated one stable payload and did not demand synchronous global visibility of new committed payloads. |
| Client JVM termination | With B2 in `COMMITTING`, the originating client process was killed. The other JVM saw the same phase and its new acquisition was rejected. This checks retained cache state after loss of a caller. |
| Server termination | One server process was killed in the same B2 case. The data caches on the remaining member reported `DEGRADED`. The surviving client's control lookup and acquisition both failed with `ISPN000306` because the required owner coverage was unavailable. This is fail-closed behaviour after observed degradation. Rejoin, the split-detection window and total domain recovery were outside this run. |

A follow-up run repeated 24 versioned races per layout at 16 KiB with barrier-aligned driver threads. It timed the replacement itself after building the candidate value. Each round still had one successful replacement. The same client won every versioned race in both runs. Client scheduling and primary-owner locality were uncontrolled, so these measurements provide neither a fairness guarantee nor a comparative estimate of saturated contested throughput.

| Layout | Median winning / losing CAS, µs | `COMMITTING` observed after clearing that layout's resource cache |
| --- | ---: | --- |
| A | 43,446 / 44,203 | No. It occupied the same entry. |
| B1 | 947 / 28,169 | No. The clear affected both key namespaces. |
| B2 | 935 / 38,905 | Yes. The other client observed the exact phase and sequence while the resource key was absent. |

Experimental sources and raw JSON are retained temporarily under `/tmp/harmonia-deltion-representation-1503/`. `baseline-sources/` corresponds to `run-1795949389868232448/results.json` (SHA-256 `f6d3891c15e5c8e4e437bf03736a7cf2a30859591d3f007a99a610e6698bffd4`). The top-level lab sources with the `--supplement` option correspond to `run-1795949527988413296/results.json` (SHA-256 `c384cf0de0f178b1386c448311fbee31fedf0c639e469b466c83f3243e9a47b7`). The lab establishes the observed Hot Rod paths on this topology. Multi-site durability, permission enforcement, safe partition/rejoin and atomic deadline admission remain to be verified.

## 5. Performance and network implications

For the measured Hot Rod read/replace path, A moves the old full value toward Mneme and the new full value toward the server on each successful transition. B1/B2 move the small envelope on both legs, independently of resource size. At 128 KiB, A used 262,454 Hot Rod stream bytes per pair and B2 used 310, a reduction of about 847× in this operation. At 1 KiB the timings provide little separation. The resource cache is still read when required and populated or refreshed on the ordinary resource path, which places the measured advantage in control traffic. A cache-side atomic transition can reduce network round trips for any layout. Its wire and owner cost remain unmeasured. [Hot Rod client source][hotrod] · [Core command source][core]

The layout choice changes the scope of data copied and retained, not the maximum concurrency of one UUID. A contended object still permits one active owner. B1 and B2 have the same basic single-key workload. Any difference on a particular host or cache-name length is a weaker basis for choosing between them than retention and isolation. Acquisition's authoritative read, synchronous durability and contention waits remain outside the measured loop. Those costs can dominate at production latencies. [Architecture 1.1.24 interaction][interaction] · [Ownership reassessment][ownership]

## 6. Correctness and failure-mode comparison

| Concern | A | B1 | B2 |
| --- | --- | --- | --- |
| **Exclusive acquisition** | Guard the same resource/control entry with an exact predecessor and grant identity. An absent resource is a load or recovery condition. | Evaluated conditional insertion and transition on the control key, associated by UUID and incarnation. | Conditionally replace the registered UUID's explicit `AVAILABLE` record with `ACTIVE`, under independent control-cache readiness and protections. |
| **Atomic admission** | Serialise owner, phase and deadline for the whole entry. The committed payload must retain its bytes during the control-only update. | Serialise owner, phase and deadline on the control key. Resource cache fills must not mutate it. | Same independent transition as B1 with a separately configured target. |
| **Ordinary resource reads** | Project only the complete committed payload. Control traffic rewrites the combined value and can change its native version. | Read versioned resource snapshots independently of control. Shared retention or bulk operations can still couple failures. | Read resource snapshots independently. Resource cache failure need not remove the control record, and control quarantine need not prevent authorised coherent resource reads. |
| **Missing, invalid or lost state** | Treat uncertainty about an occupied entry as a control fault. Resource restoration alone says nothing about the old grant. Keeping active controls requires safeguarding the composite entry. | Separate missing resource from missing control. A shared clear, eviction policy or administration error can affect both. Preserve control history or close the affected gate. | Apply the protected cache configuration, validate identity/phase and distinguish control-domain loss from resource loss. Contain the affected UUID/domain. A fresh empty cache does not clear a prior `COMMITTING` obligation. |
| **Release and next acquisition** | Conditionally close the exact resolved grant while retaining committed bytes. Re-establish authoritative currentness at the next successful acquisition. | Conditionally release only the resolved control record. The next acquisition gets current state from Mnemosyne under the new grant. | Conditionally return the exact resolved grant to `AVAILABLE`. The next acquisition retrieves authoritative current state through Mnemosyne. |

**Explicit `AVAILABLE`.** Mneme maintains a control record for every registered, transaction-managed Deltion, including idle objects. Acquisition requires a valid `AVAILABLE` record from a trusted control history. A missing record never grants ownership. Returning a resolved grant to `AVAILABLE` preserves the record through normal release. Explicit idle records help detect unexpected deletion for registered UUIDs. A surviving `AVAILABLE` value still requires a trustworthy history after restore. [Cache integrity trust model][cache-integrity] · [Accepted design](#8-accepted-transaction-control-design-and-r1r2-implementation)

**Association and recovery.** B1/B2 need no cross-entry atomic update for acquiring or releasing ownership. Resource access cannot grant ownership. Reserve the Deltion control key, read through governed Mnemosyne access for the same logical destination, and validate that the grant remains current before making the transaction usable. The working state stays private. Admission moves the control to `COMMITTING` before dispatch. Mnemosyne's atomic expected-revision transition and synchronous durability establish the accepted effect. Mneme uses that factual outcome to publish or invalidate locally as appropriate and to release the resolved grant. The next transaction establishes its own current starting state. A surviving control record protects the UUID even if its data entry is absent. An untrusted control history blocks progress even when the data cache is healthy. [GovernedWriter][writer] · [Ownership reassessment][ownership] · [AX-05/15][axioms]

## 7. Compatibility with Mneme infrastructure

B2 is a named operational cache in the approved Infinispan Server/Hot Rod architecture. It uses Mneme's existing access, registration and controlled cache lifecycle responsibilities. It needs no role-specific physical caches or Workflow Cache dependency. Reuse Themis and the existing Mneme–Mnemosyne persistence and outcome seam. An accepted `COMMITTING` operation must remain protected beyond the application deadline. Persist operation evidence through the established recovery boundary where the relevant acknowledgement requires it. Keep the holder registry in Mneme. Historical shared-grid write-behind cannot establish a Deltion durable acknowledgement. [Standard Cache][standard] · [1.1.23 DR-1][persistence] · [1.1.24 DR-1][interaction] · [1.1.24 DR-3][cache-hcrl] · [Accepted Activity Durable Recording][accepted-work] · [Themis][themis]

## 8. Accepted transaction-control design and R1/R2 implementation

### Architectural requirements

Mneme owns coordination and the lifecycle of the dedicated B2 cache in the existing Infinispan Server infrastructure. Each registered, transaction-managed Deltion has one explicit control record keyed by its UUID. `AVAILABLE` is an explicit phase. Absence or untrustworthy control state closes admission. Control records are protected from automatic expiry and eviction. Mnemosyne owns authoritative persistence and factual persistence outcomes. [Standard Cache][standard] · [1.1.23 DR-1][persistence]

1. Conditionally transition `AVAILABLE → ACTIVE` to acquire exclusive ownership.
2. While holding that grant, retrieve the current authoritative Deltion representation through Mnemosyne before returning a successful acquisition.
3. Execute business logic against private transactional state.
4. Validate the grant, `ACTIVE` phase and application deadline, and conditionally admit `ACTIVE → COMMITTING`.
5. Submit the accepted modification through the existing authoritative persistence path.
6. Resolve the factual persistence outcome. Durable `Success` requires the applicable synchronous durability confirmation.
7. Conditionally return the exact resolved grant to `AVAILABLE`.

Rollback and expiration of unsubmitted `ACTIVE` work conditionally return the matching grant to `AVAILABLE`. An accepted `COMMITTING` operation retains ownership until definitive resolution, including after the original application deadline. Reuse the existing Mneme–Mnemosyne persistence-operation recovery contract. A reload of the current committed Deltion alone cannot rule out an outstanding earlier operation. Loss of trustworthy history closes admission until reconciliation establishes that earlier work is resolved and safe admission is possible. A receipt and durable acceptance retain their existing meanings. [GovernedWriter][writer] · [Accepted Activity Durable Recording][accepted-work] · [Ownership reassessment][ownership]

Ordinary getters remain non-locking and may observe earlier coherent committed representations. Commit success requires authoritative durability. Propagation to all ordinary resource caches is independent of that success. Every successful new acquisition establishes current authoritative state through Mnemosyne. [1.1.24 DR-1][interaction] · [Standard Cache MC-04][standard]

### R1/R2 implementation boundary

Use native Infinispan conditional operations. Mneme's client-side implementation owns phase, grant and deadline orchestration. Custom Infinispan server extensions are outside the R1/R2 design. A native conditional replacement establishes the result of its record comparison. A client-side deadline precheck alone supplies no proof that the admission met the deadline when a request was delayed. Implementation qualification must demonstrate the accepted cutoff under that race and preserve the exact grant across repeated or uncertain results. Any inability to guarantee an agreed invariant requires explicit Solution Architect review before the affected path can be treated as conformant. [15.0.3 Hot Rod client source][hotrod] · [15.0.3 Hot Rod server conditions][server-hotrod]

## 9. Bounded R1/R2 implementation qualification

The experiments in §4 qualify only the observed primitives and layout comparison. The following are implementation tests for the selected design.

| Verification | Evidence required |
| --- | --- |
| **1. Conditional transitions across clients** | Compete for the same `AVAILABLE` record from independent Hot Rod clients. Verify one grant, exact predecessor/phase checks and rejection of stale transitions after release and reuse. |
| **2. Deadline and expiry races** | Delay a native operation across the deadline and race expiry with commit admission. Verify that an expired or unverified admission cannot dispatch and that an admitted `COMMITTING` record remains protected past the deadline. |
| **3. Client termination** | Terminate a holder during `ACTIVE` and during `COMMITTING`. Verify conditional release for expired unsubmitted work, and recovery of admitted work before release. |
| **4. Server failure and topology changes** | Exercise owner loss, state transfer and changed membership. Verify fail-closed admission wherever control continuity cannot be established. |
| **5. Missing control record** | Remove or make a registered UUID's control record unavailable in an isolated test. Verify that absence does not create a grant and that loss of history closes the affected path. |
| **6. Existing persistence-operation recovery** | Lose the reply and recover through the existing outcome contract. Retain `COMMITTING` until definitively resolved. Verify that reloading the committed representation is insufficient to clear a still-possible earlier effect. |
| **7. Safe UUID reuse** | Return the exact resolved grant to `AVAILABLE`, acquire again, and deliver a delayed request from the earlier grant. Verify that it cannot alter the new grant or dispatch another effect. |
| **8. Ordinary reads and new transaction initialisation** | Read while control changes and while publication lags. Verify coherent committed ordinary views and that a fresh grant starts from the current authoritative representation retrieved through Mnemosyne. |

[axioms]: ../../governance/architectural-axioms.md
[baseline]: ../register/1.1.26/hcrl-1.1.26-001.complete.md
[standard]: ../../continuum/application/application-function/cfe4e0dbe6894a14841452b731ab9cb8.md
[persistence]: ../register/1.1.23/hcrl-1.1.23-001.complete.md#dr-1
[interaction]: ../register/1.1.24/hcrl-1.1.24-001.complete.md#dr-1
[cache-hcrl]: ../register/1.1.24/hcrl-1.1.24-001.complete.md#dr-3
[writer]: ../../continuum/application/application-service/105f6ebe61f74bc6b51938ba550bc1a7.md
[themis]: ../../continuum/application/application-component/899d34ec491948b68aad09e507dea6d1.md
[accepted-work]: ../../continuum/motivation/principle/architectural-axiom/6ee491b8c08d41868c3a7652fb794756.md
[ownership]: DRP-Deltion-Distributed-Transaction-Ownership-Reassessment.Draft.001.md#3-transaction-lifecycle-and-temporal-envelope
[cache-integrity]: DRP-Mneme-Distributed-Cache-Integrity-and-Failure-Isolation.Draft.001.md#6-cache-integrity-and-trust-model
[release]: https://github.com/infinispan/infinispan/releases/tag/15.0.3.Final
[hotrod]: https://repo.maven.apache.org/maven2/org/infinispan/infinispan-client-hotrod/15.0.3.Final/infinispan-client-hotrod-15.0.3.Final-sources.jar
[server-hotrod]: https://repo.maven.apache.org/maven2/org/infinispan/infinispan-server-hotrod/15.0.3.Final/infinispan-server-hotrod-15.0.3.Final-sources.jar
[core]: https://repo.maven.apache.org/maven2/org/infinispan/infinispan-core/15.0.3.Final/
[memory]: https://infinispan.org/docs/15.0.x/titles/configuring/configuring.html#eviction-and-expiration_configuring-memory-usage
[read-consistency]: https://infinispan.org/docs/15.0.x/titles/configuring/configuring.html#read-consistency_clustered-caches
[partition]: https://infinispan.org/docs/15.0.x/titles/configuring/configuring.html#partition-handling-data-consistency_partition-handling
[rbac]: https://infinispan.org/docs/15.0.x/titles/server/server.html#user-permissions_rbac-remote
