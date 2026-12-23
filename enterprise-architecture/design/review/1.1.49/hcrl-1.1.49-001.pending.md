<!-- Copyright (c) 2026 Mark Hunter. SPDX-License-Identifier: GPL-3.0-or-later -->

| Decision Review | Subject | Solution Architect Disposition | Comment |
| --- | --- | --- | --- |
| [DR-1](#dr-1) | Mandatory Role | Not recorded | Preserve reference tuple |
| [DR-2](#dr-2) | State representation | Not recorded | Explicit DR-12 clarification |
| [DR-3](#dr-3) | Common resource ownership | Not recorded | Preserve Mechane specialisation |
| [DR-4](#dr-4) | Lifecycle and Calliope dependency exception | Not recorded | Production annotations and test-only CDI |
| [DR-5](#dr-5) | Plant views and accountability | Not recorded | Downstream only |
| [DR-6](#dr-6) | Bounded Minutiae | Not recorded | Provenance and navigation |

# HCRL · BL-0016 Increment 2 · pending Architecture 1.1.49/001

Codex review against [accepted 1.1.48](../../register/1.1.48/hcrl-1.1.48-001.complete.md)
at `23065613a01afa858908926723505eb9e1c043af`. Prospective next patch only.
[Issued design decisions](../../evidence/1.1.49/001/before/ai-agent-tasks/unresolved-bl-0016-increment-2-design.md)
govern preparation. [Reconciliation and numbered proposed wording](../../evidence/1.1.49/001/after/increment-2-reconciliation.md)
support DR-1–5 respectively. [Software review](../software-0.0.4/hcrl-software-0.0.4-001.pending.md#dr-5)
depends on disposition. No adoption, application, allocation, publication or implementation.

<a id="dr-1"></a>
## DR-1 · Mandatory Role

Confirm the instructed immutable Role Topic as an additional component attribute beyond DR-8/9.
Concept remains reference-derived. Role changes neither canonical identity nor authorisation.
Reject incomplete specification. Solution namespace sourcing remains an engineering question.

<a id="dr-2"></a>
## DR-2 · State representation

Confirm the requested public record in place of DR-12's exact class form and reconcile AC-6.
Private field names and types survive, generated equality and accessors become part of the public
contract. Require non-null status and allow absent strings. Preserve all seven statuses and DR-13.

<a id="dr-3"></a>
## DR-3 · Common resource ownership

Confirm shared foundation responsibility for stable protected state and immutable installed configuration,
including serialised opt-in change before closing. Failed application retains the prior snapshot without
asserting successful restoration. DR-19 continues to govern specialised configuration and file ownership.
Lock mechanics remain local engineering choices within the issued constraints.

<a id="dr-4"></a>
## DR-4 · Lifecycle and Calliope dependency exception

Confirm common start, deferred readiness and failure-safe shutdown in Calliope. Resolve the conflict
with AGENTS.md §2's allowed dependencies through the narrowly scoped annotation and test exception in
paragraph 4. A JDK-only manual invocation cannot establish actual CDI execution. Hold dependent work
until resolved. No operational framework dependency, generic assembly or CDI parenting decision.

<a id="dr-5"></a>
## DR-5 · Plant views and accountability

Confirm the downstream constraints in paragraph 5 as a refinement of DR-15/17/22/23.
A host index preserves instance ownership and cannot infer availability or completion from host success.
Preserve MC-01–06 without selecting key matching, routing, acknowledgements or recovery.

<a id="dr-6"></a>
## DR-6 · Bounded Minutiae

Review links, Task and [Report](../../evidence/1.1.49/001/after/ai-agent-reports/20261223T093723Z-bl-0016-increment-2-design.md) support preparation only.
Instruction-entry time unavailable, prefix unresolved for Solution Architect treatment before closure.
No canonical validation or publication claim. All material proposals remain in DR-1–5.

Minutiae-Accepted: Not recorded

Comment: Awaiting Solution Architect review.
