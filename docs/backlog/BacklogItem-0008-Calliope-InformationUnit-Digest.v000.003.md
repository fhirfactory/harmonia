<!-- Copyright (c) 2026 Mark Hunter. SPDX-License-Identifier: GPL-3.0-or-later -->

# Backlog Item: BL-0008 — Calliope InformationUnit Digest

**Backlog Item ID** · BL-0008

**Backlog Item Revision** · 000.003

**Standing** · Independent review candidate for Solution Architect assessment. Implementation requires a separate assignment.

## Overview

### High-Level Synopsis of Effort

Expose selected information characteristics on a Calliope InformationUnit (IU) through `InformationUnitDigest` and provide a companion `InformationUnitDigestMask` for reusable selection.

### High-Level Synopsis of Activities

Integrate the immutable Digest with IU construction and revision, supply the initial ingress-interface vocabulary, and define exact lookup, mask selection and derivation contracts.

### High-Level Synopsis of Outcome

Harmonia components can use the same data contract to inspect supplied IU characteristics without reading Content or following provenance links.

### High-Level Synopsis of Acceptance Criteria

Verify immutable construction and access, version fidelity, selection semantics, snapshot and lifecycle behavior, atomic revisions, and separation of data selection from consumer decisions.

## Context

The specification baseline is the retained revision `000.002`, which records Digest-specific direction under “Adjudicated Digest behaviour for this revision.” This candidate carries that direction forward, including entry revisions, batch atomicity and full inheritance in both successor operations, subject to the standing reconciliation and decisions below. Candidate 001 is unaccepted implementation evidence from revision `000.001`. [Revision 000.002][previous] · [Existing review record][review]

The underlying architecture is `1.1.26` and the software development line is `0.1.0-SNAPSHOT`. The accepted Pragma/Deltion and Calliope refactoring increments are the development prerequisites. [Pragma/Deltion increment][pragma] · [Calliope refactor][refactor]

Scope covers Calliope datatypes and detached snapshot behavior. Subscription matching and Praxis forwarding integration, changes to Topic or TopicMask semantics, ingress-adapter population and unrelated model refactoring are outside this increment. Consumer integrations and storage or interchange mappings require their applicable contracts and authorisation.

## Associated Requirements

- The accepted IU contracts distinguish UUID identity, immutable snapshots, source provenance, security requirements and the authoritative Managed Revision. A local revision candidate retains the source's expected Managed Revision for an applicable governed write. Mnemosyne establishes authoritative progression. [Accepted IU implementation decisions][iu] · [Continuum IU Class][iu-class] · [IU identity and distinct revisions][iu-identity]
- Topic identity and equality use the qualified path without entry versions. Version-sensitive operations compare complete ordered entry data. `TopicMask` retains its existing positional, containment, version-constraint and universal semantics. [Accepted Topic and TopicMask design][topic]
- The IU selection architecture separates governed information, conveyance, operational state and Themis authorisation. Digest data can assist Petasos, Praxis, Themis, Kleio and other consumers within their respective access, disclosure and decision boundaries. A Digest subset is a projection of supplied data. Its selection is distinct from authorisation, publication eligibility, routing and audit capture. The R1/R2 subscription and forwarding proposals retain their recorded standing. [IU mask composition][iu-selection] · [Security Axiom][security] · [Publication and subscription proposal][subscription] · [Praxis forwarding proposal][framework]

## Expected / Associated Activity

Implement and document the contracts below after the applicable decisions receive disposition. Preserve one IU representation and UUID identity, use the existing Topic/TopicMask contract, and demonstrate focused and integrated verification for the eventual software candidate.

### Digest construction, lookup and projections

- `InformationUnit` exposes a top-level `InformationUnitDigest`. An omitted Digest and an explicit empty Digest both give a valid empty value. The datatype encapsulates an immutable `Map<Topic, Topic>` in the recorded design. Inputs are detached from caller mutation. Keys and values are non-null valid Topics, with one value per stored key and extension keys permitted.
- `getValue(Topic)` returns `Optional<Topic>`. An exact hit requires the same qualified path and all stored entry versions, including whether each version is present. An unmatched valid request yields an empty optional. The all-entries view follows ordinary Java `Map` key equality, while `getValue(Topic)` applies the complete-entry comparison. A normal `Map<Topic, Topic>` can hold at most one key per version-independent Topic identity. Construction, coexistence and revision of version variants need the joint disposition in DR-7.
- `getValue(InformationUnitDigestEntryNames)` provides the same optional-result contract through the vocabulary binding. Initially the enum offers `Harmonia.Ingress.Interface`. The value is the ingress adapter Topic, whose `getName()` yields its designation. The enum binding needs a stable, unambiguous lookup meaning. Its binding and behavior for version variants remain in DR-7.
- `getValueByMask(TopicMask)` selects entries by testing their key Topics. Results contain all matching original key/value Topics in an immutable map. A valid miss yields an empty map. The accepted TopicMask handles matching, including version constraints.
- The datatype exposes an immutable typed entries view and a read-only `Map<String, String>` projection using `getCanonicalNameWithVersion()` for both keys and values. Preserve complete stored Topics in typed results and retain qualifiers and versions in the projection. Entry order has no semantic meaning or public guarantee. Canonical text can contain sensitive values. Access, disclosure, logging and audit follow the applicable boundary and evidence contracts. [Topic canonical names][topic-names] · [Security Axiom][security]

