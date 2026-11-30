Task-Issued-At: 2026-11-30T03:08:46.164Z

Event source: Codex interaction response_item timestamp for the user message containing the operative BL-0008 assignment

<!-- Copyright (c) 2026 Mark Hunter. SPDX-License-Identifier: GPL-3.0-or-later -->

# BL-0008 InformationUnit Digest implementation assignment

**Issued by** · User in the Harmonia Codex interaction

**Assigned to** · Codex

**Backlog** · [BL-0008 revision 000.001](../../../../../../../docs/backlog/BacklogItem-0008-Calliope-InformationUnit-Digest.v000.001.md), recorded from this assignment because no repository item existed at issuance.

**Review** · Software development target `software-0.1.0`, iteration 014, on the `0.1.0-SNAPSHOT` line.

**Originating source** · Clean `mainline` at `1eaac7979bb7e0e41b6b731c4527a7fd358065e8`, tree `9ab957315a48719c63588bb8098bfd4546c76652`. [HCRL 012](../../../../../register/software-0.1.0/hcrl-software-0.1.0-012.complete.md) records the accepted Pragma/Deltion prerequisite. [HCRL 013](../../../../../register/software-0.1.0/hcrl-software-0.1.0-013.complete.md) records the immediate accepted development increment. Both closure and implementation commits are ancestors of the originating source under Architecture 1.1.26.

## Operative instruction (verbatim)

```
# Codex Task — BL-0008: Calliope InformationUnit Digest

## Goal

Extend the Calliope `InformationUnit` model with an immutable, extensible `Digest` containing selected, readily accessible information characteristics.

The Digest will support lightweight information selection, particularly Pragma subscription matching and Praxis forwarding in Harmonia R1/R2.

## Expected Outcome

An implemented, tested and documented `InformationUnit.Digest` capability consistent with the accepted InformationUnit architecture.

The implementation shall include:

1. A new top-level `InformationUnit.Digest` attribute represented as `Map<Topic, Topic>`.
2. Immutable Digest storage and access.
3. Support for an empty Digest.
4. A new `InformationUnitDigestEntryNames` enum defining standard Digest entry names.
5. The initial standard entry `Harmonia.Ingress.Interface`, whose value is the `Topic.getName()` designation derived from the ingress adapter.
6. Integration with InformationUnit construction, revision and derivation, without violating established lifecycle and immutability rules.
7. Unit tests and explanatory documentation.

## Context

**Prerequisite:** Begin implementation only after the preceding Pragma/Deltion work has been accepted and checked into the appropriate repository baseline. Verify that baseline before modifying code.

Relevant architectural context:

- Harmonia Architecture baseline 1.1.26 and subsequent accepted decisions.
- Software release 0.1.0.
- Accepted Calliope InformationUnit design and implementation.
- Current Topic and TopicMask contracts.
- `DRP-Pragma-Publication-and-Subscription.draft.000.003.md` and subsequent applicable Undertaking and Execution Framework decisions.
- `docs/implementation/Harmonia-Implementation-Guide-Philosophy.md` (verify current path).

The Digest is an InformationUnit capability, not a subscription-specific data structure.

It provides selected characteristics without requiring consumers to inspect InformationUnit Content or traverse provenance relationships.

## Constraints

### Information model

- Preserve the existing InformationUnit UUID identity model.
- Preserve immutable InformationUnit snapshot behaviour.
- Digest is a top-level attribute, not a member of InformationMetadata or InformationRepresentation.
- Digest entries have exactly one Topic value for each Topic key.
- Neither keys nor values may be null.
- An empty Digest is valid.
- Do not restrict Digest keys to the standard enum; extensibility is intentional.
- Preserve the existing Topic identity, equality and version semantics.

### Standard Digest vocabulary

Introduce `InformationUnitDigestEntryNames` in the appropriate Calliope valueset package.

Its first recognised entry represents:

`Harmonia.Ingress.Interface`

The corresponding Digest value identifies the Harmonia ingress interface using the ingress adapter's `Topic.getName()` designation.

Reconcile the exact representation of this designation with the existing Topic model. Do not introduce a competing naming convention.

Do not invent additional standard Digest entries.

### Lifecycle and derivation

Ensure that Digest participates appropriately in:

- InformationUnit construction and validation.
- Snapshot equality and hashing.
- Existing same-identity revision operations.
- `deriveSuccessorAsClone()`.
- `deriveSuccessorWithMinimumMetadata()`.

Preserve accepted lifecycle, provenance, security and authority invariants.

**Design qualification:** The precise rules for subsequent Digest modification and inheritance during minimum-metadata derivation have not yet been explicitly adjudicated. Identify any architectural choice required here rather than silently establishing a new governance rule.

### Scope exclusions

Do not implement or modify:

- `PragmaSubscription` or `SubscriptionMask`.
- Petasos subscription matching.
- Praxis forwarding.
- TopicMask matching semantics.
- Automated Digest extraction or population by ingress adapters.
- Unrelated InformationUnit or Deltion refactoring.

## Authorised Activity / Scope

1. Inspect the current accepted InformationUnit, Topic and associated datatype implementations.
2. Implement the Digest capability within Calliope.
3. Add the standard Digest entry-name vocabulary.
4. Integrate Digest into the relevant builders and immutable snapshot operations.
5. Add tests covering normal and unhappy-path behaviour, including immutability, invalid input, equality, revision and derivation.
6. Update relevant API documentation.
7. Verify the applicable Maven build and tests.
8. Prepare the implementation evidence and pending HCRL using current repository governance.

Do not commit, push or declare acceptance without explicit authorisation.

## Report

Provide a concise implementation report covering:

- Files changed and implementation decisions.
- Digest construction and immutability behaviour.
- Revision and derivation treatment.
- Standard Digest vocabulary implementation.
- Tests executed and results.
- Any unresolved architectural questions.
- Pending HCRL reference.

### Implementation Guide Conformance

Explicitly assess conformance with `Harmonia-Implementation-Guide-Philosophy.md`, including:

1. Functional correctness and supporting test evidence.
2. Defensive programming, negative tests and meaningful failure handling under the 95/5 philosophy.
3. Educational class/method documentation and clarity.
4. Conformance with architecture and security boundaries.
5. Untested scenarios, limitations and exceptions.

Provide concrete evidence rather than a generic PASS statement.

**Completion condition:** Deliver a reviewable BL-0008 implementation candidate, test evidence and pending governance records for Solution Architect assessment. Do not self-accept the backlog item.
```
