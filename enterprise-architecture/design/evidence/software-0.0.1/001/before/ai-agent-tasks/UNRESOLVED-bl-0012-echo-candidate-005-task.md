Task-Issued-At: UNRESOLVED

Event source: The interaction provides local date/time 2026-12-11 14:07 without a timezone or attributable system-entry timestamp. It is not sufficient to assert the governed Task-Issued-At event or filename prefix; preserve both as unresolved for Solution Architect treatment.

<!-- Copyright (c) 2026 Mark Hunter. SPDX-License-Identifier: GPL-3.0-or-later -->

# Assignment — BL-0012 Echo Candidate 005

**Target:** Software HCRL `software-0.0.1/001`, pending and unaccepted. **Accepted Architecture baseline:** `1.1.41`. **Backlog:** BL-0012 revision `000.006`. **Candidate starting point:** retained Candidate 004 at base `074dc04a120a5bff83d166931df834b02f3f028b`; the 33-path Candidate 004 integrity record was verified before implementation. This is a separate implementation assignment following the Candidate 004 corrective instruction, which itself stated that it supplied no implementation authority.

## Operative assignment

The following is the operative assignment as issued:

````markdown
## Assignment — BL-0012 Echo Candidate 005

You are authorised to implement the corrective work defined in:

`enterprise-architecture/design/evidence/software-0.0.1/001/after/bl-0012-candidate-004-corrective-instruction.md`

### Authority

Use the Solution Architect dispositions recorded in pending Software HCRL `software-0.0.1/001`, particularly DR-6, DR-3B and DR-9.

Architecture 1.1.41 remains the accepted baseline.

Read the governing repository instructions, applicable Logging contracts, current Test Plan and corrective instruction before implementation.

### Scope

Implement the authorised corrections:

1. Remove unsupported `correlationId` functionality from the current Echo LogEvent contract.
2. Permit bounded duplicate permanent-loss reports across restart while preserving correct terminal responsibility and capacity accounting.
3. Implement the additive PostgreSQL `source_signature` migration.
4. Support authorised Retrieval of demonstrably historical unsigned records, explicitly identifying their provenance as unverified.
5. Preserve historical signature verification across ordinary key rotation using existing authorised trust mechanisms.

Preserve the verified timestamp-precision and Retrieval credential-recovery corrections.

Do not introduce correlation analysis, additional services, new persistence infrastructure or unnecessary exactly-once reporting mechanisms.

### Important boundaries

Logging captures evidence; assurance performs correlation and interpretation.

Do not invent signatures or retrospectively authenticate historical records.

Invalid or missing required signatures on post-cutover records must fail closed.

Production permanent-loss evidence remains unresolved; do not manufacture certainty.

Historical key custody, compromised-key treatment, deployment cutover and restore obligations must remain explicit wherever the existing contracts cannot resolve them.

### Verification

Execute focused regressions and the full applicable JDK 21 Maven verification.

Reconcile actual results against Logging Test Plan `000.006` — 37 cases and 119 vectors.

Distinguish executed verification from deferred or unavailable deployed-system evidence.

Preserve all required Task/Report provenance within the existing Software HCRL iteration.

### Deliverables

Return Candidate 005 with its exact change inventory, test results, reconciliation and unresolved dependencies for independent Codex review.

Candidate 005 is not automatically accepted upon implementation.

Do not complete the HCRL or stage, commit, merge, tag or push without separate authorisation.
````

The user then directed: “The plan above is the source of truth for this task. Execute the plan step by step (touch points → approach → tests); reuse plan facts; open/search code only for a concrete gap or failed assumption; reuse any existing artifacts rather than recreating them; do not broadly re-explore the repository or create another plan.”

Implement these bounded corrections:

1. Remove unsupported `correlationId` functionality from Echo's current LogEvent construction, console/diagnostic, normal transport, signing, persistence, Retrieval and Grafana-facing representations. Preserve exact historical signed bytes solely as needed to verify legacy signatures; do not disclose or operationally use the legacy value.
2. Permit bounded duplicate permanent-loss reports across restart while preserving one terminal responsibility and one capacity release per accepted responsibility. Do not claim permanent loss without attributable evidence of unrecoverable failure and absent feasible recovery; keep production loss evidence unresolved.
3. Implement an additive migration for existing PostgreSQL Logging tables, with controlled cutover, rollback, repeatability, least-privilege boundaries and restoration verification. Do not run it against a deployed database.
4. Permit Themis-authorised Retrieval of demonstrably historical unsigned rows with explicit unverified provenance; invalid, missing post-enforcement, mismatched or historically uncertain proof must fail closed.
5. Preserve historical signature verification over the original representation across ordinary key rotation using existing authorised deployment trust mechanisms. Keep key custody, compromised-key treatment and missing authority distinct; do not invent signatures or retrospective authentication.

Preserve the verified Candidate 003 timestamp-precision/half-open-bound correction and Candidate 004 Retrieval credential-recovery behavior. Logging captures evidence; assurance performs correlation and interpretation. Do not add correlation analysis, a replacement correlation field, a service, policy mechanism, competing persistence infrastructure, or unnecessary exactly-once reporting.

## Implementation and verification direction

Use the existing Echo API, Satellite/Central, Log-Persistence, Retrieval and Themis responsibilities. The implementation sequence supplied with the assignment identifies these focused areas:

