Task-Issued-At: 2026-11-30T04:00:10.747Z

Event source: Codex interaction response_item timestamp for the user message containing the operative BL-0008 independent design review assignment

<!-- Copyright (c) 2026 Mark Hunter. SPDX-License-Identifier: GPL-3.0-or-later -->

# BL-0008 independent design review assignment

**Assignment source** · User instruction in the Harmonia Codex interaction. Assigned to Codex.

**Exact specification input** · [BL-0008 revision 000.002][spec], worktree SHA-256 `ad861a9d33d9f205e74dfd3f2ebb97189009776f76e28114f4b290619f349076`.

**Originating state** · `feature/BL-0008-Calliope-InformationUnit-Digest` at `1eaac7979bb7e0e41b6b731c4527a7fd358065e8`, tree `9ab957315a48719c63588bb8098bfd4546c76652`, with existing uncommitted backlog, Candidate 001 and review files. Candidate 001 is implementation evidence. Architecture baseline is `1.1.26`. The [existing pending BL-0008 HCRL][hcrl] establishes software iteration `014` as the review provenance boundary.

[spec]: ../../../../../../../docs/backlog/BacklogItem-0008-Calliope-InformationUnit-Digest.v000.002.md
[hcrl]: ../../../../../review/software-0.1.0/hcrl-software-0.1.0-014.pending.md

## Operative instruction (verbatim)

```
# Codex Task — BL-0008 Independent Design Review

## Goal

Conduct an independent architectural and technical review of `BacklogItem-0008-Calliope-InformationUnit-Digest.v000.002.md`.

The review has two objectives:

1. **Specification completeness:** Identify and add detail necessary to make the backlog item clear, internally consistent, testable and implementable.
2. **Design critique:** Critically evaluate the proposed `InformationUnitDigest` and `InformationUnitDigestMask` models, including their suitability for Harmonia's wider architecture.

## Expected Outcome

Produce:

- An enhanced backlog specification, preserving the existing architectural intent and accepted decisions.
- An independent design review report identifying strengths, weaknesses, risks, ambiguities, alternative approaches and recommended changes.
- An explicit list of architectural decisions requiring Solution Architect adjudication.

**Do not treat the existing design as necessarily optimal.** Exercise independent engineering judgement and challenge it where justified.

## Context

**Working branch:** `feature/BL-0008-Calliope-InformationUnit-Digest`

**Primary input:** `BacklogItem-0008-Calliope-InformationUnit-Digest.v000.002.md`

Relevant supporting material includes:

- Accepted InformationUnit and Topic/TopicMask architecture.
- Current Calliope InformationUnit, Deltion and Pragma models.
- Relevant DRPs concerning publication, subscription, Praxis forwarding and information governance.
- Existing BL-0008 Candidate 001, strictly as implementation evidence rather than architectural authority.

The Digest is intended to expose selected information characteristics without requiring consumers to inspect Content or traverse provenance.

The Digest and DigestMask must remain reusable across Pub/Sub, Praxis, Themis, Kleio and other Harmonia components without taking ownership of those components' policy or operational decisions.

## Constraints

- Follow current repository architecture and documentation governance.
- Preserve established architectural decisions and terminology.
- Clearly distinguish accepted requirements from proposals and unresolved questions.
- Do not silently resolve architectural ambiguities.
- Do not treat Candidate 001 as the specification baseline.
- Do not introduce unnecessary abstractions or framework dependencies.
- Keep the review focused on BL-0008 rather than redesigning Pub/Sub, Praxis, Themis or Kleio.

## Authorised Activity / Scope

### A. Specification refinement

Review the backlog item for:

- Missing behavioural contracts and invariants.
- Incomplete API semantics.
- Construction, lookup, filtering and revision edge cases.
- Topic identity, versioning and TopicMask compatibility.
- Immutability, equality and defensive-copy behaviour.
- Batch update atomicity and failure semantics.
- Digest inheritance during InformationUnit derivation.
- Security and information-disclosure implications.
- Missing or inadequate acceptance criteria.

Incorporate clarifications supported by accepted decisions into a review candidate.

Where a change would introduce a new architectural decision, record it as a proposal rather than silently incorporating it as an accepted requirement.

### B. Independent design critique

Critically examine:

1. Whether `InformationUnitDigest` is an appropriate reusable datatype.
2. Whether `Map<Topic, Topic>` provides the required semantics.
3. Whether the proposed `InformationUnitDigestMask` is sufficiently expressive.
4. Whether `Map<TopicMask, TopicMask>` introduces problematic restrictions or ambiguities.
5. Whether the proposed lookup and filter APIs are coherent and unambiguous.
6. Whether the two filtering entry points have consistent semantics.
7. Whether Digest revision and inheritance rules preserve InformationUnit governance.
8. Whether the design supports R1/R2 needs without unnecessary complexity.
9. Whether foreseeable failure, concurrency, security or performance issues warrant architectural changes.

Propose better alternatives where warranted, explaining their benefits, costs and compatibility with accepted decisions.

Do not manufacture criticisms merely to populate the report.

### C. Repository activity

1. Verify the working branch.
2. Inspect only the relevant architectural and implementation sources.
3. Prepare a review-enhanced backlog candidate without overwriting revision `000.002`.
4. Produce an independent critique with specific recommendations and references to the relevant specification sections.
5. Identify matters requiring Solution Architect adjudication.

## Report

Provide a structured review containing:

- **Specification improvements:** Clarifications incorporated and their justification.
- **Design critique:** Findings ranked by architectural significance.
- **Alternatives:** Where materially better options exist.
- **Unresolved decisions:** Explicit questions for Solution Architect review.
- **Implementation implications:** Consequences for Candidate 001 and subsequent implementation, without modifying code.
- **Recommendation:** Whether the refined specification is suitable for acceptance or requires further discussion.

Use the repository's established governed evidence locations and HCRL conventions where applicable.

## Explicit prohibitions

**This is an architecture and specification review task only.**

Do not modify Java code, tests or implementation documentation. Do not implement or refactor `InformationUnitDigest`, `InformationUnitDigestMask` or related components.

Do not commit, push, approve the backlog item or initiate implementation.

## Completion Condition

Deliver a reviewable specification candidate and an independent design critique for Solution Architect assessment.

**Acceptance and any subsequent implementation authorisation remain with the Solution Architect.**
```
