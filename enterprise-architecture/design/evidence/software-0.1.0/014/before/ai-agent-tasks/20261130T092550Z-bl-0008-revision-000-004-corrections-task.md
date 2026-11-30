Task-Issued-At: 2026-11-30T09:25:50.579Z

Event source: Codex interaction response_item timestamp for the user message containing the operative BL-0008 revision 000.004 correction assignment

<!-- Copyright (c) 2026 Mark Hunter. SPDX-License-Identifier: GPL-3.0-or-later -->

# BL-0008 revision 000.004 correction assignment

**Assignment source** · User instruction in the Harmonia Codex interaction, issuing the Solution Architect's bounded correction dispositions. Assigned to Codex.

**Input** · [BL-0008 revision 000.004][spec] at SHA-256 `22ff00aa23e304085a1b093a5f563ce2fa1bd17d35ea9920ebf2b0504ecc121d`. The exact pre-correction bytes are retained for correspondence with the [sanity review][sanity]. [Reviewed input snapshot][original]

**Originating state** · `feature/BL-0008-Calliope-InformationUnit-Digest` at `1eaac7979bb7e0e41b6b731c4527a7fd358065e8`, with existing uncommitted backlog, Candidate 001 and review evidence. Architecture `1.1.26`, [pending HCRL software-0.1.0/014][hcrl].

[spec]: ../../../../../../../docs/backlog/BacklogItem-0008-Calliope-InformationUnit-Digest.v000.004.md
[sanity]: ../../after/ai-agent-reports/20261130T085947Z-bl-0008-revision-000-004-sanity-review-report.md
[original]: ../sanity-reviewed-input/BacklogItem-0008-Calliope-InformationUnit-Digest.v000.004.md.gz
[hcrl]: ../../../../../review/software-0.1.0/hcrl-software-0.1.0-014.pending.md

## Operative instruction (verbatim)

# Codex Task — BL-0008 Revision 000.004 Corrections

## Objective

Apply the Solution Architect's dispositions to the findings in the BL-0008 revision `000.004` sanity review.

**This is a bounded specification correction, not a redesign or implementation assignment.**

Working branch: `feature/BL-0008-Calliope-InformationUnit-Digest`

Primary document: `docs/backlog/BacklogItem-0008-Calliope-InformationUnit-Digest.v000.004.md`

Review evidence: `20261130T085947Z-bl-0008-revision-000-004-sanity-review-report.md`

## Authorised corrections

### 1. TopicMask evaluation failure

Align DigestMask evaluation with the accepted `TopicMask.matches()` contract.

- An evaluator failure represented by `false` is treated as a non-match.
- Do not require propagation of internal TopicMask evaluator failures through the Boolean API.
- Preserve normal argument validation and observable exceptions at their appropriate boundaries.
- Correct AC-9 and related statements.
- Preserve the established `matches()` and `filter()` semantics.

Do not modify TopicMask.

### 2. Ingress vocabulary binding

Retain `InformationUnitDigestEntryNames` as a release-specific, developer-defined vocabulary.

- Each enum constant must resolve to a complete, version-qualified `Topic`.
- `Harmonia.Ingress.Interface` remains the designated standard entry.
- Do not invent a canonical path or version.
- Do not introduce a separately governed vocabulary registry.
- Junie may select the construction mechanism, but the resolved Topic identity must be deterministic and independently testable.

If the exact release binding is not already governed, record the unresolved binding explicitly rather than claiming AC-2 is satisfied.

### 3. Mask projection

Clarify the readable projection of `DigestMaskCriterion` and `InformationUnitDigestMask`.

- Represent universal masks explicitly.
- Preserve containment semantics.
- Preserve the distinction between qualifier and value masks.
- Leave presentation syntax to implementation.
- Ensure AC-11 tests these behaviours.

### 4. Detached Digest and IU revision boundaries

Clarify that:

- Digest modification methods produce new immutable Digest values.
- Digest modification does not independently create an InformationUnit revision.
- Applying an effective Digest change to an InformationUnit produces a same-UUID revision candidate under the existing IU revision contract.
- No-op changes do not create a new revision candidate.
- Invalid atomic batches produce no partial result.
- Governed persistence and authoritative revision progression remain with Mneme/Mnemosyne.

Clarify `add` replacement semantics without inventing a separate replacement API.

Preserve the agreed behaviour that minimum-metadata derivation begins with an empty Digest.

### 5. Strict update preconditions

Make strict preconditions unambiguous:

- `overwrite=false` rejects an existing criterion name, even when its value is identical.
- `mustExist=true` rejects an absent criterion name.
- Valid no-op updates return the existing immutable mask.
- Atomic batch operations retain their established semantics.

Reconcile AC-10 accordingly.

## Document and governance handling

Make these corrections directly to revision `000.004`, preserving its identity. Do not create revision `000.005`.

Update the relevant DR-7, DR-8 and DR-9 dispositions in pending HCRL software-0.1.0/014, distinguishing resolved design issues from any outstanding evidence or implementation verification.

Keep unresolved matters explicitly pending. Do not manufacture an architectural decision or mark the HCRL accepted.

## Required verification

After editing:

1. Re-read the corrected specification for internal consistency.
2. Verify that AC-1 through AC-11 remain coherent.
3. Confirm that all five sanity-review findings have been addressed or explicitly identified as unresolved.
4. Identify any remaining blocker preventing handoff to Junie.
5. Report modified files and the SHA-256 of the corrected `000.004`.

## Restrictions

- No Java code or test modifications.
- No implementation.
- No new architectural scope or convenience APIs.
- No Candidate 001 changes.
- No commits or pushes.
- No Junie assignment.
- No acceptance or closure without explicit Solution Architect authorisation.

## Expected output

Provide a concise correction report with:

- The five findings and their dispositions.
- Any remaining unresolved issues, particularly the exact ingress Topic binding.
- Verification results.
- A recommendation on readiness for Solution Architect acceptance and Junie handoff.

**Stop after the corrected documentation and report are ready for review.**
