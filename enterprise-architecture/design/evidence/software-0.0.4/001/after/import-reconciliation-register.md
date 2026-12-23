<!-- Copyright (c) 2026 Mark Hunter. SPDX-License-Identifier: GPL-3.0-or-later -->

# BL-0016 Increment 1 — Import Reconciliation Register

**Target:** prospective `software-0.0.4/001` · **Source revision:** `3c03750a6863b2c48343c4fbe8c4e19fd846b6cf` · **Status:** evidence for review; no release allocation or acceptance.

See the [Source Provenance](UNRESOLVED-bl-0016-increment-1-source-provenance.md), [Test Plan and Results](UNRESOLVED-bl-0016-increment-1-test-plan-and-results.md), and [Implementation Report](ai-agent-reports/UNRESOLVED-bl-0016-increment-1-implementation-report.md).

## Disposition conventions and verification evidence

For each imported group, every listed source-relative path maps to the identical suffix under the specified destination root. The disposition, reason, difference statement and verification evidence stated for that group apply individually to every row. V1 records the initial byte-identical import; current-candidate Java documentation adaptations are reconciled in V5–V7 and do not change executable tokens.

| Evidence ID | Verification |
| --- | --- |
| V1 | Initial import pinned Git-object comparison: all 160 source files matched their destination byte-for-byte; 0 missing and 0 mismatched at import time. |
| V2 | Source `mvn -B -ntp test`: 537 tests, 0 failures/errors/skips; the 30 imported suites comprise 85 passing tests. |
| V3 | Clean Harmonia baseline archive plus import: Java 21 Calliope test build; 539 passing tests. Imported `HierarchyTest` verifies the 79-type inventory, hierarchy, abstractness and absence of reverse `model.core` bytecode dependency. |
| V4 | Full Harmonia reactor: 2,184 tests pass. JAR inventory: 79 ArchiMate classes, 37 datatype classes and 11 support classes; no named exclusions. Dependency tree contains no new production dependency. |
| V5 | Documentation correction: exact Harmonia header on all 157 imported Java files; semantic JavaDoc added across all 127 production classes, interfaces, enums, records, public/protected APIs, record components, and applicable constraints; imported test sources received headers only. |
| V6 | Read-only pinned-source comparison after removing Java comments and whitespace: all 157 imported Java files compared; 0 executable-token mismatches. The 3 fixture resources remain byte-identical. |
| V7 | Current candidate: `mvn -B -ntp -pl calliope -am test` passes 539/539; direct JDK JavaDoc generation with `-Xdoclint:all` exits 0 and produces a non-empty HTML index. |

### Imported ArchiMate production types — 79 files

Source root: `src/main/java/net/fhirfactory/harmonia/model/cim/archimate/` (`S1`). Destination root: `calliope/src/main/java/net/fhirfactory/harmonia/model/cim/archimate/` (`D1`). For every row: initially **IMPORTED**, final current-candidate disposition **ADAPTED**; reason: the authorised native 79-type ArchiMate inventory, with an authorized documentation correction; differences: header and semantic JavaDoc only, with no executable-token changes; verification: V1, V3, V4, V5–V7.

