# Themis Foundation corrective implementation — formal Task Detail

Task-Issued-At: 2026-12-09T11:33+11:00
Event source: operative User issue metadata, which supplied local date/time to minute precision; seconds were not supplied. The UTC offset is the execution environment's observed `+11:00`.
- Target / HCRL iteration: `software-0.0.0/001`, pending DR-11.
- Originating Backlog Items: `BL-0010/000.003` and `BL-0011/000.003` (accepted work specifications; not implementation acceptance).
- Candidate baseline: `themis-foundation-candidate-baseline.v000.001.md`, aggregate SHA-256 `b1f7ecffab180276ad7e344d640615ede0679a34c793dc79c3dccaf710ca63bf`; reviewed source candidate commit `823fec9aa6586037aa03e97395628831f5cd0eb2`.
- Authority: pending HCRL DR-11 and its Solution Architect corrective dispositions; detailed acceptance/verification contract at `after/corrective-request/themis-foundation-corrective-implementation-request.md`.
- Standing: implementation and verification only. The Solution Architect retains candidate acceptance and HCRL closure authority.

## Issued assignment

Continue implementation of `software-0.0.0/001` — Themis Foundation. Correct the three Foundation-owned defects identified by the independent architectural acceptance review and adjudicated in pending HCRL DR-11. Preserve the existing implementation and capabilities. The corrective implementation request is the detailed acceptance and verification contract; use its established requirements and Test Plan references, not a new specification.

### Required correction 1 — Bootstrap startup reconciliation

A committed initial repository revision cannot establish operational readiness until mandatory release evidence is reconciled and eligibility confirmed. Apply this to Initial Bootstrap, Central restart, a second Central against an existing repository, and recovery after interrupted Bootstrap completion. A populated repository alone is not evidence of completed Bootstrap. Preserve restricted Bootstrap identity, operation correlation and protected journal requirements.

### Required correction 2 — Revision eligibility and publication

Implement the agreed `COMMITTED` / `ELIGIBLE` / `EFFECTIVE` distinction. Only eligible revisions may become effective; every Central derives eligibility from authoritative persisted state; revision N remains effective while N+1 awaits reconciliation, subject to independent gates; no later policy revision commits while an earlier committed revision is ineligible; confirmation correlates the exact operation ID and revision and is atomic/idempotent. Signing, snapshot retrieval, currency advertisement, Satellite distribution, restart and HA failover must respect eligibility. Audit unavailability does not retrospectively invalidate eligible revisions, while operations requiring new mandatory capture withhold. Use the existing audit boundary; do not invent Kleio functionality or substitute journal custody for authoritative acknowledgement.

### Required correction 3 — HA-pair loss detection and signalling

Withhold affected operations on local PostgreSQL endpoint failure without requesting `SYSTEM_HALT` solely because one endpoint is unreachable. Request `HOLD_GLOBAL` for confirmed authoritative repository corruption and `SYSTEM_HALT` only after independently probing and establishing loss of both configured PostgreSQL HA members. Preserve uncertainty and local withholding when observations are insufficient. Following restoration, reverify authoritative state, revision eligibility and applicable operational permission before resuming. Use the existing control-plane boundary; Kybernetes implementation remains outside this increment.

## Scope and exclusions

Engineering design is delegated within the accepted Themis module boundaries. Make only the changes needed to close the three Foundation blockers. Preserve the original baseline and historical verification evidence. Keep Q3 production acknowledgement ownership/receipt binding explicit and unresolved where existing authority does not decide it. Carry the five deferred System Tests and prior qualifications. Do not claim that controlled audit/control ports establish production Kleio or Kybernetes behaviour.

Not authorised: staging; commit or push; merge or branch transition; software or Architecture release allocation; architectural acceptance; completion of the pending HCRL; modification of accepted architectural authority; unrelated backlog/roadmap changes; starting `software-0.0.1` Logging.

## Verification directives

