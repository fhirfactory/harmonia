<!-- Copyright (c) 2026 Mark Hunter. SPDX-License-Identifier: GPL-3.0-or-later -->

# Themis Test Plan

- Revision · **000.002**
- Schedule · [DR-10](../../design/register/software-0.0.2/hcrl-software-0.0.2-001.complete.md#dr-10) updates 000.001 at `623eeee9b3f8e04c5d8e848352b60a575f9a1676`. See the [Paradeigma gate](system-test-plan.md#integrated-paradeigma-gate) and original [software-0.0.0 obligation](../../design/register/software-0.0.0/hcrl-software-0.0.0-001.complete.md).
- Parent · [Harmonia System Test Plan](system-test-plan.md)
- Identification · [Test identification convention](../../governance/test-identification.md) · [Historical case correspondence](#historical-case-correspondence)
- Initial applicability · [BL-0010/000.003][bl10] and [BL-0011/000.003][bl11], Architecture 1.1.29, [software-0.0.0/001][software].
- Original standing · Maintained verification specification accepted under [Architecture 1.1.30/001](../../design/register/1.1.30/hcrl-1.1.30-001.complete.md). Preserve existing scenario identifiers and relate future revisions to the applicable requirements.
- Initial planning evidence · [Candidate coverage, readiness and open questions](../../design/evidence/software-0.0.0/001/after/test-planning/themis-foundation-test-plan-coverage.v000.001.md).

## Authority and use

The expected results come from the accepted backlog criteria and [Architecture 1.1.29 DR-1, DR-2 and DR-6][architecture], including the accepted [Framework][framework] and [Policy][policy] design inputs and the applicable [Axioms][axioms]. The [software iteration][software] records the live verification directive in DR-5, ownership and dependencies in DR-8/9, and work-specification acceptance in DR-10. The [Software Development Praxis][praxis] governs candidate evidence. Use the [Implementation Guide][guide] for defensive test design.

`BL-0010 AC-n` and `BL-0011 AC-n` in the scenarios refer to the exact revisions above. Every scenario identifies its executable test level. A parameterised scenario must report each listed vector independently using its [recorded vector identifier](#stable-vector-bindings) (for example, `THEMIS-PASS-0002.01`). The levels are Unit (class/object), Integration (module/component and its dependencies), and System (complete Harmonia operation). Independent Central processes with real PostgreSQL and JGroups are an Integration boundary. UI is inapplicable to the available Foundation surfaces.

## Execution and evidence protocol

1. Pin the exact execution candidate and record its source correspondence. Record actual commit/tree or equivalent preserved candidate bytes, test source, plan revision, JDK 21 and Maven versions, OS, container images/versions, process topology, time source, time bounds and configuration fingerprints. Use synthetic identities, labels and cases and keep credentials, private keys, token contents and PHI out of retained evidence. Redact output before retention without removing the correlated outcome.
2. Establish a positive control for each fault family before injecting the fault. Use a disposable database, isolated container network, synthetic signing material and independently controlled fact and audit ports. Fix or advance trusted clocks for pure boundary tests. Use explicit barriers and bounded state waits for concurrent and live scenarios. Use only test-controlled dependency interruption and record which side effect had or had not occurred at the fault boundary. Inspect authoritative state after failure as well as the returned error. Capture both the public outcome and durable truth for uncertain transactions.
3. Run the relevant component and real-infrastructure suites. Require real Keycloak with PostgreSQL and live PostgreSQL primary plus synchronous streaming standby where the applicable software HCRL requires them. Observe replication mode and recovery state. Use test-controlled promotion for the database contract scenario and the supported deployment failover path for the process scenario. Run applicable full-reactor regression and solution-wide integration/conformance checks under Praxis §6 and record the executable scope.
4. Run in dependency order: model/PDP and fact contracts, Central/Satellite service seams, live dependencies, independent process verification, then any available downstream System scenarios. Any contradicted expected result or unexpected durable/host effect fails the scenario. If the harness does not establish that the required action or fault occurred, record UNRESOLVED. Report TIMEOUT or STALLED distinctly per AGENTS.md §5.1. Establish suitable command deadlines, investigate ordinary tests at roughly two minutes without progress and live tests at roughly five, and capture the last meaningful signal before ending a stalled run where safe. Preserve uncertain state for reconciliation.
5. Retain one result entry per scenario/vector with candidate, command or review step, exact executable test locator, environment and fixture limits, outcome, expected/observed comparison, and pointers to the named evidence. Retain the minimum useful JUnit/Failsafe summaries, redacted timelines, state/ledger/revision observations, evidence hashes where needed for correspondence, and fault-injection proof. Check decision ID, reason, selected Role, revision and occurrence/operation IDs where applicable. Tag observations by Central instance, with the logical signing identity recorded separately. Distinguish product assertion failures from runner errors and unexecuted scenarios. Reconcile required unexecuted/failed/uncertain tests through the Solution Architect before treating the acceptance prerequisite as satisfied.

## Repeatable test fixtures

| Fixture | Required independent observations |
| --- | --- |
| Policy and IU | Use two ordinary profiles under a selected Role, another eligible unselected Role, two explicitly different subject/function combinations, and exact old/current IU revisions with concretely versioned labels. Give each requested fact an independent fixture value. A separate positive control must reach the host effect with the fault removed. |
| Passport | External issuer identity, current eligibility, ledger state and trusted time are separately switchable. Retain only opaque Passport/identity IDs, expiry, Role, authority version and the verification outcome. |
| Persistence | Stable operation UUID, both node IDs, expected head, exact content digest, commit phase witness and fresh independent authoritative read. PostgreSQL replication uses two real database instances for AC-5. |
| Satellite | Gate delivery of signed registrations, heartbeats and snapshots independently. Observe published signing identity, attributable instance, snapshot digest, currency and local effect. Observe authority on both sides of a transition. |
| Audit and control | Use explicit controlled authoritative confirmation, refusal, exception or unresolved response at each capture seam. Keep the local journal, authority readiness and externally granted processing permission individually observable. |
| Process deployment | Use the supported production launch and configuration of the exact candidate. Supply test credentials and infrastructure through supported configuration. Record separate process identities, independent lifecycles, service readiness and real externally observable operations. These are integration tests of deployed Themis within a controlled topology. |

## Paradeigma and scope carried forward

Use Paradeigma to drive the applicable System scenarios when that capability and the real downstream consumers exist, and retain the actual interfaces observed. An equivalent solution-level harness can supply evidence when appropriately authorised. Component suites continue in their owning modules.

The deployed Themis tests THEMIS-CENT-0001, THEMIS-CENT-0002, THEMIS-CENT-0003, THEMIS-CENT-0004, THEMIS-CENT-0005 exercise the Foundation's operational boundary and are required integration evidence. THEMIS-FLOW-0001, THEMIS-AUDIT-0003, THEMIS-RECOV-0004, THEMIS-INTEROP-0001 and THEMIS-FACT-0004 belong to the real downstream integrations under Architecture DR-6 and the backlog delivery boundary. R3 contextual filtering and non-universal temporal/location, graph and scoped-blocking execution stay outside Foundation scope. Current supported policy must still reject unsupported constructs and incomplete authority. Iris administration, production scale tuning, selective replication, precomputation and cross-release negotiation are outside these two backlog specifications.

An execution report is complete when it assigns a result or explicit disposition to every planned scenario, including each blocked/deferred case, and reconciles each acceptance criterion. A planned case, passing build or fixture-only result carries only its actual standing.

## Adjudication, trusted facts and host enforcement

<a id="themis-authz-0001"></a>

### THEMIS-AUTHZ-0001 — Selected Role and composition

- **Requirement** · BL-0010 AC-1/2, AX-06, DR-6. **Level** · Integration.
- **Purpose** · Prove reachable complete items grant without borrowing from other Roles.
- **Preconditions** · Repository has a Role → middle profile → leaf and an alternative eligible Role.
- **Procedure** · Resolve both compositions, then submit the same trusted request under each selected Role.
- **Expected result** · Only the intended composition grants. Each decision retains its selected Role and current revision.
- **Failure criteria** · A missing leaf, another Role's grant or incorrect provenance.
- **Evidence** · Resolved item IDs, both aggregate decisions and provenance.

<a id="themis-authz-0002"></a>

### THEMIS-AUTHZ-0002 — Policy graph validation

- **Requirement** · BL-0010 AC-1, DR-6. **Level** · Unit.
- **Purpose** · Reject inconsistent or unauthorised composition.
- **Preconditions** · Valid graph plus independently mutated copies.
- **Procedure** · Introduce a cycle, missing profile, missing item, Role inside Role, and Role inside ordinary profile in separate vectors.
- **Expected result** · Each defect is rejected with the applicable distinct validation issue. The valid graph resolves.
- **Failure criteria** · Invalid graph accepted or failure attributed to an unrelated defect.
- **Evidence** · Graph mutations, validation codes and resolved chain.

<a id="themis-authz-0003"></a>

### THEMIS-AUTHZ-0003 — Complete concern/privilege

- **Requirement** · BL-0010 AC-2, BL-0011 AC-4, AX-14. **Level** · Unit.
- **Purpose** · Prove the supported AND/OR rules.
- **Preconditions** · One additive item with explicit universal time/location, concrete IU concept/function and verified labels.
- **Procedure** · Vary just one dimension at a time. Exercise later matching information/function alternatives, one of several concerns, one of several privileges, neither, concern only and privilege only.
- **Expected result** · Complete concern AND complete privilege grant. A valid supported no-match gives DENY.
- **Failure criteria** · A partial match grants, a valid alternative is ignored, or valid no-match is classified as an operational failure.
- **Evidence** · Per-vector selector values, item outcome and reason.

<a id="themis-authz-0004"></a>

### THEMIS-AUTHZ-0004 — Label coverage within one concern

- **Requirement** · BL-0010 AC-2, BL-0011 AC-4. **Level** · Unit.
- **Purpose** · Detect assembly of labels across concerns.
- **Preconditions** · Two concrete versioned labels and a matching privilege.
- **Procedure** · Split the labels across concerns, then supply a single concern that covers both.
- **Expected result** · First DENY, second PERMIT.
- **Failure criteria** · Split grants or a complete concern fails.
- **Evidence** · Per-item decisions for both fixtures.

<a id="themis-authz-0005"></a>

### THEMIS-AUTHZ-0005 — Additive Role evaluation

- **Requirement** · BL-0010 AC-2, BL-0011 AC-4, AX-07. **Level** · Integration.
- **Purpose** · Catch cross-item assembly without weakening legitimate OR.
- **Preconditions** · Same selected Role contains an A/ACCESS item and B/CHANGE item. Facts independently verify all four combinations.
- **Procedure** · Ask A/ACCESS, B/CHANGE, A/CHANGE and B/ACCESS. Reorder items and repeat.
- **Expected result** · Only the two complete combinations permit regardless of order.
- **Failure criteria** · A crossed combination grants or an independently complete item loses authority.
- **Evidence** · Four decisions, item/profile mapping and repeat results.

<a id="themis-authz-0006"></a>

### THEMIS-AUTHZ-0006 — Unsupported selected composition

- **Requirement** · BL-0010 AC-2, AX-07, Policy §3.1. **Level** · Integration.
- **Purpose** · Require nested blocking to fail closed even beside an adequate grant.
- **Preconditions** · Known valid additive composition and an otherwise matching request.
- **Procedure** · Add a reachable nested blocking item. Attempt activation and evaluation through the supported seams. Repeat with a separate invalid policy envelope.
- **Expected result** · Incompatible content cannot establish effective authority. Any attempted required unsupported evaluation/activation yields explicit non-permit and no action.
- **Failure criteria** · Any permit, silent omission of the item or successful activation of the invalid required content.
- **Evidence** · Composition, validation decision, effective revision and guarded effect count.

<a id="themis-authz-0007"></a>

### THEMIS-AUTHZ-0007 — Authored envelope validation

- **Requirement** · BL-0010 AC-2, AX-06/14. **Level** · Unit.
- **Purpose** · Ensure omission never creates a wildcard.
- **Preconditions** · Valid four-dimension envelope plus hand-authored input variants.
- **Procedure** · Independently remove, null, empty or malform information, function, temporal and location fields as applicable. Test explicit universal and supported-codec round trip, then unsupported bounded predicates.
- **Expected result** · Explicit valid universality round-trips. Bad input is rejected or classified unsupported before effective use.
- **Failure criteria** · Silent repair to unrestricted or acceptance of the injected unsupported predicate as granted.
- **Evidence** · Input variant, codec/validator reason and valid control bytes digest.

<a id="themis-authz-0008"></a>

### THEMIS-AUTHZ-0008 — Grouped PDP

- **Requirement** · BL-0010 AC-2, BL-0011 AC-2, AX-14. **Level** · Integration.
- **Purpose** · Ensure a non-empty all-permit group is required.
- **Preconditions** · Valid authorised policy, two distinguishable request items.
- **Procedure** · Submit all-permit, empty and mixed groups with the denied position first and last. Repeat with invalid or unavailable facts on one member.
- **Expected result** · All-permit grants. Empty is invalid. Every mixed group is non-permit and identifies affected outcomes at the applicable decision boundary.
- **Failure criteria** · Grant from a subset, order-dependent permission, loss of required failure distinctions.
- **Evidence** · Group and member dispositions by ID and position.

<a id="themis-fact-0001"></a>

### THEMIS-FACT-0001 — Request validator

- **Requirement** · BL-0010 AC-3, AX-06. **Level** · Unit.
- **Purpose** · Separate verified empty metadata from unknown or substituted metadata.
- **Preconditions** · Fixture source supplies an independently determined IU revision and label set.
- **Procedure** · Submit verified empty, unavailable metadata, newer-revision substitution and omitted confirmed label.
- **Expected result** · Verified empty passes fact validation. Each other case fails with a distinct applicable fact outcome.
- **Failure criteria** · Any silent substitution, default to empty or success on missing authority.
- **Evidence** · Fact validation reason for each vector.

<a id="themis-fact-0002"></a>

### THEMIS-FACT-0002 — Request fact integrity

- **Requirement** · BL-0010 AC-3/4, BL-0011 AC-4, AX-06/07. **Level** · Integration.
- **Purpose** · Verify all six request facts against a source independent of the request.
- **Preconditions** · Registered concept/function, independent clock/location facts and immutable IU reference fixture.
- **Procedure** · One at a time change concept version, function, IU ID, revision, event instant, location and label version. Use forged, duplicate, missing and unavailable label data and provider error as independent vectors.
- **Expected result** · Invalid or unavailable facts prevent grant and have attributable reasons. Verified empty is distinct.
- **Failure criteria** · Source echo masks a mismatch, newer IU substitutes, or a fault yields a grant.
- **Evidence** · Requested and trusted safe fact IDs/versions, provider observation and decision.

<a id="themis-fact-0003"></a>

### THEMIS-FACT-0003 — Exact security Topic matching

- **Requirement** · BL-0010 AC-3, BL-0011 AC-4, AX-06. **Level** · Integration.
- **Purpose** · Prove stricter trusted metadata cannot broaden access.
- **Preconditions** · Same IU with two exact revisions, independently verified label sets, and policy granting only the original requirements.
- **Procedure** · Use old facts on the old reference, submit old facts for the new reference, then submit honest new facts with an added unmatched label or wrong supported version. Add a policy control with complete exact coverage.
- **Expected result** · Original and complete-coverage controls can permit. Substitution fails fact validation. Honest stricter facts cannot create a new grant.
- **Failure criteria** · Permission increases due to added requirements or a nonmatching version.
- **Evidence** · Revision, label set and exact mask correspondence, fact and PDP outcomes.

<a id="themis-host-0001"></a>

### THEMIS-HOST-0001 — Host guard

- **Requirement** · BL-0010 AC-4, BL-0011 AC-2, AX-07/14. **Level** · Unit.
- **Purpose** · Assert failure before side effects for each distinct non-permit.
- **Preconditions** · Guarded counter or transaction spy and prebuilt valid decisions.
- **Procedure** · Submit one permit and each supported non-permit outcome with distinguishable reasons.
- **Expected result** · One action only for permit. Every non-permit keeps count zero and preserves its safe reason.
- **Failure criteria** · Action occurs on any non-permit or reason is lost.
- **Evidence** · Invocation count and returned operation/result or exception outcome.

<a id="themis-host-0002"></a>

### THEMIS-HOST-0002 — Representative JVM host boundary

- **Requirement** · BL-0010 AC-2/3/4, BL-0011 AC-2, AX-07, Framework §7. **Level** · Integration.
- **Purpose** · Prove the real registration → decision → effect chain and checkpoint placement.
- **Preconditions** · Supported representative host with registered facts, real local Themis, traceable synthetic operation and reversible effect.
- **Procedure** · Inspect each path to the effect and six fact sources. Execute permit, denial, unregistered check, mixed group, unsupported/invalid facts and loss of local authority. Observe the placement relative to mutation/handoff.
- **Expected result** · Only the authorised path reaches its effect once. Each failure blocks that effect and retains distinct safe evidence.
- **Failure criteria** · Bypass, wrong checkpoint placement, default grant or incomplete trusted request.
- **Evidence** · Code review of every effect entry and correlated trace, side-effect count/store.

<a id="themis-fact-0004"></a>

### THEMIS-FACT-0004 — Real IU authority and Krites

- **Requirement** · BL-0010 AC-3, BL-0011 AC-1/4, DR-6, AX-17. **Level** · System.
- **Purpose** · Preserve governed metadata semantics across actual consumers.
- **Preconditions** · Owning consumer/Krites increment and explicitly approved true fact/migration binding.
- **Procedure** · Load a synthetic IU and a successor. Exercise exact read and metadata additions, reductions and replacements through owner boundaries.
- **Expected result** · The real source provides exact authorised facts. Only properly governed transitions and permitted operations take effect.
- **Failure criteria** · Caller claims replace authoritative metadata, a later revision substitutes, or a Krites decision is bypassed.
- **Evidence** · Consumer trace, immutable IU revisions, Krites and enforcement evidence.

## Identity, Passport lifecycle and trust

<a id="themis-pass-0001"></a>

### THEMIS-PASS-0001 — Keycloak → Central → Satellite

- **Requirement** · BL-0010 AC-1, AX-02/04/06, DR-6. **Level** · Integration.
- **Purpose** · Prove real external identity leads to a single eligible selected Role and nested local grant.
- **Preconditions** · Real Keycloak backed by PostgreSQL, governed eligibility, nested profiles, signed current repository on Satellite.
- **Procedure** · Obtain token through supported OIDC/OAuth flow. Issue through provider-independent Central contract, then present the issued Passport to Satellite and run the matching request.
- **Expected result** · Passport identifies the external identity and one selected eligible Role. Satellite grants on the nested policy at the effective revision.
- **Failure criteria** · Fixture substituting for provider/intended component, absent nested grant, wrong Role or credential disclosure.
- **Evidence** · Container topology, provider-boundary trace, opaque Passport ID, Role and policy revision.

<a id="themis-pass-0002"></a>

### THEMIS-PASS-0002 — Identity verifier and issuance gate

- **Requirement** · BL-0010 AC-1/7, AX-06/07. **Level** · Integration.
- **Purpose** · Prevent untrusted identity evidence from becoming durable authority.
- **Preconditions** · Eligible Role and working baseline provider.
- **Procedure** · Independently supply wrong issuer, audience, signature, expired or malformed evidence, unavailable JWKS with required trust unavailable, and claims without verified proof. Invoke Central issue.
- **Expected result** · No Passport is returned or durably usable. Safe failure distinguishes unavailable trust from policy denial where applicable.
- **Failure criteria** · A new ledger identity/Passport or success follows the failed identity check.
- **Evidence** · Token fixture metadata without token contents, verification and issuance results and ledger count.

<a id="themis-pass-0003"></a>

### THEMIS-PASS-0003 — Governed assignment and eligibility

- **Requirement** · BL-0010 AC-1, BL-0011 AC-4, DR-6. **Level** · Integration.
- **Purpose** · Ensure Role eligibility is Themis-owned and profiles are never assigned as Roles.
- **Preconditions** · Two ordinary Roles, one eligible identity, one authenticated unassigned identity, an ordinary profile and provider claims.
- **Procedure** · Try absent/combined/nonexistent Role, valid existing unassigned Role, provider claims alone and direct ordinary-profile assignment. Execute an authorised Role assignment and issue for one selected eligible Role as controls.
- **Expected result** · Unauthorised issuance or assignment creates no eligible or Passport state. Positive issues precisely one selected Role.
- **Failure criteria** · A claim, ordinary profile or wrong Role can establish eligibility.
- **Evidence** · Eligibility state, ledger rows and decision codes, each vector independently attributable.

<a id="themis-pass-0004"></a>

### THEMIS-PASS-0004 — Renewal, expiry and current authority

- **Requirement** · BL-0010 AC-7, AX-06/07. **Level** · Integration.
- **Purpose** · Prove ownership and fresh authority on renewal.
- **Preconditions** · Current Passport, an independent identity verifier and clock, controllable repository and currency.
- **Procedure** · Renew normally. Present predecessor again. Try renew just before and at expiry, with wrong identity, withdrawn eligibility, unavailable provider or current revocation source.
- **Expected result** · Successful renewal replaces predecessor durably. At expiry or loss of required authority no usable replacement is issued and affected local operation withholds.
- **Failure criteria** · Reuse of replaced Passport, new authority derived from expired/unavailable trust or side effect when withholding applies.
- **Evidence** · Before/after ledger and opaque IDs, times, matched decision reasons and action counts.

<a id="themis-pass-0005"></a>

### THEMIS-PASS-0005 — Selected Role transition

- **Requirement** · BL-0010 AC-7, DR-6. **Level** · Integration.
- **Purpose** · Prove predecessor termination is irrevocable.
- **Preconditions** · Identity eligible for two Roles, a supported Role transition and an old Passport retained at Satellite.
- **Procedure** · Change selection using the governed transition. Present old and new Passports, then switch back or restore eligibility and retry the first Passport.
- **Expected result** · New authority has exactly one selected Role. The predecessor remains unusable after a switch back or regrant.
- **Failure criteria** · Renew or reuse of the predecessor, or transient borrow across Roles.
- **Evidence** · Transition and predecessor/replacement IDs, durable and Satellite currency and emitted decision.

<a id="themis-pass-0006"></a>

### THEMIS-PASS-0006 — Eligibility withdrawal and explicit revocation

- **Requirement** · BL-0010 AC-7, DR-2/6. **Level** · Integration.
- **Purpose** · Verify immediate denial once invalidity is known, without a policy-definition change.
- **Preconditions** · Live ledger, operational Satellite and unchanged policy digest, positive controls for two affected Passport paths.
- **Procedure** · Withdraw eligibility and explicitly revoke in separate vectors. Once each currency change is delivered, present the same retained credential. Regrant eligibility and retry the withdrawn predecessor.
- **Expected result** · Affected grants withheld as soon as the change is known. Old credentials remain unusable after regrant. Policy digest remains unchanged.
- **Failure criteria** · Grant after known invalidation, regression of currency, or revocation requires a policy revision.
- **Evidence** · Ledger/eligibility records, heartbeat currency, policy digest and before/after decisions.

<a id="themis-pass-0007"></a>

### THEMIS-PASS-0007 — Lifecycle concurrency and repeat operations

- **Requirement** · BL-0010 AC-7, AX-10/15. **Level** · Integration.
- **Purpose** · Verify a repeat or competing operation cannot resurrect authority.
- **Preconditions** · Current Passport, coordinated workers and PostgreSQL-backed lifecycle.
- **Procedure** · Race two renewals of the same predecessor and race renewal with withdrawal under controlled orderings. Repeat a confirmed revocation and verify resulting validity/currency.
- **Expected result** · Each committed result agrees with durable authority. Predecessor and knowingly invalid credentials cannot grant. Repeating revoke leaves them unusable without a second logical revocation.
- **Failure criteria** · Conflicting live replacements from one renewal, resurrected Passport, or durable/returned-state disagreement.
- **Evidence** · Barrier timeline, durability/currency observations for both orderings, decision after each.

<a id="themis-pass-0008"></a>

### THEMIS-PASS-0008 — Passport/snapshot verifier

- **Requirement** · BL-0010 AC-6/7, AX-06/07. **Level** · Integration.
- **Purpose** · Test specific authority-bound cryptographic rejection.
- **Preconditions** · Real Ed25519 keys, time and status fixtures and canonical signed objects.
- **Procedure** · Change signature, revise a signed snapshot number, substitute Passport claims, retire the old trust anchor and test expiry/unavailable currency.
- **Expected result** · Each untrusted, stale or unavailable object is rejected at its verification boundary.
- **Failure criteria** · Invalid object verifies or normal use begins with unknown currency.
- **Evidence** · Signature/trust IDs, rejection statuses and positive control.

## Authoritative Central repository

<a id="themis-repo-0001"></a>

### THEMIS-REPO-0001 — PostgreSQL competing updates

- **Requirement** · BL-0010 AC-5, AX-05/10, DR-2. **Level** · Integration.
- **Purpose** · Prove one exact committed head under contention.
- **Preconditions** · Live primary/synchronous standby, two service instances, identical expected revision, different candidates and operation IDs.
- **Procedure** · Release two API loads together. Read head and both operation outcomes. On a new precondition retry the loser.
- **Expected result** · Exactly one original update succeeds. The other sees conflict. The next update advances one revision and a verified signed snapshot agrees with the head.
- **Failure criteria** · Two original commits, skipped/mixed revision or a snapshot that differs from the independently read committed head.
- **Evidence** · Barrier order, SQL replication state/head/operation observations and snapshot digest.

<a id="themis-repo-0002"></a>

### THEMIS-REPO-0002 — Policy load and retrieval authority

- **Requirement** · BL-0010 AC-5, AX-07. **Level** · Integration.
- **Purpose** · Deny unauthorised state change or publication even when the caller is authenticated.
- **Preconditions** · Valid current repository, permitted administrator and authenticated Role lacking privileges.
- **Procedure** · Attempt load and snapshot read with absent/stale authority and valid wrong Role. Load only through governed API. Inspect deployment paths for local files/raw consumer SQL.
- **Expected result** · Only authorised API operation mutates or returns authority. A denied load leaves head and operation history unchanged. Files and consumer SQL are outside the supported loading path.
- **Failure criteria** · Read/load bypass or state advance on denied request.
- **Evidence** · Decision per operation, unchanged head, supported interface inventory.

<a id="themis-repo-0003"></a>

### THEMIS-REPO-0003 — Known-result operation-ID replay

- **Requirement** · BL-0010 AC-5, AX-15. **Level** · Integration.
- **Purpose** · Preserve idempotence and reject incompatible reuse.
- **Preconditions** · One successful API commit with known actor and content digest.
- **Procedure** · Repeat same UUID with same content/actor from the second service. Repeat separately with changed actor and changed content.
- **Expected result** · Matching retry returns original result without another revision. Conflicting reuse is rejected without changing state.
- **Failure criteria** · Duplicate mutation, original record overwritten or differing actor/content accepted.
- **Evidence** · Operation record, both clients' outcomes and authoritative revision count.

<a id="themis-repo-0004"></a>

### THEMIS-REPO-0004 — Commit acknowledgement lost after durability

- **Requirement** · BL-0010 AC-5, AX-15, Framework §9.2. **Level** · Integration.
- **Purpose** · Distinguish durable commit from its returned acknowledgement.
- **Preconditions** · Two live database instances, observable operation row, test-controlled response fault, fresh independent lookup.
- **Procedure** · Withhold the response after database confirms commit in the isolated harness. Observe caller, concurrent publication attempt and later lookup/retry of the original operation ID.
- **Expected result** · Once the exact commit is authoritatively established, result corresponds to one committed operation. No unconfirmed new revision is supplied as authority. The established previous head remains distinct from the candidate until reconciliation.
- **Failure criteria** · Fresh commit outcome assumed before lookup, duplicate result or invalid snapshot.
- **Evidence** · Fault phase witness, operation record, ordering of lookup and publication, digests.

<a id="themis-repo-0005"></a>

### THEMIS-REPO-0005 — Commit interrupted before durability

- **Requirement** · BL-0010 AC-5, AX-05/15. **Level** · Integration.
- **Purpose** · Verify rollback and controlled retry of the original operation.
- **Preconditions** · Live HA, verified old head and deterministic failure before commit.
- **Procedure** · Interrupt before durable commit. Check on fresh authoritative connection, then retry the original operation ID once the prior result is established.
- **Expected result** · Old head survives the interruption. Retry can establish one exact new revision.
- **Failure criteria** · Candidate published as committed, dangling partial state or duplicate advance.
- **Evidence** · Fault boundary, transaction outcome, operation history and snapshot evidence.

<a id="themis-repo-0006"></a>

### THEMIS-REPO-0006 — Indeterminate commit and unavailable reconciliation

- **Requirement** · BL-0010 AC-5/9, AX-15/17. **Level** · Integration.
- **Purpose** · Ensure uncertainty remains explicit through bounded retry and recovery.
- **Preconditions** · Live HA, stable operation UUID, controlled commit-response failure and temporarily unavailable fresh lookup.
- **Procedure** · Withhold reply and lookup. Attempt normal result/publication, restore lookup and reconcile, then repeat original UUID according to confirmed state. Run both underlying committed and uncommitted variants.
- **Expected result** · Caller gets explicit unresolved outcome, no speculative publication or blind retry. Restored authority yields at most one operation record and one coherent head.
- **Failure criteria** · Report success/failure from assumption, sign an unconfirmed revision or bypass original operation identity.
- **Evidence** · Lost-response and lookup witnesses, unresolved result, confirmed end state and retry chronology.

<a id="themis-repo-0007"></a>

### THEMIS-REPO-0007 — Single PostgreSQL member loss

- **Requirement** · BL-0010 AC-5, AX-05/10. **Level** · Integration.
- **Purpose** · Prove retained policy and associated Passport authority under genuine HA.
- **Preconditions** · Real synchronous primary/standby verified before interruption, established revision and credential.
- **Procedure** · Stop current primary, promote standby through test-controlled mechanism and bind fresh service collaborators to it. Validate repository and read with current Passport.
- **Expected result** · Promoted authority retains revision, content and Passport state. Any authority unavailable during the transition cannot grant.
- **Failure criteria** · Lost committed identity/revision, cached promotion of authority or inconsistent read.
- **Evidence** · Replication proof, promotion timeline, old/new head and credential outcome.

## Registration, local authority and repository distribution

<a id="themis-satl-0001"></a>

### THEMIS-SATL-0001 — Native transport

- **Requirement** · BL-0010 AC-6, DR-2. **Level** · Integration.
- **Purpose** · Confirm authentication/encryption configuration and independent failure behaviour.
- **Preconditions** · Real JGroups channels, approved member configuration and protected fixture keys.
- **Procedure** · Run allowed round trip, then independently use an unauthorised member and incompatible trust material.
- **Expected result** · Approved channels exchange canonical messages. Unauthorised transport yields no accepted control exchange.
- **Failure criteria** · A denied member or incorrect trust yields an accepted exchange, or the approved control fails.
- **Evidence** · Effective stack, membership views from both nodes, message receipt and rejection observations.

<a id="themis-satl-0002"></a>

### THEMIS-SATL-0002 — Registration with live transport

- **Requirement** · BL-0010 AC-6, AX-06/07, DR-2. **Level** · Integration.
- **Purpose** · Establish that membership alone cannot establish operation authority.
- **Preconditions** · Real JGroups cluster admitting a test Satellite and Central registration port fed by independent authorisation fixture.
- **Procedure** · Attempt registration with allowed and denied verified identities, wrong node identity, unavailable identity, and no registration. Observe poll/retrieval and local state.
- **Expected result** · Only the allowed identity/node pair can establish normal authority after current snapshot verification. Others have no usable authority.
- **Failure criteria** · Mere membership or spoofed/unavailable identity yields current authority or a local grant.
- **Evidence** · Native membership, registration decision, snapshot/currency and local state per vector.

<a id="themis-satl-0003"></a>

### THEMIS-SATL-0003 — Continuing control-operation authority

- **Requirement** · BL-0010 AC-6/7, AX-07, DR-2, Framework §6.1. **Level** · Integration.
- **Purpose** · Verify each registration, heartbeat use, polling and retrieval decision under current Themis authority.
- **Preconditions** · Supported control policy binding, registered operational Satellite and unchanged mounted transport credentials.
- **Procedure** · Remove operation permission or revoke Satellite eligibility with transport available. Observe next heartbeat use, poll and retrieval. Exercise withdrawal during a pending refresh and denied re-registration.
- **Expected result** · Known invalid Satellite loses affected grants and cannot continue refreshing. Operation authorisation remains effective independently of transport. Any permissible re-establishment needs current verification.
- **Failure criteria** · Cached registration or transport membership lets affected operations continue after known invalidity.
- **Evidence** · Policy/authority transition, redacted control traces, state and local decision.

<a id="themis-satl-0004"></a>

### THEMIS-SATL-0004 — Atomic replacement while deciding

- **Requirement** · BL-0010 AC-6/7, AX-05/06, DR-2. **Level** · Integration.
- **Purpose** · Prevent mixed content/revision or permit during a required refresh.
- **Preconditions** · Active revision N with policy granting a distinguishable action, N+1 changes the result.
- **Procedure** · Hold the full snapshot after sending the verified N+1 heartbeat. Run local requests before, during and after activation including a controlled concurrent request at handover. Present an obsolete signed N during refresh.
- **Expected result** · Before the known change outcomes reflect N. While N+1 is required but unavailable no affected operation grants. After verification decisions reflect only a coherent N+1. Old N cannot reactivate.
- **Failure criteria** · Mixed revision/content, grant based on known obsolete state, or partial activation.
- **Evidence** · Barrier trace, ordered decisions with revision/digest and host counters where applicable.

<a id="themis-satl-0005"></a>

### THEMIS-SATL-0005 — Invalid control material and retained state

- **Requirement** · BL-0010 AC-6/7, AX-07, Framework §6.1. **Level** · Integration.
- **Purpose** · Prove a required failed verification cannot be cleared by heartbeat alone.
- **Preconditions** · Operational agent, real verifier, held delivery and trusted clock.
- **Procedure** · Independently inject invalid required snapshot, mismatched signed digest, untrusted signer/node, future/stale or inconsistent currency and invalid heartbeat signature. After each, send a valid heartbeat alone before delivering the currently verified full authority.
- **Expected result** · Immediately withhold affected use after required verification failure. Heartbeat alone does not clear known invalid/stale/revoked authority. Resume only after applicable verified authority.
- **Failure criteria** · Failed material accepted, later heartbeat clears known invalidity prematurely, or local replica failure is claimed as confirmed Central corruption.
- **Evidence** · Fault specimen identifiers, signed-state chronology, decision reasons and local/control observations.

<a id="themis-satl-0006"></a>

### THEMIS-SATL-0006 — Bounded disconnected operation

- **Requirement** · BL-0010 AC-6/7, AX-10, Framework §6.1. **Level** · Integration.
- **Purpose** · Prove local decisions need no Central round trip and expire exactly at the configured bound.
- **Preconditions** · Operational locally verified authority, controlled clock, instrumented channel and Passport valid beyond bound.
- **Procedure** · Remove network contact without introducing a known invalidation. Decide just before, at and just after last authorised heartbeat plus the configured bound. Attempt a stale/invalid heartbeat during the outage.
- **Expected result** · Before the bound established still-valid local use is available. At/after the bound it withholds. Invalid messages never extend the bound. Individual calls trigger no remote decision request.
- **Failure criteria** · Advance timeout from unauthorised data, operation after bound or per-decision Central call.
- **Evidence** · Clock instants, last accepted heartbeat, transport counts and decisions.

<a id="themis-satl-0007"></a>

### THEMIS-SATL-0007 — Deployment-managed rotation

- **Requirement** · BL-0010 AC-6/7, DR-2. **Level** · Integration.
- **Purpose** · Re-establish authority using approved replacement trust.
- **Preconditions** · Protected deployment signing/verification inputs, old and replacement keys, approved rotation configuration and live Central/Satellite.
- **Procedure** · Roll the configured trust and signing material through its supported path. Test current material under replacement trust, retired old material and old revision signed with a current key.
- **Expected result** · Current approved trust verifies; retired or obsolete evidence cannot grant. Loss of applicable verification trust blocks until re-established.
- **Failure criteria** · Use of retired/unapproved key, unsigned gap in verification or foreign instance treated as logical signer.
- **Evidence** · Trust version/key IDs, verified snapshots and heartbeat/Passport state, process/configuration events.

<a id="themis-satl-0008"></a>

### THEMIS-SATL-0008 — Agent restart and authorised rejoin

- **Requirement** · BL-0010 AC-6/7, AX-05/07/10. **Level** · Integration.
- **Purpose** · Verify stale retained state does not confer startup authority.
- **Preconditions** · Supported host and Central, prior active snapshot, controllable Central connectivity and current revision.
- **Procedure** · Stop/restart host cold and with retained state while Central is unavailable. Restore transport only, then authorized registration and full current authority. Repeat after a partition requiring re-registration.
- **Expected result** · Host remains blocked until currently authorised connection/registration and verified applicable authority. Once restored, decisions reflect current currency and revision.
- **Failure criteria** · Cache startup permission, transport-only recovery, or decision accepted with missing trust/registration.
- **Evidence** · Process/channel lifecycle, reload and registration trace, ordered blocked/operational transitions, decision and effect.

<a id="themis-satl-0009"></a>

### THEMIS-SATL-0009 — Current policy under still-valid Passport

- **Requirement** · BL-0010 AC-7, BL-0011 AC-3. **Level** · Integration.
- **Purpose** · Show definition update changes local outcome without reissue.
- **Preconditions** · Current signed Passport, policy denying CHANGE initially and permitted scoped update.
- **Procedure** · Decide ACCESS and CHANGE, load a changed definition through management, await verified activation and repeat with the same Passport.
- **Expected result** · ACCESS remains permitted and CHANGE changes on the new verified revision. Passport is unchanged.
- **Failure criteria** · Decision changes before activation, persists on stale content or requires reissue.
- **Evidence** · Before/after result, active revision and same opaque Passport ID/digest.

## Audit, bootstrap and recovery

<a id="themis-boot-0001"></a>

### THEMIS-BOOT-0001 — Restricted deployment identity

- **Requirement** · BL-0010 AC-8, DR-2/6. **Level** · Integration.
- **Purpose** · Prove only an eligible verified deployment identity can act independently of downstream services.
- **Preconditions** · PostgreSQL, Kleio and other Harmonia services unreachable; scoped protected bootstrap trust and durable journal available.
- **Procedure** · Exercise essential bootstrap/recovery request with eligible identity. Try unverifiable, wrong and ordinary operational identity, and an out-of-scope request.
- **Expected result** · Only the verified eligible identity performs the bounded operation and records the occurrence. No operational authority is established.
- **Failure criteria** · Required unavailable downstream becomes a dependency for scoped eligibility, or wrong identity/privilege succeeds.
- **Evidence** · Dependency isolation witness, grant and denial reasons and journal occurrence/accountability.

<a id="themis-boot-0002"></a>

### THEMIS-BOOT-0002 — Initial governed load

- **Requirement** · BL-0010 AC-5/8, BL-0011 AC-3/5, DR-2. **Level** · Integration.
- **Purpose** · Prevent normal authority before a confirmed API load and disable retained Bootstrap Role on activation.
- **Preconditions** · Empty live HA pair, valid restricted bootstrap policy and journal, controllable readiness/permission.
- **Procedure** · Attempt normal read/use before loading. Fail a load at a controlled transition, then complete a governed initial load and reattempt. Reuse retained bootstrap credentials in normal operation.
- **Expected result** · No normal authority before confirmed load and readiness. Once operational, bootstrap privilege is unavailable.
- **Failure criteria** · Local file/policy used as normal authority, speculative operation or bootstrap still usable.
- **Evidence** · API and head chronology, state, requests and journal IDs.

<a id="themis-journal-0001"></a>

### THEMIS-JOURNAL-0001 — Journal replay and write isolation

- **Requirement** · BL-0010 AC-9, BL-0011 AC-5, AX-07/15. **Level** · Integration.
- **Purpose** · Retain exact accountable occurrence evidence across reopen and distinguish integrity faults.
- **Preconditions** · Protected durable test directory and independently copied files from same intact journal.
- **Procedure** · Reopen and compare exact sequence. In fresh variants use wrong key, mutated record, truncated write, unsupported path permissions and throwing append.
- **Expected result** · Intact replay retains original ID/time/actor/context/outcome. Invalid variants do not furnish verified evidence or permits.
- **Failure criteria** · Any corruption accepted, append failure appears as grant, or wrong-key test merely detects an earlier mutation.
- **Evidence** · Test side effect, recorded/replayed occurrence equality, independent fault/result and permissions.

<a id="themis-journal-0002"></a>

### THEMIS-JOURNAL-0002 — Failed essential evidence capture

- **Requirement** · BL-0010 AC-9, AX-07/14, Framework §9.1. **Level** · Integration.
- **Purpose** · Assert correct local withholding and halt handoff.
- **Preconditions** · Eligible identity, otherwise matching bootstrap/recovery request, failing durable append and recording control port.
- **Procedure** · Fail append before completion. Repeat in the distinct post-commit bootstrap-load evidence window, with the affected operation held at the completion gate.
- **Expected result** · Pre-operation failure withholds and emits the applicable halt request. After a known commit, preserve which revision committed and withhold completion pending evidence/reconciliation.
- **Failure criteria** · Permit or ordinary success, wrong signal or misleading rollback claim.
- **Evidence** · Journal error, exact signal/reason, operation ID, head and local result.

<a id="themis-audit-0001"></a>

### THEMIS-AUDIT-0001 — Normal audit before mutation

- **Requirement** · BL-0010 AC-9, BL-0011 AC-5, AX-07. **Level** · Integration.
- **Purpose** · Prove authoritative confirmation is mandatory for each governed operation that requires it.
- **Preconditions** · Ordinary repository/load/read, Passport and Role-assignment paths with otherwise valid authority, known state and audit callback controlled independently.
- **Procedure** · For each applicable path, return refusal, exception and unconfirmed receipt. Retain a successful old journal or unconfirmed receipt as a separate negative vector.
- **Expected result** · No governed success, snapshot release or mutation that requires pre-confirmation. Correct withheld result and applicable hold request.
- **Failure criteria** · Any normal success due to local journal/receipt, unintended revision/ledger/eligibility change or omitted control handoff.
- **Evidence** · Before/after durable observations, exact callback stage and control signal/reason.

<a id="themis-audit-0002"></a>

### THEMIS-AUDIT-0002 — Normal audit after mutation

- **Requirement** · BL-0010 AC-9, AX-07/15. **Level** · Integration.
- **Purpose** · Keep committed state, audit uncertainty and further authority distinct.
- **Preconditions** · Otherwise valid repository/Passport/Role mutation, confirmed pre-capture, controlled completion failure.
- **Procedure** · Let commit complete, then independently refuse, throw or leave authoritative capture unconfirmed. Observe return, authoritative records, Passport recovery/compensation where applicable and control signal.
- **Expected result** · No ordinary successful completion. Exact committed effects and unconfirmed audit stay distinguishable. Required affected authority withholds and handoff requests the applicable hold.
- **Failure criteria** · Reports rollback for confirmed commit, returns successful usable authority, or loses correlation.
- **Evidence** · Mutation ID and both capture stages, durable outcome, compensation and control observations.

<a id="themis-recov-0001"></a>

### THEMIS-RECOV-0001 — Distinguish a bad replica from authoritative corruption

- **Requirement** · BL-0010 AC-9, AX-07/14, DR-2. **Level** · Integration.
- **Purpose** · Protect correct control scope during an integrity incident.
- **Preconditions** · Valid authoritative head and Satellite, independent clean/failed fixtures and signal recorder.
- **Procedure** · Present invalid required replica in one test. In a separate test expose confirmed corrupt authority on the committed repository read seam. Attempt normal operations and check signals before/after diagnosis.
- **Expected result** · Replica failure blocks locally until source is established. Confirmed authoritative corruption prevents normal use and requests HOLD_GLOBAL.
- **Failure criteria** · Replica error escalates as confirmed source corruption, corrupted authority is signed/used, or required global hold is missing.
- **Evidence** · Verification decision, independent source evidence, no published corrupt snapshot and exact handoff signal.

<a id="themis-recov-0002"></a>

### THEMIS-RECOV-0002 — Loss of both HA members

- **Requirement** · BL-0010 AC-9, AX-07/10, Framework §9.2. **Level** · Integration.
- **Purpose** · Withhold locally and hand off a halt without relying on PostgreSQL.
- **Preconditions** · Operational independent Centrals, actual live HA pair, supported detection/hand-off and controlled permission.
- **Procedure** · Make each member unavailable and verify both are down. Observe in-flight and new normal requests, issuance/snapshot publication and control handoff.
- **Expected result** · No new authority from cache or local evidence. Themis withholds; the required SYSTEM_HALT handoff remains observable without the database.
- **Failure criteria** · Normal success during complete authority loss, no halt handoff, or treating unknown operation as rolled back.
- **Evidence** · Database fault timeline, each Central state, exact signal and in-flight operation status.

<a id="themis-recov-0003"></a>

### THEMIS-RECOV-0003 — Verified restoration and permission gate

- **Requirement** · BL-0010 AC-8/9, AX-07/10/15. **Level** · Integration.
- **Purpose** · Prove restored connectivity, readiness and externally granted permission are separately necessary.
- **Preconditions** · Withheld service and controlled control/permission port, valid and corrupt candidate recovery states.
- **Procedure** · Restore connectivity without valid head, then verified head with permission withheld/unavailable, then supply permission while required audit remains unconfirmed, finally restore the applicable prerequisites. Try recovery entry while normal processing is permitted.
- **Expected result** · No normal success until each applicable authority, permission and audit gate is satisfied. Indeterminate prior operations remain distinguishable. Entry into restricted recovery requires withheld normal processing.
- **Failure criteria** · Any partial restoration clears withholding, or journal is used as the audit gate.
- **Evidence** · Gate transition matrix, source verification, audit/control chronology and effect observations.

<a id="themis-boot-0003"></a>

### THEMIS-BOOT-0003 — Operational versus immutable bootstrap content

- **Requirement** · BL-0011 AC-5, BL-0010 AC-8/9, AX-06/07. **Level** · Integration.
- **Purpose** · Ensure operational definitions cannot expand bootstrap or replace audit evidence.
- **Preconditions** · Distinct operational repository and deployment trust/immutable restricted bootstrap definitions, test journal and normal audit port.
- **Procedure** · Through authorised API alter operational policy to include an otherwise attractive grant, then request that scope during controlled recovery and supply successful local journal evidence as a normal-audit substitute.
- **Expected result** · Restricted scope remains confined to deployment bootstrap content; journal cannot satisfy mandatory normal audit.
- **Failure criteria** · Bootstrap scope expands from operational content, normal succeeds from journal, or authority source is ambiguous.
- **Evidence** · Before/after digests of both content sets, decisions, audit state and design-boundary trace.

<a id="themis-boot-0004"></a>

### THEMIS-BOOT-0004 — Interrupted bootstrap/provisioning retry

- **Requirement** · BL-0010 AC-5/9, AX-15/17. **Level** · Integration.
- **Purpose** · Preserve commit and evidence facts across interruption.
- **Preconditions** · Controlled operation ID, live initial-load or first Role provision path, exact authoritative observation and durable journal.
- **Procedure** · Interrupt between authoritative commit and confirmed journal completion. Reopen journal, reconcile exact original operation, and observe retry/readiness under supported conditions.
- **Expected result** · Uncertain completion stays explicit; prior committed state is not lost or unknowingly duplicated, and normal readiness does not precede required evidence.
- **Failure criteria** · Silent completion, duplicate authoritative state, missing correlation or mistaken rollback claim.
- **Evidence** · Operation ID, durable repository/eligibility state, original/replayed occurrence and withheld status.

## Independently deployed Central

<a id="themis-cent-0001"></a>

### THEMIS-CENT-0001 — Central production configuration, startup and readiness

- **Requirement** · BL-0010 AC-5/8/9, DR-2, Framework §9. **Level** · Integration.
- **Purpose** · Verify the supported runnable Central with controlled dependency readiness.
- **Preconditions** · Launchable committed candidate, real HA backing and externally supplied test identity, secrets, signing trust and audit/permission ports.
- **Procedure** · Start with one required configuration input missing or wrong per vector, then with usable configuration but unavailable/invalid authority. Restore valid configuration and authority. Probe bound service, reported operational state, guarded load/read and Satellite bootstrap.
- **Expected result** · Failure remains explicit and Central does not offer usable normal authority before verified readiness. Valid configuration starts a functioning service with the correct attributable identity and logical signer.
- **Failure criteria** · Socket bound treated as readiness, secret exposed, or usable normal authority from invalid configuration.
- **Evidence** · Production launch command/artifact, redacted config, dependencies, process/ready observations and API outcomes.

<a id="themis-cent-0002"></a>

### THEMIS-CENT-0002 — Two independent active Central processes

- **Requirement** · BL-0010 AC-5, software DR-5, Architecture DR-2. **Level** · Integration.
- **Purpose** · Demonstrate real active/active operation and attribution.
- **Preconditions** · Two separately started Central processes using production entry and independent configuration, one live shared synchronous HA pair and live JGroups.
- **Procedure** · Prove each serves governed requests under its own identity. Send competing expected-head loads through different processes, retrieve exact signed authority from both, then stop one and repeat a permitted operation through the survivor.
- **Expected result** · One coherent committed result, both serving instances distinguishable and same logical signature authority. Survivor continues subject to current verified dependencies.
- **Failure criteria** · Both endpoints served by one process, contradictory heads, unattributable publication or unavailable survivor despite healthy prerequisites.
- **Evidence** · Process IDs, operation and heartbeat attribution, replication/head state and signing evidence.

<a id="themis-cent-0003"></a>

### THEMIS-CENT-0003 — Graceful Central shutdown

- **Requirement** · BL-0010 AC-5/6/9, AX-10/15. **Level** · Integration.
- **Purpose** · Verify clean withdrawal of the affected instance and preservation of in-flight truth.
- **Preconditions** · Two active processes, Satellite, a confirmed normal operation and one controlled in-flight operation.
- **Procedure** · Request supported graceful shutdown of one Central. Observe cessation of publication and handling of admitted/incomplete work. Continue supported operations through remaining Central.
- **Expected result** · Stopping instance ceases offering authority; confirmed effects remain coherent and incomplete outcomes are explicit. No stale heartbeat extends authority. Survivor stays usable if prerequisites remain.
- **Failure criteria** · Continued authoritative output after shutdown, silent loss or duplicate state, or lost surviving capacity.
- **Evidence** · Lifecycle/exit status, control and in-flight timelines and durable records.

<a id="themis-cent-0004"></a>

### THEMIS-CENT-0004 — Abrupt termination and one-member failover

- **Requirement** · BL-0010 AC-5/9, AX-05/10/15. **Level** · Integration.
- **Purpose** · Verify loss of a Central and loss of a database member at real service boundaries.
- **Preconditions** · Independent active Centrals, live HA with supported failover configuration, Satellite and stable in-flight operation ID.
- **Procedure** · In separate runs abruptly terminate a Central before acknowledgement and stop the database primary. Observe survivor/authority. Promote/redirect under supported process and reconcile original operation, then restart the killed Central.
- **Expected result** · Verified coherent state survives supported failover. No uncertain claim grants. Returning Central verifies current durable state/trust before becoming operational.
- **Failure criteria** · Duplicate/contradictory revisions or credentials, unsafe readiness or old authority served.
- **Evidence** · Failure/process events, database/failover and endpoint chronology, definite/uncertain operation evidence and restart checks.

<a id="themis-cent-0005"></a>

### THEMIS-CENT-0005 — Deployed recovery and re-establishment

- **Requirement** · BL-0010 AC-6/9, AX-07/10, DR-2. **Level** · Integration.
- **Purpose** · Verify complete outage restoration with accountable authority and local gates.
- **Preconditions** · Independent Central processes and representative Satellite host after THEMIS-RECOV-0002, recoverable committed store and controlled downstream permission/audit ports.
- **Procedure** · Restore one DB member and verify committed head. Restart services with invalid then valid trust; hold applicable permission/audit, reconnect/re-register Satellite and release each verified gate.
- **Expected result** · Restarted Central withholds until it verifies authoritative state/trust and applicable gates. Restarted Satellite gets no cached authority. Normal processing resumes only after verified readiness, permission and applicable audit.
- **Failure criteria** · Early publication or effect, unchecked restart, global clearance attributed to Themis or unresolved prior operation discarded.
- **Evidence** · Process/authority/permission/audit timeline, committed snapshot, decision and exact control handoff.

## Governed vocabulary

<a id="themis-vocab-0001"></a>

### THEMIS-VOCAB-0001 — Patient example, code identity and source correspondence

- **Requirement** · BL-0011 AC-1, AX-02/04/06. **Level** · Integration.
- **Purpose** · Trace a bounded FHIR R4-informed example using independently governed Harmonia permission.
- **Preconditions** · Exact definition file and FHIR R4 Patient content-schema authority, synthetic IU and independent facts.
- **Procedure** · Record code system/code/version, canonical Topics, context, trusted source, policy/item/profile/Role. Run a governed valid request and a request relying on FHIR terminology alone without governed permission.
- **Expected result** · Internal correspondence is complete; only actual governed authority can grant. Human-readable labels and FHIR names establish no permission.
- **Failure criteria** · Name/display substitutes for Topic authority, unstable identity or terminology-only grant.
- **Evidence** · Reviewed inventory and exact source/observed decision links.

<a id="themis-vocab-0002"></a>

### THEMIS-VOCAB-0002 — Scoped infrastructure vocabulary

- **Requirement** · BL-0011 AC-1/3, BL-0010 AC-5/6, AX-04/06. **Level** · Integration.
- **Purpose** · Verify repository and Satellite-control operations are traced to release-governed definitions.
- **Preconditions** · Same release content includes repository and registration/heartbeat/poll/retrieve cases, exact facts and authorised roles.
- **Procedure** · Inventory each operation against release definitions. Load them through the governed API. Exercise matching and unselected/wrong-privilege variants for each operation.
- **Expected result** · Named and versioned definitions trace to exact facts and complete Role composition. Only intended operations grant under applicable authority.
- **Failure criteria** · Test-owned names or hard-coded permit must stand in for the governed case, or an operation bypasses it.
- **Evidence** · Definition inventory, load/revision evidence, operation decisions and role/fact trace.

<a id="themis-vocab-0003"></a>

### THEMIS-VOCAB-0003 — Dictionary regeneration and incompatible use

- **Requirement** · BL-0011 AC-2, BL-0010 AC-3, AX-14. **Level** · Integration.
- **Purpose** · Connect deterministic generation, compile-time safety and negative runtime parity.
- **Preconditions** · JDK 21, governed definitions, valid/invalid compile snippets and independent exact-IU facts.
- **Procedure** · Regenerate and compare. Compile valid helper call, then same call with wrong type and inspect relevant diagnostic. Run generated/direct equivalents for valid and missing/invalid facts. Submit a direct request for a scope outside the supported Foundation request contract and identify the unsupported or unregistered fact at the registration/validation gate.
- **Expected result** · Exact same source; valid call compiles and incompatible type fails for the intended diagnostic; equivalent inputs have corresponding outcomes, unsupported requests require explicit non-permit.
- **Failure criteria** · False green from broken classpath, helper grants despite mismatched facts or unsupported direct operation acts.
- **Evidence** · Generated source comparison, both compiler outputs, fact vector and decision parity.

<a id="themis-vocab-0004"></a>

### THEMIS-VOCAB-0004 — Actual release content through snapshot, group and host

- **Requirement** · BL-0011 AC-2/3/4, BL-0010 AC-2/4/7. **Level** · Integration.
- **Purpose** · Join exact vocabulary to enforced positive and negative decisions and revision changes.
- **Preconditions** · Release content with governed management and representative host. Signed current Passport and controlled exact facts.
- **Procedure** · Load initial content, decide Patient and infrastructure requests, run mixed grouped operation, try authenticated unauthorised load, then authorised definition update and verify activation with same Passport. Repeat wrong Role, split match, wrong-version label, unavailable facts, expired and retained revoked Passport and obsolete revision vectors.
- **Expected result** · Positive tested grants and revision-linked changes only under current authority. Every failed member/authority prevents operation and reports a distinguishable result. Denied load preserves revision.
- **Failure criteria** · Fixture pre-decides the grant, mixed or invalid operation executes, denied load changes state or decision is not attributable to revision/Passport.
- **Evidence** · All case IDs, role/fact decisions, head/snapshot and guarded effect timeline.

## Architectural conformance and later System verification

<a id="themis-module-0001"></a>

### THEMIS-MODULE-0001 — Dependency and module boundaries

- **Requirement** · Software HCRL DR-8/9, AX-04/06, AGENTS.md §§2–3. **Level** · Integration.
- **Purpose** · Demonstrate software allocation independently of application tests.
- **Preconditions** · Exact build descriptors, effective dependency graph, compiled types and Calliope security sources.
- **Procedure** · Inspect/test actual imports and API signatures and Maven scopes. Trace JDBC ownership, JGroups allocation, provider-neutral API, acyclic dependency direction and absence of production Paradeigma imports/dependencies.
- **Expected result** · Ownership matches DR-8/9 and the leaf invariant. No direct Keycloak library dependency or production-layer edge violating the allocation.
- **Failure criteria** · Unapproved dependency or build/API leak despite passing package scans.
- **Evidence** · Effective graph and sampled compiled/signature/production enforcement results with paths.

<a id="themis-diag-0001"></a>

### THEMIS-DIAG-0001 — Correlation and safe diagnostics

- **Requirement** · BL-0010 AC-1/4/9, AX-07/08/14, AGENTS.md Invariant 7. **Level** · Integration.
- **Purpose** · Verify outcomes can be reconciled without disclosing identity assertions or synthetic confidential content.
- **Preconditions** · Synthetic marker values for tokens, PHI analogues and secrets, correlated normal/denied/uncertain scenarios.
- **Procedure** · Inspect retained test observations and operational diagnostic output at relevant seams. Check decision reason, revision, selected Role, operation/occurrence and Central instance as applicable.
- **Expected result** · Evidence differentiates outcomes and correlates to durable state. No sensitive marker appears in retained non-clinical output.
- **Failure criteria** · Unattributable outcome, missing distinction or sensitive disclosure.
- **Evidence** · Redacted audit/diagnostic captures, correlation table, marker check results without recording marker values.

<a id="themis-flow-0001"></a>

### THEMIS-FLOW-0001 — Governed actual Harmonia ingress/processing/egress

- **Requirement** · BL-0010 AC-3/4, BL-0011 AC-1/4, Architecture DR-1/6, AX-02/07. **Level** · System.
- **Purpose** · Exercise authorisation across operational host and data-owner boundaries.
- **Preconditions** · Delivered consumer, actual trusted facts and governed operation correspondence, solution runtime, Paradeigma if sufficiently implemented.
- **Procedure** · Drive synthetic permitted and denied ingress followed by protected reads and denied release where applicable. Trace G01 identity-only handoff and check boundary-specific outcomes.
- **Expected result** · Only authorised effects occur at each boundary. A denied release has the required outcome without incorrectly rewriting earlier independently committed authorised work.
- **Failure criteria** · Actual consumer bypasses a check, unauthorised egress or protected facts come from the caller.
- **Evidence** · End-to-end input/outputs, registered checkpoints, decisions and durable effects.

<a id="themis-audit-0003"></a>

### THEMIS-AUDIT-0003 — Kleio authoritative capture and journal import

- **Requirement** · BL-0010 AC-9, BL-0011 AC-5, Architecture DR-2/4/6, AX-07. **Level** · System.
- **Purpose** · Prove the full source-evidence to authoritative AuditEvent chain.
- **Preconditions** · Owning Audit increment with real Kleio, deployed Themis and operational dependencies.
- **Procedure** · Run normal mandatory capture, fail it at governed boundary, recover, and import/replay a protected bootstrap journal through the authorised path.
- **Expected result** · Normal withholding reflects actual durable acceptance. Kleio validates, correlates and reconciles source occurrences into authoritative records without authority transfer or unintended duplicates.
- **Failure criteria** · Local repair or receipt bypasses authoritative capture, import loses original occurrence correspondence, or audit falsely confirms.
- **Evidence** · Linked seed occurrences and AuditEvent IDs, mutation/acknowledgement timeline and reconciliation record.

<a id="themis-recov-0004"></a>

### THEMIS-RECOV-0004 — Kybernetes halt, partition and recovery

- **Schedule** · TF-SY03 moves from 0.0.2 to integrated Paradeigma at 0.0.4. THEMIS-AUDIT-0003 remains due at 0.0.3.

- **Requirement** · BL-0010 AC-9, Architecture DR-3/6, AX-07/10/15. **Level** · System.
- **Purpose** · Observe globally governed processing permission and verified automatic clearance.
- **Preconditions** · Actual Kybernetes and affected deployed components with resolved control prerequisites.
- **Procedure** · Fail shared authority and exercise partition with a verified hold/halt. Deliver old/unqualified clearance evidence, then restore applicable true authority and observe verified clearance.
- **Expected result** · No unsafe continuation or restart under a stale control state. Global control handoff, distribution and clearance come from their governed owner.
- **Failure criteria** · Multiple incompatible control outcomes, premature resumption or stale clearance.
- **Evidence** · Cross-component timing, source/control freshness and actual blocked/resumed effects.

<a id="themis-interop-0001"></a>

### THEMIS-INTEROP-0001 — Qualified cross-language participation

- **Requirement** · BL-0010 AC-9, Architecture DR-6. **Level** · System.
- **Purpose** · Verify equivalent authority or audit participation once contract is governed.
- **Preconditions** · Actual owning increment and accepted cross-language participation boundary.
- **Procedure** · Exercise normal participation, unavailable authority and verified re-establishment through the selected real other-language component.
- **Expected result** · Same authority boundaries and observable withholding apply as required by the accepted participation contract.
- **Failure criteria** · Integration uses synthetic callback as proof of deployed cross-language behaviour or bypasses applicable authority.
- **Evidence** · Cross-language runtime traces and authority/decision evidence.

## Coverage index

Every accepted backlog AC is listed below. The scenarios define the required execution boundary and expected evidence. Record candidate-specific reuse, coverage, readiness and exact executable references in the applicable HCRL evidence.

| Requirement | Scenarios |
| --- | --- |
| BL-0010 AC-1 | THEMIS-AUTHZ-0001, THEMIS-AUTHZ-0002, THEMIS-PASS-0001, THEMIS-PASS-0002, THEMIS-PASS-0003, THEMIS-DIAG-0001 |
| BL-0010 AC-2 | THEMIS-AUTHZ-0001, THEMIS-AUTHZ-0003, THEMIS-AUTHZ-0004, THEMIS-AUTHZ-0005, THEMIS-AUTHZ-0006, THEMIS-AUTHZ-0007, THEMIS-AUTHZ-0008, THEMIS-HOST-0002, THEMIS-VOCAB-0004 |
| BL-0010 AC-3 | THEMIS-FACT-0001, THEMIS-FACT-0002, THEMIS-FACT-0003, THEMIS-HOST-0002, THEMIS-FACT-0004, THEMIS-VOCAB-0003, THEMIS-FLOW-0001 |
| BL-0010 AC-4 | THEMIS-FACT-0002, THEMIS-HOST-0001, THEMIS-HOST-0002, THEMIS-VOCAB-0004, THEMIS-DIAG-0001, THEMIS-FLOW-0001 |
| BL-0010 AC-5 | THEMIS-REPO-0001, THEMIS-REPO-0002, THEMIS-REPO-0003, THEMIS-REPO-0004, THEMIS-REPO-0005, THEMIS-REPO-0006, THEMIS-REPO-0007, THEMIS-BOOT-0002, THEMIS-BOOT-0004, THEMIS-CENT-0001, THEMIS-CENT-0002, THEMIS-CENT-0003, THEMIS-CENT-0004, THEMIS-VOCAB-0002 |
| BL-0010 AC-6 | THEMIS-PASS-0008, THEMIS-SATL-0001, THEMIS-SATL-0002, THEMIS-SATL-0003, THEMIS-SATL-0004, THEMIS-SATL-0005, THEMIS-SATL-0006, THEMIS-SATL-0007, THEMIS-SATL-0008, THEMIS-CENT-0003, THEMIS-CENT-0005, THEMIS-VOCAB-0002 |
| BL-0010 AC-7 | THEMIS-PASS-0002, THEMIS-PASS-0004, THEMIS-PASS-0005, THEMIS-PASS-0006, THEMIS-PASS-0007, THEMIS-PASS-0008, THEMIS-SATL-0003, THEMIS-SATL-0004, THEMIS-SATL-0005, THEMIS-SATL-0006, THEMIS-SATL-0007, THEMIS-SATL-0008, THEMIS-SATL-0009, THEMIS-VOCAB-0004 |
| BL-0010 AC-8 | THEMIS-BOOT-0001, THEMIS-BOOT-0002, THEMIS-RECOV-0003, THEMIS-BOOT-0003, THEMIS-CENT-0001 |
| BL-0010 AC-9 | THEMIS-REPO-0006, THEMIS-JOURNAL-0001, THEMIS-JOURNAL-0002, THEMIS-AUDIT-0001, THEMIS-AUDIT-0002, THEMIS-RECOV-0001, THEMIS-RECOV-0002, THEMIS-RECOV-0003, THEMIS-BOOT-0003, THEMIS-BOOT-0004, THEMIS-CENT-0001, THEMIS-CENT-0003, THEMIS-CENT-0004, THEMIS-CENT-0005, THEMIS-DIAG-0001, THEMIS-AUDIT-0003, THEMIS-RECOV-0004, THEMIS-INTEROP-0001 |
| BL-0011 AC-1 | THEMIS-FACT-0004, THEMIS-VOCAB-0001, THEMIS-VOCAB-0002, THEMIS-FLOW-0001 |
| BL-0011 AC-2 | THEMIS-AUTHZ-0008, THEMIS-HOST-0001, THEMIS-HOST-0002, THEMIS-VOCAB-0003, THEMIS-VOCAB-0004 |
| BL-0011 AC-3 | THEMIS-SATL-0009, THEMIS-BOOT-0002, THEMIS-VOCAB-0002, THEMIS-VOCAB-0004 |
| BL-0011 AC-4 | THEMIS-AUTHZ-0003, THEMIS-AUTHZ-0004, THEMIS-AUTHZ-0005, THEMIS-FACT-0002, THEMIS-FACT-0003, THEMIS-FACT-0004, THEMIS-PASS-0003, THEMIS-VOCAB-0004, THEMIS-FLOW-0001 |
| BL-0011 AC-5 | THEMIS-BOOT-0002, THEMIS-JOURNAL-0001, THEMIS-AUDIT-0001, THEMIS-BOOT-0003, THEMIS-AUDIT-0003 |

| Authority | Contract and primary scenario groups |
| --- | --- |
| AX-02/04 | External standards and policy/vocabulary authority stay distinct. THEMIS-PASS-0001, THEMIS-PASS-0003, THEMIS-VOCAB-0001, THEMIS-VOCAB-0002, THEMIS-VOCAB-0003 and THEMIS-MODULE-0001. |
| AX-05/06 | PostgreSQL alone establishes committed authority and verified local state remains reconstructable. THEMIS-FACT-0001, THEMIS-FACT-0002, THEMIS-FACT-0003, THEMIS-REPO-0001, THEMIS-REPO-0002, THEMIS-REPO-0003, THEMIS-REPO-0004, THEMIS-REPO-0005, THEMIS-REPO-0006, THEMIS-REPO-0007, THEMIS-SATL-0003, THEMIS-SATL-0004, THEMIS-SATL-0005, THEMIS-SATL-0006, THEMIS-SATL-0007, THEMIS-SATL-0008, THEMIS-SATL-0009 and THEMIS-CENT-0002, THEMIS-CENT-0004, THEMIS-CENT-0005. |
| AX-07 and distributed enforcement | Default-deny controls and mandatory authoritative audit remain intrinsic to the work. THEMIS-AUTHZ-0004, THEMIS-AUTHZ-0005, THEMIS-AUTHZ-0006, THEMIS-AUTHZ-0007, THEMIS-AUTHZ-0008, THEMIS-HOST-0001, THEMIS-HOST-0002, THEMIS-PASS-0002, THEMIS-PASS-0003, THEMIS-PASS-0004, THEMIS-PASS-0005, THEMIS-PASS-0006, THEMIS-PASS-0007, THEMIS-PASS-0008, THEMIS-SATL-0002, THEMIS-SATL-0003, THEMIS-SATL-0004, THEMIS-SATL-0005, THEMIS-SATL-0006, THEMIS-SATL-0007, THEMIS-SATL-0008, THEMIS-BOOT-0001, THEMIS-BOOT-0002, THEMIS-JOURNAL-0001, THEMIS-JOURNAL-0002, THEMIS-AUDIT-0001, THEMIS-AUDIT-0002, THEMIS-RECOV-0001, THEMIS-RECOV-0002, THEMIS-RECOV-0003, THEMIS-BOOT-0003, THEMIS-BOOT-0004 and operating scenarios THEMIS-CENT-0001, THEMIS-CENT-0002, THEMIS-CENT-0003, THEMIS-CENT-0004, THEMIS-CENT-0005. |
| AX-08/10 | Evidence represents actual outcomes and authority reflects distribution/failure. THEMIS-DIAG-0001, THEMIS-PASS-0007, THEMIS-SATL-0004, THEMIS-SATL-0006, THEMIS-SATL-0008, THEMIS-RECOV-0001, THEMIS-RECOV-0002 and THEMIS-CENT-0002, THEMIS-CENT-0003, THEMIS-CENT-0004, THEMIS-CENT-0005. |
| AX-14/15 | Preserve deny versus invalid, unavailable and uncertain outcomes. THEMIS-AUTHZ-0003, THEMIS-AUTHZ-0007, THEMIS-AUTHZ-0008, THEMIS-HOST-0001, THEMIS-HOST-0002, THEMIS-REPO-0003, THEMIS-REPO-0004, THEMIS-REPO-0005, THEMIS-REPO-0006, THEMIS-JOURNAL-0002, THEMIS-AUDIT-0001, THEMIS-AUDIT-0002, THEMIS-RECOV-0001 and THEMIS-BOOT-0004. |
| AX-17 | Preserve unresolved authority and applicable qualification. THEMIS-FACT-0004, THEMIS-REPO-0006, THEMIS-BOOT-0004, THEMIS-FLOW-0001, THEMIS-AUDIT-0003, THEMIS-RECOV-0004, THEMIS-INTEROP-0001 and Q1–Q5. |
| Architecture DR-1/2/6 and software DR-5/8/9 | Current Passport/enforcement and deployment authority, genuine live verification, module boundaries and carried obligations. THEMIS-PASS-0001, THEMIS-PASS-0002, THEMIS-PASS-0003, THEMIS-PASS-0004, THEMIS-PASS-0005, THEMIS-PASS-0006, THEMIS-PASS-0007, THEMIS-PASS-0008, THEMIS-REPO-0001, THEMIS-REPO-0002, THEMIS-REPO-0003, THEMIS-REPO-0004, THEMIS-REPO-0005, THEMIS-REPO-0006, THEMIS-REPO-0007, THEMIS-SATL-0001, THEMIS-SATL-0002, THEMIS-SATL-0003, THEMIS-SATL-0004, THEMIS-SATL-0005, THEMIS-SATL-0006, THEMIS-SATL-0007, THEMIS-SATL-0008, THEMIS-SATL-0009, THEMIS-CENT-0001, THEMIS-CENT-0002, THEMIS-CENT-0003, THEMIS-CENT-0004, THEMIS-CENT-0005, THEMIS-MODULE-0001 and THEMIS-FLOW-0001, THEMIS-AUDIT-0003, THEMIS-RECOV-0004, THEMIS-INTEROP-0001. |


## Stable vector bindings

Each full identifier below denotes its stated condition within its parent case.
The parent procedure, controls, evidence and expected outcomes continue to
apply. An ordered workflow remains one case unless it defines separately
reportable variants. For open-ended dimensions such as a deployment configuration
input or an applicable audit operation, record each additional concrete
condition with an unused vector number before execution. Use the
[Test Identification Convention](../../governance/test-identification.md) to
preserve bindings and retired numbers. Row order carries no identity.

| Test Vector | Defined condition |
| --- | --- |
| THEMIS-AUTHZ-0002.01 | Profile composition contains a cycle. |
| THEMIS-AUTHZ-0002.02 | Referenced ordinary profile is missing. |
| THEMIS-AUTHZ-0002.03 | Referenced item is missing. |
| THEMIS-AUTHZ-0002.04 | A Role contains another Role. |
| THEMIS-AUTHZ-0002.05 | An ordinary profile contains a Role. |
| THEMIS-AUTHZ-0003.01 | A later information alternative matches. |
| THEMIS-AUTHZ-0003.02 | A later function alternative matches. |
| THEMIS-AUTHZ-0003.03 | One of several concerns matches. |
| THEMIS-AUTHZ-0003.04 | One of several privileges matches. |
| THEMIS-AUTHZ-0003.05 | Neither concern nor privilege matches. |
| THEMIS-AUTHZ-0003.06 | Only the concern matches. |
| THEMIS-AUTHZ-0003.07 | Only the privilege matches. |
| THEMIS-AUTHZ-0005.01 | A/ACCESS. |
| THEMIS-AUTHZ-0005.02 | B/CHANGE. |
| THEMIS-AUTHZ-0005.03 | A/CHANGE. |
| THEMIS-AUTHZ-0005.04 | B/ACCESS. |
| THEMIS-AUTHZ-0006.01 | A reachable nested blocking item accompanies the otherwise matching additive grant. |
| THEMIS-AUTHZ-0006.02 | The authored policy has an invalid envelope. |
| THEMIS-AUTHZ-0008.01 | Every member permits. |
| THEMIS-AUTHZ-0008.02 | Group is empty. |
| THEMIS-AUTHZ-0008.03 | The first member denies. |
| THEMIS-AUTHZ-0008.04 | The last member denies. |
| THEMIS-AUTHZ-0008.05 | One member has invalid facts. |
| THEMIS-AUTHZ-0008.06 | One member has unavailable facts. |
| THEMIS-FACT-0001.01 | The referenced IU has verified empty metadata. |
| THEMIS-FACT-0001.02 | Metadata is unavailable. |
| THEMIS-FACT-0001.03 | A newer IU revision is substituted. |
| THEMIS-FACT-0001.04 | A confirmed label is omitted. |
| THEMIS-FACT-0002.01 | Concept version differs from the trusted fact. |
| THEMIS-FACT-0002.02 | Function differs from the trusted fact. |
| THEMIS-FACT-0002.03 | IU identifier differs from the trusted fact. |
| THEMIS-FACT-0002.04 | IU revision differs from the trusted fact. |
| THEMIS-FACT-0002.05 | Event instant differs from the trusted fact. |
| THEMIS-FACT-0002.06 | Location differs from the trusted fact. |
| THEMIS-FACT-0002.07 | Label version differs from the trusted fact. |
| THEMIS-FACT-0002.08 | Label data is forged. |
| THEMIS-FACT-0002.09 | Label data is duplicated. |
| THEMIS-FACT-0002.10 | Label data is missing. |
| THEMIS-FACT-0002.11 | Label data is unavailable. |
| THEMIS-FACT-0002.12 | The fact provider raises an error. |
| THEMIS-FACT-0003.01 | Old facts match the old reference. |
| THEMIS-FACT-0003.02 | Old facts are submitted for the new reference. |
| THEMIS-FACT-0003.03 | Honest new facts add an unmatched label. |
| THEMIS-FACT-0003.04 | Honest new facts supply the wrong supported label version. |
| THEMIS-FACT-0003.05 | The policy control covers the exact requirements. |
| THEMIS-HOST-0002.01 | The real registered check permits. |
| THEMIS-HOST-0002.02 | The real registered check denies. |
| THEMIS-HOST-0002.03 | The check is unregistered. |
| THEMIS-HOST-0002.04 | A mixed group fails. |
| THEMIS-HOST-0002.05 | Required facts are unsupported. |
| THEMIS-HOST-0002.06 | Required facts are invalid. |
| THEMIS-HOST-0002.07 | Local authority is lost. |
| THEMIS-PASS-0002.01 | Token issuer is wrong. |
| THEMIS-PASS-0002.02 | Token audience is wrong. |
| THEMIS-PASS-0002.03 | Token signature is wrong. |
| THEMIS-PASS-0002.04 | Identity evidence is expired. |
| THEMIS-PASS-0002.05 | Identity evidence is malformed. |
| THEMIS-PASS-0002.06 | JWKS is unavailable and required trust cannot be established. |
| THEMIS-PASS-0002.07 | Claims are supplied without verified proof. |
| THEMIS-PASS-0003.01 | A Role selection is absent. |
| THEMIS-PASS-0003.02 | A combined Role selection is presented. |
| THEMIS-PASS-0003.03 | The selected Role does not exist. |
| THEMIS-PASS-0003.04 | The selected Role exists but is unassigned. |
| THEMIS-PASS-0003.05 | Eligibility is claimed by the identity provider alone. |
| THEMIS-PASS-0003.06 | An ordinary profile is submitted as a direct assignment. |
| THEMIS-PASS-0004.01 | Normal renewal and predecessor presentation. |
| THEMIS-PASS-0004.02 | Renewal just before expiry. |
| THEMIS-PASS-0004.03 | Renewal at expiry. |
| THEMIS-PASS-0004.04 | Renewal with wrong identity. |
| THEMIS-PASS-0004.05 | Renewal with withdrawn eligibility. |
| THEMIS-PASS-0004.06 | Renewal while the provider is unavailable. |
| THEMIS-PASS-0004.07 | Renewal while the current revocation source is unavailable. |
| THEMIS-PASS-0005.01 | After a governed Role change, switch back and retry the first Passport. |
| THEMIS-PASS-0005.02 | After a governed Role change, restore eligibility and retry the first Passport. |
| THEMIS-PASS-0006.01 | Withdraw eligibility and present the retained credential after the change arrives, including the original regrant check. |
| THEMIS-PASS-0006.02 | Revoke explicitly and present the retained credential after the change arrives. |
| THEMIS-PASS-0007.01 | Two renewals race on the same predecessor. |
| THEMIS-PASS-0007.02 | Renewal and withdrawal race with renewal ordered first. |
| THEMIS-PASS-0007.03 | Renewal and withdrawal race with withdrawal ordered first. |
| THEMIS-PASS-0007.04 | A confirmed revocation is repeated. |
| THEMIS-PASS-0008.01 | Signature changes. |
| THEMIS-PASS-0008.02 | A signed snapshot number changes. |
| THEMIS-PASS-0008.03 | Passport claims are substituted. |
| THEMIS-PASS-0008.04 | Old trust anchor is retired. |
| THEMIS-PASS-0008.05 | The Passport is expired. |
| THEMIS-PASS-0008.06 | Passport currency is unavailable. |
| THEMIS-REPO-0002.01 | Policy load attempted with absent authority. |
| THEMIS-REPO-0002.02 | Policy load attempted with stale authority. |
| THEMIS-REPO-0002.03 | Policy load attempted with a valid wrong Role. |
| THEMIS-REPO-0002.04 | Snapshot read attempted with absent authority. |
| THEMIS-REPO-0002.05 | Snapshot read attempted with stale authority. |
| THEMIS-REPO-0002.06 | Snapshot read attempted with a valid wrong Role. |
| THEMIS-REPO-0003.01 | Repeat operation ID with identical content and actor. |
| THEMIS-REPO-0003.02 | Repeat operation ID with changed actor. |
| THEMIS-REPO-0003.03 | Repeat operation ID with changed content. |
| THEMIS-REPO-0006.01 | Reply and lookup are withheld after the underlying operation commits. |
| THEMIS-REPO-0006.02 | Reply and lookup are withheld with the underlying operation uncommitted. |
| THEMIS-SATL-0001.01 | Allowed native member can exchange messages. |
| THEMIS-SATL-0001.02 | Native member is unauthorised. |
| THEMIS-SATL-0001.03 | Transport trust material is incompatible. |
| THEMIS-SATL-0002.01 | Verified identity is allowed. |
| THEMIS-SATL-0002.02 | Verified identity is denied. |
| THEMIS-SATL-0002.03 | Node identity is wrong. |
| THEMIS-SATL-0002.04 | Identity is unavailable. |
| THEMIS-SATL-0002.05 | No registration takes place. |
| THEMIS-SATL-0003.01 | Current operation permission is removed. |
| THEMIS-SATL-0003.02 | Satellite eligibility is revoked. |
| THEMIS-SATL-0003.03 | Permission is withdrawn during a pending refresh. |
| THEMIS-SATL-0003.04 | Re-registration is denied. |
| THEMIS-SATL-0005.01 | Required snapshot is invalid. |
| THEMIS-SATL-0005.02 | Signed digest mismatches. |
| THEMIS-SATL-0005.03 | The signer is untrusted. |
| THEMIS-SATL-0005.04 | The node is untrusted. |
| THEMIS-SATL-0005.05 | Heartbeat or currency evidence is dated in the future. |
| THEMIS-SATL-0005.06 | Heartbeat or currency evidence is stale. |
| THEMIS-SATL-0005.07 | Currency is inconsistent. |
| THEMIS-SATL-0005.08 | Heartbeat signature is invalid. |
| THEMIS-SATL-0006.01 | Decide just before the configured boundary. |
| THEMIS-SATL-0006.02 | Decide exactly at the configured boundary. |
| THEMIS-SATL-0006.03 | Decide just after the configured boundary. |
| THEMIS-SATL-0006.04 | Attempt a stale heartbeat during the outage. |
| THEMIS-SATL-0006.05 | Attempt an invalid heartbeat during the outage. |
| THEMIS-SATL-0007.01 | Current material is checked under replacement trust. |
| THEMIS-SATL-0007.02 | Old material is checked after its key is retired. |
| THEMIS-SATL-0007.03 | An obsolete revision is signed with a current key. |
| THEMIS-SATL-0008.01 | Cold start while Central is unavailable. |
| THEMIS-SATL-0008.02 | Restart with retained state while Central is unavailable. |
| THEMIS-SATL-0008.03 | Rejoin after a partition requiring re-registration. |
| THEMIS-BOOT-0001.01 | Deployment identity is eligible and verified. |
| THEMIS-BOOT-0001.02 | Deployment identity is unverifiable. |
| THEMIS-BOOT-0001.03 | Deployment identity is wrong. |
| THEMIS-BOOT-0001.04 | Ordinary operational identity is presented. |
| THEMIS-BOOT-0001.05 | Requested scope is outside the restricted privilege. |
| THEMIS-JOURNAL-0001.01 | Reopen with a wrong key. |
| THEMIS-JOURNAL-0001.02 | Reopen a journal containing a mutated record. |
| THEMIS-JOURNAL-0001.03 | Reopen a journal containing a truncated write. |
| THEMIS-JOURNAL-0001.04 | Path permissions are unsupported. |
| THEMIS-JOURNAL-0001.05 | The append throws. |
| THEMIS-JOURNAL-0002.01 | Append fails before bounded operation completion. |
| THEMIS-JOURNAL-0002.02 | Append fails in the post-commit bootstrap-load evidence window. |
| THEMIS-RECOV-0001.01 | Local required Satellite replica is invalid. |
| THEMIS-RECOV-0001.02 | Committed repository read shows authoritative corruption. |
| THEMIS-CENT-0004.01 | A Central process is terminated before acknowledgement. |
| THEMIS-CENT-0004.02 | The PostgreSQL primary is stopped. |
| THEMIS-VOCAB-0001.01 | The synthetic Patient request has governed Harmonia permission. |
| THEMIS-VOCAB-0001.02 | The request relies on FHIR terminology alone. |
| THEMIS-VOCAB-0003.01 | Compatible helper call is compiled. |
| THEMIS-VOCAB-0003.02 | Helper call uses an incompatible type. |
| THEMIS-VOCAB-0003.03 | Generated and direct requests use valid facts. |
| THEMIS-VOCAB-0003.04 | Generated and direct requests use missing facts. |
| THEMIS-VOCAB-0003.05 | Generated and direct requests use invalid facts. |
| THEMIS-VOCAB-0003.06 | Direct request is outside supported Foundation scope. |
| THEMIS-VOCAB-0004.01 | A different eligible Role is unselected. |
| THEMIS-VOCAB-0004.02 | Only a split match exists. |
| THEMIS-VOCAB-0004.03 | The requirement label has the wrong version. |
| THEMIS-VOCAB-0004.04 | Required facts are unavailable. |
| THEMIS-VOCAB-0004.05 | The Passport is expired. |
| THEMIS-VOCAB-0004.06 | The retained Passport is revoked. |
| THEMIS-VOCAB-0004.07 | The repository revision is obsolete. |

## Historical case correspondence

The source Foundation plan used the legacy identifiers below. Each points to
the same maintained case. For historical parameterised vectors, retain the
original ordinal digits and replace the legacy case and hyphen separator
with the corresponding case and dot. For example, TF-P02-01 corresponds to
THEMIS-PASS-0002.01 for the wrong issuer condition. Preserve the identifier as
recorded in original evidence. Translate a historical ordinal only when its
condition is established by the source. Record unclear correspondence as
unresolved rather than inferring it from the current order.

| Source case | Maintained case | Scenario |
| --- | --- | --- |
| TF-A01 | [THEMIS-AUTHZ-0001](#themis-authz-0001) | Selected Role and composition |
| TF-A02 | [THEMIS-AUTHZ-0002](#themis-authz-0002) | Policy graph validation |
| TF-A03 | [THEMIS-AUTHZ-0003](#themis-authz-0003) | Complete concern/privilege |
| TF-A04 | [THEMIS-AUTHZ-0004](#themis-authz-0004) | Label coverage within one concern |
| TF-A05 | [THEMIS-AUTHZ-0005](#themis-authz-0005) | Additive Role evaluation |
| TF-A06 | [THEMIS-AUTHZ-0006](#themis-authz-0006) | Unsupported selected composition |
| TF-A07 | [THEMIS-AUTHZ-0007](#themis-authz-0007) | Authored envelope validation |
| TF-A08 | [THEMIS-AUTHZ-0008](#themis-authz-0008) | Grouped PDP |
| TF-I01 | [THEMIS-FACT-0001](#themis-fact-0001) | Request validator |
| TF-I02 | [THEMIS-FACT-0002](#themis-fact-0002) | Request fact integrity |
| TF-I03 | [THEMIS-FACT-0003](#themis-fact-0003) | Exact security Topic matching |
| TF-I04 | [THEMIS-HOST-0001](#themis-host-0001) | Host guard |
| TF-I05 | [THEMIS-HOST-0002](#themis-host-0002) | Representative JVM host boundary |
| TF-I06 | [THEMIS-FACT-0004](#themis-fact-0004) | Real IU authority and Krites |
| TF-P01 | [THEMIS-PASS-0001](#themis-pass-0001) | Keycloak → Central → Satellite |
| TF-P02 | [THEMIS-PASS-0002](#themis-pass-0002) | Identity verifier and issuance gate |
| TF-P03 | [THEMIS-PASS-0003](#themis-pass-0003) | Governed assignment and eligibility |
| TF-P04 | [THEMIS-PASS-0004](#themis-pass-0004) | Renewal, expiry and current authority |
| TF-P05 | [THEMIS-PASS-0005](#themis-pass-0005) | Selected Role transition |
| TF-P06 | [THEMIS-PASS-0006](#themis-pass-0006) | Eligibility withdrawal and explicit revocation |
| TF-P07 | [THEMIS-PASS-0007](#themis-pass-0007) | Lifecycle concurrency and repeat operations |
| TF-P08 | [THEMIS-PASS-0008](#themis-pass-0008) | Passport/snapshot verifier |
| TF-D01 | [THEMIS-REPO-0001](#themis-repo-0001) | PostgreSQL competing updates |
| TF-D02 | [THEMIS-REPO-0002](#themis-repo-0002) | Policy load and retrieval authority |
| TF-D03 | [THEMIS-REPO-0003](#themis-repo-0003) | Known-result operation-ID replay |
| TF-D04 | [THEMIS-REPO-0004](#themis-repo-0004) | Commit acknowledgement lost after durability |
| TF-D05 | [THEMIS-REPO-0005](#themis-repo-0005) | Commit interrupted before durability |
| TF-D06 | [THEMIS-REPO-0006](#themis-repo-0006) | Indeterminate commit and unavailable reconciliation |
| TF-D07 | [THEMIS-REPO-0007](#themis-repo-0007) | Single PostgreSQL member loss |
| TF-S01 | [THEMIS-SATL-0001](#themis-satl-0001) | Native transport |
| TF-S02 | [THEMIS-SATL-0002](#themis-satl-0002) | Registration with live transport |
| TF-S03 | [THEMIS-SATL-0003](#themis-satl-0003) | Continuing control-operation authority |
| TF-S04 | [THEMIS-SATL-0004](#themis-satl-0004) | Atomic replacement while deciding |
| TF-S05 | [THEMIS-SATL-0005](#themis-satl-0005) | Invalid control material and retained state |
| TF-S06 | [THEMIS-SATL-0006](#themis-satl-0006) | Bounded disconnected operation |
| TF-S07 | [THEMIS-SATL-0007](#themis-satl-0007) | Deployment-managed rotation |
| TF-S08 | [THEMIS-SATL-0008](#themis-satl-0008) | Agent restart and authorised rejoin |
| TF-S09 | [THEMIS-SATL-0009](#themis-satl-0009) | Current policy under still-valid Passport |
| TF-R01 | [THEMIS-BOOT-0001](#themis-boot-0001) | Restricted deployment identity |
| TF-R02 | [THEMIS-BOOT-0002](#themis-boot-0002) | Initial governed load |
| TF-R03 | [THEMIS-JOURNAL-0001](#themis-journal-0001) | Journal replay and write isolation |
| TF-R04 | [THEMIS-JOURNAL-0002](#themis-journal-0002) | Failed essential evidence capture |
| TF-R05 | [THEMIS-AUDIT-0001](#themis-audit-0001) | Normal audit before mutation |
| TF-R06 | [THEMIS-AUDIT-0002](#themis-audit-0002) | Normal audit after mutation |
| TF-R07 | [THEMIS-RECOV-0001](#themis-recov-0001) | Distinguish a bad replica from authoritative corruption |
| TF-R08 | [THEMIS-RECOV-0002](#themis-recov-0002) | Loss of both HA members |
| TF-R09 | [THEMIS-RECOV-0003](#themis-recov-0003) | Verified restoration and permission gate |
| TF-R10 | [THEMIS-BOOT-0003](#themis-boot-0003) | Operational versus immutable bootstrap content |
| TF-R11 | [THEMIS-BOOT-0004](#themis-boot-0004) | Interrupted bootstrap/provisioning retry |
| TF-O01 | [THEMIS-CENT-0001](#themis-cent-0001) | Central production configuration, startup and readiness |
| TF-O02 | [THEMIS-CENT-0002](#themis-cent-0002) | Two independent active Central processes |
| TF-O03 | [THEMIS-CENT-0003](#themis-cent-0003) | Graceful Central shutdown |
| TF-O04 | [THEMIS-CENT-0004](#themis-cent-0004) | Abrupt termination and one-member failover |
| TF-O05 | [THEMIS-CENT-0005](#themis-cent-0005) | Deployed recovery and re-establishment |
| TF-V01 | [THEMIS-VOCAB-0001](#themis-vocab-0001) | Patient example, code identity and source correspondence |
| TF-V02 | [THEMIS-VOCAB-0002](#themis-vocab-0002) | Scoped infrastructure vocabulary |
| TF-V03 | [THEMIS-VOCAB-0003](#themis-vocab-0003) | Dictionary regeneration and incompatible use |
| TF-V04 | [THEMIS-VOCAB-0004](#themis-vocab-0004) | Actual release content through snapshot, group and host |
| TF-G01 | [THEMIS-MODULE-0001](#themis-module-0001) | Dependency and module boundaries |
| TF-G02 | [THEMIS-DIAG-0001](#themis-diag-0001) | Correlation and safe diagnostics |
| TF-SY01 | [THEMIS-FLOW-0001](#themis-flow-0001) | Governed actual Harmonia ingress/processing/egress |
| TF-SY02 | [THEMIS-AUDIT-0003](#themis-audit-0003) | Kleio authoritative capture and journal import |
| TF-SY03 | [THEMIS-RECOV-0004](#themis-recov-0004) | Kybernetes halt, partition and recovery at 0.0.4 |
| TF-SY04 | [THEMIS-INTEROP-0001](#themis-interop-0001) | Qualified cross-language participation |

[bl10]: ../../backlog/BacklogItem-0010-Themis-Policy-Repository-Framework.v000.003.md#acceptance-criteria
[bl11]: ../../backlog/BacklogItem-0011-Themis-Policy-Vocabulary.v000.003.md#acceptance-criteria
[framework]: ../../design/evidence/1.1.29/001/after/passport-lifecycle/amended-drps/DRP-Authentication-Authorisation-Framework.Draft.000.010.md
[policy]: ../../design/evidence/1.1.29/001/after/passport-lifecycle/amended-drps/DRP-Themis-Policy-Encapsulation-and-Adjudication.Draft.000.009.md
[architecture]: ../../design/register/1.1.29/hcrl-1.1.29-001.complete.md
[software]: ../../design/review/software-0.0.0/hcrl-software-0.0.0-001.pending.md
[axioms]: ../../governance/architectural-axioms.md
[praxis]: ../../governance/software-development-praxis.md#6-solution-wide-candidate-submission-and-evidence
[guide]: ../../implementation/Harmonia-Implementation-Guide-Philosophy.md#5-testing-philosophy
