<!-- Copyright (c) 2026 Mark Hunter. SPDX-License-Identifier: GPL-3.0-or-later -->

# Design Review Proposal — Calliope Pragma Information Model

| Field | Value |
| --- | --- |
| Revision | Draft.000.002 |
| Standing | Pending Solution Architect review |
| Repository and branch | `fhirfactory/harmonia` · `feature/BL-0006-Calliope-Pragma` |
| Architecture baseline | [1.1.26][baseline] |
| Software development identity | `0.1.0-SNAPSHOT` |
| Predecessor | [Draft.000.001][predecessor] |
| Operative instruction | Codex Assignment — BL-0006 Calliope Pragma Design Reconciliation |

## 1. Scope and authority

Specify the generic Deltion model and the originating Pragma role for BL-0006.
Deltion is a persistable operational CoreObject. Pragma composes one Deltion and
exposes immutable originating-work properties. The predecessor's discussion of
Pragmatosis, other work forms, guiding associations, and outcomes remains
available for their own review. The model requires only Calliope and JDK types.
Mneme and Mnemosyne contracts below describe future callers. Workflow execution,
Pragmatosis lifecycle, publication, subscription matching, routing, distributed
registration, transactions, cache infrastructure and persistence implementation
are outside this assignment. [Predecessor][predecessor] · [Undertaking Framework §§4.1–4.2][framework] · [Deltion reuse assessment §§2 and 5][reuse]

| Applicable axiom | Design consequence |
| --- | --- |
| AX-04, AX-12 | Calliope owns structural semantics and exposes typed values. Applications obtain managed Pragma through the role accessor without handling maps, codecs or storage. |
| AX-05, AX-06, AX-18 | Mneme manages active objects and coordinates governed operations. Mnemosyne establishes durable state. Information authority and credibility remain explicit where applicable, independently of origin, coordinates, cache state and revision. |
| AX-07, AX-08 | Themis authorises managed operations in trusted context. Producing-instance attribution remains distinct from caller authority. Diagnostics use safe field and category identifiers, and governing components retain applicable Kleio evidence. |
| AX-14, AX-15 | Preserve occurrence identity, concept, producer identity and exact IU revision as distinct facts. Preserve the differences between malformed data, absence, denial and an indeterminate determination. |
| AX-17 | The role vocabulary, Ergon identity binding, metadata policy and runtime construction boundary in §8 remain subject to disposition. |

The canonical Pragma Data Object describes an envelope for inputs and outputs and defers
the exact output representation and IU mapping. The assignment's originating
Java facade has only the four listed properties. Produced information remains
attributable through the governing execution and output contracts. §8 records
the required correspondence before broader integration. [Architectural Axioms][axioms] · [Canonical Pragma][canonical-pragma]

## 2. Deltion structure

| Member | Java type | Invariant |
| --- | --- | --- |
| `id` | `UUID` | Required, assigned at managed creation and stable for the lifetime of the object. Reconstitution uses the stored UUID. |
| `role` | `Topic` | Required operational classification. Preserve the full Topic, including entry versions, for the lifetime of this identity. |
| `origin` | `OriginMetadata` | Reuse established origin fields and `requirePreservedBy`. Any governed completion of previously unknown facts preserves established values and their Topic versions. |
| `security` | `SecurityMetadata` | Use the existing immutable requirements value. For the first role, fix the supplied requirements at creation. Themis evaluates effective permissions at managed operations. |
| `coordinates` | `InformationCoordinates` | Four logical coordinates. Replace only on a governed relocation or ownership transition. |
| `persistenceLifecycle` | `PersistenceLifecycleMetadata` | Replace under authoritative control. Managed Revision is positive when established and cannot regress or disappear on a same-identity transition. |
| `cacheLifecycle` | `CacheLifecycleMetadata` | Replace per Mneme manifestation. Active Generation is independent of Managed Revision. Restore durable state without reviving a prior manifestation's cache facts. |
| `lastActivity` | `ActivityMetadata` (proposed) | Immutable value with optional `Instant lastCheckInstant`, optional `Instant lastUpdateInstant`, and a `Topic actor` for the most recent recorded business check or update. The actor is required once either activity is recorded. The governed transition supplies the recorded event and actor. Cache reads, loads, eviction and recovery leave business activity unchanged. |
| `roleAttributeData` | `Map<String, String>` | Required map with non-null values and non-blank keys. Defensively copy caller data. Role-specific validation restricts shape and changes. Interpret keys case-sensitively. |

