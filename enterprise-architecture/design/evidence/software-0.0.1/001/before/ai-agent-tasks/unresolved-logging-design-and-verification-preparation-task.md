<!-- Copyright (c) 2026 Mark Hunter. SPDX-License-Identifier: GPL-3.0-or-later -->

# Task — Prepare the Logging design, work specification and Test Plan

Task-Issued-At: UNRESOLVED

The interaction exposes the operative user messages and the order of delivery.
It supplies no attributable instruction-entry time for either message. The
original UTC filename prefix is unresolved for Solution Architect disposition.

**Target and iteration** · `software-0.0.1/001`, as cited in the
[pending HCRL](../../../../../review/software-0.0.1/hcrl-software-0.0.1-001.pending.md).

**Authority and originating state** · The user conveys the Solution
Architect's scope decision and authorises preparation and review. Originating
branch `feature/BL-0012-Logging-Initial-Implementation`, HEAD
`131240d49d6782917bb6b639db694c255d66b1d9`, tree
`e3d4ceb14dfcb6acf499a8fb8be93b2d4afef30e`. Architecture 1.1.40 and accepted
software `software-0.0.0` are the baselines. Draft 000.005 is at HEAD and
matches the retained accepted input to RAD 1.1.29/001. The actual BL-0012
revision 000.002 input is the working copy (Git blob
`e0cafcd8611e9d56305dd6ac1081a145d5f85f83`, SHA-256
`c1d4d6d9593b861ba1c2add7d1458c188d9de99ceadbea7d7a1567435b893558`).
The [retained worktree-source patch](../bl-0012-000.002-worktree-source.patch)
reconstructs it from an empty directory without relying on the original
index. The index blob `a78384b5bbb0abb6e32dc4ddf3df6e570af1c7a0` is
distinct from the operative working copy. Neither was in originating HEAD.

## Initial instruction

> Prepare `DRP-Harmonia-Logging-Architecture.Draft.000.006.md` as the successor to Draft 000.005.
>
> The Solution Architect has decided that `software-0.0.1` shall deliver an operationally useful, end-to-end Logging subsystem.
>
> The increment now includes PostgreSQL Log-Persistence using the established Harmonia-core HA pair, JDBC batching and recovery, together with basic Grafana retrieval and viewing.
>
> Preserve the existing Logging architecture, including:
>
> - Log-Satellite and clustered Log-Central responsibilities.
> - Severity-specific synchronous and asynchronous JGroups delivery.
> - Application acceptance ACK semantics, distinct from persistence commit.
> - Bounded buffering, backpressure, retransmission and duplicate tolerance.
> - Native JGroups authentication and encryption.
> - Independent Local-Logger diagnostics.
> - Themis authorisation, privacy and information-integrity requirements.
> - Independence from Mneme and Mnemosyne.
>
> Explicitly address the governed access boundary between Grafana, PostgreSQL and Themis without prematurely prescribing its internal implementation.
>
> Full Kybernetes operational-control integration remains allocated to `software-0.0.2`. Logging must expose the operational evidence needed by that integration.
>
> Preserve Draft 000.005 unchanged as the predecessor. Reconcile the successor against the accepted RAD and relevant DesignNotes.
>
> Also prepare the corresponding BL-0012 successor revision, incorporating end-to-end persistence and Grafana retrieval into the implementation scope and acceptance criteria.
>
> Retain the existing backlog structure, architectural traceability and implementation autonomy. Require a maintained test plan with observable outcomes and realistic failure/recovery scenarios.
>
> Follow the repository's established architecture review and provenance requirements. Report any genuine conflicts or unresolved decisions for Solution Architect adjudication.
>
> Do not initiate implementation or perform Git staging, commits, merges, tagging or pushing.

## Follow-up instruction

