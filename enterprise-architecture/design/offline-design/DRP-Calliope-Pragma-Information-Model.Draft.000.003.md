<!-- Copyright (c) 2026 Mark Hunter. SPDX-License-Identifier: GPL-3.0-or-later -->

# Design Review Proposal — Calliope Pragma Information Model

| Field | Value |
| --- | --- |
| Revision | Draft.000.003 |
| Standing | Incorporates the Solution Architect's decisions on Draft.000.002. The revised specification is submitted for review. |
| Repository and branch | `fhirfactory/harmonia` · `feature/BL-0006-Calliope-Pragma` |
| Architecture baseline | [1.1.26][baseline] |
| Software development identity | `0.1.0-SNAPSHOT` |
| Predecessor | [Draft.000.002][predecessor] |
| Operative instruction | Codex Assignment — BL-0006 Pragma Design Finalisation |

## 1. Scope and authority

Deltion is a generic, persistable operational CoreObject. Pragma is the
immutable originating-work facade over one Deltion. Calliope provides the
representation and local validation. The conceptual runtime contracts
retain Mneme's managed access and coordination and Mnemosyne's authoritative
persistence. The accepted Deltion transaction-control design applies within
its existing scope. Execution, Pragmatosis lifecycle, publication, subscription
matching, routing and runtime cache and persistence facilities belong to
separate implementation assignments. [Predecessor][predecessor] · [Undertaking Framework §4.1][framework] · [Deltion reuse assessment][reuse] · [Deltion transaction-control design][transaction]

| Applicable axiom | Design consequence |
| --- | --- |
| AX-04, AX-12 | Calliope owns structural semantics. Applications obtain managed Pragma through the role-specific access contract and work with typed values. |
| AX-05, AX-06, AX-18 | Preserve separate active and durable state. Information authority and credibility remain explicit where applicable, independently of origin, coordinates, cache state and revision. |
| AX-07, AX-08 | Themis authorises managed operations in trusted context. Source attribution and caller authority are separate. Diagnostics identify fields and categories, and governing components retain applicable Kleio evidence. |
| AX-14, AX-15 | Preserve the operational role, undertaking concept, producing instance and exact IU revision as distinct facts. Keep malformed data, absence, denial and an indeterminate result distinct. |
| AX-17 | The assignment defines the model decisions. §8 retains the outstanding integration and architectural correspondence matters. |

The canonical Pragma Data Object describes an input/output envelope and
defers detailed output representation and IU mapping. The model here
specifies the originating Java facade. Produced information retains its
attribution under the governing execution and output contracts.
[Architectural Axioms][axioms] · [Canonical Pragma][canonical-pragma]

## 2. Deltion structure

| Member | Java type | Invariant |
| --- | --- | --- |
| `id` | `UUID` | Required and stable for one operational occurrence. Mneme supplies it at managed creation. Reconstitution preserves the stored UUID. |
| `role` | `Topic` | Required operational CoreObject classification. Preserve its complete ordered entries and versions across same-identity transitions. For this facade the role identifies Pragma. |
| `origin` | `OriginMetadata` | Preserve all established facts with `requirePreservedBy`. A governed transition may complete genuinely unknown facts. |
| `security` | `SecurityMetadata` | Carries immutable requirements. For the initial Pragma role, retain the supplied requirements across revisions. Any change requires a separately governed role rule. Themis evaluates effective authority at managed operations. |
| `coordinates` | `InformationCoordinates` | Four existing logical coordinates, replaceable under governed relocation or ownership rules. |
| `persistenceLifecycle` | `PersistenceLifecycleMetadata` | Mnemosyne establishes a positive Managed Revision. Same-identity replacement cannot remove or regress an established revision. Durable disposition and holds follow the governing contract. |
| `cacheLifecycle` | `CacheLifecycleMetadata` | Mneme supplies facts for the active manifestation. Active Generation is independent of Managed Revision. Restore durable state with the cache facts applicable to the new manifestation. |
| `lastActivity` | Proposed immutable `ActivityMetadata` | Optional `Instant lastCheckInstant` and `Instant lastUpdateInstant`. A `Topic actor` attributes the most recent recorded business check or update and is present exactly when either is recorded. Cache reads, loads, eviction and restore leave business activity unchanged. |
| `roleAttributeData` | `Map<String, String>` | Required, with non-blank case-sensitive keys and non-null values. Copy it defensively. The role validates the map's shape and allowable changes. |

