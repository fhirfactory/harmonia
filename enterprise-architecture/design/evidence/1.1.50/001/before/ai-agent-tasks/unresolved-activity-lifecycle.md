Task-Issued-At: UNRESOLVED

Event source: Instruction-entry timestamp unavailable; SA treatment required

<!-- Copyright (c) 2026 Mark Hunter. SPDX-License-Identifier: GPL-3.0-or-later -->

# Codex Task · Activity lifecycle reconciliation · Architecture 1.1.50/001

Solution Architect follow-up to [original Task](unresolved-mechane-reconciliation.md).
The interaction supplies no exact issuance timestamp. See DR-10.01.
[Input paths and hashes](../pre-activity/inputs.sha256) identify the five original
candidate documents preserved as adjacent verbatim copies with an appended .txt suffix.
Resolve their embedded links from the original source paths.

## Issued wording

Reconcile the existing Architecture 1.1.50/001 candidate with the following additional Solution Architect decisions:

- Introduce the following protected, self-managed MechaneSoftwareComponent activity lifecycle methods:

```
void activityRegister(Topic activityId);
void activityStart(Topic activityId);
void activityPause(Topic activityId, long milliseconds, boolean activityBlocking);
void activityPause(Topic activityId, Instant continueInstant, boolean activityBlocking);
void activityPause(Topic activityId, Topic event);
void activityEnd(Topic activityId);
void activitySignal(Topic event);
```

- Activity identity is an immutable Topic containing two entries: process name and execution UUID. Supersede the proposed ExecutionActivityIdentifier class.
- Use Java virtual threads as the preferred mechanism for suspension and continuation within the original method execution flow, subject to verification of WildFly managed execution and CDI context support.
- Preserve local variables, call stack and execution position without introducing a continuation framework or workflow engine.
- Support lightweight local event signalling independently of Artemis and Camel messaging. Address missed signals, concurrent notification and condition rechecking.
- Extend activity status to represent timed suspension, event-based suspension and blocking suspension. Expose suspension details to Kybernetes.
- Prohibit activity suspension or external waits whilst holding shared resource locks, including ProtectedResource callbacks.
- Retain activity ownership within the component. Kybernetes observes activities; it does not orchestrate their normal execution.

Update the existing proposal, pending HCRL, engineering design note, backlog candidate and Mechane outcome-based test plan. Explicitly identify unresolved implementation questions, including blocking versus non-blocking semantics.

Retain Architecture 1.1.50/001 as the prospective review. Preserve all previous evidence and unrelated decisions.

No implementation, publication, release allocation or Git operations are authorised.

Return the revised pending HCRL for Solution Architect adjudication.
