<!-- Copyright (c) 2026 Mark Hunter. SPDX-License-Identifier: GPL-3.0-or-later -->

# Architecture Review · Context and Value Persistence

**Material proposal, Architecture 1.1.43 → prospective 1.1.44/001.**
The change extends an accepted information contract, constrains storage technology
and changes security and native representation obligations. The
[decision log](../../../../review/1.1.44/hcrl-1.1.44-001.pending.md)
owns disposition. Read the [unaltered proposal](../before/review-inputs/DRP-Harmonia-Context-and-Value-Persistence.Draft.000.001.md)
with the [issued direction](../before/ai-agent-tasks/20261219T065849Z-stage-a.md).
The patch is an isolated preview of intended text. Current standing labels describe
predecessor authority. No new assertion has been accepted. No source carrier retired.

## Starting point and verification boundary

The branch feature/BL-0015-Kleio-Implementation at
7aa6808758c71f74383a5aed5e46ce344b3ba990 contains the accepted
[1.1.43 transition](../../../../register/1.1.43/hcrl-1.1.43-001.complete.md)
from 1.1.42. The root version, register and publication agree. The Continuum
tree is 524131361e0cc22942d07e5226f15d7b8677949b.
The index matched HEAD. [Status](../before/status.txt) and [hashes](../before/orig.txt)
identify five modified and nineteen untracked files. No local 1.1.44 review,
register, evidence or publication was found. Praxis §1 identifies the operative
instruction and proposed iteration. The Stage A conditional proposal is the
basis for using this unused locator only. Boundary confirmation remains requested.
No reservation, release decision, software acceptance or application follows.

## Assertion correspondence

[Mapping](mapping.json) gives exact element IDs, paths, source sections and
before/after hashes. [Patch](candidate.patch) supplies every proposed edit.
The controls below remain unchanged unless listed as edits. References to
canonical files open the accepted source. Inspect proposed text in the
[reader](manifest/continuum.html) by searching the section titles in the mapping.

