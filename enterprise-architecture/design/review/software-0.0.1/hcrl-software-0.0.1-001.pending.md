<!-- Copyright (c) 2026 Mark Hunter. SPDX-License-Identifier: GPL-3.0-or-later -->

| Decision Review | Subject | Solution Architect Disposition | Comment |
| --- | --- | --- | --- |
| [DR-1](#dr-1) | Logging allocation and correspondence to accepted Architecture | Scope directed in the operative instruction; canonical treatment and exact draft review pending | Include PostgreSQL/JDBC recovery and basic Grafana in software-0.0.1. Full Kybernetes control integration remains in software-0.0.2. |
| [DR-2](#dr-2) | Logging Retrieval API as the Grafana PEP | Not recorded | Review the candidate incorporating the directed API boundary. Trusted operator-context and database grants require a conforming implementation binding. |
| [DR-3](#dr-3) | Blocked-call lifecycle and exhausted persistence recovery | Both decisions conveyed in the operative instruction; exact candidate review pending | Bounded orderly shutdown with explicit unconfirmed expiry. Report supported permanent loss after unrecoverable failure. |
| [DR-4](#dr-4) | Verification specification and downstream evidence | Not recorded | Review the maintained plan and its live/System evidence boundaries. |
| [DR-5](#dr-5) | Bounded Minutiae | Not recorded | Source correspondence, candidate-document checks and unresolved original instruction times. |
| [DR-6](#dr-6) | Structured, zero-PHI Logging and governance reconciliation | Source-prevention direction conveyed in the operative instruction; exact candidate and governance proposal pending | Review the bounded Invariant 7 proposal and independent evidence for source, ingestion and retrieval. |

# HCRL — Logging delivery preparation

**Target** · `software-0.0.1/001`. Originating work specification
[exact BL-0012 revision 000.002 working-copy source][prior-bl]. Current review candidates are
[BL-0012 revision 000.006][bl], [Draft 000.009][draft] and
[Test Plan revision 000.004][plan]. Their direct predecessors are
[BL-0012 revision 000.005][lifecycle-predecessor-bl], [Draft 000.008][lifecycle-predecessor-draft]
and [exact Test Plan revision 000.003 source][lifecycle-predecessor-plan].
The [prior pending HCRL text][lifecycle-predecessor-review] is preserved in
this iteration. [DR-3 instruction][lifecycle-task] · [Preparation Report][lifecycle-report]

**Originating review basis** · Accepted Architecture [RAD 1.1.40][rad] and its
[1.1.29 Logging dispositions][logging]. The accepted software predecessor
is [software-0.0.0][foundation], local tag `software/v0.0.0` peeling to
`d323b610416e2218f30c72c403d62b2490c2fa51`. Originating branch
`feature/BL-0012-Logging-Initial-Implementation`, HEAD
`131240d49d6782917bb6b639db694c255d66b1d9`, tree
`e3d4ceb14dfcb6acf499a8fb8be93b2d4afef30e`, with the separately recorded
BL-0012 index and working-copy states. This iteration submits documents
for review. Integrated implementation candidate, component and solution-wide
runtime results, release authority and final confirmation await the
applicable later governed activity. [Operative instructions][task]

**Linked Architecture review** · [Proposed Architecture 1.1.41/001][logging-architecture-review]
reconciles software DR-1 with [Architecture DR-1][architecture-allocation],
software DR-2 with [Architecture DR-2][architecture-retrieval], software DR-3
with [Architecture DR-3][architecture-lifecycle], and software DR-6 with
[Architecture DR-4][architecture-privacy] and [DR-5][architecture-history].
Architecture 1.1.40 was the originating review basis. The numbered
software DRs retain that review history. Architecture 1.1.41 subsequently
reconciled and accepted the Logging architecture in the [completed
Architecture HCRL][architecture-accepted]. It supplies the accepted
Logging authority for subsequent software review. The software HCRL and
candidate documents remain pending review. Implementation requires its
own assignment.

<a id="dr-1"></a>
## DR-1 — Logging allocation and correspondence to accepted Architecture

The Solution Architect's decision conveyed in the [initial instruction][task]
places end-to-end Logging in `software-0.0.1`, including transactions and
recovery on the existing Harmonia-core PostgreSQL HA pair and basic
governed Grafana retrieval. It keeps full Kybernetes operational control
in `software-0.0.2`. These allocations are incorporated in the draft
work specification and offline design. The instruction authorises
preparation and review.

[Accepted Foundational Logging][foundational] already establishes the
logging stack, including JDBC and governed Grafana, for the alpha. The
same text explicitly places both outside the bounded initial BL-0012 scope.
[DR-5][logging] preserves that scope and the [Roadmap][roadmap] retains the
same exclusion for revision 000.001. The scope conflict concerns the
allocation of established capabilities to BL-0012, with runtime
responsibilities and delivery semantics preserved. **Requested disposition**
· Confirm the governing treatment of the older scope assertion and any
bounded update to canonical and roadmap wording. If that treatment
requires an accepted Architecture change, establish its separate
Architecture-target review and release correspondence before dependent
application. This software iteration records the conflict and the actual
drafts.

Review correspondence applies AX-04, AX-05/06, AX-07, AX-08, AX-10,
AX-14/15, AX-17 and AX-18. The selected engines provide machinery while
Harmonia retains acceptance, persistence, information and policy authority.
The existing HA pair retains distinct governed stores. Transport,
acceptance, commit, observation and control retain separate semantics.
Qualified loss and uncertainty remain visible. Logging evidence informs
later supervision without conveying control or Kleio capture authority.
[Shared HA allocation][ha] · [Themis DesignNote][themis-design] ·
[Kleio DesignNote][kleio-design] · [Controlled Service Recovery][control] ·
[Axioms][axioms]

<a id="dr-2"></a>
## DR-2 — Logging Retrieval API as the Grafana PEP

Draft 000.006 left enforcement placement open. The [operative
instruction][phi-task] directs an explicit boundary: Grafana obtains
LogEvents only through the Logging Retrieval API, which acts as PEP.
Grafana has no direct access to authoritative Logging PostgreSQL tables.
The API establishes trusted operator context, enforces the applicable
Themis Foundation decision and authorised scope, and separately validates
PHI exclusion before release. It fails closed when applicable authority or
disclosure validation is unavailable. Database grants, Grafana permissions
and dashboard restrictions supplement those checks. Application acceptance,
commit and authorised release each retain their own evidence.

[Draft §5.1][grafana] and [BL-0012 AC-11][bl-retrieval] incorporate the
direction for review. The API is a logical boundary. Its deployment,
operator-context binding, data-source integration and least-privilege
PostgreSQL grants remain implementation dependencies. Themis's current
authority and IU-less trusted-fact obligations apply. Escalate any
unestablished authority, delegation, governed vocabulary or architectural
dependency. The established Logging Feature requires governed Grafana
retrieval and supplies no conflicting direct-database requirement.
**Requested disposition** · Review the exact candidate and confirm any
needed Architecture-target incorporation for the new explicit PEP boundary
under Software Development Praxis §5. This pending software review does not
incorporate a canonical change.
[Foundational Logging][foundational] · [Themis DesignNote][themis-design] ·
[RAD 1.1.29 DR-6][qualifications] · [Foundation acceptance][foundation]

<a id="dr-3"></a>
## DR-3 — Blocked-call lifecycle and exhausted persistence recovery

The Solution Architect resolved both open questions in the
[operative instruction][lifecycle-task]. The [previous pending
text][lifecycle-predecessor-review] preserves their earlier unresolved
standing. [Draft 000.009][draft], [BL-0012 revision 000.006][bl] and
[Test Plan revision 000.004][plan] incorporate the following decisions
for exact-result review.

### DR-3A — Synchronous Logging during shutdown

Orderly application shutdown provides a configurable, bounded grace
period for outstanding WARN/ERROR LogEvents. Only a valid correlated
Log-Central application acceptance ACK can complete them successfully.
At expiry, remaining operations terminate explicitly unconfirmed.
Transport ACK, console output and expiry confer no acceptance.
Interruption preserves the same success boundary. Forced termination
provides no delivery or completion guarantee. PHI-safe essential
shutdown diagnostics use independent Local-Logger. Ordinary synchronous
waits retain their existing acceptance contract, with no grace interval
or silent abandonment. Lifecycle, cancellation and concurrency
mechanisms remain delegated. [Draft §3.3][shutdown] · [BL-0012 AC-2][bl-shutdown]

### DR-3B — Exhausted persistence recovery

Log-Central assumes responsibility before ACK and retains it throughout
recoverable impairment. Continue recovery and applicable retransmission
while feasible, subject to bounded capacity and upstream backpressure.
Same-event replay remains permissible under the existing duplicate-tolerant
contract. Permanent loss of an already-acknowledged event is permissible
following unrecoverable infrastructure failure when evidence establishes
that recovery is impossible and the loss is confirmed. Report confirmed
loss through available PHI-safe channels and expose its qualified basis
and scope for later Kybernetes integration. Keep acceptance, pending
persistence, confirmed commit, confirmed rollback, indeterminate outcome
and confirmed permanent loss distinct. An unknown commit result cannot
establish loss or persistence. This decision supplies no authority for
mandatory satellite journals, exactly-once delivery or new persistence
infrastructure. [Draft §3.1][write-contract] · [BL-0012 AC-9][bl-loss-evidence] ·
[BL-0012 AC-10][bl-write-recovery]

### Architecture correspondence and remaining verification

Accepted RAD 1.1.29 DR-5 and the [acknowledgement Feature][receipt-feature]
describe synchronous completion in terms of application acceptance.
Read as unconditional over orderly shutdown, their wording leaves the
new explicit unconfirmed termination unrepresented. The refinement
preserves the meaning of successful receipt. Record this wording
correspondence for any required Architecture-target incorporation before
dependent software closure. No canonical wording is applied here.
[Qualified recovery][recovery-feature] and [BackpressureHandled][pressure-feature]
align with evidence-based classification, feasible recovery and bounded
capacity. AX-10 addresses distributed failure and ongoing work. AX-14
and AX-15 support separate receipt, transaction and loss evidence. AX-07
preserves protected diagnostics. AX-17 and AX-18 preserve release and
operational authority boundaries. There is no new persistence or
operational-control allocation. [RAD 1.1.29 DR-5][logging] · [Axioms][axioms]

The [Test Plan][plan] adds supported process shutdown and interruption
observations and a controlled permanent-loss reporting case. Live HA
verification still establishes recoverable impairment, failover,
restoration and backpressure. The controlled loss case cannot establish
unrecoverable PostgreSQL infrastructure failure. Verify the lifecycle
hook, grace configuration, and an independent loss or uncertainty
witness against the exact implementation candidate. These are
implementation and verification dependencies, distinct from the two
recorded directions and from acceptance of the prepared documents.

<a id="dr-4"></a>
## DR-4 — Verification specification and downstream evidence

The [candidate plan][plan] maps all BL-0012 criteria to stable case IDs
and preserves its predecessor’s cases and vector bindings. It adds
a source-construction case and strengthens independent Local-Logger and
Log-Satellite probes. The plan distinguishes observed structured event
construction from ingress checks, independent disclosure validation and
direct database isolation under the deployed Grafana identity. It requires live JGroups, PostgreSQL HA, applicable Themis and Grafana for the claims
at their actual boundaries. Controlled fixtures verify only their named
behaviour. The plan distinguishes the complete Harmonia System scenarios
from independent Logging integration. Logging must expose source, scope,
freshness, delivery and commit/recovery evidence now. Authority for
integrated readiness, processing permission, halt and clearance stays
with the later Kybernetes increment. The separate Kleio Audit obligations
retain their existing allocation. Missing fault witnesses or unavailable
System dependencies are subject to the applicable verification disposition
at candidate submission. No runtime acceptance result is asserted.

**Requested disposition** · Review the plan with the exact work
specification and offline design. Confirm the parent System Test Plan
reference when the Logging plan's standing is established.
[System Test Plan][system] · [Software Development Praxis][praxis]

<a id="dr-5"></a>
## DR-5 — Bounded Minutiae

Supporting matters include the [Task record][task], [preparation
Report][report], [worktree predecessor reconstruction][patch], the
[PHI retrieval Task][phi-task] and [Report][phi-report],
[structured Logging Task][structured-task] and [Report][structured-report],
[DR-3 Task][lifecycle-task] and [Report][lifecycle-report], and the bounded verification of source, links and test mapping. The original
interaction entry timestamps and corresponding Task filename prefixes
remain unresolved and require Solution Architect treatment before closure.
The [correspondence Task][git-correspondence-task] and
[Report][git-correspondence-report] record the reference preparation.
The [pre-correspondence HCRL][git-correspondence-predecessor] preserves
the prior reviewed bytes.

```text
Minutiae-Accepted: [awaiting Solution Architect entry: Yes | No]
Comment: [awaiting Solution Architect / ARB comment]
```

<a id="dr-6"></a>
## DR-6 — Structured, zero-PHI Logging and governance reconciliation

The [zero-PHI instruction][phi-task] established privilege-independent
exclusion and the separate retrieval PEP. The Solution Architect’s
accepted [structured Logging direction][structured-task] establishes
prevention at source as the primary measure. Applications construct
operational events from explicitly permitted diagnostic fields and
representations. Safe technical identifiers and predefined classifications
are permissible. Patient-identifying MRNs, unrestricted object rendering,
clinical payloads and unvalidated exception or diagnostic context content
are excluded. The rule applies to all levels and lifecycle conditions.
Sanitisation and validation remain additional protections. Local-Logger,
Log-Satellite and Log-Central enforce their applicable boundaries. DR-2
retains the independent retrieval-time control. These contracts are
represented in [Draft §§5.2–5.3][structured-design], [BL-0012 AC-6][structured-ac]
and [Test Plan revision 000.003][lifecycle-predecessor-plan]. This record attributes the agreed
direction to the instruction and leaves exact-result review pending.

The accepted [LoggingPrivacyConformance Feature][privacy] and
[Foundational Logging][foundational] support the zero-PHI outcome.
AX-04 keeps diagnostic meaning and validation obligations in Harmonia,
with implementation machinery delegated. AX-07 supports independent
enforcement from construction through disclosure. AX-06 and AX-18
preserve clinical information and Kleio Audit ownership. AX-14/15
preserve distinctions between unsafe or unchecked content, policy denial
or unavailability, acceptance, commit and release. AX-17 governs
competing current and historical wording. [Kleio DesignNote][kleio-design] ·
[Axioms][axioms]

### Bounded proposed governance reconciliation

1. **Invariant 7.** Retain the rule that PHI is excluded from non-clinical
   diagnostic logging. Replace the existing two enforcement bullets,
   subject to Architecture review and application authority, with the
   following wording:

   > Applications construct structured operational LogEvents using only
   > explicitly permitted, contextually safe fields and value
   > representations. Exclude patient-identifying information, including
   > MRNs, clinical payloads, arbitrary rendering and unchecked exception
   > or diagnostic context content. Apply the same rule across levels and
   > operating conditions.
   >
   > Enforce independent safe console, distributed admission and governed
   > disclosure controls. Sanitisation and validation are additional
   > safeguards. Failed checks suppress unsafe or unchecked content
   > without unsafe fallback or diagnostic echo.

   This removes the contradictory MRN example and the unconditional
   tool-name mandate. [Invariant 7][invariant-7] · [Software Development Praxis][praxis]
2. **Named helpers.** Treat `FhirSanitizer` and `PhiLogRouting`
   references as historical or optional examples of supporting controls,
   contingent on finding a conforming implementation and evidence of
   effectiveness. A prior targeted Git inventory found descriptions and
   test references but did not locate either exact implementation name.
   Do not apply the proposed wording change as a waiver of the maintained
   instructions. Resolve the currently named mechanism before dependent
   implementation. [Operational guidance][legacy-ops] · [Prior review Report][phi-report]
3. **PHI-bearing and privileged console proposals.** The rsyslog proposal
   says LogEvents may contain PHI. The export proposal makes the same
   claim for all three record domains. The PHI-aware plan proposes a
   configurable DEBUG/TRACE exception routed to a dedicated console
   appender. None supplies implementation authority for non-clinical
   operational Logging under the accepted direction. Preserve the
   original material. If separately authorised to annotate historical
   documents, add section-scoped supersession wrappers only to the
   affected PHI assertions and cite the accepted replacement.
   The deployment presence of any historical gated route remains
   unverified. [rsyslog §2.3][legacy-rsyslog] · [Export §2][legacy-export] ·
   [Export §5.1][legacy-export-release] · [PHI-aware plan][legacy-phi]
4. **Clinical information and Audit.** Keep clinical payload custody and
   governed evidentiary uses with their owning contracts. The historical
   operational note’s `ThemisAuditService` assignment cannot replace
   Kleio’s authoritative AuditEvent capture. Any authorised supersession
   of that paragraph should cite the accepted Kleio boundary and preserve
   the original wording. The Logging retrieval contract supplies no
   clinical, Provenance or Audit disclosure authority.
   [Operational guidance][legacy-ops] · [Kleio DesignNote][kleio-design]

**Requested disposition** · Adjudicate the bounded wording and any
separately authorised historical supersession. Apply maintained
architecture or normative governance changes only through the applicable
Architecture-target HCRL and release process, cross-linked from this
software iteration. Establish exact sources and the release mapping
before application. This candidate review leaves the accepted RAD and
maintained guardrails at their existing standing. The test and
implementation design must document permitted fields and representations
for reviewed call paths. Escalate any proposed governed public contract,
new authority or dependency beyond the existing allocation.

[prior-bl]: ../../evidence/software-0.0.1/001/before/bl-0012-000.002-worktree-source.patch
[bl]: ../../../backlog/BacklogItem-0012-Harmonia-Logging-Initial-Implementation.v000.006.md
[prior-draft]: ../../offline-design/DRP-Harmonia-Logging-Architecture.Draft.000.005.md
[draft]: ../../offline-design/DRP-Harmonia-Logging-Architecture.Draft.000.009.md
[grafana]: ../../offline-design/DRP-Harmonia-Logging-Architecture.Draft.000.009.md#51-governed-grafana-retrieval
[boundaries]: ../../offline-design/DRP-Harmonia-Logging-Architecture.Draft.000.009.md#9-boundary-points-for-subsequent-definition
[plan]: ../../../testing/plans/logging-test-plan.md
[test-issues]: ../../../testing/plans/logging-test-plan.md#adjudication-and-testability
[system]: ../../../testing/plans/system-test-plan.md
[praxis]: ../../../governance/software-development-praxis.md
[rad]: ../../register/1.1.40/hcrl-1.1.40-001.complete.md
[logging]: ../../register/1.1.29/hcrl-1.1.29-001.complete.md#dr-5
[qualifications]: ../../register/1.1.29/hcrl-1.1.29-001.complete.md#dr-6
[foundation]: ../../register/software-0.0.0/hcrl-software-0.0.0-001.complete.md
[roadmap]: ../../../implementation/harmonia-software-delivery-roadmap.md#roadmap
[foundational]: ../../../continuum/strategy/capability/ef724d5bd6514f2694c8303370f108cb.md#foundational-logging
[ha]: ../../../continuum/strategy/capability/feature/5201fc52992d4eaba0cd2e8efbc2c3f2.md#harmonia-core-postgresql-ha-pair
[control]: ../../../continuum/strategy/capability/ab05af1086b44ee3a866ff1beff76a5a.md#kybernetes-halt-and-recovery
[themis-design]: ../../../continuum/application/application-component/899d34ec491948b68aad09e507dea6d1.md#foundational-infrastructure-authorisation
[kleio-design]: ../../../continuum/application/application-component/fefda110e2274884ad58906733606efd.md#foundational-kleio-capture
[axioms]: ../../../governance/architectural-axioms.md
[task]: ../../evidence/software-0.0.1/001/before/ai-agent-tasks/unresolved-logging-design-and-verification-preparation-task.md
[report]: ../../evidence/software-0.0.1/001/after/ai-agent-reports/20261209T054607Z-logging-design-and-verification-preparation-report.md
[patch]: ../../evidence/software-0.0.1/001/before/bl-0012-000.002-worktree-source.patch
[previous-bl]: ../../../backlog/BacklogItem-0012-Harmonia-Logging-Initial-Implementation.v000.003.md
[previous-draft]: ../../offline-design/DRP-Harmonia-Logging-Architecture.Draft.000.006.md
[previous-plan]: ../../evidence/software-0.0.1/001/before/logging-test-plan-000.001-reviewed-source.patch
[previous-review]: ../../evidence/software-0.0.1/001/before/hcrl-software-0.0.1-001-before-phi-direction.patch
[bl-retrieval]: ../../../backlog/BacklogItem-0012-Harmonia-Logging-Initial-Implementation.v000.006.md#ac-11--governed-grafana-retrieval
[phi-task]: ../../evidence/software-0.0.1/001/before/ai-agent-tasks/unresolved-logging-phi-and-retrieval-revision-task.md
[phi-report]: ../../evidence/software-0.0.1/001/after/ai-agent-reports/20261209T055338Z-logging-phi-and-retrieval-revision-report.md
[privacy]: ../../../continuum/strategy/capability/feature/59773e0223744e3e8f90facd34b30d26.md
[invariant-7]: ../../../../AGENTS.md#invariant-7-zero-phi-diagnostic-logging
[legacy-ops]: ../../../../docs/operations/phi-sanitized-logging.md
[legacy-rsyslog]: ../../offline-design/DRP-Harmonia-Logging-Middleware-Strategy-rsyslog.md#23-architectural-and-deployment-boundaries
[legacy-export]: ../../offline-design/DRP-Logging-AuditEvent-Provenance-Governance-and-Export.md#2-existing-architectural-context-and-constraints
[legacy-phi]: ../../../../.junie/plans/harmonia-phi-aware-logging.md
[legacy-export-release]: ../../offline-design/DRP-Logging-AuditEvent-Provenance-Governance-and-Export.md#51-existing-themis-model-applies
[structured-predecessor-bl]: ../../../backlog/BacklogItem-0012-Harmonia-Logging-Initial-Implementation.v000.004.md
[structured-predecessor-draft]: ../../offline-design/DRP-Harmonia-Logging-Architecture.Draft.000.007.md
[structured-predecessor-plan]: ../../evidence/software-0.0.1/001/before/logging-test-plan-000.002-reviewed-source.patch
[structured-predecessor-review]: ../../evidence/software-0.0.1/001/before/hcrl-software-0.0.1-001-before-structured-direction.patch
[structured-task]: ../../evidence/software-0.0.1/001/before/ai-agent-tasks/unresolved-logging-structured-source-revision-task.md
[structured-report]: ../../evidence/software-0.0.1/001/after/ai-agent-reports/20261209T060107Z-logging-structured-source-revision-report.md
[structured-design]: ../../offline-design/DRP-Harmonia-Logging-Architecture.Draft.000.008.md#52-structured-phi-safe-logevents-at-source
[structured-ac]: ../../../backlog/BacklogItem-0012-Harmonia-Logging-Initial-Implementation.v000.005.md#ac-6--themis-security-privacy-and-information-integrity
[lifecycle-predecessor-bl]: ../../../backlog/BacklogItem-0012-Harmonia-Logging-Initial-Implementation.v000.005.md
[lifecycle-predecessor-draft]: ../../offline-design/DRP-Harmonia-Logging-Architecture.Draft.000.008.md
[lifecycle-predecessor-plan]: ../../evidence/software-0.0.1/001/before/logging-test-plan-000.003-reviewed-source.patch
[lifecycle-predecessor-review]: ../../evidence/software-0.0.1/001/before/hcrl-software-0.0.1-001-before-lifecycle-direction.patch
[lifecycle-task]: ../../evidence/software-0.0.1/001/before/ai-agent-tasks/unresolved-logging-dr3-lifecycle-revision-task.md
[lifecycle-report]: ../../evidence/software-0.0.1/001/after/ai-agent-reports/20261209T061356Z-logging-dr3-lifecycle-revision-report.md
[shutdown]: ../../offline-design/DRP-Harmonia-Logging-Architecture.Draft.000.009.md#33-outstanding-synchronous-operations-during-orderly-shutdown
[write-contract]: ../../offline-design/DRP-Harmonia-Logging-Architecture.Draft.000.009.md#31-postgresql-write-contract
[bl-shutdown]: ../../../backlog/BacklogItem-0012-Harmonia-Logging-Initial-Implementation.v000.006.md#ac-2--synchronous-acknowledgement-contract
[bl-loss-evidence]: ../../../backlog/BacklogItem-0012-Harmonia-Logging-Initial-Implementation.v000.006.md#ac-9--operational-failure-classification-and-recovery-evidence
[bl-write-recovery]: ../../../backlog/BacklogItem-0012-Harmonia-Logging-Initial-Implementation.v000.006.md#ac-10--postgresql-persistence-transaction-integrity-and-recovery
[receipt-feature]: ../../../continuum/strategy/capability/feature/de02ea131665454f9bad1775e4911864.md
[recovery-feature]: ../../../continuum/strategy/capability/feature/5186955c069e43f08df37f35bdcf2069.md
[pressure-feature]: ../../../continuum/strategy/capability/feature/c344747794f946aea0a7411e0b93623f.md
[logging-architecture-review]: ../1.1.41/hcrl-1.1.41-001.pending.md
[architecture-allocation]: ../1.1.41/hcrl-1.1.41-001.pending.md#dr-1
[architecture-retrieval]: ../1.1.41/hcrl-1.1.41-001.pending.md#dr-2
[architecture-lifecycle]: ../1.1.41/hcrl-1.1.41-001.pending.md#dr-3
[architecture-privacy]: ../1.1.41/hcrl-1.1.41-001.pending.md#dr-4
[architecture-history]: ../1.1.41/hcrl-1.1.41-001.pending.md#dr-5
[architecture-accepted]: ../../register/1.1.41/hcrl-1.1.41-001.complete.md
[git-correspondence-task]: ../../evidence/software-0.0.1/001/before/ai-agent-tasks/unresolved-logging-software-architecture-git-correspondence-task.md
[git-correspondence-report]: ../../evidence/software-0.0.1/001/after/ai-agent-reports/20261209T084453Z-logging-software-architecture-git-correspondence-report.md
[git-correspondence-predecessor]: ../../evidence/software-0.0.1/001/before/hcrl-software-0.0.1-001-before-accepted-architecture-correspondence.patch
