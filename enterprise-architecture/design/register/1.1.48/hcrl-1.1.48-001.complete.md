<!-- Copyright (c) 2026 Mark Hunter. SPDX-License-Identifier: GPL-3.0-or-later -->

| Decision Review | Subject | Solution Architect Disposition | Comment |
| --- | --- | --- | --- |
| [DR-1](#dr-1) | Representation hierarchy | ACCEPT | Applied to design |
| [DR-2](#dr-2) | Ownership and incorporation | ACCEPT | Applied to design |
| [DR-3](#dr-3) | Metamodel scope | ACCEPT | Applied to design |
| [DR-4](#dr-4) | Import revision and fidelity | ACCEPT | Applied to design |
| [DR-5](#dr-5) | Element and datatype closure | ACCEPT | Applied to design |
| [DR-6](#dr-6) | Generic test foundation | ACCEPT | Applied to design |
| [DR-7](#dr-7) | Java extension boundary | ACCEPT | Applied to design |
| [DR-8](#dr-8) | Concept and naming | ACCEPT WITH QUALIFICATION | Applied to design |
| [DR-9](#dr-9) | Instance identity | ACCEPT WITH QUALIFICATION | Applied to design |
| [DR-10](#dr-10) | Parent and children | ACCEPT WITH QUALIFICATION | Applied to design |
| [DR-11](#dr-11) | Containment lifecycle | ACCEPT WITH QUALIFICATION | Applied to design |
| [DR-12](#dr-12) | OperationalState semantics | ACCEPT WITH QUALIFICATION | Applied to design |
| [DR-13](#dr-13) | State progression | ACCEPT WITH QUALIFICATION | Applied to design |
| [DR-14](#dr-14) | Mechane dependency direction | ACCEPT WITH QUALIFICATION | Applied to design |
| [DR-15](#dr-15) | Hosting association | ACCEPT WITH QUALIFICATION | Applied to design |
| [DR-16](#dr-16) | Application behaviour navigation | ACCEPT WITH QUALIFICATION | Applied to design |
| [DR-17](#dr-17) | Topic direction and selection | ACCEPT WITH QUALIFICATION | Applied to design |
| [DR-18](#dr-18) | Metrics ownership | ACCEPT WITH QUALIFICATION | Applied to design |
| [DR-19](#dr-19) | Configuration binding | ACCEPT WITH QUALIFICATION | Plant file, typed objects |
| [DR-20](#dr-20) | Plant ThemisAgent and component PEPs | ACCEPT WITH QUALIFICATION | Supersedes original allocation |
| [DR-21](#dr-21) | Shared KleioAgent and component defaults | ACCEPT WITH QUALIFICATION | Origin-specific defaults |
| [DR-22](#dr-22) | Individual tracking | ACCEPT WITH QUALIFICATION | Applied to design |
| [DR-23](#dr-23) | Downstream scope | ACCEPT | Applied to design |
| [DR-24](#dr-24) | Software sequencing and verification | ACCEPT WITH QUALIFICATION | Assignment required |
| [DR-25](#dr-25) | Task issuance evidence | ACCEPT WITH QUALIFICATION | Preparation Task only |
| [DR-26](#dr-26) | Bounded Minutiae | ACCEPT | Yes, reviewed group only |

# HCRL — BL-0016 Mechane Foundation

**Complete · Architecture 1.1.47 → 1.1.48 · iteration 001.**

Mark Hunter, Solution Architect, [confirmed the incorporated result](../../evidence/1.1.48/001/before/final-confirmation.md)
under Review Praxis §6 and authorised allocation, publication and registration.
All 26 dispositions retain their qualifications. The [confirmed pending record](../../review/1.1.48/hcrl-1.1.48-001.pending.md)
remains unchanged for correspondence. This registration closes the architecture
review. BL-0016 revision 000.002 retains three independently verifiable increments.
Software allocation remains deferred. No software or Git transition was authorised.

Mark Hunter, Solution Architect, issued the [consolidated dispositions](../../evidence/1.1.48/001/before/ai-agent-tasks/UNRESOLVED-bl-0016-dispositions.md).
Each entry below records his instruction followed by Codex's application finding.
The [reviewed HCRL snapshot](../../evidence/1.1.48/001/before/reviewed-hcrl.md.txt)
retains all prior proposals and questions. The [preparation Task](../../evidence/1.1.48/001/before/ai-agent-tasks/UNRESOLVED-bl-0016-mechane-foundation.md)
and [preparation Report](../../evidence/1.1.48/001/after/ai-agent-reports/20261223T055212Z-bl-0016-mechane-foundation.md)
remain unchanged. The original proposal and backlog revision 000.001 retain historical standing only.

**Origin and result.** [Architecture 1.1.47](../../register/1.1.47/hcrl-1.1.47-001.complete.md)
on `feature/BL-0016-Mechane-Foundation` at `bf9a981ae305b2f7a9ef84327f9a26264b89a032`.
[Reconciled proposal](../../evidence/1.1.48/001/after/mechane-foundation-proposal.002.md)
and [BL-0016 revision 000.002](../../../backlog/BacklogItem-0016-Mechane-Foundation.v000.002.md)
correspond to the incorporated definitions in
[Calliope](../../../continuum/application/application-component/466ad8f75a954c0581b5bba090443849.md#mechane-foundation),
[Themis](../../../continuum/application/application-component/899d34ec491948b68aad09e507dea6d1.md#mechane-enforcement),
[Kleio](../../../continuum/application/application-component/fefda110e2274884ad58906733606efd.md#mechane-capture)
and [Controlled Service Recovery](../../../continuum/strategy/capability/ab05af1086b44ee3a866ff1beff76a5a.md#mechane-tracking).
See the [application Report](../../evidence/1.1.48/001/after/ai-agent-reports/20261223T061714Z-bl-0016-application.md)
and [result hashes](../../evidence/1.1.48/001/after/candidate/result.sha256).

**Verification.** Canonical validation, manifest check, five mutation tests, schema,
references and deterministic candidate projection passed. The [comparison](../../evidence/1.1.48/001/after/candidate/comparison.txt)
shows only the four intended element changes. Nineteen existing information
classification uncertainties remain. No organisational change or Archi submission.
The confirmed candidate used 1.1.47 for comparison. The [single patch allocation](../../evidence/1.1.48/001/after/release-1.1.48/allocation.json)
established 1.1.48. The [publication Report](../../evidence/1.1.48/001/after/ai-agent-reports/20261223T062121Z-mechane-publication.md)
records verification of the released projection, reader and narrative.
The [confirmed manifest](../../evidence/1.1.48/001/before/confirmed-manifest.md.txt)
preserves the candidate digest before release-specific regeneration.

<a id="dr-1"></a>
## DR-1 — Representation hierarchy

**Solution Architect · ACCEPT**

Adopt the three-level representation hierarchy:

- ApplicationComponent: component within the solution architecture.
- SoftwareComponent: component within a software library or realised software solution.
- MechaneSoftwareComponent: first-class actor within the operational software landscape.

**Application.** Calliope now defines the hierarchy and the Mechane boundary. AC-7 checks inheritance.

<a id="dr-2"></a>
## DR-2 — Ownership and incorporation

**Solution Architect · ACCEPT**

ApplicationComponent and SoftwareComponent belong within Calliope-Models. MechaneSoftwareComponent belongs within Mechane.

Apply the corresponding architectural responsibility clarifications.

**Application.** Responsibilities are incorporated in the four linked owners. The Mechane module remains prospective software work under DR-14.

<a id="dr-3"></a>
## DR-3 — Metamodel scope

**Solution Architect · ACCEPT**

No formal ArchiMate or Continuum metamodel profile extension is required. The additional classes are software representation specialisations.

**Application.** Projection comparison confirms stable identities and no change to organisation, relationships or views. No profile edit.
The released [ArchiMate XML](../../archimate/published/1.1.48/Harmonia-Architecture.xml)
matches the confirmed projection with only the release value changed.
[Reader](../../../documentation/continuum-manifest/published/1.1.48/continuum.html)
and [RAD PDF](../../../documentation/continuum-rad/published/1.1.48/continuum-rad.pdf)
were published. [Release correspondence](../../evidence/1.1.48/001/after/release-1.1.48/correspondence.txt)
verifies both XML destinations, publication inventories and representative Mechane text.
Release validation, schema, references, reader smoke test and 3,215 local link checks passed.

<a id="dr-4"></a>
## DR-4 — Import revision and fidelity

**Solution Architect · ACCEPT**

Approve source revision `3c03750a6863b2c48343c4fbe8c4e19fd846b6cf`.

Preserve the existing 79-type ArchiMate package, applicable tests, source provenance, licence evidence and implementation fidelity.

**Application.** BL-0016 I1 and AC-1–3 pin the reviewed source. No software import performed.

<a id="dr-5"></a>
## DR-5 — Element and datatype closure

**Solution Architect · ACCEPT**

Admit the verified Element dependency closure, including the sealed datatype family and identified 37 datatype files where required.

Preserve existing Harmonia core implementations, including the three differing files.

Do not reduce the dependency closure by changing established public semantics.

**Application.** AC-3 requires closure proof. Preserve Content, InformationRepresentation and AuthorisationProfileItem in place.

<a id="dr-6"></a>
## DR-6 — Generic test foundation

**Solution Architect · ACCEPT**

Include the abstract CompositeBusinessElement support class and applicable test foundations.

Exclude concrete healthcare composites and wholesale HCIM integration.

**Application.** The I1 import list and exclusions now distinguish the abstract fixture support from clinical composites.

<a id="dr-7"></a>
## DR-7 — Java extension boundary

**Solution Architect · ACCEPT**

Use direct Java subclassing in extension packages outside model.core and cim.archimate.

Preserve existing final Element methods, native ArchiMate type inventory and dependency direction.

**Application.** The Calliope boundary and I1–3 preserve the native package and dependency checks.

<a id="dr-8"></a>
## DR-8 — Concept and naming

**Solution Architect · ACCEPT WITH QUALIFICATION**

Use Topic as Concept.

A Concept exists independently of any fulfilling instance.

SoftwareComponent represents a particular instance fulfilling that Concept.

Derive getConcept() from the instance reference rather than maintaining duplicate mutable state.

**Application.** Calliope and AC-4 require one authoritative source of the instance Concept.

<a id="dr-9"></a>
## DR-9 — Instance identity

**Solution Architect · ACCEPT WITH QUALIFICATION**

The Concept endures; the Instance is ephemeral.

Reuse SoftwareComponentInstanceReference, including solution namespace, complete Concept version information and instance UUID.

- Generate a globally unique UUID upon component instantiation.
- Retain that immutable UUID throughout the component's lifetime.
- The instance identity terminates with the SoftwareComponent.
- Restart, replacement and replication through new instantiation generate new UUIDs.
- Instance identities must never be reused or resurrected.
- Historical records may retain terminated instance identities.
- Do not persist instance UUIDs for restart continuity.

Reconcile existing Kybernetes incarnation semantics during downstream integration.

**Application.** Calliope and AC-4 distinguish historical references from live identity. See DR-22 for tracking.

<a id="dr-10"></a>
## DR-10 — Parent and children

**Solution Architect · ACCEPT WITH QUALIFICATION**

Establish strongly typed containment navigation:

- Zero or one parent.
- Zero or more direct children.
- Consistent inverse associations.
- No duplicate instance identities, shared children or containment cycles.
- No semantic significance assigned to child ordering.

**Application.** Calliope and AC-5 remove semantic ordering from the original proposal.

<a id="dr-11"></a>
## DR-11 — Containment lifecycle

**Solution Architect · ACCEPT WITH QUALIFICATION**

Establish containment during initialisation.

Parent association remains fixed for the component's lifetime.

Children may be added or removed through instantiation and termination.

Maintain consistency in both navigation directions.

Live reparenting is prohibited.

**Application.** Calliope and AC-5 exclude live moves and require consistent addition and removal.

<a id="dr-12"></a>
## DR-12 — OperationalState semantics

**Solution Architect · ACCEPT WITH QUALIFICATION**

Introduce the following component-local representation within Calliope:

```
public class OperationalState {
    private OperationalStatusEnum status;
    private String operationalStatusReason;
    private String operationalStatusDescription;
}
```

OperationalStatusEnum contains:

- UNKNOWN
- INITIALISING
- OPERATIONAL
- DEGRADED
- FAILED
- STOPPING
- STOPPED

OperationalState represents actual component condition, not requested state, externally assessed availability or execution permission.

**Application.** Calliope and AC-6 record the exact representation. Existing external service status remains independent.

<a id="dr-13"></a>
## DR-13 — State progression

**Solution Architect · ACCEPT WITH QUALIFICATION**

- Initial state is UNKNOWN.
- The component owns and maintains its actual operational state.
- Kybernetes independently observes and assesses that state.
- Expired observations do not modify component-local state.
- Newly instantiated components establish their own state.
- Operational state does not confer execution permission.
- Do not impose a universal state-transition machine at this foundational level.

**Application.** Calliope and Controlled Service Recovery separate ownership from observation. AC-6 checks the boundary.

<a id="dr-14"></a>
## DR-14 — Mechane dependency direction

**Solution Architect · ACCEPT WITH QUALIFICATION**

Establish Mechane as a top-level Maven module, initially containing Mechane-Foundation.

Mechane-Foundation depends only upon Calliope among Harmonia modules.

Integration contracts may be defined without dependencies upon concrete Themis, Kleio or Kybernetes implementations.

Verify direct and transitive dependency direction.

**Application.** The module constraint is recorded in Calliope and AC-10. No POM changes or service implementation dependencies.

<a id="dr-15"></a>
## DR-15 — Hosting association

**Solution Architect · ACCEPT WITH QUALIFICATION**

Every realised MechaneSoftwareComponent has exactly one hosting ProcessingPlant for its lifetime.

A ProcessingPlant is its own hosting ProcessingPlant.

Hosting is distinct from immediate parent containment.

Defer concrete typed binding until ProcessingPlant is introduced. Do not introduce a placeholder ProcessingPlant class.

**Application.** Calliope and AC-7 capture the lifetime host constraint and authorised binding deferral.

<a id="dr-16"></a>
## DR-16 — Application behaviour navigation

**Solution Architect · ACCEPT WITH QUALIFICATION**

Provide independent strongly typed associations to zero or more:

- ApplicationFunctions.
- ApplicationServices.
- ApplicationInterfaces.

These are architectural associations, not SoftwareComponent containment relationships.

Preserve their distinct semantics without duplicate architectural definitions or independently maintained relationship copies.

**Application.** Calliope and AC-7 separate references from direct children and require one source per association.

<a id="dr-17"></a>
## DR-17 — Topic direction and selection

**Solution Architect · ACCEPT WITH QUALIFICATION**

Maintain independent publication and subscription declarations:

- Published Topics: zero or more Topic values.
- Subscription selections: zero or more TopicMask values.

Prohibit exact duplicate declarations. Permit overlapping subscription masks.

Preserve existing governed Topic and TopicMask matching and version semantics.

Distributed registration, routing, authorisation and delivery remain downstream.

**Application.** Calliope and AC-8 use TopicMask for subscriptions and preserve matching rules.

<a id="dr-18"></a>
## DR-18 — Metrics ownership

**Solution Architect · ACCEPT WITH QUALIFICATION**

Each MechaneSoftwareComponent owns exactly one MetricsSet for its lifetime.

Metrics have governed, typed identities, preferably using Topic where semantically appropriate.

Preserve originating component instance attribution and support component-specific metrics.

Aggregation, publication, historical persistence and interpretation remain downstream.

**Application.** Calliope and AC-9 preserve component-specific attribution. Existing monitoring scope remains unchanged.

<a id="dr-19"></a>
## DR-19 — Configuration binding

**Solution Architect · ACCEPT WITH QUALIFICATION**

Configuration ownership and structure are:

- ProcessingPlant: owns the configuration file.
- Workshop: owns a configuration segment within the ProcessingPlant configuration file.
- MechaneErgon and MechaneWorker: own configuration segments within their containing Workshop segment.

Every MechaneSoftwareComponent owns its own strongly typed configuration object derived from the corresponding configuration content.

Configuration file structure reflects component containment.

Subordinate components do not require separate configuration files.

Detailed loading, segment resolution and ConfigManager implementation remain downstream.

**Application.** Calliope and AC-12 place file ownership at plant level, with typed objects and audit defaults per actor.

<a id="dr-20"></a>
## DR-20 — Plant ThemisAgent and component PEPs

**Solution Architect · ACCEPT WITH QUALIFICATION**

IMPORTANT: This disposition explicitly supersedes the earlier decision concerning one or more Themis agents per MechaneSoftwareComponent.

The approved allocation is:

- Exactly one ThemisAgent per ProcessingPlant.
- One or more Policy Enforcement Points (PEPs) per MechaneSoftwareComponent, including the ProcessingPlant itself.
- Each PEP is associated with its owning component's instance identity and applicable authorisation context.
- PEPs utilise the hosting ProcessingPlant's ThemisAgent.
- Authorisation and enforcement remain governed by Themis.
- Preserve component-level attribution despite sharing the agent.

Detailed provisioning, binding and enforcement implementation remain downstream.

**Application.** Themis and Calliope replace the original Task §6 allocation. AC-13 covers the plant itself and its hosted actors. Historical wording remains evidence only.

<a id="dr-21"></a>
## DR-21 — Shared KleioAgent and component defaults

**Solution Architect · ACCEPT WITH QUALIFICATION**

Exactly one KleioAgent per ProcessingPlant.

Every MechaneSoftwareComponent can submit audit captures through its hosting ProcessingPlant's KleioAgent.

Component-specific default priority and granularity reside within the component's configuration object.

Preserve the true originating component instance identity with each capture.

Apply applicable component defaults, explicit per-capture parameters and mandatory Themis-governed capture requirements.

Sharing the agent must not compromise attribution or mandatory audit capture.

No Kleio refactoring is authorised by BL-0016.

**Application.** Kleio and AC-12/14 qualify general agent initialisation for shared use. Plant defaults cannot replace child defaults. Mandatory capture remains binding.

<a id="dr-22"></a>
## DR-22 — Individual tracking

**Solution Architect · ACCEPT WITH QUALIFICATION**

Kybernetes individually tracks every MechaneSoftwareComponent.

Preserve:

- Concept and lifetime instance identity.
- Parent containment and ProcessingPlant hosting associations.
- Individual operational state and metrics attribution.
- Distinction between terminated and newly instantiated components.

Tracking does not confer execution authority.

Avoid circular bootstrap dependencies.

Defer reconciliation of existing Kybernetes incarnation contracts until downstream integration.

**Application.** Controlled Service Recovery and AC-15 retain Kybernetes authority and downstream incarnation reconciliation.

<a id="dr-23"></a>
## DR-23 — Downstream scope

**Solution Architect · ACCEPT**

Preserve downstream engineering decisions, incorporating the amended configuration and agent ownership decisions above.

Defer implementation of ProcessingPlant, Workshop, MechaneErgon and MechaneWorker.

Capability replication occurs at ProcessingPlant level, distinct from local execution concurrency.

ProcessingPlant, MechaneErgon and MechaneWorker may support publication and subscription.

No automatic reuse of exploratory Mechane implementation work is authorised.

**Application.** The reconciled proposal and backlog incorporate DR-19–21 throughout. All four concrete specialisations remain excluded.

<a id="dr-24"></a>
## DR-24 — Software sequencing and verification

**Solution Architect · ACCEPT WITH QUALIFICATION**

Retain the three independently verifiable BL-0016 implementation increments.

Permit feature-branch development and verification subject to applicable software-development assignment authority.

Preserve pending Kleio acceptance and integrated Paradeigma obligations.

Defer formal software release allocation until predecessor, integration and release sequencing are explicitly resolved.

**Application.** Revision 000.002 preserves three increments with 15 criteria. No implementation assignment or software release follows from this application.

<a id="dr-25"></a>
## DR-25 — Task issuance evidence

**Solution Architect · ACCEPT WITH QUALIFICATION**

Accept the bounded provenance exception for this specific Task.

Retain the original instruction verbatim.

Preserve issuance timestamp and filename prefix as UNRESOLVED.

Retain attributable Solution Architect authority and actual Report timestamp.

Do not fabricate or retrospectively infer an issuance timestamp.

This exception establishes no precedent for subsequent Tasks.

**Application.** The unchanged preparation Task and Report match their reviewed hashes. Report event 2026-12-23T05:52:12.240500Z agrees with its UTC prefix. The exception applies only to preparation.

**Final confirmation §§2–3 · ACCEPT WITH QUALIFICATION.** Mark Hunter separately
accepted the application Task's unavailable issuance event and filename prefix
as UNRESOLVED for that Task alone. DR-25 continues to cover only the preparation
Task. Both Tasks and both prior Reports retain their original bytes.

The [evidence checker FAIL](../../evidence/1.1.48/001/after/candidate/evidence-check.json)
stands. The original preparation Task and Report use bold labels without the
colon required by the parser. The independent Report timestamp and filename
check above stands. The Solution Architect accepted the formatting exception
for those two records only, without modification or precedent.

<a id="dr-26"></a>
## DR-26 — Bounded Minutiae

**Solution Architect · ACCEPT**


```text
Minutiae-Accepted: Yes

Comment: Administrative minutiae accepted within the defined review boundary. Substantive decisions and the bounded provenance exception are governed by DR-1 through DR-25.
```

**Application.** Acceptance remains limited to the disclosed administrative
group. The Solution Architect's separate final confirmation resolves the
outstanding evidence treatments recorded under DR-25. No further release
allocation follows from HCRL completion. The resulting worktree is unstaged.
