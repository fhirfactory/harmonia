Report-Produced-At: 2026-12-07T01:07:16.226Z

Event source: completed Report emission in Codex session 01a24d7e-6b17-7b02-ba67-f4b71121f499, system-stamped tool output, rollout line 2769.

<!-- Copyright (c) 2026 Mark Hunter. SPDX-License-Identifier: GPL-3.0-or-later -->
<!-- governed completed report emission: harmonia-rad-135-001-db6d3 -->

# Legacy RAD reconciliation candidate Report

The [operative Task][task] is fulfilled by the [27-document disposition
matrix][matrix] and the working-tree candidate for [pending review
1.1.35/001][review]. The accepted baseline remains 1.1.34 with predecessor
1.1.33 at HEAD `2c9c4c1953566cf8bc166c9da1ac1f27493c9e74`. The branch is
`feature/BL-0010-Themis-Policy-Repository-Framework`.

## Result and changed-file inventory

The matrix records standing at provision level, including current successors,
conditional transfers, retained source dependencies and qualified design
deferrals. It is supported by the [source crosswalk][crosswalk], which pins
all 27 inputs and resolves prior canonical mappings and selectors through
the source ledger. The [maintained source reference inventory][refs] records
73 distinct rendered link tuples to these inputs. It includes evidence and
qualification citations alongside architecture dependencies. It excludes
embedded provenance payloads, code literals, frozen records and outbound
links from the RAD itself.

Eight tracked files contain candidate work:

- [Architecture Authoring Praxis][praxis] adds the bounded generic rules for
  Assembly/View, constituent authority and lifecycles, fail-closed projection,
  collection membership and the Business clinical-work/privilege distinction.
- The [Business metamodel][business], [Assemblies and Views][assemblies] and
  [Containment and Collections][collections] retain their original bodies.
  The six added wrappers identify the exact excerpts proposed for supersession,
  effective on Solution Architect acceptance.
- Four existing canonical objects receive citation-only corrections.
  [Information Unit][iu] points to the Assembly/View definitions and its own
  established generation rule. [Search Result Set][search] points to maintained
  membership, assembly/snapshot and IU Version/Active Generation rules.
  [AX-18][axiom] and [strategic Twin][twin] point to the Business clinical-work
  boundary. Ten link occurrences change. Existing canonical metadata, provenance
  bindings, identities and relationships retain their bytes.

The new review/evidence files are the pending HCRL, Task, this Report, the
matrix, crosswalk and maintained citation inventory. Files under the accepted
register, the four previous legacy-retirement decisions and the release
authority were outside the change set. The original RAD paths were preserved.

## Unresolved authority and qualification

The residual matters are itemised in [DR-2][review] and in the matrix.

- Determine the exact continuing authority of residual Strategy and Business
  modelling provisions, including lens/tier, Behaviour and actor rules and
  remaining Business metamodel clauses. Apply accepted Capability/Feature
  semantics to their established scope.
- Determine exact succession of the general Information guardrails, metamodel,
  remaining containment/Relationship patterns and Domain03-to-04 derivation,
  including the bounded mandatory Healthcare Service reference. The established
  G2-D04 successions and the bounded G2 Associations preserve their qualifications.
  Q-10, unassigned ownership and ReportedTask remain as recorded.
- Confirm which Domain05 source constraints still govern current architecture,
  including specialisation/reuse, Petasos handoff, Dokimasia terminal and Pylai
  interaction semantics. A4/B2.1, U decisions and exact gap references continue
  to locate the candidate standing, exclusions and deferred details. Later
  Journey, Information Unit, Topic and Themis decisions apply in their own scopes.
- Preserve pinned source bytes, historical selectors, frozen evidence and replay
  inputs through any later archival decision. Retained path and anchor references
  resolve today. Directory retirement remains dependent on these obligations and
  a separate archival/disposal decision.

The candidate does not propose an adjudication of deferred design. No conflict
in the exact adopted excerpts calls for a new architecture decision beyond the
bounded succession. The remaining uncertainties are routed to DR-2 for review.

## Verification

| Check | Outcome |
| --- | --- |
| 27 exact input paths and original body bytes | PASS. All 27 SHA-256 entry fingerprints matched after reversing six byte-preserving candidate wrappers. The six excerpt bodies are present in the maintained draft, with the privilege cross-reference retargeted. The other 24 inputs are byte-identical to HEAD. |
| Ledger and provision matrix | PASS. 27 unique matching rows. 154 prior exact supersession ranges accounted for and every recorded canonical UUID resolves. |
| Markdown/link checks | PASS. Repository Continuum link validation passed. The bounded check resolved 139 local link occurrences before Report emission and all 73 retained citation tuples. |
| Canonical validation and Exchange | PASS. 6,563 elements, 9,427 relationships, 462 qualified source predicates, 8,466 source bindings. Offline XSD, containment and reference checks passed. The 1.1.34 source projection and candidate have identical native structure and 1,304 Views after removing documentation. Exactly the four listed element descriptions changed. Actual Archi import was not performed. |
| Reproducible candidate locator | From this pending tree, run `python3 enterprise-architecture/tooling/architecture_continuum.py project --output /tmp/harmonia-135-candidate.xml` with tooling dependencies installed. Offline candidate SHA-256 is `ae71080fe946e6fd911188cbdbf29427941d6b9e25a152e5803f20bc688e6cbc`. The projection remains a candidate and carries the accepted root version. |
| Provenance tooling tests and whitespace | PASS. The 24 focused evidence-tooling unit tests and `git diff --check` passed. |
| Git and concurrent work | PASS for the bounded architectural scope. Branch and HEAD are unchanged and nothing is staged. The entry statuses of the 16 modified and seven untracked Themis files are preserved. Two independently changing integration-test files, `ThemisCentralSatelliteLiveIT.java` and `KeycloakAuthenticationLiveIT.java`, had new content during the task and were outside the write set. No software verification or acceptance change was performed. |

[task]: ../../before/ai-agent-tasks/20261207T010047Z-unresolved-legacy-rad-reconciliation-task.md
[review]: ../../../../../review/1.1.35/hcrl-1.1.35-001.pending.md#dr-2
[matrix]: ../provision-dispositions.md
[crosswalk]: ../source-crosswalk.json
[refs]: ../maintained-source-references.tsv
[praxis]: ../../../../../../governance/architecture-authoring-praxis.md
[business]: ../../../../../../../docs/markdown/03-business-architecture/metamodel/business-architecture-metamodel.md
[assemblies]: ../../../../../../../docs/markdown/04-information-architecture/assemblies-views/assemblies-and-views.md
[collections]: ../../../../../../../docs/markdown/04-information-architecture/patterns/containment-and-collections.md
[iu]: ../../../../../../continuum/business/business-object/10284034c8534b639284386b064f2c54.md
[search]: ../../../../../../continuum/business/business-object/b683ae87c72a4c16aba948a4b8cb0998.md
[axiom]: ../../../../../../continuum/motivation/principle/architectural-axiom/b8cafe3cf5904d2bb9a9767260fddf78.md
[twin]: ../../../../../../continuum/strategy/course-of-action/f601fe1f39a3447f8e9fb2cc4ffe9dee.md
