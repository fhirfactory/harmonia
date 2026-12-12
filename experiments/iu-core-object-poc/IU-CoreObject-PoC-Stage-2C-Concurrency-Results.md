<!-- Copyright (c) 2026 Mark Hunter. SPDX-License-Identifier: GPL-3.0-or-later -->

# IU Core Object PoC — Stage 2C concurrency results

**Standing** Experimental evidence for Solution Architect review  
**Branch** `experiment/IU-CoreObject-State-Management`  
**Baselines** Architecture 1.1.26 and software `0.1.0-SNAPSHOT`  
**Scope** Concurrent read/write follow-up to Stage 2 of [BL-EXPERIMENT-IU-CoreObject-PoC Draft.002][backlog]

## Workload and deployment

The matrix crosses direct JDBC, in-process PersistenceService and a separate PersistenceService JVM over framed loopback TCP with whole-object, stable/state and state-fact IU representations in binary and XML. It reuses Stage 2's JDBC adapter, schema, pool, facade, TCP protocol and codecs. Each of the 18 cases starts with a fresh synthetic population of 100 Pragmatosis objects. One platform thread owns each logical object and its exact IU references. Starts are staggered by a seed-shuffled set of offsets from 0 to 495 ms in 5 ms increments. Each worker alternates READ and WRITE and waits at least 500 ms after each completed operation. The initial operation is a READ. Alternation and the delay carry across the phase boundary. [Stage 2][stage2] · [Endurance driver][driver] · [Worker][worker]

Each WRITE toggles one of the 32 fixed-width attributes, advances the fixture sequence and operation identity, and inserts one new immutable IU. The 4 KiB stable payload and four typed exact input references stay constant. Whole-object writes append a full snapshot. Stable/state writes append the new state IU and reuse the stable IU. State-fact writes append one fact and keep the base snapshot and preceding facts. Each READ fetches the worker's exact IU set and reconstructs the complete typed object. The worker compares stable content, operation identity, attributes, sequence and exact input reference values with its independently maintained typed value. It updates its reference set after a local commit receipt. [Representation implementation][mapping] · [Worker][worker]

The same seed (`20261128`), worker count, logical operations and topology settings apply to paired runs. Each case uses 8 seconds of warm-up and 60 seconds of measurement. Warm-up contributes initial history and has separate counters. New operation starts stop at the phase deadline. Operations already in flight drain and belong to the phase in which they started. Rates are successful operations assigned by start time, divided by the nominal phase duration. The schema is truncated and explicitly checkpointed before seeding each case. The 30-second automatic checkpoint interval deliberately exposes periodic PostgreSQL work in the lab. [Phase windows][windows] · [Progress][progress] · [Database settings][database]

Both Java processes ran OpenJDK 21.0.13.1, G1, 256 MiB initial and 512 MiB maximum heap, on logical CPUs 2–5 of an AMD Ryzen 7 260 host. PostgreSQL 16.15 ran on the same host in a disposable Docker container on a disk-backed volume. Each measured path had an eight-connection JDBC pool. The separate service JVM also remained available during local cases. The client pool handled setup and final verification in TCP cases. Observer connections were outside the measured pools. PostgreSQL was configured with `fsync=on`, `synchronous_commit=on`, `full_page_writes=on` and `wal_sync_method=fdatasync`. Standby names were empty. The exact Calliope source and artifact hashes, JDBC 42.7.3, container image digest, JVM flags, host details and build identity are retained. [Manifest][manifest] · [Invocations][commands] · [Database settings][database]

## Measurement boundaries

The caller latency runs from the start of an operation through encoding, persistence and receipt of the result, including full reconstruction and comparison on READ. The deliberate 500 ms delay is outside this interval. Pool acquisition includes queue access as well as any waiting. JDBC statement and explicit COMMIT spans are instrumented separately. The JDBC adapter interval in the summary subtracts the observed pool acquisition and facade validation from the Stage 2 service span. It includes database calls, Java transaction bookkeeping and pool return. The SQL-plus-COMMIT measure sums sequential, non-overlapping statement and commit intervals within each operation. Percentiles are computed directly over per-operation samples and thereby preserve the effect of any overlap at the caller boundary. [Raw operations][operations] · [Summary method][summarizer]

