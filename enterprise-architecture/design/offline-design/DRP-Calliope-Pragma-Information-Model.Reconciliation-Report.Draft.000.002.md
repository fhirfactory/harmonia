<!-- Copyright (c) 2026 Mark Hunter. SPDX-License-Identifier: GPL-3.0-or-later -->

# Reconciliation Report — Calliope Pragma Information Model

The design-only BL-0006 assignment authorises a review proposal for a generic
Deltion and an immutable originating Pragma. The inspected worktree started
clean at `e9b9587c113be79980201f5d0bf6a15fdc0c0dba` on
`feature/BL-0006-Calliope-Pragma`, with Architecture 1.1.26 and software
`0.1.0-SNAPSHOT`. Draft.000.001 is preserved. Draft.000.002 applies the
assignment's scope and records acceptance criteria and unresolved decisions.
[Predecessor][previous] · [Revised design][proposal] · [Unit-test criteria][criteria]

| Finding | Reconciliation |
| --- | --- |
| **Exact IU reference** | Calliope has `InformationUnit.getId()` and `PersistenceLifecycleMetadata.getManagedRevision()`. It has no dedicated exact-revision reference. `InformationUnitRelationship` supplies the internal-IU `urn:uuid:` convention, but its target has no revision. The experimental `ExactReference` has a UUID and version, with fixture-local semantics. Propose a small Calliope value with the IU UUID and positive, Mnemosyne-established Managed Revision. [IU][iu] · [Relationships][relationship] · [Revision metadata][revision] · [Accepted revision semantics][revision-authority] · [Experiment][experiment] |
| **Ergon identity** | No production Java Ergon-instance identifier or reference type was found in Calliope or the tracked Java sources on this branch. The governed sources establish processing-role identity, delegated agent identity and attribution to an Ergon processing instance. They supply no designated Java value or UUID binding for that instance. Propose a pure reference value after confirming the issuer and identity scope. [Ergon authorisation §§2 and 4][ergon] · [H10 attribution][routing] |
| **Naming and interchange** | Reuse the version-preserving `Topic` canonical text API for the role map and `NamingXmlCodec` for structured Topic XML when a carrier requires it. The proposed map uses four fixed keys and reuses canonical scalars. There is no production Deltion XML binding to reuse. [Topic][topic-java] · [Naming XML][topic-xml] · [Proposed encoding][encoding] |
| **Common metadata** | Reuse `OriginMetadata`, `SecurityMetadata`, `InformationCoordinates`, `PersistenceLifecycleMetadata` and `CacheLifecycleMetadata` individually without edits. The BL-0005 Java IU aggregate places its cache value directly inside `InformationMetadata` and has a separate incorporation obligation. The Architecture treats operational cache facts as associated peer metadata. Propose a small activity metadata value for Deltion and retain the runtime policy questions in the DRP. [Java metadata][metadata] · [BL-0005 decisions][bl5] · [IU metadata allocation][peer] · [Deltion assessment §2][reuse] |
| **Composition and construction** | Add generic Deltion and a final Pragma facade, with package-private validating assembly and decoding, and role-specific validation outside Deltion. The model imports neither Mneme nor Ergon runtime types. The cross-module binding remains an integration decision. [Calliope POM][pom] · [Proposed construction][construction] |

Draft.000.001 and Framework Draft.000.009 included the realised Pragmatosis
contract. The new assignment limits this design revision to Deltion and
originating Pragma. The Deltion reuse assessment illustrates mutable Pragma
state and facade transactions. The current Pragma contract fixes the four
properties across same-identity representations and places governed
coordination with Mneme. The older Mneme Pragma draft includes originating
`output()`. The canonical Pragma envelope also describes output information
and defers its exact representation. The revised Java facade omits output and
outcome accessors while preserving the required canonical correspondence
for adjudication. [Framework §§4.1–4.2][framework] · [Deltion assessment §5][reuse] · [Mneme Pragma Model §4.2][old-pragma] · [Canonical Pragma][canonical] · [Decisions for review][decisions]

## Verification and review standing

