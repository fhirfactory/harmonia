<!-- Copyright (c) 2026 Mark Hunter. SPDX-License-Identifier: GPL-3.0-or-later -->

# BL-0017 · Paradeigma release governance and provenance · 000.001

Proposal for [paradeigma-0.1.0/001](../design/review/paradeigma-0.1.0/hcrl-paradeigma-0.1.0-001.pending.md). The Solution Architect approved the identifiers, established the branch and granted a [bounded planning exception](../design/evidence/paradeigma-0.1.0/001/before/ai-agent-tasks/unresolved-bl-0017-establishment.md) under AGENTS.md §1.5. It covers planning Task/Report provenance and this pending HCRL only, with manual verification where tooling lacks support. Normal evidence requirements continue. The BL-0016 dispensation does not transfer.

## Entry state

Observed once before planning edits through local read-only checks. No subsequent Git operations or remote refresh.

| Evidence | Observed value |
| --- | --- |
| Current branch | `feature/BL-0017-Paradeigma-0.1.0` |
| Source branch | `feature/BL-0016-Mechane-Foundation` |
| Branch creation reflog, HEAD, source tip and merge base | `e051a959b2cec15e8d470f485c35edee762e8315` |
| Inherited root tree | `8a2c393a0a6850a36e03d79325c1260ef6f6df13` |
| Local history | HEAD reflog records checkout from BL-0016 to BL-0017 at that commit. Subject “Increment 3 - Snapshot (Corrective Increment 6)”. Preceding log entry 7b84987e covers Corrective 5. The subject supplies no acceptance or authority for Original Increment 3. |
| Entry status | Short branch status contained only the BL-0017 header tracking origin/feature/BL-0017-Paradeigma-0.1.0. No staged, unstaged or reported untracked changes. Remote state not independently verified. |
| SHA-256 of entry git ls-files -s output | `1122ba88bde67b8d52a98bcea9a8d275a222cb6129b2027b64c4fa1c0e2ab2f7` |
| Architecture | [1.1.50](../../architecture-release.json), [accepted decision](../design/register/1.1.50/hcrl-1.1.50-001.complete.md) |
| Engineering dependency | [Corrective 06 qualified](../../docs/scratchpad/Mechane-Mesh-Corrective-06-engineering-notes.md), Original 1 historically qualified, Original 2 on hold. No consolidated acceptance. |

