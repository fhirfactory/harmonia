<!-- Copyright (c) 2026 Mark Hunter. SPDX-License-Identifier: GPL-3.0-or-later -->

# Backlog Item: BL-0015 — Kleio Initial Implementation

**Backlog Item ID:** BL-0015

**Backlog Item Revision:** 000.003

**Reconciled work specification for review** · Architecture 1.1.46 · Software 0.0.3 · No implementation authority

## Overview

### High-Level Synopsis of Effort

Deliver the first working path from significant point-in-time information to
an immutable Kleio FHIR R5 AuditEvent attesting to its capture. A producer must be able to determine whether
a mandatory capture actually committed.

### High-Level Synopsis of Activities

Extend Calliope safely, implement six Agent overloads across three input forms, protected Satellite delivery,
Central establishment and governed retrieval. Integrate Themis and complete the
BL-0014 K01 and K03 corrections before relying on those paths.

### High-Level Synopsis of Outcome

An authorised producer can submit evidence without knowing FHIR or transport internals.
A lost reply can be reconciled without duplicating history. A failed mandatory capture
withholds dependent normal work. Essential recovery retains its existing restricted path.

### High-Level Synopsis of Acceptance Criteria

Demonstrate exact evidence correspondence through failure, replay, concurrent submission,
HA promotion and recovery. Verify real host enforcement, Themis journal import and
separation from Echo. Supply exact-source solution-wide evidence.

## Context

[Architecture 1.1.46/001](../design/review/1.1.46/hcrl-1.1.46-001.pending.md)
DR-1–6 govern this revision. Preserve [000.002](BacklogItem-0015-Kleio-Initial-Implementation.v000.002.md)
and its evidence under the original scope. Before software reliance, bind the
continuing assignment and its report to this revision and the revised plan.
Reconcile actual Themis policies, consumers, providers, Echo and Kybernetes
participants and configuration under the [migration assessment](../design/evidence/1.1.46/001/after/ai-agent-reports/20261220T075237Z-dr6-migration.md).
Preserve release gates and the previous synthetic-use restrictions.

**Earlier scope.** Retain [revision 000.001](BacklogItem-0015-Kleio-Initial-Implementation.v000.001.md) as the historical specification. Increment 1 remains an unaccepted engineering candidate.
[Architecture 1.1.44/001](../design/register/1.1.44/hcrl-1.1.44-001.complete.md)
establishes the additional whole-parcel security attribute and Context and Value
contract, vocabulary and assignment rules. Apply the [Kleio Test Plan
000.003](../testing/plans/kleio-test-plan.v000.003.md). Use the authorised software
assignment only after architectural closure.
Keep every AC-1–13 obligation below. AC-14 adds evidence to AC-1, 2 and 5–7.