| Input | Proposed incorporation and governing constraint | Consequence |
| --- | --- | --- |
| §§1–2 D-01 | Kleio and Mnemosyne components each own the two internal services. [PersistenceService](../../../../../continuum/application/application-service/c050edfefe8b4d2b8892bc94b2d27a5c.md) already separates framework control and adapter execution. | AX-04/05/06/18. Preserve [1.1.23 DR-1–2](../../../../register/1.1.23/hcrl-1.1.23-001.complete.md) tiers, provider suitability, owner authority and Mneme active access. No shared engine authority, sixth tier, new endpoint, cross-owner database or native edge. |
| D-02 | Both owner sections constrain the R1 path to relational PostgreSQL and separate BYTEA structures in one transaction. [Core HA allocation](../../../../../continuum/strategy/capability/feature/5201fc52992d4eaba0cd2e8efbc2c3f2.md) covers the direct Kleio store. | DATA-001/007. The four foundational stores retain separate rights. No Mnemosyne placement on that pair. JSONB only for suitable contextual metadata. The two current Technology elements describe Infinispan caches. Neither is a PostgreSQL target. Keep the selection in the owner contracts without inventing a Technology identity or changing generic provider capability. |
| §3 D-03 | Kleio owns UUID, times, full origin, sequence-keyed repeated hops, optional classification, markings and payload binding. Mnemosyne owns durable IU history. [IU 1.1.25 DR-2–4](../../../../register/1.1.25/hcrl-1.1.25-001.complete.md) and [Topic 1.1.28 DR-1–4](../../../../register/1.1.28/hcrl-1.1.28-001.complete.md) govern distinct identities. | AX-14, DATA-005/006. A surrogate cannot erase solution case or Topic entry versions. Preserve coordinates, relationships, one representation, own Managed Revision, separate operational and native versions, transformation provenance and new IU on transformation. Preserve the portable large-binary reference exception. No parcel inheritance or prescribed table count. |
| §4 D-04 | Kleio component refines 1.1.43 DR-3. [AuditParcelContent](../../../../../continuum/application/data-object/17b8c41c04234f4c834de1fa6fce4591.md) and [InformationRepresentation](../../../../../continuum/application/data-object/b9891b88150840ada3daefdec6f26c35.md) already govern byte integrity, metadata and references. | AX-03/08. One immutable native resource remains authoritative. Reconstruct all facts, positions and typed values before disclosure. Additional protected facts remain bound independently. Preserve corrections as linked new events, independent access history and retention. No locator digest, guessed subject action or duplicated payload. |
| §5 D-05 | Amend AuditParcel and Calliope-Models, Themis adjudication and both owners. [IU Metadata](../../../../../continuum/application/data-object/c05b7e37278141488ecc90b9a9ef96eb.md) supplies concrete requirement Topic semantics. SEC-008, [compartment preservation](../../../../../continuum/motivation/constraint/6e963678cf6f4c3488c798d6afc3b910.md) and NFR-036 protect the boundary. | AX-07/14. Extend the seven attributes with one mandatory immutable set. Distinguish parcel, source, policy masks and operational credentials. Keep restrictions through routing, storage, backup, indexing and disclosure. Assignment authority and vocabulary remain open below. |
| §6 D-06 | Both owners commit atomically. Kleio compares the original assertion separately from transport enrichment. Mnemosyne retains governed version progression. | AX-10/15/16, DATA-005–008. Receipt, insert, durable effect and eligibility differ. Resolve uncertainty before credit or unsafe retry. An identical checksum cannot establish an identical assertion. Protect every relation and recover the bound revision together. |
| D-07 | Both owner contracts require selective Context reads, bounded access and durable identity. [Physical topology constraint](../../../../../continuum/motivation/constraint/eca9a99c2ad44a1ea7833d2b0c5a3e93.md) remains. | AX-10/11. Establish limits and query-specific indexes during detailed engineering. A time-partitioned unique key including time alone cannot enforce global UUID uniqueness across partitions. Require proof before partitioning. No partition, deduplication, archival deployment or cross-database commit now. |
| §7 D-08 | Both owners and Themis. DATA-002–004 require authoritative results independent of cache and bounded server-side filtering and paging. | The issued optional R2 direction qualifies the draft's unconditional wording. Derived search cannot fulfil authoritative reads from stale data alone. Enforce current policy and revision correspondence, including during population and rebuild. Product, topology, extraction scope and synchronisation remain deferred. R1 capture has no index dependency. |
| D-09 | Mnemosyne component only. AX-04 permits a separate pre-implementation proof of concept. | Evaluate native persistence, indexing, exact reconstruction, security, transaction, failover and recovery fidelity. No JPA selection or server. Coordinate before the roadmap's 0.0.4 IU work. The R1/R2 design horizon does not allocate a software release. |
| §§8–9 | Preserve the accepted Agent and system contracts. [BL-0015 proposal](../../../../../backlog/BacklogItem-0015-Kleio-Initial-Implementation.v000.002.md) and [plan amendment](test-plan-amendment.md) carry engineering changes only. | Keep implementation and all later increments separately assigned. No effect on Paradeigma, Viewer, or 1.1.43 DR-6 presentation deferral. |

## Decisions that cannot be reconstructed from source code

