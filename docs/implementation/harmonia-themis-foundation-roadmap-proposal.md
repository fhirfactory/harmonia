<!-- Copyright (c) 2026 Mark Hunter. SPDX-License-Identifier: GPL-3.0-or-later -->

# Themis Foundation Roadmap Proposal

**Standing** · The Solution Architect accepted the roadmap amendment on 2026-12-05T23:43:48.952Z; it is applied in the [software delivery roadmap](harmonia-software-delivery-roadmap.md) and recorded in [HCRL software-0.0.0/001 DR-4](../../enterprise-architecture/design/review/software-0.0.0/hcrl-software-0.0.0-001.pending.md#dr-4).<br>
**Administrative correction** · The body below is preserved unchanged as the proposal reviewed before Architecture 1.1.29 was accepted. Read its current-state statements as follows. Architecture **1.1.29** is now the accepted baseline, recorded by the [root release authority](../../architecture-release.json) and the [completed HCRL 1.1.29/001](../../enterprise-architecture/design/register/1.1.29/hcrl-1.1.29-001.complete.md). The next Solution Architect review target is [BL-0010 revision 000.003](../backlog/BacklogItem-0010-Themis-Policy-Repository-Framework.v000.003.md) and [BL-0011 revision 000.003](../backlog/BacklogItem-0011-Themis-Policy-Vocabulary.v000.003.md), not revision 000.002. This correction changes neither the delivery sequence nor the substantive proposal. [HCRL software-0.0.0/001 DR-6](../../enterprise-architecture/design/review/software-0.0.0/hcrl-software-0.0.0-001.pending.md#dr-6)<br>
**Planning identity** · `software-0.0.0` — Themis Foundation  
**Integrated target** · `Harmonia-Software-R0.5.0`

## Proposed roadmap amendment

Insert the Themis Foundation row immediately before Logging. Use the two revision
000.002 backlog candidates as the next Solution Architect review target and link
the existing Logging scope paragraph to BL-0012 revision 000.001. The amendment
adds no other row or sequencing change. [Current roadmap][roadmap] · [BL-0010 candidate][bl0010] · [BL-0011 candidate][bl0011] · [BL-0012][bl0012]

| Increment or target | Capability | Delivery stage |
| --- | --- | --- |
| `software-0.0.0` | Themis Foundation | Implementation increment |
| `software-0.0.1` | Logging | Implementation increment |

### Proposed scope text

> BL-0010 and BL-0011 deliver governed service authorisation, a JVM-local
> Themis decision path, the authoritative Policy Repository with complete signed
> snapshot distribution, the initial governed vocabulary and dictionary, and
> essential bootstrap and recovery. Subsequent increments complete their own
> enforcement integrations, including Kybernetes processing control and Kleio
> authoritative recovery-occurrence capture.

Logging must validate application identities and the scope of governed operations
even on secured channels. Kybernetes and Kleio also need Themis at their governed
control and capture boundaries. Themis can establish bootstrap and recovery first
using protected deployment trust, governed source-local diagnostics and a durable
recovery journal. PostgreSQL is required to establish operational policy. Live
processing control and authoritative audit remain the responsibilities of their
existing increments. [Framework §9][framework] · [Logging §§3.2 and 5][logging] · [Kybernetes §§3.1 and 8][kybernetes] · [Kleio §§4–5.1][kleio]

`software-0.0.0` is a proposed planning label. Before assignment, establish the
exact software source, version classification and treatment of the first formal
software baseline or accepted predecessor under the Software Development Praxis.
The roadmap's example `software/v0.0.0` tag was absent locally. The accepted
`software-0.1.0` development increments retain their recorded scope and
`0.1.0-SNAPSHOT` build identity.
[Software Development Praxis §2][identities] · [1.1.26 DR-5][baseline] · [Current roadmap][roadmap]

## Architecture authority and correspondence

Architecture **1.1.26** is the accepted baseline. HCRL **1.1.29/001** records five
accepted design inputs plus the attributable Role specialisation and Bootstrap
Role decisions. Its integrated Continuum candidate remains pending and unallocated,
conditional on the separate 1.1.27/002 and 1.1.28/001 transitions and revalidation
against the eventual predecessor. The review candidate uses the exact, amended
Framework Draft.000.010 and Policy Draft.000.009 cited by the HCRL. [Release authority][release] · [HCRL 1.1.29/001][hcrl] · [DR-6][open] · [Framework][framework] · [Policy][policy]

| Contract | Correspondence to resolve or preserve |
| --- | --- |
| Effective authority and enforcement | The approved Passport Availability Principle in the baseline describes a preconstructed effective capability. The accepted design uses a verified Identity and one selected Role as a reference to the complete local Policy Repository. Confirm replacement of Criterion/PEP-Criteria execution and retention of PEP-Context's operational meaning, current Passport authority, provider enforcement and G01/G03 responsibilities. The former universal Client Policy Filter claim occurs in proposal/backlog material. Preserve contextual/provider obligations and confirm the R3 allocation for contextual Client Policy Filtering. [Passport Principle][passport] · [Distributed Enforcement][pep] · [HCRL DR-1][model] |
| Authority and persistence | AX-04/05/06 place policy meaning and authority with Themis and separate durable revisions from reconstructed replicas. The accepted design gives Themis direct ownership of its own store on the shared PostgreSQL HA pair. Resolve the earlier PRP through Mneme/Mnemosyne C&G allocation and preserve managed-IU persistence authority and coherent configuration governance. [Axioms][axioms] · [Themis in 1.1.26][themis] · [Coherent Authority constraint][coherence] · [HCRL DR-2 and DR-3][distributed] |
| Failure and recovery | AX-07 governs intrinsic enforcement and mandatory Kleio capture. The accepted design's restricted durable journal treatment requires the recorded baseline disposition. AX-10/14/15 preserve distributed loss, distinct policy and operational outcomes and unresolved commit state. AX-17 governs outstanding authority. [Axioms][axioms] · [Audit Unavailability constraint][audit] · [HCRL DR-2 and DR-4][distributed] |
| Vocabulary and IU facts | AX-02/04 preserve Harmonia control of vocabulary informed by external standards. Accepted BL-0005 software carries immutable `SecurityMetadata` with concrete Topics and retains the Krites boundary. The exact IU revision and security metadata still need a trusted source at each live enforcement boundary. The accepted development record leaves incorporation, Krites implementation and Mneme/Mnemosyne integration outstanding. [Framework §§3A and 11][framework] · [BL-0005 qualifications][iu] |

## Foundation dependencies and acceptance evidence

The minimum operational Themis slice starts with separately provided OIDC/OAuth
authentication, Central-issued Passport authority for one eligible selected Role,
and verification at a JVM-local Satellite and its host enforcement point. Use
Keycloak and PostgreSQL as the default development, test and POC deployment through
the provider-independent contract. Production provider selection and an optional
future `Themis.Identity` facade are outside this increment. It includes live Themis
Central, a JVM Satellite, native secured JGroups and the shared PostgreSQL HA pair
for operational repository authority. Protected deployment trust, the immutable
bootstrap policy, source-local diagnostics and the durable journal allow essential
recovery before the dependent services can participate. [Framework §§6–9][framework]

| Boundary | Required in `software-0.0.0` | Integration evidence in existing increments |
| --- | --- | --- |
| Identity, requests and content | Verify trusted authentication through to Central issuance and renewal, one eligible selected Role, and Satellite adjudication using current Passport and policy authority. Exercise expiry, immediate known revocation with unchanged policy definitions, and fail-closed outcomes for untrusted or unavailable authority. Use governed infrastructure vocabulary and one bounded FHIR R4-informed case. Controlled facts can verify exact IU revision and label handling without live Pylai or managed-IU deployment. BL-0010 AC-1–AC-4, AC-7 and BL-0011 AC-1–AC-4. | Bind each real host to its trusted facts and enforce its own governed operations as it integrates. Live metadata production, governed access and Krites changes keep their separate authorities. [Framework §§2, 3A and 5–7][framework] |
| Shared persistence and distribution | Exercise live authority on the PostgreSQL HA pair, active/active Central, authorised JGroups operations, current signed full replication and atomic activation, including uncertainty and loss. BL-0010 AC-5–AC-7 and BL-0011 AC-3. | Other owners add their respective stores and direct access on the shared pair within their own scope. [HCRL DR-2 and DR-3][distributed] |
| Logging `software-0.0.1` | Demonstrate source-local essential diagnostics during bootstrap or loss, without dependence on the Logging delivery path. BL-0010 AC-8–AC-9. | The existing BL-0012 increment demonstrates application LogEvent delivery, acknowledgement and independent diagnostics at its defined boundary. [Logging §3.2][logging] · [BL-0012][bl0012] |
| Kybernetes `software-0.0.2` | Preserve local Themis withholding and readiness. Distinguish bad local replica, confirmed authoritative repository corruption and established loss of the pair. Demonstrate the agreed handoff and gating against controlled control inputs if the live provider is deferred. BL-0010 AC-6–AC-9. | Kybernetes owns distributed `HOLD_GLOBAL` and `SYSTEM_HALT`, automatic verified halt clearance, control freshness and renewed processing permission. Exercise these live with Themis before claiming integrated recovery. Pub/Sub maps remain `software-0.0.5`. [Kybernetes §§3.1 and 10][kybernetes] |
| Kleio `software-0.0.3` | Prove journal durability, scope, occurrence identity and recovery with both PostgreSQL and Kleio unavailable. Fail closed for normal activity that requires mandatory capture without confirmed durability. BL-0010 AC-8–AC-9 and BL-0011 AC-5. | Kleio owns validation, replay reconciliation, original identity/time/context/outcome preservation and immutable authoritative FHIR AuditEvent capture. Retain source occurrences for reconciliation if import is unconfirmed. Audit Viewer remains `software-0.0.4`. [Kleio §§5–5.1][kleio] |

Controlled evidence can test a contract at an unavailable supplier boundary. It
cannot establish live processing permission or authoritative audit capture. Any
normal production operation whose required permission or capture is unavailable
stays withheld. The review must settle which positive foundation scenarios are
demonstrable under that boundary. [Framework §§9.1–9.3][framework] · [Kybernetes §3.1][kybernetes] · [Audit Unavailability constraint][audit]

## Blocking questions for Solution Architect disposition

1. **Governing implementation authority.** What attributable disposition resolves
   the existing baseline's Passport/PEP and PRP allocation, scoped Client Policy
   Filter supersession and AX-07 recovery journal treatment for this assignment?
   These affect the evaluator, direct repository and recovery paths. DR-6 has
   already settled Role composition and the restricted Bootstrap Role. [HCRL DR-1, DR-2, DR-6 and DR-7][hcrl]
2. **Trust at the first request boundaries.** Which required operation facts and
   providers apply to the chosen infrastructure, IU-less and pre-persistence cases?
   Confirm the relevant field requirements, trusted time/location where applicable,
   the protected exact-IU-revision metadata binding for any live IU case, and the
   governed `ACCESS`/`CHANGE`/`FORWARD` correspondence to requested-function Topics.
   If an in-scope source contains governed mask-valued requirements without equivalent
   concrete Topics, who authorises their migration or exclusion? This compatibility
   question blocks only affected inputs. The present Calliope value uses concrete
   Topics. General IU rollout and Krites service implementation need no early
   allocation for a controlled read example. [Framework §§3A and 11][framework] · [HCRL DR-6][open] · [BL-0005 qualifications][iu]
3. **First operational use before integrated control and audit.** Confirm the minimum
   dependencies and valid verification boundary for the selected positive foundation
   operations, including the authoritative readiness/permission evidence consumed
   by Themis and which operations entail mandatory Kleio capture. If a chosen normal
   operation needs either unavailable live authority, retain the gate and defer the
   live scenario or seek an explicit disposition for the affected delivery scope.
   Agree the minimal recovery handoff without settling all later partition, rejoin
   and clearance questions in Kybernetes §10. [Framework §§9.1–9.3][framework] · [Kybernetes §§3.1 and 10][kybernetes] · [Kleio §§5–5.1][kleio]

The roadmap placement, exact assignment and first-baseline identity are separate
delivery decisions. For the candidates, the scope choices submitted for review are
the representative JVM and infrastructure path, one FHIR R4-informed scenario,
controlled downstream evidence and deferred real consumer bindings. [Software Development Praxis §§2–4][identities]

## Validation evidence

The validation record below describes the initial planning review. The pending
HCRL records verification of the Passport lifecycle amendment. The backlog
acceptance tables specify evidence for a separately authorised implementation
assignment. [HCRL review and validation][hcrl]

| Check | Observed result |
| --- | --- |
| Authority source correspondence | **PASS.** All five HCRL-linked DRPs byte-match their offline-design counterparts, including the exact post-Bootstrap Role Framework Draft.000.010 and Policy Draft.000.009. Git resolves the HCRL's accepted origin `dc30cfbc` to its recorded Continuum tree. The root release authority identifies 1.1.26. |
| Candidate structure and local links | **PASS.** Both candidates match the backlog headings, revision metadata and criterion-table structure. The checks verified 14 sequential criteria, 58 local link references and 29 fragments. The check preserves Markdown metadata line breaks. |
| Candidate scope and ordering | **PASS.** A simulated insertion put Themis Foundation before Logging and preserved all 29 existing delivery rows in order. The working tree adds only the three planning files under `docs/`. A Git comparison against `HEAD` reports no tracked changes, including the prior backlog revisions and the accepted roadmap. |
| Backlog and delivery correspondence | The exact prior BL-0010/0011 revisions are retained. Their on-disk titles are Themis Policy Repository Framework and Themis Policy Vocabulary. The repository roadmap's Logging reference points to an obsolete BL-0010 path. The proposal corrects it to BL-0012. The earlier convergence plan also contains that obsolete reference in its prospective review note. [Current roadmap][roadmap] · [Convergence plan][convergence] · [BL-0012][bl0012] |
| Implementation evidence at entry | This checkout tracks POMs only under `themis/`. Calliope source contains immutable concrete security-requirement Topics and exact-revision IU references. The BL-0005 acceptance qualifications record outstanding live integration and Krites. [SecurityMetadata][metadata-source] · [InformationUnitReference][reference-source] · [BL-0005 qualifications][iu] |
| Repository ArchUnit invocation | `timeout 120s mvn -B -o test -pl paradeigma/paradeigma-test -am '-Dtest=*ArchitectureTest' -Dsurefire.failIfNoSpecifiedTests=false` exited 0 in 1.8 seconds on Maven 3.9.12 and JDK 25.0.5.1. Maven reported `No sources to compile` and `No tests to run`. The reactor succeeded and ArchUnit verification is **UNRESOLVED** because this checkout has no test sources in that module. Use a source state containing the suite or obtain a disposition before treating this check as satisfied. |

[roadmap]: harmonia-software-delivery-roadmap.md#roadmap
[convergence]: harmonia-convergence-runtime-integration-plan.md
[bl0010]: ../backlog/BacklogItem-0010-Themis-Policy-Repository-Framework.v000.002.md
[bl0011]: ../backlog/BacklogItem-0011-Themis-Policy-Vocabulary.v000.002.md
[bl0012]: ../backlog/BacklogItem-0012-Harmonia-Logging-Initial-Implementation.v000.001.md
[release]: ../../architecture-release.json
[baseline]: ../../enterprise-architecture/design/register/1.1.26/hcrl-1.1.26-001.complete.md#dr-5
[identities]: ../../enterprise-architecture/governance/software-development-praxis.md#2-baselines-and-release-identities
[hcrl]: ../../enterprise-architecture/design/review/1.1.29/hcrl-1.1.29-001.pending.md
[model]: ../../enterprise-architecture/design/review/1.1.29/hcrl-1.1.29-001.pending.md#dr-1
[distributed]: ../../enterprise-architecture/design/review/1.1.29/hcrl-1.1.29-001.pending.md#dr-2
[open]: ../../enterprise-architecture/design/review/1.1.29/hcrl-1.1.29-001.pending.md#dr-6
[framework]: ../../enterprise-architecture/design/evidence/1.1.29/001/after/passport-lifecycle/amended-drps/DRP-Authentication-Authorisation-Framework.Draft.000.010.md
[policy]: ../../enterprise-architecture/design/evidence/1.1.29/001/after/passport-lifecycle/amended-drps/DRP-Themis-Policy-Encapsulation-and-Adjudication.Draft.000.009.md
[kybernetes]: ../../enterprise-architecture/design/evidence/1.1.29/001/before/accepted-inputs/DRP-Kybernetes-Reference-Architecture.Draft.000.007.md
[logging]: ../../enterprise-architecture/design/evidence/1.1.29/001/before/accepted-inputs/DRP-Harmonia-Logging-Architecture.Draft.000.005.md#32-essential-infrastructure-diagnostics
[kleio]: ../../enterprise-architecture/design/evidence/1.1.29/001/before/accepted-inputs/DRP-Kleio-Audit-Agent-and-Satellite.Draft.000.003.md#51-themis-bootstrap-and-recovery-occurrences
[axioms]: ../../enterprise-architecture/governance/architectural-axioms.md
[passport]: ../../enterprise-architecture/continuum/motivation/principle/architectural-axiom/284b53f4a3c54acdba9e707124e997b8.md#architectural-content
[pep]: ../../enterprise-architecture/continuum/motivation/principle/architectural-axiom/172720628fa540928e34b52562c7067f.md#architectural-content
[themis]: ../../enterprise-architecture/continuum/application/application-component/899d34ec491948b68aad09e507dea6d1.md#accepted-information-unit-framework-incorporation--1122
[coherence]: ../../enterprise-architecture/continuum/motivation/constraint/7cdbc752ca2e4ebf9ee5acff84fd7400.md#architectural-content
[audit]: ../../enterprise-architecture/continuum/motivation/constraint/6c5d5f1d872642f2b7770248d4e1e1f4.md#architectural-content
[iu]: ../../enterprise-architecture/design/register/software-0.1.0/hcrl-software-0.1.0-011.complete.md#qualifications
[metadata-source]: ../../calliope/src/main/java/net/fhirfactory/harmonia/model/core/information/entity/datatypes/SecurityMetadata.java
[reference-source]: ../../calliope/src/main/java/net/fhirfactory/harmonia/model/core/operations/entity/datatypes/InformationUnitReference.java
