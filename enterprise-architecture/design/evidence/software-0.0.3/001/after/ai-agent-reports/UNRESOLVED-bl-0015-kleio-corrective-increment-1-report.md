<!-- Copyright (c) 2026 Mark Hunter. SPDX-License-Identifier: GPL-3.0-or-later -->

# BL-0015 — Kleio Corrective Increment 1 Report

**Report-Produced-At:** Unresolved. The attributable system timestamp for completed report emission was not exposed; no timestamp is inferred from a later clock reading.

**Task:** [BL-0015 corrective Increment 1 Task](../../before/ai-agent-tasks/UNRESOLVED-bl-0015-kleio-corrective-increment-1.md)

**Target:** `software-0.0.3/001`; candidate only, not a release or acceptance.

**Branch / source base:** `feature/BL-0015-Kleio-Implementation`, `HEAD` `7aa6808758c71f74383a5aed5e46ce344b3ba990`; accepted predecessor `software/v0.0.2` at `e63dc3b31d98bf796a0e14d120bf6b297383980a`; Architecture `1.1.45`.

## Result

The corrective Increment 1 candidate is returned for Solution Architect inspection. It remains uncommitted and unstaged; no branch, release, merge, or deployment action was taken.

## Implementation and schema

- Calliope now models `AuditParcel` alongside `InformationUnit`, preserves `AuditParcelContent` as the sole authorised `InformationRepresentation` subtype, requires exact `AuditCompartment` membership, carries optional `AssuranceCompartment`, and includes complete versioned security requirements in assertion comparison. The `AuditParcel` public `AuditPersistenceResult` invariant now rejects a committed result without persisted time.
- Context persistence uses normalized relational identity, exact seconds/nanoseconds, version-qualified component references, ordered integer route keys, classification, complete security requirements, source labels and content details. Value bytes are stored once in `BYTEA`; Context and Value share one transaction and reciprocal unique/deferred foreign keys. Context and payload fingerprints are verified before replay or reconstruction.
- The PostgreSQL coordinator is separated from Context writing/reading, Value storage and Context integrity hashing. Positive size configuration uses `kleio-persistence-startup.xml`; the authorised default `maximumInlineContentBytes=0` adds no application cap. A positive value rejects a new oversized capture with `CONTENT_SIZE_LIMIT_EXCEEDED` before writing; exact existing replays are reconciled read-only first. No bytes are truncated, silently discarded or converted to a reference.
- Native R5 events use the accepted versioned `Capture` and `CapturedContent` codings, map capture and persistence times separately, represent origin and detector as logical Device references, preserve source-native security Coding wrappers independently from parcel compartment labels, and include exact payload bytes as `valueBase64Binary`. Event JSON is transient and is not stored alongside Value.
- DDL uses integer ordinals rather than `SMALLINT`, a single seconds/nanoseconds representation per instant, and PostgreSQL `JSON` for the HAPI-encoded source Coding wrapper: JSON validates syntax while preserving extension-bearing text used by the Context fingerprint. The schema contains no fixed payload-size check. Child rows are immutable and can be inserted only in the parent Context's transaction. Startup preflights legacy/partial schemas and verifies columns, constraints, indexes and enabled triggers rather than assuming `IF NOT EXISTS` means compatibility.
- The Context-to-Value mandatory binding is scoped to the positively established inline records supported by this increment. Unverified references are withheld; the accepted conditional reference-only path still requires demonstrable exact-history evidence and is not implemented as a positive persistence path here.

## Architecture and maintainability review

- No accepted architecture, release identity, module boundary, dependency boundary, or deployment topology was changed. Relevant authority includes the accepted HCRLs `1.1.44/001` and `1.1.45/001`, the Software Development Praxis, and materially applicable axioms for native representation, durable-state authority, security, evidence, uncertainty, and fail-closed change.
- Java responsibilities are separated into `PostgreSqlAuditEventStore`, `PostgreSqlAuditContextWriter`, `PostgreSqlAuditContextReader`, `PostgreSqlAuditValueStore`, `AuditContextIntegrity`, `AuditEventMapper`, and the startup configuration value. The largest production Java files are below the 500-line guide limit (`PostgreSqlAuditContextReader`: 420; `PostgreSqlAuditEventStore`: 422). Class, field, constructor, public/private method, transaction, integrity, attribution, and schema decision documentation was reviewed and expanded.
- The schema catalog test verifies legacy `audit_event` and wrong-shaped existing `audit_context` are rejected without replacing the sentinel data; the maintained DDL also reapplies successfully twice against the compatible schema. No schema migration for a legacy deployed database was performed or authorized.

## Verification

- Command: `timeout 300s mvn -B -pl kleio/kleio-persistence -am test` — **PASS**, all six reactor modules; 469 tests, 0 failures, 0 errors, 0 skipped. The relevant modules reported Calliope 449, Kleio Core 2, FHIR Mapper 6, and Persistence 12 tests.
- Effective execution environment: Ubuntu 24.04, Linux `7.0.0-44-generic`, OpenJDK `21.0.13.1`, Maven `3.8.7`, locale `en_AU`, UTF-8. FHIR R5/HAPI `9.0.1`, JUnit `5.10.2`; PostgreSQL was the Testcontainers `postgres:16-alpine` image, not a host database. The test DataSource used 5-second connect and 10-second socket timeouts; container startup was capped at 2 minutes, each PostgreSQL integration test at 3 minutes, and the Maven command at 300 seconds.
- The reactor was limited to the parent, Calliope, Kleio aggregator, Kleio Core, FHIR Mapper and persistence dependency chain. Synthetic non-PHI fixtures were used. Effective persistence startup resource: `kleio-persistence-startup.xml`, `maximumInlineContentBytes=0`; no external environment override was supplied.
- PostgreSQL integration ran against Testcontainers `postgres:16-alpine` with an administrator setup account and a least-privilege writer account. Eight integration tests passed, including exact BYTEA round-trip, metadata-only query with Value reads rejected, Context/Value rollback after Value insertion, commit-acknowledgement loss/reconciliation, equal-payload Value substitution detection, immutability and delayed-child insertion rejection, and size-limit replay behavior.
- Independent FHIR R5 instance validation passed for generated events using the HAPI R5 instance validator with default structure-definition and terminology support. Payload bytes, source Coding extensions, compartment separation, attribution and timestamps were checked.
- DDL reapplication, legacy-schema rejection, incompatible-column rejection, runtime SQL permissions, and enabled immutability/initial-child triggers were exercised by the PostgreSQL fixture. `git diff --check -- calliope kleio` passed.
- Non-fatal environment note: HAPI tests emitted SLF4J “no provider” warnings and used NOP logging; no test outcome depended on logging.

