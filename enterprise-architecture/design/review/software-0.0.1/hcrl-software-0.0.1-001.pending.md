<!-- Copyright (c) 2026 Mark Hunter. SPDX-License-Identifier: GPL-3.0-or-later -->

| Decision | Solution Architect disposition of work specification | Scope of confirmation |
| --- | --- | --- |
| [DR-1](#dr-1) | ACCEPT | End-to-end Logging in `software-0.0.1` corresponds to accepted Architecture 1.1.41. Full Kybernetes operational control remains in `software-0.0.2`. |
| [DR-2](#dr-2) | ACCEPT | The Logging Retrieval API is the Themis-enforcing Grafana PEP. It independently validates PHI exclusion. Grafana has no direct access to authoritative Logging tables. |
| [DR-3](#dr-3) | ACCEPT | Bounded orderly shutdown, explicit unconfirmed outcomes, recovery responsibility and evidence-supported permanent-loss reporting. |
| [DR-4](#dr-4) | ACCEPT | Maintain plan revision 000.005 with 36 cases, 103 numbered vectors and corrected Architecture correspondence. |
| [DR-5](#dr-5) | ACCEPT WITH QUALIFICATIONS | Preserve unresolved instruction-entry timestamps, filename prefixes and existing provenance and reference limitations without reconstruction. |
| [DR-6](#dr-6) | ACCEPT | Structured, explicitly permitted zero-PHI operational Logging and independent console, ingestion and retrieval safeguards correspond to Architecture 1.1.41. |

# HCRL — Logging delivery preparation

**Standing** · Pending software implementation evidence, verification, review and subsequent acceptance.

**Target** · `software-0.0.1/001`. Originating work specification
[exact BL-0012 revision 000.002 working-copy source][prior-bl]. The accepted work specification comprises
[BL-0012 revision 000.006][bl], [Draft 000.009][draft] and
[Test Plan revision 000.005][plan]. The plan is an administrative successor
to [exact reviewed revision 000.004][reviewed-plan]. The predecessors of the
DR-3 preparation were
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
BL-0012 index and working-copy states. This iteration records work-specification review and retains the subsequent implementation review. Integrated implementation candidate, component and solution-wide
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
Logging authority for the accepted work specification and the bounded
implementation assignment. The software HCRL remains pending.

## Accepted work specification and assignment

The [review Task][specification-task] and [review Report][specification-report]
record this preparation in iteration 001. Input software sources matched
commit `b03fe3d7b32c701a10ec78facb038ee90003bcb5`. Its parent
`1f009f06efa51c604aeea6a40c61c9bb165d9d3f` records Architecture 1.1.41,
including its [release authority][architecture-release], [publication][architecture-publication]
and [completed HCRL][architecture-accepted]. The draft, backlog and plan
revision 000.004 also matched the preserved Architecture review inputs.
The draft and backlog retain their exact bytes and originating basis.
Architecture 1.1.41 governs the assignment.

| Accepted specification source | SHA-256 |
| --- | --- |
| [Logging Draft 000.009][draft] | `818103782cc85866d1a79709cc9945f6e11332e28fdc5ba1d8158c5dba653a34` |
| [BL-0012 revision 000.006][bl] | `b692c69e7b5728c6e5e7e09de9e1ef5f8f4e69af7840de6edd75af165d1ed829` |
| [Logging Test Plan revision 000.005][plan] | `1385d9707b97043189359326110a8a364550435b0c4dd9ca43d4ed41028c1ab3` |

The Solution Architect [confirmed the six dispositions and authorised
the bounded Junie assignment][junie-assignment] in this iteration. The
opening table records the confirmed work-specification and verification-plan
dispositions. The [exact pre-confirmation HCRL][pre-confirmation] preserves
the proposal and earlier decision history. The [confirmation Report][confirmation-report]
records source verification and assignment preparation. Software acceptance
requires later review of an exact integrated implementation candidate.

### Implementation assignment readiness

The [mandatory guardrails entry condition][junie-entry-condition] requires
Junie to complete the readings and report the acknowledgement before
implementation. If a governing requirement cannot be met, stop the affected
work and seek Solution Architect disposition.

The [bounded assignment to Junie][junie-assignment] uses BL-0012 revision
000.006 and Test Plan revision 000.005 for `software-0.0.1`, from the
accepted `software-0.0.0` predecessor under Architecture 1.1.41. AC-1 through AC-5 define component responsibilities,
severity-specific delivery, independent Local-Logger diagnostics, valid
application ACK, orderly shutdown with explicit unconfirmed expiry,
bounded buffering, retransmission and clustered recovery. AC-6 and
AC-11 cover protected transport, Themis Foundation integration, structured
zero-PHI Logging and the governed Grafana path. AC-8 through AC-10 cover
foundational independence, qualified operational evidence and JDBC-batched
PostgreSQL HA persistence, including distinct commit, rollback, uncertainty
and evidence-supported loss. AC-7 requires reproducible verification and
evidence. Apply the [Software Development Praxis][praxis] and
[Implementation Guide][implementation-guide] for delegated engineering
choices, failure and recovery coverage and newcomer-readable documentation.

Supported lifecycle and fault observation, permitted fields, trusted
operator-context binding and least-privilege database access remain
implementation and verification dependencies. Raise any required new
trust, authority or deployment boundary through this HCRL before
dependent work. This review provides no runtime conformance evidence.

<a id="dr-1"></a>
## DR-1 — Logging allocation and correspondence to accepted Architecture

The Solution Architect's decision conveyed in the [initial instruction][task]
places end-to-end Logging in `software-0.0.1`, including transactions and
recovery on the existing Harmonia-core PostgreSQL HA pair and basic
governed Grafana retrieval. It keeps full Kybernetes operational control
in `software-0.0.2`. These allocations are incorporated in the draft
work specification and offline design. The instruction authorises
preparation and review.

**Originating scope issue (Architecture 1.1.40).** Foundational Logging established the
logging stack, including JDBC and governed Grafana, for the alpha. The
same text explicitly places both outside the bounded initial BL-0012 scope.
[DR-5][logging] preserves that scope and the [Roadmap][roadmap] retains the
same exclusion for revision 000.001. The scope conflict concerns the
allocation of established capabilities to BL-0012, with runtime
responsibilities and delivery semantics preserved. **Original requested disposition**
· Confirm the governing treatment of the older scope assertion and any
bounded update to canonical and roadmap wording. If that treatment
requires an accepted Architecture change, establish its separate
Architecture-target review and release correspondence before dependent
application. This software iteration records the conflict and the actual
drafts. Completed Architecture [DR-1][accepted-allocation] resolves the
allocation discrepancy in the maintained source and Roadmap.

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

**Solution Architect implementation-placement clarification.** The follow-up
in the [bounded assignment][junie-assignment] authorises `echo` as a parent
Maven module with `echo-api`, `echo-satellite` and `echo-central` as the
implementation organisation for the already-authorised Logging
responsibilities. This is not a new architectural component, service or
deployment boundary. No Architecture HCRL is required unless implementation
reveals a change to an accepted boundary.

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
**Original requested disposition** · Review the exact candidate and confirm any
needed Architecture-target incorporation for the new explicit PEP boundary
under Software Development Praxis §5. This pending software review does not
incorporate a canonical change. Completed Architecture
[DR-2][accepted-retrieval] now establishes the canonical boundary.
[Foundational Logging][foundational] · [Themis DesignNote][themis-design] ·
[RAD 1.1.29 DR-6][qualifications] · [Foundation acceptance][foundation]

**Solution Architect Themis-extension disposition.** The follow-up in the
[bounded assignment][junie-assignment] authorises only the minimum IU-less
Echo Topics and operations needed for satellite event admission/delivery,
Central acceptance/acknowledgement and Retrieval operator queries, plus an
IU-less `passportIssue` request/response over the existing secured Themis
control channel. This is an implementation-level extension, not a Themis
redesign: Central alone verifies identity, establishes Role eligibility and
issues Passports through `PassportService`; Retrieval supplies the operator
OIDC token and requested Role but neither it, Echo nor Grafana determines
eligibility or issues Passports; Satellite performs local Passport
verification and authorisation. Existing Role, AuthorisationProfile,
Passport, local adjudication, trust, expiry, revocation, fail-closed and
Central/Satellite deployment boundaries remain in force. No new authorisation
framework, policy repository, artificial Information Unit or unrelated
protocol expansion is authorised. Any change to an accepted invariant or
responsibility boundary stops for separate Solution Architect disposition.

**Implementation reuse.** The accepted `passportIssue` operation is already
implemented by Themis Central's `JGroupsCentralManagementClient.issue()` and
`PassportService`. The candidate reuses that secured request/response path and
the existing local `LocalAuthoriser`; it adds only the minimum Echo vocabulary
and profile grants. No new Themis control message or Passport protocol was
introduced.

<a id="dr-3"></a>
## DR-3 — Blocked-call lifecycle and exhausted persistence recovery

The Solution Architect resolved both open questions in the
[operative instruction][lifecycle-task]. The [previous pending
text][lifecycle-predecessor-review] preserves their earlier unresolved
standing. [Draft 000.009][draft], [BL-0012 revision 000.006][bl] and
[Test Plan revision 000.004][reviewed-plan] incorporated the following decisions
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

**Application outcome.** `EventDeliveryService` applies the configured grace
only to outstanding synchronous calls. Expiry completes them as
`UNCONFIRMED`; the receiving JGroups channel and ACK payload domain must both
match, so a late or cross-domain ACK cannot establish success. Accepted
asynchronous events remain retained and retried until ACK during orderly
shutdown. Component tests cover exact event/source/domain correlation,
backpressure, expiry and late ACK; live distributed process termination remains
unresolved. The code correction follows the Solution Architect's qualified
continuation disposition and does not create an async shedding policy.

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

**Application outcome.** `LogCentralPersistenceService` uses a bounded
capacity-accounted queue, prepared JDBC batches and explicit transactions. It
retains admitted events through connection loss, rollback and indeterminate
commit; duplicate-tolerant replay uses a new attempt identity, and only a
positive `LossEvidenceVerifier` result can release a pending event as
`CONFIRMED_LOSS`. Component fixtures exercise rollback, rollback uncertainty,
unknown commit, connection recovery, capacity and evidence gating. The live
Testcontainers primary/standby test confirms synchronous replication and
write/read recovery after controlled primary promotion, with a test-harness
DataSource switch; it does not establish the deployed HA controller.

### Architecture correspondence and remaining verification

Accepted RAD 1.1.29 DR-5 and the [acknowledgement Feature][receipt-feature]
describe synchronous completion in terms of application acceptance.
Read as unconditional over orderly shutdown, their wording leaves the
new explicit unconfirmed termination unrepresented. The refinement
preserves the meaning of successful receipt. Record this wording
correspondence for any required Architecture-target incorporation before
dependent software closure. Completed Architecture [DR-3][accepted-lifecycle]
now records both refinements.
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

Revision 000.005 changes only the revision, predecessor and Architecture
correspondence. The test body and traceability matrix are byte-identical.
The review counted 36 unique cases and 103 numbered vectors, verified
their original bindings and mapped all 11 BL-0012 criteria to defined
cases. Unit, Component, live Integration and System Test evidence remain
separate. Source, ingestion and retrieval PHI checks establish independent
evidence obligations. Live JGroups, PostgreSQL HA, Themis and Grafana
remain required at their relevant boundaries.

Carry `LOGGING-SYSTEM-0002` with full Kybernetes integration in
`software-0.0.2` and `LOGGING-SYSTEM-0003` with Kleio Audit in
`software-0.0.3`. Assess `LOGGING-SYSTEM-0001` against the available
governed Harmonia path for the exact later candidate and report an
unavailable required path for disposition. Review the parent System Test Plan reference with the later integrated
verification evidence.
[System Test Plan][system] · [Software Development Praxis][praxis]

### Implementation candidate and verification outcome

The exact implementation candidate is the preserved
[software patch](../../evidence/software-0.0.1/001/after/20261209T231853Z-bl-0012-echo-software-candidate.patch),
SHA-256 `d15d6c05bfa056fba8b1761443d9c5352b3952dc775fe08f486a4903637fe11b`.
It was generated against the assigned HEAD, passes the current-index
`git apply --check --cached` and reverse-apply worktree checks, and excludes
the pre-existing BL-0012 revision 000.002 staged/working state.
The [Implementation Report](../../evidence/software-0.0.1/001/after/ai-agent-reports/20261209T233140Z-bl-0012-harmonia-logging-implementation-report.md)
records actual commands, environment, case-level PASS/UNRESOLVED/UNAVAILABLE
distinctions, both process deviations, and the applicable assurance limits.

The final full `mvn test` run passed all 56 reactor modules. The controlled
Testcontainers PostgreSQL primary/standby test passed synchronous replication,
primary loss, manual standby promotion, DataSource switch and replay. Protected
JGroups synchronous/asynchronous transport passed in-JVM, including an
unauthorised member probe. These results remain test-fixture/live-component
evidence, not a deployed end-to-end System Test. Targeted deployment inspection
found no Grafana datasource/deployment configuration or available Harmonia
application path; `LOGGING-SYSTEM-0001` is therefore **UNAVAILABLE**, and the
Grafana/actual Echo-Themis operator path remains **UNRESOLVED**. The report does
not assert software acceptance or complete all 36 cases/103 vectors.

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

The historical BL-0012 revision 000.003 link to 000.002 still requires
the source patch in a clean checkout. The published RAD README retains
its optional PDF reference. The specification review and confirmation Tasks also lack attributable
instruction-entry timestamps and derived filename prefixes. The Solution
Architect confirmed the carry-forward treatment for specification review.

```text
Minutiae-Accepted: Yes, with qualifications for specification review
Comment: Carry forward unresolved instruction-entry timestamps, filename prefixes and existing reference limitations.
```

### Implementation-entry deviation and Solution Architect disposition

The mandatory assignment-entry readings were not completed before substantive
implementation began, despite an earlier acknowledgement stating they had been
read. The deviation is recorded without reconstructing the original task or
follow-up timestamps; the assignment Task retains `Task-Issued-At: UNRESOLVED`.
The Solution Architect's follow-up in the [bounded assignment][junie-assignment]
acknowledges and accepts this as a process deviation, not a waiver of the
mandatory governance requirements. It directs preservation of the uncommitted
implementation, completion of the remaining governance review, correction of
the identified `EventDeliveryService.close()` mismatch, and continuation of the
existing bounded assignment. This does not change BL-0012 scope, acceptance
criteria, evidence requirements or Git restrictions. The implementation and
focused test activity already performed remain subject to exact-candidate review;
this disposition is not software acceptance.

A further sequencing nonconformance occurred after that disposition: substantive
implementation and test activity continued before the explicitly required
remaining common governance review was complete. The required review was
completed later, but that does not retroactively satisfy the ordering condition.
This additional fact was not separately referred before further work; it is
recorded now under `AGENTS.md` §1.5 for Solution Architect treatment. Its exact
event time is not independently attributable and is not inferred. At the time
this deviation was first recorded, candidate finalization and further
implementation were paused pending Solution Architect disposition.

**Solution Architect disposition — qualified continuation.** The subsequent
[assignment Task][junie-assignment] acknowledges this second review-before-
continuation breach as a process deviation, not a waiver, and authorises only
completion of the Implementation Report and verification evidence, recording
the deviation and its assurance implications, preserving/submitting the
existing candidate for Solution Architect review, and identifying unresolved
tests or requirements. It prohibits implementation scope expansion and
retrospective claims of compliance. Original evidence and unresolved
timestamps remain unchanged; this software HCRL remains pending and no software
acceptance or Git-write authority is granted.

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
The [current plan][plan] retains separate source, ingestion and retrieval
verification against the accepted Architecture 1.1.41 provisions.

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

**Implementation outcome.** `LogEventFactory.create()` accepts only predefined
diagnostic values and creates opaque UUIDv4 identities. Direct construction is
package-private; wire/database restoration marks records as non-source, and the
Satellite source/console paths reject restored records. The API has no
free-text, FHIR payload, Throwable or arbitrary context fields. Component tests
verify raw-message/Throwable/MDC suppression and independent Local-Logger,
Satellite, Central-origin and Retrieval validation. The actual representative
application and deployed Grafana disclosure path remain unverified.

### Originating proposal for governance reconciliation

This section preserves the proposal considered under Architecture 1.1.40.
Completed Architecture [DR-4][accepted-privacy] and [DR-5][accepted-history]
now govern the Invariant 7 correction and scoped historical notices.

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

**Original requested disposition** · Adjudicate the bounded wording and any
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
[reviewed-plan]: ../../evidence/software-0.0.1/001/before/logging-test-plan-000.004-reviewed-source.patch
[implementation-guide]: ../../../implementation/Harmonia-Implementation-Guide-Philosophy.md
[architecture-release]: ../../../../architecture-release.json
[architecture-publication]: ../../../documentation/continuum-rad/published/1.1.41/README.md
[accepted-allocation]: ../../register/1.1.41/hcrl-1.1.41-001.complete.md#dr-1
[accepted-retrieval]: ../../register/1.1.41/hcrl-1.1.41-001.complete.md#dr-2
[accepted-lifecycle]: ../../register/1.1.41/hcrl-1.1.41-001.complete.md#dr-3
[accepted-privacy]: ../../register/1.1.41/hcrl-1.1.41-001.complete.md#dr-4
[accepted-history]: ../../register/1.1.41/hcrl-1.1.41-001.complete.md#dr-5
[specification-task]: ../../evidence/software-0.0.1/001/before/ai-agent-tasks/unresolved-logging-specification-disposition-preparation-task.md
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
[specification-report]: ../../evidence/software-0.0.1/001/after/ai-agent-reports/20261209T090331Z-logging-specification-disposition-preparation-report.md
[junie-assignment]: ../../evidence/software-0.0.1/001/before/ai-agent-tasks/unresolved-bl-0012-junie-implementation-assignment-task.md
[pre-confirmation]: ../../evidence/software-0.0.1/001/before/hcrl-software-0.0.1-001-before-specification-confirmation.patch
[confirmation-report]: ../../evidence/software-0.0.1/001/after/ai-agent-reports/20261209T090512Z-logging-specification-confirmation-and-assignment-report.md
[junie-entry-condition]: ../../evidence/software-0.0.1/001/before/ai-agent-tasks/unresolved-bl-0012-junie-guardrails-entry-task.md
