<!-- Copyright (c) 2026 Mark Hunter. SPDX-License-Identifier: GPL-3.0-or-later -->

# Proposed Junie assignment — BL-0013 Kybernetes Control Plane Initial Implementation

**Revision** · 000.002 · supersedes [proposed assignment 000.001][prior] upon review.  
**Standing** · Unissued. Requires Solution Architect confirmation of the Architecture candidate, the reviewed work specification, Test Plan and the bounded implementation instruction.  
**Target** · `software-0.0.2`, Harmonia R0.5.0 constituent.  
**Architecture** · Starting baseline 1.1.41. Bind the exact accepted successor for implementation of the state-reconciliation contracts.  
**Software predecessor** · Qualified Echo Candidate 008, `software/v0.0.1` at `34bc7ec5be465b1a8b1bd1c219ac44a8ea9f78fc`.  
**Branch** · `feature/BL-0013-kybernetes-control-plane-initial-implementation`. Re-establish exact implementation base on issuance.

Implement the exact reviewed successor of [BL-0013 revision 000.003][backlog] under its [Architecture decision record][architecture], applicable Themis and Echo qualifications, and the approved [Test Plan][plan]. The issued instruction binds the disposition of completeness, permission invalidation, recovery and operational-signal evidence, interface scope, and any admissible early ingress scenario.

- Deliver multiple active CentralEngine processes, registered Agent/host processes with actual processing enforcement, and the named operational interfaces. Bind Logging access to the existing Echo-owned governed API. Keep host policy enforcement, Petasos accepted-work responsibilities and Ponos execution with their owners.
- Maintain synchronised State-Cache representations and reconcile Current-State against the effective Operational-Target-State through the Configuration-Analyser. Prove that a missing required capability prevents full readiness. Protect readiness and permission from stale observations, stale targets and uncertain authority.
- Deliver a defined schema, complete validation, Themis-governed dynamic XML activation through HTTP OAM, authoritative revision history, atomic activation and rollback as a new revision, synchronisation and automatic reconciliation without restart. Keep history, cache and permission independently governed.
- Exercise the approved plan using actual PostgreSQL HA, protected JGroups, Themis, Echo and representative live host enforcement. Verify concurrent updates and both uncertain-commit branches, state degradation and recovery, isolated peers, safe rollback, essential halt/clearance, and any authorised `STARTING` ingress behavior at its actual boundary. Follow solution-wide regression, integration, conformance and exact-candidate evidence obligations. Treat fixture-based observations according to their actual scope.
- Leave schema internals, transaction and reconciliation mechanisms, JGroups integration, class/package design, configuration and harness implementation to engineering within the reviewed contracts. Follow the [Implementation Guide][guide]. Escalate new material authority issues before dependent work.
- Preserve the roadmap boundary for Pub/Sub mapping and defer automatic target derivation from Pub/Sub, Praxis, Digital Twin and other processing definitions. Preserve the BL-0013 exclusions for Kleio, business processing and advanced diagnosis. Submit the candidate with an Implementation Report and applicable software HCRL only after authorised implementation and verification. Git and release transitions require separately applicable authority.

[prior]: ../../../software-0.0.2/001/after/assignment-preparation/bl-0013-proposed-junie-assignment.md
[backlog]: ../../../../../backlog/BacklogItem-0013-Kybernetes-Control-Plane-Initial-Implementation.v000.003.md
[architecture]: ../../../../review/1.1.42/hcrl-1.1.42-001.pending.md
[plan]: ../../../../../testing/plans/kybernetes-test-plan.v000.002.md
[guide]: ../../../../../implementation/Harmonia-Implementation-Guide-Philosophy.md
