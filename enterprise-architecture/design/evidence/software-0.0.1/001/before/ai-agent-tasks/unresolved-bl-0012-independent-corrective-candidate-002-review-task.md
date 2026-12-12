Task-Issued-At: UNRESOLVED

Event source: Instruction-entry timestamp unavailable; SA treatment required

<!-- Copyright (c) 2026 Mark Hunter. SPDX-License-Identifier: GPL-3.0-or-later -->

# Assignment to Codex — BL-0012 Echo Corrective Candidate Review

## Attributable context

The following operative assignment entered this Codex interaction as a user message for Software HCRL `software-0.0.1/001`. The original message's attributable instruction-entry timestamp is unavailable in this interaction. The implementation and approval state are the pending HCRL and the candidate identified below.

## 1. Objective

Conduct an independent implementation and verification review of the latest Echo candidate under Software HCRL `software-0.0.1/001`.

The candidate is identified by:

- Patch: `UNRESOLVED-bl-0012-dr8-corrective-candidate-002.patch`
- SHA-256: `44fb474e6fe4fa4d8b2d67819d190bae7fd25d0da418012bce914f17f4b37d4f`
- BL-0012 revision: `000.006`
- Logging Test Plan: `000.006`
- Accepted Architecture: `1.1.41`

**The implementation remains unaccepted.**

This is an independent assurance activity, not an instruction to redesign or rewrite Echo.

## 2. Mandatory governing sources

Read the applicable:

- `AGENTS.md` and `.junie` guidance.
- Software Development Praxis.
- Harmonia Implementation Guide.
- Logging Architecture Draft 000.009.
- BL-0012 revision 000.006.
- Logging Test Plan revision 000.006.
- Pending Software HCRL `software-0.0.1/001`.
- Original independent Echo implementation review.
- Subsequent DR-8 decisions and corrective implementation evidence.

Inspect the actual implementation source and executable tests.

Do not rely on Junie's completion summary.

## 3. Candidate integrity

Verify:

1. The submitted patch matches its recorded SHA-256.
2. The implementation corresponds to the submitted candidate.
3. The candidate's parent and repository state are identified correctly.
4. No unrelated changes are incorporated.
5. Existing governance evidence and prior implementation candidates are preserved.

Report discrepancies without silently modifying the candidate.

## 4. Review the seven original blockers

Independently reassess:

| Blocker | Required assessment |
|---|---|
| B1 — Grafana | Configuration correctness, deployed integration and outstanding evidence |
| B2 — Retrieval scope | DR-8 Role-based authorisation and scope enforcement |
| B3 — Viewer isolation | Independent Logging startup and continued operation |
| B4 — ACK identity | Cryptographic provenance, correlation and authorisation |
| B5 — Privacy | Independent zero-PHI checks at every required boundary |
| B6 — Shutdown | Configured grace, correlated ACK and explicit unconfirmed outcomes |
| B7 — Permanent loss | Evidence-supported classification and PHI-safe reporting |

For each blocker, classify:

- Implementation corrected and sufficiently verified.
- Implementation corrected but verification incomplete.
- Implementation defect remains.
- Unresolved due to unavailable required infrastructure.

Provide source and executable-evidence references.

Do not equate passing component tests with satisfying live integration requirements.

## 5. DR-8 conformance

Verify the bounded Themis/Echo retrieval-scope contract.

Pay particular attention to:

- Root Role ownership.
- Non-empty authorised origin set.
- Single absolute historical interval.
- Start-inclusive/end-exclusive semantics.
- Policy revision and scope consistency.
- Passport expiry, revocation and policy currency.
- Same-Role scope equivalence.
- Independent Echo.Retrieval row validation.
- Authorised empty intersection versus denied access.
- No independent Echo policy repository.
- No Grafana authority to widen retrieval scope.

Inspect the implementation and its negative tests.

Identify any remaining security or architectural contradictions.

## 6. Independent verification

Reproduce the candidate's verification where practical.

Prioritise:

1. Full JDK 21 `mvn -B verify`.
2. Focused Echo tests.
3. Themis Central/Satellite integration and policy-revision tests.
4. Echo–Themis–PostgreSQL retrieval tests.
5. PostgreSQL primary/standby failover and replay tests.

Record actual commands and results.

Verify the claimed 56-module, 1,428-test result rather than relying on Junie's report.

Do not treat a constructed codec round-trip as evidence of compatibility with an actual retained predecessor.

## 7. Historical policy compatibility

Investigate the missing retained scope-less policy revision test.

Establish whether the accepted `software-0.0.0` predecessor provides an actual retained policy artifact suitable for byte-for-byte and digest comparison.

If available, verify that the revised codec preserves its exact representation and digest.

If unavailable, identify the missing evidence precisely and propose the minimum legitimate way to establish compatibility.

Do not fabricate historical policy data.

## 8. Grafana and live infrastructure

Assess the actual Grafana provisioning, dashboard, data-source configuration and Retrieval API integration.

Identify what is required to execute the complete:

**Grafana → Echo.Retrieval → Themis → PostgreSQL**

path using actual operator identity, authorised scope and independent disclosure validation.

Also assess outstanding secured JGroups and PostgreSQL HA deployment evidence.

Distinguish:

- Missing implementation.
- Incorrect configuration.
- Missing deployment infrastructure.
- Missing executable tests.
- Tests available but not executed.

Do not classify an unavailable environment as a successful integration test.

Do not grant an exception to the Grafana requirement.

## 9. Test Plan reconciliation

Reconcile the maintained **37 test cases and 119 numbered vectors** against actual executable tests and evidence.

For each applicable case/vector, identify:

- Required boundary and environment.
- Executable test.
- Actual execution.
- PASS, FAIL, UNRESOLVED, TIMEOUT or STALLED.
- Evidence reference.
- Remaining obligation.

Preserve the downstream System Test allocations:

- `LOGGING-SYSTEM-0002` — Kybernetes `software-0.0.2`.
- `LOGGING-SYSTEM-0003` — Kleio `software-0.0.3`.

Assess `LOGGING-SYSTEM-0001` against the actual available Harmonia integration environment.

## 10. Governance and provenance

Preserve the previous process deviations and their Solution Architect dispositions.

Do not infer missing timestamps or historical filename prefixes.

Retain the distinction between verified file access, declared reading completion and demonstrated conformance.

Record any new review evidence within the existing HCRL iteration.

## 11. Deliverables

Produce:

1. **Independent Corrective Candidate Review Report.**
2. **B1–B7 Closure Assessment.**
3. **DR-8 Conformance Assessment.**
4. **Updated Test Reconciliation Matrix.**
5. **AC-1 through AC-11 Assessment.**
6. **Minimum Remaining Acceptance Work**, distinguishing implementation corrections from integration infrastructure and verification.

Provide a clear recommendation:

- Ready for software acceptance review;
- Ready with explicit qualifications; or
- Not ready, with specific remaining blockers.

## 12. Restrictions

Do not:

- Modify Echo or Themis implementation code.
- Alter acceptance criteria.
- Change accepted architectural decisions.
- Complete or register the Software HCRL.
- Declare software acceptance.
- Stage, commit, merge, tag or push.
- Issue implementation instructions to Junie without Solution Architect authorisation.

**The objective is to determine exactly what remains between this candidate and defensible software acceptance.**
