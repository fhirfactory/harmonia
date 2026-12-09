<!-- Copyright (c) 2026 Mark Hunter. SPDX-License-Identifier: GPL-3.0-or-later -->

# Report — Themis Foundation corrective dispositions

- Report-Produced-At: 2026-12-09T00:23:44.206Z
- Event source: UTC system timestamp at formal Report emission.
- Task: [Solution Architect instruction][task], issued `2026-12-09T00:22:29.380Z`.
- Increment: `software-0.0.0/001`, [pending DR-11][dispositions].

## Incorporation and verification

Recorded the Solution Architect's revision lifecycle, production Bootstrap gate and HA-member control handoff in DR-11. The [prepared Junie request][request] defines acceptance observations at the three affected production boundaries using an exact candidate, independent Centrals and real PostgreSQL HA with controlled audit and control ports. It references the accepted BL-0010/BL-0011 revisions and existing Test Plan cases. It is ready to issue to Junie.

The decisions apply AX-05/06 through persisted PostgreSQL eligibility, AX-07 through the exact evidence gate, and AX-10/14/15 by separating local unavailability, confirmed integrity failure, established pair loss and unresolved outcomes. They preserve AX-07's essential Bootstrap journal boundary and Kybernetes ownership of global control. The affected historical record now labels 1,196 as the original double count and uses **598 unit/component tests plus six live integration scenarios** for subsequent acceptance reporting. [Axioms][axioms] · [Accepted Architecture 1.1.29][architecture] · [Independent review][review]

Verified local evidence links, the candidate's 90 file hashes and aggregate fingerprint, and working-tree scope. HEAD remained `823fec9a` on `feature/BL-0010-Themis-Policy-Repository-Framework`, with the index empty. Changes from this activity are the DR-11 record, Task, request and this Report. Production code, tests, the maintained plan, original reports and release identities were preserved. Corrective implementation and runtime verification remain outstanding. No release or Git operation was initiated.

## Remaining architectural questions and evidence

Q1, Q2 and Q5 retain their independent-review recommendations. Q3 now requires an exact, authoritative acknowledgement and a durable eligibility transition. The existing journal is protected Bootstrap source evidence. Where the production Bootstrap acknowledgement authority or operation-specific reconciliation owner remains unestablished, it requires attributable Solution Architect treatment before relying on that binding. A controlled acknowledgement can demonstrate gating in the Foundation. Q4 now directs independent member probes, local withholding and verification before resumption. Kybernetes still owns integrated partition/rejoin, freshness and global clearance.

The intermittent Satellite authority observation, limited audit vectors, RECOV-0002 fixture restoration, PASS-0001/SATL-0009 labelling observations and five deferred downstream System Tests are carried forward. DR-11 contains the decisions and remains pending review of the corrected candidate and its evidence.

[task]: ../../before/ai-agent-tasks/20261209T002229Z-themis-foundation-corrective-dispositions-task.md
[request]: ../corrective-request/themis-foundation-corrective-implementation-request.md
[dispositions]: ../../../../../review/software-0.0.0/hcrl-software-0.0.0-001.pending.md#dr-11-corrective-dispositions
[axioms]: ../../../../../../governance/architectural-axioms.md
[architecture]: ../../../../../register/1.1.29/hcrl-1.1.29-001.complete.md#dr-2
[review]: 20261209T001258Z-themis-foundation-independent-acceptance-review.md
