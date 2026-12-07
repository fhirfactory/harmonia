<!-- Copyright (c) 2026 Mark Hunter. SPDX-License-Identifier: GPL-3.0-or-later -->

# Legacy RAD historical preservation and physical retirement proposal

**Proposed for review.** The accepted Architecture is [1.1.37][baseline],
predecessor 1.1.36, at `d7e0a14f6901585bb2ef06a672dec329792ee8c9`.
The accepted [authority disposition][baseline] and [matrix][authority] settle
the identified authority questions. DR-3 retains the historical uniqueness
rule in its original scope. This proposal covers tracked `docs/markdown/`
and external dependencies. Archival, physical retirement and Git actions
require separate authorisation.

## Preservation inventory

| Record | Contents and preservation needed |
| --- | --- |
| [Legacy source inventory][source] | All 179 tracked paths with Git blob IDs, SHA-256, sizes, original 1.1.5 role and edition, section range and canonical binding counts. Preserve both original logical paths and exact bytes at each cited edition. The tree totals 30,101,860 bytes, with 151 Markdown, 22 JSON, five TeX and one gzip file. |
| [Historical source pins][pins] | 212 distinct revision/path/digest records from canonical provenance and original corpus accounting. All resolve locally. All 179 recorded whole-file digests match. The other 33 pin a path and revision without a digest. |
| [Legacy edition index][editions] | 68 commits affecting the source tree on the accepted line, with subtree object IDs. Use the revision named by the evidence whenever it differs from the final browsing edition. |
| [Original corpus][corpus], [source ranges][ranges] and [ARB assertion evidence][arb] | Preserve the 855 section/whole-carrier selectors, exact originating bytes, canonical IDs, standing and reviewed correspondence. Replay observes the source edition at decision time. |
| [Tracked reference carriers][carriers] and [maintained dependencies][refs] | Preserve historical HCRLs, accepted evidence and frozen publication references verbatim, including inline citations, source-binding metadata and provenance locators. Current reader links can resolve separately. |
| [Runtime-retained evidence paths][retained] | Canonical validation dereferences these 34 distinct paths for 12,833 provenance occurrences. Preserve them at their established EA design paths. The legacy tree contains none of them. |
| [Binary specimen and correspondence][gzip-evidence] | Preserve the existing exact compressed member at `docs/markdown/governance/baseline/source-history/business-architecture-metamodel-321cdfa5.md.gz` with the compressed and expanded digests in the correspondence ledger. The suffix is the prefix of the expanded SHA-256. |

For example, `git show aadcd55252fa7965be8a4321832ecc6d5b97c6e0:docs/markdown/governance/architectural-axioms.md`
recovers the original source used by the migration inventory. The final
browsing locator should use the approved exact pre-retirement commit. Treat
an unversioned source citation as a browsing pointer and preserve attributed
revision, range, line, original location and digest separately. The governance
contract permits recovery through reliable Git history and requires unique
evidence to remain retrievable. [Architecture Change Provenance][provenance]

## Dependencies and effect of bare removal

| Class | Supported finding | Effect of bare removal |
| --- | --- | --- |
| Current operational | Canonical content, schemas, projection template, migration boundary, retained EA evidence and the explicit [authority successor map][successors] support current EA. Eleven map keys name legacy paths. Five currently rendered occurrences use the explicit mapping. The old keys require no source-file read. | Canonical validation, offline Exchange and current link checking work without the tree when other maintained inputs are present. HTML and LaTeX generation also ran without it. |
| Maintained navigation | 328 rendered occurrences across 47 files link to legacy material. They include current agent instructions, the root and docs index, older reader documents and some raw Continuum references. | Raw Markdown and newly generated reader hyperlinks lose click-through. The current link checker skips classified historical targets, so generation and link validation alone do not prove reader accessibility. |
| Historical provenance | 323 rendered occurrences in maintained files cite source, evidence or qualifications. The bounded inventory has 3,421 canonical legacy source-binding occurrences and 5,860 original-edition pin occurrences. | Original relative URLs from current HEAD lose click-through. Historical records remain accessible by their immutable originating tree, edition and path. |
| Historical replay | Old identity, migration, source succession, publication and check tools consume original layout and edition-specific bytes. [Replay assessment][replay] | Old filesystem reads fail in the retirement tree. Original Git-based restore and replay remain available from the right checkout and support inputs. |

Counts are from the scoped maintained Markdown scan. The tracked carrier
inventory also covers textual historical artefacts. Frozen compressed
publications are retained by edition and lie outside the textual grep census.
No tracked Maven, shell or workflow caller was found dereferencing the tree.
The one detected Makefile consumer, `docs/archimate/framework/Makefile`, is
explicitly historical. Full software builds and runtime execution were
outside the assessment.

Agent links have maintained successors for [Calliope realisation][calliope],
[Agora collaboration][agora] and [normal Digital Twin processing][twin].
The four previously retired authority carriers and the accepted 1.1.35–1.1.37
reconciliations supply no identified independent current architecture
dependency on these legacy files. Older readers and drafts still contain
authority-sounding labels. A path or document title supplies no standing.
This dependency assessment does not adjudicate unrelated architectural
content. See [exact reference actions][actions].

## Alternatives and recommendation

