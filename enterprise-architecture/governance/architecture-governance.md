<!-- Copyright (c) 2026 Mark Hunter. SPDX-License-Identifier: GPL-3.0-or-later -->

# Harmonia Architecture Governance

## Authority and adoption

This is the maintained common Architecture Review and HCRL governance contract.
It implements the Solution Architect dispositions in
[HCRL 1.1.2 iteration 002](../design/review/1.1.2/hcrl-1.1.2-002.pending.md),
authorised for application on 2026-10-21. Its adoption transition is
**RAD-1.1.1 → RAD-1.1.2**. Incorporation facts and the Solution Architect's
2026-10-21 confirmation, “result confirmed - complete”, are recorded in the
[completed HCRL](../design/register/1.1.2/hcrl-1.1.2-003.complete.md).
Architectural acceptance of the decisions, application and confirmation of the
actual result remain distinct.

The Solution Architect's [reviewed HCRL 1.1.3 iteration 001](../design/review/1.1.3/hcrl-1.1.3-001.pending.md)
and subsequent Apply instruction extend this contract with required formal
AI-agent Task/Report execution provenance and the common
[Architecture Review Praxis](architecture-review-praxis.md). Application facts
for RAD-1.1.2 → RAD-1.1.3 are recorded in
[pending iteration 002](../design/review/1.1.3/hcrl-1.1.3-002.pending.md).
The Solution Architect's [reviewed iteration 003](../design/review/1.1.3/hcrl-1.1.3-003.pending.md),
DR-6/DR-7, clarifies the review/execution boundary and requires durable event
timestamps and timestamped filenames. [Application iteration 004](../design/review/1.1.3/hcrl-1.1.3-004.pending.md)
records the corrections and then-unresolved temporal provenance. Its updated
Solution Architect table DR-9 expressly clarifies DR-7: attributable system
instruction-entry and completed-Report-emission timestamps are the governed
issuance/production events. Subsequent Report amendments preserve original
production time. [Application iteration 005](../design/review/1.1.3/hcrl-1.1.3-005.pending.md)
records recovery of the three times and filename mappings; final Solution
Architect confirmation of that incorporated result was supplied on 2026-10-21:
“result confirmed. Complete!” The [completed HCRL iteration 005](../design/register/1.1.3/hcrl-1.1.3-005.complete.md)
is the authoritative semantic record for RAD-1.1.2 → RAD-1.1.3. Completion belongs
to the same accepted change set and consumes no additional release.

The operative 004 Task recorded in [HCRL 1.1.4 iteration 004](../design/review/1.1.4/hcrl-1.1.4-004.pending.md)
authorises prospective implementation of the iteration-scoped evidence model
[demonstrated by 003](../design/review/1.1.4/hcrl-1.1.4-003.pending.md), DR-13/DR-14.
The rules below supersede the earlier execution-only Task/Report scope and
release-level placement from 004, preserving historical truth, attributable
event-time rules and the Solution Architect's authority. 003 demonstrated the
structure; 004 governs it prospectively. Substantive migration/adjudication
remains reserved for 005.
Mark Hunter, Solution Architect, subsequently confirmed the bounded 004 result
on 2026-10-21: “result confirmed, complete!” The [completed HCRL 004](../design/register/1.1.4/hcrl-1.1.4-004.complete.md)
records that confirmation with its attributable event and explicit migration
deferrals. Completion consumes no additional release; the substantive migration
remains reserved for 005.

The [Architectural Axioms](architectural-axioms.md)
remain the highest architectural authority. This contract applies AX-04, AX-08,
AX-09, AX-14, AX-15 and AX-17: machinery supplies evidence, meaningful decisions
are preserved, working material serves its purpose, significant distinctions and
uncertainty remain explicit, and implementation cannot invent authority.
No axiom, runtime responsibility or native modelling semantics is changed.

[Architecture Change Provenance](architecture-change-provenance.md) is the single
representation-neutral transition-evidence contract. The
[release policy](architecture-release-policy.md)
and root [release authority](../../architecture-release.json) continue to control
allocation. Specialised contracts retain their specialised purpose, subject to
these common review and provenance rules.

