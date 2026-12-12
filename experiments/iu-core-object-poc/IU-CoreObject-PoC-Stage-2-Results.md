<!-- Copyright (c) 2026 Mark Hunter. SPDX-License-Identifier: GPL-3.0-or-later -->

# IU Core Object PoC — Stage 2 results

**Standing** Experimental evidence for Solution Architect review  
**Branch** `experiment/IU-CoreObject-State-Management`  
**Baselines** Architecture 1.1.26 and software `0.1.0-SNAPSHOT`  
**Scope** Stage 2 of BL-EXPERIMENT-IU-CoreObject-PoC Draft.002  
**Source** [Backlog item][backlog] · [Experimental design][design] · [Stage 1 results][stage1]

## Implementation and reproduction

The `stage2` Maven profile adds a prepared-JDBC adapter and an experiment-only PersistenceService facade. The adapter serves direct JDBC calls, in-process facade calls and calls to the same facade in a separate JVM over framed TCP on loopback. Each worker reuses one connection to the service. The measured database path has eight pooled JDBC connections in each mode. The TCP protocol has a version tag, length prefix, bounded messages and explicit responses. A timeout after sending a write preserves an indeterminate outcome and supplies no automatic replay. [JDBC operations][jdbc] · [Facade][facade] · [TCP transport][tcp]

The schema keeps primitive rows, immutable documents, and comparator head and history rows separate. IU documents retain their Stage 1 UUIDs and exact known references. The conditional SQL comparator advances its lab version and inserts immutable history in one transaction. It carries no authority over current IU state. The mutation cells apply zero, one, four and 32 edits to the same typed shape with a 4 KiB stable payload. Before timing reconstruction, the harness compares the complete reconstructed value with the original fixture. [Schema][schema] · [Workload driver][driver]

PostgreSQL ran in one disposable Docker container using a disk-backed volume. The manifest pins the image digest, JDBC 42.7.3, Calliope source and artifact identities, JVM, operating system, CPU affinity and inputs. PostgreSQL 16.15 used `fsync=on`, `full_page_writes=on`, `synchronous_commit=on` and `wal_sync_method=fdatasync`. Standby names were empty. Successful benchmark writes report **local commit receipts**. The lab cleans up only its service process and container. [Database settings][database] · [Execution manifest][manifest] · [Cleanup output][cleanup]

From the experiment directory, build the pinned Calliope artifact if its experiment-local Maven cache is missing. Have the PostgreSQL 16 Alpine image available in the local Docker daemon. To reproduce on another machine, use the recorded image digest and adjust CPU affinity for that host.

```bash
bash lab/build-stage1.sh
taskset -c 2-5 bash lab/run-stage2.sh results/stage2-repeat
```

The runner accepts `STAGE2_PG_IMAGE` and an optional second argument `smoke`. Set `STAGE2_MAVEN_OFFLINE=1` once the profile's dependencies are cached. Use a fresh result directory on each run. The recorded run used the offline flag. Access to Docker and local TCP sockets is required. [Launch configuration][runner] · [Actual Java and Maven commands][commands]

### Measurement boundaries

- Caller elapsed time starts before the operation encodes its document or submits a prebuilt primitive request. It ends after the applicable receipt or reconstruction. Request and response frames on TCP include lab protocol bytes. JDBC protocol and physical network bytes were outside the measurement.
- Pool checkout, individual SQL statement execution and result materialisation, and explicit commit each have independent same-thread spans. A statement span includes the JDBC call and its database round trip. It supplies no server-only SQL execution time. The service span contains validation and JDBC phases. The per-request service residual includes dispatch, bookkeeping and other time around the measured phases. It carries no separate estimate of server scheduling.
- The TCP round-trip span includes server decoding, validation, dispatcher and database work, response encoding and transfer. Client wire encoding and decoding have separate spans. The caller distributions are measured directly. Differences between their medians describe paired cases and include scheduling and runtime variation.
- Fixed arrivals are offered at 1,200 operation slots/s. The harness retains arrival queue delay separately from elapsed time. Closed-loop capacity cells measure the highest observed throughput under a short bounded window. The reported p-values use nearest rank. A maximum is the largest observed sample. Throughput uses successful operations divided by the measured window, with conflicts and failed, timed-out or indeterminate effects recorded separately. [Raw correlated samples][samples] · [Case summary][summary] · [Summary tool][summarizer]

