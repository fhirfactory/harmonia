<!-- Copyright (c) 2026 Mark Hunter. SPDX-License-Identifier: GPL-3.0-or-later -->

# Bounded Logging Architecture reconciliation matrix

**Standing** · Proposed correspondence for [Architecture 1.1.41/001][review],
against accepted [Architecture 1.1.40][baseline]. Dispositions below
describe proposed treatment. The pending HCRL is the record for the
Solution Architect’s disposition of the exact candidate.

**Review artifacts** · [RAD and Invariant 7 patch][rad-patch] ·
[Software Delivery Roadmap patch][roadmap-patch] · [Exact software review
inputs][inputs]

## Maintained provisions

| Architecture DR | Software DR | Maintained source and exact provision | Discrepancy and proposed treatment | Preserved semantics |
| --- | --- | --- | --- | --- |
| DR-1 | DR-1 | [Log Server & Persistence Independence · Foundational Logging][logging] | The accepted paragraph allocates JDBC and governed Grafana to R0.5.0 but explicitly excludes them from initial BL-0012. Replace the exclusion with the end-to-end `software-0.0.1` allocation. Identify qualified evidence for `software-0.0.2` and keep full control integration there. | Logging ownership, independent console, JVM-local satellite, clustered Central, protected domains, shared HA pair, the R0.5.0 target and Kybernetes control authority. |
| DR-1 | DR-1 | [Software Delivery Roadmap · Delivery identities and scope][roadmap-baseline] and [Roadmap][roadmap] | The roadmap still calls 1.1.29 current and carries BL-0012 revision 000.001’s JDBC/Grafana deferral. Refer to the root release authority for the current Architecture baseline and replace only the Logging allocation paragraph and its BL-0012 link. | Existing roadmap ordering, independent software release identities and production-scale exclusions. |
| DR-2 | DR-2 | [Foundational Logging][logging] | Governed Grafana retrieval is already required. Its PEP, scope and database isolation are under-specified. Add a logical Logging-owned Retrieval API boundary, trusted context, Themis enforcement, scoped queries/results, independent disclosure validation and fail-closed handling. Prohibit direct Grafana database access including alternate sources. | Themis decides authorisation. PostgreSQL grants and Grafana permissions remain supplementary. No new deployment boundary, element, protocol or identity model is proposed. |
| DR-2 | DR-2 | [Evidence Access Control][access] and [Themis · Foundational infrastructure authorisation][themis] | Reuse existing evidence access obligations, established Foundation adjudication and the consuming boundary’s trusted-fact duties. The API implements the PEP role within Logging. | Applicable Themis scopes and current authority, including IU-less operation facts and the established Foundation qualifications. |
| DR-3.01 | DR-3A | [Foundational Logging][logging] and [LogServerAckDistinct][ack] | Unqualified wording about synchronous completion leaves orderly shutdown’s unsuccessful terminal outcome unrepresented. Qualify ordinary operation and add the bounded orderly shutdown contract to the existing ACK Feature. | Correctly correlated application ACK remains the only successful synchronous result. Transport, console and commit remain distinct. Explicit unconfirmed expiry conveys neither acceptance nor loss. |
| DR-3.01 | DR-3A | [Operational Log Satellite & Receipt][satellite], [ServerReceiptAccurate][receipt] and [SatelliteFailureQualification][volatile] | Existing references and generic truthful receipt/volatile loss obligations already carry the required semantics. Preserve their text and verify conformance via the refined ACK Feature. | Bounded local admission, correlation, forced termination uncertainty and possible volatile exposure. |
| DR-3.02 | DR-3B | [LogRecoveryQualified][recovery] and [Foundational Logging][logging] | Existing recovery wording qualifies completeness but leaves exhausted recovery and confirmed-loss reporting unspecified. Refine the existing Feature and reference it from the capability. Distinguish acceptance, pending persistence, confirmed commit, rollback, indeterminate outcome and confirmed permanent loss. | Feasible recovery, safe duplicate-tolerant replay, bounded backpressure and no success claim based on acceptance or unresolved commit. |
| DR-3.02 | DR-3B | [BackpressureHandled][pressure], [LogStoreIndependent][store] and [Service Dependency Awareness][ha] | Existing congestion and separate store ownership rules already support the refinement. Keep them in force without prescribing storage or replay mechanisms. | Shared HA infrastructure, direct governed Logging store, Mneme/Mnemosyne independence and separate foundational stores. |
| DR-4 | DR-6 | [LoggingPrivacyConformance][privacy] and [Foundational Logging][logging] | The current Feature states the desired exclusion without its source-prevention and independent enforcement obligations. Refine this Feature and reference it from the capability. | All levels and conditions, no privileged override, safe failure diagnostics, independent source, console, admission, acceptance and retrieval controls. |
| DR-4 | DR-6 | [AGENTS.md · Invariant 7][invariant] | The enforcement example permits MRN despite the zero-PHI rule. It also names mandatory mechanisms that are narrower than the agreed contract. Replace both bullets with the structured, implementation-neutral rule and reference the canonical Feature. | The governing zero-PHI restriction and defence in depth. Helper use remains an implementation choice where its applicability and effectiveness are established after adjudication. |
| DR-1, DR-3, DR-4 | DR-1, DR-3, DR-6 | [Controlled Service Recovery][kybernetes] and [Kleio · Foundational capture][kleio] | Existing ownership aligns. Logging reports qualified loss, impairment and recovery. It supplies no independent control or mandatory audit authority. Leave both sources intact. | Kybernetes authority over global state, holds, permission and clearance. Kleio owns mandatory authoritative audit capture. Clinical information remains under its owning contracts. |

