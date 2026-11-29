<!-- Copyright (c) 2026 Mark Hunter. SPDX-License-Identifier: GPL-3.0-or-later -->

# Deltion and DeltionCache Architecture Reuse Assessment

**Standing** · Draft 004 for Solution Architect review. This revision records the accepted transactional-access decisions, reconciled with the selected B2 control design, and carries forward the scope decisions in Draft 003. Formal Continuum incorporation remains a separate governance step. [Draft 003][draft003] · [Selected control design][selected-control]

**Basis** · Architecture 1.1.26 (`dc30cfbcc7ad`), `feature/BL-0006-Calliope-Pragma`, development version `0.1.0-SNAPSHOT`

## 1. Existing architecture

Architecture 1.1.26 is a governance release that carries forward the 1.1.25 Continuum. The completed Architecture records establish the standing of the IU, cache, interaction and persistence contracts below. Calliope's accepted BL-0005 development increment supplies concrete Java metadata types. Its direct placement of `CacheLifecycleMetadata` inside Java `InformationMetadata` carries a separate Architecture incorporation obligation. The 1.1.26 architectural allocation is peer `OperationalMetadata` for cache, working and handshake facts, with existing façade projections preserved. [1.1.26 registration][rad126] · [1.1.25 DR-2 and DR-4][iu-architecture] · [BL-0005 acceptance][bl5]

- **InformationUnit and InformationMetadata.** An IU has a governed UUID, a distinct IU Topic and exactly one immutable `InformationRepresentation`. A governed transformation creates a new IU. The Mnemosyne-established persisted revision belongs to the IU and is distinct from Mneme's operational revision, and from Active Generation, which identifies an individual active manifestation. InformationCoordinates identify logical persistence gateway, gateway endpoint, information location and information owner. Origin and security are separate concerns. Portable Content supports text, binary and an opaque reference. [InformationUnit][iu] · [InformationMetadata][metadata] · [1.1.25 DR-4][iu-revisions]
- **Standard Cache and SummaryCache terminology.** The accepted name is `Mneme-Standard-Cache`, the lightweight distributed cache for IU Summaries, references and active coordination. Earlier Pragma discussions call the distributed summary-access pattern `SummaryCache`. The later Pragma draft leaves the label's formal correspondence and the placement of Pragma summaries open. This assessment uses *distributed SummaryCache pattern* to refer to this reuse direction and retains the accepted `Mneme-Standard-Cache` name and scope. An IU Summary is the same IU/version with exactly `InformationRepresentation.Content` omitted. Its opaque Content reference stays in `ContentMetadata`. Governed summary reads/search and coherent writer results can populate it. Mneme manages population, refresh, invalidation and eviction. [Standard Cache][standard] · [1.1.24 DR-3][cache-review] · [Earlier SummaryCache discussion][summary-earlier] · [Pragma publication draft §4.2][summary-label]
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

Deltion is the proposed Java representation of a logically shared, mutable CoreObject. One record shape supports different operational roles through `role : Topic`. Typed role facades wrap this representation through composition. Controlled transactions change the current business state under the same `id`. A new Managed Revision records a durably accepted change to that Deltion. Governed IU representations retain their immutability, and IU references retain their governed identities and version semantics.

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
| `roleAttributeData` | `Map<String, String>` | Sole representation of role-specific operational data. Mutable through governed transitions. |

Reuse the five individual Calliope metadata value classes where their contracts fit, replacing immutable values through the responsible boundary. This reuse does not require the whole IU `InformationMetadata` aggregate. Cache reads, loads, eviction and recovery leave `lastActivity` unchanged. Where AX-06 applies, establish the authoritative role owner and credibility explicitly. Origin, location, classification, security requirements and Managed Revision do not establish that authority. [Calliope metadata values][java-types] · [AX-06][ax06]

### HarmoniaCoreObject scope

The Solution Architect excluded both `LogEvent` and `AuditEvent` from HarmoniaCoreObject after reviewing Draft 002. Both remain outside the Deltion role set and DeltionCache.

