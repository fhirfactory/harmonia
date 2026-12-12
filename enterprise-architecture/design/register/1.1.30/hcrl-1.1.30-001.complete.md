<!-- Copyright (c) 2026 Mark Hunter. SPDX-License-Identifier: GPL-3.0-or-later -->

| Decision Review | Subject | Solution Architect Disposition | Comment |
| --- | --- | --- | --- |
| [DR-1](#dr-1) | Engineering specification and publication locations | Accepted — incorporated result confirmed | F-01 disposition applied. Seven completed records restored byte-for-byte. |
| [DR-2](#dr-2) | Maintained test-plan hierarchy, case identification and candidate evidence | Accepted — incorporated result confirmed | F-02 disposition applied. Vector IDs are bound to defined conditions. |
| [DR-3](#dr-3) | Bounded Minutiae | Accepted within disclosed scope | Supporting records and path-only navigation preserved. |

# HCRL 1.1.30 / 001 — Engineering Continuum reorganisation

**COMPLETE — Solution Architect acceptance recorded and Architecture 1.1.30
registered. Git commit and publication operations are outside this working-tree
closure.**

**Attributable confirmation.** In the [closure Task][closure-task], issued
2026-12-06T23:48:58.626Z, the Solution Architect accepted the Engineering
Continuum reorganisation and test-identification governance changes,
including the verified F-01 and F-02 corrections. The [restoration Task][restore-task],
issued 2026-12-06T23:51:22.029Z, directs restoration of that reviewed state.
The [restored candidate fingerprints][restored-entry] bind the accepted result
to base bef761bd1a3dcb2e34ecadba6a6069c4b3fb770a and the exact working-tree paths.
The pending record below remains the historical review input.

**Release and scope.** The accepted predecessor is
[Architecture 1.1.29](../../register/1.1.29/hcrl-1.1.29-001.complete.md).
The expected-current patch operation allocated 1.1.30 once in
[root release authority](../../../../architecture-release.json). This is a
governance-only transition. The existing canonical Continuum and frozen
Architecture publications retain their recorded standing and bytes; no new
Exchange or reader publication was generated. The pending Themis software
HCRL and Themis implementation remain unchanged from the accepted candidate.

**Closure checks and repository boundary.** The [closure Report][closure-report]
records restoration and verification, and the [pending review][pending-review]
preserves earlier authority and findings. The accepted increment and candidate
remain in the unstaged working tree for separately authorised Git handling.
HEAD and branch were preserved. Earlier failure, pending confirmation and
unallocated-release language preserved in the following DRs describes review
history. The dispositions, corrective evidence and closure facts govern now.

<a id="dr-1"></a>
## DR-1 — Engineering specification and publication locations

The accepted predecessor places the sole Backlog Item source in docs/backlog.
The authorised candidate relocates the 31 governed backlog documents and
three maintained implementation documents into [backlog/](../../../backlog/)
and [implementation/](../../../implementation/), respectively. The proposed
[Software Development Praxis](../../../governance/software-development-praxis.md#engineering-artefact-locations)
reflects the new locations and records docs/ as the intended publication
destination. Existing Continuum source, accepted publication paths, output
machinery, specialised contracts, and the standing of qualified
legacy sections remain governed by their respective authorities.
Authority and standing follow the applicable decision and preserved identity,
consistent with AX-06 and AX-17. The scheme preserves the distinction between
working specifications, execution evidence and acceptance under AX-08 and AX-14.

The [relocation and reference inventory][inventory] records the file mappings,
path-only navigation edits and the excluded historical files.
The Architecture Completion Plan and qualified legacy sources under docs/
remain for separate determination. This candidate establishes no publication
migration; the architecture and software release authorities have not changed.

Canonical Continuum validation and its current local-link check passed.
Scoped review found no newly broken live Markdown references. Older unresolved
references and preserved historical locators are listed in the inventory.
The change set requires Solution Architect acceptance and the existing
Architecture release process before becoming accepted governance.

### Formal review findings

- **PASS — Architectural continuity.** The 34 moved documents match their
  pre-move contents after accounting for path rebases and the separate Backlog
  README location rule. Canonical architecture, publications and executable
  sources are outside the change set.
- **PASS WITH QUALIFICATIONS — Engineering authority and navigation.** The new
  authority locations agree across the operational sources. The convergence
  plan's pre-existing stale baseline label and missing historical Logging
  specification reference remain recorded qualifications. Root release authority
  and the accepted software roadmap control their respective meanings.
- **FAIL F-01 — Completed HCRL immutability.** Seven completed register records
  have in-place link changes. They are mechanical in meaning, but the
  [immutability rule](../../../governance/architecture-governance.md#completion-correction-and-pending-provenance)
  requires preserving completed records and provides for an attributable
  non-semantic erratum. Proposed disposition · Restore completed bytes and record
  current locators in separate authorised evidence, or adjudicate a bounded
  attributable erratum before acceptance. The Report lists all seven records.

**Solution Architect disposition, 2026-12-06T23:44:29.239Z.** The
[correction Task][correction-task] accepts F-01 and requires exact restoration
of all seven completed records without errata. **PASS after correction.** All
seven files match their blobs at accepted registration commit
93f62651c52751219c43b13a9684e6f01895c2fd and at candidate HEAD. The
[relocation inventory][inventory] maps the nine historical references to current
targets separately. The [correction Report][correction-report] records verification.

### Closure preflight — exact candidate correspondence

The Solution Architect's [closure Task][closure-task], issued
2026-12-06T23:48:58.626Z, accepts the reviewed Engineering Continuum
reorganisation and test-identification governance changes with the verified
F-01 and F-02 corrections. **Closure gate FAIL.** At closure entry four Topic
and TopicMask evidence records expressly retained at their original locations
in the reviewed candidate were staged as relocations. Two moved reports
also had working-tree edits and six reviewed documents had new locator
edits. The [closure preflight Report][closure-preflight] records the difference
and confirms the pending Themis software HCRL matches the reviewed bytes.
At that point release allocation and registration were paused under the
exact-input rule. The subsequent [restoration Task][restore-task] resolved the
disposition. **Closure gate PASS after restoration.** All four files match
their original Git blobs, the six related paths match their prior SHA-256
fingerprints, and the additional renames are absent from the index and
working tree. The [closure Report][closure-report] records the resulting checks.

<a id="dr-2"></a>
## DR-2 — Maintained test-plan hierarchy, case identification and candidate evidence

The [System Test Plan](../../../testing/plans/system-test-plan.md) scopes
solution-wide obligations and refers to the [Themis Test Plan](../../../testing/plans/themis-test-plan.md).
The Themis plan retains revision 000.001, initial applicability and the
64 existing scenario specifications with their Unit, Integration and System
classification. Parent/child plan structure establishes navigation.
The executable boundary determines the test level. Candidate coverage, readiness,
Java execution references and unresolved candidate questions remain under
[software-0.0.0/001 evidence][coverage]. The exact incoming uncommitted plan is
retained as a historical archive at the originating iteration.

This candidate supplies no new scenarios for other subsystems. The Themis
candidate retains its existing pending acceptance and Architecture 1.1.29
applicability. Rebased links in its HCRL provide navigation to the same
backlog revisions and roadmap. The initial split preserved the original
scenario identifiers, levels, procedures, outcomes, failure criteria and required
evidence, with matching candidate observations retained separately.

**Solution Architect direction, 2026-12-06T23:34:35.451Z.** The
[follow-up Task][test-id-task] authorises the
[Test Identification Convention](../../../governance/test-identification.md)
in this same pending iteration. The case format is
SUBSYSTEM-FUNCTIONAL-AREA-SEQUENCE. Vectors use a dot and a stable ordinal.
Each owning plan manages its identifiers, with no central allocation. The Themis
plan replaces the 64 Foundation identifiers and retains the
[complete historical correspondence](../../../testing/plans/themis-test-plan.md#historical-case-correspondence).
The system plan cites Themis-owned cases for integrated obligations.
The [follow-up Report][test-id-report] records the bijection, reference and
content checks. This extension changes identification and navigation while
preserving test levels, obligations, scenario meaning and Themis acceptance standing.

### Formal review findings

- **PASS — Hierarchy, release independence and case continuity.** System scope
  cites five Themis-owned cases. The 64 normative cases and their coverage
  observations correspond to the source plan. Case IDs are unique and their
  historical mapping is bijective. The software target remains applicability and
  evidence context.
- **FAIL F-02 — Vector stability.** Themis prescribes numbering in listed order
  while the convention requires each assigned number to remain stable. The
  procedures use prose lists without pinned vector bindings. Proposed disposition
  · Record enduring vector-to-condition bindings for existing cases and govern
  new and retired ordinals independently of display order, preserving the
  historical ordinal correspondence.

**Solution Architect disposition, 2026-12-06T23:44:29.239Z.** The
[correction Task][correction-task] accepts F-02 and directs permanent case-vector
bindings, unused IDs for new vectors and retention of prior meanings.
**PASS after correction.** The [Test Identification Convention](../../../governance/test-identification.md)
and [Themis bindings](../../../testing/plans/themis-test-plan.md#stable-vector-bindings)
establish identity independently of presentation. The plan preserves its 64
case IDs, their legacy correspondence and every normative scenario field. The
legacy example TF-P02-01 retains its corresponding wrong-issuer condition.
The [coverage record][coverage] preserves its candidate scope and distinguishes
unestablished historical vector correspondence. The [correction Report][correction-report]
records verification and the treatment of open-ended cases.

<a id="dr-3"></a>
## DR-3 — Bounded Minutiae

Supporting work comprises the [Task][task], [Report][report],
[relocation and reference inventory][inventory], [follow-up Task][test-id-task]
and [follow-up Report][test-id-report]. The bounded group also covers
path-only corrections to live navigation in historical artefacts. Prior path
references used as evidence of historical repository state retain their meaning.

### Formal review findings and recommendation

**PASS WITH QUALIFICATIONS — Supporting records.** The [review Task][formal-task],
[entry fingerprints][formal-entry] and [review Report][formal-report] bind the
reviewed candidate. The completed register edits require the DR-1 disposition.
The formal review recommended holding acceptance until F-01 and F-02 were
dispositioned. The Solution Architect subsequently accepted the findings and
authorised the bounded corrections recorded in DR-1 and DR-2. The retained
formal Report records the earlier state. The [correction Task][correction-task]
and [correction Report][correction-report] document the verified result for final
Solution Architect consideration. The final attributable confirmation and application facts above complete the review.

Minutiae-Accepted: Yes

Comment: The Solution Architect accepted the overall reviewed candidate
including the verified corrections under the closure Task. This records the
disclosed supporting group within that accepted scope and excludes the
additional relocation reversed under the restoration Task.

[task]: ../../evidence/1.1.30/001/before/ai-agent-tasks/20261206T230738Z-engineering-continuum-reorganisation-task.md
[inventory]: ../../evidence/1.1.30/001/after/relocation-and-reference-inventory.json
[report]: ../../evidence/1.1.30/001/after/ai-agent-reports/20261206T231601Z-engineering-continuum-reorganisation-report.md
[coverage]: ../../evidence/software-0.0.0/001/after/test-planning/themis-foundation-test-plan-coverage.v000.001.md

[test-id-task]: ../../evidence/1.1.30/001/before/ai-agent-tasks/20261206T233435Z-test-identification-convention-task.md
[test-id-report]: ../../evidence/1.1.30/001/after/ai-agent-reports/20261206T233630Z-test-identification-convention-report.md

[formal-task]: ../../evidence/1.1.30/001/before/ai-agent-tasks/20261206T233926Z-formal-architecture-change-review-task.md
[formal-entry]: ../../evidence/1.1.30/001/before/reviewed-candidate.json
[formal-report]: ../../evidence/1.1.30/001/after/ai-agent-reports/20261206T234219Z-formal-architecture-change-review-report.md


[correction-task]: ../../evidence/1.1.30/001/before/ai-agent-tasks/20261206T234429Z-review-corrections-task.md
[correction-report]: ../../evidence/1.1.30/001/after/ai-agent-reports/20261206T234645Z-review-corrections-report.md

[closure-task]: ../../evidence/1.1.30/001/before/ai-agent-tasks/20261206T234858Z-architecture-closure-task.md
[closure-preflight]: ../../evidence/1.1.30/001/after/ai-agent-reports/20261206T235028Z-architecture-closure-preflight-report.md


[restore-task]: ../../evidence/1.1.30/001/before/ai-agent-tasks/20261206T235122Z-restore-reviewed-candidate-task.md
[restored-entry]: ../../evidence/1.1.30/001/before/restored-candidate-entry.json
[closure-report]: ../../evidence/1.1.30/001/after/ai-agent-reports/20261206T235435Z-architecture-closure-report.md
[pending-review]: ../../review/1.1.30/hcrl-1.1.30-001.pending.md
