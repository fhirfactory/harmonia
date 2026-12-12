<!-- Copyright (c) 2026 Mark Hunter. SPDX-License-Identifier: GPL-3.0-or-later -->

# IU Core Object PoC — Stage 1 results

**Standing** Experimental evidence for Solution Architect review  
**Branch** `experiment/IU-CoreObject-State-Management`  
**Baselines** Architecture 1.1.26 and software `0.1.0-SNAPSHOT`  
**Scope** Stage 1 of BL-EXPERIMENT-IU-CoreObject-PoC Draft.002  
**Source** [Backlog item][backlog] · [Experimental design][design] · [Run manifest][manifest]

## Scope and implementation

The standalone Java 21 Maven project reuses the pinned Calliope IU and Naming classes. It uses synthetic `Pragma`, `Pragmatosis` and by-value `PetasosParcel` fixtures with stable Core Object identities, provenance or correlation, and exact input references. The mutable-state comparison uses 32 fixed-width attributes, four governed input references and edits to zero, one, four or all 32 attributes. The stable payload and full encoded typed size stay constant within each edit sweep.

| Arm | Representation under test |
| --- | --- |
| Typed | Typed snapshots and a shared versioned binary payload codec. Earlier snapshots share their immutable stable context. |
| Whole IU | Complete typed payload in a new immutable IU on a meaningful change. Native source links use `BASED_ON` for the synthetic source inputs, and successors link to their actual derivation source with `DERIVED_FROM`. Typed Content carries the exact input versions. |
| Stable/state IUs | Stable context in one immutable IU, plus a separate state IU linked by an explicit stable-IU identity in its typed Content. Changing state produces one new state IU. Reconstruction checks both supplied identities. |
| State-fact IUs | A whole base IU and ordered immutable delta IUs. Each delta carries the typed object identity, its known predecessor IU UUID, expected typed sequence and operation. Reconstruction verifies the supplied chain before applying each set of edits. |

Measured new IUs have distinct UUIDs and an unestablished Managed Revision. The fixture sequence orders typed state and supplies no persistence authority. A zero-edit no-op reuses the previous representation. The tests also exercise an explicit meaningful transition with zero edited attributes, which produces an immutable fact. That special operation is outside the timed mutation sweep.

## Reproduction and measurement

From this experiment directory, build and run with Java 21, Maven and a JMH environment that permits local controller-to-fork communication. Choose a new run directory to preserve the original evidence.

```bash
bash lab/build-stage1.sh
taskset -c 4,5 bash lab/run-stage1.sh results/stage1-repeat
```

The build archives `pom.xml` and `calliope/` from Git commit `5e5fe636bc5fce4ebeb39edc4c2878d1e3c011b2`, installs the dependency into the experiment's private Maven repository and builds the standalone benchmark artifact. Add `-o` to the build script after its dependencies are cached. The run verifies the Calliope and benchmark SHA-256 digests and records the experiment source digests, seed, commands and host configuration. [Build script][build] · [Runner][runner] · [Run manifest][manifest] · [Exact measurement commands][commands]

The measured host was an AMD Ryzen 7 260 system running Linux with OpenJDK 21.0.13.1 and Maven 3.8.7. JMH 1.37 ran on CPUs 4 and 5 with one benchmark thread, a fixed 512 MiB heap, G1 GC and two active processors. Each cell used two fresh forks, four 400 ms warm-up iterations and three 400 ms measurement iterations per fork. This bounded exploratory matrix uses shorter iterations and fewer forks than the design's initial configuration. Timed operations consume pre-generated values through JMH's result consumer. Reported latency is average in-memory elapsed time. JMH's GC profiler supplies allocated bytes/op and raw GC observations, and the process CPU profiler includes compiler, GC and other JVM threads during the measurement interval. CPU/op and elapsed/op are different quantities and can overlap.

The first invocation stopped before measurement because the sandbox denied JMH's fork socket. The retained run used a permitted local loopback connection and all cells completed. The benchmark profiler does no work at persistence or service boundaries.

Retained heap was measured separately in 36 fresh JVMs with Serial GC and a fixed 512 MiB heap. Each probe loaded the fixture classes before establishing a baseline, retained one strongly reachable population, and subtracted the post-GC baseline from the post-GC occupied heap. Each reading used the minimum of three full-GC observations. The estimate includes the population and its collection holders and excludes shared infrastructure already present in the baseline. Where a history is retained, the typed and split arms share immutable stable state within an object, the whole arm keeps an encoded full snapshot per transition, and the fact arm retains the base and all facts. [Raw heap probes][heap]

## Measurements

