<!-- Copyright (c) 2026 Mark Hunter. SPDX-License-Identifier: GPL-3.0-or-later -->

# Backlog Item — BL-EXPERIMENT-IU-CoreObject-PoC — InformationUnit-Based Core Object Management PoC

**Backlog Item ID:** BL-EXPERIMENT-IU-CoreObject-PoC  
**Backlog Item Revision:** Draft.001  
**Standing** Planning draft for Solution Architect review  
**Branch** `experiment/IU-CoreObject-State-Management`

## Overview

### High-Level Synopsis of Effort

Build and run an isolated proof of concept to determine whether existing InformationUnit (IU) contracts can support persistence, caching and recovery for representative Core Objects with acceptable cost. Compare the governed IU path with a minimal transactional PostgreSQL record path. [Experimental design][design]

### High-Level Synopsis of Activities

Reuse Calliope in a standalone Java 21 experiment. Introduce the representative mappings and equivalent record control, then add persistence and fault tests, cache profiles and reproducible benchmarking. Validate durability separately for each tested topology.

### High-Level Synopsis of Outcome

Produce repeatable correctness and performance evidence for Pragma, Pragmatosis and PetasosParcel, a statement of the tested durability envelope, and an implementation complexity assessment that can support or disconfirm the hypothesis for that scope.

### High-Level Synopsis of Acceptance Criteria

Completion requires attributable results against the common workload and acceptance criteria, including reproducible negative or unresolved findings where applicable. Report the completion of the experiment separately from whether the hypothesis is supported or an architecture is accepted.

## Context

The design is based on Architecture 1.1.26 and software development identity `0.1.0-SNAPSHOT` at `5e5fe636bc5fce4ebeb39edc4c2878d1e3c011b2`. The accepted BL-0005 Calliope model is present. Mneme, Mnemosyne and policy/audit runtime integrations are outside the delivered model. This item plans bounded experiment substitutes and links to the design for their limits. Full BL-0006 behaviour, changes to production modules, accepted Architecture Continuum elements or HCRL records, and changes to the Software Development Praxis are excluded from the experiment scope. This draft supplies planning authority only. A subsequent authorised assignment must identify this exact item revision and establish its execution scope under the existing Praxis. [Calliope acceptance][software] · [Experimental design][design] · [Software Development Praxis][praxis]

## Associated Requirements

- Governed IU identity, representation, revisions, relationships, coherent persistence, exact reads and cache semantics under the accepted HCRLs. [IU and operational metadata refinement][iu] · [Five interactions][interactions] · [Cache topology and qualifications][cache]
- Recoverable acceptance and controlled recovery within demonstrated fault domains. Maintain explicit uncertainty and mandatory audit checks within their established boundaries. [Accepted Work Durability][durability] · [Accepted Activity Durable Recording][durable-recording] · [Canonical Axioms][axioms]
- Joint R1.x ingress capacity, completion, practitioner and OA&M concurrency requirements. Record availability, latency, recovery and capacity budgets still requiring explicit decisions. [NFR-063][nfr-063] · [NFR-066][nfr-066] · [NFR-068][nfr-068] · [NFR-069][nfr-069] · [Operational Availability][availability]

## Expected / Associated Activity

### Proposed Maven module and toolchain

Use one standalone Maven module. The current reactor already builds Calliope as a standalone library and has no experimental module. Build the existing Calliope artifact from the pinned source into a dedicated Maven cache for the experiment and depend on that exact artifact. Record its source commit and artifact digest to disambiguate `0.1.0-SNAPSHOT`. Invoke the experiment by its own POM and keep its dependencies outside the production reactor.

```text
experiments/iu-core-object-poc/
  pom.xml                 Java 21, opt-in integration and benchmark profiles
  src/main/               typed fixtures, IU mapping, two drivers and common harness
  src/test/               model, mapping and deterministic harness unit tests
  src/it/                 PostgreSQL, multiple process, cache and recovery tests
  src/jmh/                construction, codec and reconstruction microbenchmarks
  lab/                    isolated infrastructure profiles and scenario definitions
```

