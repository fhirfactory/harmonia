<!-- Copyright (c) 2026 Mark Hunter. SPDX-License-Identifier: GPL-3.0-or-later -->

Task-Issued-At: UNRESOLVED

# Codex · BL-0017 · paradeigma-0.1.0/001 · DR-14

Solution Architect response to Option A and the fifteen proposed qualifications preserved in [DR-14](../../../../../review/paradeigma-0.1.0/hcrl-paradeigma-0.1.0-001.pending.md#dr-14). Continue in register order under the [bounded planning exception](unresolved-bl-0017-establishment.md). DR-15 applies to the unavailable instruction-entry time and prefix.

~~~~~
## DR-14 — Solution Architect Decision

**ACCEPT WITH QUALIFICATIONS — Option A**, including all fifteen proposed qualifications and the following additional qualifications.

### 16. Verification scope and endurance limitation

The agreed short-duration verification protocol shall establish the initial functional correctness of the Paradeigma Test Bed, subject to satisfactory completion of its applicable verification obligations.

It shall not establish sustained endurance, arbitrary-duration workload stability, long-duration resource consumption characteristics or indefinite evidence retention capability.

Explicitly preserve these limitations in the initial Paradeigma release verification and acceptance evidence.

Any Paradeigma deficiencies subsequently identified during sustained Mechane resilience campaigns shall be recorded and addressed as Paradeigma defects through the applicable release governance process.

### 17. Subsequent sustained resilience campaigns

Preserve the previously agreed Category A and Category B campaign parameters:

| Parameter | Category A | Category B |
| --- | --- | --- |
| Failure target | Individual GossipRouter | Entire MeshBridge JVM |
| Fault injection period | 45 minutes | 45 minutes |
| Initial stabilisation | 5 minutes | 5 minutes |
| Final recovery observation | At least 5 minutes | At least 5 minutes |
| Random fault interval | 120–180 seconds | 120–180 seconds |
| Random outage duration | 10–60 seconds | 10–60 seconds |
| Deployment | Fresh | Fresh |

Preserve all previously agreed campaign independence, workload, fault selection, evidence, recovery and analysis requirements.

These campaigns remain separately authorised Mechane resilience verification activities following Paradeigma release acceptance.

Do not incorporate them into the initial Paradeigma release acceptance criteria.

### Governing position

Preserve the independent assessment of:

- Paradeigma apparatus correctness.
- Actual observed production behaviour.
- Production architectural and software conformance.

Require independently witnessed positive normal-operation coverage of all 1,620 qualified Interactions for an unqualified baseline recommendation.

Do not establish new production resilience, availability, throughput or recovery-time requirements through approval of the verification protocol.

Retain all applicable production engineering dependencies, dependency replacement controls, execution gates and acceptance obligations.

The separately registered complete-unavailability matter remains outstanding and is not adjudicated by this decision.

This direction authorises decision recording and consequential planning amendments only.

No live execution, production implementation, normative architecture application, dependency replacement, release acceptance or Git operations are authorised.

Record DR-14 and present the next outstanding Design Decision.
~~~~~
