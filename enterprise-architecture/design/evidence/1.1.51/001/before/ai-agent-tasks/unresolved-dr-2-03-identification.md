<!-- Copyright (c) 2026 Mark Hunter. SPDX-License-Identifier: GPL-3.0-or-later -->

Task-Issued-At: UNRESOLVED

# Architecture 1.1.51/001 · Solution Architect disposition

[DR-2.03](../../../../../review/1.1.51/hcrl-1.1.51-001.pending.md#dr-2-03). Preserve the unresolved instruction-entry event and filename prefix for recovery and explicit treatment under DR-3.

~~~~~
## Architecture 1.1.51/001 — DR-2.03 Solution Architect Decision

**ACCEPT WITH QUALIFICATIONS — Option A**, incorporating all eight proposed qualifications and the following additional qualifications.

Accept `Instance` as the terminal Topic qualifier containing the canonical unpadded Base64url UUID representation.

Explicitly supersede the universal fixed InformationUnit designation prospectively, subject to previously accepted historical compatibility obligations.

### 9. Default Concept derivation

Where no explicit Concept Topic is supplied during new object construction, derive the Concept Topic from the fully qualified name of the concrete model class.

Where an explicit Concept Topic is supplied, it takes precedence.

Establish a common, deterministic mapping from fully qualified class names to Concept Topics within Calliope, applicable to InformationUnit and Element.

The default derivation shall:

- Use the actual concrete model class, not a generated proxy class.
- Comply with existing Topic construction, qualifier and capacity constraints.
- Reserve sufficient Topic capacity for the appended `Instance` entry.
- Require no Concept registry, mandatory annotations or per-class naming configuration.

Present the proposed class-name-to-Topic mapping for Solution Architect review.

### 10. Identity establishment and reconstruction

Distinguish three construction contexts:

| Construction context | Identity establishment |
| --- | --- |
| New object without explicit Concept | Class-derived Concept Topic + newly generated UUID |
| New object with explicit Concept | Supplied Concept Topic + newly generated UUID |
| Reconstruction or revision | Preserve existing authoritative Id Topic |

Default Concept derivation applies exclusively when establishing a new identity.

Preserve existing Id Topics during deserialisation, persistence reconstruction and revision creation, irrespective of subsequent Java class renaming, package refactoring or implementation substitution.

The fully qualified class name is a default source of Concept information, not a permanent binding between object identity and its Java implementation.

Do not silently regenerate or replace established identities.

### 11. UUID representation clarification

The terminal `Instance` entry shall contain exactly 22 case-sensitive Base64url characters representing all 128 UUID bits.

Do not introduce an additional representation prefix, suffix, marker or padding.

The characters `-` and `_` are ordinary members of the Base64url alphabet.

Preserve all previously accepted canonical encoding and decoding requirements.

### Governing position

InformationUnit and Element share the following identification semantics:

```
Topic id;
List<String> alternateNames;
```

The Id Topic is authoritative.

The six established naming projections derive from that Topic.

Alternate names remain non-identifying.

Preserve the existing Topic and TopicMask semantics without amendment.

### Consequential activities

Record DR-2.03 and incorporate its accepted qualifications into the proposed canonical amendments and impact assessment.

Identify any remaining material architectural questions arising from default Concept derivation.

Subject to resolution of those questions, resume DR-2.02 — Transition — incorporating the accepted common identification contract.

### Authority boundary

This direction authorises decision recording, consequential architectural proposal preparation and impact assessment only.

No normative application, source-code modification, producer activation, identifier rewriting, migration, release allocation, publication, Git operations or formal HCRL closure are authorised.
~~~~~
