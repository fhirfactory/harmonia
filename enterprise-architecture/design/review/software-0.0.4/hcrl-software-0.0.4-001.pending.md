<!-- Copyright (c) 2026 Mark Hunter. SPDX-License-Identifier: GPL-3.0-or-later -->

| Decision Review | Subject | Solution Architect Disposition | Comment |
| --- | --- | --- | --- |
| [DR-1](#dr-1) | BL-0016 Increment 1 source incorporation and verification | Not recorded | Candidate report and independent verification pending. |
| [DR-2](#dr-2) | Educational documentation conformance | Not recorded | Documentation correction submitted; independent verification and disposition pending. |
| [DR-3](#dr-3) | Software predecessor and release sequencing | Not recorded | No formal release allocation or acceptance. |
| [DR-4](#dr-4) | Bounded Minutiae and provenance | Not recorded | Task/Report event timestamps unresolved. |
| [DR-5](#dr-5) | Increment 2 design and architectural dependencies | Not recorded | Planning only |
| [DR-6](#dr-6) | Increment 2 verification specification | Not recorded | No execution |
| [DR-7](#dr-7) | Proposed Junie assignment | Not recorded | Not issued |

# HCRL — BL-0016 Mechane Foundation, Increment 1 and Increment 2 design

## Increment 1 submission as recorded

**Standing:** PENDING · prospective `software-0.0.4/001` development/evidence target only. This record does not allocate or accept a software release, publish an artifact, or complete the software HCRL.

**Authority and scope:** [BL-0016 revision 000.002](../../../backlog/BacklogItem-0016-Mechane-Foundation.v000.002.md), [Architecture 1.1.48/001](../../register/1.1.48/hcrl-1.1.48-001.complete.md) DR-4–7/DR-24, and the [reconciled proposal](../../evidence/1.1.48/001/after/mechane-foundation-proposal.002.md). The Solution Architect designated `software-0.0.4/001` as the development and evidence-management boundary for all three increments, with separate authority for each. Only Increment 1 is in this assignment. `software-0.0.3/001` remains exclusively associated with BL-0015/Kleio.

**Predecessor and sequence:** the last completed software HCRL is [software-0.0.2/001](../../register/software-0.0.2/hcrl-software-0.0.2-001.complete.md), whose accepted release locator is `software/v0.0.2`. The direct predecessor relationship for prospective `software-0.0.4` is not established; [software-0.0.3/001](../software-0.0.3/hcrl-software-0.0.3-001.pending.md) remains pending for BL-0015/Kleio. Preserve the Solution Architect's qualification that predecessor acceptance, integration and Paradeigma obligations remain conditions of formal release closure. Do not infer acceptance or carry-forward of Kleio or Paradeigma obligations.

**Candidate source:** accepted Architecture baseline/branch HEAD `23065613a01afa858908926723505eb9e1c043af` on `feature/BL-0016-Mechane-Foundation`, plus the uncommitted source additions enumerated in the [Import Reconciliation Register](../../evidence/software-0.0.4/001/after/import-reconciliation-register.md), the focused test, and the documentation-only correction described in the linked reports. The initial import was byte-identical at 160/160 source files; the current candidate has 157 Java source files with comment-only adaptations and three byte-identical fixtures. A pinned-source comparison with comments/whitespace removed found zero executable-token mismatches. The [source provenance record](../../evidence/software-0.0.4/001/after/UNRESOLVED-bl-0016-increment-1-source-provenance.md), [test evidence](../../evidence/software-0.0.4/001/after/UNRESOLVED-bl-0016-increment-1-test-plan-and-results.md), [Implementation Report](../../evidence/software-0.0.4/001/after/ai-agent-reports/UNRESOLVED-bl-0016-increment-1-implementation-report.md), and [Documentation Correction Report](../../evidence/software-0.0.4/001/after/ai-agent-reports/UNRESOLVED-bl-0016-increment-1-documentation-correction-report.md) record source, scope, verification, and current repository-state observations. No commit, release allocation, or publication is claimed.

**Reports:** [BL-0016 Increment 1 Implementation Report](../../evidence/software-0.0.4/001/after/ai-agent-reports/UNRESOLVED-bl-0016-increment-1-implementation-report.md) and [Documentation Correction Report](../../evidence/software-0.0.4/001/after/ai-agent-reports/UNRESOLVED-bl-0016-increment-1-documentation-correction-report.md). No Solution Architect disposition or independent verification is recorded yet.

<a id="dr-1"></a>
## DR-1 — BL-0016 Increment 1 source incorporation and verification

The candidate incorporates the 79 native ArchiMate types, the verified Element closure, 37 datatype classes, 11 support classes, 30 applicable source tests and three source fixtures. The existing Harmonia `Content`, `InformationRepresentation` and `AuthorisationProfileItem` implementations remain unchanged. The initial import verification and subsequent documentation-only correction, including the 539-test Calliope rerun and direct Javadoc generation, are recorded in the linked Test Plan and Results and Documentation Correction Report. The earlier full repository regression remains recorded; it was not rerun for the comment-only correction.

**Implementation-acceptance request:** After independent verification and DR-2 disposition, Solution Architect disposition is requested for BL-0016 Increment 1 only. This is not a request to accept all of software `0.0.4`, close the software HCRL, or allocate a release. Independent verification has not yet occurred, and the implementation agent does not declare acceptance.

**Solution Architect disposition:** Not recorded.

<a id="dr-2"></a>
## DR-2 — Educational documentation conformance

At initial submission, some imported classes and public/protected APIs lacked the educational documentation required by the Harmonia Implementation Guide and BL-0016 expected outcome. A follow-up documentation-only correction, issued in the [corrective Task Details](../../evidence/software-0.0.4/001/before/ai-agent-tasks/UNRESOLVED-bl-0016-increment-1-documentation-correction.md), has now added semantic JavaDoc across all 127 imported production classes and the requested copyright/SPDX header to all 157 imported Java files. Direct JavaDoc generation with `-Xdoclint:all` succeeded, the affected Calliope test suite passed 539 tests, and a comment/whitespace-normalized comparison against the pinned source found no executable-token differences; the actual evidence is in the [Documentation Correction Report](../../evidence/software-0.0.4/001/after/ai-agent-reports/UNRESOLVED-bl-0016-increment-1-documentation-correction-report.md). These are candidate verification facts only: independent verification and Solution Architect disposition remain outstanding; no waiver or acceptance is inferred.

**Solution Architect disposition:** Not recorded.

<a id="dr-3"></a>
## DR-3 — Software predecessor and release sequencing

The prospective `software-0.0.4/001` target is an evidence/development boundary only. `software-0.0.3/001` remains pending for BL-0015/Kleio, and the Solution Architect's stated predecessor acceptance, integration and Paradeigma conditions remain open. No software release identity has been formally allocated or accepted by this work. No Architecture change or release increment is proposed.

**Solution Architect disposition:** Not recorded.

<a id="dr-4"></a>
## DR-4 — Bounded Minutiae and provenance

The exact attributable Task-Issued-At and Report-Produced-At events are unavailable. The issue's local date/time lacks the precision/offset needed to establish those events. Both records retain `UNRESOLVED` filename prefixes; no event time is inferred. The full reactor passed 2,184 tests with zero failures, errors or skips; Surefire reported a corrupted native stream in the unchanged Kleio persistence fork. Its diagnostic output is recorded without treating the warning as a test failure or as resolved.

**Solution Architect disposition:** Not recorded.

**Minutiae-Accepted:** Not recorded.

**Current state:** pending. No HCRL completion, formal software release allocation, independent acceptance, staging, commit, merge, tag, push, publication, deployment or Increment 2 work is claimed or authorised by this record.

## Increment 2 design submission

[Task](../../evidence/software-0.0.4/001/before/ai-agent-tasks/unresolved-bl-0016-increment-2-design.md)
and [Report](../../evidence/software-0.0.4/001/after/ai-agent-reports/20261223T093723Z-bl-0016-increment-2-design.md) concern planning only at the same prospective target and HEAD.
DR-1–4 remain pending with their original scope. DR-4's bounded provenance group also covers the
new Task's unavailable instruction-entry time and report linkage. No implementation acceptance request.
The iteration evidence check returns FAIL for both existing I1 Tasks and both Reports. Their bold
field labels are unrecognised and original times remain unresolved. Preserve those records and request
Solution Architect disposition on formatting and missing events before closure. No waiver inferred.

<a id="dr-5"></a>
## DR-5 · Increment 2 design and architectural dependencies

Review [Design Note 000.001](../../../implementation/bl-0016-increment-2-design-note.v000.001.md)
for BL-0016 revision 000.002, AC-4–6 and AC-11. The proposed sequence separates utility, values
and component. [Architecture review](../1.1.49/hcrl-1.1.49-001.pending.md) governs Role, record form,
common resources, Jakarta dependency authority and future plant commitments. Resolve affected matters
before dependent implementation. Confirm namespace provision, API and failure conventions, lifecycle
admission, association and shutdown treatment. Automatic CDI parent assembly stays deferred.

<a id="dr-6"></a>
## DR-6 · Increment 2 verification specification

Review [Calliope 000.001](../../../testing/plans/calliope-test-plan.v000.001.md) and proposed
[System plan reference](../../../testing/plans/system-test-plan.md). All 52 outcomes have specified
observations. SC-30/31 require real CDI. MC-01–06 remain future inputs. No software tests executed
under this Task. Integrated verification and DR-3 conditions remain open.

<a id="dr-7"></a>
## DR-7 · Proposed Junie assignment

[Draft execution scope](../../evidence/software-0.0.4/001/after/proposed-junie-increment-2.md)
requires separate issuance after applicable decisions and exact base identification. No extension
of Increment 1 authority, allocation, transition or implementation follows from this submission.
