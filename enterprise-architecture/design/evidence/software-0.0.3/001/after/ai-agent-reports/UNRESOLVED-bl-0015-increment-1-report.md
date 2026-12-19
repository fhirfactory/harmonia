<!-- Copyright (c) 2026 Mark Hunter. SPDX-License-Identifier: GPL-3.0-or-later -->

# BL-0015 Increment 1 — Kleio Persistence Foundation

**Report-Produced-At:** UNRESOLVED. The attributable system timestamp of completed report emission was not available in this interaction. A system clock observation of `2026-12-19T14:03:29+11:00` during pre-report state inspection is not substituted for that event.

**Filename timestamp prefix:** `UNRESOLVED`, preserved for Solution Architect treatment under the Architecture Change Provenance contract; it is not inferred from the earlier clock observation.

**Task:** [BL-0015 Increment 1 Task](../../before/ai-agent-tasks/20261219T0232Z-bl-0015-increment-1-task.md), target `software-0.0.3/001`.

**Authority:** Solution Architect follow-up authorises this bounded implementation. [Accepted HCRL 1.1.43/001](../../../../../register/1.1.43/hcrl-1.1.43-001.complete.md), [BL-0015 revision 000.001](../../../../../../backlog/BacklogItem-0015-Kleio-Initial-Implementation.v000.001.md), [BL-0014 revision 000.001](../../../../../../backlog/BacklogItem-0014-Kybernetes-Corrections-and-Integrated-Assurance.v000.001.md), and the applicable repository and software-development governance remain authoritative.

**Result:** Increment 1 implementation candidate prepared for Solution Architect source inspection. This is not an accepted software release, architecture release, or operational deployment. No pending software HCRL was created.

## Originating and resulting state

- Branch remains `feature/BL-0015-Kleio-Implementation`; originating `HEAD` remains `7aa6808758c71f74383a5aed5e46ce344b3ba990`. The accepted software predecessor is `software/v0.0.2` at `e63dc3b31d98bf796a0e14d120bf6b297383980a`.
- The source worktree contains the implementation and evidence changes listed below. `git diff --check` passed; no files were staged, committed, pushed, merged, published, or deployed.
- Software target `0.0.3` remains a candidate only. No Architecture release increment was made.

## Implementation

- **Calliope:** Added immutable `AuditParcel` with UUID, original capture time, optional versioned Topic classification, origin, numerically ordered immutable route, `AuditParcelContent`, and persistence time absent until establishment. Establishment returns a new value with the Kleio instance as the final route hop; replay identity excludes route and Kleio-assigned persistence facts.
- **Calliope:** Added final `AuditParcelContent` extending `InformationRepresentation`, with canonical `sha-256:<lowercase hex>` over exact Content payload bytes only. Inline checksums are verified on construction; reference checksums do not claim verification. `InformationRepresentation` now uses validated shared construction, final accessors, exact-class equality, and a sealed boundary permitting only `AuditParcelContent`; IU invariants remain under regression tests.
- **Kleio Core:** Added format- and database-neutral `AuditEventStore`, explicit `COMMITTED` / `UNCONFIRMED` / `DEFINITIVE_FAILURE` result semantics, and safe retrieval failure categories. Retrieval is documented as an internal Kleio operation, not an application-facing service.
- **Kleio FHIR:** Added native R5 `AuditEvent` mapping and immutable JSON snapshots. The mapping uses DICOM `110100` Application Activity coding, producer `origin` as `agent.who`, the final established route component as `source.observer`, and Kleio persistence time as `recorded`. It omits `action`, patient, encounter, subject occurrence time, and outcome rather than inventing subject semantics. A linked FHIR `Parameters` resource preserves capture time, optional classification, full route, container/content metadata, exact inline bytes or locator, and checksum; inline bytes are carried as `Binary`.
- **Kleio persistence:** Added `PostgreSqlAuditEventStore` over an injected host `DataSource`. It assigns time from PostgreSQL `clock_timestamp()`, inserts event and evidence atomically, reconciles unique-UUID conflicts against the original assertion, rejects conflicting assertions, verifies stored digests and resource/evidence correspondence, and reports commit exceptions as unconfirmed. Reference-only content remains unconfirmed and is not written.
- **Kleio schema:** Added owner-applied PostgreSQL DDL for the Kleio-owned `kleio.audit_event` table, event/assertion/evidence digests, and triggers rejecting update, delete, and truncate. The integration harness uses a test writer with `SELECT`/`INSERT` only; production role grants and host wiring are not configured here.
- **Dependencies:** HAPI FHIR R5 `9.0.1` is confined to `kleio-fhir`; PostgreSQL JDBC `42.7.3`; Jackson annotations `2.21` aligns HAPI with Testcontainers’ test classpath; JUnit `5.10.2` and Testcontainers `2.0.5` are test dependencies. Calliope has no FHIR dependency. No runtime Echo, Mneme, or Mnemosyne dependency was introduced. JDBC transaction and owner-applied schema boundaries follow established Echo engineering patterns without using Echo persistence.

## Verification

- Environment: OpenJDK `21.0.13.1`, Apache Maven `3.8.7`, Linux; real PostgreSQL container image `postgres:16-alpine` via Testcontainers `2.0.5`.
- Final command: `timeout 300s mvn -B -pl kleio/kleio-persistence -am test` — **PASS**, exit code `0`; six reactor modules, `454` tests, `0` failures, `0` errors, `0` skipped. Breakdown: Calliope `443`, Kleio Core `2`, Kleio FHIR `5`, Kleio Persistence `4`.
- The PostgreSQL integration cases demonstrate commit/retrieval, identical replay returning the original persisted parcel, conflicting assertion rejection without replacement, simulated loss of the commit acknowledgement followed by exact reconciliation, rejection of update/delete/truncate, and no insert/confirmation for unverified reference content.
- FHIR tests parse generated resources as R5 and verify capture coding, attribution, recorded time, absence of invented subject action/outcome, linked evidence recovery, and exact inline bytes. Full FHIR profile/instance validation was not run.
- The final reactor run is focused Increment 1 verification, not full conformance to the referenced Test Plan vectors. No HA failover, distributed campaign, or solution-wide System Test campaign was run.
- Two intermediate persistence-test attempts exposed and corrected a Testcontainers 2.0.5 generic-type mismatch and Jackson annotation mediation (`2.20` versus HAPI’s `2.21`). The final command above passed. SLF4J emitted a non-blocking no-provider warning and used no-op logging.

## Limitations and remaining obligations

- No production DataSource, Harmonia-core HA endpoint, connection credentials, writer-role deployment, or runtime service wiring was installed or exercised. Production connection/socket bounds, HA routing, and role grants remain host configuration prerequisites; the local PostgreSQL test does not establish HA conformance.
- Historical reference resolution and independent verification of referenced bytes are not implemented. Such evidence returns `UNCONFIRMED` with `SOURCE_EVIDENCE_UNVERIFIED` and no database row.
- No production Themis integration, Audit Agent, Satellite, Central cluster service, JGroups, local buffering, priority/granularity filtering, Kybernetes integration, or viewer was implemented. K01 and K03 remain mandatory release obligations before first dependent use; their integration is outside this increment.
- No architectural conflict requiring disposition was identified within this bounded implementation. The exact candidate remains subject to Solution Architect inspection; no acceptance or closure is claimed. The report production timestamp remains explicitly unresolved as stated above.