<!-- Copyright (c) 2026 Mark Hunter. SPDX-License-Identifier: GPL-3.0-or-later -->

Task-Issued-At: UNRESOLVED

# Architecture 1.1.51/001 · Solution Architect follow-up to the Topic name inventory

[Pending review](../../../../../review/1.1.51/hcrl-1.1.51-001.pending.md#dr-2-03). The instruction-entry time and filename prefix remain unresolved for recovery and explicit treatment under DR-3.

~~~~~
## Architecture 1.1.51/001 — Consequential Identification and Naming Direction

The investigation into Topic naming projections has identified a required architectural clarification concerning the identification and naming of InformationUnit and Element.

### 1. Preserve Topic naming semantics

Retain the six established Topic naming projections without amendment:

- `getName()`
- `getFriendlyName()`
- `getDisplayName()`
- `getRelativeName()`
- `getCanonicalName()`
- `getCanonicalNameWithVersion()`

These are projections of a Topic, not independently maintained identities.

Topic remains independent of UUID encoding and conversion semantics.

### 2. Authoritative object identity

Establish the following common identification semantics for InformationUnit and Element:

```
Topic id;
List<String> alternateNames;
```

The `id` is the authoritative identity Topic, comprising:

- The Concept Topic.
- An appended terminal UUID entry containing the canonical unpadded Base64url representation of the object's UUID.

Preserve all 128 bits of the underlying UUID.

The authoritative identifier is the Topic itself, not any individual textual projection of that Topic.

### 3. Naming projections

Derive the six established naming projections through the object's Id Topic.

For example:

```
getId().getName()
getId().getFriendlyName()
getId().getDisplayName()
getId().getRelativeName()
getId().getCanonicalName()
getId().getCanonicalNameWithVersion()
```

Do not require every owning class to expose duplicate implementations of these six methods.

Do not independently construct or maintain a name that duplicates or conflicts with the Id Topic's naming projections.

### 4. Alternate names

InformationUnit and Element shall support zero or more alternate names through `List<String> alternateNames`.

Alternate names:

- Represent additional descriptive, business-context or externally supplied names.
- Are not required to be unique.
- Do not participate in identity equality.
- Do not establish implicit identity equivalence or Topic aliases.
- Remain distinct from the six derived Topic naming projections.

### 5. Common Calliope identification contract

Establish common identification and naming semantics within Calliope, applicable to both InformationUnit and Element.

Avoid independently defining equivalent identification contracts for the two object families.

Do not prematurely prescribe inheritance, composition, interface structure or a new class hierarchy. Assess the existing model and propose the simplest coherent implementation arrangement.

### 6. Architectural and implementation impact assessment

Assess the consequences of this direction across:

- The Architecture Continuum.
- Applicable HCRLs and historical Design Decisions.
- InformationUnit and its specialisations.
- Element and HCIM specialisations.
- InformationUnitReference and associated reference contracts.
- Existing naming accessors and their consumers.
- Persistence, interchange and lookup mechanisms.

Identify existing independently constructed names, including `InformationUnit.getName()`, and determine their actual usage and compatibility obligations.

Distinguish legitimate historical compatibility requirements from obsolete engineering conventions.

Do not assume that existing naming methods must be retained indefinitely.

### 7. Governance

Preserve all previously accepted DR-2 and DR-2.01 qualifications.

Prepare a consequential architectural proposal and impact assessment for Solution Architect review before proceeding with DR-2.02.

Determine whether the common identification contract requires an additional Design Decision within Architecture 1.1.51/001.

### Authority boundary

This direction authorises investigation, architectural proposal preparation and impact assessment only.

No source-code modification, normative application, identifier rewriting, migration, release allocation, publication, Git operations or formal HCRL closure are authorised.

Present the findings and proposed architectural treatment for Solution Architect adjudication.
~~~~~