The completed run contains **71 JMH cases and 426 timed iterations**, **66 encoded-size observations**, and **36 independent heap probes**. Ratios use measured means or medians. They describe this workload and machine. The JSON retains the per-fork observations and JMH confidence intervals. Small differences with overlapping or wide intervals remain inconclusive. [Construction and codec results][objects] · [Mutation and wire results][mutation] · [Mutation encoding][mutation-wire] · [Reconstruction][reconstruction] · [Fact depth][fact-depth] · [Payload sensitivity][payload] · [Mutation payload sensitivity][mutation-payload] · [Encoded sizes][sizes] · [Heap][heap]

### Construction, serialization and reconstruction

All cells are **elapsed ns/op / JVM CPU ns/op / allocated B/op**, with a 4 KiB stable payload and four exact references. The typed constructor receives pre-generated immutable fields.

| Operation | Pragma | Pragmatosis | PetasosParcel |
| --- | --- | --- | --- |
| Construct typed shell | 4.3 / 4.4 / 32 | 2.5 / 2.5 / 24 | 6.5 / 6.5 / 40 |
| Encode typed object | 1,147.2 / 1,158.6 / 13,304 | 2,198.5 / 2,186.7 / 22,128 | 2,017.6 / 2,050.7 / 21,888 |
| Decode typed bytes | 614.9 / 621.8 / 8,840 | 1,069.0 / 1,057.3 / 9,424 | 689.7 / 692.3 / 9,008 |
| Encapsulate typed object in IU | 2,207.3 / 2,206.1 / 20,936 | 3,582.0 / 3,590.4 / 29,944 | 2,227.0 / 2,226.1 / 26,248 |
| Build IU from prepared Content and relationships | 253.9 / 255.3 / 4,552 | 252.8 / 256.1 / 4,736 | 235.0 / 236.6 / 4,360 |
| Encode materialised IU | 1,421.2 / 1,418.3 / 15,688 | 1,603.8 / 1,605.6 / 16,240 | 1,186.9 / 1,192.1 / 14,368 |
| Decode IU envelope | 1,453.7 / 1,462.0 / 11,712 | 1,438.4 / 1,447.4 / 12,016 | 464.1 / 467.1 / 8,776 |
| Reconstruct typed object from materialised IU | 975.3 / 977.6 / 13,104 | 1,604.9 / 1,614.5 / 13,872 | 945.6 / 957.2 / 13,280 |

- Pragma encapsulation versus typed encoding was 1.92× elapsed time and 1.57× allocation. Reconstruction versus typed decoding was 1.59× elapsed time and 1.48× allocation.
- Pragmatosis encapsulation versus typed encoding was 1.63× elapsed time and 1.35× allocation. Reconstruction versus typed decoding was 1.50× elapsed time and 1.47× allocation.
- PetasosParcel encapsulation versus typed encoding was 1.10× elapsed time and 1.20× allocation. Reconstruction versus typed decoding was 1.37× elapsed time and 1.47× allocation.

At 1 KiB, whole-Pragmatosis encapsulation averaged 2.21 µs and reconstruction 0.70 µs. At 32 KiB those means were 14.69 µs and 9.58 µs. Both probes include the relevant copying from the codec and the immutable Content API. [Payload sensitivity][payload]

### Fixed-size partial changes

All cells are **elapsed ns/op / JVM CPU ns/op / allocated B/op**. Each operation starts from the same materialised 4 KiB logical Pragmatosis. Mutation and wire encoding are separate benchmark cases.

| Materialise change | 0 edits | 1 edit | 4 edits | 32 edits |
| --- | --- | --- | --- | --- |
| Typed | 1.4 / 1.4 / 0 | 16.5 / 16.5 / 216 | 26.9 / 27.0 / 216 | 114.1 / 115.9 / 216 |
| Whole IU | 1.4 / 1.4 / 0 | 3,767.9 / 3,798.2 / 30,932 | 3,832.7 / 3,831.0 / 30,932 | 3,915.5 / 3,924.1 / 30,944 |
| Stable/state IUs | 1.4 / 1.4 / 0 | 673.9 / 678.5 / 2,452 | 707.8 / 711.9 / 2,456 | 818.1 / 820.5 / 2,472 |
| State-fact IUs | 1.4 / 1.4 / 0 | 130.1 / 130.3 / 900 | 204.7 / 207.6 / 984 | 632.9 / 637.5 / 2,208 |

| Encode the newly produced value | 1 edit | 4 edits | 32 edits |
| --- | --- | --- | --- |
| Typed | 2,139.9 / 2,143.2 / 22,128 | 2,288.1 / 2,313.3 / 22,128 | 2,185.5 / 2,181.0 / 22,128 |
| Whole IU | 1,720.7 / 1,752.6 / 16,496 | 1,662.2 / 1,650.4 / 16,496 | 1,611.8 / 1,614.8 / 16,496 |
| Stable/state IUs | 1,127.4 / 1,122.1 / 5,232 | 1,186.8 / 1,182.4 / 5,232 | 1,169.6 / 1,171.7 / 5,232 |
| State-fact IUs | 1,221.1 / 1,239.9 / 5,752 | 1,307.2 / 1,309.0 / 5,824 | 1,313.8 / 1,325.4 / 6,536 |