Use the maintained Themis Test Plan at revision `000.001` and preserve its case identifiers. Exercise actual production entry points and, where specified, independent Central JVMs and real PostgreSQL. Include positive and negative assertions. Focus on Bootstrap startup/reconciliation; committed-but-ineligible versus effective publication; exact/wrong acknowledgement correlation and replay; peer consistency and failover; single-member versus both-member failure; confirmed corruption; and restoration gates. Then run applicable component/unit, solution-wide regression, live integration and conformance verification under Software Development Praxis. Report outcomes and limits without double-counting Maven summaries. The reviewed historical baseline is 598 unit/component tests plus six live integration scenarios.

### Supplementary candidate-check mapping and vector-label correction

The initial Task draft labelled supplementary conditions with unused-looking vector numbers, but it did not add those bindings to the owning Test Plan. Those draft labels are withdrawn as stable Test Plan identifiers and MUST NOT be cited as such. The Solution Architect subsequently issued the bounded waiver recorded below: keep the accepted Test Plan unchanged, report corrective assertions under their existing parent cases using actual executable identifiers, and do not claim independent stable-vector PASS. The waiver applies only to the supplemental corrective checks and does not change requirements or accepted authority. The amendment/response event's exact system timestamp is unavailable in the retained interaction metadata and remains unresolved rather than inferred.

The executed assertions are reported under these existing parent cases and locators; they are candidate-specific supplemental checks, not separately registered stable vectors:

| Existing Test Plan case | Supplemental condition and executable locator |
|---|---|
| `THEMIS-CENT-0001` | Configuration accepts two distinct PostgreSQL member URLs and rejects blank, partial, duplicate or malformed pairs; `CentralConfigurationTest#acceptsTwoDistinctPostgresMembers` and `#rejectsIncompleteOrAmbiguousPostgresMemberSets`. |
| `THEMIS-CENT-0002` | Two independent Central JVMs serve revision N while N+1 is committed but ineligible and reject a subsequent load; `CentralProcessPlanLiveIT#twoProductionProcessesUseAndRecoverTheSynchronousPostgresAuthority`. |
| `THEMIS-BOOT-0004` | Withheld initial Bootstrap acknowledgement prevents initial/restart/peer readiness; an ineligible identity fails; the exact original operation reconciles; `CentralProcessPlanLiveIT#twoProductionProcessesUseAndRecoverTheSynchronousPostgresAuthority`. |
| `THEMIS-REPO-0001`, `THEMIS-REPO-0004` | A later load cannot commit while the current revision is ineligible; wrong operation/revision acknowledgements are rejected, a matching receipt is durable, and replay is idempotent; `ThemisPostgresHaLiveIT#activeActiveCentralCommitsCoherentlyAndSurvivesSynchronousStandbyPromotion`. |
| `THEMIS-SATL-0009` | Satellite stays on N during unresolved N+1 and activates N+1 only after the matching acknowledgement; `ThemisCentralSatelliteLiveIT#twoActiveCentralNodesRegisterSatelliteAndPropagateRevisionAndRevocation`. |
| `THEMIS-AUDIT-0002`, `THEMIS-REPO-0002` | After N+1 is eligible, new snapshot issuance is withheld when mandatory audit capture is unavailable, while the persisted effective revision and already active Satellite authority remain usable; `ThemisCentralSatelliteLiveIT#twoActiveCentralNodesRegisterSatelliteAndPropagateRevisionAndRevocation`. |
| `THEMIS-RECOV-0001` | Malformed committed canonical content is classified as authoritative integrity failure and requests `HOLD_GLOBAL`; `CentralOperationalGateTest#independentlyClassifiesMemberObservationsAndCommittedCorruption`. |
| `THEMIS-REPO-0007`, `THEMIS-RECOV-0002`, `THEMIS-CENT-0004` | One unavailable member with a reachable peer does not request global halt; confirmed loss of both configured members requests `SYSTEM_HALT`; `CentralOperationalGateTest#independentlyClassifiesMemberObservationsAndCommittedCorruption` and `CentralProcessPlanLiveIT#twoProductionProcessesUseAndRecoverTheSynchronousPostgresAuthority`. |
| `THEMIS-RECOV-0003` | Restored/reverified authority remains withheld while permission is false and resumes only after permission is restored; `CentralOperationalGateTest#distinguishesRepositoryLossAndRestoresOnlyAfterAllGates` and `CentralProcessPlanLiveIT#twoProductionProcessesUseAndRecoverTheSynchronousPostgresAuthority`. |

