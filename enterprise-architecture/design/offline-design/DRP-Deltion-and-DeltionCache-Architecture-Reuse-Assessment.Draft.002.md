<!-- Copyright (c) 2026 Mark Hunter. SPDX-License-Identifier: GPL-3.0-or-later -->

# Deltion and DeltionCache Architecture Reuse Assessment

**Standing** · Draft 002 for Solution Architect review. This revision records the review directions for distributed SummaryCache reuse and typed role access. [Draft 001][draft001]

**Basis** · Architecture 1.1.26 (`dc30cfbcc7ad`), `feature/BL-0006-Calliope-Pragma`, development version `0.1.0-SNAPSHOT`

## 1. Existing architecture

Architecture 1.1.26 is a governance release that carries forward the 1.1.25 Continuum. The completed Architecture records establish the standing of the IU, cache, interaction and persistence contracts below. Calliope's accepted BL-0005 development increment supplies concrete Java metadata types. Its direct placement of `CacheLifecycleMetadata` inside Java `InformationMetadata` carries a separate Architecture incorporation obligation. The 1.1.26 architectural allocation is peer `OperationalMetadata` for cache, working and handshake facts, with existing façade projections preserved. [1.1.26 registration][rad126] · [1.1.25 DR-2 and DR-4][iu-architecture] · [BL-0005 acceptance][bl5]

- **InformationUnit and InformationMetadata.** An IU has a governed UUID, a distinct IU Topic and exactly one immutable `InformationRepresentation`. A governed transformation creates a new IU. The Mnemosyne-established persisted revision belongs to the IU and is distinct from Mneme's operational revision, and from Active Generation, which identifies an individual active manifestation. InformationCoordinates identify logical persistence gateway, gateway endpoint, information location and information owner. Origin and security are separate concerns. Portable Content supports text, binary and an opaque reference. [InformationUnit][iu] · [InformationMetadata][metadata] · [1.1.25 DR-4][iu-revisions]
- **Standard Cache and SummaryCache terminology.** The accepted name is `Mneme-Standard-Cache`, the lightweight distributed cache for IU Summaries, references and active coordination. Earlier Pragma discussions call the distributed summary-access pattern `SummaryCache`. The later Pragma draft leaves the label's formal correspondence and the placement of Pragma summaries open. Draft 002 uses *distributed SummaryCache pattern* to refer to this reuse direction and retains the accepted `Mneme-Standard-Cache` name and scope. An IU Summary is the same IU/version with exactly `InformationRepresentation.Content` omitted. Its opaque Content reference stays in `ContentMetadata`. Governed summary reads/search and coherent writer results can populate it. Mneme manages population, refresh, invalidation and eviction. [Standard Cache][standard] · [1.1.24 DR-3][cache-review] · [Earlier SummaryCache discussion][summary-earlier] · [Pragma publication draft §4.2][summary-label]
- **Distributed infrastructure and DeltionCache.** Infinispan Server provides remote cache infrastructure via Hot Rod, with synchronous distribution subject to MC-01/02. The Deltion proposal applies that pattern in one logical `Mneme.DeltionCache` facility for active manifestations of mutable, persistable Deltia. Ponos and Ergon machinery, Petasos, Digital Twin processing, Assurance and other authorised applications can use governed Mneme access from WildFly or a standalone JVM. Mneme mediates cache access and applies Themis at the governed boundary in either hosting environment. The accepted IU Summary structure remains specific to IUs. A Deltion entry may use a bounded full value, projection or reference, subject to its own contract. [Infinispan Server][server] · [Standard Cache][standard] · [Themis][themis]
- **Workflow Cache.** Mneme's embedded Infinispan `LOCAL` cache holds transient, materialised context in each applicable Ponos, DigitalTwin or Dokimasia execution JVM. Common Ergon loads, unloads, checkpoints and reconstructs context at the execution boundary. Shared Deltion operations use distributed governed access independently of Workflow Cache. Durable Deltion authority resides with Mnemosyne. [Workflow Cache][workflow] · [1.1.24 DR-3][cache-review] · [AX-05][ax05]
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

