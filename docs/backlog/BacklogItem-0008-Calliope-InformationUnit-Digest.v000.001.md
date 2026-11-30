<!-- Copyright (c) 2026 Mark Hunter. SPDX-License-Identifier: GPL-3.0-or-later -->

# Backlog Item: BL-0008 — Calliope InformationUnit Digest

**Backlog Item ID** · BL-0008

**Backlog Item Revision** · 000.001

## Overview

### High-Level Synopsis of Effort

Expose selected information characteristics directly on a Calliope InformationUnit (IU).

### High-Level Synopsis of Activities

Add immutable Digest construction, snapshot integration and an initial ingress-interface vocabulary entry. Verify and document the model for review.

### High-Level Synopsis of Outcome

Calliope consumers can read an IU's supplied characteristics without reading its Content or following provenance links.

### High-Level Synopsis of Acceptance Criteria

Tests establish safe construction and access, Topic fidelity, snapshot equality, and compatibility with accepted IU revision and derivation contracts.

## Context

This revision records the work specification in the [issued BL-0008 assignment][task]. The accepted [Pragma/Deltion increment][pragma] and [Calliope refactor][refactor] must be checked into the development baseline before implementation. The target is the `0.1.0-SNAPSHOT` development line under Architecture `1.1.26`.

Subscription matching, Praxis forwarding, TopicMask semantics, ingress-adapter population and unrelated model refactoring are outside this increment. Later rules for Digest modification and minimum-metadata inheritance remain architectural review matters.

## Associated Requirements

- The [accepted IU implementation decisions][iu] govern identity, immutable snapshots, revision and successor derivation. The [Continuum IU Class][iu-class] retains the governed information boundary and direct access to selected characteristics via stable Feature-owned interfaces.
- The [accepted Topic design][topic] distinguishes qualified identity and version data from the raw `getName()` designation.
- The [Pragma publication/subscription proposal][subscription] and [Undertaking and Execution Framework proposal][framework] give downstream context for R1/R2 selection. Their unadjudicated proposals retain their pending standing.

## Expected / Associated Activity

Implement a top-level `Map<Topic, Topic>` in Calliope, add `InformationUnitDigestEntryNames`, integrate construction and existing snapshot operations, and document the chosen representation and failure behavior. Exercise focused and integrated verification and prepare a pending software HCRL with exact candidate evidence and open decisions.

## Expected Outcomes

Callers can supply or omit a Digest, read it as an immutable map, and include the standard `Harmonia.Ingress.Interface` entry using the existing Topic designation. The snapshot retains its UUID and governed lifecycle semantics. The review documents the behavior exercised by the candidate and the policy questions still requiring adjudication.

## Acceptance Criteria

| Criterion | Observable result | Verification / expected evidence |
| --- | --- | --- |
| AC-1 — Construction and access | Digest is top-level, optional, extensible and immutable. Each qualified key maps to one non-null Topic. | Test the default and explicit empty cases, extension keys, detached input, immutable access and rejected null inputs. |
| AC-2 — Standard vocabulary | `Harmonia.Ingress.Interface` is the sole standard entry. The ingress adapter supplies the Topic whose `getName()` yields the designation. | Test the standard key, versioned adapter Topic and designation projection. |
| AC-3 — Snapshot and lifecycle | Digest affects snapshot equality and hashing. Same-identity operations preserve it. Both successor operations have documented Digest behavior alongside existing lifecycle, authority, security and provenance rules. | Test equality and hash consistency, Topic fidelity, existing revision operations and both derivation paths. Record open modification and inheritance policy in HCRL. |
| AC-4 — Conformance and evidence | API documentation explains construction, failure handling and scope. The exact candidate and actual Maven verification are available for review. | Implementation Guide assessment, focused tests, reactor and architecture verification outcomes, and pending HCRL. |

[task]: ../../enterprise-architecture/design/evidence/software-0.1.0/014/before/ai-agent-tasks/20261130T030846Z-bl-0008-information-unit-digest-task.md
[pragma]: ../../enterprise-architecture/design/register/software-0.1.0/hcrl-software-0.1.0-012.complete.md
[refactor]: ../../enterprise-architecture/design/register/software-0.1.0/hcrl-software-0.1.0-013.complete.md
[iu]: ../../enterprise-architecture/design/register/software-0.1.0/hcrl-software-0.1.0-011.complete.md#design-decisions
[iu-class]: ../../enterprise-architecture/continuum/application/data-object/class/74ec609de1ae498fbf9d13e4ef8c6cbe.md#architectural-content
[topic]: ../../enterprise-architecture/design/offline-design/DRP-Topic-and-TopicMask.Final.003.md#3-topic-names-and-strict-canonical-parsing
[subscription]: ../../enterprise-architecture/design/offline-design/DRP-Pragma-Publication-and-Subscription.draft.000.003.md
[framework]: ../../enterprise-architecture/design/offline-design/DRP-Harmonia-Undertaking-and-Execution-Framework.Draft.000.009.md
