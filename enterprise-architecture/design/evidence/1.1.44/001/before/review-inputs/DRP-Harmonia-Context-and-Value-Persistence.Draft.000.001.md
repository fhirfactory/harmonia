<!-- Copyright (c) 2026 Mark Hunter. SPDX-License-Identifier: GPL-3.0-or-later -->

# Harmonia Context and Value Persistence

**Design Review Proposal** · Draft.000.001 · Proposed for governed Architecture Review  
**Date** · 2026-12-19 (Australia/Sydney)  
**Basis** · Architecture 1.1.43; HCRL 1.1.43/001; accepted InformationUnit and InformationRepresentation framework  
**First application** · BL-0015, Kleio, software 0.0.3, branch `feature/BL-0015-Kleio-Implementation`  
**Subsequent application** · Mnemosyne InformationUnit persistence  
**Release intent** · Core persistence pattern in R1; specialised search framework in R2.

## 1. Purpose and standing

The Solution Architect identified that the AuditParcel/AuditEvent persistence problem is a reflection of the InformationUnit (IU) persistence problem. Both require significant contextual information to be indexed, related, secured and retrieved, while preserving a potentially large, arbitrary Content value independently of its meaning.

The Kleio Increment 1 source candidate provides a useful implementation baseline: immutable Calliope models, a native FHIR R5 mapper, a PostgreSQL store, durable commit outcomes and replay reconciliation. Its initial single-table layout stores whole assertion, AuditEvent and supporting-evidence JSON documents. It consequently duplicates inline Content and does not expose important relational attributes. This is a reasonable first implementation for UUID-based retrieval, but does not express the intended enduring persistence architecture.

This DRP establishes a proposed common architecture pattern rather than a new information model, named system, network service, generic persistence authority or shared runtime dependency. The agreed design directions require governed incorporation before corrective implementation. This document does not itself allocate an architectural release, settle canonical names, accept the software candidate or authorise deployment.

## 2. Architectural decision: Context and Value

**D-01 — Dual persistence responsibilities.** Both Kleio and Mnemosyne SHALL realise two distinct logical persistence services: Context Persistence and Value Persistence. They are internal persistence responsibilities of the applicable owning subsystem, not two new Harmonia systems.

| Responsibility | Context Persistence | Value Persistence |
| --- | --- | --- |
| Understands governed information identities and structure | Yes | No domain interpretation |
| Information identity, classification, metadata, relationships | Yes | No |
| Security/compartment associations and governed retrieval | Yes | Value access enforced through authorised context |
| Owner-specific lifecycle, temporal and historical semantics | Yes | Preserves exact historically bound payload |
| Binding to a specific Value | Yes | Resolves an immutable Value identity |
| Exact Content bytes and integrity verification | Binding/checksum correspondence | Yes |

**D-02 — Implementation technology.** R1 SHALL use relational PostgreSQL for Context and PostgreSQL BYTEA for the exact authoritative Content bytes. Structured contextual metadata MAY use JSONB where its semantic representation suffices and indexed relations are not required. JSONB SHALL NOT substitute for the exact captured Value. The Value SHALL NOT be re-encoded, normalised, parsed and reserialised, or otherwise transformed merely to persist it.

This separation is logical and physical (distinct storage structures), not a requirement for different database instances. Initially, both responsibilities participate in the same owner-controlled PostgreSQL transaction. No separate Value server, network hop, distributed transaction or common cross-owner database is introduced.

## 3. Logical persistence model

**D-03 — Relational Context.** Persist the meaningful identities, associations and selectors as first-class relational data, not only embedded documents. Model the logical persistence structure before selecting the physical schema. Index according to known access patterns; avoid unnecessary indexes over large payloads or indiscriminate normalisation of every datatype.

Candidate logical entities and responsibilities for Kleio:

