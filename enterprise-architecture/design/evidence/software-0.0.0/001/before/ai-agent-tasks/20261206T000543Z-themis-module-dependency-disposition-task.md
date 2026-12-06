Task-Issued-At: 2026-12-06T00:05:43.130Z

Event source: Junie session `session-261206-103646-o36v`, UserAsyncResponseEvent `timestampMs` `1796515543130`.

<!-- Copyright (c) 2026 Mark Hunter. SPDX-License-Identifier: GPL-3.0-or-later -->

# Themis module and dependency disposition

**HCRL target** · `software-0.0.0`, iteration `001`. [Pending HCRL DR-8 and DR-9][hcrl]
**Preceding instruction** · [Themis module ownership direction][direction]

[hcrl]: ../../../../../review/software-0.0.0/hcrl-software-0.0.0-001.pending.md#dr-8
[direction]: 20261206T000202Z-themis-module-ownership-direction-task.md

## Agent clarification context

Before the response, the agent stated that HCRL `software-0.0.0/001` still records BL-0010 and BL-0011 revision `000.003` as pending acceptance. It proposed this acyclic layout: `calliope` holds Themis information and domain models; `themis-api` depends on `calliope` and holds integration contracts without engine or storage dependencies; a shared library depends on `themis-api` and holds the adjudication engine, snapshot verification and common policy logic; `themis-central` and `themis-satellite` each depend on the shared library. It also noted that the `AGENTS.md` §2 Themis row allows only JDK, Calliope and HAPI FHIR, while Architecture 1.1.29 DR-2 accepts direct PostgreSQL persistence and BL-0010 uses Keycloak for development and test.

## Questions and responses (verbatim)

**Q:** Does this instruction come with acceptance of BL-0010 and BL-0011 revision 000.003, authorising Themis implementation under software-0.0.0?

**A:** Record only; Record the Solution Architect's module ownership direction. BL-0010 and BL-0011 revision 000.003 remain pending explicit acceptance. Do not begin production implementation until that acceptance is granted.

**Q:** Which module should be the shared Themis library?

**A:** Reuse themis-core; Reuse themis-core as the shared Themis implementation library. It owns common policy validation, Role composition, adjudication and snapshot verification logic. Keep it independent of Central-specific persistence and Satellite-specific operational responsibilities. Establish separate themis-central and themis-satellite modules. Preserve acyclic Maven dependencies and the agreed Calliope/Themis API boundaries.

**Q:** How should the gap between the AGENTS.md Themis dependency row and Central's PostgreSQL/Keycloak needs be handled?

**A:** Authorise the PostgreSQL JDBC driver and the accepted JGroups infrastructure for themis-central, consistent with Architecture 1.1.29 DR-2.

Keycloak remains an external OIDC/OAuth identity provider; a direct Keycloak Java dependency is not automatically authorised. Use provider-independent integration contracts.

Authorise Testcontainers for integration testing, including PostgreSQL HA and Keycloak.

Update the AGENTS.md dependency restrictions to reflect the approved Themis module boundaries before implementation. Preserve infrastructure independence for Calliope and themis-api, and do not introduce PostgreSQL persistence responsibilities into themis-satellite.

BL-0010 and BL-0011 revision 000.003 still require explicit Solution Architect acceptance before production implementation.
