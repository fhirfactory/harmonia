Report-Produced-At: 2026-12-11T02:42:10.847064Z

Event source: architecture_review_evidence.emit_record system UTC clock immediately after completed initial Report emission; field/filename synchronization is provenance maintenance.

<!-- Copyright (c) 2026 Mark Hunter. SPDX-License-Identifier: GPL-3.0-or-later -->

# Independent review of BL-0012 Echo Candidate 004

**Recommendation — Changes requested.** Candidate 004 remains unaccepted under Software HCRL `software-0.0.1/001`. The isolated reader and the in-process permanent-loss gate correct specific Candidate 003 defects. Contextual identifier evidence, existing-store rollout and cross-restart loss semantics remain acceptance blockers. Solution Architect dispositions and required live verification are outstanding. [Review Task][task] · [Software HCRL][hcrl]

## Identity and authority

The review opened on branch `feature/BL-0012-Logging-Initial-Implementation` at `074dc04a120a5bff83d166931df834b02f3f028b`, with an empty staged diff. The peeled accepted software predecessor, `software/v0.0.0`, was `d323b610416e2218f30c72c403d62b2490c2fa51`. Root Architecture release was `1.1.41`, preceded by `1.1.40`. The opening state had 55 modified and 129 individually listed untracked paths. I retained paths and hashes for all 184 before adding review evidence. I rebuilt Candidate 003 with its exact retained SHA-256 `6516cd521af4860a4e09b468e6b09c6451569128a654f524b18dbc7be003d635`. Comparing the reviewed Echo, deployment, Calliope and Themis inputs identified exactly the 33 Candidate 004 paths identified by the implementation report. Existing changes elsewhere in the checkout were kept outside that delta. The independent delta SHA-256 is `10d348ff4e293153110a9a039118435a99a072de07d62598a90072e60871a6fb`. Forward application to the reconstructed Candidate 003 succeeded and all 33 resulting file hashes matched the worktree. The reactor used the source reconstruction in scratch space. The review probes were applied separately to scratch test sources. [Origin state][origin] · [Per-path integrity][integrity] · [Candidate 003 patch][c3] · [Candidate 004 delta][delta] · [Review probes][probes]

The governing contracts are Architecture 1.1.41 DR-2–DR-4, its canonical Logging privacy, delivery and recovery elements, Software DR-3B, DR-6 and DR-8, Draft 000.009 §§3.1 and 5.1–5.3, BL-0012 000.006, the final corrective instruction and Test Plan 000.006. AX-04, AX-06, AX-07 and AX-18 govern the difference between cryptographic evidence, identifier meaning and the authority to assert it. AX-10 applies to bounded recovery. AX-14 and AX-15 preserve receipt, commit, rollback, loss, disclosure failure and uncertainty as distinct outcomes. AX-17 requires explicit disposition of missing authority and conflicting requirements. [Architecture][arc] · [Axioms][axioms] · [Privacy Feature][privacy] · [Draft][draft] · [Backlog][bl] · [Corrective instruction][correction] · [Test Plan][plan]

## Findings

### C4.1 · Medium · Software behavior improved, live assurance outstanding

The production host starts persistence and receipt before optional Retrieval. Initial login rejection prevents activation of the viewer and leaves the essential lifecycles running. The 30-second fixed-delay host loop retries from the existing protected credential source. An active viewer records rejection when a query cannot open a reader connection. Recovery proves the new credential and swaps the reader delegate in place. Reader and writer use separate DataSources and configuration, so this failure has no direct path into writer admission or commit. Failed reader connection reports a fixed unavailable result, distinct from a successful empty query. A component probe reproduced SQLSTATE 28 rejection, suppressed synthetic driver details, and observed replacement and recovery. Runtime and startup-isolation fixtures independently passed. [Runtime][runtime] · [Assembly][assembly] · [Reader][reader] · [Executions][runs]

The availability indicator reflects the last reader connection observation. A late failure from a request using a retired delegate can mark the newly replaced reader unavailable again and trigger another recovery cycle. A successful login also says nothing about the health of subsequent SQL statements. I found no evidence of permanent disablement in those paths. Direct evidence of PostgreSQL login rejection, a real correlated application ACK and commit during the failure, and the first successful read without restarting essential Logging remains outstanding. Junie's credential fixture manually wires the viewer and the write path. The deployed host, Themis provider and Grafana outage/recovery vectors are separate obligations under VIEW-0002.05–.06 and VIEW-0003. [Reader][reader] · [Test reconciliation][matrix] · [Junie evidence][junie]