Document bytes are encoded IU envelope bytes. Network counts are the actual service TCP request and response frames, including the length prefix and protocol fields. TCP/IP overhead and JDBC protocol bytes are outside that counter. PostgreSQL WAL uses the change in the isolated server's WAL insert LSN. Logical storage counts encoded bytes stored in document rows. Physical relation growth includes table, index and TOAST page allocation. Workload CPU and allocation counters are per-thread, while heap and GC are JVM observations. For local paths the facade or adapter executes on the caller thread, so those allocations are already inside the caller counter. Separate TCP service allocation measures the facade and JDBC path. The TCP service JVM's process CPU includes protocol work. [Raw operations][operations] · [Phase counters][windows] · [Resource summaries][resources]

## Measured latency and throughput

The 18 cases completed **215,401 measured operations** at **199.20–199.63 successful ops/s** per case, close to the 200 ops/s ceiling imposed by the pacing. The rate was 99.90–99.97 READs/s and 99.25–99.67 WRITEs/s. The separate warm-up windows completed 28,749 operations. Six measurement operations drained after the cutoff, with a longest drain of 1.72 ms. Four warm-up operations drained, with a longest drain of 1.42 ms. [Latency and outcome summaries][latency] · [Phase windows][windows]

| Path | IU | Codec | READ p50 / p95 / p99 / max (ms) | WRITE p50 / p95 / p99 / max (ms) | Successful ops/s |
| --- | --- | --- | ---: | ---: | ---: |
| JDBC | Whole | XML | 0.929 / 1.407 / 1.791 / 7.116 | 2.083 / 3.313 / 5.006 / 13.533 | 199.37 |
| JDBC | Whole | Binary | 0.610 / 0.989 / 1.433 / 5.536 | 1.401 / 4.474 / 6.331 / 15.274 | 199.57 |
| In-process | Whole | Binary | 0.602 / 0.959 / 1.149 / 2.513 | 1.306 / 4.475 / 5.148 / 8.369 | 199.58 |
| In-process | Whole | XML | 0.795 / 1.209 / 1.505 / 11.865 | 1.690 / 3.751 / 5.093 / 8.562 | 199.48 |
| TCP | Whole | XML | 0.976 / 1.539 / 3.945 / 10.106 | 2.060 / 4.576 / 5.417 / 8.014 | 199.37 |
| TCP | Whole | Binary | 0.753 / 1.209 / 1.663 / 7.490 | 1.875 / 4.724 / 5.483 / 9.149 | 199.35 |
| JDBC | Stable/state | Binary | 0.656 / 1.045 / 1.270 / 6.060 | 1.274 / 4.399 / 4.984 / 7.982 | 199.50 |
| JDBC | Stable/state | XML | 0.827 / 1.270 / 1.762 / 5.984 | 1.663 / 3.749 / 4.560 / 5.590 | 199.50 |
| In-process | Stable/state | XML | 0.785 / 1.198 / 1.497 / 7.499 | 1.249 / 4.380 / 4.914 / 7.848 | 199.53 |
| In-process | Stable/state | Binary | 0.643 / 0.959 / 1.186 / 4.275 | 1.079 / 3.953 / 4.691 / 7.101 | 199.55 |
| TCP | Stable/state | Binary | 0.746 / 1.147 / 1.584 / 5.794 | 1.313 / 4.706 / 5.644 / 8.418 | 199.63 |
| TCP | Stable/state | XML | 0.883 / 1.400 / 2.825 / 9.933 | 1.360 / 4.945 / 13.529 / 23.241 | 199.47 |
| JDBC | State facts | XML | 1.607 / 4.597 / 8.282 / 13.140 | 1.229 / 3.521 / 4.586 / 15.878 | 199.32 |
| JDBC | State facts | Binary | 1.191 / 2.166 / 2.988 / 7.254 | 1.175 / 2.743 / 4.069 / 8.725 | 199.47 |
| In-process | State facts | Binary | 1.148 / 2.583 / 4.310 / 8.056 | 1.114 / 4.015 / 4.590 / 6.281 | 199.42 |
| In-process | State facts | XML | 1.549 / 3.450 / 5.431 / 8.695 | 1.140 / 2.409 / 3.988 / 6.199 | 199.32 |
| TCP | State facts | XML | 1.879 / 4.528 / 7.886 / 10.339 | 1.360 / 3.360 / 4.600 / 7.876 | 199.20 |
| TCP | State facts | Binary | 1.379 / 2.842 / 4.530 / 13.525 | 1.212 / 3.751 / 4.506 / 5.635 | 199.40 |

