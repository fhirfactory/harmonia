Task-Issued-At: UNRESOLVED

Event source: The system timestamp for this operative instruction entering the agent interaction is unavailable in the retained task context. The supplied local date/time (2026-12-10 14:52) carries no ISO-8601 offset and does not establish the governed event timestamp. Retain the filename prefix as unresolved for Solution Architect treatment; do not infer it from receipt, filesystem metadata, commits or current time.

<!-- Copyright (c) 2026 Mark Hunter. SPDX-License-Identifier: GPL-3.0-or-later -->

# Task — Solution Architect Direction: Echo Retrieval Scope (B2)

## Authority and provenance

This Task belongs to the pending Software HCRL `software-0.0.1/001`. It adjudicates the matter that [HCRL DR-7](../../../../../review/software-0.0.1/hcrl-software-0.0.1-001.pending.md#dr-7) carried forward as item 1: referral of B2 (no authoritative operator origin/time scope source). The [independent implementation review](../../after/ai-agent-reports/20261210T000544Z-bl-0012-echo-independent-implementation-review-report.md) originally raised B2. The corrective candidate remains the unstaged working tree at HEAD `074dc04a120a5bff83d166931df834b02f3f028b`, captured as [the corrective candidate patch](../../after/20261210T033714Z-bl-0012-echo-corrective-candidate.patch). This activity changes no software and authorises no Git write.

## Full operative instruction

````markdown
# Solution Architect Direction — Echo Retrieval Scope (B2)

Record the following bounded Themis/Echo authorisation contract in Software HCRL `software-0.0.1/001`.

## Authoritative decisions

1. **Themis owns Logging retrieval-scope policy.**
2. Retrieval scope is defined by the operator's active **Themis Role**, not by individual operator identity.
3. Operators holding the same Role have the same authorised retrieval scope, subject to applicable policy conditions and revision.
4. Each Role's Echo retrieval scope comprises:
   - An authorised set of Echo originating nodes.
   - One continuous absolute historical time interval.
5. The historical interval has an **inclusive start** and **exclusive end**.
6. Themis's existing temporal authorisation boundaries remain independent of the historical interval being queried.
7. Themis.Satellite provides the authorised Role scope following Passport verification and local authorisation.
8. Echo.Retrieval enforces the intersection of the authorised Role scope and the operator's requested filters.
9. Missing, stale, invalid or unverifiable scope must fail closed.
10. Grafana supplies requested filters only; it has no authority to determine or expand retrieval scope.

## Architectural constraints

Preserve the existing Themis Central/Satellite responsibilities, Passport lifecycle, Role model and policy authority.

Do not introduce operator-specific scope overrides, an independent Echo policy repository or artificial Information Units.

This is a bounded extension of the existing Themis authorisation contract.

## Required work

- Record the decision and its rationale in the pending software HCRL.
- Identify the minimum Themis policy-model and local-adjudication contract changes needed.
- Establish the associated acceptance and verification obligations.
- Prepare a bounded implementation instruction for Junie.
- Refer any unavoidable conflict with accepted Architecture 1.1.41 for separate disposition.

Do not implement software, complete the HCRL or perform Git staging, commits, merges, tags or pushes.

Return the recorded disposition and implementation instruction for Solution Architect confirmation.
````


## Governance reconciliation addendum

The [Solution Architect closure instruction](20261210T085224.207Z-bl-0012-dr8-governance-reconciliation-closure-task.md) accepts the recovered original B2 direction issue time.
The [retained Junie interaction extract](../../after/bl-0012-dr8-junie-interaction-extract.json) retains the operative issue from
`UserPromptEvent` `prompt-261210-145210-171b` (J2 record 8820), which entered
Junie's interaction at `2026-12-10T03:52:10.920Z`. The historic annotation,
filename and direction wording are preserved. This event concerns the B2
direction and is distinct from the later DR-8 implementation issue.
