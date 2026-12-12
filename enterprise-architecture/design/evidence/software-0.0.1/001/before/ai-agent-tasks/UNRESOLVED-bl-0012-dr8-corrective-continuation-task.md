# BL-0012 DR-8 Corrective Continuation — Task Detail

## Task-Issued-At

- **Timestamp:** UNRESOLVED. The operative instruction was supplied with local date/time `2026-12-10 20:05`, but no time-zone offset or attributable system timestamp for its entry into this interaction is available. The available later clock reading is not a substitute for that event.
- **Filename prefix:** UNRESOLVED for the same reason; no UTC prefix has been inferred.
- **Authority:** Solution Architect instruction in the current interaction, BL-0012 DR-8 Corrective Continuation. The exact instruction is retained below.
- **Target:** Software HCRL `software-0.0.1/001`, DR-8; pending and unaccepted.

## Operative instruction

The following is the complete assignment issued by the Solution Architect in this interaction:

```text
# Assignment — BL-0012 DR-8 Corrective Continuation

## 1. Authority

The Solution Architect has reviewed your controlled DR-8 entry-verification report.

Continuation is authorised within the existing BL-0012 and DR-8 scope.

The preserved implementation candidate remains unaccepted.

Software HCRL software-0.0.1/001 remains pending.

You have already completed the controlled entry-verification assignment. Do not restart the reading process or request another entry-condition disposition unless materially new circumstances arise.

Use the actual governing documents inspected during that assignment.

## 2. Correct the identified nonconformances

Address the findings in your verification report.

### C1 — Bootstrap Role validation

Ensure the governed policy validator rejects an Echo retrieval scope assigned to the restricted Bootstrap Role where such a scope is prohibited.

Preserve the existing Bootstrap Role lifecycle and authority boundaries.

Add appropriate positive and negative tests.

### C2 — Stale documentation

Correct documentation that still describes the obsolete OPERATOR_SCOPE_UNRESOLVED behaviour.

Ensure documentation reflects the implemented Role-scoped retrieval mechanism.

### C3 — Implementation documentation

Bring the new public contracts and relevant implementation responsibilities into compliance with the Harmonia Implementation Guide.

Prioritise explaining architectural purpose, invariants, failure semantics and security boundaries.

Avoid documentation that merely restates method names.

### C4 — Query breadth classification

Correct the classification of an otherwise authorised query whose effective historical range exceeds the configured maximum.

Preserve the distinction between:

- Invalid query syntax.
- Authorised empty intersection.
- Query exceeding the supported breadth.
- Missing or invalid authorisation.

Retain fail-closed behaviour.

### C5 — Exception classification

Review broad exception handling at the Retrieval API boundary.

Ensure internal invariant failures are not incorrectly represented as client input errors.

Preserve PHI-safe error reporting.

### C6 — Grafana integration

Correct the identified Grafana/API timestamp compatibility issue.

Verify that the dashboard can express the supported origin/time query forms, including the required no-origin-filter scenario.

Use supported Grafana functionality and preserve API-mediated Themis enforcement.

Grafana must not receive direct access to authoritative Logging tables.

### C7 — Themis dependency observation

Review the existing Echo.Central → Themis.Central dependency and the additional DR-8 imports.

Do not restructure functioning module dependencies merely for stylistic reasons.

If a genuine architectural boundary violation exists, report it for disposition before changing the affected design.

Otherwise document the justification and preserve the implementation.

## 3. Required DR-8 verification

Use Logging Test Plan revision 000.006.

Execute and report the applicable tests, including:

- Bootstrap Role retrieval-scope rejection.
- Scope-less policy revision compatibility against an actual retained predecessor.
- Signed Central/Satellite authority distribution.
- Role scope changes across policy revisions.
- Preservation of superseded revisions.
- Passport expiry, revocation and policy-currency failures.
- Invalid, missing and unverifiable retrieval scope.
- Origin and historical interval intersection boundaries.
- Independent validation of returned records.
- Themis-authorised empty results.
- Operator retrieval through the live API.

Execute a full JDK 21 mvn -B verify.

Record the exact environment, results and failures.

Do not claim that an earlier full-reactor pass verifies the revised candidate.

### Live integration obligations

Continue working toward the required Grafana, Keycloak/OIDC, Themis, secured JGroups and PostgreSQL HA integration evidence.

Where the required infrastructure is unavailable:

- Identify the exact missing dependency.
- Record the affected case/vector as UNRESOLVED.
- Preserve the implementation and required acceptance obligation.
- Do not substitute a fixture result for a live Integration PASS.

The unavailable Grafana path remains an acceptance blocker, not an authorised scope reduction.

## 4. Verification evidence and reporting

Prepare a distinct revised DR-8 candidate with:

1. Exact implementation patch and candidate identity.
2. Corrective Implementation Report covering C1–C7.
3. Executable-test and evidence references.
4. Updated reconciliation under Test Plan 000.006.
5. AC-1 through AC-11 assessment.
6. Outstanding verification and integration obligations.

Preserve prior candidate reports and execution history.

Do not silently replace earlier failures, timeouts or unresolved outcomes.

Codex is responsible for recording the completed read-only verification session's Task and Report provenance. Do not duplicate or alter those historical records.

Record the new corrective implementation and verification activity according to the applicable governance requirements.

## 5. Stop conditions and restrictions

If an explicit contradiction with accepted Architecture 1.1.41 or the authorised DR-8 contract is identified, stop only the affected work and refer it for Solution Architect disposition.

Engineering decisions within the accepted contracts remain yours.

Do not reopen settled design decisions or request approval for ordinary implementation choices.

No software acceptance, HCRL completion, Git staging, commit, merge, tag or push is authorised.

Return the corrected candidate and evidence for independent review.
```

## User's plan execution instruction

The user directed this session to execute the previously approved plan step by step, with its touch points and tests as the source of truth; reuse its facts, inspect code only for concrete gaps, and do not re-map the repository or create another plan. The user also stated no Git staging, commit, merge, tag or push, and allowed skipping routine progress updates.

## Execution boundary

- Preserve the existing branch, HEAD, prior candidate reports and all historical execution outcomes.
- Do not modify the pending HCRL or other governance records; new Task/Report and candidate evidence are limited to this authorised activity.
- Do not perform software acceptance or Git publication actions.
- Report actual test commands and distinguish PASS, FAIL, TIMEOUT, STALLED and UNRESOLVED.

## Provenance correspondence

This Task authorises one corrective implementation and verification activity. Its corresponding Report and resulting candidate evidence will be retained in the same HCRL iteration. The exact source/result correspondence and resulting Git state will be recorded in that Report.