## Historical source treatment proposed for adjudication

These notices identify only the affected assertion, paragraph or section.
The source text and earlier evidence stay intact. If authorised later,
render the notice with the repository’s explicit start and finish
supersession boundaries and cite the accepted replacement provision.
The two patches in this review contain the maintained-source proposals
only. Historical annotations require their own explicit application scope.

| Historical source and exact scope | Inconsistency | Proposed scoped supersession notice |
| --- | --- | --- |
| [Logging Middleware Strategy §2.3][rsyslog] · bullet beginning “Logging infrastructure remains subject” | Says operational LogEvents may contain PHI. Its separate rsyslog transport history is outside this reconciliation. | Identify the PHI-permissive assertion as superseded for non-clinical operational Logging by LoggingPrivacyConformance. Preserve the original bullet and its general governance and privacy context. |
| [Logging/AuditEvent/Provenance export proposal §2][export-context] · bullet beginning “Logs, AuditEvents and Provenance” and [§5.1][export-security] · paragraph beginning “All three record domains” | Treats all three record domains as potentially PHI-bearing. | Mark those assertions superseded only for non-clinical operational LogEvents, citing LoggingPrivacyConformance and the governed Logging retrieval boundary. Keep clinical, Audit and Provenance policy with their owning contracts. |
| [PHI-aware Logging plan][phi-plan] · severity matrix, runtime flags and dedicated console route | Proposed gated DEBUG/TRACE PHI output to an isolated console. The all-level rule supplies no such exception. | Identify only the privilege/level/configuration exception and its console routing as inapplicable to current operational Logging. Cite LoggingPrivacyConformance and revised Invariant 7. Treat the plan as historical evidence. Current deployment presence remains unverified. |
| [PHI-sanitized Logging §2][legacy-ops-helpers] · two helper entries | Describes `FhirSanitizer` and `PhiLogRouting`. The previously recorded inventory found descriptions and test references, without establishing either exact implementation. | Qualify these entries as historical examples of supporting controls. Revised Invariant 7 governs enforcement. Neither entry supplies current selection or conformance evidence. |
| [PHI-sanitized Logging §1][legacy-ops-audit] · Audit Stream Separation paragraph | Assigns capture to `ThemisAuditService`. Accepted Kleio authority governs authoritative AuditEvents. | Cite Kleio’s accepted capture boundary as the governing replacement for the historical assignment. Preserve the original paragraph and the separation of diagnostic and audit evidence. |

## Software review inputs and dependencies

The four exact uncommitted source inputs below are recoverable from the
[before patch][inputs]. The software HCRL received the Architecture
cross-reference after capture. The DRP, backlog and Test Plan were
preserved in place.

| Software input | SHA-256 |
| --- | --- |
| [Logging Draft 000.009][drp] | `818103782cc85866d1a79709cc9945f6e11332e28fdc5ba1d8158c5dba653a34` |
| [BL-0012 revision 000.006][bl] | `b692c69e7b5728c6e5e7e09de9e1ef5f8f4e69af7840de6edd75af165d1ed829` |
| [Logging Test Plan revision 000.004][plan] | `d71d15686fcefef844bb37ee822c0de2442884428ef8b2110960067ce851d0f8` |
| [Software HCRL 001 before cross-reference][inputs] | `f5e20119723376bbfdb294239330d1b5ce3d5a985ca63c5ba25df7e780d23455` |

