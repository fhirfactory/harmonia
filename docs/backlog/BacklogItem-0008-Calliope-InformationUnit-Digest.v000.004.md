<!-- Copyright (c) 2026 Mark Hunter. SPDX-License-Identifier: GPL-3.0-or-later -->

# Backlog Item: BL-0008 — Calliope InformationUnit Digest

**Backlog Item ID** · BL-0008

**Backlog Item Revision** · 000.004

**Standing** · Consolidated design candidate for Solution Architect review. No implementation authorised.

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

Revision `000.004` consolidates the subsequent Solution Architect design discussion following the independent review in revision `000.003`. The version-aware entry and named-mask-criterion models replace the raw-map designs of earlier revisions. Candidate 001 is prior, unaccepted implementation evidence from revision `000.001`, not authority for the present specification. [Revision 000.003][previous] · [Existing review record][review]

The underlying architecture is `1.1.26` and the software development line is `0.1.0-SNAPSHOT`. The accepted Pragma/Deltion and Calliope refactoring increments are the development prerequisites. [Pragma/Deltion increment][pragma] · [Calliope refactor][refactor]

Scope covers Calliope datatypes and detached snapshot behavior. Subscription matching and Praxis forwarding integration, changes to Topic or TopicMask semantics, ingress-adapter population and unrelated model refactoring are outside this increment. Consumer integrations and storage or interchange mappings require their applicable contracts and authorisation.

## Associated Requirements

- The accepted IU contracts distinguish UUID identity, immutable snapshots, source provenance, security requirements and the authoritative Managed Revision. A local revision candidate retains the source's expected Managed Revision for an applicable governed write. Mnemosyne establishes authoritative progression. [Accepted IU implementation decisions][iu] · [Continuum IU Class][iu-class] · [IU identity and distinct revisions][iu-identity]
- Topic identity and equality use the qualified path without entry versions. Version-sensitive operations compare complete ordered entry data. `TopicMask` retains its existing positional, containment, version-constraint and universal semantics. [Accepted Topic and TopicMask design][topic]
- The IU selection architecture separates governed information, conveyance, operational state and Themis authorisation. Digest data can assist Petasos, Praxis, Themis, Kleio and other consumers within their respective access, disclosure and decision boundaries. A Digest subset is a projection of supplied data. Its selection is distinct from authorisation, publication eligibility, routing and audit capture. The R1/R2 subscription and forwarding proposals retain their recorded standing. [IU mask composition][iu-selection] · [Security Axiom][security] · [Publication and subscription proposal][subscription] · [Praxis forwarding proposal][framework]

## Expected / Associated Activity

Implement and document the contracts below after the applicable decisions receive disposition. Preserve one IU representation and UUID identity, use the existing Topic/TopicMask contract, and demonstrate focused and integrated verification for the eventual software candidate.

### Digest and entry model

The following types express the **required information contract**, not prescribed implementation syntax or factory machinery. Junie may choose cleaner construction and API mechanisms while preserving behavior:

```java
final class DigestEntry {
    private final Topic qualifier;
    private final Topic value;
}
final class InformationUnitDigest {
    private final Map<String, DigestEntry> digestEntries;
    // Each map key == entry.qualifier().getCanonicalNameWithVersion()
}
```

- `InformationUnit` has a top-level `InformationUnitDigest`, defaulting to a valid empty Digest. The Digest and each `DigestEntry` are immutable. A `DigestEntry` requires non-null `Topic` qualifier and value and exposes `qualifier()` and `value()` as complete Topics.
- The Digest key uses **the qualifier's complete canonical name with versions**, rather than `Topic.equals()` (which ignores versions). Different versions of the same qualified Topic **can coexist**. Every stored key must equal its entry qualifier's `getCanonicalNameWithVersion()`. A change to qualifier version is remove-old/add-new, not a value replacement under the old key.
- Construction supports a collection of `DigestEntry` values, computing canonical keys and **rejecting duplicate exact version-qualified qualifiers** rather than silently replacing them. An empty collection is valid. Defensively copy caller collections. A map that has already collapsed duplicate keys cannot retrospectively reveal those discarded inputs; collection-based construction must check duplicates before collapse.
- `DigestEntry` equality/hash use the complete versioned qualifier **and** complete versioned value, not ordinary version-independent `Topic.equals()`. Digest equality/hash are independent of entry insertion order but sensitive to all stored qualifier/value versions. No ordering guarantee is required.
- `isEmpty()` reports whether the Digest contains any entries. Immutable typed views give the stored canonical keys and full entries; explicit human-readable, immutable `Map<String, String>` projections use `getCanonicalNameWithVersion()` for both qualifiers and values. `toString()` must not disclose potentially sensitive information; explicit projections are subject to consumer access/disclosure controls.