## Software-development specialisation

The [Software Development Praxis](software-development-praxis.md) specialises this
common lifecycle for bounded implementation assignments, delegated engineering,
software acceptance and release. It establishes no competing review authority or
semantic decision log. Solution Architect confirmation remains mandatory.
Each transition SHALL identify one target key. Architecture uses numeric
`X.Y.Z`. Implementation releases use the following independently governed streams.

| Target key | Scope of the acceptance decision |
| --- | --- |
| `software-X.Y.Z` | Harmonia Software, the integrated Harmonia solution regardless of which modules changed |
| `paradeigma-X.Y.Z` | Paradeigma, the independently governed simulation and verification release with its declared scope and packaging |

Architecture, Harmonia Software and Paradeigma are the closed set of
recognised governance target kinds. Any additional release stream SHALL
require explicit architectural adjudication and an authorised normative
amendment. Arbitrary release prefixes, dynamically registered target kinds
and independently governed component releases SHALL NOT be permitted.

Use the existing strict numeric version grammar and exact lowercase prefixes.
The full key determines the review, register and evidence paths. Equal numeric
versions in different streams identify distinct transitions. Component build
identifiers confer no release standing. The same HCRL lifecycle, review authority
and provenance rules apply to all targets. Historical adoption accounts retain
their original scope. Implementation closure alone neither increments nor
publishes Architecture. An accepted change to normative governance still
requires its own Architecture transition.

The Software Development Praxis governs both implementation streams. Retain one
Backlog source at `enterprise-architecture/backlog/`. Items specify work and
confer neither Continuum standing nor implementation authority. Each HCRL
decides only its named target. Preserving or exercising a dependency leaves
its acceptance standing unchanged.

**Pre-0.1.0 engineering evolution.** Before Harmonia Software 0.1.0, Harmonia has no legacy operational population. Within authorised work, an accepted strategy may replace superseded architectural descriptions, implementations, test specifications and other engineering artefacts in full. They may be removed or regenerated. Their prior existence alone creates no continuing requirement. Do not investigate historical compatibility, design legacy support, plan migration or coexistence, or incrementally reconcile obsolete constructs solely on that basis.

Preserve attributable decisions, formal provenance, applicable acceptance and verification evidence, historical releases and all material required to substantiate them. Preserve current security requirements, applicable external standards and explicitly retained obligations. Establish a coherent current architecture, implement it and verify the integrated solution against current requirements.

## Architectural decision authority

The Architecture Review Board (ARB) is the collaborative architectural review and
adjudication forum. Mark Hunter, as Solution Architect, holds final architectural
decision and acceptance authority. Use **Solution Architect Disposition** for the
operative architectural decision; ARB participation does not imply an independent
Board approval mechanism.

ChatGPT acts as architecture peer/reviewer and may challenge, recommend, concur
or dissent, but cannot independently approve. Codex, Junie and other agents may
submit, analyse and implement authorised work, but cannot approve architecture or
self-declare architectural closure. Material peer disagreement may be retained
where useful. Consensus is desirable, not required. There is no voting, quorum
or majority mechanism. Delegation of Solution Architect authority requires a
separate explicit governance decision.

## Governance enforcement and fail-closed authority

Harmonia governance is fail-closed. An instruction, request or task that omits,
contradicts, bypasses or would require departure from an applicable governed
process does not itself authorise that departure.

Anyone performing or directing Harmonia work, including ChatGPT, Codex, Junie
and other agents, SHALL apply the governance, Praxis, architectural authority
and decision requirements applicable to the activity. Where a requested activity
conflicts with those requirements, or sufficient authority to proceed cannot be
established, the affected activity SHALL stop before the conflicting or
unauthorised action is performed.

The conflict, missing authority or required departure SHALL be identified and
presented for explicit Solution Architect disposition. Silence, omission,
urgency, convenience, prior practice, successful tooling, task wording or the
identity of the requester SHALL NOT be interpreted as authority to bypass or
weaken an applicable governance requirement.