Reuse the five existing metadata value classes individually. The proposed
`DeltionMetadata` is a small immutable parameter group for those five values
and `ActivityMetadata`. Each slot is required. Existing empty values can
describe genuinely unestablished or inapplicable facts when supplied by the
governing boundary. A decoder fails on a missing required slot. Cache and
working facts stay separate from durable state. Grouping local parameters
does not give Deltion the IU aggregate or determine a stored layout.
[Deltion reuse assessment §2][reuse] · [BL-0005 decisions][bl5] · [IU and OperationalMetadata][iu-architecture] · [AX-06][ax06]

Implement logical mutability using complete replacement representations under
one UUID. A final Deltion class validates common structure and successor
invariants. Role validation lives outside Deltion and runs on assembly and
before a candidate can enter the governed transition path. An invalid
candidate leaves the previous representation intact. Accessors return
immutable values, including any read-only attribute snapshot needed by
storage adapters. Deltion has no role-specific fields or behaviour.

## 3. Pragma facade and reference types

The final `Pragma` class composes one validated Deltion and exposes four
read-only instance methods.

```text
UUID id()
Topic concept()
SoftwareComponentInstanceReference whereFrom()
InformationUnitReference input()
```

| Property | Binding |
| --- | --- |
| `id()` | The Deltion UUID identifies the occurrence. Two occurrences can share an undertaking concept, source and input while retaining distinct UUIDs. |
| `concept()` | The undertaking concept for this occurrence, read from its role-specific attributes. Its complete Topic is independent of the Topic in `Deltion.role`. The role governs recognition of the Pragma envelope. The concept describes the undertaking. Assembly and restoration validate each on its own terms. |
| `whereFrom()` | One `SoftwareComponentInstanceReference` naming the particular producing software-component instance. Its identity is distinct from origin metadata, any receiving component and any role, credential or evidence of authority. |
| `input()` | One `InformationUnitReference` naming an IU at an exact authoritative Managed Revision. It carries descriptive concept context with the IU UUID and revision. The facade and reference expose no IU or Content materialisation. |

Both references are immutable Calliope values. Their fields are required.
Their value equality and hashing include every field and the complete ordered
Topic entries, including versions. Use `Topic.getEntries()` for complete
comparison. `Topic.equals()` and its hash deliberately ignore versions.
A reference's value comparison preserves the full assertion. Referent
identity and validation follow the rules below. [Naming identity][naming-identity]

### 3.1 SoftwareComponentInstanceReference

| Member | Java type | Meaning |
| --- | --- | --- |
| `solutionName` | `String` | Case-sensitive solution namespace. Registration of the namespace and attribution of an instance belong to the governing runtime. |
| `concept` | `Topic` | The complete versioned software-component concept. |
| `id` | `UUID` | Identifies the specific instance under its solution and component concept. |

`name()` uses `concept.getName()`, the ordered Topic values joined with
periods. For the example in §4 it returns
`Ponos.WorkflowGroup.AdmissionServices.AdmissionParser`. The conceptual
reference reads as `[SolutionName]:[Concept].[UUID]`. It expresses logical
identity. Any network location is a separate runtime concern.

### 3.2 InformationUnitReference

| Member | Java type | Meaning |
| --- | --- | --- |
| `concept` | `Topic` | The complete versioned IU Topic. Must correspond to the Topic of the exact referenced IU representation. |
| `id` | `UUID` | The IU's sole stable instance identifier. |
| `managedRevision` | `long` | The exact positive Mnemosyne-established Managed Revision of that IU. |

`name()` uses `concept.getName()`. Neither reference's friendly name
is suitable for parsing or identity comparison. A record with a different
concept may still assert the same IU UUID and revision. This is a conflicting
assertion if the IU proves a different concept.