## Test Plan disposition and outstanding obligations

| Test Plan identity | Outcome | Evidence / qualification |
| --- | --- | --- |
| `KLEIO-CONTEXT-0001.03` | PASS | Public `AuditPersistenceResult` factory and canonical constructor reject a committed result without persisted time. |
| `KLEIO-CONTEXT-0001.04` | PASS, scoped | Native R5 code/time/attribution, one exact `CapturedContent` detail at position zero, source security separation, exact bytes, and independent instance validation. The nonzero-position subcase is blocked below by Solution Architect direction. |
| `KLEIO-CONTEXT-0001.05` | PASS | Removing the required detail type causes native-event verification to reject the resource. |
| `KLEIO-CONTEXT-0001.06` | PASS | Filtered metadata-only selection returns ordered Context and source labels while a JDBC guard rejects any Value-table read. |
| `KLEIO-CONTEXT-0001.07` / `.08` | PASS | Security-only and payload-only assertion changes conflict; the original row and Value remain unchanged. |
| `KLEIO-CONTEXT-0001.09` | PASS | Controlled substitution with another equal-payload Value fails Context binding verification and withholds reconstruction. |
| `KLEIO-CONTEXT-0001.10` | PASS | Injected failure after the actual Value INSERT rolls back both Value and Context. |
| `KLEIO-CONTEXT-0001.11` | PASS | Lost commit acknowledgement remains unconfirmed and exact retry reconciles the already committed record. |
| `KLEIO-CONTEXT-0001.12` | PASS | Owner/runtime update, delete and truncate attempts are denied for each table; late route/security/source-label inserts are denied. |
| `KLEIO-CONTEXT-0001.13` | PASS | Unverified locator returns `SOURCE_EVIDENCE_UNVERIFIED` and creates neither Context nor Value. |
| `KLEIO-CONTEXT-0001.14` / `.15` | PASS | Version-only origin component change and container-only change are each detected as assertion conflicts. |

Calliope model labels executed include `KLEIO-MODEL-0001.01`–`.05`, `.09`, `.11`, `.14`, `.15`, `KLEIO-REP-0001.01`–`.04`, and `KLEIO-BYTES-0001.01`, `.02`, `.04`–`.07`. Supplemental security-collection immutability, component version, exact empty-inline length, startup parser/limit, and establishment-copy tests have no newly allocated identities.
- **Blocked by Test Plan 000.002 applicability defect, not implementation deficiency:** the nonzero-position subcase of `KLEIO-CONTEXT-0001.04`. The Solution Architect directed that the current model generates only one `CapturedContent` detail at index zero and forbids an artificial detail or additional model attribute. The Test Plan correction remains outside this implementation.
- The model decoder portions of `KLEIO-MODEL-0001.06`, `.07`, and `.10` were not independently exercised: the authorised Increment 1 model supplies a typed `Map<Integer, SoftwareComponentInstanceReference>` and a single information value, but no serialized `AuditParcel` route decoder or multi-information codec. No codec or new model attribute was invented; applicability/verification remains for Solution Architect review.
- The full 298-vector Kleio Test Plan, all Profile D distributed/reference-history/HA vectors, full solution-wide reactor, and deployed System Test programme were not run as explicitly excluded. In particular, verified reference-only history recovery and deferred Satellite/Central, production Themis, Mnemosyne, R2, HA, HAPI JPA, and Increment 2 work remain unimplemented.
- Existing uncommitted changes outside the source candidate were not altered or included in the source-only patch. At closure the retained tracked changes included `AGENTS.md`, `architecture-release.json`, Continuum `MANIFEST.md` and five element files, Architecture Change Provenance, Software Development Praxis, Test Identification, and the Kleio Test Plan. Retained untracked material included the backlog item, prior design/evidence/review/register/publication trees for 1.1.44 and 1.1.45, a DRP draft, and earlier task/report/patch artifacts. The worktree was already described as broadly dirty at task entry; the closure listing does not reattribute those changes. The source patch is the complete current `calliope/` and `kleio/` delta against the recorded `HEAD`.

## Candidate artifact and state

- Source-only patch: [`UNRESOLVED-bl-0015-kleio-corrective-increment-1-revised-source-only.patch`](../UNRESOLVED-bl-0015-kleio-corrective-increment-1-revised-source-only.patch), 32 files, 4,835 insertions and 18 deletions; SHA-256 `a6264c664b84f85daf816905b2302ad0b9167361a76c000a604792e43a97e044`.
- Patch validation: `git apply --check --cached` and `git apply --reverse --check` passed; the patch was not applied or staged.
- Branch remains `feature/BL-0015-Kleio-Implementation`; `HEAD` remains `7aa6808758c71f74383a5aed5e46ce344b3ba990`. The index is empty; no commit, push, merge, release allocation or branch change was made.