# Stage A inspection and replay

The [patch](candidate.patch) is the proposed canonical change. The unchanged
root authority labels all projections 1.1.43. The live canonical links still
open predecessor files. Consult [mapping](mapping.json) for the five edits.
The [reader](manifest/continuum.html), [XML](manifest/Harmonia-Architecture.xml)
and [RAD](rad/continuum-rad.pdf) are unaccepted inspection evidence only.

## Reproduce in an isolated directory

Use the tree at 7aa6808758c71f74383a5aed5e46ce344b3ba990 with the retained
iteration before directory at its repository-relative path. Include the
maintained release file, governance, tooling, Continuum, projection template,
documentation templates and notes, design references, retained provenance
and openspec. Preserve real relative paths. Place candidate.patch at the
indicated after path. From the isolated root run the following commands.
Never run the patch against the shared workspace during review.

```bash
set -eu
p=enterprise-architecture/tooling
a=enterprise-architecture/design/evidence/1.1.44/001/after
patch --batch -p1 --fuzz=0 < "$a/candidate.patch"
mkdir -p "$a/manifest"
timeout 90 python3 -B "$p/architecture_continuum.py" validate
timeout 90 python3 -B "$p/continuum_manifest.py" --check
timeout 100 python3 -B "$p/publish_continuum_rad.py" --output "$a/rad"
timeout 100 python3 -B "$p/architecture_continuum.py" project --output "$a/manifest/Harmonia-Architecture.xml"
timeout 100 python3 -B "$p/publish_continuum.py" --output "$a/manifest"
```

* **PASS** [Validation](validation.json), [projection results](projection.jsonl)
  and [comparison](comparison.json). Zero-fuzz replay on a fresh canonical tree
  reproduced all five resulting file hashes, including retained Task and DRP
  provenance. XML, reader outputs and RAD sources matched byte for byte across
  two builds at the same relative locations. Compare against the recorded
  SHA256SUMS from the repository root. No release or identity allocation.
* **PASS** Offline XSD, references, containment and naming checks. Compared the
  published 1.1.43 XML with candidate XML using lxml. Matched the five amended
  documentation nodes to complete architectural bodies by exchange identifier.
  Serialised roots were identical after blanking just those nodes in each.
  This preserves element IDs, names, relationships, organisation and Views.
  The [workbench review](no-edit.json) used the same candidate XML for baseline
  and submission, with zero changes or unresolved entries.
* **PASS** [Three focused unittest cases](mutation-tests.txt) from
  tooling/tests/test_continuum.py, [rendered links](links.json) and
  [reader DOM smoke test](browser.json) via verify_continuum_links.py and
  tests/continuum-browser-smoke.js. Initial harness link check failed on 784
  absent openspec targets. A symlink retry produced differing projection paths.
  Real file copies corrected both. A preliminary render also omitted component
  additions beyond the architectural content section. Relocated proposed text
  inside that section and repeated verification. The reader retains 22 existing
  absolute source provenance occurrences from the baseline. No scratch paths
  were introduced.
* **PASS** RAD build using latexmk -xelatex -interaction=nonstopmode
  -halt-on-error in a separate build directory with SOURCE_DATE_EPOCH=1792627200
  and FORCE_SOURCE_DATE=1, bounded to 240 seconds. The 2,115-page PDF retains
  32 overfull box warnings. Checked extracted text on physical PDF pages 1640
  (parcel), 1649 (Calliope), 1664–1665 (Kleio), 1678 (Mnemosyne) and 1703
  (Themis). Visually sampled page 1665. No exhaustive visual review or PDF
  binary reproducibility claim.
* **PASS** The [plan patch](test-plan.patch) applies without fuzz to maintained
  000.001 SHA-256 f1a0ca00ddd15b850fd58fc7a9deabac9fe34564e5c113ea139d115ae203b1d5.
  Result SHA-256 7b3d700305a7642bc0a14f9982a39cfa5ceed6b56b96ff3fa57207819be5d05b.
  All 279 predecessor vector rows remain exact. The new case was unused across
  maintained plans. Its 19 additions give 298 distinct vectors. BL-0015
  preserves all 13 AC rows and the six-signature block byte for byte.
* **Unperformed** Actual Archi import/export and human review, full tooling
  suite, independent historical-workspace verifier, release publication gates,
  R5 instance/profile validation, software tests and deployed campaigns.
  No Archi submission or material organisation or navigation change occurred.
  No waiver or acceptance follows. The plan's D vectors and System witnesses
  require their actual integrated environments.