| Entity / association (logical role, not prescribed SQL or canonical name) | Required meaning |
| --- | --- |
| AuditParcel/AuditEvent Context | Stable capture UUID; original capture time; database-established persistence timestamp; origin reference; optional replicated classification; relationship to exact Value; checksum and native AuditEvent/evidence correspondence |
| SoftwareComponentInstance | Complete reference identity: case-sensitive solutionName, versioned component Topic, instance UUID; reusable relational identity without loss of version data |
| AuditRouteEntry | Parcel identity, numeric sequence, component instance reference; repeats of component allowed, preserve final establishing component |
| Classification / Topic reference | Governed complete versioned Topic, optional when legitimately absent |
| Security markers and compartment associations | Relational marker membership and governed context; supports metadata-only enforcement and selection |
| ContainerMetadata and ContentMetadata | Preserve complete native Calliope semantics, including versioned concept/schema and representation details; relational selectors where relevant, structured metadata otherwise |
| Value | Stable immutable identifier, exact payload bytes (BYTEA), integrity metadata and correspondence to Context; opaque exact historical reference may be retained under the established reference-evidence contract |

The above is not a claim that all logical entities require separate physical tables. Route entries and security associations must be relationally queryable without parsing the payload. Original component and classification identities SHALL NOT be lost by converting them to surrogate keys. Preserve all existing IU and AuditParcel logical contracts. Do not introduce an InformationUnit inheritance requirement for AuditParcel.

For Mnemosyne, derive the corresponding Context model from the accepted IU framework (identity, coordinates, relationships, management/security/lifecycle metadata, authoritative version and representation bindings). Do not assume the AuditParcel schema is suitable for IU concurrency or lifecycle. Mneme continues to own active-state/access coordination; Mnemosyne retains authoritative durable state and version progression.

## 4. Value storage and native FHIR AuditEvent

**D-04 — Preserve native AuditEvent.** HCRL 1.1.43/001 DR-3 remains authoritative: Kleio owns the immutable native FHIR R5 AuditEvent, attesting to capture of point-in-time information. Context/Value separation changes physical persistence, not the identity, authority or semantics of that AuditEvent.

The Solution Architect selected the FHIR AuditEvent detail value as the captured payload carrier. In FHIR R5, the exact element is `AuditEvent.entity.detail.value[x]`; the `base64Binary` choice is represented in FHIR JSON as `valueBase64Binary`. The corresponding `detail.type` is required and SHALL use a governed coding identifying the detail's meaning. Do not invent formal codes or terminology. See [FHIR R5 AuditEvent definitions](https://hl7.org/fhir/R5/auditevent-definitions.html).

For captured inline Content:
- Store the actual decoded byte sequence of the payload-bearing `valueBase64Binary` as BYTEA in Value Persistence, not the Base64 text, JSON wrapper, or a second full encoded copy.
- Persist sufficient Context to reconstruct the native R5 AuditEvent, including the identity and position of the relevant entity/detail, detail type, capture coding, agent, source, recorded time, classification, routing, security, container/content metadata and checksum association. Preserve facts rather than inventing subject actions, actors, times or outcomes.
- Reconstruct the native HAPI R5 AuditEvent containing the required detail value on authorised retrieval; the Base64 representation is produced at FHIR serialization. A storage fragment missing the required value is not itself a complete valid AuditEvent and SHALL NOT be presented as one.
- Verify exact Value bytes against the payload-only auditChecksum. Do not persist duplicated payload-bearing assertion JSON or linked evidence JSON when the equivalent exact original assertion can be reconstructed from Context and Value. Retain an assertion digest or additional integrity correlation only where its covered material and verification semantics are defined.
- Linked protected evidence remains permitted for facts not faithfully represented by native fields. Preserve its binding and historical correspondence; do not use it as an unnecessary second payload store. Validate the complete reconstructed resource against the applicable R5 contract; preserve native/reference semantics.

For reference Content, keep the established reference-first approach only when exact historical bytes are reliably resolvable, authorised, protected against replacement and retained for the audit obligation. Do not use a mutable current-version locator, checksum of the locator, or a dependency on an unavailable IU as proof of historical evidence. If those requirements cannot be satisfied, retain the necessary bytes under Kleio's own authority or withhold confirmation. Increment 1's bounded unverified-reference outcome remains appropriate until verification is implemented.