The current IU supplies `getInformationConcept()`, `getId()` and
`getMetadata().getPersistenceLifecycle().getManagedRevision()`. For a
governed full or summary read, compare all three using complete Topic entries
and the exact authoritative revision. An unestablished revision cannot produce
an exact reference. A local candidate carrying the expected revision for a
subsequent write does not prove that its local content belongs to that
authoritative revision. If the governing read returns a newer revision or an
inconsistent concept, it cannot satisfy this reference. Calliope can check
the shape of the reference locally. The managed boundary establishes
authenticity and exact referent correspondence. [IU Java model][iu-java] · [IU revisions][iu-revisions]

### 3.3 Facade and lifetime guarantees

The facade stores a private final Deltion reference and projects the typed
attributes from a complete validated representation. Each accessor performs a
local read. Pragma exposes neither the Deltion nor its metadata or map. It
has no setters, result accessors (`output()` or `outcome()`), transaction
operations, persistable subclass hierarchy or common facade interface.

Every governed same-identity transition checks the full role and the exact
canonical Pragma attribute map against the predecessor. This fixes all four
Pragma properties across representations, including version-only changes
to Topics inside references. Metadata can undergo governed replacement
independently of the Pragma properties.

## 4. Canonical role attributes and reference text

Use exactly three case-sensitive keys. Key order is immaterial. Deltion's
common `id` and `role` are stored separately. In the grammar below, square
brackets delimit placeholders. The periods and colon outside placeholders
are literal separators.

| Key | Canonical string |
| --- | --- |
| `concept` | `[Topic]` using `Topic.getCanonicalNameWithVersion()`. |
| `whereFrom` | `[SolutionName]:[Topic].[UUID]`. |
| `input` | `[Topic].[UUID].[ManagedRevision]`. |

- **Topic.** Use the existing versioned canonical writer and strict
  `Topic.fromCanonicalNameWithVersion(...)` reader. Preserve ordered
  qualifiers, values, versions and the difference between an absent version
  and any valid present version. Apply the existing 32 KiB canonical UTF-8
  Topic limit. Do not add a second escape layer.
- **SolutionName.** Use the proposed case-sensitive ASCII namespace token
  `[A-Za-z][A-Za-z0-9._-]{0,63}`. This permits the colon to separate the
  namespace from the Topic. Reject empty, overlong or invalid tokens.
  Preserve the exact spelling. No case folding or trimming applies.
- **UUID.** Require exactly 36 ASCII characters in lowercase hyphenated
  `UUID.toString()` form. Check the spelling as well as parsing so that
  permissive UUID parsing cannot accept a noncanonical input.
- **ManagedRevision.** Require 1–19 ASCII decimal digits, beginning with
  `1`–`9`, and a value in `1..Long.MAX_VALUE`. Reject absent or malformed
  text, leading zeroes, signs, whitespace and overflow.

For `whereFrom`, take the namespace before the first colon and the UUID
after the last period. For `input`, take the revision after the last period
and the UUID between the last two periods. Pass the enclosed Topic text
unchanged into the existing Topic parser. The UUID and revision alphabets
contain no periods, so both suffix splits are independent of Topic entry
separators and escaped periods. The first colon precedes any version or
escaped delimiter in the Topic. Validate each component and require exact
re-emission of the complete reference. Check length before parsing, with the
Topic cap plus the bounded namespace, suffix and separators as applicable.
Use the same `toCanonicalString()` and `fromCanonicalString(String)`
semantics for standalone reference values and map entries. Typed creation
applies the same field bounds before emitting canonical text.

Illustrative stored values use independent Topics. They allocate no vocabulary.

```text
concept   = Domain=ICT.Scope:1\.0=Undertakings.Entity=AdmissionReview
whereFrom = Harmonia:Component=Ponos.Group=WorkflowGroup.Service=AdmissionServices.Component:2\.4=AdmissionParser.550e8400-e29b-41d4-a716-446655440000
input     = System=Harmonia.Concept:2\.1=Observation.123e4567-e89b-12d3-a456-426614174000.42
```

