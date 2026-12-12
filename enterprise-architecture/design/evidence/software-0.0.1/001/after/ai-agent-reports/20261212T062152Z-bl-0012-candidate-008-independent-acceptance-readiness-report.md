Report-Produced-At: 2026-12-12T06:21:52.869119Z

Event source: architecture_review_evidence.emit_record system UTC clock immediately after completed initial Report emission; field/filename synchronization is provenance maintenance.

<!-- Copyright (c) 2026 Mark Hunter. SPDX-License-Identifier: GPL-3.0-or-later -->

# BL-0012 Echo Candidate 008 independent acceptance-readiness review

**Recommended disposition — hold for explicit verification disposition, then consider qualified implementation acceptance.** Both demonstrated Candidate 007 DR-9 defects are corrected within the reviewed PostgreSQL 16.5 and Retrieval boundaries. The source review, independent Java probe and verified retained PostgreSQL results support that finding. I found no remaining software defect within the assigned scope. Candidate 008 remains unaccepted and Software HCRL `software-0.0.1/001` remains pending. [Review Task][task] · [Pending Software HCRL][hcrl]

## Governing baseline and exact candidate

The review applies accepted Architecture 1.1.41, Logging Draft 000.009, BL-0012 revision 000.006, Test Plan 000.006, and Software HCRL DR-3B, DR-6, DR-8 and DR-9. The accepted Architecture governs where the Draft still refers to its historical 1.1.40 baseline. AX-06 and AX-07 require attributable eligibility and independently safe disclosure. AX-10, AX-14 and AX-15 govern recovery and preserve the distinctions between historical unsigned status, verified signatures, uncertain persistence and confirmed loss. AX-17 governs remaining authority and qualification. Candidate 008 applies those existing boundaries without changing their meaning. [Accepted Architecture][arch] · [Axioms][axioms] · [Logging Draft][draft] · [Backlog][backlog] · [Test Plan][plan] · [Candidate 007 independent review][review7]

| Check | Independent result |
| --- | --- |
| Candidate 007 predecessor | HEAD `81ff1866ab3dc29bf02b6a5332b4c321806cacc2`, tree `355f8e66b720eddd1e5341fc65397ccc2fc907f4`, plus the exact Candidate 007 patch, SHA-256 `dbf2f47163ac71b204c6d89f9b3fa9ef6046d099d365a3de0fcaef028bce7931`. All 18 predecessor/result path pairs matched, including the five additions. |
| Candidate 008 identity | Patch SHA-256 `5ec1d278078a6e8c3a13608df4b087971bd232131662e2a8641f7337685af8b9` matched the assignment and sidecar. The patch and inventory name the same 18 paths, comprising seven updates and 11 additions. All before/after SHA-256 pairs and all worktree result hashes matched. |
| Correspondence and dependencies | The two patches applied in order to archived HEAD. All six shared paths had exact hash continuity, and the other 12 Candidate 007 result paths matched unchanged. All 14 tracked worktree modifications and the one untracked Echo source were accounted for. The reconstructed Maven reactor used the same source, POMs, deployment inputs and repository-tracked dependencies apart from the declared changes. No undeclared candidate file dependency surfaced. The review could independently replay the submission but did not observe Junie's execution-time checkout. |
| Evidence preservation | Candidate 008 added its own evidence, with no deletion or replacement of Candidate 007 evidence paths. The earlier Candidate 007 independent report, matrix and supplemental evidence remain outside the delta. |

[Candidate 007 patch][patch7] · [Candidate 008 patch][patch8] · [Submitted inventory][inventory] · [Independent inventory][integrity]

## DR-9 findings

**Historical cutover boundaries — PASS within the reviewed scope.** Retrieval loads both ledgers in its existing read-only repeatable-read transaction. Java walks the complete ordered cutover sequence and SQL uses the same predecessor rules and establishing links. INITIAL occurs first and once. ROLLBACK follows an establishing cutover for the same epoch. REENTRY follows ROLLBACK, advances the establishing epoch ID, and begins strictly above that rollback boundary. Boundaries cannot decrease and each epoch ends at or before its unique establishing boundary. Retrieval validates missing, orphaned and ambiguous structural evidence before returning rows and validates the count and digest for each historical epoch used in the result. Migration and restore also check the ledger counts, digests and historical coverage. Restore requires the supplied baseline in addition to structural validity. This preserves eligible unsigned history as `HISTORICAL_UNVERIFIED` with Themis scope and independent privacy checks still applied. [Epoch loader][epochs] · [Query service][query] · [Migration][migration] · [Restore][restore]

