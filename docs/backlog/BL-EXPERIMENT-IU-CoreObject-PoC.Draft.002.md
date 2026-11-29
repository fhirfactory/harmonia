<!-- Copyright (c) 2026 Mark Hunter. SPDX-License-Identifier: GPL-3.0-or-later -->

# Backlog Item — BL-EXPERIMENT-IU-CoreObject-PoC — Measure IU-Based Core Object Management

**Backlog Item ID:** BL-EXPERIMENT-IU-CoreObject-PoC  
**Backlog Item Revision:** Draft.002  
**Standing** Planning draft for Solution Architect review  
**Branch** `experiment/IU-CoreObject-State-Management`  
**Predecessor** [Backlog item Draft.001][prior]

## Overview

### High-Level Synopsis of Effort

Build an isolated, disposable measurement fixture for Pragma, Pragmatosis and PetasosParcel. Quantify the caller-observed cost of storage, added service boundaries, IU representation, partial-state changes, replication and parallelism. [Experimental design][design]

### High-Level Synopsis of Activities

Measure representation first, then direct PostgreSQL and PersistenceService, then the Mnemosyne and Mneme slice. Compare partial changes across the complete path, vary tier concurrency and measure synchronous replication, then consolidate the evidence.

### High-Level Synopsis of Outcome

Produce a repeatable comparison of individual persistence calls and complete activities, including the cost of changing only a small part of an object. Identify where the costs arise and where a mapping requires an architectural decision.

### High-Level Synopsis of Acceptance Criteria

Complete each stage with comparable measurements, focused correctness checks and explicit coverage limits. Use the results to assess engineering cost and complexity for the measured scope. Production architecture selection and qualification require separate evidence and review.

## Context

Use Architecture 1.1.26 and software `0.1.0-SNAPSHOT` at `5e5fe636bc5fce4ebeb39edc4c2878d1e3c011b2`. Reuse the accepted BL-0005 Calliope model. Its software design acceptance and pending Continuum incorporation retain their respective standing. The supported IU operations are the only basis for compatible test paths. Dedicated experiment adapters cover the measured runtime boundaries. A later implementation assignment must reference this exact item revision and establish bounded scope under existing practice. [Calliope acceptance][software] · [Software qualifications][software-limits] · [Software Development Praxis][praxis]

## Associated Requirements

- Preserve the relevant IU identity, immutable representation and revision semantics, coherent writes, exact reads, authority and cache roles. Keep a local or single-site commit receipt distinct from an accepted multi-site durable Success. [IU refinement][iu] · [Mnemosyne boundaries][mnemosyne] · [Interactions][interactions] · [Cache decisions][cache]
- Exercise expected-predecessor concurrency, outcome uncertainty and the evidence needed for the acknowledgement being measured. Report where fixture checks approximate production operations. [Canonical Axioms][axioms] · [Accepted Activity Durable Recording][durable]
- Use the accepted joint R1.x workload and concurrency as context for representative activity demand. Use the synthetic matrix to measure the selected paths. [NFR-063][nfr-063] · [NFR-066][nfr-066] · [NFR-068][nfr-068] · [NFR-069][nfr-069]

## Expected / Associated Activity

### Experimental module and harness

Use one opt-in standalone Maven artifact under `experiments/iu-core-object-poc/`, invoked through its own POM. Resolve the Calliope artifact built from the exact pinned source in an experiment-specific Maven repository, and record its digest. Keep experiments out of the production reactor and production module dependencies. Use synthetic fixtures and isolated lab hosts, databases and cache instances.

```text
experiments/iu-core-object-poc/
  pom.xml                 Java 21 and opt-in benchmark/integration profiles
  src/main/               typed fixtures, mappings, service modes, load driver
  src/test/               mapping, codec, eligibility and harness unit tests
  src/it/                 PostgreSQL, real transports, cache and replica probes
  src/jmh/                representation, encoding, mutation and reconstitution
  lab/                    fixture scenarios and isolated launch configuration
```

Use Java 21, Maven, JUnit 5, JMH, JFR, PostgreSQL JDBC and compatible Infinispan embedded and Hot Rod clients where measured. Pin dependency and image versions. Use one versioned fixture codec where compatible across modes. Run identical service code in-process and in separately launched JVMs over a real request/response transport. A common driver controls the workload and captures client timings, trace correlation, configuration and expected outcomes. Apply the Harmonia Implementation Guide to the limited code required by the experiment. [Implementation Guide][implementation-guide] · [Measurement boundaries][boundaries]

### Six independently measurable stages

Give each stage its own runnable scenario selection, raw results, run manifest and brief interpretation. Record dependencies explicitly. Where a mapping or an environment is unavailable, report the effect on that case and continue with independent measurements.