| Source path suffix under S1 | Destination path suffix under D1 |
| --- | --- |
| `Grouping.java` | `Grouping.java` |
| `Location.java` | `Location.java` |
| `application/ApplicationCollaboration.java` | `application/ApplicationCollaboration.java` |
| `application/ApplicationComponent.java` | `application/ApplicationComponent.java` |
| `application/ApplicationElement.java` | `application/ApplicationElement.java` |
| `application/ApplicationEvent.java` | `application/ApplicationEvent.java` |
| `application/ApplicationFunction.java` | `application/ApplicationFunction.java` |
| `application/ApplicationInteraction.java` | `application/ApplicationInteraction.java` |
| `application/ApplicationInterface.java` | `application/ApplicationInterface.java` |
| `application/ApplicationProcess.java` | `application/ApplicationProcess.java` |
| `application/ApplicationService.java` | `application/ApplicationService.java` |
| `application/DataObject.java` | `application/DataObject.java` |
| `business/BusinessActor.java` | `business/BusinessActor.java` |
| `business/BusinessCollaboration.java` | `business/BusinessCollaboration.java` |
| `business/BusinessElement.java` | `business/BusinessElement.java` |
| `business/BusinessEvent.java` | `business/BusinessEvent.java` |
| `business/BusinessFunction.java` | `business/BusinessFunction.java` |
| `business/BusinessInteraction.java` | `business/BusinessInteraction.java` |
| `business/BusinessInterface.java` | `business/BusinessInterface.java` |
| `business/BusinessObject.java` | `business/BusinessObject.java` |
| `business/BusinessProcess.java` | `business/BusinessProcess.java` |
| `business/BusinessRole.java` | `business/BusinessRole.java` |
| `business/BusinessService.java` | `business/BusinessService.java` |
| `business/Contract.java` | `business/Contract.java` |
| `business/Product.java` | `business/Product.java` |
| `business/Representation.java` | `business/Representation.java` |
| `implementation/Deliverable.java` | `implementation/Deliverable.java` |
| `implementation/Gap.java` | `implementation/Gap.java` |
| `implementation/ImplementationElement.java` | `implementation/ImplementationElement.java` |
| `implementation/ImplementationEvent.java` | `implementation/ImplementationEvent.java` |
| `implementation/Plateau.java` | `implementation/Plateau.java` |
| `implementation/WorkPackage.java` | `implementation/WorkPackage.java` |
| `motivation/Assessment.java` | `motivation/Assessment.java` |
| `motivation/Constraint.java` | `motivation/Constraint.java` |
| `motivation/Driver.java` | `motivation/Driver.java` |
| `motivation/Goal.java` | `motivation/Goal.java` |
| `motivation/Meaning.java` | `motivation/Meaning.java` |
| `motivation/MotivationElement.java` | `motivation/MotivationElement.java` |
| `motivation/Outcome.java` | `motivation/Outcome.java` |
| `motivation/Principle.java` | `motivation/Principle.java` |
| `motivation/Requirement.java` | `motivation/Requirement.java` |
| `motivation/Stakeholder.java` | `motivation/Stakeholder.java` |
| `motivation/Value.java` | `motivation/Value.java` |
| `physical/DistributionNetwork.java` | `physical/DistributionNetwork.java` |
| `physical/Equipment.java` | `physical/Equipment.java` |
| `physical/Facility.java` | `physical/Facility.java` |
| `physical/Material.java` | `physical/Material.java` |
| `physical/PhysicalElement.java` | `physical/PhysicalElement.java` |
| `relationship/Access.java` | `relationship/Access.java` |
| `relationship/Aggregation.java` | `relationship/Aggregation.java` |
| `relationship/Assignment.java` | `relationship/Assignment.java` |
| `relationship/Association.java` | `relationship/Association.java` |
| `relationship/Composition.java` | `relationship/Composition.java` |
| `relationship/Flow.java` | `relationship/Flow.java` |
| `relationship/Influence.java` | `relationship/Influence.java` |
| `relationship/Realization.java` | `relationship/Realization.java` |
| `relationship/Relationship.java` | `relationship/Relationship.java` |
| `relationship/Serving.java` | `relationship/Serving.java` |
| `relationship/Specialization.java` | `relationship/Specialization.java` |
| `relationship/Triggering.java` | `relationship/Triggering.java` |
| `strategy/Capability.java` | `strategy/Capability.java` |
| `strategy/CourseOfAction.java` | `strategy/CourseOfAction.java` |
| `strategy/Resource.java` | `strategy/Resource.java` |
| `strategy/StrategyElement.java` | `strategy/StrategyElement.java` |
| `strategy/ValueStream.java` | `strategy/ValueStream.java` |
| `technology/Artifact.java` | `technology/Artifact.java` |
| `technology/CommunicationNetwork.java` | `technology/CommunicationNetwork.java` |
| `technology/Device.java` | `technology/Device.java` |
| `technology/Node.java` | `technology/Node.java` |
| `technology/Path.java` | `technology/Path.java` |
| `technology/SystemSoftware.java` | `technology/SystemSoftware.java` |
| `technology/TechnologyCollaboration.java` | `technology/TechnologyCollaboration.java` |
| `technology/TechnologyElement.java` | `technology/TechnologyElement.java` |
| `technology/TechnologyEvent.java` | `technology/TechnologyEvent.java` |
| `technology/TechnologyFunction.java` | `technology/TechnologyFunction.java` |
| `technology/TechnologyInteraction.java` | `technology/TechnologyInteraction.java` |
| `technology/TechnologyInterface.java` | `technology/TechnologyInterface.java` |
| `technology/TechnologyProcess.java` | `technology/TechnologyProcess.java` |
| `technology/TechnologyService.java` | `technology/TechnologyService.java` |

