Task-Issued-At: UNRESOLVED

Event source: Instruction-entry timestamp unavailable; SA treatment required

<!-- Copyright (c) 2026 Mark Hunter. SPDX-License-Identifier: GPL-3.0-or-later -->

# Codex reconciliation Task · BL-0016 000.004

Mark Hunter, Solution Architect, issued this single instruction across pending software-0.0.4/001
and the separate Architecture impact review from 1.1.50. Base `7b5073e505461dc4eb7ab3a1b560ed18fd5da037`
with working Increment 1 acceptance and prepared 2A Task. The issuance time and filename prefix
remain unresolved for Solution Architect treatment before closure. This is not Junie issuance.

## Operative instruction

# BL-0016 Increment 2A — Final Engineering Decision Reconciliation

The Solution Architect has resolved the outstanding engineering decisions associated with the prepared Junie Increment 2A implementation Task.

## 1. Package allocations

Under `net.fhirfactory.harmonia`:

- `frameworks.concurrent`: ProtectedResource and ProtectedResourceTimeoutException.
- `model.operations`: OperationalState, OperationalStatusEnum and heartbeat model.
- `model.configuration`: ConfigurationObject.

## 2. General Topic modelling principle

Topic is the common identification type.

The attribute name establishes the semantic role of a Topic, including concept, instance, role and other identification purposes.

RDN composition establishes identifying context and granularity.

An instance Topic may incorporate elements of a concept Topic and additional contextual RDNs, including Site, Platform and instance UUID.

Do not prescribe a universal RDN composition or ordering.

Do not introduce specialised Topic subclasses, compound identifier classes or supplementary identifier attributes merely to represent semantic roles already expressible through Topic.

TopicMask remains the associated matching mechanism.

Capture this general principle in the Implementation Guide and reconcile applicable architectural documentation.

## 3. Compact UUID representation

Adopt URL-safe Base64 without padding as the compact textual representation of UUID values in Topic RDNs.

- Preserve all 128 bits.
- Produce exactly 22 characters.
- Ensure deterministic, reversible and lossless conversion.
- Preserve case sensitivity.
- Use canonical encoding and validate canonical representation during decoding.
- Retain UUID as the native Java type wherever appropriate.
- Keep Topic independent of UUID encoding semantics.

Verify existing Topic construction, name generation, equality and TopicMask matching for compatibility with case-sensitive Base64 values.

Do not migrate existing identifiers or silently expand Increment 2A implementation scope. Identify any required corrective work or utility implementation requiring separate approval.

## 4. Heartbeat identification

Use Topic directly as the heartbeat identifier.

Do not introduce HeartbeatIdentifier or a supplementary activity UUID attribute.

The owning component supplies the appropriate Topic. The generic heartbeat model does not interpret its internal structure.

## 5. Heartbeat duration constraints

Both durations are mandatory.

- minWaitForNext must be non-negative.
- maxWaitForNext must be strictly positive.
- minWaitForNext must not exceed maxWaitForNext.
- Equality is permitted.

These durations represent the lower and upper timing bounds of the heartbeat cycle.

## 6. Heartbeat mutability and snapshots

Heartbeat is mutable and protected externally by the owning component through ProtectedResource.

Do not introduce redundant internal locking.

HeartbeatSnapshot is detached and immutable, containing the Topic identifier, durations, timestamps, status and awaitingResponse flag.

Exclude challenge and response values from snapshots and diagnostic rendering.

Preserve all previously accepted heartbeat data semantics.

## 7. Reconciliation and deliverables

Reconcile the prepared Junie Increment 2A Task, Design Note, applicable Test Plan vectors, pending software HCRL and governing documentation with these decisions.

Preserve historical artefacts and apply the governing revision and provenance conventions.

Distinguish engineering decision closure from any change requiring formal architecture change management.

Identify any consequential changes to acceptance criteria or verification populations.

Do not reopen unrelated decisions.

Return the reconciled implementation Task for explicit Solution Architect issuance approval.

## 8. Constraints

- No production code or test implementation.
- No automatic expansion of Increment 2A scope.
- No migration of existing identifiers.
- No software acceptance or release closure.
- No Git staging, commit, push, merge, tag or branch transition.
- No fabricated provenance timestamps.
- No commencement of Increment 2A or subsequent increments.

KISS. Perform only the reconciliation necessary to establish a coherent and issuable implementation Task.
