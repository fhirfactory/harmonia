<!-- Copyright (c) 2026 Mark Hunter. SPDX-License-Identifier: GPL-3.0-or-later -->

# Architecture 1.1.52/001 · Generalised release governance amendments · 000.005

**Pending application authority.** This revision of [000.004](generalised-release-governance-amendments.v000.004.md) preserves all 35 changes under [DR-1 through DR-5](../../../../review/1.1.52/hcrl-1.1.52-001.pending.md). Only source correspondence, comparison context and review standing change.

## Decision boundaries

* **DR-1.** Common authority, full keys, release scope, separate predecessors, compatibility and first-release treatment. Target recognition constrains [BL-0018](../../../../../backlog/BacklogItem-0018-Governed-Evidence-Targets.v000.001.md) after normative adoption. No arbitrary prefix, registration mechanism or independent component target.
* **DR-2 accepted with qualifications.** Preserve shared dependencies while any obligation continues. Assess suitability for each use independently of preservation and the owning stream's acceptance decision. For example, reliable observation of a production recovery failure may satisfy a Paradeigma criterion. If a missing observation prevents reliable establishment of mandatory evidence, that criterion remains unproven and blocks acceptance.
* **DR-3 accepted with qualifications.** Review Praxis §6 states the common closure rule. Software Development Praxis §§2, 4, 6–8 govern tags, verification, dispatch and implementation closure. The HCRL template and root agent instructions carry the evidence and reporting duties. Preserve historical identities. BL-0018 requires separate engineering authority after normative acceptance. DR-4 and DR-5 govern provenance and supporting matters only.

## Application gate for this proposal

[Registered Architecture 1.1.51](../../../../register/1.1.51/hcrl-1.1.51-001.complete.md) is the accepted published predecessor. Its [incorporated changes](../../../1.1.51/001/after/candidate-1.1.51/final/application.diff) affect four sources below. The first Architecture Governance comparison now ends against the intervening engineering evolution provision. The Praxis and both agent files require only updated positions and hashes. All four provisions survive verbatim. No substantive conflict arises. Harmonia Software 0.1.0 remains the threshold for engineering evolution, independent of Paradeigma numbering. The pre-1.0.0 coherence rule retains its scope. Release classification and continuing evidence duties do not require supporting discarded engineering constructs solely because they once existed.

Recheck the eight inputs and root release before application. Require explicit application and single-patch authority against 1.1.51. Verify resulting hashes and applicable checks before confirmation. Publication, closure and BL-0018 remain separate.

## Proposed amendments

Each comparison is against the named maintained file. Source and proposed hashes refer to complete file contents.

### `enterprise-architecture/governance/architecture-governance.md`

Source SHA-256 `8587b0156baa6d55eceabb2a1c13b66bda1637645261010a79a0f186b7b8c606`

Proposed SHA-256 `7b7cfcd6fdc8903445744566788d08fc180ef98ee88f096b1b3a943e6bde8e08`

~~~~diff
--- enterprise-architecture/governance/architecture-governance.md
+++ enterprise-architecture/governance/architecture-governance.md
@@ -69,13 +69,32 @@
 software acceptance and release. It establishes no competing review authority or
 semantic decision log. Solution Architect confirmation remains mandatory.