### Digest mask and selection

- Revision `000.002` specifies an immutable `InformationUnitDigestMask` encapsulating `Map<TopicMask, TopicMask>`. Each qualifier mask is applied to the complete Digest key Topic. Each value mask is applied to the corresponding value Topic. The map admits one value mask per structurally equal qualifier mask. An empty mask map selects nothing. Null qualifier and value masks are invalid. The suitability of this representation and alternatives are in DR-8.
- The recorded mask API comprises `getValueByMaskForQualifier(InformationUnitDigest, TopicMask)`, `getValueByMaskForValue(InformationUnitDigest, TopicMask)` and `filter(InformationUnitDigest, TopicMask, TopicMask)`. The first two return immutable `Map<Topic, Topic>` results from testing the indicated side. Qualifier-only lookup tests the same key subject as `InformationUnitDigest.getValueByMask`. A supplied null Digest or TopicMask is invalid and causes an exception.
- `InformationUnitDigest.filter(InformationUnitDigestMask)` selects from the complete mask. For a pair to select an entry, both masks must match that same entry. Pairs combine by OR. Each qualifying entry appears once, even if multiple pairs match it. Preserve all stored Topic entry data. A valid no-match result is an empty Digest. Revision `000.002` calls for a new, independent, immutable Digest for paired and complete filtering, including empty results. The source remains immutable. The effect of receiver criteria on the three mask methods, exact parity between the two filter entry points, null behavior outside the three specified methods and any API changes are explicit in DR-8.
- Use an explicit universal TopicMask when one side of a paired criterion is unrestricted. An empty criteria collection and an explicit universal pair have distinct outcomes. Generic value selection in Calliope tests data. The responsible consumer interprets it in its own governance context. [Accepted TopicMask kinds and matching][topic-mask]

### Digest revision and derivation

- Recorded direction is add, replace and remove entries through same-UUID IU revision candidates. Wholesale replacement is outside the recorded revision contract. Adding an identical key/value pair, removing a missing entry and a batch with no effective changes are no-ops. Version-variant targeting and the detailed add/replace preconditions remain open.
- Validate a batch as one request. Invalid operations or multiple operations targeting the same key reject the entire batch, including when one of those operations would otherwise be a no-op. An effective valid batch returns one immutable candidate with the originating expected Managed Revision. Failure leaves the source snapshot intact and exposes no partial result. Managed authorisation and atomic persistence follow existing runtime contracts. The duplicate-target rule depends on the key identity decision in DR-7.
- Unrelated revisions preserve the complete Digest. The recorded direction for clone and minimum-metadata successors is to copy the complete Digest to a distinct new IU UUID. Each successor may subsequently revise its Digest independently. Preserve the accepted lifecycle reinitialisation, required security, origin and source provenance for each derivation path. DR-9 asks for source standing and explicit reconciliation of full inheritance with the minimum-metadata contract and transformed IU semantics. [Accepted IU derivation][iu-derivation]

### Decisions for Solution Architect review

- **DR-7 — Keys, vocabulary and snapshots.** Decide whether version variants of one path can coexist, what identifies a duplicate in construction and batches, how version changes are expressed, how the enum resolves a Topic, and whether Digest value equality compares complete stored Topic entries independent of order.
- **DR-8 — Mask representation and API.** Confirm the qualifier-map restriction or select a representation for repeated key masks. Resolve the two filter entry points, receiver state, null behavior and independent result contract. Confirm the minimum selection surface for R1/R2, including the generic value-selection boundary.
- **DR-9 — Revision, inheritance and disclosure.** Confirm or identify the attributable revision `000.002` dispositions, the preconditions for add/replace/remove and any entry-specific exceptions. Reconcile full inheritance on minimum-metadata transformation and establish where inherited and derived characteristics are valid for later governed disclosure and audit. Preserve the distinctions between local validation, a known no-match, unavailable or unauthorised information, and durable progression.

## Expected Outcomes

Calliope exposes reusable immutable Digest and mask data contracts with explicit Topic fidelity and selection semantics. The API documentation records construction, access, failure behavior and lifecycle integration. The implementation candidate and its test evidence follow the Solution Architect dispositions for the open choices.

## Acceptance Criteria

