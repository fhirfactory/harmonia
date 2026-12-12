<!-- Copyright (c) 2026 Mark Hunter. SPDX-License-Identifier: GPL-3.0-or-later -->

# IU Core Object PoC — Stage 2D contention results

**Standing** Experimental evidence for Solution Architect review  
**Branch** `experiment/IU-CoreObject-State-Management`  
**Baselines** Architecture 1.1.26 and software `0.1.0-SNAPSHOT`  
**Scope** Concurrent conditional transitions on the Stage 2 comparator, following [Draft.002][design]

Across **2,700 measured waves**, 270,000 initial activities produced **575,528 physical requests**. PostgreSQL reached **100 sampled open transactions and 99 lock waiters** in the shared-predecessor JDBC and TCP cases. Each of the 900 conflict-only waves accepted one successor and rejected the other 99 attempts. The retry scenario accepted 72,107 of 90,000 intents, at a cost of **5.49 physical requests per accepted transition**, including reloads and work by intents that did not succeed. [Cell summaries][cells] · [Trace checks][trace-checks]

## Workload

The matrix pairs direct JDBC, in-process PersistenceService and loopback TCP PersistenceService with JDBC pools of 8, 32 and 100. Every route and pool uses the same Stage 2 adapter, conditional update, immutable history insert and explicit local transaction. Each of the 27 cells has five warm-up waves and 100 measured waves. One hundred Java platform workers share a reusable barrier. The coordinator prepares all 100 initial requests before release, waits for every logical result, then enforces a 500 ms post-completion gap before preparing the next wave. The seed is `20261128`. Each activity toggles one attribute of the same binary Pragmatosis fixture with a 4 KiB stable payload, 32 fixed-width attributes and four exact input reference values. [Wave engine][wave] · [Driver][driver] · [Manifest][manifest]

| Scenario | Initial operation | Completion policy |
| --- | --- | --- |
| A — Independent | 100 guarded writes on 100 distinct comparator heads | Each receipt terminates its activity. |
| B — Conflict | 100 guarded writes on one head at the same known predecessor | The first accepted write advances the head. Every other guard rejection terminates its activity. |
| C — Retry | The same 100-way shared-predecessor competition | Twenty lanes carry an intent bound to the original version. Eighty carry a toggle that can be reapplied when stable identity and provenance still match. |

In C, a confirmed conflict on a rebasable intent triggers a seeded 2–120 ms backoff, a fresh authoritative read and re-evaluation. A retry keeps the original operation UUID and uses the version returned by that read. Each activity can make at most eight guarded write attempts, including the initial attempt. Each retry adds one separate read transaction. Logical latency includes the delay, reload, reconstruction and subsequent guard attempts. Invalid or indeterminate outcomes stop the activity. The physical request count includes reloads. The write-attempt count includes initial writes and retry writes. [Intent model][intent] · [Wave engine][wave]

## Measurement boundaries

| Observable | Source and unit |
| --- | --- |
| Release, submit, and response | The client records a monotonic barrier release and per-attempt submission and completion. It records each complete logical activity and wave on the same clock. UTC alignment uses paired monotonic and wall readings. |
| Pool, SQL and COMMIT | The unchanged Stage 2 facade returns individual JDBC acquire, SELECT, UPDATE, INSERT and COMMIT spans. JFR separately records actual park intervals of at least 10 µs inside the JDBC pool's queue poll. That can include blocking on the queue's internal lock. |
| PostgreSQL arrival | Native statement-start logs record the PostgreSQL backend PID and wall-clock milliseconds for BEGIN, guarded UPDATE, history INSERT, refresh SELECT, COMMIT and ROLLBACK. Timestamp and statement counts are joined at wave granularity. The guarded-arrival span in C includes retry writes. |
| Database concurrency and waits | A separate connection samples `pg_stat_activity` during each wave with a 2 ms delay after each sample. It counts open transactions, active backends, lock or I/O waiters and active COMMIT statements. The sampled peaks can miss short events. A separate overlap calculation runs from logged BEGIN to dispatch of COMMIT or ROLLBACK. PostgreSQL logs acquired lock durations when waits cross its 5 ms logging threshold. |
| Transport and service scheduling | TCP clients time the framed request and response and record encode/decode spans. The TCP interval outside measured server processing and codecs includes wire, dispatch, scheduling and buffering. These measurements give the combined interval for those costs. |
| CPU, allocation, I/O and WAL | Per-thread deltas cover caller attempts, logical activities and observed service work. Wave-edge snapshots capture JVM metrics, WAL LSN and PostgreSQL database counters. The lab container's cgroup provides PostgreSQL CPU, memory and block I/O. A separate JVM series records TCP service process CPU, heap and GC. |

