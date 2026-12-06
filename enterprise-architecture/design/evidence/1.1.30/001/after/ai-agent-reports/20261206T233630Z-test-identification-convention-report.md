Report-Produced-At: 2026-12-06T23:36:30.923Z

Event source: Codex session 01a24d7e-6b17-7b02-ba67-f4b71121f499, system-stamped custom tool output emitting the completed Report, call call_nRRSKN95e8VCsEYgGhuSv2oD, rollout line 780.

<!-- Copyright (c) 2026 Mark Hunter. SPDX-License-Identifier: GPL-3.0-or-later -->

# Test identification convention report

- Authority · [Follow-up Task][task] within [pending Architecture review 1.1.30/001][hcrl].
- Input · [Earlier working-tree reorganisation Report][predecessor] and the existing two maintained plans at revision 000.001. Git HEAD bef761bd1a3dcb2e34ecadba6a6069c4b3fb770a is the base beneath those uncommitted inputs.
- Accepted Architecture · 1.1.29.

## Working-tree results

- [Test Identification Convention][convention] records the case format, stable dot-separated vectors, local ownership and uniqueness, retirement, and the distinction between maintained plan, case, vector, execution and result identity. [Software Development Praxis][praxis] links the convention.
- The [Themis Test Plan][themis] uses canonical identifiers in 16 functional areas. Its [complete old-to-new correspondence][mapping] supports lookup in both directions. The former TF-P02-01 example corresponds to THEMIS-PASS-0002.01, retaining the vector ordinal. Existing case scopes and per-vector reporting stay in force.
- The [System Test Plan][system] links five Themis-owned cases for applicable solution-wide responsibilities. It allocates no new system cases. The [candidate coverage assessment][coverage] uses the canonical case IDs and retains the same source, evidence references, coverage and readiness scope.
- DR-2 records the attributable direction and application in the existing iteration. The new Task and this Report supplement the earlier records. Their original files and timestamps and the gzip source-plan history were preserved. Both maintained plans retain their proposed revision 000.001.

## Verification

| Check | Outcome |
| --- | --- |
| Identification and sharing | PASS. All 64 case headings are unique across the two maintained plans. Every legacy ID corresponds to exactly one canonical ID and the inverse is complete. Each mapped case has an explicit stable anchor. Every active case reference resolves. |
| Scenario and evidence equivalence | PASS. Reversing identifier tokens and resolving abbreviated legacy lists/ranges reproduced all seven normative fields of every case, the 14 acceptance criteria index rows and the axiom correspondence. The 64 coverage and readiness records, assigned vector ordinal example, prerequisite questions and 47 Java method locators match the prior candidate. |
| Markdown and governance | PASS. Checked 254 rendered local references across seven affected documents before Report emission. Canonical Continuum validation passed, including 6,563 elements and 9,427 relationships. All 24 provenance-tooling unit tests passed. The formal Task/Report layout check follows the recorded emission. |
| Git and scope | PASS. git diff --check passed. HEAD and index remained in their prior state. Java, module POMs, accepted requirements, archived evidence and the pending software HCRL standing were preserved. No executable product tests ran for this document convention. |

The test ID convention, plans and candidate correspondence await review in the
existing pending Architecture candidate. No additional Architecture review
iteration or release allocation occurred.

[task]: ../../before/ai-agent-tasks/20261206T233435Z-test-identification-convention-task.md
[predecessor]: 20261206T231601Z-engineering-continuum-reorganisation-report.md
[hcrl]: ../../../../../review/1.1.30/hcrl-1.1.30-001.pending.md#dr-2
[convention]: ../../../../../../governance/test-identification.md
[praxis]: ../../../../../../governance/software-development-praxis.md#engineering-artefact-locations
[themis]: ../../../../../../testing/plans/themis-test-plan.md
[mapping]: ../../../../../../testing/plans/themis-test-plan.md#historical-case-correspondence
[system]: ../../../../../../testing/plans/system-test-plan.md
[coverage]: ../../../../software-0.0.0/001/after/test-planning/themis-foundation-test-plan-coverage.v000.001.md
