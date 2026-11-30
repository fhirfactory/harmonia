<!-- Copyright (c) 2026 Mark Hunter. SPDX-License-Identifier: GPL-3.0-or-later -->

# Backlog Item: 0006 — Calliope Deltion and Pragma

**Backlog Item ID:** 0006

**Backlog Item Revision:** 000.001

**Standing:** Work specification for the separately authorised Calliope
implementation. The Solution Architect accepted Draft.000.003 with the
`PragmaAssembly.assemble()` amendment. [Decision and scope][decision]

## Overview

### High-Level Synopsis of Effort

Implement the Calliope model for a generic operational Deltion and the immutable
originating Pragma that composes it.

### High-Level Synopsis of Activities

Implement the two reference values, metadata and Deltion/Pragma models, validating
assembly, canonical role attributes and the unit tests specified by the design.

### High-Level Synopsis of Outcome

Calliope can assemble and reconstitute valid detached objects. Pragma exposes
typed read-only properties. Validated same-identity transitions preserve those
properties and apply governed metadata rules.

### High-Level Synopsis of Acceptance Criteria

Independent fixtures verify reference and Topic fidelity, construction,
reconstitution, immutability, metadata transitions and safe rejection. Run the
Calliope suite with Java 21 and report the actual coverage and results.

## Context

Use Architecture `1.1.26` and the `0.1.0-SNAPSHOT` development line on
`feature/BL-0006-Calliope-Pragma`. The preceding accepted development increment
is BL-0005 InformationUnit, registered as software HCRL 011. Draft.000.003 and the
recorded naming amendment supply the implementation contract. [Architecture baseline][baseline] · [Accepted development predecessor][predecessor] · [Accepted design][design] · [Implementation task][task]

Scope covers the model, its tests and the naming correction in the design
documentation. Managed cache APIs, distributed registration and lifecycle,
transaction-control implementation or coordination, authoritative persistence,
Themis runtime enforcement, workflow and Pragmatosis execution, and Petasos
publication or subscription belong to their respective runtime work. The
deployed role vocabulary and runtime attribution and resolution decisions retain
the standing stated in the design. [Scope and qualifications][qualifications]

## Associated Requirements

| Authority | Application to this item |
| --- | --- |
| [Accepted model design and naming amendment][decision] | Deltion is generic. Pragma composes Deltion, preserves a distinct undertaking Topic, and uses an immutable producing-component reference and exact-revision IU reference. The accepted Deltion transaction-control design stays with the runtime scope. |
| [Architectural Axioms][axioms] | AX-04, AX-05, AX-07 and AX-12 anchor the model and managed/runtime boundaries. AX-14 and AX-15 preserve the separate role, concept, identity, revision and failure meanings. AX-17 preserves outstanding implementation qualifications. |
| [Accepted IU revision semantics][iu-revision] and [accepted Calliope Naming semantics][naming] | Use an established positive Managed Revision with the IU UUID and complete IU Topic. Use the existing versioned Topic representation and comparer inputs. |
| [Implementation Guide][guide] | Provide defensive validation, understandable model documentation and unhappy-path tests. |

## Expected / Associated Activity

- Implement `SoftwareComponentInstanceReference`, `InformationUnitReference`,
  `ActivityMetadata`, `DeltionMetadata`, `Deltion`, `Pragma` and
  `PragmaAssembly` within Calliope. Reuse the existing metadata and Naming APIs.
- Apply the accepted three-key representation, strict encoding and decoding, and
  the `assemble()`, restore, projection and transition validation contracts.
- Implement the design's unit-test criteria, update the accepted draft to reflect
  the naming amendment, and report observable results for independent review.
  [Assembly contract][assembly] · [Design acceptance criteria][criteria]

## Expected Outcomes

A documented and independently testable Deltion/Pragma model, a Java 21 Calliope
verification result and an implementation report for pending HCRL review.
Application authority, managed access and durable state continue to follow their
own runtime contracts.

## Acceptance Criteria

| Criterion | Observable result | Verification / expected evidence |
| --- | --- | --- |
| AC-1 — Model and identity | Pragma has the four agreed accessors. UUIDs identify occurrences, and the operational role and undertaking concept preserve separate complete Topics. Both references preserve their fields, provide the expected qualified name and compare complete versioned Topic data. | Test independent component, IU and Pragma fixtures, including version-only differences and two Pragma UUIDs for otherwise identical work. |
| AC-2 — Canonical assembly and restore | The three keys `concept`, `whereFrom` and `input` round-trip exactly. `assemble()` creates a complete detached representation and restore preserves the stored UUID. Malformed, ambiguous and noncanonical input rejects with safe structured diagnostics. | Test independent canonical fixtures, invalid input and stored data, Topic delimiter cases and Managed Revision boundaries. Verify that rejection exposes no partial facade. |
| AC-3 — Immutability and metadata | A candidate with changed Pragma properties under the same identity is rejected as a whole. Valid metadata replacements preserve the four properties. The model exposes immutable values and severs mutable input aliases. | Exercise the allowed and rejected transitions, version-only edits, revision preservation, metadata reuse and defensive copies in Draft.000.003 §7. |
| AC-4 — Scope and verification | Calliope has no dependencies on Mneme, Mnemosyne, Infinispan or workflow components. The model has no managed registration or persistence responsibility. The amended documentation and report match the implemented public contract. | Inspect the package and dependency delta. Run the complete Calliope suite on Java 21, including the existing tests, and report counts, failures, errors, skips and outstanding checks. Record applicable solution-wide evidence separately under the Software Development Praxis. [Software Development Praxis §6][software-praxis] |

[decision]: ../../enterprise-architecture/design/review/software-0.1.0/hcrl-software-0.1.0-012.pending.md#dr-1
[baseline]: ../../enterprise-architecture/design/register/1.1.26/hcrl-1.1.26-001.complete.md
[predecessor]: ../../enterprise-architecture/design/register/software-0.1.0/hcrl-software-0.1.0-011.complete.md
[design]: ../../enterprise-architecture/design/offline-design/DRP-Calliope-Pragma-Information-Model.Draft.000.003.md
[task]: ../../enterprise-architecture/design/evidence/software-0.1.0/012/before/ai-agent-tasks/20261129T213105Z-bl-0006-calliope-deltion-pragma-implementation-task.md
[qualifications]: ../../enterprise-architecture/design/offline-design/DRP-Calliope-Pragma-Information-Model.Draft.000.003.md#8-implementation-qualifications-and-outstanding-decisions
[axioms]: ../../enterprise-architecture/governance/architectural-axioms.md
[iu-revision]: ../../enterprise-architecture/design/register/1.1.25/hcrl-1.1.25-001.complete.md#dr-4
[naming]: ../../enterprise-architecture/design/offline-design/DRP-Topic-and-TopicMask.Final.003.md#1-topic-identity-and-structure
[guide]: ../implementation/Harmonia-Implementation-Guide-Philosophy.md
[assembly]: ../../enterprise-architecture/design/offline-design/DRP-Calliope-Pragma-Information-Model.Draft.000.003.md#5-validating-assembly-and-reconstitution
[criteria]: ../../enterprise-architecture/design/offline-design/DRP-Calliope-Pragma-Information-Model.Draft.000.003.md#7-unit-test-acceptance-criteria
[software-praxis]: ../../enterprise-architecture/governance/software-development-praxis.md#6-solution-wide-candidate-submission-and-evidence
