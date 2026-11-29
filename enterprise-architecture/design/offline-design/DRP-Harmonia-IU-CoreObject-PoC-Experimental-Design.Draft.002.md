<!-- Copyright (c) 2026 Mark Hunter. SPDX-License-Identifier: GPL-3.0-or-later -->

# InformationUnit-Based Core Object Management PoC — Experimental Design

**Revision** Draft.002  
**Standing** Experimental design for Solution Architect review  
**Branch** `experiment/IU-CoreObject-State-Management`  
**Baselines** Architecture 1.1.26 and software `0.1.0-SNAPSHOT`  
**Inspected source** `5e5fe636bc5fce4ebeb39edc4c2878d1e3c011b2`  
**Predecessor** [Experimental design Draft.001][prior]  
**Implementation plan** [BL-EXPERIMENT-IU-CoreObject-PoC Draft.002][plan]

## 1. Objective and questions

Measure the engineering cost of representing and managing Core Objects through Calliope, Mneme, Mnemosyne, PersistenceService and PostgreSQL. Use a standalone, disposable experiment. Establish how much of an activity's elapsed time comes from database operations, service boundaries, IU handling and waiting for required responses. Test how that cost changes with object size, mutation size, parallelism and replication.

The working hypothesis is that some IU representations can preserve the required semantics at manageable cost. A mapping can fail the experiment if it cannot express the required transition under the accepted contracts, if a tested shortcut changes the outcome or retained history, or if repeated measurements show no meaningful saving for the added references, calls and reconstruction. Report observations without inferring a production decision.

| Question | Evidence to produce |
| --- | --- |
| **Q1 — PostgreSQL read/write latency** | Separate exact/current reads, INSERT, guarded UPDATE, immutable history writes and COMMIT. Measure latency distributions, transaction throughput, client and database memory, I/O and WAL across object sizes, connection counts and local versus synchronous commit. |
| **Q2 — PersistenceService overhead** | Compare direct JDBC, the same operation through an in-process PersistenceService substitute, and through the same service in a separate process. Measure the incremental time, CPU, allocation and throughput cost of validation, coding, transport, dispatch and response handling with equivalent SQL work. |
| **Q3 — Mneme and Mnemosyne overhead** | Add the Mnemosyne and Mneme boundaries in sequence. Attribute construction, reconstruction, validation, metadata, cache, orchestration and outcome propagation using paired runs and bounded timing spans. |
| **Q4 — Core Object to IU complexity** | Measure actual IU count and persistence operations per object and transition, identity and reference handling, encoding/decoding, metadata and wire size, allocation, retained heap and stored bytes. Reconstruct the same typed state in all comparable arms. |
| **Q5 — Partial versus whole-object changes** | Hold complete object size fixed. Compare zero, one, small-subset and all eligible attribute changes across the representations in §4. Measure complete activity latency, sequential calls, bytes by link, storage/WAL, heap and reconstruction work. Document mapping and consistency limits separately. |
| **Q6 — Parallelism, concurrency and replication** | Sweep clients, Mneme, Mnemosyne, PersistenceService and PostgreSQL connections independently. Compare fixed-load latency and achieved throughput under independent keys, contended keys, different read/write mixes and cache profiles. Measure synchronous replication as a separate factor. |

## 2. Measurement boundaries and experimental topology

```mermaid
flowchart LR
    C["Caller clock<br/>submit to completed response<br/>A single operation · B complete activity · C partial activity"]
    M["Typed Core Object and IU mapping<br/>construction · codec · reconstruction"]
    N["Mneme<br/>access · cache · per-IU coordination"]
    Y["Mnemosyne<br/>validation · metadata · persistence orchestration"]
    S["PersistenceService<br/>request validation · dispatch · response"]
    P["PostgreSQL primary<br/>pool wait · statements · COMMIT"]
    R["Synchronous standby<br/>required WAL flush"]
    K["Infinispan<br/>LOCAL working context or Hot Rod Summary"]
    C <-->|Typed request and result| M
    M <-->|Call or measured transport| N
    N <-->|Call or measured transport| Y
    Y <-->|Call or measured transport| S
    S <-->|JDBC| P
    P <-->|Replicated profile only| R
    N <-->|Measured cache access| K
    D["Direct comparison driver"] <-->|Same JDBC path| P
```

