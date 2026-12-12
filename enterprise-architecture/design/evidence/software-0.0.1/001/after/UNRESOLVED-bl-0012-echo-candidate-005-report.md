Report-Produced-At: UNRESOLVED

The interaction exposes only a local date/time without an attributable UTC or offset-aware report-emission timestamp. Preserve the governed Report-Produced-At event and filename prefix as unresolved for Solution Architect treatment; do not infer them from filesystem or later clock values.

<!-- Copyright (c) 2026 Mark Hunter. SPDX-License-Identifier: GPL-3.0-or-later -->

# BL-0012 Echo Candidate 005 — implementation Report

**Target:** Software HCRL `software-0.0.1/001`, pending and unaccepted. **Backlog:** BL-0012 revision `000.006`. **Accepted Architecture baseline:** `1.1.41`. **Candidate basis:** the verified Candidate 004 worktree at base `074dc04a120a5bff83d166931df834b02f3f028b` and its Solution Architect dispositions under DR-3B, DR-6 and DR-9.

## Result

Candidate 005 implements the separately authorised corrective instruction. It removes correlation from the current `LogEvent` representation, preserves exact v2 bytes only for historical signature verification, reuses bounded loss reports by event identity, adds the source-provenance PostgreSQL migration, permits epoch-qualified historical unsigned Retrieval with explicit `HISTORICAL_UNVERIFIED`, and supports ordinary historical key rotation through deployment-retained public verification material.

Candidate 005 is **not accepted**. The pending HCRL is not complete, and no release, staging, commit, merge, tag, push, publication or deployment was performed.

## Exact change inventory and candidate

- [Candidate 005 delta patch](UNRESOLVED-bl-0012-echo-candidate-005.patch) is the normalized delta from the verified Candidate 004 state. It excludes itself and its separate hash inventory to avoid a self-referential artifact.
- [Candidate 005 integrity inventory](UNRESOLVED-bl-0012-echo-candidate-005-integrity.tsv) lists each changed source, test, SQL, documentation, HCRL and evidence path with its Candidate 004/Candidate 005 hashes and change classification. It does not self-hash.
- [Execution record](UNRESOLVED-bl-0012-echo-candidate-005-executions.md) records the exact verification environment, commands, results, evidence limits and unresolved dependencies.
- [Test Plan 000.006 reconciliation](UNRESOLVED-bl-0012-echo-candidate-005-test-reconciliation-000006.tsv) retains all 37 case IDs and 119 vector IDs and adds Candidate 005 execution/observation/status fields.
- The formal Candidate 005 Task is [here](../before/ai-agent-tasks/UNRESOLVED-bl-0012-echo-candidate-005-task.md); its task-entry time and filename prefix remain unresolved.

The Candidate 004 base manifest was verified before implementation. The generated Candidate 005 patch is checked for clean application to that base and for exact content correspondence with the resulting candidate tree.

## Implemented corrections

1. **Current event contract:** Removed `correlationId` from the API model, source factory/restoration, v3 wire representation, validation, Satellite console output, Central persistence writes, Retrieval JSON and current documentation. Candidate 004 v2 signature input is reconstructed only by the verifier using the legacy stored value; a golden vector proves exact bytes. No correlation analysis or replacement correlation identifier was introduced.
2. **Permanent-loss reports:** The in-memory bounded register now keys retained reports by event ID, returns the same report identity across replay in one coordinator, and suppresses repeat emission after successful conveyance. Unemitted/uncertain reports remain retained while responsibility remains pending; a later commit removes only an unemitted candidate. Terminal outcomes and capacity release remain per accepted responsibility. Process recreation may produce one bounded duplicate per lifecycle; no durable exactly-once mechanism was added.
3. **PostgreSQL migration:** Restored the base schema and added migration, rollback and restore-verification scripts. The migration classifies existing Candidate 004 signatures as format 2, records pre-cutover unsigned row ranges/counts/digests, permits nullable legacy correlation storage, and enforces format-3 signed rows with the legacy field null for new/updated post-cutover data. The README documents writer pause/cutover, least-privilege reader/writer grants, rollback and restore constraints. A real dump/restore query succeeded; tampering a restored historical row was rejected.
4. **Historical unsigned Retrieval:** Added explicit `VERIFIED` and `HISTORICAL_UNVERIFIED` result states. Historical unsigned disclosure requires a row to be in a count/digest-validated migration epoch with matching unsigned markers; unknown, invalid, post-boundary or unledgered proof fails closed. No signature is fabricated or backfilled.
5. **Historical key rotation:** Current ingress still verifies only current anchors. Persisted verification can use current and deployment-retained Ed25519 public keys for the same stable origin, with compromised fingerprints excluded and compromised current anchors rejected at startup. No private signing authority is restored by retaining an old public key.

## Verification and conformance

`mvn -B verify` passed under OpenJDK 21.0.13.1/Maven 3.9.12: 56 modules, 1,542 tests, 103 suites, 0 failures/errors/skips. The focused PostgreSQL/Testcontainers command passed 7/7 tests across migration (5), live Themis Retrieval (1), and HA/promotion (1); the corrected HA least-privilege regression passed again in a separate 1/1 run. See the [execution record](UNRESOLVED-bl-0012-echo-candidate-005-executions.md) for exact commands and results.

The 37-case/119-vector reconciliation preserves prior statuses and marks required deployed-system evidence unresolved where applicable. These runs do not establish production cutover, production permanent loss, deployed key custody, real production HA, protected multi-host JGroups, OAuth/TLS/Grafana browser behavior, or `LOGGING-SYSTEM-0001`.

## Unresolved dependencies

- Production permanent-loss witness and event-specific recovery evidence remain unavailable; operational permanent-loss evidence remains unresolved.
- Deployment/db-owner cutover authority, production migration and restoration obligations remain unexecuted.
- Historical key custody, lineage, key-selection intervals, compromise adjudication and missing-authority recovery remain explicit deployment/Solution Architect obligations.
- Deployed Echo–Themis binding, secured multi-host JGroups, supported production PostgreSQL HA, Grafana OAuth/TLS/browser/retention, authentic predecessor-policy evidence and the integrated system boundary remain unresolved.
- Instruction-entry and report-production timestamps are unavailable and intentionally remain unresolved.

No additional architecture or release decision is asserted. The exact candidate is returned for independent Codex review only.