- Current `LogEvent` construction/restoration, wire codec, privacy validators, safe console output, Central admission, JDBC write/read and JSON/Grafana projections; use a current wire format without `correlationId` and a restricted legacy signed-content representation only for historical verification.
- Existing PostgreSQL schema and deployment runbook; add the source signature/format/provenance migration, preserve pre-existing rows and C4 signed rows, distinguish old-schema eligibility through attributable migration/restore evidence, and require valid signed current-format rows for post-cutover writes.
- Existing Themis trust-anchor/signature services; historical verification may use retained public verification material per origin, while compromised or unavailable authority fails closed.
- Existing loss reporting/replay lifecycle; retain and reuse the report identity across bounded recreation/replay, suppress already-emitted reports when known, and never multiply terminal dispositions or capacity releases.

Add focused regressions for current-field removal and legacy v2 verification; signed but contextually unbound/foreign identities; migration upgrade/repeat/rollback/restore and old/new row classification; missing or changed post-cutover proof; ordinary key rotation, compromise and missing-key negatives; and repeated/recreated loss reporting, uncertain report delivery, terminal responsibility and capacity accounting. Use isolated Testcontainers fixtures for PostgreSQL migration tests only.

Run focused JDK 21 regressions and full applicable root `mvn -B verify` with bounded execution. Reconcile actual results against Logging Test Plan `000.006` (37 cases, 119 vectors), preserving existing IDs and boundaries. Distinguish component, Testcontainers/live-component, deployed-system and browser evidence; do not report an unexecuted deployed boundary as PASS. Preserve the exact Candidate 005 delta, integrity/change inventory, executions, reconciliation and Report for independent Codex review.

Applicable constraints include Themis default-deny, independent zero-PHI and contextual validation, separate receipt/commit/rollback/loss/disclosure outcomes, bounded recovery/backpressure, no Mneme/Mnemosyne dependency, Kleio Audit authority, and AX-14/15/17 uncertainty and authority boundaries. Existing unresolved production loss-witness, database-owner cutover/deployment, historical trust/compromise/restore, deployed Echo–Themis binding, secured multi-host JGroups, supported PostgreSQL HA, Grafana OAuth/TLS/browser/retention, authentic predecessor-policy and `LOGGING-SYSTEM-0001` dependencies remain explicit.

## User-adopted implementation sequence

The following implementation mapping was included in the user-adopted plan and guided the bounded candidate delta:

- **DR-6:** Remove the field from `LogEvent`, `LogEventFactory`, current wire codec, privacy validators, `SafeConsoleWriter`, Central admission, `LogEventJdbcBatch`, Retrieval candidate validation/JSON and current diagnostics. Keep a restricted legacy v2 signed-content encoder for exact-byte verification only; current wire format is v3.
- **DR-9:** Restore `db/log-event-schema.sql` as the base schema. Add `db/log-event-migration-001-source-provenance.sql`, rollback and restore-verification scripts; retain historical unsigned rows only with attributable migration epoch/range/count/digest evidence; require signed format-3 new writes. Add reader/writer grant and deployment cutover/restore instructions.
- **Historical proof:** Use existing Themis Ed25519 services and deployment trust responsibility. Current admission uses current anchors; persisted verification can use retained retired keys for the same origin. Compromise and missing authority fail closed; key custody/selection/restore remain explicit deployment obligations.
- **Retrieval:** Add `RetrievedLogEvent`, `SourceProvenanceStatus`, `PersistedProvenanceClassifier` and `HistoricalProvenanceEpochs`; emit `sourceProvenance` and fail closed for absent, invalid or unledgered proof.
- **DR-3B:** Change `BoundedLossReportRegister` and `PermanentLossCoordinator` to reuse one event-keyed report identity while retained; emitted reports do not re-emit in one lifecycle, uncertain reports remain retained, and terminal responsibility/capacity release remain per accepted responsibility. Do not add a durable exactly-once mechanism.
- **Focused regressions:** Update `LogEventFactoryTest`, `LogWireCodecTest`, `ContextualOpaqueIdentifierPrivacyTest`, PostgreSQL boundary fixtures, `EventDeliveryServiceTest`, live Retrieval/HA fixtures, `LogCentralDuplicateReplayTest` and loss-reporting tests. Add a v2 golden vector, provenance/key-rotation/missing-key/compromise tests, real migration/repeat/rollback/restore and tamper cases, plus bounded replay/recreation/capacity cases.
- **Verification:** Run focused JDK 21 regressions and full applicable `mvn -B verify`; reconcile actual outcomes to all 37 cases/119 vectors in Test Plan 000.006. Distinguish unit/component/Testcontainers results from unavailable deployed-system and browser evidence.
- **Candidate outputs:** Preserve this Task, a factual DR-7 Candidate 005 subsection, exact Candidate 004-to-005 patch, path/hash inventory, command/result record, 000.006 row-by-row reconciliation and implementation Report. Do not complete the HCRL or stage/commit/merge/tag/push.

## Restrictions

- Candidate 005 is not accepted by implementation or test success.
- Do not complete the HCRL or allocate a release.
- Do not stage, commit, merge, tag, push, publish or deploy.
- Do not perform production database operations.
- Preserve pre-existing work outside this bounded Candidate 005 change; do not reset or discard it.

## Issuance correspondence

This record preserves the current user assignment and its follow-up directing execution of the supplied implementation plan. The exact attributable task-entry timestamp and UTC filename prefix are unavailable; they are intentionally not reconstructed from the later environment clock, filesystem metadata or prior records.

**Source references:** [Corrective instruction](../../after/bl-0012-candidate-004-corrective-instruction.md) · [Pending HCRL](../../../../../review/software-0.0.1/hcrl-software-0.0.1-001.pending.md) · [BL-0012 000.006](../../../../../../backlog/BacklogItem-0012-Harmonia-Logging-Initial-Implementation.v000.006.md) · [Logging Test Plan 000.006](../../../../../../testing/plans/logging-test-plan.md) · [Candidate 004 integrity](../../after/bl-0012-candidate-004-independent-integrity.tsv)