Pin the entire source above, including Calliope, Mechane Foundation, Moirai, Mesh Node, Bridge, native Python sources and requirements, root build and Paradeigma POMs. The Java build uses 21 and development label 0.1.0-SNAPSHOT. The Python requirements pin cbor2 5.6.5 and websockets 10.4. The exact inherited snapshot is the required planning baseline. It cannot supply all live capabilities in the [dependency review](bl-0017-design.v000.001.md#production-dependency-review). No later compatible commit is established. Require explicit approval of any replacement, record the delta and reverify affected results. No production release or accepted Paradeigma predecessor can be inferred from this source.

## Branch establishment procedure

For an authorised establishment, identify the exact Solution Architect-selected source commit and tree, reconcile local changes and index, establish a new branch only with explicit authority, then compare creation history, destination HEAD, source tip, common ancestor, tree and working state. Stop on divergence, preserve the index and obtain disposition. The branch already exists. The observations above complete the requested verification, with no need to repeat creation. Future integration, branch, commit, push, merge and tag actions require separate authority. Do not carry branch-specific exceptions forward.

## Proposed normative changes

The current [Architecture Governance](../governance/architecture-governance.md), [Review Praxis](../governance/architecture-review-praxis.md), [Provenance](../governance/architecture-change-provenance.md), [Release Policy](../governance/architecture-release-policy.md) and [Software Development Praxis](../governance/software-development-praxis.md) recognise numeric Architecture and repository-wide software targets. An independently accepted component cannot be created by changing a Maven label. The following proposals require a separate Architecture-target review and attributable approval before normative application. Apply one governed Architecture patch for an accepted normative change set against the then-current predecessor. No patch is reserved here.

| Surface | Proposal for adjudication |
| --- | --- |
| Governance, Release Policy and Software Development Praxis §§2, 4, 6–8 | Introduce independent test-support target paradeigma-X.Y.Z. Preserve software-X.Y.Z for the integrated production solution and numeric Architecture releases. Adopt the same compatibility classifications within Paradeigma. Establish the first Paradeigma release with no asserted predecessor. Scope 0.1.0 to the complete Mesh test bed and its packaging, leaving clinical modules unchanged. |
| Verification and independence | Keep normal component, repository-wide regression, applicable integration, architecture, Implementation Guide and isolation checks for exact submissions. Bind production dependencies by immutable source and build identities. Testing them does not accept them. Preserve existing [System Test Plan](../testing/plans/system-test-plan.md) obligations, including the wider integrated Paradeigma gate. Add a reference to the [proposed subsystem plan](../testing/plans/paradeigma-mesh-test-plan.v000.001.md) on approval. |
| Review, provenance, template and instructions | Extend target enumeration in the common contracts, [template](../governance/templates/hcrl-template.pending.md), root and documentation agent rules, lifecycle dispatch and tooling guidance. Preserve DR history, iteration progression, event times, evidence, corrections and release preservation. No Architecture projection for Paradeigma. |
| Evidence machinery | [review_target_kind](../tooling/architecture_review_evidence.py) currently recognises only numeric and software-prefixed keys. Add a distinct exact lowercase paradeigma prefix with the existing strict numeric grammar. Reuse iteration and path checks, Task/Report emission, event and link checks. Keep ArchiMate preparation Architecture-only. Update help, README, relevant automation and [tests](../tooling/tests/test_architecture_review_evidence.py). |
| Tool acceptance | Verify all three target kinds at identical version numbers, independent review and register discovery, round-trip records, links, UTC and unresolved events, missing sides, invalid iteration, leading zero, path traversal, extra suffix, wrong case and contradictory keys. Prove no changes to existing record locations, release files or publication behaviour. |

## Proposed release lifecycle

1. Maintain [BL-0017 000.001](../backlog/BacklogItem-0017-Paradeigma-Mesh-Network-Test-Bed.v000.001.md) and its plan revisions. Before implementation establish the applicable authority, exact dependency baseline, permitted operations and evidence obligations. Preserve the actual assignment wording and subsequent decisions.
2. Use `design/review/paradeigma-0.1.0/hcrl-paradeigma-0.1.0-NNN.pending.md` and `design/evidence/paradeigma-0.1.0/NNN/{before/ai-agent-tasks,after/ai-agent-reports}` relative to enterprise-architecture. Keep execution records and test reports in the originating iteration. A development increment, run or retry does not allocate an HCRL iteration. Advance only under the applicable reviewed lifecycle command once supported.
3. For each review identify exact source, build and image identities, dependency versions, effective configuration, seeds, commands, environment, tested boundary, cases and vectors, adverse outcomes and independent review. Preserve qualifications with owner, scope and trigger. Reverify changes. No silent test waivers, automatic progression or agent acceptance.
4. At release review distinguish accepted, qualified, changes requested, rejected and abandoned outcomes under the Software Praxis. Require exact Solution Architect confirmation, resolved prerequisites or their explicit permitted treatment, retrievable evidence and immutable artefact versions. Keep mandatory preconditions separate from approved post-release work.
5. Only after appropriate approval and separate Git authority verify the immutable tag `paradeigma-0.1.0` against the accepted implementation commit and tree. Never move an incompatible existing tag. Preserve the completed HCRL under `design/register/paradeigma-0.1.0/`, its source-to-tag mapping, separate closure-record locator and corresponding release evidence. Report incomplete closure accurately. Keep accepted bytes and substantiating evidence historically available. Neither production software tags nor Architecture publication follow automatically.
6. Later sustained operations need distinct authorisation, run identity and evidence attribution. They inform BL-0016 only. Neither approval nor release of this harness establishes Mechane resilience.

## Manual verification for this planning exception

Inspect target and iteration grammar and exact paths, single opening table, consecutive linked DRs and bounded Minutiae. Check Task wording, exception and source correspondence, Report event and UTC prefix, local links, artefact identities, backlog headings, AC mapping, case uniqueness and vector coverage. Record unresolved event provenance and all missing gates in the pending review. No software-key alias, automatic preparation, fabricated timestamp or permission to continue manual processing after this planning boundary.