## Subsequent Solution Architect disposition on vector registration (verbatim)

- Event timestamp: unresolved; the response's attributable system timestamp was not retained in the interaction metadata.
- Source: Solution Architect response to the explicit vector-registration disposition request in this session.

~~~text
Solution Architect disposition — software-0.0.0/001

I authorise Option 2: a bounded waiver of prior stable-vector registration for supplemental verification introduced specifically to address the three corrective findings recorded in DR-11.

The accepted Themis Test Plan remains unchanged.

The waiver applies only to supplemental corrective checks already executed or introduced under the authorised corrective implementation request.

These checks must:

Remain traceable to their parent Test Plan cases and the applicable DR-11 corrective acceptance criteria.

Be reported using their actual executable test identifiers and observed results.

Be explicitly identified as supplemental verification performed without prior stable-vector registration.

Not be represented as having pre-registered stable vector IDs or independent stable-vector PASS status.

Preserve any incomplete mandatory verification as an explicit qualification.

This waiver does not alter architectural requirements, acceptance criteria or the authority of the maintained Test Plan.

Continue the bounded corrective implementation and verification. Do not expand scope or modify the accepted Test Plan.

The resulting candidate and evidence remain subject to independent review and Solution Architect acceptance.
~~~

## User-provided plan to implement

The user directed execution from the preceding `CREATE_PLAN`: implement the eligibility schema/API and pending-head commit guard in `PolicyRepositoryStore` / `JdbcPolicyRepositoryStore`; connect `PolicyRepositoryManagementService` audit acknowledgement to eligibility; make snapshot readers select eligible state; reconcile Bootstrap through the persisted operation and mandatory audit boundary; add configured member probes and health classifications for `CentralOperationalGate`; map the pending-revision failure at the management endpoint; update the affected live fixtures to explicitly acknowledge test-seeded revisions; exercise eligibility on real PostgreSQL, Satellite distribution, independent Central JVMs, single/pair loss and restoration; then produce the v000.002 candidate manifest, Test Report, Implementation Report and this Task record, and update DR-11 application status without closing it.

The exact user-provided plan text was:

~~~text
## Goal
Close the three DR-11 Foundation blockers in themis-central with production-entry-point verification. Keep existing capabilities and the original baseline/evidence intact. Leave HCRL pending with updated evidence. No Git transitions.

## Scope
- in: themis-central eligibility persistence/publication, Bootstrap startup reconciliation, HA-pair probe/signalling; affected tests/fixtures; new Test Report + Implementation Report + candidate manifest v000.002; pending HCRL DR-11 application note.
- out: Kleio/Kybernetes implementation, new frameworks, software-0.0.1, HOLD_GLOBAL-on-audit-unconfirmed semantics (existing, unchanged), commit/push.

## Axioms (relevant)
AX-07 (mandatory evidence before authority), AX-15 (uncertainty preserved), AX-10/14 (fail-closed, local withholding vs global control), AX-05 (authoritative state in PostgreSQL). No conflict found; Q3 Bootstrap ack authority remains open and will be reported.

