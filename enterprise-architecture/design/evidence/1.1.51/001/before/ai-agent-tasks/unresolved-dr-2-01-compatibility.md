<!-- Copyright (c) 2026 Mark Hunter. SPDX-License-Identifier: GPL-3.0-or-later -->

Task-Issued-At: UNRESOLVED

# Codex · Architecture 1.1.51/001 · Compatibility disposition

Solution Architect instruction for [DR-2.01](../../../../../review/1.1.51/hcrl-1.1.51-001.pending.md#dr-2-01). No attributable instruction-entry timestamp available. Preserve the unresolved time and filename prefix for DR-3 and recover the original event if evidence becomes available.

~~~~~
## Architecture 1.1.51/001 — DR-2.01 Solution Architect Decision

**ACCEPT WITH QUALIFICATIONS — Option A**, incorporating all twenty proposed qualifications and the following two additional qualifications.

### 21. Common UUID conversion capability

Establish a common, reusable UUID encoding and decoding capability within Calliope.

Distinguish:

- **Conversion mechanism:** Common, deterministic and reusable.
- **Representation policy:** Governed by the owning architectural component or applicable boundary contract.
- **UUID identity:** Native 128-bit UUID semantics.
- **Topic semantics:** Independent of UUID representation, conversion and equivalence.

Avoid independent implementations of UUID encoding and decoding within Kleio, Kybernetes, Mechane, InformationUnit reference implementations and other consumers.

A straightforward reusable Java utility capability is sufficient. Do not introduce a new architectural service, runtime component, configuration framework or representation registry.

Preserve the strict canonical encoding and decoding requirements established under DR-2.

### 22. Evidence-based historical compatibility obligations

Establish historical compatibility obligations where previously issued identifiers, persisted information, external contracts or continuing verification, recovery and preservation obligations demonstrably exist.

The existence of an earlier canonical description or superseded engineering implementation shall not, by itself, establish a permanent backward-compatibility obligation.

Specifically investigate whether the historically specified compressed hexadecimal InformationUnit designation was implemented or issued.

Distinguish:

- Historically specified representations.
- Historically implemented representations.
- Historically issued identifiers.
- Representations subject to continuing contractual or preservation obligations.

Where a historical representation was specified but never implemented or issued, record the evidence supporting that finding and reconcile the canonical description accordingly.

Where historical usage cannot be established conclusively, preserve the uncertainty explicitly. Do not assume either historical usage or its absence.

Do not introduce speculative compatibility mechanisms or invent historical encoding algorithms.

### Governing position

Preserve actual historical identities and applicable continuing obligations.

Keep UUID representation conversion simple, reusable and independent of Topic semantics.

Preserve strict Topic equality, matching, hashing, ordering and hierarchy semantics without implicit normalisation, equivalence or aliasing.

### Consequential activities

Record the accepted decision and incorporate its qualifications into the proposed canonical amendments.

Establish the historical representation findings required to inform DR-2.02, including the distinction between the canonical InformationUnit designation and the existing InformationUnit.getName() implementation projection.

### Authority boundary

This direction authorises decision recording, bounded historical compatibility investigation and consequential proposal preparation only.

Producer activation, migration, transition sequencing and rollback remain subject to DR-2.02.

No normative application, implementation, identifier rewriting, data migration, release allocation, publication, Git operations or formal HCRL closure are authorised.

Record DR-2.01 and present DR-2.02 — Transition — for Solution Architect adjudication.
~~~~~
