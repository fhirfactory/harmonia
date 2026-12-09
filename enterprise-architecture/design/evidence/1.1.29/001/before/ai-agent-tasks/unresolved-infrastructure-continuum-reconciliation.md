Task-Issued-At: UNRESOLVED

Event source: Instruction-entry timestamp unavailable; SA treatment required

# Codex Task — Incorporate Accepted Infrastructure Architecture

The accepted Architecture origin is 1.1.26, registered in 1.1.26/001.
The candidate uses the Continuum subtree from `dc30cfbc`, with the current
repository toolchain. The review locator 1.1.29/001 is proposed, unallocated,
and conditional on the separately recorded 1.1.27 and 1.1.28 sequence. The
result must be rebased and revalidated against the accepted predecessor if
that sequence is applied. Exact accepted design inputs are retained in
[accepted-inputs](../accepted-inputs/).

## Operative instruction

### Objective

Reconcile the five Solution Architect-accepted infrastructure DRPs into the governed Harmonia Architecture Continuum, currently at baseline **1.1.26**.

The DRPs are accepted design decisions. Their acceptance does not itself advance the Continuum baseline.

### Authoritative inputs

1. Authentication and Authorisation Framework — Draft.000.010
2. Themis Policy Encapsulation and Adjudication — Draft.000.009
3. Kybernetes Reference Architecture — Draft.000.007
4. Kleio Audit Agent and Satellite — Draft.000.003
5. Harmonia Logging Architecture — Draft.000.005

Also consult the existing Continuum, architecture principles, applicable accepted decisions and repository governance instructions.

### Required reconciliation

**Themis:** Replace superseded Criterion/Criteria, Passport, PEP-Context and PEP-Criteria assumptions where they conflict with the accepted model. Preserve the accepted authorisation semantics, local enforcement, distributed policy authority, bootstrap/recovery behaviour and restricted journal.

**Kybernetes:** Incorporate operational-state authority, independent persistence, `HOLD_LOCAL`, `HOLD_GLOBAL`, `SYSTEM_HALT`, JGroups distribution and automatic recovery.

**Kleio:** Incorporate independent authoritative audit persistence, mandatory capture, Themis journal reconciliation and the separation of historical evidence from operational transaction state.

**Petasos:** Retire the proposed Artemis audit-staging coupling as an architectural requirement. Preserve the distinct boundaries for durable Pragmatosis establishment, subsequent queue management and audit evidence.

**Logging:** Incorporate the accepted independent Logging architecture, delivery contracts, persistence ownership and diagnostic recovery path.

**Shared infrastructure:** Represent the common physical Harmonia-core PostgreSQL HA pair without merging the logical authorities or persistence responsibilities of its consumers.

### Constraints

- Preserve existing architectural element identities wherever their meaning remains valid.
- Modify or supersede conflicting elements explicitly.
- Maintain traceability to the accepted DRPs.
- Do not invent resolutions for genuine conflicts.
- Preserve the Markdown RAD as the governed source.
- Follow repository naming, versioning and architecture governance.
- Do not introduce new frameworks, components or implementation requirements.
- Do not change the delivery roadmap as part of this task.
- Do not implement software.
- **Do not commit, push, merge or advance the accepted architecture baseline.**

### Deliverables

1. Proposed Continuum changes.
2. A reconciliation summary identifying modified, superseded and retained architectural elements.
3. Explicit identification of unresolved conflicts, if any.
4. Validation results, including applicable repository consistency and projection checks.
5. A candidate architecture revision for Solution Architect review.

Stop at the review boundary. Do not promote the candidate without explicit authorisation.
