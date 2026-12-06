Task-Issued-At: 2026-12-06T20:40:58.957Z

Event source: Junie session `session-261206-103646-o36v`, UserPromptEvent `prompt-261207-074058-12ay`, `timestampMs` `1796589658957`.

<!-- Copyright (c) 2026 Mark Hunter. SPDX-License-Identifier: GPL-3.0-or-later -->

# Themis Foundation educational documentation correction

**HCRL target** · Software `software-0.0.0`, iteration `001`. [Pending HCRL DR-10][hcrl]
**Accepted work specifications** · [BL-0010 revision 000.003][bl0010] · [BL-0011 revision 000.003][bl0011]
**Architecture baseline** · 1.1.29. This is a documentation-quality correction to the existing implementation candidate. It does not authorize behavior, architecture, backlog-scope, Maven-release or software-release changes.

[hcrl]: ../../../../../review/software-0.0.0/hcrl-software-0.0.0-001.pending.md
[bl0010]: ../../../../../../../docs/backlog/BacklogItem-0010-Themis-Policy-Repository-Framework.v000.003.md
[bl0011]: ../../../../../../../docs/backlog/BacklogItem-0011-Themis-Policy-Vocabulary.v000.003.md

## Operative instruction (verbatim)

The instruction was issued as plain text; its content is reproduced below.

````text
## Issue Task
The package reorganisation is acknowledged, and the verification results are encouraging.

However, the Harmonia Implementation Guide also establishes explicit educational documentation requirements for classes and public/protected operations.

The previously observed AuthorisationPrivilege implementation contained Javadoc that merely restated the class and constructor signatures.

Review and correct the educational documentation throughout the entire Themis Foundation implementation, including its Calliope model additions.

This is an engineering correction, not a request for another conformance report. Apply the existing Implementation Guide, exercise your engineering judgement, and preserve the verified behaviour.

Do not limit the correction to AuthorisationPrivilege; that class is an example of the problem, not its full extent.
````