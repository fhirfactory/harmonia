<!-- Copyright (c) 2026 Mark Hunter. SPDX-License-Identifier: GPL-3.0-or-later -->

# BL-0015 — Kleio Corrective Increment 1

**Task-Issued-At:** Unresolved. The issue supplied local time `2026-12-19 20:02` at minute precision but no UTC offset; the offset and corresponding UTC instant are not inferred.

**Event meaning:** The operative corrective implementation assignment entered this agent interaction.

**Attributable source:** User issue context supplied the local date/time `2026-12-19 20:02`; the interaction explicitly directs implementation of the bounded corrective increment. Seconds and UTC offset were unavailable.

**Assigned agent:** Junie

**Target:** `software-0.0.3/001`; corrective Increment 1 engineering candidate only, not a software release or acceptance.

**Work specification:** [BL-0015 revision 000.002](../../../../../../backlog/BacklogItem-0015-Kleio-Initial-Implementation.v000.002.md).

**Verification specification:** [Kleio Test Plan revision 000.002](../../../../../../testing/plans/kleio-test-plan.md).

**Governing authority:** [Completed HCRL 1.1.44/001](../../../../../register/1.1.44/hcrl-1.1.44-001.complete.md); [completed HCRL 1.1.45/001](../../../../../register/1.1.45/hcrl-1.1.45-001.complete.md); [completed software HCRL 0.0.2/001](../../../../../register/software-0.0.2/hcrl-software-0.0.2-001.complete.md); [Software Development Praxis](../../../../../../governance/software-development-praxis.md); [Architecture Review Praxis](../../../../../../governance/architecture-review-praxis.md); [Architecture Change Provenance](../../../../../../governance/architecture-change-provenance.md); repository `AGENTS.md`; and [Harmonia Implementation Guide](../../../../../../implementation/Harmonia-Implementation-Guide-Philosophy.md).

**Originating state:** Branch `feature/BL-0015-Kleio-Implementation`, `HEAD` `7aa6808758c71f74383a5aed5e46ce344b3ba990`; accepted software predecessor `software/v0.0.2` at `e63dc3b31d98bf796a0e14d120bf6b297383980a`; Architecture baseline 1.1.45. The worktree already contains extensive uncommitted architecture, planning, and Kleio candidate changes. These are existing working state, not evidence of acceptance; preserve unrelated changes and inspect/correct the existing candidate only within this assignment.

**Execution constraints:** Implement only corrective Increment 1. Run focused applicable tests including actual PostgreSQL integration and independent FHIR R5 instance conformance validation. Do not execute the full 298-vector plan or deployed System Test programme. Do not implement Increment 2, Mnemosyne persistence, HAPI JPA server capability, R2 search, deferred distributed-service, production Themis, or HA integration. Do not stage, commit, push, merge, change branch, allocate a software release, or declare acceptance. Preserve acceptance criteria, test identities and outstanding verification obligations. No preservation archive of superseded pre-release candidate work is required.

## Operative issue description (verbatim)

