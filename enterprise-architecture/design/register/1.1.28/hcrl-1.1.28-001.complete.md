<!-- Copyright (c) 2026 Mark Hunter. SPDX-License-Identifier: GPL-3.0-or-later -->

| Decision Review | Subject | Solution Architect Disposition | Comment |
| --- | --- | --- | --- |
| [DR-1](#dr-1) | Common Topic definition and runtime identity (R1) | ACCEPTED | The ordered qualified non-versioned path establishes runtime identity. Preserve independent identities and governed reference obligations. |
| [DR-2](#dr-2) | Common TopicMask definition and matching (R2) | ACCEPTED | Accept structural equality, positional and version-aware matching, exact and inclusive containment, and explicit universality. |
| [DR-3](#dr-3) | TopicIdentityStable Feature (E04.01.04.F01) | ACCEPTED | Preserve architectural element identity continuity independently of runtime path identity and retain governed reference-continuity requirements. |
| [DR-4](#dr-4) | IU and Store adapter correspondence and retained qualifications | ACCEPTED WITH QUALIFICATION | Accept the bounded correspondence. Defer IU qualifier vocabulary, specialised mappings and downstream integration to their respective backlog items. |
| [DR-5](#dr-5) | Retained Topic/TopicMask input locator | ACCEPTED | Authorise the exact two-path correction and record it in the Architecture transition that incorporates it. |
| [DR-6](#dr-6) | Architecture transition and standalone Naming prerequisites | ACCEPTED WITH QUALIFICATION | Accept the reconciliation as supporting work for Software 0.1.0. Standalone Naming may start before the Architecture releases when the recorded conditions are met. |
| [DR-7](#dr-7) | Bounded Minutiae | ACCEPTED WITH QUALIFICATION | `Minutiae-Accepted: Yes`. Preserve the original Task records and retain recovered events as supplementary evidence. |
| [DR-8](#dr-8) | Final.003 replacement ADD and retirement of superseded text | ACCEPTED | Accept the seven-element ADD, two association descriptions and eight scoped retirements. Approve the exact retained-source correction for the seven new locators. Final.003 governs where earlier implementation implications conflict. |
| [DR-9](#dr-9) | Pre-1.0.0 Software Development Praxis amendment | ACCEPTED | Incorporate the exact amendment under its own decision in the same Architecture 1.1.28 change set as DR-8. |
| [DR-10](#dr-10) | Final.003 transition sequence and verification | ACCEPTED WITH QUALIFICATION | Sequence 1.1.26 → 1.1.27 → 1.1.28. DR-5 was applied in 1.1.27. Stage 1 accepted with qualifications. Stage 2 allocation and publication verified. Final closure authorised and registered with recorded qualifications. |

# HCRL 1.1.28 / 001 — Topic and TopicMask Continuum reconciliation

**Status** · COMPLETE. The Solution Architect accepted the exact Stage 1
incorporation, Stage 2 allocation and publications with their recorded
qualifications, and authorised registration of HCRL 1.1.28/001. The
[root release authority][stage-2-release] records 1.1.28 with
[committed Architecture 1.1.27][committed-predecessor] as its predecessor.
[Final closure instruction][closure-confirmation] · [Closure receipt][closure-receipt]

**Final confirmation** · The Solution Architect's acceptance covers all ten
recorded dispositions and their qualifications. The [pending review][closure-pending]
is preserved byte for byte, with all stage-specific decision and validation
history. [Final validation][closure-validation] · [Publication inventory][stage-2-publications]

**Disposition correspondence** · The [Solution Architect’s supplied dispositions][dispositions]
govern DR-1–DR-5 and DR-7. The [revised instruction][dr6-task] governs DR-6.
The [disposition completion report][disposition-report] verifies the recorded result.
[Final.003][final-003] was accepted under the [design disposition][final-003-acceptance].
The [incorporation preparation Task][final-003-task] records approval of the
direction and pre-1.0.0 principle. The [operative Solution Architect
dispositions][final-003-dispositions] govern DR-8–DR-10.
The [retained-source instruction][retained-source-task] records the subsequent
disposition on DR-8 and DR-10 and the supplementary provenance treatment.
The [Stage 2 instruction][stage-2-task] records acceptance of the exact Stage 1
result with its qualifications and authorises Stage 2 allocation and publication.
The [final closure instruction][closure-confirmation] confirms the complete
Stage 1 and Stage 2 result and authorises its registration.

**Origin** · Accepted Architecture 1.1.26, Git `f1d3c4a896731e05c40b1f21e4bf1b96bdcf3adb`,
tree `1846199b36bbfb07c87746c1367c059698b7120d`, branch
`feature/BL-0003-Calliope-Topic-and-TopicMask`. Software development target
`0.1.0-SNAPSHOT`. The [foundation reset][reset] superseded exploratory software
candidates and preserved the qualified accepted design.

**Proposed target** · 1.1.28. At originating review, the accepted release was
1.1.26 and the target depended on separate closure of [1.1.27/002][archunit].
DR-6 records the conditions under which standalone Naming could begin ahead of
those releases.

**Original review basis · DR-1–DR-7** · The [issued Task][task], qualified accepted
[Final.001.001][design], [Software HCRL 004 DR-10][design-acceptance],
[007 finalisation provenance][finalisation] and [1.1.25 DR-3][predecessor-topic].
The [locator patch][locator] and [original Naming ADD][candidate] retain their
reviewed correspondence in that order against the origin. The original
DR-1–DR-7 wording and original verification describe that review.

**Accepted review basis · DR-8–DR-10** · The [replacement ADD][final-003-add]
follows the [locator repair][locator] in the reviewed isolation sequence. The
[Praxis amendment][coherence-praxis] has its own authority within the same
Architecture 1.1.28 change set. The [candidate review Report][final-003-report]
and [disposition Report][final-003-disposition-report] record the reviewed
correspondence and current replay. The [pre-disposition HCRL][disposition-preimage]
preserves the exact reviewed pending record. The [earlier HCRL preimage][hcrl-preimage]
and prior proposals retain their respective historical scope.

<a id="dr-1"></a>
## DR-1 — Common Topic definition and runtime identity (R1)

The 1.1.25 incorporated runtime UUID and mandatory sequence-number representation
conflict with the qualified accepted ordered path. Adopt the non-versioned ordered
qualifier/value path for identity, equality, hashing and ordering. Optional entry
versions carry independent meaning. The amendments cover immutable entries and
construction, literal ancestry, derived naming forms, strict escaping and parsing,
and ordered logical reconstruction. Explicit positions support construction and
carry no independent identity or required field in interchange. The runtime model
permits distinct qualified paths with the same unqualified name. Existing governed
registry-scope uniqueness rules, aliases and reference obligations remain in force
at their respective boundaries. The Topic DataObject and its representation retain
their existing identifiers. [Naming ADD patch][candidate] · [Final.001.001 §§1–3][design]

**Solution Architect disposition · ACCEPTED.** Accept the proposed common Topic
definition and its correspondence to the qualified Naming design. The ordered,
qualified, non-versioned path establishes runtime Topic identity. Preserve
the independent identities and obligations of architectural elements, InformationUnits
and governed references. Incorporation addresses R1's common-model contradiction.
Applicable reference or registry migration and changes to the uniqueness scope
require separate treatment. Registry service design and Topic instance allocation
remain outside this correspondence.

<a id="dr-2"></a>
## DR-2 — Common TopicMask definition and matching (R2)

Adopt the ordinary mask's structural equality over ordered qualifier/value and
optional version expressions and its containment flag. Retain exact-depth default,
trailing inclusive containment, full-field positional RE2/J evaluation and the
distinction between absent, present-empty and other version criteria. Explicit
universal masks have their own logical kind. The amendment covers builder
validation, escaped ordinary expressions, logical interchange, bounded evaluation
and fail-closed semantics. The TopicMask-to-Topic association describes the same
neutral selection responsibility. Update its description while retaining its native
type, identifier, direction, endpoints and original evidence. [Naming ADD patch][candidate] · [Final.001.001 §§4–7][design]

**Solution Architect disposition · ACCEPTED.** Accept the proposed TopicMask
definition and matching semantics. Preserve structural equality, positional matching,
optional version constraints, exact and inclusive containment, and explicit universal
matching. Exclude obsolete runtime UUID identity and historical exploratory
compatibility semantics. Incorporation addresses R2's common-model contradiction.
Existing governed selectors, where present, retain the requirement for exact or
inclusive criterion equivalence, established unrestricted intent, and evidence
against wider selection when migrated. Themis and the consuming Features retain
their decisions.

<a id="dr-3"></a>
## DR-3 — TopicIdentityStable Feature (E04.01.04.F01)

The accepted Feature says Topic identities survive rename and reclassification.
Its unqualified wording conflicts with Final.001.001 when applied to a changed
runtime Topic path. The [previous DR-3][prior-identity] records deferral of that
tension for a different assignment. The amendment preserves the Feature identity,
and scopes rename continuity to a governed architectural element that remains the
same. A changed qualified runtime path establishes a different runtime identity.
Existing governed historical references retain their explicit continuity treatment.
[TopicIdentityStable preimage][identity-feature] · [Naming ADD patch][candidate]

**Solution Architect disposition · ACCEPTED.** Accept the proposed clarification
of TopicIdentityStable. Architectural element identity continuity is independent
of runtime Topic identity. Changing a runtime Topic's qualified path establishes
a different runtime Topic identity. Preserve applicable governed reference-continuity
requirements.

<a id="dr-4"></a>
## DR-4 — IU and Store adapter correspondence and retained qualifications

The logical and conceptual IU definitions separately assert a Topic UUID. Update
both descriptions and the existing IU-to-Topic association to distinguish the
persistent IU UUID from its Topic's established unqualified designation and the
Topic's own qualified runtime identity. The exact qualified IU vocabulary and
boundary mappings remain deferred under R3. The Store adapter description refers
to dot-separated text evaluation. Point it to shared TopicMask evaluation over
structured Topics. Its capability registration, full-coverage and instance
selection obligations retain their existing scope. All other graph assertions and
ownership arrangements remain as recorded. [Naming ADD patch][candidate]

**Solution Architect disposition · ACCEPTED WITH QUALIFICATION.** Accept the
narrow IU and Store adapter correspondence changes. Preserve IU identity independence
and shared TopicMask selection semantics. Defer precise IU qualifier vocabularies,
specialised reference mappings and downstream integration decisions to their
appropriate backlog items. Functional service implementation and redesign remain
outside this reconciliation.

Preserve the other DR-10 qualifications. R4's identity-domain distinction is
represented here. The Foundation Reset removed the exploratory implementation's
compatibility obligations. Applicable governed persisted data, registry and alias
contracts remain subject to preservation or adjudicated migration. R5 keeps module
allocation, pinned RE2/J, release limits and the separate `themis-api` concern in
their governed scope. R6 keeps logging integration, bounded latency, reliability
and uncertain delivery open. Naming implementation, its behavioural evidence and
the other model increments require their own assignments. [Software DR-10 qualifications][design-acceptance] · [Software HCRL 009 DR-3][reset]

<a id="dr-5"></a>
## DR-5 — Retained Topic/TopicMask input locator

The live validator fails at the already missing `retainedAt` path ending in
`accepted-input/DRP-Topic-and-TopicMask.Final.001.000.md`. Both common elements
pin SHA-256 `1690ca87200db65d2254acfb5af68b7b960fb044934682b6ed89eb77ce9c5e40`.
The retained file with basename `DRP-Topic-and-TopicMask.Final.001.md` matches
that digest and the historical input inventory. The current source with suffix
`.001.000.md` is byte-identical and has its own separate source locator. The
correction changes the two `retainedAt` values only. It preserves the source
locators, selectors, digest, authority, retained bytes and historical records.
Canonical validation passes with the locator-only patch in isolation.
[Retained input][retained] · [Locator patch][locator] · [Prior reset qualification][reset-verification]

**Solution Architect disposition · ACCEPTED.** Authorise the precise two-path
locator correction. Preserve the verified digest, source evidence, historical
provenance and original architectural authority. Record the correction in the
Architecture transition that incorporates it. Preserve 1.1.27/002's existing
review and evidence.

**Final.003 candidate replay** · The accepted patch reproduces the locator-only
pass on the exact 1.1.26 source and supplies the replacement ADD's preimage.
The repair is still absent from the live Continuum. DR-10 retains the decision
on its application placement. [Current verification][final-003-report]

<a id="dr-6"></a>
## DR-6 — Architecture transition and standalone Naming prerequisites

**Solution Architect disposition · ACCEPTED WITH QUALIFICATION.** The Topic and
TopicMask Continuum reconciliation is accepted as supporting architectural work
for Software 0.1.0. Architecture 1.1.26 remains the accepted baseline. Preserve
the separately governed 1.1.27/002 amendment and the proposed 1.1.28/001
reconciliation. Incorporate architectural changes through the established
Architecture Change Review and release process. Architecture release identities
and Software 0.1.0 retain their independent standing. [Revised disposition][dr6-task]

**Standalone Naming implementation** may begin before completion and publication
of Architecture 1.1.27 and 1.1.28 when all five conditions are met.

1. The accepted Naming design establishes an unambiguous implementation contract.
2. The Solution Architect has accepted Backlog Item 0003.
3. Applicable implementation prerequisites and outstanding decisions have explicit dispositions.
4. Architectural discrepancies remain recorded and governed.
5. Software acceptance claims architectural conformance only to the extent the evidence establishes it.

The architectural reconciliation must be incorporated and verified before any
dependent acceptance requiring it. A bounded implementation assignment follows
the [Software Development Praxis][software-praxis].

The complete isolated candidate passes canonical validation for 6,563 elements
and 9,427 relationships. It preserves every canonical and Exchange identifier,
graph endpoint, navigation entry and all 1,304 authored Views. The candidate
Exchange passes offline XSD and reference checks and regenerates byte-identically.
Published model, reader and narrative material remains at 1.1.25 under the accepted
governance-only 1.1.26 transition. After authorised incorporation, regenerate the
root Manifest, Exchange, reader and narrative through the existing tools at the
authorised version. [Verification][verification] · [Architecture 1.1.26 publication scope][predecessor] · [Release policy][policy]

**Original candidate's remaining Architecture review and verification** · Before closing a dependent
transition, establish which authorised scope carries DR-5 or record the specific
verification treatment. Recheck the exact accepted predecessor and rerun applicable
checks before application. The current ArchUnit command executes zero tests on the
reset checkpoint. Its missing coverage remains open for explicit disposition or
treatment through the separately governed 1.1.27/002 amendment. The canonical
validation result establishes only its recorded scope. DR-10 records the corresponding
open decisions for the Final.003 candidate. [Disposition update report][dr6-report]

<a id="dr-7"></a>
## DR-7 — Bounded Minutiae

**Solution Architect disposition · ACCEPTED WITH QUALIFICATION.** The bounded
group comprises the [Task Detail][task], the [reconciliation Report][report],
and the supporting patch and verification evidence. The original Task issuance
timestamp and filename prefix remain **UNRESOLVED** under the recorded qualification.

```text
Minutiae-Accepted: Yes
Comment: The available Task, Report and verification provenance is accepted for this bounded reconciliation. The original Task issuance timestamp and filename prefix remain unresolved. Do not invent or reconstruct historical timestamps or identifiers.
```

**Supplementary provenance.** The Solution Architect directs retention of the
five recovered historical Task issuance events as supplementary evidence. The
original Task contents, filenames and review-time qualifications are preserved.
[Recovered events][historical-task-supplement] · [Operative instruction][retained-source-task]

<a id="dr-8"></a>
## DR-8 — Final.003 replacement ADD and retirement of superseded text

Use [Final.003][final-003] as the accepted R1/R2 design. Refine the existing Topic,
TopicMask, Calliope-Models, logical InformationUnit, conceptual Information Unit,
TopicIdentityStable Feature and Mnemosyne Adapter (Store) definitions in place.
Keep the common Topic's ordered qualified, version-independent runtime identity,
opaque optional versions, immutable construction and strict reconstruction. Adopt
explicit mask kinds, positional wildcard and version criteria, bounded numeric
comparisons and endpoint validation, strict interchange and safe failure outcomes.
Carry the supported Java surface, package containment and invocation-local
diagnostic boundary into the existing Calliope responsibility. The current design
requires pre-1.0.0 consumer coherence and supplies no superseded selector service.

The two association descriptions refine the existing TopicMask-to-Topic and
logical IU-to-Topic correspondence. The candidate preserves all element and
relationship identities, endpoints, directions, interfaces, dependency edges and
Views. The IU UUID remains an independent identity. The governed registry,
authority, IU vocabulary and specialised mappings retain their independently
established scope. Coherent refactoring applies to affected consumers at their
own interfaces. [Replacement ADD][final-003-add] · [Final.003 §7][final-003-boundaries]

The exact candidate replaces both earlier ADDs in the authorised application
sequence. It removes the temporary `namingReconciliation` marker and represents
design-source authority using existing scoped bindings and provenance. Retire the
eight identified passages from the affected current definitions. The live
committed preimages remain retrievable from Git. The current authoritative
replacement retains the governed InformationUnit's indivisibility and its
distinction from transactional atomicity, the active IU §§6.5.1–6.5.9
guardrails, and its metadata and representation responsibilities. Existing
registry and reference obligations and the Store adapter interfaces and
capability obligations retain their own authority.
[Retired-source correspondence][retirements] · [Earlier Final.003 proposal][earlier-final-003-add]

**Solution Architect disposition · ACCEPTED.** Accept the exact [replacement
ADD][final-003-add], SHA-256
`e92f13ff2a2945350f376a5854e9b225534ebe40b78e3ce21ccbd6d186034cc7`,
and its eight scoped retirements. The governing design source is
[the reviewed Final.003][retained-final-003], SHA-256
`3902908dbffec9b35c15f3d31bf05b9b3a3e885dabecc71780c51fe4d9886043`.
Final.003 supersedes conflicting implementation implications of DR-1–DR-4,
including RE2/J requirements and runtime Topic UUID assumptions. The original
dispositions remain as decision history. Preserve the established identities,
directions, endpoints, interfaces, dependencies, navigation, Views and
independently governed responsibilities. [Operative disposition][final-003-dispositions]

**Solution Architect source-integrity disposition · ACCEPTED.** Retain the
reviewed Final.003 bytes from Git `46a08484e5c824b870fecda59b943ba37a241e2b`
at the [accepted-input location][retained-final-003]. The retained copy matches
DR-8's SHA-256 `3902908dbffec9b35c15f3d31bf05b9b3a3e885dabecc71780c51fe4d9886043`.
The [locator correction][retained-source-patch] adjusts exactly the seven new
`retainedAt` references in the DR-8 candidate. It preserves the `source`
locators, selectors, digest, authority and other reviewed content. The existing
[Final.003 document][final-003], including the separately accepted Software
HCRL 010 addendum, retains its exact bytes. The source-integrity correction is
prepared in evidence for later incorporation. [Operative instruction][retained-source-task]
· [Correction verification][retained-source-validation]

**Application and verification** · The isolated replay reproduced the reviewed
ADD and passed canonical and Exchange checks. Stage 1 applied the exact
reviewed amendment with the seven approved `retainedAt` substitutions. All
seven resulting Continuum files match the corrected candidate hashes. The two
association name and description edits and eight scoped retirements match the
reviewed patch. The retained Final.003 bytes and the live Final.003 document
with its Software HCRL 010 addendum both match their entry digests.
[Stage 1 source diff][stage-1-diff] · [Stage 1 verification][stage-1-validation]

<a id="dr-9"></a>
## DR-9 — Pre-1.0.0 Software Development Praxis amendment

The accepted pre-1.0.0 principle requires one coherent implementation of the
current accepted architecture. Dependency analysis establishes all affected
components and consumers. Update their contracts, interfaces, adapters,
representations, configuration, integrations, tests, fixtures, documentation and
build dependencies as applicable. Completion requires applicable regression and
integration verification of the reconciled system. Superseded pre-1.0.0 APIs and
implementations carry no backward-compatibility obligation.

The exact [Praxis amendment][coherence-praxis] adds this principle to §2,
requires scoped dependency analysis and verification in the Backlog Item under
§3, and records conformance and actual results with the existing Implementation
Report and software HCRL under §6. This is a normative governance amendment to
the current [Software Development Praxis][software-praxis]. The exact patch
applied unchanged in the isolated candidate. Stage 1 applied that exact patch
to the working tree. The Praxis file matches the reviewed postimage.
[Replay evidence][final-003-disposition-report] · [Stage 1 verification][stage-1-validation]

**Solution Architect disposition · ACCEPTED.** Incorporate the exact [Praxis
amendment][coherence-praxis], SHA-256
`7909b8d2c294b1d8e50b82f31a67682d651cb3ccff373077228b3d7bf4b203ca`,
under DR-9 in the same Architecture 1.1.28 change set as DR-8. The amendment
uses the existing backlog, assignment, Implementation Report and software HCRL
mechanisms. Affected consumers must operate against the current accepted
contract, with behavioural regression and integration evidence. Compilation
alone does not establish coherence. DR-9 retains distinct authority and
verification within the shared transition. [Operative disposition][final-003-dispositions]

<a id="dr-10"></a>
## DR-10 — Final.003 transition sequence and verification

**Solution Architect disposition · ACCEPTED WITH QUALIFICATION.** Progress
Architecture 1.1.26 → 1.1.27 → 1.1.28. Complete the separate
[1.1.27/002 review][archunit] and its gates before using the actual accepted
1.1.27 result as the immediate predecessor. Incorporate DR-8 and DR-9 in
1.1.28 and carry DR-5 only if the predecessor lacks the correction. Reconcile
the exact patches against that predecessor with the minimum changes needed
to preserve the accepted scope. Record any differences and obtain renewed
disposition for substantive changes. Each accepted change set receives one
increment under the [release policy][policy]. Completion requires verification
and Solution Architect confirmation of the exact incorporated result.
[Operative disposition][final-003-dispositions] · [Review Praxis][review-praxis]

**Predecessor and DR-5 placement** · The current release authority and register
establish Architecture 1.1.26. The separate 1.1.27/002 review is pending
and supplies no accepted predecessor result. Its DR-2 identifies the
canonical locator dependency. The live validator reproduced the missing
retained-input **FAIL**, and the isolation change to the two `retainedAt`
values cleared it. The current verification path therefore places the
[exact DR-5 repair][locator] in 1.1.27, subject to recording it in that
transition's own review. Its SHA-256 is
`f29779bd8b8b0000442d5413293b157c84de4446239b5031980364f534a49418`.
If that review explicitly dispositions the earlier dependent verification
and leaves the repair to 1.1.28, apply it there before the ADD. Apply once.
Preserve the source identity, retained bytes, original digest and distinct
bindings. DR-5 has been exercised in isolation and remains absent from the
live Continuum. [Disposition Report][final-003-disposition-report]

**Preparation result** · A replay from the exact 1.1.26 Git tree applied
DR-5, then DR-8 and DR-9, with zero deviations from the reviewed patches.
The locator-only and combined canonical checks passed. The combined replay
reproduced the reviewed Markdown and deterministic Exchange bytes and
passed offline schema, reference and containment checks. The reviewed
result preserves 6,563 element identities, 9,427 relationship identities,
directions and endpoints, and 1,304 authored Views. The isolated replay
is the prepared candidate against 1.1.26. Live DR-8 and DR-9 application,
verification against accepted 1.1.27 and release completion remain pending.
[Replay evidence][final-003-disposition-report]

**Actual result checks** · Verify the exact source and accepted 1.1.27
predecessor, canonical Markdown and scoped change, element and relationship
identities, directions and endpoints, source bindings and retained inputs,
provenance, and correspondence to Final.003 and the DR-9 amendment.
Generate and verify Exchange XML, including schemas, references,
determinism, authored Views and navigation. Complete applicable architecture
tests, structural-conformance and actual transport checks. Present the
complete resulting change for human review and confirmation.
[Review Praxis][review-praxis]

| Gate at the earlier review | Owning review and treatment |
| --- | --- |
| Architecture 1.1.27 and DR-5 | 1.1.27/002 must establish its exact scope, verification and closure, including the DR-5 dependency. 1.1.28 application awaits an accepted predecessor. |
| Named ArchUnit source suite | The suite is absent and the earlier invocation ran zero tests. 1.1.27/002 owns the proposed retirement. Verify the accepted gate treatment and applicable conformance checks in 1.1.28 before closure. |
| Actual Archi transport and complete-result review | Import/export has not been performed. The 1.1.28 release review must establish the applicable transport and structural gates and obtain their evidence where required. The Solution Architect must confirm the exact incorporated result. |
| Four historical Task issuance times and prefixes | Keep the times unresolved. DR-7's qualification applies to its original reconciliation Task only. Retain the other three unresolved times for explicit treatment in this HCRL before closure. |

**Current predecessor reconciliation and proposed closure.** Preserve the
accepted dispositions in DR-1 through DR-9 and the qualified order in DR-10.
Apply the two-path DR-5 locator repair once in 1.1.27 as proposed in its own
DR-2. Replay for 1.1.28 used the isolated 1.1.27 result and applied the exact
DR-8 replacement ADD, followed by the exact DR-9 Praxis amendment, with zero
patch deviations. The generated Exchange matches the SHA-256 of the previously
reviewed candidate. Canonical, navigation, source, Exchange, reader and narrative
checks passed. Formal incorporation still requires the actual accepted 1.1.27
source and verification against it. [1.1.27 review][archunit] · [Reconciliation evidence][reconcile-checks]
· [Reconciliation Report][reconcile-report]

Actual Archi 5.10 import, native save and no-edit export passed for the exact
isolated Exchange. Strict transport remains **FAIL** on relationship and View
drift. Reusing the accepted 1.1.25 per-record correspondence procedure, all
1,304 returned View records and 9,425 returned relationship records match the
retained return. The only new relationship record differences are the two
approved association labels and descriptions, both preserved through export.
Propose candidate-specific qualified treatment of the inherited strict failure
and record Solution Architect inspection separately. The return remains
verification evidence. [Accepted reference treatment][transport-reference]
· [1.1.28 raw and paired comparison evidence][reconcile-checks]

Determine applicable ArchUnit gate treatment from 1.1.27's actual disposition.
Confirm or explicitly qualify the three remaining historical Task issuance
events and the current reconciliation event in the DR-7 Minutiae group. DR-7's
existing qualification continues to cover its original Task.

On acceptance of the exact incorporated 1.1.28 result, it becomes the required
predecessor for the separate infrastructure transition under HCRL 1.1.29/001.
The 1.1.29 candidate requires its own replay and review against that accepted
tree. [Reconciliation Task][reconcile-task] · [Infrastructure review][infrastructure]

**Software follow-on** · Revise [Backlog Item 0003][backlog-0003] separately
against Final.003, including affected dependency refactoring and conformance
criteria. Preserve the exact [Software 010 candidate and review][software-010].
Carry strict XML reconstruction and encoding, early depth, accurate failure
metadata, public-surface and package containment, test accounting, documentation
and applicable integrated verification into successor review. The older
RE2/J-specific findings retain their evidence role for the original candidate.
The next backlog revision can be prepared ahead of Architecture release. The
next standalone assignment requires an accepted backlog revision and the
other four DR-6 conditions. Dependent acceptance requires incorporated and
verified architecture. [Independent software review][independent-010]

### Reconstruction against committed 1.1.27

The registered 1.1.27/002 result at `b9f93574f73d0758f56917a648de3e8c0c51ad0e`
matches the closure receipt. DR-5 is present in that commit as the two exact
locator changes. The isolated replay applied DR-8 followed by DR-9 with zero
patch deviations and preserved all 6,563 element identities, 9,427 relationship
identities, 1,304 authored Views and canonical navigation. The only Exchange
byte difference from the previously reviewed candidate is its model-level
release property. [Registered predecessor][committed-predecessor]
· [Reconstruction Report][committed-report] · [Reconstruction checks][committed-validation]

The [reconstruction][committed-preparation] identified the digest difference
caused by the separately accepted Software HCRL 010 addendum. The isolated
replay used the original pinned bytes. The Solution Architect approved
retaining those bytes and correcting the seven candidate references as recorded
in DR-8. Preparation and preimage checks passed.
[Operative instruction][retained-source-task] · [Correction report][retained-source-report]
· [Correction verification][retained-source-validation]

**Solution Architect disposition on verification · ACCEPTED WITH QUALIFICATION.**

- Fresh Archi import, native save and no-edit export passed. Strict transport
  remains **FAIL**. The differences are previously characterised, with zero
  previously uncharacterised differences in the established paired comparison.
- Fifty-two focused tooling tests passed. The broader tooling suite result
  remains **TIMEOUT**. The inherited historical-identity diagnostic test
  remains **FAIL**, with the same result on the accepted 1.1.27 predecessor.
- ArchUnit retirement and the historical zero-test qualification remain
  governed by [1.1.27/002][committed-predecessor].
- The five original Task issuance events are retained as
  [supplementary provenance][historical-task-supplement], with the original
  Task records and prior qualifications preserved under DR-7.

These are the accepted qualifications of the reconstruction results.
The later final closure disposition retains them in their recorded scope.
[Operative instruction][retained-source-task]
· [Reconstruction checks][committed-validation]

### Stage 1 application and verification

The [Solution Architect's Stage 1 instruction][stage-1-task] authorised the
exact DR-8 and DR-9 working-tree changes. The committed 1.1.27 closure and its
freshly regenerated predecessor Exchange and Manifest matched the registered
receipt. DR-5 was already incorporated in 1.1.27 and required no further
application. The seven Continuum files and Software Development Praxis match
their approved postimage hashes. [Exact working-tree source diff][stage-1-diff]

Canonical, offline Exchange schema and references, deterministic projection,
navigation, local links, Manifest, reader, browser DOM and narrative checks
passed. The live projection preserves all 6,563 element identities, 9,427
relationship identities and endpoints and 1,304 authored Views. It is
byte-identical to the previously reviewed Exchange and carries its accepted
Archi evidence and strict transport **FAIL** qualification. The accepted tooling
and provenance qualifications above retain their recorded scope. Review documents
differ from the earlier candidate only in the seven locators and related hashes.
[Stage 1 Report][stage-1-report] · [Stage 1 verification][stage-1-validation]
· [Review documents][stage-1-documents]

Release integrity passed at Stage 1 with Architecture release authority 1.1.27
and all 19 frozen publication files preserved. The source changes were left
unstaged at `b9f93574`, and the Stage 1 result was presented for review.

### Stage 2 allocation and publication verification

**Solution Architect disposition.** The [Stage 2 instruction][stage-2-task]
accepts Stage 1 with its recorded qualifications and authorises one patch
increment and generation at the three governed 1.1.28 destinations. The eight
Stage 1 postimages and exact diff were verified before and after Stage 2. The
registered 1.1.27/002 closure matches its receipt and the committed predecessor.

The authorised `bump --expect 1.1.27` command ran once. Root release metadata
records `version: 1.1.28` and `previous_version: 1.1.27`. The regenerated
[root Manifest][stage-2-manifest], [ArchiMate Exchange][stage-2-exchange],
[Continuum reader and catalogue][stage-2-reader] and [narrative RAD][stage-2-rad]
match fresh generation. The [publication inventory][stage-2-publications]
records 19 files at the authorised destinations. The two published Exchange
copies match byte-for-byte. Relative to Stage 1, only the model-level release
value changes in Exchange, and only the release heading changes in the root
Manifest. The same 6,563 element identities, 9,427 relationships and endpoints,
and 1,304 authored Views are preserved. Canonical validation, source bindings,
Exchange schema and references, navigation, browser DOM, links, and narrative
source correspondence passed. [Validation details][stage-2-validation]

All 19 frozen 1.1.25 publications and both Final.003 sources retain their
entry bytes. The previously characterised strict Archi **FAIL**, broader
tooling **TIMEOUT**, inherited identity diagnostic **FAIL**, historical ArchUnit
zero-test outcome and [Task timestamp supplement][historical-task-supplement]
carry their accepted qualifications. The published Exchange differs from the
earlier Archi transport input only by the model-level release value. At Stage 2,
HEAD and the index retained their entry state, and the exact result was presented
for closure approval. [Stage 2 Report][stage-2-report] · [Stage 2 inventory][stage-2-files]

### Final closure verification

The [Solution Architect's final instruction][closure-confirmation] confirms
Stage 1 and Stage 2 with their accepted qualifications and authorises final
registration under [Architecture Review Praxis §6][closure-praxis]. The exact
accepted Stage 2 result was reverified. All eight approved source postimages,
both Final.003 sources with their retained provenance, all 19 Architecture
1.1.28 publication files and all 19 frozen 1.1.25 publication files match the
reviewed hashes. The generated Manifest, both Exchange copies, reader,
catalogue and narrative match fresh read-only generation. The Exchange
preserves all 6,563 elements, 9,427 relationship records and endpoints,
and 1,304 authored Views. [Final validation][closure-validation]

The previously characterised strict Archi **FAIL** with zero previously
uncharacterised differences, broader tooling **TIMEOUT**, inherited identity
diagnostic **FAIL** matching the predecessor, and the retired ArchUnit suite's
historical zero-test outcome retain their accepted scope. The original Task
records and the [supplementary recovered timestamps][historical-task-supplement]
are preserved. This registers the already allocated Architecture 1.1.28 release
with predecessor 1.1.27. HEAD and index retain their entry state, and Git
transition authority remains separate. [Closure receipt][closure-receipt]
· [Exact changed-file inventory][closure-inventory]

[task]: ../../evidence/1.1.28/001/before/ai-agent-tasks/unresolved-topic-topicmask-continuum-reconciliation.md
[dispositions]: ../../evidence/1.1.28/001/before/ai-agent-tasks/unresolved-complete-disposition-record.md
[disposition-report]: ../../evidence/1.1.28/001/after/ai-agent-reports/20261124T062555Z-complete-disposition-record.md
[dr6-task]: ../../evidence/1.1.28/001/before/ai-agent-tasks/unresolved-revised-dr-6-disposition.md
[dr6-report]: ../../evidence/1.1.28/001/after/ai-agent-reports/20261124T055110Z-revised-dr-6-disposition.md
[report]: ../../evidence/1.1.28/001/after/ai-agent-reports/20261124T054105Z-topic-topicmask-continuum-reconciliation.md
[verification]: ../../evidence/1.1.28/001/after/verification.json
[locator]: ../../evidence/1.1.28/001/after/01-retained-topic-input-locator.patch
[candidate]: ../../evidence/1.1.28/001/after/02-topic-topicmask-continuum.patch
[design]: ../../offline-design/DRP-Topic-and-TopicMask.Final.001.001.md
[design-acceptance]: ../../review/software-0.1.0/hcrl-software-0.1.0-004.pending.md#dr-10
[finalisation]: ../../review/software-0.1.0/hcrl-software-0.1.0-007.pending.md#dr-1
[reset]: ../software-0.1.0/hcrl-software-0.1.0-009.complete.md#dr-3
[reset-verification]: ../software-0.1.0/hcrl-software-0.1.0-009.complete.md#dr-2
[predecessor]: ../1.1.26/hcrl-1.1.26-001.complete.md
[predecessor-topic]: ../1.1.25/hcrl-1.1.25-001.complete.md#dr-3
[prior-identity]: ../../review/1.1.27/hcrl-1.1.27-001.pending.md#dr-3
[archunit]: ../../review/1.1.27/hcrl-1.1.27-002.pending.md
[retained]: ../../evidence/1.1.25/001/before/accepted-input/DRP-Topic-and-TopicMask.Final.001.md
[identity-feature]: ../../../continuum/strategy/capability/feature/9210349f026b4ff1aca1092c309b4139.md
[policy]: ../../../governance/architecture-release-policy.md
[software-praxis]: ../../../governance/software-development-praxis.md
[final-003]: ../../offline-design/DRP-Topic-and-TopicMask.Final.003.md
[final-003-boundaries]: ../../offline-design/DRP-Topic-and-TopicMask.Final.003.md#7-consumer-boundaries
[final-003-acceptance]: ../../evidence/1.1.28/001/before/ai-agent-tasks/20261124T222614Z-topic-drp-final-003-acceptance.md
[final-003-task]: ../../evidence/1.1.28/001/before/ai-agent-tasks/20261124T234229Z-final-003-incorporation-review.md
[final-003-report]: ../../evidence/1.1.28/001/after/ai-agent-reports/20261124T235126Z-final-003-incorporation-review.md
[final-003-dispositions]: ../../evidence/1.1.28/001/before/ai-agent-tasks/20261125T000910Z-final-003-incorporation-dispositions.md
[final-003-disposition-report]: ../../evidence/1.1.28/001/after/ai-agent-reports/20261125T001254Z-final-003-incorporation-dispositions.md
[disposition-preimage]: ../../evidence/1.1.28/001/before/review-disposition/hcrl.before-final-003-dispositions.md.gz
[final-003-add]: ../../evidence/1.1.28/001/after/final-003-incorporation.proposed.patch
[earlier-final-003-add]: ../../evidence/1.1.28/001/after/final-003-continuum-add.proposed.patch
[retirements]: ../../evidence/1.1.28/001/after/final-003-retired-source-record.md
[coherence-praxis]: ../../evidence/1.1.28/001/after/software-development-praxis-pre-1-0-0.proposed.patch
[hcrl-preimage]: ../../evidence/1.1.28/001/before/review-disposition/hcrl.before-final-003-incorporation.md.gz
[review-praxis]: ../../../governance/architecture-review-praxis.md
[backlog-0003]: ../../../../docs/backlog/BacklogItem-0003-Calliope-Topic-and-TopicMask.v000.003.md
[software-010]: ../../review/software-0.1.0/hcrl-software-0.1.0-010.pending.md
[independent-010]: ../../evidence/software-0.1.0/010/after/ai-agent-reports/20261124T091229Z-naming-0003-independent-review.md
[reconcile-task]: ../../evidence/1.1.28/001/before/ai-agent-tasks/unresolved-architecture-predecessor-reconciliation.md
[reconcile-checks]: ../../evidence/1.1.28/001/after/predecessor-reconciliation/validation-results.json
[reconcile-report]: ../../evidence/1.1.28/001/after/ai-agent-reports/20261203T234430Z-architecture-predecessor-reconciliation.md
[infrastructure]: ../../review/1.1.29/hcrl-1.1.29-001.pending.md
[transport-reference]: ../1.1.25/hcrl-1.1.25-001.complete.md#dr-5
[committed-predecessor]: ../1.1.27/hcrl-1.1.27-002.complete.md
[committed-preparation]: ../../evidence/1.1.28/001/after/committed-predecessor-reconstruction/proposed-incorporation.md
[committed-validation]: ../../evidence/1.1.28/001/after/committed-predecessor-reconstruction/validation-results.json
[committed-report]: ../../evidence/1.1.28/001/after/ai-agent-reports/20261204T003505Z-reconstruct-from-committed-1-1-27.md
[retained-source-task]: ../../evidence/1.1.28/001/before/ai-agent-tasks/20261204T005222Z-record-final-003-source-integrity-disposition.md
[retained-final-003]: ../../evidence/1.1.28/001/before/accepted-input/DRP-Topic-and-TopicMask.Final.003.md
[retained-source-patch]: ../../evidence/1.1.28/001/after/retained-source-disposition/dr8-retained-source-locator.patch
[retained-source-validation]: ../../evidence/1.1.28/001/after/retained-source-disposition/validation-results.json
[historical-task-supplement]: ../../evidence/1.1.28/001/after/retained-source-disposition/historical-task-timestamps.md
[retained-source-report]: ../../evidence/1.1.28/001/after/ai-agent-reports/20261204T005533Z-record-final-003-source-integrity-disposition.md
[stage-1-task]: ../../evidence/1.1.28/001/before/ai-agent-tasks/20261204T020010Z-apply-and-verify-stage-1.md
[stage-1-diff]: ../../evidence/1.1.28/001/after/stage-1/working-tree-source.diff
[stage-1-validation]: ../../evidence/1.1.28/001/after/stage-1/validation-results.json
[stage-1-documents]: ../../evidence/1.1.28/001/after/stage-1/review-documents.tar.gz
[stage-1-report]: ../../evidence/1.1.28/001/after/ai-agent-reports/20261204T020547Z-apply-and-verify-stage-1.md
[stage-2-task]: ../../evidence/1.1.28/001/before/ai-agent-tasks/20261204T020834Z-allocate-and-verify-stage-2.md
[stage-2-release]: ../../../../architecture-release.json
[stage-2-manifest]: ../../../continuum/MANIFEST.md
[stage-2-exchange]: ../../archimate/published/1.1.28/Harmonia-Architecture.xml
[stage-2-reader]: ../../../documentation/continuum-manifest/published/1.1.28/README.md
[stage-2-rad]: ../../../documentation/continuum-rad/published/1.1.28/README.md
[stage-2-validation]: ../../evidence/1.1.28/001/after/stage-2/validation-results.json
[stage-2-publications]: ../../evidence/1.1.28/001/after/stage-2/publication-inventory.json
[stage-2-files]: ../../evidence/1.1.28/001/after/stage-2/changed-file-inventory.json
[stage-2-report]: ../../evidence/1.1.28/001/after/ai-agent-reports/20261204T021500Z-allocate-and-verify-stage-2.md
[closure-confirmation]: ../../evidence/1.1.28/001/before/final-closure/solution-architect-confirmation.md
[closure-receipt]: ../../evidence/1.1.28/001/after/final-closure/closure-receipt.json
[closure-pending]: ../../review/1.1.28/hcrl-1.1.28-001.pending.md
[closure-validation]: ../../evidence/1.1.28/001/after/final-closure/validation-results.json
[closure-inventory]: ../../evidence/1.1.28/001/after/final-closure/changed-file-inventory.json
[closure-praxis]: ../../../governance/architecture-review-praxis.md#6-confirm-and-complete-the-transition
