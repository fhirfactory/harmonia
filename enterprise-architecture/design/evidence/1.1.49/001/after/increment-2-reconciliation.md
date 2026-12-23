<!-- Copyright (c) 2026 Mark Hunter. SPDX-License-Identifier: GPL-3.0-or-later -->

# Increment 2 reconciliation and proposed architectural text

Review input only · [Architecture 1.1.49/001](../../../../review/1.1.49/hcrl-1.1.49-001.pending.md) ·
[Instruction](../before/ai-agent-tasks/unresolved-bl-0016-increment-2-design.md)

Baseline [1.1.48/001](../../../../register/1.1.48/hcrl-1.1.48-001.complete.md), HEAD
`23065613a01afa858908926723505eb9e1c043af`, root previous 1.1.47.
[BL-0016 000.002](../../../../../backlog/BacklogItem-0016-Mechane-Foundation.v000.002.md)
describes a then-pending confirmation. The completed register establishes current standing.
Its DR-24 permits separately assigned development. It leaves Kleio, integration and Paradeigma obligations open.
Increment 1 working sources are candidate evidence only.

## Derivation

The [Principles](../../../../../governance/architectural-axioms.md) constrain the following review.

- AX-03/04 preserve native ApplicationComponent and final Element methods. The wrapper, lifecycle callbacks
  and tests realise Harmonia semantics without outsourcing component authority to CDI or extending ArchiMate.
- AX-06/07/14 preserve independent identity, ownership, permission and observation. Role supplies no grant.
  Retain [Themis enforcement](../../../../../continuum/application/application-component/899d34ec491948b68aad09e507dea6d1.md#mechane-enforcement)
  and [Kleio attribution](../../../../../continuum/application/application-component/fefda110e2274884ad58906733606efd.md#mechane-capture).
- AX-09/10 require ephemeral instance state and independent failure handling. Keep historical references
  without persisting live identity or treating local memory as durable authority.
- AX-14/15 separate refusal, timeout, interruption, uncertain effects and stale observation.
  A successful plant receipt cannot establish component success. AX-17 keeps proposed deviations
  visible pending adjudication. No candidate document changes current authority.

## Bounded proposal

Target the existing [Calliope component section](../../../../../continuum/application/application-component/466ad8f75a954c0581b5bba090443849.md#mechane-foundation).
Each numbered paragraph below supplies proposed wording for its corresponding DR. No new element,
relationship, Topic subtype, module or deployment boundary. No canonical edits in this submission.

1. **After identity.** Each significant realised SoftwareComponent also declares one mandatory Role Topic.
   Both Concept and Role remain fixed throughout its lifetime once established during initialisation.
   Role conveys no permission and does not extend the instance reference.
2. **Replace only the state representation sentence and field list.** Calliope represents actual condition
   as a public immutable OperationalState record with mandatory OperationalStatusEnum status and optional
   String operationalStatusReason and String operationalStatusDescription. The status-only constructor
   omits both strings. Preserve the following enum, ownership and progression rules unchanged.
3. **After state.** SoftwareComponent owns stable protected resources for its actual state and installed
   configuration. A concrete extensible ConfigurationObject supplies the common base. Installed graphs
   are immutable. Dynamic change requires explicit support, serialised type checking and application,
   and whole-snapshot publication only on success. Retain the previous snapshot on failure and account
   independently for effective behaviour. Termination closes change admission. Mechane retains its
   component-specific typed content and audit defaults.
4. **After common resources.** Common initialisation establishes identity, specifications, configuration
   and containment before specialised work. Successful finalisation defaults to OPERATIONAL and may
   defer readiness. Common termination attempts cleanup despite specialised failure and ends operational
   participation. Preserve primary failures. Permit Jakarta PostConstruct and PreDestroy annotations
   without requiring an operational container in Calliope-Models. **Matching guardrail change proposed**
   in root AGENTS.md §2 Calliope dependencies only. Allow jakarta.annotation-api for these lifecycle
   annotations only, proposed provided scope, with the consuming environment responsible for runtime
   availability. Permit Jakarta CDI API, injection support and a compatible provider in tests only.
   No production CDI implementation, discovery or service lookup. Verify effective scopes and packaging.
5. **Under Mechane responsibilities.** Plant operational indexes provide independent views over the same
   realised instances and protected resources, separate from containment. Preserve per-component and
   plant publication/subscription interests, availability and processing accountability across shared
   communications. Defer key representation and distributed protocols.

## Correspondence and limits

| Accepted contract | Disposition requested |
| --- | --- |
| DR-4–7, AC-1–3 | Preserve imported native contract. Working Element has final children() and validation methods. Keep runtime navigation distinct. No I1 acceptance. |
| DR-8/9, AC-4 | Add paragraph 1. Preserve [Topic](../../../../../continuum/application/data-object/9e2ffa9b4a1d4422a33c2a4bbcfc86ef.md) and [reference tuple](../../../../../continuum/application/data-object/fe1004a41192482bbf2bc1e2d2e505eb.md). Role, namespace sourcing and identity are distinct questions. |
| DR-10/11, AC-5 | Unchanged parent constraints. Deferred CDI association cannot demonstrate automatic assembly. Require explicit fixtures. |
| DR-12/13, AC-6 | Record generates private final fields but changes the explicit class declaration, value semantics and accessors. Confirm paragraph 2 before relying on equivalence. No enum change. |
| DR-14–23, AC-7–10/12–15 | Paragraphs 3–5 add common ownership, callback and future sharing constraints. Preserve independent actor tracking, host, typed associations, agents, metrics and plant-owned file. No I3 implementation. |
| DR-24, AC-11 | Recheck integrated candidate, dependency graph and consumers. Timed access mechanics and exact hooks stay engineering details. |

The [Calliope POM](../../../../../../calliope/pom.xml) does not directly declare Jakarta lifecycle or CDI.
Availability through transitive paths would not supply authority. Existing
[Topic equality](../../../../../../calliope/src/main/java/net/fhirfactory/harmonia/model/core/naming/Topic.java)
omits entry versions while [reference equality](../../../../../../calliope/src/main/java/net/fhirfactory/harmonia/model/core/operations/entity/datatypes/SoftwareComponentInstanceReference.java)
includes them. Do not change either or infer registry grouping. Preserve
[individual tracking](../../../../../continuum/strategy/capability/ab05af1086b44ee3a866ff1beff76a5a.md#mechane-tracking).

If adopted, reconcile BL-0016 through a successor revision preserving 000.002. Update Activity 2 and
AC-4/6 for Role and record semantics, add utility, configuration, lifecycle and real CDI coverage,
retain AC-5 and AC-11, all exclusions and I3 ownership. Reconcile guardrails and canonical text under
explicit application authority, validate the changed baseline and repeat dependency review before
dependent work. This assessment proposes no change to existing release sequencing.