All metadata slots contain non-null value objects. Their established empty
states can represent facts genuinely unestablished or inapplicable to the
candidate. A decoder rejects a missing required slot and never silently
supplies an empty value in its place. Reuse the five existing metadata value
classes individually. The IU aggregate carries IU-specific requirements.
The accepted Architecture places cache and working facts in associated peer
OperationalMetadata for IUs. Keep Deltion cache metadata separate from the
durable record, irrespective of how a local model instance groups its fields.
The Deltion role contract must explicitly establish authority and credibility
when AX-06 applies. [Deltion reuse assessment §2][reuse] · [BL-0005 decisions][bl5] · [IU and OperationalMetadata][iu-architecture] · [AX-06][ax06]

**Proposed Java design.** Use a final Deltion class with private fields and
validated, internal assembly. Implement logical mutability through replacement
of complete state values under the same UUID. A package-private transition
path validates a candidate against its predecessor and applies the applicable
role rules before returning the next representation. The previous representation
remains coherent if validation fails. A caller cannot mutate Deltion by keeping
an alias to a map, through a getter, or through an unrestricted setter. Deltion
validates common invariants. Role-specific code validates role state and
transitions. Mneme will own ordering, concurrency, policy and registration.
A locally validated successor alone has no committed effect.

## 3. Pragma facade and reference types

The final `Pragma` class exposes these four instance methods.

```text
UUID id()
Topic concept()
ErgonInstanceReference whereFrom()
InformationUnitReference input()
```

The two reference names are provisional. Both reference values are immutable
and validate their scalar fields on construction.
A public reference value may identify a proposed target. Managed creation and
governed resolution remain separate operations.

| Property | Binding and meaning |
| --- | --- |
| `id()` | The composed Deltion UUID, identifying one Pragma occurrence. Two independently created occurrences may carry the same concept, producer and input and still have distinct UUIDs. |
| `concept()` | The exact, version-preserving Topic for this originating role. The proposed first-role contract binds this value to `Deltion.role`, with the same complete ordered entries. Confirm the vocabulary and this correspondence in §8. |
| `whereFrom()` | Exactly one reference to the particular producing Ergon instance. The provisional shape contains its registered `UUID instanceId`, conditional on §8 confirming that identity binding. Source-system provenance, the reusable Ergon, its processing Role/Passport, any receiving Ergon, and queue or subscription identity remain separate. |
| `input()` | Exactly one `InformationUnitReference(UUID id, long managedRevision)`. It identifies a governed IU at an established positive Managed Revision. Reuse the IU UUID and the accepted revision semantics. The reference carries no IU payload, content locator or cache generation. |

Calliope's `InformationUnit.getId()` and
`PersistenceLifecycleMetadata.getManagedRevision()` provide the corresponding IU
coordinates. A full IU or governed Summary can supply them when both are
established. An unpersisted IU or an IU value with only an expected-write revision
cannot establish that the supplied local content is the authoritative revision.
Building a reference from scalar values asserts the requested identity/revision.
Mneme and Mnemosyne must establish admissibility and exact correspondence when
resolving it. [IU Java model][iu-java] · [IU revisions][iu-revisions] · [Ergon identity delegation §§2 and 4][ergon-identity] · [Routing Final.001 §2.1][routing]

The facade holds a private final Deltion reference and validates one complete
representation before storing its final, decoded typed values. Its four
accessors perform local reads. It exposes neither Deltion nor its map or
metadata and has no setters, transaction operations, `output()` or
`outcome()`. For a Pragma UUID, the role transition invariant also fixes its
complete role-attribute map. Subsequent representations may carry governed
changes to Deltion metadata while every Pragma property remains identical.
Retaining a decoded snapshot alone would be insufficient to enforce this
same-identity invariant. A single generic Deltion storage model and a final
Pragma facade suffice.

## 4. Canonical role attributes

The following encoding is proposed for the initial Pragma role. The property
`input` occupies two fixed entries to reuse established scalar representations.
The map has exactly these four case-sensitive keys and no ordering semantics.
The UUID is already stored in Deltion's common `id` field.

