<!-- Copyright (c) 2026 Mark Hunter. SPDX-License-Identifier: GPL-3.0-or-later -->

# BL-0017 000.002 · Consequences for subsequent plans

Review note only. Preserve both 000.001 plans. Await Solution Architect acceptance of the [High-Level Design](bl-0017-design.v000.002.md) and [Backlog Item](../backlog/BacklogItem-0017-Paradeigma-Mesh-Network-Test-Bed.v000.002.md) before finalising replacements. Record the exact accepted revision and any amendments in both.

## Implementation Plan

Retain the [layout, six increments, progression gates and risk assessment](bl-0017-implementation-plan.v000.001.md). Reconcile the following responsibilities in the corresponding increments.

| Increment | Required adjustment |
| --- | --- |
| 001 | Map deployment keys to SubsystemList, NodeList, Cluster columns and Bridge resources. Distinguish logical Nodes from processes, actual members and active crossings. Retain the [three configuration contracts](bl-0017-design.v000.001.md#three-input-contracts), validation, typed bindings, isolated rendering and drift checks. Reference IDs must survive input reordering. |
| 002 | Map every directed path to owned listeners, authenticated endpoints and crossings. Expose unsupported bindings explicitly. Carry DR-8 through DR-12 into affected readiness decisions. |
| 003 | Bind [seeded generation](bl-0017-design.v000.001.md#work-and-identity) and [shared evidence](bl-0017-design.v000.001.md#shared-evidence-contract) to qualified IDs and Test Points. Retain bounded pacing, independent operation and Parcel lineage, portable encoding, durable writer boundaries and DR-13 visibility limits. |
| 004 | Bind external control and [recovery safeguards](bl-0017-design.v000.001.md#fault-and-recovery-contract) to named resources, scoped commands and loss/return observers. Keep A blocked under DR-7. Preserve independent scheduling, interrupted-run reconciliation and cleanup. |
| 005 | Group analysis by subject, observer, generation and domain. Distinguish intended topology from observed paths and missing observations from failures. Retain the independent classification oracle and resource analysis. |
| 006 | Reconcile catalogues, implemented capabilities, measured coverage, unresolved subjects and AC-1 through AC-11 for the exact candidate. Retain the independent [release proposal](bl-0017-release-governance.v000.001.md) and separate later campaigns. |

## Test Plan

Derive the verification inventory from the accepted matrices and qualification rules. Expand each numbered cell with its source, destination, Cluster, function, applicable paths, Test Points and dependency status. Separately enumerate Link, Mgmt, Deploy, Fault, Restore and Observe relationships, evidence collection and cleanup. Reconcile against the accepted population in both directions so missing subjects and orphan cases are visible.

Map each case and vector to its subjects and observation locations, with the applicable AC and increment. For example, a later vector for Interaction.01.RMI references J1.AU submission and outcome, J2.AU receipt, dispatch and completion, the correlated return and relevant native path points. Interaction.10.RMI needs its own directional attribution. Do not infer coverage of another pair from a shared language or a reply.

Preserve the [existing cases and 72 bindings](../testing/plans/paradeigma-mesh-test-plan.v000.001.md) as historical verification proposals. Crosswalk their permanent IDs to compatible subjects where justified. Mark ambiguous mappings and uncovered or blocked subjects explicitly. Apply [test identification governance](../governance/test-identification.md) for additional vectors. Neither a one-to-one vector count nor a sampling waiver follows from the design.

The Test Plan owns concrete messages, payloads and golden data, inputs, preconditions, sequences, rates, concurrency, fault conditions, expected results, negative controls, evidence requirements and thresholds. Reconcile the existing short protocol, independent oracle and acceptance trace there. Separate harness verdicts, Mesh outcomes and observation gaps. Preserve System gates and the separate authorisation boundary for sustained campaigns.
