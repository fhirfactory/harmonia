<!-- Copyright (c) 2026 Mark Hunter. SPDX-License-Identifier: GPL-3.0-or-later -->

Task-Issued-At: UNRESOLVED

# Codex · BL-0017 · paradeigma-0.1.0/001 · DR-11

Solution Architect response to Option A and the twelve qualifications retained in [DR-11](../../../../../review/paradeigma-0.1.0/hcrl-paradeigma-0.1.0-001.pending.md#dr-11). Continue the single-decision sequence under the [planning exception](unresolved-bl-0017-establishment.md). DR-15 applies to unavailable instruction time and prefix.

~~~~~
## DR-11 — Solution Architect Decision

**ACCEPT WITH QUALIFICATIONS — Option A**, including all twelve proposed qualifications and the following additional qualifications.

### 13. Deployment fidelity

Use WildFly Bootable as the intended production deployment runtime for Java ProcessingPlants.

Retain Weld-based engineering fixtures for their legitimate component-testing purposes. They shall not substitute for production-integrated deployment or discharge the associated acceptance obligations.

### 14. No parallel infrastructure implementation

Missing or incomplete production provider implementations, integration bindings or composition capabilities constitute Harmonia engineering deficiencies.

Resolve these within their respective production architectural ownership boundaries through separately authorised engineering assignments.

Do not introduce Paradeigma-specific substitute infrastructure providers.

### Governing principle

Paradeigma simulates functional application activity, not infrastructure behaviour.

Paradeigma shall constitute a legitimate, isolated Harmonia deployment exercising authentic production infrastructure through synthetic workloads, identities, configuration and permissions.

Maintain the minimum authentic infrastructure composition necessary to satisfy the applicable architectural contracts.

### Consequential investigation

Undertake the bounded provider-readiness investigation.

Identify:

- Existing production provider implementations.
- Missing or incomplete production capabilities.
- Required integration and CDI composition changes.
- WildFly Bootable deployment prerequisites.
- Infrastructure bootstrap and startup dependencies.
- Consequential architecture and production engineering assignments.

Distinguish existing verified capabilities from those requiring integrated verification.

Retain DR-5 dependency controls, AC-3 and all dependent execution and acceptance gates.

This direction authorises decision recording, investigation and planning only.

No production implementation, dependency replacement, normative architecture application or Git operations are authorised.

Record DR-11 and present the next outstanding Design Decision.
~~~~~