-Architecture targets use numeric release keys; software targets use
-`software-X.Y.Z`. In current operational path conventions below, `<target-key>`
-means that explicitly identified target. Historical adoption accounts retain their
-original Architecture-only scope. HCRL lifecycle commands dispatch by target kind;
-software-only closure does not allocate or publish an Architecture release.
-`enterprise-architecture/backlog/` holds the single human/agent Backlog specification source under that
-Praxis. Items are work-management artefacts, not Continuum/Motivation elements or
-implementation authority. Every software PR/HCRL candidate and accepted software
-baseline represents the integrated Harmonia solution, regardless of changed modules.
+Each transition SHALL identify one target key. Architecture uses numeric
+`X.Y.Z`. Implementation releases use the following independently governed streams.
+
+| Target key | Scope of the acceptance decision |
+| --- | --- |
+| `software-X.Y.Z` | Harmonia Software, the integrated Harmonia solution regardless of which modules changed |
+| `paradeigma-X.Y.Z` | Paradeigma, the independently governed simulation and verification release with its declared scope and packaging |
+
+Architecture, Harmonia Software and Paradeigma are the closed set of
+recognised governance target kinds. Any additional release stream SHALL
+require explicit architectural adjudication and an authorised normative
+amendment. Arbitrary release prefixes, dynamically registered target kinds
+and independently governed component releases SHALL NOT be permitted.
+
+Use the existing strict numeric version grammar and exact lowercase prefixes.
+The full key determines the review, register and evidence paths. Equal numeric
+versions in different streams identify distinct transitions. Component build
+identifiers confer no release standing. The same HCRL lifecycle, review authority
+and provenance rules apply to all targets. Historical adoption accounts retain
+their original scope. Implementation closure alone neither increments nor
+publishes Architecture. An accepted change to normative governance still
+requires its own Architecture transition.
+
+The Software Development Praxis governs both implementation streams. Retain one
+Backlog source at `enterprise-architecture/backlog/`. Items specify work and
+confer neither Continuum standing nor implementation authority. Each HCRL
+decides only its named target. Preserving or exercising a dependency leaves
+its acceptance standing unchanged.
 
 **Pre-0.1.0 engineering evolution.** Before Harmonia Software 0.1.0, Harmonia has no legacy operational population. Within authorised work, an accepted strategy may replace superseded architectural descriptions, implementations, test specifications and other engineering artefacts in full. They may be removed or regenerated. Their prior existence alone creates no continuing requirement. Do not investigate historical compatibility, design legacy support, plan migration or coexistence, or incrementally reconcile obsolete constructs solely on that basis.
@@ -217,5 +236,5 @@
 
 HCRL SHALL be the single authoritative semantic change/review record for each
-governed Architecture or software release transition. A completed HCRL records
+governed Architecture or implementation release transition. A completed HCRL records
 the authorised semantic transition from its identified predecessor to its resulting
 release, with software conformance tied to explicit accepted architectural authority.
