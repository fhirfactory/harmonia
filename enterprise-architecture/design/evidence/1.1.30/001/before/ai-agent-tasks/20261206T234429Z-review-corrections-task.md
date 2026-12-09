Task-Issued-At: 2026-12-06T23:44:29.239Z

Event source: Codex session 01a24d7e-6b17-7b02-ba67-f4b71121f499, system-stamped user response_item entering the interaction, rollout line 908.

<!-- Copyright (c) 2026 Mark Hunter. SPDX-License-Identifier: GPL-3.0-or-later -->

# Bounded corrections for F-01 and F-02

- Review · [Pending Architecture 1.1.30/001](../../../../../review/1.1.30/hcrl-1.1.30-001.pending.md).
- Input · [Formal review Report](../../after/ai-agent-reports/20261206T234219Z-formal-architecture-change-review-report.md) and its reviewed source. HEAD bef761bd1a3dcb2e34ecadba6a6069c4b3fb770a.
- Accepted baseline · Architecture 1.1.29, registration commit 93f62651c52751219c43b13a9684e6f01895c2fd.

## Operative disposition (verbatim)

````text
**Solution Architect disposition — Architecture Review `1.1.30/001`**

The Solution Architect accepts both review findings and authorises bounded corrective work.

**F-01 — Completed-record immutability**

Restore the exact original bytes of the seven completed HCRLs modified during the reorganisation.

Do not introduce errata or modify their historical content.

Maintain current document navigation separately, using the established repository references and relocation inventory.

Verify byte-for-byte identity against the accepted baseline.

**F-02 — Stable test-vector identity**

Correct the Test Identification Convention and applicable Test Plans so that each assigned vector identifier refers permanently to one defined test condition.

Vector identity must not depend on list position, ordering or presentation.

New vectors receive previously unused identifiers. Retired identifiers are never reassigned.

Preserve the existing 64 test-case identifiers and their historical correspondence.

Where vector identifiers have already been assigned, preserve their existing meaning.

Update the Themis Test Plan and candidate-specific coverage assessment as required.

**Review and provenance**

Record both dispositions and their corrective evidence under the existing `1.1.30/001` review boundary.

Update the pending HCRL findings and review Report as appropriate.

Re-run the relevant byte-identity, identifier-stability, link-integrity, governance and provenance checks.

Do not change unrelated engineering specifications or implementation code.

Do not advance or close `software-0.0.0/001`.

**Git authority**

Working-tree corrections are authorised.

No commit, push, merge or branch change is authorised.

Report the resulting candidate and evidence for final Solution Architect consideration.
````
