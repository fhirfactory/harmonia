<!-- Copyright (c) 2026 Mark Hunter. SPDX-License-Identifier: GPL-3.0-or-later -->

# Definition-to-Accountability provision dispositions

The [legacy source][source] was examined against accepted working-tree Architecture
1.1.32 at HEAD `f2e5173308fe14cb9859118e208df5d180ab0667`. Its entry SHA-256 was
`a4ea759457bcdc2d75821c3149f1dc6fa7f4254a8c4a3e8c0de9e7cbc6f6d1b3`.
Source line numbers refer to that edition. [Corpus accounting][corpus] recorded
unretired modelling invariants. The [final Q-10 disposition][q10] and
[remaining-source ledger][arb] distinguish reusable guidance, element
correspondence and independent unresolved decisions. [Architecture 1.1.7][accept]
accepted that boundary with the applicable standing. [Pending review][review]
presents the proposed succession.

## Provisions

| Original provision | Disposition | Successor and scope |
| --- | --- | --- |
| §1 lines 3–29, progression and diagram | Incorporate five-stage guidance, retain diagram as historical derivation | [Authoring Praxis][method] preserves Definition → Contextualisation / Binding → Fulfilment → Outcome → Accountability. The arrows in the original illustrate semantics. They establish no workflow, native edges or runtime ordering. |
| §1.1 item 1, independent concepts, lines 33–38 | Incorporate semantic distinctions | [Authoring Praxis][method] retains distinct identity, authority, lifecycle, cardinality and provenance where the domain establishes the concepts. The source's example authorities, states, multiplicities and provenance attributes remain examples. [AX-18][ax18] continues to constrain assumption of authority. |
| §1.1 item 2, optional materialisation, lines 40–41 | Incorporate exact Q-10 boundary | [Authoring Praxis][method] permits combining or omitting stages where domain semantics warrant it. Distinct concepts cannot be reduced to status fields merely for representation convenience. Neither five records nor five mandatory relationships are required. |
| §1.1 item 3, Definition, lines 43–50 | Incorporate guidance | [Authoring Praxis][method] preserves permitted participants and qualifications, valid inputs and parameters, clinical prerequisites, indications and contraindications, supported relationships and composition, expected outputs and completion criteria. These dimensions apply according to the established definition's scope. |
| §1.1 item 4, Binding, lines 52–53 | Incorporate guidance | [Authoring Praxis][method] preserves definition reference, version and namespace rather than redundant replication. It establishes no storage, schema or new identifier regime. |
| §1 closing qualification, lines 55–58 | Preserve existing limits | [Authoring Praxis][method] defers to established domain semantics. [TaskOutcome] carries the bounded Task questions. [Q-10][q10] preserves unestablished provider contracts and Delivery and Outcome ownership. |
| §2 lines 60–86, Healthcare Service derivation | Historical diagram and existing canonical correspondence | [ServiceOffering], [ServiceProvision], [ServiceDelivery], [ServiceOutcome] and [ServiceAssurance] represent the mapped stages. [Order] is an associated direction mechanism. Its existence is not required for every delivery. The diagram allocates no new instance, relationship, provider or responsibility. |
| §2.1 lines 88–99, individual meanings | Existing canonical correspondence | Definitions and contextual deliverability are distinct. Delivery information refers to actual performance without becoming it or conferring authority to perform it. No universal Healthcare Subject requirement, outcome-kind representation or Delivery/Outcome owner follows. The qualified assurance concept is domain-specific. |
| §2.1 line 100, Healthcare Service guardrail | Preserved through established separate concepts and general guidance | [Authoring Praxis][method] keeps distinct semantics separate from state fields, and [Healthcare Service family][service-family] records the bounded application and exclusions. No blanket requirement is derived for other families. |
| §3 lines 103–139, bounded Task/Work and outcome controls | Existing canonical correspondence | [TaskDefinition], [Task], [TaskFulfillment] and [TaskOutcome] represent the definition, particular work, undertaking and governed resolution. The ActionableTask's outcome policy controls its resolution. ExecutionConcurrency, OutcomeConcurrency.Mode and Outcome.OutputRules.Mode stay orthogonal. Participating undertakings are referenced rather than nested recursively as TaskOutcomes. |
| §3.1 lines 141–149, Task concepts and authority | Existing canonical correspondence | The four mapped information subjects retain their original semantic and relationship limits. `ReportedTask` is outside the established accountability mapping. The domain-specific multiplicities or content rules supply no defaults for other pattern applications. |
| §3 and §3.2 lines 109, 151–161, clinical-work and Business classifications | Existing authority | [AX-18][ax18], the [Business clinical-work boundary][clinical] and the [bounded Task/Work classifications][work] preserve Work Order, To Do and Synthetic Task in their Business roles. Information about work or its result and governed coordination confer no clinical-work determination, allocation, handover, decision authority, worklist ownership or clinical-task ownership. No new subtype or decision is made. |
| §3.3 lines 163–171, ReportedTask and assurance | Unresolved, retained | [TaskOutcome] and [Q-10][q10] preserve the unresolved necessity, semantics, relationships, identity, immutability and lifecycle of `ReportedTask`. Earlier immutable-report wording remains history. Work completion supplies no independent assurance or accountable report by inference. |

