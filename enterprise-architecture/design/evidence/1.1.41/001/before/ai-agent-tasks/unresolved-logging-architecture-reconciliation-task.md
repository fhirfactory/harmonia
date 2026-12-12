<!-- Copyright (c) 2026 Mark Hunter. SPDX-License-Identifier: GPL-3.0-or-later -->

# Task — Prepare a bounded Logging Architecture reconciliation

Task-Issued-At: UNRESOLVED

The operative instruction is available. Its attributable interaction-entry
time and UTC filename prefix are unavailable and require Solution Architect
treatment.

**Review target** · Prospective [Architecture 1.1.41/001][review] against
accepted Architecture 1.1.40, with no release allocation. Originating
HEAD `131240d49d6782917bb6b639db694c255d66b1d9`, tree
`e3d4ceb14dfcb6acf499a8fb8be93b2d4afef30e`, branch
`feature/BL-0012-Logging-Initial-Implementation`. BL-0012 revision
000.002 already differed between index and working tree. The architecture
inputs are repository-held accepted sources at the recorded HEAD. The
four uncommitted software review inputs are preserved in the
[exact-source patch][inputs], before the Architecture cross-reference.

## Operative instruction

```markdown
Please prepare a **bounded Architecture reconciliation** for Harmonia Logging, based on the Solution Architect's decisions recorded in the pending `software-0.0.1/001` HCRL.

The purpose is to bring accepted architectural authority into correspondence with the agreed Logging implementation scope and contracts.

**This is an Architecture governance activity, not an implementation activity.**

### 1. Review basis

Use the following current candidates:

- `DRP-Harmonia-Logging-Architecture.Draft.000.009.md`
- `BacklogItem-0012-Harmonia-Logging-Initial-Implementation.v000.006.md`
- `enterprise-architecture/testing/plans/logging-test-plan.md` — revision 000.004
- `enterprise-architecture/design/review/software-0.0.1/hcrl-software-0.0.1-001.pending.md`

Review these against:

- Accepted Architecture baseline `1.1.40`.
- Applicable accepted Logging, Themis, Kybernetes and Kleio contracts.
- The Software Delivery Roadmap.
- `AGENTS.md`, particularly Invariant 7.
- Relevant historical Logging DesignNotes and DRPs.
- Architecture Governance, Review Praxis and Change Provenance requirements.

Use the exact repository sources and report any discrepancies.

### 2. DR-1 — Logging delivery allocation

The Solution Architect has directed that `software-0.0.1` deliver an operationally useful, end-to-end Logging subsystem.

The scope includes:

- Application logging integration and Local-Logger.
- Log-Satellite and clustered Log-Central.
- Two protected JGroups delivery domains.
- JDBC-batched PostgreSQL persistence using the established Harmonia-core HA pair.
- Logging Retrieval API and basic Grafana viewing.
- Applicable Themis authorisation and PHI exclusion.
- Qualified operational evidence for subsequent Kybernetes integration.

Full Kybernetes operational-control integration remains allocated to `software-0.0.2`.

Identify and propose the minimum changes needed to reconcile the accepted RAD and roadmap with this allocation.

Preserve existing component responsibilities and runtime contracts.

### 3. DR-2 — Governed Logging retrieval

The agreed architectural boundary is:

**Grafana → Logging Retrieval API (PEP) → Log-Persistence**

The Logging Retrieval API:

- Establishes trusted operator identity and security context.
- Enforces applicable Themis authorisation.
- Restricts queries and results to the authorised scope.
- Independently validates PHI exclusion before disclosure.
- Fails closed when required authorisation or disclosure validation is unavailable.

Grafana SHALL NOT access authoritative Logging PostgreSQL tables directly, including through alternate data sources.

Database privileges and Grafana permissions are supplementary controls.

Reconcile this responsibility allocation with maintained architectural authority.

Do not introduce a new authorisation model or prematurely prescribe the API's internal implementation.

### 4. DR-3 — Shutdown and persistence-recovery contracts

The Solution Architect has agreed:

**Synchronous Logging during shutdown**

- Orderly shutdown provides a configurable, bounded grace period.
- Outstanding synchronous events complete successfully only with valid, correlated Log-Central acknowledgement.
- Events still unacknowledged at expiry have an explicitly unconfirmed outcome.
- Forced termination provides no delivery guarantee.
- Ordinary synchronous Logging retains its established blocking contract.

**Exhausted persistence recovery**

- Log-Central retains responsibility throughout recoverable persistence failures.
- Recovery and backpressure operate within bounded resources.
- Permanent loss following an unrecoverable infrastructure failure is permissible if explicitly reported.
- Confirmed loss, confirmed commit and indeterminate outcomes remain distinct.
- No false persistence success is permitted.
- Loss reporting must be PHI-safe and provide qualified operational evidence.

Identify the minimum canonical refinements required to express these decisions.

Preserve existing acceptance and persistence semantics.

### 5. DR-6 — Structured, zero-PHI Logging

The Solution Architect has agreed:

**Operational LogEvents SHALL be constructed from explicitly permitted, contextually safe diagnostic fields and representations.**

Structured PHI-safe construction is the primary prevention mechanism.

Sanitisation and validation provide additional protection, not a substitute for safe event construction.

PHI exclusion applies independently at:

- Source construction.
- Local-Logger console output.
- Distributed admission.
- Log-Central acceptance.
- Governed retrieval and disclosure.

The requirement applies to all severity levels and operating conditions.

Patient-identifying MRNs, arbitrary object rendering, clinical payloads and unchecked exception or diagnostic context content are prohibited.

Reconcile the maintained architecture and `AGENTS.md` Invariant 7 accordingly.

Review historical references to `FhirSanitizer`, `PhiLogRouting`, PHI-bearing operational logs and privileged console routes.

Preserve historical source material and its provenance. Where appropriate, propose narrowly scoped supersession notices rather than rewriting history.

Maintain the distinction between operational Logging, clinical information and Kleio Audit.

### 6. Required deliverables

Prepare:

1. A new **Architecture-target HCRL** against the current accepted Architecture baseline.
2. A bounded change/disposition matrix identifying each affected maintained provision.
3. Proposed updates to the authoritative Markdown RAD and relevant governance documents.
4. The minimum necessary Software Delivery Roadmap reconciliation.
5. Cross-references from the pending `software-0.0.1/001` HCRL to the proposed Architecture review.
6. A report identifying changes, preserved contracts, unresolved issues and verification performed.

Follow the established Architecture Review Praxis and Change Provenance requirements.

Do not create replacement architectural elements where the existing accepted elements can carry the decisions.

Do not broaden the review into unrelated architectural completion or implementation work.

### 7. Governance restrictions

- Preserve the current accepted Architecture baseline until Solution Architect acceptance.
- Preserve the existing Logging DRP, backlog and Test Plan candidates unless a material inconsistency is discovered.
- Do not initiate software implementation.
- Do not pre-populate Solution Architect acceptance dispositions.
- Do not declare either HCRL complete.
- Do not stage, commit, merge, tag or push.
- Report genuine architectural conflicts or missing authority for adjudication.

**Return the proposed Architecture HCRL, disposition matrix, RAD/governance changes, roadmap reconciliation and review report for Solution Architect review.**
```

[review]: ../../../../../review/1.1.41/hcrl-1.1.41-001.pending.md
[inputs]: ../logging-software-review-inputs.patch
