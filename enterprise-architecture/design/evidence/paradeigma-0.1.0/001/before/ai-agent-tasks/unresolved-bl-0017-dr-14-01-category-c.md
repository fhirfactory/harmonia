<!-- Copyright (c) 2026 Mark Hunter. SPDX-License-Identifier: GPL-3.0-or-later -->

Task-Issued-At: UNRESOLVED

# Codex · BL-0017 · paradeigma-0.1.0/001 · DR-14.01

Solution Architect direction for [DR-14.01](../../../../../review/paradeigma-0.1.0/hcrl-paradeigma-0.1.0-001.pending.md#dr-14-01) under the [bounded planning exception](unresolved-bl-0017-establishment.md). DR-15 applies to the unavailable instruction-entry time and filename prefix.

~~~~~
## DR-14.01 — Solution Architect Direction

**ACCEPT WITH QUALIFICATIONS — Narrowly scoped Option A**, subject to infrastructure feasibility investigation.

Retain complete Mesh unavailability verification within the intended Paradeigma 0.1.0 scope.

Do not defer the associated 1,621 Test Vectors at this stage.

### Category C — Complete Mesh Network Disconnection

Investigate using existing Docker network disconnect and reconnect capabilities to establish complete Mesh communications unavailability.

The Test Conductor shall disconnect the applicable participant and MeshBridge containers from the isolated Mesh communications network while preserving their Test Management Network attachments.

### Qualifications

1. **Minimal implementation.** Use existing Docker infrastructure controls. Do not introduce a general-purpose network impairment or fault-injection framework.
2. **Bounded scope exception.** Permit complete disconnection and subsequent restoration of the dedicated Mesh network only. Existing exclusions concerning latency injection, packet loss and arbitrary network partition simulation remain intact.
3. **Process continuity.** Preserve participant and MeshBridge processes, runtime identities, autonomous workloads and evidence capture.
4. **Management independence.** Preserve Test Management Network communications, Conductor operations and external observation throughout the interruption.
5. **Independent confirmation.** Establish actual complete Mesh communications unavailability. Network disconnection commands alone do not constitute sufficient evidence.
6. **Network isolation.** Verify that Mesh communications cannot silently migrate to the Test Management Network or another available communications path.
7. **Infrastructure restoration.** Restore the original network attachments and applicable addressing, aliases and configuration without restarting participants or invoking production recovery mechanisms.
8. **Autonomous recovery.** Mechane remains responsible for reconnection, registration, discovery, eligibility reassessment and functional recovery.
9. **Fault independence.** Execute Category C as a separately controlled verification phase. Do not overlap it with Category A or Category B fault induction.
10. **Evidence integrity.** Preserve the complete disconnection and restoration sequence, including intermediate conditions, partial failures and uncertainty. Begin complete-unavailability verification only after the required operational context has been independently established.
11. **Verification preservation.** Retain all 1,621 associated Test Vectors and their existing identifiers. Preserve the total registered population of 9,843 vectors.
12. **Acceptance separation.** Distinguish successful Paradeigma fault control and observation from actual Mechane recovery and production conformance.

### Consequential investigation

Establish the feasibility of the proposed mechanism, specifically:

- Docker network disconnection and reattachment semantics.
- Preservation of addressing, aliases and runtime process identity.
- WildFly, JGroups and Python behaviour following network interface removal and restoration.
- Prevention of unintended communications through the management network.
- Independent confirmation of complete Mesh unavailability.
- Safe handling of partial disconnection or restoration.
- Consequential amendments to the short-duration verification schedule.

Identify any genuine blockers before proposing additional mechanisms or scope deferral.

Do not introduce production changes solely to facilitate Category C fault induction.

### Authority boundary

This direction authorises decision recording, feasibility investigation and consequential planning only.

Retain all existing dependency, execution, verification and acceptance gates.

No live fault execution, production implementation, normative architecture application, dependency replacement, release acceptance or Git operations are authorised.

Present the investigation findings for Solution Architect review before finalising the Category C execution protocol.
~~~~~
