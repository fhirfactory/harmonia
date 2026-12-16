<!-- Copyright (c) 2026 Mark Hunter. SPDX-License-Identifier: GPL-3.0-or-later -->

# Proposed Junie assignment — BL-0013 Kybernetes Control Plane Initial Implementation

**Revision** · 000.003 · successor to [000.002][prior].  
**Standing** · Unissued. Requires final Architecture acceptance, confirmation of the exact backlog and Test Plan, and an issued implementation instruction.  
**Target** · `software-0.0.2`, a Harmonia R0.5.0 constituent.  
**Architecture** · Originating baseline 1.1.41. Bind the exact accepted Architecture successor before implementation.  
**Software predecessor** · Qualified Echo Candidate 008, `software/v0.0.1` at `34bc7ec5be465b1a8b1bd1c219ac44a8ea9f78fc`.  
**Branch** · `feature/BL-0013-kybernetes-control-plane-initial-implementation`. Verify the exact implementation base on issuance.

Implement the reviewed [BL-0013 revision 000.004][backlog] against the [Architecture decision record][architecture], approved [Test Plan revision 000.003][plan], and qualifying Themis and Echo contracts. Apply the [Software Development Praxis][praxis] and [Implementation Guide][guide].

- **CP-1 — State representations and distributed consistency.** Deliver active/active CentralEngines, deployment-local Agents, qualified Current-State, authoritative PostgreSQL target revisions and distributed State-Cache. Witness consistency and safe behavior across concurrent activation, PostgreSQL failover, stale cache and uncertain outcomes.
- **CP-2 — Synkrisis reconciliation and readiness.** Implement Kybernetes.Synkrisis within Kybernetes. The Administrator owns completeness. Synkrisis validates and reconciles the XML declaration. Themis authorises submission and activation through OAM. Demonstrate governing conditions for `OPERATIONAL`, dynamic activation without restart, immutable history and rollback as a fresh revision with fresh reconciliation. Apply existing admission and durability obligations during `STARTING` without inferring system-wide processing permission.
- **CP-3 — Enforcement, failure handling and recovery.** Deliver equivalent CP-Mesh operations with Java JGroups notifications and representative non-Java HTTP polling, along with governed OAM, observational Metrics and the existing Echo-owned Logging path. At activation, supersede older grants at authority. Demonstrate connected enforcement, the isolated last-valid heartbeat window without renewal, precedence of known restrictions, and verified rejoin. Exercise Themis, Echo, qualified HA evidence, independent local holds and verified automatic halt clearance.

These are verification checkpoints in one software increment. Choose the internal sequence, classes, schema internals, cache and transaction mechanisms, runtime wiring and test harness within the accepted contracts. Preserve Kybernetes, Themis, Echo, Petasos, Ponos and Kleio ownership. Leave automatic target derivation and the separate Pub/Sub map increment deferred. Preserve the other BL-0013 exclusions.

Execute approved component and live integration scenarios, applicable System cases and solution-wide regression and conformance checks. Use actual PostgreSQL HA, JGroups, Themis, Echo and managed host behavior where the plan requires them. Record exact sources, outcomes and any missing or qualified evidence for review. Submit the software implementation candidate and applicable software HCRL after authorised implementation and verification. Git and release transitions require separately applicable authority.

[prior]: bl-0013-proposed-junie-assignment.v000.002.md
[backlog]: ../../../../../backlog/BacklogItem-0013-Kybernetes-Control-Plane-Initial-Implementation.v000.004.md
[architecture]: ../../../../review/1.1.42/hcrl-1.1.42-001.pending.md
[plan]: ../../../../../testing/plans/kybernetes-test-plan.v000.003.md
[praxis]: ../../../../../governance/software-development-praxis.md
[guide]: ../../../../../implementation/Harmonia-Implementation-Guide-Philosophy.md