- **LogEvent.** The logging strategy describes an in-JVM Log-Satellite, a logging messaging fabric, independently deployed rsyslog-based Log-Servers and common Log-Persistence outside Mnemosyne. The strategy has the standing of proposed architectural input. A LogEvent may carry correlation references to Deltia or InformationUnits while the event stays within the logging boundary. [Logging middleware strategy §§2.1–2.3][logging-strategy]
- **AuditEvent.** Kleio retains governed authoritative capture and management of the native FHIR AuditEvent representation. Its immutable authoritative evidence and fail-closed capture obligations continue to apply. [Kleio][kleio] · [AuditEvent immutability][audit-immutable] · [AX-07 mandatory capture][ax07]

## 3. Reuse matrix

| Existing mechanism | Applicability | Required difference and rationale |
| --- | --- | --- |
| Façade registration and Store discovery using Topic/TopicMask | **Adapt** | Use the same configured instance/site identities, eligibility, complete required coverage and shortfall alarms for an approved Deltion capability. Define the role and contract declarations explicitly because IU registrations imply participation in the five IU contracts. Different eligible instances must resolve the same logical Deltion authority. [Store][store] |
| IU identity, Summary keys and search | **Adapt** | Use `id` as stable Deltion identity in its own key space. `role` is classification and an optional bounded secondary selector. Search or uniqueness beyond point lookup requires an explicit role need and disclosure contract. The IU SummarySearch domain supplies no index over arbitrary Deltion map entries. [InformationUnit][iu] · [1.1.24 DR-1][interaction] |
| Distributed SummaryCache pattern and Standard Cache machinery | **Reuse infrastructure, adapt the logical facility** | Use existing Infinispan Server/Hot Rod and Mneme's cache management for a single logical DeltionCache. Provide governed access from WildFly and standalone JVMs. Keep physical configuration and topology subject to the existing qualifications. [Standard Cache][standard] · [Infinispan Server][server] |
| Standard Cache residency and eviction | **Adapt** | Reuse admission, bounds, refresh, eviction and reload. Consider small by-value snapshots or references where the role and freshness contracts permit. The IU Summary structure remains specific to IUs. Classify Deltion residency by need, sensitivity and lifetime, and preserve accepted transitions and pending durable obligations through eviction. [Standard Cache][standard] |
| Workflow Cache and execution locality | **Reuse unchanged** for transient context | Keep per-JVM working context and pinned IU inputs. Shared Deltion state and exclusive modification ownership use the distributed Mneme path. Transaction-local working state is private to its owner. Preserve existing Ergon and DigitalTwin execution boundaries. [Workflow Cache][workflow] |
| Operational revision and Active Generation | **Adapt** | Reuse active coordination and generation per manifestation. A valid reload may create a new Active Generation for the same Managed Revision. A failed fill or convergence must not publish a valid generation. Mneme's operational revision, where used, remains a third concern. [1.1.25 DR-2 and DR-4][iu-architecture] |
| Synchronisation and cache coherence | **Extend** | Publish only complete committed representations through the governed cache path. Coherent ordinary reads may lag, and durable Success is independent of global resource-cache propagation. New transaction acquisitions retrieve authoritative current state. [Standard Cache MC-01–05][standard] · [Selected control design][selected-control] |
| Governed retrieval and update | **Extend** | Reuse governed point retrieval, freshness/wait and factual Outcome patterns. Ordinary reads need no exclusive ownership. A successful acquisition retrieves current state through Mnemosyne, and the holder then reads its private transactional state. Submit the complete same-identity change with its expected Managed Revision through the governed path. The IU contracts retain their existing semantics. [GovernedReader][reader] · [GovernedWriter][writer] |
| Application-facing governed Mneme access | **Adapt** | Static role-specific accessors delegate to the same logical DeltionCache and confirm the expected role before returning a live typed facade. Mutations occur through an explicit facade transaction scope. The accessors own no distributed storage. [Themis][themis] · [Host enforcement constraint][enforcement] |
| Transition concurrency and PersistenceService | **Extend** | Mneme coordinates per-Deltion ownership using the dedicated B2 control cache. Mneme conditionally admits only a valid `ACTIVE` grant before its application deadline. Mnemosyne establishes the accepted next state and actual Managed Revision atomically through the existing GPF/adapter path. Preserve coherent state and revision on changeover. [Selected control design][selected-control] · [Mnemosyne][mnemosyne] · [PersistenceService][service] |
| Recovery and restoration | **Adapt** | Reconstruct confirmed state and required checkpoints from authoritative records and durable work. Establish the effect of an uncertain commit through authoritative correspondence and durability evidence. A higher revision alone leaves the request `Indeterminate`. Preserve the common Ergon recovery boundary and fence expired owners before allowing further modification. [1.1.24 DR-1 and DR-3][interaction] · [Accepted work durability][accepted-work] |
| Authorisation and audit | **Reuse unchanged** for enforcement, **adapt** the policy inputs | Reuse authenticated context, default-deny Themis, protected disclosure and Kleio's mandatory capture. Evaluate the requested action against the role, recorded security requirements and applicable lifecycle. A different originating application has no bearing on eligibility except under an explicitly governed policy. [Themis][themis] · [AX-07 mandatory capture][ax07] |

