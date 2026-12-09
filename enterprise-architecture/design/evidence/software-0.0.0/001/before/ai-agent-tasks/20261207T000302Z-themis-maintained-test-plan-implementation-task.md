Task-Issued-At: 2026-12-07T00:03:02.118Z

Event source: Junie session `session-261206-103646-o36v`, `UserPromptEvent` `prompt-261207-110302-1q7s`.

<!-- Copyright (c) 2026 Mark Hunter. SPDX-License-Identifier: GPL-3.0-or-later -->

# Themis maintained Test Plan implementation

- Target · [software-0.0.0/001 pending HCRL](../../../../../review/software-0.0.0/hcrl-software-0.0.0-001.pending.md)
- Work specifications · [BL-0010/000.003](../../../../../../backlog/BacklogItem-0010-Themis-Policy-Repository-Framework.v000.003.md) and [BL-0011/000.003](../../../../../../backlog/BacklogItem-0011-Themis-Policy-Vocabulary.v000.003.md)
- Declared Architecture baseline · [1.1.30](../../../../../register/1.1.30/hcrl-1.1.30-001.complete.md)
- Normative verification specification · [Themis Test Plan 000.001](../../../../../../testing/plans/themis-test-plan.md)
- Candidate-specific coverage input · [Themis Foundation Test Plan coverage v000.001](../test-planning/themis-foundation-test-plan-coverage.v000.001.md)
- Current accepted Architecture successor at execution · [1.1.31/001](../../../../../register/1.1.31/hcrl-1.1.31-001.complete.md), governance-only; the test plan and Themis design candidate remain unchanged.
- Source starting point · Git `HEAD` `f2e5173308fe14cb9859118e208df5d180ab0667`, branch `feature/BL-0010-Themis-Policy-Repository-Framework`; pre-existing unrelated working-tree modifications are preserved and excluded from this task's file inventory.

## Operative instruction (verbatim)

