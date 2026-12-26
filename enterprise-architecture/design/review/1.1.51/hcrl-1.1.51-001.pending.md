<!-- Copyright (c) 2026 Mark Hunter. SPDX-License-Identifier: GPL-3.0-or-later -->

| Decision Review | Subject | Solution Architect Disposition | Comment |
| --- | --- | --- | --- |
| [DR-1](#dr-1) | Topic identification | Engineering direction given | Canonical incorporation pending |
| [DR-2](#dr-2) | Harmonia UUID text | Prospective convention adopted | Includes InformationUnit Topics |
| [DR-2.01](#dr-2-01) | Compatibility | Pending | Required before implementation |
| [DR-2.02](#dr-2-02) | Transition | Pending | Required before implementation |
| [DR-3](#dr-3) | Bounded Minutiae | Pending | Provenance only |

# Pending Architecture review · prospective 1.1.51/001

[Registered 1.1.50](../../register/1.1.50/hcrl-1.1.50-001.complete.md) remains authoritative.
[Mark Hunter's direction](../../evidence/1.1.51/001/before/ai-agent-tasks/unresolved-bl-0016-2a-reconciliation.md)
is linked to [software DR-5](../software-0.0.4/hcrl-software-0.0.4-001.pending.md#dr-5).
This review proposes wording for formal incorporation. No release allocated.

<a id="dr-1"></a>
## DR-1 — Topic identification

Proposed addition to [Topic runtime identity](../../../continuum/application/data-object/9e2ffa9b4a1d4422a33c2a4bbcfc86ef.md#runtime-identity-and-entry-structure)
reflecting the [Implementation Guide](../../../implementation/Harmonia-Implementation-Guide-Philosophy.md#topic-identification) follows.

> Topic is the common identification type. The attribute name establishes its semantic role.
> RDN composition determines identifying context and granularity. An instance may reuse
> concept entries and add Site, Platform or instance UUID context. Each owning contract
> sets its path structure. No universal composition or ordering applies. Use TopicMask for
> matching. Do not add a subtype, compound key or supplementary attribute merely to express
> a role that Topic already represents.

AX-14 preserves distinct meanings and existing ordered path equality. An opaque UUID value
in an entry adds no UUID property to Topic. Preserve the [Calliope](../../../continuum/application/application-component/466ad8f75a954c0581b5bba090443849.md#mechane-foundation)
component reference, independent Role and specific two-entry activity contract.
Generic heartbeat data requires no architecture change. The owner already supplies context.

<a id="dr-2"></a>
## DR-2 — Harmonia UUID text

**Solution Architect disposition.** [Mark Hunter's clarification](../../evidence/1.1.51/001/before/ai-agent-tasks/unresolved-uuid-convention-disposition.md)
adopts unpadded Base64url prospectively across Harmonia, including InformationUnit
Topic designations. Preserve existing identifiers unchanged. Formal incorporation
remains pending. Both decisions below are required before implementation.

> Preserve the 128 UUID bits in standard byte order. Use 22 case-sensitive Base64url
> characters without padding. Require 16 decoded octets and exact canonical re-encoding.
> Conversion belongs to the owner outside Topic. Native UUID identity is unchanged.

[Reconciliation Report](../../evidence/1.1.51/001/after/ai-agent-reports/20261226T004313Z-bl-0016-2a-reconciliation.md).
The [Topic](../../../continuum/application/data-object/9e2ffa9b4a1d4422a33c2a4bbcfc86ef.md),
[logical InformationUnit](../../../continuum/application/data-object/class/74ec609de1ae498fbf9d13e4ef8c6cbe.md)
and [business InformationUnit](../../../continuum/business/business-object/10284034c8534b639284386b064f2c54.md)
specify `harmonia.mneme.iu.<hex-string-of-compressed-uuid>`. Base64url cannot satisfy that
hexadecimal form in general. Reconcile all three descriptions together at incorporation.
The prospective unqualified designation is `harmonia.mneme.iu.<base64url-uuid>`.
The prior hexadecimal contract creates no permanent IU exception. Preserve the
independent IU UUID and the distinction between its identity and designation.
No migration, codec or identifier change belongs to 2A.

<a id="dr-2-01"></a>
### DR-2.01 — Compatibility

Before implementation explicitly adjudicate which consumers, stored references,
keys and interchange formats must read or match each representation. Address mixed
versions and externally prescribed syntax. Preserve exact Topic equality.
No implicit aliasing or widening of accepted formats is authorised.

<a id="dr-2-02"></a>
### DR-2.02 — Transition

Before implementation separately adjudicate when producers may emit the new form,
how reader readiness and mixed-version operation will be verified, and how rollback
will preserve issued identifiers. No cutover or rewrite is authorised.

<a id="dr-3"></a>
## DR-3 — Bounded Minutiae

The original instruction and DR-2 follow-up lack attributable entry times. Their events and prefixes require
separate treatment before closure. No earlier exception is extended.

[Disposition Report](../../evidence/1.1.51/001/after/ai-agent-reports/20261226T004439Z-uuid-convention-disposition.md).

Minutiae-Accepted: Pending