## 4. Architectural gaps

1. **Same-identity authoritative transition.** Authoritative Deltion creation retains the atomic UUID absence check. A registered, transaction-managed Deltion has an explicit B2 control record protected from automatic expiration and eviction. An absent control record cannot initialise ownership. The Deltion transition uses Mneme's admission guard and Mnemosyne's authoritative expected-revision guard through the existing persistence boundary. The five accepted IU contracts retain their IU scope. Transaction Success requires applicable synchronous multi-site durability. Preserve a known durable outcome if cache publication fails and preserve uncertainty where the outcome is unknown. Recover through the existing persistence-operation contract before any potentially accepted request is repeated. The Hestia cluster description advertises asynchronous write-behind, which cannot serve as this acknowledgement path. [Selected control design][selected-control] · [1.1.24 DR-1][interaction] · [GovernedWriter][writer] · [PersistenceService][service] · [Hestia cluster description][hestia]
2. **Authority, lifecycle and relocation.** Assign the role owner and define who can change which state, how immutable security requirements interact with later reclassification, and which history, receipts and checkpoints survive retirement or restore. A coordinate change must preserve one authoritative destination for the identity throughout handover, including in-flight writes and reloads. Site placement and consistency must satisfy the approved failure envelope. With two eligible durable sites, losing one prevents new multi-site write Success without another eligible site or explicit contract disposition (MC-05). [AX-05][ax05] · [AX-06][ax06] · [Standard Cache][standard]

## 5. Role-specific management

- **Deltion** carries common identity and metadata and stores role-specific operational data in `roleAttributeData`. Mneme manages the active state and Mnemosyne establishes durable state.
- **Typed role facades** such as `Pragma` wrap a Deltion and provide a live interface to its managed identity. They proxy applicable common attributes and convert between strongly typed Java values and named strings. They expose a synchronous transaction scope and validate role-specific inputs. Authority and persistence stay with the governed path. [Pragma model draft][pragma-draft] · [Host enforcement constraint][enforcement]
- **Static role-specific cache accessors** such as `PragmaCache` delegate to the configured governed Mneme access path with the caller's established security context. After an authorised lookup, the accessor verifies the expected `role : Topic` before returning a facade. Wrong-role and other lookup outcomes must respect the governing disclosure contract. All accessors share one logical DeltionCache. [Themis][themis] · [Standard Cache][standard]

```java
Pragma pragma = PragmaCache.get(id);

// Ordinary getter: no transaction required
String state = pragma.getState();

// Temporally sensitive business operation
try (var tx = pragma.beginTransaction()) {
    if ("READY".equals(pragma.getState())) {
        pragma.setState("RUNNING");
        pragma.setAssignedErgon(ergon);
    }

    tx.commit();
}
```

