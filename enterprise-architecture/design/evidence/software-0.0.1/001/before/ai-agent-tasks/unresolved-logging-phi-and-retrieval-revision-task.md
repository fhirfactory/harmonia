<!-- Copyright (c) 2026 Mark Hunter. SPDX-License-Identifier: GPL-3.0-or-later -->

# Task — Revise Logging PHI exclusion and governed Grafana retrieval

Task-Issued-At: UNRESOLVED

The operative interaction is available without attributable instruction-entry
time. The original event time and UTC filename prefix require Solution
Architect treatment.

**Target and iteration** · [software-0.0.1/001][review].

**Originating state** · Branch `feature/BL-0012-Logging-Initial-Implementation`,
HEAD `131240d49d6782917bb6b639db694c255d66b1d9`. Accepted Architecture 1.1.40
and software 0.0.0 remain the originating governed baselines. The supplied
document predecessors were untracked workspace results from the prior
[preparation Report][prior-report]. Draft 000.006 and BL-0012 revision 000.003
are preserved at their source paths. The earlier [Test Plan
source][prior-plan] and [pending review source][prior-review] can be
reconstructed byte-for-byte from the retained addition patches. Existing
staged and unstaged changes to BL-0012 revision 000.002 were present.

## Operative instruction

```markdown
Please update the Logging design and implementation specifications to reflect the Solution Architect's decisions regarding PHI exclusion and governed Grafana retrieval.

**Documents to update:**

1. `DRP-Harmonia-Logging-Architecture.Draft.000.006.md`
2. `BacklogItem-0012-Harmonia-Logging-Initial-Implementation.v000.003.md`
3. `enterprise-architecture/testing/plans/logging-test-plan.md`

Follow the repository's established revision and provenance conventions. Preserve reviewed predecessors and do not overwrite historical evidence.

### 1. Architectural decisions

**Operational Logging is zero-PHI.**

Protected Health Information SHALL NOT enter or be persisted within Harmonia's non-clinical operational Logging infrastructure.

This applies throughout the Logging lifecycle, including:

- Application-generated LogEvents.
- Exception messages and diagnostic context.
- Local-Logger console output.
- Log-Satellite buffering.
- JGroups transmission.
- Log-Central reception.
- PostgreSQL Log-Persistence.
- Grafana retrieval and presentation.
- Bootstrap, failure and recovery diagnostics.

The exclusion obligation applies independently of the caller's privileges.

**Ingestion enforcement**

Logging SHALL enforce PHI exclusion before admitting LogEvents into the distributed operational Logging infrastructure.

Application logging integration and the applicable Logging ingress boundaries must provide effective protection against prohibited content.

A failed sanitisation or validation operation must not result in unmodified sensitive information being forwarded, persisted or emitted to the console.

Do not prescribe particular sanitisation algorithms or internal class structures unless required by an established architectural contract.

**Retrieval enforcement**

Grafana SHALL NOT access the authoritative Logging PostgreSQL tables directly.

A **Logging Retrieval API** SHALL provide the governed retrieval boundary and act as the Policy Enforcement Point.

The Retrieval API SHALL:

- Establish trusted operator identity and applicable security context.
- Enforce the applicable Themis authorisation decision using the established Themis Foundation contracts.
- Independently enforce PHI exclusion before disclosing diagnostic records.
- Restrict returned information to the authorised query scope.
- Fail closed when required authority or disclosure validation cannot be established.

Grafana SHALL receive only information released through that governed interface.

Themis authorisation to retrieve operational logs does not override the zero-PHI restriction.

**Architectural responsibilities**

Preserve the distinction between:

- PHI exclusion.
- Themis authorisation.
- PostgreSQL access controls.
- Log-Central acceptance.
- Persistence commit.
- Authorised retrieval.

Database credentials, Grafana permissions and dashboard restrictions are supplementary controls, not substitutes for the Logging PEP.

The implementation shall reuse the existing Themis contracts without creating a competing authorisation mechanism.

### 2. Reconcile earlier design decisions

Review the existing Logging DRPs, relevant DesignNotes, accepted RAD and repository invariants.

In particular, examine:

- `AGENTS.md` Invariant 7 — Zero-PHI Diagnostic Logging.
- The maintained `LoggingPrivacyConformance` Feature.
- Earlier discussions of `PhiLogRouting` and `FhirSanitizer`.
- The distinction between operational LogEvents and governed clinical/evidentiary information.

Preserve the established architectural distinction between non-clinical Logging, Kleio Audit and clinical information management.

Do not silently introduce a separate PHI-bearing Logging stream or a new authorisation model.

If an earlier decision conflicts with the agreed zero-PHI operational Logging contract, identify the precise conflict for Solution Architect adjudication.

### 3. Update BL-0012

Ensure the backlog explicitly assigns the required responsibilities and observable behaviour for:

- Ingestion-time PHI exclusion.
- PHI-safe independent console diagnostics.
- Defence-in-depth validation at retrieval.
- Logging Retrieval API integration with Themis.
- Prevention of direct Grafana access to authoritative Logging tables.
- Failure behaviour when sanitisation or disclosure validation cannot be completed.

Preserve Junie's implementation autonomy.

### 4. Update the Logging Test Plan

Extend the existing stable test cases and vectors as appropriate.

Verification must demonstrate that deliberately contaminated **synthetic** diagnostic inputs cannot result in prohibited PHI disclosure.

Include representative scenarios involving:

- Structured and unstructured diagnostic messages.
- Exception messages and nested causes.
- Diagnostic context and metadata.
- Bootstrap and failure-path console logging.
- Log-Satellite and Log-Central boundaries.
- PostgreSQL persistence.
- Authorised and unauthorised Grafana retrieval.
- Unavailable Themis authority.
- Failed sanitisation or disclosure validation.

Verify the actual observable output at each relevant boundary.

In particular, **a test that verifies sanitisation at ingestion does not establish successful enforcement at retrieval**, and vice versa.

Preserve the existing stable test identifiers wherever possible. Add new cases or vectors only where necessary to establish missing coverage.

Do not use real patient data.

### 5. Governance and review

Update the pending HCRL review material to identify these decisions and the resulting document revisions.

Do not pre-populate Solution Architect acceptance dispositions or declare the HCRL complete.

Preserve DR-3's outstanding lifecycle and persistence-recovery questions for subsequent review.

Report any new architectural conflicts, implementation dependencies or unresolved decisions.

**Do not begin implementation. Do not stage, commit, merge, tag or push.**

Return the revised DRP, Backlog Item, Test Plan and pending HCRL for our review.
```

[review]: ../../../../../review/software-0.0.1/hcrl-software-0.0.1-001.pending.md
[prior-report]: ../../after/ai-agent-reports/20261209T054607Z-logging-design-and-verification-preparation-report.md
[prior-plan]: ../logging-test-plan-000.001-reviewed-source.patch
[prior-review]: ../hcrl-software-0.0.1-001-before-phi-direction.patch
