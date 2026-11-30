<!-- Copyright (c) 2026 Mark Hunter. SPDX-License-Identifier: GPL-3.0-or-later -->

# Backlog Item: BL-0008 — Calliope InformationUnit Digest

**Backlog Item ID** · BL-0008

**Backlog Item Revision** · 000.002

## Overview

### High-Level Synopsis of Effort

Expose selected information characteristics directly on a Calliope InformationUnit (IU) through a reusable `InformationUnitDigest` datatype and a companion `InformationUnitDigestMask`.

### High-Level Synopsis of Activities

Add the immutable Digest datatype and companion Digest mask, integrate the Digest with IU snapshots and provide the initial ingress-interface vocabulary entry. Verify and document both data contracts for review.

### High-Level Synopsis of Outcome

Harmonia components can read an IU's supplied characteristics through the same datatype without reading its Content or following provenance links.

### High-Level Synopsis of Acceptance Criteria

Tests and API review establish safe construction and access, Digest and mask encapsulation, Topic fidelity, snapshot equality, reuse and compatibility with accepted IU revision and derivation contracts.

## Context

This revision refines the specification in revision `000.001` from the issued BL-0008 assignment. Candidate 001 is prior, unaccepted implementation evidence. This specification is for Solution Architect review. Implementation requires a separate assignment. [Revision 000.001][previous] · [Original assignment][task] · [Candidate 001 review][candidate-review]

The accepted Pragma/Deltion increment and Calliope refactor must be checked into the development baseline before implementation. The target is the `0.1.0-SNAPSHOT` development line under Architecture `1.1.26`. [Pragma/Deltion increment][pragma] · [Calliope refactor][refactor]

Subscription matching and Praxis forwarding **integration**, changes to TopicMask semantics, ingress-adapter population and unrelated model refactoring are outside this increment. The standalone Digest mask datatype and its lookup/filter contracts are in scope. Reuse concerns the shared data contract. Changes to downstream consumers or their integrations are outside this scope.

### Adjudicated Digest behaviour for this revision

- `InformationUnitDigest` is an immutable value. Digest changes produce a new immutable IU revision candidate with the same IU UUID, subject to existing governed revision, authorisation and persistence rules. No method mutates an existing IU or Digest.
- Revisions support adding, replacing and removing individual entries, **not wholesale Digest replacement**. A new entry, a changed value or removal of an existing entry is an effective change. An identical key/value addition and removal of an absent entry are no-ops and require no new revision candidate.
- Multiple entry changes may be submitted as one atomic batch: either all changes apply to one successor snapshot or the whole batch fails. Invalid operations or multiple operations targeting the same key reject the complete batch with an exception and leave the source unchanged. A batch with no effective changes is a no-op.
- Both `deriveSuccessorAsClone()` and `deriveSuccessorWithMinimumMetadata()` inherit the complete source Digest. The derived IU has its own new identity and may subsequently revise its Digest independently.
- `getValue(Topic key)` performs exact Topic matching, including versions, and returns `Optional<Topic>`; `getValue(InformationUnitDigestEntryNames entry)` offers the same optional-result behaviour through the standard vocabulary.
- `getValueByMask(TopicMask key)` selects matching **keys** using the accepted TopicMask semantics and returns all corresponding key/value pairs as an immutable `Map<Topic, Topic>`. It does not perform general value matching; consumers own that interpretation, subject to a separately identified exception still to be discussed.
- The datatype exposes its entries through an immutable `Map<Topic, Topic>` view. Entry ordering is irrelevant. It also offers a human-readable `Map<String, String>` projection using `Topic.getCanonicalNameWithVersion()` for **both** keys and values; that projection does not replace the typed source data.
- Valid Topics may be used as keys or values, including extension keys outside the enum. The enum is a developer-facing convenience vocabulary whose contents are established as appropriate per software release, not a restriction on the Digest.

### InformationUnitDigestMask — companion datatype

Introduce a separate `InformationUnitDigestMask` datatype alongside `InformationUnitDigest`. Its mask criteria are expressed as:

```java
InformationUnitDigestMask {
    Map<TopicMask, TopicMask> maskMap;
}
```

The key is a **qualifier mask** for Digest keys and the mapped value is a **value mask** for Digest values. Preserve the accepted `TopicMask` pattern and wildcard semantics; do not invent a second matching language. `InformationUnitDigestMask` is immutable, with changes producing new instances. Its backing map is defensively encapsulated; null qualifier or value masks are invalid. An empty mask map is valid and matches nothing. The `Map<TopicMask, TopicMask>` form deliberately permits only one value mask for each qualifier mask.

The API is:

```java
Map<Topic, Topic> getValueByMaskForQualifier(InformationUnitDigest digest, TopicMask qualifierMask);
Map<Topic, Topic> getValueByMaskForValue(InformationUnitDigest digest, TopicMask valueMask);
InformationUnitDigest filter(InformationUnitDigest digest, TopicMask qualifierMask, TopicMask valueMask);
```