```text
## Issue Task

# BL-0015 — Kleio Corrective Increment 1

## Authority and context

- Branch: `feature/BL-0015-Kleio-Implementation`
- Current Architecture: 1.1.45
- Software target: 0.0.3
- Backlog: BL-0015 revision 000.002
- Kleio Test Plan: revision 000.002

Load AGENTS.md, the current Software Development Praxis, completed HCRLs 1.1.44/001 and 1.1.45/001, the finalised backlog and Test Plan.

Implement the corrective Increment 1 against these accepted architectural and engineering specifications.

## Engineering approach

Inspect the existing implementation before making changes. Reuse existing capabilities where appropriate, but refactor, replace or remove candidate code as necessary.

Under Architecture 1.1.45, there is no mandatory historical preservation requirement for superseded pre-release implementations or engineering evidence.

Do not spend time creating archives, snapshots or preservation patches of the existing candidate.

## Implementation scope

1. **Calliope model and vocabulary**
   - Introduce the approved vocabulary entries and exact version-qualified Topics.
   - Introduce required AuditParcel SecurityMetadata.
   - Relocate AuditParcel alongside InformationUnit.
   - Retain AuditParcelContent within the InformationRepresentation hierarchy.
   - Preserve established Calliope and InformationUnit invariants.

2. **Context Persistence**
   - Implement relational identity, timestamps, component references, ordered routing, classification, security metadata and exact Value binding.
   - Support metadata-only selection.
   - Preserve complete assertion comparison and immutable constituent records.

3. **Value Persistence**
   - Store exact captured Content bytes as BYTEA.
   - Maintain atomic Context and Value persistence within a single PostgreSQL transaction.
   - Prevent duplicate payload storage and orphaned Value records.
   - Preserve replay, conflict detection and indeterminate commit reconciliation.

4. **Native FHIR R5 representation**
   - Implement the approved Capture and CapturedContent Codings.
   - Reconstruct complete native AuditEvent instances with exact base64Binary payloads.
   - Implement approved attribution, observer and temporal mappings.
   - Implement the approved reference-first evidence contract within the authorised increment scope.
   - Preserve original timestamps on exact replay.

5. **Security**
   - Implement the approved AuditCompartment and AssuranceCompartment representation and model invariants.
   - Preserve source security markings independently.
   - Implement the approved native FHIR security-label mappings.
   - Respect the established assignment and verification contracts without prematurely implementing deferred distributed-service or production Themis integration.

6. **Persistence result**
   - Correct the public AuditPersistenceResult constructor to enforce the persisted-time invariant.

## Verification

Implement and execute the focused tests applicable to corrective Increment 1 under Kleio Test Plan revision 000.002.

Include actual PostgreSQL integration testing and independent FHIR R5 instance conformance validation.

Preserve applicable acceptance criteria, test identities and outstanding verification obligations.

Do not execute the entire 298-vector Test Plan or initiate the full deployed System Test programme.

## Scope exclusions

Do not implement:

- Increment 2 Satellite/Central cloning and refactoring.
- Mnemosyne persistence.
- HAPI JPA server capabilities.
- R2 search infrastructure.
- Deferred distributed-service, production Themis or HA integration capabilities.

## Completion

Return the corrective implementation as an uncommitted engineering candidate for Solution Architect inspection.

Provide a concise report covering:

- Implementation changes.
- Schema and model changes.
- Executed test commands and results.
- Unperformed verification and outstanding obligations.
- Any architectural or implementation blockers.

Do not stage, commit, push, merge, change branch, allocate a software release or commence Increment 2.

Proceed with implementation.
```

## Material Solution Architect follow-up

**Follow-up event timestamp:** Unresolved. The attributable system timestamp for this follow-up entering the interaction was not exposed; it is not inferred from a later clock reading.

**Attributable source:** Solution Architect response to the agent's question about `KLEIO-CONTEXT-0001.04` in this interaction.

**Direction (verbatim):**

> No additional native AuditEvent.entity.detail entry is required or authorised.
>
> CapturedContent may occupy position zero when it is the only detail generated from the current AuditParcel model.
>
> KLEIO-CONTEXT-0001.04 incorrectly assumes the existence of an additional native detail that the accepted model does not currently provide.
>
> Retain the architectural requirement to preserve native detail ordering wherever multiple legitimate details exist.
>
> Record the nonzero-position test case as blocked by a Test Plan applicability defect, not an implementation deficiency. Refer it for Test Plan correction.
>
> Do not introduce artificial event facts, additional model attributes or invented vocabulary to satisfy this vector.
>
> Complete the remaining authorised verification and return the corrective Increment 1 candidate for inspection.

**Application:** Generate only the single authorised `CapturedContent` detail at position zero from the current `AuditParcel`; preserve source/detail order when a future governed input contains multiple native details. No artificial preceding detail or new model attribute is introduced. Record the nonzero-position subcase of `KLEIO-CONTEXT-0001.04` as blocked by Test Plan 000.002 applicability defect, pending separately governed plan correction.

## Material Solution Architect follow-up — DDL and maintainability

**Follow-up event timestamp:** Unresolved. The attributable system timestamp for this follow-up entering the interaction was not exposed; it is not inferred from a later clock reading.

**Attributable source:** Solution Architect follow-up in this interaction concerning DDL conformance and corrective-increment maintainability.

**Direction (verbatim):**

> In addition to the previously identified documentation deficiencies, review the complete Kleio persistence DDL for architectural conformance.
>
> Specifically investigate:
>
> 1. Authority for the 16 MiB Content limit.
> 2. Rationale for SMALLINT ordinal constraints.
> 3. Consistency between duplicate timestamp representations.
> 4. Rationale for opaque JSON text representation of source security Codings.
> 5. Compatibility of mandatory Context-to-Value relationships with the accepted reference-only persistence contract.
> 6. Prevention of subsequent child-record insertion into an already established immutable AuditParcel.
> 7. Verification of existing schema compatibility when using IF NOT EXISTS.
>
> Distinguish deliberate engineering decisions, inherent technology constraints, deferred implementation obligations and unauthorised architectural constraints.
>
> Document all non-obvious schema decisions and their rationale.
>
> Do not introduce new architectural requirements or arbitrary operational limits.
>
> Return findings and corrections as part of the corrective Increment 1 implementation.