- **PASS** for the existing 318 Calliope tests on Java 21 using
  `mvn -o test -pl calliope -am`. This verifies the existing baseline.
- **UNRESOLVED** for ArchUnit verification. The repository command with Maven
  offline mode completed successfully
  (`mvn -o test -pl paradeigma/paradeigma-test -am '-Dtest=*ArchitectureTest' -Dsurefire.failIfNoSpecifiedTests=false`).
  Maven reported no test sources and executed zero architecture tests. The
  listed architecture test classes are absent from the tracked tree at the
  inspected revision.
- **PASS** for the two new document names, local link targets and fragments,
  and the design-only worktree scope. BL-0006 tests are proposed criteria.
  The only additions are the revised DRP and this report.

The assignment identifies the branch and baselines. A governing HCRL target
and iteration for this design revision were unavailable in repository-held
provenance. The formal iteration-scoped Task and Report placement and the
authoritative instruction-entry timestamp remain unresolved. The report and
DRP are submitted for Solution Architect review. Associate them with the
designated HCRL iteration and resolve formal provenance before closure.
[Review Praxis §§1–2][review] · [Change Provenance][provenance]

[previous]: DRP-Calliope-Pragma-Information-Model.Draft.000.001.md
[proposal]: DRP-Calliope-Pragma-Information-Model.Draft.000.002.md
[criteria]: DRP-Calliope-Pragma-Information-Model.Draft.000.002.md#7-unit-test-acceptance-criteria
[encoding]: DRP-Calliope-Pragma-Information-Model.Draft.000.002.md#4-canonical-role-attributes
[construction]: DRP-Calliope-Pragma-Information-Model.Draft.000.002.md#5-construction-and-reconstitution
[decisions]: DRP-Calliope-Pragma-Information-Model.Draft.000.002.md#8-solution-architect-decisions
[iu]: ../../../calliope/src/main/java/net/fhirfactory/harmonia/model/core/information/entity/InformationUnit.java
[relationship]: ../../../calliope/src/main/java/net/fhirfactory/harmonia/model/core/information/entity/datatypes/InformationUnitRelationship.java
[revision]: ../../../calliope/src/main/java/net/fhirfactory/harmonia/model/core/information/entity/datatypes/PersistenceLifecycleMetadata.java
[revision-authority]: ../register/1.1.25/hcrl-1.1.25-001.complete.md#dr-4
[experiment]: ../../../experiments/iu-core-object-poc/src/main/java/net/fhirfactory/harmonia/experiment/iu/CoreObjects.java
[ergon]: DRP-Ergon-Authorisation-and-Identity-Delegation.Final.001.md
[routing]: DRP-Petasos-Routing-and-Reconciliation.Final.001.md#21-h10--originating-pragma-creation
[topic-java]: ../../../calliope/src/main/java/net/fhirfactory/harmonia/model/core/naming/Topic.java
[topic-xml]: ../../../calliope/src/main/java/net/fhirfactory/harmonia/model/core/naming/NamingXmlCodec.java
[metadata]: ../../../calliope/src/main/java/net/fhirfactory/harmonia/model/core/information/entity/datatypes
[bl5]: ../register/software-0.1.0/hcrl-software-0.1.0-011.complete.md#design-decisions
[peer]: ../register/1.1.25/hcrl-1.1.25-001.complete.md#dr-2
[reuse]: DRP-Deltion-and-DeltionCache-Architecture-Reuse-Assessment.Draft.004.md
[pom]: ../../../calliope/pom.xml
[framework]: DRP-Harmonia-Undertaking-and-Execution-Framework.Draft.000.009.md#41-undertaking-hierarchy-and-information-contract
[old-pragma]: DRP-Mneme-Pragma-Model.draft.000.004.md#42-informationunit-input-and-output
[canonical]: ../../continuum/application/data-object/27ad143e7c784e378556af8a57c438f7.md#architectural-content
[review]: ../../governance/architecture-review-praxis.md#1-establish-the-task-and-originating-state
[provenance]: ../../governance/architecture-change-provenance.md#ai-agent-activity-provenance
