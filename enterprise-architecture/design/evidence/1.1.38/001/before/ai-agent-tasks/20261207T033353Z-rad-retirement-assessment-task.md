Task-Issued-At: 2026-12-07T03:33:53.262Z

Event source: system-stamped user instruction entering Codex session 01a24d7e-6b17-7b02-ba67-f4b71121f499, rollout line 3577.

<!-- Copyright (c) 2026 Mark Hunter. SPDX-License-Identifier: GPL-3.0-or-later -->

# Historical preservation and repository dependency assessment Task

Baseline: [accepted Architecture 1.1.37](../../../../../register/1.1.37/hcrl-1.1.37-001.complete.md)
at HEAD `d7e0a14f6901585bb2ef06a672dec329792ee8c9` on `feature/BL-0010-Themis-Policy-Repository-Framework`.
1.1.38/001 is a provisional review locator. This task prepares a proposal.
It establishes no release, archival or physical retirement authority.

## Operative instruction

# Harmonia — Legacy RAD Retirement
## Historical Preservation and Repository Dependency Assessment

### Goal

Establish a concrete, evidence-supported approach for physically retiring:

`docs/markdown/`

while preserving historical architectural evidence, provenance, reproducibility and necessary repository functionality.

This is a **repository preservation and retirement assessment**, not another architectural authority reconciliation.

### Expected Outcome

A recommended retirement approach that:

- Removes `docs/markdown/` from the active repository structure.
- Preserves historical RAD source editions and their provenance.
- Maintains access to historical HCRLs, evidence and accepted architectural decisions.
- Identifies and resolves current operational dependencies on legacy paths.
- Preserves historical replay capability where required.
- Does not reintroduce legacy RAD documents as current architectural authority.

The outcome of this task is a **reviewed retirement proposal**, not physical retirement.

### Context

- Accepted Architecture baseline: `1.1.37`.
- Architecture `1.1.31`–`1.1.34` retired the four originally authoritative legacy RAD documents.
- Architecture `1.1.35`–`1.1.37` reconciled the remaining architectural authority dependencies.
- The final `1.1.37/001` disposition matrix records 12 continuing-authority, 14 existing-authority and 12 historical-only provisions.
- Current architectural authority resides in the Architecture Continuum and maintained governance.
- Historical source paths, source-byte references and replay dependencies remain.

Use the accepted architecture, source-succession evidence and existing repository governance.

### Constraints

1. Preserve accepted architectural decisions, canonical identities and relationships.
2. Preserve exact historical source editions where required by provenance or replay evidence.
3. Do not rewrite historical HCRLs or accepted evidence merely to replace original paths.
4. Do not silently invalidate historical source selectors, byte digests or replay contracts.
5. Do not promote historical RAD material into maintained architectural authority.
6. Distinguish active operational dependencies from historical references.
7. Prefer existing repository archival and provenance mechanisms where suitable.
8. Do not invent new mandatory governance or architectural obligations.
9. Do not modify Junie's concurrent Themis implementation.
10. Do not delete, move or archive `docs/markdown/` during this assessment.

### Authorised Activity / Scope

#### 1. Historical preservation

Identify the historical RAD files required for:

- Architecture release and HCRL evidence.
- Source-succession and canonical identity traceability.
- Historical assertions and review dispositions.
- Historical publications and their source correspondence.
- Reproducible replay and verification.

Determine which dependencies require byte-identical source editions, original logical paths, or both.

#### 2. Repository reference assessment

Examine current references to `docs/markdown/` in:

- `AGENTS.md` and active agent instructions.
- Maintained Architecture Continuum and governance.
- Repository navigation and reader documentation.
- Build, validation, publication and supporting tooling.
- Historical HCRLs, evidence and archived publications.

Classify each dependency as current operational, maintained navigation, historical provenance or historical replay.

#### 3. Replay and tooling assessment

Determine which historical scripts and publication tools still consume legacy source paths.

Distinguish tools that must remain executable from historical tools retained only for reproducibility.

Identify the minimum preservation requirements for any replay capability that must survive retirement.

#### 4. Retirement alternatives

Evaluate practical approaches, including:

- A repository-local historical archive.
- A separate versioned archival artifact.
- Preservation through immutable Git history and recorded source revisions.
- A combination of these approaches.

Consider source-byte preservation, historical path resolution, reproducibility, repository maintenance and practical accessibility.

Recommend one approach, identifying its trade-offs.

#### 5. Retirement readiness

Define the concrete conditions under which the directory can safely be removed.

Identify required active-reference changes, archival preparations and verification.

Distinguish necessary retirement work from optional historical tooling improvements.

### Deliverables

Provide:

1. **Historical preservation inventory** identifying exact files and preservation requirements.
2. **Reference dependency inventory** identifying active and historical references.
3. **Replay dependency assessment** covering affected scripts and publications.
4. **Recommended archival approach**, including its trade-offs.
5. **Bounded retirement execution plan** with verifiable completion criteria.
6. **Risks and unresolved decisions** requiring Solution Architect disposition.

### Report

Report:

- Whether any current architectural authority remains dependent on `docs/markdown/`.
- Which current repository functions would fail if the directory were removed.
- Which historical functions require original paths or byte-identical sources.
- Whether Git history alone is sufficient for historical preservation.
- The recommended physical retirement mechanism.
- Exact files requiring changes during a later authorised execution.
- Validation undertaken and any limitations.
- Git status and concurrent-work considerations.

Use established repository governance and evidence locations:

`enterprise-architecture/design/evidence/<version>/<iteration>/`

### Git and concurrent-work restrictions

Do not stage, commit, push, switch branches, reset or otherwise manipulate Git state without explicit authorisation.

Preserve Junie's concurrent Themis implementation.

### Completion Criterion

A practical, bounded and verifiable retirement proposal exists, with historical preservation, reference dependencies and replay requirements accounted for.

**No physical retirement of `docs/markdown/` is authorised by this task.**
