<!-- Copyright (c) 2026 Mark Hunter. SPDX-License-Identifier: GPL-3.0-or-later -->

# BL-0015 Architecture Review — incorporated result for inspection

**1.1.43/001 remains pending.** The [Solution Architect instruction](../../before/ai-agent-tasks/20261217T045321Z-bl-0015-incorporation.md)
disposes of DR-1–5 in the [reviewed proposal](../../before/reviewed-for-incorporation/hcrl-1.1.43-001.pending.md.txt).
The [pending HCRL](../../../../../review/1.1.43/hcrl-1.1.43-001.pending.md) records the decisions and application.
This inspection updates the [original review and readiness assessment](../bl-0015-architecture-review.md).
The earlier questions and recommendations remain available as reviewed history.

[Source patch](candidate.patch) · [Open Exchange XML](manifest/Harmonia-Architecture.xml) ·
[Interactive reader](manifest/continuum.html) · [Narrative PDF](rad/continuum-rad.pdf) ·
[Validation](validation.json) · [SHA-256 inventory](SHA256SUMS)

The originating branch is `feature/BL-0015-Kleio-Implementation` at
`57ebcbdb8e02d57c4c24133886cf323cdd648884`. The patch covers six source
elements, navigation, generated Manifest and three architecture validation fixtures.
The candidate requires the retained iteration inputs identified in its metadata.
HEAD alone cannot reproduce the uncommitted work. The review records and
[reconciled BL-0015](../../../../../../backlog/BacklogItem-0015-Kleio-Initial-Implementation.v000.001.md)
remain separate from the architecture patch.

**Read the 1.1.42 label as the unchanged root release.** These outputs are for
inspection under prospective 1.1.43/001. No accepted publication has been replaced.
The XML SHA-256 is `2491dc0b2ba85f52be486b66389f8ac7f248aae061988caabe606d4abe37faaf`.

## Where to inspect

