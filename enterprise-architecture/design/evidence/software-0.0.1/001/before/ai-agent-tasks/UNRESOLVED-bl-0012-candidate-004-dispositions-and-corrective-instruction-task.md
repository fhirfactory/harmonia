Task-Issued-At: UNRESOLVED

The operative user instruction entered this interaction without an exposed attributable system entry timestamp. No substitute timestamp or sortable time prefix is asserted. The unresolved issuance time and filename prefix remain for Solution Architect treatment.

<!-- Copyright (c) 2026 Mark Hunter. SPDX-License-Identifier: GPL-3.0-or-later -->

[BL-0012 revision 000.006](../../../../../backlog/BacklogItem-0012-Harmonia-Logging-Initial-Implementation.v000.006.md) · [Software HCRL](../../../../review/software-0.0.1/hcrl-software-0.0.1-001.pending.md) · [Independent review](../../after/ai-agent-reports/20261211T024210Z-bl-0012-candidate-004-independent-review-report.md) · [Architecture and recovery assessment](../../after/ai-agent-reports/20261211T024506Z-bl-0012-candidate-004-architecture-and-recovery-assessment.md)

## Operative user assignment

# Assignment — BL-0012 Echo: Record Solution Architect Dispositions and Prepare Corrective Implementation

## 1. Objective

Record the Solution Architect's decisions arising from the Candidate 004 independent review and Architecture/Recovery Assessment.

Update the pending Software HCRL `software-0.0.1/001`, reconcile the affected requirements and acceptance criteria, and prepare a bounded corrective instruction for Junie.

**Architectural direction: Keep Echo simple. Logging records evidence; assurance interprets it.**

Candidate 004 remains unaccepted. Architecture 1.1.41 remains the accepted baseline.

## 2. Governing authority

Establish the exact repository state and consult:

- `AGENTS.md` and applicable governance Praxes.
- Accepted Architecture 1.1.41.
- Logging Architecture Draft `000.009`.
- BL-0012 revision `000.006`.
- Logging Test Plan revision `000.006`.
- Pending Software HCRL `software-0.0.1/001`.
- Candidate 004 implementation, independent review and Architecture/Recovery Assessment.
- Existing DR-6 and DR-3B dispositions.

Preserve all existing candidate identities, evidence and decision history.

## 3. Solution Architect dispositions

### DR-6 — Correlation identifier

**Disposition: Remove the unsupported `correlationId` from Echo's current LogEvent representation.**

The field was not intended to correlate clinical transactions, InformationUnits, Pragma executions or processing pathways.

Its historical purpose was to support subsequent log analysis and incident annotation.

Echo is responsible for capturing, preserving and retrieving operational evidence, not for performing correlation or root-cause analysis.

Such analysis belongs to the assurance capability, not the Logging subsystem.

Requirements:

- Remove the unsupported correlation field from Echo's current logging contract.
- Do not introduce replacement correlation machinery.
- Preserve governed LogEvent and source identities.
- Maintain existing zero-PHI protections.
- Do not weaken contextual safety requirements for other retained identifiers.

Reconcile this decision with the previously accepted DR-6 interpretation and identify any actual architectural conflict rather than silently overriding accepted authority.

### DR-3B — Permanent-loss reporting across restart

**Disposition: Bounded duplicate loss reports across service recreation or restart are acceptable.**

Echo must report detected permanent loss of accepted LogEvents when supported by adequate evidence.

However, Echo is not required to provide exactly-once loss-report delivery across process lifetimes.

Requirements:

- Preserve bounded, non-repeating reporting during normal operation.
- Prevent uncontrolled or continuous repetition following restart or replay.
- Preserve PHI-safe diagnostic reporting.
- Do not falsely assert permanent loss without sufficient evidence.
- Do not compromise essential Logging availability.
- Do not introduce durable exactly-once reporting infrastructure solely to prevent occasional duplicate reports.

The authoritative production loss-evidence source remains **UNRESOLVED**.

Reconcile this relaxation with the earlier DR-3B requirement for one logical report and one capacity release. Distinguish operational reporting duplication from incorrect responsibility or capacity accounting.

Any irreconcilable conflict with accepted Architecture 1.1.41 must be referred for Solution Architect adjudication rather than silently resolved.

### PostgreSQL migration and historical signatures

**Disposition: Accept a non-destructive additive migration with explicit historical verification status.**

Requirements:

1. Add `source_signature` to existing PostgreSQL logging tables through an authorised additive migration.
2. Preserve existing historical LogEvents.
3. Permit authorised Retrieval of unsigned historical records.
4. Clearly identify unsigned historical records as having unverified cryptographic provenance.
5. Do not fabricate signatures or retrospectively claim verification.
6. Retain the public verification material required to validate historical signatures after ordinary key rotation.
7. Treat compromised signing keys separately; do not silently trust affected records.
8. Preserve provenance and verification status across database restoration.

**Logging is diagnostic evidence, not Audit.**

Do not import stronger Kleio Audit integrity obligations into Echo without explicit architectural authority.

## 4. Corrective scope for Junie

Prepare one bounded corrective assignment covering:

- Removal of unsupported `correlationId` semantics.
- Simplification of permanent-loss reporting consistent with the accepted disposition.
- PostgreSQL migration for existing Echo stores.
- Historical unsigned-record Retrieval with explicit verification status.
- Historical signature verification after ordinary key rotation.
- Applicable focused regression tests.

Preserve the verified Candidate 003 timestamp-precision correction and Candidate 004 Retrieval credential-recovery behaviour.

Avoid unrelated refactoring, new services, new persistence infrastructure or new security-policy mechanisms.

Junie retains engineering discretion within the accepted contracts.

## 5. Verification and acceptance

Reconcile the affected tests and acceptance criteria against Logging Test Plan `000.006`:

- 37 cases.
- 119 vectors.

Ensure tests distinguish permitted historical unsigned records from invalid or missing signatures on records created after signature enforcement.

Verify that bounded duplicate loss reports do not become unbounded replay loops or incorrect capacity accounting.

Preserve outstanding deployed integration and system-assurance obligations.

Do not infer acceptance from Maven reactor success.

## 6. Deliverables

1. Updated pending Software HCRL with exact Solution Architect dispositions and qualifications.
2. Reconciliation of affected requirements and acceptance criteria.
3. Final bounded corrective implementation instruction for Junie.
4. Explicit remaining architectural and deployment dependencies.
5. Required Task/Report provenance within the existing HCRL iteration.

Preserve inherited provenance deficiencies without fabricating historical timestamps.

## 7. Restrictions

- No software implementation.
- No Architecture baseline changes without separate authorisation.
- No HCRL completion or software acceptance.
- Do not instruct Junie to commence implementation.
- No Git staging, commit, merge, tag or push.

Return the updated HCRL and proposed Junie instruction for Solution Architect review.