Package the harness and substitutes in one standalone Java 21 artifact with independently runnable components. Start each measured boundary in-process. Then run the same boundary over a real, minimal request/response transport, initially on loopback and then on separately measured lab hosts where available. Change one boundary at a time for attribution. Also measure the end-to-end topology with all selected links remote. Record host placement, serialization, connections, payload and response bytes, and queueing. Label in-process, loopback and inter-host runs separately. Use actual network paths for distributed latency measurements.

| Add one boundary at a time | Matched probe |
| --- | --- |
| **Direct PostgreSQL** | Driver invokes the same JDBC, SQL, pool and transaction code used by the service. Run primitive reads, inserts and updates for Q1. For comparative activity runs, retain the same required history, operation identity and concurrency checks. |
| **PersistenceService** | Invoke a thin request/response façade in-process, then out-of-process with actual encode/decode and transport. Direct versus in-process measures the added service work. In-process versus remote shows the observed cost of the service placement and transport, including scheduling and serialization. |
| **Mnemosyne, then Mneme** | Add each layer separately, keeping the downstream configuration fixed. Use prebuilt equivalent IU requests until measuring the Core Object mapping. Measure in-process and real remote links separately where tested. |
| **Typed mapping** | Construct typed objects at the caller, map to the selected IU representation and reconstruct the full typed result. Compare with the equivalent operation using a prebuilt IU input. Report both input and response-side costs. |
| **Cache, instance count and replication** | Start with cache bypass and one instance per service. Add local or remote cache profiles, then vary one tier's instance count at a time. Repeat selected cells with synchronous replication. Re-measure the bypass baseline for each materially different topology. |

**Shared controls.** Use seeded workloads, equivalent data and relationship counts, the same required history and outcomes, the same PostgreSQL build, storage, durability and transaction scope for the layer comparisons, and matched driver, pool and instrumentation settings. Reuse the same backing operation across comparisons intended to isolate a layer. Where an IU mapping requires a different sequence of operations, measure that difference in the activity comparison and account for it explicitly. Keep thin per-layer boundaries responsible for their assigned work. Avoid a duplicate validation, extra query or extra call added solely for instrumentation. Run the record comparator with an efficient matching workspace and history design.

### 2.1 Reuse and minimum substitutes

| Responsibility | Reused software and measured subset |
| --- | --- |
| **Calliope** | Reuse the accepted immutable IU model, builders, Naming/TopicMask, metadata and relationship values, and its applicable tests. Add an experiment-only versioned codec outside Calliope. Use the same typed payload encoding where compatible and record encoded byte counts before and after transport framing. [Calliope model][calliope] · [BL-0005 acceptance][software] |
| **Mneme** | Provide limited governed access for the selected read and write operations, fixed eligible instance selection, relevant validation and per-IU coordination. Provide cache bypass, LOCAL materialised work and a remote Summary/reference profile using Infinispan Server/Hot Rod. Exercise hit, miss, cold materialisation and permitted version handling. |
| **Mnemosyne** | Provide the reader/writer subset needed for create, exact/current read and one actual governed revision, with metadata and coherent Content/reference/Summary handling. Coordinate and return the factual result from PersistenceService. Preserve the logical responsibilities in the measured slice with a fixed route. |
| **PersistenceService** | Provide the smallest request validation, serialization, JDBC transaction and acknowledgement adapter that makes the boundary observable. Use one PostgreSQL writer for each logical identity. Use prepared SQL, a matched connection pool and real PostgreSQL transactions. |
| **Operational checks** | Use small, matched deterministic access/validation fixtures and synthetic outcomes. Include any selected policy or evidence checks at the same point and frequency in matched arms. Record the work these fixtures represent and what costs remain unknown. Full Themis, Kleio, Ponos and Petasos execution lies outside the measured slice. |