### Sealed datatype family — 37 files

Source root: `src/main/java/net/fhirfactory/harmonia/model/cim/datatypes/` (`S2`). Destination root: `calliope/src/main/java/net/fhirfactory/harmonia/model/cim/datatypes/` (`D2`). For every row: initially **IMPORTED**, final current-candidate disposition **ADAPTED**; reason: the verified `Element` dependency closure and required sealed datatype family, with an authorized documentation correction; differences: header and semantic JavaDoc only, with no executable-token changes; verification: V1–V7.

| Source path suffix under S2 | Destination path suffix under D2 |
| --- | --- |
| `Address.java` | `Address.java` |
| `AddressType.java` | `AddressType.java` |
| `AddressUse.java` | `AddressUse.java` |
| `Availability.java` | `Availability.java` |
| `Canonical.java` | `Canonical.java` |
| `Checks.java` | `Checks.java` |
| `CodeableConcept.java` | `CodeableConcept.java` |
| `Coding.java` | `Coding.java` |
| `ContactPoint.java` | `ContactPoint.java` |
| `ContactPointSystem.java` | `ContactPointSystem.java` |
| `ContactPointUse.java` | `ContactPointUse.java` |
| `DataValue.java` | `DataValue.java` |
| `ElementMetadata.java` | `ElementMetadata.java` |
| `ExtendedContactDetail.java` | `ExtendedContactDetail.java` |
| `Extension.java` | `Extension.java` |
| `FhirDate.java` | `FhirDate.java` |
| `FhirDateTime.java` | `FhirDateTime.java` |
| `FhirInstant.java` | `FhirInstant.java` |
| `FhirRelease.java` | `FhirRelease.java` |
| `FhirTime.java` | `FhirTime.java` |
| `HumanName.java` | `HumanName.java` |
| `Identifier.java` | `Identifier.java` |
| `IdentifierUse.java` | `IdentifierUse.java` |
| `NameUse.java` | `NameUse.java` |
| `Period.java` | `Period.java` |
| `PositiveInt.java` | `PositiveInt.java` |
| `PrimitiveMetadata.java` | `PrimitiveMetadata.java` |
| `PrimitiveType.java` | `PrimitiveType.java` |
| `PrimitiveValue.java` | `PrimitiveValue.java` |
| `Quantity.java` | `Quantity.java` |
| `QuantityComparator.java` | `QuantityComparator.java` |
| `Range.java` | `Range.java` |
| `Ratio.java` | `Ratio.java` |
| `Reference.java` | `Reference.java` |
| `SimpleQuantity.java` | `SimpleQuantity.java` |
| `TemporalPrecision.java` | `TemporalPrecision.java` |
| `UnsignedInt.java` | `UnsignedInt.java` |

### Generic Element support — 11 files