### C4.2 · High · Architectural conformance blocker under DR-6 and Invariant 7

| Identifier | Established in Candidate 004 | Evidence still required |
| --- | --- | --- |
| Event ID | The typed factory generates the ID for a LogEvent. Source-path console and Satellite guards require a locally created event. The signature binds the exact event ID to the signed content. | Central and Retrieval receive a restored event. They have no independent evidence that this ID originated in the governed construction path or still has only the operational referent asserted by that path. |
| Originating node ID | Host configuration binds the factory and Satellite to a node ID. The verifier binds the signer to the configured key, event origin and severity-derived domain. The existing Themis Role controls which verified origins can be read. | Confirm the actual deployment's authorised node assignment and lifecycle for that key. Key possession demonstrates the configured signing identity. The provisioned node assignment supplies the claimed technical referent. |
| Correlation ID | The factory generates a fresh value per event. The ordinary source API takes no caller-provided correlation value, and the signature covers the value across storage and Retrieval. | The README claims safe operational correlation. There is no evidence of a specific operational referent beyond a generated value, or of governed assignment and permitted diagnostic use verifiable independently on restored data. |
| Loss report and reconciliation IDs | Central generates both and omits the supplied evidence ID from the report. The console uses bounded fields. | Event and origin still depend on the accepted event's contextual safety. The temporary register cannot substantiate the report after restart. |

At Central, a trusted signature plus UUID shape, inequality, domain and time checks satisfies the source checks before Themis adjudication and acceptance. At Retrieval, raw and typed checks, scope and the same cryptographic check protect integrity. The signed representation carries no verifiable factory assignment or referent for the event or correlation value. In an isolated JDBC-result probe using the existing test-only signing fixture, a correctly signed ordinary-looking synthetic identifier assigned to a prohibited clinical referent passed the persisted-row check. This is a failed contextual-safety check at the component retrieval seam under the stated fixture. It establishes neither production disclosure nor a failure of the ordinary source API. Existing tests for low-diversity, encoded-marker, tampered or foreign-origin values exercise distinct controls. [Factory][factory] · [Admission][admission] · [Verifier][verifier] · [Retrieval][query] · [Probe patch][probes]

Require an attributable semantic binding for each permitted diagnostic use through the existing structured and deployed identity contracts, or refer any required new trust or authority for Architecture-level adjudication. Extra policy vocabulary, a clinical lookup or treating a Themis permit as proof of a field's meaning falls outside current authority. [Software DR-6][dr6] · [Corrective instruction][correction]

### C4.3 · High · Persisted evidence contract and existing-store rollout blocker

The new-table schema requires a 64-byte `source_signature`. Central verifies the envelope and admission binding, then copies that proof into pending work. Prepared JDBC writes and duplicate-tolerant replay retain the signature. Retrieval reconstructs signed content with the current canonical codec, infers the signer and domain from origin and severity, verifies the whole event against the configured anchor, and aborts the response when selected evidence is absent, malformed or invalid. The read path retains the existing Themis PEP, Role and scope. The component negative tests rejected missing, wrong-length, invalid and mismatched proofs. The cryptographic extension uses existing signing machinery and does not alter Themis policy, Passport or repository formats. Its compatibility is bounded to rows whose accepted representation and verification authority remain available. [Schema][schema] · [Writer][batch] · [Verifier][verifier] · [Retrieval][query]

Reapplying `CREATE TABLE IF NOT EXISTS` to an old table leaves the column absent. Candidate 004 then cannot insert or select it. Writer failures retain accepted work for retry and eventually apply backpressure. An SQL availability failure yields `503 STORE_UNAVAILABLE`. A selected row lacking verifiable proof yields `500 SAFE_RESPONSE_VALIDATION_FAILED` and no partial response, including for otherwise valid rows in the same selection. The review found no delete or silent row-skip path. The README's apply-once guidance is insufficient for an upgrade. The fresh-table definition gives no explicit usable transition for unsigned historical rows, mixed-version writers, rollback or restore. The signature lacks a separate historical key-version or encoding locator. Replacing an anchor under the same origin, removing an anchor, or changing the canonical representation may make otherwise retained rows unreadable. [Schema][schema] · [HTTP outcomes][http] · [README][readme] · [Software DR-8][dr8]

