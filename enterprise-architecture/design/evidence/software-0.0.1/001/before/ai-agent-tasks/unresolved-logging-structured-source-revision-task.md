<!-- Copyright (c) 2026 Mark Hunter. SPDX-License-Identifier: GPL-3.0-or-later -->

# Task — Incorporate structured, PHI-safe Operational Logging direction

Task-Issued-At: UNRESOLVED

The interaction exposes the instruction but no attributable entry
timestamp. The issuance event and filename prefix require Solution
Architect treatment.

**Target and iteration** · [software-0.0.1/001][hcrl]. Originating source
HEAD `131240d49d6782917bb6b639db694c255d66b1d9`. Accepted RAD 1.1.40 and
software 0.0.0 remain the baselines. The untracked Draft 000.007 and BL-0012
revision 000.004 are preserved at their original paths. The maintained
[Test Plan revision 000.002][plan] and [pending HCRL predecessor][review]
are reproducible from exact source patches. Prior Task and Report
records remain in place.

## Operative instruction

```markdown
Please update the Logging architecture, backlog and verification specifications to incorporate the Solution Architect's accepted direction on **structured, PHI-safe operational logging**.

### Documents

Prepare successors to:

1. `DRP-Harmonia-Logging-Architecture.Draft.000.007.md` → **Draft 000.008**
2. `BacklogItem-0012-Harmonia-Logging-Initial-Implementation.v000.004.md` → **v000.005**
3. `enterprise-architecture/testing/plans/logging-test-plan.md` → next governed revision
4. `hcrl-software-0.0.1-001.pending.md` → update the existing pending review iteration

Preserve the reviewed predecessors, provenance and established test identifiers.

### 1. Architectural decision — PHI prevention at source

**Applications SHALL use structured, PHI-safe operational logging.**

The primary protection against PHI disclosure is prevention at the source, not downstream sanitisation.

Operational LogEvents SHALL use explicitly permitted diagnostic fields and representations.

Permitted information includes appropriately safe technical identifiers, component identities, operation identifiers, event identifiers, timestamps, severity levels and predefined diagnostic classifications.

The following SHALL NOT be emitted into operational Logging:

- Arbitrary application object rendering or unrestricted `toString()` output.
- FHIR resource serialization or clinical payload fragments.
- Patient-identifying information, including MRNs.
- Unvalidated exception messages, nested causes or stack-trace content that may contain PHI.
- Unrestricted diagnostic context, parameters or structured metadata.

Opaque identifiers are permissible only where their use does not disclose prohibited information.

The same requirements apply to all severity levels and operating conditions, including bootstrap, failure, shutdown and recovery.

### 2. Defence in depth

Preserve the existing independent protection boundaries:

**Source and ingestion**

- Application integration prevents prohibited content from entering operational LogEvents.
- Local-Logger prevents unsafe console emission.
- Log-Satellite and Log-Central enforce their applicable admission responsibilities.
- Unsafe or unvalidated input must not receive successful application acceptance.
- Validation failure must not cause prohibited information to appear in diagnostic error reporting.

**Retrieval**

- Grafana retrieves operational LogEvents exclusively through the Logging Retrieval API.
- The Retrieval API acts as the PEP.
- Themis governs authorisation using its established Foundation contracts.
- The API independently validates PHI exclusion before disclosure.
- Grafana must not directly access authoritative Logging PostgreSQL tables.

**Structured logging is the primary prevention mechanism. Sanitisation and validation are additional safeguards, not substitutes for safe event construction.**

Do not prescribe particular Java classes, logging libraries, validation algorithms or internal implementation structures beyond existing architectural requirements.

### 3. Reconcile conflicting governance

Review and propose the bounded changes required to reconcile:

- `AGENTS.md` Invariant 7, particularly its MRN example.
- Historical references to `FhirSanitizer` and `PhiLogRouting`.
- Historical PHI-bearing LogEvent and privileged console proposals.
- The distinction between operational Logging, clinical information and Kleio Audit.

The accepted direction is that patient-identifying MRNs are prohibited in non-clinical operational Logging.

Historical design evidence should remain preserved. Superseded guidance must not be treated as current implementation authority.

Follow the appropriate Architecture governance process for changes to maintained authority. Do not silently modify the accepted RAD or declare a new Architecture baseline.

### 4. Extend the Test Plan

Preserve existing case and vector identifiers.

Add or refine verification of:

- Structured LogEvent construction.
- Permitted versus prohibited diagnostic fields.
- Arbitrary Java object rendering.
- FHIR resource serialization attempts.
- Exception messages and nested causes.
- Diagnostic context contamination.
- Unsafe console emission during bootstrap and recovery.
- Log-Satellite and Log-Central admission rejection.
- Independent retrieval-time PHI exclusion.
- Failure of sanitisation or validation.

Use synthetic clinical information exclusively.

Verify actual console, transport, persistence and retrieval outputs, not merely the invocation of sanitisation methods.

Distinguish source prevention, ingestion enforcement and retrieval enforcement as separate evidence obligations.

### 5. HCRL and reporting

Update DR-6 to record the Solution Architect's agreed structured Logging direction.

Retain DR-3's unresolved synchronous-call shutdown and exhausted persistence-recovery questions without inventing dispositions.

Preserve the current HCRL iteration and all original provenance.

Report any additional architectural conflicts or dependencies requiring Solution Architect adjudication.

**Do not begin implementation. Do not stage, commit, merge, tag or push.**

Return the revised DRP, Backlog Item, Test Plan and pending HCRL for Solution Architect review.
```

[hcrl]: ../../../../../review/software-0.0.1/hcrl-software-0.0.1-001.pending.md
[plan]: ../logging-test-plan-000.002-reviewed-source.patch
[review]: ../hcrl-software-0.0.1-001-before-structured-direction.patch