## Measurements

The retained run contains **387 database or boundary cases**, **349,483 caller attempts** and **96,000 codec-only samples**. It recorded **304,403 successful operations**, **45,080 expected-version conflicts**, **0 timeouts**, **0 indeterminate results** and **0 other unsuccessful outcomes**. [Full case summary][summary] · [Raw samples][samples]

### Database operations and the service boundary

Caller elapsed time in µs, one worker and 4 KiB stable payload. Each row uses the median of three per-trial percentiles and rates. Max is the largest sample across all three trials. The no-op has zero database statements or commits. Primitive values are pre-encoded.

| Operation | Path | p50 | p95 | p99 | Max | Success/s |
| --- | --- | --- | --- | --- | --- | --- |
| NOOP | Direct | 2.6 | 4.6 | 9.0 | 71.0 | 161,796 |
| NOOP | In-process | 3.0 | 5.7 | 10.8 | 65.7 | 148,589 |
| NOOP | TCP | 52.5 | 82.5 | 136.3 | 589.2 | 15,737 |
| SELECT | Direct | 317.9 | 417.5 | 512.0 | 1,355.6 | 2,952 |
| SELECT | In-process | 325.3 | 435.5 | 491.0 | 2,937.8 | 2,969 |
| SELECT | TCP | 456.5 | 588.8 | 823.4 | 3,269.2 | 2,112 |
| INSERT | Direct | 944.1 | 1,123.8 | 1,911.5 | 4,242.9 | 1,037 |
| INSERT | In-process | 920.5 | 1,105.0 | 1,197.4 | 2,212.2 | 1,057 |
| INSERT | TCP | 1,080.4 | 1,288.4 | 1,467.8 | 2,258.3 | 903 |
| UPDATE | Direct | 1,056.5 | 1,263.4 | 1,511.4 | 11,155.6 | 920 |
| UPDATE | In-process | 1,048.6 | 1,261.1 | 1,450.4 | 11,046.5 | 904 |
| UPDATE | TCP | 1,178.2 | 1,416.4 | 1,743.4 | 5,112.0 | 811 |
| WRITE_READ | Direct | 1,245.1 | 1,491.7 | 1,753.6 | 4,061.3 | 779 |
| WRITE_READ | In-process | 1,289.1 | 1,524.6 | 1,887.7 | 6,198.1 | 758 |
| WRITE_READ | TCP | 1,414.6 | 1,676.9 | 1,926.5 | 5,497.5 | 683 |

The following internal spans describe the two-statement UPDATE plus read-back transaction. CPU and allocation are per-attempt means aggregated per trial, shown as the median trial mean. Server spans and caller spans can overlap.

| Path | Pool µs | UPDATE µs | SELECT µs | COMMIT µs | Validation µs | Other service µs | TCP span µs | Request encode µs | Server decode µs | Server encode µs | Response decode µs | Caller CPU µs | Caller alloc B |
| --- | --- | --- | --- | --- | --- | --- | --- | --- | --- | --- | --- | --- | --- |
| Direct | 0.6 | 400.5 | 200.0 | 648.7 | 0.0 | 1.7 | 0.0 | 0.0 | 0.0 | 0.0 | 0.0 | 148.2 | 11,144 |
| In-process | 0.6 | 411.3 | 203.9 | 658.0 | 0.9 | 1.7 | 0.0 | 0.0 | 0.0 | 0.0 | 0.0 | 159.8 | 11,176 |
| TCP | 0.7 | 422.4 | 211.0 | 657.1 | 1.0 | 2.1 | 1,397.2 | 13.0 | 8.1 | 20.5 | 10.6 | 79.1 | 28,056 |