## Touch points
- repository/PolicyRepositoryStore + JdbcPolicyRepositoryStore: new table themis_policy_revision_eligibility(revision_number PK FK, operation_id UNIQUE, acknowledged_occurrence_id, confirmed_at). current() := latest ELIGIBLE revision (effective); new latestCommitted(); new confirmEligibility(opId, RepositoryRevision, ackOccurrenceId) -> CONFIRMED|ALREADY_CONFIRMED, atomic (row lock on revision, insert, single tx), throws new EligibilityCorrelationException on wrong op/revision/digest; commit() rejects with new RevisionEligibilityPendingException when locked head is committed-but-ineligible (same-op idempotent retry still allowed first).
- PolicyRepositoryManagementService.load: after commit, capture LOAD_COMMITTED for exact opId:revision; on confirmation persist eligibility; replay of same op reconciles. Unconfirmed -> RepositoryAuditUnconfirmedException (unchanged), revision stays COMMITTED.
- JdbcCentralAuthoritySnapshotReader: repository = latest eligible (heartbeat/snapshot/Satellite path).
- bootstrap/ThemisBootstrapRepositoryLoader: uses latestCommitted; completion = eligibility (journal + MandatoryAuditCapture ack for INITIAL_REPOSITORY_LOAD opId:1 + confirmEligibility). Journal alone insufficient. New ctor param MandatoryAuditCapture.
- launch/CentralAssembly: fresh = latestCommitted empty; populated with no eligible revision -> reconcile only with Bootstrap inputs using persisted opId (exact content/actor/restricted identity), else throw new BootstrapEligibilityUnresolvedException (startup FAILED, no readiness). Peer/restart with eligible head proceeds. Extract health into new operation/RepositoryAuthorityProbe using configured member probes.
- launch/CentralConfiguration: optional database.memberJdbcUrls (exactly 2 when present) for independent probes.
- operation/CentralRepositoryHealth: AVAILABLE, INTEGRITY_FAILURE(HOLD_GLOBAL), UNAVAILABLE(local withhold, no signal), NO_ELIGIBLE_REVISION(withhold), HA_PAIR_LOST(SYSTEM_HALT). New PostgresMemberProbe (SQLState 08 = unreachable; other = indeterminate). Gate: halt only on HA_PAIR_LOST; readiness facts add revisionEligibilityVerified, haPairLossEstablished; status reverified per call (restoration gates).
- management/CentralManagementEndpoint: map RevisionEligibilityPendingException -> REVISION_ELIGIBILITY_PENDING.

## Tests
- unit: JdbcPolicyRepositoryStore eligibility vectors are live-only (PostgreSQL); add CentralOperationalGate/probe classification unit test (single member down -> no halt; both unreachable -> one SYSTEM_HALT; indeterminate -> no halt; integrity -> HOLD_GLOBAL; restoration resumes only with all gates); BootstrapAuthorityTest loader vectors updated (eligibility required, OPERATIONAL refusal, audit unconfirmed keeps committed-ineligible).
- live: ThemisPostgresHaLiveIT add eligibility vectors (wrong op/rev, match, replay, other-node coherent view, pending blocks commit, failover preserves). CentralProcessPlanLiveIT: barrier observations from 2 independent JVMs (N served, N+1 committed), competing load rejected, reconciliation, single-member loss without SYSTEM_HALT with probe facts, pair loss halt, restoration gates (permission via runtime file toggle). New process scenario for interrupted Bootstrap (ack withheld) -> restart/peer FAILED -> ineligible identity FAILED -> reconcile same op -> OPERATIONAL. ThemisCentralSatelliteLiveIT: Satellite stays at N while N+1 awaits ack, activates N+1 after matching ack.
- fixtures committing directly confirm eligibility explicitly (labelled fixture acknowledgement). CentralTestServices: audit withhold file + ack log file; permission file toggle.
- commands (JDK 21): focused mvn -pl themis/themis-central -am; full mvn test -B; mvn verify -pl themis/themis-central -am -B; bounded timeouts.

## Evidence
- new manifest themis-foundation-candidate-baseline.v000.002.md, Test Report, Implementation Report, Task record for this instruction; HCRL DR-11 application status. Original v000.001 and reports untouched.

## Corner cases & risks
- Pre-existing stores lacking eligibility rows -> fail closed (no effective revision); documented.
- Audit loss: existing eligibility intact; snapshot issuance (requires capture) withholds; Satellite heartbeat continues on N.
- Probe uncertainty (only one URL configured / auth errors) -> no halt, local withhold.
- Large live IT runtime; enforce bounded waits, report TIMEOUT/STALLED distinctly.
~~~

## Original operative user issue (verbatim)

~~~text
# Harmonia — Themis Foundation Corrective Implementation

## 1. Assignment

Continue implementation of **`software-0.0.0/001` — Themis Foundation**.

The independent architectural acceptance review identified three Foundation-owned defects requiring correction before acceptance.

