Report-Produced-At: 2026-12-03T23:59:23.881815Z

Event source: architecture_review_evidence.emit_record system UTC clock immediately after completed initial Report emission; field/filename synchronization is provenance maintenance.

# Architecture 1.1.27 Stage 1 application and verification

Applied the exact five-file ArchUnit retirement and the exact two-path DR-5
locator correction once to the live working tree under the Stage 1 instruction.
Both approved SHA-256 values, all seven source preimages and patch applicability
were verified before application. The five governance and documentation
preimages match the reviewed checkpoint `718fc278`. The two locator preimages
match the approved delivery source at `32e4acc3`. Every live postimage matches
the result of applying the pinned patches to independently reconstructed
preimages. The retained evidence bytes still match the reviewed digest.
[Stage 1 instruction](../../before/ai-agent-tasks/unresolved-apply-approved-stage-1.md) ·
[Approved review preimage](../../before/stage-1/hcrl.before-application.md.gz) ·
[Exact seven-file working-tree diff](../stage-1/working-tree-source.diff)

The five-file retirement updates the named verification requirements and
historical notices, preserving the architectural invariants. The two DataObject
edits change only the retained-input locators. Topic and TopicMask identities,
definitions, source identity and source bindings are preserved. Stage 1 records
the DR-5 repair in the 1.1.27 transition. Its later successor review must check
actual accepted predecessor correspondence.
[HCRL DR-1 and DR-2](../../../../../review/1.1.27/hcrl-1.1.27-002.pending.md#dr-2)

## Validation

- **PASS** — Seven exact postimages and reverse applicability. The source
  delta contains 22 insertions and 37 deletions in the seven authorised files.
- **PASS** — Live canonical validation, local links, Exchange XSD and references,
  and deterministic Exchange reprojection. The derived XML matches the
  reviewed candidate SHA-256
  `45ba0e10ec66e95635e9d926de043e38ac208ce2077bb6ac8551c87d4b0a0968`.
- **PASS** — All 6,563 canonical-to-Exchange element identity bindings,
  9,427 complete relationship records and 1,304 complete authored View records
  match the frozen 1.1.25 Exchange. Navigation is byte-identical to preflight.
  The candidate-local manifest was regenerated in scratch storage and passed
  its deterministic recheck.
- **PASS** — All 19 files in the three frozen publication trees retain their
  preflight SHA-256 digests. The live Manifest, projection template, delivery
  roadmap and the pending 1.1.28 record retain their preflight bytes.
- **UNRESOLVED, accepted qualification retained** — The prior ArchUnit run
  executed zero tests. The suite source is absent on the delivery HEAD.
  The Stage 1 record makes no new ArchUnit or Archi transport result claim.
- **UNRESOLVED temporal evidence** — The two earlier historical Task issuance
  times retain the accepted DR-3 qualification. The disposition-recording
  and Stage 1 Task issuance times remain unavailable and require explicit
  treatment before closure.

[Stage 1 validation and per-file hashes](../stage-1/validation-results.json) ·
[Approved qualification and incorporation plan](20261203T235220Z-record-approved-dispositions-and-prepare-incorporation.md)

## Resulting working-tree state

Architecture 1.1.26 remains the release authority. The approved changes are
present as unstaged source edits, with the index and HEAD `32e4acc3`
preserved. The preflight comparison verified preservation of the existing
unrelated workspace changes. HCRL 1.1.27/002 records the applied and verified
Stage 1 result and remains pending for Solution Architect review.
[Pending HCRL](../../../../../review/1.1.27/hcrl-1.1.27-002.pending.md)
