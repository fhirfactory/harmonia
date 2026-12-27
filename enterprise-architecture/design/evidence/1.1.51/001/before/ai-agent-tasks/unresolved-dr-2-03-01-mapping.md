<!-- Copyright (c) 2026 Mark Hunter. SPDX-License-Identifier: GPL-3.0-or-later -->

Task-Issued-At: UNRESOLVED

# Architecture 1.1.51/001 · Solution Architect disposition

[DR-2.03.01](../../../../../review/1.1.51/hcrl-1.1.51-001.pending.md#dr-2-03-01). Instruction-entry time unavailable. Preserve unresolved time and filename prefix for recovery and separate DR-3 treatment.

~~~~~
## Architecture 1.1.51/001 — DR-2.03.01 Solution Architect Decision

**ACCEPT WITH QUALIFICATIONS — Option A**, incorporating all three proposed qualifications and the following additional qualification.

### 4. Named enclosing classes

Where the concrete model class is a named nested class, represent each enclosing named class as a separate `Class` Topic entry, in declaration hierarchy order, followed by the concrete class entry.

For example:

```
Package=net.
Package=fhirfactory.
Package=harmonia.
Class=Observation.
Class=Component.
Instance=<uuid22>
```

Do not embed Java's binary-name `$` separator into the Concept as an additional naming convention.

Where reliable named-class derivation is unavailable, require an explicit Concept, consistent with qualification 1.

### Accepted mapping convention

Construct the default Concept Topic using:

1. One `Package` entry per Java package segment, in package hierarchy order.
2. One `Class` entry per enclosing named class, in declaration hierarchy order.
3. One terminal `Class` entry identifying the concrete model class.

Construct the authoritative Id Topic by appending the `Instance` entry containing the canonical 22-character unpadded Base64url UUID.

Repeated `Package` and `Class` qualifiers are intentional. Do not introduce numbered qualifiers.

Preserve case and validate complete Topic capacity before identity issuance.

### Governing position

This is a deterministic Topic construction convention, not a change to the Topic abstraction.

Preserve existing Topic, TopicMask, hierarchy, matching, equality and naming projection semantics without amendment.

Preserve all previously accepted DR-2, DR-2.01 and DR-2.03 qualifications, including explicit Concept precedence and preservation of established identities during reconstruction and revision.

### Consequential activities

Record DR-2.03.01 and incorporate the accepted mapping convention into the proposed canonical amendments and impact assessment.

Include verification obligations covering ordinary classes, named nested classes, explicit Concept precedence, capacity constraints and circumstances requiring explicit Concept provision.

Resume DR-2.02 — Transition — incorporating the complete accepted identification and naming contract.

### Authority boundary

This direction authorises decision recording and consequential architectural proposal preparation only.

No normative application, source-code modification, producer activation, identifier rewriting, migration, release allocation, publication, Git operations or formal HCRL closure are authorised.

Present DR-2.02 for Solution Architect adjudication.
~~~~~