Deltion is the proposed Java representation of a CoreObject. One record shape supports different operational roles through `role : Topic`. Typed role facades wrap this representation through composition. Accepted transitions change business state under the same `id`. A new Managed Revision records a durably accepted state of that Deltion. Existing IU references retain their governed identities and version semantics.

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
| Distributed SummaryCache pattern and Standard Cache machinery | **Reuse infrastructure, adapt the logical facility** | Use existing Infinispan Server/Hot Rod and Mneme's cache management for a single logical DeltionCache. Provide governed access from WildFly and standalone JVMs. Keep physical configuration and topology subject to the existing qualifications. [Standard Cache][standard] · [Infinispan Server][server] |
| Standard Cache residency and eviction | **Adapt** | Reuse admission, bounds, refresh, eviction and reload. Consider small by-value snapshots or references where the role and freshness contracts permit. The IU Summary structure remains specific to IUs. Classify Deltion residency by need, sensitivity and lifetime, and preserve accepted transitions and pending durable obligations through eviction. [Standard Cache][standard] |
| Workflow Cache and execution locality | **Reuse unchanged** for transient context | Keep per-JVM working context and pinned IU inputs. Detached, revision-tagged Deltion working values may be used locally where permitted. Shared Deltion state uses the distributed Mneme path. Preserve existing Ergon and DigitalTwin execution boundaries. [Workflow Cache][workflow] |
| Operational revision and Active Generation | **Adapt** | Reuse active coordination and generation per manifestation. A valid reload may create a new Active Generation for the same Managed Revision. A failed fill or convergence must not publish a valid generation. Mneme's operational revision, where used, remains a third concern. [1.1.25 DR-2 and DR-4][iu-architecture] |
| Synchronisation and cache coherence | **Extend** | A same-key update can make other active copies stale. After authoritative confirmation, refresh or invalidate and fence late fills against newer confirmed revisions. During gaps or changeover, reconcile freshness with Mnemosyne or expose the actual uncertainty. Cache synchrony does not prove currentness or site durability. [Standard Cache MC-01–05][standard] |
| Governed retrieval and update | **Extend** | Reuse governed point retrieval, freshness/wait and factual Outcome patterns. Reads needing current state must establish the contractually required revision, and any exact revision read offered must stay exact. Add a same-identity transition with expected Managed Revision. IU SummaryWriter has no `UPDATE` and full IU Writer has different version/history semantics. [GovernedReader][reader] · [GovernedWriter][writer] |
| Application-facing governed Mneme access | **Adapt** | Static role-specific accessors delegate to the same logical DeltionCache and confirm the expected role before returning a typed facade. Working edits stay detached until submitted through the guarded transition path. The accessors own no distributed storage. [Themis][themis] · [Host enforcement constraint][enforcement] |
| Transition concurrency and PersistenceService | **Extend** | Mneme coordinates per ID. Mnemosyne establishes the accepted next state and actual Managed Revision atomically through the existing GPF/adapter path. Require provider support for an atomic expectation check and durability proof. Report a confirmed stale predecessor as a conflict. Preserve coherent state and revision on changeover. [Mnemosyne][mnemosyne] · [PersistenceService][service] |
| Recovery and restoration | **Adapt** | Reconstruct confirmed state and required checkpoints from authoritative records and durable work. After a lost write response, require sufficient correspondence and durability evidence. A higher revision alone leaves the request `Indeterminate`. Reconcile before any retry and retain the common Ergon recovery boundary. [1.1.24 DR-1 and DR-3][interaction] · [Accepted work durability][accepted-work] |
| Authorisation and audit | **Reuse unchanged** for enforcement, **adapt** the policy inputs | Reuse authenticated context, default-deny Themis, protected disclosure and Kleio's mandatory capture. Evaluate the requested action against the role, recorded security requirements and applicable lifecycle. A different originating application has no bearing on eligibility except under an explicitly governed policy. [Themis][themis] · [AX-07 mandatory capture][ax07] |
| Exceptional typed state | **Unresolved** | Portable value/reference and native format patterns are available. The Java map supplies no durable schema, type vocabulary, marshaling contract or retention rule. [IU representation][iu] · [Stage 2 codec comparison][stage2] |

## 4. Architectural gaps

