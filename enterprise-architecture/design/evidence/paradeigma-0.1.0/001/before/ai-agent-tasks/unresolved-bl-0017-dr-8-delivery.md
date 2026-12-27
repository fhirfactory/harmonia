<!-- Copyright (c) 2026 Mark Hunter. SPDX-License-Identifier: GPL-3.0-or-later -->

Task-Issued-At: UNRESOLVED

# Codex · BL-0017 · paradeigma-0.1.0/001 · DR-8

Solution Architect response to [DR-8](../../../../../review/paradeigma-0.1.0/hcrl-paradeigma-0.1.0-001.pending.md#dr-8) Option A and eleven qualifications recorded there. Continue the one-decision planning sequence under [DR-1](unresolved-bl-0017-establishment.md). No implementation, normative application, dependency replacement, release acceptance or Git operations. Instruction-entry time unavailable under DR-15.

~~~~~
**Option A — absolutely.** I regard the existing restriction as a production capability deficiency rather than a new Paradeigma requirement.

The distinction between native and bridged participants should be a transport implementation concern, not a functional communication constraint.

A Python Node is a legitimate Mesh participant. It is not a second-class participant simply because it uses WebSocket rather than JGroups.

I agree with all eleven qualifications, but would establish three additional architectural principles:

- **Transport transparency:** The originating participant should not need to know whether its destination is native or bridged.
- **Placement transparency:** Neither participant should need to know which MeshBridge serves the other participant.
- **Identity preservation:** MeshBridge forwards communications; it does not become the originating or terminating application endpoint.

## One implementation consideration

For participants connected to the same MeshBridge, I would expect local forwarding rather than unnecessarily traversing the JGroups cluster.

**Shared MeshBridge**

**Distinct MeshBridges**

Conceptual forwarding paths within a single communications domain.

Both arrangements should have identical externally observable communication semantics.

I would also question whether `native_roles` should exist at all as a participant-facing configuration concept. Surely a participant is interested in its permitted communication counterparts, not their underlying transport mechanism?

I'd investigate generalising that restriction rather than adding a complementary `bridged_roles` construct.

Otherwise, I see no reason to complicate this decision.
~~~~~