The Digest also provides the reciprocal entry point:

```java
InformationUnitDigest filter(InformationUnitDigestMask filterMask);
```

The three mask methods require the Digest as their first parameter. Null Digest and null TopicMask parameters throw an exception rather than denoting an empty or unrestricted match.

For filtering, a qualifier and value mask must match **the same Digest entry**. When evaluating the complete mask map, pairs combine using **OR**: an entry qualifies if any pair matches it. An empty mask matches nothing. Every matching Digest entry appears exactly once in the result, even when several pairs match it. Filtering returns a **new, independent, immutable `InformationUnitDigest`** containing only the selected entries, or an empty Digest when nothing matches; it never returns `null` and never changes the source.

The qualifier-only and value-only lookup methods return `Map<Topic, Topic>` containing entries whose respective key or value matches the supplied mask; they do not require a corresponding opposite-side condition. Their result maps are immutable. `InformationUnitDigestMask` supplies reusable information-selection facilities, not Pub/Sub, Praxis, Themis or Kleio policy decisions.

### Matters reserved for further discussion

- **Version-sensitive duplicate-key identity:** exact lookups are version-sensitive, but the semantics of adding or batching differently versioned qualified Topic keys have not yet been finalised. Do not infer a last-writer-wins or reject-by-qualified-path rule.
- **Value matching boundary:** The companion `InformationUnitDigestMask` supplies generic reusable matching of Digest values. Interpretation of those matches and any consumer policy decision remain with the relevant component.
- **Standard-key naming:** the enum offers a developer-facing entry name, initially `Harmonia.Ingress.Interface`. Do not prescribe an additional canonical qualified Topic path as an independent architectural requirement.


## Associated Requirements

- The accepted IU implementation decisions govern identity, immutable snapshots, revision and successor derivation. The Continuum IU Class retains the governed information boundary and direct access to selected characteristics via stable Feature-owned interfaces. [Accepted IU implementation decisions][iu] · [Continuum IU Class][iu-class]
- Digest keys and values retain established Topic semantics and entry versions. Exact lookup is version-sensitive. Duplicate handling across distinct versions of the same qualified Topic path remains open. The standard ingress entry is a developer-facing enum constant, not an imposed canonical qualified Topic path. [Accepted Topic design][topic] · [Pending vocabulary decision][vocabulary-review]
- Pub/Sub and Praxis can use Digest characteristics as data for selection and forwarding. Themis, Kleio and other Harmonia components can use the same datatype as an information source within their existing governance. Policy evaluation, authorisation, subscription matching and enforcement belong to the responsible components. The downstream proposals retain their pending standing. [Security Axiom][security] · [Pragma publication/subscription proposal][subscription] · [Undertaking and Execution Framework proposal][framework]

## Expected / Associated Activity

Add `InformationUnitDigest` as a discrete top-level IU attribute in Calliope and encapsulate an immutable `Map<Topic, Topic>` within it. Introduce the immutable `InformationUnitDigestMask` datatype with its `Map<TopicMask, TopicMask>` criteria, three Digest-parameterised lookup/filter methods and the reciprocal `InformationUnitDigest.filter(InformationUnitDigestMask)` entry point, implementing the accepted same-entry, OR, empty-result and independent-result semantics. Add `InformationUnitDigestEntryNames`; provide typed exact and mask-based key lookup, read-only typed and canonical-string projections, governed per-entry and atomic batch revision operations, and full Digest inheritance in both successor paths. Integrate construction and existing snapshot operations, and document the datatype contract and failure behaviour. A future implementation assignment will exercise focused and integrated verification and prepare a pending software HCRL with exact candidate evidence and open decisions.

## Expected Outcomes

Callers can supply a Digest or use an empty Digest. Each stored key maps to exactly one Topic value, and all keys and values are non-null. The datatype supports extension keys, exact version-sensitive lookup and TopicMask-based key selection, and provides read-only typed and human-readable access while encapsulating its backing map. The developer-facing standard vocabulary starts with `Harmonia.Ingress.Interface`, whose value is the existing ingress adapter Topic (with `getName()` yielding its designation). IU snapshots retain their UUID and governed lifecycle semantics. The same Digest datatype is usable across Harmonia components as a source of information characteristics. The companion `InformationUnitDigestMask` provides reusable key-only, value-only and paired qualifier/value filtering, with OR across pairs, independent immutable results and empty results for nonmatches.

## Acceptance Criteria