The PostgreSQL regression supplies a consistent count and digest for an invalid re-entry epoch that reaches back to the rollback boundary. The restore test even supplies a matching fixture baseline for that modified ledger. The Candidate 007 tests show that Retrieval, migration and restore accepted the structurally invalid state. Candidate 008 rejected all three, and also rejected a REENTRY with no preceding ROLLBACK in Retrieval. A valid rollback/re-entry still retrieved an eligible unsigned row and produced an affirmative psql restore result. A separate dump/restore control preserved retrieval eligibility and rejected tampering. The independent Java/JDBC-row probe passed all 10 controls, including valid membership and digest verification and nine rejections of missing, contradictory or changed evidence. The probe does not exercise SQL or psql. [PostgreSQL regression source][it] · [Execution evidence][executions]

**Active signature constraint integrity — PASS on retained PostgreSQL 16.5 evidence.** Migration and restore build the intended predicate on a same-server temporary reference table with corresponding column types, then compare complete `pg_get_constraintdef` definitions with only the terminal `NOT VALID` marker disregarded. PostgreSQL checks new writes under a `NOT VALID` CHECK while leaving existing rows unvalidated by that CHECK. The canonical conjunction rejects null or malformed current proof and imposes the current format, signed provenance and absent legacy correlation. The exact comparison rejects a weaker expression even when it contains every expected fragment. The regressions exercised PostgreSQL itself, including clean positive signed writes and a deliberately weakened active definition with otherwise clean rows. The psql logs show the intended canonical-check rejection in both migration and restore. The marker handling is supported by the SQL and PostgreSQL semantics. I found no explicit retained test that transitions an existing constraint through `VALIDATE CONSTRAINT`. The fixtures establish the release's expected `NOT VALID` path. [Migration][migration] · [Restore][restore] · [PostgreSQL regression source][it] · [Execution evidence][executions]

The separate Candidate 005 adoption path checks the exact prior proof and epoch-range definitions, existing epoch/table state and row consistency, then records adoption within the transaction before replacing the known legacy check. An ordinary active-state rerun fails on an unrecognised check and rechecks the canonical postcondition. Retrieval separately verifies cryptographic signatures and key authority, preserving support for the versioned legacy signed representation and ordinary rotation. SQL verifies the proof's structural requirements. The Java cryptographic check supplies signature authenticity. The same-server comparison is appropriately conservative for the governed schema and tested server version. [DR-9][dr9] · [Migration][migration] · [PostgreSQL regression source][it]

The Java class and Echo runbook document the snapshot, epoch bounds, temporary reference and psql failure semantics. The SQL scripts remain within Log-Persistence authority and Retrieval remains the disclosure enforcement point. The change introduces no new schema framework, operational authority or persistence dependency. [Runbook][runbook]

## Maven, PostgreSQL and regression preservation

| Evidence | Result and boundary |
| --- | --- |
| Verified retained Candidate 007 baseline | 31 PostgreSQL tests, six expected assertion failures. Extended selection totaled 46 executions with the same six failures and 15 passing loss controls. |
| Verified retained Candidate 008 focused run | **46/46** on PostgreSQL 16.5 Testcontainers, comprising 31 DR-9 tests, 13 reporting controls and two coordinator controls. Raw Maven and per-case Surefire XML agree. |
| Verified retained Candidate 008 full run | **780** executions across **96** class summaries, all passing, **56/56** reactor modules. Nine aggregate reports repeat the same 780 tests. The initial full attempt recorded one signed-only mock ledger error. The corrected fixture passed its targeted 11 tests and the final full run passed. The default root selection omitted the migration IT covered by the focused run. |
| Independent focused and preservation execution | 27 passing Echo controls and 66 passing additional Echo/Themis controls, counted by named test summaries. The repeat of the 27 during a timestamp attempt contributes no extra passes. The independent epoch probe exercised 10 additional JDBC-row checks. |
| Independent environment-limited verification | Focused DR-9, PostgreSQL timestamp and reader recovery suites could not start because Docker socket access was denied. The root JDK 21 reactor stopped at seven socket-related errors in Themis Central after 615 passing test executions, with 49 modules skipped. These outcomes are **UNRESOLVED**. |

