Task-Issued-At: 2026-12-06T00:02:02.512Z

Event source: Junie session `session-261206-103646-o36v`, UserPromptEvent `prompt-261206-110202-qc9u`, `timestampMs` `1796515322512`.

<!-- Copyright (c) 2026 Mark Hunter. SPDX-License-Identifier: GPL-3.0-or-later -->

# Themis module ownership direction

**HCRL target** · `software-0.0.0`, iteration `001`. [Pending HCRL DR-8][hcrl]
**Standing** · Solution Architect direction for Themis module ownership. It does not accept BL-0010 or BL-0011 revision `000.003` or authorise production implementation; see the [subsequent disposition][disposition].

[hcrl]: ../../../../../review/software-0.0.0/hcrl-software-0.0.0-001.pending.md#dr-8
[disposition]: 20261206T000543Z-themis-module-dependency-disposition-task.md

## Operative instruction (verbatim)

Module ownership: Place reusable Themis information and domain models in Calliope. Place common implementation behaviour in a shared Themis library. Maintain distinct Central and Satellite implementation modules, with their respective responsibilities defined by Architecture 1.1.29. Expose integration contracts through Themis API. Preserve acyclic Maven dependencies and avoid duplicating shared policy/adjudication logic.

Junie retains discretion over internal package structure, class design and algorithms. Any proposed departure from these module ownership boundaries requires Solution Architect review.