| Criterion | Observable result | Verification / expected evidence |
| --- | --- | --- |
| AC-1 — Construction and access | The top-level IU attribute is an `InformationUnitDigest` that encapsulates an immutable `Map<Topic, Topic>`. Empty Digest and extension keys are valid; keys and values are non-null valid Topics. | Review public attribute type and encapsulation. Test default and explicit empty Digests, extension keys, detached input, immutable access and rejected null inputs. |
| AC-2 — Standard vocabulary | `InformationUnitDigestEntryNames` initially defines `Harmonia.Ingress.Interface` as a developer-facing convenience name, without restricting extension keys or imposing a new canonical Topic path. The value is the ingress adapter Topic, whose `getName()` yields its designation. | Test enum lookup and the adapter Topic's version and designation fidelity. |
| AC-3 — Snapshot and derivation | Digest participates in IU snapshot equality and hashing. Unrelated same-identity revisions preserve it. Clone and minimum-metadata derivation both inherit the complete Digest; derived IUs may revise independently. | Test equality/hash consistency, Topic fidelity, same-identity operations and both derivation paths, preserving existing lifecycle, authority, security and provenance rules. |
| AC-4 — Conformance and evidence | API documentation explains construction, failure handling and scope. The exact candidate and actual Maven verification are available for review. | Implementation Guide assessment, focused tests, reactor and architecture verification outcomes, and pending HCRL. |
| AC-5 — Reuse and responsibility | Pub/Sub, Praxis, Themis, Kleio and other Harmonia components can use the same data contract. Responsible components perform policy evaluation, authorisation, subscription matching and enforcement. | Review the API and dependencies for reusable access to Digest data and for adherence to the responsibility boundary. Downstream integration is outside this increment. |
| AC-6 — Lookup and readable projection | `getValue(Topic)` is exact and version-sensitive; `getValue(InformationUnitDigestEntryNames)` returns `Optional<Topic>` by vocabulary mapping; `getValueByMask(TopicMask)` returns an immutable map of all key matches. An immutable all-entries view and canonical-versioned string projection are available, with no ordering guarantee. | Test absent values, exact version-sensitive lookup, multiple mask matches and no matches, immutable views and both-key-and-value `getCanonicalNameWithVersion()` projection. |
| AC-7 — Entry revisions and batch atomicity | Add, replace and remove operations yield a new IU revision candidate only when effective; identical additions and absent removals are no-ops. Whole-Digest replacement is not exposed. Multi-entry changes are atomic; duplicate-target or invalid batches fail without changing the source. | Test single changes, no-op identity, one-snapshot batch result, rejection of duplicate targets and invalid entries, and unchanged source after failures. |
| AC-8 — Digest mask datatype | A separate immutable `InformationUnitDigestMask` encapsulates `Map<TopicMask, TopicMask>`, with no null keys/values and at most one value mask for each qualifier mask. An empty mask is valid and matches nothing. It exposes `getValueByMaskForQualifier(InformationUnitDigest, TopicMask) : Map<Topic, Topic>`, `getValueByMaskForValue(InformationUnitDigest, TopicMask) : Map<Topic, Topic>`, and `filter(InformationUnitDigest, TopicMask, TopicMask) : InformationUnitDigest`. The Digest exposes `filter(InformationUnitDigestMask) : InformationUnitDigest`. Both members of a paired criterion must match the same Digest entry; distinct pairs combine by OR. Each qualifying entry appears once. All filtered Digests are new, independent, immutable objects, including an empty result when nothing matches; null parameters throw exceptions. TopicMask semantics are reused, with no policy-engine responsibility. | Test null construction and method arguments, immutable mask and lookup results, empty masks, key-only and value-only matching, paired same-entry matching, OR across pairs, duplicate match deduplication, no-match empty Digest, and result independence. |

[previous]: BacklogItem-0008-Calliope-InformationUnit-Digest.v000.001.md
[task]: ../../enterprise-architecture/design/evidence/software-0.1.0/014/before/ai-agent-tasks/20261130T030846Z-bl-0008-information-unit-digest-task.md
[candidate-review]: ../../enterprise-architecture/design/review/software-0.1.0/hcrl-software-0.1.0-014.pending.md
[vocabulary-review]: ../../enterprise-architecture/design/review/software-0.1.0/hcrl-software-0.1.0-014.pending.md#dr-2
[pragma]: ../../enterprise-architecture/design/register/software-0.1.0/hcrl-software-0.1.0-012.complete.md
[refactor]: ../../enterprise-architecture/design/register/software-0.1.0/hcrl-software-0.1.0-013.complete.md
[iu]: ../../enterprise-architecture/design/register/software-0.1.0/hcrl-software-0.1.0-011.complete.md#design-decisions
[iu-class]: ../../enterprise-architecture/continuum/application/data-object/class/74ec609de1ae498fbf9d13e4ef8c6cbe.md#architectural-content
[topic]: ../../enterprise-architecture/design/offline-design/DRP-Topic-and-TopicMask.Final.003.md#3-topic-names-and-strict-canonical-parsing
[security]: ../../enterprise-architecture/continuum/motivation/principle/architectural-axiom/5de2ae2c3b794c2d9f3a14efd51d564f.md#architectural-content
[subscription]: ../../enterprise-architecture/design/offline-design/DRP-Pragma-Publication-and-Subscription.draft.000.003.md
[framework]: ../../enterprise-architecture/design/offline-design/DRP-Harmonia-Undertaking-and-Execution-Framework.Draft.000.009.md
