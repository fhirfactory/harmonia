<!-- Copyright (c) 2026 Mark Hunter. SPDX-License-Identifier: GPL-3.0-or-later -->

Task-Issued-At: UNRESOLVED

# Codex · BL-0017 · paradeigma-0.1.0/001 · DR-7

Solution Architect instruction after the presentation of [DR-7](../../../../../review/paradeigma-0.1.0/hcrl-paradeigma-0.1.0-001.pending.md#dr-7) for [BL-0017 000.002](../../../../../../backlog/BacklogItem-0017-Paradeigma-Mesh-Network-Test-Bed.v000.002.md). The [bounded exception](unresolved-bl-0017-establishment.md) applies to Paradeigma planning only. No attributable instruction-entry time is supplied. DR-15 applies to the time and prefix.

~~~~~
```
## Solution Architect Direction — DR-7 and Emergency Security Containment

### 1. DR-7 disposition

ACCEPT WITH QUALIFICATIONS — Alternative inheritance-based resource access.

Do not introduce a separate production resource-management abstraction or independently controllable resource-binding framework.

Instead, establish a legitimate production Emergency Security Containment capability within MechaneSoftwareComponent.

MeshRepeater shall implement specialised containment behaviour using appropriately encapsulated, protected resource cessation mechanisms.

A Paradeigma-specific MeshRepeater inheritor shall exercise those underlying resource mechanisms directly to induce and restore individual GossipRouter resource failures.

The Paradeigma fault-induction operation shall:

- Exercise the actual production GossipRouter.
- Bypass the public HALT operation.
- Establish no Themis containment directive.
- Initiate no ContainmentState or LifecycleState transition.
- Provide no explicit failure notification or operational reassessment instruction.
- Preserve sibling resources and the containing JVM.
- Leave failure detection, reporting and distributed recovery to Mechane.

All simulation-specific behaviour shall remain within Paradeigma.

Preserve applicable DR-7 security, encapsulation, concurrency, resource ownership and verification qualifications. Retain AC-7 and dependent execution gates until the mechanism has been implemented and independently demonstrated.

### 2. Emergency Security Containment

Prepare `docs/scratchpad/Todo-MechaneSecurityContainment-01.md`, capturing the following agreed architectural decisions.

**Authority and responsibility**

- Themis owns security containment authority.
- MechaneSoftwareComponent owns local enforcement.
- Specialised inheritors implement resource-specific containment.
- Kybernetes observes and reports containment effectiveness.
- Kleio preserves security audit evidence.
- Echo provides operational diagnostics.

**Containment semantics**

- HALT is a fundamental MechaneSoftwareComponent capability.
- HALT is distinct from STOP and SHUTDOWN.
- HALT may be directed by Themis or initiated autonomously by a component.
- HALT immediately inhibits functional admission and initiates resource-specific containment without waiting for orderly completion.
- HALT remains latched until valid release.
- Containment takes precedence over ordinary lifecycle operations and operational reconciliation.
- HALT must not depend on acquisition of a potentially stalled ordinary lifecycle lock.
- Distinguish immediate containment initiation from confirmed resource cessation.

**Containment state**

Establish an independent ContainmentStateEnum:

- UNKNOWN
- UNRESTRICTED
- HALTING
- HALTED
- HALT_FAILED

ContainmentState is orthogonal to LifecycleState and OperationalState.

Only UNRESTRICTED permits functional activity, subject to all other applicable restrictions.

HALT_FAILED retains the containment restriction and requires security escalation.

**Containment scope and precedence**

Support directives scoped to Component Instance Topic and Component Role Topic.

Any applicable HALT directive prohibits functional operation.

All applicable restrictions must be released before functional operation becomes permissible.

**Release authority**

Only Themis may authorise RELEASE.

RELEASE removes the applicable containment restriction but does not automatically resume functional activities.

Ordinary lifecycle management and operational reconciliation govern subsequent resumption.

**Persistence and reconciliation**

- Maintain authoritative containment directives durably within Themis Central PostgreSQL persistence.
- Durably record autonomous local containment at the host-local Themis Satellite, pending reconciliation with Central.
- Immediate containment enforcement shall not wait for persistence or Central acknowledgement.
- Persistence failure shall not prevent containment.
- Preserve issuance and release provenance, authority, reason, target scope and security evidence correlation.
- Prevent circumvention through ordinary lifecycle transitions, communications loss or instance replacement where applicable.
- Establish applicable containment standing before permitting functional activities during startup.

### 3. Consequential investigation

Assess the required architectural and engineering changes across Calliope, Mechane Foundation, MeshRepeater, Themis, Kybernetes, Kleio and Echo.

Investigate the minimal protected resource cessation and restoration mechanisms required by the ParadeigmaMeshRepeater inheritor.

Identify affected contracts, lifecycle concurrency considerations, CDI composition, persistence and reconciliation requirements, and verification obligations.

Prepare the consequential Architecture Change Proposal and identify an appropriate available Architecture review target.

### 4. Authority boundary

This direction authorises decision recording, scratchpad documentation and consequential investigation and planning only.

No production implementation, normative architecture application, dependency replacement, release acceptance or Git operations are authorised.

Record DR-7 and its qualifications in the pending Paradeigma HCRL. Preserve the outstanding implementation and verification gates.

Present the next outstanding Paradeigma Design Decision.
```
~~~~~
