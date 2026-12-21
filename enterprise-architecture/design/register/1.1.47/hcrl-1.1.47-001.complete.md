<!-- Copyright (c) 2026 Mark Hunter. SPDX-License-Identifier: GPL-3.0-or-later -->

| Decision Review | Subject | Solution Architect Disposition | Comment |
| --- | --- | --- | --- |
| [DR-1](#dr-1) | Attributable Themis integrity reporting to Kybernetes | Accepted as proposed | Incorporated and confirmed |
| [DR-2](#dr-2) | Bounded Minutiae | Accepted for 1.1.47/001 only | Supporting provenance and unavailable Task time |

# HCRL — Themis integrity reporting

**Architecture 1.1.47/001 · complete.** Codex prepared this
record for Mark Hunter, Solution Architect, on 21 December 2026 under the
[separate Task](../../evidence/1.1.47/001/before/ai-agent-tasks/unresolved-themis-integrity-reporting.md).
The immediate baseline is [Architecture 1.1.46/001](../../register/1.1.46/hcrl-1.1.46-001.complete.md)
in the working tree on `feature/BL-0015-Kleio-Implementation` at
`e8563a76a6ca10dcd55f17a1534619ad98e5aaf9`, including existing uncommitted
architecture and software work. See [review inputs](../../evidence/1.1.47/001/before/review-inputs.sha256).
Incorporated in the working sources. Confirmed by Mark Hunter and registered at Architecture 1.1.47.

<a id="dr-1"></a>
## DR-1 — Attributable Themis integrity reporting to Kybernetes

**Issue.** [1.1.42 DR-3 and DR-4](../../register/1.1.42/hcrl-1.1.42-001.complete.md#dr-3)
already assign qualified signal reporting to Themis and operational control
to Kybernetes. [K10](../../evidence/software-0.0.2/001/after/kybernetes-outstanding-issues.md)
exposes the missing standalone handoff. The operator hold attributes an
administrative instruction. The existing system-halt report is inert.
Neither establishes this reporting purpose. The [receiving replay test](../../evidence/software-0.0.3/001/after/verification/revision-003/control/handoff-4.txt)
supplied an operation identity directly and cannot prove originating delivery.

**Proposed decision.** Govern Themis integrity reporting as a distinct
interaction within existing protected Kybernetes CP-Mesh operational-state
reporting. Apply the same logical contract on the supported mesh bindings.
Themis reports its verified condition. Kybernetes independently authenticates
the reporter, qualifies the evidence, determines applicability and scope,
and owns the control transition, distribution, recovery and clearance.
Preserve the established global hold trigger for confirmed authoritative
repository integrity failure. Preserve local treatment for local faults.
No report, silence, missing acknowledgement or journal fault alone proves
pair loss, establishes SYSTEM_HALT or authorises resumption.

Register the proposed context `kybernetes.themis-integrity.report` against
the existing `KybernetesOperationalState` concept and `FORWARD` action.
The conveyed information concerns operational integrity. Any subsequent
control mutation belongs to Kybernetes. Use [complete-item enforcement](../../../continuum/application/application-component/899d34ec491948b68aad09e507dea6d1.md#registered-interaction-context).
At both boundaries verify actual invocation, designated Themis service
identity and originating instance, deployment and affected scope,
destination, currency and applicable authority from trusted facts.
Require affirmative scoped reporting rights under the applicable existing
normal or restricted essential authority. No new bypass during recovery.
No context alone, generic participation, earlier unrestricted item or OAM
role implicitly grants reporting. Reporting confers no operator, hold,
clearance, target management or processing privilege.

Bind each report to a stable originating occurrence, qualified condition
and supporting provenance, affected scope and observation validity. Retain
sufficient protected correspondence across process loss and failover.
Recheck authority and freshness on retries. Preserve the original facts.
Correlate authenticated acknowledgements to the exact report and durable
handling outcome. A lost response leaves delivery unresolved. Exact replay
must reconcile without duplicate control effects or reassertion after
clearance. Reject conflicting reuse. A genuinely new assertion has its own
identity. Keep local restrictions effective while unresolved and distinguish
recording, notification and enforcement. Apply existing [temporal constraints](../../../continuum/strategy/capability/feature/f06a153cf7624c2c99a304a9591da7fb.md#temporal-contract),
bounded retry and escalation, audit duties and diagnostic privacy.
Receipt supplies no evidence of processing permission.

**Incorporation and assurance if accepted.** Refine only the
[Kybernetes interface and control contract](../../../continuum/strategy/capability/ab05af1086b44ee3a866ff1beff76a5a.md#kybernetes-interfaces)
and [Themis reporting responsibility](../../../continuum/application/application-component/899d34ec491948b68aad09e507dea6d1.md).
Preserve AX-07 enforcement, AX-14 separation of report and decision,
AX-15 uncertainty and AX-17 explicit authority. No new transport, privilege
model, timeout regime or change to 1.1.46 decisions.

Trace through [BL-0015 000.003](../../../backlog/BacklogItem-0015-Kleio-Initial-Implementation.v000.003.md)
AC-8/10/11/13, BL-0014 K01/K03/K10, the [Kybernetes](../../../testing/plans/kybernetes-test-plan.v000.004.md),
[Themis](../../../testing/plans/themis-test-plan.md) and [Kleio](../../../testing/plans/kleio-test-plan.v000.003.md)
plans. Reconcile dictionaries, registry, explicit grants, standalone sender,
receiver, original cause storage and notifications together. Test inverse
grants and OAM isolation, forged, wrong-scope, stale and revoked reporting,
signal and reply loss, restart, concurrent replay, conflicting identity,
fresh reassertion, failover, actual host denial and governed restoration.
Distinguish local and authoritative faults from qualified pair loss.
Retain software-0.0.2 history and the software-0.0.3 prerequisites.

**Disposition and application.** Mark Hunter accepted DR-1 as proposed.
Reuse the existing governed control-plane, authorisation, temporal and
reconciliation mechanisms.
The [application Report](../../evidence/1.1.47/001/after/ai-agent-reports/20261221T072646Z-incorporate-signal.md)
records incorporation of the [reporting privilege](../../../continuum/application/application-component/899d34ec491948b68aad09e507dea6d1.md#integrity-reporting-authority)
and [control-plane contract](../../../continuum/strategy/capability/ab05af1086b44ee3a866ff1beff76a5a.md#themis-integrity-reporting).
Validation, manifest, XSD, references and deterministic projection passed
at unchanged root 1.1.46. Only these two projected elements differ.
No runtime signal implementation or distributed conformance claimed.

<a id="dr-2"></a>
## DR-2 — Bounded Minutiae

The group covers the linked Task, bounded input inventory, preparation
[Report](../../evidence/1.1.47/001/after/ai-agent-reports/20261221T072048Z-themis-integrity-reporting.md) and link checks. The original system entry time for the direction
and its clarification was unavailable. One Task retains both texts and an
unresolved event and prefix. Mark Hunter acknowledged this
limitation for this iteration alone. No inherited exception, software
provenance treatment or substantive approval follows.

Minutiae-Accepted: Yes

Comment: Yes, accept the bounded Minutiae and limitation for 1.1.47/001 only

The subsequent application Task also has an unavailable issuance time.
[Provenance check](../../evidence/1.1.47/001/after/application-provenance.json)
records both unresolved times. Both were explicitly acknowledged at whole-HCRL confirmation.

### Whole-HCRL confirmation and mechanical closure authority

Mark Hunter, Solution Architect, confirmed the [incorporated result](../../evidence/1.1.47/001/before/confirmed.md.txt)
and gave the following direction in the review interaction.

> Confirm the result and both timestamp limitations for 1.1.47/001 only
>
> Confirm the incorporated result and accept both disclosed timestamp limitations for HCRL 1.1.47/001.
>
> Authorise allocation, publication, verification, completion and registration of Architecture 1.1.47 and its HCRL.
>
> Upon successful closure verification, immediately resume autonomous BL-0015 implementation, including K10.
>
> No further Solution Architect confirmation is required for these authorised closure activities unless verification fails or a substantive deviation from the accepted architecture is identified.
>
> Existing Git restrictions remain applicable.
>
> Proceed.

### Registration

One allocation from 1.1.46. [Publication Report](../../evidence/1.1.47/001/after/ai-agent-reports/20261221T073128Z-signal-publication.md)
and [correspondence](../../evidence/1.1.47/001/after/release-1.1.47/correspondence.txt)
verify the [exchange XML](../../archimate/published/1.1.47/Harmonia-Architecture.xml),
[reader](../../../documentation/continuum-manifest/published/1.1.47/continuum.html)
and [RAD PDF](../../../documentation/continuum-rad/published/1.1.47/continuum-rad.pdf).
Only the root release value differs from the confirmed projection. Both
canonical identities are unchanged. Schema, references, 3,208 links,
publication checks, DOM smoke and four mutation tests passed. Retain
32 PDF overfull warnings, 19 prior classification uncertainties and the
[two acknowledged time limitations](../../evidence/1.1.47/001/after/release-1.1.47/iteration-check.json).
No live Archi import, software acceptance or Git transition. BL-0015 retains
the complete K10 obligation.
