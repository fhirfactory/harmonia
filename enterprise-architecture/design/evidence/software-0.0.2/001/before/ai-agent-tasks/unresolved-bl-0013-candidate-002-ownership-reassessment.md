<!-- Copyright (c) 2026 Mark Hunter. SPDX-License-Identifier: GPL-3.0-or-later -->

# Task · Candidate 002 ownership reassessment

Task-Issued-At: UNRESOLVED. No attributable instruction-entry timestamp is exposed to Codex. Preserve for Solution Architect treatment before closure.

Source: Solution Architect clarification and review assignment supplied directly by the user to Codex, software-0.0.2/001. See [BL-0013 revision 000.004](../../../../../../backlog/BacklogItem-0013-Kybernetes-Control-Plane-Initial-Implementation.v000.004.md), [Test Plan 000.003](../../../../../../testing/plans/kybernetes-test-plan.v000.003.md) and [pending HCRL](../../../../../review/software-0.0.2/hcrl-software-0.0.2-001.pending.md). Issued text follows.

# Codex — Architectural Clarification and Implementation Reassessment

**Work item:** BL-0013 — Kybernetes Control Plane Initial Implementation\
**Software increment:** `software-0.0.2`\
**Architecture baseline:** `1.1.42`\
**Candidate:** `002`\
**Branch:** `feature/BL-0013-kybernetes-control-plane-initial-implementation`

## Part 1 — Architectural Clarification

### 1.1 Established system ownership

The Solution Architect wishes to reinforce several fundamental architectural boundaries that have already been established within Harmonia.

These are not new architectural decisions. They are existing responsibilities that should inform the interpretation of implementation requirements and the assessment of apparent architectural gaps.

**Kybernetes — Operational Management System**

Kybernetes owns:

- Harmonia's system-wide operational status.
- Operational readiness and availability determination.
- Essential-service supervision.
- Operational failure assessment and recovery determination.
- Operational restrictions, including `HOLD_GLOBAL` and `SYSTEM_HALT`.
- Communication of operational status and processing permissions to participating components.

**Themis — Security System**

Themis owns:

- Identity and security policy.
- Authentication and authorisation.
- Security enforcement and revocation.
- Security-related audit obligations.

Themis reports operational failures it encounters but does not own Harmonia's operational status or the determination that an external essential service has recovered.

**Kleio — Audit System**

Kleio owns:

- AuditEvent capture.
- Durable audit records.
- Audit-capture acknowledgement.

Kleio does not own Harmonia's operational status or responsibility for determining system-wide recovery.

### 1.2 Operational failure and recovery

Consider the scenario in which Themis attempts to submit a mandatory AuditEvent and cannot obtain the required acknowledgement from Kleio.

The intended architectural interaction is:

1. **Themis** attempts the audit operation and identifies that its required audit outcome cannot be established.
2. **Themis** reports the operational failure to Kybernetes.
3. **Kybernetes** evaluates the reported failure alongside its other operational evidence and determines the appropriate system status and restrictions.
4. **Themis** blocks or waits as appropriate, preserving its security and audit obligations.
5. **Kybernetes** continues supervising the affected operational capability and determines when it is functioning sufficiently to satisfy the applicable operational obligations.
6. **Kybernetes** communicates the resulting system status and processing permissions to participating components, including Themis.
7. **Themis** resumes eligible operations when permitted, continuing to enforce its own security and audit obligations.

The important distinction is that **Kybernetes owns operational recovery determination**.

Themis does not need to introduce an independent audit-recovery authority, nor must Kleio announce its own failure or recovery.

A failed or unavailable service cannot be assumed capable of providing a status report.

Kybernetes must establish operational status from appropriately qualified observations, including the outcomes of actual service interactions, rather than depending solely on self-reported health.

### 1.3 Distinct responsibilities and evidence

The following must not be conflated:

| Concern | Responsible system |
| --- | --- |
| Whether a particular AuditEvent was durably captured | Kleio |
| Whether a security operation satisfies its audit obligations | Themis |
| Whether the audit capability is operationally available | Kybernetes |
| Whether Harmonia may operate normally | Kybernetes |
| Whether a particular operation is authorised | Themis |
| Whether a host currently has processing permission | Kybernetes, subject to Themis authority |

An operational permission from Kybernetes is not evidence that a particular AuditEvent was durably recorded.

Similarly, successful audit capture does not independently establish that Harmonia is `OPERATIONAL`.

### 1.4 Implications for DR-8

The accepted DR-8 decisions remain authoritative.

In particular, DR-8.3 requires current, qualified, cause-specific evidence before an operational restriction is cleared.

However, this requirement must be interpreted within the established ownership boundaries.

**Kybernetes owns the attribution, assessment and resolution of the operational condition.**

For an audit-service failure:

- Kybernetes must retain sufficient information to identify the affected operational capability and the reason for its restriction.
- Kybernetes must determine whether that capability has recovered using appropriately qualified operational evidence.
- Themis must not be required to establish the recovery of Kleio as a separate security-system responsibility.
- Kleio must not be required to provide a self-declared operational recovery status.
- Themis must continue to enforce its security and audit obligations independently of Kybernetes's operational assessment.

The absence of a Themis-specific audit-recovery interface does not, by itself, establish an architectural gap.

It may instead indicate that operational-supervision responsibility has been incorrectly allocated during implementation.

### 1.5 Architectural discipline

Before proposing additional contracts or transferring responsibilities between components, establish:

1. Which system owns the responsibility.
2. What the accepted architecture already requires of that system.
3. Which existing interfaces and capabilities support that responsibility.
4. Whether the issue is incomplete implementation, missing verification or a genuine architectural gap.

