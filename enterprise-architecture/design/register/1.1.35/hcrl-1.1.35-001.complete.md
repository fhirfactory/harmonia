<!-- Copyright (c) 2026 Mark Hunter. SPDX-License-Identifier: GPL-3.0-or-later -->

| Decision Review | Subject | Solution Architect Disposition | Comment |
| --- | --- | --- | --- |
| [DR-1](#dr-1) | Bounded succession of three established RAD rules | ACCEPTED | Maintained authority and bounded succession confirmed. |
| [DR-2](#dr-2) | Standing of 27 legacy RAD documents and retained dependencies | ACCEPTED | Matrix and all recorded qualifications retained. Outstanding authority questions remain unresolved. |
| [DR-3](#dr-3) | Bounded Minutiae | ACCEPTED | Source preservation, citations and verification evidence confirmed. |

# HCRL 1.1.35 / 001 — Reconciliation of unresolved historical RAD material

**COMPLETE — Solution Architect acceptance recorded.**

[Architecture 1.1.34][baseline] is the immediate accepted predecessor.
The reviewed working-tree candidate originated at HEAD `2c9c4c1953566cf8bc166c9da1ac1f27493c9e74` on
`feature/BL-0010-Themis-Policy-Repository-Framework`. The [operative Task][task], [pending review][pending]
and [candidate Report][report] preserve its reviewed scope and evidence.

**Solution Architect disposition**, 2026-12-07T01:15:44.905Z. Source: system-stamped
user instruction entering Codex session 01a24d7e-6b17-7b02-ba67-f4b71121f499, rollout line 2812.

> Accept DR-1, DR-2 and DR-3 for Architecture `1.1.35/001`, with the dispositions and qualifications recorded in the pending HCRL.
>
> Complete the HCRL and advance the accepted working-tree Architecture baseline to `1.1.35`, with `1.1.34` as predecessor.
>
> Adopt the three bounded Architecture Authoring Praxis provisions as maintained authority.
>
> Preserve the 27-document disposition matrix and all recorded qualifications. The outstanding Strategy, Business, Information and Domain05 authority questions remain unresolved and require subsequent disposition.
>
> Do not classify all 27 documents as historical-only or authorise deletion or relocation of `docs/markdown/`.
>
> Preserve original source material and historical provenance.
>
> Do not stage, commit, push, switch branches, reset or interfere with Junie's concurrent Themis implementation.
>
> Report the completed HCRL, validation results and resulting Git status.

**Application and verification.** The [release authority][release] records
1.1.35 with predecessor 1.1.34 after one expected-current patch increment.
The regenerated pre-allocation Exchange matched the reviewed candidate digest.
The offline 1.1.35 projection passed schema, containment and reference checks
and differs from the reviewed projection only in its release annotation.
Canonical validation, applicable links, Task/Report evidence and
`git diff --check` passed. The closure preserves all 27 original source
bodies, the matrix, the provenance records and the recorded qualifications.
The working-tree acceptance changes authority and citations. Existing
publications are preserved under the [release policy][policy]. Actual Archi
import was outside the offline verification. HEAD, branch and index retain
their prior state. Concurrent Themis files are outside the acceptance write set.

<a id="dr-1"></a>
## DR-1 — Bounded authority succession

**Accepted disposition.** [Architecture Authoring Praxis][praxis] is the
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

The six exact source excerpts remain in their original files. The wrappers
identify the accepted bounded succession. This change applies AX-04 to representation
independence, AX-06/08 to originating authority and provenance, AX-07 to
projection policy, AX-17 to qualified succession, and AX-18 to the clinical
work boundary. It changes the authority location and navigation for those
scopes. It introduces no canonical identities, relationship endpoints,
responsibility allocations or implementation obligations.

<a id="dr-2"></a>
## DR-2 — Source standing and retained dependencies

**Accepted disposition.** The [27-document disposition matrix][matrix] and
[original application record][arb] preserve exact succession where established
and candidate, deferred, superseded and historical provisions with their
original qualifications. The remaining authority and
succession questions concern Strategy and Business modelling methods, general
Information modelling and Domain03-to-04 traceability, and the bounded
Domain05 specialisation, handoff and interaction constraints. Keep the
remaining G2 and Domain05 candidate matters qualified. No Q-10 or B2.1
disposition is reopened. Refer to the [source crosswalk][crosswalk] for
recorded identities and to the [maintained citations][refs] for remaining
references. The remaining matters require explicit later treatment before a
decision to retire the directory. The original RAD paths and source material remain in place. Directory
retirement requires separate authority and disposition of those dependencies.

<a id="dr-3"></a>
## DR-3 — Bounded Minutiae

**Accepted disposition.** The Solution Architect accepts the bounded source
preservation, reference corrections, canonical structure and prior-state
preservation evidenced in the [candidate Report][report]. This registers
Architecture acceptance in the working tree. The software acceptance and
Git repository state remain governed separately.

Minutiae-Accepted: Yes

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

[pending]: ../../review/1.1.35/hcrl-1.1.35-001.pending.md
[release]: ../../../../architecture-release.json
[policy]: ../../../governance/architecture-release-policy.md