The Solution Architect has adjudicated these findings, and the resulting architectural decisions are recorded in the pending HCRL DR-11.

Your assignment is to **implement and verify those three corrections**, preserving the existing Themis Foundation implementation and its established capabilities.

This is a bounded corrective implementation task, not a new development increment.

## 2. Authoritative instructions

Before implementation, read:

1. The pending HCRL `software-0.0.0/001`, particularly DR-11 corrective dispositions.
2. `enterprise-architecture/design/evidence/software-0.0.0/001/after/corrective-request/themis-foundation-corrective-implementation-request.md`
3. The independent Themis Foundation architectural acceptance review.
4. BL-0010/000.003 and BL-0011/000.003.
5. The maintained Themis Test Plan.
6. The Harmonia Implementation Guide and Software Development Praxis.

The **corrective implementation request is the detailed acceptance and verification contract** for this assignment.

Use its established requirements and test-vector references. Do not replace them with a newly invented specification.

The reviewed implementation candidate is recorded in:

`themis-foundation-candidate-baseline.v000.001.md`

Aggregate SHA-256:

`b1f7ecffab180276ad7e344d640615ede0679a34c793dc79c3dccaf710ca63bf`

Establish the actual repository state relative to that candidate before making changes.

Preserve the original baseline and historical verification evidence.

## 3. Required corrections

### Correction 1 — Bootstrap startup reconciliation

A committed initial repository revision must not establish operational readiness until its mandatory release evidence has been reconciled and its eligibility confirmed.

This must apply to:

- Initial Bootstrap.
- Central restart.
- A second Central starting against an existing repository.
- Recovery following interrupted Bootstrap completion.

A populated repository is not, by itself, evidence of completed Bootstrap.

Preserve restricted Bootstrap identity, operation correlation and protected journal requirements.

### Correction 2 — Revision eligibility and publication

Implement the agreed distinction between:

- **COMMITTED:** Durably persisted revision whose mandatory release evidence remains unresolved.
- **ELIGIBLE:** Committed revision whose required evidence has been authoritatively acknowledged and whose eligibility is durably recorded.
- **EFFECTIVE:** Latest eligible revision available to authorised consumers.

Required invariants:

- Only eligible revisions may become effective.
- Every Central must derive eligibility from authoritative persisted state.
- Revision N remains effective while N+1 awaits reconciliation, provided its independent authority gates remain satisfied.
- No subsequent policy revision may commit while an earlier committed revision remains ineligible.
- Eligibility confirmation must correlate the exact operation ID and revision.
- The eligibility transition must be atomic and idempotent.
- Signing, snapshot retrieval, currency advertisement and Satellite distribution must respect eligibility.
- Restart and HA failover must not bypass these guarantees.
- Loss of audit availability must not retrospectively invalidate eligible revisions, although operations requiring new mandatory audit capture must withhold.

Use the established audit boundary. Do not invent Kleio functionality or substitute journal custody for authoritative audit acknowledgement.

### Correction 3 — HA-pair loss detection and signalling

Distinguish:

**Local PostgreSQL endpoint failure**
- Withhold affected operations immediately.
- Do not request `SYSTEM_HALT` solely because one endpoint is unreachable.

**Confirmed authoritative repository corruption**
- Request `HOLD_GLOBAL`.

**Established loss of both PostgreSQL HA members**
- Request `SYSTEM_HALT`.

Independently probe both configured PostgreSQL members before establishing complete HA-pair loss.

When observations are insufficient, preserve uncertainty and local withholding rather than asserting global repository failure.

Following restoration, reverify authoritative state, revision eligibility and applicable operational permissions before resuming.

Use the existing control-plane boundary. Kybernetes implementation remains outside this increment.

## 4. Engineering discretion

You own the engineering design and implementation.

Choose appropriate internal mechanisms, including classes, persistence schema, concurrency control, transaction boundaries and supporting tests.

Preserve established module responsibilities and architectural contracts.

Avoid unrelated refactoring, new frameworks or unnecessary implementation expansion.

If an architectural ambiguity materially prevents correct implementation, report the precise issue for Solution Architect disposition rather than inventing authority.