Do not introduce additional cross-system recovery protocols merely to compensate for missing implementation within Kybernetes.

**The ownership boundaries are already established. Apply them consistently.**

---

## Part 2 — Independent Reassessment of Kybernetes Candidate 002

### 2.1 Objective

With the architectural clarification above in mind, independently re-examine the current Kybernetes Candidate 002 implementation.

The objective is to determine whether the implementation correctly reflects established system ownership and whether any responsibilities have inadvertently been transferred between Kybernetes, Themis and Kleio.

This is a fresh assessment of the current implementation, not a request to defend or reproduce earlier conclusions.

### 2.2 Review scope

#### A. Operational status ownership

Examine how Kybernetes:

- Establishes the availability of essential services.
- Qualifies observed operational evidence.
- Distinguishes component failure, degraded service, unavailable service and uncertain status.
- Determines Harmonia's operational status.
- Communicates restrictions and processing permissions to participating components.

Determine whether Kybernetes actually performs these responsibilities or unnecessarily delegates them to the services being supervised.

#### B. Audit failure handling

Trace the implementation path for a mandatory AuditEvent whose required acknowledgement cannot be established.

Determine:

- How Themis detects and reports the operational failure.
- How Kybernetes receives and qualifies that report.
- How the failure affects system status and operational restrictions.
- Whether Themis can safely block or wait for Kybernetes's subsequent decision.
- Whether existing Kybernetes operational supervision can establish restoration of the affected audit capability.

Do not assume that Themis must determine Kleio's operational recovery.

#### C. Recovery implementation

Examine the cause-specific recovery implementation introduced under DR-8.3.

Determine whether:

- The recorded failure cause identifies an operational condition within Kybernetes's responsibility.
- Recovery evidence is appropriately qualified, current and relevant.
- Kybernetes can establish restoration independently of a special-purpose Themis recovery assertion.
- Automatic recovery can occur without bypassing Themis security obligations.
- Existing recovery mechanisms introduce unnecessary circular dependencies.
- A successful recovery assessment results in appropriate fresh host processing permissions.

In particular, reassess the decision to leave audit-related holds permanently uncleared because no Themis or Kleio audit-recovery interface exists.

Determine whether this is genuinely an interface deficiency or a consequence of incorrectly assigning operational supervision outside Kybernetes.

#### D. Essential-service supervision

Reassess the implementation of AC-7 against the established ownership model.

Consider Themis, Echo, Kleio and Kybernetes according to their architectural status and applicable obligations, including staged implementation dependencies.

Establish whether the operational evidence and supervision mechanisms already implemented can support the required behaviour.

Do not infer that Kleio's later implementation requires new Kleio functionality within BL-0013.

#### E. System boundaries

Identify any implementation in which:

- Themis is made responsible for determining system-wide operational recovery.
- Kleio is expected to determine or announce Harmonia operational status.
- Kybernetes performs security-policy adjudication or audit-record management.
- An internal service implementation detail is treated as an authoritative operational-status contract.
- A missing implementation capability is incorrectly reported as a missing architectural contract.

Use the accepted architecture to distinguish genuine boundary violations from legitimate cross-system interactions.

### 2.3 Findings and recommendations

Provide a concise, evidence-based assessment containing:

1. **Ownership assessment:** Whether current Candidate 002 implementation respects the established Kybernetes, Themis and Kleio boundaries.
2. **Audit failure/recovery assessment:** The actual implementation path, its deficiencies and the correct responsibility allocation.
3. **Existing capabilities:** Kybernetes mechanisms that can already satisfy the operational-supervision requirement.
4. **Required corrections:** Minimal implementation changes needed to restore architectural conformance.
5. **Remaining architectural questions:** Only those that cannot be resolved using the accepted architecture.
6. **Verification obligations:** Tests required to demonstrate the corrected behaviour, including failure, blocking, supervision, restoration and resumed processing.

For each finding, distinguish:

- Confirmed nonconformance.
- Incomplete implementation.
- Missing verification.
- Genuine architectural ambiguity.

Support conclusions with specific source references.

**Do not manufacture a missing architectural contract merely because a corresponding implementation is incomplete.**

### 2.4 Review independence

This clarification establishes the architectural basis for the review; it does not predetermine its findings.

Codex should independently determine whether the current implementation satisfies the stated responsibilities.

Where existing authoritative documentation appears inconsistent with this clarification, identify the precise contradiction for Solution Architect consideration rather than silently revising either source.

Do not propose implementation redesign beyond what is necessary to resolve confirmed nonconformance.

---

## Part 3 — Governance and Constraints

Follow `AGENTS.md`, the applicable Architecture Review Praxis and the established software review conventions.

This is a **read-only implementation reassessment**, except for the Task and Report evidence required by the governance Praxis.

- Do not modify implementation code.
- Do not modify accepted architecture `1.1.42`.
- Do not modify the backlog or Test Plan.
- Do not alter DR-1 through DR-8 or close the pending HCRL.
- Do not interfere with Junie's Candidate 002 working tree.
- Do not stage, commit, tag, merge or push.
- Do not launch infrastructure or run disruptive tests.
- Preserve all existing candidate and review evidence.
- Preserve unresolved historical timestamps without reconstruction.

Create the required Task and Report records under `software-0.0.2/001`.

## Expected outcome

Return an independent architectural-conformance assessment of Candidate 002 that applies the established ownership boundaries consistently.

The assessment should allow the Solution Architect to determine whether the reported audit-recovery blocker requires an architectural decision or can be resolved through the existing Kybernetes implementation responsibilities.

**Kybernetes owns operational status. Themis owns security. Kleio owns audit.**

Review the implementation accordingly.
