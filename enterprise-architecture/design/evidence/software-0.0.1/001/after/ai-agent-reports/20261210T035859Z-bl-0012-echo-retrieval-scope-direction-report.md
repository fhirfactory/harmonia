Report-Produced-At: 2026-12-10T03:58:59Z

Event source: system UTC clock at Report emission. The corresponding Task-Issued-At remains UNRESOLVED (see the Task record).

<!-- Copyright (c) 2026 Mark Hunter. SPDX-License-Identifier: GPL-3.0-or-later -->

# Report — Echo Retrieval Scope (B2) direction recording and instruction preparation

**Task** · [Solution Architect Direction — Echo Retrieval Scope (B2)][task]. **HCRL** · [`software-0.0.1/001` DR-8][dr-8] (pending).

## Starting state

- **Branch and HEAD:** `feature/BL-0012-Logging-Initial-Implementation`, HEAD `074dc04a120a5bff83d166931df834b02f3f028b`.
- **Index:** 0 staged files.
- **Corrective candidate:** the unstaged working tree recorded in DR-7 ([patch][patch], SHA-256 `e0fe0403ab08610be0939830ba0dbc263330a90327d3303545a28b6b440c6c07`).
- **Prior B2 standing:** referred and fail closed; Retrieval returns `OPERATOR_SCOPE_UNRESOLVED` after a Themis permit.

## Sources actually examined in this activity

- **Pending HCRL:** opening table, DR-2 and DR-7.
- **Accepted Architecture:**
  - Architecture 1.1.41 completed HCRL DR-2.
  - The accepted Themis element's "Foundational infrastructure authorisation" section, including the policy/profile model, evaluation and enforcement, and Central/Satellite paragraphs.
- **R3-deferral sources:**
  - RAD 1.1.29 HCRL lines on the R3 deferral.
  - Policy Encapsulation Draft 000.009 (H2/H4 dispositions).
  - Temporal and Location Boundaries Draft 000.007 (H4 disposition).
- **Calliope model:** `Role`, `AuthorisationProfileItem`, `AuthorisationPrivilege`, `TemporalBoundary`, `LocationBoundary`, `BoundaryKind`, `AuthorisationRequestItem`, `AuthorisationDecision`, `GroupedAuthorisationDecision`, `ReasonCode`, `PolicyRepositoryContent`.
- **Themis code:** `LocalAuthoriser`, `SatelliteLocalAuthoriser`, `PolicyAdjudicator`, `PolicyRepositoryCodec`, and Central repository persistence and decoding call sites.
- **Echo code:** `ThemisOperationGate`, `LogRetrievalHttpServer`, `LogEventQuery`, `log-event-schema.sql`.
- **Reconciliation:** the corrective reconciliation rows for VIEW, AUTH-0002 and PRIVACY-0003.

## Material findings

1. **No scope in the current decision path.** The Themis decision path returns only outcome, reason, revision and selected Role.
2. **Existing boundaries cannot carry the interval.** `TemporalBoundary`/`LocationBoundary` execute only `UNIVERSAL` in R1/R2, and the direction keeps them independent of the historical interval. A distinct Role-bound scope value in the signed repository content is therefore the minimum representation.
3. **Existing digests must be preserved.** Central persists canonical repository bytes and their SHA-256, and every consumer re-decodes and re-verifies them. A new repository section must be omitted when empty so existing revisions keep identical bytes and digests. No database schema change is needed.
4. **Echo already matches the interval semantics.** Echo stores `originating_node_id` (UUIDv4) and `occurred_at`, and its query value already uses half-open intervals.
5. **Two possible conflicts with accepted Architecture need separate disposition:**
   - **R-1:** relation to the deferred R3 "Contextual Client Policy Filtering".
   - **R-2:** Architecture 1.1.41 DR-2 "requires no new model".

   Neither was resolved by inference.

## Changes made

| Path | Change |
| --- | --- |
| [Task record][task] | New. Verbatim operative direction, Task-Issued-At UNRESOLVED. |
| [HCRL][dr-8] | Added DR-8: the recorded decisions, rationale, the proposed minimum Themis contract changes T1–T7, proposed obligations, referrals R-1/R-2 and interpretations Q-1–Q-3. Also added a forward pointer after DR-7 without altering the DR-7 text, plus link definitions. |
| [Proposed instruction][instruction] | New. Bounded Junie instruction (PROPOSED, not issued). |
| This Report | New. |

No source code, test, build, deployment, BL-0012, Draft or Test Plan file was changed. No test was run; none was applicable to a documentation-only change. No Git staging, commit, merge, tag or push was performed. The HCRL remains pending.

## Verification

Markdown local-link and anchor resolution was checked for the four changed/new files. The results are recorded in the session's terminal output only; the checks are provenance maintenance and are not retained as separate evidence.

## Requested Solution Architect actions

1. Confirm or amend DR-8's derived contract (T1–T7, E1–E5) and the obligations.
2. Disposition referrals R-1 and R-2.
3. Confirm interpretations Q-1–Q-3.
4. Issue the instruction, as amended, as a formal Task. Until then Retrieval remains fail closed.

[task]: ../../before/ai-agent-tasks/unresolved-bl-0012-echo-retrieval-scope-direction-task.md
[dr-8]: ../../../../../review/software-0.0.1/hcrl-software-0.0.1-001.pending.md#dr-8
[instruction]: ../echo-retrieval-scope-implementation-instruction.proposed.md
[patch]: ../20261210T033714Z-bl-0012-echo-corrective-candidate.patch