The input name is `Harmonia.Observation`. The references reuse Topic
canonicalisation and the UUID spelling already used by the IU relationship
mechanism. They carry no relationship role or URI scheme. When a separate
approved XML carrier needs a structured Topic, reuse `NamingXmlCodec` and
preserve its complete entries and versions. A carrier that holds the map
preserves its strings as values using that carrier's escaping rules.
[Naming canonical text][naming-text] · [Naming XML][naming-xml] · [Internal IU target spelling][relationship-java]

Reject missing, extra and incorrectly cased map keys, and duplicates at the
record reader before a map could collapse them. Decode the complete payload
before exposing any facade. Role and schema selection must use the explicitly
expected role Topic, including its versions, independently of the undertaking
concept. Support for legacy records or additional role schemas requires an
explicit compatibility binding.

## 5. Validating assembly and reconstitution

Use a small public Calliope model API for adapters. Keep the Deltion and Pragma
constructors private to their validating assembly paths. The proposed final
`PragmaAssembly` is bound at construction to
the complete expected Pragma role Topic supplied by the integration
configuration. A role accepted by this assembly is relative to that supplied
binding. The application access path selects the governed binding independently
of caller attributes and stored data. Calliope can use a fixture Topic for
model tests pending allocation of the deployed role vocabulary.

| Proposed operation | Model contract |
| --- | --- |
| `Deltion assemble(UUID id, Topic concept, SoftwareComponentInstanceReference whereFrom, InformationUnitReference input, DeltionMetadata metadata)` | Use the bound role and supplied UUID. Validate common fields and typed reference values, then generate and validate the complete canonical role map. Return a complete detached representation. |
| `Deltion restore(UUID expectedId, UUID storedId, Topic storedRole, Map<String, String> attributes, DeltionMetadata metadata)` | Require ID and full role correspondence. Copy and strictly decode the supplied fields and apply the same common and role checks as creation. Preserve the UUID and other stored facts. |
| `Pragma project(Deltion value)` | Validate role and attributes against the bound role and return the four typed read-only properties. |
| `Deltion replaceMetadata(Deltion current, DeltionMetadata metadata)` | Build a complete successor with the established UUID, role and attributes. Apply the same transition checks before returning it. |
| `void validateTransition(Deltion current, Deltion proposed)` | Validate both complete representations, then check UUID, full role, canonical Pragma attributes, preserved origin, fixed security requirements and non-regressing persistence lifecycle. Validate Pragma properties even when the proposed record was separately assembled. Reject the entire candidate on error. |

For the fixed Pragma security rule, compare complete requirement Topics because
`Topic.equals()` omits versions. For detached representations,
Deltion's read-only attributes may support adapter-controlled interchange.
Applications use `PragmaCache` for managed object access. Any code that calls
the model API can obtain a detached value. The right to register, authorise,
publish to the cache or persist that value derives from the governed runtime
operation. The model takes no runtime credentials, uses no reflection,
module export rules or package-placement workaround, and imports no Mneme,
Mnemosyne, Infinispan or workflow types. Registration and authoritative
history are responsible for enforcing the successor rule across stored
revisions. A single-record restore establishes structural validity.

## 6. Conceptual managed access and failure behaviour

```java
Pragma pragma = PragmaCache.create(concept, whereFrom, input);
Pragma existing = PragmaCache.get(pragma.id());
```

`PragmaCache` delegates both calls to Mneme's `DeltionCacheClient`.
Mneme uses established caller context, obtains the applicable Themis decision,
supplies governing metadata, coordinates registration and any transaction,
and verifies source attribution and exact IU reference correspondence where
required. Mnemosyne establishes authoritative durable state. On retrieval the
client checks the requested UUID and expected role before exposing the
typed projection. The snippets show the successful result. Disclosure and
factual operational outcomes follow the governing access contract.
[Mneme PragmaFactory][factory] · [Qualified H10 construction][routing] · [Accepted Mneme–Mnemosyne interaction][persist]

