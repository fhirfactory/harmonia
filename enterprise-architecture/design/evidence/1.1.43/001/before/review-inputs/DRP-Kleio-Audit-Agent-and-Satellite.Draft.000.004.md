<!-- Copyright (c) 2026 Mark Hunter. SPDX-License-Identifier: GPL-3.0-or-later -->

# Kleio Audit Agent and Audit Satellite — Common Capture Contract

**Design Review Proposal** · Draft.000.004 · Proposed for governed Architecture Review  
**Date** · 2026-12-17 (Australia/Sydney)  
**Predecessor** · [Draft.000.003](DRP-Kleio-Audit-Agent-and-Satellite.Draft.000.003.md)  
**Basis** · Architecture 1.1.42; accepted foundational reconciliation [HCRL 1.1.29/001, DR-2–DR-4][hcrl-129]; restricted engineering baseline [software-0.0.2/001][hcrl-002].  
**Target** · BL-0015, software 0.0.3, branch `feature/BL-0015-Kleio-Implementation`. Audit Viewer remains software 0.0.7; Paradeigma integrated assurance remains software 0.0.4 under the [maintained delivery roadmap][roadmap].

## 1. Purpose, standing and refinement

This successor consolidates the Solution Architect's conceptual design directions from the Kleio implementation preparation discussion of 17 December 2026. It preserves the accepted architecture for capture, intrinsic mandatory capture authority, durable persistence, security, failure handling and subsystem ownership. It refines the proposed common input model and developer API. It does not itself change the canonical Architecture Continuum, allocate a new Architecture release, establish an HCRL disposition or authorise software development.

Draft 003 was accepted as an input to the scoped Architecture 1.1.29 reconciliation; its own outstanding status statements predate that reconciliation. The governing accepted provisions are in the Continuum and completed HCRL. This successor does not reopen accepted direct Kleio persistence, the bounded Themis journal, or the retirement of mandatory shared Artemis staging. It supersedes the earlier illustrative occurrence-oriented API only subject to governed reconciliation. Its use of AuditParcel does not retire the underlying concept of an auditable occurrence or the existing Themis journal contract.

## 2. Scope and ownership

Kleio captures, constructs, establishes, preserves and provides governed retrieval of authoritative immutable FHIR AuditEvent records. The audit subject is point-in-time information of semantically significant interest. The captured information may describe an activity, information state, decision, observation, transaction, configuration, relationship or other subject. Kleio is not an activity-processing, workflow, decision evaluation or assurance engine.

**Audit is not Logging. Logging is not Audit. Audit is not Assurance. Assurance is not Audit.** Dokimasia may consume audit evidence for independent assurance; no assurance decision or domain interpretation is assigned to Kleio. Echo remains the diagnostic logging owner; Kybernetes governs operational status, permissions and recovery; Themis governs security. Authoritative operational state and decisions remain with their domain owners.

Kleio's own capture, durability and recovery do not depend on Mneme/Mnemosyne. Governed source information may be referenced where its relevant historical state is reliably resolvable; otherwise preserve the necessary information to maintain longitudinal audit evidence. A source dependency required to establish the evidence must not be silently ignored. Preserve uncertainty and the mandatory capture gate.

Calliope owns the common AuditParcel information model. Neither AuditParcel nor AuditParcelContent nor the FHIR AuditEvent is required to be an InformationUnit or inherit HarmoniaCoreObject. The common capture path is independent of FHIR libraries. Clients supply information; Kleio constructs and owns the authoritative native FHIR representation. Internal models and prepared indexes are not substitute audit authorities.

## 3. AuditParcel information model

The Solution Architect selected **AuditParcel** rather than AuditOccurrence or AuditPackage as the name of the transportable information structure. The parcel represents evidence and its audit capture-to-persistence lineage, not the domain's Journey, activity or transaction.

