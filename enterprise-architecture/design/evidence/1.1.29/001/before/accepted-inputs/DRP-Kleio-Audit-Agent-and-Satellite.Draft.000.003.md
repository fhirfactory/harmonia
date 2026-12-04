<!-- Copyright (c) 2026 Mark Hunter. SPDX-License-Identifier: GPL-3.0-or-later -->

# Kleio Audit Agent and Audit Satellite — Common Capture Contract

**Design Review Proposal** · Draft.000.003 · Offline proposal for Solution Architect / Architecture Review  
**Predecessor** · [Draft.000.002](DRP-Kleio-Audit-Agent-and-Satellite.Draft.000.002.md)  
**Basis** · Architecture 1.1.26 and the Solution Architect's foundational infrastructure direction  
**Delivery** · Existing `software-0.0.3` Kleio Audit increment. Audit Viewer remains `software-0.0.4`. [Delivery roadmap](../../../docs/implementation/harmonia-software-delivery-roadmap.md#roadmap)

## 1. Scope and ownership

Harmonia operates across multiple WildFly, standalone JVM and Python execution environments. All must be able to submit audit occurrences through a simple, common, transport-independent Kleio contract. Kleio retains authoritative Audit Information Management, including the construction, integrity, persistence, retention and retrieval of immutable FHIR AuditEvent records. Kleio capture, durable
state and recovery operate independently of Mneme/Mnemosyne. Where available,
Kleio can reference governed source information under its existing evidence
preservation contract. Where required evidence cannot be established
without a source service, Kleio preserves that uncertainty and applies
the mandatory-capture failure contract. Auditing remains distinct from
LogEvent, provenance, assurance evidence and broker diagnostics. AuditEvents
and LogEvents are historical evidence. They can be correlated retrospectively
to reconstruct processing, investigate failures and assess success, failure
or assurance outcomes. Authoritative operational transaction state and
decisions remain with the owning subsystems. Kleio and Logging retain their
respective evidence stores.

**CoreObject scope decision:** Audit capture does **not** require a FHIR `AuditEvent`, submitted audit occurrence, or audit transport object to inherit `HarmoniaCoreObject` or be modelled as an Information Unit. This removes any requirement to implement AuditEvent support in the current Calliope CoreObject/Pragma backlog. It does not prejudge Kleio's eventual internal information representation.

## 2. Agreed logical integration

`Originating component → local Audit Agent → local Audit Satellite → authenticated and encrypted JGroups communication → Kleio capture and authoritative persistence`.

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

**Nothing bypasses Themis.** Capture, filtering-policy application, transport, applicable broker access, Kleio persistence and subsequent disclosure are subject to the relevant Themis-governed PEP/PDP and authority boundaries. Kleio's intrinsic platform capture authority is governed, not a security exception. `MANDATORY` overrides only audit threshold and ordinary dispatch/loss policies, never Themis. Failure to capture an event mandated for a governed operation must result in that operation observing the applicable fail-closed rule; a security denial is not silently converted into a successful capture.

## 5. Transport, durability and recovery

Use JGroups for common Audit Satellite to Kleio capture communication.
Enable native authentication and encryption. Apply Themis authorisation to
governed capture, resend, status and retrieval operations. Channel membership
and transport delivery establish neither authority nor capture success.
Submission may be individual, batched or streamed under the established
priority and loss rules. Batching preserves distinct occurrences.
Optional local buffers remain bounded. Detailed cross-language participation
remains open.

Kleio directly establishes and manages authoritative audit persistence in its
own store on the Harmonia-core PostgreSQL HA pair. This physical pair
provides the backing for one Kleio authority. It does not imply that
previously independent Mnemosyne audit targets share histories or constitute
database replicas. Applicable Themis authorisation, Kleio's intrinsic
mandatory capture authority, immutability, retention and provenance remain
binding. No other foundational service can write audit records by virtue of
sharing the pair.

`MANDATORY` success requires confirmed authoritative durable capture under
the governing Kleio contract. Receipt, JGroups delivery, local buffer
admission and any broker staging convey no such success. An indeterminate
authoritative commit remains indeterminate and must be reconciled by
occurrence identity. Preserve stable identity, replay protection and
distinct denial, failure and indeterminate outcomes. When required capture
cannot be completed, the governed operation fails closed and the established
Kleio availability rule applies. [Kleio capture and resilience][kleio-authority] ·
[Unavailable authoritative audit capture fails closed][audit-fails-closed]

Total loss of the database pair invokes the
[Kybernetes halt contract](DRP-Kybernetes-Reference-Architecture.Draft.000.007.md#31-foundational-integrity-failure-and-system-halt).

### 5.1 Themis bootstrap and recovery occurrences

Themis owns the protected, durable journal for essential bootstrap and
recovery audit occurrences. Its storage operates independently of
PostgreSQL and Kleio so essential recovery can proceed during their
unavailability. Kleio later imports and validates the journaled
occurrences under its governed capture authority, preserves their
original identity, time, context and outcome, and reconciles replay
before establishing immutable authoritative FHIR AuditEvents. An import
or validation failure leaves capture unconfirmed. Retain the underlying
occurrence for reconciliation. The journal is limited to essential
Themis bootstrap and recovery. Its durable record is source evidence
for later capture. Normal operations remain subject to Kleio's
mandatory authoritative audit contract.
[Themis journal][themis-journal] · [Mandatory capture authority][kleio-authority]

### 5.2 Pragmatosis durability and Petasos audit

For business transactions represented by a Pragmatosis, confirmed durable
Pragmatosis establishment through Mneme/Mnemosyne is the point at which
the transaction becomes recoverable. It is a significant audit occurrence.
The applicable owner reports confirmed establishment and Kleio constructs
the AuditEvent, identifying the relevant Pragmatosis and target Ergon
concept. Keep indeterminate establishment explicit and reconcile it through
the authoritative persistence path. The AuditEvent records the established
fact for later review. Pragmatosis and its owning persistence contract remain
the source of recoverable work.

Queueing, routing execution, delivery, retry and timeout retain their
Petasos/Artemis operational ownership. Subsequent significant events may
independently contribute AuditEvents under the applicable audit policy.
Kleio manages that evidence. The operational owners manage queue state and
Pragmatosis recovery. Preserve the existing distinctions among durable
work establishment, routing decisions, queue acceptance and delivery
outcomes. [Petasos subscription routing][petasos-routing]

Retire the proposed same-Artemis-transaction audit-staging coupling as an
architectural requirement. Where mandatory Kleio capture is required,
withhold any affected dependent operation or success claim until its
durable capture requirement is met. A failed or indeterminate audit
outcome leaves an already committed Pragmatosis and its recovery obligations
intact. Record and reconcile the persistence and capture outcomes separately.
[Historical Artemis staging proposal][artemis-history] ·
[Unavailable authoritative audit capture fails closed][audit-fails-closed]

## 6. Temporal ordering and replay

Preserve occurrence timestamp, stable occurrence identity and causal/correlation context. Kleio retrieval may order by occurrence timestamp with stable identity as a deterministic tie-breaker, irrespective of batch arrival order. Host clock skew and incomplete late-arriving batches mean such presentation is **not** proof of causality, completeness or a total distributed event sequence. Receipt time is distinct from originating time. Retries must preserve identity and be reconciled by Kleio; broker duplicate caches alone do not establish end-to-end exactly-once persistence.

## 7. Outstanding architectural decisions and evidence

1. Reconcile the Continuum Kleio resilience allocation through
   Mneme/Mnemosyne and the separate independent audit target terms with
   the proposed directly owned HA store. Preserve the fail-closed durability
   boundary and the distinction between database HA and independent
   authoritative targets. [Kleio][kleio-authority] ·
   [Independent Audit Targets Are Not Assumed Replicas][independent-targets]
2. Reconcile the bounded Themis journal and later import explicitly with
   the Continuum's mandatory-capture rule. Verify journal protection,
   durability during concurrent PostgreSQL and Kleio unavailability, and
   later validation and replay reconciliation. Normal capture retains its
   authoritative durability gate.
3. Verify the significant Pragmatosis establishment occurrence and its
   Pragmatosis and target Ergon concept references. Exercise audit failure
   following a confirmed durable establishment and confirm that audit
   outcomes govern dependent progression without changing the committed
   result. Confirm separate treatment of subsequent significant events.
4. Verify native channel protection, governed operations, durable capture,
   uncertain commit, replay and fail-closed outcomes after failover and
   with Mneme/Mnemosyne unavailable for Kleio's own persistence. Cross-language
   participation and bounded recovery remain implementation concerns within
   the assigned scope.

This successor is prepared for Solution Architect review. The
Continuum reconciliation and the bounded implementation assignment remain
separate decisions.

## 8. Related proposals

- `DRP-Mneme-Audit.Draft.000.003.md` — Mneme's audit-contribution obligations; unresolved event taxonomy.
- [Historical Petasos–Kleio Artemis proposal][artemis-history] — records the predecessor staging and replay analysis. §5.2 records the successor disposition of the proposed coupling.

[kleio-authority]: ../../continuum/application/application-component/fefda110e2274884ad58906733606efd.md#kleio-capture-authority
[audit-fails-closed]: ../../continuum/motivation/constraint/6c5d5f1d872642f2b7770248d4e1e1f4.md#architectural-content
[independent-targets]: ../../continuum/motivation/constraint/e84fc7e020474eda99a0e32def0a6371.md#architectural-content

[themis-journal]: DRP-Authentication-Authorisation-Framework.Draft.000.010.md#91-bootstrap-and-administration
[petasos-routing]: DRP-Petasos-Routing-and-Reconciliation.Final.001.md#3-petasossubscription-router
[artemis-history]: DRP-Interaction-Petasos-to-Kleio-Audit-Capture.draft.000.002.md
