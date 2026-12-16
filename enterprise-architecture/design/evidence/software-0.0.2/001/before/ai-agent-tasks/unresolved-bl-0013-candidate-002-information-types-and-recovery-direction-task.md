Task-Issued-At: UNRESOLVED

Event source: The instruction-entry timestamp was not exposed in attributable system evidence. A local date/time context of 2026-12-14 15:43 (no offset or seconds) accompanied the interaction; it is not treated as the attributable instruction-entry event. The filename prefix is preserved as unresolved for Solution Architect treatment before closure (DR-6); no replacement time is inferred.

<!-- Copyright (c) 2026 Mark Hunter. SPDX-License-Identifier: GPL-3.0-or-later -->

# Junie — Candidate 002: information-type conditions and recovery clarification

**Issuer** · Solution Architect direction entering this interaction (heading "Solution Architect Direction — Candidate 002").  
**Target** · `software-0.0.2`, HCRL iteration `001`, continuing BL-0013 Candidate 002 ([Candidate 002 Task](unresolved-bl-0013-candidate-002-implementation-task.md), [Recovery Task](unresolved-bl-0013-candidate-002-recovery-continuation-task.md), [DR-7 continuation Task](unresolved-bl-0013-candidate-002-dr-7-continuation-task.md)).  
**Authority** · [Pending HCRL](../../../../../review/software-0.0.2/hcrl-software-0.0.2-001.pending.md) DR-1 to DR-7 and this direction. Architecture 1.1.42 unchanged.  
**Standing** · Continuation of the existing authorised Candidate 002 activity. No acceptance, iteration advance, staging, commit, push or release transition.

## Operative instruction (verbatim)

~~~~markdown
## Issue Task
## Solution Architect Direction — Candidate 002

The separation of Kybernetes authorisation resources into distinct Themis information types is **accepted with conditions**.

Agent participation, global control, target administration and state reads must remain independently authorisable within the existing Themis policy model.

Retain the existing 13 operation contexts and their semantics. Do not introduce a new authorisation mechanism or implicitly extend existing privileges.

Document the new information types and demonstrate their correspondence with the governed Themis vocabulary and policy model. Existing policies must explicitly authorise the appropriate resources and actions.

**Recovery clarification:** A resolved Themis integrity failure must support automatic, evidence-verified restoration under the accepted Kybernetes recovery contract. Operator-initiated reassessment is permitted; operator-dependent clearance is not required or authorised as the normal recovery mechanism.

Continue Candidate 002 under the existing assignment, completing the executable runtime, deployment, integration and System verification.

Preserve existing evidence and Git state. No staging, commit, push or release transition is authorised.
~~~~
