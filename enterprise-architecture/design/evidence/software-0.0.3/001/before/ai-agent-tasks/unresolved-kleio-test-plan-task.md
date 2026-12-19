<!-- Copyright (c) 2026 Mark Hunter. SPDX-License-Identifier: GPL-3.0-or-later -->

# Kleio Test Plan preparation · software-0.0.3/001

Task-Issued-At · UNRESOLVED for both user instructions. The Codex interaction supplies no attributable instruction-entry timestamps. Preserve unresolved filename prefix for Solution Architect disposition before closure.

Source · User assignment to Codex on feature/BL-0015-Kleio-Implementation at 57ebcbdb8e02d57c4c24133886cf323cdd648884 with pre-existing working Architecture 1.1.43 and enterprise-architecture/backlog/BacklogItem-0015-Kleio-Initial-Implementation.v000.001.md.

## Operative instruction

```text
Prepare the maintained Kleio Test Plan for BL-0015
revision 000.001 and software release 0.0.3.

Use Architecture 1.1.43 as the authoritative baseline.

Place the Test Plan under:
enterprise-architecture/testing/plans/kleio-test-plan.md

Follow the Software Development Praxis, Test
Identification Convention and existing maintained
Themis, Echo and Kybernetes Test Plans.

Establish explicit, individually identifiable test
vectors covering:

1. AuditParcel and AuditParcelContent model invariants.
2. InformationRepresentation inheritance and regression.
3. All six Audit Agent overloads.
4. Component-specific configuration and priority fallback.
5. All 25 granularity/threshold combinations.
6. Mandatory capture overrides and Themis enforcement.
7. Content checksum integrity and historical preservation.
8. Satellite dispatch, batching, buffering and retry.
9. JGroups communication and cluster member failure.
10. FHIR R5 AuditEvent construction and semantic fidelity.
11. Authoritative PostgreSQL persistence and HA failover.
12. Exact acknowledgement, replay and uncertain commit.
13. Governed audit retrieval and disclosure.
14. Production Themis integration and journal import.
15. Kybernetes K01 and K03 obligations.
16. Java/Python interoperability.
17. Solution-wide regression and architectural conformance.

Include positive, negative, concurrency, failure and
recovery vectors where applicable.

For each vector establish:
- Stable identifier.
- Acceptance criterion and architecture traceability.
- Preconditions and test configuration.
- Stimulus.
- Expected observable outcome.
- Test classification.
- Required real dependencies or permitted test doubles.

Preserve the integrated System Test obligations allocated
to Paradeigma in software 0.0.4. Do not duplicate or
silently discharge those obligations.

Review existing Echo tests for reusable distributed
engineering patterns.

Return the proposed Test Plan and acceptance-criteria
coverage matrix for Solution Architect review.

Do not commence software implementation or alter Git state.
```

## User disposition on evidence boundary

> Use software-0.0.3/001 for Task and Report only, with no HCRL or Git operations