@@ -307,5 +326,5 @@
 ```
 
-The target key identifies the resulting Architecture or software release. `continuum/` contains the
+The target key identifies the resulting Architecture or implementation release. `continuum/` contains the
 governed Enterprise/Solution Architecture; Markdown is its representation format,
 not its architectural taxonomy. The two publication locations hold derived
~~~~

### `enterprise-architecture/governance/architecture-release-policy.md`

Source SHA-256 `ec7809b450a50216c4cb15da5737fef080aa5acffe861511f6495f07d7922096`

Proposed SHA-256 `79cac481f16aa3dd9c6cfdae9ef6b2cd983f9b7f2dfcc4a346ef9bfa09f2e85d`

~~~~diff
--- enterprise-architecture/governance/architecture-release-policy.md
+++ enterprise-architecture/governance/architecture-release-policy.md
@@ -33,13 +33,13 @@
 Ordinary conforming software implementation, tests and documentation SHALL NOT
 increment the Architecture release merely because repository source changed.
-Software acceptance and its independent release identity follow the
-[Software Development Praxis](software-development-praxis.md). Architecture Review
-continues to apply to every change; review establishes architectural effect.
-Software releases identify the integrated Harmonia solution. Component Maven or
-build versions do not establish independently accepted software baselines.
+Implementation acceptance follows the [Software Development Praxis](software-development-praxis.md)
+for each [recognised stream](architecture-governance.md#software-development-specialisation).
+Each stream has its own release identity and predecessor. Repository sharing,
+component versions and dependency use confer no acceptance in another stream.
+Architecture Review continues to apply to every change.
 
 One accepted architecture/governance change set receives one Architecture increment,
 including its supporting tests and generated artefacts. A mixed change identifies
-both governed transitions and their dependency, allocating each identity once.
+each governed transition and its dependencies, allocating each identity once.
 Work-in-progress, corrective iterations and repeated generation allocate nothing.
 The Architecture increment and associated accepted changes SHALL be committed
~~~~

### `enterprise-architecture/governance/architecture-review-praxis.md`

Source SHA-256 `1b100c585315c215d73b1248cdcf694150da66507e485b307589d95e69b5d233`

Proposed SHA-256 `6abdee6b2fffc9936c7fc2edd5b197851311736d50a5e8bb059b2790d30e011b`

~~~~diff
--- enterprise-architecture/governance/architecture-review-praxis.md
+++ enterprise-architecture/governance/architecture-review-praxis.md
@@ -48,14 +48,13 @@
 architectural effect; such a transition still receives appropriate HCRL review.
 
-For software-target transitions, the [Software Development Praxis](software-development-praxis.md)
-specialises assignment, autonomous engineering, candidate submission, acceptance
-and closure without reducing this review. A target key is the resulting numeric
-Architecture version or `software-X.Y.Z`; historical decisions retain their scope.
-Software assignments reference their Backlog Items; software PR/HCRL candidates
-are always solution-wide. Before submission, perform component/unit, solution-wide
-regression/integration and relevant conformance validation under the software
-Praxis; incomplete required verification needs explicit Solution Architect treatment.
-Reports and HCRLs identify originating items and reference acceptance-criteria
-results rather than copying the work specification.
+Use the full [target key](architecture-governance.md#software-development-specialisation)
+and establish the immediate predecessor in that stream. Apply the
+[Software Development Praxis](software-development-praxis.md) to every
+implementation transition. Identify the originating Backlog Items, exact
+candidate scope, Architecture authority, dependencies and their standing.
+Reports and HCRLs reference the criteria and results. Retain component,
+solution-wide regression and integration, and conformance obligations.
+Incomplete required verification needs explicit Solution Architect treatment.
+Historical decisions retain their original scope.
 
 ## Activity, evidence and semantic record
@@ -77,5 +76,5 @@
   activity within an existing provenance boundary. Provenance maintenance SHALL NOT
   recursively instantiate a new Task, Report or HCRL iteration.
-- **HCRL:** the authoritative semantic change/decision record for the governed Architecture or software
+- **HCRL:** the authoritative semantic change/decision record for the governed Architecture or implementation
   transition. It is not the Architecture Review working document or a substitute
   for detailed supporting evidence.
@@ -271,6 +270,6 @@
 
 For accepted architectural/governance changes, prepare the one Architecture patch
-increment under the release policy and expected-current check. For software-only
-changes, use the independent software identity and closure rules in the Software
+increment under the release policy and expected-current check. For implementation-only
+changes, use the applicable stream identity and closure rules in the Software
 Development Praxis; do not bump architectural authority. Identify the release and
 source used for verification. An increment alone establishes no acceptance or
@@ -364,4 +363,13 @@
 architectural closure. Preserve explicit deferrals/exclusions, attributable
 decisions, required retrievable Task/Report evidence and relevant correspondence.
+
+Record Solution Architect acceptance, completion of HCRL adjudication and
+release closure separately. Only report release closure as complete after all
+applicable closure operations succeed and their correspondence to the accepted
+result is independently verified. Preserve the decision and its qualifications
+while closure is pending. Identify each outstanding, unsuccessful or unverified
+operation and its actual status, including any missing authority. Candidate
+acceptance and HCRL lifecycle instructions confer no authority for Git operations,
+publication or deployment.
 
 Mechanical completion, cross-referencing, and registration of the HCRL constitute
~~~~

### `enterprise-architecture/governance/architecture-change-provenance.md`

Source SHA-256 `3f6700a858e1aa56ab9e93ad5f32bdc3a7fdf75f37e525849e374f5c201440fb`

Proposed SHA-256 `c7d4c94bdaa4bff031739b4491952ef199570f8714cc6e933fbe946f3f79eaef`

~~~~diff
--- enterprise-architecture/governance/architecture-change-provenance.md
+++ enterprise-architecture/governance/architecture-change-provenance.md
@@ -73,5 +73,5 @@
 
 The completed HCRL is the single authoritative semantic change/review record for
-the identified governed predecessor → resulting Architecture or software release. It records
+the identified governed predecessor → resulting Architecture or implementation release. It records
 the authorised meaning, actual incorporated result, attributable decisions and
 material revisions, scope, conditions, dependencies, exclusions, deferrals,
@@ -123,5 +123,5 @@
 
 **HCRL** is the authoritative semantic change/decision record for the governed
-Architecture or software transition. Pending iterations preserve its review/adjudication lifecycle;
+Architecture or implementation transition. Pending iterations preserve its review/adjudication lifecycle;
 the completed HCRL records the accepted transition. HCRL SHALL NOT serve as the
 Architecture Review working document, an inventory of every evidence file or a
@@ -148,9 +148,8 @@
 Required before/after evidence belongs at
 `enterprise-architecture/design/evidence/<target-key>/<HCRL-iteration>/before/`
-and `after/`. The HCRL iteration is the provenance boundary. The target key is
-the resulting Architecture version or `software-X.Y.Z` for a software transition
-under the [Software Development Praxis](software-development-praxis.md). Use its
+and `after/`. The HCRL iteration is the provenance boundary. Use the full resulting
+[target key](architecture-governance.md#software-development-specialisation). Use the
 corresponding HCRL iteration, independently of agent, session or processing-run
-identity. Software-target evidence does not assert an Architecture release change;
+identity. Implementation evidence alone does not assert an Architecture release change;
 historical numeric keys retain their original meaning and placement.
 Retain evidence with its originating activity; later iterations reference it
@@ -292,6 +291,20 @@
 ## Software engineering material
 
-For software targets apply the [software preservation boundary](software-development-praxis.md#software-preservation-boundary).
-The HCRL iteration identifies where to record provenance. Formal software
+For both implementation streams apply the [software preservation boundary](software-development-praxis.md#software-preservation-boundary).
+For each applicable direct or transitive dependency, link each relying release
+or engineering activity to the exact material, originating evidence and
+verification that used it. Record the continuing preservation obligations,
+custody location and checks establishing correspondence, integrity and
+retrievability, including where several claims share one preserved copy.
+Ending one claim leaves all other obligations intact.
+
+Verification and acceptance evidence SHALL distinguish the dependency owner's
+acceptance decision, preservation standing and suitability for each intended
+use. Record known deficiencies, affected acceptance criteria, supporting
+observations, limitations and the relying release's assessment. Preserve the
+original attribution through replacement, reassessment and reverification.
+Neither preservation nor reliance confers acceptance on the dependency.
+
+The HCRL iteration identifies where to record provenance. Formal implementation
 release determines when historical preservation of the implementation and its
 supporting engineering evidence becomes mandatory. Before release, keep exact
@@ -304,5 +317,5 @@
 correspondence and outcomes without requiring an archive of superseded software
 artefacts. Preserve the evidence supporting the released result against its
-software release, including any earlier evidence relied upon. Retain originating
+implementation release, including any earlier evidence relied upon. Retain originating
 iteration links. These provisions do not change architectural evidence duties.
 
~~~~

### `enterprise-architecture/governance/software-development-praxis.md`

Source SHA-256 `022378a1738276885663f14622a5264bf7ff3df55f60c2063bb43fbbd7463783`

Proposed SHA-256 `58fe3170d7e08fdcc213e6ec823a847848bed73fd55ccdedd627acd7f255a3fe`

~~~~diff
--- enterprise-architecture/governance/software-development-praxis.md
+++ enterprise-architecture/governance/software-development-praxis.md
@@ -22,4 +22,25 @@
 ## 2. Baselines and release identities
 
+The assignment, engineering, evidence, correction, acceptance and closure
+rules in this Praxis apply to both [implementation streams](architecture-governance.md#software-development-specialisation).
+Use the applicable stream throughout. Interpret general references to software
+development and software releases accordingly. Rules expressly scoped to
+Harmonia Software, including its pre-1.0.0 coherence policy, retain that scope.
+
+| Stream | Candidate and acceptance scope | Immutable release tag |
+| --- | --- | --- |
+| Harmonia Software | Entire integrated Harmonia solution | `software/vX.Y.Z` |
+| Paradeigma | Complete declared simulation and verification delivery with its packaging and identified dependencies | `paradeigma-X.Y.Z` |
+
+Preserve historical release identities and tags unchanged across both streams.
+Apply the same compatibility classifications independently within each stream.
+Establish each predecessor from that stream’s completed HCRL and source.
+A first release requires explicit treatment of the absence of a predecessor.
+The scope of acceptance does not narrow the required verification scope.
+Paradeigma remains a simulation leaf under Invariant 1. No production
+dependency on Paradeigma, simulation flag or test behaviour is permitted.
+Paradeigma may depend on an unaccepted Harmonia Software engineering
+candidate subject to the identification and preservation rules below.
+
 An **Architecture release** identifies accepted architectural/governance authority,
 under `architecture-release.json` and the amended common release policy. A
@@ -28,6 +49,5 @@
 Neither identity implies complete implementation of the other.
 
-Use a solution-wide, repository-wide software `X.Y.Z` identity, independent of
-Architecture versions. Components may retain their Maven artefact versions or
+Harmonia Software retains a solution-wide, repository-wide `X.Y.Z` identity. Components may retain their Maven artefact versions or
 build identities; these do not establish independently accepted Harmonia software
 baselines. Patch denotes compatible corrections; minor denotes compatible added
@@ -41,11 +61,11 @@
 increments only the software release on acceptance. Accepted architectural or
 normative governance changes receive the existing Architecture patch allocation.
-A change set affecting both identifies both transitions and their dependency;
-each identity is allocated once, with no increment for corrective iterations,
+A change set affecting both identifies each applicable transition and its dependencies.
+Each identity is allocated once, with no increment for corrective iterations,
 rejected candidates, provenance maintenance or HCRL completion. Adoption of this
 governance proposal is an Architecture change, not a software release.
 
-The completed software HCRL is the semantic acceptance authority. An immutable
-`software/vX.Y.Z` Git tag locates the accepted implementation commit; the HCRL
+The completed HCRL for the stream is the semantic acceptance authority. Its
+immutable release tag locates the accepted implementation commit. The HCRL
 records that tag, commit, Architecture release/source locator, artefacts where
 applicable and qualifications. No second software JSON release register is needed.
@@ -62,5 +82,5 @@
 ### Software preservation boundary
 
-Formal release as `software-X.Y.Z` establishes mandatory historical preservation
+Formal release in either implementation stream establishes mandatory historical preservation
 of the software implementation and the engineering evidence needed to substantiate
 that release. Apply this rule at every software version. Establish formal release
@@ -69,4 +89,45 @@
 A candidate submission, iteration advance, incremental acceptance or acceptance
 awaiting closure does not establish that boundary.
+
+**Dependencies of a release.** Each relying release SHALL preserve the exact
+direct and transitive dependency material needed to substantiate its claims.
+Identify the source revision and tree or exact base and retained changes,
+build inputs, artefacts, effective configuration and originating evidence
+linking the dependency to the candidate and verification actually performed.
+Verify preservation, integrity and retrievability before closure. A digest
+or mutable label alone cannot recover missing material. Missing required
+substantiation blocks closure.
+
+Preserve material for as long as any applicable verification, review, recovery,
+historical reproducibility or release-substantiation obligation continues.
+Retirement, replacement or supersession of one relying release or completion
+of one activity leaves every other release's or activity's obligations intact.
+This also applies when the dependency itself is superseded, rejected or
+abandoned. Shared material and stable references suffice where exact
+correspondence, integrity and continued retrievability are established.
+Multiple claims alone require no physical duplication.
+
+**Dependency assessment.** For each applicable dependency distinguish three
+findings in verification and acceptance evidence.
+
+* **Acceptance standing** records whether the dependency meets its own release
+  obligations, as determined by the responsible stream alone.
+* **Preservation standing** identifies which continuing claims or activities
+  require the material to remain retrievable.
+* **Suitability** records whether the dependency supports the intended use
+  under the relying release's own acceptance criteria.
+
+Before acceptance, assess known deficiencies against each affected criterion
+and record the impact, supporting evidence and limits. A Paradeigma release
+may rely on an unaccepted Harmonia Software candidate with demonstrated
+deficiencies only where it can still meet its own obligations. Independent
+acceptance cannot bypass security, architectural conformance, evidence
+integrity or verification requirements. A finding that the dependency is
+suitable leaves its own acceptance standing unchanged.
+
+Never substitute different material retrospectively, including after later
+acceptance of a dependency. For replacement during engineering, assess the
+impact, repeat applicable verification and preserve earlier results against
+their original inputs. Establish continuing applicability before reusing them.
 
 Before release, engineering artefacts may change within the authorised assignment.
@@ -206,7 +267,7 @@
 | Bounded assignment | Reference the originating Backlog Item(s) and their revision; retain issued execution authority, baseline, exclusions, additional verification and permitted repository/release actions. This authorises engineering work, not acceptance. An item's existence supplies no implementation authority. |
 | Implementation and testing | Agent performs ordinary design, code, tests, documentation and evidence work autonomously within the assignment. Internal failures/corrections are normal development. |
-| Candidate submitted | Make available for review an exact integrated Harmonia solution candidate, originating Backlog Item references, Report, required solution-wide verification/conformance evidence and pending HCRL requesting implementation acceptance. Any software PR/HCRL submission is always solution-wide. A PR is optional transport where repository interaction is authorised, not another acceptance gate. |
+| Candidate submitted | Make available for review the complete candidate for the target scope defined in §2, originating Backlog Item references, Report, required solution-wide verification/conformance evidence and pending HCRL requesting implementation acceptance. All submissions retain the solution-wide verification duties of §6. A PR is optional transport where repository interaction is authorised, not another acceptance gate. |
 | Review and correction | Solution Architect records acceptance, qualifications, changes requested or rejection against the exact candidate. Corrections within delegated scope proceed under the assignment and attributable review directions; resubmit changed candidate and affected verification. |
-| Accepted release closure | After exact-result confirmation, complete the software HCRL, perform authorised Git/release operations, verify correspondence and establish the next software baseline. Report partial closure if any mandatory step remains incomplete. |
+| Accepted release closure | After exact-result confirmation, complete the software HCRL, perform authorised Git/release operations, verify correspondence and establish the next software baseline. Keep release closure explicitly pending until §8 is satisfied. |
 
 An assignment should identify the software predecessor/target and Architecture
@@ -248,7 +309,9 @@
 ## 6. Solution-wide candidate submission and evidence
 
-Every software PR/HCRL acceptance candidate SHALL represent the integrated Harmonia
-solution, even when its Backlog Items and assignment change only one or several
-modules. This requires solution-wide verification, not changes to every module.
+Every implementation PR/HCRL SHALL identify the full candidate under §2.
+For Paradeigma include the production dependency inventory and demonstrate
+production isolation. Preserve the existing System Test Plan gates, including
+the wider integrated Paradeigma gate. Independent harness verification supplies
+no production acceptance or substitute for required System evidence.
 Before submitting a candidate for acceptance review the implementation agent SHALL
 perform applicable component/unit testing, solution-wide regression testing,
@@ -266,5 +329,23 @@
 pending disposition and failed/unexecuted/uncertain results remain visible.
 
-For a pre-1.0.0 contract change, the candidate SHALL demonstrate conformance
+**Deficiency attribution and acceptance impact.** In solution-wide verification
+record separately what caused each deficiency and which acceptance obligations
+it affects. Identify the exact candidate and dependency baseline. Cite
+attributable observations and comparisons establishing whether the candidate
+introduced the deficiency or it already existed in that baseline. Preserve
+uncertain attribution where evidence is insufficient. For either origin,
+identify affected criteria and any obligation the deficiency prevents the
+candidate from satisfying. Apply the dependency suitability assessment in §2.
+
+For Paradeigma distinguish observed production behaviour, production
+conformance and apparatus correctness. A pre-existing production deficiency
+alone establishes no apparatus defect. Its origin waives no verification,
+security, architectural conformance, evidence integrity or acceptance duty.
+Require explicit Solution Architect disposition for any deficiency affecting
+mandatory verification or acceptance and for incomplete, failed or unresolved
+mandatory checks. Preserve the evidence, impact and decision in the submission
+and applicable HCRL.
+
+For a pre-1.0.0 Harmonia Software contract change, the candidate SHALL demonstrate conformance
 across the affected dependencies identified by the Backlog Item and assignment.
 Use the existing Implementation Report and HCRL to record reconciled consumers
@@ -272,11 +353,11 @@
 Recompilation alone does not establish behavioural coherence.
 
-Use the common `design/` structure with a qualified software target key:
+Use the common `design/` structure with the full target key from Architecture Governance:
 
 ```text
 enterprise-architecture/design/
