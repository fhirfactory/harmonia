<!-- Copyright (c) 2026 Mark Hunter. SPDX-License-Identifier: GPL-3.0-or-later -->

# Architecture 1.1.51/001 · Identification and engineering evolution proposal 000.004

Architecture 1.1.51/001 · [DR-2.03](../../../../review/1.1.51/hcrl-1.1.51-001.pending.md#dr-2-03) · [Solution Architect decision](../before/ai-agent-tasks/unresolved-dr-2-03-identification.md) · [Prior assessment](common-identification-impact.v000.001.md) · [Compatibility evidence](uuid-compatibility-proposal.v000.001.md).

[DR-2.03.01](../../../../review/1.1.51/hcrl-1.1.51-001.pending.md#dr-2-03-01) · [Mapping decision](../before/ai-agent-tasks/unresolved-dr-2-03-01-mapping.md) · [Mapping proposal](common-identification-impact.v000.002.md).

DR-2.03 Option A accepted with qualifications 1–11. This revision carries the common contract and updates the proposed canonical passages, superseding the fixed-prefix proposals for review. DR-2.03.01 Option A accepted with qualifications 1–4. DR-2.02 and DR-4 are adjudicated. Architecture 1.1.50 remains authoritative. No normative changes applied.

[Decision covering both matters](../before/ai-agent-tasks/unresolved-transition-evolution-decisions.md) · [Previous revision](common-identification-impact.v000.003.md)

## DR-2.02 · Direct replacement

**ACCEPT WITH QUALIFICATIONS.** The four accepted qualifications follow unchanged. The reader-first transition and coordinated cutover proposals are withdrawn. Apply the identification provisions below to the current integrated solution. Historical descriptions and tests supply provenance only unless an applicable obligation is explicitly retained.

1. Replace the superseded IU and Element identification model across the current solution. Preserve DR-2 encoding, DR-2.01 common conversion and applicable retained obligations, and DR-2.03 and DR-2.03.01 in full. Use one authoritative Id Topic. Remove independent IU name construction and the fixed designation. No compatibility alias.
2. Within separately authorised work, replace affected descriptions, APIs, consumers, references, persistence and interchange bindings, fixtures, tests and documentation as a coherent whole. Keep current external standards, security and explicitly retained contracts. Current Ids must survive reconstruction, revision and implementation substitution exactly. A current reference must resolve the intended Id and applicable Managed Revision or preserve failure and uncertainty.
3. Apply [000.003](common-identification-impact.v000.003.md) for current behaviour. Supersede any implied requirement to prove absence of legacy use, preserve old parsers, replay obsolete fixtures or establish historical reader readiness before replacement. DR-2.01 evidence preservation continues. Historical findings and unresolved original wording remain attributable provenance, without generating legacy engineering work.
4. Verify the exact integrated candidate against current requirements, including construction and reconstruction, Topic and TopicMask semantics, reference integrity, security, affected consumers, regression, integration and conformance. Preserve decision history, applicable original acceptance and verification evidence, test correspondence and historical release substantiation. No implementation or release authority follows.

## Proposed common contract for Calliope-Models

1. Every InformationUnit and HCIM Element, including specialisations, has one authoritative `Topic id` and zero or more `List<String> alternateNames`. Use the complete ordered Concept Topic as prefix, preserving all qualifiers, values and optional versions. Append exactly one terminal entry. Use qualifier `Instance` with no entry version, consistent with the existing Calliope component leaf. This borrows only the spelling. Component Role, deployment context and generation rules do not apply.
2. Represent all 128 UUID bits in standard byte order through the common Calliope utility. Require exactly 22 case-sensitive unpadded Base64url characters, 16 decoded octets and exact re-encoding. Use no prefix, suffix, marker or padding. Hyphen and underscore are ordinary alphabet characters. Reject malformed or inconsistent inputs. Conversion and field policy remain outside Topic. Retain native UUID semantics and issuance controls. No second independently writable identity.
3. Compare identities by the complete ordered qualifier/value path. Versions remain significant for exact reconstruction and applicable reference or snapshot comparisons. Neither UUID alone nor an alternate name proves Topic equality. Preserve matching, hierarchy, hashing and ordering without implicit conversion, normalisation or aliases. Keep object identity distinct from snapshot value equality and Java object occurrence.
4. Preserve the Id across edits, storage, reconstruction and revisions of the same object. Deriving a distinct successor requires a new identity. A different qualifier/value prefix means a different Id even with identical UUID bits. Do not silently reclassify an existing identity. Reject conflicting bindings for resolution and return any required reclassification or unresolved reuse to the owner for adjudication. No global registry is implied.
5. Derive names through the Id. Keep alternate names as separate descriptive, business or supplied text. Permit duplicates and preserve list order and multiplicity. They never participate in identity, aliasing or automatic lookup. Keep descriptions, external identifiers, qualified local handles and digest descriptors distinct. No need for six forwarding methods.
6. Exact IU references must establish the Id and positive Managed Revision, preserving applicable entry versions. A contract may carry losslessly reconstructible parts. Require authoritative corroboration where a part is missing. Deny ambiguous resolution and retain the original assertion. Keep UUID URNs and external representations within their governed syntax.
7. Preserve DR-2 and every DR-2.01 qualification. DR-2.03 supersedes the universal fixed IU designation prospectively. Use the actual Concept path. The old projection follows only when the Concept values really are `harmonia.mneme.iu`. Do not force that Concept, invent a second designation, or treat a historical string as an alias.
8. Before activation prove the applicable Concept assignments, identity continuity, reference correspondence, reader coverage and recovery. Use the current integrated solution as the verification scope under DR-2.02. No historical identifier gains a new spelling through this proposal.

### Construction and reconstruction · proposed Calliope wording under qualifications 9–11

| Context | Required treatment |
| --- | --- |
| New identity, no explicit Concept | Derive the Concept once from the fully qualified concrete model class name through the common Calliope mapping. Append a newly generated UUID. |
| New identity, explicit Concept | Preserve the complete supplied Concept including versions. Append a newly generated UUID. A malformed supplied Concept cannot trigger default derivation. |
| Deserialisation, persistence reconstruction or revision | Preserve the existing authoritative Id Topic including entry versions. Never run default derivation or generate a replacement UUID. Class rename, package move or implementation substitution does not affect that Id. |

A derived successor that is a distinct object follows new identity rules. Establish the context before construction. Do not infer a new object from missing persisted identity. No automatic conversion from a bare UUID or name. Neither model family needs a registry, mandatory annotations or per-class naming configuration.

### Default mapping · proposed Calliope-Models wording under DR-2.03.01

For a new identity without an explicit Concept, map each Java package segment in package hierarchy order to an unversioned `Package` entry and each enclosing named class followed by the concrete class to an unversioned `Class` entry. For a top-level class there is one Class entry. Use the Java canonical model name and declaration boundaries, preserving spelling and case. No binary-name splitting on dollar signs. The unqualified Concept name reproduces the fully qualified name. Package and enclosing-class boundaries remain available for hierarchy and matching. Repeat the literal qualifiers Package and Class without numbering. Append the unversioned Instance entry only after the Concept is complete. Preserve all existing Topic and TopicMask semantics.

For `net.fhirfactory.harmonia.model.core.information.entity.InformationUnit`, the proposed Id shape is

```text
Package=net.Package=fhirfactory.Package=harmonia.Package=model.Package=core.Package=information.Package=entity.Class=InformationUnit.Instance=<uuid22>
```

For `net.fhirfactory.harmonia.model.cim.archimate.Grouping`, the proposed Concept is

```text
Package=net.Package=fhirfactory.Package=harmonia.Package=model.Package=cim.Package=archimate.Class=Grouping
```

**Accepted qualifications**

1. Use the actual concrete model declaration established by the construction boundary. Never infer it by trimming proxy suffixes, assuming a superclass or consulting the current class during reconstruction. Where no stable canonical model name is available (including anonymous or local classes), require an explicit valid Concept for new construction or fail without issuing an Id.
2. Preserve exact valid spelling. Validate every field, the complete Id and its escaped UTF-8 size before issuance. Reserve one entry and 32 ASCII bytes for `.Instance=` plus the 22-character value. [NamingLimits](../../../../../../calliope/src/main/java/net/fhirfactory/harmonia/model/core/naming/validation/NamingLimits.java) permits 16 entries, 64 code points for qualifiers and present versions, 256 for values and 32 KiB for canonical text. Reject unsupported defaults and require an explicit fitting Concept. Reject overflowing explicit input. No abbreviation, hashing, truncation or alternate mapping.
3. Default derivation supplies only a Concept. Identical qualified class names across class loaders produce the same default Concept. Use an explicit Concept when distinct semantics or continuity for future new objects across package changes is required. Never grant authority, infer a Java class to instantiate or alter existing Ids from this text.
4. For a named nested class use one Class entry per enclosing named declaration from outermost to innermost, followed by the concrete Class entry. Never insert a Java binary-name `$` separator. Require an explicit Concept when reliable named-class derivation is unavailable.

**Static capacity assessment.** Under A, the 71 concrete HCIM subclasses and InformationUnit yield 72 distinct Concept paths. Two complete Ids have depth 8 and 70 have depth 9. Maximum calculated canonical size is 175 bytes with the terminal entry. Longest model name segment is 24 code points. All examined names use plain ASCII letters or digits. This establishes fit for this source population only.

### Verification obligations before transition

These are required demonstrations for later authorised engineering. No runtime outcome is claimed. Use both families where applicable. In the examples U denotes the actual fresh, validated 22-character leaf value.

| Condition | Required observation |
| --- | --- |
| New ordinary class without explicit Concept | For InformationUnit and Grouping compare every qualifier and raw value with the examples above. Two new objects of one class have the same Concept and distinct fresh UUIDs. The Id parent is the Concept. |
| Named nested class | For member Component of net.fhirfactory.harmonia.Observation expect `Package=net.Package=fhirfactory.Package=harmonia.Class=Observation.Class=Component.Instance=U`. Repeat with two enclosing classes. Verify ordering, exact case and no binary separator or numbered qualifiers. Confirm a matching literal mask selects the path and a changed qualifier fails. |
| Explicit Concept | Supply a versioned Concept unrelated to the Java package. Preserve every entry and version, append one fresh Instance and omit all default entries. Invalid explicit input fails without default derivation. |
| Proxy or unstable name | A known underlying concrete declaration yields the same Concept as direct construction. For anonymous, local or unresolved proxy classes lacking a reliable name, prevent issuance until a valid explicit Concept is supplied. Verify distinct business Concepts can distinguish identical class names. |
| Capacity and spelling | Verify 15 valid Concept entries plus Instance fit and 16 plus Instance fail. Exercise 256 and 257 code point values, allowed mixed case and Unicode, prohibited characters and the complete escaped UTF-8 bound. Preserve exact valid text. Require a fitting explicit Concept for an unrepresentable default. No partial issuance, truncation or fallback. |
| Reconstruction, revision and relocation | Restore a stored Id after renaming, changing package or substituting implementation. Compare every entry and version. Neither default derivation nor new UUID issuance occurs. Missing or contradictory historical evidence remains unresolved. A distinct successor receives a new Id. |
| Projection and lookup | Verify six projections, hierarchy, equality, hashing, ordering and TopicMask behaviour. Duplicate alternate names leave identity unchanged. Confirm exact Id and revision resolution and refusal of ambiguous UUID-only references. |

Retain input declarations, supplied and restored entries, versioned output, expected and actual comparisons, rejection evidence and reader versions with the later authorised verification. Protect sensitive text.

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
| [Calliope realisation](../../../../../continuum/application/application-component/466ad8f75a954c0581b5bba090443849.md#calliope-realisation) and [Guide](../../../../../implementation/Harmonia-Implementation-Guide-Philosophy.md#topic-identification) | Include the default mapping and four qualifications above in the common contract once under Models and reference it from both families. Replace the Guide’s universal prefix with “For a new InformationUnit or Element use the supplied Concept, otherwise derive it from the concrete model class under the common Calliope mapping. Append the unversioned Instance entry. Preserve established Id Topics intact on reconstruction and revision.” No separate canonical HCIM Element contract located by HCIM, InternalReference or ElementDigest search. Do not repurpose an ArchiMate metamodel element, allocate a canonical ID or infer a class hierarchy. |
| [011 DR-1](../../../../review/software-0.1.0/hcrl-software-0.1.0-011.pending.md#dr-1), [registered scope](../../../../register/software-0.1.0/hcrl-software-0.1.0-011.complete.md#design-decisions), [software 0.0.4 DR-1](../../../../review/software-0.0.4/hcrl-software-0.0.4-001.pending.md#dr-1) | Preserve accepted BL-0005 development history and BL-0016 HCIM import. Any engineering change requires new authority. BL-0016 revision 000.006 excludes HCIM redesign. No retroactive change to acceptance. |

## Impact and verification before reliance

Source paths below are relative to [Calliope model](../../../../../../calliope/src/main/java/net/fhirfactory/harmonia/model/) unless named otherwise. This is static workspace evidence. It cannot establish deployed, reflective, generated or external usage exhaustively.

**InformationUnit.** [InformationUnit](../../../../../../calliope/src/main/java/net/fhirfactory/harmonia/model/core/information/entity/InformationUnit.java) is final. No production subclass found. Its builder takes UUID and informationConcept separately. Returning Topic from getId breaks source and binary compatibility. Separate new identity generation from reconstruction in InformationUnitBuilder, MinimumMetadataSuccessorBuilder and clone paths. Current caller-supplied UUIDs cannot silently become new issuance or substitute for stored Ids. Review derivation links and diagnostic rendering. Default InformationUnit construction yields a shared class Concept. Existing domain classifications such as Observation require an explicit Concept to retain their masks and policy meaning. Prove same Id for revisions, fresh Id for successors and preserved alternate names on round trip. Keep concept-only masks on the prefix. Snapshot equality includes versioned Concept and other state. Avoid silently changing it to identity-only equality or logging the new full path.

**Actual naming consumers.** Direct IU getName calls located in InformationUnitIdentityTest, StandardDefinedTopicHierarchyTest and InformationUnitRelationshipTest cover concatenation without separator, revision stability, version omission and rejection as a relationship target. No direct production call identified. The experiment iu-core-object-poc uses UUID getId in IuCodec and IuRepresentations. Retire the concatenation without a compatibility shim or conversion to alternate names. InformationUnitReference.name() and SoftwareComponentInstanceReference.name() project Concept text. Keep their meaning explicit. InformationUnitDigestEntryNames binds vocabulary keys. Neither those keys nor component identities are IU object names. Preserve earlier hexadecimal findings as evidence. No operational population or historical codec is assumed or required.

**HCIM.** [Element](../../../../../../calliope/src/main/java/net/fhirfactory/harmonia/model/cim/Element.java) has digest, local identifiers, internal references and aspects. Its 79 ArchiMate subclasses (71 concrete and eight abstract) and separate abstract CompositeBusinessElement inherit the impact. Existing constructors do not establish the new Id. Test default derivation in no-argument and digest construction, supplied Concepts, explicit reconstruction and nested containment. Preserve the actual concrete model class through construction even for proxy-backed objects. No digest or local identifier supplies the Concept. Preserve findLocal scope, duplicate checks, containment cycle/shared-child detection by occurrence, Local links and relationship endpoints. Snapshot pins an IU revision. Current anchors an authorised current read. Neither becomes an Element Id. Native datatypes and external Reference/Canonical values remain outside this scope.

**References and consumers.** [InformationUnitReference](../../../../../../calliope/src/main/java/net/fhirfactory/harmonia/model/core/operations/entity/datatypes/InformationUnitReference.java) currently uses UUID plus revision with a corroborating Concept. Equality includes all entry versions. OperationalCanonical requires 36-character UUID text. Require exact reconstruction under the accepted current contract. Validate mismatches, stale revision and unavailable evidence. Check PragmaAssembly serialisation, AuthorisationRequestItem, Themis AuthorisationDictionary and generator, RequestValidator and trusted facts. Preserve separate targetIUConcept checks, complete reference comparison and default denial. [InformationUnitRelationship](../../../../../../calliope/src/main/java/net/fhirfactory/harmonia/model/core/information/entity/datatypes/InformationUnitRelationship.java) requires INTERNAL_IU UUID URNs. A UUID-only locator needs a proven unique binding before resolution. Preserve external URI syntax. No new wire format selected.

**Storage and lookup.** Reconcile Mnemosyne reconstruction (Continuum application function 75349a…, component 7985e6… line 1367), access façade 22bdac… line 388, exact reads 298824… line 259, workflow cfe4e0… line 246 and Themis 899d34… line 3188. Verify durable restore, Mneme rebuild, cache and index keys, exact reads, search, audit and replay for same UUID with different prefixes, case differences, version-only differences, duplicate labels and denied access. A native UUID index may locate a candidate only where the full binding is verified. No physical schema change inferred. Keep managed revision, active generation, operational version and native version separate. Protect supplied names and Id text from unauthorised disclosure.

**Simplest arrangement.** Reuse existing Topic construction, navigation and projection code. Centralise the common validation and assembly rules and UUID conversion in Calliope. Allow each existing family to supply its Concept and lifecycle. ComponentInstanceTopics demonstrates the Instance spelling but generates a fresh UUID from a Role and optional placement context. It cannot reconstruct stored object IDs as-is. Keep the Java shape open. NamingLimits currently caps depth at 16 and canonical UTF-8 at 32 KiB. Verify depth 15 plus leaf, depth 16 plus leaf, escaped byte limits and malformed suffixes. Stop affected adoption on overflow without truncation or silent changes to global limits.

**Axiom check.** AX-02/03 preserve external formats and native models. AX-05/06 preserve durable authority and ownership. AX-07/08 protect security and attributable originals. AX-14 distinguishes Id, classification, labels, local navigation and revision. AX-15/17 preserve missing historical evidence, qualifier authority and conflicting mappings. AX-18 keeps resolution with owners. Keep the unresolved wording of DR-2.01 qualifications 1–20 visible as provenance. Maintain coherent current descriptions and assertions. No application, migration, transition, verification execution or release decision follows.


## DR-4 · Pre-0.1.0 engineering evolution

**ACCEPT.** The [accepted amendment](pre-0-1-0-engineering-evolution.v000.001.md) follows unchanged at all four destinations. Preserve the existing pre-1.0.0 implementation coherence provision verbatim. Application requires separate authority.

### [Architecture Governance](../../../../../governance/architecture-governance.md) · insert after Software-development specialisation

> **Pre-0.1.0 engineering evolution.** Before Harmonia Software 0.1.0, Harmonia has no legacy operational population. Within authorised work, an accepted strategy may replace superseded architectural descriptions, implementations, test specifications and other engineering artefacts in full. They may be removed or regenerated. Their prior existence alone creates no continuing requirement. Do not investigate historical compatibility, design legacy support, plan migration or coexistence, or incrementally reconcile obsolete constructs solely on that basis.
>
> Preserve attributable decisions, formal provenance, applicable acceptance and verification evidence, historical releases and all material required to substantiate them. Preserve current security requirements, applicable external standards and explicitly retained obligations. Establish a coherent current architecture, implement it and verify the integrated solution against current requirements.

### [Software Development Praxis](../../../../../governance/software-development-praxis.md) · §2 under Pre-1.0.0 implementation coherence

> Before Harmonia Software 0.1.0, apply Architecture Governance’s pre-0.1.0 engineering evolution rule. Refactoring may include complete replacement. Dependency analysis and §6 reporting establish that affected current consumers conform to the accepted contract. Superseded tests and fixtures may be regenerated against current requirements while preserving required evidence and traceability.

### [Root AGENTS.md](../../../../../../AGENTS.md) · §1.2 before Reconciliation Before Incorporation

> Apply Architecture Governance’s pre-0.1.0 engineering evolution rule. During that period, authorised replacement of superseded working descriptions requires neither historical reconciliation nor in-place supersession wrappers. Continue to review any legacy meaning proposed for incorporation. Preserve governed originals and evidence wherever retention is required.

### [docs/AGENTS.md](../../../../../../docs/AGENTS.md) · qualify the opening §1.2 reference and historical-source paragraph

> Apply root §1.2 including its pre-0.1.0 replacement provision. Historical sources retain their recorded standing. Prior existence alone does not require reconciliation.

**Scope.** [1.1.28 DR-9](../../../../register/1.1.28/hcrl-1.1.28-001.complete.md) continues through its existing pre-1.0.0 period. The additional rule ends at Harmonia Software 0.1.0. No new compatibility duty arises at that point. Current-authority conflicts, active review and recovery obligations, release predecessor checks and immutable historical evidence remain governed. AX-08 preserves evidence, AX-14 separates historical standing from current requirements and AX-17 reserves unresolved authority. Junie inherits root instructions. No change to Architecture Change Provenance or the suspended 1.1.52 proposal. Revalidate overlapping sources on resumption.