| Stage | Bounded work | Completion evidence |
| --- | --- | --- |
| **1. Core Object and IU representation** | Implement configurable typed fixtures and whole, stable/frequent and state-fact shapes using Calliope. Use a shared logical corpus for the record comparator. Measure zero, one, small-subset and full changes with JMH at fixed complete object size. | Round-trip and exact-reference unit checks, classification of supported and unresolved mappings, and initial per-shape construction, serialization, allocation, retained heap and reference/identity counts. Stage runs without a database. |
| **2. Database and PersistenceService** | Implement direct JDBC reads, inserts, updates, isolated explicit commits and an equivalent service-mediated path. Add a real service transport beside the in-process call. Exercise concurrent independent and contended operations on a local PostgreSQL primary. | Paired results for primitive database and equivalent history-preserving operations, with transaction and pool times, wire cost, CPU, allocation, throughput and I/O. Include stale-predecessor and correct receipt tests. Stage runs without Mnemosyne or Mneme. |
| **3. Mnemosyne and Mneme** | Reuse Stage 2 operations. Add each boundary separately with the minimum reader/writer and metadata work, then measure typed input and reconstruction at the caller. Introduce cache bypass, local and remote profiles as measured. Establish the single-operation and reference activity timing paths. | Full caller-observed A/B/C results where mapped, paired layer increments, and correlated critical-path traces for the reference cases. Check supported revisions, immutable history, coherent Content/ref/Summary, exact reads, cache hit/miss and stale-current handling. Report in-process and real transport separately. |
| **4. Partial-state experiments** | Run the fixed-size mutation sweep through the Stage 3 path for eligible whole, stable/frequent, state-fact and record mappings. Measure sequential dependencies, references, cached and cold reconstruction and history growth. Exercise comparable known-reference paths independently of authoritative-current paths. | Complete and partial activity distributions for every eligible mapping, with IU/operation counts, allocated and retained memory, bytes by boundary, WAL and stored growth. Verify identical typed state, required history and recovery information. Document any mapping blocked by existing semantics. [Caller round trips][round-trips] |
| **5. Parallelism and replication** | Scale Mneme, Mnemosyne and PersistenceService instances independently. Sweep clients, physical PostgreSQL connections and read/write request mixes, independent keys and contention, and cache conditions. Use an eligible synchronous standby to compare actual commit and activity costs. Hold the remaining factors constant in paired cells. | Fixed-load latency, capacity and throughput curves with bottlenecks and resource saturation, expected-predecessor competition and confirmation of the receipt used in each profile. Identify tested host and replica placement and unavailable configurations. [Benchmark matrix][matrix] |
| **6. Consolidated analysis** | Combine A/B/C results, representative critical paths, matched layer comparisons and per-mapping complexity. Identify dominant latency costs, memory and storage costs, scaling limits and implications for IU use. | Deliver a reproducible result set, findings by Q1–Q6 and limitations. A later recovery experiment may be proposed for a specific unresolved finding through the existing review process. [Reporting requirements][reporting] |

### Correctness, measurement and disposal

Use a small oracle for logical inputs, expected versions, retained history and relationship reconstruction. Include cache eviction or reload, stale predecessor and contended updates, and a bounded lost-reply/authoritative read-back case. Validate the completion label before reporting a positive measurement. Prove actual synchronous flush in the measured replica profile and distinguish it from multi-site qualification. Apply the same authorization and evidence-work fixtures in matched cases. Compare benchmarks only when the required semantics and tested envelopes match. [Durability and correctness][durability]

Retain exact build and environment identity, workload definitions, raw caller histograms, selected critical-path traces, counters and the evidence needed to reproduce findings. Separate JMH and end-to-end runs. Bound commands and use progress observations during sustained measurements. Record timeouts, measurement gaps and faults in the harness explicitly. Collect measurements on synthetic data and keep credentials out of retained evidence. Once required evidence and active diagnostic material are secured, dispose of the owned lab processes, data, caches and temporary build artefacts under the later execution scope. [Architecture Change Provenance][provenance]

### Removed or deferred from Draft.001

- Defer comprehensive crash, restart and outstanding-work replay scenarios. Keep representative relationship reconstruction, cache loss/reload and a small certainty check because they affect the measured path.
- Defer multi-site promotion, fencing drills, partition recovery and disaster restoration. Measure actual synchronous replication latency and retain the tested envelope.
- Drop complete workflow, stale-worker takeover and routing/effect simulation. Keep competing state transitions and small policy, audit or handoff fixtures where the measurement needs them.
- Use calibrated component workloads in place of mandatory 24-hour synthetic qualification. Retain the accepted workload as context. Treat broader qualification as a separate assignment.
- Replace the state-fact-first mutable focus with a matched representation comparison. Measure candidate forms without installing a new Core Object lifecycle or relationship contract. [Design scope changes][scope]

## Expected Outcomes

