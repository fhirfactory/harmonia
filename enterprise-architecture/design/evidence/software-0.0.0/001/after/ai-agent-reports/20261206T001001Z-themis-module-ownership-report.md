Report-Produced-At: 2026-12-06T00:10:01.690Z

Event source: Junie session `session-261206-103646-o36v`, `SessionA2uxEvent.timestampMs` `1796515801690` for the completed `FileChangesBlockUpdatedEvent` `0e8886fd-f37a-46cd-9041-4048c236ddea` that emitted this Report. It was emitted under a provisional name with an unresolved header, then renamed to the event-derived prefix and the header filled in as provenance maintenance.

Amendment (provenance maintenance, recorded 2026-12-06 in the same iteration): five relative link definitions (`hcrl`, `module-task`, `disposition-task`, `agents`, `architecture-dr2`) were emitted one directory level too shallow and did not resolve. Only those link paths were corrected. The Report content and `Report-Produced-At` are unchanged. [Governance finalisation Report](20261206T020422Z-themis-foundation-governance-finalisation-report.md)

<!-- Copyright (c) 2026 Mark Hunter. SPDX-License-Identifier: GPL-3.0-or-later -->

# Themis module ownership and dependency boundary report

**HCRL target** · `software-0.0.0`, iteration `001`. [Pending HCRL DR-8 and DR-9][hcrl]
**Tasks** · [Module ownership direction][module-task] · [Module and dependency disposition][disposition-task]
**Preceding Report** · [Authority assessment][prior-report]
**Outcome** · Direction recorded and applied to the repository guardrails only. No production code, POM, module, build or test change. BL-0010 and BL-0011 revision `000.003` remain pending explicit Solution Architect acceptance, so implementation has not begun.

[hcrl]: ../../../../../review/software-0.0.0/hcrl-software-0.0.0-001.pending.md#dr-8
[module-task]: ../../before/ai-agent-tasks/20261206T000202Z-themis-module-ownership-direction-task.md
[disposition-task]: ../../before/ai-agent-tasks/20261206T000543Z-themis-module-dependency-disposition-task.md
[prior-report]: 20261205T235701Z-themis-foundation-authority-assessment-report.md
[agents]: ../../../../../../../AGENTS.md
[architecture-dr2]: ../../../../../register/1.1.29/hcrl-1.1.29-001.complete.md#dr-2

## 1. Authority established

- The module-ownership instruction gives no backlog acceptance. Under AGENTS.md §1.5 the agent asked whether it did. The Solution Architect answered **Record only**: BL-0010/BL-0011 revision `000.003` stay pending and production implementation must not begin.
- The Solution Architect chose `themis-core` as the shared implementation library and authorised the Central dependencies and test infrastructure listed in §3, with `AGENTS.md` to be updated before implementation.
- Architectural Axioms, Architecture 1.1.29 and HCRL 1.1.29/001 are unchanged. The module allocation places accepted responsibilities: Calliope keeps its pure-model role (AX-04 policy authority stays with Themis, expressed through Calliope models), and Central keeps authoritative revisions while Satellite adjudicates locally (AX-05/AX-10, DR-2).

## 2. Repository state assessed

| Module | Current state | Directed ownership |
| --- | --- | --- |
| `calliope` | Single jar module; its main dependencies include no infrastructure | Reusable Themis information and domain models |
| `themis/themis-api` | POM only, no Java sources | Themis integration contracts; infrastructure-independent |
| `themis/themis-core` | POM only, no Java sources | Shared library: policy validation, Role composition, adjudication, snapshot verification |
| `themis-central` | Not present | Policy Repository, PostgreSQL persistence, Passport authority, snapshot signing, bootstrap and journal (Architecture 1.1.29) |
| `themis-satellite` | Not present | Registration, verified snapshot activation, local decisions, Passport currency, disconnected bounds (Architecture 1.1.29) |

The `themis` aggregator contains no Java sources, so there is no existing implementation to migrate or duplicate. The acyclic dependency direction presented for review is Calliope → `themis-api` → `themis-core` → `themis-central` or `themis-satellite`. Creating the two new modules and their POM dependencies is deferred to the implementation increment.

## 3. Changes applied

1. **`AGENTS.md` §2.** Added a Themis module-ownership paragraph before the subproject table. In the Themis row's allowed dependencies, added the Central-only PostgreSQL JDBC driver and JGroups, and Testcontainers for tests, keeping the fixed-width column layout. Infrastructure independence for Calliope and `themis-api`, no PostgreSQL persistence responsibility for `themis-satellite`, and Keycloak as an external provider behind provider-independent contracts are stated explicitly. No direct Keycloak Java dependency is authorised. No other row, invariant or rule changed. [Repository guardrails][agents]
2. **Pending HCRL.** Added DR-8, recording the direction and its application, and DR-9, recording the residual matters below. Updated the status line, review basis, summary table and link definitions.
3. **Task records.** Added the two verbatim Task records. Corrected the assignment Task's `Task-Issued-At` from `23:37:33.124Z` to `23:37:33.121Z`; the UserPromptEvent carries `timestampMs` `1796513853121`, which takes precedence over the session index `lastPromptAt`. An explicit amendment note preserves the original value. The [preceding Report][prior-report] is preserved unchanged and still states the original value.

## 4. Matters requiring Solution Architect disposition (HCRL DR-9)

1. **Satellite JGroups.** [Architecture HCRL 1.1.29/001 DR-2][architecture-dr2] places Satellite registration, heartbeat, revision polling and retrieval on natively secured JGroups. JGroups was authorised for `themis-central` only. The agent has not extended it to `themis-satellite`.
2. **Release classification.** Classify the `AGENTS.md` guardrail amendment as software-only (no Architecture increment) or as a normative governance change under the release policy. No release was allocated.
3. **Timestamp correction.** Confirm the corrected assignment Task timestamp.

The DR-6 roadmap/proposal discrepancies and the DR-2/DR-3 backlog acceptance requests remain open as before.

## 5. Verification

| Check | Scope | Outcome |
| --- | --- | --- |
| `python3 enterprise-architecture/tooling/architecture_review_evidence.py --version software-0.0.0 --iteration 001` | Layout/event-prefix for the five records present before this Report | PASS, no errors or unresolved items |
| Bounded local link check (Python, read-only) | 63 relative links in `AGENTS.md`, the pending HCRL and the four Task records, including `dr-N` anchors | PASS, 0 missing |
| `git diff` review of the `AGENTS.md` table | Column alignment of the amended Themis row | Reviewed; columns preserved |

No Maven build or test was run, because no source or POM changed and implementation is not authorised. Engineering-guide criteria (functional correctness, defensive handling, documentation quality, test evidence) do not apply to this record-only activity.

## 6. Changed-file inventory for this activity

- `AGENTS.md` (modified)
- `enterprise-architecture/design/review/software-0.0.0/hcrl-software-0.0.0-001.pending.md` (modified; untracked iteration file)
- `enterprise-architecture/design/evidence/software-0.0.0/001/before/ai-agent-tasks/20261205T233733Z-themis-foundation-implementation-assignment-task.md` (amended timestamp)
- `enterprise-architecture/design/evidence/software-0.0.0/001/before/ai-agent-tasks/20261206T000202Z-themis-module-ownership-direction-task.md` (new)
- `enterprise-architecture/design/evidence/software-0.0.0/001/before/ai-agent-tasks/20261206T000543Z-themis-module-dependency-disposition-task.md` (new)
- This Report (new)

No commit, push or merge was performed. No later implementation work was started.