| Key | Canonical string |
| --- | --- |
| `concept` | `Topic.getCanonicalNameWithVersion()`. Read with `Topic.fromCanonicalNameWithVersion(...)` and require exact canonical re-emission. Check it against the complete `role` and the approved Pragma role vocabulary. Topic equality alone ignores versions. |
| `whereFrom` | Lowercase hyphenated UUID text produced by `UUID.toString()`, conditional on the Ergon identity decision in §8. Parse and require exact re-emission. |
| `input.id` | `urn:uuid:<lowercase hyphenated UUID>`, the existing internal-IU target spelling from `InformationUnitRelationship`. Validate the exact prefix and UUID spelling. Use the URI convention without constructing an unrelated relationship. |
| `input.managedRevision` | A positive decimal `long` in canonical Java decimal form. Reject signs, leading zeroes, whitespace, non-ASCII digits, overflow and zero. Preserve the exact referenced revision. |

Check all required keys and reject extras under the initial schema. Reject
duplicate entries at the incoming record parser, before creating a map that
would otherwise discard the duplicate. Apply the established Naming limits for
Topic text and bound scalar input by canonical length before parsing. Reject
unsupported role versions explicitly. The role definition governs schema
selection and any future compatibility handling.

The map uses the existing canonical text formats. When an approved XML carrier
needs a structured Topic, reuse Calliope's existing strict UTF-8 `NamingXmlCodec`
on that Topic record and carry
the same ordered entries and versions. An XML carrier for the map must
preserve its strings as values, with the carrier's XML escaping applied only at
that layer. A Deltion-wide XML schema and a durable storage encoding require a
separate binding. [Naming canonical text][naming-text] · [Naming XML][naming-xml] · [Internal IU target spelling][relationship-java]

## 5. Construction and reconstitution

1. **New representation.** Mneme will obtain trusted context, check admission,
   establish the new UUID and supply governing metadata. Calliope validates
   the UUID, Topic, metadata and reference values and encodes the complete
   role map. Construct the typed facade only after all common and Pragma
   checks pass. Mneme owns registration and the managed creation outcome.
2. **Stored representation.** A trusted adapter supplies the decoded fields.
   Calliope verifies the stored ID against the requested ID when provided,
   copies the map, checks the common fields and invokes the same role validator
   used on creation. It reconstructs all four properties from the stored
   facts. Wrong role, unsupported version or invalid stored data produces
   no facade. Restore never generates a new UUID or substitutes a different
   version, origin, producer or input.
3. **Same-identity replacement.** Check UUID and complete role preservation,
   established origin, metadata invariants and the Pragma map against the
   previous representation. Reject an attempted Pragma field change even if
   a full replacement record is independently well-formed. Reconstitution
   from a single record verifies its structure. Lifetime preservation across
   persisted revisions is the responsibility of the governed transition and
   authoritative history.

Use package-private validating constructors or assembly methods and a
package-private decode path in Calliope. Tests in that package can exercise
them without a running Mneme. Keep parser state and incomplete construction
values internal. Avoid public constructors, factories, builders, raw-record
decoders and object-materialisation hooks for managed Deltion or Pragma.
Prefer explicit field decoding followed by validated assembly over native Java
object deserialization or reflective field population. [Calliope Naming reconstruction pattern][naming-xml]

Calliope can implement the pure construction and validation path by itself.
For future cross-module use, an approved host binding must give trusted runtime
adapters access to that path while keeping it outside application APIs. Maven
artifact boundaries and a Java package named `internal` do not enforce this.
The current repository has no Java module descriptors. §8 records the runtime
binding decision separately from the Calliope model.

## 6. Conceptual application access and failure behaviour

```java
Pragma pragma = PragmaCache.create(concept, whereFrom, input);
Pragma existing = PragmaCache.get(pragma.id());
```

`PragmaCache` is a role-specific convenience API in the governed Mneme client
access layer. It delegates both operations to Mneme's `DeltionCacheClient`
using the established caller context. The client coordinates creation,
registration, retrieval and any required transaction. Creation verifies the
claimed producer and the exact IU reference using their applicable governed
evidence. On a permitted point read, the client checks the expected role and
the returned UUID before exposing Pragma. Mneme obtains authoritative state
through Mnemosyne when required.
`PragmaCache` owns no storage. Calliope imports neither API, contains no
runtime service locator and uses no static runtime registration. The calls
illustrate successful results. Runtime signatures for factual outcomes and
disclosure follow the governed access contract. [Mneme PragmaFactory][factory] · [Qualified H10 construction][routing] · [Accepted Mneme–Mnemosyne interaction][persist]