TCP p50 exceeded its matched in-process p50 by **0.10–0.33 ms for READ** and **0.10–0.57 ms for WRITE**. Those differences cover service placement, framing, scheduling and variation in the database timings. Median instrumented facade validation was 0.21–0.42 µs across the service paths. The direct-to-in-process differences changed sign across pairs, so this run gives a more specific estimate for validation than for the aggregate incremental cost of the local method call. [Per-operation spans][latency]

## Database, encoded size and transport

All measured operations used one request, one SQL statement and one explicit transaction. READ used a single batched SELECT of the supplied IU UUIDs. No timed read reached the existing batching limit of 256 references. The largest final fact reconstruction used 69 references. WRITE used one INSERT followed by COMMIT. The per-case median JDBC adapter interval was 0.568–1.122 ms for READ and 1.006–1.719 ms for WRITE. The explicit WRITE COMMIT medians were 0.705–1.062 ms, with p99 values of 3.554–4.725 ms. The READ COMMIT medians were 0.138–0.178 ms. These are caller-side JDBC intervals, including the driver and the database response. [Raw operations][operations] · [Per-operation spans][latency] · [Final reconstruction checks][verification]

| IU | Codec | Encoded IU B per WRITE | Mean TCP frame B per READ / WRITE | WAL B per WRITE across paths | Physical growth MiB across paths |
| --- | --- | ---: | ---: | ---: | ---: |
| Whole | Binary | 4,541 | 4,733 / 4,717 | 5,279–5,293 | 32.11–32.25 |
| Whole | XML | 7,114 | 7,306 / 7,290 | 8,030–8,045 | 47.73–47.93 |
| Stable/state | Binary | 233 | 4,829 / 409 | 518–519 | 1.88–1.95 |
| Stable/state | XML | 974 | 7,595 / 1,150 | 1,261–1,276 | 6.88–6.93 |
| State facts | Binary | 97 | 9,702 / 273 | 368–384 | 1.08–1.11 |
| State facts | XML | 389 | 23,153 / 565 | 659–676 | 2.83–2.84 |

Binary stable/state reduced WAL per WRITE by about **90%** relative to whole-object binary, while binary TCP READ p50 was 0.746 ms versus 0.753 ms for whole-object. State facts used the fewest bytes per WRITE. They fetched a median of 38 documents per TCP READ, compared with one for whole-object and two for stable/state. XML state facts averaged 23.2 kB of TCP frames per READ, about 2.4 times binary facts. The storage table divides each case's cluster WAL delta by confirmed WRITEs and reports the physical growth accumulated over that case's measured window. [Document and frame bytes][latency] · [Storage and WAL][resources]

## Worker concurrency and resource behaviour

Each of the 100 workers per case completed 119 or 120 measured operations. The minimum measured gap was 500.016 ms. Time-weighted mean concurrency was **0.22–0.39 caller operations in flight**, with bursts peaking at **16–43** across the cases. PostgreSQL's one-second samples observed up to eight active workload backends and zero lock waiters. Median pool acquisition was below 1 µs in every case. WRITE p99 acquisition ranged from 0.58 to 12.02 ms and was highest for TCP stable/state XML, which also recorded the longest WRITE at 23.24 ms. The pacing and the brief bursts make the observed throughput a measure of this workload. The eight-connection pool's unconstrained throughput remains unmeasured. [Per-worker counts][worker-counts] · [Resources][resources] · [Pool spans][latency]

Client process CPU was 2.45–16.53% of one logical CPU per measured window. For TCP cases, the service JVM used 3.95–7.95%. The PostgreSQL container averaged 6.83–11.89% of one logical CPU across the cases. Sampled peak heap use per case was 157–230 MiB for the client and 151–154 MiB for the service during TCP cases. PostgreSQL's sampled peak container memory was 220–272 MiB, including operating-system page cache attributed to the container. Caller operation allocations ranged from 4.6 to 85.6 MB/s, with the maximum in TCP XML facts. In the two TCP fact cases, caller READs allocated an average of 93 kB per operation for binary and 811 kB for XML. The remote facade and JDBC allocations ranged from 0.94 to 4.32 MB/s. JVM logs recorded 182 client pauses and 14 service pauses during measurement, with maxima of 13.20 ms and 5.42 ms. [Resource summaries][resources] · [Allocation by operation][latency] · [Client GC log][client-gc] · [Service GC log][service-gc]