Software HCRL 0.1.0/011 records the absent IU codec and Mneme/Mnemosyne persistence integration. The proposed services are experiment adapters with a compatible subset of behaviour to measure. Their method signatures, transport and deployment placement carry experimental standing. WildFly clustering contributes no assumed persistence or transition guarantee. [Software qualifications][software-limits] · [Mnemosyne responsibilities][mnemosyne] · [Accepted interactions][interactions] · [Cache design][caches]

AX-04/05/06 keep Harmonia's semantics, active state and durable authority separate from the machinery being timed. AX-07 governs the measured access and evidence boundaries. AX-14/15 preserve the distinction between versions, receipts and uncertain effects. AX-17 keeps any unestablished mapping visible for review. [Canonical Axioms][axioms]

### 2.2 Durability and proportional correctness

| PostgreSQL profile | Completion measured at the caller |
| --- | --- |
| **Local durable commit** | Configure local WAL flush with `fsync` and synchronous local commit enabled. Record **local commit receipt** on applicable successful technical responses. Report measurements at this durability level. |
| **Synchronous replication** | Require an eligible named standby and verify synchronous WAL flush, for example with the selected `synchronous_standby_names` and `synchronous_commit=on` configuration. Record verified commit response, observed sync state and replica placement. Record any replay/visibility configuration separately. Compare against the same workload and transaction shape at local durability. Identify a same-host or same-site run by its actual topology. |

Preserve the accepted requirement for multi-site durable completion before authoritative mutation Success. A local or single-site replicated response has experimental receipt semantics. A governed Success result also requires applicable enforcement, capture and operation evidence. Label obligations represented by substitutes in the reported result. When required durability is unavailable or a reply is lost, retain the factual distinction between known failure and indeterminate effect. Pair timings within the same response contract and durability profile. The standby is part of the durability path. Authoritative writes use the primary regardless of the number of read or durability replicas. [GovernedWriter][writer] · [IU durability qualification][caches]

Before interpreting a timed cell, check identical logical inputs and permitted outcomes, immutable history and exact version reads, coherent Content and Summary, referent reconstruction, stale-cache handling and a single accepted transition for competing writes from the same predecessor. Include a small absent-acknowledgement check that exercises authoritative read-back and prevents a false success or unsafe retry. Cache writes or a visible database row with unestablished durability supply insufficient evidence. A cache hit can serve only the request and currency guarantee it actually satisfies. These checks bound the benchmark's meaning. They do not require a full recovery test rig. [IU identity and metadata][iu] · [Explicit uncertainty][uncertainty] · [Accepted Activity Durable Recording][durable]

## 3. Caller-observed transaction and activity latency

Time each case from submission on the caller's monotonic clock to receipt and interpretation of the applicable complete response. Include the caller's necessary encode/decode and typed reconstitution. Capture p50, p95, p99, maximum observed latency, samples, outcome counts and achieved throughput. Record harness time from scheduled arrival separately to reveal admission and queue delay in open-loop tests. Record timeout counts and deadlines alongside completion histograms.

| Headline measurement | Operation and completion boundary |
| --- | --- |
| **A — Single persistence round trip** | Submit one governed read, create or revision through Mneme, Mnemosyne, PersistenceService and PostgreSQL. Capture each operation separately. For a revision control, use a supported change such as authorised coordinates with immutable prior revision and exact read-back tested separately. Time until the caller receives the result for the requested durability profile. Cache-bypass measurements exercise the entire path. Report cache hits and misses separately. |
| **B — Complete activity round trip** | Load the originating Pragma at its exact version and the current Pragmatosis in parallel where independent. Resolve required related references after their IDs are known. Validate and execute the proposed transition with the selected mapping. Reconstruct the complete current typed state and its required relationships, and wait for all effects required by the simulated activity response. Record the full path for an all-eligible-attributes change. Optional Parcel churn is a separately measured branch when it forms part of the fixed activity definition. |
| **C — Partial-state activity round trip** | Run the same activity with zero, one or a small subset of attributes changed. Keep inputs, starting state size, relationship requirements, operation mix and completion criteria fixed. Time every required write and current-state reconstruction step. Measure whether the result reduces caller latency and resource use. |

