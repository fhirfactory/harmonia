<!-- Copyright (c) 2026 Mark Hunter. SPDX-License-Identifier: GPL-3.0-or-later -->

# Common identification for InformationUnit and Element · 000.002

Architecture 1.1.51/001 · [DR-2.03](../../../../review/1.1.51/hcrl-1.1.51-001.pending.md#dr-2-03) · [Solution Architect decision](../before/ai-agent-tasks/unresolved-dr-2-03-identification.md) · [Prior assessment](common-identification-impact.v000.001.md) · [Compatibility evidence](uuid-compatibility-proposal.v000.001.md).

Option A accepted with qualifications 1–11. This revision carries the common contract and updates the proposed canonical passages, superseding the fixed-prefix proposals for review. The precise default mapping remains pending. Architecture 1.1.50 remains authoritative. No normative changes applied.

## Proposed common contract for Calliope-Models

1. Every InformationUnit and HCIM Element, including specialisations, has one authoritative `Topic id` and zero or more `List<String> alternateNames`. Use the complete ordered Concept Topic as prefix, preserving all qualifiers, values and optional versions. Append exactly one terminal entry. Use qualifier `Instance` with no entry version, consistent with the existing Calliope component leaf. This borrows only the spelling. Component Role, deployment context and generation rules do not apply.
2. Represent all 128 UUID bits in standard byte order through the common Calliope utility. Require exactly 22 case-sensitive unpadded Base64url characters, 16 decoded octets and exact re-encoding. Use no prefix, suffix, marker or padding. Hyphen and underscore are ordinary alphabet characters. Reject malformed or inconsistent inputs. Conversion and field policy remain outside Topic. Retain native UUID semantics and issuance controls. No second independently writable identity.
3. Compare identities by the complete ordered qualifier/value path. Versions remain significant for exact reconstruction and applicable reference or snapshot comparisons. Neither UUID alone nor an alternate name proves Topic equality. Preserve matching, hierarchy, hashing and ordering without implicit conversion, normalisation or aliases. Keep object identity distinct from snapshot value equality and Java object occurrence.
4. Preserve the Id across edits, storage, reconstruction and revisions of the same object. Deriving a distinct successor requires a new identity. A different qualifier/value prefix means a different Id even with identical UUID bits. Do not silently reclassify an existing identity. Reject conflicting bindings for resolution and return any required reclassification or unresolved reuse to the owner for adjudication. No global registry is implied.
5. Derive names through the Id. Keep alternate names as separate descriptive, business or supplied text. Permit duplicates and preserve list order and multiplicity. They never participate in identity, aliasing or automatic lookup. Keep descriptions, external identifiers, qualified local handles and digest descriptors distinct. No need for six forwarding methods.
6. Exact IU references must establish the Id and positive Managed Revision, preserving applicable entry versions. A contract may carry losslessly reconstructible parts. Require authoritative corroboration where a part is missing. Deny ambiguous resolution and retain the original assertion. Keep UUID URNs and external representations within their governed syntax.
7. Preserve DR-2 and every DR-2.01 qualification. DR-2.03 supersedes the universal fixed IU designation prospectively. Use the actual Concept path. The old projection follows only when the Concept values really are `harmonia.mneme.iu`. Do not force that Concept, invent a second designation, or treat a historical string as an alias.
8. Before activation prove the applicable Concept assignments, identity continuity, reference correspondence, reader coverage and recovery. DR-2.02 remains separate. No historical identifier gains a new spelling through this proposal.

### Construction and reconstruction · proposed Calliope wording under qualifications 9–11

| Context | Required treatment |
| --- | --- |
| New identity, no explicit Concept | Derive the Concept once from the fully qualified concrete model class name through the common Calliope mapping. Append a newly generated UUID. |
| New identity, explicit Concept | Preserve the complete supplied Concept including versions. Append a newly generated UUID. A malformed supplied Concept cannot trigger default derivation. |
| Deserialisation, persistence reconstruction or revision | Preserve the existing authoritative Id Topic including entry versions. Never run default derivation or generate a replacement UUID. Class rename, package move or implementation substitution does not affect that Id. |

A derived successor that is a distinct object follows new identity rules. Establish the context before construction. Do not infer a new object from missing persisted identity. For historical records lacking a complete Id apply the evidenced boundary contract and preserve uncertainty under DR-2.01. No automatic conversion from a bare UUID or name. Neither model family needs a registry, mandatory annotations or per-class naming configuration.

### Default mapping · DR-2.03.01 pending

**Option A (recommended).** Map each package segment in declaration order to an unversioned `Package` entry and each enclosing named class followed by the concrete class to an unversioned `Class` entry. For a top-level class there is one Class entry. Use the Java canonical model name and declaration boundaries, preserving spelling and case. No binary-name splitting on dollar signs. The unqualified Concept name reproduces the fully qualified name. Package and enclosing-class boundaries remain available for hierarchy and matching. Repeated qualifiers are permitted by Topic.

For `net.fhirfactory.harmonia.model.core.information.entity.InformationUnit`, the proposed Id shape is

```text
Package=net.Package=fhirfactory.Package=harmonia.Package=model.Package=core.Package=information.Package=entity.Class=InformationUnit.Instance=<uuid22>
```

For `net.fhirfactory.harmonia.model.cim.archimate.Grouping`, the proposed Concept is

```text
Package=net.Package=fhirfactory.Package=harmonia.Package=model.Package=cim.Package=archimate.Class=Grouping
```

**Option B.** Use one unversioned `Class` entry containing the full canonical name as a single raw value. Canonical rendering escapes embedded periods. This saves depth but limits the entire class name to 256 code points, removes package ancestry and changes display and matching. The same getName() under A and B does not confer Topic equality. Do not switch between conventions based on input size.

**Proposed safeguards for either choice**

1. Use the actual concrete model declaration established by the construction boundary. Never infer it by trimming proxy suffixes, assuming a superclass or consulting the current class during reconstruction. Where no stable canonical model name is available (including anonymous or local classes), require an explicit valid Concept for new construction or fail without issuing an Id.
2. Preserve exact valid spelling. Validate every field, the complete Id and its escaped UTF-8 size before issuance. Reserve one entry and 32 ASCII bytes for `.Instance=` plus the 22-character value. [NamingLimits](../../../../../../calliope/src/main/java/net/fhirfactory/harmonia/model/core/naming/validation/NamingLimits.java) permits 16 entries, 64 code points for qualifiers and present versions, 256 for values and 32 KiB for canonical text. Reject unsupported defaults and require an explicit fitting Concept. Reject overflowing explicit input. No abbreviation, hashing, truncation or alternate mapping.
3. Default derivation supplies only a Concept. Identical qualified class names across class loaders produce the same default Concept. Use an explicit Concept when distinct semantics or continuity for future new objects across package changes is required. Never grant authority, infer a Java class to instantiate or alter existing Ids from this text.

**Static capacity assessment.** Under A, the 71 concrete HCIM subclasses and InformationUnit yield 72 distinct Concept paths. Two complete Ids have depth 8 and 70 have depth 9. Maximum calculated canonical size is 175 bytes with the terminal entry. Longest model name segment is 24 code points. All examined names use plain ASCII letters or digits. This establishes fit for this source population only. Verify named nested classes, proxied construction, absence of a stable class name, explicit override, Unicode rejection, overflow, identical raw names with distinct qualifiers, and exact restoration after relocation in later authorised work.

### Example of unchanged Topic behaviour

For the illustrative Concept `System=Harmonia.Concept:1=Observation` and UUID `00000000-0000-0000-0000-000000000000`, let **U** denote `AAAAAAAAAAAAAAAAAAAAAA`. This illustrates conversion only and supplies no UUID allocation policy.

| Expression on the object | Result with U substituted |
| --- | --- |
| `getId().getName()` | `Harmonia.Observation.U` |
| `getId().getFriendlyName()` | `U` |
| `getId().getDisplayName()` | `Observation-U` |
| `getId().getRelativeName()` | `Instance=U` |
| `getId().getCanonicalName()` | `System=Harmonia.Concept=Observation.Instance=U` |
| `getId().getCanonicalNameWithVersion()` | `System=Harmonia.Concept:1=Observation.Instance=U` |

The friendly name is the UUID text. A business label belongs in alternate names. No projection becomes the authoritative object.

## Proposed canonical amendments against 1.1.50

| Source | Wording and reconciliation on separately authorised application |
| --- | --- |
| [1.1.22 DR-1/2](../../../../register/1.1.22/hcrl-1.1.22-001.complete.md), [1.1.28 DR-1/4](../../../../register/1.1.28/hcrl-1.1.28-001.complete.md) | Explicitly supersede the independent UUID as sole IU identity and the designation-only role of its own Topic prospectively. Preserve atomicity, one representation, Concept classification, reference continuity and version independence. No revival of a separate Topic UUID. Retain historical decisions. |
| [Topic lines 173–179](../../../../../continuum/application/data-object/9e2ffa9b4a1d4422a33c2a4bbcfc86ef.md) | Replace the IU-specific identity and fixed hexadecimal designation sentences with “The Id Topic identifies the InformationUnit under the common Calliope object contract. Its unqualified name is the ordered raw value projection. Topic treats the terminal value as opaque.” Retain coordinate, security, content and revision distinctions. General Topic and TopicMask rules remain unchanged. |
| [Logical IU lines 193–201, 233–241](../../../../../continuum/application/data-object/class/74ec609de1ae498fbf9d13e4ef8c6cbe.md) | Update live association assertions, text and identity diagram together. “The IU has one Id Topic comprising its informationConcept and terminal UUID entry. It carries zero or more alternate names. The Concept remains independently usable for classification.” Retain source lineage and InformationRepresentation. |
| [Business IU lines 402–414](../../../../../continuum/business/business-object/10284034c8534b639284386b064f2c54.md) | “The persistent Id Topic identifies one IU across its revisions. Its names derive from that Topic. Additional business names confer no identity.” Remove conflicting independent-role wording. Keep represented entities, native Content identity and provider IDs distinct. |
| [Calliope realisation](../../../../../continuum/application/application-component/466ad8f75a954c0581b5bba090443849.md#calliope-realisation) and [Guide](../../../../../implementation/Harmonia-Implementation-Guide-Philosophy.md#topic-identification) | Locate the common contract once under Models and reference it from both families. Replace the Guide’s universal prefix with “For a new InformationUnit or Element use the supplied Concept, otherwise derive it from the concrete model class under the common Calliope mapping. Append the unversioned Instance entry. Preserve established Id Topics intact on reconstruction and revision.” No separate canonical HCIM Element contract located by HCIM, InternalReference or ElementDigest search. Do not repurpose an ArchiMate metamodel element, allocate a canonical ID or infer a class hierarchy. |
| [011 DR-1](../../../../review/software-0.1.0/hcrl-software-0.1.0-011.pending.md#dr-1), [registered scope](../../../../register/software-0.1.0/hcrl-software-0.1.0-011.complete.md#design-decisions), [software 0.0.4 DR-1](../../../../review/software-0.0.4/hcrl-software-0.0.4-001.pending.md#dr-1) | Preserve accepted BL-0005 development history and BL-0016 HCIM import. Any engineering change requires new authority. BL-0016 revision 000.006 excludes HCIM redesign. No retroactive change to acceptance. |

## Impact and verification before reliance

Source paths below are relative to [Calliope model](../../../../../../calliope/src/main/java/net/fhirfactory/harmonia/model/) unless named otherwise. This is static workspace evidence. It cannot establish deployed, reflective, generated or external usage exhaustively.

**InformationUnit.** [InformationUnit](../../../../../../calliope/src/main/java/net/fhirfactory/harmonia/model/core/information/entity/InformationUnit.java) is final. No production subclass found. Its builder takes UUID and informationConcept separately. Returning Topic from getId breaks source and binary compatibility. Separate new identity generation from reconstruction in InformationUnitBuilder, MinimumMetadataSuccessorBuilder and clone paths. Current caller-supplied UUIDs cannot silently become new issuance or substitute for stored Ids. Review derivation links and diagnostic rendering. Default InformationUnit construction yields a shared class Concept. Existing domain classifications such as Observation require an explicit Concept to retain their masks and policy meaning. Prove same Id for revisions, fresh Id for successors and preserved alternate names on round trip. Keep concept-only masks on the prefix. Snapshot equality includes versioned Concept and other state. Avoid silently changing it to identity-only equality or logging the new full path.

**Actual naming consumers.** Direct IU getName calls located in InformationUnitIdentityTest, StandardDefinedTopicHierarchyTest and InformationUnitRelationshipTest cover concatenation without separator, revision stability, version omission and rejection as a relationship target. No direct production call identified. The experiment iu-core-object-poc uses UUID getId in IuCodec and IuRepresentations. Recommend retiring the concatenation after dependency review with no default shim or conversion to alternate names. Retain required historical access separately. InformationUnitReference.name() and SoftwareComponentInstanceReference.name() project Concept text. Keep their meaning explicit. InformationUnitDigestEntryNames binds vocabulary keys. Neither those keys nor component identities are IU object names. Earlier 32-digit hex generation is demonstrated, operational issuance remains unresolved. Preserve exact issued material and evidence without speculative codecs.

**HCIM.** [Element](../../../../../../calliope/src/main/java/net/fhirfactory/harmonia/model/cim/Element.java) has digest, local identifiers, internal references and aspects. Its 79 ArchiMate subclasses (71 concrete and eight abstract) and separate abstract CompositeBusinessElement inherit the impact. Existing constructors do not establish the new Id. Test default derivation in no-argument and digest construction, supplied Concepts, explicit reconstruction and nested containment. Preserve the actual concrete model class through construction even for proxy-backed objects. No digest or local identifier supplies the Concept. Preserve findLocal scope, duplicate checks, containment cycle/shared-child detection by occurrence, Local links and relationship endpoints. Snapshot pins an IU revision. Current anchors an authorised current read. Neither becomes an Element Id. Native datatypes and external Reference/Canonical values remain outside this scope.

**References and consumers.** [InformationUnitReference](../../../../../../calliope/src/main/java/net/fhirfactory/harmonia/model/core/operations/entity/datatypes/InformationUnitReference.java) currently uses UUID plus revision with a corroborating Concept. Equality includes all entry versions. OperationalCanonical requires 36-character UUID text. Prove exact reconstruction from the existing tuple where possible. Validate mismatches, stale revision and unavailable evidence. Check PragmaAssembly serialisation, AuthorisationRequestItem, Themis AuthorisationDictionary and generator, RequestValidator and trusted facts. Preserve separate targetIUConcept checks, complete reference comparison and default denial. [InformationUnitRelationship](../../../../../../calliope/src/main/java/net/fhirfactory/harmonia/model/core/information/entity/datatypes/InformationUnitRelationship.java) requires INTERNAL_IU UUID URNs. A UUID-only locator needs a proven unique binding before resolution. Preserve external URI syntax. No new wire format selected.

**Storage and lookup.** Reconcile Mnemosyne reconstruction (Continuum application function 75349a…, component 7985e6… line 1367), access façade 22bdac… line 388, exact reads 298824… line 259, workflow cfe4e0… line 246 and Themis 899d34… line 3188. Verify durable restore, Mneme rebuild, cache and index keys, exact reads, search, audit and replay for same UUID with different prefixes, case differences, version-only differences, duplicate labels and denied access. A native UUID index may locate a candidate only where the full binding is verified. No physical schema change inferred. Keep managed revision, active generation, operational version and native version separate. Protect supplied names and Id text from unauthorised disclosure.

**Simplest arrangement.** Reuse existing Topic construction, navigation and projection code. Centralise the common validation and assembly rules and UUID conversion in Calliope. Allow each existing family to supply its Concept and lifecycle. ComponentInstanceTopics demonstrates the Instance spelling but generates a fresh UUID from a Role and optional placement context. It cannot reconstruct stored object IDs as-is. Keep the Java shape open. NamingLimits currently caps depth at 16 and canonical UTF-8 at 32 KiB. Verify depth 15 plus leaf, depth 16 plus leaf, escaped byte limits and malformed suffixes. Stop affected adoption on overflow without truncation or silent changes to global limits.

**Axiom check.** AX-02/03 preserve external formats and native models. AX-05/06 preserve durable authority and ownership. AX-07/08 protect security and attributable originals. AX-14 distinguishes Id, classification, labels, local navigation and revision. AX-15/17 preserve missing historical evidence, qualifier authority and conflicting mappings. AX-18 keeps resolution with owners. Before incorporation, recover exact DR-2.01 qualifications 1–20 for correspondence as already recorded, apply the DR-2.03 prefix disposition in the review text and reconcile the three descriptions and their assertions together. No application, migration, transition, verification execution or release decision follows.