Use Java 21 and Maven, JUnit 5, Surefire for unit tests, Failsafe or equivalent Maven integration binding for fixtures, JMH for microbenchmarks, and JFR and JDK profiling for JVM evidence. Add the PostgreSQL JDBC driver and a single explicit payload codec used by both arms. Use the Infinispan embedded and Hot Rod clients compatible with the chosen Server build. Pin dependency and image versions and the JDBC/Hot Rod configuration for repeat runs. Reuse Calliope's Naming and IU tests for applicable model evidence. Use the JDK process API or a simple isolated container harness to control worker exits and cache resets. Coordinate case selection and variant-specific measurements through the shared workload and oracle. Apply the Harmonia Implementation Guide to the experiment code and record known limitations. [Calliope source and structure][calliope] · [Implementation Guide][implementation-guide]

### Infrastructure and configuration

| Profile | Provisioning and preflight |
| --- | --- |
| Unit and microbenchmark | Clean Java 21 fork, pinned Calliope artifact and fixed JVM settings. Saved fixture seeds, sizes and logical workload identities. This profile can run without remote dependencies. |
| PostgreSQL local | Dedicated disposable database with isolated roles and schema, durable local WAL and settings identical for both arms. Provision repeatable schema reset and fixtures. Start worker replicas as separate JVMs with a controlling process, matched pools, isolated test ports, and explicit commit and response checkpoints. Check durability configuration before the first timed run. |
| Local and distributed caches | Embedded LOCAL fixture and version-compatible Infinispan Server/Hot Rod for the Summary profile. Start at least two remote cache members for owner-loss probes and record their actual host placement. Use equivalent capacity, eviction, expiry and serialization conditions. Label same-host results by the tested fault envelope. |
| Qualified multi-site | Data-bearing PostgreSQL sites, synchronous acknowledgement policy, replication and visibility observations, a fenced promotion mechanism and an independent fault observer. Provide time-bounded faults for worker, cache and persistence loss. Record which profiles and claims are executable in the supplied environment. [Durability profiles][profiles] |

Use synthetic data on dedicated lab infrastructure. Run reset, pause and fault operations only on identified experiment resources. Each operation has a timeout and predictable stop behaviour. Long benchmark runs publish progress and backlog at fixed intervals, including during the post-ingress drain. A stall or missing environment remains a recorded outcome under repository execution rules.

### Independently testable stages

Each stage has a focused test selection and explicit entry dependencies. Later stages may use a verified output or report the affected case unresolved. An unsafe transition or durability failure prevents a positive claim in that scope and remains evidence.