-  review/software-X.Y.Z/hcrl-software-X.Y.Z-001.pending.md
-  register/software-X.Y.Z/hcrl-software-X.Y.Z-NNN.complete.md
-  evidence/software-X.Y.Z/001/
+  review/<target-key>/hcrl-<target-key>-001.pending.md
+  register/<target-key>/hcrl-<target-key>-NNN.complete.md
+  evidence/<target-key>/001/
     before/ai-agent-tasks/<issued-UTC>-<assignment>.md
     after/ai-agent-reports/<produced-UTC>-<report>.md
@@ -297,5 +378,6 @@
 A submission SHALL establish, without copying the Backlog specifications:
 
-- Exact accepted predecessor and candidate source: commit/tree and bounded diff,
+- Exact accepted predecessor in the applicable stream, or the explicit Solution Architect first-release disposition where there is none, and exact candidate source.
+  Supply the commit/tree and bounded diff,
   or a patch plus exact base and necessary new files while uncommitted.
   Identify which candidate each review concerned and what a correction changed.
@@ -346,5 +428,5 @@
 Preserve attributable decisions and candidate changes in the same HCRL history.
 `HCRL Updated` processes and advances exactly one reviewed iteration under common
-controls, using software-qualified paths. It neither accepts nor allocates a release.
+controls, using paths qualified by the full target key. It neither accepts nor allocates a release.
 Ordinary development/test retries do not each create a review iteration. A
 successor carries forward decisions, unresolved matters, obligations and links.