`PragmatosisCache.get(id)`, `NoesisCache.get(id)` and `PetasosParcelCache.get(id)` illustrate the same lookup pattern. The example specifies transaction semantics. Method signatures and the role attribute schema remain detailed design. Explicit transaction commit supersedes the earlier facade-wide update operation. A role outcome and a factual persistence `Outcome` retain their respective meanings. `PetasosParcel` facade access preserves the existing by-value transport and Petasos custody. [PetasosParcel transport constraint][parcel-by-value] · [Petasos][petasos]

```text
Pragma / Pragmatosis / other typed facades
                  |
    Static role-specific cache accessors
                  |
          Mneme.DeltionCache
                  |
              Mnemosyne
                  |
           PersistenceService
```

### Transaction ownership and access

- **Getters.** Outside a caller-owned transaction, getters return coherent committed state under the cache freshness contract and acquire no exclusive transaction lock. Other readers may observe an earlier committed representation during a transaction or while publication lags after completion. They never see an owner's private changes or an intermediate combination of attributes. Inside the caller's transaction, getters see its working state, including any uncommitted edits.
- **Setters.** Each setter requires an active transaction owned by the calling execution context. It throws an appropriate exception if that condition fails. Holding a facade reference conveys no ownership. A setter modifies only the transaction's working state and initiates neither publication nor durable persistence.
- **Acquisition and ownership.** `beginTransaction()` conditionally transitions the Deltion UUID's explicit B2 record from `AVAILABLE` to `ACTIVE` and retrieves authoritative current state through Mnemosyne before returning success. This is a distributed contract across WildFly and standalone JVMs. It supports bounded waiting, failure, expiry of unsubmitted work, explicit rollback and exception-safe cleanup. Read-only and empty transactions are permitted. A missing or untrustworthy record blocks acquisition. R1/R2 uses native Infinispan conditional operations with Mneme client-side orchestration. Execution-context binding and the deadline race are subject to implementation qualification. [Selected control design][selected-control]

The **current accepted state** is the coherent Deltion value visible under the freshness contract. **Managed Revision** is its authoritative version established by Mnemosyne. **Active Generation** identifies an active cache manifestation and can change on reload independently of Managed Revision. **Transaction ownership** grants one execution context exclusive modification rights for one Deltion. Any **ownership or fencing token** proves or bounds that grant independently of the state's revision and cache generation. The owner's working state remains private until the complete transition is accepted and published. [AX-05][ax05] · [1.1.25 DR-4][iu-revisions]

### Commit, rollback and failure

1. Validate the grant, `ACTIVE` phase, application deadline, proposed state, Themis authorisation and applicable role rules. Conditionally admit the change using `ACTIVE → COMMITTING`.
2. Submit the complete proposed change through the existing persistence path with its expected Managed Revision. Mnemosyne accepts the change atomically and establishes the actual Managed Revision. Several attribute changes become accepted together.
3. Resolve the factual persistence outcome and conditionally return the matching resolved grant to `AVAILABLE`. Successful persistence requires synchronous durability confirmation. Ordinary resource-cache publication can lag.

Rollback or expiration of unsubmitted `ACTIVE` work discards its private state and conditionally returns its grant to `AVAILABLE`. Once admitted, `COMMITTING` holds ownership past the application deadline until definitive resolution through the existing persistence-operation recovery contract. A lost acknowledgement leaves the outcome uncertain unless governing evidence resolves it. Reloading the current committed representation alone cannot establish that earlier work has stopped. Loss of trustworthy control history closes admission until reconciliation establishes safe resumption. Only committed representations may be published. [Selected control design][selected-control] · [GovernedWriter][writer] · [PersistenceService][service] · [AX-15][ax15]

