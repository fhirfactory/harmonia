<!-- Copyright (c) 2026 Mark Hunter. SPDX-License-Identifier: GPL-3.0-or-later -->

# Deltion and DeltionCache Architecture Reuse Assessment

**Standing** · Draft 001 for Solution Architect review

**Basis** · Architecture 1.1.26 (`dc30cfbcc7ad`), `feature/BL-0006-Calliope-Pragma`, development version `0.1.0-SNAPSHOT`

## 1. Existing architecture

Architecture 1.1.26 is a governance release that carries forward the 1.1.25 Continuum. The completed Architecture records establish the standing of the IU, cache, interaction and persistence contracts below. Calliope's accepted BL-0005 development increment supplies concrete Java metadata types. Its direct placement of `CacheLifecycleMetadata` inside Java `InformationMetadata` carries a separate Architecture incorporation obligation. The 1.1.26 architectural allocation is peer `OperationalMetadata` for cache, working and handshake facts, with existing façade projections preserved. [1.1.26 registration][rad126] · [1.1.25 DR-2 and DR-4][iu-architecture] · [BL-0005 acceptance][bl5]

- **InformationUnit and InformationMetadata.** An IU has a governed UUID, a distinct IU Topic and exactly one immutable `InformationRepresentation`. A governed transformation creates a new IU. The Mnemosyne-established persisted revision belongs to the IU and is distinct from Mneme's operational revision, and from Active Generation, which identifies an individual active manifestation. InformationCoordinates identify logical persistence gateway, gateway endpoint, information location and information owner. Origin and security are separate concerns. Portable Content supports text, binary and an opaque reference. [InformationUnit][iu] · [InformationMetadata][metadata] · [1.1.25 DR-4][iu-revisions]
- **Standard Cache, SummaryCache and Workflow Cache.** Standard Cache is Mneme's lightweight distributed IU Summary/reference and operational-coordination cache, with Infinispan Server/Hot Rod and qualified synchronous distribution. An IU Summary is the same IU/version with exactly `InformationRepresentation.Content` omitted. Its opaque Content reference remains in `ContentMetadata`. Governed summary reads/search and coherent writer results can populate it under Mneme control. The earlier `SummaryCache` label and the placement of Pragma summaries remain open in the source draft. Workflow Cache is embedded Infinispan `LOCAL` per applicable Ponos, DigitalTwin or Dokimasia JVM for materialised working context. Common Ergon loads, unloads, checkpoints and reconstructs context at the execution boundary. [Standard Cache][standard] · [Workflow Cache][workflow] · [1.1.24 DR-3][cache-review] · [Pragma publication draft §4.2][summary-label]
- **Mneme–Mnemosyne and PersistenceService.** The five IU contracts are `GovernedSummaryReader`, `GovernedSummaryWriter(CREATE, RETIRE)`, `GovernedSummarySearch`, `GovernedReader` and `GovernedWriter`. Explicit version reads are exact. A directed IU write may return a higher actual version while preserving immutable history. A successful authoritative mutation requires confirmed multi-site durability. Mneme owns active-state coordination and consumer disposition. Mnemosyne owns authoritative state and reports factual `Success`, `Failure` or `Indeterminate`. The Façade, IU Controller and Constructor/Disassembler provide the governed ingress and representation responsibilities. The GovernedPersistenceFramework (GPF) supervises persistence workflow and the Persistence Adapter maps, executes and verifies native operations. Together GPF and the adapter realise PersistenceService, with capability varying by provider. [1.1.24 DR-1][interaction] · [GovernedWriter][writer] · [1.1.23 DR-1][mnemosyne] · [PersistenceService][service]
- **Themis and operational roles.** Themis owns policy and supplies distributed enforcement under trusted identity and security context. Baseline components own their respective responsibilities for Pragma information, execution, Twin sequencing, routing and custody, assurance and authoritative audit. The Pragma draft describes `Pragmatosis` as a realised undertaking for a receiving Ergon. The Core Object exploration favours local state and existing owning boundaries. Both provide proposal context. The baseline sources examined establish individual responsibilities and leave the common CoreObject record, role catalogue and Deltion allocation open. [Themis][themis] · [Pragma Management][pragma] · [Ponos][ponos] · [DigitalTwin][twin] · [Petasos][petasos] · [Dokimasia][dokimasia] · [Kleio][kleio] · [Pragma model draft][pragma-draft] · [Core Object exploration][core-exploration]