For B and C, keep the logical activity graph fixed and record the physical operation graph per mapping. Time the elapsed critical path including joins and waits actually required before the response. An operation that starts before the caller returns but completes later belongs to a separately reported background workload. Spare work in a parallel branch contributes resource cost even when its duration is hidden behind another branch.

Run two clearly labelled scopes. For **known-reference activities**, supply exact established input references. Write the supported new immutable values, use the resulting exact references and reconstruct the caller's result. This exercises real service, database and reconstitution costs while omitting the unresolved operation of publishing a globally current state. Measure the record comparator with equivalent inputs, retained history and response scope. For **authoritative-current activities**, include governed lookup, predecessor checking and publication wherever the mapping has an established contract. Use authoritative-current outcomes for claims about complete state transitions and report the known-reference timings separately.

### 3.1 Timing and attribution

- Emit a correlated trace per sampled operation or activity with a caller span, boundary send/response spans, per-process processing spans and JDBC spans. Record construction, mapping, serialization, metadata validation, cache lookup, orchestration, connection acquisition, SQL execution and commit/response wait. Keep counters for attempts, layer calls, SQL statements and sequential dependency depth.
- Measure elapsed intervals on each process's monotonic clock. For local spans, compute exclusive time by excluding the union of nested intervals on the same clock. For asynchronous work, use send/receive spans and dependency links to explain the critical path. Keep replica flush wait within the commit interval. Show observed process work and transport separately where measured. Treat a remote caller span's residual as combined transport, queuing and scheduling unless the trace can attribute it further.
- Report full-path quantiles directly. Never add layer percentiles or compare a sum of overlapping spans with the caller's elapsed time. Show paired differences between matching runs with trial variance and sample counts. Attribute changes using matched contrasts and representative traces. Report CPU service time and aggregate allocations separately from elapsed latency.
- Record the complete-path latency and incremental cost in milliseconds per activity, with absolute and relative comparisons across durability, mutation size and concurrency. The illustrative 25 ms and 500 ms questions carry no performance threshold.

## 4. Representative objects and partial-state cases

| Fixture | Core Object state and knobs |
| --- | --- |
| **Pragma** | Predominantly immutable occurrence ID, source, classification, exact governed input reference and opaque synthetic payload. Use create, encode, retrieve and reconstruct as immutable controls. Vary body size and reference count. |
| **Pragmatosis** | Stable undertaking ID, origin and receiver, stable descriptor/payload and mutable state, checkpoint and attempt values. Add fixed-width experimental attributes with configurable counts and a stable association set. Use as the main mutation and same-key contention case. |
| **PetasosParcel** | Short-lived by-value envelope with stable Parcel and correlation IDs, destination, purpose, reference collection and a small mutable delivery indicator if exercised. Test burst creation, lookup, eviction, cache expiry and reconstruction of the selected durable facts. Keep required history according to the fixture contract. Petasos retains the accepted transport/custody boundary. [PetasosParcel][parcel] |

Use a common corpus and mutation script. Start with 32 changeable fixed-width attributes per Pragmatosis. Hold full encoded payload size and reference count constant within each comparison by replacing values with equal-width alternatives. Vary complete object size independently using stable payload bytes. Sweep zero changed fields, one, four of 32, and all 32. Keep IDs and invariants stable. A zero-change request still exercises the defined validation and conditional check, with a durable record only when the common case requires it. Measure it separately from an unconditional SQL no-op. For a stable/frequent split, keep the grouping fixed. Count changed stable fields as an actual replacement of the stable representation, with its costs and consistency requirement.

