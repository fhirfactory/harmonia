```{=html}
<!--
  Copyright (c) 2026 Mark Hunter

  This program is free software: you can redistribute it and/or modify
  it under the terms of the GNU General Public License as published by
  the Free Software Foundation, either version 3 of the License, or
  (at your option) any later version.

  This program is distributed in the hope that it will be useful,
  but WITHOUT ANY WARRANTY; without even the implied warranty of
  MERCHANTABILITY or FITNESS FOR A PARTICULAR PURPOSE. See the
  GNU General Public License for more details.

  You should have received a copy of the GNU General Public License
  along with this program. If not, see <https://www.gnu.org/licenses/>.
-->
```
# Harmonia Architectural Guardrails & Rules for AI Agents (AGENTS.md)

This document establishes the authoritative repository-wide
architectural rules, boundaries, and development constraints for
autonomous and co-executor agents working on the Harmonia Health
Integration Environment (HIE) codebase.

------------------------------------------------------------------------

## 1. Architectural Authority

All architecture, design, implementation and automated-agent activity
within Harmonia is governed by the Harmonia Architectural Axioms normatively
defined by the canonical Architecture Continuum Principle elements. Navigate to
those definitions through:

    enterprise-architecture/governance/architectural-axioms.md

The Architectural Axioms are the highest-level design authority within
the Harmonia repository.

Architecture decisions, architectural invariants, design contracts,
implementation patterns and existing source code MUST be interpreted
consistently with those axioms.

Where an existing implementation, architectural decision, requirement,
documentation statement or requested change appears to conflict with an
Architectural Axiom, the conflict MUST be reported rather than silently
resolved in favour of the existing implementation.

Existing implementation is not, by itself, evidence of architectural
intent.

Before proposing or implementing a material architectural change, an
agent MUST identify the Architectural Axioms materially relevant to that
change and demonstrate that the proposed approach is consistent with
them.

### 1.1 AI Context and Architecture Authority

Start substantive architecture and implementation tasks assuming no prior
AI-session context. Fresh AI context is the preferred default for a new
bounded task; clarification, mechanical correction, review before closure
and other tightly coupled work within that same authorised task do not
require a session restart.

Agents MUST use repository-held architectural authority and explicitly
authorised task decisions rather than remembered, summarised or
previous-session interpretations. Load the minimum authoritative context
sufficient for the bounded task, then progressively expand it by following
architectural dependencies, references and traceability where required.
This does not impose a fixed reading sequence or arbitrary context budget,
or waive required task inputs and repository instructions.

Prior conversation, model memory, generated or compacted summaries,
previous-session explanations, `.junie/plans` and `.junie/reports` MAY assist
navigation or investigation but do not constitute architectural authority.
Navigation aids identify sources; they do not replace authoritative material.
If sufficient authority cannot be established, or authority is ambiguous or
contradictory, agents MUST preserve and raise the uncertainty under AX-17
rather than resolve it through memory, convention or inference.

