Report-Produced-At: 2026-12-12T06:41:04.942512Z

Event source: architecture_review_evidence.emit_record system UTC clock immediately after completed initial Report emission; field/filename synchronization is provenance maintenance.

<!-- Copyright (c) 2026 Mark Hunter. SPDX-License-Identifier: GPL-3.0-or-later -->

# BL-0012 Candidate 008 — Software HCRL finalisation

**Candidate 008 · ACCEPT WITH QUALIFICATION.** The Solution Architect confirmed exact Candidate 008 for BL-0012 revision 000.006 under Architecture 1.1.41. Software HCRL `software-0.0.1/001` is **complete in the working-tree register**. The pending HCRL is retained byte-for-byte as the reviewed history. **Git release closure remains pending.** The finalisation instruction authorises working-tree registration and expressly withholds staging, commits, merges, tagging and pushing. [Operative instruction][task] · [Completed register][register] · [Pending review snapshot][pending] · [Software Development Praxis][praxis]

## Exact accepted implementation

| Source boundary | Verified correspondence |
| --- | --- |
| Accepted software predecessor | `software-0.0.0`, local tag `software/v0.0.0`, commit `d323b610416e2218f30c72c403d62b2490c2fa51`. Verified as an ancestor of the reconstruction base. |
| Reconstruction base | Commit `81ff1866ab3dc29bf02b6a5332b4c321806cacc2`, tree `355f8e66b720eddd1e5341fc65397ccc2fc907f4`. |
| Immediate candidate predecessor | Candidate 007 patch SHA-256 `dbf2f47163ac71b204c6d89f9b3fa9ef6046d099d365a3de0fcaef028bce7931`. |
| Accepted implementation candidate | Candidate 008 patch SHA-256 `5ec1d278078a6e8c3a13608df4b087971bd232131662e2a8641f7337685af8b9`, applied to the exact Candidate 007 result. |

A scratch replay populated the 30 combined patch paths from their exact Git BASE bytes and verified both patches against their two 18-path inventories, including every preimage and postimage. All 29 active non-HCRL paths matched the working tree, including 14 Echo paths. The submitted HCRL bytes were independently reproduced by the chain. Later acceptance preparations and the completed register are governance records associated with that implementation. The candidate runtime code, Test Plan, accepted Maven `0.1.0-SNAPSHOT` build configuration and Architecture authority remain intact. [Foundation register][foundation] · [Candidate 007 patch][patch7] · [Candidate 008 patch][patch8] · [Per-path inventory][inventory]

## Verification, qualifications and provenance

Accepted retained evidence was inspected without rerunning tests. PostgreSQL 16.5 focused results reconcile to 46 passing executions, with the retained Surefire XML supporting that total. The final JDK 21 reactor transcript records 780 distinct class-level executions in 96 suites across 56 successful modules. The focused Retrieval transcript records 10 passes. The accepted independent component checks and epoch probe and the two corrected DR-9 defects retain their reviewed boundaries. Independent sandbox and socket restrictions remain stated. The original matrix and additive Retrieval disposition reconcile exactly to **15 PASS, 139 UNRESOLVED, two DEFERRED** across 37 cases and 119 vectors. [Independent review][independent] · [Retained verification][executions] · [Final Retrieval report][retrieval] · [Test Plan results][matrix]

The register carries the exact residual rows, governing verification boundaries, risks, use restrictions, roles, evidence and due points. These cover open component verification, deployed Echo–Themis authorisation, Grafana OAuth/TLS/operator and browser checks, secured multi-host JGroups, supported PostgreSQL HA, and the representative `LOGGING-SYSTEM-0001` scenario. It preserves production database-owner, cutover and restoration authority, signing-key custody and compromise treatment, and the unresolved production permanent-loss witness. Themis adopting Echo as its operational logger is deferred until the other foundational platforms are operational. The two existing System test deferrals remain with Kybernetes and Kleio. Future executors and environments require assignment where they are not already authorised. Implementation acceptance confers no production deployment, database execution or operational assurance. [Complete qualification record][qualifications]

The finalisation instruction explicitly carries unresolved timestamps and inherited provenance limitations into the qualified result. The checker returned **FAIL** for ten inherited layout and metadata errors and reported **36 unresolved events**, including the finalisation Task. It reported the same findings after working-tree registration. Known historic values, original evidence and the operative Task were preserved. No original time or matching filename prefix was reconstructed. The provenance result and the implementation verification retain their different meanings. [DR-5 disposition][provenance] · [Checker findings][check]

## Actual repository state and stopping boundary

Branch `feature/BL-0012-Logging-Initial-Implementation` and its local upstream tracking ref resolve to `81ff1866ab3dc29bf02b6a5332b4c321806cacc2`. The index was empty of staged changes at entry. An external change staged 57 paths during preflight, including the finalisation Task. Read-only checks established that those staged bytes matched the worktree at verification, and all staged Echo paths matched Candidate 008. The staged state was preserved. The finalisation agent made no Git write operation. The new working-tree register is outside the existing index.

Git closure requires separately authorised capture of the accepted implementation in a Git commit, verification of the resulting tree and immutable `software/v0.0.1` tag correspondence. The tag is absent. No repository transition, publication, deployment or Architecture increment was performed by finalisation. No `software-0.0.2` implementation commenced. [Registration and Git boundary][git-boundary] · [Operative restriction][task]

[task]: ../../before/ai-agent-tasks/unresolved-bl-0012-candidate-008-hcrl-finalised-task.md
[register]: ../../../../../register/software-0.0.1/hcrl-software-0.0.1-001.complete.md
[qualifications]: ../../../../../register/software-0.0.1/hcrl-software-0.0.1-001.complete.md#candidate-008-accepted-qualifications
[provenance]: ../../../../../register/software-0.0.1/hcrl-software-0.0.1-001.complete.md#candidate-008-finalisation-provenance
[git-boundary]: ../../../../../register/software-0.0.1/hcrl-software-0.0.1-001.complete.md#candidate-008-repository-closure
[pending]: ../../../../../review/software-0.0.1/hcrl-software-0.0.1-001.pending.md
[praxis]: ../../../../../../governance/software-development-praxis.md#8-closure-git-verification-and-next-baseline
[foundation]: ../../../../../register/software-0.0.0/hcrl-software-0.0.0-001.complete.md
[patch7]: ../UNRESOLVED-bl-0012-echo-candidate-007.patch
[patch8]: ../UNRESOLVED-bl-0012-echo-candidate-008.patch
[inventory]: ../bl-0012-candidate-008-independent-integrity.tsv
[independent]: 20261212T062152Z-bl-0012-candidate-008-independent-acceptance-readiness-report.md
[executions]: ../bl-0012-candidate-008-independent-executions.md
[retrieval]: 20261212T063643Z-bl-0012-candidate-008-final-retrieval-verification-report.md
[matrix]: ../bl-0012-candidate-008-final-retrieval-disposition.tsv
[check]: ../bl-0012-candidate-008-hcrl-finalised-provenance-check.json