Latency distributions use nearest-rank percentiles on measured samples. Active wave throughput divides observed transactions by the summed wave durations. Accepted throughput over the measured span includes inter-wave delays. WAL per attempt divides the wave's WAL delta by guarded write attempts. WAL per successful operation divides it by accepted transitions. The native logging, pool instrumentation and observer are part of the measured configuration. [Evidence collector][collector] · [JFR pool observer][parks] · [Summarizer][summarizer]

## Contention and latency

All cells had a peak of 100 overlapping initial caller operations in at least one wave. The release-to-last-submit p99 ranged from 2.54 to 18.37 ms across cells. The TCP conflict cell at pool 100 logged a median **4 ms** spread between the first and last of its 100 guarded UPDATE arrivals. Its median sampled peak was 84 open transactions, with at least 90 observed in 31 waves and all 100 observed in six. The PostgreSQL peaks below come from separate sampled counters, so maxima in a row can occur in different samples. Pool parks count overlapping JFR park intervals. [Per-wave peaks and arrival spreads][waves] · [Indexed PostgreSQL events][postgres-events]

| Scenario | Path | Pool | Peak open transactions / active backends | Peak lock waiters / active COMMITs | Peak parked borrowers | Wave p50 / p95 / p99 / max (ms) |
| --- | --- | ---: | ---: | ---: | ---: | ---: |
| A | JDBC | 8 | 8 / 8 | 5 / 8 | 92 | 27.44 / 36.84 / 40.00 / 41.00 |
| A | In-process | 8 | 8 / 8 | 4 / 8 | 92 | 28.72 / 40.20 / 47.44 / 49.01 |
| A | TCP | 8 | 8 / 8 | 3 / 8 | 92 | 28.00 / 34.31 / 40.54 / 43.71 |
| A | JDBC | 32 | 32 / 32 | 11 / 32 | 68 | 15.20 / 18.46 / 19.45 / 20.29 |
| A | In-process | 32 | 32 / 32 | 18 / 32 | 68 | 15.26 / 17.73 / 27.30 / 27.41 |
| A | TCP | 32 | 32 / 32 | 22 / 32 | 68 | 16.48 / 21.07 / 23.98 / 26.26 |
| A | JDBC | 100 | 93 / 88 | 42 / 46 | 0 | 14.77 / 18.63 / 22.86 / 24.12 |
| A | In-process | 100 | 87 / 80 | 35 / 53 | 0 | 14.78 / 21.18 / 24.83 / 28.56 |
| A | TCP | 100 | 94 / 93 | 40 / 57 | 6 | 15.90 / 21.73 / 27.30 / 28.80 |
| B | JDBC | 8 | 8 / 8 | 7 / 1 | 92 | 10.55 / 13.50 / 16.16 / 20.73 |
| B | In-process | 8 | 8 / 8 | 7 / 1 | 92 | 10.25 / 13.78 / 24.27 / 25.02 |
| B | TCP | 8 | 8 / 8 | 7 / 1 | 92 | 11.46 / 14.73 / 18.98 / 24.37 |
| B | JDBC | 32 | 32 / 32 | 31 / 1 | 68 | 13.11 / 15.82 / 18.73 / 24.74 |
| B | In-process | 32 | 32 / 32 | 31 / 1 | 68 | 12.68 / 15.36 / 18.90 / 23.96 |
| B | TCP | 32 | 32 / 32 | 31 / 1 | 68 | 14.19 / 16.75 / 20.76 / 21.18 |
| B | JDBC | 100 | 100 / 100 | 99 / 1 | 0 | 22.76 / 34.33 / 35.52 / 61.27 |
| B | In-process | 100 | 99 / 99 | 96 / 1 | 0 | 25.37 / 32.09 / 35.16 / 41.16 |
| B | TCP | 100 | 100 / 100 | 99 / 1 | 0 | 26.17 / 32.91 / 33.76 / 36.79 |
| C | JDBC | 8 | 8 / 8 | 7 / 2 | 92 | 348.04 / 435.21 / 489.18 / 541.26 |
| C | In-process | 8 | 8 / 8 | 7 / 2 | 92 | 361.32 / 417.38 / 425.09 / 457.29 |
| C | TCP | 8 | 8 / 8 | 7 / 2 | 92 | 365.52 / 438.93 / 460.67 / 492.97 |
| C | JDBC | 32 | 32 / 32 | 31 / 2 | 68 | 370.18 / 447.07 / 465.00 / 476.25 |
| C | In-process | 32 | 32 / 32 | 31 / 2 | 68 | 364.87 / 424.22 / 439.15 / 475.63 |
| C | TCP | 32 | 32 / 32 | 31 / 3 | 68 | 366.91 / 437.01 / 453.51 / 478.67 |
| C | JDBC | 100 | 100 / 100 | 99 / 3 | 0 | 377.38 / 465.19 / 487.08 / 497.73 |
| C | In-process | 100 | 100 / 100 | 99 / 2 | 1 | 377.49 / 450.67 / 484.32 / 488.95 |
| C | TCP | 100 | 100 / 100 | 99 / 3 | 0 | 384.83 / 456.50 / 469.99 / 482.68 |

