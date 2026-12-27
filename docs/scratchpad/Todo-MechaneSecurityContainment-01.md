<!-- Copyright (c) 2026 Mark Hunter. SPDX-License-Identifier: GPL-3.0-or-later -->

# Mechane Emergency Security Containment · 01

**Agreed Solution Architect direction for planning.** [Issued direction](../../enterprise-architecture/design/evidence/paradeigma-0.1.0/001/before/ai-agent-tasks/unresolved-bl-0017-dr-7-containment.md) · [Paradeigma DR-7](../../enterprise-architecture/design/review/paradeigma-0.1.0/hcrl-paradeigma-0.1.0-001.pending.md#dr-7) · [Architecture Change Proposal](../../enterprise-architecture/design/evidence/paradeigma-0.1.0/001/after/mechane-security-containment-change-proposal.v000.001.md)

This scratchpad captures the decisions. Formal incorporation, engineering and verification remain outstanding. It confers no authority to change production or apply normative architecture.

## Responsibility

| Owner | Decision |
| --- | --- |
| Themis | Owns security containment authority and alone authorises RELEASE. |
| MechaneSoftwareComponent | Owns immediate local enforcement and the containment latch. |
| Specialised inheritors | Implement resource-specific containment. MeshRepeater retains ownership of the actual GossipRouter. |
| Kybernetes | Observes and reports containment effectiveness. |
| Kleio | Preserves security audit evidence. |
| Echo | Provides operational diagnostics. |

## HALT and release

HALT is a fundamental capability of MechaneSoftwareComponent. Themis may direct it. A component may also initiate it autonomously. STOP and SHUTDOWN retain their ordinary lifecycle meanings.

HALT immediately inhibits functional admission and initiates resource-specific containment without waiting for orderly completion. It takes precedence over ordinary lifecycle operations and operational reconciliation. Initiation must proceed even when the ordinary lifecycle lock is stalled. It cannot wait for persistence or Central acknowledgement. Initiating containment and confirming resource cessation are distinct events.

Containment remains latched until valid release. Directives may target a Component Instance Topic or a Component Role Topic. Any applicable HALT prohibits functional operation. All applicable restrictions must be released before functional work can become permissible. For example, release of an Instance restriction leaves an applicable Role restriction in force.

Only Themis may authorise RELEASE, including after an autonomous HALT. RELEASE removes the applicable restriction. It never starts a component, reopens a resource or resumes functional work automatically. Ordinary lifecycle management and operational reconciliation govern subsequent resumption, subject to all other controls.

## Independent state

ContainmentState is orthogonal to LifecycleState and OperationalState. Introduce an independent `ContainmentStateEnum`.

| Value | Meaning for functional admission |
| --- | --- |
| UNKNOWN | Standing has not been established. Deny. |
| UNRESTRICTED | Containment permits consideration of work. All other restrictions still apply. |
| HALTING | Admission inhibited. Resource cessation initiated, confirmation outstanding. |
| HALTED | Resource cessation confirmed. Restriction remains latched. |
| HALT_FAILED | Restriction remains latched. Security escalation required. |

A component may remain STARTED while HALTED. An OPERATIONAL assessment cannot clear containment. A resource may also fail independently without any security containment transition.

## Persistence, startup and reconciliation

Themis Central holds authoritative containment directives durably in PostgreSQL. The host-local Themis Satellite durably records autonomous local containment pending reconciliation with Central. Persistence failure cannot prevent immediate enforcement or release the latch.

Preserve issuance and release provenance, authority, reason, target scope and security evidence correlation. Prevent circumvention through lifecycle transitions, communications loss or instance replacement wherever the restriction applies. Determine applicable containment standing before admitting functional work at startup. Communications restoration alone supplies no release authority.

## MeshRepeater and Paradeigma

MeshRepeater specialises production containment using protected, encapsulated mechanisms to cease its owned resource. A Paradeigma-specific `ParadeigmaMeshRepeater` inheritor directly exercises the underlying cessation and restoration mechanisms for one actual production GossipRouter. No separate resource-management abstraction or independently controllable resource-binding framework is introduced.

| Property | Production Emergency Security Containment | Paradeigma Category A |
| --- | --- | --- |
| Trigger | Themis directive or autonomous component HALT | Authorised independent test control |
| Entry | Public HALT or the component's own containment initiation | Protected resource mechanisms directly, bypassing public HALT |
| Security effect | Latches containment | Creates no Themis directive and initiates no ContainmentState transition |
| Lifecycle | Separate from STOP and SHUTDOWN | Initiates no LifecycleState transition |
| Return | Themis RELEASE clears only its applicable restriction | Restore infrastructure only, respecting any real restriction |
| Observation | Kybernetes observes effectiveness, Kleio preserves audit and Echo supplies diagnostics | No explicit failure notification or reassessment instruction. Mechane detects, reports and recovers independently. |

Preserve the containing JVM, sibling routers and gateways. All simulation behaviour stays in Paradeigma. Protect authority, credentials, audit, encapsulation and concurrency. A genuine HALT takes precedence over test restoration. AC-7 and dependent gates remain open until implementation and independent demonstration.