| Approach | Advantage | Limitation |
| --- | --- | --- |
| Repository-local historical directory | Immediate local browsing and search in a shallow clone. | Original paths, earlier editions and cross-directory URLs still need rehydration. Duplicate material inside the active tree can confuse authority. |
| Separate versioned artifact | Exact content can be accessed independently of Git hosting. | A final-tree tar or zip misses earlier editions and Git-aware replay unless it also preserves their inputs and history. Requires an owner, access route and integrity checks. |
| Immutable Git history alone | Preserves exact paths, modes and blobs at reachable revisions. Can restore adjacent HCRLs and tool fixtures together. | Raw current links remain broken. Shallow or exported trees may not contain the required objects. A revision does not guarantee continued reachability or reader access. |
| Git with a maintained archive index and independent recovery copy | Preserves original tree, editions and Git-aware replay. Provides reader routes and recovery independent of the active checkout. | Requires an approved durable ref, access endpoint and recoverable verified copy. |

**Recommend the combined approach.** Use original Git history for source
bytes. In a later authorised execution, retain a stable ref for the exact
approved pre-retirement commit and a versioned recovery copy, such as a
verified Git bundle or existing governed mirror. Record full revision IDs,
retention/access arrangements and the recovery checksum in a small maintained
history index. Include the source trees, adjacent historical HCRLs and fixtures
needed by approved replay, the gzip specimen and its provenance. A standalone
source-only export is optional for users who need Git-independent offline
browsing. Current operations should remain offline and archive-independent.

Use commit-pinned browse URLs at the verified repository origin
`https://github.com/fhirfactory/harmonia` or the approved recovery service.
Preserve the fragment or a tested line locator. Mark browsing defaults as
such. Keep historical HCRLs and publications byte-identical and make their
original relative links navigable by opening an originating edition.
The remote URL and local upstream ref establish the configured repository
and locally observed reachability. Hosted access and retention need verification.

## Bounded execution after separate authorisation

1. **Pin and test recovery.** Approve the pre-retirement commit, retention owner,
   repository/ref and fallback copy. Restore from the approved arrangement
   in a disposable environment. Match all 179 baseline hashes, all explicit
   original-edition pins, the original ranges and the existing gzip digests.
   Preserve frozen HCRLs, publications and supporting fixtures across editions.
2. **Correct active references.** Follow the [exact action inventory][actions].
   Route current meaning to maintained authority, historical navigation to a
   pinned edition and immutable citations to the history index. Compare the
   label and resolved target in each active page. Keep old location metadata.
3. **Verify reader routing.** Preserve the current successor map. Treat archive
   locators separately in new reader output and retain raw canonical provenance.
   Verify generated HTML and LaTeX link targets, including exact fragments,
   using a prevalidated historical locator. Keep archived publications unchanged.
4. **Verify current operations and representative replay.** In a disposable
   environment without `docs/markdown/`, keep OpenSpec, maintained tooling and
   the 34 current retained paths. Run canonical, offline Exchange, HTML/LaTeX
   and release-relative link checks. Compare Exchange to the exact target
   baseline. A published-byte comparison requires an existing approved
   comparison set. Recover original digest, range and binary specimens in the
   historical checkout and execute only the replay required by the original
   obligations and review. Demonstrate a round-trip to both historical and
   maintained content without restoring a legacy mount to the active tree.
5. **Review and separately authorise removal.** Review the preservation and
   reference evidence before any deletion. Remove the 179 tracked paths only
   under the separate execution authority. Re-run the tests, prove that no
   tracked tree or compatibility copy remains, and confirm unchanged historical
   HCRL/publication bytes, canonical model and concurrent implementation.

Porting historical tools, rebuilding past editions in current HEAD, an archive
web application and full-toolchain historical recreation are optional. Existing
evidence and replay requirements still apply within their recorded scope.

## Solution Architect decisions before execution

- Approve the archive venue, durable ref, independent recovery arrangement and
  reader access. Verify an intended reader can retrieve a pinned edition.
- Confirm active reader link treatment and the policy for older raw Markdown
  pages. Preserve frozen records through original-edition browsing.
- Confirm the representative replay set beyond the proven corpus/range and
  binary recovery. Decide whether the separate OpenSpec omission in the
  general isolation harness and absent durable 1.1.37 publication comparison
  baseline should be handled by a focused equivalent check or existing
  tooling correction. The retirement assessment does not allocate or replace
  a publication.

[baseline]: ../../../../register/1.1.37/hcrl-1.1.37-001.complete.md
[authority]: ../../../1.1.37/001/after/provision-dispositions.md
[source]: legacy-source-inventory.tsv
[pins]: historical-source-pins.tsv
[editions]: legacy-edition-revisions.tsv
[corpus]: ../../../1.1.5/002/after/corpus-accounting.json
[ranges]: ../../../1.1.5/002/after/source-succession.json
[arb]: ../../../1.1.5/002/after/arb-designnote-assertion-dispositions.json
[carriers]: tracked-reference-carriers.tsv
[refs]: maintained-reference-dependencies.tsv
[retained]: current-retained-evidence.tsv
[gzip-evidence]: ../../../../../../docs/markdown/governance/baseline/correspondence.json
[provenance]: ../../../../../governance/architecture-change-provenance.md#representation-and-recovery
[successors]: ../../../../../governance/authority-successors.json
[replay]: replay-dependencies.md
[actions]: later-reference-actions.md
[calliope]: ../../../../../continuum/application/application-component/466ad8f75a954c0581b5bba090443849.md#calliope-realisation
[agora]: ../../../../../continuum/application/application-component/d1c4053e68384080b8eb79d2008632ba.md#architectural-content
[twin]: ../../../../../continuum/application/application-component/3f64d339648246e99e8866c8089f8960.md#normal-ergon-and-digital-twin-processing