| Representation | What to exercise |
| --- | --- |
| **Whole-object snapshot IU** | Encode the complete typed state for each changed snapshot. For a genuinely new representation, use a distinct IU identity and preserve applicable provenance. Report the cost of writing, reading and reconstructing this snapshot and any established current-selection path. A changed snapshot with a new IU UUID is distinct from a Managed Revision under an existing IU identity. |
| **Separate stable and frequently changing information** | Keep stable information in its own IU and represent the changing group as a separate IU. Where both groups change, account for both written representations and coherent assembly. Report the number of reads, calls, references and versions required to reconstruct the full object, including when the stable portion is cold. |
| **Immutable state-fact IUs** | Store changed values, operation identity, versioned input or predecessor references and enough history to reconstruct the typed result from a base and ordered facts. Measure fact count, dependency depth, the cost of locating and applying facts, and any separately measured reconstruction snapshot/checkpoint. Test an authorised publication or current-selection operation only if its semantics are established. |
| **Minimal transactional record** | Use a stable object key, an expected-version check and immutable retained history with the same references, correlation and required recovery information. Compare a full-row update and an update of selected fields where valid, plus the actual history write. Measure PostgreSQL's physical page/WAL costs for both. |

**Compatibility gate.** Preserve separate Core Object and IU identities, version semantics and the one governed representation. The accepted Calliope model has no replacement operation for an IU's governed representation. Use genuine supported IU revisions as the standalone revision control. A representation shape can be measured using known identity/revision reads while the authoritative-current selection mechanism remains unresolved. For a complete mutable path, require a governed basis for current selection, predecessor checking and coherent publication. Use existing relationship roles only for their established meaning. The Draft.001 activation relationship has candidate standing. Any mapping that needs changed relationship semantics, same-IU representation replacement or unestablished cross-IU atomicity is a finding for review. Report its measured encoding and known-reference costs separately. Leave its governed activity latency unresolved until an eligible contract exists. The harness's known IDs and oracle cannot serve as an authoritative production lookup or a second state store. [Calliope snapshots][calliope] · [Software representation][representation] · [IU refinement][iu] · [GovernedWriter][writer]

## 5. Benchmark matrix and reproducibility

| Dimension | Proposed starting cells and comparisons |
| --- | --- |
| Latency floor and client demand | One worker with cache bypass. Then 4, 16 and 64 concurrent clients. Use closed-loop trials to find single-user and saturation behaviour. Use an identical open-loop offered rate for fixed-load comparisons. |
| Tier capacity | Baseline `Mneme=1, Mnemosyne=1, PersistenceService=1`. Sweep each tier to 2 and 4 instances with the other tiers fixed. Use a fixed total PostgreSQL connection budget first, then a separate 1, 4, 16 and 32 connection sweep. Repeat useful combinations. Record CPU allocation and per-instance work. |
| Key contention and mix | Independent seeded keys and a hot identity receiving half of competing requests. Use 90/10 read/write and 20/80 read/write mixes. Sweep contention with equivalent logical predecessor and retry policies. Report conflict-adjusted throughput as well as attempted operations. |
| State and history | 10,000 and 100,000 logical objects, 1, 4 and 32 KiB full fixture payloads, 0, 1 and 4 references, and 1, 10 and 100 established state changes per object. Sweep mutation sizes from §4 at fixed full size. Use a bounded live set for the Parcel churn run. |
| Cache | Bypass, warmed LOCAL materialisation, warmed distributed Summary, forced misses and cold population. Separate lookup and resulting full read/reconstruction. Test a stale current candidate versus an exact older revision. Match capacity and cache role for comparative runs and record occupancy and evictions. |
| Commit and network | Compare local flush versus real synchronous replica flush with the same operation and load. First isolate SQL/commit, then cross with selected contention and partial-state cells. Test direct JDBC, in-process boundaries and measured service transport. Record replication latency as an elapsed dependency on the writer. |
| Sustained and burst | Calibrate a shared offered rate from pilot trials, then fix it for the comparison. Start with five minutes of warm-up and ten minutes steady measurement. Add a one-minute burst at twice the steady rate and measure drain. Repeat each selected cell at least three times, alternating variant order and retaining per-trial results. Lengthen the measurement window before confirmatory runs if stability requires it. |

