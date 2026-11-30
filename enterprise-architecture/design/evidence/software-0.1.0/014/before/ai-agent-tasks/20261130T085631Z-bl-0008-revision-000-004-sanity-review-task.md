Task-Issued-At: 2026-11-30T08:56:31.272Z

Event source: Codex interaction response_item timestamp for the user message containing the operative BL-0008 revision 000.004 sanity review assignment

<!-- Copyright (c) 2026 Mark Hunter. SPDX-License-Identifier: GPL-3.0-or-later -->

# BL-0008 revision 000.004 sanity review assignment

**Assignment source** · User instruction in the Harmonia Codex interaction. Assigned to Codex.

**Exact review input** · [BL-0008 revision 000.004][spec], SHA-256 `22ff00aa23e304085a1b093a5f563ce2fa1bd17d35ea9920ebf2b0504ecc121d`.

**Originating state** · `feature/BL-0008-Calliope-InformationUnit-Digest` at `1eaac7979bb7e0e41b6b731c4527a7fd358065e8`, tree `9ab957315a48719c63588bb8098bfd4546c76652`, with existing uncommitted backlog revisions, Candidate 001 and review records. The Architecture baseline is `1.1.26`. The [pending BL-0008 HCRL][hcrl] defines software iteration `014` as the evidence boundary.

[spec]: ../../../../../../../docs/backlog/BacklogItem-0008-Calliope-InformationUnit-Digest.v000.004.md
[hcrl]: ../../../../../review/software-0.1.0/hcrl-software-0.1.0-014.pending.md

## Operative instruction (verbatim)

```
# Codex Task — BL-0008 Revision 000.004 Sanity Review

## Goal

Perform a final independent sanity review of `BacklogItem-0008-Calliope-InformationUnit-Digest.v000.004.md` before handing the accepted specification to Junie for implementation.

This is a **validation and reconciliation exercise**, not another architectural redesign.

## Expected Outcome

Establish whether BL-0008 revision `000.004` is sufficiently complete, internally consistent, architecturally sound and implementable.

Produce a concise review report with a clear recommendation:

- **PASS** — suitable for Solution Architect acceptance and subsequent Junie implementation.
- **PASS WITH QUALIFICATIONS** — suitable, with explicitly identified limitations or minor corrections.
- **CHANGES REQUIRED** — substantive contradictions, missing contracts or architectural conflicts require resolution.

## Context

**Working branch:** `feature/BL-0008-Calliope-InformationUnit-Digest`

**Primary specification:** `BacklogItem-0008-Calliope-InformationUnit-Digest.v000.004.md`

Relevant supporting sources:

- Previous BL-0008 revisions `000.001`–`000.003`.
- Independent design review of revision `000.003`.
- HCRL software-0.1.0/014, particularly DR-7, DR-8 and DR-9.
- Accepted InformationUnit and Topic/TopicMask contracts.
- Current Calliope InformationUnit, Deltion and Pragma models.

Candidate 001 is historical implementation evidence, **not architectural authority**.

## Constraints

- Preserve the Solution Architect's decisions incorporated into revision `000.004`.
- Do not reopen settled questions without identifying a demonstrable inconsistency or material architectural problem.
- Do not introduce speculative requirements or additional convenience APIs.
- Do not invent implementation mechanisms where the specification deliberately leaves implementation freedom to Junie.
- Follow current repository governance and working practices.
- Review the actual specification, not merely its revision history.

## Authorised Activity / Scope

### 1. Internal consistency

Check that the specification consistently defines:

- `DigestEntry` and `InformationUnitDigest`.
- `DigestMaskCriterion` and `InformationUnitDigestMask`.
- Version-sensitive Topic identity and lookup.
- Enum-based vocabulary lookup.
- Construction, immutability and equality.
- Fluent single and atomic batch operations.
- `matches()` and `filter()` behaviour.
- Empty, null, duplicate and no-op handling.
- InformationUnit revision and successor derivation.
- Human-readable projections and disclosure boundaries.

Identify contradictory signatures, duplicated responsibilities, ambiguous return types and mismatches between the stated behaviour and acceptance criteria.

### 2. Architectural compatibility

Verify compatibility with the accepted:

- InformationUnit identity, revision, lifecycle and derivation contracts.
- Topic and TopicMask semantics.
- Mneme/Mnemosyne persistence and authority boundaries.
- Themis information access and disclosure requirements.
- Separation between reusable information selection and Pub/Sub or Praxis-specific decisions.

### 3. Implementability

Determine whether Junie can implement the specified behaviour without making additional architectural decisions.

Pay particular attention to:

- Version-qualified Digest keys.
- Criterion naming and identity.
- Atomic operations and failure behaviour.
- Exact lookup versus mask-based selection.
- Result immutability and independence.
- API consistency and unnecessary duplication.
- Testability of the acceptance criteria.

Identify genuine blockers, not implementation choices that legitimately belong to Junie.

### 4. Acceptance criteria

Check that the acceptance criteria collectively cover the required behaviour and meaningful unhappy paths.

Do not add arbitrary coverage targets or prescribe implementation-specific test mechanisms.

### 5. Review reconciliation

Compare revision `000.004` against the substantive findings of the earlier independent review.

Confirm whether DR-7, DR-8 and DR-9 have been adequately resolved.

Distinguish specification resolution from any outstanding implementation verification or governance disposition.

## Authorised Changes

This is primarily a **read-only review**.

Do not modify revision `000.004` merely for wording or stylistic preferences.

If substantive corrections are necessary, report the exact location, problem, recommended correction and architectural significance. Do not silently revise the specification.

## Report

Produce a concise report containing:

1. Overall verdict: PASS / PASS WITH QUALIFICATIONS / CHANGES REQUIRED.
2. Findings ranked by significance.
3. Confirmation of DR-7, DR-8 and DR-9 resolution.
4. Any unresolved architectural decisions genuinely blocking implementation.
5. Acceptance criteria coverage assessment.
6. Recommendation for the Solution Architect.

Reference specific sections of revision `000.004` for each finding.

Use established governed evidence locations.

## Explicit Restrictions

- Do not modify Java code or tests.
- Do not implement BL-0008.
- Do not modify Candidate 001.
- Do not create a new backlog revision.
- Do not commit or push.
- Do not authorise Junie or initiate implementation.
- Do not mark BL-0008 or HCRL 014 accepted.

## Completion Condition

Deliver a documented sanity review of BL-0008 revision `000.004` for Solution Architect assessment.

**The next step, subject to acceptance, is a separate implementation assignment to Junie.**
```