The no-op median rose from 2.6 µs direct to 3.0 µs through the in-process facade and 52.5 µs over TCP. For SELECT, the corresponding caller medians were 318, 325 and 457 µs. In-process differences on database operations were small relative to variation between trials. For UPDATE plus read-back through TCP, the explicit commit span had a 657 µs median inside a 1.415 ms caller median. The server's facade and JDBC work averaged about 148 µs of thread CPU and 10.6 KiB of allocation per attempt, separate from the client wire work and the server codec spans. The service residual includes dispatch and transaction bookkeeping. TCP scheduling and transfer costs remain combined in the observed round trip. [Case summary][summary]

### XML and binary profiles

Codec-only medians for the first one-edit output. Allocation is per operation. Rows encode the same typed values or IU. Binary envelope encoding starts with materialised inline Content, and the XML IU profile includes the Stage 1 compatibility bridge. [Raw codec samples][codecs]

| Representation | Codec | Encoded B | Encode p50 µs | Encode alloc B | Decode p50 µs | Decode alloc B |
| --- | --- | --- | --- | --- | --- | --- |
| Typed | BINARY | 4430 | 2.4 | 22,152 | 1.6 | 9,424 |
| Typed | XML | 6685 | 14.5 | 92,896 | 18.4 | 47,080 |
| Whole IU | BINARY | 4541 | 2.1 | 16,584 | 2.2 | 12,816 |
| Whole IU | XML | 7113 | 19.1 | 113,960 | 24.2 | 79,984 |
| Stable/state | BINARY | 233 | 1.2 | 5,288 | 0.5 | 1,560 |
| Stable/state | XML | 973 | 9.2 | 48,728 | 13.5 | 26,672 |
| State facts | BINARY | 97 | 1.3 | 5,888 | 0.1 | 440 |
| State facts | XML | 388 | 5.4 | 40,800 | 6.2 | 16,672 |

TCP one-edit append, including document encoding, the facade, PostgreSQL and local commit receipt. Physical growth and WAL are each divided by the 80 measured successful appends. Frame includes the request and response.

| Representation | Codec | p50 µs | p95 µs | p99 µs | Max µs | Document B | TCP frame B | Relation growth B/op | WAL B/op |
| --- | --- | --- | --- | --- | --- | --- | --- | --- | --- |
| Typed | BINARY | 1,068.7 | 1,302.4 | 2,133.7 | 2,133.7 | 4,430 | 4,606 | 4,915 | 5,055 |
| Typed | XML | 1,355.0 | 1,950.4 | 5,152.1 | 5,152.1 | 6,686 | 6,862 | 8,397 | 7,456 |
| Whole IU | BINARY | 1,088.1 | 1,415.6 | 2,314.6 | 2,314.6 | 4,541 | 4,717 | 4,915 | 5,159 |
| Whole IU | XML | 1,248.2 | 1,552.4 | 2,332.3 | 2,332.3 | 7,114 | 7,290 | 8,397 | 7,890 |
| Stable/state | BINARY | 876.8 | 1,035.2 | 1,876.3 | 1,876.3 | 233 | 409 | 1,126 | 772 |
| Stable/state | XML | 989.3 | 1,357.8 | 5,975.2 | 5,975.2 | 974 | 1,150 | 1,024 | 1,172 |
| State facts | BINARY | 855.8 | 1,054.2 | 2,028.3 | 2,028.3 | 97 | 273 | 1,126 | 289 |
| State facts | XML | 814.3 | 953.9 | 1,945.0 | 1,945.0 | 389 | 565 | 205 | 578 |

Whole-IU XML encoding and decoding took about 9× and 11× the binary codec medians. The measured one-edit whole XML document was 1.57× the binary size, and the TCP write median was 1.25 ms versus 1.09 ms. The XML fact had a lower write median in its single matrix cell despite allocating more and emitting about four times the document bytes. Treat that write-latency ordering as inconclusive. The whole XML relation growth includes PostgreSQL page and index allocation, and row widths are compared using the encoded document sizes. [Raw codec samples][codecs] · [Storage and WAL observations][cases]

### Partial-state persistence

Binary append means creating a new immutable known-reference value. All nonzero edits require one prepared INSERT and one local commit. The zero-edit case makes one no-op call and writes zero bytes. Binary reconstruction after the append run uses one batch SELECT. It includes full decode and replay from supplied references.