In A, all 90,000 guarded writes succeeded. Increasing the pool from 8 to 32 cut median wave time from **27–29 ms to 15–16 ms**. Pool 100 shortened the median by less than 0.6 ms for each path and raised p99 for JDBC and TCP. Independent waves sustained 3,243–6,519 transactions/s within active wave windows and 186–192 acceptances/s including the enforced gaps. Independent keys still shared table and index work. PostgreSQL logged 207 lock acquisitions above its threshold in A, all for relation extension. [Cell summaries][cells] · [Lock distributions][lock-latency]

## Conflict and retry costs

Each of the 900 B waves produced exactly one accepted successor and 99 rejected transitions. TCP rejected-write p99 rose from **13.69 ms at pool 8 to 27.87 ms at pool 100**. The p99 pool acquisition span fell from 13.02 ms to 2.09 µs while p99 conditional UPDATE increased from 5.93 ms to 27.58 ms. The median TCP interval outside measured server processing and codecs was 0.10–0.11 ms in these three conflict cells. At TCP pool 100, PostgreSQL logged 7,878 acquired waits, predominantly tuple locks, with a median of 9.98 ms and p99 of 21.24 ms. Lock-log percentiles cover waits reported by the database's 5 ms logging threshold. [Attempt and JDBC latency][attempt-latency] · [Lock distributions][lock-latency]

| TCP pool | B accepted WRITE p50 / p95 / p99 / max (ms) | B rejected WRITE p50 / p95 / p99 / max (ms) | Rejected pool p99 (µs) | Rejected UPDATE p99 (ms) |
| ---: | ---: | ---: | ---: | ---: |
| 8 | 4.15 / 5.11 / 8.68 / 9.04 | 6.97 / 10.20 / 13.69 / 22.44 | 13,023.45 | 5.93 |
| 32 | 4.58 / 5.81 / 9.44 / 10.52 | 6.79 / 12.56 / 14.68 / 20.07 | 11,348.21 | 14.21 |
| 100 | 4.06 / 6.36 / 8.51 / 8.95 | 12.44 / 24.49 / 27.87 / 33.19 | 2.09 | 27.58 |

C retained one initial acceptance per wave and accepted 71,207 further transitions after reloading. Of 90,000 initial intents, 17,863 ended at their original-predecessor constraint and 30 exhausted the retry bound. The 395,528 physical requests comprised 242,764 guarded writes and 152,764 reloads. There were 170,657 rejected guarded writes, or **2.37 conflicts per accepted transition** across C. Across the paired cells, there were 2.64–2.78 write attempts and 4.27–4.57 total requests per released intent. [Cell summaries][cells] · [Logical activity distributions][activity-latency]