````text
```
**Task: Implement and execute the maintained Themis Test Plan**

**Architecture baseline:** `1.1.30`  
**Software increment:** `software-0.0.0/001`  
**Requirements:** BL-0010/000.003 and BL-0011/000.003

The Solution Architect authorises implementation and verification of the applicable test cases defined in:

**`enterprise-architecture/testing/plans/themis-test-plan.md`**

This is the authoritative, maintained Test Plan. Its test identifiers, scenarios, expected outcomes and failure criteria govern implementation and verification.

The following is supporting, candidate-specific evidence only:

`enterprise-architecture/design/evidence/software-0.0.0/001/after/test-planning/themis-foundation-test-plan-coverage.v000.001.md`

Use that coverage assessment to understand previously identified tests, coverage gaps and implementation prerequisites. It does not establish or override test requirements.

### 1. Governing authority

Before planning or implementing, read and apply the complete:

- `enterprise-architecture/implementation/Harmonia-Implementation-Guide-Philosophy.md`
- `enterprise-architecture/governance/software-development-praxis.md`
- `enterprise-architecture/governance/test-identification.md`
- `enterprise-architecture/testing/plans/system-test-plan.md`
- `enterprise-architecture/testing/plans/themis-test-plan.md`
- Applicable accepted architectural specifications and backlog items under `enterprise-architecture/backlog/`

Demonstrate the correspondence between these authorities and your implementation plan.

Do not claim compliance with governing material that has not been examined.

### 2. Implementation

Implement and execute all Themis Foundation test cases that are currently executable.

Where testing identifies missing or defective Foundation functionality, correct it within the accepted architectural contracts.

You retain engineering discretion over internal implementation, test fixtures, class organisation, algorithms and concurrency mechanisms.

Do not change normative test scenarios or expected outcomes to accommodate the current implementation.

Do not substitute mocks or predetermined grants where a case explicitly requires real authority, persistence, identity verification or transport.

### 3. Foundation prerequisites

Address the implementation prerequisites identified by the maintained Test Plan and its associated coverage assessment:

- **P1:** Operational Themis Central assembly and representative Satellite host.
- **P2:** Continuing Satellite authorisation and verified recovery.
- **P3:** Governed infrastructure vocabulary.

Implement these where the accepted architecture and backlog establish the required behaviour.

Where implementation depends on unresolved architectural authority, identify the exact decision required and suspend only the affected work.

Do not silently defer Foundation requirements.

### 4. Architectural questions

Preserve the outstanding architectural questions identified in the coverage assessment, including Q1–Q5.

Do not resolve architectural ambiguities through unilateral implementation decisions.

Continue executing unaffected test cases while presenting matters requiring Solution Architect disposition.

### 5. Test implementation and execution

Every implemented test must correspond to a stable test-case identifier defined in:

`enterprise-architecture/testing/plans/themis-test-plan.md`

Use the governed vector identifiers for independently assessed test conditions.

Preserve the distinction between:

- **Unit Tests:** File/Class.
- **Integration Tests:** Module/Component.
- **System Tests:** Complete Harmonia solution.
- **UI Tests:** Separately governed, where applicable.

Exercise the required infrastructure boundaries, including real PostgreSQL HA, Keycloak and JGroups.

Independently deployed Central processes must be verified where required by the Test Plan.

Do not classify component integration as complete Harmonia System Testing.

### 6. Test reporting

Produce a candidate-specific Test Report under the applicable `software-0.0.0/001` evidence structure.

For each applicable test case and vector, record:

| Field | Required information |
|---|---|
| Test ID | Stable `THEMIS-*` case/vector identifier |
| Requirement | Applicable backlog criterion or architectural invariant |
| Executable test | Exact Java class and method |
| Expected result | As specified by the maintained Test Plan |
| Actual result | Observed behaviour |
| Outcome | PASS, FAIL, TIMEOUT, STALLED, BLOCKED, DEFERRED or UNRESOLVED |
| Evidence | Execution results and relevant authoritative-state observations |
| Qualification | Environment limitations, dependencies or unresolved requirements |

Use the applicable governance-defined outcome vocabulary where it differs.

Report actual results. A failed test is legitimate evidence of an implementation deficiency.

Do not alter a test's expected outcome merely to obtain a PASS.

Maven test totals are supporting execution evidence, not substitutes for scenario-level results.

### 7. Governance and scope

Maintain the required Task, Report and HCRL provenance under the existing `software-0.0.0/001` boundary.

Do not modify:

- The accepted Architecture baseline.
- The maintained Test Plan or its normative expected outcomes.
- Accepted backlog requirements.
- Unrelated software components.
- The accepted software delivery roadmap.

Do not implement downstream Kleio, Kybernetes, Krites or consumer functionality merely to satisfy deferred System Tests.

Do not introduce new architectural boundaries without Solution Architect approval.

Do not independently accept or close `software-0.0.0/001`.

**No commit, push, merge or branch change is authorised.**

### 8. Completion criteria

Return a scenario-by-scenario Test Report demonstrating:

1. Which requirements have been verified.
2. Which tests failed and what implementation corrections were made.
3. Which Foundation obligations remain incomplete.
4. Which System Tests are legitimately deferred to downstream increments.
5. Which architectural questions require Solution Architect disposition.
6. Whether the available executable evidence supports consideration of Themis Foundation acceptance.

**The objective is to demonstrate compliance with Harmonia's accepted engineering contracts through independently specified, executable tests—not simply to produce a passing Maven build.**
```
````

## Follow-up instruction (verbatim)

Follow-up issuance time · UNRESOLVED. The exact attributable event timestamp for this instruction is not available in the inspected session event record; no time is inferred.

````text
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
````

## User-authorised execution plan (verbatim as presented for execution)

The user explicitly made the preceding plan the source of truth and directed its stepwise execution. Its approved content is preserved here so this Task does not substitute an agent summary for the plan.

````markdown
## Goal
Implement and execute every currently executable THEMIS-* case/vector of Themis Test Plan 000.001 against the exact candidate. Implement prerequisites P1/P2/P3 and the SA dispositions given 2026-12-07. Correct the Foundation defects found by the tests. Produce a scenario-by-scenario Test Report plus Task/Report/HCRL provenance under software-0.0.0/001. No commit.

