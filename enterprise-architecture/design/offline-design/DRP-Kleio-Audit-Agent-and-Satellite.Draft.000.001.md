<!-- Copyright (c) 2026 Mark Hunter. SPDX-License-Identifier: GPL-3.0-or-later -->

# Kleio Audit Agent and Audit Satellite — Common Capture Contract

**Design Review Proposal** · Draft.000.001 · Pending Solution Architect / Architecture Review  
**Date** · 2026-11-29  
**Basis** · Architecture 1.1.26; `DRP-Mneme-Audit.draft.002.md`; `DRP-Interaction-Petasos-to-Kleio-Audit-Capture.draft.000.001.md`; architecture-peer discussion, 2026-11-29

## 1. Scope and ownership

Harmonia operates across multiple WildFly, standalone JVM and Python execution environments. All must be able to submit audit occurrences through a simple, common, transport-independent Kleio contract. Kleio retains authoritative Audit Information Management, including the construction, integrity, persistence, retention and retrieval of immutable FHIR AuditEvent records. Auditing remains distinct from LogEvent, provenance, assurance evidence and broker diagnostics.

**CoreObject scope decision:** Audit capture does **not** require a FHIR `AuditEvent`, submitted audit occurrence, or audit transport object to inherit `HarmoniaCoreObject` or be modelled as an Information Unit. This removes any requirement to implement AuditEvent support in the current Calliope CoreObject/Pragma backlog. It does not prejudge Kleio's eventual internal information representation.

## 2. Agreed logical integration

`Originating component → local Audit Agent → local Audit Satellite → governed distributed transport → Kleio capture and authoritative persistence`.

The Agent and Satellite are distinct *logical responsibilities* of a lightweight library in each supported runtime, not automatically separate deployed processes. The Agent exposes developer-facing capture and resolves applicable filtering/security policy. The Satellite performs submission, bounded eligible buffering, batch/stream dispatch, acknowledgement and recovery. Illustrative API, not prescribed code:

```java
AuditCaptureOutcome captureAudit(
    AuditGranularity granularity,
    AuditPriority priority,
    AuditOccurrence occurrence);
```

The audited occurrence is not necessarily already a FHIR AuditEvent. Kleio builds the authoritative FHIR representation. An occurrence's stable identity, original time, appropriate actor/context, correlation and outcome are preserved across transport and replay. A definitive policy filter is distinct from failed or indeterminate capture.

## 3. Granularity, threshold and priority

The declared *resolution* of an occurrence is `VERY_FINE` → `FINE` → `NORMAL` → `COARSE` → `ANECDOTAL`. `ANECDOTAL` is very coarse evidence which cannot guarantee reconstruction of a traceable information-processing sequence. It does not mean the IU Information Quality grade `Anecdotal`, weak integrity, or low reliability.

Deployment `AuditLevelAssignment` declares the default minimum capture resolution for optional occurrences. Example: `AuditLevelAssignment.COARSE` excludes `FINE` and `NORMAL` but includes `COARSE` and `ANECDOTAL`. The Agent may filter excluded occurrences before transmission; effective component-specific configuration and governance controls need further design.

Priorities are `MANDATORY`, `HIGH`, `MEDIUM`, `LOW`:

| Priority | Capture and dispatch intention |
| --- | --- |
| `MANDATORY` | Bypasses deployment granularity threshold and best-effort loss/batching; operation requires governed authoritative durable capture, explicit success/failure/indeterminate result and fail-closed semantics |
| `HIGH` | Expedited ordinary capture; should not wait behind local medium/low batches |
| `MEDIUM` | Ordinary configured dispatch; batching/streaming may apply |
| `LOW` | Eligible for deferred, bounded local buffering, batching or streaming under governed policy |

Granularity determines *what detail* is captured; threshold determines *which optional occurrences* are enabled; priority determines *urgency* (and the special MANDATORY obligation). Delivery assurance, acceptable loss and transport mode remain separately governed constraints; priority by itself must not license silent loss. A policy-mandated occurrence cannot be weakened by caller-selected `LOW` or a deployment threshold.

