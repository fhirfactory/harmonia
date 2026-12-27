<!-- Copyright (c) 2026 Mark Hunter. SPDX-License-Identifier: GPL-3.0-or-later -->

| Decision Review | Subject | Solution Architect Disposition | Comment |
| --- | --- | --- | --- |
| [DR-1](#dr-1) | BL-0016 Increment 1 source incorporation and verification | ACCEPT WITH QUALIFICATIONS | Increment 1 engineering complete. Release pending. |
| [DR-2](#dr-2) | Educational documentation conformance | Covered by DR-1 | Correction included in the accepted increment. |
| [DR-3](#dr-3) | Software predecessor and release sequencing | Not recorded | No formal release allocation or acceptance. |
| [DR-4](#dr-4) | Bounded Minutiae and provenance | Bounded exception granted | Five Increment 1 records only. Four format deficiencies remain open. |
| [DR-5](#dr-5) | Increment 2 design and architectural dependencies | 2A engineering decisions resolved | Later scope unchanged |
| [DR-6](#dr-6) | Increment 2 verification specification | 2A conditions reconciled | 45 active 2A vectors pass focused Calliope tests; full DR-8 gates remain open. |
| [DR-7](#dr-7) | Junie 2A assignment | Issued | Combined 2A accepted with qualifications. See DR-9. |
| [DR-8](#dr-8) | Verification for subsequent increments | Endorsed | Existing submission and System gates remain binding. |
| [DR-9](#dr-9) | 2A configuration supplement | DR-9.01–03 dispositioned | Supplementary 2A only. |
| [DR-10](#dr-10) | BL-0018 governed evidence targets | ACCEPT WITH QUALIFICATIONS · complete | Separate tooling candidate. BL-0016 unchanged. |

# HCRL — BL-0016 Mechane Foundation, Increment 1 and Increment 2 design

## Current standing · PENDING software-0.0.4/001

Mark Hunter, Solution Architect, [accepted Increment 1 with qualifications](../../evidence/software-0.0.4/001/before/ai-agent-tasks/unresolved-bl-0016-increment-1-acceptance.md).
See the [registration Report](../../evidence/software-0.0.4/001/after/ai-agent-reports/20261226T001714Z-bl-0016-increment-1-acceptance.md) and [implementation progress](../../../implementation/bl-0016-progress.md).
DR-1, DR-2 and DR-4 record the limited Increment 1 disposition. The [combined 2A disposition](#increment-2a-acceptance) accepts engineering only. DR-3 release conditions remain open.
No acceptance or allocation of software-0.0.4, subsequent increment or release closure follows.

## Increment 1 submission as recorded

**Standing:** PENDING · prospective `software-0.0.4/001` development/evidence target only. This record does not allocate or accept a software release, publish an artifact, or complete the software HCRL.

**Authority and scope:** [BL-0016 revision 000.002](../../../backlog/BacklogItem-0016-Mechane-Foundation.v000.002.md), [Architecture 1.1.48/001](../../register/1.1.48/hcrl-1.1.48-001.complete.md) DR-4–7/DR-24, and the [reconciled proposal](../../evidence/1.1.48/001/after/mechane-foundation-proposal.002.md). The Solution Architect designated `software-0.0.4/001` as the development and evidence-management boundary for all three increments, with separate authority for each. Only Increment 1 is in this assignment. `software-0.0.3/001` remains exclusively associated with BL-0015/Kleio.

**Predecessor and sequence:** the last completed software HCRL is [software-0.0.2/001](../../register/software-0.0.2/hcrl-software-0.0.2-001.complete.md), whose accepted release locator is `software/v0.0.2`. The direct predecessor relationship for prospective `software-0.0.4` is not established; [software-0.0.3/001](../software-0.0.3/hcrl-software-0.0.3-001.pending.md) remains pending for BL-0015/Kleio. Preserve the Solution Architect's qualification that predecessor acceptance, integration and Paradeigma obligations remain conditions of formal release closure. Do not infer acceptance or carry-forward of Kleio or Paradeigma obligations.

**Candidate source:** accepted Architecture baseline/branch HEAD `23065613a01afa858908926723505eb9e1c043af` on `feature/BL-0016-Mechane-Foundation`, plus the uncommitted source additions enumerated in the [Import Reconciliation Register](../../evidence/software-0.0.4/001/after/import-reconciliation-register.md), the focused test, and the documentation-only correction described in the linked reports. The initial import was byte-identical at 160/160 source files; the current candidate has 157 Java source files with comment-only adaptations and three byte-identical fixtures. A pinned-source comparison with comments/whitespace removed found zero executable-token mismatches. The [source provenance record](../../evidence/software-0.0.4/001/after/UNRESOLVED-bl-0016-increment-1-source-provenance.md), [test evidence](../../evidence/software-0.0.4/001/after/UNRESOLVED-bl-0016-increment-1-test-plan-and-results.md), [Implementation Report](../../evidence/software-0.0.4/001/after/ai-agent-reports/UNRESOLVED-bl-0016-increment-1-implementation-report.md), and [Documentation Correction Report](../../evidence/software-0.0.4/001/after/ai-agent-reports/UNRESOLVED-bl-0016-increment-1-documentation-correction-report.md) record source, scope, verification, and current repository-state observations. No commit, release allocation, or publication is claimed.

**Reports:** [BL-0016 Increment 1 Implementation Report](../../evidence/software-0.0.4/001/after/ai-agent-reports/UNRESOLVED-bl-0016-increment-1-implementation-report.md) and [Documentation Correction Report](../../evidence/software-0.0.4/001/after/ai-agent-reports/UNRESOLVED-bl-0016-increment-1-documentation-correction-report.md). At submission, independent verification and disposition were outstanding.

<a id="dr-1"></a>
## DR-1 — BL-0016 Increment 1 source incorporation and verification

The candidate incorporates the 79 native ArchiMate types, the verified Element closure, 37 datatype classes, 11 support classes, 30 applicable source tests and three source fixtures. The existing Harmonia `Content`, `InformationRepresentation` and `AuthorisationProfileItem` implementations remain unchanged. The initial import verification and subsequent documentation-only correction, including the 539-test Calliope rerun and direct Javadoc generation, are recorded in the linked Test Plan and Results and Documentation Correction Report. The earlier full repository regression remains recorded; it was not rerun for the comment-only correction.

**Implementation-acceptance request:** After independent verification and DR-2 disposition, Solution Architect disposition is requested for BL-0016 Increment 1 only. This is not a request to accept all of software `0.0.4`, close the software HCRL, or allocate a release. The implementation agent requested review before independent verification.

[Independent verification](../../evidence/software-0.0.4/001/after/ai-agent-reports/20261226T001442Z-bl-0016-increment-1-independent-review.md) · The 160 mapped files correspond to the approved revision at Harmonia HEAD `7b5073e505461dc4eb7ab3a1b560ed18fd5da037`. AC-1–3 and the Increment 1 AC-11 checks passed. After a sandbox failure and a separate TIMEOUT, clean verify passed all 61 modules with 1,092 Surefire and 29 Failsafe cases, zero failures, errors or skips. The earlier 2,184 figure is consistent with double counting module summaries. Use the independent XML totals for this review. The Kleio stream warning recurred. Codex recommends ACCEPT WITH QUALIFICATIONS for Increment 1 only.

**Solution Architect disposition:** **ACCEPT WITH QUALIFICATIONS** · Mark Hunter accepts the HCIM import at
`7b5073e505461dc4eb7ab3a1b560ed18fd5da037` as a completed engineering increment under
[BL-0016 revision 000.004](../../../backlog/BacklogItem-0016-Mechane-Foundation.v000.004.md)
and [Architecture 1.1.50/001](../../register/1.1.50/hcrl-1.1.50-001.complete.md).
The authoritative candidate result is **1,121 tests, zero failures, zero errors and zero skips**.
Preserve the historical double-counted result as evidence only. No further Increment 1
investigation or remediation is required.

Carry the recurring Kleio persistence Surefire native stream warning to the Kleio reviewers
for consideration during [Kleio verification and acceptance](../software-0.0.3/hcrl-software-0.0.3-001.pending.md).
Later vectors remain deferred to their assigned increments and System scenarios.
DR-3 release conditions and DR-4 governance deficiencies remain outstanding.

<a id="dr-2"></a>
## DR-2 — Educational documentation conformance

At initial submission, some imported classes and public/protected APIs lacked the educational documentation required by the Harmonia Implementation Guide and BL-0016 expected outcome. A follow-up documentation-only correction, issued in the [corrective Task Details](../../evidence/software-0.0.4/001/before/ai-agent-tasks/UNRESOLVED-bl-0016-increment-1-documentation-correction.md), has now added semantic JavaDoc across all 127 imported production classes and the requested copyright/SPDX header to all 157 imported Java files. Direct JavaDoc generation with `-Xdoclint:all` succeeded, the affected Calliope test suite passed 539 tests, and a comment/whitespace-normalized comparison against the pinned source found no executable-token differences; the actual evidence is in the [Documentation Correction Report](../../evidence/software-0.0.4/001/after/ai-agent-reports/UNRESOLVED-bl-0016-increment-1-documentation-correction-report.md). This correction was submitted for independent review.

[Independent verification](../../evidence/software-0.0.4/001/after/ai-agent-reports/20261226T001442Z-bl-0016-increment-1-independent-review.md) · All 157 Java token streams matched the pin and headers matched the correction instruction. All 127 production files contain JavaDoc. Package-level doclint passed without diagnostics.

**Solution Architect disposition:** The qualified acceptance in [DR-1](#dr-1) includes this verified
documentation correction. No further Increment 1 correction is required.

<a id="dr-3"></a>
## DR-3 — Software predecessor and release sequencing

The prospective `software-0.0.4/001` target is an evidence/development boundary only. `software-0.0.3/001` remains pending for BL-0015/Kleio, and the Solution Architect's stated predecessor acceptance, integration and Paradeigma conditions remain open. No software release identity has been formally allocated or accepted by this work. No Architecture change or release increment is proposed.

**Solution Architect disposition:** Not recorded.

<a id="dr-4"></a>
## DR-4 — Bounded Minutiae and provenance

The exact attributable Task-Issued-At and Report-Produced-At events are unavailable. The issue's local date/time lacks the precision/offset needed to establish those events. Both records retain `UNRESOLVED` filename prefixes; no event time is inferred. The historical submission reported 2,184 tests before reconciliation in DR-1. At that time Surefire reported a corrupted native stream in the unchanged Kleio persistence fork. Its diagnostic output is recorded without treating the warning as a test failure or as resolved.

[Independent verification](../../evidence/software-0.0.4/001/after/ai-agent-reports/20261226T001442Z-bl-0016-increment-1-independent-review.md) · The linked Report identifies the separate review Task with unresolved issuance event and filename prefix. Four prior records still fail the layout check. The disposition below separates timing from format.

**Solution Architect disposition:** Mark Hunter grants a bounded exception for the unavailable original
event times and filename prefixes of these five pre-existing Increment 1 records only.

- [Implementation Task](../../evidence/software-0.0.4/001/before/ai-agent-tasks/UNRESOLVED-bl-0016-increment-1.md)
  and [Report](../../evidence/software-0.0.4/001/after/ai-agent-reports/UNRESOLVED-bl-0016-increment-1-implementation-report.md).
- [Documentation correction Task](../../evidence/software-0.0.4/001/before/ai-agent-tasks/UNRESOLVED-bl-0016-increment-1-documentation-correction.md)
  and [Report](../../evidence/software-0.0.4/001/after/ai-agent-reports/UNRESOLVED-bl-0016-increment-1-documentation-correction-report.md).
- [Independent verification Task](../../evidence/software-0.0.4/001/before/ai-agent-tasks/unresolved-bl-0016-increment-1-independent-review.md).

Retain the unresolved values and prefixes unchanged. The four unrecognised event labels in
the first two pairs remain outstanding governance deficiencies. Preserve the originals
without retrospective edits. Carry these deficiencies to governance review before closure.
The Increment 2 design Task and the new disposition registration Task retain separate
unresolved issuance times and prefixes for Solution Architect treatment before closure.

**Minutiae-Accepted:** Not recorded for the whole group. Only the timing exception above was granted.

**Current state:** pending. No HCRL completion, formal software release allocation, acceptance of later increments, staging, commit, merge, tag, push, publication, deployment or Increment 2 work is claimed or authorised by this record.

## Original Increment 2 design submission

[Task](../../evidence/software-0.0.4/001/before/ai-agent-tasks/unresolved-bl-0016-increment-2-design.md)
and [Report](../../evidence/software-0.0.4/001/after/ai-agent-reports/20261223T093723Z-bl-0016-increment-2-design.md) concern planning only at the same prospective target and HEAD.
At design submission DR-1–4 were pending. DR-4's bounded provenance group also covers the
new Task's unavailable instruction-entry time and report linkage. No implementation acceptance request.
The iteration evidence check returns FAIL for both existing I1 Tasks and both Reports. Their bold
field labels are unrecognised and original times remain unresolved. See [DR-4](#dr-4) for the subsequent bounded disposition.

<a id="dr-5"></a>
## DR-5 · Increment 2 design and architectural dependencies

Review [Design Note 000.001](../../../implementation/bl-0016-increment-2-design-note.v000.001.md)
for BL-0016 revision 000.002, AC-4–6 and AC-11. The proposed sequence separates utility, values
and component. [Architecture review](../1.1.49/hcrl-1.1.49-001.pending.md) governs Role, record form,
common resources, Jakarta dependency authority and future plant commitments. Resolve affected matters
before dependent implementation. Confirm namespace provision, API and failure conventions, lifecycle
admission, association and shutdown treatment. Automatic CDI parent assembly stays deferred.

**2A decision · Mark Hunter, Solution Architect.** The [direction](../../evidence/software-0.0.4/001/before/ai-agent-tasks/unresolved-bl-0016-2a-reconciliation.md)
resolves the [Design Note 000.003](../../../implementation/bl-0016-increment-2-design-note.v000.003.md)
packages under `net.fhirfactory.harmonia`. Use frameworks.concurrent for the wrapper and
exception, model.operations for state, status and heartbeat, model.configuration for ConfigurationObject.
Use one opaque owner-supplied Topic directly. Both durations are mandatory, minimum non-negative,
maximum positive, minimum at most maximum. Protect mutable data externally and expose a detached
immutable snapshot without secrets. No internal lock, extra activity UUID or identifier class.
The [separate Architecture review](../1.1.51/hcrl-1.1.51-001.pending.md)
covers general naming and UUID text. 2A consumes opaque Topics and needs no codec or migration.

<a id="dr-6"></a>
## DR-6 · Increment 2 verification specification

Review [Calliope 000.001](../../../testing/plans/calliope-test-plan.v000.001.md) and proposed
[System plan reference](../../../testing/plans/system-test-plan.md). All 52 outcomes have specified
observations. SC-30/31 require real CDI. MC-01–06 remain future inputs. No software tests were
executed under the design/reconciliation Task. Integrated verification and DR-3 conditions remain open.

**Reconciled 2A verification.** [Calliope 000.003](../../../testing/plans/calliope-test-plan.v000.003.md)
retires CALLIOPE-HB-0001.02 without rebinding it. Twelve fresh conditions (.03–.14)
bring 2A from 34 to 45 vectors and the plan from 81 to 92 active vectors. The 47 SC
vectors and later Mechane cases remain unchanged. BL-0016 000.004 retains AC-6 value
coverage and AC-11. The new heartbeat conditions refine the required data outcomes.
DR-8 remains binding. At the point of this verification-plan reconciliation, no execution or acceptance had been recorded.

**Implementation verification for the issued Task.** The final Calliope candidate passed all 45
active Increment 2A vectors in a 584-test module package run (zero failures, errors or skips).
The [Test Report](../../evidence/software-0.0.4/001/after/calliope-increment-2a-test-report.md)
maps every vector to its executable method, command and observed result; the
[candidate inventory](../../evidence/software-0.0.4/001/after/calliope-increment-2a-candidate-inventory.md)
binds the base, source/test bytes, local artifact and effective Calliope environment.
The final package's dependency tree has JUnit only at test scope; public signatures and
`ProtectedResource` bytecode were inspected; strict JavaDoc doclint passed.
The subsequent clean rebuild, exact-source 584-test rerun and fresh packaged API inspection are
preserved in the [final verification addendum](../../evidence/software-0.0.4/001/after/ai-agent-reports/20261226T012139Z-bl-0016-increment-2a-verification-addendum.md);
the original Implementation Report timestamp remains unchanged.

The required full-reactor `mvn -B -ntp clean verify` attempts at 480 seconds and 580 seconds ended
**TIMEOUT**. The longer attempt reached module 52 of 61 (`kleio-fhir`); no full-reactor PASS or FAIL
was established. These development attempts predated final test/documentation refinements and are
not relied upon as exact-final-candidate integration PASS. The final candidate's solution-wide
regression/integration gate remains unresolved.

No composed runtime or Paradeigma System environment was started. K01–K11, Kybernetes CP-1–3,
THEMIS-RECOV-0004, LOGGING-SYSTEM-0002 and Mechane System witnesses remain unexecuted and require
explicit Solution Architect treatment under DR-8 before acceptance. The 2A candidate is returned
pending independent verification and disposition; this execution does not accept software `0.0.4`,
close the HCRL, allocate a release or advance to Increment 2B. The Task issuance event remains
`UNRESOLVED` under DR-4; the earlier bounded timing exception is not extended.

<a id="dr-7"></a>
## DR-7 · Junie 2A assignment

[Draft execution scope](../../evidence/software-0.0.4/001/after/proposed-junie-increment-2.md)
requires separate issuance after applicable decisions and exact base identification. No extension
of Increment 1 authority, allocation, transition or implementation follows from this submission.

[Increment 2A Task](../../evidence/software-0.0.4/001/after/junie-bl-0016-2a.md) ·
[Preparation Report](../../evidence/software-0.0.4/001/after/ai-agent-reports/20261226T002151Z-bl-0016-2a-task-preparation.md).
The first unissued Task proposed package and heartbeat choices. The preparation Task has a separate unresolved issuance
time and prefix for treatment before closure.

**Current submission.** [Junie Task 000.002](../../evidence/software-0.0.4/001/after/junie-bl-0016-2a.v000.002.md)
supersedes the earlier proposal for issuance. [Reconciliation Report](../../evidence/software-0.0.4/001/after/ai-agent-reports/20261226T004314Z-bl-0016-2a-reconciliation.md).
The engineering choices are settled. At the point of that reconciliation Report, explicit
Solution Architect issuance remained pending. Preserve DR-1 and all existing working changes.
The reconciliation Task has its own unresolved entry time and prefix for treatment before closure.
No expansion of DR-4.

**Issued assignment and candidate submission.** The subsequent operative instruction explicitly
issues [Task revision 000.002](../../evidence/software-0.0.4/001/after/junie-bl-0016-2a.v000.002.md).
The [formal Task record](../../evidence/software-0.0.4/001/before/ai-agent-tasks/unresolved-junie-bl-0016-2a.md)
preserves the verbatim instruction and records `Task-Issued-At: UNRESOLVED`; its unavailable original
time and prefix remain for Solution Architect treatment under DR-4. This does not extend the earlier
bounded exception.

The completed Calliope 2A candidate and [Implementation Report](../../evidence/software-0.0.4/001/after/ai-agent-reports/20261226T011856Z-bl-0016-increment-2a-implementation-report.md),
[45-vector Test Report](../../evidence/software-0.0.4/001/after/calliope-increment-2a-test-report.md)
and [candidate source inventory](../../evidence/software-0.0.4/001/after/calliope-increment-2a-candidate-inventory.md)
are returned for independent verification and Solution Architect acceptance of **Increment 2A only**.
The [verification addendum](../../evidence/software-0.0.4/001/after/ai-agent-reports/20261226T012139Z-bl-0016-increment-2a-verification-addendum.md)
records the final clean build and packaged candidate hash.
Full-reactor and composed System gates remain unresolved as recorded in DR-6; no acceptance or waiver
is inferred. No software release allocation/closure, publication, deployment, Git transition or
Increment 2B work is claimed or authorized. The pending HCRL remains open for independent verification
and attributable Solution Architect disposition.

<a id="dr-8"></a>
## DR-8 — Verification for subsequent increments

Mark Hunter endorsed the following approach in the [disposition Task](../../evidence/software-0.0.4/001/before/ai-agent-tasks/unresolved-bl-0016-increment-1-acceptance.md).

- During increment work, verify affected modules, relevant dependency consumers and increment-specific behaviour. Compile the full reactor where appropriate.
- Verify the complete Maven reactor including live integration suites for the release candidate.
- Exercise the composed runtime and applicable [Paradeigma scenarios](../../../testing/plans/system-test-plan.md#integrated-paradeigma-gate) for System acceptance.

**Submission constraint.** Deferring all solution-wide tests until release candidacy would conflict
with [BL-0016 AC-11 and the submission requirements](../../../backlog/BacklogItem-0016-Mechane-Foundation.v000.004.md#acceptance-criteria)
and [Software Development Praxis §§4 and 6](../../../governance/software-development-praxis.md#6-solution-wide-candidate-submission-and-evidence).
Every acceptance submission, including an increment submitted through a software PR or HCRL,
requires exact-candidate component tests, solution-wide regression and integration, and applicable
architecture and implementation conformance checks. Focused tests and compilation alone cannot
establish readiness. Record any missing required verification for explicit Solution Architect
disposition before treating the prerequisite as met. All mandatory criteria and vectors remain in force.

<a id="dr-9"></a>
## DR-9 · Supplementary configuration foundation

### Original proposal and review request

The [instruction](../../evidence/software-0.0.4/001/before/ai-agent-tasks/unresolved-bl-0016-2a-supplement.md)
reports Solution Architect approval of the 2A scope extension. DR-6 and DR-7 results
remain specific to Task 000.002. [Task 000.003](../../evidence/software-0.0.4/001/after/junie-bl-0016-2a.v000.003.md)
is unissued. No implementation or acceptance follows from this review.

**Architecture recommendation.** Retain [1.1.50 DR-1, DR-3 and DR-9](../../register/1.1.50/hcrl-1.1.50-001.complete.md)
and the [Calliope boundary](../../../continuum/application/application-component/466ad8f75a954c0581b5bba090443849.md#mechane-foundation).
No mandatory Continuum amendment identified for passive input models and a JDK-only
lookup utility. AX-14 separates mutable declarations from installed immutable
snapshots, Concept from Role, and declaration revision from software version.
The ProcessingPlant retains file ownership and nested segments. Kybernetes retains
reconciliation. AX-07 and Invariant 7 require safe diagnostics and preserve Themis
authority. Input or checksum presence grants no trust. No dependency on pending
[1.1.51 Topic/UUID changes](../1.1.51/hcrl-1.1.51-001.pending.md).
If a normative file format, trust protocol or environment precedence policy is
desired, bring it separately for architectural adjudication before dependent work.

**Backlog recommendation for disposition.** [BL-0016 000.004](../../../backlog/BacklogItem-0016-Mechane-Foundation.v000.004.md)
specifies a configuration base in 2A. AC-6 covers state and AC-11 regression.
Neither defines these new outcomes. Propose 000.005 updating overview, context,
requirements, 2A activity, outcomes and plan references with the bounded additions
and exclusions in [Design Note 000.004](../../../implementation/bl-0016-increment-2-design-note.v000.004.md).
Retain AC-1–18 including later AC-12/16 and the original candidate's revision.
No existing client migration identified for these additive types. Verify consumers under AC-11.

| Proposed criterion | Observable result | Verification |
| --- | --- | --- |
| AC-19 · I2A declarations | Three documented mutable classes preserve owner, file metadata, independent version, checksum text and distinct component Topics through conventional access and inheritance. Effective configuration remains unchanged. | CF-01–04, CO regression, source and JavaDoc review. |
| AC-20 · I2A environment | JDK-only lookup normalises names, defaults only on absence, distinguishes empty values, rejects malformed typed input and preserves enum type without value disclosure. | ENV-01–07, dependency inspection and safe diagnostic review. |

**Review requested.** Confirm the architecture assessment, backlog amendment and
the Note's proposed parsing and failure semantics before separate issuance.
[Calliope 000.004](../../../testing/plans/calliope-test-plan.v000.004.md) adds 28 to 45
active 2A vectors. All 47 SC vectors remain in 2B. [System 000.006](../../../testing/plans/system-test-plan.md)
updates navigation only. No tests executed for the supplement. Under AX-15/17
retain the unresolved integrated outcome, independent review, all DR-8 obligations
and DR-3/4 conditions. The preparation instruction's entry time and filename prefix
need separate Solution Architect treatment before closure. No earlier exception applies.

[Preparation Report](../../evidence/software-0.0.4/001/after/ai-agent-reports/20261226T025456Z-bl-0016-2a-supplement.md)

### Solution Architect dispositions

[Authorisation](../../evidence/software-0.0.4/001/before/ai-agent-tasks/unresolved-bl-0016-2a-authorisation.md)
settles the proposal above and authorises issuance within the corrected scope.

<a id="dr-9-01"></a>
#### DR-9.01 · Architecture · ACCEPT

Retain Architecture 1.1.50. No Enterprise Continuum amendment is required.

<a id="dr-9-02"></a>
#### DR-9.02 · Backlog · ACCEPT

Published [BL-0016 000.005](../../../backlog/BacklogItem-0016-Mechane-Foundation.v000.005.md)
with AC-19 configuration declarations and AC-20 environmental property access.
AC-1–18 and earlier assignment bases remain intact.

<a id="dr-9-03"></a>
#### DR-9.03 · Engineering · ACCEPT WITH CORRECTION

The reviewed 000.004 configuration model and lookup rules stand with one correction.
Mandatory Strings reject empty and whitespace-only values. Optional Strings preserve
all supplied values verbatim. Defaults apply only to absence. All other parsing,
validation, failure and diagnostic restrictions stand.
[Design Note 000.005](../../../implementation/bl-0016-increment-2-design-note.v000.005.md)
and [Calliope 000.005](../../../testing/plans/calliope-test-plan.v000.005.md)
implement this correction. Retire CALLIOPE-ENV-0002.04 and bind .06–.09 separately.
[System 000.006](../../../testing/plans/system-test-plan.md) is final for this scope.
The 76 active 2A vectors include 45 regression, 8 CF and 23 ENV. All 47 SC remain
in 2B. DR-6 TIMEOUT evidence, DR-8 verification, independent review, DR-1 qualifications,
DR-3 sequencing and DR-4 provenance obligations stand. No implementation acceptance.

**Issued to Junie.** [Formal assignment](../../evidence/software-0.0.4/001/before/ai-agent-tasks/unresolved-junie-bl-0016-2a-issued.md)
incorporates [Task 000.004](../../evidence/software-0.0.4/001/after/junie-bl-0016-2a.v000.004.md).
The authorisation entry timestamp and affected provenance prefixes remain unresolved
for Solution Architect treatment before closure. The repository issuance clock
records a separate event. No earlier timing exception extends to this work.

[Issuance Report](../../evidence/software-0.0.4/001/after/ai-agent-reports/20261226T030003Z-bl-0016-2a-issue.md) · Repository assignment issued. CLI receipt unconfirmed because authentication was unavailable.

#### Task 000.004 application result · candidate returned

The issued [Task 000.004](../../evidence/software-0.0.4/001/after/junie-bl-0016-2a.v000.004.md)
was implemented within its Calliope-only scope. The supplementary
[Implementation Report](../../evidence/software-0.0.4/001/after/ai-agent-reports/20261226T031733Z-bl-0016-increment-2a-supplement-implementation-report.md),
[76-vector Test Report](../../evidence/software-0.0.4/001/after/calliope-increment-2a-supplement-test-report.md)
and [candidate inventory](../../evidence/software-0.0.4/001/after/calliope-increment-2a-supplement-candidate-inventory.md)
record the combined candidate and its verification.

- All 76 active Increment 2A vectors passed in the clean Calliope package: 615 tests, zero failures, errors or skips. The original 14-file candidate and 45-vector Report were preserved unchanged; seven supplementary files are separately inventoried.
- Strict Javadoc, the Calliope dependency tree, and packaged API/bytecode checks passed. No new production dependency or consumer migration was introduced.
- The bounded full-reactor `mvn -B -ntp clean verify` attempt is **TIMEOUT** (600 seconds, exit 124) at module 53 of 61, `kleio-persistence`; no overall reactor result is established. This is not a PASS or FAIL and leaves DR-8 solution-wide verification unresolved.
- System Test Plan 000.006 obligations remain open: K01–K11, all Kybernetes cases/vectors across CP-1–3, THEMIS-RECOV-0004 (TF-SY03), LOGGING-SYSTEM-0002 and expressly carried Kleio witnesses. No composed runtime/Paradeigma run or 2B work was performed.

The formal [Task record](../../evidence/software-0.0.4/001/before/ai-agent-tasks/unresolved-junie-bl-0016-2a-issued.md)
continues to preserve the original Task-Issued-At and filename prefix as `UNRESOLVED` for Solution Architect treatment under DR-4. The candidate is returned for independent verification and attributable Solution Architect disposition; no implementation acceptance, release allocation/closure, publication, deployment, commit, push or branch transition is claimed or authorised. The pending HCRL remains open.

The [final verification addendum](../../evidence/software-0.0.4/001/after/ai-agent-reports/20261226T032005Z-bl-0016-increment-2a-supplement-final-verification.md)
records the post-Report same-source 615-test Calliope rebuild and regenerated JAR identity. It changes no source bytes and does not resolve or retry the full-reactor `TIMEOUT` or any outstanding System gate.


#### Independent review of the combined 2A candidate · original recommendation

[Independent Report](../../evidence/software-0.0.4/001/after/ai-agent-reports/20261226T033329Z-bl-0016-increment-2a-independent-review.md) ·
[Verification evidence](../../evidence/software-0.0.4/001/after/calliope-increment-2a-independent-verification.md)

Codex recommends **ACCEPT WITH QUALIFICATIONS for Increment 2A engineering only**.
All 21 source and test hashes match. Independent builds preserved the 539 Increment 1
cases and the original 45 vectors, adding 31. All 76 behaviours passed with
supplementary review probes for timing, paired typed parsing and protected heartbeat
access. The Report identifies regression-test and semantic JavaDoc deficiencies for
disposition. No production changes were made.

Under DR-8 the independent clean verify passed 61 modules and 1,197 tests with no
failures, errors or skips in 616.86 s. At 600 s Kleio persistence was still progressing
in AuditCustodyTest. The original TIMEOUT stands. The exact original operation remains
uncertain. Retain the Kleio stream warning, verification limits, DR-1/3/4 qualifications,
unresolved Task events and all System 000.006 and applicable Kleio obligations.

The reviewer considers 2B technically ready subject to disposition and separate
authority. No acceptance, advancement or release decision is recorded.

<a id="increment-2a-acceptance"></a>
#### Combined Increment 2A · ACCEPT WITH QUALIFICATIONS

The [Solution Architect decision](../../evidence/software-0.0.4/001/before/ai-agent-tasks/unresolved-bl-0016-2a-acceptance-2b-preparation.md) accepts the combined 2A engineering
candidate reviewed above. Carry all four retained timing, environment, heartbeat
and JavaDoc corrections to Junie in the [2B assignment](../../evidence/software-0.0.4/001/after/junie-bl-0016-2b.v000.001.md).
[Preparation Report](../../evidence/software-0.0.4/001/after/ai-agent-reports/20261227T070713Z-bl-0016-2a-acceptance-2b-preparation.md). The assignment awaits issue. Codex retains
design, governance and independent verification. Preserve existing qualifications,
DR-3, DR-4, DR-8 and all System and release gates. The preparation Task timestamp
and prefix remain unresolved. No release or progression authority follows.

<a id="dr-10"></a>
## DR-10 — BL-0018 governed evidence targets · complete with qualifications

The Solution Architect [approved Codex execution](../../evidence/software-0.0.4/001/before/ai-agent-tasks/unresolved-bl-0018-engineering.md) of
[assignment 000.001](../../../implementation/bl-0018-engineering-assignment.v000.001.md) in this development iteration.
[BL-0018 000.001](../../../backlog/BacklogItem-0018-Governed-Evidence-Targets.v000.001.md) is separately attributable.
DR-1 through DR-9 and all BL-0016 decisions, candidates and obligations stand.

The [candidate](../../evidence/software-0.0.4/001/after/bl-0018/candidate.sha256) applies the closed three-stream
boundary to evidence checks and emission. ArchiMate preparation remains exclusive
to Architecture. [Implementation Report](../../evidence/software-0.0.4/001/after/ai-agent-reports/20261227T064347Z-bl-0018-engineering.md) records AC-1 through AC-6.
AC-1–5 demonstrated. AC-6 evidence supplied for independent review. Focused tests
30/30, grouped tooling 111/111, architecture and browser checks passed.
Serial Makefile TIMEOUT at 420 s after 52 passes. Maven passed 66 projects
and 1,274 tests. Retain the Kleio native-stream warning.

**Disposition requested.** Review the tooling result and grouped coverage.
The four existing BL-0016 field errors still produce FAIL for this iteration.
BL-0018 adds one unresolved Task issuance event and filename prefix requiring
separate treatment before closure. No exception assumed. Independent review,
predecessor and deployed System Plan 000.006 gates remain open. Require explicit
disposition for any missing mandatory verification before reliance. No release
allocation, acceptance, closure or Git action.

### BL-0018 verification · submission history

The [Solution Architect direction](../../evidence/software-0.0.4/001/before/ai-agent-tasks/unresolved-bl-0018-verification.md)
accepted the implementation Report for verification and granted the bounded
temporal exception for the [original BL-0018 Task](../../evidence/software-0.0.4/001/before/ai-agent-tasks/unresolved-bl-0018-engineering.md) only.
Its original issuance time and prefix remain unavailable. The separate verification
Task also lacks an attributable event time and prefix. Explicit disposition is requested
for that event. No extension inferred.

[Verification Report](../../evidence/software-0.0.4/001/after/ai-agent-reports/20261227T065151Z-bl-0018-verification.md) recommends acceptance of BL-0018
000.001 only, manifest SHA-256 `59f4c18e5d98cd7208ae6de425564765e1e32adc438cb7a779242f7632373e50`.
AC-1 through AC-5 passed and AC-6 reviewability was established. Codex performed
the implementation and this separate verification using fresh fixtures.
No separate reviewer sign-off claimed. Retain the serial TIMEOUT, BL-0016 field
errors and Kleio warning. All existing System, predecessor and closure gates remain.

### BL-0018 · ACCEPT WITH QUALIFICATIONS · complete

The [Solution Architect decision](../../evidence/software-0.0.4/001/before/ai-agent-tasks/unresolved-bl-0018-adjudication.md) accepts AC-1–6 for the exact manifest
above and accepts Codex implementation and verification without a separate reviewer
for this assignment. [Recording Report](../../evidence/software-0.0.4/001/after/ai-agent-reports/20261227T065337Z-bl-0018-adjudication.md).
Retain the serial TIMEOUT, four BL-0016 field errors and Kleio warning. The bounded
exception covers only the three BL-0018 Tasks and corresponding instruction events
linked here under DR-10 (implementation, verification and adjudication). Each original
issuance time and prefix remains unresolved pending attributable evidence. The shared
adjudication instruction supplies no future exemption. BL-0016, System verification,
predecessor and release obligations remain open under this pending HCRL.
