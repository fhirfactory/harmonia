<!-- Copyright (c) 2026 Mark Hunter. SPDX-License-Identifier: GPL-3.0-or-later -->

# Kleio Test Plan proposal · software-0.0.3/001

Report-Produced-At · 2026-12-17T06:54:12Z (Codex system UTC clock at completed Report emission)

[Task and follow-up](../../before/ai-agent-tasks/unresolved-kleio-test-plan-task.md) · BL-0015 revision 000.001, SHA-256 `498dd97ee68da14239cf23c7ac8697f70d7798b00ebd41138f922371ded2c204`. The Task entry times and filename prefix remain unresolved for Solution Architect treatment before closure.

## Result for review

Prepared [Kleio 000.001](../../../../../../testing/plans/kleio-test-plan.md) including the AC-1–13 matrix and added the proposed subsystem link under [System 000.002](../../../../../../testing/plans/system-test-plan.md) per BL-0015 activity 1. No change to System scheduling or case ownership. Respective SHA-256 values at review were `f1a0ca00ddd15b850fd58fc7a9deabac9fe34564e5c113ea139d115ae203b1d5` and `73f79dffa5a0d180955725cca1c3a927be3c877621fd58b704acd72fbfb716c9`.

The originating working tree already contained the 1.1.43 transition and backlog item over the Task base. Used the completed 1.1.43/001 DR-1–4 and canonical contracts with their qualifications. Proportionate review found no proposed change of architectural meaning. AX-07 requires actual authority checks, AX-08 separates evidence from diagnostics, AX-10 requires distributed failure observations and AX-15 preserves uncertain outcomes. AX-17 leaves unsupported bindings and prerequisites open. No digest algorithm, new permission vocabulary, deployment boundary or recovery authority allocated.

Reviewed Echo EventDeliveryServiceTest, JGroupsLogCentralReceiverTest and LogCentralPostgreSQLHaLiveIT for controlled contention, protected correlation and replicated database observations. The plan adds independent durable confirmation and writer verification. Retained K01/K03 before reliance, K10 before dependent use, K12/K13 and both deployed 0.0.3 witnesses. The maintained Paradeigma gate remains due separately.

## Verification and limits

PASS for document structure by local Python checks of 21 case definitions, 279 unique full vector IDs, case correspondence in 13 matrix rows, maintained-plan collisions, six invocation rows, all 25 distinct threshold pairs and expected comparisons, 29 reference definitions and linked destinations, internal case anchors and System backlink. These checks establish specification coverage only.

No implementation or runtime tests performed. Exact runtime limits, mapping, interoperability and live environment evidence remain for the software assignment. No HCRL, release, publication or Git mutation. No Git commands after the evidence-boundary instruction. Proposal awaits Solution Architect review.
