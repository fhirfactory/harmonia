<!-- Copyright (c) 2026 Mark Hunter. SPDX-License-Identifier: GPL-3.0-or-later -->

# Architecture 1.1.52/001 · Generalised release governance amendments · 000.002

**Review proposal only.** [DR-1](../../../../review/1.1.52/hcrl-1.1.52-001.pending.md#dr-1) accepts the common lifecycle and identity direction with fifteen qualifications. This successor to [000.001](../../../paradeigma-0.1.0/001/after/bl-0017-governance-amendments.v000.001.md) adds the explicit closed set to Architecture Governance and the accepted first-release alternative to Software Development Praxis §6. No other proposed source text changes. The [original guide](generalised-release-governance-review.v000.001.md) cites the earlier draft's line numbers. Neither proposal is in force.

## Decision boundaries

* **DR-1.** Common authority, full keys, release scope, separate predecessors, compatibility and first-release treatment. Target recognition constrains [BL-0018](../../../../../backlog/BacklogItem-0018-Governed-Evidence-Targets.v000.001.md) after normative adoption. No arbitrary prefix, registration mechanism or independent component target.
* **DR-2 pending.** Review Architecture Change Provenance and the Software Development Praxis preservation boundary below. Require an independently recoverable dependency baseline even after abandonment. A release using an unaccepted candidate must preserve its actual standing. A digest without recoverable material cannot substantiate closure. Retain original evidence references, active verification duties and limits on unrelated historical retention.
* **DR-3 pending.** Review candidate verification, evidence dispatch, tag and closure provisions, HCRL template and both AGENTS comparisons. Keep the shared lifecycle and stream-specific candidate scope distinct. DR-4 and DR-5 remain separate in the HCRL.

## Application gate for this proposal

Under DR-1 qualification 15 the current published authority remains [1.1.50](../../../../register/1.1.50/hcrl-1.1.50-001.complete.md). Before any authorised application reconcile [1.1.51/001](../../../../review/1.1.51/hcrl-1.1.51-001.pending.md), verify the actual accepted predecessor against the root authority and retained evidence, and revalidate all eight comparisons. Resolve intervening changes, conflicts and correspondence gaps with renewed review as required. Preserve historical identities, evidence and acceptance standings. Stop for explicit disposition if the one-patch rule cannot produce 1.1.52. This review supplies no allocation, bypass, application or publication authority.

## Proposed amendments

Each comparison is against the named maintained file. Source and proposed hashes refer to complete file contents.

### `enterprise-architecture/governance/architecture-governance.md`

Source SHA-256 `6a829a14a6ab88c9bf539bd0b4475190f24660ec201c42c964a87c8e9fc2fcf2`

Proposed SHA-256 `2c21ac1f0c6ed41612c9ef5552af3374fec1c219bab3afc53e5f0a25a3ba38de`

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
 
 ## Architectural decision authority
@@ -213,5 +232,5 @@
 
 HCRL SHALL be the single authoritative semantic change/review record for each
-governed Architecture or software release transition. A completed HCRL records
+governed Architecture or implementation release transition. A completed HCRL records
 the authorised semantic transition from its identified predecessor to its resulting
 release, with software conformance tied to explicit accepted architectural authority.
@@ -303,5 +322,5 @@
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

Proposed SHA-256 `6189c191877656b527f2b08c62a7b166e25ba13cc224006d0c88d4f55a9e7181`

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
~~~~

### `enterprise-architecture/governance/architecture-change-provenance.md`

Source SHA-256 `3f6700a858e1aa56ab9e93ad5f32bdc3a7fdf75f37e525849e374f5c201440fb`

Proposed SHA-256 `35442cb499a4c2e3152a17dc24f6ba77c0e9f5ea90cca3c1b5094f0d19247f90`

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
@@ -292,6 +291,11 @@
 ## Software engineering material
 
-For software targets apply the [software preservation boundary](software-development-praxis.md#software-preservation-boundary).
-The HCRL iteration identifies where to record provenance. Formal software
+For both implementation streams apply the [software preservation boundary](software-development-praxis.md#software-preservation-boundary).
+Identify the release relying on each dependency, its exact retained baseline,
+the evidence location and the dependency’s own acceptance standing separately.
+Cross-reference the original record without transferring its authority.
+An unaccepted production candidate preserved for an accepted Paradeigma
+release remains unaccepted.
+The HCRL iteration identifies where to record provenance. Formal implementation
 release determines when historical preservation of the implementation and its
 supporting engineering evidence becomes mandatory. Before release, keep exact
@@ -304,5 +308,5 @@
 correspondence and outcomes without requiring an archive of superseded software
 artefacts. Preserve the evidence supporting the released result against its
-software release, including any earlier evidence relied upon. Retain originating
+implementation release, including any earlier evidence relied upon. Retain originating
 iteration links. These provisions do not change architectural evidence duties.
 
~~~~

### `enterprise-architecture/governance/software-development-praxis.md`

Source SHA-256 `a0caebe203615abf855f3271f503b567c1f975e3778fac7efcb7911a04c32e3c`

Proposed SHA-256 `c497ce2a40f6cae11bb3edebe57225fd28bf73062fa97725fb1dd12afb87f741`

~~~~diff
--- enterprise-architecture/governance/software-development-praxis.md
+++ enterprise-architecture/governance/software-development-praxis.md
@@ -22,4 +22,24 @@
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
@@ -28,6 +48,5 @@
 Neither identity implies complete implementation of the other.
 
-Use a solution-wide, repository-wide software `X.Y.Z` identity, independent of
-Architecture versions. Components may retain their Maven artefact versions or
+Harmonia Software retains a solution-wide, repository-wide `X.Y.Z` identity. Components may retain their Maven artefact versions or
 build identities; these do not establish independently accepted Harmonia software
 baselines. Patch denotes compatible corrections; minor denotes compatible added
@@ -41,11 +60,11 @@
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
@@ -62,5 +81,5 @@
 ### Software preservation boundary
 
-Formal release as `software-X.Y.Z` establishes mandatory historical preservation
+Formal release in either implementation stream establishes mandatory historical preservation
 of the software implementation and the engineering evidence needed to substantiate
 that release. Apply this rule at every software version. Establish formal release
@@ -69,4 +88,20 @@
 A candidate submission, iteration advance, incremental acceptance or acceptance
 awaiting closure does not establish that boundary.
+
+**Dependencies of a release.** The release relying on a dependency SHALL
+preserve the exact dependency baseline needed to substantiate its claims.
+Record its acceptance standing and source identity, including the precise
+revision and tree or exact base and retained changes, build and artefact
+identities, effective configuration and evidence linking it to the verified
+candidate. Verify retrievability before closure. A mutable label or digest
+without recoverable material is insufficient. Stable references suffice
+where the material remains retrievable for the full preservation obligation.
+
+This obligation continues if the dependency is superseded, rejected or
+abandoned in its own stream. Preservation leaves acceptance standing unchanged.
+Only a separate authorised decision can change that standing. Neither a
+replacement nor a later acceptance retroactively substitutes different bytes.
+Reassess changed inputs and repeat affected verification under the normal
+correction rules. Missing release substantiation blocks closure.
 
 Before release, engineering artefacts may change within the authorised assignment.
@@ -202,5 +237,5 @@
 | Bounded assignment | Reference the originating Backlog Item(s) and their revision; retain issued execution authority, baseline, exclusions, additional verification and permitted repository/release actions. This authorises engineering work, not acceptance. An item's existence supplies no implementation authority. |
 | Implementation and testing | Agent performs ordinary design, code, tests, documentation and evidence work autonomously within the assignment. Internal failures/corrections are normal development. |
-| Candidate submitted | Make available for review an exact integrated Harmonia solution candidate, originating Backlog Item references, Report, required solution-wide verification/conformance evidence and pending HCRL requesting implementation acceptance. Any software PR/HCRL submission is always solution-wide. A PR is optional transport where repository interaction is authorised, not another acceptance gate. |
+| Candidate submitted | Make available for review the complete candidate for the target scope defined in §2, originating Backlog Item references, Report, required solution-wide verification/conformance evidence and pending HCRL requesting implementation acceptance. All submissions retain the solution-wide verification duties of §6. A PR is optional transport where repository interaction is authorised, not another acceptance gate. |
 | Review and correction | Solution Architect records acceptance, qualifications, changes requested or rejection against the exact candidate. Corrections within delegated scope proceed under the assignment and attributable review directions; resubmit changed candidate and affected verification. |
 | Accepted release closure | After exact-result confirmation, complete the software HCRL, perform authorised Git/release operations, verify correspondence and establish the next software baseline. Report partial closure if any mandatory step remains incomplete. |
@@ -244,7 +279,9 @@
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
@@ -262,5 +299,5 @@
 pending disposition and failed/unexecuted/uncertain results remain visible.
 
-For a pre-1.0.0 contract change, the candidate SHALL demonstrate conformance
+For a pre-1.0.0 Harmonia Software contract change, the candidate SHALL demonstrate conformance
 across the affected dependencies identified by the Backlog Item and assignment.
 Use the existing Implementation Report and HCRL to record reconciled consumers
@@ -268,11 +305,11 @@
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
@@ -293,5 +330,6 @@
 A submission SHALL establish, without copying the Backlog specifications:
 
-- Exact accepted predecessor and candidate source: commit/tree and bounded diff,
+- Exact accepted predecessor in the applicable stream, or the explicit Solution Architect first-release disposition where there is none, and exact candidate source.
+  Supply the commit/tree and bounded diff,
   or a patch plus exact base and necessary new files while uncommitted.
   Identify which candidate each review concerned and what a correction changed.
@@ -342,5 +380,5 @@
 Preserve attributable decisions and candidate changes in the same HCRL history.
 `HCRL Updated` processes and advances exactly one reviewed iteration under common
-controls, using software-qualified paths. It neither accepts nor allocates a release.
+controls, using paths qualified by the full target key. It neither accepts nor allocates a release.
 Ordinary development/test retries do not each create a review iteration. A
 successor carries forward decisions, unresolved matters, obligations and links.
@@ -351,8 +389,8 @@
 ## 8. Closure, Git verification and next baseline
 
-`HCRL Finalised` dispatches by the explicitly established target kind. For software,
+`HCRL Finalised` dispatches by the explicitly established target kind. For either implementation stream,
 it initiates exact-result confirmation/closure under Review Praxis §6; it supplies
 no missing acceptance, test waiver, architecture adoption or Git/deployment authority.
-No Architecture bump or Continuum publication occurs for software-only closure.
+Implementation-only closure neither increments Architecture nor publishes the Continuum.
 
 Recheck predecessor, candidate and concurrent baseline drift. Verify mandatory
@@ -366,5 +404,5 @@
 Before closure, verify that the final implementation and every item needed to
 substantiate the release are retrievable. Preserve them against the resulting
-`software-X.Y.Z` through its completed HCRL and originating evidence links.
+implementation release through its completed HCRL and originating evidence links.
 Include the exact accepted source and build correspondence, applicable artefact
 identities, Architecture baseline, Backlog and Test Plan revisions, criteria and
@@ -377,5 +415,5 @@
 stable references. No full development archive is required.
 
-Register only the confirmed accepted solution-wide result, preserving originating
+Register only the confirmed accepted result for the scope in §2, preserving originating
 Backlog Item links, conditions and original history. Perform only authorised
 commit/merge/tag/push/artefact publication actions.
~~~~

### `enterprise-architecture/governance/templates/hcrl-template.pending.md`

Source SHA-256 `97bceb07222fb785a94ed908dd4ccc92f28c6be930d8fe5c8c5ccdec128e6443`

Proposed SHA-256 `a831db5ba69ec9cf9d3f73b72ba6fdecbf78241f912bf5ea2b8dd604f20cd31e`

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
~~~~

### `AGENTS.md`

Source SHA-256 `25c78e2fab408926f4912120e694877d1bf8c0e49f342a4c5734fdbfdced5b3f`

Proposed SHA-256 `8906a558cf931f17ac10531dd3cc7f91ba931934375ac1033bbcec1e1e11f028`

~~~~diff
--- AGENTS.md
+++ AGENTS.md
@@ -288,6 +288,7 @@
 For software implementations and engineering evidence, follow the
 [software preservation boundary](enterprise-architecture/governance/software-development-praxis.md#software-preservation-boundary).
-Formal release as `software-X.Y.Z` requires historical preservation of the
-implementation and evidence substantiating that release. Keep exact materials
+Formal release in either implementation stream requires historical preservation
+of the implementation, supporting evidence and exact dependencies needed to
+substantiate the release. Preserve each dependency’s acceptance standing. Keep exact materials
 available while needed for verification, review, recovery and closure. No
 historical archive of superseded pre-release engineering artefacts is required.
@@ -416,6 +417,7 @@
 ### Software-target HCRL dispatch
 
-Establish the exact target kind before either lifecycle operation. Software-target
-HCRLs use `software-X.Y.Z` for the target key in the same review/register/evidence
+Establish the exact target kind before either lifecycle operation. Both implementation streams use the
+[full target key](enterprise-architecture/governance/architecture-governance.md#software-development-specialisation)
+in the same review/register/evidence
 structure. Apply the common inputs, fail-closed controls, attributable dispositions,
 provenance and iteration-preservation requirements above, then the
@@ -423,10 +425,10 @@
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
@@ -1071,6 +1073,7 @@
 identify those items and acceptance-criteria/conformance evidence.
 
-Every software PR/HCRL acceptance candidate represents the integrated solution,
-even if only some modules changed. Before submission, perform applicable
+Use Software Development Praxis §2 to establish the full candidate scope.
+Harmonia Software remains solution-wide. Verify production isolation and
+dependency preservation for Paradeigma. Before submission, perform applicable
 component/unit tests, solution-wide regression and integration tests, and relevant
 architectural/implementation-conformance checks. Record actual commands, scope,
@@ -1085,5 +1088,5 @@
 unresolved authority conflicts. Agents may submit exact candidates and HCRLs,
 but cannot accept their own implementation. Retain the common Task/Report model
-at the explicitly established Architecture or software target/iteration; no
+at the explicitly established Architecture or implementation target/iteration; no
 additional per-command, per-test or provenance-maintenance task loop is required.
 
~~~~

### `docs/AGENTS.md`

Source SHA-256 `bab1b6e2c81e49b77e3e63a4a035521d9f5eed679cdc755098c0cab8f363d53c`

Proposed SHA-256 `07c61e212e8450949dca781dd4b1b83e703e5c64675afc52500bdb47a6278bb2`

~~~~diff
--- docs/AGENTS.md
+++ docs/AGENTS.md
@@ -63,7 +63,7 @@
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
