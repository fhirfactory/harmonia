Report-Produced-At: 2026-12-11T00:38:08.727661Z

Event source · System UTC clock immediately after completed initial Report emission. Field and filename use the same event.

# BL-0012 Echo Authority Clarification Report

**Standing · For Solution Architect adjudication in Software HCRL `software-0.0.1/001`.** The proposed clarifications fit within accepted Architecture 1.1.41 when the implementation uses existing authority and verifiable evidence. The accepted provisions are mutually consistent. Candidate 003 remains unaccepted. This was a source and authority review for two findings, with no implementation or test execution.

The source baseline is BL-0012 revision 000.006, Logging Draft 000.009, Logging Test Plan 000.006, and the pending DR-3/DR-6 and independent review of Candidate 003. The candidate is identified by patch SHA-256 `6516cd521af4860a4e09b468e6b09c6451569128a654f524b18dbc7be003d635` against `074dc04a120a5bff83d166931df834b02f3f028b`. The [operative Task][task], [pending HCRL][software], [prior independent review][candidate] and [integration gap analysis][integration] retain the execution history and its limits.

## 1. Contextual safety of opaque diagnostic identifiers

### Governing provisions and existing authority

Architecture DR-4 and the canonical LoggingPrivacyConformance Feature require source prevention and independent safeguards from console through disclosure. Draft §5.2 expressly makes **contextually safe technical, component, operation and event identifiers** eligible. Timestamps, severity and predefined diagnostic classifications are also eligible as diagnostic values. Opacity is conditional on use disclosing no prohibited information. Invariant 7 and BL-0012 AC-6 and AC-11 apply across severity, privilege and operating phase. Draft §5.3 requires suppression when safety cannot be established. Architecture DR-2 and Draft §5.1 apply that independent check to the actual proposed disclosure, including previously persisted records. [Architecture DR-4][architecture-privacy] · [Privacy Feature][privacy] · [Invariant 7][invariant] · [Draft §§5.1–5.3][draft-privacy] · [AC-6][ac6] · [AC-11][ac11]

A value is justified by its **referent, assignment and permitted use**. A node identifier bound to the provisioned Echo participant, an identifier created by the governed producer for a LogEvent, and a code from a closed component or operation catalogue have identifiable operational referents. A correlation field is eligible as a technical identifier only where the implementation establishes its exclusively permitted operational use and source. The contract gives no general permission for arbitrary correlation IDs. An identifier taken from a patient, a practitioner in their clinical capacity, or another prohibited clinical referent remains ineligible even in an opaque representation. A practitioner identity legitimately used in the existing trusted security context is governed there and supplies no permission to put it into LogEvent content. UUID syntax, uniqueness, distinctness, hash, tokenisation and signed transport of a value do not establish the referent. Existing Themis decisions govern permitted operations independently of the PHI exclusion duty. [Privacy Feature][privacy] · [Draft §5][draft-security] · [Architecture DR-2][architecture-retrieval] · [AX-06, AX-07 and AX-18][axioms]

### Responsibility and evidence at each stage

| Stage | Existing responsibility and minimum clarification |
| --- | --- |
| Construction | Govern the source of each field where its semantics are known. Build only the permitted diagnostic representation, with origin bound to trusted deployment identity, controlled catalogue values and genuinely technical IDs assigned by the responsible producer. Exclude inputs that allow arbitrary identifiers to be repurposed. |
| Local-Logger and Satellite | Independently enforce the applicable structured field and source rules. Local-Logger checks ordinary and essential console output. Satellite checks admission before buffering or forwarding. Suppress unchecked content and use separately safe diagnostics on failure. |
| Central admission | Confirm the existing trusted producer/event binding and actual eligible field values under the receiving contract before accepting responsibility or acknowledging. An authenticated Satellite establishes a transport identity. A valid signature can bind content to that identity, and a governed producer and field contract must establish what the content represents. |
| Persistence | Preserve the governed representation and integrity of accepted work within the existing Logging store. Preserve enough correspondence for the supported restored-record and disclosure path, including across replay. A successful SQL write establishes a durable result only. No new persistence authority or clinical lookup follows. |
| Retrieval | Authenticate and authorise through the existing PEP and independently validate the actual stored candidate and proposed output against the permitted field semantics and supported provenance/integrity. Withhold unchecked results and retain the existing distinction between disclosure failure and an authorised empty result. |

[Draft §§5.1–5.3][draft-privacy] · [Test Plan · separate source, ingestion and retrieval evidence][plan-privacy] · [Software DR-6][software-privacy]

### Undefined details, contradiction and disposition