| Condition | Required behaviour |
| --- | --- |
| Missing or invalid typed input | Reject before admitting a valid candidate. Return safe field/category diagnostics. |
| Inconsistent record or reference assertion | Reject wrong role and requested UUID mismatches locally. Exact-IU mismatch in a governed resolution is a runtime failure with its own disclosure treatment. |
| Missing, malformed or unsupported stored attributes | Reject the complete representation and return no partial facade. Preserve the distinction from an absent UUID or denial. Leave the stored data available for governed diagnosis. |
| Same-identity change to established Pragma properties | Reject the entire candidate. Preserve the previous complete representation. |
| Denied access, exact revision unavailable or managed effect indeterminate | Preserve the factual state under governing disclosure and recovery rules. Do not substitute a newer revision or blindly repeat an uncertain create. |

Follow Calliope's existing field/category pattern, including `MISSING_INPUT`,
`INVALID_INPUT`, `INCONSISTENT_INPUT` and `IMMUTABILITY_VIOLATION`. Include
operation context for trusted stored-data diagnosis. Keep rejected text, raw
references and other potentially sensitive values out of diagnostic messages.
[Existing model diagnostics][model-errors] · [AX-15][ax15]

## 7. Unit-test acceptance criteria

Use independent expected fixtures in Calliope tests, with no running services.

| Area | Observable acceptance criteria |
| --- | --- |
| Role and concept | Accept a fixture with different role and undertaking Topics and preserve the complete versioned entries of both. Reject a wrong stored role and a version-only mismatch with the bound role. Use neither Topic to reconstruct the other. |
| Construction and identity | Expose the exact Deltion UUID, undertaking concept, producing reference and IU reference. Distinct Deltion UUIDs give distinct occurrences with the same other values. Reconstitution preserves the supplied stored UUID and rejects a requested-ID mismatch. Reject each missing required property and metadata slot. |
| Friendly names and complete value comparison | Assert `Ponos.WorkflowGroup.AdmissionServices.AdmissionParser` and `Harmonia.Observation` for the §4 fixtures. Preserve the full reference tuples in value equality and hashing. Version-only Topic differences yield different reference values even where the friendly names agree. |
| Canonical references and map | Assert the exact three keys and independent encoded fixtures. Round-trip both references and the map with versioned and unversioned entries, Unicode and escaped delimiters. Include a Topic whose final value ends in a period. Check complete entries and exact re-emission. Key order has no effect. Exercise the existing Naming XML codec for a structured Topic fixture if used by a carrier. |
| Invalid and noncanonical values | Reject missing or extra keys, mixed-case keys, duplicates before map collapse, null values, bad Topic escapes, invalid or oversized namespace tokens, missing fields, ambiguous or extra separators, malformed or uppercase UUIDs, and boundary violations. Invalid stored input produces no usable Pragma. |
| IU reference fidelity | Accept revisions `1` and `Long.MAX_VALUE`. Reject an absent revision, `0`, negatives, signs, leading zeroes, whitespace, non-ASCII digits and overflow. Preserve different exact revisions under one IU UUID. A fixture showing the same UUID and revision with a different IU concept, including a version-only difference, fails the complete referent comparison. |
| Immutability and transitions | Reject same-identity changes to role, undertaking concept, source namespace, source concept or UUID, input concept, IU UUID or revision. Cover version-only changes inside each Topic and separately assembled invalid successors. A valid metadata replacement preserves all four properties. A separate test role can accept a valid role attribute transition. |
| Metadata and defensive copies | Mutating the source map after restore cannot alter stored or projected values. The adapter's read-only attributes and metadata expose no mutable aliases. Preserve established origin and complete security requirements. Reject revision regression or removal. Cache lifecycle replacement does not alter business activity or the pinned input revision. |
| API boundaries and diagnostics | An adapter in another package can call the public validating API using ordinary Java and gets only a detached value. The facade has only read-only work properties, with no map, setters, result or transaction access. Calliope's model depends only on Calliope/JDK types. Failures identify the safe field/category and, for stored-data failures, the operation. |

## 8. Implementation qualifications and outstanding decisions

The model revision applies the accepted role separation, reference shapes
and structural assembly boundary. The three-key map, delimited text grammar,
namespace lexical profile and assembly signatures are proposed implementation
bindings for review.