TCP state-fact READ latency rose as the exact-reference set grew. The table compares the first and last five-second intervals. The complete series retains throughput, all four latency statistics, reference counts, resource samples, GC pauses and checkpoint starts. [Five-second timeline][timeline]

| Codec | Measured interval | Median exact references per READ | READ p50 (ms) | READ p99 (ms) |
| --- | --- | ---: | ---: | ---: |
| Binary | 0–5 s | 11 | 0.856 | 1.551 |
| Binary | 55–60 s | 66 | 1.981 | 4.344 |
| XML | 0–5 s | 11 | 1.227 | 2.866 |
| XML | 55–60 s | 66 | 2.889 | 8.644 |

The logs show 36 timed checkpoints across the 18 measured windows. In TCP XML facts, checkpoints started in the 20–25 s and 50–55 s intervals. Observed WAL advancement between samples in those intervals was 346 and 442 kB, compared with 233–243 kB in most adjacent intervals. Their READ p99 values were 3.15 and 8.81 ms. The binary fact case reached its highest five-second READ p99 of 11.49 ms in the 40–45 s interval, outside the bucket containing a checkpoint start. These observations locate periodic storage activity and latency excursions. They leave the contribution of each checkpoint or GC pause to individual requests unresolved. [Five-second timeline][timeline] · [PostgreSQL log][postgres-log]

## Correctness and review boundary

All **107,949 measured READs** returned the expected reconstructed value, and all **107,452 measured WRITEs** returned a local commit receipt. The recorded outcome counts for conflicts, missing results, failures, timeouts, indeterminate outcomes and partial local commits were zero, including warm-up. The trace checks verified 100 distinct seeded identities per case, alternation, delay, sequence and reference counts, and agreement between confirmed writes and growth in stored rows and bytes. All **1,800** final exact-state checks passed. The Maven build ran **29 JUnit tests**, with zero failures, errors or skips. The repository architecture selector completed with zero discovered tests. [Trace verification][trace-checks] · [JUnit results][tests] · [Architecture selector][arch-tests]

Whole-object and stable/state reads select the UUIDs supplied by the worker. Facts replay the caller's ordered history and check the typed occurrence, predecessor UUID and expected sequence in each fact. These are known-reference operations. The relationships retain their Stage 1 meanings. The measured transition is an append with a local commit receipt. Governed authoritative-current placement, multi-site durability and execution ownership remain open at this boundary. The earlier Stage 2 transactional record comparator and contention experiments remain separate evidence. This workload isolates independent identities and leaves same-object competition, replication and cross-host transport outside its scope. [Stage 1][stage1] · [Stage 2][stage2] · [Experimental design][design]

The experiment ran one matrix pass, with a fixed order across representations and alternating codec order within path pairs. JVMs, pool connections and the database server were reused. Initial JIT state, approach to the checkpoint schedule and host activity can therefore contribute to paired differences. The one-minute windows expose short-term drift and recurring checkpoints. They leave multihour behaviour and run-to-run variation unmeasured. [Execution order][progress] · [Five-second timeline][timeline]

The experiment keeps typed semantics in the Calliope-based fixtures, with PostgreSQL supplying storage and local transaction machinery (AX-04). Caller-held exact references and local receipts retain their qualified roles (AX-05). A worker suspends on an uncertain acknowledgement, keeps the receipt status and leaves the next reference unadvanced (AX-15). Any unestablished authoritative-current or multi-site semantics remain explicit (AX-17). Review scope is the isolated endurance harness and evidence under the assigned experimental backlog item. [Architectural axioms][axioms] · [Stage 2C trace checks][trace-checks]

SHA-256 verification matched all 58 pre-existing experiment files, including both earlier stages' reports, data and launch scripts. The Git HEAD, index and tracked working tree matched the originating state. The launcher exited successfully and verified removal of the disposable database container and volume. [Preservation check][prior-check] · [Git verification][git-check] · [Cleanup][cleanup]

## Reproduction and raw evidence