| Path | Pool | Accepted | Predecessor-bound conflict | Retry limit | Physical requests | Requests per intent | Retry writes per accepted |
| --- | ---: | ---: | ---: | ---: | ---: | ---: | ---: |
| JDBC | 8 | 8,004 | 1,992 | 4 | 42,840 | 4.28 | 2.05 |
| In-process | 8 | 8,004 | 1,991 | 5 | 42,724 | 4.27 | 2.04 |
| TCP | 8 | 8,029 | 1,971 | 0 | 43,906 | 4.39 | 2.11 |
| JDBC | 32 | 8,010 | 1,988 | 2 | 43,504 | 4.35 | 2.09 |
| In-process | 32 | 8,006 | 1,991 | 3 | 43,286 | 4.33 | 2.08 |
| TCP | 32 | 8,025 | 1,972 | 3 | 44,242 | 4.42 | 2.13 |
| JDBC | 100 | 8,009 | 1,988 | 3 | 44,668 | 4.47 | 2.16 |
| In-process | 100 | 8,005 | 1,993 | 2 | 44,684 | 4.47 | 2.17 |
| TCP | 100 | 8,015 | 1,977 | 8 | 45,674 | 4.57 | 2.23 |

In TCP C at pool 100, accepted activities took **141.02 ms p50 and 384.72 ms p99** from release. Their median time in reconciliation was 1.16 ms and median backoff was 119.13 ms. Wave completion was 384.83 ms p50 and 469.99 ms p99. The policy's delay accounts for much of the logical completion time in this retry profile. [Attempt distributions][attempt-latency] · [Logical activity and wave distributions][activity-latency]

| TCP C, pool 100 | p50 / p95 / p99 / max (ms) |
| --- | ---: |
| Retry WRITE, submission to response | 1.47 / 2.50 / 11.15 / 26.98 |
| Reload, submission to response | 0.56 / 0.76 / 1.26 / 7.84 |
| All logical activities, release to terminal result | 113.02 / 308.71 / 374.51 / 482.68 |
| All logical activities, first submission to terminal result | 110.98 / 307.05 / 373.60 / 480.44 |
| Accepted logical activities, release to result | 141.02 / 320.18 / 384.72 / 482.68 |

## CPU, I/O and storage

| Scenario | WAL bytes per guarded write attempt, range | WAL bytes per accepted transition, range |
| --- | ---: | ---: |
| A | 10,279–10,388 | 10,279–10,388 |
| B | 109–183 | 10,908–18,256 |
| C | 3,021–3,168 | 10,341–10,608 |

The WAL delta covers the full instrumented wave on the isolated primary. In B, the cost per guarded write averages across one commit and 99 rollbacks, while the cost per acceptance attributes the wave's WAL to its single successful transition. The B ratio ranged from 10.9 to 18.3 kB per accepted transition. [Cell WAL totals][cells]

Across active wave intervals, PostgreSQL CPU averaged **2.86–6.54 logical cores in A**, **2.32–2.76 in B**, and **0.80–0.99 in C**, where the elapsed interval includes retry backoff. The client averaged 0.61–2.35 logical cores across A and B. Sampled PostgreSQL I/O waiters peaked at four in A and one in B and C. Per-cell wave-edge cgroup deltas recorded 0–16 KiB read and 1.8–280 MiB written, with buffer hits and database I/O timing in the raw counters. Cgroup I/O records activity during the snapshot interval, including background database work, and asynchronous counters can cross wave edges. [Resource totals][cells] · [Database settings][database]

Per-cell sampled heap peaks were 149–160 MiB in the client and 124–160 MiB in the TCP service JVM. The PostgreSQL container's sampled peak ranged from 303 to 959 MiB, including attributed page cache. In TCP C at pool 100, caller allocation averaged 18.8 kB per retry WRITE and 9.9 kB per reload. The corresponding service-facade and JDBC path figures were 7.8 and 5.8 kB. Service process heap and CPU samples, JVM GC logs, and per-attempt allocations for every route are retained alongside the matrix. [Resource totals][cells] · [Attempt distributions][attempt-latency] · [Sample service JVM series][service-jvm]

