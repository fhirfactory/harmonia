<!-- Copyright (c) 2026 Mark Hunter. SPDX-License-Identifier: GPL-3.0-or-later -->

# Step B provision dispositions

The [source method][source] was examined against accepted working-tree
Architecture 1.1.33 at HEAD `f2e5173308fe14cb9859118e208df5d180ab0667`.
Its entry SHA-256 is
`5355ce53e20dc363c7cc10e50ef8c68efe5c896f8edd1d292b54d5b90c633367`.
[Corpus accounting][corpus] retained the method as derivation governance.
[U20][u20] records the original B1 instruction and A4 scope. [U21][u21]
records the original B2.1 instruction. The [accepted migration][acceptance]
preserved unretired source authority and its standing. The
[pending review][review] proposes bounded succession.

## Rule dispositions

| Provision | Maintained successor | Scope and preserved qualification |
| --- | --- | --- |
| B1-R01 — Dual Anchor | [Authoring Praxis][r01] | Business Capability explains why, Business Enabling Capability explains what reusable capability Harmonia provides. Both anchor the reasoning and retain distinct purpose, existing identifiers and unresolved ancestry. Neither is manufactured. |
| B1-R02 — No Layer Skipping | [Authoring Praxis][r02] | Preserve meaningful enabling capability, behaviour, information and application responsibility reasoning. Component-level summaries can navigate the reasoning. No direct mapping replaces it and no exhaustive path is imposed. |
| B1-R03 — Information Relationship Semantics | [Authoring Praxis][r03] | Requires, Consumes and Produces remain distinct. Semantic consumption is not destructive removal. Metabolē carriage establishes none of these relationships automatically. |
| B1-R04 — Function Semantics | [Authoring Praxis][r04] and its cross-view definition | Trace a defined change of information or capability-concern state. The Function's size or exposure does not determine its type. Owning Capability/Feature remains bounded. |
| B1-R05 — Service Semantics | [Authoring Praxis][r05] and its cross-view definition | Identify what a client can request, obtain or be informed about, with the Service Contract. Direct Function fulfilment, Processes, or both are allowed. No automatic Function-to-Service allocation. |
| B1-R06 — Process Semantics | [Authoring Praxis][r06] and its cross-view definition | Ordered Function decomposition and recursive composition remain valid. Function-level information traceability is primary. A Process-level aggregate can aid reasoning and cannot replace the underlying traces. |
| B1-R07 — Semantic Independence from Modelling Frameworks | [Authoring Praxis][r07] · [Metabolē Realisation][realisation] | Frameworks represent Harmonia meanings. They do not redefine Function, Service or Process, or equate an architectural Realisation to a common type. |
| B1-R08 — Accountability | [Authoring Praxis][r08] | Contract fulfilment, defined state change and progression/coordination of constituent Functions remain respectively accountable at Service, Function and Process scope. |
| B1-R09 — Additive Metabolē Progression | [Authoring Praxis][r09] · [Metabolē][metabole] | Preserve optional Service fulfilment via additive progression. Earlier results remain available only within applicable security, information-management and lifecycle constraints. |
| B1-R10 — Function Information Accountability | [Authoring Praxis][r10] · [Metabolē][metabole] | Only relationships material to a Function's state transition are traced. Carriage grants neither consumption nor accountability. |
| B1-R11 — Derivation Provenance | [Authoring Praxis][r11] · [Metabolē][metabole] | Retain sufficient information-to-origin/request derivation. Derivation, audit evidence and assurance evidence remain distinct. No transfer from Kleio or Dokimasia. |
| B1-R12 — Metabolē Realisation | [Authoring Praxis][r12] · [Metabolē Realisation][realisation] | Pragma and Pylai.Diadromí retain the existing Realisation meanings and distinct application management, lifecycle and persistence boundaries. |
| B2-R05 — Capability Is Independent of Care Delivery Context | [Capability / Feature profile][b205] | Setting, delivery mode, temporal pattern and organisational arrangement alone create no distinct Business Capability. |
| B2-R06 — Context Independence Test | [Capability / Feature profile][b206] | If the business ability has not materially changed, the Capability remains the same. The exclusion of Acute, Planned/Scheduled and Longitudinal Care from the original ICD CT2 decomposition and all illustrative contexts retain their exact meaning. No successor decomposition is inferred. |
| B2-R07 — Health Information Access Scope | [Authoring Praxis][b207] | Preserve the original individual health, clinical state, care intent, delivery and outcomes scope and exclusions for general operational, workforce, financial, corporate or service-resource access. It does not decide edge cases or allocate other enabling capabilities. The rule remains bounded to the adjudicated concern and creates no new catalogue definition or E02.01 restriction. |