An explicit Solution Architect disposition MAY authorise a bounded departure
where appropriate. The departure, its scope, conditions and resulting activity
SHALL remain subject to the applicable Architecture Review, HCRL and provenance
requirements.

This rule does not require work to stop merely because an uncertainty exists.
Work MAY continue within clearly authorised and non-conflicting scope while the
affected matter remains unresolved, provided doing so cannot prejudge, obscure
or circumvent the required disposition.

## Review coverage and candidate judgement

Every Harmonia change SHALL receive Architecture Review, including architecture,
features, backlog, implementation, bugs, patches and refactoring. A change's label
does not exempt it or itself reduce the Praxis. The
[Architecture Review Praxis](architecture-review-praxis.md) applies to every
change. The extent of review activity and evidence SHALL be proportionate to the
scope, complexity, uncertainty and architectural materiality identified through
review. Review does not imply material architectural effect.
Submitters use architectural judgement to distinguish material matters from
minutiae/non-material implementation change; ARB/SA adjudicates that assessment.

The governance lifecycle for every change is finite and terminates cleanly:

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

Provenance records describe the governed activity, not the mechanical production history of the provenance records themselves.
Mechanical creation, completion, cross-referencing, formatting, timestamp synchronization, or verification of Task, Report, HCRL, or associated governance records for an already-authorised activity within an existing provenance boundary constitutes provenance maintenance and SHALL NOT recursively instantiate a new Task, Report or HCRL iteration.
If a new material architectural issue is discovered while completing provenance, execution SHALL halt on the affected matter and surface the finding for Solution Architect adjudication under fail-closed governance (AX-17).

Submit useful candidates and state uncertainty rather than withhold a potentially
material matter because classification or interpretation is incomplete. Explain
the proposed meaning, relevant authority, evidence and consequences sufficiently
for adjudication. ARB corrections become precedent for better judgement; learning
never delegates architectural authority. No additional compulsory knowledge
schema is established by this contract.

Anyone authorised to implement Harmonia is expected to recognise when the work
changes, contradicts, extends, clarifies or otherwise materially affects
architectural intent. Such discoveries SHALL be surfaced through HCRL for ARB
adjudication. Implementation is a legitimate discovery mechanism, not independent
architectural authorisation. Ordinary detail without architectural effect needs
normal HCRL/minutiae review, without separate material treatment.