The native FHIR R5 AuditEvent is authoritative as a logical resource, even though its physical persistence decomposes Context and Value. The captured Content bytes may themselves be FHIR, HCIM, HL7, XML, text, binary or another representation; the enclosing AuditEvent does not change their meaning.

## 5. Security, separation and retrieval

**D-05 — Persistent markings.** Add SecurityMetadata to the entire AuditParcel (not merely the payload). An AuditParcel/AuditEvent belongs to the AuditCompartment and may additionally belong to the AssuranceCompartment when required and authorised by Themis. Preserve relevant source security markings independently from the parcel's own markings. Do not equate a stored source classification, operational security context, compartment marker or authenticated producer with permission.

Resolve the exact existing security-marker types, canonical compartment Topics, applicable mappings (including native FHIR security labels where appropriate), and trusted assignment policy against the Continuum and Themis. Escalate unresolved identities/codes for adjudication; do not mint invented identifiers.

Context queries and Value retrieval SHALL remain within the owning subsystem and Themis-governed boundary. Authorise metadata disclosure as well as payload access; a search result, checksum, Value identifier or reference grants no implied authority. Markings SHALL NOT be weakened by relocating Value storage, projection, retransmission or storage optimisation. Logical security compartments are distinct from physical database partitions. Do not share/deduplicate Values across security compartments or owners merely because hashes match.

Kleio has no new Mneme/Mnemosyne availability dependency. Themis owns security adjudication and its bounded recovery journal; Dokimasia consumes evidence independently for assurance; Echo remains logging; Kybernetes governs operational recovery. No extra general journal or storage authority is introduced.

## 6. Atomicity, reconciliation and scaling

**D-06 — Authoritative establishment.** For R1, establish all required Context rows, associations, Value bytes, native AuditEvent correspondence and persistence facts atomically in the owner's PostgreSQL transaction. Only confirmed authoritative commit or a verified identical previously committed assertion permits success. Neither receipt nor a successful Value insert permits a positive result.

Keep global stable identity reconciliation: exact replay returns the original event, capture/persistence timestamps and established route; conflicting assertions do not modify established history. Compare the complete original assertion, including exact metadata, versioned references, security markings and payload/reference evidence; exclude transport enrichment and establishment facts where appropriate. A payload checksum alone is not assertion identity. An uncertain commit remains unconfirmed; reconcile against authoritative data. The timestamp's actual database semantics must be documented, not misrepresented as an independently measured commit timestamp.

Protect every constituent of an established audit record against unauthorised mutation/removal, not just the parent row. Keep the bounded append-only/correction and retention semantics established by the current architecture. Use transaction rollback on incomplete establishment; do not leave established Context without Value, or ungoverned orphan Values on conflict. Retrieval distinguishes missing, denied, unavailable, corrupt and unresolved according to governed outcomes.

**D-07 — Scale deliberately.** Design Context for selective time, classification, component, routing and compartment queries without loading Value bytes. Establish normalised reusable identities and targeted indexes where justified. Design Value for large, immutable content. Permit later independent physical partitioning, retention/archival and storage placement while preserving atomic establishment, exact historical access, integrity, HA/DR, and security. Physical partitioning by time or compartment SHALL NOT weaken global UUID uniqueness or replay reconciliation. PostgreSQL partition-key constraints must be considered in the detailed physical design. No production partitioning, archival service, cross-database transaction or deduplication is mandated for 0.0.3.

## 7. Release strategy and search

**D-08 — R1/R2 separation.** R1 relies on relational Context queries, governed digest/metadata retrieval and exact Value access. R2 introduces a specialised search and indexing framework (Elasticsearch, OpenSearch or equivalent; product and topology not selected). Indexes/projections are derived, non-authoritative and rebuildable from authorised committed Context and Value. Format-appropriate extraction may interpret Value without altering the authoritative bytes; not all content requires indexing.