| Stage | Work and dependencies | Completion and evidence |
| --- | --- | --- |
| **1. Mapping and reusable model** | Pin the sources and artifact. Implement the typed fixtures, shared payload codec, IU envelope mapping, identity cases and a model-only correctness oracle. Map mutable state and the required semantic relationship against the accepted representation and writer contracts. | Unit tests verify identical typed data in both arms, round trips, exact reference fields, invalid input and old/corrupt encoding, and preservation of immutable history. Record actual mapping feasibility and open authority. Immutable and cacheable fixture work can proceed while the mutable mapping is unresolved. |
| **2. Local database and transactional parity** | With Stage 1 mappings, implement local full reads, writes and Summary discovery on the experiment IU path, equivalent record persistence, and the shared policy/audit fixture. Verify the tagged local receipt from both arms. | PostgreSQL integration tests prove exact historical reads, atomic visibility of required Content and metadata, conditional transition control, claimed scope, observed operational outcomes and typed reconstitution. Denial, missing dependencies and mandatory capture failures are meaningful tests. Document unsupported seam operations and paths exercised. |
| **3. Recovery and contention** | With the local database profiles, add two worker processes, operation identity and an independent acknowledgement observer. Test process faults at preparation, activation/commit and response barriers. | Focused tests demonstrate rollback or unactivated preparation, lost-response reconciliation, preservation after local receipt, one winner per eligible predecessor, bounded handling of stale claim, deduplication and restart discovery without a driver ID list. Report outcomes for every barrier, including unintended effects or incomplete evidence. |
| **4. Cache and churn** | With readable persisted fixtures, add cache bypass, LOCAL and remote Summary profiles. Run Parcel creation, eviction, lookup, expiry and governed retirement with matching live sets. | Automated tests establish hit/miss and eviction behaviour, stale-fill and cached-revision semantics, correct reconstruction with empty caches and retention of required history after retirement. Run remote owner-loss cases separately from local cache loss. Record available scope and fixture diagnostics. |
| **5. Measurement** | JMH can run after Stage 1. Paired system benchmarks use the passing applicable local profiles and repeatable scenario manifests. Set the benchmark resource budgets and open thresholds before confirmatory tests. | Produce raw and summarised measurements for both arms with seed, workload, version, environment and warm-up. Report rates, latency tails, maximum, footprint, GC and storage amplification, correctness and resource-limited runs. Include the R1.x trace or record the precise reduction and its limitations. [Measurement protocol][measurements] |
| **6. Multi-site and degraded operation** | Reuse the Stage 3 fault and verification harness in the qualified topology, with the required synchronous replica, authority fencing and independent observer. | Test lost replies, loss of the writer or required replica, site/partition recovery, preserved acknowledgements and withheld success when durability is unavailable. Report coverage by topology. If infrastructure is unavailable, document the missing proof and affected conclusions. No local/proxy evidence is counted as multi-site conformance. |
| **7. Review and disposition** | Correlate per-stage evidence to the exact experimental candidate and the design acceptance dimensions. Record unresolved governance or deployment dependencies. | Deliver a reproducible result pack and an assessment of conformance, each performance axis and operational complexity. State the support, counterevidence and unresolved scope for the hypothesis. Retain the evidence necessary for Solution Architect review. |

### Benchmark execution and result collection

Run the same versioned scenario manifest for the two arms. Compile the benchmark separately from timed runs. Reset durable state and caches to the same logical baseline, alternate arm order, and retain independent trial results. Use a common operation/event ledger in the test driver for assertions and external timing. Keep that ledger out of application state recovery and lookup. Collect structured run manifests, raw latency histograms, JVM profiles, cache and PostgreSQL counters, fault traces, exact command lines and summaries. Each metric and outcome should identify the arm, operation, profile and tested fault or workload. Describe prototype defects, test-harness errors, failed assertions, stalls, timeouts and unresolved durability as distinct results. [Workloads and measurements][measurements] · [Acceptance and evaluation][evaluation]

### Retention and cleanup

Keep the source and scenario version correspondence, build checksum, runnable configuration, measurements, decisive failure traces, and qualifications needed to reproduce the outcome under the applicable issued assignment and provenance rules. Keep credentials out of retained records. JFR, heap dumps and logs must use synthetic data and be screened for secrets before retention. Keep diagnostic artefacts that still support active investigation or an unresolved dependency. After preserving required evidence, tear down the identified experiment databases, cache instances, volumes and temporary artefact stores under the authorised lab scope. Retain reusable experiment fixtures only where useful and authorised. Any proposal to move code or a contract into Harmonia follows the existing review and acceptance process. [Architecture Change Provenance][provenance] · [Software Development Praxis][praxis]

## Expected Outcomes

- An isolated, reproducible fixture for the two paths with faithful comparisons and explicit simplifications.
- A result pack establishing the tested identity, revision, concurrency, recovery and durability behaviour, with raw observations and quantitative metrics sufficient to evaluate each axis.
- A reviewable assessment of the IU hypothesis, the incremental cost of governance and the candidate mapping, and any missing dependency or threshold that prevents a decision.

## Acceptance Criteria

