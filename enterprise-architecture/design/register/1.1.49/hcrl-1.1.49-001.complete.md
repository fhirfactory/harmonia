<!-- Copyright (c) 2026 Mark Hunter. SPDX-License-Identifier: GPL-3.0-or-later -->

| Decision Review | Subject | Solution Architect Disposition | Comment |
| --- | --- | --- | --- |
| [DR-1](#dr-1) | Mandatory Role | ACCEPT | Preserve reference tuple |
| [DR-2](#dr-2) | State representation | ACCEPT | Explicit DR-12 clarification |
| [DR-3](#dr-3) | Common resource ownership | ACCEPT | Preserve Mechane specialisation |
| [DR-4](#dr-4) | Lifecycle and Calliope dependency exception | ACCEPT | Production annotations and test-only CDI |
| [DR-5](#dr-5) | Plant views and accountability | ACCEPT | Downstream only |
| [DR-6](#dr-6) | Bounded Minutiae | ACCEPT WITH QUALIFICATION | Provenance and navigation |

# HCRL · BL-0016 Increment 2 · Architecture 1.1.49/001

**Complete · iteration 001.** Architecture 1.1.48 → 1.1.49.
The Solution Architect [dispositioned all six reviews and authorised application](../../evidence/1.1.49/001/before/ai-agent-tasks/unresolved-architecture-149-application.md).
Each disposition below preserves the issued text. The reviewed proposals remain at Git
`9e7d597e0b4b7cba14e960dc5c1d80c9f7d198d4` at the original pending review path and in the
[reconciliation](../../evidence/1.1.49/001/after/increment-2-reconciliation.md).
That commit is the clean application input on `feature/BL-0016-Mechane-Foundation`.
Its canonical and governance sources match [Architecture 1.1.48](../../register/1.1.48/hcrl-1.1.48-001.complete.md)
at `23065613a01afa858908926723505eb9e1c043af`.

The [Calliope boundary](../../../continuum/application/application-component/466ad8f75a954c0581b5bba090443849.md#mechane-foundation)
incorporates DR-1–5 with retained source attribution. [BL-0016 revision 000.003](../../../backlog/BacklogItem-0016-Mechane-Foundation.v000.003.md)
carries the architecture into prospective planning. Revision 000.002 remains the original assignment basis.
The [software review](../../review/software-0.0.4/hcrl-software-0.0.4-001.pending.md)
remains pending, including all Increment 1 and 2 decisions, predecessor sequencing, Kleio
and Paradeigma obligations. No engineering proposal is accepted by implication.

The expected-current patch operation advanced 1.1.48 once. Both XML copies match.
[Comparison](../../evidence/1.1.49/001/after/verification/correspondence.txt)
establishes unchanged model content outside Calliope and the release value, including
catalogues, views and identifiers. The [projection](../../evidence/1.1.49/001/after/verification/projection.json)
passed schema, navigation, containment and references. The same 19 unresolved
information classifications remain. No Archi transport or navigation restructuring.

**Publication and verification.** The [ArchiMate XML](../../archimate/published/1.1.49/Harmonia-Architecture.xml),
[reader](../../../documentation/continuum-manifest/published/1.1.49/continuum.html)
and [narrative](../../../documentation/continuum-rad/published/1.1.49/continuum-rad.pdf)
were generated from the same 1.1.49 source. Release staleness checks,
[3,215 local links](../../evidence/1.1.49/001/after/verification/links.json),
browser DOM smoke and [no-edit comparison](../../evidence/1.1.49/001/after/verification/no-edit.json)
passed. [Twenty outputs](../../evidence/1.1.49/001/after/verification/independent-outputs.sha256)
matched independent regeneration byte for byte. [All 105 tooling tests](../../evidence/1.1.49/001/after/verification/isolated-tests.txt)
passed in nine bounded groups in a copy of the isolated tree. The [PDF and HTML checks](../../evidence/1.1.49/001/after/verification/publication.txt)
cover all five substantive changes. The PDF retains the predecessor's counts of 32 overfull
and 4,459 underfull horizontal boxes. Only the affected pages were visually sampled.

**Confirmation and completion.** The Solution Architect [confirmed the exact result](../../evidence/1.1.49/001/before/final-confirmation.md)
identified by the [incorporated hashes](../../evidence/1.1.49/001/after/verification/incorporated.sha256)
and [preserved pending HCRL](../../review/1.1.49/hcrl-1.1.49-001.pending.md)
under Review Praxis §6. The [application and publication Report](../../evidence/1.1.49/001/after/ai-agent-reports/20261225T093711Z-architecture-149-application.md)
records the working-tree result. No further release allocation or Git transition.

**Serial verification qualification.** Both [serial executions](../../evidence/1.1.49/001/after/verification/serial-results.txt)
ended in TIMEOUT during unittest discovery execution. No substantive test failure,
output discrepancy or validation failure was observed. The Solution Architect accepted
the completed equivalent checks above solely for these timeouts in 1.1.49/001.
Neither timeout is a PASS. The exception establishes no precedent.

<a id="dr-1"></a>
## DR-1 · Mandatory Role

**Solution Architect · ACCEPT**

Accept mandatory immutable Role Topic as a distinct SoftwareComponent attribute.

Preserve reference-derived Concept, canonical instance identity and existing authorisation semantics. Reject incomplete Concept or Role specifications.

Solution namespace sourcing remains an engineering question.

**Application.** The component now requires both Topics and fixes them at initialisation. The existing versioned instance reference and enforcement boundaries are unchanged. BL-0016 AC-4 carries this distinction.

<a id="dr-2"></a>
## DR-2 · State representation

**Solution Architect · ACCEPT**

Accept OperationalState as a public Java record, superseding the exact class representation specified in Architecture 1.1.48 DR-12.

Preserve attribute names, types, all seven operational statuses and DR-13 semantics.

Status is mandatory and non-null. Reason and description are optional.

**Application.** The Calliope record replaces only the prior class form. The three named components, seven values, ownership, observation, permission and progression rules are preserved in the boundary and AC-6.

<a id="dr-3"></a>
## DR-3 · Common resource ownership

**Solution Architect · ACCEPT**

Accept common SoftwareComponent ownership of stable protected operational state and configuration resources.

Installed configuration objects are immutable snapshots. Dynamic configuration is explicitly opt-in, serialised and prohibited once termination commences.

Failed application retains the previous installed configuration without implying successful restoration of effective operational behaviour.

Preserve DR-19 specialised configuration and ProcessingPlant file ownership responsibilities.

Concurrency mechanisms and timeout values remain engineering decisions.

**Application.** The common base now owns stable resources and requires whole immutable configuration snapshots. Serialised opt-in change, failure handling and termination preserve DR-19. No lock or timeout choice was made normative.

<a id="dr-4"></a>
## DR-4 · Lifecycle and Calliope dependency exception

**Solution Architect · ACCEPT**

Accept the narrowly scoped Calliope dependency exception for production Jakarta lifecycle annotations and test-scoped CDI execution.

No production CDI implementation, operational framework or Mechane dependency is authorised.

Preserve common lifecycle responsibilities and specialised deferred readiness.

Actual CDI execution is required to establish CDI lifecycle integration evidence.

CDI-driven child creation and parent association establishment remain deferred.

**Application.** The [Calliope dependency rule](../../../../AGENTS.md#2-system-taxonomy--module-hierarchy) permits only the two lifecycle annotations in production under this exception. Common lifecycle responsibilities and deferred readiness are explicit. BL-0016 retains SC-30 and SC-31 for actual CDI evidence. No POM or implementation was changed.

<a id="dr-5"></a>
## DR-5 · Plant views and accountability

**Solution Architect · ACCEPT**

Accept the downstream ProcessingPlant operational registry, component identity and delivery accountability refinements.

Preserve the governing architectural principle:

**Aggregate communications infrastructure, not operational availability or delivery accountability.**

Preserve component-level and ProcessingPlant-level publication and subscription distinctions and downstream outcome-test scenarios MC-01–06.

Do not select distributed routing, acknowledgement, retry or recovery mechanisms through this review.

These remain downstream commitments, outside Increment 2 implementation scope.

**Application.** The plant indexes the same resources by instance independently of containment. The host cannot stand in for a component. [MC-01–06](../../../testing/plans/calliope-test-plan.v000.001.md#downstream) remain downstream. No registry key semantics or delivery protocol was selected.

<a id="dr-6"></a>
## DR-6 · Bounded Minutiae

**Solution Architect · ACCEPT WITH QUALIFICATION**

Accept the bounded provenance exception for the unavailable instruction-entry timestamp and associated filename prefix.

Preserve the original Task and Report, record the unavailable information as UNRESOLVED and retain the actual Report emission timestamp.

Do not fabricate or retrospectively infer timestamps.

This exception is specific to this assignment and establishes no general precedent.

The four existing Increment 1 timestamp-format failures remain separate software governance matters.

Minutiae-Accepted: Yes.

**Application.** The [original design Task](../../evidence/1.1.49/001/before/ai-agent-tasks/unresolved-bl-0016-increment-2-design.md)
and [design Report](../../evidence/1.1.49/001/after/ai-agent-reports/20261223T093723Z-bl-0016-increment-2-design.md)
remain byte-identical. The original Task issuance and prefix remain UNRESOLVED. The design Report retains its actual emission event, 2026-12-23T09:37:23.140431Z.
The [separate application exception](../../evidence/1.1.49/001/before/application-provenance-disposition.md)
covers only the application Task's UNRESOLVED instruction-entry time and filename prefix.
Neither exception supplies a precedent or waives the four software formatting failures.