Source root: `src/main/java/net/fhirfactory/harmonia/model/cim/` (`S3`). Destination root: `calliope/src/main/java/net/fhirfactory/harmonia/model/cim/` (`D3`). For every row: initially **IMPORTED**, final current-candidate disposition **ADAPTED**; reason: required `Element` dependency closure, including the abstract `CompositeBusinessElement`, with an authorized documentation correction; differences: header and semantic JavaDoc only, with no executable-token changes; verification: V1–V7.

| Source path suffix under S3 | Destination path suffix under D3 |
| --- | --- |
| `CompositeBusinessElement.java` | `CompositeBusinessElement.java` |
| `Current.java` | `Current.java` |
| `DataConceptAspect.java` | `DataConceptAspect.java` |
| `Element.java` | `Element.java` |
| `ElementDigest.java` | `ElementDigest.java` |
| `ElementDigestEntry.java` | `ElementDigestEntry.java` |
| `ElementValidationException.java` | `ElementValidationException.java` |
| `InternalReference.java` | `InternalReference.java` |
| `Local.java` | `Local.java` |
| `LocalIdentifier.java` | `LocalIdentifier.java` |
| `Snapshot.java` | `Snapshot.java` |

### Applicable source tests — 30 files

Source root: `src/test/java/net/fhirfactory/harmonia/model/cim/` (`S4`). Destination root: `calliope/src/test/java/net/fhirfactory/harmonia/model/cim/` (`D4`). For every row: initially **IMPORTED**, final current-candidate disposition **ADAPTED**; reason: applicable coverage for the imported model and existing Element contracts; differences: requested copyright/SPDX header only; verification: V1–V3, V5–V7.

| Source path suffix under S4 | Destination path suffix under D4 |
| --- | --- |
| `DataConceptAspectTest.java` | `DataConceptAspectTest.java` |
| `DatatypesTest.java` | `DatatypesTest.java` |
| `ElementDigestEntryTest.java` | `ElementDigestEntryTest.java` |
| `ElementDigestIntegrationTest.java` | `ElementDigestIntegrationTest.java` |
| `ElementDigestMatchingTest.java` | `ElementDigestMatchingTest.java` |
| `ElementDigestTest.java` | `ElementDigestTest.java` |
| `ElementInspectionTest.java` | `ElementInspectionTest.java` |
| `HierarchyTest.java` | `HierarchyTest.java` |
| `InternalReferenceTest.java` | `InternalReferenceTest.java` |
| `RelationshipTest.java` | `RelationshipTest.java` |

Source root: `src/test/java/net/fhirfactory/harmonia/model/cim/datatypes/` (`S5`). Destination root: `calliope/src/test/java/net/fhirfactory/harmonia/model/cim/datatypes/` (`D5`). For every row: initially **IMPORTED**, final current-candidate disposition **ADAPTED**; reason: applicable datatype/FHIR correspondence coverage; differences: requested copyright/SPDX header only; verification: V1–V3, V5–V7.