- **Deployed vocabulary and producer identity.** Confirm the exact
  case-sensitive Pragma role Topic and deployed version, the approved
  undertaking vocabularies, and how the owning runtime assigns and verifies
  solution namespaces and instance UUIDs. The model carries all required
  information and accepts an explicit role binding. Earlier Tasks Scope
  proposals establish no deployed literal. [Framework §4.2][framework-topics]
- **Governed creation and reference evidence.** Specify required origin,
  coordinates, authority, security and activity attribution in Mneme's
  creation context, and the evidence for exact source and IU-revision
  resolution. Calliope reuses the accepted metadata values and exact revision
  meaning. [Deltion reuse assessment][reuse] · [IU revisions][iu-revisions]
- **Architecture and storage correspondence.** The originating Java facade
  and canonical input/output envelope still need governed correspondence
  for broader integration with the Task family. An exact Deltion transport
  or storage format and any compatibility treatment for earlier representations
  belong to their respective integration work. [Canonical Pragma][canonical-pragma] · [Predecessor][predecessor]

## 9. Review provenance

The [reconciliation report][report] records the incorporated decisions,
implementation choices and verification. Draft.000.002 and its report
preserve the reviewed predecessor. [Architecture Review Praxis][review]

[baseline]: ../register/1.1.26/hcrl-1.1.26-001.complete.md
[predecessor]: DRP-Calliope-Pragma-Information-Model.Draft.000.002.md
[framework]: DRP-Harmonia-Undertaking-and-Execution-Framework.Draft.000.009.md#41-undertaking-hierarchy-and-information-contract
[framework-topics]: DRP-Harmonia-Undertaking-and-Execution-Framework.Draft.000.009.md#42-concept-topics
[reuse]: DRP-Deltion-and-DeltionCache-Architecture-Reuse-Assessment.Draft.004.md
[transaction]: DRP-Deltion-Transaction-State-Representation-Comparison.Draft.000.001.md#8-accepted-transaction-control-design-and-r1r2-implementation
[axioms]: ../../governance/architectural-axioms.md
[canonical-pragma]: ../../continuum/application/data-object/27ad143e7c784e378556af8a57c438f7.md#architectural-content
[bl5]: ../register/software-0.1.0/hcrl-software-0.1.0-011.complete.md#design-decisions
[iu-architecture]: ../register/1.1.25/hcrl-1.1.25-001.complete.md#dr-2
[iu-revisions]: ../register/1.1.25/hcrl-1.1.25-001.complete.md#dr-4
[ax06]: ../../continuum/motivation/principle/952c3b6148ce4fce94b69f99a0c2fec7.md#architectural-content
[ax15]: ../../continuum/motivation/principle/ef8abbaec37e4890ad78b9f263e67906.md#architectural-content
[routing]: DRP-Petasos-Routing-and-Reconciliation.Final.001.md#21-h10--originating-pragma-creation
[naming-identity]: DRP-Topic-and-TopicMask.Final.003.md#1-topic-identity-and-structure
[naming-text]: DRP-Topic-and-TopicMask.Final.003.md#3-topic-names-and-strict-canonical-parsing
[naming-xml]: DRP-Topic-and-TopicMask.Final.003.md#logical-records-and-xml-encoding
[factory]: ../../continuum/application/application-component/75e77d8dfd1d4870aa6151485d28d1dd.md#architectural-content
[persist]: ../register/1.1.24/hcrl-1.1.24-001.complete.md#dr-1
[review]: ../../governance/architecture-review-praxis.md
[iu-java]: ../../../calliope/src/main/java/net/fhirfactory/harmonia/model/core/information/entity/InformationUnit.java
[relationship-java]: ../../../calliope/src/main/java/net/fhirfactory/harmonia/model/core/information/entity/datatypes/InformationUnitRelationship.java
[model-errors]: ../../../calliope/src/main/java/net/fhirfactory/harmonia/model/core/information/entity/datatypes/InformationModelException.java
[report]: DRP-Calliope-Pragma-Information-Model.Reconciliation-Report.Draft.000.003.md