Starting inputs include [Architecture 1.1.43](../design/register/1.1.43/hcrl-1.1.43-001.complete.md) and [restricted software 0.0.2](../design/register/software-0.0.2/hcrl-software-0.0.2-001.complete.md#dr-9)
(`software/v0.0.2`, `e63dc3b31d98bf796a0e14d120bf6b297383980a`).
[Source review and readiness](../design/evidence/1.1.43/001/after/bl-0015-architecture-review.md) cover `57ebcbdb8e02d57c4c24133886cf323cdd648884`
on `feature/BL-0015-Kleio-Implementation`. At that baseline Kleio had three empty child modules.
Echo provides distributed engineering examples. Its admission acknowledgement
precedes durable commit. Themis provides a boolean capture port and protected journal.
Kybernetes provides control and observation paths with open defects.

The [Solution Architect refinements](../design/evidence/1.1.43/001/before/ai-agent-tasks/20261217T041148Z-bl-0015-agent-instructions.md)
govern the invocation contract. They replace
the signature limit in §4 and specify configuration and priority selection for
the agreed [Draft 004](../design/evidence/1.1.43/001/before/review-inputs/DRP-Kleio-Audit-Agent-and-Satellite.Draft.000.004.md) concept.

[HCRL 1.1.43/001](../design/register/1.1.43/hcrl-1.1.43-001.complete.md) closes the
architectural review against [1.1.42](../design/register/1.1.42/hcrl-1.1.42-001.complete.md).
The [Solution Architect dispositions](../design/evidence/1.1.43/001/before/ai-agent-tasks/20261217T045321Z-bl-0015-incorporation.md)
and [exact acceptance](../design/evidence/1.1.43/001/before/ai-agent-tasks/20261217T062630Z-bl-0015-architecture-closure.md)
resolve the questions in the [candidate review](../design/evidence/1.1.43/001/after/architecture-candidate/inspection.md)
within the scope of DR-1–4. DR-5 accepts preparation evidence only.

- DR-1 governs the parcel and all eight Agent refinements in AC-1–4.
  The formal canonical names of the two DataObjects remain unresolved.
- Qualified DR-2 and DR-3 govern AC-5–7. Preserve the distinction between an
  applicable audited identity, origin and capture authority. FHIR R5 AuditEvent
  attests to point-in-time capture without requiring an audited human or
  interpretation of contained domain semantics.
- DR-4 governs AC-8–11. Kleio owns authoritative capture, Themis eligibility
  and Kybernetes operational recovery. BL-0014 K01 and K03 remain due at
  0.0.3 before reliance. AC-12–13 and all software assurance gates remain open.

The deferred ArchiMate presentation, view organisation and navigability review
is separate from BL-0015 and does not block this architectural baseline.
[Release verification](../design/evidence/1.1.43/001/after/release-1.1.43/validation.json)
covers architecture only.

Use the [roadmap](../implementation/harmonia-software-delivery-roadmap.md) target 0.0.3 subject to software release classification confirmation.
A separate assignment must identify this revision, the applicable
[BL-0014 revision 000.001](../backlog/BacklogItem-0014-Kybernetes-Corrections-and-Integrated-Assurance.v000.001.md) work and source. Link future Task, Reports, HCRL and release
when available. Acceptance applies to the integrated solution.

Retain all software DR-9 restrictions, isolated synthetic activity, independent containment
and [K01–K13 owners, conditions and deadlines](../design/evidence/software-0.0.2/001/after/kybernetes-outstanding-issues.md). No production deployment, clinical
effects or assumed recovery, host permission or writer safety. Address any other defect
before first reliance and escalate material expansion. Exclude wholesale Kybernetes
remediation, the 0.0.4 integrated campaign, 0.0.7 Audit Viewer, general export, assurance,
workflow, Mneme/Mnemosyne and Petasos implementation. Preserve those owners' obligations.
No new general journal, shared broker transaction, PDP, control service or transport
framework is required.

## Associated Requirements

| Authority | Scope |
| --- | --- |
| [Mandatory Audit Contribution](../continuum/strategy/capability/c9876be3523c4c82bb7cead743139ff4.md) and [Immutable AuditEvent Record Management](../continuum/strategy/capability/70e9f760ebd34045b8dd92f31fb8a00b.md) | Source-proximate evidence, actor and context, sensitive evidence protection, visible failure, append-only history, independent read tracking and recoverability. |
| [Kleio](../continuum/application/application-component/fefda110e2274884ad58906733606efd.md#foundational-kleio-capture), [construction](../continuum/motivation/constraint/1aa42a9aa5a644bc9072522e0a123352.md), [immutable events](../continuum/motivation/constraint/21eb20cdc600411cb71fbfe2abce4dbe.md), [linked corrections](../continuum/motivation/requirement/ddaa9bff2b684af7a6ad18fe4f2da8ad.md) and [1.1.29](../design/register/1.1.29/hcrl-1.1.29-001.complete.md#dr-4) | Authoritative native representation, reference-first longitudinal evidence, retention, direct owned PostgreSQL HA store and independent durable-work outcomes. |
| [AX-07](../continuum/motivation/principle/architectural-axiom/5de2ae2c3b794c2d9f3a14efd51d564f.md), [fail closed](../continuum/motivation/constraint/6c5d5f1d872642f2b7770248d4e1e1f4.md), [Themis DR-11](../design/register/software-0.0.0/hcrl-software-0.0.0-001.complete.md#dr-11-qualified-acceptance) | Themis governs every operation. Mandatory Kleio authority is independent of the audited actor. Preserve essential journal limits and exact eligibility evidence. Follow [Themis reconciliation](../continuum/application/application-component/899d34ec491948b68aad09e507dea6d1.md#themis-kleio-reconciliation) for Q3. |
| [InformationRepresentation](../continuum/application/data-object/b9891b88150840ada3daefdec6f26c35.md), [1.1.25](../design/register/1.1.25/hcrl-1.1.25-001.complete.md#dr-4) and [Calliope-Models](../continuum/application/application-component/466ad8f75a954c0581b5bba090443849.md#calliope-audit-parcel) | Preserve existing IU and Topic guarantees. Apply the [Agent contract](../continuum/application/application-component/fefda110e2274884ad58906733606efd.md#kleio-agent-contract), [AuditParcel](../continuum/application/data-object/fe1004a41192482bbf2bc1e2d2e505eb.md) and [AuditParcelContent](../continuum/application/data-object/17b8c41c04234f4c834de1fa6fce4591.md). |
| [Controlled Service Recovery](../continuum/strategy/capability/ab05af1086b44ee3a866ff1beff76a5a.md), [software DR-7–11](../design/register/software-0.0.2/hcrl-software-0.0.2-001.complete.md#dr-7), [Logging privacy](../design/register/1.1.41/hcrl-1.1.41-001.complete.md#dr-4) and [Echo](../design/register/software-0.0.1/hcrl-software-0.0.1-001.complete.md#dr-6) | Distinct processing permission, security authority, durable outcomes, automatic clearance, protected Audit and zero-PHI diagnostics. |

## Expected / Associated Activity

### Correct Increment 1 before advancing

1. Consult the [original software Report](../design/evidence/software-0.0.3/001/after/ai-agent-reports/UNRESOLVED-bl-0015-increment-1-report.md).
   Preserve formal provenance under applicable software governance. Superseded
   candidate code may be replaced within an authorised correction. Resolve missing
   software event times in software-0.0.3/001.
   Move AuditParcel from information.audit to information.entity alongside
   InformationUnit. Keep AuditParcelContent and sealed InformationRepresentation
   in entity.datatypes. Require immutable parcel SecurityMetadata in addition to
   distinct source markings. Update Calliope tests, AuditEventStore,
   AuditPersistenceResult, AuditEventMapper, PostgreSqlAuditEventStore and
   their tests together. Reject a COMMITTED result without matching persisted
   parcel and persistence time in the public canonical constructor and factory.
2. Retain useful store contracts, transaction, replay and unknown-commit handling.
   Define bounded owner-only schema and DAO access for relational Context and
   immutable BYTEA Value. Preserve versioned identities, ordered repeated hops,
   optional classification, compartment associations, complete metadata, native
   positions and bindings. Protect every row. Retain a single local payload,
   validate reconstructed R5 detail and evidence, and preserve reference-first
   rules. Reject unverified references without writing. Record database time
   semantics and safe size limits. Exclude migration of prior evidence.
   Apply the [Calliope vocabulary](../design/evidence/1.1.44/001/after/bound/vocabulary.md)
   exactly. Preserve the verified Device identity, detector,
   capture and recording instants. Verify each historical binding or retain
   required exact bytes. Independently validate reconstructed R5 instances.
   Enforce Agent assignment and Central verification under Themis at their
   assigned increments. Preserve bound markings through Satellite and import.
   Test the model and persistence boundaries with controlled facts first.
3. Stop after focused synthetic model, mapper and real PostgreSQL tests including
   predecessor regressions. Supply a source-only patch, Task, Report, scoped
   vector results and K13 attribution. Preserve the distinction from deployed
   authority, HA and acceptance. No Echo cloning, delivery, filtering, queueing,
   integration campaign or Increment 2 in this correction.

### Subsequent programme under separate assignments

Preserve the original programme below, including already started model work.
Reconcile its contracts with the correction before relying on them.

1. **Prepare contracts and verification.** Bind the actual operation and
   authenticated producer to the governed capture rule. Identify trusted sources
   of exact-revision and IU-less facts, including classification. Verify each
   scope against the release vocabulary, local adjudication and provider checks.
   Specify the R5 field mapping and protected Q3 receipt under DR-2–4. Document interoperable bytes,
   limits, trust, timestamp precision, outcomes, HA and restart semantics with examples.
   Maintain a Kleio Test Plan under `enterprise-architecture/testing/plans/` and link it
   from the System plan. Bind cases and vectors before execution using the
   [test convention](../governance/test-identification.md). Preserve predecessor case IDs.
2. **Implement the common model.** Calliope owns immutable AuditParcel and
   AuditParcelContent extending InformationRepresentation. Keep validation,
   defensive copies, controlled subclassing and symmetric value equality. Reuse
   SoftwareComponentInstanceReference, Topic, ContainerMetadata, ContentMetadata and
   Content. No IU or HarmoniaCoreObject requirement for the parcel or event.
   Preserve native bytes and evidence context, including referenced source state.
3. <a id="agent-api"></a>**Configure each Agent and expose six overloads.**
   At instantiation the Audit Agent obtains the configuration for its component
   or module, including `AuditPriority defaultPriority` and
   `AuditLevelAssignment granularityThreshold`. The agreed `AuditAgent` signatures
   preserve the three source forms and append the capture instructions.

   ```java
   AuditCaptureOutcome auditContent(
       SoftwareComponentInstanceReference me,
       InformationUnit informationUnit,
       AuditGranularity granularity, AuditPriority priority);
   AuditCaptureOutcome auditContent(
       SoftwareComponentInstanceReference me,
       InformationUnit informationUnit,
       AuditGranularity granularity);

   AuditCaptureOutcome auditContent(
       SoftwareComponentInstanceReference me,
       ContainerMetadata containerInfo,
       ContentMetadata contentInfo,
       String data,
       AuditGranularity granularity, AuditPriority priority);
   AuditCaptureOutcome auditContent(
       SoftwareComponentInstanceReference me,
       ContainerMetadata containerInfo,
       ContentMetadata contentInfo,
       String data,
       AuditGranularity granularity);

   AuditCaptureOutcome auditContent(
       SoftwareComponentInstanceReference me,
       ContainerMetadata containerInfo,
       ContentMetadata contentInfo,
       String data,
       Topic classification,
       AuditGranularity granularity, AuditPriority priority);
   AuditCaptureOutcome auditContent(
       SoftwareComponentInstanceReference me,
       ContainerMetadata containerInfo,
       ContentMetadata contentInfo,
       String data,
       Topic classification,
       AuditGranularity granularity);
   ```

   Every call declares its `AuditGranularity`. The explicit priority replaces
   the configured default in either direction for that call alone. The convenience
   overload uses the component-wide default. Enforce governed mandatory capture
   regardless of either value. Themis's `MandatoryAuditCapture` always requires
   mandatory treatment. Priority and granularity stay outside AuditParcel.

   For an authorised optional invocation, compare its granularity with the
   configured threshold. Both `AuditGranularity` and `AuditLevelAssignment` use
   `VERY_FINE`, `FINE`, `NORMAL`, `COARSE`, `ANECDOTAL` in decreasing resolution.
   Include the threshold and coarser levels. A finer optional call is a filtered
   no-op with no submission, persistence, failure or durable confirmation.
   See the [threshold matrix](../design/evidence/1.1.43/001/after/bl-0015-architecture-review.md#instructions).

   | Effective AuditPriority | Dispatch |
   | --- | --- |
   | MANDATORY | Bypass granularity filtering, best-effort loss and deferred batching. Enforce Themis and wait synchronously within bounds for authoritative durable confirmation. |
   | HIGH | Expedite eligible work without waiting behind local MEDIUM or LOW batches. |
   | MEDIUM | Apply configured ordinary dispatch, including permitted batching or streaming. |
   | LOW | Allow bounded buffering, deferred dispatch, batching or streaming under policy. |

4. **Deliver and establish.** The host authenticates the origin. The Agent validates
   classification, applies governed instructions and delegates only eligible captures
   with their original time, stable identity and content to the local Satellite. Use native authenticated
   and encrypted JGroups, bounded dispatch, protected replies and controlled resend.
   Follow the [Echo comparison](../design/evidence/1.1.43/001/after/bl-0015-architecture-review.md) for machinery. Keep the common capture path free of
   FHIR libraries. Central validates independently, constructs the [native R5 AuditEvent](../continuum/application/application-component/fefda110e2274884ad58906733606efd.md#kleio-point-in-time),
   commits, reconciles and provides separately governed retrieval. Keep database and
   FHIR dependencies behind Kleio boundaries. Preserve one logical store on the core pair.
5. **Integrate and reconcile consumers.** Compose the existing Themis Central
   `MandatoryAuditCapture` and journal paths with Kleio. Reconcile repository, Bootstrap,
   Passport and Role assignment callers. Themis Central reconciles pending
   operations and owns eligibility. Kleio validates import and owns authoritative
   capture. Kybernetes alone clears operational causes and grants processing
   permission. Verify the operational failure handoff before reliance under K10.
   Apply K01/K03 with the Kybernetes and Themis
   owners. Follow [affected dependencies](../design/evidence/1.1.43/001/after/bl-0015-architecture-review.md#recovery) through host assembly, observation
   and recovery, policy dictionaries, service providers, codecs, SQL, configurations,
   fixtures, Python participants and tests. Preserve acyclic dependencies and update
   affected pre-1.0 consumers together.
6. **Deliver runnable evidence.** Supply deployment/configuration examples, start,
   stop, failure, restart, schema and recovery guidance, module README and educational
   documentation. Exercise standalone JVM, WildFly and Python participation against
   actual dependencies. Preserve Paradeigma as a simulation leaf. Report any unsupported
   path and obtain disposition before substituting a new boundary or carrying a gap.

## Expected Outcomes

A deployable synthetic engineering candidate, a reusable Calliope model and narrow
capture API, protected delivery and retrieval, and immutable evidence correlated to
source and durable outcomes. Themis can reconcile pending eligibility and journal
imports. Kybernetes can verify cause-specific recovery and hosts enforce permission
for the actual operation. The maintained plan and candidate reports trace each result
to the source, criterion and executable evidence.

## Acceptance Criteria

Apply these additional requirements to the identified rows. Retain every
other observation and release deadline.

* AC-3–5 and AC-10–11 require independent Agent and Central decisions under
  [AX-07](../continuum/motivation/principle/architectural-axiom/5de2ae2c3b794c2d9f3a14efd51d564f.md#kleio-mandatory-capture-authority).
  Prove mandatory obligation, functional unavailability, continued denial,
  complete security binding, protected atomic Context and restoration.
* AC-4/7/13 require [temporal and capacity conformance](../continuum/strategy/capability/feature/f06a153cf7624c2c99a304a9591da7fb.md#temporal-contract).
  Demonstrate external settings, bounded streams, direct admission, aggregate
  HA capacity, safe recovery, fairness and observed deadlines under load.
* AC-5/8/9 require [complete item enforcement](../continuum/application/application-component/899d34ec491948b68aad09e507dea6d1.md#registered-interaction-context),
  inverse submission and import grants, unchanged earlier policy scope and
  [historical binding and reconciliation](../continuum/application/application-component/fefda110e2274884ad58906733606efd.md#journal-import).

| Criterion | Observable result | Verification / expected evidence |
| --- | --- | --- |
| AC-1 · Model | One stable UUID identifier, original timeCaptured, Kleio-only timePersisted required on establishment, origin, integer-sequenced routing, optional classification Topic and one information value. Full case-sensitive solution, versioned Topic entries and instance UUID survive. Repeated hops are legal. The established route ends with the committing Kleio instance. | Round-trip unordered input, repeated components, duplicate keys, version-only differences, invalid origins, mutation and hash-set tests. Exercise base/subtype equality both ways, existing IU builders, single representation, revision and new-IU transformation rules. |
| AC-2 · Evidence | String auditChecksum covers actual Content bytes only. Verify resolved historical bytes for references. Preserve necessary identity, version, provenance and temporal context. Prefer reliable historical reference, retain necessary evidence only where historical resolution cannot be guaranteed. | Pin cross-language text, binary and reference vectors. Vary encoding, metadata, locator and bytes independently. Verify changed live target, inaccessible historical version, mismatches and malformed or oversized input cannot falsely confirm. No automatic whole-IU copy. |
| AC-3 · Agent | All six overloads require granularity. Each Agent obtains its own configuration on instantiation. Priority defaults only on omission. Explicit priority can raise or lower urgency for a single call. Governed mandatory capture always prevails. | Exercise all pairs with differently configured modules. Compare omitted with explicit default, test both override directions and repeat after override. Compare explicit LOW under a MANDATORY default with and without a governed obligation. Cross all five thresholds with all five granularities. Prove optional FINE under COARSE is a no-op even at HIGH, and COARSE and ANECDOTAL qualify. Check no dispatch, event, failure or recovery credit for filtering. Check that neither the model nor the serialised AuditParcel adds instruction fields. |
| AC-4 · Delivery | MANDATORY bypasses the threshold and waits synchronously within bounds for authoritative confirmation without deferred batching or best-effort loss. HIGH bypasses local MEDIUM/LOW backlog. MEDIUM uses configured dispatch and LOW may defer within bounds. Preserve individual identities and outcomes under batching, streaming, retry and shutdown. | Exercise explicit, default and policy-required MANDATORY below threshold. Use a live protected cluster with concurrent senders, saturation, split, rejoin, late or forged replies, mixed batch results and unavailable Central. Demonstrate bounded resource use, explicit overflow and no silent loss. Neither local admission nor transport ACK confirms persistence. |
| AC-5 · Security | Enforce Themis policy and AX-07. Use one FORWARD purpose for submission and retry. Independently govern journal import under FORWARD. Check establishment and receipt within the interaction. Govern historical access and disclosure separately. Distinguish any audited identity, the authenticated originating component and capture authority. Withhold progression on unknown obligations or unverified required facts. Intrinsic authority applies only to mandatory capture. Membership, priority and asserted identity confer no grant. Preserve filtered, denied, pending, failed, indeterminate and confirmed outcomes separately. | Show a permitted system observation without an audited human, rejection of substituted identities or missing required attribution, exact IU revision and trusted IU-less facts. Test mandatory denial, attempted downgrade, spoofed origin, absent, extracted, matching and conflicting Topic, missing facts and uncertain policy. Require real policy and host evidence for allowed and denied operations, expired/revoked service credentials, wrong scope, authorised member without operation permission, denied subject action still captured, and cross-store denial. Verify no recursive authorisation/capture loop. |
| AC-6 · Native history | Central persists a valid FHIR R5 AuditEvent attesting to point-in-time capture. Preserve native content, semantics and lineage without requiring domain interpretation or inventing actions, actors, times or outcomes. Reject in-place mutation. Link corrections as new events. Enforce retention and separate read authority with independent access history. | Validate R5 capture coding, agent, source observer, recorded time and applicable context for IU, raw configuration and denied-action examples. Round-trip opaque content with no subject action, person, time or outcome. Recover the exact evidence after restart. Check references and supporting bytes, unverifiable required facts, unauthorised access and direct update denial. Reading creates no recursive AuditEvent. No ordering or causality inferred from clock skew. |
| AC-7 · Durable result | Only authenticated confirmation of an exact durable assertion succeeds. Exact retries preserve the original event, route and times in storage. Return a minimal verifiable receipt binding UUID, exact assertion, authoritative outcome and original persistence time. Reconcile by exact resubmission without status enquiry. A changed assertion under the same identifier cannot overwrite or claim that event. Unknown commit stays indeterminate until reconciled. | Race two Centrals, lose replies before and after commit, restart and promote a verified writer. Compare authoritative records, receipt, persisted time semantics and host effects. Include same checksum with changed metadata or actor. Show one event for exact retry, no blind mutation retry and no normal progress on uncertain capture. Distinguish required capture unavailable (Harmonia DOWN) from established HA pair loss (SYSTEM_HALT). |
| AC-8 · Themis | Only a verified Kleio Central durable acknowledgement bound to assertion, occurrence, operation ID and applicable revision returns true, including for Bootstrap. Verify operation and revision via exact assertion correspondence without requiring additional receipt fields. Themis Central retains richer status, reconciles pending operations and atomically persists eligibility. Existing revocation and committed effects survive unconfirmed completion. | Exercise repository, Bootstrap, Passport and Role paths, lost receipt, wrong assertion, occurrence, operation or revision, crash, failover and concurrent Central restart. Only eligible authority becomes EFFECTIVE. Prove COMMITTED remains ineligible, previous eligible authority is preserved where allowed, later commits are blocked and exact confirmation advances eligibility once. |
| AC-9 · Journal | Only essential Themis bootstrap/recovery can use protected independent journal custody. Themis supplies protected source attribution. Kleio validates and reconciles import by UUID, preserving original component, event and capture times, applicable actor, context and recorded outcome separately from import. Custody cannot qualify a revision. | Interrupt PostgreSQL and Kleio together. Exercise capacity, tamper, incomplete attribution, replay after live submission, duplicate and failed import. Keep unverifiable origins and times unconfirmed. Verify source retention, access denial to unrelated callers and one event and eligibility transition on repeated valid import. Require separate Kybernetes clearance. |
| AC-10 · K01 | Before reliance, Kybernetes with Themis and Kleio binds each original cause, affected function, scope, starting decision and actual outcome through clearance commit. Demonstrate any shared failure domain. Clear automatically only after every cause resolves. | BL-0013 AC-4/9, KYBERNETES-AUTH-0002 and KYBERNETES-RECOVERY-0001 with all applicable vectors. Reject unrelated successes, heartbeat alone, missing, false, thrown, delayed, stale, conflicting, expired-during-probe and reasserted evidence, concurrent causes and operator bypass. Separate capture, journal reconciliation, clearance, fresh grant and observed resumption. |
| AC-11 · K03 | Before restricted use, Themis and Kybernetes bind actual operations to current identity, designation, scope, host permission and host-local Themis Satellite authority. Preserve the restricted Bootstrap Role, 13 Kybernetes contexts, four registered types, ACCESS/CHANGE and inert SYSTEM_HALT_REPORT. | BL-0013 AC-4/8/11, KYBERNETES-BOOT-0002 and KYBERNETES-AUTH-0001 with all applicable vectors. Under HOLD_GLOBAL and SYSTEM_HALT prove denial of routine management, each missing gate, expiry, revocation, integrity failure and shutdown. Show designated policy, Passport, heartbeat, integrity, diagnostic and recovery work within its scope, including independent bootstrap/recovery without PostgreSQL, Mneme/Mnemosyne, Kleio or synchronous Echo. |
| AC-12 · System | At 0.0.3 demonstrate THEMIS-AUDIT-0003 (TF-SY02) and LOGGING-SYSTEM-0003 with real deployed peers. Echo diagnostics remain separate and PHI-safe. | Link seed occurrences, events, mutation/ACK timeline, import and recovery to independent permitted LogEvent observations. No clinical payload, locator, arbitrary rendering, raw exception or new Echo correlation field. Missing deployed prerequisites need specific Solution Architect approval before closure to carry either case to 0.0.4. |
| AC-13 · K12/K13 | Exact solution candidate passes applicable component, unit, solution regression, integration, live distributed, interoperability and architecture/Guide checks. Every run from 0.0.3 has complete attribution. | Retain per-case/vector results, commands, versions, full source and effective configuration inventories, environment, timing, faults and effects without PHI or secrets. Show JVM, WildFly and Python byte/outcome correspondence and live participation. Check ownership, dependency isolation, educational class, method and field documentation, failure paths and decomposition. Review Java files over 500 lines for decomposition or explicit Solution Architect exception. Record limitations and unsupported conditions. |
| AC-14 · Context and Value | All consumers preserve the eighth attribute, exact assertion and native R5 evidence. One atomic owner commit binds relational selectors to verified historical evidence or one decoded local Value. No orphan, substituted evidence, disclosure by locator or false confirmation. | Run KLEIO-CONTEXT-0001 including all binding subcases and applicable predecessor tests. Show compilation and consumer regression, independent byte and resource validation, metadata-only access, conflict, rollback, replay, child immutability and denial evidence. Retain full integrated gates. |

Apply [Software Praxis](../governance/software-development-praxis.md), the [Implementation Guide](../implementation/Harmonia-Implementation-Guide-Philosophy.md), [System 000.003](../testing/plans/system-test-plan.md#integrated-paradeigma-gate),
[Themis 000.002](../testing/plans/themis-test-plan.md#themis-audit-0003),
[Logging 000.007](../testing/plans/logging-test-plan.md) and
[Kybernetes 000.004](../testing/plans/kybernetes-test-plan.v000.004.md).
Retain case and vector evidence in the corresponding software iteration. Use bounded
commands and distinguish PASS, FAIL, TIMEOUT, STALLED, UNRESOLVED and unexecuted work.
Obtain explicit Solution Architect treatment for every required gap. Repeat K12 at
0.0.4 with all K01–K11 witnesses, CP-1–3, THEMIS-RECOV-0004, LOGGING-SYSTEM-0002
and any expressly carried cases in maintained Paradeigma before progression to 0.0.5.
Preserve LOGGING-SYSTEM-0001 and all consumer-specific prerequisites.
