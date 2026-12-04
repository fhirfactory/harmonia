<!-- Copyright (c) 2026 Mark Hunter. SPDX-License-Identifier: GPL-3.0-or-later -->

| Decision Review | Subject | Solution Architect Disposition | Comment |
| --- | --- | --- | --- |
| [DR-1](#dr-1) | Themis authorisation model and supersession | Pending | Proposed acceptance of the scoped Passport, Criteria and PEP reconciliation. Preserve provider enforcement and the DR-6 request-fact qualifications. |
| [DR-2](#dr-2) | Themis distributed authority and essential recovery | Pending | Proposed acceptance of Central/Satellite authority, direct repository persistence and the bounded AX-07 journal treatment. Verify propagation and recovery in the Themis increment and journal import in Kleio. |
| [DR-3](#dr-3) | Kybernetes operational authority and shared PostgreSQL allocation | Pending | Proposed acceptance of the separate stores, halt and automatic verified recovery. Carry control freshness, partition and readiness evidence to DR-6 and its owning increment. |
| [DR-4](#dr-4) | Kleio capture and the Petasos recovery boundary | Pending | Proposed acceptance of mandatory capture and durable-work separation, including retirement of shared Artemis audit staging. Verify the integrations in their owning increments. |
| [DR-5](#dr-5) | Independent Logging and recovery diagnostics | Pending | Proposed acceptance of the independent Logging contracts and source-local diagnostics. Preserve the existing BL-0012 scope and later persistence and supervision verification. |
| [DR-6](#dr-6) | Effective Policy composition and remaining authority decisions | Effective composition, Bootstrap Role and Passport lifecycle/identity resolved by Solution Architect | Proposed acceptance with explicit carry-forward for unresolved IU facts, control recovery and cross-language participation. |
| [DR-7](#dr-7) | Exact candidate, release correspondence and review boundary | Pending | Proposed hold on incorporation and closure pending the actual accepted predecessor, verification treatment and confirmation of the exact resulting candidate. |
| [DR-8](#dr-8) | Bounded Minutiae | Pending | Proposed acceptance with qualification for the unavailable Task issuance events and filename prefixes. |

# HCRL 1.1.29 / 001 — Foundational infrastructure Continuum reconciliation

**Status.** Pending Solution Architect review of a proposed Markdown Continuum
revision. The five DRPs and the Role, Bootstrap Role and Passport lifecycle
decisions are accepted design inputs. The closure dispositions in the Comment
column are proposals for Solution Architect review of the integrated result.
[Final review preparation Task][final-task]

**Origin.** Accepted Architecture **1.1.26**, Git `dc30cfbc`, Continuum tree
`787ca1cc5c7fb5658ccebdf7c17335a5b41b74d9`. The completed 1.1.26 record
retains the 1.1.25 frozen publications. [Accepted baseline][origin]

**Review locator.** 1.1.29/001 is proposed and unallocated. Architecture 1.1.26
is the current accepted release and the verified source of this candidate.
1.1.27/002 proposes the separate ArchUnit requirement retirement and is pending.
1.1.28/001 records accepted Topic/TopicMask content with qualified incorporation
and closure pending the accepted 1.1.27 predecessor. If those separate
transitions close in the governed order, the infrastructure change is the
proposed 1.1.28 → 1.1.29 patch. Establish the actual accepted 1.1.28 tree and
revalidate against it before incorporation. [1.1.27/002][archunit]
· [1.1.28/001 DR-10][topic-order] · [Release policy][release-policy]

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

```text
Minutiae-Accepted: [awaiting Solution Architect entry: Yes | No]
Comment: [awaiting Solution Architect / ARB comment]
```

[origin]: ../../register/1.1.26/hcrl-1.1.26-001.complete.md
[archunit]: ../1.1.27/hcrl-1.1.27-002.pending.md
[topic-order]: ../1.1.28/hcrl-1.1.28-001.pending.md#dr-10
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
