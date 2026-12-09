# Report — Themis maintained Test Plan implementation and execution

- Report-Produced-At: 2026-12-09T00:04:24Z
- Task: [`20261207T000302Z-themis-maintained-test-plan-implementation-task.md`](../../before/ai-agent-tasks/20261207T000302Z-themis-maintained-test-plan-implementation-task.md) (includes the verbatim 1.1.31/001 and 1.1.40/001 continuation dispositions and the pre-execution vector bindings)
- Closing instruction: complete the defect investigation, fix a candidate baseline, report scenario outcomes, leave the candidate and HCRL pending.
- Candidate baseline: [`themis-foundation-candidate-baseline.v000.001.md`](../test-reports/themis-foundation-candidate-baseline.v000.001.md), aggregate SHA-256 `b1f7ecffab180276ad7e344d640615ede0679a34c793dc79c3dccaf710ca63bf`
- Test Report: [`20261209T000319Z-themis-foundation-test-report.md`](../test-reports/20261209T000319Z-themis-foundation-test-report.md)

## Outcome

- 64 maintained cases: 59 PASS (Unit/Integration, qualified where stated), 5 DEFERRED System Tests, 0 FAIL, 0 BLOCKED.
- `mvn test -B`: PASS, 1,196 tests. `mvn verify -pl themis/themis-central -am -B`: PASS, 6/6 live Testcontainers scenarios (Keycloak, PostgreSQL synchronous HA, independently launched Central JVMs, JGroups Central/Satellite).

## Defect investigation closure

The open `ThemisCentralSatelliteLiveIT` first-decision `AUTHORITY_UNAVAILABLE` observation was investigated with a control-channel trace and state assertions. It did not reproduce in the focused rerun or the baseline full run. No production correction is attributed to it; it is reported as an UNRESOLVED intermittency. One independent child Central process (PID 2062591) left by an aborted run was stopped before the baseline.

## Prerequisites P1–P3

- P1: Production Central assembly (`ThemisCentralApplication`, `CentralAssembly`, `CentralConfiguration`) including empty-store restricted Bootstrap; representative Satellite host (`RepresentativeGovernedHost`, test scope). Implemented and exercised.
- P2: Continuing Satellite control authority, integrity-driven withholding and verified recovery. Implemented and exercised; physical backup restore not demonstrated (fixture restoration used).
- P3: Governed infrastructure vocabulary (`InfrastructureOperationCatalogue`, `CentralOperationPolicy`). Exercised by VOCAB-0002/0004.

## Scope and governance

No Architecture, maintained Test Plan, backlog, roadmap, Maven version or unrelated component was changed. The 1.1.38/1.1.40 Architecture work was not touched. No commit, push, merge, branch change, release allocation or acceptance. Changed-file inventory: the 90 paths in the baseline manifest, plus this Report, the Test Report, the manifest and the pending HCRL update.

## Requires Solution Architect disposition

Q1–Q5 (preserved); the intermittency observation; fixture-based restoration for RECOV-0002; partial AUDIT-0001/0002 vector coverage; PASS-0001/SATL-0009 labelling defects; whether the evidence supports Foundation acceptance.
