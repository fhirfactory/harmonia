# Codex Request — Harmonia Java/Jakarta Runtime Portability and Deployment Independence

**Status: PREPARED ONLY — DO NOT EXECUTE NOW.**  
**Release condition:** Mark explicitly releases this request **after Junie has finished its current implementation work**. Preparing this request does not authorise Codex activity, repository modifications, work on Junie's branch, commits, pushes, merges or any software refactoring.

## Goal

Reconcile the agreed architectural direction for **Jakarta CDI as Harmonia's portable dependency-injection model** and **runtime/deployment topology independence** with the current governed Harmonia Architecture Continuum. Ensure the architecture permits empirically comparing Java SE/CDI, WildFly and alternative consolidated/distributed execution topologies using Paradeigma, without changing functional Harmonia contracts.

## Expected outcome

A focused architecture reconciliation and proposed governed changes, preserving existing identities and accepted responsibilities. Document applicable runtime independence principles, standard Java/Jakarta service preference, host-specific provisioning boundaries, independent operational/deployment lifecycles, and Paradeigma evaluation capability. Clearly distinguish already-covered material from genuinely missing provisions, and identify any qualified conflicts.

## Context

- Read the attached DesignNote, `DesignNote-Harmonia-Java-Runtime-Portability-and-Deployment-Topology-2026-12-08.md`, as **discussion input**, not authoritative architecture.
- Consult the **current** accepted `enterprise-architecture/continuum/` and its repository governance when authorised; do not assume a baseline/version from this draft.
- Harmonia's work/information plane (Petasos, Mneme, Themis and Kybernetes) is intended to keep Ergon processing location-independent.
- Pylai is a specialised Ponos/Ergon framework. `information-in → context-local/load → ergon.process() → context-unload → information-out`; `ergon.process()` can use bespoke code, local jBPM or, in R3+, agent/LLM processing. None becomes an alternative overarching Harmonia authority.
- A historical Pegacorn/AETHER MITaF instance was a per-interaction external interface with multiple ingress/egress ports; one shared Ponos handled processing via distributed Ergon-equivalent units. Do not infer one Ponos per interface.
- Standalone Java SE + CDI and WildFly multi-WAR hosting are legitimate candidates; selection is workload/availability dependent, not a universal architecture mandate.
- Example implementation observation: current Themis `SatelliteAgent` creates its own scheduled executor. This motivates the portability principle; it is **not** authorisation to rewrite it or any other code.

## Constraints

1. **No activity until explicitly authorised by Mark following Junie's completion.** Even when released, follow the then-current repository governance and authority hierarchy.
2. **Architecture/documentation only.** No implementation, refactoring, scheduler replacement, dependency upgrades, redeployment or test rewriting. Do not modify Junie's active work.
3. Preserve the accepted information, publication/subscription, authorisation, workflow and operational-state contracts. CDI bean, Camel route, application deployment and Kybernetes operational lifecycles are distinct.
4. Prefer **Jakarta CDI specification portability**, not a hard dependency on Weld. Prefer standard Java/Jakarta facilities when suitable, with host-specific provisioning isolated from functional code. Avoid unnecessary home-grown service frameworks or blanket wrappers.
5. WildFly is an optional hosting choice, not an obligatory Harmonia dependency; WAR isolation is not JVM failure isolation. Equally, don't assume Java SE is optimal for every service.
6. Artemis/Camel integration and jBPM are *not* reasons to redesign Petasos or Ponos authority. Do not assume a version-specific jBPM runtime or broker binding without evidence from current architecture.
7. Paradeigma should compare equivalent functional workloads and observe runtime footprint, operational complexity, transport/replication cost, and HA/DR behaviour. Do not create new implementation workstreams or alter the roadmap.
8. Reconcile existing model/term identities before adding anything. Canonical governed Markdown RAD remains authoritative; other projections are subordinate. Do not invent governance conventions, evidence version numbers or release identifiers.

## Authorised activity/scope — ONLY AFTER RELEASE

1. Inspect the current authoritative architecture and relevant existing provisions for runtime technology, component construction, managed concurrency/resources, deployment isolation, operational lifecycle, Ponos/Ergon/Pylai, Petasos/Mneme, and Paradeigma.
2. Determine which of the DesignNote's principles are already satisfied, which require clarification, and which genuinely require new or amended governed architectural statements.
3. Prepare/reconcile the smallest appropriate architecture changes under current repository governance. Do not produce broad rearchitecture or prescribe implementation classes, thread algorithms, container images or pod groupings.
4. Record open qualifications as such; do not silently resolve operational trade-offs or commit to a universal WildFly/Java SE topology.
5. Report the implications for later engineering review without starting implementation or requesting Junie work.

## Report

Provide a bounded reconciliation matrix: topic/principle → existing authority → proposed disposition → qualification. Identify exact changed/proposed files, accepted-versus-new provision boundaries, relevant validation evidence, unresolved issues and any governance actions requiring Mark's approval. Explicitly report that no application code was modified. Do not commit/push/merge unless separately authorised.

**Note:** This is an architecture-only request. `docs/implementation/Harmonia-Implementation-Guide-Philosophy.md` will govern any later separately authorised code/refactoring work; no code implementation or implementation-conformance claim is requested here.