1. **Same-identity authoritative transition.** Define creation with an atomic absence check for the UUID, guarded update with an expected Managed Revision and lifecycle actions required by the first role. The five accepted IU contracts retain their IU scope. Allocate the Deltion read and guarded transition on the existing Mneme–Mnemosyne seam as a governed extension requiring adjudication. Success requires synchronous confirmation of durable effect under the applicable multi-site contract. Preserve the durable outcome if cache refresh fails and reconcile visibility separately. An uncertain commit requires evidence of the particular transition. A rebase after a confirmed conflict requires fresh state, reauthorisation and role-specific revalidation. The Hestia cluster description advertises asynchronous write-behind, which cannot serve as this acknowledgement path. [1.1.24 DR-1][interaction] · [GovernedWriter][writer] · [PersistenceService][service] · [Hestia cluster description][hestia]
2. **Authority, lifecycle and relocation.** Assign the role owner and define who can change which state, how immutable security requirements interact with later reclassification, and which history, receipts and checkpoints survive retirement or restore. A coordinate change must preserve one authoritative destination for the identity throughout handover, including in-flight writes and reloads. Site placement and consistency must satisfy the approved failure envelope. With two eligible durable sites, losing one prevents new multi-site write Success without another eligible site or explicit contract disposition (MC-05). [AX-05][ax05] · [AX-06][ax06] · [Standard Cache][standard]
3. **Representation for exceptional object values.** Use `Class<?>` only for local typed lookup if approved. Candidate durable shapes include bounded portable text/binary with an explicit type and schema version, an approved native representation, or an opaque reference to a governed value. Calliope's `Content` carrier illustrates the value/reference distinction. PoC binary/XML profiles show round-trip trade-offs for fixed types. Distribution or persistence requires a policy for allowed types, bounds, unknown values and schema compatibility. Any AuditEvent use must preserve Kleio's native FHIR representation, capture authority and immutable authoritative records. Consider governed capture context or permitted projections for Deltion. Keep LogEvent diagnostics under their own policy. [Calliope Content][content] · [Stage 1 codec limits][stage1-limits] · [Stage 2 XML/binary profiles][stage2] · [Kleio][kleio] · [AuditEvent immutability][audit-immutable]

## 5. Role-specific management

- **Deltion** carries common identity, metadata, string attributes and optional typed object data. It is the shared representation for every role. Mneme manages the active state and Mnemosyne establishes durable state.
- **Typed role facades** such as `Pragma` wrap a Deltion, proxy applicable common attributes, and provide strongly typed role accessors and convenience methods. The facade converts between Java values and named strings, validates role-specific inputs and prepares changes. Each facade operates over the same Deltion representation and identity through composition. Authority and persistence stay with the governed path. [Pragma model draft][pragma-draft] · [Host enforcement constraint][enforcement]
- **Static role-specific cache accessors** such as `PragmaCache` delegate to the configured governed Mneme access path with the caller's established security context. After an authorised lookup, the accessor verifies the expected `role : Topic` before returning a facade. Wrong-role and other lookup outcomes must respect the governing disclosure contract. All accessors share one logical DeltionCache. [Themis][themis] · [Standard Cache][standard]

```java
Pragma pragma = PragmaCache.get(id);
Topic outcome = pragma.getOutcome();
pragma.setOutcome(newOutcome);
PragmaCache.update(pragma);
```

`PragmatosisCache.get(id)`, `NoesisCache.get(id)` and `PetasosParcelCache.get(id)` illustrate the same pattern. The examples specify a programming model. Method signatures, the role attribute schema and the update/commit API remain detailed design. A role outcome accessed through a facade and a factual persistence `Outcome` retain their respective meanings. `PetasosParcel` facade access preserves the existing by-value transport and Petasos custody. [PetasosParcel transport constraint][parcel-by-value] · [Petasos][petasos]

1. **Read.** Obtain a governed, revision-tagged view and wrap it after the role check.
2. **Prepare.** Apply edits to detached working state. Facades cannot share mutable cache entries, maps or nested values. A setter affects only the working value.
3. **Submit.** Pass the proposed transition and the Managed Revision it was prepared against through DeltionCache. Enforce Themis and required role/lifecycle rules at the governed boundary even when a facade has validated the change. Mneme and Mnemosyne enforce generic structural and persistence constraints and use the approved role owner or validator for business semantics.
4. **Accept.** Mnemosyne atomically guards the predecessor and establishes the actual next Managed Revision. Report success after synchronous durable confirmation, with cache visibility and reconciliation governed separately. Preserve factual conflict and `Indeterminate` outcomes. [GovernedWriter][writer] · [PersistenceService][service]