| Edits | Representation | New doc B | Direct p50 µs | Facade p50 µs | TCP p50 µs | TCP commit p50 µs | New rows | TCP case WAL B | Read doc B | TCP restore p50 µs |
| --- | --- | --- | --- | --- | --- | --- | --- | --- | --- | --- |
| 0 | Typed | 0 | 3.1 | 3.2 | 47.4 | 0.0 | 0 | 0 | 4,430 | 624.2 |
| 0 | Whole IU | 0 | 2.9 | 2.3 | 43.6 | 0.0 | 0 | 0 | 4,524 | 547.0 |
| 0 | Stable/state | 0 | 2.6 | 3.7 | 42.1 | 0.0 | 0 | 0 | 4,584 | 585.3 |
| 0 | State facts | 0 | 3.4 | 2.5 | 49.4 | 0.0 | 0 | 0 | 4,524 | 478.6 |
| 1 | Typed | 4,430 | 1,062.0 | 1,010.2 | 1,068.7 | 613.2 | 80 | 404,376 | 4,430 | 617.1 |
| 1 | Whole IU | 4,541 | 988.4 | 957.3 | 1,088.1 | 607.8 | 80 | 412,744 | 4,541 | 627.3 |
| 1 | Stable/state | 233 | 758.4 | 774.0 | 876.8 | 592.8 | 80 | 61,736 | 4,601 | 526.5 |
| 1 | State facts | 97 | 809.4 | 842.3 | 855.8 | 591.4 | 80 | 23,088 | 14,612 | 874.7 |
| 4 | Typed | 4,430 | 991.9 | 978.9 | 1,186.3 | 669.0 | 80 | 404,376 | 4,430 | 587.3 |
| 4 | Whole IU | 4,541 | 961.9 | 961.1 | 1,084.9 | 624.5 | 80 | 412,720 | 4,541 | 489.8 |
| 4 | Stable/state | 233 | 826.1 | 799.0 | 869.5 | 613.0 | 80 | 34,016 | 4,601 | 491.8 |
| 4 | State facts | 121 | 709.2 | 775.4 | 901.0 | 609.5 | 80 | 25,032 | 17,108 | 1,084.6 |
| 32 | Typed | 4,430 | 956.3 | 1,006.5 | 1,119.1 | 611.1 | 80 | 404,376 | 4,430 | 515.2 |
| 32 | Whole IU | 4,541 | 967.3 | 1,043.6 | 1,031.4 | 599.0 | 80 | 412,744 | 4,541 | 492.7 |
| 32 | Stable/state | 233 | 787.3 | 781.2 | 986.6 | 641.4 | 80 | 34,016 | 4,601 | 506.0 |
| 32 | State facts | 345 | 761.2 | 830.5 | 944.2 | 645.5 | 80 | 43,024 | 40,404 | 1,315.7 |

### Commit boundaries and reconstruction depth

Two different immutable documents, one caller request and two INSERT statements. The first mode commits both together. The sequential mode commits each independently. A failed second INSERT can leave the first visible. The correctness test exercises this difference.

| Path | Mode | Commits/op | p50 µs | p95 µs | p99 µs | Max µs | Per-request commit span p50 µs | Case WAL B |
| --- | --- | --- | --- | --- | --- | --- | --- | --- |
| Direct | Atomic | 1 | 1,066.3 | 1,378.1 | 1,653.7 | 2,308.6 | 627.1 | 644,912 |
| Direct | Sequential | 2 | 1,756.7 | 2,001.0 | 2,119.0 | 2,717.1 | 1,253.0 | 649,712 |
| In-process | Atomic | 1 | 1,083.1 | 1,313.2 | 1,474.5 | 1,821.7 | 610.2 | 644,912 |
| In-process | Sequential | 2 | 1,704.8 | 1,911.1 | 2,109.1 | 2,589.0 | 1,207.3 | 649,712 |
| TCP | Atomic | 1 | 1,214.3 | 1,567.9 | 2,163.2 | 2,652.6 | 637.0 | 644,912 |
| TCP | Sequential | 2 | 2,336.3 | 4,565.7 | 6,289.9 | 6,437.5 | 1,457.9 | 649,712 |

