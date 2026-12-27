<!-- Copyright (c) 2026 Mark Hunter. SPDX-License-Identifier: GPL-3.0-or-later -->

Task-Issued-At: UNRESOLVED

# Codex · BL-0017 · paradeigma-0.1.0/001 · DR-13

Solution Architect response to Option A and the fifteen qualifications preserved in [DR-13](../../../../../review/paradeigma-0.1.0/hcrl-paradeigma-0.1.0-001.pending.md#dr-13). Continue in register order under the [bounded planning exception](unresolved-bl-0017-establishment.md). DR-15 applies to the unavailable instruction-entry time and prefix.

~~~~~
## DR-13 — Solution Architect Decision

**ACCEPT WITH QUALIFICATIONS — Option A**, including all fifteen proposed qualifications and the following additional qualifications.

### 16. Existing architectural capability allocation

Before proposing additional observation contracts, event distribution mechanisms or infrastructure, undertake an explicit allocation of each required architectural Test Point against existing production capabilities.

Preserve the established architectural responsibilities:

- **Kybernetes:** Current operational state, topology, wellbeing and metrics.
- **Echo:** Operational event history and diagnostic information.
- **Kleio:** Authoritative audit records for activities subject to applicable audit policy.

Distinguish current state observations, quantitative metrics, operational event history and auditable activities.

Preserve the architectural principles that Logging is not Audit and Audit is not Logging.

Do not duplicate historical event retention responsibilities within individual MechaneSoftwareComponents without demonstrated architectural necessity.

### 17. Separation of observation and assessment

Reading state must not advance state.

Observational operations shall not initiate or cause operational state transitions, registration expiry, routing-table mutation, discovery, reassessment, reconnection or recovery.

Record the identified behaviour within `MeshNodeEndpoint.connections()` and `DomainRoutingTable.wellbeing()` as production implementation deficiencies.

Allocate the relevant state assessment and mutation responsibilities to the appropriate autonomous supervision mechanisms established under DR-12.

Observational operations shall expose retained information, including applicable observation timestamps, currency and uncertainty.

### 18. Evidence consumption

Paradeigma shall consume and independently correlate evidence from authentic production capabilities.

Do not introduce a parallel production observation framework, Paradeigma-specific instrumentation contracts or general-purpose event distribution infrastructure without demonstrated necessity and separate Solution Architect approval.

Preserve applicable security, privacy, resource consumption and non-interference requirements.

### Consequential investigation

Prepare an Observation Capability Allocation and Readiness Assessment covering every required architectural Test Point.

For each Test Point, identify:

- Required observable information and granularity.
- Responsible production component.
- Existing architectural capability allocation.
- Existing production contract and implementation.
- Missing integration or instrumentation capability.
- Evidence correlation and retention requirements.
- Observation completeness and uncertainty limitations.
- Required corrective engineering and verification.

Distinguish incomplete implementation and integration of existing architectural capabilities from genuine architectural deficiencies.

Investigate whether completing the Kybernetes, Echo and Kleio integration identified under DR-11 resolves the outstanding observation requirements.

Retain DR-5, DR-10, DR-11 and DR-12 dependencies, AC-6, AC-9 and all applicable execution, verification and acceptance gates.

This direction authorises decision recording, investigation and planning only.

No production implementation, normative architecture application, dependency replacement or Git operations are authorised.

Record DR-13 and present the next outstanding Design Decision.
~~~~~