- Reproducible stage evidence from a disposable harness, with measured local and real transport profiles.
- Caller-observed latency and resource costs for single operations, complete activities and fixed-size partial-state variants.
- An assessment of representation complexity, bottlenecks, parallelism, synchronous replication and the scope of any follow-up question.

## Acceptance Criteria

| Criterion | Observable result | Verification / expected evidence |
| --- | --- | --- |
| AC-1 | Each of the six stages produces useful evidence in its tested scope. | Per-stage invocation, manifest, raw data and coverage limits. Repository diff and dependency list confirm isolated experiment placement. |
| AC-2 | Measurements distinguish database, PersistenceService, Mnemosyne, Mneme and typed mapping costs. | Matched direct, in-process and transported probes, correlated spans and actual caller A/B/C p50/p95/p99/max and throughput. |
| AC-3 | Partial-state comparisons preserve logical content, history and recovery-relevant data. | Fixed-size mutation matrix, round-trip and history assertions, and reported bytes, calls, allocations, storage, WAL and reconstruction costs. Unestablished mapping cases have separate evidence and standing. |
| AC-4 | Parallelism and replication impacts are visible with correct authority and receipt semantics. | Independent tier/client/connection sweeps, contended and independent cases, version checks, measured synchronous replica configuration and scoped conclusions. |
| AC-5 | Results answer Q1–Q6 for tested conditions and identify gaps. | Stage-linked analysis of latency, throughput, bottlenecks, memory/storage cost and mapping complexity, with raw traceability and authorised cleanup scope. |

[prior]: BL-EXPERIMENT-IU-CoreObject-PoC.Draft.001.md
[design]: ../../enterprise-architecture/design/offline-design/DRP-Harmonia-IU-CoreObject-PoC-Experimental-Design.Draft.002.md
[boundaries]: ../../enterprise-architecture/design/offline-design/DRP-Harmonia-IU-CoreObject-PoC-Experimental-Design.Draft.002.md#2-measurement-boundaries-and-experimental-topology
[round-trips]: ../../enterprise-architecture/design/offline-design/DRP-Harmonia-IU-CoreObject-PoC-Experimental-Design.Draft.002.md#3-caller-observed-transaction-and-activity-latency
[matrix]: ../../enterprise-architecture/design/offline-design/DRP-Harmonia-IU-CoreObject-PoC-Experimental-Design.Draft.002.md#5-benchmark-matrix-and-reproducibility
[reporting]: ../../enterprise-architecture/design/offline-design/DRP-Harmonia-IU-CoreObject-PoC-Experimental-Design.Draft.002.md#6-reporting-and-interpretation
[durability]: ../../enterprise-architecture/design/offline-design/DRP-Harmonia-IU-CoreObject-PoC-Experimental-Design.Draft.002.md#22-durability-and-proportional-correctness
[scope]: ../../enterprise-architecture/design/offline-design/DRP-Harmonia-IU-CoreObject-PoC-Experimental-Design.Draft.002.md#7-capabilities-removed-or-deferred-from-draft001
[software]: ../../enterprise-architecture/design/register/software-0.1.0/hcrl-software-0.1.0-011.complete.md#dr-14
[software-limits]: ../../enterprise-architecture/design/register/software-0.1.0/hcrl-software-0.1.0-011.complete.md#qualifications
[praxis]: ../../enterprise-architecture/governance/software-development-praxis.md
[provenance]: ../../enterprise-architecture/governance/architecture-change-provenance.md
[implementation-guide]: ../implementation/Harmonia-Implementation-Guide-Philosophy.md
[iu]: ../../enterprise-architecture/design/register/1.1.25/hcrl-1.1.25-001.complete.md#dr-2
[mnemosyne]: ../../enterprise-architecture/design/register/1.1.23/hcrl-1.1.23-001.complete.md#dr-1
[interactions]: ../../enterprise-architecture/design/register/1.1.24/hcrl-1.1.24-001.complete.md#dr-1
[cache]: ../../enterprise-architecture/design/register/1.1.24/hcrl-1.1.24-001.complete.md#dr-3
[axioms]: ../../enterprise-architecture/governance/architectural-axioms.md
[durable]: ../../enterprise-architecture/continuum/motivation/principle/architectural-axiom/6ee491b8c08d41868c3a7652fb794756.md#architectural-content
[nfr-063]: ../../enterprise-architecture/continuum/motivation/requirement/non-functional-requirement/75420022c1a7463e91ca48f229a78194.md#architectural-content
[nfr-066]: ../../enterprise-architecture/continuum/motivation/requirement/non-functional-requirement/d1380eec700a492b810354e0798c8146.md#architectural-content
[nfr-068]: ../../enterprise-architecture/continuum/motivation/requirement/non-functional-requirement/e77f2e780a974dde99815ff63158941c.md#architectural-content
[nfr-069]: ../../enterprise-architecture/continuum/motivation/requirement/non-functional-requirement/5220295ae5d144468066ae70683e0f19.md#architectural-content