### Experimental evidence

| Stage | Observation and significance for this proposal |
| --- | --- |
| [1][stage1] | In-memory JVM comparisons measured typed records and whole, split and delta immutable-IU representations. A one-edit materialisation took 3.77 µs for a whole IU, 0.67 µs for a state IU and 0.13 µs for a fact in the reported workload. Reads reconstructed from known references. This isolates representation and reconstruction cost. |
| [2][stage2] | On one PostgreSQL host, loopback TCP append medians for those binary shapes were 1.09, 0.88 and 0.86 ms. A local commit took about 0.6 ms. Batched retrieval of 100 known facts cut the reported end-to-end median from 13.65 to 0.99 ms. Commit boundaries and sequential round trips can outweigh encoding gains. |
| [2C][stage2c] | With 100 independently owned objects, 60-second paced trials achieved about 199–200 ops/s against a 200 ops/s offer. Mean in-flight concurrency was 0.22–0.39 despite bursts. Exact-reference reads and local commit receipts support feasibility under that load profile. |
| [2D][stage2d] | The typed SQL comparator accepted exactly one of 100 writes against the same predecessor in each of 900 conflict-only waves. Re-evaluated retries cost 5.49 physical requests per accepted transition in the retry scenario. The run used one local primary without a standby. The experiment supports testing an atomic expected-revision guard and measuring retry pressure. |

The experiments leave authoritative Deltion transitions, cross-site currentness, multi-site durability, distributed cache behaviour and capacity for thousands of active CoreObjects unverified. Binary and XML results apply to fixed fixture types and metadata. [Stage 1 limits][stage1-limits] · [Stage 2 review boundary][stage2-limits] · [Stage 2C review boundary][stage2c-limits] · [Stage 2D qualifications][stage2d-limits]

## 2. Proposed Deltion model

Deltion is the proposed Java representation of a CoreObject. One record shape supports different operational roles through `role : Topic`. Accepted transitions change business state under the same `id`. A new Managed Revision records a durably accepted state of that Deltion. Existing IU references retain their governed identities and version semantics.

| Attribute | Type | Proposed mutability and meaning |
| --- | --- | --- |
| `id` | `UUID` | Immutable object identity. |
| `origin` | `OriginMetadata` | Immutable originating application. Confirm `sourceSystem` identifies that application for internally created Deltion and establish it at creation. Entry component and time remain separate facts. |
| `role` | `Topic` | Immutable operational classification shared by instances of the same role. |
| `security` | `SecurityMetadata` | Immutable subject-side requirements. Themis evaluates effective permissions per operation. |
| `coordinates` | `InformationCoordinates` | Replaceable under governed relocation or ownership change, using the existing four logical coordinates. |
| `persistenceLifecycle` | `PersistenceLifecycleMetadata` | Replaceable under authoritative control. Mnemosyne establishes Managed Revision and governs durable disposition and holds. |
| `cacheLifecycle` | `CacheLifecycleMetadata` | Replaceable per Mneme manifestation. Active Generation follows cache lifecycle and is reconstructed independently of the durable record. |
| `lastActivity.lastCheckInstant` | `Instant` | Mutable through an explicit business check. |
| `lastActivity.lastUpdateInstant` | `Instant` | Mutable through an explicit business update. |
| `lastActivity.actor` | `Topic` | Mutable business attribution established from trusted context under the role's rules. |
| `roleAttributeData` | `Map<String, String>` | Mutable through governed transitions. Expected to cover most roles. |
| `roleObjectData` | `Map<Class<?>, Object>` | Mutable, exceptional typed working data. Durable representation remains open. |