A compatible physical schema migration can fit existing software authority after explicit Solution Architect scope and database-owner authorisation, provided it preserves the accepted representation, grants, responsibility and rollout semantics. Historical disclosure or retention treatment and historical signer/encoding authority require explicit adjudication before rollout. Architecture-level review is required if the proposed disposition changes permitted disclosure, durable custody, trust authority, or creates a new evidence source. Require an old-schema, mixed-version, rollback and retained-row/restore rehearsal under the agreed plan. No historical disposition is selected by this review.

### C4.4 · High · In-process convergence established within fixture bounds, restart and evidence authority unresolved

The writer owns the active write during JDBC and automatic reconciliation. Explicit confirmation can claim an idle pending write and remove it from the queue. Both paths close the terminal state under the same per-write monitor, and the release guard returns capacity once. The newly added overlapping explicit confirmation test, qualified automatic loss, alternate report, failed reporting, recoverable rollback, missing row, and indeterminate retry tests passed. When rollback or the outcome remains recoverable or uncertain, the available tests show continued responsibility. The positive fixture supplies stipulated evidence only. [Gate][gate] · [Persistence][store] · [Coordinator][loss] · [Executions][runs]

An independent characterization closed one service after a qualified loss, recreated it and resubmitted the same event. The new service had no prior disposition and emitted a second logical report with a new ID under the stipulated fixture witness. Each service returned one associated permit. This demonstrates the absence of retained responsibility-to-disposition correspondence across service lifecycles. It leaves unresolved whether replay is a new responsibility after terminal loss, and how exact once-per-responsibility reporting is protected across process or member changes. It does not establish a real process crash, cluster observation, false claim of production loss, or a requirement for exactly-once delivery. There is also an uncertainty window between physical report emission and terminal recording. A primary channel that emits then errors can lead to the alternate conveying the same report. When success cannot be confirmed on either channel, later reconciliation can construct a different report ID for the same active work. The current volatile register and retry code cannot reconcile ambiguous publication across crash or replay. [Coordinator][loss] · [Replay probe][probes] · [Software DR-3B][dr3b]

The attempt watermark compares counts and observation times. The coordinator delegates actual event/attempt identity, freshness and recoverable-copy coverage to the verifier. Production has no established authoritative observation and no deployable verifier shown. The Solution Architect should adjudicate acceptance identity and replay across lifecycles, ambiguous report delivery, bounded verifier behavior and the exact evidence from supported durable and recoverable copies. Keep loss unresolved when those facts are insufficient. Any proposal involving new durable infrastructure, trust or authority returns through Architecture-level review. [Coordinator][loss] · [Software DR-3B][dr3b]

### C4.5 · Regression assessment

C3.1's source truncation, microsecond-aligned Central admission, UTC JDBC binding, ceiling of both half-open SQL bounds and exact post-query scope checks were preserved in the byte/delta review. The submicrosecond rejection, scoped query and related fixture checks passed independently. The current real PostgreSQL boundary was unavailable, so the exact Candidate 003 live precision observation and Junie's reported Candidate 004 run remain separately attributed. Candidate 003 source outside the bounded delta matched byte-for-byte. No regression surfaced in the 736-test restricted reactor. No inference is made for excluded integration or deployed paths. [Candidate 003 review][c3review] · [Query implementation][query] · [Executions][runs]

## Verification and outstanding acceptance work

The independent JDK 21 run reached all 56 modules and ran 736 selected tests. The four separate review probes characterized the observed behaviors. Docker socket permission and denied loopback binds blocked the broader and container-backed runs. Junie's 94-test focus, full-reactor claim and both Echo LiveIT results are secondary evidence. The controlled Echo API fixture uses an authority adapter and does not verify the production provider or browser path. The HA fixture manually promotes/switches the test writer and does not verify the supported production controller. [Executions][runs] · [JUnit][junit] · [Junie evidence][junie]

The reconciliation covers 37 cases and 119 vectors. It records two case and eleven vector PASS results, 35 case and 108 vector UNRESOLVED results, and zero executed full-boundary plan failures, timeouts or stalls. The adverse synthetic component findings above remain visible separately from the incomplete live vector outcomes. The matrix carries each required effect, current execution and remaining obligation, with separate historical and Junie columns. All eleven backlog acceptance criteria remain open as complete criteria.

