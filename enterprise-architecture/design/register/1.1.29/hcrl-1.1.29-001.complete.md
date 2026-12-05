<!-- Copyright (c) 2026 Mark Hunter. SPDX-License-Identifier: GPL-3.0-or-later -->

| Decision Review | Subject | Solution Architect Disposition | Comment |
| --- | --- | --- | --- |
| [DR-1](#dr-1) | Themis authorisation model and supersession | ACCEPTED | Incorporate the approved Petasos and Mnemosyne corrections, preserving provider enforcement, the accepted Role and Passport model and the DR-6 request-fact qualifications. |
| [DR-2](#dr-2) | Themis distributed authority and essential recovery | ACCEPTED | Incorporate the bounded AX-07 and audit-unavailability reconciliation. Preserve normal mandatory Kleio capture and fail-closed enforcement. Carry propagation, recovery and journal import verification to the owning increments. |
| [DR-3](#dr-3) | Kybernetes operational authority and shared PostgreSQL allocation | ACCEPTED | Accept the separate stores, halt and automatic verified recovery. Carry control freshness, partition and readiness evidence to DR-6 and the owning increment. |
| [DR-4](#dr-4) | Kleio capture and the Petasos recovery boundary | ACCEPTED | Accept mandatory capture and durable-work separation, including retirement of shared Artemis audit staging. Verify the integrations in their owning increments. |
| [DR-5](#dr-5) | Independent Logging and recovery diagnostics | ACCEPTED | Accept the independent Logging contracts and source-local diagnostics. Preserve the existing BL-0012 scope and later persistence and supervision verification. |
| [DR-6](#dr-6) | Effective Policy composition and remaining authority decisions | ACCEPTED WITH QUALIFICATIONS | Preserve resolved Effective Policy composition, Bootstrap Role and Passport lifecycle decisions. Carry the recorded IU facts, vocabulary, control recovery and cross-language obligations to their owners. |
| [DR-7](#dr-7) | Exact candidate, release correspondence and review boundary | ACCEPTED WITH QUALIFICATIONS | Accept the exact Stage 1 result and authorise the single 1.1.29 allocation and governed publications. Preserve the verification qualifications. The Solution Architect accepted the exact Stage 2 result and authorised closure. |
| [DR-8](#dr-8) | Bounded Minutiae | ACCEPTED WITH QUALIFICATIONS | `Minutiae-Accepted: Yes`. Preserve two recovered events as supplementary evidence and three unresolved original events and prefixes as explicit qualifications. |

# HCRL 1.1.29 / 001 — Foundational infrastructure Continuum reconciliation

**Status** · COMPLETE. The Solution Architect accepted the exact Stage 1
incorporation and Stage 2 allocation and publications with their recorded
qualifications, and authorised registration of HCRL 1.1.29/001. Architecture
1.1.29 has registered Architecture 1.1.28 as its immediate predecessor.
[Final closure instruction][closure-confirmation] · [Closure receipt][closure-receipt]

**Final confirmation** · The Solution Architect's acceptance covers all eight
recorded dispositions and their qualifications. The
[pending review][closure-pending] is preserved byte for byte as the review
history. The release and its governed publications correspond to committed
Stage 2 snapshot `c19d7f0476215077486571d1cceec88076b01469`.
[Final validation][closure-validation] · [Publication inventory][stage-2-publications]

**Original preparation baseline.** Accepted Architecture **1.1.26**, Git `dc30cfbc`, Continuum tree
`787ca1cc5c7fb5658ccebdf7c17335a5b41b74d9`. The completed 1.1.26 record
retains the 1.1.25 frozen publications. [Accepted baseline][origin]

**Registered transition.** The release authority records **1.1.29** with
**1.1.28** as its immediate predecessor. Stage 1 applied the exact revised patch
against registered Architecture 1.1.28, Git
`ab90d7699ccb6169b4b6010681cd989335a7532c`.
Registered 1.1.27/002 owns the ArchUnit retirement. Registered 1.1.28/001 owns
the Topic/TopicMask transition. [Registered predecessor][registered-predecessor]
· [Release policy][release-policy]

<a id="dr-1"></a>
## DR-1 — Themis authorisation model and supersession

Amend the Passport Availability Principle within its existing identity.
Every identity-based authorisation requires a Role. Themis governs eligibility
and selection. External identity-provider claims do not independently confer
Harmonia authority. An identity can be eligible for multiple Roles, and its
Passport identifies exactly one active Role. Role specialises AuthorisationProfile
and is the effective composition root. A Role may compose ordinary profiles.
No profile or Role may contain a Role, and no ordinary profile may be assigned
directly to an identity. The Satellite resolves the selected Role to complete
items through its composed profiles and uses its current verified repository.
[Solution Architect instruction][role-task] · [Effective composition disposition](#dr-6)

The candidate
supersedes Criterion as the execution unit, precomputed PEP-Criteria as the
permission representation, and the old AuthorisationRole Criteria containment
constraint. Historical descriptions remain inspectable. AuthorisationRole
retains its governed Role meaning and PEP-Context retains its operational
enforcement meaning. Provider enforcement, G01 identity-only delegation, G03
checkpoints and Pylai's external-identity boundary continue. Journey retains its
accountability role and the distinction between originating Identity and Kleio
capture authority.

Apply OR across complete additive profile items and AND across every member of
a non-empty AuthorisationRequest. Within an item, one complete concern and one
complete privilege are required. All verified security requirement Topics of
the actual IU and identified revision must match supported TopicMasks within
one concern. Keep Themis-Krites authority over metadata changes. The framework
and developers own their respective enforcement points and request completeness.
Code review assures developer-defined checks. The release-governed vocabulary
supplies the generated dictionary, and direct construction uses the same
adjudication. R1/R2 retains explicit universal temporal and location bounds and
validity checks. Contextual Client Policy Filtering and richer predicates remain
R3. The earlier universal Client Filter execution claim is recorded in proposal
and backlog material. The candidate preserves governing contextual and provider
enforcement obligations in Continuum.

**Review question.** Confirm the scoped Passport Principle amendment and the
identity-preserving supersessions. Verify they leave no parallel execution
authority. [Framework §§3–8, 9A and 11][framework] · [Policy §§2–4][policy]
· [Element correspondence][elements]

**Prior committed-predecessor review finding.** The reviewed
Petasos forwarding prose and Mnemosyne PEP-hosting row still prescribe
PEP-Criteria through PEP-Context. Those active statements conflict with the
replacement representation already described in this DR. The reconstruction
preserves the exact reviewed bytes. Review the proposed section supersessions
before incorporation. Both preserve the hosts' existing enforcement obligations.
[Proposed treatment][committed-reconstruction]

**Solution Architect disposition, 2026-12-04.** Approved the exact replacement
wording for the Petasos Themis-collaboration bullet and Mnemosyne PEP-hosting
row in the incorporation proposal. The isolated candidate uses that wording
and preserves both original descriptions byte for byte in explicit
supersession blocks. Petasos and Mnemosyne enforce at their existing
boundaries. Themis retains adjudication and policy authority, and Kleio
retains independent capture authority. [Correction approval and Task][correction-task]
· [Revised patch][revised-patch]

<a id="dr-2"></a>
## DR-2 — Themis distributed authority and essential recovery

Central owns authoritative PostgreSQL revisions and operates active/active.
PostgreSQL transactions establish coherent revision outcomes. Central signs
complete snapshots with one deployment-managed logical signing identity and
retains individual instance identities. Themis authorises Satellite registration,
heartbeat, revision polling and retrieval over natively secured JGroups.
Satellites adjudicate locally and activate verified snapshots atomically.
Central communicates authoritative Passport validity and revocation changes
even with unchanged policy definitions. The Satellite verifies established
current Passport authority before local adjudication, withholds affected grants
immediately on known invalidity or revocation, and fails closed if required
authority is unavailable. Ordinary decisions make no Central round trip. The
host enforces the decision at its owned boundary. [Passport lifecycle disposition](#dr-6)
Authorised registration and verified current policy are required at startup and
restart. The configured heartbeat timeout bounds disconnected normal use.
Known required revisions, invalid snapshots and known revocation withhold
affected authority immediately. Keep authority failure distinct from policy DENY.

Deployment provides protected secrets. The immutable bootstrap policy defines
a restricted Bootstrap Role and the deployment identities eligible to assume
it. Themis can verify the identity and Role independently of PostgreSQL, Kleio
and other Harmonia services. Essential bootstrap and recovery are the sole scope.
Normal OPERATIONAL use excludes Bootstrap Role authority even while valid
credentials remain present. [Bootstrap Role disposition](#dr-6)
Initial loading and migration use the Themis API. A recovering Central
validates the authoritative state before resuming. The restricted journal
preserves durable source occurrences during PostgreSQL or Kleio unavailability.
Kleio later validates and reconciles them as authoritative AuditEvents. AX-07
and the audit-unavailability constraint preserve the mandatory normal-operation
durability rule. [Framework §§6 and 9][framework] · [Policy §§3.5–3.6][policy]
· [Kleio §§4–5.1][kleio] · [Element correspondence][elements]

**Prior committed-predecessor review finding.** The accepted
Bootstrap Role and journal design is retained. The reviewed patch gives the
bounded timing of essential recovery capture normative force in AX-07 and in
the audit-unavailability constraint. The committed AX-07 requires fail-closed
operation where authoritative capture is mandatory. Confirm the exact scoped
reconciliation before incorporation, including the standing of AX-07 and Kleio's
sole authority for the subsequent AuditEvent. [Proposed treatment][committed-reconstruction]

**Solution Architect disposition, 2026-12-04.** Approved the scoped AX-07
reconciliation, its canonical standing, and the consequential audit-unavailability
sentence. The isolated candidate retains the approved protected journal for
essential Themis bootstrap and recovery. Kleio subsequently validates and
reconciles its occurrences and establishes the authoritative AuditEvents.
Fail-closed enforcement applies whenever the governing rule requires
authoritative capture. The existing Bootstrap Role bounds and normal mandatory
capture continue. [Correction approval and Task][correction-task]
· [Revised patch][revised-patch]

<a id="dr-3"></a>
## DR-3 — Kybernetes operational authority and shared PostgreSQL allocation

The proposed realisation in Controlled Service Recovery gives Kybernetes its own
operational-state, registry, control and direct persistence authority. A
participant enters HOLD_LOCAL when valid authoritative control expires.
Authoritative Themis repository integrity failure requires HOLD_GLOBAL under
Kybernetes coordination. Established loss of both PostgreSQL instances causes
SYSTEM_HALT distributed over existing native-authenticated and encrypted JGroups,
independently of PostgreSQL. Kybernetes automatically clears the halt following
validation of authoritative persistence, operational state and essential
services. Each participant must regain readiness and current processing
permission before resuming. Owners retain in-flight work, drain and replay.

The Service Dependency Awareness feature records one physical Harmonia-core
PostgreSQL HA pair with four ownership boundaries. Themis, Kybernetes, Kleio and
Logging own distinct stores and direct governed access paths. The updated
Mnemosyne element scopes supersession of earlier Themis PRP and Kleio audit
persistence delegation to those foundational stores. Coherent Configuration &
Governance and Mneme/Mnemosyne authority over managed information continue.
Existing capability and feature identities carry these proposed realisations.
[Kybernetes §§2–5][kybernetes] · [Framework §9.2][framework]
· [Coherent governance constraint][coherence] · [Element correspondence][elements]

<a id="dr-4"></a>
## DR-4 — Kleio capture and the Petasos recovery boundary

Kleio owns FHIR AuditEvent construction, immutability, retention, authoritative
direct persistence and capture reconciliation. Mandatory capture requires a
confirmed authoritative durable outcome. The normal fail-closed rule and
independent Kleio capture authority remain. Two PostgreSQL replicas back one
Kleio authority. The existing independent-audit-target constraint continues to
apply to genuinely independent targets.

A confirmed durable Pragmatosis through Mneme/Mnemosyne establishes recoverable
work and supplies a significant occurrence with Pragmatosis and target Ergon
references. Petasos/Artemis retain queueing, routing execution, delivery,
retry and timeout. Significant subsequent activity can supply separate
occurrences. Retire the proposed shared Artemis audit-staging transaction.
Mandatory capture still gates affected dependent progression and success claims.
A confirmed Pragmatosis commit and its recovery obligations survive capture
failure or uncertainty. [Kleio §§1–6][kleio] · [Element correspondence][elements]

<a id="dr-5"></a>
## DR-5 — Independent Logging and recovery diagnostics

The revised Logging capabilities carry the JVM-local Satellite and Log-Central
architecture over two secured JGroups domains. WARN and ERROR completion waits
for Log-Central application receipt and acceptance. TRACE, DEBUG and INFO may
return after bounded admission. Receipt and confirmed PostgreSQL commit remain
distinct. Preserve backpressure, qualified replay and transaction uncertainty.
Log-Central supersedes the predecessor rsyslog/RELP allocation. Logging owns
Log-Persistence. The source-local console supports essential diagnostics during
halt, bootstrap, shutdown and recovery.

AuditEvents and LogEvents remain historical evidence for investigation and
assurance. Their retrospective correlation preserves operational authority with
the owning subsystems. Keep the existing BL-0012 scope and roadmap sequence.
[Logging §§1–4 and 10][logging] · [Kybernetes §5][kybernetes]
· [Element correspondence][elements]

<a id="dr-6"></a>
## DR-6 — Effective Policy composition and remaining authority decisions

- **Themis effective Policy composition — RESOLVED by Solution Architect
  decision.** The selected Role is the effective composition root.
  `Identity → Selected Role → Composed AuthorisationProfiles → AuthorisationProfileItems → Adjudication`.
  The Role is itself a profile specialisation. The Passport needs no separate
  profile association. Policy governs named definitions. Only the verified
  selected Role composition supplies the complete items for adjudication.
  Existing concern and privilege matching determines each item's outcome.
  [Solution Architect instruction][role-task]
  [Framework §§2–5.1 and 11][framework] · [Policy §§2–3.5][policy]
- **Pre-repository Role authority — RESOLVED by Solution Architect decision.**
  The immutable bootstrap policy defines the restricted Bootstrap Role as an
  AuthorisationProfile specialisation, the eligible deployment identities and
  only the privileges necessary for essential bootstrap and recovery. Themis
  verifies the identity and its eligibility for the Role independently of
  PostgreSQL, Kleio and other Harmonia services. The Role follows the established
  composition and complete-profile-item adjudication semantics. Bootstrap authority
  is unavailable during normal OPERATIONAL operation even while valid credentials
  remain present. The bootstrap policy has no operational Policy Repository
  authority. [Solution Architect instruction][bootstrap-task]
  · [Framework §9.1][framework] · [Policy §3.6][policy]
- **Passport lifecycle and identity — RESOLVED by Solution Architect decision.**
  Authentication is separately provided using standards-based OIDC/OAuth.
  Keycloak with PostgreSQL is the default development, test and POC provider
  through a provider-independent integration. The production provider remains
  uncommitted. An optional future `Themis.Identity` facade is outside
  `software-0.0.0`. Central verifies trusted identity evidence and owns
  authoritative Role eligibility and selection, Passport issuance, renewal,
  validity and revocation. Each Passport identifies one eligible Role. Role
  changes terminate the prior Passport irrevocably, and eligibility withdrawal
  revokes affected Passports. The Satellite verifies current authority, resolves
  the selected Role's composition and adjudicates locally. The host enforces the
  decision. Known revocation withholds affected grants immediately, including on
  presentation of a retained Passport. Validity and revocation changes reach
  Satellites even with unchanged policy definitions. The existing signed
  full-repository and heartbeat contracts apply. Propagation and verification
  mechanisms are engineering choices within those contracts.
  [Solution Architect instruction][passport-task] · [Identity-provider guideline][identity-guide]
  · [Framework §§2, 5–7 and 11][framework] · [Policy §§3.2 and 3.5][policy]
- **IU compatibility and trusted facts.** Adjudicate migration if existing
  governed IU requirements contain masks without equivalent concrete Topics.
  Resolve trusted sources for each in-scope IU-less or pre-persistence boundary
  and the governed ACCESS, CHANGE and FORWARD vocabulary correspondence. The
  candidate protects the exact referenced revision and preserves Krites without
  choosing a conversion or a new authority. [Framework §§3A.2–3A.3, 4 and 11][framework]
  · [Policy §§3.4 and 7][policy]
- **Control recovery evidence.** Retain Kybernetes §10's open items for
  exclusivity and reconciliation during partitions, control freshness/rejoin,
  and the qualified signals for automatic clearance. Preserve the decided
  halt and recovery invariants when specifying those boundaries. The Python
  participation path and comparable cross-language Audit Satellite details
  retain their stated standing. [Kybernetes §10][kybernetes]
  · [Kleio §§5 and 7][kleio]

The proposed carry-forward allocates Passport propagation/verification mechanics
and the first operational control/audit boundary to Themis Foundation and its
owning integration increments. The exact IU facts, migration and vocabulary
correspondence need explicit treatment before affected consumers rely on them.
Kybernetes owns its control and clearance evidence, and Kleio owns authoritative
capture and replay reconciliation. Verify these obligations within the affected
assignments. The proposal preserves any outstanding architectural decision on
those boundaries for explicit disposition.

The earlier independent review remains a navigation aid for these questions.
Its draft verdict supplies no authority over the accepted design inputs.
[Candidate 004 review][predecessor-review]

<a id="dr-7"></a>
## DR-7 — Exact candidate, release correspondence and review boundary

The amended Markdown patch and derived manifest identify the exact review
candidate in this iteration. The Role decision revises seven elements already
in scope, including the existing AuthorisationRole DataObject and Passport
Principle. The Bootstrap Role amendment updates only the existing Themis
element relative to the Role specialisation candidate. The Passport lifecycle
amendment revises three elements already in scope, the Themis component, Passport
Availability Principle and Operational Passport Currency capability. Final review
aligned the existing authoritative-establishment constraint with those accepted
decisions. Central owns establishment and renewal. The Satellite verifies
current authority and withholds affected grants when necessary authority fails.
This removes the obsolete issuance qualification from that constraint. The
cumulative patch changes 28 of 6,563 existing elements. Their canonical and
Exchange identities, 9,427 relationships, 1,304 Views, navigation and Exchange
organisation are preserved. Reconstruction, canonical and manifest checks,
Exchange XSD/reference validation, local links, HTML reader smoke and
reproducibility, and narrative RAD source checks passed. [Review patch][patch]
· [Exchange candidate][exchange] · [Verification][checks]
· [Final review preparation Report][final-report]
· [Preceding Passport lifecycle candidate][prior-passport-patch]
· [Passport lifecycle reconciliation report][passport-report]
· [Prior Bootstrap Role candidate][prior-bootstrap-patch] · [Prior Role specialisation candidate][prior-role-patch]
· [Initial candidate][previous-patch]

Archi 5.10 imported the exact review Exchange, saved a native model and exported
a no-edit return. Strict transport verification **failed** on relationship and View
record drift. The comparison retained all identifiers and reported differences
in 6,507 of 9,427 relationship records and 15 of 1,304 View records. The returned
XML and raw comparison support explicit disposition of the observed differences.
Solution Architect workbench inspection remains open. The ArchUnit reactor
executed zero tests and that verification is **unresolved** until an applicable
disposition or test result exists. The broader tooling run on the preceding
candidate reached its 420-second bound with 46 completed tests. The 27 focused
evidence and release tests passed for this review candidate.
[Transport and test evidence][checks]

The current branch has two different Topic/TopicMask provenance locators and
its live canonical validation fails on the missing retained input. The verified
1.1.26 tree at `dc30cfbc` excludes those branch differences. Static file-scope
comparison found no overlap with the pending predecessor patches. DR-5's exact
locator correction retains its owning transition and apply-once qualification.
The eventual predecessor and regenerated manifest still require exact replay
and review. [Accepted baseline][origin] · [Topic locator and review order][topic-order]

Before incorporation, obtain Solution Architect disposition on the exact
integrated candidate, predecessor and outstanding verification. The governed
patch allocation, publication and confirmation of the incorporated result belong
to the later transition. [Review Praxis §6][closure-praxis]

**Committed-predecessor reconstruction · submitted for review.** Architecture
1.1.28 is committed and registered at `ab90d7699ccb6169b4b6010681cd989335a7532c`.
Its closure receipt, source postimages and frozen and current publications
match the commit. The 28 reviewed element edits replay with identical preimages
and postimages. The generated Manifest was rebuilt against 1.1.28. The exact
Exchange preserves 6,563 element identities, 9,427 relationships and endpoints,
1,304 authored Views, 8,466 source bindings and navigation. Registered 1.1.27/002
retired the former ArchUnit requirement. The exact candidate's Archi no-edit
round trip completed. Strict transport remains **FAIL** with zero previously
uncharacterised differences against the accepted paired evidence. Fifty-two
focused tests passed. The broader run timed out. The isolated identity
diagnostic failure matches the 1.1.28 control. Earlier paragraphs record the
original review. The current candidate, verification qualifications and conditional incorporation
steps are linked below. Exact-result inspection and Solution Architect disposition
remain pending. [Registered 1.1.28][registered-predecessor]
· [Reconstruction and proposed dispositions][committed-reconstruction]
· [Reconstruction Report][committed-report]

**Solution Architect disposition, 2026-12-04.** Approved the scoped semantic
standing wording for 24 continuing elements and the historical wording for
Criterion, PEP-Criteria and AuthorisationRole Criteria Are Additive. AX-07
uses `Canonical` under DR-2. The isolated revised candidate preserves
currentness, other standing attributes, identities, source bindings and
historical content. The full patch and the earlier patch plus the corrections
replay to identical postimages. Three descriptions and 28 semantic-standing
properties account for the Exchange delta from the prior candidate.
[Correction approval and Task][correction-task] · [Revised patch][revised-patch]
· [Revised candidate verification][revised-checks]

The isolated revised candidate passed canonical, graph, View, navigation, Exchange,
documentation and release-integrity checks and 52 focused tests. The isolated
identity diagnostic reproduced the inherited failure. A fresh actual Archi
no-edit round trip completed. Strict transport **FAIL** has zero previously
uncharacterised differences. The earlier broader and supplemental normalised
workbench timeouts remain recorded qualifications. This evidence preceded
Stage 1 authorisation.
[Exchange candidate][revised-exchange] · [Revised candidate verification][revised-checks]
· [Correction Report][correction-report]

**Stage 1 incorporation and verification.** The Solution Architect authorised
the accepted revised patch and dispositions on 2026-12-04. All 28 working-tree
Continuum definitions and the regenerated Manifest match the approved postimage
hashes. The regenerated Exchange is byte-identical to the accepted candidate.
It preserves 6,563 element identities, 9,427 relationships and endpoints, 1,304
authored Views and 8,466 source bindings. All 18 regenerated documentation
artifacts match the accepted review bytes. The 52 focused tooling tests passed.
[Stage 1 authorisation][stage-1-task] · [Source postimages][stage-1-postimages]
· [Stage 1 validation][stage-1-checks]

The exact Exchange retains the reviewed Archi transport **FAIL** with zero
previously uncharacterised differences. The inherited historical-identity
diagnostic **FAIL** reproduced. The earlier broader tooling and supplemental
workbench **TIMEOUT** outcomes and the retired ArchUnit gate's historical
zero-test outcome retain their accepted qualifications. At the end of Stage 1,
release authority recorded 1.1.28 / 1.1.27 and the exact result was submitted
for Solution Architect review. [Working-tree inventory][stage-1-inventory]
· [Stage 1 Report][stage-1-report]

**Stage 2 allocation and publication.** The Solution Architect accepted the
exact Stage 1 result and its recorded qualifications on 2026-12-04, and
authorised the single `1.1.28 → 1.1.29` patch allocation and governed
publication. All three destinations were absent at preflight and publication
entry. The governed increment ran once. All 28 Stage 1 definition postimages
match. The root Manifest changed only in its release heading. The 19 governed
artifacts pass generation-backed checks. Both published Exchange copies match
and differ from the accepted Stage 1 Exchange only in the model-level release
value. Reader and narrative correspondence preserves all governed content,
with release labels, publication-relative links and derived hashes updated.
The 1.1.28 and frozen 1.1.25 publications match their recorded digests.
[Stage 2 authorisation][stage-2-task] · [Allocation receipt][stage-2-release]
· [Publication inventory][stage-2-publications] · [Stage 2 validation][stage-2-checks]

The accepted verification qualifications carry forward within their reviewed
scope. The historical Archi no-edit evidence corresponds to the accepted Stage 1
input. DR-6 obligations and DR-8 Minutiae and provenance treatment retain their
accepted qualifications. The exact Stage 2 result was submitted for Solution
Architect review before HCRL closure. [Stage 2 working-tree inventory][stage-2-inventory]
· [Stage 2 Report][stage-2-report]

### Final closure verification

The [Solution Architect's final instruction][closure-confirmation] confirms
Stage 1 and Stage 2 with their recorded qualifications and authorises
registration under [Architecture Review Praxis §6][closure-praxis]. All 83
paths in the accepted Stage 2 working-tree inventory match the committed
snapshot, including the 28 approved definition postimages, the regenerated
Manifest and all 19 Architecture 1.1.29 publication files. The 19 Architecture
1.1.28 and 19 frozen 1.1.25 publication files also match their recorded
hashes. Fresh read-only canonical, Exchange, navigation, documentation and
release-integrity checks passed. The Exchange preserves 6,563 element
identities, 9,427 relationships and endpoints, 1,304 authored Views and
8,466 source bindings. Its only difference from the accepted Stage 1
Exchange is the model-level release value. [Final validation][closure-validation]

The strict Archi transport **FAIL** retains its recorded scope with zero
previously uncharacterised differences. The inherited historical-identity
diagnostic **FAIL**, prior tooling **TIMEOUT** results and the historical
ArchUnit zero-test outcome retain their accepted qualifications. The named
ArchUnit requirement was retired in Architecture 1.1.27. DR-6 deferred
obligations and DR-8 Minutiae and historical timestamp qualifications are
preserved. HEAD and the index retain their entry state.
[Closure receipt][closure-receipt] · [Exact changed-file inventory][closure-inventory]

<a id="dr-8"></a>
## DR-8 — Bounded Minutiae

The original, Role specialisation, Bootstrap Role, Passport lifecycle and final
review preparation Tasks and Reports support this decision record. Their
Task-Issued-At events and filename prefixes
remain UNRESOLVED because the attributable instruction-entry timestamps were
unavailable. Preserve these
qualifications for Solution Architect closure treatment. The retained
pre-amendment DRPs and candidate trace the superseded association.
[Original Task][task] · [Original Report][report] · [Role amendment Task][role-task]
· [Role amendment Report][role-report] · [Pre-amendment Framework][prior-framework]
· [Pre-amendment Policy][prior-policy]
· [Bootstrap Role Task][bootstrap-task] · [Bootstrap Role Report][bootstrap-report]
· [Passport lifecycle Task][passport-task] · [Passport lifecycle Report][passport-report]
· [Final review preparation Task][final-task] · [Final review preparation Report][final-report]

**Stage 1 disposition.** The Solution Architect accepted the bounded Minutiae
with qualifications. The recovered original events for the Passport lifecycle
and final review preparation Tasks remain supplementary evidence. The original
Task records and filenames are preserved. The original infrastructure
reconciliation, Role specialisation and Bootstrap Role Task events and filename
prefixes remain unresolved. [Stage 1 authorisation][stage-1-task]
· [Timestamp correspondence][committed-reconstruction]

```text
Minutiae-Accepted: Yes
Comment: The Stage 1 instruction accepts the bounded group with two supplementary recovered events and three unresolved original events and prefixes.
```

[origin]: ../1.1.26/hcrl-1.1.26-001.complete.md
[archunit]: ../../review/1.1.27/hcrl-1.1.27-002.pending.md
[topic-order]: ../../review/1.1.28/hcrl-1.1.28-001.pending.md#dr-10
[release-policy]: ../../../governance/architecture-release-policy.md
[closure-praxis]: ../../../governance/architecture-review-praxis.md#6-confirm-and-complete-the-transition
[task]: ../../evidence/1.1.29/001/before/ai-agent-tasks/unresolved-infrastructure-continuum-reconciliation.md
[framework]: ../../evidence/1.1.29/001/after/passport-lifecycle/amended-drps/DRP-Authentication-Authorisation-Framework.Draft.000.010.md
[prior-framework]: ../../evidence/1.1.29/001/before/accepted-inputs/DRP-Authentication-Authorisation-Framework.Draft.000.010.md
[policy]: ../../evidence/1.1.29/001/after/passport-lifecycle/amended-drps/DRP-Themis-Policy-Encapsulation-and-Adjudication.Draft.000.009.md
[prior-policy]: ../../evidence/1.1.29/001/before/accepted-inputs/DRP-Themis-Policy-Encapsulation-and-Adjudication.Draft.000.009.md
[kybernetes]: ../../evidence/1.1.29/001/before/accepted-inputs/DRP-Kybernetes-Reference-Architecture.Draft.000.007.md
[kleio]: ../../evidence/1.1.29/001/before/accepted-inputs/DRP-Kleio-Audit-Agent-and-Satellite.Draft.000.003.md
[logging]: ../../evidence/1.1.29/001/before/accepted-inputs/DRP-Harmonia-Logging-Architecture.Draft.000.005.md
[coherence]: ../../../continuum/motivation/constraint/7cdbc752ca2e4ebf9ee5acff84fd7400.md
[predecessor-review]: ../../offline-design/Themis-Architecture-Reconciliation-Candidate-004-Independent-Review.md
[identity-guide]: ../../../continuum/strategy/course-of-action/implementation-guideline/f8874dd3bc5c4b68b1ece4eb2859d1d9.md#architectural-content
[elements]: ../../evidence/1.1.29/001/after/final-review/element-reconciliation.json
[patch]: ../../evidence/1.1.29/001/after/final-review/infrastructure-continuum.proposed.patch
[prior-passport-patch]: ../../evidence/1.1.29/001/after/passport-lifecycle/infrastructure-continuum.proposed.patch
[prior-bootstrap-patch]: ../../evidence/1.1.29/001/after/bootstrap-role/infrastructure-continuum.proposed.patch
[prior-role-patch]: ../../evidence/1.1.29/001/after/role-specialisation/infrastructure-continuum.proposed.patch
[previous-patch]: ../../evidence/1.1.29/001/after/infrastructure-continuum.proposed.patch
[exchange]: ../../evidence/1.1.29/001/after/final-review/Harmonia-Architecture.candidate.xml.gz
[checks]: ../../evidence/1.1.29/001/after/final-review/validation-results.json
[report]: ../../evidence/1.1.29/001/after/ai-agent-reports/20261203T222929Z-infrastructure-continuum-reconciliation.md
[role-task]: ../../evidence/1.1.29/001/before/ai-agent-tasks/unresolved-themis-role-specialisation.md
[role-report]: ../../evidence/1.1.29/001/after/ai-agent-reports/20261203T224540Z-themis-role-specialisation.md
[bootstrap-task]: ../../evidence/1.1.29/001/before/ai-agent-tasks/unresolved-themis-bootstrap-role.md
[bootstrap-report]: ../../evidence/1.1.29/001/after/ai-agent-reports/20261203T225429Z-themis-bootstrap-role.md
[passport-task]: ../../evidence/1.1.29/001/before/ai-agent-tasks/unresolved-themis-passport-lifecycle-and-identity.md
[passport-report]: ../../evidence/1.1.29/001/after/ai-agent-reports/20261203T231755Z-themis-passport-lifecycle-and-identity.md
[final-task]: ../../evidence/1.1.29/001/before/ai-agent-tasks/unresolved-infrastructure-final-review-preparation.md
[final-report]: ../../evidence/1.1.29/001/after/ai-agent-reports/20261203T233232Z-infrastructure-final-review-preparation.md
[registered-predecessor]: ../1.1.28/hcrl-1.1.28-001.complete.md
[committed-reconstruction]: ../../evidence/1.1.29/001/after/committed-predecessor-reconstruction/proposed-incorporation.md
[committed-report]: ../../evidence/1.1.29/001/after/ai-agent-reports/20261204T033733Z-reconstruct-infrastructure-from-committed-1-1-28.md
[correction-task]: ../../evidence/1.1.29/001/before/ai-agent-tasks/20261204T035020Z-apply-approved-infrastructure-corrections.md
[revised-patch]: ../../evidence/1.1.29/001/after/approved-corrections-candidate/infrastructure-continuum.revised.patch
[revised-exchange]: ../../evidence/1.1.29/001/after/approved-corrections-candidate/Harmonia-Architecture.candidate.xml.gz
[revised-checks]: ../../evidence/1.1.29/001/after/approved-corrections-candidate/validation-results.json
[correction-report]: ../../evidence/1.1.29/001/after/ai-agent-reports/20261204T035739Z-apply-approved-infrastructure-corrections.md
[stage-1-task]: ../../evidence/1.1.29/001/before/ai-agent-tasks/20261204T042301Z-stage-1-apply-and-verify.md
[stage-1-checks]: ../../evidence/1.1.29/001/after/stage-1/validation-results.json
[stage-1-postimages]: ../../evidence/1.1.29/001/after/stage-1/source-postimages.json
[stage-1-inventory]: ../../evidence/1.1.29/001/after/stage-1/changed-file-inventory.json
[stage-1-report]: ../../evidence/1.1.29/001/after/ai-agent-reports/20261204T042902Z-stage-1-apply-and-verify.md
[stage-2-task]: ../../evidence/1.1.29/001/before/ai-agent-tasks/20261204T051205Z-stage-2-allocate-and-publish.md
[stage-2-release]: ../../evidence/1.1.29/001/after/stage-2/release-increment.json
[stage-2-publications]: ../../evidence/1.1.29/001/after/stage-2/publication-inventory.json
[stage-2-checks]: ../../evidence/1.1.29/001/after/stage-2/validation-results.json
[stage-2-inventory]: ../../evidence/1.1.29/001/after/stage-2/changed-file-inventory.json
[stage-2-report]: ../../evidence/1.1.29/001/after/ai-agent-reports/20261204T051854Z-stage-2-allocate-and-publish.md
[closure-confirmation]: ../../evidence/1.1.29/001/before/final-closure/solution-architect-confirmation.md
[closure-pending]: ../../review/1.1.29/hcrl-1.1.29-001.pending.md
[closure-receipt]: ../../evidence/1.1.29/001/after/final-closure/closure-receipt.json
[closure-validation]: ../../evidence/1.1.29/001/after/final-closure/validation-results.json
[closure-inventory]: ../../evidence/1.1.29/001/after/final-closure/changed-file-inventory.json
