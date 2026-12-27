<!-- Copyright (c) 2026 Mark Hunter. SPDX-License-Identifier: GPL-3.0-or-later -->

Task-Issued-At: UNRESOLVED

# Codex · BL-0017 · paradeigma-0.1.0/001 · DR-12

Solution Architect response to Option A and the fourteen qualifications preserved in [DR-12](../../../../../review/paradeigma-0.1.0/hcrl-paradeigma-0.1.0-001.pending.md#dr-12). Continue the one-decision sequence under the [planning exception](unresolved-bl-0017-establishment.md). DR-15 applies to the unavailable instruction-entry time and prefix.

~~~~~
## DR-12 — Solution Architect Decision

**ACCEPT WITH QUALIFICATIONS — Option A**, including all fourteen proposed qualifications and the following additional qualifications.

### 15. Assessment and coordination responsibilities

Preserve the distinction between individual component assessment and collective capability assessment.

- MeshNodeEndpoint assesses its communications resources, peer responsiveness and registration obligations.
- MeshRepeater assesses its GossipRouter and associated resources.
- MeshWebSocketGateway assesses its connections and bridged participant eligibility.
- MeshNodeController assesses the collective capability of its MeshNode.
- MeshBridgeController extends collective assessment to include Repeater and Gateway capabilities.
- Kybernetes observes and reconciles broader operational circumstances.

Each component retains responsibility for its own wellbeing and watchdog execution.

Controllers shall not assume ownership of constituent component watchdogs or resource-specific assessments.

Do not introduce an additional Mesh-wide supervision component.

### 16. Containment-aware supervision

Emergency Security Containment shall inhibit functional activity and unauthorised functional recovery without unnecessarily inhibiting supervision.

Where technically possible, contained components shall remain capable of:

- Assessing containment effectiveness.
- Detecting and reporting containment failures.
- Reporting operational and containment standing.
- Supporting authorised security management activities.

Supervision shall not circumvent an applicable HALT directive or restore contained functional resources without appropriate release authority.

Preserve correspondence with the Emergency Security Containment Architecture Change Proposal arising from DR-7.

### Governing position

Record DR-12 as an incomplete implementation of established architectural supervision obligations, rather than a requirement for a new supervision architecture.

Undertake the consequential investigation and identify outstanding production engineering obligations within their existing architectural ownership boundaries.

Retain DR-5 dependency controls, DR-7 and DR-11 dependencies, and all applicable execution, verification and acceptance gates.

This direction authorises decision recording, investigation and planning only.

No production implementation, normative architecture application, dependency replacement or Git operations are authorised.

Record DR-12 and present the next outstanding Design Decision.
~~~~~