## Correctness and qualifications

Before each wave, the oracle reads the comparator heads directly and checks them against the previous verified result. After the wave, it replays each newly persisted history row in version order and checks its complete typed image, receipt, operation UUID and resulting head. In the shared-predecessor cases it also checks the count of initial acceptances. The oracle verifies that every retry uses the newer version from its successful reload and that no retry follows an uncertain receipt. Verification reads are outside the measured wave. [Oracle][oracle] · [Harness tests][tests-code]

All 27 cells passed the database oracle for all 2,835 waves, including 135 warm-up waves. The client traces and native BEGIN, UPDATE, SELECT, INSERT, COMMIT and ROLLBACK counts reconciled for every wave. Each of the 2,808 within-cell inter-wave gaps exceeded 500 ms, with a measured minimum of 502.88 ms from the last outcome to the next release. The measured attempt counts for failures, timeouts, missing results, indeterminate receipts and partial commits were all zero. JUnit passed 31 tests, including the two independent Stage 2D harness tests. The repository architecture selector completed with zero discovered tests. [Trace checks][trace-checks] · [Smoke trace checks][smoke-checks] · [JUnit results][tests] · [Architecture selector][architecture-tests]

The comparator's SQL version and local commit receipt establish authority within this disposable record experiment. The tested IU mappings from Stages 1 and 2 supply exact references. A governed authoritative-current update for those mappings remains unresolved, so the contention matrix uses the established typed comparator. The experiment exercises same-node transitions and local durability under AX-04 and AX-05. Uncertain outcomes stay explicit under AX-15, and the IU authority question remains open under AX-17. [Stage 2][stage2] · [Stage 2C][stage2c] · [Architectural axioms][axioms]

The benchmark uses one local PostgreSQL 16.15 primary in a disposable Docker volume, one service JVM in TCP cells, and local WAL flush with `fsync=on`, `synchronous_commit=on` and no standby. The PostgreSQL connection limit is 128. TCP cells use one persistent loopback socket per worker and a single pool in the server JVM. Setup and observers use separate connections. The AMD Ryzen 7 260 host had 16 logical CPUs. The Java 21 processes used an active processor count of eight, with G1 and heaps configured at 256–512 MiB. The matrix ran once. Logger cost and observer effect are present in all cells. The recorded timestamp precision, observer sampling cadence, host scheduling and group ordering qualify comparisons. [Database settings][database] · [Environment and artifact digests][manifest]

SHA-256 verification matched all 92 pre-existing experiment files. The initial cleanup check ran before Docker's asynchronous removal became visible, so the launcher returned exit 1 after all waves had finished. Docker's volume destruction event and an exact-ID check subsequently confirmed container and volume removal. The reproduction launcher now waits for that removal, and the follow-up smoke run verified both the workload traces and disposal. The original measured launcher is retained against its execution digest. [Prior artifact check][prior-check] · [Initial cleanup record][cleanup] · [Docker disposal verification][disposal] · [Follow-up trace checks][cleanup-rerun-checks] · [Follow-up cleanup][cleanup-rerun] · [Measured launcher][measured-runner]

## Reproduction and evidence

Run from `experiments/iu-core-object-poc/`. Build the pinned Calliope dependency with the existing Stage 1 launcher if the experiment-local Maven cache lacks it. Use the PostgreSQL image identity in the manifest. The Stage 2D runner creates a fresh disposable database, runs the tests and matrix, and removes its container, volume and service processes.

```bash
STAGE2_MAVEN_OFFLINE=1 bash lab/run-stage2d.sh results/stage2d-repeat measure 100 5 20261128
python3 -B lab/summarize-stage2d.py results/stage2d-repeat
```

The numeric arguments are measured waves per cell, warm-up waves and seed. Use `smoke 2 1 20261128` for the direct/pool-8 and TCP/pool-100 checks. The output directory must be new. [Runner][runner] · [Invocations][commands] · [Cleanup][cleanup]