Reuse the five individual Calliope metadata value classes where their contracts fit, replacing immutable values through the responsible boundary. This reuse does not require the whole IU `InformationMetadata` aggregate. Cache reads, loads, eviction and recovery leave `lastActivity` unchanged. Where AX-06 applies, establish the authoritative role owner and credibility explicitly. Origin, location, classification, security requirements and Managed Revision do not establish that authority. [Calliope metadata values][java-types] · [AX-06][ax06]

## 3. Reuse matrix

| Existing mechanism | Applicability | Required difference and rationale |
| --- | --- | --- |
| Façade registration and Store discovery using Topic/TopicMask | **Adapt** | Use the same configured instance/site identities, eligibility, complete required coverage and shortfall alarms for an approved Deltion capability. Define the role and contract declarations explicitly because IU registrations imply participation in the five IU contracts. Different eligible instances must resolve the same logical Deltion authority. [Store][store] |
| IU identity, Summary keys and search | **Adapt** | Use `id` as stable Deltion identity in its own key space. `role` is classification and an optional bounded secondary selector. Search or uniqueness beyond point lookup requires an explicit role need and disclosure contract. The IU SummarySearch domain supplies no index over arbitrary Deltion map entries. [InformationUnit][iu] · [1.1.24 DR-1][interaction] |
| Standard Cache residency and eviction | **Adapt** | Start with small, by-value active snapshots, optionally reference-based for approved larger values. Reuse admission, bounds, eviction and reload principles. Classify residency by need, sensitivity and lifetime. Eviction can drop reconstructable copies without discarding accepted transitions or pending durable obligations. [Standard Cache][standard] |
| Workflow Cache and execution locality | **Reuse unchanged** for transient context | Keep per-JVM working context and pinned IU inputs. A Deltion working copy may be detached and revision-tagged for a use that permits it. Mutable shared Deltion state requires guarded access through Mneme. Preserve existing Ergon and DigitalTwin execution boundaries. [Workflow Cache][workflow] |
| Operational revision and Active Generation | **Adapt** | Reuse active coordination and generation per manifestation. A valid reload may create a new Active Generation for the same Managed Revision. A failed fill or convergence must not publish a valid generation. Mneme's operational revision, where used, remains a third concern. [1.1.25 DR-2 and DR-4][iu-architecture] |
| Synchronisation and cache coherence | **Extend** | A same-key update can make other active copies stale. After authoritative confirmation, refresh or invalidate and fence late fills against newer confirmed revisions. During gaps or changeover, reconcile freshness with Mnemosyne or expose the actual uncertainty. Cache synchrony does not prove currentness or site durability. [Standard Cache MC-01–05][standard] |
| Governed retrieval and update | **Extend** | Reuse governed point retrieval, freshness/wait and factual Outcome patterns. Reads needing current state must establish the contractually required revision, and any exact revision read offered must stay exact. Add a same-identity transition with expected Managed Revision. IU SummaryWriter has no `UPDATE` and full IU Writer has different version/history semantics. [GovernedReader][reader] · [GovernedWriter][writer] |
| Transition concurrency and PersistenceService | **Extend** | Mneme coordinates per ID. Mnemosyne establishes the accepted next state and actual Managed Revision atomically through the existing GPF/adapter path. Require provider support for an atomic expectation check and durability proof. Report a confirmed stale predecessor as a conflict. Preserve coherent state and revision on changeover. [Mnemosyne][mnemosyne] · [PersistenceService][service] |
| Recovery and restoration | **Adapt** | Reconstruct confirmed state and required checkpoints from authoritative records and durable work. After a lost write response, require sufficient correspondence and durability evidence. A higher revision alone leaves the request `Indeterminate`. Reconcile before any retry and retain the common Ergon recovery boundary. [1.1.24 DR-1 and DR-3][interaction] · [Accepted work durability][accepted-work] |
| Authorisation and audit | **Reuse unchanged** for enforcement, **adapt** the policy inputs | Reuse authenticated context, default-deny Themis, protected disclosure and Kleio's mandatory capture. Evaluate the requested action against the role, recorded security requirements and applicable lifecycle. A different originating application has no bearing on eligibility except under an explicitly governed policy. [Themis][themis] · [AX-07 mandatory capture][ax07] |
| Exceptional typed state | **Unresolved** | Portable value/reference and native format patterns are available. The Java map supplies no durable schema, type vocabulary, marshaling contract or retention rule. [IU representation][iu] · [Stage 2 codec comparison][stage2] |

