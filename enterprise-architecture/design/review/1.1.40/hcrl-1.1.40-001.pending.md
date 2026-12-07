<!-- Copyright (c) 2026 Mark Hunter. SPDX-License-Identifier: GPL-3.0-or-later -->

| Decision Review | Subject | Solution Architect disposition | Recorded result |
| --- | --- | --- | --- |
| [DR-1](#dr-1) | Physical retirement of the inventoried Legacy RAD tree | Pending confirmation of the incorporated result | The authorised set of 179 files was removed from the working tree. |
| [DR-2](#dr-2) | Historical recovery and provenance continuity | Pending confirmation of the incorporated result | Independent recovery and representative replay passed from the unchanged designated archive. |
| [DR-3](#dr-3) | Architectural continuity and repository operation | Pending confirmation of the incorporated result | Post-removal verification passed with the accepted preparation qualifications retained. |

# HCRL 1.1.40 / 001 — Historical RAD physical retirement

**PENDING — Provisional review locator.** [Architecture 1.1.39][baseline]
remains the accepted baseline. The [Task][task] records the Solution Architect's
physical removal authority and the accepted reader access and structural
verification. The [Report][report] records the implemented result. No release
has been allocated for this review locator.

<a id="dr-1"></a>
## DR-1 — Physical retirement of the inventoried Legacy RAD tree

The [original source inventory][previous] matched the Git index, the entire
on-disk tree and each pre-removal byte pin. Exactly the 179 inventoried paths
and their empty containing directories under `docs/markdown/` were removed.
The [deletion inventory][deleted] identifies each removed file, size, digest
and original blob. The directory is absent. The removal supplies no acceptance
or new current architectural standing to historical source material.

<a id="dr-2"></a>
## DR-2 — Historical recovery and provenance continuity

The [designated archive][recovery] remains byte-identical to the independently
verified bundle. A fresh isolated bare recovery checked the original files,
historical pins, range and whole-file digests, editions, gzip specimen and
representative supporting artefacts. Replay using the recovered original
layout passed with `docs/markdown/` absent from the working tree. Completed
HCRLs, original evidence, frozen publications and literal provenance source
paths retain their historical correspondence. Access scope remains as
accepted by the Solution Architect.

<a id="dr-3"></a>
## DR-3 — Architectural continuity and repository operation

Canonical validation and maintained link checks passed on the resulting
working tree. The exact accepted 1.1.39 Exchange was reproduced independently
of the legacy tree, preserving canonical identities, relationships and Views.
HTML and LaTeX generation, repeat-output checks, reader navigation, release
and provenance checks passed. The 328 remediated occurrences resolved to
maintained authority or pinned history. Immutable source references retain
their original logical paths and can be resolved in their historical editions.
The unavailable prior published comparison and pre-existing Technology
narrative assertion remain qualified under 1.1.39/001. No implementation or
pending software acceptance was changed. [Verification evidence][verification]

[baseline]: ../../register/1.1.39/hcrl-1.1.39-001.complete.md
[task]: ../../evidence/1.1.40/001/before/ai-agent-tasks/20261207T050856Z-historical-rad-physical-retirement-task.md
[report]: ../../evidence/1.1.40/001/after/ai-agent-reports/20261207T051321Z-historical-rad-physical-retirement-report.md
[previous]: ../../evidence/1.1.38/001/after/legacy-source-inventory.tsv
[deleted]: ../../evidence/1.1.40/001/after/deleted-legacy-rad-files.tsv
[recovery]: ../../evidence/1.1.39/001/after/designated-archive-recovery.json
[verification]: ../../evidence/1.1.40/001/after/retirement-verification.json