## Authority correspondence (all read in full)
- Implementation Guide §2–5 (defensive/unhappy paths, tests readable by newcomers), §7 (concept packages, ≤500-line files, mandatory docs), §11 → class decomposition below, Javadoc on all new types/members, test names carry the IDs.
- Praxis §5 (escalate architecture → done via SA questions), §6 (solution-wide regression, PASS/FAIL/TIMEOUT/STALLED/UNRESOLVED, conformance mapping) → full reactor plus live runs and Report mapping.
- Test-identification → one JUnit method per case/vector, `@DisplayName("THEMIS-X-NNNN.VV …")`; no plan edits.
- System Test Plan levels: Unit / Integration (independent Central processes are Integration); FLOW-0001, FACT-0004, AUDIT-0003, RECOV-0004, INTEROP-0001 are System → DEFERRED.
- BL-0010 AC-1..9 and BL-0011 AC-1..5 via the coverage index; Framework §6.1/§9; Kybernetes DRP §3 status vocabulary.
- SA dispositions (to be recorded in the HCRL):
  - Central management, Passport and status operations go over the existing authenticated/encrypted JGroups transport, with transport-independent service contracts. HTTPS is not required.
  - Readiness uses the same management interface and Kybernetes status vocabulary.
  - Q1: an explicit selected-Role change operation.
  - P3: infrastructure vocabulary is authored as candidate content.

## Touch points (production)
- themis-api vocabulary JSON (BL-0011 candidate):
  - Topics: Themis.Concept PolicyRepository, RoleEligibility, SatelliteRegistration, AuthorityCurrency, RepositorySnapshot, CentralStatus.
  - Items/profiles/Roles: role.themis-administrator, role.themis-satellite-agent, role.themis-operator.
  - An `infrastructureOperations` inventory mapping each operation → context, concept, function and source. External mappings stay UNRESOLVED.
  - Update the generator/loader strictness and the checked-in dictionary as needed.
- themis-core:
  - `vocabulary` InfrastructureOperationCatalogue: builds registered contexts and requests from governed content, so there are no test-owned names.
  - `management` package: sealed CentralManagementMessage, codec, status datatypes/valuesets (StatusReport STARTING/STOPPING/FAILED/OPERATIONAL/INDETERMINATE, localHold, readiness facts).
  - `signature` DeploymentIdentityAssertion signer/verifier: Ed25519 over protected deployment material, independent of PostgreSQL, Keycloak and Kleio.
- themis-central:
  - `operation` CentralOperationalGate (readiness, permission and lifecycle; consulted by every normal operation, so Central offers no authority before verified readiness).
  - `repository` VocabularyRepositoryOperationRequests (production factory).
  - `distribution` PolicyBasedSatelliteControlAuthorizer, replacing the boolean registration authoriser with per-operation REGISTER/HEARTBEAT/POLL/RETRIEVE checks against Role eligibility, adjudication and the deployment node binding.
  - JGroupsCentralNode: re-authorises on every poll/retrieve and before each unicast heartbeat; withdrawal → Failure plus deregistration. Management dispatch goes to a new `management` CentralManagementEndpoint, so the file stays under 500 lines.
  - PassportService.changeSelectedRole (ledger replace with a different Role, audit plus uncertainty).
  - `launch` ThemisCentralApplication main, CentralConfiguration (properties plus protected file mounts, per-input validation, redacted diagnostics) and CentralAssembly. The PGSimpleDataSource comes from the existing driver.
  - ServiceLoader ports for audit, permission and control. The production default is fail-closed (unconfirmed audit, withheld permission, recorded control signal).
- themis-satellite:
  - SatelliteAuthorityState: a reverification-required flag, so that after any block only a newly verified full snapshot plus a fresh heartbeat restore OPERATIONAL.
  - SatelliteAgent: polls with a null revision while reverification is required, and re-registers when withdrawn or unregistered.

## Tests (new, per case)
- core:
  - PolicyAdjudicationPlanTest: AUTHZ-0001..0008.
  - TrustedFactsPlanTest: FACT-0001..0003.
  - SignedAuthorityPlanTest: PASS-0008.
  - VocabularyPlanTest: VOCAB-0001, VOCAB-0003, inventory for VOCAB-0002.
  - ModuleBoundaryPlanTest: MODULE-0001 (effective POM/dependency graph and imports).