Fact chains over TCP, including all documents and typed reconstruction. In both query modes the caller supplies exact references and receives the result of one service request. Batched FETCH uses one SELECT for the known IDs.

| Facts | Codec | Read mode | SELECTs | p50 µs | p95 µs | p99 µs | Max µs | Reconstruct p50 µs | Response frame B |
| --- | --- | --- | --- | --- | --- | --- | --- | --- | --- |
| 10 | BINARY | Ordered | 11 | 1,829.9 | 2,231.4 | 2,343.0 | 2,343.0 | 20.8 | 5,832 |
| 10 | BINARY | Batched | 1 | 472.2 | 557.8 | 669.7 | 669.7 | 12.3 | 5,832 |
| 10 | XML | Ordered | 11 | 2,018.2 | 2,263.7 | 2,400.5 | 2,400.5 | 226.8 | 11,258 |
| 10 | XML | Batched | 1 | 786.2 | 1,020.4 | 1,289.2 | 1,289.2 | 217.1 | 11,258 |
| 100 | BINARY | Ordered | 101 | 13,652.0 | 17,500.1 | 18,655.4 | 18,655.4 | 72.4 | 16,362 |
| 100 | BINARY | Batched | 1 | 993.2 | 1,241.6 | 1,362.3 | 1,362.3 | 72.1 | 16,362 |
| 100 | XML | Ordered | 101 | 15,673.5 | 18,302.0 | 22,198.4 | 22,198.4 | 1,369.3 | 48,068 |
| 100 | XML | Batched | 1 | 2,508.1 | 3,113.3 | 3,646.8 | 3,646.8 | 1,324.1 | 48,068 |

### Concurrency, pool and expected-version contention

The comparator reads its SQL version and attempts a separate conditional transaction for a write. That write advances the head and inserts immutable history atomically. The load mix percentage is for logical caller operations, including the reads that precede writes. Conflicting writes receive a conflict response without retry.

Fixed offered load, binary over TCP. Caller quantiles include completed conflicts and exclude time spent waiting for an arrival slot to be served. Offered p95 includes that queue delay.

| Workers | Keys | Read % | Attempts | Conflicts | Success/s | p50 µs | p95 µs | p99 µs | Max µs | Offered p95 µs | Pool p50 µs |
| --- | --- | --- | --- | --- | --- | --- | --- | --- | --- | --- | --- |
| 1 | INDEPENDENT | 90 | 600 | 0 | 1,195 | 494.9 | 2,374.5 | 3,371.0 | 4,374.3 | 6,267.6 | 0.3 |
| 1 | INDEPENDENT | 20 | 600 | 0 | 618 | 1,841.1 | 2,188.6 | 2,405.2 | 5,463.8 | 447,992.4 | 0.5 |
| 1 | HOT | 90 | 600 | 0 | 1,201 | 383.3 | 1,810.6 | 2,729.6 | 5,637.1 | 8,876.5 | 0.3 |
| 1 | HOT | 20 | 600 | 0 | 714 | 1,504.6 | 2,060.7 | 2,542.8 | 5,730.0 | 315,425.8 | 0.4 |
| 4 | INDEPENDENT | 90 | 600 | 0 | 1,201 | 386.8 | 1,725.0 | 2,422.4 | 2,756.1 | 1,787.4 | 0.3 |
| 4 | INDEPENDENT | 20 | 600 | 0 | 1,198 | 1,420.9 | 1,797.6 | 1,975.6 | 2,842.2 | 1,860.7 | 0.4 |
| 4 | HOT | 90 | 600 | 3 | 1,195 | 461.1 | 2,100.8 | 2,776.0 | 4,696.9 | 2,174.6 | 0.9 |
| 4 | HOT | 20 | 600 | 265 | 669 | 1,502.5 | 3,420.1 | 6,683.7 | 10,499.2 | 5,443.1 | 0.5 |
| 16 | INDEPENDENT | 90 | 600 | 0 | 1,201 | 447.2 | 1,862.5 | 2,740.4 | 7,585.2 | 1,955.3 | 0.8 |
| 16 | INDEPENDENT | 20 | 600 | 0 | 1,198 | 1,760.0 | 2,238.6 | 3,862.1 | 7,268.2 | 2,321.4 | 0.6 |
| 16 | HOT | 90 | 600 | 1 | 1,199 | 454.2 | 1,938.1 | 2,581.0 | 3,311.3 | 2,005.0 | 0.5 |
| 16 | HOT | 20 | 600 | 247 | 705 | 1,190.8 | 1,960.9 | 2,164.4 | 2,859.1 | 2,028.5 | 0.6 |
| 64 | INDEPENDENT | 90 | 600 | 0 | 1,201 | 455.1 | 1,946.4 | 2,756.3 | 3,445.9 | 2,016.5 | 0.5 |
| 64 | INDEPENDENT | 20 | 600 | 0 | 1,196 | 1,577.2 | 1,929.9 | 3,742.2 | 6,322.3 | 2,014.0 | 0.6 |
| 64 | HOT | 90 | 600 | 10 | 1,181 | 506.5 | 2,527.6 | 4,124.3 | 7,253.8 | 2,742.9 | 0.5 |
| 64 | HOT | 20 | 600 | 239 | 721 | 1,061.7 | 1,859.3 | 3,387.0 | 4,703.5 | 2,016.1 | 0.6 |

