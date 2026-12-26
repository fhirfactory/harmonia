Task-Issued-At: UNRESOLVED

Event source: Instruction-entry timestamp unavailable; SA treatment required

<!-- Copyright (c) 2026 Mark Hunter. SPDX-License-Identifier: GPL-3.0-or-later -->

# Independent verification Task · prospective software-0.0.4/001 · DR-1 and DR-2

Mark Hunter, Solution Architect, issued the following instruction to Codex. First observed Harmonia HEAD was clean at `7b5073e505461dc4eb7ab3a1b560ed18fd5da037`. The interaction supplies no attributable instruction-entry timestamp. Retain the unresolved event and prefix for separate Solution Architect treatment before closure.

## Operative instruction

# BL-0016 — Increment 1 Independent Acceptance Review

## 1. Objective

Perform an independent acceptance review of the completed BL-0016 Increment 1 HCIM import.

This is a bounded software verification exercise, not an architectural review or an HCIM design review.

## 2. Governing baseline

- Repository: `fhirfactory/harmonia`
- Branch: `feature/BL-0016-Mechane-Foundation`
- Architecture: 1.1.50
- Architecture HCRL: 1.1.50/001 — COMPLETE
- Backlog: BL-0016 revision 000.004
- Calliope Test Plan: revision 000.002
- Prospective software release: software-0.0.4

Read the applicable governing instructions and accepted artefacts before commencing.

## 3. Verification scope

Verify that:

1. The imported HCIM content corresponds to the authorised source revision:

   `3c03750a6863b2c48343c4fbe8c4e19fd846b6cf`

2. The expected import population is complete:

   - 79 ArchiMate types.
   - 37 datatype types.
   - 11 support classes.
   - 30 tests.
   - Three fixtures.

3. Package relocation, dependency adjustments, copyright/SPDX headers and JavaDoc corrections are consistent with the authorised import.

4. No unauthorised semantic changes have been introduced.

5. Calliope remains independent of Mechane and runtime infrastructure.

6. Existing Harmonia capabilities have not regressed.

7. All applicable Increment 1 acceptance criteria and Calliope Test Plan vectors are satisfied.

Distinguish imported HCIM regression evidence from evidence demonstrating successful integration into Harmonia.

## 4. Independent execution

Execute:

```
mvn -B -ntp clean verify
```

Record the candidate revision, execution environment, test populations, failures, errors and skipped tests.

The Solution Architect has previously inspected the implementation and successfully executed this command. Retain that as Solution Architect-reported evidence, separate from independent verification.

## 5. Constraints

- Do not modify production code or tests.
- Do not reopen accepted HCIM design decisions.
- Do not initiate architectural changes.
- Do not commence Increment 2A or subsequent increments.
- Do not undertake unrelated remediation or refactoring.
- Do not resolve the outstanding Kleio acceptance or software predecessor sequencing within this assignment.
- Do not stage, commit, push, merge, tag or change branches.
- Do not record acceptance on behalf of the Solution Architect.

If a deficiency is identified, document it rather than correcting it.

## 6. Deliverables

Prepare and retain the Task and independent verification Report in accordance with the applicable Harmonia evidence and provenance conventions.

The Report shall include:

- Candidate identification.
- Source correspondence verification.
- Import completeness.
- Acceptance criterion dispositions.
- Test vector dispositions.
- Independent execution results.
- Identified deficiencies and qualifications.
- Explicitly deferred verification.
- Recommendation: ACCEPT, ACCEPT WITH QUALIFICATIONS or REJECT.

Submit the recommendation to the Solution Architect and stop.

Keep the investigation proportionate to the bounded import scope. Reuse existing evidence where independently substantiated. Avoid unnecessary architectural analysis and duplication.
