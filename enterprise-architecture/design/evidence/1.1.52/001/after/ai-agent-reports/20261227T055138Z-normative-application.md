Report-Produced-At: 2026-12-27T05:51:38.168047Z

<!-- Copyright (c) 2026 Mark Hunter. SPDX-License-Identifier: GPL-3.0-or-later -->

# Architecture 1.1.52/001 · Application and candidate verification

[Task](../../before/ai-agent-tasks/unresolved-normative-application.md) · [Reviewed HCRL](../../before/reviewed-hcrl-1.1.52-001.md.txt) · [Accepted amendments](../generalised-release-governance-amendments.v000.005.md) · [Pending result](../../../../../review/1.1.52/hcrl-1.1.52-001.pending.md)

**Ready for confirmation.** [Manifest](../candidate-1.1.52/candidate.sha256) SHA-256 `b672f88fa7bbd7031d056637a2dbf7956234649decd013c7c9c58c5e80ecfc11` covers eight normative files and the release authority. [Applied diff](../candidate-1.1.52/application.diff) includes the single allocation.

* **PASS · correspondence.** Verified 000.005 SHA-256 `9798a9943377fc48c2ce8d771fe28172fb0da45850c5d60cc30c08f4a7b47644`, registered predecessor, [source digests](../candidate-1.1.52/source.sha256) and unoccupied release destinations. Applied 35 hunks at their exact locations. Reproduced each accepted result digest and reversed the comparisons in memory to verify all source hashes. All four pre-0.1.0 provisions and the pre-1.0.0 coherence rule remain intact.
* **PASS · allocation and structure.** Ran `architecture_release.py bump --expect 1.1.51` once, then `architecture_release.py check` and [architecture_continuum.py validate](../candidate-1.1.52/validation.json). Verified 1.1.52 after 1.1.51, 6,565 elements with provenance, 9,427 relationships and navigation. No model or publication structure changes.
* **PASS · semantic review.** Governance and policy reserve Architecture allocation to its stream. Review Praxis, Provenance, Software Development Praxis, the template and agent instructions agree on full keys, independent scope, continuing preservation, suitability, verification and pending closure. AX-08, AX-14 and AX-18 preserve evidence, distinct outcomes and ownership. All ten added references resolve. One unchanged historical link in Architecture Change Provenance targets absent `docs/markdown/governance/architecture-change-provenance.md`. The active contract is present. No historical investigation or change.
* **UNRESOLVED · accepted limitation.** DR-4 now covers ten unavailable Task times and prefixes, including suspension, resumption and application. Preserve independent Report times and recovery duties under AX-15 and AX-17. No prospective waiver.

The exact result awaits Solution Architect confirmation. No publication, formal closure, software implementation or Git operations. BL-0018 remains separate. No tooling support for new targets inferred.
