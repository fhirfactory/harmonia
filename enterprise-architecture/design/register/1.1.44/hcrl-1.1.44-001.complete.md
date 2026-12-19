<!-- Copyright (c) 2026 Mark Hunter. SPDX-License-Identifier: GPL-3.0-or-later -->

| Decision Review | Subject | Solution Architect Disposition | Comment |
| --- | --- | --- | --- |
| [DR-1](#dr-1) | Owner services, R1 transaction and technology | ACCEPT | Internal services, one local PostgreSQL transaction and existing canonical elements. Preserve owner boundaries and infrastructure obligations. |
| [DR-2](#dr-2) | Native evidence and reference priority | ACCEPT WITH QUALIFICATIONS | Require demonstrably protected, retrievable and governed exact history. Bindings accepted and incorporated. Independent FHIR R5 instance validation is mandatory. |
| [DR-3](#dr-3) | Parcel security and assignment authority | ACCEPT WITH QUALIFICATIONS | Require whole-parcel SecurityMetadata, pre-dispatch binding and persistence-boundary verification. Exact security bindings accepted and incorporated. |
| [DR-4](#dr-4) | Mnemosyne scope and search horizon | ACCEPT | Preserve R1 IU tiers and authority boundaries. Retain the HAPI JPA proof of concept before implementation. Defer optional governed search design to R2. |
| [DR-5](#dr-5) | Corrective increment and verification | ACCEPT WITH QUALIFICATIONS | Accept corrective Increment 1, BL-0015 000.002 and the Test Plan amendment under DR-2 and DR-3. Separate assignment required. Release preservation is under separate governance review in 1.1.45/001. |
| [DR-6](#dr-6) | Bounded Minutiae | ACCEPT | Minutiae-Accepted: Yes · reported mechanical verification only. All limits and material qualifications remain. |

# HCRL · Context and Value Persistence

**Complete · Architecture [1.1.43](../1.1.43/hcrl-1.1.43-001.complete.md) → 1.1.44 · 001 · 19 December 2026**

The Solution Architect [accepted the exact result and authorised Stage A closure](../../evidence/1.1.44/001/before/ai-agent-tasks/20261219T084337Z-architecture-closure.md)
at 2026-12-19T08:43:37.116Z. This instruction corrects the stage terminology
in the [closure request][closure]. Stage B means Junie's corrective Increment 1
implementation and remains unauthorised. No software or Git transition occurred.

The [pending record](../../review/1.1.44/hcrl-1.1.44-001.pending.md) remains
unchanged at SHA-256 `429ee7984d6ee25cda06936a5f66fcddf839e2f7ba891a380bbd5c741b9dbc1c`.
Its proposals, earlier questions and conditions below preserve the review history.
The final application statements and attributable dispositions govern the result.

The Solution Architect [confirmed the Stage A boundary](../../evidence/1.1.44/001/before/ai-agent-tasks/20261219T073559Z-stage-a-boundary-confirmation.md)
after the original Report. This resolves its boundary question only. Stage B
remains explicitly unauthorised. DR-1, DR-4 and DR-6 are accepted. DR-2, DR-3 and DR-5 are accepted with qualifications.
The Solution Architect [confirmed all six dispositions at 2026-12-19T08:31:03.481Z](../../evidence/1.1.44/001/before/ai-agent-tasks/20261219T083103Z-summary-confirmation-and-binding-investigation.md).
The [whole-HCRL disposition summary](../../evidence/1.1.44/001/after/disposition-summary.md)
stands without reconfirmation. The Solution Architect [accepted all five binding
recommendations](../../evidence/1.1.44/001/before/ai-agent-tasks/20261219T083648Z-binding-disposition.md)
at 2026-12-19T08:36:48.966Z. See the [analysis](../../evidence/1.1.44/001/after/binding-recommendations.md),
[source checks](../../evidence/1.1.44/001/after/binding-source-checks.json)
and [investigation Report](../../evidence/1.1.44/001/after/ai-agent-reports/20261219T083557Z-binding-investigation.md).
The [exact vocabulary][vocab] and [resulting candidate][bound] were approved. Candidate SHA-256
`921bd4e60d7fedaa00dabc520b2a745b64110280b886f98f58d732a2f260843d`.
The superseded [first candidate][patch] remains available
(SHA-256 `194a9d41e24dc5bda3f509bee2ec461bfdf37749686b04ba1f717e1e27e01b52`).
The [Stage A Task][task] attributes design direction to the Solution Architect.
It qualifies [Draft 000.001][draft] without accepting this result.
[Architecture Review][review] and [correspondence][mapping] identify the source
at 7aa6808758c71f74383a5aed5e46ce344b3ba990 and the isolated proposal.
All five [accepted canonical results](../../evidence/1.1.44/001/after/bound/mapping.json)
match their proposed hashes. The retained candidate wording in source attribution
describes the original proposal. This register establishes acceptance.

<a id="dr-1"></a>
## DR-1 — Owner services, R1 transaction and technology

**Stage A result.** Applied the two owner-local persistence responsibilities and atomic R1 PostgreSQL contract. No additional service, identity, partitioning or deployment allocation.

**Review history**


D-01–03 and D-06–07. Confirm distinct internal Context and Value services in
each owner, with relational PostgreSQL selectors and separately bound immutable
BYTEA in one local transaction. Preserve global uniqueness, complete original
assertion comparison, immutable children, verified exact replay and indeterminate
commit reconciliation. No shared authority, partition scheme or new deployment.
Kleio alone owns the audit store on the established core pair. Retain
[1.1.29 DR-2–4](../../register/1.1.29/hcrl-1.1.29-001.complete.md#dr-2)
including journal limits, halt, direct capture and separate work recovery.
The candidate uses existing owner elements. Confirm no independent service
identities or technology allocation beyond these scoped contracts.

**Solution Architect disposition · ACCEPT** · [Issued 2026-12-19T07:37:21.585Z](../../evidence/1.1.44/001/before/ai-agent-tasks/20261219T073721Z-dr-1-disposition.md)

> Context and Value Persistence are distinct logical services realised internally within each owning subsystem, not a new subsystem or independently deployed persistence service.
>
> Accept relational PostgreSQL Context persistence and immutable BYTEA Value persistence, with atomicity across both within a single local PostgreSQL transaction.
>
> Preserve existing ownership, integrity, replay, reconciliation, recovery and infrastructure obligations. No additional service identities, shared persistence authority, partitioning strategy or deployment allocation are authorised.
>
> Reuse of existing canonical architectural elements is accepted.

<a id="dr-2"></a>
## DR-2 — Native evidence and reference priority

**Stage A result.** Incorporated the exact Capture and CapturedContent entries at version 000.001, Device and detector attribution, both timestamps, replay and conditional reference paths. Independent native instance validation remains required before software acceptance.

**Review history**


D-04. Confirm the 1.1.43 DR-3 native immutable capture obligation across
decomposition. Prefer authorised exact protected longitudinal history whenever
guaranteed, including for inline submissions. Otherwise retain necessary verified
bytes once or withhold success. The payload detail has required coded type and
one base64Binary value reconstructed from decoded bytes. Preserve positions,
all native facts, payload-only checksum and additional protected evidence.
Resolve or explicitly defer the detail CodeableConcept system, code and version,
event coding, attribution and time mapping and reference-only linkage. No
authority for DICOM 110100 as payload type was established. Block dependent
implementation pending binding and require independent R5 validation.

**Solution Architect disposition · ACCEPT WITH QUALIFICATIONS** · [Issued 2026-12-19T07:38:11.718Z](../../evidence/1.1.44/001/before/ai-agent-tasks/20261219T073811Z-dr-2-disposition.md)

> Accept the reference-first persistence strategy, conditional retention of exact captured bytes, native FHIR R5 AuditEvent reconstruction, payload-only checksum and preservation of complete native evidence.
>
> Reference-only persistence shall satisfy the audit obligation only where the exact referenced historical information is demonstrably protected, retrievable and governed.
>
> The payload detail coding, event coding, attribution and time mapping, and reference-only linkage remain unresolved semantic bindings. No authority is granted to infer or invent these bindings, including the proposed use of DICOM 110100.
>
> Require explicit resolution and Solution Architect acceptance of these bindings before dependent implementation is authorised.
>
> Independent FHIR R5 instance conformance validation remains a mandatory implementation verification obligation.

**Implementation gate.** The qualification governs the original proposal above.
Deferral leaves dependent implementation blocked. DICOM 110100 remains
unapproved for both event and payload detail coding.

**Earlier proposal, subsequently accepted.** Distinguish the capture event from
the exact payload detail using separate governed Codings. Neither exact entry
was established. Represent verified software participation and detection by
logical Device references, without presuming the last hop observed capture.
Map occurrence to original capture and recorded to first successful database
recording. Use a version-specific historical reference or a protected Kleio
evidence identifier bound to demonstrably recoverable exact history.

**Binding disposition · ACCEPT.** The [issued direction][binding] accepts
both meanings, logical Device with full version-qualified component identity,
actual detector, occurredDateTime and recorded mappings with exact replay,
and both historical linkage alternatives subject to the stated guarantees.
The [candidate][bound] implements this in the Kleio contract and proposes
Capture and CapturedContent under urn:harmonia:calliope:audit-evidence
edition 000.001. Independent R5 verification remains mandatory.

<a id="dr-3"></a>
## DR-3 — Parcel security and assignment authority

**Stage A result.** Incorporated both approved version-qualified Topics and native mappings in Calliope, whole-parcel requirements in AuditParcel and assignment, verification and import restrictions in Themis. No production permission follows from vocabulary membership.

**Review history**


D-05. Explicitly amend 1.1.43 DR-1's seven-attribute model with a required
eighth SecurityMetadata set. Confirm reuse of concrete version-qualified
requirement Topics, mandatory AuditCompartment, conditional Themis-authorised
AssuranceCompartment and separate preserved source markings. Govern metadata,
bytes, evidence, projections and disclosure independently. Confirm the proposed
pre-dispatch binding point. Identify the trusted assigner, applicable trigger
and verification policy, exact compartment vocabulary and native security-label
mapping or give explicit deferred treatment with dependent use blocked.
IU change authority and implementation types cannot decide these questions.

**Solution Architect disposition · ACCEPT WITH QUALIFICATIONS** · [Issued 2026-12-19T07:39:16.808Z](../../evidence/1.1.44/001/before/ai-agent-tasks/20261219T073916Z-dr-3-disposition.md)

> Accept the explicit amendment to Architecture 1.1.43 DR-1 introducing SecurityMetadata as the eighth required AuditParcel attribute.
>
> Security governance applies to the complete AuditParcel, including Context, Value, associated evidence and derived projections. Physical decomposition shall not weaken the security obligations applicable to any constituent.
>
> Accept mandatory AuditCompartment membership, conditional Themis-authorised AssuranceCompartment membership, independent preservation of source security markings and reuse of governed, concrete, version-qualified Topics.
>
> Accept pre-dispatch security binding and persistence-boundary verification as architectural requirements.
>
> Distinguish security assignment authority, security marking assignment and enforcement responsibilities.
>
> The exact compartment vocabulary, trusted assigner, assignment triggers, verification policy and native FHIR security-label mapping require explicit resolution and Solution Architect acceptance before dependent implementation is authorised.
>
> No authority is granted to infer these bindings from existing InformationUnit implementation types or to introduce ungoverned vocabulary.

**Incorporation and implementation conditions.** At incorporation, make both
checkpoints explicit and distinguish who authorises assignment, who assigns
the markings and who enforces them. The reviewed patch remains unchanged.
No assigner or vocabulary is selected here. Deferral keeps dependent
implementation blocked until the Solution Architect accepts the resolved bindings.

**Earlier proposal, subsequently accepted.** Use versioned Information.Compartments
entries and approved whole-event security Codings distinct from source labels.
Exact entries and mappings remain open. Under Themis policy the Agent would
assign before dispatch and Central would independently verify. Require a
positive governed assurance designation and permission for dual membership.
Unknown requirements block confirmation. Limit initial assignment by Central
to essential journal import without a bound parcel and with verified original
facts. No policy grants or vocabulary allocations follow from this proposal.

**Binding disposition · ACCEPT.** The [issued direction][binding] accepts
Themis authority, Agent assignment before dispatch, Satellite preservation,
Central verification and the stated triggers. Essential journal import may
never replace or reinterpret a bound assertion. Calliope now proposes the
two concrete [Information.Compartments entries][vocab] and same-code
meta.security mappings under urn:harmonia:calliope:information-compartments
edition 000.001. Entity labels and full source restrictions remain separate.
No production grant follows.

<a id="dr-4"></a>
## DR-4 — Mnemosyne scope and search horizon

**Stage A result.** Applied the R1 IU refinement within existing tiers. Retained Mneme separation, the HAPI JPA proof prerequisite and optional R2 search deferrals.

**Review history**


D-03, D-08 and D-09. Confirm the R1 IU provider constraint within existing
[1.1.23](../../register/1.1.23/hcrl-1.1.23-001.complete.md) tiers and
[1.1.25](../../register/1.1.25/hcrl-1.1.25-001.complete.md) representation,
version and historical guarantees. Preserve Mneme active access and Mnemosyne
durable progression. No extension of the core HA allocation. Retain a separate
HAPI JPA evaluation before Mnemosyne implementation. R1 relational retrieval
remains sufficient for this pattern. R2 specialised search is optional, derived,
rebuildable and governed. Defer product, ingestion and topology selection.

**Solution Architect disposition · ACCEPT** · [Issued 2026-12-19T07:40:27.922Z](../../evidence/1.1.44/001/before/ai-agent-tasks/20261219T074027Z-dr-4-disposition.md)

> Accept the application of the Context and Value Persistence architectural pattern to Mnemosyne within the existing R1 InformationUnit persistence tiers, representation, versioning and historical guarantees.
>
> Preserve the established distinction between Mneme active InformationUnit access and Mnemosyne durable InformationUnit progression.
>
> No extension of the existing core HA infrastructure allocation or premature Mnemosyne implementation is authorised.
>
> Retain the separate HAPI JPA proof-of-concept before Mnemosyne implementation.
>
> Accept relational Context retrieval as sufficient for this R1 persistence pattern.
>
> R2 specialised search capabilities shall be optional, derived, rebuildable and security-governed. They shall not constitute an alternative authoritative information store or circumvent Themis governance.
>
> Defer search product selection, ingestion mechanisms and deployment topology to the appropriate R2 architectural review.

<a id="dr-5"></a>
## DR-5 — Corrective increment and verification

**Stage A result.** Finalised [BL-0015 000.002][bl] and [Kleio Test Plan 000.002](../../../testing/plans/kleio-test-plan.md). All 14 criteria and 298 vectors remain. No execution or waiver. Software provenance time gaps remain in software-0.0.3/001. The separate governance review may now be revalidated.

**Review history**


§§8–9. Review [BL-0015 revision 000.002][bl] and the [plan change][plan].
The 20-file engineering candidate replays exactly but lacks parcel markings,
relational selectors and native inline detail storage. Its public result
constructor permits a positive outcome without persistence time. Preserve the
original candidate and correct these under separate authority before Increment 2.
Keep all eight refinements, six overloads, AC-1–13, K01/K03 before reliance,
K12/K13 and both deployed 0.0.3 System witnesses. Preserve the separate
ArchiMate presentation deferral. No software assignment, test waiver or acceptance.
The [Increment 1 Report][prior] production time and separate follow-up entry
time are unavailable. Require Solution Architect treatment in the originating
software boundary before its closure. No time is inferred here.

**Solution Architect disposition · ACCEPT WITH QUALIFICATIONS** · [Issued 2026-12-19T07:42:05.764Z](../../evidence/1.1.44/001/before/ai-agent-tasks/20261219T074205Z-dr-5-disposition.md)

> Accept the corrective Increment 1 scope and proposed BL-0015 revision 000.002, subject to resolution of the outstanding semantic and security bindings established under DR-2 and DR-3.
>
> The existing Increment 1 implementation is an unaccepted engineering candidate. It may be modified, refactored or replaced as necessary. No preservation of superseded candidate source, intermediate changes or associated implementation evidence is required.
>
> Accept correction of the AuditParcel model, Context and Value persistence, native FHIR representation and AuditPersistenceResult persisted-time invariant.
>
> Preserve all eight Agent refinements, six overloads, AC-1–13, existing test vectors, K01/K03, K12/K13, both deployed software-0.0.3 System witnesses and the separate ArchiMate presentation deferral.
>
> Accept the addition of the 19 targeted test vectors and retain the incremental implementation and verification strategy. Deferred test execution does not constitute a test waiver.
>
> Retain formal Task and Report provenance in accordance with existing governance. Address unresolved timestamps within the originating software governance boundary.
>
> Corrective implementation requires a separate authorised software assignment following architecture closure and resolution of the applicable qualifications.
>
> No software acceptance, implementation authority or commencement of Increment 2 is granted by this disposition.

**Effect on the reviewed proposal.** This disposition supersedes the candidate
preservation wording above and in BL-0015 000.002, Context and Correct Increment 1
before advancing. Carry this qualification into backlog finalisation. Retain
BL-0015 000.001 as history. Future authorised corrective work may replace the
unaccepted implementation without retaining superseded source, intermediate
changes or associated implementation evidence. Preserve formal Tasks and Reports.
Resolve the missing times in software-0.0.3/001. No files were discarded.

**Implementation gate.** Require architecture closure, Solution Architect
acceptance of the resolved DR-2 and DR-3 bindings and a separate authorised
software assignment. All deferred verification obligations remain in force.

**Solution Architect clarification · ACCEPT WITH QUALIFICATIONS** · [Issued 2026-12-19T07:43:13.771Z](../../evidence/1.1.44/001/before/ai-agent-tasks/20261219T074313Z-dr-5-clarification.md)

> Accept the corrective Increment 1 scope, proposed BL-0015 revision 000.002 and Test Plan amendment, subject to resolution of the outstanding bindings established under DR-2 and DR-3.
>
> All software implementation and associated engineering artefacts remain mutable until formally released as part of software-x.x.x.
>
> There is no requirement to preserve superseded candidate implementations, intermediate changes, test results or associated engineering evidence.
>
> Preserve the established architectural requirements, acceptance criteria and verification obligations, including the incremental implementation strategy and existing deferrals.
>
> The formal software release constitutes the preservation boundary.
>
> Corrective implementation requires a separately authorised software assignment. No implementation authority, software release acceptance or commencement of Increment 2 is granted by this disposition.

**Effect on DR-5.** The clarification expressly includes the Test Plan amendment
and extends the preservation direction to superseded engineering artefacts and
test results. The formal software release is the preservation boundary for
the released implementation. Keep the existing acceptance criteria, incremental
verification strategy and deferrals. No implementation or disposal occurred.

**Earlier scope question under AGENTS.md §1.5.** The
[Software Development Praxis](../../../governance/software-development-praxis.md)
§§4, 6 and 7 require exact submitted candidate correspondence, review history
and verification evidence before release, including after corrections.
[Architecture Change Provenance](../../../governance/architecture-change-provenance.md#representation-and-recovery)
also protects required evidence. The isolated Increment 1 work has no submitted
software HCRL. Confirm whether the direction applies only to superseded
engineering material outside those retention duties or whether a governance
change is intended. Preserve required records pending disposition. No waiver
of formal Task and Report provenance or authority to discard records is inferred.

**Subsequent direction.** The Solution Architect selected a separate
[governance review](../../review/1.1.45/hcrl-1.1.45-001.pending.md). Its dispositions
are recorded and its incorporation is on hold until 1.1.44/001 completes.
This resolves the routing question. No governance amendment or disposal
authority is imported into this review. Current retention rules continue to apply.

**Candidate alignment.** [BL-0015 000.002 delta](../../evidence/1.1.44/001/after/bound/backlog.patch)
and [plan amendment](../../evidence/1.1.44/001/after/bound/test-plan-amendment.md)
carry the bindings into AC-14 and required subcases within the same 19 vectors.
The previous software Report remains attributable. The current implementation
may be replaced under a separate assignment. No historical AC or vector changed.

<a id="dr-6"></a>
## DR-6 — Bounded Minutiae

**Stage A result.** Verified the exact source hashes and published 1.1.44 once against 1.1.43.
[ArchiMate XML](../../archimate/published/1.1.44/Harmonia-Architecture.xml),
[reader](../../../documentation/continuum-manifest/published/1.1.44/continuum.html)
and [RAD](../../../documentation/continuum-rad/published/1.1.44/continuum-rad.pdf)
passed [release checks](../../evidence/1.1.44/001/after/release-1.1.44/validation.json).
[Correspondence](../../evidence/1.1.44/001/after/release-1.1.44/correspondence.json)
preserves all 6,565 elements, 9,427 relationships and 1,304 Views. Candidate
XML differs only by the root release property. The [closure Report](../../evidence/1.1.44/001/after/ai-agent-reports/20261219T084628Z-stage-a-closure.md)
records limits and actual Git state.

**Review history**


**Solution Architect disposition · ACCEPT** · [Issued 2026-12-19T08:29:03.811Z](../../evidence/1.1.44/001/before/ai-agent-tasks/20261219T082903Z-dr-6-and-whole-hcrl-review.md)

Minutiae-Accepted: Yes

Comment: Accept the bounded Minutiae and reported mechanical verification.

> The recorded verification limitations remain applicable. No unperformed verification is deemed complete, and no material architectural qualification is waived.

The original verification covered only evidence placement, hashes, links and reproducibility records as Minutiae.
The [verification record][checks] supports the material DRs. Validation,
offline XSD and references passed. All 6,565 elements, 9,427 relationships
and 1,304 Views survived. Only five element descriptions changed in XML.
Both builds matched on all 18 generated XML, reader and RAD source files.
[XML][xml] · [Reader][reader] · [RAD][rad] display the unchanged 1.1.43
authority. No real Archi transport, software run, human acceptance or final
release verification is asserted. Recheck the exact incorporated result and
obtain whole-HCRL confirmation before closure.

[task]: ../../evidence/1.1.44/001/before/ai-agent-tasks/20261219T065849Z-stage-a.md
[draft]: ../../evidence/1.1.44/001/before/review-inputs/DRP-Harmonia-Context-and-Value-Persistence.Draft.000.001.md

**Subsequent verification.** [Exact result checks][closure] cover the revised
five-element candidate, replay, projections, identity and plan. Limitations
stand. No release or software verification is inferred.

[binding]: ../../evidence/1.1.44/001/before/ai-agent-tasks/20261219T083648Z-binding-disposition.md
[bound]: ../../evidence/1.1.44/001/after/bound/candidate.patch
[vocab]: ../../evidence/1.1.44/001/after/bound/vocabulary.md
[closure]: ../../evidence/1.1.44/001/after/bound/closure.md
[patch]: ../../evidence/1.1.44/001/after/candidate.patch
[review]: ../../evidence/1.1.44/001/after/review.md
[mapping]: ../../evidence/1.1.44/001/after/mapping.json
[checks]: ../../evidence/1.1.44/001/after/verification.md
[xml]: ../../evidence/1.1.44/001/after/manifest/Harmonia-Architecture.xml
[reader]: ../../evidence/1.1.44/001/after/manifest/continuum.html
[rad]: ../../evidence/1.1.44/001/after/rad/continuum-rad.pdf
[bl]: ../../../backlog/BacklogItem-0015-Kleio-Initial-Implementation.v000.002.md
[plan]: ../../evidence/1.1.44/001/after/test-plan-amendment.md
[prior]: ../../evidence/software-0.0.3/001/after/ai-agent-reports/UNRESOLVED-bl-0015-increment-1-report.md

[Stage A Report](../../evidence/1.1.44/001/after/ai-agent-reports/20261219T071005Z-stage-a.md) ·
[Closure iteration check](../../evidence/1.1.44/001/after/release-1.1.44/iteration-check.json) ·
[Hash inventory](../../evidence/1.1.44/001/after/SHA256SUMS)

[Disposition review Report](../../evidence/1.1.44/001/after/ai-agent-reports/20261219T083020Z-whole-hcrl-disposition-review.md)

[Exact binding candidate Report](../../evidence/1.1.44/001/after/ai-agent-reports/20261219T084117Z-exact-binding-candidate.md)