## 4. Themis invariant

**Nothing bypasses Themis.** Capture, filtering-policy application, transport, broker access, Kleio persistence and subsequent disclosure are subject to the relevant Themis-governed PEP/PDP and authority boundaries. Kleio's intrinsic platform capture authority is governed, not a security exception. `MANDATORY` overrides only audit threshold and ordinary dispatch/loss policies, never Themis. Failure to capture an event mandated for a governed operation must result in that operation observing the applicable fail-closed rule; a security denial is not silently converted into a successful capture.

## 5. Transport and durability

Artemis is the currently preferred *candidate* audit transport. A single logical audit capture destination may be realised by multiple physical resources; topology and broker HA/cross-site durability require explicit deployment evidence. The Satellite may submit occurrences individually, in batches or as a continuous stream; batching transports multiple individual occurrences and does not summarise or merge evidence. Optional local in-memory caches are bounded, with explicit overflow and loss policies. High-priority work must not be held in the same local backlog behind lower-priority dispatch; independent logical paths are possible but not a mandated queue topology.

For MANDATORY occurrences, synchronous return must correspond to the accepted authoritative durability boundary. `SUCCESS`, `FAILURE` and `INDETERMINATE` have distinct meanings; an uncertain ACK is not a success. A persistent Artemis queue commit can evidence durable **staging**, subject to routing, journal, HA and recovery configuration. Under Architecture 1.1.26, staging is **not yet accepted as authoritative audit persistence**. An architectural decision is required before it can become the mandatory capture boundary. The event may be processed asynchronously by Kleio only after the governing authoritative precondition has been met. Kleio must preserve replay/deduplication and acknowledge consumption only after downstream durability is established.

Where Petasos requires atomic submission of a work handoff and its audit occurrence, a same-local-broker-resource transaction is a candidate specialised extension, not a universal Audit Agent requirement. Cross-resource commits, uncertain replies and failed/denied attempts require separate analysis and recovery. See the Petasos DRP.

## 6. Temporal ordering and replay

Preserve occurrence timestamp, stable occurrence identity and causal/correlation context. Kleio retrieval may order by occurrence timestamp with stable identity as a deterministic tie-breaker, irrespective of batch arrival order. Host clock skew and incomplete late-arriving batches mean such presentation is **not** proof of causality, completeness or a total distributed event sequence. Receipt time is distinct from originating time. Retries must preserve identity and be reconciled by Kleio; broker duplicate caches alone do not establish end-to-end exactly-once persistence.

## 7. Outstanding architectural decisions and evidence

1. Can verified durable Artemis staging satisfy the authoritative mandatory audit capture requirement? If so, under exactly which custody, durability, outage, retention, reconciliation and Themis conditions, and what changes are required to the accepted Kleio constraints?
2. Which occurrences are mandatory for Mneme, Petasos, Themis and other producers, and how is effective policy resolved so a caller cannot downgrade them?
3. How do cross-language Agent implementations receive security context and interact with applicable local PEP/PDP without claiming unauthorized authority?
4. What bounded buffer, overflow, high-priority isolation, queue routing, broker HA/replication and delivery-recovery policies meet the accepted NFRs?
5. How will Petasos's Kleio-governed binding participate in the same Artemis transaction as its parcel send, and how are failed/denied attempts independently audited?
6. What precise capture outcome contract, event envelope/schema and per-component `AuditLevelAssignment` override rules should be adopted?

No software implementation is authorised by this proposal. All three DRPs remain drafts for architectural review; existing Architecture 1.1.26 durability constraints continue to govern until accepted changes are reconciled.

## 8. Related proposals

- `DRP-Mneme-Audit.Draft.000.003.md` — Mneme's audit-contribution obligations; unresolved event taxonomy.
- `DRP-Interaction-Petasos-to-Kleio-Audit-Capture.draft.000.002.md` — Petasos-specific Artemis transaction, staging, replay and failure analysis.
