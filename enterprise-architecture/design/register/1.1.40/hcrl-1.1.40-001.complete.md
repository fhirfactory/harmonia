<!-- Copyright (c) 2026 Mark Hunter. SPDX-License-Identifier: GPL-3.0-or-later -->

| Decision Review | Subject | Solution Architect disposition | Recorded result |
| --- | --- | --- | --- |
| [DR-1](#dr-1) | Physical retirement of the inventoried Legacy RAD tree | ACCEPTED | The authorised set of 179 files was removed from the working tree. |
| [DR-2](#dr-2) | Historical recovery and provenance continuity | ACCEPTED | Independent recovery and representative replay passed from the unchanged designated archive. |
| [DR-3](#dr-3) | Architectural continuity and repository operation | ACCEPTED | Post-removal verification passed with the accepted preparation qualifications retained. |

# HCRL 1.1.40 / 001 — Historical RAD physical retirement

**COMPLETE — Solution Architect acceptance of physical retirement recorded.**

[Architecture 1.1.39][baseline] is the immediate accepted predecessor.
The [release authority][release] records Architecture 1.1.40 after one
expected-current patch increment. The [pending HCRL][pending], [Task][task]
and [Report][report] preserve the reviewed result and its provenance.

**Solution Architect disposition**, 2026-12-07T05:14:45.418Z. Source: system-stamped
user instruction entering Codex session 01a24d7e-6b17-7b02-ba67-f4b71121f499, rollout line 4982.

> Accept DR-1, DR-2 and DR-3 for Architecture `1.1.40/001`.
>
> Complete the HCRL and advance the accepted working-tree Architecture baseline to `1.1.40`, with `1.1.39` as predecessor.
>
> Record the physical retirement of `docs/markdown/` as complete.
>
> Preserve the established historical archive, source provenance, recovery evidence and existing verification qualifications.
>
> Do not introduce new architectural authority or modify canonical identities, relationships or Views.
>
> Do not modify Junie's concurrent Themis implementation or pending software acceptance.
>
> Do not stage, commit, push, switch branches or reset.
>
> Report the completed HCRL, validation results and Git status.

**Closure verification.** The active working tree has exactly 179
legacy deletions and `docs/markdown/` is absent. The archive digest and bundle
integrity passed, and representative historical replay ran again from the
independent recovery repository. The active
predecessor projection matched the reviewed 1.1.39 Exchange byte for byte.
The isolated 1.1.40 Exchange differs only in its release annotation. Its
SHA-256 is `26b34da109d187d6bbd265dfe7386e7dc389a446d95ca64a9a5decf7215facf8`. Offline schema, containment, reference, navigation,
reader generation and provenance checks passed. The accepted reader-comparison
and Technology test qualifications remain in the [execution evidence][verification].
Closure generated review outputs in isolation and made no publication changes
in the active repository. The independently changed index was preserved,
including its predecessor release bytes. The working-tree diff check passed.
The staged diff check continues to flag trailing TSV field delimiters in the
immutable 1.1.38 tracked-reference inventory. The completed record and release authority comprise
the closure write set. Earlier evidence, archived provenance, the canonical
model and pending Themis software acceptance are preserved.

<a id="dr-1"></a>
## DR-1 — Physical retirement of the inventoried Legacy RAD tree

The [original source inventory][previous] matched the Git index, the entire
on-disk tree and each pre-removal byte pin. Exactly the 179 inventoried paths
and their empty containing directories under `docs/markdown/` were removed.
The [deletion inventory][deleted] identifies each removed file, size, digest
and original blob. The directory is absent. The Solution Architect accepted physical
retirement as complete. Historical material retains its recorded standing.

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

[pending]: ../../review/1.1.40/hcrl-1.1.40-001.pending.md
[release]: ../../../../architecture-release.json