| Attribute | Candidate Java type | Multiplicity | Meaning |
| --- | --- | --- | --- |
| identifier | UUID | 1 | Stable identity of the parcel, assigned at initial capture and preserved across retry, buffering, transport and reconciliation. |
| timeCaptured | Instant | 1 | Time at which the originating component captures the represented information; not necessarily the time of the underlying activity or subject state. |
| timePersisted | Instant | 0..1 before persistence; 1 in the authoritative established representation | Kleio-established time attributable to authoritative durable persistence. No value representing confirmed persistence may be asserted on mere receipt, dispatch or buffering. |
| origin | SoftwareComponentInstanceReference | 1 | Component instance originally capturing the information. |
| routing | Map<Integer, SoftwareComponentInstanceReference> | 0..* | Sequence-indexed routing references, including the final Kleio component instance at establishment. |
| classification | Topic | 0..1 | Optional replicated classification of the contained information, not a separate audit event or activity taxonomy. |
| information | AuditParcelContent | 1 | Captured information and its content-integrity checksum. |

Conceptual Java shape (not a prescribed mutable implementation):

```java
class AuditParcel {
    UUID identifier;
    Instant timeCaptured;
    Instant timePersisted;
    SoftwareComponentInstanceReference origin;
    Map<Integer, SoftwareComponentInstanceReference> routing;
    Topic classification;
    AuditParcelContent information;
}

class AuditParcelContent extends InformationRepresentation {
    String auditChecksum;
}
```

### 3.1 Identity, lineage and time

Reuse Calliope's existing `net.fhirfactory.harmonia.model.core.operations.entity.datatypes.SoftwareComponentInstanceReference` for the origin and routing values. Its identity tuple is the case-sensitive solution namespace, complete versioned component Topic and instance UUID. Do not reduce this to just a UUID or introduce another component identity model. Runtime attribution and authenticity must be established by the relevant governed security and transport mechanisms; a reference value alone grants no authority.

Routing replaces the separate intermediary list and final-component attribute. Ordering is determined by integer sequence keys, not map iteration order. The same component may appear at multiple positions. The originating component remains separately attributable. The final Kleio component reference is recorded in routing on the successful capture path. The routing describes the audit parcel's traversal, not the traversal of the audited subject. The precise sequence allocation, defensive copying and distributed retry/route enrichment rules are bounded engineering details; ensure established immutable history cannot be rewritten by a retry.

Both timestamps belong to AuditParcel. Preserve the capture time unchanged. Kleio is responsible for the persisted time; on failed or unconfirmed establishment do not claim durable completion or invent a commit timestamp. Establish actual database timestamp semantics and acknowledgement correspondence in the implementation contract. Clock skew, arrival order and delayed batches do not demonstrate causal ordering, completeness or a total distributed timeline.

### 3.2 Classification

Classification is part of the semantics of the contained information. The originating developer or Agent may extract that classification and replicate it as optional Topic metadata, supporting governed indexing, filtering and retrieval. Kleio does not infer a new domain classification or reinterpret the information. Where both supplied and extractable classifications are present, establish their correspondence and avoid silently introducing conflicting classifications. Resolve any policy consequence of missing or inconsistent classification through the governing Themis contract. No universal activity taxonomy is introduced.

### 3.3 Content representation and checksum

Reuse the existing Calliope container metadata, content metadata and Content carrier through the agreed inheritance of AuditParcelContent from InformationRepresentation. The latter currently is final, uses a private constructor and is documented in terms of an IU. A bounded Calliope refinement is therefore required: make the representation safely extensible without weakening its existing validation, immutable construction, defensive copying, representation identity or IU transformation invariants. Address equality/hash-code symmetry and subclass integrity explicitly. Do not convert AuditParcel into an IU, broaden existing IU mutation authority or duplicate the whole representation model.

The auditChecksum is a String calculated over the **actual Content payload only** at initial capture. It excludes the container and content metadata, parcel attributes and routing. For a reference carrier, the checksum refers to the resolved content bytes at the relevant captured state, not the reference locator text. Preserve the checksum across transmission, retry and persistence. Validate the content bytes against it; missing, inaccessible or mismatched evidence may not be reported as confirmed capture. The algorithm, text-to-byte encoding, digest representation, size limits and bounded verification path remain engineering specifications. Use a governed interoperable encoding and document the exact bytes covered. A checksum is content-integrity evidence, not by itself proof of actor authenticity, protection of the entire parcel, or assurance of the audited subject.

