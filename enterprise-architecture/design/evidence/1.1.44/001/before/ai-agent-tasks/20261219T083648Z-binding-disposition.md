Task-Issued-At: 2026-12-19T08:36:48.966Z

# 1.1.44/001 · Solution Architect disposition and exact candidate assignment

Codex user entry msg_01a28d72-50c5-7a43-9a0e-2d51ef9f3c36 in session 01a28d17-270e-78c2-bd2e-9164958295e7.
Branch feature/BL-0015-Kleio-Implementation at 7aa6808758c71f74383a5aed5e46ce344b3ba990.
Architecture 1.1.43. [Reviewed recommendations](../../after/binding-recommendations.md)
and [input hashes](../prior-inventory.txt). Candidate only.

Accept all five proposed binding recommendations arising from DR-2 and DR-3.

**DR-2 — Native evidence**

Accept the proposed event and payload semantic meanings and authorise their bounded definition through Calliope vocabulary governance.

Accept the logical Device representation for agent.who, preserving the complete version-qualified SoftwareComponentInstanceReference.

Accept detector-based source.observer attribution. Routing position alone shall not establish observer identity.

Accept the proposed occurredDateTime and recorded mappings, including preservation of original timestamps on exact replay.

Accept version-specific historical references and protected immutable evidence identifiers as reference-only alternatives, subject to the specified integrity, protection, retrieval and retention guarantees.

**DR-3 — Security**

Authorise definition of AuditCompartment and AssuranceCompartment within the existing Information.Compartments vocabulary, together with their governed native FHIR security-label mappings.

Accept the proposed Themis, Kleio Agent, Satellite and Central responsibilities, assignment triggers and verification policy.

Accept the narrow essential journal import exception. It shall not permit replacement or reinterpretation of an existing bound security assertion.

Accept explicit governed assurance-purpose designation and Themis permission as the conditions for AssuranceCompartment membership.

**Further direction**

Prepare the exact vocabulary entries, identifiers, definitions and native FHIR mappings.

Incorporate these into the proposed architecture candidate, update the applicable backlog and Test Plan provisions, and perform the required candidate validation.

Present the exact vocabulary definitions and resulting incorporation candidate together in a single consolidated closure request.

All previously recorded dispositions stand. Do not request their reconfirmation unless a material contradiction or change is identified.

Stage B remains unauthorised.