From `experiments/iu-core-object-poc/`, use the pinned Calliope build in the experiment-local Maven repository. Run the first line if that artifact is missing. Make the PostgreSQL image recorded in the manifest available to Docker. CPU affinity in the example reflects the measured host. The launcher requires a fresh output directory and removes its service process, container and anonymous data volume on exit.

```bash
bash lab/build-stage1.sh
STAGE2_MAVEN_OFFLINE=1 taskset -c 2-5 bash lab/run-stage2c.sh results/stage2c-repeat measure 8 60 20261128
python3 -B lab/summarize-stage2c.py results/stage2c-repeat
```

The ordered arguments are output directory, run mode, warm-up seconds, measurement seconds and seed. Omit `STAGE2_MAVEN_OFFLINE=1` if Maven needs to resolve dependencies. The `smoke` mode runs both TCP fact codecs at the same thread count. Run `sha256sum -c evidence.sha256` from the retained results directory to verify the recorded files. [Launcher][launcher] · [Manifest][manifest] · [Evidence digests][evidence-digests]

| Evidence | Files |
| --- | --- |
| Raw workload and correctness | [Per-operation traces][operations] · [Phase windows][windows] · [Final reconstruction checks][verification] · [Trace verification report][trace-checks] |
| Raw resource and time series | [Client and PostgreSQL observations][observations] · [Service JVM observations][service-observations] · [PostgreSQL container CPU and memory][postgres-process] · [Client GC log][client-gc] · [Service GC log][service-gc] · [PostgreSQL checkpoint log][postgres-log] |
| Computed views | [READ and WRITE latency and spans][latency] · [Per-worker counts and pacing][worker-counts] · [Per-window resources][resources] · [Five-second timeline][timeline] |
| Environment and validation | [Manifest][manifest] · [Commands][commands] · [Schema setup][schema] · [PostgreSQL settings][database] · [JUnit results][tests] · [Architecture selector][arch-tests] · [Prior experiment hashes][prior-hashes] · [Prior experiment hash check][prior-check] |

[backlog]: ../../enterprise-architecture/backlog/BL-EXPERIMENT-IU-CoreObject-PoC.Draft.002.md
[design]: ../../enterprise-architecture/design/offline-design/DRP-Harmonia-IU-CoreObject-PoC-Experimental-Design.Draft.002.md
[axioms]: ../../enterprise-architecture/governance/architectural-axioms.md
[stage1]: IU-CoreObject-PoC-Stage-1-Results.md
[stage2]: IU-CoreObject-PoC-Stage-2-Results.md
[driver]: src/stage2/java/net/fhirfactory/harmonia/experiment/iu/Stage2Endurance.java
[worker]: src/stage2/java/net/fhirfactory/harmonia/experiment/iu/Stage2EnduranceWorker.java
[mapping]: src/main/java/net/fhirfactory/harmonia/experiment/iu/IuRepresentations.java
[launcher]: lab/run-stage2c.sh
[summarizer]: lab/summarize-stage2c.py
[manifest]: results/stage2c/manifest.txt
[commands]: results/stage2c/commands.txt
[schema]: results/stage2c/schema.txt
[database]: results/stage2c/database.txt
[progress]: results/stage2c/progress.txt
[cleanup]: results/stage2c/cleanup.txt
[tests]: results/stage2c/build-tests.txt
[arch-tests]: results/stage2c/archunit.txt
[prior-hashes]: results/stage2c/prior-experiment.sha256
[prior-check]: results/stage2c/prior-experiment-check.txt
[git-check]: results/stage2c/repository-check.txt
[evidence-digests]: results/stage2c/evidence.sha256
[operations]: results/stage2c/operations.csv.gz
[windows]: results/stage2c/windows.csv
[verification]: results/stage2c/verification.csv
[trace-checks]: results/stage2c/trace-checks.txt
[observations]: results/stage2c/observations.csv
[service-observations]: results/stage2c/service-observations.csv
[postgres-process]: results/stage2c/postgresql-process.csv
[client-gc]: results/stage2c/client-gc.log
[service-gc]: results/stage2c/service-gc.log
[postgres-log]: results/stage2c/postgresql.log
[latency]: results/stage2c/latency.csv
[worker-counts]: results/stage2c/worker-counts.csv
[resources]: results/stage2c/resources.csv
[timeline]: results/stage2c/timeline-5s.csv