The Q-10 Service-consumption and information-responsibility application remains
outside this reconciliation. The 18 mapped active Service-consumption rows,
37 responsibility contributions and distinct original endpoint/ownership
qualifications retain their earlier standing. The reusable method cannot
legitimise a new instance, owner, provider or relationship by analogy.

## Changed-file inventory and reference dispositions

| Repository path | Change |
| --- | --- |
| `enterprise-architecture/governance/architecture-authoring-praxis.md` | Add the proposed reusable method and Q-10 reference. The earlier Strategy succession and existing text are unchanged. |
| `docs/markdown/04-information-architecture/patterns/definition-to-accountability.md` | Pending historical-standing wrapper. The entire original source remains byte-identical within it. |
| `docs/markdown/04-information-architecture/README.md` | Current guidance links point to the Praxis. Label the original as historical pattern and example provenance. |
| `docs/markdown/04-information-architecture/information-families/healthcare-service.md` | Link the existing example's opening reference to maintained guidance. Family content, diagrams and superseded ranges remain as recorded. |
| `docs/markdown/04-information-architecture/information-families/task-work.md` | Replace the live method citation. The Task mapping, example and unresolved questions remain in place. |
| `enterprise-architecture/design/review/1.1.33/hcrl-1.1.33-001.pending.md` and `enterprise-architecture/design/evidence/1.1.33/001/` | Pending review, attributable Task, this matrix and the reconciliation Report. |

No current canonical element or separate maintained governance document
used the legacy file as a direct link target. The G1 and G2 review citations,
Dokimasia finding, earlier agent reports, migration and identity manifests,
legacy replay tooling and frozen publications retain their historical
locators. The original heading anchors remain available.

[source]: ../../../../../../docs/markdown/04-information-architecture/patterns/definition-to-accountability.md
[corpus]: ../../../1.1.5/002/after/corpus-accounting.json
[arb]: ../../../1.1.5/002/after/arb-remaining-source-dispositions.json
[q10]: ../../../../review/1.1.5/hcrl-1.1.5-002.pending.md#applied-reconciliation-and-final-residual-boundary
[accept]: ../../../../register/1.1.7/hcrl-1.1.7-001.complete.md#dr-1
[review]: ../../../../review/1.1.33/hcrl-1.1.33-001.pending.md
[method]: ../../../../../governance/architecture-authoring-praxis.md#apply-the-definition-to-accountability-pattern
[service-family]: ../../../../../../docs/markdown/04-information-architecture/information-families/healthcare-service.md#3-the-5-stage-healthcare-service-lifecycle-progression
[work]: ../../../../../../docs/markdown/04-information-architecture/information-families/task-work.md#4-relationship-to-domain03-business-work-classifications
[clinical]: ../../../../../../docs/markdown/03-business-architecture/metamodel/business-architecture-metamodel.md#37-clinical-work-integration-boundary
[ax18]: ../../../../../continuum/motivation/principle/architectural-axiom/b8cafe3cf5904d2bb9a9767260fddf78.md
[ServiceOffering]: ../../../../../continuum/application/data-object/topic/441b0891822f4add834ea930c3fe58b7.md
[ServiceProvision]: ../../../../../continuum/application/data-object/topic/8d41e9fb6a164deb93afb5fc4c671e10.md
[ServiceDelivery]: ../../../../../continuum/application/data-object/topic/4627ee33845744f2ae2e10c84e313755.md
[ServiceOutcome]: ../../../../../continuum/application/data-object/topic/4fb589629e7f405db44d6a87a2b5e36b.md
[ServiceAssurance]: ../../../../../continuum/application/data-object/topic/07a1f83c9b4e462eaef1595c2a50d560.md
[Order]: ../../../../../continuum/application/data-object/topic/2a791e0e1f6b45c0a57fb8233f73faa5.md
[TaskDefinition]: ../../../../../continuum/application/data-object/topic/1d6d4c3a2df440be94262855fa6564eb.md
[Task]: ../../../../../continuum/application/data-object/topic/c43139289cb649b4836521a96a51604c.md
[TaskFulfillment]: ../../../../../continuum/application/data-object/topic/30f4deffcd694f07bf54b2b192695d4f.md
[TaskOutcome]: ../../../../../continuum/application/data-object/topic/08d8ee19a30f418f9d5bc497ced0d1ef.md