> **Additional deliverable — Logging Implementation Test Plan**
>
> In addition to preparing:
>
> 1. `DRP-Harmonia-Logging-Architecture.Draft.000.006.md`
> 2. `BacklogItem-0012-Harmonia-Logging-Initial-Implementation.v000.003.md`
>
> Prepare a comprehensive **Logging Implementation Test Plan** for `software-0.0.1`, following the repository's established test-plan conventions.
>
> Use the completed Themis Foundation Test Plan as a structural and methodological reference, adapting its approach to Logging rather than mechanically reproducing its tests.
>
> The Test Plan must:
>
> - Derive its verification obligations from the revised BL-0012, accepted RAD, relevant DRPs and architectural invariants.
> - Establish stable test identifiers and explicit traceability to backlog acceptance criteria.
> - Define observable PASS/FAIL outcomes independently of implementation structure.
> - Distinguish unit, component, integration and System Test evidence.
> - Identify which tests require real JGroups participants, PostgreSQL HA, Themis and Grafana.
> - Distinguish live integration evidence from mocks, fixtures and simulated failures.
> - Define the exact responsibilities of each test environment and fixture.
> - Include meaningful failure, interruption, recovery and concurrency scenarios.
> - Preserve the Implementation Guide's 95/5 philosophy without imposing arbitrary code-coverage targets.
>
> **Required verification coverage**
>
> The plan must address:
>
> 1. **Application integration:** Logging framework integration, severity routing and independent console output.
> 2. **Synchronous delivery:** WARN/ERROR blocking, valid acceptance acknowledgement, missing or invalid ACK, retransmission and recovery.
> 3. **Asynchronous delivery:** TRACE/DEBUG/INFO admission, bounded buffering, saturation, backpressure and recovery.
> 4. **Log-Central:** Clustered reception, responsibility transfer, duplicate tolerance, receiver failure and failover.
> 5. **PostgreSQL persistence:** JDBC batching, transaction boundaries, rollback, uncertain commit outcomes, HA member failure, total database unavailability and recovery.
> 6. **Grafana:** Retrieval of persisted LogEvents, originating-node and temporal filtering, combined filtering, and appropriate access controls.
> 7. **Themis:** Authorisation, security-context validation, denial, unavailable authority and protection of service boundaries.
> 8. **JGroups security:** Authentication, encryption and rejection of unauthorised participants.
> 9. **Essential diagnostics:** Local-Logger availability during bootstrap, shutdown, recovery, Log-Central failure and PostgreSQL failure.
> 10. **Operational resilience:** Resource exhaustion, sustained load, interruption, restart, membership changes and recovery without deadlock.
> 11. **Architectural independence:** Operation without Mneme/Mnemosyne, no Audit authority, and preservation of Kybernetes' operational-control boundary.
>
> **Important test semantics**
>
> A test must not report PASS merely because an expected API call completed.
>
> Where relevant, verify externally observable effects, including Log-Central acceptance, PostgreSQL commit and successful Grafana retrieval.
>
> Preserve the distinction between:
>
> - Transport acknowledgement.
> - Log-Central application acceptance.
> - Confirmed persistence.
> - Successful authorised retrieval.
>
> A test of one boundary must not be presented as evidence that a later boundary succeeded.
>
> For blocking scenarios, use bounded test observers without changing the production blocking contract.
>
> For failure scenarios, record what actually failed, what remained functional, what recovered and what remained uncertain.
>
> **Deliverables**
>
> Produce:
>
> - A maintained Logging Test Plan, using the repository's established naming and location conventions.
> - A test-to-acceptance-criterion traceability matrix.
> - Explicit test environment and infrastructure prerequisites.
> - Clear identification of tests requiring live infrastructure.
> - Any unresolved testability or architectural questions requiring Solution Architect adjudication.
>
> The Test Plan must be suitable for direct use by Junie during implementation and for independent verification by Codex.
>
> Do not begin implementation.
>
> Do not stage, commit, push, merge or tag.
>
> Present the revised DRP, BL-0012 and Test Plan together for Solution Architect review.
