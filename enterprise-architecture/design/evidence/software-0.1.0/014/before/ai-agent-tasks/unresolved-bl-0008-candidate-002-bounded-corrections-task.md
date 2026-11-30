Task-Issued-At: UNRESOLVED

Event source: User's operative BL-0008 Candidate 002 bounded-corrections instruction in the current Junie interaction. Available prompt metadata identifies only local time 2026-11-30 21:39 and does not provide an attributable ISO 8601 timestamp with seconds and offset. The original event time and filename prefix remain unresolved for Solution Architect treatment; no time has been inferred.

# Junie Task — BL-0008 Candidate 002 Bounded Corrections

**Assigned agent** · Junie

**Working branch** · `feature/BL-0008-Calliope-InformationUnit-Digest`

**Accepted specification** · [BL-0008 revision 000.004](../../../../../../../docs/backlog/BacklogItem-0008-Calliope-InformationUnit-Digest.v000.004.md), SHA-256 `49f16e98485127c1fb145b26994dfff4a9416bcde546fbbdf7c8aa78f106ba37`.

**Governance** · [Pending software HCRL 014](../../../../../review/software-0.1.0/hcrl-software-0.1.0-014.pending.md).

**Implementation baseline** · [Candidate 002 patch](../../after/candidate-002/bl-0008-candidate-002.patch), SHA-256 `09c60dba2a728d5855982f43f93f613210ff6a23ff20af8050fbd68aaff8b71d`. Preserve Candidate 002 and its evidence unchanged.

**Independent review** · [Codex Candidate 002 review](../../after/ai-agent-reports/20261130T103454Z-bl-0008-candidate-002-independent-review-report.md).

## Operative instruction

Address the three low-severity findings from the independent review as a bounded correction activity, not a redesign or general refactoring exercise.

1. Correct the reciprocal Digest/DigestMask filter signatures in `calliope/README.md` to match the actual API and accepted specification. Do not add methods to match incorrect documentation.
2. Add focused regression assertions where appropriate, testing existing accepted behavior without duplicating tests or introducing requirements. Prioritise version-sensitive identity, immutable results, selection semantics and no-op behavior identified by the review.
3. Investigate duplicate-name behavior from reference-equality maps. Determine whether it violates the accepted named-criterion uniqueness contract, is unsupported caller input, or is an implementation choice requiring documentation. If it violates the contract, correct the implementation and add a focused regression; otherwise document the reasoning and evidence. Do not introduce architecture to accommodate unusual map implementations.

## Verification and deliverables

- Run relevant Calliope tests and Maven reactor verification.
- Confirm AC-1 through AC-11 remain satisfied and that no unrelated source, accepted specification, Topic/TopicMask semantics, or module configuration changed.
- Report actual test counts, commands, results, limitations, and the disposition of each review finding.
- Preserve Candidate 002 and its evidence unchanged. Prepare a distinct Candidate 003 patch, SHA-256 sidecar, implementation report, and governance evidence for independent Codex review.
- Carry the existing DR-12 architecture-coverage and cross-module runtime-integration qualifications forward; do not claim them resolved without evidence.

## Restrictions and completion

Do not modify the accepted backlog specification, reopen settled architecture decisions, add unrelated APIs/refactoring, modify Candidate 002 evidence, mark DR-12 or HCRL 014 accepted/closed, commit, or push. Stop after presenting Candidate 003 for independent review and separate Solution Architect disposition.