| Condition | Required behaviour |
| --- | --- |
| Missing or structurally invalid caller input | Reject with safe field/category information. An invalid candidate cannot reach registration or persistence as a valid create request. |
| Well-formed values form an inconsistent record | Reject. Examples include the wrong role, UUID mismatch on read, or disagreement between role and concept versions. |
| Stored role data is missing, malformed, inconsistent or unsupported | Reject the representation. Preserve the distinction from an absent UUID or a policy denial. Preserve evidence for governed diagnosis. Never surface raw values, silently repair them, return a partial facade or retry with a different IU revision. |
| Attempt to change an established Pragma property | Reject the whole candidate and keep the previous complete representation. |
| Access denied, exact reference unavailable, or managed effect indeterminate | Runtime preserves the factual distinction according to disclosure policy. A structurally valid value does not resolve a referent. An uncertain create cannot be reported as success, known absence or a definite failure permitting blind retry. |

Model diagnostics should follow Calliope's existing field/category pattern
(`MISSING_INPUT`, `INVALID_INPUT`, `INCONSISTENT_INPUT`,
`IMMUTABILITY_VIOLATION`). Stored decode failures identify the operation to
trusted callers. Runtime-specific authorisation, recovery and disclosure are
separate from the model diagnostic. [Existing model diagnostics][model-errors] · [AX-15][ax15]

## 7. Unit-test acceptance criteria

Place model tests in Calliope. Use in-package fixture assembly and independent
expected values. Reserve distributed and security enforcement verification for
the owning runtime increments.

| Area | Observable acceptance criteria |
| --- | --- |
| Construction | A complete fixture exposes the exact Deltion UUID, versioned concept, producing identity and IU UUID/revision. Two fixtures with different Deltion UUIDs and identical remaining values expose distinct occurrences. Reject each missing property and required metadata value. |
| Canonical storage | Assert exact expected keys and text without using the writer to generate expectations. Round-trip a Topic with escaped delimiters and explicit entry versions. Compare complete Topic entries or versioned text. Verify that key order has no effect. If a Topic is decoded from XML, repeat the exact version check using the existing Naming codec. |
| Reference fidelity | Preserve IU identity and exact positive revision end to end, including `Long.MAX_VALUE`. The same IU UUID at two Managed Revisions yields distinct references. Reject missing revisions, `0`, negative values, overflow, noncanonical numerals and malformed UUID/URN spellings. Use a reference fixture for the producer binding approved under §8. |
| Role and record validation | Reject wrong roles, concept/role differences including a version-only difference, unknown keys, missing members, nulls, invalid Topic text and unsupported role versions. Reject duplicate raw entries before map collapse where decoding pairs. Restore the stored UUID and reject any expected-ID mismatch. |
| Immutability and transitions | Mutating the supplied map after assembly has no effect and no accessor exposes a writable alias. Reject a role change and every change to an established Pragma property, including a version-only concept change or a revision-only input change. A governed metadata replacement preserves all four values. Demonstrate that a separate test role can accept a valid attribute transition and that a failed transition preserves the previous complete representation. |
| Metadata invariants | Preserve established origin, including Topic versions, and reject Managed Revision regression or removal. Verify that cache lifecycle replacement or restoration neither changes the pinned input revision nor advances business activity. |
| API and dependencies | An application-package fixture can call the four accessors but cannot directly construct, decode or mutate a managed model instance. Assert the absence of result accessors and of Mneme, Mnemosyne, Ergon runtime or cache dependencies. |
| Safe failures | Validate field/category and operation where appropriate. Check that failure messages expose no rejected Topic, reference strings or metadata values. Invalid stored data produces no partially usable Pragma. |

## 8. Solution Architect decisions

1. **Producing Ergon identity.** Confirm the issuer, lifetime and uniqueness of
   the identifier for the required producing instance, including whether
   “instance” means a running instance or a particular execution under it.
   The accepted Ergon identity design describes the processing Role and
   delegated agent ID, and H10 requires attribution to an Ergon processing
   instance and Egress occurrence. Neither supplies a reusable instance
   UUID contract. Confirm a globally scoped UUID or identify the governed
   identifier and issuer scope, then bind `whereFrom`. Confirm how any
   non-Ergon creation use case fits the required source contract before
   admitting it. [Ergon identity delegation][ergon-identity] · [H10 attribution][routing]