Respect existing longitudinal preservation: reference reliably resolvable authoritative historical information by default; replicate only necessary evidence where historical resolution cannot be guaranteed. The implementation must establish what is captured for the InformationUnit overload and how it preserves identity, version, provenance and relevant temporal context without silently using mutable live data or requiring a general Mneme dependency. No arbitrary duplication of the entire IU is implied by the overload.

## 4. Developer-facing Audit Agent

The common developer API exposes three overloads agreed with the Solution Architect:

```java
public interface AuditAgent {
    AuditCaptureOutcome auditContent(
        SoftwareComponentInstanceReference me,
        InformationUnit informationUnit
    );

    AuditCaptureOutcome auditContent(
        SoftwareComponentInstanceReference me,
        ContainerMetadata containerInfo,
        ContentMetadata contentInfo,
        String data
    );

    AuditCaptureOutcome auditContent(
        SoftwareComponentInstanceReference me,
        ContainerMetadata containerInfo,
        ContentMetadata contentInfo,
        String data,
        Topic classification
    );
}
```

Developers supply the origin reference and information to audit, and optionally explicitly replicate a classification for the raw-content overload. The Agent constructs and validates the parcel, establishes identity and initial capture time, preserves or extracts the appropriate representation and classification, calculates content checksum, applies governed filtering/security and submits to its Satellite. It does not expose FHIR construction, JGroups, batching, retry or database mechanics to developers. The model and the logical contract are usable by WildFly, standalone JVM and Python participants. Java signatures describe the agreed Java-facing API; cross-language wire representation and participation mechanism need verification.

The capture outcome reports the status of the **audit capture**, not an activity or subject outcome. Preserve the distinction among definitive filter, denied capture, confirmed durable capture, asynchronous admission/pending dispatch, confirmed failure, and indeterminate durable outcome as applicable. These are semantic distinctions, not yet an approved enumeration. Normal mandatory capture must not return successful durable confirmation before Kleio establishes and acknowledges persistence. The earlier illustrative generic captureAudit(priority, granularity, occurrence) signature is not the new developer-facing interface. The effective capture policy must nevertheless continue to supply the governed priority, granularity and mandatory obligations; the source and binding of these instructions to the three agreed overloads remain to be specified (see §11). Do not add public overloads or weaken mandatory policy silently.

## 5. Priority, granularity, threshold and batching

Preserve the Draft 003 semantics.

Granularity: VERY_FINE → FINE → NORMAL → COARSE → ANECDOTAL. This is the declared resolution of audit evidence, not the IU Information Quality grade or its integrity. Coarse or anecdotal evidence may not establish detailed reconstruction; the Agent and Satellite do not interpret the audited subject to invent its resolution.

Deployment AuditLevelAssignment specifies the threshold for optional capture: COARSE filters finer optional occurrences and includes COARSE and ANECDOTAL. MANDATORY bypasses the ordinary threshold. Effective component-specific configuration and governance remain bounded specifications.

| AuditPriority | Capture and dispatch intention |
| --- | --- |
| MANDATORY | Synchronous confirmed authoritative durable capture; bypass ordinary threshold, best-effort loss and deferred batching; explicit failure/indeterminate outcome and fail-closed gating. |
| HIGH | Expedited ordinary submission; do not wait behind local medium/low batches. |
| MEDIUM | Ordinary configured dispatch; batching/streaming may apply. |
| LOW | Eligible for deferred bounded buffering, batching or streaming under governed policy. |

Priority governs urgency and (for MANDATORY) the required durable confirmation. Granularity governs resolution and optional selection. Neither determines domain meaning, nor does either authorise disclosure. Binding of effective priority/granularity is capture instruction/policy, not an intrinsic attribute of the AuditParcel information model. A caller or deployment threshold may not weaken a policy-mandated capture.

