<!-- Copyright (c) 2026 Mark Hunter. SPDX-License-Identifier: GPL-3.0-or-later -->

# Backlog Item: BL-0018 — Governed release targets in evidence tooling

**Backlog Item ID:** BL-0018

**Backlog Item Revision:** 000.001

Proposed bounded engineering work. Await acceptance of the applicable [Architecture amendments](../design/review/1.1.52/hcrl-1.1.52-001.pending.md) and a separate explicit assignment before implementation.

## Overview

### High-Level Synopsis of Effort

Enable the existing evidence machinery to recognise Paradeigma independently of Architecture and Harmonia Software while retaining one common evidence process.

### High-Level Synopsis of Activities

Classify the exact target, check its permitted operations before processing, reuse the existing evidence operations and extend the current regression suite and operating instructions.

### High-Level Synopsis of Outcome

An operator can emit and check evidence for the intended stream without affecting the other streams or conferring release authority.

### High-Level Synopsis of Acceptance Criteria

Demonstrate equivalent common behaviour across three isolated targets, unchanged historical behaviour and safe rejection of every invalid or unsupported combination.

## Context

[Paradeigma DR-4](../design/review/paradeigma-0.1.0/hcrl-paradeigma-0.1.0-001.pending.md#dr-4) establishes the design direction. The current [evidence utility](../tooling/architecture_review_evidence.py) classifies numeric and software keys only. Its [tests](../tooling/tests/test_architecture_review_evidence.py) cover coexistence, event handling, iteration checks and Architecture-only preparation.

At assignment identify the accepted governance revision, exact source and test baseline, engineering target and iteration, permitted repository actions and required evidence. Reconcile changed inputs first. Neither the prospective Architecture review nor the limited Paradeigma planning exception grants execution authority.

## Associated Requirements

Apply the [Review Praxis](../governance/architecture-review-praxis.md), [Change Provenance](../governance/architecture-change-provenance.md), [Software Development Praxis](../governance/software-development-praxis.md) and the accepted successor provisions in force at assignment. AX-04 keeps policy with governance, AX-08 protects evidence attribution, AX-14 separates target kinds and AX-17 requires explicit authority. No new Continuum element is proposed.

## Expected / Associated Activity

1. Confine the change to the existing utility, its tests, CLI help and relevant [operating guidance](../tooling/README.md). Check direct callers for compatibility. Refer material scope changes for adjudication.
2. Use a closed enumeration and explicit capability associations. Retain the existing strict version grammar and full target key in each path. Preserve public entry points, argument conventions, result fields and exit statuses. No plugins, dynamic registration, external capability configuration or additional lifecycle framework.
3. Check target, iteration and requested capability before consequential processing or mutation. Keep the shared Task/Report, event, link, iteration and discovery mechanisms. Reject unsupported preparation before reading its input files. Never reinterpret an unrecognised target as another kind.

| Existing operation | Architecture | Harmonia Software | Paradeigma |
| --- | --- | --- | --- |
| Check an iteration, discover pending or complete HCRL, emit Task or Report | Allow | Allow | Allow |
| ArchiMate review preparation | Allow under existing controls | Reject | Reject |

Architecture release allocation and Continuum publication remain exclusively with their existing Architecture mechanisms. No new release commands, automatic acceptance, migrations, changes to publication guards or rewriting historical evidence.

## Expected Outcomes

A small extension of the current utility, updated guidance, focused tests and an attributable report of actual checks. Preserve previously established outcomes and the distinction between evidence presence, verification and acceptance.

## Acceptance Criteria

| Criterion | Observable result | Verification / expected evidence |
| --- | --- | --- |
| AC-1 | Three independent namespaces coexist at the same numeric version. | In disposable repositories exercise `1.2.3`, `software-1.2.3` and `paradeigma-1.2.3` at iteration `001`. Discover pending and completed records independently. Remove one stream's matching record and confirm neither sibling satisfies lookup. |
| AC-2 | Each stream retains common event and evidence semantics. | Round-trip Tasks and Reports through API and CLI. Check UTC conversion, fractional and offset events, filenames, relative links, exclusive creation, missing side, unresolved time, mismatched prefix and invalid role. Preserve PASS/0, FAIL/1 and UNRESOLVED/2 for the established CLI outcomes. |
| AC-3 | Invalid keys and iterations fail before mutation. | Include unknown and mixed prefixes, wrong case, leading zero, missing segment, extra suffix, traversal, iterations `000` and `01`, and inconsistent target and evidence paths. Compare before/after inventories and bytes. |
| AC-4 | Only Architecture permits preparation. | Retain existing successful preparation and overwrite controls. Exercise both implementation targets through API and CLI with unavailable input fixtures. Confirm rejection by target before input consumption, with no output. |
| AC-5 | Existing callers, history and release boundaries remain intact. | Run existing and expanded regression checks with bounded waits. Compare historical paths, record bytes, release authority and publication inventories. Check unchanged sibling iterations and no cross-stream writes. |
| AC-6 | The exact candidate is independently reviewable. | Record commands, scope, environment, outcomes, limitations and applicable integrated regression, conformance and isolation evidence. Disclose missing gates for Solution Architect treatment. |

No test execution or candidate acceptance is claimed by this item.
