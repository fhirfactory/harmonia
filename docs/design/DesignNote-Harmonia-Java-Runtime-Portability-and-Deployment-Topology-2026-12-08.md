# Harmonia DesignNote — Java Runtime Portability and Deployment Topology

**Date:** 8 December 2026  
**Status:** Discussion record — architectural direction agreed in conversation; **not** incorporated into the governed Architecture Continuum  
**Origin:** Mark/ChatGPT architecture discussion  
**Purpose:** Retain the reasoning, decisions in principle, qualifications, and questions for later governed reconciliation.

## 1. Problem and objective

Harmonia may communicate with 50+ external systems while supporting highly available processing, Digital Twin activities, assurance and later AI-enabled execution. Experience from Pegacorn/AETHER (~100 external systems and ~250 pods for one deployment) showed the operational and resource costs of highly distributed runtimes, even where separation of concerns, independent updates and HA/DR isolation were justified.

The objective is **not** to minimise pod count or require WildFly everywhere. It is to keep functional components independent of their Java hosting environment, while allowing deployment topology to be varied and assessed empirically in **Paradeigma**.

The three initial trade-offs are:

1. Cost and operational complexity of many small JVMs/pods.
2. Larger correlated failure domains and recovery impact of fewer, larger JVMs/pods.
3. Transport, coordination and replication costs when processing is widely distributed.

Additional considerations are resource contention, independent deployment/update, blast radius, startup/recovery, workload affinity and the capacity required to survive a replica failure.

## 2. Historical motivation — Pegacorn/AETHER (not a Harmonia prescription)

- Each **MITaF** (Message Integration, Transformation and Forwarding) instance represented a specific interaction and could expose several ingress/egress ports.
- The flow was `MITaF.ingress → Ponos.process → MITaF.egress`.
- There was **one shared Ponos processing environment**, responsible for aggregation, transformation, routing and dissemination across the solution, not one Ponos per MITaF.
- Ponos hosted numerous Ergon-equivalent processors in a single WAR in one WildFly instance because of concurrency/loading difficulties encountered at the time.
- Processing units were nevertheless conceptually location-independent: inter-unit communication used Camel, Camel-RMI and JGroups; processing could in principle be placed elsewhere.
- MITaF instances were individually deployed, each as one WAR in its own WildFly instance, supporting independent interface lifecycle and HA/DR. The distributed pod count was largely a deliberate architectural isolation decision, not simply poor packaging.

Do **not** misrepresent this as one Ponos/WAR per interface or one Ergon per WAR.

## 3. Harmonia's separation of concerns

Harmonia has gone further by separating the working plane from processing location:

| Concern | Harmonia responsibility |
|---|---|
| Information access and authority | Mneme / Mnemosyne provide authorised access to Information Units independent of processing location. |
| Work publication, subscription and delivery | Petasos provides routing and execution-work contracts; Apache ActiveMQ Artemis is a candidate for underlying durable broker functions, subject to mapping to Petasos semantics. |
| Processing and execution | Ponos / Ergon and specialised Pylai, Digital Twin and assurance forms execute work at selected locations. |
| Authorisation | Themis verifies/enforces permissions independent of execution site. |
| Operational coordination | Kybernetes manages operational status and recovery across the deployment. |
| Empirical evaluation | Paradeigma compares alternate deployment configurations under equivalent workloads and injected failures. |

Co-location may optimise transport, but must not bypass authoritative Petasos, Mneme, Themis or operational contracts.

## 4. Common Ergon processing contract

The functional processing boundary remains:

```text
information-in → context-local/load → ergon.process() → context-unload → information-out
```

The implementation of `ergon.process()` may be:

- Bespoke Java processing;
- jBPM-based internal workflow processing where needed;
- Agent/LLM-based processing in R3+.

These are **alternative internal execution mechanisms**, not authorities over Harmonia's distributed workflow, security, information or messaging infrastructure. In particular, the future LLM/agent is an alternative implementation *inside* `ergon.process()`; it is not the system-wide workflow authority or a replacement for Themis/Petasos/Ponos.

Pylai is a specialised Ponos/Ergon-based external-interface framework. Deployment need not be one Ergon per JVM or WAR, nor must all Ergon implementations be colocated.

## 5. Technology roles and portability

| Technology | Role | Implication |
|---|---|---|
| **Jakarta CDI** | Common dependency injection and local bean lifecycle model. | Standardise on the **specification**, not Weld; deployment supplies implementation. |
| **Java SE + CDI implementation** | Lightweight JVM host. | Valid standard deployment option, not a second-class fallback. |
| **WildFly / Jakarta EE** | Integrated managed facilities and independently deployable WARs. | Select when services, packaging or infrastructure sharing justify complexity and footprint. |
| **Apache Camel** | Established integration/route execution foundation, including Pylai/Ergon processing. | CamelContext and route grouping are distinct from WAR and JVM boundaries. |
| **ActiveMQ Artemis / Camel JMS** | Candidate message transport/broker integrating Camel consumers and producers. | Prefer existing supported integration rather than inventing a bridge; broker acknowledgements do not equal Pragmatosis completion automatically. |
| **JGroups** | Distributed communications/membership as architecturally required. | May introduce channels, threads, membership and transport cost. |
| **Infinispan** | Distributed state/cache only when required by an established contract. | Do not assume every component must embed a cache manager. |
| **jBPM** | Optional local workflow engine inside an Ergon. | Do not make it the overarching Harmonia orchestration authority; verify version-specific runtime compatibility. |
| **Agent/LLM (R3+)** | Optional `ergon.process()` implementation. | Keep the surrounding execution contract unchanged; deterministic authorities remain outside. |