| Decision and reader coordinate | Incorporated result | Future software evidence |
| --- | --- | --- |
| DR-1 · [IV.1.2.3](../../../../../../continuum/application/data-object/b9891b88150840ada3daefdec6f26c35.md) and [IV.3.2.1.1](../../../../../../continuum/application/application-component/466ad8f75a954c0581b5bba090443849.md#calliope-audit-parcel) | Bounded reuse of InformationRepresentation in Calliope-Models. Preserve IU cardinality, immutability, identity and transformation provenance. | AC-1–2 cover subtype integrity, native bytes and historical resolution. |
| DR-1 · [IV.1.2.8](../../../../../../continuum/application/data-object/17b8c41c04234f4c834de1fa6fce4591.md) and [IV.1.2.9](../../../../../../continuum/application/data-object/fe1004a41192482bbf2bc1e2d2e505eb.md) | AuditParcelContent extends that structure with the payload checksum. AuditParcel has exactly seven attributes. The original capture and Kleio establishment remain distinct. | AC-1–2 and AC-7 check identity, routing, replay, times and evidence integrity. |
| DR-1–2 · [IV.3.10.1.1](../../../../../../continuum/application/application-component/fefda110e2274884ad58906733606efd.md#kleio-agent-contract) | Three overload pairs, per-instance policy, priority fallback and explicit override, inclusive resolution threshold, filtered optional no-op and dispatch. Governed mandatory capture prevails and always requires Themis. Instructions stay outside the parcel. | AC-3–5 cover the [25 comparisons](../bl-0015-architecture-review.md#instructions), both override directions, mandatory denial and bounded dispatch. |
| DR-2–3 · [Kleio authority and evidence](../../../../../../continuum/application/application-component/fefda110e2274884ad58906733606efd.md#kleio-point-in-time) | Distinguish any audited identity, authenticated origin and capture authority. FHIR R5 AuditEvent attests to point-in-time capture. Preserve the native assertion without domain interpretation. | AC-5–7 check trusted IU and IU-less facts, truthful capture, independent retrieval history and exact durable confirmation. |
| DR-4 · [IV.3.15.1.1](../../../../../../continuum/application/application-component/899d34ec491948b68aad09e507dea6d1.md#themis-kleio-reconciliation) | Kleio verifies and establishes evidence. Themis Central reconciles its pending operations and applies eligibility. Kybernetes alone clears operational causes. | AC-8–11 require exact receipts, protected source attribution, idempotent reconciliation and separate recovery and permission evidence. |
| DR-5 · [Supporting review](../bl-0015-architecture-review.md#mapping) | Acceptance covers the disclosed preparation evidence only. | AC-12–13 remain open in full. |

[Draft 004](../../before/review-inputs/DRP-Kleio-Audit-Agent-and-Satellite.Draft.000.004.md)
remains unchanged. Sections 1 and 12 supply context and references. Sections
2–8 inform the six definitions above within the decisions. The [eight refinements](../../before/ai-agent-tasks/20261217T041148Z-bl-0015-agent-instructions.md)
control §§4–5. Section 9 retains the independent work and audit outcomes of
1.1.29. Sections 10–11 inform planning subject to DR-2–4 and the qualifications
below. No new service, transport, domain taxonomy, generic model, deployment
boundary or change to the Principles follows.

## Two checks on the qualifications

1. A component captures a configuration snapshot with no audited person or known
   domain action. Verify the producer, actual operation, obligation, authority and
   required facts. Record the capture and preserve the snapshot as supplied.
   A missing inapplicable human identity is harmless. Missing required source
   evidence prevents confirmation. Do not infer a configuration update.
2. Themis commits a revision and loses the Bootstrap receipt. A later unrelated
   capture cannot qualify it. Themis Central must reconcile the exact assertion,
   occurrence, operation ID and revision with Kleio. Protected custody alone
   cannot advance eligibility. Recover the original event once, retain unverifiable
   sources, and treat operational clearance and the next grant separately.

## Readiness for the next decision

The authorised architectural questions are answered within the stated scope.
Inspect this exact result before confirming the HCRL. The two logical DataObjects
use local names under Reusable Information Concepts. Their formal canonical names
remain explicitly unresolved under [1.1.22 DR-4](../../../../../register/1.1.22/hcrl-1.1.22-001.complete.md#dr-4).
No Class, Topic, ownership edge or naming ancestry has been inferred.
[Projection comparison](projection-comparison.json) records the two added
references in existing catalogues and byte-preserved relationships and Views.
No workbench reorganisation or reader hierarchy redesign was undertaken.
No real Archi import, human inspection or whole-result acceptance is claimed.

**Software remains unassigned.** Confirm the governing architectural result
and software release classification before assigning the [reviewed scope](../../before/reviewed-for-incorporation/BacklogItem-0015-Kleio-Initial-Implementation.v000.001.md.txt)
as reconciled in BL-0015 revision 000.001 with the applicable BL-0014 work.
Software 0.0.2 retains its isolated synthetic engineering restrictions.
The boolean port, original journal and Echo admission reply cannot alone
fulfil the accepted evidence contract. Specify trusted source and vocabulary
bindings, subtype integrity, wire and checksum vectors, limits, exact database
time and receipt semantics, R5 field mapping, HA recovery, protected JVM,
WildFly and Python participation, and the maintained Kleio Test Plan.

K01 and K03 remain due before dependent use in 0.0.3. Preserve all other
first-reliance prerequisites including K10, K13 attribution from the first
run, K12 integrated verification, THEMIS-AUDIT-0003 and LOGGING-SYSTEM-0003.
No silent carry to 0.0.4. Preserve the integrated Paradeigma campaign before
0.0.5 and the later 0.0.7 viewer allocation. No software verification,
implementation acceptance or release authority follows from these results.

## Validation and limits

The [source correspondence](source-replay.json) gives the reviewed inputs,
patch, source paths and digests. Apply the patch against the stated HEAD in
an isolated copy with the retained inputs in their repository locations.
The [validation record](validation.json) identifies the commands and limits.
The [inventory](SHA256SUMS) uses repository-relative paths.

- Canonical coverage, Manifest freshness, navigation, naming qualifications,
  containment, six negative controls, offline XSD and Exchange references passed.
  The no-edit comparison used the candidate on both sides. It allocated no IDs.
- The reader, RAD sources and XML matched on regeneration and independent
  patch replay. The candidate passed 3,188 rendered local link checks and the
  DOM contract smoke test. The first isolated harness omitted some referenced
  design files. The successful replay used actual target files and retained
  provenance with the same relative output destinations.
- The [first render](../first-render.tar.gz) is superseded inspection evidence.
  The long component reference overlapped a table cell. Marking the two type
  names as inline code allowed the renderer to break them across lines.
  The corrected PDF has 2,114 pages. Inspect PDF pages 1,639–1,640 for the
  model, 1,661–1,662 for the Agent and capture semantics, and 1,695 for
  Themis. Sampled the corrected table and Agent page visually. The final
  build retains 32 overfull box warnings in existing text.
- The first combined test run timed out after 420 seconds. The original
  population expectation was 6,563. Two reader fixtures omitted the maintained
  legacy history index. A historical Capability test selected the Patient
  stakeholder and observed the inverse lineage diagnostic first. A narrative
  fixture still expected an empty Technology part. The corrected fixtures keep
  the rejection assertions and check the two accepted 1.1.24 technologies.
  No production code or validation rule changed.
  **All 105 tooling tests passed across bounded groups**, including all six
  tests in the corrected RAD rerun. The early failed runs remain recorded.
  Software tests require their own assignment and integrated candidate.