**Native evidence.** The [R5 definition](https://hl7.org/fhir/R5/auditevent-definitions.html)
and local org.hl7.fhir.r5 6.10.3 source, AuditEvent.java,
AuditEventEntityDetailComponent, distinguish optional repeating entity/detail
from mandatory detail.type (CodeableConcept 1..1) and value[x] (1..1).
Base64BinaryType is allowed. The JSON choice is valueBase64Binary.
The reviewed direction requires coded meaning. No exact governed system,
code, version policy or detail-to-evidence linkage was established. The
mapper's DICOM 110100 is an event-level engineering choice. Confirm its
capture semantics separately, together with agent.who, observer, recorded
time and reference mapping. Require independent validation of a reconstructed
instance. Parsing or persisting an incomplete fragment cannot establish this.

**Longitudinal priority.** The accepted reference rule applies even when the
sender supplied bytes. Prefer the exact protected historical state if it is
reliably retrievable under authority through retention. Otherwise bind verified
necessary bytes once, or withhold confirmation. A bare reference with no
verifiable bytes stays unconfirmed. Never introduce an availability dependency
on an IU service. The payload-bearing detail applies to retained inline content.
Confirm the precise reference-only native mapping separately.

**Security.** The canonical IU clarification supersedes earlier IU requirement
mask alternatives for this scope. Calliope SecurityMetadata currently represents
concrete requirements and permits none(). An empty set cannot satisfy mandatory
Audit membership. No governed AuditCompartment or AssuranceCompartment Topic
path/version, FHIR label correspondence, trusted parcel assigner or Assurance
trigger was located in the reviewed authority. The historical Health Information
Compartment Assurance capability supplies no marker. Krites IU metadata change
control cannot silently supply parcel assignment authority. Require explicit
policy for assignment before dispatch, source correspondence, verification on
replay and denied or unverifiable facts. No self-grant by producer, label,
priority or locator. Dokimasia consumes assurance evidence independently.

**Continuity.** [1.1.29 DR-2–4 and DR-6](../../../../register/1.1.29/hcrl-1.1.29-001.complete.md)
and 1.1.43 DR-2–4 preserve bounded protected JGroups, mandatory intrinsic capture
through Themis, no shared Artemis staging and the sole essential Themis journal.
Import remains separately verified. Missing required capture means Harmonia DOWN.
Established pair loss triggers SYSTEM_HALT. Preserve Q3 exact receipt, eligibility
and independent Kybernetes clearance, with Echo diagnostics PHI-safe and separate.
No dispatch, threshold or optional filtered outcome may stand for durable success.

## Increment 1 engineering review

The [original Report](../../../software-0.0.3/001/after/ai-agent-reports/UNRESOLVED-bl-0015-increment-1-report.md)
records 454 focused passes, including four persistence tests. A zero-fuzz replay
of the [original patch](../../../software-0.0.3/001/after/bl-0015-increment-1-source-only-candidate.patch)
on a temporary HEAD archive reproduced all 20 Calliope and Kleio files.
These are engineering observations only.

* AuditParcel.sameAssertion excludes routing and persistence enrichment.
  Preserve the distinction and compare immutable original requirements, asserted
  facts, full versioned identities and bytes or exact evidence as well. The
  public AuditPersistenceResult constructor checks shape and matching UUID but
  only the factory checks persistence time. Enforce both paths.
* AuditEventMapper links Parameters containing Binary. PostgreSqlAuditEventStore
  and kleio-audit-schema.sql retain assertion, event and supporting JSON as
  TEXT with BYTEA digests. Those digests cannot supply native Value storage.
  Replace payload duplication, preserve the mapper's truthful absence of unknown
  subject facts, and bind additional evidence without a second payload.
  SELECT clock_timestamp() samples database time before commit.
* Retain real PostgreSQL rollback, replay, rejection and immutable history
  coverage. Extend child protection and independently test cross-binding,
  metadata-only reads and full resource recovery. Require defensive bounds,
  explicit negative outcomes and newcomer-readable class and method contracts.
  No Guide conformance or software acceptance is claimed.
* [BL-0014](../../../../../backlog/BacklogItem-0014-Kybernetes-Corrections-and-Integrated-Assurance.v000.001.md)
  retains K01/K03 before reliance, K13 for each run and K12 at both submissions.
  Preserve THEMIS-AUDIT-0003 and LOGGING-SYSTEM-0003 at 0.0.3. Deferral requires
  specific disposition. The 0.0.4 integrated gate remains separate.