### Digest vocabulary and lookup

- `InformationUnitDigestEntryNames` is **developer-facing, release-defined vocabulary**, not an allow-list or a separate canonical-name authority. Initially it includes the designation `Harmonia.Ingress.Interface`; the corresponding value is the ingress adapter's complete `Topic`, whose `getName()` supplies its human designation.
- Each enum constant resolves deterministically to a fully qualified, versioned `Topic`. The implementation mechanism (factory, construction helper, etc.) is left to Junie. Enum lookup delegates to the same **exact version-aware key** as Topic lookup; no implicit version fallback or unqualified-name search.
- During implementation, Junie establishes and documents the deterministic, fully qualified, version-sensitive Topic binding for `Harmonia.Ingress.Interface`. AC-2 uses the documented binding as the expected key. [DR-7][review]
- Required exact lookups: `Optional<Topic> getValue(Topic qualifier)`, `Optional<Topic> getValue(InformationUnitDigestEntryNames name)`, `Optional<DigestEntry> getEntry(Topic qualifier)`, and `Optional<DigestEntry> getEntry(InformationUnitDigestEntryNames name)`. Valid absent keys yield `Optional.empty()`.
- Required key-mask lookup: `Map<String, DigestEntry> getEntriesByMask(TopicMask qualifierMask)`. Required value-mask lookup: `Map<String, DigestEntry> getEntriesByValueMask(TopicMask valueMask)`. Both use existing `TopicMask` semantics, return all matching original complete entries, preserve version-qualified keys and are immutable. A miss returns an empty map. Earlier `getValueByMask(TopicMask)` and mask-side qualifier/value helper formulations are to be reconciled with these operations, **not duplicated without need**.
- Invalid null lookup/mask arguments throw. Masks do not broaden information access; Themis and the owning consumer retain authorisation and policy responsibilities.

### DigestMask criteria and semantics

```java
final class DigestMaskCriterion {
    private final TopicMask qualifierMask;
    private final TopicMask valueMask;
}
final class InformationUnitDigestMask {
    private final Map<String, DigestMaskCriterion> maskCriteria;
    // String is the unique maskCriterionName.
}
```

- Both are immutable, with defensive collection copying. A criterion can be constructed directly from two non-null `TopicMask` objects, and exposes `qualifierMask()` and `valueMask()`. A criterion's equality/hash depend on these masks, **not** the map name. Different names may contain identical criteria; no deduplication across names is required.
- `maskCriterionName` is an explicit, unique, non-null, non-empty, non-blank string identifier. The named map permits several different criteria to use the same qualifier mask. Direct map construction is supported with validation and defensive copying. Collection-based named construction rejects duplicate names before map collapse; ordinary caller-created Java maps necessarily follow last-assignment-wins before the API receives them.
- `DigestMaskCriterion.matches(DigestEntry)` tests **both masks against the same entry**, AND within the criterion, short-circuiting value evaluation when the qualifier fails. `matches(null)` throws. No separate `DigestMaskCriterion.filter(DigestEntry)` is required.
- Across named criteria, matching uses **OR**. An empty mask matches nothing; a universal pair matches existing entries but does not make an empty Digest match. `InformationUnitDigestMask.isEmpty()` and `InformationUnitDigest.isEmpty()` are provided.
- `InformationUnitDigestMask.matches(InformationUnitDigest)` returns `boolean`, evaluates criteria in any order and short-circuits on the first successful entry/criterion. `InformationUnitDigestMask.filter(InformationUnitDigest)` returns a **new independent immutable Digest** of **all** matching entries, evaluating sufficiently to collect the entire union with no duplicates. No match produces a valid empty Digest. A nonempty mask with an empty Digest also produces false/empty. When both calls return normally, `mask.matches(digest) == !mask.filter(digest).isEmpty()`.
- `InformationUnitDigest.filter(InformationUnitDigestMask)` is the reciprocal whole-mask filtering entry point, with the same output entries as `mask.filter(digest)`. Both must use equivalent selection logic. A paired convenience operation `InformationUnitDigestMask.filter(InformationUnitDigest digest, TopicMask qualifierMask, TopicMask valueMask)` evaluates **only its supplied pair**, regardless of receiver-stored criteria; it returns a new independent immutable Digest. Qualifier-only and value-only lookups belong to the Digest API above; avoid redundant receiver-bound versions. An explicit universal mask expresses an unrestricted side. Empty criterion collections are different from a universal criterion.
- All selection is stateless. Null Digest, mask or criterion arguments fail with an exception as specified at each entry point. Digest and DigestMask operations treat `false` from `TopicMask.matches()` as a non-match, including internal evaluator failures represented by that return value. Observable exceptions follow the applicable operation's boundary contract. Filtering preserves the exact original qualifier and value Topics and their versions. It returns a new result even on no matches and may share immutable Topic and entry values. [Accepted TopicMask contract][topic-mask]
- `InformationUnitDigestMask` provides an immutable named-criteria view and `Optional<DigestMaskCriterion> getCriterion(String maskCriterionName)`. A valid absent name yields an empty result, and null or blank names throw. The Mask's explicit immutable readable projection preserves each name and both masks in its `DigestMaskCriterion`, with the qualifier and value roles distinct. It represents universal masks explicitly and includes the canonical expression and containment setting for each ordinary mask. Presentation syntax is left to implementation. `toString()` omits potentially sensitive expressions. Mask equality/hash are based on the same name→criterion mapping, independent of insertion order. Criterion evaluation order has no significance.

