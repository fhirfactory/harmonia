Task-Issued-At: UNRESOLVED

Event source: Instruction-entry timestamp unavailable; SA treatment required

<!-- Copyright (c) 2026 Mark Hunter. SPDX-License-Identifier: GPL-3.0-or-later -->

# Codex Task — BL-0012 Echo Implementation Review

The instruction concerns [Software HCRL software-0.0.1/001][review] and
the [submitted implementation patch][patch]. The initial read-only
preflight observed assigned HEAD `b03fe3d7b32c701a10ec78facb038ee90003bcb5`
and the pre-existing staged BL-0012 v000.002 entry. No instruction-entry
timestamp or derived filename prefix is inferred.

## Operative instruction

````markdown
# Assignment to Codex — BL-0012 Echo Implementation Review

## Purpose

Conduct an evidence-based review of Junie's implementation candidate for **BL-0012 — Harmonia Logging Initial Implementation**, under Software HCRL `software-0.0.1/001`.

The implementation candidate has been submitted for Solution Architect review. **It has not been accepted.**

This assignment is a review and assurance activity, not an implementation or architecture-redesign assignment.

## 1. Mandatory entry conditions

Before reviewing the candidate:

1. Read `AGENTS.md` in full.
2. Read the applicable `.junie` instructions and project guidance.
3. Read the Software Development Praxis and Harmonia Implementation Guide.
4. Read the accepted Architecture `1.1.41` Logging provisions.
5. Read Logging Architecture Draft 000.009.
6. Read BL-0012 revision 000.006.
7. Read Logging Test Plan revision 000.005.
8. Read the pending Software HCRL `software-0.0.1/001`, including the recorded Solution Architect dispositions.

Read Junie's Implementation Report, implementation patch, Task history and verification evidence.

Do not rely on Junie's completion summary as evidence of conformance.

## 2. Candidate integrity

Establish the exact implementation candidate and its provenance.

Verify:

- The implementation patch corresponds to the actual working-tree candidate.
- The candidate is based on the authorised source baseline.
- The established Maven reactor remains coherent.
- The accepted Themis implementation has not been unintentionally modified.
- The existing staged BL-0012 v000.002 entry and its separate working copy remain preserved.
- No unrelated source changes have been introduced.

Record the exact candidate identity and any discrepancy.

Do not modify the implementation candidate.

## 3. Architectural conformance

Review the implementation against Architecture `1.1.41` and the accepted Logging specification.

Examine the actual source and configuration for:

**Echo organisation**
- Maven modules and dependency boundaries.
- Echo.Satellite, Echo.Central and Echo.Retrieval responsibilities.
- Reuse of established Jakarta EE/CDI and platform services where applicable.

**Logging delivery**
- Source-safe structured event construction.
- Local-Logger and essential diagnostics.
- WARN/ERROR synchronous application acknowledgement.
- TRACE/DEBUG/INFO asynchronous bounded delivery.
- Secured dual-domain JGroups operation.
- Cluster membership, retransmission and duplicate handling.

**Persistence**
- Direct JDBC persistence into the authorised PostgreSQL infrastructure.
- Transaction boundaries and batching.
- Responsibility transfer before acknowledgement.
- Recoverable failures, indeterminate commits and replay.
- Evidence-supported permanent-loss classification.
- Orderly shutdown and explicit unconfirmed outcomes.

**Security**
- Themis-controlled service admission and acknowledgement.
- IU-less Echo authorisation vocabulary.
- The authorised `passportIssue` protocol extension.
- Central-issued service Passports.
- Operator identity verification and Role eligibility.
- Local Passport verification and policy adjudication.
- Fail-closed behaviour and appropriate trust boundaries.

**Governed retrieval**
- Read-only Logging Retrieval API.
- Grafana integration and operator identity propagation.
- Independent Themis enforcement.
- Prevention of direct Grafana access to authoritative Logging tables.
- Authorised origin/time filtering.

**Privacy**
- Permitted structured diagnostic fields.
- Zero-PHI enforcement at source.
- Independent Local-Logger, Satellite and Central admission safeguards.
- Independent Retrieval API disclosure safeguards.
- Protection of bootstrap, failure, recovery and shutdown diagnostics.
- Rejection without unsafe fallback or diagnostic disclosure.

Identify specific architectural contradictions or unestablished contracts.

Do not infer a defect solely from an implementation choice that differs from a preferred internal design.