| Source path suffix under S5 | Destination path suffix under D5 |
| --- | --- |
| `CorrectiveI2_01CodingTest.java` | `CorrectiveI2_01CodingTest.java` |
| `CorrectiveI2_02ContactNameTest.java` | `CorrectiveI2_02ContactNameTest.java` |
| `CorrectiveI2_03ReferenceTest.java` | `CorrectiveI2_03ReferenceTest.java` |
| `CorrectiveI2_04MetadataTest.java` | `CorrectiveI2_04MetadataTest.java` |
| `CorrectiveI2_05QuantityRangeTest.java` | `CorrectiveI2_05QuantityRangeTest.java` |
| `CorrectiveI2_05RangePrecisionTest.java` | `CorrectiveI2_05RangePrecisionTest.java` |
| `CorrectiveI2_06LeapPrecisionTest.java` | `CorrectiveI2_06LeapPrecisionTest.java` |
| `CorrectiveI2_06TemporalTest.java` | `CorrectiveI2_06TemporalTest.java` |
| `CorrectiveI2_07PositiveIntLexicalTest.java` | `CorrectiveI2_07PositiveIntLexicalTest.java` |
| `CorrectiveI2_07PrimitiveFidelityTest.java` | `CorrectiveI2_07PrimitiveFidelityTest.java` |
| `FhirR5CorrespondenceTest.java` | `FhirR5CorrespondenceTest.java` |
| `HealthcareDirectoryFixtureTest.java` | `HealthcareDirectoryFixtureTest.java` |
| `LaboratoryObservationFixtureTest.java` | `LaboratoryObservationFixtureTest.java` |
| `MetadataTest.java` | `MetadataTest.java` |
| `NamesContactsTest.java` | `NamesContactsTest.java` |
| `PrimitiveValueTest.java` | `PrimitiveValueTest.java` |
| `QuantityTest.java` | `QuantityTest.java` |
| `ReferenceTest.java` | `ReferenceTest.java` |
| `TemporalTest.java` | `TemporalTest.java` |
| `TerminologyTest.java` | `TerminologyTest.java` |

### Test fixture resources — 3 files

Source root: `src/test/resources/net/fhirfactory/harmonia/model/cim/datatypes/` (`S6`). Destination root: `calliope/src/test/resources/net/fhirfactory/harmonia/model/cim/datatypes/` (`D6`). For every row: **IMPORTED**; reason: required source-test fixtures; differences: none, byte-identical; verification: V1, V2, V3.

| Source path suffix under S6 | Destination path suffix under D6 |
| --- | --- |
| `fhir-r5-datatypes.tsv` | `fhir-r5-datatypes.tsv` |
| `fhir-r5-invariants.tsv` | `fhir-r5-invariants.tsv` |
| `fhir-r5-snapshot-extract.tsv` | `fhir-r5-snapshot-extract.tsv` |

## Reused and excluded source files