- api: HostGuardPlanTest (HOST-0001).
- satellite:
  - SatelliteAuthorityPlanTest: SATL-0004/0005/0006, RECOV-0001.01.
  - Test-scope RepresentativeGovernedHost: HOST-0002.
- central unit: JournalPlanTest (JOURNAL-0001/0002), BootstrapPlanTest (BOOT-0001, BOOT-0003, RECOV-0003 gate matrix), DiagnosticsPlanTest (DIAG-0001 marker scan).
- central live (Failsafe, Testcontainers):
  - RepositoryHaPlanLiveIT: REPO-0001..0007, BOOT-0002/0004, AUDIT-0001/0002, RECOV-0001.02, using a real primary plus synchronous standby and DataSource fault proxies for lost ack, pre-commit and lookup unavailability.
  - IdentityPassportPlanLiveIT: Keycloak plus PostgreSQL; PASS-0001..0007.
  - DistributionPlanLiveIT: JGroups; SATL-0001/0002/0003/0007/0008/0009, VOCAB-0002/0004.
  - CentralProcessPlanLiveIT: two `java` processes from the production main, PostgreSQL HA, test-supplied file-controlled ports via ServiceLoader; CENT-0001..0005, RECOV-0002.
- Existing tests are kept as regression. Full `mvn test`, then `mvn verify` for central, bounded.

## Report and governance
- Task record: verbatim prompt plus SA answers, with event timestamps.
- Test Report under after/test-reports/: a row per case/vector using the requested fields.
- Implementation Report; HCRL DR-11 (dispositions plus candidate vocabulary for review), DR-12 (test execution results/qualifications).

## Corner cases & risks
- Management traffic is unicast to named Central addresses, so Satellites never decode it.
- Status authorisation: Passport under operational policy when OPERATIONAL; deployment identity under the immutable bootstrap policy otherwise (works with PostgreSQL lost).
- Infrastructure IU-less facts are Central-registered contexts, recorded as a qualification of the DR-6 IU-less facts obligation.
- Scale risk: if time or tooling prevents some cases, they are reported BLOCKED/UNRESOLVED with reasons, never PASS.
- Q4/Q5: no SLA invented; measured times are recorded. Kybernetes clearance stays deferred (RECOV-0004).
````

The plan's Solution Architect disposition summaries are treated as bounded execution authority because the user explicitly made the plan the source of truth; the original follow-up event timestamp and any fuller disposition wording are not available in the event record and remain a provenance qualification for review.

## Solution Architect scope clarification (verbatim)

Disposition-Issued-At: 2026-12-07T03:48:20.227Z

Event source: current-session `UserAsyncResponseEvent`, `timestampMs` `1796615300227`.

The Solution Architect clarified the restriction recorded in accepted Architecture `1.1.31/001`. The response applies that restriction to the Architecture Completion Plan reconciliation activity only and expressly authorizes this separately assigned Themis Foundation implementation to resume.

````text
**Solution Architect disposition — Scope of Architecture 1.1.31/001 restriction**

The restriction recorded under Architecture `1.1.31/001` applies to the Architecture Completion Plan reconciliation activity.

Its purpose was to prevent that activity from modifying files belonging to Junie's independently authorised, ongoing Themis Foundation implementation.

It does **not** prohibit Junie from modifying those files under the separately authorised `software-0.0.0/001` implementation assignment.

These instructions are complementary, not contradictory. No architectural disposition is superseded.

**Junie is expressly authorised to resume the existing Themis Foundation implementation and testing assignment**, including its current uncommitted changes, under the accepted Architecture and maintained Test Plan.

Preserve unrelated Architecture work, including the identified untracked `1.1.38` material.

Complete the outstanding test execution, scenario-level Test Report and applicable software HCRL provenance.

No commit, push, merge, branch change or software acceptance is authorised.

Do not reopen this scope question unless new evidence establishes a genuine conflicting authority.
````

The clarification authorizes continuation within the original Task; it supplies no new software release, architecture change, branch transition or acceptance decision.

## Provenance correction