Run a targeted matrix using one factor at a time plus the interactions likely to affect the architectural decision, particularly mutation size × history depth, concurrency × contention, transport × payload, and partial changes × synchronous replication. Compare scale using both throughput at matched load and latency at a fixed offered rate. Tier replication, cache hit rates and more connections may change bottlenecks and resource consumption. Record the offered rate and actual completions for each.

**R1.x context.** The accepted reference is 100,000 incoming operations in eight hours, completion by hour 24, with 100 concurrent practitioner and 10 OA&M users. The average of about 3.47 ingress operations per second is only a reference. Build synthetic load from an explicit fan-out, checkpoints, routing obligations, IU reads and revisions per activity. Report logical incoming activities and physical demand per layer. The benchmark characterises a bounded component path. Full-system workload and user-facing commitments require an integrated system. [NFR-063][ingest] · [NFR-066][completion] · [NFR-068][practitioners] · [NFR-069][oam]

### 5.1 Metrics and run controls

- **Java microbenchmarks.** Use Java 21 and JMH with pre-generated identical content. Measure construction, encapsulation, changes of the selected magnitude, encode/decode and typed reconstruction independently. Start with three forks and five 10-second warm-up and measurement iterations each. Record throughput, allocation bytes/op and serialized bytes for payload, metadata and full IU. Use JFR and bounded object graph or heap measurements for post-GC retained heap and cache footprint. Time the database and network only with the end-to-end harness.
- **End-to-end and infrastructure metrics.** Capture per-layer and caller latencies, transactions and activities per second, CPU by process, allocation, heap, GC count/time and pauses. Record bytes and request/response counts on each layer link, along with sequential round trips and parallel branches. Capture cache size, hits, misses, evictions and off-heap use where applicable. Capture database connection time, lock waits, transaction/rollback counts, disk I/O, relation/index/TOAST growth, WAL bytes and replica flush/replay lag. Keep exact error, conflict, timeout and retry counts. Report bytes per transition and per retained revision alongside growth over a sequence.
- **Repeatable configurations.** Pin the candidate source and artifact, scenario seed, schema, transaction and index shape, state size, publication and history rules, all versions and launch options. Record hardware, host and network placement, JVM/GC, cpu and memory limits, pool and connection settings, database maintenance/replication parameters, cache mode and serialization. Reset to equivalent data between arms, distinguish warm and cold runs, and retain raw histograms, run manifests, spans and counters. Compare material profiling overhead in separate runs.

## 6. Reporting and interpretation

Publish a row for each A, B or C case with the input size and changed fields, representation, durability receipt, placement, tier/client counts, cache condition, p50/p95/p99/max, achieved throughput, errors and sample count. Attach each matched incremental comparison to its two run IDs. Show CPU, heap, allocation, wire bytes, sequential calls, WAL, stored growth and current-state reconstruction cost alongside the latency table. Use selected dependency traces to explain the dominant waits and parallelism. Include a short inventory of IU identities, references, consistency obligations and any additional operational steps introduced by each mapping.

Keep measured, unresolved and contract-incompatible cases visible. Use timing claims only from cells with valid equivalent results. Identify which limits arise from the candidate representation or harness and which follow from accepted semantics. If a partial change saves wire or WAL bytes while the complete activity becomes slower, report both effects. Report performance per tested envelope and document any missing decision about acceptable latency or resource budget. The experiment informs a later architecture decision by the Solution Architect. [Architecture Governance][governance]