| Criterion | Observable result | Verification / expected evidence |
| --- | --- | --- |
| AC-1 — Construction and access | Top-level immutable Digest encapsulates entries. Empty Digest, extension keys and complete Topic data are supported. | Verify default and explicit empty, null keys/values, detached mutable input, immutable map and entry views, and the disposition for version-variant input before any map collapse. |
| AC-2 — Standard vocabulary | Enum lookup resolves the ingress entry through the adjudicated binding and preserves the supplied adapter designation and Topic version. | Verify present and absent lookups, extension keys, enum/typed lookup correspondence and the resolved enum-version case. |
| AC-3 — Snapshot and derivation | Equality and hashing incorporate the Digest under the decided value semantics. Unrelated revisions carry it forward. Each successor follows the adjudicated inheritance rule and the existing new-identity lifecycle, security and provenance contracts. | Test key/value version-only differences, entry order, equal hash codes for equal snapshots, clone and minimum-metadata derivation, and independent derived revisions. |
| AC-4 — Conformance and evidence | API documentation explains the final contract. Exact implementation candidate and actual commands, results and coverage limits are retained for review. | Implementation Guide assessment, focused and solution reactor verification, architecture/integration outcomes and pending HCRL. |
| AC-5 — Reuse and responsibility | The datatype serves multiple consumers within existing access and disclosure boundaries. | Review API and dependencies for neutral selection. Verify diagnostics avoid Digest values, and review the canonical projection and filtered subset against applicable disclosure and audit obligations. |
| AC-6 — Lookup and canonical projection | Exact and masked lookup follow the rules above. Results are immutable, preserve stored versions and have no ordering guarantee. | Test identical, different and absent versions on equal qualified paths, valid misses, multiple key matches, immutable results, and escaped versioned canonical text for both sides. Verify null behavior against the disposition. |
| AC-7 — Entry revisions and batch atomicity | Effective add/replace/remove and batch requests yield one candidate with the expected source revision. No-ops and rejects preserve the source. | Test identical addition, removal of a missing key, each decided precondition/version-target case, an empty batch, all-no-op and mixed batches, and an invalid or duplicate operation after a valid one. Verify no partial snapshot, unchanged source, and one result for a valid batch. |
| AC-8 — Digest mask and filter correspondence | Selection respects the chosen criteria representation, same-entry pairing, OR across pairs, deduplication and immutable results. Both entry points follow their decided correspondence. | Test empty and universal criteria, key-only and value-only matches, disjoint key and value matches on different entries, overlapping pairs, repeat qualifier behavior under the chosen representation, null failures, and zero/all-match results. Compare complete Topic data returned by both entry points for equivalent criteria. |

[previous]: BacklogItem-0008-Calliope-InformationUnit-Digest.v000.002.md
[review]: ../../enterprise-architecture/design/review/software-0.1.0/hcrl-software-0.1.0-014.pending.md#dr-7
[pragma]: ../../enterprise-architecture/design/register/software-0.1.0/hcrl-software-0.1.0-012.complete.md
[refactor]: ../../enterprise-architecture/design/register/software-0.1.0/hcrl-software-0.1.0-013.complete.md
[iu]: ../../enterprise-architecture/design/register/software-0.1.0/hcrl-software-0.1.0-011.complete.md#design-decisions
[iu-class]: ../../enterprise-architecture/continuum/application/data-object/class/74ec609de1ae498fbf9d13e4ef8c6cbe.md#architectural-content
[iu-identity]: ../../enterprise-architecture/design/offline-design/DRP-Information-Unit-Framework.Final.002.md#2-identity-and-distinct-revisions
[iu-selection]: ../../enterprise-architecture/design/offline-design/DRP-Information-Unit-Framework.Final.002.md#6-selection-and-shared-mask-composition
[iu-derivation]: ../../enterprise-architecture/design/review/software-0.1.0/hcrl-software-0.1.0-011.pending.md#dr-13
[topic]: ../../enterprise-architecture/design/offline-design/DRP-Topic-and-TopicMask.Final.003.md#1-topic-identity-and-structure
[topic-names]: ../../enterprise-architecture/design/offline-design/DRP-Topic-and-TopicMask.Final.003.md#3-topic-names-and-strict-canonical-parsing
[topic-mask]: ../../enterprise-architecture/design/offline-design/DRP-Topic-and-TopicMask.Final.003.md#4-topicmask-kinds-and-matching
[security]: ../../enterprise-architecture/continuum/motivation/principle/architectural-axiom/5de2ae2c3b794c2d9f3a14efd51d564f.md#architectural-content
[subscription]: ../../enterprise-architecture/design/offline-design/DRP-Pragma-Publication-and-Subscription.draft.000.003.md#42-selection-realisation-and-handoff
[framework]: ../../enterprise-architecture/design/offline-design/DRP-Harmonia-Undertaking-and-Execution-Framework.Draft.000.009.md#49-publishing-and-praxis-forwarding