## 4. Architectural gaps

1. **Same-identity authoritative transition.** Define creation with an atomic absence check for the UUID, guarded update with an expected Managed Revision and lifecycle actions required by the first role. Success requires synchronous confirmation of durable effect under the applicable multi-site contract. Preserve the durable outcome if cache refresh fails and reconcile visibility separately. An uncertain commit requires evidence of the particular transition. A rebase after a confirmed conflict requires fresh state, reauthorisation and role-specific revalidation. The Hestia cluster description advertises asynchronous write-behind, which cannot serve as this acknowledgement path. [GovernedWriter][writer] · [PersistenceService][service] · [Hestia cluster description][hestia]
2. **Authority, lifecycle and relocation.** Assign the role owner and define who can change which state, how immutable security requirements interact with later reclassification, and which history, receipts and checkpoints survive retirement or restore. A coordinate change must preserve one authoritative destination for the identity throughout handover, including in-flight writes and reloads. Site placement and consistency must satisfy the approved failure envelope. With two eligible durable sites, losing one prevents new multi-site write Success without another eligible site or explicit contract disposition (MC-05). [AX-05][ax05] · [AX-06][ax06] · [Standard Cache][standard]
3. **Representation for exceptional object values.** Use `Class<?>` only for local typed lookup if approved. Candidate durable shapes include bounded portable text/binary with an explicit type and schema version, an approved native representation, or an opaque reference to a governed value. Calliope's `Content` carrier illustrates the value/reference distinction. PoC binary/XML profiles show round-trip trade-offs for fixed types. Distribution or persistence requires a policy for allowed types, bounds, unknown values and schema compatibility. Any AuditEvent use must preserve Kleio's native FHIR representation, capture authority and immutable authoritative records. Consider governed capture context or permitted projections for Deltion. Keep LogEvent diagnostics under their own policy. [Calliope Content][content] · [Stage 1 codec limits][stage1-limits] · [Stage 2 XML/binary profiles][stage2] · [Kleio][kleio] · [AuditEvent immutability][audit-immutable]

## 5. Role-specific management

- **Deltion** carries identity, role, metadata and operational values. Hand out detached working values or read-only snapshots so callers cannot mutate cached maps or nested values outside the guarded path.
- **Role helpers or lightweight adapters** interpret named fields, convert typed values and validate role membership, applicable lifecycle and transition rules. A Pragmatosis helper could read state or assigned Ergon and prepare a typed outcome change against the observed revision. The owning boundary must enforce semantic validation on the governed path, even if callers choose to use helper methods for convenience. Helpers confer no authority to write. [Pragma model draft][pragma-draft] · [Host enforcement constraint][enforcement]
- **DeltionCache and Mnemosyne** handle generic governed access, expected revision, active coherence and durable outcome. They enforce structural limits and route role validation to the approved owner or validator without interpreting business keys. Ergon entry, exit and checkpoint handling and Petasos handoff can exercise the guarded path under their own authority. `Ergon.Processor()` working state stays opaque. Petasos custody, independent Dokimasia findings and authoritative Kleio evidence retain their governing boundaries. [Mneme–Ponos constraint][ponos-isolation] · [Petasos][petasos] · [Dokimasia][dokimasia] · [Kleio][kleio]