## Related provisions and dependencies

| Provision or dependency | Disposition |
| --- | --- |
| Authority, baseline and application restraint | The [maintained method][method] records A4's sufficiently faithful candidate baseline, no independent B1 PASS, the seven original B2.1 relationships and no B2.2 start. The example and candidate deferrals remain bounded. The fixed list of existing responsibilities is preserved without requiring deployment components or allocating the six example Functions to software. |
| Function, Service and Process definitions | The [old Business metamodel][business] supplied the B1 cross-view definitions. Move those exact three defining excerpts to the [maintained method][method] and wrap the originals in place. Other Business rules, including owning Capability/Feature, external exposure, clinical-work authority and domain-specific Process justification, retain their recorded standing. |
| Context independence | The accepted [original catalogue][oldcatalogue] supplied B2-R05/R06. Move their exact text to the [Capability / Feature profile][capability]; preserve source headings and wrap only those rules. The catalogue's Capability/Feature population is not reactivated. |
| Feature framing | The [accepted Composition profile][framing] and [Architecture 1.1.20][replacement] govern the current hierarchy and replacement. No Business Capability → Feature path, nature-based identity assumption or missing Feature ancestry is inferred. |
| Traceability graph and recording | Preserve the [graph][graph], all node types and relationships, including optional Service and Process paths, meaningful Function-to-information relationships and application responsibility. Graph labels describe reasoning and no diagram edge allocates a native relationship or runtime path. Preserve source, type, rationale, standing and unresolved relationships under AX-17. |
| B2.1 enablement and replacement scope | Preserve the [original B2.1 record][b2] and [worked example][example] without changing their bytes. The [1.1.20 crosswalk][crosswalk] maps old Individual Care Delivery to B02, B03 and B06 by replacement scope. It maps the [old Health Information Access][oldhia] to [E02.01 Governed Information Access][currenthia] by scope correspondence. E02.01 includes governed retrieval and change. The source does not establish full equivalence or continuity of the seven trace edges. Their reassignment would require a separate Solution Architect decision supported by endpoint semantics. This candidate records the boundary and makes no reassignment. |
| Existing Metabolē authority | [Metabolē][metabole] retains semantic progression, ActivityContext and audit/assurance exclusions. Add a precise backlink to B1-R03 and an anchor on the existing Realisation section. Canonical metadata, provenance selectors, relationships and all other body text remain exact. |
| Retained historical references | Source reviews, B2.1 and example, dated Information Architecture B1 note, original Context/Persistence baseline note, legacy mapping/Completion Plan, completed HCRLs, identity and migration evidence, and frozen publications retain original locators. U20/U21 retain their historical links and now identify maintained authority separately. |

## Changed-file inventory

| Repository path | Change |
| --- | --- |
| `enterprise-architecture/governance/architecture-authoring-praxis.md` | Maintained Step B rules, graph, restraint and cross-view definitions. Earlier accepted sections preserved. |
| `enterprise-architecture/governance/capability-feature-profile.md` | B2-R05/R06 and their non-allocation boundary. |
| `enterprise-architecture/continuum/business/business-object/c34b4929f71946708d37dbe6c1da920a.md` | B1-R03 redirect and exact Realisation anchor. |
| `docs/markdown/05-information-systems-architecture/traceability/step-b-method.md` | Pending historical-standing wrapper enclosing original bytes. |
| `docs/markdown/02-strategy/capabilities/business-capabilities.md` | Wrap the original B2-R05/R06 only. |
| `docs/markdown/03-business-architecture/metamodel/business-architecture-metamodel.md` | Wrap the three relocated cross-view definitions only. |
| `docs/markdown/03-business-architecture/processes/business-processes.md` | Redirect live Process definition citation. |
| `docs/markdown/05-information-systems-architecture/README.md`, `candidate-feature-map.md`, `candidate-system-map.md`, `component-register.md` | Redirect live method links and README Metabolē citation. |
| `docs/markdown/05-information-systems-architecture/sources.md` | Identify U20/U21 historical locators and the maintained current sources. |
| `enterprise-architecture/design/review/1.1.34/` and `enterprise-architecture/design/evidence/1.1.34/001/` | Pending HCRL, formal Task, provision matrix and Report. |

