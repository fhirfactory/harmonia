<!-- Copyright (c) 2026 Mark Hunter. SPDX-License-Identifier: GPL-3.0-or-later -->

# BL-0016 Increment 1 — Source Provenance

## Authorised source

| Attribute | Value |
| --- | --- |
| Repository | `/home/hunterm/Development/Code/harmonia-canonical-model` |
| Branch at verification | `feature/hcim-candidate-model` |
| Pinned revision | `3c03750a6863b2c48343c4fbe8c4e19fd846b6cf` |
| Commit subject | `Increment 3B - Snapshot` |
| Author / committer | Mark Hunter |
| Commit time | `2026-12-17T13:32:21+11:00` |
| Target Harmonia baseline | `23065613a01afa858908926723505eb9e1c043af` on `feature/BL-0016-Mechane-Foundation` |
| Target designation | Prospective `software-0.0.4/001`; not a software release allocation or acceptance |

The source revision was read from Git objects at the pinned commit, not from an assumed working-tree copy. The source repository remained on the authorised branch and commit, with a clean working tree; no source files, index, branches or working-tree state were changed, and no remote access or Git mutation was used. Source tests were run against an isolated archive of the pinned revision under the Junie scratch directory, not in the protected source checkout.

## Copyright and licence

The source repository declares GPL-3.0-or-later in its root `LICENSE`. Its SHA-256 is `30afbef19b5f1ab7e4d339df0b87e64d7669230047f004203244019f2d091787`, identical to Harmonia's root `LICENSE`. The inspected pinned Java source set contains no per-file copyright/SPDX notice; the source root licence and pinned commit attribution remain recorded and unchanged. The corrective activity added the requested Harmonia copyright/SPDX header to all 157 imported Java source and test files and preserved the root licence; no existing source copyright notice or licence text was removed or rewritten. The three imported fixture resources remain byte-identical to the pinned source.

## Candidate correspondence

The reconciliation register records the exact source and destination roots and all 160 imported source files. The original import check found 160/160 byte-identical matches. After the authorised documentation correction, a comment/whitespace-normalized comparison against the pinned source found 157/157 imported Java files with zero executable-token mismatches; the 3 fixture resources remain byte-identical. The independent clean build assembled the Harmonia baseline commit plus the authorised source files and one Harmonia-authored invariant test; the HCIM sibling repository was not on the build classpath.

No Maven dependency, module, architecture release, source release, or Git branch/commit/tag/publication operation was introduced. The three existing Harmonia core implementations identified by the architecture investigation remain unchanged; their HCIM counterparts are separately reconciled as `REUSED` in the register.