Task-Issued-At: 2026-12-06T01:59:42.006Z

Event source: Junie session `session-261206-103646-o36v`, UserPromptEvent `prompt-261206-125942-q3ss`, `timestampMs` `1796522382006`.

<!-- Copyright (c) 2026 Mark Hunter. SPDX-License-Identifier: GPL-3.0-or-later -->

# Themis Foundation governance finalisation

**HCRL target** · `software-0.0.0`, iteration `001`. [Pending HCRL DR-6 and DR-9][hcrl]
**Standing** · Solution Architect dispositions of DR-9 and a direction to prepare administrative corrections for DR-6. It does not accept BL-0010 or BL-0011 revision `000.003` or authorise production implementation.
**Preceding instruction** · [Themis module and dependency disposition][disposition]

[hcrl]: ../../../../../review/software-0.0.0/hcrl-software-0.0.0-001.pending.md#dr-9
[disposition]: 20261206T000543Z-themis-module-dependency-disposition-task.md

## Operative instruction (verbatim)

The instruction was issued inside an outer triple-backtick fence. Its content is reproduced verbatim below, without that outer fence.

````text
# Junie Task — Finalise Themis Foundation Governance

**Increment:** `software-0.0.0`  
**HCRL:** `software-0.0.0/001`  
**Architecture:** 1.1.29

## Solution Architect dispositions

### DR-9 — Module dependencies and provenance

1. **Satellite JGroups — APPROVED.**  
   Authorise JGroups dependencies for both `themis-central` and `themis-satellite`, consistent with Architecture 1.1.29 DR-2.

   Update `AGENTS.md` accordingly.

   Preserve the infrastructure-independent Calliope and `themis-api` boundaries. Themis Satellite must not acquire Central's PostgreSQL persistence responsibilities.

2. **Architecture increment — NOT REQUIRED.**  
   The `AGENTS.md` amendment is software implementation governance consistent with accepted Architecture 1.1.29. No architecture release increment is necessary.

3. **Assignment timestamp — ACCEPTED.**  
   Accept the corrected `2026-12-05T23:37:33.121Z` timestamp, based on the recorded prompt event. Preserve the amendment provenance and original Report.

## Remaining governance

Preserve BL-0010 and BL-0011 revision `000.003` as candidates pending explicit Solution Architect acceptance.

For the two existing roadmap/proposal discrepancies in DR-6, prepare the minimum administrative corrections needed to reflect Architecture 1.1.29 and the current backlog revisions. Do not alter the delivery sequence or substantive proposal.

## Verification and deliverables

- Verify `AGENTS.md` and the pending HCRL reflect these dispositions.
- Verify the proposed administrative corrections.
- Preserve all existing evidence.
- Provide the exact BL-0010 and BL-0011 revision `000.003` documents for final Solution Architect review.
- Report any remaining material blockers.

**Do not begin production implementation, change Maven modules, commit, push or merge.**

Stop at Solution Architect acceptance review.
````