The accepted contracts leave the exact field inventory, evidence representation and checks for restored and pre-existing rows to implementation, with any new trust submitted for adjudication. Governed source construction, closed field semantics, binding to the particular value and verification across the applicable trusted paths can establish contextual safety. A generic signature or a store's integrity controls can support that case, and neither supplies the field semantics by itself. The implementation team must demonstrate the actual supported path. Rows with inadequate support remain subject to fail-closed disclosure. This review establishes no need for a new Themis vocabulary item, query grant, clinical-identity classifier or clinical registry access. [Architecture DR-2][architecture-retrieval] · [Draft §§5.1–5.3][draft-privacy] · [AX-07 and AX-17][axioms]

Candidate 003 verifies known unsafe UUID forms. The reviewed restore and raw/typed disclosure paths do not establish the operational meaning of every UUID that passes those filters. Accepting such a candidate solely on structural checks is inconsistent with the requirement to suppress content when contextual safety cannot be established. There is no retained observation of a disclosure for that shape and no contradiction among the accepted provisions. A bounded **Software DR-6 disposition** is sufficient to enforce the existing contract. An **Architecture HCRL is required** if a proposed solution changes the eligible semantic categories, introduces an authority or trust boundary missing from the accepted architecture, or accesses clinical identity information outside the current allocation. [Candidate C3.3][candidate] · [Candidate factory][factory] · [Candidate raw disclosure validator][row-validator] · [Software Praxis §5][praxis]

The minimum clarification for adjudication is to require documentation and enforcement of each permitted field's operational referent, assignment authority and evidence of that binding at the applicable boundaries. The [proposed instruction][instruction] maps this to the actual supported source, admission and restored-record paths and to the existing privacy vectors.

## 2. Authority and evidence for permanent loss

### Governing provisions and separation of responsibilities

Architecture DR-3.02, LogRecoveryQualified and Draft §§3–3.1 assign **Log-Central** responsibility for accepting, accounting for, persisting and recovering each accepted event. Ownership precedes ACK and continues through recoverable impairment. ACK proves receipt and assumed responsibility. The Satellite holds its copy until a matching ACK. Confirmed commit requires authoritative transaction evidence. Confirmed rollback pertains to that attempt and may leave work recoverable. Indeterminate attempts remain unresolved until evidence establishes their outcome. A later duplicate-tolerant commit can establish a separate successful attempt without rewriting the historical uncertainty. [Architecture DR-3.02][architecture-loss] · [Recovery Feature][recovery] · [Draft §§3–3.1][draft-loss] · [Software DR-3B][software-loss]

Log-Central owns the scoped determination and report of an accepted event's permanent loss. It needs affirmative evidence of unrecoverable infrastructure failure **and** of no viable recovery for the reported event and scope. It may use authoritative transaction/store and other recoverable-copy observations available under existing responsibilities, including attributable facts from their actual owners. Established failure of an endpoint, retry exhaustion, absence from one read, rollback and an unresolved commit alone leave different and possibly recoverable states. A scoped positive event-loss determination must account for any material uncertainty about alternate durable or recoverable copies. Preserve any distinct, unresolved historical attempt or unobserved scope. An available copy or established recovery route retains feasible recovery. A proof of partial or logical unavailability has the standing of that specific observation. [Recovery Feature][recovery] · [Draft §§3.1 and 4][draft-loss] · [BL-0012 AC-9][ac9] · [AC-10][ac10]

Kybernetes owns supervision, global state, halt/clearance and processing permission. Established loss of both members of the Harmonia-core HA pair has the system-halt treatment in the accepted Kybernetes contract. Echo supplies qualified evidence about its own path and event recovery. That observation confers no authority to declare system-wide failure or to speak for another store. An established global halt or outage does not by itself prove irrecoverability of a particular accepted event. Logging's reporting stays in `software-0.0.1`; consumption for operational decisions stays in Kybernetes `software-0.0.2`. [Architecture DR-1][architecture-allocation] · [Draft §4][draft-supervision] · [Canonical Kybernetes allocation][kybernetes] · [Accepted Kybernetes input §§3.1 and 5][kybernetes-draft]

### Production evidence and one authoritative disposition

Draft §9 expressly leaves fault observation and diagnostic mechanics within established boundaries. Exact production witness inputs, the operational provider binding and the access to facts needed in the supported deployment remain unestablished. A verifier can be an implementation capability **within Log-Central** if the runtime can supply the necessary observations under current authority. Each affirmative result needs trustworthy source, scope, freshness and exact event/attempt correspondence, with a supportable account of durable and recoverable copies and remaining qualifications. A generated request reference or a watermark can bind observations but cannot create those facts. Where current observability cannot support the conclusion, keep the basis or outcome UNRESOLVED, retain feasible recovery and do not silently turn missed evidence into loss. A forced process exit may remove a volatile copy and limit the available evidence. It supplies no blanket loss classification or architectural authority for a new journal. [Draft §3.1][draft-loss] · [Draft §4][draft-supervision] · [Draft §9][draft-boundary] · [AX-06, AX-14 and AX-15][axioms]

