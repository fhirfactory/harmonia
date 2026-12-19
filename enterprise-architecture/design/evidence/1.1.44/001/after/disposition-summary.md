<!-- Copyright (c) 2026 Mark Hunter. SPDX-License-Identifier: GPL-3.0-or-later -->

# Context and Value Persistence · Whole-HCRL disposition summary

**1.1.44/001 · Stage A · returned for Solution Architect review**

All six dispositions are recorded in the [pending HCRL][hcrl].
The [latest direction][task] accepts the bounded mechanical evidence and
requires review before incorporation or publication. Stage B remains unauthorised.
Architecture 1.1.43 remains current. No whole-result confirmation has been given.

**Review requested.** Confirm that the summary reflects the intended scope and
identify or adjudicate the bindings below. Where a decision remains open, retain
the explicit restriction on dependent implementation. Neither the decision
table nor a successful validation run establishes an approved binding.

## Decisions and consequences

| Decision | Disposition | Governing outcome |
| --- | --- | --- |
| [DR-1][d1] | ACCEPT | Each owner realises Context and Value internally. Relational PostgreSQL Context and immutable BYTEA Value share one local transaction. Preserve ownership, integrity, global identity, replay, reconciliation and recovery. Reuse the existing elements. No new service identity, shared authority, partitioning strategy or deployment allocation. |
| [DR-2][d2] | ACCEPT WITH QUALIFICATIONS | Prefer demonstrably protected, retrievable, governed exact historical information, even for an inline submission. Otherwise retain necessary verified bytes once or withhold confirmation. Preserve complete native R5 AuditEvent reconstruction, evidence and payload-only checksum. Semantic decisions remain open. Independent R5 instance conformance validation is mandatory. |
| [DR-3][d3] | ACCEPT WITH QUALIFICATIONS | Add SecurityMetadata as the eighth required AuditParcel attribute. Protect the entire parcel, Context, Value, evidence and projections. Bind before dispatch and verify at persistence. Preserve source markings separately. Audit membership is mandatory. Assurance membership is conditional and requires Themis authorisation. Security bindings remain open. |
| [DR-4][d4] | ACCEPT | Apply the pattern within existing Mnemosyne R1 IU tiers, representation, versioning and history. Mneme handles active access and Mnemosyne durable progression. No core HA extension. Retain the separate HAPI JPA proof of concept before implementation. Relational retrieval suffices for R1. Optional R2 search is derived, rebuildable and subject to Themis. Product, ingestion and topology await R2 review. |
| [DR-5][d5] | ACCEPT WITH QUALIFICATIONS | Corrective Increment 1, [BL-0015 000.002][bl] and the [Test Plan amendment][plan] depend on DR-2 and DR-3 resolution. Preserve the incremental sequence. Correct the parcel, storage, native representation and public result constructor's persisted-time invariant. Architecture closure and a separate authorised software assignment are required. No software acceptance or Increment 2. |
| [DR-6][d6] | ACCEPT | Minutiae-Accepted: Yes. Evidence placement, hashes, links, reproducibility and reported mechanical verification only. All verification limits and material qualifications remain. |

## DR-2 · Semantic decisions requiring explicit acceptance

| Decision | What the Solution Architect still needs to establish |
| --- | --- |
| Payload detail coding | Specify the governed coding system, code and version policy for the payload-bearing AuditEvent.entity.detail.type CodeableConcept and how to identify that detail among other entities and details. |
| Event coding | Select the governed AuditEvent.code coding for capture of point-in-time information. Distinguish capture from any underlying subject action. DICOM 110100 has no approval for either coding. |
| Attribution | Define the trusted facts and field correspondence for agent.who, source.observer and applicable participation, including an audited identity when present, the authenticated producer and the capture authority. Cover system observations without an audited human. |
| Time mapping | Define the source, meaning and precision of recorded and any applicable occurrence time. Keep subject time, original capture, database persistence and confirmed commit distinct. A database clock sample does not prove the commit instant. |
| Reference-only linkage | Specify how the native event links to the exact historical identity and revision, temporal context, checksum and any protected supporting evidence. Establish what demonstrates authorised retrieval, replacement protection and retention for the full audit obligation. |

**Already established.** For locally retained payloads, detail.value[x] uses
base64Binary. Store the decoded bytes once as BYTEA and reconstruct
valueBase64Binary in FHIR JSON. Preserve entity and detail positions and the
full native resource. Compute auditChecksum over actual payload bytes,
including resolved bytes for references. Neither a mutable locator nor its
digest proves historical evidence. Independent validation of reconstructed
R5 instances is a later implementation obligation. Parsing alone is insufficient.