## 6. Open decisions for the Solution Architect

1. Which first role and state warrant a durable Deltion? Who owns its semantics, defines the role Topic and policy inputs, and validates transitions? How does that role correspond to existing Pragma/undertaking definitions and the earlier SummaryCache proposal? Which state remains with Petasos, Themis or Kleio?
2. How should the Deltion point-read and conditional-transition contract be allocated on the existing Mneme–Mnemosyne seam? What evidence establishes the result after a lost acknowledgement? Which intents may be retried, what history remains addressable, and which receipts must be retained?
3. What freshness must callers obtain, what is the permitted cache projection, and which deployment/failure envelope constitutes sufficient multi-site durability and recovery evidence? How should scope, bounds and contention be verified at expected cardinality and on hot keys?
4. Is `OriginMetadata.sourceSystem` the correct origin slot, and how should reclassification, relocation, scope of `lastActivity`, disposition and holds work for the first role? Which guarantees must survive a change of persistence coordinates?
5. Which exceptional typed value, if any, justifies admission to `roleObjectData`? Who owns its schema, encoding, security, retention and compatibility across versions and sites?

## 7. Recommendation

For the first approved role, start with a bounded `roleAttributeData` record, point access by UUID and a guarded same-identity transition on the existing Mneme–Mnemosyne–PersistenceService path. Treat `Mneme.DeltionCache` as a logical use of Standard Cache machinery, subject to review of the role's residency and freshness needs. Keep resolved execution context in the existing Workflow Cache where appropriate. Reuse metadata values, registration, Themis, factual outcomes and recovery responsibilities. Resolve the transition contract, authority and durability proof before application. Defer `roleObjectData` and secondary indexing until a role demonstrates the need. The evidence supports evaluating a native transactional guard. Multi-site proof remains a separate conformance requirement.

This allocation follows AX-04/05 by using existing engines while Mneme coordinates active use and Mnemosyne establishes durable state. Explicit role ownership, Themis enforcement and preservation of audit boundaries apply AX-06/07/08/18. Bounded active copies and reconstructability apply AX-09/10/11. Separate revision, generation, acknowledgement and uncertainty apply AX-14/15. Observable role transitions support AX-16 with their existing work and entity boundaries. The open decisions remain for adjudication under AX-17. Evidence for a later candidate should demonstrate one winner for competing same-revision writes across eligible instances, stale-fill protection, authorised and denied cross-origin updates, lost-acknowledgement reconciliation, and restore/site-loss behaviour against the approved durability contract. [Architectural Axioms][axioms]

