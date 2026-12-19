# Architecture 1.1.44/001 · Consolidated closure request

**Pending Solution Architect decision. Stage B remains unauthorised.**

The [pending HCRL](../../../../../review/1.1.44/hcrl-1.1.44-001.pending.md)
records the six standing dispositions and [acceptance of all five binding
recommendations](../../before/ai-agent-tasks/20261219T083648Z-binding-disposition.md).
This request concerns only the exact result and the authority to close.

## Requested decision

Approve the [exact vocabulary](vocabulary.md), including both proposed
Calliope system URNs, all four case-sensitive codes, displays and definitions,
the two complete escaped Topics, version 000.001 and their R5 mappings.
These local identifiers follow the repository's URN and escaped Topic
conventions. They are new proposals within existing authority. They supply
no privilege, software release, external terminology registration or new
ArchiMate identity.

Confirm the [five-element result](mapping.json) represented by
[candidate.patch](candidate.patch), SHA-256
`921bd4e60d7fedaa00dabc520b2a745b64110280b886f98f58d732a2f260843d`,
as the exact authorised architecture result, conditional on byte-identical
application and successful checks. Authorise Stage B **for architecture
closure only** in one transition from 1.1.43 to 1.1.44.

1. Recheck the predecessor, source and evidence hashes, publication paths
   and absence of conflicting allocation. Apply this patch once to 1.1.43.
   It replaces the earlier candidate in full. Verify each resulting file
   against its mapped hash before relying on this confirmation.
2. Finalise [BL-0015 000.002](../../../../../../backlog/BacklogItem-0015-Kleio-Initial-Implementation.v000.002.md)
   and the [000.002 plan amendment](test-plan-amendment.md) with the
   [exact plan patch](test-plan.patch). Limit editorial completion to
   standing, release references and links to the completed HCRL. Retain
   [backlog correspondence](backlog.patch) to the prior proposal.
3. Allocate one expected-current patch increment, regenerate and publish
   the accepted ArchiMate XML, Continuum reader and RAD including PDF under
   1.1.44 through the governed machinery. Verify release correspondence
   accounting for release metadata and generated navigation. Preserve
   immutable predecessors. Record the actual result and register the
   verified HCRL at design/register/1.1.44/hcrl-1.1.44-001.complete.md
   only upon exact correspondence and satisfaction of mandatory gates.

Stop on mismatch, changed authority, failed gate or new material meaning.
No software work, test waiver, software acceptance, Git transition,
Increment 2 or 1.1.45 incorporation is included. Original software time gaps
remain in software-0.0.3/001. The separate governance review requires its own
predecessor revalidation after closure.

## Result for inspection

[XML](manifest/Harmonia-Architecture.xml) · [Reader](manifest/continuum.html) ·
[RAD PDF](rad/continuum-rad.pdf) · [RAD sources](rad/continuum-rad.tex)

These projections display the unchanged 1.1.43 release. Calliope defines
the vocabulary. AuditParcel carries the whole-parcel requirement set.
Themis governs assignment and persistence checks, including protection
against journal reinterpretation. Kleio binds native capture evidence,
attribution, instants and historical retrieval. Mnemosyne retains the
previously reviewed IU-specific refinement unchanged.

* **PASS** [Canonical validation](validation.json), [manifest, projection,
  offline XSD and exchange references](projection.jsonl), [links](links.json),
  [three focused tooling tests](mutation-tests.txt), [reader DOM smoke
  check](browser.json) and [no-edit workbench review](no-edit.json).
* **PASS** [Comparison](comparison.json). Against published 1.1.43 XML,
  all five amended descriptions match complete candidate architectural
  bodies by exchange ID. Blanking just those fields gives identical trees.
  All 6,565 elements, 9,427 relationships and 1,304 Views survive. Checked
  retained 1.1.44 provenance digests and matched the vocabulary extract
  to Calliope. Checked both five-entry paths for escaping, distinctness and
  three explicit entry versions. Verified systems and binding literals in
  XML, reader and RAD sources.
* **PASS** Two isolated trees reproduced the five source hashes and all
  18 projection files excluding the PDF byte for byte. Repeat the
  [original isolation procedure](../verification.md) using the current
  before directory and setting the output and patch variable a to
  enterprise-architecture/design/evidence/1.1.44/001/after/bound.
  Use the original root release. Apply the patch with zero fuzz.
  Compare against [iteration hashes](../SHA256SUMS). The separate PDF
  build used the same bounded latexmk settings. The 2,117-page document
  retains 32 overfull boxes. Inspected extracted binding text and visually
  sampled physical page 1649 for both Topic paths.
* **PASS** Zero-fuzz replay of both planning deltas. The output plan
  SHA-256 is `9bbb7ee9a36149b4fa925865e1402875a2d0d715b693ab9076900861e4183731`.
  All 279 predecessor and 19 added rows remain verbatim and distinct.
  Mandatory subcases refine the same vectors. BL-0015 preserves AC-1–13
  and the Agent API block. K01/K03, K12/K13, both deployed 0.0.3 witnesses,
  deferred presentation and the separate HAPI JPA proof remain in force.
* **Unperformed** Actual Archi transport, exhaustive visual review,
  PDF binary reproduction, full tooling suite, historical workspace
  verifier, release publication checks, independent R5 instance validation,
  runtime vocabulary and software tests and deployed campaigns. The
  [previous limitations](../verification.md) continue. No waiver follows.
