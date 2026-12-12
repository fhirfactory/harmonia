<!-- Copyright (c) 2026 Mark Hunter. SPDX-License-Identifier: GPL-3.0-or-later -->

| Decision Review | Subject | Solution Architect Disposition | Comment |
| --- | --- | --- | --- |
| [DR-1](#dr-1) | Bounded succession of three established RAD rules | Pending | Review exact excerpts, their maintained locations and conditional source wrappers. |
| [DR-2](#dr-2) | Standing of 27 legacy RAD documents and retained dependencies | Pending | Confirm bounded dispositions and which residual authority questions require later treatment. |
| [DR-3](#dr-3) | Bounded Minutiae | Pending | Review source preservation, citations and verification evidence. |

# HCRL 1.1.35 / 001 — Reconciliation of unresolved historical RAD material

**Pending Architecture review.** The review locator `1.1.35/001` is provisional.
[Architecture 1.1.34][baseline], predecessor `1.1.33`, is the accepted
baseline at HEAD `2c9c4c1953566cf8bc166c9da1ac1f27493c9e74` on
`feature/BL-0010-Themis-Policy-Repository-Framework`. The [operative Task][task]
authorises reconciliation and bounded candidate preparation.

<a id="dr-1"></a>
## DR-1 — Bounded authority succession

**Proposed disposition.** Adopt [Architecture Authoring Praxis][praxis] as the
maintained source for the following exact scopes:

- [Information Assembly and Information View][assembly] and their [lifecycle
  and projection rules][lifecycle]. Retain constituent originating authority,
  responsibility and provenance. Keep governed semantic composition distinct
  from projection, and distinguish dynamic aggregation and point-in-time
  snapshots. Evaluate applicable privacy and access policy at projection.
- [Collection membership][membership]. Membership and containment use
  distinct semantics in the Information Relationship pattern. Preserve the
  exception where explicitly established Collection semantics supply
  containment, hierarchy, composition or ownership.
- [Business clinical-work integration][clinical] and [privilege][privilege].
  Keep clinical and operational privilege, originating authority, clinical
  work and operational coordination distinct, including operational versus
  clinical progression and the Work Order, To Do and synthetic Task meanings.

The six exact source excerpts remain in their original files, with wrappers
conditional on acceptance. The candidate applies AX-04 to representation
independence, AX-06/08 to originating authority and provenance, AX-07 to
projection policy, AX-17 to qualified succession, and AX-18 to the clinical
work boundary. It changes the authority location and navigation for those
scopes. It introduces no canonical identities, relationship endpoints,
responsibility allocations or implementation obligations.

<a id="dr-2"></a>
## DR-2 — Source standing and retained dependencies

**Proposed disposition.** Review the [27-document disposition matrix][matrix]
against the [original application record][arb]. Confirm exact succession where
established and preserve candidate, deferred, superseded and historical
provisions with their original qualification. The remaining authority and
succession questions concern Strategy and Business modelling methods, general
Information modelling and Domain03-to-04 traceability, and the bounded
Domain05 specialisation, handoff and interaction constraints. Keep the
remaining G2 and Domain05 candidate matters qualified. No Q-10 or B2.1
disposition is reopened. Refer to the [source crosswalk][crosswalk] for
recorded identities and to the [maintained citations][refs] for remaining
references. The remaining matters require explicit later treatment before a
decision to retire the directory. This candidate supplies no disposal authority.

<a id="dr-3"></a>
## DR-3 — Bounded Minutiae

**Proposed disposition.** Review exact original-source preservation, local
reference corrections, unchanged canonical structure and prior accepted state,
and the [candidate Report][report]. No software acceptance, release allocation
or Git repository transition is part of this candidate.

Minutiae-Accepted: Pending

[baseline]: ../../register/1.1.34/hcrl-1.1.34-001.complete.md
[task]: ../../evidence/1.1.35/001/before/ai-agent-tasks/20261207T010047Z-unresolved-legacy-rad-reconciliation-task.md
[report]: ../../evidence/1.1.35/001/after/ai-agent-reports/20261207T010716Z-unresolved-legacy-rad-reconciliation-report.md
[matrix]: ../../evidence/1.1.35/001/after/provision-dispositions.md
[crosswalk]: ../../evidence/1.1.35/001/after/source-crosswalk.json
[refs]: ../../evidence/1.1.35/001/after/maintained-source-references.tsv
[arb]: ../../evidence/1.1.5/002/after/arb-remaining-source-dispositions.json
[praxis]: ../../../governance/architecture-authoring-praxis.md
[assembly]: ../../../governance/architecture-authoring-praxis.md#assembly-view-semantics
[lifecycle]: ../../../governance/architecture-authoring-praxis.md#assembly-lifecycle
[membership]: ../../../governance/architecture-authoring-praxis.md#collection-membership
[clinical]: ../../../governance/architecture-authoring-praxis.md#clinical-work-integration
[privilege]: ../../../governance/architecture-authoring-praxis.md#clinical-operational-privilege