| Criteria | Outstanding acceptance obligation |
| --- | --- |
| AC-1, AC-2, AC-3, AC-4 | Deployed five-severity source and console. Real two-host protected JGroups domains, authenticated peers and correlated ACKs. Both shutdown grace values, forced process and survivor/rejoin behavior, late/lost ACK and retransmission. Write-boundary backpressure with concurrent WARN/ERROR and authoritative readback. |
| AC-5, AC-6 | Contextual identifier assurance and independent live privacy probes across ordinary and essential bootstrap, failure, shutdown and recovery. Real Echo–Themis binding with actual Passport issuance, service and operator permit/denial, currency/revocation, invalid/unverifiable/stale scope, same-snapshot enforcement and restored authority. Signed live replacements of origin and interval separately. Authentic retained `software-0.0.0` policy bytes, digest and verification context. |
| AC-7, AC-8 | Exact-candidate delivery-to-view and fault reproduction, solution-wide unfiltered verification and effective dependency/grant evidence. Demonstrate progress and authorised retrieval with Mneme/Mnemosyne absent. Preserve Kleio and Kybernetes authority. The candidate's component documentation is readable, while the README needs an accurate statement of signed proof, the upgrade prerequisites and lifecycle/reporting limits. |
| AC-9, AC-10 | Witnessed HA with the supported controller, separate least-privilege writer/reader, concurrent batches, rollback, both lost-commit branches, both-member impairment and recovery. Resolve existing-store and restore treatment, loss evidence and replay/disposition. The health and fault ledger must identify uncertainty and independent readback. |
| AC-11 | Supported Grafana/Infinity version, OAuth pass-through, trusted TLS, denied direct and alternate data access, origin-only query path, scope and the DR-8 older-retained-row age decision. Prove 503 versus authorised empty result, credential recovery and Grafana outage under representative accepted/committed load. |

`LOGGING-SYSTEM-0001` still requires one candidate-linked governed ingress, processing and egress workflow correlated with actual acceptance, authoritative PostgreSQL commit and authorised browser display. `LOGGING-SYSTEM-0002` remains with Kybernetes in `software-0.0.2` and `LOGGING-SYSTEM-0003` with Kleio in `software-0.0.3`. [Test reconciliation][matrix] · [Integration obligations][integration]

## Provenance and decision requests

**Inherited.** The current metadata check returned eight errors previously identified in Candidate 003: one missing explicit offset, six fractional-prefix diagnostics and one missing conventional Task field. The historical Candidate 003 discrepancy between 16 stated unresolved times and 15 in its linked prior JSON still needs reconciliation. The current checker lists 20 unresolved records in this later inventory, including both Candidate 004 activity records. This checker tests recorded form and layout. [Provenance result][provenance] · [Candidate 003 review][c3review]

**New in Candidate 004.** Junie's Task/Report and 18-row reconciliation are retained. The implementation Task explicitly leaves its entry time and filename prefix unresolved. Its own summary supplies the observed authority and scope, while independent attribution of the exact operative wording and the mandatory pre-work acknowledgement sequence is unestablished by the retained Candidate 004 records. The implementation Report identifies the candidate by mutable worktree and inventory, with no retained reconstructable source delta at submission. The independent preservation now pins the reviewed bytes. The addendum uses Candidate 003 as a carry-forward and does not establish all claims against the exact Candidate 004 state. The earlier 300-second timeout has incomplete command and diagnostic evidence, explicitly disclosed by Junie. This independent Task has a separate unresolved instruction-entry time and retains the actual user wording. [Implementation Task][junietask] · [Implementation Report][junie] · [Junie addendum][junieplan] · [Independent Task][task]

Request Solution Architect adjudication in DR-6/DR-8 for identifier semantics and persisted proof, historical rows and trust continuity, and in DR-3B for a deployable loss-evidence source and replay/terminal scope. Record the explicit rollout authority and outstanding assurance dispositions in the pending Software HCRL before any acceptance request. The only workspace additions from this review are iteration evidence. Production sources, architecture and pending HCRL received no edits in this review. The candidate remains uncommitted. [Software HCRL][hcrl] · [Integrity][integrity]

