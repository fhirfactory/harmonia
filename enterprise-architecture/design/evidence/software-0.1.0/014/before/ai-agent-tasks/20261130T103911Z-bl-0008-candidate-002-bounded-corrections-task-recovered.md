Task-Issued-At: 2026-11-30T10:39:11.899Z

Event source: Junie session-261130-204059-76bj events.jsonl line 3297 UserPromptEvent timestampMs 1796035151899 for request prompt-261130-213911-1xsh

<!-- Copyright (c) 2026 Mark Hunter. SPDX-License-Identifier: GPL-3.0-or-later -->

# Recovered Junie Task — BL-0008 bounded corrections leading to Candidate 003

**Standing** · Additive provenance correction for the same Junie assignment. The [original Task][original-task] preserves its unresolved temporal field and historical filename. The [original Candidate 003 Report][original-report] retains its production event, bytes and links. The Solution Architect authorised this supplement through the [acceptance instruction][acceptance-task]. [DR-14][dr14]

**Source correspondence** · Junie session `session-261130-204059-76bj`, `events.jsonl` line 3297. The `UserPromptEvent` records request `prompt-261130-213911-1xsh` at `timestampMs: 1796035151899`. The next `TaskStartedEvent` links that request to task `task-261130-213912-ak2z`. The timestamp above records prompt entry. SHA-256 of the exact UTF-8 `prompt` field: `cf800cf38c53f4cda282be89bf9625c50fd3dd037740e606b34e4fff4e678a29`. [Independent recovery evidence][review]

[original-task]: unresolved-bl-0008-candidate-002-bounded-corrections-task.md
[original-report]: ../../after/ai-agent-reports/20261130T104648Z-bl-0008-candidate-003-implementation-report.md
[acceptance-task]: 20261130T110607Z-bl-0008-candidate-003-acceptance-task.md
[dr14]: ../../../../../review/software-0.1.0/hcrl-software-0.1.0-014.pending.md#dr-14
[review]: ../../after/ai-agent-reports/20261130T105957Z-bl-0008-candidate-003-independent-delta-review-report.md

## Recovered operative instruction (verbatim)

# Junie Task — BL-0008 Candidate 002 Bounded Corrections

## Authority

**Branch:** `feature/BL-0008-Calliope-InformationUnit-Digest`

**Accepted specification:** `BacklogItem-0008-Calliope-InformationUnit-Digest.v000.004.md`

**Accepted SHA-256:** `49f16e98485127c1fb145b26994dfff4a9416bcde546fbbdf7c8aa78f106ba37`

**Governance:** `hcrl-software-0.1.0-014.pending.md`

**Implementation baseline:** Candidate 002

**Candidate 002 patch SHA-256:** `09c60dba2a728d5855982f43f93f613210ff6a23ff20af8050fbd68aaff8b71d`

**Independent review:** `20261130T103454Z-bl-0008-candidate-002-independent-review-report.md`

## Objective

Address the three low-severity findings from Codex's independent review.

This is a **bounded correction activity**, not a redesign or general refactoring exercise.

Preserve Candidate 002 and its existing evidence unchanged.

## Required corrections

### 1. README API signatures

Correct the reciprocal Digest/DigestMask filter method signatures in `calliope/README.md`.

Ensure that the documentation matches the actual public API and accepted specification.

Do not introduce methods solely to match incorrect documentation.

### 2. Regression assertions

Review the gaps identified by Codex and add focused regression assertions where appropriate.

Tests should verify the existing accepted behaviour rather than introduce new requirements.

Prioritise meaningful edge cases, including version-sensitive identity, immutable results, selection semantics and no-op behaviour where the review identifies insufficient coverage.

Avoid duplicating existing tests unnecessarily.

### 3. Reference-equality map behaviour

Investigate the reported duplicate-name behaviour with reference-equality maps.

Determine whether it is:

- A genuine violation of the accepted named-criterion uniqueness contract.
- An unsupported or invalid caller-input scenario.
- A legitimate implementation choice requiring explicit documentation.

If it violates the accepted contract, correct the implementation and add a focused regression test.

If not, document the reasoning and supporting evidence. Do not introduce an architectural change merely to accommodate unusual map implementations.

## Verification

After corrections:

1. Run the relevant Calliope tests.
2. Run Maven reactor verification.
3. Confirm that AC-1 through AC-11 remain satisfied.
4. Check that no unrelated source files or Topic/TopicMask semantics have changed.
5. Report test counts, commands, results and remaining limitations.

The existing ArchUnit coverage gap and absence of cross-module runtime integration tests remain explicit DR-12 qualifications. Do not claim they are resolved without evidence.

## Candidate preservation

Prepare **Candidate 003** as a new reviewable candidate incorporating the bounded corrections.

Preserve Candidate 002, its patch, checksum and evidence unchanged.

Record the new candidate patch, SHA-256, implementation report and relevant governance evidence using established repository conventions.

## Restrictions

- Do not modify the accepted backlog specification.
- Do not reopen settled architectural decisions.
- Do not introduce unrelated APIs or refactoring.
- Do not modify Candidate 002 evidence.
- Do not mark DR-12 or HCRL 014 accepted or closed.
- Do not commit or push.

## Completion

Provide Candidate 003 and its verification evidence for independent Codex review.

Report the disposition of each low-severity finding, including any issue deliberately left unchanged and why.

**Stop after presenting Candidate 003. Solution Architect acceptance remains separate.**