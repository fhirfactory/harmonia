<!-- Copyright (c) 2026 Mark Hunter. SPDX-License-Identifier: GPL-3.0-or-later -->

# Final residual RAD authority dispositions

**Pending review 1.1.37/001.** Scope is [accepted 1.1.36/001 DR-4][dr4] and the
[prior provision matrix][prior]. The table splits mixed dependencies where
different dispositions apply. Continuing authority is a bounded proposed
succession. Existing authority records the exact maintained rule already
governing. Historical-only refers to independent current authority and preserves
original standing and useful provenance. A candidate detail remains a candidate
even when its evidence is carried into canonical source.

| Item | Prior scope and evidence | Disposition | Exact maintained authority or historical treatment |
| --- | --- | --- | --- |
| S1 | [ICT lenses][lenses], opening and substitution test. The lens evaluates the technology realisation of an established responsibility. | Existing authority | [Strategy qualification][strategy] retains both the technical lens and substitution test. It does not allocate a lens Capability. |
| S2 | [ICT lenses][lenses], profiles 01–18 and Downstream Progression. Descriptions supply example queries and technical considerations. No approved EC-14 mapping or rule requiring the set as a mandatory checklist appears in DR-4 or the source. | Historical-only | Preserve all profiles as reusable explanatory vocabulary and provenance. Their names establish no mandatory catalogue, architecture allocation or technology selection. |
| S3 | [Five-stage model][tier] §§1–4, five stages, formula, examples and historical catalogue labels. The diagram describes how the former model was derived. [1.1.20][replacement] establishes a different catalogue with explicit scope correspondences. | Historical-only | Preserve original derivations and bounded EC-14 contribution and BC-17/18 decisions as evidence. Do not apply the formula to the accepted replacement catalogue, infer Capability ancestry or reassign B2.1 endpoints. |
| S4 | [Five-stage model][tier] §5 and reusable responsibility passages. Distributed participation does not distribute responsibility, and material traceability does not require exhaustive matrices. | Existing authority | [Strategic boundary][strategic-boundaries], [Business qualification][behaviour] and [Step B][stepb] govern the enduring tests. |
| B1 | [Business metamodel][business] §1.2 first two numbered rules. They specify global Capability and CT1-local Feature scope uniqueness. [Current naming][naming] retains applicable name uniqueness rules. | Continuing authority | [Capability and Feature scope uniqueness][uniqueness] carries the exact clauses. See the narrowly scoped field/standing decision below. This transfer creates no naming validator or new name allocation. |
| B2 | Same source §§1.2, 7–8, explicit Home versus ownership/Realisation and qualified Actor-as-Role reference. The optional contextual qualifier supplies no new Role. | Existing authority | [Explicit Home][home], [identity and naming][naming] and [Actor qualification][actor] govern context and identity. [ArchiMate mapping][roles] says qualified references are references. Preserve the original rendering grammar and examples as locators. |
| B3 | Same source §§7.1–7.3, 8.1–8.5 and 8.7, literal Actor rendering, typed CT/FN/SV/PR paths, relocation codes, legacy ID aliases and proposed tooling. [Current naming Legacy fields][legacy-names] explicitly treats old structural paths and aliases as evidence. | Historical-only | Preserve original spellings, owners, alias history, and direct source/canonical correspondence. Current UUID identity, governed names and accepted aliases remain under the maintained contract. No path code is issued or reused. |
| B4 | Same source §8.6, [G1 K9][k9] and Q-02. Established owner permits bounded derivation despite unresolved ancestry. Presentation does not establish ancestry or identity. | Existing authority | [Business qualification][behaviour], [Step B][stepb] and [Capability/Feature profile][profile] preserve the restriction. Retain K9's partial Client Administration/Person Identity/Identifier Resolution lineage as evidence, with no synthetic completion or reassignment. |
| B5 | Same source §§3.6 and 5, Capacity genuinely differs by service-delivery context. Generic state capture and other cross-cutting machinery do not establish shared Business ownership. | Continuing authority | [Business context and sufficiency][context] carries the operative rule. [AX-18][ax18] preserves context-level responsibility versus higher-order consumers and operational versus clinical authority. Named HSO adjustments remain bounded by their subjects. |
| B6 | Same source §§3.6 and 9, reusable composition/configured Praxis can suffice without a specialised Business Function if it expresses the required responsibility. | Continuing authority | [Business context and sufficiency][context] carries the whole test. No generic Feature-to-Function relationship, new Role, obligation or deployment follows. |
| B7 | Same source §§5–6, non-transfer of information/behaviour responsibility and upstream meaning versus representations. | Existing authority | [Business-to-Information trace][trace], [Information guardrails][guardrails] and [AX-06/18][axioms] control. Historic example labels are no basis to reallocate Security, Exchange, Presentation or Workflow custody/ownership. |
| B8 | Same source §6.1, what Harmonia previously received, knew, asserted, managed, decided, communicated or did may be preserved as immutable operational history. Later changes do not rewrite that history. | Continuing authority | [Historical operational truth][history] retains the bounded permission and non-rewrite rule together. Current authoritative state, originating authority and transient observations remain distinct. |
| B9 | Same source §6.2, Business-layer terminology and material Healthcare Service context. Only context material to meaning, authority, coordination, progression or accountability must remain identifiable. | Continuing authority | [Business context and sufficiency][context] retains the trigger and excludes Organisation, Location, Practitioner or Role as a proxy. No universal binding, identifier, FHIR representation or implementation requirement. |
| B10 | Same source §9, 2026-10-09 semantic sufficiency and original assurance qualification. Adequate semantic coverage is independent of graph density and incomplete codes. | Continuing authority | [Business semantic sufficiency][sufficiency] carries bounded asymmetry, established scope and exclusions. The two Roles, five Functions, three Processes, three Services and three Interactions retain original qualification. Evidence use supplies no new assurance allocation. |
| I1 | [Information metamodel][information] §§1–4, semantic classifications and nine dimensions. Collection, Relationship and Assembly have since acquired more precise contracts. | Existing authority | [Concept characteristics][concepts], [Information Relationship][relationship] and [Assembly and View][assembly] control. Keep qualified multi-category characteristics. Classification provides no accepted instance, universal field, physical hierarchy or native mapping. |
| I2 | Same source §2.1 category examples and §3 suggested status/terminology values. The source applies characteristics only where meaningful. | Historical-only | Preserve examples and terminology as illustrative material. The accepted meaning of individually established subjects comes from their elements. No new Event, Assertion, lifecycle state or taxonomy instance. |
| I3 | Same source §§3.9 and 4, effective versus recording time and supported bi-/multi-temporal reconstruction. The canonical [IU historical integrity contribution][iutime] already records the as-of obligation explicitly. | Existing authority | [Information Concept temporal distinction][concepts] applies generally. [IU historical integrity][iutime] governs recorded durable information in its stated scope. No universal query API, retention, temporal schema or recovery model is implied. |
| I4 | Same source §6.1 historical Identity/Metadata/Content/Context partition and associated original links. | Historical-only | [1.1.25 DR-2][iu25] controls the current allocation and peer OperationalMetadata. Preserve the original four-part link where the citation identifies the superseded partition itself. |
| I5 | Same source §6.5, management Context concerns and five live usages including Metabolē and Mneme value Context. | Continuing authority | [Information Unit management concerns][iumgmt] gives the exact semantic list and distinctions a stable location in the existing IU. The current allocation and façade contracts govern. Provenance does not confer originating authority. Preserve Version/Active Generation and activity/security Context separation. |
| I6 | [Containment pattern][contain] §2.1, permitted Organisation, Location and OfferedHealthcareService family examples and comparable concept subtypes. | Continuing authority | [Permitted recursive containment][recursion] preserves those compatible-family permissions. [Qualified containment][contain-current] protects Person/family relationship limits. [Current representation][representation] governs native relationships. Existing attributed family meanings survive on their subjects. |
| I7 | Same source §§2.1 and 3.1, example hierarchies, “typically single parent” and comparison of lifecycle/member behaviour. | Historical-only | Preserve examples as evidence of intended modelling. They do not restrict recursion to three families, assert global multiplicity or override the explicit Collection semantics exception in [membership][membership]. |
| I8 | [Domain03 traceability][domaintrace] §2.1 explicitly labels the Healthcare Service Administration example a mandatory reference. The original decision separates mapping responsibility from referenced participant responsibility and authority. | Continuing authority | [Mandatory bounded Healthcare Service derivation reference][healthref] retains the original diagram and graph semantics as a bounded reference. Original labels are decision locators. No current identity correspondence, instance, edge or universal service context follows. |
| I9 | Same source §§2.2–2.4 and 3, examples and historical programme scope. | Historical-only | Preserve Person/Order examples and historical 137-Feature programme. Established Task/Work responsibility, orthogonal controls, Q-10 and ReportedTask qualifications continue through [maintained trace][trace], [guardrails][guardrails] and [1.1.33][definition]. |
| D1 | [Component register][components] Auditability and R1.x/R2.x availability, U07; [1.1.29 DR-4][kleio29] fixes foundation durable capture and directly distinguishes replicas from independent targets. | Existing authority | [Kleio foundational capture][kleio] and [AX-07][axioms] require authoritative durable capture and controlled fail-closed/recovery semantics. Mandatory capture cannot be reconstructed from diagnostics. |
| D2 | Same U07 section’s R1.x/R2.x multiple independent targets through Mneme/Mnemosyne, harmonisation SEP and unresolved mechanism. Canonical [Kleio scope wrapper][oldkleio] identifies the bounded foundation supersession. | Historical-only | Preserve original release-qualified independent-target model and history. The independent-target constraint still applies where targets are genuinely independent, under [1.1.29 DR-4][kleio29]. It does not govern replicas or reintroduce old foundation storage. |
| D3 | Same source U12 release-bounded vocabulary and compartment/classification meanings. The source splits Calliope definitions/content from Themis policy. | Existing authority | [Calliope controlled nomenclature][vocabulary] preserves the exact U12 catalogue categories and qualification. [1.1.29 DR-6][themis29] expressly retains the open IU-less and ACCESS/CHANGE/FORWARD mapping decisions. Membership alone never grants permission. |
| D4 | Same source Identity/role, authorisation administration, deferred release vocabulary and Q-07 support/type proposals. | Existing authority | [Themis operating authority][themis] and [1.1.29 DR-6][themis29] control resolved contracts. The older links identify originating facets and specific deferrals. Keep pending external identity, role and vocabulary details, candidate C rows and support bundles qualified. |
| D5 | [Persistence domains][domains] U06/U07/U08/U11, three semantic domains, coherent C&G and O&A partitionability without altered identity, provenance, relationships or meaning. | Existing authority | [Mnemosyne semantic responsibility domains][mnemosyne] preserves exact guardrails, compartment validation/reapplication and governance separation. Later [Kleio][kleio] and [Themis][themis] govern their bounded storage and policy contracts. |
| D6 | Same source Journey locality as potential key, candidate exemplars, proposed storage and topology. | Historical-only | No shard key, physical separation, extra persisted object or universal durable observation was established. Preserve [Journey's accepted scope][journey] and original candidate storage context. |
| D7 | [Middleware forwarding][middleware], operation ownership/enforcement, pass-off and originating/receiving identity. [1.1.29][kleio29] explicitly changes essential capture and durable work semantics. | Existing authority | [Petasos handoff][petasos], [Themis operating authority][themis] and [Kleio DR-4][kleio29] govern adopted boundaries. FORWARD may be governed independently of ACCESS. Keep trusted origin and receiving/acting identity distinct. No implicit authority or transport method. |
| D8 | Same source old precomputed PEP-Criteria, suggested Context lifecycle and collaboration/transport examples. The current Themis contract supersedes the legacy PEP-Criteria representation. | Historical-only | Retain original source plus supersession records. [Ergo governed Context processing][ergo], [IU][iumgmt] and [Themis authority][themis] preserve current boundaries. No new protocol, Context lifecycle, forwarding implementation or audit staging. |
| D9 | [Pathway and handoff][pathway], U06 Praxis scope/Pathway Aggregation [0..1] and U19 one-Ergo qualification; U18 continuation semantics. | Existing authority | [Praxis operational context][praxis] carries the exact qualified contribution. Its later source-qualified continuation paragraphs retain output-to-next-input meaning without choosing a carrier or making Praxis an execution engine. [1.1.21][journey] retains separate observation. |
| D10 | Same source fan-out and narrow ActionableTask handoff, semantic selection versus execution concurrency, distinct undertakings and by-value Parcel carrying references within the qualified pattern. | Existing authority | [Petasos handoff][petasos] and [Petasos fan-out source contribution][fanout] preserve scoped semantics. No universal reference-only messaging or copy-per-subscriber, allocation or inferred queue/undertaking state. |
| D11 | Same source CDG-37/53, target identity, TaskOutcome, detailed lineage and continuation representation. | Historical-only | Preserve the bounded deferrals and original U decisions as source correspondence. Later design decisions can reuse the records without inheriting a requirement to implement the candidate variants. |
| D12 | [Pylai interaction][pylai-source], U14/U15 ingress, explicit authoritative Pragma/Task acceptance and distinction from earlier protocol/queue/cache progress. | Continuing authority | [Pylai durable acceptance][pylai-ingress] preserves the exact adopted requirement and initial Context versus developer mapping boundary. REC-001 remains a minimum and no new handover or ACK algorithm follows. |
| D13 | Same source specialised EgressHoros, return to originating Praxis before Context unload completes. | Continuing authority | [Egress handover][pylai-egress] preserves result ordering and uncertainty. No required successful external reply, runtime blocking or persistence allocation. |
| D14 | Same source executing Ergo Broker versus Server READ/SEARCH and mediated change paths. The existing element names all three patterns, and the source supplies their exact limits. | Continuing authority | [Broker and Server boundaries][pylai-server] retain no-fabricated-work rules, Mneme Adhoc access/search and Context contracts, own-responsibility separation, and same active Diadromí only. [Diadromí loss and recovery][diad] remains qualified and unchanged. |
| D15 | Same source unestablished Controller generalisation, Horos/API, schema and transport details; CDG-50 and original U decisions. | Historical-only | Retain open design and candidate standing separately. Neither this succession nor the existing canonical Pylai/Horos descriptions resolve those questions. |

## Decision for the Solution Architect

**Naming-field applicability for the accepted replacement catalogue.** The
original Business rule speaks of a “name” across the historical CT1/CT2/CT3
population and a Feature “name” within its CT1. Current governance defines three
names, uses explicit Home where established, and requires preservation of
applicable uniqueness. Neither text identifies equivalence between the old
field and each current name field across the replacement population. Adopt
the unchanged scope constraints at the maintained location and preserve
established catalogue assignments. If broader enforcement on a specific
current field is intended, identify that field and population explicitly.
No new cross-catalogue collision or rename rule is inferred.

## Authority retirement assessment

The bounded candidate gives every DR-4 provision a maintained destination or a
historical disposition. **At the accepted 1.1.36 baseline, the continuing
provisions still depend on the legacy sources.** Upon acceptance, the naming
question can be adjudicated using the maintained rule and recorded evidence.
It would not require treating the historical directory as independent authority.
The reconciled DR-4 scope would then have no identified remaining independent
authority there. This assessment does not infer the standing of every other
legacy path from DR-4.

Original source paths, input pins, line/range selectors, original IDs and
aliases, immutable HCRLs/publications and historical replay inputs remain
preservation dependencies. The remaining rendered links include historical and
qualified evidence, and require a separate reference/archival assessment before
physical retirement. See the [change and reference inventory][inventory].

[dr4]: ../../../../register/1.1.36/hcrl-1.1.36-001.complete.md#dr-4
[prior]: ../../../1.1.36/001/after/provision-dispositions.md
[inventory]: change-inventory.md
[lenses]: ../../../../../../docs/markdown/02-strategy/capabilities/ict-foundation-lenses.md
[tier]: ../../../../../../docs/markdown/02-strategy/capability-maps/capability-tier-model.md
[business]: ../../../../../../docs/markdown/03-business-architecture/metamodel/business-architecture-metamodel.md
[k9]: ../../../../../../docs/markdown/04-information-architecture/reviews/package2-g1-review.md#11-k9--capability-metamodel-typing
[information]: ../../../../../../docs/markdown/04-information-architecture/metamodel/information-architecture-metamodel.md
[contain]: ../../../../../../docs/markdown/04-information-architecture/patterns/containment-and-collections.md
[domaintrace]: ../../../../../../docs/markdown/04-information-architecture/traceability/domain03-traceability.md
[components]: ../../../../../../docs/markdown/05-information-systems-architecture/component-register.md
[domains]: ../../../../../../docs/markdown/05-information-systems-architecture/data-and-persistence.md#persistence-responsibility-domains
[middleware]: ../../../../../../docs/markdown/05-information-systems-architecture/middleware.md#local-forwarding-enforcement-and-essential-audit-capture
[pathway]: ../../../../../../docs/markdown/05-information-systems-architecture/pathways-journeys-and-handoff.md
[pylai-source]: ../../../../../../docs/markdown/05-information-systems-architecture/pylai-external-interoperability.md
[replacement]: ../../../../register/1.1.20/hcrl-1.1.20-001.complete.md#dr-4
[iu25]: ../../../../register/1.1.25/hcrl-1.1.25-001.complete.md#dr-2
[kleio29]: ../../../../register/1.1.29/hcrl-1.1.29-001.complete.md#dr-4
[themis29]: ../../../../register/1.1.29/hcrl-1.1.29-001.complete.md#dr-6
[journey]: ../../../../register/1.1.21/hcrl-1.1.21-001.complete.md
[definition]: ../../../../register/1.1.33/hcrl-1.1.33-001.complete.md
[axioms]: ../../../../../governance/architectural-axioms.md
[naming]: ../../../../../governance/canonical-identity-and-naming.md
[legacy-names]: ../../../../../governance/canonical-identity-and-naming.md#legacy-fields-and-types
[uniqueness]: ../../../../../governance/canonical-identity-and-naming.md#capability-and-feature-scope-uniqueness
[home]: ../../../../../governance/architecture-modelling-strategy.md#explicit-architectural-home
[roles]: ../../../../../governance/archimate-model-mapping.md
[profile]: ../../../../../governance/capability-feature-profile.md
[representation]: ../../../../../governance/continuum-representation.md
[strategy]: ../../../../../governance/architecture-authoring-praxis.md#strategic-qualification
[strategic-boundaries]: ../../../../../governance/architecture-authoring-praxis.md#evaluate-strategic-logical-component-boundaries
[behaviour]: ../../../../../governance/architecture-authoring-praxis.md#business-behaviour-qualification
[actor]: ../../../../../governance/architecture-authoring-praxis.md#actor-role-qualification
[stepb]: ../../../../../governance/architecture-authoring-praxis.md#apply-step-b-capability-and-information-traceability
[context]: ../../../../../governance/architecture-authoring-praxis.md#business-context-and-sufficiency
[history]: ../../../../../governance/architecture-authoring-praxis.md#historical-operational-truth
[sufficiency]: ../../../../../governance/architecture-authoring-praxis.md#business-semantic-sufficiency
[trace]: ../../../../../governance/architecture-authoring-praxis.md#business-to-information-traceability
[guardrails]: ../../../../../governance/architecture-authoring-praxis.md#information-modelling-guardrails
[concepts]: ../../../../../governance/architecture-authoring-praxis.md#information-concept-characteristics
[relationship]: ../../../../../governance/architecture-authoring-praxis.md#information-relationship-pattern
[assembly]: ../../../../../governance/architecture-authoring-praxis.md#assembly-view-semantics
[contain-current]: ../../../../../governance/architecture-authoring-praxis.md#qualified-information-containment
[membership]: ../../../../../governance/architecture-authoring-praxis.md#collection-membership
[healthref]: ../../../../../governance/architecture-authoring-praxis.md#healthcare-service-trace-reference
[ax18]: ../../../../../continuum/motivation/principle/architectural-axiom/b8cafe3cf5904d2bb9a9767260fddf78.md
[iutime]: ../../../../../continuum/business/business-object/10284034c8534b639284386b064f2c54.md#durable-history-and-temporal-integrity
[iumgmt]: ../../../../../continuum/business/business-object/10284034c8534b639284386b064f2c54.md#information-unit-management-concerns
[kleio]: ../../../../../continuum/application/application-component/fefda110e2274884ad58906733606efd.md#foundational-kleio-capture
[oldkleio]: ../../../../../continuum/application/application-component/fefda110e2274884ad58906733606efd.md#auditability-and-availability
[vocabulary]: ../../../../../continuum/application/application-component/466ad8f75a954c0581b5bba090443849.md#authorisation-nomenclature
[themis]: ../../../../../continuum/application/application-component/899d34ec491948b68aad09e507dea6d1.md#foundational-infrastructure-authorisation
[mnemosyne]: ../../../../../continuum/application/application-component/7985e647bf9e4ca3ba70faf9e3e4ae02.md#mnemosyne-semantic-responsibility-domains
[petasos]: ../../../../../continuum/application/application-component/195e5f10db8e419391354197b5d7a8cc.md#persistent-handoff-without-information-ownership
[fanout]: ../../../../../continuum/application/application-component/195e5f10db8e419391354197b5d7a8cc.md#qualified-handoff-fan-out
[ergo]: ../../../../../continuum/application/application-component/49c9eb2bef0c47b8b5328621d5fc5479.md
[praxis]: ../../../../../continuum/application/data-object/0f961462340348b290fd844357d54d67.md#praxis-operational-context-and-assurance
[pylai-ingress]: ../../../../../continuum/application/application-component/e3e4147fea3640198dc251ed41ee854d.md#pylai-pathway-durable-acceptance
[pylai-egress]: ../../../../../continuum/application/application-component/e3e4147fea3640198dc251ed41ee854d.md#pylai-egress-handover
[pylai-server]: ../../../../../continuum/application/application-component/e3e4147fea3640198dc251ed41ee854d.md#pylai-broker-and-server
[diad]: ../../../../../continuum/application/data-object/978f5c2bd2d343ffaf3a13dff700c258.md#diadromi-transience-loss-and-recoverability
[recursion]: ../../../../../governance/architecture-authoring-praxis.md#permitted-recursive-containment