The exact candidates express the directed contracts. Dependencies remain
for the concrete trusted operator-context binding, applicable Themis scope,
database grants, shutdown observation and grace configuration, and reliable
evidence of confirmed loss. The Test Plan separates live HA behaviour from
fixture-only permanent-loss classification. Any new trust, authority,
storage or deployment boundary requires the applicable separate decision.
The shared roadmap’s independent software release classification and the
existing software HCRL dispositions retain their current standing.

[review]: ../../../../review/1.1.41/hcrl-1.1.41-001.pending.md
[baseline]: ../../../../register/1.1.40/hcrl-1.1.40-001.complete.md
[rad-patch]: logging-rad-and-invariant7.patch
[roadmap-patch]: logging-roadmap.patch
[inputs]: ../before/logging-software-review-inputs.patch
[logging]: ../../../../../continuum/strategy/capability/ef724d5bd6514f2694c8303370f108cb.md#foundational-logging
[satellite]: ../../../../../continuum/strategy/capability/659d34c0e1194cdeaf5c555b58f48100.md#architectural-content
[ack]: ../../../../../continuum/strategy/capability/feature/de02ea131665454f9bad1775e4911864.md#architectural-content
[receipt]: ../../../../../continuum/strategy/capability/feature/2c0ab4695b74432db374a53ba467ebe9.md#architectural-content
[volatile]: ../../../../../continuum/strategy/capability/feature/3029e82e7f974441b767bbad4ecc32c6.md#architectural-content
[recovery]: ../../../../../continuum/strategy/capability/feature/5186955c069e43f08df37f35bdcf2069.md#architectural-content
[privacy]: ../../../../../continuum/strategy/capability/feature/59773e0223744e3e8f90facd34b30d26.md#architectural-content
[pressure]: ../../../../../continuum/strategy/capability/feature/c344747794f946aea0a7411e0b93623f.md#architectural-content
[access]: ../../../../../continuum/strategy/capability/feature/8c2f160998c240c9871d7514f4afd7c0.md#architectural-content
[store]: ../../../../../continuum/strategy/capability/feature/dc834220d641479583cddcba215507df.md#architectural-content
[ha]: ../../../../../continuum/strategy/capability/feature/5201fc52992d4eaba0cd2e8efbc2c3f2.md#harmonia-core-postgresql-ha-pair
[themis]: ../../../../../continuum/application/application-component/899d34ec491948b68aad09e507dea6d1.md#foundational-infrastructure-authorisation
[kybernetes]: ../../../../../continuum/strategy/capability/ab05af1086b44ee3a866ff1beff76a5a.md#kybernetes-halt-and-recovery
[kleio]: ../../../../../continuum/application/application-component/fefda110e2274884ad58906733606efd.md#foundational-kleio-capture
[invariant]: ../../../../../../AGENTS.md#invariant-7-zero-phi-diagnostic-logging
[roadmap-baseline]: ../../../../../implementation/harmonia-software-delivery-roadmap.md#delivery-identities-and-scope
[roadmap]: ../../../../../implementation/harmonia-software-delivery-roadmap.md#roadmap
[rsyslog]: ../../../../offline-design/DRP-Harmonia-Logging-Middleware-Strategy-rsyslog.md#23-architectural-and-deployment-boundaries
[export-context]: ../../../../offline-design/DRP-Logging-AuditEvent-Provenance-Governance-and-Export.md#2-existing-architectural-context-and-constraints
[export-security]: ../../../../offline-design/DRP-Logging-AuditEvent-Provenance-Governance-and-Export.md#51-existing-themis-model-applies
[phi-plan]: ../../../../../../.junie/plans/harmonia-phi-aware-logging.md
[legacy-ops-helpers]: ../../../../../../docs/operations/phi-sanitized-logging.md#2-sanitization-helpers
[legacy-ops-audit]: ../../../../../../docs/operations/phi-sanitized-logging.md#1-zero-phi-logging-invariants
[drp]: ../../../../offline-design/DRP-Harmonia-Logging-Architecture.Draft.000.009.md
[bl]: ../../../../../backlog/BacklogItem-0012-Harmonia-Logging-Initial-Implementation.v000.006.md
[plan]: ../../../../../testing/plans/logging-test-plan.md