| Source path | Destination path | Disposition | Reason and difference | Verification |
| --- | --- | --- | --- | --- |
| `src/main/java/net/fhirfactory/harmonia/model/core/information/entity/datatypes/Content.java` | `calliope/src/main/java/net/fhirfactory/harmonia/model/core/information/entity/datatypes/Content.java` | REUSED | Retain Harmonia implementation. HCIM adds `getInlineByteLength()` and differs in its documented contract; no source replacement or API change. | Target source unchanged; full Calliope/reactor regression, V4. |
| `src/main/java/net/fhirfactory/harmonia/model/core/information/entity/datatypes/InformationRepresentation.java` | `calliope/src/main/java/net/fhirfactory/harmonia/model/core/information/entity/datatypes/InformationRepresentation.java` | REUSED | Retain Harmonia `final` class and private factory-validated constructor. HCIM is `sealed`, permits `AuditParcelContent`, and differs in constructor/accessor/equality semantics. | Target source unchanged; full Calliope/reactor regression, V4. |
| `src/main/java/net/fhirfactory/harmonia/model/core/security/policy/AuthorisationProfileItem.java` | `calliope/src/main/java/net/fhirfactory/harmonia/model/core/security/policy/AuthorisationProfileItem.java` | REUSED | Retain Harmonia record API. HCIM adds `interactionContexts`, an overload and context validation; substitution would materially change public semantics. | Target source unchanged; full Calliope/reactor regression, V4. |
| `src/main/java/net/fhirfactory/harmonia/model/cim/CarePlan.java` | — | EXCLUDED | Concrete healthcare composite expressly outside Increment 1. | Exact Calliope CIM package/JAR inventory, V3/V4. |
| `src/main/java/net/fhirfactory/harmonia/model/cim/Encounter.java` | — | EXCLUDED | Concrete healthcare composite expressly outside Increment 1. | Exact Calliope CIM package/JAR inventory, V3/V4. |
| `src/main/java/net/fhirfactory/harmonia/model/cim/Patient.java` | — | EXCLUDED | Concrete healthcare composite expressly outside Increment 1. | Exact Calliope CIM package/JAR inventory, V3/V4. |
| `src/main/java/net/fhirfactory/harmonia/model/cim/PractitionerRole.java` | — | EXCLUDED | Concrete healthcare composite expressly outside Increment 1. | Exact Calliope CIM package/JAR inventory, V3/V4. |
| `src/test/java/net/fhirfactory/harmonia/model/cim/composite/CarePlanCompositeTest.java` | — | EXCLUDED | Test depends on excluded concrete healthcare composites. | Source-only full run; no composite source/tests in target. |
| `src/test/java/net/fhirfactory/harmonia/model/cim/composite/CompositeDigestOwnershipTest.java` | — | EXCLUDED | Composite integration test outside the authorised generic Element/source-test closure. | Source-only full run; no composite source/tests in target. |
| `src/test/java/net/fhirfactory/harmonia/model/cim/composite/CompositeFhirCorrespondenceTest.java` | — | EXCLUDED | Test depends on excluded concrete healthcare composites. | Source-only full run; no composite source/tests in target. |
| `src/test/java/net/fhirfactory/harmonia/model/cim/composite/EncounterCompositeTest.java` | — | EXCLUDED | Test depends on excluded concrete healthcare composites. | Source-only full run; no composite source/tests in target. |
| `src/test/java/net/fhirfactory/harmonia/model/cim/composite/HealthcareCompositeFixtures.java` | — | EXCLUDED | Fixture helper is exclusively for excluded healthcare composites. | No composite source/tests in target. |
| `src/test/java/net/fhirfactory/harmonia/model/cim/composite/PatientCompositeTest.java` | — | EXCLUDED | Test depends on excluded concrete healthcare composites. | Source-only full run; no composite source/tests in target. |
| `src/test/java/net/fhirfactory/harmonia/model/cim/composite/PractitionerRoleCompositeTest.java` | — | EXCLUDED | Test depends on excluded concrete healthcare composites. | Source-only full run; no composite source/tests in target. |
| `LICENSE` | `LICENSE` | REUSED | Existing Harmonia root licence is byte-identical to the source root `LICENSE`; SHA-256 recorded in Source Provenance. | Source/target hash comparison. |
| `pom.xml` | `calliope/pom.xml` | EXCLUDED | Source repository build metadata is not imported. Existing Calliope Maven configuration already provides Java 21 and test-scoped JUnit; no new module or production dependency is required. | POM unchanged; dependency tree V4. |

## Destination-only verification addition

| Source path | Destination path | Disposition | Reason / difference | Verification |
| --- | --- | --- | --- | --- |
| — | `calliope/src/test/java/net/fhirfactory/harmonia/model/cim/ArchiMateModelIncorporationInvariantTest.java` | New Harmonia test (not an HCIM source file) | Adds two assertions for the exact authorized CIM support/datatype package contents and sealed `DataValue` membership; does not alter production behavior. The required header was present before this correction. | Fresh module and full reactor runs, V3/V4/V7. |

## Explicit non-file scope exclusions

No source or destination file is allocated for `SoftwareComponent`, `OperationalState`, `OperationalStatusEnum`, `MechaneSoftwareComponent`, Mechane modules, `ProcessingPlant`, `Workshop`, `MechaneErgon`, `MechaneWorker`, additional ArchiMate capabilities, or Themis/Echo/Kleio/Kybernetes refactoring. These are outside Increment 1; the package and JAR inventories confirm no named capabilities were introduced.

**Reconciliation totals:** 160 source files were initially imported (127 production + 30 tests + 3 fixtures); 157 Java files now have documentation-only **ADAPTED** dispositions, while the 3 fixture resources remain byte-identical. Three existing Harmonia core implementations were reused without overwrite; four concrete healthcare composites and seven related test/fixture files were excluded; one new Harmonia verification test was added separately. No executable semantic, public contract, POM, dependency, module, or source-repository changes were made.