**Application:** Removed the unsupported 16 MiB cap and all `SMALLINT` child ordinals; no arbitrary maximum is imposed. Stored each `Instant` once as epoch-second/nanosecond fields. Source Coding snapshots use PostgreSQL `JSON` (syntax-validated, text-preserving) because the stored HAPI R5 wrapper is the exact Context-fingerprint input and may contain extensions. The mandatory Context/Value pair applies only to positively established inline records in this bounded Increment 1; unverified references remain unpersisted, and verified reference-only persistence is a conditional deferred contract requiring its exact-history evidence representation. Added a PostgreSQL guard preventing route/security/source-label children from being appended in later transactions, and DDL preflight/catalog validation that rejects incompatible legacy or partial schemas rather than relying on `IF NOT EXISTS`. The Test Plan requires a frozen safe size limit but supplies no authorised numeric value; the implementation retains only inherent JVM `byte[]` and PostgreSQL `BYTEA` constraints, and the missing candidate size policy remains an unresolved Test Plan obligation.

## Material Solution Architect follow-up — Content size policy

**Follow-up event timestamp:** Unresolved. The attributable system timestamp for this follow-up entering the interaction was not exposed; it is not inferred from a later clock reading.

**Attributable source:** Solution Architect response to the agent's question about the authorized Increment 1 inline Content size policy.

**Direction (verbatim):**

> No additional numeric Content size constraint is authorised for corrective Increment 1.
>
> Inherent JVM and PostgreSQL technology constraints apply. The existing architectural pass-by-reference policy remains unchanged.
>
> The absence of an authorised numeric boundary is not an implementation deficiency. Record the affected Test Plan vector as requiring applicability correction.
>
> Do not introduce arbitrary implementation limits or treat the absence of such limits as a missing architectural decision.
>
> Proceed with implementation and verification.

**Application:** No application, model or schema byte cap is imposed. Native JVM array and PostgreSQL `BYTEA` constraints remain. Report the Test Plan 000.002 Profile P size-freeze precondition as an applicability defect for `KLEIO-CONTEXT-0001.04`'s payload-storage observation; it is not an implementation deficiency or missing architectural decision. Existing reference-first authority is unchanged; unverified references remain unconfirmed, while exact-history reference persistence remains conditional on its governed verification evidence.

## Material Solution Architect follow-up and reaffirmation — Startup configuration

**Follow-up and reaffirmation timestamps:** Unresolved. The attributable system timestamps for these instructions entering the interaction were not exposed; they are not inferred from later clock readings.

**Attributable source:** Solution Architect follow-up and repeated real-time reaffirmation in this interaction concerning operational Content limits and module startup configuration.

**Direction (verbatim):**

> Where an operational constraint is desirable but no specific value is architecturally mandated, implement it as a startup configuration parameter rather than a hard-coded constant.
>
> Use the established module startup configuration convention: `<module_name>-startup.xml`.
>
> For Kleio inline Content size, the default shall impose no additional application-level limit. Inherent technology constraints and existing architectural pass-by-reference requirements continue to apply.
>
> Any configured limit must not silently truncate or discard mandatory audit evidence.
>
> Document the parameter, its default, units, validation and operational consequences.
>
> Do not introduce a fixed database constraint for a configurable operational limit.
>
> Proceed without further clarification unless a material architectural conflict is identified.

**Application:** Added `kleio/kleio-persistence/src/main/resources/kleio-persistence-startup.xml` with `maximumInlineContentBytes=0` bytes. The secure parser validates its version, non-negative integer, uniqueness and allowed elements at store construction; zero applies no additional application cap. A positive limit rejects a new oversized capture with explicit `DEFINITIVE_FAILURE/CONTENT_SIZE_LIMIT_EXCEEDED` before a write transaction; a read-only lookup may occur first to preserve exact retry behavior. An existing UUID is reconciled read-only, so a lowered operational limit cannot invalidate a prior exact commit. No content is truncated, discarded from the caller's parcel, converted to a reference, or written partially; the caller must handle the explicit failure under the mandatory audit policy. No fixed model or database size constraint is present. This later disposition supersedes the earlier size-precondition applicability concern: the candidate limit is frozen at the documented default zero. The `.04` nonzero-detail Test Plan defect remains separate.