[task]: ../../before/ai-agent-tasks/UNRESOLVED-bl-0012-candidate-004-independent-review-task.md
[origin]: ../bl-0012-candidate-004-independent-origin-state.tsv
[integrity]: ../bl-0012-candidate-004-independent-integrity.tsv
[c3]: ../bl-0012-candidate-003.patch
[delta]: ../bl-0012-candidate-004-independent-delta-from-003.patch
[probes]: ../bl-0012-candidate-004-independent-review-probes.patch
[runs]: ../bl-0012-candidate-004-independent-executions.md
[junit]: ../bl-0012-candidate-004-independent-junit.tsv
[matrix]: ../bl-0012-candidate-004-independent-test-plan-000006-reconciliation.tsv
[provenance]: ../bl-0012-candidate-004-independent-provenance-check.json
[hcrl]: ../../../../../review/software-0.0.1/hcrl-software-0.0.1-001.pending.md
[dr3b]: ../../../../../review/software-0.0.1/hcrl-software-0.0.1-001.pending.md#dr-3b--exhausted-persistence-recovery
[dr6]: ../../../../../review/software-0.0.1/hcrl-software-0.0.1-001.pending.md#dr-6
[dr8]: ../../../../../review/software-0.0.1/hcrl-software-0.0.1-001.pending.md#dr-8
[arc]: ../../../../../register/1.1.41/hcrl-1.1.41-001.complete.md
[draft]: ../../../../../offline-design/DRP-Harmonia-Logging-Architecture.Draft.000.009.md
[axioms]: ../../../../../../governance/architectural-axioms.md
[privacy]: ../../../../../../continuum/strategy/capability/feature/59773e0223744e3e8f90facd34b30d26.md
[bl]: ../../../../../../backlog/BacklogItem-0012-Harmonia-Logging-Initial-Implementation.v000.006.md
[plan]: ../../../../../../testing/plans/logging-test-plan.md
[correction]: ../bl-0012-echo-authority-clarification-corrective-instruction.md
[junietask]: ../../before/ai-agent-tasks/UNRESOLVED-bl-0012-echo-candidate-004-implementation-task.md
[junie]: 20261211T022836Z-bl-0012-echo-candidate-004-implementation-report.md
[junieplan]: ../20261211T022836Z-bl-0012-candidate-004-test-plan-000006-reconciliation.tsv
[c3review]: 20261211T003234Z-bl-0012-candidate-003-independent-review-completion-report.md
[integration]: ../bl-0012-candidate-003-integration-assurance-gap-analysis.md
[runtime]: ../../../../../../../echo/echo-central/src/main/java/net/fhirfactory/harmonia/echo/central/LogCentralRuntime.java
[assembly]: ../../../../../../../echo/echo-central/src/main/java/net/fhirfactory/harmonia/echo/central/launch/LogCentralAssembly.java
[reader]: ../../../../../../../echo/echo-central/src/main/java/net/fhirfactory/harmonia/echo/central/launch/RecoverableReaderDataSource.java
[factory]: ../../../../../../../echo/echo-api/src/main/java/net/fhirfactory/harmonia/echo/api/event/LogEventFactory.java
[admission]: ../../../../../../../echo/echo-central/src/main/java/net/fhirfactory/harmonia/echo/central/transport/LogCentralEventAdmission.java
[verifier]: ../../../../../../../echo/echo-central/src/main/java/net/fhirfactory/harmonia/echo/central/provenance/SatelliteSourceAttestationVerifier.java
[query]: ../../../../../../../echo/echo-central/src/main/java/net/fhirfactory/harmonia/echo/central/retrieval/LogEventQueryService.java
[schema]: ../../../../../../../echo/echo-central/src/main/resources/db/log-event-schema.sql
[batch]: ../../../../../../../echo/echo-central/src/main/java/net/fhirfactory/harmonia/echo/central/persistence/LogEventJdbcBatch.java
[http]: ../../../../../../../echo/echo-central/src/main/java/net/fhirfactory/harmonia/echo/central/retrieval/LogRetrievalHttpServer.java
[readme]: ../../../../../../../echo/README.md
[gate]: ../../../../../../../echo/echo-central/src/main/java/net/fhirfactory/harmonia/echo/central/persistence/LossDispositionGate.java
[store]: ../../../../../../../echo/echo-central/src/main/java/net/fhirfactory/harmonia/echo/central/persistence/LogCentralPersistenceService.java
[loss]: ../../../../../../../echo/echo-central/src/main/java/net/fhirfactory/harmonia/echo/central/persistence/PermanentLossCoordinator.java