Highest observed closed-loop success/s among the four measured worker counts. Parentheses show workers and the conflict share at that point. These are short windows, and capacity can flatten or decline when the pool or hot-key serialisation dominates.

| Keys | Read % | Direct | In-process | TCP |
| --- | --- | --- | --- | --- |
| INDEPENDENT | 90 | 14,118 (64, 0.0%) | 17,984 (64, 0.0%) | 18,057 (16, 0.0%) |
| INDEPENDENT | 20 | 5,108 (16, 0.0%) | 5,237 (64, 0.0%) | 5,984 (64, 0.0%) |
| HOT | 90 | 20,732 (64, 8.1%) | 15,806 (16, 7.7%) | 15,659 (64, 8.0%) |
| HOT | 20 | 2,411 (64, 74.5%) | 2,450 (64, 74.4%) | 2,610 (64, 74.8%) |

For TCP with a write-heavy mix, one independent worker completed 618 operations/s at the fixed offer of 1,200/s. Four completed 1,198/s. At 64 workers on one hot key, 239 of the 600 fixed-rate attempts conflicted, so 721 operations/s succeeded. The 64-worker closed loop recorded 5,984 successes/s on independent keys and a 9.73 ms median pooled acquisition span per caller operation. The hot-key counterpart recorded 10,364 attempts/s and 2,610 successes/s, with six PostgreSQL lock waiters observed in the busiest sample. Each caller operation can acquire the pool twice on the comparator write path. Compare those queue and lock observations with the fixed-rate results before interpreting the capacity numbers. [Case summary][summary]

## Correctness and qualifications

The Stage 2 build ran **29 tests with zero failures, errors or skips**, including the unchanged 15 Stage 1 tests. The tests check deterministic XML, exact wire/reference round trips, rejection of an unsupported lifecycle or XML profile, cross-path outcomes, ordered and batched reads, successful expected-version competition, and the difference between atomic rollback and a partially completed two-commit operation. The repository architecture selector found zero tests in this checkout. [Build and tests][tests] · [Architecture test output][archunit]

The XML profile uses JDK DOM and Transformer APIs. Its `stage2` root has `version="1"`. A typed element records the occurrence, provenance or correlation, exact input references, stable context and operational values or edits. IU documents add an `iu` envelope with UUID, kind and native link roles and targets. Attribute values are fixed-width hex, and only the opaque fixture payload is base64. The profile shares fixed metadata defaults with Stage 1 and rejects unsupported lifecycle metadata or document types. The comparison includes the adapter that interprets or restores the Stage 1 inline binary Content when converting an IU. The typed XML codec uses the typed fixture directly. Both formats remain experimental. [XML profile][xml]

