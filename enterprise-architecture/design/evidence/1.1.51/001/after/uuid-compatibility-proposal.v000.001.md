<!-- Copyright (c) 2026 Mark Hunter. SPDX-License-Identifier: GPL-3.0-or-later -->

# Architecture 1.1.51/001 · UUID compatibility proposal 000.001

[DR-2.01](../../../../review/1.1.51/hcrl-1.1.51-001.pending.md#dr-2-01) accepted with qualifications. Review text only against Architecture 1.1.50. DR-2.02 and subsequent joint reconciliation remain open. No producer authority.

## What the historical evidence establishes

| Question | Finding and evidence |
| --- | --- |
| What was specified? | The three canonical passages identified below specify `harmonia.mneme.iu.<hex-string-of-compressed-uuid>`. Determinism and reversibility were required. The passages do not define an algorithm. [1.1.28 DR-4](../../../../register/1.1.28/hcrl-1.1.28-001.complete.md) preserves independent IU identity and defers qualified vocabulary and boundary mappings. |
| What was implemented? | [Software 005 G02 reconciliation, lines 68–74](../../../software-0.1.0/005/after/Calliope-G02-Architectural-Reconciliation-005.md) documents InformationUnitIdentifier serialising uuid and topicName, formatting the two halves in order as 32 lowercase hex digits with leading zeroes and no hyphens. TopicFactory used Domain, Model, ModelVersion and DataElement. The parser's permissive input cases do not establish supported spellings. |
| What was exercised? | [008 independent review, C-01 and IU designation](../../../software-0.1.0/008/after/ai-agent-reports/20261124T005629Z-calliope-topic-topicmask-independent-review.md) confirms candidate-local generation and reconstruction, with structural N0–N3 labels. Neither implementation supplies governed qualifiers. Earlier Topic UUID behaviour supplies no current identity rule. Cross-boundary replay was incomplete. |
| What superseded it in Calliope? | [011 DR-1](../../../../review/software-0.1.0/hcrl-software-0.1.0-011.pending.md#dr-1) expressly calls the projection the IU designation for this model and imposes no legacy binding. [Registered 011](../../../../register/software-0.1.0/hcrl-software-0.1.0-011.complete.md#design-decisions) limits supersession to the Calliope IU model and accepts candidate-005 as a development increment without Continuum incorporation or software release. |
| What is observable now? | [InformationUnit.getName()](../../../../../../calliope/src/main/java/net/fhirfactory/harmonia/model/core/information/entity/InformationUnit.java) concatenates the unqualified informationConcept name and hyphenated UUID directly. [Identity test](../../../../../../calliope/src/test/java/net/fhirfactory/harmonia/model/core/information/entity/InformationUnitIdentityTest.java) expects `Harmonia.Observation0f8fad5b-d9cb-469f-a165-70867728950e`. This lacks the canonical designation namespace. The classification Topic cannot stand in for the IU's own designation Topic. |
| Was hexadecimal text issued operationally? | **UNRESOLVED.** Generation in engineering tests is established. The examined records provide no attributable live issue, deployed store, exchange or relying-party inventory proving use or non-use. Literal searches for a concrete hex suffix under harmonia.mneme.iu in retained software evidence and workspace structured files outside design evidence yielded no example. Generated values, encoded archives and external stores cannot be excluded by this search. |
| What obligations continue? | Retain historical review evidence, issued identities and applicable preservation, recovery, verification and contractual access. No specific operational hexadecimal reader population was established. A model-local absence of legacy binding cannot discharge another owner's obligations. Before relying on compatibility or retiring access obtain attributable producer/version, persisted samples, consumer contracts and applicable retention evidence, or seek a bounded disposition on remaining uncertainty. |

## Proposed canonical amendments

Apply only after separate authority. Preserve existing element IDs, source lineage, unrelated text, DR-1 and all independent revision semantics. The following are replacement or insertion passages. The [consumer assessment](ai-agent-reports/20261227T040419Z-resume-uuid-compatibility.md) identifies concrete verification boundaries. The [Implementation Guide](../../../../../implementation/Harmonia-Implementation-Guide-Philosophy.md#topic-identification) remains prospective.

### [Calliope](../../../../../continuum/application/application-component/466ad8f75a954c0581b5bba090443849.md#calliope-realisation) · add under library responsibility

> Calliope-Models provides common deterministic UUID conversion as a reusable Java utility. Kleio, Kybernetes, Mechane, InformationUnit references and other consumers reuse it. No runtime service, configuration framework or representation registry is introduced. Each component or boundary contract governs which representation it accepts and emits.
>
> Native identity comprises 128 bits. For Harmonia compact text encode the 16 octets in standard UUID byte order as exactly 22 case-sensitive unpadded Base64url characters. Accept only that alphabet and length, exactly 16 decoded octets and exact re-encoding to the input. Reject padding, whitespace, noncanonical trailing bits and other malformed input without repair or fallback.
>
> Preserve issued identifiers unchanged. Honour prescribed external syntax and each existing field contract. Preserve exact keys, versioned references, evidence and signed bytes. Require historical access where issuance, persistence, contract, verification, recovery or preservation establishes a continuing obligation. Earlier specification or implementation alone establishes no permanent reader requirement. Permit multiple representations for semantic resolution only under explicit owner authority and a demonstrated unambiguous mapping. Retain original text and provenance. Leave unknown mappings unresolved and deny unsupported semantic use.

### [Topic](../../../../../continuum/application/data-object/9e2ffa9b4a1d4422a33c2a4bbcfc86ef.md) · lines 173–176 through “separate decisions”

> The IU UUID identifies the IU. The prospective unqualified name of its own Topic is `harmonia.mneme.iu.<base64url-uuid>` using the common Harmonia UUID text convention. Qualified IU vocabulary and boundary mappings remain separately governed. Topic treats each value as opaque. Conversion occurs outside Topic. Preserve ordered, case-sensitive qualifier and value identity, independent of entry versions. Preserve equality, hashing, ordering, hierarchy and TopicMask matching without implicit normalisation, equivalence or aliasing. Two spellings of one UUID remain distinct literal values.

### [Logical InformationUnit](../../../../../continuum/application/data-object/class/74ec609de1ae498fbf9d13e4ef8c6cbe.md) · lines 234–237 from “The Topic” through “governed”

> The IU's own Topic supplies the prospective unqualified designation `harmonia.mneme.iu.<base64url-uuid>`. Its suffix reversibly represents the governed IU UUID under the common Harmonia convention. The qualified form and reference mappings remain separately governed. An unqualified designation alone cannot reconstruct the qualified path. Preserve the separate Calliope model name projection and its consumers under their own contract. No equivalence or conversion from that projection is implied.

### [Business InformationUnit](../../../../../continuum/business/business-object/10284034c8534b639284386b064f2c54.md) · lines 404–407 from “The UUID identifies”

> The persistent UUID identifies the IU. Its own Topic supplies the prospective unqualified designation `harmonia.mneme.iu.<base64url-uuid>`. Its suffix represents the same UUID reversibly under the common Harmonia convention. Preserve issued designations and their applicable continuing obligations. Qualified vocabulary and boundary mappings remain open.

## Reconciliation controls

AX-14 keeps UUID, Topic, designation and classification distinct. AX-18 preserves owner policy. AX-08 requires attributable originals. AX-15 and AX-17 preserve uncertainty about historical use and unsupported mappings. Carry the different meanings of “designation” in registered 011 and the Continuum into joint review. No change to getName(), assignment of qualified labels, or historical codec follows.

Source SHA-256 in passage order

| Source | Digest |
| --- | --- |
| Calliope | `8f08bdaca9cfcaefcb5be0955a6525ad7f757ed2ca553cdd9f27f84cac8e51b9` |
| Topic | `abcb5f6a10a8d800a9fcdf50ff6f80d63dad05d17d31dbdc097680d8dcadc9b5` |
| Logical IU | `94393834591df3f4115d55c790f85e102c97603eee8d18d95fbfa826d3f29f22` |
| Business IU | `649df4a0d474f23c4f9d75944b3b44c44dd3e6c9910c2b5e0bf1fabee6d77c24` |