2. **Classification, role attributes and canonical correspondence.** Confirm
   that the complete concept and role Topics must match, the exact case-sensitive
   Pragma Topic and approved Tasks Scope version(s), and the four-key encoding.
   If the concept is intended to vary independently of the role, define its
   own governed vocabulary and replace the equality rule before implementation.
   Confirm the established-Managed-Revision rule for `input()` and the governed
   evidence accepted from full and summary IU views.
   Review how the originating facade relates to the canonical input/output
   envelope and existing Task-family classifications. Adjudicate legacy
   persisted or interchange shapes if any are in scope. [Predecessor §§5 and 9][predecessor] · [Framework §4.2][framework-topics] · [Canonical Pragma][canonical-pragma]
3. **Metadata policy at managed creation.** Confirm whether
   `OriginMetadata.sourceSystem` represents the originating application for
   this role, which origin and coordinate facts are required at registration,
   and the applicable role authority/credibility and activity attribution rules.
   Confirm the proposed fixed security requirements for Pragma or define a
   separately governed reclassification path. The existing value types express
   their facts. This decision concerns what the runtime may establish and when.
   [Deltion reuse assessment §6][reuse] · [AX-06][ax06]
4. **Trusted runtime binding.** At the Mneme integration boundary, decide how
   Mneme and its authorised storage adapters invoke validating Calliope assembly
   from outside the package. A qualified module export to trusted adapters is a
   candidate if the host adopts named Java modules. An equivalent host-enforced
   binding may satisfy the same boundary. Demonstrate access from each approved
   host and rejection from application code before establishing a managed API.
   This choice does not block package-local model fixtures. [Architecture Review Praxis][review]

## 9. Review provenance

The [reconciliation report][report] records inspected sources, the proposal
delta, verification and outstanding provenance placement. This revision
preserves Draft.000.001 and is submitted for Solution Architect disposition.

[baseline]: ../register/1.1.26/hcrl-1.1.26-001.complete.md
[predecessor]: DRP-Calliope-Pragma-Information-Model.Draft.000.001.md
[framework]: DRP-Harmonia-Undertaking-and-Execution-Framework.Draft.000.009.md#41-undertaking-hierarchy-and-information-contract
[framework-topics]: DRP-Harmonia-Undertaking-and-Execution-Framework.Draft.000.009.md#42-concept-topics
[reuse]: DRP-Deltion-and-DeltionCache-Architecture-Reuse-Assessment.Draft.004.md
[axioms]: ../../governance/architectural-axioms.md
[canonical-pragma]: ../../continuum/application/data-object/27ad143e7c784e378556af8a57c438f7.md#architectural-content
[bl5]: ../register/software-0.1.0/hcrl-software-0.1.0-011.complete.md#design-decisions
[iu-architecture]: ../register/1.1.25/hcrl-1.1.25-001.complete.md#dr-2
[iu-revisions]: ../register/1.1.25/hcrl-1.1.25-001.complete.md#dr-4
[ax06]: ../../continuum/motivation/principle/952c3b6148ce4fce94b69f99a0c2fec7.md#architectural-content
[ax15]: ../../continuum/motivation/principle/ef8abbaec37e4890ad78b9f263e67906.md#architectural-content
[ergon-identity]: DRP-Ergon-Authorisation-and-Identity-Delegation.Final.001.md
[routing]: DRP-Petasos-Routing-and-Reconciliation.Final.001.md#21-h10--originating-pragma-creation
[naming-text]: DRP-Topic-and-TopicMask.Final.003.md#3-topic-names-and-strict-canonical-parsing
[naming-xml]: DRP-Topic-and-TopicMask.Final.003.md#logical-records-and-xml-encoding
[factory]: ../../continuum/application/application-component/75e77d8dfd1d4870aa6151485d28d1dd.md#architectural-content
[persist]: ../register/1.1.24/hcrl-1.1.24-001.complete.md#dr-1
[review]: ../../governance/architecture-review-praxis.md
[iu-java]: ../../../calliope/src/main/java/net/fhirfactory/harmonia/model/core/information/entity/InformationUnit.java
[relationship-java]: ../../../calliope/src/main/java/net/fhirfactory/harmonia/model/core/information/entity/datatypes/InformationUnitRelationship.java
[model-errors]: ../../../calliope/src/main/java/net/fhirfactory/harmonia/model/core/information/entity/datatypes/InformationModelException.java
[report]: DRP-Calliope-Pragma-Information-Model.Reconciliation-Report.Draft.000.002.md