[rad126]: ../register/1.1.26/hcrl-1.1.26-001.complete.md
[iu-architecture]: ../register/1.1.25/hcrl-1.1.25-001.complete.md#dr-2
[iu-revisions]: ../register/1.1.25/hcrl-1.1.25-001.complete.md#dr-4
[bl5]: ../register/software-0.1.0/hcrl-software-0.1.0-011.complete.md
[iu]: ../../continuum/application/data-object/class/74ec609de1ae498fbf9d13e4ef8c6cbe.md
[metadata]: ../../continuum/application/data-object/c05b7e37278141488ecc90b9a9ef96eb.md
[standard]: ../../continuum/application/application-function/cfe4e0dbe6894a14841452b731ab9cb8.md
[workflow]: ../../continuum/application/application-function/0bddade1309e426aa84d0cd97c35742a.md
[cache-review]: ../register/1.1.24/hcrl-1.1.24-001.complete.md#dr-3
[summary-label]: DRP-Pragma-Publication-and-Subscription.draft.000.003.md#42-selection-realisation-and-handoff
[interaction]: ../register/1.1.24/hcrl-1.1.24-001.complete.md#dr-1
[reader]: ../../continuum/application/application-service/410a938f42964474b7cf5655815dc830.md
[writer]: ../../continuum/application/application-service/105f6ebe61f74bc6b51938ba550bc1a7.md
[mnemosyne]: ../register/1.1.23/hcrl-1.1.23-001.complete.md#dr-1
[service]: ../../continuum/application/application-service/c050edfefe8b4d2b8892bc94b2d27a5c.md
[store]: ../../continuum/application/application-function/9c680d56a6b943da8ff22f3264e19bc7.md
[themis]: ../../continuum/application/application-component/899d34ec491948b68aad09e507dea6d1.md
[pragma]: ../../continuum/application/application-function/ab0cdaa7ed4149ee856216efa5a265c4.md
[ponos]: ../../continuum/application/application-component/b521762c1ea444b48cd5f66be3752d30.md
[twin]: ../../continuum/application/application-component/3f64d339648246e99e8866c8089f8960.md
[petasos]: ../../continuum/application/application-component/195e5f10db8e419391354197b5d7a8cc.md
[dokimasia]: ../../continuum/application/application-component/d739c75dffe2453081735710b285f03b.md
[kleio]: ../../continuum/application/application-component/fefda110e2274884ad58906733606efd.md
[pragma-draft]: DRP-Calliope-Pragma-Information-Model.Draft.000.001.md
[core-exploration]: DRP-Harmonia-Core-Object-State-Management.Exploration.001.md#3-core-object-classification
[java-types]: ../../../calliope/src/main/java/net/fhirfactory/harmonia/model/core/information/entity/datatypes/
[content]: ../../../calliope/src/main/java/net/fhirfactory/harmonia/model/core/information/entity/datatypes/Content.java
[hestia]: ../../../hestia/mneme-cluster/pom.xml
[axioms]: ../../governance/architectural-axioms.md
[ax05]: ../../continuum/motivation/principle/0412a2084f0145babc4f022c71fea65f.md
[ax06]: ../../continuum/motivation/principle/952c3b6148ce4fce94b69f99a0c2fec7.md
[ax07]: ../../continuum/motivation/principle/architectural-axiom/5de2ae2c3b794c2d9f3a14efd51d564f.md#kleio-mandatory-capture-authority
[accepted-work]: ../../continuum/motivation/constraint/mandate/eabd38371b6940289d9a4bf8e9773942.md
[audit-immutable]: ../../continuum/motivation/constraint/21eb20cdc600411cb71fbfe2abce4dbe.md
[enforcement]: ../../continuum/motivation/constraint/80e5d019948b4c16acb510547d7a3ac6.md
[ponos-isolation]: ../../continuum/motivation/constraint/c30ae90fc19b465982b28d61ac1edca5.md
[stage1]: ../../../experiments/iu-core-object-poc/IU-CoreObject-PoC-Stage-1-Results.md
[stage1-limits]: ../../../experiments/iu-core-object-poc/IU-CoreObject-PoC-Stage-1-Results.md#correctness-and-design-limits
[stage2]: ../../../experiments/iu-core-object-poc/IU-CoreObject-PoC-Stage-2-Results.md
[stage2-limits]: ../../../experiments/iu-core-object-poc/IU-CoreObject-PoC-Stage-2-Results.md#stage-1-comparison-and-review-boundary
[stage2c]: ../../../experiments/iu-core-object-poc/IU-CoreObject-PoC-Stage-2C-Concurrency-Results.md
[stage2c-limits]: ../../../experiments/iu-core-object-poc/IU-CoreObject-PoC-Stage-2C-Concurrency-Results.md#correctness-and-review-boundary
[stage2d]: ../../../experiments/iu-core-object-poc/IU-CoreObject-PoC-Stage-2D-Contention-Results.md
[stage2d-limits]: ../../../experiments/iu-core-object-poc/IU-CoreObject-PoC-Stage-2D-Contention-Results.md#correctness-and-qualifications