**WildFly's actual advantages** include managed transactions/resources and WAR deployment/classloader separation. **Its limitations** include runtime and management overhead, module/classloader complexity, shared-JVM failure domains and deployment orchestration complexity for multiple WARs within immutable container images. WAR boundaries are **not** process/resource isolation.

## 6. Agreed architectural direction (not yet Continuum authority)

**P1 — Runtime independence.** Functional Harmonia components should not depend on a particular Java host (WildFly, standalone CDI or other compatible JVM runtime) unless a specific capability requires it.

**P2 — Standardised component model.** Prefer standard Jakarta CDI APIs for dependency injection and local lifecycle; choose the CDI implementation per deployment. Do not require Weld in functional code.

**P3 — Standard services before custom infrastructure.** Prefer suitable established Java/Jakarta capabilities for concurrency, persistence, transactions, resources and other infrastructural concerns. Do not create unnecessary proprietary replacements; equally, do not impose a Jakarta EE-container-only facility on Java SE components.

**P4 — Isolate runtime-specific provisioning.** Construction, resource provisioning, scheduling, container startup/shutdown and other host-specific integrations belong at runtime composition/adapter boundaries. Use abstractions selectively where a genuine portability boundary exists—not wrappers around every Java API.

**P5 — Distinguish lifecycles.** CDI bean construction/destruction, Camel route lifecycle, WildFly deployment lifecycle and Kybernetes operational state are different authorities. Bean creation alone must not imply authorisation or OPERATIONAL state.

**P6 — Topology independence.** The same functional processing contracts must support isolated JVM/pod deployments, consolidated runtimes and shared multi-WAR WildFly hosting, subject to compatibility and measured isolation requirements. Packaging artifacts need not be identical.

**P7 — Preserve isolation requirements.** Cost optimisation must not silently remove required independent update, failure containment or HA/DR behaviour.

**P8 — Evidence via Paradeigma.** Compare equivalent workloads in alternative topologies; do not prematurely select a global optimal runtime or pod granularity.

## 7. Runtime / deployment configurations to compare

1. Java SE + CDI with standalone processing components.
2. Java SE + CDI + Camel for representative Pylai/Ergon processing.
3. WildFly with one representative WAR.
4. One WildFly hosting multiple independently deployable WARs.
5. One execution host containing multiple Ergon instances/CamelContexts, where permissible.
6. Distributed Ergon processing across multiple hosts via the established working plane.
7. Replicated variants with service interruption, node failure and recovery tests.
8. Optional jBPM-enabled Ergon and, in R3+, agent/LLM-backed Ergon variants.

The preceding cases are **candidate experiments**, not commitments to implement every combination now. For all comparisons identify actual framework versions, provisioning models and whether traffic is local or remote.

### Measurement and qualification

- JVM/process RSS and proportional memory (where measurable), heap, metaspace, native memory and thread count.
- CPU, startup and redeployment time, latency distributions, throughput, resource cost per completed work item.
- Network transfer volume, payload sizes, serialisation, broker hop count, data/cache replication traffic.
- Recovery time, duplicate delivery/processing handling, failover capacity, loss or degradation of concurrent interfaces, blast radius.
- Version coupling, classloading conflict, operational procedures and complexity of independent application updates.

Measure common workloads, concurrency and availability targets. Keep HA/DR and security constraints as hard requirements rather than treating them as weighted costs that can be sacrificed.

## 8. Code observation motivating the discussion

Junie's `Themis SatelliteAgent` is well-structured, constructor-injected, transport-abstracted and locally fail-closed. Its direct creation of a `ScheduledExecutorService` is reasonable Java SE engineering given the information available when it was written. It exposes a missing architectural instruction: runtime-owned scheduling should be supplied appropriately for a standalone Java SE host versus a Jakarta EE managed-concurrency environment when portability is required.

Possible response: a narrow scheduler provisioning contract with Java SE and managed-executor implementations, injected into the agent. This is **an example to assess, not an approved refactoring instruction**. Preserve current lifecycle, authority and acceptance tests. Also review potential registration-response timeout and restart semantics as independent resilience questions, without assuming defects absent the full contracts/tests.

## 9. Explicit non-decisions and qualifications

- No selection of WildFly, Java SE or a particular pod consolidation ratio as a global default.
- No decision that every Ergon must have its own CamelContext, WAR or process.
- No decision that all Ergon must share a CamelContext or JVM.
- No assumption that Artemis broker delivery/acknowledgement substitutes for Petasos/Pragmatosis semantics.
- No requirement for Drools. Deterministic rule-like logic can be provided through ordinary code where required; a future agent/LLM is an optional Ergon process implementation.
- No assumption that modern jBPM/Kogito releases are drop-in compatible with every CDI/WildFly configuration; compatibility must be established for specific versions.
- No new implementation/refactoring mandate, no change to the current software roadmap, and no interruption of Junie's work.
- Naming, managed-concurrency APIs and CDI provisioning should be reconciled with the current authoritative RAD before incorporation.

## 10. Deferred follow-up

Once Junie's current implementation is finished and Mark explicitly authorises Codex, ask Codex to reconcile these principles with the **current** Architecture Continuum and identify any actual additions/changes needed. Preserve established identities and contracts, avoid creating parallel authority, and report qualified conflicts. Any code implications belong to a later, separately authorised Junie increment, with implementation-guide conformance and existing acceptance evidence retained.

**Authority:** This DesignNote is a reference record of the 8 December discussion, not a governed DRP, ADD, release, acceptance decision or instruction to modify software.
