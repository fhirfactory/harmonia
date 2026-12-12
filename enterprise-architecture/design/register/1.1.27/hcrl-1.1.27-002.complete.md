<!-- Copyright (c) 2026 Mark Hunter. SPDX-License-Identifier: GPL-3.0-or-later -->

| Decision Review | Subject | Solution Architect Disposition | Comment |
| --- | --- | --- | --- |
| [DR-1](#dr-1) | Retire the exploratory ArchUnit requirement | ACCEPTED | Accept the exact five-file retirement. Preserve the architectural invariants, applicable Praxes and prospective testing expectations. |
| [DR-2](#dr-2) | Release and verification treatment | ACCEPTED WITH QUALIFICATIONS | Accept the 1.1.26 → 1.1.27 scope, the exact two-path DR-5 repair once, the unresolved zero-test ArchUnit result and retention of the frozen publications. |
| [DR-3](#dr-3) | Bounded Minutiae | ACCEPTED WITH QUALIFICATIONS | Accept the two reviewed historical issuance-time and filename-prefix uncertainties under the bounded Minutiae group. |

# HCRL 1.1.27 / 002 — ArchUnit verification requirement retirement

**Status** · COMPLETE. The Solution Architect confirmed the exact incorporated
result and authorised registration of Architecture 1.1.27 with its recorded
qualifications. The underlying source and release changes remain unstaged.

**Final confirmation.** The Solution Architect states that the Stage 1 changes
and Stage 2 release increment have been accepted and explicitly authorises
final closure and registration of HCRL 1.1.27/002. The [issued closure instruction][closure-authority]
preserves DR-1 through DR-3, the zero-test ArchUnit result, historical issuance-time
uncertainties and the frozen 1.1.25 publications. The [closure receipt][closure-receipt]
pins the exact incorporated result. The [pending review][closure-pending] remains
available as the pre-registration decision history.

**Origin** · Accepted Architecture 1.1.26. The reviewed amendment source checkpoint is Git
`718fc278be5b89b6138d4341feddefce1269eaa6`. DR-2 records its correspondence to the delivery source.

**Resulting release** · Architecture patch 1.1.27, allocated once from 1.1.26 and distinct from the
[cancelled non-release iteration 001][cancelled].

**Authority** · [Amendment Task][task], [software reset review][software] and
[Solution Architect dispositions][approved-task] against the [reviewed preimage][approved-preimage].
The [Stage 1 authority][stage-1-task] authorised the exact two patches against
the [approved HCRL preimage][stage-1-preimage]. The [Stage 2 authority][stage-2-task]
accepted the Stage 1 result with its recorded qualifications and authorised the
single increment against the [Stage 2 entry record][stage-2-preimage]. The
[closure confirmation][closure-authority] governs final registration.

<a id="dr-1"></a>
## DR-1 — Retire the exploratory ArchUnit requirement

**Solution Architect disposition · ACCEPTED.** Accept the
[exact five-file amendment][patch] for Stage 1 application. It
removes the mandatory exploratory suite, the linked enforcement claims and
its current executable invocation in the agent and governance guides. It
preserves the invariants and the prospective Mneme/Mnemosyne and Pylai test
guidance. The common Architecture Review and Software Development Praxes
continue to govern applicable verification. The build and operations
documents receive historical notices around the old commands, with their
original text preserved. Structural tests enter in later authorised backlog
items.

AX-05 and AX-13 retain the boundaries formerly exercised by these tests.
AX-08 supports retention of meaningful review evidence. AX-17 requires
explicit authority for the normative change. The amendment has no
Continuum element or relationship edits. `git apply --check` passed against
the current policy and documentation files. [Preparation Report][report]

<a id="dr-2"></a>
## DR-2 — Release and verification treatment

**Solution Architect disposition · ACCEPTED WITH QUALIFICATIONS.** The
accepted scope is the 1.1.26 → 1.1.27 Architecture patch under the
[Architecture Release Policy][release-policy], including the exact two-path
retained-input correction. Stage 1 applied both patches and the Solution
Architect accepted the exact Stage 1 result with its recorded qualifications.
Stage 2 applied the single expected-current increment. The release authority
now records `version: 1.1.27` and `previous_version: 1.1.26`.
[Issued disposition][approved-task] · [Stage 2 authority][stage-2-task]

The linked [software reset][software] records the candidate-specific
verification scope and the pre-existing missing retained-input failure in
canonical validation. The validator observed the same missing path as the
earlier F-01 review. The accepted locator correction supplies this prerequisite
when incorporated.

**Verified predecessor correspondence.** Architecture 1.1.26 was the current
release at Stage 1 entry and is the predecessor of the Stage 2 allocation.
The five amendment preimages at branch HEAD `32e4acc3` match the
recorded `718fc278` review checkpoint. At Stage 1 entry the branch's two
retained input locators required the exact correction accepted in 1.1.28 DR-5.
In isolated replay the
five-file retirement and the two-path correction applied without patch
deviation. No Topic/TopicMask design content was incorporated by that repair.
The corrected branch and accepted 1.1.26 Continuum correspond after accounting
for the two source-provenance filename spellings and the generated manifest
release heading. Canonical, Exchange and navigation validation passed. The
repaired candidate's relationship and authored View records match the retained
1.1.25 transport input. [Accepted 1.1.26][accepted-predecessor]
· [Exact DR-5 placement and sequence][topic-sequence] · [Reconciliation evidence][reconcile-checks]
· [Reconciliation Report][reconcile-report]

**Accepted qualifications.** Incorporate the exact [DR-5 locator correction][locator-patch]
once in this transition, preserving source identity, retained bytes and digest,
and the separate source bindings. Carry the observed Maven reactor result of
zero executed ArchUnit tests as **UNRESOLVED** for the pre-retirement gate. The
Solution Architect accepts that evidence qualification for this bounded transition.
Retain the accepted frozen Architecture 1.1.25 Exchange, reader and narrative
publications. The regenerated candidate manifest was verification evidence.
The confirmed and registered 1.1.27 result establishes the accepted
predecessor for the separate 1.1.28 review. [Review Praxis][review-praxis]
· [Predecessor reconciliation Task][reconcile-task]

**Prepared incorporation and closure actions.** The plan pins both patches,
the current delivery source and the frozen publication bytes. It specifies
the verification gates, the one expected-current release increment and the
separate exact-result confirmation before registration. [Proposed actions][approved-report]

**Stage 1 application and verification.** The approved working-tree application
changed exactly seven source files. Both patch hashes and all source preimages
matched. Every changed file matches its independently reconstructed postimage.
Canonical, Exchange, navigation and link checks passed. The Exchange is
byte-identical to the reviewed projection. All 6,563 element identity bindings,
9,427 relationship records and 1,304 authored View records are preserved. The
19 files in the frozen 1.1.25 publication trees retain their preflight hashes.
Stage 1 preserves the observed zero-test ArchUnit qualification. The index and
HEAD `32e4acc3` retain their entry state. [Exact source diff][stage-1-diff]
· [Validation and per-file hashes][stage-1-validation] · [Stage 1 Report][stage-1-report]

**Stage 2 allocation and verification.** The authorised command
`python3 -B enterprise-architecture/tooling/architecture_release.py bump --expect 1.1.26`
ran once. The resulting release and predecessor values passed the governed
release check. All seven Stage 1 postimages and their exact source diff match
the accepted evidence. Canonical, Exchange, navigation and link checks passed.
Against the Stage 1 projection, only the model-level release value changed.
The candidate-local manifest changed only its release heading. All 19 frozen
1.1.25 publication files retain their recorded hashes. The source edits and
release increment are unstaged. HEAD remains `32e4acc3` and the index retains
its entry state. [Release increment receipt][stage-2-receipt]
· [Exact metadata diff][stage-2-diff] · [Validation and inventory][stage-2-validation]
· [Stage 2 Report][stage-2-report]

**Final verification and registration.** The seven source postimages and the
release file match the exact Stage 2 result. Fresh canonical, Exchange, manifest
and link checks passed. The 1.1.27 Exchange and isolated Manifest reproduce
the Stage 2 hashes. The 6,563 element identities, 9,427 relationship records
and 1,304 authored Views retain the verified Stage 1 and Stage 2 correspondence.
The 19 frozen 1.1.25 publication files match their recorded hashes. The completed
record registers the already-allocated 1.1.27 release. HEAD and the index retain
their entry state, with Git transition authority remaining separate.
[Closure verification and exact inventory][closure-receipt]

<a id="dr-3"></a>
## DR-3 — Bounded Minutiae

**Solution Architect disposition · ACCEPTED WITH QUALIFICATIONS.** The
cancelled 001 and its evidence are preserved. Report production events retain
their observed times. The original amendment Task and the predecessor
reconciliation Task retain unresolved instruction-entry events and filename
prefixes. The disposition-recording, Stage 1 and Stage 2 Task issuance events
also remain unavailable. The final closure instruction preserves all five
unresolved events and filename prefixes as historical qualifications.
The evidence layout check reports these uncertainties with zero errors.
[Closure confirmation][closure-authority]
[Original amendment Task][task] · [Predecessor reconciliation Task][reconcile-task]
· [Disposition Task][approved-task] · [Stage 1 Task][stage-1-task] · [Stage 2 Task][stage-2-task]

```text
Minutiae-Accepted: Yes
Comment: Preserve the two reviewed historical Task issuance and filename-prefix uncertainties. Final closure preserves the later disposition-recording, Stage 1 and Stage 2 uncertainties with their recorded standing.
```

[cancelled]: ../../review/1.1.27/hcrl-1.1.27-001.pending.md
[task]: ../../evidence/1.1.27/002/before/ai-agent-tasks/unresolved-archunit-retirement-amendment.md
[report]: ../../evidence/1.1.27/002/after/ai-agent-reports/20261124T045809Z-archunit-retirement-amendment.md
[patch]: ../../evidence/1.1.27/002/after/proposed-archunit-retirement.patch
[software]: ../../review/software-0.1.0/hcrl-software-0.1.0-009.pending.md
[release-policy]: ../../../governance/architecture-release-policy.md
[accepted-predecessor]: ../1.1.26/hcrl-1.1.26-001.complete.md
[topic-sequence]: ../../review/1.1.28/hcrl-1.1.28-001.pending.md#dr-10
[review-praxis]: ../../../governance/architecture-review-praxis.md#6-confirm-and-complete-the-transition
[reconcile-task]: ../../evidence/1.1.27/002/before/ai-agent-tasks/unresolved-architecture-predecessor-reconciliation.md
[reconcile-checks]: ../../evidence/1.1.27/002/after/predecessor-reconciliation/validation-results.json
[reconcile-report]: ../../evidence/1.1.27/002/after/ai-agent-reports/20261203T234430Z-architecture-predecessor-reconciliation.md
[approved-task]: ../../evidence/1.1.27/002/before/ai-agent-tasks/unresolved-record-approved-dispositions-and-prepare-incorporation.md
[approved-preimage]: ../../evidence/1.1.27/002/before/disposition-recording/hcrl.before-approved-dispositions.md.gz
[approved-report]: ../../evidence/1.1.27/002/after/ai-agent-reports/20261203T235220Z-record-approved-dispositions-and-prepare-incorporation.md
[locator-patch]: ../../evidence/1.1.28/001/after/01-retained-topic-input-locator.patch
[stage-1-task]: ../../evidence/1.1.27/002/before/ai-agent-tasks/unresolved-apply-approved-stage-1.md
[stage-1-preimage]: ../../evidence/1.1.27/002/before/stage-1/hcrl.before-application.md.gz
[stage-1-report]: ../../evidence/1.1.27/002/after/ai-agent-reports/20261203T235923Z-apply-approved-stage-1.md
[stage-1-diff]: ../../evidence/1.1.27/002/after/stage-1/working-tree-source.diff
[stage-1-validation]: ../../evidence/1.1.27/002/after/stage-1/validation-results.json
[stage-2-task]: ../../evidence/1.1.27/002/before/ai-agent-tasks/unresolved-apply-approved-stage-2-release-increment.md
[stage-2-preimage]: ../../evidence/1.1.27/002/before/stage-2/hcrl.before-release-increment.md.gz
[stage-2-report]: ../../evidence/1.1.27/002/after/ai-agent-reports/20261204T000957Z-apply-approved-stage-2-release-increment.md
[stage-2-receipt]: ../../evidence/1.1.27/002/after/stage-2/release-increment.json
[stage-2-diff]: ../../evidence/1.1.27/002/after/stage-2/release-metadata.diff
[stage-2-validation]: ../../evidence/1.1.27/002/after/stage-2/validation-results.json
[closure-authority]: ../../evidence/1.1.27/002/before/final-closure/solution-architect-confirmation.md
[closure-receipt]: ../../evidence/1.1.27/002/after/final-closure/closure-receipt.json
[closure-pending]: ../../review/1.1.27/hcrl-1.1.27-002.pending.md
