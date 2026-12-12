Task-Issued-At: UNRESOLVED

Event source: Instruction-entry timestamp unavailable; SA treatment required

<!-- Copyright (c) 2026 Mark Hunter. SPDX-License-Identifier: GPL-3.0-or-later -->

# Follow-up to the BL-0012 Junie assignment — mandatory entry condition

Applies to the [bounded Junie assignment][assignment] in [software HCRL
software-0.0.1/001][review]. The accepted specification and Git restrictions
retain their recorded standing.

## Operative instruction

````markdown
please incorporate the following into the assignment for JUnie:

## MANDATORY ENTRY CONDITION — READ THE GUARDRAILS

**Read the f&*king guardrails before writing code!**

Before inspecting implementation options, modifying source files or executing implementation work:

1. Read the repository's `AGENTS.md` **in full**.
2. Read all applicable `.junie` instructions and project-specific development guidance.
3. Read the Software Development Praxis and Harmonia Implementation Guide.
4. Read BL-0012 revision 000.006, Logging Architecture Draft 000.009 and Logging Test Plan revision 000.005.
5. Review the applicable accepted Architecture 1.1.41 provisions, including the foundational service boundaries and zero-PHI Logging invariant.

Do not rely on previous assignments, cached summaries or assumptions about these requirements.

### Mandatory acknowledgement

Before commencing implementation, report:

- The governing documents and revisions actually read.
- The architectural invariants and engineering constraints applicable to BL-0012.
- The established Jakarta EE/CDI and platform services considered for reuse.
- Any conflicts, missing authority or ambiguities requiring Solution Architect adjudication.
- The intended verification strategy, distinguishing component evidence from live integration evidence.

**Engineering autonomy is expected. Architectural noncompliance is not.**

Do not recreate functionality already provided by the selected runtime or established project infrastructure without a justified engineering reason.

If a governing requirement cannot be satisfied, stop the affected work and refer the issue for architectural disposition. Do not silently substitute another design.

Once this entry condition is satisfied, proceed with the bounded implementation assignment.

All existing restrictions on Git operations remain in force.
````

[assignment]: unresolved-bl-0012-junie-implementation-assignment-task.md
[review]: ../../../../../review/software-0.0.1/hcrl-software-0.0.1-001.pending.md