| Evidence | Files |
| --- | --- |
| Matrix and latency quantiles | [Cell outcomes and resource totals][cells] · [Per-wave peaks and arrival spreads][waves] · [Attempt latency and JDBC spans][attempt-latency] · [Logical activity and wave latency][activity-latency] · [PostgreSQL lock-duration distributions][lock-latency] |
| Raw caller and pool | Route and pool directories contain `pool-parks.csv.gz` and JVM logs. Each scenario subdirectory contains `attempts.csv.gz`, `activities.csv.gz` and `waves.csv`. [Example raw attempts][raw-attempts] · [Example raw activities][raw-activities] · [Example raw pool parks][raw-parks] |
| Raw PostgreSQL | [Native PostgreSQL log][postgres-log] · [Indexed PostgreSQL events][postgres-events] · [Example sampled activity][raw-postgres] |
| Validation and preservation | [Trace checks][trace-checks] · [JUnit results][tests] · [Architecture selector][architecture-tests] · [Prior artifact check][prior-check] · [Git state][git-check] · [Analysis identity][analysis-identity] · [Evidence digests][digests] |

[stage2]: IU-CoreObject-PoC-Stage-2-Results.md
[stage2c]: IU-CoreObject-PoC-Stage-2C-Concurrency-Results.md
[design]: ../../enterprise-architecture/design/offline-design/DRP-Harmonia-IU-CoreObject-PoC-Experimental-Design.Draft.002.md
[axioms]: ../../enterprise-architecture/governance/architectural-axioms.md
[driver]: src/stage2/java/net/fhirfactory/harmonia/experiment/iu/Stage2DContention.java
[wave]: src/stage2/java/net/fhirfactory/harmonia/experiment/iu/Stage2DWave.java
[intent]: src/stage2/java/net/fhirfactory/harmonia/experiment/iu/Stage2DIntent.java
[oracle]: src/stage2/java/net/fhirfactory/harmonia/experiment/iu/Stage2DOracle.java
[collector]: src/stage2/java/net/fhirfactory/harmonia/experiment/iu/Stage2DEvidence.java
[parks]: src/stage2/java/net/fhirfactory/harmonia/experiment/iu/Stage2DParks.java
[tests-code]: src/stage2-test/java/net/fhirfactory/harmonia/experiment/iu/Stage2DWaveTest.java
[runner]: lab/run-stage2d.sh
[summarizer]: lab/summarize-stage2d.py
[manifest]: results/stage2d/manifest.txt
[commands]: results/stage2d/commands.txt
[cleanup]: results/stage2d/cleanup.txt
[disposal]: results/stage2d/disposal-verification.txt
[cleanup-rerun]: results/stage2d/cleanup-rerun.txt
[cleanup-rerun-checks]: results/stage2d/cleanup-rerun-checks.txt
[measured-runner]: results/stage2d/runner-measured.sh
[database]: results/stage2d/database.txt
[cells]: results/stage2d/cell-summary.csv
[waves]: results/stage2d/wave-summary.csv
[attempt-latency]: results/stage2d/attempt-latency.csv
[activity-latency]: results/stage2d/activity-latency.csv
[lock-latency]: results/stage2d/lock-latency.csv
[raw-attempts]: results/stage2d/tcp-p100/RETRY/attempts.csv.gz
[raw-activities]: results/stage2d/tcp-p100/RETRY/activities.csv.gz
[raw-parks]: results/stage2d/tcp-p100/pool-parks.csv.gz
[raw-postgres]: results/stage2d/tcp-p100/RETRY/postgres-activity.csv.gz
[service-jvm]: results/stage2d/tcp-p100/service-jvm.csv
[postgres-log]: results/stage2d/postgresql.log.gz
[postgres-events]: results/stage2d/postgres-events.csv.gz
[trace-checks]: results/stage2d/trace-checks.txt
[smoke-checks]: results/stage2d/smoke-checks.txt
[tests]: results/stage2d/build-tests.txt
[architecture-tests]: results/stage2d/archunit.txt
[prior-check]: results/stage2d/prior-artifacts-check.txt
[git-check]: results/stage2d/repository-check.txt
[analysis-identity]: results/stage2d/analysis-identity.txt
[digests]: results/stage2d/evidence.sha256