Ergon entry, exit and checkpoint handling and Petasos handoff can use this path under their own authority. `Ergon.Processor()` working state stays opaque. Petasos custody, independent Dokimasia findings and authoritative Kleio evidence retain their governing boundaries. [Mneme–Ponos constraint][ponos-isolation] · [Petasos][petasos] · [Dokimasia][dokimasia] · [Kleio][kleio]

## 6. Open decisions for the Solution Architect

1. Which first role and state warrant a durable Deltion? Who owns its semantics, defines the role Topic and policy inputs, and validates transitions? How does the chosen state map to existing Pragma or undertaking definitions and the state owned by Petasos, Themis or Kleio?
2. How should the Deltion point-read and conditional-transition contract be allocated on the existing Mneme–Mnemosyne seam? What proposal and revision information must an accessor submit? What evidence resolves a lost acknowledgement, and which intents, history and receipts must the contract support for retry or recovery?
3. What freshness and cache entry representation does the first role require? Which deployment and failure envelope provides sufficient multi-site durability and recovery evidence? How should resource bounds and contention at expected cardinality and on hot keys be verified?
4. Is `OriginMetadata.sourceSystem` the correct origin slot, and how should reclassification, relocation, scope of `lastActivity`, disposition and holds work for the first role? Which guarantees must survive a change of persistence coordinates?
5. Which exceptional typed value, if any, justifies admission to `roleObjectData`? Who owns its schema, encoding, security, retention and compatibility across versions and sites?

## 7. Recommendation

Use one generic distributed `Mneme.DeltionCache` on the existing Standard Cache infrastructure, following the distributed SummaryCache access and management pattern. Expose roles through lightweight typed facades and static accessors that use governed Mneme access from WildFly or standalone JVMs. For the first approved role, start with bounded `roleAttributeData`, UUID point access and a guarded same-identity transition through Mneme, Mnemosyne and PersistenceService. Apply existing metadata, registration, Themis, factual outcomes and recovery responsibilities. Retain Workflow Cache for transient execution context. Resolve the transition contract, authority and durability proof before application. Defer `roleObjectData` and secondary indexing until a role demonstrates the need. The PoC supports evaluating a native transactional guard. Multi-site proof remains a separate conformance requirement.

This allocation follows AX-04/05 by using existing engines while Mneme coordinates active use and Mnemosyne establishes durable state. Explicit role ownership, Themis enforcement and preservation of audit boundaries apply AX-06/07/08/18. Bounded active copies and reconstructability apply AX-09/10/11. Separate revision, generation, acknowledgement and uncertainty apply AX-14/15. Observable role transitions support AX-16 with their existing work and entity boundaries. The open decisions remain for adjudication under AX-17. Evidence for a later candidate should demonstrate equivalent governed access from WildFly and standalone clients, role checks and isolation of working edits, one winner for competing same-revision writes across eligible instances, stale-fill protection, authorised and denied cross-origin updates, lost-acknowledgement reconciliation, and restore/site-loss behaviour under the approved durability contract. [Architectural Axioms][axioms]

[draft001]: DRP-Deltion-and-DeltionCache-Architecture-Reuse-Assessment.Draft.001.md
[rad126]: ../register/1.1.26/hcrl-1.1.26-001.complete.md
[iu-architecture]: ../register/1.1.25/hcrl-1.1.25-001.complete.md#dr-2
[iu-revisions]: ../register/1.1.25/hcrl-1.1.25-001.complete.md#dr-4
[bl5]: ../register/software-0.1.0/hcrl-software-0.1.0-011.complete.md
[iu]: ../../continuum/application/data-object/class/74ec609de1ae498fbf9d13e4ef8c6cbe.md
[metadata]: ../../continuum/application/data-object/c05b7e37278141488ecc90b9a9ef96eb.md
[standard]: ../../continuum/application/application-function/cfe4e0dbe6894a14841452b731ab9cb8.md
[server]: ../../continuum/technology/system-software/c2b216d461b24d659c202268f0ec7fb7.md
[workflow]: ../../continuum/application/application-function/0bddade1309e426aa84d0cd97c35742a.md
[cache-review]: ../register/1.1.24/hcrl-1.1.24-001.complete.md#dr-3
[summary-earlier]: DRP-Pragma-Publication-and-Subscription.draft.000.002.md#42-selection-realisation-and-handoff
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
[parcel-by-value]: ../../continuum/motivation/constraint/b599ebffaf2f4e9e8deaec2ed98f2cd7.md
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