### Immutable mask updates

- Fluent `add(maskCriterionName, criterion)` and `replace(maskCriterionName, criterion)` **default to upsert**. `add(..., boolean overwrite)` with `overwrite == false` rejects an existing name, even when the supplied criterion is identical. `replace(..., boolean mustExist)` with `mustExist == true` rejects an absent name.
- `remove(maskCriterionName)` removes a criterion. An absent valid name is a no-op. For valid updates that satisfy their preconditions, a no-op returns the **existing mask instance** (`this`). An effective change returns a new immutable mask, enabling `.add(...).replace(...).remove(...)` chains.
- Atomic batch operations: `add(Map<String, DigestMaskCriterion>)`, `replace(Map<String, DigestMaskCriterion>)`, `remove(Set<String> maskCriterionNames)`. Batch add/replace use their corresponding default upsert semantics, and batch removal treats absent valid names as no-ops. Invalid names, null criteria or other invalid batch elements reject the entire operation, leaving the source mask unchanged; duplicates in a caller-provided Map follow ordinary Java map behavior. Empty/no-effective-change batches return `this`.

### IU Digest revision and derivation

- Digest edits operate on detached values. An effective edit produces a new immutable `InformationUnitDigest`. Applying an effective entry edit or batch to an IU produces one immutable revision candidate with the same UUID and expected source Managed Revision. A no-op produces no IU revision candidate. The IU Digest revision contract exposes entry edits only. Unrelated revisions preserve the entire Digest. Mneme coordinates governed access and writes, and Mnemosyne establishes authoritative durable state and revision progression.
- `InformationUnitDigest.add(DigestEntry)` uses the exact canonical version-qualified qualifier. A new key adds an entry. An existing key with a different value replaces that entry's value, and an identical entry is a no-op. Other versions can coexist. `remove(Topic qualifier)` removes only that exact version-qualified qualifier. A missing key is a no-op.
- Digest edits support **atomic batches** of additions and removals, with replacement handled by `add` for an existing key. Validate the whole request before exposing any result. Any invalid operation or multiple operations targeting the same exact key reject the entire batch, including otherwise no-op duplicates. Empty or all-no-op batches leave the Digest unchanged. Failure exposes no partial Digest or IU revision candidate and leaves the original Digest and IU intact.
- `deriveSuccessorAsClone()` inherits the complete immutable Digest. `deriveSuccessorWithMinimumMetadata()` starts with an **empty Digest** for caller population, avoiding stale inherited characteristics after transformations. Both maintain existing IU new-identity, lifecycle reset, provenance, security and origin contracts. A successor's later revisions are independent of its source.
- Digest values can reveal sensitive facts and may be source-relative. Themis governs access and disclosure, and Kleio governs audit. Digest and DigestMask supply information and selection results. Denied access, unavailable data, observable exceptions, and indeterminate or confirmed durable write outcomes are handled at their respective boundaries.

### Review reconciliation and implementation boundary