Search ingestion, stored indexes and result disclosure are Themis-governed and preserve security compartments. Index lag, unavailable search or lost projection must not impede mandatory capture or become an alternative authority. Future initial population, incremental change/revision capture, retention and rebuild must observe owner-defined history and exact revision correspondence. No R2 search engine, ingestion pipeline or search API is required for the current corrective increment.

**D-09 — HAPI JPA investigation retained.** Evaluate HAPI JPA's applicable persistence, indexing and native-resource mechanisms before Mnemosyne implementation under a separate bounded proof of concept, including HA/DR, security/authority and exact representation preservation. No HAPI JPA adoption, new server or dependence is authorised by this DRP. Reuse commodity engines under AX-04 where they demonstrably meet invariants.

## 8. Architecture correspondence and scope

Use the current canonical Architecture Continuum, not this DRP as parallel normative authority. Review material semantics against:

- AX-03/04: native standards models and reuse of engine machinery without ceding Harmonia semantics.
- AX-05/06: owner-specific durable state and information authority distinct from successful persistence.
- AX-07: intrinsic governed operations, including Kleio's independent mandatory capture authority.
- AX-10/11: distributed failure, bounded scale and responsive managed access without weakening guarantees.
- AX-14/15: separate Context/Value meaning, authoritative commit, uncertainty and exact replay semantics.
- AX-17: explicit uncertainty, preserved accepted architecture and no inferred names or relationships.

Reconcile against HCRL 1.1.43/001 DR-1–4, HCRL 1.1.29/001 DR-2–4, the IU framework and its accepted reconciliations, current security/compartment definitions, the roadmap and BL-0015. Identify existing Context/Value concepts before allocating new canonical elements. Map only materially established constructs using the Continuum metamodel and prescribed incorporation praxis; preserve existing identities and Views. New formal names or edges need actual authority. Retain this source unchanged as review input; register the exact dispositions and resulting candidate separately.

Preserve all eight accepted Agent refinements, the six overloads, component-level granularity/priority defaults, protected JGroups transport, bounded dispatch, Themis mandatory capture and K01/K03/K12/K13 obligations and System verification cases. Preserve deferred ArchiMate presentation work. No change to release allocation, Mnemosyne implementation, Paradeigma or Audit Viewer scope is authorised by this proposal.

## 9. Corrective implementation of Kleio Increment 1

After governed architecture incorporation and a separate software assignment, retain the useful Increment 1 code and refactor its persistence layout. Do not begin Echo cloning, Satellite/Central delivery, filtering, caching/prioritisation, full solution integration or the full acceptance campaign in this corrective increment.

Expected changes:
1. Add the approved AuditParcel SecurityMetadata and relocate AuditParcel into the information entity package alongside InformationUnit; retain AuditParcelContent with sealed InformationRepresentation in entity.datatypes. Preserve construction, equality and immutability.
2. Define bounded schema/DAO contracts for Context and Value. Store decoded AuditEvent payload detail bytes in BYTEA and relationally preserve identity, route, classification and security. Preserve only one authoritative copy of the inline Value. Maintain native R5 mapping and recoverability; do not expose partial resources.
3. Reuse the store interface, transaction handling, conflict checks and uncertain-commit logic where sound. Enforce the persisted parcel invariant in the public AuditPersistenceResult canonical constructor, not only the static factory.
4. Verify targeted model, mapping, exact byte round-trip (including non-text bytes), complete assertion comparison, same UUID/different metadata or bytes conflict, repeated routing references, cross-context integrity, atomic rollback, lost commit response/replay, immutable child data, metadata-only selection and unverified reference handling. Retain existing meaningful PostgreSQL integration tests. Note limits: this is isolated synthetic engineering, not acceptance or a deployed HA/Themis witness.
5. Supply source-only candidate, scoped test results and required Task/Report evidence; retain predecessor candidate/provenance. No staging, commit, push, release allocation, branch transition or deployment without separate authority.

Outstanding review questions: exact governed security codes and native detail coding; native R5 mapping validation and exact linked evidence correspondence; physical schema/index design and global identity strategy for later partitioning; owner-specific Mnemosyne application; R2 search technology and operational topology. These do not authorise guesswork or expansion of the current engineering scope.