The initial draft stated `2026-12-07T03:48:20.227Z` without preserving its source. That unsupported assertion was withdrawn as unresolved during review. The current-session event record has now established the exact `UserAsyncResponseEvent` at timestamp `1796615300227`, corresponding to the value recorded above. The intermediate unresolved correction is preserved in this amendment history; the timestamp is no longer unresolved.

## Solution Architect disposition on HCRL 1.1.40/001 (verbatim)

Disposition-Issued-At: 2026-12-07T20:35:46.729Z

Event source: current-session `UserAsyncResponseEvent`, `timestampMs` `1796675746729`.

````text
Solution Architect disposition — Themis implementation continuation

The Solution Architect explicitly authorises continuation of the existing software-0.0.0/001 Themis Foundation implementation and testing assignment, notwithstanding the restriction recorded in accepted Architecture 1.1.40/001 DR-3.

The restriction is preserved for all other activities: no unrelated Architecture task is authorised to modify Junie's Themis implementation.

This disposition is limited to the existing Themis assignment and its authorised scope.

Junie may resume work on the preserved uncommitted candidate, complete the maintained Test Plan verification, and produce the required Test Report and software provenance.

Do not modify unrelated Architecture work, including the existing 1.1.38 and 1.1.40 artefacts.

No commit, push, merge, branch change, release allocation or software acceptance is authorised.

This expressly resolves the 1.1.40/001 DR-3 continuation question for the current Themis assignment.
````

## Additional open-ended configuration vectors (assigned before execution)

The maintained `THEMIS-CENT-0001` procedure has an open-ended required-input dimension and requires a distinct vector number for each concrete configuration condition before execution. For the next formal test run, assign `THEMIS-CENT-0001.01` to a group-readable protected secret and `THEMIS-CENT-0001.02` to a missing `central.nodeId`. The earlier combined test invocation is exploratory evidence and is not retroactively represented as two independently executed vectors. This assignment changes no normative scenario or expected outcome.

Before executing additional configuration variants, assign the remaining unused vectors as follows: `.03` missing `central.clusterName`; `.04` missing `database.jdbcUrl`; `.05` missing `database.username`; `.06` missing `transport.bindAddress`; `.07` missing `transport.bindPort`; `.08` missing `transport.initialHosts`; `.09` missing `transport.allowedMemberHosts`; `.10` missing `transport.keyStore`; `.11` missing `transport.keyStoreType`; `.12` missing `transport.passwordFile`; `.13` missing `transport.keyAlias`; `.14` missing `signing.keyStore`; `.15` missing `signing.keyStoreType`; `.16` missing `signing.passwordFile`; `.17` missing `signing.keyAlias`; `.18` missing `identity.issuer`; `.19` missing `identity.audience`; `.20` missing `identity.jwksUri`; `.21` missing `deploymentIdentity.keyId`; `.22` missing `deploymentIdentity.publicKeyFile`; `.23` missing `journal.file`; `.24` missing `journal.hmacKeyFile`; `.25` missing `bootstrap.policyFile`; `.26` missing `bootstrap.roleId`; `.27` missing `bootstrap.identityIds`; `.28` missing `satellite.identityBindings`; `.29` missing `central.heartbeatIntervalMillis`; `.30` missing `passport.maximumLifetimeSeconds`; `.31` omits `bootstrap.initialRepositoryFile` while Bootstrap identity evidence is configured; `.32` omits `bootstrap.identityEvidenceFile` while the initial repository is configured; `.33` omits `database.passwordFile`; `.34` attempts an empty-store Bootstrap with no initial Role assignments. The previous already-run tests are not retroactively attributed to these new vectors.

## Additional open-ended audit vectors (assigned before final execution)

The maintained `THEMIS-AUDIT-0001/0002` procedures require concrete operation variants to receive stable vector IDs before execution. Assign `THEMIS-AUDIT-0001.01` to mandatory capture refusal before a PostgreSQL repository-load mutation and `THEMIS-AUDIT-0002.01` to post-mutation capture failure after Passport issuance, with ledger revocation and no repository-head change. These bindings cover only the two stated operations; they do not represent all audit-dependent operation variants or actual Kleio integration.