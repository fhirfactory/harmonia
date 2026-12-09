<!-- Copyright (c) 2026 Mark Hunter. SPDX-License-Identifier: GPL-3.0-or-later -->

# Legacy RAD history index

Use the [Architecture Continuum](../continuum/MANIFEST.md) and
[maintained governance](../governance/README.md) for current authority. The
[accepted retirement approach](register/1.1.38/hcrl-1.1.38-001.complete.md#dr-3)
designates Git history as the authoritative source of historical RAD editions.

## Locate an edition

- The [machine-readable index](legacy-rad-history.json) records all 179 original
  paths, Git blob identities, byte digests and section line numbers at browsing
  revision `d7e0a14f6901585bb2ef06a672dec329792ee8c9`. The
  [browsing tree](https://github.com/fhirfactory/harmonia/tree/d7e0a14f6901585bb2ef06a672dec329792ee8c9/docs/markdown)
  provides reader access where repository permissions permit.
- For historical evidence, use the exact revision, path and selector from the
  original record and the [source pin inventory](evidence/1.1.38/001/after/historical-source-pins.tsv).
  The [edition inventory](evidence/1.1.38/001/after/legacy-edition-revisions.tsv)
  identifies relevant earlier editions. A browsing URL selects a reader edition.
  The original provenance record governs the evidence edition.
- The [source inventory](evidence/1.1.38/001/after/legacy-source-inventory.tsv),
  [source succession evidence](evidence/1.1.5/002/after/source-succession.json)
  and [replay assessment](evidence/1.1.38/001/after/replay-dependencies.md)
  retain original correspondence, qualifications and replay scope.

## Recover the original bytes

The Solution Architect designated
`~/Development/code/archives/harmonia/harmonia-rad-history-1.1.39.bundle`
as the archive location. Independent recovery from this location passed,
including digest comparison with the preparation bundle, full Git object
verification, original editions and representative historical replay. The
[designated archive receipt](evidence/1.1.39/001/after/designated-archive-recovery.json)
records those checks and the bundle's SHA-256. The
[preparation receipt](evidence/1.1.39/001/after/recovery-receipt.json)
records the original verification. The archive file is owner-readable.
Access for other intended readers remains to be demonstrated.

With the bundle and an empty destination, run the following in an isolated
recovery location. Substitute the exact revision and original path from the
pin record. Keep the original relative layout for replay procedures that use it.

```sh
archive_bundle=~/Development/code/archives/harmonia/harmonia-rad-history-1.1.39.bundle
sha256sum "$archive_bundle"
git init --bare recovered.git
git --git-dir=recovered.git bundle verify "$archive_bundle"
git --git-dir=recovered.git fetch "$archive_bundle" 'refs/heads/feature/BL-0010-Themis-Policy-Repository-Framework:refs/heads/recovered'
git --git-dir=recovered.git fsck --full
git --git-dir=recovered.git show '<revision>:<original-path>' > recovered-source
```

Compare the recovered bytes and any section ranges against their original pins.
For the gzip specimen compare both compressed and expanded bytes. When a replay
uses repository-relative inputs, recover the recorded edition into a disposable
checkout with those original paths and its recorded fixtures.
