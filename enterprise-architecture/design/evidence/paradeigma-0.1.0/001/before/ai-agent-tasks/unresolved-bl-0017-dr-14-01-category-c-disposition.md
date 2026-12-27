<!-- Copyright (c) 2026 Mark Hunter. SPDX-License-Identifier: GPL-3.0-or-later -->

Task-Issued-At: UNRESOLVED

# Codex · BL-0017 · paradeigma-0.1.0/001 · DR-14.01 consequential disposition

Solution Architect direction for [DR-14.01](../../../../../review/paradeigma-0.1.0/hcrl-paradeigma-0.1.0-001.pending.md#dr-14-01) under the [planning exception](unresolved-bl-0017-establishment.md). Instruction-entry timestamp and filename prefix remain unresolved under DR-15.

~~~~~
## DR-14.01 — Consequential Investigation Disposition

**ACCEPT WITH QUALIFICATIONS.**

Accept the Category C Feasibility Assessment and retain Category C within Paradeigma 0.1.0 using the proposed Docker network disconnection and reattachment mechanism.

Retain all twelve previously accepted DR-14.01 qualifications, subject to the following amendments.

### 13. Category C verification schedule

Replace the provisional complete-unavailability duration `H` with the existing observation window `W`, as defined under DR-14.

| Phase | Duration |
| --- | --- |
| Normal operation | W |
| Disconnection and independent confirmation | D |
| Confirmed complete unavailability | W |
| Restoration and independent confirmation | R |
| Autonomous recovery observation | At least W |

The nominal live observation budget is therefore **3W + D + R**.

Establish bounded disconnection and restoration allowances before execution.

Commence the complete-unavailability observation window only after independent confirmation of the required operational context.

Do not shorten the observation window based on early completion of functional workload coverage.

Preserve autonomous workload generation, supervision, management communications and evidence collection throughout the interruption.

The observation window establishes no production recovery-time or availability requirement.

### 14. Architectural network isolation

Establish the separation of the Mesh Communications Network and Test Management Network as an explicit deployment requirement applicable throughout all operational circumstances.

Mesh communications shall never use the Test Management Network.

The Test Management Network shall not provide alternative transport for Mesh functional communications, discovery, registration, Heartbeat or recovery activities.

Verify this separation during normal operation, infrastructure interruption, complete Mesh unavailability and restoration.

### 15. Integrated feasibility verification

Accept the proposed Docker mechanism as the engineering planning basis.

Retain integrated feasibility demonstration as an outstanding implementation and verification obligation, including:

- Process and runtime identity continuity.
- Network attachment, addressing and alias restoration.
- Effective network and routing isolation.
- Independent confirmation of complete communications unavailability.
- Controlled handling of partial disconnection and restoration.
- Autonomous production recovery without Conductor assistance.

Do not treat technical feasibility as demonstrated integrated correctness.

Should implementation or verification identify a genuine blocker, return the matter for Solution Architect adjudication.

### Consequential planning

Update the applicable Backlog, High-Level Design, Implementation Plan, Test Plan and acceptance correspondence.

Preserve all 9,843 registered Test Vectors, including the 1,621 complete-unavailability vectors.

Retain the existing Category A and Category B verification schedules unchanged.

Category C shall remain a separately controlled verification run.

Preserve all outstanding production engineering dependencies, dependency replacement controls and execution and acceptance gates.

This direction authorises decision recording and consequential planning amendments only.

No live execution, production implementation, normative architecture application, dependency replacement, release acceptance or Git operations are authorised.

Record the disposition and present the next outstanding Design Decision, or the consolidated planning readiness assessment if no further decisions remain.
~~~~~
