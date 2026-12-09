Report-Produced-At: 2026-12-06T23:42:19.422Z

Event source: Codex session 01a24d7e-6b17-7b02-ba67-f4b71121f499, system-stamped custom tool output emitting the completed Report, call call_xfR1fn0u0HwcnyDQhTAnjefa, rollout line 889.

<!-- Copyright (c) 2026 Mark Hunter. SPDX-License-Identifier: GPL-3.0-or-later -->

# Formal Architecture Change Review — 1.1.30/001

- **Review authority** · [Solution Architect's formal review Task][task]. The [pending HCRL][hcrl] records findings and proposed dispositions.
- **Accepted baseline** · Architecture 1.1.29, recorded at [completed HCRL 1.1.29/001][baseline] and by root release authority. Canonical publication snapshot c19d7f0476215077486571d1cceec88076b01469; registration commit 93f62651c52751219c43b13a9684e6f01895c2fd.
- **Exact reviewed input** · Unstaged candidate on feature/BL-0010-Themis-Policy-Repository-Framework at base bef761bd1a3dcb2e34ecadba6a6069c4b3fb770a. The [entry fingerprint manifest][entry] identifies all 225 changed paths before this review, including the incoming HCRL. It distinguishes the accepted Architecture source from the later committed software-candidate base carrying the backlog and implementation documents.
- **Recommendation** · **Hold acceptance.** Resolve F-01 and F-02 in the existing review, and verify the exact resulting candidate. This review supplies proposed dispositions.

## Method and change classification

I read the actual candidate and compared relocated documents to their original
paths at HEAD. I verified the canonical tree, release file and publication
boundary against the registered predecessor, read the governing AX-06, AX-08,
AX-14 and AX-17 and applied the [Review Praxis][review], [Architecture
Governance][governance], [Provenance contract][provenance] and [release policy][release].
The previous Reports provided context. I independently compared the underlying
files, normalized relative Markdown targets to repository paths, and inspected
the operative rules and test plan procedures.

| Class | Reviewed result |
| --- | --- |
| Mechanical relocations and references | 31 backlog and three implementation files correspond to their pre-move files. After rebasing equivalent targets and path labels, I found zero differences to their content. The Backlog README's single-location statement implements the normative location decision and is assessed separately. Another 134 tracked paths match after normalizing link targets and Markdown hard-break notation. Seven of those are immutable completed records, assessed under F-01. |
| Normative governance | The candidate establishes the three engineering source locations and publication intent, governs the hierarchy, specifies test identity and keeps candidate-specific evidence under the applicable HCRL. |
| Maintained testing specifications | The new System plan coordinates solution responsibilities. The Themis plan carries 64 scenarios from the archived Foundation plan, with candidate readiness and coverage in the software iteration. Their specifications and identity rules are assessed separately below. |
| Retained history | The six excluded historical files in the old backlog and implementation directories are byte-identical to HEAD. Qualified docs sources, immutable publications and the archived exact source Test Plan retain their standing. The Themis software HCRL retains its original body and decisions with five pre-existing candidate link rebases. |

## Findings by objective

| Objective and DR | Classification | Evidence and consequence |
| --- | --- | --- |
| 1. Architectural continuity · DR-1 | **PASS** | Both backlog revisions 000.003 preserve their identifiers, standing, scope and acceptance criteria, as do the other moved documents. The moved implementation standards/guidance retain their pre-move text and authority. No changed canonical element, relationship, deployment boundary, source code or executable test was identified. [BL-0010][bl10] · [BL-0011][bl11] · [Guide][guide] |
| 2. Engineering continuum · DR-1 | **PASS WITH QUALIFICATIONS** | The authoritative work, implementation and maintained testing paths align across Architecture Governance, Software Development Praxis and the agent instructions. Docs is presented as the eventual publication location, with standing preserved for existing Continuum publishers, the Architecture Completion Plan and qualified legacy source sections. This is an explicit bounded transition, not a wholesale change in standing for documents under docs. [Artefact locations][locations] · [Docs index][docs] |
| 3. Testing hierarchy · DR-2 | **PASS** | The System plan cites five Themis-owned cross-component cases and declares no parallel case definitions. Themis owns their scenario criteria. Unit, Integration, UI and System categories describe the executable boundary. Independently deployed Central is correctly treated as integration, with actual consumer, Kleio and Kybernetes obligations classified by the solution boundary. [System scope][system] · [Themis scope][themis] |
| 4. Test identification · DR-2 | **PASS for cases; FAIL F-02 for vector stability** | All 64 active case IDs are unique across the two plans, independent of release and test level, and map bijectively to the archived IDs. Retirement and plan ownership are explicit. Variant numbering in listed order remains incompatible with the required stable assigned numbers across revisions. [Convention][identification] · [Case correspondence][mapping] · [Themis reporting rule][vectors] |
| 5. Release independence · DR-2 | **PASS** | Both plan paths and case IDs carry no release number. Themis initial applicability points to the accepted source requirements. Case data and expected outcomes are in the maintained plan. The software evidence holds the initial SHA, coverage/readiness, 47 Java references and open questions. The Praxis requires the exact plan revision and candidate in execution evidence. [Plan metadata][themis] · [Coverage][coverage] · [Artefact locations][locations] |
| 6. Reference integrity · DR-1/DR-3 | **PASS WITH QUALIFICATIONS for navigation; FAIL F-01 for registered history** | A separate check of 1,253 rendered local references in 47 live or relocated Markdown files found three pre-existing missing targets and no newly broken link in that sample. No live Maven, script or automation dependency on an old engineering root was found. The seven completed HCRL link changes are semantically equivalent but conflict with the completed-record rule. [Relocation correspondence][relocation] · [Completed-record rule][immutability] |
| 7. Governance consistency · DR-1/DR-2/DR-3 | **PASS WITH QUALIFICATIONS apart from F-01 and F-02** | All current operational sources use the same successor locations, and backlog work-planning rules preserve their prior scope. Release allocation and Solution Architect acceptance remain separate. The inherited convergence plan label and the guide's draft header need careful reading, as described below. [Architecture Governance][governance] · [Agent instructions][agents] · [Software Development Praxis][locations] |

### F-01 — FAIL · Completed HCRLs edited in place

The candidate changes nine reference definitions across seven completed
records. Normalized destinations preserve the specific backlog item and revision
in all cases. Nevertheless, Architecture Governance requires completed HCRLs
to be immutable and provides for an attributable erratum for a genuinely
non-semantic correction. Review Praxis §6 reaffirms immutability. Approval to
prepare a bounded relocation and correct references does not record a specific
erratum disposition overriding this restriction.

Affected records are [Architecture 1.1.28/001][reg28] and software 0.1.0
iterations [009][reg09], [010][reg10], [011][reg11], [012][reg12],
[013][reg13] and [014][reg14]. Accepting the candidate as presented would
replace historical register bytes and create ambiguity about the treatment of
other completed records.

**Proposed disposition** · Restore those seven records to the exact accepted
bytes and provide a current locator mapping in the authorised relocation
evidence. If directly navigable corrections are necessary, adjudicate a bounded
attributable erratum and its precise scope before acceptance.

### F-02 — FAIL · Positional vector numbering conflicts with stable identity

The convention requires each assigned vector number to be retained across
revisions. The maintained Themis plan instructs authors to report cases with
vector numbers in listed order. For example, [THEMIS-AUTHZ-0002][graph] lists
five variants in prose. Inserting or reordering a variant ahead of the existing
second entry can make .02 denote a different condition. The historical mapping
correctly preserves the old ordinal when translating the spelling, but no
maintained binding pins the number to the tested condition. The distinction
between execution results and reusable vector identity is therefore incomplete.

**Proposed disposition** · Retain the existing order as the initial correspondence
where established. Pin allocated vector IDs to stable variant definitions.
Use those IDs for future evidence independently of display order and preserve
retired ordinals. Confirm the source-to-vector mapping of any historical
variant whose old assignment is indeterminate before claiming its equivalence.

## Qualifications to retain

- The [convergence plan][convergence] still calls Architecture 1.1.26 current
  while linking to root authority, which records 1.1.29. Its missing historical
  BL-0010 Logging locator has no demonstrated replacement at that path. The
  current [delivery roadmap][roadmap] links the applicable BL-0012 work, and
  root release authority governs the accepted baseline. Keep the old statement
  and locator qualified as historical pending separately authorised correction
  or source adjudication.
- The two missing [Calliope backlog source anchors][calliope] predate this
  relocation. They point to superseded Java paths; the work item and its
  references retain their prior role. No evidence from them is relied on for
  this governance acceptance.
- Root AGENTS expressly binds the [Implementation Guide][guide] for software
  implementation and review. The guide itself still says Draft 001 and
  pending Solution Architect review. Both statements are inherited and
  preserved. Relocation does not itself complete or independently accept the
  guide. Preserve the distinction if documenting its standing in later work.

## Verification and resulting state

- **PASS** · Compared all 225 entry path states and hashes before adding review
  findings. The direct 34-pair content comparison, seven completed-record
  link comparisons, 64 scenario field and coverage comparisons, 14 criterion
  mappings, and both directions of case identity correspondence succeeded.
- **PASS** · Ran current canonical validation, current canonical rendered link
  validation, and 24 provenance-tooling tests using the provisioned repository
  dependencies. Canonical validation reports 6,563 elements, 9,427 relationships
  and navigation PASS. The scoped Markdown inspection result has the
  qualifications documented above. Git whitespace validation passed.
- **Scope** · No runtime behaviour, product execution or publication was needed
  for this review of governing documents. The two material findings concern
  authorisation and durability of records that document validation. The review
  added evidence and pending HCRL findings only. The working tree remains
  unstaged, with the previous HEAD, index and accepted Architecture release.

[task]: ../../before/ai-agent-tasks/20261206T233926Z-formal-architecture-change-review-task.md
[entry]: ../../before/reviewed-candidate.json
[hcrl]: ../../../../../review/1.1.30/hcrl-1.1.30-001.pending.md
[baseline]: ../../../../../register/1.1.29/hcrl-1.1.29-001.complete.md
[governance]: ../../../../../../governance/architecture-governance.md
[immutability]: ../../../../../../governance/architecture-governance.md#completion-correction-and-pending-provenance
[review]: ../../../../../../governance/architecture-review-praxis.md
[provenance]: ../../../../../../governance/architecture-change-provenance.md
[release]: ../../../../../../governance/architecture-release-policy.md
[locations]: ../../../../../../governance/software-development-praxis.md#engineering-artefact-locations
[identification]: ../../../../../../governance/test-identification.md
[agents]: ../../../../../../../AGENTS.md
[docs]: ../../../../../../../docs/README.md
[bl10]: ../../../../../../backlog/BacklogItem-0010-Themis-Policy-Repository-Framework.v000.003.md
[bl11]: ../../../../../../backlog/BacklogItem-0011-Themis-Policy-Vocabulary.v000.003.md
[guide]: ../../../../../../implementation/Harmonia-Implementation-Guide-Philosophy.md
[convergence]: ../../../../../../implementation/harmonia-convergence-runtime-integration-plan.md#current-r050-delivery-baseline
[roadmap]: ../../../../../../implementation/harmonia-software-delivery-roadmap.md
[calliope]: ../../../../../../backlog/calliope-oo-01-topic-models.md
[system]: ../../../../../../testing/plans/system-test-plan.md
[themis]: ../../../../../../testing/plans/themis-test-plan.md
[vectors]: ../../../../../../testing/plans/themis-test-plan.md#authority-and-use
[graph]: ../../../../../../testing/plans/themis-test-plan.md#themis-authz-0002
[mapping]: ../../../../../../testing/plans/themis-test-plan.md#historical-case-correspondence
[coverage]: ../../../../software-0.0.0/001/after/test-planning/themis-foundation-test-plan-coverage.v000.001.md
[relocation]: ../relocation-and-reference-inventory.json
[reg28]: ../../../../../register/1.1.28/hcrl-1.1.28-001.complete.md
[reg09]: ../../../../../register/software-0.1.0/hcrl-software-0.1.0-009.complete.md
[reg10]: ../../../../../register/software-0.1.0/hcrl-software-0.1.0-010.complete.md
[reg11]: ../../../../../register/software-0.1.0/hcrl-software-0.1.0-011.complete.md
[reg12]: ../../../../../register/software-0.1.0/hcrl-software-0.1.0-012.complete.md
[reg13]: ../../../../../register/software-0.1.0/hcrl-software-0.1.0-013.complete.md
[reg14]: ../../../../../register/software-0.1.0/hcrl-software-0.1.0-014.complete.md