Ergon entry, exit and checkpoint handling and Petasos handoff can use this path under their own authority. `Ergon.Processor()` working state stays opaque. Petasos custody, independent Dokimasia findings and authoritative Kleio evidence retain their governing boundaries. [Mneme–Ponos constraint][ponos-isolation] · [Petasos][petasos] · [Dokimasia][dokimasia] · [Kleio][kleio]

## 6. Open decisions for the Solution Architect

1. Which first role and state warrant a durable Deltion? Who owns its semantics, defines the role Topic and policy inputs, and validates transitions? How does the chosen state map to existing Pragma or undertaking definitions, and where are the boundaries with Petasos and Themis?
2. Is `OriginMetadata.sourceSystem` the correct origin slot, and how should reclassification, relocation, scope of `lastActivity`, disposition and holds work for the first role? Which guarantees must survive a change of persistence coordinates?

Transaction ownership, ordinary-read freshness and recovery allocation are settled for this design. Deployment, deadline races, recovery and current initialisation are bounded R1/R2 qualification work. [R1/R2 implementation qualification][control-qualification]

## 7. Recommendation

Use one generic distributed `Mneme.DeltionCache` on the existing Standard Cache infrastructure, following the distributed SummaryCache access and management pattern. Expose live typed facades through static accessors that use governed Mneme access from WildFly or standalone JVMs. Start with bounded `roleAttributeData`, UUID point access and per-identity transactional modification through Mneme, Mnemosyne and PersistenceService. Apply existing metadata, registration, Themis, factual outcomes and recovery responsibilities. Retain Workflow Cache for transient execution context. Apply the selected B2 control design with native conditional operations and Mneme client-side orchestration. Defer secondary indexing until a role demonstrates the need. The PoC supports evaluating a native persistence guard. Multi-site durability and distributed transaction behaviour require separate conformance evidence. [Selected control design][selected-control] · [R1/R2 implementation qualification][control-qualification]

This allocation follows AX-04/05 by using existing engines while Mneme coordinates active use and Mnemosyne establishes durable state. Explicit role ownership, Themis enforcement and preservation of audit boundaries apply AX-06/07/08/18. Bounded active copies and reconstructability apply AX-09/10/11. Separate ownership, revision, generation, acknowledgement and uncertainty apply AX-14/15. Observable role transitions support AX-16 with their existing work and entity boundaries. The role-specific open decisions remain for adjudication under AX-17. Qualification should establish equivalent governed access from WildFly and standalone clients, isolation of working edits, authorised and denied cross-origin updates and the selected design's transaction invariants. [Architectural Axioms][axioms] · [R1/R2 implementation qualification][control-qualification]

[draft003]: DRP-Deltion-and-DeltionCache-Architecture-Reuse-Assessment.Draft.003.md
[selected-control]: DRP-Deltion-Transaction-State-Representation-Comparison.Draft.000.001.md#8-accepted-transaction-control-design-and-r1r2-implementation
[control-qualification]: DRP-Deltion-Transaction-State-Representation-Comparison.Draft.000.001.md#9-bounded-r1r2-implementation-qualification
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
[logging-strategy]: DRP-Harmonia-Logging-Middleware-Strategy-rsyslog.md#2-architectural-decisions-and-constraints
[pragma-draft]: DRP-Calliope-Pragma-Information-Model.Draft.000.001.md
[core-exploration]: DRP-Harmonia-Core-Object-State-Management.Exploration.001.md#3-core-object-classification
[java-types]: ../../../calliope/src/main/java/net/fhirfactory/harmonia/model/core/information/entity/datatypes/
[hestia]: ../../../hestia/mneme-cluster/pom.xml
[axioms]: ../../governance/architectural-axioms.md
[ax05]: ../../continuum/motivation/principle/0412a2084f0145babc4f022c71fea65f.md
[ax06]: ../../continuum/motivation/principle/952c3b6148ce4fce94b69f99a0c2fec7.md
[ax15]: ../../continuum/motivation/principle/ef8abbaec37e4890ad78b9f263e67906.md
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