The measurement windows are shorter than the Draft.002 sustained profile. Primitive cells and codec probes used three trials. Mutation, transaction, history and concurrency cells used one matrix pass. Inputs were hot synthetic values on one host. XML concurrency was tested at 16 workers. The measured deployment is plaintext loopback to one service and one PostgreSQL primary. TLS, multi-host latency, replication, cache behaviour and long-duration steady state remain unmeasured.

CPU, allocation and GC captures are JVM observations. The benchmark JVM recorded 115 collections and 170 ms of collection time across the measured case windows, with a largest observed case-end heap occupancy of about 157 MiB. The service JVM showed about 53 MiB of used heap when sampled at the end. PostgreSQL's block and I/O counters are asynchronous and the case samples can include observer activity. WAL deltas are cluster LSN differences on the isolated server. Physical relation growth includes allocated pages and indexes, so small differences within a page carry limited precision about per-row size. [Case observations][cases] · [End-of-run service heap][service-heap]

## Stage 1 comparison and review boundary

Stage 1's one-edit in-memory materialisation costs were 3.77 µs for a whole IU, 0.67 µs for a state IU and 0.13 µs for a fact. Stage 2 preserved the encoded-size gap of **4,541, 233 and 97 bytes**. The corresponding TCP append medians narrowed to 1.09, 0.88 and 0.86 ms because each completed write still waited for a local commit of about 0.6 ms. In these cells the smaller values cut reported WAL from about 5,159 B/op to 772 and 289 B/op. One extra local commit for a pair of documents increased the direct median from 1.07 to 1.76 ms and changed the atomicity guarantee.

Stage 1 measured 16.8 µs to replay 100 already materialised binary facts. In Stage 2 the complete TCP read and reconstruction median was 13.65 ms with 101 SELECTs and 0.99 ms when fetching the same known references with one batched SELECT. Stage 2's reconstruction span additionally decodes the persisted envelopes. At 100 facts in the batched path that span had a 72 µs binary median and a 1.32 ms XML median. In a later activity experiment, count required commits and sequential dependencies alongside document bytes, and keep codec choice visible when histories are materialised. [Stage 1 results][stage1] · [Full Stage 2 case summary][summary]

Stage 2 uses known references and local receipts. The evidence leaves authoritative-current IU selection, guarded publication and coordination across IU boundaries open. Stage 3 requires a separate assignment and review. [Stage 1 results][stage1] · [Experimental design][design]

[backlog]: ../../enterprise-architecture/backlog/BL-EXPERIMENT-IU-CoreObject-PoC.Draft.002.md
[design]: ../../enterprise-architecture/design/offline-design/DRP-Harmonia-IU-CoreObject-PoC-Experimental-Design.Draft.002.md
[stage1]: IU-CoreObject-PoC-Stage-1-Results.md
[jdbc]: src/stage2/java/net/fhirfactory/harmonia/experiment/iu/Stage2Database.java
[facade]: src/stage2/java/net/fhirfactory/harmonia/experiment/iu/Stage2Service.java
[tcp]: src/stage2/java/net/fhirfactory/harmonia/experiment/iu/Stage2Transport.java
[schema]: lab/stage2-schema.sql
[driver]: src/stage2/java/net/fhirfactory/harmonia/experiment/iu/Stage2Benchmark.java
[xml]: src/stage2/java/net/fhirfactory/harmonia/experiment/iu/Stage2Xml.java
[runner]: lab/run-stage2.sh
[summarizer]: lab/summarize-stage2.py
[manifest]: results/stage2/manifest.txt
[database]: results/stage2/database.txt
[cleanup]: results/stage2/cleanup.txt
[commands]: results/stage2/commands.txt
[cases]: results/stage2/cases.csv
[samples]: results/stage2/samples.csv.gz
[summary]: results/stage2/summary.csv
[codecs]: results/stage2/codecs.csv.gz
[service-heap]: results/stage2/service-heap.txt
[tests]: results/stage2/build-tests.txt
[archunit]: results/stage2/archunit.txt
