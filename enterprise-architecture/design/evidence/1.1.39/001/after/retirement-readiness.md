<!-- Copyright (c) 2026 Mark Hunter. SPDX-License-Identifier: GPL-3.0-or-later -->

# Legacy RAD retirement readiness

This preparation applies the
[accepted 1.1.38 disposition](../../../../register/1.1.38/hcrl-1.1.38-001.complete.md)
to the working-tree candidate under
[pending review 1.1.39/001](../../../../review/1.1.39/hcrl-1.1.39-001.pending.md).
The accepted Architecture baseline is 1.1.38.

| Area | Readiness and evidence |
| --- | --- |
| Current architectural authority | The accepted [1.1.37 reconciliation](../../../../register/1.1.37/hcrl-1.1.37-001.complete.md) and 1.1.38 assessment establish maintained authority. Candidate, deferred and historical assertions retain the applicable qualifications. |
| Original material | All 179 tracked legacy files are intact. The [source inventory](../../../1.1.38/001/after/legacy-source-inventory.tsv) is the exact future removal set. Keep original paths, revisions, selectors, digests, descriptions and supersession wrappers in the historical editions. |
| Independent recovery | A complete-history Git bundle for the pinned browsing branch was fetched into a fresh bare repository and passed a full object check. The [receipt](recovery-receipt.json) records the digest, 179 files, 212 pins, 855 digests, both gzip checks and 55 supporting files. Temporary recovery passed. Durable storage and access await confirmation. |
| Reader routes | The [history index](../../../../legacy-rad-history.md) explains the edition and recovery choices. The [reference inventory](reference-remediation.tsv) records all 328 updates across 47 callers. Original citations in frozen records and canonical provenance remain traceable through the original checkout. The [reader receipt](reader-links.json) records verified target and section coverage and the hosted access sample. |
| Current operations | The isolation run used maintained Continuum sources, OpenSpec, governance, tooling and retained evidence. See the [verification evidence](isolation-verification.json) for scope, artifact digests and the existing publication comparison limit. |
| Historical replay | The original source accessor ran in a tree recovered with its historical paths. It checked the original 178 text members, gzip member and 855 section or whole-carrier digests. Historical mutation tools, frozen publication generation and full historical software builds remain outside the exercised replay scope. |

## Gates for a separately authorised removal

1. Approve an existing durable repository mirror or transfer the verified bundle
   to an approved durable location. Record its owner, retention arrangement and
   retrieval instructions in the history index. Re-verify the digest, object
   graph and historical pins using a fresh recovery from that location.
2. Have an intended reader retrieve an original pinned edition and section
   through the approved access route. Confirm the continued availability of the
   browsing revision and give readers a usable recovery route if hosted access
   fails. Complete the Solution Architect's representative structural review
   of the generated readers for this navigation change.
3. Preserve the accepted 1.1.38 closure and preparation evidence in the normal
   authorised Git transition. The bundle captures the committed source history
   through the browsing revision. The working-tree 1.1.38 closure and this
   preparation have their own governed evidence.
4. Immediately before removal, reconcile the exact inventory with the final
   tree, recheck hashes and historic locators, and reconfirm the retained
   evidence, live reference scope and concurrent-work boundaries.
5. Following separate removal authority, verify that precisely the 179 paths
   were removed and that no legacy checkout or compatibility copy is required
   by current operations. Repeat the isolated canonical, Exchange, reader,
   link and release/provenance checks against the result. Inspect the exact
   removal diff, verify unchanged protected history and confirm recovery from
   the approved durable venue with representative historical replay.

Previously frozen HCRLs, evidence, publications and replay tooling keep their
recorded paths and bytes. Old relative links in frozen records resolve in
their originating trees. The maintained index supplies the entry point for
recovering those trees.
