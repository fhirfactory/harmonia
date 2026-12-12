Task-Issued-At: UNRESOLVED

Event source: The operative user assignment entered this agent interaction, but an attributable system timestamp for that event with an unambiguous UTC offset is unavailable in the retained interaction context. The supplied local date/time is insufficient to establish the required timestamp; no timestamp or filename prefix has been inferred.

<!-- Copyright (c) 2026 Mark Hunter. SPDX-License-Identifier: GPL-3.0-or-later -->

# Assignment to Junie — BL-0012 Echo Candidate 003

## 1. Authority and objective

The Solution Architect authorises bounded corrective implementation and verification following the independent review of Echo Candidate 002.

The implementation remains governed by:

- Accepted Architecture `1.1.41`.
- Logging Architecture Draft `000.009`.
- BL-0012 revision `000.006`.
- Logging Test Plan revision `000.006`.
- Software HCRL `software-0.0.1/001`.

The HCRL remains pending.

**Candidate 002 is not accepted.**

The objective is to correct four demonstrated implementation defects and advance the outstanding mandatory verification.

This assignment does not authorise architectural redesign, reduced acceptance criteria or new functional scope.

## 2. Mandatory entry conditions

Before modifying implementation code:

1. Read `AGENTS.md` and applicable `.junie` guidance.
2. Read the governing specifications and implementation instructions.
3. Read the complete Candidate 002 independent review report.
4. Examine the actual reproduction evidence for each reported defect.
5. Inspect the existing implementation and test coverage.

Demonstrate application of the governing contracts through the corrective work and evidence.

Do not substitute assertions of reading for observable compliance.

## 3. Required corrective implementation

### C3.1 — Retrieval timestamp boundaries

Correct both independently reproduced timestamp-boundary failures:

- Valid lower-bound retrieval causing a disclosure-validation error.
- Valid upper-bound retrieval silently excluding an authorised record.

Preserve the accepted start-inclusive/end-exclusive interval semantics.

Account for the actual precision and representation of timestamps across Java, JDBC, PostgreSQL and the Retrieval API.

**Before implementing the correction:**

Reproduce both failures in executable regression tests using the independent review's exact boundary conditions.

Preserve the failing observations.

Then implement the correction and demonstrate that both regression tests pass.

Do not weaken authorisation or disclosure validation to achieve a passing result.

### C3.2 — Viewer startup isolation

Correct the dependency through which a missing viewer-only credential prevents essential Echo receipt and persistence from starting.

Essential Logging must remain operational when Grafana, Retrieval or their dedicated credentials are unavailable.

Preserve fail-closed behaviour for the unavailable viewer.

Add executable regression tests demonstrating:

- Logging startup without viewer credentials.
- Continued receipt and persistence.
- Viewer-specific failure isolation.
- Recovery of authorised retrieval when its dependencies become available.

### C3.3 — Contextual zero-PHI enforcement

Correct the contextual privacy weaknesses identified in the independent review.

A field or value must not be accepted merely because its name or representation appears on an allowlist.

Enforce the accepted structured, contextually safe diagnostic contract at the applicable source and admission boundaries.

Preserve independent protection at:

- Application source construction.
- Local-Logger.
- Echo.Satellite.
- Echo.Central.
- Echo.Retrieval.

Use synthetic clinical markers and controlled contextual inputs.

Establish executable negative tests for the demonstrated violations before correcting them.

Verify that unsafe content cannot appear in ordinary or essential diagnostics, persisted records, error messages or authorised retrieval.

Do not introduce a privileged bypass of the zero-PHI invariant.

### C3.4 — Production permanent-loss reporting

Correct the production recovery/reporting path so that positively established irrecoverable loss of previously accepted Logging events produces the required PHI-safe qualified report.

Distinguish:

- Confirmed commit.
- Confirmed rollback.
- Indeterminate commit.
- Recoverable impairment.
- Evidence-supported permanent loss.