Satellite dispatch can be individual, batched or streamed subject to these constraints. Batches preserve distinct parcel identities and outcomes. Buffers and waiting are bounded. Any permitted loss is explicit and governed; no priority label alone licenses silent loss. Local buffer admission, JGroups acknowledgement and broker staging are not authoritative capture.

## 6. Audit Satellite and Kleio Central

```text
Originating component
        |
  local Audit Agent
        |
  local Audit Satellite (JGroups client/member)
        |
 authenticated and encrypted JGroups
        |
  Kleio Central cluster
        |
  Kleio-owned store on Harmonia-core PostgreSQL HA pair
```

Agent and Satellite are distinct logical responsibilities, not necessarily distinct deployed processes. The Satellite is a JGroups client/member participating in the Kleio cluster. It owns submission, bounded eligible buffering, batching/streaming, acknowledgement correlation and retransmission. Kleio Central owns validation, construction of the authoritative FHIR AuditEvent, durable capture, identity reconciliation and governed retrieval.

The **Echo Satellite and Echo Central implementation** is the reference pattern for the distributed machinery. Investigate reuse of their established cluster participation, member selection, sync/async dispatch, buffering, acknowledgement correlation, retry, deployment configuration and supervision patterns, without coupling audit to logging as a substitute authority or copying delivery assumptions inappropriate for audit. Use shared infrastructure only where its responsibility and dependency boundaries permit.

Native JGroups authentication and encryption are required. Themis governs the relevant operations, including capture, resend, status, persistence and retrieval; membership and transport delivery establish neither authority nor durable outcome. Kleio directly establishes audit records in its own authoritative store on the Harmonia-core PostgreSQL HA pair, which backs one logical audit authority. No other foundational subsystem may write audit records simply because it shares the pair. Distinguish this from genuinely independent audit targets; do not claim replication/convergence between those targets.

## 7. Themis invariant and essential journal

**Nothing bypasses Themis.** Mandatory capture uses Kleio's governed intrinsic platform authority; audited identities and origin references are evidence, not the authority under which mandatory persistence occurs. Capture of a denied action must not be incorrectly denied merely because the audited actor cannot perform the subject operation. Apply the relevant provider enforcement and actual capture authority. No mandatory override of Themis is introduced. Governed retrieval/disclosure is separately authorised.

Themis owns the existing protected durable journal for essential bootstrap and recovery, operating independently of PostgreSQL and Kleio. Kleio later validates and imports journal source occurrences with their stable identity, original time, actor/context and recorded outcome, reconciling replay before establishing immutable authoritative FHIR AuditEvents. Retain source evidence where validation/import is incomplete or unconfirmed. The journal is not a successful Kleio capture, nor a general escape from the mandatory normal-operation gate. The mapping of existing Themis Occurrence into AuditParcel must preserve original recorded time and its meaning; do not invent missing times or replace journal identity with a new unrelated capture identity.

Integrate the existing MandatoryAuditCapture port and journal mechanisms without transferring their ownership to Kleio or using boolean failure to erase durable-outcome uncertainty inside Kleio. Preserve the external gate: only confirmed authoritative durable capture qualifies normal mandatory operations. Essential journal and ordinary operation obligations remain distinct.

## 8. Durable capture, replay, immutable history and operational recovery

Authoritative capture success requires durable commitment by Kleio and a correlated confirmation. An uncertain database commit remains uncertain; reconcile using stable parcel identity and the immutable captured assertion. A repeated submission of the same assertion must not establish duplicate authoritative events. Conflicting content under the same identifier must not overwrite an event or be acknowledged as the original assertion. Checksum alone does not establish identity of the entire assertion. Establish the treatment of mutable routing enrichment and persistence-assigned fields separately from original assertion identity. Any required correction or qualification is a new AuditEvent referring to the previous one, never an in-place edit.

