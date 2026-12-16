Task-Issued-At: UNRESOLVED

Event source: The instruction-entry timestamp was not exposed in attributable system evidence. A local date/time context of 2026-12-14 16:15 (no offset or seconds) accompanied the interaction; it is not treated as the attributable instruction-entry event. The filename prefix is preserved as unresolved for Solution Architect treatment before closure (DR-6); no replacement time is inferred.

<!-- Copyright (c) 2026 Mark Hunter. SPDX-License-Identifier: GPL-3.0-or-later -->

# Junie — Candidate 002: implement the DR-8 dispositions

**Issuer** · Solution Architect instruction entering this interaction.  
**Target** · `software-0.0.2`, HCRL iteration `001`, continuing BL-0013 Candidate 002 ([Candidate 002 Task](unresolved-bl-0013-candidate-002-implementation-task.md), [Recovery Task](unresolved-bl-0013-candidate-002-recovery-continuation-task.md), [DR-7 continuation Task](unresolved-bl-0013-candidate-002-dr-7-continuation-task.md), [Information-types direction](unresolved-bl-0013-candidate-002-information-types-and-recovery-direction-task.md)).  
**Authority** · [Pending HCRL](../../../../../review/software-0.0.2/hcrl-software-0.0.2-001.pending.md) DR-1 to DR-8, DR-8 as issued in [the DR-8 disposition Task](20261214T050839Z-bl-0013-dr-8-disposition.md). Architecture 1.1.42 unchanged.  
**Standing** · Continuation of the existing authorised Candidate 002 activity. No acceptance, iteration advance, staging, commit, push or release transition.

## Operative instruction (verbatim)

~~~~markdown
## Issue Task
> DR-8 has been accepted and recorded in the pending HCRL. Implement the three recorded dispositions under the existing Candidate 002 assignment.
>
> In particular, preserve narrowly scoped essential Themis processing during both HOLD_GLOBAL and SYSTEM_HALT, and require cause-specific evidence before automatically clearing an integrity hold.
>
> Investigate existing Themis interfaces before proposing any new recovery contract. If insufficient, report the precise deficiency for Solution Architect consideration.
>
> Continue the executable deployment, integration and System verification. Preserve existing evidence and Git state. No staging, commit, push or release transition is authorised.

We should now be able to get back to the engineering rather than governance.
~~~~
