Task-Issued-At: UNRESOLVED

Event source: Instruction-entry timestamp unavailable; SA treatment required

<!-- Copyright (c) 2026 Mark Hunter. SPDX-License-Identifier: GPL-3.0-or-later -->

# Architecture 1.1.50/001 · Solution Architect adjudication and application

Mark Hunter to Codex · instruction-entry instant unavailable. No exception inherited.
[Reviewed files](../reviewed.sha256) use repository-root paths in [the preserved input archive](../reviewed.zip).
[Pending HCRL](../../../../../review/1.1.50/hcrl-1.1.50-001.pending.md).

## Issued wording

The Solution Architect has completed adjudication of Architecture HCRL 1.1.50/001.

Record ACCEPT for DR-1 through DR-9, including DR-6.01, DR-6.02 and DR-6.03.

Record ACCEPT WITH QUALIFICATION for DR-10 and DR-10.01. Each provenance exception applies independently and exclusively to its identified Task. Retain unresolved timestamps and filename prefixes without fabrication.

Record ACCEPT for DR-11, within its stated bounded minutiae scope.

Incorporate the following explicit adjudication refinements:

- DR-6.02: activityBlocking=true retains the logical concurrency slot during suspension. False releases it and requires reacquisition before continuation. Event-based suspension defaults to false. Both modes preserve the original method execution flow. Virtual-thread adoption remains conditional on actual WildFly managed execution and CDI verification.
- DR-6.03: event signalling is ProcessingPlant-scoped and wakes all currently registered waiters for the exact event Topic. Signals are neither persistent nor queued for future waiters. Prevent missed notifications between condition checking, enrolment and suspension. Activities recheck their functional conditions after waking. Repeated notifications may be coalesced. Termination cancels outstanding waits.
- DR-3: preserve serialised configuration application without holding shared resource locks across external waits.
- DR-2: Kybernetes registration generation is a control-plane mechanism, not an additional SoftwareComponent identity attribute.

Apply the accepted architectural changes, reconcile BL-0016 and its supporting engineering design and test plans, and perform the prescribed validation.

Preserve Increment 1, historical evidence, existing bounded exceptions, software predecessor obligations and unrelated working-tree/index contents.

Return the incorporated result for final Solution Architect confirmation under Review Praxis §6 before architecture publication and registration.

No software implementation, software release allocation or Git operations are authorised.