[Exact commands, environment and retained transcript/XML locators][executions]

The Grafana test independently passed selector and dashboard/API compatibility checks. The full retained run exercised 12 Retrieval HTTP, eight PostgreSQL timestamp and one PostgreSQL reader-credential recovery tests. Five startup-isolation tests independently passed. Historical signed key rotation, compromise treatment, legacy format and valid or invalid historical unsigned cases have retained PostgreSQL evidence. The independent loss and coordinator suites preserve chronology, bounded repetition and one terminal disposition and release per accepted responsibility under controlled witness facts. Bounded duplicate reports are within DR-3B. Independent source/console, wire provenance, admission, contextual privacy and Retrieval component checks passed. The deployed browser, identity, storage grants, secured transport and zero-PHI paths retain their existing verification obligations. [Execution evidence][executions] · [DR-3B][dr3b] · [Per-case matrix][matrix]

## Test Plan 000.006 reconciliation

The maintained Plan SHA-256 is `e385959bc3c8a23f798d6a8dffb835c062231a48dd78bcc9b59c1df157c8c3bf`. All **37 cases and 119 vectors** match the Plan's case rows, in-row IDs and separately specified DR-8 vectors. The Candidate 008 submission preserves every earlier reconciliation field and adds three observations. The independent matrix maps all 156 rows to their prescribed boundaries and AC-1–AC-11, preserving **13 PASS, 141 UNRESOLVED and two DEFERRED**. The component DR-9 evidence supplements the transaction and historical Retrieval rows. In particular it does not satisfy the partial historical interval at the live Role-scoped API in `LOGGING-VIEW-0001.05`. `LOGGING-VERIFY-0001` retains the representative live delivery-to-view and fault/recovery obligations. [Test Plan][plan] · [Independent matrix][matrix] · [Submitted matrix][junie-matrix]

Three earlier software verification gaps remain. `LOGGING-AUTH-0003.01` has generated predecessor-shaped bytes and still needs attributable predecessor bytes and signed-consumer correspondence. For `.03`, the independent Satellite test positively verified same-snapshot permit and scope through forced revision replacement. The mismatched or unverifiable pair still needs a fail-closed observation at Echo. For `.05`, the named query test supplies a requested node already outside the supplied scope. The pre-query guard can satisfy its exception assertion before an out-of-scope stored row is read. The specified injected-result and API-outcome evidence remains open. These gaps concern verification and supply no new implementation defect. [Independent matrix][matrix] · [Query tests][query-tests]

## Conditions for disposition

| Category | Remaining obligation |
| --- | --- |
| Demonstrated software defects | Both carried DR-9 findings are closed by the reviewed correction and retained PostgreSQL results. No additional corrective work is justified by this bounded review. |
| Missing software verification | Explicitly disposition reliance on exact-candidate retained PostgreSQL and full-reactor results where independent execution was blocked, plus the outstanding required solution-wide integration and conformance checks. Complete or explicitly qualify the remaining component proof for `LOGGING-AUTH-0003.01/.03/.05`. Record test gaps at their prescribed boundaries. |
| Production deployment and configuration | Obtain responsible database-owner authority and an observed controlled cutover, rollback and restore with independent baseline custody. Establish key custody, selection and compromise treatment, deployed Echo–Themis binding, secure multi-host JGroups, supported PostgreSQL HA and fault recovery, and Grafana OAuth/TLS, browser behavior, effective scopes and direct-table exclusion. Observe supported shutdown and independent zero-PHI enforcement at deployed boundaries. |
| System-level assurance | `LOGGING-SYSTEM-0001` remains unresolved. A representative governed Harmonia ingress/processing/egress run must connect actual receipt, committed state and authorised viewing with observed workflow, privacy and authority boundaries when the required deployment is available. |
| Explicit future-increment responsibilities | `LOGGING-SYSTEM-0002` remains with Kybernetes `software-0.0.2`. `LOGGING-SYSTEM-0003` remains with Kleio `software-0.0.3`. Advanced viewing/analytics, governed bulk export and production-scale retention/index tuning retain their deferred scope. |
| Solution Architect adjudication | DR-3B's authoritative production loss witness, evidence coverage, authority and runtime binding remain unresolved. Any new trust or authority requires its own adjudication. Resolve or explicitly disposition missing authoritative Task/Report event times before applicable closure, including this review's instruction-entry event and the recorded Candidate 007/008 gaps. |