## 4. Verification reconciliation

Reconcile **all 36 maintained test cases and 103 numbered vectors** against Junie's actual executable tests and evidence.

For every case and vector, record:

- Maintained test identifier.
- Acceptance criterion.
- Executable test location.
- Required test level.
- Actual execution environment.
- Whether the required dependencies were real or substituted.
- Expected outcome.
- Observed outcome.
- Evidence reference.
- PASS, FAIL, UNRESOLVED, TIMEOUT or STALLED, as applicable.
- Any remaining verification obligation.

Do not promote a Unit or Component result into a live Integration PASS.

Do not infer an end-to-end PASS from independent subsystem tests.

Distinguish Testcontainers PostgreSQL replication evidence from the complete deployed Harmonia-core HA contract.

Specifically assess:

- Live Echo–Themis Central/Satellite integration.
- Operator OIDC token forwarding and Passport issuance.
- Real Themis authorisation at Echo.Retrieval.
- Grafana deployment and API-mediated retrieval.
- Independent PHI verification across source, ingestion and retrieval.
- PostgreSQL failure, reconciliation and recovery.
- Synchronous acknowledgement and orderly shutdown.
- Actual applicability of `LOGGING-SYSTEM-0001`.

Retain the downstream allocation of Kybernetes and Kleio System Tests to `software-0.0.2` and `software-0.0.3`.

## 5. Reproducibility

Independently execute appropriate verification where the available environment permits.

Prioritise:

1. Full Maven reactor verification.
2. Focused Echo Unit and Component tests.
3. Existing executable live Integration tests.
4. Relevant Themis regression tests.
5. Source/configuration conformance checks.

Record actual commands, environment, results and limitations.

Do not fabricate live infrastructure or substitute fixtures while reporting live Integration success.

If an environment cannot be established, record the affected verification as UNRESOLVED and explain why.

## 6. Process deviations

Examine both process deviations recorded during implementation, including DR-5.

Verify that:

- Their original circumstances and evidence are preserved.
- The Solution Architect dispositions are recorded accurately.
- Neither disposition has been treated as a general waiver.
- No missing timestamps, approvals or provenance have been invented.
- Any assurance consequences remain visible.

Do not reopen a settled process disposition without identifying new material evidence.

## 7. Findings and acceptance assessment

Classify findings as:

- **BLOCKER:** A demonstrated architectural, security, privacy or mandatory acceptance contradiction.
- **EVIDENCE GAP:** A required result not yet established by adequate evidence.
- **QUALIFICATION:** A bounded limitation that may be carried forward under the applicable Praxis.
- **OBSERVATION:** A non-blocking engineering improvement.

For each finding, provide the exact source/evidence reference, impact and minimum corrective action.

Distinguish defects in the implementation from missing or unavailable verification infrastructure.

Do not prescribe implementation algorithms or internal class structures unless necessary to resolve an architectural contract violation.

## 8. Required deliverables

Produce:

1. **Implementation Review Report** — architectural conformance, findings and evidence.
2. **Test Reconciliation Matrix** — all 36 cases and 103 vectors, including explicit execution status.
3. **Acceptance-Criterion Assessment** — AC-1 through AC-11.
4. **Implementation Readiness/Acceptance Assessment** — whether the candidate is:
   - Ready for Solution Architect acceptance review;
   - Ready with explicit qualifications; or
   - Not ready, identifying the minimum remaining work.
5. **Proposed next actions** — bounded corrective work or verification, with clear ownership.

Retain the review evidence within the existing Software HCRL iteration.

Preserve the distinction between review findings and formal Solution Architect dispositions.

## 9. Restrictions

**Do not:**

- Modify implementation source.
- Introduce new architecture.
- Revise BL-0012 acceptance criteria.
- Reduce the accepted Logging scope.
- Declare software acceptance.
- Complete or register the Software HCRL.
- Stage, commit, merge, tag or push.
- Direct Junie to begin corrective work without Solution Architect authorisation.

If review preparation requires creating reports or evidence files, preserve the implementation candidate and identify the resulting evidence-only changes separately.

Return the findings and proposed dispositions for Solution Architect review.

**The desired outcome is a defensible assessment of the actual Echo implementation—not another design cycle.**
````

[review]: ../../../../../review/software-0.0.1/hcrl-software-0.0.1-001.pending.md
[patch]: ../../after/20261209T231853Z-bl-0012-echo-software-candidate.patch