## DR-3 · Security decisions requiring explicit acceptance

| Decision | What the Solution Architect still needs to establish |
| --- | --- |
| Compartment vocabulary | Identify the governed concrete Topic paths and complete entry versions for AuditCompartment and AssuranceCompartment. The descriptive names do not supply those values. |
| Assignment authority and trusted assigner | Identify who may authorise assignment under Themis, which trusted actor actually applies the markings, and which actors independently enforce them. Define the trusted basis for IU revision and IU-less cases. |
| Assignment triggers | Specify when the additional Assurance membership is required and how that requirement and Themis authorisation are established. Preserve mandatory Audit membership and source markings independently. |
| Verification policy | Define the checks, trusted evidence and responsible enforcers before dispatch and at persistence, including replay and conflicts. Missing, downgraded, substituted or unverifiable mandatory markings cannot support confirmation. |
| Native security labels | Define the correspondence, if applicable, between parcel requirements, source markings and native R5 security labels. Specify coding, placement and preservation through reconstruction and derived projections without granting access through a label. |

**Already established.** Concrete version-qualified requirements apply across
physical decomposition. Themis governs operations, including metadata access,
payload retrieval and disclosure. Assignment authority, the act of assigning
markings and enforcement are separate responsibilities. Existing IU types,
producer assertions, credentials and masks cannot determine the missing bindings.

## What still needs attention

* **Candidate reconciliation.** The [reviewed patch][patch] and [mapping][map]
  remain unchanged. The patch leaves detail coding open and states pre-dispatch
  binding. At any later authorised incorporation, carry all DR-2 restrictions
  into the result and make the DR-3 persistence checkpoint and responsibility
  distinctions explicit. Revalidate the exact resulting text and projections
  before seeking whole-result confirmation. No codes, Topics or assigner have
  been selected in this summary.
* **Software scope.** Preserve all eight Agent refinements, six overloads,
  AC-1–13 and the additional AC-14. Retain all 279 predecessor vectors and 19
  additions. Keep K01/K03 before reliance, K12/K13, THEMIS-AUDIT-0003 and
  LOGGING-SYSTEM-0003 at software 0.0.3 and the separate ArchiMate presentation
  deferral. Deferred execution grants no waiver. Address missing Increment 1
  Report and follow-up times in software-0.0.3/001.
* **Retention.** The DR-5 clarification supersedes the proposal's preservation
  wording. Reconcile it when finalising the backlog. The [separate governance
  review][gov] has recorded dispositions and awaits 1.1.44/001 completion
  before incorporation. Its amendments are not in force. No evidence disposal
  or change to current governance follows here.
* **Verification.** The [verification record][checks] reports canonical,
  offline schema and reference checks, three focused tests, link checks,
  reader smoke testing, RAD compilation and matching replay of 18 generated
  files. All 6,565 elements, 9,427 relationships and 1,304 Views survived.
  The XML self-comparison did not exercise Archi. Actual Archi transport and
  human structural review, the full tooling suite, independent historical
  workspace verification, exhaustive visual review, PDF binary reproducibility,
  release gates, independent R5 validation and software and deployed campaigns
  remain unperformed in Stage A. The 32 PDF overfull box warnings and 22
  inherited absolute reader references remain recorded.

[hcrl]: ../../../../review/1.1.44/hcrl-1.1.44-001.pending.md
[d1]: ../../../../review/1.1.44/hcrl-1.1.44-001.pending.md#dr-1
[d2]: ../../../../review/1.1.44/hcrl-1.1.44-001.pending.md#dr-2
[d3]: ../../../../review/1.1.44/hcrl-1.1.44-001.pending.md#dr-3
[d4]: ../../../../review/1.1.44/hcrl-1.1.44-001.pending.md#dr-4
[d5]: ../../../../review/1.1.44/hcrl-1.1.44-001.pending.md#dr-5
[d6]: ../../../../review/1.1.44/hcrl-1.1.44-001.pending.md#dr-6
[task]: ../before/ai-agent-tasks/20261219T082903Z-dr-6-and-whole-hcrl-review.md
[bl]: ../../../../../backlog/BacklogItem-0015-Kleio-Initial-Implementation.v000.002.md
[plan]: test-plan-amendment.md
[patch]: candidate.patch
[map]: mapping.json
[checks]: verification.md
[gov]: ../../../../review/1.1.45/hcrl-1.1.45-001.pending.md