Begin with the applicable repository instructions and governance. Consult the
bounded subject and its governing upstream authority, then follow references,
dependencies and traceability as needed to establish sufficient authority. See
the [Architecture Review Praxis](enterprise-architecture/governance/architecture-review-praxis.md#1-establish-the-task-and-originating-state)
for the review entry requirements.

### 1.2 RADS and Legacy Documentation Governance

These standing rules apply to human and AI documentation work throughout the
repository.

#### Definitions and Authority

RAD-1.1.5's explicitly authorised element ingestion establishes
`enterprise-architecture/continuum/` as the canonical source for individually
represented architectural elements. Load the
[Continuum Representation](enterprise-architecture/governance/continuum-representation.md)
and [Incorporation Praxis](enterprise-architecture/governance/continuum-incorporation-praxis.md)
for element authoring, migration, validation and projection. Native ArchiMate types
and governed Harmonia specialisations determine placement; documents and paths
never establish identity or architectural standing. The
[HCRL 002](enterprise-architecture/design/review/1.1.5/hcrl-1.1.5-002.pending.md)
preserves historical application and unresolved matters. The prospective
[1.1.7 acceptance](enterprise-architecture/design/register/1.1.7/hcrl-1.1.7-001.complete.md)
records the Solution Architect's acceptance of the reconciled Continuum as the
canonical architectural baseline, preserving every element/assertion's existing
standing and all explicit residual matters. Releases 1.1.5 and 1.1.6 are unchanged.

Current EA governance/metamodel contracts and operational tooling are maintained under
`enterprise-architecture/governance/` and `enterprise-architecture/tooling/`.
Promoted legacy governance copies are historical; the current
[operational entry point](enterprise-architecture/tooling/README.md) and
[authority succession](enterprise-architecture/governance/authority-successors.json)
identify their successors. The [Legacy RAD history index](enterprise-architecture/design/legacy-rad-history.md)
locates original historical editions without requiring the legacy tree for current
EA operations. The [source succession evidence](enterprise-architecture/design/evidence/1.1.5/002/after/source-succession.json)
records the original reconciliation boundary. The
[final residual authority disposition](enterprise-architecture/design/register/1.1.37/hcrl-1.1.37-001.complete.md)
records the subsequent reconciliation and preserves candidate and deferred qualifications.
The adopted common
[Architecture Governance](enterprise-architecture/governance/architecture-governance.md)
and [Architecture Change Provenance](enterprise-architecture/governance/architecture-change-provenance.md)
contracts are authoritative at `enterprise-architecture/governance/`.
The Architectural Axioms remain the highest-level design authority. The accepted
target structure does not itself authorise moving existing architecture,
specialised contracts, machinery or publications; migration requires a separately
established bounded mapping and application authority. Review/register artefacts
retain their explicitly recorded standing; location supplies no acceptance.
Unresolved matters, candidates and proposals MUST remain distinguishable from
approved architecture under AX-17.

**Legacy documentation (legacy-doco)** comprises architectural, design,
execution, module and other documentation elsewhere in the repository, outside
these governed sources. Its location, historical status or correspondence to existing
implementation MUST NOT, by itself, establish current architectural authority
or permit it to override RADS. Repository governance instructions and explicitly
assigned implementation-sequencing authority remain in force in their defined
roles; they do not make legacy architectural descriptions authoritative over
RADS.

Apply Architecture Governance’s pre-0.1.0 engineering evolution rule. During that period, authorised replacement of superseded working descriptions requires neither historical reconciliation nor in-place supersession wrappers. Continue to review any legacy meaning proposed for incorporation. Preserve governed originals and evidence wherever retention is required.

#### Reconciliation Before Incorporation

Architectural information discovered in legacy-doco MUST NOT simply be copied
into RADS. It MUST first be reviewed and reconciled against the current
architecture and, where necessary, explicitly architecturally adjudicated
before incorporation into the appropriate RADS material. The direction is:

```text
legacy-doco -> architectural review/adjudication -> RADS
```

RADS MUST NOT be reverse-derived from legacy implementation merely because that
implementation already exists. Conflicts, missing authority and unresolved
architectural dependencies on legacy-doco MUST be reported and preserved under
AX-17 rather than silently resolved through copying or inference. A reference
to legacy-doco does not establish that its architectural meaning has been
reconciled or incorporated into RADS. Discovery and these standing rules do not
authorise migration beyond the explicitly authorised task scope.

#### Preservation and Section Supersession

Subject to the pre-0.1.0 provision above, when information from a specific legacy section has been incorporated,
reconciled, superseded or otherwise replaced by authoritative RADS content, the
original legacy content MUST be preserved unchanged. It MUST NOT be rewritten
merely to make it agree with RADS. Instead, the affected section MUST be
surrounded by an explicit supersession wrapper equivalent to:

```text
------- Legacy Content - Superseded ------- Start ------
Superseded by:
<RADS reference(s)>
---------------------------------------------------------

<ORIGINAL LEGACY CONTENT — UNCHANGED>

------- Legacy Content - Superseded ------- Finish ----
```

The wrapper MUST include RADS replacement references and SHOULD identify the
specific authoritative sections replacing or encapsulating the legacy
architectural meaning. Equivalent formatting appropriate to the source format
MAY be used while preserving the explicit boundaries, replacement references
and unchanged original content.

Enclosed legacy content MAY contradict RADS. Such contradictions are acceptable
as explicitly superseded historical architecture, design or implementation
information; they do not challenge the authority of the current RADS content.
Supersession MUST apply only to the relevant section or content. An entire
legacy document MUST NOT be marked superseded merely because one part has
migrated to RADS.

Legacy-doco MAY continue to contain useful implementation detail, historical
reasoning and execution information. Supersession of its architectural meaning
does not imply deletion of that information. This preservation rule governs
future reconciliation work; it does not authorise retrospective rewriting,
deletion or migration of existing legacy material.

### 1.3 RAD / Architecture Release Governance

Accepted architectural or normative governance changes MUST apply the Architecture
patch increment under [the release policy](enterprise-architecture/governance/architecture-release-policy.md).
The root `architecture-release.json` is the single current Architecture-release
authority. Publication/report tooling reads it; generation does not increment it.
Architecture major/minor changes require an explicit governance decision.
Software-only changes use the independent release identity under the
[Software Development Praxis](enterprise-architecture/governance/software-development-praxis.md)
and MUST NOT automatically increment the Architecture release. Every change still
receives Architecture Review. Include each applicable increment in its accepted
change set; branch names and Maven versions do not allocate architectural authority.

### 1.4 Architecture-change provenance

Every Harmonia change MUST receive Architecture Review under
[Architecture Governance](enterprise-architecture/governance/architecture-governance.md).
Load and follow the common
[Architecture Review Praxis](enterprise-architecture/governance/architecture-review-praxis.md)
for every change. Review activity and evidence MUST be proportionate to scope,
complexity, uncertainty and architectural materiality identified through review;
an implementation, bug, patch or backlog label does not itself reduce or bypass
the Praxis.

The governing principle of Harmonia architecture change provenance is:

> **Provenance records describe the governed activity, not the mechanical production history of the provenance records themselves.**

The governance lifecycle follows a finite progression:

```text
Authorised Task
    ↓
Substantive Activity
    ↓
Report
    ↓
Architecture Review required?
    ├── No
    │     ↓
    │  TERMINAL
    │
    └── Yes
          ↓
      Architecture Review
          ↓
      Solution Architect Disposition
          ↓
      HCRL Completion
          ↓
      Resulting Git State
          ↓
      TERMINAL
```

Where mechanical Git state is established or checked for an activity terminating at Report, that verification remains provenance maintenance and does not extend the lifecycle. A commit is not required where the governed activity legitimately produces no repository change beyond its Report/evidence.
Mechanical creation, completion, timestamp synchronization, formatting, or verification of governance artefacts required to document an already-authorised activity within an existing provenance boundary constitutes provenance maintenance and SHALL NOT recursively instantiate a new Task, Report, HCRL iteration, or release increment.
Post-emission verification checks and mechanical synchronizations terminate at Git state without requiring recursive Report amendment passes.
Any new material architectural issue or unintentional code change discovered during provenance maintenance cannot be dismissed as maintenance; it MUST immediately trigger fail-closed escalation under AX-17 and §1.5.

For substantive AI-agent activity associated with an HCRL iteration,
retain formal Task Details at
`enterprise-architecture/design/evidence/<target-key>/<HCRL-iteration>/before/ai-agent-tasks/`
and corresponding Reports at that iteration's `after/ai-agent-reports/`,
irrespective of architectural materiality, under the provenance contract.
Investigation, analysis, review, candidate/pending-HCRL preparation or revision,
corrective work, application and verification use this same evidence model. The
HCRL iteration is the provenance boundary; activity purpose supplies no separate
review/execution provenance taxonomy. Preserve operative
instructions, attributable context, factual outcomes and adequate correspondence.
Record authoritative Task-issuance and Report-production ISO 8601 timestamps
with UTC `Z` or an explicit offset; filenames MUST begin with filesystem-safe
sortable UTC timestamps derived from those same events, followed by descriptive
names. The attributable system timestamp of the operative instruction entering
the agent interaction is the governed Task-Issued-At event; the attributable
system timestamp of completed Report emission is Report-Produced-At. These
observable events assert no earlier human composition or internal model-generation
time. Preserve subsequent Report amendments as subsequent provenance without
replacing the original production timestamp. Preserve unavailable original times
as explicitly unresolved for Solution Architect treatment before closure,
including unresolved filename prefixes; never guess them from unrelated
receipt/capture, filesystem metadata, commits or current time.
Working material is transient and discardable when its purpose ends; its existence
does not make it evidence. Evidence is durable input, output or supporting material
retained because it materially supports, explains, reproduces or verifies the
iteration's governed activity. Purpose-selected mappings, inventories and checks
can be evidence of review. Retention does not extend to every intermediate
artefact, interaction or working log. Preserve material still needed for active
recovery, validation or unresolved dependencies.

For software implementations and engineering evidence, follow the
[software preservation boundary](enterprise-architecture/governance/software-development-praxis.md#software-preservation-boundary).
Formal release in either implementation stream requires historical preservation
of the implementation, supporting evidence and exact dependencies needed to
substantiate the release. Preserve each dependency’s acceptance standing. Keep exact materials
available while needed for verification, review, recovery and closure. No
historical archive of superseded pre-release engineering artefacts is required.
Keep formal Tasks and Reports, attributable decisions and unresolved matters.
Architecture evidence requirements remain unchanged.

HCRL is the authoritative semantic change/decision record, not the Architecture
Review working document, an evidence-file manifest or a substitute for detailed
evidence. Material meaning/conclusions belong in the applicable DR with sufficient
traceability references. Directory placement confers no acceptance.
RAD-1.1.3 first required execution-only Task/Report records at release level.
1.1.4-003 demonstrated/refactored the iteration layout; 1.1.4-004 implements it
prospectively and supersedes the narrower rule. Historical records and `.junie`
material are not rewritten, migrated or declared retrospectively compliant.

HCRL is the common Decision Review Log and single semantic record for each
governed release transition. Read the exact reviewed HCRL and its attributable
Solution Architect dispositions before applying directives. Apply only the
unambiguous authorised scope, clarifications and conditions; preserve exclusions,
deferrals and decision history. Record actual application/validation facts in the
applicable DR. Agents cannot confirm architectural closure or manufacture
missing decisions. New material architectural meaning discovered in
implementation MUST return through HCRL for adjudication.

For all architecture-related review, planning, change, reconciliation,
publication or evidence work, Codex, Junie and other agents MUST load and apply
[Architecture Change Provenance](enterprise-architecture/governance/architecture-change-provenance.md).
It is the single representation-neutral normative contract; agent instructions,
Praxes, templates and machinery reference and implement it. Its adoption decision
reconciles former permanent processing-retention requirements while preserving
active recovery and migration dependencies. Installation supplies no evidence
migration or processing-disposal authority.

### 1.5 Fail-closed governance enforcement

Harmonia governance is fail-closed. Agents MUST comply with the
[Governance enforcement and fail-closed authority](enterprise-architecture/governance/architecture-governance.md#governance-enforcement-and-fail-closed-authority)
rule.

If an instruction, request or task would omit, contradict, bypass or require
departure from an applicable governed process, the agent MUST NOT interpret the
instruction itself as authority for that departure.

The agent MUST:

1. STOP before performing the affected non-conformant or unauthorised activity;
2. identify the applicable governance requirement and the conflict, missing
   authority or proposed departure;
3. request explicit Solution Architect disposition; and
4. wait for that disposition before performing the affected activity.

The agent MAY continue clearly authorised, non-conflicting work only where doing
so cannot prejudge, obscure or circumvent the required disposition.

Silence, omission, urgency, convenience, prior practice, successful tooling,
task wording, remembered context, or the identity of the requester MUST NOT be
treated as authority to bypass governance.

Where the Solution Architect explicitly authorises a bounded departure, the
agent MUST preserve the disposition, scope and conditions through the applicable
Architecture Review, HCRL and provenance requirements.

When uncertain whether an instruction conflicts with applicable governance, the
agent MUST raise the uncertainty rather than silently choosing the less-governed
interpretation.

## ArchiMate round-trip task entry

For “Model Updated. Please review and generate change-review.md.” or
“change-review.md reviewed and updated. Apply directives.” (including equivalent
requests), load the repository-governed
[ArchiMate Round-Trip Engineering Praxis](enterprise-architecture/governance/archimate-round-trip-engineering-praxis.md)
and [Architecture Change Provenance](enterprise-architecture/governance/architecture-change-provenance.md),
then follow their authority links and human checkpoints. Discover exact baseline,
submission and review provenance; never substitute session memory or select an
ambiguous export by timestamp. Machinery-validation runs are not RAD releases;
the bounded release-policy exception applies to the RAD-1.0.10 proving cycle.

## HCRL lifecycle commands

Codex and Junie MUST interpret an explicit Solution Architect instruction of
**HCRL Updated** or **HCRL Finalised** using the shared definitions below.
Case and terminal punctuation do not change their meaning. Quoted examples,
discussion, inspection and requests to define these commands do not invoke them.
These are agent-orchestrated procedures using existing machinery, not shell
commands or a new governance framework. Junie's `.junie/guidelines.md` points here.

### Common inputs, authority and stop conditions

Load [Architecture Governance](enterprise-architecture/governance/architecture-governance.md),
[Architecture Review Praxis](enterprise-architecture/governance/architecture-review-praxis.md),
[Architecture Change Provenance](enterprise-architecture/governance/architecture-change-provenance.md)
and [Release Policy](enterprise-architecture/governance/architecture-release-policy.md).
Follow the [Round-Trip Praxis](enterprise-architecture/governance/archimate-round-trip-engineering-praxis.md)
when Archi submissions or transport are involved. Existing human checkpoints,
canonical Markdown authority and representation/validation controls remain binding.

Before mutation, establish:

- The exact current pending HCRL, iteration, reviewed content and attributable
  Solution Architect dispositions. An explicit locator is optional only when
  the current target is uniquely established by repository-held task/review provenance.
- The originating and resulting canonical state, exact candidate(s), required
  evidence and source/result correspondence; distinguish existing working changes
  from authorised application. Do not select by newest timestamp or filename alone.
- Root `architecture-release.json`, the actual accepted predecessor, existing
  publications and any release allocation already belonging to this change set.
- The permitted application scope, mandatory checks, remaining obligations,
  qualifications, authorised deferrals and repository-transition authority.

Retain required formal Task/Report records within the applicable iteration under
the Provenance contract; record material application/verification conclusions in
the applicable DRs. Preserve decisions, IDs, original evidence and prior history.
Neither phrase supplies missing architectural dispositions, exceptions or release-path
decisions. An unanswered decision stays unanswered; successful tooling supplies no acceptance.

STOP affected work for ambiguous targets/authority, missing required evidence,
changed reviewed inputs, a failed or uncertain mandatory gate without an applicable
disposition, conflicting release/provenance mapping, or new material architectural
meaning. Report the exact blocker for Solution Architect adjudication under §1.5.
Independent authorised work may continue. An unrelated unresolved matter does not
block iteration advancement; terminal treatment follows the closure rules below.
On interruption or retry, establish the state already reached before continuing;
do not repeat an iteration advance, release allocation or uncertain publication.

### Software-target HCRL dispatch

Dispatch only within the closed target set and fail closed before mutation on
unknown or unsupported target-operation combinations. Neither acceptance nor
lifecycle instructions grant Git, publication or deployment authority. Preserve
acceptance and qualifications separately from outstanding closure operations.
Apply Review Praxis §6 before reporting release closure complete.

Establish the exact target kind before either lifecycle operation. Both implementation streams use the
[full target key](enterprise-architecture/governance/architecture-governance.md#software-development-specialisation)
in the same review/register/evidence
structure. Apply the common inputs, fail-closed controls, attributable dispositions,
provenance and iteration-preservation requirements above, then the
[Software Development Praxis](enterprise-architecture/governance/software-development-praxis.md)
for target-specific candidate, release and closure actions. The Architecture
projection/publication/allocation steps below apply only to Architecture targets.
For either implementation stream, **HCRL Updated** processes and advances exactly one reviewed iteration.
**HCRL Finalised** processes exact accepted implementation closure without an
Architecture bump or Continuum publication. Neither command supplies missing
acceptance, exceptions or commit/merge/tag/push/deployment authority. Linked
Architecture and implementation transitions retain separate identities and decisions.
For both implementation streams, preserve review decisions and formal provenance across iterations.
Apply the software preservation boundary to candidate bytes and engineering
evidence, including on correction, rejection and abandonment. Reassess changed
inputs and repeat applicable verification before relying on a replacement.

### HCRL Updated — process and advance one pending iteration

1. Apply only unambiguous authorised iteration directives through the existing
   Review Praxis and, where applicable, reviewed round-trip operations. Preserve
   unapproved proposals separately. Perform the applicable bounded candidate
   verification and human review checkpoints; record actual outcomes and limits.
   Respect adapter limits; unsupported reconciliation returns for adjudication
   rather than initiating substantial new automation.
2. Preserve the resulting iteration candidate and purpose-selected evidence at
   its originating `design/evidence/<version>/<iteration>/before/` and `after/`
   locations. Generate new candidate XML/readers/narrative through the existing
   projectors/publishers with explicit evidence-local `--output` destinations.
   Preserve existing candidate bytes; use a distinct destination for a changed
   candidate. Candidate outputs retain their qualified standing, even if they
   display the current root version.
3. Record incorporated changes, attributable dispositions, validation conclusions
   and qualifications in the current HCRL's applicable DRs. Account explicitly for
   unresolved decisions, obligations, dependencies, exclusions and authorised
   deferrals. Not every outstanding decision must be resolved to advance.
4. Once the iteration's applicable gates are satisfied or explicitly dispositioned,
   preserve its pending HCRL and advance its numeric iteration by exactly one
   (`001` to `002`, with at least three digits). Keep the same HCRL version identity.
   Establish `design/review/<version>/hcrl-<version>-<next>.pending.md` from the
   resulting governed state. Retain DR identities, decision history and incorporated
   facts; carry unresolved matters and obligations forward with their actual status.
   Reference evidence in its originating iteration rather than moving or recopying it.
   Record reciprocal predecessor/successor links and identify the processed iteration
   and next active pending iteration so a subsequent invocation can discover its target.
   Verify carry-forward correspondence and usable relative links before reporting success.
5. If the next HCRL already exists, establish whether this instruction already
   advanced it; stop on ambiguity rather than overwrite it or skip an iteration.
   Report the preserved candidate/evidence, processed and next HCRL paths, resulting
   state, carried matters and any blockers. The next HCRL remains pending.

This operation MUST NOT complete/register the HCRL, allocate a release, publish or
replace an accepted reference baseline, or infer commit/push authority. Do not use
`project --publish` or the Makefile `continuum` target for iteration candidates:
that target invokes accepted-release publication even with an output override.
`architecture_review_evidence.py --prepare` creates fresh review scaffolding;
it does not roll over an existing HCRL. The agent performs the bounded carry-forward
above, preserving existing dispositions rather than replacing them with a scaffold.

### HCRL Finalised — complete the HCRL and publish the accepted architecture

1. Review the complete decision history and incorporated canonical state under
   Review Praxis §§1–5. Verify the exact final candidate and required evidence,
   outstanding obligations, and the scope/conditions of each acceptance or deferral.
   Run applicable bounded closure, architecture and publication checks, preserving
   distinct PASS, FAIL, TIMEOUT, STALLED and UNRESOLVED outcomes.
2. Obtain or identify the Solution Architect's attributable confirmation that
   this exact HCRL represents both the authorised change and actual incorporated
   result under Review Praxis §6. The command initiates processing; agents cannot
   invent whole-HCRL confirmation or missing per-matter dispositions. Unresolved
   matters and deferrals may remain only with the explicit treatment governance
   permits; preserve their standing and obligations.
3. Before completion or release mutation, establish the release plan under existing
   release governance: actual accepted predecessor, resulting release, whether this
   accepted change set already has its one patch allocation, and publication
   destinations. Use the existing expected-current patch mechanism only when that
   allocation is required and authorised; completion itself consumes no extra release.
   The HCRL filename does not allocate or reserve a release. Preserve existing HCRL
   and evidence identities and record resulting-release correspondence; stop if that
   mapping requires an unestablished decision. Major/minor changes need explicit authority.
4. Preflight existing accepted publications against the planned release and exact
   candidate. Identical publication may be repeated; differing immutable published
   bytes MUST NOT be replaced. Do not delete publications, weaken guards, relabel
   historical sources or choose a new version merely to escape a conflict. An unresolved
   release-path decision, including HCRL 1.1.19-001 / DR-20, requires explicit Solution
   Architect disposition before dependent finalisation. This command supplies none.
5. Preserve final candidate and governance evidence and perform the established
   release allocation/publication operations in the verified plan. Register the
   confirmed HCRL as complete at the governed resulting-release location under
   Review Praxis §6 only after its mandatory gates have succeeded or received
   applicable explicit treatment; preserve the pending record/history until then.
   Use `architecture_release.py bump --expect CURRENT` when allocation is required;
   use existing `continuum`, `continuum-rad` and applicable PDF/publication checks
   only against the intended release's governed source. Generation never allocates
   a release. Preserve prior publications and explicit residual qualifications.
6. Complete only the authorised repository transition; commits and pushes require
   applicable instruction/branch authority and include only the accepted change set.
   Record actual HCRL status, release, publication results and Git state. Report a
   stop or partial outcome accurately; do not claim terminal success while a mandatory
   step remains incomplete or leave a falsely completed record after a blocker.

Existing entry points are documented in the
[current tooling README](enterprise-architecture/tooling/README.md).
`architecture_review_evidence.py` supplies evidence emission/checks;
`continuum_workbench.py review/apply` supplies adjudicated round-trip operations;
`architecture_continuum.py validate` supplies canonical validation;
`architecture_continuum.py project --output ...`, `publish_continuum.py` and
`publish_continuum_rad.py` with explicit outputs supply iteration candidates. The existing
`architecture_release.py` and tooling Makefile supply terminal release/publication.
No additional lifecycle CLI is required; the processing agent orchestrates these
operations and the human checkpoints using this shared instruction authority.

## 2. System Taxonomy & Module Hierarchy

Harmonia enforces strict separation of concerns across its 9 core
subprojects:

The Calliope row's pure-model/library dependency constraints apply to
**Calliope-Models**, the development/build-time library responsibility.
**Calliope-DataSets** is the complementary runtime responsibility for mutable
governed dataset management and authoritative content access through established
Mneme/Mnemosyne responsibilities. It does not change Models' library/dependency
semantics or make Calliope a persistence manager. Build-time representation and
runtime authority are complementary. This distinction establishes no new module,
POM dependency, process or deployment boundary; physical allocation remains
downstream. The canonical [Calliope boundary](enterprise-architecture/continuum/application/application-component/466ad8f75a954c0581b5bba090443849.md#calliope-realisation)
records the adjudicated architecture.

[HCRL 1.1.50/001 DR-1](enterprise-architecture/design/review/1.1.50/hcrl-1.1.50-001.pending.md#dr-1)
retires the 1.1.49 Calliope Jakarta lifecycle and test CDI exception.
Calliope retains reusable values, heartbeat data and JDK-only ProtectedResource.
Mechane-Foundation owns SoftwareComponent and MechaneSoftwareComponent.
Calliope is its only direct or transitive Harmonia dependency. Permit provided
Jakarta lifecycle annotations, CDI and injection APIs where binding requires
them, and a test provider for real CDI tests. Runtime composition supplies
CDI and Camel. Foundation excludes WildFly APIs and concrete service dependencies.
Virtual threads require actual WildFly managed execution and CDI verification.

Agora's collaboration responsibility is broader than its historical Matrix
projection/module description: **Agora controls; Omilia operates.** Agora owns
Harmonia collaboration semantics, managed Room/Space intent and native
collaboration information. Harmonia.Omilia.Server performs collaboration
operations; Harmonia.Omilia.Client provides the collaboration client. Synapse
and Element are upstream provenance. Roster Management is SEP; conveyed source
information retains its owner, defined interaction capture derives new governed
information/activity, and Kleio retains audit authority. The canonical
[Agora/Omilia boundary](enterprise-architecture/continuum/application/application-component/d1c4053e68384080b8eb79d2008632ba.md#architectural-content)
records the adjudication and deliberate deferrals. This establishes no new
build/dependency or deployment boundary and does not relax Invariant 10.

Themis module ownership follows the Solution Architect direction recorded in
[HCRL software-0.0.0/001 DR-8](enterprise-architecture/design/review/software-0.0.0/hcrl-software-0.0.0-001.pending.md#dr-8).
Calliope holds reusable Themis information and domain models. `themis-api`
exposes the Themis integration contracts. Both remain infrastructure-independent.
`themis-core` is the shared Themis implementation library for common policy
validation, Role composition, adjudication and snapshot verification; it is
independent of Central persistence and Satellite operational responsibilities.
`themis-central` and `themis-satellite` are distinct implementation modules with
the responsibilities defined by Architecture 1.1.29; neither duplicates the
shared policy or adjudication logic. Maven dependencies remain acyclic, in the
direction Calliope, `themis-api`, `themis-core`, then `themis-central` or
`themis-satellite`. Only `themis-central` may use the PostgreSQL JDBC driver.
Both `themis-central` and `themis-satellite` may use the accepted JGroups
infrastructure of
[HCRL 1.1.29/001 DR-2](enterprise-architecture/design/register/1.1.29/hcrl-1.1.29-001.complete.md#dr-2),
as approved in
[HCRL software-0.0.0/001 DR-9](enterprise-architecture/design/review/software-0.0.0/hcrl-software-0.0.0-001.pending.md#dr-9);
`themis-satellite` has no PostgreSQL persistence responsibility. Keycloak is an
external OIDC/OAuth identity provider reached through provider-independent
contracts; a direct Keycloak Java dependency is not authorised. Integration
tests may use Testcontainers, including PostgreSQL HA and Keycloak. Junie
retains internal package, class and algorithm design. Any departure from these
module boundaries requires Solution Architect review. This direction does not
accept BL-0010 or BL-0011 or authorise implementation.

  -------------------------------------------------------------------------------
  Subproject        Domain /              Allowed           Invariants &
                    Responsibility        Dependencies      Constraints
  ----------------- --------------------- ----------------- ---------------------
  **Calliope**      Canonical Schemas,    JDK, HAPI FHIR    Pure domain models;
  (`calliope`)      Common Models,        Structures and    zero dependencies on
                    HL7/FHIR converters,                    higher layers
                    Topic definitions                       (Themis, Hestia,
                                                            Petasos, Energeia,
                                                            Pylai, Iris,
                                                            Paradeigma, Agora).

  **Themis**        Policy evaluation,    JDK, Calliope,    Default-deny security
  (`themis/`)       RBAC/ABAC             HAPI FHIR;        engine; `themis-api`
                    authorization,        `themis-central`: contains pure
                    non-PHI security      PostgreSQL JDBC,  contracts without
                    auditing              JGroups;          engine or storage
                                          themis-satellite: dependencies. See
                                          JGroups; tests:   Themis module
                                          Testcontainers    ownership above.

  **Hestia**        Mneme:                Calliope, Themis, Mneme state is active
  (`hestia/`)       application-facing    Infinispan, HAPI  and reconstructable,
                    managed-information   FHIR, PostgreSQL  never authoritative.
                    access, distributed                     Mnemosyne establishes
                    active state,                           durable truth and
                    observation and                         does not expose its
                    coordination.                           persistence
                    Mnemosyne:                              implementation as an
                    authoritative durable                   application-access
                    managed-information                     mechanism.
                    state and                               
                    authoritative state                     
                    progression.                            

  **Petasos**       Resilient messaging   JDK, Calliope,    `petasos-api` is
  (`petasos/`)      abstraction and       Themis API        strictly free of JMS
                    ActiveMQ Artemis                        or Artemis
                    broker adapters                         dependencies. Artemis
                                                            client code is
                                                            isolated to
                                                            `petasos-artemis`.

  **Energeia**      Task processing       Calliope, Themis, Activity execution
  (`energeia/`)     (Ponos), Ergon        Hestia, Petasos   handles `Pragma`
                    activity units                          envelopes and FHIR
                    (Erga), Pathway                         `Task` lifecycle.
                    fulfilment management
                    (Praxis)                                

  **Pylai**         Interoperability      Calliope, Themis, Establishes
  (`pylai/`)        membrane and          Petasos, Hestia   standards-compliant
                    inbound/outbound                        ingress/egress
                    protocol gateways                       boundaries. External
                    (including MLLP and                     contracts must not
                    FHIR REST)                              expose
                                                            Harmonia-private
                                                            operational
                                                            semantics; egress
                                                            terminates Harmonia
                                                            management of the
                                                            emitted
                                                            representation.

  **Iris**          Presentation services Calliope, Themis  Strictly decoupled
  (`iris/`)         (iris-befe WildFly    API, Mneme        from authoritative
                    gateway,              client-facing     persistence/JPA.
                    iris-clinical,        contracts         Managed-information
                    iris-console,                           access must use
                    iris-administration                     defined
                    SPAs)                                   application-facing
                                                            interfaces; Iris must
                                                            not treat raw cache
                                                            or database access as
                                                            an alternative
                                                            persistence path.

  **Agora**         Collaboration        Calliope, Themis  Zero Ponos
  (`agora/`)        control and native   API, Petasos API, dependencies; Matrix
                    collaboration        Mnemosyne         DTO encapsulation;
                    information;         Operations        Themis default-deny
                    managed Room/Space                     governance; zero-PHI
                    intent                                 metadata.

  **Paradeigma**    Synthetic clinical    Production APIs   **Leaf / Simulation
  (`paradeigma/`)   simulation (EMR, LMS, (MLLP, FHIR REST, Only**. Production
                    PAS, RIS-PAC          Petasos API)      modules MUST NEVER
                    simulators, scenario                    depend on or import
                    engine)                                 Paradeigma.
  -------------------------------------------------------------------------------

Praxis defines Context, expected criteria and housekeeping for Pathway execution.
It is neither an orchestrator nor a choreographer. Energeia owns/manages Praxis
and Journey; Ponos owns governed execution. Energeia and Ponos are peer
application components: Praxis supplies the semantic/operational execution
envelope and does not structurally contain Ponos. The
[Digital Twin Behaviour DesignNote](enterprise-architecture/continuum/application/application-component/3f64d339648246e99e8866c8089f8960.md#normal-ergon-and-digital-twin-processing)
records the specialised one-Ergo Praxis pattern without changing module or
dependency boundaries.

------------------------------------------------------------------------

## 3. Derived Architectural Invariants and Guardrails

The following rules implement or protect the Architectural Axioms. They
are mandatory but subordinate to the axioms from which Harmonia's
architecture is derived.

### Invariant 1: Paradeigma Production Isolation

-   **Rule**: `Production Code -> Paradeigma` is strictly **forbidden**.
-   **Enforcement**:
    1.  No production POM may declare a `<dependency>` on any
        `net.fhirfactory.harmonia:paradeigma*` artifact.
    2.  No production Java class may import
        `net.fhirfactory.harmonia.paradeigma.*`.
    3.  No production class may include simulation flags
        (e.g. `paradeigmaMode`, `simulationMode`, `syntheticRequest`,
        `isParadeigmaGenerated`).

### Invariant 2: Petasos API Abstraction & Encapsulation

-   **Rule**: `petasos-api` contains pure Java abstractions (`Petasos`,
    `PetasosProducer`, `PetasosConsumer`, `PetasosMessage`,
    `PetasosDestination`).
-   **Enforcement**:
    1.  Zero `org.apache.activemq..`, `jakarta.jms..`, or `javax.jms..`
        classes may be exposed in or imported by `petasos-api`.
    2.  Message payloads in Petasos are treated as opaque binary/text
        streams (`byte[]` / `String`). Petasos never parses HL7 or FHIR
        business content.

### Invariant 3: Iris Presentation Decoupling

-   **Rule**: The Iris presentation tier (`iris-befe` and Vue 3 SPAs)
    must remain presentation-only and decoupled from internal databases.
-   **Enforcement**:
    1.  Iris modules must not depend on or import JPA/Hibernate
        (`jakarta.persistence..`, `org.hibernate..`), PostgreSQL drivers
        (`org.postgresql..`), or server-side JPA (`ca.uhn.fhir.jpa..`).
    2.  `iris-administration` is a Vue 3 SPA consuming FHIR REST
        endpoints (`/fhir/r5/Practitioner`, etc.). It must not implement
        Provider Registry database storage, authoritative validation
        state machines, or referential integrity rules.
    3.  Server-side Provider Registry governance is owned exclusively by
        `mnemosyne-clinical`, `energeia-erga`, and `themis-core`.

### Invariant 4: Ingress Dual-Write Safety (REC-001)

-   **Rule**: Inbound gateways (`pylai-mllp-in`) must guarantee
    end-to-end downstream message acceptance before returning an `AA`
    (Application Accept) ACK to the upstream sender.
-   **Enforcement**:
    1.  If downstream Petasos queue publishing
        (`taskEventProducerService.sendTaskEvent(...)`) or cache write
        fails, the exception must NOT be swallowed.
    2.  The failure MUST trigger an `AE` (Application Error) NACK
        response back over MLLP to prompt upstream sender retry.

### Invariant 5: Destination Fan-Out State Tracking (REC-002)

-   **Rule**: Parent workflow tasks in Mnemosyne and Pragma envelopes
    must track granular sub-status per fan-out destination.
-   **Enforcement**:
    1.  `AdtDistributionErgon` records destination checkpoints
        (`FANOUT_DISPATCH_INITIATED`, `destinationQueue`,
        `status=QUEUED`) in the `Pragma`.
    2.  `OutboundTaskResourceBuilder` updates `Task.output` with
        structured `http://example.org/hie/destination-delivery-status`
        extensions capturing `destinationId`, `status`, `ackCode`, and
        timestamps upon delivery.

### Invariant 6: Default-Deny Security Governance (Themis)

-   **Rule**: All governed ingress, processing and state-changing
    operations must execute within an established security context and
    evaluate authorization through Themis.
-   **Enforcement**:
    1.  Unauthenticated or unauthorized requests must default to `DENY`
        (`ThemisDecision.DENY`).
    2.  Security context propagation must use the canonical immutable
        `ThemisSecurityContext` (or an explicitly defined transport
        representation of that context); callers must not establish
        authority through caller-controlled resource attributes or FHIR
        tags.
    3.  Security context is operational context and must not
        automatically become persisted resource content.
    4.  Security-significant evidence must be recorded through the
        Harmonia audit/evidence boundary (Kleio) according to policy,
        without logging unmasked PHI.

### Invariant 7: Zero-PHI Diagnostic Logging

-   **Rule**: Protected Health Information (PHI) must never be emitted
    into non-clinical log streams.
-   **Enforcement**:
    1.  Construct structured operational LogEvents from explicitly
        permitted, contextually safe fields and representations. Exclude
        patient-identifying information, including MRNs, clinical payloads,
        arbitrary object rendering, and unchecked exception and diagnostic
        context content. Apply the rule across all severity levels and
        operating conditions.
    2.  Enforce independent PHI exclusion at console output, distributed
        admission, Log-Central acceptance and governed disclosure.
        Sanitisation and validation supplement safe construction.
        Failed checks suppress unsafe or unchecked content without
        unsafe fallback or diagnostic echo.

See [LoggingPrivacyConformance](enterprise-architecture/continuum/strategy/capability/feature/59773e0223744e3e8f90facd34b30d26.md)
for the governing capability contract.

### Invariant 8: Mneme / Mnemosyne State Separation

-   **Rule**: Mneme manages active distributed use of managed
    information; Mnemosyne alone establishes authoritative durable
    state.
-   **Enforcement**:
    1.  Application and presentation code must not use Mnemosyne
        database/JPA access as an application-facing information-access
        mechanism.
    2.  Loss of Mneme must not silently promote process-local or cached
        state to authoritative state.
    3.  Loss of Mnemosyne must not cause Mneme to treat active cache
        state as authoritative durable state.
    4.  Ungoverned raw cache mutation must not be exposed as an
        alternative application path for Harmonia-managed information.

### Invariant 9: External Interoperability Boundary

-   **Rule**: Standards govern Harmonia's external contracts;
    Harmonia-private operational semantics remain internal.
-   **Enforcement**:
    1.  Pylai must construct externally publishable representations
        without destructively altering the internally managed
        representation.
    2.  External publication must be fail-closed: only information and
        extensions permitted by the applicable interoperability contract
        may be emitted.
    3.  Harmonia-private cache, persistence, authority, governance,
        security-context and distributed-concurrency metadata must not
        be exposed merely because it exists internally.
    4.  Egress terminates Harmonia management of the emitted
        representation; retained provenance or audit evidence does not
        extend operational control beyond the boundary.

### Invariant 10: Agora Collaboration & Matrix Isolation

-   **Rule**: Agora makes Matrix a Harmonia collaboration capability; it
    does NOT make Matrix the Harmonia architecture.
-   **Enforcement**:
    1.  **Ponos Decoupling**: Direct dependency from Agora to Ponos
        (`net.fhirfactory.harmonia.energeia.ponos..`) is strictly
        forbidden. Agora coordinates with workflows exclusively via
        Petasos queues (`petasos.queue.agora.*`).
    2.  **Matrix DTO Encapsulation**: Matrix protocol structures
        (Client-Server and Synapse Admin DTOs) must be encapsulated in
        `agora-matrix`. Raw Matrix types must never leak into other
        Harmonia modules.
    3.  **Themis Default-Deny Authorization**: Every room creation,
        invite, join, or kick operation must be gated by Themis policy
        evaluation (`themisAuthorizer.evaluate(...)`).
    4.  **Zero-PHI Room Metadata**: Room aliases, Space names, and
        topics must never include patient names, DOB, MRN, or clinical
        details (use opaque UUIDs).

------------------------------------------------------------------------

## 4. Architecture Verification

Apply the [Architecture Review Praxis](enterprise-architecture/governance/architecture-review-praxis.md)
and the applicable [Software Development Praxis](enterprise-architecture/governance/software-development-praxis.md).
Use verification appropriate to the change and its governing contracts. Record
missing required verification for Solution Architect disposition. Establish new
structural tests through authorised backlog items.

-   Architecture and integration tests SHOULD enforce Mneme/Mnemosyne
    separation and the Pylai external-publication boundary as concrete
    testable consequences of AX-05 and AX-13. New test classes should be
    named for the invariant they enforce rather than for a transient
    implementation mechanism.

------------------------------------------------------------------------

## 5. Execution & Build Commands

-   **Run Agora Subsystem Tests**:

    ``` bash
    mvn test -pl agora/agora-service -am
    ```

-   **Run Inbound MLLP Gateway Tests (REC-001)**:

    ``` bash
    mvn test -pl pylai/pylai-mllp-in -am
    ```

-   **Run Ergon Activity & Outbound Gateway Tests (REC-002)**:

    ``` bash
    mvn test -pl energeia/erga,pylai/pylai-mllp-out -am
    ```

-   **Run Full Repository Test Suite**:

    ``` bash
    mvn test
    ```

### 5.1 Bounded Command, Test and Verification Execution

Commands, tests, builds, container operations, health checks and verification activities MUST NOT be allowed to wait indefinitely. An agent MUST use bounded waiting and MUST recover control when an operation ceases to make meaningful progress.

#### Execution rules

1. Before starting a potentially blocking operation, the agent SHOULD establish a reasonable expected completion or progress interval from the command type, prior runs, test configuration or current runtime context.
2. Ordinary unit tests, architecture tests and focused Maven test invocations SHOULD normally be treated as suspicious when they produce no meaningful progress for approximately **2 minutes**.
3. Integration tests, container startup, dependency resolution, image build/pull, distributed verification and full-repository builds MAY require longer. They MUST nevertheless have a bounded wait appropriate to the operation and SHOULD normally be investigated after approximately **5 minutes without meaningful progress**, unless repository evidence establishes that a longer interval is expected.
4. A single command or verification activity MUST NOT consume more than approximately **10 minutes without meaningful progress** unless the task explicitly requires a known long-running operation and the reason for continuing is reported.
5. Meaningful progress means observable evidence that the operation is advancing, such as new test completion, build phases, dependency activity, container state transition, application startup milestones, health-state changes or relevant log output. Repeated identical output, an unchanged spinner, an open process with no relevant output, or repeated polling with no state change is NOT meaningful progress.
6. When the applicable no-progress interval is exceeded, the agent MUST regain control: inspect available process/test/container state, capture relevant output, and terminate or time out the stalled operation where safe. The agent MUST NOT simply continue waiting.
7. If termination could destroy material state needed to diagnose an authoritative mutation, persistence operation or distributed outcome, the agent MUST preserve AX-15 uncertainty semantics: capture evidence and report the operation as unresolved rather than assuming success or failure.
8. A timed-out or stalled command MUST be reported as **TIMEOUT** or **STALLED**. It MUST NOT be reported as PASS or FAIL unless that semantic result was independently established.
9. The agent MUST distinguish an implementation/test failure from a harness, environment, dependency, deadlock, blocking-resource or command-invocation problem before changing production code.
10. A stalled command MUST NOT be repeatedly rerun unchanged. Before retrying, the agent MUST identify a concrete reason to expect a different outcome, such as correcting configuration, releasing a blocked resource, narrowing the test, increasing an evidenced insufficient timeout, or obtaining additional diagnostics.
11. Where practical, agents SHOULD prefer command-level or test-framework timeout mechanisms so that control returns automatically rather than relying solely on observation. Timeout values MUST remain appropriate to the operation and MUST NOT be inflated merely to avoid diagnosing a stall.
12. If a required verification cannot complete within a reasonable bounded period, the agent MUST stop the affected implementation step and report: the command, elapsed/no-progress interval, last meaningful progress, captured diagnostics, termination action, known state, unresolved uncertainty and recommended next diagnostic action.

#### Result semantics

The following outcomes are distinct and MUST NOT be collapsed:

- **PASS** — the required behaviour was positively established.
- **FAIL** — the required behaviour was executed and a failure was positively established.
- **TIMEOUT** — the allowed execution/wait period expired before completion was established.
- **STALLED** — the operation remained active but ceased to demonstrate meaningful progress.
- **UNRESOLVED** — available evidence is insufficient to determine the semantic outcome safely.

A timeout or stall is diagnostic evidence, not proof that the implementation is incorrect.

> **Wait long enough to establish expected behaviour; never wait indefinitely. Unknown or stalled is a result to investigate, not a reason to keep waiting.**

## 6. Junie Plans, Reports and Implementation Sequencing

Files under `.junie/plans/` and `.junie/reports/` are working and historical
execution artefacts. They are NOT sources of architectural authority.

For architecture-related planning, reporting or execution, Junie MUST apply
[Architecture Change Provenance](enterprise-architecture/governance/architecture-change-provenance.md),
the same normative contract used by Codex. Plans and completion reports do not
define a separate provenance policy or an additional architectural-evidence
component. Any architectural meaning incorporated from them requires the
reconciliation and authorisation governed by that contract and section 1.2.

### 6.1 Authority hierarchy

A Junie plan MUST be interpreted against, in order of authority:

1. The canonical Continuum Principles linked from `enterprise-architecture/governance/architectural-axioms.md` (navigation and governance context)
2. this `AGENTS.md`
3. applicable accepted Architecture Decision Records
4. applicable requirements and design contracts
5. `enterprise-architecture/implementation/harmonia-convergence-runtime-integration-plan.md` for
   convergence/runtime implementation sequencing
6. the task-specific Junie plan

The convergence/runtime implementation plan is authoritative for the **order
and scope of implementation activities**, but it does not override the
Architectural Axioms, this `AGENTS.md`, accepted ADRs, or applicable design
contracts.

Where an existing Junie plan or report conflicts with a higher-authority
source, the higher-authority source prevails.

Historical plans and reports MUST NOT be used as evidence that an
architectural pattern remains valid merely because it was previously
implemented, proposed, or approved.

Before executing a material architectural plan, Junie MUST identify the
applicable Architectural Axioms and report any conflict between the proposed
work, the existing implementation, and those axioms.

### 6.2 Master convergence and runtime implementation plan

The repository-wide master implementation sequence for the current Harmonia
convergence and runtime-integration programme is:

    enterprise-architecture/implementation/harmonia-convergence-runtime-integration-plan.md

Junie MUST consult that document before planning or implementing work that
falls within the convergence/runtime programme.

The master plan combines the previously separate architecture-convergence and
Docker/runtime/deployment activity streams into one ordered programme:

1. Stable Docker Runtime Baseline
2. Distributed Authoritative Path
3. Governed Access
4. Application Migration
5. Authoritative Search
6. MicroK8s Runtime
7. Remaining Convergence Findings
8. Convergence Closure

For work governed by that plan, Junie MUST:

1. identify the current milestone and exact step before proposing changes;
2. inspect the repository for evidence of the current implementation state;
3. preserve accepted outcomes from completed milestones and steps;
4. implement only the smallest bounded change required by the current step;
5. add focused verification/conformance evidence appropriate to that step;
6. report discovered prerequisites, conflicts or missing architectural
   decisions rather than silently inventing a solution;
7. stop at the defined step boundary; and
8. NOT commence a later step or milestone without explicit instruction or
   approval.

The operating principle is:

> **One plan. One current milestone. One next step.**

### 6.3 Scope discipline

A future milestone MUST NOT be used to justify speculative implementation in
the current milestone.

In particular, unless the current approved step explicitly requires it, Junie
MUST NOT:

- introduce MicroK8s concerns before the Docker/component topology is stable;
- implement authoritative search while completing authoritative point access;
- migrate application consumers before governed access is production-ready;
- invent transport authentication inside application code;
- treat Mneme/Infinispan active-state content as authoritative persistence;
- expose Mnemosyne persistence implementation as an application-access path;
- introduce physical DELETE as managed-information lifecycle semantics;
- introduce a new runtime service, protocol, process or network boundary
  without explicit architectural justification; or
- opportunistically fix unrelated MAT findings while executing a bounded
  convergence step.

If work in the current step reveals a prerequisite belonging to another step,
Junie MUST report it and stop where necessary rather than silently broadening
scope.

### 6.4 Step completion and plan maintenance

A convergence/runtime step is not complete merely because code compiles.

The completion report SHOULD identify:

- milestone and step;
- implementation changes;
- architectural invariants affected;
- tests and verification actually executed;
- exact material test results;
- unresolved deployment or operational prerequisites;
- conformance impact, where applicable; and
- confirmation that later-step work was not commenced.

When a step completes, the master implementation plan SHOULD be updated to
record its status, material outcome, current milestone, and next step.

Material changes to the sequence or milestone intent MUST be explicit and
reviewed before subsequent implementation proceeds. Junie MUST NOT rewrite
historical milestone intent merely to make later implementation appear to have
followed the plan.

## Software Development Assignments

Load and follow the [Software Development Praxis](enterprise-architecture/governance/software-development-praxis.md)
for implementation assignments and implementation review. `enterprise-architecture/backlog/` is the
single location for human- and agent-authored Backlog Items; use the governed
minimum structure/template, not the historical sample. Items specify work and
may propose architecture changes subject to established governance, ADD and HCRL;
they supply neither implementation nor architectural authority. Formal software
Tasks reference their applicable items/revisions and add execution instructions,
rather than duplicate complete specifications. Implementation Reports and HCRLs
identify those items and acceptance-criteria/conformance evidence.

Use Software Development Praxis §2 to establish the full candidate scope.
Harmonia Software remains solution-wide. Verify production isolation and
dependency preservation for Paradeigma. Apply Software Development Praxis §6
to deficiency attribution, acceptance impact and required dispositions.
Before submission, perform applicable
component/unit tests, solution-wide regression and integration tests, and relevant
architectural/implementation-conformance checks. Record actual commands, scope,
environment, outcomes and failures. Missing/failed/unexecuted verification requires
explicit reporting; incomplete required tests need Solution Architect disposition,
not an assumed pass. Component versions do not establish accepted Harmonia baselines.

A bounded authorised
assignment delegates ordinary engineering, testing, documentation, in-scope review
corrections and evidence production. Do not seek repeated approval for those
choices. Escalate genuine architectural decisions, material scope changes and
unresolved authority conflicts. Agents may submit exact candidates and HCRLs,
but cannot accept their own implementation. Retain the common Task/Report model
at the explicitly established Architecture or implementation target/iteration; no
additional per-command, per-test or provenance-maintenance task loop is required.

## Maintained engineering specifications

The [Software Development Praxis](enterprise-architecture/governance/software-development-praxis.md#engineering-artefact-locations)
defines the authoritative Backlog, implementation and maintained Test Plan locations.
Use the [System Test Plan](enterprise-architecture/testing/plans/system-test-plan.md)
to navigate verification obligations. Record candidate Test Reports and execution
evidence in their HCRL iteration. Preserve evidence needed to substantiate each
formal software release against that release. Apply the Software Development
Praxis to superseded engineering material. The intended publication destination is
`docs/`. Existing publications, design evidence and the canonical
Architecture Continuum follow their established locations.

## Harmonia Implementation Standards

The normative implementation standard for Harmonia is:

[Harmonia Implementation Guide]
(enterprise-architecture/implementation/Harmonia-Implementation-Guide-Philosophy.md)

All software implementation and implementation-review
activities MUST comply with this guide.

The guide establishes three foundational requirements:

1. Harmonia is an educational software engineering
   and software architecture project.
2. Defensive programming and meaningful unhappy-path
   support are mandatory, following Harmonia's
   95/5 engineering philosophy.
3. Classes and significant methods MUST contain
   sufficient documentation for a newcomer to
   understand their responsibilities, implementation
   logic and failure behaviour.

Implementation agents MUST read the guide before
undertaking substantive source-code development.

Passing compilation or automated tests is not, by
itself, sufficient evidence of conformance.

Implementation reports MUST address:
- Functional correctness.
- Defensive programming and unhappy-path handling.
- Educational documentation quality.
- Applicable test evidence.
- Known limitations and unsupported conditions.

These requirements supplement the Architecture
Continuum and existing governance obligations.
They do not authorise architectural changes.

## Backlog Item Preparation

Preparation or maintenance of a Backlog Item under enterprise-architecture/backlog/ is a work-planning activity, not inherently an Architecture Continuum change or software implementation activity.

All AI agents, including Codex, Junie and Claude, SHALL follow the Backlog Item preparation instructions in enterprise-architecture/backlog/AGENTS.md and the accepted structure in enterprise-architecture/backlog/backlog-item-template.md.

When specifically assigned to prepare a Backlog Item, agents SHALL:

* Use the requested objective, relevant accepted Architecture Continuum elements, existing codebase and available engineering evidence.

* Exercise independent engineering judgement and conduct only proportionate investigation.

* Produce a bounded Backlog Item containing expected activities, outcomes and verifiable acceptance criteria.

* Identify architectural discrepancies as observations or dependencies without independently initiating architectural resolution.

Backlog Item preparation alone SHALL NOT trigger Architecture Review Praxis, Software Development Praxis execution procedures, ADD, HCRL, formal AI-agent Task/Report provenance, release allocation or publication.

These exclusions apply only to ordinary Backlog Item preparation. They do not override an explicit assignment or binding repository governance. If existing mandatory governance conflicts with this instruction, report the conflict rather than silently bypassing it.

Agents SHALL NOT initiate implementation, modify production code, commit or push unless separately authorised.

Subsequent software implementation and architectural modifications remain subject to their applicable governance.