| One-edit materialisation by stable payload | 1 KiB | 4 KiB | 32 KiB |
| --- | --- | --- | --- |
| Typed | 17.7 / 17.7 / 216 | 16.5 / 16.5 / 216 | 17.0 / 17.0 / 216 |
| Whole IU | 2,539.6 / 2,551.8 / 12,488 | 3,767.9 / 3,798.2 / 30,932 | 15,122.0 / 15,276.8 / 202,976 |
| Stable/state IUs | 715.2 / 710.3 / 2,472 | 673.9 / 678.5 / 2,452 | 680.5 / 679.8 / 2,468 |
| State-fact IUs | 163.4 / 165.0 / 880 | 130.1 / 130.3 / 900 | 162.5 / 164.4 / 916 |

- One edited attribute yielded split and fact elapsed ratios of 0.18× and 0.03× the whole-IU mean. Corresponding allocation ratios were 0.08× and 0.03×.
- 4 edited attributes yielded split and fact elapsed ratios of 0.18× and 0.05× the whole-IU mean. Corresponding allocation ratios were 0.08× and 0.03×.
- 32 edited attributes yielded split and fact elapsed ratios of 0.21× and 0.16× the whole-IU mean. Corresponding allocation ratios were 0.08× and 0.07×.

### History and current reconstruction

The typed arm starts from current typed bytes. IU arms start from materialised IUs and include decoding their Content. The initial base is counted as one reconstruction step.

| Representation | Historical changes | Reconstruction steps | Elapsed ns/op / CPU ns/op / B/op |
| --- | --- | --- | --- |
| Typed | 10 | 1 | 1,087.6 / 1,095.9 / 9,424 |
| Whole IU | 10 | 1 | 1,194.0 / 1,207.7 / 13,872 |
| Stable/state IUs | 10 | 2 | 1,229.1 / 1,242.0 / 14,152 |
| State-fact IUs | 10 | 11 | 2,694.4 / 2,721.0 / 20,832 |
| State-fact IUs | 0 | 1 | 1,100.8 / 1,116.0 / 13,872 |
| State-fact IUs | 1 | 2 | 1,593.5 / 1,610.6 / 14,560 |
| State-fact IUs | 100 | 101 | 16,823.2 / 17,138.3 / 82,672 |

At depth 100 the fact path took 15.28× the elapsed mean and allocated 5.96× the bytes of depth zero.

### Encoded sizes and references

The envelope includes the version/kind tags, IU UUID, native relationship encodings and its framing. Fixed vocabulary and default metadata are implied by the lab profile. These values measure that codec.

| Whole fixture | Typed bytes | IU envelope bytes | IU total bytes | Extra vs typed |
| --- | --- | --- | --- | --- |
| pragma | 4246 | 94 | 4340 | 2.21% |
| pragmatosis | 4430 | 94 | 4524 | 2.12% |
| parcel | 4250 | 26 | 4276 | 0.61% |

| Edits | Representation | New IUs | New Content or typed bytes | New envelope bytes | New total bytes | New native links / typed refs | Current wire bytes | Reconstruction steps |
| --- | --- | --- | --- | --- | --- | --- | --- | --- |
| 0 | Typed | 0 | 0 | 0 | 0 | 0/0 | 4430 | 1 |
| 0 | Whole IU | 0 | 0 | 0 | 0 | 0/0 | 4524 | 1 |
| 0 | Stable/state IUs | 0 | 0 | 0 | 0 | 0/0 | 4584 | 2 |
| 0 | State-fact IUs | 0 | 0 | 0 | 0 | 0/0 | 4524 | 1 |
| 1 | Typed | 0 | 4430 | 0 | 4430 | 0/4 | 4430 | 1 |
| 1 | Whole IU | 1 | 4430 | 111 | 4541 | 5/4 | 4541 | 1 |
| 1 | Stable/state IUs | 1 | 190 | 43 | 233 | 1/1 | 4601 | 2 |
| 1 | State-fact IUs | 1 | 71 | 26 | 97 | 0/1 | 4621 | 2 |
| 4 | Typed | 0 | 4430 | 0 | 4430 | 0/4 | 4430 | 1 |
| 4 | Whole IU | 1 | 4430 | 111 | 4541 | 5/4 | 4541 | 1 |
| 4 | Stable/state IUs | 1 | 190 | 43 | 233 | 1/1 | 4601 | 2 |
| 4 | State-fact IUs | 1 | 95 | 26 | 121 | 0/1 | 4645 | 2 |
| 32 | Typed | 0 | 4430 | 0 | 4430 | 0/4 | 4430 | 1 |
| 32 | Whole IU | 1 | 4430 | 111 | 4541 | 5/4 | 4541 | 1 |
| 32 | Stable/state IUs | 1 | 190 | 43 | 233 | 1/1 | 4601 | 2 |
| 32 | State-fact IUs | 1 | 319 | 26 | 345 | 0/1 | 4869 | 2 |