| Criterion | Observable result | Verification / expected evidence |
| --- | --- | --- |
| AC-1 | Experiment is reproducible and isolated. Existing modules and dependency graph are preserved. | Standalone Maven invocation, pinned Calliope source/artifact, dependency inventory, run manifest and scoped repository diff. |
| AC-2 | Both arms reconstruct equivalent representative data, immutable histories and required relationships. The exercised IU operations respect the accepted contracts. | Mapping checks, codec and unit tests, targeted integration results and traceability to the exact accepted contracts. |
| AC-3 | Fault trials detect conflicting successors, lost acknowledged work, duplicate accepted effects and stale ownership. | Independent oracle checks caused failures at each durable and response boundary, including actual observations within each envelope and qualified multi-site coverage. |
| AC-4 | Measurements identify the cost of the selected mapping and compare like workloads and durability. | Paired per-configuration results with the metrics and controls in the design, including any reduced workloads or missing thresholds. |
| AC-5 | Conclusions are attributable and can support, disconfirm or leave the hypothesis unresolved within stated conditions. | Separate conformance, performance and operational complexity findings, reproducible evidence, open decisions and retained artefact inventory. |

[design]: ../../enterprise-architecture/design/offline-design/DRP-Harmonia-IU-CoreObject-PoC-Experimental-Design.Draft.001.md
[profiles]: ../../enterprise-architecture/design/offline-design/DRP-Harmonia-IU-CoreObject-PoC-Experimental-Design.Draft.001.md#5-comparative-baseline-and-durability-profiles
[measurements]: ../../enterprise-architecture/design/offline-design/DRP-Harmonia-IU-CoreObject-PoC-Experimental-Design.Draft.001.md#6-workloads-and-measurements
[evaluation]: ../../enterprise-architecture/design/offline-design/DRP-Harmonia-IU-CoreObject-PoC-Experimental-Design.Draft.001.md#7-evaluation-and-limits
[software]: ../../enterprise-architecture/design/register/software-0.1.0/hcrl-software-0.1.0-011.complete.md#dr-14
[praxis]: ../../enterprise-architecture/governance/software-development-praxis.md
[provenance]: ../../enterprise-architecture/governance/architecture-change-provenance.md
[calliope]: ../../calliope/README.md#calliope-informationunit
[implementation-guide]: ../implementation/Harmonia-Implementation-Guide-Philosophy.md
[iu]: ../../enterprise-architecture/design/register/1.1.25/hcrl-1.1.25-001.complete.md#dr-2
[interactions]: ../../enterprise-architecture/design/register/1.1.24/hcrl-1.1.24-001.complete.md#dr-1
[cache]: ../../enterprise-architecture/design/register/1.1.24/hcrl-1.1.24-001.complete.md#dr-3
[durability]: ../../enterprise-architecture/continuum/motivation/constraint/mandate/eabd38371b6940289d9a4bf8e9773942.md#architectural-content
[durable-recording]: ../../enterprise-architecture/continuum/motivation/principle/architectural-axiom/6ee491b8c08d41868c3a7652fb794756.md#architectural-content
[axioms]: ../../enterprise-architecture/governance/architectural-axioms.md
[nfr-063]: ../../enterprise-architecture/continuum/motivation/requirement/non-functional-requirement/75420022c1a7463e91ca48f229a78194.md#architectural-content
[nfr-066]: ../../enterprise-architecture/continuum/motivation/requirement/non-functional-requirement/d1380eec700a492b810354e0798c8146.md#architectural-content
[nfr-068]: ../../enterprise-architecture/continuum/motivation/requirement/non-functional-requirement/e77f2e780a974dde99815ff63158941c.md#architectural-content
[nfr-069]: ../../enterprise-architecture/continuum/motivation/requirement/non-functional-requirement/5220295ae5d144468066ae70683e0f19.md#architectural-content
[availability]: ../../enterprise-architecture/continuum/motivation/requirement/non-functional-requirement/65ac0367b7f241149ad1839032004039.md#architectural-content
