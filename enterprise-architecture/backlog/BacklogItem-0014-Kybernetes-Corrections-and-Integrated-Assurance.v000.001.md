<!-- Copyright (c) 2026 Mark Hunter. SPDX-License-Identifier: GPL-3.0-or-later -->

# Backlog Item: BL-0014 — Kybernetes corrections and integrated assurance

**Backlog Item ID:** BL-0014

**Backlog Item Revision:** 000.001

## Overview

### High-Level Synopsis of Effort

Address the outstanding risks of restricted software-0.0.2 through the 0.0.4 gate.

### High-Level Synopsis of Activities

Correct unsafe paths before use, run negative controls and repeat the witnesses in maintained Paradeigma.

### High-Level Synopsis of Outcome

Demonstrate current authority, safe restriction and verified recovery during real information transactions.

### High-Level Synopsis of Acceptance Criteria

Supply exact-source evidence for each register row and every applicable case and vector. Escalate gaps individually.

## Context

[DR-9–11](../design/register/software-0.0.2/hcrl-software-0.0.2-001.complete.md#dr-9) preserve the restrictions on
[BL-0013 revision 000.004](BacklogItem-0013-Kybernetes-Control-Plane-Initial-Implementation.v000.004.md).
All [K01–K13 owners, failure cases, AC references and required witnesses](../design/evidence/software-0.0.2/001/after/kybernetes-outstanding-issues.md)
apply in full. Implementation requires separate assignment. Preserve synthetic isolation and production independence from Paradeigma.

## Associated Requirements

[Architecture 1.1.42 DR-1–7](../design/register/1.1.42/hcrl-1.1.42-001.complete.md)
and software DR-1–8 continue to apply. Follow the [System Test Plan](../testing/plans/system-test-plan.md#integrated-paradeigma-gate)
and [Kybernetes 000.004](../testing/plans/kybernetes-test-plan.v000.004.md).

## Expected / Associated Activity

| Deadline | Owners and work |
| --- | --- |
| Every subsequent run from 0.0.3 | Release engineering applies K13. Bind commands, versions, full source and effective configuration inventories, environment, timing, fault and observed effects to each run. Exclude secrets and PHI. Review ownership, decomposition, Javadoc and unhappy paths with each correction. |
| During Kleio 0.0.3 before dependent use | Kybernetes, Kleio and Themis address K01 cause-specific capture through commit and K03 operation-specific host and Satellite permission. Exercise unrelated receipts, concurrent causes, denial, expiry and essential recovery. |
| Before first reliance and before the 0.0.4 campaign | Kybernetes and register collaborators address K02 halt convergence, K04 grant ordering, K05 activation, K06 registration, K07 HA writer exclusion, K08 functional supervision, K09 participant parity, K10 integrity handoff and K11 diagnostics and deployment. Analyse affected clients, consumers, configuration and fixtures and reconcile and test each affected dependency. |
| 0.0.3 and 0.0.4 submissions | Integration assurance runs K12 solution checks at both submissions. At 0.0.4 repeat K01–K11 and all CP-1–3 cases with the deployed System witnesses. |

## Expected Outcomes

Hosts withhold unsafe work, preserve durable authority and resume only after verified cause resolution and fresh permission.
The maintained staging solution can reproduce the observed effects and failures.

## Acceptance Criteria

1. For each K01–K11 row demonstrate every required result with positive and negative controls, including actual effects across restart, partition and rejoin where specified. Link the corrective source and affected consumers to the row, AC and vector evidence.
2. Meet K12 and K13 with complete inventories, component and integrated results, conformance review and distinctive failure, timeout and uncertainty records. Keep historical gaps visible.
3. Meet the System schedule including both predecessor cases and Kleio obligations. Record any missing prerequisite or unfulfilled outcome for explicit Solution Architect disposition before the applicable gate. A deferral supplies no passing result.