A missing row, temporary PostgreSQL outage or retry exhaustion must not independently establish permanent loss.

Add executable tests exercising the actual production reporting path, rather than only a standalone loss-classification fixture.

Preserve the limits of controlled fault evidence. Do not claim that fixture-based evidence proves an actual PostgreSQL HA pair was permanently unrecoverable.

## 4. Verification requirements

Use Logging Test Plan revision `000.006`.

For each corrected defect:

1. Preserve the original independently reproduced failure.
2. Add an executable regression reproducing the failure.
3. Apply the correction.
4. Rerun the regression.
5. Verify the relevant positive and negative cases.
6. Record the actual commands, environment and results.

Execute the complete JDK 21 `mvn -B verify`.

Count actual test executions without double-counting Maven aggregate summaries.

Retain accurate PASS, FAIL, UNRESOLVED, TIMEOUT and STALLED outcomes.

### Outstanding integration obligations

Continue establishing the required evidence for:

- Grafana with OAuth identity propagation and TLS ingress.
- Real Echo–Themis integration.
- Secured JGroups operation.
- PostgreSQL HA recovery.
- Compatibility with an actual retained `software-0.0.0` scope-less policy representation.
- Applicable integrated Harmonia System Test.

Distinguish unavailable infrastructure from defective implementation.

Do not claim live Integration PASS using substituted dependencies.

The absence of a deployed Grafana path remains an acceptance blocker.

If an actual historical policy artifact is unavailable, report that limitation without fabricating predecessor bytes or digests.

## 5. Engineering autonomy

You retain discretion over internal implementation design and sequencing.

Use established Jakarta EE/CDI, Themis, JGroups and PostgreSQL mechanisms where appropriate.

Do not invent additional architectural authority or duplicate existing infrastructure.

Refer genuine conflicts with accepted architectural contracts for Solution Architect adjudication.

Do not seek architectural approval for ordinary implementation choices.

## 6. Candidate and evidence preservation

Preserve Candidate 002, its independent review and existing governance records.

Prepare Candidate 003 as a distinct corrective candidate within HCRL `software-0.0.1/001`.

Produce:

1. Exact Candidate 003 patch and SHA-256 identity.
2. Corrective Implementation Report.
3. Before/after regression evidence for the four defects.
4. Candidate-aligned Maven verification results.
5. Updated reconciliation for all 37 cases and 119 vectors.
6. Updated AC-1 through AC-11 assessment.
7. Explicit outstanding implementation and integration obligations.

Preserve the original provenance qualifications and process dispositions.

## 7. Restrictions

- No Architecture changes.
- No reduction in BL-0012 scope.
- No software acceptance.
- No HCRL completion or registration.
- No Git staging, commit, merge, tag or push is authorised.

Submit Candidate 003 and its evidence for independent Solution Architect review.

**The objective is to close demonstrated defects with reproducible evidence, not simply to obtain another successful Maven build.**

## Repository-held authority and evidence inputs

- [Pending Software HCRL `software-0.0.1/001`](../../../../../review/software-0.0.1/hcrl-software-0.0.1-001.pending.md)
- [Accepted Architecture 1.1.41 HCRL](../../../../../register/1.1.41/hcrl-1.1.41-001.complete.md)
- [BL-0012 revision 000.006](../../../../../../backlog/BacklogItem-0012-Harmonia-Logging-Initial-Implementation.v000.006.md)
- [Logging Architecture Draft 000.009](../../../../../offline-design/DRP-Harmonia-Logging-Architecture.Draft.000.009.md)
- [Logging Test Plan revision 000.006](../../../../../../testing/plans/logging-test-plan.md)
- [Candidate 002 independent review](../../after/ai-agent-reports/20261210T215949Z-bl-0012-independent-corrective-candidate-002-review-report.md)
- [Preserved pre-correction regression observations](../../after/bl-0012-candidate-003-regressions-before-plan-observation.log)
