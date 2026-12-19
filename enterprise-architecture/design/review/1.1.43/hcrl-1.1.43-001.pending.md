<!-- Copyright (c) 2026 Mark Hunter. SPDX-License-Identifier: GPL-3.0-or-later -->

| Decision Review | Subject | Solution Architect Disposition | Comment |
| --- | --- | --- | --- |
| [DR-1](#dr-1) | Parcel model and Audit Agent overloads | ACCEPT | Revised model and all eight Agent refinements |
| [DR-2](#dr-2) | Configuration, filtering, dispatch and Themis authority | ACCEPT WITH QUALIFICATION | Trusted facts and authorisation, no inferred domain semantics or compulsory human identity |
| [DR-3](#dr-3) | Establish native AuditEvent meaning and evidence | ACCEPT WITH QUALIFICATION | FHIR R5 AuditEvent attests to point-in-time capture |
| [DR-4](#dr-4) | Resolve Themis production acknowledgement and reconciliation (Q3) | ACCEPT | Kleio capture, Themis eligibility and Kybernetes recovery remain distinct |
| [DR-5](#dr-5) | Bounded Minutiae | ACCEPT | Minutiae-Accepted: Yes · preparation evidence only |

# HCRL — BL-0015 Kleio initial capture contract

**Pending Architecture 1.1.43/001** · Prepared by Codex for Mark Hunter, Solution Architect, 17 December 2026.
[Architecture 1.1.42](../../../design/register/1.1.42/hcrl-1.1.42-001.complete.md) at `57ebcbdb8e02d57c4c24133886cf323cdd648884` on
`feature/BL-0015-Kleio-Implementation` is the origin. This prospective patch key reserves no release.
The [initial Task](../../../design/evidence/1.1.43/001/before/ai-agent-tasks/20261217T031819Z-bl-0015-kleio-scope.md) records agreement on the concept in [Draft 004](../../../design/evidence/1.1.43/001/before/review-inputs/DRP-Kleio-Audit-Agent-and-Satellite.Draft.000.004.md) and requests preparation only.
The [Solution Architect refinements](../../evidence/1.1.43/001/before/ai-agent-tasks/20261217T041148Z-bl-0015-agent-instructions.md)
govern DR-1 and DR-2 within this pending review. The Task preserves the earlier proposals.
Mark Hunter, Solution Architect, issued the [dispositions and application instruction](../../evidence/1.1.43/001/before/ai-agent-tasks/20261217T045321Z-bl-0015-incorporation.md)
against the [preserved review text](../../evidence/1.1.43/001/before/reviewed-for-incorporation/hcrl-1.1.43-001.pending.md.txt).
The qualifications below govern over the earlier recommendations. Exact result
inspection and whole-HCRL confirmation remain pending. No release allocated or published.

**[Inspect the incorporated candidate](../../evidence/1.1.43/001/after/architecture-candidate/inspection.md)** ·
[Source patch](../../evidence/1.1.43/001/after/architecture-candidate/candidate.patch) ·
[Exchange XML](../../evidence/1.1.43/001/after/architecture-candidate/manifest/Harmonia-Architecture.xml) ·
[Validation](../../evidence/1.1.43/001/after/architecture-candidate/validation.json)

[Pre-incorporation Architecture Review and readiness](../../../design/evidence/1.1.43/001/after/bl-0015-architecture-review.md) · [Proposed BL-0015 revision 000.001](../../../backlog/BacklogItem-0015-Kleio-Initial-Implementation.v000.001.md)

[Software 0.0.2](../../../design/register/software-0.0.2/hcrl-software-0.0.2-001.complete.md#dr-9) remains restricted to isolated synthetic engineering.
Software 0.0.3 is the requested separate planning target. Keep [BL-0014](../../../backlog/BacklogItem-0014-Kybernetes-Corrections-and-Integrated-Assurance.v000.001.md) in force.
Software implementation still requires a separate assignment. The accepted software baseline is unchanged.

<a id="dr-1"></a>
## DR-1 — Bounded incorporation of Draft 004 §§2–6 and 8–9

**ACCEPT.** The revised capture contract for AuditParcel incorporates all eight
subsequently agreed Agent refinements, including the instructions detailed in DR-2. Keep [1.1.29 DR-2–4](../../../design/register/1.1.29/hcrl-1.1.29-001.complete.md#dr-4) and [AX-07](../../../governance/architectural-axioms.md#ax-07)
intact. The Calliope model now contains two logical DataObjects, AuditParcel and its required
AuditParcelContent. The revision permits reuse of [InformationRepresentation](../../../continuum/application/data-object/b9891b88150840ada3daefdec6f26c35.md)
outside the IU without changing IU cardinality, transformation or identity.
The [element mapping](../../../design/evidence/1.1.43/001/after/bl-0015-architecture-review.md#mapping) specifies the seven attributes, payload-only checksum,
point-in-time preservation, lineage, and the original scope for the component refinements.
This introduces no new authority, IU, CoreObject obligation, service boundary or generic model.

**Accepted refinement.** Preserve Draft 004 §4's IU, raw and classified raw inputs.
The follow-up replaces its three signatures and restriction on added overloads.
For each input, `AuditAgent.auditContent` takes `AuditGranularity` and `AuditPriority`.
A matching convenience overload omits only `AuditPriority`. All six return
`AuditCaptureOutcome`. The [work specification](../../../backlog/BacklogItem-0015-Kleio-Initial-Implementation.v000.001.md#agent-api)
lists the parameter order.

These instructions and DR-2's value sets are incorporated under [Kleio](../../../continuum/application/application-component/fefda110e2274884ad58906733606efd.md#foundational-kleio-capture).
Priority and granularity govern capture. Keep them and the configuration threshold
outside AuditParcel. The Agent applies the filter locally. The Satellite handles
protected JGroups submission and Central commits the immutable native event.
Distinguish filtered, denied, pending, failed, indeterminate and durably confirmed
capture from each other and from the subject outcome.
Only correlated authoritative commit qualifies. An identical replay returns original
evidence. A conflicting assertion cannot replace it. A correction creates a linked event.
These refinements preserve direct Kleio persistence, the sole bounded Themis journal
exception and independent work recovery. No decision on those settled matters is requested.

**Incorporated result.** Created [AuditParcel](../../../continuum/application/data-object/fe1004a41192482bbf2bc1e2d2e505eb.md)
and [AuditParcelContent](../../../continuum/application/data-object/17b8c41c04234f4c834de1fa6fce4591.md)
as logical DataObjects. Refined [Calliope-Models](../../../continuum/application/application-component/466ad8f75a954c0581b5bba090443849.md#calliope-audit-parcel),
InformationRepresentation and the [Agent contract](../../../continuum/application/application-component/fefda110e2274884ad58906733606efd.md#kleio-agent-contract).
The seven attributes and three overload pairs correspond to BL-0015 AC-1–4.
Both new formal canonical names remain explicitly unresolved under 1.1.22 DR-4.
No qualifier or native relationship was inferred. The [projection comparison](../../evidence/1.1.43/001/after/architecture-candidate/projection-comparison.json)
preserves all 6,563 previous identities, 9,427 relationships and 1,304 Views.

<a id="dr-2"></a>
## DR-2 — Capture policy and operation authority

**Accepted refinement.** At instantiation each Audit Agent obtains its own
component/module configuration, including `defaultPriority` (AuditPriority) and
`granularityThreshold` (AuditLevelAssignment). An explicit invocation priority
replaces the default in either direction. Use the default only when omitted.
A governed mandatory obligation always requires MANDATORY, including on Themis's
mandatory port. Neither a lower priority nor the threshold can relax it.

`AuditGranularity` declares resolution. `AuditLevelAssignment` sets the inclusive
threshold on the same scale, from finest to coarsest, `VERY_FINE`, `FINE`,
`NORMAL`, `COARSE`, `ANECDOTAL`. For an authorised optional call, capture at
the threshold or coarser. A finer call returns a definitive filtered no-op with
no submission, failure or durable confirmation. Never treat denial or uncertainty
as filtering. MANDATORY bypasses this comparison and remains subject to Themis.

| AuditPriority | Dispatch after the applicable checks |
| --- | --- |
| MANDATORY | Synchronous, bounded wait for correlated authoritative durable confirmation. Bypass deferred batching and best-effort loss. Fail closed on failure or uncertainty. |
| HIGH | Expedite without waiting behind local MEDIUM or LOW batches. |
| MEDIUM | Ordinary configured dispatch, with batching or streaming where permitted. |
| LOW | Eligible for bounded deferred buffering, batching or streaming under policy. |

Keep individual identities and outcomes in each batch. Bound buffers and waits.
No priority permits silent loss or grants authority.

**ACCEPT WITH QUALIFICATION.** Trusted facts and authorisation govern capture.
Kleio need not interpret the domain semantics of contained information. Record
the audited identity where applicable, without requiring an audited human
for a system observation. Distinguish it from the authenticated originating
component and from the authority performing capture under [Themis](../../../continuum/application/application-component/899d34ec491948b68aad09e507dea6d1.md#foundational-infrastructure-authorisation).
The invocation instructions and supplied data alone cannot establish subject actor, required capture or permissible
disclosure. [1.1.29 DR-6](../../../design/register/1.1.29/hcrl-1.1.29-001.complete.md#dr-6) leaves trusted facts and vocabulary correspondence
for affected consumers. [Software DR-8.1](../../../design/register/software-0.0.2/hcrl-software-0.0.2-001.complete.md#dr-8) covers Kybernetes only.

**Application.** Bind the known operation and authenticated producer to a governed
capture rule at the host. The Agent enforces that rule under Themis with trusted
exact-revision or IU-less facts. Missing authority, unknown obligation or conflicting required facts withhold progression. Recognise
submission/resend, Central establishment and confirmation, reconciliation/status,
journal import and historical read/disclosure as separately scoped operations where
their rights differ. Use existing registration, local adjudication and provider checks.
Reserve intrinsic authority for mandatory capture, including evidence of a denied act.
Verify each binding before use. Any missing terms require governed registration. Preserve the release-governed vocabulary. Identify the authorised source for each
operation designation, exact IU fact and IU-less requirement, including missing or
conflicting classification. No implicit permission, new PDP or privileged generic
audit role follows.
See [authority and implementation gaps](../../../design/evidence/1.1.43/001/after/bl-0015-architecture-review.md#authority).

**Incorporated result.** [Kleio](../../../continuum/application/application-component/fefda110e2274884ad58906733606efd.md#kleio-point-in-time)
and Themis distinguish applicable audited identity, authenticated origin and
capture authority. BL-0015 AC-3–5 now require both a permitted system observation
and rejection of unverified required facts. All five levels and four priority
treatments correspond across the contract and backlog. Real policy, trusted
source bindings, vocabulary and host evidence remain due before reliance.

<a id="dr-3"></a>
## DR-3 — Authoritative native representation

**ACCEPT WITH QUALIFICATION.** FHIR R5 AuditEvent is the authoritative
persisted representation. It attests to capture of point-in-time information.
Preserve the contained information and its native semantics. Even when a
domain action is known, keep that evidence distinct from the act of capture.
Do not invent domain actions, actors, times or outcomes. This resolves the
internal choice left open in Draft 004 §11 independently of external API
requirements or Calliope's R4 enumeration.

**Application.** Represent actual capture coding, agent, observer, recorded
time and applicable context truthfully. Withhold confirmation if required
capture facts or evidence cannot be established.
Permit linked protected evidence where native fields cannot carry the original
assertion faithfully. Require recoverability from the authoritative record and its
binding to that evidence. Keep disclosure separately authorised and record independent access history without recursive AuditEvents. Field syntax,
library, timestamp precision and physical storage remain engineering within this decision.
[Mapping and failure examples](../../../design/evidence/1.1.43/001/after/bl-0015-architecture-review.md#native)

**Incorporated result.** The [Central contract](../../../continuum/application/application-component/fefda110e2274884ad58906733606efd.md#kleio-point-in-time)
and AC-6–7 distinguish capture from the subject assertion and preserve exact
replay. The projected text matches the canonical definition. R5 validation,
timestamp correspondence, protected evidence recovery and separately authorised
read history require software evidence.

<a id="dr-4"></a>
## DR-4 — Production Themis receipt and recovery

[Software 0.0.0 DR-11](../../../design/register/software-0.0.0/hcrl-software-0.0.0-001.complete.md#dr-11-qualified-acceptance) raised Q3 on reconciliation
ownership, production Bootstrap acknowledgement and receipt binding. The existing
boolean port and protected source journal cannot alone prove the exact authoritative result.

**ACCEPT.** Kleio owns authoritative capture, Themis owns eligibility and
Kybernetes alone owns operational recovery. This resolves the architectural
part of Q3. Themis Central owns reconciliation of its pending
operations and applies eligibility, using only a verified Kleio Central durable result
bound to the original assertion, occurrence, operation and exact revision where applicable.
Themis supplies protected source attribution for import. Kleio validates the correspondence,
reconciles duplicates and owns authoritative establishment. Preserve original time
separately from later import capture when different. Require attributable source evidence
for the originating component and original capture time, leaving unverifiable historical inputs unconfirmed.
Do not grant journal access to unrelated callers or promote custody into release evidence.

This retains COMMITTED, ELIGIBLE and EFFECTIVE and the [existing clearance rule](../../../design/register/software-0.0.2/hcrl-software-0.0.2-001.complete.md#dr-8).
K01 must prove the affected function restored through clearance commit. K03 must
enforce current operation designation, host permission and local Satellite authority.
Neither function recovery nor a new grant certifies a missing historical event.
Themis's local journal failure signal cannot establish pair loss. The in-process
Kybernetes sink rejects a SYSTEM_HALT request. Preserve actual local denial and
verify operational handoff before relying on it under K10.
[Integration evidence and prerequisites](../../../design/evidence/1.1.43/001/after/bl-0015-architecture-review.md#recovery) · [K01–K13](../../../design/evidence/software-0.0.2/001/after/kybernetes-outstanding-issues.md)

**Incorporated result.** [Themis Central](../../../continuum/application/application-component/899d34ec491948b68aad09e507dea6d1.md#themis-kleio-reconciliation)
and Kleio cross-reference the exact release gate, journal and recovery boundaries.
AC-8–9 require affirmative Bootstrap acknowledgement only on exact verified
capture and retained source attribution through reconciliation. AC-10–13
remain unchanged, including K01 and K03 before dependent use, both System
cases in 0.0.3 and K12/K13. No software defect, deferral or fall-back path is
closed by the architecture decision.

<a id="dr-5"></a>
## DR-5 — Bounded Minutiae

**ACCEPT.** The disclosed supporting group covers the [Task](../../../design/evidence/1.1.43/001/before/ai-agent-tasks/20261217T031819Z-bl-0015-kleio-scope.md), exact input preservation,
[Report](../../evidence/1.1.43/001/after/ai-agent-reports/20261217T032921Z-bl-0015-kleio-scope.md), [follow-up Report](../../evidence/1.1.43/001/after/ai-agent-reports/20261217T041411Z-bl-0015-agent-instructions.md), cross-references, source comparisons and backlog formatting.
DR-1–4 govern the material decisions. The review confirmed baseline and input
correspondence by inspection. This acceptance covers preparation evidence only. The
pre-incorporation position and engineering gates are recorded in the
[readiness assessment](../../../design/evidence/1.1.43/001/after/bl-0015-architecture-review.md#readiness).

```text
Minutiae-Accepted: Yes
Comment: Accept the supporting architectural preparation evidence. It does not constitute software conformance or implementation acceptance.
```

### Application evidence awaiting inspection

The subsequent application instruction authorised incorporation and validation.
The original Minutiae acceptance extends only to the preparation evidence above.
The [source replay](../../evidence/1.1.43/001/after/architecture-candidate/source-replay.json)
binds the result to the originating commit, the untracked reviewed inputs, the
reconciled backlog and the candidate patch. The exact Exchange SHA-256 is
`2491dc0b2ba85f52be486b66389f8ac7f248aae061988caabe606d4abe37faaf`.

**PASS** for canonical validation, provenance coverage, navigation, containment,
qualified naming checks, offline schema and references, six negative controls,
Manifest, deterministic projection and reader generation, rendered source links
and browser DOM checks. All 6,565 canonical files matched on patch replay.
An isolated generation reproduced 18 outputs byte-for-byte. Reviewing the XML
against itself produced no changes. A first-render table overlap was corrected
by formatting the component reference type. The PDF compiled, with residual
layout warnings in existing material. No actual Archi transport is claimed.

The first full tooling run timed out at 420 seconds. Validation exposed stale
fixture assumptions about the population, history index, historical Capability
selection and Technology chapters. The test fixtures now use the two additional
DataObjects, maintained history index, Capability type and both accepted 1.1.24
Technology identities. No validator or release guard changed. **All 105 architecture tooling tests
passed** in bounded groups including the corrected six-test RAD rerun. The
[inspection record](../../evidence/1.1.43/001/after/architecture-candidate/inspection.md)
distinguishes the earlier outcomes, corrections and remaining gates.

Architecture 1.1.42 remains current. The prospective single patch to 1.1.43
requires exact-result confirmation and the applicable expected-current check
at closure. No publication, registration, iteration advance or Git transition.

[Incorporation Report](../../evidence/1.1.43/001/after/ai-agent-reports/20261217T050809Z-bl-0015-incorporation.md) ·
[Candidate SHA-256 inventory](../../evidence/1.1.43/001/after/architecture-candidate/SHA256SUMS)