### Retained heap

Median **bytes/logical object** across three fresh JVMs. Parentheses show the ratio to the typed graph in the same cell. All cells use a 4 KiB stable payload.

| Population | Historical changes retained | Typed | Whole IU | Stable/state IUs | State-fact IUs |
| --- | --- | --- | --- | --- | --- |
| 1,000 | 0 | 4,830 | 6,050 (1.25×) | 6,231 (1.29×) | 6,026 (1.25×) |
| 10,000 | 0 | 4,843 | 6,066 (1.25×) | 6,243 (1.29×) | 6,042 (1.25×) |
| 1,000 | 10 | 7,375 | 69,875 (9.48×) | 14,136 (1.92×) | 8,171 (1.11×) |

## Correctness and design limits

The archived Calliope build passed **318 tests**, and the standalone Stage 1 build passed **15 tests**, with zero failures, errors or skips. The repository ArchUnit selector completed with zero tests because this checkout has no Paradeigma architecture test sources. It supplies no conformance evidence. [Build and test output][build-tests] · [ArchUnit command output][archunit]

The Stage 1 tests cover typed and IU codec round trips for each family, separate identities, exact version references, preservation of stable information and old snapshots, all edit counts, state-fact order and predecessor checks, mismatched split references, duplicate/out-of-range edits, invalid wire versions, truncation and trailing bytes. A Calliope control demonstrates that a supported coordinates revision preserves the IU identity, representation and originating Managed Revision. Stage 1's codec is a versioned experiment profile for inline Content and fixed vocabulary/metadata, with an explicit rejection path for populated lifecycle or other metadata beyond that profile. It supplies one concrete encoding cost and cannot substantiate a production serialization format or overhead budget. [Correctness tests][tests] · [Calliope acceptance][calliope]

The benchmark assumes that supplied fixture IDs and materialised predecessors correspond. Replaying exact references establishes the measurement path. Authoritative lookup, concurrent publication and the guarantees needed to make a new state current remain open for the IU shapes. State-fact append copies the current Java list of references in this fixture, and the timed mutation case appends the first fact. The depth sweep times reconstruction only. Stage 1 supplies no measurement of database I/O, WAL, transports, replication, cache, or complete activity latency.

## Stage 2 handoff

For one edit on the 4 KiB fixture, a whole snapshot emitted 4,541 bytes, a state IU 233 bytes and a fact IU 97 bytes. The state IU stayed at 233 bytes through 32 edits. The fact grew to 345 bytes and its reconstruction depended on the base and every retained fact. At ten changes the state IU kept reconstruction at two steps, and the fact chain required eleven. The heap estimates show the cost of duplicating the stable payload across whole snapshots. Carry the whole, split and fact cases into persistence measurements to observe what the smaller writes and extra reads actually cost. Measure append and replay separately when varying history length.

The direct PostgreSQL and PersistenceService measurements specified for Stage 2 can use the same typed and known-reference inputs under a separate assignment, without an additional architecture decision for that scope. Establish the common history and acknowledgement semantics in each paired database case. Report database and service costs in their own right. A benchmark that establishes a globally current IU state still requires an agreed governing mapping for publication, related IU coherence and predecessor checking. [Experimental design][design]

[backlog]: ../../enterprise-architecture/backlog/BL-EXPERIMENT-IU-CoreObject-PoC.Draft.002.md
[design]: ../../enterprise-architecture/design/offline-design/DRP-Harmonia-IU-CoreObject-PoC-Experimental-Design.Draft.002.md
[manifest]: results/stage1/manifest.txt
[commands]: results/stage1/commands.txt
[build]: lab/build-stage1.sh
[runner]: lab/run-stage1.sh
[objects]: results/stage1/objects.json
[mutation]: results/stage1/mutation.json
[mutation-wire]: results/stage1/mutation-wire.json
[reconstruction]: results/stage1/reconstruction.json
[fact-depth]: results/stage1/fact-depth.json
[payload]: results/stage1/payload.json
[mutation-payload]: results/stage1/mutation-payload.json
[sizes]: results/stage1/sizes.csv
[heap]: results/stage1/heap.csv
[build-tests]: results/stage1/build-tests.txt
[archunit]: results/stage1/archunit.txt
[tests]: src/test/java/net/fhirfactory/harmonia/experiment/iu/RepresentationTest.java
[calliope]: ../../enterprise-architecture/design/register/software-0.1.0/hcrl-software-0.1.0-011.complete.md#dr-14