[source]: ../../../../../../docs/markdown/05-information-systems-architecture/traceability/step-b-method.md
[corpus]: ../../../1.1.5/002/after/corpus-accounting.json
[acceptance]: ../../../../register/1.1.7/hcrl-1.1.7-001.complete.md#dr-1
[u20]: ../../../../../../docs/markdown/05-information-systems-architecture/sources.md#u20
[u21]: ../../../../../../docs/markdown/05-information-systems-architecture/sources.md#u21
[review]: ../../../../review/1.1.34/hcrl-1.1.34-001.pending.md
[business]: ../../../../../../docs/markdown/03-business-architecture/metamodel/business-architecture-metamodel.md#3-function-and-service-semantics
[oldcatalogue]: ../../../../../../docs/markdown/02-strategy/capabilities/business-capabilities.md#b2-r05
[replacement]: ../../../../register/1.1.20/hcrl-1.1.20-001.complete.md#dr-4
[crosswalk]: ../../../1.1.20/001/after/capability-model-replacement/semantic-correspondence.json
[method]: ../../../../../governance/architecture-authoring-praxis.md#apply-step-b-capability-and-information-traceability
[graph]: ../../../../../governance/architecture-authoring-praxis.md#traceability-graph
[capability]: ../../../../../governance/capability-feature-profile.md#b2-care-context-independence
[framing]: ../../../../../governance/capability-feature-profile.md#bec-composition-hierarchy
[oldhia]: ../../../../../continuum/strategy/capability/cc253aea3c5f489da0502df74dde1669.md
[currenthia]: ../../../../../continuum/strategy/capability/43146a505617462f96c38459b465bcf1.md
[metabole]: ../../../../../continuum/business/business-object/c34b4929f71946708d37dbe6c1da920a.md
[realisation]: ../../../../../continuum/business/business-object/c34b4929f71946708d37dbe6c1da920a.md#metabole-architectural-realisation
[b2]: ../../../../../../docs/markdown/05-information-systems-architecture/traceability/b2-1-individual-care-delivery-health-information-access.md
[example]: ../../../../../../docs/markdown/05-information-systems-architecture/traceability/health-information-access-worked-example.md
[b205]: ../../../../../governance/capability-feature-profile.md#b2-r05
[b206]: ../../../../../governance/capability-feature-profile.md#b2-r06
[b207]: ../../../../../governance/architecture-authoring-praxis.md#b2-r07
[r01]: ../../../../../governance/architecture-authoring-praxis.md#b1-r01
[r02]: ../../../../../governance/architecture-authoring-praxis.md#b1-r02
[r03]: ../../../../../governance/architecture-authoring-praxis.md#b1-r03
[r04]: ../../../../../governance/architecture-authoring-praxis.md#b1-r04
[r05]: ../../../../../governance/architecture-authoring-praxis.md#b1-r05
[r06]: ../../../../../governance/architecture-authoring-praxis.md#b1-r06
[r07]: ../../../../../governance/architecture-authoring-praxis.md#b1-r07
[r08]: ../../../../../governance/architecture-authoring-praxis.md#b1-r08
[r09]: ../../../../../governance/architecture-authoring-praxis.md#b1-r09
[r10]: ../../../../../governance/architecture-authoring-praxis.md#b1-r10
[r11]: ../../../../../governance/architecture-authoring-praxis.md#b1-r11
[r12]: ../../../../../governance/architecture-authoring-praxis.md#b1-r12