The Test Plan specifies controlled, independent storage and recoverable-copy witnesses for STORE-0007. These establish that the implementation responds truthfully to the stipulated facts after actual application acceptance. They supply neither a deployed evidence authority nor a requirement to destroy an actual HA pair. The live HA cases establish actual impairment, failover, independent transaction results and restoration at their own boundaries. Report confirmed loss via available source-local PHI-safe diagnostics and expose the underlying qualified operational evidence. Preserve relevant source, affected scope, observation time and uncertainty without event contents or unchecked exception detail. [Logging Test Plan · shutdown and persistence fault evidence][plan-loss] · [LOGGING-STORE-0007 and related cases][plan-store] · [AC-9][ac9] · [AC-10][ac10]

Automatic reconciliation and a retained explicit confirmation hook are alternative inputs to Log-Central's **one disposition for the same accepted responsibility**. A caller may request reconciliation or supply independently verifiable evidence. It cannot declare loss by request. The writer must coordinate terminal transition, reported outcome and capacity release with commit/retry. Repeated and competing confirmations must observe the same result, and multiple diagnostic channels may convey the same logical report. Failed evidence checks and failed reporting must preserve the governed pending/recovery behavior rather than invent terminal success. This obligation concerns one owned work item and preserves duplicate-tolerant event replay. It establishes no global deduplication, exactly-once delivery or cross-host transaction service. In Candidate 003, the automatic writer clears its processing claim after recording confirmed loss and before terminal release. An explicit invocation can enter in that interval and attempt another report if its witness qualifies. This is a source-level defect under the existing responsibility and truthfulness contract. The deployed occurrence of that race is unverified. [Candidate persistence service][writer] · [Candidate C3.4][candidate] · [Recovery Feature][recovery]

A bounded **Software DR-3B disposition** is sufficient to select and bind currently authorised observations within Log-Central and resolve the single-disposition implementation. Approval of the approach alone does not establish that a specific production source is available or authorised. Refer under AX-17 if an unavailable fact would require newly allocated trust, cross-store access, a new witness authority or service, a durable satellite journal, or changed Kybernetes control or durability semantics. Such a change requires an **Architecture HCRL** before dependent work. Absence of runtime access to already authorised inputs remains an implementation/deployment gap for the Software HCRL. [Architecture DR-3.02][architecture-loss] · [Software Praxis §5][praxis] · [Governance enforcement][governance]

## Proposed Software HCRL dispositions and referrals

| Decision for the Solution Architect | Proposed disposition text |
| --- | --- |
| **DR-6 · Contextual identifier safety** | Confirm that eligible operational identifiers require documented referent, assignment and use, with their binding established through applicable independent checks. Authorise only a bounded correction inside existing Logging, storage, trust and Themis boundaries. Unknown provenance/context fails closed. Refer proposals requiring new vocabulary authority or clinical identity resolution. |
| **DR-3B · Production loss basis** | Confirm Log-Central as owner of the scoped accepted-event loss classification and report, using only attributable and authorised existing facts. Require the exact production evidence-source binding and unresolved conditions in the candidate review. Preserve all distinctions between attempts, durable facts, availability and scoped loss. Retain Kybernetes control authority. |
| **DR-3B · Concurrent confirmation** | Require one logical terminal disposition and corresponding evidence/report identity and capacity release for the same accepted responsibility across automatic and retained explicit paths. Preserve evidence-check and reporting-failure semantics and safe replay and supply controlled regression evidence for overlap. |

These are compatible implementation proposals. The dependency requiring actual review is whether the supported deployment can provide trustworthy, adequate observations through existing authority. A specific producer and access boundary remain unresolved. Neither a new component nor a change to accepted architecture is necessary on the present evidence. The [proposed Junie instruction][instruction] is retained for consideration, with commencement subject to the Solution Architect's separate disposition and instruction.

## Review provenance

The only repository changes from this activity are the Task, Report, draft corrective instruction and proposed entries in existing DR-3 and DR-6. Candidate evidence and previous decisions were preserved. The attributable Task entry time was unavailable and remains unresolved under the provenance contract. The pending iteration awaits Solution Architect disposition. [Task][task] · [Architecture Review Praxis][review-praxis] · [Architecture Change Provenance][provenance]