@@ -355,8 +437,19 @@
 ## 8. Closure, Git verification and next baseline
 
-`HCRL Finalised` dispatches by the explicitly established target kind. For software,
+`HCRL Finalised` dispatches by the explicitly established target kind. For either implementation stream,
 it initiates exact-result confirmation/closure under Review Praxis §6; it supplies
 no missing acceptance, test waiver, architecture adoption or Git/deployment authority.
-No Architecture bump or Continuum publication occurs for software-only closure.
+Implementation-only closure neither increments Architecture nor publishes the Continuum.
+Dispatch only for a recognised target kind and supported operation. Fail closed
+on unknown, ambiguous or unsupported combinations before mutation.
+
+Apply Review Praxis §6 to every release. Verify preservation and retrievability
+under §2 and independently verify correspondence among the accepted candidate,
+implementation commit, immutable tag, retained evidence and completed HCRL.
+Include applicable publication and other required operations. If authority,
+execution or independent verification remains outstanding or unsuccessful,
+retain the attributable acceptance and qualifications, record each outstanding
+operation and its outcome, and report release closure pending. Completion of
+adjudication alone cannot establish a completed release.
 
 Recheck predecessor, candidate and concurrent baseline drift. Verify mandatory
@@ -370,5 +463,5 @@
 Before closure, verify that the final implementation and every item needed to
 substantiate the release are retrievable. Preserve them against the resulting
