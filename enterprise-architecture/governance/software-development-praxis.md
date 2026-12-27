<!-- Copyright (c) 2026 Mark Hunter. SPDX-License-Identifier: GPL-3.0-or-later -->

# Harmonia Software Development Praxis

## 1. Authority and purpose

This Praxis specialises the common [Architecture Governance](architecture-governance.md),
[Review Praxis](architecture-review-praxis.md) and
[Change Provenance](architecture-change-provenance.md)
for software development. Every software change still receives proportionate
Architecture Review. HCRL remains the single semantic review/decision record;
Backlog Items specify work; pull requests, CI and release tags supply coordination
and evidence. Their roles do not confer equivalent architectural authority.
Mark Hunter, Solution Architect, retains final acceptance authority. An
implementation agent cannot accept its own work or declare architectural closure.

The [Architectural Axioms](architectural-axioms.md), accepted
contracts, repository guardrails and [Implementation Guide](../implementation/Harmonia-Implementation-Guide-Philosophy.md)
remain binding. Applicable implementation-sequencing constraints remain in force.
This Praxis creates no runtime component, architectural element or parallel board.

## 2. Baselines and release identities

The assignment, engineering, evidence, correction, acceptance and closure
rules in this Praxis apply to both [implementation streams](architecture-governance.md#software-development-specialisation).
Use the applicable stream throughout. Interpret general references to software
development and software releases accordingly. Rules expressly scoped to
Harmonia Software, including its pre-1.0.0 coherence policy, retain that scope.

| Stream | Candidate and acceptance scope | Immutable release tag |
| --- | --- | --- |
| Harmonia Software | Entire integrated Harmonia solution | `software/vX.Y.Z` |
| Paradeigma | Complete declared simulation and verification delivery with its packaging and identified dependencies | `paradeigma-X.Y.Z` |

Preserve historical release identities and tags unchanged across both streams.
Apply the same compatibility classifications independently within each stream.
Establish each predecessor from that stream’s completed HCRL and source.
A first release requires explicit treatment of the absence of a predecessor.
The scope of acceptance does not narrow the required verification scope.
Paradeigma remains a simulation leaf under Invariant 1. No production
dependency on Paradeigma, simulation flag or test behaviour is permitted.
Paradeigma may depend on an unaccepted Harmonia Software engineering
candidate subject to the identification and preservation rules below.

An **Architecture release** identifies accepted architectural/governance authority,
under `architecture-release.json` and the amended common release policy. A
**software release** identifies an accepted implementation baseline, its exact
source state, tested scope and architectural conformance, including qualifications.
Neither identity implies complete implementation of the other.

Harmonia Software retains a solution-wide, repository-wide `X.Y.Z` identity. Components may retain their Maven artefact versions or
build identities; these do not establish independently accepted Harmonia software
baselines. Patch denotes compatible corrections; minor denotes compatible added
functionality; major denotes incompatible supported contracts. The assignment
proposes the target; Solution Architect acceptance confirms it. These software
rules do not change the separate authority required for Architecture major/minor
increments. Optional `rc.N` labels identify candidates, never accepted baselines.
HCRL iteration numbers identify review iterations, not software versions or builds.

Ordinary implementation that conforms to unchanged architectural authority
increments only the software release on acceptance. Accepted architectural or
normative governance changes receive the existing Architecture patch allocation.
A change set affecting both identifies each applicable transition and its dependencies.
Each identity is allocated once, with no increment for corrective iterations,
rejected candidates, provenance maintenance or HCRL completion. Adoption of this
governance proposal is an Architecture change, not a software release.

The completed HCRL for the stream is the semantic acceptance authority. Its
immutable release tag locates the accepted implementation commit. The HCRL
records that tag, commit, Architecture release/source locator, artefacts where
applicable and qualifications. No second software JSON release register is needed.
Record Maven/package versions explicitly. Publishable binaries require immutable,
unambiguous versions; prepare any release-version edits before final candidate
testing and review. A mutable `SNAPSHOT` label alone never identifies accepted bytes.

Establish the actual accepted software predecessor from its completed HCRL and
source locator. Branch names, passing tests, Maven versions and existing commits
do not establish acceptance. If none exists, the Solution Architect must explicitly
establish the first baseline or accept a first release with no asserted predecessor.
There is no retrospective acceptance of current source through adoption of this Praxis.

### Software preservation boundary

Formal release in either implementation stream establishes mandatory historical preservation
of the software implementation and the engineering evidence needed to substantiate
that release. Apply this rule at every software version. Establish formal release
through the existing §8 closure checks, including the completed software HCRL,
the accepted implementation commit and verified immutable release tag.
A candidate submission, iteration advance, incremental acceptance or acceptance
awaiting closure does not establish that boundary.

**Dependencies of a release.** Each relying release SHALL preserve the exact
direct and transitive dependency material needed to substantiate its claims.
Identify the source revision and tree or exact base and retained changes,
build inputs, artefacts, effective configuration and originating evidence
linking the dependency to the candidate and verification actually performed.
Verify preservation, integrity and retrievability before closure. A digest
or mutable label alone cannot recover missing material. Missing required
substantiation blocks closure.

Preserve material for as long as any applicable verification, review, recovery,
historical reproducibility or release-substantiation obligation continues.
Retirement, replacement or supersession of one relying release or completion
of one activity leaves every other release's or activity's obligations intact.
This also applies when the dependency itself is superseded, rejected or
abandoned. Shared material and stable references suffice where exact
correspondence, integrity and continued retrievability are established.
Multiple claims alone require no physical duplication.

**Dependency assessment.** For each applicable dependency distinguish three
findings in verification and acceptance evidence.

* **Acceptance standing** records whether the dependency meets its own release
  obligations, as determined by the responsible stream alone.
* **Preservation standing** identifies which continuing claims or activities
  require the material to remain retrievable.
* **Suitability** records whether the dependency supports the intended use
  under the relying release's own acceptance criteria.

Before acceptance, assess known deficiencies against each affected criterion
and record the impact, supporting evidence and limits. A Paradeigma release
may rely on an unaccepted Harmonia Software candidate with demonstrated
deficiencies only where it can still meet its own obligations. Independent
acceptance cannot bypass security, architectural conformance, evidence
integrity or verification requirements. A finding that the dependency is
suitable leaves its own acceptance standing unchanged.

Never substitute different material retrospectively, including after later
acceptance of a dependency. For replacement during engineering, assess the
impact, repeat applicable verification and preserve earlier results against
their original inputs. Establish continuing applicability before reusing them.

Before release, engineering artefacts may change within the authorised assignment.
Make the exact current candidate and its evidence available for independent
verification, adjudication, correction, recovery and closure while needed.
Never silently substitute changed material for what was reviewed. Identify the
replacement, reassess affected conclusions, repeat required verification and
obtain renewed confirmation where the approved result changes. Keep unresolved
effects visible. When an engineering artefact serves no remaining active purpose
and no release claim relies on it, there is no mandatory historical archive of
superseded source, patches, intermediate builds, test results or supporting files.
This applies equally to rejected and abandoned work. A candidate that changes
while review or closure is pending loses any reliance on invalidated approvals
or results. Re-establish the exact basis before proceeding.

For software Test Plans, execution records and candidate submissions, a duty
to capture, report or supply evidence for each run applies when the work is
performed. Apply this section to how long that material must remain available.
Keep every applicable test obligation, independent witness and reporting duty.
Where another binding obligation requires preservation, identify its authority
and obtain disposition of any conflict before acting.

Preserve formal Tasks, Reports, decision history, applicable requirements,
acceptance criteria, test identities and outstanding obligations under their
own contracts. These records describe the work and material findings without
requiring a reconstructable copy of each superseded implementation or run.
This rule does not change Architecture preservation, permit deletion of required
records, authorise repository operations or relax independent verification,
Solution Architect authority or release gates.

### Pre-1.0.0 implementation coherence

Before Harmonia Software `1.0.0`, the solution evolves as one implementation
of the accepted architecture. When an accepted architectural or software
contract changes, refactor the affected implementation to conform to the new
contract. Superseded APIs, implementations and intermediate designs carry no
backward-compatibility obligation in this period. Affected consumers must
operate correctly against the accepted current contract.

Use dependency analysis to establish the actual scope. Include the changed
component, direct and indirect consumers, interfaces and adapters, persistence
and interchange representations, configuration, integrations, tests and
fixtures, documentation, and build dependencies where affected. A change is
complete only when these dependencies have been reconciled and applicable
regression and integration verification succeeds.

Apply the existing release classification and acceptance rules. At and after
Harmonia Software `1.0.0`, any compatibility requirements follow the applicable
release and interface contracts.

#### Pre-0.1.0 engineering evolution

Before Harmonia Software 0.1.0, apply Architecture Governance’s pre-0.1.0 engineering evolution rule. Refactoring may include complete replacement. Dependency analysis and §6 reporting establish that affected current consumers conform to the accepted contract. Superseded tests and fixtures may be regenerated against current requirements while preserving required evidence and traceability.

## Engineering artefact locations

| Artefact | Maintained location and role |
| --- | --- |
| Backlog Item | [backlog/](../backlog/) is the authoritative source for work specifications and acceptance criteria. |
| Implementation specification or guidance | [implementation/](../implementation/) holds maintained implementation specifications and guidance with their recorded standing. Executable implementation stays in its owning modules. |
| Test Plan | [testing/plans/](../testing/plans/) holds reusable, versioned verification specifications. The [System Test Plan](../testing/plans/system-test-plan.md) references applicable subsystem plans. Each test retains the classification of its executable scope. Apply the [Test Identification Convention](test-identification.md) to maintained case and vector identifiers. |
| Executable test | The owning module or applicable solution-level harness holds the implementation of the test. |
| Test Report and execution evidence | Record candidate-specific coverage, environment, executable references and outcomes in the applicable HCRL evidence iteration under the [Provenance contract](architecture-change-provenance.md). Apply the [software preservation boundary](#software-preservation-boundary) to their retention. Cite the exact Test Plan revision where applicable. |
| Acceptance and dispositions | The applicable HCRL records the Solution Architect's dispositions and exact accepted result. |
| Published documentation | [`docs/`](../../docs/) is the intended publication destination. Existing immutable publications and historical and qualified sources retain their current standing and locations. |

## 3. Backlog Items, assignments and traceability

`enterprise-architecture/backlog/` SHALL be the single authoritative location for Harmonia Backlog
Items authored by humans or agents. Backlog Items are work-management artefacts;
they are not Continuum elements and neither replace nor duplicate Motivation
elements. They may reference Requirements, Constraints, Goals, Outcomes, Journeys,
Use Cases, Capabilities, Features or other elements; propose changes or new elements;
define bounded realisation of accepted requirements; or capture justified engineering
corrections, refactoring, remediation and testing. Resulting architectural change
remains subject to established governance, ADD and HCRL controls. A Backlog Item
itself neither authorises implementation nor authorises or enacts architecture.

Before Harmonia Software `1.0.0`, a Backlog Item changing an existing
contract SHALL identify the affected consumers and other dependencies
through dependency analysis, and include their necessary refactoring and
verification within the authorised implementation scope. Express the required
behaviour and applicable regression and integration checks in the item's
acceptance criteria. If analysis discovers a material scope change during
implementation, apply the existing escalation rules in §5.

Every Backlog Item SHALL contain, at minimum:

- **Overview**, with **High-Level Synopsis of Effort**, **High-Level Synopsis of
  Activities**, **High-Level Synopsis of Outcome** and **High-Level Synopsis of
  Acceptance Criteria** as subsections.
- **Context**, including scope, constraints, exclusions and relevant starting facts.
- **Associated Requirements**, identifying applicable architectural references and
  their actual standing; justify engineering work with no applicable requirement
  rather than inventing one. Identify proposed or missing architecture explicitly.
- **Expected / Associated Activity**.
- **Expected Outcomes**.
- **Acceptance Criteria**, with observable results and how they will be verified.

Each item's title SHALL identify the item, with explicit **Backlog Item ID** and
**Backlog Item Revision** header metadata. Retain established identifiers; no new
allocation scheme or revision format is introduced. Task Details, Implementation
Reports and HCRLs reference both values and the corresponding source/revision
locator. The item revision identifies its work specification, independently of
Architecture/software releases and HCRL iteration numbers.

The Overview summarises the detailed sections; it is not a second specification.
Use the [repository Backlog Item template](../backlog/backlog-item-template.md), stable
item identifiers and exact source/version references. The existing Task 9 sample is
historical work material, not the desired structure/content for future items.
No historical item is rewritten or retrospectively declared compliant by this Praxis.

The Backlog Item specifies the objective, intended outcome, requirements, scope,
constraints and acceptance criteria. The formal AI-agent Task Detail SHALL reference
the applicable item(s) and reviewed revision/source instead of duplicating their
complete specifications. It records the specific authorised assignment, agent,
baseline/authority, execution instructions, exclusions and additional evidence or
verification directions. Preserve actual issued wording under the common provenance
contract; do not discard instructions to create an artificially shorter record.
Specification, delegated execution and implementation acceptance remain distinct.

Maintain **Architecture Continuum ↔ Backlog Item → AI-Agent Task → Implementation/Report
→ HCRL → Accepted Software Release** correspondence. Use appropriate many-to-many
links, not mandatory one-to-one mappings. The Continuum/Backlog correspondence
represents information and proposals; it does not confer equal authority. Existing
element references, item IDs, source locators, Task/Report links and HCRL/release
references suffice. Record reverse correspondence in the Backlog/HCRL where useful;
traceability alone does not require adding backlinks to each Continuum element.
Changing a Backlog Item must not silently change the criteria of an already reviewed
assignment or candidate; preserve the referenced revision and material changes.

## 4. Milestones and acceptance boundaries

| Milestone | Required result and boundary |
| --- | --- |
| Accepted baseline | Establish accepted software predecessor and relevant accepted Architecture release, exact sources, qualifications and existing work. |
| Bounded assignment | Reference the originating Backlog Item(s) and their revision; retain issued execution authority, baseline, exclusions, additional verification and permitted repository/release actions. This authorises engineering work, not acceptance. An item's existence supplies no implementation authority. |
| Implementation and testing | Agent performs ordinary design, code, tests, documentation and evidence work autonomously within the assignment. Internal failures/corrections are normal development. |
| Candidate submitted | Make available for review the complete candidate for the target scope defined in §2, originating Backlog Item references, Report, required solution-wide verification/conformance evidence and pending HCRL requesting implementation acceptance. All submissions retain the solution-wide verification duties of §6. A PR is optional transport where repository interaction is authorised, not another acceptance gate. |
| Review and correction | Solution Architect records acceptance, qualifications, changes requested or rejection against the exact candidate. Corrections within delegated scope proceed under the assignment and attributable review directions; resubmit changed candidate and affected verification. |
| Accepted release closure | After exact-result confirmation, complete the software HCRL, perform authorised Git/release operations, verify correspondence and establish the next software baseline. Keep release closure explicitly pending until §8 is satisfied. |

An assignment should identify the software predecessor/target and Architecture
baseline, reference its Backlog Item(s), and state execution-specific constraints,
required checks/evidence and commit/branch/merge/tag/push/publication/deployment
authority where relevant. Work outcomes, scope and criteria remain in the referenced
items; do not duplicate their complete specifications. Repository defaults need
not be restated.
Clarify missing authority only when the affected action requires it. Preparation
may continue without permission to merge, publish or deploy.

## 5. Autonomous implementation and escalation

Within the authorised scope, the agent SHALL make ordinary implementation choices,
decompose cohesive classes, organise packages consistently with accepted ownership,
write and correct tests, handle realistic failures, update documentation, diagnose
build problems and produce evidence without repeated engineering approval.
The Implementation Guide's defensive programming, 95/5 philosophy, object design,
educational documentation and exception rules remain applicable. Its 500-line Java
exception requires the specified Solution Architect disposition; this Praxis
does not convert explicit existing exceptions into routine delegated choices.

An engineering choice implements established contracts within delegated scope.
Changing authority, responsibility, public semantics, invariants, security,
durability, deployment boundaries or an accepted design decision may require
architectural adjudication. An apparent architecture/code conflict, material scope
change or missing architectural authority SHALL be raised in the applicable HCRL
DR under AX-17 before dependent implementation. Record proposed resolution and
evidence; do not derive authority from existing code. Continue independent
authorised work where it cannot prejudge the decision.

Required architecture changes use an Architecture-target HCRL under the common
Praxis, cross-linked from the software HCRL. Each records its own transition once;
do not copy decisions or treat software acceptance as architecture adoption.
The software candidate identifies the resulting accepted architecture before its
dependent release closure. Narrow pre-existing exceptions require exact attribution;
an Architecture-release qualification is not automatically a software-test waiver.

## 6. Solution-wide candidate submission and evidence

Every implementation PR/HCRL SHALL identify the full candidate under §2.
For Paradeigma include the production dependency inventory and demonstrate
production isolation. Preserve the existing System Test Plan gates, including
the wider integrated Paradeigma gate. Independent harness verification supplies
no production acceptance or substitute for required System evidence.
Before submitting a candidate for acceptance review the implementation agent SHALL
perform applicable component/unit testing, solution-wide regression testing,
solution-wide integration testing, and relevant architectural and
implementation-conformance validation against the exact candidate.

Record actual commands, scope, source state, environment, outcomes and material
failures, including unavailable environments, unexecuted tests and unresolved
dependencies. A module passing its tests is insufficient solution-wide readiness;
neither an architecture suite nor a Maven phase name alone proves regression or
integration coverage. Identify the actual solution scope exercised. Where required
testing cannot complete, disclose the exception and request an explicit Solution
Architect disposition in the candidate HCRL before treating the prerequisite as
satisfied. Submission of an exception for adjudication is not a readiness claim;
pending disposition and failed/unexecuted/uncertain results remain visible.

**Deficiency attribution and acceptance impact.** In solution-wide verification
record separately what caused each deficiency and which acceptance obligations
it affects. Identify the exact candidate and dependency baseline. Cite
attributable observations and comparisons establishing whether the candidate
introduced the deficiency or it already existed in that baseline. Preserve
uncertain attribution where evidence is insufficient. For either origin,
identify affected criteria and any obligation the deficiency prevents the
candidate from satisfying. Apply the dependency suitability assessment in §2.

For Paradeigma distinguish observed production behaviour, production
conformance and apparatus correctness. A pre-existing production deficiency
alone establishes no apparatus defect. Its origin waives no verification,
security, architectural conformance, evidence integrity or acceptance duty.
Require explicit Solution Architect disposition for any deficiency affecting
mandatory verification or acceptance and for incomplete, failed or unresolved
mandatory checks. Preserve the evidence, impact and decision in the submission
and applicable HCRL.

For a pre-1.0.0 Harmonia Software contract change, the candidate SHALL demonstrate conformance
across the affected dependencies identified by the Backlog Item and assignment.
Use the existing Implementation Report and HCRL to record reconciled consumers
and the applicable regression and integration results for the exact candidate.
Recompilation alone does not establish behavioural coherence.

Use the common `design/` structure with the full target key from Architecture Governance:

```text
enterprise-architecture/design/
  review/<target-key>/hcrl-<target-key>-001.pending.md
  register/<target-key>/hcrl-<target-key>-NNN.complete.md
  evidence/<target-key>/001/
    before/ai-agent-tasks/<issued-UTC>-<assignment>.md
    after/ai-agent-reports/<produced-UTC>-<report>.md
```

This extends existing HCRL/evidence target naming, not governance semantics.
Architecture paths retain their existing numeric keys. The HCRL iteration remains
the provenance boundary. Retain the operative Task and substantive follow-ups,
corresponding Reports and purpose-selected evidence using the common provenance
contract, irrespective of architectural materiality. Do not issue a Task for
every command, test, review comment or mechanical evidence update. Retain material
correction instructions and resulting activity correspondence within that model.
Later iterations reference applicable earlier evidence at its original location.
Distinguish results still relied upon from superseded observations. Record
material discrepancies and their treatment even when underlying working files
cease to be needed. Apply §2 to the duration of software evidence custody.

A submission SHALL establish, without copying the Backlog specifications:

- Exact accepted predecessor in the applicable stream, or the explicit Solution Architect first-release disposition where there is none, and exact candidate source.
  Supply the commit/tree and bounded diff,
  or a patch plus exact base and necessary new files while uncommitted.
  Identify which candidate each review concerned and what a correction changed.
  Keep the exact inputs available for as long as the review or a continuing
  claim depends on them. A hash cannot replace required source bytes.
- Required tests actually executed: command, source state, relevant environment,
  scenario/suite scope, outcomes and material failure diagnostics. Bind each
  run to its complete source and effective configuration inventory. Preserve
  results and supporting detail as required for active use and release proof
  under §2. This includes independent verification and material adverse findings.
  Apply bounded execution and distinguish PASS, FAIL, TIMEOUT, STALLED and UNRESOLVED;
  identify unperformed checks and reasons separately. Passing unit tests do not
  imply integration, operational or deployment verification.
- Implementation conformance: a concise contract → implementation → evidence
  mapping covering functional correctness, defensive/unhappy paths, educational
  documentation and object/package quality, architectural invariants, known
  limitations and accepted exceptions. Include security, concurrency, retry,
  partial failure and recovery where relevant. Identify originating Backlog Item(s)
  in both the Implementation Report and HCRL, and map applicable acceptance criteria
  to implementation/results, architectural conformance and solution-wide
  regression/integration evidence. Compilation/coverage alone is insufficient.
- A pending HCRL with one opening DR table, independently adjudicable material
  matters, actual candidate conclusions and a bounded Minutiae group. Record the
  implementation-acceptance request and exact acceptance scope explicitly even
  when Architecture Review finds no material architectural effect.

Use the common timestamp/prefix requirements and unresolved-event treatment.
One substantive activity may have adequate many-to-many Task/Report correspondence;
PR descriptions, CI logs and HCRL shall link formal evidence rather than duplicate it.
Keep evidence free of PHI and respect existing security/logging boundaries.

## 7. Review outcomes and corrective iterations

| Outcome | Treatment |
| --- | --- |
| Accepted | Attributable Solution Architect confirmation binds the exact source candidate, incorporated result, conformance evidence and release scope. Proceed only to authorised closure actions. |
| Qualified acceptance | Record each limitation/failed or unperformed check, accepted risk, affected usage/release restrictions, remediation responsibility and trigger or due point. Distinguish a condition required before closure from an explicitly permitted post-release obligation. Unmet preconditions prevent closure; agents cannot waive mandatory gates. |
| Changes requested | Preserve the disposition and identify the reviewed candidate. Apply §2 to superseded engineering material. Correct within the same development increment and proposed software release where authorised. Retest affected behaviour and required component, solution-wide regression/integration and conformance checks; identify superseded results and re-establish integrated readiness for resubmission. No fresh approval is needed for ordinary in-scope corrections. |
| Rejected candidate | Record the rejection, reason, candidate identity and material conclusions. Apply §2 to the engineering material. It establishes no accepted baseline, consumes no software or Architecture release and does not erase the previous baseline. Resume remediation only within continuing assignment/review authority; rejection alone does not authorise expanded scope. |
| Abandoned increment | Record the attributable cancellation/disposition and actual remaining Git state in the pending HCRL. Mark review closed without acceptance; retain it in `review/`, not the completed register. Allocate no release. Preserve required governance records and unresolved obligations. Apply §2 to engineering material and isolate or revert only the authorised work. |
| Rollback | Before acceptance, reversible local corrections within the assignment are engineering work. After acceptance, source reversion is a new bounded software transition with its own HCRL/release; preserve prior tags and completed HCRLs. An operational redeployment of a previously accepted artefact follows explicit existing rollback authority and records the actual deployed version, rather than inventing a new source release. |

Uncertain rollback, migration or distributed effects remain UNRESOLVED under
AX-15 until established by authoritative observation. Never assume that reverting
Git undoes durable state or that a timeout proves failure. Deployment and database
operations require their actual authority; source acceptance alone supplies none.

Preserve attributable decisions and candidate changes in the same HCRL history.
`HCRL Updated` processes and advances exactly one reviewed iteration under common
controls, using paths qualified by the full target key. It neither accepts nor allocates a release.
Ordinary development/test retries do not each create a review iteration. A
successor carries forward decisions, unresolved matters, obligations and links.
Identify and resubmit changes to inputs under active review. Preserve the
recorded disposition separately from agent status. Reassessment is required when the baseline or candidate changes
in a way that invalidates reviewed evidence or acceptance.

## 8. Closure, Git verification and next baseline

`HCRL Finalised` dispatches by the explicitly established target kind. For either implementation stream,
it initiates exact-result confirmation/closure under Review Praxis §6; it supplies
no missing acceptance, test waiver, architecture adoption or Git/deployment authority.
Implementation-only closure neither increments Architecture nor publishes the Continuum.
Dispatch only for a recognised target kind and supported operation. Fail closed
on unknown, ambiguous or unsupported combinations before mutation.

Apply Review Praxis §6 to every release. Verify preservation and retrievability
under §2 and independently verify correspondence among the accepted candidate,
implementation commit, immutable tag, retained evidence and completed HCRL.
Include applicable publication and other required operations. If authority,
execution or independent verification remains outstanding or unsuccessful,
retain the attributable acceptance and qualifications, record each outstanding
operation and its outcome, and report release closure pending. Completion of
adjudication alone cannot establish a completed release.

Recheck predecessor, candidate and concurrent baseline drift. Verify mandatory
checks have succeeded or received an applicable explicit disposition. Identify
accepted implementation source separately from the commit containing closure
records; no record must contain its own final commit hash. Verify the authorised
merge's implementation tree against the accepted candidate; code changes require
affected revalidation and renewed exact-candidate confirmation. Mechanical HCRL
completion/evidence updates remain provenance maintenance.

Before closure, verify that the final implementation and every item needed to
substantiate the release are retrievable. Preserve them against the resulting
implementation release through its completed HCRL and originating evidence links.
Include the exact accepted source and build correspondence, applicable artefact
identities, Architecture baseline, Backlog and Test Plan revisions, criteria and
conformance mapping, complete source and effective configuration attribution,
commands, environment, independently verified outcomes, discrepancies, exceptions,
Solution Architect dispositions and continuing obligations. Retain earlier
observations used for a release claim with evidence of applicability to the
final source. Otherwise reverify or obtain an explicit permitted disposition.
Missing substantiation blocks closure. Retain required originals once and use
stable references. No full development archive is required.

Register only the confirmed accepted result for the scope in §2, preserving originating
Backlog Item links, conditions and original history. Perform only authorised
commit/merge/tag/push/artefact publication actions.
An existing identical tag/artefact can be verified; differing immutable content
must fail closed. Record the actual branch, implementation commit, release tag,
closure-record source locator, clean/dirty state and remote/published correspondence
when performed. If repository authority is absent or an operation fails, report
accepted-but-closure-pending with the precise remaining obligation; do not claim a
terminal baseline or overwrite acceptance history. Retry from verified reached state.

The next assignment starts from the release whose required closure correspondence
has been verified, carrying all continuing qualifications and remediation obligations.
Acceptance, Git release, artefact publication and deployment remain distinct facts.