[task]: ../../before/ai-agent-tasks/unresolved-bl-0012-echo-authority-clarification-task.md
[instruction]: ../bl-0012-echo-authority-clarification-corrective-instruction.proposed.md
[software]: ../../../../../review/software-0.0.1/hcrl-software-0.0.1-001.pending.md
[software-loss]: ../../../../../review/software-0.0.1/hcrl-software-0.0.1-001.pending.md#dr-3b--exhausted-persistence-recovery
[software-privacy]: ../../../../../review/software-0.0.1/hcrl-software-0.0.1-001.pending.md#dr-6
[candidate]: 20261211T003234Z-bl-0012-candidate-003-independent-review-completion-report.md
[integration]: ../bl-0012-candidate-003-integration-assurance-gap-analysis.md
[architecture-privacy]: ../../../../../register/1.1.41/hcrl-1.1.41-001.complete.md#dr-4
[architecture-retrieval]: ../../../../../register/1.1.41/hcrl-1.1.41-001.complete.md#dr-2
[architecture-allocation]: ../../../../../register/1.1.41/hcrl-1.1.41-001.complete.md#dr-1
[architecture-loss]: ../../../../../register/1.1.41/hcrl-1.1.41-001.complete.md#dr-302
[invariant]: ../../../../../../../AGENTS.md#invariant-7-zero-phi-diagnostic-logging
[privacy]: ../../../../../../continuum/strategy/capability/feature/59773e0223744e3e8f90facd34b30d26.md#architectural-content
[recovery]: ../../../../../../continuum/strategy/capability/feature/5186955c069e43f08df37f35bdcf2069.md#architectural-content
[kybernetes]: ../../../../../../continuum/strategy/capability/ab05af1086b44ee3a866ff1beff76a5a.md#kybernetes-halt-and-recovery
[kybernetes-draft]: ../../../../../evidence/1.1.29/001/before/accepted-inputs/DRP-Kybernetes-Reference-Architecture.Draft.000.007.md#31-foundational-integrity-failure-and-system-halt
[draft-security]: ../../../../../offline-design/DRP-Harmonia-Logging-Architecture.Draft.000.009.md#5-security-privacy-and-information-integrity
[draft-privacy]: ../../../../../offline-design/DRP-Harmonia-Logging-Architecture.Draft.000.009.md#51-governed-grafana-retrieval
[draft-loss]: ../../../../../offline-design/DRP-Harmonia-Logging-Architecture.Draft.000.009.md#31-postgresql-write-contract
[draft-supervision]: ../../../../../offline-design/DRP-Harmonia-Logging-Architecture.Draft.000.009.md#4-essential-services-and-operational-supervision
[ac6]: ../../../../../../backlog/BacklogItem-0012-Harmonia-Logging-Initial-Implementation.v000.006.md#ac-6--themis-security-privacy-and-information-integrity
[ac9]: ../../../../../../backlog/BacklogItem-0012-Harmonia-Logging-Initial-Implementation.v000.006.md#ac-9--operational-failure-classification-and-recovery-evidence
[ac10]: ../../../../../../backlog/BacklogItem-0012-Harmonia-Logging-Initial-Implementation.v000.006.md#ac-10--postgresql-persistence-transaction-integrity-and-recovery
[ac11]: ../../../../../../backlog/BacklogItem-0012-Harmonia-Logging-Initial-Implementation.v000.006.md#ac-11--governed-grafana-retrieval
[plan-privacy]: ../../../../../../testing/plans/logging-test-plan.md#separate-source-ingestion-and-retrieval-evidence
[plan-loss]: ../../../../../../testing/plans/logging-test-plan.md#shutdown-and-persistence-fault-evidence
[plan-store]: ../../../../../../testing/plans/logging-test-plan.md#postgresql-batching-and-recovery
[axioms]: ../../../../../../governance/architectural-axioms.md
[praxis]: ../../../../../../governance/software-development-praxis.md#5-autonomous-implementation-and-escalation
[governance]: ../../../../../../governance/architecture-governance.md#governance-enforcement-and-fail-closed-authority
[review-praxis]: ../../../../../../governance/architecture-review-praxis.md
[provenance]: ../../../../../../governance/architecture-change-provenance.md
[factory]: ../../../../../../../echo/echo-api/src/main/java/net/fhirfactory/harmonia/echo/api/event/LogEventFactory.java
[row-validator]: ../../../../../../../echo/echo-central/src/main/java/net/fhirfactory/harmonia/echo/central/retrieval/LogEventCandidateDisclosureValidator.java
[writer]: ../../../../../../../echo/echo-central/src/main/java/net/fhirfactory/harmonia/echo/central/persistence/LogCentralPersistenceService.java
[draft-boundary]: ../../../../../offline-design/DRP-Harmonia-Logging-Architecture.Draft.000.009.md#9-boundary-points-for-subsequent-definition