Distinguish receipt, dispatch, durable persistence and acknowledgement; preserve original capture and persisted time in successful replay responses. FHIR AuditEvent is the authoritative representation; define the mapping of the parcel, checksum and routing metadata to permitted native/associated information as required. Preserve captured information without claiming that every internal structure is itself FHIR. Source references, retained evidence, indexes and prepared historical views must remain distinguishable. The API does not require the developer to build FHIR resources or interpret an activity/assurance taxonomy.

Failure of mandatory capture withholds dependent normal processing and triggers the applicable operational failure evidence and essential-service rule. The accepting service must not fabricate success. Themis or other consuming component reports its observed failure via the existing Kybernetes supervision architecture. Kleio establishes capture outcomes; Kybernetes alone reconciles operational causes, supervises restoration, decides operational status and grants processing permission. Total loss of the database pair invokes the established halt contract. Do not introduce a second recovery authority or separate audit recovery protocol.

The outstanding K01 and K03 obligations are allocated to software 0.0.3 before dependent use under [BL-0014][bl14] and [outstanding issues][kissues]:

- K01: bind recovery evidence to the actual affected function, scope, starting decision and confirmed outcome through commit. Unrelated/expired/conflicting evidence cannot clear a live cause; all relevant causes must be resolved. Distinguish capture and journal reconciliation from Kybernetes clearance.
- K03: bind Themis operations to the current operation designation, host permission and host-local Satellite authority; preserve ordinary denial and bounded essential bootstrap/recovery. Verify expiry, revocation and denied operations. Use existing host control and evidence mechanisms.

K12 and K13 apply to exact-candidate integration/conformance checks and evidence. Do not expand the increment into wholesale Kybernetes remediation. Preserve first-dependent-use prerequisites and the integrated Paradeigma 0.0.4 campaign.

## 9. Petasos and Mneme contribution

The authoritative Pragmatosis commit through Mneme/Mnemosyne establishes recoverable work; it is a significant auditable occurrence. The owning component supplies the relevant Pragmatosis and target Ergon reference as contained evidence or governed metadata. Subsequent Petasos/Artemis execution can contribute distinct significant audit information under applicable policy. This does not embed Pragmatosis or activity semantics in the general AuditParcel model.

The shared Artemis transaction staging proposal remains retired as a requirement. Queueing, routing execution, delivery, retry and timeout remain with Petasos/Artemis; an already committed work record and its recovery obligations survive missing or indeterminate audit capture. Withhold dependent progression or success claims when capture is required; reconcile work and audit independently. Mneme contributes information access and other semantically significant evidence but never becomes an audit authority. Owning algorithms and taxonomies are implemented or verified in their allocated increments.

## 10. Proposed 0.0.3 scope and assurance

Subject to BL-0015 and Test Plan agreement:

- Calliope AuditParcel/AuditParcelContent, representation extensibility and immutable model tests.
- Three Agent overloads, governed filtering/capture instruction binding and Satellite delivery.
- Kleio Central cluster participation, FHIR construction and immutable PostgreSQL capture; governed retrieval foundation, not a viewer.
- Stable identity, content verification, exact confirmation and duplicate/conflict/uncertain commit reconciliation.
- Existing Themis port/journal integration and mandated Kybernetes K01/K03 work.
- Runnable deployment and applicable Java/Python interoperability evidence, with explicit disposition where necessary.
- Educational class/method/field documentation, failure and concurrency invariants, module README and runtime deployment/configuration documentation as normal engineering deliverables.

The maintained Test Plan must trace actual executable results to acceptance criteria. Include negative cases for validation, checksum mismatch, classification and origin trust boundaries, stable identities and conflicting replays, concurrent and batch outcomes, filtering/priority, unauthorised operations, response loss around commit, authoritative database failover, unavailable capture, journal replay and the K01/K03 bindings. Verify actual source bytes and transport/deployment configuration, not solely test doubles. Distinguish unit, component, integration and live distributed verification from deferred System cases. Run exact-candidate solution-wide regression and relevant architecture/implementation conformance. Retain failures, timeouts, unresolved evidence and limitations.