- **DR-7:** `Map<String, DigestEntry>` indexed by `qualifier.getCanonicalNameWithVersion()` supports multiple Topic versions while preserving `Topic.equals()`. The enum requires an exact versioned Topic. The exact qualified path and entry versions are delegated to implementation, with documentation and AC-2 verification required.
- **DR-8:** Repeated qualifier masks are resolved through named `DigestMaskCriterion` values. `matches()` short-circuits; whole-mask `filter()` collects the union. Explicit-pair filtering is independent of receiver state.
- **DR-9:** The revised inheritance rule preserves a full Digest only for clone successors; minimum-metadata successors begin empty. Revisions remain subject to existing managed authority and disclosure boundaries.
- This is a **specification candidate**, not an approval of Candidate 001 or an instruction to implement. Exact method names and overloads should be reconciled against the accepted Calliope API without adding unrequested convenience methods.

## Expected Outcomes

Calliope exposes reusable immutable Digest and mask data contracts with explicit Topic fidelity and selection semantics. The API documentation records construction, access, failure behavior and lifecycle integration. The implementation candidate and its test evidence follow the Solution Architect dispositions for the open choices.

## Acceptance Criteria

| Criterion | Observable result | Verification / expected evidence |
| --- | --- | --- |
| AC-1 — Digest model and construction | `InformationUnitDigest` encapsulates immutable version-qualified canonical keys and `DigestEntry` objects; empty and extension entries are valid. Duplicate canonical qualifiers in collection construction are rejected. | Construct version-distinct qualifiers, duplicate exact qualifiers, empty and invalid collections; verify detached input and invariant between map key and entry qualifier. |
| AC-2 — Vocabulary and exact lookup | Release-defined enum resolves an exact versioned Topic. Topic/enum getters return optional full values and entries. | Use the documented release binding as the expected key. Verify enum-to-Topic correspondence, the ingress adapter Topic, and present, absent and version-mismatch cases. |
| AC-3 — Snapshot and derivation | Complete version-sensitive Digest equality/hash, snapshot revision, clone full inheritance and minimum-metadata empty inheritance preserve IU authority and provenance. | Test version-only changes, order independence, same-ID revisions, clone and minimum metadata paths, and later independent revisions. |
| AC-4 — Implementation Guide and evidence | Subsequent authorised implementation is documented, defensively coded and verified under the Harmonia Implementation Guide. | Focused and unhappy-path tests, reactor/architecture verification evidence and stated exceptions in pending HCRL. |
| AC-5 — Responsibility and disclosure | Neutral Digest/Mask data selection serves Pub/Sub, Praxis, Themis, Kleio and others, with no policy ownership or sensitive diagnostic leakage. | Dependency and API review; verify safe `toString`, authorised projection use and no accidental policy enforcement. |
| AC-6 — Entry lookup/projections | Exact and masked lookups return original complete versioned Topics; all typed and readable projections are immutable. | Test qualifier and value mask matches/misses, versions, no order assumptions and null rejection. |
| AC-7 — Digest edits | Effective detached edits produce immutable Digest values. Applying an effective exact-key add or remove, including a batch, yields one same-UUID IU revision candidate. `add` replaces a different value at an existing exact key. A key-version change uses removal plus addition. | Verify detached immutability, exact-key replacement and removal, no IU candidate for a no-op, expected Managed Revision for an effective application, and no partial result for a duplicate-target or invalid-after-valid batch. |
| AC-8 — Mask criterion model | Immutable, named criterion map permits repeated qualifier masks and identical criteria under different names. | Test named/map/collection construction, duplicate names, null/blank and mask validations, equality and version-preserving views. |
| AC-9 — Mask selection | Criterion AND, collection OR, short-circuit `matches()`, full-union `filter()`, empty semantics and reciprocal API parity. Boolean `false` from TopicMask is a non-match. | Verify cross-entry rejection, overlapping and universal criteria, supplied-pair independence from receiver state, new immutable results for zero and all matches, invalid argument rejection, observable exception behavior and normal-result parity `matches(d) == !filter(d).isEmpty()`. |
| AC-10 — Mask mutation | Fluent single and atomic batch updates obey default upsert and strict preconditions. Valid no-ops return the existing mask. | Verify chaining, identical existing criterion rejection with `overwrite=false`, absent name rejection with `mustExist=true`, valid no-op identity, invalid batch atomicity and original-mask integrity. |
| AC-11 — Canonical and readable surfaces | Immutable projections preserve full versioned Digest entries and named Mask criteria, including qualifier/value roles, explicit universal masks and ordinary containment. Diagnostics omit sensitive data. | Verify a universal mask on either side, distinct containment settings for otherwise equal ordinary expressions, name and role fidelity, immutability, order independence, safe diagnostics and complete Topic fidelity. |

[previous]: BacklogItem-0008-Calliope-InformationUnit-Digest.v000.003.md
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