In particular, the production ownership and authoritative acknowledgement requirements identified under **Q3** must remain explicit.

## 5. Verification

Execute the acceptance criteria and focused verification defined in the corrective implementation request.

The verification must demonstrate the corrected behaviour through actual production entry points and, where specified, independent Central JVMs and real PostgreSQL infrastructure.

Include positive and negative assertions.

Verify that:

1. Restart and peer startup cannot bypass unresolved Bootstrap evidence.
2. An unconfirmed committed revision cannot be signed, advertised or distributed as effective authority.
3. Eligible authority remains usable when a subsequent revision is awaiting confirmation, subject to independent gates.
4. Eligibility confirmation is correctly correlated, durable and idempotent.
5. Independent Centrals remain consistent across restart and failover.
6. A single PostgreSQL endpoint failure cannot independently trigger `SYSTEM_HALT`.
7. Confirmed corruption requests `HOLD_GLOBAL`.
8. Confirmed loss of both configured PostgreSQL members requests `SYSTEM_HALT`.
9. Restored authority is reverified before normal operation resumes.

Preserve the existing Test Plan and its identifiers.

After focused verification, perform the applicable full regression and live integration verification required by the Software Development Praxis.

Record actual outcomes, including incomplete or unresolved verification.

The previous reviewed baseline established **598 unit/component tests and six live integration scenarios**. Report the new candidate's actual results without double-counting Maven summaries.

## 6. Evidence and reporting

Produce the implementation and verification evidence required by the corrective request and Software Development Praxis.

Identify:

- The exact resulting implementation candidate.
- Changes made for each of the three corrections.
- Affected Test Plan cases and executable vectors.
- Verification commands and outcomes.
- Independent Central and PostgreSQL observations.
- Remaining qualifications or unresolved issues.

Preserve the original candidate baseline and historical reports.

Carry forward the previously established qualifications and five deferred System Tests.

Do not claim that controlled audit or control ports establish production Kleio or Kybernetes behaviour.

## 7. Governance and Git controls

The following are **not authorised**:

- Git staging.
- Commit or push.
- Merge or branch transition.
- Release allocation.
- Architectural acceptance.
- Completion of the pending HCRL.
- Modification of accepted architectural authority.
- Unrelated roadmap or backlog changes.

You may update the pending implementation evidence and pending HCRL as required by the existing Software Development Praxis, but leave all acceptance decisions to the Solution Architect.

Do not begin `software-0.0.1` Logging.

## 8. Completion condition

Stop implementation when the three corrective boundaries and their required verification have been addressed.

Report the resulting candidate for independent review.

Clearly distinguish:

- Verified corrections.
- Remaining acceptance qualifications.
- Deferred downstream integration.
- Genuine unresolved architectural questions.

**Do not continue expanding implementation merely because additional improvements are possible.**
~~~

## Subsequent user instruction (verbatim)

~~~text
### IMPLEMENT FROM CREATE_PLAN
The plan above is the source of truth for this task.

DO:
- Execute the plan step by step (touch points → approach → tests).
- Reuse plan facts; open/search code only for a concrete gap or failed assumption.
- If the plan lists created artifacts (repro/scripts), reuse those paths — do not recreate.
- On a real blocker (missing symbol, red expected test, conflict with guidelines/issue): fix locally or do a targeted lookup. Stay on the same plan.

DO NOT:
- Re-map / broadly re-explore the repo "from scratch".
- Invent a competing private plan that replaces this one.
- Call create_plan again for this task.
- Deviate from the plan without a concrete blocker.

Next action: start implementing from the plan (edits/tests as it says).
~~~

## Actual starting state recorded during execution

The checked-out `HEAD` is `823fec9aa6586037aa03e97395628831f5cd0eb2`, the exact source candidate commit identified by the independent review as matching the original 90-path manifest. The original manifest, Test Report, accepted Backlog Items, maintained Test Plan, independent review, corrective request and prior qualifications are preserved. The pre-existing pending HCRL and associated review/request artifacts remain unaccepted inputs; no Git staging or transition is authorised.