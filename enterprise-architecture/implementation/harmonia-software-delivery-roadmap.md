<!-- Copyright (c) 2026 Mark Hunter. SPDX-License-Identifier: GPL-3.0-or-later -->

# Harmonia Software Delivery Roadmap

**Standing** · Solution Architect-agreed delivery baseline for ChatGPT, Codex and Junie.  
**Integrated target** · `Harmonia-Software-R0.5.0` — Full-Function Operational Alpha.  
**Current Architecture baseline** · [1.1.42][architecture].<br>
**Current decision** · [Restricted Kybernetes acceptance and schedule](../design/register/software-0.0.2/hcrl-software-0.0.2-001.complete.md#dr-10). Kleio requires a separate assignment.

## Delivery identities and scope

| Identity | Planning meaning |
| --- | --- |
| `software-X.Y.Z` | A planned software implementation increment or integration milestone. The authorised assignment and governed software acceptance establish the exact candidate, predecessor and accepted release identity. |
| Architecture baseline | Use the [root release authority][architecture] and applicable accepted contracts for each assignment. |
| `Harmonia-Software-R0.5.0` | The integrated target release, with acceptance based on the complete operational alpha. |

The order below defines intended delivery and integration dependencies.
Existing `software-0.1.0` work retains its accepted scope, source and
qualifications. HCRL 009 records the accepted development foundation and
HCRL 014 records the accepted BL-0008 development increment. Their Maven
`0.1.0-SNAPSHOT` build identity and the history of those assignments stay
independent of this sequence. The [convergence and runtime integration plan][convergence]
retains the earlier programme and its evidence. [Foundation HCRL][foundation] ·
[BL-0008 HCRL][digest] · [Software Development Praxis][praxis]

The Praxis governs release allocation and accepted predecessors. Some
patch-shaped planning labels in this roadmap describe added capabilities.
Resolve any resulting release-version classification question with the
Solution Architect before dependent work proceeds. Verify the accepted
predecessor from completed software acceptance evidence, including the
standing of `software/v0.0.0` if it is proposed as that predecessor.
This roadmap allocates delivery scope. Release and Maven version changes
remain governed by the applicable assignment and acceptance record.
[Release identities and predecessor rules][identities]

## Roadmap

| Increment or target | Capability | Delivery stage |
| --- | --- | --- |
| `software-0.0.0` | Themis Foundation | Implementation increment |
| `software-0.0.1` | Echo Logging | Implementation increment |
| `software-0.0.2` | Kybernetes Control Plane, excluding Pub/Sub map services | Restricted engineering only |
| `software-0.0.3` | Kleio Audit | Implementation increment |
| `software-0.0.4` | Mneme/Mnemosyne and integrated Paradeigma | Acceptance gate before 0.0.5 |
| `software-0.0.5` | Control Plane — Pub/Sub map services and subscription topology | Implementation increment |
| `software-0.0.6` | HCIM integration | Implementation increment |
| `software-0.0.7` | Audit Viewer | Implementation increment |
| `software-0.1.0` | Core Objects + Platform Services beyond integrated prerequisites | Implementation increment |
| `software-0.1.1` | Mnemosyne residual scope after 0.0.4 mapping | Implementation increment |
| `software-0.1.2` | Mneme residual scope after 0.0.4 mapping | Implementation increment |
| `software-0.1.3` | Mneme Viewer | Implementation increment |
| **`software-0.2.0`** | **Managed Information Units & Distributed Persistence** | Integration milestone |
| `software-0.2.1` | PetasosParcel | Implementation increment |
| `software-0.2.2` | Subscription Route Encapsulation | Implementation increment |
| `software-0.2.3` | Petasos | Implementation increment |
| `software-0.2.4` | Petasos Viewer | Implementation increment |
| `software-0.2.5` | Praxis | Implementation increment |
| `software-0.2.6` | Ponos.xxxx Praxis Enforcement | Implementation increment |
| `software-0.2.7` | Praxis Viewer | Implementation increment |
| **`software-0.3.0`** | **Managed Routing & Subscription** | Integration milestone |
| `software-0.3.1` | Ergon Checkpoints | Implementation increment |
| `software-0.3.2` | Ergon Modules (Ingress, ContextBuilder, etc.) | Implementation increment |
| `software-0.3.3` | Ergon.process() | Implementation increment |
| `software-0.3.4` | Ergon HA/Concurrency | Implementation increment |
| `software-0.3.5` | Ergon Viewer | Implementation increment |
| **`software-0.4.0`** | **Workflow Support** | Integration milestone |
| `software-0.4.1` | Pylai Gateways | Implementation increment |
| `software-0.4.2` | Pylai Integration | Implementation increment |
| `software-0.4.3` | Pylai Viewer | Implementation increment |
| `software-0.4.4` | End-to-End Viewer | Implementation increment |
| **`Harmonia-Software-R0.5.0`** | **Integrated Full-Function Operational Alpha** | Integrated release target |

BL-0010 and BL-0011 deliver governed service authorisation, a JVM-local
Themis decision path, the authoritative Policy Repository with complete signed
snapshot distribution, the initial governed vocabulary and dictionary, and
essential bootstrap and recovery. Subsequent increments complete their own
enforcement integrations, including Kybernetes processing control and Kleio
authoritative recovery-occurrence capture.

`software-0.0.1` delivers end-to-end Logging as specified for delivery in
[BL-0012 revision 000.006][bl0012]: structured application integration and
independent Local-Logger, Log-Satellite and clustered Log-Central over
the two protected JGroups domains, JDBC-batched Log-Persistence on the
Harmonia-core PostgreSQL HA pair, and the Logging Retrieval API with
basic Grafana viewing. Applicable Themis authorisation and PHI exclusion
apply throughout. Logging exposes qualified operational evidence for
Kybernetes. Integrated control verification moves from 0.0.2 to 0.0.4.
Production-scale deployment and tuning remain outside the operational-alpha
baseline.

## Foundational delivery and continuing obligations

Apply [BL-0014 revision 000.001](../backlog/BacklogItem-0014-Kybernetes-Corrections-and-Integrated-Assurance.v000.001.md) and the
[System schedule](../testing/plans/system-test-plan.md#integrated-paradeigma-gate).
Keep isolated synthetic use and all DR-9 restrictions. Correct defects before reliance.
In 0.0.3 close the K01 and K03 engineering gaps with Kleio, verify capture and journal
import separately from diagnostics and run the K12 submission checks with K13 attribution.

The current InformationUnit model supports meaningful transactions at 0.0.4.
Identify the core objects and platform services required for these transactions in
the 0.0.4 assignment. Map demonstrated durable persistence and progression to
Mnemosyne and active access and reconstruction to Mneme. Record remaining platform,
persistence and access work against 0.1.0, 0.1.1 and 0.1.2 respectively after explicit
coverage review. Preserve Mneme Viewer and broader 0.2.0 integration.

Seek Solution Architect allocation before depending on any missing platform service,
required Ergon or actual gateway path scheduled later. The gate requires those
witnesses where specified. Neither advancing whole workflow/gateway releases nor
substituting probes is approved. Preserve later route encapsulation, Petasos and
Praxis/Ponos responsibilities. Recheck permissions, targets and propagation at 0.0.5
without inferring automatic subscription derivation. Repeat InformationUnit, privacy
and recovery scenarios at 0.0.6. Audit Viewer moves intact to 0.0.7.

## Integration acceptance objectives

| Milestone | Observable integrated outcome |
| --- | --- |
| `software-0.0.4` | Demonstrate governed InformationUnit transactions and recovery in maintained Paradeigma with deployed Themis, Echo, Kybernetes and Kleio. Complete the System schedule or obtain explicit Solution Architect disposition for each gap before acceptance and progression to 0.0.5. |
| `software-0.2.0` | Demonstrate governed creation, progression and retrieval of representative InformationUnits through Mneme and authoritative Mnemosyne persistence. Exercise distributed failure and recovery, verify that active views preserve the durable result, and show the supported operational views and governance evidence. |
| `software-0.3.0` | Demonstrate that declared subscriptions, route encapsulation, PetasosParcel and Petasos deliver representative published work through the governed routing path. Exercise retry or routing failure and verify the established Praxis/Ponos responsibilities and operational views. |
| `software-0.4.0` | Demonstrate that managed work reaches Ergons through the integrated workflow path, traverses the defined modules and checkpoints, and has an observable execution outcome. Exercise interruption, checkpoint recovery and representative HA/concurrency behaviour. |
| `Harmonia-Software-R0.5.0` | Demonstrate representative end-to-end scenarios from Pylai ingress through governed information, routing and workflow to the expected outcome, using the supported gateways and views. Demonstrate Logging, operational control, Audit and essential-service interruption and recovery in the integrated alpha. |

For each milestone, retain objective, repeatable evidence tied to the exact
integrated candidate. State the scenario, environment, expected observable
outcome and actual result, including failures and unverified scope. Completed
constituent backlog items contribute evidence. Milestone acceptance also
requires evidence that their capabilities work together and the Solution
Architect's disposition under existing governance. Develop detailed
verification procedures as each milestone approaches.
[Software candidate and evidence rules][candidate]

## Delivery discipline

1. Bound each increment with an exact backlog revision, scope and verifiable
   acceptance criteria. Establish execution authority through the applicable
   assignment.
2. Keep later capabilities deferred. Introduce an enabling interface early
   only where the bounded assignment needs it and accepted authority covers
   it. Identify the functionality and evidence deferred.
3. Keep architectural decisions with the Solution Architect. Before
   dependent implementation, report conflicts or proposed deviations with
   their rationale, consequences and affected criteria.
4. Satisfy existing engineering, documentation, testing and governance
   expectations, including solution-wide verification of software acceptance
   candidates. Keep operational-alpha scope distinct from production-grade
   R1.0.0 requirements.
5. Obtain explicit authority before any commit, push or merge.

[Repository instructions][agents] · [Implementation Guide][guide] · [Software Development Praxis][praxis]

### Implementation autonomy

Backlog items specify component responsibilities and boundaries, required
external interfaces and observable behaviour, security, privacy, integrity
and operational invariants, dependencies, exclusions, architectural
constraints, and the evidence needed for acceptance. Prescribe implementation
details only where needed to enforce those requirements.

Within an authorised assignment, Junie chooses the internal class and package
structure, algorithms, data structures, concurrency mechanisms, design
patterns, tuning and implementation sequence, subject to the Implementation
Guide and applicable architectural constraints. Raise a proposed choice for
review before proceeding with it if it changes an architectural contract,
crosses a governed component boundary or introduces an architectural
dependency. [Autonomous implementation and escalation][autonomy]

Codex, the Solution Architect and architectural peers apply the same restraint
in review. Base requests for changes on architectural conformance, correctness,
test evidence, maintainability or the Harmonia Implementation Guide.
Within that scope, Codex participates on equal footing in review discussions
and exercises independent judgement. State concerns plainly, identify the
evidence and any uncertainty, and explain what could be affected. Recommend a
change when the evidence supports one. The Solution Architect retains final
architectural decision and acceptance authority. [Architectural decision authority][decision-authority]

[architecture]: ../../architecture-release.json
[bl0010]: ../backlog/BacklogItem-0010-Themis-Policy-Repository-Framework.v000.003.md
[bl0011]: ../backlog/BacklogItem-0011-Themis-Policy-Vocabulary.v000.003.md
[bl0012]: ../backlog/BacklogItem-0012-Harmonia-Logging-Initial-Implementation.v000.006.md
[convergence]: harmonia-convergence-runtime-integration-plan.md
[foundation]: ../design/register/software-0.1.0/hcrl-software-0.1.0-009.complete.md
[digest]: ../design/register/software-0.1.0/hcrl-software-0.1.0-014.complete.md
[praxis]: ../governance/software-development-praxis.md
[identities]: ../governance/software-development-praxis.md#2-baselines-and-release-identities
[candidate]: ../governance/software-development-praxis.md#6-solution-wide-candidate-submission-and-evidence
[autonomy]: ../governance/software-development-praxis.md#5-autonomous-implementation-and-escalation
[decision-authority]: ../governance/architecture-governance.md#architectural-decision-authority
[agents]: ../../AGENTS.md
[guide]: Harmonia-Implementation-Guide-Philosophy.md
