Task-Issued-At: 2026-12-06T22:46:03.349Z

Event source: Codex session `01a24d7e-6b17-7b02-ba67-f4b71121f499`, system-stamped `response_item` user message entering the interaction, rollout line 246.

<!-- Copyright (c) 2026 Mark Hunter. SPDX-License-Identifier: GPL-3.0-or-later -->

# Themis Foundation Test Plan preparation

- Target · [software-0.0.0/001 pending HCRL](../../../../../review/software-0.0.0/hcrl-software-0.0.0-001.pending.md#dr-10)
- Accepted work specifications · [BL-0010/000.003](../../../../../../backlog/BacklogItem-0010-Themis-Policy-Repository-Framework.v000.003.md) and [BL-0011/000.003](../../../../../../backlog/BacklogItem-0011-Themis-Policy-Vocabulary.v000.003.md)
- Architecture · [1.1.29](../../../../../register/1.1.29/hcrl-1.1.29-001.complete.md)
- Source baseline · `bef761bd1a3dcb2e34ecadba6a6069c4b3fb770a`
- Supporting input · [Independent advisory assessment](../test-planning/20261206T224005Z-independent-themis-test-coverage-assessment.md)
- Planned output · [Test Plan 000.001](../../after/test-planning/themis-foundation-test-plan.v000.001.md.gz)

## Operative instruction (verbatim)

````text
I'm about to give you an instruction to create a test-plan. 

ChatGPT has assisted in creating this task. However, i want to stress that an important aspect is test-coverage and unhappy path support. Be a bit creative in this.

```
# Task: Create the Themis Foundation Test Plan

## 1. Authority

The Solution Architect directs Codex to create a formal, executable-oriented **Test Plan** for the Themis Foundation implementation.

**Target:** `software-0.0.0/001`  
**Architecture:** `1.1.29`  
**Requirements:**
- BL-0010 — Themis Policy Repository Framework, revision `000.003`.
- BL-0011 — Themis Policy Vocabulary, revision `000.003`.

**Implementation baseline:**

`bef761bd1a3dcb2e34ecadba6a6069c4b3fb770a`

Use the completed independent test coverage assessment as input, but independently verify its findings against the accepted specifications and committed source.

## 2. Objective

Produce a Test Plan that Junie can subsequently execute to demonstrate compliance with the accepted Themis Foundation requirements.

The Test Plan must be **requirements-driven, not implementation-driven**.

Existing tests may satisfy individual scenarios, but their existence does not determine what testing is required.

The Test Plan must establish:

1. What behaviour must be demonstrated.
2. Under which conditions it must be demonstrated.
3. What constitutes success.
4. What evidence must be retained.
5. Which tests already satisfy the requirement.
6. Which tests must be created or extended.
7. Which requirements cannot yet be tested and why.

## 3. Test classification

Apply the Solution Architect's testing model:

| Level | Scope |
|---|---|
| Unit | File/Class |
| Integration | Module/Component |
| UI | Separately governed; include only if applicable |
| System | Complete Harmonia solution, including ingress/egress and operational dependencies |

Test classification must reflect the actual execution boundary.

Real PostgreSQL, Keycloak and JGroups integration tests are not automatically System Tests.

Tests involving independently deployed Themis Central instances may establish component-level operational integration without establishing complete Harmonia System Test coverage.

Use Paradeigma for appropriate solution-level tests where the framework is sufficiently implemented.

Do not demand premature implementation of downstream Harmonia components.

## 4. Test design

For each accepted acceptance criterion and relevant architectural invariant, define discrete test scenarios.

Every scenario must have:

| Field | Required content |
|---|---|
| Test ID | Stable, unique identifier |
| Requirement | Exact acceptance criterion or architectural invariant |
| Test level | Unit, Integration, System or UI |
| Subject | Component or capability being verified |
| Purpose | Why the test is necessary |
| Preconditions | Required state, dependencies and configuration |
| Procedure | Observable actions necessary to exercise the behaviour |
| Expected result | Specific, independently assessable outcome |
| Failure criteria | Conditions that cause the test to fail |
| Evidence | Assertions, logs, state observations or other required artefacts |
| Existing coverage | Existing test method, partial coverage or none |
| Execution readiness | Executable now or legitimately deferred |

Expected results must derive from the accepted requirements.

Do not use the current implementation's behaviour as the basis for deciding what constitutes success.

## 5. Required coverage

Cover all relevant positive, negative, boundary, concurrency, failure and recovery scenarios.

Pay particular attention to:

### 5.1 Authorisation correctness

- Selected-Role isolation.
- Complete-item evaluation.
- No cross-item assembly of partial privileges.
- Nested profile composition.
- Grouped authorisation decisions.
- Trusted IU facts and exact revision binding.
- Unsupported policy constructs failing closed.
- Actual host-side enforcement.

### 5.2 Identity and Passport lifecycle

- External identity verification.
- Role eligibility.
- Passport issuance, renewal, revocation and expiry.
- Role changes and predecessor authority.
- Eligibility withdrawal.
- Signing-key rotation.
- Stale and unavailable authority.

### 5.3 Central persistence

- Competing revisions.
- Operation-ID idempotency.
- Lost commit acknowledgements.
- Reconciliation of uncertain outcomes.
- Publication only of established authoritative state.
- PostgreSQL primary/standby failure and recovery.
- Failure of both database instances.

### 5.4 Central/Satellite operation

- Authorised registration.
- Rejection of unauthorised registration.
- Continuing operation-level authorisation.
- Signed repository distribution.
- Heartbeat validation.
- Revision currency.
- Disconnection bounds.
- Recovery after invalid authority.
- Re-registration and restart.
- Independently deployed active/active Central operation.

### 5.5 Audit, bootstrap and recovery

- Mandatory audit capture before and after governed operations.
- Audit failure and uncertain completion.
- Restricted bootstrap privileges.
- Bootstrap credentials rejected during normal operation.
- Recovery gating.
- Protected occurrence-journal integrity.
- Correct hold/halt signalling.
- Re-establishment of verified authority before normal processing resumes.

### 5.6 Governed vocabulary

- Required Patient example.
- Required infrastructure service definitions.
- Generated dictionary correspondence.
- Generated versus direct request equivalence.
- Compile-time type safety.
- Negative authorisation cases.
- Controlled policy changes affecting existing Passports.

Distinguish capabilities required within the Foundation increment from interfaces whose real downstream implementations are legitimately deferred.

## 6. Operational completeness

The plan must explicitly establish how Themis Central will be verified as an independently deployable service.

Include scenarios for:

- Production configuration.
- Service startup.
- Dependency readiness.
- Operational state.
- Graceful shutdown.
- Unexpected termination.
- Restart and recovery.
- Multiple independently running Central processes.

**Do not substitute test-only construction of `JGroupsCentralNode` for evidence of an operational Central service.**

Where the current candidate lacks the capability required to execute a scenario, identify it as an **implementation prerequisite**, not a reason to remove the scenario.

Likewise, distinguish genuine architectural requirements from implementation decisions still requiring Solution Architect adjudication.

## 7. Coverage reconciliation

Include a mapping between the new Test Plan and the tests already examined in Codex's independent coverage assessment.

Classify each scenario as:

- **Covered:** Existing executable assertions adequately demonstrate the expected outcome.
- **Partially covered:** Existing tests establish only part of the outcome.
- **Not covered:** No adequate test identified.
- **Blocked:** Required Foundation implementation or infrastructure is missing.
- **Deferred:** Explicitly allocated to a later software increment.

Do not classify an implementation deficiency as a legitimate deferral without identifying its governing authority.

## 8. Deliverables and governance

Create a formal Test Plan under the existing `software-0.0.0/001` evidence structure, using repository conventions.

Because this work is substantive activity associated with the pending HCRL:

- Create the required Task and Report records.
- Preserve the independent assessment as supporting input where appropriate.
- Identify the Test Plan's exact version and source baseline.
- Maintain provenance and traceability.
- Do not modify the accepted BL-0010 or BL-0011 specifications.
- Do not modify implementation code or tests.
- Do not alter Architecture `1.1.29`.

**No HCRL acceptance or closure is authorised.**

Do not commit, push or merge without explicit Solution Architect authorisation.

## 9. Important constraint

This assignment authorises **test planning only**.

Codex must not implement tests, correct production code, or undertake architectural redesign.

If an accepted requirement is ambiguous, record the ambiguity and identify the Solution Architect decision required.

Do not silently resolve it by adopting the current implementation's behaviour.

## 10. Completion criteria

The task is complete when:

1. Every accepted BL-0010 and BL-0011 requirement is traceable to one or more defined scenarios.
2. Every scenario has a measurable expected outcome.
3. Existing coverage is accurately identified.
4. Missing tests and implementation prerequisites are distinguishable.
5. Legitimately deferred System Tests are explicitly identified.
6. The plan is sufficiently precise for Junie to execute without independently redefining requirements.
7. Required provenance records are complete.

Report the resulting Test Plan location, outstanding architectural questions and any limitations.

**Do not begin implementation.**
```
````