For substantive AI-agent activity associated with an HCRL iteration, formal Task
Details and corresponding Reports SHALL be retained at that iteration's governed
locations below, with authoritative issuance/production timestamps and sortable
UTC filename prefixes derived from those events, under
[Architecture Change Provenance](architecture-change-provenance.md#ai-agent-activity-provenance).
This includes investigation, analysis, review, candidate/pending-HCRL preparation
or revision, corrective work, application and verification. The iteration is the
provenance boundary; review and authorised execution use one evidence model.
Retention is required irrespective of architectural materiality. Supporting
provenance normally receives Minutiae treatment; substantive meaning belongs in
its applicable DR. Retention does not extend to every interaction or intermediate
artefact merely because it existed.

Apply the provenance contract's normative distinction between
[working material, evidence and HCRL](architecture-change-provenance.md#working-material-evidence-and-hcrl).
Transient working material is discardable when its purpose ends. Durable mappings,
reference inventories, checks and similar outputs are evidence when they materially
support, explain, reproduce or verify the iteration's governed activity. HCRL
retains semantic decisions/conclusions and sufficient traceability references;
it SHALL NOT become the Architecture Review working document, an evidence-file
manifest or a substitute for detailed supporting evidence.

Git is authoritative for source-code history. Do not reproduce implementation
source as architectural evidence merely for historical completeness. A bounded
code exemplar may be retained where it materially explains a decision, principle,
pattern, constraint or design.

## HCRL as the common Decision Review Log

HCRL SHALL be the single authoritative semantic change/review record for each
governed Architecture or implementation release transition. A completed HCRL records
the authorised semantic transition from its identified predecessor to its resulting
release, with software conformance tied to explicit accepted architectural authority.
It governs that transition, not every intermediate edit or processing event.
A transition without material architectural effect still receives appropriate
review, including the bounded Minutiae mechanism where applicable.

Specialised review mechanisms remain authoritative for their discovery, analysis,
validation and presentation purposes. They produce relevant review material into
HCRL, without competing final acceptance records. Material findings requiring
adjudication SHALL be represented in the applicable Decision Review. Minor detail
may be represented as minutiae/supporting evidence. Preserve useful specialised
review/CR references, instructions and validation distinctions.

The beginning of each HCRL SHALL contain one Decision Review table with columns:

```text
Decision Review | Subject | Solution Architect Disposition | Comment
```

Number top-level matters `DR-1` through `DR-X`, each with a corresponding
`## DR-1 — <Subject>` section. Describe the matter with sufficient context and
detail for ARB adjudication. Independently adjudicable subordinate matters may use
one level, such as `DR-4.01`, with corresponding subordinate sections. No further
Decision Review nesting is permitted; a matter needing deeper decomposition
becomes another top-level DR.

Do not create parallel matter, knowledge, action, uncertainty or minutiae decision
taxonomies. Relevant proposals, uncertainties, consequences, evidence,
implementation implications, dependencies and provenance belong in their
applicable DR. Source adjudication labels may identify inputs; they do not become
another operating decision structure. DR references are scoped review references,
not canonical architectural identities.

Record the attributable Solution Architect disposition and comment against the
reviewed matter/content. Preserve material revisions and their reasons. Pending
fields, submitter classification, elapsed time, successful tooling and processing
outcomes supply no acceptance. Do not replace a recorded human disposition with
an agent-generated lifecycle status. Application remains bounded by the actual
decision, clarification, conditions, exclusions and dependencies.

The [HCRL template](templates/hcrl-template.pending.md) implements this structure;
its placeholders establish no decision or executable authority.

## Bounded Minutiae

Supporting/minor matters SHALL be disclosed as a bounded Minutiae group within
the Decision Review structure. Use one control for that group:

```text
Minutiae-Accepted: Yes | No
Comment: <Solution Architect / ARB comment>
```

Yes accepts the disclosed bounded group. No identifies required correction,
escalation or reclassification. Silence never means acceptance. Agent
classification does not supply architectural authority. An unambiguous recorded
Solution Architect acceptance of the identified group may be reflected in this
control with its source attribution; an agent must not enlarge the accepted scope.
Subsequent HCRL iterations incorporate adjudication and improve classification.
Do not use `ACCEPTED_WITHOUT_COMMENT` as a per-item disposition. The table entry
and group control describe the same decision, not separate approval mechanisms.

## Repository structure and migration boundary

The accepted repository structure is:

```text
enterprise-architecture/
├── continuum/                 <canonical Enterprise/Solution Architecture>
├── documentation/
│   ├── continuum-manifest/    <structural/catalogue publication>
│   └── continuum-rad/         <narrative LaTeX publication>
├── design/
│   ├── archimate/
│   ├── review/<target-key>/
│   ├── register/<target-key>/
│   └── evidence/<target-key>/<HCRL-iteration>/
│       ├── before/
│       │   └── ai-agent-tasks/<timestamp>-<task>.md
│       └── after/
│           └── ai-agent-reports/<timestamp>-<report>.md
├── governance/
├── backlog/                   <work specifications and acceptance criteria>
├── implementation/            <implementation specifications and guidance>
├── testing/
│   └── plans/                 <maintained system and subsystem Test Plans>
└── tooling/
```

The target key identifies the resulting Architecture or implementation release. `continuum/` contains the
governed Enterprise/Solution Architecture; Markdown is its representation format,
not its architectural taxonomy. The two publication locations hold derived
documentation outside canonical Continuum state. RAD-1.1.8's
[bounded documentation change](../design/register/1.1.8/hcrl-1.1.8-001.complete.md)
supplies the explicit relocation and narrative-publication authority; this changes
publication placement, not the governance framework or architectural taxonomy.
`design/` holds architecture design/change lifecycle material. The
existing ArchiMate strategy remains authoritative beneath `design/archimate/`;
restructuring does not authorise redesigning it.

Material not fully approved, including partially approved artefacts requiring
another iteration, belongs in `design/review/<target-key>/`. Confirmed accepted
artefacts/design records belong in `design/register/<target-key>/`. Partially
approved artefacts do not enter the register. Required evidence belongs in the
iteration-scoped before/after locations under the provenance contract.

`before/ai-agent-tasks/` and `after/ai-agent-reports/` beneath the corresponding
HCRL iteration retain formal substantive AI-agent Tasks and Reports. They
represent activity-input and activity-output roles, not assertions of presence
in predecessor/successor Git states or acceptance. The explicit target key and
HCRL iteration identify the boundary (for example `1.1.4/004`), independently of
agent/session or processing-run identity. Earlier evidence stays with its
originating iteration and is referenced where relevant by subsequent iterations.
Other purpose-selected evidence uses the same before/after structure. Empty
packages, universal archives, hashes or duplicate source copies are not required.
RAD-1.1.3 established execution-only records at release level; the common
iteration-scoped rule takes prospective effect in 1.1.4-004 after 003's bounded
demonstration/refactoring. No earlier record is rewritten to assert compliance.

Use `hcrl-<target-key>-<iteration>.pending.md` and
`hcrl-<target-key>-<iteration>.complete.md`. The completed HCRL belongs in the
register. Iterations are not releases or processing-run identities.

Adoption of this structure does not itself authorise repository migration.
Migration requires a separately established bounded source-to-destination mapping
and application authority preserving standing, identity, correspondence and
specialised semantics. Existing architecture, specialised contracts, machinery
and publications remain at their existing paths pending that work. This
installation creates the new common governance sources and reconciles current
references in place; it does not move the existing corpus or certify it as a
completed continuum.

The [engineering artefact locations](software-development-praxis.md#engineering-artefact-locations)
define the maintained engineering sources and distinguish them from executable
implementation and tests, candidate-specific Test Reports and acceptance records.
The intended publication destination is [docs/](../../docs/). Existing Continuum
publication paths remain governed by their specific publication contracts.
The [bounded reorganisation](../design/register/1.1.30/hcrl-1.1.30-001.complete.md)
records the accepted mapping and excluded historical materials.

## Governance and architectural knowledge

### RAD-1.1.5 authorised application

The Solution Architect's [operative element-continuum Task](../design/evidence/1.1.5/002/before/ai-agent-tasks/20261021T092725Z-establish-and-apply-element-continuum.md)
supplies the separately required migration authority. It rejects the 1.1.5-001
document-carrier strategy as a whole and requires applying the element model to
the real RAD corpus. The [representation contract](continuum-representation.md)
and [incorporation Praxis](continuum-incorporation-praxis.md) govern current
canonical Markdown resources. [HCRL 002](../design/review/1.1.5/hcrl-1.1.5-002.pending.md)
records actual incorporation, bounded source retirement and unresolved meaning.

Qualified Candidate, Proposed and historical elements may be represented under
that explicit migration authority while retaining their standing. Their presence
does not approve their assertions or accept the overall result. Pending decisions
remain in design/review; the completed register still requires Solution Architect
confirmation. The [individual Architectural Axioms](architectural-axioms.md)
retain highest authority. Original register sections remain unchanged history.

The preceding adoption account records its original migration deferral; this
application does not retrospectively change that account. Unretired source
authority remains applicable to its defined scope. The governed publication area
at `documentation/continuum-manifest/published/` (relocated in RAD-1.1.8) contains derived reading material, never
additional architectural elements or source identities.

### RAD-1.1.7 prospective baseline acceptance

Mark Hunter, Solution Architect, accepts historical HCRL 1.1.5-002 DR-5 and DR-6
through the [prospective 1.1.7 HCRL](../design/register/1.1.7/hcrl-1.1.7-001.complete.md).
The reconciled Architecture Continuum is the current canonical architectural
baseline and the RAD → Continuum transition is accepted as complete. The bounded
supporting Minutiae and retained formal evidence are accepted with no further
remediation required solely to close that transition.

This is a new **1.1.6 → 1.1.7** acceptance event. The original 1.1.5-002 pending
record/evidence and completed release history remain unchanged. Baseline acceptance
preserves individual element/assertion standing and all deliberately unresolved,
pending, historical and superseded material; it creates no residual resolution
or new canonical architectural content. The earlier migration/adoption accounts
above retain their historical scope.

### Continuing knowledge boundary

Governance machinery, rules and context belong in
`enterprise-architecture/governance/`. Durable governance knowledge SHALL NOT be
manufactured into ArchiMate architectural knowledge merely because it is durable.
There is no general requirement for governance material to have a corresponding
continuum entry or ArchiMate element.

For knowledge genuinely part of Enterprise/Solution Architecture, ArchiMate
together with governed Harmonia specialisations supplies native semantic classification. The
Enterprise Architecture Continuum SHALL align with the ArchiMate metamodel.
Specialisations reside within their governing native concept's structure.
Submitters propose applicable native-concept or governed-specialisation tags;
ARB may accept, reclassify or reject them. Accepted classification determines
native storage placement. The Solution Architect's bounded 1.1.10 organisation
Task authorises the Harmonia architectural navigation taxonomy described by the
[Continuum Representation](continuum-representation.md#architectural-organisation-and-native-storage).
The canonical Continuum owns that navigation; publications consume it. Navigation
does not establish native semantic relationships or alter classification/standing.
Agents SHALL NOT invent architectural types or
specialisations to accommodate content; a new type/specialisation itself needs
adjudication. The continuum and Archi model should provide corresponding
navigation over that governed architecture.

No independent documentation taxonomy or separate architectural-knowledge master
index is established. Domain13 does not become the EA master catalogue.
Architectural content ultimately follows what architectural thing it is, rather
than historical documentation convenience. Governance follows its governance
location. Existing specialised native-type and modelling semantics remain binding;
folder placement does not establish architectural relationships or identity.

## Completion, correction and pending provenance

HCRL becomes complete only when the Solution Architect confirms that it accurately
represents both the authorised change and the result actually incorporated.
Explicitly deferred/excluded matters do not prevent completion when their treatment
is recorded. Agents may report implementation and validation facts but cannot
confirm architectural closure.

A completed HCRL is immutable. A genuinely non-semantic correction may use an
attributable erratum; a material correction/change requires a subsequent governed
HCRL transition. Detailed erratum mechanics SHALL be established when an actual
requirement arises; no speculative carrier, procedure or machinery is installed.

Pending iterations preserve the HCRL review/adjudication lifecycle and SHALL be
retained while needed for active review and traceability. They are semantic review
records, not the Architecture Review working area. Transient analysis stays working
material; durable supporting outputs stay in the originating iteration's evidence.
The completed HCRL is the durable authoritative transition record. There is no requirement to retain every
superseded pending iteration indefinitely. Retention/disposal may be determined
pragmatically after completion provided required evidence and attributable
decision history are not lost. This does not authorise loss of needed recovery
material or unrelated processing cleanup.

## Prospective operation and release policy

HCRL governance applies prospectively from this adoption. No retrospective HCRL
reconstruction or historical reconciliation is required. The historical
1.0.10 → 1.1.0 pilot is outside this transition and SHALL NOT be investigated,
completed, cancelled or otherwise reconciled unless a future specific
architectural need requires it. No old evidence, frozen claim or unknown
correspondence is rewritten to imply retrospective compliance.

Accepted architectural and normative governance changes receive the Architecture
patch increment under the [release policy](architecture-release-policy.md).
Software-only changes receive their independent software identity under the
Software Development Praxis and do not increment architectural authority. Pending
iterations consume no releases; generation allocates none. Architecture major/minor
changes require an explicit governance decision. Recheck the immediate accepted predecessor before acceptance;
do not treat renaming an HCRL after baseline drift as renewed approval.