## 7. Capabilities removed or deferred from Draft.001

| Draft.001 capability | Draft.002 treatment and reason |
| --- | --- |
| Complete recoverable acceptance and workflow, durable execution claims, fenced takeover and effect-dispatch fixture | Remove the complete workflow fixture from the measured slice. Keep expected-version competition, accurate acknowledgement and a small lost-reply check because they affect the cost and interpretation of transitions. |
| Recovery discovery from an empty fleet, durable outstanding-work reconstruction and systematic crash barriers | Defer the recovery matrix. Keep exact record/relationship reconstruction, cold-cache loading and one bounded uncertainty check. These exercise the read and state paths under measurement. |
| Multi-site promotion, partition/site-loss exercises, recovery timing and disaster restoration | Defer because the primary replication question is commit and activity latency. Measure actual synchronous replication and label its envelope. Treat failover and DR proof as later qualifications. |
| Production-like access, audit, routing and recovery service substitutes | Reduce Draft.001's policy, audit and handoff fixtures to the checks required to interpret a measured operation. Defer production Themis, Kleio, Ponos, Petasos and full lifecycle/interaction coverage. |
| Fixed 24-hour synthetic qualification run and overall go/no-go assessment | Use accepted NFRs as context for calibrated sustained and burst trials. Report measured costs and unresolved contract questions. Full-system qualification and production selection belong to a separate review. |
| State-fact activation as the primary mutable mapping | Test whole, stable/frequent and immutable fact shapes alongside the record comparator. Exact-reference costs can be measured independently. Full activation timing depends on an established mapping for authority and relationships. |

[prior]: DRP-Harmonia-IU-CoreObject-PoC-Experimental-Design.Draft.001.md
[plan]: ../../../docs/backlog/BL-EXPERIMENT-IU-CoreObject-PoC.Draft.002.md
[calliope]: ../../../calliope/README.md#calliope-informationunit
[axioms]: ../../governance/architectural-axioms.md
[software]: ../register/software-0.1.0/hcrl-software-0.1.0-011.complete.md#dr-14
[software-limits]: ../register/software-0.1.0/hcrl-software-0.1.0-011.complete.md#qualifications
[representation]: DRP-Information-Unit-Framework.Draft.002.007.md#16-content-and-container
[iu]: ../register/1.1.25/hcrl-1.1.25-001.complete.md#dr-2
[mnemosyne]: ../register/1.1.23/hcrl-1.1.23-001.complete.md#dr-1
[interactions]: ../register/1.1.24/hcrl-1.1.24-001.complete.md#dr-1
[caches]: ../register/1.1.24/hcrl-1.1.24-001.complete.md#dr-3
[writer]: ../../continuum/application/application-service/105f6ebe61f74bc6b51938ba550bc1a7.md#architectural-content
[uncertainty]: ../../continuum/motivation/principle/ef8abbaec37e4890ad78b9f263e67906.md#architectural-content
[durable]: ../../continuum/motivation/principle/architectural-axiom/6ee491b8c08d41868c3a7652fb794756.md#architectural-content
[parcel]: ../../continuum/application/data-object/f0a88f05a0cb438cb42572ec07fb8513.md#architectural-content
[ingest]: ../../continuum/motivation/requirement/non-functional-requirement/75420022c1a7463e91ca48f229a78194.md#architectural-content
[completion]: ../../continuum/motivation/requirement/non-functional-requirement/d1380eec700a492b810354e0798c8146.md#architectural-content
[practitioners]: ../../continuum/motivation/requirement/non-functional-requirement/e77f2e780a974dde99815ff63158941c.md#architectural-content
[oam]: ../../continuum/motivation/requirement/non-functional-requirement/5220295ae5d144468066ae70683e0f19.md#architectural-content
[governance]: ../../governance/architecture-governance.md
