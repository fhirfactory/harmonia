<!-- Copyright (c) 2026 Mark Hunter. SPDX-License-Identifier: GPL-3.0-or-later -->

# Replay and publication dependency assessment

The [tracked reference carriers](tracked-reference-carriers.tsv) identifies
all literal callers found, including historical framework tests and frozen
processing scripts. Classification follows each caller's execution contract.
Some executable code builds paths indirectly through the documentation map;
that map and the historical entry points are included below. The active
[EA tooling instructions][current] govern present operation. The
[historical scripts notice][scripts] explicitly limits the older toolchain to
originating-checkout replay.

| Scope | Exact entry points and observed requirements | Retirement treatment |
| --- | --- | --- |
| Current EA generation/checks | `enterprise-architecture/tooling/{architecture_continuum.py,continuum_manifest.py,publish_continuum.py,publish_continuum_rad.py,verify_continuum_links.py}`. They consume maintained canonical files, schemas, design presentation data, release authority, current scope mappings and 34 `retainedAt` paths. Current Link/HTML/RAD paths consult `ea_references.py` and preserve literal provenance without opening legacy files. | Keep current tooling executable from maintained inputs. Separate archived reader navigation from current validation and processing. Preserve the active OpenSpec reference inputs. The no-legacy offline project and links checks verify this boundary. |
| Current repeated publication comparison | `enterprise-architecture/tooling/verify_continuum_reproducibility.py`, `Makefile` targets `check` and `verify-independent`. The former uses durable release outputs. The latter generates in a temporary tree and compares against the existing publication from the original root. | 1.1.37 has no durable publication directories. The whole comparison is unavailable even before removal. The general isolation copy also omits OpenSpec. Use matched candidate-output checks for this assessment. Correct the stdlib fixture assembly only if the later approved gate uses the general harness. |
| Original source, ranges and identity | `scripts/continuum_source_succession.py` uses Git `ENTRY:path` and exact range hashes. `scripts/finalize_continuum_succession.py` and `scripts/ingest_rad_{continuum,definitions,contributions}.py` combine Git sources with checked-out legacy baseline rules/data and prior evidence. `scripts/apply_arb_designnote_assertions.py` reads explicit source revisions and historical framework plus DR decisions. `scripts/architecture_identity.py` reads the legacy registry, namespace/version records, provenance files, original snapshots and Git state. | Retain all source inputs at their original relative paths in the applicable historical checkout. Keep the actual results and scoped replay checks. Use the original declared input edition and Python/schema tooling. The historical mutators need neither a port nor execution in current HEAD. |
| RAD presentation overlays and exact earlier bytes | `scripts/rads_business_architecture.py`, `scripts/tests/test_rads_source_presentation.py`, and the historical [correspondence ledger][correspondence]. The gzip-backed snapshot preserves a prior Business metamodel as exact bytes. The gzip filename suffix derives from the expanded SHA-256. | Preserve both the gzip bytes and the expanded hash. Keep the original logical snapshot location for replay. Recover the original evidence via the retained specimen rather than interpreting the suffix as a commit. |
| Historical Archi baseline, capture and publication | [Historical Makefile][oldmake] with `historical-baseline-all`, `recovery-check`, `legacy-all`, and `inventory`; [documentation map][docmap]; `docs/archimate/framework/tools/{assess_rad.py,governed_metadata.py,report_publication.py,report_navigation.py,verify_governance_evidence.py,synchronise_baseline.py,recover_v02.py,information_population.py}`; originating `docs/archimate/exchange/` XML, `docs/archimate/processing/` run-local fixtures and retained requirements/schema files. | Preserve original commit, tool versions where recorded, schemas, source edition, original fixtures and frozen output. Restores need relative layout and, for Git readers, Git objects. Historical check/mutation flags and run prerequisites remain as recorded. No unsupported replay obligation is created for old machinery experiments or the excluded historical pilot. |
| Historical LaTeX and reader publications | `docs/latex-rad/Harmonia-EA-Capability-Map/v0.2-draft/tools/{compose.py,reconcile.py,report.py}` and their source pins. `docs/latex-legacy/` has links in reader chapters. Historical EA published directories and submissions carry original literal links and pins. | Retain exact strings, immutable publications and original sources. For approved replay restore the TeX edition and dependencies. Reading old output is distinct from regenerating it. The current narrative pipeline is independent. |

## Minimum retained capability and validation

1. Recover original Git revision and logical path using the [source pins](historical-source-pins.tsv). Read the original 178 text members with the existing source accessor and the gzip member with binary Git access. Compare the 179 whole-file pins and 855 original section/whole-carrier hashes. Preserve the original complete tree topology and companion evidence for any requested procedural replay.
2. Recover the selected historical HCRL, reader or Exchange artifact and its original contextual targets in the same edition. Verify recorded digest or equivalent exact Git blob/selector. Exercise one heading and one line/range target through the proposed reader route when an archive location is approved.
3. Run any additional required historical procedure from its own recorded edition in an isolated checkout using original fixtures and applicable versions. Record which mode was run, exact inputs, actual outputs and blockers. The repository's provenance contract does not require full reproduction of every old tool or historical release. Only preserve required recovery and unique evidence; separately choose any discretionary replay.
4. Keep operational EA tool runs independent of archive storage and Git. Protect byte-exact output for previously accepted publications. Future proof of a 1.1.37 durable-publication comparison requires an approved expected output set, not a newly generated surrogate labelled frozen.

The assessment exercised source recovery, selector and binary verification.
It did not run mutation stages of historical ingestion, regenerate frozen
publications, perform a live Archi import, or rebuild historical TeX PDFs.

[current]: ../../../../../tooling/README.md
[scripts]: ../../../../../../scripts/README-ea-history.md
[oldmake]: ../../../../../../docs/archimate/framework/Makefile
[docmap]: ../../../../../../docs/archimate/framework/documentation-map.json
[correspondence]: ../../../../../../docs/markdown/governance/baseline/correspondence.json