-`software-X.Y.Z` through its completed HCRL and originating evidence links.
+implementation release through its completed HCRL and originating evidence links.
 Include the exact accepted source and build correspondence, applicable artefact
 identities, Architecture baseline, Backlog and Test Plan revisions, criteria and
@@ -381,5 +474,5 @@
 stable references. No full development archive is required.
 
-Register only the confirmed accepted solution-wide result, preserving originating
+Register only the confirmed accepted result for the scope in §2, preserving originating
 Backlog Item links, conditions and original history. Perform only authorised
 commit/merge/tag/push/artefact publication actions.
~~~~

### `enterprise-architecture/governance/templates/hcrl-template.pending.md`

Source SHA-256 `97bceb07222fb785a94ed908dd4ccc92f28c6be930d8fe5c8c5ccdec128e6443`

Proposed SHA-256 `422dcb6ff0ac3f340ca7d7fa9f31856bf2c9d7253dc3655a9cd5a426642c6218`

~~~~diff
--- enterprise-architecture/governance/templates/hcrl-template.pending.md
+++ enterprise-architecture/governance/templates/hcrl-template.pending.md
@@ -22,7 +22,11 @@
 knowledge, action, uncertainty or minutiae decision taxonomies.
 
-**Target.** `<Architecture: numeric resulting version | Software: software-X.Y.Z>`.
-For software identify the originating Backlog Item(s)/revision, accepted software
-predecessor/source, exact integrated solution candidate, accepted Architecture
+**Target.** Use the full [governed target key](../architecture-governance.md#software-development-specialisation).
+For either implementation stream identify candidate scope, applicable immutable
+tag, dependency baseline locators, retrievability and independent acceptance
+standing. Record the predecessor in that stream or the attributable first-release
+disposition. Identify production isolation evidence for Paradeigma.
+For both implementation streams identify the originating Backlog Item(s)/revision,
+exact candidate under Software Development Praxis §2, accepted Architecture
 baseline/source, acceptance-criteria and implementation-conformance evidence,
 component/unit and solution-wide regression/integration commands/scope/environment/
@@ -30,4 +34,13 @@
 scope and Git/release authority. Link the item specifications rather than copy them. Use the same DR table and bounded Minutiae;
 this template supplies no acceptance or software-release allocation.
+
+**Verification and closure.** For implementation candidates record attributable
+deficiency evidence, origin, dependency suitability, effects on mandatory checks
+and acceptance criteria, and explicit dispositions. For Paradeigma distinguish
+production observations, conformance and apparatus correctness. Record acceptance
+and qualifications, adjudication standing and release closure separately.
+Identify outstanding authority, failed or pending operations and independent
+correspondence checks. Keep closure pending until all applicable operations
+succeed and their correspondence is independently verified.
 
 **Review basis.** `<actor/date; target and iteration; originating immediate
~~~~

### `AGENTS.md`

Source SHA-256 `6b42c7760c1dc496b47b36ff459f0e4d573cb3864309436e3cd5e534e9a79676`

Proposed SHA-256 `458827000aba8ecbaa2e6c211b3809de311f274d58bf5563abfd061fe33ebbb7`

~~~~diff
--- AGENTS.md
+++ AGENTS.md
@@ -290,6 +290,7 @@
 For software implementations and engineering evidence, follow the
 [software preservation boundary](enterprise-architecture/governance/software-development-praxis.md#software-preservation-boundary).
-Formal release as `software-X.Y.Z` requires historical preservation of the
-implementation and evidence substantiating that release. Keep exact materials
+Formal release in either implementation stream requires historical preservation
+of the implementation, supporting evidence and exact dependencies needed to
+substantiate the release. Preserve each dependency’s acceptance standing. Keep exact materials
 available while needed for verification, review, recovery and closure. No
 historical archive of superseded pre-release engineering artefacts is required.
@@ -418,6 +419,13 @@
 ### Software-target HCRL dispatch
 
-Establish the exact target kind before either lifecycle operation. Software-target
-HCRLs use `software-X.Y.Z` for the target key in the same review/register/evidence
+Dispatch only within the closed target set and fail closed before mutation on
+unknown or unsupported target-operation combinations. Neither acceptance nor
+lifecycle instructions grant Git, publication or deployment authority. Preserve
+acceptance and qualifications separately from outstanding closure operations.
+Apply Review Praxis §6 before reporting release closure complete.
+
+Establish the exact target kind before either lifecycle operation. Both implementation streams use the
+[full target key](enterprise-architecture/governance/architecture-governance.md#software-development-specialisation)
+in the same review/register/evidence
 structure. Apply the common inputs, fail-closed controls, attributable dispositions,
 provenance and iteration-preservation requirements above, then the
@@ -425,10 +433,10 @@
 for target-specific candidate, release and closure actions. The Architecture
 projection/publication/allocation steps below apply only to Architecture targets.
-For software, **HCRL Updated** processes/advances exactly one reviewed iteration;
+For either implementation stream, **HCRL Updated** processes and advances exactly one reviewed iteration.
 **HCRL Finalised** processes exact accepted implementation closure without an
 Architecture bump or Continuum publication. Neither command supplies missing
 acceptance, exceptions or commit/merge/tag/push/deployment authority. Linked
-Architecture and software transitions retain separate identities and decisions.
-For software, preserve review decisions and formal provenance across iterations.
+Architecture and implementation transitions retain separate identities and decisions.
+For both implementation streams, preserve review decisions and formal provenance across iterations.
 Apply the software preservation boundary to candidate bytes and engineering
 evidence, including on correction, rejection and abandonment. Reassess changed
@@ -1073,6 +1081,9 @@
 identify those items and acceptance-criteria/conformance evidence.
 
-Every software PR/HCRL acceptance candidate represents the integrated solution,
-even if only some modules changed. Before submission, perform applicable
+Use Software Development Praxis §2 to establish the full candidate scope.
+Harmonia Software remains solution-wide. Verify production isolation and
+dependency preservation for Paradeigma. Apply Software Development Praxis §6
+to deficiency attribution, acceptance impact and required dispositions.
+Before submission, perform applicable
 component/unit tests, solution-wide regression and integration tests, and relevant
 architectural/implementation-conformance checks. Record actual commands, scope,
@@ -1087,5 +1098,5 @@
 unresolved authority conflicts. Agents may submit exact candidates and HCRLs,
 but cannot accept their own implementation. Retain the common Task/Report model
-at the explicitly established Architecture or software target/iteration; no
+at the explicitly established Architecture or implementation target/iteration; no
 additional per-command, per-test or provenance-maintenance task loop is required.
 
~~~~

### `docs/AGENTS.md`

Source SHA-256 `cc2b0c65133dd22853129fdd2228c179c4eabd2e3c5ef0a1c34b0dd4bafda339`

Proposed SHA-256 `5a8ca4d8f2b93c43e77402ea825e9be5ebc71cd83ff08b96d46aa36785e69763`

~~~~diff
--- docs/AGENTS.md
+++ docs/AGENTS.md
@@ -64,7 +64,7 @@
 historical rewrite, migration or unrelated disposal authority is supplied.
 
-For software transitions, `<target-key>` is `software-X.Y.Z` under the common
-[Software Development Praxis](../enterprise-architecture/governance/software-development-praxis.md);
-Architecture targets retain their numeric release key. Maintained engineering
+Use the [full target key](../enterprise-architecture/governance/architecture-governance.md#software-development-specialisation)
+for Architecture and both implementation streams. Preserve independent
+acceptance and the shared implementation evidence rules. Maintained engineering
 specifications are listed in the [Software Development Praxis](../enterprise-architecture/governance/software-development-praxis.md#engineering-artefact-locations).
 Follow the [Backlog preparation instructions](../enterprise-architecture/backlog/AGENTS.md)
~~~~