Audit Viewer is scheduled separately for 0.0.7. Full integrated System assurance through maintained Paradeigma remains the mandatory 0.0.4 checkpoint. Preserve THEMIS-RECOV-0004, LOGGING-SYSTEM-0002 and applicable Kybernetes obligations; no deferral counts as a pass.

## 11. Bounded implementation specifications and remaining decisions

The conceptual design is coherent and agreed in discussion; the following details require evidence-backed specification or, where materially architectural, explicit Solution Architect disposition before affected implementation:

1. Safe InformationRepresentation extensibility and exact audit content construction/longitudinal capture for both source forms.
2. Checksum algorithm, bytes/encoding, canonical wire format, field limits, route sequencing and commit-time semantics.
3. Effective policy/configuration source and mapping for AuditPriority/AuditGranularity without exposing transport mechanics or silently adding developer methods. Confirm how the Themis mandatory port invokes capture with its explicit obligation.
4. Outcome vocabulary and Java/Python contract, including pending/filtered/denied/failed/indeterminate versus confirmed durable capture.
5. FHIR release and authoritative mapping, including classification, content, required native fields and historical evidence correspondence; do not invent subject semantics to satisfy a FHIR mapping.
6. Echo machinery suitability, concrete cluster topology/member selection, batching limits and bounded retry/acknowledgement design; exact persistence/HA and governed retrieval implementation.
7. Themis operation vocabulary and applicable protection requirements, production K01/K03 integration and exact-source verification.

Treat these as bounded engineering preparation, not grounds for reopening the architecture generally. Where the established authority does not settle a material semantic choice, raise that specific question under AX-17. Record candidate architecture changes through the repository's governed review and provenance process. No acceptance or architectural release increment is presumed by this DRP.

## 12. Authorities and related proposals

- [Canonical Kleio component][kleio-authority] and [fail-closed constraint][audit-fails-closed].
- [Independent audit target distinction][independent-targets].
- [AX-07 mandatory capture and essential recovery][ax07]; relevant AX-04/05/06/08/10/14/15/17/18 and all applicable repository guardrails.
- [Themis bootstrap and administration][themis-journal].
- [Mneme audit contribution](DRP-Mneme-Audit.Draft.000.003.md).
- [Historical Petasos–Kleio staging proposal][artemis-history] and [Petasos routing][petasos-routing].
- [Software Development Praxis][praxis] and [Implementation Guide][guide].

[hcrl-129]: ../register/1.1.29/hcrl-1.1.29-001.complete.md
[hcrl-002]: ../register/software-0.0.2/hcrl-software-0.0.2-001.complete.md
[roadmap]: ../../implementation/harmonia-software-delivery-roadmap.md
[kleio-authority]: ../../continuum/application/application-component/fefda110e2274884ad58906733606efd.md#foundational-kleio-capture
[audit-fails-closed]: ../../continuum/motivation/constraint/6c5d5f1d872642f2b7770248d4e1e1f4.md#architectural-content
[independent-targets]: ../../continuum/motivation/constraint/e84fc7e020474eda99a0e32def0a6371.md#architectural-content
[ax07]: ../../continuum/motivation/principle/architectural-axiom/5de2ae2c3b794c2d9f3a14efd51d564f.md
[themis-journal]: DRP-Authentication-Authorisation-Framework.Draft.000.010.md#91-bootstrap-and-administration
[petasos-routing]: DRP-Petasos-Routing-and-Reconciliation.Final.001.md#3-petasossubscription-router
[artemis-history]: DRP-Interaction-Petasos-to-Kleio-Audit-Capture.draft.000.002.md
[bl14]: ../../backlog/BacklogItem-0014-Kybernetes-Corrections-and-Integrated-Assurance.v000.001.md
[kissues]: ../evidence/software-0.0.2/001/after/kybernetes-outstanding-issues.md
[praxis]: ../../governance/software-development-praxis.md
[guide]: ../../implementation/Harmonia-Implementation-Guide-Philosophy.md