For **implementation acceptance**, bind the disposition to the exact Candidate 008 source and existing BL-0012/Architecture scope. Accept the retained DR-9 and full-reactor evidence explicitly or require an independent rerun. Complete or explicitly qualify each remaining required verification item under Software Development Praxis §6–7, naming the affected use, accepted risk, owner and trigger or due point. Record which items are preconditions and how any allowed later obligations are retained, including the absence of a production confirmed-loss witness. The current qualified recommendation depends on those Solution Architect dispositions. [Software Development Praxis][praxis] · [Pending Software HCRL][hcrl]

For **production authorisation**, require the applicable deployment and System observations and the responsible operational authority. Before any production confirmed-loss capability claim, establish the authoritative DR-3B witness and its runtime binding. Controlled PostgreSQL, fixture loss recovery and Maven results support only their observed boundaries.

The shared branch is `feature/BL-0012-Logging-Initial-Implementation`. The existing uncommitted candidate remains in place. This review added only the formal Task, Report and linked independent evidence in iteration 001. No implementation, Architecture, pending HCRL or release authority files were edited during this review. All patch application and builds occurred in a disposable reconstruction. [Task][task] · [Independent evidence][executions]

[task]: ../../before/ai-agent-tasks/unresolved-bl-0012-candidate-008-independent-review-task.md
[hcrl]: ../../../../../review/software-0.0.1/hcrl-software-0.0.1-001.pending.md
[dr3b]: ../../../../../review/software-0.0.1/hcrl-software-0.0.1-001.pending.md#dr-3b--exhausted-persistence-recovery
[dr9]: ../../../../../review/software-0.0.1/hcrl-software-0.0.1-001.pending.md#dr-9
[arch]: ../../../../../register/1.1.41/hcrl-1.1.41-001.complete.md
[axioms]: ../../../../../../governance/architectural-axioms.md
[draft]: ../../../../../offline-design/DRP-Harmonia-Logging-Architecture.Draft.000.009.md
[backlog]: ../../../../../../backlog/BacklogItem-0012-Harmonia-Logging-Initial-Implementation.v000.006.md
[plan]: ../../../../../../testing/plans/logging-test-plan.md
[praxis]: ../../../../../../governance/software-development-praxis.md#6-solution-wide-candidate-submission-and-evidence
[review7]: 20261212T045623Z-bl-0012-candidate-007-independent-acceptance-readiness-report.md
[patch7]: ../UNRESOLVED-bl-0012-echo-candidate-007.patch
[patch8]: ../UNRESOLVED-bl-0012-echo-candidate-008.patch
[inventory]: ../integrity.tsv
[integrity]: ../bl-0012-candidate-008-independent-integrity.tsv
[executions]: ../bl-0012-candidate-008-independent-executions.md
[matrix]: ../bl-0012-candidate-008-independent-test-plan-000006.tsv
[junie-matrix]: ../test-reconciliation-000006.tsv
[epochs]: ../../../../../../../echo/echo-central/src/main/java/net/fhirfactory/harmonia/echo/central/retrieval/HistoricalProvenanceEpochs.java
[query]: ../../../../../../../echo/echo-central/src/main/java/net/fhirfactory/harmonia/echo/central/retrieval/LogEventQueryService.java
[migration]: ../../../../../../../echo/echo-central/src/main/resources/db/log-event-migration-001-source-provenance.sql
[restore]: ../../../../../../../echo/echo-central/src/main/resources/db/log-event-restore-verification.sql
[it]: ../../../../../../../echo/echo-central/src/test/java/net/fhirfactory/harmonia/echo/central/retrieval/LogEventProvenanceMigrationIT.java
[query-tests]: ../../../../../../../echo/echo-central/src/test/java/net/fhirfactory/harmonia/echo/central/retrieval/LogEventQueryServiceTest.java
[runbook]: ../../../../../../../echo/README.md
